# `/guest/registrationNoRule` — 用户管理 > 登记编号规则

- **`pageId`**：`guest__registrationNoRule` · **菜单域**：`guest` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/guest/practitioner/registrationNoRule.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L1705-L1712`

## 一、页面概览

「登记编号规则」页（/guest/registrationNoRule，菜单归属「用户管理 -> 登记编号规则」）是空壳路由页：模板仅一行 no-rule 组件，并用 v-if="practitionerTypeId" 控制是否挂载，入参固定为 title="登记编号规则"、:no-rule-type="7"、:display-types="[1,2,3]"、:extend-id="practitionerTypeId"。页面自身 created 只从 $route.query 读 practitionerTypeId，不发任何接口；编号规则分段的列表查询（getMemberNoRules）、增删改（addMemberNoRule / updateMemberNoRule / delMemberNoRule）、变量字段取值与项目申报类型（getVarFields / projectTypes）以及拖拽排序（updateNoRuleSort）全部由共享组件 comp__components__noRule__noRule 在内部发起，因此本页契约 apiCalls 为 0、backendAuthSummary 为 null。左侧菜单显隐由 permission.js 依据后端下发的菜单角色路径动态重算，路由本身无 meta.adminPerm，不影响地址栏直达。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「用户管理 -> 登记编号规则」进入 /guest/registrationNoRule，也可由已登录管理员在地址栏直接访问；URL 必须携带 query.practitionerTypeId 才有可见内容，否则页面为空白。带参入口是「从业登记字段」tab 的 xhy-form registrationNo 插槽内「规则」按钮（xhyForm 只在字段行 fieldProperty === 'registrationNo' 时渲染该插槽；点击走 practitionerFormTabs.vue 的 registrationNoRule 方法），其 $router.push({path: '/guest/registrationNoRule', query: {practitionerTypeId: this.id}}) 带入当前从业类型 id。
- **URL 参数**：practitionerTypeId=从业类型 ID（来自 this.$route.query.practitionerTypeId），既作为 no-rule 组件是否挂载的 v-if 条件，又作为其 extend-id 透传成接口请求参数 subjectId

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/guest/registrationNoRule`） · 静态隐藏：`False`
- 静态路由表该条目只声明 path/name/component 与 meta.title，未设置隐藏标记，也未配置 meta.adminPerm，且不在 permission.js 硬编码隐藏名单内
- 运行时由 permission.js 第 42–44 行按后端返回的菜单角色路径重算 child.meta.hidden：checkPathExistence(role, route[i].path, path) 命中则二级菜单 hidden 置 false（左侧出现「登记编号规则」），后端未下发 /guest/registrationNoRule 时 hidden 置 true（左侧不出现）；该计算只作用于左侧导航展示

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- isWhiteList 为 false：permission.js 第 158 行 whiteList 未命中后，第 160–168 行校验 getShId() / getAdminId() / getAuthorization()，任一缺失即 next({path: '/login', query}) 跳转登录页，登录态齐备才放行
- 登录态齐备且动态路由已就绪时，第 170–177 行仅对 to.matched 中带 meta.adminPerm 且 getCurrentAdminLevel() 低于该级别的路由执行 next({path: '/dashboard/home', replace: true})；本路由无 meta.adminPerm，该分支不生效
- 登录后动态路由全量 addRoutes 注册，后端菜单路径只决定左侧导航显隐，不影响本页地址栏直达

### 2.3 页内控件门控（`uiElementGuards`）
- 页面唯一内容为 no-rule 组件，且受 v-if="practitionerTypeId" 控制：query 未携带或值为空串时整个页面无任何内容与请求
- no-rule 组件以 title="登记编号规则"、:no-rule-type="7"（覆盖组件默认值 6）、:display-types="[1,2,3]"（覆盖组件默认值 [1,2,3,4,5,6]）、:extend-id="practitionerTypeId" 固定入参挂载
- 因 display-types 含 3，分段表格会额外渲染「字段名称」列（no-rule.vue 第 29 行 v-if="displayTypes.includes(3)"），该列取 variable 字段映射出的 permitName
- 组件顶部左侧固定渲染标题，右侧依次为「添加分段」「返回」两个按钮，均无权限或业务状态判断；表格操作列每行固定给出「编辑」「删除」

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 读取 this.$route.query 的 practitionerTypeId，并执行 this.practitionerTypeId = practitionerTypeId || ''；本方法不发起任何接口，也没有 watch $route 的监听。；结果：得到 no-rule 组件的挂载开关与 extend-id：query 带值时进入下一步渲染，未带值时页面保持空白且零请求。 （证据：`src/views/guest/practitioner/registrationNoRule.vue#L15-L18`, `src/views/guest/practitioner/registrationNoRule.vue#L10-L14`）
2. **[created]** 条件：仅在 this.practitionerTypeId 非空时（模板 v-if="practitionerTypeId"） → 渲染共享组件 comp__components__noRule__noRule（tagName no-rule），透传 title="登记编号规则"、:no-rule-type="7"、:display-types="[1,2,3]"、:extend-id="practitionerTypeId"；组件自身 created 再串行 await getCategoryFields()（displayTypes 含 3 才继续，GET /admin/noRule/varFields）→ getList()（GET /admin/noRule/getNoRules，参数 shId、noRuleType=7、page=1、size=0，extendId 非空时带 subjectId）→ getProjectTypeList()（tagType===14 且 extendId 非空时 GET /admin/declaration/projectType/projectTypes），mounted 中执行 initializeSortable() 上拖拽排序（updateNoRuleSort）；但 created 是 async，Vue 2 不等待其内部 await，mounted 会在 created 返回 pending Promise 后立即执行，故排序初始化与上述三个请求实际并发（此时 list 可能仍为空）。；结果：以 noRuleType=7、subjectId=practitionerTypeId 拉取该从业类型的登记编号分段并渲染表格（序号、类型、分段名称、长度、默认值、初始值、字段名称、操作），并完成行拖拽排序初始化。 （证据：`src/views/guest/practitioner/registrationNoRule.vue#L2`, `src/components/noRule/noRule.vue#L267-L274`, `src/components/noRule/noRule.vue#L282-L299`, `src/components/noRule/noRule.vue#L13-L36`）

## 四、用户核心交互流

### 添加登记编号分段（`flow_add_no_rule_segment`）
- **触发入口**：`「添加分段」按钮（no-rule 组件顶部）` / `@click="clickAddRule"`（`src/components/noRule/noRule.vue#L8`）
- **前置条件**：practitionerTypeId 非空，no-rule 组件已挂载；弹窗 :close-on-click-modal="false"，点遮罩不会误关闭表单
  1. 条件：无条件 → clickAddRule() 置 setRuleVis = true、showOptionsList = false，并把 form 重置为 {defaultValue:'', fragName:'', id:'', length:'', startValue:'', type:1, variable:'', optionValues:[]}。 → 结果：弹出标题「添加字段」的编辑弹窗（form.id 为空），分段类型默认 1（固定值）。 （`src/components/noRule/noRule.vue#L587-L601`, `src/components/noRule/noRule.vue#L38-L44`）
  2. 条件：仅在点弹窗确认（confirm）且校验不通过时：类型 1 缺 defaultValue、类型 2/7 缺 length 或 length 非正整数、缺 startValue、length < startValue 长度，类型 3 缺 variable → confirm() 按 form.type 分支逐一校验，校验失败即 showMessage 提示（如「请输入分段名称」「长度必须为正整数！」「递增片段的长度需大于等于初始值！」）并 return。 → 结果：弹窗保持打开、不提交请求，用户需补齐必填项。 （`src/components/noRule/noRule.vue#L494-L567`）
  3. 条件：仅在 form.id 为空（新增）且校验通过时：let API = id ? updateMemberNoRule : addMemberNoRule → 组装 params（fragName、type、shId: this.$getShId()、noRuleType: 7、extendId 非空时 subjectId: extendId，并按类型追加 defaultValue/length/startValue/variable/optionValues/noJobLevelConfigList）后调用 addMemberNoRule。 → 结果：提交新增分段；该调用属共享组件内部接口，未登记在本页 apiCalls 中。 （`src/components/noRule/noRule.vue#L483-L494`, `src/components/noRule/noRule.vue#L569-L573`）
  4. 条件：仅在 res.errno === 0 时 → showMessage(res.errmsg, 'success') 后 await this.getList() 重新拉取分段列表，并置 setRuleVis = false 关闭弹窗（关闭语句在 getList 的 await 之后，刷新失败会中断关闭）。 → 结果：表格出现新分段，弹窗关闭；errno !== 0 时只弹警告，弹窗保持打开、列表不刷新；若保存成功后 getList 请求因网络/HTTP 异常 reject，await 抛出且无 catch，setRuleVis = false 不执行，弹窗保持打开（分段实际已保存）。 （`src/components/noRule/noRule.vue#L573-L577`）

### 删除登记编号分段（`flow_delete_no_rule_segment`）
- **触发入口**：`行内「删除」按钮` / `@click="delRule(scope.row.id)"`（`src/components/noRule/noRule.vue#L33`）
- **前置条件**：practitionerTypeId 非空，no-rule 组件已挂载且表格存在分段行
  1. 条件：仅在传入 id 非空时（方法首行 if (!id) return） → 调用 delMemberNoRule({id})，按 res.errno 用 this.$message[res.errno === 0 ? 'success' : 'warning'](res.errmsg) 提示，随后 await this.getList() 刷新列表（只要接口响应正常返回，无论 errno 是否为 0 都会刷新）。 → 结果：删除后列表立即重新拉取（无论 errno 是否为 0 都会 getList）；若请求因网络/HTTP 异常 reject，await 抛出且无 catch，getList 不会执行；源码中该流程没有 $confirm 二次确认。 （`src/components/noRule/noRule.vue#L580-L586`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`「返回」按钮（no-rule 组件顶部）` / `@click="returnBack"`（`src/components/noRule/noRule.vue#L9`）
  1. 条件：无条件 → no-rule 组件自定义的 returnBack（非 mixin 版本）执行 this.$closeTagView() 关闭当前页签视图 + this.$router.go(-1)。 → 结果：关闭当前页签并回退到上一页（浏览历史无上一条时停留本页）。 （`src/components/noRule/noRule.vue#L479-L482`, `src/components/noRule/noRule.vue#L9`）


## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__noRule__noRule`（`src/components/noRule/noRule.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__noRule__noRule`：页面全部业务能力由 no-rule 组件承载：created 串行 await getCategoryFields（GET /admin/noRule/varFields，displayTypes 含 3 才继续）→ getList（GET /admin/noRule/getNoRules，noRuleType=7、subjectId=extendId）→ getProjectTypeList（GET /admin/declaration/projectType/projectTypes），mounted 用 initDraggableUtil 绑定 updateNoRuleSort 拖拽排序；组件共关联 11 条接口，另含 addMemberNoRule（POST /admin/noRule/addNoRule）/ updateMemberNoRule（POST /admin/noRule/updateNoRule）/ delMemberNoRule（POST /admin/noRule/deleteNoRule）/ getNoRuleDetail / memberJobList / getNoJobLevelRoleList 等；created 为 async，Vue 2 不等待其内部 await，mounted 的排序初始化与上述请求并发执行。（`src/views/guest/practitioner/registrationNoRule.vue#L1-L3`, `src/components/noRule/noRule.vue#L267-L281`, `src/components/noRule/noRule.vue#L282-L299`, `src/components/noRule/noRule.vue#L467-L478`）
- **[route_navigation]** `src/components/noRule/noRule.vue#returnBack → this.$router.go(-1)`：no-rule 组件顶部「返回」按钮自行实现回退：先 $closeTagView() 关闭当前页签，再 $router.go(-1) 返回上一页。（`src/components/noRule/noRule.vue#L9`, `src/components/noRule/noRule.vue#L479-L482`）

- **边界/异常**：直接访问 /guest/registrationNoRule 但 URL 未携带 query.practitionerTypeId（或值为空串） → this.practitionerTypeId 为 ''，模板 v-if="practitionerTypeId" 不成立，no-rule 不挂载，页面呈空白且不发起任何请求。（`src/views/guest/practitioner/registrationNoRule.vue#L2`, `src/views/guest/practitioner/registrationNoRule.vue#L16-L17`）
- **边界/异常**：页内 query 发生变化（例如通过路由参数切换 practitionerTypeId） → 页面只在 created 读取一次 query，既无 watch $route 也没用 :key 强制重建组件，同页切换 practitionerTypeId 不会重新拉取分段列表，需重新进入路由。（`src/views/guest/practitioner/registrationNoRule.vue#L15-L18`, `src/views/guest/practitioner/registrationNoRule.vue#L2`）
- **边界/异常**：no-rule 组件内 getList 响应 errno !== 0（组件未校验 errno）或 data.list 缺失，或请求因网络/HTTP 异常 reject → 前两种情况下组件直接把 (res?.data?.list || []) 赋给 list：data.list 缺失时为空数组、表格无数据行，且组件没有任何错误提示；请求 reject 时 await 抛出未捕获的 rejection，list 保持上一次值，created 串行链中断，其后的 getProjectTypeList 不再执行。顶部标题与「添加分段」「返回」仍可用。（`src/components/noRule/noRule.vue#L282-L299`, `src/components/noRule/noRule.vue#L267-L271`）
- **边界/异常**：新增分段弹窗中分段类型取 1（固定值）但未填默认值 → confirm 在类型 1 分支执行 if (!defaultValue) return showMessage('请输入默认值')，不提交请求、弹窗不关闭。（`src/components/noRule/noRule.vue#L499-L504`）
- **边界/异常**：删除分段接口返回 errno !== 0 → 只弹出 res.errmsg 警告，但仍会 await this.getList() 重新拉取列表（源码未在失败时跳过刷新；仅限接口响应正常返回，网络/HTTP 异常时 await 抛出且不会刷新）。（`src/components/noRule/noRule.vue#L580-L586`）
- **边界/异常**：getProjectTypeList 中 projectTypes 业务失败（errno !== 0）或请求异常 → projectTypes 走 http.resFn：errno !== 0 时先弹 res.errmsg 警告再 reject，网络/HTTP 异常同样 reject；getProjectTypeList 未写 try/catch，created 中该 await 抛出未捕获的 rejection，projectTypeList 不更新（该请求已是 created 串行链的最后一步）。（`src/components/noRule/noRule.vue#L467-L478`, `src/api/project.js#L224-L225`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：本页为 0 接口空壳路由，编号规则分段的列表、增删改、变量字段、项目申报类型与拖拽排序全部封装在 comp__components__noRule__noRule（关联 11 条接口）内部；这些内部接口不属于本页 apiCalls，其返回结构与失败分支未在本页切片展开，因此 backendAuthSummary 为 null。（`src/views/guest/practitioner/registrationNoRule.vue#L1-L3`, `src/components/noRule/noRule.vue#L162-L178`, `src/components/noRule/noRule.vue#L267-L274`）
- **[other]**（`refId=None`）：no-rule 组件的 addMemberNoRule / updateMemberNoRule / delMemberNoRule / updateNoRuleSort / getVarFields 等接口经 import 直接引用（第 162–178 行），页面契约中无对应 callId，故不能计入本页 callId 覆盖。（`src/components/noRule/noRule.vue#L162-L178`, `src/components/noRule/noRule.vue#L569-L572`）
