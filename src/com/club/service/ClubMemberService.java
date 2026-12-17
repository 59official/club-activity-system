package com.club.service;

import com.club.dao.ClubDao;
import com.club.dao.ClubMemberDao;
import com.club.entity.Club;
import com.club.entity.ClubMember;

import java.util.List;

/** 加入社团 / 退出社团 / 查看社团成员。 */
public class ClubMemberService {

    private final ClubMemberDao memberDao = new ClubMemberDao();
    private final ClubDao clubDao = new ClubDao();

    /** 社团广场列表（带成员数、是否已加入）。 */
    public List<Club> search(int userId, String keyword) {
        return memberDao.findAllWithMembership(userId, keyword);
    }

    /** 学生加入社团，返回给用户看的提示信息。 */
    public String join(int clubId, int userId) {
        Club club = clubDao.findById(clubId);
        if (club == null) {
            return "该社团不存在";
        }
        if (memberDao.isMember(clubId, userId)) {
            return "你已经是「" + club.getName() + "」的成员了，无需重复加入";
        }
        memberDao.join(clubId, userId);
        return "已成功加入「" + club.getName() + "」";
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
        return "已退出「" + club.getName() + "」";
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
}
