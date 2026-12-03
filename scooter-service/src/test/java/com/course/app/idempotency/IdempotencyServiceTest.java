package com.course.app.idempotency;

import com.course.app.scooter.ScooterDto;
import com.course.app.scooter.ScooterStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class IdempotencyServiceTest {

    @Test
    void replaysSuccessfulResponsePerUserWithoutRepeatingCreation() throws Exception {
        InMemoryIdempotencyJdbcTemplate jdbcTemplate = new InMemoryIdempotencyJdbcTemplate();
        IdempotencyService service = new IdempotencyService(jdbcTemplate, new ObjectMapper());
        AtomicInteger creationCalls = new AtomicInteger();
        ScooterDto scooter = new ScooterDto(
                17L, "SC-17", "Model X", 90, new BigDecimal("0.25"), ScooterStatus.AVAILABLE);

        ResponseEntity<?> first = service.execute(
                "alice", "request-1", () -> {
                    creationCalls.incrementAndGet();
                    return ResponseEntity.created(java.net.URI.create("/api/scooters/17")).body(scooter);
                });
        ResponseEntity<?> replay = service.execute(
                "alice", "request-1", () -> {
                    creationCalls.incrementAndGet();
                    return ResponseEntity.created(java.net.URI.create("/api/scooters/18")).body(scooter);
                });
        ResponseEntity<?> anotherUser = service.execute(
                "bob", "request-1", () -> {
                    creationCalls.incrementAndGet();
                    return ResponseEntity.created(java.net.URI.create("/api/scooters/19")).body(scooter);
                });

        assertEquals(2, creationCalls.get());
        assertEquals(201, first.getStatusCode().value());
        assertEquals(201, replay.getStatusCode().value());
        assertEquals(new ObjectMapper().writeValueAsString(scooter), replay.getBody());
        assertEquals(201, anotherUser.getStatusCode().value());
        assertEquals(2, jdbcTemplate.records.size());
    }

    @Test
    void doesNotPersistServerErrorResponses() {
        InMemoryIdempotencyJdbcTemplate jdbcTemplate = new InMemoryIdempotencyJdbcTemplate();
        IdempotencyService service = new IdempotencyService(jdbcTemplate, new ObjectMapper());
        AtomicInteger calls = new AtomicInteger();
        ScooterDto scooter = new ScooterDto(
                17L, "SC-17", "Model X", 90, new BigDecimal("0.25"), ScooterStatus.AVAILABLE);

        for (int attempt = 0; attempt < 2; attempt++) {
            service.execute("alice", "failing-request", () -> {
                calls.incrementAndGet();
                return ResponseEntity.internalServerError().body(scooter);
            });
        }

        assertEquals(2, calls.get());
        assertEquals(0, jdbcTemplate.records.size());
    }

    private static final class InMemoryIdempotencyJdbcTemplate extends JdbcTemplate {
        private final Map<Key, StoredResponse> records = new HashMap<>();

        @Override
        public <T> T query(String sql, ResultSetExtractor<T> extractor, Object... args)
                throws DataAccessException {
            if (sql.startsWith("SELECT pg_advisory_xact_lock")) {
                return null;
            }

            StoredResponse stored = records.get(new Key((String) args[0], (String) args[1]));
            ResultSet resultSet = mock(ResultSet.class);
            try {
                when(resultSet.next()).thenReturn(stored != null);
                if (stored != null) {
                    when(resultSet.getInt("http_status")).thenReturn(stored.status());
                    when(resultSet.getString("response_body")).thenReturn(stored.body());
                }
                return extractor.extractData(resultSet);
            } catch (SQLException exception) {
                throw new IllegalStateException(exception);
            }
        }

        @Override
        public int update(String sql, Object... args) throws DataAccessException {
            records.put(
                    new Key((String) args[0], (String) args[1]),
                    new StoredResponse((Integer) args[2], (String) args[3]));
            return 1;
        }
    }

    private record Key(String userId, String idempotencyKey) {
    }

    private record StoredResponse(int status, String body) {
    }
}
