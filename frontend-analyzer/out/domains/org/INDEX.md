# 菜单域索引与确定性导航图：`org`

- 路由总数：**20**（page=19 / layout=1 / redirect=0）
- 跨页跳转边：**71**（已解析目标路由：70）

## 路由清单

| `pageId` | 类型 | 路由路径 | 菜单标题 | 复杂度 | API数 | 共享组件 | 入/出度 |
| --- | --- | --- | --- | --- | ---: | ---: | ---: |
| `org` | `layout` | `/org` | 机构管理 | `BRANCHED` | 0 | 1 | 0/1 |
| `org__JobSetting` | `page` | `/org/JobSetting` | 机构管理 > 职务设置 | `COMPLEX` | 15 | 2 | 1/5 |
| `org__activityCreate` | `page` | `/org/activityCreate` | 机构管理 > 创建活动 | `BRANCHED` | 4 | 0 | 1/3 |
| `org__activityLedger` | `page` | `/org/activityLedger` | 机构管理 > 活动台账 | `BRANCHED` | 5 | 1 | 10/3 |
| `org__activityLedgerDetail` | `page` | `/org/activityLedgerDetail` | 机构管理 > 台账详情 | `COMPLEX` | 10 | 2 | 4/4 |
| `org__activityRecords` | `page` | `/org/activityRecords` | 机构管理 > 申请记录 | `BRANCHED` | 5 | 1 | 0/1 |
| `org__activityStageFill` | `page` | `/org/activityStageFill` | 机构管理 > 填写阶段表单 | `COMPLEX` | 6 | 1 | 2/2 |
| `org__activityTopicConfig` | `page` | `/org/activityTopicConfig` | 机构管理 > 主题配置 | `BRANCHED` | 5 | 0 | 1/3 |
| `org__applyActivity` | `page` | `/org/applyActivity` | 机构管理 > 发起活动 | `COMPLEX` | 3 | 1 | 1/4 |
| `org__auditMemberOffer` | `page` | `/org/auditMemberOffer` | 机构管理 > 任职申请 | `COMPLEX` | 5 | 7 | 0/4 |
| `org__branchDetail` | `page` | `/org/branchDetail` | 机构管理 > 分支机构详情 | `COMPLEX` | 11 | 0 | 4/3 |
| `org__branchList` | `page` | `/org/branchList` | 机构管理 > 分支机构 | `COMPLEX` | 13 | 1 | 4/9 |
| `org__committeeStageConfig` | `page` | `/org/committeeStageConfig` | 机构管理 > 阶段任务配置 | `BRANCHED` | 1 | 1 | 1/3 |
| `org__councilSetting` | `page` | `/org/councilSetting` | 机构管理 > 理事会 | `COMPLEX` | 13 | 1 | 1/9 |
| `org__memberOfferList` | `page` | `/org/memberOfferList` | 机构管理 > 任职列表 | `COMPLEX` | 12 | 6 | 4/5 |
| `org__offerManage` | `page` | `/org/offerManage` | 机构管理 > 任职管理 | `COMPLEX` | 15 | 3 | 6/4 |
| `org__offerPayStat` | `page` | `/org/offerPayStat` | 机构管理 > 任职缴费统计 | `BRANCHED` | 3 | 0 | 2/2 |
| `org__offerVoteList` | `page` | `/org/offerVoteList` | 机构管理 > 任职投票评选 | `COMPLEX` | 6 | 1 | 1/2 |
| `org__offerVoteResult` | `page` | `/org/offerVoteResult` | 机构管理 > 任职投票结果 | `COMPLEX` | 8 | 4 | 1/4 |
| `org__secretariat` | `page` | `/org/secretariat` | 机构管理 > 秘书处 | `COMPLEX` | 9 | 1 | 0/0 |
