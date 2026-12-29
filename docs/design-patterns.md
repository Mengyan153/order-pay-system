# 设计模式落地说明（报告可直接引用）

## 1. 创建型：工厂方法（PaymentFactory）

- **问题**：订单核心不应关心微信 / 支付宝 / 银行卡 / 数字人民币的差异报文。
- **做法**：`PaymentAdapter` 统一接口；`PaymentFactory` 按渠道码返回适配器。
- **可修改性证明**：新增 `DigitalRmbPaymentAdapter`（DCEP）只需新增一个类并 `@Component`，工厂通过 Spring 自动收集，**订单 Service 零修改**。
- **类路径**：`domain/payment/*`

## 2. 结构型：适配器（PaymentAdapter）

- **问题**：外部支付网关接口不一致。
- **做法**：四个适配器内部 `Thread.sleep(200)` Mock 耗时，统一返回 `PaymentResult`。
- **类路径**：`WechatPaymentAdapter` / `AlipayPaymentAdapter` / `BankPaymentAdapter` / `DigitalRmbPaymentAdapter`

## 3. 结构型：代理（AOP `@PrivacyAudit`）

- **问题**：查询/支付接口会返回手机号、银行卡号等敏感字段。
- **做法**：切面记录成功、失败和访问路径，写入 `audit_logs`。字段序列化器在输出时屏蔽手机号和卡号，异常格式统一隐藏。新建银行卡流水在写库前即脱敏。
- **类路径**：`aop/PrivacyAudit.java`、`aop/PrivacyAuditAspect.java`

## 4. 行为型：策略（PromoStrategy）

- **问题**：满减、折扣计价规则不同且需可插拔。
- **做法**：`FullReductionStrategy` / `DiscountStrategy`，由 `PromoEngine` 按规则类型选择。
- **类路径**：`domain/promo/*`

## 5. 行为型：状态（OrderState）

- **问题**：订单状态非法跳转（如已关闭再支付）。
- **做法**：状态对象封装允许的迁移；`OrderStateMachine` 委托当前状态。
- **流转**：PENDING → PAYING → PAID → REFUNDING → REFUNDED；PENDING/PAYING → CLOSED

## 6. 行为型：观察者（ApplicationEvent）

- **问题**：支付成功后通知不应阻塞主流程。
- **做法**：发布 `PaymentSuccessEvent` / `RefundSuccessEvent`；事务提交后，`@TransactionalEventListener` 和 `@Async` 触发站内信、邮件和短信监听器。
- **可用性补充**：失败记录进 `notify_logs`，`NotifyRetryService` 指数退避重试。

## ATAM 重构对照

| 版本 | 特征 | 预期效果 |
|------|------|----------|
| V1 `/order/pay/v1/bench` | 无 Redis 锁，同步通知每路 300ms | 延迟高、吞吐低 |
| V2 `/order/pay/v2/bench` | Redis 幂等锁，异步观察者通知 | 延迟下降、TPS 上升 |
