package com.example.score.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * MySQL 8 数据库连接工具（JavaEE8 / Tomcat9 环境）。
 *
 * <p>默认连接本机 3306 端口的 {@code student_score} 数据库，
 * 连接参数可通过 JVM 参数或环境变量覆盖，避免把密码写死在代码里：</p>
 * <ul>
 *   <li>{@code -Dscore.db.url=...} / 环境变量 {@code SCORE_DB_URL}</li>
 *   <li>{@code -Dscore.db.user=...} / 环境变量 {@code SCORE_DB_USER}</li>
 *   <li>{@code -Dscore.db.password=...} / 环境变量 {@code SCORE_DB_PASSWORD}</li>
 * </ul>
 *
 * <p>URL 中的 {@code createDatabaseIfNotExist=true} 让第一次启动时自动创建数据库；
 * 表结构由 {@link DatabaseInitializer} 执行 schema.sql 创建。</p>
 */
public final class Database {
    private static final String DEFAULT_URL =
            "jdbc:mysql://127.0.0.1:3306/student_score"
                    + "?useUnicode=true&characterEncoding=UTF-8"
                    + "&useSSL=false&allowPublicKeyRetrieval=true"
                    + "&serverTimezone=Asia/Shanghai"
                    + "&createDatabaseIfNotExist=true";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "2562498065r";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("未找到 MySQL JDBC 驱动: " + e.getMessage());
        }
    }

    private Database() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url(), user(), password());
    }

    public static String url() {
        return firstNonBlank(System.getProperty("score.db.url"),
                System.getenv("SCORE_DB_URL"), DEFAULT_URL);
    }

    public static String user() {
        return firstNonBlank(System.getProperty("score.db.user"),
                System.getenv("SCORE_DB_USER"), DEFAULT_USER);
    }

    public static String password() {
        return firstNonBlank(System.getProperty("score.db.password"),
                System.getenv("SCORE_DB_PASSWORD"), DEFAULT_PASSWORD);
    }

    private static String firstNonBlank(String a, String b, String defaultValue) {
        if (a != null && !a.isBlank()) {
            return a;
        }
        if (b != null && !b.isBlank()) {
            return b;
        }
        return defaultValue;
    }
}
