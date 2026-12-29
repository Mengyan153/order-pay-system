# 隐私合规的多渠道支付与智能通知订单系统 · 前端

使用 Vue 3、Vite 和 Lucide，面向桌面和窄屏。建议 Node.js 22.12 或更新版本。

| 命令 | 功能 |
| --- | --- |
| `npm ci` | 安装锁定的依赖 |
| `npm run dev` | 开发界面，默认代理到 8088 |
| `npm run demo` | 开发界面，默认代理到 8089 |
| `npm test` | 校验计价格式、输入和状态相关逻辑 |
| `npm run build` | 输出静态前端到 `dist`，默认以 `/api` 访问后端 |
| `npm run standalone` | 为 Spring Boot 构建同源页面，输出到 `dist-standalone` |

`src/api` 管理服务端交互，`src/composables` 提供加载、取消和分页管理，`src/components` 承载共享交互，`src/layouts` 分离客户端与管理端导航，`src/views` 包含选购、支付、订单、登录、统计及运营页面。独立托管静态页面时，配置路由回退到 `index.html`，并让 `/api` 代理到后端，转发时剥离该前缀。
