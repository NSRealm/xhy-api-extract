# `/column/memberServe` — 平台版块 > 服务窗口

- **`pageId`**：`column__memberServe` · **菜单域**：`column` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/column/memberServe/memberServe.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2752-L2759`

## 一、页面概览

「服务窗口」页（/column/memberServe）位于「平台版块 -> 服务窗口」，是协会处理会员咨询与配置服务项目的多视图页，靠 this.currentView 在 consult / serveList / serveCategory 三个视图间切换（后两者挂载子组件 serveList / serveType，并通过向自身路由 /column/memberServe 追加 query.view 的 $router.push 实现）。左侧菜单显隐由后端返回的 res.path 动态重算，已登录管理员可直接通过 URL 直达，本路由无 meta.adminPerm 级别限制。咨询视图初始化即调用 /admin/member/service/consultList 拉取分页列表（支持按服务类型、关键字、创建时间区间、处理状态筛选），并提供批量/单条标记处理状态、设为精选问答、改派接待单位、回复咨询（正文 + COS 附件）等写操作，「咨询人」列可打开 user-drawer / member-drawer 抽屉。

## 二、四层权限与入口约束

- **访问入口**：由左侧导航「平台版块 -> 服务窗口」进入 /column/memberServe；也可由外部入口带 query 进入（?type=&keyword= 预填筛选条件，?view=serveList|serveCategory 直接落到服务设置/服务分类子视图）。
- **URL 参数**：view=视图标识（this.$route.query.view），命中 'serveList' / 'serveCategory' 时直接进入对应子视图，否则回落 consult；type=服务类型（this.$route.query.type），created 中做 1→7（产品名称）、3→6（专家名称）语义映射，作为 consultList 的 type 参数；keyword=关键字（this.$route.query.keyword），预填搜索框并作为 consultList 的 keyword 参数

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/column/memberServe`） · 静态隐藏：`False`
- 路由未设置静态隐藏（staticHidden: false，meta 仅声明 title: '服务窗口'），也无 meta.adminPerm
- 运行时由 permission.js 第 42–44 行对 child.meta.hidden 重新赋值：本路由无 meta.adminPerm，故 hidden = !checkPathExistence(role, route[i].path, path)；后端菜单返回 /column/memberServe 时左侧「平台版块 -> 服务窗口」显示，未返回时隐藏

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 免登录白名单内（whiteList 仅含 /printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList），进入前须通过登录态校验，未登录时按 permission.js 第 160–167 行重定向至 /login
- 登录后动态路由经 router.addRoutes 全量注册，beforeEach 仅校验登录态与 to.matched[].meta.adminPerm（本路由无 adminPerm，第 170–178 行直接放行），菜单路径只决定左侧导航显隐，不参与 URL 直达判定，也无 proRouter 物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部筛选区与咨询表格整体受 v-if="currentView === 'consult'" 控制；serveList / serveType 子视图分别受 v-if="currentView === 'serveList'" / v-if="currentView === 'serveCategory'" 控制
- 批量「标为已处理」/「标为待处理」按钮分别 :disabled="!canBatchChangeStatus(1)" / :disabled="!canBatchChangeStatus(0)"，并共享 :loading="statusChangeLoading"；表格行勾选列 :selectable="canSelectConsult"
- 行内「回复」按钮 :disabled="statusChangeLoading || replyLoading || changeReceptionCompanyLoading"；行内状态按钮仅在 v-if="canSelectConsult(row)" 时渲染，文案由 Number(row.status) === 1 ? '标为待处理' : '标为已处理' 决定
- 精选问答星标 el-tooltip 仅在 v-if="row.status === 1 && (row.isQuality || hasConsultReply(row))" 时渲染，tooltip 文案为 row.isQuality ? '取消精选问答' : '设为精选问答'
- 「更换接待单位」区块 v-if="canChangeReceptionCompany"（即 isSecretaryView && Number(detailItem?.receptionistType) === 3，其中 isSecretaryView = this.branchIdMixin === 0）；「确认改派」按钮 :disabled="!canSubmitReceptionCompanyChange"
- 「当前接待单位」仅在 v-if="detailItem && Number(detailItem.receptionistType) === 3" 时显示；「当前接待人」还需 detailItem.receptionUserName 为真
- 详情弹窗的右上角关闭与 ESC 关闭在 statusChangeLoading / replyLoading / changeReceptionCompanyLoading 任一为真时禁用（:show-close / :close-on-press-escape）；弹窗内「取 消」:disabled="statusChangeLoading || replyLoading || changeReceptionCompanyLoading"，「确 定」:disabled="statusChangeLoading || changeReceptionCompanyLoading"
- 回复附件上传 el-upload 仅在 v-if="answerPics.length < 5" 时渲染（最多 5 个），格式校验由 beforeUploadFileImgMixin 按 acceptImgMixin + fileExtMapMixin 执行
- xhy-answer 表单答案区仅在 v-if="detailItem.hasForm" 成立且 formId 非空（v-if="formId"）时渲染；「提问时间」列仅 v-if="questionAndAnswerList && questionAndAnswerList.length" 时输出

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：6 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联 6 条 xhy-api 后端接口契约（/admin/member/service/changeConsultStatus、/admin/member/service/setQuality、/admin/member/service/consultList、/admin/member/service/receptionCompanyList、/admin/member/service/changeReceptionCompany、/admin/member/service/reply），均需经 Spring Security AuthenticationFilter + TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装自动注入 shId 并附加 MD5 签名（sign 与 signTimeStamp 请求头）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 调用 getCurrentView() 决定首屏视图：先读 this.$route.query.view，若属于 ['serveList', 'serveCategory'] 则 localStorage.removeItem('serveType') 后直接返回该视图；否则读取 localStorage.getItem('serveType')，读到值即 removeItem，并按 'serveList' -> 'serveList'、'serveType' -> 'serveCategory' 映射；都未命中时回落 'consult'，结果写入 this.currentView。；结果：this.currentView 取 'consult'（默认）/ 'serveList' / 'serveCategory'，决定首屏渲染咨询列表还是 serveList / serveType 子组件；读取后立即清除 localStorage 'serveType'，避免下次进入沿用旧视图。 （证据：`src/views/column/memberServe/memberServe.vue#L362`, `src/views/column/memberServe/memberServe.vue#L449-L462`）
2. **[created]** 条件：仅在 $route.query 中存在 type 或 keyword 时（if (type || keyword)） → 解构 this.$route.query 的 type / keyword：this.type 先 Number(type)，再按 if (this.type === 1) this.type = 7、if (this.type === 3) this.type = 6 做语义映射；this.keyword 直接赋值。；结果：服务类型筛选器 this.type 与搜索框 this.keyword 被路由参数预填（用于外部入口带条件跳转）；无参数时保持 data 默认值 type=0、keyword=''。 （证据：`src/views/column/memberServe/memberServe.vue#L363-L369`, `src/views/column/memberServe/memberServe.vue#L330-L344`）
3. **[created]** 条件：仅在 this.currentView === 'consult' 时 → 调用 getConsultList()：先清空 selectedConsults 与 $refs.Table.clearSelection()，再组装 shId、page、size、type、keyword；仅当 consultDateRange 为长度 2 且有值的区间时补 startTime/endTime，仅当 this.status !== -1 时补 status；随后以 return consultList(params).then(...) 发起 GET /admin/member/service/consultList（getConsultList 本身不是 async、未使用 await，created 也不等待它返回）。（覆盖 `callId`: column__memberServe__c003__consultList）；结果：res.errno !== 0 时 $message.warning(res.errmsg) 且不渲染数据；为 0 时 this.total = res.total || 0，lastPage = Math.max(1, Math.ceil(this.total / this.size))，若当前 page 超过 lastPage 则 page = lastPage 并递归再查一次，最终 list 每项补 index = size * (page - 1) + index + 1；finally 中 tableLoading = false。 （证据：`src/views/column/memberServe/memberServe.vue#L370`, `src/views/column/memberServe/memberServe.vue#L551-L583`）

## 四、用户核心交互流

### 筛选咨询列表（时间区间 / 服务类型 / 关键字 / 处理状态）（`flow_search_consult`）
- **触发入口**：`顶部筛选区：el-date-picker、类型下拉（请选择）、关键字输入框、搜索按钮、状态下拉（请选择）` / `@change="searchConsultList" / @change="searchSwitch" / @click="getConsultList" / @change="getConsultList"`（`src/views/column/memberServe/memberServe.vue#L7-L31`）
- **前置条件**：筛选区随 v-if="currentView === 'consult'" 渲染，仅在咨询视图可用；类型选项固定为 服务标题(0) / 产品名称(7) / 供求标题(2) / 专家名称(6)
  1. 条件：仅在日期区间变化时（el-date-picker @change="searchConsultList"） → searchConsultList() 先把 this.page 置 1，再调用 getConsultList()；此时 consultDateRange 为 [start, end] 或 null，getConsultList 仅在 range && range.length === 2 && range[0] && range[1] 成立时补 startTime / endTime。 → 结果：从第 1 页按新的创建时间区间重查咨询列表；清空日期后请求不再携带 startTime / endTime。 （`src/views/column/memberServe/memberServe.vue#L7-L17`, `src/views/column/memberServe/memberServe.vue#L561-L566`, `src/views/column/memberServe/memberServe.vue#L585-L588`）
  2. 条件：仅在切换搜索类型时（el-select @change="searchSwitch"） → searchSwitch() 在 this.keyword 非空时先清空关键字，再调用 searchConsultList()（page 置 1 后查一次）。 → 结果：切换「服务标题 / 产品名称 / 供求标题 / 专家名称」后清空关键字，并按新 type 从第 1 页重查。 （`src/views/column/memberServe/memberServe.vue#L18-L23`, `src/views/column/memberServe/memberServe.vue#L590-L595`）
  3. 条件：仅在关键字输入框回车（@keyup.enter.native）、点搜索按钮（@click）或清空输入（@clear）时 → 三种触发都落到 searchConsultList() / getConsultList()：先按当前 this.keyword 组参，再请求 /admin/member/service/consultList。 → 结果：按关键字重查列表；关键字最长 20 个字符（maxlength="20"），清空时按空关键字重查。 （`src/views/column/memberServe/memberServe.vue#L18-L25`）
  4. 条件：仅在处理状态下拉变化时（el-select @change="getConsultList"） → 直接调用 getConsultList()，状态取值为 0 待处理 / 1 已处理 / 2 待接收 / -1 全部；因 if (this.status !== -1) params.status = this.status，只有非「全部」时才把 status 放进请求参数。 → 结果：按处理状态过滤列表；选「全部」(-1) 时请求不带 status 字段。 （`src/views/column/memberServe/memberServe.vue#L26-L31`, `src/views/column/memberServe/memberServe.vue#L554-L567`）

### 咨询列表翻页 / 调整每页条数（`flow_pagination_consult`）
- **触发入口**：`分页器页码与每页条数选择器` / `@current-change="getConsultList" / @size-change="getConsultList"`（`src/views/column/memberServe/memberServe.vue#L105-L109`）
- **前置条件**：分页器 :current-page.sync="page"、:page-size.sync="size"，可选条数来自 commonMixins 的 pageSizeArrayMixin（[10, 20, 50, 100]），总数为 total；两个事件都直接绑定 getConsultList，翻页与改每页条数都会重查咨询列表
  1. 条件：无条件（点击页码或改变每页条数即触发） → page / size 通过 .sync 回写到 data，随后 getConsultList() 以当前的 page、size 组参请求 GET /admin/member/service/consultList；进入方法即 selectedConsults = [] 并调用 $refs.Table?.clearSelection()。（`callId`: column__memberServe__c003__consultList） → 结果：按新页码/条数重查并重算 index = size * (page - 1) + index + 1；勾选状态被清空（selectedConsults 置空 + clearSelection）；若总数变化导致 page 超过 lastPage，会回写 page 后递归重查一次。 （`src/views/column/memberServe/memberServe.vue#L105-L109`, `src/views/column/memberServe/memberServe.vue#L551-L583`）

### 批量标记咨询为已处理 / 待处理（`flow_batch_change_status`）
- **触发入口**：`标为已处理 / 标为待处理（表格批量操作区）` / `@click="changeConsultStatuses(selectedConsults, 1)" / @click="changeConsultStatuses(selectedConsults, 0)"`（`src/views/column/memberServe/memberServe.vue#L37-L42`）
- **前置条件**：按钮 :disabled="!canBatchChangeStatus(1)" / :disabled="!canBatchChangeStatus(0)"：需 statusChangeLoading/tableLoading/replyLoading/changeReceptionCompanyLoading 均为假，已勾选 1~100 条，所选行都满足 canSelectConsult 且（目标为待处理时）没有 status === 2 的行，并至少有一行状态与目标不同；勾选结果由 xhy-table 的 @selection-change="handleConsultSelectionChange" 回写 this.selectedConsults；方法内再次校验 if (![0, 1].includes(status)) return，只接受 0 / 1 两种目标状态
  1. 条件：仅在批量按钮可点击（未被 :disabled 禁用）时 → changeConsultStatuses(rows, status) 做前置校验：selectedRows.length 为 0 或大于 100 → warning「请选择1至100条咨询」；存在 !canSelectConsult(row) 或（status === 0 && Number(row.status) === 2）的行 → warning「所选咨询状态不支持此操作，请重新选择」；selectedRows.every(row => Number(row.status) === status) → warning「所选咨询已处于目标状态」；全部通过后用 [...new Set(...)] 去重出 ids，并 await this.$confirm(`确定将选中的 ${ids.length} 条咨询标为${statusText}吗？`, '修改处理状态', { type: 'warning' })。 → 结果：任一校验不通过则只弹提示、不发请求；二次确认取消（error 为 'cancel'/'close'）时同样不发请求；确认后进入状态修改。 （`src/views/column/memberServe/memberServe.vue#L388-L401`, `src/views/column/memberServe/memberServe.vue#L403-L416`, `src/views/column/memberServe/memberServe.vue#L432-L436`）
  2. 条件：仅在二次确认通过后 → 以 changeConsultStatus({ shId: this.$getShId(), ids: ids.join(','), status }) 请求 POST /admin/member/service/changeConsultStatus，ids 为去重后的逗号串。（`callId`: column__memberServe__c001__changeConsultStatus） → 结果：res.errno !== 0 时提示 res.errmsg、关闭详情弹窗并重新 getConsultList()；成功且 ids 命中当前详情 detailItem.id 时同步 detailItem.status 为目态、关闭弹窗、清空 answer 与 answerPics，随后 $message.success(`已标为${statusText}`) 并 await getConsultList() 刷新；finally 中 statusChangeLoading = false。 （`src/views/column/memberServe/memberServe.vue#L414-L437`）

### 单条咨询标记为已处理 / 待处理（`flow_single_change_status`）
- **触发入口**：`行内「{{ Number(row.status) === 1 ? '标为待处理' : '标为已处理' }}」与详情弹窗内同款按钮` / `@click="changeConsultStatuses([row], Number(row.status) === 1 ? 0 : 1)"`（`src/views/column/memberServe/memberServe.vue#L96-L100`, `src/views/column/memberServe/memberServe.vue#L249-L253`）
- **前置条件**：行内按钮 v-if="canSelectConsult(row)"：row 存在且 status 属于 [0, 1, 2]；行内按钮 :disabled="statusChangeLoading || replyLoading || changeReceptionCompanyLoading"；弹窗内按钮 :disabled="replyLoading || changeReceptionCompanyLoading"
  1. 条件：无条件（按钮可点击即触发） → 以单元素数组调用 changeConsultStatuses：Number(row.status) === 1 时目标为 0（标为待处理），否则目标为 1（标为已处理）；复用同一套前置校验、$confirm 与 changeConsultStatus 请求。 → 结果：成功提示「已标为待处理 / 已处理」并刷新列表；从详情弹窗内触发且命中 detailItem.id 时同时把 detailItem.status 改为目态、关闭弹窗并清空回复草稿。 （`src/views/column/memberServe/memberServe.vue#L424-L431`）

### 将咨询设为 / 取消精选问答（`flow_toggle_quality`）
- **触发入口**：`状态列星标（el-tooltip 内 span）` / `@click.stop="toggleQuality(row)"`（`src/views/column/memberServe/memberServe.vue#L85-L89`）
- **前置条件**：星标仅在 row.status === 1 && (row.isQuality || hasConsultReply(row)) 时渲染（已处理且已精选或已有回复）；tooltip 文案随状态切换：row.isQuality ? '取消精选问答' : '设为精选问答'
  1. 条件：无条件（点击星标即触发） → toggleQuality(row) 以 setQuality({ id: row.id, isQuality: !row.isQuality }) 取反当前精选状态，请求 POST /admin/member/service/setQuality。（`callId`: column__memberServe__c002__setQuality） → 结果：按 res.errno 选择 success 或 warning 提示 res.errmsg；errno === 0 时调用 getConsultList() 刷新列表，星标最终状态以列表接口返回的 row.isQuality 为准。 （`src/views/column/memberServe/memberServe.vue#L542-L548`）

### 查看咨询详情并回复（正文 + 附件）（`flow_open_detail_and_reply`）
- **触发入口**：`回复` / `@click="details(row)"`（`src/views/column/memberServe/memberServe.vue#L94-L95`）
- **前置条件**：「回复」按钮 :disabled="statusChangeLoading || replyLoading || changeReceptionCompanyLoading"；提交前回复正文 this.answer 必须非空（input 上 v-model.trim，maxlength="500"）
  1. 条件：仅在 row.id 为真时（if (!row.id) return） → details(row) 把整行数据写入 this.detailItem、置 this.detailVis = true 打开「咨询详情」弹窗，同时 formId = row.formId、answerId = row.id、selectedReceptionCompanyId = row.companyId ? String(row.companyId) : ''、selectedReceptionUserName = row.receptionUserName || ''，并清空 answer、answerPics、receptionCompanyOptions。 → 结果：弹窗展示当前接待类型（getReceptionistTypeLabel 映射 管理员/用户组/单位会员/挂载主体）与历史问答列表，回复草稿为空白。 （`src/views/column/memberServe/memberServe.vue#L116-L137`, `src/views/column/memberServe/memberServe.vue#L439-L447`, `src/views/column/memberServe/memberServe.vue#L719-L733`）
  2. 条件：仅在 row.hasForm 为真时（row.hasForm && this.$nextTick(...)） → 在下一次 DOM 更新后调用 xhy-answer 子组件的 ref 方法 getList({ recordId: row.id })；该组件在 detailItem.hasForm 为真且 formId 非空时渲染（:form-id="formId"、:subject-type="12"）。 → 结果：表单类咨询在弹窗内渲染用户提交的表单问答内容；非表单咨询不渲染该区块，也不调用 getList。 （`src/views/column/memberServe/memberServe.vue#L178-L186`, `src/views/column/memberServe/memberServe.vue#L727-L729`）
  3. 条件：仅在 canChangeReceptionCompany 为真时（isSecretaryView 即 branchIdMixin === 0，且 Number(detailItem.receptionistType) === 3） → await getReceptionCompanyOptions()：以 receptionCompanyList({ shId: this.$getShId(), consultId: this.detailItem.id }) 请求 GET /admin/member/service/receptionCompanyList，把 res.data（数组或 res.data.list）归一化为 companyId/companyName/receptionUserId/receptionUserName 并过滤空 companyId；随后 handleReceptionCompanyChange(this.selectedReceptionCompanyId) 回显「新接待人」。（`callId`: column__memberServe__c004__receptionCompanyList） → 结果：「更换接待单位」下拉拿到可选单位列表并回显新建接待人；errno !== 0 时提示 res.errmsg 且选项置空；finally 中 receptionCompanyLoading = false。 （`src/views/column/memberServe/memberServe.vue#L139-L157`, `src/views/column/memberServe/memberServe.vue#L347-L359`, `src/views/column/memberServe/memberServe.vue#L597-L620`, `src/views/column/memberServe/memberServe.vue#L735-L738`）
  4. 条件：仅在问题/回复带附件且附件不是图片时（v-if="(item.question || item.answer) && item.pics && item.pics.length" 且 !hasImgUrlMixin(pic)） → loadFileNames 过滤出非图片地址，逐条 await getFileNameByUrlMixin(url) 取文件名并 $set 进 fileNameMap；模板以 fileNameMap[pic] || getFileNameByUrlSyncMixin(pic) 展示文件名，点击时走 downloadFileMixin({ fileUrl: pic }) 下载。 → 结果：图片附件渲染 el-image 预览，非图片附件显示为可点击的文件名条；文件名解析失败时退回同步取值。 （`src/views/column/memberServe/memberServe.vue#L204-L215`, `src/views/column/memberServe/memberServe.vue#L702-L716`）
  5. 条件：仅在用户在弹窗内选择附件时（el-upload :http-request="httpRequestCos" :on-success="uploadSuccess"） → httpRequestCos({ file, onSuccess }) 调 cosUploadFileObj({ filePath: file, typeName: 'memberServe', type: 'answerPics' }) 直传 COS，成功后 onSuccess(res) 触发 uploadSuccess，把地址 push 进 answerPics 并记录 fileNameMap；点删除图标执行 del(answerPicsIndex) 从 answerPics 移除。 → 结果：回复附件（图片或文档）累积到 answerPics，最多 5 个（v-if="answerPics.length < 5"），最终以 answerPics.filter(item => item).join(',') 作为 answerPics 参数提交。 （`src/views/column/memberServe/memberServe.vue#L224-L246`, `src/views/column/memberServe/memberServe.vue#L523-L540`, `src/common/mixin.js#L486-L497`）
  6. 条件：点击「确 定」且 this.answer 非空时 → confirmReply() 先判 if (this.statusChangeLoading || this.replyLoading || this.changeReceptionCompanyLoading) return，再组装 { id: this.answerId, reply: this.answer, answerPics: this.answerPics.filter(item => item).join(',') } 并 return serveReply(params).then(...)（未使用 await；replyLoading 由 .finally 复位），请求 POST /admin/member/service/reply。（`callId`: column__memberServe__c006__serveReply） → 结果：按 res.errno 选择 success 或 warning 提示 res.errmsg，并关闭详情弹窗；errno === 0 时清空 answerPics，随后 return this.getConsultList() 刷新列表；finally 中 replyLoading = false。 （`src/views/column/memberServe/memberServe.vue#L255-L256`, `src/views/column/memberServe/memberServe.vue#L750-L769`）

### 把咨询改派给其它接待单位（`flow_change_reception_company`）
- **触发入口**：`确认改派` / `@click="confirmChangeReceptionCompany"`（`src/views/column/memberServe/memberServe.vue#L161-L169`）
- **前置条件**：改派区块 v-if="canChangeReceptionCompany" 可见（秘书长视角 branchIdMixin === 0 且接待类型为 3）；「确认改派」:disabled="!canSubmitReceptionCompanyChange"：改派区块可见、三项 loading 均为假、已选接待单位且与 detailItem.companyId 不同；「请选择接待单位」下拉的 @change="handleReceptionCompanyChange" 只回显新接待人姓名，不发请求
  1. 条件：仅在选中了与当前不同的接待单位（canSubmitReceptionCompanyChange 为真）时 → confirmChangeReceptionCompany() 在 receptionCompanyOptions 中按 String(item.companyId) === String(this.selectedReceptionCompanyId) 查找选中项，找不到则 warning「请选择有效的接待单位」并 return；找到后 await this.$confirm(`确定将该咨询改派给【${selectedItem.companyName || '--'} / ${selectedItem.receptionUserName || '--'}】吗？改派后原单位将失去后续处理权限。`, '提示', { type: 'warning' })。 → 结果：取消确认时不发请求；确认后进入改派请求。 （`src/views/column/memberServe/memberServe.vue#L139-L174`, `src/views/column/memberServe/memberServe.vue#L622-L644`）
  2. 条件：仅在二次确认通过后 → 以 changeReceptionCompany({ consultId: this.detailItem.id, targetCompanyId: selectedItem.companyId, shId: this.$getShId() }) 请求 POST /admin/member/service/changeReceptionCompany。（`callId`: column__memberServe__c005__changeReceptionCompany） → 结果：errno !== 0 时提示 res.errmsg、关闭详情弹窗并重新 getConsultList()；成功时 syncChangedReceptionCompany 用响应 data 的 companyId/companyName/receptionUserId/receptionUserName/status 回写 detailItem 与列表中对应行并再查一次列表，同时把下拉值与新接待人回显，$message.success('改派成功，后续将由新单位接待人处理')；finally 中 changeReceptionCompanyLoading = false。 （`src/views/column/memberServe/memberServe.vue#L646-L701`）

### 在咨询列表 / 服务设置 / 服务分类三视图间切换（`flow_switch_view`）
- **触发入口**：`服务设置（按钮）与 serveList / serveType 子组件的返回、分类入口` / `@click="goServeList" / serveList @back="goConsult" / serveList @go-category="goServeCategory"`（`src/views/column/memberServe/memberServe.vue#L32`, `src/views/column/memberServe/memberServe.vue#L112-L113`）
- **前置条件**：「服务设置」按钮随 v-if="currentView === 'consult'" 渲染；切换全部通过向本页自身路由 /column/memberServe 追加 query.view 的 $router.push 完成，由 watch '$route.query' 重算视图
  1. 条件：无条件（点击「服务设置」） → goServeList() 执行 this.$router.push({ path: '/column/memberServe', query: { view: 'serveList' } })。 → 结果：路由 query 变化触发 watch '$route.query'：this.currentView = this.getCurrentView() 返回 'serveList'（并 removeItem('serveType')），serveList 子组件渲染；因 currentView !== 'consult'，watch 内不重查咨询列表。 （`src/views/column/memberServe/memberServe.vue#L32`, `src/views/column/memberServe/memberServe.vue#L476-L483`, `src/views/column/memberServe/memberServe.vue#L372-L381`）
  2. 条件：仅在 serveList 子组件抛出 back 事件时（@back="goConsult"） → goConsult() 执行 this.$router.push({ path: '/column/memberServe' })，不带 query。 → 结果：currentView 回落 'consult'，watch 中把 page 置 1、setConsultSearch(query) 后调用 getConsultList() 重新拉取咨询列表。 （`src/views/column/memberServe/memberServe.vue#L112`, `src/views/column/memberServe/memberServe.vue#L464-L474`, `src/views/column/memberServe/memberServe.vue#L485-L489`）
  3. 条件：仅在 serveList 子组件抛出 go-category 事件时（@go-category="goServeCategory"） → goServeCategory() 执行 this.$router.push({ path: '/column/memberServe', query: { view: 'serveCategory' } })。 → 结果：currentView 变为 'serveCategory'，serveType 子组件渲染；其 back 事件再触发 goServeList 回到服务列表视图。 （`src/views/column/memberServe/memberServe.vue#L113`, `src/views/column/memberServe/memberServe.vue#L491-L498`）

### 打开咨询人 / 会员详情抽屉（`flow_open_drawer`）
- **触发入口**：`咨询人用户名（{{ row.username }}，xhy-link-o 链接样式）` / `@click="drawerOpen({type:'toUser',idObj:{userId:row.userId}})"`（`src/views/column/memberServe/memberServe.vue#L54-L58`）
- **前置条件**：用户名 span 随 v-if="currentView === 'consult'" 渲染；toUser 场景要求 idObj.userId 非空，否则 drawerOpen 直接 return
  1. 条件：无条件（点击用户名） → commonMixins.drawerOpen 按 type 校验 id（isIdEmpty），在 $nextTick 后取 this.$refs.userDrawer 并调用 openDrawer(idObj) 打开用户抽屉。 → 结果：右侧滑出用户详情抽屉；若抽屉未挂载则 console.warn('The Drawer component is not yet mounted.')，不打开。 （`src/views/column/memberServe/memberServe.vue#L261-L265`, `src/common/mixins/commonMixins.js#L38-L59`）
  2. 条件：仅在抽屉内部继续跳转时（user-drawer 的 @drawerOpen / member-drawer 的 @drawerOpen） → user-drawer 派发 drawerOpen 时转换为 drawerOpen({ type: 'toMember', idObj }) 打开 member-drawer；member-drawer 反之转换为 type: 'toUser' 回到用户抽屉。 → 结果：用户抽屉与会员抽屉可互相串联打开，形成「用户 -> 会员 -> 用户」的跳转链。 （`src/views/column/memberServe/memberServe.vue#L261-L269`, `src/common/mixins/commonMixins.js#L43-L58`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `column__memberServe__c001__changeConsultStatus` | 标为已处理 | `POST /admin/member/service/changeConsultStatus` | `d753fd555f4dc3ced230edf4f2186f1061d75ba07122f63a983fe2fa06486622` | if (selectedRows.every(row => Number(row.status) === status)) return this.$message.warning('所选咨询已处于目标状态'); | `src/views/column/memberServe/memberServe.vue#L417` |
| `column__memberServe__c002__setQuality` | span | `POST /admin/member/service/setQuality` | `84d5d625cbdbadc2d039d8c90fa843bb76471452e538dc1b718f58c22540be60` | - | `src/views/column/memberServe/memberServe.vue#L543` |
| `column__memberServe__c003__consultList` | el-button | `GET /admin/member/service/consultList` | `1b8b22eb516ed164edf927d6fbaecfaccb0afe2e5f417181be66f109ba1b2713` | - | `src/views/column/memberServe/memberServe.vue#L568` |
| `column__memberServe__c004__receptionCompanyList` | getReceptionCompanyOptions | `GET /admin/member/service/receptionCompanyList` | `0cb73e1286ec357135746d010622404f57a1e2a35562017a9183f28f98267473` | - | `src/views/column/memberServe/memberServe.vue#L600-L603` |
| `column__memberServe__c005__changeReceptionCompany` | 确认改派 | `POST /admin/member/service/changeReceptionCompany` | `2fbb8f8035096fe11829189376bccec17f450fe044e5d5956bb85fd16b6e2f21` | if (!selectedItem) { this.$message.warning('请选择有效的接待单位'); return; } | `src/views/column/memberServe/memberServe.vue#L648-L652` |
| `column__memberServe__c006__serveReply` | 确 定 | `POST /admin/member/service/reply` | `8a1d440c26acbf6d12f2d456bca1fb14dc34ac85bacf429abc1be6cfe0f8805d` | if (this.statusChangeLoading \|\| this.replyLoading \|\| this.changeReceptionCompanyLoading) return; ; if (!this.answer) return this.$message.warning('请输入您的回复！') | `src/views/column/memberServe/memberServe.vue#L761` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `column__memberServe__c003__consultList` | `data.total` | `total` | 是 | - | `src/views/column/memberServe/memberServe.vue#L571` |
| `column__memberServe__c003__consultList` | `data.list` | `list` | 是 | - | `src/views/column/memberServe/memberServe.vue#L577` |
| `column__memberServe__c004__receptionCompanyList` | `data.list` | `list` | 是 | - | `src/views/column/memberServe/memberServe.vue#L609` |
| `column__memberServe__c005__changeReceptionCompany` | `data.companyId` | `companyId` | 是 | - | `src/views/column/memberServe/memberServe.vue#L662` |
| `column__memberServe__c005__changeReceptionCompany` | `data.companyName` | `companyName` | 是 | - | `src/views/column/memberServe/memberServe.vue#L663` |
| `column__memberServe__c005__changeReceptionCompany` | `data.receptionUserId` | `receptionUserId` | 是 | - | `src/views/column/memberServe/memberServe.vue#L664` |
| `column__memberServe__c005__changeReceptionCompany` | `data.receptionUserName` | `receptionUserName` | 是 | - | `src/views/column/memberServe/memberServe.vue#L665` |
| `column__memberServe__c005__changeReceptionCompany` | `data.status` | `status` | 是 | - | `src/views/column/memberServe/memberServe.vue#L666` |
| `column__memberServe__c005__changeReceptionCompany` | `data.companyId` | `companyId` | 是 | - | `src/views/column/memberServe/memberServe.vue#L668` |
| `column__memberServe__c005__changeReceptionCompany` | `data.receptionUserName` | `receptionUserName` | 是 | - | `src/views/column/memberServe/memberServe.vue#L669` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`conditional`）
  - `comp__components__column__memberServe__serveList`（`src/components/column/memberServe/serveList.vue`，确定性：`conditional`）
  - `comp__components__column__memberServe__serveType`（`src/components/column/memberServe/serveType.vue`，确定性：`conditional`）
  - `comp__components__xhyForm__xhyAnswer`（`src/components/xhyForm/xhyAnswer.vue`，确定性：`conditional`）
  - `comp__components__xhyDrawer__userDrawer`（`src/components/xhyDrawer/userDrawer.vue`，确定性：`confirmed`）
  - `comp__components__xhyDrawer__memberDrawer`（`src/components/xhyDrawer/memberDrawer.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `push` → `column__memberServe`（参数：view，`src/views/column/memberServe/memberServe.vue#L477-L482`）
  - `push` → `column__memberServe`（参数：无，`src/views/column/memberServe/memberServe.vue#L486-L488`）
  - `push` → `column__memberServe`（参数：view，`src/views/column/memberServe/memberServe.vue#L492-L497`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyTable__xhyTable`：咨询视图主体挂载共享表格组件 xhy-table（:loading="tableLoading"、:data="list"、:row-key="row => row.id"、@selection-change），通过 #batch 插槽注入批量状态按钮、#column 插槽注入勾选列与各数据列；组件自身不发请求。（`src/views/column/memberServe/memberServe.vue#L35-L104`）
- **[shared_component_open]** `comp__components__column__memberServe__serveList`：currentView === 'serveList' 时条件挂载服务列表子组件（含 serveList / serveTypeList / serveDelete / serveOnline / getServiceWxCode / exportFormAnswer 等 6 个内部接口），并监听其 back、go-category 事件回到咨询视图或服务分类视图。（`src/views/column/memberServe/memberServe.vue#L112`）
- **[shared_component_open]** `comp__components__column__memberServe__serveType`：currentView === 'serveCategory' 时条件挂载服务分类子组件（含 serveTypeList / newsCategoryList / serveTypeUpdate / serveTypeDelete / serveTypeDetail 等 5 个内部接口），其 back 事件再回到服务列表视图。（`src/views/column/memberServe/memberServe.vue#L113`）
- **[shared_component_open]** `comp__components__xhyForm__xhyAnswer`：表单类咨询（detailItem.hasForm 且 formId 非空）在详情弹窗内挂载 xhy-answer：:form-id="formId"、:subject-type="12"，并通过 ref 调用其 getList({ recordId }) 加载答案。（`src/views/column/memberServe/memberServe.vue#L184`, `src/views/column/memberServe/memberServe.vue#L727-L729`）
- **[shared_component_open]** `comp__components__xhyDrawer__userDrawer`：页面常驻挂载 user-drawer（:show-job-click="true"），点击咨询人用户名经 drawerOpen 调用其 openDrawer 打开，内部含 userCardInfo / getLatestUpdate 两个接口。（`src/views/column/memberServe/memberServe.vue#L261-L265`）
- **[shared_component_open]** `comp__components__xhyDrawer__memberDrawer`：页面常驻挂载 member-drawer（:show-job-click="true"），由 user-drawer 的 drawerOpen 事件触发打开，内部含 memberCardInfo / getLatestUpdate / memberFollowList / getSelfMemberPointList 四个接口。（`src/views/column/memberServe/memberServe.vue#L266-L269`）
- **[file_upload_cos]** `src/api/cos.js#cosUploadFileObj`：回复附件经 COS 直传（typeName: 'memberServe'、type: 'answerPics'），上传成功回调把地址写入 answerPics 与 fileNameMap，最终以逗号拼接作为 answerPics 参数提交。（`src/views/column/memberServe/memberServe.vue#L224-L246`, `src/views/column/memberServe/memberServe.vue#L523-L536`）
- **[storage_write]** `localStorage:serveType`：getCurrentView 在 query.view 命中子视图时，以及读到本机残留 'serveType' 时，均调用 localStorage.removeItem('serveType') 清除视图标记，避免下次进入沿用旧视图。（`src/views/column/memberServe/memberServe.vue#L451-L458`）
- **[route_navigation]** `column__memberServe（/column/memberServe）`：三种视图切换都是对本路由自身的 $router.push：goServeList 带 query.view=serveList、goConsult 不带 query、goServeCategory 带 query.view=serveCategory，靠 watch '$route.query' 重建视图而非整页刷新。（`src/views/column/memberServe/memberServe.vue#L476-L498`, `src/views/column/memberServe/memberServe.vue#L372-L381`）

- **边界/异常**：getConsultList 返回的 total 折算出的 lastPage 小于当前 page（如删改数据后页码越界） → 把 page 改写为 lastPage 并 return this.getConsultList() 递归重查一次，避免停留在空白页。（`src/views/column/memberServe/memberServe.vue#L571-L576`）
- **边界/异常**：批量改状态时：所选条数为 0 或超过 100、含状态不支持的行（含目标为待处理却选中 status === 2 的行）、或全部已处于目标状态 → 分别提示「请选择1至100条咨询」「所选咨询状态不支持此操作，请重新选择」「所选咨询已处于目标状态」，三种情况都不发请求。（`src/views/column/memberServe/memberServe.vue#L406-L411`）
- **边界/异常**：changeConsultStatus 返回 res.errno !== 0 → 提示 res.errmsg，关闭详情弹窗并重新 getConsultList()，避免界面残留过期状态；finally 仍复位 statusChangeLoading。（`src/views/column/memberServe/memberServe.vue#L418-L423`）
- **边界/异常**：改派时未选接待单位、选中项与当前 companyId 相同，或传入的 handler 找不到 selectedItem → canSubmitReceptionCompanyChange 返回 false 使「确认改派」按钮禁用；若仍进入 confirmChangeReceptionCompany 且找不到选中项，则 warning「请选择有效的接待单位」并 return，不发 /changeReceptionCompany 请求。（`src/views/column/memberServe/memberServe.vue#L351-L355`, `src/views/column/memberServe/memberServe.vue#L631-L638`）
- **边界/异常**：点击「确 定」时 this.answer 为空 → $message.warning('请输入您的回复！') 并 return，不调用 /admin/member/service/reply，replyLoading 不会置起。（`src/views/column/memberServe/memberServe.vue#L750-L752`）
- **边界/异常**：statusChangeLoading / replyLoading / changeReceptionCompanyLoading 任一为真（有请求在途） → 「回复」「标为待处理/已处理」「取 消」「确 定」「确认改派」等按钮被 :disabled 禁用，弹窗的右上角关闭与 ESC 关闭也被 :show-close / :close-on-press-escape 禁用，防止中断进行中的写操作。（`src/views/column/memberServe/memberServe.vue#L116-L121`, `src/views/column/memberServe/memberServe.vue#L248-L257`）
- **边界/异常**：回复附件已达 5 个（v-if="answerPics.length < 5" 不成立），或所选文件类型不在 acceptImgMixin / fileExtMapMixin 允许范围内 → 上传入口隐藏，不能再追加附件；类型校验失败时 beforeUploadFileImgMixin 弹出「抱歉，暂不支持该文件类型的上传！」并 return false 阻断上传。（`src/views/column/memberServe/memberServe.vue#L239-L245`, `src/common/mixin.js#L486-L497`）
- **边界/异常**：getReceptionCompanyOptions 返回 res.errno !== 0 → 提示 res.errmsg 且 receptionCompanyOptions 置空，「更换接待单位」下拉无选项、无法发起改派；finally 复位 receptionCompanyLoading。（`src/views/column/memberServe/memberServe.vue#L604-L608`）
- **边界/异常**：脚本中定义的 contact(row) 方法（$confirm 展示咨询人手机号） → 模板未绑定任何触发入口（全页无与该方法的 @click / 事件引用），属未绑定的死代码，页面无「查看咨询人手机号」入口、不可达。（`src/views/column/memberServe/memberServe.vue#L770-L778`）
- **边界/异常**：confirmChangeReceptionCompany 的 await this.$confirm(...)（L640-L644）位于 try 块之外；toggleQuality 的 await setQuality(...)（L542-L543）、getReceptionCompanyOptions 的 await receptionCompanyList(...)（L600-L603）所在方法只有 try/finally、没有 catch → 改派二次确认框点取消/关闭时 async 方法直接 reject，L671 的 catch 只包住 changeReceptionCompany 请求、捕获不到该 rejection，@click 调用方也不处理，属未捕获 rejection（不弹任何提示；此时 changeReceptionCompanyLoading 尚未置起，无需复位）。toggleQuality 的网络层异常同样以未捕获 rejection 结束且无 loading 状态；getReceptionCompanyOptions 的异常会向上抛出，details 中后续的 loadFileNames 文件名解析被跳过。（`src/views/column/memberServe/memberServe.vue#L640-L644`, `src/views/column/memberServe/memberServe.vue#L671-L677`, `src/views/column/memberServe/memberServe.vue#L542-L548`, `src/views/column/memberServe/memberServe.vue#L597-L620`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：serveList（内部 6 个接口：serveList / serveTypeList / serveDelete / serveOnline / getServiceWxCode / exportFormAnswer）与 serveType（内部 5 个接口）是按 currentView 条件挂载的子组件，其内部增删改、上线/下线、导出等交互细节未在本页入口切片内展开。（`src/views/column/memberServe/memberServe.vue#L112-L113`）
- **[conditional_shared_component]**（`refId=None`）：user-drawer（userCardInfo / getLatestUpdate）与 member-drawer（memberCardInfo / getLatestUpdate / memberFollowList / getSelfMemberPointList）为常驻抽屉组件，其内部详情加载与标签页切换逻辑未在本页切片内展开。（`src/views/column/memberServe/memberServe.vue#L261-L269`）
- **[other]**（`refId=None`）：xhy-answer 的 getList({ recordId }) 属于共享表单组件内部方法，契约记录其自身 apiCallCount 为 0，实际请求路径未在本页切片内展开。（`src/views/column/memberServe/memberServe.vue#L727-L729`）
- **[runtime_dependent]**（`refId=None`）：首屏视图还依赖 localStorage 'serveType' 的历史残留值（getCurrentView 读到后会立即 removeItem），该键由 serveList / serveType 子组件的写入时机不在本页切片内，同一 URL 第二次进入通常回落 consult。（`src/views/column/memberServe/memberServe.vue#L449-L462`）
