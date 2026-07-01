package com.jtt.otptelegrambotmifi.dao;

import com.jtt.otptelegrambotmifi.entity.OtpCode;
import com.jtt.otptelegrambotmifi.enums.OtpStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class OtpCodeDao {

    private final JdbcTemplate jdbc;

    private static final RowMapper<OtpCode> ROW_MAPPER = (rs, row) -> OtpCode.builder()
            .id(rs.getLong("id"))
            .userId(rs.getLong("user_id"))
            .operationId(rs.getString("operation_id"))
            .code(rs.getString("code"))
            .status(OtpStatus.valueOf(rs.getString("status")))
            .createdAt(rs.getTimestamp("created_at").toLocalDateTime())
            .expiresAt(rs.getTimestamp("expires_at").toLocalDateTime())
            .build();

    public OtpCode save(OtpCode otpCode) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO otp_codes (user_id, operation_id, code, status, created_at, expires_at) " +
                    "VALUES (?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, otpCode.getUserId());
            ps.setString(2, otpCode.getOperationId());
            ps.setString(3, otpCode.getCode());
            ps.setString(4, otpCode.getStatus().name());
            ps.setTimestamp(5, Timestamp.valueOf(otpCode.getCreatedAt()));
            ps.setTimestamp(6, Timestamp.valueOf(otpCode.getExpiresAt()));
            return ps;
        }, keyHolder);
        otpCode.setId(((Number) keyHolder.getKeys().get("id")).longValue());
        return otpCode;
    }

    public Optional<OtpCode> findActiveByUserAndOperation(Long userId, String operationId) {
        List<OtpCode> result = jdbc.query(
                "SELECT * FROM otp_codes WHERE user_id = ? AND operation_id = ? AND status = 'ACTIVE'",
                ROW_MAPPER, userId, operationId);
        return result.stream().findFirst();
    }

    public void updateStatus(Long id, OtpStatus status) {
        jdbc.update("UPDATE otp_codes SET status = ? WHERE id = ?", status.name(), id);
    }

    public int expireOverdue() {
        return jdbc.update(
                "UPDATE otp_codes SET status = 'EXPIRED' " +
                "WHERE status = 'ACTIVE' AND expires_at < NOW()");
    }

    public void deleteByUserId(Long userId) {
        jdbc.update("DELETE FROM otp_codes WHERE user_id = ?", userId);
    }
}
