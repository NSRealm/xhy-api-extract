# `/database/productLib` — 行业数据库 > 产品库

- **`pageId`**：`database__productLib` · **菜单域**：`database` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/database/productLib/productLibList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3580-L3587`

## 一、页面概览

「行业数据库 → 产品库」列表页（/database/productLib）供秘书处维护官网产品库：首屏 created 中按源码顺序同步发起列配置与列表两个请求（均未 await，异步并发完成），页签区分「审核中」（内部再分待审核/已驳回）与「已通过」，行内提供通过/驳回、上线/下线、置顶/取消置顶、编辑与删除操作。左侧菜单显隐由后端返回的菜单路径经 permission.js 重算 meta.hidden，登录态校验通过后可 URL 直达，本路由无 adminPerm 级别限制。列表筛选复用 more-search，顶部另有 search-rule-vis 用于配置官网筛选条件；表格渲染与列设置委托 xhy-table、field-table-column、custom-table-column；跨页跳转 /database/productLibEdit（添加/编辑产品）与 /form/fieldIntegration（字段设置，携带 tab=product）。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「行业数据库 → 产品库」进入 /database/productLib；「编辑产品」页的「返回」「取消」以及保存成功后都会以 $router.push('/database/productLib') 回到本页，登录后也可直接通过 URL 访问。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/database/productLib`） · 静态隐藏：`False`
- 本路由声明在 asyncRouterMap 的 /database 父路由下，本地未声明 meta.hidden、未配置 meta.adminPerm，也不在 permission.js 硬编码隐藏名单内
- permission.js 的 getAddRoute（src/permission.js#L42-L44）按 child.meta.adminPerm 分支重算 child.meta.hidden：本路由无 adminPerm，故取 !checkPathExistence(role, '/database', '/database/productLib')，即后端返回的角色菜单包含该路径时左侧菜单显示、未返回时隐藏（该结果只写回 meta.hidden，用于左侧导航渲染）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 whiteList 内且 requiresLogin 为 true：缺少 shId / adminId / Authorization 任一时会由 beforeEach 重定向到 /login（localStorage.hiddenXhy 为 '1' 时附带 query.type=1）
- 登录后动态路由由 router.addRoutes 全量注册，beforeEach 只校验登录态与 to.matched[].meta.adminPerm（非超管命中 adminPerm 才重定向 /dashboard/home）；本页无 adminPerm，因此后端菜单路径是否包含本页只影响左侧菜单显隐，不参与 URL 直达的准入判定

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部 el-tabs 由 activeTab 控制（默认 'normal' 已通过），切换「审核中 / 已通过」触发 @tab-click="handleSearch"
- 「待审核 / 已驳回」二级单选仅 activeTab === 'audit' 时渲染（v-if="activeTab === 'audit'"），@change="handleSearch"
- 行内「通过」「驳回」按钮仅 row.auditStatus === 0 时渲染（v-if="row.auditStatus === 0"）
- 行内上下线与置顶按钮仅 row.auditStatus === 1 时渲染（v-if="row.auditStatus === 1"），文案分别由 row.online 与 row.onTop 决定
- 审核弹窗按 auditForm.auditStatus 分支：=== 1 时渲染「产品编号」必填输入项（v-if="auditForm.auditStatus === 1"），否则渲染「驳回原因」必填文本域（v-else）
- 「审核状态」列的 el-tag 文案按 row.auditStatus 映射（-1 已驳回 / 0 待审核 / 其余已通过），驳回原因 el-tooltip 仅 row.auditStatus === -1 && row.rejectReason 时渲染
- 表头列由 listColumn 配置驱动并过滤：仅 column.show !== false 且 column.prop !== 'onTop' 的列渲染，置顶状态不单独占列
- 「操作」列表头内的齿轮图标（el-icon-s-tools）带 @click="openColumnSetting"，点开 custom-table-column 列设置弹窗

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：6 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 6 条 xhy-api 契约接口（/admin/listColumnConfig/getListColumns、/admin/productLib/list、/admin/productLib/audit、/admin/productLib/online、/admin/productLib/onTop、/admin/productLib/delete），均受 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；全局 Axios 封装自动注入 shId / branchId 并附加 MD5 sign 与 signTimeStamp 请求头。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件（mixins: [mixin, pageStateMixin]，pageStateMixin.created 先于组件自身 created 执行） → pageStateMixin 以 this.$route.fullPath 为 key 读取 Vuex $store.state.pageCommonState[fullPath]，逐个取回并覆盖当前实例自身拥有的同名 data 字段，从而还原上次离开本页时的 activeTab 与 auditSub。；结果：从「编辑产品」页面返回时保留原页签与二级筛选，不会跳回默认的「已通过 / 待审核」。 （证据：`src/common/pageStateMixin.js#L10-L20`, `src/views/database/productLib/productLibList.vue#L226-L231`）
2. **[created]** 条件：无条件 → 调用 loadColumns() → productLibColumns()（GET /admin/listColumnConfig/getListColumns，http.get 默认携带 listType=19、subType=0、subjectId=0），取 res.data 过滤 column.show !== false 且 column.prop !== 'onTop' 后赋给 columns 作为表格列。（覆盖 `callId`: database__productLib__c001__productLibColumns）；结果：生成表头列定义并驱动 xhy-table 的表单字段列渲染；请求抛异常时页面 catch 只 console.error('获取产品库列配置失败')，columns 保持调用前的值（首屏失败时为空数组，表格只剩固定操作列）；若接口以 HTTP 200 返回业务 errno !== 0，源码未判 errno，会按 res?.data 为空把 columns 清空。 （证据：`src/views/database/productLib/productLibList.vue#L238-L245`, `src/api/productLib.js#L64-L66`, `src/views/database/productLib/productLibList.vue#L229`）
3. **[created]** 条件：无条件；与 loadColumns() 同步发起、无 await 阻塞、异步并发完成 → 调用 fetchList() → productLibList({...buildStatusParams(), page: query.page, size: query.size, keyword: query.keyword, conditions: buildConditions()})（POST /admin/productLib/list）；buildStatusParams 按 activeTab === 'normal' ? 1 : (auditSub === 'rejected' ? -1 : 0) 生成 auditStatus，onlineFilter === 'online' 时附 online: true、=== 'offline' 时附 online: false；buildConditions 把 searchFields 中 optionId 非空或 keyword 非空的字段映射为 {fieldId, optionId, keyword, canVague}。（覆盖 `callId`: database__productLib__c002__productLibList）；结果：list = data.list、total = data.total，xhy-table 渲染行数据（其余字段列交给 field-table-column）；异常时 console.error('获取产品库列表失败')，loading 在 finally 中复位。 （证据：`src/views/database/productLib/productLibList.vue#L278-L296`, `src/views/database/productLib/productLibList.vue#L251-L276`, `src/views/database/productLib/productLibList.vue#L230`）

## 四、用户核心交互流

### 按页签、审核子状态、上下线与关键词筛选产品列表（`flow_filter_search`）
- **触发入口**：`页签「审核中 / 已通过」、二级「待审核 / 已驳回」、上下线下拉、关键词搜索按钮` / `@tab-click="handleSearch" / @change="handleSearch" / @click="handleSearch"（关键词输入框另含 @clear 与 @keyup.enter.native）`（`src/views/database/productLib/productLibList.vue#L4-L7`, `src/views/database/productLib/productLibList.vue#L12-L21`, `src/views/database/productLib/productLibList.vue#L24-L32`, `src/views/database/productLib/productLibList.vue#L34-L43`）
- **前置条件**：「待审核 / 已驳回」二级单选仅在 activeTab === 'audit' 时可见（v-if="activeTab === 'audit'"）；上下线筛选取值为 ''（全部）/ 'online' / 'offline'
  1. 条件：无条件 → handleSearch() 先把 query.page 重置为 1，再调用 fetchList()：auditStatus 由 buildStatusParams 按页签/二级筛选生成，online 由 onlineFilter 生成，keyword 直接取 query.keyword，conditions 由 buildConditions 从 searchFields 映射，一并发起列表请求。（`callId`: database__productLib__c002__productLibList） → 结果：列表按新筛选条件刷新并回到第 1 页，total 同步更新。 （`src/views/database/productLib/productLibList.vue#L298-L302`, `src/views/database/productLib/productLibList.vue#L251-L261`, `src/views/database/productLib/productLibList.vue#L281-L287`）

### 翻页与切换每页条数（`flow_pagination`）
- **触发入口**：`分页器的上一页/页码/每页条数选择` / `@current-change="handlePageChange" / @size-change="handleSizeChange"`（`src/views/database/productLib/productLibList.vue#L131-L141`）
- **前置条件**：current-page 与 page-size 使用 .sync 双向绑定，页码/条数先回写到 query.page / query.size 再触发处理函数；每页条数候选由全局 mixin 注入的 pageSizeArrayMixin = [10, 20, 50, 100] 提供
  1. 条件：仅在 @current-change（翻页）触发时 → handlePageChange() 直接调用 fetchList()，不走 handleSearch，因此不会把页码重置回第 1 页。（`callId`: database__productLib__c002__productLibList） → 结果：以 el-pagination 回写的当前页码加载对应页数据。 （`src/views/database/productLib/productLibList.vue#L304-L307`, `src/views/database/productLib/productLibList.vue#L281-L287`）
  2. 条件：仅在 @size-change（改每页条数）触发时 → handleSizeChange() 先把 query.page 置为 1（避免停留在越界页码），再调用 fetchList()。（`callId`: database__productLib__c002__productLibList） → 结果：以新条数从第 1 页重新加载列表。 （`src/views/database/productLib/productLibList.vue#L309-L313`, `src/common/mixins/commonMixins.js#L9`, `src/main.js#L63`）

### 通过更多搜索（动态字段条件）过滤列表（`flow_more_search`）
- **触发入口**：`more-search 组件的「搜索」按钮与字段值变更` / `@requestListBySearch="handleSearch"`（`src/views/database/productLib/productLibList.vue#L46-L53`, `src/components/util/moreSearch.vue#L413-L420`）
- **前置条件**：more-search 以 :list-type="19"、:sub-type="0"、:search-fields="searchFields"、:field-ids="columns" 挂载；组件内 requestListBySearch 以 _emitLocked + $nextTick 做去重，一次用户手势同一轮事件循环内最多向上抛一次
  1. 条件：无条件 → more-search 向上 emit requestListBySearch → 父级 handleSearch() 把 page 置 1 后 fetchList()，conditions 由 buildConditions() 把 searchFields 中的 optionId / keyword 非空字段转为 {fieldId, optionId, keyword, canVague} 一并发包。（`callId`: database__productLib__c002__productLibList） → 结果：按动态字段条件重新查询产品列表。 （`src/views/database/productLib/productLibList.vue#L46-L53`, `src/views/database/productLib/productLibList.vue#L266-L276`, `src/views/database/productLib/productLibList.vue#L298-L302`）

### 配置官网筛选条件并重载表头列（`flow_search_rule_vis`）
- **触发入口**：`「查询配置」按钮与「官网筛选配置」弹窗保存` / `@saved="loadColumns"`（`src/views/database/productLib/productLibList.vue#L58-L64`, `src/components/vis/searchRuleVis.vue#L3-L13`）
- **前置条件**：search-rule-vis 以 :subject-type="46"、:subject-id="'0'"、title="官网筛选配置"、:show-link="false" 挂载；showSearchSetting 默认为 true，组件渲染「查询配置」按钮；弹窗内 panel.save() 成功后才向外 emit saved
  1. 条件：仅在弹窗内保存成功后（panel.save() 返回真值） → searchRuleVis 向外 emit saved → 父级 loadColumns() 再次请求 /admin/listColumnConfig/getListColumns 并重建 columns。（`callId`: database__productLib__c001__productLibColumns） → 结果：筛选配置保存后表头列配置同步刷新，列表按新的列定义渲染。 （`src/views/database/productLib/productLibList.vue#L58-L64`, `src/components/vis/searchRuleVis.vue#L89-L94`, `src/views/database/productLib/productLibList.vue#L238-L245`）

### 审核通过或驳回待审核产品（`flow_audit`）
- **触发入口**：`「通过」/「驳回」` / `@click="openAudit(row, 1)" / @click="openAudit(row, -1)"`（`src/views/database/productLib/productLibList.vue#L114-L117`）
- **前置条件**：行数据 row.auditStatus === 0（「通过」「驳回」按钮的 v-if 条件）；通过时必须填写产品编号，驳回时必须填写驳回原因
  1. 条件：无条件 → openAudit(row, auditStatus) 组装 auditForm = {id: row.id, productName: row.productName, auditStatus, productNo: row.productNo || '', reason: ''} 并置 auditVisible = true，弹出标题为「审核通过」或「驳回产品」的对话框。 → 结果：弹窗按 auditForm.auditStatus 显示「产品编号」或「驳回原因」输入项，并回显产品名称。 （`src/views/database/productLib/productLibList.vue#L352-L361`, `src/views/database/productLib/productLibList.vue#L144-L152`）
  2. 条件：点「确定」时；auditStatus === 1 且 productNo 为空先提示「请填写产品编号」并 return，auditStatus === -1 且 reason 为空先提示「请填写驳回原因」并 return → submitAudit() 置 auditLoading = true 后调用 productLibAudit({id, auditStatus, productNo, reason})（POST /admin/productLib/audit）。（`callId`: database__productLib__c003__productLibAudit） → 结果：res.errno === 0 时提示「操作成功」、关闭弹窗并 fetchList() 刷新列表；errno !== 0 时提示 res.errmsg 或「审核失败」并保持弹窗打开。 （`src/views/database/productLib/productLibList.vue#L363-L391`, `src/views/database/productLib/productLibList.vue#L372-L377`, `src/views/database/productLib/productLibList.vue#L156`）

### 产品上线或下线（`flow_toggle_online`）
- **触发入口**：`{{ row.online ? '下线' : '上线' }}` / `@click="toggleOnline(row)"`（`src/views/database/productLib/productLibList.vue#L119-L121`）
- **前置条件**：row.auditStatus === 1（按钮 v-if 条件，仅审核通过的产品可上下线）
  1. 条件：无条件 → toggleOnline(row) 调用 productLibOnline({id: row.id, online: !row.online})（POST /admin/productLib/online），按当前行状态取反提交。（`callId`: database__productLib__c004__productLibOnline） → 结果：errno === 0 时提示「操作成功」并 fetchList() 刷新；否则提示 res.errmsg 或「上下线失败」且不刷新。 （`src/views/database/productLib/productLibList.vue#L393-L405`, `src/views/database/productLib/productLibList.vue#L395`）

### 产品置顶或取消置顶（`flow_toggle_top`）
- **触发入口**：`{{ row.onTop ? '取消置顶' : '置顶' }}` / `@click="toggleTop(row)"`（`src/views/database/productLib/productLibList.vue#L122-L124`）
- **前置条件**：row.auditStatus === 1（按钮 v-if 条件）
  1. 条件：无条件 → toggleTop(row) 调用 productLibTop({id: row.id, onTop: !row.onTop})（POST /admin/productLib/onTop），按当前行状态取反提交。（`callId`: database__productLib__c005__productLibTop） → 结果：errno === 0 时按原 row.onTop 提示「已取消置顶」或「已置顶」并 fetchList()（置顶改变后端排序，列表顺序随之更新）；否则提示 res.errmsg 或「置顶操作失败」。 （`src/views/database/productLib/productLibList.vue#L407-L420`, `src/views/database/productLib/productLibList.vue#L409`）

### 删除产品（`flow_remove`）
- **触发入口**：`「删除」` / `@click="remove(row)"`（`src/views/database/productLib/productLibList.vue#L125`）
- **前置条件**：二次确认 $confirm：row.online 为真时提示「该产品已上线，删除后将不在官网展示，确认删除？」，否则提示「确认删除该产品？」；用户取消确认时 .catch(() => {}) 静默忽略，不发请求
  1. 条件：仅在 $confirm 确认后 → remove(row) 在确认回调中调用 productLibDelete({id: row.id})（POST /admin/productLib/delete）。（`callId`: database__productLib__c006__productLibDelete） → 结果：errno === 0 时提示「已删除」并 fetchList() 刷新；否则提示 res.errmsg 或「删除失败」且不刷新。 （`src/views/database/productLib/productLibList.vue#L422-L437`, `src/views/database/productLib/productLibList.vue#L426`）

### 通过操作列表头齿轮自定义列表列（`flow_column_setting`）
- **触发入口**：`「操作」表头内的齿轮图标（el-icon-s-tools）` / `@click="openColumnSetting"`（`src/views/database/productLib/productLibList.vue#L103-L111`）
- **前置条件**：custom-table-column 以 only-use-dialog、:list-type="19"、:sub-type="0"、:subject-id="0" 挂载，只复用弹窗、不渲染自带入口按钮
  1. 条件：无条件 → openColumnSetting() 把 this.$refs.columnSetting.isVisible 置为 true，触发该组件 watch isVisible(newVal) 在 true 时初始化列配置并打开「列表自定义列」对话框（append-to-body，宽 560px）。 → 结果：弹出列设置对话框，可勾选显示列并拖拽排序。 （`src/views/database/productLib/productLibList.vue#L329-L331`, `src/views/database/productLib/productLibList.vue#L161-L168`, `src/components/table/CustomTableColumn.vue#L162-L173`）
  2. 条件：在 custom-table-column emit updateTableColumns 时：除弹窗保存成功（changeSetting → updateListColumns 成功后 initializeTableColumns(true)）外，组件 created 时以 initializeTableColumns(true) 初始化也会 emit 一次（首屏挂载即回写 columns，见 sideEffects） → handleTableColumns(list) 用回传的全量列覆盖 columns，并同样过滤 column.show !== false 且 column.prop !== 'onTop'。 → 结果：表格列即时更新；置顶列即使被勾选也不会渲染。 （`src/views/database/productLib/productLibList.vue#L325-L327`, `src/views/database/productLib/productLibList.vue#L161-L168`）

### 添加产品或编辑产品跳转（`flow_go_edit`）
- **触发入口**：`「添加产品」按钮 / 行内「编辑」` / `@click="goEdit()" / @click="goEdit(row)"`（`src/views/database/productLib/productLibList.vue#L66`, `src/views/database/productLib/productLibList.vue#L118`）
  1. 条件：无条件 → goEdit(row) 执行 $router.push({path: '/database/productLibEdit', query: row ? {id: row.id} : {}})：添加产品时不带 query，编辑时把行 id 作为 query 传给编辑页。 → 结果：跳转到编辑产品路由，目标页据此区分添加/编辑模式。 （`src/views/database/productLib/productLibList.vue#L439-L444`）

### 跳转字段设置页配置产品表单字段（`flow_go_field_setting`）
- **触发入口**：`「字段设置」` / `@click="goFieldSetting"`（`src/views/database/productLib/productLibList.vue#L65`）
  1. 条件：无条件 → goFieldSetting() 执行 $router.push({path: '/form/fieldIntegration', query: {tab: 'product'}})。 → 结果：进入表单字段集成页并定位到产品库标签（tab=product）。 （`src/views/database/productLib/productLibList.vue#L333-L335`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `database__productLib__c001__productLibColumns` | loadColumns | `GET /admin/listColumnConfig/getListColumns` | `28b6184f1251f94f894183338bd7037b376c5822241e4c4e5261ebd3b1454b87` | - | `src/views/database/productLib/productLibList.vue#L240` |
| `database__productLib__c002__productLibList` | fetchList | `POST /admin/productLib/list` | `cb93f8517ff4da5ff7369b0b10f50cdcf34a301389712c678f08d4965cfde349` | - | `src/views/database/productLib/productLibList.vue#L281-L287` |
| `database__productLib__c003__productLibAudit` | 确定 | `POST /admin/productLib/audit` | `face1ea55e1f3161f28931093891b551d8996591275e3305af61c029ec4e8474` | if (this.auditForm.auditStatus === 1 && !this.auditForm.productNo) { return this.$message.warning('请填写产品编号') ; if (this.auditForm.auditStatus === -1 && !this.auditForm.reason) {... | `src/views/database/productLib/productLibList.vue#L372-L377` |
| `database__productLib__c004__productLibOnline` | {{ row.online ? '下线' : '上线' }} | `POST /admin/productLib/online` | `11f2010b3506ae3c894915cd34ee0e1e7abb19525df5c11fabcc9cd604dd8909` | - | `src/views/database/productLib/productLibList.vue#L395` |
| `database__productLib__c005__productLibTop` | {{ row.onTop ? '取消置顶' : '置顶' }} | `POST /admin/productLib/onTop` | `d1071e3c8befd6679f080f67ae39875bfc9a7e157d85b85fbc8a1f32a57b7702` | - | `src/views/database/productLib/productLibList.vue#L409` |
| `database__productLib__c006__productLibDelete` | 删除 | `POST /admin/productLib/delete` | `b5cba538bf45fb2569eb20d0f87562314b8e2b6da0a2dceb65ea9cd7efe8d220` | - | `src/views/database/productLib/productLibList.vue#L426` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `database__productLib__c002__productLibList` | `data.list` | `list` | 是 | - | `src/views/database/productLib/productLibList.vue#L289` |
| `database__productLib__c002__productLibList` | `data.total` | `total` | 是 | - | `src/views/database/productLib/productLibList.vue#L290` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__util__moreSearch`（`src/components/util/moreSearch.vue`，确定性：`conditional`）
  - `comp__components__vis__searchRuleVis`（`src/components/vis/searchRuleVis.vue`，确定性：`confirmed`）
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
  - `comp__components__xhyTable__fieldTableColumn`（`src/components/xhyTable/fieldTableColumn.vue`，确定性：`confirmed`）
  - `comp__components__table__CustomTableColumn`（`src/components/table/CustomTableColumn.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `push` → `form__fieldIntegration`（参数：tab，`src/views/database/productLib/productLibList.vue#L334`）
  - `push` → `database__productLibEdit`（参数：无，`src/views/database/productLib/productLibList.vue#L440-L443`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__util__moreSearch`：工具栏挂载 more-search（listType=19）承担动态字段筛选，内部维护 searchFields 并在搜索/清空/变更时向父级 emit 重新查询。（`src/views/database/productLib/productLibList.vue#L46-L53`, `src/components/util/moreSearch.vue#L413-L420`）
- **[shared_component_open]** `comp__components__vis__searchRuleVis`：挂载「官网筛选配置」入口（subjectType=46、showLink=false），保存成功后通过 saved 事件触发 loadColumns 重新拉取列配置。（`src/views/database/productLib/productLibList.vue#L58-L64`, `src/components/vis/searchRuleVis.vue#L3-L13`）
- **[shared_component_open]** `comp__components__xhyTable__xhyTable`：列表主体使用 xhy-table（:loading / :data="list" / row-key="id"），列由 #column 插槽结合 columns 配置渲染，并包含固定右侧的操作列。（`src/views/database/productLib/productLibList.vue#L70-L129`）
- **[shared_component_open]** `comp__components__table__CustomTableColumn`：列设置弹窗由 custom-table-column（only-use-dialog）承载；组件 created 时即调用 initializeTableColumns(true)：经 getListColumns 自行请求 /admin/listColumnConfig/getListColumns，并在 forceServerUpdate 为真时 emit updateTableColumns（首屏挂载后父级 handleTableColumns 会被回写一次，与父级 loadColumns 同接口并发，后返回者生效）；弹窗保存成功后 changeSetting → updateListColumns → initializeTableColumns(true) 再 emit 一次。（`src/views/database/productLib/productLibList.vue#L161-L168`, `src/components/table/CustomTableColumn.vue#L11-L13`, `src/components/table/CustomTableColumn.vue#L190-L196`, `src/components/table/CustomTableColumn.vue#L269-L274`, `src/components/table/CustomTableColumn.vue#L311-L333`）
- **[vuex_write]** `Vuex:pageCommonState`：页面销毁时 pageStateMixin.beforeDestroy 按 needSetDataKeyMixin = ['activeTab', 'auditSub'] 把当前页签与二级筛选回写到 $store.state.pageCommonState[fullPath]，供下次进入还原。（`src/common/pageStateMixin.js#L22-L28`, `src/common/pageStateMixin.js#L35-L39`, `src/views/database/productLib/productLibList.vue#L228`）
- **[route_navigation]** `database__productLibEdit`：goEdit 以 $router.push 跳转 /database/productLibEdit，编辑时携带 query.id。（`src/views/database/productLib/productLibList.vue#L439-L444`）
- **[route_navigation]** `form__fieldIntegration`：goFieldSetting 以 $router.push 跳转 /form/fieldIntegration 并携带 query.tab=product。（`src/views/database/productLib/productLibList.vue#L333-L335`）

- **边界/异常**：点「确定」时 auditStatus === 1 且产品编号为空，或 auditStatus === -1 且驳回原因为空 → 分别提示「请填写产品编号」「请填写驳回原因」并直接 return，不发起审核请求。（`src/views/database/productLib/productLibList.vue#L363-L369`）
- **边界/异常**：审核/上下线/置顶/删除接口返回业务失败（res.errno !== 0） → http.json 不因业务 errno 自动 reject，页面显式判断后分别提示 res.errmsg 或「审核失败」「上下线失败」「置顶操作失败」「删除失败」，并 return 不刷新列表；errno 为 401/556 时全局响应拦截器还会触发会话过期处理（清会话、提示登录过期、1 秒后跳 /login）。（`src/views/database/productLib/productLibList.vue#L379-L382`, `src/views/database/productLib/productLibList.vue#L396-L399`, `src/views/database/productLib/productLibList.vue#L410-L413`, `src/views/database/productLib/productLibList.vue#L427-L430`）
- **边界/异常**：列配置接口 /admin/listColumnConfig/getListColumns 抛异常 → 页面 catch 只 console.error('获取产品库列配置失败')，columns 保持调用前的值（首屏失败时为空数组，表格只渲染固定操作列）；非 401/556 时全局 axios 响应拦截器已先弹「后台不能连接，请检查网络或联系协会易系统管理员」再 reject，401/556 则走会话过期处理（清会话、提示登录过期、1 秒后跳 /login）。（`src/views/database/productLib/productLibList.vue#L242-L244`）
- **边界/异常**：列配置返回 show === false 或 prop === 'onTop' 的列（含列设置里被勾选的置顶列） → 该列始终被过滤，不渲染到表格中；审核状态列统一走 statusText/statusTagType 映射（-1 已驳回 danger、0 待审核 warning、其余已通过 success）。（`src/views/database/productLib/productLibList.vue#L241`, `src/views/database/productLib/productLibList.vue#L326`, `src/views/database/productLib/productLibList.vue#L340-L350`）
- **边界/异常**：删除时在 $confirm 对话框点「取消」 → 确认 Promise 走 .catch(() => {}) 静默忽略，不发起 /admin/productLib/delete 请求。（`src/views/database/productLib/productLibList.vue#L424-L436`）
- **边界/异常**：列表接口请求抛异常 → 页面 catch 只 console.error('获取产品库列表失败')，list/total 保持上次值（首次为空），loading 在 finally 中复位为 false；非 401/556 时全局 axios 响应拦截器已先弹「后台不能连接，请检查网络或联系协会易系统管理员」再 reject，401/556 则走会话过期处理。（`src/views/database/productLib/productLibList.vue#L291-L295`）
- **边界/异常**：列表或列配置接口以 HTTP 200 返回业务失败（res.errno !== 0，不抛异常） → fetchList / loadColumns 都只判断异常、不判断 res.errno：按 res?.data 为空处理，list 被置空、total 归 0（不保留上次列表），columns 被清空，loading 仍在 finally 复位；页面无失败提示（errno 为 401/556 时由全局响应拦截器触发会话过期）。（`src/views/database/productLib/productLibList.vue#L278-L296`, `src/views/database/productLib/productLibList.vue#L238-L245`）
- **边界/异常**：入库时间字段为空 → formatTime(value) 返回 '—'，表格不显示空白单元格。（`src/views/database/productLib/productLibList.vue#L95-L97`, `src/views/database/productLib/productLibList.vue#L318-L320`）
- **边界/异常**：行数据 auditStatus === -1 且存在 rejectReason → 审核状态标签后额外渲染 el-icon-info 图标，鼠标悬浮以 el-tooltip 展示驳回原因；无驳回原因时不渲染该图标。（`src/views/database/productLib/productLibList.vue#L82-L89`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：more-search（内部关联 8 条接口，如 searchAbleFields / getDataList / previewStatFields）、search-rule-vis（/fieldSearch/*，subjectType=46）与 custom-table-column（加载走 getListColumns、保存走 updateListColumns）的数据加载与保存链路未在本页 callId 覆盖范围内展开；本页只覆盖父级对 requestListBySearch / saved / updateTableColumns 事件的响应。（`src/views/database/productLib/productLibList.vue#L46-L53`, `src/views/database/productLib/productLibList.vue#L58-L64`, `src/views/database/productLib/productLibList.vue#L161-L168`, `src/components/table/CustomTableColumn.vue#L190-L196`, `src/components/table/CustomTableColumn.vue#L269-L274`, `src/components/table/CustomTableColumn.vue#L311-L333`）
