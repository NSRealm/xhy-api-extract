# `/user/assessList` — 会员管理 > 会员诚信

- **`pageId`**：`user__assessList` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/member/assess/assessList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1389-L1396`

## 一、页面概览

该页面为「会员管理 / 会员诚信」评审记录列表页（`/user/assessList`），左侧菜单显隐受后端 `res.path` 控制，路由守卫 `beforeEach` 不按 `res.path` 拦截 URL 直达，已登录管理员可直接访问。首屏自动调用 `GET /admin/honesty/assessRecords` 分页加载历史诚信评审记录，并同步调用 `GET /admin/honesty/initIndicators` 初始化协会评审指标；页面支持发起新一轮或继续未完成的诚信评审（打开共享组件 `comp__components__assess__assess`），以及跳转至评审指标配置（`/user/assessNorm`）、参评人员管理（`/user/joinList`）和评审结果详情页（`/user/assessResult`）。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 会员诚信」（`/user/assessList`），当后端返回的菜单路径包含 `/user/assessList` 时在左侧导航栏可见，点击进入。
- **URL 参数**：本页面未读取路由 `query` 或 `params` 参数。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/assessList`） · 静态隐藏：`False`
- 静态路由未设置 `meta.hidden`，由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/user/assessList` 动态决定左侧菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 列表操作列的「继续评审」按钮仅在 `v-if="!scope.row.finished"`（该轮评审尚未完成）时渲染，「查看」按钮始终显示。
- 共享诚信评审组件 `assess`（`comp__components__assess__assess`）仅在 `v-if="assessObj.vis"` 时条件渲染。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：2 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 2 个后端接口均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 调用 `getAssessList()`，携带 `shId`、`page=1`、`size=10` 请求 `getAssessList` 获取诚信评审记录列表。（覆盖 `callId`: user__assessList__c002__getAssessList）；结果：接口返回 `errno === 0` 时为 `data.list` 计算分页序号 `index` 并赋值给表格 `list`，更新总数 `total`；否则弹出 warning 提示。 （证据：`src/views/member/assess/assessList.vue#L70-L71`, `src/views/member/assess/assessList.vue#L83-L100`）
2. **[created]** 条件：无条件 → 携带 `shId` 调用 `initIndicators` 执行协会诚信评审指标初始化。（覆盖 `callId`: user__assessList__c001__initIndicators）；结果：确保后端已为当前协会初始化默认评审指标（前端回调为空，不直接更新页面状态）。 （证据：`src/views/member/assess/assessList.vue#L73-L75`）

## 四、用户核心交互流

### 分页切换查看历史评审记录（`paginate_assess_records`）
- **触发入口**：`底部分页器` / `@current-change="handleCurrentChange"`（`src/views/member/assess/assessList.vue#L28-L30`）
- **前置条件**：分页器绑定 `:current-page.sync="page"` 与 `:page-size.sync="size"`。
  1. 条件：切换页码触发 `handleCurrentChange` 时 → 调用 `getAssessList()` 以当前 `page` 和 `size` 拉取评审记录列表。（`callId`: user__assessList__c002__getAssessList） → 结果：刷新表格行数据、分页序号与总记录数。 （`src/views/member/assess/assessList.vue#L83-L104`）

### 开始新一轮评审或继续未完成评审（`start_or_continue_assess`）
- **触发入口**：`开始评审 / 继续评审` / `@click="assess" / @click="nextAssess(scope.row)"`（`src/views/member/assess/assessList.vue#L8`, `src/views/member/assess/assessList.vue#L22-L23`）
- **前置条件**：「继续评审」仅对 `!scope.row.finished` 的未完成评审记录可见；点击「开始评审」需通过二次确认弹窗。
  1. 条件：点击「开始评审」（`assess`）时 → 弹出 `$confirm('您确定要开始新一轮的评审吗？')` 确认框；用户确认后将 `assessObj.vis` 设为 `true`，挂载共享组件 `assess`（`comp__components__assess__assess`）。 → 结果：打开诚信评审打分与提交界面。 （`src/views/member/assess/assessList.vue#L32`, `src/views/member/assess/assessList.vue#L114-L120`）
  2. 条件：点击未完成行的「继续评审」（`nextAssess`）时 → 将 `assessObj.vis` 设为 `true` 且 `assessObj.id = row.id`，挂载共享组件 `assess` 继续该轮评审。 → 结果：以既有评审记录 `id` 打开诚信评审界面。 （`src/views/member/assess/assessList.vue#L32`, `src/views/member/assess/assessList.vue#L122-L125`）
  3. 条件：共享组件 `assess` 触发 `@close` 事件时 → 自动回调 `getAssessList()` 重新拉取评审记录列表。（`callId`: user__assessList__c002__getAssessList） → 结果：列表同步更新评审进度、人数与分值统计。 （`src/views/member/assess/assessList.vue#L32`, `src/views/member/assess/assessList.vue#L83-L100`）

### 跳转评审指标、参评人员或查看评审结果（`navigate_to_assess_subpages`）
- **触发入口**：`评审指标 / 参评人员 / 查看` / `@click="assessNorm" / @click="joinAssess" / @click="lookResult(scope.row)"`（`src/views/member/assess/assessList.vue#L6-L7`, `src/views/member/assess/assessList.vue#L21`）
- **前置条件**：无额外按钮权限限制。
  1. 条件：点击「评审指标」（`assessNorm`）时 → 调用 `this.$router.push('/user/assessNorm')`。 → 结果：跳转至评审指标配置页面。 （`src/views/member/assess/assessList.vue#L107-L111`）
  2. 条件：点击「参评人员」（`joinAssess`）时 → 调用 `this.$router.push('/user/joinList')`。 → 结果：跳转至参评人员列表页面。 （`src/views/member/assess/assessList.vue#L136-L140`）
  3. 条件：点击列表行「查看」（`lookResult`）时 → 调用 `this.$router.push` 跳转至 `/user/assessResult`，并通过 `query` 传入 `recordId: row.id`。 → 结果：跳转至该轮评审的结果统计详情页面。 （`src/views/member/assess/assessList.vue#L128-L133`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__assessList__c001__initIndicators` | 初始化 | `GET /admin/honesty/initIndicators` | `cd5e82d815fb7d2ec8acfdd3f8e6355dbd7b854eeca1fea5653cd886e5e504e0` | - | `src/views/member/assess/assessList.vue#L73` |
| `user__assessList__c002__getAssessList` | getAssessList | `GET /admin/honesty/assessRecords` | `efbf861f5b0fc7194826d9de0358facaf8cde7beb70fe2da5e482e372abc6bef` | - | `src/views/member/assess/assessList.vue#L89` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `user__assessList__c002__getAssessList` | `data.list` | `list` | 是 | - | `src/views/member/assess/assessList.vue#L92` |
| `user__assessList__c002__getAssessList` | `data.total` | `total` | 是 | - | `src/views/member/assess/assessList.vue#L98` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__assess__assess`（`src/components/assess/assess.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `user__assessNorm`（参数：无，`src/views/member/assess/assessList.vue#L108-L110`）
  - `push` → `user__assessResult`（参数：recordId，`src/views/member/assess/assessList.vue#L129-L132`）
  - `push` → `user__joinList`（参数：无，`src/views/member/assess/assessList.vue#L137-L139`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__assess__assess`：点击「开始评审」或「继续评审」将 `assessObj.vis` 置为 `true`，挂载诚信评审组件执行打分与提交。（`src/views/member/assess/assessList.vue#L32`, `src/views/member/assess/assessList.vue#L118`, `src/views/member/assess/assessList.vue#L123-L124`）
- **[route_navigation]** `user__assessNorm`：点击「评审指标」跳转至 `/user/assessNorm`。（`src/views/member/assess/assessList.vue#L108-L110`）
- **[route_navigation]** `user__joinList`：点击「参评人员」跳转至 `/user/joinList`。（`src/views/member/assess/assessList.vue#L137-L139`）
- **[route_navigation]** `user__assessResult`：点击行内「查看」跳转至 `/user/assessResult`，携带 `query.recordId`。（`src/views/member/assess/assessList.vue#L129-L132`）

- **边界/异常**：在分页器中调整每页显示条数（`sizes`） → `el-pagination` 仅绑定了 `@current-change="handleCurrentChange"` 而未绑定 `@size-change`，修改 `size` 不会主动重新调用 `getAssessList()`。（`src/views/member/assess/assessList.vue#L28-L30`, `src/views/member/assess/assessList.vue#L102-L104`）
- **边界/异常**：先点击「继续评审」设置 `assessObj.id`，随后再点击「开始评审」 → `assess()` 仅将 `assessObj.vis` 置为 `true`，未主动重置 `assessObj.id` 为 `''`（依赖子组件关闭时自行清理或处理）；此外取消 `$confirm` 弹窗未配置 `.catch()` 处理。（`src/views/member/assess/assessList.vue#L114-L125`）
- **边界/异常**：`initIndicators` 接口返回业务错误或请求失败 → `created()` 中的 `initIndicators` 回调为空且无 `.catch()`，不会在页面展示业务错误提示。（`src/views/member/assess/assessList.vue#L73-L75`）

## 八、待核实项与不确定性

- 无显式不确定项。
