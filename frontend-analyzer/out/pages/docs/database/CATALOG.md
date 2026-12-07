# 前端页面行为说明目录：`database`

已渲染 **3** 篇逐路由 Markdown 文档。

| `pageId` | 路由路径 | 菜单标题 | 复杂度 | 生成方式 | API数 | 摘要 |
| --- | --- | --- | --- | --- | ---: | --- |
| [database](database.md) | `/database` | 行业数据库 | `BRANCHED` | `deterministic_auto` | 0 | 共享业务布局路由 `/database`（菜单分组「行业数据库」），挂载共享布局组件 `comp__views__Home`（`src/vi |
| [database__productLib](database__productLib.md) | `/database/productLib` | 行业数据库 > 产品库 | `COMPLEX` | `llm` | 6 | 「行业数据库 → 产品库」列表页（/database/productLib）供秘书处维护官网产品库：首屏 created 中按源码顺序同步发 |
| [database__productLibEdit](database__productLibEdit.md) | `/database/productLibEdit` | 行业数据库 > 编辑产品 | `BRANCHED` | `llm` | 4 | 「行业数据库 → 编辑产品」路由（/database/productLibEdit，本地路由声明 meta.hidden: true）是产品 |
