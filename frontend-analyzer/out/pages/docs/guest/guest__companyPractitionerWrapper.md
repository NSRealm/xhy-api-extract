# `/guest/companyPractitionerWrapper` — 用户管理 > 单位从业人员

- **`pageId`**：`guest__companyPractitionerWrapper` · **菜单域**：`guest` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/guest/company/companyPractitionerWrapper.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L1742-L1749`

## 一、页面概览

「单位从业人员」页（/guest/companyPractitionerWrapper）位于「用户管理 -> 单位从业人员」，是单位维度从业人员列表的薄壳容器：顶部只显示「单位名称：<query.companyName>」与「返回单位列表」按钮，主体无条件内嵌共享组件 practitioner-list（:subject-type="1"、:prop-company-id="companyId"）承担全部列表与审核交互。左侧菜单显隐由后端 res.path 动态重算，本路由不在免登录白名单内、须登录访问，且无 meta.adminPerm 级别拦截，登录后可通过 URL 直达。本页自身 0 条接口契约，从业人员请求全部由内嵌组件发起：组件内登记 12 个接口调用点，首屏 created 只串行实际发起 2 个请求（从业类型列表 GET /admin/practitionerType/typeList、从业人员分页列表 POST /admin/practitioner/userList；getPracticeCompanyList 仅在 subjectType=2 的从业机构形态才走），其余调用点由审核、批量审核、移除、注销登记、导出、二维码刷新等列表交互触发；页面自身唯一的跨页流转是「返回单位列表」push 回 guest__companyList。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「用户管理 -> 单位从业人员」进入 /guest/companyPractitionerWrapper；另一入口是 guest__companyList 行内「从业人员」按钮（v-if="isShowPractitioner()"，点击 goPractitionerList(row)）携带 companyId、companyName query 跳转；已登录管理员也可直接在地址栏访问。
- **URL 参数**：companyId=单位 ID（源自 this.$route.query.companyId，仅透传给内嵌 practitioner-list 的 prop-company-id 作为过滤条件，本页不展示）；companyName=单位名称（源自 this.$route.query.companyName，仅用于顶部「单位名称：」文案展示）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/guest/companyPractitionerWrapper`） · 静态隐藏：`False`
- 本路由是 asyncRouterMap 中 /guest（meta.title「用户管理」）的子路由（meta.title「单位从业人员」），未设置静态 hidden、无 meta.adminPerm，也不在 permission.js 硬编码隐藏名单内
- 运行时左侧菜单显隐由 permission.js 第 42–44 行动态重算：child.meta.hidden = child.meta.adminPerm ? ... : !checkPathExistence(role, '/guest', '/guest/companyPractitionerWrapper')——后端角色路径返回该路径时左侧菜单显示，未返回时隐藏；只影响左侧导航渲染，不改变路由注册结果

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录 whiteList（'/printf'、'/certAutoForNode'、'/member-view-iframe'、'/audit-user-iframe'、'/subFormList'）内；beforeEach 在 !getShId() || !getAdminId() || !getAuthorization() 时统一重定向 /login
- 登录后 ChamberDetail 成功即 router.addRoutes 全量注册动态路由，beforeEach 仅用 to.matched 逐层查找 meta.adminPerm 做管理员级别拦截；本路由无 adminPerm，故不做级别重定向，也不依据后端菜单路径阻断 URL 直达（菜单路径只影响第一层左侧菜单显隐）

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部单位名称文案无条件渲染：<span>单位名称：{{companyName}}</span>，取值直接来自 created 中解构的 this.$route.query.companyName
- 「返回单位列表」按钮为 primary plain 样式，无 v-if / v-perm 守卫，登录后可点
- 内嵌 practitioner-list 无条件渲染（无 v-if），但 :subject-type="1" 固定为「从业人员」形态、:prop-company-id="companyId" 决定其内部按该单位过滤；query 缺失时本页 companyId 为 undefined，传给 prop 后 propCompanyId 回落为 prop 默认空串 ''，内嵌组件 if (this.propCompanyId) 不成立，不会覆盖自身 companyId

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 中解构 let {companyId, companyName} = this.$route.query，并分别写入 this.companyId 与 this.companyName；本页无任何直接 API 调用。；结果：顶部「单位名称：<companyName>」完成渲染，:prop-company-id 拿到 companyId 并透传给内嵌 practitioner-list。 （证据：`src/views/guest/company/companyPractitionerWrapper.vue#L28-L39`, `src/views/guest/company/companyPractitionerWrapper.vue#L14`）

## 四、用户核心交互流

### 返回单位列表（`flow_return_to_company_list`）
- **触发入口**：`顶部「返回单位列表」按钮` / `@click="returnToCompanyList"`（`src/views/guest/company/companyPractitionerWrapper.vue#L9`）
- **前置条件**：无按钮级守卫条件，登录后即可点击
  1. 条件：无条件 → returnToCompanyList() 执行 this.$router.push({path: '/guest/companyList'})，不携带 query 参数。 → 结果：离开单位从业人员页进入单位列表页；单位列表的筛选条件与页码随后由 pageStateMixin 缓存回填，但本次跳转本身不传参。 （`src/views/guest/company/companyPractitionerWrapper.vue#L43-L47`, `src/views/guest/company/companyPractitionerWrapper.vue#L9`）


## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__views__guest__practitioner__practitionerList`（`src/views/guest/practitioner/practitionerList.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `guest__companyList`（参数：无，`src/views/guest/company/companyPractitionerWrapper.vue#L44-L46`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__views__guest__practitioner__practitionerList`：页面主体无条件挂载视图内共享组件 practitioner-list（tagName practitioner-list，:subject-type="1"、:prop-company-id="companyId"）：该组件 created 中先读 this.propCompanyId 覆盖 companyId，再 await getTypeList()（GET /admin/practitionerType/typeList），subjectType === 1 时执行 setMoreSearchList()（仅初始化搜索配置、不发请求），最后 await getListRequest()——本页 subjectType=1 走 getPractitionerList（POST /admin/practitioner/userList），不会走 getPracticeCompanyList；组件登记的 12 个接口调用点中，created 只实际发起上述 2 个，其余由审核、批量审核、移除、注销登记、导出、二维码刷新等交互触发。（`src/views/guest/company/companyPractitionerWrapper.vue#L14`, `src/views/guest/practitioner/practitionerList.vue#L295-L306`, `src/views/guest/practitioner/practitionerList.vue#L360-L379`, `src/views/guest/practitioner/practitionerList.vue#L534`）
- **[route_navigation]** `guest__companyList（/guest/companyList）`：「返回单位列表」按钮 push /guest/companyList，回到单位列表继续维护单位。（`src/views/guest/company/companyPractitionerWrapper.vue#L43-L47`）

- **边界/异常**：直接访问或刷新本路由时 query 中缺少 companyId / companyName → created 解构得到 undefined，顶部「单位名称：」后为空字符串；:prop-company-id 传入 undefined，内嵌 practitioner-list 的 propCompanyId 回落为 prop 默认空串 ''，其 created 中 if (this.propCompanyId) 不成立，不会覆盖其自身 companyId（保持空），列表按未限定单位的条件加载。（`src/views/guest/company/companyPractitionerWrapper.vue#L35-L39`, `src/views/guest/practitioner/practitionerList.vue#L367-L369`, `src/views/guest/practitioner/practitionerList.vue#L301-L305`）
- **边界/异常**：后端菜单未返回 /guest/companyPractitionerWrapper 路径 → 左侧菜单隐藏该入口（meta.hidden 由 checkPathExistence 计算为 true），但路由已注册，已登录管理员用 URL 直达仍可打开本页（菜单显隐不构成 URL 拦截）。（`src/permission.js#L42-L44`, `src/permission.js#L170-L178`）
- **边界/异常**：本页契约中 matchedBackendRouteCount === 0 → 本页自身（companyPractitionerWrapper.vue）不发任何请求，契约登记 0 条接口、backendAuthSummary 为 null；从业人员接口全部由内嵌 practitioner-list 发起，其鉴权沿用全局 Axios 注入的 Bearer Token 与 shId / branchId 签名，不在本页契约范围内。（`src/views/guest/company/companyPractitionerWrapper.vue#L18-L50`, `src/plugins/axios.js#L226-L243`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：本页为薄壳容器，从业人员列表的移除/删除、审核、批量审核、批量导出、评价导出、注销登记、二维码刷新、从业类型查询与人员/机构分页列表查询等 12 个接口调用点全部封装在内嵌 practitioner-list 组件内部，其交互细节（含更多搜索、自定义列、审核弹窗）未在本页入口切片展开，故未在本叙事逐步覆盖。（`src/views/guest/company/companyPractitionerWrapper.vue#L14`, `src/views/guest/practitioner/practitionerList.vue#L360-L379`）
- **[runtime_dependent]**（`refId=None`）：顶部展示的 companyName 完全依赖来源页面跳转时携带的 query，本页不做任何二次查询或兜底（不请求单位详情接口），因此刷新或从收藏直达时可能只看到空单位名。（`src/views/guest/company/companyPractitionerWrapper.vue#L5-L7`, `src/views/guest/company/companyPractitionerWrapper.vue#L35-L39`）
