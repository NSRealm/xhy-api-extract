# `/user/auditDepartApply` — 会员管理 > 退会申请

- **`pageId`**：`user__auditDepartApply` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/member/audit/auditDepartApply.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1443-L1451`

## 一、页面概览

该页面为「会员管理 / 退会申请」审核与详情查看页（`/user/auditDepartApply`），静态配置 `meta.hidden: true` 不在左侧导航展示，路由守卫仅要求登录态且不按后端菜单 `res.path` 拦截 URL 直达。首屏读取路由查询参数 `id` 与 `onlyLook`，调用 `GET /admin/memberDepartApply/detail` 拉取退会申请详情，有动态表单数据时经只读共享组件 `edit-form-answer`（`comp__components__xhyForm__editFormAnswer__editFormAnswer`）折叠展示申请表单，否则回退展示旧版退会时间、原因与附件卡片。支持在具备文档模板时导出下载 Word 申请表（`GET /admin/memberDepartApply/exportWord`），非只读且存在审批流程时通过底部 `fixed-bottom-btn`（`comp__components__util__fixedBottomBtn`）打开共享审批弹窗 `process-form-vis`（`comp__components__declaration__processFormVis`）完成流程审核并返回上一页。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 退会申请」（`/user/auditDepartApply`），通常由上游退会审核列表页携带 `id` 与 `onlyLook` 查询参数跳转进入。
- **URL 参数**：`id`：退会申请单 ID，写入 `applyId` 用于拉取详情与导出 Word 申请表。；`onlyLook`：只读模式标记（仅当 `onlyLook === '1'` 时为只读），控制底部「审 核」按钮是否隐藏。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/auditDepartApply`） · 静态隐藏：`True`
- 路由静态声明 `meta.hidden: true`，不直接作为左侧菜单常驻项展示。
- 动态菜单处理 `getAddRoute` 依据后端返回的 `res.path` 维护菜单可见性；本路由无 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，访问前必须处于已登录态，未登录将重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接通过 URL 访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部基础信息卡片右侧「下载申请表」按钮仅在 `v-if="detail.hasDocTemplate"` 成立时显示。
- 主体展示区按 `v-if="formPageList.length"` 二选一渲染：有动态表单页时展示折叠面板并挂载只读 `<edit-form-answer :disabled="true">`（多份模式按 `item.multiAble` 遍历且仅当 `pf && Array.isArray(pf.fields) && pf.fields.length` 时渲染；单份模式仅当 `getPageFirstFields(item).length` 为真时渲染）；无动态表单页时渲染旧版退会信息卡片，附件区块仅在 `v-if="attachList.length"` 时展示并按 `hasImgUrlMixin(url)` 区分图片预览与外链下载。
- 底部固定操作栏 `<fixed-bottom-btn>` 中「审 核」按钮仅在 `v-if="!onlyLook && processUserBo.processId"` 成立时显示，并绑定 `v-prevent-re-click="1000"`。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：2 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 2 个后端接口均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 从 `$route.query` 提取 `id` 赋值给 `applyId`、判断 `onlyLook === '1'` 写入 `onlyLook`，随后调用 `getDetail()` 携带 `shId` 与 `applyId` 请求 `getMemberDepartApplyDetail` 拉取退会申请详情。（覆盖 `callId`: user__auditDepartApply__c001__getMemberDepartApplyDetail）；结果：返回 `res.errno === 0` 时填充 `detail` 与 `processUserBo`，过滤存在字段的 `formPages` 写入 `formPageList` 并默认全部展开（`activeNames`）；有动态表单时以只读模式渲染 `edit-form-answer`，否则回退展示旧版退会信息；非 0 时警告提示 `res.errmsg`。 （证据：`src/views/member/audit/auditDepartApply.vue#L30-L66`, `src/views/member/audit/auditDepartApply.vue#L161-L185`）

## 四、用户核心交互流

### 导出并下载退会申请表 Word 文档（`download_depart_apply_word`）
- **触发入口**：`下载申请表` / `@click="downloadDepartApplyWord"`（`src/views/member/audit/auditDepartApply.vue#L20-L27`）
- **前置条件**：申请详情返回 `detail.hasDocTemplate` 为真使得按钮可见。；`this.applyId` 非空。
  1. 条件：点击「下载申请表」且 `this.applyId` 非空时 → 执行 `downloadDepartApplyWord()`，携带 `shId` 与 `applyId` 调用 `exportMemberDepartApplyWord` 获取导出文档链接。（`callId`: user__auditDepartApply__c002__exportMemberDepartApplyWord） → 结果：若 `res.errno !== 0` 弹出警告；成功且拿到有效 `url` 后调用 `window.open(url)` 在新标签页下载申请表；无链接时提示「没有可下载的申请表」，异常时提示「导出申请表失败」。 （`src/views/member/audit/auditDepartApply.vue#L192-L207`）

### 打开审批流程弹窗提交退会审核（`open_process_audit_dialog`）
- **触发入口**：`审 核` / `@click="processAudit" / @processFormFinishSave="processFormFinishSave"`（`src/views/member/audit/auditDepartApply.vue#L103-L107`, `src/views/member/audit/auditDepartApply.vue#L112`）
- **前置条件**：`!onlyLook && processUserBo.processId` 成立（非只读模式且存在待审流程节点）。
  1. 条件：点击底部「审 核」按钮时 → 执行 `processAudit()`，调用共享组件实例方法 `this.$refs.processFormVis.init(this.processUserBo)` 打开通用审批表单弹窗。 → 结果：弹出审批意见与结果提交框（内部调用 `src/api/process.js#auditProcess` 提交审批）。 （`src/views/member/audit/auditDepartApply.vue#L112`, `src/views/member/audit/auditDepartApply.vue#L186-L188`）
  2. 条件：共享审批组件完成提交并触发 `processFormFinishSave` 事件时 → 回调 `processFormFinishSave()` 调用混入的 `returnBack()` 关闭当前标签页并退回上一页。 → 结果：退会审批完成后自动返回上游退会列表页。 （`src/views/member/audit/auditDepartApply.vue#L112`, `src/views/member/audit/auditDepartApply.vue#L189-L191`, `src/common/mixin.js#L423-L426`）

### 关闭标签并返回上一页（`return_previous_page`）
- **触发入口**：`返 回` / `@click="returnBack()"`（`src/views/member/audit/auditDepartApply.vue#L108`）
  1. 条件：点击底部「返 回」按钮时 → 调用 `src/common/mixin.js` 提供的 `returnBack()`，关闭当前 TagView 并执行 `this.$router.go(-1)`。 → 结果：返回进入本页前的上游页面。 （`src/views/member/audit/auditDepartApply.vue#L108`, `src/common/mixin.js#L423-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__auditDepartApply__c001__getMemberDepartApplyDetail` | 初始化/加载 | `GET /admin/memberDepartApply/detail` | `aa410a6465fa4ba5dbba26affeb44e8f33bb8962f3dbcb6e49b28c81aa9e3720` | - | `src/views/member/audit/auditDepartApply.vue#L175-L178` |
| `user__auditDepartApply__c002__exportMemberDepartApplyWord` | 下载申请表 | `GET /admin/memberDepartApply/exportWord` | `571774cb9aaa27894443ce29076843a6b1e5dbdb1a02d8af21eeac7f52d57639` | if (!this.applyId) return; | `src/views/member/audit/auditDepartApply.vue#L195-L198` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `user__auditDepartApply__c001__getMemberDepartApplyDetail` | `data.processUserBo` | `processUserBo` | 是 | - | `src/views/member/audit/auditDepartApply.vue#L182` |
| `user__auditDepartApply__c001__getMemberDepartApplyDetail` | `data.formPages` | `formPages` | 是 | - | `src/views/member/audit/auditDepartApply.vue#L183` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__editFormAnswer__editFormAnswer`（`src/components/xhyForm/editFormAnswer/editFormAnswer.vue`，确定性：`conditional`）
  - `comp__components__util__fixedBottomBtn`（`src/components/util/fixedBottomBtn.vue`，确定性：`confirmed`）
  - `comp__components__declaration__processFormVis`（`src/components/declaration/processFormVis.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `window_open` → `url`（参数：无，`src/views/member/audit/auditDepartApply.vue#L202`）

## 七、副作用与异常边界

- **[file_export]** `GET /admin/memberDepartApply/exportWord`：请求后端生成退会申请表 Word 下载地址并通过 `window.open(url)` 打开下载。（`src/views/member/audit/auditDepartApply.vue#L195-L202`）
- **[shared_component_open]** `comp__components__declaration__processFormVis`：点击「审 核」时打开通用流程审批弹窗执行退会审批提交。（`src/views/member/audit/auditDepartApply.vue#L112`, `src/views/member/audit/auditDepartApply.vue#L186-L188`）
- **[route_navigation]** `router.go(-1)`：点击「返 回」或审批完成回调 `processFormFinishSave` 后关闭标签并返回上一页。（`src/views/member/audit/auditDepartApply.vue#L108`, `src/views/member/audit/auditDepartApply.vue#L189-L191`, `src/common/mixin.js#L423-L426`）

- **边界/异常**：未传 `id`（`this.applyId` 为空）时点击「下载申请表」 → `downloadDepartApplyWord` 在入口处直接 `return`，不发起接口请求。（`src/views/member/audit/auditDepartApply.vue#L193`）
- **边界/异常**：导出接口返回空链接或网络异常 → `!url` 时弹出警告「没有可下载的申请表」；请求抛错被 `catch` 捕获后弹出错误提示「导出申请表失败」。（`src/views/member/audit/auditDepartApply.vue#L199-L206`）
- **边界/异常**：历史退会申请不含动态表单字段（`formPageList.length === 0`） → 自动降级渲染旧版卡片展示 `departTime`、`note` 及逗号拆分/数组兼容解析出的 `attachList`（图片支持缩略预览，非图片提供新窗口外链下载）。（`src/views/member/audit/auditDepartApply.vue#L66-L99`, `src/views/member/audit/auditDepartApply.vue#L150-L159`）

## 八、待核实项与不确定性

- 无显式不确定项。
