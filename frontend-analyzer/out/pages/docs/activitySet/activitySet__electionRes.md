# `/activitySet/electionRes` — 活动管理 > 选举结果

- **`pageId`**：`activitySet__electionRes` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/election/electionRes.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2325-L2332`

## 一、页面概览

该页面为「活动管理 / 选举结果」矩阵展示与导出页（`/activitySet/electionRes`），左侧菜单显隐受后端 `res.path` 控制，路由直达仅要求登录态且无超管级别拦截。首屏依据 `query.id` 调用 `GET /admin/election/result` 获取候选对象、投票人及选票分类的交叉统计数据并动态生成二维表格列；支持点击「导出结果」调用 `GET /admin/election/export` 在新窗口打开导出文件链接，或点击「返回」回退上一页。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 选举结果」（`/activitySet/electionRes`），当后端 `res.path` 包含该路径时在左侧导航可见，通常由选举列表页携带 `?id=<选举ID>&title=<选举标题>` 跳转进入。
- **URL 参数**：`query.id`：目标选举 ID（赋值给 `electionId`），用于查询选举统计矩阵与导出结果。；`query.title`：可选展示参数，渲染在页面左上角作为当前选举标题。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/electionRes`） · 静态隐藏：`False`
- 静态路由未配置 `meta.hidden`，由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/activitySet/electionRes` 动态决定左侧菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫与 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问。

### 2.3 页内控件门控（`uiElementGuards`）
- 表格列根据接口响应动态渲染：左侧固定展示「候选对象」列，中间循环渲染每位投票人（`electionUsers`）的投票选择列，右侧循环渲染各选票分类（`electionOptions`）的得票统计列并开启前端排序（`sortable`）；无额外按钮权限或条件显隐门禁。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：2 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 2 个后端接口均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 读取 `this.$route.query` 中的 `id` 与 `title`，随后调用 `getDetail()` 发起 `electionResult({ shId, id: this.electionId })` 拉取选举结果统计数据。（覆盖 `callId`: activitySet__electionRes__c001__electionResult）；结果：若 `errno !== 0` 则弹出警告；成功时将 `electionSubjects`、`electionUsers`、`electionOptions` 与 `userSubjectMap`、`optionSubjectMap` 组装成按候选对象分行的动态列矩阵 `list`，同时更新 `electionUsers` 与 `electionOptions` 列定义。 （证据：`src/views/activity/election/electionRes.vue#L57-L85`）

## 四、用户核心交互流

### 导出当前选举结果文件（`export_election_result`）
- **触发入口**：`导出结果` / `@click="exportResult"`（`src/views/activity/election/electionRes.vue#L8`）
  1. 条件：无条件 → 调用 `electionExport({ shId, id: this.electionId })` 请求后端生成选举结果导出文件地址。（`callId`: activitySet__electionRes__c002__electionExport） → 结果：若 `errno !== 0` 弹出警告提示；成功且 `res.data` 非空时通过 `window.open(res.data, '_blank')` 在新窗口打开导出文件下载链接。 （`src/views/activity/election/electionRes.vue#L87-L93`）

### 关闭标签页并返回上一页（`return_previous_page`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/activity/election/electionRes.vue#L9`）
  1. 条件：无条件 → 执行来自 `src/common/mixin.js` 的 `returnBack()`，关闭当前页签并执行 `this.$router.go(-1)`。 → 结果：返回进入选举结果页前的上游页面。 （`src/common/mixin.js#L423-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__electionRes__c001__electionResult` | 初始化/加载 | `GET /admin/election/result` | `650407b63b1e6d0083b364fff1943c46913027999426e0fc96f2405bac69188a` | - | `src/views/activity/election/electionRes.vue#L66` |
| `activitySet__electionRes__c002__electionExport` | 导出结果 | `GET /admin/election/export` | `208fe91f558a3baa36dd5a40303b6c9f517c3bafa599b280b5ff8840ab622184` | - | `src/views/activity/election/electionRes.vue#L88` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`candidate`）
- **跨页跳转**：
  - `window_open` → `res.data`（参数：无，`src/views/activity/election/electionRes.vue#L90`）

## 七、副作用与异常边界

- **[file_export]** `GET /admin/election/export`：点击「导出结果」获取导出文件 URL，并经 `window.open(res.data, '_blank')` 在新窗口触发下载。（`src/views/activity/election/electionRes.vue#L87-L91`）
- **[route_navigation]** `$router.go(-1)`：点击「返回」关闭当前页签并回退历史栈。（`src/common/mixin.js#L423-L426`）

- **边界/异常**：导出接口发生网络异常或返回空 `res.data` → `exportResult()` 的 `.catch(() => {})` 静默吞掉异常；当 `errno === 0` 但 `res.data` 为空时不打开窗口也无提示。（`src/views/activity/election/electionRes.vue#L88-L92`）
- **边界/异常**：模板与组件声明细节差异 → 脚本在 `components` 中注册了 `XhyTable` 但模板实际使用原生 `el-table`；返回按钮属性写为 `type="p"`（非 ElementUI 标准类型值，按默认样式降级展示）。（`src/views/activity/election/electionRes.vue#L9`, `src/views/activity/election/electionRes.vue#L13-L30`, `src/views/activity/election/electionRes.vue#L44`）

## 八、待核实项与不确定性

- 无显式不确定项。
