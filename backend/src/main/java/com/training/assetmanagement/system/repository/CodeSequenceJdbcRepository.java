package com.training.assetmanagement.system.repository;

import com.training.assetmanagement.system.domain.SequenceKey;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.UUID;

// JDBC: Lỗi một câu không làm hỏng phiền Hibernate; chạy chung giao dịch đang mở
@Repository
@RequiredArgsConstructor
public class CodeSequenceJdbcRepository {

    public static final int FIRST_VALUE = 1;

    private static final String EXISTS = """
        SELECT COUNT(*) FROM code_sequences WHERE sequence_key = :key
        """;
    // Chỉ bỏ qua đúng trường hợp trùng khóa; CHECK sai định dạng vẫn ném (INSERT IGNORE sẽ nuốt)
    private static final String INSERT_IF_ABSENT = """
        INSERT INTO code_sequences (id, sequence_key, next_value, updated_at)
        VALUES (:id, :key, :firstValue, :now)
        ON DUPLICATE KEY UPDATE sequence_key = sequence_key
        """;
    private static final String LOCK_NEXT_VALUE = """
        SELECT next_value FROM code_sequences WHERE sequence_key = :key FOR UPDATE
        """;
    private static final String ADVANCE = """
        UPDATE code_sequences SET next_value = :nextValue, updated_at = :now WHERE sequence_key = :key
        """;

    private final JdbcClient jdbcClient;

    // Đọc thường: Không khóa, không khóa khe
    public boolean exists(SequenceKey key) {
        return jdbcClient.sql(EXISTS)
            .param("key", key.value())
            .query(Long.class)
            .single() > 0;
    }

    public void insertIfAbsent(UUID id, SequenceKey key, LocalDateTime now) {
        jdbcClient.sql(INSERT_IF_ABSENT)
            .param("id", id.toString())
            .param("key", key.value())
            .param("firstValue", FIRST_VALUE)
            .param("now", now)
            .update();
    }

    // Dòng chắc chắn có -> chỉ khóa bản ghi
    public int lockNextValue(SequenceKey key) {
        return jdbcClient.sql(LOCK_NEXT_VALUE)
            .param("key", key.value())
            .query(Integer.class)
            .single();
    }

    public void advance(SequenceKey key, int nextValue, LocalDateTime now) {
        int updated = jdbcClient.sql(ADVANCE)
            .param("nextValue", nextValue)
            .param("now", now)
            .param("key", key.value())
            .update();
        if (updated != 1) {
            throw new IllegalStateException("Code sequence " + key.value() + " was not advanced");
        }
    }
}
