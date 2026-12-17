package com.club.service;

import com.club.dao.ClubDao;
import com.club.dao.ClubMemberDao;
import com.club.entity.Club;
import com.club.entity.ClubApply;
import com.club.entity.ClubMember;

import java.util.ArrayList;
import java.util.List;

/** 加入社团（申请制：学生申请 → 负责人审核 → 通过后成为社员）/ 退团 / 审核。 */
public class ClubMemberService {

    private final ClubMemberDao memberDao = new ClubMemberDao();
    private final ClubDao clubDao = new ClubDao();

    /** 社团广场列表（带成员数、是否已加入、申请状态）。 */
    public List<Club> search(int userId, String keyword) {
        return memberDao.findAllWithMembership(userId, keyword);
    }

    /** 学生提交入团申请。 */
    public String apply(int clubId, int userId, String reason) {
        Club club = clubDao.findById(clubId);
        if (club == null) {
            return "该社团不存在";
        }
        if (memberDao.isMember(clubId, userId)) {
            return "你已经是「" + club.getName() + "」的成员了，无需重复申请";
        }
        String cur = memberDao.findApplyStatus(clubId, userId);
        if ("PENDING".equals(cur)) {
            return "你已提交过申请，请耐心等待负责人审核";
        }
        String r = reason == null ? "" : reason.trim();
        if (r.length() > 200) {
            return "申请理由不能超过 200 个字";
        }
        memberDao.apply(clubId, userId, r.isEmpty() ? null : r);
        return "入团申请已提交，请等待「" + club.getName() + "」负责人审核";
    }

    /** 学生撤回待审核的申请。 */
    public String withdraw(int clubId, int userId) {
        Club club = clubDao.findById(clubId);
        if (club == null) {
            return "该社团不存在";
        }
        if (!"PENDING".equals(memberDao.findApplyStatus(clubId, userId))) {
            return "没有可撤回的待审核申请";
        }
        memberDao.withdraw(clubId, userId);
        return "已撤回对「" + club.getName() + "」的入团申请";
    }

    /** 学生退出社团。 */
    public String quit(int clubId, int userId) {
        Club club = clubDao.findById(clubId);
        if (club == null) {
            return "该社团不存在";
        }
        if (!memberDao.isMember(clubId, userId)) {
            return "你还不是「" + club.getName() + "」的成员";
        }
        memberDao.quit(clubId, userId);
        memberDao.deleteApply(clubId, userId);
        return "已退出「" + club.getName() + "」";
    }

    /** 负责人审核通过入团申请：加入成员表并把申请改为 APPROVED。 */
    public String approve(int applyId) {
        ClubApply ap = memberDao.findApply(applyId);
        if (ap == null) {
            return "申请不存在";
        }
        if (!"PENDING".equals(ap.getStatus())) {
            return "该申请已处理过，不能重复审核";
        }
        memberDao.join(ap.getClubId(), ap.getUserId());
        memberDao.approveApply(applyId);
        return "已通过「" + ap.getRealName() + "」的入团申请，该同学已成为社员";
    }

    /** 负责人驳回入团申请。 */
    public String reject(int applyId, String remark) {
        ClubApply ap = memberDao.findApply(applyId);
        if (ap == null) {
            return "申请不存在";
        }
        if (!"PENDING".equals(ap.getStatus())) {
            return "该申请已处理过，不能重复审核";
        }
        String r = remark == null ? "" : remark.trim();
        if (r.isEmpty()) {
            r = "很遗憾，本次申请未通过";
        }
        if (r.length() > 200) {
            r = r.substring(0, 200);
        }
        memberDao.rejectApply(applyId, r);
        return "已驳回「" + ap.getRealName() + "」的入团申请";
    }

    /** 负责人查看本社团的入团申请。 */
    public List<ClubApply> listByClub(int leaderId) {
        Club club = clubDao.findByLeaderId(leaderId);
        if (club == null) {
            return new ArrayList<ClubApply>();
        }
        return memberDao.findAppliesByClub(club.getId());
    }

    /** 学生查看自己的入团申请。 */
    public List<ClubApply> listByUser(int userId) {
        return memberDao.findAppliesByUser(userId);
    }

    public int pendingCount(int clubId) {
        return memberDao.countPending(clubId);
    }

    public int pendingCountAll() {
        return memberDao.countPendingAll();
    }

    /** 负责人负责的社团。 */
    public Club clubOfLeader(int leaderId) {
        return clubDao.findByLeaderId(leaderId);
    }

    /** 负责人查看本社团成员名单。 */
    public List<ClubMember> members(int clubId) {
        return memberDao.findByClub(clubId);
    }

    public int count(int clubId) {
        return memberDao.countByClub(clubId);
    }

    /** 负责人把某位社员移出社团。 */
    public String removeMember(int leaderId, int memberUserId) {
        Club club = clubDao.findByLeaderId(leaderId);
        if (club == null) {
            return "你还不是任何社团的负责人";
        }
        if (!memberDao.isMember(club.getId(), memberUserId)) {
            return "该同学不是本社团的成员";
        }
        memberDao.removeMember(club.getId(), memberUserId);
        memberDao.deleteApply(club.getId(), memberUserId);
        return "已将该同学移出社团";
    }
}
