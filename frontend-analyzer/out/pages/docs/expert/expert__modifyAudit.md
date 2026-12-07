# `/expert/modifyAudit` — 专家管理 > 修改信息审核

- **`pageId`**：`expert__modifyAudit` · **菜单域**：`expert` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/expert/modifyAudit.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3278-L3285`

## 一、页面概览

「修改信息审核」页（/expert/modifyAudit）位于「专家管理 -> 修改信息审核」，用于逐条审核专家资料修改申请：表格列出示专家名称、字段名称、旧值/新值、流程节点、流程执行人，顶部以分段器按审核状态筛选并显示记录总数。左侧菜单显隐由后端 res.path 决定，进入必须通过登录态校验，但菜单路径不参与 URL 直达拦截，本路由也没有 meta.adminPerm 级别限制。首屏 created 仅发起一个请求 GET /admin/form/getFormFieldAuditList（processType 固定为 6），旧值/新值两列由共享组件 field-table 按字段类型渲染。审核动作委托给共享组件 process-form-vis：auditModify 校验 processUserBo 后调用其 init 打开审核弹窗，弹窗内「通 过 / 驳 回」内部调用 auditProcess，成功后通过 processFormFinishSave 事件驱动本页重新拉取列表；页面另有分页调整与 Vuex 页面状态缓存两类副作用。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「专家管理 -> 修改信息审核」进入 /expert/modifyAudit；本页未声明任何 query/params 依赖，也可由已登录管理员直接以 URL 访问。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/expert/modifyAudit`） · 静态隐藏：`False`
- 静态路由表（src/router/index.js 第 3278–3285 行）只声明 path/name/component 与 meta.title，未写 hidden 也未配置 meta.adminPerm；运行时由 permission.js 第 42–44 行 getAddRoute 按后端返回的 res.path 重算 child.meta.hidden——后端菜单下发 /expert/modifyAudit 时左侧导航显示，未下发时隐藏
- permission.js 第 45–49 行据此再决定一级菜单「专家管理」自身的 hidden；该结果只作用于左侧导航渲染，不改变 router.addRoutes 注册的路由集合，也不作为 URL 直达的准入条件

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 第 135 行 whiteList 名单（['/printf','/certAutoForNode','/member-view-iframe','/audit-user-iframe','/subFormList']）之内且 requiresLogin 为 true：getShId() / getAdminId() / getAuthorization() 任一为空时，beforeEach 第 160–168 行统一 next({path:'/login'}) 并携带 hiddenXhy 对应的 type 查询参数
- 登录后由 loadChamberRoutes 第 117 行 router.addRoutes(addRouter) 全量注册动态路由；beforeEach 第 170–178 行只按登录态与 to.matched[].meta.adminPerm 判定（本路由未配置 adminPerm，不会命中第 173–176 行的非超管重定向 /dashboard/home），不将后端菜单路径作为 URL 直达的准入条件

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部「数量：{{ count || 0 }}」为纯展示，count 初值 null，接口返回后才赋值；右侧 el-segmented 绑定 v-model="auditStatus"，选项为「全部('')」「待审核(0)」「审核通过(1)」「审核拒绝(-1)」
- 「流程节点」列按 auditStatus 三分支渲染：v-if="scope.row.auditStatus === 0" 显示待审节点名并允许点击、v-if="scope.row.auditStatus === 1" 显示绿色「审核通过」、v-if="scope.row.auditStatus === -1" 显示红色「审核拒绝」，且仅在 auditRemark 非空时额外出现 el-tooltip 警告图标展示拒绝原因
- 待审核节点文字 {{ scope.row.processUserBo.nodeName }} 只要 scope.row.auditStatus === 0 就渲染（无空值保护）；节点后的审核图标（icon-shenhe）与操作列「审核」按钮则受同一表达式 scope.row.processUserBo && hasCurUser(scope.row.processUserBo.userIds) 控制，非当前审批人看不到审核入口，节点点击也退化为三元表达式的 null 分支
- 操作列「审核」按钮同样受 v-if="scope.row.processUserBo && hasCurUser(scope.row.processUserBo.userIds)" 控制；「流程执行人」列仅在 row.processUserBo && row.processUserBo.name 为真时渲染姓名
- 旧值/新值两列始终渲染共享组件 field-table（:fieldType="paramType"，paramType 缺省 'input'，并开启 collapse-multi-files 折叠多文件）
- 审核弹窗位于共享组件 process-form-vis 内部：processUserBo.nodeType 为 inquiryAsk/inquiryAnswer 或 processAuditType !== 1 时，底部按钮由「通 过 / 驳 回」变为「确 定 / 取 消」

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：1 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 1 条 xhy-api 后端接口契约（GET /admin/form/getFormFieldAuditList），处于 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 的 Bearer Token 校验链路内；全局 Axios 封装自动注入 shId / branchId，并附加 MD5 签名（sign / signTimeStamp）与 X-CONSOLE-VERSION 请求头。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件 → pageStateMixin 的 created 先于组件自身 created 执行：以 this.$route.fullPath 为 key 从 Vuex 的 pageCommonState 中取出本页上次离开时缓存的字段对象，for...in 遍历后用 this.hasOwnProperty(key) 过滤，仅回填实例上已存在的同名属性（page / limit 在此被恢复，供随后首屏请求使用）。；结果：若此前访问过本页，page / limit 恢复为缓存值；首次进入时 pageCommonState 中无该 key，pageStateObj 为 undefined、循环不执行，page 保持 data 初值 1、limit 保持 10。 （证据：`src/common/pageStateMixin.js#L10-L20`, `src/views/expert/modifyAudit.vue#L79`）
2. **[created]** 条件：无条件 → 组件 created 首行声明 this.needSetDataKeyMixin = ["page", "limit"]，把这两个分页字段登记为需要跨路由缓存的键（本步骤不发包，仅登记 beforeDestroy 时要写入 Vuex 的字段白名单）。；结果：needSetDataKeyMixin 被覆盖为 ['page','limit']，供离开页面时 pageStateMixin 的 beforeDestroy 按该白名单生成缓存对象。 （证据：`src/views/expert/modifyAudit.vue#L105-L108`, `src/common/pageStateMixin.js#L22-L28`）
3. **[created]** 条件：无条件 → 紧接着同步调用 this.requestList()：先把 this.tableLoading 置 true，再以 {shId: this.$getShId(), page: this.page, limit: this.limit, processType: 6, auditStatus: this.auditStatus} 发起 GET /admin/form/getFormFieldAuditList（processType 硬编码 6，auditStatus 取当前分段器值，首屏为空字符串即「全部」）。（覆盖 `callId`: expert__modifyAudit__c001__getFormFieldAuditList）；结果：响应返回后先对 res.data.list 逐条写入跨页连续序号 item.index = (this.page - 1) * this.limit + index + 1，再赋值 this.tableData = res.data.list || []、this.count = res.data.count，并复位 tableLoading；表格渲染后旧值/新值列由 field-table 按 paramType 决定展示形态。 （证据：`src/views/expert/modifyAudit.vue#L116-L132`, `src/views/expert/modifyAudit.vue#L10-L23`）

## 四、用户核心交互流

### 按审核状态筛选修改申请（`flow_filter_by_audit_status`）
- **触发入口**：`审核状态分段器（全部 / 待审核 / 审核通过 / 审核拒绝）` / `@change="searchByAuditStatus"（el-segmented 同时 v-model="auditStatus"）`（`src/views/expert/modifyAudit.vue#L6`）
- **前置条件**：分段器无可见性守卫，始终渲染；选中值经 v-model 写回 this.auditStatus，再由 searchByAuditStatus 触发查询
  1. 条件：无条件 → searchByAuditStatus 先把 this.page 重置为 1（避免在旧页码上筛出空页），再调用 this.requestList() 按新的 auditStatus 重新查询。（`callId`: expert__modifyAudit__c001__getFormFieldAuditList） → 结果：列表与「数量」按所选审核状态刷新；本次请求 processType 仍固定为 6，auditStatus 为 0 / 1 / -1 / ''（全部）之一。 （`src/views/expert/modifyAudit.vue#L152-L155`, `src/views/expert/modifyAudit.vue#L116-L124`）

### 审核专家修改申请（通过 / 驳回）（`flow_audit_modify`）
- **触发入口**：`流程节点文字/审核图标，或操作列「审核」按钮` / `@click="scope.row.processUserBo && hasCurUser(scope.row.processUserBo.userIds) ? auditModify(scope.row) : null" 与 @click="auditModify(scope.row)"`（`src/views/expert/modifyAudit.vue#L27-L29`, `src/views/expert/modifyAudit.vue#L50-L52`）
- **前置条件**：行 auditStatus === 0 时才渲染可点击的流程节点块（auditStatus 为 1 / -1 的行分别只显示「审核通过」「审核拒绝」）；scope.row.processUserBo && hasCurUser(scope.row.processUserBo.userIds) 为真，即当前登录管理员 ID 出现在该行流程执行人 userIds 中，否则操作列按钮不渲染、节点点击返回 null；auditModify 内部还要求 row.processUserBo 为对象且含 processId 键（'processId' in row.processUserBo）
  1. 条件：仅在 row && row.processUserBo && typeof row.processUserBo === 'object' && 'processId' in row.processUserBo 成立时 → auditModify 通过守卫后调用 this.$refs['processFormVis'].init(row.processUserBo)；共享组件 init 先判 saveLoading（为真直接 return），再写入 processFormId = processUserBo.formId || ''、processId、processUserBo，清空 auditRemark / formFile / processFormAnswer / fileBusy / saveLoading，最后置 processFormVis = true 打开弹窗。 → 结果：审核弹窗打开：processFormId 非空时渲染 form-list 回显申请表单答案，为空时改为显示「请填写审核意见」文本域；node-form-files 附件区只要弹窗打开（v-if="processFormVis"）就渲染，与 formId 是否为空无关。弹窗标题按 processUserBo.nodeType 显示「询问」「回复」，否则取 typeName[processAuditType]——本页未传 processAuditType（默认 1）故为「审核」。 （`src/views/expert/modifyAudit.vue#L144-L150`, `src/views/expert/modifyAudit.vue#L64`, `src/components/declaration/processFormVis.vue#L120-L133`）
  2. 条件：仅在弹窗底部「通 过 / 驳 回」可点击时（组件内 showAuditButtons = processAuditType === 1 && nodeType 不是 inquiryAsk/inquiryAnswer） → 点击「通 过」触发 processFormSave(1)，点击「驳 回」触发 processFormSave(-1)：先校验 nodeFormFiles.validateBeforeSubmit()，有表单时用 FormUtils.getFormValidationResult 收集答案，无表单且 auditStatus === -1 且审核意见为空时提示「请填写审核意见！」并中止，随后带 shId/userId/auditRemark/auditStatus/processId/formFile/formId 调用共享组件内部的 auditProcess；有表单时追加 answer，processUserBo.nodeId 存在时追加 curNodeId。 → 结果：按 res.errno 提示 res.errmsg；errno === 0 时关闭弹窗并 $emit('processFormFinishSave', true)，否则弹窗保持打开供修改。传输层失败时 auditProcess reject，processFormSave 只有 try/finally 没有 catch（rejection 未被捕获），finally 仍会复位 saveLoading，弹窗保持打开。 （`src/components/declaration/processFormVis.vue#L135-L193`, `src/components/declaration/processFormVis.vue#L30-L39`）
  3. 条件：仅在子组件 emit 了 processFormFinishSave 之后 → 父页面在模板上以 @processFormFinishSave="requestList" 监听该事件，回调即 this.requestList()，按当前 page / limit / auditStatus 重新查询列表。（`callId`: expert__modifyAudit__c001__getFormFieldAuditList） → 结果：审核结果落到列表：已审行 auditStatus 变为 1 或 -1，对应流程节点文字随之切换为「审核通过」/「审核拒绝」，count 同步更新。 （`src/views/expert/modifyAudit.vue#L64`, `src/views/expert/modifyAudit.vue#L116-L132`）

### 翻页与切换每页条数（`flow_pagination`）
- **触发入口**：`底部分页器（total / sizes / prev / pager / next）` / `@current-change="handleCurrentChange" 与 @size-change="handleSizeChange"`（`src/views/expert/modifyAudit.vue#L56-L62`）
- **前置条件**：page-size 选项来自 mixin 的 pageSizeArrayMixin（[10, 20, 50, 100]，由 main.js 第 63 行 Vue.mixin(commonMixins) 全局注入）；:total="count" 首次请求返回后才有值
  1. 条件：仅在页码变化时 → handleCurrentChange(val) 写入 this.page = val 后调用 requestList()，按新 page 请求同一审核状态的列表。（`callId`: expert__modifyAudit__c001__getFormFieldAuditList） → 结果：表格数据替换为新一页记录，序号按 (page - 1) * limit + index + 1 重新编排。 （`src/views/expert/modifyAudit.vue#L133-L136`, `src/views/expert/modifyAudit.vue#L126-L128`）
  2. 条件：仅在每页条数变化时 → handleSizeChange(size) 先把 size 赋给 this.size（data 中未声明的字段，见边界说明），再把 this.page 重置为 1，随后调用 requestList()；分页器是 :page-size.sync="limit"，ElementUI 的 sizes 下拉会在 emit size-change 之前先 emit update:pageSize，this.limit 已先被 .sync 改成新页大小，因此 requestList() 用的是新 limit。（`callId`: expert__modifyAudit__c001__getFormFieldAuditList） → 结果：页码回到第 1 页并按新的每页条数重新查询；this.size 只是写了一个无人读取的临时属性，不影响请求参数，分页器 page-size 与实际 limit 一致。 （`src/views/expert/modifyAudit.vue#L138-L142`, `src/common/mixins/commonMixins.js#L9`, `src/main.js#L63`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `expert__modifyAudit__c001__getFormFieldAuditList` | requestList | `GET /admin/form/getFormFieldAuditList` | `4dca4176eba5030592184dd13f97c2d5bb4d85280d8e41901d84ef84ae71a37f` | - | `src/views/expert/modifyAudit.vue#L118-L124` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `expert__modifyAudit__c001__getFormFieldAuditList` | `data.list.map` | `list.map` | 是 | - | `src/views/expert/modifyAudit.vue#L126` |
| `expert__modifyAudit__c001__getFormFieldAuditList` | `data.list` | `list` | 是 | - | `src/views/expert/modifyAudit.vue#L129` |
| `expert__modifyAudit__c001__getFormFieldAuditList` | `data.count` | `count` | 是 | - | `src/views/expert/modifyAudit.vue#L131` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__fieldTable`（`src/components/xhyTable/fieldTable.vue`，确定性：`confirmed`）
  - `comp__components__declaration__processFormVis`（`src/components/declaration/processFormVis.vue`，确定性：`conditional`）
  - `comp__components__Segmented__segmented`（`src/components/Segmented/segmented.vue`，确定性：`candidate`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__declaration__processFormVis`：审核操作由共享组件 process-form-vis 承载：init(processUserBo) 打开弹窗，内部按 formId 渲染申请表单（node-form-files 附件区在弹窗打开时始终渲染）、按 auditRemark 收集审核意见，并通过 src/api/process.js#auditProcess 提交审核结果。（`src/views/expert/modifyAudit.vue#L64`, `src/components/declaration/processFormVis.vue#L120-L133`）
- **[shared_component_open]** `comp__components__xhyTable__fieldTable`：「旧值」「新值」两列均以 field-table 渲染：按 :fieldType="paramType"（缺省 input）区分文本、手写签名、图片/多文件等字段类型，并开启 collapse-multi-files 折叠多文件。（`src/views/expert/modifyAudit.vue#L14-L23`）
- **[api_mutation]** `src/api/process.js#auditProcess（经 comp__components__declaration__processFormVis 发起）`：弹窗内「通 过 / 驳 回」最终调用 auditProcess 提交 auditStatus 1 / -1 与审核意见，属本页唯一的写操作；成功后通过 processFormFinishSave 事件回流到父页面刷新列表。（`src/components/declaration/processFormVis.vue#L147-L189`）
- **[vuex_write]** `Vuex:pageCommonState`：离开页面时 pageStateMixin 的 beforeDestroy 按 needSetDataKeyMixin（['page','limit']）组装对象，调用 setPageStateToVuexMixin 提交 PAGE_COMMON_STATE，以 this.$route.fullPath 为 key 缓存当前分页位置。（`src/common/pageStateMixin.js#L22-L40`, `src/views/expert/modifyAudit.vue#L105-L106`）

- **边界/异常**：requestList 未判断 res.errno，且在对 res.data.list 执行 .map 之后才做 || [] 兜底 → response 缺少 data 或 data.list 时，res.data.list.map(...) 抛 TypeError，async requestList 的 Promise 随之 reject 且无任何 catch（未捕获 rejection）：this.tableData、this.count 不更新且 this.tableLoading 停在 true，表格持续处于加载遮罩状态，页面无业务提示。传输层失败时 axios 响应拦截器先弹全局网络错误提示再 reject，同样让 await 抛出且 loading 不复位；而 errno !== 0 但响应仍带 data.list 的情况不会被拦截，会照常渲染。（`src/views/expert/modifyAudit.vue#L116-L132`）
- **边界/异常**：handleSizeChange 中把新页大小赋给 this.size，而 data 里声明的字段是 limit → this.size 只是 data 未声明的普通属性（非响应式、页面无任何读取），该赋值没有实际效果；真正生效的是分页器 :page-size.sync="limit"：el-pagination 的 sizes 下拉在 emit size-change 之前先 emit update:pageSize，父页面 .sync 监听已把 this.limit 改成新值。因此切换「每页条数」后 page 回到 1 并按新 limit 请求，分页器与请求条数一致；脚本只是多写了一个无用字段，不构成条数错位。（`src/views/expert/modifyAudit.vue#L138-L142`, `src/views/expert/modifyAudit.vue#L84-L89`）
- **边界/异常**：auditStatus === 0 的行缺少 processUserBo（接口未下发该字段） → 模板在无空值保护的插值中读取 scope.row.processUserBo.nodeName，渲染阶段抛异常；同一行 hasCurUser(scope.row.processUserBo.userIds) 也会因 userIds 缺失而报错。（`src/views/expert/modifyAudit.vue#L27-L29`, `src/views/expert/modifyAudit.vue#L50-L52`, `src/views/expert/modifyAudit.vue#L113-L115`）
- **边界/异常**：命中审核入口但 processUserBo 不含 processId（auditModify 守卫不通过） → 不打开审核弹窗、不弹业务提示，仅在浏览器控制台 console.error("流程信息错误，processUserBo 必须是一个包含 processId 的对象")，用户侧表现为点击无响应。（`src/views/expert/modifyAudit.vue#L144-L150`）
- **边界/异常**：当前管理员不在该行流程执行人名单内（hasCurUser 为假） → 操作列「审核」按钮 v-if 不成立而不渲染；待审核节点仍显示节点名与橙色文字，但点击事件的三元表达式返回 null（no-op），节点后的审核图标也一并隐藏。（`src/views/expert/modifyAudit.vue#L27-L29`, `src/views/expert/modifyAudit.vue#L50-L52`）
- **边界/异常**：审核弹窗内 processUserBo.nodeType 为 inquiryAsk / inquiryAnswer（询问/回复节点） → showAuditButtons 为 false，底部按钮由「通 过 / 驳 回」切换为「确 定 / 取 消」，提交仍走同一个 processFormSave（auditStatus 缺省 1），且弹窗标题显示「询问」或「回复」。（`src/components/declaration/processFormVis.vue#L96-L112`, `src/components/declaration/processFormVis.vue#L30-L39`）
- **边界/异常**：无表单（processFormId 为空）且点击「驳 回」时审核意见为空 → processFormSave 在提交前 return this.$message.warning('请填写审核意见！')，不发起 auditProcess 请求，弹窗保持打开。（`src/components/declaration/processFormVis.vue#L170-L172`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：审核提交链路（src/api/process.js#auditProcess 的完整请求体拼装、node-form-files 的附件校验与上传、form-list 的表单校验）封装在共享组件 process-form-vis 及其子组件内，本页只透传 processUserBo 并监听 processFormFinishSave；这些内部接口不在本页 apiCalls 契约中展开。（`src/views/expert/modifyAudit.vue#L64`, `src/components/declaration/processFormVis.vue#L114-L193`）
- **[conditional_shared_component]**（`refId=None`）：字段值渲染全部委托 shared 组件 field-table：不同 fieldType（handSign / multiUpload / imgUpload 等）分支下的展示与预览逻辑未在本页切片中展开，本页仅按行上 paramType 传参。（`src/views/expert/modifyAudit.vue#L14-L23`, `src/components/xhyTable/fieldTable.vue#L1-L12`）
- **[runtime_dependent]**（`refId=None`）：requestList 对响应不做 errno 判定属脚本既有行为，实际返回结构（data.list / data.count 是否恒存在）取决于后端 /admin/form/getFormFieldAuditList 的运行时输出，无法仅从源码静态确定。（`src/views/expert/modifyAudit.vue#L126-L131`）
