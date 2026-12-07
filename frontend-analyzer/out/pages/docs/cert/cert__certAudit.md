# `/cert/certAudit` — 证书管理 > 证书审核

- **`pageId`**：`cert__certAudit` · **菜单域**：`cert` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/cert/certAudit.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3215-L3222`

## 一、页面概览

「证书审核」页（/cert/certAudit）位于「证书管理 -> 证书审核」，用于按证书类型、审核状态与关键词（模板名称/提交人）筛选证书流程单，并对勾选的「申请」类流程单批量通过或批量拒绝。列表由共享组件 xhy-table 承载（多选列仅 operateType === 1 的行可勾选），行内「查看 / 审核」按钮打开共享审核弹窗 cert-audit-dialog，「审核记录」按钮打开共享流程日志弹窗 process-log-vis。首屏 created 即以 auditStatus='0'（待审核）调用 GET /admin/cert/auditList；批量通过/拒绝分别提交 POST /admin/cert/batchAudit（auditStatus=1 / auditStatus=-1 且携带 rejectReason）。本路由左侧菜单显隐由后端 res.path 动态重算，路由准入只看登录态（无 meta.adminPerm）。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「证书管理 -> 证书审核」进入 /cert/certAudit。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/cert/certAudit`） · 静态隐藏：`False`
- 路由以 asyncRouterMap 子路由声明（path: 'certAudit'、name: 'certAudit'，meta 仅含 title: '证书审核'），未设置静态隐藏标记，也没有 meta.adminPerm
- 左侧菜单显隐由 permission.js 的 getAddRoute 第 42–44 行在拿到后端菜单后动态重算 child.meta.hidden：按 checkPathExistence(role, 父级 path, '/cert/certAudit') 判定，后端返回该路径时左侧菜单显示、未返回时隐藏（仅影响导航展示）
- 本页不在 permission.js 的硬编码隐藏名单内，也无 hardcodedHiddenOverrides 覆盖

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- requiresLogin 为真且本路由不在 permission.js 的 whiteList 白名单数组内：beforeEach 先放行白名单（第 158 行），随后校验 getShId() / getAdminId() / getAuthorization() 三者齐备（第 160 行），任一缺失即 next({path: '/login'})
- 登录后动态路由整体 addRoutes 注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截直达；本路由未声明 adminPerm，因此不按后端菜单路径拦截 URL 直达，也无 proRouter 物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 列表容器为共享组件 xhy-table（ref="Table"，@selection-change="handleSelectionChange"）：#batch 插槽仅在 v-if="multipleSelection.length > 0" 时渲染「批量通过」「批量拒绝」两个按钮
- 多选列表头 type="selection" 并绑定 :selectable="selectableRow"，仅当 row.operateType === 1（申请）时可勾选，变更(2)/删除(3) 的行不可勾选
- 操作列三分支：v-if="auditStatus !== 0" 显示「查看」；v-else-if="auditStatus === 0 && (!processUserBo || hasCurUser(processUserBo.userIds))" 显示「审核」；另有 v-if="processId" 的「审核记录」按钮（@click.stop）
- hasCurUser(userIds = []) 以 userIds.includes(this.$getAdminId()) 判断当前管理员是否为该流程节点执行人；processUserBo 缺失时视为不做人员限制
- 流程节点列按 auditStatus 渲染：=== 0 显示 (processUserBo && processUserBo.nodeName) || '待审核'（橙色），=== 1 显示「已通过」，=== -1 显示「已驳回」，并在 auditStatus === -1 && scope.row.rejectReason 时挂 el-tooltip 展示驳回理由
- 流程执行人列：auditUserName 存在时直接展示，否则在 processId 存在时展示 processUserBo && processUserBo.name
- 审核状态下拉默认值 auditStatusQuery: '0'（待审核），选项为 '' 全部 / '0' 待审核 / '1' 已通过 / '-1' 已驳回（值均为字符串）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：2 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 2 条 xhy-api 后端接口契约（GET /admin/cert/auditList、POST /admin/cert/batchAudit），二者均需经 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装自动注入 shId / branchId 并附加 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created() 调用 this.getAuditCert()；getAuditCert 非 async，直接以 .then 处理结果，组装参数 {page: this.page（data 初值 1）, size: this.size（data 初值 10）, shId: this.$getShId(), certType: this.certType（data 初值 ''）, auditStatus: this.auditStatusQuery（data 初值 '0'）, searchText: this.searchText || null} 后调用 getAuditList。（覆盖 `callId`: cert__certAudit__c001__getAuditList）；结果：首屏按「证书类型 = 全部、审核状态 = 待审核('0')、关键词 = null」加载第 1 页（size=10）：res.errno === 0 时 this.certList = res.data.list || []、this.total = res.data.total；否则 $message.warning(res.errmsg) 且列表保持原值。 （证据：`src/views/cert/certAudit.vue#L133-L135`, `src/views/cert/certAudit.vue#L154-L170`, `src/views/cert/certAudit.vue#L120-L131`）

## 四、用户核心交互流

### 按证书类型筛选审核列表（`flow_filter_by_cert_type`）
- **触发入口**：`证书类型下拉` / `@change="getAuditCert"`（`src/views/cert/certAudit.vue#L5-L14`）
- **前置条件**：选项为「全部」(value "")、「单位证书」(1)、「人员证书」(2)
  1. 条件：选择新的证书类型后触发 change → change 事件直接绑定 getAuditCert()：以新的 this.certType 重新请求 /admin/cert/auditList。注意该分支不会把 this.page 重置为 1（与审核状态、搜索框走的 changeStatus 不同）。（`callId`: cert__certAudit__c001__getAuditList） → 结果：列表按证书类型刷新，但保持当前页码不变。 （`src/views/cert/certAudit.vue#L9`, `src/views/cert/certAudit.vue#L154-L162`）

### 按审核状态与关键词筛选（`flow_filter_status_and_keyword`）
- **触发入口**：`审核状态下拉 / 搜索模板名称·提交人` / `@change="changeStatus" / @input="changeStatus"`（`src/views/cert/certAudit.vue#L16-L30`）
- **前置条件**：changeStatus 由 @/common 的 debounce 包装，快速连续输入只在防抖窗口结束后触发一次；搜索框 clearable，值为空字符串
  1. 条件：变更审核状态或输入搜索关键词后触发（防抖后） → changeStatus 先把 this.page 重置为 1，再调用 this.getAuditCert() 重新请求列表；searchText 为空时以 searchText: this.searchText || null 传 null。（`callId`: cert__certAudit__c001__getAuditList） → 结果：列表从第 1 页开始按新的审核状态与关键词条件刷新。 （`src/views/cert/certAudit.vue#L173-L176`, `src/views/cert/certAudit.vue#L161`）

### 批量通过选中的证书流程单（`flow_batch_pass`）
- **触发入口**：`批量通过` / `@click="batchPass"`（`src/views/cert/certAudit.vue#L35`）
- **前置条件**：multipleSelection.length > 0 时按钮才渲染（#batch 插槽 v-if）；勾选的行必须是 operateType === 1 的「申请」单，否则 :selectable="selectableRow" 不允许勾选
  1. 条件：若 this.multipleSelection.length === 0 则中止 → batchPass() 首行执行 if (this.multipleSelection.length === 0) return this.$message.warning('请先勾选要通过的证书')。 → 结果：不发包，提示「请先勾选要通过的证书」。 （`src/views/cert/certAudit.vue#L189`）
  2. 条件：已勾选至少一条时 → 拼接 auditIds = this.multipleSelection.map(item => item.auditId).join(',')，并 await this.$confirm('确定要批量通过选中的证书吗？', '提示', {type: 'warning'}) 二次确认；用户取消时抛出被 catch 捕获后 return。 → 结果：确认后继续提交；取消则不产生任何请求。 （`src/views/cert/certAudit.vue#L190-L195`）
  3. 条件：二次确认通过后 → await batchAudit({auditIds, auditStatus: 1}) 提交 POST /admin/cert/batchAudit。（`callId`: cert__certAudit__c002__batchAudit） → 结果：res.errno === 0 时 $message.success('批量通过成功')；否则 $message.warning(res.errmsg || '批量通过失败')。 （`src/views/cert/certAudit.vue#L196-L204`）
  4. 条件：仅在 res.errno === 0 时 → 调用 this.getAuditCert() 刷新列表，并执行 this.$refs.Table?.clearSelection && this.$refs.Table.clearSelection() 清空共享表格勾选，同时 this.multipleSelection = []。（`callId`: cert__certAudit__c001__getAuditList） → 结果：列表按当前筛选条件刷新（默认「审核状态 = 待审核('0')」下已通过的单据不再出现在列表里，需把审核状态切到「已通过」或「全部」才可见）；「批量通过/批量拒绝」按钮因 multipleSelection 清空而隐藏。 （`src/views/cert/certAudit.vue#L197-L201`, `src/views/cert/certAudit.vue#L16-L27`, `src/views/cert/certAudit.vue#L160`）

### 批量拒绝选中的证书流程单（`flow_batch_reject`）
- **触发入口**：`批量拒绝` / `@click="batchReject"`（`src/views/cert/certAudit.vue#L36`）
- **前置条件**：multipleSelection.length > 0 时按钮才渲染（#batch 插槽 v-if）；必须录入非空拒绝理由才会提交
  1. 条件：若 this.multipleSelection.length === 0 则中止 → batchReject() 首行执行 if (this.multipleSelection.length === 0) return this.$message.warning('请先勾选要拒绝的证书')。 → 结果：不发包，提示「请先勾选要拒绝的证书」。 （`src/views/cert/certAudit.vue#L207`）
  2. 条件：已勾选至少一条时 → 拼接 auditIds，并 await this.$confirm('确定要批量拒绝选中的证书吗？', '提示', {type: 'warning'})；取消时抛错被 catch 捕获后 return。 → 结果：确认后进入拒绝理由录入；取消则不产生任何请求。 （`src/views/cert/certAudit.vue#L208-L211`）
  3. 条件：确认后进入 while (!rejectReason.trim()) 循环 → 循环 await this.$prompt('请输入拒绝理由', '批量拒绝', {inputType: 'textarea', confirmButtonText: '确定', cancelButtonText: '取消'})；仍为空时 $message.warning('拒绝理由不能为空！') 并继续下一轮；取消 $prompt 抛错由外层 catch 捕获后 return。 → 结果：必须录入非空理由才跳出循环，取消则整体放弃本次批量拒绝。 （`src/views/cert/certAudit.vue#L212-L223`）
  4. 条件：拒绝理由非空后 → await batchAudit({auditIds, auditStatus: -1, rejectReason}) 提交 POST /admin/cert/batchAudit。（`callId`: cert__certAudit__c003__batchAudit） → 结果：res.errno === 0 时 $message.success('批量拒绝成功')；否则 $message.warning(res.errmsg || '批量拒绝失败')。 （`src/views/cert/certAudit.vue#L224-L232`）
  5. 条件：仅在 res.errno === 0 时 → 调用 this.getAuditCert() 刷新列表，并执行 this.$refs.Table?.clearSelection && this.$refs.Table.clearSelection() 清空勾选，同时 this.multipleSelection = []。（`callId`: cert__certAudit__c001__getAuditList） → 结果：列表按当前筛选条件刷新（默认「审核状态 = 待审核('0')」下被拒流程单不再出现在列表里）；把审核状态切到「已驳回」或「全部」后，其流程节点列才显示「已驳回」并可悬停查看拒绝理由。 （`src/views/cert/certAudit.vue#L225-L229`, `src/views/cert/certAudit.vue#L63-L75`, `src/views/cert/certAudit.vue#L160`）

### 查看或审核单个证书流程单（`flow_open_audit_dialog`）
- **触发入口**：`查看 / 审核` / `@click="clickCertAudit(row)"`（`src/views/cert/certAudit.vue#L80-L84`）
- **前置条件**：auditStatus !== 0 时显示「查看」；auditStatus === 0 && (!processUserBo || hasCurUser(processUserBo.userIds)) 时显示「审核」
  1. 条件：点击「查看」或「审核」按钮时 → clickCertAudit(row) 执行 await this.$refs.certAuditDialog.open(row)，把当前行交给共享审核弹窗 cert-audit-dialog（组件内部再调用 auditDetail / certAudit 接口）。 → 结果：弹出证书审核对话框，展示该流程单的证书材料与审核操作（只读查看或提交审核）。 （`src/views/cert/certAudit.vue#L179-L181`, `src/views/cert/certAudit.vue#L96`）

### 审核提交成功后刷新列表（`flow_audit_success_refresh`）
- **触发入口**：`cert-audit-dialog 的 success 事件` / `@success="handleAuditSuccess"`（`src/views/cert/certAudit.vue#L96`）
- **前置条件**：审核弹窗内提交审核成功并抛出 success 事件
  1. 条件：收到 success 事件时（无条件） → handleAuditSuccess() 调用 this.getAuditCert() 以当前筛选条件重新请求 /admin/cert/auditList。（`callId`: cert__certAudit__c001__getAuditList） → 结果：列表刷新，该流程单的审核状态与流程节点同步更新。 （`src/views/cert/certAudit.vue#L149-L151`）

### 查看流程审核记录（`flow_show_process_log`）
- **触发入口**：`审核记录` / `@click.stop="showProcessLog(processId)"`（`src/views/cert/certAudit.vue#L85`）
- **前置条件**：行数据 processId 存在（v-if="processId" 成立才渲染按钮）
  1. 条件：仅在 processId 非空时（方法内 if (!processId) return 先行拦截） → showProcessLog(processId) 调用 this.$refs['processLogVis'].showProcessLog(processId)，打开共享流程日志弹窗 process-log-vis 并加载该流程实例的审核记录。 → 结果：弹窗展示流程各节点的处理记录（组件内部另有 exportProcessLog2Doc 导出能力）。 （`src/views/cert/certAudit.vue#L140-L143`, `src/views/cert/certAudit.vue#L97`）

### 分页浏览审核列表（`flow_pagination`）
- **触发入口**：`分页器（页码 / 每页条数）` / `@current-change="getAuditCert" @size-change="getAuditCert"`（`src/views/cert/certAudit.vue#L91-L94`）
- **前置条件**：每页条数候选由 mixin 的 pageSizeArrayMixin 提供；分页 total 取自 getAuditList 的 res.data.total
  1. 条件：切换页码或每页条数时 → 两个事件都直接绑定 getAuditCert()：page / size 经 .sync 更新后，以当前 certType / auditStatusQuery / searchText 重新请求 /admin/cert/auditList。（`callId`: cert__certAudit__c001__getAuditList） → 结果：列表按新的分页参数刷新，序号列按 page/size 重算为 scope.$index + 1 + (page - 1) * size。 （`src/views/cert/certAudit.vue#L41-L45`, `src/views/cert/certAudit.vue#L91-L94`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `cert__certAudit__c001__getAuditList` | el-select | `GET /admin/cert/auditList` | `1bf6fab851adcb11e8d7536167eabc21bdfbf00212db0f6924d9f3d5ab50d3cc` | - | `src/views/cert/certAudit.vue#L155-L162` |
| `cert__certAudit__c002__batchAudit` | 批量通过 | `POST /admin/cert/batchAudit` | `aa45af5e97bc412bff8b0929b765ca39b24939b5ba204b21eee23b0d92ce495b` | if (this.multipleSelection.length === 0) return this.$message.warning('请先勾选要通过的证书'); | `src/views/cert/certAudit.vue#L196` |
| `cert__certAudit__c003__batchAudit` | 批量拒绝 | `POST /admin/cert/batchAudit` | `aa45af5e97bc412bff8b0929b765ca39b24939b5ba204b21eee23b0d92ce495b` | if (this.multipleSelection.length === 0) return this.$message.warning('请先勾选要拒绝的证书'); | `src/views/cert/certAudit.vue#L224` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `cert__certAudit__c001__getAuditList` | `data.list` | `list` | 是 | - | `src/views/cert/certAudit.vue#L164` |
| `cert__certAudit__c001__getAuditList` | `data.total` | `total` | 是 | - | `src/views/cert/certAudit.vue#L165` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`conditional`）
  - `comp__components__certComponents__CertAuditDialog`（`src/components/certComponents/CertAuditDialog.vue`，确定性：`conditional`）
  - `comp__components__declaration__processLogVis`（`src/components/declaration/processLogVis.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyTable__xhyTable`：列表主体挂载共享表格组件 xhy-table（ref="Table"），通过 #batch 插槽提供批量操作区、#column 插槽承载列定义，并向父组件抛出 selection-change；批量成功后被调用 clearSelection() 清空勾选。（`src/views/cert/certAudit.vue#L32-L89`, `src/views/cert/certAudit.vue#L200`, `src/views/cert/certAudit.vue#L228`）
- **[shared_component_open]** `comp__components__certComponents__CertAuditDialog`：单条「查看 / 审核」经 $refs.certAuditDialog.open(row) 打开共享审核弹窗 cert-audit-dialog，弹窗内部调用 auditDetail / certAudit 并在成功后抛出 success 事件。（`src/views/cert/certAudit.vue#L96`, `src/views/cert/certAudit.vue#L179-L181`）
- **[shared_component_open]** `comp__components__declaration__processLogVis`：「审核记录」经 $refs['processLogVis'].showProcessLog(processId) 打开共享流程日志弹窗 process-log-vis。（`src/views/cert/certAudit.vue#L97`, `src/views/cert/certAudit.vue#L140-L143`）
- **[api_mutation]** `POST /admin/cert/batchAudit`：批量通过（auditStatus=1）与批量拒绝（auditStatus=-1 + rejectReason）均为写操作，成功后刷新列表并清空勾选。（`src/views/cert/certAudit.vue#L196`, `src/views/cert/certAudit.vue#L224`）

- **边界/异常**：行 auditStatus === 0 但 processUserBo 存在且 hasCurUser(processUserBo.userIds) 为 false（当前管理员不是该流程节点执行人） → 「审核」按钮的 v-else-if 不成立、「查看」的 v-if 也不成立，该行操作列只剩可能存在的「审核记录」按钮，无法直接审核。（`src/views/cert/certAudit.vue#L78-L87`, `src/views/cert/certAudit.vue#L145-L147`）
- **边界/异常**：行 auditStatus !== 0（已通过 / 已驳回） → 只渲染「查看」按钮，弹窗以只读方式打开；已驳回且存在 rejectReason 时流程节点列另挂 el-tooltip 展示驳回理由。（`src/views/cert/certAudit.vue#L70-L80`）
- **边界/异常**：行 operateType !== 1（变更为 2 / 删除为 3） → selectableRow 返回 false，多选列无法勾选该行，不能参与批量通过/拒绝；操作类型列分别显示「变更」「删除」。（`src/views/cert/certAudit.vue#L47-L53`, `src/views/cert/certAudit.vue#L182-L184`）
- **边界/异常**：multipleSelection 为空 → 「批量通过」「批量拒绝」按钮因 v-if="multipleSelection.length > 0" 不渲染；即使直接调用方法也有 length === 0 的 warning 守卫兜底。（`src/views/cert/certAudit.vue#L34-L38`, `src/views/cert/certAudit.vue#L189`, `src/views/cert/certAudit.vue#L207`）
- **边界/异常**：GET /admin/cert/auditList 返回 res.errno !== 0 → 走 else 分支 $message.warning(res.errmsg)，this.certList / this.total 保持上一次的值不更新。（`src/views/cert/certAudit.vue#L162-L169`）
- **边界/异常**：批量拒绝录入理由时在 $prompt 中点「取消」 → $prompt 取消会抛错，被外层 try/catch 捕获后 return，不提交 batchAudit、列表不刷新。（`src/views/cert/certAudit.vue#L210-L223`）
- **边界/异常**：批量拒绝时持续提交空理由 → while (!rejectReason.trim()) 循环重新弹出 $prompt 并 warning「拒绝理由不能为空！」，直到录入非空理由或用户取消。（`src/views/cert/certAudit.vue#L212-L220`）
- **边界/异常**：搜索框内容为空 → 请求参数 searchText 传 null（this.searchText || null），后端按不筛选处理。（`src/views/cert/certAudit.vue#L161`）
- **边界/异常**：批量通过/拒绝成功后共享表格尚未就绪 → this.$refs.Table?.clearSelection && this.$refs.Table.clearSelection() 用可选链与短路保护，跳过清空表格勾选，但仍会执行 this.multipleSelection = []。（`src/views/cert/certAudit.vue#L200-L201`, `src/views/cert/certAudit.vue#L228-L229`）
- **边界/异常**：请求在网络 / HTTP 层失败（http.get / http.post 返回的 Promise 被 reject；axios 响应拦截器会先统一弹出「后台不能连接，请检查网络或联系协会易系统管理员」） → getAuditCert 只挂了 .then、没有 catch；batchPass / batchReject 的 await batchAudit 也不在 try/catch 内（catch 只包 $confirm / $prompt 的取消），因此失败时本页不会弹「批量通过失败 / 批量拒绝失败」，不刷新列表、不清空勾选，并产生未捕获的 Promise rejection。（`src/views/cert/certAudit.vue#L154-L170`, `src/views/cert/certAudit.vue#L196-L204`, `src/views/cert/certAudit.vue#L224-L232`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：审核弹窗 cert-audit-dialog（open(row) 后内部调用 src/api/cert.js#auditDetail 与 src/api/cert.js#certAudit）与流程日志弹窗 process-log-vis（内部再挂 process-log 并调用 exportProcessLog2Doc）的内部交互、接口参数与响应字段未在本页切片中展开。（`src/views/cert/certAudit.vue#L96-L97`）
- **[runtime_dependent]**（`refId=None`）：「审核」按钮可见性依赖运行期管理员身份与流程节点数据：hasCurUser 以 userIds.includes(this.$getAdminId()) 判定，processUserBo.userIds 由后端返回，不同节点的可审核人不同。（`src/views/cert/certAudit.vue#L82-L84`, `src/views/cert/certAudit.vue#L145-L147`）
