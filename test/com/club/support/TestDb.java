package com.club.support;

import com.club.util.DBUtil;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;

/**
 * 单元测试用数据库工具：
 *  - 所有测试只连 clubdb_test（由 test/db.properties 指定，测试类路径优先于 src/db.properties）；
 *  - resetSchema() 用项目自己的 sql/clubdb.sql 重建 clubdb_test 的表结构和初始数据，
 *    保证每个测试开始前数据都是干净的；
 *  - 测试里需要的活动/报名等数据通过下面的 insert/update 直接准备（夹具）。
 */
public final class TestDb {

    public static final String TEST_CATALOG = "clubdb_test";

    /** 测试库连接串，额外打开 allowMultiQueries 以便整段执行 schema 脚本。 */
    private static final String URL =
            "jdbc:mysql://localhost:3306/clubdb_test?useUnicode=true&characterEncoding=utf8"
                    + "&serverTimezone=Asia/Shanghai&useSSL=false&allowMultiQueries=true";
    private static final String USER = "hosp";
    private static final String PASSWORD = "hosp123456";

    private TestDb() {
    }

    public static Connection connect() throws SQLException {
        return java.sql.DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private static File schemaFile() {
        String[] candidates = {"sql/clubdb.sql", "../sql/clubdb.sql", "club/sql/clubdb.sql"};
        for (String c : candidates) {
            File f = new File(c);
            if (f.isFile()) {
                return f;
            }
        }
        throw new IllegalStateException("找不到 sql/clubdb.sql，请在 club 目录（模块根目录）下运行单元测试");
    }

    /** 用 sql/clubdb.sql 重建 clubdb_test 的全部表与初始数据。 */
    public static void resetSchema() {
        // 安全闸：确认 DBUtil 真的指向测试库，防止误把测试数据写进 clubdb 正式库
        try (Connection c = DBUtil.getConnection()) {
            String catalog = c.getCatalog();
            if (!TEST_CATALOG.equals(catalog)) {
                throw new IllegalStateException("单元测试必须连接 " + TEST_CATALOG
                        + "，但 DBUtil 当前连接的是：" + catalog + "（请检查 test/db.properties 是否在测试类路径最前面）");
            }
        } catch (SQLException e) {
            throw new RuntimeException("连接测试库失败：" + e.getMessage(), e);
        }

        try {
            String sql = new String(Files.readAllBytes(schemaFile().toPath()), StandardCharsets.UTF_8);
            sql = sql.replace("clubdb", TEST_CATALOG);
            // 脚本里 club_member / club_apply / announcement 用的是 CREATE TABLE IF NOT EXISTS，
            // 不会清掉上一轮测试留下的数据，这里先手动删表，保证每次 reset 都是干净状态。
            sql = "DROP TABLE IF EXISTS club_apply;\n"
                    + "DROP TABLE IF EXISTS club_member;\n"
                    + "DROP TABLE IF EXISTS announcement;\n" + sql;
            try (Connection c = connect(); Statement st = c.createStatement()) {
                st.execute(sql);
            }
        } catch (Exception e) {
            throw new RuntimeException("初始化测试库 " + TEST_CATALOG + " 失败", e);
        }
    }

    public static void update(String sql, Object... params) {
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public static int insert(String sql, Object... params) {
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, params);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public static int queryInt(String sql, Object... params) {
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public static String queryString(String sql, Object... params) {
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private static void bind(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }

    // ------------------------------------------------------------------
    // 夹具：未来时间 / 插入活动
    // ------------------------------------------------------------------

    public static Timestamp plusHours(int hours) {
        return new Timestamp(System.currentTimeMillis() + hours * 3600_000L);
    }

    public static Timestamp minusHours(int hours) {
        return new Timestamp(System.currentTimeMillis() - hours * 3600_000L);
    }

    /**
     * 插入一个测试活动，返回自增 id。活动时间与报名截止默认都在未来：
     * activity_time = now + 72h，reg_deadline = now + 24h。
     */
    public static int insertActivity(String title, String auditStatus, int status, int regOpen, int quota) {
        return insertActivity(title, auditStatus, status, regOpen, quota, plusHours(72), plusHours(24), "135790");
    }

    public static int insertActivity(String title, String auditStatus, int status, int regOpen,
                                     int quota, Timestamp activityTime, Timestamp regDeadline, String signCode) {
        return insert("INSERT INTO activity(club_id, title, content, location, activity_time, quota,"
                        + " reg_deadline, sign_code, reg_open, status, audit_status)"
                        + " VALUES (1, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                title, "单元测试用活动", "测试楼 101", activityTime, quota, regDeadline,
                signCode, regOpen, status, auditStatus);
    }
}
