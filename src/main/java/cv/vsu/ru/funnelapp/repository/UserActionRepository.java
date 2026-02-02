package cv.vsu.ru.funnelapp.repository;

import cv.vsu.ru.funnelapp.model.UserAction;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

@Slf4j
@Repository
@RequiredArgsConstructor
public class UserActionRepository {

    private final JdbcTemplate clickHouseJdbcTemplate;

    /**
     * Вставка одной записи
     */
    public void insert(UserAction action) {
        String sql = """
                INSERT INTO user_actions
                (user_id, session_id, step_id, timestamp, os, device_type, android_version, ios_version)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        clickHouseJdbcTemplate.update(sql,
                action.getUserId(),
                action.getSessionId(),
                action.getStepId(),
                Timestamp.valueOf(action.getTimestamp()),
                action.getOs(),
                action.getDeviceType(),
                action.getAndroidVersion(),
                action.getIosVersion()
        );

        log.debug("Inserted user action: {}", action);
    }

    /**
     * Батчевая вставка (эффективнее для больших объёмов)
     */
    public void insertBatch(List<UserAction> actions) {
        String sql = """
                INSERT INTO user_actions 
                (user_id, session_id, step_id, timestamp, os, device_type, android_version, ios_version)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        clickHouseJdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                UserAction action = actions.get(i);
                ps.setString(1, action.getUserId());
                ps.setString(2, action.getSessionId());
                ps.setString(3, action.getStepId());
                ps.setTimestamp(4, Timestamp.valueOf(action.getTimestamp()));
                ps.setString(5, action.getOs());
                ps.setString(6, action.getDeviceType());
                ps.setString(7, action.getAndroidVersion());
                ps.setString(8, action.getIosVersion());
            }

            @Override
            public int getBatchSize() {
                return actions.size();
            }
        });

        log.info("Inserted batch of {} user actions", actions.size());
    }

    /**
     * Проверка подключения
     */
    public boolean testConnection() {
        try {
            Integer result = clickHouseJdbcTemplate.queryForObject("SELECT 1", Integer.class);
            log.info("ClickHouse connection test successful: {}", result);
            return result != null && result == 1;
        } catch (Exception e) {
            log.error("ClickHouse connection test failed", e);
            return false;
        }
    }

    /**
     * Получение количества записей
     */
    public long count() {
        String sql = "SELECT count() FROM user_actions";
        Long count = clickHouseJdbcTemplate.queryForObject(sql, Long.class);
        return count != null ? count : 0;
    }
}
