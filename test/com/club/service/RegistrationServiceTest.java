package com.club.service;

import com.club.support.TestDb;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;

/** RegistrationService 单元测试：报名、取消报名、签到码签到、满员自动关闭与重新开放。 */
public class RegistrationServiceTest {

    private final RegistrationService service = new RegistrationService();

    @Before
    public void resetDatabase() {
        TestDb.resetSchema();
    }

    private String regStatus(int activityId, int userId) {
        return TestDb.queryString("SELECT r_status FROM registration WHERE activity_id = ? AND user_id = ?",
                activityId, userId);
    }

    private int regCount(int activityId) {
        return TestDb.queryInt("SELECT COUNT(*) FROM registration WHERE activity_id = ?", activityId);
    }

    // ---------------- 报名 ----------------

    @Test
    public void registerSucceedsForApprovedOpenActivity() {
        int id = TestDb.insertActivity("可报名活动", "APPROVED", 0, 1, 10);
        assertEquals("OK", service.register(id, 4));
        assertEquals("REGISTERED", regStatus(id, 4));
        assertEquals(1, regCount(id));
        assertEquals(1, TestDb.queryInt("SELECT COUNT(*) FROM registration WHERE activity_id = ? AND user_id = 4", id));
    }

    @Test
    public void registerRejectsNotApprovedActivity() {
        int pending = TestDb.insertActivity("待审活动", "PENDING", 0, 1, 10);
        assertEquals("该活动申请尚未通过社团管理员审核，暂不可报名", service.register(pending, 4));

        int rejected = TestDb.insertActivity("已驳回活动", "REJECTED", 0, 1, 10);
        assertEquals("该活动申请尚未通过社团管理员审核，暂不可报名", service.register(rejected, 4));
    }

    @Test
    public void registerRejectsTerminatedActivity() {
        int id = TestDb.insertActivity("已终止活动", "APPROVED", 4, 0, 10);
        assertEquals("该活动已被社团管理员终止，不能报名", service.register(id, 4));
    }

    @Test
    public void registerRejectsClosedOrFullRegistration() {
        int closed = TestDb.insertActivity("报名已关闭", "APPROVED", 0, 0, 10);
        assertEquals("报名已截止或名额已满", service.register(closed, 4));
    }

    @Test
    public void registerRejectsWhenDeadlinePassed() {
        int id = TestDb.insertActivity("截止已过活动", "APPROVED", 0, 1, 10,
                TestDb.plusHours(24), TestDb.minusHours(1), "654321");
        assertEquals("报名已截止", service.register(id, 4));
        assertEquals(0, regCount(id));
    }

    @Test
    public void registerRejectsDuplicateRegistration() {
        int id = TestDb.insertActivity("重复报名活动", "APPROVED", 0, 1, 10);
        assertEquals("OK", service.register(id, 4));
        assertEquals("你已报名过该活动，不能重复报名", service.register(id, 4));
        assertEquals(1, regCount(id));
    }

    @Test
    public void fullActivityClosesRegistrationAndCancelReopensIt() {
        int id = TestDb.insertActivity("一个名额活动", "APPROVED", 0, 1, 1);
        assertEquals("OK", service.register(id, 4));
        assertEquals("满员后自动关闭报名", 0, TestDb.queryInt("SELECT reg_open FROM activity WHERE id = ?", id));

        assertEquals("报名已截止或名额已满", service.register(id, 5));

        // 取消报名应释放名额并把报名重新打开
        assertEquals("OK", service.cancel(id, 4));
        assertEquals(0, regCount(id));
        assertEquals("取消后重新开放报名", 1, TestDb.queryInt("SELECT reg_open FROM activity WHERE id = ?", id));

        assertEquals("OK", service.register(id, 5));
    }

    @Test
    public void registerRejectsFullActivityEvenIfRegOpenStillOne() {
        int id = TestDb.insertActivity("已满未关活动", "APPROVED", 0, 1, 1);
        TestDb.update("INSERT INTO registration(activity_id, user_id, r_status) VALUES (?, 4, 'REGISTERED')", id);
        assertEquals("名额已满，报名失败", service.register(id, 5));
        assertEquals(0, TestDb.queryInt("SELECT reg_open FROM activity WHERE id = ?", id));
    }

    @Test
    public void registerFailsForMissingActivity() {
        assertEquals("活动不存在", service.register(99999, 4));
    }

    // ---------------- 取消报名 ----------------

    @Test
    public void cancelRejectsMissingOrSignedRegistration() {
        assertEquals("活动不存在", service.cancel(99999, 4));

        int id = TestDb.insertActivity("取消报名活动", "APPROVED", 0, 1, 10);
        assertEquals("未找到可取消的报名", service.cancel(id, 4));

        assertEquals("OK", service.register(id, 4));
        assertEquals("OK", service.signInByCode(id, 4, "135790"));
        assertEquals("已签到或已标记缺席，不能取消报名", service.cancel(id, 4));
        assertNotNull("已签到的报名记录不能被取消", regStatus(id, 4));
    }

    @Test
    public void cancelRejectedWhenActivityEndedOrDeadlinePassed() {
        int ended = TestDb.insertActivity("已结束活动", "APPROVED", 3, 1, 10);
        TestDb.update("INSERT INTO registration(activity_id, user_id, r_status) VALUES (?, 4, 'REGISTERED')", ended);
        assertEquals("该活动已结束或已终止，不能取消报名", service.cancel(ended, 4));

        int overdue = TestDb.insertActivity("截止已过活动", "APPROVED", 0, 1, 10,
                TestDb.plusHours(24), TestDb.minusHours(1), "654321");
        TestDb.update("INSERT INTO registration(activity_id, user_id, r_status) VALUES (?, 4, 'REGISTERED')", overdue);
        assertEquals("报名已截止，不能取消", service.cancel(overdue, 4));
    }

    // ---------------- 现场签到 ----------------

    @Test
    public void signInByCodeMarksSignedAndWritesSignRecord() {
        int id = TestDb.insertActivity("签到活动", "APPROVED", 0, 1, 10, TestDb.plusHours(2),
                TestDb.plusHours(1), "246810");
        assertEquals("OK", service.register(id, 4));
        assertEquals("OK", service.signInByCode(id, 4, "246810"));

        assertEquals("SIGNED", regStatus(id, 4));
        assertEquals(1, TestDb.queryInt(
                "SELECT COUNT(*) FROM sign_record WHERE activity_id = ? AND user_id = 4 AND method = 'CODE'", id));
        // 已签到后不能再签
        assertEquals("你已签到或已标记缺席", service.signInByCode(id, 4, "246810"));
    }

    @Test
    public void signInByCodeRejectsInvalidStates() {
        int id = TestDb.insertActivity("签到活动2", "APPROVED", 0, 1, 10, TestDb.plusHours(2),
                TestDb.plusHours(1), "111222");

        assertEquals("活动不存在", service.signInByCode(99999, 4, "111222"));

        assertEquals("签到码错误", service.signInByCode(id, 4, "000000"));
        assertEquals("你未报名该活动，无法签到", service.signInByCode(id, 4, "111222"));

        assertEquals("OK", service.register(id, 4));
        assertEquals("签到码错误", service.signInByCode(id, 4, null));

        // 活动已归档后不能签到
        TestDb.update("UPDATE activity SET status = 3 WHERE id = ?", id);
        assertEquals("活动不在进行中，无法签到", service.signInByCode(id, 4, "111222"));
    }

    @Test
    public void markSignedAndMarkAbsentUpdateStatus() {
        int id = TestDb.insertActivity("人工点名活动", "APPROVED", 0, 1, 10);
        assertEquals("OK", service.register(id, 4));
        int regId = TestDb.queryInt("SELECT id FROM registration WHERE activity_id = ? AND user_id = 4", id);

        assertEquals(1, service.markSigned(regId));
        assertEquals("SIGNED", regStatus(id, 4));

        assertEquals(1, service.markAbsent(regId));
        assertEquals("ABSENT", regStatus(id, 4));
        assertFalse("缺席后不再是 REGISTERED", "REGISTERED".equals(regStatus(id, 4)));
    }
}
