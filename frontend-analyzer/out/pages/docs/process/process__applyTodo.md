# `/process/applyTodo` — 流程管理 > OA管理

- **`pageId`**：`process__applyTodo` · **菜单域**：`process` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/process/approvalProcess/applyTodo.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3883-L3891`

## 一、页面概览

「OA管理」页（/process/applyTodo）位于「流程管理 -> OA管理」，是协会 OA 申请单的只读归档列表：展示 OA 模板、申请人、申请事项、所属机构、申请时间、当前审批人、状态，可按 OA 模板与所属机构筛选并翻页。路由虽在静态表中声明了 meta.hidden: true，但未配置 meta.adminPerm，运行时其 hidden 由 permission.js 第 42–44 行按后端 res.path 是否下发重算；进入必须通过登录态校验，菜单路径不参与 URL 直达拦截。首屏 created 用 await Promise.all 并发发起模板下 GET /admin/process/form/list 与列表 GET /admin/process/form/applyList。页内交互分三类：行内「详情」拉取 GET /admin/process/form/applyDetail 并在弹窗内由共享组件 answer-vis 以 onlyGetAnswer 模式就地渲染申请表单；「审核记录」调用共享组件 process-log-vis 的 showProcessLog 展示流程轨迹；申请人姓名点击经全局 mixin 的 drawerOpen 打开 user-drawer，顶部「OA模板」跳转 process__approvalList。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「流程管理 -> OA管理」进入 /process/applyTodo，也可由「申请中心」（process__applyCenter）顶部「OA管理」按钮经 this.$router.push({path:'/process/applyTodo'}) 跳转进入；本页不读取 query/params，已登录管理员可直接以 URL 访问。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/process/applyTodo`） · 静态隐藏：`True`
- 静态路由表（src/router/index.js 第 3883–3891 行）声明了 meta.hidden: true，但没有配置 meta.adminPerm；permission.js 第 42–44 行仅在 child.meta.adminPerm 为真时才沿用静态声明值，本路由走 else 分支 !checkPathExistence(role, route[i].path, path)，即运行时 meta.hidden 被后端返回的 res.path 重算覆盖——后端菜单下发 /process/applyTodo 时左侧导航显示，未下发时隐藏
- permission.js 第 45–49 行据此再决定一级菜单「流程管理」自身的 hidden；该结果只影响左侧导航渲染，不改变 router.addRoutes 注册的路由集合

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 第 135 行 whiteList 名单（['/printf','/certAutoForNode','/member-view-iframe','/audit-user-iframe','/subFormList']）内且 requiresLogin 为 true：getShId() / getAdminId() / getAuthorization() 任一为空时，beforeEach 第 160–168 行 next({path:'/login'}) 并带上 hiddenXhy 对应的 type 查询参数
- 登录后 loadChamberRoutes 第 117 行 router.addRoutes(addRouter) 全量注册动态路由；beforeEach 第 170–178 行只依据登录态与 to.matched[].meta.adminPerm 判定（本路由未配置 adminPerm，不会命中第 173–176 行非超管重定向 /dashboard/home），后端菜单路径不参与 URL 直达的准入判定

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部「按机构筛选」下拉 v-if="!branchIdMixin"：branchIdMixin 来自 mixin 的 getLocal('branchId') * 1，分会管理员身份下该下拉不渲染（模板注释说明服务端已强制只看本分会，故不再给筛选入口）
- 机构下拉选项来自计算属性 branchOptions = (this.branchListMixin || []).filter(item => item.branchType !== 3)，即过滤掉入驻商会
- 「当前审批」列仅在 processStatus === 0 && processUserBo && (!!processUserBo.name) 时展示 processUserBo.name，且 processUserBo.type === 'group' 时追加「（用户组）」后缀
- 「状态」列文字颜色按 processStatus 映射 {0:'#E6A23C', 1:'#67C23A', -1:'#F56C6C', -2:'#909399'} 渲染，未命中映射时 color 为 undefined（继承默认色）
- 申请人列仅在 !!row.applyUser 时给单元格加 xhy-link-o 链接样式，点击事件为 row.applyUser && drawerOpen({type:'toUser',idObj:{userId:row.applyUser}})，无 applyUser 时不打开抽屉
- 详情弹窗 :visible.sync="detailVis"（width 600px，center，:close-on-click-modal="false"），内部「申请表单」区域挂载 answer-vis（:subject-id="applyObj.id"、:subject-type="18"），底部「返 回」只置 detailVis = false
- 「OA模板」按钮无可见性守卫；审核记录弹窗由共享组件 process-log-vis 自带 el-dialog 承载，模板中同时以 ref="processLogVis" 常驻挂载

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 3 个调用点共匹配 3 条 xhy-api 后端路由契约（GET /admin/process/form/list、GET /admin/process/form/applyList、GET /admin/process/form/applyDetail），均处于 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 的 Bearer Token 校验链路内；全局 Axios 封装自动注入 shId / branchId，并附加 MD5 签名（sign / signTimeStamp）与 X-CONSOLE-VERSION 请求头。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件 → pageStateMixin 的 created 先于组件 created 执行：以 this.$route.fullPath 为 key 读取 Vuex pageCommonState 中本页上次离开时缓存的对象，for...in 遍历后用 this.hasOwnProperty(key) 过滤并回填同名实例属性（page / limit 在此恢复）。；结果：回访本页时恢复上次的页码与每页条数；首次进入时 pageCommonState 无该 key，循环不执行，保持 data 初值 page=1、limit=10、applyTemplateId=''、branchId=''。 （证据：`src/common/pageStateMixin.js#L10-L20`, `src/views/process/approvalProcess/applyTodo.vue#L117`）
2. **[created]** 条件：无条件（与 order 3 同一个 Promise.all 内，按数组顺序同步发起） → created 先声明 this.needSetDataKeyMixin = ['page','limit']，随后 await Promise.all([this.getTemplateList(), this.getList()])。getTemplateList 以 {shId: this.$getShId(), page: 1, limit: 500} 请求 GET /admin/process/form/list 拉取「请选择OA模板」下拉的候选模板。两个请求之间无 await 阻塞，异步并发完成。（覆盖 `callId`: process__applyTodo__c001__getApprovalList）；结果：res.errno !== 0 时 $message.warning(res.errmsg) 并中止（下拉为空）；errno === 0 时 this.templateList = res?.data?.list || []，供顶部 OA 模板筛选下拉渲染 item.title。 （证据：`src/views/process/approvalProcess/applyTodo.vue#L144-L147`, `src/views/process/approvalProcess/applyTodo.vue#L152-L160`）
3. **[created]** 条件：无条件（与 order 2 并发，不等待其完成） → getList 先置 this.loading = true，再以 {shId: this.$getShId(), page: this.page, limit: this.limit} 请求 GET /admin/process/form/applyList，仅在 this.applyTemplateId 为真时追加 applyTemplateId、仅在 this.branchId 为真时追加 branchId。（覆盖 `callId`: process__applyTodo__c002__getApplyTodoList）；结果：errno !== 0 时 $message.warning(res.errmsg) 并提前 return（loading 保持 true，见边界说明）；否则用 res.data 覆盖 this.total = res?.count || 0、this.list = res?.list || []，并复位 loading = false。 （证据：`src/views/process/approvalProcess/applyTodo.vue#L161-L177`）

## 四、用户核心交互流

### 按 OA 模板筛选申请单（`flow_filter_by_template`）
- **触发入口**：`顶部「请选择OA模板」下拉（clearable、filterable）` / `@change="handleTemplateChange"`（`src/views/process/approvalProcess/applyTodo.vue#L5-L18`）
- **前置条件**：选项来自 templateList（order 2 请求结果），label 取 item.title、value 取 item.id；清空选择时 applyTemplateId 变为空串，getList 不再追加该参数
  1. 条件：无条件 → handleTemplateChange 先把 this.page 重置为 1，再调用 this.getList()；getList 仅在 if (this.applyTemplateId) 为真时把 applyTemplateId 放进请求参数。（`callId`: process__applyTodo__c002__getApplyTodoList） → 结果：列表只显示所选 OA 模板的申请单，「数量：{{ total }}」同步更新；applyTemplateId 未被清空时不回退到全量。 （`src/views/process/approvalProcess/applyTodo.vue#L178-L181`, `src/views/process/approvalProcess/applyTodo.vue#L168`）

### 按所属机构筛选申请单（`flow_filter_by_branch`）
- **触发入口**：`顶部「按机构筛选」下拉（clearable、filterable）` / `@change="handleBranchChange"`（`src/views/process/approvalProcess/applyTodo.vue#L20-L34`）
- **前置条件**：该下拉 v-if="!branchIdMixin"，仅在总会管理员（localStorage.branchId 为 0）身份下渲染；选项来自 branchOptions（过滤 branchType !== 3），label 取 branchName、value 取 branchId
  1. 条件：仅在 !branchIdMixin、下拉可见且用户改选后 → handleBranchChange 先把 this.page 重置为 1，再调用 this.getList()；getList 仅在 if (this.branchId) 为真时追加 branchId 参数。（`callId`: process__applyTodo__c002__getApplyTodoList） → 结果：列表按所选分支机构过滤；分会管理员身份下该入口不存在，服务端侧仍按其分会强制收口。 （`src/views/process/approvalProcess/applyTodo.vue#L182-L185`, `src/views/process/approvalProcess/applyTodo.vue#L169`, `src/common/mixin.js#L25`）

### 查看 OA 申请详情与申请表（`flow_open_detail`）
- **触发入口**：`列表操作列「详情」` / `@click.stop="detail(scope.row)"`（`src/views/process/approvalProcess/applyTodo.vue#L69`）
- **前置条件**：row.id 为空时 detail 首行 if (!row.id) return，不请求也不开弹窗；详情弹窗以 :visible.sync="detailVis"（el-dialog 的 visible 属性，不是 v-if；首次打开后内容常驻不销毁）控制显隐，标题固定「申请详情」
  1. 条件：仅在 row.id 非空时 → detail 先把 this.applyObj 置空，再以 {shId: this.$getShId(), id: row.id} 请求 GET /admin/process/form/applyDetail。（`callId`: process__applyTodo__c003__getApplyTodoDetail） → 结果：errno !== 0 时 $message.warning(res.errmsg) 并中止（弹窗不打开）；errno === 0 时 this.applyObj = res?.data || {}。 （`src/views/process/approvalProcess/applyTodo.vue#L200-L208`）
  2. 条件：仅在上一环节成功时 → 置 this.detailVis = true 打开详情弹窗，并在 $nextTick 后调用 this.$refs.answer.getList({onlyGetAnswer: true, formId: this.applyObj.formId, subjectType: 18, recordId: row.id})。 → 结果：弹窗上半部展示申请人/申请类型/申请时间三个只读字段；由于 onlyGetAnswer 为 true，answer-vis 不打开自身 el-dialog，而是渲染其内部 v-if="onlyGetAnswer" 的 xhy-answer 区域就地展示「申请表单」。 （`src/views/process/approvalProcess/applyTodo.vue#L209-L217`, `src/views/process/approvalProcess/applyTodo.vue#L82-L95`, `src/components/xhyForm/answerVis.vue#L89-L105`）
  3. 条件：无条件（弹窗内点击「返 回」） → 底部「返 回」按钮直接把 this.detailVis 置为 false 关闭弹窗，不发任何请求。 → 结果：弹窗关闭，列表状态与筛选条件保持不变。 （`src/views/process/approvalProcess/applyTodo.vue#L97-L99`）

### 查看审核记录（流程轨迹）（`flow_show_process_log`）
- **触发入口**：`列表操作列「审核记录」` / `@click.stop="showProcessLog(scope.row.processId)"`（`src/views/process/approvalProcess/applyTodo.vue#L70`）
- **前置条件**：row.processId 为空时 showProcessLog 首行 if (!processId) return，不打开记录弹窗；记录弹窗由共享组件 process-log-vis 承载（常驻挂载 ref="processLogVis"）
  1. 条件：仅在 processId 非空时 → 页面 showProcessLog(processId) 调用 this.$refs['processLogVis'].showProcessLog(processId)；组件内先记下 currentProcessId、置 openVis 与 showProcessLogVis = true，await $nextTick 后把请求转交给其内部 process-log 组件的 showProcessLog(processId)。 → 结果：弹出「操作记录」弹窗并查询该流程的节点轨迹；组件标题栏还提供「下载操作记录」图标，点击后走 handleExportProcessLog（currentProcessId 为空时提示「流程ID不存在」）。 （`src/views/process/approvalProcess/applyTodo.vue#L219-L223`, `src/components/declaration/processLogVis.vue#L43-L60`）

### 查看申请人资料抽屉（`flow_open_applicant_drawer`）
- **触发入口**：`「申请人」列姓名文本` / `@click="row.applyUser && drawerOpen({type:'toUser',idObj:{userId:row.applyUser}})"`（`src/views/process/approvalProcess/applyTodo.vue#L47-L51`）
- **前置条件**：row.applyUser 为真时单元格才带 xhy-link-o 链接样式；为空时点击表达式返回 false，不产生任何动作；drawerOpen 由全局混入提供（main.js 第 63 行 Vue.mixin(commonMixins)），模板底部常驻 <user-drawer ref="userDrawer">
  1. 条件：仅在 row.applyUser 非空时 → drawerOpen({type:'toUser', idObj:{userId: row.applyUser}}) 在组件内先以 isIdEmpty(idObj.userId) 判空，再在 $nextTick 中取 this.$refs.userDrawer 并调用其 openDrawer(idObj)；找不到 ref 时只 console.warn('The Drawer component is not yet mounted.')。 → 结果：右侧用户抽屉按 userId 加载并展示该申请人资料，列表页不发生跳转。 （`src/common/mixins/commonMixins.js#L38-L59`, `src/main.js#L63`, `src/views/process/approvalProcess/applyTodo.vue#L103`）

### 跳转 OA 模板管理（`flow_goto_approval_list`）
- **触发入口**：`顶部「OA模板」按钮` / `@click="gotoApprovalList"`（`src/views/process/approvalProcess/applyTodo.vue#L38-L40`）
- **前置条件**：无可见性守卫，任何可见本页的管理员都可点击；不做二次确认
  1. 条件：无条件 → gotoApprovalList 执行 this.$router.push({path: '/process/approvalList'})，跳转到目标页 process__approvalList。 → 结果：离开 OA 管理进入 OA 模板管理页；本页不传递任何 query/params。 （`src/views/process/approvalProcess/applyTodo.vue#L196-L198`）

### 翻页与切换每页条数（`flow_pagination`）
- **触发入口**：`底部分页器（total / sizes / prev / pager / next）` / `@current-change="handleCurrentChange" 与 @size-change="handleSizeChange"`（`src/views/process/approvalProcess/applyTodo.vue#L75-L79`）
- **前置条件**：page-size 选项来自 mixin 的 pageSizeArrayMixin（[10, 20, 50, 100]，main.js 第 63 行全局注入）；:total="total" 由首屏 getList 返回后赋值
  1. 条件：仅在页码变化时 → handleCurrentChange(val) 写入 this.page = val 后调用 getList()。（`callId`: process__applyTodo__c002__getApplyTodoList） → 结果：加载新一页申请单；「序号」列由 getTableIndex 按 (page - 1) * limit + index + 1 计算，保证跨页连续（源码注释标注 bug 8241 的修复用意）。 （`src/views/process/approvalProcess/applyTodo.vue#L186-L189`, `src/views/process/approvalProcess/applyTodo.vue#L149-L151`）
  2. 条件：仅在每页条数变化时 → handleSizeChange(val) 写入 this.limit = val 并把 page 重置为 1，再调用 getList()。（`callId`: process__applyTodo__c002__getApplyTodoList） → 结果：以新的 limit 从第 1 页重新加载列表与总数。 （`src/views/process/approvalProcess/applyTodo.vue#L191-L195`, `src/common/mixins/commonMixins.js#L9`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `process__applyTodo__c001__getApprovalList` | getTemplateList | `GET /admin/process/form/list` | `19992e93f5815ad23cd852bd0f7655727da9f0a4b8bd45525f855793d7b5989b` | - | `src/views/process/approvalProcess/applyTodo.vue#L153-L157` |
| `process__applyTodo__c002__getApplyTodoList` | 初始化/加载 | `GET /admin/process/form/applyList` | `108207d5415a2a5ea8aadb2984f199e43c54c701046e56980672cc44163e7718` | - | `src/views/process/approvalProcess/applyTodo.vue#L171` |
| `process__applyTodo__c003__getApplyTodoDetail` | 详情 | `GET /admin/process/form/applyDetail` | `0073622d4c4e6fe24b4b4f5fb0bfb8c8aca79e3cd2e19f96009408f35732e3a8` | if (!row.id) return; | `src/views/process/approvalProcess/applyTodo.vue#L203-L206` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `process__applyTodo__c001__getApprovalList` | `data.list` | `list` | 是 | - | `src/views/process/approvalProcess/applyTodo.vue#L159` |
| `process__applyTodo__c002__getApplyTodoList` | `data.count` | `count` | 是 | - | `src/views/process/approvalProcess/applyTodo.vue#L174` |
| `process__applyTodo__c002__getApplyTodoList` | `data.list` | `list` | 是 | - | `src/views/process/approvalProcess/applyTodo.vue#L175` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__answerVis`（`src/components/xhyForm/answerVis.vue`，确定性：`conditional`）
  - `comp__components__declaration__processLogVis`（`src/components/declaration/processLogVis.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `process__approvalList`（参数：无，`src/views/process/approvalProcess/applyTodo.vue#L197`）

## 七、副作用与异常边界

- **[route_navigation]** `/process/approvalList（process__approvalList）`：顶部「OA模板」经 gotoApprovalList 执行 this.$router.push({path: '/process/approvalList'})，离开 OA 管理进入 OA 模板管理页。（`src/views/process/approvalProcess/applyTodo.vue#L196-L198`）
- **[shared_component_open]** `comp__components__xhyForm__answerVis`：详情弹窗内的「申请表单」由 shared 组件 answer-vis 以 onlyGetAnswer: true 模式就地渲染，页面在 $nextTick 后主动调用其 getList({onlyGetAnswer, formId, subjectType: 18, recordId})。（`src/views/process/approvalProcess/applyTodo.vue#L95`, `src/views/process/approvalProcess/applyTodo.vue#L210-L217`）
- **[shared_component_open]** `comp__components__declaration__processLogVis`：「审核记录」调用常驻的 process-log-vis 的 showProcessLog(processId)，由其内部 process-log 组件渲染流程轨迹并在标题栏提供操作记录下载入口。（`src/views/process/approvalProcess/applyTodo.vue#L102`, `src/views/process/approvalProcess/applyTodo.vue#L219-L223`, `src/components/declaration/processLogVis.vue#L3-L12`）
- **[shared_component_open]** `user-drawer（src/components/xhyDrawer/userDrawer.vue，经全局 drawerOpen 唤起）`：申请人姓名点击经全局混入 commonMixins 的 drawerOpen({type:'toUser'}) 在 $nextTick 中取 ref 并调用 openDrawer，打开右侧用户资料抽屉。（`src/common/mixins/commonMixins.js#L38-L59`, `src/views/process/approvalProcess/applyTodo.vue#L49`）
- **[vuex_write]** `Vuex:pageCommonState`：离开页面时 pageStateMixin 的 beforeDestroy 按 needSetDataKeyMixin（['page','limit']）提交 PAGE_COMMON_STATE，以 $route.fullPath 为 key 缓存分页位置。（`src/common/pageStateMixin.js#L22-L40`, `src/views/process/approvalProcess/applyTodo.vue#L145`）

- **边界/异常**：getList 收到 errno !== 0 的响应 → this.loading 在请求前已被置 true，而 if (res.errno !== 0) return this.$message.warning(res.errmsg) 在复位 loading 之前就 return，表格持续显示加载遮罩直到下一次成功请求，首次进入失败时页面看起来一直「在加载」。另需注意：该分支只覆盖业务码失败；若请求在 HTTP 层直接 reject（网络异常），getTemplateList / getList / detail 都没有 try/catch，也不会执行 $message.warning(res.errmsg)——首屏 created 里的 Promise.all 整体 reject 后由 Vue 全局 errorHandler（watchError.js）接管，而页面事件里未 return/await 的 getList 调用则无人接收该 rejection。（`src/views/process/approvalProcess/applyTodo.vue#L161-L177`, `src/watchError.js#L23-L28`）
- **边界/异常**：getTemplateList 收到 errno !== 0 的响应 → 只 $message.warning(res.errmsg) 并 return，templateList 保持空数组，「请选择OA模板」下拉没有可选项，但列表区仍按 order 3 的并发请求正常展示。（`src/views/process/approvalProcess/applyTodo.vue#L158-L159`）
- **边界/异常**：「当前审批」列的 processUserBo 为空或 processStatus 不等于 0 → v-if="processStatus === 0 && processUserBo && (!!processUserBo.name)" 不成立，单元格留空（不显示占位符），仅「状态」列通过 processStatusShow 展示文案。（`src/views/process/approvalProcess/applyTodo.vue#L55-L60`）
- **边界/异常**：processStatus 为映射表以外的值（非 0 / 1 / -1 / -2） → div :style 中的颜色映射取到 undefined，文字颜色回退为默认色，状态文字仍取 processStatusShow 原样显示。（`src/views/process/approvalProcess/applyTodo.vue#L62-L66`）
- **边界/异常**：行数据缺 applyUser（申请人为空或退会） → 申请人格不加 xhy-link-o 链接样式，点击表达式 row.applyUser && drawerOpen(...) 返回 undefined，不打开抽屉也不报错；即使强行触发 drawerOpen，其内部 isIdEmpty(idObj.userId) 判空后也会直接 return。（`src/views/process/approvalProcess/applyTodo.vue#L47-L51`, `src/common/mixins/commonMixins.js#L38-L41`）
- **边界/异常**：行数据缺 processId 时点击「审核记录」 → showProcessLog 首行 if (!processId) return，记录弹窗不打开、无任何提示；详情弹窗内的「返 回」同理只关闭弹窗不发请求。（`src/views/process/approvalProcess/applyTodo.vue#L219-L223`）
- **边界/异常**：详情接口返回 errno !== 0 → detail 提前 return 并 $message.warning(res.errmsg)，this.applyObj 已被清空且 detailVis 未置 true，弹窗不打开，answer-vis 的 getList 也不会被调用。（`src/views/process/approvalProcess/applyTodo.vue#L202-L209`）
- **边界/异常**：详情弹窗已打开后切换到另一行再点「详情」 → detail 每次都重新请求并重新赋值 applyObj，再在 $nextTick 中重新调用 answer-vis 的 getList；由于 answer-vis 是常驻组件而非 v-if 重建，其内部 recordId / 表单答案会被新参数覆盖，弹窗内容随之替换。（`src/views/process/approvalProcess/applyTodo.vue#L95`, `src/views/process/approvalProcess/applyTodo.vue#L210-L217`, `src/components/xhyForm/answerVis.vue#L89-L104`）
- **边界/异常**：清空「请选择OA模板」或「按机构筛选」的选择 → applyTemplateId / branchId 变为空串，handleTemplateChange / handleBranchChange 只把 page 重置为 1 再 getList，空值不会被放进请求参数，等价于恢复该维度的全量查询。（`src/views/process/approvalProcess/applyTodo.vue#L168-L170`, `src/views/process/approvalProcess/applyTodo.vue#L178-L185`）
- **边界/异常**：以分会管理员身份（localStorage.branchId 非 0）访问本页 → branchIdMixin 为真，「按机构筛选」下拉整体不渲染（分支管理员不能改选机构），列表数据由服务端按该分会强制收口。（`src/views/process/approvalProcess/applyTodo.vue#L20-L21`, `src/common/mixin.js#L25`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：详情弹窗内「申请表单」的实际加载（answer-vis 内部 xhyanswer.getList 及其表单答案接口、suppliedFormPages 直传分支）封装在共享组件内，本页只传 onlyGetAnswer / formId / subjectType / recordId，这些内部接口不在本页 apiCalls 契约中展开。（`src/views/process/approvalProcess/applyTodo.vue#L95`, `src/components/xhyForm/answerVis.vue#L89-L105`）
- **[conditional_shared_component]**（`refId=None`）：审核记录弹窗的轨迹查询与「下载操作记录」（process-log-vis 内部 process-log 组件的 showProcessLog、exportProcessLog2Doc）封装在共享组件内，未在本页切片展开。（`src/views/process/approvalProcess/applyTodo.vue#L102`, `src/components/declaration/processLogVis.vue#L43-L60`）
- **[other]**（`refId=None`）：申请人抽屉由全局混入 commonMixins 的 drawerOpen + user-drawer 组件承担（main.js 第 63 行 Vue.mixin 注入），抽屉内部按 userId 取用户资料的接口不属于本页 apiCalls 契约。（`src/main.js#L63`, `src/common/mixins/commonMixins.js#L38-L59`）
- **[runtime_dependent]**（`refId=None`）：「按机构筛选」的候选依赖 Vuex getter branchListMixin（permission.js 仅在 getLocal('haveBranch') * 1 === 1 时 dispatch BranchList 填充）；未填充时 branchOptions 为空数组，下拉存在但无选项。（`src/views/process/approvalProcess/applyTodo.vue#L118-L123`, `src/permission.js#L118-L125`）
- **[runtime_dependent]**（`refId=None`）：getList 失败时 loading 不复位属脚本既有行为，其可见影响（遮罩常驻）取决于 /admin/process/form/applyList 的运行时错误返回，无法仅凭源码静态确认出现频率。（`src/views/process/approvalProcess/applyTodo.vue#L162-L176`）
