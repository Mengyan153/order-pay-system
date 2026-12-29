-- 仅旧库需要执行一次。已有订单只对管理员可见。
USE order_pay_db;
ALTER TABLE orders
  ADD COLUMN owner_hash CHAR(64) NULL,
  ADD INDEX idx_owner_id (owner_hash,id),
  ADD INDEX idx_created (created_at);
