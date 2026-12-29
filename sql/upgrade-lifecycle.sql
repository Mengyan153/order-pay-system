-- 业务链升级：支付有效期与优惠快照。已有库执行一次即可。
USE order_pay_db;

ALTER TABLE orders
  ADD COLUMN promo_name VARCHAR(64) NULL COMMENT '下单时优惠名称快照' AFTER promo_rule_id,
  ADD COLUMN expire_at DATETIME NULL COMMENT '支付截止时间' AFTER status,
  ADD INDEX idx_expire (status, expire_at);
