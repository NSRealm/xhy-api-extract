# 跨页核心业务旅程：证书管理（`cert`）

> 域概览：本域挂载于布局路由 [cert](../../pages/docs/cert/cert.md)（`/cert`，共享布局组件 `comp__views__Home`），共包含 **10 个路由节点**与 **12 条跨页/返回边**，围绕「证书模板与规则配置」「持证台账与批量制证导出」「审核/申领发货/资质到期跟进」三条主线协作。

## 域级跨页导航拓扑

```mermaid
flowchart LR
  CL["证书模板 (/cert/certList)"]
  CTE["编辑证书 (/cert/certTemEdit)"]
  CS["配置证书模板 (/cert/certSet)"]
  CNR["证书编号规则 (/cert/certNoRule)"]
  CT["证书分类 (/cert/certTag)"]

  CRED["证书列表 (/cert/credentials)"]
  AUD["证书审核 (/cert/certAudit)"]
  APP["证书申领 (/cert/certApplyRecords)"]
  NOT["资质提醒 (/cert/cert)"]

  PL["流程列表 (/process/list)"]
  PFL["流程表单 (/process/formList)"]
  EXP["导出任务列表 (/dashboard/exportTaskList)"]
  UF["会员跟进记录 (/user/memberFollowUserList)"]

  CL -->|"addCert / certEdit"| CTE
  CL -->|"certSet (id,formId,certName,templateId,certType)"| CS
  CL -->|"jumpToCertTag"| CT
  CL -->|"clickProcessList"| PL
  CL -->|"clickFormList"| PFL
  CS -->|"certNoRule (certId,certName)"| CNR

  CRED -->|"exportCertImg"| EXP
  CRED -->|"batchGenerateCerts (taskType)"| EXP

  NOT -->|"goUserFollowList (type,subjectId)"| UF
```

---

## 核心跨页业务旅程

### 旅程一：证书模板搭建、字段与编号规则配置及流程绑定链路

- **路径链路**：
  1. **模板中枢**：[cert__certList](../../pages/docs/cert/cert__certList.md)（`/cert/certList`）首屏依次发起 `GET /admin/classification/getList` 与 `GET /admin/cert/certList`，并调用 `GET /admin/cert/getDefaultCert`、`GET /admin/point/ruleList`、`GET /admin/process/template/list`、`POST /admin/cert/copyCert`、`POST /admin/cert/deleteCert`、`POST /admin/cert/updateCertDirectoryShow`；页内挂载 `comp__views__cert__certTemplateSet`、`comp__components__certTemp__index`、`comp__components__xhyForm__setListField`、`comp__components__xhyForm__CheckboxGroupField`、`comp__components__vis__searchRulePanel`。
  2. **证书分类维护**：经 `jumpToCertTag` 进入 [cert__certTag](../../pages/docs/cert/cert__certTag.md)（`/cert/certTag`），该页为 0 直连 API 薄壳，挂载共享组件 `comp__components__tagComponents__Tag`（`:type="13"`）承接全部分类增删改排序与查询配置。
  3. **底板模板新增/编辑**：经 `addCert`（新增态，无 query）或 `certEdit`（编辑态带 `id`，默认单位/个人证书额外带 `memberCert`）进入双态表单页 [cert__certTemEdit](../../pages/docs/cert/cert__certTemEdit.md)（`/cert/certTemEdit`），条件拉取 `GET /admin/cert/templateDetail` 并拉取 `GET /admin/classification/getList`（`type=13`），挂载 `comp__components__certTemp__certFee`、`comp__components__certTemp__multiTemplateCert`、`comp__components__insertVarBar__insertVarBar` 与 `comp__components__135Editor`，提交 `POST /admin/cert/createCert` 或 `POST /admin/cert/updateCert` 后由 `confirmAddCert`（`go(-1)`）返回。
  4. **字段配置 → 编号规则二级下钻**：由 [cert__certList](../../pages/docs/cert/cert__certList.md) 经 `certSet`（传 `id`、`formId`、`certName`、`templateId`、`certType`）进入壳页面 [cert__certSet](../../pages/docs/cert/cert__certSet.md)（`/cert/certSet`，0 直连 API，委托 `comp__components__xhyForm__xhyForm` 渲染动态字段配置）；再通过插槽入口经 `certNoRule`（传 `certId`、`certName`）下钻至壳页面 [cert__certNoRule](../../pages/docs/cert/cert__certNoRule.md)（`/cert/certNoRule`，0 直连 API，委托 `comp__components__noRule__noRule` 管理编号分段规则）。
  5. **跨域审批流与表单联动**：在配置证书申请/变更流程时，[cert__certList](../../pages/docs/cert/cert__certList.md) 可经 `clickProcessList` 跳至 [process__list](../../pages/docs/process/process__list.md)（`/process/list`）或经 `clickFormList` 跳至 [process__formList](../../pages/docs/process/process__formList.md)（`/process/formList`）。
- **权限与守卫边界**：全链路节点 `isWhiteList: false`、`adminPerm: null`、`staticHidden: false`；左侧菜单显隐由 `permission.js` 按后端 `res.path` 重算，**仅影响导航展示，不阻止已登录用户 URL 直达**。三个壳页面（`certSet`、`certNoRule`、`certTag`）无页面直连接口，实际鉴权落在其内嵌共享组件的后端请求上。

### 旅程二：持证台账运营、批量制证与异步导出任务链路

- **路径链路**：
  1. **持证集中管理台**：[cert__credentials](../../pages/docs/cert/cert__credentials.md)（`/cert/credentials`）提供「人员 / 单位」双页签与模板/状态/到期筛选，依托 `comp__components__util__moreSearch`、`comp__components__xhyTable__xhyTable`、`comp__components__xhyTable__fieldTableColumn`、`comp__components__table__CustomTableColumn`、`comp__components__certComponents__certAutoProduceDouble`、`comp__components__certComponents__certQRCode`，调用 `GET /admin/cert/certList`、`POST /admin/cert/batchGenNo`、`GET /admin/cert/certAutoImg/generateById`、`POST /admin/cert/batchDeleteMemberCertImg`、`GET /admin/cert/certPdf`、`GET /admin/cert/genCertQrCode`、`GET /admin/cert/getCertExcel`、`GET /admin/cert/exportMemberCert` 等证书台账接口。
  2. **异步导出与批量制证闭环**：
     - 导出证书图片：触发 `exportCertImg`（无 query）跨域跳转 [constant__dashboard__exportTaskList](../../pages/docs/constant/constant__dashboard__exportTaskList.md)（`/dashboard/exportTaskList`）。
     - 批量生成证书任务：触发 `batchGenerateCerts`（传 `taskType`）跨域跳转 [constant__dashboard__exportTaskList](../../pages/docs/constant/constant__dashboard__exportTaskList.md)（`/dashboard/exportTaskList`），在导出任务中心统一追踪与下载。
- **权限与守卫边界**：`cert__credentials` 需登录（`isWhiteList: false`），无 `meta.adminPerm` 限制，`staticHidden: false`；左侧导航显隐由后端 `res.path` 动态重算且不拦截 URL 直达，20 处证书台账调用统一受后端接口鉴权。

### 旅程三：证书审核、实体申领发货与到期资质提醒跟进链路

- **路径链路**：
  1. **证书审核（页内弹窗闭环）**：[cert__certAudit](../../pages/docs/cert/cert__certAudit.md)（`/cert/certAudit`）默认以待审核状态拉取 `GET /admin/cert/auditList`，在 `comp__components__xhyTable__xhyTable` 中对勾选的申请类流程单提交 `POST /admin/cert/batchAudit`，并原地挂载 `comp__components__certComponents__CertAuditDialog`（单单审核）与 `comp__components__declaration__processLogVis`（流程日志），无需路由跳转。
  2. **实体证书申领与快递发货（页内弹窗闭环）**：[cert__certApplyRecords](../../pages/docs/cert/cert__certApplyRecords.md)（`/cert/certApplyRecords`）首屏拉取 `GET /admin/cert/applyRecords`，点击行内「发货 / 修改」在弹窗内校验后提交 `POST /admin/cert/updateExpressNo`。
  3. **资质到期提醒 → 会员跟进记录**：[cert__cert](../../pages/docs/cert/cert__cert.md)（`/cert/cert`）首屏并发拉取 `GET /admin/cert/noticeList` 与 `GET /admin/cert/certList`（另含接口 `POST /admin/cert/process`）；点击行内「跟进记录」经 `goUserFollowList`（传 `type`、`subjectId`）跨域跳转 [user__memberFollowUserList](../../pages/docs/user/user__memberFollowUserList.md)（`/user/memberFollowUserList`）查看该会员跟进历史，顶部「返回」经 `returnBack`（`go(-1)`）关闭标签并回退。
- **权限与守卫边界**：三页均为 `isWhiteList: false`、`adminPerm: null`、`staticHidden: false`；后端 `res.path` 仅决定左侧菜单显隐，不影响登录态下的 URL 直达。

---

## 跨域跳转与权限/守卫要点

| 维度 / 类别 | 来源页面（`pageId`） | 目标页面 / 路径 | 传参（`queryKeys`）与触发方法 | 关键说明（守卫 / 组件复用） |
| :--- | :--- | :--- | :--- | :--- |
| **跨域 → 流程与表单域** | [cert__certList](../../pages/docs/cert/cert__certList.md) | [process__list](../../pages/docs/process/process__list.md)（`/process/list`）、[process__formList](../../pages/docs/process/process__formList.md)（`/process/formList`） | 无 query；`clickProcessList` / `clickFormList` | 证书模板绑定申请/变更审批流时的跨域配置入口 |
| **跨域 → 异步导出任务中心** | [cert__credentials](../../pages/docs/cert/cert__credentials.md) | [constant__dashboard__exportTaskList](../../pages/docs/constant/constant__dashboard__exportTaskList.md)（`/dashboard/exportTaskList`） | `exportCertImg`（无 query）；`batchGenerateCerts`（`taskType`） | 证书图片导出与批量制证均沉淀至全局导出任务列表 |
| **跨域 → 会员跟进域** | [cert__cert](../../pages/docs/cert/cert__cert.md) | [user__memberFollowUserList](../../pages/docs/user/user__memberFollowUserList.md)（`/user/memberFollowUserList`） | `type`、`subjectId`；`goUserFollowList` | 资质到期提醒名单与会员单位跟进记录的跨域衔接 |
| **4 层权限与守卫边界** | 全域 10 个路由节点 | — | `isWhiteList: false`，`adminPerm: null`，`staticHidden: false` | ① 登录态必检；② 全域无 `meta.adminPerm` 角色拦截；③ 左侧菜单显隐由 `permission.js` 依后端 `res.path` 动态重算，**不拦截已登录用户的 URL 直达**；④ 接口级由后端鉴权 |
| **薄壳路由与共享组件委托** | [cert__certSet](../../pages/docs/cert/cert__certSet.md)、[cert__certNoRule](../../pages/docs/cert/cert__certNoRule.md)、[cert__certTag](../../pages/docs/cert/cert__certTag.md)、[cert__certTemEdit](../../pages/docs/cert/cert__certTemEdit.md) | — | `certSet`→`xhyForm`；`certNoRule`→`noRule`；`certTag`→`Tag :type="13"`；`certTemEdit` 双态（`id`/`memberCert`） | 前三者页面直连 API 为 0，交互与请求由内嵌共享组件完成；`certTemEdit` 承载新增/编辑双态复用 |
