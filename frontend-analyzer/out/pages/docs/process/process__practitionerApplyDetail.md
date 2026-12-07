# `/process/practitionerApplyDetail` — 流程管理 > 从业流程申请详情

- **`pageId`**：`process__practitionerApplyDetail` · **菜单域**：`process` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/process/practitionerApplyDetail.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3900-L3908`

## 一、页面概览

「从业流程申请详情」页（/process/practitionerApplyDetail）位于「流程管理 -> 从业流程申请详情」，用于查看从业人员的注册登记/离职/变更执业机构申请单内容、审批进度，并对本人待审的申请执行审核。路由静态声明 meta.hidden: true 且无 meta.adminPerm，左侧菜单显隐由 permission.js 第 42–44 行按后端 res.path 重算；页面以 query.applyId 为唯一数据入口，created 中并发拉取 /admin/practitioner/applyDetail 与我的待办 /admin/process/getMyTodoNew（按 subjectId 匹配出 processUserBo），再按 detail.processId 取流程节点 /admin/process/getProcessNodes。表单信息以只读共享组件 form-list 分「从业信息」「登记信息」两组呈现，底部固定栏承载「审核」（唤起 process-form-vis 审批面板，保存成功回调 refresh 重新加载）与「返回」。

## 二、四层权限与入口约束

- **访问入口**：真实入口是「我的待办」(/process/todoList) 列表行的「查看详情」按钮：checkDetail 在 processType 为 11/12/13（从业人员注册登记/离职/变更执业机构）时调用 openPractitionerApplyDetail(row)，$router.push({ path: '/process/practitionerApplyDetail', query: { applyId: row.subjectId } })。静态路由声明 meta.hidden: true 且无 meta.adminPerm，通常不出现在左侧菜单；已登录管理员也可在地址栏直接访问，但 query.applyId 为空时 created 中的 refresh() 会直接 return，页面停留在空骨架。
- **URL 参数**：applyId=从业流程申请单 ID（computed applyId 取自 this.$route.query.applyId，是页面唯一数据入口）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/process/practitionerApplyDetail`） · 静态隐藏：`True`
- 静态路由表声明了 meta.hidden: true（staticHidden: true），但该路由没有 meta.adminPerm
- 该隐藏标记会被 permission.js 第 42–44 行按后端 res.path 重算覆盖：child.meta.hidden = !checkPathExistence(role, '/process', '/process/practitionerApplyDetail')——后端返回该菜单路径时左侧菜单显示，未返回时隐藏
- 重算结果只影响左侧导航展示，不影响路由注册与 URL 直达

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 免登录白名单内，进入前须通过登录态校验，未登录时重定向至 /login
- 登录后动态路由全量 addRoutes 注册，beforeEach 不按 res.path 拦截 URL 直达，且本路由无 meta.adminPerm 级别限制、无 proRouter 物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 审批流程卡片仅在 showProcessPanel 为真时渲染：!!(detail.processId || nodeList.length || detail.currentNodeName)
- 「审核记录」按钮仅在 detail.processId 非空时显示（v-if="detail.processId"）
- 「审核」按钮仅在 canAudit 为真时显示：!!(processUserBo.processId && Number(detail.processStatus) === 0)
- 表单信息卡片仅在 practitionerAnswerList.length || registrationAnswerList.length 为真时渲染（v-if="practitionerAnswerList.length || registrationAnswerList.length"）
- 「从业信息」组按 practitionerAnswerList.length、「登记信息」组按 registrationAnswerList.length 分别显示，两组 form-list 均固定 :disabled="true" 且 :with-page="true"
- 「新(目标)从业机构」行仅在 Number(detail.applyType) !== 2 && !!detail.targetCompanyName 时显示；「旧(原属)从业机构」「离职时间」「处理说明」行分别按 detail.oldCompanyName / detail.departTime / detail.reason 非空显示
- 节点链仅在 nodeList.length 非空时渲染，节点间除最后一个外插入右箭头（v-if="index !== nodeList.length - 1"），当前节点由 isCurrentProcessNode(item) 判定（名称等于 detail.currentNodeName，或 item.auditStatus === 2）
- 「审核」与「返回」按钮置于共享组件 fixed-bottom-btn 的 #btn 插槽内，页面主体以 padding-bottom: 88px 为固定栏留出空间

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 3 条 xhy-api 后端接口（/admin/practitioner/applyDetail、/admin/process/getMyTodoNew、/admin/process/getProcessNodes），均受 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；全局 Axios 封装自动注入 shId / branchId 并附加 MD5 签名与 X-CONSOLE-VERSION 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（created 立即调用 this.refresh()） → refresh() 先判 computed applyId（this.$route.query.applyId || ''）是否为空，为空直接 return；否则把 loading 置 true 进入数据加载流程。；结果：applyId 为空时页面不发起任何接口请求，detail 保持 {}、nodeList 保持 []，审批流程卡片与表单信息卡片均不渲染，只剩静态骨架。 （证据：`src/views/process/practitionerApplyDetail.vue#L182-L184`, `src/views/process/practitionerApplyDetail.vue#L195-L198`, `src/views/process/practitionerApplyDetail.vue#L139-L141`）
2. **[created]** 条件：仅在 applyId 非空时 → 在 Promise.all 中两路请求按源码顺序同步发起、无 await 阻塞、异步并发完成：① getPractitionerApplyDetail({ applyId: this.applyId })；② getMyTodoNew({ shId: this.$getShId(), page: 1, limit: 1000 })，后者额外挂 .catch(() => null) 兜底。（覆盖 `callId`: process__practitionerApplyDetail__c001__getPractitionerApplyDetail, process__practitionerApplyDetail__c002__getMyTodoNew）；结果：detailRes.errno !== 0 时提示 detailRes.errmsg 并 return（不再加载节点）；成功则 this.detail = detailRes.data || {}，再从 todoRes?.data?.list || [] 中用 String(item.subjectId) === String(this.applyId) 找到当前待办，把其 processUserBo 赋给 this.processUserBo（待办请求失败或未命中的情况下为 {}）；finally 复位 loading。 （证据：`src/views/process/practitionerApplyDetail.vue#L199-L218`）
3. **[created]** 条件：无条件调用（refresh 内 await this.loadProcessNodes()）；方法内仅在 this.detail.processId 非空时才真正发包，否则置 nodeList = [] 后返回 → loadProcessNodes() 以 detail.processId 为唯一参数调用 GET /admin/process/getProcessNodes。（覆盖 `callId`: process__practitionerApplyDetail__c003__getProcessNodes）；结果：raw.errno === 0 时 nodeList = Array.isArray(raw.data) ? raw.data : []；errno !== 0 时 nodeList 置空，节点链不渲染（审批流程卡片仍可由 detail.processId / detail.currentNodeName 支撑显示）。 （证据：`src/views/process/practitionerApplyDetail.vue#L220-L232`, `src/views/process/practitionerApplyDetail.vue#L215`）

## 四、用户核心交互流

### 查看该申请的审批日志（`flow_show_process_log`）
- **触发入口**：`审核记录` / `@click="showProcessLog"`（`src/views/process/practitionerApplyDetail.vue#L6`）
- **前置条件**：审批流程卡片可见（showProcessPanel 为真）；detail.processId 非空（模板 v-if="detail.processId" 控制按钮显示，方法内再次判空）
  1. 条件：仅在 this.detail.processId 非空时 → showProcessLog 调用共享组件 this.$refs.processLogVis.showProcessLog(this.detail.processId)，把流程实例 ID 交给 process-log-vis 打开审批日志视图。 → 结果：弹出该流程实例的审批日志；组件内部另含导出 Word 能力（src/api/process.js#exportProcessLog2Doc），实现细节未在本页切片展开。 （`src/views/process/practitionerApplyDetail.vue#L3-L7`, `src/views/process/practitionerApplyDetail.vue#L108`, `src/views/process/practitionerApplyDetail.vue#L243-L246`）

### 审核该从业流程申请（`flow_audit_apply`）
- **触发入口**：`审核` / `@click="clickAudit"`（`src/views/process/practitionerApplyDetail.vue#L102`）
- **前置条件**：按钮可见条件 canAudit：!!(this.processUserBo.processId && Number(this.detail.processStatus) === 0)；processUserBo 由 created 阶段 /admin/process/getMyTodoNew 返回列表按 subjectId === applyId 匹配得到，进入审核前需确保待办信息已就绪
  1. 条件：仅在 this.processUserBo.processId 非空时（否则提示「无法获取流程信息，请刷新后重试」并 return） → clickAudit 调用 this.$refs.processFormVis.init({ ...this.processUserBo, processId: this.processUserBo.processId, formId: this.processUserBo.formId })，把当前待办的流程与表单上下文交给共享审批面板 process-form-vis。 → 结果：打开审批表单面板（同意/驳回等审批动作由 process-form-vis 内部实现），面板保存完成后通过 @processFormFinishSave 事件回调本页。 （`src/views/process/practitionerApplyDetail.vue#L102`, `src/views/process/practitionerApplyDetail.vue#L107`, `src/views/process/practitionerApplyDetail.vue#L233-L242`）

### 审批保存后刷新申请详情（`flow_refresh_after_audit`）
- **触发入口**：`process-form-vis 审批完成事件` / `@processFormFinishSave="processFormFinishSave"`（`src/views/process/practitionerApplyDetail.vue#L107`）
- **前置条件**：process-form-vis 仅在 auditProcess 返回 errno === 0 时 emit processFormFinishSave(true)，故正常路径回调 status 恒为真值；if (!status) return 只是防御分支，假值时直接 return、不刷新
  1. 条件：仅当 status 为真值时 → processFormFinishSave(status) 调用 this.refresh()，重新走一遍 applyId 非空判定，并再次并发请求申请详情与我的待办（Promise.all），随后重新加载流程节点。（`callId`: process__practitionerApplyDetail__c001__getPractitionerApplyDetail, process__practitionerApplyDetail__c002__getMyTodoNew, process__practitionerApplyDetail__c003__getProcessNodes） → 结果：审核完成后详情、待办（processUserBo）与节点列表全部重新拉取：流程状态与节点高亮更新；若本次审批已流转到下一节点或本人不再是处理人，canAudit 变为 false、「审核」按钮随之消失。 （`src/views/process/practitionerApplyDetail.vue#L247-L250`, `src/views/process/practitionerApplyDetail.vue#L195-L232`）

### 返回上一页（`flow_go_back`）
- **触发入口**：`返回` / `@click="goBack"`（`src/views/process/practitionerApplyDetail.vue#L103`）
  1. 条件：无条件 → goBack 执行 this.$router.back()，回退到浏览器历史中的上一页（真实入口是「我的待办」列表，通常回到 /process/todoList）。 → 结果：返回上一页；若本页是历史首条记录，back() 无历史可退，页面保持不动。 （`src/views/process/practitionerApplyDetail.vue#L103`, `src/views/process/practitionerApplyDetail.vue#L251-L253`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `process__practitionerApplyDetail__c001__getPractitionerApplyDetail` | refresh | `GET /admin/practitioner/applyDetail` | `b2648d60f9fc26885d66afeb8e18887b3de9847e2989c7a02c648ea8a9480b2d` | if (!this.applyId) return | `src/views/process/practitionerApplyDetail.vue#L200` |
| `process__practitionerApplyDetail__c002__getMyTodoNew` | refresh | `GET /admin/process/getMyTodoNew` | `2b0878437f6d1055dc5ff402849f9c60f26813e1be86b7bb7d4ef1eaa3bd417d` | if (!this.applyId) return | `src/views/process/practitionerApplyDetail.vue#L201-L205` |
| `process__practitionerApplyDetail__c003__getProcessNodes` | loadProcessNodes | `GET /admin/process/getProcessNodes` | `b7f54d413988ac7e6607fae36a7ea2d862cf46d3a728281adf91e7ac062f0376` | if (!processId) { this.nodeList = [] return } | `src/views/process/practitionerApplyDetail.vue#L226` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__formList`（`src/components/xhyForm/formList.vue`，确定性：`conditional`）
  - `comp__components__util__fixedBottomBtn`（`src/components/util/fixedBottomBtn.vue`，确定性：`confirmed`）
  - `comp__components__declaration__processFormVis`（`src/components/declaration/processFormVis.vue`，确定性：`conditional`）
  - `comp__components__declaration__processLogVis`（`src/components/declaration/processLogVis.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__util__fixedBottomBtn`：页面底部固定操作栏由共享组件 fixed-bottom-btn 承载，通过 #btn 插槽放置「审核」「返回」两个按钮，页面通过 padding-bottom: 88px 让出空间。（`src/views/process/practitionerApplyDetail.vue#L100-L105`）
- **[shared_component_open]** `comp__components__xhyForm__formList`：「从业信息」与「登记信息」两组只读表单各挂载一个 form-list（:disabled="true"、:with-page="true"、:open-flex="true"），分别在 practitionerAnswerList / registrationAnswerList 非空时渲染。（`src/views/process/practitionerApplyDetail.vue#L72-L98`）
- **[shared_component_open]** `comp__components__declaration__processFormVis`：页面常驻挂载审批面板 process-form-vis（ref processFormVis），由「审核」调用 init({...processUserBo, processId, formId}) 打开，保存完成后 emit processFormFinishSave 触发本页刷新。（`src/views/process/practitionerApplyDetail.vue#L107`, `src/views/process/practitionerApplyDetail.vue#L233-L250`）
- **[shared_component_open]** `comp__components__declaration__processLogVis`：页面常驻挂载审批日志视图 process-log-vis（ref processLogVis），由「审核记录」按 detail.processId 触发 showProcessLog 打开。（`src/views/process/practitionerApplyDetail.vue#L108`, `src/views/process/practitionerApplyDetail.vue#L243-L246`）
- **[route_navigation]** `$router.back()`：点击底部固定栏「返回」调用 this.$router.back() 回退上一页。（`src/views/process/practitionerApplyDetail.vue#L251-L253`）
- **[api_mutation]** `process-form-vis 内部审批提交`：审批结果（同意/驳回）由共享组件 process-form-vis 在 init 传入的 processId/formId 上下文中提交，本页仅在 processFormFinishSave(status) 回调中刷新；组件内部 1 个接口调用未在本页切片展开。（`src/views/process/practitionerApplyDetail.vue#L107`, `src/views/process/practitionerApplyDetail.vue#L233-L250`）

- **边界/异常**：URL 未携带 query.applyId（computed applyId 为空串） → refresh() 在 if (!this.applyId) return 处直接返回，三个接口都不发起，页面只有静态骨架（loading 也保持 false）。（`src/views/process/practitionerApplyDetail.vue#L139-L141`, `src/views/process/practitionerApplyDetail.vue#L195-L197`）
- **边界/异常**：/admin/practitioner/applyDetail 返回 detailRes.errno !== 0 → this.$message.warning(detailRes.errmsg) 后 return，不赋值 detail、也不加载流程节点；loading 在 finally 中复位。（`src/views/process/practitionerApplyDetail.vue#L207-L210`）
- **边界/异常**：/admin/process/getMyTodoNew 发生网络异常或 HTTP 非 2xx（被 .catch(() => null) 吞掉） → http.get 只在网络/HTTP 失败时 reject，.catch(() => null) 使 todoRes 为 null，todoList = todoRes?.data?.list || [] 为空数组，未匹配到待办时 this.processUserBo = {}，canAudit 为 false，「审核」按钮不显示（不影响详情与节点展示）。若后端返回业务 errno !== 0，请求本身仍正常 resolve（不进入 catch），同样按 todoRes?.data?.list || [] 取不到列表而回退为空数组。（`src/views/process/practitionerApplyDetail.vue#L201-L205`, `src/views/process/practitionerApplyDetail.vue#L212-L214`, `src/views/process/practitionerApplyDetail.vue#L152-L154`）
- **边界/异常**：待办列表（limit 固定 1000）中没有 subjectId 等于本页 applyId 的记录 → currentTodo 为 undefined，processUserBo 被置为 {}，同样不显示「审核」按钮；超过 1000 条待办时也可能出现该情况。（`src/views/process/practitionerApplyDetail.vue#L199-L214`）
- **边界/异常**：点击「审核」时 this.processUserBo.processId 为空（防御分支） → clickAudit 在 if (!this.processUserBo.processId) 处提示「无法获取流程信息，请刷新后重试」并 return，不调用 processFormVis.init；但按钮的 v-if="canAudit" 已要求 processUserBo.processId 非空，正常 UI 下按钮不渲染、该分支不可达，属防御性死分支。（`src/views/process/practitionerApplyDetail.vue#L233-L236`）
- **边界/异常**：/admin/process/getProcessNodes 返回 raw.errno !== 0，或 detail.processId 为空 → nodeList 置为空数组，节点链（v-if="nodeList.length"）不渲染；审批流程卡片仍按 detail.processId / detail.currentNodeName 决定是否显示。（`src/views/process/practitionerApplyDetail.vue#L220-L232`, `src/views/process/practitionerApplyDetail.vue#L9-L20`）
- **边界/异常**：detail.applyType 不是 1 / 2 / 3（缺值或其它值） → applyTypeName 返回「-」；且「新(目标)从业机构」行仅在 Number(detail.applyType) !== 2 && !!detail.targetCompanyName 时才渲染。（`src/views/process/practitionerApplyDetail.vue#L142-L151`）
- **边界/异常**：process-form-vis 回传的 status 为假值（防御分支） → processFormFinishSave 在 if (!status) return 处直接返回，不触发 refresh()，页面数据不刷新。真实源码中 process-form-vis 只在 auditProcess 返回 errno === 0 时 emit processFormFinishSave(res.errno === 0)（恒为 true），故正常审批路径下该假值分支不可达，属防御性死分支。（`src/views/process/practitionerApplyDetail.vue#L247-L250`）
- **边界/异常**：detail.processStatus / applyStatus 均未命中 0、1、-1、-2 的判定分支 → processStatusText 返回「-」，processStatusColor 回退为 #606266，流程状态的文字与颜色均显示默认值。（`src/views/process/practitionerApplyDetail.vue#L158-L174`）
- **边界/异常**：getPractitionerApplyDetail / getProcessNodes 发生网络异常或 HTTP 非 2xx（两处均无 .catch；业务 errno !== 0 不 reject，走各自 errno 分支） → refresh() 只有 try/finally：finally 复位 loading 后 rejection 继续向外抛，created 直接 this.refresh() 未 await/catch，成为未处理的 Promise 拒绝（首次加载时 detail 未赋值、nodeList 保持空，页面停在空骨架）；processFormFinishSave 内的 this.refresh() 同样未捕获，审批后刷新失败时旧数据保留、错误只有 axios 拦截器的全局提示；loadProcessNodes 的 rejection 也会让 refresh 整体失败。（`src/views/process/practitionerApplyDetail.vue#L182-L184`, `src/views/process/practitionerApplyDetail.vue#L195-L218`, `src/views/process/practitionerApplyDetail.vue#L220-L232`, `src/views/process/practitionerApplyDetail.vue#L247-L250`, `src/plugins/axios.js#L325-L351`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：审批面板 process-form-vis（conditional，refMethodsCalled: init，内部 1 个接口）承担审批意见填写与同意/驳回提交，本页只负责传入 {...processUserBo, processId, formId} 并监听 processFormFinishSave；组件内部的审批动作与接口未在本页切片展开。（`src/views/process/practitionerApplyDetail.vue#L107`, `src/views/process/practitionerApplyDetail.vue#L237-L241`）
- **[conditional_shared_component]**（`refId=None`）：审批日志视图 process-log-vis（conditional，refMethodsCalled: showProcessLog，内部 1 个接口 exportProcessLog2Doc）的渲染与导出逻辑在组件内部实现，本页仅传入 detail.processId。（`src/views/process/practitionerApplyDetail.vue#L108`, `src/views/process/practitionerApplyDetail.vue#L243-L246`）
- **[conditional_shared_component]**（`refId=None`）：两组只读表单由共享组件 form-list（conditional，内部 19 个接口，涉及 userFields/companyFields 等字段字典拉取）以 :form-list-data 渲染，字段渲染细节未在本页切片展开。（`src/views/process/practitionerApplyDetail.vue#L72-L98`）
- **[runtime_dependent]**（`refId=None`）：「审核」按钮可见性完全取决于 /admin/process/getMyTodoNew 返回的待办列表能否按 subjectId 精确命中本页 applyId（请求固定 page: 1、limit: 1000；网络/HTTP 失败被 .catch(() => null) 吞为 null，业务 errno !== 0 不进入 catch、只是取不到 data.list 而回退），属于运行时数据依赖，静态无法确定是否展示。（`src/views/process/practitionerApplyDetail.vue#L199-L214`, `src/views/process/practitionerApplyDetail.vue#L152-L154`）
