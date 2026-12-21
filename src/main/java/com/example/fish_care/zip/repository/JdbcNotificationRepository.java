package com.example.fish_care.zip.repository;

import com.example.fish_care.zip.model.Notification;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class JdbcNotificationRepository implements NotificationRepository {

    private static final RowMapper<Notification> NOTIFICATION_MAPPER = (rs, rowNum) -> {
        Notification n = new Notification();
        n.setId(rs.getInt("id"));
        n.setOwnerId(rs.getInt("owner_id"));
        n.setMessage(rs.getString("message"));
        n.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        n.setRead(rs.getBoolean("is_read"));
        return n;
    };

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert insert;

    public JdbcNotificationRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.insert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("notification")
                .usingGeneratedKeyColumns("id");
    }

    @Override
    public Notification create(Notification notification) {
        if(notification.getCreatedAt() == null)
            notification.setCreatedAt(LocalDateTime.now());
        Map<String, Object> params = new HashMap<>();
        params.put("owner_id", notification.getOwnerId());
        params.put("message", notification.getMessage());
        params.put("created_at", Timestamp.valueOf(notification.getCreatedAt()));
        params.put("is_read", notification.isRead());

        Number key = insert.executeAndReturnKey(params);
        notification.setId(key.intValue());
        return notification;
    }

    @Override
    public Optional<Notification> findById(int id) {
        return jdbcTemplate.query(
                        "SELECT * FROM notification WHERE id = ?", NOTIFICATION_MAPPER, id)
                .stream().findFirst();
    }

    @Override
    public List<Notification> findByOwnerId(int ownerId) {
        return jdbcTemplate.query(
                "SELECT * FROM notification WHERE owner_id = ? ORDER BY created_at DESC, id DESC",
                NOTIFICATION_MAPPER, ownerId);
    }

    @Override
    public int countUnreadByOwnerId(int ownerId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM notification WHERE owner_id = ? AND is_read = FALSE",
                Integer.class, ownerId);
        return count == null ? 0 : count;
    }

    @Override
    public boolean markAsRead(int id) {
        return jdbcTemplate.update(
                "UPDATE notification SET is_read = TRUE WHERE id = ?", id) > 0;
    }

    @Override
    public int markAllAsRead(int ownerId) {
        return jdbcTemplate.update(
                "UPDATE notification SET is_read = TRUE WHERE owner_id = ? AND is_read = FALSE", ownerId);
    }
}
