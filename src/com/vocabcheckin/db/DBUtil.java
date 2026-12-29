package com.vocabcheckin.db;

import java.io.FileInputStream;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * 数据库连接工具类：负责加载 MySQL JDBC 驱动、读取 db.properties 配置、
 * 获取/关闭 Connection 资源。所有 DAO 通过本类统一获取连接。
 */
public final class DBUtil {
    private static String driver = "com.mysql.cj.jdbc.Driver";
    private static String url;
    private static String rootUrl;
    private static String database = "vocab_checkin";
    private static String user = "root";
    private static String password = "";
    private static boolean preview = false;
    private static boolean driverLoaded = false;

    private DBUtil() {
    }

    /**
     * 初始化配置。默认连接本机 MySQL；传入 --preview 时改用内嵌 H2 的 MySQL 兼容模式，
     * 便于未配置 MySQL 密码时预览界面与演示 SQL 流程。
     *
     * @param args 程序启动参数
     */
    public static void configure(String[] args) {
        preview = args != null && args.length > 0 && "--preview".equalsIgnoreCase(args[0]);
        Properties props = new Properties();
        try {
            InputStream in = new FileInputStream("db.properties");
            try (in) {
                props.load(in);
            }
        } catch (Exception ignored) {
            InputStream cp = DBUtil.class.getClassLoader().getResourceAsStream("db.properties");
            if (cp != null) {
                try (cp) {
                    props.load(cp);
                } catch (Exception ignored2) {
                    // 使用下方默认配置
                }
            }
        }
        database = props.getProperty("db.database", database);
        user = props.getProperty("db.user", user);
        password = props.getProperty("db.password", "");

        if (preview) {
            driver = "org.h2.Driver";
            url = "jdbc:h2:file:./data/vocab_checkin_preview;MODE=MySQL;DATABASE_TO_LOWER=TRUE";
            rootUrl = url;
            user = "sa";
            password = "";
        } else {
            driver = props.getProperty("db.driver", driver);
            url = props.getProperty("db.url",
                    "jdbc:mysql://127.0.0.1:3306/" + database
                            + "?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai"
                            + "&useSSL=false&allowPublicKeyRetrieval=true");
            rootUrl = props.getProperty("db.rootUrl",
                    "jdbc:mysql://127.0.0.1:3306/?useUnicode=true&characterEncoding=utf8"
                            + "&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true");
        }
    }

    /** 加载 JDBC 驱动，程序启动时执行一次 */
    public static void loadDriver() throws SQLException {
        if (!driverLoaded) {
            try {
                Class.forName(driver);
                driverLoaded = true;
            } catch (ClassNotFoundException e) {
                throw new SQLException("未找到 JDBC 驱动：" + driver + "，请确认 lib 目录包含对应驱动包", e);
            }
        }
    }

    /** @return 目标业务库连接 */
    public static Connection getConnection() throws SQLException {
        loadDriver();
        return DriverManager.getConnection(url, user, password);
    }

    /** @return 未指定业务库的连接，用于首次自动建库 */
    public static Connection getRootConnection() throws SQLException {
        loadDriver();
        return DriverManager.getConnection(rootUrl, user, password);
    }

    /** @return 状态栏显示的数据库说明 */
    public static String getDescription() {
        return preview ? "H2 预览模式（MySQL 兼容）" : "MySQL + JDBC";
    }

    public static boolean isPreview() {
        return preview;
    }

    /** 统一关闭 Connection / PreparedStatement / ResultSet 等资源 */
    public static void close(AutoCloseable... resources) {
        if (resources == null) {
            return;
        }
        for (AutoCloseable res : resources) {
            if (res != null) {
                try {
                    res.close();
                } catch (Exception e) {
                    System.err.println("[资源关闭警告] " + e.getMessage());
                }
            }
        }
    }
}
