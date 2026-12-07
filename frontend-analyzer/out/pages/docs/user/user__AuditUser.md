# `/user/AuditUser` — 会员管理 > 会员申请

- **`pageId`**：`user__AuditUser` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/member/audit/auditUser.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1434-L1442`

## 一、页面概览

该页面为「会员管理 / 会员申请」详情与审核页（`/user/AuditUser`），静态路由配置 `meta.hidden: true` 使其在左侧菜单隐藏，通常由上游会员申请列表带 `id` 跳转进入；路由守卫仅要求已登录态，不按 `res.path` 拦截 URL 直达。首屏根据 `query.id` 拉取入会申请详情（`GET /admin/user_apply_config/getAnswerDetail`），联动加载申请等级（`GET /admin/job/applyJobs`）、任职职务（`GET /admin/job/listV2`）及代申请成员信息（`GET /admin/user/getMemberUserByIds`），并通过 `edit-form-answer` 展示/在线编辑自定义表单答案。支持非只读模式下的标准批准/拒绝审核（`POST /admin/apply_user/audit`）以及自定义审批流程弹窗（`process-form-vis`）审核。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 会员申请」（`/user/AuditUser`），因配置了 `meta.hidden: true` 不在左侧导航栏展示，通常由入会申请列表点击查看或审核携带 `query.id` 跳转进入。
- **URL 参数**：`query.id`：入会申请记录 ID（赋值给 `applyId`），用于请求申请详情、作为表单字段编辑的 `recordId` 以及提交审核参数。；`query.onlyLook`：只读查看标识，等于 `'1'` 时置 `onlyLook = true`，隐藏底部所有审核操作按钮并强制 `editDisabled = true`。；`query.editDisabled`：表单字段禁用编辑标识，当 `onlyLook === '1'` 或 `editDisabled === '1'` 时置 `editDisabled = true`，禁用 `edit-form-answer` 内字段修改。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/AuditUser`） · 静态隐藏：`True`
- 静态路由配置了 `meta.hidden: true`，且属于 `asyncRouterMap` 受后端菜单路径 `res.path`（`/user/AuditUser`）匹配逻辑控制，因此在左侧菜单栏默认隐藏。
- 无 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录将重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可通过 URL 直接访问。

### 2.3 页内控件门控（`uiElementGuards`）
- 主内容区二选一渲染：`v-if="formPageList.length"` 时以折叠面板展示自定义表单分页答案（按 `item.multiAble` 区分多份循环渲染或单份渲染）；否则 `v-else-if="applyUserList.length"` 时展示代申请入会人员信息卡片列表。
- 多份表单场景中，仅当 `pf && Array.isArray(pf.fields) && pf.fields.length` 成立时渲染 `edit-form-answer`，单份表单仅在 `getPageFirstFields(item)` 有值时渲染；两种场景均透传 `:disabled="editDisabled"`，且 `processFieldsForDisplay` 强制锁定 `fieldProperty === "branchId" || fieldProperty === "offerBranch"` 字段不可编辑。
- 底部固定操作栏（`fixed-bottom-btn`）内审核按钮区外层受 `v-if="!onlyLook"` 和 `v-if="(auditStatus === 0 || auditStatus === 3) && applyStatus > 0"` 双重控制。
- 在满足审核条件时，若 `!processUserBo.processId` 则显示「批准加入」和「拒绝加入」按钮；若 `processUserBo.processId` 存在（自定义审批流程）则显示「审核」按钮；「返 回」按钮始终显示。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接调用的 5 个后端接口均归属 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；全局 Axios 封装自动注入 `shId` / `branchId` 公共参数并附加 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 解析路由参数 `id`、`onlyLook`、`editDisabled` 并计算 `onlyLook` / `editDisabled` / `applyId`，同时从 Vuex getter `auditUserReason` 恢复上次缓存的拒绝理由至 `reason`，随后调用 `getDetail()` 发起 `userApplyDetail({ applyId, showAll: true })`。（覆盖 `callId`: user__AuditUser__c001__userApplyDetail）；结果：若 `res.errno !== 0` 则弹出警告并返回；成功时回填 `branchId`、`memberType`、`memberApply`、`jobId`、`applyJobName`、`auditStatus`、`applyStatus`、`processUserBo`，并准备进入职务选项与表单/代申请人员数据加载。 （证据：`src/views/member/audit/auditUser.vue#L82-L99`, `src/views/member/audit/auditUser.vue#L183-L192`, `src/views/member/audit/auditUser.vue#L209-L224`, `src/views/member/audit/auditUser.vue#L236-L240`）
2. **[created]** 条件：仅在 `userApplyDetail` 返回 `res.errno === 0` 时 → 在 `getDetail()` 内串行执行 `await this.getMemberJobList()`，先调用 `applyJobs({ shId, showType: memberType, branchId: branchId ?? 0 })` 获取可选申请等级列表，再调用 `memberJobList({ shId, forbidden: false, type: 2, branchId: memberApply?.offerBranch ?? 0 })` 获取可选任职职务列表。（覆盖 `callId`: user__AuditUser__c002__applyJobs, user__AuditUser__c003__memberJobList）；结果：将返回数据分别写入 `optionMap.applyJob` 与 `optionMap.offerJob`，供 `edit-form-answer` 共享组件渲染与编辑申请等级及任职职务下拉选项。 （证据：`src/views/member/audit/auditUser.vue#L24-L40`, `src/views/member/audit/auditUser.vue#L218-L219`, `src/views/member/audit/auditUser.vue#L250-L267`）
3. **[created]** 条件：仅在 `userApplyDetail` 成功且 `res?.userApply?.applyUsers` 存在（代申请入会）时；否则走自定义表单分页分支 → 当存在 `applyUsers` 时调用 `getApplyUsers(res.userApply.applyUsers)` 发起 `getMemberUserByIds({ userIds })` 拉取代申请人基础信息；当不存在 `applyUsers` 时过滤 `res.ansMap` 中含有效字段的页面生成 `formPageList` 并默认全部展开（`activeNames`），由 `edit-form-answer` 渲染表单答案。（覆盖 `callId`: user__AuditUser__c004__getMemberUserByIds）；结果：代申请分支将结果写入 `applyUserList`（`errno !== 0` 时弹出 warning）；自定义表单分支将过滤后的答案交由 `edit-form-answer` 展示，且在 `!editDisabled` 模式下支持通过 `updateMemberApplyFieldAnswer` 逐字段保存。 （证据：`src/views/member/audit/auditUser.vue#L4-L79`, `src/views/member/audit/auditUser.vue#L172`, `src/views/member/audit/auditUser.vue#L225-L234`, `src/views/member/audit/auditUser.vue#L270-L274`）

## 四、用户核心交互流

### 标准审核批准加入（`approve_member_apply`）
- **触发入口**：`批准加入` / `@click="pass()"`（`src/views/member/audit/auditUser.vue#L86`）
- **前置条件**：非只读模式（`!onlyLook`）、申请处于待审/忽略态且有效（`(auditStatus === 0 || auditStatus === 3) && applyStatus > 0`），且未绑定自定义审批流程（`!processUserBo.processId`）。；`applyId` 非空，且申请对象上的 `applyJob`（来自 `this.jobId`）非空。
  1. 条件：无条件（按钮已受防连点指令 `v-prevent-re-click="1000"` 保护） → 读取本地缓存 `localStorage.branchType`，若 `branchType * 1 === 2` 则提示「审核通过后，下一步将转交总会审核，是否继续？」，否则提示「您确定要批准通过吗？」，弹出 `$confirm` 二次确认框。 → 结果：用户确认后调用 `requestPass({ auditStatus: 1 })`；取消则中止操作。 （`src/views/member/audit/auditUser.vue#L163`, `src/views/member/audit/auditUser.vue#L277-L289`）
  2. 条件：仅在 `this.applyId` 非空且 `params?.memberApply?.applyJob` 非空时 → 组装请求体（包含 `memberApply`、`applyJob: this.jobId`、`auditStatus: 1`，若 Vuex `allianceId` 存在则附加 `allianceId`），调用 `applyUserPass(params)` 提交审核通过。（`callId`: user__AuditUser__c005__applyUserPass） → 结果：若 `res.errno !== 0` 则弹出警告；成功时弹出 `res.errmsg` 成功提示并调用 `returnBack()` 返回上一页。 （`src/views/member/audit/auditUser.vue#L292-L318`）

### 标准审核拒绝加入（`reject_member_apply`）
- **触发入口**：`拒绝加入 -> 确 定` / `@click="rejectDialogVisible = true" -> @click="reject()"`（`src/views/member/audit/auditUser.vue#L87`, `src/views/member/audit/auditUser.vue#L101-L111`）
- **前置条件**：非只读模式（`!onlyLook`）、`(auditStatus === 0 || auditStatus === 3) && applyStatus > 0` 且 `!processUserBo.processId`。；`applyId` 非空；拒绝理由输入框选填（最长 100 字，默认回填 Vuex 缓存的 `auditUserReason`）。
  1. 条件：点击「拒绝加入」按钮时 → 将 `rejectDialogVisible` 置为 `true` 打开「拒绝加入」弹窗，允许输入或修改拒绝理由（点击「取 消」关闭弹窗）。 → 结果：展示拒绝理由输入弹窗。 （`src/views/member/audit/auditUser.vue#L87`, `src/views/member/audit/auditUser.vue#L101-L111`）
  2. 条件：点击弹窗「确 定」且 `this.applyId` 非空时 → 执行 `reject()`，调用 `requestPass({ auditStatus: 2, reason: this.reason || '您的申请已被拒绝，请联系秘书处' })`，发起 `applyUserPass(params)` 请求。（`callId`: user__AuditUser__c005__applyUserPass） → 结果：若 `res.errno !== 0` 则弹出警告；成功时将当前 `this.reason` 提交至 Vuex `commit('auditUserReason', this.reason)` 供下次拒绝复用，弹出成功提示并调用 `returnBack()` 返回上一页。 （`src/views/member/audit/auditUser.vue#L292-L324`）

### 自定义审批流程审核（`custom_process_audit`）
- **触发入口**：`审核` / `@click="processAudit()"`（`src/views/member/audit/auditUser.vue#L90`）
- **前置条件**：非只读模式（`!onlyLook`）、`(auditStatus === 0 || auditStatus === 3) && applyStatus > 0` 且 `processUserBo.processId` 存在。
  1. 条件：点击「审核」按钮时 → 调用共享组件实例 `this.$refs['processFormVis'].init(this.processUserBo)` 打开自定义流程审批弹窗。 → 结果：打开流程表单审批弹窗，用户在弹窗内完成审批提交（由 `process-form-vis` 内部调用 `auditProcess`）。 （`src/views/member/audit/auditUser.vue#L90`, `src/views/member/audit/auditUser.vue#L113`, `src/views/member/audit/auditUser.vue#L242-L244`）
  2. 条件：共享组件 `process-form-vis` 触发 `@processFormFinishSave` 事件时 → 执行 `processFormFinishSave()`，调用 `this.returnBack()`。 → 结果：关闭当前审批页并返回上一页面。 （`src/views/member/audit/auditUser.vue#L113`, `src/views/member/audit/auditUser.vue#L245-L247`）

### 返回上一页（`return_to_previous_page`）
- **触发入口**：`返 回` / `@click="returnBack()"`（`src/views/member/audit/auditUser.vue#L97`）
  1. 条件：无条件 → 调用混入方法 `returnBack()` 关闭当前标签页并返回上一路由。 → 结果：退出当前入会申请审核页。 （`src/views/member/audit/auditUser.vue#L97`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__AuditUser__c001__userApplyDetail` | 初始化/加载 | `GET /admin/user_apply_config/getAnswerDetail` | `37be0043244b2124ca013d61794e29f026ed3942540dd4306aecbd4d66ae60c1` | - | `src/views/member/audit/auditUser.vue#L210` |
| `user__AuditUser__c002__applyJobs` | getMemberJobList | `GET /admin/job/applyJobs` | `9798cdb33fb56d231a666011b442aedfc4c3af2016c1292089c4b124ec530899` | - | `src/views/member/audit/auditUser.vue#L251-L255` |
| `user__AuditUser__c003__memberJobList` | getMemberJobList | `GET /admin/job/listV2` | `ec6caabed992e66bb1d1262d2d2cfcfac9c63ac7b7e62b9587eea1c42727e8c9` | - | `src/views/member/audit/auditUser.vue#L265` |
| `user__AuditUser__c004__getMemberUserByIds` | getApplyUsers | `GET /admin/user/getMemberUserByIds` | `b7dabb9c1f90fab7e8c953a503c4a170eb478d87faca555d3e08cac5121d9dc6` | - | `src/views/member/audit/auditUser.vue#L271` |
| `user__AuditUser__c005__applyUserPass` | requestPass | `POST /admin/apply_user/audit` | `f4b2af02739c0fabad06a8922bfc93ceb969530ba1bfe253edab03a1e85f8065` | if (auditStatus === 1 && !(params?.memberApply?.applyJob)) { return this.$message.warning('请选择职务！') } | `src/views/member/audit/auditUser.vue#L310` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `user__AuditUser__c001__userApplyDetail` | `data.userApply.branchId` | `userApply.branchId` | 是 | - | `src/views/member/audit/auditUser.vue#L215` |
| `user__AuditUser__c001__userApplyDetail` | `data.userApply.memberType` | `userApply.memberType` | 是 | - | `src/views/member/audit/auditUser.vue#L216` |
| `user__AuditUser__c001__userApplyDetail` | `data.userApply` | `userApply` | 是 | - | `src/views/member/audit/auditUser.vue#L217` |
| `user__AuditUser__c001__userApplyDetail` | `data.userApply.applyJob` | `userApply.applyJob` | 是 | - | `src/views/member/audit/auditUser.vue#L221` |
| `user__AuditUser__c001__userApplyDetail` | `data.userApply` | `userApply` | 是 | - | `src/views/member/audit/auditUser.vue#L221` |
| `user__AuditUser__c001__userApplyDetail` | `data.userApply.applyJobName` | `userApply.applyJobName` | 是 | - | `src/views/member/audit/auditUser.vue#L223` |
| `user__AuditUser__c001__userApplyDetail` | `data.userApply` | `userApply` | 是 | - | `src/views/member/audit/auditUser.vue#L223` |
| `user__AuditUser__c001__userApplyDetail` | `data.userApply.applyUsers` | `userApply.applyUsers` | 是 | - | `src/views/member/audit/auditUser.vue#L226` |
| `user__AuditUser__c001__userApplyDetail` | `data.userApply.applyUsers` | `userApply.applyUsers` | 是 | - | `src/views/member/audit/auditUser.vue#L227` |
| `user__AuditUser__c001__userApplyDetail` | `data.ansMap` | `ansMap` | 是 | - | `src/views/member/audit/auditUser.vue#L229` |
| `user__AuditUser__c001__userApplyDetail` | `data.userApply.auditStatus` | `userApply.auditStatus` | 是 | - | `src/views/member/audit/auditUser.vue#L236` |
| `user__AuditUser__c001__userApplyDetail` | `data.userApply.applyStatus` | `userApply.applyStatus` | 是 | - | `src/views/member/audit/auditUser.vue#L237` |
| `user__AuditUser__c001__userApplyDetail` | `data.processUserBo` | `processUserBo` | 是 | - | `src/views/member/audit/auditUser.vue#L239` |
| `user__AuditUser__c003__memberJobList` | `data.list` | `list` | 是 | - | `src/views/member/audit/auditUser.vue#L266` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__editFormAnswer__editFormAnswer`（`src/components/xhyForm/editFormAnswer/editFormAnswer.vue`，确定性：`conditional`）
  - `comp__components__util__fixedBottomBtn`（`src/components/util/fixedBottomBtn.vue`，确定性：`confirmed`）
  - `comp__components__declaration__processFormVis`（`src/components/declaration/processFormVis.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/apply_user/audit`：批准加入（`auditStatus=1`）或拒绝加入（`auditStatus=2`）时提交审核结果变更会员申请状态（拒绝理由将通过短信告知申请人）。（`src/views/member/audit/auditUser.vue#L104`, `src/views/member/audit/auditUser.vue#L310-L317`）
- **[vuex_write]** `commit:auditUserReason`：拒绝申请提交成功后，将当前输入的拒绝原因持久化至 Vuex `auditUserReason`，用于下次打开页面时默认回填。（`src/views/member/audit/auditUser.vue#L191`, `src/views/member/audit/auditUser.vue#L314`）
- **[shared_component_open]** `comp__components__declaration__processFormVis`：存在 `processUserBo.processId` 时，点击「审核」触发 `process-form-vis` 弹窗进行自定义审批流程提交。（`src/views/member/audit/auditUser.vue#L113`, `src/views/member/audit/auditUser.vue#L242-L244`）
- **[shared_component_open]** `comp__components__xhyForm__editFormAnswer__editFormAnswer`：当非代申请模式且存在有效表单页时挂载 `edit-form-answer` 展示答案；在 `!editDisabled` 时允许通过 `editFieldApi`（`updateMemberApplyFieldAnswer`）修改单个字段答案。（`src/views/member/audit/auditUser.vue#L24-L40`, `src/views/member/audit/auditUser.vue#L172`）

- **边界/异常**：路由缺少 `query.id`（`this.applyId` 为空） → `requestPass` 与 `reject` 开头均判断 `if (!this.applyId) return;` 直接静默中止，不发起审核请求。（`src/views/member/audit/auditUser.vue#L293`, `src/views/member/audit/auditUser.vue#L322`）
- **边界/异常**：点击「批准加入」（`auditStatus === 1`）时申请记录未设置职务（`!(params?.memberApply?.applyJob)`） → `requestPass` 拦截提交并弹出 warning 提示「请选择职务！」，不调用 `applyUserPass`。（`src/views/member/audit/auditUser.vue#L306-L308`）
- **边界/异常**：点击「拒绝加入」确定时未填写拒绝理由（`this.reason` 为空） → 自动使用默认拒绝文案「您的申请已被拒绝，请联系秘书处」作为 `reason` 提交，但 Vuex 中仍缓存空字符串 `this.reason`。（`src/views/member/audit/auditUser.vue#L314`, `src/views/member/audit/auditUser.vue#L323`）
- **边界/异常**：脚本保留 `ignoreRequest()`（`auditStatus=3`）方法但模板按钮已注释 → 页面界面上无「忽略申请」触发入口，`ignoreRequest()` 当前处于不可达状态。（`src/views/member/audit/auditUser.vue#L93-L95`, `src/views/member/audit/auditUser.vue#L327-L335`）

## 八、待核实项与不确定性

- 无显式不确定项。
