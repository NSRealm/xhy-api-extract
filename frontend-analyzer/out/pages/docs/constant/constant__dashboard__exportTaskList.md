# `/dashboard/exportTaskList` — 首页 > 导出列表

- **`pageId`**：`constant__dashboard__exportTaskList` · **菜单域**：`constant` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/home/exportTaskList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L140-L148`

## 一、页面概览

「导出列表」页（/dashboard/exportTaskList）是「首页」布局（/dashboard，component=Home）下显式隐藏的常量路由，用于查看数据导出任务与证书生成任务的执行进度，并发起「全量导出」。路由在静态路由表中声明 meta.hidden: true，后端 res.path 重算菜单不涉及它，左侧导航不展示，但由于需要登录，未登录访问会被 permission.js 重定向到 /login，登录后可直接 URL 直达。页面按 query.taskType（缺省 '1'）在「导出任务 / 证书生成」两个 Tab 间切换列表接口，唯一命中后端契约的接口是全量导出弹窗「确 定」时发起的 POST /admin/backup/allBackUp；证书生成 Tab 的「查看」会携带 certId / certType 跳转 cert__credentials（/cert/credentials）。

## 二、四层权限与入口约束

- **访问入口**：常量路由表中 /dashboard 首页布局下的子路由，路由自身 meta.hidden: true 且父级 /dashboard 亦为 meta.hidden: true，故后台左侧导航不出现该入口。实际入口不止地址栏直达：①首页（/dashboard/home）「待办事项」卡片中的「导出列表」快捷项（src/views/dashboard/dashboard.vue#L489、#L508，点击 goRouter 直接 $router.push 本路由；仅 branchType===3 且命中入会审核入口时以单卡替代列表）；②大量业务页面在导出/证书生成动作成功后 $router.push 到本页，多数 query: {}，证书相关入口携带 query {taskType: 2}（如 src/views/cert/credentials.vue#L1020-L1023、src/components/certComponents/certAutoProduceDouble.vue#L127-L132）；③已登录管理员也可在地址栏直接访问 /dashboard/exportTaskList（可附 ?taskType=1|2）。
- **URL 参数**：taskType：Tab 类型，created 中读取 this.$route.query.taskType || 1 并 String() 归一化，'1' = 导出任务（默认）、'2' = 证书生成；同时作为 el-tabs 的 v-model；证书生成链路（credentials.vue、certAutoProduceDouble.vue）跳转时显式携带 {taskType: 2}，用于直接打开「证书生成」Tab

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`False`（路径：`None`） · 静态隐藏：`True`
- 本路由位于 constantRouterMap 的 /dashboard 布局下，子路由显式声明 meta: { title: '导出列表', hidden: true }（src/router/index.js#L140-L148），父路由 /dashboard 亦声明 meta.hidden: true 与 hiddenChildren: true（src/router/index.js#L89-L101），因此后台左侧导航不渲染该入口
- 该路由不在后端 res.path 重算菜单的范围内（controlledByBackendMenuPath=false），permission.js 只对动态路由按后端返回路径计算 meta.hidden；因此后台菜单如何配置都不会改变它「无导航入口」这一静态事实，也不影响路由注册

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 免登录白名单（白名单为 /printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList，见 src/permission.js#L135）；请求缺少 shId / adminId / Authorization 时 beforeEach 直接 next({path: '/login'}) 跳登录页
- 登录后 loadChamberRoutes 全量 addRoutes 注册动态路由，beforeEach 仅按登录态与 to.matched[].meta.adminPerm 拦截；本路由未配置 meta.adminPerm，也无物理路由裁剪，因此不按后端菜单路径拦截 URL 直达

### 2.3 页内控件门控（`uiElementGuards`）
- 「全量导出」按钮外层 div 受 v-if="taskType === '1'" 控制，仅在「导出任务」Tab 可见；按钮本身还带 v-permission="3"，当 getCurrentAdminLevel()（adminShId === 0 视为 3，否则 Number(isAdmin) || 1）小于 3 时指令会直接从 DOM 移除该按钮
- 表格列按 Tab 分组渲染：Number(taskType) === 1 显示导出任务列（序号/类型/标题/附件大小/状态/创建时间/操作人/操作），Number(taskType) === 2 显示证书生成列（序号/证书类型/已生成数量/总数/状态/创建时间/操作）
- 导出任务行的「下载」是 el-link 且仅当 scope.row.taskStatus === 2 && scope.row.result 时渲染，href 绑定 scope.row.result、target=_blank
- 导出任务状态为 -1（处理失败）且 scope.row.errorMsg 非空时，状态列额外渲染 el-icon-info 提示图标，tooltip 内容为 errorMsg
- 证书生成行的「查看」按钮位于 v-else-if="Number(taskType) === 2" 分支内，仅证书生成 Tab 存在
- 全量导出弹窗「确 定」按钮带 v-preventReClick 指令防止重复提交

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 3 处前端调用点全部命中后端契约（共 3 条路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 中先归一化 Tab 类型：this.taskType = String(this.$route.query.taskType || 1)，即未带 query 时默认 '1'（导出任务）。；结果：页面以「导出任务」Tab 打开；若 URL 带 ?taskType=2 则直接打开「证书生成」Tab，并据此决定后续列表接口与表格列分支。 （证据：`src/views/home/exportTaskList.vue#L283-L284`, `src/views/home/exportTaskList.vue#L3-L9`, `src/views/home/exportTaskList.vue#L222-L226`）
2. **[created]** 条件：无条件（紧随 taskType 赋值同步调用，无 await 阻塞） → this.getList()：先清空 list 并打开 $loading 全屏遮罩，组装 {page, size, shId: this.$getShId()}，再按 let api = Number(this.taskType) === 1 ? getExportTaskList : certAutoImgRecord 选择接口发起分页查询，响应后关闭遮罩并解构 {data: {list, count, total}} 写入 this.list 与 this.total = count || total || 0。该两个列表接口未纳入本页后端契约 apiCalls，故不产生 callId。（覆盖 `callId`: constant__dashboard__exportTaskList__c001__getExportTaskList, constant__dashboard__exportTaskList__c002__certAutoImgRecord）；结果：渲染当前 Tab 的任务列表与总数（total = count || total || 0）；响应返回后先关闭 loading 再解构 res.data，且未判断 errno，业务错误响应若缺少 data 会在 then 中抛 TypeError，此时遮罩已关闭、列表为空；请求 Promise reject 时 then 不执行，$loading 遮罩不会关闭、list 已在请求前清空（详见 edgeCasesAndErrors）。 （证据：`src/views/home/exportTaskList.vue#L295-L316`, `src/views/home/exportTaskList.vue#L13`, `src/views/home/exportTaskList.vue#L132-L142`）

## 四、用户核心交互流

### 刷新当前 Tab 的任务列表（`flow_refresh_list`）
- **触发入口**：`刷新` / `@click="getList"`（`src/views/home/exportTaskList.vue#L14-L21`）
- **前置条件**：页面提示文案：如果任务处于待处理或者处理中状态，请点击刷新按钮进行刷新查看
  1. 条件：无条件 → 点击「刷新」直接复用 getList（组件方法作为事件处理函数），按当前 this.taskType 重新请求列表并保留当前 page / size。 → 结果：列表中处于「待处理 / 处理中」的任务状态被重新拉取刷新（如 taskStatus 由 0/1 变为 2 后可出现下载链接）。 （`src/views/home/exportTaskList.vue#L14-L22`, `src/views/home/exportTaskList.vue#L295-L316`）

### 切换「导出任务 / 证书生成」Tab（`flow_switch_task_tab`）
- **触发入口**：`导出任务 / 证书生成 Tab` / `@tab-click="taskTypeChange"（el-tabs v-model="taskType"）`（`src/views/home/exportTaskList.vue#L3-L9`）
- **前置条件**：taskTypeList 固定为 [{value:'1',label:'导出任务'}, {value:'2',label:'证书生成'}]
  1. 条件：无条件 → taskTypeChange 先把 this.page 重置为 1，再调用 getList()，由 Number(this.taskType) === 1 决定走 getExportTaskList 还是 certAutoImgRecord。 → 结果：列表与列结构整体切换；切到「证书生成」后表格出现证书类型/已生成数量/总数/状态等列与「查看」按钮，「全量导出」按钮随 v-if="taskType === '1'" 消失。 （`src/views/home/exportTaskList.vue#L222-L226`, `src/views/home/exportTaskList.vue#L291-L294`, `src/views/home/exportTaskList.vue#L24-L33`）

### 打开「全量导出」配置弹窗（`flow_open_export_dialog`）
- **触发入口**：`全量导出` / `@click="showExportDialog"`（`src/views/home/exportTaskList.vue#L24-L33`）
- **前置条件**：当前 taskType === '1'（导出任务 Tab），否则按钮外层 div 不渲染；v-permission="3"：getCurrentAdminLevel() >= 3 才保留按钮（4 技术支持 / 3 超管，2 高级管理、1 普通管理会被移除）
  1. 条件：无条件 → showExportDialog 将 this.exportDialogVisible 置 true，并把 this.exportForm 重置为 {exportOptions: [], dateRange: []}，弹窗内按 4 个分组（信息发布 / 用户数据 / 活动数据 / 财务数据）渲染 16 个导出选项复选框与「筛选时间」区间选择器。 → 结果：弹窗以全未勾选、时间区间清空的状态打开，等待用户勾选导出范围。 （`src/views/home/exportTaskList.vue#L148-L182`, `src/views/home/exportTaskList.vue#L235-L272`, `src/views/home/exportTaskList.vue#L334-L340`）

### 提交全量导出任务（`flow_submit_full_export`）
- **触发入口**：`确 定` / `@click="handleExport"（带 v-preventReClick 防重复点击）`（`src/views/home/exportTaskList.vue#L185`）
- **前置条件**：至少勾选一个导出选项，否则 handleExport 首行 if (this.exportForm.exportOptions.length === 0) 直接 warning『请至少选择一个导出选项』后 return；已选择筛选时间区间，否则 if (!this.exportForm.dateRange || this.exportForm.dateRange.length !== 2) 会 warning『请选择筛选时间范围』后 return
  1. 条件：无条件（两次前置校验均通过） → 组装 params = {shId: this.$getShId(), startTime: dateRange[0], endTime: dateRange[1]}，再用 exportOptionKeys 遍历 16 个选项键，把 params[key] = this.exportForm.exportOptions.includes(key) 展开成布尔开关一并提交。 → 结果：所有未勾选的导出项显式传 false、已勾选传 true，后端 DataBackUpDto 据此决定打包哪些数据域。 （`src/views/home/exportTaskList.vue#L353-L360`, `src/views/home/exportTaskList.vue#L275-L282`）
  2. 条件：无条件 → 调用 src/api/activity.js#allBackUp 发起 POST /admin/backup/allBackUp（application/json），提交上述 params。（`callId`: constant__dashboard__exportTaskList__c003__allBackUp） → 结果：后端登记一个新的导出任务。errno === 0 时提示『导出任务已创建』、关闭弹窗并调用 this.getList()；注意 getList 不重置 page，列表按当前页码/条数刷新，若当前不在第 1 页，需要先切回第 1 页才能看到新任务。errno !== 0 时 warning(res.errmsg) 且弹窗保持打开、不刷新列表。 （`src/views/home/exportTaskList.vue#L362-L372`, `src/views/home/exportTaskList.vue#L208-L214`）

### 取消全量导出弹窗（`flow_cancel_export_dialog`）
- **触发入口**：`取 消` / `@click="exportDialogVisible = false"`（`src/views/home/exportTaskList.vue#L184`）
- **前置条件**：全量导出弹窗处于打开状态
  1. 条件：无条件 → 直接把 this.exportDialogVisible 置 false 关闭弹窗，不发起任何请求，已勾选的 exportOptions 与 dateRange 保留到下次 showExportDialog 重置。 → 结果：弹窗关闭，列表数据不变。 （`src/views/home/exportTaskList.vue#L184`, `src/views/home/exportTaskList.vue#L334-L339`）

### 查看证书生成任务明细（`flow_view_cert_task`）
- **触发入口**：`查看` / `@click="viewCertList(scope.row.certId, scope.row.certType)"`（`src/views/home/exportTaskList.vue#L121-L126`）
- **前置条件**：当前 Tab 为「证书生成」（Number(taskType) === 2 分支才渲染该按钮）
  1. 条件：仅在 certType 与 certId 均非空时继续（if (!certType || !certId) return） → this.$router.push({path: '/cert/credentials', query: {certId, certType}})，携带证书 ID 与证书类型跳转证书明细页。 → 结果：路由切换到 /cert/credentials?certId=...&certType=...；目标页 created 读取 query.certId / query.certType，选中对应证书模板与人员/单位 Tab 后展示该模板下的发证明细列表。 （`src/views/home/exportTaskList.vue#L317-L326`, `src/views/cert/credentials.vue#L417-L420`）

### 列表翻页与切换每页条数（`flow_pagination`）
- **触发入口**：`el-pagination（total, sizes, prev, pager, next）` / `@size-change="handleSizeChange" / @current-change="handleCurrentChange"`（`src/views/home/exportTaskList.vue#L132-L142`）
- **前置条件**：列表已有数据（total 由接口 count || total 赋值）
  1. 条件：无条件 → size-change 时 handleSizeChange(val) 写 this.size = val 后调用 getList()；current-change 时 handleCurrentChange() 不接收页码参数（page 由 :current-page.sync 已双向写入）直接调用 getList()。 → 结果：按新的页码/条数重新请求并渲染当前 Tab 的列表。 （`src/views/home/exportTaskList.vue#L132-L142`, `src/views/home/exportTaskList.vue#L327-L333`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `constant__dashboard__exportTaskList__c001__getExportTaskList` | 刷新 | `GET /admin/home/exportTaskList` | `37fb63156e2fdc93228bc2857d09d4ef46ef7be73fe0d74523a05ed8ba42e2a1` | if (Number(this.taskType) === 1) | `src/views/home/exportTaskList.vue#L310` |
| `constant__dashboard__exportTaskList__c002__certAutoImgRecord` | 刷新 | `GET /admin/cert/certAutoImg/record` | `26f9673818ea6714c831285b7d37224d51bb54cd2affc7e86e1ef83c83c9ed81` | else of if (Number(this.taskType) === 1) | `src/views/home/exportTaskList.vue#L310` |
| `constant__dashboard__exportTaskList__c003__allBackUp` | 确 定 | `POST /admin/backup/allBackUp` | `522de4d52359973c8c5665433ab1a39f78ffe23c7e66d8d87a3d8f3f24fa37db` | if (this.exportForm.exportOptions.length === 0) { this.$message.warning('请至少选择一个导出选项'); return; ; if (!this.exportForm.dateRange \|\| this.exportForm.dateRange.length !== 2) { thi... | `src/views/home/exportTaskList.vue#L362` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `cert__credentials`（参数：certId, certType，`src/views/home/exportTaskList.vue#L319-L325`）

## 七、副作用与异常边界

- **[api_mutation]** `/admin/backup/allBackUp`：「全量导出」弹窗「确 定」提交 16 个数据域布尔开关 + 时间区间，后端登记一个新的导出任务并异步打包。（`src/views/home/exportTaskList.vue#L362-L369`）
- **[external_link]** `任务结果附件 URL（scope.row.result，新窗口打开）`：导出任务处理成功（taskStatus === 2）且 result 非空时，操作列渲染 el-link href=结果地址、target=_blank 供下载附件，本页不额外发请求。（`src/views/home/exportTaskList.vue#L82-L93`）
- **[route_navigation]** `cert__credentials`：证书生成 Tab 点击「查看」携带 certId / certType 跳转 /cert/credentials。（`src/views/home/exportTaskList.vue#L319-L325`）

- **边界/异常**：全量导出未勾选任何导出选项就点「确 定」 → handleExport 首行判断 exportOptions.length === 0，warning『请至少选择一个导出选项』并 return，不发起 /admin/backup/allBackUp。（`src/views/home/exportTaskList.vue#L342-L346`）
- **边界/异常**：已勾选导出选项但未选择筛选时间，或选择的时间数组长度不为 2 → warning『请选择筛选时间范围』并 return；注意此处 startTime / endTime 取 dateRange[0] / dateRange[1]，未做二次时区或格式转换。（`src/views/home/exportTaskList.vue#L348-L357`）
- **边界/异常**：/admin/backup/allBackUp 返回 errno !== 0，或请求链路异常被 Promise 捕获 → errno !== 0 时 warning(res.errmsg) 且弹窗不关闭、不刷新列表；进入 catch 分支时 message.error(err.message || '导出失败')。（`src/views/home/exportTaskList.vue#L362-L372`）
- **边界/异常**：证书生成行数据缺失 certId 或 certType 时点「查看」 → if (!certType || !certId) return，静默中止、不跳转 /cert/credentials。（`src/views/home/exportTaskList.vue#L317-L319`）
- **边界/异常**：列表接口返回的 taskStatus / proceedStatus 不在 statusMap / certStatusMap 的键内，或接口返回体缺少 data → 模板用 statusMap[scope.row.taskStatus].text 直接取属性，未命中键时渲染阶段会抛 TypeError；同理 getList 中直接解构 res.data.list 也未做 errno 与空值保护，接口异常时列表保持为空。（`src/views/home/exportTaskList.vue#L62-L79`, `src/views/home/exportTaskList.vue#L109-L117`, `src/views/home/exportTaskList.vue#L310-L315`）
- **边界/异常**：列表接口 getExportTaskList / certAutoImgRecord 请求被 reject（网络异常、HTTP 错误，或 401/556 会话失效） → getList 只注册了 .then、没有 .catch：loading.close() 不会执行，$loading({lock: true}) 的全屏遮罩一直停留（页面被遮罩锁住，需刷新恢复）；this.list 已在发起请求前清空、total 保留旧值，并产生未捕获 rejection（axios 响应拦截器会先弹出『后台不能连接…』或触发『登录过期』清理提示）。（`src/views/home/exportTaskList.vue#L295-L316`, `src/views/home/exportTaskList.vue#L310-L315`, `src/plugins/axios.js#L177-L196`）

## 八、待核实项与不确定性

- 无显式不确定项。
