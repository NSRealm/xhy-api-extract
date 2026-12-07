# `/user/sessionSet` — 会员管理 > 届数设置

- **`pageId`**：`user__sessionSet` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/member/memberList/pastMember/sessionSet.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1558-L1566`

## 一、页面概览

该页面为「会员管理 / 届数设置」管理页（`/user/sessionSet`），静态路由配置 `meta.hidden: true` 不在左侧菜单显示，路由守卫仅要求已登录态且不按 `res.path` 拦截 URL 直达。页面通过 `query.mode === 'org'` 区分「机构届次模式」与「协会历届会员模式」，首屏及路由 `query` 变更时分别调用 `GET /admin/organization/sessions` 或 `GET /admin/chamberSession/list` 拉取届次列表。支持新增/编辑届次与起止时间、向后换届、机构模式下设为当前届（`POST /admin/organization/setCurrentSession`）与查看该届任职（跳转 `/org/branchDetail` 或 `/org/councilSetting`），以及非机构模式下删除最后一届（`POST /admin/chamberSession/delete`）与返回对应来源页（`/user/pastMember`、`/org/branchList` 或 `/org/councilSetting`）。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 届数设置」（`/user/sessionSet`），因静态路由声明 `meta.hidden: true` 不在左侧菜单显示，通常从历届会员列表（`/user/pastMember`）、理事会设置（`/org/councilSetting`）或分支机构管理页携带模式与机构 `query` 参数进入。
- **URL 参数**：`query.mode`：模式开关，`mode === 'org'` 时启用机构届次模式（`orgMode = true`），否则为协会历届会员模式。；`query.headquarters`：总会标识，`String(headquarters) === '1'` 时 `headquartersMode = true`，顶部展示机构名与「总会」标签。；`query.orgName`：机构名称，顶部展示并在跳转 `/org/branchDetail` 时作为 `branchName` 透传，缺省为 `'机构'`。；`query.branchId`：分支机构 ID（转为数值 `orgBranchId`，缺省 `0`），`> 0` 代表分支机构，否则代表总会机构。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/sessionSet`） · 静态隐藏：`True`
- 静态路由已声明 `meta.hidden: true`，并归属 `asyncRouterMap` 受后端菜单路径 `res.path`（`/user/sessionSet`）匹配逻辑控制，因此在左侧导航栏默认隐藏。
- 无 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按 `res.path` 拦截 URL 直达，已登录管理员可直接访问。

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部标题区：`v-if="headquartersMode"` 展示 `orgName` 与「总会」标签；`v-else-if="orgMode"` 展示 `orgName`。
- 顶部「换届」按钮受 `v-if="!(orgMode && orgBranchId > 0)"` 控制，即在分支机构模式下隐藏换届入口；「新增届数」「返回」按钮始终显示。
- 历届添加/编辑弹窗中，「届数」数字输入框仅在 `v-if="orgMode"` 时显示，且编辑已有届时 `:disabled="!!sessionObj.id"` 禁止修改届号（仅允许改起止时间）。
- 换届弹窗底部风险提示按 `v-if="orgMode"`（先将当前任职列表保存到历届并清空任职列表）与 `v-else`（无入会时间会员自动顺延到新一届）分模式展示。
- 表格「届数」列的「当前届」标签仅在 `v-if="orgMode && scope.row.current === true"` 时渲染。
- 操作列中：「编辑」始终显示；「任职」仅在 `v-if="orgMode"` 时显示；「设为当前届」仅在 `v-if="orgMode && scope.row.current !== true"` 时显示；「删除」仅在 `v-if="!orgMode && scope.$index == pastTimeList.length-1"`（非机构模式且为列表最后一行）时显示。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：10 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 10 处前端调用点全部命中后端契约（共 10 条路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[mounted]** 条件：无条件调用 `getPastMemberTime()`；按 `this.orgMode` 分支请求对应列表接口（同时 `watch: '$route.query'` 变化时再次执行） → 在 `orgMode === true` 时读取 Vuex `state.shId` 与 `orgBranchId` 调用 `organizationSessions({ shId, branchId })`；在 `orgMode === false` 时调用 `chamberSession({ shId, size: 100, page: 1 })`。（覆盖 `callId`: user__sessionSet__c001__organizationSessions, user__sessionSet__c002__chamberSession）；结果：当 `res.errno === 0` 时格式化每条届次的 `startTime`/`endTime`（截取 `YYYY-MM-DD`）、拼装 `label`（`第${sessionNum}届`）与 `index`，过滤掉缺失起止时间的记录并写入 `pastTimeList` 与 `count`。 （证据：`src/views/member/memberList/pastMember/sessionSet.vue#L216-L224`, `src/views/member/memberList/pastMember/sessionSet.vue#L258-L306`）

## 四、用户核心交互流

### 新增或编辑届次及届期时间（`add_or_edit_session`）
- **触发入口**：`新增届数 / 换届弹窗内「新增」 / 行内「编辑」 -> 弹窗「确 定」` / `@click="popupDialog_add()" / @click="popupDialog_add(scope.row)" -> @click="pastTime_add"`（`src/views/member/memberList/pastMember/sessionSet.vue#L14`, `src/views/member/memberList/pastMember/sessionSet.vue#L20-L46`, `src/views/member/memberList/pastMember/sessionSet.vue#L66-L67`, `src/views/member/memberList/pastMember/sessionSet.vue#L108`）
- **前置条件**：开始日期与结束日期均不可为空，且必须满足 `startTime < endTime`。；机构模式下新增/编辑时 `sessionNum` 必须为大于 0 的整数（编辑态届号锁定不可改，仅提交起止时间）。
  1. 条件：点击「新增届数」「新增」或「编辑」按钮时 → 执行 `popupDialog_add(row)`：编辑态回填当前行 `id`/`startTime`/`endTime`/`sessionNum`；新增态自动推算默认届号（机构模式取现有最大 `sessionNum + 1` 允许跳号，协会模式取 `pastTimeList.length + 1`），打开 `dialogVisible_add` 弹窗。 → 结果：展示届次添加/编辑表单弹窗（点击「取 消」关闭弹窗）。 （`src/views/member/memberList/pastMember/sessionSet.vue#L350-L379`）
  2. 条件：点击「确 定」且前端日期与届号校验通过时 → 执行 `pastTime_add()`：在 `orgMode` 下按 `params.id` 是否存在动态调用 `organizationUpdateSession` 或 `organizationAddSession`；非 `orgMode` 下动态调用 `chamberSessionUpdate` 或 `chamberSessionAdd`。（`callId`: user__sessionSet__c006__organizationAddSession, user__sessionSet__c007__organizationUpdateSession, user__sessionSet__c008__chamberSessionAdd, user__sessionSet__c009__chamberSessionUpdate） → 结果：关闭弹窗并按 `res.errno === 0` 展示成功或警告提示；成功时调用 `getPastMemberTime()` 刷新届次列表。 （`src/views/member/memberList/pastMember/sessionSet.vue#L382-L413`）
  3. 条件：仅在保存接口返回 `res.errno === 0` 时 → 重新执行 `getPastMemberTime()` 拉取最新届次列表。（`callId`: user__sessionSet__c001__organizationSessions, user__sessionSet__c002__chamberSession） → 结果：表格同步展示新增或修改后的届次与时间范围。 （`src/views/member/memberList/pastMember/sessionSet.vue#L403`, `src/views/member/memberList/pastMember/sessionSet.vue#L410`）

### 执行换届操作（`change_session`）
- **触发入口**：`换届 -> 选择目标届次 -> 确 定` / `@click="sessionChange_show" -> @change="selectChange" -> @click="changeChamberSession"`（`src/views/member/memberList/pastMember/sessionSet.vue#L13`, `src/views/member/memberList/pastMember/sessionSet.vue#L48-L87`）
- **前置条件**：非分支机构模式（`!(orgMode && orgBranchId > 0)`）。；已存在届次、存在当前届 `currentSession`，且存在比当前届更大的可选届次（`changeoverOptions` 非空，不支持往前换届）。；需在 `$confirm` 二次确认弹窗中点击确定。
  1. 条件：点击「换届」且校验存在当前届与下一可选届次时 → 执行 `sessionChange_show()`，默认选中当前届之后的最小届次并计算 `timeStartWithEnd`，打开换届弹窗 `dialogVisible_session`；切换下拉框时由 `selectChange` 同步新一届时间展示。 → 结果：展示换届目标选择与风险提示弹窗（弹窗内支持点击「新增」快速补建下一届）。 （`src/views/member/memberList/pastMember/sessionSet.vue#L157-L185`, `src/views/member/memberList/pastMember/sessionSet.vue#L243-L255`, `src/views/member/memberList/pastMember/sessionSet.vue#L308-L312`）
  2. 条件：点击「确 定」、目标届次合法且二次确认通过后 → 执行 `changeChamberSession()`，按 `this.orgMode` 动态调用 `organizationChangeSession` 或 `changeSession`，传入 `{ shId, sessionId: item.id }`。（`callId`: user__sessionSet__c003__organizationChangeSession, user__sessionSet__c004__changeSession） → 结果：关闭换届弹窗并按 `res.errno === 0` 展示成功或警告提示；成功时重新调用 `getPastMemberTime()` 刷新列表。 （`src/views/member/memberList/pastMember/sessionSet.vue#L314-L331`）

### 机构模式下设置当前届（`set_current_org_session`）
- **触发入口**：`设为当前届` / `@click="setCurrentSession(scope.row)"`（`src/views/member/memberList/pastMember/sessionSet.vue#L110-L111`）
- **前置条件**：处于机构模式且目标行非当前届（`orgMode && scope.row.current !== true`）。；需在 `$confirm` 提示框中确认（说明仅切换当前届归属，不搬动在任与历届名单）。
  1. 条件：用户确认弹窗后 → 调用 `organizationSetCurrentSession({ shId: this.$store.state.shId, sessionId: row.id })`。（`callId`: user__sessionSet__c005__organizationSetCurrentSession） → 结果：若 `res.errno !== 0` 按后端文案弹出警告（如换届中被拦截）；成功时提示「已设为当前届」并调用 `getPastMemberTime()` 刷新当前届标记。 （`src/views/member/memberList/pastMember/sessionSet.vue#L334-L348`）

### 协会模式下删除最后一届（`delete_last_chamber_session`）
- **触发入口**：`删除` / `@click="pastTime_delete(scope.row)"`（`src/views/member/memberList/pastMember/sessionSet.vue#L112-L114`）
- **前置条件**：非机构模式且为列表最后一行（`!orgMode && scope.$index == pastTimeList.length-1`），且 `row.id` 存在。；需在 `$confirm` 警告框中确认删除。
  1. 条件：仅在 `row.id` 存在且用户确认弹窗后 → 调用 `chamberSessionDelete({ sessionId: row.id })` 删除该届记录。（`callId`: user__sessionSet__c010__chamberSessionDelete） → 结果：按 `res.errno === 0` 弹出成功或警告提示；成功时调用 `getPastMemberTime()` 刷新届次列表。 （`src/views/member/memberList/pastMember/sessionSet.vue#L416-L430`）

### 查看届次任职名单或返回来源页（`view_session_members_and_return`）
- **触发入口**：`行内「任职」 / 顶部「返回」` / `@click="viewSessionMembers(scope.row)" / @click="returnBack()"`（`src/views/member/memberList/pastMember/sessionSet.vue#L15`, `src/views/member/memberList/pastMember/sessionSet.vue#L109`）
- **前置条件**：「任职」按钮仅在机构模式（`orgMode`）下可见。
  1. 条件：点击「任职」按钮时 → 若 `orgBranchId > 0` 则携带 `{ branchId: orgBranchId, branchName: orgName, tab: 'members', sessionId: row.id }` 跳转 `/org/branchDetail`；否则携带 `{ sessionId: row.id }` 跳转 `/org/councilSetting`。 → 结果：跳转至分会详情任职标签页或总会理事会设置页查看对应届次任职成员。 （`src/views/member/memberList/pastMember/sessionSet.vue#L432-L449`）
  2. 条件：点击顶部「返回」按钮时 → 调用 `this.$closeTagView()` 关闭当前页签；非机构模式跳转 `/user/pastMember`，机构模式下按 `orgBranchId > 0` 跳转 `/org/branchList` 或 `/org/councilSetting`。 → 结果：关闭届数设置页并返回对应业务入口页。 （`src/views/member/memberList/pastMember/sessionSet.vue#L451-L458`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__sessionSet__c001__organizationSessions` | getPastMemberTime | `GET /admin/organization/sessions` | `bc1d569a35188bc4f6424e797508fd9b35453f3fc8af4230f43b88608be1a81a` | if (this.orgMode) | `src/views/member/memberList/pastMember/sessionSet.vue#L260-L263` |
| `user__sessionSet__c002__chamberSession` | getPastMemberTime | `GET /admin/chamberSession/list` | `e281e5fb2fb07f988413097caf77a42a8f7b912faaeec70e6271ed27d83e0374` | else of if (this.orgMode) | `src/views/member/memberList/pastMember/sessionSet.vue#L287-L291` |
| `user__sessionSet__c003__organizationChangeSession` | 确 定 | `POST /admin/organization/changeSession` | `6428affe806af6f0f74b36e0c23967c079516b6814d3ffd66fe32bd65f5f3e09` | if (this.orgMode) ; if (!item) return this.$message.warning('数据丢失') ; if (!allowed) return this.$message.warning('只能换到当前届及以后的届次') | `src/views/member/memberList/pastMember/sessionSet.vue#L325` |
| `user__sessionSet__c004__changeSession` | 确 定 | `POST /admin/chamberSession/changeSession` | `78940cb0da725cc36a95c1092dbf9e1a72baa74c3774477dd1ec12dad95463bf` | else of if (this.orgMode) ; if (!item) return this.$message.warning('数据丢失') ; if (!allowed) return this.$message.warning('只能换到当前届及以后的届次') | `src/views/member/memberList/pastMember/sessionSet.vue#L325` |
| `user__sessionSet__c005__organizationSetCurrentSession` | 设为当前届 | `POST /admin/organization/setCurrentSession` | `1e1230fe1d7920baee30453ab57e71b0dfe54b68ab2a3ff1f0bb8a61ab312d7d` | - | `src/views/member/memberList/pastMember/sessionSet.vue#L339-L342` |
| `user__sessionSet__c006__organizationAddSession` | 确 定 | `POST /admin/organization/addSession` | `f3cf132bd31be5718722ebbdbea9345cebb3c9478cbcd990ddfdbf239b989fef` | else of if (params.id) ; if (this.orgMode) ; if (params.startTime >= params.endTime) return this.$message.warning('届数起始时间设置有误') | `src/views/member/memberList/pastMember/sessionSet.vue#L400` |
| `user__sessionSet__c007__organizationUpdateSession` | 确 定 | `POST /admin/organization/updateSession` | `f872faac49a62f3506012ffa8570500f55a599d43180f4e133f97a8e8bd72598` | if (params.id) ; if (this.orgMode) ; if (params.startTime >= params.endTime) return this.$message.warning('届数起始时间设置有误') | `src/views/member/memberList/pastMember/sessionSet.vue#L400` |
| `user__sessionSet__c008__chamberSessionAdd` | 确 定 | `POST /admin/chamberSession/create` | `7b407b06dc530dcb5cde84cf2babfc445064e4822aa93b134190adaef364b2a2` | else of if (params.id) ; else of if (this.orgMode) ; if (params.startTime >= params.endTime) return this.$message.warning('届数起始时间设置有误') | `src/views/member/memberList/pastMember/sessionSet.vue#L407` |
| `user__sessionSet__c009__chamberSessionUpdate` | 确 定 | `POST /admin/chamberSession/update` | `09f3611a9c2334f876d96d6068c91b99be6b73409bfb288ae7f2768ba7b06691` | if (params.id) ; else of if (this.orgMode) ; if (params.startTime >= params.endTime) return this.$message.warning('届数起始时间设置有误') | `src/views/member/memberList/pastMember/sessionSet.vue#L407` |
| `user__sessionSet__c010__chamberSessionDelete` | 删除 | `POST /admin/chamberSession/delete` | `d04f508cfaa500afbf62441daf1ae99012bd9db5ca8899982a35612593656501` | if (!row.id) return this.$message.warning('数据丢失删除失败') | `src/views/member/memberList/pastMember/sessionSet.vue#L423-L425` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `user__sessionSet__c002__chamberSession` | `data.total` | `total` | 是 | - | `src/views/member/memberList/pastMember/sessionSet.vue#L294` |
| `user__sessionSet__c002__chamberSession` | `data.list` | `list` | 是 | - | `src/views/member/memberList/pastMember/sessionSet.vue#L295` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `org__branchDetail`（参数：branchId, branchName, tab, sessionId，`src/views/member/memberList/pastMember/sessionSet.vue#L434-L442`）
  - `push` → `org__councilSetting`（参数：sessionId，`src/views/member/memberList/pastMember/sessionSet.vue#L445-L448`）
  - `push` → `user__pastMember`（参数：无，`src/views/member/memberList/pastMember/sessionSet.vue#L454`）
  - `push` → `this.orgBranchId > 0 ? '/org/branchList' : '/org/councilSetting'`（参数：无，`src/views/member/memberList/pastMember/sessionSet.vue#L457`）

## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/organization/setCurrentSession`：机构模式下切换当前届归属。（`src/views/member/memberList/pastMember/sessionSet.vue#L339-L346`）
- **[api_mutation]** `POST /admin/chamberSession/delete`：协会模式下删除最后一届记录。（`src/views/member/memberList/pastMember/sessionSet.vue#L423-L428`）
- **[api_mutation]** `src/api/job.js#organizationAddSession`：新增/编辑届次及换届通过局部变量 `api` 动态派发调用 `organizationAddSession` / `organizationUpdateSession` / `organizationChangeSession` / `chamberSessionAdd` / `chamberSessionUpdate` / `changeSession`。（`src/views/member/memberList/pastMember/sessionSet.vue#L324-L329`, `src/views/member/memberList/pastMember/sessionSet.vue#L396-L412`）
- **[route_navigation]** `org__branchDetail`：分支机构模式下点击「任职」跳转 `/org/branchDetail`。（`src/views/member/memberList/pastMember/sessionSet.vue#L433-L443`）
- **[route_navigation]** `org__councilSetting`：总会机构模式下点击「任职」或「返回」跳转 `/org/councilSetting`。（`src/views/member/memberList/pastMember/sessionSet.vue#L445-L448`, `src/views/member/memberList/pastMember/sessionSet.vue#L457`）
- **[route_navigation]** `user__pastMember`：非机构模式下点击「返回」跳转 `/user/pastMember`。（`src/views/member/memberList/pastMember/sessionSet.vue#L453-L455`）

- **边界/异常**：换届前置条件不满足（无届次、未设置当前届、或无大于当前届的可换入届次） → `sessionChange_show()` 依次弹出警告「请先设置届数」「未设置当前届，无法换届」「没有可换入的届次，请先新增下一届」并阻止打开换届弹窗。（`src/views/member/memberList/pastMember/sessionSet.vue#L243-L249`）
- **边界/异常**：新增或编辑届次时起始时间为空、`startTime >= endTime` 或机构届号非正整数 → `pastTime_add()` 弹出相应 warning 并直接返回，不发起接口请求。（`src/views/member/memberList/pastMember/sessionSet.vue#L384-L395`）
- **边界/异常**：换届与新增/编辑保存使用局部变量 `const api = ...` 动态派发 → 静态调用图未为 `L325`、`L400`、`L407` 的 `api(...)` 单独生成契约 `callId`，运行时依据 `orgMode` 与 `params.id` 实际调用对应的机构或协会届次写接口。（`src/views/member/memberList/pastMember/sessionSet.vue#L324-L329`, `src/views/member/memberList/pastMember/sessionSet.vue#L396-L412`）
- **边界/异常**：换届确认或删除届次确认弹窗点击取消 → `changeChamberSession()` 与 `pastTime_delete()` 的 `this.$confirm(...).then(...)` 未链式附加 `.catch()`，用户取消确认时会产生未捕获的 Promise rejection。（`src/views/member/memberList/pastMember/sessionSet.vue#L320-L330`, `src/views/member/memberList/pastMember/sessionSet.vue#L420-L429`）

## 八、待核实项与不确定性

- 无显式不确定项。
