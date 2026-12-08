# 跨页核心业务旅程：项目申报（`project`）

> 所属布局路由：[project](../../pages/docs/project/project.md)（`/project`，菜单分组「项目评审」，挂载 `comp__views__Home`）。本域共 20 条路由、57 条跨页/外链边，是全站流程最深的多阶段评审域，核心以「项目申报」「项目申报记录」「专家评审管理」「综评管理」四级工作台贯通申报配置、材料审核、专家打分与会审/终评表决。

## 全域跨页导航总览

```mermaid
flowchart LR
  declList["项目申报 (/project/declarationList)"]
  declDetail["编辑项目申报 (/project/declarationDetail)"]
  declType["申报类型 (/project/declarationType)"]
  numRule["申报编号规则 (/project/declarationNumberingRules)"]
  scoreCat["评分模块设置 (/project/expertScoreCategory)"]
  certList["证书列表 (/cert/certList)"]
  declRec["项目申报记录 (/project/declarationRecord)"]
  recAudit["申报审核 (/project/recordAudit)"]
  recDetail["申报详情 (/project/recordDetail)"]
  recAuditLog["项目申报审核记录 (/project/declarationRecordAudit)"]
  compSum["单位审核汇总表 (/project/companyAuditSummary)"]
  expRev["专家评审管理 (/project/expertReviewPage)"]
  expWork["专家评审工作 (/project/expertReviewWorkDetail)"]
  expVote["会审投票评选 (/project/expertSignVote)"]
  finalMgmt["综评管理 (/project/finalCommentManagement)"]
  cmtHist["评审历史 (/project/commentHistory)"]
  voteHist["表决历史 (/project/finalCommentVote)"]
  voteRes["表决结果 (/project/finalCommentVoteResult)"]
  exportTask["导出任务 (/dashboard/exportTaskList)"]
  actRes["决议详情/列表 (/activitySet/resolveRes*)"]

  declList -->|"add / goDetail (id)"| declDetail
  declList -->|"goRecordList (id)"| declRec
  declDetail -->|"goDeclarTypeSet"| declType
  declDetail -->|"goDeclarationNumberingRules (id)"| numRule
  declDetail -->|"goToScoreCategorySetting (declarationId)"| scoreCat
  declDetail -->|"goCert"| certList
  declRec -->|"recordAudit (id, hasVerify)"| recAudit
  declRec -->|"recordDetail (id)"| recDetail
  declRec -->|"goDeclarationRecordAudit (id)"| recAuditLog
  declRec -->|"goToCompanyAuditSummary (declarationId, nodeId)"| compSum
  declRec -->|"goToExpertReviewPage (id, nodeId)"| expRev
  declRec -->|"goToFinalCommentPage (id, nodeId)"| finalMgmt
  declRec -->|"批量导出"| exportTask
  compSum -->|"batchDownload"| exportTask
  expRev -->|"detail (id, reviewed, canEditor, nodeType)"| recDetail
  expRev -->|"viewDetail (declarationId, expertUserId)"| expWork
  expRev -->|"goExSignVoteSelection (id, nodeId)"| expVote
  expRev -->|"导出"| exportTask
  expVote -->|"goVoteHistory (id, nodeId, scene, expertGroupId)"| voteHist
  expVote -->|"goResolveRes / goResolveResList"| actRes
  finalMgmt -->|"goToCommentHistory (id, nodeId)"| cmtHist
  finalMgmt -->|"goVoteSelection (id, nodeId)"| voteHist
  cmtHist -->|"goToHistoryDetail (id, nodeId, historyId, eventName)"| finalMgmt
  cmtHist -->|"goVoteResult (id, nodeId, historyId)"| voteHist
  voteHist -->|"viewResult (id, nodeId, voteType, ...)"| voteRes
  voteRes -->|"goResolveRes / goResolveResList"| actRes
```

## 旅程一：项目申报主题立项与多维规则配置

- **主链路**：[project__declarationList](../../pages/docs/project/project__declarationList.md)（`/project/declarationList`）→ [project__declarationDetail](../../pages/docs/project/project__declarationDetail.md)（`/project/declarationDetail`）→ [project__declarationType](../../pages/docs/project/project__declarationType.md) / [project__declarationNumberingRules](../../pages/docs/project/project__declarationNumberingRules.md) / [project__expertScoreCategory](../../pages/docs/project/project__expertScoreCategory.md) / [cert__certList](../../pages/docs/cert/cert__certList.md)
- **入口与参数传递**：
  - 在 [project__declarationList](../../pages/docs/project/project__declarationList.md) 中，`add`（无 query）或 `goDetail`（`query: { id }`）进入 8 Tab 配置页 [project__declarationDetail](../../pages/docs/project/project__declarationDetail.md)；`goApply` 通过 `window_open(url)` 打开内部测试申报页。
  - [project__declarationDetail](../../pages/docs/project/project__declarationDetail.md) 按配置项分流跳转：`goDeclarTypeSet` → [project__declarationType](../../pages/docs/project/project__declarationType.md)（无 query）、`goDeclarationNumberingRules`（`query: { id }`）→ [project__declarationNumberingRules](../../pages/docs/project/project__declarationNumberingRules.md)、`goToScoreCategorySetting`（`query: { declarationId }`）→ [project__expertScoreCategory](../../pages/docs/project/project__expertScoreCategory.md)、`goCert` → 跨域 [cert__certList](../../pages/docs/cert/cert__certList.md)；`created` 缺少必要上下文时自动 `push('/project/declarationList')`。
- **核心共享组件与接口**：
  - **主题列表与编辑**：[project__declarationList](../../pages/docs/project/project__declarationList.md) 调用 `GET /admin/declaration/list`、`POST /admin/declaration/copy`、`POST /admin/declaration/update`；[project__declarationDetail](../../pages/docs/project/project__declarationDetail.md) 聚合 `comp__components__xhyForm__xhyForm`、`comp__components__process__processDetailList`、`comp__components__declaration__projectTypeDialog`、`comp__components__declaration__expertReviewTemplateDialog`、`comp__components__util__setPointRule`、`comp__components__135Editor`，直连 `GET /admin/declaration/detail`、`GET /admin/cert/certList`、`GET /admin/declaration/auditRole/list`、`GET /admin/declaration/process/getNodesByTemplateId`、`GET /admin/declaration/projectType/getFormId`、`GET /admin/declaration/expert/expertGroups`、`GET /admin/declaration/expert/existExpertTeams`、`GET /admin/declaration/expert/markLeader`。
  - **子配置页**：[project__declarationType](../../pages/docs/project/project__declarationType.md)（`GET /admin/classification/getList`、`POST /admin/classification/addOne`、`POST /admin/classification/updateOne`、`POST /admin/classification/deleteOne`、`POST /admin/process/formList`）、[project__declarationNumberingRules](../../pages/docs/project/project__declarationNumberingRules.md)（薄壳透传 `id` 给 `comp__components__noRule__noRule`）、[project__expertScoreCategory](../../pages/docs/project/project__expertScoreCategory.md)（`comp__components__column__DraggedSvg`，调用 `/admin/declaration/expert/score/category/*`）。

## 旅程二：申报记录工作台、材料审核与单位审核汇总

- **主链路**：[project__declarationList](../../pages/docs/project/project__declarationList.md) → [project__declarationRecord](../../pages/docs/project/project__declarationRecord.md)（`/project/declarationRecord`）→ [project__recordAudit](../../pages/docs/project/project__recordAudit.md) / [project__recordDetail](../../pages/docs/project/project__recordDetail.md) / [project__declarationRecordAudit](../../pages/docs/project/project__declarationRecordAudit.md) / [project__companyAuditSummary](../../pages/docs/project/project__companyAuditSummary.md) → [constant__dashboard__exportTaskList](../../pages/docs/constant/constant__dashboard__exportTaskList.md)
- **入口与参数传递**：
  - [project__declarationList](../../pages/docs/project/project__declarationList.md) 经 `goRecordList(id)` 进入 [project__declarationRecord](../../pages/docs/project/project__declarationRecord.md)（28 条接口，顶部内嵌 `NodeStatusTrack` 流程节点状态条）。
  - 单条记录分流：`recordAudit` 携 `query: { id, hasVerify }` 进入 [project__recordAudit](../../pages/docs/project/project__recordAudit.md)；`recordDetail` 携 `query: { id }` 进入 [project__recordDetail](../../pages/docs/project/project__recordDetail.md)（其内点击合并申报子记录经 `goToSubRecordDetail` 执行 `replace('/redirect/project/recordDetail', { id })` 强制刷新同路由）；`goDeclarationRecordAudit` 携 `query: { id }` 进入只读流转页 [project__declarationRecordAudit](../../pages/docs/project/project__declarationRecordAudit.md)。
  - 单位审核节点入口：`NodeStatusTrack.goToCompanyAuditSummary` 携 `query: { declarationId, nodeId }` 进入 [project__companyAuditSummary](../../pages/docs/project/project__companyAuditSummary.md)（预览文件走 `window_open(row.fileUrl)`，批量打包下载 `batchDownload` 跳转 [constant__dashboard__exportTaskList](../../pages/docs/constant/constant__dashboard__exportTaskList.md)）。[project__declarationRecord](../../pages/docs/project/project__declarationRecord.md) 的四类导出（`confirmExportAttachment`、`exportExpertRecords`、`exportSelectedRecords`、`exportApprovalRecords`）同样汇聚至 [constant__dashboard__exportTaskList](../../pages/docs/constant/constant__dashboard__exportTaskList.md)。
  - 独立动态页：[project__activityLog](../../pages/docs/project/project__activityLog.md) 按 `query.declarationId` 调用 `GET /admin/declaration/processLogs`（复用 `comp__components__xhyTable__xhyTable`、`comp__components__xhyDrawer__userDrawer`）。
- **核心共享组件与接口**：
  - [project__declarationRecord](../../pages/docs/project/project__declarationRecord.md) 复用 `comp__components__xhyTable__xhyTable`、`comp__components__xhyTable__fieldTableColumn`、`comp__components__declaration__DeclarationOverview`、`comp__components__declaration__DataAnalysisChart`、`comp__components__util__moreSearch`；接口 `GET /admin/declaration/data`、`GET /admin/declaration/detail`、`GET /admin/declaration/recordDetail`、`GET /admin/declaration/projectType/projectTypes`、`GET /admin/declaration/resultType/list`、`GET /admin/declaration/attachmentFields`、`GET /admin/declaration/getApplyDocByDeclarationRecordId`。
  - [project__recordAudit](../../pages/docs/project/project__recordAudit.md) 与 [project__recordDetail](../../pages/docs/project/project__recordDetail.md) 共同复用 `comp__components__declaration__declarationFormTabsContainer`、`comp__views__project__declaration__expertView`（内嵌专家评审轮次视图）、`comp__components__declaration__processLogVis`、`comp__components__util__fixedBottomBtn`，关键写接口含 `POST /admin/declaration/materialVerify`、`POST /admin/declaration/projectType/changeType`、`POST /admin/declaration/genRecordNo`、`POST /admin/declaration/simpleRecordList`；[project__declarationRecordAudit](../../pages/docs/project/project__declarationRecordAudit.md) 串行调用 `GET /admin/declaration/recordDetail` 与 `GET /admin/declaration/reviewRecord`；[project__companyAuditSummary](../../pages/docs/project/project__companyAuditSummary.md) 复用 `comp__components__declaration__companySummaryTemplateDialog`，调用 `GET /admin/declaration/companySummary/page`、`GET /admin/user/manage/getCompanyList`、`POST /admin/declaration/companySummary/batchDownload`。

## 旅程三：专家评审分配、评分统计与会审投票评选

- **主链路**：[project__declarationRecord](../../pages/docs/project/project__declarationRecord.md) → [project__expertReviewPage](../../pages/docs/project/project__expertReviewPage.md)（`/project/expertReviewPage`）→ [project__expertReviewWorkDetail](../../pages/docs/project/project__expertReviewWorkDetail.md) / [project__recordDetail](../../pages/docs/project/project__recordDetail.md) / [project__expertSignVote](../../pages/docs/project/project__expertSignVote.md) → [project__finalCommentVote](../../pages/docs/project/project__finalCommentVote.md) / [activitySet__resolveRes](../../pages/docs/activitySet/activitySet__resolveRes.md)
- **入口与参数传递**：
  - `NodeStatusTrack.goToExpertReviewPage` 携 `query: { id, nodeId }` 进入 4 页签（分配专家 / 专家评分 / 专家工作汇总 / 专家承诺书）工作台 [project__expertReviewPage](../../pages/docs/project/project__expertReviewPage.md)。
  - 页签内跳转：分配专家与专家评分页签经 `detail` 携 `query: { id, reviewed, canEditor, nodeType }` 查看 [project__recordDetail](../../pages/docs/project/project__recordDetail.md)；工作汇总页签经 `viewDetail` 携 `query: { declarationId, expertUserId }` 下钻 [project__expertReviewWorkDetail](../../pages/docs/project/project__expertReviewWorkDetail.md)；评分页签经 `goExSignVoteSelection` 携 `query: { id, nodeId }` 进入 [project__expertSignVote](../../pages/docs/project/project__expertSignVote.md)；三处导出（`confirmExpertReviewExport`、`handleExport`）均跳转 [constant__dashboard__exportTaskList](../../pages/docs/constant/constant__dashboard__exportTaskList.md)。
  - [project__expertSignVote](../../pages/docs/project/project__expertSignVote.md) 统一承载等额表决（EQUAL）与差额选举（DIFFERENCE），可经 `goVoteHistory` 携 `query: { id, nodeId, scene, expertGroupId }` 进入 [project__finalCommentVote](../../pages/docs/project/project__finalCommentVote.md)，或经 `goResolveRes`（`query: { id, title, status, deployStatus, fromFinalCommentVote }`）与 `goResolveResList`（`query: { id, title, status }`）跨域跳转 `activitySet` 域的 [activitySet__resolveRes](../../pages/docs/activitySet/activitySet__resolveRes.md) / [activitySet__resolveResList](../../pages/docs/activitySet/activitySet__resolveResList.md)。
- **核心共享组件与接口**：
  - [project__expertReviewPage](../../pages/docs/project/project__expertReviewPage.md)（30 APIs）：`comp__components__expert__expertUserTable`、`comp__components__declaration__commentResultDialog`、`comp__components__declaration__setResultDialog`；核心接口 `GET /admin/declaration/expert/getDeclareRecords`、`GET /admin/declaration/expert/expertStat`、`GET /admin/declaration/expert/expertGroups`、`GET /admin/declaration/expert/existExpertTeams`、`GET /admin/declaration/expert/expertScoreExport`、`GET /admin/declaration/expert/expertStatExport`、`GET /admin/declaration/docTemplate/list`。
  - [project__expertReviewWorkDetail](../../pages/docs/project/project__expertReviewWorkDetail.md)：`comp__components__xhyForm__editFormAnswer__editFormAnswer`，单接口 `GET /admin/declaration/expert/expertStatDetail`。
  - [project__expertSignVote](../../pages/docs/project/project__expertSignVote.md)：`comp__components__vote__VoteLaunchDialog`、`comp__components__declaration__setResultDialog`、`comp__components__declaration__VoteRosterDialog`；接口 `GET /admin/declaration/expert/expertSignVote/page`、`GET /admin/declaration/expert/expertSignVote/export`、`GET /admin/declaration/projectElection/historyList`、`GET /admin/declaration/projectElection/resultPage`。

## 旅程四：综评管理、评审历史与表决结果核定

- **主链路**：[project__declarationRecord](../../pages/docs/project/project__declarationRecord.md) → [project__finalCommentManagement](../../pages/docs/project/project__finalCommentManagement.md)（`/project/finalCommentManagement`）↔ [project__commentHistory](../../pages/docs/project/project__commentHistory.md)（`/project/commentHistory`）→ [project__finalCommentVote](../../pages/docs/project/project__finalCommentVote.md)（`/project/finalCommentVote`）→ [project__finalCommentVoteResult](../../pages/docs/project/project__finalCommentVoteResult.md)（`/project/finalCommentVoteResult`）
- **入口与参数传递**：
  - `NodeStatusTrack.goToFinalCommentPage`（节点 `type === 'finalComment'`）携 `query: { id, nodeId }` 进入 [project__finalCommentManagement](../../pages/docs/project/project__finalCommentManagement.md)。
  - 综评管理页可携 `id, nodeId` 跳转 [project__commentHistory](../../pages/docs/project/project__commentHistory.md)（`goToCommentHistory`）与 [project__finalCommentVote](../../pages/docs/project/project__finalCommentVote.md)（`goVoteSelection`），亦可携 `id, hasVerify` 查看 [project__recordDetail](../../pages/docs/project/project__recordDetail.md) 或携 `id` 查看 [project__declarationRecordAudit](../../pages/docs/project/project__declarationRecordAudit.md)。
  - [project__commentHistory](../../pages/docs/project/project__commentHistory.md) 形成双向回环：点击「评审结果」经 `goToHistoryDetail` 追加 `historyId, eventName`（携 `id, nodeId, historyId, eventName`）回到 [project__finalCommentManagement](../../pages/docs/project/project__finalCommentManagement.md) 只读历史模式；点击 `goVoteResult` 携 `id, nodeId, historyId` 进入 [project__finalCommentVote](../../pages/docs/project/project__finalCommentVote.md)。
  - [project__finalCommentVote](../../pages/docs/project/project__finalCommentVote.md) 经 `viewResult` 携完整 9 键 query（`id, nodeId, voteType, voteGroupId, nodeVoteId, electionId, groupName, scene, expertGroupId`）进入 [project__finalCommentVoteResult](../../pages/docs/project/project__finalCommentVoteResult.md)，后者按 `voteType` 分流展示等额表决或差额选举结果，并可同样跨域跳转 [activitySet__resolveRes](../../pages/docs/activitySet/activitySet__resolveRes.md) / [activitySet__resolveResList](../../pages/docs/activitySet/activitySet__resolveResList.md) 或 `window_open(url)` 导出。
- **核心共享组件与接口**：
  - [project__finalCommentManagement](../../pages/docs/project/project__finalCommentManagement.md)：`comp__components__declaration__processLogVis`、`comp__components__declaration__setResultDialog`；接口 `GET /admin/declaration/finalVote/finishFinalComment`、`GET /admin/process/userGroupList`、`POST /admin/declaration/finalComment/batchProcess`、`POST /admin/declaration/finalVote/launch`。
  - [project__commentHistory](../../pages/docs/project/project__commentHistory.md)：`GET /admin/declaration/getCommentHistoryList`、`POST /admin/declaration/updateCommentHistory`。
  - [project__finalCommentVote](../../pages/docs/project/project__finalCommentVote.md) 与 [project__finalCommentVoteResult](../../pages/docs/project/project__finalCommentVoteResult.md)：`comp__components__declaration__setResultDialog`、`comp__components__declaration__VoteRosterDialog`；接口 `GET /admin/declaration/finalVote/historyList`、`GET /admin/declaration/projectElection/historyList`、`POST /admin/declaration/finalVote/deleteHistory`、`POST /admin/declaration/finalVote/page`、`GET /admin/declaration/projectElection/resultPage`、`GET /admin/declaration/voteRoster/info`、`POST /admin/declaration/expert/expertReview/updateRoundResult`、`POST /admin/declaration/finalVote/export`。

## 跨域跳转与权限/守卫要点

| 类别 | 源页面 / 路由 | 目标 / 规则 | 参数与触发方法 | 权限/守卫与陷阱说明 |
| :--- | :--- | :--- | :--- | :--- |
| 跨域跳转 | [project__declarationDetail](../../pages/docs/project/project__declarationDetail.md) | [cert__certList](../../pages/docs/cert/cert__certList.md)（`cert` 域） | `goCert`，无 query | 申报配置关联证书模板维护 |
| 跨域跳转 | [project__declarationRecord](../../pages/docs/project/project__declarationRecord.md) / [project__companyAuditSummary](../../pages/docs/project/project__companyAuditSummary.md) / [project__expertReviewPage](../../pages/docs/project/project__expertReviewPage.md) / [project__expertView](../../pages/docs/project/project__expertView.md) | [constant__dashboard__exportTaskList](../../pages/docs/constant/constant__dashboard__exportTaskList.md)（`constant` 域） | 异步导出/打包下载提交后 `push`，无 query | 多达 9 处批量导出边汇聚于全局异步导出任务中心 |
| 跨域跳转 | [project__expertSignVote](../../pages/docs/project/project__expertSignVote.md) / [project__finalCommentVoteResult](../../pages/docs/project/project__finalCommentVoteResult.md) | [activitySet__resolveRes](../../pages/docs/activitySet/activitySet__resolveRes.md) / [activitySet__resolveResList](../../pages/docs/activitySet/activitySet__resolveResList.md)（`activitySet` 域） | `goResolveRes`（`id, title, status, deployStatus, fromFinalCommentVote`）、`goResolveResList`（`id, title, status`） | 投票表决联动活动决议展示与决议明细列表 |
| 死代码 / 特殊刷新陷阱 | [project__declarationRecord](../../pages/docs/project/project__declarationRecord.md) → [project__expertView](../../pages/docs/project/project__expertView.md) / [project__recordDetail](../../pages/docs/project/project__recordDetail.md) | 注释死入口 & `/redirect/project/recordDetail` | `assignExpertDetail`（不可达）；`goToSubRecordDetail`（`replace`, `id`） | `declarationRecord.vue` 中 `assignExpertDetail` 触发按钮已注释，[project__expertView](../../pages/docs/project/project__expertView.md) 实际通过组件内嵌于详情/审核页或左侧菜单进入；子合并记录切页走 `/redirect/project/recordDetail` 强制重建组件 |
| 四层权限守卫 | `project` 全域 20 条路由 | `isWhiteList: false`，`adminPerm: null` | 登录态拦截 + 后端 `res.path` 重算 `meta.hidden` | 5 个 `staticHidden: true` 路由（`expertReviewWorkDetail`、`expertScoreCategory`、`expertSignVote`、`finalCommentVote`、`finalCommentVoteResult`）仅由菜单路径控制导航显隐，无 `meta.adminPerm` 越级拦截，已登录管理员可携必备 query（如 `id` / `nodeId` / `declarationId` / `expertUserId`）直接 URL 访问 |
