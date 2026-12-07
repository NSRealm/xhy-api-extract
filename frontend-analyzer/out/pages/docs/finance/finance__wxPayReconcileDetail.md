# `/finance/wxPayReconcileDetail` — 财务管理 > 对账详情

- **`pageId`**：`finance__wxPayReconcileDetail` · **菜单域**：`finance` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2686-L2694`

## 一、页面概览

「对账详情」页（/finance/wxPayReconcileDetail）位于「财务管理 -> 对账详情」，展示单次微信支付对账的汇总卡片（微信/平台笔数、收入、退款、异常笔数、对账状态）与逐笔明细，并支持重新对账、逐笔修改对账结果、编辑对账备注。该菜单项的静态路由声明了 meta.hidden，但 permission.js 会用后端 res.path 的匹配结果重写该字段，显隐仍由后端菜单数据决定；路由本身需登录、不按后端菜单路径限制地址栏直达。首屏 created 读取 $route.query.id / billDate 后调用 loadDetail 拉取 /admin/pay_notify/wxReconcile/detail，明细里的平台订单号可打开共享抽屉 order-detail，顶部「返回」跳回对账列表页 finance__wxPayReconcileList（/finance/wxPayReconcileList）。

## 二、四层权限与入口约束

- **访问入口**：由「微信支付对账」列表页 finance__wxPayReconcileList（/finance/wxPayReconcileList）跳转进入，已确认的入口有两个：列表行「详情」按钮 goDetail(row) 跳转 ?id=row.id&billDate=row.billDate（wxPayReconcileList.vue 第 248–256 行；row.id 为空时先提示「记录 id 无效」并 return，不跳转），导入成功后 onImportSuccess(payload) 自动跳转 ?id=payload.reconcileId&billDate=payload.billDate（第 171–179 行；仅当 payload.reconcileId 存在时才跳转，且跳转前先 await getList() 刷新列表）；页内「返回」按钮再次 router.push 到 /finance/wxPayReconcileList。也可由已登录管理员直接通过 URL 访问。
- **URL 参数**：id=对账记录 ID（created 中赋给 this.reconcileId，作为 detail 与 rerun 的 reconcileId 参数；updateDetail 的两个调用点传的是明细行 id 的 detailId，不传 reconcileId；为空时 loadDetail 直接提示「缺少对账记录 id」且不发请求）；billDate=账单日期（赋给 this.billDateQuery，只在 summary.billDate 缺失时作为顶部「账单日期」的兜底展示值）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/finance/wxPayReconcileDetail`） · 静态隐藏：`True`
- 静态路由表声明了 meta.hidden: true（staticHidden），但未声明 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内（hardcodedHiddenOverrides 为空）
- permission.js 的 getAddRoute 第 42–44 行会用 else 分支（!checkPathExistence(role, '/finance', '/finance/wxPayReconcileDetail')）覆盖 child.meta.hidden：后端下发了 /finance/wxPayReconcileDetail 时左侧菜单显示，未下发时隐藏
- 因此该条目的可见性最终由后端 res.path 决定，静态声明只是初始值，运行时会被重算覆盖

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 permission.js 的 whiteList 数组内：第 158 行 whiteList.includes(to.path) 对该路径不成立，会继续执行后续校验
- 进入前须通过登录态校验：第 160–168 行要求 getShId() / getAdminId() / getAuthorization() 均有值，任一缺失时重定向到 /login
- 登录后动态路由由 addRouter 全量注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截直达（第 170–178 行）；本路由没有 meta.adminPerm，因此不按后端菜单路径限制地址栏直达

### 2.3 页内控件门控（`uiElementGuards`）
- 根容器带 v-loading="tableLoading"（el-table 上也另绑了同一个 tableLoading），loadDetail 期间整个页面容器被遮罩
- 「重新对账」按钮带 v-prevent-re-click 与 :loading="rerunLoading"，无 v-perm / v-if 权限守卫；但 rerunLoading 在 handleRerun 中从未被置 true，该 :loading 实际不会点亮，加载反馈来自全屏 $loading 遮罩
- 分页器 v-if="total > 0" 且 total = filteredList.length，过滤后没有明细时分页器整体不渲染
- 平台订单号单元格 v-if="scope.row.platformOutTradeNo" 且带 xhy-link-o 可点击样式，无值时该单元格为空且不可点击
- 「对账结果」下拉 :disabled="scope.row.resultSaving"，标签样式由 getMatchTagType 决定（matched → success、abnormal → danger、其余 → warning）
- 「对账备注」列的编辑按钮 @click.stop="openRemarkDialog(scope.row)"，点击不冒泡到表格行
- 备注弹窗 el-dialog 用 :visible.sync="remarkVis"、append-to-body、:close-on-click-modal="false"，「保 存」按钮带 :loading="remarkSaving" 与 v-prevent-re-click
- 顶部账单日期取 summary.billDate || billDateQuery || '-'，导入时间仅在 summary.importTime 存在时展示；微信笔数 / 平台笔数 / 对账状态缺失时回落 '-'，异常笔数回落 0

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 4 个调用点落到 3 条 xhy-api 接口（GET /admin/pay_notify/wxReconcile/detail、POST /admin/pay_notify/wxReconcile/rerun、POST /admin/pay_notify/wxReconcile/updateDetail 的两个调用点），均匹配到受保护的后端路由，需经 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；全局 Axios 封装自动注入 shId，并对 get/post 请求附加 MD5 sign 与 signTimeStamp 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 从 this.$route.query 取 id 与 billDate，分别赋给 this.reconcileId（|| '' 兜底）与 this.billDateQuery（|| '' 兜底）。；结果：得到后续请求所需的 reconcileId，以及顶部「账单日期」的兜底展示值。 （证据：`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L260-L262`）
2. **[created]** 条件：无条件（上一步赋值完成后立即调用 loadDetail()） → loadDetail()：reconcileId 为空时先 $message.warning('缺少对账记录 id') 并 return；否则置 tableLoading = true 并调用 wxReconcileDetail({shId: this.$getShId(), reconcileId})，成功后取 res.data.summary 赋给 summary、把 res.data.items 逐行补 resultSaving: false 赋给 allItems，resetPage 为真时 page 置 1，再调用 applyFilterDetailList() 生成 filteredList。（覆盖 `callId`: finance__wxPayReconcileDetail__c001__wxReconcileDetail）；结果：汇总卡片与明细表完成渲染（pagedList 由 filteredList 切片、total 由 filteredList.length 计算）；finally 中 tableLoading 复位为 false。 （证据：`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L263`, `src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L272-L306`）

## 四、用户核心交互流

### 重新对账（以系统计算覆盖全部明细）（`flow_rerun_reconcile`）
- **触发入口**：`重新对账` / `@click="handleRerun"`（`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L12-L18`）
- **前置条件**：按钮带 v-prevent-re-click（未传 binding 值，指令按默认 1000ms 禁用按钮），短时间重复点击会被拦下；但超过 1 秒后若上一次重新对账尚未返回，仍可再次点击并重复发起 rerun（没有 rerunLoading 之类的并发保护）；需在 $confirm 中确认「重新对账将以系统计算为准，覆盖所有明细（含人工修改的结果），是否继续？」
  1. 条件：无条件 → await this.$confirm('重新对账将以系统计算为准，覆盖所有明细（含人工修改的结果），是否继续？','提示',{type:'warning'})，用户取消时 Promise reject 并中断后续流程；该 await 位于 try/catch 之外，取消动作会产生一次未捕获的 Promise rejection（控制台可见，页面不会弹「操作失败」，也不会创建全屏 loading）。 → 结果：只有用户确认才会真正发起重新对账。 （`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L338-L342`）
  2. 条件：无条件 → 先 this.$loading({fullscreen: true, lock: true, text: '重新对账中…'}) 打开全屏遮罩，再调用 rerunWxReconcile({shId: this.$getShId(), reconcileId: this.reconcileId})。（`callId`: finance__wxPayReconcileDetail__c002__rerunWxReconcile） → 结果：errno !== 0 时 $message.warning(res.errmsg)；成功时提示「重新对账完成」。 （`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L341-L350`）
  3. 条件：仅在接口返回成功（errno === 0）后 → await this.loadDetail() 重新拉取 /admin/pay_notify/wxReconcile/detail，用覆盖后的系统结果重建 summary 与 allItems。 → 结果：页面汇总与明细刷新为重新对账后的结果，页码回到第 1 页。 （`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L350-L351`）
  4. 条件：无条件 → 异常时 console.error('rerunWxReconcile failed:', e) 并 $message.error('操作失败')；finally 中关闭全屏 loading。 → 结果：无论成功失败遮罩都会关闭，页面恢复可操作。 （`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L352-L357`）

### 对账结果筛选与订单号搜索（纯前端过滤）（`flow_filter_detail`）
- **触发入口**：`对账结果单选组（全部 / 一致 / 异常 / 仅微信 / 仅平台）与「搜索微信/平台订单号」输入框` / `@change="filterDetailList" 与 @input="filterDetailList"`（`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L61-L67`, `src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L68-L74`）
- **前置条件**：过滤的对象是已由 loadDetail 取回的 allItems，不额外请求后端
  1. 条件：无条件 → filterDetailList 是 debounce(150ms) 函数：防抖结束后把 page 置 1，再调用 applyFilterDetailList()。 → 结果：过滤条件变化后回到第 1 页展示。 （`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L324-L327`）
  2. 条件：无条件 → applyFilterDetailList()：先用 matchFilter 精确过滤 item.matchResult（MATCHED / ABNORMAL / WX_ONLY / PLATFORM_ONLY，空串表示全部），再用 (keyword || '').trim() 对 wxOutTradeNo 与 platformOutTradeNo 做 includes 匹配（两者满足其一即保留）。 → 结果：filteredList 更新，total / pagedList 随之重算；过滤结果为空时分页器因 v-if="total > 0" 隐藏。 （`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L308-L322`, `src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L152-L163`）

### 逐笔修改对账结果（`flow_change_match_result`）
- **触发入口**：`「对账结果」列的下拉标签（{{ getMatchResultText(scope.row.matchResult) }} ▾：一致 / 异常 / 仅微信 / 仅平台）` / `@command="value => handleMatchResultChange(scope.row, value)"`（`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L112-L137`）
- **前置条件**：下拉 :disabled="scope.row.resultSaving"，同一行保存中不可再次操作；必须先由 detail 接口返回明细的 id，否则提示「明细 id 无效」
  1. 条件：无条件（方法入口守卫） → handleMatchResultChange(row, matchResult)：!row.id 时提示「明细 id 无效」并 return；!matchResult || matchResult === row.matchResult || row.resultSaving 时直接 return（不改状态也不发请求）。 → 结果：重复选择同一结果或行正在保存时不会重复提交。 （`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L361-L366`）
  2. 条件：无条件 → 先做乐观更新：记录 oldResult = row.matchResult，把 row.matchResult 改成新值、row.resultSaving 置 true，再调用 updateWxReconcileDetail({shId: this.$getShId(), detailId: row.id, matchResult})。（`callId`: finance__wxPayReconcileDetail__c003__updateWxReconcileDetail） → 结果：界面上结果标签先变，随后按接口结果确认或回滚。 （`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L368-L376`）
  3. 条件：仅在 res.errno !== 0 或 Promise 抛错时 → 把 row.matchResult 回滚为 oldResult 并提示（errno 非 0 用 $message.warning(res.errmsg || '保存失败')，异常用 $message.error('保存失败')）。 → 结果：保存失败时界面结果恢复为修改前的值。 （`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L377-L386`）
  4. 条件：仅在保存成功后 → 提示「对账结果已保存」，并调用 loadDetail(false) 以 resetPage=false 重新拉取明细（保留当前页码）。 → 结果：明细与汇总刷新为后端最新值；finally 中 row.resultSaving 复位为 false 解除下拉禁用。 （`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L381-L388`）

### 编辑并保存对账备注（`flow_edit_remark`）
- **触发入口**：`「对账备注」列的编辑图标` / `@click.stop="openRemarkDialog(scope.row)"`（`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L140-L149`）
- **前置条件**：备注弹窗为 el-dialog「编辑备注」，文本域 maxlength=500 且 show-word-limit；当前行必须有 id，否则 confirmRemark 直接 return
  1. 条件：无条件 → openRemarkDialog(row)：把 this.currentRow 置为 row、this.remarkEdit 预置为 row.remark || ''，并打开弹窗（remarkVis = true）。 → 结果：弹窗带出当前备注内容供编辑。 （`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L392-L396`, `src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L167-L190`）
  2. 条件：用户点击「取 消」时 → 直接把 remarkVis 置 false 关闭弹窗，不发任何请求。 → 结果：弹窗关闭，备注保持原值。 （`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L187`）
  3. 条件：用户点击「保 存」且 this.currentRow.id 存在 → confirmRemark()：remarkSaving 置 true 后调用 updateWxReconcileDetail({shId: this.$getShId(), detailId: this.currentRow.id, remark: this.remarkEdit || ''})。（`callId`: finance__wxPayReconcileDetail__c004__updateWxReconcileDetail） → 结果：errno !== 0 时提示 res.errmsg || '保存失败'；成功时回写 currentRow.remark、提示「备注已保存」、关闭弹窗并 loadDetail(false) 刷新。 （`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L398-L413`）
  4. 条件：无条件 → 异常时 $message.error('保存失败') 并 console.error；finally 中 remarkSaving 复位为 false。 → 结果：保存按钮退出 loading，可重试。 （`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L414-L419`）

### 查看平台订单号对应的订单详情（`flow_open_order_detail`）
- **触发入口**：`「平台订单号」列的订单号文本` / `@click="openOrderDetail(scope.row)"`（`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L93-L101`）
- **前置条件**：仅 v-if="scope.row.platformOutTradeNo" 成立时该文本可点击；当前行需带 notifyId，否则只提示「暂无关联订单，待后端返回 notifyId」
  1. 条件：仅在 !row.notifyId 时 → openOrderDetail(row) 提示 this.$message.info('暂无关联订单，待后端返回 notifyId') 并 return，不打开抽屉。 → 结果：无关联订单时不展开抽屉，避免用无效 id 查询。 （`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L423-L426`）
  2. 条件：notifyId 存在时 → this.$refs.orderDetailRef?.openDrawer({id: notifyId, title: row.platformOutTradeNo || '订单详情', totalFee: row.platformAmount, orderType: row.orderType || 0})。 → 结果：订单详情抽屉打开并展示该平台订单的费用与类型信息。 （`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L427-L432`, `src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L165`）

### 返回微信支付对账列表页（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L19`）
  1. 条件：无条件 → returnBack()：this.$router.push({path: '/finance/wxPayReconcileList'})，跳转到对账列表页 finance__wxPayReconcileList。 → 结果：离开对账详情页，进入微信支付对账列表页（不传任何 query）。 （`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L268-L270`）

### 明细分页与每页条数切换（`flow_pagination`）
- **触发入口**：`明细表底部分页器（page-sizes [10,20,50]）` / `@size-change="handleSizeChange" @current-change="handleCurrentChange"`（`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L152-L163`）
- **前置条件**：分页器 v-if="total > 0"，且 :current-page.sync="page"、:page-size.sync="size" 双向绑定
  1. 条件：无条件 → handleSizeChange() 只把 this.page 置 1（每页条数由 :page-size.sync 自动同步）；handleCurrentChange() 方法体为空，页码由 :current-page.sync 自动同步。 → 结果：page / size 变化后 pagedList 计算属性按 (page-1)*size 到 (page-1)*size+size 重新切片，不触发任何后端请求。 （`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L333-L336`, `src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L234-L240`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `finance__wxPayReconcileDetail__c001__wxReconcileDetail` | 初始化/加载 | `GET /admin/pay_notify/wxReconcile/detail` | `ad97189b64c44a7b4673e5c85bcef0ef4e81aab7d257f06e74b8e80e77b04fc6` | if (!this.reconcileId) { return this.$message.warning('缺少对账记录 id') } | `src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L280-L283` |
| `finance__wxPayReconcileDetail__c002__rerunWxReconcile` | 重新对账 | `POST /admin/pay_notify/wxReconcile/rerun` | `551c1d4fb8e23498707a0b34327b59fb44695d4791d083c5061786f4cc4c3f8b` | - | `src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L343-L346` |
| `finance__wxPayReconcileDetail__c003__updateWxReconcileDetail` | handleMatchResultChange | `POST /admin/pay_notify/wxReconcile/updateDetail` | `49465ae551c6f4d89a1422a4b2103cbdafff6b07aea9963ddd66853c6371ec2d` | if (!matchResult \|\| matchResult === row.matchResult \|\| row.resultSaving) { return } | `src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L372-L376` |
| `finance__wxPayReconcileDetail__c004__updateWxReconcileDetail` | 保 存 | `POST /admin/pay_notify/wxReconcile/updateDetail` | `49465ae551c6f4d89a1422a4b2103cbdafff6b07aea9963ddd66853c6371ec2d` | if (!this.currentRow.id) return | `src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L402-L406` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `finance__wxPayReconcileDetail__c001__wxReconcileDetail` | `data.summary` | `summary` | 是 | - | `src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L288` |
| `finance__wxPayReconcileDetail__c001__wxReconcileDetail` | `data.items` | `items` | 是 | - | `src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L289` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyDrawer__orderDetail`（`src/components/xhyDrawer/orderDetail.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `finance__wxPayReconcileList`（参数：无，`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L269`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyDrawer__orderDetail`：模板末尾挂载 order-detail 抽屉（ref=orderDetailRef），点击平台订单号时通过 openDrawer 传入 id / title / totalFee / orderType；抽屉内部另有 signUpPartRefund、getPayNotifyDetail、payByAdmin、modifyTotalFee 等支付相关接口。（`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L165`, `src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L422-L433`）
- **[route_navigation]** `finance__wxPayReconcileList（/finance/wxPayReconcileList）`：「返回」按钮执行 this.$router.push({path: '/finance/wxPayReconcileList'})，回到微信支付对账列表页。（`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L268-L270`）
- **[other]** `this.$loading({fullscreen: true, lock: true})`：重新对账期间打开全屏遮罩 loading（文案「重新对账中…」），并在 finally 中 close，避免用户在覆盖式操作中重复提交。（`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L341`, `src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L356`）

- **边界/异常**：URL 未携带 id（this.reconcileId 为空字符串） → loadDetail 先提示「缺少对账记录 id」并 return，不发详情请求；页面仍渲染标题、billDateQuery 兜底的账单日期、筛选行、全部回落占位符（'-' / 0）的汇总卡片与空明细表（分页器因 total 为 0 不渲染），但没有任何汇总与明细数据。（`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L261`, `src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L273-L275`, `src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L6-L9`）
- **边界/异常**：/admin/pay_notify/wxReconcile/detail 返回 res.errno !== 0 → 提示 res.errmsg 后提前 return，summary / allItems / filteredList 保持上一次的值（首次进入则为空），finally 仍会关闭 tableLoading。（`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L284-L306`）
- **边界/异常**：详情请求抛异常 → console.error('wxReconcileDetail failed:', e) 后提示 $message.error('加载失败')，finally 关闭 tableLoading。（`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L300-L305`）
- **边界/异常**：保存对账结果或备注后调用 loadDetail(false)（resetPage 为 false）且当前页超出新总页数 → 先跳过 page = 1 的重置，再用 this.page = Math.min(currentPage, Math.max(1, Math.ceil(this.total / this.size))) 把页码收敛到 1..总页数，避免停在空页。（`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L293-L299`）
- **边界/异常**：筛选或关键字过滤后 filteredList 为空 → total 变为 0，分页器因 v-if="total > 0" 不渲染；表格用 class xhy-show-empty 展示空态，原 allItems 未被清空，清空筛选即可恢复。（`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L152-L153`, `src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L77`）
- **边界/异常**：分页事件绑定与空实现 → handleCurrentChange 方法体为空、handleSizeChange 只把 page 置 1，页码与每页条数实际依赖 :current-page.sync / :page-size.sync 同步到 data，再由 pagedList 计算属性重新切片，不会产生新的接口请求。（`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L333-L336`, `src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L234-L240`）
- **边界/异常**：同一行对账结果正在保存（row.resultSaving 为 true） → 下拉被 :disabled 禁用；即便通过其它方式再次触发 handleMatchResultChange，也会因 row.resultSaving 判断直接 return，不会并发提交。（`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L115-L118`, `src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L364-L366`）
- **边界/异常**：明细缺少平台订单号 / 缺少 notifyId → platformOutTradeNo 为空时订单号单元格不渲染（不可点）；notifyId 为空时点击只提示「暂无关联订单，待后端返回 notifyId」，不打开 order-detail 抽屉。（`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L93-L100`, `src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L423-L426`）
- **边界/异常**：汇总状态不是 matched / diff（如导入中或未知状态） → statusText 返回 '-'、statusTagType 返回 'info'；微信笔数、平台笔数缺失时同样回落 '-'，异常笔数回落 0。（`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L241-L258`, `src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L23-L58`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：order-detail（comp__components__xhyDrawer__orderDetail）的内部交互未在本页切片展开：其自带 signUpPartRefund / getPayNotifyDetail / payByAdmin / modifyTotalFee 等 4 个接口，抽屉内的退费、改价与凭证查看能力无法从本页源码确定。（`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L165`, `src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L422-L433`）
- **[runtime_dependent]**（`refId=None`）：明细项能否打开订单详情完全取决于后端 detail 接口是否返回 notifyId；前端只做缺失提示，无法静态确定哪些明细具备关联订单。（`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L423-L432`）
- **[other]**（`refId=None`）：RECONCILE_STATUS 与 matchResult 枚举值来自同目录 wxPayReconcileConstants.js 与本地 MATCH_RESULT 常量，源码只实现 matched / diff 与四种 matchResult 的展示映射，其它取值一律显示 '-' 或 warning 标签。（`src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L199-L207`, `src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L241-L258`, `src/views/finance/wxPayReconcile/wxPayReconcileDetail.vue#L460-L478`）
