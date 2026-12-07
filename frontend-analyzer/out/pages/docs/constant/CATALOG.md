# 前端页面行为说明目录：`constant`

已渲染 **30** 篇逐路由 Markdown 文档。

| `pageId` | 路由路径 | 菜单标题 | 复杂度 | 生成方式 | API数 | 摘要 |
| --- | --- | --- | --- | --- | ---: | --- |
| [constant__activity](constant__activity.md) | `/activity` | - | `BRANCHED` | `llm` | 4 | 「活动现场」全屏互动大屏的布局壳路由（/activity，constantRouterMap，meta.hidden: true），自身不承 |
| [constant__activity__message](constant__activity__message.md) | `/activity/message` | message | `SIMPLE_CRUD` | `llm` | 1 | 「实时互动墙」弹幕子页（/activity/message，constantRouterMap 下 /activity 的子路由），以 cr |
| [constant__activity__raffle](constant__activity__raffle.md) | `/activity/raffle` | raffle | `BRANCHED` | `llm` | 2 | 「活动抽奖表」页（/activity/raffle，constantRouterMap 下 /activity 的子路由）在 created |
| [constant__activity__raffleing](constant__activity__raffleing.md) | `/activity/raffleing` | raffleing | `BRANCHED` | `llm` | 4 | 「抽奖进行中」页（/activity/raffleing）是活动现场大屏（父级布局 /activity 默认重定向到 /activity/s |
| [constant__activity__sign](constant__activity__sign.md) | `/activity/sign` | sign | `BRANCHED` | `llm` | 3 | 「活动签到」页（/activity/sign）是活动现场大屏的签到展示屏：左侧展示活动签到二维码，右侧以「最新签到」滚动条实时播报刚签到的用 |
| [constant__activity__vote](constant__activity__vote.md) | `/activity/vote` | vote | `BRANCHED` | `llm` | 5 | 「议事表决」页（/activity/vote）是活动现场大屏的表决看板：默认以列表展示本次活动的全部现场表决事项（序号/表决事项/赞成/反对 |
| [constant__activity__winList](constant__activity__winList.md) | `/activity/winList` | winList | `BRANCHED` | `llm` | 2 | 「中奖总榜」页（/activity/winList）是「活动现场」全屏布局（ActivityLive）下的常量路由子页，按当前活动展示各奖项 |
| [constant__audit__user__iframe](constant__audit__user__iframe.md) | `/audit-user-iframe` | 会员申请 | `BRANCHED` | `llm` | 4 | 会员入会申请审核 iframe 嵌入页（/audit-user-iframe），位于 constantRouterMap 且命中 white |
| [constant__certAutoForNode](constant__certAutoForNode.md) | `/certAutoForNode` | - | `BRANCHED` | `llm` | 4 | 供内网 Node 截图服务调用的证书自动渲染页（/certAutoForNode），位于 constantRouterMap、静态隐藏且命中 |
| [constant__commfunc__ChamberActivity](constant__commfunc__ChamberActivity.md) | `/commfunc/ChamberActivity` | - | `TRIVIAL` | `deterministic_auto` | 0 | 纯重定向路由 `/commfunc/ChamberActivity`（所属域 `constant`），访问后由 Vue Router 自动重 |
| [constant__commfunc__MemberList](constant__commfunc__MemberList.md) | `/commfunc/MemberList` | - | `TRIVIAL` | `deterministic_auto` | 0 | 纯重定向路由 `/commfunc/MemberList`（所属域 `constant`），访问后由 Vue Router 自动重定向至 ` |
| [constant__commfunc__memberOfferList](constant__commfunc__memberOfferList.md) | `/commfunc/memberOfferList` | - | `TRIVIAL` | `deterministic_auto` | 0 | 纯重定向路由 `/commfunc/memberOfferList`（所属域 `constant`），访问后由 Vue Router 自动重 |
| [constant__commfunc__NewsEvents](constant__commfunc__NewsEvents.md) | `/commfunc/NewsEvents` | - | `TRIVIAL` | `deterministic_auto` | 0 | 纯重定向路由 `/commfunc/NewsEvents`（所属域 `constant`），访问后由 Vue Router 自动重定向至 ` |
| [constant__dashboard](constant__dashboard.md) | `/dashboard` | 首页 | `BRANCHED` | `deterministic_auto` | 0 | 共享业务布局路由 `/dashboard`（菜单分组「首页」），挂载共享布局组件 `comp__views__Home`（`src/view |
| [constant__dashboard__expireRemind](constant__dashboard__expireRemind.md) | `/dashboard/expireRemind` | 首页 > 会费预警 | `COMPLEX` | `llm` | 12 | 「会费预警」页（/dashboard/expireRemind）是「首页」布局（/dashboard，component=Home）下显式隐 |
| [constant__dashboard__exportTaskList](constant__dashboard__exportTaskList.md) | `/dashboard/exportTaskList` | 首页 > 导出列表 | `BRANCHED` | `llm` | 3 | 「导出列表」页（/dashboard/exportTaskList）是「首页」布局（/dashboard，component=Home）下显 |
| [constant__dashboard__home](constant__dashboard__home.md) | `/dashboard/home` | 首页 > 首页 | `COMPLEX` | `llm` | 5 | 管理后台登录后的默认工作台首页（/dashboard/home），位于 constantRouterMap，需登录后访问且无管理员级别拦截。 |
| [constant__dashboard__reply](constant__dashboard__reply.md) | `/dashboard/reply` | 首页 > 评论列表 | `BRANCHED` | `llm` | 4 | 「评论列表」页（/dashboard/reply）是首页模块下的单主题评论管理页，由活动/动态文章/相册/供求列表携带 query（id、t |
| [constant__dashboard__replyApply](constant__dashboard__replyApply.md) | `/dashboard/replyApply` | 首页 > 评论审核 | `BRANCHED` | `llm` | 4 | 「评论审核」页（/dashboard/replyApply）是首页模块下的小程序端评论审核工作台，入口为首页「待办事项」的「评论审核」快捷卡 |
| [constant__dashboard__signUpAudit](constant__dashboard__signUpAudit.md) | `/dashboard/signUpAudit` | 首页 > 报名审核 | `COMPLEX` | `llm` | 15 | 「报名审核」页（/dashboard/signUpAudit）是「首页 -> 报名审核」下的报名与缴费审核工作台：路由声明在 constan |
| [constant__login](constant__login.md) | `/login` | - | `COMPLEX` | `llm` | 11 | 本页是秘书处工作台登录页（`/login`），位于 `constantRouterMap` 下且免登录可访问，支持微信/小程序扫码登录（优先 |
| [constant__member__view__iframe](constant__member__view__iframe.md) | `/member-view-iframe` | 会员详情 | `BRANCHED` | `llm` | 3 | 会员档案详情 iframe 嵌入页（/member-view-iframe），位于 constantRouterMap 且命中 whiteL |
| [constant__memberDashboard](constant__memberDashboard.md) | `/memberDashboard` | 会员看板 | `BRANCHED` | `llm` | 2 | 会员数据大屏看板布局容器（/memberDashboard），位于 constantRouterMap 且静态隐藏，访问时自动重定向至子路由 |
| [constant__memberDashboard__home](constant__memberDashboard__home.md) | `/memberDashboard/home` | 会员看板 > 首页 | `BRANCHED` | `llm` | 5 | 「会员看板/首页」（/memberDashboard/home）是协会大屏会员看板的默认子页：属于 constantRouterMap 静态 |
| [constant__memberDashboard__memberList](constant__memberDashboard__memberList.md) | `/memberDashboard/memberList` | 会员看板 > 会员列表 | `SIMPLE_CRUD` | `llm` | 1 | 「会员看板/会员列表」（/memberDashboard/memberList）是由会员区域分布地图点击地市/台湾跳转进入的区域会员清单页： |
| [constant__memberDashboardNew](constant__memberDashboardNew.md) | `/memberDashboardNew` | 会员看板 | `TRIVIAL` | `llm` | 0 | 「会员看板」页（/memberDashboardNew）是一个纯展示型的看板容器：路由声明在 constantRouterMap 静态路由表 |
| [constant__redirect](constant__redirect.md) | `/redirect` | 重定向 | `BRANCHED` | `deterministic_auto` | 0 | 共享业务布局路由 `/redirect`（菜单分组「重定向」），挂载共享布局组件 `comp__views__Home`（`src/view |
| [constant__redirect__path__](constant__redirect__path__.md) | `/redirect/:path(.*)` | 重定向 | `SIMPLE_CRUD` | `llm` | 0 | 纯重定向中转路由（/redirect/:path(.*)，constantRouterMap 下 /redirect 的子路由，无 name |
| [constant__root](constant__root.md) | `/` | - | `TRIVIAL` | `deterministic_auto` | 0 | 纯重定向路由 `/`（所属域 `constant`），访问后由 Vue Router 自动重定向至 `/login`，无独立页面组件与用户交 |
| [constant__subFormList](constant__subFormList.md) | `/subFormList` | - | `BRANCHED` | `llm` | 0 | 本页是通用子表单配置与管理独立入口（`/subFormList`），挂在 `constantRouterMap` 下且默认隐藏于左侧菜单，属 |
