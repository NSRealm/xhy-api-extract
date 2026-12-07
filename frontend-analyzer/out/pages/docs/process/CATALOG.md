# 前端页面行为说明目录：`process`

已渲染 **3** 篇逐路由 Markdown 文档。

| `pageId` | 路由路径 | 菜单标题 | 复杂度 | 生成方式 | API数 | 摘要 |
| --- | --- | --- | --- | --- | ---: | --- |
| [process](process.md) | `/process` | 流程管理 | `BRANCHED` | `deterministic_auto` | 0 | 共享业务布局路由 `/process`（菜单分组「流程管理」），挂载共享布局组件 `comp__views__Home`（`src/view |
| [process__document__detail](process__document__detail.md) | `/process/document/detail` | 流程管理 > 公文详情 | `TRIVIAL` | `deterministic_auto` | 0 | 纯重定向路由 `/process/document/detail`（所属域 `process`），访问后由 Vue Router 自动重定向 |
| [process__document__seal](process__document__seal.md) | `/process/document/seal` | 流程管理 > 印章管理 | `TRIVIAL` | `deterministic_auto` | 0 | 纯重定向路由 `/process/document/seal`（所属域 `process`），访问后由 Vue Router 自动重定向至  |
