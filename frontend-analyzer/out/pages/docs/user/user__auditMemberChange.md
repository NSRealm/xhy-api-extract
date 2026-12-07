# `/user/auditMemberChange` — 会员管理 > 变更审核

- **`pageId`**：`user__auditMemberChange` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/member/audit/auditMemberChange.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1171-L1179`

## 一、页面概览

「变更审核」页面位于「会员管理 → 变更审核」（路由 `/user/auditMemberChange`），用于在左侧菜单隐藏态下审核会员提交的分支机构变更、会员等级变更等变更申请，并维护变更申请附件示例。该路由静态配置 `meta.hidden: true` 且受后端 `res.path` 控制菜单显隐，但 `beforeEach` 守卫不按 `res.path` 拦截 URL 直达，登录后即可访问。页面首屏拉取变更申请分页列表，支持按审核状态筛选、点击变更前后人员跳转 `/guest/userUpdate`、审核通过/拒绝（调用 `POST /admin/changeApply/audit`，当前后端 v1 快照未收录该接口）、以及通过 COS 上传/预览/删除变更申请示例附件。

## 二、四层权限与入口约束

- **访问入口**：通常由上游会员审核/变更入口跳转或已登录管理员直接通过 URL `/user/auditMemberChange` 访问（左侧菜单静态隐藏）。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/auditMemberChange`） · 静态隐藏：`True`
- 路由配置 `meta.hidden = true`（静态隐藏），同时位于 `asyncRouterMap` 受后端 `res.path`（`/user/auditMemberChange`）控制左侧菜单显隐，仅影响导航显隐。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 非白名单路由，需已登录（未登录由 `beforeEach` 跳转 `/login`）。
- 无 `meta.adminPerm` 级别限制，无 `proRouter` 物理路由裁剪，路由守卫 `beforeEach` 不按 `res.path` 拦截 URL 直达，已登录管理员可直接访问。

### 2.3 页内控件门控（`uiElementGuards`）
- 变更前/变更后列按 `row.changeType` 分支渲染：`row.changeType === 1` 显示可点击姓名按钮（跳转用户详情）；`row.changeType === 2 || row.changeType === 3` 显示 `branchName` 及可选 `（jobName）`。
- 申请附件列仅在 `scope.row.attachUrl` 存在时渲染共享组件 `field-table`（`fieldType="fileUpload"`）。
- 审核状态列按 `row.auditStatus` 区分展示：`0` 待审核、`-1` 已驳回、`1` 已通过；操作列的「审核（通过/拒绝）」下拉菜单仅在 `row.auditStatus === 0` 时显示。
- 附件示例弹窗内，分支机构（`attachment2`）与会员等级（`attachment3`）两项分别在 `attachUrl` 存在时显示「附件」「删除」按钮且上传按钮文案切换为「重新上传」，为空时显示「暂无示例文件」与「上传」。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：已匹配 3 条后端 v1 契约路由（`/admin/changeApply/getConfig`、`/admin/changeApply/config`、`/admin/changeApply/list`，服务 `xhy-api`），受 `AuthenticationFilter + TokenAuthenticationManager` 鉴权保护；另有一条前端调用 `POST /admin/changeApply/audit` 在当前后端 v1 快照中无匹配路由（`UNMATCHED_FRONTEND_ONLY`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 以默认筛选状态 `auditStatus = 0`（待审核）、`page = 1`、`size = 10` 调用 `requestList()`，向 `memberChangeList` 发送分页列表请求。（覆盖 `callId`: user__auditMemberChange__c006__memberChangeList）；结果：成功时将 `data.list` 和 `data.total` 写入表格与分页器，若行记录含 `attachUrl` 则通过 `field-table` 渲染附件；失败时弹出 warning 提示。 （证据：`src/views/member/audit/auditMemberChange.vue#L77`, `src/views/member/audit/auditMemberChange.vue#L163-L168`, `src/views/member/audit/auditMemberChange.vue#L180-L182`, `src/views/member/audit/auditMemberChange.vue#L270-L283`）

## 四、用户核心交互流

### 按审核状态筛选与分页浏览变更申请列表（`filter_and_paginate`）
- **触发入口**：`审核状态下拉框 / 分页器` / `@change="_search" / @current-change="requestList" / @size-change="_search"`（`src/views/member/audit/auditMemberChange.vue#L7-L13`, `src/views/member/audit/auditMemberChange.vue#L104-L107`）
  1. 条件：切换审核状态（`99` 全部 / `0` 待审核 / `1` 已通过 / `-1` 已驳回）或改变每页条数时先重置 `page = 1`，翻页时保留当前筛选 → 调用 `requestList()` 请求 `GET /admin/changeApply/list`；当 `auditStatus === 99` 时不传 `auditStatus` 参数，否则透传 `auditStatus`。（`callId`: user__auditMemberChange__c006__memberChangeList） → 结果：刷新表格数据 `list` 与总条数 `total`。 （`src/views/member/audit/auditMemberChange.vue#L186-L189`, `src/views/member/audit/auditMemberChange.vue#L270-L283`）

### 审核待审核变更申请（通过 / 拒绝）（`audit_change_apply`）
- **触发入口**：`审核 → 通过 / 拒绝` / `@command="e => auditClick(row, e)"`（`src/views/member/audit/auditMemberChange.vue#L92-L98`）
- **前置条件**：目标申请行处于待审核状态（`row.auditStatus === 0`）。；通过 `$confirm` 二次确认弹窗。
  1. 条件：用户在确认弹窗中点击确定 → 调用 `changeApplyAudit({ auditStatus: e, id: row.id, shId: this.$getShId() })`（`e = 1` 通过、`-1` 拒绝）。（`callId`: user__auditMemberChange__c007__changeApplyAudit） → 结果：按返回 `errno` 弹出成功或警告提示；若 `errno === 0`，通过 `delUpdatePage` 修正页码后重新拉取列表。 （`src/views/member/audit/auditMemberChange.vue#L285-L298`）
  2. 条件：仅在 `res.errno === 0` 成立时 → 调用 `requestList()` 刷新变更申请列表。（`callId`: user__auditMemberChange__c006__memberChangeList） → 结果：列表状态与总数更新，已处理记录从待审核视图移除。 （`src/views/member/audit/auditMemberChange.vue#L294-L297`）

### 查看、上传、删除及保存变更申请附件示例（`manage_attachment_example`）
- **触发入口**：`变更申请附件（示例） / 上传 / 删除 / 附件` / `@click="attachmentExample" / :http-request="httpRequestCos" / :on-success="uploadSuccess" / @click="delAttachment" / @click="look"`（`src/views/member/audit/auditMemberChange.vue#L17`, `src/views/member/audit/auditMemberChange.vue#L109-L143`）
- **前置条件**：上传文件后缀需命中 `fileExtMapMixin` 白名单；删除示例前需通过 `$confirm` 二次确认。
  1. 条件：点击「变更申请附件（示例）」按钮 → 打开弹窗 `attachmentVis = true`，依次调用两次 `getChangeApplyConfig` 分别查询 `changeType: 2`（变更分支机构）和 `changeType: 3`（变更会员等级）的示例配置。（`callId`: user__auditMemberChange__c001__getChangeApplyConfig, user__auditMemberChange__c002__getChangeApplyConfig） → 结果：将返回配置回填至 `attachment2` 与 `attachment3`，为空时初始化默认占位对象 `{ attachUrl: '', shId, changeType }`。 （`src/views/member/audit/auditMemberChange.vue#L192-L199`）
  2. 条件：选择合法附件上传，或确认删除已有附件示例（`delAttachment(type)` 传入空串调用 `uploadSuccess('', type)`） → 上传时经 `beforeUpload` 校验扩展名后调用 `cosUploadFileObj` 上传至 COS（`typeName: 'attachment'`），随后在 `uploadSuccess` 中组装参数并调用 `changeApplyConfig(JSON.stringify(params))` 即时保存对应类型配置。（`callId`: user__auditMemberChange__c003__changeApplyConfig） → 结果：接口返回 `errno === 0` 时提示成功并同步更新 `attachment2.attachUrl` 或 `attachment3.attachUrl`；否则提示警告且保留原值。 （`src/views/member/audit/auditMemberChange.vue#L202-L241`）
  3. 条件：点击已有示例后的「附件」按钮（`look(attachUrl)`） → 校验文件链接存在且扩展名在 `fileExtMapMixin` 中，调用 `downloadFileMixin({ fileUrl, fileExt })` 下载或新窗口打开示例文件。 → 结果：触发文件下载（consoleH5 iframe 环境下改为复制链接并弹窗提示）。 （`src/views/member/audit/auditMemberChange.vue#L257-L268`, `src/common/mixin.js#L365-L420`）
  4. 条件：当直接调用组件方法 `attachmentConfirm()` 时（当前模板未绑定确定按钮，属遗留/备用保存入口） → 顺序调用两次 `changeApplyConfig` 分别保存 `attachment2` 与 `attachment3` 配置。（`callId`: user__auditMemberChange__c004__changeApplyConfig, user__auditMemberChange__c005__changeApplyConfig） → 结果：根据第二次调用结果提示成功或警告，成功时关闭弹窗 `attachmentVis = false`。 （`src/views/member/audit/auditMemberChange.vue#L243-L255`）

### 查看变更前后用户详情与返回上一页（`navigate_user_detail_or_back`）
- **触发入口**：`变更前/变更后姓名链接 / 返回按钮` / `@click="goUserDetail(row.beforeInfo | row.afterInfo)" / @click="returnBack()"`（`src/views/member/audit/auditMemberChange.vue#L18`, `src/views/member/audit/auditMemberChange.vue#L54`, `src/views/member/audit/auditMemberChange.vue#L66`）
- **前置条件**：查看用户详情入口仅在 `row.changeType === 1` 时渲染。
  1. 条件：点击变更前或变更后的用户姓名按钮 → 执行 `goUserDetail(item)`，通过 `this.$router.push` 跳转至 `/guest/userUpdate` 并携带 `query: { userId: item.userId }`。 → 结果：进入对应用户详情/编辑页。 （`src/views/member/audit/auditMemberChange.vue#L301-L306`）
  2. 条件：点击右上角「返回」按钮 → 执行混入方法 `returnBack()`，关闭当前页签并执行 `this.$router.go(-1)`。 → 结果：关闭当前标签页并返回上一历史页面。 （`src/views/member/audit/auditMemberChange.vue#L18`, `src/common/mixin.js#L423-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__auditMemberChange__c001__getChangeApplyConfig` | 变更申请附件（示例） | `POST /admin/changeApply/getConfig` | `7e6b0ab0f57d016a7559b4fa727302b6a8e3de594e339241753fc26ed2d8a4da` | - | `src/views/member/audit/auditMemberChange.vue#L195` |
| `user__auditMemberChange__c002__getChangeApplyConfig` | 变更申请附件（示例） | `POST /admin/changeApply/getConfig` | `7e6b0ab0f57d016a7559b4fa727302b6a8e3de594e339241753fc26ed2d8a4da` | - | `src/views/member/audit/auditMemberChange.vue#L196` |
| `user__auditMemberChange__c003__changeApplyConfig` | uploadSuccess | `POST /admin/changeApply/config` | `c4257773703af2884106c890e7078492377861415ec70b6c2618b6ebb5bed157` | - | `src/views/member/audit/auditMemberChange.vue#L226` |
| `user__auditMemberChange__c004__changeApplyConfig` | attachmentConfirm | `POST /admin/changeApply/config` | `c4257773703af2884106c890e7078492377861415ec70b6c2618b6ebb5bed157` | - | `src/views/member/audit/auditMemberChange.vue#L245` |
| `user__auditMemberChange__c005__changeApplyConfig` | attachmentConfirm | `POST /admin/changeApply/config` | `c4257773703af2884106c890e7078492377861415ec70b6c2618b6ebb5bed157` | - | `src/views/member/audit/auditMemberChange.vue#L246` |
| `user__auditMemberChange__c006__memberChangeList` | requestList | `GET /admin/changeApply/list` | `b91b9ec7379d664b9a704e8709bc9e91dd8c734aa564e5a2cc2d06a6c101002c` | - | `src/views/member/audit/auditMemberChange.vue#L278` |
| `user__auditMemberChange__c007__changeApplyAudit` | auditClick | `POST /admin/changeApply/audit` | `UNMATCHED_FRONTEND_ONLY` | - | `src/views/member/audit/auditMemberChange.vue#L288-L292` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `user__auditMemberChange__c006__memberChangeList` | `data.list` | `list` | 是 | - | `src/views/member/audit/auditMemberChange.vue#L281` |
| `user__auditMemberChange__c006__memberChangeList` | `data.total` | `total` | 是 | - | `src/views/member/audit/auditMemberChange.vue#L282` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__fieldTable`（`src/components/xhyTable/fieldTable.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `guest__userUpdate`（参数：userId，`src/views/member/audit/auditMemberChange.vue#L302-L305`）

## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/changeApply/audit`：提交会员变更申请审核结论（通过 `1` / 拒绝 `-1`），成功后刷新列表（注：后端 v1 快照未收录此路由）。（`src/views/member/audit/auditMemberChange.vue#L288-L297`）
- **[api_mutation]** `POST /admin/changeApply/config`：保存分支机构变更（`changeType=2`）或会员等级变更（`changeType=3`）的示例附件配置；上传或删除示例附件时会即时提交。（`src/views/member/audit/auditMemberChange.vue#L223-L255`）
- **[file_upload_cos]** `src/api/cos.js#cosUploadFileObj`：将用户选择的示例附件上传至腾讯云 COS（`typeName: 'attachment'`），上传成功后将返回 URL 写回配置接口。（`src/views/member/audit/auditMemberChange.vue#L212-L220`）
- **[shared_component_open]** `comp__components__xhyTable__fieldTable`：在申请附件列条件渲染 `field-table`（`fieldType="fileUpload"`）用于展示和预览申请人的上传附件。（`src/views/member/audit/auditMemberChange.vue#L77`）
- **[route_navigation]** `guest__userUpdate`：点击变更前/变更后姓名跳转 `/guest/userUpdate?userId=...` 查看个人详情。（`src/views/member/audit/auditMemberChange.vue#L301-L306`）
- **[file_export]** `src/common/mixin.js#downloadFileMixin`：点击示例「附件」按钮下载示例文件（非图片新开窗口，consoleH5 改为复制链接）。（`src/views/member/audit/auditMemberChange.vue#L257-L268`, `src/common/mixin.js#L365-L420`）

- **边界/异常**：点击审核通过/拒绝调用 `POST /admin/changeApply/audit`（`user__auditMemberChange__c007__changeApplyAudit`） → 当前后端 v1 快照中无 `/admin/changeApply/audit` 对应路由（契约标记 `UNMATCHED_FRONTEND_ONLY`），运行时需核实后端网关或版本是否下线/更名该接口，否则会请求失败。（`src/views/member/audit/auditMemberChange.vue#L288-L292`）
- **边界/异常**：模板中列表申请事项列仅判断 `scope.row.changeType === 2 ? '分支机构变更' : '会员等级变更'`，而变更前/后列判断了 `changeType === 1` 与 `changeType === 2 || 3` → 当 `changeType === 1` 时，申请事项文案会落入默认分支显示为「会员等级变更」，但变更前/后列会渲染人员姓名跳转链接。（`src/views/member/audit/auditMemberChange.vue#L31`, `src/views/member/audit/auditMemberChange.vue#L53-L71`）
- **边界/异常**：上传或下载文件扩展名不在 `fileExtMapMixin` 支持范围内，或 `fileUrl` 为空 → `beforeUpload` 拦阻上传并提示「抱歉，暂不支持该文件类型的上传！」；`look` 拦阻下载并提示文件丢失或不支持下载。（`src/views/member/audit/auditMemberChange.vue#L202-L210`, `src/views/member/audit/auditMemberChange.vue#L257-L263`）
- **边界/异常**：附件示例弹窗内无底部确认按钮触发 `attachmentConfirm()` → 上传或删除示例附件时直接通过 `uploadSuccess` 持久化配置（`c003`），`attachmentConfirm()`（`c004`/`c005`）当前在模板中未绑定交互触发器。（`src/views/member/audit/auditMemberChange.vue#L109-L143`, `src/views/member/audit/auditMemberChange.vue#L223-L255`）

## 八、待核实项与不确定性

- **[other]**（`refId=user__auditMemberChange__c007__changeApplyAudit`）：前端 `auditClick` 调用的 `POST /admin/changeApply/audit`（`src/api/member.js#changeApplyAudit`）在当前后端 v1.0.0 快照中无对应路由（`UNMATCHED_FRONTEND_ONLY`），其后端实际状态与鉴权策略需结合运行环境进一步确认。（`src/views/member/audit/auditMemberChange.vue#L288-L292`）
