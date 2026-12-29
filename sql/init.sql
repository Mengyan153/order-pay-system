-- 隐私合规的多渠道支付与智能通知订单系统
-- 数据库初始化脚本（5 张核心表）

CREATE DATABASE IF NOT EXISTS order_pay_db
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE order_pay_db;


-- 0. 客户用户表
CREATE TABLE IF NOT EXISTS users (
  id            BIGINT PRIMARY KEY AUTO_INCREMENT,
  phone         VARCHAR(20)  NOT NULL UNIQUE COMMENT '登录手机号',
  password_hash VARCHAR(128) NOT NULL COMMENT '盐值与密码摘要',
  nickname      VARCHAR(64)  NOT NULL COMMENT '昵称',
  created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_phone (phone)
) ENGINE=InnoDB COMMENT='客户用户表';

-- 1. 订单表
CREATE TABLE IF NOT EXISTS orders (
  id            BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_no      VARCHAR(64)  NOT NULL UNIQUE COMMENT '订单号',
  owner_hash    CHAR(64)     NULL COMMENT '客户凭据摘要',
  user_phone    VARCHAR(20)  NOT NULL COMMENT '用户手机号',
  product_name  VARCHAR(128) NOT NULL COMMENT '商品名称',
  original_amount DECIMAL(12,2) NOT NULL COMMENT '原价',
  pay_amount    DECIMAL(12,2) NOT NULL COMMENT '实付金额',
  promo_rule_id BIGINT       NULL COMMENT '促销规则ID',
  promo_name    VARCHAR(64)  NULL COMMENT '下单时优惠名称快照',
  status        VARCHAR(32)  NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/PAYING/PAID/REFUNDING/REFUNDED/CLOSED',
  expire_at     DATETIME     NULL COMMENT '支付截止时间',
  created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_owner_id (owner_hash,id),
  INDEX idx_created (created_at),
  INDEX idx_phone (user_phone),
  INDEX idx_status (status),
  INDEX idx_expire (status, expire_at)
) ENGINE=InnoDB COMMENT='订单表';

-- 2. 支付流水表
CREATE TABLE IF NOT EXISTS payment_records (
  id            BIGINT PRIMARY KEY AUTO_INCREMENT,
  trade_no      VARCHAR(64)  NOT NULL UNIQUE COMMENT '流水号',
  order_no      VARCHAR(64)  NOT NULL COMMENT '订单号',
  channel       VARCHAR(32)  NOT NULL COMMENT 'WECHAT/ALIPAY/BANK/DCEP',
  bank_card_no  VARCHAR(32)  NULL COMMENT '银行卡号（新流水仅保存脱敏值）',
  pay_status    VARCHAR(32)  NOT NULL DEFAULT 'INIT' COMMENT 'INIT/SUCCESS/FAIL/CLOSED',
  callback_at   DATETIME     NULL COMMENT '回调时间',
  created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_order_no (order_no)
) ENGINE=InnoDB COMMENT='支付流水表';

-- 3. 促销规则表
CREATE TABLE IF NOT EXISTS promo_rules (
  id            BIGINT PRIMARY KEY AUTO_INCREMENT,
  rule_name     VARCHAR(64)  NOT NULL COMMENT '规则名称',
  rule_type     VARCHAR(32)  NOT NULL COMMENT 'FULL_REDUCTION/DISCOUNT',
  threshold     DECIMAL(12,2) NULL COMMENT '门槛金额（满减用）',
  discount_value DECIMAL(12,2) NOT NULL COMMENT '减免金额或折扣率',
  enabled       TINYINT(1)   NOT NULL DEFAULT 1 COMMENT '是否启用',
  created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='促销规则表';

-- 4. 通知记录表
CREATE TABLE IF NOT EXISTS notify_logs (
  id            BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_no      VARCHAR(64)  NOT NULL COMMENT '订单号',
  channel       VARCHAR(32)  NOT NULL COMMENT 'INBOX/EMAIL/SMS',
  content       VARCHAR(512) NOT NULL COMMENT '发送内容',
  status        VARCHAR(32)  NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/SUCCESS/FAIL',
  retry_count   INT          NOT NULL DEFAULT 0 COMMENT '重试次数',
  created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_order_no (order_no),
  INDEX idx_retry (status, retry_count, updated_at)
) ENGINE=InnoDB COMMENT='通知记录表';

-- 5. 隐私审计日志表
CREATE TABLE IF NOT EXISTS audit_logs (
  id            BIGINT PRIMARY KEY AUTO_INCREMENT,
  operator      VARCHAR(64)  NOT NULL COMMENT '操作人',
  api_path      VARCHAR(256) NOT NULL COMMENT '访问接口',
  client_ip     VARCHAR(64)  NULL COMMENT 'IP',
  result        VARCHAR(32)  NOT NULL COMMENT 'SUCCESS/FAIL',
  detail        VARCHAR(512) NULL COMMENT '操作详情',
  created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_created (created_at)
) ENGINE=InnoDB COMMENT='隐私审计日志表';

-- 仅为空表初始化种子数据，重复执行保留已有订单、规则及审计记录。
INSERT INTO promo_rules (rule_name, rule_type, threshold, discount_value, enabled)
SELECT * FROM (
  SELECT '满100减20' AS rule_name, 'FULL_REDUCTION' AS rule_type, 100.00 AS threshold, 20.00 AS discount_value, 1 AS enabled
  UNION ALL SELECT '满200减50', 'FULL_REDUCTION', 200.00, 50.00, 1
  UNION ALL SELECT '全场9折', 'DISCOUNT', NULL, 0.90, 1
  UNION ALL SELECT '全场8.5折', 'DISCOUNT', NULL, 0.85, 1
) AS seeds
WHERE NOT EXISTS (SELECT 1 FROM promo_rules);
