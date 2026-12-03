package com.course.app.idempotency;

import com.course.app.scooter.ScooterDto;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.function.Supplier;

@Service
public class IdempotencyService {

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    public IdempotencyService(JdbcTemplate jdbcTemplate, ObjectMapper objectMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public ResponseEntity<?> execute(
            String userId,
            String idempotencyKey,
            Supplier<ResponseEntity<ScooterDto>> action) {
        jdbcTemplate.query(
                "SELECT pg_advisory_xact_lock(hashtext(?), hashtext(?))",
                resultSet -> null,
                userId,
                idempotencyKey);

        StoredResponse storedResponse = jdbcTemplate.query(
                """
                SELECT http_status, response_body
                FROM idempotency_records
                WHERE user_id = ? AND idempotency_key = ?
                """,
                resultSet -> resultSet.next()
                        ? new StoredResponse(resultSet.getInt("http_status"), resultSet.getString("response_body"))
                        : null,
                userId,
                idempotencyKey);
        if (storedResponse != null) {
            return ResponseEntity.status(storedResponse.httpStatus())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(storedResponse.responseBody());
        }

        ResponseEntity<ScooterDto> response = action.get();
        if (response.getStatusCode().value() < 500) {
            String responseBody = serialize(response.getBody());
            jdbcTemplate.update(
                    """
                    INSERT INTO idempotency_records
                        (user_id, idempotency_key, http_status, response_body, created_at)
                    VALUES (?, ?, ?, ?, CURRENT_TIMESTAMP)
                    """,
                    userId,
                    idempotencyKey,
                    response.getStatusCode().value(),
                    responseBody);
        }
        return response;
    }

    private String serialize(ScooterDto responseBody) {
        try {
            return objectMapper.writeValueAsString(responseBody);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not serialize idempotent response", exception);
        }
    }

    private record StoredResponse(int httpStatus, String responseBody) {
    }
}
