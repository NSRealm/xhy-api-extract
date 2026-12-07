# `/training/trainingSignList` — 在线培训 > 报名列表

- **`pageId`**：`training__trainingSignList` · **菜单域**：`training` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/onlineTraining/trainingSignList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3020-L3028`

## 一、页面概览

「报名列表」页（/training/trainingSignList）是「在线培训」下某门课程/班级的报名学员清单页，`created` 中从 $route.query 解构 courseId、title、examinationId 后进入 init() 初始化流程；左侧菜单显隐由后端返回的菜单路径重算，已登录管理员可凭 URL 直达且无 adminPerm 级别限制。首屏以 await 串行拉取报名配置（/admin/signUp/signInfo）拿到表单 ID 与报名主记录 ID，再拉取学员分页列表（/admin/training/trainingUsers），并挂载 more-search 动态筛选、for-sign-up 代报名、xhy-table/field-table-column 动态列、custom-table-column 列配置、answer-vis 与 answer-edit-vis 报名表单、order-detail 订单抽屉等共享组件。页面支持按证书状态、报名状态、已获学时区间与关键字检索，行内查看学习进度、进入考试结果、修改过期时间、换人、删除，以及批量发证（/admin/training/batchCreateCert）、批量删除、导出（/admin/training/exportUsers 成功后跳 /dashboard/exportTaskList）与报名配置、报名修改日志、消息通知跳转。

## 二、四层权限与入口约束

- **访问入口**：由「在线培训」课程列表页（training.vue）行内「报名列表」按钮或「报名人数」数字（两者都调用 goSignList）以 query（id=课程ID、title=课程名称、examinationId=考试ID）跳转进入 /training/trainingSignList（本页 created 中解构 this.$route.query 读取这三个键）；也可由已登录管理员直接通过 URL 访问。页头「返 回」按钮走 mixin 的 returnBack()，$closeTagView() 后 $router.go(-1) 退回上一页。
- **URL 参数**：id=课程ID（created 中 {id: this.courseId} = this.$route.query；为空时 init() 与 getList() 首行直接 return，本页自身的 signInfo 与列表请求都不发起，但共享组件 more-search、for-sign-up 在各自 created 中仍会发起自己的加载请求）；title=课程名称（页头标题、学习进度弹框的 :fallback-title、订单抽屉标题、跳转 /activitySet/signUpSet 时作为 query.title 取它）；examinationId=考试ID（shouldShowColumn 用它决定成绩列是否渲染，并作为跳转 /training/examResults 的 query.examinationId）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/training/trainingSignList`） · 静态隐藏：`True`
- 静态路由 trainingSignList 声明了 meta.hidden: true（title「报名列表」），但没有配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内
- permission.js 第 42–44 行按后端返回的 res.path 是否包含 /training/trainingSignList 重算 child.meta.hidden——后端返回该路径时左侧菜单显示，未返回时隐藏；该结果只控制左侧导航显隐

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 whiteList（/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）之内，进入前必须先通过登录态校验：缺少 shId/adminId/authorization 时 beforeEach 重定向到 /login
- 登录后动态路由全量 addRoutes 注册，beforeEach 仅按登录态与 to.matched[].meta.adminPerm 拦截（本路由无 adminPerm），不依据后端菜单路径阻断 URL 直达

### 2.3 页内控件门控（`uiElementGuards`）
- 表格动态列外层 v-if="column.show && shouldShowColumn(column)"：expireTime/validDays 列仅在 isSetTheValidityPeriod 为真时渲染，score 列仅在 !!this.examinationId && this.$perm('training.examResult') 为真时渲染
- 成绩单元格为可点击 el-button（v-else-if="column.prop === 'score' && (scope.row.score || scope.row.score === 0)"），点击进入考试结果页
- 票种列 v-else-if="column.prop === 'feeNames'" 渲染为可点击 span，文案 {{ scope.row.feeNames || "无票种" }}
- 报名状态列按 scope.row.registrationStatus 精确分支：===0 报名取消、===1 报名成功、[2,3].includes(scope.row.registrationStatus) 待支付、===4 待对公审核、===5 待审核（现场支付）、===6 报名成功（现场支付）、===-1 待审核、===-2 已拒绝
- 「更多操作」下拉的「批量发证」项 :disabled="!signList.length"，报名配置/报名修改日志/消息通知/导出四项无禁用态
- 行内「删除」按钮受 v-perm="'trainingSignList.delete'" 指令控制：无该权限码时指令在 bind 阶段把元素 style.display 置为 none，按钮仍渲染在 DOM 中但不可见
- 学时清空图标分别 v-show="classHoursMinHasValue" / v-show="classHoursMaxHasValue"（query.classHoursMin/Max 不为 null、undefined、空串时显示）
- 学习进度弹框及其中 course-progress 受 v-if="progressDialogVisible" 控制，关闭弹框即卸载组件

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：9 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 9 处前端调用点全部命中后端契约（共 9 条路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 钩子先执行 ({id: this.courseId, title: this.title, examinationId: this.examinationId} = this.$route.query) 把课程 ID、课程名、考试 ID 从路由 query 落到组件状态，随后调用 this.init()（不 await）。；结果：courseId/title/examinationId 就绪，作为后续所有查询与跳转的基准；courseId 为空时后续 init() 与 getList() 都会直接 return。 （证据：`src/views/onlineTraining/trainingSignList.vue#L322-L325`）
2. **[created]** 条件：仅当 this.courseId 非空时（init 首行 if (!this.courseId) return 之后），且本步骤以 await 串行执行 → init() 先 await getSignUpDetail(this.courseId)：GET /admin/signUp/signInfo（参数 shId: this.$getShId()、subjectId、type: 2）取报名配置，errno !== 0 时提示 errmsg 并 return；成功后把 data.formId 写入 formId、data.id 写入 suId、并按 data.validDays 是否落在 [null, undefined, '-1', '0', -1, ''] 之外计算 isSetTheValidityPeriod。（覆盖 `callId`: training__trainingSignList__c003__getSignUpInfo）；结果：拿到报名表单 ID（供 answer-vis/answer-edit-vis 表单渲染）与报名主记录 ID suId（供「报名修改日志」跳转携带），并决定过期时间/剩余天数列是否展示。 （证据：`src/views/onlineTraining/trainingSignList.vue#L531-L538`, `src/views/onlineTraining/trainingSignList.vue#L384-L395`, `src/views/onlineTraining/trainingSignList.vue#L202-L203`）
3. **[created]** 条件：仅当上一步 getSignUpDetail 的 await 已返回——业务 errno !== 0 时它只 warning 后正常返回、本步照常执行；网络层 reject 时 init 抛错，本步与首屏列表请求都不执行（created 未 await/catch init）。init 在 await 之后执行 setMoreSearchList()，再用 this.$nextTick 触发本步 → init() 调用 setMoreSearchList() 把 requestListMap 与 searchFields 清空，随后在 $nextTick 中以 requestListBySearch('created') 触发 getList()：先 if (!this.courseId) return、再 isClassHoursRangeValid() 校验，然后用 getRequestListParams() 组参（courseId、page、size、keyword、certAward === -1 ? null : certAward、registrationStatus、classHoursMin/Max 空值转 null、moreSearch 的 searchCondition 与 params）POST /admin/training/trainingUsers，把 data.list 经 addValidDays 计算剩余天数后写入 signList、data.total 写入 total，并在 $nextTick 调用 this.$refs.moreSearch.getSearchValNum() 刷新已选筛选条件数量。（覆盖 `callId`: training__trainingSignList__c007__trainingUsersList）；结果：渲染学员分页列表（序号 = $index + 1 + (query.page - 1) * query.size），并在每行补出 validDays（过期时间为空返回空串，已过期返回「已过期」，否则为剩余天数向上取整）。 （证据：`src/views/onlineTraining/trainingSignList.vue#L531-L538`, `src/views/onlineTraining/trainingSignList.vue#L541-L561`, `src/views/onlineTraining/trainingSignList.vue#L574-L589`, `src/views/onlineTraining/trainingSignList.vue#L591-L605`）

## 四、用户核心交互流

### 按证书状态/报名状态/学时区间/关键字检索学员（`flow_search_and_filter`）
- **触发入口**：`证书状态下拉（全部/证书待颁发/证书已颁发）、报名状态下拉（报名成功/报名取消）、姓名或单位搜索框、已获学时最低/最高输入` / `@change="_search"（证书状态、报名状态、最低/最高学时）/ @input="_search"（关键字输入框）`（`src/views/onlineTraining/trainingSignList.vue#L6-L10`, `src/views/onlineTraining/trainingSignList.vue#L13-L16`, `src/views/onlineTraining/trainingSignList.vue#L23-L32`, `src/views/onlineTraining/trainingSignList.vue#L45-L54`, `src/views/onlineTraining/trainingSignList.vue#L66-L67`）
- **前置条件**：courseId 非空，否则 getList 首行 if (!this.courseId) return 不发请求；学时下限与上限同时有值时不能出现 Number(minH) > Number(maxH)，否则提示「学时下限不能大于学时上限」并中止
  1. 条件：无条件 → 任一筛选控件变化触发 _search()：先把 query.page 重置为 1，再调用 getList()；getList 依次执行 courseId 判空、isClassHoursRangeValid() 区间校验、getRequestListParams() 组参，最后 POST /admin/training/trainingUsers，errno !== 0 时只提示 errmsg 不更新列表。（`callId`: training__trainingSignList__c007__trainingUsersList） → 结果：列表按新筛选条件从第 1 页重新加载；加载成功后 $nextTick 调用 moreSearch.getSearchValNum() 更新已选条件数。 （`src/views/onlineTraining/trainingSignList.vue#L607-L610`, `src/views/onlineTraining/trainingSignList.vue#L564-L589`）
  2. 条件：仅在 classHoursMinHasValue / classHoursMaxHasValue 为真（对应图标 v-show 生效）时可见可点 → 点击学时输入框右侧清空图标触发 clearClassHoursMin() / clearClassHoursMax()，把 query.classHoursMin / query.classHoursMax 置为 undefined 后调用 _search() 重新查询。（`callId`: training__trainingSignList__c007__trainingUsersList） → 结果：该侧学时条件被清空并立刻刷新列表，同时图标随 classHoursMinHasValue/classHoursMaxHasValue 变为 false 而隐藏。 （`src/views/onlineTraining/trainingSignList.vue#L33-L38`, `src/views/onlineTraining/trainingSignList.vue#L55-L60`, `src/views/onlineTraining/trainingSignList.vue#L612-L620`）

### 列表翻页与每页条数切换（`flow_pagination`）
- **触发入口**：`分页器（total, sizes, prev, pager, next）` / `@size-change="_search" / @current-change="getList"`（`src/views/onlineTraining/trainingSignList.vue#L190-L200`）
- **前置条件**：courseId 非空
  1. 条件：无条件 → 切换每页条数（10/50/100/200）由 :page-size.sync 写回 query.size 后触发 _search()，即 query.page = 1 并重新调用 getList()。（`callId`: training__trainingSignList__c007__trainingUsersList） → 结果：按新条数回到第 1 页重新请求列表。 （`src/views/onlineTraining/trainingSignList.vue#L190-L200`, `src/views/onlineTraining/trainingSignList.vue#L607-L610`）
  2. 条件：无条件 → 点页码由 :current-page.sync 写回 query.page 后直接触发 getList()（不重置页码），沿用当前筛选条件与条数请求该页数据。（`callId`: training__trainingSignList__c007__trainingUsersList） → 结果：列表切换到目标页，序号列按 $index + 1 + (query.page - 1) * query.size 连续编号。 （`src/views/onlineTraining/trainingSignList.vue#L190-L200`, `src/views/onlineTraining/trainingSignList.vue#L112-L116`）

### 批量删除已勾选的报名记录（`flow_batch_delete`）
- **触发入口**：`表格批量操作栏「删除」` / `@click="batchDeleteUserClick()"`（`src/views/onlineTraining/trainingSignList.vue#L103-L108`）
- **前置条件**：需先在表格勾选行，selectedRowList 为空时提示「请先选择删除对象！」并直接 return（不发请求）；二次确认框「确定要删除已选择的报名对象吗？」被取消时不执行删除
  1. 条件：仅当 this.selectedRowList.length 非 0 且二次确认通过 → 把已选行 id 以 map(item => item.id).join(',') 拼成 signUserIds，await batchDeleteUser({signUserIds})；该调用不校验返回的 res.errno，只要 Promise resolve（HTTP 成功）就无条件 this.$message.success('删除成功！')，再执行页码回退计算 this.page = this.page === 1 ? 1 : this.signList.length === 1 ? this.page - 1 : this.page，最后 getList() 重新拉列表；网络层 reject 时 success 提示、页码计算与 getList 全部跳过，方法内无 catch。（`callId`: training__trainingSignList__c008__batchDeleteUser, training__trainingSignList__c007__trainingUsersList） → 结果：选中记录被批量删除并提示成功，随后列表按原筛选条件刷新；勾选态不会保留——xhy-table 的 data watcher 在每次列表数据变化时调用 clearSelection()，selection 列的 reserve-selection 因此不会跨刷新保留。 （`src/views/onlineTraining/trainingSignList.vue#L637-L646`, `src/views/onlineTraining/trainingSignList.vue#L630-L635`, `src/views/onlineTraining/trainingSignList.vue#L101-L110`）

### 给已勾选的报名学员批量发证（`flow_batch_award_selected`）
- **触发入口**：`表格批量操作栏「发证」` / `@click="batchAwardUsers()"`（`src/views/onlineTraining/trainingSignList.vue#L103-L108`）
- **前置条件**：selectedRowList 为空时提示「请先选择发证对象！」并 return；二次确认「确定要批量发证吗？」被取消时 catch(e){ return } 不发请求
  1. 条件：仅当 this.selectedRowList.length 非 0 → batchAwardUsers() 把已选行 id 拼成 signUserIds 后转调 batchTrainAward(signUserIds)。 → 结果：进入发证主流程，携带本次勾选的 signUserIds。 （`src/views/onlineTraining/trainingSignList.vue#L648-L653`）
  2. 条件：仅当二次确认通过 → batchTrainAward 先 $confirm 二次确认，确认后组参 {shId: this.$getShId(), courseId}，signUserIds 非空时一并带上，打开「拼命生成中...」全屏 loading，调用 POST /admin/training/batchCreateCert；errno !== 0 提示 errmsg，成功则读 res.data.totalNum 用 dangerouslyUseHTMLString 弹出「已生成证书数量：N」结果框；无论业务 errno 是否为 0，.then 内都会 loading.close() 并 getList() 刷新列表，但网络层 reject 时 .then 不执行，loading 不会关闭、列表也不会刷新，且没有 catch 接管该 rejection。（`callId`: training__trainingSignList__c009__trainBatchCreateCert, training__trainingSignList__c007__trainingUsersList） → 结果：按勾选对象生成培训证书并展示生成数量，随后列表刷新。 （`src/views/onlineTraining/trainingSignList.vue#L655-L688`）

### 「更多操作」下拉的五项能力（`flow_more_ops_dropdown`）
- **触发入口**：`更多操作（批量发证 / 报名配置 / 报名修改日志 / 消息通知 / 导出）` / `@command="handleCommand"`（`src/views/onlineTraining/trainingSignList.vue#L75-L96`）
- **前置条件**：handleCommand 用命令表分发：batchTrainAward / goSetSign / goModifyLog / resourceSend / exportUser，命令不在表内则不执行任何动作；「批量发证」项在 signList 为空时被 :disabled="!signList.length" 禁用
  1. 条件：仅在 command === 'goSetSign' 时 → goSetSign() 先 if (!this.courseId) return，然后 $router.push 到 /activitySet/signUpSet，query 携带 {id: this.courseId, title: this.title || '', type: 2}（type=2 表示培训）。 → 结果：跳转到活动报名配置页并按培训类型配置当前课程的报名规则。 （`src/views/onlineTraining/trainingSignList.vue#L458-L469`, `src/views/onlineTraining/trainingSignList.vue#L83-L85`）
  2. 条件：仅在 command === 'goModifyLog' 时 → goModifyLog() 直接 $router.push 到 /activitySet/signUpModifyLogList，query 只携带 suId: this.suId（suId 来自 getSignUpDetail 中 /admin/signUp/signInfo 返回的 data.id）。 → 结果：进入该课程报名配置的修改日志列表；signInfo 未返回 id 时 suId 为空串，日志页将缺少定位条件。 （`src/views/onlineTraining/trainingSignList.vue#L366-L373`, `src/views/onlineTraining/trainingSignList.vue#L86-L88`, `src/views/onlineTraining/trainingSignList.vue#L392-L393`）
  3. 条件：仅在 command === 'resourceSend' 时 → resourceSend() 直接 $router.push 到 /notice/msgSend，query 为 {msgType: 74, courseId: this.courseId, id: this.courseId}。 → 结果：跳转到消息通知页，并以 msgType=74 预置培训类资源通知模板。 （`src/views/onlineTraining/trainingSignList.vue#L623-L628`, `src/views/onlineTraining/trainingSignList.vue#L89-L91`）
  4. 条件：仅在 command === 'exportUser' 时 → exportUser() 先 isClassHoursRangeValid() 校验并 $confirm('您确定要导出吗？')；用 getRequestListParams() 取筛选参数，再由 tableColumn.filter(column => column.show && this.shouldShowColumn(column)).map(column => column.fieldId) 求 columnIds（为空时提示「请至少保留一列再导出」并 return），params.columnIds 赋值后 POST /admin/training/exportUsers；errno !== 0 提示 errmsg 并中止，成功则 $router.push 到 /dashboard/exportTaskList 查看导出进度。（`callId`: training__trainingSignList__c005__exportUsers） → 结果：生成与当前列配置、筛选条件一致的导出任务并跳转导出任务列表；$confirm 取消（e === 'cancel' 或 'close'）时静默返回。 （`src/views/onlineTraining/trainingSignList.vue#L434-L456`, `src/views/onlineTraining/trainingSignList.vue#L340-L344`, `src/views/onlineTraining/trainingSignList.vue#L92-L94`）
  5. 条件：仅在 command === 'batchTrainAward' 且 signList 非空（项未禁用）时 → handleCommand 直接把 this.batchTrainAward 作为无参调用执行，signUserIds 为 undefined，因此确认文案追加「（给全部报名人员发证）」且请求体不带 signUserIds——与勾选发证共用同一个 batchTrainAward 方法，最终 POST /admin/training/batchCreateCert。（`callId`: training__trainingSignList__c009__trainBatchCreateCert, training__trainingSignList__c007__trainingUsersList） → 结果：对全部报名人员批量发证，弹出「已生成证书数量：N」并刷新列表。 （`src/views/onlineTraining/trainingSignList.vue#L80-L82`, `src/views/onlineTraining/trainingSignList.vue#L351-L364`, `src/views/onlineTraining/trainingSignList.vue#L655-L688`）

### 行内「编辑」打开报名表单答案（`flow_row_edit_signup_form`）
- **触发入口**：`行操作「编辑」` / `@click="signUpDetail(row)"`（`src/views/onlineTraining/trainingSignList.vue#L180`）
- **前置条件**：courseId 非空且 /admin/signUp/signInfo 已返回 formId，否则 answer-vis 的 :form-id 为空无法加载表单
  1. 条件：无条件 → signUpDetail(row) 调用 this.$refs.answer.getList({userId: row.userId, recordId: row.id, formId: this.formId})，由共享组件 answer-vis 拉取并渲染该报名人的表单答案（:editFieldApi="updateSingleFieldAnsSignUp"，:disabledFieldPropertys="['mobile']"，:close 时回调 getList）。 → 结果：在页内 answer-vis 区域展示该报名记录的表单字段答案，可编辑字段（mobile 除外）就地修改。 （`src/views/onlineTraining/trainingSignList.vue#L471-L473`, `src/views/onlineTraining/trainingSignList.vue#L202`）

### 「换人」把报名记录换到另一名报名人（`flow_replace_person`）
- **触发入口**：`行操作「换人」` / `@click="replacePerson(row)"`（`src/views/onlineTraining/trainingSignList.vue#L183`）
- **前置条件**：row.suId 非空，否则 console.error('没有suId') 并直接 return，不打开人员选择
  1. 条件：仅当 row.suId 存在 → replacePerson(row) 调用 this.$refs.answerEdit.openChangePersonnelModel(trainingChangeSignUser) 注入换人提交接口，再调用 this.$refs.answerEdit.getList({suId: row.suId, formId: this.formId, recordId: row.id, id: row.id}) 打开 answer-edit-vis 人员选择（组件 @getList 事件回本页 getList 刷新）。 → 结果：打开换人面板（标题「更换报名人员」，可搜索切换报名人），确认后由 trainingChangeSignUser 提交；answer-edit-vis 的 answerConfirm 在提交接口 resolve 后不校验 errno 就 $emit('getList')，即业务失败也会刷新列表，只有网络层 reject 被组件内 .catch 吞掉、不 emit。 （`src/views/onlineTraining/trainingSignList.vue#L495-L500`, `src/views/onlineTraining/trainingSignList.vue#L203`, `src/components/xhyForm/answerEditVis.vue#L74-L101`）

### 查看某条报名的课时学习进度（`flow_study_progress`）
- **触发入口**：`行操作「学习进度」` / `@click="openStudyProgress(row)"`（`src/views/onlineTraining/trainingSignList.vue#L181`）
- **前置条件**：row.userId 非空，XhyUtils.isIdEmpty(row?.userId) 为真时提示「报名信息不完整」且不打开弹框
  1. 条件：无条件 → openStudyProgress(row) 把当前行存到 progressRow 并置 progressDialogVisible = true，弹框内 v-if="progressDialogVisible" 挂载 course-progress（传 user-id / course-id / fallback-title / fallback-request-id / fallback-fee-name）；该子组件 created 调用 requestCourseProgress()，在 userId、courseId 都非空时 GET /admin/training/student/courseProgress（shId、userId、courseId），返回数据合并 lessonList（data.lessonList || data.lessons || data.list）。（`callId`: training__trainingSignList__c002__trainingStudentCourseProgress） → 结果：弹出「学习进度」弹框，展示课程名、报名时间、总进度条（normalizeProgress 限制 0~100）与课时列表（已完成 100% / 未开始 0% / 学习中 N%）；接口异常且 errno 非数字时提示「加载课时进度失败」。 （`src/views/onlineTraining/trainingSignList.vue#L207-L222`, `src/views/onlineTraining/trainingSignList.vue#L480-L484`, `src/views/onlineTraining/student/courseProgress.vue#L124-L152`）
  2. 条件：仅在弹框内票种按钮可见条件 v-if="feeName && hasOrder"（feeName 非空且 requestId 非空）成立时 → 点击票种按钮触发 course-progress 的 handleOpenOrder()，它只 $emit('open-order', {requestId, title})：requestId 优先取进度接口返回值、为空时由 fallback-request-id=progressRow.requestId 兜底，title 为 courseName；父页面 openProgressOrder 用该 {requestId, title} 加上 progressRow.registrationStatus 转调 openSignUpOrder，从而 requestOrder 后打开 order-detail 订单抽屉（isPayPending 取 [2,3].includes(registrationStatus)）。（`callId`: training__trainingSignList__c004__requestOrder） → 结果：在进度弹框之上打开报名订单抽屉，查看/操作该报名的票种与支付信息。 （`src/views/onlineTraining/student/courseProgress.vue#L8`, `src/views/onlineTraining/student/courseProgress.vue#L170-L174`, `src/views/onlineTraining/trainingSignList.vue#L486-L493`, `src/views/onlineTraining/trainingSignList.vue#L413-L432`）

### 点票种列打开报名订单抽屉（`flow_signup_order_drawer`）
- **触发入口**：`票种列（{{ scope.row.feeNames || "无票种" }}）` / `@click.stop="dialogSignUpOrder(scope.row)"`（`src/views/onlineTraining/trainingSignList.vue#L143-L148`）
- **前置条件**：该列需满足 v-if="column.show && shouldShowColumn(column)"，且命中 v-else-if="column.prop === 'feeNames'"；requestId 为空时 openSignUpOrder 直接 return
  1. 条件：仅当 XhyUtils.isIdEmpty(requestId) 为假 → dialogSignUpOrder(row) 把 row.requestId / this.title / row.registrationStatus 传给 openSignUpOrder：openSignUpOrder 先判空 requestId，再 GET /admin/signUp/requestOrder（shId、requestId），errno !== 0 提示 errmsg 并中止；成功后解构 {refundFee, totalFee, orderFee, payType, groupDiscountOrder, payId}，先调 this.$refs.orderDetail.modifyDetailApi(this.requestUserDetail) 把 detailType 置为 'activitySignList' 并注入报名请求详情查询接口（requestUserDetail → GET /signUp/requestUserDetail），再 openDrawer 打开 order-detail 抽屉（id=requestId、orderType: 3、isPayPending: [2,3].includes(registrationStatus)）。（`callId`: training__trainingSignList__c004__requestOrder） → 结果：抽屉按报名请求 ID 展示订单金额、退款金额、支付方式与订单级支付凭证（payId）；order-detail 在管理员确认支付成功（payByAdmin 返回 errno === 0）时才 $emit('updateList')（第 522–529 行），父页面模板 @updateList="getList" 刷新列表。 （`src/views/onlineTraining/trainingSignList.vue#L397-L432`, `src/views/onlineTraining/trainingSignList.vue#L204`, `src/components/xhyDrawer/orderDetail.vue#L504-L530`）

### 点成绩进入该课程的考试结果页（`flow_score_to_exam_results`）
- **触发入口**：`成绩列（{{ scope.row.score }}）` / `@click="goResults(scope.row)"`（`src/views/onlineTraining/trainingSignList.vue#L130-L133`）
- **前置条件**：成绩列需同时满足 v-if="column.show && shouldShowColumn(column)" 与 shouldShowColumn 中 column.prop === 'score' 的 !!this.examinationId && this.$perm('training.examResult')；单元格文案渲染条件为 v-else-if="column.prop === 'score' && (scope.row.score || scope.row.score === 0)"
  1. 条件：无条件 → goResults(row) 先把 row.username 写入 window.username（供考试结果页取当前学员），再 $router.push 到 /training/examResults，query 为 {courseId: this.courseId, type: 'training', examinationId: this.examinationId}。 → 结果：跳转到考试结果页并按课程 ID + 考试 ID 过滤该次培训考试的成绩。 （`src/views/onlineTraining/trainingSignList.vue#L375-L382`, `src/views/onlineTraining/trainingSignList.vue#L340-L344`）

### 修改某条报名的过期时间（`flow_expire_time_edit`）
- **触发入口**：`过期时间列（row-time-change 的 {{ propsTime }}）` / `@click="openCheckTimeDialog(propsTime)"`（`src/views/activity/activityList/sign/rowTimeChange.vue#L3`, `src/views/onlineTraining/trainingSignList.vue#L134-L141`）
- **前置条件**：过期时间列需命中 v-else-if="column.prop === 'expireTime'" 且 shouldShowColumn 返回 isSetTheValidityPeriod 为真（signInfo 的 validDays 不在 [null, undefined, '-1', '0', -1, ''] 内）
  1. 条件：无条件 → 点击时间文案后 openCheckTimeDialog(propsTime) 用 formatDateTime 规范化时间写入 checkTime，置 dialogVisible = true 打开「修改过期时间」弹框，并在 $nextTick 让日期选择器获得焦点。 → 结果：弹出日期时间选择弹框，默认值即当前格过期时间。 （`src/views/activity/activityList/sign/rowTimeChange.vue#L65-L72`, `src/views/activity/activityList/sign/rowTimeChange.vue#L4-L12`）
  2. 条件：仅当 this.id 非空、this.checkTime 非空且二次确认「您确定要改变过期时间吗？」通过 → updateCheckTime() 以 updateApi = this.updateFunc || updateCheckTime 组参 {shId, [timeField]: checkTime, [idField]: id}（本页传入 id-field="signUserId"、time-field="expireTime"、:update-func="updateExpireTime"）提交；updateApi(params).then 内无论 errno 是否为 0 都按 errno 选择 success/warning 提示 res.errmsg、关闭弹框并 $emit('updateTime')（父组件 @updateTime="getList" 刷新列表，即业务失败也会关框刷新），只有网络层 reject 时不会进入 then，弹框保持打开且该 rejection 无 catch 接管。（`callId`: training__trainingSignList__c007__trainingUsersList, training__trainingSignList__c001__updateCheckTime） → 结果：该报名记录的 expireTime 被更新，列表重新加载并按新过期时间重算 validDays（剩余天数/已过期）。 （`src/views/activity/activityList/sign/rowTimeChange.vue#L73-L97`, `src/views/onlineTraining/trainingSignList.vue#L134-L141`, `src/views/onlineTraining/trainingSignList.vue#L591-L605`）
  3. 条件：无条件 → 点弹框「取消」执行 dialogVisible = false 关闭弹框，不提交任何请求。 → 结果：弹框关闭，过期时间保持原值。 （`src/views/activity/activityList/sign/rowTimeChange.vue#L14`）

### 删除单条报名记录（`flow_delete_row`）
- **触发入口**：`行操作「删除」` / `@click="deleteUser(row)"（v-perm="'trainingSignList.delete'"）`（`src/views/onlineTraining/trainingSignList.vue#L182`）
- **前置条件**：需具备 trainingSignList.delete 权限码，否则 v-perm 指令在 bind 阶段把按钮 style.display 置为 none（按钮仍渲染在 DOM 中，只是不可见）；二次确认「您确定要删除这条记录吗？删除后关联数据会丢失且不可恢复，请谨慎操作！」被取消时走 catch 静默
  1. 条件：仅当二次确认通过 → deleteUser(row) 以 {signUserId: row.id} 为参调用 POST /admin/signUp/deleteUser，按 res.errno === 0 决定提示 success 还是 warning（内容为 res.errmsg），成功时再调用 this.getList() 刷新。（`callId`: training__trainingSignList__c006__deleteUser, training__trainingSignList__c007__trainingUsersList） → 结果：该条报名记录被删除并提示结果，成功时列表重新加载。 （`src/views/onlineTraining/trainingSignList.vue#L502-L515`）

### 页头「返 回」关闭标签并回到上一页（`flow_return_back`）
- **触发入口**：`返 回` / `@click="returnBack()"`（`src/views/onlineTraining/trainingSignList.vue#L97`）
  1. 条件：无条件 → returnBack()（来自 src/common/mixin.js 的本地 mixin）先 this.$closeTagView() 关闭当前页签视图，再 this.$router.go(-1) 回退到上一个路由（通常是课程/培训班列表）。 → 结果：返回上一页；本页为 meta.hidden 的二级页，多数场景由上游列表带 query 跳入，回退即回到该列表。 （`src/views/onlineTraining/trainingSignList.vue#L97`, `src/common/mixin.js#L422-L426`, `src/views/onlineTraining/trainingSignList.vue#L258`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `training__trainingSignList__c001__updateCheckTime` | 确认 | `POST /admin/activity_user/updateCheckTime` | `fffddc8fd66fecd3f22df1f626c399b8e2f9ddc7125bda208a2e166174e6f256` | - | `src/views/activity/activityList/sign/rowTimeChange.vue#L92` |
| `training__trainingSignList__c002__trainingStudentCourseProgress` | requestCourseProgress | `GET /admin/training/student/courseProgress` | `492b276c45b22d1f10f70dce319f1fc485be0fe10395a43a6d5deaf0cc892355` | if (XhyUtils.isIdEmpty(this.userId) \|\| XhyUtils.isIdEmpty(this.courseId)) return | `src/views/onlineTraining/student/courseProgress.vue#L137-L141` |
| `training__trainingSignList__c003__getSignUpInfo` | 初始化/加载 | `GET /admin/signUp/signInfo` | `c59c27c473fc752041f41ca333ad80fabbec137bed7f105ecbda9ba3afe53bd8` | - | `src/views/onlineTraining/trainingSignList.vue#L385-L389` |
| `training__trainingSignList__c004__requestOrder` | openSignUpOrder | `GET /admin/signUp/requestOrder` | `c57fbcf30481270378106d7f1b0b54291e0b38fee4e2f94961ec4184586a8818` | if (XhyUtils.isIdEmpty(requestId)) return | `src/views/onlineTraining/trainingSignList.vue#L415` |
| `training__trainingSignList__c005__exportUsers` | exportUser | `POST /admin/training/exportUsers` | `833f2b1f116b5b08188b0c2815568b61dff3b6150bfc6ffab820dd29bf43dd24` | if (!this.isClassHoursRangeValid()) return | `src/views/onlineTraining/trainingSignList.vue#L447` |
| `training__trainingSignList__c006__deleteUser` | 删除 | `POST /admin/signUp/deleteUser` | `b1cbc95ab41c68dee7fed54383ca3b503020e274b1b16bddc8a31128f7545316` | - | `src/views/onlineTraining/trainingSignList.vue#L507` |
| `training__trainingSignList__c007__trainingUsersList` | 初始化/加载 | `POST /admin/training/trainingUsers` | `7eec85488d731bb70f0da31d8c0c81c50ad03145b6f34cf9470ca41f38ed702c` | if (!this.courseId) return; ; if (!this.isClassHoursRangeValid()) return | `src/views/onlineTraining/trainingSignList.vue#L578` |
| `training__trainingSignList__c008__batchDeleteUser` | 删除 | `POST /admin/signUp/batchDeleteUser` | `6163764df573b19ab0932180bacfaba19ede60e47edd524dcc8d3431afa4019a` | if (!this.selectedRowList.length) return this.$message.warning('请先选择删除对象！') | `src/views/onlineTraining/trainingSignList.vue#L642` |
| `training__trainingSignList__c009__trainBatchCreateCert` | batchTrainAward | `POST /admin/training/batchCreateCert` | `6c22254384a7ab0d26fe0eb373dff73b4d651147b2d30f01c835d2800b3c9c8a` | - | `src/views/onlineTraining/trainingSignList.vue#L671` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `training__trainingSignList__c003__getSignUpInfo` | `data.formId` | `formId` | 是 | - | `src/views/onlineTraining/trainingSignList.vue#L392` |
| `training__trainingSignList__c003__getSignUpInfo` | `data.id` | `id` | 是 | - | `src/views/onlineTraining/trainingSignList.vue#L393` |
| `training__trainingSignList__c003__getSignUpInfo` | `data.validDays` | `validDays` | 是 | - | `src/views/onlineTraining/trainingSignList.vue#L394` |
| `training__trainingSignList__c007__trainingUsersList` | `data.list` | `list` | 是 | - | `src/views/onlineTraining/trainingSignList.vue#L581` |
| `training__trainingSignList__c007__trainingUsersList` | `data.total` | `total` | 是 | - | `src/views/onlineTraining/trainingSignList.vue#L584` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__util__moreSearch`（`src/components/util/moreSearch.vue`，确定性：`conditional`）
  - `comp__components__xhySignUp__forSignUp`（`src/components/xhySignUp/forSignUp.vue`，确定性：`conditional`）
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
  - `comp__components__xhyTable__fieldTableColumn`（`src/components/xhyTable/fieldTableColumn.vue`，确定性：`conditional`）
  - `comp__components__table__CustomTableColumn`（`src/components/table/CustomTableColumn.vue`，确定性：`confirmed`）
  - `comp__components__xhyForm__answerVis`（`src/components/xhyForm/answerVis.vue`，确定性：`conditional`）
  - `comp__components__xhyForm__answerEditVis`（`src/components/xhyForm/answerEditVis.vue`，确定性：`conditional`）
  - `comp__components__xhyDrawer__orderDetail`（`src/components/xhyDrawer/orderDetail.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `activitySet__signUpModifyLogList`（参数：suId，`src/views/onlineTraining/trainingSignList.vue#L367-L372`）
  - `push` → `training__examResults`（参数：courseId, type, examinationId，`src/views/onlineTraining/trainingSignList.vue#L378-L381`）
  - `push` → `constant__dashboard__exportTaskList`（参数：无，`src/views/onlineTraining/trainingSignList.vue#L449-L452`）
  - `push` → `activitySet__signUpSet`（参数：id, title, type，`src/views/onlineTraining/trainingSignList.vue#L461-L468`）
  - `push` → `notice__msgSend`（参数：msgType, courseId, id，`src/views/onlineTraining/trainingSignList.vue#L624-L627`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__util__moreSearch`：页头挂载 more-search 动态筛选组件：:list-type="1"、:sub-type="21"、:searchFields、:fieldIds="tableColumn"、:requestListMap；@requestListBySearch 中 type === 'created' 直接 getList()，其他情况走 _search()；每次列表加载成功后在 $nextTick 调用 getSearchValNum() 刷新已选条件数。（`src/views/onlineTraining/trainingSignList.vue#L69-L71`, `src/views/onlineTraining/trainingSignList.vue#L517-L529`, `src/views/onlineTraining/trainingSignList.vue#L585-L587`）
- **[shared_component_open]** `comp__components__xhySignUp__forSignUp`：挂载 for-sign-up 代报名组件，:prop-subject-id="courseId"、:prop-subject-type="2"（培训），代报名成功后 @addSignUpCallBack="getList" 刷新列表。（`src/views/onlineTraining/trainingSignList.vue#L73`）
- **[shared_component_open]** `comp__components__xhyTable__xhyTable`：列表容器 xhy-table：:data="signList"、:row-key="row => row.id"、highlight-current-row，@select/@select-all 维护 selectedRowList；selection 列虽声明 reserve-selection 且 row-key 按 row.id，但 xhy-table 的 data watcher 在每次 signList 变化（每次 getList）时调用 clearSelection()，勾选态实际每次列表刷新都被清空。（`src/views/onlineTraining/trainingSignList.vue#L101-L110`, `src/views/onlineTraining/trainingSignList.vue#L630-L635`, `src/components/xhyTable/xhyTable.vue#L58-L61`）
- **[shared_component_open]** `comp__components__xhyTable__fieldTableColumn`：动态列渲染器 field-table-column：username 列显式渲染，其余非特殊列走 v-else 分支；:form-answer-only="isFormAnswerOnly(column)" 让非业务列只展示报名表单答案，不回退个人信息或单位信息。（`src/views/onlineTraining/trainingSignList.vue#L126-L129`, `src/views/onlineTraining/trainingSignList.vue#L159-L162`, `src/views/onlineTraining/trainingSignList.vue#L346-L349`）
- **[shared_component_open]** `comp__components__table__CustomTableColumn`：操作列表头挂载 custom-table-column 齿轮：:list-type="1"、:sub-type="21"、:subject-id="courseId"、:sign-up-type="2"，@updateTableColumns 回写 tableColumn 以重建动态列。（`src/views/onlineTraining/trainingSignList.vue#L167-L177`, `src/views/onlineTraining/trainingSignList.vue#L330-L333`）
- **[shared_component_open]** `comp__components__xhyForm__answerVis`：页内常驻 answer-vis 报名表单：:form-id="formId"、edit-form、:disabledFieldPropertys="['mobile']"、:editFieldApi="updateSingleFieldAnsSignUp"，@close="getList"；「编辑」按钮通过其 getList({userId, recordId, formId}) 打开。（`src/views/onlineTraining/trainingSignList.vue#L202`, `src/views/onlineTraining/trainingSignList.vue#L471-L473`）
- **[shared_component_open]** `comp__components__xhyForm__answerEditVis`：页内常驻 answer-edit-vis 换人面板：@getList="getList"；「换人」按钮通过 openChangePersonnelModel(trainingChangeSignUser) + getList({suId, formId, recordId, id}) 打开。（`src/views/onlineTraining/trainingSignList.vue#L203`, `src/views/onlineTraining/trainingSignList.vue#L495-L500`）
- **[shared_component_open]** `comp__components__xhyDrawer__orderDetail`：页内挂载 order-detail 订单抽屉：@updateList="getList"；打开抽屉前先 modifyDetailApi(this.requestUserDetail) 把 detailType 置为 'activitySignList' 并注入报名请求详情查询接口（requestUserDetail → GET /signUp/requestUserDetail），再由 openDrawer 按 requestId/payId/isPayPending 展示订单。（`src/views/onlineTraining/trainingSignList.vue#L204`, `src/views/onlineTraining/trainingSignList.vue#L413-L432`, `src/api/signUp.js#L415-L417`）
- **[route_navigation]** `src/common/mixin.js#returnBack`：页头「返 回」执行 $closeTagView() 关闭当前页签后 $router.go(-1) 回退上一页；该 go(-1) 跳转不携带 query，也不写入 outboundNavigations 记录。（`src/views/onlineTraining/trainingSignList.vue#L97`, `src/common/mixin.js#L422-L426`）
- **[api_mutation]** `/admin/training/batchCreateCert`：批量发证是本页的批量写操作之一（另有批量删除：batchDeleteUserClick → /admin/signUp/batchDeleteUser），一次请求为勾选学员（signUserIds 为空时后端按全部报名人员处理）生成证书记录；请求期间以全屏 loading 锁定界面，业务层 errno !== 0 与成功都会在 .then 内 loading.close() 并 getList() 刷新列表，网络层 reject 时 .then 不执行、loading 不会关闭且列表不刷新。（`src/views/onlineTraining/trainingSignList.vue#L655-L688`, `src/plugins/axios.js#L177-L195`）

- **边界/异常**：URL 未携带 id（courseId 为空） → created 仍会读 query，但 init() 首行 if (!this.courseId) return、getList() 首行同样 return，因此不会请求 /admin/signUp/signInfo 与 /admin/training/trainingUsers，页面只渲染空表格与筛选控件。（`src/views/onlineTraining/trainingSignList.vue#L322-L325`, `src/views/onlineTraining/trainingSignList.vue#L531-L538`, `src/views/onlineTraining/trainingSignList.vue#L574-L576`）
- **边界/异常**：/admin/signUp/signInfo 返回 errno !== 0 → 仅 this.$message.warning(res.errmsg) 后 return，formId 保持空串、suId 保持空串、isSetTheValidityPeriod 保持 false；后续「编辑」拿不到 formId、「报名修改日志」带空 suId、过期时间/剩余天数列不渲染。（`src/views/onlineTraining/trainingSignList.vue#L384-L395`, `src/views/onlineTraining/trainingSignList.vue#L340-L344`）
- **边界/异常**：学时下限大于上限（minH、maxH 均非 null/undefined 且 Number(minH) > Number(maxH)） → isClassHoursRangeValid 提示「学时下限不能大于学时上限」并返回 false；getList 与 exportUser 都会因此中止，不发列表请求也不发导出请求。（`src/views/onlineTraining/trainingSignList.vue#L564-L572`, `src/views/onlineTraining/trainingSignList.vue#L435`, `src/views/onlineTraining/trainingSignList.vue#L576`）
- **边界/异常**：批量删除成功后的页码回退 → 代码写的是 this.page = this.page === 1 ? 1 : this.signList.length === 1 ? this.page - 1 : this.page，但组件 data 里只有 query.page（本页分页绑定 query.page，全局 commonMixins 的 data 也未提供 page 字段），该赋值只是在实例上新建/覆盖非响应式属性，不会真正回退页码；随后 getList() 仍按原 query.page 请求。（`src/views/onlineTraining/trainingSignList.vue#L644-L646`, `src/views/onlineTraining/trainingSignList.vue#L280-L288`）
- **边界/异常**：点「学习进度」时该行 userId 为空（XhyUtils.isIdEmpty(row?.userId) 为真） → 提示「报名信息不完整」并 return，不打开弹框；即使强行挂载，course-progress 的 requestCourseProgress 也会在 userId 或 courseId 为空时直接 return，不发 /admin/training/student/courseProgress。（`src/views/onlineTraining/trainingSignList.vue#L480-L484`, `src/views/onlineTraining/student/courseProgress.vue#L133-L135`）
- **边界/异常**：打开报名订单抽屉时 requestId 为空，或 /admin/signUp/requestOrder 返回 errno !== 0 → requestId 为空时 XhyUtils.isIdEmpty(requestId) 直接 return、不发请求；接口失败时提示 res.errmsg 后中止，order-detail 抽屉不会打开。（`src/views/onlineTraining/trainingSignList.vue#L413-L416`）
- **边界/异常**：批量发证的二次确认被取消 → catch (e) { return } 直接退出，不请求 /admin/training/batchCreateCert，也不触发 getList()；「更多操作→批量发证」在 signList 为空时整项被禁用，无法进入该方法。（`src/views/onlineTraining/trainingSignList.vue#L656-L659`, `src/views/onlineTraining/trainingSignList.vue#L80-L82`）
- **边界/异常**：导出前的确认框被取消，或可用列集合为空 → $confirm 被取消时 e === 'cancel' 或 'close' 静默返回（不报错）；columnIds 为空时提示「请至少保留一列再导出」并 return，均不会请求 /admin/training/exportUsers。此外 exportUsers 走到网络层 reject 时会落入同一 catch，只执行 console.error（axios 拦截器已全局提示），不会跳转 /dashboard/exportTaskList。（`src/views/onlineTraining/trainingSignList.vue#L436-L455`, `src/plugins/axios.js#L177-L195`）
- **边界/异常**：「换人」时 row.suId 为空 → console.error('没有suId') 后 return，不调用 openChangePersonnelModel，也不打开 answer-edit-vis 的人员选择。（`src/views/onlineTraining/trainingSignList.vue#L496-L500`）
- **边界/异常**：成绩列的渲染与导出双重门槛 → examinationId 为空或当前管理员无 training.examResult 权限时整列不渲染（shouldShowColumn 返回 false）；导出列集合复用同一 shouldShowColumn，因此导出的 Excel 也不会带出成绩列。（`src/views/onlineTraining/trainingSignList.vue#L340-L344`, `src/views/onlineTraining/trainingSignList.vue#L118-L124`, `src/views/onlineTraining/trainingSignList.vue#L439-L441`）
- **边界/异常**：列表接口 /admin/training/trainingUsers 返回 errno !== 0 → 仅提示 res.errmsg 并 return，signList/total 保持上一次的值，moreSearch.getSearchValNum() 也不会被调用。（`src/views/onlineTraining/trainingSignList.vue#L578-L587`）
- **边界/异常**：/admin/signUp/signInfo 请求走到网络层失败（axios 请求层 reject：连接类错误由响应拦截器统一提示「后台不能连接，请检查网络或联系协会易系统管理员」，不会返回 errno !== 0） → getSignUpDetail 的 await 抛出，init 未捕获该 rejection（created 里 this.init() 未 await 也未 catch）：setMoreSearchList() 与 $nextTick 中的首屏列表请求都不执行，页面停在空表格，需用户再触发筛选/分页才会调用 /admin/training/trainingUsers。（`src/views/onlineTraining/trainingSignList.vue#L322-L325`, `src/views/onlineTraining/trainingSignList.vue#L531-L538`, `src/plugins/axios.js#L177-L195`）
- **边界/异常**：批量删除、单条删除、批量发证、修改过期时间、打开订单抽屉等请求走到网络层失败（axios 请求层 reject，连接类错误同样由响应拦截器提示后 reject） → batchDeleteUserClick 的 await batchDeleteUser 抛错，$message.success('删除成功！')、页码计算与 getList() 都不执行，且方法内没有 try/catch（连 $confirm 取消产生的 reject 也无人接管）；deleteUser 内层 deleteUser(param).then 无 catch，接口 reject 时既不提示结果也不刷新（外层 .catch 只吞 confirm 取消）；batchTrainAward 的 trainBatchCreateCert(...).then 无 catch，reject 时 loading 不会关闭、列表不刷新；row-time-change 的 updateApi(params).then 无 catch，reject 时弹框保持打开且不 $emit('updateTime')；openSignUpOrder 的 await requestOrder 无 catch，reject 时订单抽屉不打开，dialogSignUpOrder 返回的 rejected Promise 模板未处理。（`src/views/onlineTraining/trainingSignList.vue#L637-L646`, `src/views/onlineTraining/trainingSignList.vue#L502-L515`, `src/views/onlineTraining/trainingSignList.vue#L671-L687`, `src/views/activity/activityList/sign/rowTimeChange.vue#L92-L96`, `src/views/onlineTraining/trainingSignList.vue#L413-L416`, `src/plugins/axios.js#L177-L195`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：本页交互大量委托给共享组件：more-search（契约登记 8 个接口调用点）、for-sign-up（13 个调用点）、answer-vis（2 个）、order-detail（4 个）、xhy-table/field-table-column/custom-table-column 的列渲染与列配置持久化（custom-table-column 内部 1 个 updateListColumns 调用点）。这些数字是组件的静态接口调用点总数，不等于本页每次进入实际发起的请求数；组件的内部请求与校验不进入本页 callId 清单，本叙述只覆盖本页的挂载方式与回调刷新。（`src/views/onlineTraining/trainingSignList.vue#L69-L73`, `src/views/onlineTraining/trainingSignList.vue#L202-L204`, `src/views/onlineTraining/trainingSignList.vue#L167-L177`）
- **[other]**（`refId=None`）：过期时间写入经由 row-time-change 的 updateFunc（父组件传入 src/api/signUp.js#updateExpireTime，本页 methods 中 L328 也直接引用同一导出），该接口未出现在本页 contract 的 apiCalls 清单中，故只在 userFlows 里按源码说明、不占用任何 callId。（`src/views/onlineTraining/trainingSignList.vue#L328`, `src/views/onlineTraining/trainingSignList.vue#L134-L141`, `src/views/activity/activityList/sign/rowTimeChange.vue#L84-L97`）
- **[runtime_dependent]**（`refId=None`）：本页是否出现在左侧「在线培训」菜单下取决于协会后台是否给当前角色下发 /training/trainingSignList 菜单路径（permission.js 按 res.path 重算 meta.hidden），页面代码本身不做任何判断。（`src/permission.js#L42-L44`, `src/router/index.js#L3020-L3028`）
