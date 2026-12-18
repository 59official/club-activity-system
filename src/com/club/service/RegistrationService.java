package com.club.service;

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
        if (!"APPROVED".equals(a.getAuditStatus())) return "该活动申请尚未通过社团管理员审核，暂不可报名";
        if (a.getStatus() != null && a.getStatus() == 4) return "该活动已被社团管理员终止，不能报名";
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
        Registration r = regDao.find(activityId, userId);
        if (r == null) return "未找到可取消的报名";
        if (!"REGISTERED".equals(r.getStatus())) return "已签到或已标记缺席，不能取消报名";
        if (a.getStatus() != null && (a.getStatus() == 3 || a.getStatus() == 4)) return "该活动已结束或已终止，不能取消报名";
        if (a.getRegDeadline().before(new Timestamp(System.currentTimeMillis()))) {
            return "报名已截止，不能取消";
        }
        int rows = regDao.delete(activityId, userId);
        if (rows > 0 && a.getRegOpen() != null && a.getRegOpen() == 0) {
            // 取消后释放名额：若此前因满员自动关闭报名，则重新开放
            activityDao.reopenRegOpen(activityId);
        }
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
        if (!"REGISTERED".equals(r.getStatus())) return "你已签到或已标记缺席";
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
