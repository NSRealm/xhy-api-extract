# `/settled/settledBranch` — 商会入驻 > 商会入驻审核

- **`pageId`**：`settled__settledBranch` · **菜单域**：`settled` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/settled/settledBranch.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2504-L2511`

## 一、页面概览

「商会入驻审核」页（/settled/settledBranch）位于左侧「商会入驻 -> 商会入驻审核」，以分页表格展示商会入驻申请，顶部「审核状态」下拉初始为 0（未审核）并在变更时回到第一页重新查询。左侧菜单显隐由后端返回的 res.path 重算决定，但已登录用户可直接通过 URL 访问，本路由无 meta.adminPerm 级别限制。首屏 created 中先请求审核列表 /admin/chamber_audit/GetChamberAuditList，再请求分类数据 /admin/supplyTag/list 作为弹窗内分类下拉选项（同一 tick 内连续发起、无 await 阻塞）；点击行内「查看」或未审核行的审核图标会 await /admin/chamber_audit/detail 打开「入驻信息」弹窗，弹窗内对 audit === 0 的记录可选择商会分类并「批 准」/「拒 绝」，二次确认后调用 /admin/chamber_audit/audit 并刷新列表。右上「商会分类」按钮跳转「商会分类」页 /settled/settledClass。

## 二、四层权限与入口约束

- **访问入口**：左侧导航「商会入驻 -> 商会入驻审核」进入 /settled/settledBranch；页面右上「商会分类」按钮经 goChamberType 的 this.$router.push({path: '/settled/settledClass'}) 跳转到「商会分类」页，「返回」按钮经 mixin 的 returnBack 回退上一页。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/settled/settledBranch`） · 静态隐藏：`False`
- 静态路由表未声明 hidden（staticHidden: false），未配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内
- 左侧菜单显隐由 permission.js 的 getAddRoute 在第 42–44 行按后端返回的 res.path 重算 child.meta.hidden：后端下发 /settled/settledBranch 时「商会入驻 -> 商会入驻审核」菜单显示，未下发时隐藏；该重算只影响左侧导航，不影响动态路由注册与 URL 直达

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 免登录白名单内，进入前须通过登录态校验（getShId / getAdminId / getAuthorization 任一缺失即 next({path: '/login'})）
- 登录后动态路由全量 addRoutes 注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截；本路由无 meta.adminPerm、无 proRouter 物理裁剪，因此不按 res.path 拦截 URL 直达

### 2.3 页内控件门控（`uiElementGuards`）
- 「审核状态」下拉 clearable，选项 value 为 0 未审核 / 1 已通过 / -1 已拒绝，data 中初始 status = 0，@change 触发 _search 回到第一页
- 状态列 prop 为 auditStatus，但单元格按 scope.row.audit 三态渲染：audit === 0 显示橙色「未审核」并附带审核图标（该图标 v-if="scope.row.audit === 0" 时才渲染，@click 打开弹窗）；audit === 1 显示「已通过」；audit === -1 显示橙色「已拒绝」
- 「操作」列「查看」按钮对任意状态的行都显示，同样调用 popupDialog_view(scope.row)
- 「入驻信息」弹窗内的「选择商会分类标签」区块与底部「批 准 / 拒 绝 / 取 消」按钮仅在 viewInfoItem.audit === 0 时渲染（v-if="viewInfoItem.audit === 0"）
- 「批 准」「拒 绝」按钮带 v-prevent-re-click 指令防重复提交；弹窗 :close-on-click-modal="false"，点击遮罩不会关闭
- logo 与登记证书图片仅在对应字段非空时渲染（v-if="viewInfoItem.logo" / v-if="viewInfoItem.registerCertImg"），无占位图

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 4 条 xhy-api 后端接口契约（/admin/supplyTag/list、/admin/chamber_audit/GetChamberAuditList、/admin/chamber_audit/audit、/admin/chamber_audit/detail），均由 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；请求经全局 Axios 封装自动注入 shId / branchId 并附加 MD5 签名与 X-CONSOLE-VERSION。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（created 第一行；与下一行同步连续发起，两条请求均未被 await 阻塞、异步并发完成） → 调用 this.requestList()，以 {shId: this.$getShId(), page: this.page(=1), size: this.size(=10), status: this.status(=0)} 请求商会入驻审核列表，响应在 .then 内处理。（覆盖 `callId`: settled__settledBranch__c002__getChamberAuditList）；结果：errno === 0 时把 res.data.list 写入 this.tableData、res.total 写入 this.total；否则 $message.warning(res.errmsg)，tableData / total 不更新（首屏为空表格）。 （证据：`src/views/settled/settledBranch.vue#L153-L154`, `src/views/settled/settledBranch.vue#L199-L217`）
2. **[created]** 条件：无条件（created 第二行，紧接上一行同步发起） → 调用 this.getSupplyTagList()（不传 parentId），以 {shId: this.$getShId(), page: 1, limit: 100000, type: 2} 请求商会分类数据，内部 await supplyTagList(params)。（覆盖 `callId`: settled__settledBranch__c001__supplyTagList）；结果：无 parentId 分支把 res.data.list 写入 this.classList，作为「入驻信息」弹窗内「请选择商会分类」下拉的选项；有 parentId 分支则写入 this.tagList。 （证据：`src/views/settled/settledBranch.vue#L155`, `src/views/settled/settledBranch.vue#L159-L175`）

## 四、用户核心交互流

### 按审核状态筛选入驻申请（`flow_filter_audit_status`）
- **触发入口**：`审核状态` / `@change="_search"`（`src/views/settled/settledBranch.vue#L7-L12`）
- **前置条件**：下拉可清空（clearable）：清空后 this.status 变为空字符串，请求参数 status 随之变为空值，不再带具体审核状态值
  1. 条件：无条件 → _search() 先把 this.page 置为 1，再调用 this.requestList()，以当前 this.status 重新请求审核列表。（`callId`: settled__settledBranch__c002__getChamberAuditList） → 结果：列表回到第 1 页并按新审核状态刷新 tableData 与 total。 （`src/views/settled/settledBranch.vue#L189-L192`, `src/views/settled/settledBranch.vue#L199-L217`）

### 分页切换审核列表（`flow_paginate`）
- **触发入口**：`分页器（页码 / 每页条数）` / `@current-change="requestList"，@size-change="_search"`（`src/views/settled/settledBranch.vue#L55-L59`）
  1. 条件：无条件 → 切换页码时 :current-page.sync 先更新 this.page，随后直接调用 requestList()；切换每页条数时 :page-size.sync 更新 this.size 并触发 _search()（page 复位为 1 后再请求）。两种情况都复用同一个 requestList 发起审核列表请求。（`callId`: settled__settledBranch__c002__getChamberAuditList） → 结果：按新的 page / size 重新拉取列表，序号列按 scope.$index + 1 + (page - 1) * size 重新计算。 （`src/views/settled/settledBranch.vue#L55-L59`, `src/views/settled/settledBranch.vue#L25-L29`, `src/views/settled/settledBranch.vue#L199-L217`）

### 打开「入驻信息」弹窗查看申请详情（`flow_open_audit_dialog`）
- **触发入口**：`查看（操作列）/ 审核图标 i（状态列）` / `@click="popupDialog_view(scope.row)"（状态列图标另带 v-if="scope.row.audit === 0"）`（`src/views/settled/settledBranch.vue#L41-L42`, `src/views/settled/settledBranch.vue#L50`）
- **前置条件**：「查看」按钮对任意状态行可用；状态列的审核图标只有 audit === 0 的行才渲染
  1. 条件：无条件 → popupDialog_view(row) 先 await branchAuditDetail({id: row.id}) 请求入驻详情；响应返回后把 this.viewInfoVis 置 true 打开「入驻信息」弹窗，this.viewInfoItem = row（直接采用表格行数据），并把 this.parentId 重置为 ''。（`callId`: settled__settledBranch__c004__branchAuditDetail） → 结果：弹窗展示商会信息（名称 / 地址 / 会长 / 会长单位 / logo / 登记证书）与秘书处信息；audit === 0 时额外展示分类标签选择区与审批按钮。 （`src/views/settled/settledBranch.vue#L259-L264`, `src/views/settled/settledBranch.vue#L61-L119`）

### 在「入驻信息」弹窗内选择商会分类标签（`flow_select_class_in_dialog`）
- **触发入口**：`请选择商会分类` / `@change="changeClassVal"（区块外层 v-if="viewInfoItem.audit === 0"）`（`src/views/settled/settledBranch.vue#L95-L102`）
- **前置条件**：viewInfoItem.audit === 0（仅未审核记录显示分类选择区）；分类下拉选项来自 created 阶段无 parentId 那次 /admin/supplyTag/list 写入的 classList
  1. 条件：无条件 → changeClassVal(val) 先清空 this.tagList 与 this.chamberTagIds，再调用 this.getSupplyTagList(val) 以 parentId = val 请求该分类下的标签（同一 callId 在此二次触发）。（`callId`: settled__settledBranch__c001__supplyTagList） → 结果：parentId 非空时 res.data.list 写入 this.tagList，「请选择分类标签(可多选)」出现该分类下的标签；清空分类后 val 为空，走无 parentId 分支覆盖 classList。 （`src/views/settled/settledBranch.vue#L177-L181`, `src/views/settled/settledBranch.vue#L104-L108`, `src/views/settled/settledBranch.vue#L159-L175`）

### 批准 / 拒绝商会入驻申请（`flow_approve_or_reject`）
- **触发入口**：`批 准 / 拒 绝` / `@click="submit(1)" / @click="submit(-1)"（footer 外层 v-if="viewInfoItem.audit === 0"）`（`src/views/settled/settledBranch.vue#L115-L116`）
- **前置条件**：viewInfoItem.audit === 0，否则 footer 整体不渲染；二次确认：await this.$confirm(`您确定要${status === 1 ? '批准' : '拒绝'}审核吗？`, '提示', {type: 'warning'})，确认后才继续；「批 准」「拒 绝」按钮带 v-prevent-re-click，防止连点重复提交
  1. 条件：仅在 $confirm 被确认（未取消）成立时 → 组装 params = {auditId: this.viewInfoItem.id, status}；if (this.parentId) 成立时在 this.classList 中用 item.id * 1 === this.parentId 查找分类，命中后追加 branchClass: branchClass.tagName、classificationIds: [branchClass.id, ...this.chamberTagIds].join(',')、chamberTags: this.getChamberTags(this.chamberTagIds)。 → 结果：参数拼装完成。if (!branchClass.id) return 并不能兜住「分类不存在」：find 命中时 id 必为非 0 真值，该 return 分支不可达；find 未命中时 branchClass 为 undefined，读取 branchClass.id 会抛 TypeError，async submit 返回的 Promise 被 reject（Vue 事件处理层捕获并打印），不提交审核也不给用户提示。 （`src/views/settled/settledBranch.vue#L224-L239`, `src/views/settled/settledBranch.vue#L249-L253`）
  2. 条件：无条件（到达本步骤说明参数已就绪） → await branchAudit(params)，以 {auditId, status（1 批准 / -1 拒绝），必要时附 branchClass / classificationIds / chamberTags} 提交审核结果。（`callId`: settled__settledBranch__c003__branchAudit） → 结果：errno !== 0 时 $message.warning(res.errmsg) 并直接 return（弹窗不关、列表不刷新）；errno === 0 时 $message.success(res.errmsg)。 （`src/views/settled/settledBranch.vue#L241-L243`, `src/api/branch.js#L14-L18`）
  3. 条件：仅在 branchAudit 返回 errno === 0 成立时 → 调用 this.requestList() 以当前 page / size / status 重新查询列表，随后 this.viewInfoVis = false 关闭弹窗。（`callId`: settled__settledBranch__c002__getChamberAuditList） → 结果：默认仍按 status = 0（未审核）筛选，刚被批准/拒绝的记录从当前列表中消失，弹窗关闭。 （`src/views/settled/settledBranch.vue#L245-L246`）

### 跳转「商会分类」页（`flow_go_chamber_class`）
- **触发入口**：`商会分类` / `@click="goChamberType"`（`src/views/settled/settledBranch.vue#L16`）
  1. 条件：无条件 → goChamberType() 执行 this.$router.push({path: '/settled/settledClass'})，跳转到商会分类页（不携带 query/params）。 → 结果：离开本页进入「商会分类」路由 /settled/settledClass（本页数据不保留，返回时重新走 created 拉取）。 （`src/views/settled/settledBranch.vue#L183-L187`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/settled/settledBranch.vue#L17`）
  1. 条件：无条件 → 本页未定义 returnBack，实际调用 src/common/mixin.js 的 returnBack()：先 this.$closeTagView() 关闭当前标签页，再 this.$router.go(-1) 回退上一页，不发起接口请求。 → 结果：回到进入本页前的页面。 （`src/views/settled/settledBranch.vue#L17`, `src/common/mixin.js#L422-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `settled__settledBranch__c001__supplyTagList` | getSupplyTagList | `GET /admin/supplyTag/list` | `4554d3182512a3d534beb133c9aba27737c3b4ff117b57b5227ea10be5bf8132` | - | `src/views/settled/settledBranch.vue#L167` |
| `settled__settledBranch__c002__getChamberAuditList` | requestList | `GET /admin/chamber_audit/GetChamberAuditList` | `07a34cb1e2b8118247392609a7fb0f6962005427ca0afb42829488758e49478f` | - | `src/views/settled/settledBranch.vue#L207` |
| `settled__settledBranch__c003__branchAudit` | 批 准 | `GET /admin/chamber_audit/audit` | `899e250f80305fe43d0160e28e64ffea786435dfbccdefd8be5c9a209c926597` | - | `src/views/settled/settledBranch.vue#L241` |
| `settled__settledBranch__c004__branchAuditDetail` | i | `GET /admin/chamber_audit/detail` | `8f6e798ea66f476e2beeab53dde8c94bcd101de16235358bf189232ac5a95976` | - | `src/views/settled/settledBranch.vue#L260` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `settled__settledBranch__c001__supplyTagList` | `data.list` | `list` | 是 | - | `src/views/settled/settledBranch.vue#L171` |
| `settled__settledBranch__c001__supplyTagList` | `data.list` | `list` | 是 | - | `src/views/settled/settledBranch.vue#L173` |
| `settled__settledBranch__c002__getChamberAuditList` | `data.list` | `list` | 是 | - | `src/views/settled/settledBranch.vue#L210` |
| `settled__settledBranch__c002__getChamberAuditList` | `data.total` | `total` | 是 | - | `src/views/settled/settledBranch.vue#L212` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `settled__settledClass`（参数：无，`src/views/settled/settledBranch.vue#L184-L186`）

## 七、副作用与异常边界

- **[route_navigation]** `settled__settledClass`：「商会分类」按钮经 goChamberType 执行 this.$router.push({path: '/settled/settledClass'}) 跳转到商会分类页。（`src/views/settled/settledBranch.vue#L16`, `src/views/settled/settledBranch.vue#L183-L187`）
- **[route_navigation]** `上一页（this.$router.go(-1)）`：「返回」按钮执行 mixin 的 returnBack()：$closeTagView() 关闭当前标签页 + $router.go(-1) 回退上一页。（`src/views/settled/settledBranch.vue#L17`, `src/common/mixin.js#L422-L426`）

- **边界/异常**：/admin/chamber_audit/GetChamberAuditList 返回 errno !== 0 → $message.warning(res.errmsg)，tableData 与 total 保持原值（首屏为空表格）。（`src/views/settled/settledBranch.vue#L207-L216`）
- **边界/异常**：/admin/supplyTag/list 返回 errno !== 0 → $message.warning(res.errmsg) 并 return，classList / tagList 不更新，弹窗内「请选择商会分类」下拉为空。（`src/views/settled/settledBranch.vue#L167-L174`）
- **边界/异常**：/admin/chamber_audit/GetChamberAuditList 或 /admin/supplyTag/list 网络级异常（axios Promise reject） → requestList 的 .then 链与 getSupplyTagList 的 await 都没有 catch/兜底：全局 axios 响应拦截器弹「后台不能连接…」后仍会产生未处理的 Promise rejection，tableData / total / classList 保持原值。（`src/views/settled/settledBranch.vue#L199-L217`, `src/views/settled/settledBranch.vue#L159-L175`）
- **边界/异常**：「批 准 / 拒 绝」的 $confirm 弹窗被取消（点「取消」或关闭） → await this.$confirm(...) 没有 catch；点「取消」或关闭时 $confirm 以 'cancel'/'close' reject，使 async submit 立即中断，不会请求 /admin/chamber_audit/audit，也不会关闭弹窗；该 rejection 由 Vue 的事件处理包装捕获并作为 (Promise/async) 错误打印到控制台，不进入业务代码。（`src/views/settled/settledBranch.vue#L219-L222`）
- **边界/异常**：提交审核时分类已不存在（this.parentId 非空但 classList 中找不到匹配项） → this.classList.find(...) 返回 undefined，随后 branchClass.id 读取抛 TypeError（Vue 事件处理层捕获、控制台报错），不会请求 /admin/chamber_audit/audit，也没有用户提示；if (!branchClass.id) return 在 find 命中时 id 必为真，属不可达判断。（`src/views/settled/settledBranch.vue#L229-L231`）
- **边界/异常**：/admin/chamber_audit/audit 返回 errno !== 0 → $message.warning(res.errmsg) 后直接 return，弹窗保持打开、列表不刷新（成功分支的 requestList 与 viewInfoVis = false 都不会执行）。（`src/views/settled/settledBranch.vue#L241-L246`）
- **边界/异常**：/admin/chamber_audit/detail 返回 errno !== 0 或请求异常 → popupDialog_view 中没有 errno 判断：errno !== 0 时仍会把 viewInfoVis 置 true 打开弹窗并展示表格行数据；若 Promise 直接 reject，则后续赋值不执行，弹窗不打开。（`src/views/settled/settledBranch.vue#L259-L264`）
- **边界/异常**：弹窗数据来源问题：branchAuditDetail 的返回值 res 未被使用 → 弹窗字段一律取自表格行 row（this.viewInfoItem = row），详情接口的值被丢弃；address / logo / registerCertImg 等列不在表格列中，能否显示取决于列表接口是否顺带返回这些字段。（`src/views/settled/settledBranch.vue#L259-L262`, `src/views/settled/settledBranch.vue#L61-L93`）
- **边界/异常**：表格设置了 :row-key="getRowKeys" 且 getRowKeys 返回 row.member_id → 审核列表语义主键是 row.id（弹窗按 row.id 请求详情），行数据若无 member_id，row-key 取到 undefined；首列 selection 复选框（reserve-selection）在页面中没有任何批量操作使用其选中结果。（`src/views/settled/settledBranch.vue#L21-L23`, `src/views/settled/settledBranch.vue#L255-L257`）
- **边界/异常**：seachByAudit(val) 方法（L194-L197） → 模板未绑定任何事件、无入口，属于不可达的死代码（审核状态筛选实际走 _search）；同时它会把 this.val 置 1 并调用 requestList(1)，但 requestList 的参数并未被使用。（`src/views/settled/settledBranch.vue#L194-L197`, `src/views/settled/settledBranch.vue#L199-L205`）
- **边界/异常**：row.audit 为 0 / 1 / -1 之外的值（或类型不是数字） → 状态列三个 v-if 均不成立，单元格空白，审核图标与弹窗内审批按钮也不会渲染，只能通过「查看」按钮打开只读弹窗。（`src/views/settled/settledBranch.vue#L38-L46`, `src/views/settled/settledBranch.vue#L114-L118`）

## 八、待核实项与不确定性

- **[untraceable_response_transform]**（`refId=None`）：popupDialog_view 中 await branchAuditDetail({id: row.id}) 的返回值 res 没有被赋给任何视图字段（弹窗改取 this.viewInfoItem = row），因此该接口响应字段的消费路径无法在本页内追踪；弹窗里 address / logo / registerCertImg 等字段能否显示取决于列表行数据本身是否携带。（`src/views/settled/settledBranch.vue#L259-L264`, `src/views/settled/settledBranch.vue#L61-L93`）
- **[other]**（`refId=None`）：表格模板首列是 type="selection" 且带 reserve-selection 的复选框，但整个页面（含审核提交流程）没有读取选中行做批量操作，该选择列属于没有业务入口的残留 UI。（`src/views/settled/settledBranch.vue#L21-L23`）
