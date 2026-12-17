-- ============================================================
-- 活动申请审核（2026-12-17）
-- 负责人「申请发布活动」→ 状态 PENDING → 社团管理员审核
--   通过 APPROVED：活动出现在活动大厅，可报名
--   驳回 REJECTED：不公开，负责人可在"我的活动"看到驳回理由
-- 存量活动（已发布）视为已通过。
-- ============================================================
USE clubdb;
SET NAMES utf8mb4;

ALTER TABLE activity
  ADD COLUMN audit_status VARCHAR(16) NOT NULL DEFAULT 'APPROVED'
      COMMENT '审核状态：PENDING待审核 / APPROVED已通过 / REJECTED已驳回' AFTER status,
  ADD COLUMN audit_remark VARCHAR(255) NULL COMMENT '审核意见（驳回理由）' AFTER audit_status,
  ADD COLUMN apply_time   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请提交时间' AFTER audit_remark,
  ADD COLUMN audit_time   DATETIME NULL COMMENT '审核时间' AFTER apply_time,
  ADD KEY idx_audit (audit_status);

-- 存量活动视为审核通过，审核/申请时间用创建时间补上
UPDATE activity
   SET audit_status = 'APPROVED',
       apply_time = created_at,
       audit_time = created_at
 WHERE audit_status = 'APPROVED';
