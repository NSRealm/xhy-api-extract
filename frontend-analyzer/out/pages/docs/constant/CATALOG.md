# 前端页面行为说明目录：`constant`

已渲染 **14** 篇逐路由 Markdown 文档。

| `pageId` | 路由路径 | 菜单标题 | 复杂度 | 生成方式 | API数 | 摘要 |
| --- | --- | --- | --- | --- | ---: | --- |
| [constant__audit__user__iframe](constant__audit__user__iframe.md) | `/audit-user-iframe` | 会员申请 | `BRANCHED` | `llm` | 4 | 会员入会申请审核 iframe 嵌入页（/audit-user-iframe），位于 constantRouterMap 且命中 white |
| [constant__certAutoForNode](constant__certAutoForNode.md) | `/certAutoForNode` | - | `BRANCHED` | `llm` | 4 | 供内网 Node 截图服务调用的证书自动渲染页（/certAutoForNode），位于 constantRouterMap、静态隐藏且命中 |
| [constant__commfunc__ChamberActivity](constant__commfunc__ChamberActivity.md) | `/commfunc/ChamberActivity` | - | `TRIVIAL` | `deterministic_auto` | 0 | 纯重定向路由 `/commfunc/ChamberActivity`（所属域 `constant`），访问后由 Vue Router 自动重 |
| [constant__commfunc__MemberList](constant__commfunc__MemberList.md) | `/commfunc/MemberList` | - | `TRIVIAL` | `deterministic_auto` | 0 | 纯重定向路由 `/commfunc/MemberList`（所属域 `constant`），访问后由 Vue Router 自动重定向至 ` |
| [constant__commfunc__memberOfferList](constant__commfunc__memberOfferList.md) | `/commfunc/memberOfferList` | - | `TRIVIAL` | `deterministic_auto` | 0 | 纯重定向路由 `/commfunc/memberOfferList`（所属域 `constant`），访问后由 Vue Router 自动重 |
| [constant__commfunc__NewsEvents](constant__commfunc__NewsEvents.md) | `/commfunc/NewsEvents` | - | `TRIVIAL` | `deterministic_auto` | 0 | 纯重定向路由 `/commfunc/NewsEvents`（所属域 `constant`），访问后由 Vue Router 自动重定向至 ` |
| [constant__dashboard](constant__dashboard.md) | `/dashboard` | 首页 | `BRANCHED` | `deterministic_auto` | 0 | 共享业务布局路由 `/dashboard`（菜单分组「首页」），挂载共享布局组件 `comp__views__Home`（`src/view |
| [constant__dashboard__home](constant__dashboard__home.md) | `/dashboard/home` | 首页 > 首页 | `COMPLEX` | `llm` | 5 | 管理后台登录后的默认工作台首页（/dashboard/home），位于 constantRouterMap，需登录后访问且无管理员级别拦截。 |
| [constant__login](constant__login.md) | `/login` | - | `COMPLEX` | `llm` | 11 | 本页是秘书处工作台登录页（`/login`），位于 `constantRouterMap` 下且免登录可访问，支持微信/小程序扫码登录（优先 |
| [constant__member__view__iframe](constant__member__view__iframe.md) | `/member-view-iframe` | 会员详情 | `BRANCHED` | `llm` | 3 | 会员档案详情 iframe 嵌入页（/member-view-iframe），位于 constantRouterMap 且命中 whiteL |
| [constant__memberDashboard](constant__memberDashboard.md) | `/memberDashboard` | 会员看板 | `BRANCHED` | `llm` | 2 | 会员数据大屏看板布局容器（/memberDashboard），位于 constantRouterMap 且静态隐藏，访问时自动重定向至子路由 |
| [constant__redirect](constant__redirect.md) | `/redirect` | 重定向 | `BRANCHED` | `deterministic_auto` | 0 | 共享业务布局路由 `/redirect`（菜单分组「重定向」），挂载共享布局组件 `comp__views__Home`（`src/view |
| [constant__root](constant__root.md) | `/` | - | `TRIVIAL` | `deterministic_auto` | 0 | 纯重定向路由 `/`（所属域 `constant`），访问后由 Vue Router 自动重定向至 `/login`，无独立页面组件与用户交 |
| [constant__subFormList](constant__subFormList.md) | `/subFormList` | - | `BRANCHED` | `llm` | 0 | 本页是通用子表单配置与管理独立入口（`/subFormList`），挂在 `constantRouterMap` 下且默认隐藏于左侧菜单，属 |
