package com.vocabcheckin.db;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * 数据库初始化器：启动时自动确保 vocab_checkin 数据库与 words 表存在。
 */
public final class DbInitializer {
    private static final String CREATE_DB =
            "CREATE DATABASE IF NOT EXISTS vocab_checkin DEFAULT CHARACTER SET utf8mb4";
    private static final String CREATE_TABLE =
            "CREATE TABLE IF NOT EXISTS words (" +
            "id INT AUTO_INCREMENT PRIMARY KEY, " +
            "english VARCHAR(100) NOT NULL UNIQUE, " +
            "chinese VARCHAR(255) NOT NULL, " +
            "mastered TINYINT(1) NOT NULL DEFAULT 0, " +
            "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";

    private DbInitializer() {
    }

    /**
     * 检查并初始化数据库与数据表。
     *
     * @throws SQLException 驱动缺失、账号密码错误或建表失败时抛出
     */
    public static void initialize() throws SQLException {
        try (Connection conn = DBUtil.getConnection();
             Statement st = conn.createStatement()) {
            st.execute(CREATE_TABLE);
            return;
        } catch (SQLException e) {
            // MySQL 错误码 1049：数据库尚不存在，先建库再建表
            if (e.getErrorCode() != 1049 && !String.valueOf(e.getMessage()).contains("Unknown database")) {
                throw e;
            }
        }
        try (Connection root = DBUtil.getRootConnection();
             Statement st = root.createStatement()) {
            st.execute(CREATE_DB);
            st.execute("USE vocab_checkin");
            st.execute(CREATE_TABLE);
        }
    }
}
