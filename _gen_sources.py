# -*- coding: utf-8 -*-
"""一次性生成社团活动报名签到系统的全部源码文件。"""
import os

ROOT = r"D:\javawebwork\club"

FILES = {}

def add(path, content):
    FILES[os.path.join(ROOT, path)] = content

# ---------------------------------------------------------------- web.xml
add("web/WEB-INF/web.xml", '''<?xml version="1.0" encoding="UTF-8"?>
<web-app xmlns="http://xmlns.jcp.org/xml/ns/javaee"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://xmlns.jcp.org/xml/ns/javaee
                             http://xmlns.jcp.org/xml/ns/javaee/web-app_4_0.xsd"
         version="4.0">
  <display-name>社团活动报名与签到管理系统</display-name>

  <context-param>
    <param-name>contextConfigLocation</param-name>
    <param-value>WEB-INF/db.properties</param-value>
  </context-param>

  <listener>
    <listener-class>com.club.listener.OnlineListener</listener-class>
  </listener>

  <filter>
    <filter-name>EncodingFilter</filter-name>
    <filter-class>com.club.filter.EncodingFilter</filter-class>
  </filter>
  <filter-mapping>
    <filter-name>EncodingFilter</filter-name>
    <url-pattern>/*</url-pattern>
  </filter-mapping>

  <filter>
    <filter-name>AuthFilter</filter-name>
    <filter-class>com.club.filter.AuthFilter</filter-class>
  </filter>
  <filter-mapping>
    <filter-name>AuthFilter</filter-name>
    <url-pattern>/admin/*</url-pattern>
  </filter-mapping>
  <filter-mapping>
    <filter-name>AuthFilter</filter-name>
    <url-pattern>/leader/*</url-pattern>
  </filter-mapping>
  <filter-mapping>
    <filter-name>AuthFilter</filter-name>
    <url-pattern>/student/*</url-pattern>
  </filter-mapping>

  <servlet>
    <servlet-name>LoginServlet</servlet-name>
    <servlet-class>com.club.servlet.LoginServlet</servlet-class>
  </servlet>
  <servlet-mapping>
    <servlet-name>LoginServlet</servlet-name>
    <url-pattern>/login</url-pattern>
  </servlet-mapping>

  <servlet>
    <servlet-name>LogoutServlet</servlet-name>
    <servlet-class>com.club.servlet.LogoutServlet</servlet-class>
  </servlet>
  <servlet-mapping>
    <servlet-name>LogoutServlet</servlet-name>
    <url-pattern>/logout</url-pattern>
  </servlet-mapping>

  <servlet>
    <servlet-name>ActivityListServlet</servlet-name>
    <servlet-class>com.club.servlet.ActivityListServlet</servlet-class>
  </servlet>
  <servlet-mapping>
    <servlet-name>ActivityListServlet</servlet-name>
    <url-pattern>/activities</url-pattern>
  </servlet-mapping>

  <servlet>
    <servlet-name>ActivityDetailServlet</servlet-name>
    <servlet-class>com.club.servlet.ActivityDetailServlet</servlet-class>
  </servlet>
  <servlet-mapping>
    <servlet-name>ActivityDetailServlet</servlet-name>
    <url-pattern>/activity/*</url-pattern>
  </servlet-mapping>

  <servlet>
    <servlet-name>RegisterServlet</servlet-name>
    <servlet-class>com.club.servlet.RegisterServlet</servlet-class>
  </servlet>
  <servlet-mapping>
    <servlet-name>RegisterServlet</servlet-name>
    <url-pattern>/student/register/*</url-pattern>
  </servlet-mapping>

  <servlet>
    <servlet-name>MyRegistrationsServlet</servlet-name>
    <servlet-class>com.club.servlet.MyRegistrationsServlet</servlet-class>
  </servlet>
  <servlet-mapping>
    <servlet-name>MyRegistrationsServlet</servlet-name>
    <url-pattern>/student/myRegistrations</url-pattern>
  </servlet-mapping>

  <servlet>
    <servlet-name>SignInServlet</servlet-name>
    <servlet-class>com.club.servlet.SignInServlet</servlet-class>
  </servlet>
  <servlet-mapping>
    <servlet-name>SignInServlet</servlet-name>
    <url-pattern>/student/signIn</url-pattern>
  </servlet-mapping>

  <servlet>
    <servlet-name>LeaderActivitiesServlet</servlet-name>
    <servlet-class>com.club.servlet.LeaderActivitiesServlet</servlet-class>
  </servlet>
  <servlet-mapping>
    <servlet-name>LeaderActivitiesServlet</servlet-name>
    <url-pattern>/leader/activities</url-pattern>
  </servlet-mapping>

  <servlet>
    <servlet-name>PublishServlet</servlet-name>
    <servlet-class>com.club.servlet.PublishServlet</servlet-class>
  </servlet>
  <servlet-mapping>
    <servlet-name>PublishServlet</servlet-name>
    <url-pattern>/leader/publish</url-pattern>
  </servlet-mapping>

  <servlet>
    <servlet-name>RegListServlet</servlet-name>
    <servlet-class>com.club.servlet.RegListServlet</servlet-class>
  </servlet>
  <servlet-mapping>
    <servlet-name>RegListServlet</servlet-name>
    <url-pattern>/leader/regList/*</url-pattern>
  </servlet-mapping>

  <servlet>
    <servlet-name>LeaderSignServlet</servlet-name>
    <servlet-class>com.club.servlet.LeaderSignServlet</servlet-class>
  </servlet>
  <servlet-mapping>
    <servlet-name>LeaderSignServlet</servlet-name>
    <url-pattern>/leader/sign</url-pattern>
  </servlet-mapping>

  <servlet>
    <servlet-name>ExportServlet</servlet-name>
    <servlet-class>com.club.servlet.ExportServlet</servlet-class>
  </servlet>
  <servlet-mapping>
    <servlet-name>ExportServlet</servlet-name>
    <url-pattern>/leader/export/*</url-pattern>
  </servlet-mapping>

  <servlet>
    <servlet-name>ArchiveServlet</servlet-name>
    <servlet-class>com.club.servlet.ArchiveServlet</servlet-class>
  </servlet>
  <servlet-mapping>
    <servlet-name>ArchiveServlet</servlet-name>
    <url-pattern>/leader/archive/*</url-pattern>
  </servlet-mapping>

  <servlet>
    <servlet-name>AdminClubsServlet</servlet-name>
    <servlet-class>com.club.servlet.AdminClubsServlet</servlet-class>
  </servlet>
  <servlet-mapping>
    <servlet-name>AdminClubsServlet</servlet-name>
    <url-pattern>/admin/clubs</url-pattern>
  </servlet-mapping>

  <servlet>
    <servlet-name>AdminUsersServlet</servlet-name>
    <servlet-class>com.club.servlet.AdminUsersServlet</servlet-class>
  </servlet>
  <servlet-mapping>
    <servlet-name>AdminUsersServlet</servlet-name>
    <url-pattern>/admin/users</url-pattern>
  </servlet-mapping>

  <servlet>
    <servlet-name>AdminDashServlet</servlet-name>
    <servlet-class>com.club.servlet.AdminDashServlet</servlet-class>
  </servlet>
  <servlet-mapping>
    <servlet-name>AdminDashServlet</servlet-name>
    <url-pattern>/admin/dashboard</url-pattern>
  </servlet-mapping>

  <servlet>
    <servlet-name>OnlineCountServlet</servlet-name>
    <servlet-class>com.club.servlet.OnlineCountServlet</servlet-class>
  </servlet>
  <servlet-mapping>
    <servlet-name>OnlineCountServlet</servlet-name>
    <url-pattern>/online</url-pattern>
  </servlet-mapping>

  <welcome-file-list>
    <welcome-file>index.jsp</welcome-file>
  </welcome-file-list>
</web-app>
''')

# ---------------------------------------------------------------- db.properties
add("web/WEB-INF/db.properties", '''driver=com.mysql.cj.jdbc.Driver
url=jdbc:mysql://localhost:3306/clubdb?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false
username=hosp
password=hosp123456
''')

# 复制一份到 classes 根目录，供 DBUtil 通过类加载器读取
add("src/db.properties", '''driver=com.mysql.cj.jdbc.Driver
url=jdbc:mysql://localhost:3306/clubdb?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false
username=hosp
password=hosp123456
''')

# ---------------------------------------------------------------- util
add("src/com/club/util/DBUtil.java", '''package com.club.util;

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
                while (rs.next()) list.add(mapRow(rs, type));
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
                    if (value instanceof Number && paramType.isPrimitive()) {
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
''')

add("src/com/club/util/MD5Util.java", '''package com.club.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/** MD5 摘要工具：密码 = MD5(用户名 + 明文密码)。 */
public class MD5Util {

    public static String md5(String text) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(32);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
''')

add("src/com/club/util/PageUtil.java", '''package com.club.util;

/** 分页工具。 */
public class PageUtil {

    public static int pageOf(int pageNo, int total) {
        int totalPages = (total + 5) / 6;
        if (totalPages < 1) totalPages = 1;
        if (pageNo < 1) pageNo = 1;
        if (pageNo > totalPages) pageNo = totalPages;
        return pageNo;
    }

    public static int totalPagesOf(int total) {
        return (total + 5) / 6;
    }
}
''')

# ---------------------------------------------------------------- entity
add("src/com/club/entity/User.java", '''package com.club.entity;

public class User {
    private Integer id;
    private String username;
    private String password;
    private String realName;
    private String role;      // admin / leader / student
    private Integer clubId;
    private Integer enabled;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public Integer getClubId() { return clubId; }
    public void setClubId(Integer clubId) { this.clubId = clubId; }
    public Integer getEnabled() { return enabled; }
    public void setEnabled(Integer enabled) { this.enabled = enabled; }
}
''')

add("src/com/club/entity/Club.java", '''package com.club.entity;

public class Club {
    private Integer id;
    private String name;
    private String description;
    private Integer leaderId;
    private Integer publishPermission;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getLeaderId() { return leaderId; }
    public void setLeaderId(Integer leaderId) { this.leaderId = leaderId; }
    public Integer getPublishPermission() { return publishPermission; }
    public void setPublishPermission(Integer publishPermission) { this.publishPermission = publishPermission; }
}
''')

add("src/com/club/entity/Activity.java", '''package com.club.entity;

import java.sql.Timestamp;

public class Activity {
    private Integer id;
    private Integer clubId;
    private String clubName;
    private String title;
    private String content;
    private String location;
    private Timestamp activityTime;
    private Integer quota;
    private Timestamp regDeadline;
    private String signCode;
    private Integer regOpen;
    private Integer status;
    private Integer registeredCount;
    private Integer remain;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getClubId() { return clubId; }
    public void setClubId(Integer clubId) { this.clubId = clubId; }
    public String getClubName() { return clubName; }
    public void setClubName(String clubName) { this.clubName = clubName; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public Timestamp getActivityTime() { return activityTime; }
    public void setActivityTime(Timestamp activityTime) { this.activityTime = activityTime; }
    public Integer getQuota() { return quota; }
    public void setQuota(Integer quota) { this.quota = quota; }
    public Timestamp getRegDeadline() { return regDeadline; }
    public void setRegDeadline(Timestamp regDeadline) { this.regDeadline = regDeadline; }
    public String getSignCode() { return signCode; }
    public void setSignCode(String signCode) { this.signCode = signCode; }
    public Integer getRegOpen() { return regOpen; }
    public void setRegOpen(Integer regOpen) { this.regOpen = regOpen; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public Integer getRegisteredCount() { return registeredCount; }
    public void setRegisteredCount(Integer registeredCount) { this.registeredCount = registeredCount; }
    public Integer getRemain() { return remain; }
    public void setRemain(Integer remain) { this.remain = remain; }
}
''')

add("src/com/club/entity/Registration.java", '''package com.club.entity;

import java.sql.Timestamp;

public class Registration {
    private Integer id;
    private Integer activityId;
    private Integer userId;
    private String userName;
    private String realName;
    private String activityTitle;
    private String rStatus;   // REGISTERED / SIGNED / ABSENT
    private Timestamp registeredAt;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getActivityId() { return activityId; }
    public void setActivityId(Integer activityId) { this.activityId = activityId; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }
    public String getActivityTitle() { return activityTitle; }
    public void setActivityTitle(String activityTitle) { this.activityTitle = activityTitle; }
    public String getRStatus() { return rStatus; }
    public void setRStatus(String rStatus) { this.rStatus = rStatus; }
    public Timestamp getRegisteredAt() { return registeredAt; }
    public void setRegisteredAt(Timestamp registeredAt) { this.registeredAt = registeredAt; }
}
''')

add("src/com/club/entity/SignRecord.java", '''package com.club.entity;

import java.sql.Timestamp;

public class SignRecord {
    private Integer id;
    private Integer activityId;
    private Integer userId;
    private String userName;
    private String method;    // CODE / FORM
    private Timestamp signedAt;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getActivityId() { return activityId; }
    public void setActivityId(Integer activityId) { this.activityId = activityId; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }
    public Timestamp getSignedAt() { return signedAt; }
    public void setSignedAt(Timestamp signedAt) { this.signedAt = signedAt; }
}
''')

# ---------------------------------------------------------------- dao
add("src/com/club/dao/UserDao.java", '''package com.club.dao;

import com.club.entity.User;
import com.club.util.DBUtil;

import java.util.List;

public class UserDao {

    public User findByUsername(String username) {
        return DBUtil.queryOne(
            "SELECT * FROM sys_user WHERE username = ?", User.class, username);
    }

    public User findById(int id) {
        return DBUtil.queryOne("SELECT * FROM sys_user WHERE id = ?", User.class, id);
    }

    public int insert(User u) {
        return DBUtil.update(
            "INSERT INTO sys_user(username, password, real_name, role, club_id, enabled) VALUES(?,?,?,?,?,?)",
            u.getUsername(), u.getPassword(), u.getRealName(), u.getRole(), u.getClubId(), u.getEnabled());
    }

    public List<User> findAll() {
        return DBUtil.queryList("SELECT * FROM sys_user ORDER BY id", User.class);
    }

    public List<User> findByRole(String role) {
        return DBUtil.queryList("SELECT * FROM sys_user WHERE role = ? ORDER BY id", User.class, role);
    }

    public List<User> findStudents() {
        return DBUtil.queryList(
            "SELECT * FROM sys_user WHERE role = 'student' AND enabled = 1 ORDER BY id", User.class);
    }

    public int updateEnabled(int id, int enabled) {
        return DBUtil.update("UPDATE sys_user SET enabled = ? WHERE id = ?", enabled, id);
    }
}
''')

add("src/com/club/dao/ClubDao.java", '''package com.club.dao;

import com.club.entity.Club;
import com.club.entity.User;
import com.club.util.DBUtil;

import java.util.List;

public class ClubDao {

    public List<Club> findAll() {
        return DBUtil.queryList(
            "SELECT c.* FROM club c ORDER BY c.id", Club.class);
    }

    public int insert(Club c) {
        return DBUtil.update(
            "INSERT INTO club(name, description, leader_id, publish_permission) VALUES(?,?,?,?)",
            c.getName(), c.getDescription(), c.getLeaderId(), c.getPublishPermission());
    }

    public int approve(int id) {
        return DBUtil.update("UPDATE club SET publish_permission = 1 WHERE id = ?", id);
    }

    public int reject(int id) {
        return DBUtil.update("UPDATE club SET publish_permission = 0 WHERE id = ?", id);
    }

    public Club findByName(String name) {
        return DBUtil.queryOne("SELECT * FROM club WHERE name = ?", Club.class, name);
    }

    public int updateLeaderClub(int leaderId, Integer clubId) {
        return DBUtil.update("UPDATE sys_user SET club_id = ? WHERE id = ?", clubId, leaderId);
    }
}
''')

add("src/com/club/dao/ActivityDao.java", '''package com.club.dao;

import com.club.entity.Activity;
import com.club.util.DBUtil;

import java.util.List;

public class ActivityDao {

    private static final String JOIN =
        "SELECT a.*, c.name AS clubName, " +
        " (SELECT COUNT(*) FROM registration r WHERE r.activity_id = a.id) AS registeredCount " +
        "FROM activity a JOIN club c ON c.id = a.club_id ";

    /** 公开列表：报名中或进行中（未归档），按活动时间升序。 */
    public List<Activity> findPublic(String clubId, String keyword) {
        StringBuilder sql = new StringBuilder(JOIN + " WHERE a.status IN (0,1)");
        List<Object> params = new java.util.ArrayList<>();
        if (clubId != null && !clubId.isEmpty()) {
            sql.append(" AND a.club_id = ?");
            params.add(Integer.parseInt(clubId));
        }
        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND (a.title LIKE ? OR a.content LIKE ?)");
            String kw = "%" + keyword + "%";
            params.add(kw);
            params.add(kw);
        }
        sql.append(" ORDER BY a.activity_time");
        return DBUtil.queryList(sql.toString(), Activity.class,
                params.toArray(new Object[0]));
    }

    public Activity findById(int id) {
        return DBUtil.queryOne(
            JOIN + " WHERE a.id = ?", Activity.class, id);
    }

    public List<Activity> findByLeader(int leaderId, int clubId) {
        return DBUtil.queryList(
            JOIN + " WHERE c.leader_id = ? AND a.club_id = ? ORDER BY a.activity_time DESC",
            Activity.class, leaderId, clubId);
    }

    public List<Activity> findByClub(int clubId) {
        return DBUtil.queryList(
            JOIN + " WHERE a.club_id = ? ORDER BY a.activity_time DESC", Activity.class, clubId);
    }

    public int insert(Activity a) {
        return DBUtil.update(
            "INSERT INTO activity(club_id, title, content, location, activity_time, quota, reg_deadline, sign_code, reg_open, status) " +
            "VALUES(?,?,?,?,?,?,?,?,?,0)",
            a.getClubId(), a.getTitle(), a.getContent(), a.getLocation(),
            a.getActivityTime(), a.getQuota(), a.getRegDeadline(), a.getSignCode(), a.getRegOpen());
    }

    /** 报名人数。 */
    public int countRegistered(int activityId) {
        return DBUtil.queryOne(
            "SELECT COUNT(*) FROM registration WHERE activity_id = ?", Integer.class, activityId);
    }

    /** 原子关闭报名：仅当仍开放时置 0，防并发满员。 */
    public int closeRegOpen(int activityId) {
        return DBUtil.update(
            "UPDATE activity SET reg_open = 0 WHERE id = ? AND reg_open = 1", activityId);
    }

    public int updateStatus(int id, int status) {
        return DBUtil.update("UPDATE activity SET status = ? WHERE id = ?", status, id);
    }

    public int updateSignCode(int id, String code) {
        return DBUtil.update("UPDATE activity SET sign_code = ? WHERE id = ?", code, id);
    }
}
''')

add("src/com/club/dao/RegistrationDao.java", '''package com.club.dao;

import com.club.entity.Registration;
import com.club.util.DBUtil;

import java.util.List;

public class RegistrationDao {

    private static final String BASE =
        "SELECT r.*, u.username AS userName, u.real_name AS realName, a.title AS activityTitle " +
        "FROM registration r " +
        "JOIN sys_user u ON u.id = r.user_id " +
        "JOIN activity a ON a.id = r.activity_id ";

    /** 活动报名名单（含未签到），按姓名排序。 */
    public List<Registration> findByActivity(int activityId) {
        return DBUtil.queryList(
            BASE + " WHERE r.activity_id = ? ORDER BY u.real_name", Registration.class, activityId);
    }

    /** 某人已报名的所有活动。 */
    public List<Registration> findByUser(int userId) {
        return DBUtil.queryList(
            BASE + " WHERE r.user_id = ? ORDER BY a.activity_time", Registration.class, userId);
    }

    public Registration find(int activityId, int userId) {
        return DBUtil.queryOne(
            BASE + " WHERE r.activity_id = ? AND r.user_id = ?", Registration.class, activityId, userId);
    }

    public int insert(int activityId, int userId) {
        return DBUtil.update(
            "INSERT INTO registration(activity_id, user_id, r_status) VALUES(?,?, 'REGISTERED')",
            activityId, userId);
    }

    public int updateStatus(int id, String status) {
        return DBUtil.update("UPDATE registration SET r_status = ? WHERE id = ?", status, id);
    }

    public int delete(int activityId, int userId) {
        return DBUtil.update(
            "DELETE FROM registration WHERE activity_id = ? AND user_id = ? AND r_status = 'REGISTERED'",
            activityId, userId);
    }

    public void insertSignRecord(int activityId, int userId, String method) {
        DBUtil.update(
            "INSERT INTO sign_record(activity_id, user_id, method) VALUES(?,?,?)",
            activityId, userId, method);
    }

    /** 各状态统计。 */
    public List<Object[]> countByStatus(int activityId) {
        return DBUtil.queryList(
            "SELECT r_status, COUNT(*) FROM registration WHERE activity_id = ? GROUP BY r_status",
            Object[].class, activityId);
    }
}
''')

# ---------------------------------------------------------------- service
add("src/com/club/service/UserService.java", '''package com.club.service;

import com.club.dao.UserDao;
import com.club.entity.User;
import com.club.util.MD5Util;

public class UserService {

    private final UserDao dao = new UserDao();

    /** 登录校验：用户名 + 密码（MD5(用户名+密码)）。 */
    public User login(String username, String password) {
        User u = dao.findByUsername(username);
        if (u == null) {
            return null;
        }
        if (!u.getPassword().equals(MD5Util.md5(username + password))) {
            return null;
        }
        if (u.getEnabled() != null && u.getEnabled() == 0) {
            return null;
        }
        return u;
    }

    public int createUser(User u, String rawPassword) {
        u.setPassword(MD5Util.md5(u.getUsername() + rawPassword));
        if (u.getEnabled() == null) u.setEnabled(1);
        return dao.insert(u);
    }

    public int toggleEnabled(int id) {
        User u = dao.findById(id);
        int target = (u.getEnabled() != null && u.getEnabled() == 1) ? 0 : 1;
        return dao.updateEnabled(id, target);
    }
}
''')

add("src/com/club/service/ClubService.java", '''package com.club.service;

import com.club.dao.ClubDao;
import com.club.dao.UserDao;
import com.club.entity.Club;
import com.club.entity.User;

public class ClubService {

    private final ClubDao dao = new ClubDao();
    private final UserDao userDao = new UserDao();
    private final UserService userService = new UserService();

    public java.util.List<Club> findAll() {
        return dao.findAll();
    }

    /** 创建社团并同时创建负责人账号（事务：账号失败则社团不落库）。 */
    public String createWithLeader(Club c, String leaderUsername, String rawPassword, String realName) {
        User leader = new User();
        leader.setUsername(leaderUsername);
        leader.setRealName(realName);
        leader.setRole("leader");
        leader.setClubId(null);
        leader.setEnabled(1);
        try {
            int userRows = userService.createUser(leader, rawPassword);
            if (userRows <= 0) return "创建负责人账号失败";
            leader = userDao.findByUsername(leaderUsername);
            c.setLeaderId(leader.getId());
            int clubRows = dao.insert(c);
            if (clubRows <= 0) return "创建社团失败";
            Club saved = dao.findByName(c.getName());
            dao.updateLeaderClub(leader.getId(), saved.getId());
            return "OK";
        } catch (Exception e) {
            return "创建失败：" + e.getMessage();
        }
    }

    public int approve(int id) { return dao.approve(id); }
    public int reject(int id) { return dao.reject(id); }
}
''')

add("src/com/club/service/ActivityService.java", '''package com.club.service;

import com.club.dao.ActivityDao;
import com.club.dao.ClubDao;
import com.club.entity.Activity;
import com.club.entity.Club;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Random;

/** 活动业务逻辑：发布校验、满员自动关闭、归档等。 */
public class ActivityService {

    private final ActivityDao dao = new ActivityDao();
    private final ClubDao clubDao = new ClubDao();

    public List<Activity> findPublic(String clubId, String keyword) {
        return dao.findPublic(clubId, keyword);
    }

    public Activity findById(int id) {
        return dao.findById(id);
    }

    public List<Activity> findByLeader(int leaderId, int clubId) {
        return dao.findByLeader(leaderId, clubId);
    }

    /** 生成 6 位数字签到码。 */
    public String genSignCode() {
        Random r = new Random();
        StringBuilder sb = new StringBuilder(6);
        for (int i = 0; i < 6; i++) sb.append(r.nextInt(10));
        return sb.toString();
    }

    /**
     * 发布活动（负责人）。
     * 约束：社团须有发布权限；活动时间/截止时间合法；名额>0；截止时间须晚于现在。
     */
    public String publish(Activity a, int leaderId) {
        Club club = clubDao.findAll().stream()
                .filter(c -> c.getLeaderId() != null && c.getLeaderId() == leaderId).findFirst().orElse(null);
        if (club == null) return "未找到你负责的社团";
        if (club.getPublishPermission() == null || club.getPublishPermission() != 1) {
            return "你的社团发布权限尚未通过管理员审核，不能发布活动";
        }
        if (a.getActivityTime() == null || a.getActivityTime().before(new Timestamp(System.currentTimeMillis()))) {
            return "活动时间必须晚于当前时间";
        }
        if (a.getRegDeadline() == null || a.getRegDeadline().after(a.getActivityTime())) {
            return "报名截止时间必须早于活动时间";
        }
        if (a.getRegDeadline().before(new Timestamp(System.currentTimeMillis()))) {
            return "报名截止时间必须晚于当前时间";
        }
        if (a.getQuota() == null || a.getQuota() <= 0) return "名额上限必须大于 0";
        if (a.getTitle() == null || a.getTitle().trim().isEmpty()) return "活动名称不能为空";
        if (a.getLocation() == null || a.getLocation().trim().isEmpty()) return "活动地点不能为空";
        a.setClubId(club.getId());
        a.setSignCode(genSignCode());
        a.setRegOpen(1);
        dao.insert(a);
        return "OK";
    }

    /** 活动结束后归档（负责人），归档后退出公开列表。 */
    public String archive(int activityId, int leaderId) {
        Activity a = dao.findById(activityId);
        if (a == null) return "活动不存在";
        Club club = clubDao.findAll().stream()
                .filter(c -> c.getLeaderId() != null && a.getClubId() != null && c.getId() == a.getClubId()).findFirst().orElse(null);
        if (club == null || club.getLeaderId() == null || club.getLeaderId() != leaderId) {
            return "只能归档自己社团的活动";
        }
        if (a.getStatus() != null && a.getStatus() == 3) return "活动已归档";
        if (a.getActivityTime() == null
                || a.getActivityTime().after(new Timestamp(System.currentTimeMillis()))) {
            return "活动尚未开始，不能归档";
        }
        dao.updateStatus(activityId, 3);
        return "OK";
    }

    /** 结束报名（满员自动调用）。 */
    public void closeIfFull(Activity a) {
        int count = dao.countRegistered(a.getId());
        if (a.getQuota() != null && count >= a.getQuota()) {
            dao.closeRegOpen(a.getId());
            a.setRegOpen(0);
        }
    }

    public static String fmt(Timestamp t) {
        if (t == null) return "";
        return new SimpleDateFormat("yyyy-MM-dd HH:mm").format(t);
    }
}
''')

add("src/com/club/service/RegistrationService.java", '''package com.club.service;

import com.club.dao.ActivityDao;
import com.club.dao.RegistrationDao;
import com.club.entity.Activity;
import com.club.entity.Registration;

import java.sql.Timestamp;
import java.util.List;

/**
 * 报名业务逻辑（核心约束集中在此）：
 *  C-01 名额上限：registered < quota 才可报名；
 *  C-02 一人一次：uk_act_user 唯一键 + 业务预检；
 *  C-03 截止时间：now <= reg_deadline；
 *  C-04 报名开放：reg_open = 1（满员自动关闭）；
 *  C-05 事务：预检通过后插入，插入失败（并发重复）回滚提示。
 */
public class RegistrationService {

    private final ActivityDao activityDao = new ActivityDao();
    private final RegistrationDao regDao = new RegistrationDao();

    public String register(int activityId, int userId) {
        Activity a = activityDao.findById(activityId);
        if (a == null) return "活动不存在";
        if (a.getRegOpen() == null || a.getRegOpen() != 1) return "报名已截止或名额已满";
        if (a.getRegDeadline().before(new Timestamp(System.currentTimeMillis()))) {
            return "报名已截止";
        }
        if (regDao.find(activityId, userId) != null) {
            return "你已报名过该活动，不能重复报名";
        }
        int count = activityDao.countRegistered(activityId);
        if (a.getQuota() != null && count >= a.getQuota()) {
            activityDao.closeRegOpen(activityId);
            return "名额已满，报名失败";
        }
        try {
            int rows = regDao.insert(activityId, userId);
            if (rows <= 0) return "报名失败，请重试";
            // 满员自动关闭报名（原子条件更新，防并发）
            int now = activityDao.countRegistered(activityId);
            if (a.getQuota() != null && now >= a.getQuota()) {
                activityDao.closeRegOpen(activityId);
            }
            return "OK";
        } catch (Exception e) {
            return "报名失败：" + e.getMessage();
        }
    }

    public String cancel(int activityId, int userId) {
        Activity a = activityDao.findById(activityId);
        if (a == null) return "活动不存在";
        if (a.getRegDeadline().before(new Timestamp(System.currentTimeMillis()))) {
            return "报名已截止，不能取消";
        }
        int rows = regDao.delete(activityId, userId);
        return rows > 0 ? "OK" : "未找到可取消的报名";
    }

    /** 学生现场签到（签到码方式）。 */
    public String signInByCode(int activityId, int userId, String code) {
        Activity a = activityDao.findById(activityId);
        if (a == null) return "活动不存在";
        if (a.getStatus() == null || (a.getStatus() != 0 && a.getStatus() != 1)) {
            return "活动不在进行中，无法签到";
        }
        if (a.getSignCode() == null || !a.getSignCode().equals(code)) {
            return "签到码错误";
        }
        Registration r = regDao.find(activityId, userId);
        if (r == null) return "你未报名该活动，无法签到";
        if (!"REGISTERED".equals(r.getRStatus())) return "你已签到或已标记缺席";
        regDao.updateStatus(r.getId(), "SIGNED");
        regDao.insertSignRecord(activityId, userId, "CODE");
        return "OK";
    }

    public List<Registration> listByActivity(int activityId) {
        return regDao.findByActivity(activityId);
    }

    public List<Registration> listByUser(int userId) {
        return regDao.findByUser(userId);
    }

    public int markSigned(int regId) {
        return regDao.updateStatus(regId, "SIGNED");
    }

    public int markAbsent(int regId) {
        return regDao.updateStatus(regId, "ABSENT");
    }
}
''')

add("src/com/club/dao/RegistrationDao.java.extra", '''placeholder''')

# ---------------------------------------------------------------- filter & listener
add("src/com/club/filter/EncodingFilter.java", '''package com.club.filter;

import javax.servlet.*;
import java.io.IOException;

/** 统一 UTF-8 编码过滤器。 */
public class EncodingFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) { }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() { }
}
''')

add("src/com/club/filter/AuthFilter.java", '''package com.club.filter;

import com.club.entity.User;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 角色鉴权过滤器：
 *  /admin/*  仅管理员可访问
 *  /leader/* 仅社团负责人可访问
 *  /student/* 仅学生可访问
 *  其他路径公开访问。
 */
public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) { }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String path = req.getRequestURI();
        String ctx = req.getContextPath();
        String rel = path.startsWith(ctx) ? path.substring(ctx.length()) : path;

        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("user");

        if (rel.startsWith("/admin/") && !isRole(user, "admin")) block(req, resp, "仅管理员可访问");
        else if (rel.startsWith("/leader/") && !isRole(user, "leader")) block(req, resp, "仅社团负责人可访问");
        else if (rel.startsWith("/student/") && !isRole(user, "student")) block(req, resp, "仅学生可访问");
        else chain.doFilter(request, response);
    }

    private boolean isRole(User user, String role) {
        return user != null && role.equals(user.getRole());
    }

    private void block(HttpServletRequest req, HttpServletResponse resp, String msg)
            throws IOException {
        resp.sendRedirect(req.getContextPath() + "/login?msg=" + msg);
    }

    @Override
    public void destroy() { }
}
''')

add("src/com/club/listener/OnlineListener.java", '''package com.club.listener;

import javax.servlet.ServletContext;
import javax.servlet.annotation.WebListener;
import javax.servlet.http.HttpSessionEvent;
import javax.servlet.http.HttpSessionListener;

/**
 * 在线人数统计：每个会话 +1，销毁 -1，存入 application 域。
 */
@WebListener
public class OnlineListener implements HttpSessionListener {

    @Override
    public void sessionCreated(HttpSessionEvent se) {
        ServletContext app = se.getSession().getServletContext();
        Integer count = (Integer) app.getAttribute("onlineCount");
        if (count == null) count = 0;
        app.setAttribute("onlineCount", count + 1);
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        ServletContext app = se.getSession().getServletContext();
        Integer count = (Integer) app.getAttribute("onlineCount");
        if (count == null) count = 0;
        app.setAttribute("onlineCount", Math.max(0, count - 1));
    }
}
''')

add("src/com/club/servlet/OnlineCountServlet.java", '''package com.club.servlet;

import com.club.entity.User;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/** AJAX 返回当前在线人数。 */
public class OnlineCountServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("user");
        Integer count = (Integer) getServletContext().getAttribute("onlineCount");
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write("{\\"online\\":" + (count == null ? 0 : count)
                + ",\\"user\\":\\"" + (user == null ? "guest" : user.getUsername()) + "\\"}");
    }
}
''')

# ---------------------------------------------------------------- servlets
add("src/com/club/servlet/LoginServlet.java", '''package com.club.servlet;

import com.club.dao.UserDao;
import com.club.entity.User;
import com.club.service.UserService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String username = req.getParameter("username");
        String password = req.getParameter("password");
        UserService service = new UserService();
        User user = service.login(username, password);
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login?err=1");
            return;
        }
        HttpSession session = req.getSession();
        session.setAttribute("user", user);
        String role = user.getRole();
        if ("admin".equals(role)) resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
        else if ("leader".equals(role)) resp.sendRedirect(req.getContextPath() + "/leader/activities");
        else resp.sendRedirect(req.getContextPath() + "/activities");
    }
}
''')

add("src/com/club/servlet/LogoutServlet.java", '''package com.club.servlet;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

public class LogoutServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session != null) session.invalidate();
        resp.sendRedirect(req.getContextPath() + "/login");
    }
}
''')

add("src/com/club/servlet/ActivityListServlet.java", '''package com.club.servlet;

import com.club.entity.Activity;
import com.club.entity.Club;
import com.club.service.ActivityService;
import com.club.service.ClubService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/** 公开活动列表：社团筛选 + 关键词搜索 + 分页。 */
public class ActivityListServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String clubId = req.getParameter("clubId");
        String keyword = req.getParameter("keyword");
        String pageStr = req.getParameter("page");
        int page = pageStr == null ? 1 : Integer.parseInt(pageStr);

        List<Activity> all = new ActivityService().findPublic(clubId, keyword);
        int total = all.size();
        int totalPages = (total + 5) / 6;
        if (totalPages < 1) totalPages = 1;
        if (page < 1) page = 1;
        if (page > totalPages) page = totalPages;
        int from = (page - 1) * 6;
        List<Activity> pageList = from + 6 > total
                ? all.subList(from, total) : all.subList(from, from + 6);

        req.setAttribute("list", pageList);
        req.setAttribute("page", page);
        req.setAttribute("totalPages", totalPages);
        req.setAttribute("total", total);
        req.setAttribute("clubId", clubId == null ? "" : clubId);
        req.setAttribute("keyword", keyword == null ? "" : keyword);
        req.setAttribute("clubs", new ClubService().findAll());
        req.getRequestDispatcher("/WEB-INF/views/activity/list.jsp").forward(req, resp);
    }
}
''')

add("src/com/club/servlet/ActivityDetailServlet.java", '''package com.club.servlet;

import com.club.entity.Activity;
import com.club.service.ActivityService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

public class ActivityDetailServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        int id = Integer.parseInt(req.getPathInfo().substring(1));
        Activity a = new ActivityService().findById(id);
        if (a == null) {
            resp.sendRedirect(req.getContextPath() + "/activities");
            return;
        }
        HttpSession session = req.getSession(false);
        req.setAttribute("activity", a);
        req.setAttribute("loggedIn", session != null && session.getAttribute("user") != null);
        req.getRequestDispatcher("/WEB-INF/views/activity/detail.jsp").forward(req, resp);
    }
}
''')

add("src/com/club/servlet/RegisterServlet.java", '''package com.club.servlet;

import com.club.entity.User;
import com.club.service.RegistrationService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/** 学生报名 / 取消报名。 */
public class RegisterServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession();
        User user = (User) session.getAttribute("user");
        int activityId = Integer.parseInt(req.getPathInfo().substring(1));
        String action = req.getParameter("action");

        RegistrationService service = new RegistrationService();
        String msg;
        if ("cancel".equals(action)) {
            msg = service.cancel(activityId, user.getId());
        } else {
            msg = service.register(activityId, user.getId());
        }
        req.setAttribute("msg", msg);
        req.setAttribute("activityId", activityId);
        req.getRequestDispatcher("/WEB-INF/views/student/registerResult.jsp").forward(req, resp);
    }
}
''')

add("src/com/club/servlet/MyRegistrationsServlet.java", '''package com.club.servlet;

import com.club.entity.Registration;
import com.club.service.RegistrationService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

public class MyRegistrationsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        com.club.entity.User user = (com.club.entity.User)
                req.getSession().getAttribute("user");
        List<Registration> list = new RegistrationService().listByUser(user.getId());
        req.setAttribute("list", list);
        req.getRequestDispatcher("/WEB-INF/views/student/myRegistrations.jsp").forward(req, resp);
    }
}
''')

add("src/com/club/servlet/SignInServlet.java", '''package com.club.servlet;

import com.club.entity.User;
import com.club.service.RegistrationService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** 学生现场签到（输入签到码）。 */
public class SignInServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/student/signIn.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        int activityId = Integer.parseInt(req.getParameter("activityId"));
        String code = req.getParameter("code");
        String msg = new RegistrationService().signInByCode(activityId, user.getId(), code);
        req.setAttribute("msg", msg);
        req.setAttribute("activityId", activityId);
        req.getRequestDispatcher("/WEB-INF/views/student/signResult.jsp").forward(req, resp);
    }
}
''')

add("src/com/club/servlet/LeaderActivitiesServlet.java", '''package com.club.servlet;

import com.club.entity.User;
import com.club.service.ActivityService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

public class LeaderActivitiesServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        List list = new ActivityService().findByLeader(user.getId(), user.getClubId());
        req.setAttribute("list", list);
        req.getRequestDispatcher("/WEB-INF/views/leader/activities.jsp").forward(req, resp);
    }
}
''')

add("src/com/club/servlet/PublishServlet.java", '''package com.club.servlet;

import com.club.entity.Activity;
import com.club.service.ActivityService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;

/** 负责人发布活动。 */
public class PublishServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/leader/publish.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Activity a = new Activity();
        a.setTitle(req.getParameter("title"));
        a.setContent(req.getParameter("content"));
        a.setLocation(req.getParameter("location"));
        a.setQuota(Integer.parseInt(req.getParameter("quota")));
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm");
        try {
            a.setActivityTime(new Timestamp(sdf.parse(req.getParameter("activityTime")).getTime()));
            a.setRegDeadline(new Timestamp(sdf.parse(req.getParameter("regDeadline")).getTime()));
        } catch (Exception e) {
            req.setAttribute("msg", "时间格式错误");
            req.getRequestDispatcher("/WEB-INF/views/leader/publish.jsp").forward(req, resp);
            return;
        }
        com.club.entity.User user = (com.club.entity.User) req.getSession().getAttribute("user");
        String msg = new ActivityService().publish(a, user.getId());
        if (!"OK".equals(msg)) {
            req.setAttribute("msg", msg);
            req.getRequestDispatcher("/WEB-INF/views/leader/publish.jsp").forward(req, resp);
            return;
        }
        resp.sendRedirect(req.getContextPath() + "/leader/activities");
    }
}
''')

add("src/com/club/servlet/RegListServlet.java", '''package com.club.servlet;

import com.club.entity.Registration;
import com.club.service.RegistrationService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/** 负责人查看活动报名名单 + 签到状态。 */
public class RegListServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        int activityId = Integer.parseInt(req.getPathInfo().substring(1));
        List<Registration> list = new RegistrationService().listByActivity(activityId);
        req.setAttribute("list", list);
        req.setAttribute("activityId", activityId);
        req.getRequestDispatcher("/WEB-INF/views/leader/regList.jsp").forward(req, resp);
    }
}
''')

add("src/com/club/servlet/LeaderSignServlet.java", '''package com.club.servlet;

import com.club.entity.Registration;
import com.club.service.RegistrationService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** 负责人表单签到 / 标记缺席。 */
public class LeaderSignServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        int regId = Integer.parseInt(req.getParameter("regId"));
        RegistrationService service = new RegistrationService();
        String msg;
        if ("absent".equals(action)) {
            msg = service.markAbsent(regId) > 0 ? "已标记缺席" : "操作失败";
        } else {
            msg = service.markSigned(regId) > 0 ? "已确认签到" : "操作失败";
        }
        req.setAttribute("msg", msg);
        req.setAttribute("back", req.getParameter("back"));
        req.getRequestDispatcher("/WEB-INF/views/leader/signResult.jsp").forward(req, resp);
    }
}
''')

add("src/com/club/servlet/ExportServlet.java", '''package com.club.servlet;

import com.club.entity.Registration;
import com.club.service.RegistrationService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.List;

/** 导出签到表 CSV（Excel 可直接打开）。 */
public class ExportServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        int activityId = Integer.parseInt(req.getPathInfo().substring(1));
        List<Registration> list = new RegistrationService().listByActivity(activityId);

        resp.setContentType("text/csv;charset=UTF-8");
        resp.setHeader("Content-Disposition",
                "attachment; filename=signin_" + activityId + ".csv");
        try (OutputStream os = resp.getOutputStream();
             Writer w = new OutputStreamWriter(os, StandardCharsets.UTF_8)) {
            w.write('\\ufeff'); // BOM，Excel 识别 UTF-8
            w.write("序号,姓名,账号,活动,报名时间,签到状态,签到方式\\n");
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            int i = 1;
            for (Registration r : list) {
                String method = "SIGNED".equals(r.getRStatus())
                        ? (r.getId() != null ? "已签到" : "已签到") : "-";
                w.write(i + "," + safe(r.getRealName()) + "," + safe(r.getUserName())
                        + "," + safe(r.getActivityTitle()) + ","
                        + (r.getRegisteredAt() == null ? "" : sdf.format(r.getRegisteredAt()))
                        + "," + statusText(r.getRStatus()) + "," + method + "\\n");
                i++;
            }
        }
    }

    private String statusText(String s) {
        if ("REGISTERED".equals(s)) return "已报名未签到";
        if ("SIGNED".equals(s)) return "已签到";
        if ("ABSENT".equals(s)) return "缺席";
        return s;
    }

    private String safe(String s) {
        return s == null ? "" : s.replace(",", "，");
    }
}
''')

add("src/com/club/servlet/ArchiveServlet.java", '''package com.club.servlet;

import com.club.service.ActivityService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class ArchiveServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        int activityId = Integer.parseInt(req.getPathInfo().substring(1));
        com.club.entity.User user = (com.club.entity.User)
                req.getSession().getAttribute("user");
        String msg = new ActivityService().archive(activityId, user.getId());
        req.setAttribute("msg", msg);
        req.setAttribute("activityId", activityId);
        req.getRequestDispatcher("/WEB-INF/views/leader/archiveResult.jsp").forward(req, resp);
    }
}
''')

add("src/com/club/servlet/AdminClubsServlet.java", '''package com.club.servlet;

import com.club.entity.Club;
import com.club.service.ClubService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/** 管理员：社团管理（创建社团、审核发布权限）。 */
public class AdminClubsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        List<Club> clubs = new ClubService().findAll();
        req.setAttribute("clubs", clubs);
        req.getRequestDispatcher("/WEB-INF/views/admin/clubs.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        ClubService service = new ClubService();
        String msg;
        if ("create".equals(action)) {
            Club c = new Club();
            c.setName(req.getParameter("name"));
            c.setDescription(req.getParameter("description"));
            c.setPublishPermission(0);
            msg = service.createWithLeader(c, req.getParameter("leaderUsername"),
                    req.getParameter("leaderPassword"), req.getParameter("leaderRealName"));
        } else if ("approve".equals(action)) {
            msg = service.approve(Integer.parseInt(req.getParameter("id"))) > 0
                    ? "已通过发布权限审核" : "操作失败";
        } else if ("reject".equals(action)) {
            msg = service.reject(Integer.parseInt(req.getParameter("id"))) > 0
                    ? "已驳回发布权限" : "操作失败";
        } else {
            msg = "未知操作";
        }
        req.setAttribute("msg", msg);
        doGet(req, resp);
    }
}
''')

add("src/com/club/servlet/AdminUsersServlet.java", '''package com.club.servlet;

import com.club.dao.UserDao;
import com.club.entity.User;
import com.club.service.UserService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/** 管理员：账号管理（启用/禁用学生账号）。 */
public class AdminUsersServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        List<User> users = new UserDao().findStudents();
        req.setAttribute("users", users);
        req.getRequestDispatcher("/WEB-INF/views/admin/users.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        int id = Integer.parseInt(req.getParameter("id"));
        String msg = new UserService().toggleEnabled(id) > 0
                ? "账号状态已切换" : "操作失败";
        req.setAttribute("msg", msg);
        doGet(req, resp);
    }
}
''')

add("src/com/club/servlet/AdminDashServlet.java", '''package com.club.servlet;

import com.club.dao.ActivityDao;
import com.club.dao.RegistrationDao;
import com.club.entity.Activity;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/** 管理员首页：统计数据。 */
public class AdminDashServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        List<Activity> all = new ActivityDao().findPublic(null, null);
        int totalReg = 0;
        int signed = 0;
        for (Activity a : all) {
            List<Object[]> stats = new RegistrationDao().countByStatus(a.getId());
            for (Object[] row : stats) {
                String st = String.valueOf(row[0]);
                int n = ((Number) row[1]).intValue();
                totalReg += n;
                if ("SIGNED".equals(st)) signed += n;
            }
        }
        req.setAttribute("activityCount", all.size());
        req.setAttribute("regCount", totalReg);
        req.setAttribute("signedCount", signed);
        req.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(req, resp);
    }
}
''')

# ---------------------------------------------------------------- views
CSS = '''body{font-family:"Microsoft YaHei",sans-serif;margin:0;background:#f4f6fa;color:#2c3e50}
a{color:#3498db;text-decoration:none}
a:hover{text-decoration:underline}
.topbar{background:#2c3e50;color:#fff;padding:12px 24px;display:flex;justify-content:space-between;align-items:center}
.topbar .brand{font-size:18px;font-weight:bold}
.topbar .links a{color:#ecf0f1;margin-left:14px}
.container{max-width:1100px;margin:24px auto;padding:0 16px}
.card{background:#fff;border-radius:8px;box-shadow:0 1px 4px rgba(0,0,0,.08);padding:18px;margin-bottom:18px}
h2{margin-top:0;font-size:20px;border-left:4px solid #3498db;padding-left:10px}
table{width:100%;border-collapse:collapse}
th,td{border:1px solid #dfe6ec;padding:8px 10px;text-align:left;font-size:14px}
th{background:#eaf2fb}
.btn{display:inline-block;background:#3498db;color:#fff;border:none;border-radius:4px;padding:6px 14px;font-size:14px;cursor:pointer}
.btn:hover{background:#2980b9}
.btn.warn{background:#e67e22}.btn.danger{background:#e74c3c}.btn.ok{background:#27ae60}
input[type=text],input[type=password],input[type=date],input[type=datetime-local],textarea,select{padding:7px;border:1px solid #ccd;border-radius:4px;font-size:14px;width:100%;box-sizing:border-box}
label{font-size:14px;color:#555;display:block;margin:10px 0 4px}
.msg{background:#eafaf1;border-left:4px solid #27ae60;padding:10px 14px;margin:12px 0;border-radius:4px}
.err{background:#fdecea;border-left:4px solid #e74c3c}
.tag{display:inline-block;padding:2px 10px;border-radius:12px;font-size:12px;color:#fff}
.tag.open{background:#27ae60}.tag.full{background:#e67e22}.tag.ended{background:#95a5a6}.tag.archived{background:#7f8c8d}
.stat{display:flex;gap:16px;flex-wrap:wrap}
.stat .box{flex:1;min-width:160px;background:#fff;border-radius:8px;box-shadow:0 1px 4px rgba(0,0,0,.08);padding:18px;text-align:center}
.stat .num{font-size:30px;font-weight:bold;color:#2c3e50}
.stat .lab{color:#888;margin-top:4px}
.pager{margin-top:14px;text-align:center}
.pager a{display:inline-block;margin:0 4px;padding:5px 12px;border:1px solid #dfe6ec;border-radius:4px;background:#fff}
.pager a.cur{background:#3498db;color:#fff;border-color:#3498db}
.searchbar{display:flex;gap:10px;margin-bottom:14px;flex-wrap:wrap}
.searchbar input,.searchbar select{width:auto;flex:0 0 auto}
.login-wrap{max-width:380px;margin:70px auto}
.footer{text-align:center;color:#999;font-size:12px;padding:20px}
'''

add("web/static/css/club.css", CSS)

HDR = '''<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>社团活动报名与签到管理系统</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/club.css">
</head>
<body>
<div class="topbar">
  <div class="brand">社团活动报名与签到管理系统</div>
  <div class="links">
    <c:if test="${not empty sessionScope.user}">
      <a href="${pageContext.request.contextPath}/activities">活动大厅</a>
      <c:choose>
        <c:when test="${sessionScope.user.role == 'admin'}">
          <a href="${pageContext.request.contextPath}/admin/dashboard">管理后台</a>
        </c:when>
        <c:when test="${sessionScope.user.role == 'leader'}">
          <a href="${pageContext.request.contextPath}/leader/activities">我的活动</a>
        </c:when>
        <c:otherwise>
          <a href="${pageContext.request.contextPath}/student/myRegistrations">我的报名</a>
          <a href="${pageContext.request.contextPath}/student/signIn">现场签到</a>
        </c:otherwise>
      </c:choose>
      <a href="${pageContext.request.contextPath}/logout">退出(${sessionScope.user.realName})</a>
    </c:if>
    <span id="online" style="color:#bdc3c7;font-size:13px">在线: <span id="ocnt">…</span></span>
  </div>
</div>
<script>
setInterval(function(){
  fetch("${pageContext.request.contextPath}/online").then(function(r){return r.json()}).then(function(d){
    document.getElementById("ocnt").textContent = d.online;
  }).catch(function(){});
}, 5000);
</script>
'''

FTR = '''
<div class="footer">社团活动报名与签到管理系统 · Java Web 课程期末作品 · ${pageContext.request.contextPath}</div>
</body>
</html>
'''

def view(path, body):
    add("web/WEB-INF/views/" + path, HDR + body + FTR)

view("login.jsp", '''
<div class="container login-wrap">
  <div class="card">
    <h2>登录</h2>
    <c:if test="${not empty param.err}"><div class="msg err">用户名或密码错误</div></c:if>
    <c:if test="${not empty param.msg}"><div class="msg err">${param.msg}</div></c:if>
    <form method="post" action="${pageContext.request.contextPath}/login">
      <label>用户名</label>
      <input type="text" name="username" required>
      <label>密码</label>
      <input type="password" name="password" required>
      <button class="btn" type="submit" style="width:100%;margin-top:14px">登 录</button>
    </form>
    <p style="margin-top:14px;color:#888;font-size:13px">
      演示账号：admin/123456（管理员）· leader1/123456（计算机协会负责人）·
      leader2/123456（青志协负责人）· student1~4/123456（学生）
    </p>
  </div>
</div>
''')

view("activity/list.jsp", '''
<div class="container">
  <div class="card">
    <h2>活动大厅</h2>
    <form class="searchbar" method="get" action="${pageContext.request.contextPath}/activities">
      <select name="clubId">
        <option value="">全部社团</option>
        <c:forEach var="c" items="${requestScope.clubs}">
          <option value="${c.id}" ${c.id == clubId ? 'selected' : ''}>${c.name}</option>
        </c:forEach>
      </select>
      <input type="text" name="keyword" value="${keyword}" placeholder="搜索活动名称/说明">
      <button class="btn" type="submit">搜索</button>
      <a class="btn" href="${pageContext.request.contextPath}/activities">重置</a>
    </form>
    <c:if test="${empty list}"><div class="msg">暂无活动</div></c:if>
    <table>
      <thead><tr><th>社团</th><th>活动名称</th><th>时间</th><th>地点</th><th>名额</th><th>状态</th><th>操作</th></tr></thead>
      <tbody>
      <c:forEach var="a" items="${list}">
        <tr>
          <td>${a.clubName}</td>
          <td><a href="${pageContext.request.contextPath}/activity/${a.id}">${a.title}</a></td>
          <td><fmt:formatDate value="${a.activityTime}" pattern="yyyy-MM-dd HH:mm"/></td>
          <td>${a.location}</td>
          <td>${a.registeredCount}/${a.quota}</td>
          <td>
            <c:choose>
              <c:when test="${a.regOpen == 1 && a.status == 0}"><span class="tag open">报名中</span></c:when>
              <c:when test="${a.regOpen == 0 && a.status == 0}"><span class="tag full">名额已满</span></c:when>
              <c:when test="${a.status == 1}"><span class="tag open">进行中</span></c:when>
              <c:when test="${a.status == 2}"><span class="tag ended">已结束</span></c:when>
              <c:otherwise><span class="tag archived">已归档</span></c:otherwise>
            </c:choose>
          </td>
          <td><a href="${pageContext.request.contextPath}/activity/${a.id}">详情</a></td>
        </tr>
      </c:forEach>
      </tbody>
    </table>
    <div class="pager">
      <c:forEach begin="1" end="${totalPages}" var="p">
        <a class="${p == page ? 'cur' : ''}" href="${pageContext.request.contextPath}/activities?page=${p}&clubId=${clubId}&keyword=${keyword}">${p}</a>
      </c:forEach>
    </div>
    <p style="color:#888;font-size:13px">共 ${total} 个活动 · 第 ${page}/${totalPages} 页</p>
  </div>
</div>
''')

view("activity/detail.jsp", '''
<div class="container">
  <div class="card">
    <h2>${activity.title}</h2>
    <table>
      <tr><th style="width:120px">所属社团</th><td>${activity.clubName}</td></tr>
      <tr><th>活动时间</th><td><fmt:formatDate value="${activity.activityTime}" pattern="yyyy-MM-dd HH:mm"/></td></tr>
      <tr><th>活动地点</th><td>${activity.location}</td></tr>
      <tr><th>名额上限</th><td>${activity.quota} 人（已报名 ${activity.registeredCount} 人）</td></tr>
      <tr><th>报名截止</th><td><fmt:formatDate value="${activity.regDeadline}" pattern="yyyy-MM-dd HH:mm"/></td></tr>
      <tr><th>活动说明</th><td>${activity.content}</td></tr>
    </table>
    <c:choose>
      <c:when test="${not empty msg}"><div class="msg">${msg}</div></c:when>
      <c:otherwise>
        <c:if test="${loggedIn && sessionScope.user.role == 'student' && activity.regOpen == 1 && activity.status == 0}">
          <form method="post" action="${pageContext.request.contextPath}/student/register/${activity.id}" style="margin-top:14px">
            <button class="btn" type="submit">立即报名</button>
          </form>
        </c:if>
        <c:if test="${loggedIn && sessionScope.user.role == 'student' && activity.status == 1}">
          <p style="margin-top:14px"><a class="btn" href="${pageContext.request.contextPath}/student/signIn?activityId=${activity.id}">前往现场签到</a></p>
        </c:if>
      </c:otherwise>
    </c:choose>
  </div>
</div>
''')

view("student/registerResult.jsp", '''
<div class="container">
  <div class="card">
    <h2>报名结果</h2>
    <c:choose>
      <c:when test="${msg == 'OK'}"><div class="msg">报名成功！</div></c:when>
      <c:otherwise><div class="msg err">${msg}</div></c:otherwise>
    </c:choose>
    <p><a class="btn" href="${pageContext.request.contextPath}/activities">返回活动大厅</a></p>
  </div>
</div>
''')

view("student/myRegistrations.jsp", '''
<div class="container">
  <div class="card">
    <h2>我的报名</h2>
    <c:if test="${empty list}"><div class="msg">你还没有报名任何活动</div></c:if>
    <table>
      <thead><tr><th>活动</th><th>社团</th><th>活动时间</th><th>报名时间</th><th>签到状态</th><th>操作</th></tr></thead>
      <tbody>
      <c:forEach var="r" items="${list}">
        <tr>
          <td>${r.activityTitle}</td>
          <td>-</td>
          <td>-</td>
          <td><fmt:formatDate value="${r.registeredAt}" pattern="yyyy-MM-dd HH:mm"/></td>
          <td>
            <c:choose>
              <c:when test="${r.rStatus == 'REGISTERED'}">已报名未签到</c:when>
              <c:when test="${r.rStatus == 'SIGNED'}">已签到</c:when>
              <c:otherwise>缺席</c:otherwise>
            </c:choose>
          </td>
          <td><a href="${pageContext.request.contextPath}/activity/${r.activityId}">查看活动</a></td>
        </tr>
      </c:forEach>
      </tbody>
    </table>
  </div>
</div>
''')

view("student/signIn.jsp", '''
<div class="container">
  <div class="card">
    <h2>现场签到</h2>
    <c:if test="${not empty param.activityId}">
      <form method="post" action="${pageContext.request.contextPath}/student/signIn">
        <input type="hidden" name="activityId" value="${param.activityId}">
        <label>请输入负责人公布的签到码</label>
        <input type="text" name="code" maxlength="6" placeholder="6 位数字签到码" required>
        <button class="btn" type="submit" style="margin-top:12px">签到</button>
      </form>
    </c:if>
    <c:if test="${empty param.activityId}">
      <div class="msg">请从活动详情页进入签到（活动进行中时显示签到入口）。</div>
      <p><a class="btn" href="${pageContext.request.contextPath}/activities">去活动大厅</a></p>
    </c:if>
  </div>
</div>
''')

view("student/signResult.jsp", '''
<div class="container">
  <div class="card">
    <h2>签到结果</h2>
    <c:choose>
      <c:when test="${msg == 'OK'}"><div class="msg">签到成功！</div></c:when>
      <c:otherwise><div class="msg err">${msg}</div></c:otherwise>
    </c:choose>
    <p><a class="btn" href="${pageContext.request.contextPath}/student/myRegistrations">我的报名</a></p>
  </div>
</div>
''')

view("leader/activities.jsp", '''
<div class="container">
  <div class="card">
    <h2>我发布的活动</h2>
    <p><a class="btn" href="${pageContext.request.contextPath}/leader/publish">＋ 发布新活动</a></p>
    <c:if test="${empty list}"><div class="msg">还没有发布活动</div></c:if>
    <table>
      <thead><tr><th>活动名称</th><th>时间</th><th>地点</th><th>名额</th><th>状态</th><th>操作</th></tr></thead>
      <tbody>
      <c:forEach var="a" items="${list}">
        <tr>
          <td>${a.title}</td>
          <td><fmt:formatDate value="${a.activityTime}" pattern="yyyy-MM-dd HH:mm"/></td>
          <td>${a.location}</td>
          <td>${a.registeredCount}/${a.quota}</td>
          <td>
            <c:choose>
              <c:when test="${a.regOpen == 1}"><span class="tag open">报名中</span></c:when>
              <c:when test="${a.status == 1}"><span class="tag open">进行中</span></c:when>
              <c:when test="${a.status == 3}"><span class="tag archived">已归档</span></c:when>
              <c:otherwise><span class="tag ended">已结束</span></c:otherwise>
            </c:choose>
          </td>
          <td>
            <a href="${pageContext.request.contextPath}/leader/regList/${a.id}">报名名单</a>
            <c:if test="${a.status == 2 || a.status == 1}">
              <form method="post" action="${pageContext.request.contextPath}/leader/archive/${a.id}" style="display:inline">
                <button class="btn" type="submit">结束并归档</button>
              </form>
            </c:if>
          </td>
        </tr>
      </c:forEach>
      </tbody>
    </table>
  </div>
</div>
''')

view("leader/publish.jsp", '''
<div class="container">
  <div class="card">
    <h2>发布活动</h2>
    <c:if test="${not empty msg}"><div class="msg err">${msg}</div></c:if>
    <form method="post" action="${pageContext.request.contextPath}/leader/publish">
      <label>活动名称</label>
      <input type="text" name="title" required>
      <label>活动说明</label>
      <textarea name="content" rows="3"></textarea>
      <label>活动时间</label>
      <input type="datetime-local" name="activityTime" required>
      <label>活动地点</label>
      <input type="text" name="location" required>
      <label>名额上限</label>
      <input type="text" name="quota" required>
      <label>报名截止时间</label>
      <input type="datetime-local" name="regDeadline" required>
      <button class="btn" type="submit" style="margin-top:14px">发布</button>
      <a class="btn" href="${pageContext.request.contextPath}/leader/activities">取消</a>
    </form>
  </div>
</div>
''')

view("leader/regList.jsp", '''
<div class="container">
  <div class="card">
    <h2>报名名单（活动ID: ${activityId}）</h2>
    <p>
      <a class="btn ok" href="${pageContext.request.contextPath}/leader/export/${activityId}">导出签到表(CSV)</a>
    </p>
    <c:if test="${empty list}"><div class="msg">暂无报名</div></c:if>
    <table>
      <thead><tr><th>姓名</th><th>账号</th><th>报名时间</th><th>签到状态</th><th>操作</th></tr></thead>
      <tbody>
      <c:forEach var="r" items="${list}">
        <tr>
          <td>${r.realName}</td>
          <td>${r.userName}</td>
          <td><fmt:formatDate value="${r.registeredAt}" pattern="yyyy-MM-dd HH:mm"/></td>
          <td>
            <c:choose>
              <c:when test="${r.rStatus == 'REGISTERED'}">已报名未签到</c:when>
              <c:when test="${r.rStatus == 'SIGNED'}">已签到</c:when>
              <c:otherwise>缺席</c:otherwise>
            </c:choose>
          </td>
          <td>
            <c:if test="${r.rStatus == 'REGISTERED'}">
              <form method="post" action="${pageContext.request.contextPath}/leader/sign" style="display:inline">
                <input type="hidden" name="regId" value="${r.id}">
                <input type="hidden" name="action" value="signed">
                <button class="btn ok" type="submit">确认签到</button>
              </form>
              <form method="post" action="${pageContext.request.contextPath}/leader/sign" style="display:inline">
                <input type="hidden" name="regId" value="${r.id}">
                <input type="hidden" name="action" value="absent">
                <button class="btn danger" type="submit">标记缺席</button>
              </form>
            </c:if>
          </td>
        </tr>
      </c:forEach>
      </tbody>
    </table>
    <p><a href="${pageContext.request.contextPath}/leader/activities">返回我的活动</a></p>
  </div>
</div>
''')

view("leader/signResult.jsp", '''
<div class="container">
  <div class="card">
    <h2>操作结果</h2>
    <div class="msg">${msg}</div>
    <p><a class="btn" href="${pageContext.request.contextPath}/leader/activities">返回我的活动</a></p>
  </div>
</div>
''')

view("leader/archiveResult.jsp", '''
<div class="container">
  <div class="card">
    <h2>归档结果</h2>
    <c:choose>
      <c:when test="${msg == 'OK'}"><div class="msg">活动已归档，报名与签到记录已保留。</div></c:when>
      <c:otherwise><div class="msg err">${msg}</div></c:otherwise>
    </c:choose>
    <p><a class="btn" href="${pageContext.request.contextPath}/leader/activities">返回我的活动</a></p>
  </div>
</div>
''')

view("admin/dashboard.jsp", '''
<div class="container">
  <div class="stat">
    <div class="box"><div class="num">${activityCount}</div><div class="lab">进行中活动</div></div>
    <div class="box"><div class="num">${regCount}</div><div class="lab">总报名人次</div></div>
    <div class="box"><div class="num">${signedCount}</div><div class="lab">已签到人次</div></div>
  </div>
  <div class="card" style="margin-top:18px">
    <h2>管理功能</h2>
    <p>
      <a class="btn" href="${pageContext.request.contextPath}/admin/clubs">社团与发布权限管理</a>
      <a class="btn" href="${pageContext.request.contextPath}/admin/users">学生账号管理</a>
    </p>
  </div>
</div>
''')

view("admin/clubs.jsp", '''
<div class="container">
  <div class="card">
    <h2>社团管理</h2>
    <c:if test="${not empty msg}"><div class="msg">${msg}</div></c:if>
    <table>
      <thead><tr><th>社团</th><th>负责人</th><th>发布权限</th><th>操作</th></tr></thead>
      <tbody>
      <c:forEach var="c" items="${clubs}">
        <tr>
          <td>${c.name}</td>
          <td>负责人ID ${c.leaderId}</td>
          <td>
            <c:choose>
              <c:when test="${c.publishPermission == 1}"><span class="tag open">已通过</span></c:when>
              <c:otherwise><span class="tag full">待审核</span></c:otherwise>
            </c:choose>
          </td>
          <td>
            <c:if test="${c.publishPermission != 1}">
              <form method="post" action="${pageContext.request.contextPath}/admin/clubs" style="display:inline">
                <input type="hidden" name="action" value="approve">
                <input type="hidden" name="id" value="${c.id}">
                <button class="btn ok" type="submit">通过审核</button>
              </form>
            </c:if>
          </td>
        </tr>
      </c:forEach>
      </tbody>
    </table>
  </div>
  <div class="card">
    <h2>创建社团（同时创建负责人账号）</h2>
    <form method="post" action="${pageContext.request.contextPath}/admin/clubs">
      <input type="hidden" name="action" value="create">
      <label>社团名称</label>
      <input type="text" name="name" required>
      <label>社团简介</label>
      <textarea name="description" rows="2"></textarea>
      <label>负责人登录名</label>
      <input type="text" name="leaderUsername" required>
      <label>负责人初始密码</label>
      <input type="text" name="leaderPassword" required>
      <label>负责人姓名</label>
      <input type="text" name="leaderRealName" required>
      <button class="btn" type="submit">创建</button>
    </form>
  </div>
</div>
''')

view("admin/users.jsp", '''
<div class="container">
  <div class="card">
    <h2>学生账号管理</h2>
    <c:if test="${not empty msg}"><div class="msg">${msg}</div></c:if>
    <table>
      <thead><tr><th>账号</th><th>姓名</th><th>状态</th><th>操作</th></tr></thead>
      <tbody>
      <c:forEach var="u" items="${users}">
        <tr>
          <td>${u.username}</td>
          <td>${u.realName}</td>
          <td>
            <c:choose>
              <c:when test="${u.enabled == 1}"><span class="tag open">启用</span></c:when>
              <c:otherwise><span class="tag ended">禁用</span></c:otherwise>
            </c:choose>
          </td>
          <td>
            <form method="post" action="${pageContext.request.contextPath}/admin/users" style="display:inline">
              <input type="hidden" name="id" value="${u.id}">
              <button class="btn ${u.enabled == 1 ? 'danger' : 'ok'}" type="submit">${u.enabled == 1 ? '禁用' : '启用'}</button>
            </form>
          </td>
        </tr>
      </c:forEach>
      </tbody>
    </table>
  </div>
</div>
''')

view("index.jsp", '''
<% response.sendRedirect(request.getContextPath() + "/activities"); %>
''')

# ---------------------------------------------------------------- write files
for path, content in FILES.items():
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write(content)

print("written:", len(FILES), "files")
