# 前端页面行为说明目录：`stat`

已渲染 **8** 篇逐路由 Markdown 文档。

| `pageId` | 路由路径 | 菜单标题 | 复杂度 | 生成方式 | API数 | 摘要 |
| --- | --- | --- | --- | --- | ---: | --- |
| [stat](stat.md) | `/stat` | 统计报表 | `BRANCHED` | `deterministic_auto` | 0 | 共享业务布局路由 `/stat`（菜单分组「统计报表」），挂载共享布局组件 `comp__views__Home`（`src/views/H |
| [stat__dynamicMemberFee](stat__dynamicMemberFee.md) | `/stat/dynamicMemberFee` | 统计报表 > 会费动态统计 | `BRANCHED` | `llm` | 2 | 「会费动态统计」页（/stat/dynamicMemberFee）位于「统计报表 -> 会费动态统计」，按会员类型、分支机构与起止年份区间统 |
| [stat__memberIndustry](stat__memberIndustry.md) | `/stat/memberIndustry` | 统计报表 > 会员行业 | `SIMPLE_CRUD` | `llm` | 1 | 「会员行业」页（/stat/memberIndustry）位于「统计报表 -> 会员行业」，用「会员行业统计表」纵向表格与柱状图展示本协会会 |
| [stat__operations](stat__operations.md) | `/stat/operations` | 统计报表 > 运营统计 | `BRANCHED` | `llm` | 5 | 本页是「统计报表 > 运营统计」页面（`/stat/operations`），面向总会管理员提供按日/按月/按年维度的运营趋势折线图统计（新 |
| [stat__statActivity](stat__statActivity.md) | `/stat/statActivity` | 统计报表 > 活动标签统计 | `SIMPLE_CRUD` | `llm` | 1 | 「活动标签统计」页（/stat/statActivity）位于「统计报表 -> 活动标签统计」，用卡片网格展示本协会各活动标签及其关联活动数 |
| [stat__statMember](stat__statMember.md) | `/stat/statMember` | 统计报表 > 会员统计 | `BRANCHED` | `llm` | 2 | 「会员统计」页（/stat/statMember）位于「统计报表 -> 会员统计」，用于按起止年份（可选 2022 起至今）与会员等级多选组 |
| [stat__statMemberFee](stat__statMemberFee.md) | `/stat/statMemberFee` | 统计报表 > 会费统计 | `COMPLEX` | `llm` | 12 | 「会费统计」页（/stat/statMemberFee）位于「统计报表 -> 会费统计」，以三张 echarts 饼图卡片（按会员等级缴费金 |
| [stat__tagActivity](stat__tagActivity.md) | `/stat/tagActivity` | 统计报表 > 活动统计 | `BRANCHED` | `llm` | 3 | 「活动统计」页（/stat/tagActivity）位于「统计报表 -> 活动统计」，是上游「活动标签统计」页（/stat/statActi |
