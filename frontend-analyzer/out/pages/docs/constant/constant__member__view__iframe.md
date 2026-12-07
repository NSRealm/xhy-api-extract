# `/member-view-iframe` — 会员详情

- **`pageId`**：`constant__member__view__iframe` · **菜单域**：`constant` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/iframe/MemberViewIframe.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L249-L256`

## 一、页面概览

会员档案详情 iframe 嵌入页（/member-view-iframe），位于 constantRouterMap 且命中 whiteList 免登录放行，供小程序或 MMS 宿主（consoleH5 模式）通过 URL query 或 window postMessage 传入令牌、协会 ID 与 memberId 展示移动端会员档案。初始化就绪后先调用 memberDetail 拉取多页答卷数据并提取当前会员等级 ID，再于渲染表单前预拉取 memberJobList 与 applyJobs 等级选项，最后借助共享组件 multForm 及单位会员联络人插槽内的 edit-form-answer 渲染完整档案（H5 暂不展示从业信息）。

## 二、四层权限与入口约束

- **访问入口**：位于 constantRouterMap 的独立 iframe 嵌入路由 /member-view-iframe，由小程序或 MMS 宿主（如 source=consoleH5）通过 iframe 携带 query 参数或后续 postMessage 协议加载，不通过控制台左侧菜单进入。
- **URL 参数**：query.token：宿主传入的认证令牌，写入 localStorage.minaConsoleForConsoleAuthorization，在 consoleH5 iframe 模式下由 axios 拦截器自动注入 Authorization 请求头；query.shId：宿主传入的协会 ID，写入 localStorage.minaConsoleIframeShId；query.memberId：待展示的会员 ID，必填（亦可后续通过 postMessage 的 MinaConsole_LOAD_MEMBER 更新）；query.source：iframe 来源标识，写入 window.xhyIframeSource（为 'consoleH5' 时启用 iframe 独立令牌读取逻辑）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`False`（路径：`None`） · 静态隐藏：`False`
- 属于 constantRouterMap 常驻路由，不受后端 res.path 动态菜单裁剪控制；虽未设置 meta.hidden，但实际作为无侧边栏的独立 iframe 详情页嵌入宿主使用

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`False` · 白名单：`True` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 命中 src/permission.js 中的 whiteList 白名单（'/member-view-iframe'），免登录放行，不校验主控台登录态，也不受 meta.adminPerm 管理员级别限制
- 不按 res.path 拦截 URL 直达；页面是否发起数据加载取决于本地存储的 minaConsoleIframeShId、minaConsoleForConsoleAuthorization 与 memberId 是否同时就绪

### 2.3 页内控件门控（`uiElementGuards`）
- 主内容区受 v-if="ready" 控制，初始化完成前展示「加载中...」占位
- 多页表单容器受 v-if="formPages.length" 控制，渲染共享组件 multForm
- multForm 内的 contactInfoPage 具名插槽受 v-if="memberType === 2" 控制，仅单位会员展示联络人区块；区块内按 v-if="!contactUserList.length" 区分「暂无联络人」空态与折叠面板（每项渲染 edit-form-answer）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：关联的 3 个后端接口（memberDetail、memberJobList、applyJobs）均受 Spring Security AuthenticationFilter + TokenAuthenticationManager 令牌鉴权保护；在 consoleH5 iframe 嵌入模式下，axios 请求拦截器从 localStorage.minaConsoleForConsoleAuthorization 读取宿主令牌注入 Authorization: Bearer <token> 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 注册 window message 事件监听（handleMessage）并执行 handleUrlParams() 读取 $route.query；仅当 token、shId、memberId 均非空时写入 window.xhyIframeSource、localStorage.minaConsoleForConsoleAuthorization、localStorage.minaConsoleIframeShId 与 this.memberId，并在 $nextTick 调用 checkAndInit()；结果：完成 consoleH5 iframe 嵌入会话初始化并检查三要素是否齐全以触发会员详情加载 （证据：`src/views/iframe/MemberViewIframe.vue#L121-L124`, `src/views/iframe/MemberViewIframe.vue#L161-L168`, `src/views/iframe/MemberViewIframe.vue#L274-L286`）
2. **[created]** 条件：仅在 localStorage.minaConsoleIframeShId、localStorage.minaConsoleForConsoleAuthorization 与 this.memberId 均非空时 → 调用 loadMemberDetail() -> memberDetail（GET /admin/user/memberDetail），传入 { shId, memberId } 拉取会员基础信息、身份、联络人标签映射与多页答卷 formPages（覆盖 `callId`: constant__member__view__iframe__c001__memberDetail）；结果：回填 memberType、companyId、userId、memberInfo、indentityList、isLunarCalendar 与 contactTagMap，并暂存 formPages （证据：`src/views/iframe/MemberViewIframe.vue#L170-L195`）
3. **[created]** 条件：仅在 memberDetail 返回 errno === 0 时 → 先通过 getCurrentJobIds(formPages) 从 flag===24 页提取当前会员已选等级 ID，再调用 getMemberJobList() -> memberJobList（GET /admin/job/listV2，传入 shId、jobLevel: 0、branchId、memberType、includeJobIds）加载会员等级下拉选项（覆盖 `callId`: constant__member__view__iframe__c002__memberJobList）；结果：在表单挂载前先填充 optionMap.jobId，确保含存量不一致等级的下拉项也能正确回显 （证据：`src/views/iframe/MemberViewIframe.vue#L194-L196`, `src/views/iframe/MemberViewIframe.vue#L238-L248`, `src/views/iframe/MemberViewIframe.vue#L259-L264`）
4. **[created]** 条件：仅在 memberDetail 返回 errno === 0 且 memberJobList 完成后 → 在 getMemberJobList() 内继续调用 applyJobs（GET /admin/job/applyJobs，传入 shId、showType: memberType、branchId）加载申请等级选项写入 optionMap.applyJob；随后赋值 this.formPages、执行 getContactUserList() 提取 flag===27 页的联络人列表并置 ready = true，渲染共享组件 multForm（comp__components__xhyForm__multForm__multForm）及单位会员联络人插槽内的 edit-form-answer（comp__components__xhyForm__editFormAnswer__editFormAnswer）（覆盖 `callId`: constant__member__view__iframe__c003__applyJobs）；结果：完成会员多页表单与联络人答卷渲染（由 getRecordIdByFlag 按 flag 24/25/26 分别绑定 memberId/companyId/userId） （证据：`src/views/iframe/MemberViewIframe.vue#L4-L23`, `src/views/iframe/MemberViewIframe.vue#L129-L142`, `src/views/iframe/MemberViewIframe.vue#L197-L206`, `src/views/iframe/MemberViewIframe.vue#L213-L236`, `src/views/iframe/MemberViewIframe.vue#L250-L256`）

## 四、用户核心交互流

### 接收宿主 postMessage 更新会话变量并加载会员详情（`flow_postmessage_update_system_vars`）
- **触发入口**：`宿主窗口 postMessage（MinaConsole_UPDATE_SYSTEM_VARS）` / `window message -> handleMessage(event)`（`src/views/iframe/MemberViewIframe.vue#L122`, `src/views/iframe/MemberViewIframe.vue#L143-L152`）
- **前置条件**：宿主向 iframe 派发 type === 'MinaConsole_UPDATE_SYSTEM_VARS' 的消息
  1. 条件：仅在 message.data 含 minaConsoleIframeShId 或 minaConsoleForConsoleAuthorization 时写入对应缓存 → 更新 localStorage.minaConsoleIframeShId 与 localStorage.minaConsoleForConsoleAuthorization，并调用 checkAndInit() → 结果：刷新 iframe 本地认证上下文，若 memberId 同时存在则触发重新加载 （`src/views/iframe/MemberViewIframe.vue#L147-L152`, `src/views/iframe/MemberViewIframe.vue#L161-L168`）
  2. 条件：仅在 xhyIframeShId、token 与 this.memberId 均非空时 → 执行 loadMemberDetail() 依次请求 memberDetail、memberJobList 与 applyJobs 刷新档案内容与选项映射（`callId`: constant__member__view__iframe__c001__memberDetail, constant__member__view__iframe__c002__memberJobList, constant__member__view__iframe__c003__applyJobs） → 结果：使用最新令牌与协会上下文重新渲染会员档案 （`src/views/iframe/MemberViewIframe.vue#L165-L206`, `src/views/iframe/MemberViewIframe.vue#L238-L256`）

### 接收宿主 postMessage 切换查看目标会员（`flow_postmessage_load_member`）
- **触发入口**：`宿主窗口 postMessage（MinaConsole_LOAD_MEMBER）` / `window message -> handleMessage(event)`（`src/views/iframe/MemberViewIframe.vue#L122`, `src/views/iframe/MemberViewIframe.vue#L154-L157`）
- **前置条件**：宿主向 iframe 派发 type === 'MinaConsole_LOAD_MEMBER' 且携带 data.memberId 的消息
  1. 条件：仅在本地已存在 minaConsoleIframeShId、minaConsoleForConsoleAuthorization 且新 memberId 非空时 → 更新 this.memberId = message.data.memberId 并调用 checkAndInit() -> loadMemberDetail() 重新拉取目标会员的 memberDetail、memberJobList 与 applyJobs（`callId`: constant__member__view__iframe__c001__memberDetail, constant__member__view__iframe__c002__memberJobList, constant__member__view__iframe__c003__applyJobs） → 结果：更新当前页面为新指定会员的多页表单档案与联络人信息 （`src/views/iframe/MemberViewIframe.vue#L154-L206`, `src/views/iframe/MemberViewIframe.vue#L238-L256`）

### 浏览多页会员表单与展开查看单位会员联络人（`flow_browse_member_archive_and_contacts`）
- **触发入口**：`多页表单容器（multForm）与联络人折叠面板（el-collapse）` / `multForm 页签切换 / el-collapse 展开`（`src/views/iframe/MemberViewIframe.vue#L4-L23`）
- **前置条件**：ready === true 且 formPages.length > 0（联络人插槽另需 memberType === 2）
  1. 条件：无条件 → 通过共享组件 multForm（comp__components__xhyForm__multForm__multForm）展示会员/单位/代表人等分页答卷；若为单位会员（memberType === 2），在 contactInfoPage 插槽内展开折叠项查看每位联络人的 edit-form-answer（comp__components__xhyForm__editFormAnswer__editFormAnswer）答卷 → 结果：完整查看该会员各分组信息及单位联络人明细 （`src/views/iframe/MemberViewIframe.vue#L4-L23`, `src/views/iframe/MemberViewIframe.vue#L129-L142`, `src/views/iframe/MemberViewIframe.vue#L269-L272`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `constant__member__view__iframe__c001__memberDetail` | 初始化/加载 | `GET /admin/user/memberDetail` | `b5bfb22c7b9e697d5a1cb9d97b3d8a8c149521005b8ff577112b3211973c6ba1` | - | `src/views/iframe/MemberViewIframe.vue#L172-L175` |
| `constant__member__view__iframe__c002__memberJobList` | getMemberJobList | `GET /admin/job/listV2` | `ec6caabed992e66bb1d1262d2d2cfcfac9c63ac7b7e62b9587eea1c42727e8c9` | - | `src/views/iframe/MemberViewIframe.vue#L239-L246` |
| `constant__member__view__iframe__c003__applyJobs` | getMemberJobList | `GET /admin/job/applyJobs` | `9798cdb33fb56d231a666011b442aedfc4c3af2016c1292089c4b124ec530899` | - | `src/views/iframe/MemberViewIframe.vue#L250-L254` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `constant__member__view__iframe__c001__memberDetail` | `data.memberType` | `memberType` | 是 | - | `src/views/iframe/MemberViewIframe.vue#L180` |
| `constant__member__view__iframe__c001__memberDetail` | `data.companyId` | `companyId` | 是 | - | `src/views/iframe/MemberViewIframe.vue#L181` |
| `constant__member__view__iframe__c001__memberDetail` | `data.userId` | `userId` | 是 | - | `src/views/iframe/MemberViewIframe.vue#L182` |
| `constant__member__view__iframe__c001__memberDetail` | `data.branchId` | `branchId` | 是 | - | `src/views/iframe/MemberViewIframe.vue#L184` |
| `constant__member__view__iframe__c001__memberDetail` | `data.showType` | `showType` | 是 | - | `src/views/iframe/MemberViewIframe.vue#L185` |
| `constant__member__view__iframe__c001__memberDetail` | `data.mcId` | `mcId` | 是 | - | `src/views/iframe/MemberViewIframe.vue#L186` |
| `constant__member__view__iframe__c001__memberDetail` | `data.fee` | `fee` | 是 | - | `src/views/iframe/MemberViewIframe.vue#L187` |
| `constant__member__view__iframe__c001__memberDetail` | `data.certId` | `certId` | 是 | - | `src/views/iframe/MemberViewIframe.vue#L188` |
| `constant__member__view__iframe__c001__memberDetail` | `data.indentityList` | `indentityList` | 是 | - | `src/views/iframe/MemberViewIframe.vue#L190` |
| `constant__member__view__iframe__c001__memberDetail` | `data.isLunarCalendar` | `isLunarCalendar` | 是 | - | `src/views/iframe/MemberViewIframe.vue#L191` |
| `constant__member__view__iframe__c001__memberDetail` | `data.contactTagMap` | `contactTagMap` | 是 | - | `src/views/iframe/MemberViewIframe.vue#L192` |
| `constant__member__view__iframe__c001__memberDetail` | `data.formPages` | `formPages` | 是 | - | `src/views/iframe/MemberViewIframe.vue#L195` |
| `constant__member__view__iframe__c002__memberJobList` | `data.list` | `list` | 是 | - | `src/views/iframe/MemberViewIframe.vue#L248` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__multForm__multForm`（`src/components/xhyForm/multForm/multForm.vue`，确定性：`conditional`）
  - `comp__components__xhyForm__editFormAnswer__editFormAnswer`（`src/components/xhyForm/editFormAnswer/editFormAnswer.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[storage_write]** `localStorage:minaConsoleForConsoleAuthorization`：通过 URL query 或 postMessage（MinaConsole_UPDATE_SYSTEM_VARS）将宿主下发的 token 写入本地存储（`src/views/iframe/MemberViewIframe.vue#L150`, `src/views/iframe/MemberViewIframe.vue#L279`）
- **[storage_write]** `localStorage:minaConsoleIframeShId`：通过 URL query 或 postMessage（MinaConsole_UPDATE_SYSTEM_VARS）将宿主下发的协会 shId 写入本地存储（`src/views/iframe/MemberViewIframe.vue#L149`, `src/views/iframe/MemberViewIframe.vue#L280`）
- **[shared_component_open]** `comp__components__xhyForm__multForm__multForm`：当 formPages 非空时挂载共享组件 multForm 渲染多页会员表单答卷（`src/views/iframe/MemberViewIframe.vue#L4-L23`）
- **[shared_component_open]** `comp__components__xhyForm__editFormAnswer__editFormAnswer`：在单位会员 contactInfoPage 插槽内为每个联络人挂载共享组件 edit-form-answer 渲染联络人答卷（`src/views/iframe/MemberViewIframe.vue#L16-L18`）

- **边界/异常**：URL query 缺少 token、shId 或 memberId 任一项 → handleUrlParams() 直接返回，不写入缓存也不请求 memberDetail，页面停留在加载中状态等待后续 postMessage 补齐（`src/views/iframe/MemberViewIframe.vue#L161-L168`, `src/views/iframe/MemberViewIframe.vue#L275-L277`）
- **边界/异常**：memberDetail 返回 errno !== 0 或请求抛出异常 → 业务错误弹出 $message.warning(res.errmsg) 并中止初始化；异常被 try/catch 捕获后仅 console.error，ready 保持 false（`src/views/iframe/MemberViewIframe.vue#L177`, `src/views/iframe/MemberViewIframe.vue#L207-L209`）
- **边界/异常**：通过 postMessage 多次调用 loadMemberDetail 切换会员 → getContactUserList() 直接向 this.contactUserList 执行 push 而未先清空旧数组，连续切换不同单位会员时可能导致联络人列表累加重复（`src/views/iframe/MemberViewIframe.vue#L213-L226`）
- **边界/异常**：单位会员无联络人数据（contactUserList.length === 0） → contactInfoPage 插槽显示「暂无联络人」空态提示（`src/views/iframe/MemberViewIframe.vue#L7`）

## 八、待核实项与不确定性

- 无显式不确定项。
