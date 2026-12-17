-- ============================================================
-- 社团活动报名与签到管理系统 建库建表脚本
-- 数据库：clubdb（utf8mb4），MySQL 8.0
-- 账号：hosp / hosp123456（专用账号，非 root）
-- ============================================================
CREATE DATABASE IF NOT EXISTS clubdb
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;
USE clubdb;

SET NAMES utf8mb4;

-- ------------------------------------------------------------
-- 1. 系统用户表：管理员 / 社团负责人 / 普通学生
-- ------------------------------------------------------------
DROP TABLE IF EXISTS sign_record;
DROP TABLE IF EXISTS registration;
DROP TABLE IF EXISTS activity;
DROP TABLE IF EXISTS club;
DROP TABLE IF EXISTS sys_user;

CREATE TABLE sys_user (
  id          INT          NOT NULL AUTO_INCREMENT,
  username    VARCHAR(50)  NOT NULL COMMENT '登录名',
  password   VARCHAR(64)  NOT NULL COMMENT 'MD5(登录名+密码)',
  real_name  VARCHAR(50)  NOT NULL COMMENT '真实姓名',
  role       ENUM('admin','leader','student') NOT NULL COMMENT '角色',
  club_id    INT          NULL COMMENT '负责人所属社团',
  enabled    TINYINT      NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
  created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户';

-- ------------------------------------------------------------
-- 2. 社团表
-- ------------------------------------------------------------
CREATE TABLE club (
  id                 INT          NOT NULL AUTO_INCREMENT,
  name               VARCHAR(100) NOT NULL COMMENT '社团名称',
  description        VARCHAR(500) NULL COMMENT '社团简介',
  leader_id          INT          NOT NULL COMMENT '负责人 sys_user.id',
  publish_permission TINYINT      NOT NULL DEFAULT 0 COMMENT '0待审核 1已通过',
  created_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_leader (leader_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='社团';

-- ------------------------------------------------------------
-- 3. 活动表（负责人发布：时间、地点、名额上限、报名截止）
-- ------------------------------------------------------------
CREATE TABLE activity (
  id           INT          NOT NULL AUTO_INCREMENT,
  club_id      INT          NOT NULL COMMENT '所属社团',
  title        VARCHAR(100) NOT NULL COMMENT '活动名称',
  content      VARCHAR(1000) NULL COMMENT '活动说明',
  location     VARCHAR(100) NOT NULL COMMENT '活动地点',
  activity_time DATETIME    NOT NULL COMMENT '活动时间',
  quota        INT          NOT NULL DEFAULT 0 COMMENT '名额上限',
  reg_deadline DATETIME     NOT NULL COMMENT '报名截止时间',
  sign_code    CHAR(6)      NULL COMMENT '现场签到码（发布时生成）',
  reg_open     TINYINT      NOT NULL DEFAULT 1 COMMENT '报名是否开放（满员自动关）',
  status       TINYINT      NOT NULL DEFAULT 0 COMMENT '0报名中 1进行中 2已结束 3已归档',
  created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_club (club_id),
  KEY idx_time (activity_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动';

-- ------------------------------------------------------------
-- 4. 报名表（一人一次：唯一键兜底）
-- ------------------------------------------------------------
CREATE TABLE registration (
  id           INT      NOT NULL AUTO_INCREMENT,
  activity_id  INT      NOT NULL,
  user_id      INT      NOT NULL,
  r_status     ENUM('REGISTERED','SIGNED','ABSENT') NOT NULL DEFAULT 'REGISTERED',
  registered_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_act_user (activity_id, user_id),
  KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报名记录';

-- ------------------------------------------------------------
-- 5. 签到流水（签到码 / 表单签到均留痕）
-- ------------------------------------------------------------
CREATE TABLE sign_record (
  id          INT      NOT NULL AUTO_INCREMENT,
  activity_id INT      NOT NULL,
  user_id     INT      NOT NULL,
  method      ENUM('CODE','FORM') NOT NULL COMMENT '签到方式',
  signed_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_act (activity_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='签到流水';

-- ------------------------------------------------------------
-- 初始数据
-- 密码 = MD5(username + 123456)
--   admin/123456   leader1/123456   leader2/123456   student1~4/123456
-- ------------------------------------------------------------
INSERT INTO sys_user (username, password, real_name, role, club_id, enabled) VALUES
('admin',   MD5('admin123456'),   '系统管理员', 'admin',   NULL, 1),
('leader1', MD5('leader1123456'), '张社团',     'leader', 1,    1),
('leader2', MD5('leader2123456'), '李社长',     'leader', 2,    1),
('student1',MD5('student1123456'),'赵同学',    'student', NULL, 1),
('student2',MD5('student2123456'),'钱同学',    'student', NULL, 1),
('student3',MD5('student3123456'),'孙同学',    'student', NULL, 1),
('student4',MD5('student4123456'),'周同学',    'student', NULL, 1);

INSERT INTO club (id, name, description, leader_id, publish_permission) VALUES
(1, '计算机协会', '技术交流、编程竞赛、黑客马拉松', 2, 1),
(2, '青年志愿者协会', '公益服务、社区活动', 3, 1);

INSERT INTO activity (club_id, title, content, location, activity_time, quota, reg_deadline, sign_code, reg_open, status) VALUES
(1, 'Java Web 入门训练营', '三天入门 Java Web 开发，含 Servlet、JSP、JDBC', '教学楼 A302', '2026-12-20 14:00:00', 30, '2026-12-19 22:00:00', '418392', 1, 0),
(1, '校园开源软件分享会', '开源项目解析与经验分享', '图书馆报告厅', '2026-12-26 19:00:00', 60, '2026-12-25 22:00:00', '730561', 1, 0),
(2, '社区敬老志愿服务', '前往阳光社区陪伴老人', '阳光社区活动中心', '2026-12-22 09:00:00', 20, '2026-12-20 22:00:00', '205847', 1, 0);
