# `/user/OrgModify` — 会员管理 > 编辑组织架构

- **`pageId`**：`user__OrgModify` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/member/organization/orgModify.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1134-L1142`

## 一、页面概览

该页面为「会员管理 / 编辑组织架构」的新增与编辑表单页（`/user/OrgModify`），静态路由标记 `meta.hidden: true` 不在左侧导航展示，仅要求已登录态且不按 `res.path` 拦截 URL 直达。根据路由 `query.id` 区分编辑与新增模式，同时按 `query.jobType` 区分「等级（1）」与「职务（2）」组织架构；编辑模式首屏加载架构详情（`GET /admin/organization/detail`）。页面支持按分支机构筛选并弹窗勾选关联等级/职务（`GET /admin/job/listV2`）、列表移除以及提交保存（`POST /admin/organization/update` 或 `POST /admin/organization/add`）。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 编辑组织架构」（`/user/OrgModify`），因设置 `meta.hidden: true` 不在左侧导航菜单显示，通常由组织架构设置列表页点击新增或编辑携带 `query` 参数跳转进入。
- **URL 参数**：`query.id`：组织架构 ID（赋值给 `currentOrgId`）；存在时为编辑模式并拉取详情，缺失时为新增模式。；`query.jobType`：组织架构关联类型（`Number(jobType) || 1`），`1` 表示会员等级（`showJobName='等级'`），`2` 表示任职职务（`showJobName='职务'`）。；`query.branchId`：所属分支机构 ID；当 `jobType === 1 && branchId` 成立时在 `created` 中初始化 `this.branchId = Number(branchId)`。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/OrgModify`） · 静态隐藏：`True`
- 静态路由已设置 `meta.hidden: true`，并归属 `asyncRouterMap` 受后端 `res.path`（`/user/OrgModify`）菜单裁剪控制，因此在左侧导航栏隐藏。
- 无 `permission.js` 硬编码隐藏覆盖，也未配置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，访问前必须已登录，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按 `res.path` 拦截 URL 直达，已登录管理员可直接通过 URL 进入。

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部基础信息表单 `<el-form>` 整体受 `:disabled="!$perm('orgSetting.edit')"` 控制，缺少 `orgSetting.edit` 按钮权限时表单只读不可编辑。
- 「分支机构」表单项仅在 `v-if="jobType === 1"` 时展示；其内部下拉选择器 `<el-select>` 仅在 `v-if="!branchIdMixin && haveBranch"`（总会视角且开启分支机构）时渲染，并在编辑模式 `:disabled="Boolean(currentOrgId)"` 时禁用切换。
- 已选表格与弹窗可选表格的「机构类型」列仅在 `v-if="jobType === 2"` 时展示，且 `formatBranchType` 会将 `getBranchTypeNameMixin` 返回的「分支机构」文案转译显示为「理事会」。
- 「选择{{ showJobName }}」、表格行内「移除」及底部「提 交」按钮均受 `v-perm="'orgSetting.edit'"` 控制；顶部与底部的「返 回」按钮不受该按钮权限限制。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 4 个后端接口均归属 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 封装自动注入 `shId` / `branchId` 公共参数并计算 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件解析路由参数；仅在 `this.currentOrgId`（即 `query.id`）存在时发起详情接口请求 → 解析 `query` 中的 `id`、`jobType`、`branchId`，设置 `jobType = Number(jobType) || 1` 与 `currentOrgId = id || ''`，若 `jobType === 1 && branchId` 则设置 `branchId = Number(branchId)`；调用 `requestDetail()`，当 `currentOrgId` 存在时请求 `organizationDetail({ shId, orgId: currentOrgId })`。（覆盖 `callId`: user__OrgModify__c001__organizationDetail）；结果：编辑模式下将返回的 `res.jobs` 填入已选表格 `tableData`，并将 `res.organization` 的 `branchId`、`orgName`、`sortOrder`、`desc` 回填至表单；新增模式下 `requestDetail` 直接返回，保持空表单。 （证据：`src/views/member/organization/orgModify.vue#L132-L139`, `src/views/member/organization/orgModify.vue#L153-L168`）
2. **[mounted]** 条件：无条件 → 调用 `updateViewsTagTitleMixin(this.currentOrgId ? '编辑组织架构' : '添加组织架构')` 动态更新顶部多页签标题。；结果：多页签标题按新增或编辑模式准确显示。 （证据：`src/views/member/organization/orgModify.vue#L141-L143`）

## 四、用户核心交互流

### 切换所属分支机构并重新加载可选等级（`change_branch_and_reload_jobs`）
- **触发入口**：`分支机构下拉框（请选择分支机构）` / `@change="changeBranch"`（`src/views/member/organization/orgModify.vue#L12-L21`）
- **前置条件**：当前为等级模式（`jobType === 1`）、总会视角且协会开启分支机构（`!branchIdMixin && haveBranch`）。；处于新增模式（`!Boolean(currentOrgId)`）且具备 `orgSetting.edit` 权限。
  1. 条件：切换分支机构下拉选项时 → 执行 `changeBranch()` 清空当前已选列表 `tableData` 与弹窗勾选集 `multipleJobs`，随即调用 `getJobList()` 发起 `memberJobList` 请求（`forbidden: false`，`type: 1`，`branchId: this.branchId || this.branchIdMixin`）。（`callId`: user__OrgModify__c002__memberJobList） → 结果：拉取新分支机构下的可选等级列表写入 `jobsTableData`，打开「选择等级」弹窗并重置表格勾选状态。 （`src/views/member/organization/orgModify.vue#L178-L182`, `src/views/member/organization/orgModify.vue#L191-L216`）

### 弹窗多选并添加架构包含的等级或职务（`select_and_confirm_jobs`）
- **触发入口**：`选择{{ showJobName }} -> 确 定` / `@click="getJobList()" -> @click="clickAddJobs()"`（`src/views/member/organization/orgModify.vue#L38`, `src/views/member/organization/orgModify.vue#L67-L95`）
- **前置条件**：具备按钮权限 `orgSetting.edit`。
  1. 条件：点击「选择等级 / 选择职务」按钮时 → 调用 `getJobList()`，按 `jobType === 1` 传 `branchId = this.branchId || this.branchIdMixin` 或 `jobType === 2` 传 `branchId = -1` 请求 `memberJobList({ shId, forbidden: false, type: jobType, branchId })`。（`callId`: user__OrgModify__c002__memberJobList） → 结果：若 `res.errno !== 0` 则弹出 warning；成功时将 `res.data.list` 填入 `jobsTableData`，打开 `dialogVisible_jobs` 弹窗，并在 `$nextTick` 后清空旧勾选再根据当前 `tableData` 回显已选项。 （`src/views/member/organization/orgModify.vue#L191-L216`）
  2. 条件：在弹窗表格勾选/点击行并点击「确 定」时 → 通过 `@row-click="selectAllJobsCheckBox"` 与 `@selection-change="selectMultipleJobs"` 维护 `multipleJobs`，点击「确 定」执行 `clickAddJobs()` 将 `multipleJobs` 赋给 `tableData` 并关闭弹窗（点击「取 消」则仅关闭弹窗）。 → 结果：主表格更新为最新选择的等级/职务集合并更新数量统计。 （`src/views/member/organization/orgModify.vue#L67-L95`, `src/views/member/organization/orgModify.vue#L170-L176`, `src/views/member/organization/orgModify.vue#L185-L188`）

### 从主列表移除已选等级或职务（`remove_selected_job`）
- **触发入口**：`移除` / `@click="popupDialog_delete(scope.$index)"`（`src/views/member/organization/orgModify.vue#L56`）
- **前置条件**：具备按钮权限 `orgSetting.edit`。
  1. 条件：无条件 → 调用 `popupDialog_delete(scope.$index)` 执行 `this.tableData.splice(index, 1)`。 → 结果：立即从前端已选表格中移除对应项（需点击「提 交」后持久化到后端）。 （`src/views/member/organization/orgModify.vue#L219-L221`）

### 提交保存组织架构（新增或更新）（`submit_organization_form`）
- **触发入口**：`提 交` / `@click="submit_add()"`（`src/views/member/organization/orgModify.vue#L62`）
- **前置条件**：具备按钮权限 `orgSetting.edit`。；已填写 `currentOrgName`（组织名称）、`currentOrgDesc`（组织说明），且 `tableData` 至少包含 1 项等级或职务，且 `loading` 为 `false`。
  1. 条件：前端必填项校验全部通过且 `!this.loading` 时 → 置 `loading = true`，组装提交参数 `{ orgName, desc, jobIds, shId, jobType, branchId }`（`jobType === 1` 取 `branchId || branchIdMixin`，`jobType !== 1` 固定传 `branchId: 0`）。若 `currentOrgId` 存在则附加 `id: currentOrgId` 调用 `organizationUpdate(params)`；否则调用 `organizationAdd(params)`。（`callId`: user__OrgModify__c003__organizationUpdate, user__OrgModify__c004__organizationAdd） → 结果：请求完成后调用 `this.returnBack()` 返回上一页，并在 `finally` 中重置 `loading = false`。 （`src/views/member/organization/orgModify.vue#L224-L258`）

### 返回上一页（`return_to_previous_page`）
- **触发入口**：`返 回` / `@click="returnBack()"`（`src/views/member/organization/orgModify.vue#L39`, `src/views/member/organization/orgModify.vue#L63`）
  1. 条件：无条件 → 调用混入方法 `returnBack()` 关闭当前页签并返回上一路由。 → 结果：离开当前组织架构新增/编辑页。 （`src/views/member/organization/orgModify.vue#L39`, `src/views/member/organization/orgModify.vue#L63`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__OrgModify__c001__organizationDetail` | requestDetail | `GET /admin/organization/detail` | `3616732f94caa77887878c131d269950dfd22e905c396db4010f0b472eaa70ba` | if (!this.currentOrgId) return; | `src/views/member/organization/orgModify.vue#L156-L159` |
| `user__OrgModify__c002__memberJobList` | 选择{{ showJobName }} | `GET /admin/job/listV2` | `ec6caabed992e66bb1d1262d2d2cfcfac9c63ac7b7e62b9587eea1c42727e8c9` | - | `src/views/member/organization/orgModify.vue#L204` |
| `user__OrgModify__c003__organizationUpdate` | 提 交 | `POST /admin/organization/update` | `05d23c366e1da15706a2d5f63675acbfb373f494a792eea3a13924abb0b47896` | if (this.loading) return; ; if (this.currentOrgId) | `src/views/member/organization/orgModify.vue#L250` |
| `user__OrgModify__c004__organizationAdd` | 提 交 | `POST /admin/organization/add` | `43dd190cf6b129057501a9f99e53b2d792244788576798f88982bcb043ea3bd5` | if (this.loading) return; ; else of if (this.currentOrgId) | `src/views/member/organization/orgModify.vue#L252` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `user__OrgModify__c002__memberJobList` | `data.list` | `list` | 是 | - | `src/views/member/organization/orgModify.vue#L208` |

## 六、共享组件与跨页跳转


## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/organization/update`：编辑模式（存在 `currentOrgId`）点击「提 交」时更新组织架构名称、说明及关联等级/职务 ID 列表。（`src/views/member/organization/orgModify.vue#L248-L250`）
- **[api_mutation]** `POST /admin/organization/add`：新增模式（无 `currentOrgId`）点击「提 交」时创建新的组织架构记录。（`src/views/member/organization/orgModify.vue#L251-L253`）

- **边界/异常**：提交时未填写组织名称、组织说明或未选择任何等级/职务 → `submit_add()` 按序校验并分别弹出「请输入组织名称!」「请输入组织说明!」「请选择等级/职务！」警告后提前返回，不发起接口请求。（`src/views/member/organization/orgModify.vue#L225-L228`）
- **边界/异常**：`organizationUpdate` 或 `organizationAdd` 返回非 0 业务错误码（`errno !== 0`） → `submit_add()` 未显式检查返回值的 `errno` 字段，只要请求未 reject 就会直接执行 `this.returnBack()` 返回上一页（依赖后端/拦截器报错提示）。（`src/views/member/organization/orgModify.vue#L247-L257`）
- **边界/异常**：职务模式（`jobType === 2`）提交组织架构 → 前端显式将 `params.branchId` 固定设为 `0`（源码注释说明不传后端会报错）；而在拉取可选职务列表 `getJobList()` 时传 `branchId = -1` 指示 Axios 公共参数拦截器删除 `branchId`。（`src/views/member/organization/orgModify.vue#L197-L202`, `src/views/member/organization/orgModify.vue#L240-L245`）
- **边界/异常**：编辑模式下 `organizationDetail` 请求结果结构异常 → `requestDetail()` 直接读取顶层 `res.jobs` 与 `res.organization` 且未判断 `res.errno`，若接口返回异常结构则可能回填为空值或 `NaN`（`organization.branchId * 1`）。（`src/views/member/organization/orgModify.vue#L156-L168`）

## 八、待核实项与不确定性

- 无显式不确定项。
