# `/user/assessResult` — 会员管理 > 评审结果

- **`pageId`**：`user__assessResult` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`SIMPLE_CRUD`
- **入口组件**：`src/views/member/assess/assessResult.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1406-L1414`

## 一、页面概览

该页面为「会员管理 / 评审结果」只读明细页（`/user/assessResult`），静态路由配置 `meta.hidden: true` 不在左侧导航栏展示，通常由上游诚信评审记录列表携带 `query.recordId` 跳转进入；路由守卫仅校验已登录态，不按 `res.path` 拦截 URL 直达。首屏在存在 `recordId` 时调用 `GET /admin/honesty/assessResults` 拉取本次评审概况（评审时间、参评人数、未评人数）及分页明细列表（会员等级、姓名、单位名称、诚信分、备注），并支持分页浏览与返回上一页。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 评审结果」（`/user/assessResult`），静态配置 `meta.hidden: true` 不在左侧菜单显示，需从上游诚信评审列表携带 `query.recordId` 进入。
- **URL 参数**：`query.recordId`：评审记录 ID（赋值给 `recordId`），用于请求 `GET /admin/honesty/assessResults` 获取对应批次的评审概况和成员诚信分明细。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/assessResult`） · 静态隐藏：`True`
- 静态路由已声明 `meta.hidden: true`，并归属 `asyncRouterMap` 受后端菜单路径 `res.path`（`/user/assessResult`）匹配逻辑控制，因此在左侧导航菜单隐藏。
- 无 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按 `res.path` 拦截 URL 直达，已登录管理员可直接通过 URL 访问。

### 2.3 页内控件门控（`uiElementGuards`）
- 页面内未配置按钮权限指令（`v-perm`）、分支机构或会员类型显隐条件；顶部信息栏、「返 回」按钮、评审结果表格及底部分页器始终渲染。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：1 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 1 个后端接口归属 `xhy-api` 服务，经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；全局 Axios 封装自动注入 `shId` / `branchId` 公共参数并附加 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件读取 `this.$route.query.recordId`；仅在 `this.recordId` 为真值时发起接口请求 → 从路由读取 `recordId`，非空时调用 `getAssessResults()`，携带 `shId`、`recordId`、`page=1`、`size=10` 请求 `GET /admin/honesty/assessResults`。（覆盖 `callId`: user__assessResult__c001__getAssessResults）；结果：若 `res.errno !== 0` 则弹出警告；成功时回填顶部 `assess` 概况字段（`createTime`、`partakeNum`、`noAssessNum`），为 `res.data.list` 计算分页序号 `index` 后更新表格 `list` 与总数 `total`。 （证据：`src/views/member/assess/assessResult.vue#L63-L66`, `src/views/member/assess/assessResult.vue#L73-L96`）

## 四、用户核心交互流

### 翻页或调整每页条数浏览评审结果（`paginate_assess_results`）
- **触发入口**：`底部分页器` / `@current-change="handleCurrentChange" / @size-change="handleSizeChange"`（`src/views/member/assess/assessResult.vue#L24-L27`）
- **前置条件**：已通过路由传入有效 `recordId`。
  1. 条件：切换页码或修改每页显示条数时 → 触发 `handleCurrentChange()` 或 `handleSizeChange()`，使用双向同步后的 `page`、`size` 再次调用 `getAssessResults()` 请求后端分页数据。（`callId`: user__assessResult__c001__getAssessResults） → 结果：刷新表格当前页评审明细、`index` 序号、顶部汇总数据及总条数。 （`src/views/member/assess/assessResult.vue#L73-L96`, `src/views/member/assess/assessResult.vue#L105-L111`）

### 关闭页签并返回上一页（`return_to_parent_page`）
- **触发入口**：`返 回` / `@click="returnParentPage()"`（`src/views/member/assess/assessResult.vue#L10`）
  1. 条件：无条件 → 执行 `returnParentPage()`，先调用 `this.$closeTagView()` 关闭当前顶部页签，再执行 `this.$router.go(-1)` 返回历史上一页。 → 结果：退出当前评审结果页并返回来源页面。 （`src/views/member/assess/assessResult.vue#L113-L116`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__assessResult__c001__getAssessResults` | getAssessResults | `GET /admin/honesty/assessResults` | `a9de2f293ec2ece898cee242c2824ab285f8672068c90c2e97a6bbbfac6a70c6` | - | `src/views/member/assess/assessResult.vue#L80` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `user__assessResult__c001__getAssessResults` | `data.assess` | `assess` | 是 | - | `src/views/member/assess/assessResult.vue#L83` |
| `user__assessResult__c001__getAssessResults` | `data.list` | `list` | 是 | - | `src/views/member/assess/assessResult.vue#L88` |
| `user__assessResult__c001__getAssessResults` | `data.total` | `total` | 是 | - | `src/views/member/assess/assessResult.vue#L94` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `/user/reviewNorm`（参数：无，`src/views/member/assess/assessResult.vue#L100-L102`）
  - `go` → `-1`（参数：无，`src/views/member/assess/assessResult.vue#L115`）

## 七、副作用与异常边界

- **[route_navigation]** `-1`：点击「返 回」时调用 `$closeTagView()` 并执行 `$router.go(-1)` 返回上一路由。（`src/views/member/assess/assessResult.vue#L113-L116`）

- **边界/异常**：直达 URL 缺少 `query.recordId` → `created` 中 `this.recordId && this.getAssessResults()` 短路不发起请求，页面保持空列表且无报错提示。（`src/views/member/assess/assessResult.vue#L63-L66`）
- **边界/异常**：`assess.partakeNum` 或 `assess.noAssessNum` 为数值 `0` → `this.assess[key] = assess[key] || ''` 将假值 `0` 转为空字符串，可能导致统计数值 `0` 显示为空白。（`src/views/member/assess/assessResult.vue#L83-L86`）
- **边界/异常**：在非第 1 页调整每页条数（`handleSizeChange`） → `handleSizeChange()` 未先将 `page` 重置为 `1`，直接以当前页码重新请求可能导致空页或越界页码。（`src/views/member/assess/assessResult.vue#L109-L111`）
- **边界/异常**：脚本中定义了跳转 `/user/reviewNorm` 的 `reviewNorm()` 方法但模板未绑定任何入口 → 当前页面 UI 无按钮可触发 `reviewNorm()` 跳转。（`src/views/member/assess/assessResult.vue#L99-L103`）

## 八、待核实项与不确定性

- 无显式不确定项。
