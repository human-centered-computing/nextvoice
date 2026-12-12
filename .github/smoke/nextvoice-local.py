"""Synthetic-only, loopback-only NextVoice release-candidate smoke."""
import base64
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
import json
import subprocess
import sys
import time
import uuid
from urllib.error import HTTPError
from urllib.request import ProxyHandler, Request, build_opener

ISSUER = "http://127.0.0.1:18199/realms/fixture"
BASE = "http://127.0.0.1:8099"
INSTITUTION = "synthetic-institution"
CLIENT = build_opener(ProxyHandler({}))


def b64(data):
    return base64.urlsafe_b64encode(data).rstrip(b"=").decode()


def jwt(key, sub="synthetic-alice", institution=INSTITUTION, aud="nextvoice-api", roles=()):
    head = b64(json.dumps({"alg": "RS256", "typ": "JWT", "kid": "fixture"}).encode())
    now = int(time.time())
    claims = b64(json.dumps({"sub": sub, "iss": ISSUER, "aud": aud, "iat": now, "exp": now + 120,
                             "institution_id": institution, "realm_access": {"roles": list(roles)}}).encode())
    data = f"{head}.{claims}".encode()
    signature = subprocess.run(["openssl", "dgst", "-sha256", "-sign", key],
                              input=data, capture_output=True, check=True).stdout
    return data.decode() + "." + b64(signature)


def serve(key):
    n = subprocess.run(["openssl", "rsa", "-in", key, "-noout", "-modulus"],
                       capture_output=True, check=True, text=True).stdout.strip().split("=", 1)[1]
    jwks = json.dumps({"keys": [{"kty": "RSA", "alg": "RS256", "kid": "fixture",
                                "n": b64(bytes.fromhex(n)), "e": "AQAB"}]}).encode()
    class Server(BaseHTTPRequestHandler):
        def do_GET(self):
            if self.path != "/jwks":
                self.send_error(404)
                return
            self.send_response(200)
            self.send_header("Content-Type", "application/json")
            self.send_header("Content-Length", str(len(jwks)))
            self.end_headers()
            self.wfile.write(jwks)
        def log_message(self, *_):
            pass
    ThreadingHTTPServer(("127.0.0.1", 18199), Server).serve_forever()


def request(path, status, token=None, payload=None, idempotency_key=None):
    headers = {"Content-Type": "application/json"} if payload is not None else {}
    if token:
        headers["Authorization"] = "Bearer " + token
    if idempotency_key:
        headers["Idempotency-Key"] = str(idempotency_key)
    data = json.dumps(payload).encode() if payload is not None else None
    try:
        reply = CLIENT.open(Request(BASE + path, data=data, headers=headers), timeout=5)
    except HTTPError as error:
        reply = error
    with reply:
        if reply.status != status:
            raise AssertionError(f"NextVoice synthetic route returned {reply.status}, expected {status}")
        if status in (200, 201):
            if path.startswith("/api/"):
                assert "no-store" in reply.headers.get("Cache-Control", "")
            return json.load(reply)


def ready():
    for _ in range(60):
        try:
            health = request("/actuator/health", 200)
            assert health.get("status") == "UP"
            return
        except (OSError, AssertionError):
            time.sleep(2)
    raise AssertionError("NextVoice did not reach database-backed runtime readiness")


def test(key):
    ready()
    feedback = "/api/nextvoice/feedback"
    center = "/api/nextvoice/center/feedback"
    fixture = {"kind":"SUGGESTION", "title":"Synthetic loopback QA",
               "description":"Only a synthetic workflow fixture; no real feedback.", "language":"en"}
    operation = uuid.uuid4()
    owner = jwt(key)
    other = jwt(key, sub="synthetic-bob")
    request(feedback, 401)
    request(feedback, 401, jwt(key, aud="wrong"))
    created = request(feedback, 201, owner, fixture, operation)
    assert created["status"] == "RECEIVED"
    assert created["destination"]["type"] == "CENTRAL"
    assert str(uuid.UUID(created["id"])) == created["id"]
    replay = request(feedback, 200, owner, fixture, operation)
    assert replay["id"] == created["id"]
    request(feedback, 409, owner, {**fixture,"title":"Different synthetic payload"}, operation)
    path = feedback + "/" + created["id"]
    assert request(path, 200, owner)["description"] == fixture["description"]
    request(path, 404, other)
    assert request(feedback, 200, other)["total"] == 0
    request(center, 403, owner)
    request(center, 403, jwt(key, institution="other", roles=("nextvoice.center.view",)))
    allowed_center = request(center, 200, jwt(key, roles=("nextvoice.center.view",)))
    assert [row["id"] for row in allowed_center["items"]] == [created["id"]]
    print("PASS: PostgreSQL-backed health, signed feedback submit, idempotency and conflict, owner isolation, central role and institution guards")


def after_restart(key):
    ready()
    owner = jwt(key)
    feedback = "/api/nextvoice/feedback"
    listing = request(feedback, 200, owner)
    assert listing["total"] == 1
    assert listing["items"][0]["title"] == "Synthetic loopback QA"
    path = feedback + "/" + listing["items"][0]["id"]
    assert request(path, 200, owner)["status"] == "RECEIVED"
    print("PASS: one synthetic owner record persisted across app restart")


if __name__ == "__main__":
    {"serve": serve, "test": test, "restart": after_restart}[sys.argv[1]](sys.argv[2])
