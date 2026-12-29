INSERT INTO promo_rules (rule_name, rule_type, threshold, discount_value) VALUES
('满100减20', 'FULL_REDUCTION', 100, 20),
('满200减50', 'FULL_REDUCTION', 200, 50),
('全场9折', 'DISCOUNT', NULL, 0.90),
('全场8.5折', 'DISCOUNT', NULL, 0.85);

-- 以下示例只在 demo 内存库启用，编号、金额、流水与状态互相对应。
INSERT INTO orders (order_no,user_phone,product_name,original_amount,pay_amount,promo_rule_id,promo_name,status,expire_at,created_at,updated_at)
SELECT CONCAT('O',FORMATDATETIME(t,'yyyyMMddHHmmss'),suffix),phone,product,price,pay,rule,pname,state,
  CASE WHEN state IN ('PENDING','PAYING') THEN DATEADD('MINUTE',30,t) ELSE NULL END,t,t FROM
(VALUES
('703EA5','13700003199','设计模式实战手册',89,89,NULL,NULL,'CLOSED',DATEADD('DAY',-4,NOW())),
('19E341','13900004713','年度会员套餐',365,315,2,'满200减50','PENDING',DATEADD('DAY',-3,NOW())),
('6F238D','13600006380','软件架构精品课',199,179,1,'满100减20','PAID',DATEADD('DAY',-2,NOW())),
('904B2D','13700003678','设计模式实战手册',89,80.10,3,'全场9折','REFUNDED',DATEADD('HOUR',-20,NOW())),
('309E73','13500006523','年度会员套餐',365,310.25,4,'全场8.5折','PAYING',DATEADD('HOUR',-4,NOW())),
('5B89F1','13900002731','软件架构精品课',199,179,1,'满100减20','CLOSED',DATEADD('MINUTE',-146,NOW())),
('06BF7A','18600002174','年度会员套餐',365,315,2,'满200减50','PAID',DATEADD('MINUTE',-54,NOW())),
('8DE903','13600001270','设计模式实战手册',89,89,NULL,NULL,'PENDING',DATEADD('MINUTE',-25,NOW())),
('06A15C','13800138000','软件架构精品课',199,169.15,4,'全场8.5折','PAID',DATEADD('MINUTE',-6,NOW()))
) AS samples(suffix,phone,product,price,pay,rule,pname,state,t);

INSERT INTO payment_records (trade_no,order_no,channel,bank_card_no,pay_status,callback_at,created_at)
SELECT CONCAT('TX',SUBSTRING(order_no,4)),order_no,
  CASE id WHEN 7 THEN 'BANK' WHEN 5 THEN 'DCEP' WHEN 9 THEN 'WECHAT' ELSE 'ALIPAY' END,
  CASE WHEN id=7 THEN '6222********0123' ELSE NULL END,
  CASE WHEN status='PAYING' THEN 'INIT' ELSE 'SUCCESS' END,
  CASE WHEN status='PAYING' THEN NULL ELSE created_at END,created_at
FROM orders WHERE status IN ('PAID','PAYING','REFUNDED') ORDER BY id;

INSERT INTO notify_logs (order_no,channel,content,status,retry_count,created_at,updated_at)
SELECT order_no,'INBOX',CONCAT('【站内信】',product_name,' 已支付，实付 ',pay_amount,' 元。'),
'SUCCESS',0,created_at,created_at FROM orders WHERE status='PAID' ORDER BY id;

INSERT INTO audit_logs (operator,api_path,client_ip,result,detail,created_at)
SELECT 'demo','/order/create','127.0.0.1','SUCCESS','创建订单',created_at FROM orders ORDER BY id;
