# 前端页面行为说明目录：`org`

已渲染 **20** 篇逐路由 Markdown 文档。

| `pageId` | 路由路径 | 菜单标题 | 复杂度 | 生成方式 | API数 | 摘要 |
| --- | --- | --- | --- | --- | ---: | --- |
| [org](org.md) | `/org` | 机构管理 | `BRANCHED` | `deterministic_auto` | 0 | 共享业务布局路由 `/org`（菜单分组「机构管理」），挂载共享布局组件 `comp__views__Home`（`src/views/Ho |
| [org__activityCreate](org__activityCreate.md) | `/org/activityCreate` | 机构管理 > 创建活动 | `BRANCHED` | `llm` | 4 | 「创建活动」页（/org/activityCreate）挂在「机构管理」下，是活动台账「创建活动」的落地页。进入时读取 $route.que |
| [org__activityLedger](org__activityLedger.md) | `/org/activityLedger` | 机构管理 > 活动台账 | `BRANCHED` | `llm` | 5 | 「活动台账」页（/org/activityLedger）位于「机构管理 -> 活动台账」，是专委会活动申报台账的主入口：总会秘书处（bran |
| [org__activityLedgerDetail](org__activityLedgerDetail.md) | `/org/activityLedgerDetail` | 机构管理 > 台账详情 | `COMPLEX` | `llm` | 10 | 「台账详情」页（/org/activityLedgerDetail，路由名 activityLedgerDetail）是机构管理域下专委会活 |
| [org__activityRecords](org__activityRecords.md) | `/org/activityRecords` | 机构管理 > 申请记录 | `BRANCHED` | `llm` | 5 | 「申请记录」页（/org/activityRecords?topicId=）位于「机构管理 -> 申请记录」，是某个专委会主题下申请记录的壳 |
| [org__activityStageFill](org__activityStageFill.md) | `/org/activityStageFill` | 机构管理 > 填写阶段表单 | `COMPLEX` | `llm` | 6 | 「填写阶段表单」页（/org/activityStageFill?instanceId=&activityId=&taskId=&recor |
| [org__activityTopicConfig](org__activityTopicConfig.md) | `/org/activityTopicConfig` | 机构管理 > 主题配置 | `BRANCHED` | `llm` | 5 | 「主题配置」页（/org/activityTopicConfig）位于「机构管理 -> 主题配置」，是总会秘书处维护专委会申报主题的配置页： |
| [org__applyActivity](org__applyActivity.md) | `/org/applyActivity` | 机构管理 > 发起活动 | `COMPLEX` | `llm` | 3 | 「发起活动」页（/org/applyActivity）挂在「机构管理 -> 发起活动」下，是专委会（分支机构）按申报主题填写并提交活动申请表 |
| [org__auditMemberOffer](org__auditMemberOffer.md) | `/org/auditMemberOffer` | 机构管理 > 任职申请 | `COMPLEX` | `llm` | 5 | 「任职申请」页（/org/auditMemberOffer）位于「机构管理 -> 任职申请」，是协会分支机构任职申请的审核工作台：列表展示申 |
| [org__branchDetail](org__branchDetail.md) | `/org/branchDetail` | 机构管理 > 分支机构详情 | `COMPLEX` | `llm` | 11 | 「分支机构详情」页（/org/branchDetail）属于「机构管理」下的分支机构详情，通常由分支机构列表页 /org/branchLis |
| [org__branchList](org__branchList.md) | `/org/branchList` | 机构管理 > 分支机构 | `COMPLEX` | `llm` | 13 | 「分支机构」页（/org/branchList，路由名 orgBranchList）与「理事会」（/org/councilSetting）、 |
| [org__committeeStageConfig](org__committeeStageConfig.md) | `/org/committeeStageConfig` | 机构管理 > 阶段任务配置 | `BRANCHED` | `llm` | 1 | 「阶段任务配置」页（/org/committeeStageConfig）是专委会活动「通用阶段任务引擎」的业务壳：本页只负责三件事——校验进 |
| [org__councilSetting](org__councilSetting.md) | `/org/councilSetting` | 机构管理 > 理事会 | `COMPLEX` | `llm` | 13 | 「理事会」页（/org/councilSetting，左侧菜单「机构管理 -> 理事会」）的入口组件 src/views/member/or |
| [org__JobSetting](org__JobSetting.md) | `/org/JobSetting` | 机构管理 > 职务设置 | `COMPLEX` | `llm` | 15 | 「职务设置」页（/org/JobSetting）位于「机构管理 -> 职务设置」，是协会任职职务（机构职务）字典的维护页。同一份 jobSe |
| [org__memberOfferList](org__memberOfferList.md) | `/org/memberOfferList` | 机构管理 > 任职列表 | `COMPLEX` | `llm` | 12 | 「任职列表」页（/org/memberOfferList）位于左侧导航「机构管理 -> 任职列表」，是协会个人/单位会员任职记录（任职编号、 |
| [org__offerManage](org__offerManage.md) | `/org/offerManage` | 机构管理 > 任职管理 | `COMPLEX` | `llm` | 15 | 「任职管理」页（/org/offerManage）位于「机构管理 -> 任职管理」，是某个分支机构（或总会）的任职申请、任职候选与正式任职一 |
| [org__offerPayStat](org__offerPayStat.md) | `/org/offerPayStat` | 机构管理 > 任职缴费统计 | `BRANCHED` | `llm` | 3 | 「任职缴费统计」页（/org/offerPayStat）位于「机构管理 -> 任职缴费统计」，从正式任职列表的「更多功能」进入，按「机构 + |
| [org__offerVoteList](org__offerVoteList.md) | `/org/offerVoteList` | 机构管理 > 任职投票评选 | `COMPLEX` | `llm` | 6 | 「任职投票评选」页（/org/offerVoteList）位于「机构管理 -> 任职投票评选」，按分支机构列出任职（等额表决）投票组，是本机 |
| [org__offerVoteResult](org__offerVoteResult.md) | `/org/offerVoteResult` | 机构管理 > 任职投票结果 | `COMPLEX` | `llm` | 8 | 「任职投票结果」页（/org/offerVoteResult）位于「机构管理 -> 任职投票结果」，复用议事表决事项页 src/views/ |
| [org__secretariat](org__secretariat.md) | `/org/secretariat` | 机构管理 > 秘书处 | `COMPLEX` | `llm` | 9 | 「秘书处」页（/org/secretariat）位于「机构管理 -> 秘书处」，维护协会秘书处的部门（新增 / 改名 / 删除）及各部门成员 |
