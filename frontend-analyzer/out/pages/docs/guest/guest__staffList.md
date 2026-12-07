# `/guest/staffList` — 用户管理 > 员工列表

- **`pageId`**：`guest__staffList` · **菜单域**：`guest` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/guest/company/staffList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L1735-L1742`

## 一、页面概览

「员工列表」页（/guest/staffList）位于「用户管理 -> 员工列表」，是查询单个单位下员工清单的壳页面：本页自身不发起任何后端调用，只在 created 中从 $route.query 读取 id / companyName / memberId，再把它们作为 props 传给共享组件 company-staff-list，由该组件完成员工分页查询与行内认证/移除/批量认证。页面在左侧菜单的显隐由 permission.js 用后端返回的 res.path 与本地路由 path 比对后重算 meta.hidden 决定，但不限制已登录用户通过 URL 直达，也没有 meta.adminPerm 级别限制。页头（header 作用域插槽）提供「单位名称」「数量」展示，以及「添加员工」（跳 /guest/userUpdate 并带上所属单位）与「返回」（复用 mixin 的 returnBack：关闭当前标签后 $router.go(-1)）两个操作。

## 二、四层权限与入口约束

- **访问入口**：由「单位列表」等上游页面带参跳转进入，例如 companyList.vue 的 goStaffList(row) 执行 $router.push({path: '/guest/staffList', query: {id: row.companyId, memberId, companyName: row.companyName}})（见 src/views/guest/company/companyList.vue 第 389–398 行）；路由声明见 src/router/index.js 第 1735–1742 行，已登录用户也可在地址栏直接带参访问。
- **URL 参数**：id=单位ID（this.$route.query.id，赋给 data.companyId，同时作为 company-staff-list 的 :company-id）；companyName=单位名称（this.$route.query.companyName，赋给 data.companyName，用于页头「单位名称：」展示与组件 props）；memberId=会员ID（this.$route.query.memberId，赋给 data.memberId，作为组件的 :member-id）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/guest/staffList`） · 静态隐藏：`False`
- 该路由 meta 只声明了 title: '员工列表'，既没有 staticHidden 静态隐藏标记，也没有配置 meta.adminPerm，未命中 permission.js 中的任何硬编码隐藏名单
- 左侧菜单显隐由 permission.js 第 42–44 行在动态路由生成阶段按后端数据重算：child.meta.adminPerm 为空时执行 !checkPathExistence(role, route[i].path, path)，后端返回的 res.path 命中 /guest/staffList 时 child.meta.hidden 为 false（菜单显示），未返回时置为 true（菜单隐藏）；该计算只作用于左侧导航

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- permission.js 第 135 行的 whiteList 仅包含 /printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList 五个路径，本路由不在其中；第 158 行对白名单直接 next()，第 160–168 行在缺少 shId/adminId/Authorization 时统一重定向到 /login
- 登录后 loadChamberRoutes 通过 router.addRoutes 把 asyncRouterMap 全量注册（第 117 行），beforeEach 第 170–177 行只按登录态与 to.matched[].meta.adminPerm 拦截 URL 直达；本路由没有 meta.adminPerm，因此不存在管理员级别直达限制，后端菜单路径只影响左侧菜单显隐
- permission.js 第 11 行的 productNot 为空数组，proRouter（第 14–28 行）没有可切割的路由，productId 分支不会对本路由做物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 整页内容随 v-if="companyId" 显隐：共享组件 company-staff-list 仅在 $route.query.id 非空时渲染，缺参时页头「单位名称」「数量」与「添加员工」「返回」按钮同样不出现，页面为空白 div
- 「添加员工」按钮（icon="el-icon-plus"，type="success"）通过 header 作用域插槽拿到组件方法 header.addUnitEmployee() 后调用；同插槽内的页头文案「单位名称：{{companyName}}」「数量：{{header.total}}」中的 total 也由该插槽回传（即子组件分页 total）
- 列「身份」按 identityList && identityList.length 渲染，否则回退显示 jobName || "嘉宾"；未认证行（!scope.row.authStatus）才显示「认证」按钮，selectable(row) 返回 !row.authStatus 决定多选框是否可勾选

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 钩子从 this.$route.query 解构 {id, companyName, memberId}，依次把 memberId、companyId、companyName 写入 data（companyId 取 id）；本页自身不发起任何 HTTP 请求，只是把查询参数落成本地状态供模板使用。；结果：companyId 有值时模板条件 v-if="companyId" 成立，页面主体可渲染。 （证据：`src/views/guest/company/staffList.vue#L38-L43`, `src/views/guest/company/staffList.vue#L30-L36`）
2. **[created]** 条件：仅在 companyId 非空（模板 v-if="companyId"）时 → 渲染共享组件 company-staff-list 并传入 :company-id="companyId"、:member-id="memberId"、:company-name="companyName"；该组件自身的 created 钩子立即调用 getList() → specificCallbookList({shId: this.$getShId(), id: this.companyId, pageNum: this.page, pageSize: this.size})（GET /admin/user/staffList/{id}，首屏 pageNum=1、pageSize=10），并通过 header 作用域插槽把 total 与 addUnitEmployee 回传给本页模板。；结果：表格渲染该单位下的员工分页数据（姓名、单位职务、联系电话、电子邮件、政治面貌、身份、创建时间、状态、备注、操作），页头「数量：{{header.total}}」显示分页返回的总数。 （证据：`src/views/guest/company/staffList.vue#L3-L17`, `src/components/user/companyStaffList.vue#L120-L153`, `src/components/user/companyStaffList.vue#L3`）

## 四、用户核心交互流

### 为该单位添加员工（`flow_add_employee`）
- **触发入口**：`添加员工` / `@click="header.addUnitEmployee()"`（`src/views/guest/company/staffList.vue#L12`）
- **前置条件**：companyId 非空（按钮位于 v-if="companyId" 的 company-staff-list header 插槽内）
  1. 条件：仅在 this.companyId 非空时（addUnitEmployee 内首行 if (!this.companyId) return） → 调用共享组件 company-staff-list 经 header 插槽暴露的 addUnitEmployee()，执行 this.$router.push({path: '/guest/userUpdate', query: {affiliatedCompanyID: this.companyId}})。 → 结果：跳转到个人编辑页（/guest/userUpdate）并以 affiliatedCompanyID 预置所属单位，用于在该单位下新增员工。 （`src/components/user/companyStaffList.vue#L155-L161`）

### 返回来访页面（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack()"`（`src/views/guest/company/staffList.vue#L13`）
- **前置条件**：companyId 非空（按钮位于 v-if="companyId" 的 header 插槽内）；returnBack() 由本页 mixins: [mixin] 注入（src/common/mixin.js 第 422–426 行），本页未覆写
  1. 条件：无条件 → returnBack() 先调用 this.$closeTagView() 关闭当前多标签页视图，再执行 this.$router.go(-1) 回退到上一页。 → 结果：关闭当前标签并回退到进入本页之前的页面（正常链路为「单位列表」）。 （`src/common/mixin.js#L422-L426`, `src/views/guest/company/staffList.vue#L27`）


## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__user__companyStaffList`（`src/components/user/companyStaffList.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__user__companyStaffList`：页面唯一内容主体：company-staff-list 承接员工分页表格、页头插槽（total / addUnitEmployee）、行内编辑/认证/移除、批量认证与分页；其内部接口（specificCallbookList、authCompanyEmployee、deleteCompanyEmployee、batchAuthCompanyEmployee）不计入本页 apiCalls。（`src/views/guest/company/staffList.vue#L3-L17`, `src/components/user/companyStaffList.vue#L130-L153`）
- **[route_navigation]** `/guest/userUpdate`：点「添加员工」由共享组件内部 push 到个人编辑页，query 携带 affiliatedCompanyID=当前单位ID。（`src/components/user/companyStaffList.vue#L155-L161`）
- **[route_navigation]** `$router.go(-1)`：点「返回」先 $closeTagView() 关闭当前标签页，再回退一格历史（上一页）。（`src/common/mixin.js#L422-L426`）

- **边界/异常**：地址栏缺少 id 查询参数（companyId 为空字符串） → company-staff-list 的 v-if="companyId" 不成立，整页只剩空 div：页头「单位名称：」「数量：」与「添加员工」「返回」按钮均不渲染，也没有任何接口调用。（`src/views/guest/company/staffList.vue#L3`, `src/views/guest/company/staffList.vue#L32-L35`）
- **边界/异常**：员工列表接口返回 errno === 401 且 errmsg === '没有数据了' → 不弹错误提示，直接把 res.list / res.total（缺失时回落空数组与 0）写入表格与总数，用于空态兜底；其他非 0 errno 才 $message.warning(res.errmsg) 且不改动列表。但 errno 401 会先被全局 axios 响应拦截器按 needLogoutErrno=[401, 556] 判为登录过期并触发 handleSessionExpiration（提示「登录过期，请重新登录！」、清会话、1 秒后跳 /login），因此这段空态兜底后实际会强制登出，页面不会稳定停在空表格。（`src/components/user/companyStaffList.vue#L138-L152`, `src/plugins/axios.js#L78`, `src/plugins/axios.js#L172-L174`, `src/plugins/axios.js#L104-L127`）
- **边界/异常**：company-staff-list 的 getList 在 companyId 为空时被触发（如分页或搜索事件） → getList 首行 if (!this.companyId) return 直接返回，不会请求 /admin/user/staffList/{id}。（`src/components/user/companyStaffList.vue#L130-L131`）
- **边界/异常**：「返回」时浏览器/标签页没有可回退的历史记录 → $closeTagView() 仍会关闭当前标签视图，但 $router.go(-1) 在无历史时不会离开当前路由，页面停留在员工列表。（`src/common/mixin.js#L422-L426`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：员工表格的行内操作（编辑 editUnitEmployee、认证 authEmployee、移除 removeEmployee、批量认证 batchAuth）、分页 getList/_search 以及会员/用户抽屉都封装在共享组件 company-staff-list 内（内部 4 个接口：specificCallbookList、authCompanyEmployee、deleteCompanyEmployee、batchAuthCompanyEmployee），不属于本页 apiCalls，其交互细节未在入口切片展开。（`src/views/guest/company/staffList.vue#L3-L17`, `src/components/user/companyStaffList.vue#L155-L232`）
- **[runtime_dependent]**（`refId=None`）：页头「数量：{{header.total}}」取自子组件分页的 total，仅在 getList 成功后被赋值（初始为 0）；接口异常且不满足空态兜底条件时维持 0，与后端实际员工数可能不一致。（`src/views/guest/company/staffList.vue#L8`, `src/components/user/companyStaffList.vue#L106-L108`, `src/components/user/companyStaffList.vue#L149-L151`）
