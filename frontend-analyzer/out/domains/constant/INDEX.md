# 菜单域索引与确定性导航图：`constant`

- 路由总数：**30**（page=21 / layout=4 / redirect=5）
- 跨页跳转边：**35**（已解析目标路由：27）

## 路由清单

| `pageId` | 类型 | 路由路径 | 菜单标题 | 复杂度 | API数 | 共享组件 | 入/出度 |
| --- | --- | --- | --- | --- | ---: | ---: | ---: |
| `constant__root` | `redirect` | `/` | - | `TRIVIAL` | 0 | 0 | 0/1 |
| `constant__activity` | `layout` | `/activity` | - | `BRANCHED` | 4 | 0 | 1/2 |
| `constant__activity__message` | `page` | `/activity/message` | message | `SIMPLE_CRUD` | 1 | 0 | 0/0 |
| `constant__activity__raffle` | `page` | `/activity/raffle` | raffle | `BRANCHED` | 2 | 0 | 0/1 |
| `constant__activity__raffleing` | `page` | `/activity/raffleing` | raffleing | `BRANCHED` | 4 | 0 | 2/1 |
| `constant__activity__sign` | `page` | `/activity/sign` | sign | `BRANCHED` | 3 | 0 | 1/0 |
| `constant__activity__vote` | `page` | `/activity/vote` | vote | `BRANCHED` | 5 | 0 | 0/0 |
| `constant__activity__winList` | `page` | `/activity/winList` | winList | `BRANCHED` | 2 | 0 | 1/1 |
| `constant__audit__user__iframe` | `page` | `/audit-user-iframe` | 会员申请 | `BRANCHED` | 4 | 2 | 0/0 |
| `constant__certAutoForNode` | `page` | `/certAutoForNode` | - | `BRANCHED` | 4 | 1 | 0/0 |
| `constant__commfunc__ChamberActivity` | `redirect` | `/commfunc/ChamberActivity` | - | `TRIVIAL` | 0 | 0 | 0/1 |
| `constant__commfunc__MemberList` | `redirect` | `/commfunc/MemberList` | - | `TRIVIAL` | 0 | 0 | 0/1 |
| `constant__commfunc__NewsEvents` | `redirect` | `/commfunc/NewsEvents` | - | `TRIVIAL` | 0 | 0 | 0/1 |
| `constant__commfunc__memberOfferList` | `redirect` | `/commfunc/memberOfferList` | - | `TRIVIAL` | 0 | 0 | 0/1 |
| `constant__dashboard` | `layout` | `/dashboard` | 首页 | `BRANCHED` | 0 | 1 | 0/1 |
| `constant__dashboard__expireRemind` | `page` | `/dashboard/expireRemind` | 首页 > 会费预警 | `COMPLEX` | 11 | 3 | 1/5 |
| `constant__dashboard__exportTaskList` | `page` | `/dashboard/exportTaskList` | 首页 > 导出列表 | `BRANCHED` | 1 | 0 | 36/1 |
| `constant__dashboard__home` | `page` | `/dashboard/home` | 首页 > 首页 | `COMPLEX` | 5 | 0 | 8/6 |
| `constant__dashboard__reply` | `page` | `/dashboard/reply` | 首页 > 评论列表 | `BRANCHED` | 4 | 0 | 4/1 |
| `constant__dashboard__replyApply` | `page` | `/dashboard/replyApply` | 首页 > 评论审核 | `BRANCHED` | 4 | 1 | 0/1 |
| `constant__dashboard__signUpAudit` | `page` | `/dashboard/signUpAudit` | 首页 > 报名审核 | `COMPLEX` | 15 | 8 | 2/2 |
| `constant__login` | `page` | `/login` | - | `COMPLEX` | 11 | 0 | 1/4 |
| `constant__member__view__iframe` | `page` | `/member-view-iframe` | 会员详情 | `BRANCHED` | 3 | 2 | 0/0 |
| `constant__memberDashboard` | `layout` | `/memberDashboard` | 会员看板 | `BRANCHED` | 2 | 0 | 2/1 |
| `constant__memberDashboard__home` | `page` | `/memberDashboard/home` | 会员看板 > 首页 | `BRANCHED` | 5 | 0 | 2/1 |
| `constant__memberDashboard__memberList` | `page` | `/memberDashboard/memberList` | 会员看板 > 会员列表 | `SIMPLE_CRUD` | 1 | 0 | 1/1 |
| `constant__memberDashboardNew` | `page` | `/memberDashboardNew` | 会员看板 | `TRIVIAL` | 0 | 0 | 0/0 |
| `constant__redirect` | `layout` | `/redirect` | 重定向 | `BRANCHED` | 0 | 1 | 0/0 |
| `constant__redirect__path__` | `page` | `/redirect/:path(.*)` | 重定向 | `SIMPLE_CRUD` | 0 | 0 | 0/1 |
| `constant__subFormList` | `page` | `/subFormList` | - | `BRANCHED` | 0 | 1 | 0/0 |
