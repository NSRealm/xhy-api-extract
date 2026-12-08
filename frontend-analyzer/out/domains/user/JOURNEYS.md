# 跨页核心业务旅程：会员管理（`user`）

> 域概览：共收录 **59** 条路由（含父级布局路由 `/user` 默认重定向至 `/user/MemberList`、以及 `/user/memberOfferField` 重定向至 `/form/fieldIntegration?tab=offer`）、**102** 条跳转边。全域名下所有路由均配置 `adminPerm: null`、`isWhiteList: false`，`beforeEach` 路由守卫仅校验登录态；`staticHidden: true` 与后端菜单 `res.path` 仅控制左侧导航显隐，**不等同于**拦截 URL 直达。

## 域内核心枢纽与跨页流转图

```mermaid
flowchart LR
  userLayout["会员管理布局 (/user)"]
  MemberList["会员列表 (/user/MemberList)"]
  MemberAdd["添加会员 (/user/MemberAdd)"]
  memberView["会员视图 (/user/memberView)"]
  memberFollowList["跟进记录 (/user/memberFollowList)"]
  memberFollowUserList["跟进记录历史 (/user/memberFollowUserList)"]
  memberFollowType["跟进分类 (/user/memberFollowType)"]
  JoinReview["入会审核 (/user/JoinReview)"]
  AuditUser["会员申请审核 (/user/AuditUser)"]
  joinExList["入会/退会申请配置 (/user/joinExList 等)"]
  setJoinEx["入会/退会字段配置 (/user/setJoinEx 等)"]
  MemberField["会员字段 (/user/MemberField)"]
  auditMemberOffer["任职申请 (/user/auditMemberOffer)"]
  auditOffer["任职申请详细 (/user/auditOffer)"]
  memberOfferList["任职列表 (/user/memberOfferList)"]
  memberOfferView["任职视图 (/user/memberOfferView)"]
  JobSetting["会员等级 (/user/JobSetting)"]
  MemberNo["会员编号 (/user/MemberNo)"]
  OrgSetting["会员大会 (/user/OrgSetting)"]
  sessionSet["届数设置 (/user/sessionSet)"]
  pastMember["历届会员 (/user/pastMember)"]
  active["会员积分 (/user/active)"]
  activeDetail["积分详情 (/user/activeDetail)"]
  pointRules["积分规则 (/user/pointRules)"]
  assessList["会员诚信 (/user/assessList)"]
  assessNorm["评审指标 (/user/assessNorm)"]
  assessResult["评审结果 (/user/assessResult)"]
  org_branchDetail["跨域：分支机构详情 (/org/branchDetail)"]
  form_fieldIntegration["跨域：字段整合 (/form/fieldIntegration)"]
  finance_paySet["跨域：会费设置 (/finance/paySet)"]
  constant_export["跨域：导出任务 (/dashboard/exportTaskList)"]
  guest_practice["跨域：从业人员 (/guest/practiceCompanyUpdate)"]

  userLayout -->|"route_redirect"| MemberList
  MemberList -->|"branchId"| MemberAdd
  MemberAdd -->|"id"| memberView
  MemberList -->|"id"| memberView
  MemberList --> constant_export
  memberView -->|"id"| memberOfferView
  memberView -->|"practitionerId, from, memberId, companyId"| guest_practice
  memberFollowList --> memberFollowType
  memberFollowList -->|"subjectId, type"| memberFollowUserList
  JoinReview -->|"id, editDisabled"| AuditUser
  JoinReview --> joinExList
  JoinReview -->|"applyType"| setJoinEx
  joinExList -->|"memberType, formId"| setJoinEx
  setJoinEx --> MemberField
  auditMemberOffer -->|"id"| auditOffer
  auditMemberOffer -->|"id"| memberView
  memberOfferList -->|"id"| memberOfferView
  memberOfferView -->|"id"| memberView
  JobSetting --> MemberNo
  JobSetting -->|"tab"| form_fieldIntegration
  JobSetting --> finance_paySet
  OrgSetting -->|"mode, orgName, branchId"| sessionSet
  OrgSetting -->|"branchId, branchName, introduction"| org_branchDetail
  pastMember --> sessionSet
  sessionSet -->|"branchId, branchName, tab, sessionId"| org_branchDetail
  active -->|"memberId, userId, year"| activeDetail
  active -->|"pointType"| pointRules
  assessList --> assessNorm
  assessList -->|"recordId"| assessResult
```

---

## 旅程一：会员全生命周期运营、全景档案、跟进与退会恢复闭环

- **业务目标**：承接协会会员日常检索、新增建档、全景视图编辑、转会/换代表、客户跟进与退会恢复等全周期运营。
- **核心链路**：
  1. **建档与全景视图**：访问 [user](../../pages/docs/user/user.md) 自动 `route_redirect` 至 [user__MemberList](../../pages/docs/user/user__MemberList.md)（`/user/MemberList`）。点击新建经 `popupDialog_add`（`query: branchId`）进入 [user__MemberAdd](../../pages/docs/user/user__MemberAdd.md)（页内可跳 [user__industry](../../pages/docs/user/user__industry.md) 与 `router-link` 指向 [user__contactsTag](../../pages/docs/user/user__contactsTag.md)），提交成功后经 `addUser`（`query: id`）进入 [user__memberView](../../pages/docs/user/user__memberView.md)；也可从列表行经 `popupDialog_modify`（`query: id`）直达 [user__memberView](../../pages/docs/user/user__memberView.md)。
  2. **档案联动与异步导出**：在 [user__memberView](../../pages/docs/user/user__memberView.md)（`meta.forceRefresh: true`）中，执行转会（`migrateSuccess`）或更换代表人（`changeRepSuccess`）后会调用 `replace('/redirect' + fullPath)` 强制刷新；支持下钻关联任职 [user__memberOfferView](../../pages/docs/user/user__memberOfferView.md)（`query: id`）、维护行业/联络人标签（[user__industry](../../pages/docs/user/user__industry.md) / [user__contactsTag](../../pages/docs/user/user__contactsTag.md)）、跨域跳转从业人员编辑 [guest__practiceCompanyUpdate](../../pages/docs/guest/guest__practiceCompanyUpdate.md)（`query: practitionerId, from, memberId, companyId`），以及与 `MemberList` 共同通过异步导出跳转 [constant__dashboard__exportTaskList](../../pages/docs/constant/constant__dashboard__exportTaskList.md)。
  3. **跟进记录、专委会关注与外围子页**：从 [user__MemberList](../../pages/docs/user/user__MemberList.md) 可经 `jumpCommitteeUserList`（`query: id`）进入 [user__committeeUserList](../../pages/docs/user/user__committeeUserList.md)，或经 `addQuest` 进入 [user__memberFollowType](../../pages/docs/user/user__memberFollowType.md)（该页经 `goFormId` 携 `query: title, formId` 跨域至 [process__formField](../../pages/docs/process/process__formField.md) 配置跟进自定义表单）。跟进总表 [user__memberFollowList](../../pages/docs/user/user__memberFollowList.md) 经 `goUserFollowList`（`query: subjectId, type`）下钻单主体历史 [user__memberFollowUserList](../../pages/docs/user/user__memberFollowUserList.md)；外围隐藏子页覆盖退会会员与退费/恢复 [user__depart](../../pages/docs/user/user__depart.md)（返回 `user__MemberList`）、[user__archives](../../pages/docs/user/user__archives.md)（会员档案）、[user__modifyrecord](../../pages/docs/user/user__modifyrecord.md)（修改记录）、[user__latestNews](../../pages/docs/user/user__latestNews.md)（最新动态）、[user__remind](../../pages/docs/user/user__remind.md)（生日提醒）、[user__userChangelogs](../../pages/docs/user/user__userChangelogs.md)（用户更新日志）与 [user__classHourDetail](../../pages/docs/user/user__classHourDetail.md)（学时详情）。
- **核心接口与共享组件**：
  - 接口：`GET /admin/job/listV2`、`GET /admin/chamberConfig/formConfig`、`POST /admin/user/createMember`、`GET /admin/user/memberDetail`、`POST /admin/memberNo/getCurrentMemberNo`、`POST /admin/user/changeDelegate`、`GET /admin/memberFollow/list`、`POST /admin/memberFollow/create`、`GET /admin/departUser/list`、`POST /admin/user/recoverMember`、`GET /admin/user/committeeMembers`。
  - 共享组件：`comp__components__xhyTable__xhyTable`、`comp__components__util__moreSearch`、`comp__components__xhyForm__multForm__multForm`、`comp__components__aboutMember__allocateAdminVis`、`comp__components__aboutMember__memberView__memberArchives`、`comp__components__util__choseMemberUser`、`comp__components__xhyDrawer__memberDrawer`。
- **四层权限/守卫边界**：
  - 路由守卫无 `adminPerm` 拦截，隐藏详情与运营子页（`MemberAdd`、`memberView`、`depart`、`memberFollowList`、`latestNews` 等）仅 `staticHidden: true` 隐藏左侧菜单，已登录用户均可 URL 直达；
  - 页内权限精细裁剪：`memberView` 编辑/导出受 `memberList.edit`、`memberList.export`、`$independentBranch` 控制；`latestNews` 的表格操作列及删除按钮仅对超级管理员开放。

---

## 旅程二：入会审核、退会/变更/补录审核与申请表单配置闭环

- **业务目标**：以入会审核工作台为核心，统筹入会/退会/补录/变更四类审批流及配套动态表单与申请前言配置。
- **核心链路**：
  1. **入会审批主链**：[user__JoinReview](../../pages/docs/user/user__JoinReview.md)（`/user/JoinReview`）点击审批或查看（`popupDialog_view` 传 `query: id, editDisabled`；`lookApply_view` 传 `query: id, onlyLook, editDisabled`）进入 [user__AuditUser](../../pages/docs/user/user__AuditUser.md) 完成动态表单回显与审核提交。
  2. **入会/退会申请配置与底层字段汇聚**：从 [user__JoinReview](../../pages/docs/user/user__JoinReview.md) 经 `goJoinExList` 进入 [user__joinExList](../../pages/docs/user/user__joinExList.md)，或经 `handleCommand` 进入 [user__departExList](../../pages/docs/user/user__departExList.md)（两页共用 `joinExList.vue`，依 `isDepartMode` 区分模式），再经 `goJoinExSet`（`query: memberType, formId`）分别流向 [user__setJoinEx](../../pages/docs/user/user__setJoinEx.md) 与 [user__setDepartEx](../../pages/docs/user/user__setDepartEx.md)（`JoinReview` 亦可经 `setJoinEx` 携 `query: applyType` 直达 `setJoinEx`）；两者均通过 `goMemberForm` 汇聚至 [user__MemberField](../../pages/docs/user/user__MemberField.md) 维护个人/单位会员基础字段。前言富文本配置则由 `JoinReview` 分流至 [user__preface](../../pages/docs/user/user__preface.md) 与 [user__departPreface](../../pages/docs/user/user__departPreface.md)。
  3. **补录、退会与变更审核延伸**：从 [user__JoinReview](../../pages/docs/user/user__JoinReview.md) 经 `handleCommand` 进入 [user__memberSupplementAudit](../../pages/docs/user/user__memberSupplementAudit.md) 审批会员信息补录；退会详情审批由 [user__auditDepartApply](../../pages/docs/user/user__auditDepartApply.md)（`query: id, onlyLook`，支持 `window_open` 下载 Word）承接；会员分支/等级变更审核由 [user__auditMemberChange](../../pages/docs/user/user__auditMemberChange.md) 承接，并可经 `goUserDetail`（`query: userId`）跨域跳转 [guest__userUpdate](../../pages/docs/guest/guest__userUpdate.md)。
- **核心接口与共享组件**：
  - 接口：`GET /admin/apply_user/list`、`GET /admin/user_apply_config/getAnswerDetail`、`POST /admin/apply_user/audit`、`GET /admin/user_apply_config/applyTypes`、`GET /admin/memberDepartApplyType/applyTypes`、`POST /admin/form/addApplyField`、`POST /admin/job/updateApplyJobs`、`GET /admin/chamberConfig/formConfig`、`GET /admin/memberDepartApply/detail`、`GET /admin/memberSupplement/list`、`POST /admin/memberSupplement/audit`、`GET /admin/changeApply/list`、`POST /admin/changeApply/audit`。
  - 共享组件：`comp__components__xhyForm__editFormAnswer__editFormAnswer`、`comp__components__declaration__processFormVis`、`comp__components__declaration__processLogVis`、`comp__components__xhyForm__xhyForm`、`comp__components__xhyForm__syncApplyInfoFields`、`comp__components__135Editor`、`comp__components__xhyTable__fieldTable`。
- **四层权限/守卫边界**：
  - 除 `JoinReview` 与 `MemberField` 为 `staticHidden: false` 外，其余审核详情与配置页均为 `staticHidden: true`，仅隐藏左侧菜单，登录态可直接访问；
  - `auditMemberChange` 所调用的 `POST /admin/changeApply/audit` 在当前后端 v1 快照中未收录，对接/排障需留意。

---

## 旅程三：任职申请审批、任职台账管理与等级/编号/会费体系配置

- **业务目标**：打通会员任职申请审核、任职档案维护与底层会员等级、编号规则及会费/字段体系的跨页联动。
- **核心链路**：
  1. **任职申请审核链**：[user__auditMemberOffer](../../pages/docs/user/user__auditMemberOffer.md) 经 `popupDialog_view`（`query: id`）或 `lookApply_view`（`query: id, onlyLook`）进入 [user__auditOffer](../../pages/docs/user/user__auditOffer.md)，经 `lookMemberView`（`query: id`）进入 [user__memberView](../../pages/docs/user/user__memberView.md)，经 `goJoinExList` 进入 [user__applyOfferFormList](../../pages/docs/user/user__applyOfferFormList.md) 维护任职申请字段与模板。
  2. **任职台账增改查与双向穿透**：[user__memberOfferList](../../pages/docs/user/user__memberOfferList.md) 经 `addOffer`（`query: memberType, branchId`）进入 [user__memberOfferAdd](../../pages/docs/user/user__memberOfferAdd.md)（创建成功携 `query: id` 进入 [user__memberOfferView](../../pages/docs/user/user__memberOfferView.md)），或经 `popupDialog_modify`（`query: id`）直达 [user__memberOfferView](../../pages/docs/user/user__memberOfferView.md)、经 `goMemberView`（`query: id`）跳 [user__memberView](../../pages/docs/user/user__memberView.md)、经 `addQuest` 跳 [user__memberFollowType](../../pages/docs/user/user__memberFollowType.md)，并经 `offerPayStat`（`query: branchId, branchName`）跨域跳转 [org__offerPayStat](../../pages/docs/org/org__offerPayStat.md)。在 `memberOfferView` 中可反向跳转 [user__memberView](../../pages/docs/user/user__memberView.md)（`query: id`）与 [user__industry](../../pages/docs/user/user__industry.md)，迁移或更换任职人后通过 `replace('/redirect' + fullPath)` 刷新。
  3. **等级、编号与会费底座配置**：[user__JobSetting](../../pages/docs/user/user__JobSetting.md)（`/user/JobSetting`）通过 `handleMoreCommand`、`goOfferNoRule`、`paySet` 分别流向 [user__MemberNo](../../pages/docs/user/user__MemberNo.md)（-> `goToTag` -> [user__MemberNoTag](../../pages/docs/user/user__MemberNoTag.md)）、[user__offerNoRule](../../pages/docs/user/user__offerNoRule.md)、跨域字段整合 [form__fieldIntegration](../../pages/docs/form/form__fieldIntegration.md)（`query: tab`；旧路由 [user__memberOfferField](../../pages/docs/user/user__memberOfferField.md) 亦经 `route_redirect` 自动指向 `/form/fieldIntegration?tab=offer`）及跨域会费设置 [finance__paySet](../../pages/docs/finance/finance__paySet.md)。
- **核心接口与共享组件**：
  - 接口：`GET /admin/memberOffer/applyList`、`GET /admin/memberOffer/getApplyAnswers`、`POST /admin/memberOffer/offerList`、`POST /admin/memberOffer/addOffer`、`GET /admin/memberOffer/offerDetail`、`POST /admin/memberOffer/batchGenOfferNo`、`GET /admin/job/listV2`、`GET /admin/job/memberJobs`、`GET /admin/noRule/getNoRules`、`POST /admin/chamber/saveChamberDiscount`。
  - 共享组件：`comp__components__orgCascader__orgCascader`、`comp__components__xhyForm__multForm__multForm`、`comp__components__aboutMember__memberExport`、`comp__components__aboutMember__migrateMemberVis`、`comp__components__aboutMember__currentOfferUser`、`comp__components__noRule__noRule`、`comp__components__tagComponents__Tag`。
- **四层权限/守卫边界**：
  - 路由守卫均无 `adminPerm` 限制；
  - [user__memberOfferField](../../pages/docs/user/user__memberOfferField.md) 为重定向路由，访问直接进入 `form` 域；`memberOfferView` 存在一处指向未收录路径 `/user/companyView`（`toPageId: null`）的边缘身份点击跳转。

---

## 旅程四：组织架构、分支机构与双模式届次换届闭环

- **业务目标**：串联会员大会/分支机构组织架构配置、跨 `org` 域机构详情与任职管理，以及协会历届与机构届次的双模式换届维护。
- **核心链路**：
  1. **组织架构与 `org` 域枢纽协作**：[user__OrgSetting](../../pages/docs/user/user__OrgSetting.md)（与理事会、分支机构复用 `orgSetting.vue`）经 `addMemberOrg`/`editMemberOrg`/`addCouncilOrg`/`editCouncilOrg`（`query: jobType, branchId` 或 `id, jobType`）进入 [user__OrgModify](../../pages/docs/user/user__OrgModify.md) 维护关联等级/职务；并跨域流向 [org__branchDetail](../../pages/docs/org/org__branchDetail.md)（`query: branchId, branchName, introduction`）、[org__offerManage](../../pages/docs/org/org__offerManage.md)（`query: branchId, branchName, tab`）与 [org__memberOfferList](../../pages/docs/org/org__memberOfferList.md)（`query: orgId, orgType`）。域内隐藏页 [user__branchDetail](../../pages/docs/user/user__branchDetail.md) 同样串联 [org__branchList](../../pages/docs/org/org__branchList.md)、[org__offerManage](../../pages/docs/org/org__offerManage.md) 与 [user__sessionSet](../../pages/docs/user/user__sessionSet.md)。
  2. **双模式届次与历届会员**：[user__sessionSet](../../pages/docs/user/user__sessionSet.md) 依据 `query.mode === 'org'` 切换模式：
     - **机构届次模式**：由 [user__OrgSetting](../../pages/docs/user/user__OrgSetting.md)（`goSessionSet`/`openBranchSessions`，传 `mode, orgName, branchId[, headquarters]`）或 [user__branchDetail](../../pages/docs/user/user__branchDetail.md) 进入，点击查看届期成员经 `viewSessionMembers` 跨域至 [org__branchDetail](../../pages/docs/org/org__branchDetail.md)（`query: branchId, branchName, tab, sessionId`）或 [org__councilSetting](../../pages/docs/org/org__councilSetting.md)（`query: sessionId`）；
     - **协会历届模式**：由 [user__pastMember](../../pages/docs/user/user__pastMember.md) 经 `getPastMemberTime`/`popupDialog_modify` 进入，返回时回跳 `user__pastMember`。同时 `pastMember` 负责向 [user__pastMemberAdd](../../pages/docs/user/user__pastMemberAdd.md)（新增/编辑，`query: id`）与 [user__pastMemberCat](../../pages/docs/user/user__pastMemberCat.md)（查看，`query: id`）分发。
- **核心接口与共享组件**：
  - 接口：`GET /admin/organization/list`、`GET /admin/organization/detail`、`POST /admin/organization/add`、`GET /admin/organization/branchInfo`、`GET /admin/organization/sessions`、`GET /admin/organization/sessionMembers`、`POST /admin/organization/changeSession`、`GET /admin/chamberSession/list`、`GET /admin/chamberSession/members`、`GET /admin/chamberSession/sessionDetail`、`POST /admin/chamberSession/changeSession`。
  - 共享组件：`comp__components__column__DraggedSvg`、`comp__components__xhyTable__xhyTable`、`comp__components__memberImport__memberImport`、`comp__components__xhyDrawer__memberDrawer`。
- **四层权限/守卫边界**：
  - `OrgModify`、`branchDetail`、`sessionSet` 为 `staticHidden: true`，仅影响菜单展示；
  - `pastMemberAdd` 与 `pastMemberCat` 通过组件级 `beforeRouteEnter` 守卫预加载行业分类字典（`GET /admin/classification/getList`）；`sessionSet` 返回动作根据 `orgBranchId > 0` 动态跳转 `/org/branchList` 或 `/org/councilSetting`。

---

## 旅程五：会员积分激励与诚信评审闭环

- **业务目标**：实现用户/会员/专家年度积分榜单、个人明细加减分与计分规则管理，以及会员诚信指标、参评名单与评审结果全链路管理。
- **核心链路**：
  1. **会员积分闭环**：[user__active](../../pages/docs/user/user__active.md)（`/user/active`）分别经 `linkSelfMemberPoints`（`query: subjectName, jobName, year, memberId, userId, type`）进入 [user__activeDetail](../../pages/docs/user/user__activeDetail.md) 维护个人积分流水，以及经 `linkToPointRules`（`query: pointType`）进入 [user__pointRules](../../pages/docs/user/user__pointRules.md) 维护计分规则。
  2. **会员诚信评审闭环**：[user__assessList](../../pages/docs/user/user__assessList.md)（`/user/assessList`，内嵌共享评审组件 `comp__components__assess__assess`）分别流向 [user__assessNorm](../../pages/docs/user/user__assessNorm.md)（`assessNorm`，三级评审指标配置）、[user__joinList](../../pages/docs/user/user__joinList.md)（`joinAssess`，参评人员名单管理）与 [user__assessResult](../../pages/docs/user/user__assessResult.md)（`lookResult`，`query: recordId`，评审结果明细）。
- **核心接口与共享组件**：
  - 接口：`GET /admin/point/pointList`、`GET /admin/point/excelExport`、`GET /admin/point/searchPoint`、`GET /admin/point/ruleList`、`POST /admin/point/addPoint`、`POST /admin/point/calPoint`、`POST /admin/point/addRule`、`GET /admin/honesty/assessRecords`、`GET /admin/honesty/initIndicators`、`GET /admin/honesty/indicators`、`POST /admin/honesty/addIndicator`、`GET /admin/honesty/partakeMembers`、`POST /admin/honesty/userPartake`、`GET /admin/honesty/assessResults`。
  - 共享组件：`comp__components__xhyTable__xhyTable`、`comp__components__memberImport__memberImport`、`comp__components__assess__assess`。
- **四层权限/守卫边界**：
  - 全量节点无 `adminPerm` 拦截，`active`/`activeDetail`/`pointRules`/`assessNorm`/`joinList`/`assessResult` 为 `staticHidden: true`，仅隐藏左侧菜单不阻断 URL 直达；
  - **未解析目标路径陷阱**：`user__active` 的 `exportExpertPointApply` 指向 `/user/expertPointApply`、`user__assessResult` 的 `reviewNorm` 指向 `/user/reviewNorm`，两者在当前路由表中均为未解析路径（`toPageId: null`）。

---

## 跨域跳转与权限/守卫要点

| 类别 | 来源页面 / 场景 | 目标页面 / 行为 | 透传 Query / 关键说明 |
| :--- | :--- | :--- | :--- |
| 跨域组织管理（`org`） | [user__OrgSetting](../../pages/docs/user/user__OrgSetting.md) / [user__branchDetail](../../pages/docs/user/user__branchDetail.md) / [user__sessionSet](../../pages/docs/user/user__sessionSet.md) / [user__memberOfferList](../../pages/docs/user/user__memberOfferList.md) | [org__branchDetail](../../pages/docs/org/org__branchDetail.md)、[org__offerManage](../../pages/docs/org/org__offerManage.md)、[org__memberOfferList](../../pages/docs/org/org__memberOfferList.md)、[org__branchList](../../pages/docs/org/org__branchList.md)、[org__councilSetting](../../pages/docs/org/org__councilSetting.md)、[org__offerPayStat](../../pages/docs/org/org__offerPayStat.md) | 透传 `branchId`、`branchName`、`sessionId`、`orgId`、`orgType`、`tab` 等上下文，承担组织与届次主展示 |
| 跨域字段与会费（`form` / `finance` / `process`） | [user__JobSetting](../../pages/docs/user/user__JobSetting.md) / [user__memberOfferField](../../pages/docs/user/user__memberOfferField.md) / [user__memberFollowType](../../pages/docs/user/user__memberFollowType.md) | [form__fieldIntegration](../../pages/docs/form/form__fieldIntegration.md)、[finance__paySet](../../pages/docs/finance/finance__paySet.md)、[process__formField](../../pages/docs/process/process__formField.md) | `JobSetting` 传 `tab` 跳字段整合；`memberOfferField` 自动 `route_redirect` 至 `/form/fieldIntegration?tab=offer`；跟进分类传 `title, formId` 配表单 |
| 跨域人员与导出（`guest` / `constant`） | [user__memberView](../../pages/docs/user/user__memberView.md) / [user__auditMemberChange](../../pages/docs/user/user__auditMemberChange.md) / [user__MemberList](../../pages/docs/user/user__MemberList.md) | [guest__practiceCompanyUpdate](../../pages/docs/guest/guest__practiceCompanyUpdate.md)、[guest__userUpdate](../../pages/docs/guest/guest__userUpdate.md)、[constant__dashboard__exportTaskList](../../pages/docs/constant/constant__dashboard__exportTaskList.md) | 从业人员传 `practitionerId, from, memberId, companyId`；变更审核传 `userId`；异步导出统一跳导出任务中心 |
| `adminPerm` & `staticHidden` 边界 | 全域 59 条路由 | `adminPerm: null`、`isWhiteList: false` | 路由守卫仅校验登录态；`staticHidden: true` 与 `res.path` 仅控制菜单展示，**不拦截** URL 直达 |
| 组件权限与 `redirect` / 死链陷阱 | [user](../../pages/docs/user/user.md)、[user__MemberMap](../../pages/docs/user/user__MemberMap.md)、[user__latestNews](../../pages/docs/user/user__latestNews.md)、[user__memberView](../../pages/docs/user/user__memberView.md)、[user__memberOfferView](../../pages/docs/user/user__memberOfferView.md)、[user__active](../../pages/docs/user/user__active.md)、[user__assessResult](../../pages/docs/user/user__assessResult.md) | 重定向 / 局部权限 / 未解析路径 | `/user` 重定向至 `/user/MemberList`；`MemberMap` 需 `/guest/companyParty` 权限方可切「党建地图」；`latestNews` 仅超管可删；`memberView`/`memberOfferView` 走 `replace('/redirect' + fullPath)` 强制刷新；`/user/companyView`、`/user/expertPointApply`、`/user/reviewNorm` 均为未收录目标路径（`toPageId: null`） |
