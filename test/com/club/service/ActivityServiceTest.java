package com.club.service;

import com.club.entity.Activity;
import com.club.support.TestDb;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/** ActivityService 单元测试：发布校验、审核状态机、终止、归档、公开列表过滤。 */
public class ActivityServiceTest {

    private final ActivityService service = new ActivityService();

    @Before
    public void resetDatabase() {
        TestDb.resetSchema();
    }

    private Activity validActivity() {
        Activity a = new Activity();
        a.setTitle("单元测试活动");
        a.setContent("内容");
        a.setLocation("教学楼 A101");
        a.setActivityTime(TestDb.plusHours(72));
        a.setRegDeadline(TestDb.plusHours(24));
        a.setQuota(20);
        return a;
    }

    private int countByTitle(String title) {
        return TestDb.queryInt("SELECT COUNT(*) FROM activity WHERE title = ?", title);
    }

    // ---------------- 发布 ----------------

    @Test
    public void publishValidActivityBecomesPendingWithSignCode() {
        Activity a = validActivity();
        assertEquals("OK", service.publish(a, 2));   // leader1 负责社团 1

        Integer id = TestDb.queryInt("SELECT id FROM activity WHERE title = '单元测试活动'");
        assertNotNull(id);
        assertEquals("PENDING", TestDb.queryString("SELECT audit_status FROM activity WHERE id = ?", id));
        assertEquals(1, TestDb.queryInt("SELECT reg_open FROM activity WHERE id = ?", id));
        assertEquals(1, TestDb.queryInt("SELECT club_id FROM activity WHERE id = ?", id));
        String code = TestDb.queryString("SELECT sign_code FROM activity WHERE id = ?", id);
        assertTrue("签到码应为 6 位数字", code != null && code.matches("\\d{6}"));
    }

    @Test
    public void publishRejectsInvalidFields() {
        Activity a = validActivity();
        a.setTitle("   ");
        assertEquals("活动名称不能为空", service.publish(a, 2));

        a = validActivity();
        a.setLocation("");
        assertEquals("活动地点不能为空", service.publish(a, 2));

        a = validActivity();
        a.setQuota(0);
        assertEquals("名额上限必须大于 0", service.publish(a, 2));

        a = validActivity();
        a.setQuota(null);
        assertEquals("名额上限必须大于 0", service.publish(a, 2));

        a = validActivity();
        a.setActivityTime(TestDb.minusHours(1));
        assertEquals("活动时间必须晚于当前时间", service.publish(a, 2));

        a = validActivity();
        a.setActivityTime(null);
        assertEquals("活动时间必须晚于当前时间", service.publish(a, 2));

        a = validActivity();
        a.setRegDeadline(TestDb.plusHours(96));      // 截止晚于活动时间
        assertEquals("报名截止时间必须早于活动时间", service.publish(a, 2));

        a = validActivity();
        a.setRegDeadline(null);
        assertEquals("报名截止时间必须早于活动时间", service.publish(a, 2));

        a = validActivity();
        a.setRegDeadline(TestDb.minusHours(1));      // 截止已过
        assertEquals("报名截止时间必须晚于当前时间", service.publish(a, 2));

        assertEquals("所有校验失败的请求都不应写库", 0, countByTitle("单元测试活动"));
    }

    @Test
    public void publishRejectsLeaderWithoutClub() {
        assertEquals("未找到你负责的社团", service.publish(validActivity(), 9999));
    }

    @Test
    public void publishRejectsClubWithoutPublishPermission() {
        TestDb.update("UPDATE club SET publish_permission = 0 WHERE id = 1");
        assertEquals("你的社团发布权限尚未通过管理员审核，不能发布活动", service.publish(validActivity(), 2));
        assertEquals(0, countByTitle("单元测试活动"));
    }

    // ---------------- 审核 ----------------

    @Test
    public void auditApprovesPendingActivity() {
        int id = TestDb.insertActivity("待审核活动", "PENDING", 0, 1, 10);
        assertEquals("OK", service.audit(id, true, "同意举办"));

        Activity a = service.findById(id);
        assertEquals("APPROVED", a.getAuditStatus());
        assertEquals("同意举办", a.getAuditRemark());
        assertNotNull(a.getAuditTime());
    }

    @Test
    public void auditRejectsWithRemarkOrDefaultRemark() {
        int id1 = TestDb.insertActivity("待驳回活动A", "PENDING", 0, 1, 10);
        assertEquals("OK", service.audit(id1, false, " 时间冲突 "));
        assertEquals("REJECTED", TestDb.queryString("SELECT audit_status FROM activity WHERE id = ?", id1));
        assertEquals("时间冲突", TestDb.queryString("SELECT audit_remark FROM activity WHERE id = ?", id1));

        int id2 = TestDb.insertActivity("待驳回活动B", "PENDING", 0, 1, 10);
        assertEquals("OK", service.audit(id2, false, "  "));
        assertEquals("未通过社团管理员审核", TestDb.queryString("SELECT audit_remark FROM activity WHERE id = ?", id2));
    }

    @Test
    public void auditRejectsAlreadyProcessedOrMissingActivity() {
        assertEquals("活动不存在", service.audit(99999, true, null));

        int id = TestDb.insertActivity("待审核活动", "PENDING", 0, 1, 10);
        assertEquals("OK", service.audit(id, true, null));
        assertEquals("该活动申请已经审核过，不能重复操作", service.audit(id, false, "再驳回一次"));

        assertEquals("该活动申请已经审核过，不能重复操作", service.audit(1, true, null)); // 种子数据里已经是 APPROVED
    }

    @Test
    public void auditCannotApproveActivityWhoseTimeHasPassed() {
        int id = TestDb.insertActivity("已过期待审活动", "PENDING", 0, 1, 10,
                TestDb.minusHours(2), TestDb.minusHours(3), "123456");
        assertEquals("活动时间已过，不能通过审核，请驳回该申请", service.audit(id, true, null));
        assertEquals("PENDING", TestDb.queryString("SELECT audit_status FROM activity WHERE id = ?", id));

        // 驳回仍然可以
        assertEquals("OK", service.audit(id, false, "活动时间已过"));
    }

    // ---------------- 公开列表 ----------------

    @Test
    public void findPublicOnlyReturnsApprovedActiveActivities() {
        TestDb.insertActivity("UNITPUB-通过", "APPROVED", 0, 1, 10);
        TestDb.insertActivity("UNITPUB-待审", "PENDING", 0, 1, 10);
        TestDb.insertActivity("UNITPUB-驳回", "REJECTED", 0, 1, 10);
        TestDb.insertActivity("UNITPUB-已归档", "APPROVED", 3, 0, 10);
        TestDb.insertActivity("UNITPUB-已终止", "APPROVED", 4, 0, 10);

        List<Activity> list = service.findPublic(null, "UNITPUB");
        assertEquals(1, list.size());
        assertEquals("UNITPUB-通过", list.get(0).getTitle());
    }

    // ---------------- 终止 ----------------

    @Test
    public void terminateOngoingActivityAndCannotRepeat() {
        int id = TestDb.insertActivity("进行中活动", "APPROVED", 0, 1, 20);
        assertEquals("OK", service.terminate(id));
        assertEquals(4, TestDb.queryInt("SELECT status FROM activity WHERE id = ?", id));
        assertEquals(0, TestDb.queryInt("SELECT reg_open FROM activity WHERE id = ?", id));
        assertEquals("该活动已结束、已归档或已终止，不能终止", service.terminate(id));
        assertEquals("活动不存在", service.terminate(99999));

        int archived = TestDb.insertActivity("归档活动", "APPROVED", 3, 0, 20);
        assertEquals("该活动已结束、已归档或已终止，不能终止", service.terminate(archived));
    }

    // ---------------- 归档 ----------------

    @Test
    public void archiveRulesAndHappyPath() {
        int id = TestDb.insertActivity("已结束活动", "APPROVED", 0, 1, 10,
                TestDb.minusHours(2), TestDb.minusHours(3), "123456");
        assertEquals("OK", service.archive(id, 2));          // leader1 归档本社团活动
        assertEquals(3, TestDb.queryInt("SELECT status FROM activity WHERE id = ?", id));
        assertEquals("活动已归档", service.archive(id, 2));

        int future = TestDb.insertActivity("未开始活动", "APPROVED", 0, 1, 10);
        assertEquals("活动尚未开始，不能归档", service.archive(future, 2));

        int otherClub = TestDb.insertActivity("别社团活动", "APPROVED", 0, 1, 10,
                TestDb.minusHours(2), TestDb.minusHours(3), "123456");
        TestDb.update("UPDATE activity SET club_id = 2 WHERE id = ?", otherClub);
        assertEquals("只能归档自己社团的活动", service.archive(otherClub, 2));

        assertEquals("活动不存在", service.archive(99999, 2));
    }

    // ---------------- 签到码 ----------------

    @Test
    public void signCodeIsSixDigits() {
        for (int i = 0; i < 20; i++) {
            assertTrue(service.genSignCode().matches("\\d{6}"));
        }
    }
}
