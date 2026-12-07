# `/guest/practitionerChange` — 用户管理 > 执业登记

- **`pageId`**：`guest__practitionerChange` · **菜单域**：`guest` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/guest/practitioner/practitionerChange.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1697-L1705`

## 一、页面概览

「执业登记」页（/guest/practitionerChange，菜单归属「用户管理 -> 执业登记」）是执业人员从业登记记录的管理工作台：顶部按「从业类型 / 执业岗位 / 状态 / 关键字」筛选，主体 xhy-table 展示登记记录，行内提供「从业信息」「登记信息」「审核」「删除」，另有「更多功能」下的「批量导入」「导出登记」与「返回」。首屏在 created 里串行等待 /admin/practitionerType/typeList 与 /admin/practitioner/registrations，并在类型确定后以非 await 方式补发 /admin/practitioner/registrationTypes。审核、单条删除、批量删除、导出分别打到 /admin/practitioner/auditRegistration、/admin/practitioner/deleteRegistration（两个独立调用点）、/admin/practitioner/exportRegistrations；「登记信息」弹窗内用 form-list 承载字段，批量导入委托 member-import 组件；「从业信息」跳转 guest__practitionerUpdate，「返回」执行 router.go(-1)。左侧菜单显隐由 permission.js 依据后端菜单角色路径动态重算，路由本身无 meta.adminPerm，不影响地址栏直达。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「用户管理 -> 执业登记」进入 /guest/practitionerChange，也可由已登录管理员在地址栏直接访问该 URL；静态路由表中该路由 meta.hidden 为 true，菜单项是否出现在左侧导航由后端下发的菜单角色路径决定（见 menuVisibilityRules）。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/guest/practitionerChange`） · 静态隐藏：`True`
- 静态路由声明了 meta.hidden: true，但全站未做硬编码隐藏覆盖，运行时由 permission.js 第 42–44 行按后端返回的菜单角色路径重算 child.meta.hidden：checkPathExistence(role, route[i].path, path) 命中则该二级菜单 hidden 置 false（左侧菜单出现），后端未返回 /guest/practitionerChange 时 hidden 置 true（左侧菜单不出现）
- 该路由未配置 meta.adminPerm，因此第 42 行的 adminPerm 分支（按 getCurrentAdminLevel() 裁剪）不生效，菜单显隐完全取决于后端菜单路径，且此计算只作用于左侧导航展示

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由 isWhiteList 为 false：permission.js 第 158 行 whiteList 未命中后，第 160–168 行校验 getShId() / getAdminId() / getAuthorization()，任一缺失即 next({path: '/login', query}) 跳转登录页，登录态齐备才放行
- 登录态齐备后动态路由全量 addRoutes 注册；permission.js 第 170–177 行只在 to.matched 中存在 meta.adminPerm 且 getCurrentAdminLevel() 低于该级别时 next({path: '/dashboard/home', replace: true})，本路由无 meta.adminPerm，故后端菜单路径只决定左侧导航显隐，不影响本页 URL 直达

### 2.3 页内控件门控（`uiElementGuards`）
- 行内「审核」下拉仅在 v-if="scope.row.auditStatus === 0"（待审核）时渲染；审核状态列按 v-if="scope.row.auditStatus === -1"（已拒绝，红字）、v-if="scope.row.auditStatus === 0"（待审核，橙字）、v-if="scope.row.auditStatus === 1"（已通过，绿字）三分支展示
- 「登记信息」弹窗由 :visible.sync="registerVis" 控制，弹窗内部容器与「保存」「关闭」按钮再套一层 v-if="registerVis"；弹窗内 el-form 声明 disabled，字段为只读展示
- 顶部「数量：{{ total || 0 }}」始终展示；筛选区「从业类型」下拉为 filterable（未绑 clearable，不可清空），「执业岗位」「状态」下拉为 clearable filterable，「关键字」输入框 clearable maxlength="20" 且 @input 触发搜索
- 「批量删除」入口位于 xhy-table 的 #batch 具名插槽内，表格行选择由 @selection-change="handleSelectionChange" 维护 selectedRowList

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：7 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 8 个调用点关联 7 条 xhy-api 后端接口契约，均受 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 的 Bearer Token 校验保护；全局 Axios 封装在发包前自动注入 shId / branchId 并计算 MD5 sign 与 signTimeStamp 请求头，401/556 时统一登出并跳转 /login。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件（pageStateMixin 的 created 先于组件自身 created 执行） → pageStateMixin 在 created 中以 this.$route.fullPath 为 key 读取 Vuex pageCommonState，把缓存对象中与当前组件同名且 data 里存在的字段（page / size / keyword / practitionerType / registrationType / auditStatus）回填到实例，组件自身 created 随后把这 6 个键名写入 needSetDataKeyMixin 供 beforeDestroy 时回写。；结果：若曾离开本页，筛选条件与分页页码被还原（如回到第 2 页并保留关键字）；否则沿用 data 默认值 page=1、size=10、各筛选项为空串。 （证据：`src/common/pageStateMixin.js#L10-L20`, `src/views/guest/practitioner/practitionerChange.vue#L170`, `src/views/guest/practitioner/practitionerChange.vue#L201`）
2. **[created]** 条件：无条件（created 中 await this.getPractitionerList()，首屏第一个请求） → 调用 src/api/practitioner.js#practitionerTypeList（GET /admin/practitionerType/typeList，参数 shId: this.$getShId()、subjectType: 1）取从业类型；返回后读 sessionStorage 的 practitionerChangeType，若该值能在 practitionerTypeList 中找到同 id 项则回填 this.practitionerType 并 removeItem，否则执行 this.practitionerType ||= this.practitionerTypeList[0]?.id || ''。（覆盖 `callId`: guest__practitionerChange__c007__practitionerTypeList）；结果：填充「从业类型」下拉 practitionerTypeList，并确定当前 practitionerType：sessionStorage 带回的类型优先，其次列表首项 id，列表为空时为空串。 （证据：`src/views/guest/practitioner/practitionerChange.vue#L200-L203`, `src/views/guest/practitioner/practitionerChange.vue#L350-L365`, `src/views/guest/practitioner/practitionerChange.vue#L357-L363`）
3. **[created]** 条件：仅在 this.practitionerType 非空时（getPractitionerList 末尾 if(this.practitionerType) this.getRegistrationList().then()） → getPractitionerList 尾部以无 await 的 .then() 方式发起 getRegistrationList：GET /admin/practitioner/registrationTypes，参数 shId: this.$getShId()、practitionerType: this.practitionerType，结果写入 this.registrationList = (res?.data || [])。该请求与随后的 getList 同步发出、无 await 阻塞、异步并发完成。（覆盖 `callId`: guest__practitionerChange__c006__registrationTypes）；结果：填充「执业岗位」下拉 registrationList；practitionerType 为空时该请求不发起，下拉保持初始空串。 （证据：`src/views/guest/practitioner/practitionerChange.vue#L340-L348`, `src/views/guest/practitioner/practitionerChange.vue#L364`）
4. **[created]** 条件：无条件（created 中 await this.getList()，在 getPractitionerList 之后执行） → GET /admin/practitioner/registrations，参数 shId、page、size、keyword（?? null）、practitionerType、registrationType、auditStatus；发请求前 loading = true，返回后置 false；res.errno !== 0 时 this.$message.warning(res.errmsg) 并 return。（覆盖 `callId`: guest__practitionerChange__c008__registrations）；结果：this.total = res.data.total || 0、this.list = res.data.list || []，xhy-table 渲染登记记录（序号、提交时间、登记编号、执业岗位、从业者、身份证号、执业机构、登记日期、离职日期、登记状态、审核状态）。 （证据：`src/views/guest/practitioner/practitionerChange.vue#L203`, `src/views/guest/practitioner/practitionerChange.vue#L383-L402`, `src/views/guest/practitioner/practitionerChange.vue#L50-L106`）

## 四、用户核心交互流

### 按执业岗位 / 状态 / 关键字筛选登记列表（`flow_filter_registrations`）
- **触发入口**：`「执业岗位」下拉、「状态」下拉、「搜索执业机构、登记编号、姓名、身份证号」输入框` / `@change="_search"（执业岗位 / 状态）、@input="_search"（关键字）`（`src/views/guest/practitioner/practitionerChange.vue#L18-L20`, `src/views/guest/practitioner/practitionerChange.vue#L25-L29`, `src/views/guest/practitioner/practitionerChange.vue#L34-L35`）
- **前置条件**：_search 由 debounce 包裹（src/common/index.js#debounce，默认 wait=300），连续输入只会在停止输入后触发一次；「状态」下拉选项为内联枚举：待审核 0 / 已通过 1 / 已拒绝 -1
  1. 条件：无条件 → 筛选控件 change/input 触发 debounce 版 _search：先把 this.page 置 1，再调用 getList() 发起 GET /admin/practitioner/registrations（携带新的 keyword / registrationType / auditStatus）。（`callId`: guest__practitionerChange__c008__registrations） → 结果：按新条件从第 1 页重新加载，total 与 list 同步刷新表格。 （`src/views/guest/practitioner/practitionerChange.vue#L373-L376`, `src/views/guest/practitioner/practitionerChange.vue#L383-L402`, `src/common/index.js#L122-L124`）

### 切换从业类型并联动刷新执业岗位下拉与列表（`flow_switch_practitioner_type`）
- **触发入口**：`「从业类型」下拉（placeholder 为「请选择类型」）` / `@change="practitionerTypeChange"`（`src/views/guest/practitioner/practitionerChange.vue#L11-L13`）
- **前置条件**：下拉选项来自首屏 /admin/practitionerType/typeList 返回的 practitionerTypeList（:value="item.id"）；下拉为 filterable 且未绑定 clearable，切换后不会回到空值
  1. 条件：无条件 → practitionerTypeChange 先把 this.registrationType = '' 清空执业岗位筛选，再调用 getRegistrationList()：GET /admin/practitioner/registrationTypes，参数 shId、practitionerType = 新选中类型。（`callId`: guest__practitionerChange__c006__registrationTypes） → 结果：「执业岗位」下拉按新从业类型重新取数并覆盖 registrationList。 （`src/views/guest/practitioner/practitionerChange.vue#L367-L371`, `src/views/guest/practitioner/practitionerChange.vue#L340-L348`）
  2. 条件：无条件（_search 为 debounce 版，在本方法内紧接着被调用，延迟 300ms 后执行） → 随即调用 _search()：page 重置为 1 后调用 getList() 发起 GET /admin/practitioner/registrations（携带新的 practitionerType 与已清空的 registrationType）。（`callId`: guest__practitionerChange__c008__registrations） → 结果：登记列表按新从业类型从第 1 页刷新，数量与表格同步更新。 （`src/views/guest/practitioner/practitionerChange.vue#L367-L376`, `src/common/index.js#L122-L124`）

### 翻页与切换每页条数（`flow_pagination`）
- **触发入口**：`底部分页器（total, sizes, prev, pager, next）` / `@current-change="handleCurrentChange" / @size-change="_search"`（`src/views/guest/practitioner/practitionerChange.vue#L108-L110`）
- **前置条件**：每页条数可选值来自 pageSizeArrayMixin（:page-sizes="pageSizeArrayMixin"）；当前页与每页条数通过 :current-page.sync="page" / :page-size.sync="size" 双向绑定
  1. 条件：无条件（页码变化时） → handleCurrentChange(page) 写入 this.page 后调用 getList() 重新请求 /admin/practitioner/registrations。（`callId`: guest__practitionerChange__c008__registrations） → 结果：表格切换到目标页数据，序号列按 (page - 1) * size 重新计算展示。 （`src/views/guest/practitioner/practitionerChange.vue#L378-L381`, `src/views/guest/practitioner/practitionerChange.vue#L58-L62`）
  2. 条件：仅在每页条数变化时 → @size-change 直接调用 debounce 版 _search：page 置 1 后调用 getList()，按新 size 重新请求登记列表。（`callId`: guest__practitionerChange__c008__registrations） → 结果：列表回到第 1 页并按新的每页条数重新加载。 （`src/views/guest/practitioner/practitionerChange.vue#L108-L110`, `src/views/guest/practitioner/practitionerChange.vue#L373-L376`）

### 更多功能：批量导入 / 导出登记（`flow_more_functions`）
- **触发入口**：`「更多功能」下拉（批量导入 / 导出登记）` / `@command="morePage"`（`src/views/guest/practitioner/practitionerChange.vue#L37-L45`）
- **前置条件**：下拉项 command 取值分别为 batchImportPractitioner（批量导入）与 exportRegistrations（导出登记）；member-import 组件在任何时候都挂载在页面底部（importType="practitionerChange"），@importSuccess="_search"
  1. 条件：仅在 command === 'batchImportPractitioner' 时 → morePage 调用 this.$refs['practitioner-import'].clickImport()，唤起 member-import 共享组件的批量导入面板（其内部导入向导与模板下载等 12 个接口不在本页入口切片内）。 → 结果：打开导入面板；导入成功后组件抛出 importSuccess，页面 @importSuccess="_search" 重新拉取登记列表。 （`src/views/guest/practitioner/practitionerChange.vue#L253-L256`, `src/views/guest/practitioner/practitionerChange.vue#L124-L128`）
  2. 条件：仅在 command === 'exportRegistrations' 时 → morePage 调用 handleExport：GET /admin/practitioner/exportRegistrations，参数 shId: this.$getShId()、keyword（?? null）、practitionerType、registrationType、auditStatus；res.errno === 0 && res.data 时执行 window.open(res.data) 打开导出文件链接，否则 this.$message.warning(res.errmsg || '导出失败')。（`callId`: guest__practitionerChange__c003__exportRegistrations） → 结果：成功时浏览器新窗口（window.open）打开服务端返回的导出文件地址完成下载；失败仅弹出警告文案，不打开窗口。 （`src/views/guest/practitioner/practitionerChange.vue#L256-L258`, `src/views/guest/practitioner/practitionerChange.vue#L261-L275`, `src/views/guest/practitioner/practitionerChange.vue#L43`）

### 批量删除勾选的登记记录（`flow_batch_delete`）
- **触发入口**：`「批量删除」` / `@click="batchDelete"（xhy-table #batch 插槽内）`（`src/views/guest/practitioner/practitionerChange.vue#L51-L55`）
- **前置条件**：需先在表格勾选行，selectedRowList 由 @selection-change="handleSelectionChange" 维护（表格列带 reserve-selection）；二次确认弹窗「确认删除选中的记录?」需点「确定」
  1. 条件：仅在 !this.selectedRowList.length 成立（未勾选任何行）时 → 直接 this.$message.warning('请选择要删除的记录') 并 return，不进入确认弹窗、不发请求。 → 结果：给出「请选择要删除的记录」提示，页面数据不变。 （`src/views/guest/practitioner/practitionerChange.vue#L231-L234`）
  2. 条件：仅在已勾选行且 $confirm('确认删除选中的记录?') 中点「确定」后 → POST /admin/practitioner/deleteRegistration，参数 registrationId = this.selectedRowList.map(row => row.id).join(',')（逗号拼接的批量 ID 串；调用点未显式传 shId，全局 handleCommonParams 仍会按 getShId() 自动补 shId）。（`callId`: guest__practitionerChange__c002__deleteRegistration） → 结果：deleteRegistration 经 http.resFn 包装：业务成功（errno === 0）时提示「删除成功」，调用 this.$refs.Table?.clearSelection() 清空表格选中、selectedRowList 置空，再 await this.getList() 重新拉取列表；业务失败时 resFn 先弹 warning 再 reject，catch 中 e 为响应对象（不等于 'cancel'）只 console.error，不会提示「删除成功」、不清空选中也不刷新列表；用户点「取消」时 e === 'cancel' 被静默忽略。 （`src/views/guest/practitioner/practitionerChange.vue#L236-L250`, `src/plugins/axios.js#L227-L243`, `src/plugins/axios.js#L264-L285`）

### 逐行审核登记（通过 / 拒绝）（`flow_row_audit`）
- **触发入口**：`行内「审核」下拉（通过 / 拒绝）` / `@command="e => handleAudit(scope.row, e)"`（`src/views/guest/practitioner/practitionerChange.vue#L95-L101`）
- **前置条件**：「审核」下拉仅在 v-if="scope.row.auditStatus === 0"（待审核）时渲染；dropdown-item 的 command 为 1（通过）或 -1（拒绝）
  1. 条件：仅在 status === 1（通过）且 $confirm('您确定要通过该审核吗？') 点「确定」后 → handleAudit(row, 1) 先 await this.$confirm 二次确认，确认后调用 doAudit(row.id, 1)：POST /admin/practitioner/auditRegistration，参数 shId: this.$getShId()、registrationId = row.id、auditStatus = 1、auditReason = reason 默认 ''。（`callId`: guest__practitionerChange__c004__auditRegistration） → 结果：按 res.errno 弹出 success / warning(res.errmsg)；成功后调用 getList() 刷新列表，该行审核状态变为「已通过」（绿字）。 （`src/views/guest/practitioner/practitionerChange.vue#L277-L280`, `src/views/guest/practitioner/practitionerChange.vue#L296-L305`）
  2. 条件：仅在 status !== 1（即 -1 拒绝）时 → handleAudit 进入 else 分支：this.rejectForm.id = row.id 并置 this.rejectDialogVisible = true，弹出「填写拒绝理由」对话框（textarea rows=4，placeholder「请输入拒绝理由」）。 → 结果：显示拒绝理由输入弹窗，此时尚未发起任何请求。 （`src/views/guest/practitioner/practitionerChange.vue#L281-L284`, `src/views/guest/practitioner/practitionerChange.vue#L130-L149`）
  3. 条件：仅在 rejectForm.reason 为空时点「确 定」 → confirmReject 首先 if(!this.rejectForm.reason) 判断，为空则 this.$message.warning('请填写拒绝理由') 并 return。 → 结果：提示「请填写拒绝理由」，弹窗保持打开且不发请求。 （`src/views/guest/practitioner/practitionerChange.vue#L287-L290`）
  4. 条件：仅在 rejection 理由非空且点「确 定」后 → confirmReject 调用 doAudit(this.rejectForm.id, -1, this.rejectForm.reason)：POST /admin/practitioner/auditRegistration，参数 shId、registrationId、auditStatus = -1、auditReason = 填写的拒绝理由。（`callId`: guest__practitionerChange__c004__auditRegistration） → 结果：无论接口成功与否都关闭弹窗并把 rejectForm.reason 清空；接口成功后 getList() 刷新，该行状态变为「已拒绝」（红字）。 （`src/views/guest/practitioner/practitionerChange.vue#L291-L305`, `src/views/guest/practitioner/practitionerChange.vue#L147`）

### 查看登记信息并保存登记表单（`flow_register_info_and_save`）
- **触发入口**：`行内「登记信息」` / `@click="registerInfo(scope.row)"`（`src/views/guest/practitioner/practitionerChange.vue#L94`）
- **前置条件**：行数据 row 携带 registrationFormId 与 id（登记记录主键）；「保存」按钮位于 :visible.sync="registerVis" 的弹窗内，且带 v-prevent-re-click 防重复点击
  1. 条件：无条件 → registerInfo(row)：this.rowId = row.id，await FormUtils.getFirstFieldList({formId: row.registrationFormId, recordId: row.id}) 取字段数据写入 registerList，随后 this.registerVis = true，弹窗「登记信息」内 form-list 以 :form-list-data="registerList" show-field openFlex 渲染。 → 结果：弹出「登记信息」弹窗并按 row.registrationFormId 动态渲染字段（组件内部表单字段接口不在本页切片内）。 （`src/views/guest/practitioner/practitionerChange.vue#L318-L322`, `src/views/guest/practitioner/practitionerChange.vue#L112-L116`）
  2. 条件：仅在 answerObj.status !== -1 且 answers?.length !== 0（否则方法内直接 return） → saveRegister：let answerObj = await this.$refs.registerRef?.getAnswer(false) || {status: -1, data: null}; 取 fieldObj 与 data: answers 后校验，通过则 POST /admin/practitioner/updateRegistration，参数 id = this.rowId、...fieldObj、formAnswers = answers。（`callId`: guest__practitionerChange__c001__updateRegistration） → 结果：按 res.errno === 0 提示 success / warning(res.errmsg)；成功时 this.registerVis = false 关闭弹窗并 getList() 刷新列表。 （`src/views/guest/practitioner/practitionerChange.vue#L211-L226`, `src/views/guest/practitioner/practitionerChange.vue#L119`）
  3. 条件：无条件（点「关闭」时） → 执行内联语句 registerVis = false 关闭「登记信息」弹窗。 → 结果：弹窗关闭，未保存的登记表单内容被丢弃。 （`src/views/guest/practitioner/practitionerChange.vue#L120`, `src/views/guest/practitioner/practitionerChange.vue#L112-L123`）

### 删除单条登记记录（`flow_delete_single_registration`）
- **触发入口**：`行内「删除」` / `@click="registerDelete(scope.row)"`（`src/views/guest/practitioner/practitionerChange.vue#L102`）
- **前置条件**：二次确认弹窗「确定要删除登记信息吗?删除后关联数据会丢失且不可恢复，请谨慎操作！」需点「确定」
  1. 条件：仅在 $confirm 中点「确定」后（.then 分支） → POST /admin/practitioner/deleteRegistration，参数 shId: this.$getShId()、registrationId = row.id（单条 ID，与批量删除的调用点不同）。（`callId`: guest__practitionerChange__c005__deleteRegistration） → 结果：提示「删除成功」后 await this.getList() 重新拉取登记列表；该调用链未接 catch，用户点「取消」时 MessageBox 以 'cancel' reject，页面无提示（见 edgeCasesAndErrors）。 （`src/views/guest/practitioner/practitionerChange.vue#L324-L337`）

### 查看从业者「从业信息」（`flow_update_practitioner_info`）
- **触发入口**：`行内「从业信息」` / `@click="updateUser(scope.row)"`（`src/views/guest/practitioner/practitionerChange.vue#L93`）
- **前置条件**：行数据携带 practitionerId 与 userId
  1. 条件：无条件 → updateUser(row)：拼 query = {practitionerId: row.practitionerId, userId: row.userId} 后 this.$router.push({path: '/guest/practitionerUpdate', query}) 跳转到从业信息页。 → 结果：离开本页进入 guest__practitionerUpdate，目标页通过 query 的 practitionerId / userId 定位从业者。 （`src/views/guest/practitioner/practitionerChange.vue#L307-L316`, `src/views/guest/practitioner/practitionerChange.vue#L93`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`「返回」` / `@click="returnBack"`（`src/views/guest/practitioner/practitionerChange.vue#L46`）
  1. 条件：无条件 → returnBack：先 this.$closeTagView() 关闭当前页签，再 this.$router.go(-1) 回退浏览器历史一步。 → 结果：当前页签被关闭并回到上一页（回退到进入本页前的路由，如来源列表页）。 （`src/views/guest/practitioner/practitionerChange.vue#L207-L210`, `src/views/guest/practitioner/practitionerChange.vue#L46`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `guest__practitionerChange__c001__updateRegistration` | 保存 | `POST /admin/practitioner/updateRegistration` | `b9d6f5481337e3f61fd5b4226f16ce424705dbacb4da8f31eac9e06b4a066ec7` | if (answerObj.status === -1 \|\| answers?.length === 0) return; | `src/views/guest/practitioner/practitionerChange.vue#L220` |
| `guest__practitionerChange__c002__deleteRegistration` | 批量删除 | `POST /admin/practitioner/deleteRegistration` | `16050e5757f218394a94f36658003b3823e21db46d58f4b785ae657191b38e77` | if (!this.selectedRowList.length) { return this.$message.warning('请选择要删除的记录'); } | `src/views/guest/practitioner/practitionerChange.vue#L243` |
| `guest__practitionerChange__c003__exportRegistrations` | handleExport | `GET /admin/practitioner/exportRegistrations` | `4cf2b819e4aee83e756f74e51646ba5d99a131bd678e109581ee55c935335879` | - | `src/views/guest/practitioner/practitionerChange.vue#L269` |
| `guest__practitionerChange__c004__auditRegistration` | doAudit | `POST /admin/practitioner/auditRegistration` | `0dec37db2cd2c16bf777430f9dd679eecd62584e039dafca63561f8327b06cdd` | - | `src/views/guest/practitioner/practitionerChange.vue#L297-L302` |
| `guest__practitionerChange__c005__deleteRegistration` | 删除 | `POST /admin/practitioner/deleteRegistration` | `16050e5757f218394a94f36658003b3823e21db46d58f4b785ae657191b38e77` | - | `src/views/guest/practitioner/practitionerChange.vue#L330-L333` |
| `guest__practitionerChange__c006__registrationTypes` | getRegistrationList | `GET /admin/practitioner/registrationTypes` | `1bf589f55492ab65664ff6506721a922a5cc70a0ffbac9f7468467e6fb60ce88` | - | `src/views/guest/practitioner/practitionerChange.vue#L346` |
| `guest__practitionerChange__c007__practitionerTypeList` | getPractitionerList | `GET /admin/practitionerType/typeList` | `8218eb4b2af1f66d47e2fe8afbc53aebfae55487a8cd164c4e2d577693595244` | - | `src/views/guest/practitioner/practitionerChange.vue#L355` |
| `guest__practitionerChange__c008__registrations` | 初始化/加载 | `GET /admin/practitioner/registrations` | `5036f35e7a8fb32ce17e35f260fb7763f08ac9f9da429e464be3717f18f2c735` | - | `src/views/guest/practitioner/practitionerChange.vue#L394` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `guest__practitionerChange__c008__registrations` | `data.total` | `total` | 是 | - | `src/views/guest/practitioner/practitionerChange.vue#L399` |
| `guest__practitionerChange__c008__registrations` | `data.list` | `list` | 是 | - | `src/views/guest/practitioner/practitionerChange.vue#L400` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
  - `comp__components__xhyForm__formList`（`src/components/xhyForm/formList.vue`，确定性：`conditional`）
  - `comp__components__memberImport__memberImport`（`src/components/memberImport/memberImport.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/guest/practitioner/practitionerChange.vue#L209`）
  - `window_open` → `res.data`（参数：无，`src/views/guest/practitioner/practitionerChange.vue#L271`）
  - `push` → `guest__practitionerUpdate`（参数：practitionerId, userId，`src/views/guest/practitioner/practitionerChange.vue#L312-L315`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyTable__xhyTable`：主体列表由共享表格组件 xhy-table 承载（:data="list"、:row-key="row => row.id"、:loading="loading"）：xhy-table 内部渲染 el-table，提供 #batch 批量条与 #column 列插槽，并把 el-table 的 selection-change 转发给页面；本页各列 el-table-column 与「批量删除」按钮仍由页面在插槽内定义，不属于组件内部实现。（`src/views/guest/practitioner/practitionerChange.vue#L50-L106`, `src/components/xhyTable/xhyTable.vue#L4-L14`）
- **[shared_component_open]** `comp__components__xhyForm__formList`：「登记信息」弹窗用 form-list（:form-list-data="registerList" show-field openFlex）展示登记表单字段，保存时通过 this.$refs.registerRef.getAnswer(false) 取值。（`src/views/guest/practitioner/practitionerChange.vue#L113-L121`, `src/views/guest/practitioner/practitionerChange.vue#L211-L213`）
- **[shared_component_open]** `comp__components__memberImport__memberImport`：页面常驻挂载 member-import（importType="practitionerChange"，ref="practitioner-import"），「更多功能 -> 批量导入」通过 this.$refs['practitioner-import'].clickImport() 唤起其导入面板，导入成功后 @importSuccess="_search" 刷新列表。（`src/views/guest/practitioner/practitionerChange.vue#L124-L128`, `src/views/guest/practitioner/practitionerChange.vue#L253-L256`）
- **[storage_write]** `sessionStorage:practitionerChangeType`：首屏读取 sessionStorage 的 practitionerChangeType 命中当前类型列表后，用后即焚式地 sessionStorage.removeItem('practitionerChangeType')，避免下次进入仍被旧类型劫持。（`src/views/guest/practitioner/practitionerChange.vue#L357-L361`）
- **[vuex_write]** `Vuex:pageCommonState`：离开页面时 pageStateMixin 的 beforeDestroy 用 needSetDataKeyMixin（page / size / keyword / practitionerType / registrationType / auditStatus）收集当前值，并 commit('PAGE_COMMON_STATE', [this.currentRouteName, {...旧值, ...新值}]) 写回 Vuex 供下次进入还原（this.currentRouteName 在 created 时由 this.$route.fullPath 赋值，销毁时不会随新路由漂移）。（`src/common/pageStateMixin.js#L22-L39`, `src/views/guest/practitioner/practitionerChange.vue#L201`）
- **[file_export]** `/admin/practitioner/exportRegistrations`：「更多功能 -> 导出登记」按当前筛选条件请求导出接口，成功时以 window.open(res.data) 打开服务端返回的文件地址下载。（`src/views/guest/practitioner/practitionerChange.vue#L261-L275`）

- **边界/异常**：未勾选任何行就点击「批量删除」（!this.selectedRowList.length） → 只弹 this.$message.warning('请选择要删除的记录') 并 return，不发 deleteRegistration 请求、不弹确认框。（`src/views/guest/practitioner/practitionerChange.vue#L231-L234`）
- **边界/异常**：导出接口返回 res.errno !== 0 或 res.data 为空 → 不执行 window.open，改弹 this.$message.warning(res.errmsg || '导出失败')，因此不会打开空白窗口。（`src/views/guest/practitioner/practitionerChange.vue#L269-L274`）
- **边界/异常**：「登记信息」弹窗里点「保存」时 getAnswer 返回空（this.$refs.registerRef 不存在，或返回 status === -1，或 answers?.length === 0） → saveRegister 直接 return，不发 updateRegistration；叠加弹窗内 el-form 声明了 disabled（字段只读展示），实际可编辑内容有限。（`src/views/guest/practitioner/practitionerChange.vue#L211-L214`, `src/views/guest/practitioner/practitionerChange.vue#L113-L121`）
- **边界/异常**：「填写拒绝理由」弹窗中未填理由就点「确 定」 → confirmReject 命中 if(!this.rejectForm.reason)，提示「请填写拒绝理由」并 return，auditRegistration 不被调用，弹窗保持打开。（`src/views/guest/practitioner/practitionerChange.vue#L287-L290`）
- **边界/异常**：单条删除的 $confirm 被用户点「取消」，或 deleteRegistration 业务失败（errno !== 0） → registerDelete 的 Promise 链只有 .then 未接 .catch：点「取消」时 Element MessageBox 以 'cancel' reject，无任何提示与后续处理（与 batchDelete 的 catch 中 e === 'cancel' 静默处理不同）；业务失败时 http.resFn 已先弹 warning 再 reject，该 .then 链同样无 catch，因此「删除成功」提示与后续 getList 刷新都不执行，两种情况均属于未处理的 Promise 拒绝。（`src/views/guest/practitioner/practitionerChange.vue#L324-L337`, `src/views/guest/practitioner/practitionerChange.vue#L236-L250`, `src/plugins/axios.js#L264-L285`）
- **边界/异常**：任一接口发生网络 / 技术性异常（http.get/post/json 只在网络层失败等异常时 reject；业务 errno !== 0 仍会正常 resolve 并把 errno/errmsg 交给调用方判断） → 除 batchDelete 外本页调用链均未接 catch：getList 在 await 之后才执行 this.loading = false，技术异常时 loading 会停在 true（表格持续 loading）且 created 中后续步骤中断；saveRegister / doAudit / handleExport / registerInfo / getPractitionerList / getRegistrationList 的 await 之后提示与后续动作都不执行，handleAudit 中 $confirm 被取消也抛错，这些均产生未处理的 Promise 拒绝。（`src/views/guest/practitioner/practitionerChange.vue#L393-L401`, `src/views/guest/practitioner/practitionerChange.vue#L220-L221`, `src/views/guest/practitioner/practitionerChange.vue#L269-L274`, `src/views/guest/practitioner/practitionerChange.vue#L296-L304`, `src/views/guest/practitioner/practitionerChange.vue#L277-L280`）
- **边界/异常**：getList 返回 res.errno !== 0 → this.$message.warning(res.errmsg) 后直接 return，this.total 与 this.list 保持上一次的值（不清空表格），loading 已在请求返回后置 false。（`src/views/guest/practitioner/practitionerChange.vue#L393-L401`）
- **边界/异常**：首屏 /admin/practitionerType/typeList 返回空列表 → practitionerType ||= this.practitionerTypeList[0]?.id || '' 得到空串，末尾 if(this.practitionerType) 不成立，registrationTypes 请求被跳过，「从业类型」「执业岗位」两个下拉均为空；登记列表仍会照常发起 registrations 查询。（`src/views/guest/practitioner/practitionerChange.vue#L355-L364`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：核心展示与表单能力封装在共享组件内部未展开：xhy-table 的 el-table 封装、批量条（showBatch 仅在组件内部已选行非空时渲染）与选中态转发行为、form-list（19 个内部接口，含 getAnswer 取答案逻辑，决定 saveRegister 的 status 与 answers）、member-import 的批量导入向导（12 个内部接口，含模板下载与导入校验）均只在入口切片之外实现。（`src/views/guest/practitioner/practitionerChange.vue#L50-L106`, `src/views/guest/practitioner/practitionerChange.vue#L113-L128`, `src/components/xhyTable/xhyTable.vue#L42-L44`）
- **[runtime_dependent]**（`refId=None`）：「登记信息」弹窗字段来自 FormUtils.getFirstFieldList({formId: row.registrationFormId, recordId: row.id})：formId 取自每行后端返回的 registrationFormId，字段结构由该协会表单配置在运行期决定，不在本页静态契约的 apiCalls 内。（`src/views/guest/practitioner/practitionerChange.vue#L318-L322`）
