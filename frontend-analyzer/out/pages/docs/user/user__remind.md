# `/user/remind` — 会员管理 > 生日提醒

- **`pageId`**：`user__remind` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/member/memberList/remind/remind.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1218-L1226`

## 一、页面概览

该页面为「会员管理 / 生日提醒」列表页（`/user/remind`），静态路由配置 `meta.hidden: true` 且受后端 `res.path` 控制左侧菜单显隐，但路由守卫 `beforeEach` 不按 `res.path` 拦截 URL 直达，已登录管理员可直接访问。首屏默认以「任职」视图（`viewType = 2`）并发调用 2 次 `GET /admin/job/listV2`（分支机构与专委会职务）加载职务筛选项并调用 `GET /admin/home/birthday_user_list` 拉取本周过生日人员列表（切换至「会员」视图时改调 `type = 1` 的 `GET /admin/job/listV2`）；支持按本周/月份、职务及视图筛选，通过共享组件 `comp__components__smsDialog__smsDialog` 发送生日祝福短信，弹窗标记生日已处理及备注（`POST /admin/home/process_user_birthday`），以及点击姓名打开用户详情抽屉。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 生日提醒」（`/user/remind`），静态路由标记 `meta.hidden: true`，通常由工作台或会员管理入口跳转进入。
- **URL 参数**：本页面未读取路由 `query` 或 `params` 参数。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/remind`） · 静态隐藏：`True`
- 静态路由已设置 `meta.hidden: true`，且在 `getAddRoute` 中按后端返回的 `res.path` 是否包含 `/user/remind` 计算左侧菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 月份选择器 `el-date-picker` 仅在 `v-if="searchType === '按月查询'"` 时渲染，且 `:clearable="false"`。
- 表格随 `isMemberView`（`Number(viewType) === 1`）切换显示列：`v-if="isMemberView"` 时显示「会员等级」列（`jobName`），否则（默认任职视图 `viewType === 2`）显示「任职信息」列（将分号替换为换行展示）。
- 生日列中「阴历」标签仅在 `v-if="scope.row.isLunar"` 时展示；姓名文本在 `!isIdEmpty(userId)` 时附加可点击链接样式 `xhy-link-o`。
- 状态列根据 `scope.row.birthdayProcessed` 显示「已处理」或橙色「未处理」，短信图标颜色随 `scope.row.birthdaySmsSend` 区分；操作列按钮文案随处理状态显示「已处理」或「处理」，对应弹窗标题与提交按钮文案同步切换为「已处理该会员生日 / 修改备注」或「处理该会员生日 / 确 定」。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 3 个后端接口（5 个调用点）均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：默认初始视图 `viewType === 2`（任职视图）时 → 执行 `loadJobOptions()`，通过 `Promise.all` 并发调用两次 `memberJobList`（分别传入 `{ shId, type: 2, branchType: 1, branchId: 0 }` 与 `{ shId, type: 2, branchType: 2, branchId: 0 }`），合并去重后作为「任职职务」多选筛选项 `jobOptions`。（覆盖 `callId`: user__remind__c002__memberJobList, user__remind__c003__memberJobList）；结果：填充任职职务下拉选项（并按 `branchType` 附加「（分支机构）」或「（专委会）」后缀）。 （证据：`src/views/member/memberList/remind/remind.vue#L158-L173`, `src/views/member/memberList/remind/remind.vue#L226-L265`）
2. **[created]** 条件：无条件 → 执行 `getRemindList()`，携带 `shId`、`month=''`（本周模式）、`page=1`、`size=10`、`viewType=2` 调用 `birthdayList` 拉取生日提醒分页数据。（覆盖 `callId`: user__remind__c004__birthdayList）；结果：接口返回 `errno === 0` 时计算序号 `index` 渲染表格 `remindList`，并更新顶部「生日处理：processedCount/total」计数与分页总数。 （证据：`src/views/member/memberList/remind/remind.vue#L170-L173`, `src/views/member/memberList/remind/remind.vue#L296-L320`）

## 四、用户核心交互流

### 切换会员/任职视图、时间维度、职务筛选与分页查询（`switch_view_type_and_filter_birthdays`）
- **触发入口**：`本周/按月查询单选 / 月份选择框 / 职务等级多选下拉 / 会员/任职视图切换 / 分页器` / `@change="searchTypeChange" / @change="monthChange" / @change="jobFilterChange" / @change="viewTypeChange" / @current-change="getRemindList" / @size-change="getRemindList"`（`src/views/member/memberList/remind/remind.vue#L9-L18`, `src/views/member/memberList/remind/remind.vue#L33-L42`, `src/views/member/memberList/remind/remind.vue#L91-L95`）
- **前置条件**：月份选择器仅在 `searchType === '按月查询'` 时可见。
  1. 条件：切换「会员 / 任职」视图（`viewTypeChange`）时 → 清空 `filterJobIds` 与 `jobOptions` 并重置 `page = 1`，重新执行 `loadJobOptions()`：当 `viewType === 1`（会员视图）时调用 `memberJobList({ shId, type: 1 })`；当 `viewType === 2`（任职视图）时并发调用 `branchType=1` 与 `branchType=2` 两次 `memberJobList`（并校验视图未在异步期间变更以防竞态串写）。（`callId`: user__remind__c001__memberJobList, user__remind__c002__memberJobList, user__remind__c003__memberJobList） → 结果：更新职务/会员等级下拉选项并切换表格展示列。 （`src/views/member/memberList/remind/remind.vue#L213-L219`, `src/views/member/memberList/remind/remind.vue#L235-L265`）
  2. 条件：视图切换、时间/月份/职务筛选变更或分页变更时 → 在 `searchTypeChange` 切换为「本周」时置空 `month`，切换为「按月查询」时默认设为当月 1 号；随后调用 `getRemindList()` 携带 `month`、`viewType`、逗号拼接的 `jobIds`（如有）及分页参数请求 `birthdayList`。（`callId`: user__remind__c004__birthdayList） → 结果：刷新生日提醒表格数据与已处理进度统计。 （`src/views/member/memberList/remind/remind.vue#L190-L224`, `src/views/member/memberList/remind/remind.vue#L296-L320`）

### 打开短信弹窗发送生日祝福短信（`send_birthday_sms_notification`）
- **触发入口**：`短信通知图标` / `@click="sendNote(scope.row)"`（`src/views/member/memberList/remind/remind.vue#L78-L79`）
- **前置条件**：若 `row.birthdaySmsSend` 为真（已发过短信），需先通过 `$confirm('已发送过短信，还要发送吗？')` 二次确认。
  1. 条件：未发过短信或二次确认通过后 → 构造 `smsObj = { type: 3, vis: true, title: '生日祝福', row }`，打开共享短信发送弹窗 `sms-dialog`（`comp__components__smsDialog__smsDialog`）。 → 结果：弹出短信发送对话框执行模板查询与批量发送。 （`src/views/member/memberList/remind/remind.vue#L97`, `src/views/member/memberList/remind/remind.vue#L272-L288`）
  2. 条件：短信发送成功触发 `@success="successSms"` 时 → 延迟 1000ms（`setTimeout`）后重新调用 `getRemindList()` 刷新列表状态。（`callId`: user__remind__c004__birthdayList） → 结果：列表同步更新该人员的短信发送标记 `birthdaySmsSend`。 （`src/views/member/memberList/remind/remind.vue#L97`, `src/views/member/memberList/remind/remind.vue#L290-L294`）

### 标记生日已处理或修改处理备注（`mark_birthday_processed_or_edit_note`）
- **触发入口**：`处理 / 已处理 / 弹窗「确 定」或「修改备注」` / `@click="handled(scope.row)" / @click="_handled"`（`src/views/member/memberList/remind/remind.vue#L84-L86`, `src/views/member/memberList/remind/remind.vue#L113`）
- **前置条件**：行记录必须存在 `row.id`（`if (!row.id) return`）。
  1. 条件：点击行内「处理 / 已处理」且 `row.id` 存在时 → 回填 `note = row.note`、`isProcessed = row.birthdayProcessed`、`currentId = row.userId`，打开生日处理备注弹窗（`processedVis = true`）。 → 结果：展示选填备注输入框，允许录入或更新处理结果。 （`src/views/member/memberList/remind/remind.vue#L99-L116`, `src/views/member/memberList/remind/remind.vue#L322-L328`）
  2. 条件：点击弹窗确认按钮（`_handled`）时 → 调用 `birthdayState` 提交 `shId`、`note`、`userId: currentId`；返回 `errno === 0` 时关闭弹窗并重新调用 `getRemindList()` 刷新列表。（`callId`: user__remind__c005__birthdayState, user__remind__c004__birthdayList） → 结果：更新处理状态与备注，顶部已处理统计计数同步刷新。 （`src/views/member/memberList/remind/remind.vue#L340-L354`）

### 查看用户详情抽屉或返回上一页（`open_user_drawer_or_return`）
- **触发入口**：`姓名链接 / 返回` / `@click="drawerOpen({type:'toUser',idObj:{userId: userId}})" / @click="returnBack"`（`src/views/member/memberList/remind/remind.vue#L43`, `src/views/member/memberList/remind/remind.vue#L51-L53`）
- **前置条件**：无额外权限限制。
  1. 条件：点击列表行中的姓名时 → 调用 `drawerOpen({ type: 'toUser', idObj: { userId } })` 打开页面挂载的 `<user-drawer>`。 → 结果：在侧边抽屉中展示该用户的详细资料。 （`src/views/member/memberList/remind/remind.vue#L51-L53`, `src/views/member/memberList/remind/remind.vue#L118`）
  2. 条件：点击顶部「返回」按钮时 → 执行 `returnBack()`，关闭当前页签（`$closeTagView()`）并执行 `this.$router.go(-1)`。 → 结果：返回上一个历史路由页面。 （`src/views/member/memberList/remind/remind.vue#L356-L360`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__remind__c001__memberJobList` | loadJobOptions | `GET /admin/job/listV2` | `ec6caabed992e66bb1d1262d2d2cfcfac9c63ac7b7e62b9587eea1c42727e8c9` | if (view === 1) | `src/views/member/memberList/remind/remind.vue#L240` |
| `user__remind__c002__memberJobList` | loadJobOptions | `GET /admin/job/listV2` | `ec6caabed992e66bb1d1262d2d2cfcfac9c63ac7b7e62b9587eea1c42727e8c9` | - | `src/views/member/memberList/remind/remind.vue#L246` |
| `user__remind__c003__memberJobList` | loadJobOptions | `GET /admin/job/listV2` | `ec6caabed992e66bb1d1262d2d2cfcfac9c63ac7b7e62b9587eea1c42727e8c9` | - | `src/views/member/memberList/remind/remind.vue#L247` |
| `user__remind__c004__birthdayList` | getRemindList | `GET /admin/home/birthday_user_list` | `1f2646fe9c59ad946ea233464ca281ce263854a66914c9621a22f575f3e2d026` | - | `src/views/member/memberList/remind/remind.vue#L309` |
| `user__remind__c005__birthdayState` | {{ isProcessed ? '修改备注' : '确 定' }} | `POST /admin/home/process_user_birthday` | `7423248e58060962986ab0a9315cc38afe905c5114745ec405a52fb2db9105c0` | - | `src/views/member/memberList/remind/remind.vue#L347` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `user__remind__c001__memberJobList` | `data.list` | `list` | 是 | - | `src/views/member/memberList/remind/remind.vue#L242` |
| `user__remind__c004__birthdayList` | `data.list` | `list` | 是 | - | `src/views/member/memberList/remind/remind.vue#L312` |
| `user__remind__c004__birthdayList` | `data.total` | `total` | 是 | - | `src/views/member/memberList/remind/remind.vue#L317` |
| `user__remind__c004__birthdayList` | `data.processedCount` | `processedCount` | 是 | - | `src/views/member/memberList/remind/remind.vue#L318` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__smsDialog__smsDialog`（`src/components/smsDialog/smsDialog.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/member/memberList/remind/remind.vue#L359`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__smsDialog__smsDialog`：点击状态列短信图标设置 `smsObj.vis = true`，打开短信发送弹窗给过生日人员发送祝福短信。（`src/views/member/memberList/remind/remind.vue#L97`, `src/views/member/memberList/remind/remind.vue#L272-L288`）
- **[api_mutation]** `POST /admin/home/process_user_birthday`：标记指定用户生日已处理并保存/更新处理备注。（`src/views/member/memberList/remind/remind.vue#L347-L353`）
- **[timer_poll]** `setTimeout(getRemindList, 1000)`：短信发送成功回调 `successSms` 后延迟 1 秒重新拉取生日提醒列表。（`src/views/member/memberList/remind/remind.vue#L290-L294`）

- **边界/异常**：分页器调整每页条数（`@size-change="getRemindList"`）时当前页码大于 1 → 直接触发 `getRemindList` 而未将 `page` 重置为 1，页码过大时可能返回空列表。（`src/views/member/memberList/remind/remind.vue#L91-L95`）
- **边界/异常**：已发送过短信的记录再次点击短信图标后取消 `$confirm` 弹窗 → `this.$confirm(...).then(...)` 未附带 `.catch()`，取消时会产生未捕获的 Promise rejection。（`src/views/member/memberList/remind/remind.vue#L279-L284`）
- **边界/异常**：点击「处理 / 已处理」但行数据缺少 `row.id` → `handled(row)` 直接 `return`，不打开处理弹窗且无提示。（`src/views/member/memberList/remind/remind.vue#L322-L323`）
- **边界/异常**：快速切换「会员 / 任职」视图导致旧的 `memberJobList` 请求滞后返回 → `loadJobOptions()` 通过对比闭包 `view` 与当前 `Number(this.viewType)` 丢弃过期响应，避免旧视图职务选项覆盖新视图。（`src/views/member/memberList/remind/remind.vue#L236-L264`）

## 八、待核实项与不确定性

- 无显式不确定项。
