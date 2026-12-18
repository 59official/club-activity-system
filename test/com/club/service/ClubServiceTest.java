package com.club.service;

import com.club.entity.Club;
import com.club.support.TestDb;
import com.club.util.MD5Util;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** ClubService 单元测试：创建社团+负责人账号、重置密码、启停账号、删除社团。 */
public class ClubServiceTest {

    private final ClubService service = new ClubService();
    private final UserService userService = new UserService();

    @Before
    public void resetDatabase() {
        TestDb.resetSchema();
    }

    private Club club(String name, String description) {
        Club c = new Club();
        c.setName(name);
        c.setDescription(description);
        return c;
    }

    @Test
    public void createWithLeaderCreatesClubAndLeaderAccount() {
        assertEquals("OK", service.createWithLeader(club(" 单元测试社团 ", "测试简介"),
                "unitleader", "abc123", "测试负责人"));

        assertEquals(1, TestDb.queryInt("SELECT COUNT(*) FROM club WHERE name = '单元测试社团'"));
        int clubId = TestDb.queryInt("SELECT id FROM club WHERE name = '单元测试社团'");
        int leaderId = TestDb.queryInt("SELECT leader_id FROM club WHERE id = ?", clubId);

        assertEquals("unitleader", TestDb.queryString("SELECT username FROM sys_user WHERE id = ?", leaderId));
        assertEquals("leader", TestDb.queryString("SELECT role FROM sys_user WHERE id = ?", leaderId));
        assertEquals(1, TestDb.queryInt("SELECT enabled FROM sys_user WHERE id = ?", leaderId));
        assertEquals(clubId, TestDb.queryInt("SELECT club_id FROM sys_user WHERE id = ?", leaderId));
        assertEquals(1, TestDb.queryInt("SELECT publish_permission FROM club WHERE id = ?", clubId));
        assertEquals(MD5Util.md5("unitleaderabc123"),
                TestDb.queryString("SELECT password FROM sys_user WHERE id = ?", leaderId));
        assertNotNull(userService.login("unitleader", "abc123"));
        assertEquals(23, service.findAll().size());
    }

    @Test
    public void createWithLeaderValidatesEveryField() {
        assertEquals("社团名称不能为空", service.createWithLeader(club(" ", "x"), "new_leader", "abc123", "张同学"));
        assertEquals("社团名称不能超过 30 个字",
                service.createWithLeader(club(repeat('名', 31), "x"), "new_leader", "abc123", "张同学"));
        assertEquals("社团名称「计算机协会」已存在",
                service.createWithLeader(club("计算机协会", "x"), "new_leader", "abc123", "张同学"));
        assertEquals("社团简介不能超过 200 个字",
                service.createWithLeader(club("新社团", repeat('字', 201)), "new_leader", "abc123", "张同学"));
        assertEquals("请填写社团账号（负责人登录名）",
                service.createWithLeader(club("新社团", "x"), "", "abc123", "张同学"));
        assertEquals("社团账号须为 3–20 位的字母、数字或下划线",
                service.createWithLeader(club("新社团", "x"), "ab", "abc123", "张同学"));
        assertEquals("社团账号「leader1」已存在",
                service.createWithLeader(club("新社团", "x"), "leader1", "abc123", "张同学"));
        assertEquals("请填写负责人姓名",
                service.createWithLeader(club("新社团", "x"), "new_leader", "abc123", " "));
        assertEquals("负责人姓名须为 2–20 个字",
                service.createWithLeader(club("新社团", "x"), "new_leader", "abc123", "张"));
        assertEquals("初始密码长度须为 6–32 位",
                service.createWithLeader(club("新社团", "x"), "new_leader", "12345", "张同学"));

        assertEquals("校验失败不应写入社团或账号", 22, service.findAll().size());
        assertEquals(0, TestDb.queryInt("SELECT COUNT(*) FROM sys_user WHERE username = 'new_leader'"));
    }

    @Test
    public void resetLeaderPasswordToDefault() {
        int id = TestDb.queryInt("SELECT id FROM sys_user WHERE username = 'leader1'");
        assertEquals("OK", userService.changePassword(id, "123456", "leader_new_pw", "leader_new_pw"));
        assertNotNull(userService.login("leader1", "leader_new_pw"));

        assertTrue(service.resetLeaderPassword(1).contains("123456"));
        assertNotNull(userService.login("leader1", "123456"));
        assertNull(userService.login("leader1", "leader_new_pw"));

        assertEquals("社团不存在", service.resetLeaderPassword(99999));
    }

    @Test
    public void toggleLeaderEnabledDisablesAndEnablesLogin() {
        assertEquals("已停用社团账号「leader1」", service.toggleLeaderEnabled(1));
        assertNull("停用后不能登录", userService.login("leader1", "123456"));

        assertEquals("已启用社团账号「leader1」", service.toggleLeaderEnabled(1));
        assertNotNull("重新启用后可以登录", userService.login("leader1", "123456"));

        assertEquals("社团不存在", service.toggleLeaderEnabled(99999));
    }

    @Test
    public void deleteClubCascadesClubDataAndLeaderAccount() {
        int leaderId = TestDb.queryInt("SELECT leader_id FROM club WHERE id = 1");
        assertEquals("已删除社团「计算机协会」及其相关数据", service.deleteClub(1));

        assertEquals(0, TestDb.queryInt("SELECT COUNT(*) FROM club WHERE id = 1"));
        assertEquals(0, TestDb.queryInt("SELECT COUNT(*) FROM activity WHERE club_id = 1"));
        assertEquals(0, TestDb.queryInt("SELECT COUNT(*) FROM club_member WHERE club_id = 1"));
        assertEquals(0, TestDb.queryInt("SELECT COUNT(*) FROM sys_user WHERE id = ?", leaderId));
        assertEquals("社团不存在", service.deleteClub(1));
        assertEquals(21, service.findAll().size());
    }

    @Test
    public void findAllWithLeaderReturnsLeaderInfo() {
        List<Club> list = service.findAllWithLeader();
        assertEquals(22, list.size());
        Club club1 = null;
        for (Club c : list) {
            if (c.getId() == 1) club1 = c;
        }
        assertNotNull(club1);
        assertEquals("leader1", club1.getLeaderUsername());
        assertEquals("张社团", club1.getLeaderRealName());
    }

    private static String repeat(char ch, int n) {
        StringBuilder sb = new StringBuilder(n);
        for (int i = 0; i < n; i++) sb.append(ch);
        return sb.toString();
    }
}
