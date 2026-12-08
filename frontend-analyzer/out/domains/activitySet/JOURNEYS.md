# 跨页核心业务旅程：活动管理（`activitySet`）

> 域概览：共收录 **76** 条路由（含共享布局路由 `/activitySet` 与重定向路由 `/activitySet/defaultSignForm`）、**124** 条跳转边。全域名下所有路由均配置 `adminPerm: null`、`isWhiteList: false`，属于登录态可直达域；左侧菜单显隐（`staticHidden` / `meta.hidden` 与 `permission.js` 的 `res.path` / `hiddenPaths`）仅控制导航可见性，**不等同于**阻止已登录用户的 URL 直达。

## 域内核心枢纽与跨页流转图

```mermaid
flowchart LR
  ChamberActivity["活动列表 (/activitySet/ChamberActivity)"]
  activityAudit["发布审核 (/activitySet/activityAudit)"]
  ChamberActivityEdit["编辑活动 (/activitySet/ChamberActivityEdit)"]
  templateList["活动模板配置 (/activitySet/activitySettingTemplateList)"]
  templateEdit["编辑活动模板配置 (/activitySet/activitySettingTemplateEdit)"]
  ActivitySignList["参会者列表 (/activitySet/ActivitySignList)"]
  signUpSet["报名表单 (/activitySet/signUpSet)"]
  cardPrintConfig["胸卡打印配置 (/activitySet/cardPrintConfig)"]
  resource["资源列表 (/activitySet/resource)"]
  activityBanquet["资源分配 (/activitySet/activityBanquet)"]
  meetingSeat["会议排座 (/activitySet/meetingSeat)"]
  materialServe["现场码 (/activitySet/materialServe)"]
  materialReceive["现场码记录 (/activitySet/materialReceive)"]
  ActivityVote["活动表决 (/activitySet/ActivityVote)"]
  ActivityVoteEdit["发起表决任务 (/activitySet/ActivityVoteEdit)"]
  questionList["问卷/收集/投稿/上报列表 (/activitySet/questionList 等)"]
  answerList["答案列表 (/activitySet/answerList)"]
  dataStatistics["数据统计 (/activitySet/dataStatistics)"]
  resolveList["议事表决 (/activitySet/resolveList)"]
  voteMatters["表决事项 (/activitySet/voteMatters)"]
  resolveRes["表决统计 (/activitySet/resolveRes)"]
  voteList["投票评选 (/activitySet/voteList)"]
  voteQuestList["投票问题列表 (/activitySet/voteQuestList)"]
  knowledgeRaceList["知识竞赛 (/activitySet/knowledgeRaceList)"]
  knowledgeRaceRankList["竞赛排名 (/activitySet/knowledgeRaceRankList)"]
  dailyQuestion["每日答题 (/activitySet/dailyQuestion)"]
  questionAdd["编辑每日答题 (/activitySet/questionAdd)"]
  userRank["每日答题个人排名 (/activitySet/userRank)"]
  dailyHistory["个人历史得分 (/activitySet/dailyHistory)"]
  notice_msgSend["跨域：消息发送 (/notice/msgSend)"]
  notice_taskDetail["跨域：任务详情 (/notice/taskDetail)"]
  constant_export["跨域：导出任务 (/dashboard/exportTaskList)"]
  constant_signUpAudit["跨域：报名审核 (/dashboard/signUpAudit)"]
  finance_signUpPay["跨域：报名订单 (/finance/signUpPay)"]

  ChamberActivity -->|"id, page, type"| ChamberActivityEdit
  activityAudit -->|"id, isAuditStatus, auditId"| ChamberActivityEdit
  ChamberActivity --> templateList
  templateList -->|"id"| templateEdit
  ChamberActivity -->|"id"| ActivitySignList
  ActivitySignList -->|"id, title"| signUpSet
  ActivitySignList -->|"id"| cardPrintConfig
  ActivitySignList -->|"id"| constant_signUpAudit
  ActivitySignList -->|"msgType, id, registered"| notice_msgSend
  ActivitySignList --> constant_export
  ChamberActivity -->|"id, title"| resource
  resource -->|"resourceId, resourceName, unallocatedSeat"| activityBanquet
  activityBanquet -->|"msgType, id, resourceId"| notice_msgSend
  ChamberActivity -->|"id, title"| meetingSeat
  meetingSeat -->|"msgType, id, subjectId, subjectType, noticeScene"| notice_msgSend
  ChamberActivity -->|"id, title"| materialServe
  materialServe -->|"id, title, type"| materialReceive
  ChamberActivity -->|"orderType, subjectId, subjectName"| finance_signUpPay
  ChamberActivity -->|"id"| ActivityVote
  ActivityVote -->|"id"| ActivityVoteEdit
  ActivityVote -->|"id, source"| notice_taskDetail
  questionList -->|"动态 routeData"| answerList
  questionList -->|"id, formId"| dataStatistics
  answerList -->|"id, formId"| dataStatistics
  answerList --> constant_export
  resolveList -->|"id, matterName"| voteMatters
  voteMatters -->|"id, title, status, deployStatus"| resolveRes
  voteMatters -->|"msgType, sendState, voteGroupId"| notice_msgSend
  voteList -->|"id, questionName"| voteQuestList
  knowledgeRaceList -->|"id, title"| knowledgeRaceRankList
  knowledgeRaceRankList --> constant_export
  dailyQuestion -->|"id"| questionAdd
  dailyQuestion -->|"id"| userRank
  userRank -->|"id, userId"| dailyHistory
```

---

## 旅程一：活动全生命周期创建、模板复用、多板块编辑与发布审核

- **业务目标**：围绕活动主枢纽完成模板配置、分类与文档定义、多类别活动新建/编辑及分会发布审核闭环。
- **核心链路**：
  1. **模板与分类前置**：从 [activitySet__ChamberActivity](../../pages/docs/activitySet/activitySet__ChamberActivity.md)（`/activitySet/ChamberActivity`）经 `goActivitySettingTemplate` 进入 [activitySet__activitySettingTemplateList](../../pages/docs/activitySet/activitySet__activitySettingTemplateList.md)（旧路径 [activitySet__defaultSignForm](../../pages/docs/activitySet/activitySet__defaultSignForm.md) 会经 `route_redirect` 自动重定向至此），再经 `goEditSettings`（`query: id`）进入 [activitySet__activitySettingTemplateEdit](../../pages/docs/activitySet/activitySet__activitySettingTemplateEdit.md)，可进一步经 `goSetActivityIcon`（`query: id`）进入 [activitySet__activityTemplateIconList](../../pages/docs/activitySet/activitySet__activityTemplateIconList.md) 或经 `goLabel` 跨域跳转 [set__tagManagement](../../pages/docs/set/set__tagManagement.md)。另可从活动列表经 `goEdit` 进入 [activitySet__activityClassification](../../pages/docs/activitySet/activitySet__activityClassification.md) 维护分类，经 `goDocumentSet` / `goDocumentSetEdit`（`query: id`）进入 [activitySet__documentSet](../../pages/docs/activitySet/activitySet__documentSet.md) 与 [activitySet__documentSetEdit](../../pages/docs/activitySet/activitySet__documentSetEdit.md)。
  2. **多类别新建与 7 板块编辑**：从 [activitySet__ChamberActivity](../../pages/docs/activitySet/activitySet__ChamberActivity.md) 触发 `goCreateActivityPage`（动态路径 `this.pendingCreatePath`，`query: settingTemplateId`）进入六类活动包装页——[activitySet__activityEditLive](../../pages/docs/activitySet/activitySet__activityEditLive.md)、[activitySet__activityEditExamLevel](../../pages/docs/activitySet/activitySet__activityEditExamLevel.md)、[activitySet__activityEditDrawLots](../../pages/docs/activitySet/activitySet__activityEditDrawLots.md)、[activitySet__activityEditSports](../../pages/docs/activitySet/activitySet__activityEditSports.md)、[activitySet__activityEditChess](../../pages/docs/activitySet/activitySet__activityEditChess.md)、[activitySet__activityEditOffineTrain](../../pages/docs/activitySet/activitySet__activityEditOffineTrain.md)（均挂载 `comp__views__activity__activityList__chamberActivityEdit`），或经 `popupDialog_modify`（`query: id, page, type`）进入 [activitySet__ChamberActivityEdit](../../pages/docs/activitySet/activitySet__ChamberActivityEdit.md)。保存新建后自跳转 `requestAdd`（`query: id, type`）切编辑态，并可下钻 [activitySet__activityIconList](../../pages/docs/activitySet/activitySet__activityIconList.md)（`query: id`）、[activitySet__cardPrintConfig](../../pages/docs/activitySet/activitySet__cardPrintConfig.md)（`query: id`），或跨域跳转 [notice__msgSend](../../pages/docs/notice/notice__msgSend.md)（`query: msgType, id`）与 [cert__certList](../../pages/docs/cert/cert__certList.md)。
  3. **分会发布审核**：[activitySet__activityAudit](../../pages/docs/activitySet/activitySet__activityAudit.md)（`/activitySet/activityAudit`）点击行内 `detail`（`query: id, isAuditStatus, auditId`）跳转至 [activitySet__ChamberActivityEdit](../../pages/docs/activitySet/activitySet__ChamberActivityEdit.md) 只读审批，完成后 `returnBackToActivityAudit`（`go(-1)`）返回。
- **核心接口与共享组件**：
  - 接口：`GET /admin/activity/list`、`GET /admin/activitySettingTemplate/list`、`GET /admin/activitySettingTemplate/{*}`、`POST /admin/activitySettingTemplate/{*}/saveSettings`、`GET /admin/activity/{*}/detailV3`、`GET /admin/activity/agenda_list`、`GET /admin/activity/auditList`、`POST /admin/activity/audit`、`GET /admin/chamberConfig/formConfig`、`POST /admin/form/saveAnswers`。
  - 共享组件：`comp__components__activity__activityManage`、`comp__components__activity__activityBoard`、`comp__components__xhyDrawer__activityDrawer`、`comp__components__activity__activitySet__activityBasicInfo`、`comp__components__activity__activitySet__activityRegistrationTab`、`comp__components__xhyForm__xhyForm`、`comp__views__set__homeIcon__homeIcon`。
- **四层权限/守卫边界**：
  - 路由守卫仅校验登录态（`adminPerm: null`）；
  - 6 个分类编辑页同时被静态路由（`staticHidden: true`）和 `permission.js` `hiddenPaths` 隐藏于菜单，但不阻止已登录管理员 URL 直达；
  - 模板配置三页（`activitySettingTemplateList` / `activitySettingTemplateEdit` / `activityTemplateIconList`）在页面脚本 `created` 阶段校验总会视角（`!branchIdMixin`），分支机构账号会被提示并退回。

---

## 旅程二：参会报名、签到胸卡、排座/资源分配与活动现场运营闭环

- **业务目标**：覆盖活动上线后的参会者全量运营、签到打印、会议排座/宴会资源分配、现场码核销、大屏抽奖及会后总结复盘。
- **核心链路**：
  1. **参会者主工作台**：从 [activitySet__ChamberActivity](../../pages/docs/activitySet/activitySet__ChamberActivity.md) 经 `popupDialog_list`（`query: id`）进入 [activitySet__ActivitySignList](../../pages/docs/activitySet/activitySet__ActivitySignList.md)（`/activitySet/ActivitySignList`），串起以下分支：
     - 表单与胸卡：[activitySet__signUpSet](../../pages/docs/activitySet/activitySet__signUpSet.md)（`goSetSignUp`，`query: id, title`）、[activitySet__cardPrintConfig](../../pages/docs/activitySet/activitySet__cardPrintConfig.md)（`changeMoreOps`，`query: id`）；
     - 变更追踪与专家：[activitySet__signUpModifyLogList](../../pages/docs/activitySet/activitySet__signUpModifyLogList.md)（`query: suId`）、[activitySet__expertSubmit](../../pages/docs/activitySet/activitySet__expertSubmit.md)（`query: id`）；
     - 跨域审核/消息/导出：[constant__dashboard__signUpAudit](../../pages/docs/constant/constant__dashboard__signUpAudit.md)（`query: id`）、[notice__msgSend](../../pages/docs/notice/notice__msgSend.md)（`sendNote`/`batchSendNote`，`query: msgType, id, registered`）、[constant__dashboard__exportTaskList](../../pages/docs/constant/constant__dashboard__exportTaskList.md)（`exportCompanyStat`/`exportNotRegistered`/`handleExportCommand`）；
     - 辅助现场节点：[activitySet__scanCodeSignIn](../../pages/docs/activitySet/activitySet__scanCodeSignIn.md)（16 位入场码扫码枪核销）、[activitySet__activityGiven](../../pages/docs/activitySet/activitySet__activityGiven.md)（企业码/赠票，支持 `gotoActivityGiven` 携 `query: suId` 自跳转）、[activitySet__activitySignUpLog](../../pages/docs/activitySet/activitySet__activitySignUpLog.md)（意向报名日志）。
  2. **资源分配与会议排座**：从 [activitySet__ChamberActivity](../../pages/docs/activitySet/activitySet__ChamberActivity.md) 经 `popupDialog_banquet`（`query: id, title`）进入 [activitySet__resource](../../pages/docs/activitySet/activitySet__resource.md) -> `goAllocation`（`query: resourceId, resourceName, unallocatedSeat`）-> [activitySet__activityBanquet](../../pages/docs/activitySet/activitySet__activityBanquet.md) -> `preview`（`query: id, title, resourceId`）-> [activitySet__banquetPreview](../../pages/docs/activitySet/activitySet__banquetPreview.md)；或经 `goMeetingSeat`（`query: id, title`）进入 [activitySet__meetingSeat](../../pages/docs/activitySet/activitySet__meetingSeat.md)。排座/分配结果均可通过 `resourceSend` 跨域跳转 [notice__msgSend](../../pages/docs/notice/notice__msgSend.md) 发送通知。
  3. **现场码、大屏、赛事与复盘**：从活动列表还可分流至 [activitySet__materialServe](../../pages/docs/activitySet/activitySet__materialServe.md)（`query: id, title`）-> `goMatReceive`（`query: id, title, type`）-> [activitySet__materialReceive](../../pages/docs/activitySet/activitySet__materialReceive.md)；[activitySet__ChamberActivityLive](../../pages/docs/activitySet/activitySet__ChamberActivityLive.md)（`query: id`，经 `resolve` 打开 [constant__activity](../../pages/docs/constant/constant__activity.md) 大屏）；[activitySet__activitySportsResult](../../pages/docs/activitySet/activitySet__activitySportsResult.md) / [activitySet__activityMatchList](../../pages/docs/activitySet/activitySet__activityMatchList.md)（赛事成绩与对阵表）；[activitySet__shotServe](../../pages/docs/activitySet/activitySet__shotServe.md)（拍摄服务）；[activitySet__activityReport](../../pages/docs/activitySet/activitySet__activityReport.md)（`query: id`，活动报告打印后携 `page` 返回列表）；以及跨域至 [finance__signUpPay](../../pages/docs/finance/finance__signUpPay.md)、[finance__donateList](../../pages/docs/finance/finance__donateList.md)、[new__specRead](../../pages/docs/new/new__specRead.md)、[constant__dashboard__reply](../../pages/docs/constant/constant__dashboard__reply.md)。
- **核心接口与共享组件**：
  - 接口：`GET /admin/activity/{*}/detailV3`、`GET /admin/activity/getPrinterSetting`、`POST /admin/activity/savePrinterSetting`、`GET /admin/signUp/signInfo`、`POST /admin/activity_user/scanCode`、`GET /admin/banquet/resourceList`、`GET /admin/banquet/tableList`、`POST /admin/banquet/autoSeat`、`GET /admin/meetingSeat/layout`、`GET /admin/meetingSeat/seatList`、`GET /admin/signUp/materials`、`GET /admin/signUp/materialReceives`、`GET /admin/activity_user/report`。
  - 共享组件：`comp__components__xhySignUp__forSignUp`、`comp__components__xhyTable__xhyTable`、`comp__components__xhyForm__answerVis`、`comp__components__activity__activityLive`、`comp__components__activity__prizeSet`、`comp__components__activity__prizeResult`、`comp__components__mapDialog__mapSelect`。
- **四层权限/守卫边界**：
  - 运营子页多为 `staticHidden: true`，仅隐藏于左侧导航，已登录态可通过 URL 直达；
  - `ActivitySignList` 在 `stripBoardAttendeePresetFromRoute` 中调用 `replace(this.$route.path)` 清理看板预设参数；`signUpModifyLogList` 强校验 `query.suId`，缺失则报错回退。

---

## 旅程三：问卷调查 / 信息收集 / 作品投稿 / 数据上报通用采集与统计链路

- **业务目标**：基于统一的问卷/动态表单基础设施，支撑四类数据采集业务的配置发布、权限圈选、答卷/作品审核及多维聚合分析。
- **核心链路**：
  1. **四类统一入口**：[activitySet__questionList](../../pages/docs/activitySet/activitySet__questionList.md)（`/activitySet/questionList`，`type=1` 问卷）与 3 个复用 `comp__views__activity__question__questionList` 的包装页——[activitySet__collectInfoList](../../pages/docs/activitySet/activitySet__collectInfoList.md)（`type=4` 信息收集）、[activitySet__contributeList](../../pages/docs/activitySet/activitySet__contributeList.md)（`type=6` 作品投稿）、[activitySet__dataReport](../../pages/docs/activitySet/activitySet__dataReport.md)（`type=7` 数据上报）。
  2. **配置、题目与白名单**：由列表经 `add`/`update`（`query: type` 或 `id, type`）进入 [activitySet__questionDetail](../../pages/docs/activitySet/activitySet__questionDetail.md)（保存后 `replace('/redirect' + newPath)` 强制刷新），经 `detailList`（`query: id, questionName, formId, type, pageShowStyle`）进入 [activitySet__question](../../pages/docs/activitySet/activitySet__question.md) 设计动态表单；数据上报另可经 `clickSetUsers`（`query: id`）进入 [activitySet__setUsers](../../pages/docs/activitySet/activitySet__setUsers.md) 维护授权上报人；推广/派发可跨域跳转 [notice__msgSend](../../pages/docs/notice/notice__msgSend.md)（`query: msgType, id`）或 [notice__taskDetail](../../pages/docs/notice/notice__taskDetail.md)（`setItAsATask`，`query: linkId, linkType, title`）。
  3. **提交记录、多维统计与打印导出**：列表页经 `answerList`（动态 `routeData`）进入 [activitySet__answerList](../../pages/docs/activitySet/activitySet__answerList.md)（承接 `type=1/4/7`）或 [activitySet__worksList](../../pages/docs/activitySet/activitySet__worksList.md)（承接 `type=6` 作品评审）；亦可直接进入 [activitySet__answerPercent](../../pages/docs/activitySet/activitySet__answerPercent.md)（`getPercent`，`query: id, questionName`）或 [activitySet__dataStatistics](../../pages/docs/activitySet/activitySet__dataStatistics.md)（`goToStatistics`，`query: id, formId`）。在 `answerList` 中可继续下钻 [activitySet__dataStatistics](../../pages/docs/activitySet/activitySet__dataStatistics.md)（`query: id, formId`）、单份答卷打印预览 [activitySet__questReport](../../pages/docs/activitySet/activitySet__questReport.md)（`query: id, questionnaireId`），及与 `worksList` 一同通过导出动作跨域跳转 [constant__dashboard__exportTaskList](../../pages/docs/constant/constant__dashboard__exportTaskList.md)。
- **核心接口与共享组件**：
  - 接口：`GET /admin/questionnaire/questionnaireList`、`GET /admin/questionnaire/questionnaireDetail`、`POST /admin/questionnaire/addQuestionnaire`、`POST /admin/questionnaire/updateQuestionnaire`、`POST /admin/questionnaire/getUserListByQuestionnaireId`、`GET /admin/form/answerStat`、`GET /admin/form/formStatList`、`POST /admin/form/getFormStat`、`GET /admin/worksCommission/list`、`POST /admin/worksCommission/audit`、`GET /admin/questionnaire/questionnaireUserList`。
  - 共享组件：`comp__views__activity__question__questionList`、`comp__components__xhyForm__xhyForm`、`comp__components__xhyForm__answerVis`、`comp__components__xhyForm__xhyAnswer`、`comp__components__recordPrintf__recordPrintf`、`comp__components__util__searchUser`、`comp__components__135Editor`。
- **四层权限/守卫边界**：
  - 4 个列表入口 `staticHidden: false`（受 `res.path` 控制菜单），子页均 `staticHidden: true`，仅隐藏导航不阻断登录态直达；
  - **参数守卫陷阱**：[activitySet__dataStatistics](../../pages/docs/activitySet/activitySet__dataStatistics.md) 在 `created` 中强依赖 `query.formId`，缺失时会警告并跳转未带域前缀的 `/questionList`（`toPageId: null`）。

---

## 旅程四：议事表决、活动表决任务、投票评选与差额选举闭环

- **业务目标**：覆盖协会会议议事表决、活动现场绑定表决、多题投票评选及差额选举全流程。
- **核心链路**：
  1. **议事表决链**：[activitySet__resolveList](../../pages/docs/activitySet/activitySet__resolveList.md)（管理表决分组，搭配 [activitySet__resolveGroupEdit](../../pages/docs/activitySet/activitySet__resolveGroupEdit.md) 配置分组与追踪任务执行）经 `goToVoteMatters`（`query: id, matterName`）进入 [activitySet__voteMatters](../../pages/docs/activitySet/activitySet__voteMatters.md)；新建/编辑表决事项会经 `add`/`update`（`query: msgType, sendState, voteGroupId[, id]`）跨域跳转 [notice__msgSend](../../pages/docs/notice/notice__msgSend.md)；统计与明细分别进入 [activitySet__resolveRes](../../pages/docs/activitySet/activitySet__resolveRes.md)（`query: id, title, status, deployStatus`，支持人工调票、监票手写签名与结果提交，并可继续下钻答卷）与 [activitySet__resolveResList](../../pages/docs/activitySet/activitySet__resolveResList.md)（`query: id, title, status`，导出跳 [constant__dashboard__exportTaskList](../../pages/docs/constant/constant__dashboard__exportTaskList.md)）。
  2. **活动关联表决链**：从 [activitySet__ChamberActivity](../../pages/docs/activitySet/activitySet__ChamberActivity.md) 经 `goActivityVote`（`query: id`）进入 [activitySet__ActivityVote](../../pages/docs/activitySet/activitySet__ActivityVote.md)，经 `goLaunch`（`query: id`）进入 [activitySet__ActivityVoteEdit](../../pages/docs/activitySet/activitySet__ActivityVoteEdit.md) 发起任务，或经 `goDetail`（`query: id, source`）跨域查看 [notice__taskDetail](../../pages/docs/notice/notice__taskDetail.md)。
  3. **投票评选 4 级链**：[activitySet__voteList](../../pages/docs/activitySet/activitySet__voteList.md) -> [activitySet__voteDetail](../../pages/docs/activitySet/activitySet__voteDetail.md)（新建/编辑）、[activitySet__voteQuestList](../../pages/docs/activitySet/activitySet__voteQuestList.md)（`query: id, questionName`）-> [activitySet__voteOptionList](../../pages/docs/activitySet/activitySet__voteOptionList.md)（`query: id`）-> [activitySet__optionUpdata](../../pages/docs/activitySet/activitySet__optionUpdata.md)（`query: questionId[, id]`），以及 [activitySet__voteResult](../../pages/docs/activitySet/activitySet__voteResult.md)（`query: id, questionName`）与跨域通知 [notice__msgSend](../../pages/docs/notice/notice__msgSend.md)（`query: msgType, id`）。
  4. **差额选举链**：[activitySet__electionList](../../pages/docs/activitySet/activitySet__electionList.md) 分别流向 [activitySet__electionEdit](../../pages/docs/activitySet/activitySet__electionEdit.md)（`query: id`）与 [activitySet__electionRes](../../pages/docs/activitySet/activitySet__electionRes.md)（`query: id, title`，导出采用 `window.open(res.data)`）。
- **核心接口与共享组件**：
  - 接口：`GET /admin/vote/list`、`GET /admin/vote/statVote`、`POST /admin/vote/incrTicket`、`POST /admin/vote/{*}/supervisorSign`、`POST /admin/vote/{*}/submitResult`、`GET /admin/vote/voteUserList`、`GET /admin/activityVote/list`、`POST /admin/activityVote/launch`、`GET /admin/questionnaire/questionsList`、`GET /admin/questionnaire/questionDetail`、`POST /admin/questionnaire/saveOptionSingle`、`GET /admin/election/list`、`GET /admin/election/detail`、`GET /admin/election/result`。
  - 共享组件：`comp__components__tagComponents__Tag`、`comp__components__xhyForm__handSign`、`comp__components__util__fixedBottomBtn`、`comp__components__questionPreview__index`、`comp__components__wEditor__wEditor`、`comp__components__msgUserList__msgUserList`。
- **四层权限/守卫边界**：
  - 路由守卫均无 `adminPerm` 限制；
  - 页面级细粒度控制：`resolveRes` 依据 `resolveRes.addVote` 权限点控制加票操作；`voteMatters` 依据 `GET /admin/chamberConfig/globalConfig` 控制「答卷」按钮显隐。

---

## 旅程五：知识竞赛与每日答题学习排行闭环

- **业务目标**：支撑竞赛活动配置、复用考试模块的竞赛轮次编排、每日答题题库/证书配置及个人/地区/题目多维榜单分析。
- **核心链路**：
  1. **知识竞赛链**：[activitySet__knowledgeRaceList](../../pages/docs/activitySet/activitySet__knowledgeRaceList.md) 经 `add`/`update`（`query: id`）进入 [activitySet__knowledgeRaceEdit](../../pages/docs/activitySet/activitySet__knowledgeRaceEdit.md)，经 `examList`（`query: id`）进入 [activitySet__raceExamList](../../pages/docs/activitySet/activitySet__raceExamList.md)（搭配 [activitySet__raceExamEdit](../../pages/docs/activitySet/activitySet__raceExamEdit.md) 传入 `:exam-type="2"` 复用在线培训考试能力），经 `ranking`（`query: id, title`）进入 [activitySet__knowledgeRaceRankList](../../pages/docs/activitySet/activitySet__knowledgeRaceRankList.md) 并可导出跳转 [constant__dashboard__exportTaskList](../../pages/docs/constant/constant__dashboard__exportTaskList.md)。
  2. **每日答题链**：[activitySet__dailyQuestion](../../pages/docs/activitySet/activitySet__dailyQuestion.md) 经 `add`/`update`（`query: id`）进入 [activitySet__questionAdd](../../pages/docs/activitySet/activitySet__questionAdd.md)（`goCert` 可跨域跳 [cert__certList](../../pages/docs/cert/cert__certList.md)），并分流至 [activitySet__userRank](../../pages/docs/activitySet/activitySet__userRank.md)（`query: id`）-> `goHistoryScore`（`query: id, userId`）-> [activitySet__dailyHistory](../../pages/docs/activitySet/activitySet__dailyHistory.md)、[activitySet__regionRank](../../pages/docs/activitySet/activitySet__regionRank.md)（`query: id`）与 [activitySet__questionStat](../../pages/docs/activitySet/activitySet__questionStat.md)（`query: id`）。
- **核心接口与共享组件**：
  - 接口：`GET /admin/knowledgeRace/getKnowledgeRaceList`、`GET /admin/knowledgeRace/getKnowledgeRaceDetail`、`GET /admin/knowledgeRace/getKnowledgeRaceRankList`、`GET /admin/knowledgeRace/exportRankList`、`GET /admin/dailyAnswer/list`、`GET /admin/dailyAnswer/detail`、`POST /admin/dailyAnswer/createExamination`、`GET /admin/dailyAnswer/userRank`、`GET /admin/dailyAnswer/userAnswerRecord`、`GET /admin/dailyAnswer/regionRank`、`GET /admin/dailyAnswer/questionStat`。
  - 共享组件：`comp__components__135Editor`、`comp__views__onlineTraining__exam__exam`、`comp__views__onlineTraining__exam__examUpdate`、`comp__views__onlineTraining__exam__examScoreSetting`。
- **四层权限/守卫边界**：
  - 本旅程 11 个页面均为 `staticHidden: false`、`adminPerm: null`、`isWhiteList: false`，左侧菜单受 `res.path` 控制，登录态可直接 URL 访问。

---

## 跨域跳转与权限/守卫要点

| 类别 | 来源页面 / 场景 | 目标页面 / 行为 | 透传 Query / 关键说明 |
| :--- | :--- | :--- | :--- |
| 跨域消息通知 | [activitySet__ChamberActivity](../../pages/docs/activitySet/activitySet__ChamberActivity.md) / [activitySet__ActivitySignList](../../pages/docs/activitySet/activitySet__ActivitySignList.md) / [activitySet__ChamberActivityEdit](../../pages/docs/activitySet/activitySet__ChamberActivityEdit.md) / [activitySet__activityBanquet](../../pages/docs/activitySet/activitySet__activityBanquet.md) / [activitySet__meetingSeat](../../pages/docs/activitySet/activitySet__meetingSeat.md) / [activitySet__questionList](../../pages/docs/activitySet/activitySet__questionList.md) / [activitySet__voteList](../../pages/docs/activitySet/activitySet__voteList.md) / [activitySet__voteMatters](../../pages/docs/activitySet/activitySet__voteMatters.md) | [notice__msgSend](../../pages/docs/notice/notice__msgSend.md)（`/notice/msgSend`） | `msgType`、`id`，按场景附加 `registered` / `resourceId` / `subjectId` / `subjectType` / `noticeScene` / `voteGroupId` / `sendState` |
| 跨域任务联动 | [activitySet__ActivityVote](../../pages/docs/activitySet/activitySet__ActivityVote.md) / [activitySet__questionList](../../pages/docs/activitySet/activitySet__questionList.md) | [notice__taskDetail](../../pages/docs/notice/notice__taskDetail.md)（`/notice/taskDetail`） | 活动表决传 `id, source`；问卷/上报转任务传 `linkId, linkType, title` |
| 跨域异步导出 | [activitySet__ActivitySignList](../../pages/docs/activitySet/activitySet__ActivitySignList.md) / [activitySet__answerList](../../pages/docs/activitySet/activitySet__answerList.md) / [activitySet__worksList](../../pages/docs/activitySet/activitySet__worksList.md) / [activitySet__resolveResList](../../pages/docs/activitySet/activitySet__resolveResList.md) / [activitySet__knowledgeRaceRankList](../../pages/docs/activitySet/activitySet__knowledgeRaceRankList.md) | [constant__dashboard__exportTaskList](../../pages/docs/constant/constant__dashboard__exportTaskList.md)（`/dashboard/exportTaskList`） | 无 query，触发后台异步导出后统一引导至导出任务中心下载 |
| 跨域审核与互动 | [activitySet__ChamberActivity](../../pages/docs/activitySet/activitySet__ChamberActivity.md) / [activitySet__ActivitySignList](../../pages/docs/activitySet/activitySet__ActivitySignList.md) / [activitySet__ChamberActivityLive](../../pages/docs/activitySet/activitySet__ChamberActivityLive.md) | [constant__dashboard__signUpAudit](../../pages/docs/constant/constant__dashboard__signUpAudit.md)、[constant__dashboard__reply](../../pages/docs/constant/constant__dashboard__reply.md)、[constant__activity](../../pages/docs/constant/constant__activity.md)、[new__specRead](../../pages/docs/new/new__specRead.md) | 报名审核传 `id`；评论/阅读传 `id, title, type`；LIVE 大屏经 `router.resolve('/activity')` 新开窗口 |
| 跨域财务与证书/标签 | [activitySet__ChamberActivity](../../pages/docs/activitySet/activitySet__ChamberActivity.md) / [activitySet__ChamberActivityEdit](../../pages/docs/activitySet/activitySet__ChamberActivityEdit.md) / [activitySet__questionAdd](../../pages/docs/activitySet/activitySet__questionAdd.md) / [activitySet__activitySettingTemplateEdit](../../pages/docs/activitySet/activitySet__activitySettingTemplateEdit.md) | [finance__signUpPay](../../pages/docs/finance/finance__signUpPay.md)、[finance__donateList](../../pages/docs/finance/finance__donateList.md)、[cert__certList](../../pages/docs/cert/cert__certList.md)、[set__tagManagement](../../pages/docs/set/set__tagManagement.md) | 报名订单传 `orderType, subjectId, subjectName`；捐款传 `id, title`；证书/标签无 query |
| `adminPerm` & `staticHidden` 边界 | 全域 76 条路由 | `adminPerm: null`、`isWhiteList: false` | 路由守卫仅校验登录态；`staticHidden: true` 及 `permission.js` `hiddenPaths`（如 6 个分类编辑页）仅隐藏左侧菜单，**不阻断** URL 直达 |
| 脚本守卫与 `redirect` 陷阱 | [activitySet__defaultSignForm](../../pages/docs/activitySet/activitySet__defaultSignForm.md)、模板 3 页、[activitySet__dataStatistics](../../pages/docs/activitySet/activitySet__dataStatistics.md)、[activitySet__questionDetail](../../pages/docs/activitySet/activitySet__questionDetail.md) | 路由重定向 / 组件级拦截 / 异常回退 | `defaultSignForm` 为 `route_redirect` -> `/activitySet/activitySettingTemplateList`；模板 3 页 `created` 校验 `!branchIdMixin` 拦分支机构；`dataStatistics` 缺 `formId` 跳未加域前缀 `/questionList`；`questionDetail` 保存走 `replace('/redirect' + newPath)` |
