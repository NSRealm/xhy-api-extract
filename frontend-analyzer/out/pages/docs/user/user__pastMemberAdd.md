# `/user/pastMemberAdd` — 会员管理 > 历届会员编辑

- **`pageId`**：`user__pastMemberAdd` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/member/memberList/pastMember/pastMemberAdd.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1542-L1549`

## 一、页面概览

该页面为「会员管理 / 历届会员编辑」新增/编辑表单页（`/user/pastMemberAdd`），左侧菜单显隐受后端 `res.path` 控制，路由直达仅要求已登录态且不按后端菜单路径拦截。进入路由前先通过 `beforeRouteEnter` 拉取行业分类列表（`GET /admin/classification/getList`），初始化阶段并行加载国际区号（`GET /admin/region/allAreaMobileCode`）、省市区字典（优先读 Vuex，未命中请求 `GET /admin/region/regionList` 并回填 Vuex）、会员级职务列表（`GET /admin/job/listV2`），若携带 `query.id` 则进入编辑模式拉取历届会员详情（`GET /admin/chamberSession/sessionDetail`）；支持按个人/单位切换表单区域、校验姓名/届数/国际区号手机号并分别提交更新（`POST /admin/chamberSession/updateSession`）或新增（`POST /admin/chamberSession/addSession`）。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 历届会员编辑」（`/user/pastMemberAdd`），通常由历届会员列表页（`/user/pastMember`）点击「添加」或行「编辑」跳转进入；当后端 `res.path` 包含该路径时也可在左侧导航栏展示。
- **URL 参数**：`query.id`：可选，历届会员记录 ID（`memberSessionId`，赋值给 `userId`）。传入时进入编辑模式并拉取详情，未传时进入新增模式。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/pastMemberAdd`） · 静态隐藏：`False`
- 静态路由未设置 `meta.hidden`，由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/user/pastMemberAdd` 动态控制左侧导航菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 「会员类型」下拉选择框在 `:disabled="!!userId || !$isMixedMemberType()"` 成立时禁用（编辑模式或非混合会员类型协会不可切换）；选项分别受 `v-if="$allowMemberType(1)"`（个人）与 `v-if="$allowMemberType(2)"`（单位）控制。
- 「单位信息」与「代表人信息」折叠面板仅在 `v-show="memberType === 2"` 时展示；「个人信息」折叠面板仅在 `v-show="memberType === 1"` 时展示（其内 `<el-tabs>` 受 `v-if="memberType === 1"` 控制），外层容器依据 `memberType === 2 ? 'column' : 'column-reverse'` 调整显示顺序。
- 底部固定操作栏（「保 存」「返 回」）仅在 `v-if="activeName !== 'employee' && activeName !== 'five'"` 时渲染，宽度随 Vuex `navHidden` 动态适配；「保 存」按钮受 `:loading="loading"` 防止重复提交。
- 拉取会员级职务列表 `getMemberJobList` 时按 `this.$independentBranch ? (this.branchId || 0) : 0` 控制分会口径（非独立运营分会代管模式固定传 `branchId=0` 取总会等级）。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：7 · 观测鉴权级别：`allowlist`, `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 7 个后端接口均位于 `xhy-api` 服务：其中省市区及国际区号查询接口（`/admin/region/regionList`、`/admin/region/allAreaMobileCode`）在后端允许匿名白名单访问（`allowlist`），其余 5 个历届会员/职务/分类接口均经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；所有请求由全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[beforeRouteEnter]** 条件：无条件 → 在组件实例创建前，调用 `classificationList`（`shId`、`page=1`、`size=0`、`type=8`）拉取行业分类标签列表，返回后在 `next(vm => vm.getIndustryList(res))` 回调中写入 `industryList`。（覆盖 `callId`: user__pastMemberAdd__c001__classificationList）；结果：完成行业标签字典初始化并放行进入页面。 （证据：`src/views/member/memberList/pastMember/pastMemberAdd.vue#L414-L427`, `src/views/member/memberList/pastMember/pastMemberAdd.vue#L540-L543`）
2. **[created]** 条件：无条件 → 执行 `getAreaPhone()` 调用 `getPhoneArea` 拉取国际手机区号配置列表，并读取 `query.id` 赋值 `userId`、读取 `localStorage.showType` 覆盖默认 `user.showType`（新增模式下先按 `$fixedMemberType() || 2` 确定默认 `memberType`）。（覆盖 `callId`: user__pastMemberAdd__c007__getPhoneArea）；结果：更新 `phoneOptions` 国际区号下拉选项并完成新增/编辑基础模式初始化。 （证据：`src/views/member/memberList/pastMember/pastMemberAdd.vue#L429-L447`, `src/views/member/memberList/pastMember/pastMemberAdd.vue#L697-L702`）
3. **[created]** 条件：仅在 `this.$store.state.regionList.length === 0` 时发起网络请求（已缓存时直接深拷贝 Vuex 数据） → 执行 `getRegionList()`，若 Vuex `state.regionList` 为空则调用 `regionList({})` 拉取省市区树并提交 `commit('regionList', ...)` 缓存至 Vuex，随后解析 `user.nativeCode`。（覆盖 `callId`: user__pastMemberAdd__c002__regionList）；结果：填充本地 `regionData` 与 Vuex 省市区缓存。 （证据：`src/views/member/memberList/pastMember/pastMemberAdd.vue#L448`, `src/views/member/memberList/pastMember/pastMemberAdd.vue#L487-L499`）
4. **[created]** 条件：无条件（编辑模式下获取到详情后还会按详情的 `memberType` 再次调用） → 执行 `getMemberJobList()`，携带 `shId`、`jobLevel=0`、`branchId`（受 `$independentBranch` 控制）及当前 `memberType` 调用 `memberJobList` 拉取可用会员等级列表。（覆盖 `callId`: user__pastMemberAdd__c003__memberJobList）；结果：更新会员级职务列表 `options`。 （证据：`src/views/member/memberList/pastMember/pastMemberAdd.vue#L449`, `src/views/member/memberList/pastMember/pastMemberAdd.vue#L546-L565`）
5. **[created]** 条件：仅在 `this.userId`（`query.id`）存在时 → 执行 `requestDetail()` 调用 `sessionDetail`（`shId`、`memberSessionId: this.userId`）拉取该历届会员详情，并按返回详情中的 `memberType` 重新调用 `getMemberJobList()`。（覆盖 `callId`: user__pastMemberAdd__c004__sessionDetail, user__pastMemberAdd__c003__memberJobList）；结果：回填 `user` 表单字段、`memberSessionExpandFieldValue`、`memberType` 并拆分手机号国际区号（含 `-` 直接拆分，否则 8 位默认 `+852`、11 位默认中国 `''`）。 （证据：`src/views/member/memberList/pastMember/pastMemberAdd.vue#L434-L436`, `src/views/member/memberList/pastMember/pastMemberAdd.vue#L568-L595`）

## 四、用户核心交互流

### 新增模式下切换个人/单位会员类型（`switch_member_type`）
- **触发入口**：`会员类型下拉选择框` / `@change="changeMemberType"`（`src/views/member/memberList/pastMember/pastMemberAdd.vue#L11-L15`）
- **前置条件**：仅在新增模式（`!userId`）且协会支持混合会员类型（`$isMixedMemberType()` 为真）时可切换。
  1. 条件：仅在 `!this.userId` 成立时 → 执行 `changeMemberType()`，重新调用 `getMemberJobList()` 按新 `memberType` 拉取对应会员等级列表，并同步更新 `user.showType` 及对应信息面板激活状态。（`callId`: user__pastMemberAdd__c003__memberJobList） → 结果：页面在「个人」与「单位+代表人」表单区域间切换，并更新可选等级列表 `options`。 （`src/views/member/memberList/pastMember/pastMemberAdd.vue#L472-L484`, `src/views/member/memberList/pastMember/pastMemberAdd.vue#L546-L565`）

### 校验并保存（新增或修改）历届会员信息（`save_past_member_session`）
- **触发入口**：`保 存` / `@click="save()"`（`src/views/member/memberList/pastMember/pastMemberAdd.vue#L132`）
- **前置条件**：必填校验：姓名 `user.username`、届数 `user.sessionNum`（仅允许数字）、手机号 `user.mobile`（输入时自动剔除非数字字符且长度须严格匹配当前所选区号 `option.len`）及会员类型 `memberType` 均已正确填写。
  1. 条件：全部前端校验通过后；若 `phoneArea !== ''` 则将区号以 `phoneArea + '-' + mobile` 拼接至 `user.mobile` → 按 `this.userId` 是否存在分流：编辑模式调用 `updateUser()` 向 `updateSession` 提交 JSON 字符串；新增模式调用 `addUser()` 向 `addSession` 提交 JSON 字符串。（`callId`: user__pastMemberAdd__c005__updateSession, user__pastMemberAdd__c006__addSession） → 结果：提交期间置 `loading = true`；失败（`errno !== 0`）时弹出 `res.errmsg` 警告；成功时弹出确认框询问是否返回上一页（用户确认后调用 `mixin.returnBack()` 关闭页签并后退）。 （`src/views/member/memberList/pastMember/pastMemberAdd.vue#L597-L689`）
  2. 条件：仅在编辑模式（`this.userId` 存在）且 `updateSession` 返回 `res.errno === 0` 时 → 重新执行 `requestDetail()` 拉取最新历届会员详情并刷新会员等级列表。（`callId`: user__pastMemberAdd__c004__sessionDetail, user__pastMemberAdd__c003__memberJobList） → 结果：表单数据与后端持久化状态保持同步。 （`src/views/member/memberList/pastMember/pastMemberAdd.vue#L658`, `src/views/member/memberList/pastMember/pastMemberAdd.vue#L568-L595`）

### 取消并返回上一页（`return_to_previous_page`）
- **触发入口**：`返 回` / `@click="returnBack()"`（`src/views/member/memberList/pastMember/pastMemberAdd.vue#L133`）
  1. 条件：无条件 → 调用 `src/common/mixin.js` 提供的 `returnBack()`，关闭当前页签并执行 `$router.go(-1)` 返回上一路由。 → 结果：关闭历届会员编辑页签并退回历届会员列表页。 （`src/views/member/memberList/pastMember/pastMemberAdd.vue#L133`, `src/common/mixin.js#L423-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__pastMemberAdd__c001__classificationList` | 初始化 | `GET /admin/classification/getList` | `965f01305ce57eca1eed12ea263c3adaeace41e3e5ee142ae1e3a17804b2c62b` | - | `src/views/member/memberList/pastMember/pastMemberAdd.vue#L422` |
| `user__pastMemberAdd__c002__regionList` | getRegionList | `GET /admin/region/regionList` | `c5a9e598ea4806caf3c3079800e3f3aa12b79326d4ef7f052db3dd00c3519d39` | else of if (this.$store.state.regionList.length) | `src/views/member/memberList/pastMember/pastMemberAdd.vue#L491` |
| `user__pastMemberAdd__c003__memberJobList` | getMemberJobList | `GET /admin/job/listV2` | `ec6caabed992e66bb1d1262d2d2cfcfac9c63ac7b7e62b9587eea1c42727e8c9` | - | `src/views/member/memberList/pastMember/pastMemberAdd.vue#L548-L555` |
| `user__pastMemberAdd__c004__sessionDetail` | requestDetail | `GET /admin/chamberSession/sessionDetail` | `62bebef6d7453f3ac2fed8beb54f4bd8bb3751009fa5ed8fcede9e2bbe3f2434` | - | `src/views/member/memberList/pastMember/pastMemberAdd.vue#L571` |
| `user__pastMemberAdd__c005__updateSession` | updateUser | `POST /admin/chamberSession/updateSession` | `6eb95f5502337737a9d4331366e4ec4f0d211ebfe3e3c2ff08b9cde88b74da05` | - | `src/views/member/memberList/pastMember/pastMemberAdd.vue#L654` |
| `user__pastMemberAdd__c006__addSession` | addUser | `POST /admin/chamberSession/addSession` | `dc538051ef839a99e259e3422dd18d99cd559e406455f0cc8a901582c95d65a5` | - | `src/views/member/memberList/pastMember/pastMemberAdd.vue#L673` |
| `user__pastMemberAdd__c007__getPhoneArea` | getAreaPhone | `GET /admin/region/allAreaMobileCode` | `1f61a3cfba57530c3601b3cafa30fc041f90e5729348bb61d6bfcbe49c2d67ed` | - | `src/views/member/memberList/pastMember/pastMemberAdd.vue#L698` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `user__pastMemberAdd__c003__memberJobList` | `data.list` | `list` | 是 | - | `src/views/member/memberList/pastMember/pastMemberAdd.vue#L558` |
| `user__pastMemberAdd__c003__memberJobList` | `data.list` | `list` | 是 | - | `src/views/member/memberList/pastMember/pastMemberAdd.vue#L560` |
| `user__pastMemberAdd__c004__sessionDetail` | `data.memberSession` | `memberSession` | 是 | - | `src/views/member/memberList/pastMember/pastMemberAdd.vue#L574` |
| `user__pastMemberAdd__c004__sessionDetail` | `data.memberSessionExpandFieldValue` | `memberSessionExpandFieldValue` | 是 | - | `src/views/member/memberList/pastMember/pastMemberAdd.vue#L579` |
| `user__pastMemberAdd__c004__sessionDetail` | `data.memberSession.memberType` | `memberSession.memberType` | 是 | - | `src/views/member/memberList/pastMember/pastMemberAdd.vue#L580` |

## 六、共享组件与跨页跳转


## 七、副作用与异常边界

- **[vuex_write]** `commit:regionList`：当 Vuex 省市区缓存为空时，拉取 `/admin/region/regionList` 后提交 `regionList` mutation 写入全局缓存。（`src/views/member/memberList/pastMember/pastMemberAdd.vue#L488-L496`）
- **[api_mutation]** `POST /admin/chamberSession/updateSession`：编辑模式下保存修改后的历届会员记录。（`src/views/member/memberList/pastMember/pastMemberAdd.vue#L652-L668`）
- **[api_mutation]** `POST /admin/chamberSession/addSession`：新增模式下创建新的历届会员记录。（`src/views/member/memberList/pastMember/pastMemberAdd.vue#L670-L689`）
- **[route_navigation]** `$router.go(-1)`：点击「返 回」或在保存成功弹窗点击「返回上级」时通过 `mixin.returnBack()` 关闭当前 TagView 并后退一页。（`src/views/member/memberList/pastMember/pastMemberAdd.vue#L133`, `src/views/member/memberList/pastMember/pastMemberAdd.vue#L659-L682`, `src/common/mixin.js#L423-L426`）

- **边界/异常**：选择国际区号（`phoneArea !== ''`）后提交保存，若后端返回非 0 `errno` 失败 → `save()` 直接就地修改了 `this.user.mobile = this.phoneArea + '-' + this.user.mobile` 且未回滚，再次点击保存时会因长度不等于 `option.len` 导致校验失败。（`src/views/member/memberList/pastMember/pastMemberAdd.vue#L636-L642`）
- **边界/异常**：`beforeRouteEnter` 中 `classificationList` 请求网络异常 → `classificationList(params).then(...)` 未附带 `.catch()` 调用 `next()`，若接口抛错会阻塞路由进入。（`src/views/member/memberList/pastMember/pastMemberAdd.vue#L414-L427`）
- **边界/异常**：表单输入框长度限制与未使用字段 → 模板中「会员等级」「单位名称」「姓名」均设置了 `maxlength="11"`；`save()` 中虽组装了 `extendFieldParams`，但实际调用 `updateUser`/`addUser` 时并未传入该扩展字段对象。（`src/views/member/memberList/pastMember/pastMemberAdd.vue#L23`, `src/views/member/memberList/pastMember/pastMemberAdd.vue#L48`, `src/views/member/memberList/pastMember/pastMemberAdd.vue#L62`, `src/views/member/memberList/pastMember/pastMemberAdd.vue#L620-L650`）

## 八、待核实项与不确定性

- 无显式不确定项。
