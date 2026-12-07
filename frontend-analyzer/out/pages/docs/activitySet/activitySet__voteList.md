# `/activitySet/voteList` — 活动管理 > 投票评选

- **`pageId`**：`activitySet__voteList` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/activity/vote/voteList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2107-L2114`

## 一、页面概览

该页面为「活动管理 / 投票评选」列表管理页（`/activitySet/voteList`），左侧菜单显隐由后端 `res.path` 控制，路由直达仅要求登录态且无超管级别拦截。首屏从 Vuex `state.voteListState` 恢复分页参数后调用 `GET /admin/questionnaire/questionnaireList`（固定 `type=2`）加载投票评选列表，并在销毁时通过 `VOTE_LIST_STATE` 持久化当前分页；支持新增/编辑跳转（`/activitySet/voteDetail`）、设置题目跳转（`/activitySet/voteQuestList`）、查看投票结果跳转（`/activitySet/voteResult`）、发送消息通知跳转（`/notice/msgSend`），以及行内上线/下线/私密切换、推送首页轮播（`xhy-info-service`）、生成小程序码、弹窗复制和删除操作。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 投票评选」（`/activitySet/voteList`），当后端返回的菜单路径包含 `/activitySet/voteList` 时在左侧导航栏可见，点击进入。
- **URL 参数**：本页面未读取路由 `query` 或 `params` 参数。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/voteList`） · 静态隐藏：`False`
- 静态路由未设置 `meta.hidden`，由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/activitySet/voteList` 动态决定左侧菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接通过 URL 访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 「配图」列仅在 `v-if="scope.row.thumbImg"` 时渲染可放大预览的 `<el-image>`。
- 「状态」列按 `scope.row.publishStatus` 分别渲染 `0`（已下线）、`1`（已上线）、`2`（私密），且均可直接点击触发状态切换；其右侧始终渲染「通知」图标。
- 操作列「上轮播」按钮仅在 `v-if="scope.row.publishStatus === 1"`（已上线）时显示；「设为私密 / 取消私密」文案随 `scope.row.publishStatus === 2` 动态切换。
- 其余按钮（添加投票、编辑、设置题目、投票结果、小程序码、复制、删除）均无 `v-perm` 或额外状态门禁；复制弹窗「确 定」按钮带 `v-prevent-re-click` 与 `:loading="copyDialog.loading"`。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：6 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 6 个后端接口中，5 个位于 `xhy-api` 服务、1 个（`POST /admin/infoApp/homeSlide/add`）位于 `xhy-info-service` 服务，均统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 从 Vuex `this.$store.state.voteListState` 读取缓存的 `page` 与 `limit`（默认 `1` 与 `10`），随后调用 `getList()` 传入 `page`、`limit`、`shId` 及 `type: 2` 请求 `questionList`。（覆盖 `callId`: activitySet__voteList__c003__questionList）；结果：成功时写入 `list` 与 `count`，为每条记录计算分页序号 `index`，若存在 `selectedRow` 则调用 `resetChoose()` 恢复勾选；离开页面时在 `beforeDestroy` 中 `commit('VOTE_LIST_STATE', { page, limit })`。 （证据：`src/views/activity/vote/voteList.vue#L127-L140`, `src/views/activity/vote/voteList.vue#L199-L219`）

## 四、用户核心交互流

### 分页浏览投票评选列表（`paginate_vote_list`）
- **触发入口**：`底部分页器` / `@current-change="handleCurrentChange" / @size-change="handleSizeChange"`（`src/views/activity/vote/voteList.vue#L78-L81`）
- **前置条件**：无额外门禁；调整每页条数时重置 `page = 1`。
  1. 条件：翻页或调整每页显示条数时 → 调用 `getList()` 重新请求 `questionList`（`type: 2`）。（`callId`: activitySet__voteList__c003__questionList） → 结果：刷新表格数据、行序号与总条数。 （`src/views/activity/vote/voteList.vue#L199-L219`, `src/views/activity/vote/voteList.vue#L328-L337`）

### 切换投票上线、下线或私密状态（`toggle_vote_publish_status`）
- **触发入口**：`已下线 / 已上线 / 私密 / 设为私密 / 取消私密` / `@click.stop="publish(scope.row, scope.$index, targetStatus)"`（`src/views/activity/vote/voteList.vue#L38-L54`, `src/views/activity/vote/voteList.vue#L66-L69`）
- **前置条件**：需通过 `$confirm` 二次确认（根据目标状态展示设为私密、取消私密、上线或下线提示文案）。
  1. 条件：用户确认后 → 调用 `questionPubulish` 提交 `shId`、`id: row.id`、`publishStatus`（字符串形式）与 `publishTime: ''`。（`callId`: activitySet__voteList__c004__questionPubulish） → 结果：成功时原地更新 `row.publishStatus` 并 `splice` 刷新表格行、弹出「操作成功」；失败时弹出警告提示。 （`src/views/activity/vote/voteList.vue#L234-L266`）

### 弹窗输入新标题并复制投票（`copy_vote_with_dialog`）
- **触发入口**：`复制 -> 确 定` / `@click.stop="voteCopyClick(scope.row)" / @click="confirmCopy"`（`src/views/activity/vote/voteList.vue#L72`, `src/views/activity/vote/voteList.vue#L83-L93`）
- **前置条件**：提交时 `copyDialog.loading` 为 `false`，且 `questionnaireId` 与 `newTitle` 均非空。
  1. 条件：点击行内「复制」 → 写入 `copyDialog.questionnaireId = row.id` 并打开复制弹窗 `copyDialog.visible = true`（关闭弹窗后 `@closed="resetCopyDialog"` 自动清空参数）。 → 结果：展示输入新标题对话框。 （`src/views/activity/vote/voteList.vue#L83`, `src/views/activity/vote/voteList.vue#L160-L163`, `src/views/activity/vote/voteList.vue#L187-L190`）
  2. 条件：填写非空新标题并点击「确 定」后 → 置 `copyDialog.loading = true` 并调用 `copyQuestionnaire` 提交 `shId`、`questionnaireId`、`newQuestionnaireName` 与 `type: 2`。（`callId`: activitySet__voteList__c002__copyQuestionnaire） → 结果：弹出结果提示并在 `finally` 关闭按钮 loading；成功时关闭弹窗。 （`src/views/activity/vote/voteList.vue#L165-L185`）
  3. 条件：仅在 `copyQuestionnaire` 返回 `res.errno === 0` 时 → 重新调用 `getList()` 刷新投票列表。（`callId`: activitySet__voteList__c003__questionList） → 结果：表格刷新显示复制生成的新投票记录。 （`src/views/activity/vote/voteList.vue#L178-L181`）

### 删除投票评选记录（`delete_vote`）
- **触发入口**：`删除` / `@click.stop="del(scope.row, scope.$index)"`（`src/views/activity/vote/voteList.vue#L73`）
- **前置条件**：需通过 `$confirm('确认删除此条问卷调查吗？')` 二次确认。
  1. 条件：用户确认删除后 → 调用 `delQuestionList(row.id, { shId })` 删除目标投票。（`callId`: activitySet__voteList__c005__delQuestionList） → 结果：失败时弹出 warning 提示；成功时调整页码并刷新列表。 （`src/views/activity/vote/voteList.vue#L268-L287`）
  2. 条件：仅在 `delQuestionList` 返回 `res.errno === 0` 时 → 经 `delUpdatePage` 修正页码后重新调用 `getList()`。（`callId`: activitySet__voteList__c003__questionList） → 结果：表格移除已删除记录并弹出「操作成功」。 （`src/views/activity/vote/voteList.vue#L275-L282`）

### 将已上线投票推送至首页轮播（`push_vote_to_home_slide`）
- **触发入口**：`上轮播` / `@click="popupDialog_slide(scope.row)"`（`src/views/activity/vote/voteList.vue#L70`）
- **前置条件**：`scope.row.publishStatus === 1`。；需通过 `$confirm` 二次确认，且 `row.id` 与 `row.thumbImg` 均非空。
  1. 条件：用户确认推送且 `params.articleId`、`params.slideImg` 均非空时 → 构造轮播参数（`infoType: 5`，`slideType: 0`，`publishStatus: 1`，`slideImg: row.thumbImg`，`slideTitle: row.title`）并调用 `addHomeSlide(params)`。（`callId`: activitySet__voteList__c006__addHomeSlide） → 结果：向 `xhy-info-service` 添加首页轮播，按返回码弹出成功或警告提示。 （`src/views/activity/vote/voteList.vue#L355-L383`）

### 生成并查看投票小程序码（`generate_vote_wxcode`）
- **触发入口**：`小程序码` / `@click.stop="clickWxCode(scope.row)"`（`src/views/activity/vote/voteList.vue#L71`）
- **前置条件**：`row && row.id` 存在。
  1. 条件：仅在 `row && row.id` 成立时 → 调用 `getWxCode` 传入 `shId`、`path: 'package-vote/pages/voteDetail/voteDetail'` 与 `scene: `${row.id}``。（`callId`: activitySet__voteList__c001__getWxCode） → 结果：成功时通过 `$alert`（`dangerouslyUseHTMLString: true`）弹窗展示小程序码图片。 （`src/views/activity/vote/voteList.vue#L143-L158`）

### 跳转新增/编辑投票、设置题目、投票结果与消息通知页（`navigate_vote_downstream_pages`）
- **触发入口**：`添加投票 / 编辑 / 设置题目 / 投票结果 / 通知` / `add() / update(scope.row) / detailList(scope.row) / answerList(scope.row) / dialogShow(scope.row)`（`src/views/activity/vote/voteList.vue#L8`, `src/views/activity/vote/voteList.vue#L56`, `src/views/activity/vote/voteList.vue#L63-L65`）
- **前置条件**：无额外门禁。
  1. 条件：点击对应操作按钮时 → 分别调用 `$router.push` 跳转至：新增/编辑 `/activitySet/voteDetail`（编辑带 `id`）；设置题目 `/activitySet/voteQuestList`（带 `id, questionName`）；投票结果 `/activitySet/voteResult`（带 `id, questionName`）；发送通知 `/notice/msgSend`（带 `msgType: 16, id`）。 → 结果：离开前 `beforeDestroy` 将 `page` 与 `limit` 写入 Vuex `VOTE_LIST_STATE`，并进入目标子页面。 （`src/views/activity/vote/voteList.vue#L127-L132`, `src/views/activity/vote/voteList.vue#L192-L197`, `src/views/activity/vote/voteList.vue#L290-L324`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__voteList__c001__getWxCode` | 小程序码 | `GET /admin/sms/getWxCode` | `cf4199b7538c2d3e3e9db44ade012b78f75e4f9805bc81903dc8a9619da243c8` | if (!row \|\| !row.id) return | `src/views/activity/vote/voteList.vue#L146-L150` |
| `activitySet__voteList__c002__copyQuestionnaire` | 确 定 | `POST /admin/questionnaire/copyQuestionnaire` | `30da00908d0a881592f5f787867f4236654246de61da22a13a5c65405ae4c966` | if (!this.copyDialog.questionnaireId) return this.$message.info('请重新点击复制！') ; if (!this.copyDialog.newTitle) return this.$message.warning('标题不能为空！') | `src/views/activity/vote/voteList.vue#L171-L176` |
| `activitySet__voteList__c003__questionList` | 初始化/加载 | `GET /admin/questionnaire/questionnaireList` | `382f333a5b3255a52f0bb4ab91334dcdb5c85ad2cbfdf8769318d72dd76b22af` | - | `src/views/activity/vote/voteList.vue#L200-L205` |
| `activitySet__voteList__c004__questionPubulish` | 已下线 | `POST /admin/questionnaire/publish` | `19603f019cd5f43b2425b37ae6fc49e9e33f45d3c92c193dd08b43e1f5f3599f` | - | `src/views/activity/vote/voteList.vue#L247-L252` |
| `activitySet__voteList__c005__delQuestionList` | 删除 | `POST /admin/questionnaire/{*}/questionnaireDelete` | `9591a7db11efc52936a000db99571ff31d322898b4e7e32993bf28e21656c422` | - | `src/views/activity/vote/voteList.vue#L272-L274` |
| `activitySet__voteList__c006__addHomeSlide` | submit_slide | `POST /admin/infoApp/homeSlide/add` | `9031d33138f122426fc4504a7078925fa70f6b153e84cb6ae50b2d88b99f7b4e` | if (!params.articleId) return; ; if (!params.slideImg) return this.$message.warning('请上传配图！'); | `src/views/activity/vote/voteList.vue#L376` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__voteList__c003__questionList` | `data.list` | `list` | 是 | - | `src/views/activity/vote/voteList.vue#L209` |
| `activitySet__voteList__c003__questionList` | `data.count` | `count` | 是 | - | `src/views/activity/vote/voteList.vue#L215` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `notice__msgSend`（参数：msgType, id，`src/views/activity/vote/voteList.vue#L193-L196`）
  - `push` → `activitySet__voteQuestList`（参数：id, questionName，`src/views/activity/vote/voteList.vue#L291-L297`）
  - `push` → `activitySet__voteResult`（参数：id, questionName，`src/views/activity/vote/voteList.vue#L301-L307`）
  - `push` → `activitySet__voteDetail`（参数：id，`src/views/activity/vote/voteList.vue#L312-L317`）
  - `push` → `activitySet__voteDetail`（参数：无，`src/views/activity/vote/voteList.vue#L321-L323`）

## 七、副作用与异常边界

- **[vuex_write]** `commit:VOTE_LIST_STATE`：组件销毁时在 `beforeDestroy` 持久化当前分页参数 `{ page, limit }` 至 Vuex。（`src/views/activity/vote/voteList.vue#L127-L132`）
- **[api_mutation]** `POST /admin/questionnaire/publish`：修改投票上线、下线或私密发布状态。（`src/views/activity/vote/voteList.vue#L247-L252`）
- **[api_mutation]** `POST /admin/questionnaire/copyQuestionnaire`：按新标题复制指定投票（`type: 2`）。（`src/views/activity/vote/voteList.vue#L171-L176`）
- **[api_mutation]** `POST /admin/questionnaire/{*}/questionnaireDelete`：删除指定投票记录。（`src/views/activity/vote/voteList.vue#L272-L274`）
- **[api_mutation]** `POST /admin/infoApp/homeSlide/add`：将已上线投票推送到 `xhy-info-service` 首页轮播（`infoType: 5`）。（`src/views/activity/vote/voteList.vue#L376`）
- **[route_navigation]** `activitySet__voteDetail`：点击「添加投票」或「编辑」跳转至 `/activitySet/voteDetail`。（`src/views/activity/vote/voteList.vue#L311-L324`）
- **[route_navigation]** `activitySet__voteQuestList`：点击「设置题目」跳转至 `/activitySet/voteQuestList`。（`src/views/activity/vote/voteList.vue#L290-L298`）
- **[route_navigation]** `activitySet__voteResult`：点击「投票结果」跳转至 `/activitySet/voteResult`。（`src/views/activity/vote/voteList.vue#L300-L308`）
- **[route_navigation]** `notice__msgSend`：点击「通知」跳转至 `/notice/msgSend`（`msgType: 16`）。（`src/views/activity/vote/voteList.vue#L192-L197`）

- **边界/异常**：推送上轮播时该投票未配置配图 `row.thumbImg` → `submit_slide()` 拦截并弹出「请上传配图！」警告，不调用 `addHomeSlide`。（`src/views/activity/vote/voteList.vue#L373-L374`）
- **边界/异常**：`handleCurrentChange(val)` 误将页码赋值给未声明的 `this.pager` 而非 `this.page` → 因模板 `<el-pagination :current-page.sync="page">` 已通过 `.sync` 更新 `this.page`，翻页请求仍能携带正确页码，但 `this.pager = val` 为冗余笔误赋值。（`src/views/activity/vote/voteList.vue#L78`, `src/views/activity/vote/voteList.vue#L328-L331`）
- **边界/异常**：点击「删除」时的二次确认弹窗文案沿用了问卷模块提示语 → 弹窗提示文字为「确认删除此条问卷调查吗？」而非投票专用文案。（`src/views/activity/vote/voteList.vue#L269`）

## 八、待核实项与不确定性

- 无显式不确定项。
