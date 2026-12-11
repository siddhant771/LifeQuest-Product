package com.lifequest.achievement.service;

import com.lifequest.achievement.dto.AchievementResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class AchievementService {
    private final JdbcTemplate jdbc;

    public AchievementService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional
    public void evaluate(UUID userId) {
        int missions = jdbc.queryForObject(
                "SELECT COUNT(*) FROM xp_ledger WHERE user_id = ?", Integer.class, userId);
        int xp = jdbc.queryForObject(
                "SELECT COALESCE(SUM(points), 0) FROM xp_ledger WHERE user_id = ?", Integer.class, userId);

        List<Map<String, Object>> definitions = jdbc.queryForList(
                "SELECT achievement_key, metric, threshold FROM achievement_definitions");
        for (Map<String, Object> definition : definitions) {
            String metric = (String) definition.get("metric");
            int threshold = ((Number) definition.get("threshold")).intValue();
            int current = "XP".equals(metric) ? xp : missions;
            if (current >= threshold) {
                jdbc.update("""
                        INSERT INTO user_achievements (user_id, achievement_key)
                        VALUES (?, ?)
                        ON CONFLICT (user_id, achievement_key) DO NOTHING
                        """, userId, definition.get("achievement_key"));
            }
        }
    }

    @Transactional(readOnly = true)
    public List<AchievementResponse> list(UUID userId) {
        int missions = jdbc.queryForObject(
                "SELECT COUNT(*) FROM xp_ledger WHERE user_id = ?", Integer.class, userId);
        int xp = jdbc.queryForObject(
                "SELECT COALESCE(SUM(points), 0) FROM xp_ledger WHERE user_id = ?", Integer.class, userId);

        Map<String, String> unlocked = jdbc.query(
                "SELECT achievement_key, CAST(unlocked_at AS VARCHAR) AS unlocked_at FROM user_achievements WHERE user_id = ?",
                rs -> {
                    Map<String, String> result = new java.util.HashMap<>();
                    while (rs.next()) result.put(rs.getString("achievement_key"), rs.getString("unlocked_at"));
                    return result;
                }, userId);

        return jdbc.query("""
                SELECT achievement_key, title, description, icon, metric, threshold
                FROM achievement_definitions ORDER BY sort_order
                """, (rs, row) -> {
            String key = rs.getString("achievement_key");
            int current = "XP".equals(rs.getString("metric")) ? xp : missions;
            String unlockedAt = unlocked.get(key);
            return new AchievementResponse(
                    key, rs.getString("title"), rs.getString("description"), rs.getString("icon"),
                    rs.getInt("threshold"), current, unlockedAt != null, unlockedAt
            );
        });
    }
}
