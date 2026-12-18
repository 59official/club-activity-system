package com.club.service;

import com.club.entity.User;
import com.club.support.TestDb;
import com.club.util.MD5Util;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** UserService 单元测试：登录校验、改密、重置密码、创建与删除学生、启用/停用。 */
public class UserServiceTest {

    private final UserService userService = new UserService();

    @Before
    public void resetDatabase() {
        TestDb.resetSchema();
    }

    private int idOf(String username) {
        return TestDb.queryInt("SELECT id FROM sys_user WHERE username = ?", username);
    }

    // ---------------- 登录 ----------------

    @Test
    public void loginSucceedsWithCorrectPassword() {
        User u = userService.login("student1", "123456");
        assertNotNull(u);
        assertEquals("student1", u.getUsername());
        assertEquals("student", u.getRole());
    }

    @Test
    public void loginFailsWithWrongPasswordOrUnknownUsername() {
        assertNull(userService.login("student1", "wrong"));
        assertNull(userService.login("no_such_user", "123456"));
        assertNull(userService.login("student1", null));
    }

    @Test
    public void loginFailsForDisabledAccountUntilEnabledAgain() {
        int id = idOf("student2");
        assertEquals(1, userService.toggleEnabled(id));          // 停用
        assertNull(userService.login("student2", "123456"));
        assertEquals(1, userService.toggleEnabled(id));          // 启用
        assertNotNull(userService.login("student2", "123456"));
    }

    // ---------------- 修改密码 ----------------

    @Test
    public void changePasswordRejectsWrongOldPassword() {
        int id = idOf("student1");
        assertEquals("原密码不正确", userService.changePassword(id, "badold", "newpass1", "newpass1"));
        assertNotNull(userService.login("student1", "123456"));
    }

    @Test
    public void changePasswordValidatesLengthAndConfirmation() {
        int id = idOf("student1");
        assertEquals("新密码长度须为 6-32 位", userService.changePassword(id, "123456", "12345", "12345"));
        assertEquals("新密码长度须为 6-32 位",
                userService.changePassword(id, "123456", "123456789012345678901234567890123", "123456789012345678901234567890123"));
        assertEquals("两次输入的新密码不一致", userService.changePassword(id, "123456", "newpass1", "newpass2"));
        assertEquals("新密码不能与原密码相同", userService.changePassword(id, "123456", "123456", "123456"));
    }

    @Test
    public void changePasswordSucceedsAndNewPasswordWorks() {
        int id = idOf("student1");
        assertEquals("OK", userService.changePassword(id, "123456", "newpass88", "newpass88"));

        assertNull("旧密码应失效", userService.login("student1", "123456"));
        assertNotNull(userService.login("student1", "newpass88"));
        assertEquals("库里存的应是 MD5(username+新密码)",
                MD5Util.md5("student1" + "newpass88"),
                TestDb.queryString("SELECT password FROM sys_user WHERE id = ?", id));
    }

    @Test
    public void changePasswordFailsForMissingAccount() {
        assertEquals("账号不存在", userService.changePassword(99999, "123456", "newpass1", "newpass1"));
    }

    // ---------------- 重置密码 ----------------

    @Test
    public void resetPasswordRestoresDefaultPassword() {
        int id = idOf("student1");
        assertEquals("OK", userService.changePassword(id, "123456", "newpass88", "newpass88"));
        assertTrue(userService.resetPassword(id));
        assertNotNull(userService.login("student1", "123456"));
        assertNull(userService.login("student1", "newpass88"));
    }

    @Test
    public void resetPasswordReturnsFalseForMissingAccount() {
        assertTrue(!userService.resetPassword(99999));
    }

    // ---------------- 新建学生 ----------------

    @Test
    public void createUserStoresHashedPasswordAndAllowsLogin() {
        User u = new User();
        u.setUsername("unit_student");
        u.setRealName("单元测试学生");
        u.setRole("student");
        int rows = userService.createUser(u, "abc123");
        assertEquals(1, rows);

        String stored = TestDb.queryString("SELECT password FROM sys_user WHERE username = ?", "unit_student");
        assertEquals(MD5Util.md5("unit_student" + "abc123"), stored);
        assertNotNull(userService.login("unit_student", "abc123"));
        assertNull(userService.login("unit_student", "123456"));
    }

    // ---------------- 删除学生 ----------------

    @Test
    public void deleteStudentCascadesRelatedRecords() {
        int id = idOf("student4");   // 种子数据里是社团 2 的成员
        assertEquals(1, TestDb.queryInt("SELECT COUNT(*) FROM club_member WHERE user_id = ?", id));

        TestDb.update("INSERT INTO registration(activity_id, user_id, r_status) VALUES (1, ?, 'REGISTERED')", id);
        TestDb.update("INSERT INTO sign_record(activity_id, user_id, method) VALUES (1, ?, 'CODE')", id);
        TestDb.update("INSERT INTO club_apply(club_id, user_id, reason, status) VALUES (3, ?, '测试申请', 'PENDING')", id);

        assertEquals("OK", userService.deleteStudent(id));

        assertEquals(0, TestDb.queryInt("SELECT COUNT(*) FROM sys_user WHERE id = ?", id));
        assertEquals(0, TestDb.queryInt("SELECT COUNT(*) FROM registration WHERE user_id = ?", id));
        assertEquals(0, TestDb.queryInt("SELECT COUNT(*) FROM sign_record WHERE user_id = ?", id));
        assertEquals(0, TestDb.queryInt("SELECT COUNT(*) FROM club_member WHERE user_id = ?", id));
        assertEquals(0, TestDb.queryInt("SELECT COUNT(*) FROM club_apply WHERE user_id = ?", id));
    }

    @Test
    public void deleteStudentRejectsUnknownOrNonStudentAccounts() {
        assertEquals("账号不存在", userService.deleteStudent(99999));
        assertEquals("只能删除学生账号", userService.deleteStudent(idOf("admin")));
        assertEquals("只能删除学生账号", userService.deleteStudent(idOf("leader1")));
        // 不应误删其他账号
        assertEquals(1, TestDb.queryInt("SELECT COUNT(*) FROM sys_user WHERE username = 'admin'"));
    }
}
