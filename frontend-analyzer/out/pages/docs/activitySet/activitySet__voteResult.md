# `/activitySet/voteResult` — 活动管理 > 投票统计

- **`pageId`**：`activitySet__voteResult` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/vote/voteResult.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2151-L2159`

## 一、页面概览

该页面为「活动管理 / 投票统计」数据统计与人工调票页（`/activitySet/voteResult`），静态路由配置 `meta.hidden: true` 不展示在左侧菜单，路由直达仅要求登录态且不按 `res.path` 拦截。首屏根据 `query.id` 拉取各题选项票数（`GET /admin/questionnaire/questionsWithOptions`）与汇总统计（`GET /admin/questionnaire/statisticalData`），若未透传 `query.questionName` 则补调 `GET /admin/questionnaire/questionnaireDetail` 获取标题；支持切换编辑模式修改投票人次与各选项票数，确认后批量提交变更（`POST /admin/questionnaire/updateVoteCount`）或取消并恢复原数据。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 投票统计」（`/activitySet/voteResult`），因静态路由配置 `meta.hidden: true` 不直接显示在左侧导航栏，通常由投票管理列表携带 `id`（及可选 `questionName`）跳转进入。
- **URL 参数**：`id`（query）：投票问卷 ID，用于所有统计查询与改票提交；缺失时 `created` 直接 `return`，不发起接口请求。；`questionName`（query）：投票活动名称（可选）；若缺失则在 `created` 中自动补调 `detailList` 获取 `data.title`。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/voteResult`） · 静态隐藏：`True`
- 静态路由已配置 `meta.hidden: true`，默认不在左侧导航菜单展示；同时位于 `asyncRouterMap`，由 `getAddRoute` 结合后端 `res.path`（`/activitySet/voteResult`）计算显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按 `res.path` 拦截 URL 直达，仅按 `whiteList`/登录态/`meta.adminPerm`/`proRouter` 控制，已登录管理员可直接通过 URL 访问。

### 2.3 页内控件门控（`uiElementGuards`）
- 编辑态切换：非编辑态（`v-if="!changeable"`）展示只读「投票人次」文本；编辑态（`v-if="changeable"`）展示投票人次数字输入框、顶部「确定」「取消」按钮以及每个选项进度条右侧的票数数字输入框。
- 题目列表区按 `v-if="list.length"` 渲染各投票题目卡片（题型展示按 `item.questionType === 1 ? '单选' : '多选，最多' + item.questionType + '项'` 区分），否则 `v-else` 展示「暂无数据」。
- 选项标题行仅在 `v-if="option.option"` 时展示序号与选项名称。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 4 个后端接口均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：仅在 `this.$route.query.id` 存在且 `!this.questionName` 成立时 → 调用 `detailList({ shId, id: this.id })` 补查投票活动详情以填充页面标题。（覆盖 `callId`: activitySet__voteResult__c001__detailList）；结果：成功时将 `res.data.title || ''` 写入 `questionName`；非 0 时弹出 `res.errmsg` 警告。 （证据：`src/views/activity/vote/voteResult.vue#L111-L124`）
2. **[created]** 条件：仅在 `this.$route.query.id` 存在时（`if (!this.id) return`） → 并行调用 `getVoteRes()`（请求 `questionsWithOptions`，`sortType: 2`）与 `getStatisticalData()`（请求 `statisticalData`），拉取题目选项票数明细及参评对象数、累计投票、投票人次汇总。（覆盖 `callId`: activitySet__voteResult__c002__questionsWithOptions, activitySet__voteResult__c003__statisticalData）；结果：计算每题 `item.total`（对选项 `selectCount` 求和）渲染各选项进度条百分比，并填充顶部 `voteData` 汇总栏。 （证据：`src/views/activity/vote/voteResult.vue#L126-L127`, `src/views/activity/vote/voteResult.vue#L151-L182`）

## 四、用户核心交互流

### 开启修改票数并提交投票人次与选项票数变更（`edit_and_submit_vote_counts`）
- **触发入口**：`修改票数 -> 票数/投票人次输入框 -> 确定` / `@click="changeVoteData" -> @input="votePeopleChanged" / @input="countChange(item, option)" -> @click="submitVote"`（`src/views/activity/vote/voteResult.vue#L17-L30`, `src/views/activity/vote/voteResult.vue#L64-L67`）
- **前置条件**：点击「修改票数」使 `changeable = true`。；`voteData.votePeoples` 必须为真值且 `>= 0`；每个被修改选项的 `selectCount` 必须为真值且 `parseInt(selectCount) >= 0`。；至少修改过投票人次（`votePeopleIsChanged`）或至少一个选项票数（`params.questions.length > 0`），否则直接退出编辑态不发请求。
  1. 条件：在编辑态输入新的投票人次或选项票数时 → `votePeopleChanged` 标记 `votePeopleIsChanged = true`；`countChange(item, option)` 标记题目与选项 `changed = true` 并实时重算该题 `item.total` 及进度条占比。 → 结果：前端即时更新该题总票数与各选项百分比进度条。 （`src/views/activity/vote/voteResult.vue#L190-L209`）
  2. 条件：点击「确定」，通过数值校验且存在实际变更时 → 组装仅包含已变更题目与选项的 `params`（含 `questionnaireId`、`shId`、`questions` 及变更时的 `voteCount`），调用 `updateVoteCount(params)` 提交更新。（`callId`: activitySet__voteResult__c004__updateVoteCount） → 结果：按 `res.errno === 0` 展示成功或警告提示；成功时退出编辑态并重置 `votePeopleIsChanged = false`。 （`src/views/activity/vote/voteResult.vue#L212-L266`）
  3. 条件：仅在 `updateVoteCount` 返回 `res.errno === 0` 时 → 重新执行 `getVoteRes()` 与 `getStatisticalData()` 拉取后端最新票数与汇总数据。（`callId`: activitySet__voteResult__c002__questionsWithOptions, activitySet__voteResult__c003__statisticalData） → 结果：页面展示与服务端一致的最新投票统计结果。 （`src/views/activity/vote/voteResult.vue#L258-L264`）

### 取消修改票数并按需回滚统计数据（`cancel_edit_vote_counts`）
- **触发入口**：`取消` / `@click="cancel"`（`src/views/activity/vote/voteResult.vue#L32-L34`）
- **前置条件**：当前处于编辑模式（`v-if="changeable"`）。
  1. 条件：点击「取消」时，仅当存在未提交改动（`votePeopleIsChanged || list.some(q => q.changed)`）时重新请求接口 → 将 `changeable` 与 `votePeopleIsChanged` 置为 `false`；若用户已修改过任意数值，重新调用 `getVoteRes()` 与 `getStatisticalData()` 恢复服务端原始值。（`callId`: activitySet__voteResult__c002__questionsWithOptions, activitySet__voteResult__c003__statisticalData） → 结果：退出编辑态并丢弃本地未保存的票数修改。 （`src/views/activity/vote/voteResult.vue#L270-L290`）

### 关闭标签并返回上一页（`return_parent_page`）
- **触发入口**：`返 回` / `@click="returnParentPage()"`（`src/views/activity/vote/voteResult.vue#L8`）
- **前置条件**：页面顶部导航栏已渲染。
  1. 条件：无条件 → 执行 `returnParentPage()` 调用 `this.$closeTagView()` 与 `this.$router.go(-1)`。 → 结果：关闭当前标签页并返回来源页面。 （`src/views/activity/vote/voteResult.vue#L184-L187`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__voteResult__c001__detailList` | 初始化 | `GET /admin/questionnaire/questionnaireDetail` | `c883c0c0575ef23f1ca3bc79e087dcc52dcdbfb34be8ebe36b87a430c7e3199f` | if (!this.id) return ; if (!this.questionName) | `src/views/activity/vote/voteResult.vue#L116-L119` |
| `activitySet__voteResult__c002__questionsWithOptions` | getVoteRes | `GET /admin/questionnaire/questionsWithOptions` | `ba0534f66fedbbe7c3eda3e3f2931325495d160f2562620fad76210af99c9ca4` | - | `src/views/activity/vote/voteResult.vue#L152-L156` |
| `activitySet__voteResult__c003__statisticalData` | getStatisticalData | `GET /admin/questionnaire/statisticalData` | `5c0892457cfb5f3b2f533de2be62e1c1c215ce2423496e722e57ceb40e63089f` | - | `src/views/activity/vote/voteResult.vue#L174-L177` |
| `activitySet__voteResult__c004__updateVoteCount` | 确定 | `POST /admin/questionnaire/updateVoteCount` | `d9a52b682430264d1227914bada5adc1094e24ba66729195dffd0c0043c7c1c9` | if (!this.voteData.votePeoples \|\| this.voteData.votePeoples < 0) { return this.$message.warning('请输入正确的投票人次数量！') ; if (!this.votePeopleIsChanged && params.questions.length === 0... | `src/views/activity/vote/voteResult.vue#L256` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__voteResult__c001__detailList` | `data.title` | `title` | 是 | - | `src/views/activity/vote/voteResult.vue#L122` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/activity/vote/voteResult.vue#L186`）

## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/questionnaire/updateVoteCount`：批量更新投票人次与被修改选项的票数。（`src/views/activity/vote/voteResult.vue#L256-L265`）
- **[route_navigation]** `$router.go(-1)`：点击「返 回」关闭当前标签页并返回上一历史路由。（`src/views/activity/vote/voteResult.vue#L184-L187`）

- **边界/异常**：路由缺少 `query.id` → `created()` 直接 `return`，不发起任何统计或详情接口，页面展示「暂无数据」。（`src/views/activity/vote/voteResult.vue#L73`, `src/views/activity/vote/voteResult.vue#L112-L114`）
- **边界/异常**：修改票数时将投票人次或选项票数设为 `0`、空值或负数 → `submitVote()` 使用 `!this.voteData.votePeoples || ... < 0` 与 `!selectCount || parseInt(selectCount) < 0` 校验，因数值 `0` 为假值也会被拦截并提示「请输入正确的投票人次数量！」或「请输入正确的投票数量！」。（`src/views/activity/vote/voteResult.vue#L219-L221`, `src/views/activity/vote/voteResult.vue#L234-L236`）
- **边界/异常**：进入修改票数模式后未改任何值直接点击「确定」 → `!this.votePeopleIsChanged && params.questions.length === 0` 分支直接将 `changeable` 置为 `false` 并返回，不调用 `updateVoteCount`。（`src/views/activity/vote/voteResult.vue#L250-L254`）
- **边界/异常**：题目 `item.list` 为空数组时初始化计算 `item.total` → `getVoteRes()` 使用 `eval(totalList.join("+"))` 计算总票数，空数组时 `eval("")` 返回 `undefined`，百分比计算 `percentage()` 因 `!total` 兜底返回 `0`。（`src/views/activity/vote/voteResult.vue#L143-L145`, `src/views/activity/vote/voteResult.vue#L161-L169`）

## 八、待核实项与不确定性

- 无显式不确定项。
