# `/activitySet/banquetPreview` — 活动管理 > 分配预览

- **`pageId`**：`activitySet__banquetPreview` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/activityList/banquet/banquetPreview.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2006-L2014`

## 一、页面概览

该页面为「活动管理 / 分配预览」宴会排座总览页（`/activitySet/banquetPreview`），静态配置 `meta.hidden: true` 并受后端 `res.path` 控制左侧菜单显隐，路由直达仅要求已登录态且不按 `res.path` 拦截。首屏读取 `query.id`、`query.title` 与 `query.resourceId`，当 `id` 存在时调用 `GET /admin/banquet/tableList`（单次请求 `size=100000`）以卡片网格展示全部宴会席位、贵宾/普通席标识、排满状态及入席名单，并支持确认后调用 `GET /admin/banquet/exportToExcel` 导出排座 Excel 与返回上一页（脚本内另保留跳转 `/activitySet/activityBanquet` 的方法）。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 分配预览」（`/activitySet/banquetPreview`），静态配置 `meta.hidden: true`，通常由活动宴会排座页携带 `id`、`title`、`resourceId` 跳转进入。
- **URL 参数**：`query.id`：活动 ID（写入 `activityId`），存在时才在首屏触发 `getBanquetList` 查询，也作为导出接口的 `activityId` 参数。；`query.title`：活动名称（写入 `activityName`），用于顶部「当前活动」展示。；`query.resourceId`：资源/场次 ID（写入 `resourceId`），透传至 `getBanquetList` 与 `banquetExcel` 接口。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/banquetPreview`） · 静态隐藏：`True`
- 静态路由配置了 `meta.hidden: true`，并由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/activitySet/banquetPreview` 动态决定左侧菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接通过 URL 访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 每张席位卡片标题栏根据 `item.type === 1` 显示浅金色背景（`#ffee9e`）及「贵宾席」文案，其余显示默认背景及「普通席」文案。
- 每张席位卡片根据 `getBanquetNum(item.users) === item.seatNum`（按 `registrationTrue` 加权累计入席人数）显示绿色 `el-tag`「已排满」或黄色 `el-tag`「未排满」。
- 卡片内人员表格悬停姓名列通过 `el-tooltip` 展示单位名称、职务与联系电话。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：2 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 2 个后端接口均归属 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` + `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：仅在 `this.$route.query.id`（`this.activityId`）存在时 → 从 `$route.query` 初始化 `activityName`、`activityId` 与 `resourceId`，随后执行 `getBanquetList()`，携带 `page=1`、`size=100000`、`activityId` 与 `resourceId` 调用 `getBanquetList` 拉取全部席位与入席人员数据。（覆盖 `callId`: activitySet__banquetPreview__c001__getBanquetList）；结果：若 `res.errno === 0`，更新 `list`、`total`（总席数）、`customerNum`（已入席人数）与 `seatNum`（总容纳人数），并在 `$nextTick` 后将 `loading` 置为 `false` 渲染卡片网格。 （证据：`src/views/activity/activityList/banquet/banquetPreview.vue#L130-L157`）

## 四、用户核心交互流

### 确认并导出宴会排座 Excel（`export_banquet_seating_excel`）
- **触发入口**：`导出` / `@click="exportTable()"`（`src/views/activity/activityList/banquet/banquetPreview.vue#L14`）
- **前置条件**：需通过二次确认弹窗「您确定要导出此宴会排座吗？」。
  1. 条件：用户在 `$confirm` 弹窗点击确认后 → 展示全屏 loading，传入 `activityId` 与 `resourceId` 调用 `banquetExcel` 生成排座导出文件。（`callId`: activitySet__banquetPreview__c002__banquetExcel） → 结果：若 `res.errno === 0`，通过 `window.location.href = res.data` 直接下载 Excel；若非 0 则警告提示 `res.errmsg`；无论成功或失败均在 `finally` 中关闭 loading。 （`src/views/activity/activityList/banquet/banquetPreview.vue#L192-L213`）

### 返回上一页（及脚本保留的跳转排座编辑页方法）（`return_or_retained_navigate_to_banquet`）
- **触发入口**：`返 回（及脚本保留方法 preview）` / `@click="returnBack()" / preview()`（`src/views/activity/activityList/banquet/banquetPreview.vue#L15`, `src/views/activity/activityList/banquet/banquetPreview.vue#L177-L190`）
- **前置条件**：`preview()` 为脚本中保留的方法，当前模板未提供直接按钮触发。
  1. 条件：点击顶部「返 回」按钮时 → 执行 `returnBack()`，调用 `this.$closeTagView()` 关闭当前页签并执行 `this.$router.go(-1)` 返回上一页。 → 结果：关闭预览页签并退回上游页面。 （`src/views/activity/activityList/banquet/banquetPreview.vue#L177-L180`）
  2. 条件：若调用脚本保留方法 `preview()` → 调用 `this.$router.push` 携带 `query: { id: this.activityId, title: this.activityName }` 跳转至 `/activitySet/activityBanquet`。 → 结果：跳转至宴会排座管理页。 （`src/views/activity/activityList/banquet/banquetPreview.vue#L182-L190`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__banquetPreview__c001__getBanquetList` | getBanquetList | `GET /admin/banquet/tableList` | `f712fa8e77ad97b891c7157e97486306d9ef3d07b59854cfb1e5ce82afaf5c6e` | - | `src/views/activity/activityList/banquet/banquetPreview.vue#L144` |
| `activitySet__banquetPreview__c002__banquetExcel` | 导出 | `GET /admin/banquet/exportToExcel` | `b62eec5675445b03f2bdec676527b669217f1a0718287dbd727775130865c059` | - | `src/views/activity/activityList/banquet/banquetPreview.vue#L203-L206` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__banquetPreview__c001__getBanquetList` | `data.list` | `list` | 是 | - | `src/views/activity/activityList/banquet/banquetPreview.vue#L147` |
| `activitySet__banquetPreview__c001__getBanquetList` | `data.total` | `total` | 是 | - | `src/views/activity/activityList/banquet/banquetPreview.vue#L149` |
| `activitySet__banquetPreview__c001__getBanquetList` | `data.customerNum` | `customerNum` | 是 | - | `src/views/activity/activityList/banquet/banquetPreview.vue#L150` |
| `activitySet__banquetPreview__c001__getBanquetList` | `data.seatNum` | `seatNum` | 是 | - | `src/views/activity/activityList/banquet/banquetPreview.vue#L151` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/activity/activityList/banquet/banquetPreview.vue#L179`）
  - `push` → `activitySet__activityBanquet`（参数：id, title，`src/views/activity/activityList/banquet/banquetPreview.vue#L183-L189`）

## 七、副作用与异常边界

- **[file_export]** `GET /admin/banquet/exportToExcel`：点击「导出」并确认后请求后端生成排座 Excel，并通过 `window.location.href = res.data` 触发下载。（`src/views/activity/activityList/banquet/banquetPreview.vue#L203-L209`）
- **[route_navigation]** `activitySet__activityBanquet`：点击「返 回」关闭页签并 `$router.go(-1)`；脚本保留的 `preview()` 可跳转至 `/activitySet/activityBanquet`。（`src/views/activity/activityList/banquet/banquetPreview.vue#L177-L190`）

- **边界/异常**：URL 缺少 `query.id` 或 `getBanquetList` 返回非 0 错误码/请求失败 → 当 `activityId` 为空时不会发起请求，当接口返回 `errno !== 0` 时仅提示警告并提前返回，两种情况均未将初始 `loading: true` 置为 `false`，内容区域将持续显示加载遮罩。（`src/views/activity/activityList/banquet/banquetPreview.vue#L19-L20`, `src/views/activity/activityList/banquet/banquetPreview.vue#L111`, `src/views/activity/activityList/banquet/banquetPreview.vue#L135`, `src/views/activity/activityList/banquet/banquetPreview.vue#L145-L155`）
- **边界/异常**：导出确认弹窗中用户点击取消或关闭 → `this.$confirm(...)` 未链式绑定 `.catch()` 处理取消态，仅中止导出流程（可能在控制台产生未捕获 Promise 拒绝）。（`src/views/activity/activityList/banquet/banquetPreview.vue#L193-L212`）

## 八、待核实项与不确定性

- 无显式不确定项。
