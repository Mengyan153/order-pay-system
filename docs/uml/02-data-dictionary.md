# 数据字典（节选）

## 外部实体

| 编号 | 名称 | 说明 |
| --- | --- | --- |
| E1 | 客户 | 浏览器端持有凭据或登录账户的下单用户 |
| E2 | 管理员 | 持管理会话的经营与配置人员 |
| E3 | 支付渠道 | 微信 / 支付宝 / 银行卡 / 数字人民币 Mock 网关 |
| E4 | 通知通道 | 站内信 / 邮件 / 短信 |

## 数据流

| 编号 | 名称 | 组成 | 来源 → 去向 |
| --- | --- | --- | --- |
| F-01 | 创建订单请求 | 商品名、原价、优惠规则 ID、客户端应付金额、手机号 | 客户 → 1.0 |
| F-02 | 订单回执 | 订单号、状态、脱敏手机号、应付金额 | 1.0 → 客户 |
| F-03 | 支付请求 | 订单号、渠道码、可选银行卡号 | 客户 → 3.0 |
| F-04 | 支付回调 | 订单号、流水号、渠道、密钥、结果 | 支付渠道 → 3.0 |
| F-05 | 通知内容 | 订单号、通道、模板正文 | 4.0 → 通知通道 |
| F-06 | 审计查询条件 | 时间、操作人、路径、结果 | 管理员 → 5.0 |

## 数据存储

| 编号 | 名称 | 主要数据项 | 组织方式 |
| --- | --- | --- | --- |
| D1 | orders | order_no, owner_hash, user_phone, amounts, status, promo_* | 关系表，按 order_no 唯一 |
| D2 | payment_records | trade_no, order_no, channel, bank_card_no, pay_status | 关系表，trade_no 唯一 |
| D3 | promo_rules | rule_type, threshold, discount_value, enabled | 关系表 |
| D4 | notify_logs | order_no, channel, status, retry_count | 关系表 |
| D5 | audit_logs | operator, api_path, result, detail | 关系表，按时间索引 |
