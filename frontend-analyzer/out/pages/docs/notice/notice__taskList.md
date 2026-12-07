# `/notice/taskList` — 消息通知 > 任务列表

- **`pageId`**：`notice__taskList` · **菜单域**：`notice` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/notice/task/taskList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L812-L819`

## 一、页面概览

「任务列表」页（/notice/taskList）位于「消息通知 -> 任务列表」，是任务（信息收集、议事表决、会费缴纳）的列表与运营入口。created 阶段调用 GET /admin/task/taskList 拉取分页任务，并按 startTime/endTime 与当前时间在前端派生「待开始/进行中/已结束」状态；表格主体使用共享组件 xhy-table，支持多选批量删除（POST /admin/task/delete）、按任务类型跳转到任务详情或对应的答题/表决页面、对「进行中」任务一键通知代表人/联络人/执行人（POST /admin/task/noticeAll）。本页菜单显隐由后端 res.path 动态计算，但不限制已登录用户通过 URL 直达，也无 meta.adminPerm 级别限制。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「消息通知 -> 任务列表」进入 /notice/taskList；同级的「任务详情」（/notice/taskDetail）由本页「创建任务」「详情」「任务名称」三处跳转进入，属 asyncRouterMap 中 /notice 父路由的子路由。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/notice/taskList`） · 静态隐藏：`False`
- 静态路由表未声明隐藏（staticHidden: false），也未配置 meta.adminPerm，且不在 permission.js 的硬编码隐藏名单内；运行时由 permission.js 第 42-44 行按后端返回的 res.path 重算 child.meta.hidden——后端返回到该路径时左侧菜单显示，未返回时隐藏（该计算只影响左侧导航展示，不影响路由注册）
- 父级「消息通知」的 meta.hidden 由子项是否全部不可见决定（permission.js 第 45-49 行），当所有子路由均被判定隐藏时父级一级菜单一并隐藏

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 白名单内（该白名单仅 /printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList），须通过 getShId()/getAdminId()/getAuthorization() 登录态校验，未登录时 next({path: '/login', query}) 重定向至登录页
- 登录后 loadChamberRoutes 依据后端返回动态路由全量 addRoutes 注册，beforeEach 只在登录态就绪后按 to.matched[].meta.adminPerm 拦截；本路由无 meta.adminPerm，因此不按后端菜单路径拦截 URL 直达

### 2.3 页内控件门控（`uiElementGuards`）
- 「创建任务」按钮与「数量：{{ totalCount }}」统计无条件渲染，无 v-if / :disabled 限制
- 分页器 el-pagination 仅在 totalCount > 0 时渲染（v-if="totalCount > 0"）
- 状态列的消息下拉 el-dropdown 仅在 isOngoing(scope.row) 成立（即 row.status === 'in_progress'）时渲染；下拉项再按 scope.row.executeType === 1 分支：为 1 时展示「通知代表人」「通知联络人」，否则只展示「通知执行人」
- 任务类型列：v-if="scope.row.linkType" 时用 typeMap 映射（18 信息收集、51 议事表决、5 会费缴纳），否则显示「未知类型」；执行对象列用 executeTypeMap 映射（0 用户、1 会员大会、2 理事会、3 专委会、4 用户组、5 专家组），未命中显示「未知」
- 任务名称列整体为 el-button type="text"，点击进入 handleTitleClick；操作列固定右侧「详情」按钮无可见性条件

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 3 条 xhy-api 后端接口契约（GET /admin/task/taskList、POST /admin/task/noticeAll、POST /admin/task/delete），均需经 Spring Security AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装在发包前自动注入 shId / branchId 公共参数并附加 MD5 sign 与 signTimeStamp 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 钩子调用 getTaskList()：先置 loading = true，再以 {shId: this.$getShId(), page: this.currentPage, size: this.pageSize} 调用 getTaskList 请求任务列表（首屏 currentPage = 1、pageSize = 10）；响应后逐行用 formatTime（把 - 替换为 /）解析 startTime/endTime，与 new Date().getTime() 比较派生 row.status，并把时间格式化为展示串（空值显示 '-'），最后写入 tableData 与 totalCount = res?.data?.total || 0。（覆盖 `callId`: notice__taskList__c001__getTaskList）；结果：列表渲染序号/执行对象/任务类型/任务名称/开始结束时间/状态；状态判定规则为：无 startTime 且 endTime 存在时 now > end ? 'finished' : 'in_progress'，否则 now < start 记 'not_started'、now > end 记 'finished'、其余 'in_progress'。 （证据：`src/views/notice/task/taskList.vue#L133-L135`, `src/views/notice/task/taskList.vue#L137-L169`, `src/views/notice/task/taskList.vue#L170-L173`）

## 四、用户核心交互流

### 创建任务（跳转任务详情新建态）（`flow_create_task`）
- **触发入口**：`创建任务` / `@click="createTask"`（`src/views/notice/task/taskList.vue#L5-L8`）
  1. 条件：无条件 → createTask() 直接调用 this.$router.push('/notice/taskDetail')（不带 query，页面据此进入新建态）。 → 结果：跳转到「任务详情」路由的新建任务页面，由该页完成表单填写与 POST /admin/task/create 保存。 （`src/views/notice/task/taskList.vue#L182-L184`）

### 从「详情」进入任务详情编辑态（`flow_edit_task`）
- **触发入口**：`详情` / `@click="editTask(scope.row)"`（`src/views/notice/task/taskList.vue#L79-L86`）
- **前置条件**：列表行存在（totalCount > 0 且已加载 tableData）
  1. 条件：无条件 → editTask(row) 执行 this.$router.push({path: '/notice/taskDetail', query: {id: row.id}})，以任务 ID 作为 query 参数跳转。 → 结果：进入该任务的任务详情页（query.id 决定加载哪个任务的详情数据）。 （`src/views/notice/task/taskList.vue#L185-L190`）

### 点击任务名称按任务类型跳转（`flow_title_jump_by_link_type`）
- **触发入口**：`任务名称（{{ scope.row.title }}）` / `@click="handleTitleClick(scope.row)"`（`src/views/notice/task/taskList.vue#L43-L51`）
- **前置条件**：列表行存在（任务名称列整列为 el-button type=text 的文本按钮，源码未对 title 是否为空做判断，title 为空时按钮为空文本仍可点击）
  1. 条件：仅在 row.linkType === 18（信息收集）成立时 → handleTitleClick 返回 this.$router.push(`/activitySet/answerList?id=${row.linkId}&type=4`)，携带关联问卷 linkId 与固定 type=4。 → 结果：跳转到信息收集对应的答题/回收列表页。 （`src/views/notice/task/taskList.vue#L192-L193`）
  2. 条件：仅在 row.linkType === 51（议事表决）成立时 → handleTitleClick 返回 this.$router.push(`/activitySet/voteMatters?id=${row.linkId}`)。 → 结果：跳转到议事表决事项页。 （`src/views/notice/task/taskList.vue#L194-L195`）
  3. 条件：其余情况（linkType 不是 18 也不是 51，含会费缴纳 5 与未知类型） → 回落到 this.$router.push({path: '/notice/taskDetail', query: {id: row.id}})。 → 结果：进入任务详情页，行为与「详情」按钮一致。 （`src/views/notice/task/taskList.vue#L198-L201`）

### 对进行中任务发送通知（代表人/联络人/执行人）（`flow_notice_executor`）
- **触发入口**：`状态列消息图标下拉（通知代表人 / 通知联络人 / 通知执行人）` / `@command="(command) => handleNotice(command, scope.row)"`（`src/views/notice/task/taskList.vue#L62-L74`）
- **前置条件**：isOngoing(scope.row) 为真，即 row.status === 'in_progress'（下拉图标 v-if="isOngoing(scope.row)"）；下拉项按 scope.row.executeType === 1 分支：为 1（会员大会）时可选 command='1'「通知代表人」或 command='3'「通知联络人」；否则仅 command='1'「通知执行人」；二次确认弹窗 $confirm 点击「确定」
  1. 条件：无条件（command 事件触发后立即执行） → handleNotice(userType, row) 先按 row.executeType === 1 ? (userType === '1' ? '代表人' : '联络人') : '执行人' 计算文案，再 this.$confirm(`确认发送通知给${userTypeText}吗？`, '提示', {type: 'warning'}) 弹二次确认。 → 结果：用户取消时进入 .catch(() => {}) 静默结束，不发起请求；点击「确定」继续下一步。 （`src/views/notice/task/taskList.vue#L217-L223`）
  2. 条件：仅在二次确认被确定后 → 打开全屏 this.$loading({lock: true, text: '发送中...', spinner: 'el-icon-loading', background: 'rgba(0, 0, 0, 0.7)'})，并以 {taskId: row.id, userType, shId: this.$getShId()} 调用 taskNoticeAll 发送通知。（`callId`: notice__taskList__c002__taskNoticeAll） → 结果：请求返回后 loading 关闭；res.errno === 0 时 this.$message.success('通知发送成功')，否则 this.$message.warning(res.errmsg || '通知发送失败')；请求异常时关闭 loading 并 this.$message.error('通知发送失败')。 （`src/views/notice/task/taskList.vue#L224-L245`）

### 多选后批量删除任务（`flow_batch_delete`）
- **触发入口**：`批量删除` / `@click="batchDelete"（xhy-table 的 #batch 插槽内）`（`src/views/notice/task/taskList.vue#L19-L23`）
- **前置条件**：已在表格左侧 selection 列勾选记录（@selection-change="handleSelectionChange" 维护 selectedRowList，选择列带 reserve-selection）；二次确认 $confirm('确认删除选中的任务?') 点击「确定」
  1. 条件：仅在 this.selectedRowList.length 为 0 时（防御性分支：xhy-table 的批量操作栏仅在表格存在选中行时才渲染，未勾选时页面上没有「批量删除」按钮，故正常操作下不可达） → 直接 return this.$message.warning('请选择要删除的记录')，不进入确认框也不发请求。 → 结果：提示先勾选记录，删除流程终止。 （`src/views/notice/task/taskList.vue#L249-L252`, `src/components/xhyTable/xhyTable.vue#L42-L44`）
  2. 条件：仅在已选中记录且 await this.$confirm('确认删除选中的任务?', '提示', {type: 'warning'}) 被确定后 → await taskDelete({ids: this.selectedRowList.map(row => row.id).join(',')})，把选中行 id 以逗号拼接后提交删除。（`callId`: notice__taskList__c003__taskDelete） → 结果：删除成功后 this.$message.success('删除成功')，调用 this.$refs.Table?.clearSelection() 清空勾选、selectedRowList 置空。 （`src/views/notice/task/taskList.vue#L254-L265`）
  3. 条件：仅在删除请求成功（await taskDelete 未抛出）后 → 调用 this.getTaskList() 重新拉取当前页任务列表；但 getTaskList 既未声明 async 也未 return 内部 Promise，源码第 266 行的 await this.getTaskList() 实际等待的是 undefined——刷新请求只是被同步发起（进入方法即把 loading 置 true）而非串行等待，batchDelete 在刷新响应返回前就结束。（`callId`: notice__taskList__c001__getTaskList） → 结果：刷新 GET 异步返回后才整体替换 tableData 与 totalCount，被删除的任务届时才从表格消失；分页器因 totalCount 变化可能整体隐藏或减少页数。若刷新请求因网络/HTTP 异常 reject，该 rejection 没有 catch 接住，loading 会停留在 true。 （`src/views/notice/task/taskList.vue#L266-L269`, `src/views/notice/task/taskList.vue#L137-L169`）

### 任务列表翻页与调整每页条数（`flow_pagination`）
- **触发入口**：`分页器（页码 / 每页条数）` / `@current-change="handlePageChange" @size-change="handleSizeChange"`（`src/views/notice/task/taskList.vue#L90-L99`）
- **前置条件**：totalCount > 0（分页器 v-if="totalCount > 0" 才渲染）
  1. 条件：仅在触发 @current-change 时 → handlePageChange(page) 把 currentPage 改为目标页码后调用 getTaskList()。（`callId`: notice__taskList__c001__getTaskList） → 结果：以 {shId, page: currentPage, size: pageSize} 重新请求并整体替换 tableData 与 totalCount。 （`src/views/notice/task/taskList.vue#L174-L177`）
  2. 条件：仅在触发 @size-change 时 → handleSizeChange(size) 把 pageSize 改为新页大小后调用 getTaskList()。（`callId`: notice__taskList__c001__getTaskList） → 结果：以新的 size 重新请求任务列表（注意源码未把 currentPage 重置为 1，翻页大小变化后仍按原页码查询）。 （`src/views/notice/task/taskList.vue#L178-L181`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `notice__taskList__c001__getTaskList` | getTaskList | `GET /admin/task/taskList` | `11d5efcc635ff14eb3e9f43fa2e5a12b929e25a98157ed8507ed9ceeffc4c0f6` | - | `src/views/notice/task/taskList.vue#L139-L143` |
| `notice__taskList__c002__taskNoticeAll` | handleNotice | `POST /admin/task/noticeAll` | `750f68d7595fdb02721bd391a37b7b862144b029deec0cf19258de0ac8828eab` | - | `src/views/notice/task/taskList.vue#L231-L235` |
| `notice__taskList__c003__taskDelete` | 批量删除 | `POST /admin/task/delete` | `8836af263318f6586724f4377748f603cb033726eddfc3593e5e016b803b00ee` | if (!this.selectedRowList.length) { return this.$message.warning('请选择要删除的记录'); } | `src/views/notice/task/taskList.vue#L261` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `notice__taskList__c001__getTaskList` | `data.list` | `list` | 是 | - | `src/views/notice/task/taskList.vue#L145` |
| `notice__taskList__c001__getTaskList` | `data.total` | `total` | 是 | - | `src/views/notice/task/taskList.vue#L166` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `push` → `notice__taskDetail`（参数：无，`src/views/notice/task/taskList.vue#L183`）
  - `push` → `notice__taskDetail`（参数：id，`src/views/notice/task/taskList.vue#L186-L189`）
  - `push` → ``/activitySet/answerList?id=${row.linkId}&type=4``（参数：无，`src/views/notice/task/taskList.vue#L193`）
  - `push` → ``/activitySet/voteMatters?id=${row.linkId}``（参数：无，`src/views/notice/task/taskList.vue#L195`）
  - `push` → `notice__taskDetail`（参数：id，`src/views/notice/task/taskList.vue#L198-L201`）

## 七、副作用与异常边界

- **[route_navigation]** `notice__taskDetail`：创建任务（createTask）与详情/任务名称回落（editTask、handleTitleClick）均通过 this.$router.push 跳转 /notice/taskDetail，后两者以 query.id 传任务 ID。（`src/views/notice/task/taskList.vue#L182-L190`, `src/views/notice/task/taskList.vue#L198-L201`）
- **[route_navigation]** `/activitySet/answerList?id=${row.linkId}&type=4`：任务 linkType === 18（信息收集）时点击任务名称跳转到答题/回收页，携带关联 linkId 与 type=4。（`src/views/notice/task/taskList.vue#L191-L193`）
- **[route_navigation]** `/activitySet/voteMatters?id=${row.linkId}`：任务 linkType === 51（议事表决）时点击任务名称跳转到议事表决事项页，携带关联 linkId。（`src/views/notice/task/taskList.vue#L194-L195`）
- **[other]** `本地派生字段：row.status / row.startTime / row.endTime`：getTaskList 响应后在前端按当前时间与 startTime/endTime 派生 not_started / in_progress / finished 三态，并把时间串中的 - 换成 / 后展示（空值显示 '-'），不发额外请求。（`src/views/notice/task/taskList.vue#L145-L166`, `src/views/notice/task/taskList.vue#L170-L173`）

- **边界/异常**：/admin/task/taskList 返回 res.errno !== 0 → getTaskList 内 if (res.errno !== 0) return this.$message.warning(res.errmsg)，仅弹出警告即返回；由于 loading = false 写在成功分支末尾，此时 this.loading 保持 true，xhy-table 维持加载态，tableData/totalCount 不更新。（`src/views/notice/task/taskList.vue#L137-L145`, `src/views/notice/task/taskList.vue#L166-L168`）
- **边界/异常**：GET /admin/task/taskList 因网络/HTTP 异常 reject（区别于业务 errno !== 0） → http.get 返回的 Promise 会 reject，而 getTaskList 的 .then 链未写 catch，产生未捕获的 rejection；this.loading 停留在 true（表格维持加载态），tableData/totalCount 保持旧值。翻页、改每页条数与删除后刷新复用同一方法，同样没有兜底。（`src/views/notice/task/taskList.vue#L137-L168`, `src/plugins/axios.js#L325-L351`）
- **边界/异常**：this.selectedRowList.length 为 0（防御性分支） → this.$message.warning('请选择要删除的记录') 并直接 return，不弹确认框、不发 /admin/task/delete。该分支实际不可达：xhy-table 的批量操作栏仅在表格存在选中行时渲染（showBatch = selectedRows.length && $slots.batch.length），未勾选任何记录时页面上不出现「批量删除」按钮。（`src/views/notice/task/taskList.vue#L250-L252`, `src/components/xhyTable/xhyTable.vue#L4-L6`, `src/components/xhyTable/xhyTable.vue#L42-L44`）
- **边界/异常**：批量删除的 $confirm 被取消，或 taskDelete 失败（业务 errno !== 0 / 网络异常） → 两种情况都进入 catch(e)：src/api/task.js 的 taskDelete 经 http.resFn 包装，业务失败时 resFn 先弹出 res.errmsg 的 warning 再 reject，网络异常时 http 封装直接 reject；await 抛出后「删除成功」提示、clearSelection、selectedRowList 清空与列表刷新都不执行，已勾选行保留；catch 内仅当 e !== 'cancel' 时 console.error(e)，$confirm 取消时 e === 'cancel' 静默结束。（`src/views/notice/task/taskList.vue#L254-L269`, `src/api/task.js#L41-L43`, `src/plugins/axios.js#L264-L285`）
- **边界/异常**：任务无 startTime（!start && end 成立） → 状态只按结束时间判定：now > end 记 'finished'，否则记 'in_progress'；无 startTime 的行开始时间列显示 '-'。（`src/views/notice/task/taskList.vue#L147-L164`）
- **边界/异常**：任务 linkType 不在 typeMap（18/51/5）中或为空 → linkType 为空时任务类型列显示「未知类型」，非空但未命中映射时显示空字符串；executeType 未命中 executeTypeMap 时执行对象列显示「未知」。（`src/views/notice/task/taskList.vue#L28-L41`, `src/views/notice/task/taskList.vue#L117-L121`, `src/views/notice/task/taskList.vue#L122-L129`）
- **边界/异常**：任务状态非 in_progress（待开始 / 已结束） → isOngoing(row) 返回 false，状态列不渲染消息下拉图标，无法对该任务发送通知。（`src/views/notice/task/taskList.vue#L62-L63`, `src/views/notice/task/taskList.vue#L214-L216`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：表格主体封装在共享组件 xhy-table 中（本页通过 #batch 插槽放「批量删除」、#column 插槽声明列，并依赖其提供的 $refs.Table.clearSelection()），组件内部未产生页面级接口调用，其工具栏/列渲染与选择行为未展开在本页切片内。（`src/views/notice/task/taskList.vue#L11-L25`, `src/views/notice/task/taskList.vue#L264`）
