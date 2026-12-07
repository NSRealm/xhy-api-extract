# `/settled/settledMemberApply` — 商会入驻 > 企业入驻审核

- **`pageId`**：`settled__settledMemberApply` · **菜单域**：`settled` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/settled/settledMember/settledMemberApply.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L2537-L2544`

## 一、页面概览

「企业入驻审核」页（/settled/settledMemberApply，菜单路径「商会入驻 -> 企业入驻审核」）自身无取数与交互逻辑，模板只渲染共享审核组件 join-review（comp__views__member__audit__joinReview）并固定传入 :apply-type="12"。列表、筛选、去审核与申请表等能力全部在 join-review 内部：其 created 先读取 Vuex 缓存的分页筛选状态，再并发发起变更审核角标与流程节点请求、并在本地组装分会下拉（getBranchList 不发请求），await 申请类型后调用 /admin/apply_user/list（applyType=12）渲染审核表格。左侧菜单显隐由 permission.js 第 42–44 行按后端 res.path 动态重算，本路由无 meta.adminPerm，登录后可用 URL 直达。页内「入驻申请配置」跳转 /user/setJoinEx，审核状态入口跳转 /user/AuditUser；业务接口鉴权由被挂载组件发起的请求承担。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「商会入驻 -> 企业入驻审核」进入 /settled/settledMemberApply；本路由为 asyncRouterMap 动态路由，非 iframe 入口、无白名单直达入口，已登录管理员也可直接在地址栏输入该 URL 访问。
- **URL 参数**：本页不读取 $route.query / $route.params；审核类型由 <join-review :apply-type="12"> 以 prop 形式固定注入（applyType 默认 0，本页恒为 12）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/settled/settledMemberApply`） · 静态隐藏：`False`
- 路由记录只声明 meta.title（「企业入驻审核」，src/router/index.js 第 2537–2544 行），未配置 meta.adminPerm，也未静态隐藏（hiddenInMenu: false / staticHidden: false），未命中任何硬编码隐藏名单。
- 左侧菜单显隐在 src/permission.js 第 42–44 行按后端 ChamberDetail 返回的 res.path 逐项重算：child.meta.hidden = child.meta.adminPerm ? getCurrentAdminLevel() < child.meta.adminPerm || !!child.meta.hidden : !checkPathExistence(role, route[i].path, path)——后端返回 /settled/settledMemberApply 时左侧菜单显示，未返回时隐藏，父级「商会入驻」的 hidden 由子级是否全部隐藏回推（第 45–49 行）。
- 该重算只落到 meta.hidden（导航/页签展示层），不参与路由注册，也不改变 URL 直达结果。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 whiteList 内，src/permission.js 第 158 行的白名单直行分支（if (whiteList.includes(to.path)) return next()）不适用于本页。
- 未登录（缺 shId / adminId / Authorization）时被重定向到 /login（src/permission.js 第 160–168 行），因此本页必须在登录态下访问。
- 登录后由 loadChamberRoutes 拉取协会详情并 router.addRoutes 全量注册动态路由；beforeEach 仅在 to.matched.find(record => record.meta?.adminPerm) 命中且 getCurrentAdminLevel() 低于该级别时重定向 /dashboard/home（第 170–178 行），本路由无 adminPerm，故登录后 URL 直达不受后端菜单路径与 adminPerm 限制。
- 无 proRouter 物理裁剪门槛（physicalRoutePruningGates: []），动态路由注册结果与菜单显隐相互独立。

### 2.3 页内控件门控（`uiElementGuards`）
- 本页自身模板只有 <div><join-review :apply-type="12"></join-review></div>，没有任何 v-if / v-show / 权限指令，全部显隐与禁用条件都由 join-review 内部承担。
- 因 applyType === 12，右上角除「重置」按钮外只渲染「入驻申请配置」按钮（v-if="applyType === 12"）；applyType === 0 && !branchType 时才出现的「更多操作」下拉（入会字段配置、导出申请记录、公函设置等）在本页不渲染。
- 顶部「总数：{{ num || 0 }}/{{ notAuditCount || 0 }}」；审核状态下拉固定五个选项：0 待审核、1 已通过、2 已拒绝、-1 已关闭、3 已忽略。
- 「筛选」按钮 @click="toggleAdvancedSearch" 切换 v-show="showAdvancedSearch" 的高级筛选面板，面板内含四项：「流程节点」applyNodeId（clearable filterable，@change="requestList"）、「审核时间」daterange（@change="seachByAudit"）、「分支机构」branchId（v-if="!branchIdMixin && haveBranch"，@change="handleChangeBranch"：置 page=1 后 requestList）与「申请类型」applyTypeId（选项为 filteredApplyTypeList，@change="changeApplyType"：回填 memberType、清空 applyNodeId、按 applyType: 11 重拉流程节点并 seachByAudit）。
- 行内入口：审核状态列仅当 scope.row.applyStatus === 10 && [0, 3].includes(scope.row.auditStatus) && scope.row.processUserBo 时渲染，且只有 hasCurUser(scope.row.processUserBo.userIds) 为真才可点击跳转；「查看」按钮恒显；「审核记录」仅 scope.row.processUserBo 存在时渲染；「结束流程」需 v-perm="'joinReview.endProcess'" && scope.row.processId && scope.row.applyStatus !== 99 && !branchIdMixin && !branchType；「关闭」需 !scope.row.processId && scope.row.applyStatus === 0 && scope.row.auditStatus !== -1；「会员证」需 scope.row.memberCertId && scope.row.memberCertId !== '0' && scope.row.branchId === 0；「申请表」受 shouldShowApplyReport(row) 控制。
- 分页器 :page-size="pageSize"（data 默认 10）、:page-sizes="pageSizeArrayMixin"、:total="num"，@current-change="handleCurrentChange"、@size-change="handleSizeChange"。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件（mixin 的 created 先于组件自身 created 执行） → pageStateMixin 的 created：以 this.$route.fullPath 作为 currentRouteName，读取 this.$store.state.pageCommonState[currentRouteName]，把缓存里的 page、pageSize、auditStatus、memberType、applyNodeId、auditSearchTimes、branchId、keyword、applyTypeId 等同名 data 字段回填（仅 hasOwnProperty 的键生效，?? 保留原默认值）。；结果：首屏分页与筛选条件继承上次离开本页时的状态，而非固定回到第 1 页空筛选。 （证据：`src/common/pageStateMixin.js#L10-L20`, `src/views/member/audit/joinReview.vue#L349`）
2. **[created]** 条件：无条件（本页自身无 created/mounted，取数全部发生在模板直接挂载的 join-review 子组件） → join-review 的 created：先设置 this.needSetDataKeyMixin = ['page','pageSize','auditStatus','memberType','applyNodeId','auditSearchTimes','branchId','keyword','applyTypeId']；随后按源码顺序同步发起、无 await 阻塞、异步并发完成三项初始化：① getAuditMemberNum() → memberChangeList GET /changeApply/list（/admin/changeApply/list，params {shId, page, size: this.size, auditStatus: 0}，返回 res.total 写入 auditMemberNum）；② getBranchList() 本地组装 branchList（先放 {branchId:'', branchName:'全部'} 与 {branchId:0, branchName: this.chamberDisplayName}，再追加 branchListMixin.filter(item => item.branchType !== 3)）；③ getMemberApplyNodesList() → getMemberApplyNodes GET /process/getMemberApplyNodes（/admin/process/getMemberApplyNodes，params {shId, memberType, applyType: 11}）把返回写入 applyNodesList。；结果：变更审核角标 auditMemberNum 取得 res.total（角标请求失败时仅 warning 并保留原值），分会下拉与「流程节点」高级筛选下拉获得选项；顶部「总数」的 notAuditCount 由后续 requestList 步骤填充。 （证据：`src/views/member/audit/joinReview.vue#L501-L509`, `src/views/member/audit/joinReview.vue#L574-L587`, `src/views/member/audit/joinReview.vue#L556-L568`, `src/views/member/audit/joinReview.vue#L532-L538`, `src/api/member.js#L1163-L1165`, `src/api/process.js#L281-L283`）
3. **[created]** 条件：无条件（该调用被 await，串行阻塞后续 requestList） → await this.getApplyTypes()：applyTypes({shId: this.$getShId()}) 请求 GET /user_apply_config/applyTypes（/admin/user_apply_config/applyTypes），成功后 applyTypeList = res.data || []，并按 id 构建 applyTypeTemplateMap[item.id] = !!item.docTemplate；若当前 applyTypeId 不在 filteredApplyTypeList（按 $allowMemberType(item.memberType) 过滤个人/单位申请类型）内，则清空 applyTypeId 与 memberType。；结果：申请类型下拉与「申请表」按钮的模板判定（applyTypeTemplateMap）就绪；接口异常时被 try/catch 捕获，仅 console.error('获取申请类型列表失败') 并保留旧值。 （证据：`src/views/member/audit/joinReview.vue#L507`, `src/views/member/audit/joinReview.vue#L1020-L1040`, `src/api/member.js#L1226-L1228`）
4. **[created]** 条件：无条件（第 3 步 await 完成后调用） → this.requestList()：组装 params = {shId, page, limit: this.pageSize（默认 10）, auditStatus（默认 0 待审核）, nodeId: this.applyNodeId, branchId: -1}；if (this.branchId !== '') 时 params.branchId = this.branchId；if (this.branchIdMixin) 时 params.branchId = this.branchIdMixin；本页 this.applyType === 12 故 params.applyType = 12；若 memberType / practitionerType / keyword 有值再追加；if (this.auditSearchTimes)（数组默认 [] 也是真值，故总会进入）时追加 startTime = auditSearchTimes[0]、endTime = auditSearchTimes[1]；最后调用 applyUserList GET /apply_user/list（/admin/apply_user/list）。；结果：res.errno === 0 时 tableData = res.data.list || []、num = res.data.count || 0、notAuditCount = res.data.notAuditCount || 0，并把每行 payActualFee 与 payType（1 小程序 / 2 支付宝 / 3 对公转账 / 5 微信支付 / 其它 未知）拼成 payInfo；errno !== 0 时仅 $message.warning(errmsg) 并保留原列表。 （证据：`src/views/member/audit/joinReview.vue#L637-L691`, `src/api/apply.js#L3-L5`）

## 四、用户核心交互流

### 进入入驻申请配置（`flow_join_ex_config`）
- **触发入口**：`入驻申请配置` / `@click="setJoinEx"`（`src/views/member/audit/joinReview.vue#L51-L53`）
- **前置条件**：该按钮位于 v-if="applyType === 12" 的区块内，本页 prop 固定为 12，故始终渲染；按钮无额外权限指令，登录用户可见
  1. 条件：无条件 → setJoinEx() 执行 this.$router.push({path: '/user/setJoinEx', query: {applyType: this.applyType}})，携带 applyType=12 跳转到入驻申请配置页。 → 结果：离开审核列表进入 /user/setJoinEx?applyType=12，由目标页维护该申请类型的配置。 （`src/views/member/audit/joinReview.vue#L51-L53`, `src/views/member/audit/joinReview.vue#L600-L605`）

### 按审核状态与关键词筛选审核列表（`flow_filter_apply_list`）
- **触发入口**：`筛选（高级筛选开关）/ 审核状态下拉 / 关键词搜索框 / 重置` / `@click="toggleAdvancedSearch" / @change="seachByAudit" / @keyup.enter.native="seachByAudit" / @clear="seachByAudit" / @click="resetSearch"`（`src/views/member/audit/joinReview.vue#L9-L32`, `src/views/member/audit/joinReview.vue#L57-L80`）
- **前置条件**：审核状态下拉可清空（clearable），选项为 0 待审核 / 1 已通过 / 2 已拒绝 / -1 已关闭 / 3 已忽略；关键词输入框 maxlength="20"，@clear 与回车都会触发同一搜索方法 seachByAudit
  1. 条件：仅在点击搜索栏右侧「筛选」图标时 → toggleAdvancedSearch() 执行 this.showAdvancedSearch = !this.showAdvancedSearch，展开/收起 v-show="showAdvancedSearch" 的高级筛选面板（流程节点 applyNodeId、审核时间 auditSearchTimes、分支机构 branchId 与申请类型 applyTypeId）。 → 结果：面板展开后可继续选择流程节点（@change 直接调用 requestList）、审核时间区间（@change 触发 seachByAudit）、分支机构（@change 走 handleChangeBranch：page=1 后 requestList）或申请类型（@change 走 changeApplyType：回填 memberType、清空 applyNodeId、按 applyType: 11 重拉流程节点并 seachByAudit）；仅切换面板可见性本步不发请求。 （`src/views/member/audit/joinReview.vue#L25-L28`, `src/views/member/audit/joinReview.vue#L57-L80`, `src/views/member/audit/joinReview.vue#L512-L514`, `src/views/member/audit/joinReview.vue#L82-L96`）
  2. 条件：仅在改变审核状态（@change）、关键词输入框回车（@keyup.enter.native）、清空（@clear）或点击搜索框内搜索图标（@click）时 → seachByAudit() 执行 this.page = 1 后调用 this.requestList()，以新的 auditStatus / keyword 从第 1 页重新请求 /admin/apply_user/list（仍携带 applyType=12）。 → 结果：tableData、num、notAuditCount 被新筛选结果覆盖，分页回到第 1 页。 （`src/views/member/audit/joinReview.vue#L632-L635`, `src/views/member/audit/joinReview.vue#L637-L663`）
  3. 条件：仅在点击右上角「重置」时 → resetSearch() 依次重置 auditStatus = 0（待审核）、applyTypeId = ''、applyNodeId = ''、branchId = ''、keyword = ''、auditSearchTimes = []、memberType = ''，再置 page = 1 并调用 requestList()。 → 结果：列表恢复到「待审核」状态的第 1 页；注意 auditStatus 被重置为 0 而不是空值。 （`src/views/member/audit/joinReview.vue#L516-L526`, `src/views/member/audit/joinReview.vue#L9-L15`）

### 去审核入驻申请（进入审核详情页）（`flow_audit_apply`）
- **触发入口**：`审核状态列文字 / 审核图标` / `@click="scope.row.processUserBo && popupDialog_view(scope.row, hasCurUser(scope.row.processUserBo.userIds))"`（`src/views/member/audit/joinReview.vue#L173-L189`）
- **前置条件**：入口仅在 scope.row.applyStatus === 10 && [0, 3].includes(scope.row.auditStatus) && scope.row.processUserBo 时渲染；hasCurUser(userIds) 用 this.$getAdminId() 判断当前管理员是否在 processUserBo.userIds 内；不匹配时 handler 内部 if (!canAuth) return，点击不产生跳转
  1. 条件：仅在 canAuth 为真（当前管理员 ID 在 processUserBo.userIds 内）时 → popupDialog_view(row, canAuth) 先 if (!canAuth) return，再执行 this.$router.push({path: '/user/AuditUser', query: {id: row.id, editDisabled: this.$perm('joinReview.editField') ? 0 : 1}})。 → 结果：进入审核详情页并携带申请 id；有 joinReview.editField 权限时 editDisabled=0（可编辑字段），否则 editDisabled=1（只读）。 （`src/views/member/audit/joinReview.vue#L173-L189`, `src/views/member/audit/joinReview.vue#L588-L591`, `src/views/member/audit/joinReview.vue#L694-L703`）


## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__views__member__audit__joinReview`（`src/views/member/audit/joinReview.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__views__member__audit__joinReview`：本页主体直接挂载共享审核组件 join-review（tagName=join-review，源 src/views/member/audit/joinReview.vue），以 :apply-type="12" 限定为入驻申请审核；列表查询、高级筛选、去审核跳转、申请表下载、批量审核/结束流程、导出等 10 个内部接口调用均在该组件内完成，本页不额外发请求。（`src/views/settled/settledMember/settledMemberApply.vue#L1-L17`, `src/views/member/audit/joinReview.vue#L358-L363`）
- **[vuex_write]** `Vuex:pageCommonState`：join-review 应用的 pageStateMixin 在 beforeDestroy 中按 needSetDataKeyMixin 收集 page、pageSize、auditStatus、memberType、applyNodeId、auditSearchTimes、branchId、keyword、applyTypeId，并 commit('PAGE_COMMON_STATE', [currentRouteName, {...old, ...pageStateObj}]) 缓存到 Vuex pageCommonState，供下次进入本页恢复。（`src/common/pageStateMixin.js#L22-L28`, `src/views/member/audit/joinReview.vue#L501-L502`）
- **[route_navigation]** `/user/setJoinEx`：「入驻申请配置」按钮经 setJoinEx 执行 $router.push({path: '/user/setJoinEx', query: {applyType: 12}})。（`src/views/member/audit/joinReview.vue#L600-L605`）
- **[route_navigation]** `/user/AuditUser`：审核状态列入口经 popupDialog_view 执行 $router.push({path: '/user/AuditUser', query: {id, editDisabled}})；行内「查看」经 lookApply_view 也跳转同一页面（带 onlyLook 参数）。（`src/views/member/audit/joinReview.vue#L694-L715`）

- **边界/异常**：onboarding 审核页以 applyType=12 挂载 join-review → applyType === 0 && !branchType 才渲染的「更多操作」下拉（入会字段配置/退会字段配置/导出申请记录/缴费公函设置/会员信息补录审核/可申请机构等）在本页不存在，右上角除「重置」按钮外只有「入驻申请配置」一个按钮。（`src/views/member/audit/joinReview.vue#L33-L53`）
- **边界/异常**：requestList 返回 res.errno !== 0 → $message.warning(res.errmsg) 并 return，tableData、num、notAuditCount 保持上一次成功结果，不被清空。（`src/views/member/audit/joinReview.vue#L658-L660`）
- **边界/异常**：getMemberApplyNodesList 返回 res.errno !== 0 → $message.warning(res.errmsg) 并 return，applyNodesList 不更新（首次进入时「流程节点」下拉为空）。（`src/views/member/audit/joinReview.vue#L533-L537`）
- **边界/异常**：getApplyTypes 抛异常（网络/解析错误） → try/catch 捕获后 console.error('获取申请类型列表失败')，applyTypeList 与 applyTypeTemplateMap 保持旧值，created 仍继续执行 requestList。（`src/views/member/audit/joinReview.vue#L1020-L1039`）
- **边界/异常**：点击审核状态列但 hasCurUser(scope.row.processUserBo.userIds) 为 false（当前管理员不是该节点处理人） → popupDialog_view 内 if (!canAuth) return，直接返回、不发生路由跳转；该行状态文字也不带 pointer 光标。（`src/views/member/audit/joinReview.vue#L173-L176`, `src/views/member/audit/joinReview.vue#L588-L591`, `src/views/member/audit/joinReview.vue#L694-L696`）
- **边界/异常**：getAuditMemberNum 的请求参数中 size: this.size → join-review 的 data 只定义了 pageSize: 10，没有 size 字段，故该参数实际为 undefined（Axios 会省略空 query），角标接口按后端默认分页返回；主列表 requestList 使用的是 limit: this.pageSize，两者口径不同。（`src/views/member/audit/joinReview.vue#L364-L370`, `src/views/member/audit/joinReview.vue#L574-L587`, `src/views/member/audit/joinReview.vue#L637-L645`）
- **边界/异常**：请求层 reject（网络/HTTP 异常）而非业务 errno 失败时 → 全局 axios 响应拦截器先弹「后台不能连接，请检查网络或联系协会易系统管理员」再 reject（401/556 走 handleSessionExpiration）；getAuditMemberNum（await memberChangeList）、getMemberApplyNodesList（.then 无 catch）与 requestList（await applyUserList）均无 try/catch，不进入 errno 分支，列表/角标/流程节点保持旧值并产生未捕获 Promise 拒绝；仅 getApplyTypes 有 try/catch（console.error('获取申请类型列表失败')）。（`src/views/member/audit/joinReview.vue#L532-L538`, `src/views/member/audit/joinReview.vue#L574-L587`, `src/views/member/audit/joinReview.vue#L637-L663`, `src/views/member/audit/joinReview.vue#L1020-L1040`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：getApplyTypes 的 applyTypes 请求正常返回但 res.errno !== 0 → $message.warning(res.errmsg) 后提前 return，applyTypeList 与 applyTypeTemplateMap 保持旧值，「申请类型」下拉与「申请表」按钮判定按旧数据；created 的 await 照常结束并继续执行 requestList。（`src/views/member/audit/joinReview.vue#L1020-L1036`, `src/views/member/audit/joinReview.vue#L507-L508`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：企业入驻审核的全部业务能力封装在共享组件 join-review（comp__views__member__audit__joinReview，apiCallCount=10，含 getMemberApplyNodes、memberChangeList、applyUserList、exportApplyInfoToWord、closeApply、batchResendPayNotice、processFinish、exportApplyUser、processBatchAudit、processBatchFinish 等）内，批量审核/结束流程/导出/代支付等弹窗与内部交互未在本页展开。（`src/views/settled/settledMember/settledMemberApply.vue#L1-L17`, `src/views/member/audit/joinReview.vue#L333-L345`, `src/views/member/audit/joinReview.vue#L540-L555`）
- **[other]**（`refId=None`）：getMemberApplyNodesList 固定传 applyType: 11 请求流程节点，而本页 prop 为 applyType 12；「流程节点」高级筛选的节点口径可能来自另一类申请配置，源码硬编码如此，静态无法判断业务意图。（`src/views/settled/settledMember/settledMemberApply.vue#L3`, `src/views/member/audit/joinReview.vue#L532-L538`）
- **[runtime_dependent]**（`refId=None`）：可审核行、可操作菜单与字段可编辑性依赖运行时数据：hasCurUser 比较 this.$getAdminId() 与 processUserBo.userIds、$perm('joinReview.editField')、v-perm="'joinReview.endProcess'"、!branchIdMixin && !branchType 等，静态源码无法判定某个具体管理员看到的行内入口与按钮。（`src/views/member/audit/joinReview.vue#L212-L235`, `src/views/member/audit/joinReview.vue#L588-L591`, `src/views/member/audit/joinReview.vue#L694-L703`）
