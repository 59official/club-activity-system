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
