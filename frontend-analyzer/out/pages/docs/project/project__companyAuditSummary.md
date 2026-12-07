# `/project/companyAuditSummary` — 项目评审 > 单位审核汇总表

- **`pageId`**：`project__companyAuditSummary` · **菜单域**：`project` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/project/declaration/companyAuditSummary.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3449-L3456`

## 一、页面概览

「单位审核汇总表」页（/project/companyAuditSummary）位于「项目评审 -> 单位审核汇总表」，按申报主题与「单位审核」节点聚合展示各审核单位的汇总表提交情况（后端分页）并支持单位名/状态筛选、批量打包下载与汇总模版配置。该路由是 asyncRouterMap 动态路由，左侧菜单显隐由 permission.js 按后端 res.path 动态重算，但不限制已登录用户的地址栏直达，也无 adminPerm 级限制。created 校验 query 的 declarationId 与 nodeId 后按 await 串行执行 /admin/declaration/detail、/admin/process/getNodesByTemplateId、/admin/declaration/companySummary/page（筛关键字时先经 /admin/user/manage/getCompanyList 换出 companyIds）；批量下载提交 POST /admin/declaration/companySummary/batchDownload 后跳转 constant__dashboard__exportTaskList，汇总模版配置打开共享弹窗 companySummaryTemplateDialog。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「项目评审 -> 单位审核汇总表」进入 /project/companyAuditSummary（该菜单项是否显示由后端 res.path 决定，见 menuVisibilityRules）；站内唯一带参入口是项目申报记录页（/project/declarationRecord）顶部的流程节点进度条组件 NodeStatusTrack（v-if="allNodes.length"）：对 type === 'companyAudit' 的节点渲染「管理」按钮（悬浮提示「单位审核汇总表」），点击后 onManage(node) → goToCompanyAuditSummary(node) 以 {path: '/project/companyAuditSummary', query: {declarationId: this.declarationId, nodeId: node.id}} push 进入本页；URL 参数缺失时页面只给提示不发请求。
- **URL 参数**：declarationId=申报主题 ID，取自 this.$route.query.declarationId，用于详情、汇总表分页与批量下载；nodeId=「单位审核」环节节点 ID，取自 this.$route.query.nodeId，用于节点名称定位、列表过滤与批量下载范围

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/project/companyAuditSummary`） · 静态隐藏：`False`
- 该路由是 asyncRouterMap 中 /project 的子路由（path: 'companyAuditSummary'，meta 仅声明 title「单位审核汇总表」），没有 meta.adminPerm、没有静态 hidden，也不在 permission.js 的硬编码隐藏名单内
- 运行时由 permission.js 第 42–44 行按后端返回的 res.path 重算子菜单 meta.hidden：后端返回该路径时左侧菜单显示，未返回时该菜单项隐藏（此判定只影响左侧导航显隐）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由未列入 permission.js 第 135 行的 whiteList（['/printf', '/certAutoForNode', '/member-view-iframe', '/audit-user-iframe', '/subFormList']）；缺少 shId / adminId / Authorization 时，beforeEach 第 160–168 行会重定向到 /login（hiddenXhy 为 1 时附带 type=1）
- 登录后由 loadChamberRoutes 一次性 router.addRoutes 全量注册动态路由；beforeEach 第 170–178 行只按登录态与 to.matched[].meta.adminPerm 拦截，本路由没有 adminPerm，因此不影响已登录用户的地址栏直达（后端菜单路径只作用于第一层菜单显隐）

### 2.3 页内控件门控（`uiElementGuards`）
- 「批量下载」按钮带 `:disabled="!stat.submittedCount"`，只有统计卡「已提交汇总表」大于 0 时可点，点击态另有 :loading="batchDownloadLoading"
- 副标题 `v-if="declarationTitle"`，申报主题标题为空时整行不渲染；主标题由 pageTitle 计算：有节点名时「{节点名} · 汇总表」，否则「单位审核 · 汇总表」
- 「汇总表」列的文件名链接仅在 `row.submitted && row.fileName` 时渲染；「操作」列的「查看」按钮仅在 `row.submitted` 时渲染
- 统计卡三项取自 computed statCards：审核单位 companyCount、已提交汇总表 submittedCount、待提交 unsubmittedCount，缺值时模板用 `stat[item.key] || 0` 兜底为 0
- 状态下拉固定三项：全部状态（value=''）、已提交（:value="1"）、待提交（:value="2"）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联 5 条后端接口契约（/admin/declaration/detail、/admin/process/getNodesByTemplateId、/admin/declaration/companySummary/page、/admin/user/manage/getCompanyList、POST /admin/declaration/companySummary/batchDownload），跨 xhy-declare-service 与 xhy-api 两类服务，均由 org.springframework.security.web.authentication.AuthenticationFilter 与 com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；全局 Axios 自动注入 shId / branchId 并计算 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（先读 query 再做参数校验） → 从 this.$route.query 取 {declarationId, nodeId} 并赋给同名 data（空值回落 ''），随后判断 `XhyUtils.isIdEmpty(this.declarationId) || XhyUtils.isIdEmpty(this.nodeId)`：任一为空则提示「缺少申报主题或审核环节参数，请从申报记录页重新进入」并直接 return。；结果：参数齐备时进入初始化；参数缺失时 created 提前结束，getDeclarationInfo / getNodeName / getList 全部不执行，页面只剩标题与空表格、且不会发起任何接口调用。 （证据：`src/views/project/declaration/companyAuditSummary.vue#L197-L205`）
2. **[created]** 条件：仅在参数校验通过后 → 把 `debounce(() => this.search(), 500)` 赋给实例属性 this.debouncedSearch（供「审核单位名称」输入即查用），随后调用 this.init()。；结果：输入框获得 500ms 防抖查询能力；初始化链条开始执行。 （证据：`src/views/project/declaration/companyAuditSummary.vue#L206-L208`, `src/views/project/declaration/companyAuditSummary.vue#L336-L338`）
3. **[created]** 条件：无条件（init 内第一段 `await this.getDeclarationInfo()`） → getDeclarationInfo() 调用 getDeclarationDetail({id: this.declarationId}) 请求 GET /admin/declaration/detail，成功后取 declaration.title 写入 declarationTitle、取 declaration.processTemplateId 写入 processTemplateId。（覆盖 `callId`: project__companyAuditSummary__c001__getDeclarationDetail）；结果：头部副标题展示申报主题标题；processTemplateId 决定下一步是否查询节点列表。errno 非 0 时提示 res.errmsg || '获取申报主题失败' 并 return，异常走 $message.error('获取申报主题失败')。 （证据：`src/views/project/declaration/companyAuditSummary.vue#L214-L218`, `src/views/project/declaration/companyAuditSummary.vue#L223-L237`）
4. **[created]** 条件：仅在 `if (!this.processTemplateId) return;` 不成立时（init 内第二段 `await this.getNodeName()`） → getNodeName() 以 {shId: this.$getShId(), templateId: this.processTemplateId} 调用 getNodesByTemplateId 请求 GET /admin/process/getNodesByTemplateId，并在 `res.errno === 0` 时用 `find(item => String(item.id) === String(this.nodeId))` 命中当前节点，取其 name 写入 nodeName。（覆盖 `callId`: project__companyAuditSummary__c002__getNodesByTemplateId）；结果：命中时 pageTitle 变为「{节点名} · 汇总表」；详情未返回 processTemplateId 时直接跳过该请求，errno 非 0 时静默 return（本条无用户提示）。 （证据：`src/views/project/declaration/companyAuditSummary.vue#L214-L218`, `src/views/project/declaration/companyAuditSummary.vue#L239-L255`）
5. **[created]** 条件：无条件（init 内第三段 `await this.getList()`） → getList() 先置 tableLoading=true，`await this.resolveCompanyIds()`（首屏关键字为空，直接清空 resolvedKeyword / resolvedCompanyIds 并返回 []，因此首屏不会请求单位列表），再组装 {declarationId, nodeId, page: 1, size: 10}；`if (companyIds?.length)` 时把数组以逗号拼接写入 params.companyIds；`params.status = this.statusFilter === '' ? 0 : this.statusFilter`；请求 GET /admin/declaration/companySummary/page 后回填 stat / list / total。（覆盖 `callId`: project__companyAuditSummary__c003__companySummaryPage）；结果：统计卡（审核单位 / 已提交汇总表 / 待提交）、表格与分页器就绪；errno 非 0 提示 res.errmsg || '获取汇总表列表失败'，异常提示「获取汇总表列表失败」，finally 复位 tableLoading。 （证据：`src/views/project/declaration/companyAuditSummary.vue#L214-L218`, `src/views/project/declaration/companyAuditSummary.vue#L261-L295`）

## 四、用户核心交互流

### 按审核单位名称或提交状态筛选汇总表（`flow_search`）
- **触发入口**：`「审核单位名称」输入框 / 状态下拉（全部状态、已提交、待提交）` / `@input="onKeywordInput"、@keyup.enter.native="search"、@clear="search"、el-select @change="search"`（`src/views/project/declaration/companyAuditSummary.vue#L25-L41`）
- **前置条件**：输入框带 clearable 与 maxlength="50"，placeholder 为「审核单位名称」；状态下拉的三项固定为 全部状态（value=''）/ 已提交（1）/ 待提交（2）
  1. 条件：无条件（键入字符触发 @input） → onKeywordInput() 调用 this.debouncedSearch()，即 created 阶段用 debounce(fn, 500) 生成的 500ms 防抖函数，停顿 500ms 后才执行一次 this.search()；回车（@keyup.enter.native）与清空（@clear）则跳过防抖直接调用 search()。 → 结果：连续输入只触发一次查询，避免逐字符请求；回车/清空立即查询。 （`src/views/project/declaration/companyAuditSummary.vue#L32-L34`, `src/views/project/declaration/companyAuditSummary.vue#L207`, `src/views/project/declaration/companyAuditSummary.vue#L336-L338`）
  2. 条件：无条件 → search() 先把 this.page 重置为 1，再调用 getList() 查询第一页；状态筛选变化（el-select @change）与回车同样走这条路径。 → 结果：筛选条件变化后总从第一页开始展示，不会停留在越界页码。 （`src/views/project/declaration/companyAuditSummary.vue#L37-L41`, `src/views/project/declaration/companyAuditSummary.vue#L340-L346`）
  3. 条件：仅在 `String(this.companyNameKeyword || '').trim()` 非空、且该关键字与 this.resolvedKeyword 不同（关键字相同则直接返回缓存的 this.resolvedCompanyIds，不再请求） → resolveCompanyIds() 以 {shId: this.$getShId(), keyword, page: 1, size: 50} 请求 GET /admin/user/manage/getCompanyList，取返回 data.list 的 companyId 并过滤空值；无匹配时返回 [-1]（避免退化为全量查询），异常时提示「搜索审核单位失败」并同样返回 [-1]。（`callId`: project__companyAuditSummary__c004__getCompanyList） → 结果：把本次关键字解析成单位 ID 数组并缓存到 resolvedKeyword / resolvedCompanyIds，翻页时可直接复用。 （`src/views/project/declaration/companyAuditSummary.vue#L297-L331`）
  4. 条件：无条件（getList 内 `await this.resolveCompanyIds()` 之后） → 组装 {declarationId, nodeId, page: this.page, size: this.size}；`if (companyIds?.length)` 时把数组以逗号拼接写入 params.companyIds；`params.status = this.statusFilter === '' ? 0 : this.statusFilter`；请求 GET /admin/declaration/companySummary/page，成功后回填 this.stat = data.stat || {}、this.list = data.list || []、this.total = Number(data.total) || 0，并把 companyIds 存入 this.currentCompanyIds 供批量下载复用。（`callId`: project__companyAuditSummary__c003__companySummaryPage） → 结果：列表按关键字对应的单位集合与状态过滤刷新，统计卡随之更新；errno 非 0 提示 res.errmsg || '获取汇总表列表失败' 并 return。 （`src/views/project/declaration/companyAuditSummary.vue#L261-L288`）

### 翻页或调整每页条数（`flow_paginate`）
- **触发入口**：`分页器（total / sizes / prev / pager / next）` / `@size-change="search" 与 @current-change="getList"`（`src/views/project/declaration/companyAuditSummary.vue#L103-L113`）
  1. 条件：无条件 → 切换每页条数走 @size-change → search()（先把 page 重置为 1）；翻页走 @current-change → getList()（沿用当前 page）。两条路径都会再次执行 resolveCompanyIds()（关键字未变时命中缓存不重复请求单位列表），再请求 GET /admin/declaration/companySummary/page。（`callId`: project__companyAuditSummary__c003__companySummaryPage） → 结果：按新分页参数刷新列表与统计卡；可选条数来自全局混入 commonMixins 的 pageSizeArrayMixin，值为 [10, 20, 50, 100]。 （`src/views/project/declaration/companyAuditSummary.vue#L103-L113`, `src/common/mixins/commonMixins.js#L9`, `src/main.js#L63`）

### 配置（上传/替换/删除）汇总表模版（`flow_open_template_dialog`）
- **触发入口**：`汇总模版配置` / `@click="openTemplateDialog"`（`src/views/project/declaration/companyAuditSummary.vue#L45`）
- **前置条件**：按钮无 disabled / v-if 限制，任何已进入本页的用户都可点击
  1. 条件：无条件 → openTemplateDialog() 把 this.templateDialogVisible 置为 true，通过 `:visible.sync` 打开共享弹窗 company-summary-template-dialog（comp__components__declaration__companySummaryTemplateDialog），并把 :declaration-id / :node-id 与 @refresh="getList" 传入。 → 结果：弹出「汇总模版配置」对话框，展示当前环节已配置模版的文件名与上传时间（未配置时显示「该审核环节还没有配置汇总表模版」）。 （`src/views/project/declaration/companyAuditSummary.vue#L45`, `src/views/project/declaration/companyAuditSummary.vue#L115-L121`, `src/components/declaration/companySummaryTemplateDialog.vue#L9-L21`）
  2. 条件：仅在组件内 watch.visible 的 handler 收到 value 为 true 时（该 watch 带 immediate，初始 false 不加载） → 弹窗内部 loadTemplate() 在 `if (!this.nodeId) return;` 之后请求汇总表模版详情并写入 template（该请求属共享组件内部调用，不计入本页 callId）。 → 结果：弹窗区显示当前模版或空态提示。 （`src/components/declaration/companySummaryTemplateDialog.vue#L87-L120`）
  3. 条件：仅在弹窗内选择文件并通过 beforeUpload 的 .docx 校验后 → handleUpload 先用 cosUploadFileObj({filePath: file, typeName: 'doc', type: 'file'}) 上传到 COS，再用 {declarationId, nodeId, docName, docUrl} 保存模版绑定，成功后重新 loadTemplate() 并 $emit('refresh') 通知父页。 → 结果：模版被上传或覆盖，按钮文案随 template 有无在「上传模版」与「重新上传」之间切换；保存失败提示 res.errmsg || '保存失败'。 （`src/components/declaration/companySummaryTemplateDialog.vue#L127-L167`）
  4. 条件：仅在点击「删除」并在 $confirm 弹窗中确认后（取消则直接 return，不调用删除接口） → confirmDelete() 调用删除模版接口，成功后提示「删除成功」、置 this.template = null 并 $emit('refresh')。 → 结果：该审核环节回到未配置模版状态，父页收到 refresh 后刷新看板。 （`src/components/declaration/companySummaryTemplateDialog.vue#L196-L220`）
  5. 条件：仅在弹窗 $emit('refresh') 触发父页 `@refresh="getList"` 时 → 父页直接调用 getList() 重新请求 GET /admin/declaration/companySummary/page 刷新统计卡与列表（可能先经 resolveCompanyIds 命中缓存）。（`callId`: project__companyAuditSummary__c003__companySummaryPage） → 结果：模版保存/删除后看板数据同步刷新。 （`src/views/project/declaration/companyAuditSummary.vue#L115-L121`, `src/views/project/declaration/companyAuditSummary.vue#L261-L295`）

### 批量打包下载汇总表（`flow_batch_download`）
- **触发入口**：`批量下载` / `@click="batchDownload"（按钮带 :disabled="!stat.submittedCount" 与 :loading="batchDownloadLoading"）`（`src/views/project/declaration/companyAuditSummary.vue#L46-L51`）
- **前置条件**：stat.submittedCount 为真时按钮才可点（`:disabled="!stat.submittedCount"`）；是否勾选表格行（@selection-change="handleSelectionChange" 写入 selectedRows，computed selectedCompanyIds 过滤空 companyId）决定下载范围
  1. 条件：无条件（点击后先做前置校验） → batchDownload() 先判断 `if (!this.stat.submittedCount)`，成立时提示「暂无已提交的汇总表」并直接 return，不发起导出请求。 → 结果：没有已提交汇总表时不会提交导出任务。 （`src/views/project/declaration/companyAuditSummary.vue#L372-L376`）
  2. 条件：无条件 → 组装 {declarationId, nodeId}；`const batchCompanyIds = this.selectedCompanyIds.length ? this.selectedCompanyIds : this.currentCompanyIds`，非空时写入 params.companyIds（勾选优先，否则复用当前筛选已解析的单位），然后 POST /admin/declaration/companySummary/batchDownload 提交异步打包任务。（`callId`: project__companyAuditSummary__c005__batchDownloadCompanySummary） → 结果：后端受理导出任务；errno 非 0 时提示 res.errmsg || '提交导出任务失败' 并 return，finally 复位 batchDownloadLoading。 （`src/views/project/declaration/companyAuditSummary.vue#L377-L393`, `src/views/project/declaration/companyAuditSummary.vue#L399-L401`）
  3. 条件：仅在 batchDownloadCompanySummary 返回 errno === 0 时 → 提示「导出任务已提交，请到导出列表下载」，并执行 this.$router.push({path: '/dashboard/exportTaskList', query: {}}) 跳转 constant__dashboard__exportTaskList 页面下载打包结果。 → 结果：离开当前页进入导出任务列表，用户在其中下载异步打包好的汇总表压缩包。 （`src/views/project/declaration/companyAuditSummary.vue#L394-L395`）

### 预览某单位已提交的汇总表（`flow_preview_file`）
- **触发入口**：`汇总表文件名 / 查看` / `@click="previewFile(row)"（文件名链接 v-if="row.submitted && row.fileName"，操作列「查看」v-if="row.submitted"）`（`src/views/project/declaration/companyAuditSummary.vue#L74-L82`, `src/views/project/declaration/companyAuditSummary.vue#L94-L100`）
- **前置条件**：「汇总表」列的文件名链接仅在 `row.submitted && row.fileName` 时渲染；操作列「查看」仅在 `row.submitted` 时渲染
  1. 条件：仅在 `if (!row?.fileUrl)` 不成立（row.fileUrl 有值）时 → previewFile(row) 执行 window.open(row.fileUrl, '_blank')，在新窗口打开该单位已提交的盖章汇总表；row.fileUrl 缺失时提示「该单位还没有提交汇总表」并 return。 → 结果：新窗口预览/下载汇总表文件，当前页不做跳转。 （`src/views/project/declaration/companyAuditSummary.vue#L356-L366`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返 回` / `@click="returnBack()"`（`src/views/project/declaration/companyAuditSummary.vue#L9`）
  1. 条件：无条件 → returnBack() 执行 this.$router.go(-1) 回退浏览器历史，返回进入本页之前的页面（本路由 keepAlive=false，返回后页面状态不保留）。 → 结果：回到上一页；无历史可退时停留在原页。 （`src/views/project/declaration/companyAuditSummary.vue#L9`, `src/views/project/declaration/companyAuditSummary.vue#L411-L416`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `project__companyAuditSummary__c001__getDeclarationDetail` | getDeclarationInfo | `GET /admin/declaration/detail` | `c66bc9c8e6b0c75895319fb94cb842d7f65d7c742d515160b7439bd88ef37411` | - | `src/views/project/declaration/companyAuditSummary.vue#L225` |
| `project__companyAuditSummary__c002__getNodesByTemplateId` | getNodeName | `GET /admin/process/getNodesByTemplateId` | `1ef0f882a5bf1819e8439bee140c5f97fb8646cf9acad59a9855ec51bcf2dc6c` | if (!this.processTemplateId) return; | `src/views/project/declaration/companyAuditSummary.vue#L245-L248` |
| `project__companyAuditSummary__c003__companySummaryPage` | 初始化/加载 | `GET /admin/declaration/companySummary/page` | `10267e9b3e38640711703deb934b0f701456cc11d081f319afa57d8af82ae109` | - | `src/views/project/declaration/companyAuditSummary.vue#L280` |
| `project__companyAuditSummary__c004__getCompanyList` | resolveCompanyIds | `GET /admin/user/manage/getCompanyList` | `edf829adf48ab19ac910063c25cfd5fdd29d791f6b4f6395d84b462d46ab7679` | if (!keyword) { this.resolvedKeyword = ''; this.resolvedCompanyIds = []; return []; } ; if (keyword === this.resolvedKeyword) { return this.resolvedCompanyIds; } | `src/views/project/declaration/companyAuditSummary.vue#L312-L317` |
| `project__companyAuditSummary__c005__batchDownloadCompanySummary` | 批量下载 | `POST /admin/declaration/companySummary/batchDownload` | `3bf7c0d1a807726a8040e5f51c9d004742c38e46b2d4e86a5d072b59c96a4bfd` | if (!this.stat.submittedCount) { this.$message.warning('暂无已提交的汇总表'); return; } | `src/views/project/declaration/companyAuditSummary.vue#L389` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `project__companyAuditSummary__c001__getDeclarationDetail` | `data.title` | `title` | 是 | - | `src/views/project/declaration/companyAuditSummary.vue#L231` |
| `project__companyAuditSummary__c001__getDeclarationDetail` | `data.processTemplateId` | `processTemplateId` | 是 | - | `src/views/project/declaration/companyAuditSummary.vue#L232` |
| `project__companyAuditSummary__c003__companySummaryPage` | `data.stat` | `stat` | 是 | - | `src/views/project/declaration/companyAuditSummary.vue#L286` |
| `project__companyAuditSummary__c003__companySummaryPage` | `data.list` | `list` | 是 | - | `src/views/project/declaration/companyAuditSummary.vue#L287` |
| `project__companyAuditSummary__c003__companySummaryPage` | `data.total` | `total` | 是 | - | `src/views/project/declaration/companyAuditSummary.vue#L288` |
| `project__companyAuditSummary__c004__getCompanyList` | `data.list` | `list` | 是 | - | `src/views/project/declaration/companyAuditSummary.vue#L318` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__declaration__companySummaryTemplateDialog`（`src/components/declaration/companySummaryTemplateDialog.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `window_open` → `row.fileUrl`（参数：无，`src/views/project/declaration/companyAuditSummary.vue#L365`）
  - `push` → `constant__dashboard__exportTaskList`（参数：无，`src/views/project/declaration/companyAuditSummary.vue#L395`）
  - `go` → `-1`（参数：无，`src/views/project/declaration/companyAuditSummary.vue#L415`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__declaration__companySummaryTemplateDialog`：「汇总模版配置」通过 :visible.sync 打开共享弹窗 company-summary-template-dialog，弹窗内部负责模版查询/上传（COS）/保存/删除，并在成功时 $emit('refresh') 触发父页 getList()。（`src/views/project/declaration/companyAuditSummary.vue#L115-L121`, `src/components/declaration/companySummaryTemplateDialog.vue#L87-L96`）
- **[api_mutation]** `POST /admin/declaration/companySummary/batchDownload`：以 {declarationId, nodeId, companyIds} 提交异步打包导出任务（companyIds 依表格勾选或当前筛选范围决定），成功后跳转导出任务列表。（`src/views/project/declaration/companyAuditSummary.vue#L379-L395`）
- **[route_navigation]** `/dashboard/exportTaskList（constant__dashboard__exportTaskList）`：批量下载提交成功后 $router.push 跳转导出任务列表页下载打包结果。（`src/views/project/declaration/companyAuditSummary.vue#L395`）
- **[external_link]** `window.open(row.fileUrl, '_blank')`：点击「汇总表」文件名或操作列「查看」时在新窗口打开该单位的盖章汇总表文件。（`src/views/project/declaration/companyAuditSummary.vue#L356-L366`）
- **[other]** `debounce 500ms（this.debouncedSearch）`：「审核单位名称」输入即查由 debounce(fn, 500) 生成的防抖函数控制，连续输入只在停顿 500ms 后查询一次；回车与清空绕过防抖立即查询。（`src/views/project/declaration/companyAuditSummary.vue#L206-L208`, `src/views/project/declaration/companyAuditSummary.vue#L336-L338`）
- **[route_navigation]** `router.go(-1)（返回上一页）`：「返 回」按钮调用 returnBack() 执行浏览器历史回退。（`src/views/project/declaration/companyAuditSummary.vue#L9`, `src/views/project/declaration/companyAuditSummary.vue#L414-L416`）

- **边界/异常**：URL 缺少 declarationId 或 nodeId（`XhyUtils.isIdEmpty(this.declarationId) || XhyUtils.isIdEmpty(this.nodeId)` 成立） → 提示「缺少申报主题或审核环节参数，请从申报记录页重新进入」并在 created 中直接 return，三个初始化接口均不请求；由于 this.debouncedSearch 只在通过校验后才被赋值，之后在「审核单位名称」输入框键入会触发 onKeywordInput → this.debouncedSearch() 抛 `debouncedSearch is not a function`，但仍不会产生任何请求。（`src/views/project/declaration/companyAuditSummary.vue#L197-L208`, `src/views/project/declaration/companyAuditSummary.vue#L336-L338`）
- **边界/异常**：/admin/declaration/detail 返回 errno !== 0 或抛异常 → errno 分支提示 res.errmsg || '获取申报主题失败' 后 return，异常分支 $message.error('获取申报主题失败')；declarationTitle 与 processTemplateId 保持空，于是 getNodeName 被 `if (!this.processTemplateId) return;` 挡住不发请求，但 init 仍继续 getList() 拉列表。（`src/views/project/declaration/companyAuditSummary.vue#L223-L237`, `src/views/project/declaration/companyAuditSummary.vue#L242-L243`）
- **边界/异常**：/admin/process/getNodesByTemplateId 返回 errno !== 0 或抛异常 → `if (res.errno !== 0) return;` 静默返回，nodeName 保持空，pageTitle 回落为「单位审核 · 汇总表」，不向用户提示。（`src/views/project/declaration/companyAuditSummary.vue#L242-L255`, `src/views/project/declaration/companyAuditSummary.vue#L178-L182`）
- **边界/异常**：输入的单位名关键字在 /admin/user/manage/getCompanyList 中没有匹配单位 → companyIds 为空数组时取 [-1]，于是 params.companyIds = '-1'，列表必然为空（源码注释说明：换不到时传 -1，避免退化成全量返回）；请求异常时同样提示「搜索审核单位失败」并返回 [-1]。（`src/views/project/declaration/companyAuditSummary.vue#L297-L331`）
- **边界/异常**：同一关键字下翻页 / 改每页条数 → `keyword === this.resolvedKeyword` 命中缓存，直接返回 this.resolvedCompanyIds，不会重复请求单位列表。（`src/views/project/declaration/companyAuditSummary.vue#L302-L310`）
- **边界/异常**：stat.submittedCount 为 0（尚无已提交汇总表） → 「批量下载」按钮因 `:disabled="!stat.submittedCount"` 置灰不可点；即使通过程序触发，batchDownload 内 `if (!this.stat.submittedCount)` 仍会提示「暂无已提交的汇总表」并 return。（`src/views/project/declaration/companyAuditSummary.vue#L46-L51`, `src/views/project/declaration/companyAuditSummary.vue#L372-L376`）
- **边界/异常**：批量下载时既未勾选任何单位行，currentCompanyIds 也为空（无关键字筛选） → batchCompanyIds 为空数组，params 不带 companyIds，导出任务按该申报主题与节点下的全部单位打包。（`src/views/project/declaration/companyAuditSummary.vue#L383-L388`）
- **边界/异常**：汇总表模版弹窗内选择非 .docx 文件 → beforeUpload 提示「只能上传 .docx 格式的 Word 模版」并返回 false，el-upload 不执行自定义上传，既不会产生 COS 文件也不会保存模版绑定。（`src/components/declaration/companySummaryTemplateDialog.vue#L127-L134`）
- **边界/异常**：弹窗内点击「删除」但在 $confirm 中取消 → catch 到取消后直接 return，删除接口不被调用，当前模版保持不变。（`src/components/declaration/companySummaryTemplateDialog.vue#L196-L208`）
- **边界/异常**：previewFile 收到没有 fileUrl 的行（例如已提交但文件地址缺失） → 提示「该单位还没有提交汇总表」并 return，不执行 window.open；模板侧另有 `row.submitted && row.fileName` / `row.submitted` 双重前置条件减少该分支出现。（`src/views/project/declaration/companyAuditSummary.vue#L356-L366`, `src/views/project/declaration/companyAuditSummary.vue#L74-L100`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：「汇总模版配置」弹窗 comp__components__declaration__companySummaryTemplateDialog（company-summary-template-dialog）内部还发起 getCompanySummaryTemplate / saveCompanySummaryTemplate / deleteCompanySummaryTemplate 3 个接口并调用 COS 上传，这些调用不计入本页 callId，具体交互细节以 src/components/declaration/companySummaryTemplateDialog.vue 为准。（`src/views/project/declaration/companyAuditSummary.vue#L115-L121`, `src/components/declaration/companySummaryTemplateDialog.vue#L101-L120`, `src/components/declaration/companySummaryTemplateDialog.vue#L140-L167`）
- **[runtime_dependent]**（`refId=None`）：GET /admin/declaration/companySummary/page 的 companyIds 以逗号拼接的字符串提交（params.companyIds = companyIds.join(',')），源注释说明后端用 @RequestParam List<Long> 直接接收，实际切分与类型转换行为由服务端决定。（`src/views/project/declaration/companyAuditSummary.vue#L273-L278`）
- **[other]**（`refId=None`）：统计卡与「共 N 家单位」完全由 companySummary/page 返回的 data.stat（companyCount / submittedCount / unsubmittedCount）驱动，前端不做二次统计；stat 缺项时模板用 `stat[item.key] || 0` 兜底为 0。（`src/views/project/declaration/companyAuditSummary.vue#L13-L18`, `src/views/project/declaration/companyAuditSummary.vue#L183-L189`, `src/views/project/declaration/companyAuditSummary.vue#L285-L288`）
