# `/org/auditMemberOffer` — 机构管理 > 任职申请

- **`pageId`**：`org__auditMemberOffer` · **菜单域**：`org` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/member/memberOffer/auditMemberOffer.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L946-L953`

## 一、页面概览

「任职申请」页（/org/auditMemberOffer）位于「机构管理 -> 任职申请」，是协会分支机构任职申请的审核工作台：列表展示申请时间、申请职务、任职类型、申请所属、申请主体、流程节点与审核结果，行内支持查看申请详情、查看任职、审核记录、会员名片与结束流程。左侧菜单显隐由后端 res.path 动态重算（只影响导航展示），路由需登录态、无 meta.adminPerm 级别限制，也不按后端菜单路径拦截 URL 直达。首屏并发发起「流程节点下拉」与「申请列表」两条查询；筛选区支持分支机构/流程节点/关键词/审核状态/审核时间与重置、分页，「更多操作」下拉提供申请字段配置跳转、导出申请记录与 4 个协会级配置弹窗。页面共 5 个后端接口，界面能力主要承载于 xhy-table、member-drawer、process-log-vis、access-offer-type-dialog、apply-offer-branch-dialog、max-committee-offer-dialog、offer-payed-to-limit-dialog 等共享组件。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「机构管理 -> 任职申请」进入 /org/auditMemberOffer；也可由已登录管理员直接通过 URL 访问。菜单是否出现在左侧导航取决于后端返回的 res.path，但该菜单路径不构成对 URL 直达的拦截。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/org/auditMemberOffer`） · 静态隐藏：`False`
- 本路由位于 asyncRouterMap，未声明静态隐藏（staticHidden: false），也未配置 meta.adminPerm
- 左侧导航显隐由 permission.js 第 42–44 行按后端返回的 res.path 是否匹配 /org/auditMemberOffer 重算 child.meta.hidden：后端返回该路径时菜单显示、未返回时隐藏；该计算只影响左侧菜单展示，不影响路由注册

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 whiteList 白名单内，进入前必须有登录态：permission.js 第 158–168 行在 whiteList 之外校验 getShId()/getAdminId()/getAuthorization()，任一缺失即 next 重定向 /login
- 登录后动态路由全量 addRoutes 注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截（permission.js 第 170–178 行）；本路由无 adminPerm 级别限制，也不按后端菜单路径拦截直达，后端菜单路径只决定第一层显隐

### 2.3 页内控件门控（`uiElementGuards`）
- 分支机构筛选框仅在 `!branchIdMixin && haveBranch` 时渲染；当前登录身份绑定分会（branchIdMixin 非 0）时该筛选框不显示
- 「更多操作」下拉整体仅在 `applyType === 0 && !branchType` 时渲染（applyType 为 props 且默认 0，branchType 取自 getLocal('branchType')）
- 行操作「结束流程」同时要求 `scope.row.processId && scope.row.applyStatus !== 99 && !branchIdMixin && !branchType` 与 v-perm='joinReview.endProcess'：store.state.chamberInfo.buttonPermission 不含该动作时元素被置为 display:none
- 流程节点列的可点击状态文案仅在 `scope.row.applyStatus === 10 && [0, 3].includes(scope.row.auditStatus) && scope.row.processUserBo` 时渲染；只有 hasCurUser(processUserBo.userIds) 为真（当前管理员 ID 在 userIds 内）时才加 cursor:pointer 与审核图标，否则点击回调因 canAuth 为假直接 return
- 流程节点状态文案逐项 v-if：applyStatus 为 0 时 auditStatus 0 →「待支付」、auditStatus -1 →「已关闭」；applyStatus 为 1/5/20/30/40/60/61 时依次显示「待确认到账/等待任职审核/待表决/上传申请表/驳回重填/已通过待缴费/已通过待确认到账」；applyStatus 为 99 且 `[1,2].includes(scope.row.auditStatus)` 时显示「已通过/已拒绝」，reason 非空时附带 tooltip 展示驳回原因
- 「审核记录」按钮仅在 `scope.row.processUserBo` 存在时渲染；行下拉「会籍」仅在 `scope.row.linkId` 存在时渲染
- 任职信息弹窗在 userOfferList 为空时显示「暂无任职信息」（`!userOfferList.length`）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 5 条接口（/admin/process/getMemberApplyNodes、/admin/memberOffer/applyList、/admin/memberOffer/getUserOffers、/admin/process/finish、/admin/memberOffer/exportApplyList）在 v1 后端契约中均由 xhy-api 服务命中，受 Spring Security AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 自动注入 shId/branchId 公共参数并附加 MD5 签名与 X-CONSOLE-VERSION 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 声明为 async 但内部无 await：先把 page/pageSize/auditStatus/memberType/applyNodeId/auditSearchTimes/branchId/keyword 写入 needSetDataKeyMixin 作为离开页面时回填 Vuex 的字段，再调用 getBranchList() 仅用 branchListMixin 计算「全部 / 协会本级 / 各分支机构」下拉选项（纯本地计算，不发请求）。；结果：分支机构下拉选项就绪，筛选区与顶部「总数：{{ num }}/{{ notAuditCount }}」区域完成首屏渲染。 （证据：`src/views/member/memberOffer/auditMemberOffer.vue#L347-L353`, `src/views/member/memberOffer/auditMemberOffer.vue#L384-L395`, `src/views/member/memberOffer/auditMemberOffer.vue#L3-L15`）
2. **[created]** 条件：无条件 → 调用 getMemberApplyNodesList()：GET /admin/process/getMemberApplyNodes，参数 shId=当前协会、memberType='1'、applyType=13（任职申请）；仅当 res.errno === 0 时把 res.data 赋给 applyNodesList。（覆盖 `callId`: org__auditMemberOffer__c001__getMemberApplyNodes）；结果：「流程节点」下拉获得节点选项；接口 errno !== 0 时仅 $message.warning(res.errmsg) 后返回，下拉保持为空；请求自身 reject（http.get 网络/HTTP 异常）时 .then 不执行且方法无 catch，产生未捕获 rejection，下拉同样为空。 （证据：`src/views/member/memberOffer/auditMemberOffer.vue#L377-L383`, `src/views/member/memberOffer/auditMemberOffer.vue#L17-L22`, `src/plugins/axios.js#L325-L351`）
3. **[created]** 条件：无条件 → 调用 requestList()：getParams() 组装 shId/page/limit/auditStatus(=0)/nodeId/branchId（默认 -1，branchId 非空时改为所选分会，绑定分会 branchIdMixin 非 0 时强制覆盖为该分会），并按需追加 keyword、startTime/endTime、applyType 后 GET /admin/memberOffer/applyList；与第 2 步在 created 内按源码顺序同步发起、无 await 阻塞，异步并发完成。（覆盖 `callId`: org__auditMemberOffer__c002__offerApplyList）；结果：offerApplyList 由 http.resFn 解包 data：成功后 tableData=res.list、num=res.count、notAuditCount=res.notAuditCount 渲染列表与总数；业务 errno≠0 时 http.resFn 先弹 warning(res.errmsg) 再 reject，requestList 的 await 抛出（该方法无 try/catch，created/筛选/分页调用方也都未 await），赋值不执行、列表保留旧值，并产生未捕获 rejection（axios 响应拦截器本身只处理 errno=496 与 401/556 会话过期，不处理业务失败）。 （证据：`src/views/member/memberOffer/auditMemberOffer.vue#L449-L455`, `src/views/member/memberOffer/auditMemberOffer.vue#L429-L447`, `src/views/member/memberOffer/auditMemberOffer.vue#L347-L353`, `src/api/memberOffer.js#L4-L6`, `src/plugins/axios.js#L264-L285`, `src/plugins/axios.js#L160-L175`）

## 四、用户核心交互流

### 筛选、重置与分页查询任职申请列表（`flow_filter_and_page_list`）
- **触发入口**：`审核状态/审核时间/流程节点下拉、关键词搜索按钮、重置按钮、分页器` / `@change="seachByAudit"、@click="seachByAudit"、@change="requestList"、@click="resetSearch"、@current-change="handleCurrentChange"、@size-change="handleSizeChange"`（`src/views/member/memberOffer/auditMemberOffer.vue#L17-L29`, `src/views/member/memberOffer/auditMemberOffer.vue#L31-L55`, `src/views/member/memberOffer/auditMemberOffer.vue#L59`, `src/views/member/memberOffer/auditMemberOffer.vue#L204-L207`）
- **前置条件**：列表已由 created 首次加载（tableData/num/notAuditCount 已有值），无强制二次确认；分支机构筛选框仅在 `!branchIdMixin && haveBranch` 时可见，绑定分会身份下只能看本分会数据
  1. 条件：无条件 → 点击搜索按钮（或在输入框回车、点击清空触发 @clear）调用 seachByAudit：先把 page 置 1，再 requestList() 以 keyword/auditStatus/auditSearchTimes 等当前条件重新查询。（`callId`: org__auditMemberOffer__c002__offerApplyList） → 结果：列表回到第 1 页并按新条件刷新，num 与 notAuditCount 同步更新。 （`src/views/member/memberOffer/auditMemberOffer.vue#L24-L28`, `src/views/member/memberOffer/auditMemberOffer.vue#L424-L427`）
  2. 条件：无条件 → 「审核状态」下拉（0 待审核 / 1 已通过 / 2 已拒绝 / -1 已关闭 / 3 已忽略）或「审核时间」日期区间 change 均触发 seachByAudit → page=1 → requestList，日期值经 value-format='yyyy-MM-dd' 写入 startTime/endTime。（`callId`: org__auditMemberOffer__c002__offerApplyList） → 结果：按审核状态与审核时间区间过滤列表。 （`src/views/member/memberOffer/auditMemberOffer.vue#L31-L55`, `src/views/member/memberOffer/auditMemberOffer.vue#L424-L427`, `src/views/member/memberOffer/auditMemberOffer.vue#L442-L445`）
  3. 条件：无条件 → 「流程节点」下拉 change 直接调用 requestList（不重置 page=1），以 nodeId=applyNodeId 过滤。（`callId`: org__auditMemberOffer__c002__offerApplyList） → 结果：按所选流程节点刷新当前页数据。 （`src/views/member/memberOffer/auditMemberOffer.vue#L17-L22`, `src/views/member/memberOffer/auditMemberOffer.vue#L449-L452`）
  4. 条件：无条件 → 点击「重置」resetSearch：auditStatus=0、applyNodeId=''、branchId=''、keyword=''、auditSearchTimes=[]、page=1 后调用 requestList。（`callId`: org__auditMemberOffer__c002__offerApplyList） → 结果：筛选条件恢复默认（审核状态回到「待审核」）并重新查询第 1 页。 （`src/views/member/memberOffer/auditMemberOffer.vue#L356-L364`, `src/views/member/memberOffer/auditMemberOffer.vue#L59`）
  5. 条件：无条件 → 分页 current-change → handleCurrentChange(val)（page=val）、size-change → handleSizeChange(val)（pageSize=val 且 page 重置为 1）后调用 requestList。（`callId`: org__auditMemberOffer__c002__offerApplyList） → 结果：按新页码/每页条数加载数据，序号列按 `scope.$index + 1 + (page - 1) * pageSize` 计算。 （`src/views/member/memberOffer/auditMemberOffer.vue#L204-L207`, `src/views/member/memberOffer/auditMemberOffer.vue#L413-L422`, `src/views/member/memberOffer/auditMemberOffer.vue#L80-L84`）
  6. 条件：仅在分支机构下拉 change 时 → handleChangeBranch(val)：branchId=val、page=1 后 requestList；getParams 中若 branchIdMixin 非 0 则以绑定分会覆盖所选值。（`callId`: org__auditMemberOffer__c002__offerApplyList） → 结果：按分支机构刷新列表。 （`src/views/member/memberOffer/auditMemberOffer.vue#L9-L14`, `src/views/member/memberOffer/auditMemberOffer.vue#L396-L400`, `src/views/member/memberOffer/auditMemberOffer.vue#L438-L439`）

### 「更多操作」下拉：申请字段配置跳转、导出申请记录与协会级配置弹窗（`flow_more_actions_dropdown`）
- **触发入口**：`更多操作` / `@command="handleCommand"`（`src/views/member/memberOffer/auditMemberOffer.vue#L60-L74`）
- **前置条件**：`applyType === 0 && !branchType`（否则整个「更多操作」下拉不渲染）
  1. 条件：无条件 → 选择「申请字段配置」(command=config) → goJoinExList() → this.$router.push({path: '/user/applyOfferFormList'})。 → 结果：跳转任职申请字段配置页。 （`src/views/member/memberOffer/auditMemberOffer.vue#L560-L567`, `src/views/member/memberOffer/auditMemberOffer.vue#L407-L411`）
  2. 条件：无条件 → 选择「导出申请记录」(command=export) → exportList()：先 await this.$confirm('确认要导出申请记录吗？')，确认后以 getParams() 当前筛选参数调用 GET /admin/memberOffer/exportApplyList，再把接口返回值直接赋给 window.location.href 触发浏览器下载。（`callId`: org__auditMemberOffer__c005__exportApplyList） → 结果：确认后 exportApplyList（http.resFn）成功则把返回地址赋给 window.location.href 触发下载；业务 errno≠0 时 resFn 先 warning 再 reject，或网络异常 reject 时，exportList 无 try/catch，不执行下载赋值并产生未捕获 rejection；取消时 $confirm 抛错同样中断流程，不发起导出请求。 （`src/views/member/memberOffer/auditMemberOffer.vue#L560-L565`, `src/views/member/memberOffer/auditMemberOffer.vue#L583-L593`, `src/api/memberOffer.js#L128-L131`, `src/plugins/axios.js#L264-L285`）
  3. 条件：无条件 → 选择「可申请类型」(command=accessOfferType) → accessOfferTypeDialogVisible = true，驱动 access-offer-type-dialog 的 :visible.sync。 → 结果：打开「可申请类型」配置弹窗（弹窗内部调 globalConfig / updateGlobalConfig）。 （`src/views/member/memberOffer/auditMemberOffer.vue#L568-L570`, `src/views/member/memberOffer/auditMemberOffer.vue#L221`）
  4. 条件：无条件 → 选择「可申请机构」(command=offerApplyBranch) → offerApplyBranchDialogVisible = true。 → 结果：打开「可申请机构」配置弹窗（弹窗内部调 getOfferApplyBranchConfig / updateOfferApplyBranchConfig）。 （`src/views/member/memberOffer/auditMemberOffer.vue#L571-L573`, `src/views/member/memberOffer/auditMemberOffer.vue#L222`）
  5. 条件：无条件 → 选择「任职数量上限」(command=maxCommitteeOffer) → maxCommitteeOfferDialogVisible = true。 → 结果：打开「任职数量上限」配置弹窗（弹窗内部调 globalConfig / updateGlobalConfig）。 （`src/views/member/memberOffer/auditMemberOffer.vue#L574-L576`, `src/views/member/memberOffer/auditMemberOffer.vue#L223`）
  6. 条件：无条件 → 选择「申请缴费限制」(command=offerPayedToLimit) → offerPayedToLimitDialogVisible = true。 → 结果：打开「申请缴费限制」配置弹窗（弹窗内部调 globalConfig / updateOfferApplyPayedTo）。 （`src/views/member/memberOffer/auditMemberOffer.vue#L577-L579`, `src/views/member/memberOffer/auditMemberOffer.vue#L224`）

### 查看任职申请详情（`flow_look_apply`）
- **触发入口**：`查看` / `@click="lookApply_view(scope.row, scope.row.processUserBo && !hasCurUser(scope.row.processUserBo.userIds))"`（`src/views/member/memberOffer/auditMemberOffer.vue#L176-L179`）
- **前置条件**：行数据含 id；仅当 processUserBo 存在且当前管理员不在流程执行人 userIds 中时 onlyLook 为真（只读查看），否则为 0
  1. 条件：无条件 → lookApply_view(row, onlyLook) → this.$router.push({path: '/user/auditOffer', query: {id: row.id, onlyLook: onlyLook ? 1 : 0}})。 → 结果：进入任职申请审核详情页，onlyLook 决定是否只读。 （`src/views/member/memberOffer/auditMemberOffer.vue#L466-L474`, `src/views/member/memberOffer/auditMemberOffer.vue#L176-L179`）

### 点击流程节点状态文案直达待办审核（`flow_popup_apply`）
- **触发入口**：`流程节点列「待审核」等状态文案` / `@click="scope.row.processUserBo && popupDialog_view(scope.row, hasCurUser(scope.row.processUserBo.userIds))"`（`src/views/member/memberOffer/auditMemberOffer.vue#L136-L138`）
- **前置条件**：`scope.row.applyStatus === 10 && [0, 3].includes(scope.row.auditStatus) && scope.row.processUserBo`（否则该段文案不渲染）；当前管理员 ID 在 processUserBo.userIds 内（hasCurUser 为真），否则 popupDialog_view 首行 `if (!canAuth) return;` 直接返回、点击无响应
  1. 条件：无条件 → popupDialog_view(row, canAuth)：canAuth 为假立即 return；为真则 push /user/auditOffer，query 只带 id=row.id。 → 结果：当前节点审核人直接进入待办审核详情。 （`src/views/member/memberOffer/auditMemberOffer.vue#L457-L465`, `src/views/member/memberOffer/auditMemberOffer.vue#L136-L152`）

### 查看申请人的任职信息（`flow_view_user_offers`）
- **触发入口**：`查看任职` / `@click="viewUserOffers(scope.row)"`（`src/views/member/memberOffer/auditMemberOffer.vue#L181-L184`）
- **前置条件**：行数据需含 memberType/offerSource/linkId/subjectId/opUser 等申请主体字段；memberId 与 userId 不能同时为 0，否则仅提示『无法获取申请人信息』
  1. 条件：无条件 → viewUserOffers(row)：按 `memberType = Number(row.memberType || 0)`、`memberId = Number(row.linkId) > 0 ? Number(row.linkId) : 0`、`userId = memberType === 1 ? Number(row.subjectId || 0) : Number(row.opUser || 0)` 计算查询主体；若 `!memberId && !userId` 则 warning('无法获取申请人信息') 并中止；否则先置 userOfferList=[]、offerDialogVisible=true（弹窗标题取 offerSource === 2 时的 companyName/applySubject，否则 applySubject），再 GET /admin/memberOffer/getUserOffers。（`callId`: org__auditMemberOffer__c003__getUserOffers） → 结果：userOfferList=res 渲染所属分支机构/任职职务/任职时间；getUserOffers 经 http.resFn 包装，业务 errno≠0 时 resFn 先弹 errmsg 警告再 reject，catch 再补一条『获取任职信息失败』（失败会连续出现两条提示）；弹窗在请求前已打开，失败时保留空态并显示「暂无任职信息」。 （`src/views/member/memberOffer/auditMemberOffer.vue#L490-L510`, `src/views/member/memberOffer/auditMemberOffer.vue#L225-L240`, `src/api/memberOffer.js#L134-L136`, `src/plugins/axios.js#L264-L285`）

### 查看申请审核记录（`flow_process_log`）
- **触发入口**：`审核记录` / `@click="showProcessLog(scope.row.processUserBo.processId)"`（`src/views/member/memberOffer/auditMemberOffer.vue#L186-L188`）
- **前置条件**：`scope.row.processUserBo` 存在（按钮本身 v-if）；processId 非空（showProcessLog 首行 `if(!processId) return;`）
  1. 条件：无条件 → showProcessLog(processId) → this.$refs['processLogVis'].showProcessLog(processId) 唤起共享组件 process-log-vis。 → 结果：展示该申请的流程审核日志，导出 Word 能力由组件内部 exportProcessLog2Doc 提供。 （`src/views/member/memberOffer/auditMemberOffer.vue#L512-L516`, `src/views/member/memberOffer/auditMemberOffer.vue#L217`）

### 点击单位名称打开会员名片抽屉（`flow_open_member_card`）
- **触发入口**：`单位名称（带括号）` / `@click="row.linkId && openMemberCard(row)"`（`src/views/member/memberOffer/auditMemberOffer.vue#L96-L100`）
- **前置条件**：`row.companyName` 非空（v-if）且 `row.linkId` 非空（表达式先判 linkId）；member-drawer 已挂载（ref='memberDrawer'）
  1. 条件：无条件 → openMemberCard(row)：`if (!row?.linkId) return;` 后执行 this.$refs.memberDrawer?.openDrawer({memberId: row.linkId})。 → 结果：右侧抽屉展示该单位会员名片，会员卡信息/最近更新/跟进记录/积分等由组件内部 4 个接口提供。 （`src/views/member/memberOffer/auditMemberOffer.vue#L485-L488`, `src/views/member/memberOffer/auditMemberOffer.vue#L219`）

### 快捷结束申请流程（直接通过 / 拒绝申请）（`flow_end_process`）
- **触发入口**：`行操作「…」下拉 →「结束流程」` / `@command="cmd => handleRowCommand(cmd, scope.row)"（command=endProcess）`（`src/views/member/memberOffer/auditMemberOffer.vue#L190-L198`）
- **前置条件**：`scope.row.processId && scope.row.applyStatus !== 99 && !branchIdMixin && !branchType`；v-perm='joinReview.endProcess'：管理员 buttonPermission 不含该动作时菜单项隐藏
  1. 条件：无条件 → handleRowCommand 命中 'endProcess' → openEndProcessDialog(row.processId)：endProcessObj={currentProcessId, endProcessDialogVisible: true, endProcessInput: ''}，弹出「申请流程快捷结束」对话框。 → 结果：弹窗内可填写通过或结束原因（endProcessInput）。 （`src/views/member/memberOffer/auditMemberOffer.vue#L366-L375`, `src/views/member/memberOffer/auditMemberOffer.vue#L517-L523`, `src/views/member/memberOffer/auditMemberOffer.vue#L209-L215`）
  2. 条件：无条件 → 点击「直接通过」→ confirmEndProcessDialog() → processFinish(1)：`if (!currentProcessId) return warning('当前流程不存在')`，随后 POST /admin/process/finish，body 含 processId、shId、auditRemark=endProcessInput、auditStatus=1。（`callId`: org__auditMemberOffer__c004__processFinish） → 结果：errno===0 提示成功并调用 requestList() 刷新列表，随后 resetEndProcessObj() 关闭弹窗；errno!==0 仅 warning 提示但同样重置弹窗。processFinish 用 http.json 返回完整响应体，仅网络/HTTP 异常时 reject，此时 .then 不执行且无 catch，弹窗保持打开、无提示也不刷新，产生未捕获 rejection。 （`src/views/member/memberOffer/auditMemberOffer.vue#L525-L531`, `src/views/member/memberOffer/auditMemberOffer.vue#L533-L550`, `src/views/member/memberOffer/auditMemberOffer.vue#L213`, `src/api/member.js#L1412-L1414`, `src/plugins/axios.js#L306-L323`）
  3. 条件：无条件 → 点击「拒绝申请」→ cancelEndProcessDialog() → processFinish(-1)：同一 /admin/process/finish 接口，auditStatus=-1。（`callId`: org__auditMemberOffer__c004__processFinish） → 结果：以拒绝状态结束流程，成功后刷新列表并关闭弹窗。 （`src/views/member/memberOffer/auditMemberOffer.vue#L525-L527`, `src/views/member/memberOffer/auditMemberOffer.vue#L533-L550`, `src/views/member/memberOffer/auditMemberOffer.vue#L212`）

### 经行下拉「会籍」进入会员详情（`flow_go_membership`）
- **触发入口**：`行操作「…」下拉 →「会籍」` / `@command="cmd => handleRowCommand(cmd, scope.row)"（command=membership）`（`src/views/member/memberOffer/auditMemberOffer.vue#L190-L198`）
- **前置条件**：`scope.row.linkId` 存在（该下拉项 v-if）
  1. 条件：无条件 → handleRowCommand 命中 'membership' → lookMemberView(row) → push /user/memberView，query 只带 id=row.linkId。 → 结果：进入该会员的会员详情页。 （`src/views/member/memberOffer/auditMemberOffer.vue#L366-L370`, `src/views/member/memberOffer/auditMemberOffer.vue#L476-L483`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `org__auditMemberOffer__c001__getMemberApplyNodes` | getMemberApplyNodesList | `GET /admin/process/getMemberApplyNodes` | `94ef2902de4ff729066888eabb94c3ae315450ec5ea280dda909aee943d449af` | - | `src/views/member/memberOffer/auditMemberOffer.vue#L378` |
| `org__auditMemberOffer__c002__offerApplyList` | 请选择流程节点 | `GET /admin/memberOffer/applyList` | `e2dccda85e5da26ebc727af2f81a64e12864aa2a56bc4ef1328528ea2d82e368` | - | `src/views/member/memberOffer/auditMemberOffer.vue#L451` |
| `org__auditMemberOffer__c003__getUserOffers` | 查看任职 | `GET /admin/memberOffer/getUserOffers` | `bcd041804cd30ea68d17ef99805702ec7f61dd71f0a1d876474aa22399975d00` | if (!memberId && !userId) return this.$message.warning('无法获取申请人信息'); | `src/views/member/memberOffer/auditMemberOffer.vue#L500-L505` |
| `org__auditMemberOffer__c004__processFinish` | processFinish | `POST /admin/process/finish` | `a214973286bc31be4b2e1437750431f5d4a70aa2612c01f20fb95ba36e7b382e` | if (!currentProcessId) return this.$message.warning('当前流程不存在'); | `src/views/member/memberOffer/auditMemberOffer.vue#L543` |
| `org__auditMemberOffer__c005__exportApplyList` | exportList | `GET /admin/memberOffer/exportApplyList` | `469951d089de83737bdbdbf9cced9eee209aead974dc50342307301e5b26a3d3` | - | `src/views/member/memberOffer/auditMemberOffer.vue#L591` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
  - `comp__components__declaration__processLogVis`（`src/components/declaration/processLogVis.vue`，确定性：`conditional`）
  - `comp__components__xhyDrawer__memberDrawer`（`src/components/xhyDrawer/memberDrawer.vue`，确定性：`confirmed`）
  - `comp__components__aboutMember__accessOfferTypeDialog`（`src/components/aboutMember/accessOfferTypeDialog.vue`，确定性：`confirmed`）
  - `comp__components__aboutMember__applyOfferBranchDialog`（`src/components/aboutMember/applyOfferBranchDialog.vue`，确定性：`confirmed`）
  - `comp__components__aboutMember__maxCommitteeOfferDialog`（`src/components/aboutMember/maxCommitteeOfferDialog.vue`，确定性：`conditional`）
  - `comp__components__aboutMember__offerPayedToLimitDialog`（`src/components/aboutMember/offerPayedToLimitDialog.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `push` → `user__applyOfferFormList`（参数：无，`src/views/member/memberOffer/auditMemberOffer.vue#L408-L410`）
  - `push` → `user__auditOffer`（参数：id，`src/views/member/memberOffer/auditMemberOffer.vue#L459-L464`）
  - `push` → `user__auditOffer`（参数：id, onlyLook，`src/views/member/memberOffer/auditMemberOffer.vue#L467-L473`）
  - `push` → `user__memberView`（参数：id，`src/views/member/memberOffer/auditMemberOffer.vue#L477-L482`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyTable__xhyTable`：列表主体由 xhy-table（element el-table 二次封装）承载（ref='Table'，row-key=row => row.id）：组件把 stripe / highlight-current-row / :data 透传给内部 el-table，列通过 #column 插槽渲染，空数据由 el-table 默认空态呈现；本页未启用批量选择栏。（`src/views/member/memberOffer/auditMemberOffer.vue#L78-L202`, `src/components/xhyTable/xhyTable.vue#L1-L15`）
- **[shared_component_open]** `comp__components__xhyDrawer__memberDrawer`：点击单位名称时调用 member-drawer 的 openDrawer({memberId}) 拉取并展示会员名片（组件内部 4 个接口）。（`src/views/member/memberOffer/auditMemberOffer.vue#L219`, `src/views/member/memberOffer/auditMemberOffer.vue#L485-L488`）
- **[shared_component_open]** `comp__components__declaration__processLogVis`：「审核记录」通过 ref=processLogVis 调用 showProcessLog(processId) 唤起流程日志组件，组件内部含 exportProcessLog2Doc 导出能力。（`src/views/member/memberOffer/auditMemberOffer.vue#L217`, `src/views/member/memberOffer/auditMemberOffer.vue#L512-L516`）
- **[shared_component_open]** `comp__components__aboutMember__accessOfferTypeDialog`：「更多操作 -> 可申请类型」通过 accessOfferTypeDialogVisible 驱动 access-offer-type-dialog 的 :visible.sync 打开，弹窗内部调 globalConfig / updateGlobalConfig。（`src/views/member/memberOffer/auditMemberOffer.vue#L221`, `src/views/member/memberOffer/auditMemberOffer.vue#L568-L570`）
- **[shared_component_open]** `comp__components__aboutMember__applyOfferBranchDialog`：「更多操作 -> 可申请机构」通过 offerApplyBranchDialogVisible 驱动 apply-offer-branch-dialog 打开，弹窗内部调 getOfferApplyBranchConfig / updateOfferApplyBranchConfig。（`src/views/member/memberOffer/auditMemberOffer.vue#L222`, `src/views/member/memberOffer/auditMemberOffer.vue#L571-L573`）
- **[shared_component_open]** `comp__components__aboutMember__maxCommitteeOfferDialog`：「更多操作 -> 任职数量上限」通过 maxCommitteeOfferDialogVisible 驱动 max-committee-offer-dialog 打开，弹窗内部调 globalConfig / updateGlobalConfig。（`src/views/member/memberOffer/auditMemberOffer.vue#L223`, `src/views/member/memberOffer/auditMemberOffer.vue#L574-L576`）
- **[shared_component_open]** `comp__components__aboutMember__offerPayedToLimitDialog`：「更多操作 -> 申请缴费限制」通过 offerPayedToLimitDialogVisible 驱动 offer-payed-to-limit-dialog 打开，弹窗内部调 globalConfig / updateOfferApplyPayedTo。（`src/views/member/memberOffer/auditMemberOffer.vue#L224`, `src/views/member/memberOffer/auditMemberOffer.vue#L577-L579`）
- **[vuex_write]** `Vuex:PAGE_COMMON_STATE`：pageStateMixin：created 以 $route.fullPath 为 key 读取 pageCommonState；本页把 8 个查询字段写入 needSetDataKeyMixin，beforeDestroy 时 commit('PAGE_COMMON_STATE', [fullPath, {...旧值, ...当前8字段}])，再次进入同一 fullPath 时回填筛选状态（页面 keepAlive=false，缓存依赖路由 fullPath）。（`src/views/member/memberOffer/auditMemberOffer.vue#L261`, `src/views/member/memberOffer/auditMemberOffer.vue#L348`, `src/common/pageStateMixin.js#L10-L20`, `src/common/pageStateMixin.js#L22-L28`, `src/common/pageStateMixin.js#L35-L39`）
- **[file_export]** `GET /admin/memberOffer/exportApplyList`：导出申请记录：二次确认后以当前筛选参数请求接口，并把返回的文件 URL 直接赋给 window.location.href 触发浏览器下载（非 Blob 流导出）。（`src/views/member/memberOffer/auditMemberOffer.vue#L583-L593`）

- **边界/异常**：/admin/process/getMemberApplyNodes 返回 errno !== 0 → 仅 $message.warning(res.errmsg) 后 return，applyNodesList 保持为空，「流程节点」下拉无选项可筛。（`src/views/member/memberOffer/auditMemberOffer.vue#L377-L383`）
- **边界/异常**：GET /admin/memberOffer/applyList 业务 errno≠0 或请求自身 reject → http.resFn 先弹 res.errmsg 的 warning 再 reject（请求层异常由 axios 响应拦截器提示『后台不能连接…』），requestList 无 try/catch、created 与筛选/重置/分页调用方均未 await，tableData/num/notAuditCount 不更新（列表保持旧值）并产生未捕获 rejection。（`src/views/member/memberOffer/auditMemberOffer.vue#L449-L455`, `src/views/member/memberOffer/auditMemberOffer.vue#L424-L427`, `src/plugins/axios.js#L264-L285`）
- **边界/异常**：未选择审核时间（auditSearchTimes 为初始空数组 []） → getParams 中 `if (this.auditSearchTimes)` 对空数组恒为真，startTime/endTime 仍被赋值为数组第 0/1 项（未选时为 undefined），实际不构成时间区间过滤。（`src/views/member/memberOffer/auditMemberOffer.vue#L323`, `src/views/member/memberOffer/auditMemberOffer.vue#L442-L445`）
- **边界/异常**：当前登录身份绑定了分会（branchIdMixin 非 0） → 分支机构筛选框隐藏（`!branchIdMixin && haveBranch` 不成立），且 getParams 中 `if (this.branchIdMixin) params.branchId = this.branchIdMixin` 会覆盖用户选择的 branchId，只查询本分会数据。（`src/views/member/memberOffer/auditMemberOffer.vue#L7`, `src/views/member/memberOffer/auditMemberOffer.vue#L438-L439`）
- **边界/异常**：导出申请记录时在 $confirm 中点击取消 → exportList 未 try/catch 包裹 await this.$confirm，取消导致 Promise 拒绝并中断函数，不发起导出请求（控制台出现未处理的 promise 异常提示）。（`src/views/member/memberOffer/auditMemberOffer.vue#L583-L591`）
- **边界/异常**：查看任职时行数据的 linkId 与 subjectId/opUser 均为空（memberId 与 userId 同为 0） → warning('无法获取申请人信息') 后 return，任职信息弹窗不打开、不发请求。（`src/views/member/memberOffer/auditMemberOffer.vue#L493-L498`）
- **边界/异常**：结束流程弹窗中 currentProcessId 为空（直接调用 processFinish 的异常路径） → warning('当前流程不存在') 后 return，不发起 /admin/process/finish 请求。（`src/views/member/memberOffer/auditMemberOffer.vue#L533-L535`）
- **边界/异常**：任职类型为单位（offerSource 非 1）且 row.companyName 为空 → 单位名称链接不渲染（`v-if="row.companyName"`），只剩「单位」二字，无法触发 openMemberCard 抽屉。（`src/views/member/memberOffer/auditMemberOffer.vue#L91-L102`）
- **边界/异常**：行数据 applyStatus !== 99 但 processId 为空，或当前管理员 buttonPermission 不含 joinReview.endProcess，或当前为绑定分会/branchType 身份 → 行下拉中「结束流程」项不渲染或不可见，无法进入快捷结束流程（编辑与选择入口均不可达）。（`src/views/member/memberOffer/auditMemberOffer.vue#L195-L196`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：本页 7 个共享组件的内部实现未在入口切片展开：xhy-table（表格封装）、member-drawer（4 个会员名片接口）、process-log-vis（内部 1 个导出接口 exportProcessLog2Doc；组件在模板中无条件挂载，仅「审核记录」按钮按 scope.row.processUserBo 条件显示后经 ref 唤起）、access-offer-type-dialog / apply-offer-branch-dialog / maxCommitteeOfferDialog / offer-payed-to-limit-dialog（各 2 个配置读写接口）。其弹窗内表单校验、提交与权限判定不在本页叙述范围，本页仅负责以 :visible.sync 布尔量或 ref 方法唤起。（`src/views/member/memberOffer/auditMemberOffer.vue#L217-L224`）
- **[runtime_dependent]**（`refId=None`）：本页 props applyType 默认 0，模板内没有赋值来源，路由也未配置 props 传参；「更多操作」下拉可见性（`applyType === 0 && !branchType`）与 getParams 中是否追加 applyType 参数完全取决于挂载该组件时的运行时传值。（`src/views/member/memberOffer/auditMemberOffer.vue#L271-L276`, `src/views/member/memberOffer/auditMemberOffer.vue#L60`, `src/views/member/memberOffer/auditMemberOffer.vue#L440`）
