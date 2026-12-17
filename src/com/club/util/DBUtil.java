package com.club.util;

import org.apache.commons.dbcp2.BasicDataSource;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * 数据库工具类：
 * 1. 读取 WEB-INF/db.properties 配置；
 * 2. 使用 DBCP 连接池（commons-dbcp2）管理连接；
 * 3. 基于原生 JDBC 提供统一的 queryOne / queryList / update 与事务模板。
 *    行映射用反射按列名（驼峰）调用 setter，无需第三方 ORM。
 */
public class DBUtil {

    private static final BasicDataSource DS = buildDataSource();

    private static BasicDataSource buildDataSource() {
        Properties props = new Properties();
        try (InputStream in = DBUtil.class.getClassLoader()
                .getResourceAsStream("db.properties")) {
            props.load(in);
        } catch (IOException e) {
            throw new RuntimeException("读取 db.properties 失败", e);
        }
        BasicDataSource ds = new BasicDataSource();
        ds.setDriverClassName(props.getProperty("driver"));
        ds.setUrl(props.getProperty("url"));
        ds.setUsername(props.getProperty("username"));
        ds.setPassword(props.getProperty("password"));
        ds.setInitialSize(2);
        ds.setMaxTotal(20);
        ds.setMaxIdle(8);
        ds.setMinIdle(2);
        ds.setMaxWaitMillis(5000);
        return ds;
    }

    /** 从池中获取连接。 */
    public static Connection getConnection() throws SQLException {
        return DS.getConnection();
    }

    /** 归还连接到池（连接池模式下 close 即归还）。 */
    public static void close(Connection conn) {
        if (conn != null) {
            try { conn.close(); } catch (SQLException ignored) { }
        }
    }

    /** 查询单条。 */
    public static <T> T queryOne(String sql, Class<T> type, Object... params) {
        try (Connection c = getConnection()) {
            return queryOne(c, sql, type, params);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public static <T> T queryOne(Connection c, String sql, Class<T> type, Object... params) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    // 标量查询（COUNT 等）：直接取首列，不走 Bean 反射
                    Object v = rs.getObject(1);
                    if (type == Integer.class) return (T) Integer.valueOf(v == null ? 0 : ((Number) v).intValue());
                    if (type == Long.class) return (T) Long.valueOf(v == null ? 0 : ((Number) v).longValue());
                    if (type == String.class) return (T) (v == null ? null : v.toString());
                    return mapRow(rs, type);
                }
            }
        }
        return null;
    }

    /** 查询多条。 */
    public static <T> List<T> queryList(String sql, Class<T> type, Object... params) {
        try (Connection c = getConnection()) {
            return queryList(c, sql, type, params);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public static <T> List<T> queryList(Connection c, String sql, Class<T> type, Object... params) throws SQLException {
        List<T> list = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    // 数组查询（Object[]）：按列直接取值，不走 Bean 反射
                    if (type == Object[].class) {
                        ResultSetMetaData md = rs.getMetaData();
                        Object[] row = new Object[md.getColumnCount()];
                        for (int i = 1; i <= md.getColumnCount(); i++) row[i - 1] = rs.getObject(i);
                        list.add((T) row);
                    } else {
                        list.add(mapRow(rs, type));
                    }
                }
            }
        }
        return list;
    }

    /** 更新影响行数。 */
    public static int update(String sql, Object... params) {
        try (Connection c = getConnection()) {
            return update(c, sql, params);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public static int update(Connection c, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            return ps.executeUpdate();
        }
    }

    /** 事务模板：conn 由调用方持有，异常回滚。 */
    public interface TxWork {
        int run(Connection c) throws SQLException;
    }

    public static int doInTransaction(TxWork work) {
        Connection c = null;
        try {
            c = getConnection();
            c.setAutoCommit(false);
            int rows = work.run(c);
            c.commit();
            return rows;
        } catch (SQLException e) {
            rollbackQuietly(c);
            throw new RuntimeException(e);
        } finally {
            DBUtil.close(c);
        }
    }

    private static void rollbackQuietly(Connection c) {
        if (c != null) {
            try { c.rollback(); } catch (SQLException ignored) { }
        }
    }

    private static void bind(PreparedStatement ps, Object... params) throws SQLException {
        if (params == null) return;
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }

    /** 反射行映射：列名转驼峰后调用 setter。 */
    private static <T> T mapRow(ResultSet rs, Class<T> type) throws SQLException {
        try {
            T bean = type.getDeclaredConstructor().newInstance();
            ResultSetMetaData md = rs.getMetaData();
            for (int i = 1; i <= md.getColumnCount(); i++) {
                String col = md.getColumnLabel(i);
                // 列名转驼峰：activity_time -> activityTime（下划线后字母大写）
                StringBuilder sb = new StringBuilder();
                boolean upper = true;
                for (int ci = 0; ci < col.length(); ci++) {
                    char ch = col.charAt(ci);
                    if (ch == '_') { upper = true; continue; }
                    sb.append(upper ? Character.toUpperCase(ch) : ch);
                    upper = false;
                }
                String setterName = "set" + sb;
                Object value = rs.getObject(i);
                if (value == null) continue;
                for (Method m : type.getMethods()) {
                    if (!m.getName().equals(setterName) || m.getParameterCount() != 1) continue;
                    Class<?> paramType = m.getParameterTypes()[0];
                    if (value instanceof Number && (paramType.isPrimitive() || isWrapper(paramType))) {
                        value = coerceNumber((Number) value, paramType);
                    }
                    // TINYINT(1) 列经 JDBC 返回 Boolean，实体字段为 Integer
                    if (value instanceof Boolean && (paramType == Integer.class || paramType == int.class)) {
                        value = ((Boolean) value) ? 1 : 0;
                    }
                    if (!paramType.isAssignableFrom(value.getClass())) continue;
                    m.invoke(bean, value);
                    break;
                }
            }
            return bean;
        } catch (ReflectiveOperationException e) {
            throw new SQLException("行映射失败: " + e.getMessage(), e);
        }
    }

    private static boolean isWrapper(Class<?> t) {
        return t == Integer.class || t == Long.class || t == Short.class
                || t == Byte.class || t == Double.class || t == Float.class;
    }

    private static Object coerceNumber(Number n, Class<?> target) {
        if (target == int.class || target == Integer.class) return n.intValue();
        if (target == long.class || target == Long.class) return n.longValue();
        if (target == short.class || target == Short.class) return n.shortValue();
        if (target == byte.class || target == Byte.class) return n.byteValue();
        if (target == double.class || target == Double.class) return n.doubleValue();
        if (target == float.class || target == Float.class) return n.floatValue();
        return n;
    }
}
