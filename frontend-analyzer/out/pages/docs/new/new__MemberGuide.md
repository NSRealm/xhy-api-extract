# `/new/MemberGuide` — 信息发布 > 会员风采

- **`pageId`**：`new__MemberGuide` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/publish/memberGuide/memberGuide.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L381-L389`

## 一、页面概览

「会员风采」页（/new/MemberGuide，信息发布 -> 会员风采）是协会会员风采记录的列表与运维入口：查询筛选、批量生成、批量上下线/删除、行内编辑/删除/上下线/上轮播、手动排序与一键整理排序。左侧菜单显隐由后端返回的 res.path 重算 meta.hidden 决定，路由只需登录态即可直达，无 adminPerm 级别限制。页面初始化先由混入钩子回填 Vuex 缓存的查询条件，再读取 Vuex 的 memberTitle 作为「风采层级展示」初值并请求 /admin/member_guide/list 拉取列表；表格由共享组件 xhy-table 承载，排序／上下线／删除／批量操作成功后统一回调 requestList 重新拉列表（保存风采层级配置与上轮播成功后不刷新列表），新增/编辑通过 router.push 跳转子页 new__MemberGuideAdd。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「信息发布 -> 会员风采」进入 /new/MemberGuide（该路由 meta 只声明 title='会员风采' 与 icon='sign'）；本页是列表入口，新增与编辑跳转到子页 /new/MemberGuideAdd。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/MemberGuide`） · 静态隐藏：`False`
- 路由在 asyncRouterMap 中声明且未设置 meta.hidden（src/router/index.js L381-L389），仅声明 title 与 icon
- permission.js 的 getAddRoute 在 L42-L44 用后端返回的 res.path 重算 child.meta.hidden：本路由未配置 meta.adminPerm，取 !checkPathExistence(role, '/new', '/new/MemberGuide') —— 后端下发该路径时 meta.hidden 为 false、左侧导航显示，未下发时隐藏（仅影响左侧菜单展示）
- 本路由不在 permission.js 的硬编码隐藏名单内；因未配置 meta.adminPerm，静态 hidden 标记不参与判定、会被 !checkPathExistence 的结果直接覆盖——菜单可见性完全由后端返回的菜单路径决定，不存在脱离后端菜单的强制显示或强制隐藏

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 该路径不在 permission.js L135 的 whiteList（/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）之中，进入前必须具备登录态
- beforeEach（permission.js L158-L178）在缺少 shId / adminId / Authorization 时统一 next({path: '/login'})；登录后动态路由全量 addRoutes 注册，仅按登录态与 to.matched[].meta.adminPerm 拦截
- 本路由无 meta.adminPerm 级别限制，也不按后端菜单路径拦截地址栏直达：菜单路径只参与左侧导航显隐，不影响 URL 直达与路由注册

### 2.3 页内控件门控（`uiElementGuards`）
- 「风采层级展示」整块（含下拉）仅在 !branchIdMixin（当前管理员未绑定分会）时渲染：v-if="!branchIdMixin"
- 「分支机构筛选」下拉仅在 this.$independentBranch &&!branchIdMixin && haveBranch 时渲染，首项为 chamberDisplayName（value 0，表示全部）
- 「批量生成会员风采」弹窗内的分支机构下拉仅在 this.$independentBranch 时渲染，并 :disabled="!!branchIdMixin"
- 表格「上轮播」按钮仅在 scope.row.publishStatus === 1（已上线）时出现；状态列用 v-if="scope.row.publishStatus === 1" 决定显示「已上线」还是橙色「已下线」
- 批量操作条由 xhy-table 的 showBatch 计算属性控制：selectedRows.length && $slots.batch && $slots.batch.length —— 必须先勾选至少一行才会渲染「已选N项」以及「上线 / 下线 / 删除」
- 排序弹窗与批量生成弹窗的主按钮带 v-prevent-re-click 防重复点击指令（「确 定」）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：9 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 9 条 xhy-api / xhy-info-service 后端接口契约，均处于 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 的 Bearer Token 校验范围内；全局 Axios 封装自动注入 Authorization、shId / branchId 公共参数与 sign + signTimeStamp 的 MD5 请求签名。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件 → pageStateMixin 的 created 钩子（混入钩子先于组件自身 created 执行）：以 this.$route.fullPath 为 key 从 Vuex pageCommonState 取出上次离开本页时缓存的字段，遍历该对象并对 this.hasOwnProperty(key) 命中的字段回填 this[key]（取缓存值 ?? 原 data 值）。；结果：返回本页时上次的 page / limit / name / online / branchId 等查询条件与页码被还原（本页在组件 created 中声明 needSetDataKeyMixin 后才具备写回能力）。 （证据：`src/common/pageStateMixin.js#L10-L20`, `src/views/publish/memberGuide/memberGuide.vue#L217-L218`）
2. **[created]** 条件：无条件 → 组件 created 先声明 this.needSetDataKeyMixin = ['page', 'limit', 'name', 'online', 'branchId']（供 beforeDestroy 写回 Vuex），再把 Vuex getter memberTitle 赋给 this.memberTitleVal，作为「风采层级展示」下拉的初值（1 不分类显示 / 2 按角色等级显示 / 3 按会员等级显示）。；结果：「风采层级展示」下拉与协会已保存的小程序风采层级配置保持一致。 （证据：`src/views/publish/memberGuide/memberGuide.vue#L211-L215`, `src/views/publish/memberGuide/memberGuide.vue#L217-L219`）
3. **[created]** 条件：无条件 → created 末尾调用 this.requestList()：组装 shId / page / limit（name 非空才带 name；online !== -1 才带 online；haveBranch 为真时按 branchId !== -1 带 branchId、branchIdMixin 存在则覆盖它，否则固定 params.branchId = 0），把 tableLoading 置 true 后请求 /admin/member_guide/list。（覆盖 `callId`: new__MemberGuide__c004__memberGuideList）；结果：errno === 0 时先清空选中（this.$refs.Table.clearSelection() 代理到 el-table），再写 maxSort、为每行补 index = (page - 1) * limit + index + 1、写 tableData、num = res.count || 0 与 nextMaxSort；errno !== 0 时仅 $message.warning，tableLoading 不会复位。 （证据：`src/views/publish/memberGuide/memberGuide.vue#L217-L222`, `src/views/publish/memberGuide/memberGuide.vue#L327-L361`, `src/components/xhyTable/xhyTable.vue#L75-L83`）

## 四、用户核心交互流

### 修改小程序风采层级展示方式（`flow_switch_member_title`）
- **触发入口**：`风采层级展示（不分类显示 / 按角色等级显示 / 按会员等级显示）` / `@change="updateMemberTit"`（`src/views/publish/memberGuide/memberGuide.vue#L7-L11`）
- **前置条件**：整块仅在 !branchIdMixin（未绑定分会的管理员）时渲染；选项取值 1 / 2 / 3
  1. 条件：无条件 → updateMemberTit(val) 调用 updateMinaStyleConfig({shId: this.$getShId(), memberTitle: val})，POST /admin/chamberConfig/updateMinaStyleConfig 保存层级配置。（`callId`: new__MemberGuide__c002__updateMinaStyleConfig） → 结果：按 res.errno === 0 用 $message.success / warning 提示 errmsg。 （`src/views/publish/memberGuide/memberGuide.vue#L282-L292`）
  2. 条件：仅在 res.errno === 0 成立时 → 调用 mapMutations 映射的 saveMemberTit(val)，commit 'MEMBER_TITLE' 把新层级写入 Vuex，使全局 getter memberTitle 与本页下拉保持一致。 → 结果：刷新其它依赖 memberTitle 的页面时，层级配置已是最新值；保存失败则 Vuex 不更新。 （`src/views/publish/memberGuide/memberGuide.vue#L225-L227`, `src/views/publish/memberGuide/memberGuide.vue#L288-L290`）

### 按状态、分支机构、姓名/单位名称筛选与翻页（`flow_filter_and_search`）
- **触发入口**：`状态（全部 / 已下线 / 已上线）、分支机构筛选、姓名或单位名称输入框、分页器` / `@change="onlineChange" / @change="handleChangeBranch" / @input="searchByName" / @current-change="handleCurrentChange" / @size-change="handleSizeChange"`（`src/views/publish/memberGuide/memberGuide.vue#L16-L21`, `src/views/publish/memberGuide/memberGuide.vue#L25-L34`, `src/views/publish/memberGuide/memberGuide.vue#L38-L39`, `src/views/publish/memberGuide/memberGuide.vue#L118-L122`）
- **前置条件**：分支机构下拉仅在 this.$independentBranch &&!branchIdMixin && haveBranch 时渲染；状态下拉默认 online = -1（全部），此时请求不带 online 参数；搜索框 @input 每输入一次即触发一次 searchByName → requestList（本页未配置任何防抖参数）
  1. 条件：无条件 → 前三类筛选入口（状态、分支机构、搜索）都会先把 page 重置为 1 再调用 requestList()：onlineChange() 只重置页码；handleChangeBranch(val) 还写入 this.branchId = val；searchByName(val) 写入 this.name = val；两个分页入口不复位页码——handleCurrentChange(page) 直接写入所选页码，handleSizeChange(limit) 只改写 limit（不重置 page）后请求。 → 结果：筛选条件写入 data 并被下一条 requestList 带入参数（online !== -1 才带 online、name 非空才带 name）。 （`src/views/publish/memberGuide/memberGuide.vue#L254-L280`, `src/views/publish/memberGuide/memberGuide.vue#L327-L341`）
  2. 条件：无条件 → requestList() 复用同一方法重新请求 /admin/member_guide/list（与生命周期步骤 3 同一 callId），并再次执行 this.$refs.Table.clearSelection() 清空跨页保留的勾选。 → 结果：表格数据、总条数与 maxSort 按新条件刷新，选中态与批量操作条一并清空。 （`src/views/publish/memberGuide/memberGuide.vue#L343-L361`）

### 批量生成会员风采（`flow_batch_generate_guide`）
- **触发入口**：`批量生成风采` / `@click="changeBatchOperation(1)"`（`src/views/publish/memberGuide/memberGuide.vue#L40`）
- **前置条件**：顶部「批量生成风采」按钮无额外显隐条件；弹窗内分支机构下拉仅 this.$independentBranch 时出现，且 :disabled="!!branchIdMixin"；会员等级下拉选项来自 /admin/job/branchAllJob 的返回值
  1. 条件：无条件 → changeBatchOperation(1) 进入 case 1，调用 createMemberGuide()：先把 guideBranchId 置为 this.branchIdMixin || ''，再 await fetchJobList() 拉取该分会下的职务/等级列表，最后把 addGuideVis 置 true 打开「批量生成会员风采」弹窗。（`callId`: new__MemberGuide__c009__branchAllJob） → 结果：jobList 填充弹窗中的「请选择会员等级」下拉；fetchJobList 失败时 catch 后仅 console.error，弹窗仍会打开但等级下拉为空。 （`src/views/publish/memberGuide/memberGuide.vue#L526-L539`, `src/views/publish/memberGuide/memberGuide.vue#L501-L517`）
  2. 条件：无条件 → 弹窗内切换分支机构（@change="changeBranch"）时：若 !this.$independentBranch 直接 return；否则清空 jobList 与 guideJobId 后重新 await fetchJobList()（同一 fetchJobList 调用点，callId 同步骤 1）。 → 结果：会员等级候选按所选分会重载，已选等级被清空。 （`src/views/publish/memberGuide/memberGuide.vue#L519-L524`, `src/views/publish/memberGuide/memberGuide.vue#L130-L145`）
  3. 条件：无条件 → 点击弹窗「确 定」（v-prevent-re-click 防重复）触发 confirmBatchGuide()：先开全屏 $loading「批量生成中...」，再 POST /admin/member_guide/batchCreateMemberGuide（shId、branchId = guideBranchId、jobId = guideJobId）。（`callId`: new__MemberGuide__c001__batchCreateMemberGuide） → 结果：loading 关闭后按 res.errno === 0 用 $message.success / warning 提示 errmsg；errno 为 0 或非 0 两种情况都会关闭弹窗（addGuideVis = false），成功时额外调用 onlineChange() 把页码重置为 1 并刷新列表；点「取 消」只置 addGuideVis = false，不发请求。 （`src/views/publish/memberGuide/memberGuide.vue#L230-L252`, `src/views/publish/memberGuide/memberGuide.vue#L146-L149`）

### 一键整理排序号（`flow_resort_all`）
- **触发入口**：`一键整理排序` / `@click="resort()"`（`src/views/publish/memberGuide/memberGuide.vue#L41`）
- **前置条件**：需在 $confirm 二次确认「您确定要整理排序号吗？风采排序断号时可使用此功能」中点击确定
  1. 条件：仅在 $confirm 被确认后（.then 分支） → 调用 memberGuideSortOrderSorts({shId: this.$getShId()})，POST /admin/member_guide/sortOrderSorts 重排全部风采序号。（`callId`: new__MemberGuide__c007__memberGuideSortOrderSorts） → 结果：errno === 0 时提示「操作成功」并 requestList() 刷新列表；否则 $message.warning(errmsg)；取消确认则不发起任何请求（.then 不执行）。 （`src/views/publish/memberGuide/memberGuide.vue#L462-L477`）

### 手动修改单条风采排序号（`flow_manual_sort`）
- **触发入口**：`手动排序` / `@click="setSortOrder(scope.row)"`（`src/views/publish/memberGuide/memberGuide.vue#L91`）
- **前置条件**：行内「手动排序」按钮无显隐条件；弹窗「风采排序修改」内需输入大于 0 且不超过 maxSort 的序号
  1. 条件：无条件 → setSortOrder(row) 把当前行记为 selectedRow、打开排序弹窗（dialogVisible_sort = true）并清空输入框（sortOrder = ''）；弹窗内序号输入框用 @keyup.native 过滤非数字字符。 → 结果：弹窗回显「当前排序」为该行 sortOrder，待填「序号后」；点「取 消」只置 dialogVisible_sort = false，不发请求也不改列表。 （`src/views/publish/memberGuide/memberGuide.vue#L294-L298`, `src/views/publish/memberGuide/memberGuide.vue#L98-L116`）
  2. 条件：仅在 sortOrder 通过校验（this.sortOrder > this.maxSort 与 this.sortOrder <= 0 均不成立）且 this.selectedRow.sortOrder * 1 === this.sortOrder * 1 不成立时 → sortUpdate() 组装 {id: selectedRow.id, shId, sortOrder, branchId: this.branchId}（branchId 传 -1 表示全部分会，在 http 层判断删除）并 POST /admin/member_guide/updateSort。（`callId`: new__MemberGuide__c003__memberGuideUpdateSort） → 结果：errno === 0 时提示「成功」并 requestList() 刷新；无论成败都在回调里关闭弹窗（dialogVisible_sort = false）。 （`src/views/publish/memberGuide/memberGuide.vue#L300-L325`）

### 勾选后批量上线 / 下线 / 删除风采（`flow_batch_status_and_delete`）
- **触发入口**：`批量操作条中的「上线」「下线」「删除」` / `@click="changeBatchOperation(2)" / @click="changeBatchOperation(3)" / @click="changeBatchOperation(4)"`（`src/views/publish/memberGuide/memberGuide.vue#L48-L54`）
- **前置条件**：必须先在表格勾选至少一行：xhy-table 的 showBatch = selectedRows.length && $slots.batch && $slots.batch.length 为真时批量条才渲染；表格列 reserve-selection + row-key=getRowKeys 使跨页勾选可保留；需在 $confirm 二次确认后提交
  1. 条件：无条件 → 表格勾选变化时 handleSelectionChange / handleSelectionAll 把选中行写入 selectedRowList（xhy-table 内部同时维护 selectedRows 并 emit selection-change）。 → 结果：顶部出现「已选N项」与「上线 / 下线 / 删除」三个批量入口。 （`src/views/publish/memberGuide/memberGuide.vue#L46-L54`, `src/views/publish/memberGuide/memberGuide.vue#L367-L372`, `src/components/xhyTable/xhyTable.vue#L41-L45`）
  2. 条件：仅在 selectedRowList 非空时 → changeBatchOperation(2/3) 转调 batchMemberGuide({operationType:'batchPublish', publishStatus: command === 2})，case 4 转调 batchMemberGuide({operationType:'batchDelete'})；方法内按操作类型取 message、api（batchPublishMemberGuide / batchDeleteMemberGuide）与 params（batchPublish 为 {publishStatus}，batchDelete 为空对象），组装 shId 与 ids（选中行 id 用逗号拼接）后提交。 → 结果：成功时提示「操作成功！」并 requestList() 刷新；errno !== 0 时 warning 提示 errmsg，异常时 $message.error('操作失败！' + err.stack)。 （`src/views/publish/memberGuide/memberGuide.vue#L526-L580`）

### 添加风采 / 编辑风采（跳转子页）（`flow_open_add_or_edit`）
- **触发入口**：`添加风采 / 行内「编辑」` / `@click="popupDialog_add()" / @click="modify(scope.row)"`（`src/views/publish/memberGuide/memberGuide.vue#L42`, `src/views/publish/memberGuide/memberGuide.vue#L83`）
- **前置条件**：「添加风采」与行内「编辑」均无显隐条件；编辑仅在传入 row 时跳转
  1. 条件：无条件 → popupDialog_add() 以 this.$router.push({path: '/new/MemberGuideAdd'}) 跳转新增页（不带 query）。 → 结果：离开本列表页进入会员风采编辑子页 new__MemberGuideAdd 的新增态。 （`src/views/publish/memberGuide/memberGuide.vue#L374-L379`）
  2. 条件：仅在 modify(row) 收到 row 参数时 → 以 this.$router.push({path: '/new/MemberGuideAdd', query: {id: row.id}}) 跳转编辑页并带上记录 id。 → 结果：离开本列表页进入 new__MemberGuideAdd 的编辑态（由子页按 query.id 拉详情）。 （`src/views/publish/memberGuide/memberGuide.vue#L381-L389`）

### 删除单条风采（`flow_delete_row`）
- **触发入口**：`行内「删除」` / `@click="del(scope.row)"`（`src/views/publish/memberGuide/memberGuide.vue#L84`）
- **前置条件**：需在 $confirm 二次确认（提示含会员姓名，说明删除后小程序端不再显示）后执行
  1. 条件：仅在 $confirm 被确认后（.then 分支） → requestDelete(row.id) 调用 memberGuideDelete({shId, id})，实际请求模板路径 /admin/member_guide/{id}/delete。（`callId`: new__MemberGuide__c005__memberGuideDelete） → 结果：errno === 0 时提示「删除成功！」，再用 delUpdatePage({oldPage, data}) 计算页码（data.length <= sum && oldPage > 1 时退一页）后 requestList() 刷新；否则 $message.warning(errmsg)；取消确认则 catch 仅 console.error，不发请求。 （`src/views/publish/memberGuide/memberGuide.vue#L391-L417`, `src/common/mixins/commonMixins.js#L67-L73`）

### 行内上线 / 下线风采（`flow_toggle_online`）
- **触发入口**：`{{ scope.row.publishStatus === 1 ? ("下线") : ("上线") }}` / `@click="offline(scope.row)"`（`src/views/publish/memberGuide/memberGuide.vue#L85-L87`）
- **前置条件**：按钮文案随行状态切换：publishStatus === 1 时显示「下线」，否则显示「上线」；需在 $confirm 二次确认后执行
  1. 条件：无条件 → offline(row) 先把 selectedRow 置为该行，再按 row.publishStatus === 1 组装确认文案并令 online = 0，否则令 online = 1，随后弹 $confirm。 → 结果：确认框文案区分上线/下线两种语义；取消则 catch 仅 console.error。 （`src/views/publish/memberGuide/memberGuide.vue#L419-L437`）
  2. 条件：仅在 $confirm 被确认后（.then 分支） → stateChange(online) 读取 selectedRow.id 调用 memberGuideOnline({id, online})，POST /admin/member_guide/online。（`callId`: new__MemberGuide__c006__memberGuideOnline） → 结果：errno === 0 时提示「操作成功」并 requestList() 刷新列表状态；否则 $message.warning(errmsg)。 （`src/views/publish/memberGuide/memberGuide.vue#L439-L452`）

### 把已发布风采推送到首页轮播（`flow_to_home_slide`）
- **触发入口**：`上轮播` / `@click="popupDialog_slide(scope.row)"`（`src/views/publish/memberGuide/memberGuide.vue#L88-L90`）
- **前置条件**：按钮仅在 scope.row.publishStatus === 1（已上线）时渲染；需在 $confirm 二次确认后执行；该行必须有 thumbImg，否则提示「请上传配图！」不提交
  1. 条件：仅在 $confirm 被确认后（.then 分支） → submit_slide(row) 组装 params：articleId = row.id、infoType = 12、slideType = 0、parentSn = 12、publishStatus = 1、shId、slideImg = row.thumbImg、slideTitle = row.userName；先做 !params.articleId 静默 return 与 !params.slideImg 提示校验，再调用 addHomeSlide(params)。（`callId`: new__MemberGuide__c008__addHomeSlide） → 结果：errno === 0 时提示「操作成功」，风采即作为 parentSn=12 的首页轮播记录；否则 $message.warning(errmsg)。 （`src/views/publish/memberGuide/memberGuide.vue#L454-L500`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `new__MemberGuide__c001__batchCreateMemberGuide` | 确 定 | `POST /admin/member_guide/batchCreateMemberGuide` | `e1db244c105edacaa058e657ee182a316b7a49b52cc51f09e7944a4af467750b` | - | `src/views/publish/memberGuide/memberGuide.vue#L238-L242` |
| `new__MemberGuide__c002__updateMinaStyleConfig` | el-select | `POST /admin/chamberConfig/updateMinaStyleConfig` | `3d11114767813235b08454a4eadf7fc664aef8c24d9f6661de78a67afb4b5ae9` | - | `src/views/publish/memberGuide/memberGuide.vue#L283-L286` |
| `new__MemberGuide__c003__memberGuideUpdateSort` | 确 定 | `POST /admin/member_guide/updateSort` | `dbfa49007a1c9c9ecbd9e3ba1d0d7c650304ba70056b094488328dae0ccadedd` | if (this.sortOrder <= 0) { return this.$message.warning('请输入排序号') } ; if (this.selectedRow.sortOrder * 1 === this.sortOrder * 1) return this.dialogVisible_sort = false | `src/views/publish/memberGuide/memberGuide.vue#L316` |
| `new__MemberGuide__c004__memberGuideList` | requestList | `GET /admin/member_guide/list` | `6f7557b54b76b35e0380ff7a60ac18cd1b8f5b325f70039822a2e35c873f7737` | - | `src/views/publish/memberGuide/memberGuide.vue#L344` |
| `new__MemberGuide__c005__memberGuideDelete` | requestDelete | `POST /admin/member_guide/{*}/delete` | `47518d908c87e6d3e70a3318fa8ddd04a094f591c78f2daf5e14cd5aa8d354b7` | - | `src/views/publish/memberGuide/memberGuide.vue#L405-L408` |
| `new__MemberGuide__c006__memberGuideOnline` | stateChange | `POST /admin/member_guide/online` | `9785f9d450505bf56ec4dfce2c7f9e5f4de2302e6ca4261b570b83ec558ba3df` | - | `src/views/publish/memberGuide/memberGuide.vue#L441-L444` |
| `new__MemberGuide__c007__memberGuideSortOrderSorts` | 一键整理排序 | `POST /admin/member_guide/sortOrderSorts` | `ed83074d45f1056d8b3d75fb200257fa4118b72ff3c7c5938d8e05ca2f5b1c70` | - | `src/views/publish/memberGuide/memberGuide.vue#L466-L468` |
| `new__MemberGuide__c008__addHomeSlide` | submit_slide | `POST /admin/infoApp/homeSlide/add` | `9031d33138f122426fc4504a7078925fa70f6b153e84cb6ae50b2d88b99f7b4e` | if (!params.articleId) return; ; if (!params.slideImg) return this.$message.warning('请上传配图！'); | `src/views/publish/memberGuide/memberGuide.vue#L493` |
| `new__MemberGuide__c009__branchAllJob` | fetchJobList | `GET /admin/job/branchAllJob` | `d04a2d0f34e2f3cb66718a1b14709052171cfb65079fa2c6a5c8b24e7a340644` | - | `src/views/publish/memberGuide/memberGuide.vue#L503-L506` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `new__MemberGuide__c004__memberGuideList` | `data.maxSort` | `maxSort` | 是 | - | `src/views/publish/memberGuide/memberGuide.vue#L350` |
| `new__MemberGuide__c004__memberGuideList` | `data.list` | `list` | 是 | - | `src/views/publish/memberGuide/memberGuide.vue#L351` |
| `new__MemberGuide__c004__memberGuideList` | `data.count` | `count` | 是 | - | `src/views/publish/memberGuide/memberGuide.vue#L357` |
| `new__MemberGuide__c004__memberGuideList` | `data.maxSort` | `maxSort` | 是 | - | `src/views/publish/memberGuide/memberGuide.vue#L358` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `new__MemberGuideAdd`（参数：无，`src/views/publish/memberGuide/memberGuide.vue#L376-L378`）
  - `push` → `new__MemberGuideAdd`（参数：id，`src/views/publish/memberGuide/memberGuide.vue#L384-L387`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyTable__xhyTable`：列表主体挂载共享表格组件 xhy-table（:loading、:data、:row-key=getRowKeys、@select/@select-all），由 #column 插槽渲染 8 列（勾选列 + 序号／风采配图／会员等级／会员名称／更新时间／状态／操作 共 7 个业务列）、由 #batch 插槽渲染批量操作条；requestList 通过 this.$refs.Table.clearSelection() 调用该组件代理到 el-table 的清空勾选方法。（`src/views/publish/memberGuide/memberGuide.vue#L46-L96`, `src/views/publish/memberGuide/memberGuide.vue#L348`, `src/components/xhyTable/xhyTable.vue#L4-L13`, `src/components/xhyTable/xhyTable.vue#L75-L83`）
- **[vuex_write]** `Vuex:MEMBER_TITLE`：风采层级保存成功后通过 mapMutations 的 saveMemberTit(val) commit 'MEMBER_TITLE'，更新全局 memberTitle。（`src/views/publish/memberGuide/memberGuide.vue#L225-L227`, `src/views/publish/memberGuide/memberGuide.vue#L288-L290`, `src/store/modules/chamberInfo.js#L83`）
- **[vuex_write]** `Vuex:pageCommonState[$route.fullPath]`：pageStateMixin 的 beforeDestroy 会把 needSetDataKeyMixin 声明的 page / limit / name / online / branchId 组装成对象，commit 'PAGE_COMMON_STATE' 写入 pageCommonState，供下次进入本页时回填查询条件。（`src/common/pageStateMixin.js#L22-L40`, `src/views/publish/memberGuide/memberGuide.vue#L218`）
- **[route_navigation]** `new__MemberGuideAdd (/new/MemberGuideAdd)`：「添加风采」push 不带 query 进入新增态；行内「编辑」push 并带 query.id 进入编辑态。（`src/views/publish/memberGuide/memberGuide.vue#L374-L389`）

- **边界/异常**：列表接口返回 errno !== 0 → requestList 中 if (res.errno !== 0) return this.$message.warning(res.errmsg) 直接 return，tableLoading 已在上方置 true 但不会复位，表格 loading 遮罩会一直停留。（`src/views/publish/memberGuide/memberGuide.vue#L343-L345`）
- **边界/异常**：批量操作时未勾选任何行 → batchMemberGuide 中 if (!this.selectedRowList.length) return this.$message.warning('请至少选择一条风采！') 拦截；且未勾选时 xhy-table 的 showBatch 为假，批量条本身不渲染。（`src/views/publish/memberGuide/memberGuide.vue#L558`, `src/components/xhyTable/xhyTable.vue#L41-L45`）
- **边界/异常**：手动排序输入非法值或与原值相同 → sortOrder > maxSort 提示「超过排序范围，请重新设置」；sortOrder <= 0 提示「请输入排序号」；与 selectedRow.sortOrder 相同时不发请求、直接关闭弹窗（return this.dialogVisible_sort = false）。（`src/views/publish/memberGuide/memberGuide.vue#L300-L316`）
- **边界/异常**：上轮播时该行配图为空（row.thumbImg 为空） → submit_slide 中 if (!params.slideImg) return this.$message.warning('请上传配图！') 拦截，不调用 addHomeSlide；articleId 为空时静默 return。（`src/views/publish/memberGuide/memberGuide.vue#L490-L491`）
- **边界/异常**：批量生成风采接口 errno 非 0 → 仍会执行 addGuideVis = false 关闭弹窗，仅用 $message.warning 提示 errmsg，且不会触发 onlineChange() 刷新列表（与成功分支的唯一差异）。（`src/views/publish/memberGuide/memberGuide.vue#L245-L251`）
- **边界/异常**：批量生成风采请求在网络/HTTP 层被 reject（而非接口返回 errno 非 0） → confirmBatchGuide 的 await batchCreateMemberGuide 直接抛出：loading.close() 与后续 $message 提示均不执行，全屏「批量生成中...」遮罩不会关闭、弹窗保持打开；该 async 方法全程没有 try/catch 也没有 .catch，产生未被捕获的 Promise rejection。只有 http 层正常返回（errno 为 0 或非 0）才会执行到关闭 loading、提示与关弹窗的分支。（`src/views/publish/memberGuide/memberGuide.vue#L230-L252`）
- **边界/异常**：删除/上下线/上轮播/一键整理排序的确认框被取消 → del、offline 的 $confirm 挂 .catch(err => console.error(err))；popupDialog_slide 与 resort 的 $confirm 只有 .then、没有 .catch，取消确认时 $confirm 的 rejection 未被捕获（控制台出现未捕获的 Promise rejection），但四者都不发起写请求、不改动列表。（`src/views/publish/memberGuide/memberGuide.vue#L392-L402`, `src/views/publish/memberGuide/memberGuide.vue#L433-L436`, `src/views/publish/memberGuide/memberGuide.vue#L457-L460`, `src/views/publish/memberGuide/memberGuide.vue#L462-L477`）
- **边界/异常**：批量生成弹窗内切换分支机构，但当前账号不具备 $independentBranch 能力 → changeBranch 中 if (!this.$independentBranch) return 直接返回，不重拉 /admin/job/branchAllJob，也不会出现分支下拉（下拉本身带 v-if="this.$independentBranch"）。（`src/views/publish/memberGuide/memberGuide.vue#L519-L524`, `src/views/publish/memberGuide/memberGuide.vue#L130-L139`）
- **边界/异常**：删除的是当前页最后一条记录且当前不是第 1 页 → delUpdatePage({oldPage, data}) 返回 oldPage - 1（data.length <= sum && oldPage > 1），先把 page 改为上一页再 requestList，避免落在空页。（`src/views/publish/memberGuide/memberGuide.vue#L411-L412`, `src/common/mixins/commonMixins.js#L67-L73`）

## 八、待核实项与不确定性

- **[other]**（`refId=None`）：批量操作条的「上线 / 下线 / 删除」实际调用 src/api/member.js 的 batchPublishMemberGuide 与 batchDeleteMemberGuide，这两个导出未在页面契约 apiCalls 中登记为独立 callId（契约仅登记 9 条），因此未写入任何 coveredCallIds；其入参为 shId + ids（选中行 id 逗号拼接），batchPublish 另带 publishStatus。（`src/views/publish/memberGuide/memberGuide.vue#L159-L169`, `src/views/publish/memberGuide/memberGuide.vue#L541-L580`）
- **[conditional_shared_component]**（`refId=None`）：表格组件 xhy-table（impactCertainty=conditional）内部行为未展开：批量条显隐依赖组件内 selectedRows 与 $slots.batch，mounted 时把 el-table 的全部方法代理到自身（requestList 调用的 clearSelection 走此代理），表高按 document.documentElement.clientHeight - 280 - heightOffset 计算，另混入 tableMixins。（`src/components/xhyTable/xhyTable.vue#L4-L13`, `src/components/xhyTable/xhyTable.vue#L41-L45`, `src/components/xhyTable/xhyTable.vue#L71-L107`）
