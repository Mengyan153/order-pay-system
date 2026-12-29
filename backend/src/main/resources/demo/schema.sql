CREATE TABLE users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  phone VARCHAR(20) NOT NULL UNIQUE,
  password_hash VARCHAR(128) NOT NULL,
  nickname VARCHAR(64) NOT NULL,
  created_at DATETIME NOT NULL
);

CREATE TABLE orders (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, order_no VARCHAR(64) NOT NULL UNIQUE,
  owner_hash CHAR(64), user_phone VARCHAR(20) NOT NULL, product_name VARCHAR(128) NOT NULL,
  original_amount DECIMAL(12,2) NOT NULL, pay_amount DECIMAL(12,2) NOT NULL,
  promo_rule_id BIGINT, promo_name VARCHAR(64), status VARCHAR(32) NOT NULL,
  expire_at DATETIME, created_at DATETIME NOT NULL, updated_at DATETIME NOT NULL
);
CREATE INDEX idx_owner_id ON orders(owner_hash,id);
CREATE INDEX idx_created ON orders(created_at);
CREATE INDEX idx_status ON orders(status);
CREATE INDEX idx_expire ON orders(status, expire_at);

CREATE TABLE payment_records (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, trade_no VARCHAR(64) NOT NULL UNIQUE,
  order_no VARCHAR(64) NOT NULL, channel VARCHAR(32) NOT NULL, bank_card_no VARCHAR(32),
  pay_status VARCHAR(32) NOT NULL, callback_at DATETIME, created_at DATETIME NOT NULL
);
CREATE INDEX idx_payment_order ON payment_records(order_no);

CREATE TABLE promo_rules (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, rule_name VARCHAR(64) NOT NULL,
  rule_type VARCHAR(32) NOT NULL, threshold DECIMAL(12,2), discount_value DECIMAL(12,2) NOT NULL,
  enabled BOOLEAN DEFAULT TRUE, created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE notify_logs (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, order_no VARCHAR(64) NOT NULL,
  channel VARCHAR(32) NOT NULL, content VARCHAR(512) NOT NULL, status VARCHAR(32) NOT NULL,
  retry_count INT NOT NULL DEFAULT 0, created_at DATETIME NOT NULL, updated_at DATETIME NOT NULL
);
CREATE INDEX idx_retry ON notify_logs(status, retry_count, updated_at);

CREATE TABLE audit_logs (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, operator VARCHAR(64) NOT NULL,
  api_path VARCHAR(256) NOT NULL, client_ip VARCHAR(64), result VARCHAR(32) NOT NULL,
  detail VARCHAR(512), created_at DATETIME NOT NULL
);
