# `/training/examSignList` — 在线培训 > 考试报名列表

- **`pageId`**：`training__examSignList` · **菜单域**：`training` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/onlineTraining/exam/examSignList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3088-L3095`

## 一、页面概览

「考试报名列表」页（/training/examSignList，左侧导航「在线培训 -> 考试报名列表」）是某场考试的报名人员清单：顶部显示「当前考试: {{ title }}」，挂载高级搜索组件 more-search 与报名组件 for-sign-up，主体为按动态列渲染的报名表与行内「编辑 / 删除 / 换人」。左侧菜单显隐由 permission.js 依据后端返回的 res.path 重算 meta.hidden 决定；路由准入只校验登录态，本路由不在 whiteList、也没有 meta.adminPerm，因此不按后端菜单路径拦截 URL 直达。首屏在 created 中解析 $route.query 的 id / title 后进入 init：先 await GET /admin/signUp/signInfo 取得 formId 与报名主键 suId，随后才在 $nextTick 回调里发起 POST /admin/examination/examinationUsers 拉列表，两者是串行依赖。主要操作集中在「更多操作」下拉（批量发证 POST /admin/examination/batchCreateCert、报名配置跳 /activitySet/signUpSet、报名修改日志跳 /activitySet/signUpModifyLogList、导出 POST /admin/examination/exportUsers 成功后跳 /dashboard/exportTaskList）与行内「删除」POST /admin/signUp/deleteUser，5 条后端接口均由 Spring Security AuthenticationFilter + TokenAuthenticationManager 校验 Bearer Token。

## 二、四层权限与入口约束

- **访问入口**：从左侧导航「在线培训 -> 考试报名列表」进入 /training/examSignList；业务上多由考试管理列表跳转带入 query.id（考试 ID）与 query.title（考试名称），页面据此锁定要展示的考试报名数据，无 id 时列表不会加载。
- **URL 参数**：id=考试（examination）ID：created 中 this.examinationId = id || ''，同时作为 for-sign-up 的 prop-subject-id、列表与导出请求的 examinationId，以及「报名配置」跳转的 query.id；title=考试名称：直接赋给 this.title，渲染在顶部「当前考试: {{ title }}」，并作为「报名配置」跳转 /activitySet/signUpSet 的 query.title（缺失时兜底为空串）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/training/examSignList`） · 静态隐藏：`False`
- 路由静态未声明隐藏（staticHidden: false），未配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内
- 左侧菜单显隐由 permission.js 第 31–53 行的 getAddRoute 在 ChamberDetail 返回后重算：本路由非 adminPerm 路由，执行 child.meta.hidden = !checkPathExistence(role, route[i].path, path)，即后端 res.path 返回 /training/examSignList 时左侧菜单显示、未返回时隐藏
- 该层只决定左侧导航是否出现，不参与路由注册与 URL 直达拦截

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 免登录白名单内（isWhiteList: false），进入前须通过登录态校验：permission.js 第 160–168 行在缺 shId / adminId / Authorization 时重定向 /login
- 登录后动态路由全量 addRoutes 注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截 URL 直达；本路由无 meta.adminPerm、无 proRouter 物理裁剪，后端菜单路径不参与直达拦截

### 2.3 页内控件门控（`uiElementGuards`）
- 「更多操作」下拉中的「批量发证」项带 :disabled="!signList.length"：列表为空时置灰不可点
- 行内「删除」按钮带 v-perm="'examSignList.delete'"：当前协会按钮权限列表 chamberInfo.buttonPermission 不含该权限码时，指令在 bind 阶段把元素 display 置 none（隐藏而非移除）
- 行内「编辑」「换人」无可见性条件，始终渲染；表格为 highlight-current-row + stripe，列头排序由 @sort-change 驱动
- 动态列按 el-table-column v-if="column.show" 渲染，列宽取 column.width || 100，是否可排序由 updateTableColumns 重写后的 column.sortable 决定

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 5 条 xhy-api 后端接口契约（/admin/examination/exportUsers、/admin/signUp/signInfo、/admin/signUp/deleteUser、/admin/examination/examinationUsers、/admin/examination/batchCreateCert），均由 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 另自动注入 shId / branchId 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 中解构 let {id, title} = this.$route.query，把 this.examinationId 置为 id || ''、this.title 置为 title，然后调用 this.init()。；结果：确定本页要展示的考试 ID 与标题；query 缺失 id 时 examinationId 为空串，后续 init 直接早退、不发任何请求。 （证据：`src/views/onlineTraining/exam/examSignList.vue#L175-L180`, `src/views/onlineTraining/exam/examSignList.vue#L149-L173`）
2. **[created]** 条件：仅在 this.examinationId 非空时（init 首行 if (!this.examinationId) return），且 await 串行等待本步返回后才继续 → init() 调用 await this.getSignUpDetail(this.examinationId)，后者执行 GET /admin/signUp/signInfo，参数 { shId: this.$getShId(), subjectId: examinationId, type: 3 }；errno !== 0 时 this.$message.warning(res.errmsg) 并中断赋值，errno === 0 时把 res.data.formId 写入 this.formId、res.data.id 写入 this.suId。（覆盖 `callId`: training__examSignList__c002__getSignUpInfo）；结果：取得该考试的报名表单 ID（用于 answer-vis 编辑报名表单）与报名主键 suId（用于「报名修改日志」跳转）。errno !== 0 时只提示 errmsg、formId/suId 保持空值，但 await 仍会结束、init 继续执行下一步的列表请求；若该请求在网络层 reject，则 init 在 await 处中断，setMoreSearchList 与列表请求都不会执行、首屏表格保持空列表（created 调用 this.init() 未捕获该 rejection，全局 Axios 拦截器会弹网络错误提示）。 （证据：`src/views/onlineTraining/exam/examSignList.vue#L342-L344`, `src/views/onlineTraining/exam/examSignList.vue#L297-L307`）
3. **[created]** 条件：仅在 this.examinationId 非空时（承接上一步 await 完成之后） → init() 继续执行 this.setMoreSearchList()（清空 requestListMap 与 searchFields），随后在 this.$nextTick 回调中调用 this.requestListBySearch('created')，该分支直接 this.getList() 并 return；getList 先以 getRequestListParams() 汇总 { examinationId, ...query(page/size/keyword), ...moreSearchParams }（仅 this.sortField 非空时才补 sortField / sortType），再 POST /admin/examination/examinationUsers。（覆盖 `callId`: training__examSignList__c004__examinationUsers）；结果：errno !== 0 时提示 errmsg；成功时把 res.data.list 写入 signList、res.data.total 写入 total，并在下一帧调用 $refs.moreSearch.getSearchValNum() 刷新高级搜索已选条件数。 （证据：`src/views/onlineTraining/exam/examSignList.vue#L345-L348`, `src/views/onlineTraining/exam/examSignList.vue#L333-L340`, `src/views/onlineTraining/exam/examSignList.vue#L371-L383`, `src/views/onlineTraining/exam/examSignList.vue#L352-L369`）

## 四、用户核心交互流

### 按姓名或单位关键字搜索报名人员（`flow_search_keyword`）
- **触发入口**：`姓名,单位搜索 输入框（clearable，宽 200px）` / `@input="_search"`（`src/views/onlineTraining/exam/examSignList.vue#L7-L8`）
- **前置条件**：examinationId 非空（getList 首行 if (!this.examinationId) return）；无防抖：每次输入都会立即触发 _search
  1. 条件：无条件 → _search() 先把 this.query.page 重置为 1，再调用 getList() 携带 query.keyword 重新请求 POST /admin/examination/examinationUsers。（`callId`: training__examSignList__c004__examinationUsers） → 结果：列表与 total 按关键字过滤后的结果刷新，回到第 1 页。 （`src/views/onlineTraining/exam/examSignList.vue#L385-L388`, `src/views/onlineTraining/exam/examSignList.vue#L371-L374`）

### 服务端排序与翻页/切换每页条数（`flow_sort_and_pagination`）
- **触发入口**：`报名时间（createTime）/ 抽签号（drawNo）列头排序箭头；底部分页器` / `@sort-change="sortChange"；@size-change="_search" / @current-change="getList"`（`src/views/onlineTraining/exam/examSignList.vue#L39-L40`, `src/views/onlineTraining/exam/examSignList.vue#L81-L91`）
- **前置条件**：只有 createTime 与 drawNo 两列保持 sortable='custom'（updateTableColumns 对其它列强制写 false）；点表头排序后回到第 1 页重新全量查询
  1. 条件：仅在 order 非空时记录排序字段，否则清空排序后仍重新查询 → sortChange({prop, order})：order 为真时 this.sortField = prop、this.sortType = order === 'ascending' ? 'asc' : 'desc'；order 为空时把 sortField / sortType 都置空；随后调用 this._search() 回到第 1 页并 getList（getRequestListParams 中仅当 this.sortField 为真才追加 sortField 与 sortType || 'desc'）。（`callId`: training__examSignList__c004__examinationUsers） → 结果：按 createTime 或 drawNo 全量排序后刷新列表，表头渲染时 :header-cell-style 回调 getRowClass 按 sortField / sortType 回写 column.order，使排序箭头保持在当前列上。 （`src/views/onlineTraining/exam/examSignList.vue#L201-L210`, `src/views/onlineTraining/exam/examSignList.vue#L213-L220`, `src/views/onlineTraining/exam/examSignList.vue#L364-L367`）
  2. 条件：无条件 → 翻页触发 @current-change="getList"（直接带新 query.page 查询）；改动每页条数触发 @size-change="_search"（先 page = 1 再查询）。分页参数 :page-size.sync="query.size"、:total="total"，可选条数来自全局 mixin 的 pageSizeArrayMixin = [10, 20, 50, 100]。（`callId`: training__examSignList__c004__examinationUsers） → 结果：按新的页码/每页条数重新请求列表，序号列按 (query.page - 1) * query.size + scope.$index + 1 连续编号。 （`src/views/onlineTraining/exam/examSignList.vue#L81-L91`, `src/views/onlineTraining/exam/examSignList.vue#L41-L45`, `src/common/mixins/commonMixins.js#L9`, `src/main.js#L63`）

### 批量发证（为考试报名人员生成证书）（`flow_batch_train_award`）
- **触发入口**：`更多操作 -> 批量发证` / `@command="handleCommand"（command="batchTrainAward"）`（`src/views/onlineTraining/exam/examSignList.vue#L16-L23`, `src/views/onlineTraining/exam/examSignList.vue#L228-L238`）
- **前置条件**：下拉项 :disabled="!signList.length" —— 列表为空时该项置灰不可点；二次确认：$confirm('确定要批量发证吗？', '批量发证', {type: 'warning'})，点取消走 catch 直接 return
  1. 条件：无条件（确认后才继续） → handleCommand 以命令表 commands[command]() 派发到 batchTrainAward：先 await $confirm，再组 params = { shId: this.$getShId(), examinationId: this.examinationId }，打开 lock 全屏 $loading('拼命生成中...')，然后 POST /admin/examination/batchCreateCert。（`callId`: training__examSignList__c005__trainBatchCreateCertInExam） → 结果：errno !== 0 时 $message.warning(errmsg)；errno === 0 时从 res.data.totalNum 取值并用 dangerouslyUseHTMLString 的 $confirm（showCancelButton: false）弹「已生成证书数量：N」；无论结果都执行 loading.close() 与 this.getList() 刷新列表。 （`src/views/onlineTraining/exam/examSignList.vue#L390-L421`）

### 导出考试报名名单并跳转导出任务列表（`flow_export_users`）
- **触发入口**：`更多操作 -> 导出` / `@command="handleCommand"（command="exportUser"）`（`src/views/onlineTraining/exam/examSignList.vue#L30-L32`）
- **前置条件**：二次确认 $confirm('您确定要导出吗？', '提示', {type: 'warning'})，取消/关闭在 catch 中被识别为 'cancel' / 'close' 且不报错；至少保留一个可见列：columnIds 取 this.tableColumn.filter(column => column.show).map(column => column.fieldId)，为空时提示「请至少保留一列再导出」并 return
  1. 条件：无条件（确认后） → exportUser 以 getRequestListParams() 复用列表筛选参数，追加 params.columnIds，然后 await POST /admin/examination/exportUsers。（`callId`: training__examSignList__c001__examExportUsers） → 结果：errno !== 0 时 $message.warning(res.errmsg) 并结束；errno === 0 时进入下一步跳转。 （`src/views/onlineTraining/exam/examSignList.vue#L261-L272`, `src/views/onlineTraining/exam/examSignList.vue#L352-L369`）
  2. 条件：仅在导出接口返回 errno === 0 时 → this.$router.push({ path: '/dashboard/exportTaskList', query: {} }) 跳转到导出任务列表查看进度。 → 结果：离开报名列表进入导出任务列表页。 （`src/views/onlineTraining/exam/examSignList.vue#L273-L276`）

### 进入该考试的报名配置页（`flow_go_sign_set`）
- **触发入口**：`更多操作 -> 报名配置` / `@command="handleCommand"（command="goSetSign"）`（`src/views/onlineTraining/exam/examSignList.vue#L24-L26`）
- **前置条件**：goSetSign 首行 if (!this.examinationId) return —— 没有考试 ID 时点击无任何反应
  1. 条件：仅在 this.examinationId 非空时 → this.$router.push({ path: '/activitySet/signUpSet', query: { id: this.examinationId, title: this.title || '', type: 3, setType: 2 } })，把报名类型固定为 3（考试）、配置类型为 2。 → 结果：跳转到活动报名配置页并在该页编辑这场考试的报名表单与收费设置。 （`src/views/onlineTraining/exam/examSignList.vue#L282-L295`）

### 查看报名修改日志（`flow_go_modify_log`）
- **触发入口**：`更多操作 -> 报名修改日志` / `@command="handleCommand"（command="goModifyLog"）`（`src/views/onlineTraining/exam/examSignList.vue#L27-L29`）
- **前置条件**：无前置判断：suId 来自首屏 GET /admin/signUp/signInfo 的 data.id；未取到时 query.suId 是 data 里的初始空串（首屏未请求）或 undefined（接口返回 data 缺 id），仍会跳转
  1. 条件：无条件 → this.$router.push({ path: '/activitySet/signUpModifyLogList', query: { suId: this.suId } })，把报名主键作为 suId 传给修改日志页。 → 结果：跳转到报名修改日志列表页，按该 suId 查看报名字段变更记录。 （`src/views/onlineTraining/exam/examSignList.vue#L246-L253`, `src/views/onlineTraining/exam/examSignList.vue#L305-L306`）

### 编辑某条报名记录的表单答案（`flow_edit_sign`）
- **触发入口**：`行内「编辑」` / `@click="signUpDetail(row)"`（`src/views/onlineTraining/exam/examSignList.vue#L74`）
- **前置条件**：answer-vis 组件常驻挂载（:form-id="formId"、edit-form、:disabledFieldPropertys="['mobile']"、:editFieldApi="updateSingleFieldAnsSignUp"）；formId 来自首屏 /admin/signUp/signInfo
  1. 条件：无条件 → signUpDetail(row) 调用 this.$refs.answer.getList({ userId: row.userId, formId: this.formId, recordId: row.id })，由共享组件 answer-vis 打开该报名的表单答案编辑弹窗（mobile 字段被禁用编辑，单字段保存走 updateSingleFieldAnsSignUp）。 → 结果：弹出报名表单答案编辑界面；组件内 @close="getList" 关闭后重新拉取列表。 （`src/views/onlineTraining/exam/examSignList.vue#L309-L311`, `src/views/onlineTraining/exam/examSignList.vue#L95`）

### 把报名人换成另一位人员（`flow_replace_person`）
- **触发入口**：`行内「换人」` / `@click="replacePerson(row)"`（`src/views/onlineTraining/exam/examSignList.vue#L76`）
- **前置条件**：answer-edit-vis 组件常驻挂载（ref="answerEdit"、@getList="getList"）
  1. 条件：无条件 → replacePerson(row) 先 this.$refs.answerEdit.openChangePersonnelModel() 把组件 api 切到 changeSignUser 并设置「更换报名人员」弹窗配置，再 this.$refs.answerEdit.getList({ suId: row.suId, formId: this.formId, recordId: row.id }) 载入该报名记录的表单答案；弹窗 visible 由 getList 内的 answerVis = true 打开。 → 结果：打开换人弹窗并回填待替换报名的答案；组件在保存请求 resolve 后（不校验 errno 成功与否）都会 emit getList 触发本页列表刷新，请求层 reject 被组件内 .catch 吞掉、不 emit。 （`src/views/onlineTraining/exam/examSignList.vue#L240-L244`, `src/views/onlineTraining/exam/examSignList.vue#L97`）

### 删除单条考试报名记录（`flow_delete_sign`）
- **触发入口**：`行内「删除」` / `@click="deleteUser(row)"（v-perm="'examSignList.delete'"）`（`src/views/onlineTraining/exam/examSignList.vue#L75`）
- **前置条件**：当前管理员/协会的按钮权限含 'examSignList.delete'，否则 v-perm 在 bind 阶段把按钮 display 置 none；二次确认 $confirm('您确定要删除这条记录吗？删除后关联数据会丢失且不可恢复，请谨慎操作！', '提示', {type: 'warning'})，取消走 .catch(()=>{}) 静默
  1. 条件：无条件（确认后） → deleteUser(row) 组 param = { signUserId: row.id }，以表单编码 POST /admin/signUp/deleteUser。（`callId`: training__examSignList__c003__deleteUser） → 结果：按 res.errno === 0 选择 success/warning 提示 res.errmsg；errno === 0 时调用 this.getList() 刷新列表。 （`src/views/onlineTraining/exam/examSignList.vue#L313-L326`）

### 用共享报名组件新增一条报名（`flow_add_sign_up`）
- **触发入口**：`for-sign-up 报名组件（:prop-subject-id="examinationId"、:prop-subject-type="3"）` / `@addSignUpCallBack="getList"`（`src/views/onlineTraining/exam/examSignList.vue#L14`）
- **前置条件**：examinationId 非空，组件以 subjectId=考试 ID、subjectType=3 发起报名；新增成功后父级回调 getList 刷新，而 getList 首行 if (!this.examinationId) return 仍生效
  1. 条件：无条件 → 在 for-sign-up 组件内完成报名提交后，组件 emit addSignUpCallBack，本页处理器直接调用 getList() 重新请求 POST /admin/examination/examinationUsers。（`callId`: training__examSignList__c004__examinationUsers） → 结果：新报名记录出现在列表中；组件内部的组队/费用/表单校验等 13 个接口调用点不在本页契约内。 （`src/views/onlineTraining/exam/examSignList.vue#L14`, `src/views/onlineTraining/exam/examSignList.vue#L371-L374`）

### 使用高级搜索条件过滤列表（`flow_more_search`）
- **触发入口**：`more-search 组件（:list-type="columnConfig.listType"、:sub-type="columnConfig.subType"、:fieldIds="tableColumn"）` / `@requestListBySearch="requestListBySearch"`（`src/views/onlineTraining/exam/examSignList.vue#L10-L12`）
- **前置条件**：listType=1、subType=22、signUpType=3（EXAM_SIGN_COLUMN_CONFIG）；列表返回后才会调用 $refs.moreSearch.getSearchValNum() 刷新已选条件数
  1. 条件：type === 'created' 时走 getList() 直接返回，其余情况走 _search() → requestListBySearch(type) 先清空 this.moreSearchParams，再由 getRequestListParams() 调 $refs.moreSearch?.getRequestMoreParams(searchFields) 取 searchCondition 与动态 params 合并进请求参数。（`callId`: training__examSignList__c004__examinationUsers） → 结果：按高级搜索条件 + 关键字组合查询，列表刷新后在 $nextTick 中回调 getSearchValNum() 更新条件计数。 （`src/views/onlineTraining/exam/examSignList.vue#L333-L340`, `src/views/onlineTraining/exam/examSignList.vue#L352-L357`, `src/views/onlineTraining/exam/examSignList.vue#L379-L381`）

### 调整表格显示列（`flow_columns_config`）
- **触发入口**：`「操作」列表头旁的列设置组件` / `@updateTableColumns="updateTableColumns"`（`src/views/onlineTraining/exam/examSignList.vue#L62-L72`）
- **前置条件**：custom-table-column 接收 listType / subType / subject-id=examinationId / sign-up-type=columnConfig.signUpType
  1. 条件：无条件 → updateTableColumns(newTableColumns) 先把 this.tableColumn 清空，在 $nextTick 中重建列数组：仅当 prop 属于 ['createTime', 'drawNo'] 时 item.sortable = 'custom'，其余一律置 false（源码注释说明后端只校验这两个排序字段），随后按 column.show 渲染 el-table-column。 → 结果：表格按新列配置重绘；列设置组件自身调用 updateListColumns 持久化列配置。 （`src/views/onlineTraining/exam/examSignList.vue#L189-L198`, `src/views/onlineTraining/exam/examSignList.vue#L47-L60`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返 回` / `@click="returnBack()"`（`src/views/onlineTraining/exam/examSignList.vue#L35`）
- **前置条件**：returnBack 由本地 mixin（src/common/mixin.js）提供，本页 methods 内未重写
  1. 条件：无条件 → returnBack() 先 this.$closeTagView() 关闭当前标签页，再 this.$router.go(-1) 回退上一页。 → 结果：关闭当前页签并回到进入本页之前的考试管理页面。 （`src/common/mixin.js#L422-L426`, `src/views/onlineTraining/exam/examSignList.vue#L35`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `training__examSignList__c001__examExportUsers` | exportUser | `POST /admin/examination/exportUsers` | `7d9ccb583c423b9dd94dd458dc533d8457b7d00929b2285667ac0862058c6d88` | - | `src/views/onlineTraining/exam/examSignList.vue#L271` |
| `training__examSignList__c002__getSignUpInfo` | 初始化/加载 | `GET /admin/signUp/signInfo` | `c59c27c473fc752041f41ca333ad80fabbec137bed7f105ecbda9ba3afe53bd8` | - | `src/views/onlineTraining/exam/examSignList.vue#L298-L302` |
| `training__examSignList__c003__deleteUser` | 删除 | `POST /admin/signUp/deleteUser` | `b1cbc95ab41c68dee7fed54383ca3b503020e274b1b16bddc8a31128f7545316` | - | `src/views/onlineTraining/exam/examSignList.vue#L318` |
| `training__examSignList__c004__examinationUsers` | 初始化/加载 | `POST /admin/examination/examinationUsers` | `482a7c26a2abe4c1775782e5fcb4aad7b2d176b60ee2c57777686e3db66a3942` | if (!this.examinationId) return; | `src/views/onlineTraining/exam/examSignList.vue#L374` |
| `training__examSignList__c005__trainBatchCreateCertInExam` | batchTrainAward | `POST /admin/examination/batchCreateCert` | `f8b7b9c810b149d7cec1754a98fc3f5aa5bfeff5b44fe66b3fec46f5395afe65` | - | `src/views/onlineTraining/exam/examSignList.vue#L404` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `training__examSignList__c002__getSignUpInfo` | `data.formId` | `formId` | 是 | - | `src/views/onlineTraining/exam/examSignList.vue#L305` |
| `training__examSignList__c002__getSignUpInfo` | `data.id` | `id` | 是 | - | `src/views/onlineTraining/exam/examSignList.vue#L306` |
| `training__examSignList__c004__examinationUsers` | `data.list` | `list` | 是 | - | `src/views/onlineTraining/exam/examSignList.vue#L377` |
| `training__examSignList__c004__examinationUsers` | `data.total` | `total` | 是 | - | `src/views/onlineTraining/exam/examSignList.vue#L378` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__util__moreSearch`（`src/components/util/moreSearch.vue`，确定性：`conditional`）
  - `comp__components__xhySignUp__forSignUp`（`src/components/xhySignUp/forSignUp.vue`，确定性：`conditional`）
  - `comp__components__xhyTable__fieldTableColumn`（`src/components/xhyTable/fieldTableColumn.vue`，确定性：`conditional`）
  - `comp__components__table__CustomTableColumn`（`src/components/table/CustomTableColumn.vue`，确定性：`confirmed`）
  - `comp__components__certComponents__addOrEditCert`（`src/components/certComponents/addOrEditCert.vue`，确定性：`conditional`）
  - `comp__components__xhyForm__answerVis`（`src/components/xhyForm/answerVis.vue`，确定性：`conditional`）
  - `comp__components__xhyForm__answerEditVis`（`src/components/xhyForm/answerEditVis.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `activitySet__signUpModifyLogList`（参数：suId，`src/views/onlineTraining/exam/examSignList.vue#L247-L252`）
  - `push` → `constant__dashboard__exportTaskList`（参数：无，`src/views/onlineTraining/exam/examSignList.vue#L273-L276`）
  - `push` → `activitySet__signUpSet`（参数：id, title, type, setType，`src/views/onlineTraining/exam/examSignList.vue#L286-L294`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__util__moreSearch`：顶部高级搜索组件 more-search（ref="moreSearch"）承载动态搜索字段，组件内部共 8 个接口调用点（getPhoneArea / regionList / searchAbleFields / classificationList / getDataList / branchList / previewStatFields 等）；本页通过 @requestListBySearch 接收条件并在列表返回后调用其 getSearchValNum() 刷新已选条件数。（`src/views/onlineTraining/exam/examSignList.vue#L10-L12`, `src/views/onlineTraining/exam/examSignList.vue#L379-L381`）
- **[shared_component_open]** `comp__components__xhySignUp__forSignUp`：报名组件 for-sign-up 以 :prop-subject-id="examinationId"、:prop-subject-type="3" 常驻挂载，内部承担选人/组队/费用/报名表单等 13 个接口调用点；报名成功 emit addSignUpCallBack 后由本页 getList 刷新列表。（`src/views/onlineTraining/exam/examSignList.vue#L14`）
- **[shared_component_open]** `comp__components__xhyTable__fieldTableColumn`：动态列单元格由 field-table-column 渲染，isFormAnswerOnly(column) 决定非业务列（除 createTime 外）只展示报名表单答案而不回退个人信息/单位信息。（`src/views/onlineTraining/exam/examSignList.vue#L47-L60`, `src/views/onlineTraining/exam/examSignList.vue#L223-L225`）
- **[shared_component_open]** `comp__components__table__CustomTableColumn`：列设置组件 custom-table-column 挂在「操作」列头插槽里，内部通过 src/api/activity.js#updateListColumns 持久化列配置，变更结果经 updateTableColumns 回写本页 tableColumn。（`src/views/onlineTraining/exam/examSignList.vue#L62-L72`）
- **[shared_component_open]** `comp__components__certComponents__addOrEditCert`：证书新增/编辑弹窗组件（ref="certRef"、@afterSubmit="getList"）常驻挂载并自带 17 个证书接口调用点，但本页模板没有任何事件直接打开它；批量发证走的是后端 batchCreateCert 接口，不经过该弹窗。（`src/views/onlineTraining/exam/examSignList.vue#L93`）
- **[shared_component_open]** `comp__components__xhyForm__answerVis`：报名表单答案查看/编辑弹窗 answer-vis（ref="answer"、:form-id="formId"、edit-form、:disabledFieldPropertys="['mobile']"、:editFieldApi="updateSingleFieldAnsSignUp"、@close="getList"）由行内「编辑」通过 $refs.answer.getList({userId, formId, recordId}) 打开。（`src/views/onlineTraining/exam/examSignList.vue#L95`, `src/views/onlineTraining/exam/examSignList.vue#L309-L311`）
- **[shared_component_open]** `comp__components__xhyForm__answerEditVis`：换人弹窗 answer-edit-vis（ref="answerEdit"、@getList="getList"）由行内「换人」调用 openChangePersonnelModel() + getList({suId, formId, recordId}) 打开，保存请求 resolve 后（不校验 errno）回调本页 getList。（`src/views/onlineTraining/exam/examSignList.vue#L97`, `src/views/onlineTraining/exam/examSignList.vue#L240-L244`）
- **[route_navigation]** `activitySet__signUpModifyLogList`：「更多操作 -> 报名修改日志」执行 $router.push('/activitySet/signUpModifyLogList') 并携带 query.suId（首屏 signInfo 返回的报名主键）。（`src/views/onlineTraining/exam/examSignList.vue#L246-L253`）
- **[route_navigation]** `constant__dashboard__exportTaskList`：导出接口返回 errno === 0 后 $router.push({ path: '/dashboard/exportTaskList' }) 跳转到导出任务列表查看下载进度。（`src/views/onlineTraining/exam/examSignList.vue#L273-L276`）
- **[route_navigation]** `activitySet__signUpSet`：「更多操作 -> 报名配置」执行 $router.push('/activitySet/signUpSet')，携带 id / title / type=3 / setType=2 四个 query。（`src/views/onlineTraining/exam/examSignList.vue#L282-L295`）
- **[route_navigation]** `router.go(-1)：返回上一页`：顶部「返 回」按钮调用 mixin 的 returnBack()，先 $closeTagView() 关闭当前标签再 $router.go(-1) 回退上一页。（`src/common/mixin.js#L422-L426`, `src/views/onlineTraining/exam/examSignList.vue#L35`）

- **边界/异常**：URL 未携带 query.id（examinationId 为空串） → created 仍会调用 init()，但 init 首行 if (!this.examinationId) return 直接早退：GET /admin/signUp/signInfo 与 POST /admin/examination/examinationUsers 都不发包，页面只有「当前考试:」空标题与空表格；同时 this.title 为 undefined，「报名配置」跳转时用 this.title || '' 兜底为空串。（`src/views/onlineTraining/exam/examSignList.vue#L175-L180`, `src/views/onlineTraining/exam/examSignList.vue#L342-L344`, `src/views/onlineTraining/exam/examSignList.vue#L290`）
- **边界/异常**：getList 时 this.examinationId 为空 → getList 首行 if (!this.examinationId) return，不组装参数也不发包，列表保持上一次数据（或为空）。（`src/views/onlineTraining/exam/examSignList.vue#L371-L373`）
- **边界/异常**：导出时 tableColumn 为空（列配置尚未下发）或所有列都被隐藏（columnIds 为空数组） → 在调用导出接口之前先 this.$message.warning('请至少保留一列再导出') 并 return，不会创建导出任务、也不会跳转导出任务列表。（`src/views/onlineTraining/exam/examSignList.vue#L265-L269`）
- **边界/异常**：导出确认框被取消或右上角关闭（$confirm reject 'cancel' / 'close'） → catch 中判断 if (e !== 'cancel' && e !== 'close') 才 console.error，取消不产生任何请求与提示；若 examExportUsers 在请求层 reject，也会落入同一 catch，仅 console.error、页面不再额外提示（全局 Axios 拦截器已弹网络错误），也不会跳转导出任务列表。（`src/views/onlineTraining/exam/examSignList.vue#L262-L279`）
- **边界/异常**：删除确认框被取消 → deleteUser 的 $confirm(...).then(...).catch(()=>{}) 静默吞掉取消，不发起 /admin/signUp/deleteUser，也不刷新列表。（`src/views/onlineTraining/exam/examSignList.vue#L313-L326`）
- **边界/异常**：批量发证接口 Promise 被 reject（非 errno 业务失败，而是请求层失败） → trainBatchCreateCertInExam(...).then(...) 没有 .catch，loading.close() 与 this.getList() 写在 then 内，异常路径下加载遮罩可能不会关闭、列表也不会自动刷新。（`src/views/onlineTraining/exam/examSignList.vue#L398-L420`）
- **边界/异常**：后端返回的列配置里 sortable 为真但列 prop 不是 createTime / drawNo → updateTableColumns 对这类列强制写 item.sortable = false（源码注释：后端 ExaminationServiceImpl 只校验 createTime 与 drawNo，放开会被「排序条件不合法！」拦下），因此这些列点表头不会触发服务端排序。（`src/views/onlineTraining/exam/examSignList.vue#L183-L198`）
- **边界/异常**：$refs.moreSearch 尚未挂载（组件未渲染完成） → getRequestListParams 用可选链 this.$refs.moreSearch?.getRequestMoreParams(...)，为 undefined 时 moreSearchParams 只剩 searchCondition: undefined；getList 的 $nextTick 回调同样以 $refs.moreSearch && 短路，不会抛错。（`src/views/onlineTraining/exam/examSignList.vue#L352-L357`, `src/views/onlineTraining/exam/examSignList.vue#L379-L381`）
- **边界/异常**：方法 importSuccess()（把 this.query.page 置 1 后再 getList） → 模板中并没有绑定它（报名组件的回调是 @addSignUpCallBack="getList"），脚本内也无其它调用点，属未绑定、无入口的死代码，当前不可达。（`src/views/onlineTraining/exam/examSignList.vue#L255-L258`, `src/views/onlineTraining/exam/examSignList.vue#L14`）
- **边界/异常**：列表为空时点开「更多操作」下拉 → 「批量发证」项因 :disabled="!signList.length" 保持禁用不可点，其余三项（报名配置 / 报名修改日志 / 导出）仍可点。（`src/views/onlineTraining/exam/examSignList.vue#L21-L32`）
- **边界/异常**：当前协会按钮权限不含 'examSignList.delete' → v-perm 指令在 bind 阶段执行 el.style.display = 'none'，行内「删除」按钮被隐藏（DOM 仍在，非移除），因此无法从界面发起单条删除。（`src/common/vueUtils.js#L91-L98`, `src/views/onlineTraining/exam/examSignList.vue#L75`）
- **边界/异常**：首屏 GET /admin/signUp/signInfo 在网络层 reject（请求 Promise 被拒绝，而非 errno 业务失败） → init 中 await this.getSignUpDetail(...) 直接抛错，await 之后的 setMoreSearchList() 与 $nextTick 里的 requestListBySearch('created') 都不执行，POST /admin/examination/examinationUsers 不会发起；created 调用 this.init() 未捕获该 rejection，只有全局 Axios 拦截器统一弹「后台不能连接，请检查网络或联系协会易系统管理员」，页面表格保持空列表。（`src/views/onlineTraining/exam/examSignList.vue#L342-L348`, `src/views/onlineTraining/exam/examSignList.vue#L297-L307`, `src/plugins/axios.js#L177-L195`）
- **边界/异常**：行内删除或列表请求在网络层 reject（请求 Promise 被拒绝，而非 errno 业务失败） → deleteUser 内层 deleteUser(param).then(...) 未 return，外层 .catch(()=>{}) 只能吞掉 $confirm 的取消，接口 reject 无人接管（控制台未处理 rejection）；getList 的 examinationUsers(params).then 也没有 catch，列表保留上次数据。两种情况下页面只由全局 Axios 拦截器统一弹「后台不能连接，请检查网络或联系协会易系统管理员」，页面不再额外提示、不刷新列表。（`src/views/onlineTraining/exam/examSignList.vue#L313-L326`, `src/views/onlineTraining/exam/examSignList.vue#L371-L383`, `src/plugins/axios.js#L177-L195`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：页面主体能力由共享组件承担且内部未展开：more-search（8 个搜索/字典接口调用点）、for-sign-up（13 个报名相关接口调用点）、add-or-edit-cert（17 个证书接口调用点）、answer-vis（updateSingleFieldAnsSignUp / savePageAnswers 等）、answer-edit-vis（换人链路），本页只通过 ref 方法、props 与事件与它们交互。（`src/views/onlineTraining/exam/examSignList.vue#L10-L14`, `src/views/onlineTraining/exam/examSignList.vue#L93-L97`）
- **[runtime_dependent]**（`refId=None`）：列表列由后端列配置动态下发（column.show / prop / fieldId / width 运行时决定），field-table-column 按列配置渲染单元格；本文只描述源码中的渲染与排序约束，具体列集合随协会配置变化。（`src/views/onlineTraining/exam/examSignList.vue#L47-L60`, `src/views/onlineTraining/exam/examSignList.vue#L189-L198`）
