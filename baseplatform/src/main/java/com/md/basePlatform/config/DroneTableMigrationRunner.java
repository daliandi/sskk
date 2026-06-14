package com.md.basePlatform.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;
import java.util.List;

/**
 * 为已存在的 drone 表补齐后续版本新增的列，避免旧 SQLite / MySQL 库启动后查询报 “no such column”。
 */
@Component
@Order(0)
public class DroneTableMigrationRunner implements ApplicationRunner {

    private static final List<String> ADD_COLUMNS_SQL = Arrays.asList(
            "ALTER TABLE drone ADD COLUMN empty_weight_kg DOUBLE",
            "ALTER TABLE drone ADD COLUMN max_takeoff_weight_kg DOUBLE",
            "ALTER TABLE drone ADD COLUMN endurance_minutes INT",
            "ALTER TABLE drone ADD COLUMN battery_capacity_mah INT",
            "ALTER TABLE drone ADD COLUMN max_altitude_meters INT",
            "ALTER TABLE drone ADD COLUMN max_horizontal_speed_kmh DOUBLE",
            "ALTER TABLE drone ADD COLUMN camera_spec VARCHAR(256)",
            "ALTER TABLE drone ADD COLUMN wind_resistance_level INT"
    );

    private final DataSource dataSource;

    public DroneTableMigrationRunner(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void run(ApplicationArguments args) throws SQLException {
        try (Connection conn = dataSource.getConnection();
             Statement st = conn.createStatement()) {
            for (String sql : ADD_COLUMNS_SQL) {
                try {
                    st.execute(sql);
                } catch (SQLException e) {
                    if (!isDuplicateColumn(e)) {
                        throw e;
                    }
                }
            }
        }
    }

    private static boolean isDuplicateColumn(SQLException e) {
        if (e.getErrorCode() == 1060) {
            return true;
        }
        String m = e.getMessage();
        if (m == null) {
            return false;
        }
        String lower = m.toLowerCase();
        return lower.contains("duplicate column");
    }
}
