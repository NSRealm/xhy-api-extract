# `/guest/practitionerList` — 用户管理 > 从业人员

- **`pageId`**：`guest__practitionerList` · **菜单域**：`guest` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/guest/practitioner/practitionerList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`, `FE-MIXIN-01`
- **源码证据**：`src/router/index.js#L1651-L1658`

## 一、页面概览

「从业人员」页（/guest/practitionerList）位于左侧导航「用户管理 -> 从业人员」，该 .vue 为 /guest/practitionerList 的路由组件本身（未传 props，subjectType 取默认值 1），另被 /guest/companyPractitionerWrapper（subjectType=1 + propCompanyId 按单位过滤）与 /guest/practiceCompanyList（subjectType=2 从业机构）以 props 复用，模板中还有 subjectType=3（未开启登记人员）分支但当前代码库无入口传入；表格与筛选列随 subjectType 变化。左侧菜单显隐由后端 res.path 重算 meta.hidden，但路由本身需登录后直达、未声明 meta.adminPerm，菜单未下发也不影响地址栏访问。页面核心能力是类型/状态筛选与更多搜索、批量移除与注销登记、行内审核（通过需二次确认、拒绝需填写理由）、小程序码生成刷新、评价导出与批量导出、批量导入，以及详情/评分/会籍/执业登记等跨页跳转。接口以 /admin/practitioner/userList、/companyList、/practitionerType/typeList、/auditPractitioner、/removePractitioner、/batchCancelRegistration、/batchAuditPractitioner、/exportUserList、/exportEvaluationList、/refreshQrCode 为主，列表与检索委托 xhy-table、more-search、field-table-column、custom-table-column、member-import、practitioner-search-config，会员卡片经全局抽屉 memberDrawer（toMember）打开。

## 二、四层权限与入口约束

- **访问入口**：左侧导航「用户管理 -> 从业人员」进入 /guest/practitionerList（路由直接渲染本组件、不传 props，subjectType 取默认值 1）；该组件同时被其它入口以 props 复用：/guest/companyPractitionerWrapper 传 subjectType=1 与 propCompanyId（按单位维度过滤从业人员），/guest/practiceCompanyList 传 subjectType=2（从业机构列表）；模板另有 subjectType=3（未开启登记人员）分支（「返回」按钮、新增时附加 affiliatedCompanyID），当前代码库未发现传入 3 的入口。
- **URL 参数**：registrationAuditStatus=年审状态：created 中读取 this.$route?.query?.registrationAuditStatus，当取值 !== undefined && !== null && !== '' 时 Number 化后预置到「年审状态」筛选（src/views/guest/practitioner/practitionerList.vue#L363-L366）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/guest/practitionerList`） · 静态隐藏：`False`
- 静态路由表只声明 meta.title=从业人员，未设置 meta.hidden、未设置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内（src/router/index.js#L1651-L1658）
- 左侧导航显隐由 permission.js 的 getAddRoute 按后端返回的角色路由重算：child.meta.hidden = child.meta.adminPerm ? getCurrentAdminLevel() < child.meta.adminPerm || !!child.meta.hidden : !checkPathExistence(role, route[i].path, path)（第 42-44 行）；后端下发 /guest/practitionerList 时左侧菜单显示，未下发时隐藏，该计算只作用于左侧导航树

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由 requiresLogin 为 true 且未列入放行清单：beforeEach 中 whiteList.includes(to.path) 不成立，且 !getShId() || !getAdminId() || !getAuthorization() 时直接 next({path: '/login'})（permission.js 第 158-168 行）
- 登录后动态路由全量 addRoutes 注册，beforeEach 只按登录态与 to.matched 上的 meta.adminPerm 拦截（第 170-178 行），不针对后端菜单路径做 URL 直达拦截；本路由未声明 meta.adminPerm，因此没有管理员级别门槛（physicalRoutePruningGates 为空）

### 2.3 页内控件门控（`uiElementGuards`）
- 类型下拉 el-select v-model="typeId" 常显，选项由 practiTypeList 渲染，@change="_search"（L9-L11）
- 「状态」筛选外层 div 为 v-if="subjectType === 2"，选项由 statusMap（已通过 1 / 待审核 0 / 已拒绝 -1）渲染（L16-L21）
- 「登记状态」筛选 v-if="subjectType === 1"，选项固定为 全部 / 正常(1) / 注销(0)（L24-L30）
- 「年审状态」筛选位于上一个 div 的 v-else 分支（即 subjectType !== 1 时渲染），选项为 全部 / 待审核(0) / 未通过(-1) / 已通过(1)（L32-L39）
- more-search 组件仅 v-if="subjectType === 1" 时挂载，并绑定 :list-type="6"、:sub-type="getSubType()"、:searchFields、:fieldIds="tableColumn"、:requestListMap（L47-L49）
- 「执业登记」按钮 v-if="subjectType === 1"（L51）
- 「添加从业{{subjectType !== 2 ? '人员' : '机构'}}」按钮常显，下拉项由 practiTypeList 渲染，下拉 command 绑 handleAddProfession、按钮 click 绑 handleAddProfessionWithCurrentType（L53-L64）
- 「更多功能」下拉 v-if="[1,2].includes(subjectType)"；其中「评价导出」「查询配置」「批量导出(条件跟随搜索)」为 v-if="subjectType === 1"（L71-L73），「评价设置」为 v-if="subjectType !== 2"（L74），「批量导入」为 v-if="[1, 2].includes(subjectType)" 且 command 按 subjectType === 1 ? 'batchImportPractitioner' : 'batchImportPractitionerCompany' 切换（L75-L80）
- 「返回」按钮 v-if="subjectType === 3"（L84）
- 批量操作条（xhy-table 的 #batch 插槽，勾选行后才渲染）：「批量移除」无额外 v-if，「注销登记」v-if="subjectType === 1"（L93-L94）
- 列渲染分支：v-if="subjectType === 2 && column.prop === 'companyName'" 时单位名渲染为可点击 span（@click.stop="openCompanyMemberCard(scope.row)"，空值显示 '—'）（L105-L108）；v-else-if="column.prop === 'auditStatus'" 按 scope.row.auditStatus === 0 显示「待审核」、=== -1 显示「已拒绝」、=== 1 显示「已通过」、else 显示 '—'（L110-L115）；v-else-if="column.prop === 'registrationAuditStatus'" 按 0/-1/1 显示「待审核」「未通过」「已通过」、else '—'（L116-L121）；v-else-if="column.prop === 'registrationStatus' && scope.row.hasOwnProperty('registrationStatus')" 时按真假显示「正常」/「注销」（L122-L124）
- 小程序码列 v-else-if="column.prop === 'qrCode'"：el-tooltip 的 :disabled="!scope.row.qrCode"，el-image v-if="scope.row.qrCode" 走 :src="scope.row.qrCode | cosW(120)"，无码时渲染「未生成」占位；刷新按钮 :loading="qrCodeRefreshingId === scope.row.id"，@click.stop="refreshPractitionerQrCodeRow(scope.row, scope.$index)"（L125-L165）
- 年审年份列 v-else-if="column.prop === 'registrationYear'"：v-if="scope.row.registrationYear" 显示「{{ scope.row.registrationYear }}年」，否则 '—'（L166-L169）；其余列统一委托 field-table-column（L171-L173）
- 表头列设置入口 custom-table-column v-if="typeId"，:list-type="6"、:sub-type="getSubType()"、:subject-id="typeId"，@updateTableColumns="updateTableColumns"（L183-L184）
- 行内「审核」下拉 v-if="subjectType === 2 && scope.row.auditStatus === 0"，下拉项命令为 1（通过）/ -1（拒绝）（L189-L195）；「详情」常显（L197）；「会籍」v-if="subjectType === 2"（L198）
- 「更多操作」popover 内：「评分」v-if="subjectType !== 2"（L206），「移除」v-if="Number(adminInfo.isAdmin) >= 2"（L207）
- 操作列宽度按 :width="subjectType === 2 ? 200 : 140" 切换（L178）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：9 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 9 条 xhy-api 后端接口契约，均受 org.springframework.security.web.authentication.AuthenticationFilter 与 com.shy.common.auth.filter.TokenAuthenticationManager 的 Bearer Token 校验；全局 Axios 封装在发包前自动注入 shId / branchId，并附加 sign（MD5 加签）与 signTimeStamp 请求头。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件（pageStateMixin 的 created 在组件自身 created 之前执行） → applied 的 pageStateMixin 在 created 中以 this.$route.fullPath 为 key 读取 Vuex pageCommonState 缓存，逐键用 `this[pageStateObjKey] = pageStateObj[pageStateObjKey] ?? this[pageStateObjKey]` 回填到同名 data；本页随后在 created 中把 needSetDataKeyMixin 设为 ['page','size','keyword','auditStatus','typeId','registrationStatus','registrationAuditStatus','moreSearchParams','sortField','sortType']，并在 beforeDestroy 时按这份键集合 commit PAGE_COMMON_STATE 写回缓存。；结果：从详情页或其它路由返回本页时沿用上次的分页、关键字、类型、状态与排序条件；本步不发起任何后端请求。 （证据：`src/common/pageStateMixin.js#L10-L20`, `src/common/pageStateMixin.js#L22-L27`, `src/common/pageStateMixin.js#L35-L39`, `src/views/guest/practitioner/practitionerList.vue#L293`, `src/views/guest/practitioner/practitionerList.vue#L376`）
2. **[created]** 条件：无条件（query 取值为 undefined / null / '' 时保留默认筛选值；propCompanyId 为空时不覆盖 companyId） → 读取 this.$route?.query?.registrationAuditStatus 预置「年审状态」，随后 await this.getTypeList()：把 subjectType 归一为 this.subjectType !== 2 ? 1 : 2，取 shId 后调用 practitionerTypeList 拉取从业类型下拉。（覆盖 `callId`: guest__practitionerList__c008__practitionerTypeList）；结果：填充 practiTypeList；res.errno !== 0 时仅 warning 提示，否则若 URL 残留的 typeId 不在返回列表中则回落为 this.practiTypeList[0]?.id || ''，并把首个类型的 evaluationFormId 记入 evaluationFormId 供「评分」跳转使用。 （证据：`src/views/guest/practitioner/practitionerList.vue#L360-L371`, `src/views/guest/practitioner/practitionerList.vue#L595-L611`）
3. **[created]** 条件：仅在 this.subjectType === 1 时 → 调用 setMoreSearchList() 初始化更多搜索的 requestListMap（本页为空对象，仅建立映射结构），为模板中 v-if="subjectType === 1" 的 more-search 组件准备搜索字段与请求映射。；结果：从业人员侧挂载「更多搜索」入口并展示已选条件计数；从业机构/未开启登记形态不挂载该组件。 （证据：`src/views/guest/practitioner/practitionerList.vue#L47-L49`, `src/views/guest/practitioner/practitionerList.vue#L372-L375`, `src/views/guest/practitioner/practitionerList.vue#L800-L806`）
4. **[created]** 条件：无条件 → await this.getListRequest()：组装 params{shId: this.$getShId(), page, size, keyword: this.keyword ?? null, companyId}；仅 this.subjectType === 2 时附加 auditStatus，仅 this.subjectType === 1 时 Object.assign 合并 moreSearchParams；typeId / registrationStatus / registrationAuditStatus 非空才附加；sortField && sortType 同时存在才附加排序；最后按 this.subjectType !== 2 ? await getPractitionerList(params) : await getPracticeCompanyList(params) 只发其中一个。（覆盖 `callId`: guest__practitionerList__c004__getPracticeCompanyList, guest__practitionerList__c005__getPractitionerList）；结果：写回 this.total 与 this.list 供 xhy-table 渲染；res.errno !== 0 时 warning 提示且不改写列表；成功后执行 `this.$refs.moreSearch && this.$refs.moreSearch.getSearchValNum()` 刷新更多搜索已选条数。首屏 4 步严格按源码顺序：状态还原 -> await getTypeList -> setMoreSearchList -> await getListRequest，相邻两次请求之间存在 await 串行，不存在并发发起。 （证据：`src/views/guest/practitioner/practitionerList.vue#L505-L545`, `src/views/guest/practitioner/practitionerList.vue#L88-L89`, `src/views/guest/practitioner/practitionerList.vue#L216-L218`）

## 四、用户核心交互流

### 按类型 / 状态 / 登记状态 / 年审状态与关键字筛选列表（`flow_filter_search`）
- **触发入口**：`类型下拉、状态下拉、登记状态下拉、年审状态下拉、关键字输入框` / `el-select @change="_search"；el-input @input="_search"`（`src/views/guest/practitioner/practitionerList.vue#L9-L11`, `src/views/guest/practitioner/practitionerList.vue#L44-L45`）
- **前置条件**：「状态」筛选仅 subjectType === 2 时渲染；「登记状态」v-if="subjectType === 1"；「年审状态」在 subjectType !== 1 的 v-else 分支渲染；类型下拉选项来自 practiTypeList，未取到类型时下拉为空
  1. 条件：无条件（_search 由 debounce 包装，连续输入只触发最后一次） → debounce 后的 _search 按传入 val 在 practiTypeList 中匹配类型并回填 evaluationFormId；this.subjectType === 1 时清空 moreSearchParams 与 searchFields；清空 sortField / sortType；this.page = 1；最后调用 this.getListRequest()。 → 结果：列表按新的筛选条件刷新并回到第 1 页；人员侧同时丢弃旧的多字段组合搜索条件与排序条件。 （`src/views/guest/practitioner/practitionerList.vue#L613-L627`, `src/views/guest/practitioner/practitionerList.vue#L513-L531`）

### 使用「更多搜索」做多字段组合查询（`flow_more_search`）
- **触发入口**：`更多搜索（弹层内选择字段与条件后确认）` / `more-search @requestListBySearch="requestListBySearch"`（`src/views/guest/practitioner/practitionerList.vue#L47-L49`）
- **前置条件**：仅 subjectType === 1 时该组件存在（v-if="subjectType === 1"）；搜索字段来自 searchFields，字段取值映射来自 requestListMap
  1. 条件：无条件（方法内先判断 this.subjectType !== 1 则直接 return） → requestListBySearch()：取 this.$refs.moreSearch?.getRequestMoreParams(this.searchFields || []) 得到 searchCondition 与该组件的 params，组装 this.moreSearchParams = { searchCondition, ...moreParams.params }；this.page = 1；调用 this.getListRequest()。 → 结果：组合搜索条件并入列表请求参数；请求返回后由 getSearchValNum() 更新「更多搜索」已选条件数。 （`src/views/guest/practitioner/practitionerList.vue#L808-L822`, `src/views/guest/practitioner/practitionerList.vue#L543-L544`）

### 表格排序与分页切换（`flow_sort_and_page`）
- **触发入口**：`表头排序列、分页器页码与每页条数` / `xhy-table @sort-change="handleSortChange"；el-pagination @current-change="getListRequest" @size-change="_search"`（`src/views/guest/practitioner/practitionerList.vue#L88-L89`, `src/views/guest/practitioner/practitionerList.vue#L216-L218`）
- **前置条件**：列可排序性被写死：updateTableColumns 中 item.sortable = item.prop === 'companyName' ? "custom" : false，其余列不排序
  1. 条件：无条件 → handleSortChange({ prop, order })：!order 时清空 sortField 与 sortType，否则 sortField = prop、sortType = order === 'ascending' ? 'asc' : 'desc'；随后 this.page = 1 并调用 this.getListRequest()。 → 结果：排序字段在 sortField && sortType 同时存在时附加进请求；表头箭头由 getRowClass 按 sortField 回填（命中列写 order，未命中列清空 order）。 （`src/views/guest/practitioner/practitionerList.vue#L829-L841`, `src/views/guest/practitioner/practitionerList.vue#L842-L852`, `src/views/guest/practitioner/practitionerList.vue#L410-L425`）
  2. 条件：无条件 → 分页器 current-change 直接调用 getListRequest()，size-change 调用 _search；page / size 已被 pageStateMixin 列入缓存键，翻页结果随页面缓存保留。 → 结果：按新的页码或每页条数重新请求列表。 （`src/views/guest/practitioner/practitionerList.vue#L216-L218`）

### 新增从业人员 / 从业机构（`flow_add_profession`）
- **触发入口**：`添加从业{{subjectType !== 2 ? '人员' : '机构'}} 按钮及其类型下拉项` / `@click="handleAddProfessionWithCurrentType"；el-dropdown @command="handleAddProfession"`（`src/views/guest/practitioner/practitionerList.vue#L53-L64`）
- **前置条件**：「添加从业」按钮路径（handleAddProfessionWithCurrentType）必须先选中类型（typeId 非空），否则提示「请先选择从业类型」；按钮路径的 typeId 必须能在 practiTypeList 中匹配到，否则提示「未找到对应的从业类型」；下拉项路径（el-dropdown @command）直接把所选 item 作为 command 传入，不做这两项校验
  1. 条件：无条件 → handleAddProfessionWithCurrentType()：if (!this.typeId) 提示「请先选择从业类型」并 return；再在 practiTypeList 中 find(item => item.id === this.typeId)，找不到提示「未找到对应的从业类型」，找到则转调 this.handleAddProfession(currentType)。 → 结果：把当前下拉选中的类型转换成与下拉项相同的入参，复用同一条新增跳转逻辑。 （`src/views/guest/practitioner/practitionerList.vue#L654-L669`）
  2. 条件：无条件 → handleAddProfession(item)：组装 query{typeId: item.id, formId: item.formId || ''}，if (this.subjectType === 3) query.affiliatedCompanyID = this.companyId，然后 this.$router.push 到 this.subjectType !== 2 ? '/guest/practitionerUpdate' : '/guest/practiceCompanyUpdate'。 → 结果：跳转到从业人员/从业机构新增页并携带类型 id 与登记表单 id；subjectType === 3 时额外携带所属单位 id。 （`src/views/guest/practitioner/practitionerList.vue#L642-L652`）

### 查看/编辑从业记录详情（`flow_view_detail`）
- **触发入口**：`详情` / `@click="updateUser(scope.row)"`（`src/views/guest/practitioner/practitionerList.vue#L197`）
  1. 条件：无条件 → updateUser(row = {})：query 先带 practitionerId: row.id；this.subjectType !== 2 时 row.subjectId 存在则补 userId，否则 row.subjectId 存在则补 companyId；再 push 到 this.subjectType !== 2 ? '/guest/practitionerUpdate' : '/guest/practiceCompanyUpdate'。 → 结果：进入编辑页并携带从业记录 id 与对应的用户/单位 id 用于回显。 （`src/views/guest/practitioner/practitionerList.vue#L671-L684`）

### 对从业人员发起评分（`flow_goto_review`）
- **触发入口**：`评分（更多操作 popover 内）` / `@click="gotoPersonalReview(scope.row)"`（`src/views/guest/practitioner/practitionerList.vue#L206`）
- **前置条件**：「评分」仅 v-if="subjectType !== 2" 时渲染
  1. 条件：无条件（!row.id 时提示「未选择从业人员」并终止） → gotoPersonalReview(row)：push /guest/personalReview，query 为 { practitionerId: row.id, username: encodeURIComponent(row.username), evaluationFormId: this.evaluationFormId || '' }。 → 结果：进入个人评价页并对用户名做 URL 编码；query.evaluationFormId 取自页面数据项 this.evaluationFormId —— created 阶段由 getTypeList 记为 practiTypeList[0] 的 evaluationFormId，之后用户改类型时由 _search 按所选类型刷新，因此首屏若经 pageStateMixin 还原了非首个类型的 typeId，这里带的仍是首个类型的 evaluationFormId。 （`src/views/guest/practitioner/practitionerList.vue#L706-L716`, `src/views/guest/practitioner/practitionerList.vue#L595-L611`）

### 跳转单位会籍信息（`flow_goto_membership`）
- **触发入口**：`会籍` / `@click="goMembership(scope.row)"`（`src/views/guest/practitioner/practitionerList.vue#L198`）
- **前置条件**：「会籍」仅 v-if="subjectType === 2"（从业机构列表）时渲染；row.memberId 必须非空，否则提示「该单位暂无会籍/会员信息」
  1. 条件：无条件（if (!row.memberId) 时提示并终止） → goMembership(row)：this.$router.push({ path: '/user/memberView', query: { id: row.memberId } })。 → 结果：进入会员视图页并按 memberId 定位该单位的会员/会籍信息。 （`src/views/guest/practitioner/practitionerList.vue#L395-L403`）

### 发起执业登记（`flow_practice_registration`）
- **触发入口**：`执业登记` / `@click="goPracticeRegistration()"`（`src/views/guest/practitioner/practitionerList.vue#L51`）
- **前置条件**：「执业登记」仅 v-if="subjectType === 1" 时渲染
  1. 条件：无条件 → goPracticeRegistration()：先 sessionStorage.setItem('practitionerChangeType', this.typeId) 记住当前类型，再 this.$router.push({ path: '/guest/practitionerChange' })。 → 结果：进入执业登记变更页，目标页通过 sessionStorage 读取当前从业类型。 （`src/views/guest/practitioner/practitionerList.vue#L404-L409`）

### 打开单位会员卡片抽屉（`flow_open_member_card`）
- **触发入口**：`单位名称列（可点击文本）` / `@click.stop="openCompanyMemberCard(scope.row)"`（`src/views/guest/practitioner/practitionerList.vue#L105-L108`）
- **前置条件**：仅 v-if="subjectType === 2 && column.prop === 'companyName'" 的列单元格绑定该点击；row.memberId 必须非空，否则提示「该单位暂无会员卡片」
  1. 条件：无条件（if (!row.memberId) 时提示并终止） → openCompanyMemberCard(row)：调用全局 mixin 注入的 this.drawerOpen({ type: 'toMember', idObj: { memberId: row.memberId } })，drawerOpen 在 $nextTick 后取 this.$refs.memberDrawer 并执行 openDrawer(idObj)。 → 结果：页面内声明的 <member-drawer ref="memberDrawer"> 抽屉打开，展示该单位会员卡片信息。 （`src/views/guest/practitioner/practitionerList.vue#L389-L394`, `src/views/guest/practitioner/practitionerList.vue#L242`, `src/common/mixins/commonMixins.js#L38-L58`）

### 生成/刷新从业小程序码（`flow_refresh_qrcode`）
- **触发入口**：`小程序码列刷新按钮（el-icon-refresh）` / `@click.stop="refreshPractitionerQrCodeRow(scope.row, scope.$index)"`（`src/views/guest/practitioner/practitionerList.vue#L153-L163`）
- **前置条件**：该列仅在 v-else-if="column.prop === 'qrCode'" 分支渲染，即列配置包含 qrCode 字段；按钮 :loading="qrCodeRefreshingId === scope.row.id"，同一行请求期间显示 loading
  1. 条件：无条件（if (!row || !row.id) 时直接 return，不发请求） → refreshPractitionerQrCodeRow(row, index)：置 this.qrCodeRefreshingId = row.id，await refreshPractitionerQrCode({ practitionerId: row.id })；res.errno !== 0 时 warning(res.errmsg || '刷新失败') 并 return；成功则取 res.data 作为新图地址，this.$set(this.list, index, { ...row, qrCode: url }) 并提示「小程序码已更新」；finally 中把 qrCodeRefreshingId 置回 null。（`callId`: guest__practitionerList__c012__refreshPractitionerQrCode） → 结果：该行小程序码缩略图立即换新，未生成状态切换为可预览大图（el-image preview-src-list）。 （`src/views/guest/practitioner/practitionerList.vue#L854-L869`, `src/views/guest/practitioner/practitionerList.vue#L125-L165`）

### 行内审核通过从业机构（`flow_row_audit_pass`）
- **触发入口**：`审核 -> 通过` / `el-dropdown @command="e => auditPractType(scope.row, scope.$index, e)"，下拉项 :command="1"`（`src/views/guest/practitioner/practitionerList.vue#L189-L195`）
- **前置条件**：「审核」下拉仅 v-if="subjectType === 2 && scope.row.auditStatus === 0" 时渲染（从业机构且待审核）；点击后先弹出 $confirm「您确定要通过该审核吗？」二次确认，取消则终止
  1. 条件：仅在 auditPractType 内部 status === 1（通过）时 → await this.$confirm(`您确定要通过该审核吗？`, '提示', {type: 'warning'}) 后调用 auditPractitioner({ id: item.id, auditStatus: status })，按 res.errno === 0 ? 'success' : 'warning' 提示 res.errmsg。（`callId`: guest__practitionerList__c006__auditPractitioner） → 结果：res.errno === 0 时用 this.list.splice(index, 1, { ...this.list[index], auditStatus: status }) 原地把该行状态改为已通过（不整表重查）。 （`src/views/guest/practitioner/practitionerList.vue#L547-L560`）

### 行内审核拒绝并填写拒绝理由（`flow_row_audit_reject`）
- **触发入口**：`审核 -> 拒绝，随后「填写拒绝理由」弹窗的「确 定」` / `el-dropdown @command 传 -1 进 else 分支；@click="confirmReject"`（`src/views/guest/practitioner/practitionerList.vue#L189-L195`, `src/views/guest/practitioner/practitionerList.vue#L262`）
- **前置条件**：「审核」下拉仅 v-if="subjectType === 2 && scope.row.auditStatus === 0" 时渲染；拒绝必须填写理由，理由为空时提示「请填写拒绝理由」且不发请求
  1. 条件：仅在 auditPractType 内部 status !== 1（拒绝）时 → 把 this.rejectForm.id = item.id、this.rejectForm.index = index 后置 this.rejectDialogVisible = true，打开「填写拒绝理由」弹窗（el-input type=textarea v-model="rejectForm.reason"，仅前端 required 规则）。 → 结果：弹窗出现，用户可填写理由或点「取 消」（rejectDialogVisible = false）放弃。 （`src/views/guest/practitioner/practitionerList.vue#L560-L565`, `src/views/guest/practitioner/practitionerList.vue#L245-L264`）
  2. 条件：仅在 this.rejectForm.reason 非空时继续（`if(!this.rejectForm.reason)` 则提示「请填写拒绝理由」并 return） → confirmReject()：调用 auditPractitioner({ id: this.rejectForm.id, auditStatus: -1, reason: this.rejectForm.reason })，按 res.errno === 0 ? 'success' : 'warning' 提示 res.errmsg。（`callId`: guest__practitionerList__c007__auditPractitioner） → 结果：res.errno === 0 时原地 splice 把该行 auditStatus 改为 -1、关闭弹窗并清空 rejectForm.reason。 （`src/views/guest/practitioner/practitionerList.vue#L568-L589`）

### 批量移除选中的从业记录（`flow_batch_remove`）
- **触发入口**：`批量移除（表格批量操作条）` / `@click="batchDelete"`（`src/views/guest/practitioner/practitionerList.vue#L93`）
- **前置条件**：必须先在表格中勾选行（selectedRowList 由 @selection-change 写入）；未勾选时批量操作条因 xhy-table 的 showBatch 为假而不渲染，batchDelete 内的「请选择要移除的人员」提示属方法级兜底；执行前弹出 $confirm「确认移除选中的人员?」，取消（catch 'cancel'）不报错
  1. 条件：仅在 this.selectedRowList.length 非 0 时继续 → await this.$confirm('确认移除选中的人员?', '提示', {confirmButtonText:'确定', cancelButtonText:'取消', type:'warning'}) 后调用 removePractitioner({ id: this.selectedRowList.map(row => row.id).join(',') })。（`callId`: guest__practitionerList__c001__removePractitioner） → 结果：提示「移除成功」，this.$refs.Table?.clearSelection() 清空勾选、selectedRowList 置空，并 await this.getListRequest() 重查当前页。 （`src/views/guest/practitioner/practitionerList.vue#L433-L455`）

### 批量注销从业人员的登记信息（`flow_batch_cancel_registration`）
- **触发入口**：`注销登记（表格批量操作条）` / `@click="batchCancelReg"`（`src/views/guest/practitioner/practitionerList.vue#L94`）
- **前置条件**：「注销登记」仅 v-if="subjectType === 1" 时渲染；必须勾选行；未勾选时批量操作条不渲染，batchCancelReg 内的「请选择要注销登记的人员」提示属方法级兜底；执行前弹出 $confirm「确认注销选中人员的登记信息?」
  1. 条件：仅在 this.selectedRowList.length 非 0 时继续 → await this.$confirm('确认注销选中人员的登记信息?', '提示', {confirmButtonText:'确定', cancelButtonText:'取消', type:'warning'}) 后调用 batchCancelRegistration({ practitionerIds: this.selectedRowList.map(row => row.id).join(',') })。（`callId`: guest__practitionerList__c002__batchCancelRegistration） → 结果：提示「注销登记成功」，清空勾选与 selectedRowList，并 await this.getListRequest() 重查列表以反映登记状态变化。 （`src/views/guest/practitioner/practitionerList.vue#L457-L479`）

### 批量审核选中的待审核记录（`flow_batch_audit`）
- **触发入口**：`批量审核弹窗内的「通过」/「拒绝」` / `@click="batchAudit(1)"（通过）/ @click="batchAudit(-1)"（拒绝）`（`src/views/guest/practitioner/practitionerList.vue#L221-L229`, `src/views/guest/practitioner/practitionerList.vue#L226-L227`）
- **前置条件**：batchAuditVis 需为 true 才会渲染该 dialog；但模板中唯一把 batchAuditVis 置 true 的入口（批量操作条「审核」，@click="clickBatchAudit()"）已被 HTML 注释，当前版本弹窗无可达入口；选中行中需存在 auditStatus === 0 的记录（toReviewedPractitionerList），clickBatchAudit 内 if (!this.toReviewedPractitionerList.length) 会提示「请先选择待审核的从业人员/机构」
  1. 条件：无条件（弹窗按钮触发，auditStatus 由按钮传 1 或 -1） → batchAudit(auditStatus)：let ids = this.toReviewedPractitionerList.map(item => item.id).join(',')，调用 batchAuditPractitioner({ ids, auditStatus })，then 回调中 res.errno === 0 时提示「审核成功」、clearSelection、getListRequest()，否则 warning(res.errmsg)；最后无条件把 batchAuditVis 置回 false。（`callId`: guest__practitionerList__c003__batchAuditPractitioner） → 结果：选中的待审核记录被批量置为通过或拒绝并刷新列表；前端仅提交选中行里 auditStatus === 0 的 id，未选择待审核行时 ids 为空串。 （`src/views/guest/practitioner/practitionerList.vue#L481-L498`, `src/views/guest/practitioner/practitionerList.vue#L383-L385`, `src/views/guest/practitioner/practitionerList.vue#L92`）

### 移除单条从业记录（`flow_remove_single`）
- **触发入口**：`移除（行内更多操作 popover 内）` / `@click="removePrac(scope.row)"`（`src/views/guest/practitioner/practitionerList.vue#L207`）
- **前置条件**：「移除」仅 v-if="Number(adminInfo.isAdmin) >= 2" 时渲染，管理员等级不足时按钮不渲染；执行前弹出 $confirm「确定要移除从业信息吗?」，取消不报错
  1. 条件：无条件 → removePrac(row = {})：await this.$confirm('确定要移除从业信息吗?', ...) 后调用 removePractitioner({ id: row.id, shId: this.$getShId() })。（`callId`: guest__practitionerList__c009__removePractitioner） → 结果：提示「移除成功」，随后 this.page = this.delUpdatePage({oldPage: this.page, data: this.list})（本页记录数 <= 删除条数且非首页时页码减 1）再调用 this.getListRequest()。 （`src/views/guest/practitioner/practitionerList.vue#L686-L704`, `src/common/mixins/commonMixins.js#L67-L73`）

### 导出评价数据（`flow_export_evaluation`）
- **触发入口**：`更多功能 -> 评价导出` / `el-dropdown @command="morePage"，下拉项 command="clickExport"`（`src/views/guest/practitioner/practitionerList.vue#L65-L82`）
- **前置条件**：该下拉项仅 v-if="subjectType === 1" 时渲染；「更多功能」下拉整体 v-if="[1,2].includes(subjectType)"
  1. 条件：无条件 → morePage('clickExport') 转调 clickExport()：组装 params{shId, typeId, auditStatus, keyword}；先 $notify({ title:'提示', message:'文件正在导出中.....', duration:0, type:'success' }) 持久提示，再 exportEvaluationList(params)。（`callId`: guest__practitionerList__c010__exportEvaluationList） → 结果：res.errno !== 0 时 warning(res.errmsg)；成功则 window.location.href = res.data 由浏览器下载导出文件，finally 中关闭「文件正在导出中」提示。 （`src/views/guest/practitioner/practitionerList.vue#L718-L734`, `src/views/guest/practitioner/practitionerList.vue#L736-L761`）

### 按当前筛选条件批量导出从业数据（`flow_batch_export`）
- **触发入口**：`更多功能 -> 批量导出(条件跟随搜索)` / `el-dropdown @command="morePage"，下拉项 command="batchExport"`（`src/views/guest/practitioner/practitionerList.vue#L65-L82`）
- **前置条件**：该下拉项仅 v-if="subjectType === 1" 时渲染；执行前弹出 $confirm「确定要导出当前筛选条件下的所有从业人员数据吗?」，catch 分支静默
  1. 条件：无条件 → morePage('batchExport') 转调 batchExportPractitioner()：$confirm 通过后组装 params{shId, auditStatus: this.auditStatus ?? null, keyword: this.keyword ?? null, companyId}；subjectType === 1 时合并 moreSearchParams；typeId 非空才附加；sortField && sortType 同时存在才附加排序；再调用 batchExportPractitioner(params)。（`callId`: guest__practitionerList__c011__batchExportPractitioner） → 结果：res.errno !== 0 时 warning(res.errmsg)，成功则 window.location.href = res.data 触发下载；导出条件跟随当前搜索与排序。 （`src/views/guest/practitioner/practitionerList.vue#L762-L793`）

### 批量导入从业人员 / 从业机构（`flow_batch_import`）
- **触发入口**：`更多功能 -> 批量导入` / `el-dropdown @command="morePage"，command 为 batchImportPractitioner 或 batchImportPractitionerCompany`（`src/views/guest/practitioner/practitionerList.vue#L75-L80`）
- **前置条件**：下拉项 v-if="[1, 2].includes(subjectType)"；subjectType === 1 时 command 为 batchImportPractitioner，否则为 batchImportPractitionerCompany
  1. 条件：无条件 → morePage(path) 按 path 分支：batchImportPractitioner -> this.$refs['practitioner-import'].clickImport()；batchImportPractitionerCompany -> this.$refs['practitionerCompany-import'].clickImport()，唤起对应 member-import 实例的导入流程。 → 结果：member-import 打开各自的导入弹窗（importType 分别为 practitioner / practitionerCompany），导入成功后触发 @importSuccess="_search" 重新检索列表。 （`src/views/guest/practitioner/practitionerList.vue#L723-L727`, `src/views/guest/practitioner/practitionerList.vue#L231-L240`）

### 打开从业查询配置（`flow_search_setting`）
- **触发入口**：`更多功能 -> 查询配置` / `el-dropdown @command="morePage"，下拉项 command="searchSetting"`（`src/views/guest/practitioner/practitionerList.vue#L72`）
- **前置条件**：该下拉项仅 v-if="subjectType === 1" 时渲染
  1. 条件：无条件 → morePage('searchSetting') 调用 this.$refs['practitionerSearchConfig'].open()，打开从业查询配置弹窗。 → 结果：practitioner-search-config 组件弹窗打开，其内部通过 globalConfig / updateGlobalConfig 读写查询配置（内部调用未在本页切片展开）。 （`src/views/guest/practitioner/practitionerList.vue#L721-L722`, `src/views/guest/practitioner/practitionerList.vue#L241`）

### 通过更多功能进入类型维护与评价设置（`flow_more_menu_navigation`）
- **触发入口**：`更多功能 -> 从业/机构类型、评价设置` / `el-dropdown @command="morePage"，命令 practitionerType / goToReviewSettings`（`src/views/guest/practitioner/practitionerList.vue#L70-L74`）
- **前置条件**：「更多功能」下拉整体 v-if="[1,2].includes(subjectType)"；「评价设置」下拉项 v-if="subjectType !== 2"；「从业/机构类型」文案按 subjectType !== 2 ? '从业' : '机构' 切换
  1. 条件：无条件 → morePage('practitionerType') 转调 practitionerType()：this.$router.push({ path: this.subjectType !== 2 ? '/guest/practitionerType' : '/guest/practiceCompanyType' })。 → 结果：进入从业类型（人员类型）或机构类型维护页，与本页共用同一套类型数据。 （`src/views/guest/practitioner/practitionerList.vue#L630-L634`, `src/views/guest/practitioner/practitionerList.vue#L731-L733`）
  2. 条件：无条件 → morePage('goToReviewSettings') 转调 goToReviewSettings()：this.$router.push({ path: '/guest/reviewSettings' })。 → 结果：进入评价设置页配置评价相关参数。 （`src/views/guest/practitioner/practitionerList.vue#L636-L640`, `src/views/guest/practitioner/practitionerList.vue#L729-L730`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/guest/practitioner/practitionerList.vue#L84`）
- **前置条件**：「返回」按钮仅 v-if="subjectType === 3"（未开启登记的从业人员形态）时渲染；当前仓库未发现传入 subjectType=3 的父级，故该按钮在本仓库内实际不可达，此流程保留为组件以 3 复用时的行为说明
  1. 条件：无条件 → returnBack()：调用 this.$router.go(-1) 返回上一页（浏览器历史回退），页面缓存由 pageStateMixin 的 beforeDestroy 写回。 → 结果：回退到进入本页前的路由；筛选与分页状态通过 Vuex pageCommonState 缓存保留。 （`src/views/guest/practitioner/practitionerList.vue#L824-L827`, `src/views/guest/practitioner/practitionerList.vue#L84`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `guest__practitionerList__c001__removePractitioner` | 批量移除 | `POST /admin/practitioner/removePractitioner` | `763b944679630b1145c7bdda0a256cc55e60b6a84da353351055ac1664a9c665` | if (!this.selectedRowList.length) { return this.$message.warning('请选择要移除的人员'); } | `src/views/guest/practitioner/practitionerList.vue#L445-L447` |
| `guest__practitionerList__c002__batchCancelRegistration` | 注销登记 | `POST /admin/practitioner/batchCancelRegistration` | `d418f5cd7b8d1a43880553080941f66beb736014a76128a85a38290718287111` | if (!this.selectedRowList.length) { return this.$message.warning('请选择要注销登记的人员'); } | `src/views/guest/practitioner/practitionerList.vue#L469-L471` |
| `guest__practitionerList__c003__batchAuditPractitioner` | 通过 | `POST /admin/practitioner/batchAuditPractitioner` | `UNMATCHED_FRONTEND_ONLY` | - | `src/views/guest/practitioner/practitionerList.vue#L485-L488` |
| `guest__practitionerList__c004__getPracticeCompanyList` | getListRequest | `GET /admin/practitioner/companyList` | `1f6b9b7e8b3cbe813aaf90fc38487952157570aaa20adbf5491f05ced730b8c1` | - | `src/views/guest/practitioner/practitionerList.vue#L534` |
| `guest__practitionerList__c005__getPractitionerList` | getListRequest | `POST /admin/practitioner/userList` | `581340787a820123611bca55a0e4424f3ceb2bf7b7866a2f3b8146c55f7add54` | - | `src/views/guest/practitioner/practitionerList.vue#L534` |
| `guest__practitionerList__c006__auditPractitioner` | auditPractType | `POST /admin/practitioner/auditPractitioner` | `81148d76f3e5a8803f57c366d319647d2bdca143dee45254bf9d0d772b98a122` | if (status === 1) | `src/views/guest/practitioner/practitionerList.vue#L552` |
| `guest__practitionerList__c007__auditPractitioner` | 确 定 | `POST /admin/practitioner/auditPractitioner` | `81148d76f3e5a8803f57c366d319647d2bdca143dee45254bf9d0d772b98a122` | if(!this.rejectForm.reason) { return this.$message.warning('请填写拒绝理由'); } | `src/views/guest/practitioner/practitionerList.vue#L574-L578` |
| `guest__practitionerList__c008__practitionerTypeList` | getTypeList | `GET /admin/practitionerType/typeList` | `8218eb4b2af1f66d47e2fe8afbc53aebfae55487a8cd164c4e2d577693595244` | - | `src/views/guest/practitioner/practitionerList.vue#L601` |
| `guest__practitionerList__c009__removePractitioner` | 移除 | `POST /admin/practitioner/removePractitioner` | `763b944679630b1145c7bdda0a256cc55e60b6a84da353351055ac1664a9c665` | - | `src/views/guest/practitioner/practitionerList.vue#L694-L697` |
| `guest__practitionerList__c010__exportEvaluationList` | clickExport | `GET /admin/practitioner/exportEvaluationList` | `ea7f52245c7c16f8a9ce3a9c9078eb060aff4e03c8b1985c5035e5f6f74e9ca3` | - | `src/views/guest/practitioner/practitionerList.vue#L750` |
| `guest__practitionerList__c011__batchExportPractitioner` | batchExportPractitioner | `POST /admin/practitioner/exportUserList` | `abe72384d7a953d6987443b0c66a8c51b82312b915d5e4afb00ec1749401feff` | - | `src/views/guest/practitioner/practitionerList.vue#L788` |
| `guest__practitionerList__c012__refreshPractitionerQrCode` | el-button | `POST /admin/practitioner/refreshQrCode` | `04a24c08dd40f056c62cdff5a3026ad8c069678b8b0bdd52d0b041aa8cce00b7` | if (!row \|\| !row.id) return | `src/views/guest/practitioner/practitionerList.vue#L858` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__util__moreSearch`（`src/components/util/moreSearch.vue`，确定性：`conditional`）
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
  - `comp__components__xhyTable__fieldTableColumn`（`src/components/xhyTable/fieldTableColumn.vue`，确定性：`conditional`）
  - `comp__components__table__CustomTableColumn`（`src/components/table/CustomTableColumn.vue`，确定性：`conditional`）
  - `comp__components__memberImport__memberImport`（`src/components/memberImport/memberImport.vue`，确定性：`conditional`）
  - `comp__views__guest__practitioner__practitionerSearchConfig`（`src/views/guest/practitioner/practitionerSearchConfig.vue`，确定性：`conditional`）
- **调用全局抽屉**：`toMember` -> `comp__components__xhyDrawer__memberDrawer`
- **跨页跳转**：
  - `push` → `user__memberView`（参数：id，`src/views/guest/practitioner/practitionerList.vue#L399-L402`）
  - `push` → `guest__practitionerChange`（参数：无，`src/views/guest/practitioner/practitionerList.vue#L406-L408`）
  - `push` → `this.subjectType !== 2 ? '/guest/practitionerType' : '/guest/practiceCompanyType'`（参数：无，`src/views/guest/practitioner/practitionerList.vue#L631-L633`）
  - `push` → `guest__reviewSettings`（参数：无，`src/views/guest/practitioner/practitionerList.vue#L637-L639`）
  - `push` → `this.subjectType !== 2 ? '/guest/practitionerUpdate' : '/guest/practiceCompanyUpdate'`（参数：typeId, formId, affiliatedCompanyID，`src/views/guest/practitioner/practitionerList.vue#L648-L651`）
  - `push` → `this.subjectType !== 2 ? '/guest/practitionerUpdate' : '/guest/practiceCompanyUpdate'`（参数：practitionerId, userId, companyId，`src/views/guest/practitioner/practitionerList.vue#L680-L683`）
  - `push` → `guest__personalReview`（参数：practitionerId, username, evaluationFormId，`src/views/guest/practitioner/practitionerList.vue#L708-L715`）
  - `go` → `-1`（参数：无，`src/views/guest/practitioner/practitionerList.vue#L826`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyTable__xhyTable`：列表主体委托 xhy-table，:data="list"、:row-key="row => row.id"、:loading、@selection-change="handleSelectionChange"、@sort-change="handleSortChange"、:header-cell-style="getRowClass"，并通过 #batch 插槽渲染批量移除/注销登记（该插槽仅在 xhy-table 的 selectedRows 非空时渲染）、#column 插槽渲染动态列与操作列。（`src/views/guest/practitioner/practitionerList.vue#L88-L214`）
- **[shared_component_open]** `comp__components__util__moreSearch`：仅 subjectType === 1 时挂载多字段组合搜索组件，:list-type="6"、:sub-type="getSubType()"，通过 @requestListBySearch 回传条件，并向 getSearchValNum() 查询已选条件数。（`src/views/guest/practitioner/practitionerList.vue#L47-L49`, `src/views/guest/practitioner/practitionerList.vue#L543-L544`）
- **[shared_component_open]** `comp__components__xhyTable__fieldTableColumn`：除 companyName / auditStatus / registrationAuditStatus / registrationStatus / qrCode / registrationYear 外的列统一交给 field-table-column 渲染（collapse-multi-files），其内部单元格格式化逻辑未在本页展开。（`src/views/guest/practitioner/practitionerList.vue#L171-L173`）
- **[shared_component_open]** `comp__components__table__CustomTableColumn`：操作列表头的列设置入口，仅 v-if="typeId" 时渲染；@updateTableColumns="updateTableColumns" 回写列配置，回写时 subjectType !== 2 过滤掉 auditStatus 列，并把可排序性写死为 item.prop === 'companyName' ? "custom" : false。（`src/views/guest/practitioner/practitionerList.vue#L183-L184`, `src/views/guest/practitioner/practitionerList.vue#L410-L425`）
- **[shared_component_open]** `comp__components__memberImport__memberImport`：页面常驻两个 member-import 实例（importType=practitionerCompany 与 practitioner），由「更多功能 -> 批量导入」调用其 clickImport() 打开导入弹窗，导入成功后 @importSuccess="_search" 触发列表重查。（`src/views/guest/practitioner/practitionerList.vue#L231-L240`, `src/views/guest/practitioner/practitionerList.vue#L723-L727`）
- **[shared_component_open]** `comp__views__guest__practitioner__practitionerSearchConfig`：页面常驻 practitioner-search-config，由「更多功能 -> 查询配置」调用 open() 打开；组件内部的 globalConfig / updateGlobalConfig 调用不在本页切片内。（`src/views/guest/practitioner/practitionerList.vue#L241`, `src/views/guest/practitioner/practitionerList.vue#L721-L722`）
- **[shared_component_open]** `comp__components__xhyDrawer__memberDrawer`：页面声明 <member-drawer ref="memberDrawer">，点击单位名称时通过全局 mixin 的 drawerOpen({type:'toMember', idObj:{memberId}}) 在 $nextTick 后取该 ref 并调用 openDrawer 打开会员卡片抽屉（drawerType=toMember）。（`src/views/guest/practitioner/practitionerList.vue#L242`, `src/views/guest/practitioner/practitionerList.vue#L389-L394`, `src/common/mixins/commonMixins.js#L38-L58`）
- **[storage_write]** `sessionStorage:practitionerChangeType`：「执业登记」按钮先把当前 typeId 写入 sessionStorage 键 practitionerChangeType，再跳转 /guest/practitionerChange，供目标页读取当前从业类型。（`src/views/guest/practitioner/practitionerList.vue#L404-L408`）
- **[file_export]** `/admin/practitioner/exportEvaluationList`：评价导出：先挂 duration:0 的持久通知「文件正在导出中.....」，接口返回成功后以 window.location.href = res.data 触发浏览器下载，finally 中移除通知。（`src/views/guest/practitioner/practitionerList.vue#L736-L761`）
- **[file_export]** `/admin/practitioner/exportUserList`：批量导出：$confirm 确认后按当前筛选与排序条件请求导出，成功后 window.location.href = res.data 触发浏览器下载。（`src/views/guest/practitioner/practitionerList.vue#L762-L793`）
- **[vuex_write]** `Vuex:pageCommonState`：pageStateMixin 在 beforeDestroy 中按 needSetDataKeyMixin（page/size/keyword/auditStatus/typeId/registrationStatus/registrationAuditStatus/moreSearchParams/sortField/sortType）收集当前值并 commit PAGE_COMMON_STATE，以 $route.fullPath 为 key 缓存页面筛选态。（`src/common/pageStateMixin.js#L22-L27`, `src/common/pageStateMixin.js#L35-L39`, `src/views/guest/practitioner/practitionerList.vue#L376`）

- **边界/异常**：未勾选任何行时批量操作条本身不渲染（xhy-table 的 showBatch = selectedRows.length && $slots.batch.length），正常 UI 点不到「批量移除」；仅在方法级兜底调用 batchDelete 且 selectedRowList 为空时 → if (!this.selectedRowList.length) 时提示「请选择要移除的人员」并直接 return，不发起 /admin/practitioner/removePractitioner 请求。（`src/views/guest/practitioner/practitionerList.vue#L433-L436`, `src/components/xhyTable/xhyTable.vue#L4-L6`, `src/components/xhyTable/xhyTable.vue#L41-L44`）
- **边界/异常**：未勾选任何行时批量操作条不渲染，正常 UI 点不到「注销登记」；批量审核入口已被 HTML 注释、当前无 UI 能打开其弹窗 → 方法级兜底调用 batchCancelReg 且 selectedRowList 为空时提示「请选择要注销登记的人员」；方法级调用 clickBatchAudit 且选中的 auditStatus === 0 记录为空时提示「请先选择待审核的从业人员/机构」；二者都直接返回、不发请求，批量审核弹窗还需 batchAuditVis 已打开才渲染而当前无 UI 入口能把它置 true；「批量导入」只是打开 member-import 导入弹窗，不校验勾选，与上述守卫无关。（`src/views/guest/practitioner/practitionerList.vue#L457-L460`, `src/views/guest/practitioner/practitionerList.vue#L427-L432`, `src/components/xhyTable/xhyTable.vue#L4-L6`）
- **边界/异常**：当前管理员等级 Number(adminInfo.isAdmin) < 2 → 行内「移除」按钮不在 popover 中渲染（无入口），单条移除不可执行；「批量移除」不受该管理员等级限制，但同样需先勾选行、批量操作条才会出现。（`src/views/guest/practitioner/practitionerList.vue#L203-L209`, `src/views/guest/practitioner/practitionerList.vue#L93`）
- **边界/异常**：从业机构行 auditStatus !== 0（已通过或已拒绝） → 行内「审核」下拉不渲染，无法再次通过/拒绝；状态只能通过「待审核/已拒绝/已通过」列文本查看。（`src/views/guest/practitioner/practitionerList.vue#L110-L115`, `src/views/guest/practitioner/practitionerList.vue#L189`）
- **边界/异常**：点击「会籍」或单位名称时 row.memberId 为空 → 分别提示「该单位暂无会籍/会员信息」与「该单位暂无会员卡片」，既不跳转也不打开会员抽屉。（`src/views/guest/practitioner/practitionerList.vue#L395-L398`, `src/views/guest/practitioner/practitionerList.vue#L389-L392`）
- **边界/异常**：拒绝审核时未填写理由直接点「确 定」 → if(!this.rejectForm.reason) 时提示「请填写拒绝理由」并 return，不发起 /admin/practitioner/auditPractitioner 请求，弹窗保持打开。（`src/views/guest/practitioner/practitionerList.vue#L568-L573`）
- **边界/异常**：刷新小程序码时 row 为空或缺少 id → if (!row || !row.id) return 静默返回，不置 loading、不发请求。（`src/views/guest/practitioner/practitionerList.vue#L854-L856`）
- **边界/异常**：列表接口返回 res.errno !== 0 → this.loading 复位后 $message.warning(res.errmsg)，不改写 total / list，表格保留上一次数据。（`src/views/guest/practitioner/practitionerList.vue#L533-L541`）
- **边界/异常**：URL 中残留的 typeId 已不在 /admin/practitionerType/typeList 返回的从业类型列表内（该类型登记被关闭） → 回落为 this.practiTypeList[0]?.id || ''，避免下拉停在不存在的选项上把列表筛空。（`src/views/guest/practitioner/practitionerList.vue#L604-L611`）
- **边界/异常**：页面以人员形态（subjectType !== 2）运行而 this.auditStatus 仍有旧值（源码注释提到的 URL 残留参数场景；本页 created 只从 $route.query 读 registrationAuditStatus，并未读取 auditStatus） → getListRequest 只在 subjectType === 2 时附加 auditStatus，人员侧不再传该参数（模板侧的「状态」筛选也已隐藏），避免旧值把列表筛空。（`src/views/guest/practitioner/practitionerList.vue#L513-L521`, `src/views/guest/practitioner/practitionerList.vue#L12-L22`）
- **边界/异常**：clickBatchAudit 方法：模板中唯一的入口（批量操作条上的「审核」span）已被 HTML 注释 → this.batchAuditVis 无法由任何 UI 置为 true，「批量审核」el-dialog 及其「通过」/「拒绝」按钮无入口、不可达，属死代码；点击逻辑中「请先选择待审核的从业人员/机构」提示也因此不会被触发。（`src/views/guest/practitioner/practitionerList.vue#L92`, `src/views/guest/practitioner/practitionerList.vue#L427-L432`, `src/views/guest/practitioner/practitionerList.vue#L221-L229`）
- **边界/异常**：导出接口返回 res.errno !== 0 → 评价导出与批量导出都只 warning(res.errmsg) 后 return，不执行 window.location.href 下载，避免把错误页当文件下载。（`src/views/guest/practitioner/practitionerList.vue#L750-L752`, `src/views/guest/practitioner/practitionerList.vue#L788-L790`）
- **边界/异常**：批量移除 / 单条移除 / 注销登记接口返回业务失败（removePractitioner 与 batchCancelRegistration 在 api 层包了 http.resFn） → http.resFn 先统一 warning(res.errmsg) 再 reject；三个方法内的 try/catch 捕获该 rejection，仅当 e !== 'cancel' 时 console.error，不重试也不复位任何状态；await 之后的「移除成功」「注销登记成功」提示、clearSelection()、selectedRowList 置空与 getListRequest() 重查都不会执行。（`src/views/guest/practitioner/practitionerList.vue#L438-L455`, `src/views/guest/practitioner/practitionerList.vue#L462-L479`, `src/views/guest/practitioner/practitionerList.vue#L687-L703`, `src/api/practitioner.js#L123-L129`）
- **边界/异常**：列表 / 类型 / 审核 / 导出接口发生网络或技术性错误（axios 层 reject，而非业务 errno !== 0） → getListRequest 没有 try/finally：await 抛错时 this.loading 停在 true 不会被复位，created 中的 await 还会把错误抛成未捕获 rejection；auditPractType（含 $confirm 被取消时以 'cancel' reject）、confirmReject、clickExport 均无 catch，batchExportPractitioner 只给 $confirm 链挂了 catch、内层导出请求未挂 catch，同样产生未捕获 rejection；导出的持久通知会由 finally 关闭；refreshPractitionerQrCodeRow 只写 finally，先复位 qrCodeRefreshingId 再把 rejection 抛出。（`src/views/guest/practitioner/practitionerList.vue#L533-L536`, `src/views/guest/practitioner/practitionerList.vue#L360-L379`, `src/views/guest/practitioner/practitionerList.vue#L548-L553`, `src/views/guest/practitioner/practitionerList.vue#L574-L578`, `src/views/guest/practitioner/practitionerList.vue#L750-L759`, `src/views/guest/practitioner/practitionerList.vue#L788-L791`, `src/views/guest/practitioner/practitionerList.vue#L854-L868`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：本页检索与表格能力大量委托共享组件：more-search（8 个内部接口：getPhoneArea/regionList/searchAbleFields/classificationList/getDataList/branchList/previewStatFields 等）、member-import（12 个内部接口，含导入模板与导入校验）、practitioner-search-config（globalConfig/updateGlobalConfig）、CustomTableColumn（updateListColumns）、field-table-column；这些组件内部交互与请求细节未在本页入口切片展开，本页只覆盖 open / clickImport / getSearchValNum / getRequestMoreParams / updateTableColumns 等调用入口。（`src/views/guest/practitioner/practitionerList.vue#L47-L49`, `src/views/guest/practitioner/practitionerList.vue#L183-L184`, `src/views/guest/practitioner/practitionerList.vue#L231-L241`）
- **[runtime_dependent]**（`refId=None`）：本页组件在当前分析仓库（console-main/console）内的实例化入口共三处：路由 /guest/practitionerList 直接渲染（subjectType 默认 1）、/guest/companyPractitionerWrapper（subjectType=1 + propCompanyId 按单位过滤）、/guest/practiceCompanyList（subjectType=2 从业机构）；subjectType / propCompanyId 决定筛选列、按钮与请求分支，而 subjectType=3（未开启登记人员）分支只存在于模板与新增跳转参数中，当前未发现传入 3 的父级。（`src/views/guest/practitioner/practitionerList.vue#L295-L306`, `src/views/guest/practitioner/practitionerList.vue#L513-L521`）
