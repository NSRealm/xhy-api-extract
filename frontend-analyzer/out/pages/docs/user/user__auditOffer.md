# `/user/auditOffer` — 会员管理 > 任职申请详细

- **`pageId`**：`user__auditOffer` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/member/memberOffer/auditOffer.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1297-L1305`

## 一、页面概览

该页面为「会员管理 / 任职申请详细」审核与查看页（`/user/auditOffer`），静态路由配置 `meta.hidden: true` 且左侧菜单受后端 `res.path` 控制，但路由守卫 `beforeEach` 不按 `res.path` 拦截 URL 直达，已登录管理员可携带 `id` 直接访问。首屏按 `query.id` 调用 `GET /admin/memberOffer/getApplyAnswers` 拉取任职申请详情与表单答案，随后按返回的 `branchId` 调用 `GET /admin/job/listV2` 加载可选职务列表，并通过共享组件 `comp__components__xhyForm__editFormAnswer__editFormAnswer` 分页折叠展示及按模式编辑答案；页面底部通过 `comp__components__util__fixedBottomBtn` 承接审核与返回按钮，支持点击任职来源唤起 `comp__components__xhyDrawer__memberDrawer` 以及调用 `comp__components__declaration__processFormVis` 执行自定义审批流审核。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 任职申请详细」（`/user/auditOffer`），静态路由标记 `meta.hidden: true`，由任职申请列表等上游页面携带 `id` 与可选 `onlyLook` 跳转进入。
- **URL 参数**：`query.id`：任职申请记录 ID（赋值给 `applyId`，用于请求 `getOfferApplyAnswers` 并传给 `edit-form-answer` 的 `:record-id`）。；`query.onlyLook`：只读查看标记；当 `onlyLook === '1'` 时页面进入只读模式（`this.onlyLook = true`），禁用表单字段编辑并隐藏「审核」按钮。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/auditOffer`） · 静态隐藏：`True`
- 静态路由已设置 `meta.hidden: true`，且在 `getAddRoute` 中按后端返回的 `res.path` 是否包含 `/user/auditOffer` 计算左侧菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部「任职来源」区块仅在 `v-if="applyInfo.companyName"` 时渲染；仅当 `applyInfo.linkId` 存在时附加 `xhy-link-o` 链接样式并允许点击打开会员抽屉。
- 折叠表单区 `el-collapse` 仅在 `v-if="formPages.length"` 时渲染；按 `page.multiAble` 区分多份展示与单份展示，其中多份模式下 `edit-form-answer` 仅在 `v-if="pf && Array.isArray(pf.fields) && pf.fields.length"` 时渲染，单份模式下仅在 `v-if="getPageFirstFields(page).length"` 时渲染；两处均绑定 `:disabled="onlyLook"`。
- 经 `handleForm()` 处理后，若表单页 `item.flag === 24` 且字段 `v.fieldProperty === 'branchId'`，该字段会被强制置为 `disabled = true`，禁止直接修改分会。
- 底部固定按钮栏 `fixed-bottom-btn` 中的「审核」按钮需同时满足 `v-if="!onlyLook"`、`v-if="(auditStatus === 0 || auditStatus === 3) && applyStatus > 0"` 与 `v-if="processUserBo.processId"` 才展示，并附带 `v-prevent-re-click="1000"`；「返 回」按钮始终显示。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：2 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接调用的 2 个后端接口均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 从 `this.$route.query` 解析 `id` 与 `onlyLook`（判断是否严格等于 `'1'`），并执行 `getDetail()`，携带 `applyId` 与 `shId` 调用 `getOfferApplyAnswers` 获取任职申请详情及表单答案。（覆盖 `callId`: user__auditOffer__c001__getOfferApplyAnswers）；结果：解析 `res.applyInfo` 并提取 `branchId`，供后续拉取职务列表与渲染状态信息使用。 （证据：`src/views/member/memberOffer/auditOffer.vue#L122-L136`）
2. **[created]** 条件：在 `getOfferApplyAnswers` 返回后（位于 `getDetail()` 内串联执行） → 调用 `getMemberJobList()`，携带 `shId`、`forbidden: false`、`type: 2`、`branchId` 请求 `memberJobList` 拉取该分会下可用职务/等级列表，随后经 `handleForm()` 处理并过滤非空表单页渲染到 `edit-form-answer`（默认展开全部折叠面板），写入 `auditStatus`、`applyStatus` 与 `processUserBo`。（覆盖 `callId`: user__auditOffer__c002__memberJobList）；结果：将职务选项写入 `optionMap.applyJob`，完成多页/单页表单答案展示与底部审核按钮显隐计算。 （证据：`src/views/member/memberOffer/auditOffer.vue#L8-L57`, `src/views/member/memberOffer/auditOffer.vue#L137-L147`, `src/views/member/memberOffer/auditOffer.vue#L184-L193`）

## 四、用户核心交互流

### 点击任职来源打开关联会员详情抽屉（`open_source_member_drawer`）
- **触发入口**：`任职来源单位名称（`{{ applyInfo.companyName }}`）` / `@click="applyInfo.linkId && openMemberCard()"`（`src/views/member/memberOffer/auditOffer.vue#L4-L7`）
- **前置条件**：`applyInfo.companyName` 非空（区块可见）且 `applyInfo.linkId` 存在。
  1. 条件：仅在 `applyInfo.linkId` 为真值时 → 执行 `openMemberCard()`，调用 `this.$refs.memberDrawer?.openDrawer({ memberId: this.applyInfo.linkId })` 打开会员详情侧边抽屉。 → 结果：在侧边抽屉中展示关联会员的名片与档案信息。 （`src/views/member/memberOffer/auditOffer.vue#L60`, `src/views/member/memberOffer/auditOffer.vue#L156-L159`）

### 查看或行内编辑任职申请表单答案（`edit_form_answer_inline`）
- **触发入口**：`折叠面板内的动态表单答案组件` / `edit-form-answer (:disabled="onlyLook" :edit-field-api="editFieldApi")`（`src/views/member/memberOffer/auditOffer.vue#L21-L42`, `src/views/member/memberOffer/auditOffer.vue#L112`）
- **前置条件**：处于非只读模式（`!onlyLook`）时允许通过 `edit-form-answer` 修改未禁用字段（`flag === 24` 页中的 `branchId` 字段固定禁用）。
  1. 条件：在 `edit-form-answer` 内部编辑并保存单个字段时 → 由共享组件 `edit-form-answer` 使用父组件注入的 `editFieldApi`（`updateMemberApplyFieldAnswer`）及 `:record-id="applyId"`、`:option-map="optionMap"` 执行字段更新。 → 结果：完成任职申请表单字段的在线查看或单字段修订。 （`src/views/member/memberOffer/auditOffer.vue#L21-L42`, `src/views/member/memberOffer/auditOffer.vue#L70`, `src/views/member/memberOffer/auditOffer.vue#L112`, `src/views/member/memberOffer/auditOffer.vue#L170-L181`）

### 打开自定义审批流弹窗提交任职申请审核（`execute_process_audit`）
- **触发入口**：`审核` / `@click="processAudit()"`（`src/views/member/memberOffer/auditOffer.vue#L49-L54`）
- **前置条件**：非只读模式（`!onlyLook`）。；当前状态满足 `(auditStatus === 0 || auditStatus === 3) && applyStatus > 0` 且存在 `processUserBo.processId`。
  1. 条件：点击底部「审核」按钮时 → 执行 `processAudit()`，调用 `this.$refs['processFormVis'].init(this.processUserBo)` 打开共享审批流表单弹窗。 → 结果：展示审批流节点表单与审核提交界面（弹窗内调用 `auditProcess`）。 （`src/views/member/memberOffer/auditOffer.vue#L52`, `src/views/member/memberOffer/auditOffer.vue#L59`, `src/views/member/memberOffer/auditOffer.vue#L149-L151`）
  2. 条件：审批弹窗保存完成后触发 `@processFormFinishSave` 事件时 → 执行 `processFormFinishSave()`，调用 `mixin.js` 的 `returnBack()` 关闭当前页签并返回上一页。 → 结果：审核完毕自动关闭详情页并回到上游列表。 （`src/views/member/memberOffer/auditOffer.vue#L59`, `src/views/member/memberOffer/auditOffer.vue#L152-L154`, `src/common/mixin.js#L423-L426`）

### 点击返回关闭当前页签并返回上一页（`return_previous_page`）
- **触发入口**：`返 回` / `@click="returnBack()"`（`src/views/member/memberOffer/auditOffer.vue#L55`）
- **前置条件**：按钮位于底部 `fixed-bottom-btn` 中，始终可点击。
  1. 条件：无条件 → 执行 `mixin.js` 提供的 `returnBack()`，调用 `this.$closeTagView()` 与 `this.$router.go(-1)`。 → 结果：关闭当前标签页并返回上一个路由页面。 （`src/views/member/memberOffer/auditOffer.vue#L47-L57`, `src/common/mixin.js#L423-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__auditOffer__c001__getOfferApplyAnswers` | 初始化/加载 | `GET /admin/memberOffer/getApplyAnswers` | `3f660a7242fd3416befad0ee8b10684f46196d68dae6e4720fb01e5fd1c21c83` | - | `src/views/member/memberOffer/auditOffer.vue#L132` |
| `user__auditOffer__c002__memberJobList` | getMemberJobList | `GET /admin/job/listV2` | `ec6caabed992e66bb1d1262d2d2cfcfac9c63ac7b7e62b9587eea1c42727e8c9` | - | `src/views/member/memberOffer/auditOffer.vue#L191` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `user__auditOffer__c002__memberJobList` | `data.list` | `list` | 是 | - | `src/views/member/memberOffer/auditOffer.vue#L192` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__editFormAnswer__editFormAnswer`（`src/components/xhyForm/editFormAnswer/editFormAnswer.vue`，确定性：`conditional`）
  - `comp__components__util__fixedBottomBtn`（`src/components/util/fixedBottomBtn.vue`，确定性：`confirmed`）
  - `comp__components__declaration__processFormVis`（`src/components/declaration/processFormVis.vue`，确定性：`conditional`）
  - `comp__components__xhyDrawer__memberDrawer`（`src/components/xhyDrawer/memberDrawer.vue`，确定性：`confirmed`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyDrawer__memberDrawer`：点击任职来源单位名称时调用 `memberDrawer.openDrawer({ memberId: applyInfo.linkId })` 展示关联会员档案。（`src/views/member/memberOffer/auditOffer.vue#L60`, `src/views/member/memberOffer/auditOffer.vue#L156-L159`）
- **[shared_component_open]** `comp__components__declaration__processFormVis`：点击「审核」按钮时调用 `processFormVis.init(processUserBo)` 打开审批流审核弹窗。（`src/views/member/memberOffer/auditOffer.vue#L59`, `src/views/member/memberOffer/auditOffer.vue#L149-L151`）

- **边界/异常**：URL 未携带 `query.id` 或 `getOfferApplyAnswers` 返回结构中无 `applyInfo` / `form` → `getDetail()` 未校验 `applyId` 或响应 `errno` 即继续向下赋值并调用 `getMemberJobList()`，若无字段则 `formPages` 为空数组，折叠面板不渲染。（`src/views/member/memberOffer/auditOffer.vue#L123-L147`）
- **边界/异常**：`query.onlyLook` 为非 `'1'` 值（例如 `true` 或 `'true'`） → 因代码严格判断 `onlyLook === '1'`，其他真值字符串不会被识别为只读模式。（`src/views/member/memberOffer/auditOffer.vue#L124`）
- **边界/异常**：任职申请属于待审核状态但 `processUserBo.processId` 为空 → 页面底部不渲染「审核」按钮，仅显示「返 回」按钮，无法在本页发起审核。（`src/views/member/memberOffer/auditOffer.vue#L49-L55`）

## 八、待核实项与不确定性

- 无显式不确定项。
