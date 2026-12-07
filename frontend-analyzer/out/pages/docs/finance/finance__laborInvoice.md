# `/finance/laborInvoice` — 财务管理 > 劳务代开

- **`pageId`**：`finance__laborInvoice` · **菜单域**：`finance` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/finance/laborInvoice/laborInvoice.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2704-L2711`

## 一、页面概览

「劳务代开」页（/finance/laborInvoice）位于「财务管理 -> 劳务代开」，用于维护向个人发放劳务费并据以代开发票的记录（事项、费用名称、收款人身份与银行卡、发放金额、劳务合同），并驱动「提交代开 → 确认代开 → 获取付款码」的税局代开链路。路由未声明静态 hidden、无 adminPerm，左侧菜单显隐由 permission.js 按后端 res.path 动态重算，登录后 URL 直达不受后端菜单路径拦截。首屏 created 按源码顺序同步发起至多 3 条请求（/admin/invoiceAgency/feeList、taxBureauRegions、taxHappenRegions；其中 taxHappenRegions 在模块级缓存或 localStorage 命中时不发，三者均无 await 阻塞、异步并发完成），另在 mounted 计算表格自适应高度。页内提供搜索与「仅查看税局登录有效数据」筛选、登录态刷新、Excel 导出/导入、代开配置、劳务合同设置（共享组件）、添加/编辑发放记录（含选人组件 choseMemberUser 与 COS 上传身份证照片/合同）、删除、开票状态刷新与发票图片新窗口预览，以及代开详情、确认代开、付款码弹窗；姓名点击经由 commonMixins.drawerOpen 打开用户抽屉。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「财务管理 -> 劳务代开」进入 /finance/laborInvoice；登录后动态路由由 router.addRoutes 全量注册，也可直接输入 URL 访问该路由。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/finance/laborInvoice`） · 静态隐藏：`False`
- 路由静态声明只有 meta.title: '劳务代开'（无 hidden、无 adminPerm），也不在 permission.js 硬编码隐藏名单内（hardcodedHiddenOverrides 为空）。
- permission.js 第 42–44 行 getAddRoute 在后端菜单返回后执行 child.meta.hidden = !checkPathExistence(role, route[i].path, path)：后端下发 /finance/laborInvoice 时左侧菜单显示，未下发时隐藏——该重算只影响左侧导航展示。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由未被列入 permission.js 的 whiteList 白名单，进入前须通过登录态校验：getShId() / getAdminId() / getAuthorization() 任一为空时 next({path: '/login'})。
- 登录后动态路由全量 addRoutes 注册，beforeEach 仅按登录态与 to.matched[].meta.adminPerm 拦截直达（非超管重定向 /dashboard/home）；本路由未配置 adminPerm，故无管理员级别限制、无 proRouter 物理裁剪，后端菜单路径只参与左侧菜单显隐重算，不参与 URL 直达判定。

### 2.3 页内控件门控（`uiElementGuards`）
- 操作列第二行容器由 v-if="canApplyAgency(scope.row.invoiceStatus) || scope.row.invoiceStatus > 0" 控制；「提交代开 / 重新提交」按钮再受 v-if="canApplyAgency(scope.row.invoiceStatus)"（[0, 5, 13].includes(status)）约束，文案由 getApplyBtnText 决定（status 为 5 或 13 时为「重新提交」，否则「提交代开」）；「代开详情」按钮受 v-if="scope.row.invoiceStatus > 0" 约束。
- 开票状态标签仅当 scope.row.invoiceStatus === 8 && scope.row.invoiceImg 时附加 clickable-tag 类并允许 @click.native 预览发票图片，否则 @click.native 执行 null（点击无反应）；标签颜色由 getInvoiceStatusTagType 返回 success / danger（[6,7]）/ info（[5,9,10,13]）/ warning（[1,3,4,11,12,14,15]）。
- 劳务合同列：外层 v-if="scope.row.businessContract"，PDF 走 v-if="isPdfFile(...)" 显示「查看文件」，非 PDF 用 el-image 缩略图并以 :preview-src-list 放大；空值显示「-」。表单项同构：v-if="form.businessContract" + v-if="isPdfFile(form.businessContract)" 显示「劳务合同.pdf」。
- 编辑弹窗隐藏「通知用户」勾选：el-form-item v-if="!isEdit"（仅添加时可勾选）。
- 代开申请确认弹窗：税费明细区 v-if="sfmxList && sfmxList.length"，逐项渲染征税项目 / 征税品目 / 税率/征收率 / 计税依据 / 应纳税额，减免税额行 v-if="item.jmsfe && item.jmsfe !== '0'"；应补税额合计 v-if="ybsfeSum && ybsfeSum !== '0'"。
- 代开详情弹窗：明细区 v-if="agencyDetail && Object.keys(agencyDetail).length"（否则 el-empty「暂无详情」）；「获取付款码」v-if="currentRow && canGetPayCode(currentRow.invoiceStatus)"（status === 6）；「确认代开申请」v-if="currentRow && canConfirmAgency(currentRow.invoiceStatus)"（[1, 3, 15].includes(status)）。
- 付款码弹窗：图片区 v-if="payCodeUrl" 渲染 img，否则 el-empty「未获取到付款码」；提示文案「请使用银行APP或支付宝扫码支付税费」。
- 防重复提交：{{ '确 定' }}、{{ '保 存' }}、「确认代开申请」（两处）、「获取付款码」、「刷新付款码」按钮均挂 v-prevent-re-click 指令；「刷新登录态」绑定 :loading="syncTaxLoginLoading"，行内「刷新」绑定 :loading="scope.row._syncStatusLoading"。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：19 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 19 条 xhy-api 后端接口契约（/admin/invoiceAgency 下的 feeList、exportFeeList、importFeeList、addFee、updateFee、deleteFee、getAgencyInfo、getAgencyInfoByUserId、taxBureauRegions、taxHappenRegions、agencySetting、saveSetting、existFeeName、syncTaxLoginStatus、syncInvoiceStatus、applyAgency、confirmAgency、getAgencyDetail、getPayCode），均经 Spring Security AuthenticationFilter + TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装自动注入 shId / branchId 公共参数与 MD5 签名（sign / signTimeStamp 请求头）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 第一句即调用 getList()：以 params = { shId: getShId(), keyword: (this.searchKeyword || '').trim(), page: this.page, size: this.limit, onlyLoggedIn: this.onlyLoggedIn } 请求 /admin/invoiceAgency/feeList；成功（errno === 0）时 count = data.total || 0、tableData = data.list 逐行写入 index = (page - 1) * limit + index + 1，并计算 stats.personCount = list.length、stats.totalAmount = data.totalAmount || 0；否则 $message.warning(res.errmsg)。（覆盖 `callId`: finance__laborInvoice__c001__getLaborList）；结果：渲染劳务发放列表（数量、金额合计、个人信息、身份证号、银行信息、开票金额、合计税额、劳务合同、登录时间、开票状态与操作列）及分页总数。 （证据：`src/views/finance/laborInvoice/laborInvoice.vue#L815-L819`, `src/views/finance/laborInvoice/laborInvoice.vue#L877-L906`）
2. **[created]** 条件：无条件 → created 第二句调用 loadTaxBureauRegions()：GET /admin/invoiceAgency/taxBureauRegions（无入参），errno === 0 时把 res.data 写入 taxBureauRegions 供「代开配置」的「电子税务局地区」下拉使用；非 0 时静默不提示。（覆盖 `callId`: finance__laborInvoice__c009__getTaxBureauRegions）；结果：电子税务局地区候选项就绪，写入弹窗时下拉可直接选择。 （证据：`src/views/finance/laborInvoice/laborInvoice.vue#L817`, `src/views/finance/laborInvoice/laborInvoice.vue#L1194-L1201`）
3. **[created]** 条件：仅在模块级变量 taxHappenRegions 为空、且 localStorage 无 taxHappenRegionsData 可用缓存（或无缓存 / 缓存 JSON.parse 失败被移除）时 → created 第三句调用 loadTaxHappenRegions()：先判模块级 taxHappenRegions.length 是否已有数据，再尝试 localStorage.getItem('taxHappenRegionsData')，命中则 JSON.parse + cleanEmptyChildren（递归删除空 children 数组以使级联选择器识别叶子）后直接 return；未命中才 GET /admin/invoiceAgency/taxHappenRegions，成功（errno === 0 且 res.data）时 cleanEmptyChildren 后写入模块级变量并 localStorage.setItem 回写缓存。（覆盖 `callId`: finance__laborInvoice__c010__getTaxHappenRegions）；结果：税收发生地省/市/区/街道级联树就绪（模板通过 getTaxHappenRegions() 取用）；后续进入页面命中缓存时不再发请求。 （证据：`src/views/finance/laborInvoice/laborInvoice.vue#L818`, `src/views/finance/laborInvoice/laborInvoice.vue#L643-L644`, `src/views/finance/laborInvoice/laborInvoice.vue#L1203-L1246`）
4. **[mounted]** 条件：无条件 → mounted 调用 changeTableHeight()：按 document.documentElement.clientHeight - 340 计算 tableHeight 并在 $nextTick 中调用 this.$refs.table?.doLayout()，同时挂 window.onresize = () => this.changeTableHeight() 监听改窗。；结果：表格按视口高度自适应，改变浏览器窗口时重新计算并重排。 （证据：`src/views/finance/laborInvoice/laborInvoice.vue#L821-L838`, `src/views/finance/laborInvoice/laborInvoice.vue#L54`）

## 四、用户核心交互流

### 关键字搜索 / 仅查看税局登录有效数据（`flow_search_list`）
- **触发入口**：`「搜索」按钮、搜索框清空与回车、以及「仅查看税局登录有效数据」开关` / `@click="handleSearchList" / @clear="handleSearchList" / @keyup.enter.native="handleSearchList" / el-switch @change="handleSearchList"`（`src/views/finance/laborInvoice/laborInvoice.vue#L13-L21`, `src/views/finance/laborInvoice/laborInvoice.vue#L38-L41`）
- **前置条件**：搜索框 placeholder 为「事项名称/费用名称/姓名/手机/单位/身份证号」，对应后端 keyword 参数
  1. 条件：无条件 → handleSearchList() 先 this.page = 1，再调用 getList()，以 (this.searchKeyword || '').trim() 作为 keyword、onlyLoggedIn 取开关当前值，重新请求 /admin/invoiceAgency/feeList。 → 结果：列表回到第一页并展示符合关键字与登录态筛选条件的数据（复用首屏 order 1 的同一调用点 getList）。 （`src/views/finance/laborInvoice/laborInvoice.vue#L908-L912`, `src/views/finance/laborInvoice/laborInvoice.vue#L877-L896`）

### 翻页 / 切换每页条数（`flow_page_change`）
- **触发入口**：`分页组件（total, sizes, prev, pager, next；:page-sizes="[10, 20, 50, 100]"）` / `@current-change="handleCurrentChange" / @size-change="handleSizeChange"`（`src/views/finance/laborInvoice/laborInvoice.vue#L186-L196`）
- **前置条件**：列表已完成首屏加载
  1. 条件：无条件 → handleCurrentChange(page) 写入 this.page = page 后 getList()；handleSizeChange() 先 this.page = 1 再 getList()（limit 由 :page-size.sync 自动同步）。 → 结果：按新页码 / 新条数重新拉取列表，行序号按 (page - 1) * limit + index + 1 重算。 （`src/views/finance/laborInvoice/laborInvoice.vue#L1030-L1038`, `src/views/finance/laborInvoice/laborInvoice.vue#L892-L896`）

### 刷新税局登录态（异步同步）（`flow_sync_tax_login_status`）
- **触发入口**：`「刷新登录态」（icon el-icon-refresh）` / `@click="handleSyncTaxLoginStatus"`（`src/views/finance/laborInvoice/laborInvoice.vue#L42-L48`）
- **前置条件**：this.syncTaxLoginLoading 为 false（为 true 时方法首行直接 return，防止重复点击）；需在 $confirm 弹窗中确认（含 dangerouslyUseHTMLString 的加粗文案）
  1. 条件：无条件 → await this.$confirm('税局登录状态在后台<strong>异步</strong>更新，请勿短时间内重复点击「刷新登录态」，以免加重税局负担。是否刷新登录态？', '同步登录状态', { type: 'warning' })；用户取消时 catch 后 return，不发包。 → 结果：确认后才进入同步；取消则流程终止且按钮 loading 不变。 （`src/views/finance/laborInvoice/laborInvoice.vue#L917-L934`）
  2. 条件：仅在 $confirm 被确认后 → 置 syncTaxLoginLoading = true（按钮进入 loading），await syncTaxLoginStatus({ shId: getShId() }) 请求 /admin/invoiceAgency/syncTaxLoginStatus；res.errno !== 0 时 $message.warning(res.errmsg || '同步失败') 并 return。（`callId`: finance__laborInvoice__c002__syncTaxLoginStatus） → 结果：后台受理税局登录态同步任务；失败时提示错误并结束。 （`src/views/finance/laborInvoice/laborInvoice.vue#L935-L941`）
  3. 条件：仅在接口返回 errno === 0 时 → await this.$alert('任务已受理，系统正在处理中…全部处理完成后，可打开上方「仅查看税局登录有效数据」开关，筛选当前税局登录仍为有效的记录。', '提示', { type: 'info', confirmButtonText: '我知道了' })，随后 this.getList() 刷新列表；finally 中把 syncTaxLoginLoading 复位为 false。 → 结果：用户获知同步为后台异步处理，列表重新加载；无论成功失败 loading 均复位。 （`src/views/finance/laborInvoice/laborInvoice.vue#L942-L955`）

### 导出当前搜索条件下的劳务发放数据（`flow_export_labor_list`）
- **触发入口**：`「导出」（icon el-icon-download，plain）` / `@click="handleExportLaborList"`（`src/views/finance/laborInvoice/laborInvoice.vue#L24`）
- **前置条件**：需在 $confirm 弹窗中确认「将导出当前搜索条件下的全部数据，是否继续？」
  1. 条件：无条件 → await this.$confirm('将导出当前搜索条件下的全部数据，是否继续？', '导出 Excel', { type: 'info' })；取消时 catch 后直接 return。 → 结果：取消则不发起导出请求。 （`src/views/finance/laborInvoice/laborInvoice.vue#L969-L974`）
  2. 条件：仅在 $confirm 被确认后 → 打开全屏遮罩 $loading({ lock: true, text: '正在生成，请稍候...' })，await exportLaborList({ shId: getShId(), keyword: (this.searchKeyword || '').trim(), onlyLoggedIn: this.onlyLoggedIn ? true : undefined }) 请求 /admin/invoiceAgency/exportFeeList。（`callId`: finance__laborInvoice__c003__exportLaborList） → 结果：后端生成当前筛选条件下的全量导出文件并返回下载地址。 （`src/views/finance/laborInvoice/laborInvoice.vue#L975-L981`）
  3. 条件：仅在 res.errno === 0 且 res.data 非空时 → 执行 window.location.href = res.data 让浏览器直接下载该地址；errno !== 0 时 $message.warning(res.errmsg || '导出失败') 并 return；finally 中 loading.close() 关闭遮罩。 → 结果：成功时浏览器开始下载 Excel，失败时仅提示不下载；遮罩必定关闭。 （`src/views/finance/laborInvoice/laborInvoice.vue#L982-L992`）

### Excel 批量导入劳务发放记录（`flow_import_labor_list`）
- **触发入口**：`「导入」（icon el-icon-upload2）→「导入说明」弹窗内「选择 Excel 文件」→ 隐藏 file input @change` / `@click="openLaborImport" → @click="confirmLaborImportFile" → @change="onImportLaborFile"`（`src/views/finance/laborInvoice/laborInvoice.vue#L25-L32`, `src/views/finance/laborInvoice/laborInvoice.vue#L583-L601`）
- **前置条件**：文件选择框 accept=".xlsx,.xls"；单文件大小不得超过 5MB；先弹出「导入说明」提示：导入只识别 Excel 中的文字与数字，身份证人像面/国徽面图片、劳务合同 PDF 或图片等附件不支持随表导入
  1. 条件：无条件 → openLaborImport() 置 laborImportTipVisible = true 打开「导入说明」弹窗；点击「选择 Excel 文件」的 confirmLaborImportFile() 先关闭弹窗，再在 $nextTick 中触发 this.$refs.laborImportInput && this.$refs.laborImportInput.click() 唤起系统文件选择。 → 结果：用户在原生文件选择框中挑选 Excel。 （`src/views/finance/laborInvoice/laborInvoice.vue#L958-L967`, `src/views/finance/laborInvoice/laborInvoice.vue#L583-L601`）
  2. 条件：仅在选中文件、且 file.size <= 5 * 1024 * 1024 时 → onImportLaborFile(e) 先取 input.files[0] 并立即 input.value = '' 复位，无文件直接 return；文件大于 5MB 时 $message.warning('文件大小不能超过 5MB') 并 return；通过后以 FormData 追加 shId 与 file，打开遮罩 $loading('正在导入，请稍候...')，调用 importLaborList(formData) 请求 POST /admin/invoiceAgency/importFeeList。（`callId`: finance__laborInvoice__c004__importLaborList） → 结果：服务端解析 Excel 并批量写入劳务发放记录。 （`src/views/finance/laborInvoice/laborInvoice.vue#L994-L1007`）
  3. 条件：仅在 res.errno === 0 时 → 取 d = res.data || {}，ok = d.success || 0、fail = d.fail || 0，$message.success(`导入完成：成功 ${ok} 条，失败 ${fail} 条`)；若 d.errors 非空则截取前 30 条（超出补 '\n...'）用 $alert 弹出「失败明细」，最后 handleSearchList() 刷新列表；errno !== 0 时 $message.warning(res.errmsg || '导入失败')；finally 关闭遮罩。 → 结果：用户看到成功 / 失败条数与逐行失败原因，列表按导入结果刷新。 （`src/views/finance/laborInvoice/laborInvoice.vue#L1008-L1026`）

### 添加劳务费发放记录（`flow_add_distribution`）
- **触发入口**：`「添加发放」（icon el-icon-plus）→ 弹窗内「确 定」` / `@click="openAddDialog" → @click="submitForm"`（`src/views/finance/laborInvoice/laborInvoice.vue#L35`, `src/views/finance/laborInvoice/laborInvoice.vue#L357-L360`）
- **前置条件**：弹窗由 v-if="dialogVisible" 控制；el-form :rules 校验通过（费用名称必填且仅中文、姓名必填、手机号必填且需通过 $mobile、身份证号必填且需通过 $idCard、发放金额必填且需通过 isPriceValidate）
  1. 条件：无条件 → openAddDialog() 置 dialogTitle = '添加劳务费发放'、isEdit = false、currentId = null，调用 resetForm() 把 form 全部字段复位（notifyUser 复位为 true）并在 $nextTick 中执行 this.$refs.choseMemberUser && this.$refs.choseMemberUser.reset() 重置共享选人组件，随后 dialogVisible = true 并 clearValidate()。 → 结果：弹出空白「添加劳务费发放」表单，含事项名称、费用名称（自动补全）、选择用户、姓名、手机号、单位名称、单位职务、身份证号、身份证照片、开户行、银行卡号、发放金额、劳务合同与「通知用户」勾选。 （`src/views/finance/laborInvoice/laborInvoice.vue#L1065-L1075`, `src/views/finance/laborInvoice/laborInvoice.vue#L1040-L1063`, `src/views/finance/laborInvoice/laborInvoice.vue#L199-L356`）
  2. 条件：仅在 el-form validate 回调 valid === true 时（否则直接 return，不发包） → submitForm() 组装 params = { shId, matterName: (matterName || '').trim(), feeName, username, mobile, companyName || '', companyJob || '', idCardPicFront || '', idCardPicBack || '', idCard, bank: form.bankName || '', bankNo || '', amount, businessContract || '', notifyUser: form.notifyUser !== false }；因 isEdit === false 走 res = await addLabor(params) 请求 POST /admin/invoiceAgency/addFee。（`callId`: finance__laborInvoice__c008__addLabor） → 结果：新增发放记录写入后端。 （`src/views/finance/laborInvoice/laborInvoice.vue#L1143-L1172`）
  3. 条件：无条件（按 errno 分支） → res.errno === 0 时 $message.success('添加成功')、dialogVisible = false 并 getList() 刷新；否则 $message.warning(res.errmsg) 保持弹窗打开。 → 结果：成功即回到列表并看到新记录；失败则保留已填内容供修正。 （`src/views/finance/laborInvoice/laborInvoice.vue#L1174-L1181`）

### 编辑劳务费发放记录（`flow_edit_distribution`）
- **触发入口**：`行内「编辑」→ 弹窗内「确 定」` / `@click="handleEdit(scope.row)" → @click="submitForm"`（`src/views/finance/laborInvoice/laborInvoice.vue#L160`, `src/views/finance/laborInvoice/laborInvoice.vue#L359`）
- **前置条件**：行数据含 id；el-form :rules 校验通过；编辑态下「通知用户」勾选被 v-if="!isEdit" 隐藏
  1. 条件：无条件 → handleEdit(row) 置 dialogTitle = '编辑劳务费发放'、isEdit = true、currentId = row.id，resetForm() 后立即 dialogVisible = true 并 clearValidate()。 → 结果：先以空表单弹出编辑弹窗，避免残留上一次数据。 （`src/views/finance/laborInvoice/laborInvoice.vue#L1077-L1087`）
  2. 条件：无条件（接口异常由 catch 静默吞掉） → await getAgencyInfo({ id: row.id }) 请求 GET /admin/invoiceAgency/getAgencyInfo；errno === 0 且 res.data 存在时逐字段回填 form（bankName 取 d.bank、bankNo 用 String(d.bankNo).replace(/\D/g, '') 只留数字、amount 取 d.amount、notifyUser 固定为 true），否则 $message.warning(res.errmsg || '获取代开详情失败')。（`callId`: finance__laborInvoice__c005__getAgencyInfo） → 结果：表单回显该记录的最新代开信息（含身份证照片与合同附件预览）。 （`src/views/finance/laborInvoice/laborInvoice.vue#L1088-L1118`）
  3. 条件：仅在 el-form validate 回调 valid === true 时 → submitForm() 以相同 params 组装，因 isEdit === true 补 params.id = this.currentId 并走 res = await updateLabor(params) 请求 POST /admin/invoiceAgency/updateFee。（`callId`: finance__laborInvoice__c007__updateLabor） → 结果：编辑结果写入后端，成功时 $message.success('编辑成功') 并关闭弹窗、getList() 刷新。 （`src/views/finance/laborInvoice/laborInvoice.vue#L1166-L1180`）

### 选择用户并自动带入身份与银行信息（`flow_pick_member_user`）
- **触发入口**：`「选择用户」远程搜索框（placeholder「请输入手机号/姓名搜索」）` / `choseMemberUser :choseType="user" @change="handleUserChange"`（`src/views/finance/laborInvoice/laborInvoice.vue#L227-L235`）
- **前置条件**：添加 / 编辑弹窗已打开（v-if="dialogVisible"）；组件内部以 getUserList(keyword) 远程搜索（people_member：shId、page=1、size=50、jobLevel='y'、keyword），选中项以 userId = v.id 回传
  1. 条件：仅在 user 或 user.userId 为空时（清空选择） → handleUserChange 清空 form 中的 userId / username / mobile / idCard / idCardPicFront / idCardPicBack / companyName / companyJob / bankName / bankNo，并在 $nextTick 调用 syncPickedUserFormValidate() 对 username、mobile、idCard 逐项 validateField。 → 结果：清空选人后相关身份字段与校验状态一起复位。 （`src/views/finance/laborInvoice/laborInvoice.vue#L1312-L1328`, `src/views/finance/laborInvoice/laborInvoice.vue#L1358-L1364`）
  2. 条件：仅在选中了具体用户时 → 以 uid = user.userId || user.id 写入 form.userId，await getAgencyInfoByUserId({ userId: uid }) 请求 GET /admin/invoiceAgency/getAgencyInfoByUserId，成功时按返回值回填 username / mobile / idCard / idCardPicFront / idCardPicBack / companyName / companyJob / bankName(=d.bank) / bankNo(去非数字)；errno !== 0 时 $message.warning(res.errmsg || '获取代开信息失败')。（`callId`: finance__laborInvoice__c013__getAgencyInfoByUserId） → 结果：以接口返回为准自动填充姓名、手机号、身份证号与正反面照片、单位信息、开户行与银行卡号，减少手工录入。 （`src/views/finance/laborInvoice/laborInvoice.vue#L1330-L1350`）
  3. 条件：无条件（finally） → $nextTick 中再次执行 syncPickedUserFormValidate()，对 username / mobile / idCard 调用 validateField，消除接口写入后残留的「请输入」红字。 → 结果：回填后的字段校验状态立即同步。 （`src/views/finance/laborInvoice/laborInvoice.vue#L1351-L1364`）

### 费用名称自动补全与即时校验（`flow_fee_name_suggest`）
- **触发入口**：`「费用名称」el-autocomplete 输入 / 下拉选中` / `:fetch-suggestions="fetchFeeSuggestions" / @select="onFeeNameSelect" / @input="onFeeNameInput"`（`src/views/finance/laborInvoice/laborInvoice.vue#L215-L226`）
- **前置条件**：添加 / 编辑弹窗已打开
  1. 条件：无条件（每次输入触发远程建议） → fetchFeeSuggestions(queryString, cb) 以 { shId: getShId(), keyword: queryString || '' } 请求 GET /admin/invoiceAgency/existFeeName；errno === 0 且 res.data 存在时把字符串数组映射为 [{ value: item }] 回调给 cb，否则 cb([])；请求异常也 cb([])。（`callId`: finance__laborInvoice__c014__getExistFeeName） → 结果：下拉给出历史已用费用名称，可一键复用。 （`src/views/finance/laborInvoice/laborInvoice.vue#L1378-L1395`）
  2. 条件：无条件 → onFeeNameSelect() 与 onFeeNameInput() 均在 $nextTick 中执行 this.$refs.form && this.$refs.form.validateField('feeName')，因为 el-autocomplete 选中项有时不触发 FormItem 的 blur / change。 → 结果：费用名称的必填与「只能输入中文」规则在选中或输入后立即生效。 （`src/views/finance/laborInvoice/laborInvoice.vue#L1366-L1376`, `src/views/finance/laborInvoice/laborInvoice.vue#L761-L764`）

### 上传身份证正反面与劳务合同（COS）（`flow_upload_attachments`）
- **触发入口**：`身份证正面 / 反面「人像面」「国徽面」上传方框、劳务合同「上传」按钮` / `:http-request="httpRequestCosIdCard" / :http-request="httpRequestCos" → :on-success`（`src/views/finance/laborInvoice/laborInvoice.vue#L252-L308`, `src/views/finance/laborInvoice/laborInvoice.vue#L321-L352`）
- **前置条件**：身份证上传 accept=".jpg,.jpeg,.png"；劳务合同 accept=".jpg,.jpeg,.png,.pdf,.PDF"；上传成功后按钮区显示预览缩略图与删除图标
  1. 条件：无条件（自定义上传，action 为空字符串，走 COS 直传） → 身份证正反面分别触发 httpRequestCosIdCard({ file, onSuccess }) → cosUploadFile(file, 'labor', 'idcard') → onSuccess(res)；劳务合同触发 httpRequestCos({ file, onSuccess }) → cosUploadFile(file, 'labor', 'contract') → onSuccess(res)。 → 结果：文件上传至 COS 并返回可访问地址。 （`src/views/finance/laborInvoice/laborInvoice.vue#L1428-L1433`, `src/views/finance/laborInvoice/laborInvoice.vue#L1462-L1467`）
  2. 条件：无条件 → uploadIdCardFrontSuccess / uploadIdCardBackSuccess / uploadContractSuccess 分别把返回地址写入 form.idCardPicFront / form.idCardPicBack / form.businessContract 并 $forceUpdate()；点击删除图标执行 clearIdCardFront / clearIdCardBack / clearContract 清空对应字段。 → 结果：附件地址随表单一起提交，删除图标可撤销已上传附件。 （`src/views/finance/laborInvoice/laborInvoice.vue#L1435-L1439`, `src/views/finance/laborInvoice/laborInvoice.vue#L1469-L1489`）

### 预览劳务合同文件（新窗口）（`flow_preview_contract`）
- **触发入口**：`列表中「查看文件」与表单中「劳务合同.pdf」` / `@click="previewContract(scope.row.businessContract)" / @click="previewContract(form.businessContract)"`（`src/views/finance/laborInvoice/laborInvoice.vue#L114-L115`, `src/views/finance/laborInvoice/laborInvoice.vue#L325-L329`）
- **前置条件**：列表：v-if="scope.row.businessContract" 且 v-if="isPdfFile(scope.row.businessContract)"（后缀 .pdf，忽略大小写）；表单：v-if="form.businessContract" 且 v-if="isPdfFile(form.businessContract)"；非 PDF 的合同附件改以 el-image 缩略图展示，点击走 :preview-src-list 图片放大
  1. 条件：无条件（url 为空时提示「暂无合同文件」并返回） → previewContract(url) 调用 openWin(url)：内部动态创建 <a href=url target="_blank"> 并 click，再移除该节点，从而在新标签页打开合同 PDF。 → 结果：合同 PDF 在新标签页打开，不离开当前列表页。 （`src/views/finance/laborInvoice/laborInvoice.vue#L1441-L1456`, `src/common/index.js#L239-L247`）

### 查看已开具发票图片（`flow_preview_invoice_image`）
- **触发入口**：`开票状态标签（invoiceStatus === 8 && invoiceImg 时带下划线与可点击样式）` / `@click.native="scope.row.invoiceStatus === 8 && scope.row.invoiceImg ? previewInvoice(scope.row.invoiceImg) : null"`（`src/views/finance/laborInvoice/laborInvoice.vue#L136-L155`）
- **前置条件**：scope.row.invoiceStatus === 8（已开具）且 scope.row.invoiceImg 非空；不满足时标签点击执行 null，无任何反应
  1. 条件：仅在 invoiceStatus === 8 && invoiceImg 非空时 → previewInvoice(invoiceImg) 先判空（空则 $message.warning('暂无发票图片') 并 return），否则执行 window.open(invoiceImg, '_blank')。 → 结果：发票图片在新浏览器窗口打开查看。 （`src/views/finance/laborInvoice/laborInvoice.vue#L1397-L1404`）

### 刷新单行开票状态（`flow_sync_invoice_status`）
- **触发入口**：`开票状态列内「刷新」（icon el-icon-refresh）` / `@click="handleSyncInvoiceStatus(scope.row)"`（`src/views/finance/laborInvoice/laborInvoice.vue#L146-L152`）
- **前置条件**：行数据 userId 非空（否则 $message.warning('该记录缺少 userId，无法刷新') 并 return）；按钮 :loading="scope.row._syncStatusLoading"
  1. 条件：仅在 row 与 row.userId 均存在时 → handleSyncInvoiceStatus(row) 先 this.$set(row, '_syncStatusLoading', true) 置行内 loading，再 await syncInvoiceStatus({ userId: row.userId }) 请求 POST /admin/invoiceAgency/syncInvoiceStatus（按 userId 同步该用户所有未开具发票记录）。（`callId`: finance__laborInvoice__c015__syncInvoiceStatus） → 结果：后端重新拉取该用户的税局开票状态。 （`src/views/finance/laborInvoice/laborInvoice.vue#L1406-L1414`）
  2. 条件：无条件（按 errno 分支） → errno === 0 时 $message.success('已刷新开票状态') 并 getList() 刷新列表；否则 $message.warning(res.errmsg || '刷新失败')；catch 中 $message.error('刷新开票状态异常')；finally 用 $set(row, '_syncStatusLoading', false) 复位。 → 结果：列表开票状态标签按最新状态重新渲染，行内 loading 复位。 （`src/views/finance/laborInvoice/laborInvoice.vue#L1415-L1426`）

### 删除劳务发放记录（二次确认）（`flow_delete_distribution`）
- **触发入口**：`行内「删除」` / `@click="handleDelete(scope.row)"`（`src/views/finance/laborInvoice/laborInvoice.vue#L161`）
- **前置条件**：需在 $confirm 弹窗（type: 'error'）中确认「确定要删除此发放记录吗？」
  1. 条件：仅在 $confirm 被确认后（取消走 .catch(() => {}) 静默丢弃） → handleDelete(row) 组装 params = { shId: getShId(), id: row.id }，await deleteLabor(params) 请求 POST /admin/invoiceAgency/deleteFee。（`callId`: finance__laborInvoice__c006__deleteLabor） → 结果：删除请求提交；取消时无任何提示也不发包。 （`src/views/finance/laborInvoice/laborInvoice.vue#L1120-L1129`）
  2. 条件：仅在 res.errno === 0 时 → $message.success('删除成功')；若 this.tableData.length === 1 且 this.page > 1 则先 this.page-- 回退一页，再 getList() 刷新；errno !== 0 时 $message.warning(res.errmsg)。 → 结果：删除最后一页唯一一条记录时自动回退到上一页，避免出现空页。 （`src/views/finance/laborInvoice/laborInvoice.vue#L1130-L1140`）

### 维护劳务代开配置（购方、税收分类、税率、税收发生地）（`flow_agency_setting`）
- **触发入口**：`「代开配置」（icon el-icon-setting）→ 弹窗内「保 存」` / `@click="openSettingDialog" → @click="submitSettingForm"`（`src/views/finance/laborInvoice/laborInvoice.vue#L33`, `src/views/finance/laborInvoice/laborInvoice.vue#L469-L472`）
- **前置条件**：settingRules 校验通过（购方名称、购方税号必填且 /^[A-Z0-9]{15,20}$/、税收分类编码、电子税务局地区、税率必填、税收发生地为数组且 min: 1）；弹窗 @close="handleSettingDialogClose" 关闭时清除校验
  1. 条件：无条件 → openSettingDialog() 置 settingDialogVisible = true 并调用 loadAgencySetting()：GET /admin/invoiceAgency/agencySetting（params 仅 shId），errno === 0 且 res.data 存在时把后端逗号分隔的 taxRegion 字符串 split(',') 并 filter(item => item) 转成数组回显级联选择器，其余字段（buyerName、buyerTaxNo、taxTypeNo、itemAlias、taxBureau、taxRate）原样回填。（`callId`: finance__laborInvoice__c011__getAgencySetting） → 结果：「劳务代开配置」表单回显已保存的配置（含税收发生地多级路径）。 （`src/views/finance/laborInvoice/laborInvoice.vue#L1184-L1188`, `src/views/finance/laborInvoice/laborInvoice.vue#L1248-L1273`）
  2. 条件：仅在 settingForm validate 回调 valid === true 时（否则直接 return） → submitSettingForm() 先把 taxRegion 数组 join(',') 还原为逗号分隔字符串（非数组时取原值或 ''），组装 params = { shId, buyerName, buyerTaxNo, taxTypeNo, itemAlias, taxBureau, taxRate, taxRegion: taxRegionStr }，await saveAgencySetting(params) 请求 POST /admin/invoiceAgency/saveSetting。（`callId`: finance__laborInvoice__c012__saveAgencySetting） → 结果：代开配置写回后端。 （`src/views/finance/laborInvoice/laborInvoice.vue#L1275-L1296`）
  3. 条件：无条件（按 errno 分支） → errno === 0 时 $message.success('保存成功') 并 settingDialogVisible = false；否则 $message.warning(res.errmsg) 保持弹窗。 → 结果：保存成功后弹窗关闭，配置即时生效于后续代开申请。 （`src/views/finance/laborInvoice/laborInvoice.vue#L1297-L1303`）

### 打开劳务合同模板设置（共享组件）（`flow_labor_contract_setting`）
- **触发入口**：`「劳务合同设置」（icon el-icon-document）` / `@click="openLaborContractSetting"`（`src/views/finance/laborInvoice/laborInvoice.vue#L34`）
- **前置条件**：页面模板底部常驻挂载 <labor-contract-setting ref="laborContractSetting">
  1. 条件：无条件 → openLaborContractSetting() 执行 this.$refs.laborContractSetting.open()，唤出共享组件 comp__components__laborInvoice__laborContractSetting 的弹窗：组件内 open() 先 visible = true、loading = true，再 await getLaborContractSetting({ shId: getShId() }) 拉取模板背景图 backgroundUrl、启用开关 enabled 与正文 content；保存走 handleSave() → saveLaborContractSetting。 → 结果：在独立弹窗中维护劳务合同模板（背景、正文、专家签名区域），与本页表单数据互不影响。 （`src/views/finance/laborInvoice/laborInvoice.vue#L1190-L1192`, `src/views/finance/laborInvoice/laborInvoice.vue#L603-L606`, `src/components/laborInvoice/laborContractSetting.vue#L142-L161`）

### 提交代开申请并确认（`flow_apply_agency`）
- **触发入口**：`行内「提交代开 / 重新提交」→ 确认弹窗「确认代开申请」` / `@click="handleApplyAgency(scope.row)" → @click="handleConfirmApply"`（`src/views/finance/laborInvoice/laborInvoice.vue#L167-L172`, `src/views/finance/laborInvoice/laborInvoice.vue#L507-L510`）
- **前置条件**：按钮仅在 canApplyAgency(scope.row.invoiceStatus) 即 [0, 5, 13].includes(status) 时渲染；status 为 5 或 13 时文案为「重新提交」；行数据 id 非空（handleApplyAgency 首行 if (!row || !row.id) return）
  1. 条件：仅在 canApplyAgency(status) 成立且有 id 时 → handleApplyAgency(row) 复制 currentRow = { ...row }、清空 sfmxList 与 ybsfeSum='0'，打开全屏遮罩 $loading('提交代开申请...')，await applyAgency({ id: row.id }) 请求 POST /admin/invoiceAgency/applyAgency。（`callId`: finance__laborInvoice__c016__applyAgency） → 结果：后端向税局发起代开申请并返回税费明细。 （`src/views/finance/laborInvoice/laborInvoice.vue#L1515-L1523`）
  2. 条件：仅在 res.errno === 0 且 res.data 存在时 → 把 res.data.sfmxList 写入 sfmxList、res.data.ybsfeSum（默认 '0'）写入 ybsfeSum，置 applyDialogVisible = true 打开「代开申请确认」弹窗并 getList() 刷新行状态；否则 $message.warning(res.errmsg || '申请提交失败')；catch 中 $message.error('申请提交异常')；finally 关闭遮罩。 → 结果：展示征税项目、征税品目、税率/征收率、计税依据、应纳税额与应补税额合计，供用户核对后确认。 （`src/views/finance/laborInvoice/laborInvoice.vue#L1524-L1537`, `src/views/finance/laborInvoice/laborInvoice.vue#L476-L506`）
  3. 条件：仅在弹出确认框且 currentRow.id 存在时（点「取 消」则 applyDialogVisible = false，不发包） → handleConfirmApply() 置 confirming = true，await confirmAgency({ id: this.currentRow.id }) 请求 POST /admin/invoiceAgency/confirmAgency。（`callId`: finance__laborInvoice__c017__confirmAgency） → 结果：代开申请确认提交至后端。 （`src/views/finance/laborInvoice/laborInvoice.vue#L1539-L1544`）
  4. 条件：无条件（按 errno 分支） → errno === 0 时 $message.success('已确认代开申请')、applyDialogVisible = false 并 getList()；否则 $message.warning(res.errmsg || '确认失败')；catch 中 $message.error('确认代开异常')；finally 复位 confirming = false。 → 结果：确认成功后关闭弹窗并刷新列表中的开票状态；按钮 loading 复位。 （`src/views/finance/laborInvoice/laborInvoice.vue#L1545-L1557`）

### 查看代开详情、确认代开与获取付款码（`flow_agency_detail_and_pay_code`）
- **触发入口**：`行内「代开详情」→ 详情内「确认代开申请」/「获取付款码」→ 付款码弹窗「刷新付款码」` / `@click="openAgencyDetailDialog(scope.row)" → @click="handleConfirmFromView" / @click="handleGetPayCodeInDetail" → @click="refreshPayCode"`（`src/views/finance/laborInvoice/laborInvoice.vue#L173-L178`, `src/views/finance/laborInvoice/laborInvoice.vue#L537-L554`, `src/views/finance/laborInvoice/laborInvoice.vue#L576-L579`）
- **前置条件**：「代开详情」仅在 scope.row.invoiceStatus > 0 时渲染；详情内「获取付款码」仅当 canGetPayCode(currentRow.invoiceStatus) 即 status === 6；「确认代开申请」仅当 canConfirmAgency(currentRow.invoiceStatus) 即 [1, 3, 15].includes(status)
  1. 条件：仅在 status > 0 且 row.id 存在时 → openAgencyDetailDialog(row) 复制 currentRow = { ...row }、清空 agencyDetail，打开遮罩 $loading('查询代开详情...')，await getAgencyDetail({ id: row.id }) 请求 GET /admin/invoiceAgency/getAgencyDetail。（`callId`: finance__laborInvoice__c018__getAgencyDetail） → 结果：取得该条代开申请单的税局明细。 （`src/views/finance/laborInvoice/laborInvoice.vue#L1559-L1568`）
  2. 条件：仅在 res.errno === 0 时 → agencyDetail = res.data || {} 并 viewDialogVisible = true 打开「代开详情」弹窗（明细按 ysxwfsd / zgswjgmc / jmsfe / ybse / shrq / shyjsm 逐行 v-if 展示，全空则显示 el-empty「暂无详情」）；否则 $message.warning(res.errmsg || '查询代开详情失败')；catch 中 error('查询代开详情异常')；finally 关闭遮罩。 → 结果：展示应税行为发生地、主管税务机关、减免税额、应补税额、审核日期与审核意见。 （`src/views/finance/laborInvoice/laborInvoice.vue#L1569-L1580`, `src/views/finance/laborInvoice/laborInvoice.vue#L514-L535`）
  3. 条件：仅在 canConfirmAgency(currentRow.invoiceStatus) 即 [1, 3, 15].includes(status) 时按钮可见 → handleConfirmFromView() 置 confirming = true，await confirmAgency({ id: this.currentRow.id }) 请求 POST /admin/invoiceAgency/confirmAgency；errno === 0 时 $message.success('已确认代开申请')、viewDialogVisible = false 并 getList()，否则 $message.warning(res.errmsg || '确认失败')，finally 复位 confirming。（`callId`: finance__laborInvoice__c019__confirmAgency） → 结果：在详情弹窗内直接完成确认代开（与提交确认弹窗是不同的调用点，属同一接口的第二个 callId）。 （`src/views/finance/laborInvoice/laborInvoice.vue#L1582-L1600`）
  4. 条件：仅在 canGetPayCode(currentRow.invoiceStatus) 即 status === 6（待缴款）时按钮可见 → handleGetPayCodeInDetail() 先 viewDialogVisible = false 关闭详情，再在 $nextTick 调用 handleGetPayCode(row)：currentRow = row、payCodeUrl = ''、payCodeDialogVisible = true 打开「付款码」弹窗，并 await loadPayCode(row.id)。 → 结果：先关详情再开付款码，避免弹窗叠压。 （`src/views/finance/laborInvoice/laborInvoice.vue#L1602-L1618`）
  5. 条件：无条件（进入付款码弹窗即请求） → loadPayCode(id) 置 payCodeLoading = true 并打开遮罩 $loading('正在获取付款码...')，await getPayCode({ id }) 请求 GET /admin/invoiceAgency/getPayCode；errno === 0 时 payCodeUrl = res.data || ''（为空时 $message.warning('未获取到付款码')）并 getList() 刷新状态；否则 $message.warning(res.errmsg || '获取付款码失败')；catch 中 error('获取付款码异常')；finally 关闭遮罩并复位 payCodeLoading。（`callId`: finance__laborInvoice__c020__getPayCode） → 结果：弹窗内以 img 展示缴款二维码（v-if="payCodeUrl"），供银行 APP 或支付宝扫码缴税。 （`src/views/finance/laborInvoice/laborInvoice.vue#L1625-L1646`, `src/views/finance/laborInvoice/laborInvoice.vue#L566-L574`）
  6. 条件：仅在 currentRow.id 存在时 → 「刷新付款码」refreshPayCode() 先清空 payCodeUrl（弹窗回到 el-empty「未获取到付款码」），再 await loadPayCode(this.currentRow.id) 重新请求同一接口。 → 结果：重新生成的付款码替换旧图（复用 loadPayCode 调用点）。 （`src/views/finance/laborInvoice/laborInvoice.vue#L1619-L1624`）

### 点击姓名打开用户抽屉（`flow_open_user_drawer`）
- **触发入口**：`个人信息列中的姓名（有 userId 时带 xhy-link-o 可点击样式）` / `@click="drawerOpen({type:'toUser',idObj:{userId: scope.row.userId}})"`（`src/views/finance/laborInvoice/laborInvoice.vue#L65-L68`）
- **前置条件**：commonMixins.drawerOpen 先按 type === 'toUser' 检查 isIdEmpty(idObj.userId)，为空则直接 return，不打开抽屉
  1. 条件：仅在 scope.row.userId 非空时 → drawerOpen({ type: 'toUser', idObj: { userId } }) 在 $nextTick 中取 this.$refs.userDrawer 并调用其 openDrawer(idObj)（若抽屉未挂载则 console.warn 且不报错），抽屉组件由 commonMixins 的 components 注入的 user-drawer 提供。 → 结果：用户抽屉（userDrawer）展示该用户的基本信息、标签与最新动态，列表页不跳转。 （`src/views/finance/laborInvoice/laborInvoice.vue#L65-L68`, `src/views/finance/laborInvoice/laborInvoice.vue#L603-L606`, `src/common/mixins/commonMixins.js#L38-L57`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `finance__laborInvoice__c001__getLaborList` | 初始化/加载 | `GET /admin/invoiceAgency/feeList` | `39c49d86f99dfe67b65893455accf0352ed2a94f3a5cfdf0617add3a42f4a66b` | - | `src/views/finance/laborInvoice/laborInvoice.vue#L887` |
| `finance__laborInvoice__c002__syncTaxLoginStatus` | 刷新登录态 | `POST /admin/invoiceAgency/syncTaxLoginStatus` | `cb7a660dcd85d5fa433d1c59b055e9186c672920a80daa083809511ea7183d3b` | if (this.syncTaxLoginLoading) { return; } | `src/views/finance/laborInvoice/laborInvoice.vue#L937` |
| `finance__laborInvoice__c003__exportLaborList` | 导出 | `GET /admin/invoiceAgency/exportFeeList` | `acd8c3e9fd0e9ec3863ddb04db500e67350492a3caca2d863ca941d65bcda4ba` | - | `src/views/finance/laborInvoice/laborInvoice.vue#L977-L981` |
| `finance__laborInvoice__c004__importLaborList` | input | `POST /admin/invoiceAgency/importFeeList` | `b8e5089cc3b63ddf6014758665df9420a6460432681b2f7ccee39318746b2642` | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1007` |
| `finance__laborInvoice__c005__getAgencyInfo` | 编辑 | `GET /admin/invoiceAgency/getAgencyInfo` | `42e562b6322a203ce0410925c538373f5950a390a87f689234c36bfd794fd98d` | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1089` |
| `finance__laborInvoice__c006__deleteLabor` | 删除 | `POST /admin/invoiceAgency/deleteFee` | `3af91e4a3d5968d506d07bf02bca1e0f530242b91de238acbc58b2e1325ddf7f` | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1129` |
| `finance__laborInvoice__c007__updateLabor` | 确 定 | `POST /admin/invoiceAgency/updateFee` | `cc39939f922c168af35f27cf8acb86351640327e82b067033d5035984c8888c1` | if (this.isEdit) | `src/views/finance/laborInvoice/laborInvoice.vue#L1169` |
| `finance__laborInvoice__c008__addLabor` | 确 定 | `POST /admin/invoiceAgency/addFee` | `50c98d7c4f810615798a13b07a6836bce067c675324c1ca1a6fffb0c41904f33` | else of if (this.isEdit) | `src/views/finance/laborInvoice/laborInvoice.vue#L1171` |
| `finance__laborInvoice__c009__getTaxBureauRegions` | loadTaxBureauRegions | `GET /admin/invoiceAgency/taxBureauRegions` | `a925bff04bd1adb3c28af63bcbff3492a52ce81764442f43a7d5f297cb74261d` | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1196` |
| `finance__laborInvoice__c010__getTaxHappenRegions` | loadTaxHappenRegions | `GET /admin/invoiceAgency/taxHappenRegions` | `72eced5e9dc2631f0145ef8d17ef9daa6fe1362f22238b3acff6efd5af7c5fdd` | if (taxHappenRegions.length) return; | `src/views/finance/laborInvoice/laborInvoice.vue#L1235` |
| `finance__laborInvoice__c011__getAgencySetting` | loadAgencySetting | `GET /admin/invoiceAgency/agencySetting` | `7d4d19cc08e1e456d5235f7f4c1f456ba87c96864f785d7ff83a6d6ef7c22335` | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1254` |
| `finance__laborInvoice__c012__saveAgencySetting` | 保 存 | `POST /admin/invoiceAgency/saveSetting` | `6ce19bf6ebcca00b5451520e85afea34a9d7f80e28f77e3a21bae7e4981d4b8a` | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1296` |
| `finance__laborInvoice__c013__getAgencyInfoByUserId` | 请输入手机号/姓名搜索 | `GET /admin/invoiceAgency/getAgencyInfoByUserId` | `3baf0904306eb0362d4561909e8c2ef03555a69024d00dd5df570d5bfb45ab36` | if (!user \|\| !user.userId) { this.form.userId = ''; this.form.username = ''; this.form.mobile = | `src/views/finance/laborInvoice/laborInvoice.vue#L1334` |
| `finance__laborInvoice__c014__getExistFeeName` | fetchFeeSuggestions | `GET /admin/invoiceAgency/existFeeName` | `29b09c8b799911930046ae0f8e17f46f56e048bf55995541cde2ae3f2e5c01a1` | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1384` |
| `finance__laborInvoice__c015__syncInvoiceStatus` | 刷新 | `POST /admin/invoiceAgency/syncInvoiceStatus` | `7a1282f828ba1ca5f163c299f46ba9fe9ac7f5e5c3e18a9f1f37f0787d7e7131` | if (!row \|\| !row.userId) { this.$message.warning('该记录缺少 userId，无法刷新'); return; } | `src/views/finance/laborInvoice/laborInvoice.vue#L1414` |
| `finance__laborInvoice__c016__applyAgency` | {{ getApplyBtnText(scope.row.invoiceStatus) }} | `POST /admin/invoiceAgency/applyAgency` | `467ae7a743ab49742ba7ad81f1024a586149a92eb1f82729442cc1be1b813448` | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1523` |
| `finance__laborInvoice__c017__confirmAgency` | 确认代开申请 | `POST /admin/invoiceAgency/confirmAgency` | `8a44cbf7905be97d5fc840e86bbe299960e7a98f8b8b7422c156f50d82e9a1b5` | if (!this.currentRow \|\| !this.currentRow.id) return; | `src/views/finance/laborInvoice/laborInvoice.vue#L1544` |
| `finance__laborInvoice__c018__getAgencyDetail` | 代开详情 | `GET /admin/invoiceAgency/getAgencyDetail` | `7d2eae18707df954908b4d5c33a4346869eeba46f4a01849447183feb0251b89` | if (!row \|\| !row.id) return; | `src/views/finance/laborInvoice/laborInvoice.vue#L1568` |
| `finance__laborInvoice__c019__confirmAgency` | 确认代开申请 | `POST /admin/invoiceAgency/confirmAgency` | `8a44cbf7905be97d5fc840e86bbe299960e7a98f8b8b7422c156f50d82e9a1b5` | if (!this.currentRow \|\| !this.currentRow.id) return; | `src/views/finance/laborInvoice/laborInvoice.vue#L1587` |
| `finance__laborInvoice__c020__getPayCode` | loadPayCode | `GET /admin/invoiceAgency/getPayCode` | `f77c4a6665be5ca1addf1292ff4a1138b01eddbf8061a22e75606f525cdeca90` | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1630` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `finance__laborInvoice__c001__getLaborList` | `data.total` | `total` | 是 | - | `src/views/finance/laborInvoice/laborInvoice.vue#L890` |
| `finance__laborInvoice__c001__getLaborList` | `data.list` | `list` | 是 | - | `src/views/finance/laborInvoice/laborInvoice.vue#L892` |
| `finance__laborInvoice__c001__getLaborList` | `data.totalAmount` | `totalAmount` | 是 | - | `src/views/finance/laborInvoice/laborInvoice.vue#L901` |
| `finance__laborInvoice__c004__importLaborList` | `data.success` | `success` | 是 | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1014` |
| `finance__laborInvoice__c004__importLaborList` | `data.fail` | `fail` | 是 | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1015` |
| `finance__laborInvoice__c004__importLaborList` | `data.errors` | `errors` | 是 | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1017` |
| `finance__laborInvoice__c004__importLaborList` | `data.errors.length` | `errors.length` | 是 | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1017` |
| `finance__laborInvoice__c004__importLaborList` | `data.errors.length` | `errors.length` | 是 | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1018` |
| `finance__laborInvoice__c004__importLaborList` | `data.errors.slice` | `errors.slice` | 是 | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1019` |
| `finance__laborInvoice__c005__getAgencyInfo` | `data.matterName` | `matterName` | 是 | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1093` |
| `finance__laborInvoice__c005__getAgencyInfo` | `data.feeName` | `feeName` | 是 | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1094` |
| `finance__laborInvoice__c005__getAgencyInfo` | `data.userId` | `userId` | 是 | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1095` |
| `finance__laborInvoice__c005__getAgencyInfo` | `data.username` | `username` | 是 | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1096` |
| `finance__laborInvoice__c005__getAgencyInfo` | `data.mobile` | `mobile` | 是 | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1097` |
| `finance__laborInvoice__c005__getAgencyInfo` | `data.companyName` | `companyName` | 是 | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1098` |
| `finance__laborInvoice__c005__getAgencyInfo` | `data.companyJob` | `companyJob` | 是 | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1099` |
| `finance__laborInvoice__c005__getAgencyInfo` | `data.idCard` | `idCard` | 是 | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1100` |
| `finance__laborInvoice__c005__getAgencyInfo` | `data.idCardPicFront` | `idCardPicFront` | 是 | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1101` |
| `finance__laborInvoice__c005__getAgencyInfo` | `data.idCardPicBack` | `idCardPicBack` | 是 | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1102` |
| `finance__laborInvoice__c005__getAgencyInfo` | `data.bank` | `bank` | 是 | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1103` |
| `finance__laborInvoice__c005__getAgencyInfo` | `data.bankNo` | `bankNo` | 是 | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1104` |
| `finance__laborInvoice__c005__getAgencyInfo` | `data.amount` | `amount` | 是 | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1105` |
| `finance__laborInvoice__c005__getAgencyInfo` | `data.businessContract` | `businessContract` | 是 | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1106` |
| `finance__laborInvoice__c011__getAgencySetting` | `data.taxRegion` | `taxRegion` | 是 | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1259` |
| `finance__laborInvoice__c011__getAgencySetting` | `data.taxRegion.split` | `taxRegion.split` | 是 | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1260` |
| `finance__laborInvoice__c011__getAgencySetting` | `data.buyerName` | `buyerName` | 是 | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1263` |
| `finance__laborInvoice__c011__getAgencySetting` | `data.buyerTaxNo` | `buyerTaxNo` | 是 | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1264` |
| `finance__laborInvoice__c011__getAgencySetting` | `data.taxTypeNo` | `taxTypeNo` | 是 | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1265` |
| `finance__laborInvoice__c011__getAgencySetting` | `data.itemAlias` | `itemAlias` | 是 | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1266` |
| `finance__laborInvoice__c011__getAgencySetting` | `data.taxBureau` | `taxBureau` | 是 | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1267` |
| `finance__laborInvoice__c011__getAgencySetting` | `data.taxRate` | `taxRate` | 是 | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1268` |
| `finance__laborInvoice__c013__getAgencyInfoByUserId` | `data.username` | `username` | 是 | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1337` |
| `finance__laborInvoice__c013__getAgencyInfoByUserId` | `data.mobile` | `mobile` | 是 | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1338` |
| `finance__laborInvoice__c013__getAgencyInfoByUserId` | `data.idCard` | `idCard` | 是 | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1339` |
| `finance__laborInvoice__c013__getAgencyInfoByUserId` | `data.idCardPicFront` | `idCardPicFront` | 是 | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1340` |
| `finance__laborInvoice__c013__getAgencyInfoByUserId` | `data.idCardPicBack` | `idCardPicBack` | 是 | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1341` |
| `finance__laborInvoice__c013__getAgencyInfoByUserId` | `data.companyName` | `companyName` | 是 | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1342` |
| `finance__laborInvoice__c013__getAgencyInfoByUserId` | `data.companyJob` | `companyJob` | 是 | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1343` |
| `finance__laborInvoice__c013__getAgencyInfoByUserId` | `data.bank` | `bank` | 是 | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1344` |
| `finance__laborInvoice__c013__getAgencyInfoByUserId` | `data.bankNo` | `bankNo` | 是 | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1345` |
| `finance__laborInvoice__c016__applyAgency` | `data.sfmxList` | `sfmxList` | 是 | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1525` |
| `finance__laborInvoice__c016__applyAgency` | `data.ybsfeSum` | `ybsfeSum` | 是 | - | `src/views/finance/laborInvoice/laborInvoice.vue#L1526` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__util__choseMemberUser`（`src/components/util/choseMemberUser.vue`，确定性：`conditional`）
  - `comp__components__laborInvoice__laborContractSetting`（`src/components/laborInvoice/laborContractSetting.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `window_open` → `invoiceImg`（参数：无，`src/views/finance/laborInvoice/laborInvoice.vue#L1403`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__util__choseMemberUser`：「选择用户」表单项挂载共享选人组件 choseMemberUser（choseType="user"、placeholder「请输入手机号/姓名搜索」、:selectedUserId="form.userId"），内部以 people_member 远程搜索并按 userId = v.id 回传，选中后 @change 触发 handleUserChange 自动带出身份与银行信息；resetForm 时调用其 reset() 复位。（`src/views/finance/laborInvoice/laborInvoice.vue#L227-L235`, `src/views/finance/laborInvoice/laborInvoice.vue#L1059-L1062`, `src/components/util/choseMemberUser.vue#L184-L194`）
- **[shared_component_open]** `comp__components__laborInvoice__laborContractSetting`：页面底部常驻挂载劳务合同模板设置组件 labor-contract-setting（ref="laborContractSetting"），「劳务合同设置」按钮调用 $refs.open() 唤出；组件内部再调用 getLaborContractSetting / saveLaborContractSetting 两个接口维护模板背景、启用开关与正文。（`src/views/finance/laborInvoice/laborInvoice.vue#L603-L604`, `src/views/finance/laborInvoice/laborInvoice.vue#L1190-L1192`, `src/components/laborInvoice/laborContractSetting.vue#L142-L161`）
- **[shared_component_open]** `user-drawer（userDrawer 全局抽屉）`：点击列表姓名经 commonMixins.drawerOpen({ type: 'toUser' }) 在 $nextTick 调用 this.$refs.userDrawer.openDrawer(idObj)，以抽屉形式展示该用户的基本信息、标签与最新动态；memberDrawer 与 departDrawer 亦由该 mixin 注入但本页未调用。（`src/views/finance/laborInvoice/laborInvoice.vue#L66-L68`, `src/common/mixins/commonMixins.js#L38-L57`）
- **[file_upload_cos]** `src/api/cos.js#cosUploadFile（typeName='labor'，type='idcard' / 'contract'）`：身份证正面 / 反面与劳务合同均使用 el-upload 自定义 :http-request 走 COS 直传：cosUploadFile → cosUploadFileObj 先 requestCosAuth({ shId, typeName: 'labor', fileName }) 向服务端申请对象键与临时凭证（登录态必选），再 createCos 上传，成功后把返回地址写回 form.idCardPicFront / form.idCardPicBack / form.businessContract；其中上传前的 requestCosAuth 以 POST /cos/authV2 走 @/plugins/axios.js 封装（携带 Authorization 与 sign / signTimeStamp 加签头），仅 putObject 直连 COS 不经该封装。（`src/views/finance/laborInvoice/laborInvoice.vue#L1428-L1433`, `src/views/finance/laborInvoice/laborInvoice.vue#L1462-L1479`, `src/views/finance/laborInvoice/laborInvoice.vue#L256-L303`）
- **[file_export]** `/admin/invoiceAgency/exportFeeList 返回的下载地址（window.location.href）`：导出确认后请求 exportFeeList，成功时直接 window.location.href = res.data 让浏览器下载后端生成的 Excel；导出期间显示 lock 遮罩，finally 关闭。（`src/views/finance/laborInvoice/laborInvoice.vue#L969-L992`）
- **[external_link]** `invoiceImg（window.open(invoiceImg, '_blank') 新窗口预览发票图片）`：开票状态为 8（已开具）且行内 invoiceImg 非空时，点击状态标签以 window.open 在新标签页打开发票图片；窗口打开前若入参为空则提示「暂无发票图片」。（`src/views/finance/laborInvoice/laborInvoice.vue#L1397-L1404`, `src/views/finance/laborInvoice/laborInvoice.vue#L138-L145`）
- **[external_link]** `openWin(url)（合同 PDF 新标签页打开）`：previewContract(url) 调用 src/common/index.js#openWin：动态创建 <a target="_blank"> 并 click 后移除，从而在新标签页打开劳务合同 PDF。（`src/views/finance/laborInvoice/laborInvoice.vue#L1448-L1455`, `src/common/index.js#L239-L247`）
- **[storage_write]** `localStorage:taxHappenRegionsData`：税收发生地区域树首次从 /admin/invoiceAgency/taxHappenRegions 取得后，cleanEmptyChildren 处理并以 JSON.stringify 写入 localStorage（key 为模块级常量 TAX_HAPPEN_REGIONS_KEY = 'taxHappenRegionsData'）；下次进入页面优先读缓存，解析失败时 removeItem 清理后回源。（`src/views/finance/laborInvoice/laborInvoice.vue#L643-L644`, `src/views/finance/laborInvoice/laborInvoice.vue#L1223-L1240`）
- **[api_mutation]** `/admin/invoiceAgency 下写操作（addFee / updateFee / deleteFee / saveSetting / importFeeList / syncTaxLoginStatus / syncInvoiceStatus / applyAgency / confirmAgency）`：页面所有写操作均以「接口返回 errno === 0 判定成功 → $message.success/warning 提示 res.errmsg → 按需 getList() 刷新」的统一模式完成，无本地缓存联动；提交按钮普遍挂 v-prevent-re-click 防重复提交。（`src/views/finance/laborInvoice/laborInvoice.vue#L1166-L1180`, `src/views/finance/laborInvoice/laborInvoice.vue#L1296-L1303`, `src/views/finance/laborInvoice/laborInvoice.vue#L1515-L1557`）

- **边界/异常**：本次会话已加载过税收发生地（模块级 taxHappenRegions 非空）或 localStorage 存在可解析的 taxHappenRegionsData → loadTaxHappenRegions 直接命中缓存并 return，首屏不会发起 /admin/invoiceAgency/taxHappenRegions 请求（该 callId 在本页为条件性触发）；缓存 JSON.parse 抛错时才 removeItem 后回源。（`src/views/finance/laborInvoice/laborInvoice.vue#L1218-L1241`）
- **边界/异常**：/admin/invoiceAgency/feeList 返回 errno !== 0 → 仅 $message.warning(res.errmsg)，tableData / count / stats 保持上一次数据，不做清空与空态提示。（`src/views/finance/laborInvoice/laborInvoice.vue#L887-L905`）
- **边界/异常**：提交发放表单时 el-form 校验未通过（费用名称非中文 / 姓名空 / 手机号格式错 / 身份证号格式错 / 金额为空或格式错） → validate 回调 valid === false 直接 return，不发起 addFee / updateFee 请求，错误提示由 rules 渲染在对应表单项下方：feeName 为 required + pattern /^[\u4e00-\u9fa5]+$/（「费用名称只能输入中文」），mobile 用 validateMobile 调 $mobile，idCard 用 validateIdCard 调 $idCard，amount 用 validateAmount 调 isPriceValidate。（`src/views/finance/laborInvoice/laborInvoice.vue#L1143-L1146`, `src/views/finance/laborInvoice/laborInvoice.vue#L655-L682`, `src/views/finance/laborInvoice/laborInvoice.vue#L760-L779`）
- **边界/异常**：getAgencyInfo（编辑回显）请求抛异常 → catch 块为空注释「接口异常静默处理」，弹窗保持刚打开时的空表单，用户不会收到任何错误提示。（`src/views/finance/laborInvoice/laborInvoice.vue#L1112-L1118`）
- **边界/异常**：handleUserChange 中 getAgencyInfoByUserId 请求抛异常 → catch 中保留已写入的 form.userId，其余姓名 / 手机 / 身份证等字段不强制清空，并在 finally 中重新校验 username / mobile / idCard。（`src/views/finance/laborInvoice/laborInvoice.vue#L1349-L1355`）
- **边界/异常**：删除记录时在 $confirm 弹窗点击「取消」 → promise 走 .catch(() => {}) 被静默吞掉，既不提示也不发起 deleteFee 请求。（`src/views/finance/laborInvoice/laborInvoice.vue#L1121-L1141`）
- **边界/异常**：行开票状态为 0（未处理，如新导入的记录） → 命中 canApplyAgency([0, 5, 13]) 渲染「提交代开」按钮；因 scope.row.invoiceStatus > 0 为假，「代开详情」按钮不渲染。（`src/views/finance/laborInvoice/laborInvoice.vue#L163-L179`, `src/views/finance/laborInvoice/laborInvoice.vue#L1492-L1508`）
- **边界/异常**：行开票状态既不在 [0, 5, 13] 内又大于 0（如 4 待审核、6 待缴款、8 已开具、9 已作废） → 操作列第二行容器因 scope.row.invoiceStatus > 0 成立而显示，但只渲染「代开详情」（canApplyAgency 为假）；进入详情弹窗后，status === 6 额外出现「获取付款码」，1 / 3 / 15 额外出现「确认代开申请」，其余状态详情内两个按钮都不出现。（`src/views/finance/laborInvoice/laborInvoice.vue#L163-L179`, `src/views/finance/laborInvoice/laborInvoice.vue#L539-L553`, `src/views/finance/laborInvoice/laborInvoice.vue#L1492-L1508`）
- **边界/异常**：开票状态标签所在行不满足 invoiceStatus === 8 && scope.row.invoiceImg → @click.native 表达式返回 null，点击标签无任何反应，也不展示可点击的下划线样式（clickable-tag 只在该条件成立时附加）。（`src/views/finance/laborInvoice/laborInvoice.vue#L138-L145`）
- **边界/异常**：删除当前页最后一条记录且 page > 1 → 先 this.page-- 回退一页，再 getList() 刷新，避免停留在已空的页码上。（`src/views/finance/laborInvoice/laborInvoice.vue#L1130-L1136`）
- **边界/异常**：导入时选择的文件大于 5MB，或未选中任何文件 → 大于 5MB 时 $message.warning('文件大小不能超过 5MB') 并 return；未选中文件时 input.value 已复位并直接 return，均不发起 importFeeList；此外文件框 accept 仅 .xlsx/.xls，且「导入说明」明确图片与 PDF 附件无法随表导入。（`src/views/finance/laborInvoice/laborInvoice.vue#L994-L1002`, `src/views/finance/laborInvoice/laborInvoice.vue#L26-L32`）
- **边界/异常**：导出确认弹窗被取消 → catch 后直接 return，不打开遮罩、不请求 exportFeeList，无任何提示。（`src/views/finance/laborInvoice/laborInvoice.vue#L969-L974`）
- **边界/异常**：从 @/api/laborInvoice.js 引入的 getLoginStatus 在页面中从未被调用，data 中的 loginValidMap 也没有任何写入点 → 该导入为死代码（未绑定任何方法 / 无入口），注释中「只有有效时列表上的提交代开/确认代开按钮才会出现」的实际逻辑并不存在：按钮显隐只取决于 canApplyAgency / canConfirmAgency 对 invoiceStatus 的判断，税局登录态有效性未参与前端按钮控制。（`src/views/finance/laborInvoice/laborInvoice.vue#L613-L634`, `src/views/finance/laborInvoice/laborInvoice.vue#L718-L720`, `src/views/finance/laborInvoice/laborInvoice.vue#L163-L179`）
- **边界/异常**：接口在 HTTP / 网络层失败被 axios 响应拦截器 reject（拦截器先弹出全局「后台不能连接，请检查网络或联系协会易系统管理员」再 reject），而非返回业务 errno → handleSyncTaxLoginStatus 与 handleExportLaborList 在发请求的 try/finally 中均无 catch（export 仅在 $confirm 外包了用于取消返回的 catch），submitForm / submitSettingForm 的 el-form validate 回调与 onImportLaborFile 的 .then 链也未捕获：业务提示与关闭/刷新动作不执行，async 调用产生未捕获 rejection（loading / 全屏遮罩由 finally 复位）；handleDelete 的 .catch(() => {}) 会把 deleteFee 的 rejection 与用户取消一起静默吞掉；handleSyncInvoiceStatus、handleApplyAgency、handleConfirmApply、handleConfirmFromView、openAgencyDetailDialog、loadPayCode 均有 catch 并提示对应「…异常」；handleEdit、handleUserChange 的 catch 为静默处理。（`src/views/finance/laborInvoice/laborInvoice.vue#L935-L955`, `src/views/finance/laborInvoice/laborInvoice.vue#L975-L992`, `src/views/finance/laborInvoice/laborInvoice.vue#L994-L1026`, `src/views/finance/laborInvoice/laborInvoice.vue#L1143-L1181`, `src/views/finance/laborInvoice/laborInvoice.vue#L1275-L1303`, `src/views/finance/laborInvoice/laborInvoice.vue#L1121-L1141`, `src/views/finance/laborInvoice/laborInvoice.vue#L1112-L1118`, `src/views/finance/laborInvoice/laborInvoice.vue#L1349-L1355`, `src/views/finance/laborInvoice/laborInvoice.vue#L1406-L1426`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：两个共享组件的内部交互未在本页切片内展开：choseMemberUser 内部按 choseType 分支远程搜索（type=user 时走 people_member 分页 50 条、jobLevel='y'），选中项以 userId = v.id 回传后才触发本页 handleUserChange；laborContractSetting 内部另调用 getLaborContractSetting / saveLaborContractSetting 维护模板，其保存校验与编辑器交互不在本页叙述范围。（`src/views/finance/laborInvoice/laborInvoice.vue#L227-L235`, `src/components/util/choseMemberUser.vue#L117-L120`, `src/components/laborInvoice/laborContractSetting.vue#L142-L161`）
- **[runtime_dependent]**（`refId=None`）：税收发生地区域树存放在组件外部的模块级变量 taxHappenRegions（源码注释「避免深度响应式」），模板通过 getTaxHappenRegions() 函数取值；接口返回前该函数返回空数组，级联选择器的 options 在请求完成后能否自动刷新取决于渲染时机，属于运行期依赖行为。（`src/views/finance/laborInvoice/laborInvoice.vue#L642-L644`, `src/views/finance/laborInvoice/laborInvoice.vue#L1243-L1246`, `src/views/finance/laborInvoice/laborInvoice.vue#L443-L454`）
- **[other]**（`refId=None`）：税局登录态相关能力仅停留在契约外的 getLoginStatus（未被调用）与 loginValidMap（无写入点）声明上，前端没有任何刷新/校验登录态的读取路径；本页仅能确认「刷新登录态」会触发后台异步同步（syncTaxLoginStatus）与「仅查看税局登录有效数据」筛选开关，二者对记录可见性的最终影响由后端 feeList 的 onlyLoggedIn 处理，前端不可见。（`src/views/finance/laborInvoice/laborInvoice.vue#L625`, `src/views/finance/laborInvoice/laborInvoice.vue#L693-L695`, `src/views/finance/laborInvoice/laborInvoice.vue#L877-L886`）
