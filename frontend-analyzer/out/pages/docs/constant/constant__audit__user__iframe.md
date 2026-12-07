# `/audit-user-iframe` — 会员申请

- **`pageId`**：`constant__audit__user__iframe` · **菜单域**：`constant` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/iframe/AuditUserIframe.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L257-L264`

## 一、页面概览

会员入会申请审核 iframe 嵌入页（/audit-user-iframe），位于 constantRouterMap 且命中 whiteList 免登录放行，专供小程序或 MMS 等宿主以 consoleH5 iframe 方式携带 token、shId、id 等 query 参数嵌入打开。页面初始化时将认证令牌与租户信息写入 localStorage 后拉取申请详情、申请等级选项及代申请人员列表，并按表单答卷（edit-form-answer）或代申请列表两种形态展示。在非只读且待审核状态下，支持直接批准加入、填写理由拒绝加入，或拉起审批流程弹窗（process-form-vis）完成审核，审核完成后通过 window.parent.postMessage 通知宿主关闭并刷新。

## 二、四层权限与入口约束

- **访问入口**：位于 constantRouterMap 的独立 iframe 嵌入路由 /audit-user-iframe，由小程序或 MMS 宿主（如 source=consoleH5）通过 iframe 携带 query 参数直接加载，不经由控制台左侧菜单导航进入。
- **URL 参数**：query.token：宿主下发的认证令牌，写入 localStorage.minaConsoleForConsoleAuthorization，供 consoleH5 iframe 模式请求拦截器拼装 Authorization 请求头；query.shId：宿主下发的协会 ID，写入 localStorage.minaConsoleIframeShId，供 $getShId() 与接口参数使用；query.id：入会申请记录 ID（applyId），必填，缺失时中止初始化；query.onlyLook：只读查看标记，为 '1' 时隐藏底部审核操作区并强制禁用表单字段编辑；query.editDisabled：表单编辑禁用标记，为 '1' 或 onlyLook === '1' 时禁用 edit-form-answer 字段编辑；query.source：iframe 来源标识，写入 window.xhyIframeSource，为 'consoleH5' 时触发 axios 拦截器切换至 localStorage.minaConsoleForConsoleAuthorization 鉴权模式；query.userId：宿主下发的当前用户 ID，写入 localStorage.minaConsoleIframeUserId

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`False`（路径：`None`） · 静态隐藏：`False`
- 属于 constantRouterMap 常驻路由，不受后端 res.path 动态菜单裁剪控制；虽路由未配置 meta.hidden，但实际作为无侧边栏的独立 iframe 嵌入页使用

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`False` · 白名单：`True` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 命中 src/permission.js 中的 whiteList 白名单（'/audit-user-iframe'），免登录放行，不校验主控台登录态，也不受 meta.adminPerm 管理员级别限制
- 不按 res.path 拦截 URL 直达；页面实际是否发起数据请求取决于 query 是否同时提供 token、shId 与 id

### 2.3 页内控件门控（`uiElementGuards`）
- 主内容区受 v-if="ready" 控制，初始化完成前展示「加载中...」占位
- 申请详情区按 v-if="formPageList.length !== 0" 优先渲染折叠面板与 edit-form-answer 答卷（且 fieldProperty === 'branchId' 的字段被强制 disabled=true）；否则当 v-else-if="applyUserList.length" 成立时渲染代申请入会人员卡片列表
- edit-form-answer 绑定 :disabled="editDisabled"，当 onlyLook === '1' 或 editDisabled === '1' 时禁止编辑答卷
- 底部审核操作区受 v-if="!onlyLook" 与 v-if="(auditStatus === 0 || auditStatus === 3) && applyStatus > 0" 控制：无流程（!processUserBo.processId）时显示「批准加入」「拒绝加入」，存在流程（processUserBo.processId）时显示「审核」

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：关联的 4 个后端接口均受 Spring Security AuthenticationFilter + TokenAuthenticationManager 令牌鉴权保护；当页面在 consoleH5 iframe 模式下运行时，axios 请求拦截器从 localStorage.minaConsoleForConsoleAuthorization 读取宿主注入的 token 拼装 Authorization: Bearer <token> 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 注册 window.addEventListener('message', this.handleMessage) 监听并执行 handleUrlParams() 解析 $route.query；仅当 token、shId、id 均非空时写入 window.xhyIframeSource 及 localStorage（minaConsoleForConsoleAuthorization、minaConsoleIframeShId、minaConsoleIframeUserId），初始化 applyId、onlyLook、editDisabled，并在 $nextTick 调度 getDetail()；结果：完成 consoleH5 iframe 嵌入态认证上下文与只读/禁用状态初始化，准备拉取入会申请详情 （证据：`src/views/iframe/AuditUserIframe.vue#L133-L162`）
2. **[created]** 条件：仅在 query.token、query.shId 与 query.id 均非空时 → 调用 userApplyDetail（GET /admin/user_apply_config/getAnswerDetail），传入 { applyId: this.applyId, showAll: true } 获取入会申请完整详情（覆盖 `callId`: constant__audit__user__iframe__c001__userApplyDetail）；结果：拿到 userApply（含 branchId、memberType、applyJob、applyJobName、applyUsers、auditStatus、applyStatus）、ansMap 与 processUserBo （证据：`src/views/iframe/AuditUserIframe.vue#L173-L180`, `src/views/iframe/AuditUserIframe.vue#L184-L199`）
3. **[created]** 条件：仅在 userApplyDetail 返回 errno === 0 时 → 基于返回的 branchId 与 memberType 调用 getMemberJobList() -> applyJobs（GET /admin/job/applyJobs），传入 { shId: this.$getShId(), showType: this.memberType, branchId: this.branchId ?? 0 }（覆盖 `callId`: constant__audit__user__iframe__c002__applyJobs）；结果：将可用申请职务/等级选项列表写入 optionMap.applyJob，供答卷编辑组件下拉回显与选择 （证据：`src/views/iframe/AuditUserIframe.vue#L179-L182`, `src/views/iframe/AuditUserIframe.vue#L213-L224`）
4. **[created]** 条件：仅在 userApplyDetail 返回 errno === 0 时（其中 getMemberUserByIds 仅在 res.userApply.applyUsers 存在时调用） → 若存在 res.userApply.applyUsers（代申请入会场景），调用 getApplyUsers() -> getMemberUserByIds（GET /admin/user/getMemberUserByIds）获取代申请人员列表写入 applyUserList；否则将 res.ansMap 写入 formPageList、默认展开全部折叠面板，经共享组件 edit-form-answer（comp__components__xhyForm__editFormAnswer__editFormAnswer）渲染各页首组字段并禁用 branchId 字段，最后写入 auditStatus、applyStatus、processUserBo、memberApply 并置 ready = true（覆盖 `callId`: constant__audit__user__iframe__c003__getMemberUserByIds）；结果：退出加载态并按普通表单答卷或代申请人员列表模式完整呈现申请详情与底部操作按钮 （证据：`src/views/iframe/AuditUserIframe.vue#L5-L55`, `src/views/iframe/AuditUserIframe.vue#L164-L171`, `src/views/iframe/AuditUserIframe.vue#L188-L202`, `src/views/iframe/AuditUserIframe.vue#L227-L231`）

## 四、用户核心交互流

### 直接批准入会申请（`flow_approve_apply`）
- **触发入口**：`批准加入` / `click -> pass()`（`src/views/iframe/AuditUserIframe.vue#L60`）
- **前置条件**：非只读模式（!onlyLook）；申请处于待审核或已忽略且申请状态有效（(auditStatus === 0 || auditStatus === 3) && applyStatus > 0）；未绑定自定义审批流程（!processUserBo.processId）；弹窗二次确认通过且 memberApply.applyJob（申请职务）非空
  1. 条件：无条件 → 弹出确认框「您确定要批准通过吗？」等待管理员确认 → 结果：用户点击「确定」后调用 requestPass({ auditStatus: 1 })；点击「取消」则中止 （`src/views/iframe/AuditUserIframe.vue#L234-L244`）
  2. 条件：仅在 this.applyId 存在且 memberApply.applyJob 非空时 → 组装 memberApply（回填 applyJob=this.jobId、auditStatus=1）并调用 applyUserPass（POST /admin/apply_user/audit）提交审批通过（`callId`: constant__audit__user__iframe__c004__applyUserPass） → 结果：接口返回 errno === 0 后弹出成功提示并调用 returnBack()，通过 window.parent.postMessage 向宿主发送 completed / close_and_refresh 通知 （`src/views/iframe/AuditUserIframe.vue#L247-L267`, `src/views/iframe/AuditUserIframe.vue#L275-L286`）

### 填写理由并拒绝入会申请（`flow_reject_apply`）
- **触发入口**：`拒绝加入 / 确 定` / `click -> rejectDialogVisible = true -> reject()`（`src/views/iframe/AuditUserIframe.vue#L61`, `src/views/iframe/AuditUserIframe.vue#L66-L76`）
- **前置条件**：非只读模式（!onlyLook）；申请满足 (auditStatus === 0 || auditStatus === 3) && applyStatus > 0 且无审批流程（!processUserBo.processId）
  1. 条件：无条件 → 点击「拒绝加入」打开「拒绝加入」弹窗，允许选填最多 100 字的拒绝理由（点击「取 消」关闭弹窗） → 结果：弹窗展示拒绝理由输入框及取消/确定按钮 （`src/views/iframe/AuditUserIframe.vue#L61`, `src/views/iframe/AuditUserIframe.vue#L66-L75`）
  2. 条件：仅在 this.applyId 存在时 → 点击「确 定」触发 reject()，以未填写时默认理由「您的申请已被拒绝，请联系秘书处」调用 requestPass({ auditStatus: 2, reason }) -> applyUserPass（POST /admin/apply_user/audit）（`callId`: constant__audit__user__iframe__c004__applyUserPass） → 结果：接口返回 errno === 0 后弹出成功提示，并通过 returnBack() 向父窗口 postMessage 发送 completed / close_and_refresh 通知 （`src/views/iframe/AuditUserIframe.vue#L247-L286`）

### 通过审批流程弹窗审核申请（`flow_process_audit`）
- **触发入口**：`审核` / `click -> processAudit()`（`src/views/iframe/AuditUserIframe.vue#L62`, `src/views/iframe/AuditUserIframe.vue#L78`）
- **前置条件**：非只读模式（!onlyLook）；申请满足 (auditStatus === 0 || auditStatus === 3) && applyStatus > 0 且存在流程实例（processUserBo.processId 为真）
  1. 条件：无条件 → 调用 this.$refs['processFormVis'].init(this.processUserBo) 打开共享审批流程组件 process-form-vis（is-miniprogram=true） → 结果：在 iframe 内展示流程审批表单并由子组件完成流程审批提交 （`src/views/iframe/AuditUserIframe.vue#L78`, `src/views/iframe/AuditUserIframe.vue#L204-L206`）
  2. 条件：仅在 process-form-vis 派发 processFormFinishSave 事件后 → 执行 processFormFinishSave() -> returnBack()，通过 window.parent.postMessage 向宿主发送完成通知 → 结果：宿主收到 { type: 'completed', source: 'console', data: { applyId, action: 'close_and_refresh' } } 后关闭 iframe 并刷新列表 （`src/views/iframe/AuditUserIframe.vue#L78`, `src/views/iframe/AuditUserIframe.vue#L208-L210`, `src/views/iframe/AuditUserIframe.vue#L275-L286`）

### 查看或行内编辑入会申请答卷（`flow_edit_apply_answer`）
- **触发入口**：`折叠面板表单答卷区域（edit-form-answer）` / `edit-form-answer 内部字段编辑保存 -> editFieldApi(updateMemberApplyFieldAnswer)`（`src/views/iframe/AuditUserIframe.vue#L11-L20`, `src/views/iframe/AuditUserIframe.vue#L129`）
- **前置条件**：formPageList.length !== 0（非代申请入会模式）；编辑字段需满足 !editDisabled（即 onlyLook !== '1' 且 editDisabled !== '1'），且 branchId 字段恒为禁用
  1. 条件：仅在 formPageList.length !== 0 且 getPageFirstFields(item) 为真时 → 渲染共享组件 edit-form-answer（comp__components__xhyForm__editFormAnswer__editFormAnswer），透传 recordId=applyId、optionMap、disabled=editDisabled 与 editFieldApi=updateMemberApplyFieldAnswer → 结果：展示申请答卷；在允许编辑状态下由共享组件调用传入的 updateMemberApplyFieldAnswer 持久化字段修改 （`src/views/iframe/AuditUserIframe.vue#L14-L17`, `src/views/iframe/AuditUserIframe.vue#L96`, `src/views/iframe/AuditUserIframe.vue#L129`, `src/views/iframe/AuditUserIframe.vue#L164-L171`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `constant__audit__user__iframe__c001__userApplyDetail` | 初始化/加载 | `GET /admin/user_apply_config/getAnswerDetail` | `37be0043244b2124ca013d61794e29f026ed3942540dd4306aecbd4d66ae60c1` | - | `src/views/iframe/AuditUserIframe.vue#L174` |
| `constant__audit__user__iframe__c002__applyJobs` | getMemberJobList | `GET /admin/job/applyJobs` | `9798cdb33fb56d231a666011b442aedfc4c3af2016c1292089c4b124ec530899` | - | `src/views/iframe/AuditUserIframe.vue#L214-L218` |
| `constant__audit__user__iframe__c003__getMemberUserByIds` | getApplyUsers | `GET /admin/user/getMemberUserByIds` | `b7dabb9c1f90fab7e8c953a503c4a170eb478d87faca555d3e08cac5121d9dc6` | - | `src/views/iframe/AuditUserIframe.vue#L228` |
| `constant__audit__user__iframe__c004__applyUserPass` | requestPass | `POST /admin/apply_user/audit` | `f4b2af02739c0fabad06a8922bfc93ceb969530ba1bfe253edab03a1e85f8065` | if (auditStatus === 1 && !(params?.memberApply?.applyJob)) { return this.$message.warning('请选择职务！') } | `src/views/iframe/AuditUserIframe.vue#L262` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `constant__audit__user__iframe__c001__userApplyDetail` | `data.userApply.branchId` | `userApply.branchId` | 是 | - | `src/views/iframe/AuditUserIframe.vue#L179` |
| `constant__audit__user__iframe__c001__userApplyDetail` | `data.userApply.memberType` | `userApply.memberType` | 是 | - | `src/views/iframe/AuditUserIframe.vue#L180` |
| `constant__audit__user__iframe__c001__userApplyDetail` | `data.userApply.applyJob` | `userApply.applyJob` | 是 | - | `src/views/iframe/AuditUserIframe.vue#L184` |
| `constant__audit__user__iframe__c001__userApplyDetail` | `data.userApply` | `userApply` | 是 | - | `src/views/iframe/AuditUserIframe.vue#L184` |
| `constant__audit__user__iframe__c001__userApplyDetail` | `data.userApply.applyJobName` | `userApply.applyJobName` | 是 | - | `src/views/iframe/AuditUserIframe.vue#L186` |
| `constant__audit__user__iframe__c001__userApplyDetail` | `data.userApply` | `userApply` | 是 | - | `src/views/iframe/AuditUserIframe.vue#L186` |
| `constant__audit__user__iframe__c001__userApplyDetail` | `data.userApply.applyUsers` | `userApply.applyUsers` | 是 | - | `src/views/iframe/AuditUserIframe.vue#L189` |
| `constant__audit__user__iframe__c001__userApplyDetail` | `data.userApply.applyUsers` | `userApply.applyUsers` | 是 | - | `src/views/iframe/AuditUserIframe.vue#L190` |
| `constant__audit__user__iframe__c001__userApplyDetail` | `data.ansMap` | `ansMap` | 是 | - | `src/views/iframe/AuditUserIframe.vue#L192` |
| `constant__audit__user__iframe__c001__userApplyDetail` | `data.userApply.auditStatus` | `userApply.auditStatus` | 是 | - | `src/views/iframe/AuditUserIframe.vue#L196` |
| `constant__audit__user__iframe__c001__userApplyDetail` | `data.userApply.applyStatus` | `userApply.applyStatus` | 是 | - | `src/views/iframe/AuditUserIframe.vue#L197` |
| `constant__audit__user__iframe__c001__userApplyDetail` | `data.processUserBo` | `processUserBo` | 是 | - | `src/views/iframe/AuditUserIframe.vue#L198` |
| `constant__audit__user__iframe__c001__userApplyDetail` | `data.userApply` | `userApply` | 是 | - | `src/views/iframe/AuditUserIframe.vue#L199` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__editFormAnswer__editFormAnswer`（`src/components/xhyForm/editFormAnswer/editFormAnswer.vue`，确定性：`conditional`）
  - `comp__components__declaration__processFormVis`（`src/components/declaration/processFormVis.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[storage_write]** `localStorage:minaConsoleForConsoleAuthorization`：初始化时将 query.token 写入本地存储，供 consoleH5 iframe 模式请求拦截器注入 Authorization 头（`src/views/iframe/AuditUserIframe.vue#L152`）
- **[storage_write]** `localStorage:minaConsoleIframeShId`：初始化时将 query.shId 写入本地存储，供本页 $getShId() 及后续接口调用读取（`src/views/iframe/AuditUserIframe.vue#L153`, `src/views/iframe/AuditUserIframe.vue#L222-L224`）
- **[storage_write]** `localStorage:minaConsoleIframeUserId`：初始化时将 query.userId 写入本地存储（`src/views/iframe/AuditUserIframe.vue#L154`）
- **[api_mutation]** `/admin/apply_user/audit`：批准加入（auditStatus=1）或拒绝加入（auditStatus=2）时提交入会申请审核结果（`src/views/iframe/AuditUserIframe.vue#L247-L267`）
- **[shared_component_open]** `comp__components__xhyForm__editFormAnswer__editFormAnswer`：在折叠面板中挂载共享表单答卷组件 edit-form-answer 用于展示与行内编辑申请字段（`src/views/iframe/AuditUserIframe.vue#L14-L17`）
- **[shared_component_open]** `comp__components__declaration__processFormVis`：点击「审核」按钮调用 ref.init(processUserBo) 打开共享审批流程组件 process-form-vis（`src/views/iframe/AuditUserIframe.vue#L78`, `src/views/iframe/AuditUserIframe.vue#L204-L206`）
- **[other]** `window.parent.postMessage`：审核或流程审批完成后向父窗口发送 { type: 'completed', source: 'console', data: { applyId, action: 'close_and_refresh' } }（`src/views/iframe/AuditUserIframe.vue#L275-L286`）

- **边界/异常**：URL query 中缺少 token、shId 或 id 任一参数 → handleUrlParams() 直接返回，不写入 localStorage 也不请求 userApplyDetail，页面保持 ready=false 的加载中状态（`src/views/iframe/AuditUserIframe.vue#L148-L149`, `src/views/iframe/AuditUserIframe.vue#L80-L83`）
- **边界/异常**：点击批准通过（auditStatus === 1）但 memberApply.applyJob 为空 → requestPass() 拦截请求并弹出 $message.warning('请选择职务！')，不发送 /admin/apply_user/audit 请求（`src/views/iframe/AuditUserIframe.vue#L257-L260`）
- **边界/异常**：userApplyDetail、getMemberUserByIds 或 applyUserPass 返回 errno !== 0 → 弹出 $message.warning(res.errmsg) 并中止当前流程（详情失败时 ready 维持 false）（`src/views/iframe/AuditUserIframe.vue#L176`, `src/views/iframe/AuditUserIframe.vue#L229`, `src/views/iframe/AuditUserIframe.vue#L263`）
- **边界/异常**：拒绝加入时未输入拒绝理由 → reject() 自动使用默认文案「您的申请已被拒绝，请联系秘书处」提交审核拒绝（`src/views/iframe/AuditUserIframe.vue#L270-L273`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：组件注册了 window message 监听器 handleMessage，但当前方法体为空占位，未实际消费宿主推送的 postMessage 指令；组件销毁时会在 beforeDestroy 中移除监听。（`src/views/iframe/AuditUserIframe.vue#L134-L145`）
