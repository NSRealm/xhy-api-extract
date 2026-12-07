# `/org/committeeStageConfig` — 机构管理 > 阶段任务配置

- **`pageId`**：`org__committeeStageConfig` · **菜单域**：`org` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/member/committeeActivity/stageConfig.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1048-L1056`

## 一、页面概览

「阶段任务配置」页（/org/committeeStageConfig）是专委会活动「通用阶段任务引擎」的业务壳：本页只负责三件事——校验进入身份与主题参数、取主题名做标题、把 bizType=1（STAGE_BIZ_TYPE.COMMITTEE_ACTIVITY）与 configOwnerId=主题 id 传给通用配置面板 stage-config-panel，阶段与任务的增删改、一键生成、整单保存全部委托该共享组件（其内部调用 /admin/stage/list、/admin/stage/save、/admin/stage/delete、/admin/stage/init、/admin/stage/inflightDiff）。路由在静态路由表里声明了 hidden: true，但没有配置 meta.adminPerm，运行时 permission.js 第 42–44 行仍按后端返回的 res.path 重算 meta.hidden（后端下发该路径时菜单反显、未下发时隐藏），而 URL 直达只受登录态约束。页面自身只调 1 个接口：created 里在通过身份与参数校验后调 /admin/committeeActivityTopic/detail 取主题名。为防止配置丢失，本页实现了三层离页保护：自渲染 el-dialog 的脏确认（「留在本页」「放弃修改并离开」「保存并离开」）、beforeRouteLeave 站内拦截、以及面板自带的 beforeunload 浏览器级兜底；「返回」由 onBack 覆盖为脏检查后再 $closeTagView() + $router.go(-1)。

## 二、四层权限与入口约束

- **访问入口**：本页为隐藏路由（meta.hidden 声明于 src/router/index.js#L1048-L1056），预期入口是「主题配置」页（/org/activityTopicConfig，由总会身份下活动台账右上角「配置」进入）主题行内的「阶段配置」按钮：topicTable.vue 抛出 stage-config 事件（src/views/member/committeeActivity/topicTable.vue#L27），activityTopicConfig.vue 的 goStageConfig 在 row.id 非空时执行 this.$router.push({path: '/org/committeeStageConfig', query: {topicId: row.id}})（src/views/member/committeeActivity/activityTopicConfig.vue#L154-L157）；菜单路径登记为「机构管理 -> 阶段任务配置」，后端返回该路径时左侧菜单也会出现。
- **URL 参数**：topicId：必填，取自 this.$route.query.topicId || ''，作为阶段配置的归属（configOwnerId）传给 stage-config-panel；为空时页面提示后退回 /org/activityLedger

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/org/committeeStageConfig`） · 静态隐藏：`True`
- 静态路由表声明了 hidden: true（meta.hidden 为 true），但该路由没有配置 meta.adminPerm
- 运行时左侧菜单显隐由 permission.js 的 getAddRoute 第 42–44 行重算：未声明 adminPerm 的子路由一律按 checkPathExistence(role, '/org', '/org/committeeStageConfig') 覆盖 child.meta.hidden——后端返回该路径时 meta.hidden 被置为 false（菜单显示），未返回时才隐藏
- permission.js 第 105–111 行的硬编码隐藏只作用于 /activitySet 下若干活动编辑子路由，不影响本路由

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由 requiresLogin=true、isWhiteList=false：未登录（getShId / getAdminId / getAuthorization 任一缺失）时 beforeEach 第 160–168 行重定向至 /login
- 登录后 permission.js 第 100–117 行执行 getAddRoute + router.addRoutes 全量注册动态路由，beforeEach 第 170–178 行仅按登录态与 to.matched 上的 meta.adminPerm 拦截；本路由无 meta.adminPerm，因此不做管理员级别拦截
- 后端菜单路径只影响第一层菜单显隐，permission.js 不按后端菜单路径拦截 URL 直达（blocksDirectUrlByBackendMenu: false），带 topicId 直接访问 URL 可正常进入
- 页面级准入由组件 created 自行把关：this.branchIdMixin !== 0（非总会秘书处身份）或 topicId 为空时，提示后 this.$router.replace('/org/activityLedger') 退回活动台账
- 无 proRouter 物理裁剪命中本路由（physicalRoutePruningGates 为空）

### 2.3 页内控件门控（`uiElementGuards`）
- 通用配置面板仅在 v-if="isHq && topicId" 成立时渲染（computed isHq 为 this.branchIdMixin === 0），否则整块不挂载、也不发起面板内部的 /admin/stage/** 请求
- 页头标题 `阶段任务配置` 后的 ` · {{ topicName }}` 仅在 topicName 非空时展示（v-if="topicName"）
- 「返回」按钮在页头常显；点击后是否弹确认取决于面板的 hasDirty
- 离页确认弹窗 el-dialog 受 :visible.sync="leaveDialogVisible" 控制，且 :close-on-click-modal="false"、:close-on-press-escape="false"、:show-close="false"——只能通过「留在本页」「放弃修改并离开」「保存并离开」三个按钮关闭
- 「保存并离开」按钮带 :loading="leaveSaving"，保存期间按钮呈 loading 态
- 面板内部底部固定区与「保存配置」按钮由子组件自身的 v-if="hasDirty" 控制（脏状态唯一来源是面板的 hasDirty computed），本页离页弹窗的正文也取自面板的 dirtySummary

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：1 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 1 条 xhy-api 后端契约接口 /admin/committeeActivityTopic/detail，经 org.springframework.security.web.authentication.AuthenticationFilter 与 com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；此外挂载的共享组件会自行调用 /admin/stage/** 系列接口（list / save / delete / init / inflightDiff），这些调用不属于本页契约 apiCalls、后端路由匹配与鉴权等级未被本页契约观测；它们与页面调用共用同一全局 Axios 封装——请求头携带 Authorization: Bearer Token，并自动注入 shId / branchId、附加 MD5 签名（sign + signTimeStamp）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（created 的第一道校验） → 判断 if (this.branchIdMixin !== 0)：分会身份不进入配置页，先 this.$message.warning('阶段任务配置仅限总会秘书处操作')，再 this.$router.replace('/org/activityLedger') 并 return，后续初始化全部跳过。；结果：非总会秘书处身份被立即弹回活动台账（org__activityLedger），不渲染面板、不发请求。 （证据：`src/views/member/committeeActivity/stageConfig.vue#L104-L110`, `src/views/member/committeeActivity/stageConfig.vue#L97-L102`）
2. **[created]** 条件：仅在 this.branchIdMixin === 0（总会秘书处）时继续 → 从地址栏取归属主题：this.topicId = this.$route.query.topicId || ''；随后 if (XhyUtils.isIdEmpty(this.topicId)) 成立时 this.$message.warning('请从活动台账的主题列表进入阶段配置')、this.$router.replace('/org/activityLedger') 并 return。；结果：缺少 topicId 时页面不进入配置态，退回活动台账（org__activityLedger）；topicId 合法则确定配置归属并继续第 3 步。 （证据：`src/views/member/committeeActivity/stageConfig.vue#L111-L117`）
3. **[created]** 条件：仅在身份与 topicId 校验均通过时（created 末尾调用，未 await） → 调 this.loadTopicName() → GET /admin/committeeActivityTopic/detail，入参 topicId=this.topicId；成功后 this.topicName = detail?.topicName || '' 用于页头标题。（覆盖 `callId`: org__committeeStageConfig__c001__committeeTopicDetail）；结果：页头显示 `阶段任务配置 · 主题名`；接口失败时页面 catch 只 console.error('主题信息加载失败：', error)，标题退回默认、不阻塞后续配置（用户侧提示由接口层给出：业务失败先由 http.resFn 弹 warning(res.errmsg) 再 reject，网络/HTTP 异常由 axios 响应拦截器先弹「后台不能连接，请检查网络或联系协会易系统管理员」再 reject）。 （证据：`src/views/member/committeeActivity/stageConfig.vue#L118-L120`, `src/views/member/committeeActivity/stageConfig.vue#L144-L151`）
4. **[created]** 条件：仅在 v-if="isHq && topicId" 通过、子组件 stage-config-panel 渲染时（由子组件自身的 created 钩子发起：子组件 created 在父组件 created 之后、父组件挂载之前执行） → 子组件 StageConfigPanel 的 created 调 loadConfig()：GET /admin/stage/list，入参 {bizType: 1}，且当 configOwnerId 非空时追加 configOwnerId=topicId（stageQuery 计算属性）；返回后 normalizeStages(data?.stages) 落 stages 并 snapshotDirty() 刷新脏基准。；结果：面板渲染当前主题的阶段卡片（含阶段数摘要与任务数），并确定「有/无阶段」——无阶段时展示「一键生成默认阶段与任务」空态。该接口属于共享组件内部调用，不在本页契约 apiCalls 内。 （证据：`src/views/member/committeeActivity/stageConfig.vue#L11-L16`, `src/components/stageFlow/StageConfigPanel.vue#L310-L312`, `src/components/stageFlow/StageConfigPanel.vue#L370-L382`, `src/components/stageFlow/StageConfigPanel.vue#L244-L251`）

## 四、用户核心交互流

### 点「返回」离页（带脏检查）（`flow_back`）
- **触发入口**：`页头「返回」` / `@click="onBack"`（`src/views/member/committeeActivity/stageConfig.vue#L7`）
- **前置条件**：onBack 读取 this.$refs.stageConfigPanel?.hasDirty；面板未渲染（非总会身份）时按无脏处理直接离页
  1. 条件：仅在 panel?.hasDirty 成立（面板存在未保存改动）时 → 调 openLeaveConfirm(() => this.doBack())：把 panel.dirtySummary 拼成正文（`${summary}有未保存的修改，离开后这些修改会丢失。`，无 summary 时用「有未保存的修改，离开后这些修改会丢失。」），记下 leaveAction 并置 leaveDialogVisible = true 打开确认弹窗，此时不离页。 → 结果：弹出「有未保存的修改」弹窗，等待用户在「留在本页」「放弃修改并离开」「保存并离开」三者中选择。 （`src/views/member/committeeActivity/stageConfig.vue#L158-L165`, `src/views/member/committeeActivity/stageConfig.vue#L178-L187`, `src/views/member/committeeActivity/stageConfig.vue#L26-L45`）
  2. 条件：仅在 panel?.hasDirty 不成立（无未保存改动）时 → 直接调 doBack()：this.$closeTagView && this.$closeTagView() 关闭当前标签页，再 this.$router.go(-1) 后退到浏览器历史上一页（正常入口链路为进入本页的主题配置页 /org/activityTopicConfig，不保证是活动台账）。 → 结果：标签页被关闭并回退到来源页；该方法覆盖了 mixin 的 returnBack（后者先关标签页再 go(-1)，两次导航会打断确认框）。 （`src/views/member/committeeActivity/stageConfig.vue#L167-L171`, `src/common/mixin.js#L422-L426`）

### 离页确认弹窗中「留在本页」（`flow_leave_stay`）
- **触发入口**：`「留在本页」` / `@click="onLeaveStay"`（`src/views/member/committeeActivity/stageConfig.vue#L41`）
- **前置条件**：离页确认弹窗已打开（leaveDialogVisible 为 true）
  1. 条件：无条件 → onLeaveStay()：先 leaveDialogVisible = false 关闭弹窗，再取出 leaveCancel 并清空 leaveAction / leaveCancel，最后若有 cancel 则执行它（路由守卫场景即 next(false) 取消本次导航）。 → 结果：停留在配置页，未保存改动原样保留；由 beforeRouteLeave 触发的场景下本次导航被取消。 （`src/views/member/committeeActivity/stageConfig.vue#L189-L196`）

### 离页确认弹窗中「放弃修改并离开」（`flow_leave_discard`）
- **触发入口**：`「放弃修改并离开」` / `@click="onLeaveDiscard"`（`src/views/member/committeeActivity/stageConfig.vue#L42`）
- **前置条件**：离页确认弹窗已打开
  1. 条件：无条件 → onLeaveDiscard() → runLeaveAction()：置 leaveDialogVisible = false、清空 leaveAction / leaveCancel，并把 leavingConfirmed 置为 true（放行「关标签页 + 后退」产生的后续导航），最后执行暂存的 leaveAction（路由守卫场景为 next()，返回按钮场景为 doBack() → $closeTagView() + $router.go(-1)）。 → 结果：未保存改动被丢弃，页面关闭/回退到浏览器历史上一页（正常入口链路为 /org/activityTopicConfig 主题配置页），且不会再被第二次导航重复拦一次。 （`src/views/member/committeeActivity/stageConfig.vue#L198-L201`, `src/views/member/committeeActivity/stageConfig.vue#L219-L227`）

### 离页确认弹窗中「保存并离开」（`flow_leave_save_and_go`）
- **触发入口**：`「保存并离开」` / `@click="onLeaveSaveAndGo"`（`src/views/member/committeeActivity/stageConfig.vue#L43`）
- **前置条件**：离页确认弹窗已打开；面板暴露 saveAll() 与 hasDirty
  1. 条件：无条件（先把 leaveSaving 置 true 进入 loading） → await panel?.saveAll()：面板内先做整表校验（阶段名必填、任务名必填，任一为空则 warning 并返回 false），再以 POST /admin/stage/save 一次性提交全部阶段 + 每个阶段的完整任务清单（bizType、configOwnerId、stages），成功后只回读一次 GET /admin/stage/list 刷新脏基准，并接着调 GET /admin/stage/inflightDiff 统计在途活动差异。 → 结果：保存成功时提示 this.$message.success('保存成功，仅对新活动生效')；若回读后仍 hasDirty 则 $message.error('保存后仍检测到未保存的修改，本次改动可能未全部生效，请刷新页面后重试或联系技术人员') 并返回 false。 （`src/views/member/committeeActivity/stageConfig.vue#L204-L217`, `src/components/stageFlow/StageConfigPanel.vue#L585-L634`）
  2. 条件：仅在 saveAll() 返回真（saved 为 true）时 → 调 runLeaveAction() 执行暂存的离开动作（doBack 或 next()），同「放弃修改并离开」的收尾逻辑。 → 结果：保存落库后才离页，改动不丢失。 （`src/views/member/committeeActivity/stageConfig.vue#L213`, `src/views/member/committeeActivity/stageConfig.vue#L219-L227`）
  3. 条件：仅在 saveAll() 返回假（含整表校验未通过、接口异常、回读后仍脏）时 → this.$message.warning('保存未完成，已留在本页，请检查后重试') 后 return，不执行 leaveAction。 → 结果：停留在本页，弹窗保持打开（finally 里 leaveSaving 复位为 false），用户可继续修正。 （`src/views/member/committeeActivity/stageConfig.vue#L209-L216`）

### 站内跳转/后退时的离页拦截（`flow_route_leave_guard`）
- **触发入口**：`站内路由跳转或浏览器后退（非按钮触发）` / `beforeRouteLeave(to, from, next)`（`src/views/member/committeeActivity/stageConfig.vue#L122-L137`）
- **前置条件**：触发的导航不是刷新整页（整页刷新/关标签页由面板 beforeunload 兜底）；leavingConfirmed 为 false（一旦用户确认离开，同一轮「关标签页 + 后退」的第二次导航直接放行）
  1. 条件：仅在 !panel?.hasDirty || this.leavingConfirmed 成立时 → next() 直接放行，不弹窗。 → 结果：无脏改动或已确认离开时导航照常完成。 （`src/views/member/committeeActivity/stageConfig.vue#L123-L128`）
  2. 条件：仅在存在未保存改动且 leaveDialogVisible 已为 true（确认框正在显示）时 → next(false) 取消本次导航，避免后来的导航覆盖掉暂存的 next 回调。 → 结果：本次导航被静默取消，已有确认框继续显示。 （`src/views/member/committeeActivity/stageConfig.vue#L129-L133`）
  3. 条件：仅在存在未保存改动且当前没有打开确认框时 → 记录 leaveCancel = () => next(false)，再 openLeaveConfirm(() => next()) 打开弹窗；用户选「留在本页」调 next(false) 取消导航，选「放弃修改并离开」/「保存并离开」则调 next() 放行。 → 结果：未保存改动不会被静默丢弃，导航结果由用户在弹窗中的选择决定。 （`src/views/member/committeeActivity/stageConfig.vue#L135-L136`, `src/views/member/committeeActivity/stageConfig.vue#L178-L187`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `org__committeeStageConfig__c001__committeeTopicDetail` | loadTopicName | `GET /admin/committeeActivityTopic/detail` | `be8c63a79e3b79137dfb037b81e59ffccb75b2578eff3b34f06bfc1dfd438c5c` | - | `src/views/member/committeeActivity/stageConfig.vue#L146` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__stageFlow__StageConfigPanel`（`src/components/stageFlow/StageConfigPanel.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `replace` → `org__activityLedger`（参数：无，`src/views/member/committeeActivity/stageConfig.vue#L108`）
  - `replace` → `org__activityLedger`（参数：无，`src/views/member/committeeActivity/stageConfig.vue#L115`）
  - `go` → `-1`（参数：无，`src/views/member/committeeActivity/stageConfig.vue#L170`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__stageFlow__StageConfigPanel`：页面主体是通用配置面板 stage-config-panel（tagName），只传 bizType=1 与 config-owner-id=topicId；阶段/任务的新增、改名、排序、删除、字段配置、一键生成与整单保存全部在组件内完成，内部接口为 /admin/stage/list、/admin/stage/save、/admin/stage/delete、/admin/stage/init、/admin/stage/inflightDiff。（`src/views/member/committeeActivity/stageConfig.vue#L11-L16`, `src/views/member/committeeActivity/stageConfig.vue#L50-L54`, `src/components/stageFlow/StageConfigPanel.vue#L168`）
- **[route_navigation]** `/org/activityLedger`：created 中两道准入校验（非总会秘书处身份、topicId 为空）都会 this.$router.replace('/org/activityLedger') 退回活动台账页（org__activityLedger），使用 replace 以免把无效地址留在历史里。（`src/views/member/committeeActivity/stageConfig.vue#L104-L117`）
- **[route_navigation]** `-1`：doBack() 以 this.$closeTagView() 关标签页 + this.$router.go(-1) 返回浏览器历史上一页（正常入口链路为 /org/activityTopicConfig 主题配置页，不保证是活动台账）；「返回」按钮与弹窗里的两个「离开」选项最终都汇到该方法。（`src/views/member/committeeActivity/stageConfig.vue#L167-L171`, `src/views/member/committeeActivity/stageConfig.vue#L219-L227`）
- **[other]** `window.beforeunload（面板级浏览器离页兜底）`：面板在 mounted 注册 window.addEventListener('beforeunload', this.onBeforeUnload)（含对应 removeEventListener 与 ResizeObserver 清理），仅在有未保存改动时交给浏览器弹原生确认，覆盖刷新 / 关闭页签 / 直接改地址三条路径；站内路由跳转由本页 beforeRouteLeave 负责。（`src/components/stageFlow/StageConfigPanel.vue#L314-L328`, `src/components/stageFlow/StageConfigPanel.vue#L341`, `src/views/member/committeeActivity/stageConfig.vue#L62-L66`）

- **边界/异常**：非总会秘书处身份（this.branchIdMixin !== 0）直接访问本路由 → created 首行即拦截：$message.warning('阶段任务配置仅限总会秘书处操作') 并 $router.replace('/org/activityLedger')，return 后不再读取 topicId、不渲染面板、不调任何接口。（`src/views/member/committeeActivity/stageConfig.vue#L104-L110`）
- **边界/异常**：缺少或非法 topicId（XhyUtils.isIdEmpty(this.topicId) 为真） → $message.warning('请从活动台账的主题列表进入阶段配置') 后 $router.replace('/org/activityLedger') 退回列表，避免在无归属的情况下渲染一份无主题的阶段配置。（`src/views/member/committeeActivity/stageConfig.vue#L111-L117`）
- **边界/异常**：/admin/committeeActivityTopic/detail 请求失败 → loadTopicName 内部 try/catch 只 console.error('主题信息加载失败：', error)，topicName 保持空串，页头不显示 ` · 主题名`，配置面板照常可用（取主题名是纯展示用途，不阻塞）；用户侧提示来自接口层：业务失败（errno !== 0）先由 http.resFn 弹 warning(res.errmsg) 再 reject，网络/HTTP 异常由 axios 响应拦截器先弹「后台不能连接，请检查网络或联系协会易系统管理员」再 reject。（`src/views/member/committeeActivity/stageConfig.vue#L144-L151`, `src/plugins/axios.js#L177-L195`, `src/plugins/axios.js#L264-L285`）
- **边界/异常**：面板不存在的场景（如非总会身份尚未被守卫清场前渲染）点「返回」 → onBack 用可选链读取 panel?.hasDirty，undefined 视为无脏，直接走 doBack()（$closeTagView + go(-1)），不会因取不到面板而报错。（`src/views/member/committeeActivity/stageConfig.vue#L158-L165`, `src/views/member/committeeActivity/stageConfig.vue#L123-L125`）
- **边界/异常**：确认框已显示时又发生一次导航（例如「关标签页 + 后退」连触发两次导航） → beforeRouteLeave 第 129–133 行判断 this.leaveDialogVisible 后 next(false) 忽略这次导航，避免后来的导航覆盖暂存的 next；用户确认离开后 leavingConfirmed 置 true，后续导航一次放行，不再重复弹窗。（`src/views/member/committeeActivity/stageConfig.vue#L129-L133`, `src/views/member/committeeActivity/stageConfig.vue#L219-L227`）
- **边界/异常**：「保存并离开」时整表校验不通过（阶段名为空或任务名为空） → 面板 saveAll() 先 $message.warning('阶段名称不能为空') / $message.warning('任务名称不能为空') 并返回 false，本页随即 warning('保存未完成，已留在本页，请检查后重试') 留在本页，不发起 /admin/stage/save。（`src/components/stageFlow/StageConfigPanel.vue#L586-L596`, `src/views/member/committeeActivity/stageConfig.vue#L208-L211`）
- **边界/异常**：刷新页面 / 关闭页签 / 直接改地址栏（不经过 vue-router） → 本页 beforeRouteLeave 不生效，由面板注册的 beforeunload 在有未保存改动时弹出浏览器原生确认；文件头注释明确「浏览器刷新或关闭页签由面板自身的 beforeunload 兜底」。（`src/views/member/committeeActivity/stageConfig.vue#L62-L66`, `src/components/stageFlow/StageConfigPanel.vue#L314-L318`）
- **边界/异常**：面板为空态（尚未有阶段） → 面板展示「暂无阶段配置」并给出「一键生成默认阶段与任务」按钮（v-if="!stages.length"），二次确认弹窗按 initPreview 展示将生成的阶段/任务数量，确认后调 /admin/stage/init；本页不参与该逻辑，仅传 bizType 与 configOwnerId。（`src/components/stageFlow/StageConfigPanel.vue#L4-L9`, `src/components/stageFlow/StageConfigPanel.vue#L132-L140`, `src/components/stageFlow/StageConfigPanel.vue#L253-L256`）
- **边界/异常**：本页脚本中不存在未被模板绑定的死代码方法 → onBack / doBack / openLeaveConfirm / onLeaveStay / onLeaveDiscard / onLeaveSaveAndGo / runLeaveAction / loadTopicName 均被模板或钩子真实调用（doBack 由 onBack 与 openLeaveConfirm 的回调触发，runLeaveAction 由两个离开按钮触发），$router.go(-1) 有真实入口，不存在不可达分支。（`src/views/member/committeeActivity/stageConfig.vue#L7`, `src/views/member/committeeActivity/stageConfig.vue#L41-L43`, `src/views/member/committeeActivity/stageConfig.vue#L158-L227`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：阶段与任务的全部配置交互都在共享组件 comp__components__stageFlow__StageConfigPanel 内部（契约登记 5 个内部接口：stageList / stageDelete / stageSave / stageInflightDiff / stageInit），本页切片只覆盖传参与离页协作部分（hasDirty、dirtySummary、saveAll），其内部弹窗、拖拽排序与字段配置跳转细节未在本页展开；这些接口不属于本页契约 apiCalls，故未占用 callId。（`src/views/member/committeeActivity/stageConfig.vue#L10-L16`, `src/components/stageFlow/StageConfigPanel.vue#L168`, `src/components/stageFlow/StageConfigPanel.vue#L585-L634`）
- **[runtime_dependent]**（`refId=None`）：本页的离页保护行为依赖运行时面板状态：hasDirty 由面板的 stageSignature / taskSignatureMap 与快照比对得出，dirtySummary 由脏的维度动态拼装（如「阶段（新增/改名/排序）、2 个阶段的任务清单」）；无面板引用（非总会身份）时一律按无脏处理。（`src/components/stageFlow/StageConfigPanel.vue#L281-L307`, `src/views/member/committeeActivity/stageConfig.vue#L123-L127`）
- **[other]**（`refId=None`）：路由 meta.hidden 在静态表中为 true，但同一路由未配置 meta.adminPerm，运行时由后端 res.path 重算（permission.js 第 42–44 行）；因此本页「是否出现在左侧菜单」取决于后端是否下发该菜单路径，而「能否通过 URL 直达」只取决于登录态，两者互不影响。（`src/router/index.js#L1048-L1056`, `src/permission.js#L40-L46`）
