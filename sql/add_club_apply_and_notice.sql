-- ============================================================
-- 升级：入团申请（学生申请 → 社团负责人审核）+ 系统公告
-- 适用：在已有 clubdb 数据库上执行一次
-- ============================================================
USE clubdb;

CREATE TABLE IF NOT EXISTS club_apply (
  id           INT NOT NULL AUTO_INCREMENT,
  club_id      INT NOT NULL COMMENT '申请加入的社团',
  user_id      INT NOT NULL COMMENT '申请学生 sys_user.id',
  reason       VARCHAR(255) DEFAULT NULL COMMENT '申请理由',
  status       ENUM('PENDING','APPROVED','REJECTED') NOT NULL DEFAULT 'PENDING' COMMENT '待审核/已通过/已驳回',
  apply_time   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
  audit_time   DATETIME DEFAULT NULL COMMENT '审核时间',
  audit_remark VARCHAR(255) DEFAULT NULL COMMENT '审核意见（驳回理由）',
  PRIMARY KEY (id),
  UNIQUE KEY uk_apply_club_user (club_id, user_id),
  KEY idx_apply_user (user_id),
  KEY idx_apply_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='入团申请';

CREATE TABLE IF NOT EXISTS announcement (
  id         INT NOT NULL AUTO_INCREMENT,
  title      VARCHAR(100) NOT NULL COMMENT '公告标题',
  content    VARCHAR(1000) NOT NULL COMMENT '公告内容',
  admin_id   INT DEFAULT NULL COMMENT '发布管理员',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统公告';

INSERT INTO announcement(title, content)
SELECT '欢迎使用社团活动报名与签到管理系统',
       '同学们可以在「社团广场」提交入团申请，等待社团负责人审核通过后成为正式成员；在「活动大厅」查看并报名社团活动，活动当天用签到码完成签到。请及时关注公告，了解最新的社团活动安排。'
WHERE NOT EXISTS (SELECT 1 FROM announcement);
