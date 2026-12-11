[English](README.md) · [Türkçe](README.tr.md) · [Deutsch](README.de.md) · [العربية](README.ar.md) · [Kurmancî](README.ku.md) · [Español](README.es.md) · [简体中文](README.zh-CN.md) · [日本語](README.ja.md)

# NextVoice — Individual Feedback and Human-Centered Evidence

[Workflow and algorithm](docs/WORKFLOW.md)

**NextLife module.**

![NextVoice: Collects and tracks feedback](assets/module-cover.webp)

## Role in NextLife

Collects individual feedback and lived experience and tracks follow-up.

### Scope and safeguards

People can report a problem, suggest an improvement or describe an experience. Distinguish personal feedback from outcome measures.

## Related modules

- [NextResult](https://github.com/human-centered-computing/nextresult/blob/main/README.md) · Assesses benefits and harms to people using feedback and other evidence.
- [NextAgora](https://github.com/human-centered-computing/nextagora/blob/main/README.md) · Open place to debate, test and improve ideas before planning.

## Existing documentation

> This private repository is initialized from the Framework specification. Implementation, release and operational readiness require separate review. The original Framework material and history are preserved.
>
> [Source specification](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextVoice/README.md) · [Planning and analysis](https://github.com/human-centered-computing/nextroadmap/tree/main/NextVoice)

> **Localization standard:** English is the canonical, default and fallback language; German, Turkish and Arabic are required selectable translations. Existing additional languages may be retained. See [HCC policy](https://github.com/human-centered-computing/.github/blob/main/POLICIES.md#10-multilingual-and-universal-design).

**Purpose:** NextVoice is the proposed NextLife application for collecting **individual-level inputs**, including not only problems, complaints, ideas, objections and solution proposals, but also the **human-centered measurement data** necessary to evaluate whether institutional actions actually improve people's lives.

**Implementation status:** The first pilot implements authenticated feedback submission and owner-only tracking. The remaining three-impact workflows and outcome measurements below remain planned. Independent review is required before production release.

## Module relationships

![NextVoice: Collects and tracks feedback. Authorized outcome measures.](assets/module-relationships.en.svg)

## Repository and module dependencies

- **Independent product repository:** [NextVoice](https://github.com/human-centered-computing/nextvoice)
- [Framework repository catalog](https://github.com/human-centered-computing/nextlife-framework/blob/main/README.md)

**Related modules and repositories (design references; not proof of runtime integration):**

- [NextForm](https://github.com/human-centered-computing/nextform) · [Framework specification](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextForm/README.md)
- [NextTask](https://github.com/human-centered-computing/nexttask) · [Framework specification](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextTask/README.md)
- [NextProject](https://github.com/human-centered-computing/nextproject) · [Framework specification](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextProject/README.md)
- [NextResult](https://github.com/human-centered-computing/nextresult) · [Framework specification](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextResult/README.md)

## Two complementary NextVoice uses

1. **Participation and feedback:** Let a person describe a problem, make a suggestion, propose a solution, request information, report an unmet need or challenge an institutional response.
2. **Human-centered measurement and follow-up:** When appropriate and lawful, collect an individual's experience **before, during and after** institutional action: the severity of a problem, time/financial burden, access, safety, usability, fairness, perceived change, unintended harm, satisfaction with process, and whether a problem recurs. Support both structured indicators and voluntary narrative evidence.

A person's survey response does **not always constitute a new complaint**. Keep `feedback` and `outcome_measurement` records distinct, with separate purposes, access rights and links to the relevant case when permitted.

## Which channel collects what?

| Question | Appropriate channel |
| --- | --- |
| One individual describes a problem, solution or personal experience | **NextVoice** |
| A person reports whether a completed task or project helped them | **NextVoice** |
| A defined cohort is asked the same structured questions for collective information | [NextVote](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextVote/README.md) — group consultation/survey mode |
| A defined eligible group is asked to vote on an authorized choice | [NextVote](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextVote/README.md) — decision/voting mode |
| Evidence from these sources is analyzed for actual human outcomes | [NextResult](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextResult/README.md) |

NextVote group surveys can collect individual answers within a cohort, but their **purpose is collective solicitation and analysis**; not every such question is a legally binding ballot. Voting secrecy rules may require complete separation from identifiable NextVoice records.

<a name="feedback-outcomes"></a>

## Three feedback outcomes and follow-up

For each submission to NextVoice, the responsible team assesses three routes and records its reasoning:

1. **Information:** Answer the question, share existing information, or direct the person to the right resource.
2. **Process:** If an answer alone is not enough, identify who is responsible and what happens next. Use [NextTask](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextTask/README.md) to assign and track work when needed.
3. **Transformation project:** If lasting change is needed, use [NextProject](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextProject/README.md) to frame a preliminary project and bring open questions to NextAgora. A full project requires the appropriate human authorization.

Feedback does not automatically create a task or project. See [From feedback to human benefit](https://github.com/human-centered-computing/nextlife/blob/main/README.md#feedback-outcomes) for the third route.

When a response, task, decision or project may have affected people, NextVoice can collect additional follow-up measures and testimonies. With appropriate authority and protections, those data flow to NextResult alongside NextVote group data and verified institutional records for evidence-based assessment. NextResult then returns authorized, understandable findings for review and follow-up.

## Proposed data categories and safeguards

- **Submission:** `input_id`, `input_type` (feedback / measurement), topic, accessible language/format, submitted time, responsible unit and participant visibility.
- **Feedback:** description, evidence, proposed remedy, triage and three-impact assessments, status, notices and contestation.
- **Measurement:** `measurement_id`, `case_or_intervention_ref`, instrument version, baseline/follow-up period, indicator definition, response, uncertainty, context and sampling/consent provenance.
- **Protection:** explicit purpose, applicable lawful basis, voluntary participation where relevant, minimization, access and retention controls, sensitive-data safeguards, ability to challenge inaccurate records, and separation of participant identity from analyses whenever feasible.

Human-centered measurement **must not be contingent on a person disclosing unnecessary identity information** or used to pressure people into positive reports. Record missing data and nonresponse. Do not conflate individual experience with population-wide causal proof.

## Human–AI collaboration

AI may help with language access, transcription, categorization, suggestion clustering and preliminary measurement quality checks under oversight. People define the questions and ethical boundaries, correct misclassifications, review harm signals and remain responsible for decisions. New AI or algorithm versions require documented testing, human approval and the possibility to roll back.

[NextResult's evaluation algorithm protocol](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextResult/EVALUATION_ALGORITHM.md) · [NextAgora Participatory Governance](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextAgora/discussions/participatory-governance/README.md) · [NextLife](https://github.com/human-centered-computing/nextlife-framework/blob/main/README.md)

## First feedback pilot

Java 21 / Spring Boot 3.5.16 API, PostgreSQL 16 and versioned database migration. NextID JWT signatures, issuer, expiry, subject and `nextvoice-api` audience are checked. Any authenticated participant may submit; all list/detail queries are owner-scoped. Anonymous requests are rejected and another participant's ID returns 404. Retried requests share an owner-scoped idempotency key; conflicting reuse is rejected. Input limits, pagination and no-store responses are applied; bodies and tokens are not logged.

The shared NextLife UI supplies a form, actual tracking number, personal list and detail in EN/TR/DE/AR with Arabic RTL. German long-form legacy landing content uses English fallback. This paragraph describes the original submission pilot; subsequent implemented stages are documented below. Attachments and autonomous AI are not implemented. Real data remains outside Git/images. Local tests are author verification, not independent acceptance or proof of production security.

```bash
# Product tests / artifact
mvn -B -f backend/pom.xml verify
# Reproducible Java 21 build, including tests
docker build -t hcc/nextvoice:local .
# Harran institution configuration
cd ../nextconfig/harran.edu.tr/NextVoice
./run.sh up -d --build
# Prepared direct Docker command
docker compose --env-file .runtime/deployment.env -f docker-compose.yml up -d --build
```

## NV-P02 — positive feedback and institution targets

Appreciation and thanks are first-class kinds. An authenticated author can optionally select an active institution unit/program; no selection uses the configured central pool. A safe destination snapshot appears on confirmation and own-record detail. This is qualitative feedback, not a satisfaction score.

Target lookup uses a dedicated client-credentials workload with `nextorg.routing.read`, NextOrg audience and institution scope. Author tokens are never forwarded. The workload has no identity-management or organization-write permission. Token caching is bounded, revoked tokens refresh once, redirects/response size are bounded, and lookup failure never silently changes a selected destination. Central intake remains independent of optional NextOrg availability.

Configuration: `NEXTORG_URL`, `NEXTVOICE_INSTITUTION_ID`, `NEXTVOICE_DEFAULT_POOL`, `NEXTORG_TOKEN_URL`, `NEXTORG_CLIENT_ID`, and private `NEXTORG_CLIENT_SECRET`. Generic central-only Compose can omit the directory settings; target lookup then reports unavailable. Harran settings and workload provisioning belong to NextConfig. V2 is forward-only; preserve applied V1 and take a private PostgreSQL backup before upgrading. Existing records default to central; retain stable pool IDs.

Automated verification: 18 backend tests and the shared 47-test UI suite. The institution deployment/live acceptance state and pinned source evidence are recorded in NextRoadmap NV-P02. Response/task/project workflows and independent acceptance remain separate stages.

## NextVoiceCenter

NextVoiceCenter at `/nextvoicecenter` is an operator workspace within this product, not a separate feedback database. Exact `nextvoice.center.view/create/assign/respond/resolve` permissions and institution scope govern the queue, registered-user on-behalf creation, unit dispatch, submitter-visible replies and explicit resolution. Revisions and per-action keys prevent lost updates/duplicate actions; resolved cases use the owner closure/review or renewed-review workflow before further changes. Original destinations and owner-only APIs remain intact.

Center-created records have immutable server-set `createdVia=NEXTVOICE_CENTER`, the verified operator as creator and the validated NextID user as owner. A separate read-only realm-user workload returns bounded ID/username/display-name search, never credentials. Beneficiaries see the automatic center label and action history in their own tracking; actor subjects remain internal audit data. Self submission cannot forge center provenance. Creator-key idempotency preserves legacy self retries. V3/V4 are forward-only migrations; back up before upgrading. NextTask/project integrations and independently verified outcomes remain later work.

### Center message recipients (2026-12-01)

The responsible selector prefers the current assignment, then the original submitted unit/program. Center may change it to an active NextOrg target. Direct response/resolution uses the user-visible message; forwarding uses a separate UNIT-addressed message. Owner history exposes routing status and target but redacts the unit-only body. Existing historical messages remain submitter-visible through migration V5. Unit messages are stored with the case/recipient snapshot; this does not send email or grant unit staff access.

### NextVoiceResponse / unit representatives

`/nextvoiceresponse` is a representative workspace of the NextVoice domain. Center manages registered NextID users under the exact `nextvoice.center.representatives` permission, plus Center view/institution scope. Active unit membership is a scoped resource authorization: it grants only that unit's currently assigned cases and support notes to Center, never institution-wide Center or identity-administrator access. Deactivation and reassignment are checked on each request. Support notes are CENTER-addressed and omitted from owner APIs. Other units' internal notes are not shown. Center retains user replies, assignment and final closure. V6 preserves membership state/version/audit and earlier case history. No email delivery is implied.

Run the existing NextVoice API/UI and NextLife portal Docker services; this workspace does not require a separate database or identity service. Reproducible local acceptance is provided by NextConfig `scripts/check-nextvoice-response.py`.

### Owner closure and usefulness pilot

Center resolve now proposes a solution and creates an owner closure request; it does not fabricate owner acceptance. Owners confirm or request review and may rate 1–10, decline or mark cannot-assess. Only verified registered human beneficiaries answer; Center cannot proxy the score. Rejection returns the case to review. Versioned requests and idempotent replies preserve history. Invitation/answer events are stored transactionally and delivered with a dedicated minimal client to NextResult; outages leave a durable pending outbox. V7 is forward-only; old resolved cases receive no invented consent or rating. NextProject source linking requires exact Center project permission and target permissions. See NextRoadmap NextVoice/LIFECYCLE-IMPLEMENTATION.md.

### Completed owner workspace (2026-12-01)

Own tracking supports title/description or exact tracking-number search, kind/state filters, last-activity ordering, owner-wide counts and direct record links. Pending closure invitations are highlighted. Open cases accept immutable owner follow-up notes; confirmed or legacy resolved cases can be reopened by their owner. Pending closure requests use the existing explicit confirm/review response instead. Original submissions and internal-message privacy remain intact.

An answered usefulness assessment can be corrected, declined, marked unable-to-assess or withdrawn by its registered human owner. Each amendment uses optimistic revision and idempotency, preserves private history and does not change closure consent. Transactional revision events update NextResult; withdrawn scores are excluded from current aggregates. NextResult ignores older revisions and accepts legacy events. History retention is disclosed; withdrawal is not erasure of the audit trail.

Forward migrations V8 (Voice) and V2 (Result) preserve legacy data and pending payloads. Deploy the updated NextResult receiver first, then Voice and the shared NextLife UI. Take private database backups and preserve volumes. Canonical workspace: `/nextvoice`; Center and representatives continue at `/nextvoicecenter` and `/nextvoiceresponse`. Institution Docker commands above remain valid. Run NextConfig `scripts/check-nextvoice-completion.py` for synthetic HTTPS verification. See NextRoadmap `NextVoice/COMPLETION.md` for executed evidence and limits.
