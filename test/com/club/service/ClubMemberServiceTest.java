package com.club.service;

import com.club.entity.Club;
import com.club.entity.ClubApply;
import com.club.support.TestDb;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/** ClubMemberService 单元测试：入团申请、撤回、退出、审核、移出成员、查询。 */
public class ClubMemberServiceTest {

    private final ClubMemberService service = new ClubMemberService();

    @Before
    public void resetDatabase() {
        TestDb.resetSchema();
    }

    private int applyId(int clubId, int userId) {
        return TestDb.queryInt("SELECT id FROM club_apply WHERE club_id = ? AND user_id = ?", clubId, userId);
    }

    // ---------------- 申请入团 ----------------

    @Test
    public void applyCreatesPendingApplication() {
        // student2(5) 不是社团 1 的成员
        assertEquals("入团申请已提交，请等待「计算机协会」负责人审核", service.apply(1, 5, " 想学编程 "));
        assertEquals("PENDING", TestDb.queryString("SELECT status FROM club_apply WHERE club_id = 1 AND user_id = 5"));
        assertEquals("想学编程", TestDb.queryString("SELECT reason FROM club_apply WHERE club_id = 1 AND user_id = 5"));
        assertEquals(1, TestDb.queryInt("SELECT COUNT(*) FROM club_apply WHERE club_id = 1 AND user_id = 5"));
    }

    @Test
    public void applyRejectsUnknownClubMemberDuplicateAndLongReason() {
        assertEquals("该社团不存在", service.apply(99999, 5, "x"));
        assertEquals("你已经是「计算机协会」的成员了，无需重复申请", service.apply(1, 4, "x"));

        assertTrue(service.apply(1, 5, "第一次申请").startsWith("入团申请已提交"));
        assertEquals("你已提交过申请，请耐心等待负责人审核", service.apply(1, 5, "再申请"));

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 201; i++) sb.append('字');
        assertEquals("申请理由不能超过 200 个字", service.apply(2, 5, sb.toString()));
    }

    // ---------------- 撤回申请 ----------------

    @Test
    public void withdrawRemovesPendingApplication() {
        assertEquals("没有可撤回的待审核申请", service.withdraw(1, 5));

        assertTrue(service.apply(1, 5, "申请").startsWith("入团申请已提交"));
        assertEquals("已撤回对「计算机协会」的入团申请", service.withdraw(1, 5));
        assertEquals(0, TestDb.queryInt("SELECT COUNT(*) FROM club_apply WHERE club_id = 1 AND user_id = 5"));
        assertEquals("没有可撤回的待审核申请", service.withdraw(1, 5));
        assertEquals("该社团不存在", service.withdraw(99999, 5));
    }

    // ---------------- 退出社团 ----------------

    @Test
    public void quitRemovesMembership() {
        assertEquals("你还不是「青年志愿者协会」的成员", service.quit(2, 4));

        // student1(4) 是社团 1 的成员
        assertEquals("已退出「计算机协会」", service.quit(1, 4));
        assertEquals(0, TestDb.queryInt("SELECT COUNT(*) FROM club_member WHERE club_id = 1 AND user_id = 4"));
        assertEquals("该社团不存在", service.quit(99999, 4));
    }

    // ---------------- 审核申请 ----------------

    @Test
    public void approveMakesApplicantMember() {
        assertTrue(service.apply(1, 5, "想加入").startsWith("入团申请已提交"));
        int id = applyId(1, 5);

        assertEquals("已通过「钱同学」的入团申请，该同学已成为社员", service.approve(id));
        assertEquals(1, TestDb.queryInt("SELECT COUNT(*) FROM club_member WHERE club_id = 1 AND user_id = 5"));
        assertEquals("APPROVED", TestDb.queryString("SELECT status FROM club_apply WHERE id = ?", id));
        assertNotNull(TestDb.queryString("SELECT audit_time FROM club_apply WHERE id = ?", id));

        assertEquals("该申请已处理过，不能重复审核", service.approve(id));
        assertEquals("申请不存在", service.approve(99999));
    }

    @Test
    public void rejectStoresRemarkOrDefault() {
        assertTrue(service.apply(1, 5, "申请").startsWith("入团申请已提交"));
        int id = applyId(1, 5);
        assertEquals("已驳回「钱同学」的入团申请", service.reject(id, " 暂无空余名额 "));
        assertEquals("REJECTED", TestDb.queryString("SELECT status FROM club_apply WHERE id = ?", id));
        assertEquals("暂无空余名额", TestDb.queryString("SELECT audit_remark FROM club_apply WHERE id = ?", id));

        // 被驳回后可以重新申请，这次审核不填理由 → 默认理由
        assertTrue(service.apply(1, 5, "再次申请").startsWith("入团申请已提交"));
        int id2 = applyId(1, 5);
        assertEquals("已驳回「钱同学」的入团申请", service.reject(id2, " "));
        assertEquals("很遗憾，本次申请未通过", TestDb.queryString("SELECT audit_remark FROM club_apply WHERE id = ?", id2));

        assertEquals("该申请已处理过，不能重复审核", service.reject(id2, "再驳回"));
        assertEquals("申请不存在", service.reject(99999, "x"));
    }

    // ---------------- 查询 ----------------

    @Test
    public void listByClubAndUserAndPendingCounts() {
        assertTrue(service.apply(1, 5, "申请").startsWith("入团申请已提交"));
        assertTrue(service.apply(1, 7, "也申请").startsWith("入团申请已提交"));

        List<ClubApply> forLeader = service.listByClub(2);   // leader1 → 社团 1
        assertEquals(2, forLeader.size());

        List<ClubApply> forUser = service.listByUser(5);
        assertEquals(1, forUser.size());
        assertEquals("钱同学", forUser.get(0).getRealName());
        assertEquals("计算机协会", forUser.get(0).getClubName());

        assertEquals(2, service.pendingCount(1));
        assertEquals(2, service.pendingCountAll());

        Club club = service.clubOfLeader(2);
        assertNotNull(club);
        assertEquals("计算机协会", club.getName());
        assertEquals(2, service.count(1));
        assertEquals(2, service.members(1).size());
    }

    @Test
    public void searchReturnsMembershipAndApplicationFlags() {
        List<Club> all = service.search(4, null);       // student1：社团 1 和 5 的成员
        assertEquals(22, all.size());
        Club club1 = null;
        for (Club c : all) {
            if (c.getId() == 1) club1 = c;
        }
        assertNotNull(club1);
        assertEquals(Integer.valueOf(1), club1.getJoined());
        assertEquals("计算机协会", club1.getName());

        List<Club> hits = service.search(4, "计算机");
        assertEquals(1, hits.size());
        assertEquals(Integer.valueOf(1), hits.get(0).getJoined());

        // 提交申请后能看到 PENDING 状态
        assertTrue(service.apply(1, 5, "测试").startsWith("入团申请已提交"));
        List<Club> forUser5 = service.search(5, "计算机");
        assertEquals("PENDING", forUser5.get(0).getApplyStatus());
    }

    // ---------------- 移出成员 ----------------

    @Test
    public void removeMemberRules() {
        assertEquals("你还不是任何社团的负责人", service.removeMember(99999, 4));
        assertEquals("该同学不是本社团的成员", service.removeMember(2, 5));

        assertEquals("已将该同学移出社团", service.removeMember(2, 6)); // student3(6) 是社团 1 成员
        assertEquals(0, TestDb.queryInt("SELECT COUNT(*) FROM club_member WHERE club_id = 1 AND user_id = 6"));
        assertEquals("该同学不是本社团的成员", service.removeMember(2, 6));
    }
}
