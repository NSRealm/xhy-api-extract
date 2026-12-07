# `/org/offerVoteResult` — 机构管理 > 任职投票结果

- **`pageId`**：`org__offerVoteResult` · **菜单域**：`org` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/activity/resolve/voteMatters.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L999-L1009`

## 一、页面概览

「任职投票结果」页（/org/offerVoteResult）位于「机构管理 -> 任职投票结果」，复用议事表决事项页 src/views/activity/resolve/voteMatters.vue，并以路由 meta.readonly=true 进入只读形态：创建表决、导入、批量删除、编辑、选择列与拖拽排序入口全部不渲染。左侧菜单显隐由后端 res.path 匹配动态重算，但路由不因此拦截 URL 直达，缺登录态才被重定向到 /login。首屏 created 读取 query 的 id/matterName，id 非空时才先后发起 GET /admin/vote/list（表决事项分页）与 GET /admin/chamberConfig/globalConfig（决定是否显示「答卷」）；只读态下仍可导出表决结果（GET /admin/vote/exportList）、查看表决统计（push /activitySet/resolveRes）与答卷（配置 showVoteAnswer 为真时 push /activitySet/resolveResList），返回走上层 mixin 的 $closeTagView + router.go(-1)。

## 二、四层权限与入口约束

- **访问入口**：由「任职投票评选」页（/org/offerVoteList）行内「表决结果」按钮 push 进入并携带 id、matterName；登录状态下也可直接通过 URL /org/offerVoteResult 访问（组件还与 /activitySet/voteMatters 表决事项页共用同一份 voteMatters.vue）。
- **URL 参数**：id=表决分组 ID（created 内 let {id, matterName} = this.$route.query，写入 this.voteGroupId 并作为列表 groupId 过滤条件）；matterName=分组名称（写入 this.voteGroupName，显示在页头 {{voteGroupName}} 位置）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/org/offerVoteResult`） · 静态隐藏：`True`
- 路由静态声明 meta.title「任职投票结果」与 meta.hidden: true，但没有配置 meta.adminPerm，也不在 permission.js 硬编码隐藏名单内
- 运行时由 permission.js 第 42–44 行按后端返回的 res.path 重算 child.meta.hidden：后端返回该菜单路径时左侧菜单显示，未返回时隐藏；该重算只作用于左侧导航显隐，不影响动态路由注册

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 permission.js 的 whiteList（/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）内，且 requiresLogin 为 true：缺少 shId、adminId 或 Authorization 时 beforeEach 直接 next({path: '/login'})
- 登录后 loadChamberRoutes 全量 addRoutes 注册异步路由，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截，本路由无 adminPerm、无 proRouter 物理裁剪，因此 beforeEach 不按 res.path 拦截 URL 直达
- 本路由 meta.readonly=true 只用于页内只读形态（created 内 this.readonly = Boolean(this.$route.meta && this.$route.meta.readonly)），不从 URL 读取 readonly 参数，手改 query 无法解除只读

### 2.3 页内控件门控（`uiElementGuards`）
- 只读态判定：this.readonly = Boolean(this.$route.meta && this.$route.meta.readonly)，本路由为 true，因此「创建表决」（v-if="!readonly"）、「导入表决事项」（v-if="!readonly"）、批量删除包裹层（v-if="!readonly"）、选择列与拖拽列（v-if="!readonly"）、「编辑」（v-if="!readonly"）均不渲染
- 「答卷」按钮仅在 openShowNote 为 true 时渲染（v-if="openShowNote"），openShowNote 取 globalConfig 返回的 res?.data?.showVoteAnswer || false
- 序号列：非只读时渲染 sort-order-update（可拖动排序），只读时降级为静态 {{ scope.$index + 1 }}
- 最终结果列按 row.status 分支渲染：row.status === 0 || row.status === 1 →「待定」（橙色）；row.status === -1 →「未通过」（红色）；row.status === 2 →「已通过」（绿色）
- 「更多操作」下拉中仅「导入表决事项」带 v-if="!readonly"，「导出表决结果」无守卫，只读态仍可用
- 搜索框 @input 触发 debounce 后的 search（重置 page=1），状态下拉 @change 触发 handleStatusChange（同样重置 page=1）；分页器 @size-change / @current-change 也走 getList

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：8 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 8 条 xhy-api 后端接口契约（/admin/vote/batchDelete、/admin/vote/move、/admin/chamberConfig/globalConfig、/admin/vote/list、/admin/vote/{id}/delete、/admin/vote/{id}/online、/admin/vote/genQrCode、/admin/vote/exportList），全部受 org.springframework.security.web.authentication.AuthenticationFilter 与 com.shy.common.auth.filter.TokenAuthenticationManager 的 Bearer Token 校验保护；全局 Axios 封装自动注入 shId / branchId 并附加 MD5 sign/signTimeStamp 与 X-CONSOLE-VERSION 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（但 !id 时后续请求整段跳过） → created 内先设置 this.needSetDataKeyMixin = ['page', 'size']（供分页状态缓存），再从 this.$route.query 解构 {id, matterName} 写入 this.voteGroupId / this.voteGroupName，并用 Boolean(this.$route.meta && this.$route.meta.readonly) 计算 this.readonly（本路由为 true）；随后 if (!id) return，id 为空时直接结束 created，不发起任何请求。；结果：页头显示 voteGroupName，后续列表请求以 voteGroupId 作为 groupId 过滤；id 缺失时页面停留空列表且不请求接口。 （证据：`src/views/activity/resolve/voteMatters.vue#L162-L172`, `src/router/index.js#L999-L1009`）
2. **[created]** 条件：仅在 this.$route.query.id 非空时（if(!id) return 之后） → created 内依次调用 this.getList() 与 this.getOpenShowNote()，两者都未被 await，按源码顺序同步发起、无 await 阻塞、异步并发完成。getList 组装 {page, size, shId, keyword: this.title, groupId: this.voteGroupId, status: this.status} 调 getResolveList；getOpenShowNote 以 {shId: this.$getShId()} 调 globalConfig。（覆盖 `callId`: org__offerVoteResult__c004__getResolveList, org__offerVoteResult__c003__globalConfig）；结果：getList 在 res.errno !== 0 时 $message.warning(res.errmsg) 并 return，成功则回填 this.list / this.total 并通过 tableScrollMixin 恢复滚动位置；getOpenShowNote 用 res?.data?.showVoteAnswer || false 决定「答卷」按钮是否出现。 （证据：`src/views/activity/resolve/voteMatters.vue#L169-L171`, `src/views/activity/resolve/voteMatters.vue#L250-L267`, `src/views/activity/resolve/voteMatters.vue#L238-L242`）
3. **[mixin_hook]** 条件：无条件 → tableMixins 的 mounted 钩子（先于组件自身 mounted 执行）把 'scrollTopMixin' push 进 this.needSetDataKeyMixin（组件 created 已置为 ['page','size']），供 pageStateMixin 缓存列表滚动位置。；结果：列表滚动位置参与页面状态缓存，getList 成功后 tableScrollMixin 依据 this.scrollTopMixin 还原滚动位置。 （证据：`src/common/mixins/tableMixins.js#L17-L21`, `src/views/activity/resolve/voteMatters.vue#L163`）
4. **[mounted]** 条件：无条件（initializeSortable 部分受 !this.readonly 限制） → 重写 window.onresize 指向 changeTableHeight，立即执行一次 changeTableHeight（用 document.documentElement.clientHeight 减 topbox 的 rect.bottom 再减 100 得到 tableHeight），调用 this.listenerScrollMixin({tableRef: this.$refs.Table}) 绑定滚动监听（listenerScrollMixin 内优先取 tableRef?.bodyWrapper，取不到时退回 document.getElementById('app')）；最后 if (!this.readonly) this.initializeSortable()，即只读态不执行 initDraggableUtil({context: this, apiMethod: voteUpdateSortSameGroup})，拖拽手柄与序号拖拽组件也因 v-if="!readonly" 不渲染。；结果：表格高度自适应、滚动位置可被记录；本路由 readonly=true，拖拽排序链路整体不激活（仅在非只读复用场景下才注入 voteUpdateSortSameGroup 作为拖拽落库接口）。 （证据：`src/views/activity/resolve/voteMatters.vue#L173-L179`, `src/views/activity/resolve/voteMatters.vue#L182-L187`, `src/views/activity/resolve/voteMatters.vue#L44-L51`, `src/common/mixins/tableMixins.js#L33-L46`）

## 四、用户核心交互流

### 按表决状态筛选列表（`flow_status_filter`）
- **触发入口**：`状态` / `@change="handleStatusChange"`（`src/views/activity/resolve/voteMatters.vue#L8-L14`）
- **前置条件**：下拉含「全部」''、「待表决」0、「表决中」1、「已通过」2、「未通过」-1（el-option :value 为数字）；下拉无 readonly 守卫，只读态同样可筛选
  1. 条件：无条件 → handleStatusChange 先把 this.page 置 1，再调用 this.getList()，以 {page, size, shId, keyword: this.title, groupId: this.voteGroupId, status: this.status} 重新请求 getResolveList。（`callId`: org__offerVoteResult__c004__getResolveList） → 结果：列表按 status 过滤并回到第 1 页；errno !== 0 时仅提示 errmsg，不覆盖现有列表。 （`src/views/activity/resolve/voteMatters.vue#L369-L372`, `src/views/activity/resolve/voteMatters.vue#L250-L267`）

### 按表决事项标题搜索（`flow_keyword_search`）
- **触发入口**：`搜索表决事项` / `@input="search"（search = debounce(function(){ page = 1; getList() })）`（`src/views/activity/resolve/voteMatters.vue#L17-L18`）
- **前置条件**：输入框 clearable，清空同样触发 @input 走到 search；防抖包裹，连续输入时只有最后一次生效
  1. 条件：仅在防抖窗口结束后 → search 把 this.page 置 1，再调用 this.getList()，keyword 取 this.title 传入 getResolveList。（`callId`: org__offerVoteResult__c004__getResolveList） → 结果：列表按关键字过滤回到第 1 页。 （`src/views/activity/resolve/voteMatters.vue#L244-L247`, `src/views/activity/resolve/voteMatters.vue#L250-L258`）

### 翻页 / 切换每页条数（`flow_pagination`）
- **触发入口**：`分页器（total, sizes, prev, pager, next）` / `@size-change="handleSizeChange" @current-change="handleCurrentChange"`（`src/views/activity/resolve/voteMatters.vue#L93-L97`）
- **前置条件**：每页条数选项来自 pageSizeArrayMixin（全局 mixin 提供）
  1. 条件：仅在每页条数变化时 → handleSizeChange 把 this.page 置 1 后调用 getList()。（`callId`: org__offerVoteResult__c004__getResolveList） → 结果：按新 size 从第 1 页拉取。 （`src/views/activity/resolve/voteMatters.vue#L269-L272`）
  2. 条件：仅在页码变化时 → handleCurrentChange 直接调用 getList()（page 已由 :current-page.sync 更新）。（`callId`: org__offerVoteResult__c004__getResolveList） → 结果：按新页码拉取并还原滚动位置。 （`src/views/activity/resolve/voteMatters.vue#L274-L276`, `src/views/activity/resolve/voteMatters.vue#L260-L266`）

### 导出表决结果（`flow_export_results`）
- **触发入口**：`更多操作 → 导出表决结果` / `@command="handleCommand"（case 'export' → handleExport()）`（`src/views/activity/resolve/voteMatters.vue#L21-L29`）
- **前置条件**：「导出表决结果」下拉项无 v-if 守卫，只读态同样可用；handleCommand 用 switch(command) 分流：'import' → handleImport()，'export' → handleExport()
  1. 条件：无条件 → handleCommand 命中 'export' 分支调用 handleExport：以 {keyword: this.title, groupId: this.voteGroupId, status: this.status}（不显式传 shId，由全局 Axios 注入）调用 exportVoteResults（GET /admin/vote/exportList），拿到返回的下载地址后执行 if (res) window.location.href = res。（`callId`: org__offerVoteResult__c008__exportVoteResults） → 结果：浏览器跳转导出地址下载当前筛选条件下的表决结果；接口异常时 resFn 先 $message.warning(errmsg) 并 reject，catch 内再 console.error 并 $message.error('导出失败')，不发生跳转（用户会先后看到 resFn 的 warning 与「导出失败」两条提示）。 （`src/views/activity/resolve/voteMatters.vue#L374-L383`, `src/views/activity/resolve/voteMatters.vue#L390-L403`, `src/api/resolve.js#L220-L222`）

### 导入表决事项（挂载 member-import）（`flow_import_matters`）
- **触发入口**：`更多操作 → 导入表决事项` / `@command="handleCommand"（case 'import' → handleImport() → this.$refs['vote-import'].clickImport()）`（`src/views/activity/resolve/voteMatters.vue#L26`）
- **前置条件**：该下拉项带 v-if="!readonly"，本路由 meta.readonly=true 故不渲染，仅在非只读复用场景下可用；member-import 以 importType="voteMatter"、:voteMatterId="voteGroupId" 挂载在页面底部
  1. 条件：仅在 !readonly 且命中 'import' 命令时 → handleImport 调用 this.$refs['vote-import'].clickImport() 打开 member-import 导入弹窗，导入接口与模板下载等 12 个内部调用由该共享组件自行发起；导入成功后组件 $emit('importSuccess')，页面通过 @importSuccess="getList" 刷新表决事项列表。 → 结果：弹出导入对话框并可在成功后自动刷新列表；本路由只读态下该入口不可达。 （`src/views/activity/resolve/voteMatters.vue#L99-L104`, `src/views/activity/resolve/voteMatters.vue#L385-L388`, `src/components/memberImport/memberImport.vue#L759-L762`）

### 批量删除表决事项（`flow_batch_delete`）
- **触发入口**：`批量删除` / `span @click="batchDelete"（外层 #batch 插槽 v-if="!readonly"）`（`src/views/activity/resolve/voteMatters.vue#L37-L41`）
- **前置条件**：!readonly，本路由只读态下批量删除与选择列（reserve-selection type="selection"）都不渲染；this.selectedRowList 非空（否则 $message.warning('请选择要删除的记录') 并 return）；$confirm 二次确认（确认文案「确认删除选中的记录?」），取消时 catch 内 e === 'cancel' 静默返回
  1. 条件：仅在已勾选行且用户确认后 → await batchDeleteVote({ids: this.selectedRowList.map(row => row.id).join(',')})（POST /admin/vote/batchDelete），成功后提示「删除成功」，调用 this.$refs.Table?.clearSelection() 清空勾选、this.selectedRowList = []，再 await this.getList() 刷新列表（getList 非 async 且不返回请求 Promise，该 await 立即通过，列表刷新并不被等待）。（`callId`: org__offerVoteResult__c001__batchDeleteVote） → 结果：选中的表决事项被删除，列表与总数刷新；非取消类异常由 resFn 先 $message.warning(errmsg) 并 reject，catch 内再 console.error，成功提示与列表刷新不执行。 （`src/views/activity/resolve/voteMatters.vue#L196-L217`, `src/api/resolve.js#L216-L218`）

### 拖动调整表决事项顺序（`flow_sort_order`）
- **触发入口**：`序号列拖拽手柄` / `sort-order-update @updateSortOrderRequest="e => updateSortOrderRequest(scope.row, e)"（配套 DraggedSvg 拖拽图标列）`（`src/views/activity/resolve/voteMatters.vue#L44-L48`）
- **前置条件**：!readonly：本路由 meta.readonly=true，DraggedSvg 图标列与 sort-order-update 均不渲染，序号退化为静态数字；mounted 已执行 initializeSortable（initDraggableUtil 以 voteUpdateSortSameGroup 作为 apiMethod），本路由不执行
  1. 条件：仅在非只读复用场景下，拖拽组件抛出 updateSortOrderRequest 时 → updateSortOrderRequest(row, that) 以 {shId: this.$getShId(), sortOrder: that.updateSortOrderObj.orderSort, id: row.id, title: row.title} 调用 voteUpdateSortSameGroup（POST /admin/vote/move），并按 this.$message[res.errno === 0 ? 'success' : 'warning'](res.errmsg) 提示；errno === 0 时清空 that.updateSortOrderObj.id 并 this.getList() 刷新。（`callId`: org__offerVoteResult__c002__voteUpdateSortSameGroup） → 结果：同一分组内的表决事项排序落库并重新拉取列表；失败时按 errmsg 提示且不刷新。 （`src/views/activity/resolve/voteMatters.vue#L219-L231`, `src/views/activity/resolve/voteMatters.vue#L182-L187`, `src/api/resolve.js#L17-L19`）

### 创建 / 编辑表决事项（跳转 /notice/msgSend）（`flow_create_or_edit_matter`）
- **触发入口**：`创建表决 / 编辑` / `@click="add()" 与 @click.stop="update(row , 10)"（两者均带 v-if="!readonly"）`（`src/views/activity/resolve/voteMatters.vue#L19`, `src/views/activity/resolve/voteMatters.vue#L83`）
- **前置条件**：!readonly：本路由只读态两个按钮均不渲染，仅在非只读复用场景可用
  1. 条件：仅在 !readonly 且点击「创建表决」时 → add() 执行 this.$router.push({ path: '/notice/msgSend', query: { msgType: 51, sendState: 10, voteGroupId: this.voteGroupId } })，进入消息发送页创建表决事项。 → 结果：跳转到消息发送页新建一条 msgType=51 的表决事项，voteGroupId 固定为当前分组。 （`src/views/activity/resolve/voteMatters.vue#L329-L335`）
  2. 条件：仅在 !readonly 且点击某行「编辑」时 → update(row, 10) 执行 this.$router.push({ path: '/notice/msgSend', query: { msgType: 51, id: row.id, voteGroupId: this.voteGroupId, sendState: i } })，i 固定传 10 表示编辑态。 → 结果：跳转到消息发送页编辑该表决事项（sendState=10 为编辑态）。 （`src/views/activity/resolve/voteMatters.vue#L337-L343`）

### 查看某条表决的表决统计（`flow_go_resolve_res`）
- **触发入口**：`表决统计` / `@click.stop="goResolveRes(row)"`（`src/views/activity/resolve/voteMatters.vue#L85`）
- **前置条件**：按钮无 readonly/v-if 守卫，只读态可点击
  1. 条件：无条件 → this.$router.push({ path: '/activitySet/resolveRes', query: { id: row.id, title: row.title, status: row.status, deployStatus: row.deployStatus*1 } })。 → 结果：进入表决统计页（query 携带 id/title/status/deployStatus），由目标页展示该条表决的统计结果。 （`src/views/activity/resolve/voteMatters.vue#L279-L289`）

### 查看某条表决的答卷列表（`flow_go_resolve_res_list`）
- **触发入口**：`答卷` / `@click.stop="goResolveResList(row)"（v-if="openShowNote"）`（`src/views/activity/resolve/voteMatters.vue#L84`）
- **前置条件**：openShowNote 为 true，即 GET /admin/chamberConfig/globalConfig 返回的 showVoteAnswer 为真（res?.data?.showVoteAnswer || false）
  1. 条件：仅在 openShowNote 为 true 时按钮渲染并可点击 → this.$router.push({ path: '/activitySet/resolveResList', query: { id: row.id, title: row.title, status: row.status } })。 → 结果：进入答卷列表页查看该条表决的作答记录。 （`src/views/activity/resolve/voteMatters.vue#L291-L301`, `src/views/activity/resolve/voteMatters.vue#L238-L242`）

### 返 回上一页（`flow_return_back`）
- **触发入口**：`返 回` / `@click="returnBack()"`（`src/views/activity/resolve/voteMatters.vue#L31`）
- **前置条件**：按钮无守卫；本页未定义 returnBack，命中 src/common/mixin.js 的 mixin 方法
  1. 条件：无条件 → mixin 的 returnBack 先 this.$closeTagView() 关闭当前标签页，再 this.$router.go(-1) 回退上一页（从「任职投票评选」进入时即回到 /org/offerVoteList；直接打开本页 URL 时回到浏览器历史上一页）。 → 结果：当前标签页被关闭并回退到上一个路由，不额外拼装路由参数。 （`src/views/activity/resolve/voteMatters.vue#L31`, `src/common/mixin.js#L422-L426`）

### 表决维护（删除 / 上下线 / 二维码生成，模板未绑定）（`flow_unbound_vote_maint`）
- **触发入口**：`（页面无按钮：删除 / 上下线 / 刷新二维码）` / `del(row) / changeOnline(row) / getQrCode(item) 均无模板绑定`（`src/views/activity/resolve/voteMatters.vue#L86`, `src/views/activity/resolve/voteMatters.vue#L68-L79`）
- **前置条件**：模板中「删除」按钮（第 86 行）与「表决二维码」列（第 68–79 行）均被注释，changeOnline 未出现在模板任何位置，三个方法无 UI 入口
  1. 条件：仅在方法被直接调用时（模板未绑定、不可达） → del(row)：$confirm('确认要删除此表决吗？删除后不可恢复，请谨慎操作！') 确认后调用 resolveDelete(row.id)（POST /admin/vote/{id}/delete），errno === 0 时用 this.delUpdatePage({oldPage: this.page, data: this.list}) 计算回退页码并 getList() 刷新。（`callId`: org__offerVoteResult__c005__resolveDelete） → 结果：单条表决被删除并刷新列表；因模板无入口，本步骤不可达。 （`src/views/activity/resolve/voteMatters.vue#L303-L318`, `src/api/resolve.js#L45-L47`）
  2. 条件：仅在方法被直接调用时（模板未绑定、不可达） → changeOnline(row)：await $confirm('您确定要${row.online ? '下线' : '上线'}该表决吗？请谨慎操作！') 后调用 resolveOnline({online: !row.online}, row.id)（POST /admin/vote/{id}/online），按 errno 提示 errmsg，成功后 getList()。（`callId`: org__offerVoteResult__c006__resolveOnline） → 结果：切换表决上线状态并刷新列表；因模板无入口，本步骤不可达。 （`src/views/activity/resolve/voteMatters.vue#L320-L327`, `src/api/resolve.js#L120-L122`）
  3. 条件：仅在方法被直接调用时（二维码列已注释、不可达） → getQrCode(item)（debounce 1000ms）→ getListCode(item)：先提示「正在生成二维码，请勿频繁点击」，对 !voteId 的直接 resolve(null)，否则调用 getQrCode({id: voteId})（GET /admin/vote/genQrCode），errno === 0 时写 item.qrCode = res.data || ''；随后 setTimeout 3000ms 调 getList() 刷新。（`callId`: org__offerVoteResult__c007__getQrCode） → 结果：行数据写入二维码地址并 3 秒后刷新整表；因模板二维码列被注释，本步骤不可达。 （`src/views/activity/resolve/voteMatters.vue#L345-L367`, `src/api/resolve.js#L176-L178`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `org__offerVoteResult__c001__batchDeleteVote` | 批量删除 | `POST /admin/vote/batchDelete` | `d067eb372da771a70b474ae3d8076e7f92bb299b76f3408ca391563fca47dce5` | if (!this.selectedRowList.length) { return this.$message.warning('请选择要删除的记录'); } | `src/views/activity/resolve/voteMatters.vue#L208` |
| `org__offerVoteResult__c002__voteUpdateSortSameGroup` | updateSortOrderRequest | `POST /admin/vote/move` | `68e6aacd9ac347dbcff16906b74d28e4829c9005cccb2307508539d88661acc2` | - | `src/views/activity/resolve/voteMatters.vue#L220-L225` |
| `org__offerVoteResult__c003__globalConfig` | getOpenShowNote | `GET /admin/chamberConfig/globalConfig` | `c74ce41a7914b00ea3ed122f9cda336b7918befc211c639d58d2204ac9f20fd0` | - | `src/views/activity/resolve/voteMatters.vue#L239` |
| `org__offerVoteResult__c004__getResolveList` | 初始化/加载 | `GET /admin/vote/list` | `1857d9fea35489fce6f7e016858bbbb6b93f4e6a6da7a0939255adb53ba1b70a` | - | `src/views/activity/resolve/voteMatters.vue#L260` |
| `org__offerVoteResult__c005__resolveDelete` | del | `POST /admin/vote/{*}/delete` | `0d839576dd7c4d11afccc9a2f9bf6e377c727429bf7f8d9ce58105050830439d` | - | `src/views/activity/resolve/voteMatters.vue#L308` |
| `org__offerVoteResult__c006__resolveOnline` | changeOnline | `POST /admin/vote/{*}/online` | `746b6b25de97eb34eaaf02b5692800517fd263e035c92f6897b83ce0e64d6e2e` | - | `src/views/activity/resolve/voteMatters.vue#L323` |
| `org__offerVoteResult__c007__getQrCode` | getListCode | `GET /admin/vote/genQrCode` | `e96a3901a4130856f2b9472bba2008096279ddf95deaa523a19b22c8b4d74041` | - | `src/views/activity/resolve/voteMatters.vue#L351-L353` |
| `org__offerVoteResult__c008__exportVoteResults` | handleExport | `GET /admin/vote/exportList` | `3d7812a146ba236a3f23101585637e801150b0408e7a992cbfd54c1f9ee4b674` | - | `src/views/activity/resolve/voteMatters.vue#L392-L396` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `org__offerVoteResult__c003__globalConfig` | `data.showVoteAnswer` | `showVoteAnswer` | 是 | - | `src/views/activity/resolve/voteMatters.vue#L240` |
| `org__offerVoteResult__c004__getResolveList` | `data.list` | `list` | 是 | - | `src/views/activity/resolve/voteMatters.vue#L263` |
| `org__offerVoteResult__c004__getResolveList` | `data.total` | `total` | 是 | - | `src/views/activity/resolve/voteMatters.vue#L264` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
  - `comp__components__column__DraggedSvg`（`src/components/column/DraggedSvg.vue`，确定性：`conditional`）
  - `comp__components__util__sortOrderUpdate`（`src/components/util/sortOrderUpdate.vue`，确定性：`conditional`）
  - `comp__components__memberImport__memberImport`（`src/components/memberImport/memberImport.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `activitySet__resolveRes`（参数：id, title, status, deployStatus，`src/views/activity/resolve/voteMatters.vue#L280-L288`）
  - `push` → `activitySet__resolveResList`（参数：id, title, status，`src/views/activity/resolve/voteMatters.vue#L293-L300`）
  - `push` → `notice__msgSend`（参数：msgType, sendState, voteGroupId，`src/views/activity/resolve/voteMatters.vue#L331-L334`）
  - `push` → `notice__msgSend`（参数：msgType, id, voteGroupId, sendState，`src/views/activity/resolve/voteMatters.vue#L339-L342`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyTable__xhyTable`：页面主体表格使用共享组件 xhy-table（tagName xhy-table）：通过 #batch 插槽渲染批量删除、#column 插槽渲染列定义，监听 @select / @select-all 维护 this.selectedRowList（供批量删除取 ids），并通过 ref="Table" 调用 listenerScrollMixin 绑定滚动监听（内部取 tableRef?.bodyWrapper，取不到时退回 #app）、clearSelection 清空勾选。（`src/views/activity/resolve/voteMatters.vue#L35-L91`, `src/views/activity/resolve/voteMatters.vue#L189-L194`）
- **[shared_component_open]** `comp__components__column__DraggedSvg`：非只读时在表头插入 DraggedSvg（tagName DraggedSvg）拖拽图标列配合序号列拖动排序；本路由 readonly=true 故该列不渲染。（`src/views/activity/resolve/voteMatters.vue#L44`）
- **[shared_component_open]** `comp__components__util__sortOrderUpdate`：非只读时序号列渲染 sort-order-update（tagName sort-order-update，onlyStyle、:row 带 orderSort）承担拖动排序交互并抛出 updateSortOrderRequest；只读时降级为静态 {{ scope.$index + 1 }}。（`src/views/activity/resolve/voteMatters.vue#L45-L51`）
- **[shared_component_open]** `comp__components__memberImport__memberImport`：页面底部常驻挂载 member-import（tagName member-import，importType="voteMatter"、:voteMatterId="voteGroupId"）：仅由 handleImport 调用其 clickImport 打开导入弹窗，导入成功后 $emit('importSuccess') 触发页面 getList；其内部 12 个接口调用不在本页展开。（`src/views/activity/resolve/voteMatters.vue#L99-L104`）
- **[file_export]** `window.location.href（导出表决结果下载地址）`：handleExport 拿到 exportVoteResults 返回的地址后直接赋值 window.location.href，触发浏览器下载当前 keyword/groupId/status 筛选下的表决结果文件。（`src/views/activity/resolve/voteMatters.vue#L390-L403`）
- **[route_navigation]** `activitySet__resolveRes（/activitySet/resolveRes）`：「表决统计」经 goResolveRes push 到统计页，query 携带 id/title/status/deployStatus(row.deployStatus*1)。（`src/views/activity/resolve/voteMatters.vue#L279-L289`）
- **[route_navigation]** `activitySet__resolveResList（/activitySet/resolveResList）`：「答卷」（v-if="openShowNote"）经 goResolveResList push 到答卷列表页，query 携带 id/title/status。（`src/views/activity/resolve/voteMatters.vue#L291-L301`）
- **[route_navigation]** `notice__msgSend（/notice/msgSend）`：非只读时「创建表决」add() 与行内「编辑」update(row, 10) 均 push 到消息发送页：add 传 msgType=51、sendState=10、voteGroupId；update 额外传 id=row.id，sendState 为传入的 i（固定 10）。（`src/views/activity/resolve/voteMatters.vue#L329-L343`）
- **[timer_poll]** `setTimeout(() => this.getList(), 3000)`：getQrCode 链路在生成二维码后延时 3000ms 刷新列表；该入口所在的二维码列已被注释，实际不可触发。（`src/views/activity/resolve/voteMatters.vue#L361-L367`）

- **边界/异常**：URL 未携带 id（this.$route.query.id 为空） → created 内 if(!id) return，不发起 GET /admin/vote/list 与 GET /admin/chamberConfig/globalConfig，列表为空、openShowNote 保持 false（「答卷」不出现）。（`src/views/activity/resolve/voteMatters.vue#L164-L171`）
- **边界/异常**：本路由 meta.readonly=true（来自 src/router/index.js 的 readonly: true） → 页面进入只读形态：创建表决、导入表决事项、批量删除、选择列、拖拽列、「编辑」入口全部 v-if="!readonly" 不渲染；mounted 内 if (!this.readonly) 不成立，因此不调用 initializeSortable 初始化拖拽排序。（`src/router/index.js#L1004-L1008`, `src/views/activity/resolve/voteMatters.vue#L168`, `src/views/activity/resolve/voteMatters.vue#L178`）
- **边界/异常**：GET /admin/vote/list 返回 res.errno !== 0 → getList 内 $message.warning(res.errmsg) 后 return，this.list / this.total 保持上一次的数据，不做清空（getResolveList 是 http.get 而非 resFn，.then 无 catch：HTTP/网络层失败不会进入 errno 判断，全局拦截器先弹「后台不能连接，请检查网络或联系协会易系统管理员」再 reject，产生未捕获 rejection；401/556 则触发全局会话过期处理并跳 /login）。（`src/views/activity/resolve/voteMatters.vue#L260-L266`）
- **边界/异常**：globalConfig 未返回 showVoteAnswer 或该请求失败（then 内无 catch） → openShowNote 保持初始值 false，行内「答卷」按钮不渲染，只保留「表决统计」；该 .then 无 catch，请求层失败时同样产生未捕获 rejection（提示由全局拦截器给出）。（`src/views/activity/resolve/voteMatters.vue#L141`, `src/views/activity/resolve/voteMatters.vue#L238-L242`, `src/views/activity/resolve/voteMatters.vue#L84`）
- **边界/异常**：导出接口异常（exportVoteResults reject） → exportVoteResults 由 http.resFn 包装：业务失败或请求层异常时 resFn 先 $message.warning(errmsg) 并 reject，catch 内再 console.error(e) 并 $message.error('导出失败')，不执行 window.location.href 跳转。（`src/views/activity/resolve/voteMatters.vue#L399-L402`）
- **边界/异常**：批量删除时 this.selectedRowList.length 为 0 → $message.warning('请选择要删除的记录') 并 return，不弹二次确认、不发请求。（`src/views/activity/resolve/voteMatters.vue#L196-L199`）
- **边界/异常**：del(row)：模板第 86 行「删除」按钮已被注释，方法未绑定 → 单条删除（POST /admin/vote/{id}/delete）在当前模板下无入口、不可达，仅保留了 delUpdatePage 计算的页码回退逻辑。（`src/views/activity/resolve/voteMatters.vue#L86`, `src/views/activity/resolve/voteMatters.vue#L303-L318`）
- **边界/异常**：changeOnline(row)：模板中无任何绑定 → 上下线接口（POST /admin/vote/{id}/online）为未绑定的死代码，页面没有触发入口，当前路由下不可达。（`src/views/activity/resolve/voteMatters.vue#L320-L327`）
- **边界/异常**：getQrCode / getListCode：模板第 68–79 行「表决二维码」列整段被注释 → 二维码生成接口（GET /admin/vote/genQrCode）与其后 3 秒定时刷新为死代码，无入口、不可达；表格也不展示二维码列。（`src/views/activity/resolve/voteMatters.vue#L68-L79`, `src/views/activity/resolve/voteMatters.vue#L345-L367`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：「答卷」是否出现取决于后端全局配置 showVoteAnswer（res?.data?.showVoteAnswer || false），前端无法静态确定其取值；同一组件在非只读路由下还会渲染创建/编辑/导入/拖拽等写入口，本页（meta.readonly=true）的可见集合随该路由 meta 而变。（`src/views/activity/resolve/voteMatters.vue#L238-L242`, `src/router/index.js#L1004-L1008`）
- **[conditional_shared_component]**（`refId=None`）：member-import 组件内部承载 12 个接口调用（模板下载、预检、导入、结果回显等），本页只注册 clickImport 与 importSuccess；xhy-table 的高度自适应（height-offset）与空数据样式（xhy-show-empty-wrap）由组件内部实现；选择保留来自本页 el-table-column 的 reserve-selection，由内部 el-table 依据 row-key 处理，均未在本页展开。（`src/views/activity/resolve/voteMatters.vue#L99-L104`, `src/views/activity/resolve/voteMatters.vue#L35-L36`）
