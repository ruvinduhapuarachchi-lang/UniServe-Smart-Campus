package com.uniserve.audit;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class AuditService {

    private final JdbcTemplate db;

    public AuditService(JdbcTemplate db) {
        this.db = db;
    }

    // Other modules call this after an important action
    public void log(Integer userId, String action, String details) {
        db.update("INSERT INTO audit_logs (user_id, action, details) VALUES (?, ?, ?)",
                userId, action, details);
    }

    public List<Map<String, Object>> latest() {
        return db.queryForList("""
                SELECT a.log_id AS logId, a.user_id AS userId, a.action, a.details AS target,
                       DATE_FORMAT(a.created_at, '%Y-%m-%dT%H:%i:%s') AS at, u.full_name AS userName
                FROM audit_logs a
                LEFT JOIN users u ON u.user_id = a.user_id
                ORDER BY a.log_id DESC
                LIMIT 100
                """);
    }
}
