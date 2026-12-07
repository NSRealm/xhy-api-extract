# `/activitySet/knowledgeRaceList` — 活动管理 > 知识竞赛

- **`pageId`**：`activitySet__knowledgeRaceList` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/activity/knowledgeRace/knowledgeRaceList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2334-L2341`

## 一、页面概览

该页面为「活动管理 / 知识竞赛」列表管理页（`/activitySet/knowledgeRaceList`），静态路由未隐藏且左侧导航显隐受后端 `res.path` 控制，路由守卫 `beforeEach` 仅要求已登录态且不按 `res.path` 拦截 URL 直达。首屏通过 `pageStateMixin` 恢复分页状态并调用 `GET /admin/knowledgeRace/getKnowledgeRaceList` 拉取知识竞赛列表，支持按发布状态筛选、上下线切换（`POST /admin/knowledgeRace/updateRacePublishStatus`）、按需生成/预览报名二维码（`GET /admin/knowledgeRace/getSignUpCode`）、生成并复制小程序短链接（`GET /admin/sms/getShortLink`）、删除竞赛（`POST /admin/knowledgeRace/deleteKnowledgeRace`），以及跳转竞赛新增/编辑（`/activitySet/knowledgeRaceEdit`）、考试轮次（`/activitySet/raceExamList`）和排名页（`/activitySet/knowledgeRaceRankList`）。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 知识竞赛」（`/activitySet/knowledgeRaceList`），当后端返回的菜单路径包含 `/activitySet/knowledgeRaceList` 时在左侧导航栏可见，点击进入。
- **URL 参数**：本页面未读取路由 `query` 或 `params` 参数（`pageStateMixin` 使用 `this.$route.fullPath` 作为 Vuex `pageCommonState` 缓存键保存和恢复 `page` 与 `size`）。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/knowledgeRaceList`） · 静态隐藏：`False`
- 静态路由未设置 `meta.hidden`，由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/activitySet/knowledgeRaceList` 动态决定左侧菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接通过 URL 访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 表格「二维码」列：当 `v-if="scope.row.signUpCode"` 成立时展示经 `cosW(100)` 处理的可大图预览二维码；否则渲染刷新图标，点击按需获取二维码。
- 表格「状态」列：当 `v-if="scope.row.publishStatus === 0"` 时显示橙色「已下线」（点击触发上线）；当 `v-else-if="scope.row.publishStatus === 1"` 时显示青色「已上线」（点击触发下线）。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 5 个后端接口均归属 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` + `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件（由 `pageStateMixin` 在组件 `created` 阶段先于页面逻辑执行） → 读取 Vuex `pageCommonState[this.$route.fullPath]` 恢复上次离开时缓存的 `page` 与 `size`；组件销毁（`beforeDestroy`）时按 `needSetDataKeyMixin = ['page', 'size']` 回写 Vuex `PAGE_COMMON_STATE`。；结果：从编辑/考试/排名等子页返回时保留原分页页码与每页条数。 （证据：`src/views/activity/knowledgeRace/knowledgeRaceList.vue#L101`, `src/views/activity/knowledgeRace/knowledgeRaceList.vue#L125`, `src/common/pageStateMixin.js#L10-L39`）
2. **[created]** 条件：无条件 → 设置 `needSetDataKeyMixin = ['page', 'size']`，随后调用 `getList()` 传入 `page`、`size`、`shId` 及 `publishStatus`（`this.publishStatus ?? null`）请求 `getKnowledgeRaceList` 拉取知识竞赛分页列表。（覆盖 `callId`: activitySet__knowledgeRaceList__c001__getKnowledgeRaceList）；结果：若 `res.errno === 0`，更新表格 `list` 与总数量 `total`；失败时警告提示 `res.errmsg`。 （证据：`src/views/activity/knowledgeRace/knowledgeRaceList.vue#L124-L146`）

## 四、用户核心交互流

### 按发布状态筛选及分页查询知识竞赛列表（`filter_and_paginate_race_list`）
- **触发入口**：`状态下拉框 / 底部分页器` / `@change="refreshList()" / @current-change="getList" / @size-change="refreshList"`（`src/views/activity/knowledgeRace/knowledgeRaceList.vue#L6-L10`, `src/views/activity/knowledgeRace/knowledgeRaceList.vue#L71-L73`）
- **前置条件**：状态下拉支持 `''`（全部）、`0`（已下线）、`1`（已上线）。
  1. 条件：切换发布状态、改变每页条数（`refreshList` 先将 `page` 重置为 1）或翻页（`getList`）时 → 携带 `page`、`size`、`shId` 与 `publishStatus` 调用 `getKnowledgeRaceList` 查询列表。（`callId`: activitySet__knowledgeRaceList__c001__getKnowledgeRaceList） → 结果：刷新表格数据与「竞赛数量」统计值。 （`src/views/activity/knowledgeRace/knowledgeRaceList.vue#L131-L146`, `src/views/activity/knowledgeRace/knowledgeRaceList.vue#L218-L221`）

### 切换知识竞赛上线或下线状态（`toggle_race_publish_status`）
- **触发入口**：`已下线 / 已上线` / `@click.stop="publish(scope.row, scope.$index, 1)" / @click.stop="publish(scope.row, scope.$index, 0)"`（`src/views/activity/knowledgeRace/knowledgeRaceList.vue#L43-L54`）
- **前置条件**：需通过 `$confirm` 二次确认（上线或下线提示弹窗）。
  1. 条件：用户确认上线或下线操作后 → 调用 `updateRacePublishStatus` 传入 `shId`、`raceId: row.id` 与目标 `publishStatus`（`1` 或 `0`）。（`callId`: activitySet__knowledgeRaceList__c002__updateRacePublishStatus） → 结果：提示返回消息；若 `res.errno === 0`，原地更新该行 `row.publishStatus` 并通过 `list.splice` 刷新状态展示。 （`src/views/activity/knowledgeRace/knowledgeRaceList.vue#L148-L166`）

### 刷新获取知识竞赛报名二维码（`fetch_race_signup_qrcode`）
- **触发入口**：`二维码列刷新图标` / `@click="getSignUpCode(scope.row)"`（`src/views/activity/knowledgeRace/knowledgeRaceList.vue#L35-L37`）
- **前置条件**：目标行当前无 `signUpCode` 且 `row.id` 存在。
  1. 条件：仅在 `row.id` 存在时 → 调用 `getKnowledgeRaceSignUpCode` 传入 `shId` 与 `raceId: row.id` 生成/获取报名二维码。（`callId`: activitySet__knowledgeRaceList__c004__getKnowledgeRaceSignUpCode） → 结果：若 `res.errno === 0`，回填 `row.signUpCode` 并通过 `list.splice` 原地渲染为可预览二维码；失败时提示警告。 （`src/views/activity/knowledgeRace/knowledgeRaceList.vue#L223-L232`）

### 获取知识竞赛小程序短链接并复制到剪贴板（`generate_and_copy_short_link`）
- **触发入口**：`短链接 / 短链接弹窗内链接文本` / `@click.stop="clickShorLink(scope.row)" / @click="copyToClipboard(shortLinkObj.shortLinkUrl)"`（`src/views/activity/knowledgeRace/knowledgeRaceList.vue#L64`, `src/views/activity/knowledgeRace/knowledgeRaceList.vue#L75-L84`）
- **前置条件**：目标行 `row.id`（或已缓存 `shortLinkObj.id`）存在。
  1. 条件：仅在 `id` 存在时 → 调用 `getShortLink` 传入 `shId`、`pagePath: 'package-race/pages/raceDetail/raceDetail'` 与 `query: 'id=' + id` 获取小程序短链接。（`callId`: activitySet__knowledgeRaceList__c005__getShortLink） → 结果：若 `res.errno === 0`，打开短链接弹窗并展示 `shortLinkUrl`。 （`src/views/activity/knowledgeRace/knowledgeRaceList.vue#L244-L264`）
  2. 条件：在短链接弹窗内点击链接文本时 → 执行 `copyToClipboard(shortLinkObj.shortLinkUrl)` 创建临时 `textarea` 并执行 `document.execCommand('copy')`。 → 结果：将短链接复制到系统剪贴板并弹出成功提示「链接已复制到剪贴板」。 （`src/views/activity/knowledgeRace/knowledgeRaceList.vue#L82`, `src/views/activity/knowledgeRace/knowledgeRaceList.vue#L234-L242`）

### 删除知识竞赛记录（`delete_knowledge_race`）
- **触发入口**：`删除` / `@click.stop="del(scope.row, scope.$index)"`（`src/views/activity/knowledgeRace/knowledgeRaceList.vue#L65`）
- **前置条件**：需通过二次确认弹窗「确认删除此知识竞赛吗？」。
  1. 条件：用户确认删除后 → 调用 `deleteKnowledgeRace` 传入 `raceId: row.id` 执行删除。（`callId`: activitySet__knowledgeRaceList__c003__deleteKnowledgeRace） → 结果：提示返回结果；若 `res.errno === 0`，经 `delUpdatePage` 校正页码。 （`src/views/activity/knowledgeRace/knowledgeRaceList.vue#L179-L189`）
  2. 条件：仅在 `deleteKnowledgeRace` 返回 `res.errno === 0` 时 → 重新调用 `getList()` 拉取最新竞赛列表。（`callId`: activitySet__knowledgeRaceList__c001__getKnowledgeRaceList） → 结果：列表同步刷新并移除被删除的知识竞赛。 （`src/views/activity/knowledgeRace/knowledgeRaceList.vue#L186-L189`）

### 跳转知识竞赛新增/编辑、考试轮次与排名页面（`navigate_race_subpages`）
- **触发入口**：`添加竞赛 / 编辑 / 考试 / 排名` / `@click="add()" / @click.stop="update(scope.row)" / @click.stop="examList(scope.row)" / @click.stop="ranking(scope.row)"`（`src/views/activity/knowledgeRace/knowledgeRaceList.vue#L13`, `src/views/activity/knowledgeRace/knowledgeRaceList.vue#L61-L63`）
- **前置条件**：无特殊前置条件；离开页面前 `pageStateMixin` 会自动缓存当前 `page` 与 `size`。
  1. 条件：点击「添加竞赛」「编辑」「考试」或「排名」时 → 按所点入口分别调用 `this.$router.push` 跳转至 `/activitySet/knowledgeRaceEdit`（新增不传参、编辑传 `id`）、`/activitySet/raceExamList`（传 `id`）或 `/activitySet/knowledgeRaceRankList`（传 `id` 与 `title`）。 → 结果：路由切换至对应知识竞赛编辑、考试轮次管理或排行榜页面。 （`src/views/activity/knowledgeRace/knowledgeRaceList.vue#L169-L177`, `src/views/activity/knowledgeRace/knowledgeRaceList.vue#L193-L216`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__knowledgeRaceList__c001__getKnowledgeRaceList` | 初始化/加载 | `GET /admin/knowledgeRace/getKnowledgeRaceList` | `1fdef716afe9035847ec77c620796e6a077f9291acf02afa137715ea1492a483` | - | `src/views/activity/knowledgeRace/knowledgeRaceList.vue#L138` |
| `activitySet__knowledgeRaceList__c002__updateRacePublishStatus` | 已下线 | `POST /admin/knowledgeRace/updateRacePublishStatus` | `8e90103daf5474c54b28537b18ce11577a557eb3fc7bbb964dd86565304cadb0` | - | `src/views/activity/knowledgeRace/knowledgeRaceList.vue#L154-L158` |
| `activitySet__knowledgeRaceList__c003__deleteKnowledgeRace` | 删除 | `POST /admin/knowledgeRace/deleteKnowledgeRace` | `08d1747b3087ca7958e99129f3a5bd1fee2ed3bacf0509ad6947bf0526bfabc2` | - | `src/views/activity/knowledgeRace/knowledgeRaceList.vue#L184` |
| `activitySet__knowledgeRaceList__c004__getKnowledgeRaceSignUpCode` | div | `GET /admin/knowledgeRace/getSignUpCode` | `eba817c77b9c05ce918628271ee2d7a36b59f45a4382905e387abefd247c82f6` | if (!row.id) return; | `src/views/activity/knowledgeRace/knowledgeRaceList.vue#L225` |
| `activitySet__knowledgeRaceList__c005__getShortLink` | 短链接 | `GET /admin/sms/getShortLink` | `a7353e1a607247881daeaf7d327f12df71930fbe8cffd9b878733b88d3628032` | if (!id) return | `src/views/activity/knowledgeRace/knowledgeRaceList.vue#L252-L256` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__knowledgeRaceList__c001__getKnowledgeRaceList` | `data.list` | `list` | 是 | - | `src/views/activity/knowledgeRace/knowledgeRaceList.vue#L142` |
| `activitySet__knowledgeRaceList__c001__getKnowledgeRaceList` | `data.total` | `total` | 是 | - | `src/views/activity/knowledgeRace/knowledgeRaceList.vue#L143` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `activitySet__knowledgeRaceRankList`（参数：id, title，`src/views/activity/knowledgeRace/knowledgeRaceList.vue#L170-L176`）
  - `push` → `activitySet__raceExamList`（参数：id，`src/views/activity/knowledgeRace/knowledgeRaceList.vue#L194-L199`）
  - `push` → `activitySet__knowledgeRaceEdit`（参数：id，`src/views/activity/knowledgeRace/knowledgeRaceList.vue#L204-L209`）
  - `push` → `activitySet__knowledgeRaceEdit`（参数：无，`src/views/activity/knowledgeRace/knowledgeRaceList.vue#L213-L215`）

## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/knowledgeRace/updateRacePublishStatus`：点击状态标签并确认后切换知识竞赛在小程序端的上线/下线发布状态。（`src/views/activity/knowledgeRace/knowledgeRaceList.vue#L154-L164`）
- **[api_mutation]** `POST /admin/knowledgeRace/deleteKnowledgeRace`：点击「删除」并确认后删除指定知识竞赛记录。（`src/views/activity/knowledgeRace/knowledgeRaceList.vue#L184-L189`）
- **[clipboard]** `shortLinkObj.shortLinkUrl`：点击短链接弹窗中的链接地址后通过 `document.execCommand('copy')` 复制至剪贴板。（`src/views/activity/knowledgeRace/knowledgeRaceList.vue#L234-L242`）
- **[vuex_write]** `Vuex:PAGE_COMMON_STATE`：组件销毁时由 `pageStateMixin` 将 `page` 与 `size` 缓存至 Vuex `pageCommonState[fullPath]`。（`src/views/activity/knowledgeRace/knowledgeRaceList.vue#L125`, `src/common/pageStateMixin.js#L22-L39`）
- **[route_navigation]** `activitySet__knowledgeRaceEdit`：点击「添加竞赛」或行操作「编辑」跳转至 `/activitySet/knowledgeRaceEdit`。（`src/views/activity/knowledgeRace/knowledgeRaceList.vue#L203-L216`）
- **[route_navigation]** `activitySet__raceExamList`：点击行操作「考试」跳转至 `/activitySet/raceExamList`，传入 `query.id`。（`src/views/activity/knowledgeRace/knowledgeRaceList.vue#L193-L200`）
- **[route_navigation]** `activitySet__knowledgeRaceRankList`：点击行操作「排名」跳转至 `/activitySet/knowledgeRaceRankList`，传入 `query.id` 与 `query.title`。（`src/views/activity/knowledgeRace/knowledgeRaceList.vue#L169-L177`）

- **边界/异常**：上下线确认弹窗文案笔误及未捕获取消态 → `publish()` 确认文案写作「上线后小程序会展示该投票... / 下线后小程序不会展示该投票...」（沿用投票模块文案），且 `$confirm` 未挂 `.catch()` 处理取消动作；同样 `del()` 中 `await this.$confirm(...)` 未包裹 `try/catch`。（`src/views/activity/knowledgeRace/knowledgeRaceList.vue#L148-L166`, `src/views/activity/knowledgeRace/knowledgeRaceList.vue#L179-L190`）
- **边界/异常**：状态筛选选择「全部」（`publishStatus = ''`）时 → `getList()` 使用空值合并运算符 `this.publishStatus ?? null`，由于空字符串 `''` 不触发 `??`，实际向后端传递 `publishStatus: ''` 而非 `null`。（`src/views/activity/knowledgeRace/knowledgeRaceList.vue#L7`, `src/views/activity/knowledgeRace/knowledgeRaceList.vue#L112`, `src/views/activity/knowledgeRace/knowledgeRaceList.vue#L136`）
- **边界/异常**：获取二维码或短链接时记录缺少 `id` → `getSignUpCode` 与 `clickShorLink` 均在缺少 `id` 时静默 `return`，不发起网络请求。（`src/views/activity/knowledgeRace/knowledgeRaceList.vue#L224`, `src/views/activity/knowledgeRace/knowledgeRaceList.vue#L245-L246`）

## 八、待核实项与不确定性

- 无显式不确定项。
