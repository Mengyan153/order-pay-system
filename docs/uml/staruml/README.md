# StarUML 建模说明（课程推荐工具）

任务书要求：**建模工具建议 StarUML 或 ProcessOn**，须提交可编辑源文件。

本目录提供 StarUML 工程入口；图元可由扩展一键生成，或通过 **Cursor ↔ StarUML MCP** 驱动（含原生建图、元素 CRUD、执行任意内置命令）。

## Cursor MCP（已升级到全功能）

工程已写入 `.cursor/mcp.json`（及用户级 `~/.cursor/mcp.json`），使用：

| 组件 | 版本 / 位置 |
| --- | --- |
| MCP Server | `staruml-mcp@0.3.3`（`mcp-server/node_modules/staruml-mcp`） |
| StarUML 扩展 | `staruml-mcp-extension@0.2.2`（`%APPDATA%\StarUML\extensions\user\staruml-mcp-extension\`） |
| 内置 API | `127.0.0.1:58321` |
| 扩展 API | `127.0.0.1:58322` |

**启用步骤：**
1. 用桌面 **`StarUML (Activated)`** 打开，并打开本 `.mdj` 工程
2. 确认扩展已加载：浏览器或 curl 访问 `http://127.0.0.1:58322/` 应返回 JSON
3. Cursor：**Settings → MCP**，找到 `staruml`，点 **Refresh / Reload**
4. 状态变绿后，对话里可调用下列全部工具

若连接失败：不要用 `npx`，应使用 mcp.json 里的 `node.exe + 本地 dist/index.js` 路径。

### MCP 工具清单（19 个）

**内置（:58321，无需扩展也可）：**
- `generate_diagram` — Mermaid 生成图（class / sequence / flowchart / er / mindmap / requirement / state）
- `get_all_diagrams_info` / `get_current_diagram_info` — 读图元信息
- `get_diagram_image_by_id` — 按 ID 导出 PNG 给 AI 看图

**扩展（:58322，需 staruml-mcp-extension）：**
- `get_all_commands` / `execute_command` — 列出并执行 StarUML 全部内置命令（保存、布局、对齐、导出等）
- `get_project_info` / `save_project` / `save_project_as` / `new_project` / `open_project` — 工程生命周期
- `get_element_by_id` / `find_elements` / `create_element` / `update_element` / `delete_element` — 模型元素 CRUD
- `create_element_with_view` / `create_edge_with_view` — 在画布上创建节点与连线（用例/活动/类/顺序等原生图）
- `create_diagram` / `switch_diagram` / `close_diagram` — 原生类型图（非仅 Mermaid）

> `execute_command` 可触发菜单级功能（如 `project:save`、`view:fit-to-window`）。先用 `get_all_commands` 查 ID。

## 使用步骤

1. 用桌面快捷方式 **`StarUML (Activated)`** 打开（或本工程双击 `.mdj`）。
2. 打开工程：`隐私合规多渠道支付订单系统.mdj`  
   - 扩展会在约 2 秒后**自动生成**全部图；若未生成，点菜单：  
     **工具 → PaySafe 大作业 UML → 生成全部 UML 图（推荐）**
3. 左侧模型树应出现：
   - `第2阶段-需求分析`（用例图、活动图）
   - `第3阶段-体系结构与系统设计`（包/组件/部署/类/对象/顺序/状态/模式类图）
4. **File → Save**（`Ctrl+S`）保存 `.mdj` —— **作业交这个文件**；也可让 AI 调用 `save_project`。
5. 插图：打开某张图 → **File → Export Diagram → PNG**，或让 AI 用 `get_diagram_image_by_id`。

> 若菜单里没有 “PaySafe 大作业 UML”：完全退出 StarUML 再开一次，扩展路径为  
> `%APPDATA%\StarUML\extensions\user\paysafe-course-uml\`

## 已覆盖的图（对应任务书）

| 阶段 | 图 |
| --- | --- |
| 需求分析 | 用例图、活动图（下单支付；另两张活动图框架可继续补画） |
| 体系结构 | 包图、组件图、部署图 |
| 详细设计 | 类图-领域核心、类图-分层总览、对象图 |
| 行为 | 顺序图-发起支付、顺序图-支付回调、状态图-订单 |
| 设计模式 | 工厂+适配器、策略、状态、观察者+代理 |

## 数据流图 / ER 图

- **DFD**：你已安装 `staruml-dfd` 扩展，可在 StarUML 中新建 DFD 图，对照 `../数据流图-*.puml` 重绘。
- **ER**：可用 StarUML 的 ERD 扩展，或继续使用 PlantUML `../实体关系图.puml` 作为对照稿；MCP 可用 Mermaid `erDiagram` 或 `create_diagram` + `ERDDiagram`。

## 扩展位置

```
%APPDATA%\StarUML\extensions\user\paysafe-course-uml\
%APPDATA%\StarUML\extensions\user\staruml-mcp-extension\
```

项目内备份：
- `extension-backup/`（PaySafe 生成器，可选同步）
- `extension-staruml-mcp/`（MCP HTTP 扩展备份）

## 与 PlantUML 的关系

`docs/uml/*.puml` 与 `png/` 仍可作为对照与报告插图；**正式可编辑源文件请以本目录 `.mdj` 为准提交**。
