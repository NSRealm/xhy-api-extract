# `/finance/wxPayReconcileList` — 财务管理 > 微信支付对账

- **`pageId`**：`finance__wxPayReconcileList` · **菜单域**：`finance` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/finance/wxPayReconcile/wxPayReconcileList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2677-L2685`

## 一、页面概览

「微信支付对账」列表页（/finance/wxPayReconcileList）位于「财务管理 -> 微信支付对账」，展示按账单日期导入的微信对账单与平台支付流水的对账结果（微信/平台笔数、收入、退款、异常笔数与对账状态）。左侧菜单显隐由后端返回的角色路由 res.path 动态重算，登录后可直接用 URL 访问，本路由无 meta.adminPerm 级别限制。核心交互为：按账单日期区间与对账状态筛选、分页、「导入账单」弹窗上传微信对账单（含文件名日期自动回填与重复日期二次确认）、删除某日对账记录、进入对账详情。页面 4 条接口全部由 /admin/pay_notify/wxReconcile/* 提供并经 Bearer Token 鉴权，导入成功与行内「详情」都会跳转 finance__wxPayReconcileDetail。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「财务管理 -> 微信支付对账」进入 /finance/wxPayReconcileList；进入后由导入成功回调或行内「详情」按钮跳转至 /finance/wxPayReconcileDetail 对账详情页。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/finance/wxPayReconcileList`） · 静态隐藏：`True`
- 路由在 asyncRouterMap 中静态声明 meta.hidden: true（staticHidden 为真），未配置 meta.adminPerm，也不在 permission.js 的 whiteList 与任何硬编码隐藏名单内。
- 运行时由 permission.js 第 42–44 行按后端返回的角色路由重算 child.meta.hidden：child.meta.adminPerm 为空时取 !checkPathExistence(role, '/finance', '/finance/wxPayReconcileList')，即后端 res.path 含该路径则左侧菜单显示、未含则隐藏——该重算只决定左侧导航显隐。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 集合（['/printf', '/certAutoForNode', '/member-view-iframe', '/audit-user-iframe', '/subFormList']）内，进入前必须先通过登录态校验：getShId()/getAdminId()/getAuthorization() 任一为空即 next({path:'/login'})。
- 登录态就绪后动态路由由 addRoutes 全量注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截；本路由 meta 中不含 adminPerm，因此不会因后端未下发该菜单路径而被拦截，菜单路径只影响第一层左侧导航显隐。

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部「有差异：」统计项仅在 diffCount 为真时渲染（v-if="diffCount"）。
- 分页条仅在 total > 0 时渲染（v-if="total > 0"）。
- 表格空态插槽渲染 el-empty「暂无对账记录，请先导入微信账单」，并在其中内嵌一个「导入账单」按钮（与工具栏按钮同调 openImportDialog）。
- 异常笔数大于 0 时单元格套用 .text-warn 变色（:class="{ 'text-warn': scope.row.abnormalCount > 0 }"）。
- 导入弹窗内「开始导入」按钮在 submitting 为真时进入 loading 态，并挂 v-prevent-re-click 指令防重复提交；「取 消」按钮只把 dialogVisible 置 false。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联 4 条 xhy-api 后端接口契约（/admin/pay_notify/wxReconcile/checkDate、/importBill、/list、/delete），均需经 org.springframework.security.web.authentication.AuthenticationFilter 配合 com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份；checkDate / list / delete 三个调用点由全局 Axios 封装的 http.get、http.post 计算并附加 MD5 sign 与 signTimeStamp 请求头（shId 由页面显式传入，缺失时 handleCommonParams 兜底注入），importBill 走 http.upload 的 multipart/form-data 上传，只带 Bearer Token、不附加 sign / signTimeStamp 签名头。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件 → 组件 mixins 声明为 [mixin, pageStateMixin]，pageStateMixin 的 created 先于组件自身 created 执行：以 this.$route.fullPath 为 key 从 Vuex pageCommonState 取出同名对象，逐字段回写到本实例；src/common/mixin.js 同时注入 branchIdMixin/haveBranch 等公共 data 与 branchListMixin/chamberDisplayName 等 mapGetters。；结果：本页未声明 needSetDataKeyMixin，还原阶段实际没有字段被覆盖；销毁时也只会提交一个空占位对象，不做真实页面状态缓存。 （证据：`src/common/pageStateMixin.js#L10-L20`, `src/common/mixin.js#L286-L290`, `src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L129-L132`）
2. **[created]** 条件：无条件 → created() 直接调用 this.getList()（未 await、无串行依赖）：getList 先置 tableLoading = true，再由 setParams() 组装 shId=$getShId()、page、limit=size、startTime/endTime（timePickArr 为空数组时两者均为 ''），status !== '' 时才追加 params.status，随后 await wxReconcileList(params) 请求 /admin/pay_notify/wxReconcile/list。（覆盖 `callId`: finance__wxPayReconcileList__c003__wxReconcileList）；结果：res.errno === 0 时 applyListData 写入 list（逐行 normalizeRow 归一 id = item.id ?? item.reconcileId 并生成序号）、total = data.count || 0、diffCount = data.diffCount ?? 0，并在 $nextTick 调 tableRef.doLayout()；errno !== 0 时 $message.warning(res.errmsg) 且保留上一次列表。 （证据：`src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L157-L159`, `src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L194-L207`, `src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L209-L216`, `src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L219-L233`）

## 四、用户核心交互流

### 按账单日期区间与对账状态筛选列表（`flow_filter_by_date_and_status`）
- **触发入口**：`账单日期（daterange 开始/结束日期）与「对账状态」下拉（全部 / 已对平 / 有差异）` / `@change="onFilterChange"`（`src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L18-L29`, `src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L33-L35`）
- **前置条件**：对账状态下拉以 statusOptions（RECONCILE_STATUS.MATCHED 映射「已对平」、RECONCILE_STATUS.DIFF 映射「有差异」）为选项且带 clearable，清空后 status 为 ''，setParams 便不再带 status 字段
  1. 条件：无条件 → onFilterChange 由 debounce(function () { this.page = 1; this.getList() }, 200) 包裹：先把 page 复位为 1，再重新请求 /admin/pay_notify/wxReconcile/list；200ms 内的连续改选被合并，只发最后一次。 → 结果：列表、total 与 diffCount 按新的日期区间/状态刷新，tableLoading 全程控制表格遮罩。 （`src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L181-L184`, `src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L194-L207`）

### 切换每页条数与翻页（`flow_pagination`）
- **触发入口**：`分页条（layout: total, sizes, prev, pager, next）` / `@size-change="handleSizeChange" @current-change="handleCurrentChange"`（`src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L99-L110`）
- **前置条件**：分页条仅在 total > 0 时渲染（v-if="total > 0"），page-sizes 固定为 [10, 20, 50]
  1. 条件：无条件 → handleSizeChange 与 handleCurrentChange 均不接收参数、只调用 this.getList()；page 与 size 由 :current-page.sync / :page-size.sync 在事件前已双向写回，getList 用新的 page/size 重新请求列表。 → 结果：按新页码/页容量重新渲染表格行（normalizeRow 的序号按 (this.page - 1) * this.size + index + 1 重算）。 （`src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L186-L192`, `src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L240-L246`）

### 导入微信支付对账单（`flow_import_wx_bill`）
- **触发入口**：`导入账单` / `@click="openImportDialog"`（`src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L40`, `src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L47`）
- **前置条件**：工具栏与表格空态各有一个「导入账单」入口，均只把 importDialogVisible 置 true；弹窗内必须已选账单文件且已填账单日期，否则 submitImport 在发请求前直接拦截
  1. 条件：无条件 → openImportDialog() 把 importDialogVisible 置 true，渲染折叠本地子组件 import-bill-dialog（:visible.sync="importDialogVisible"、:imported-bill-dates="importedBillDates"，后者是 computed：this.list.map(item => item.billDate).filter(Boolean)）。 → 结果：弹出「导入微信账单」对话框（append-to-body、:close-on-click-modal="false"），内含账单文件（accept ".xlsx,.xls,.csv"、:auto-upload="false"）与账单日期两项必填。 （`src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L112-L117`, `src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L152-L155`, `src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L163-L165`, `src/views/finance/wxPayReconcile/components/importBillDialog.vue#L2-L50`）
  2. 条件：仅在 el-upload 的 :on-change 回调触发（用户选中文件）时 → handleFileChange(file, fileList) 先执行 this.fileList.splice(0, 1, fileList[fileList.length - 1]) 只保留最后一个文件，再调 tryAutoFillBillDate(file.name)：若 formBillDate 已有值则直接 return；否则依次用 /(\d{4}-\d{2}-\d{2})/ 与 /(\d{4}\d{2}\d{2})/ 从文件名提取日期，8 位数字补成 yyyy-MM-dd，并仅在 new Date(val).getTime() <= Date.now() 时回填 formBillDate。 → 结果：账单日期被自动填入（文件名无日期或解析出未来日期则不填），日期选择器另用 billDatePickerOptions.disabledDate 禁止 time.getTime() > Date.now() 的未来日期。 （`src/views/finance/wxPayReconcile/components/importBillDialog.vue#L27-L37`, `src/views/finance/wxPayReconcile/components/importBillDialog.vue#L83-L87`, `src/views/finance/wxPayReconcile/components/importBillDialog.vue#L116-L143`）
  3. 条件：无条件（点击「开始导入」即进入，发请求前先做前置校验） → submitImport 先做两道前置：if (!this.formBillDate) 时 return this.$message.warning('请选择账单日期')；再取 rawFile = this.fileList[0]?.raw，if (!rawFile) 时 return this.$message.warning('请选择账单文件')。两道都通过后 await this.confirmDuplicateImportIfNeeded(this.formBillDate)。 → 结果：任一前置不满足即中断，不产生任何网络请求。 （`src/views/finance/wxPayReconcile/components/importBillDialog.vue#L54`, `src/views/finance/wxPayReconcile/components/importBillDialog.vue#L200-L212`）
  4. 条件：仅在 !imported（isBillDateImported(billDate) 为 false，即所选日期不在父页传入的 importedBillDates 中）时 → 调用 GET /admin/pay_notify/wxReconcile/checkDate 校验该日期是否已有对账记录，入参 shId = this.$getShId()、billDate。（`callId`: finance__wxPayReconcileList__c001__checkWxReconcileDate） → 结果：res.errno !== 0 时 $message.warning(res.errmsg || '日期校验失败') 并返回 false（放弃导入）；否则 imported = res?.data?.exists === true（严格等于布尔 true 才算已存在）。 （`src/views/finance/wxPayReconcile/components/importBillDialog.vue#L155-L157`, `src/views/finance/wxPayReconcile/components/importBillDialog.vue#L164-L176`）
  5. 条件：仅在 imported 为真（本地日期集合命中，或 checkDate 返回 data.exists === true）时 → 弹 this.$confirm「账单日期 <strong>billDate</strong> 已有对账记录，可以重复导入。继续导入时已存在的重复流水会跳过，只处理新增流水，是否继续？」，type: 'warning'、dangerouslyUseHTMLString: true、confirmButtonText「继续导入」、cancelButtonText「取消」。 → 结果：点「继续导入」返回 true 继续上传；点「取消」走 catch 返回 false，submitImport 在 if (!canContinue) 处直接 return，不上传文件。 （`src/views/finance/wxPayReconcile/components/importBillDialog.vue#L177-L195`, `src/views/finance/wxPayReconcile/components/importBillDialog.vue#L209-L212`）
  6. 条件：仅在 canContinue 为真时 → 组装 FormData 依次追加 file = rawFile、shId = this.$getShId()、billDate = this.formBillDate；置 submitting = true 并 this.$emit('loading-change', true)（父页 onImportLoading 随即 $loading({fullscreen: true, lock: true, text: '导入中…'})），然后 await importWxReconcileBill(formData) 以 multipart/form-data POST /admin/pay_notify/wxReconcile/importBill。（`callId`: finance__wxPayReconcileList__c002__importWxReconcileBill） → 结果：后端据此生成（或更新）该日对账记录并返回 reconcileId/id、billDate 与 reimport 标记，整个上传期间全屏 loading 锁屏。 （`src/views/finance/wxPayReconcile/components/importBillDialog.vue#L214-L222`, `src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L258-L265`）
  7. 条件：仅在 res.errno === 0 时 → const reimport = data.reimport === true || data.reimport === 1；按 reimport 选用 $message.success('已重新导入并更新该日对账记录') 或 $message.success('导入成功')；随后 dialogVisible = false 关闭弹窗（触发 @closed → handleClosed 清空 fileList、submitting 并 clearFiles），最后 $emit('success', { reconcileId: data.reconcileId ?? data.id, billDate: data.billDate || this.formBillDate })。 → 结果：父页收到 success 事件并进入导入成功后续处理，弹窗复位到初始状态。 （`src/views/finance/wxPayReconcile/components/importBillDialog.vue#L145-L149`, `src/views/finance/wxPayReconcile/components/importBillDialog.vue#L226-L233`）
  8. 条件：仅在父页 onImportSuccess 收到的 payload?.reconcileId 为真时 → 先 await this.getList() 刷新对账列表，然后 this.$router.push({ path: '/finance/wxPayReconcileDetail', query: { id: payload.reconcileId, billDate: payload.billDate || '' } })。 → 结果：离开列表页进入该账单日期的对账详情页；reconcileId 为空时只刷新列表、不跳转。 （`src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L171-L179`, `src/views/finance/wxPayReconcile/components/importBillDialog.vue#L230-L233`）

### 查看某日对账详情（`flow_view_detail`）
- **触发入口**：`详情` / `@click="goDetail(scope.row)"`（`src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L93`）
- **前置条件**：行数据已在 applyListData → normalizeRow 中归一 id = item.id ?? item.reconcileId；goDetail 内部先判 if (!row.id)，为空时 $message.warning('记录 id 无效') 并 return
  1. 条件：仅在 row.id 为真时 → this.$router.push({ path: '/finance/wxPayReconcileDetail', query: { id: row.id, billDate: row.billDate || '' } })。 → 结果：进入该条对账记录的详情页，query 同时带上 id 与 billDate。 （`src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L240-L246`, `src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L248-L256`）

### 删除某日的对账记录（`flow_delete_reconcile`）
- **触发入口**：`删除` / `@click="handleClear(scope.row)"`（`src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L94`）
- **前置条件**：先经 this.$confirm('确定删除 <billDate> 的对账数据吗？删除后再次导入会按新导入处理。', '提示', {type: 'warning'}) 二次确认，未确认则不进入删除分支
  1. 条件：仅在 $confirm 被确认后 → 打开全屏 $loading({fullscreen: true, lock: true, text: '删除中…'})，随后 await deleteWxReconcile({ shId: this.$getShId(), reconcileId: row.id, billDate: row.billDate }) 以 application/x-www-form-urlencoded POST /admin/pay_notify/wxReconcile/delete。（`callId`: finance__wxPayReconcileList__c004__deleteWxReconcile） → 结果：后端删除该账单日期的对账记录及其对比结果，请求期间全屏遮罩锁定交互。 （`src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L267-L275`）
  2. 条件：仅在 res.errno === 0 时 → $message.success('已删除') 后 await this.getList() 重新加载当前筛选条件下的列表。 → 结果：列表行、total 与「有差异」统计同步刷新，被删除的账单日期从 importedBillDates 中移除（后续再次导入不再触发重复提示）。 （`src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L276-L280`, `src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L152-L155`）
  3. 条件：仅在 res.errno !== 0 或请求抛错时 → errno !== 0 → return this.$message.warning(res.errmsg || '删除失败')；异常 → console.error('deleteWxReconcile failed:', e) 并 $message.error('操作失败')；finally 中 loading.close() 关闭全屏遮罩。 → 结果：失败时保留原列表数据并提示失败原因。 （`src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L276-L286`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `finance__wxPayReconcileList__c001__checkWxReconcileDate` | confirmDuplicateImportIfNeeded | `GET /admin/pay_notify/wxReconcile/checkDate` | `308921f8b3e3cbd11c3609f10707f42800de1049cbe7d04258b75403063a28f3` | if (!imported) | `src/views/finance/wxPayReconcile/components/importBillDialog.vue#L167-L170` |
| `finance__wxPayReconcileList__c002__importWxReconcileBill` | 开始导入 | `POST /admin/pay_notify/wxReconcile/importBill` | `ab635683939d64951bf6f1c44377194bdbaf6e4eae68b671257cc5be20a13ddf` | - | `src/views/finance/wxPayReconcile/components/importBillDialog.vue#L222` |
| `finance__wxPayReconcileList__c003__wxReconcileList` | 初始化/加载 | `GET /admin/pay_notify/wxReconcile/list` | `8bf59fd9892508d76d0811a68bce76ea00ce756d3963baffa6854d1900975315` | - | `src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L222` |
| `finance__wxPayReconcileList__c004__deleteWxReconcile` | 删除 | `POST /admin/pay_notify/wxReconcile/delete` | `350e55d74e93d0bceb828b1f1d23f77041091258acd2f499e4a2037060140815` | - | `src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L271-L275` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `finance__wxPayReconcileList__c001__checkWxReconcileDate` | `data.exists` | `exists` | 是 | - | `src/views/finance/wxPayReconcile/components/importBillDialog.vue#L175` |
| `finance__wxPayReconcileList__c002__importWxReconcileBill` | `data.reimport` | `reimport` | 是 | - | `src/views/finance/wxPayReconcile/components/importBillDialog.vue#L227` |
| `finance__wxPayReconcileList__c002__importWxReconcileBill` | `data.reconcileId` | `reconcileId` | 是 | - | `src/views/finance/wxPayReconcile/components/importBillDialog.vue#L231` |
| `finance__wxPayReconcileList__c002__importWxReconcileBill` | `data.id` | `id` | 是 | - | `src/views/finance/wxPayReconcile/components/importBillDialog.vue#L231` |
| `finance__wxPayReconcileList__c002__importWxReconcileBill` | `data.billDate` | `billDate` | 是 | - | `src/views/finance/wxPayReconcile/components/importBillDialog.vue#L232` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `finance__wxPayReconcileDetail`（参数：id, billDate，`src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L174-L177`）
  - `push` → `finance__wxPayReconcileDetail`（参数：id, billDate，`src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L252-L255`）

## 七、副作用与异常边界

- **[shared_component_open]** `src/views/finance/wxPayReconcile/components/importBillDialog.vue`：折叠本地子组件 import-bill-dialog 由 openImportDialog 置 importDialogVisible = true 打开，承担文件选择、文件名日期回填、重复日期确认与 multipart 上传全流程；双向绑定 update:visible 关闭。（`src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L112-L117`, `src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L163-L165`, `src/views/finance/wxPayReconcile/components/importBillDialog.vue#L90-L98`）
- **[route_navigation]** `finance__wxPayReconcileDetail`：导入成功（payload?.reconcileId 为真）的 onImportSuccess 与行内「详情」goDetail 都 $router.push 到 /finance/wxPayReconcileDetail，query 携带 id（reconcileId 或 row.id）与 billDate。（`src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L171-L179`, `src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L248-L256`）
- **[api_mutation]** `POST /admin/pay_notify/wxReconcile/importBill`：以 multipart/form-data 上传所选对账单（file / shId / billDate），后端写入或覆盖该日对账记录并触发与平台支付流水的自动对账，属不可逆写操作（重复导入只跳过已存在流水）。（`src/views/finance/wxPayReconcile/components/importBillDialog.vue#L214-L222`, `src/views/finance/wxPayReconcile/components/importBillDialog.vue#L226-L233`）
- **[vuex_write]** `Vuex:PAGE_COMMON_STATE`：页面销毁时 pageStateMixin.beforeDestroy 以 $route.fullPath 为 key 组装 needSetDataKeyMixin 指定字段并 commit('PAGE_COMMON_STATE')；本页未声明 needSetDataKeyMixin，因此只写入空占位对象，不会真正缓存日期区间或对账状态筛选。（`src/common/pageStateMixin.js#L22-L28`, `src/common/pageStateMixin.js#L35-L39`, `src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L132`）
- **[other]** `debounce(onFilterChange, 200)`：账单日期与对账状态两个筛选项共用 200ms 防抖的 onFilterChange，连续改选合并为最后一次查询。（`src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L181-L184`, `src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L18-L35`）

- **边界/异常**：/admin/pay_notify/wxReconcile/list 返回 errno !== 0 → $message.warning(res.errmsg) 后直接 return，列表、total、diffCount 保持上一次数据；请求异常则 console.error('wxReconcileList failed:', e) + $message.error('加载失败')，finally 中 tableLoading = false 解除表格遮罩。（`src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L222-L232`）
- **边界/异常**：导入弹窗未填账单日期或未选择文件即点「开始导入」 → 分别 $message.warning('请选择账单日期') / $message.warning('请选择账单文件') 后 return，不发起 checkDate、也不上传。（`src/views/finance/wxPayReconcile/components/importBillDialog.vue#L200-L207`）
- **边界/异常**：/admin/pay_notify/wxReconcile/checkDate 返回 errno !== 0 → $message.warning(res.errmsg || '日期校验失败') 并 return false，submitImport 停在 if (!canContinue) 处，本次导入被放弃。（`src/views/finance/wxPayReconcile/components/importBillDialog.vue#L171-L174`, `src/views/finance/wxPayReconcile/components/importBillDialog.vue#L209-L212`）
- **边界/异常**：/admin/pay_notify/wxReconcile/checkDate 请求本身 reject（网络/技术性异常，而非返回 errno !== 0） → confirmDuplicateImportIfNeeded 只把重复提示的 $confirm 包在 try 里，await checkWxReconcileDate 的拒绝直接向上抛；submitImport 的 await 位于其 try（第 221 行起）之前，因此 finally 不会执行——此时 submitting 尚未置 true、loading-change 也未发出，父页没有需要关闭的全屏 loading；全局 axios 响应拦截器先弹「后台不能连接，请检查网络或联系协会易系统管理员」再 reject，该拒绝随后进入 Vue 全局 errorHandler 被当作异常上报（非 $confirm 的 cancel，不会命中静默白名单），本页不再追加自己的提示，也不发起 importBill。（`src/views/finance/wxPayReconcile/components/importBillDialog.vue#L164-L176`, `src/views/finance/wxPayReconcile/components/importBillDialog.vue#L209-L222`, `src/plugins/axios.js#L177-L196`, `src/watchError.js#L23-L39`）
- **边界/异常**：重复日期确认框被取消（$confirm reject） → confirmDuplicateImportIfNeeded 的 catch 返回 false，submitImport 直接 return，不上传文件。（`src/views/finance/wxPayReconcile/components/importBillDialog.vue#L180-L195`）
- **边界/异常**：/admin/pay_notify/wxReconcile/importBill 返回 errno !== 0 或请求抛错 → errno !== 0 → $message.warning(res.errmsg || '导入失败')；异常 → console.error('importWxReconcileBill failed:', e) + $message.error('导入失败')；两种情况下 finally 都复位 submitting = false 并 $emit('loading-change', false) 关闭父页全屏 loading。（`src/views/finance/wxPayReconcile/components/importBillDialog.vue#L223-L240`, `src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L258-L265`）
- **边界/异常**：导入成功但后端未返回 reconcileId/data.id → payload.reconcileId 为空，onImportSuccess 只刷新列表，不执行 $router.push，停留在对账列表页。（`src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L171-L179`, `src/views/finance/wxPayReconcile/components/importBillDialog.vue#L230-L233`）
- **边界/异常**：点击某行「删除」但取消二次确认 → await this.$confirm 抛出 'cancel' rejection，后续 $loading、deleteWxReconcile 与 getList 均不执行（$confirm 位于方法内 try 之外、handleClear 自身不接这个拒绝）；但 Vue 全局 errorHandler 对 $confirm 取消的 'cancel' / 'close' 有白名单静默忽略（src/watchError.js#L27-L28），因此既无本页提示也不上报异常，本页不会残留 loading。（`src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L267-L269`, `src/main.js#L75`, `src/watchError.js#L23-L39`）
- **边界/异常**：对账记录行缺少 id 与 reconcileId（goDetail 判空） → $message.warning('记录 id 无效') 并 return，不跳转详情页。（`src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L248-L251`）
- **边界/异常**：导入弹窗关闭（@closed） → handleClosed 清空 fileList = []、submitting = false 并 this.$refs.uploadRef?.clearFiles()，下次打开不会残留上一次选择的文件。（`src/views/finance/wxPayReconcile/components/importBillDialog.vue#L8`, `src/views/finance/wxPayReconcile/components/importBillDialog.vue#L145-L149`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：左侧菜单是否显示本页取决于运行时后端角色路由是否含 /finance/wxPayReconcileList（permission.js 的 checkPathExistence），静态源码无法判定；列表内容、total/diffCount 与对账状态标签均由 /admin/pay_notify/wxReconcile/list 的实际返回与 RECONCILE_STATUS 枚举取值决定。（`src/permission.js#L42-L44`, `src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L289-L307`）
- **[other]**（`refId=None`）：导入弹窗的 el-upload 使用 :auto-upload="false" 且只做 accept=".xlsx,.xls,.csv" 的前端文件类型限制，不校验大小与表头内容，文件能否解析完全由后端 /admin/pay_notify/wxReconcile/importBill 判定；该弹窗目前作为折叠本地子组件计入本页，未拆为独立 pageId。（`src/views/finance/wxPayReconcile/components/importBillDialog.vue#L27-L38`, `src/views/finance/wxPayReconcile/wxPayReconcileList.vue#L112-L117`）
