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
  audit_status VARCHAR(16)  NOT NULL DEFAULT 'APPROVED' COMMENT '审核状态：PENDING待审核/APPROVED已通过/REJECTED已驳回',
  audit_remark VARCHAR(255) NULL COMMENT '审核意见（驳回理由）',
  apply_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请提交时间',
  audit_time   DATETIME     NULL COMMENT '审核时间',
  created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_club (club_id),
  KEY idx_time (activity_time),
  KEY idx_audit (audit_status)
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

-- ============================================================
-- 社团数据扩充：新增 20 个社团（id 3 ~ 22）及对应负责人账号
-- 负责人账号：leader3 ~ leader22，密码均为 123456
-- 新社团 publish_permission = 1（已通过发布权限），可直接发布活动
-- ============================================================
USE clubdb;
SET NAMES utf8mb4;

INSERT INTO sys_user (username, password, real_name, role, club_id, enabled) VALUES
('leader3',  MD5('leader3123456'),  '陈同学', 'leader', NULL, 1),
('leader4',  MD5('leader4123456'),  '林同学', 'leader', NULL, 1),
('leader5',  MD5('leader5123456'),  '黄同学', 'leader', NULL, 1),
('leader6',  MD5('leader6123456'),  '何同学', 'leader', NULL, 1),
('leader7',  MD5('leader7123456'),  '罗同学', 'leader', NULL, 1),
('leader8',  MD5('leader8123456'),  '高同学', 'leader', NULL, 1),
('leader9',  MD5('leader9123456'),  '梁同学', 'leader', NULL, 1),
('leader10', MD5('leader10123456'), '宋同学', 'leader', NULL, 1),
('leader11', MD5('leader11123456'), '唐同学', 'leader', NULL, 1),
('leader12', MD5('leader12123456'), '许同学', 'leader', NULL, 1),
('leader13', MD5('leader13123456'), '韩同学', 'leader', NULL, 1),
('leader14', MD5('leader14123456'), '冯同学', 'leader', NULL, 1),
('leader15', MD5('leader15123456'), '邓同学', 'leader', NULL, 1),
('leader16', MD5('leader16123456'), '曹同学', 'leader', NULL, 1),
('leader17', MD5('leader17123456'), '彭同学', 'leader', NULL, 1),
('leader18', MD5('leader18123456'), '曾同学', 'leader', NULL, 1),
('leader19', MD5('leader19123456'), '肖同学', 'leader', NULL, 1),
('leader20', MD5('leader20123456'), '田同学', 'leader', NULL, 1),
('leader21', MD5('leader21123456'), '董同学', 'leader', NULL, 1),
('leader22', MD5('leader22123456'), '袁同学', 'leader', NULL, 1);

INSERT INTO club (name, description, leader_id, publish_permission) VALUES
('摄影协会',           '校园采风、人像摄影与后期修图交流',                       (SELECT id FROM sys_user WHERE username = 'leader3'),  1),
('舞蹈协会',           '街舞、民族舞、芭蕾形体训练与晚会演出',                     (SELECT id FROM sys_user WHERE username = 'leader4'),  1),
('音乐协会',           '乐队排练、民谣弹唱与校园歌手大赛',                         (SELECT id FROM sys_user WHERE username = 'leader5'),  1),
('书法协会',           '硬笔软笔书法教学、作品展览与笔会',                         (SELECT id FROM sys_user WHERE username = 'leader6'),  1),
('美术协会',           '素描、水彩、插画与手绘海报创作',                           (SELECT id FROM sys_user WHERE username = 'leader7'),  1),
('篮球协会',           '院系篮球联赛、日常训练与裁判培训',                         (SELECT id FROM sys_user WHERE username = 'leader8'),  1),
('足球协会',           '校园足球联赛、足球技巧训练与观赛活动',                     (SELECT id FROM sys_user WHERE username = 'leader9'),  1),
('羽毛球协会',         '每周球约、新生杯单打双打比赛',                             (SELECT id FROM sys_user WHERE username = 'leader10'), 1),
('乒乓球协会',         '国球角、师生友谊赛与技术交流',                             (SELECT id FROM sys_user WHERE username = 'leader11'), 1),
('轮滑协会',           '平滑练习、刷街活动与新生轮滑体验课',                       (SELECT id FROM sys_user WHERE username = 'leader12'), 1),
('动漫协会',           '二次元文化交流、Cosplay 与校园动漫展',                    (SELECT id FROM sys_user WHERE username = 'leader13'), 1),
('戏剧社',             '话剧排练、剧本创作与校园戏剧节',                           (SELECT id FROM sys_user WHERE username = 'leader14'), 1),
('辩论协会',           '思辨训练、校际辩论赛与演讲分享',                           (SELECT id FROM sys_user WHERE username = 'leader15'), 1),
('模拟联合国协会',     '国际议题研讨与模拟联合国会议',                             (SELECT id FROM sys_user WHERE username = 'leader16'), 1),
('数学建模协会',       '建模培训、美赛国赛组队与经验分享',                         (SELECT id FROM sys_user WHERE username = 'leader17'), 1),
('电子设计协会',       '焊接实践、单片机开发与智能车竞赛',                         (SELECT id FROM sys_user WHERE username = 'leader18'), 1),
('机器人协会',         '机器人搭建、ROS 入门与竞赛集训',                          (SELECT id FROM sys_user WHERE username = 'leader19'), 1),
('环保协会',           '垃圾分类宣传、旧物改造与植树活动',                         (SELECT id FROM sys_user WHERE username = 'leader20'), 1),
('心理协会',           '心理健康讲座、朋辈互助与树洞信箱',                         (SELECT id FROM sys_user WHERE username = 'leader21'), 1),
('文学社',             '读书分享、征文比赛与社刊编辑',                             (SELECT id FROM sys_user WHERE username = 'leader22'), 1);

-- 回填负责人所属社团（sys_user.club_id）
UPDATE sys_user u
JOIN club c ON c.leader_id = u.id
SET u.club_id = c.id
WHERE u.role = 'leader' AND u.club_id IS NULL;

-- ============ 加入社团功能：社团成员表 ============
CREATE TABLE IF NOT EXISTS club_member (
  id        INT NOT NULL AUTO_INCREMENT,
  club_id   INT NOT NULL,
  user_id   INT NOT NULL,
  joined_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_club_user (club_id, user_id),
  KEY idx_member_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='社团成员';
INSERT IGNORE INTO club_member(club_id, user_id) VALUES (1,4),(3,5),(1,6),(2,7),(5,4);

-- ============ 入团申请 + 系统公告 ============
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
