-- ============ 加入社团功能：社团成员表（学生 ↔ 社团 多对多） ============
USE clubdb;

CREATE TABLE IF NOT EXISTS club_member (
  id        INT NOT NULL AUTO_INCREMENT,
  club_id   INT NOT NULL COMMENT '社团 club.id',
  user_id   INT NOT NULL COMMENT '学生 sys_user.id',
  joined_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_club_user (club_id, user_id),
  KEY idx_member_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='社团成员';

-- 演示数据：先给几个学生加入社团，便于查看“已加入”状态
INSERT IGNORE INTO club_member(club_id, user_id) VALUES
 (1, 4), (3, 5), (1, 6), (2, 7), (5, 4);
