# `/column/continueEducationSignList` — 平台版块 > 继续教育报名列表

- **`pageId`**：`column__continueEducationSignList` · **菜单域**：`column` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/column/continueEducation/continueEducationSignList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2946-L2954`

## 一、页面概览

「继续教育报名列表」页（/column/continueEducationSignList，菜单「平台版块 -> 继续教育报名列表」）展示某个继续教育项目的报名人员，是报名数据维护页：支持关键词与高级搜索、自定义表格列、排序、编辑报名表单、换人、单条/批量删除、异步导出与批量发证。created 从 $route.query 取出 id/title 后，先取报名表单配置（/admin/signUp/signInfo，type=5），再按 educationId 请求 /admin/continueEducation/signUserList（固定 registrationStatus=1）。表格与高级搜索分别委托共享组件 xhy-table、more-search，报名表单编辑与换人委托 answer-vis、answer-edit-vis；导出成功后跳转 /dashboard/exportTaskList，点击得分跳转 /training/examResults。菜单显隐由后端 res.path 动态重算，路由需登录但登录后可 URL 直达。

## 二、四层权限与入口约束

- **访问入口**：由「继续教育」项目列表页（/column/continueEducationList）行内「报名列表」按钮 goSignList(scope.row) 携带 query.id 与 query.title 跳转进入；路由声明了 meta.hidden: true，一般不以左侧菜单项暴露；已登录用户也可直接输入 URL，但缺少 query.id 时页面不加载任何数据。
- **URL 参数**：id=继续教育项目 ID（created 中解构 ({id: this.educationId, title: this.title} = this.$route.query)；作为 signInfo 的 subjectId 与列表请求的 educationId，为空时 init 与 getList 均直接 return）；title=项目标题（用于页头展示、导出任务标题 exportTitle 以及跳转考试结果页的 title 参数）；无 route.params 读取；分页、关键词、排序保存在组件 data 的 query / sortField / sortType 中

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/column/continueEducationSignList`） · 静态隐藏：`True`
- 路由在 asyncRouterMap 中静态声明 meta.hidden: true（src/router/index.js 第 2946–2954 行），且未配置 meta.adminPerm
- permission.js 的 getAddRoute 对无 meta.adminPerm 的子路由执行 child.meta.hidden = !checkPathExistence(role, 父路径, 本路径)（第 42–44 行）：由后端返回的 res.path 是否包含 /column/continueEducationSignList 动态重算显隐，后端返回该路径时左侧菜单会显示，未返回时隐藏——路由表里的静态 hidden 会被这次重算覆盖
- 无 hardcodedHiddenOverrides 硬编码隐藏名单项，也不在 constantRouterMap 常驻路由内

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 登录是前置条件：whiteList 仅含 /printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList，本路由不在其中；permission.js 第 158–168 行在缺少 shId / adminId / Authorization 时 next({path: '/login'})
- 登录后动态路由全量 addRoutes 注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截直达（permission.js 第 170–178 行）；本路由无 adminPerm，不会按后端菜单路径拦截 URL 直达，菜单路径只影响左侧导航显隐
- 动态路由未注册时先 loadChamberRoutes() 再 next({...to, replace: true}) 重进，失败则 logout + RESET_SESSION_STATE + resetRouter 并跳 /login（permission.js 第 180–202 行）

### 2.3 页内控件门控（`uiElementGuards`）
- 「更多操作」下拉中的「批量发证」受 :disabled="!signList.length" 控制，当前页无数据时禁用（第 23–25 行）；同下拉的「导出」无禁用条件
- 行内「删除」按钮受 v-perm="'trainingSignList.delete'" 指令控制：当前管理员没有该权限点时 v-perm 在 bind 阶段把按钮置为 display:none 隐藏（元素仍在 DOM，不是移除/不渲染，第 85 行）；「编辑」「换人」无权限指令
- 姓名列只在 column.prop === 'username' 时渲染，且仅当 !isIdEmpty(scope.row.userId) 才附加 xhy-link-o 可点击样式（第 65–69 行）
- 得分列仅当 column.prop === 'score' 时特殊渲染：scope.row.score != null && scope.row.score !== '' 才渲染可点击按钮跳考试结果，否则显示「—」（第 59–63 行）
- 扩展字段列由 tableColumn 驱动，v-if="column.show" 决定该列是否渲染（第 51–57 行）；可排序列在 updateTableColumns 中写死白名单 ['tagName','checkTime','registrationTime','companyName','jobName','createTime']，其余列 sortable 置 false（第 212 行）
- 批量操作条来自 xhy-table 的 #batch 插槽，渲染「发证」「删除」两个 span（第 36–41 行）；分页每页条数可选 [10, 50, 100, 200]（第 95 行）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：6 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 6 条 xhy-api 后端接口契约（/admin/signUp/signInfo、/admin/signUp/deleteUser、/admin/signUp/batchDeleteUser、/admin/continueEducation/signUserList、/admin/continueEducation/exportSignUserList、/admin/continueEducation/batchCreateCert），均需经 Spring Security AuthenticationFilter + TokenAuthenticationManager 校验 Bearer Token；请求由全局 Axios 封装自动注入 shId（存在分会身份时再补 branchId）并附加 MD5 签名的 sign 与 signTimeStamp 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（init 内部另有 if (!this.educationId) return 守卫） → created 先解构 ({id: this.educationId, title: this.title} = this.$route.query)，随后调用 init()；init 首行 if (!this.educationId) return，有 id 时 await this.getSignUpDetail(this.educationId)，由它调用 getSignUpInfo({shId: this.$getShId(), subjectId, type: 5})（GET /admin/signUp/signInfo）取报名表单配置，把 res.data.formId 赋给 this.formId、res.data.id 赋给 this.suId。（覆盖 `callId`: column__continueEducationSignList__c001__getSignUpInfo）；结果：报名表单 formId 与报名设置 id（suId）就绪，answer-vis 的 :form-id 得以绑定；接口 errno !== 0 时仅 warning 提示，formId / suId 保持空串。 （证据：`src/views/column/continueEducation/continueEducationSignList.vue#L163-L166`, `src/views/column/continueEducation/continueEducationSignList.vue#L252-L270`）
2. **[created]** 条件：仅在 order 1 的 await getSignUpDetail 串行完成后（同一 created → init 调用栈内继续执行） → init() 继续执行 setMoreSearchList() 把 requestListMap 与 searchFields 置空，再在 this.$nextTick 中调用 requestListBySearch('created')；因 type === 'created' 直接调用 getList()，getList 首行 if (!this.educationId) return 守卫通过后以 getRequestListParams() 组装请求体（shId、educationId、page、size、keyword、固定 registrationStatus: 1，可选 sortField/sortType 与 moreSearchParams 展开），调用 continueEducationSignUserList（POST /admin/continueEducation/signUserList）。（覆盖 `callId`: column__continueEducationSignList__c003__continueEducationSignUserList）；结果：以 res.data.list 渲染 signList、res.data.total 渲染总数，并对每行 username 做 decodeURI 容错解码；成功后 $nextTick 调用 more-search 的 getSearchValNum() 刷新高级搜索命中数；errno !== 0 时 warning 且列表不更新。 （证据：`src/views/column/continueEducation/continueEducationSignList.vue#L252-L259`, `src/views/column/continueEducation/continueEducationSignList.vue#L240-L251`, `src/views/column/continueEducation/continueEducationSignList.vue#L219-L239`, `src/views/column/continueEducation/continueEducationSignList.vue#L295-L314`）

## 四、用户核心交互流

### 关键词搜索、高级搜索、排序与翻页（`flow_search_sort_and_page`）
- **触发入口**：`姓名、手机号、单位名 搜索框 / 高级搜索面板 / 表格列头排序 / 分页` / `@input="debouncedSearch"、@requestListBySearch="requestListBySearch"、@sort-change="sortChange"、@size-change="searchByKeyword"、@current-change="getList"`（`src/views/column/continueEducation/continueEducationSignList.vue#L9-L13`, `src/views/column/continueEducation/continueEducationSignList.vue#L33-L35`, `src/views/column/continueEducation/continueEducationSignList.vue#L92-L102`）
- **前置条件**：educationId 非空（getList 首行 if (!this.educationId) return）
  1. 条件：仅在关键词输入框内容变化且防抖到期时 → debouncedSearch（debounce 包装）调用 searchByKeyword：this.query.page = 1 后调用 getList()，getRequestListParams 中 keyword: this.query.keyword || '' 进入请求体。（`callId`: column__continueEducationSignList__c003__continueEducationSignUserList） → 结果：列表按姓名/手机号/单位名关键词过滤并回到第 1 页。 （`src/views/column/continueEducation/continueEducationSignList.vue#L9-L10`, `src/views/column/continueEducation/continueEducationSignList.vue#L179-L181`, `src/views/column/continueEducation/continueEducationSignList.vue#L248-L251`）
  2. 条件：仅在 more-search 组件抛出 requestListBySearch 事件时 → requestListBySearch(type) 先清空 this.moreSearchParams；type === 'created' 时直接 getList()，其余类型（确认/重置搜索条件）调用 searchByKeyword() 重置页码后重查；高级条件取自 $refs.moreSearch?.getRequestMoreParams(this.searchFields || []) 的 searchCondition 与 params。（`callId`: column__continueEducationSignList__c003__continueEducationSignUserList） → 结果：按高级搜索条件（更多字段）过滤列表，并把更多搜索参数展开进请求体。 （`src/views/column/continueEducation/continueEducationSignList.vue#L12-L13`, `src/views/column/continueEducation/continueEducationSignList.vue#L219-L247`）
  3. 条件：仅在点击可排序列头触发 sort-change 时 → sortChange({prop, order})：order 存在时按 order === 'ascending' ? 'asc' : 'desc' 写入 sortType、prop 写入 sortField，取消排序时两者都置空，随后 searchByKeyword()；getRequestListParams 中仅在 if (this.sortField) 成立时追加 sortField 与 sortType（缺省 desc）。（`callId`: column__continueEducationSignList__c003__continueEducationSignUserList） → 结果：列表按所选列升/降序重排并回到第 1 页；取消排序后不传排序参数，由后端默认按报名时间倒序。 （`src/views/column/continueEducation/continueEducationSignList.vue#L182-L191`, `src/views/column/continueEducation/continueEducationSignList.vue#L234-L237`, `src/views/column/continueEducation/continueEducationSignList.vue#L147`）
  4. 条件：仅在切换每页条数或点击分页页码时 → el-pagination 的 @size-change="searchByKeyword"（页码重置为 1）与 @current-change="getList"（直接按新页码重查）触发列表请求，每页条数可选 [10, 50, 100, 200]。（`callId`: column__continueEducationSignList__c003__continueEducationSignUserList） → 结果：按新页码/页容量加载报名数据，total 与分页器同步。 （`src/views/column/continueEducation/continueEducationSignList.vue#L92-L102`）

### 自定义报名列表显示列（`flow_custom_table_columns`）
- **触发入口**：`操作列头部的列配置按钮（custom-table-column）` / `@updateTableColumns="updateTableColumns"`（`src/views/column/continueEducation/continueEducationSignList.vue#L75-L82`）
  1. 条件：仅在 custom-table-column 抛出 updateTableColumns 事件时 → updateTableColumns(newTableColumns)：先清空 tableColumn，在 $nextTick 中按新列数组回填，并按白名单 ['tagName','checkTime','registrationTime','companyName','jobName','createTime'] 设置 item.sortable（命中为 'custom'，否则 false）。 → 结果：表格按新列配置重建（column.show 为假的列不渲染），只有白名单列可排序。 （`src/views/column/continueEducation/continueEducationSignList.vue#L204-L218`）

### 编辑报名人员的报名表单（`flow_edit_sign_form`）
- **触发入口**：`编辑` / `@click="signUpDetail(row)"`（`src/views/column/continueEducation/continueEducationSignList.vue#L84`）
- **前置条件**：formId 已由 /admin/signUp/signInfo 返回（为空时表单无字段可渲染）；answer-vis 常驻挂载（ref="answer"），其 @close 会回调 getList 刷新列表
  1. 条件：无条件 → this.$refs.answer.getList({userId: row.userId, recordId: row.id, formId: this.formId}) 调用共享表单组件 answer-vis 的 getList 打开报名表单编辑弹层；该组件固定 disabledFieldPropertys=['mobile'] 并以 updateSingleFieldAnsSignUp 作为单字段编辑接口。 → 结果：弹出该报名记录的报名表单，可逐字段编辑并保存；关闭后 answer-vis 的 close 事件触发 getList() 刷新列表。 （`src/views/column/continueEducation/continueEducationSignList.vue#L104`, `src/views/column/continueEducation/continueEducationSignList.vue#L116`, `src/views/column/continueEducation/continueEducationSignList.vue#L278-L280`）

### 将报名记录换人（`flow_replace_person`）
- **触发入口**：`换人` / `@click="replacePerson(row)"`（`src/views/column/continueEducation/continueEducationSignList.vue#L86`）
- **前置条件**：const su = row.suId || this.suId 非空（为空时仅 console.error('没有suId')，不打开弹窗）；answer-edit-vis 常驻挂载（ref="answerEdit"），其 @getList 会回调 getList 刷新
  1. 条件：仅在 su 有值时 → 先 this.$refs.answerEdit.openChangePersonnelModel() 打开换人选择弹窗，再 this.$refs.answerEdit.getList({suId: su, formId: this.formId, recordId: row.id}) 载入该报名记录的报名表单数据供替换人员填写。 → 结果：打开换人弹层并带入原报名表单；换人保存成功后触发 @getList 重新拉取报名列表。 （`src/views/column/continueEducation/continueEducationSignList.vue#L105`, `src/views/column/continueEducation/continueEducationSignList.vue#L281-L286`）

### 删除单条报名记录（`flow_delete_row`）
- **触发入口**：`删除（行内）` / `@click="deleteUser(row)" + v-perm="'trainingSignList.delete'"`（`src/views/column/continueEducation/continueEducationSignList.vue#L85`）
- **前置条件**：当前管理员具备 trainingSignList.delete 权限点，否则 v-perm 把按钮置为 display:none 隐藏（元素仍在 DOM，仍随表格渲染）；$confirm 二次确认：「您确定要删除这条记录吗？删除后关联数据会丢失且不可恢复，请谨慎操作！」
  1. 条件：仅在确认弹窗点击确定后 → 调用 deleteUser({signUserId: row.id})（POST /admin/signUp/deleteUser）；回调按 res.errno 选择 success / warning 提示 res.errmsg，errno === 0 时调用 getList() 刷新列表；取消时 catch(() => {}) 静默结束。（`callId`: column__continueEducationSignList__c002__deleteUser） → 结果：该报名记录被删除并刷新列表与总数。 （`src/views/column/continueEducation/continueEducationSignList.vue#L287-L294`）

### 批量删除勾选的报名记录（`flow_batch_delete`）
- **触发入口**：`删除（xhy-table 批量操作条）` / `@click="batchDeleteUserClick()"`（`src/views/column/continueEducation/continueEducationSignList.vue#L36-L41`）
- **前置条件**：至少勾选一行：this.selectedRowList 由 xhy-table 的 @select / @select-all 维护，为空时 warning「请先选择删除对象！」且不发包；$confirm('确定要删除已选择的报名对象吗？', '批量删除', {type:'warning'})
  1. 条件：仅在已勾选且确认后 → signUserIds = this.selectedRowList.map(item => item.id).join(',')，await batchDeleteUser({signUserIds})（POST /admin/signUp/batchDeleteUser）；该接口由 http.post 封装，业务 errno 非 0 时不会 reject，页面也未检查 res.errno，因此 Promise 一 resolve 就执行 message.success('删除成功！')（后端业务失败同样按成功提示）；随后若 this.query.page > 1 && this.signList.length === 1 则页码减 1，最后 getList() 重查。（`callId`: column__continueEducationSignList__c004__batchDeleteUser） → 结果：请求返回即提示「删除成功！」并刷新列表（不校验后端 errno，业务失败也按成功提示）；删光当前页且非第一页时自动回退一页；确认框取消或请求在网络层失败时页面自身不处理（拒绝由 Vue 全局 errorHandler / axios 拦截器接管，见 edgeCases）。 （`src/views/column/continueEducation/continueEducationSignList.vue#L315-L329`）

### 对勾选的报名人员批量发证（`flow_batch_award_selected`）
- **触发入口**：`发证（xhy-table 批量操作条）` / `@click="batchAwardUsers()"`（`src/views/column/continueEducation/continueEducationSignList.vue#L36-L41`）
- **前置条件**：至少勾选一行：selectedRowList 为空时 warning「请先选择发证对象！」且不进入发证流程
  1. 条件：仅在已勾选时 → batchAwardUsers() 把 signUserIds = selectedRowList.map(item => item.id).join(',') 后以带参方式调用 batchContinueEducationAward(signUserIds)。 → 结果：进入发证确认流程，发证范围限定为勾选的报名记录。 （`src/views/column/continueEducation/continueEducationSignList.vue#L330-L334`）
  2. 条件：仅在批量发证确认弹窗点击确定后 → params = {shId: this.$getShId(), educationId: this.educationId}，因 signUserIds 有值再 params.signUserIds = signUserIds；打开全屏 $loading('拼命生成中...') 后调用 continueEducationBatchCreateCert(params)（POST /admin/continueEducation/batchCreateCert）。（`callId`: column__continueEducationSignList__c006__continueEducationBatchCreateCert） → 结果：errno === 0 时以 $confirm 展示「已生成证书数量：${totalNum}」（dangerouslyUseHTMLString 且不显示取消按钮），errno !== 0 时只 warning；两个 errno 分支随后都会 loading.close() 并 getList() 刷新列表；若请求在网络层 reject，则走 .catch 只关闭 loading、不刷新列表。 （`src/views/column/continueEducation/continueEducationSignList.vue#L362-L398`）

### 对全部报名人员批量发证（`flow_batch_award_all`）
- **触发入口**：`更多操作 -> 批量发证` / `@command="handleCommand"（command = batchContinueEducationAward）`（`src/views/column/continueEducation/continueEducationSignList.vue#L15-L27`）
- **前置条件**：当前页有数据（下拉项 :disabled="!signList.length"）
  1. 条件：仅当下拉命令为 batchContinueEducationAward 时 → handleCommand 从 commands 映射取出 this.batchContinueEducationAward 并调用 commands[command]()——不带 signUserIds，因此发证范围是全部报名人员。 → 结果：进入「给全部报名人员发证」的确认流程，确认文案带「（给全部报名人员发证）」提示。 （`src/views/column/continueEducation/continueEducationSignList.vue#L170-L178`）
  2. 条件：仅在确认弹窗点击确定后 → params 只组装 {shId, educationId}（signUserIds 未传故不追加），打开 $loading('拼命生成中...') 后调用 continueEducationBatchCreateCert(params)。（`callId`: column__continueEducationSignList__c006__continueEducationBatchCreateCert） → 结果：后端为全部报名人员生成证书：errno === 0 时弹窗展示生成数量，errno !== 0 时仅 warning，两个 errno 分支都会关闭 loading 并刷新列表；网络层 reject 时只关闭 loading、不刷新列表。 （`src/views/column/continueEducation/continueEducationSignList.vue#L362-L398`）

### 导出当前搜索条件下的报名列表（`flow_export`）
- **触发入口**：`更多操作 -> 导出` / `@command="handleCommand"（command = exportSignUserList）`（`src/views/column/continueEducation/continueEducationSignList.vue#L15-L27`）
- **前置条件**：$confirm('您确定要导出当前搜索的报名列表吗?', '报名信息导出', {})
  1. 条件：仅在确认后 → 打开全屏 $loading('报名信息导出中……')，params = getRequestListParams() 再追加 columnIds = tableColumn.map(v => v.fieldId)、needAttachments = false、exportTitle = this.title || ''，随后 await continueEducationExportSignUserList(params)（POST /admin/continueEducation/exportSignUserList）。（`callId`: column__continueEducationSignList__c005__continueEducationExportSignUserList） → 结果：接口 errno !== 0 时 warning 提示 errmsg 且不跳转；finally 中统一关闭 loading。 （`src/views/column/continueEducation/continueEducationSignList.vue#L336-L351`, `src/views/column/continueEducation/continueEducationSignList.vue#L358-L360`）
  2. 条件：仅在导出接口 res.errno === 0 时 → this.$router.push({path: '/dashboard/exportTaskList', query: {}}) 跳转导出任务列表页查看异步导出进度。 → 结果：离开报名列表进入「导出任务列表」页，导出为后端异步任务。 （`src/views/column/continueEducation/continueEducationSignList.vue#L352-L355`）

### 查看该报名人员的考试成绩（`flow_go_exam_results`）
- **触发入口**：`得分（{{ scope.row.score }}）` / `@click="goExamResults(scope.row)"`（`src/views/column/continueEducation/continueEducationSignList.vue#L59-L63`）
- **前置条件**：column.prop === 'score'；scope.row.score != null && scope.row.score !== ''（否则该列渲染「—」，不可点击）
  1. 条件：无条件（前置渲染条件已通过） → 若 row.username 存在则先写入 window.username；再 this.$router.push({path: '/training/examResults', query: {eduId: this.educationId, type: 'educ', title: this.title || ''}})。 → 结果：跳转考试结果页查看该项目下该学员的考试结果。 （`src/views/column/continueEducation/continueEducationSignList.vue#L271-L277`）

### 点击姓名打开用户详情抽屉（`flow_open_user_drawer`）
- **触发入口**：`{{ scope.row.username || '' }}` / `@click="drawerOpen({type:'toUser',idObj:{userId: scope.row.userId}})"`（`src/views/column/continueEducation/continueEducationSignList.vue#L65-L69`）
- **前置条件**：column.prop === 'username' 才渲染该列；userId 非空：drawerOpen 首行 if (type === 'toUser' && isIdEmpty(idObj.userId)) return
  1. 条件：仅在 userId 非空时 → 全局混入 drawerOpen 在 this.$nextTick 中取 this.$refs.userDrawer 并调用其 openDrawer({userId})，打开用户详情抽屉（ref 未挂载时输出 console.warn 'The Drawer component is not yet mounted.'）。 → 结果：右侧弹出用户详情抽屉，展示该报名人员的基础资料。 （`src/views/column/continueEducation/continueEducationSignList.vue#L65-L69`, `src/views/column/continueEducation/continueEducationSignList.vue#L106`, `src/common/mixins/commonMixins.js#L37-L59`, `src/main.js#L63`）

### 返回继续教育项目列表（`flow_return_back`）
- **触发入口**：`返 回` / `@click="returnBack()"`（`src/views/column/continueEducation/continueEducationSignList.vue#L29`）
  1. 条件：无条件 → 调用混入方法 returnBack()：先 $closeTagView()——按当前 $route 在 Vuex tagsView.visitedViews 中匹配页签，commit SET_NEED_REFRESH 并 dispatch delVisitedViews 移除该页签；再 this.$router.go(-1) 回退上一页。 → 结果：当前页签被关闭并回退到来源页（正常链路为继续教育项目列表 /column/continueEducationList）。 （`src/common/mixin.js#L422-L426`, `src/common/index.js#L249-L260`, `src/main.js#L55`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `column__continueEducationSignList__c001__getSignUpInfo` | 初始化/加载 | `GET /admin/signUp/signInfo` | `c59c27c473fc752041f41ca333ad80fabbec137bed7f105ecbda9ba3afe53bd8` | - | `src/views/column/continueEducation/continueEducationSignList.vue#L261-L265` |
| `column__continueEducationSignList__c002__deleteUser` | 删除 | `POST /admin/signUp/deleteUser` | `b1cbc95ab41c68dee7fed54383ca3b503020e274b1b16bddc8a31128f7545316` | - | `src/views/column/continueEducation/continueEducationSignList.vue#L289` |
| `column__continueEducationSignList__c003__continueEducationSignUserList` | 初始化/加载 | `POST /admin/continueEducation/signUserList` | `510da56bf2fd34f5a171636fd9e635153a830c27c32af780abb2e2b2f84e071a` | if (!this.educationId) return | `src/views/column/continueEducation/continueEducationSignList.vue#L298` |
| `column__continueEducationSignList__c004__batchDeleteUser` | 删除 | `POST /admin/signUp/batchDeleteUser` | `6163764df573b19ab0932180bacfaba19ede60e47edd524dcc8d3431afa4019a` | if (!this.selectedRowList.length) return this.$message.warning('请先选择删除对象！') | `src/views/column/continueEducation/continueEducationSignList.vue#L325` |
| `column__continueEducationSignList__c005__continueEducationExportSignUserList` | exportSignUserList | `POST /admin/continueEducation/exportSignUserList` | `bde69cb4fe86042188f5cf369368deec5d3f0799ba952bcf235a8bc90d07431c` | - | `src/views/column/continueEducation/continueEducationSignList.vue#L350` |
| `column__continueEducationSignList__c006__continueEducationBatchCreateCert` | batchContinueEducationAward | `POST /admin/continueEducation/batchCreateCert` | `b00e602d397a426929a67fe70d5f0333a5720c76b916f6e0c69346c08b882861` | - | `src/views/column/continueEducation/continueEducationSignList.vue#L379` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `column__continueEducationSignList__c001__getSignUpInfo` | `data.formId` | `formId` | 是 | - | `src/views/column/continueEducation/continueEducationSignList.vue#L268` |
| `column__continueEducationSignList__c001__getSignUpInfo` | `data.id` | `id` | 是 | - | `src/views/column/continueEducation/continueEducationSignList.vue#L269` |
| `column__continueEducationSignList__c003__continueEducationSignUserList` | `data.list` | `list` | 是 | - | `src/views/column/continueEducation/continueEducationSignList.vue#L302` |
| `column__continueEducationSignList__c003__continueEducationSignUserList` | `data.total` | `total` | 是 | - | `src/views/column/continueEducation/continueEducationSignList.vue#L309` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__util__moreSearch`（`src/components/util/moreSearch.vue`，确定性：`conditional`）
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
  - `comp__components__xhyTable__fieldTableColumn`（`src/components/xhyTable/fieldTableColumn.vue`，确定性：`conditional`）
  - `comp__components__table__CustomTableColumn`（`src/components/table/CustomTableColumn.vue`，确定性：`confirmed`）
  - `comp__components__xhyForm__answerVis`（`src/components/xhyForm/answerVis.vue`，确定性：`conditional`）
  - `comp__components__xhyForm__answerEditVis`（`src/components/xhyForm/answerEditVis.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `training__examResults`（参数：eduId, type, title，`src/views/column/continueEducation/continueEducationSignList.vue#L273-L276`）
  - `push` → `constant__dashboard__exportTaskList`（参数：无，`src/views/column/continueEducation/continueEducationSignList.vue#L352-L355`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__util__moreSearch`：页头挂载高级搜索组件 more-search（:list-type="1" :sub-type="20"），通过 :searchFields / :fieldIds="tableColumn" / :requestListMap 联动，并向父组件抛出 requestListBySearch；列表刷新后父组件反向调用其 getSearchValNum() 刷新命中数。（`src/views/column/continueEducation/continueEducationSignList.vue#L12-L13`, `src/views/column/continueEducation/continueEducationSignList.vue#L310-L312`）
- **[shared_component_open]** `comp__components__xhyTable__xhyTable`：报名列表主体由 xhy-table 承载：:data="signList"、:row-key、v-loading，行选择事件 @select/@select-all 维护 selectedRowList，#batch 插槽提供批量「发证」「删除」操作条。（`src/views/column/continueEducation/continueEducationSignList.vue#L33-L90`, `src/views/column/continueEducation/continueEducationSignList.vue#L315-L320`）
- **[shared_component_open]** `comp__components__table__CustomTableColumn`：操作列表头的 custom-table-column 提供列自定义（:list-type="1" :sub-type="20" :subject-id="educationId" :sign-up-type="5"），列配置变化经 updateTableColumns 回写到 tableColumn。（`src/views/column/continueEducation/continueEducationSignList.vue#L75-L82`, `src/views/column/continueEducation/continueEducationSignList.vue#L204-L218`）
- **[shared_component_open]** `comp__components__xhyTable__fieldTableColumn`：非 score / username 的扩展字段列统一由 field-table-column 按列配置与行数据渲染（:column="column" :row="scope.row"）。（`src/views/column/continueEducation/continueEducationSignList.vue#L70`）
- **[shared_component_open]** `comp__components__xhyForm__answerVis`：报名表单查看/编辑弹层 answer-vis（:form-id="formId" edit-form，:disabledFieldPropertys="['mobile']"，:editFieldApi="updateSingleFieldAnsSignUp"），行内「编辑」通过 $refs.answer.getList 打开，@close 回调刷新列表。（`src/views/column/continueEducation/continueEducationSignList.vue#L104`, `src/views/column/continueEducation/continueEducationSignList.vue#L278-L280`）
- **[shared_component_open]** `comp__components__xhyForm__answerEditVis`：换人弹层 answer-edit-vis，行内「换人」调用其 openChangePersonnelModel() 与 getList({suId, formId, recordId})，@getList 回调刷新报名列表。（`src/views/column/continueEducation/continueEducationSignList.vue#L105`, `src/views/column/continueEducation/continueEducationSignList.vue#L281-L286`）
- **[shared_component_open]** `comp__components__xhyDrawer__userDrawer`：页面挂载 user-drawer（ref="userDrawer"），点击姓名列经全局混入 drawerOpen 打开用户详情抽屉。（`src/views/column/continueEducation/continueEducationSignList.vue#L106`, `src/common/mixins/commonMixins.js#L43-L58`）
- **[route_navigation]** `training__examResults`：点击得分列（score 非空）调用 goExamResults 跳转 /training/examResults，携带 eduId=educationId、type=educ、title。（`src/views/column/continueEducation/continueEducationSignList.vue#L60`, `src/views/column/continueEducation/continueEducationSignList.vue#L271-L277`）
- **[route_navigation]** `constant__dashboard__exportTaskList`：导出接口成功后 $router.push('/dashboard/exportTaskList') 跳转导出任务列表页跟踪异步导出结果。（`src/views/column/continueEducation/continueEducationSignList.vue#L350-L355`）
- **[vuex_write]** `Vuex:tagsView`：「返 回」经 returnBack → $closeTagView：commit SET_NEED_REFRESH 为 true 并 dispatch delVisitedViews 把当前页签从 tagsView.visitedViews 中移除，然后 $router.go(-1) 回退。（`src/common/mixin.js#L422-L426`, `src/common/index.js#L250-L259`）
- **[other]** `window.username`：goExamResults 在跳转前把当前行 username 写入全局 window.username，供考试结果页复用。（`src/views/column/continueEducation/continueEducationSignList.vue#L272`）

- **边界/异常**：URL 缺少 query.id（直接打开 /column/continueEducationSignList） → educationId 为空，init 首行 if (!this.educationId) return，既不请求 /admin/signUp/signInfo，getList 也因 if (!this.educationId) return 不发包，页面呈现空标题与空表格。（`src/views/column/continueEducation/continueEducationSignList.vue#L163-L166`, `src/views/column/continueEducation/continueEducationSignList.vue#L252-L253`, `src/views/column/continueEducation/continueEducationSignList.vue#L296`）
- **边界/异常**：/admin/signUp/signInfo 在网络层失败（Promise reject） → init 中的 await this.getSignUpDetail(...) 抛出后直接中断：setMoreSearchList() 与 $nextTick 里的 requestListBySearch('created') 都不会执行，首次列表请求（/admin/continueEducation/signUserList）根本不会发起；created 未捕获该 rejection。（`src/views/column/continueEducation/continueEducationSignList.vue#L252-L259`, `src/views/column/continueEducation/continueEducationSignList.vue#L260-L266`）
- **边界/异常**：/admin/signUp/signInfo 返回 errno !== 0 → getSignUpDetail warning 提示 errmsg 后 return，formId 与 suId 保持空串，answer-vis 的 :form-id 为空、换人也拿不到 suId，报名表单相关操作不可用。（`src/views/column/continueEducation/continueEducationSignList.vue#L266-L269`）
- **边界/异常**：/admin/continueEducation/signUserList 返回 errno !== 0 → getList 关闭 loading 后 warning 提示 errmsg 并 return，signList 与 total 保留上一次结果。（`src/views/column/continueEducation/continueEducationSignList.vue#L298-L301`）
- **边界/异常**：列表请求抛异常 → catch 分支只把 loading 复位为 false，不覆盖列表数据，错误提示交由全局 Axios 响应拦截器处理。（`src/views/column/continueEducation/continueEducationSignList.vue#L313`）
- **边界/异常**：批量删除时未勾选任何行 → if (!this.selectedRowList.length) return this.$message.warning('请先选择删除对象！')，不弹确认框也不发请求。（`src/views/column/continueEducation/continueEducationSignList.vue#L322`）
- **边界/异常**：批量发证时未勾选任何行 → batchAwardUsers 首行 if (!this.selectedRowList.length) return this.$message.warning('请先选择发证对象！')，不进入发证流程。（`src/views/column/continueEducation/continueEducationSignList.vue#L331`）
- **边界/异常**：/admin/signUp/batchDeleteUser 返回业务失败（errno !== 0，但 HTTP 请求成功） → http.post 只在网络层失败时 reject，batchDeleteUserClick 也未检查 res.errno：仍提示「删除成功！」、按剩余条数回退页码并 getList() 重查，界面提示与后端真实结果不一致。（`src/views/column/continueEducation/continueEducationSignList.vue#L323-L328`）
- **边界/异常**：批量删除的确认框被取消，或 /admin/signUp/batchDeleteUser 在网络层失败（Promise reject） → 确认框被取消时 $confirm 以 'cancel'/'close' reject；batchDeleteUserClick 是 async 且由 @click 内联语句调用，其返回的 Promise 被 Vue 2.6 事件错误包装接管并交给全局 errorHandler，watchError 对 info 含 Promise/async 且 error 为 cancel/close 的拒绝直接静默 return（不提示、不刷新）；若 /admin/signUp/batchDeleteUser 在网络层失败，axios 拦截器先弹「后台不能连接，请检查网络或联系协会易系统管理员」再 reject，该 rejection 同样进入 Vue errorHandler 并被 watchError 交给 handlerErr 记录/上报，其后的 message.success、页码回退与 getList 都不执行。（`src/views/column/continueEducation/continueEducationSignList.vue#L321-L326`, `src/plugins/axios.js#L177-L194`, `src/watchError.js#L21-L36`, `src/main.js#L75`）
- **边界/异常**：单条删除 /admin/signUp/deleteUser 在网络层失败（Promise reject） → deleteUser(...).then(...) 没有被 return，外层 .catch(() => {}) 只吞掉 $confirm 的取消；请求失败时回调不执行，页面不提示也不刷新列表，控制台出现未处理的 Promise rejection（网络错误提示由 axios 拦截器统一弹出）。（`src/views/column/continueEducation/continueEducationSignList.vue#L287-L294`）
- **边界/异常**：换人时 row.suId 与 this.suId 均为空 → const su = row.suId || this.suId 为假值，仅 console.error('没有suId') 后 return，不打开换人弹层。（`src/views/column/continueEducation/continueEducationSignList.vue#L282-L283`）
- **边界/异常**：导出确认弹窗被取消或导出接口抛异常 → 进入 catch 记录 console.error(e)，finally 关闭 loading，停留在当前页（不跳转导出任务列表）。（`src/views/column/continueEducation/continueEducationSignList.vue#L356-L360`）
- **边界/异常**：批量发证接口返回 errno !== 0 → 仅 this.$message.warning(res.errmsg)，不弹出生成结果确认框；errno 成功/失败两个分支都会 loading.close() 并 getList() 刷新列表（网络异常分支只关 loading、不刷新，见后面「批量发证接口在网络层失败」一条）。（`src/views/column/continueEducation/continueEducationSignList.vue#L379-L397`）
- **边界/异常**：批量发证接口 /admin/continueEducation/batchCreateCert 在网络层失败（Promise reject） → .catch 分支只执行 loading.close()：不调用 getList() 刷新列表，也没有页面级错误提示（axios 拦截器统一提示「后台不能连接…」），成功态的生成结果 $confirm 不会出现。（`src/views/column/continueEducation/continueEducationSignList.vue#L379-L397`）
- **边界/异常**：批量删除后当前页只剩最后一条且页码大于 1 → if (this.query.page > 1 && this.signList.length === 1) this.query.page -= 1 先把页码回退一页，再 getList() 拉取上一页数据。（`src/views/column/continueEducation/continueEducationSignList.vue#L327-L328`）
- **边界/异常**：取消排序（sort-change 的 order 为空） → sortField 与 sortType 同时置空，getRequestListParams 不再追加 sortField/sortType，后端按默认（报名时间倒序）返回。（`src/views/column/continueEducation/continueEducationSignList.vue#L182-L191`, `src/views/column/continueEducation/continueEducationSignList.vue#L234-L237`）
- **边界/异常**：后端返回的 username 不是 URI 编码字符串 → decodeURI 抛错被 try/catch 静默忽略（注释「非编码」），列表仍以原值渲染，不中断列表加载。（`src/views/column/continueEducation/continueEducationSignList.vue#L303-L307`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：高级搜索组件 more-search 自身包含 8 个内部接口调用（getPhoneArea、regionList、searchAbleFields、classificationList、getDataList、branchList、previewStatFields 等）以及 getRequestMoreParams / getSearchValNum 的内部逻辑，均由组件自身生命周期与交互发起，未展开在本页切片内。（`src/views/column/continueEducation/continueEducationSignList.vue#L12-L13`, `src/views/column/continueEducation/continueEducationSignList.vue#L219-L224`）
- **[conditional_shared_component]**（`refId=None`）：报名表单弹层 answer-vis（内部含 updateSingleFieldAns、savePageAnswers 等接口）与换人弹层 answer-edit-vis（openChangePersonnelModel / getList）的表单渲染、字段保存与人员选择逻辑封装在组件内部，本页仅通过 $refs 调用其公开方法。（`src/views/column/continueEducation/continueEducationSignList.vue#L104-L105`, `src/views/column/continueEducation/continueEducationSignList.vue#L278-L286`）
- **[conditional_shared_component]**（`refId=None`）：xhy-table 的批量条显示时机（#batch 插槽在勾选后出现）与 field-table-column 各字段类型的渲染分支封装在组件内部，未在本页切片展开；排序列头的 column.order 由本页 getRowClass 通过 :header-cell-style 逐列回写（第 192–199 行），属于本页逻辑而非组件内部。（`src/views/column/continueEducation/continueEducationSignList.vue#L33-L41`, `src/views/column/continueEducation/continueEducationSignList.vue#L70`, `src/views/column/continueEducation/continueEducationSignList.vue#L192-L199`）
- **[other]**（`refId=None`）：用户抽屉 user-drawer 由全局 Vue.mixin(commonMixins) 的 drawerOpen（src/main.js 第 63 行注册）打开，抽屉内容与其内部接口不属于本页组件，未在本页切片展开。（`src/common/mixins/commonMixins.js#L37-L59`, `src/main.js#L63`, `src/views/column/continueEducation/continueEducationSignList.vue#L106`）
