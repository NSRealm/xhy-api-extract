# 前端页面行为说明目录：`finance`

已渲染 **2** 篇逐路由 Markdown 文档。

| `pageId` | 路由路径 | 菜单标题 | 复杂度 | 生成方式 | API数 | 摘要 |
| --- | --- | --- | --- | --- | ---: | --- |
| [finance](finance.md) | `/finance` | 财务管理 | `BRANCHED` | `deterministic_auto` | 0 | 共享业务布局路由 `/finance`（菜单分组「财务管理」），挂载共享布局组件 `comp__views__Home`（`src/view |
| [finance__donateList](finance__donateList.md) | `/finance/donateList` | 财务管理 > 捐款列表 | `COMPLEX` | `llm` | 6 | 活动捐款/赞助记录管理页（/finance/donateList），属于 asyncRouterMap 动态路由且静态隐藏，需登录后访问且不 |
