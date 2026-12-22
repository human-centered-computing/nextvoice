package org.hcc.nextvoice;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
class IndependentReviews {
    record Review(UUID id, UUID feedbackId, long version, long resolutionVersion, String reason, OffsetDateTime requestedAt) {}
    record Queue(List<Review> items, int page, int size, boolean hasNext) {}
    private record Case(String status, long version) {}
    private record Resolution(UUID id, long version) {}

    private static final String SELECT = """
        SELECT r.id, r.feedback_id, r.requested_case_version, e.case_version, r.reason, r.requested_at
        FROM voice_independent_reviews r
        JOIN voice_case_events e ON e.id = r.resolution_event_id AND e.feedback_id = r.feedback_id
        """;

    private final JdbcClient jdbc;
    private final CenterAuthorization authorization;

    IndependentReviews(JdbcClient jdbc, CenterAuthorization authorization) {
        this.jdbc = jdbc;
        this.authorization = authorization;
    }

    @Transactional
    public Review request(String owner, UUID id, UUID key, IndependentReviewApi.Request request) {
        String reason = request.reason().strip();
        if (reason.length() < 10) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "independent_review_reason_required");
        var current = jdbc.sql("""
                SELECT status, case_version FROM voice_feedback
                WHERE public_id = :id AND owner_subject = :owner FOR UPDATE
                """)
            .param("id", id).param("owner", owner)
            .query((row, index) -> new Case(row.getString(1), row.getLong(2))).optional()
            .orElseThrow(IndependentReviews::notFound);
        var prior = jdbc.sql(SELECT + " WHERE r.feedback_id = :id AND r.request_key = :key")
            .param("id", id).param("key", key).query(IndependentReviews::map).optional();
        if (prior.isPresent()) {
            Review saved = prior.get();
            if (saved.version() != request.version() || !saved.reason().equals(reason)) throw conflict();
            return saved;
        }
        if (!current.status().equals("RESOLVED") || current.version() != request.version()) throw conflict();
        var resolution = jdbc.sql("""
                SELECT id, case_version FROM voice_case_events
                WHERE feedback_id = :id AND operation = 'RESOLVED' AND origin = 'CENTER'
                ORDER BY case_version DESC FETCH FIRST 1 ROW ONLY
                """).param("id", id)
            .query((row, index) -> new Resolution(row.getObject(1, UUID.class), row.getLong(2))).optional()
            .orElseThrow(IndependentReviews::conflict);
        if (jdbc.sql("SELECT 1 FROM voice_independent_reviews WHERE resolution_event_id = :event")
                .param("event", resolution.id()).query(Integer.class).optional().isPresent()) throw conflict();
        UUID reviewId = UUID.randomUUID();
        var now = OffsetDateTime.now(ZoneOffset.UTC).truncatedTo(java.time.temporal.ChronoUnit.MICROS);
        jdbc.sql("""
                INSERT INTO voice_independent_reviews
                  (id, feedback_id, resolution_event_id, request_key, requested_case_version, reason, requested_at)
                VALUES (:review, :id, :event, :key, :version, :reason, :time)
                """).param("review", reviewId).param("id", id).param("event", resolution.id()).param("key", key)
            .param("version", request.version()).param("reason", reason).param("time", now).update();
        return new Review(reviewId, id, request.version(), resolution.version(), reason, now);
    }

    List<Review> history(String owner, UUID id) {
        var exists = jdbc.sql("SELECT 1 FROM voice_feedback WHERE public_id = :id AND owner_subject = :owner")
            .param("id", id).param("owner", owner).query(Integer.class).optional();
        if (exists.isEmpty()) throw notFound();
        return jdbc.sql(SELECT + """
                WHERE r.feedback_id = :id
                ORDER BY r.requested_at DESC, r.id DESC FETCH FIRST 50 ROWS ONLY
                """).param("id", id).query(IndependentReviews::map).list();
    }

    Queue queue(Jwt identity, int page, int size) {
        authorization.require(identity, "independent-review");
        if (page < 0 || page > 10000 || size < 1 || size > 50)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid_independent_review_page");
        String actor = identity.getSubject();
        var rows = jdbc.sql(SELECT + """
                JOIN voice_feedback f ON f.public_id = r.feedback_id
                WHERE f.owner_subject <> :actor AND f.created_by_subject <> :actor
                  AND NOT EXISTS (
                    SELECT 1 FROM voice_case_events involved
                    WHERE involved.feedback_id = r.feedback_id AND involved.actor_subject = :actor
                      AND involved.operation IN ('RESPONDED', 'RESOLVED') AND involved.origin IN ('CENTER', 'UNIT')
                  )
                ORDER BY r.requested_at DESC, r.id DESC
                LIMIT :limit OFFSET :offset
                """).param("actor", actor).param("limit", size + 1).param("offset", page * size)
            .query(IndependentReviews::map).list();
        return new Queue(List.copyOf(rows.subList(0, Math.min(rows.size(), size))), page, size, rows.size() > size);
    }

    private static Review map(java.sql.ResultSet row, int index) throws java.sql.SQLException {
        return new Review(row.getObject("id", UUID.class), row.getObject("feedback_id", UUID.class),
            row.getLong("requested_case_version"), row.getLong("case_version"), row.getString("reason"),
            row.getObject("requested_at", OffsetDateTime.class));
    }

    private static ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "feedback_not_found");
    }

    private static ResponseStatusException conflict() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "independent_review_unavailable_or_case_changed");
    }
}
