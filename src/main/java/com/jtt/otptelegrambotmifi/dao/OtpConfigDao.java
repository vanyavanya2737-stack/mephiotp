package com.jtt.otptelegrambotmifi.dao;

import com.jtt.otptelegrambotmifi.entity.OtpConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class OtpConfigDao {

    private final JdbcTemplate jdbc;

    private static final RowMapper<OtpConfig> ROW_MAPPER = (rs, row) -> OtpConfig.builder()
            .id(rs.getLong("id"))
            .codeLength(rs.getInt("code_length"))
            .ttlSeconds(rs.getInt("ttl_seconds"))
            .build();

    public OtpConfig get() {
        return jdbc.queryForObject("SELECT * FROM otp_config LIMIT 1", ROW_MAPPER);
    }

    public void update(int codeLength, int ttlSeconds) {
        jdbc.update("UPDATE otp_config SET code_length = ?, ttl_seconds = ?", codeLength, ttlSeconds);
    }
}
