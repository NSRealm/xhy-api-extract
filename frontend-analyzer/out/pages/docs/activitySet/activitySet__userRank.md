# `/activitySet/userRank` — 活动管理 > 每日答题个人排名

- **`pageId`**：`activitySet__userRank` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/dailyQuestion/userRank.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2383-L2390`

## 一、页面概览

该页面为「活动管理 / 每日答题个人排名」榜单页（`/activitySet/userRank`），左侧菜单显隐由后端 `res.path` 动态控制，路由直达仅要求登录态且不按 `res.path` 拦截。首屏根据 `query.id`（`examinationId`）分页拉取每日答题个人排名（`GET /admin/dailyAnswer/userRank`），通过 `pageStateMixin` 持久化分页状态，支持导出个人排行文件（`GET /admin/dailyAnswer/exportUserRank`）、点击行内「历史得分」跳转至 `/activitySet/dailyHistory` 以及返回上一页。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 每日答题个人排名」（`/activitySet/userRank`），当后端返回的菜单路径包含 `/activitySet/userRank` 时在左侧导航可见；常规业务由每日答题活动列表携带 `query.id` 跳转进入。
- **URL 参数**：`id`（query）：每日答题活动/考试 ID，赋值 `this.id` 并作为 `examinationId` 传入排名查询与导出接口，同时透传给历史得分页。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/userRank`） · 静态隐藏：`False`
- 静态路由未设置 `meta.hidden`，由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/activitySet/userRank` 动态决定左侧菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按 `res.path` 拦截 URL 直达，仅按 `whiteList`/登录态/`meta.adminPerm`/`proRouter` 控制，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 页面模板未设置按钮级 `v-if` / `v-perm` 隐藏或禁用条件，顶部「导出」「返回」按钮及表格每行「历史得分」按钮始终渲染。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：2 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 2 个后端接口均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：当 Vuex `pageCommonState[this.$route.fullPath]` 中存在缓存状态时 → `pageStateMixin` 的 `created` 钩子自动恢复此前缓存的 `page` 与 `size` 分页状态（离开页面时在 `beforeDestroy` 中按 `needSetDataKeyMixin = ['page', 'size']` 写回 Vuex `PAGE_COMMON_STATE`）。；结果：从历史得分页返回本页时保持之前的页码与每页条数。 （证据：`src/views/activity/dailyQuestion/userRank.vue#L48`, `src/views/activity/dailyQuestion/userRank.vue#L60`, `src/common/pageStateMixin.js#L10-L40`）
2. **[created]** 条件：无条件 → 读取 `this.$route.query.id` 写入 `this.id`，随后调用 `getList()` 请求 `userRank`（携带 `shId`、`examinationId`、`page`、`size`）拉取个人排名分页列表。（覆盖 `callId`: activitySet__userRank__c001__userRank）；结果：若 `res.errno === 0`，更新表格 `list` 与顶部「排名人数」`total`；非 0 时弹出 `res.errmsg` 警告提示。 （证据：`src/views/activity/dailyQuestion/userRank.vue#L59-L81`）

## 四、用户核心交互流

### 分页浏览每日答题个人排名（`paginate_user_rank`）
- **触发入口**：`底部分页器` / `@current-change="getList" / @size-change="refreshList"`（`src/views/activity/dailyQuestion/userRank.vue#L35-L37`）
- **前置条件**：分页器支持 `pageSizeArrayMixin` 条数切换与翻页。
  1. 条件：切换页码（`getList`）或调整每页条数（`refreshList` 先将 `page` 重置为 1）时 → 调用 `getList()` 发起 `userRank` 分页查询。（`callId`: activitySet__userRank__c001__userRank） → 结果：表格刷新为目标页的个人排名数据。 （`src/views/activity/dailyQuestion/userRank.vue#L66-L85`）

### 导出每日答题个人排名文件（`export_user_rank`）
- **触发入口**：`导出` / `@click="handleExport"`（`src/views/activity/dailyQuestion/userRank.vue#L8`）
- **前置条件**：用户在 `$confirm('您确定要导出个人排行吗？')` 确认弹窗中点击确定。
  1. 条件：确认导出后 → 展示全屏「文件导出中...」loading，调用 `exportUserRank({ shId, examinationId: this.id })` 获取导出文件地址。（`callId`: activitySet__userRank__c002__exportUserRank） → 结果：若 `res.errno === 0` 则执行 `window.location.href = res.data` 触发下载，非 0 时弹出 `res.errmsg` 警告，并在 `finally` 中关闭 loading。 （`src/views/activity/dailyQuestion/userRank.vue#L86-L108`）

### 查看用户历史得分或返回上一页（`navigate_history_score_or_return`）
- **触发入口**：`历史得分 / 返回` / `@click="goHistoryScore(row)" / @click="returnParentPage"`（`src/views/activity/dailyQuestion/userRank.vue#L9`, `src/views/activity/dailyQuestion/userRank.vue#L30`）
- **前置条件**：查看历史得分需在表格行点击「历史得分」。
  1. 条件：点击行内「历史得分」时 → 调用 `this.$router.push` 跳转至 `/activitySet/dailyHistory`，携带 `query: { id: this.id, userId: row.userId }`。 → 结果：进入该用户的每日答题历史得分详情页。 （`src/views/activity/dailyQuestion/userRank.vue#L113-L121`）
  2. 条件：点击顶部「返回」时 → 执行 `returnParentPage()` 调用 `this.$closeTagView()` 与 `this.$router.go(-1)`。 → 结果：关闭当前标签页并返回来源页面。 （`src/views/activity/dailyQuestion/userRank.vue#L109-L112`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__userRank__c001__userRank` | 初始化/加载 | `GET /admin/dailyAnswer/userRank` | `9d59c2fe1d2fa51e62863031bdb69f51023260f53a5ada6badda25e0050f784c` | - | `src/views/activity/dailyQuestion/userRank.vue#L73` |
| `activitySet__userRank__c002__exportUserRank` | 导出 | `GET /admin/dailyAnswer/exportUserRank` | `3bdf8718f47230384da5b9eeefa5cc375309a17943bd5064856b17fdd9d211fa` | - | `src/views/activity/dailyQuestion/userRank.vue#L96-L99` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__userRank__c001__userRank` | `data.list` | `list` | 是 | - | `src/views/activity/dailyQuestion/userRank.vue#L77` |
| `activitySet__userRank__c001__userRank` | `data.total` | `total` | 是 | - | `src/views/activity/dailyQuestion/userRank.vue#L78` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/activity/dailyQuestion/userRank.vue#L111`）
  - `push` → `activitySet__dailyHistory`（参数：id, userId，`src/views/activity/dailyQuestion/userRank.vue#L114-L120`）

## 七、副作用与异常边界

- **[vuex_write]** `PAGE_COMMON_STATE`：通过 `pageStateMixin` 在组件销毁前将 `page`、`size` 写入 Vuex `pageCommonState[fullPath]`。（`src/views/activity/dailyQuestion/userRank.vue#L48`, `src/views/activity/dailyQuestion/userRank.vue#L60`, `src/common/pageStateMixin.js#L22-L40`）
- **[file_export]** `GET /admin/dailyAnswer/exportUserRank`：确认后调用接口获取导出文件地址并通过 `window.location.href` 触发下载。（`src/views/activity/dailyQuestion/userRank.vue#L96-L106`）
- **[route_navigation]** `activitySet__dailyHistory`：点击行内「历史得分」携带 `id` 与 `userId` 跳转至 `/activitySet/dailyHistory`。（`src/views/activity/dailyQuestion/userRank.vue#L113-L121`）

- **边界/异常**：路由未传 `query.id` 时直接进入页面 → `created()` 未做空 `id` 拦截，仍会以 `examinationId: undefined` 发起 `userRank` 请求，依赖后端校验返回警告或空列表。（`src/views/activity/dailyQuestion/userRank.vue#L59-L75`）
- **边界/异常**：用户取消导出确认弹窗 → `.catch(() => {})` 吞掉取消异常，不发起导出接口请求也不展示错误提示。（`src/views/activity/dailyQuestion/userRank.vue#L87-L107`）

## 八、待核实项与不确定性

- 无显式不确定项。
