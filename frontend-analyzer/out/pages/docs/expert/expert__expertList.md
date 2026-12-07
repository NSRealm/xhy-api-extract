# `/expert/expertList` — 专家管理 > 专家库

- **`pageId`**：`expert__expertList` · **菜单域**：`expert` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/expert/expertList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3294-L3302`

## 一、页面概览

「专家库」页（/expert/expertList）位于「专家管理 → 专家库」，是协会专家资源的列表与运营主入口：按专家类型 Tab 隔离列配置与搜索项，支持姓名/职称/从事专业关键字、专家分类多选与 more-search 高级检索、分页、序号列行内改排序、多选批量（删除、修改分类、生成专家编号）以及单条维护（查看、修改、离库、删除），「更多功能」下拉另提供导出专家（可只导出勾选行）、整理排序、批量生成证书（按服务端游标分批，不要求勾选）、导入专家与专家申请配置等入口，另有抽签与专家数据分析等共享组件/跨页能力。左侧菜单显隐由 permission.js 按后端返回的 res.path 动态重算（仅影响导航），路由本身需登录且不属于 whiteList，但登录后动态路由全量注册、beforeEach 不按后端菜单路径拦截 URL 直达，本路由也无 meta.adminPerm 级别限制。页面共发起 15 条 xhy-api 请求（/admin/expert/*、/admin/expertApplyType/list、/admin/classification/getList、/admin/expertExtract/*、/admin/cert/getDefaultCert），并挂载 more-search、xhy-table、field-table-column、custom-table-column、member-import、cert-template-set、member-analysis 等共享组件。跨页流转覆盖专家详情（查看/修改/添加 → /expert/expertEdit）、专家申请配置（/expert/expertApplyType）、专家字段（/form/fieldIntegration?tab=expert）、专家编号规则（/expert/expertNoRule）、专家分类（/expert/expertClass）、离库专家（/expert/expertDepartList）与导出任务列表（/dashboard/exportTaskList）。

## 二、四层权限与入口约束

- **访问入口**：已登录管理员通过左侧导航「专家管理 → 专家库」进入 `/expert/expertList`；也可在地址栏直接输入该 URL，或从专家详情页 `/expert/expertEdit` 返回。页面无 query / params 参数，但首次加载会从 localStorage 键 `expertListPage` 恢复上次离开前的分页/关键字查询与专家类型 Tab。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/expert/expertList`） · 静态隐藏：`False`
- 路由在 asyncRouterMap 中静态声明（meta.title='专家库'、meta.icon='sign'），未设置静态 hidden、未配置 meta.adminPerm；左侧导航显隐由 permission.js 的 getAddRoute 按后端返回的 res.path 重算：child.meta.hidden = child.meta.adminPerm ? getCurrentAdminLevel() < child.meta.adminPerm || !!child.meta.hidden : !checkPathExistence(role, route[i].path, path)，后端返回 /expert/expertList 时显示、未返回时隐藏（仅影响左侧菜单展示）
- 本路由未命中 permission.js 的硬编码隐藏名单（hardcodedHiddenOverrides 为空），也没有页内静态隐藏覆盖

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由 requiresLogin=true，不在 permission.js 的 whiteList 数组中（该数组仅含 /printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList 五个路径）；未登录或缺少 shId / adminId / Authorization 时，beforeEach 重定向到 /login
- 登录后动态路由全量 addRoutes 注册；beforeEach 只在 to.matched 中存在 meta.adminPerm 且当前管理员级别低于该值时拦截（重定向 /dashboard/home）。本路由无 meta.adminPerm，也不做 proRouter 物理裁剪，因此不按后端菜单路径拦截 URL 直达

### 2.3 页内控件门控（`uiElementGuards`）
- computed canEditExpert 取 `this.$perm('expertList.edit')`（getPerm 判断 Vuex chamberInfo.buttonPermission 是否含该按钮码）；无此权限时「专家分类」「添加」「抽签」按钮、「更多功能」中 7 个带 `v-if="canEditExpert"` 的编辑类菜单项（专家申请配置、专家字段、导入专家、整理排序、批量生成证书、专家编号规则、离库专家）、表格批量操作条（删除/修改分类/生成专家编号）以及行操作「修改 / 离库 / 删除」、序号列可编辑入口全部不渲染
- 「更多功能」下拉实际只有 9 项（command 依次为 7/8/9/10/3/4/6/11/12）；批量「删除」「修改分类」「生成专家编号」（command 1/2/5）不在该下拉内，只由表格 #batch 批量操作条上的三个 span 触发：`@click="changeBatchOperation(1)"`（删除）、`@click="changeBatchOperation(2)"`（修改分类）、`@click="changeBatchOperation(5)"`（生成专家编号）
- 「更多功能 → 专家字段」除 `v-if="canEditExpert"` 外还叠加 `v-permission="3"`：指令按 getCurrentAdminLevel() >= 3 判断（adminShId=0 的销售账号按 3 级计，技术支持为 4），级别不足时直接从 DOM 移除该菜单项
- 「更多功能 → 导出专家」「专家数据分析」两项没有 v-if / v-permission，且 command 10 / 12 不在 changeBatchOperation 的 editCommands = [1, 2, 3, 4, 5, 6, 7, 8, 9, 11] 内，因此不要求专家编辑权限
- 专家类型 Tab 容器 `v-if="showTypeTabs"`，computed showTypeTabs = expertTypeTabs.length > 1；协会只配默认类型（或类型接口失败）时整条 Tab 栏不出现，列表按默认类型 '0' 查询
- 序号列单元格三态：`v-if="canEditExpert && updateSortOrderObj.id === scope.row.id"` 显示 el-input 行内编辑；`v-else-if="canEditExpert"` 显示可点击排序号与 tooltip「点击修改排序号」；`v-else` 显示纯文本 span
- 操作列宽 `:width="canEditExpert ? '190px' : '80px'"`；动态列用 `<template v-for="column in tableColumn">` 包 `<el-table-column v-if="column.show">`，其中 username / mobile 列强制 fixed=left，列宽取 `${column.width}px`
- 抽签弹窗：「选择抽签事项」下拉 `:disabled="isCreatingNew"`；「新建抽签事项」区块、事项标题 textarea 与「抽签人数」el-input-number（`:min="1" :max="999" :precision="0"`）均 `v-if="isCreatingNew"`，切换按钮文案为 `{{ !isCreatingNew ? '新建抽签' : '选择事项' }}`
- 表格批量条分两层控制：#batch 插槽内的操作 div 由 `v-if="canEditExpert"` 控制（「删除 / 修改分类 / 生成专家编号」三个 span）；外层由共享组件 xhy-table 的 `v-if="showBatch"` 控制（showBatch = selectedRows.length && $slots.batch && $slots.batch.length），未勾选任何行时整个批量条（含「已选N项」文案与三个 span）都不渲染。表头列配置组件 custom-table-column 始终渲染，其 `:subject-id="activeSubjectId"` 决定列视图按哪个专家类型（String(activeActorTypeId)）读写

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：15 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 15 条接口调用全部命中 xhy-api 后端路由契约，鉴权级别为 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager，即全部接口均需携带 Bearer Token（请求拦截器在顶层窗口用 getAuthorization() 注入 Authorization: Bearer …，consoleH5 iframe 场景从 localStorage.minaConsoleForConsoleAuthorization 取）；全局 Axios 还会调用 handleCommonParams 自动补 shId / branchId、用 genSignStr + md5 计算 sign / signTimeStamp 请求头并附加 X-CONSOLE-VERSION。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 执行 `await this.getExpertTypeTabs()`：调用 `expertApplyTypeList({ shId: this.$getShId() })` 拉取专家类型清单，成功时按 sortOrder 升序写入 expertTypeTabs；随后读取 localStorage.expertListPage 的 typeKey（getCachedTypeKey，只读不清理），若该类型仍存在于最新清单则把 activeTypeKey 恢复为它，否则保持默认 '0'，并同步 lastTypeKey。（覆盖 `callId`: expert__expertList__c002__expertApplyTypeList）；结果：确定 showTypeTabs（expertTypeTabs.length > 1）是否出现类型 Tab，并确定后续列表查询、列配置与抽签所用的 actorTypeId / activeSubjectId。 （证据：`src/views/expert/expertList.vue#L326-L331`, `src/views/expert/expertList.vue#L420-L442`, `src/views/expert/expertList.vue#L563-L567`）
2. **[created]** 条件：无条件 → 在类型清单返回后按源码顺序调用 `this.getList()`（未 await）：先 `buildSearchParams()` 经 `getQueryCache()` 读取 localStorage.expertListPage 中的上次 query 并立即 removeItem 清除缓存，再拼装 `{ ...query, shId: this.$getShId(), actorTypeId: this.activeActorTypeId, ...this.moreSearchParams }`（`if (!params.keyword) delete params.keyword;`、`if (this.searchExpertTagIds && this.searchExpertTagIds.length > 0) params.tagIds = this.searchExpertTagIds;`），随后同步发出 `expertList(params)` 请求；该请求与下一步无 await 阻塞、异步并发完成。（覆盖 `callId`: expert__expertList__c001__expertList）；结果：`if (res.errno !== 0)` 时只 warning errmsg 且不落表（tableLoading 停在 true）；成功时写入 list / total、tableLoading 置 false，表格按 tableColumn 渲染动态列并由 field-table-column 逐格输出字段值。 （证据：`src/views/expert/expertList.vue#L326-L331`, `src/views/expert/expertList.vue#L385-L402`, `src/views/expert/expertList.vue#L404-L414`, `src/views/expert/expertList.vue#L555-L561`）
3. **[created]** 条件：无条件 → 调用 `await this.getExpertTagList()`：以 `{ shId, type: 1, page: 1, size: 10000 }` 请求 `classificationList`，取 `res?.data?.list` 写入 expertTagList，并返回 `{ label: item.tagName, value: item.id }` 数组供 more-search 的 requestListMap.classificationIdList 复用。（覆盖 `callId`: expert__expertList__c006__classificationList）；结果：填充顶部专家分类多选下拉与批量修改分类弹窗的分类选项；`res.errno !== 0` 时 warning 并返回空数组，页面其余部分照常加载。 （证据：`src/views/expert/expertList.vue#L326-L331`, `src/views/expert/expertList.vue#L708-L726`, `src/views/expert/expertList.vue#L310-L312`）

## 四、用户核心交互流

### 切换专家类型 Tab 并按新类型重查列表（`flow_switch_expert_type_tab`）
- **触发入口**：`专家类型 Tab（如「专家」「青年专家」等 typeName）` / `@tab-click="handleTypeTabChange"`（`src/views/expert/expertList.vue#L4-L7`）
- **前置条件**：showTypeTabs 为真（expertTypeTabs.length > 1），仅当协会配置了额外专家类型时 Tab 容器才渲染；v-model 已把 activeTypeKey 同步为被点 Tab 的 String(actorTypeId)
  1. 条件：仅在点击的是当前生效 Tab（this.lastTypeKey === this.activeTypeKey）时 → 直接 return，不做任何清空与请求（Element tab-click 点在当前 Tab 上也会触发，用 lastTypeKey 挡掉重复触发）。 → 结果：不会白清一次搜索条件、也不会重复请求列表。 （`src/views/expert/expertList.vue#L449-L451`）
  2. 条件：仅在 this.lastTypeKey !== this.activeTypeKey 成立时 → 更新 lastTypeKey = activeTypeKey，重置 query.page = 1、query.keyword = ''、searchExpertTagIds = []、moreSearchParams = {}，用 `this.searchFields.splice(0, this.searchFields.length)` 清空 more-search 面板（与组件共用同一数组引用），清空 updateSortOrderObj.id，调用 removeSelection()（`$refs.Table?.clearSelection()` + selectedRows = []），最后 getList() 按新类型重查。（`callId`: expert__expertList__c001__expertList） → 结果：列表按 activeActorTypeId 重新查询；列配置 subject-id 变为 String(activeActorTypeId)，动态列与列视图随类型切换重建，勾选状态清空。 （`src/views/expert/expertList.vue#L449-L461`, `src/views/expert/expertList.vue#L345-L356`, `src/views/expert/expertList.vue#L99-L107`, `src/views/expert/expertList.vue#L861-L864`）

### 关键字、专家分类、更多搜索与分页检索（`flow_search_filter_and_paging`）
- **触发入口**：`搜索框（占位「姓名、职称、从事专业搜索」）/ 专家分类多选 / more-search 更多搜索 / 分页器` / `@input="_search"、@change="_search"、@clear/@keyup.enter.native/@click="requestListBySearch"、@requestListBySearch="requestListBySearch"、@size-change="_search"、@current-change="getList"`（`src/views/expert/expertList.vue#L12-L32`, `src/views/expert/expertList.vue#L118-L122`）
- **前置条件**：专家分类选项来自 lifecycleInit 第 3 步的 expertTagList；more-search 组件通过 :searchFields 与 :fieldIds="tableColumn" 复用本页列配置
  1. 条件：无条件（关键字输入/清空/回车、专家分类变更、搜索按钮、more-search 搜索按钮任一触发） → 关键字与分类直接走 `_search()`（`this.query.page = 1` 后 getList()）；搜索按钮与 more-search 的 requestListBySearch 事件走 `requestListBySearch(type)`：先用 `this.$refs.moreSearch?.getRequestMoreParams(this.searchFields || [])` 取 searchCondition 与高级搜索参数写入 moreSearchParams，`if (type === 'created') return this.getList()`，否则再 `_search()`，即同步更多搜索条件后再重查第 1 页。（`callId`: expert__expertList__c001__expertList） → 结果：moreSearchParams / keyword / tagIds 进入列表请求参数，列表与「专家数：{{ total }}」按检索结果刷新；清空关键字时 `delete params.keyword`，分类为空时不传 tagIds。 （`src/views/expert/expertList.vue#L12-L32`, `src/views/expert/expertList.vue#L503-L519`, `src/views/expert/expertList.vue#L385-L402`）
  2. 条件：无条件（分页页码或每页条数变化） → 分页器 `@size-change="_search"` 先回第 1 页再 getList()；`@current-change="getList"` 直接按新页码 getList()；`@keyup.enter.native` 在搜索框回车时走 requestListBySearch。（`callId`: expert__expertList__c001__expertList） → 结果：query.page / query.size 同步到分页器（`:current-page.sync`、`:page-size.sync`，page-sizes 取 pageSizeArrayMixin = [10, 20, 50, 100]）并驱动列表重新请求。 （`src/views/expert/expertList.vue#L118-L122`, `src/common/mixins/commonMixins.js#L9`）

### 调整表格列配置（显示列、顺序、宽度、排序）（`flow_column_config`）
- **触发入口**：`操作列表头的列配置入口（custom-table-column）` / `@updateTableColumns="updateTableColumns"`（`src/views/expert/expertList.vue#L99-L107`）
- **前置条件**：custom-table-column 以 list-type=4、sub-type=1、:subject-id="activeSubjectId" 挂载，列视图按当前专家类型隔离；组件内部通过 getListColumns / updateListColumns 读写列视图（接口归属共享组件）
  1. 条件：无条件（组件回传新列配置时） → updateTableColumns(newTableColumns) 先深拷贝新配置，把 this.tableColumn 置空，`this.$nextTick` 后按 `if (item.sortable) item.sortable = "custom"` 映射并重新赋值，触发 `<template v-for="column in tableColumn">` 重建动态列；本页 xhy-table 未绑定 @sort-change、buildSearchParams 也不含排序字段，"custom" 只让表头出现排序图标，点击列头不会触发查询或后端排序。 → 结果：列顺序/显隐/宽度即时生效、动态列 sortable 被改写为 "custom"，每格仍由 field-table-column 渲染；username / mobile 列保持 fixed=left，序号列与操作列不受影响。 （`src/views/expert/expertList.vue#L88-L98`, `src/views/expert/expertList.vue#L375-L384`, `src/views/expert/expertList.vue#L104-L105`, `src/views/expert/expertList.vue#L57-L58`, `src/views/expert/expertList.vue#L385-L402`）

### 查看专家详情（只读）（`flow_view_expert`）
- **触发入口**：`行操作「查看」` / `@click="employeeView(scope.row)"`（`src/views/expert/expertList.vue#L108-L109`）
- **前置条件**：`if (!row.id || !row.userId) return;`：行 id 与 userId 任一缺失则不跳转
  1. 条件：无条件 → 先 `cacheOrClearCache({ query: this.query })` 把当前 query 与 activeTypeKey 写入 localStorage.expertListPage，再 `$router.push({ path: '/expert/expertEdit', query: { id: row.id, userId: row.userId, readonly: '1' } })`。 → 结果：进入专家详情只读页；返回时列表按缓存恢复分页/关键字与专家类型 Tab。 （`src/views/expert/expertList.vue#L521-L532`, `src/views/expert/expertList.vue#L546-L553`）

### 修改专家信息（`flow_edit_expert`）
- **触发入口**：`行操作「修改」` / `@click="employeeEdit(scope.row)"`（`src/views/expert/expertList.vue#L110`）
- **前置条件**：canEditExpert 为真（行操作「修改」外层 `v-if="canEditExpert"`）；`if (!row.id || !row.userId) return;`
  1. 条件：无条件 → 先写列表查询缓存（含 activeTypeKey），再 `$router.push({ path: '/expert/expertEdit', query: { id: row.id, userId: row.userId } })`（不带 readonly）。 → 结果：进入专家编辑页，保存后返回专家库时回到离开前的查询与类型。 （`src/views/expert/expertList.vue#L534-L544`, `src/views/expert/expertList.vue#L546-L553`）

### 新增专家（`flow_add_expert`）
- **触发入口**：`「添加」按钮` / `@click="addExpert"`（`src/views/expert/expertList.vue#L51`）
- **前置条件**：canEditExpert 为真（`v-if="canEditExpert"`）
  1. 条件：无条件 → addExpert() 执行 `$router.push({ path: '/expert/expertEdit' })`，不携带任何 query。 → 结果：进入专家新增表单页，专家类型由目标页自行选择/默认。 （`src/views/expert/expertList.vue#L593-L597`）

### 进入专家分类设置（`flow_go_expert_class`）
- **触发入口**：`「专家分类」文字按钮` / `@click.stop="goExpertTag"`（`src/views/expert/expertList.vue#L21`）
- **前置条件**：canEditExpert 为真（`v-if="canEditExpert"`）
  1. 条件：无条件 → goExpertTag() 执行 `$router.push({ path: '/expert/expertClass' })`。 → 结果：跳转专家分类维护页；返回后重新进入本页会重新拉取 classificationList 分类选项。 （`src/views/expert/expertList.vue#L700-L705`）

### 进入专家申请配置（`flow_expert_apply_type_config`）
- **触发入口**：`「更多功能」→「专家申请配置」（command 7）` / `@command="changeBatchOperation" → case 7: this.setExpert()`（`src/views/expert/expertList.vue#L34-L49`, `src/views/expert/expertList.vue#L769-L771`）
- **前置条件**：菜单项 `v-if="canEditExpert"`；changeBatchOperation 中 editCommands = [1, 2, 3, 4, 5, 6, 7, 8, 9, 11] 包含 7；但菜单项本身受 `v-if="canEditExpert"` 控制，无权限时入口不渲染，editCommands 的 warning「暂无专家编辑权限」属正常 UI 不可达的防御性兜底
  1. 条件：无条件 → setExpert() 执行 `$router.push({ path: '/expert/expertApplyType' })`。 → 结果：跳转专家申请类型与申请页设置。 （`src/views/expert/expertList.vue#L586-L591`）

### 进入专家字段配置（`flow_expert_field_config`）
- **触发入口**：`「更多功能」→「专家字段」（command 8）` / `@command="changeBatchOperation" → case 8: this.toExpertField()`（`src/views/expert/expertList.vue#L40`, `src/views/expert/expertList.vue#L772-L774`）
- **前置条件**：菜单项同时受 `v-if="canEditExpert"` 与 `v-permission="3"` 控制，当前管理员级别需 >= 3
  1. 条件：无条件 → toExpertField() 执行 `$router.push({ path: '/form/fieldIntegration', query: { tab: 'expert' } })`。 → 结果：跳转字段集成页并定位到专家字段 Tab。 （`src/views/expert/expertList.vue#L624-L629`）

### 导入专家（Excel）（`flow_import_expert`）
- **触发入口**：`「更多功能」→「导入专家」（command 9）` / `@command="changeBatchOperation" → case 9: this.importExpert()`（`src/views/expert/expertList.vue#L41`, `src/views/expert/expertList.vue#L775-L777`）
- **前置条件**：菜单项 `v-if="canEditExpert"`，command 9 属于 editCommands
  1. 条件：无条件 → importExpert() 调用 `this.$refs['expert-import'].clickImport()`，打开共享组件 member-import 的导入弹窗；组件以 importType="expert"、`:actor-type-id="Number(activeTypeKey) || 0"`、`:actor-type-name="currentTypeName"` 初始化，模板下载/校验/上传等内部接口均由该组件发起。 → 结果：弹出导入弹窗（菜单项文案「导入专家」，组件内弹窗标题取自 importTypeMap.expert.tit =「专家导入」），按当前专家类型（currentTypeName 取当前 typeName，缺省「默认专家」）导入。 （`src/views/expert/expertList.vue#L136-L137`, `src/views/expert/expertList.vue#L636-L638`, `src/views/expert/expertList.vue#L357-L361`, `src/components/memberImport/memberImport.vue#L3-L4`, `src/components/memberImport/memberImport.vue#L717`）
  2. 条件：仅在 member-import 抛出 importSuccess 事件（导入完成）时 → importSuccess() 把 query.page 重置为 1 并调用 getList()。（`callId`: expert__expertList__c001__expertList） → 结果：回到第 1 页并刷新列表，展示刚导入的专家。 （`src/views/expert/expertList.vue#L136-L137`, `src/views/expert/expertList.vue#L696-L699`）

### 导出专家（带附件/不带附件）并跳转导出任务列表（`flow_export_expert`）
- **触发入口**：`「更多功能」→「导出专家」（command 10）` / `@command="changeBatchOperation" → case 10: this.showExportDialog()`（`src/views/expert/expertList.vue#L42`, `src/views/expert/expertList.vue#L778-L780`）
- **前置条件**：「导出专家」菜单项没有 v-if / v-permission，command 10 也不在 editCommands 内，故不要求编辑权限；确认框 distinguishCancelAndClose=true：确认=带附件导出、取消=不带附件导出、右上角关闭=不导出
  1. 条件：无条件 → showExportDialog() 弹出 `$confirm('请选择导出方式', '导出专家信息', { confirmButtonText: '带附件导出', cancelButtonText: '不带附件导出', distinguishCancelAndClose: true, type: 'info' })`：then → exportExpert(true)；catch 且 action === 'cancel' → exportExpert(false)；关闭（action='close'）则两者都不执行。 → 结果：由用户选择是否连同附件一起导出，或直接放弃导出。 （`src/views/expert/expertList.vue#L640-L654`）
  2. 条件：无条件（进入 exportExpert 后） → exportExpert(command) 先 `$loading({ lock: true, text: '正在导出，请稍后...' })`，再按当前筛选构造参数 `{ shId, needAttachments: command, actorTypeId: activeActorTypeId, ...moreSearchParams }`，`if (this.selectedIds.length > 0)` 追加 expertIds、`if (this.query.keyword)` 追加 keyword、`if (this.searchExpertTagIds && this.searchExpertTagIds.length > 0)` 追加 tagIds，随后调用 expertExport(params)。（`callId`: expert__expertList__c005__expertExport） → 结果：导出请求带上与列表一致的搜索条件、专家类型与勾选的专家 id，`finally` 中关闭全屏 loading。 （`src/views/expert/expertList.vue#L656-L694`）
  3. 条件：仅在 expertExport 返回 res.errno === 0 时 → `$router.push({ path: '/dashboard/exportTaskList' })` 跳转异步导出任务列表；errno !== 0 时只 warning errmsg 且不跳转。 → 结果：用户可在导出任务列表查看导出进度与下载生成的文件。 （`src/views/expert/expertList.vue#L686-L693`）

### 整理全部专家排序号（`flow_sort_all_experts`）
- **触发入口**：`「更多功能」→「整理排序」（command 3）` / `@command="changeBatchOperation" → case 3: this.updateAllExpertSort()`（`src/views/expert/expertList.vue#L43`, `src/views/expert/expertList.vue#L756-L759`）
- **前置条件**：菜单项 `v-if="canEditExpert"`，command 3 属于 editCommands；无需勾选记录（selectCount 校验只针对 command 1/2/5）
  1. 条件：无条件 → `await batchUpdateAllExpertSort({ shId: this.$getShId() })`；`if (res.errno === 0)` 时 `$message.success("操作成功！")` 并 getList()。（`callId`: expert__expertList__c010__batchUpdateAllExpertSort, expert__expertList__c001__expertList） → 结果：服务端按规则重排全部专家排序号，成功后列表刷新展示新序号；非 0 时静默不刷新（无错误提示分支）。 （`src/views/expert/expertList.vue#L865-L874`）

### 批量生成专家证书（连续分批直至完成）（`flow_batch_generate_cert`）
- **触发入口**：`「更多功能」→「批量生成证书」（command 4）` / `@command="changeBatchOperation" → case 4: this.batchGenerateExpertCert()`（`src/views/expert/expertList.vue#L44`, `src/views/expert/expertList.vue#L760-L762`）
- **前置条件**：菜单项 `v-if="canEditExpert"`，command 4 属于 editCommands；无需勾选记录，服务端按主体 id 游标分批推进
  1. 条件：无条件 → batchGenerateExpertCert() 先 `getTemplateCertSet({ shId: this.$getShId() })`，取 `res.data.defaultExpertCert` 判断是否已配置默认专家证书模板。（`callId`: expert__expertList__c007__getTemplateCertSet） → 结果：有默认模板进入第 2 步；没有默认模板进入第 3 步引导配置模板。 （`src/views/expert/expertList.vue#L794-L797`, `src/views/expert/expertList.vue#L823-L828`）
  2. 条件：仅在 res?.data?.defaultExpertCert 为真时 → `$confirm('确定批量生成专家证书！发证日期按证书模板默认值、发证当天依次取值。')` 确认后开启 `$loading({ lock: true, text: '证书批量生成中...' })`，调用 `runBatchCreateCert({ request: () => batchCreateExpertCert({ shId }), onProgress: s => loading.setText('证书批量生成中...已处理 ' + s.totalNum + ' 条') })`：while (hasMore && times < 50) 连续请求同一接口；成功后 `$message.success(batchCertSummaryText(summary))`，任一批失败 catch 后 `$message.warning(e?.message || '批量生成专家证书失败')`，finally 关闭 loading。（`callId`: expert__expertList__c008__batchCreateExpertCert） → 结果：服务端单批按主体 id 游标推进（每批最多 1000 条）并按 hasMore 连续调用，未颁发记录补齐后仍会进入候选、由后续批次或再次点击继续推进；单次点击最多 50 批，达到上限时结束提示文案变为「本轮达到单次上限，仍有剩余，请稍后再点一次」。 （`src/views/expert/expertList.vue#L798-L822`, `src/common/batchCert.js#L13-L60`, `src/common/batchCert.js#L1-L7`）
  3. 条件：仅在 res?.data?.defaultExpertCert 为假（未配置默认专家证书模板）时 → `await this.$refs?.certTemplateSet?.templateCertSet()` 唤起共享组件 cert-template-set 的「证书设置」弹窗，`this.$nextTick` 后 `$message.warning("请先设置专家证书模板！")`。 → 结果：引导管理员先在该弹窗完成模板设置；在弹窗点「确定」保存时组件通过 @templateUpdated="batchGenerateExpertCert" 再次触发本流程（updateTemplateCert 无论 errno 成功与否都会 $emit('templateUpdated')）。 （`src/views/expert/expertList.vue#L158`, `src/views/expert/expertList.vue#L823-L828`, `src/views/cert/certTemplateSet.vue#L122-L123`, `src/views/cert/certTemplateSet.vue#L138-L153`）

### 进入专家编号规则设置（`flow_expert_no_rule`）
- **触发入口**：`「更多功能」→「专家编号规则」（command 6）` / `@command="changeBatchOperation" → case 6: this.toExpertNoRule()`（`src/views/expert/expertList.vue#L45`, `src/views/expert/expertList.vue#L766-L768`）
- **前置条件**：菜单项 `v-if="canEditExpert"`，command 6 属于 editCommands
  1. 条件：无条件 → toExpertNoRule() 执行 `$router.push({ path: '/expert/expertNoRule' })`。 → 结果：跳转专家编号规则配置页。 （`src/views/expert/expertList.vue#L630-L634`）

### 进入离库专家列表（`flow_departed_expert_list`）
- **触发入口**：`「更多功能」→「离库专家」（command 11）` / `@command="changeBatchOperation" → case 11: this.goExpertDepartList()`（`src/views/expert/expertList.vue#L46`, `src/views/expert/expertList.vue#L781-L783`）
- **前置条件**：菜单项 `v-if="canEditExpert"`，command 11 属于 editCommands
  1. 条件：无条件 → goExpertDepartList() 执行 `$router.push({ path: '/expert/expertDepartList' })`。 → 结果：跳转离库专家列表，可在该页查看和恢复已离库专家。 （`src/views/expert/expertList.vue#L1043-L1048`）

### 打开专家数据分析弹窗（`flow_expert_data_analysis`）
- **触发入口**：`「更多功能」→「专家数据分析」（command 12）` / `@command="changeBatchOperation" → case 12: this.toExpertAnalysis()`（`src/views/expert/expertList.vue#L47`, `src/views/expert/expertList.vue#L784-L786`）
- **前置条件**：「专家数据分析」菜单项没有 v-if / v-permission，command 12 也不在 editCommands 内，故不要求编辑权限
  1. 条件：无条件 → toExpertAnalysis() 执行 `this.$refs.memberAnalysis?.open({ analysisType: 'expert' })`，打开共享组件 member-analysis 的分析弹窗；组件在 @open 时按 analysisType==='expert' 只走 expert 分支：先 `expertFields({ shId })` 取统计字段，再 `expertFieldStat({ shId, fieldId })` 取选中字段的统计数据（2 条内部接口；getMemberAnalysisFields / getMemberAnalysisData 属 member 分支）。 → 结果：弹出「专家分析」弹窗，展示专家维度统计；接口与图表逻辑封装在组件内部。 （`src/views/expert/expertList.vue#L228`, `src/views/expert/expertList.vue#L790-L792`, `src/components/aboutMember/memberAnalysis.vue#L122-L123`, `src/components/aboutMember/memberAnalysis.vue#L142-L190`）

### 批量删除专家（`flow_batch_delete_experts`）
- **触发入口**：`表格批量操作条「删除」（xhy-table #batch 插槽内的 span）` / `批量条 `<span @click="changeBatchOperation(1)">删除</span>` → changeBatchOperation(1) → batchDeleteExpert()`（`src/views/expert/expertList.vue#L59-L65`, `src/views/expert/expertList.vue#L740-L753`）
- **前置条件**：canEditExpert 为真（command 1 属于 editCommands；三个批量 span 位于 #batch 插槽内层 `v-if="canEditExpert"` 的 div）；xhy-table 的 batch 操作栏本身受 `v-if="showBatch"`（showBatch = selectedRows.length && $slots.batch && $slots.batch.length）控制：未勾选任何行时整个批量条（含「删除」span）不渲染，因此点「删除」时 selectedIds.length 必然 ≥ 1，`if (!selectCount && [1, 2, 5].includes(command))` 的「请选择至少1条记录！」属正常 UI 不可达的防御性兜底
  1. 条件：无条件 → batchDeleteExpert() 先 `await this.$confirm('您确定要删除选中的${this.selectedIds.length}位专家吗？删除后关联数据会丢失且不可恢复，请谨慎操作！', '提示', { type: 'warning' })`；确认后 `await batchDelete({ shId: this.$getShId(), ids: this.selectedIds.join(',') })`，`if (!res.errno)` 时 success「删除成功！」、`$refs.Table?.clearSelection()`、selectedRows = []，再 getList()。（`callId`: expert__expertList__c011__batchDelete, expert__expertList__c001__expertList） → 结果：选中专家被批量删除，勾选清空且列表刷新；用户取消确认时不发请求（catch 内仅注释，无提示）；接口返回 errno !== 0 时无提示分支、不清勾选也不刷新。 （`src/views/expert/expertList.vue#L740-L750`, `src/views/expert/expertList.vue#L876-L895`）

### 批量修改专家分类（`flow_modify_experts_tag`）
- **触发入口**：`表格批量操作条「修改分类」（xhy-table #batch 插槽内的 span）` / `批量条 `<span @click="changeBatchOperation(2)">修改分类</span>` → changeBatchOperation(2) → modifyExpertTag()；弹窗内「确定」@click="handleModifyExpertTag"`（`src/views/expert/expertList.vue#L59-L65`, `src/views/expert/expertList.vue#L754-L756`, `src/views/expert/expertList.vue#L141-L157`）
- **前置条件**：canEditExpert 为真；批量条（含「修改分类」span）只在已选至少 1 行时渲染（xhy-table showBatch），因此 command 2 触发时 selectedIds 必非空，changeBatchOperation 的 `[1, 2, 5]` 勾选校验属正常 UI 不可达的防御性兜底；弹窗内分类多选绑定 expertTagIds，选项来自 expertTagList
  1. 条件：无条件 → modifyExpertTag() 仅把 `modifyExpertTagVis = true`，打开「批量修改专家分类」弹窗（el-select multiple，可清空）。 → 结果：弹窗打开，只展示绑定 expertTagIds 的分类多选（选项来自 expertTagList，可清空），不发请求。 （`src/views/expert/expertList.vue#L896-L899`, `src/views/expert/expertList.vue#L141-L157`）
  2. 条件：仅在点击弹窗「确定」时 → handleModifyExpertTag()：`if (this.expertTagIds.length === 0)` 时 warning「请至少选中一个专家分类！」并中止；否则 `await batchUpdateTags({ shId: this.$getShId(), expertIds: this.selectedIds.join(','), tagIds: this.expertTagIds.join(',') })`，`if (!res.errno)` 时关闭弹窗、`$refs.Table?.clearSelection()`、selectedRows = []、expertTagIds = []、success「修改成功！」并 getList()。（`callId`: expert__expertList__c012__batchUpdateTags, expert__expertList__c001__expertList） → 结果：选中专家被批量覆盖为所选分类，弹窗关闭、勾选与分类选择清空，列表刷新；接口返回 errno !== 0 时无提示分支、弹窗保持打开、不清勾选也不刷新。 （`src/views/expert/expertList.vue#L900-L917`, `src/views/expert/expertList.vue#L153-L156`）

### 批量生成专家编号（`flow_batch_generate_expert_no`）
- **触发入口**：`表格批量操作条「生成专家编号」（xhy-table #batch 插槽内的 span）` / `批量条 `<span @click="changeBatchOperation(5)">生成专家编号</span>` → changeBatchOperation(5) → batchGenerateExpertNo()`（`src/views/expert/expertList.vue#L59-L65`, `src/views/expert/expertList.vue#L763-L765`）
- **前置条件**：canEditExpert 为真（command 5 属于 editCommands）；批量条只在已选至少 1 行时渲染（xhy-table showBatch），点「生成专家编号」时 selectedIds 必非空：changeBatchOperation 的 `[1, 2, 5]` 校验与 batchGenerateExpertNo 内 `if (!selectCount) return this.$message.warning('请选择至少1条记录！')` 均为正常 UI 不可达的防御性兜底
  1. 条件：无条件 → `$confirm('确定批量生成专家编号！')` 确认后开启 `$loading({ lock: true, text: '专家编号批量生成中...' })`，以 `{ shId, expertInfoIds: this.selectedIds.join(',') }` 调用 batchGenExpertNo；then 中 `$message[res.errno === 0 ? 'success' : 'warning'](res.errmsg)`、关闭 loading、getList()、removeSelection()；用户取消（catch）同样执行 getList() 与 removeSelection()。（`callId`: expert__expertList__c009__batchGenExpertNo, expert__expertList__c001__expertList） → 结果：所选专家按编号规则生成专家编号，成功/失败提示使用服务端 errmsg，列表刷新且勾选清空。 （`src/views/expert/expertList.vue#L832-L860`, `src/views/expert/expertList.vue#L861-L864`）

### 序号列行内修改单个专家排序号（`flow_edit_sort_order_inline`）
- **触发入口**：`序号列数字（tooltip「点击修改排序号」）` / `@click="updateSortOrder(scope.row)"，blur 触发 @blur="confirmSortOrder"`（`src/views/expert/expertList.vue#L69-L86`）
- **前置条件**：canEditExpert 为真（`v-else-if="canEditExpert"` 才渲染可点击序号）；updateSortOrder 内 `if (!row.id) return;`
  1. 条件：仅在 canEditExpert 且 updateSortOrderObj.id !== scope.row.id 时 → updateSortOrder(row) 记录 updateSortOrderObj.id / sortOrder；该行序号单元格切换为 el-input（v-focus、size=mini），输入时 sortOrderInput 过滤：非数字时截掉末位、`val * 1 < 0` 时截掉末位、含小数点时截掉末位，`@keyup.enter.native` 触发 `$event.target.blur()`。 → 结果：进入行内编辑态，输入框只保留非负整数。 （`src/views/expert/expertList.vue#L69-L86`, `src/views/expert/expertList.vue#L463-L480`）
  2. 条件：仅在输入框 blur（@blur="confirmSortOrder"）时 → `if (!this.updateSortOrderObj.sortOrder)` 时 warning「请输入正确的排序号！」并保留编辑态；否则查找当前行，`if (item.sortOrder === this.updateSortOrderObj.sortOrder)` 时仅清空 updateSortOrderObj.id 不发请求；否则 `expertUpdateSort(this.updateSortOrderObj)`，回调里 `$message[res.errno === 0 ? 'success' : 'warning'](res.errmsg)`，成功时 getList() 并清空编辑态。（`callId`: expert__expertList__c003__expertUpdateSort, expert__expertList__c001__expertList） → 结果：排序号写回服务端并刷新列表；排序号未变化时静默退出编辑态。 （`src/views/expert/expertList.vue#L482-L501`）

### 单个专家离库（`flow_depart_single_expert`）
- **触发入口**：`行操作「离库」` / `@click="expertDepart(scope.row)"`（`src/views/expert/expertList.vue#L111`）
- **前置条件**：canEditExpert 为真（`v-if="canEditExpert"`）；expertDepart 内 `if (!row.id) return;`
  1. 条件：无条件 → 弹出 `$confirm('确定要将专家"${row.username}"离库吗？离库后专家将不再出现在专家库中，但可以在离库专家列表中查看和恢复。', '专家离库', { confirmButtonText: '确定离库', cancelButtonText: '取消', type: 'warning' })`；确认后 `await expertDepart({ id: row.id })`，`$message[res.errno === 0 ? 'success' : 'warning'](res.errmsg)`，成功时 getList()。（`callId`: expert__expertList__c015__expertDepart, expert__expertList__c001__expertList） → 结果：专家从专家库移除并可在 /expert/expertDepartList 恢复；用户取消则不发请求。 （`src/views/expert/expertList.vue#L1022-L1041`）

### 单个专家删除并回退页码（`flow_delete_single_expert`）
- **触发入口**：`行操作「删除」` / `@click="employeeDel(scope.row)"`（`src/views/expert/expertList.vue#L112`）
- **前置条件**：canEditExpert 为真（`v-if="canEditExpert"`）；employeeDel 内 `if (!row.id) return;`
  1. 条件：无条件 → `await this.$confirm('您确定要删除吗？删除后关联数据会丢失且不可恢复，请谨慎操作！', '提示', { type: 'warning' })`；确认后 `let res = await expertDelete({ id: row.id })`，`$message[res.errno === 0 ? 'success' : 'warning'](res.errmsg)`，成功时先 `this.query.page = this.delUpdatePage({ oldPage: this.query.page, data: this.list })`（本页只剩 1 条且当前页 > 1 时页码 -1）再 getList()。（`callId`: expert__expertList__c004__expertDelete, expert__expertList__c001__expertList） → 结果：单条专家被删除，列表按修正后的页码刷新；用户取消时 catch 内无提示、不发请求。 （`src/views/expert/expertList.vue#L569-L584`, `src/common/mixins/commonMixins.js#L67-L73`）

### 打开专家抽签弹窗并加载抽签事项（`flow_open_draw_dialog`）
- **触发入口**：`「抽签」按钮（icon el-icon-s-operation）` / `@click="showDrawDialog"`（`src/views/expert/expertList.vue#L52`, `src/views/expert/expertList.vue#L161-L180`）
- **前置条件**：canEditExpert 为真（`v-if="canEditExpert"`）
  1. 条件：无条件 → showDrawDialog() 置 drawVis = true，重置 draw.title = ''、draw.selectNum = 0、selectedDrawId = null、isCreatingNew = false，然后 `await this.getDrawList()`：以 `{ shId, page: 1, size: 10000 }` 请求 expertExtract，`res.errno === 0` 时把 `res.data?.list` 写入 drawList，否则 warning errmsg（网络异常仅 console.error）。（`callId`: expert__expertList__c013__expertExtract） → 结果：弹窗打开并渲染抽签事项下拉（选项文案 `${item.title} (${item.selectNum}人)`）与「抽签范围：当前搜索结果 {{ total }} 位专家」。 （`src/views/expert/expertList.vue#L919-L946`）
  2. 条件：无条件（弹窗内操作） → 选择已有事项：@change="handleDrawSelect" 按 id 在 drawList 中回填 draw.title 与 draw.selectNum 并置 isCreatingNew = false，清空时把 title/selectNum 归零；新建事项：@click="showCreateNew" 置 selectedDrawId = null、draw.title = ''、`draw.selectNum = this.total` 并取反 isCreatingNew（按钮文案在「新建抽签」/「选择事项」间切换，下拉在新建态 `:disabled="isCreatingNew"`）。 → 结果：用户可在「复用已有抽签事项」与「新建抽签事项（填标题+人数）」两种模式间切换。 （`src/views/expert/expertList.vue#L167-L213`, `src/views/expert/expertList.vue#L599-L620`）

### 执行专家抽签（`flow_execute_draw_expert`）
- **触发入口**：`抽签弹窗底部「抽签」按钮` / `@click="drawExpert"`（`src/views/expert/expertList.vue#L223`）
- **前置条件**：已选择抽签事项（selectedDrawId 非空），或处于新建模式（isCreatingNew）且已填标题与人数；抽签范围固定为当前列表搜索结果（buildSearchParams 生成的查询条件）
  1. 条件：无条件 → 前置校验：`if (!this.isCreatingNew && !this.selectedDrawId)` → warning「请选择抽签事项或创建新抽签事项！」；isCreatingNew 时 `if (!this.draw.title)` → warning「请输入抽签事项！」、`if (this.draw.selectNum <= 0)` → warning「请输入正确的抽签人数！」；通过后按模式生成确认文案（新建：`确定保存抽签事项 "${title}" 并在当前搜索结果中抽取 ${selectNum} 位专家吗？`；复用：`确定使用选中的抽签事项在当前搜索结果中进行抽签吗？`）并 `$confirm`。 → 结果：校验不通过只提示不发请求；通过后等待用户确认。 （`src/views/expert/expertList.vue#L949-L972`）
  2. 条件：仅在用户确认抽签后 → 开启 `$loading({ lock: true, text: '抽签中...' })`；`const params = this.buildSearchParams()`（含 shId、actorTypeId、分页、keyword、tagIds、moreSearchParams），新建时补 `params.title` / `params.selectNum`，复用已有事项时补 `params.extractId = this.selectedDrawId`；`if (Array.isArray(params.tagIds)) params.tagIds = params.tagIds.join(',')`；`await expertExtractSaveAndExtract(params)`，`if (res.errno === 0)` 时 success「抽签完成！」、关闭弹窗并重置 selectedDrawId / isCreatingNew、getList()、关闭 loading；否则 warning errmsg 并关闭 loading。（`callId`: expert__expertList__c014__expertExtractSaveAndExtract, expert__expertList__c001__expertList） → 结果：服务端在当前搜索结果中抽取指定人数（新建时同时保存抽签事项），成功后弹窗关闭且列表刷新。 （`src/views/expert/expertList.vue#L973-L1013`, `src/views/expert/expertList.vue#L385-L402`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `expert__expertList__c001__expertList` | 初始化/加载 | `POST /admin/expert/list` | `d9bac4e31b547618bc29316e62d04eb19063071159e5ab906333f1f05d8f4e0c` | - | `src/views/expert/expertList.vue#L407` |
| `expert__expertList__c002__expertApplyTypeList` | getExpertTypeTabs | `GET /admin/expertApplyType/list` | `6c1eecca018f16393ab8ac32ed652e17b245e85214548f99bd19442ce683d933` | - | `src/views/expert/expertList.vue#L423` |
| `expert__expertList__c003__expertUpdateSort` | confirmSortOrder | `POST /admin/expert/updateSort` | `b3c3dfc140399de8a6e2541c361223454af74a53bd53ea2ea737442ad95f3a63` | if (!this.updateSortOrderObj.sortOrder) { return this.$message.warning('请输入正确的排序号！'); } ; if (item.sortOrder === this.updateSortOrderObj.sortOrder) { this.updateSortOrderObj.id ... | `src/views/expert/expertList.vue#L494` |
| `expert__expertList__c004__expertDelete` | 删除 | `POST /admin/expert/delete` | `f348bb8882eb15b19db55f6959cad096312de266e22cae63e05c2a98c8b66040` | if (!row.id) return; | `src/views/expert/expertList.vue#L575` |
| `expert__expertList__c005__expertExport` | exportExpert | `POST /admin/expert/exportExpert` | `1698ee0a89cce0e86f3a564439ec14a8eb338ab35436ba0203cb04b116bf9707` | - | `src/views/expert/expertList.vue#L686` |
| `expert__expertList__c006__classificationList` | getExpertTagList | `GET /admin/classification/getList` | `965f01305ce57eca1eed12ea263c3adaeace41e3e5ee142ae1e3a17804b2c62b` | - | `src/views/expert/expertList.vue#L716` |
| `expert__expertList__c007__getTemplateCertSet` | batchGenerateExpertCert | `GET /admin/cert/getDefaultCert` | `9452ecf5263f9a959cbddc083e27ab001360d1d7f4864317461b54a808942a3a` | - | `src/views/expert/expertList.vue#L795` |
| `expert__expertList__c008__batchCreateExpertCert` | request | `POST /admin/expert/batchCreateCert` | `4e13a25d17d29e57d6a5160ccb16981498da1c46ddbf4191426e4eec2c94ee32` | - | `src/views/expert/expertList.vue#L811` |
| `expert__expertList__c009__batchGenExpertNo` | batchGenerateExpertNo | `POST /admin/expert/batchGenExpertNo` | `a478b47b93384caa31fd60d8e8cdbe642f2c7f6a1d7e15433d7da81f889ca286` | if (!selectCount) return this.$message.warning('请选择至少1条记录！'); | `src/views/expert/expertList.vue#L850` |
| `expert__expertList__c010__batchUpdateAllExpertSort` | updateAllExpertSort | `POST /admin/expert/updateAllExpertSort` | `0534615afd7297cc5a03e7778d570278475eafc9e6196e91389719cdea236dd5` | - | `src/views/expert/expertList.vue#L867-L869` |
| `expert__expertList__c011__batchDelete` | batchDeleteExpert | `POST /admin/expert/batchDelete` | `63bfca2bc66f4b2a83b7156f4e39c8c3c3f7ee57fcf7fa543c901b410d602ff9` | - | `src/views/expert/expertList.vue#L882-L885` |
| `expert__expertList__c012__batchUpdateTags` | 确定 | `POST /admin/expert/batchUpdateTags` | `3ed5fa85d4da2e075ca13d2825067ba496cf092db670b763ce434ec01d8e2d7c` | if(this.expertTagIds.length===0){ return this.$message.warning("请至少选中一个专家分类！") } | `src/views/expert/expertList.vue#L904-L908` |
| `expert__expertList__c013__expertExtract` | getDrawList | `GET /admin/expertExtract/list` | `f7849245d70fb771badf2a79efe02b1f093992310337d193f051f5e55e056ac2` | - | `src/views/expert/expertList.vue#L937` |
| `expert__expertList__c014__expertExtractSaveAndExtract` | 抽签 | `POST /admin/expertExtract/saveAndExtract` | `4ab3df12f290eb785d2f8df662204f27adc3d2efa646de308462a83f8df80b45` | if (!this.isCreatingNew && !this.selectedDrawId) { return this.$message.warning('请选择抽签事项或创建新抽签事项！'); } | `src/views/expert/expertList.vue#L996` |
| `expert__expertList__c015__expertDepart` | 离库 | `POST /admin/expert/depart` | `a62736ea4f151868081554be88b49eee5eaf25c91b85e6750241799d9d7b2f1c` | if (!row.id) return; | `src/views/expert/expertList.vue#L1033` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `expert__expertList__c001__expertList` | `data.list` | `list` | 是 | - | `src/views/expert/expertList.vue#L410` |
| `expert__expertList__c001__expertList` | `data.total` | `total` | 是 | - | `src/views/expert/expertList.vue#L412` |
| `expert__expertList__c006__classificationList` | `data.list` | `list` | 是 | - | `src/views/expert/expertList.vue#L721` |
| `expert__expertList__c007__getTemplateCertSet` | `data.defaultExpertCert` | `defaultExpertCert` | 是 | - | `src/views/expert/expertList.vue#L797` |
| `expert__expertList__c013__expertExtract` | `data.list` | `list` | 是 | - | `src/views/expert/expertList.vue#L939` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__util__moreSearch`（`src/components/util/moreSearch.vue`，确定性：`conditional`）
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
  - `comp__components__xhyTable__fieldTableColumn`（`src/components/xhyTable/fieldTableColumn.vue`，确定性：`conditional`）
  - `comp__components__table__CustomTableColumn`（`src/components/table/CustomTableColumn.vue`，确定性：`confirmed`）
  - `comp__components__memberImport__memberImport`（`src/components/memberImport/memberImport.vue`，确定性：`conditional`）
  - `comp__views__cert__certTemplateSet`（`src/views/cert/certTemplateSet.vue`，确定性：`conditional`）
  - `comp__components__aboutMember__memberAnalysis`（`src/components/aboutMember/memberAnalysis.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `expert__expertEdit`（参数：id, userId, readonly，`src/views/expert/expertList.vue#L524-L531`）
  - `push` → `expert__expertEdit`（参数：id, userId，`src/views/expert/expertList.vue#L537-L543`）
  - `push` → `expert__expertApplyType`（参数：无，`src/views/expert/expertList.vue#L588-L590`）
  - `push` → `expert__expertEdit`（参数：无，`src/views/expert/expertList.vue#L594-L596`）
  - `push` → `form__fieldIntegration`（参数：tab，`src/views/expert/expertList.vue#L625-L628`）
  - `push` → `expert__expertNoRule`（参数：无，`src/views/expert/expertList.vue#L631-L633`）
  - `push` → `constant__dashboard__exportTaskList`（参数：无，`src/views/expert/expertList.vue#L688-L690`）
  - `push` → `expert__expertClass`（参数：无，`src/views/expert/expertList.vue#L702-L704`）
  - `push` → `expert__expertDepartList`（参数：无，`src/views/expert/expertList.vue#L1045-L1047`）

## 七、副作用与异常边界

- **[storage_write]** `localStorage:expertListPage`：点「查看」或「修改」跳转专家详情前，cacheOrClearCache 以 setItem 写入 `{ ...query, typeKey: activeTypeKey }`，供从详情页返回时恢复分页/关键字与专家类型。（`src/views/expert/expertList.vue#L521-L544`, `src/views/expert/expertList.vue#L546-L553`）
- **[storage_write]** `localStorage:expertListPage`：每次 getList 经 buildSearchParams → getQueryCache 先 getItem 读取上次 query，随后立即 removeItem 清除缓存（`delete cache.typeKey` 避免把 tab 当成查询参数）；typeKey 另由 getCachedTypeKey 只读获取且不清理。（`src/views/expert/expertList.vue#L385-L402`, `src/views/expert/expertList.vue#L555-L567`）
- **[shared_component_open]** `comp__components__util__moreSearch`：顶部更多搜索面板：list-type=4、sub-type=1，以 :searchFields 承载搜索项、:fieldIds="tableColumn" 复用列配置、:requestListMap="{ classificationIdList: getExpertTagList }" 提供分类选项，搜索时 @requestListBySearch 回调本页。（`src/views/expert/expertList.vue#L30-L32`, `src/views/expert/expertList.vue#L306-L312`）
- **[shared_component_open]** `comp__components__xhyTable__xhyTable`：主数据表格：提供 #batch 批量操作条与 #column 动态列插槽，绑定 :data=list、:loading=tableLoading、`:row-key="row => row.id"` 与 @selection-change=handleSelectionChange，多选态由 reserve-selection 的 selection 列维护；批量操作条外层受 `v-if="showBatch"`（showBatch = selectedRows.length && $slots.batch && $slots.batch.length）控制，未勾选任何行时整条批量操作区不渲染，表格 data 变化时组件还会调用 clearSelection() 清空勾选。（`src/views/expert/expertList.vue#L57-L116`, `src/views/expert/expertList.vue#L736-L738`, `src/components/xhyTable/xhyTable.vue#L4-L6`, `src/components/xhyTable/xhyTable.vue#L41-L45`, `src/components/xhyTable/xhyTable.vue#L47-L61`）
- **[shared_component_open]** `comp__components__xhyTable__fieldTableColumn`：动态列的每个数据单元格由 field-table-column 渲染（:row / :column / :record-id=String(scope.row.id || '')），字段值的展示与格式化逻辑委托组件内部。（`src/views/expert/expertList.vue#L88-L98`）
- **[shared_component_open]** `comp__components__table__CustomTableColumn`：操作列表头的列配置组件（list-type=4、sub-type=1、:subject-id=activeSubjectId），保存后回传 @updateTableColumns 触发本页重建 tableColumn；列视图读写接口（getListColumns / updateListColumns）发生在组件内部。（`src/views/expert/expertList.vue#L99-L107`, `src/views/expert/expertList.vue#L375-L384`）
- **[shared_component_open]** `comp__components__memberImport__memberImport`：「导入专家」通过 `$refs['expert-import'].clickImport()` 打开导入弹窗；组件以 importType="expert"、actor-type-id=Number(activeTypeKey) || 0、actor-type-name=currentTypeName 工作，导入成功后 @importSuccess 触发本页第 1 页重查。（`src/views/expert/expertList.vue#L136-L137`, `src/views/expert/expertList.vue#L636-L638`, `src/views/expert/expertList.vue#L696-L699`）
- **[shared_component_open]** `comp__views__cert__certTemplateSet`：批量生成证书发现没有默认专家证书模板时，通过 `this.$refs?.certTemplateSet?.templateCertSet()` 唤起共享「证书设置」弹窗；页面用 :button-show="false" 隐藏组件自带按钮，并监听 @templateUpdated="batchGenerateExpertCert"，在弹窗点「确定」保存模板时（无论 errno 成功与否）都会重跑批量生成。（`src/views/expert/expertList.vue#L158`, `src/views/expert/expertList.vue#L823-L828`, `src/views/cert/certTemplateSet.vue#L122-L123`）
- **[shared_component_open]** `comp__components__aboutMember__memberAnalysis`：「专家数据分析」通过 `this.$refs.memberAnalysis?.open({ analysisType: 'expert' })` 打开分析弹窗，统计字段与统计数据由组件内部接口获取并渲染。（`src/views/expert/expertList.vue#L228`, `src/views/expert/expertList.vue#L790-L792`, `src/components/aboutMember/memberAnalysis.vue#L122-L123`）

- **边界/异常**：专家类型接口 expertApplyTypeList 返回 errno !== 0 或网络异常 → catch 分支 console.error('获取专家类型失败:', e) 后 expertTypeTabs = []（errno 分支另有 warning errmsg），showTypeTabs 随之为 false，类型 Tab 不渲染；列表仍按默认类型 '0' 正常加载。（`src/views/expert/expertList.vue#L420-L434`, `src/views/expert/expertList.vue#L345-L348`）
- **边界/异常**：localStorage 缓存的 typeKey 已不在最新 expertTypeTabs 中（类型被停用或删除） → `if (cachedTypeKey && this.expertTypeTabs.some(item => String(item.actorTypeId) === cachedTypeKey))` 不成立，保持默认 activeTypeKey = '0'，并把 lastTypeKey 同步为当前值。（`src/views/expert/expertList.vue#L436-L441`, `src/views/expert/expertList.vue#L286-L290`）
- **边界/异常**：专家列表接口返回 res.errno !== 0 → `if (res.errno !== 0) return this.$message.warning(res.errmsg)`，list / total 不更新，tableLoading 保持 true（表格 loading 覆盖层停留到下一次成功请求）。（`src/views/expert/expertList.vue#L404-L414`）
- **边界/异常**：专家列表 / 分类 / 写接口在请求层异常（HTTP 错误、超时、断网），而非业务 errno !== 0 → axios 响应拦截器弹出全局「后台不能连接，请检查网络或联系协会易系统管理员」并 reject（http.json / http.post / http.get 均透传 reject）；getList 的 `expertList(params).then(...)` 与 created 里 await 的 getExpertTagList 都没有 catch，产生未捕获 rejection，list/total 保持旧值、tableLoading 停在 true；updateAllExpertSort、handleModifyExpertTag、confirmSortOrder、exportExpert、batchGenerateExpertCert 的请求链同样没有 catch（exportExpert 仅 finally 关 loading）；batchGenerateExpertNo 的 loading 只在 then 中关闭、drawExpert 的 catch 不关 loading，二者的全屏 loading 会一直停留；employeeDel / batchDeleteExpert / expertDepart 的 try-catch 会静默吞掉请求异常（无提示、不刷新）。（`src/views/expert/expertList.vue#L404-L414`, `src/views/expert/expertList.vue#L832-L860`, `src/views/expert/expertList.vue#L949-L1013`, `src/plugins/axios.js#L177-L196`, `src/plugins/axios.js#L306-L323`）
- **边界/异常**：行内排序号为空或与当前值相同 → 为空时 warning「请输入正确的排序号！」并保留编辑态；与原值相同（`item.sortOrder === this.updateSortOrderObj.sortOrder`）时仅清空 updateSortOrderObj.id，不发 expertUpdateSort 请求。（`src/views/expert/expertList.vue#L483-L492`）
- **边界/异常**：行数据的 id / userId 缺失 → 「查看」与「修改」因 `if (!row.id || !row.userId) return;` 不跳转；「删除」「离库」因 `if (!row.id) return;` 不发请求；序号列因 `if (!row.id) return;` 不进入编辑态。（`src/views/expert/expertList.vue#L521-L544`, `src/views/expert/expertList.vue#L569-L570`, `src/views/expert/expertList.vue#L1022-L1024`）
- **边界/异常**：批量操作命令 1 / 2 / 5 时表格未勾选任何记录（selectCount 校验分支） → 该分支属防御性死代码：批量条由共享组件 xhy-table 的 `showBatch` 控制（外层 `v-if="showBatch"`，showBatch = selectedRows.length && $slots.batch && $slots.batch.length），未勾选任何行时 #batch 插槽（含「删除 / 修改分类 / 生成专家编号」三个 span）整体不渲染，用户点不到；勾选后 selectedIds 必非空，`if (!selectCount && [1, 2, 5].includes(command))` 不会命中，batchGenerateExpertNo 内 `if (!selectCount) return this.$message.warning('请选择至少1条记录！')` 兜底同样不可达。（`src/views/expert/expertList.vue#L59-L65`, `src/views/expert/expertList.vue#L740-L750`, `src/views/expert/expertList.vue#L832-L834`, `src/components/xhyTable/xhyTable.vue#L4-L6`, `src/components/xhyTable/xhyTable.vue#L41-L45`）
- **边界/异常**：无专家编辑权限（canEditExpert 为 false）时触发编辑类 command（正常 UI 不可达） → `if (editCommands.includes(command) && !this.canEditExpert)` 命中 editCommands = [1, 2, 3, 4, 5, 6, 7, 8, 9, 11] 时 warning「暂无专家编辑权限」；但模板层所有编辑类入口（批量条内层 div、7 个下拉项、行操作「修改 / 离库 / 删除」、序号列编辑入口）均受 `v-if="canEditExpert"` 控制，「专家字段」项还叠加 `v-permission="3"`，正常 UI 下该 warning 不会出现，属防御性兜底。（`src/views/expert/expertList.vue#L740-L744`, `src/views/expert/expertList.vue#L335-L338`）
- **边界/异常**：批量修改分类时未选择任何分类就点「确定」 → `if (this.expertTagIds.length === 0)` 命中，warning「请至少选中一个专家分类！」，弹窗保持打开、不发 batchUpdateTags 请求。（`src/views/expert/expertList.vue#L900-L903`）
- **边界/异常**：批量删除 / 批量修改分类 / 整理排序接口返回业务失败（errno !== 0） → batchDeleteExpert 只有 `if (!res.errno)` 成功分支：非 0 时不提示 errmsg、不清勾选、不刷新；handleModifyExpertTag 同样只有成功分支，非 0 时弹窗保持打开、无提示；updateAllExpertSort 也只在 `res.errno === 0` 时提示「操作成功！」并 getList()。（`src/views/expert/expertList.vue#L876-L895`, `src/views/expert/expertList.vue#L900-L917`, `src/views/expert/expertList.vue#L865-L874`）
- **边界/异常**：抽签前置条件不满足（未选事项且非新建 / 新建未填标题 / 人数 <= 0） → 分别 warning「请选择抽签事项或创建新抽签事项！」「请输入抽签事项！」「请输入正确的抽签人数！」，均不发送 saveAndExtract 请求。（`src/views/expert/expertList.vue#L949-L963`）
- **边界/异常**：协会未配置默认专家证书模板（res.data.defaultExpertCert 为空，或 getTemplateCertSet 业务失败 errno !== 0 导致 res.data 为空） → 走 else 分支：`await this.$refs?.certTemplateSet?.templateCertSet()` 打开证书设置弹窗（组件内部会再次请求 getTemplateCertSet 并加载证书列表），$nextTick 后 warning「请先设置专家证书模板！」，不会调用 batchCreateCert；接口返回 errno !== 0 时也不会先提示服务端 errmsg，而是直接落入该 else 分支。（`src/views/expert/expertList.vue#L794-L797`, `src/views/expert/expertList.vue#L823-L828`, `src/views/cert/certTemplateSet.vue#L122-L136`）
- **边界/异常**：批量生成专家证书时某一批返回 errno !== 0 或本批处理数为 0 → runBatchCreateCert 在 errno !== 0 时抛出 Error（errmsg 取服务端提示），页面 catch 后 warning；`hasMore = !!data.hasMore && (data.totalNum || 0) > 0` 使本批无处理记录时立即收尾，单次点击最多循环 50 批。（`src/common/batchCert.js#L13-L46`, `src/views/expert/expertList.vue#L810-L817`）
- **边界/异常**：导出接口返回 res.errno !== 0 → warning errmsg 且不跳转导出任务列表；全屏 loading 在 finally 中关闭，页面停留在当前列表。（`src/views/expert/expertList.vue#L686-L693`）
- **边界/异常**：导出确认框直接关闭（distinguishCancelAndClose 产生的 'close' 动作） → then 与 catch(action === 'cancel') 均不命中，不带附件/带附件两个分支都不执行，不会发出导出请求。（`src/views/expert/expertList.vue#L641-L654`）
- **边界/异常**：删除成功且当前页仅剩 1 条（data.length <= sum 且 oldPage > 1） → query.page 由 delUpdatePage 调整为 oldPage - 1 后再 getList()，避免停留在已清空的末页。（`src/views/expert/expertList.vue#L577-L580`, `src/common/mixins/commonMixins.js#L67-L73`）
- **边界/异常**：删除 / 批量删除 / 离库 / 批量生成专家编号 / 抽签的 $confirm 被用户取消（或写接口请求层异常） → employeeDel、batchDeleteExpert、expertDepart 的 catch 均只留注释（`//TODO handle the exception` / `// 用户取消操作`），取消或请求异常都不提示、不刷新；batchGenerateExpertNo 的取消（catch）分支会额外 getList() 与 removeSelection()；drawExpert 的 catch 无任何副作用（若 saveAndExtract 请求异常，全屏 loading 不会关闭）；批量修改分类没有 `$confirm`，「取消」按钮只是把 modifyExpertTagVis 置 false、不发请求。（`src/views/expert/expertList.vue#L581-L584`, `src/views/expert/expertList.vue#L856-L860`, `src/views/expert/expertList.vue#L1008-L1013`, `src/views/expert/expertList.vue#L153-L156`）
- **边界/异常**：「查看专家头像」弹窗与相关辅助方法：showImgDialog(row)（L727-L731）、getRecordId(flag, row)（L364-L373）、getExpertTagName(id)（L1016-L1020） → 三者在模板与脚本中都没有任何调用点：showImgDialog 是唯一把 imgVisible 置 true 的方法却未被绑定，因此「查看专家头像」el-dialog 无入口、不可达；getRecordId 与 getExpertTagName 属未绑定死代码（无调用、无入口）。（`src/views/expert/expertList.vue#L124-L134`, `src/views/expert/expertList.vue#L299-L300`, `src/views/expert/expertList.vue#L364-L373`, `src/views/expert/expertList.vue#L727-L731`, `src/views/expert/expertList.vue#L1016-L1020`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：更多搜索面板 more-search 内部实现未在本页展开：字段下拉数据源、搜索项增删与 searchCondition 组装均由组件自行决定，其自带 8 条接口（getPhoneArea / regionList / searchAbleFields / classificationList / getDataList / branchList / previewStatFields 等）的触发时机不属本页 apiCalls 统计范围；本页只提供 :searchFields、:fieldIds="tableColumn" 与 requestListMap.classificationIdList。（`src/views/expert/expertList.vue#L30-L32`, `src/views/expert/expertList.vue#L306-L312`）
- **[conditional_shared_component]**（`refId=None`）：导入专家弹窗 member-import 的模板下载、文件校验与上传由组件内部的 12 条接口完成（如 excelTemplate、practitionerTypeList 等），本页只在 importSuccess 回调里重置页码并刷新列表，组件内部失败/重试提示未展开。（`src/views/expert/expertList.vue#L136-L137`, `src/views/expert/expertList.vue#L636-L638`）
- **[conditional_shared_component]**（`refId=None`）：证书设置弹窗 cert-template-set 的模板选择、发证日期与保存逻辑（syncMemberExpireTime / getTemplateCertSet / updateTemplateCertSet / certList 4 条接口）封装在组件内部，本页只负责在其无默认模板时唤起并监听 @templateUpdated 重跑批量生成。（`src/views/expert/expertList.vue#L158`, `src/views/expert/expertList.vue#L823-L828`）
- **[conditional_shared_component]**（`refId=None`）：专家数据分析弹窗 member-analysis 的统计口径与图表封装在组件内部：analysisType='expert' 时只调用 expertFields（统计字段）与 expertFieldStat（选中字段的统计数据），getMemberAnalysisFields / getMemberAnalysisData 仅用于 member 分支；本页仅传 open({ analysisType: 'expert' }) 参数。（`src/views/expert/expertList.vue#L228`, `src/views/expert/expertList.vue#L790-L792`, `src/components/aboutMember/memberAnalysis.vue#L142-L190`）
- **[conditional_shared_component]**（`refId=None`）：列配置组件 custom-table-column 内部通过 getListColumns（经 RequestCacheDecorator 按 cacheTimeSec:1 缓存读取）与 updateListColumns（@/api/activity）读写并持久化列视图：debounce(500ms) 只包裹 initializeTableColumns 这条读取链路（subType / subjectId / signUpType 变化时重取列配置），写入则由弹窗「保存」按钮 handleSave → changeSetting 同步调用 updateListColumns，成功后再 initializeTableColumns(true) 并向本页 emit updateTableColumns，因此列配置的落库时序不在本页调用序列内。（`src/views/expert/expertList.vue#L104-L105`, `src/components/table/CustomTableColumn.vue#L93-L95`, `src/components/table/CustomTableColumn.vue#L190-L196`, `src/components/table/CustomTableColumn.vue#L307-L333`）
