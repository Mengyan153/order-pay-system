# 隐私合规的多渠道支付与智能通知订单系统

课程项目名称：**隐私合规的多渠道支付与智能通知订单系统**。在备选「多支付渠道订单系统」基础上，扩展智能通知与隐私合规能力。界面覆盖创建订单、收银台、订单管理、优惠规则、消息通知和隐私审计。支付、退款及通知均使用模拟渠道，请使用界面提供的示例数据。

## 双端入口

| 界面 | 地址 | 说明 |
| --- | --- | --- |
| 客户端 | [商品选购](http://127.0.0.1:8097/order) | 选购、优惠、收银台和我的订单 |
| 管理端 | [经营概览](http://127.0.0.1:8097/admin) | 选择「填入演示密码」后登录，可查全量订单、关闭或退款、配置优惠和重试通知 |

演示流程可先在客户端用示例手机号下单，选择支付渠道，点击「立即支付」再点击「模拟支付成功」。打开管理端，在最新订单中选择该笔订单可查看关联流水或办理退款。回到客户端刷新「我的订单」即可核对结果。

客户订单按当前浏览器和站点隔离。清除站点数据、换端口或换浏览器后，原订单仍可由管理员查询。演示库预置的九笔示例订单只在管理端显示。切换回客户端会保留管理会话，共用设备请在管理端右上角退出登录。

## 运行演示版

在 Windows 上双击 `start-demo.cmd`。服务启动后访问 [演示首页](http://127.0.0.1:8097/)。已启动时再次双击可打开浏览器。运行随附 JAR 需要 Java 17 或更新版本，无需安装 Node.js、MySQL 或 Redis。演示使用 H2 内存库，重启时恢复示例数据。

在任意支持 Java 的平台也可以运行：

```sh
java -jar release/PaySafe-Portal.jar --spring.profiles.active=demo --server.port=8097
```

如需重新构建，请在 Windows 运行 `build-demo.cmd`。构建需要 JDK 17、Maven 3.8+ 和 Node.js 22.12+。脚本执行前后端测试并生成 `release/PaySafe-Portal.jar`。构建完成后在 PowerShell 运行 `./package-portal.ps1` 可生成演示包和源码包。

## 开发和数据库

前后端分离开发时，推荐分别打开两个终端。默认可访问 [开发界面](http://127.0.0.1:5188/)。

| 模式 | 后端命令，在 `backend` 下执行 | 前端命令，在 `frontend` 下执行 |
| --- | --- | --- |
| 独立演示库 | `mvn spring-boot:run -Dspring-boot.run.profiles=demo`，端口 8089 | `npm ci` 后运行 `npm run demo` |
| MySQL + Redis | `mvn spring-boot:run`，端口 8088 | `npm ci` 后运行 `npm run dev` |

**升级旧库**时请先备份，已有订单表且尚无 `owner_hash` 列时执行一次 `sql/upgrade-portal.sql`。历史订单没有浏览器凭据，仅管理端可见。新库直接执行初始化脚本。

非 demo 模式需要在启动前设置 `ADMIN_PASSWORD` 才能管理登录。演示默认密码为 `PaySafe2026`，可用同名环境变量覆盖。外部回调需明确配置 `PAYMENT_CALLBACK_SECRET`，未配置时启动生成随机值。压测端点只接受回环地址请求。

MySQL 8 使用 `sql/init.sql` 初始化。可通过 MySQL 客户端执行 `source`，并启用 UTF-8 字符集。重复执行会保留已有数据，促销规则仅在表为空时初始化。Redis 默认监听 6380，可复用本机实例或通过 `docker compose up -d redis` 启动。部署相关变量为 `DB_URL`、`DB_USER`、`DB_PASSWORD`、`REDIS_HOST`、`REDIS_PORT`、`SERVER_ADDRESS`、`SERVER_PORT`、`ALLOWED_ORIGINS`、`PAYMENT_CALLBACK_SECRET` 和 `PAYMENT_MOCK_ENABLED`。Vite 可通过 `API_TARGET` 调整代理目的地。

演示版绑定本机回环地址。项目的身份与回调配置服务于课程展示，实际支付、统一登录和可靠消息投递需另行设计。

## 功能与验证

| 区域 | 功能 |
| --- | --- |
| 经营概览 | 查看 7 天或 30 天订单趋势、各状态占比、已支付金额和失败通知，点击指标进入明细。 |
| 创建订单 | 商品图卡、可用优惠、最省方案和金额明细。服务端提交前校验金额。 |
| 收银台 | 微信、支付宝、银行卡和数字人民币。刷新后恢复实际流水，按状态显示可用操作。 |
| 订单管理 | 订单数量、金额及状态分布。点击状态筛选，可搜索和分页。 |
| 优惠与通知 | 规则开关、价格试算、失败模拟和单条或批量重试。 |
| 隐私审计 | 脱敏的交易流水、操作结果、分页和检索。 |

后端运行 `mvn test`，前端运行 `npm test`。详情见 [架构与验证](docs/architecture-layers.md)、[设计模式](docs/design-patterns.md)、[接口定义](docs/openapi.yaml) 和 [压测说明](docs/jmeter-guide.md)。
