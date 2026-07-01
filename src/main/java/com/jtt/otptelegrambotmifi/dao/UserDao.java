package com.jtt.otptelegrambotmifi.dao;

import com.jtt.otptelegrambotmifi.entity.User;
import com.jtt.otptelegrambotmifi.enums.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class UserDao {

    private final JdbcTemplate jdbc;

    private static final RowMapper<User> ROW_MAPPER = (rs, row) -> User.builder()
            .id(rs.getLong("id"))
            .login(rs.getString("login"))
            .passwordHash(rs.getString("password_hash"))
            .role(Role.valueOf(rs.getString("role")))
            .email(rs.getString("email"))
            .phone(rs.getString("phone"))
            .telegramChatId(rs.getString("telegram_chat_id"))
            .build();

    public User save(User user) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO users (login, password_hash, role, email, phone, telegram_chat_id) " +
                    "VALUES (?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, user.getLogin());
            ps.setString(2, user.getPasswordHash());
            ps.setString(3, user.getRole().name());
            ps.setString(4, user.getEmail());
            ps.setString(5, user.getPhone());
            ps.setString(6, user.getTelegramChatId());
            return ps;
        }, keyHolder);
        user.setId(((Number) keyHolder.getKeys().get("id")).longValue());
        return user;
    }

    public Optional<User> findByLogin(String login) {
        List<User> result = jdbc.query(
                "SELECT * FROM users WHERE login = ?", ROW_MAPPER, login);
        return result.stream().findFirst();
    }

    public boolean existsByRole(Role role) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM users WHERE role = ?", Integer.class, role.name());
        return count != null && count > 0;
    }

    public List<User> findAllNonAdmins() {
        return jdbc.query(
                "SELECT * FROM users WHERE role != 'ADMIN'", ROW_MAPPER);
    }

    public Optional<User> findById(Long id) {
        List<User> result = jdbc.query(
                "SELECT * FROM users WHERE id = ?", ROW_MAPPER, id);
        return result.stream().findFirst();
    }

    public void deleteById(Long id) {
        jdbc.update("DELETE FROM users WHERE id = ?", id);
    }
}
