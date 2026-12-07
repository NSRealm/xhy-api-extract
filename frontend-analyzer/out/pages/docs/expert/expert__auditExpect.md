# `/expert/auditExpect` — 专家管理 > 专家申请

- **`pageId`**：`expert__auditExpect` · **菜单域**：`expert` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/expert/auditExpect.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3286-L3293`

## 一、页面概览

「专家申请」审核/详情页（/expert/auditExpect，路由名 auditExpect），归在「专家管理 -> 专家申请」下，靠 query 的 id / answerId / applyStatus / onlyLook 区分待审核、已通过、已拒绝、只读查看四种形态。左侧菜单显隐由 permission.js 第 42–44 行按后端返回的 res.path 重算（路由自身未写 meta.hidden、未配 meta.adminPerm），而访问准入只由登录态决定：不在 whiteList 数组内，登录后动态路由全量注册，不存在按菜单路径的直达拦截。首屏在 created 中读取 query 后调用 getDetail 发起 /admin/expertApply/getExpertApplyAnswers（getDetail 未 return 内部请求 Promise，created 的 await 空转，请求实为并发发起，页面渲染不等接口返回），取回流程节点 processUserBo、专家类型名与表单页配置，再用共享组件 form-list / form-list-table 只读渲染各页签字段；待审核且 processUserBo.processId 存在时点「审 核」唤起共享流程组件 process-form-vis 完成通过/驳回（内部提交 /admin/process/audit），本页自带的 /admin/expertApply/{id}/audit 只挂在「拒绝理由」弹窗的「确 定」按钮上，而打开该弹窗的按钮已在源码中整段注释。所有返回入口统一走本页 methods 中重写的 returnBack → router.go(-1)（同名 mixin 版本被覆盖，不执行 $closeTagView）。

## 二、四层权限与入口约束

- **访问入口**：主入口是「专家管理 -> 入库审核」列表页（src/views/expert/joinReview.vue）：操作列「查看详情」/「去审核」按钮与流程节点列点击都调 detail(row, canAudit)，带 query {id, answerId, applyStatus, onlyLook: !canAudit ? 1 : 0} push 到 /expert/auditExpect。待办中心（src/views/process/todoList.vue，专家审核 case 5）也跳本页：待处理页签的「审核」按钮（handleAudit）跳 query {id, applyStatus: 0, onlyLook: 0}，已处理页签的「查看详情」（checkDetail）跳 query {id, applyStatus: 0, onlyLook: 1}；带 messageId 的消息中心场景 handleAudit 改为 loadMessageTodo，不跳本页。已登录管理员亦可直接用 URL 访问。
- **URL 参数**：id=专家申请记录 ID（$route.query.id → this.id），作为 applyId 传给 /admin/expertApply/getExpertApplyAnswers，也是审核提交的路径参数；answerId=申请答案 ID（$route.query.answerId → this.applyId），本页后续未再使用；applyStatus=申请状态（Number(applyStatus) || 0）：0 或 3 进入可审核区，1 显示「审核已通过」，2 显示「审核已拒绝」；onlyLook=是否只读（onlyLook === '1' 为 true），为 true 时不显示「审 核」按钮

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/expert/auditExpect`） · 静态隐藏：`False`
- 静态路由表（asyncRouterMap 的 expert 分组）声明 /expert/auditExpect 时只写了 meta.title = '专家申请'，没有 meta.hidden、没有 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内
- 左侧菜单显隐由 permission.js 第 42–44 行重算：本路由没有 adminPerm，走 !checkPathExistence(role, route[i].path, path) 分支，path 由 menuPath() 拼成 /expert/auditExpect；后端 res.path 路由树里存在该路径时 meta.hidden = false（左侧导航显示），不存在时 meta.hidden = true（左侧导航隐藏）
- 上述重算只决定左侧导航是否出现，不改变路由注册与页面可访问性

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 permission.js 第 135 行 whiteList 数组（'/printf'、'/certAutoForNode'、'/member-view-iframe'、'/audit-user-iframe'、'/subFormList'）内，命中不了第 158 行白名单直行分支
- 第 160–168 行：本地 shId / adminId / Authorization 任一缺失即 next({path: '/login'})，因此必须以登录态访问本地址
- 第 170–177 行：动态路由注册完成后只按 to.matched 中带 meta.adminPerm 的记录做级别拦截（级别不足 replace 到 /dashboard/home），本路由无 adminPerm，命中不了该分支；登录后由 addRoutes 全量注册，后端 res.path 只参与左侧菜单计算，已登录用户可直接访问本地址

### 2.3 页内控件门控（`uiElementGuards`）
- 整块底部按钮区（含「审 核」「返 回」）都放在 el-tabs 的 v-if="pagesList.length" 内，申请答案页为空时连返回按钮都不渲染
- 固定按钮容器内先判 v-if="(applyStatus === 0 ||applyStatus === 3) && !onlyLook"：applyStatus 为 0 或 3 且 onlyLook 为 false 时显示「审 核」与「返 回」
- 「审 核」按钮另有一层 v-if="processUserBo.processId"：接口返回的流程节点没有 processId 时按钮不渲染
- v-else 分支按状态显示只读结果：「审核已通过」v-if="applyStatus === 1"、「审核已拒绝」v-if="applyStatus === 2"，二者只有 v-prevent-re-click、没有 @click
- 顶部专家类型条 v-if="actorTypeName"，仅当接口返回 data.expertApply.actorTypeName 时显示
- 字段区一律只读：form-list 与 form-list-table 均传 :disabled="true"（multiAble 折叠面板与单页页签两处）
- 「拒绝理由」弹窗由 data.auditVisible 控制，打开它的「拒 绝」「通 过」「忽略申请」按钮在源码第 45–48 行被整段注释，当前模板无入口

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：2 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直连 2 条 xhy-api 后端接口（GET /admin/expertApply/getExpertApplyAnswers 与 POST /admin/expertApply/{*}/audit），均由 Spring Security AuthenticationFilter + TokenAuthenticationManager 校验 Bearer Token 身份；请求由全局 Axios 自动补齐 shId 公共参数并附加 MD5 sign / signTimeStamp 签名头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 从 this.$route.query 解构 id / answerId / applyStatus / onlyLook 并落到组件状态：this.onlyLook = onlyLook === '1'；this.applyStatus = Number(applyStatus) || 0；this.applyId = answerId；this.id = id。；结果：确定页面形态：applyStatus 为 0 或 3 且 onlyLook 为 false 时进入可审核态，applyStatus 为 1 或 2 时进入只读结果态，onlyLook === '1' 时一律只读；同时把 query.id 留作后续请求与审核提交的主键（applyId 字段实际未被使用）。 （证据：`src/views/expert/auditExpect.vue#L100-L110`, `src/views/expert/auditExpect.vue#L113-L120`）
2. **[created]** 条件：无条件（created 中 await this.getDetail()，但 getDetail 未 return 内部请求 Promise，await 立即 resolve，请求实为并发发起，不构成串行门槛） → 调用 getDetail()（created 中 await，但内部请求未被 return，await 不等接口返回）：以 getExpertApplyAnswers({shId: this.$getShId(), applyId: this.id}) 发起 GET 请求；errno !== 0 时仅 this.$message.warning(res.errmsg) 且不赋值，成功时写 processUserBo = res?.expertApply?.processUserBo || {}、actorTypeName = res?.expertApply?.actorTypeName || ''，再把 res?.form 交给 await FormUtils.handleFormPage() 归一化（补齐 pageFieldAnswers、multiAble 页写入 multiActive）后赋给 pagesList；请求层 reject 由 .catch(err => console.error(err)) 吞掉，不提示用户。（覆盖 `callId`: expert__auditExpect__c001__getExpertApplyAnswers）；结果：pagesList 非空后 el-tabs 才渲染：multiAble 页签用 el-collapse 分组、item.showType === 2 的页签用 form-list-table、其余用 form-list 只读展示字段，其内底部「审 核」「返 回」随之按 applyStatus / onlyLook 出现；顶部专家类型条不在 el-tabs 内、只由 actorTypeName 控制（L134 先赋值），不依赖 pagesList 且先于它出现。 （证据：`src/views/expert/auditExpect.vue#L7-L38`, `src/views/expert/auditExpect.vue#L125-L140`, `src/utils/formUtils.js#L192-L211`）

## 四、用户核心交互流

### 从专家申请详情返回上一页（入库审核列表）（`flow_return_back`）
- **触发入口**：`返 回` / `@click="returnBack"`（`src/views/expert/auditExpect.vue#L51`, `src/views/expert/auditExpect.vue#L56`）
- **前置条件**：pagesList.length 非空（底部按钮容器位于 el-tabs 的 v-if="pagesList.length" 内）；可审核区（applyStatus 为 0 或 3 且 !onlyLook）与只读结果区（applyStatus 为 1 或 2）各有一个「返 回」，二者互斥显示
  1. 条件：无条件 → 调用本页 methods 自带的 returnBack()（与 mixin 同名、覆盖 mixin 版本，因此不会执行 $closeTagView），只执行 this.$router.go(-1) 回退到上一页。 → 结果：退回进入本页的来源页（入库审核列表或待办中心）；本页无 keepAlive，回退后页面状态不保留。 （`src/views/expert/auditExpect.vue#L51-L56`, `src/views/expert/auditExpect.vue#L173-L176`）

### 点「审 核」走流程组件完成通过或驳回（`flow_audit_via_process_form`）
- **触发入口**：`审 核` / `@click="processAudit"`（`src/views/expert/auditExpect.vue#L49`）
- **前置条件**：(applyStatus === 0 ||applyStatus === 3) && !onlyLook 成立（外层 div 的 v-if）；processUserBo.processId 非空（按钮自身的 v-if）；按钮带 v-prevent-re-click="1000"，1 秒内重复点击被拦截
  1. 条件：无条件 → processAudit() 执行 this.$refs['processFormVis'].init(this.processUserBo)：把 formId、processId 与节点信息灌入共享流程组件，并置组件内 processFormVis = true 打开弹窗。 → 结果：弹出「审核」流程弹窗：有流程表单时渲染 form-list 与 node-form-files 附件区，无表单时显示审核意见 textarea；processAuditType 默认 1 且 nodeType 不是 inquiryAsk / inquiryAnswer 时底部显示「通 过」「驳 回」。 （`src/views/expert/auditExpect.vue#L77`, `src/views/expert/auditExpect.vue#L146-L148`, `src/components/declaration/processFormVis.vue#L110-L112`, `src/components/declaration/processFormVis.vue#L120-L133`）
  2. 条件：仅在弹窗内点击「通 过」或「驳 回」时 → 组件内 processFormSave(1) / processFormSave(-1)：先校验 node-form-files 附件、再收集 form-list 答案（无表单且驳回时强制要求填写审核意见），最后调 auditProcess → POST /admin/process/audit，参数含 shId、userId、auditRemark、auditStatus、processId、formFile、formId、answer、curNodeId。 → 结果：errno === 0 时关闭弹窗并 $emit('processFormFinishSave')；非 0 只弹出 warning 提示并保留弹窗；组件内只有 try/finally 没有 catch，请求层 reject 时弹窗保留、finally 复位 saveLoading，但无提示并产生未捕获 rejection。 （`src/components/declaration/processFormVis.vue#L135-L193`, `src/api/process.js#L232-L234`）
  3. 条件：仅在收到 processFormFinishSave 事件时 → 父页 processFormFinishSave() 直接调用 returnBack()，不再刷新详情。 → 结果：审核成功后自动回退上一页（来源列表自行刷新时才能看到新状态）。 （`src/views/expert/auditExpect.vue#L150-L152`, `src/views/expert/auditExpect.vue#L173-L176`, `src/components/declaration/processFormVis.vue#L186-L189`）

### 在「拒绝理由」弹窗点「确 定」提交本页自带的审核接口（`flow_submit_audit_record`）
- **触发入口**：`确 定` / `@click="submitAuditRecord(2)"`（`src/views/expert/auditExpect.vue#L73`）
- **前置条件**：「拒绝理由」弹窗可见（:visible.sync="auditVisible"，data 中初始为 false）；打开弹窗的唯一入口「拒 绝」按钮已在源码第 45–48 行整段注释，故该弹窗在现网模板中无入口、按钮不可达；此处按源码保留其真实调用关系
  1. 条件：仅在 this.id 非空时（方法首行 if(!this.id) return） → submitAuditRecord(2)：组装 params = {shId: this.$getShId(), applyStatus: 2}；因 applyStatus === 2 追加 params.rejectRemark = this.rejectRemark（来自弹窗 textarea，maxlength 100）；随后 expertApplyAudit(params, this.id) 发 POST /admin/expertApply/${id}/audit。（`callId`: expert__auditExpect__c002__expertApplyAudit） → 结果：errno !== 0 时 $message.warning(errmsg) 停留原页；errno === 0 时 $message.success('成功') 并 returnBack() 回退上一页；该方法未挂 catch，请求层 reject 时提示与回退都不执行且弹窗不关闭，产生未捕获 rejection。 （`src/views/expert/auditExpect.vue#L63-L75`, `src/views/expert/auditExpect.vue#L155-L171`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `expert__auditExpect__c001__getExpertApplyAnswers` | 初始化/加载 | `GET /admin/expertApply/getExpertApplyAnswers` | `e69c7f222dea32e598ce46dd7565834b67d174297b1aa191eb871c2c2ecada38` | - | `src/views/expert/auditExpect.vue#L126-L129` |
| `expert__auditExpect__c002__expertApplyAudit` | 确 定 | `POST /admin/expertApply/{*}/audit` | `27eb50afdcc65aa225024be74bb620769480c06c735c7f51fdb3deb320391c3c` | if(!this.id) return; | `src/views/expert/auditExpect.vue#L166` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `expert__auditExpect__c001__getExpertApplyAnswers` | `data.expertApply.processUserBo` | `expertApply.processUserBo` | 是 | - | `src/views/expert/auditExpect.vue#L132` |
| `expert__auditExpect__c001__getExpertApplyAnswers` | `data.expertApply.actorTypeName` | `expertApply.actorTypeName` | 是 | - | `src/views/expert/auditExpect.vue#L134` |
| `expert__auditExpect__c001__getExpertApplyAnswers` | `data.form` | `form` | 是 | - | `src/views/expert/auditExpect.vue#L136` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__formListTable`（`src/components/xhyForm/formListTable.vue`，确定性：`conditional`）
  - `comp__components__xhyForm__formList`（`src/components/xhyForm/formList.vue`，确定性：`conditional`）
  - `comp__components__util__fixedBottomBtn`（`src/components/util/fixedBottomBtn.vue`，确定性：`conditional`）
  - `comp__components__declaration__processFormVis`（`src/components/declaration/processFormVis.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/expert/auditExpect.vue#L175`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyForm__formList`：页签字段的只读渲染主体（tagName form-list）：multiAble 页用 multiFormsRef-${fieldItem.id}，单页页签用 formsRef-${item.id}，均传 :disabled="true"；组件内部自带 19 个字段取值接口，不属于本页 apiCalls。（`src/views/expert/auditExpect.vue#L19-L23`, `src/views/expert/auditExpect.vue#L29-L33`）
- **[shared_component_open]** `comp__components__xhyForm__formListTable`：item.showType === 2 的页签改用表格组件 form-list-table 渲染同一批字段（:disabled="true"、:recordId="id"）。（`src/views/expert/auditExpect.vue#L34-L36`）
- **[shared_component_open]** `comp__components__util__fixedBottomBtn`：底部固定按钮容器 fixed-bottom-btn，插槽内按 applyStatus / onlyLook 渲染「审 核」「返 回」或只读结果按钮；容器本身只在 pagesList 非空时存在。（`src/views/expert/auditExpect.vue#L41-L60`）
- **[shared_component_open]** `comp__components__declaration__processFormVis`：「审 核」通过 this.$refs['processFormVis'].init(processUserBo) 唤起流程弹窗，弹窗内提交 /admin/process/audit；成功后 emit processFormFinishSave 由父页回退。（`src/views/expert/auditExpect.vue#L77`, `src/views/expert/auditExpect.vue#L146-L152`, `src/components/declaration/processFormVis.vue#L183-L192`）
- **[route_navigation]** `router.go(-1)`：本页 methods 重写的 returnBack() 只执行 this.$router.go(-1)（覆盖了 mixin 同名方法，因此不执行 $closeTagView）；审核成功、流程审核完成、点击「返 回」三处共用该方法。（`src/views/expert/auditExpect.vue#L51`, `src/views/expert/auditExpect.vue#L56`, `src/views/expert/auditExpect.vue#L173-L176`）
- **[api_mutation]** `/admin/expertApply/{*}/audit`：本页自带审核提交：POST /admin/expertApply/${id}/audit，参数 shId + applyStatus（2 时附 rejectRemark），成功后提示「成功」并回退。（`src/views/expert/auditExpect.vue#L155-L171`）

- **边界/异常**：/admin/expertApply/getExpertApplyAnswers 返回 errno !== 0 → 只执行 this.$message.warning(res.errmsg)，processUserBo / actorTypeName / pagesList 保持初始值，el-tabs 与底部按钮区不渲染；专家类型条 v-if="actorTypeName" 也不成立，页面只剩空白。（`src/views/expert/auditExpect.vue#L129-L140`）
- **边界/异常**：接口返回的 form 为空数组或非数组 → FormUtils.handleFormPage 直接 return []，pagesList 为空使 v-if="pagesList.length" 不成立，连「返 回」在内的整块底部按钮都不渲染，只能靠浏览器返回。（`src/views/expert/auditExpect.vue#L7`, `src/views/expert/auditExpect.vue#L41-L60`, `src/utils/formUtils.js#L192-L193`）
- **边界/异常**：query 缺少 id 或 id 为空串 → getDetail 仍会发出 applyId 为空的请求；submitAuditRecord 首行 if(!this.id) return 直接把审核提交拦下，接口不会发出。（`src/views/expert/auditExpect.vue#L125-L129`, `src/views/expert/auditExpect.vue#L155-L157`）
- **边界/异常**：query.onlyLook === '1'（只读查看） → onlyLook 为 true，使 (applyStatus === 0 ||applyStatus === 3) && !onlyLook 不成立而落入 v-else，只按 applyStatus 显示「审核已通过」/「审核已拒绝」与「返 回」，无法在本页发起审核。（`src/views/expert/auditExpect.vue#L44`, `src/views/expert/auditExpect.vue#L53-L57`, `src/views/expert/auditExpect.vue#L115`）
- **边界/异常**：「拒绝理由」弹窗的开启按钮：源码第 45–48 行把「忽略申请」「审核已忽略」「拒 绝」「通 过」整段注释掉 → auditVisible 在模板中永远没有置真入口，弹窗里 submitAuditRecord 绑定的「确 定」按钮未绑定到可达入口、不可达；页面自带的 /admin/expertApply/{id}/audit 提交实际属死代码，真实审核链路是「审 核」→ process-form-vis → /admin/process/audit。（`src/views/expert/auditExpect.vue#L45-L48`, `src/views/expert/auditExpect.vue#L63-L75`, `src/views/expert/auditExpect.vue#L105`）
- **边界/异常**：接口返回的 processUserBo 没有 processId → 可审核态下的「审 核」按钮因 v-if="processUserBo.processId" 不渲染，只剩「返 回」，即该申请当前没有待办流程节点可审。（`src/views/expert/auditExpect.vue#L49`, `src/views/expert/auditExpect.vue#L132`）
- **边界/异常**：接口在请求层 reject（网络/技术错误，http 层 Promise reject） → getDetail 的 .catch 只 console.error，不提示用户、组件状态保持初始值；submitAuditRecord 的 expertApplyAudit(...).then 无 catch；process-form-vis 的 processFormSave 只有 try/finally（finally 复位 saveLoading、弹窗保留），均产生未捕获 rejection，其后的提示与回退都不执行。（`src/views/expert/auditExpect.vue#L125-L140`, `src/views/expert/auditExpect.vue#L155-L171`, `src/components/declaration/processFormVis.vue#L190-L192`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：form-list（内部 19 个接口）与 form-list-table 在本页只接收 :form-list-data 与 :disabled="true"，纯只读渲染字段（地区、人员类型、公司列表等取值由组件内部自行发起），这些调用不计入页面 apiCalls，其内部渲染细节未在本页切片展开。（`src/views/expert/auditExpect.vue#L19-L23`, `src/views/expert/auditExpect.vue#L29-L36`）
- **[runtime_dependent]**（`refId=None`）：process-form-vis 的底部按钮分支与提交参数依赖后端流程节点配置：nodeType 为 inquiryAsk / inquiryAnswer 时按钮变成「确 定」/「取 消」并走不同标题，节点是否存在 formId 决定是填流程表单还是只填审核意见；这些均取决于运行时 processUserBo 内容。（`src/components/declaration/processFormVis.vue#L96-L112`, `src/components/declaration/processFormVis.vue#L160-L172`）
