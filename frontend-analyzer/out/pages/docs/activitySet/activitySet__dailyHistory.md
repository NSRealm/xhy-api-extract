# `/activitySet/dailyHistory` — 活动管理 > 个人历史得分

- **`pageId`**：`activitySet__dailyHistory` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`SIMPLE_CRUD`
- **入口组件**：`src/views/activity/dailyQuestion/dailyHistory.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2404-L2411`

## 一、页面概览

该页面为「活动管理 / 个人历史得分」列表页（`/activitySet/dailyHistory`），左侧菜单显隐受后端 `res.path` 控制，路由直达仅要求登录态且不按 `res.path` 拦截。首屏通过 `pageStateMixin` 恢复分页状态并读取路由 query 参数 `id`（考试/答题活动 ID）与 `userId`（用户 ID），调用 `GET /admin/dailyAnswer/userAnswerRecord` 展示该用户的历史答题时间、当日得分与准确率，支持分页触发与点击「返回」退回上一页；脚本内另保留未绑定模板入口的 `goHistoryScore` 自跳转方法（指向 `/activitySet/dailyHistory`）。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 个人历史得分」（`/activitySet/dailyHistory`），当后端菜单 `res.path` 包含 `/activitySet/dailyHistory` 时可在左侧导航展示，通常由每日答题用户排名页携带 `?id=<答题活动ID>&userId=<用户ID>` 跳转进入。
- **URL 参数**：`query.id`：每日答题活动/考试 ID，作为 `examinationId` 传入 `userAnswerRecord` 接口。；`query.userId`：目标用户 ID，传入 `userAnswerRecord` 查询个人历史得分记录。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/dailyHistory`） · 静态隐藏：`False`
- 静态路由未设置 `meta.hidden`，由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/activitySet/dailyHistory` 动态决定左侧菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 页面内无按钮权限指令、功能开关或条件渲染门禁，所有已进入页面的管理员均可查看列表与点击「返回」。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：1 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 1 个后端接口位于 `xhy-api` 服务，经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件（由局部混入 `pageStateMixin` 的 `created` 先执行） → 以 `this.$route.fullPath` 为键，从 Vuex `state.pageCommonState` 恢复已缓存的页面字段状态。；结果：若此前离开本路由时写入过 `page`、`size` 缓存，则自动回填到当前组件实例。 （证据：`src/views/activity/dailyQuestion/dailyHistory.vue#L36`, `src/common/pageStateMixin.js#L10-L20`）
2. **[created]** 条件：无条件 → 设置 `needSetDataKeyMixin = ['page', 'size']`，读取 `this.$route.query.id` 与 `userId`，随后调用 `getList()` 携带 `shId`、`examinationId`、`userId` 及硬编码的 `page: 1, size: 10` 请求 `userAnswerRecord`。（覆盖 `callId`: activitySet__dailyHistory__c001__userAnswerRecord）；结果：当 `res.errno === 0` 时，为每条答题记录计算展示序号 `(this.page - 1) * this.size + index + 1`，更新 `list` 与 `total`；否则弹出 warning 提示。 （证据：`src/views/activity/dailyQuestion/dailyHistory.vue#L48-L75`）

## 四、用户核心交互流

### 分页触发查询个人历史得分（`paginate_daily_history`）
- **触发入口**：`底部分页器` / `@current-change="getList" / @size-change="refreshList"`（`src/views/activity/dailyQuestion/dailyHistory.vue#L23-L25`）
  1. 条件：翻页（`getList`）或调整每页条数（`refreshList` 先将 `page` 重置为 1）时 → 调用 `getList()` 发起 `userAnswerRecord` 请求（注：请求参数中硬编码了 `page: 1, size: 10`）。（`callId`: activitySet__dailyHistory__c001__userAnswerRecord） → 结果：重新计算列表序号并更新 `list` 与 `total`。 （`src/views/activity/dailyQuestion/dailyHistory.vue#L56-L79`）

### 点击返回退回上一页（`return_parent_page`）
- **触发入口**：`返回` / `@click="returnParentPage"`（`src/views/activity/dailyQuestion/dailyHistory.vue#L8`）
  1. 条件：无条件 → 执行 `returnParentPage()`，调用 `this.$closeTagView()` 关闭页签并执行 `this.$router.go(-1)`；页面销毁时 `pageStateMixin` 的 `beforeDestroy` 同步提交 `PAGE_COMMON_STATE` 缓存 `page` 与 `size`。 → 结果：缓存分页状态并退回来源页面。 （`src/views/activity/dailyQuestion/dailyHistory.vue#L80-L83`, `src/common/pageStateMixin.js#L22-L39`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__dailyHistory__c001__userAnswerRecord` | 初始化/加载 | `GET /admin/dailyAnswer/userAnswerRecord` | `00cf5c682e7c8e4ad7f2ace224a69e121f37c867b436c8f61cc6a0ef79c82c9b` | - | `src/views/activity/dailyQuestion/dailyHistory.vue#L64` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__dailyHistory__c001__userAnswerRecord` | `data.list` | `list` | 是 | - | `src/views/activity/dailyQuestion/dailyHistory.vue#L68` |
| `activitySet__dailyHistory__c001__userAnswerRecord` | `data.total` | `total` | 是 | - | `src/views/activity/dailyQuestion/dailyHistory.vue#L72` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/activity/dailyQuestion/dailyHistory.vue#L82`）
  - `push` → `activitySet__dailyHistory`（参数：id, userId，`src/views/activity/dailyQuestion/dailyHistory.vue#L85-L91`）

## 七、副作用与异常边界

- **[route_navigation]** `router.go(-1)`：点击「返回」关闭当前 TagView 并后退一级路由。（`src/views/activity/dailyQuestion/dailyHistory.vue#L80-L83`）
- **[route_navigation]** `activitySet__dailyHistory`：脚本保留了 `goHistoryScore(row)` 方法调用 `this.$router.push({ path: '/activitySet/dailyHistory', query: { id, userId } })`，但当前模板未绑定任何按钮触发该方法（疑为从排名页复制残留代码）。（`src/views/activity/dailyQuestion/dailyHistory.vue#L84-L92`）
- **[vuex_write]** `PAGE_COMMON_STATE`：组件销毁时由 `pageStateMixin` 的 `beforeDestroy` 将 `page`、`size` 写入 Vuex `pageCommonState[fullPath]`。（`src/views/activity/dailyQuestion/dailyHistory.vue#L36`, `src/views/activity/dailyQuestion/dailyHistory.vue#L49`, `src/common/pageStateMixin.js#L22-L39`）

- **边界/异常**：点击分页器翻页或切换每页条数 → `getList()` 第 61-62 行将请求参数硬编码为 `page: 1, size: 10`，未传入响应式 `this.page` 与 `this.size`，导致分页请求始终返回第 1 页前 10 条，但前端显示的序号仍按 `(this.page - 1) * this.size + index + 1` 递增。（`src/views/activity/dailyQuestion/dailyHistory.vue#L56-L71`）
- **边界/异常**：`goHistoryScore` 路由跳转方法与多余接口导入 → 组件顶部导入了未使用的 `regionRank`、`userRank`，组件 `name` 仍为 `'userRank'`，且 `goHistoryScore(row)` 自跳转至 `/activitySet/dailyHistory` 无模板触发入口。（`src/views/activity/dailyQuestion/dailyHistory.vue#L32-L35`, `src/views/activity/dailyQuestion/dailyHistory.vue#L84-L92`）

## 八、待核实项与不确定性

- 无显式不确定项。
