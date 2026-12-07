# `/org/JobSetting` — 机构管理 > 职务设置

- **`pageId`**：`org__JobSetting` · **菜单域**：`org` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/member/jobSetting.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L913-L920`

## 一、页面概览

「职务设置」页（/org/JobSetting）位于「机构管理 -> 职务设置」，是协会任职职务（机构职务）字典的维护页。同一份 jobSetting.vue 组件按路由名切换页签语义：created 中 syncJobTypeFromRoute 因 $route.name === 'orgJobSetting' 把 showJobType 固定为 '2'，jobType 恒为 2（任职职务），且 el-tabs 被 v-if="!lockJobType" 挡住（lockJobType 恒为 true），所以本页不渲染页签。首屏依次加载角色等级列表、会员编号标签字典，再由 getRoleList 的回调触发列表 /admin/job/listV2；页面支持职务新增/编辑/删除、表格拖拽排序、按角色等级与分支机构类型筛选。「更多操作」下拉在本页真正可用的只有三项：任职字段（v-if="jobType === 2" 且 v-permission="3"，handleMoreCommand 的 command='offerField' 走 $router.push('/form/fieldIntegration?tab=offer')）、任职编号设置（v-if="jobType === 2"，command='offerNoRule' 调 goOfferNoRule() 走 $router.push('/user/offerNoRule')）、报名折扣（无 v-if 恒渲染，command='discount' 调 discountSet() 在原地打开「报名折扣基本设置」弹窗，只读写任职折扣配置，不发生路由跳转）；「角色设置」「会员字段」「会员编号」位于 <template v-if="jobType === 1"> 内、「会费缴纳」为 v-if="jobType === 1" 项，本页 jobType 恒为 2 故这四项不渲染、不可达，其对应 $router.push 目标 /form/fieldIntegration?tab=member、/user/MemberNo、/finance/paySet 也只在复用本组件的「会员等级」路由下触发（本页源码全部 $router.push 共 5 处：/form/fieldIntegration×2、/user/MemberNo、/user/offerNoRule、/finance/paySet）。列表主体与拖拽手柄分别由共享组件 comp__components__xhyTable__xhyTable 与 comp__components__column__DraggedSvg 承载，共 15 处接口调用点关联 13 条 xhy-api 后端路由。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「机构管理 -> 职务设置」进入 /org/JobSetting；父路由 /org 配置了 redirect: '/org/JobSetting'，因此访问 /org 也会落到本页。同一组件（src/views/member/jobSetting.vue）还被「会员等级」页复用（route name 为 JobSetting、meta.title 为「会员等级」），本页只是其中 jobType=2 的分支。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/org/JobSetting`） · 静态隐藏：`False`
- 静态路由表未声明隐藏标记（staticHidden: false），没有配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内，只声明了 meta.title「职务设置」
- 左侧导航显隐由 permission.js 第 42–44 行重算：本路由没有 meta.adminPerm，走 checkPathExistence(role, '/org', '/org/JobSetting') 分支，后端返回的 res.path 含该路径时 child.meta.hidden 为 false（菜单显示），未返回时为 true（菜单隐藏）；该重算只影响左侧菜单展示，不改变路由是否注册

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 免登录白名单内：permission.js 第 158 行先放行白名单，本路由不命中，随后第 160 行要求 shId / adminId / Authorization 三者齐备，缺失时重定向到 /login
- 登录后动态路由由 addRoutes 全量注册；beforeEach 只在第 170–178 行按登录态与 to.matched[].meta.adminPerm 做拦截，本路由没有配置 meta.adminPerm，也没有 physicalRoutePruningGates，因此不按后端菜单路径做 URL 直达拦截，也不裁剪路由注册

### 2.3 页内控件门控（`uiElementGuards`）
- 「会员等级 / 任职职务」页签 el-tabs 受 v-if="!lockJobType" 控制，lockJobType 在 data 中恒为 true（文件内无任何赋值处），因此本页不渲染页签，页签语义完全由路由名决定
- 分支机构筛选框（@change="onBranchChange"）仅在 !branchIdMixin && haveBranch && jobType === 1 && $independentBranch 时渲染，本路由 jobType 恒为 2 故不渲染；取而代之渲染 v-if="jobType === 2" 的「分支机构类型」下拉（branchTypeList 把 branchTypeName 为「分支机构」的项改名为「理事会」）
- 「重置排序」按钮受 v-if="jobType === 1" 与 v-perm="'jobSetting.resetSort'" 双重控制；「角色设置」「会员字段」「会员编号」三个下拉项包在 <template v-if="jobType === 1"> 内，「会费缴纳」项也是 v-if="jobType === 1"；以上入口在本页（jobType=2）均不渲染
- 「任职字段」下拉项受 v-if="jobType === 2" 与 v-permission="3" 控制，「任职编号设置」受 v-if="jobType === 2" 控制，「报名折扣」无 v-if 恒渲染
- 「添加会员等级/任职职务」按钮受 v-if="!isSelectedBranchSpecialCommittee" 控制；isSelectedBranchSpecialCommittee 在 jobType !== 1 时直接返回 false，故本页恒显示该按钮
- 表格行内「编辑」「删除」按钮仅在 scope.row.roleCode !== 5 && scope.row.roleCode !== 4 时渲染；名称列的「当前协会不适用」标签由 isJobMemberTypeMismatched(row) 控制，该方法在 jobType !== 1 或协会为混合会员类型时直接返回 false，本页 jobType 恒为 2，故该标签不会出现
- 弹窗内「角色等级」下拉 :disabled="!!currentJobID && adminInfo.isAdmin * 1 < 3"：编辑既有职务且当前管理员级别低于 3 时锁定不可改
- 「适用会员类型」表单项与表格列仅在 jobType === 1 && $isMixedMemberType() 时渲染，「个人」「单位」勾选框分别由 $allowMemberType(1) / $allowMemberType(2) 控制；「实价」表格与「终身价/会费标准」随 isLegacyLifetimeFeeMode（jobType === 1 && feeType === 3 && pricingVersion !== 2）切换

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：13 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 15 个调用点关联 13 条 xhy-api 后端路由，均需经 org.springframework.security.web.authentication.AuthenticationFilter 与 com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装通过 handleCommonParams 注入 shId / branchId，并附加 md5 签名与 signTimeStamp 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 首行调用 this.syncJobTypeFromRoute()：因 this.$route.name === 'orgJobSetting' 把 showJobType 置为 '2'，计算属性 jobType 恒为 2（任职职务）。紧接着在同一 created 内、未加 await 调用 this.getRoleList() 请求 /admin/role/list（shId = this.$getShId()、filter = true）。（覆盖 `callId`: org__JobSetting__c002__getRoleList）；结果：响应写入 roleList（经 roleList.filter(item => item.roleCode * 1 <= 3) 过滤）并把 roleCode 置 0，供筛选下拉与弹窗「角色等级」复用；该请求与紧随其后的 getMemberNoTagList 按源码顺序同步发起、无 await 阻塞、异步并发完成。 （证据：`src/views/member/jobSetting.vue#L491-L493`, `src/views/member/jobSetting.vue#L664-L666`, `src/views/member/jobSetting.vue#L678-L688`）
2. **[created]** 条件：无条件（与 getRoleList 同一 created 内，未加 await，两者并发） → 调用 this.getMemberNoTagList() 请求 /admin/classification/getList（shId、page = 1、size = 0、type = 11），拉取「会员编号标签」字典候选。（覆盖 `callId`: org__JobSetting__c003__classificationList）；结果：errno === 0 时把 res.data.list 写入 memberNoTagList（「会员编号标签」下拉数据源，但该表单项仅在 jobType === 1 的弹窗内渲染，本页 jobType=2 不展示）；errno !== 0 时仅 $message.warning(res.errmsg)，memberNoTagList 保持空数组。 （证据：`src/views/member/jobSetting.vue#L497`, `src/views/member/jobSetting.vue#L690-L700`）
3. **[created]** 条件：仅在 getRoleList 的 then 回调执行时（即 order 1 的 /admin/role/list 响应返回后，属串行依赖） → getRoleList 的 .then 在写入 roleList 后调用 this.requestList()：按 jobType 组装参数——shId、type = this.jobType(2)；因 this.roleCode 刚被置为 0 属假值，roleCode 不进入参数；jobType === 2 分支传 branchType = this.branchType（初始 1）、branchId = -1。随后 GET /admin/job/listV2。（覆盖 `callId`: org__JobSetting__c005__memberJobList）；结果：请求先执行 this.loading = false 结束骨架；errno === 0 时写入 tableData、count 并给每行补 index、重算 nextMaxSort，errno !== 0 时只 $message.warning(res.errmsg) 并保留旧表格数据。 （证据：`src/views/member/jobSetting.vue#L682-L687`, `src/views/member/jobSetting.vue#L746-L775`）
4. **[mounted]** 条件：无条件 → mounted 调用 this.changeTableHeight()（tableHeight = document.documentElement.clientHeight - 300）与 this.initializeSortable()；后者以 initDraggableUtil({context: this, listName: 'tableData', apiMethod: updateJobSort, callback: this.requestList}) 把列表 tbody 初始化为可拖拽。created 中另注册 window.onresize → changeTableHeight，destroyed 时把 window.onresize 置为空函数。；结果：表格高度随窗口自适应；xhy-table 渲染的 tbody 具备拖拽排序能力，拖动行后由工具函数节流调用 updateJobSort 并回调 requestList 刷新列表。 （证据：`src/views/member/jobSetting.vue#L494-L496`, `src/views/member/jobSetting.vue#L509-L517`, `src/views/member/jobSetting.vue#L633-L640`, `src/views/member/jobSetting.vue#L210-L214`）

## 四、用户核心交互流

### 按角色等级 / 分支机构类型筛选职务列表（`flow_filter_list`）
- **触发入口**：`角色等级下拉（请选择角色等级）与分支机构类型下拉` / `@change="requestList"`（`src/views/member/jobSetting.vue#L13-L18`, `src/views/member/jobSetting.vue#L37-L42`）
- **前置条件**：「角色等级」下拉恒显示，选项为「全部角色」(value 0) 与 roleList；「分支机构类型」下拉仅在 jobType === 2 时渲染（本路由 created 已固定 jobType=2，故可见）；「分支机构」下拉（@change="onBranchChange"）仅在 !branchIdMixin && haveBranch && jobType === 1 && $independentBranch 时渲染，本页不渲染
  1. 条件：无条件 → 选择角色等级后触发 requestList()：仅当 this.roleCode 为真值时才把 roleCode 放入参数；jobType === 2 时 params.branchType = this.branchType、params.branchId = -1，jobType === 1 时 params.branchId = this.branchId || this.branchIdMixin。 → 结果：按所选角色等级重新拉取当前页签职务列表并刷新顶部总数（与首屏 order 3 是同一个 memberJobList 调用点，callId 见 org__JobSetting__c005__memberJobList）。 （`src/views/member/jobSetting.vue#L13-L18`, `src/views/member/jobSetting.vue#L746-L758`）
  2. 条件：仅在 jobType === 2（「分支机构类型」下拉可见）时 → 切换「分支机构类型」下拉（选项来自 branchTypeList，branchTypeName 为「分支机构」的项显示为「理事会」，并为 branchType === 1 的项排到最前），触发 requestList() 且请求参数 branchType 取所选值。 → 结果：按分支机构类型重新拉取任职职务列表；同一方法再次调用，callId 仍为 org__JobSetting__c005__memberJobList。 （`src/views/member/jobSetting.vue#L37-L42`, `src/views/member/jobSetting.vue#L462-L472`）

### 添加任职职务（新增弹窗 + 提交）（`flow_add_job`）
- **触发入口**：`添加任职职务` / `@click="popupDialog_add()"`（`src/views/member/jobSetting.vue#L65`）
- **前置条件**：按钮受 v-if="!isSelectedBranchSpecialCommittee" 控制；isSelectedBranchSpecialCommittee 在 jobType !== 1 时直接返回 false，故本页（jobType=2）恒显示；currentJobID 在打开前被清空，弹窗标题渲染为「新增」
  1. 条件：无条件 → popupDialog_add() 重置 formJob（roleCode 置 3、canApply 置 1、applyLimitJobId 置 -1、memberFeePriceConfig 重建空配置等），并在 jobType === 2 时调用 this.getMemberLevelList() 请求 /admin/job/listV2（shId、type = 1、branchId = this.branchIdMixin || 0）填充「申请限制」下拉的会员等级候选；最后 this.dialogVisible = true。（`callId`: org__JobSetting__c004__memberJobList） → 结果：弹窗以空白表单打开；memberLevelList 就绪后「申请限制」可选「不限制」(-1)、「不允许申请」(0) 或「某等级及以上」。 （`src/views/member/jobSetting.vue#L825-L848`, `src/views/member/jobSetting.vue#L703-L715`, `src/views/member/jobSetting.vue#L153-L161`）
  2. 条件：无条件（提交前依次校验） → 点击「提 交」→ submit()：先校验 jobName 非空、desc 非空、jobType === 1 && $isMixedMemberType() 时 memberTypeList 非空，再 syncLegacyLifetimePrice 并校验 validateMemberFeePriceConfig() 通过；随后以 formJob 副本组装 params（补 shId、type）。jobType === 1 分支内才校验可关注专委会数为 0–999 整数并删除 membershipFees/feeType/payYear/skipElection；jobType === 2 分支（本页）删除 membershipFees/memberFeeAnnualStandardPrice/payIntegral/feeType/addressBookDisplay/tagId/payYear/canApply/externalDisplayName/memberFeePriceConfig/maxCommitteeFollow，并补 branchType/applyLimitJobId/skipElection。memberTypeList 统一删除；tagId 为空时先置 '0'，但 jobType === 2 分支随后又 delete params.tagId。因 currentJobID 为空走 requestAdd(params)，其中 params.branchId = this.branchId || this.branchIdMixin。（`callId`: org__JobSetting__c009__memberJobAdd） → 结果：回调以 $message[res.errno === 0 ? 'success' : 'warning'](res.errmsg) 提示，errno === 0 时再 requestList() 刷新列表；submit 末尾无条件把 dialogVisible 置 false 关闭弹窗。 （`src/views/member/jobSetting.vue#L953-L1024`, `src/views/member/jobSetting.vue#L807-L813`, `src/views/member/jobSetting.vue#L168`）

### 编辑任职职务（回显弹窗 + 提交更新）（`flow_edit_job`）
- **触发入口**：`编辑` / `@click="popupDialog_modify(scope.row)"`（`src/views/member/jobSetting.vue#L249`）
- **前置条件**：「编辑」按钮仅在 scope.row.roleCode !== 5 && scope.row.roleCode !== 4 时渲染（roleCode 为 4 或 5 的行不显示编辑入口）；popupDialog_modify 收到空 row 时直接 return，不打开弹窗
  1. 条件：仅在 row 非空时 → popupDialog_modify(row) 先记录 editingLegacyFeeType = Number(row.feeType) || 1 与 editingMemberFeePricingVersion，再按 row 逐字段回填 formJob（roleCode 缺省 3、memberType 拆位成勾选数组、tagId 为空则置 ''、applyLimitJobId 缺省 -1、skipElection 转布尔），最后 currentJobID = row.id、dialogVisible = true；jobType === 2 时同样调用 getMemberLevelList() 准备「申请限制」候选。 → 结果：弹窗标题渲染为「修改」，表单回显所选职务的等级、会费、申请限制等字段（同一 getMemberLevelList 方法，callId 见 org__JobSetting__c004__memberJobList）。 （`src/views/member/jobSetting.vue#L850-L875`, `src/views/member/jobSetting.vue#L70-L72`）
  2. 条件：无必填校验不通过（校验逻辑与新增一致） → 点击「提 交」→ submit()，校验通过后因 this.currentJobID 非空走 requestUpdate(params)：先补 params.branchId = this.branchId || this.branchIdMixin，再以 memberJobUpdate(params, this.currentJobID) 请求 /admin/job/{id}/update。（`callId`: org__JobSetting__c008__memberJobUpdate） → 结果：以 $message[res.errno === 0 ? 'success' : 'warning'](res.errmsg) 提示，errno === 0 时 requestList() 刷新列表；弹窗关闭。 （`src/views/member/jobSetting.vue#L799-L805`, `src/views/member/jobSetting.vue#L1017-L1024`）

### 删除任职职务（二次确认）（`flow_delete_job`）
- **触发入口**：`删除` / `@click="delJob(scope.row)"`（`src/views/member/jobSetting.vue#L250`）
- **前置条件**：「删除」按钮仅在 scope.row.roleCode !== 5 && scope.row.roleCode !== 4 时渲染；row.id 为空时方法直接 return，不弹二次确认
  1. 条件：仅在 row.id 存在时 → await this.$confirm(`您确定要删除职务【${jobname}】吗？删除后关联数据会丢失且不可恢复，请谨慎操作！`, '提示', {type: 'warning', dangerouslyUseHTMLString: true}) 二次确认，确认后调用 requestDelete(row.id) 请求 /admin/job/delete（shId、id）。（`callId`: org__JobSetting__c006__memberJobDelete） → 结果：errno === 0 时提示「删除成功！」并 requestList() 刷新；errno !== 0 仅 warning 提示。取消确认时 $confirm 抛错且方法内无 try/catch，删除请求不会发出。 （`src/views/member/jobSetting.vue#L1027-L1038`, `src/views/member/jobSetting.vue#L777-L786`）

### 重置职务排序（`flow_reset_sort`）
- **触发入口**：`重置排序` / `@click="resetSorting()"`（`src/views/member/jobSetting.vue#L46`）
- **前置条件**：按钮受 v-if="jobType === 1" 与 v-perm="'jobSetting.resetSort'" 双重控制；本路由 created 已把 jobType 固定为 2，故本页不渲染该按钮，仅复用同一组件的「会员等级」路由（route name: JobSetting）可见
  1. 条件：无条件（点击后先二次确认） → resetSorting() 先 await this.$confirm('您确定要重置排序吗？', '提示', {type: 'warning'})，确认后 await resetJobSort({shId: this.$getShId(), branchId: this.branchId})。（`callId`: org__JobSetting__c010__resetJobSort） → 结果：按 res.errno === 0 提示成功或失败，成功后 requestList() 重新拉取已重置的排序；取消确认则 $confirm 抛错、resetJobSort 不会发出。 （`src/views/member/jobSetting.vue#L815-L823`）

### 会员角色设置（批量改角色命名）（`flow_role_set`）
- **触发入口**：`更多操作 → 角色设置，弹窗内「确 定」` / `@command="handleMoreCommand"（command='roleSet' → popupDialog_setMemberLevel()）与 @click="submit_setMemberLevel"`（`src/views/member/jobSetting.vue#L48-L54`, `src/views/member/jobSetting.vue#L205`）
- **前置条件**：「角色设置」下拉项包在 <template v-if="jobType === 1"> 内并受 v-perm="'jobSetting.levelSetting'" 控制；本路由 jobType 恒为 2，故本页不渲染该入口，仅「会员等级」路由可见；roleList 已由 created 的 getRoleList 加载完成，弹窗按 roleList 深拷贝出 roleListTemp
  1. 条件：仅在 command === 'roleSet' 时 → handleMoreCommand 调 popupDialog_setMemberLevel()：置 dialogVisible_setMemberLevel = true，并用 JSON.parse(JSON.stringify(this.roleList)) 生成可编辑副本 roleListTemp，输入框以 roleMap[item.roleCode] 作 placeholder（-1 会长 / 1 副会长 / 2 理事 / 3 会员）。 → 结果：打开「会员角色设置」弹窗，逐行列出角色值（index + 1）与角色命名输入框（maxlength 6、minlength 2）。 （`src/views/member/jobSetting.vue#L596-L600`, `src/views/member/jobSetting.vue#L641-L645`, `src/views/member/jobSetting.vue#L187-L208`）
  2. 条件：无条件（点击「确 定」后） → submit_setMemberLevel()：先为 roleName 为空的项补 roleMap 默认名，再 updateRole(JSON.stringify(roleListTemp)) 请求 /admin/role/updateRole；errno === 0 时提示「设置成功」后调用 this.getRoleList()（该方法非 async 且未 return 内部 Promise，此处 await 空转、不构成串行门槛，实为并发发起），随即关闭弹窗，角色列表与列表刷新在 getRoleList 的 .then 回调中异步完成。（`callId`: org__JobSetting__c001__updateRole） → 结果：角色命名批量保存成功则刷新 roleList 并关闭弹窗；errno !== 0 时仅 $message.warning(res.errmsg) 且弹窗保持打开，便于继续修改。 （`src/views/member/jobSetting.vue#L646-L659`, `src/views/member/jobSetting.vue#L421-L427`）

### 更多操作 → 任职字段 / 任职编号设置（`flow_more_offer`）
- **触发入口**：`更多操作（任职字段 / 任职编号设置）` / `@command="handleMoreCommand"`（`src/views/member/jobSetting.vue#L48-L63`, `src/views/member/jobSetting.vue#L58-L59`）
- **前置条件**：两项均受 v-if="jobType === 2" 控制，本页（jobType=2）渲染；「任职字段」另受 v-permission="3" 控制（管理员级别不足时不显示）
  1. 条件：仅在 command === 'offerField' 时 → this.$router.push({path: '/form/fieldIntegration', query: {tab: 'offer'}})。 → 结果：跳转到「字段管理」页（form__fieldIntegration，router meta.title 为「字段管理」）并定位到任职字段页签。 （`src/views/member/jobSetting.vue#L604-L606`, `src/views/member/jobSetting.vue#L58`）
  2. 条件：仅在 command === 'offerNoRule' 时 → handleMoreCommand 调 this.goOfferNoRule()，其中 this.$router.push({path: '/user/offerNoRule'})。 → 结果：跳转到任职编号规则页（user__offerNoRule）；源码注释说明一个协会一套规则、不区分分支机构。 （`src/views/member/jobSetting.vue#L610-L612`, `src/views/member/jobSetting.vue#L621-L624`, `src/views/member/jobSetting.vue#L59`）

### 更多操作 → 会员字段 / 会员编号 / 会费缴纳（会员等级页专用入口）（`flow_more_member_level`）
- **触发入口**：`更多操作（会员字段 / 会员编号 / 会费缴纳）` / `@command="handleMoreCommand"`（`src/views/member/jobSetting.vue#L53-L57`, `src/views/member/jobSetting.vue#L61`）
- **前置条件**：三项均受 v-if="jobType === 1" 控制：「会员字段」是 <template v-if="jobType === 1"> 内的 v-permission="3" 项，「会员编号」另受 v-perm="'jobSetting.memberNumber'" 控制，「会费缴纳」是 v-if="jobType === 1" 项；本路由 jobType 恒为 2，故这三个入口在本页不渲染，只在复用同一组件的「会员等级」路由下出现
  1. 条件：仅在 command === 'memberField' 时 → this.$router.push({path: '/form/fieldIntegration', query: {tab: 'member'}})。 → 结果：跳转到「字段管理」页的会员字段页签（form__fieldIntegration）。 （`src/views/member/jobSetting.vue#L601-L603`, `src/views/member/jobSetting.vue#L55`）
  2. 条件：仅在 command === 'memberNo' 时 → this.$router.push({path: '/user/MemberNo'})。 → 结果：跳转到会员编号规则页（user__MemberNo）。 （`src/views/member/jobSetting.vue#L607-L609`, `src/views/member/jobSetting.vue#L56`）
  3. 条件：仅在 command === 'paySet' 时 → handleMoreCommand 调 this.paySet()，其中 this.$router.push({path: '/finance/paySet'})。 → 结果：跳转到会费缴纳设置页（finance__paySet）。 （`src/views/member/jobSetting.vue#L616-L617`, `src/views/member/jobSetting.vue#L1056-L1060`, `src/views/member/jobSetting.vue#L61`）

### 报名折扣基本设置（会员等级折扣 / 任职折扣分别读写）（`flow_discount`）
- **触发入口**：`更多操作 → 报名折扣，弹窗内「确 定」` / `@command="handleMoreCommand"（command='discount' → discountSet()）与 @click="saveDiscountSet"`（`src/views/member/jobSetting.vue#L60`, `src/views/member/jobSetting.vue#L287`）
- **前置条件**：「报名折扣」下拉项无 v-if，本页恒渲染；discountType 计算属性：jobType === 2 取 2（任职折扣），否则取 1（会员等级折扣）；isOfferDiscount = discountType === 2，决定折扣开关写在 couponConfig.offerDiscount 还是 couponConfig.discount
  1. 条件：仅在 command === 'discount' 时（discountSet 第一句 await） → await this.getDiscountJobs()：jobType === 2 分支请求 memberJobList({shId, type: 2, branchId: -1, branchType: 0})（注释：任职职务库固定 branch_id=0，branchType 传 0 表示不按机构类型过滤）并把每行映射为 {jobName, id, branchTypeName: getBranchTypeName(item.branchType), discount: 10}；jobType === 1 分支请求 memberJobsByBranch({shId, branchId: 0}) 并映射为 {jobName, id, discount: 10}。（`callId`: org__JobSetting__c011__memberJobList, org__JobSetting__c012__memberJobsByBranch） → 结果：折扣弹窗的职务候选 jobs 就绪（任职页每行额外带分支机构类型名，列表用 el-form-item 逐行渲染折扣输入）。 （`src/views/member/jobSetting.vue#L1062-L1084`, `src/views/member/jobSetting.vue#L1045-L1048`）
  2. 条件：仅在 localStorage 中没有 couponConfig（getCouponConfig 内 if (!couponConfig)）时发出接口；命中本地缓存则直接 JSON.parse 不发包 → await this.getCouponConfig()：先 getLocal('couponConfig')，未命中才请求 globalConfig({shId: this.$getShId()})，errno === 0 且 res.data.couponConfig 存在时 JSON.parse 到 this.couponConfig 并 setLocal('couponConfig', JSON.stringify(this.couponConfig))。（`callId`: org__JobSetting__c013__globalConfig） → 结果：couponConfig 就绪后 discountOpen 计算属性（按页签读 offerDiscount / discount）才反映真实开关状态。 （`src/views/member/jobSetting.vue#L1091-L1106`, `src/views/member/jobSetting.vue#L481-L488`）
  3. 条件：仅在 this.discountOpen 为真（couponConfig.offerDiscount 或 couponConfig.discount 为真）时 → await this._getChamberDiscount() 请求 getChamberDiscount({shId: this.$getShId(), type: this.discountType})；当 res.data.config 与 res.data.id 都存在时，把 config 数组按 id 建映射，逐行覆盖 this.jobs[i].discount。（`callId`: org__JobSetting__c014__getChamberDiscount） → 结果：已保存的折扣值回填到「报名折扣基本设置」弹窗各行输入框（未命中行保持默认 10 折）。 （`src/views/member/jobSetting.vue#L1108-L1126`, `src/views/member/jobSetting.vue#L1049-L1051`）
  4. 条件：无条件（前三步 await 全部完成后） → this.discountSetShow = true 打开弹窗（el-dialog 标题固定为「报名折扣基本设置」）：折扣开关所在表单项的 label 按 isOfferDiscount 显示「任职折扣」或「报名折扣」，开关为 discountOpen（el-switch），开关打开后每行出现 el-input-number（:max 10、:min 0、:precision 1、:step 1），行标签取 item.jobName。 → 结果：展示折扣开关与各职务折扣值（0 代表免费、10 代表原价），提示文案按页签区分会员等级折扣与任职折扣。 （`src/views/member/jobSetting.vue#L1052-L1053`, `src/views/member/jobSetting.vue#L257-L290`）
  5. 条件：无条件（点击「确 定」后） → saveDiscountSet() 请求 saveChamberDiscount({shId, type: this.discountType, config: this.jobs.map(item => ({jobName: item.jobName, id: item.id, discount: item.discount})), couponConfig: this.couponConfig})。（`callId`: org__JobSetting__c015__saveChamberDiscount） → 结果：errno === 0 时提示「操作成功」、关闭弹窗并 setLocal('couponConfig', JSON.stringify(this.couponConfig)) 回写本地缓存；errno !== 0 只 warning 提示且弹窗保持打开。 （`src/views/member/jobSetting.vue#L1128-L1144`, `src/views/member/jobSetting.vue#L287`）

### 启用/禁用职务（弹窗无入口，界面不可达）（`flow_forbidden`）
- **触发入口**：`禁用/启用弹窗「确 定」（弹窗标题按 forbiddenFlag === 0 ? '启用' : '禁用' 切换）` / `@click="submit_forbidden"`（`src/views/member/jobSetting.vue#L174-L184`）
- **前置条件**：该弹窗（dialogVisible_forbidden）的唯一打开方法 popupDialog_forbidden(row) 在整个文件的模板中没有任何绑定，即无入口、界面不可达；流程保留是因为 confirm 按钮与 requestforbidden 的绑定确实存在；forbiddenFlag 由 popupDialog_forbidden 依据 row.forbidden 取反：原值 1 时提示「您确定要启用X吗？」并置 0，否则提示「您确定要禁用X吗？」并置 1
  1. 条件：无条件（弹窗已打开时点击「确 定」） → submit_forbidden() 调用 requestforbidden(this.id) 请求 /admin/job/forbid（shId、id、isForbid = this.forbiddenFlag），随后把 dialogVisible_forbidden 置 false 关闭弹窗。（`callId`: org__JobSetting__c007__memberJobForbid） → 结果：errno === 0 时无成功文案、直接 requestList() 刷新列表；errno !== 0 仅 $message.warning(res.errmsg)。 （`src/views/member/jobSetting.vue#L788-L797`, `src/views/member/jobSetting.vue#L1040-L1043`, `src/views/member/jobSetting.vue#L890-L903`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `org__JobSetting__c001__updateRole` | 确 定 | `POST /admin/role/updateRole` | `abfffe76fbacbbe9f86febd8cb6a29b25a99379e128580140af2caee06d3fabd` | - | `src/views/member/jobSetting.vue#L651` |
| `org__JobSetting__c002__getRoleList` | getRoleList | `GET /admin/role/list` | `d0b11412a10fcaef187b58b5550194a47a6e5eed96e6a7aa4df7ade6a0f55b25` | - | `src/views/member/jobSetting.vue#L679-L682` |
| `org__JobSetting__c003__classificationList` | getMemberNoTagList | `GET /admin/classification/getList` | `965f01305ce57eca1eed12ea263c3adaeace41e3e5ee142ae1e3a17804b2c62b` | - | `src/views/member/jobSetting.vue#L691-L696` |
| `org__JobSetting__c004__memberJobList` | getMemberLevelList | `GET /admin/job/listV2` | `ec6caabed992e66bb1d1262d2d2cfcfac9c63ac7b7e62b9587eea1c42727e8c9` | - | `src/views/member/jobSetting.vue#L704-L708` |
| `org__JobSetting__c005__memberJobList` | 请选择角色等级 | `GET /admin/job/listV2` | `ec6caabed992e66bb1d1262d2d2cfcfac9c63ac7b7e62b9587eea1c42727e8c9` | - | `src/views/member/jobSetting.vue#L759` |
| `org__JobSetting__c006__memberJobDelete` | requestDelete | `POST /admin/job/delete` | `0d892442e837c57f23a13b2eef8d7040a39bcb260331b95ab24a525a6c964563` | - | `src/views/member/jobSetting.vue#L778-L781` |
| `org__JobSetting__c007__memberJobForbid` | requestforbidden | `POST /admin/job/forbid` | `0c89fba0265068bf740eb491e855d120f2aaa357af714b1aa978214b219cd8b1` | - | `src/views/member/jobSetting.vue#L789-L793` |
| `org__JobSetting__c008__memberJobUpdate` | requestUpdate | `POST /admin/job/{*}/update` | `3ce53077b7121e564a7d9510c39a05370e5e32f678417d876a281afe959ca2c2` | - | `src/views/member/jobSetting.vue#L801` |
| `org__JobSetting__c009__memberJobAdd` | requestAdd | `POST /admin/job/add` | `a394614354d77a6b61cf654edebeaae9f7c27cd42a9b6f1cde33b4977fc22b62` | - | `src/views/member/jobSetting.vue#L809` |
| `org__JobSetting__c010__resetJobSort` | 重置排序 | `GET /admin/job/resetJobSort` | `c4323bd50662c238d7799b5ed3a6bba46b60a55304076ab3cac618ea7b80033b` | - | `src/views/member/jobSetting.vue#L818` |
| `org__JobSetting__c011__memberJobList` | getDiscountJobs | `GET /admin/job/listV2` | `ec6caabed992e66bb1d1262d2d2cfcfac9c63ac7b7e62b9587eea1c42727e8c9` | if (this.jobType === 2) | `src/views/member/jobSetting.vue#L1066` |
| `org__JobSetting__c012__memberJobsByBranch` | getDiscountJobs | `GET /admin/job/memberJobs` | `76a17e9ba23705c7bbd1195a89960993d84b0e6f8de95bb530512c2915793dcf` | if (this.jobType === 2) { // 任职职务数据库固定 branch_id=0；branchType 传 0 表示不按机构类型过滤，一次取全部 let res = await memberJobLi | `src/views/member/jobSetting.vue#L1076` |
| `org__JobSetting__c013__globalConfig` | getCouponConfig | `GET /admin/chamberConfig/globalConfig` | `c74ce41a7914b00ea3ed122f9cda336b7918befc211c639d58d2204ac9f20fd0` | if (!couponConfig) | `src/views/member/jobSetting.vue#L1094` |
| `org__JobSetting__c014__getChamberDiscount` | _getChamberDiscount | `GET /admin/chamber/getChamberDiscount` | `eec9167dc36e1f5ea3242afc4ceb5b66d677e3a07cd50002c70a2492848e844f` | - | `src/views/member/jobSetting.vue#L1109` |
| `org__JobSetting__c015__saveChamberDiscount` | 确 定 | `POST /admin/chamber/saveChamberDiscount` | `8e2bf96f8725015335ff1f386e31c83e7c1240f6eee27e2f6396d20d00bf6c9a` | - | `src/views/member/jobSetting.vue#L1129-L1136` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `org__JobSetting__c003__classificationList` | `data.list` | `list` | 是 | - | `src/views/member/jobSetting.vue#L699` |
| `org__JobSetting__c004__memberJobList` | `data.list` | `list` | 是 | - | `src/views/member/jobSetting.vue#L710` |
| `org__JobSetting__c005__memberJobList` | `data.list` | `list` | 是 | - | `src/views/member/jobSetting.vue#L763` |
| `org__JobSetting__c005__memberJobList` | `data.count` | `count` | 是 | - | `src/views/member/jobSetting.vue#L764` |
| `org__JobSetting__c011__memberJobList` | `data.list` | `list` | 是 | - | `src/views/member/jobSetting.vue#L1067` |
| `org__JobSetting__c013__globalConfig` | `data.couponConfig` | `couponConfig` | 是 | - | `src/views/member/jobSetting.vue#L1099` |
| `org__JobSetting__c013__globalConfig` | `data.couponConfig` | `couponConfig` | 是 | - | `src/views/member/jobSetting.vue#L1100` |
| `org__JobSetting__c014__getChamberDiscount` | `data.config` | `config` | 是 | - | `src/views/member/jobSetting.vue#L1110` |
| `org__JobSetting__c014__getChamberDiscount` | `data.id` | `id` | 是 | - | `src/views/member/jobSetting.vue#L1110` |
| `org__JobSetting__c014__getChamberDiscount` | `data.config` | `config` | 是 | - | `src/views/member/jobSetting.vue#L1111` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
  - `comp__components__column__DraggedSvg`（`src/components/column/DraggedSvg.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `push` → `form__fieldIntegration`（参数：tab，`src/views/member/jobSetting.vue#L602`）
  - `push` → `form__fieldIntegration`（参数：tab，`src/views/member/jobSetting.vue#L605`）
  - `push` → `user__MemberNo`（参数：无，`src/views/member/jobSetting.vue#L608`）
  - `push` → `user__offerNoRule`（参数：无，`src/views/member/jobSetting.vue#L623`）
  - `push` → `finance__paySet`（参数：无，`src/views/member/jobSetting.vue#L1057-L1059`）

## 七、副作用与异常边界

- **[api_mutation]** `src/api/sortOrder.js#updateJobSort`：mounted 的 initializeSortable() 把 updateJobSort 作为 apiMethod 交给 initDraggableUtil（listName 'tableData'、callback this.requestList）：拖动表格行后由工具函数节流提交新排序，成功后回调 requestList 刷新。该调用以回调形式传入工具函数，未进入本页 contract 的 apiCalls，故没有对应 callId。（`src/views/member/jobSetting.vue#L311`, `src/views/member/jobSetting.vue#L633-L640`, `src/views/member/jobSetting.vue#L212-L214`）
- **[storage_write]** `localStorage:couponConfig`：getCouponConfig 首次从 /admin/chamberConfig/globalConfig 取到 couponConfig 后写本地缓存；saveChamberDiscount 成功后再次回写，使下次打开折扣弹窗可直接命中缓存不再请求配置接口。（`src/views/member/jobSetting.vue#L1099-L1102`, `src/views/member/jobSetting.vue#L1140`）
- **[route_navigation]** `form__fieldIntegration、user__offerNoRule、user__MemberNo、finance__paySet`：「更多操作」下拉共 5 个跳转项，全部走 this.$router.push：会员字段 /form/fieldIntegration?tab=member、任职字段 /form/fieldIntegration?tab=offer、会员编号 /user/MemberNo、任职编号设置 /user/offerNoRule、会费缴纳 /finance/paySet（其中会员字段/会员编号/会费缴纳仅 jobType === 1 时渲染）。（`src/views/member/jobSetting.vue#L596-L620`, `src/views/member/jobSetting.vue#L53-L63`）
- **[shared_component_open]** `comp__components__xhyTable__xhyTable`：列表主体由共享组件 xhy-table 承载（:loading、:data="tableData"、:row-key="getRowKeys"、:max-height="tableHeight"，列定义经 #column 插槽下发），组件自身不含接口调用。（`src/views/member/jobSetting.vue#L210-L255`）
- **[shared_component_open]** `comp__components__column__DraggedSvg`：表格首列 width=30 放置 DraggedSvg 作为拖拽手柄，与 mounted 的 initializeSortable 组合使行可拖动排序。（`src/views/member/jobSetting.vue#L212-L214`, `src/views/member/jobSetting.vue#L364`）

- **边界/异常**：/admin/job/listV2 返回 errno !== 0（requestList 内） → 先执行 this.loading = false 结束骨架，再 $message.warning(res.errmsg)；tableData 与 count 保持上一次结果，不会清空。（`src/views/member/jobSetting.vue#L759-L774`）
- **边界/异常**：count 为 null（首屏列表请求未返回或失败） → 页头按「总数：{{ count || 0 }}」显示 0，不抛错、不阻塞渲染。（`src/views/member/jobSetting.vue#L3`, `src/views/member/jobSetting.vue#L385`）
- **边界/异常**：popupDialog_forbidden(row)：模板未绑定该方法（仅在 L890 定义，整个模板无调用点） → 「禁用/启用职务」弹窗无入口、无法打开，submit_forbidden → requestforbidden 链路在界面上不可达；data 中的 dialogVisible_delete、deleteMsgTemplate、deleteMsg 也没有对应模板，属未使用的死代码状态。（`src/views/member/jobSetting.vue#L890-L903`, `src/views/member/jobSetting.vue#L174-L184`, `src/views/member/jobSetting.vue#L372-L378`）
- **边界/异常**：入口 v-if 依赖 jobType === 1（「重置排序」「角色设置」「会员字段」「会员编号」「会费缴纳」） → 本路由 created 中 syncJobTypeFromRoute 把 showJobType 固定为 '2'，el-tabs 又因 lockJobType 恒为 true 而不渲染，这些入口在本页不出现、不可点击；同一组件在「会员等级」路由（route name: JobSetting）下才会渲染。（`src/views/member/jobSetting.vue#L664-L666`, `src/views/member/jobSetting.vue#L4-L7`, `src/views/member/jobSetting.vue#L46-L63`）
- **边界/异常**：删除或重置排序的 $confirm 被用户取消 → await this.$confirm 抛错且方法内没有 try/catch，memberJobDelete 与 resetJobSort 都不会发出，控制台产生未处理的 Promise 拒绝提示。（`src/views/member/jobSetting.vue#L815-L823`, `src/views/member/jobSetting.vue#L1027-L1038`）
- **边界/异常**：submit() 中 validateMemberFeePriceConfig() 未通过（年度标准价为空却填了实价、价格格式非法或超过 100 万） → $message.warning 具体原因后 return，memberJobAdd / memberJobUpdate 都不会发出，弹窗保持打开。（`src/views/member/jobSetting.vue#L565-L588`, `src/views/member/jobSetting.vue#L959-L960`）
- **边界/异常**：「可关注专委会数」填了非 0–999 的整数（jobType === 1 弹窗内） → warning「可关注专委会数请填 0–999 的整数（0 表示不允许关注，留空表示不限制）」并中断提交，不做静默截断。（`src/views/member/jobSetting.vue#L978-L989`）
- **边界/异常**：watch '$route.name' 触发且 nextType 与当前 showJobType 不相等 → 调用 syncJobTypeFromRoute() 与 changeJobType()（清空 roleCode/branchId、requestList，jobType === 2 时再 getMemberLevelList）；但本路由 created 已把 showJobType 固定为 '2'，且 keepAlive=false 时切换路由会销毁组件，该 watch 实际几乎不触发。（`src/views/member/jobSetting.vue#L500-L507`, `src/views/member/jobSetting.vue#L667-L676`）
- **边界/异常**：编辑既有职务（currentJobID 非空）且当前管理员 adminInfo.isAdmin * 1 < 3 → 弹窗内「角色等级」下拉被 :disabled 锁定，无法修改等级，避免低级别管理员改动职务等级。（`src/views/member/jobSetting.vue#L82-L88`, `src/views/member/jobSetting.vue#L446`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：列表渲染、列插槽与行拖拽容器由共享组件 comp__components__xhyTable__xhyTable 承担（component 契约内 apiCallCount = 0），其内部列配置/分页等交互未在本页切片展开；拖拽排序的节流与提交细节封装在 src/utils/sortOrder.js 的 initDraggableUtil 中，updateJobSort 以回调形式传入，未纳入本页 apiCalls。（`src/views/member/jobSetting.vue#L210-L255`, `src/views/member/jobSetting.vue#L633-L640`）
- **[runtime_dependent]**（`refId=None`）：$independentBranch（分支机构筛选框可见性）、$isMixedMemberType() / $allowMemberType(1|2)（适用会员类型行与列）、$memberTypeExist（「当前协会不适用」标签）、branchIdMixin / haveBranch（mixin 从 localStorage 读取）以及 adminInfo.isAdmin 管理员级别都由 permission.js 与协会配置在运行时注入，页面分支结果依赖运行时数据。（`src/views/member/jobSetting.vue#L21`, `src/views/member/jobSetting.vue#L125-L130`, `src/views/member/jobSetting.vue#L222-L224`, `src/views/member/jobSetting.vue#L934-L940`）
- **[other]**（`refId=None`）：契约把 resetSorting / submit_setMemberLevel / paySet 等 jobType === 1 专属入口也归入本页 apiCalls；这些入口在本路由（jobType 恒为 2）不渲染，但同一组件在「会员等级」路由（route name: JobSetting）下会渲染，故按真实方法分别保留在对应交互流中，未用 uncertainties 豁免任何 callId。（`src/views/member/jobSetting.vue#L46`, `src/views/member/jobSetting.vue#L53-L63`, `src/views/member/jobSetting.vue#L664-L666`）
