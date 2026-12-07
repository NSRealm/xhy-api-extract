# `/stat/statActivity` — 统计报表 > 活动标签统计

- **`pageId`**：`stat__statActivity` · **菜单域**：`stat` · **路由类型**：`page` · **复杂度**：`SIMPLE_CRUD`
- **入口组件**：`src/views/stat/statActivity.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L4053-L4060`

## 一、页面概览

「活动标签统计」页（/stat/statActivity）位于「统计报表 -> 活动标签统计」，用卡片网格展示本协会各活动标签及其关联活动数量。左侧菜单显隐由后端下发的菜单路径重算决定，但不限制已登录管理员通过 URL 直达，也没有 meta.adminPerm 级别限制。页面用 <script setup> 写法，顶层直接执行 fetchTagList()，经 /admin/activityTag/list 以写死的 type: 1 取回标签数组填入 tagList；请求失败时本页只在 catch 里 console.error，网络/HTTP 层失败的用户可见提示来自全局 axios 响应拦截器（非 401/556 弹「后台不能连接，请检查网络或联系协会易系统管理员」，401/556 走登录过期处理）。唯一交互是点击标签卡片，navigateToTagPage 通过 that.$router.push 跳到「活动统计」页 /stat/tagActivity 并把标签 id 作为 tagId query 传递。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「统计报表 -> 活动标签统计」进入 /stat/statActivity；已登录管理员也可直接在地址栏访问该路由。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/stat/statActivity`） · 静态隐藏：`False`
- 路由块（asyncRouterMap 中 /stat 的 children）只声明 meta.title: '活动标签统计'，没有静态隐藏标记，也没有配置 meta.adminPerm
- 左侧菜单显隐由 permission.js 的 getAddRoute 按后端 ChamberDetail 返回的角色菜单路径重算 meta.hidden：有 meta.adminPerm 时按管理员级别与自身 hidden 判定，否则执行 !checkPathExistence(role, route[i].path, path)——后端返回 /stat/statActivity 时左侧菜单显示，未返回时隐藏

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 permission.js 的 whiteList（'/printf'、'/certAutoForNode'、'/member-view-iframe'、'/audit-user-iframe'、'/subFormList'）内；缺少 shId / adminId / authorization 任一登录态时由 router.beforeEach 重定向到 /login（客户端路由跳转），因此进入本页必须先登录
- 登录态就绪后动态路由全量 addRoutes 注册，beforeEach 只做两件事：命中 to.matched 里的 meta.adminPerm 且 getCurrentAdminLevel() < adminPerm 时重定向 /dashboard/home，否则放行；本路由没有 adminPerm，所以后端菜单未下发该路径也不会阻断 URL 直接访问（菜单路径只影响左侧菜单显隐）

### 2.3 页内控件门控（`uiElementGuards`）
- 卡片网格按 v-for="tag in tagList" 渲染，每张卡片 :key="tag.id"，显示 tag.tagName（.tag-name）与 tag.activityNum（.tag-badge 角标），无 v-if 守卫
- 页面没有筛选、搜索、分页、刷新按钮，也没有 loading 占位或空态文案：tagList 初始为 []，请求返回前 tag-grid 为空
- type: 1 在请求参数中写死，页面只统计 type=1 的活动标签，不提供类型切换入口
- 卡片固定 width: 220px、height: 55px 并 flex-wrap 换行，标签数量多时只向下延伸、不分页

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：1 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 1 条 xhy-api 后端接口契约（/admin/activityTag/list），经 Spring Security AuthenticationFilter + TokenAuthenticationManager 校验 Bearer Token 身份；本页调用显式传入 shId，全局 Axios 请求拦截器附加 Authorization: Bearer <token> 与 X-CONSOLE-VERSION，http.get 封装在参数缺省时补 shId / branchId 并附加 MD5 计算的 sign 与 signTimeStamp 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（<script setup> 顶层语句，组件初始化 setup 阶段即执行，早于任何显式生命周期钩子） → 顶层 L36 直接调用 fetchTagList()：函数用 getCurrentInstance().proxy 得到的 that 取 that.$getShId()，并以写死的 type: 1 组装 {shId, type} 调用 activityTagList → http.get('/activityTag/list', params) → GET /admin/activityTag/list；await 返回后执行 tagList.value = response.data 整体替换卡片数据。（覆盖 `callId`: stat__statActivity__c001__activityTagList）；结果：tagList 被填充为标签数组，卡片网格按 {tagName, activityNum} 渲染；若请求抛错则进入 catch，只执行 console.error('获取活动标签失败:', error)，本页无 $message 提示、无空态文案，tagList 保持 []、卡片区域空白。网络/HTTP 层失败时全局 axios 响应拦截器会先弹「后台不能连接，请检查网络或联系协会易系统管理员」（401/556 改走 handleSessionExpiration 登录过期流程），该提示不来自本页代码。 （证据：`src/views/stat/statActivity.vue#L36`, `src/views/stat/statActivity.vue#L17-L22`, `src/views/stat/statActivity.vue#L24-L34`, `src/api/activity.js#L104-L107`）

## 四、用户核心交互流

### 点击活动标签卡片查看该标签的活动统计（`flow_open_tag_activity`）
- **触发入口**：`活动标签卡片（{{ tag.tagName }} {{ tag.activityNum }}）` / `@click="navigateToTagPage(tag.id)"`（`src/views/stat/statActivity.vue#L4-L12`）
- **前置条件**：tagList 已成功返回且非空：请求失败或返回空数组时没有任何卡片可点击；卡片由 v-for="tag in tagList" 生成，点击时把当前 tag.id 传入 handler
  1. 条件：无条件 → 点击 .tag-card 触发 navigateToTagPage(tag.id)，函数内执行 that.$router.push({ path: '/stat/tagActivity', query: { tagId } })，把标签 id 作为 tagId query 带过去。 → 结果：路由切换到 /stat/tagActivity?tagId=<tag.id>，由「活动统计」页按该标签展示活动数据；本页不发起任何额外请求。 （`src/views/stat/statActivity.vue#L8`, `src/views/stat/statActivity.vue#L38-L40`, `src/router/index.js#L4062-L4068`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `stat__statActivity__c001__activityTagList` | fetchTagList | `GET /admin/activityTag/list` | `71d32ec50b451a1dcbfca52ba2cf0741a8d0d153d656ceb10e02875cf708062b` | - | `src/views/stat/statActivity.vue#L26-L29` |

## 六、共享组件与跨页跳转


## 七、副作用与异常边界

- **[route_navigation]** `/stat/tagActivity?tagId=<tag.id>（stat__tagActivity）`：每张标签卡片点击后用 that.$router.push 跳到「活动统计」页并携带 tagId query；目标路由 /stat/tagActivity 同样是 asyncRouterMap 子路由，登录态下可直接访问，其菜单显隐同样由后端 res.path 决定。（`src/views/stat/statActivity.vue#L38-L40`, `src/router/index.js#L4062-L4068`）

- **边界/异常**：请求抛错（网络异常或代码异常）进入 catch → 只执行 console.error('获取活动标签失败:', error)，本页不弹 $message、不展示空态提示，用户看到的是完全空白的卡片区域；网络/HTTP 层失败时全局 axios 响应拦截器会先行弹出「后台不能连接，请检查网络或联系协会易系统管理员」（401/556 走登录过期处理）。（`src/views/stat/statActivity.vue#L31-L33`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：接口返回 res.errno !== 0（全局响应拦截只处理 401/556/496，业务错误码照样 resolve） → response.data 可能为 null / undefined，被直接赋给 tagList.value，v-for 无可遍历项，页面同样无提示地空白；前端没有做 errno 判断。（`src/views/stat/statActivity.vue#L26-L30`）
- **边界/异常**：标签条目的 tagName 或 activityNum 字段缺失 → 卡片名称区域与右上角角标渲染为空（无兜底文案），但卡片仍可点击并携带该 tag.id 跳转。（`src/views/stat/statActivity.vue#L10-L11`, `src/views/stat/statActivity.vue#L38-L40`）
- **边界/异常**：navigateToTagPage 传入的 tagId 为 undefined（tag.id 缺失） → query 中 tagId 为 undefined，vue-router 拼接 URL 时会丢弃该键，最终跳到 /stat/tagActivity 而不带标签过滤条件。（`src/views/stat/statActivity.vue#L38-L40`）
- **边界/异常**：标签数量很多 → 卡片网格 flex-wrap 逐行排列且没有分页/虚拟滚动，卡片固定 220px 宽、55px 高，页面会随标签数无限变长。（`src/views/stat/statActivity.vue#L48-L68`）
- **边界/异常**：页面无刷新入口与 keepAlive（route.keepAlive 为 false） → 模板没有任何刷新/重试按钮，也没有定时器；每次重新进入路由都会重新执行 setup 顶层的 fetchTagList()，而停留在页内时数据不会自动更新。（`src/views/stat/statActivity.vue#L36`, `src/router/index.js#L4053-L4060`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：跳转目标 /stat/tagActivity（stat__tagActivity「活动统计」）内部如何用 tagId 查询活动、未带 tagId 时的默认行为，均不在本页切片内；该目标页菜单显隐也由后端 res.path 决定，未下发时左侧菜单不显示但登录态下仍可直接访问。（`src/views/stat/statActivity.vue#L38-L40`, `src/router/index.js#L4062-L4068`）
- **[other]**（`refId=None`）：响应体结构完全依赖后端 /admin/activityTag/list：前端直接取 response.data 当数组用，未校验 errno 与 tagName / activityNum 字段是否存在，也没有分页返回结构处理。（`src/views/stat/statActivity.vue#L26-L30`, `src/api/activity.js#L104-L107`）
