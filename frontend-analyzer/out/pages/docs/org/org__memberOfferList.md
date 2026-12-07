# `/org/memberOfferList` — 机构管理 > 任职列表

- **`pageId`**：`org__memberOfferList` · **菜单域**：`org` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/member/memberOffer/memberOfferList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L954-L961`

## 一、页面概览

「任职列表」页（/org/memberOfferList）位于左侧导航「机构管理 -> 任职列表」，是协会个人/单位会员任职记录（任职编号、任职机构、职务、任职来源、任职状态、有效期至等）的检索与维护工作台；同一组件在传入了 embedBranchId 时还会内嵌渲染为分支机构任职管理（容器 id 切换为 embedOfferList 并锁定该分支）。左侧菜单显隐由 permission.js 按后端 ChamberDetail 返回的 res.path 重算 meta.hidden 决定（只影响导航展示），登录后动态路由全量注册，不按菜单路径拦截 URL 直达，也无 meta.adminPerm 级别限制。created 中先同步构建机构候选、读取 localStorage 缓存，再 await 拉取职务列表 /admin/job/listV2，随后发起任职分页 /admin/memberOffer/offerList（列表请求未 await）；页面支持综合搜索、more-search 更多搜索、高级筛选面板、列配置与分页。页面共 12 个后端调用点（单条离任、批量离任、离任信息保存、批量生成证书、批量生成任职编号、删除任职、下载导入模板、任职导入预检与导入），并跨页跳转 memberOfferView / memberOfferAdd / memberView / offerPayStat，导出与列配置分别委托 member-export 与 custom-table-column。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「机构管理 -> 任职列表」进入 /org/memberOfferList；也常作为「分支机构/专委会任职管理」的内嵌组件被上游页面以 embedBranchId 属性复用（此时渲染 #embedOfferList 容器并锁定该分支）；已登录管理员可直接通过 URL 访问。
- **URL 参数**：orgId=机构 ID（$route.query.orgId，需与 orgType 同时存在才生效，用于回显 org-cascader 的机构/分会二选一并决定列表的 orgId 或 branchId 入参）；orgType=机构类型 chamber/branch（$route.query.orgType；为 branch 时把 orgId 同时写入 branchId 参与列表筛选）；props.embedBranchId（Number，default: null）：内嵌模式分支 ID，优先级高于 $route.query 与 localStorage 缓存，同时使 setInitDataToStorage 直接 return 不写缓存

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/org/memberOfferList`） · 静态隐藏：`False`
- 路由声明在 asyncRouterMap 的「机构管理」分组下（path: 'memberOfferList'、name: 'orgMemberOfferList'、meta.title: '任职列表'），未设置 meta.hidden、未配置 meta.adminPerm
- 静态路由表没有写死隐藏标记（staticHidden: false），左侧菜单显隐由 permission.js 第 42–44 行按后端返回的 res.path 重算 child.meta.hidden：后端返回该路径时左侧菜单显示，未返回时隐藏（仅影响导航展示，不影响路由注册）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 whiteList（/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）内，permission.js 第 160–168 行校验 shId / adminId / Authorization，缺失时重定向至 /login
- 登录后动态路由由 loadChamberRoutes 通过 addRoutes 全量注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截 URL 直达；本路由无 meta.adminPerm，因此不做管理员级别拦截，也不按后端菜单路径拦截 URL 直达（菜单路径只影响第一层显隐）

### 2.3 页内控件门控（`uiElementGuards`）
- 「添加任职」按钮与行内「编辑」按钮受 v-perm="'memberOfferList.edit'" 控制；行内「删除」菜单项额外受 v-permission="3" 与 v-prevent-re-click 控制
- 行内「详情」按钮仅在 v-if="Number(row.offerStatus) === 0"（已离任）时显示；「•••」下拉中的「离任」仅在 v-if="Number(scope.row.offerStatus) !== 0" 时显示；表格勾选框由 isOfferSelectable 返回 Number(row.offerStatus) !== 0 决定，已离任行不可勾选
- 「会籍」按钮仅在 v-if="scope.row.memberId && Number(scope.row.memberId) !== -1 && scope.row.offerSource !== '非会员'" 时显示
- 机构级联组件 org-cascader 的显示条件为 :show-condition="!isEmbedMode && (!branchIdMixin || isBranchTypeFour)"（内嵌模式或非四级分会场景隐藏）
- 高级筛选面板由 v-show="showAdvancedSearch" 控制，默认 false，点击「筛选」切换；面板内三个下拉（任职类型 / 会籍状态 / 任职状态）均 clearable 并即时触发搜索
- 任职导入弹窗的「任职来源」开关与提示文案按全局方法切换：v-if="$isMixedMemberType()" 时显示单位/个人会员切换与合并提示，否则按 $allowMemberType(1) / $allowMemberType(2) 显示对应的单一会员类型提示
- 离任弹窗标题按 offerDepartForm.offerIds.length 显示「批量任职离任」或「任职离任」；两个离任弹窗内的附件文件名链接与「删除」按钮都随各自 attachment 字段存在时渲染（单条/批量离任看 v-if="offerDepartForm.attachment"，离任信息看 v-if="offerDepartDetail.departAttachment"）
- 「离任时间」表单项仅以 class="required" 做视觉标记，el-form 未绑定 rules，真正的前置校验在 submitOfferDepart / submitOfferDepartDetail 内以 if 实现

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：11 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 12 个调用点解析出 11 条 xhy-api 后端路由（/admin/memberOffer/offerDepart、/admin/memberOffer/batchOfferDepart、/admin/memberOffer/offerList、/admin/memberOffer/deleteOffer、/admin/memberOffer/batchGenOfferNo、/admin/cert/getDefaultCert、/admin/cert/batchCreateMemberCert、/admin/job/listV2、/admin/import_exl/getMemberImportExcel、/admin/import_exl/offerPreview、/admin/import_exl/offerImport），均落在 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 的保护范围；全局 Axios 在发包前自动注入 shId / branchId 公共参数，并计算 MD5 sign 与 signTimeStamp 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 先同步执行 getBranchList()：用 mixin 的 branchListMixin 过滤掉 branchType === 3 的分支，拼装「本会（branchId: 0、branchName 取 chamberDisplayName）+ 分支机构/专委会/服务中心」候选并补 typeName；随后 await getInitDataByStorage() 读取 localStorage 键 `_XHY_MEMBER_OFFER_LIST_<shId>_<adminInfo.isAdmin>`，按优先级（内嵌 embedBranchId > $route.query.orgId + orgType > 缓存 orgSelectValue > 缓存 branchId > 空）回填 orgSelectValue/orgType/orgId/branchId，再回填 page/size/memberType/keyword/jobId/expired/offerSource 并强制清空 sortField/sortType；缓存中的 searchFields 若仍是旧格式 joinTimeArr 则迁移为 timeArr 并立即回写 localStorage；initData.toggleType 存在时 await toggleMore()（其内部 setInitDataToStorage 会再写一次缓存）；最后 await initMoreSearches() 只从缓存恢复当前 memberType 的 searchFields。本步骤不发起任何 HTTP 请求。；结果：机构下拉、分页与全部筛选条件回到上次离开时的状态（内嵌模式则强制锁定到 embedBranchId），后续两个请求均以该上下文发起。 （证据：`src/views/member/memberOffer/memberOfferList.vue#L624-L630`, `src/views/member/memberOffer/memberOfferList.vue#L1282-L1300`, `src/views/member/memberOffer/memberOfferList.vue#L684-L752`, `src/views/member/memberOffer/memberOfferList.vue#L575`, `src/common/mixin.js#L287`）
2. **[created]** 条件：无条件（await 串行：第 1 步 getInitDataByStorage 完成后才发起） → await this.getJobList()：按当前机构上下文计算 branchIdForJob —— orgType === 'branch' 时取 (this.orgId || this.branchIdMixin)，orgType === 'chamber' 时取 this.branchId，否则取 (this.branchIdMixin || '')；以 GET query 调用 /admin/job/listV2 传 shId、branchId、type: 2，取 res.data.list 后过滤掉 item.jobLevel 为真的职务，写入 this.userJobList，供更多搜索里「任职职务 / 申请职务」下拉的实时候选项使用。（覆盖 `callId`: org__memberOfferList__c007__memberJobList）；结果：this.userJobList 就绪（仅保留无 jobLevel 的任职职务），列表请求随后才发起。 （证据：`src/views/member/memberOffer/memberOfferList.vue#L627`, `src/views/member/memberOffer/memberOfferList.vue#L1127-L1134`）
3. **[created]** 条件：无条件（await 串行：getJobList 完成后执行） → this.requestListBySearch('created')：先用 this.$refs.moreSearch?.getRequestMoreParams(this.searchFields || []) 取更多搜索条件，组装 moreSearchParams = { searchCondition, ...params }；因 type === 'created' 直接 return this.requestList()，不经过 debounce 包装的 _search、也不把 page 重置为 1。requestList 用 getRequestMemberListParams 组装 shId/page/size/keyword/memberType/offerStatus 与 ...moreSearchParams（jobId 为真时追加 jobId * 1；orgType === 'chamber' 且 orgId 非空时追加 orgId，orgType === 'branch' 且 orgId 非空时追加 branchId，另当 branchIdMixin 且非 isBranchTypeFour 时优先直接用 branchIdMixin 覆盖 branchId；offerSource、expired 非空时分别追加；不再透传 sortField/sortType），置 tableLoading = true 并把参数记入 currentRequestListParams，然后 POST /admin/memberOffer/offerList；成功后 tableLoading = false、清空表格勾选与 selectedRows、tableData = res.list || []、count = res.total || 0，并调用 setInitDataToStorage() 回写 localStorage 且刷新 more-search 已选条件计数。（覆盖 `callId`: org__memberOfferList__c008__offerList）；结果：首屏表格渲染第一页任职数据与总条数（count 绑定 el-pagination），本次请求参数被写入 localStorage 供下次进入回显与「导出」复用。 （证据：`src/views/member/memberOffer/memberOfferList.vue#L629`, `src/views/member/memberOffer/memberOfferList.vue#L828-L839`, `src/views/member/memberOffer/memberOfferList.vue#L1168-L1227`, `src/views/member/memberOffer/memberOfferList.vue#L755-L779`）

## 四、用户核心交互流

### 展开/收起高级筛选面板（`flow_toggle_advanced_search`）
- **触发入口**：`「筛选」按钮（放大镜图标 + 文案「筛选」）` / `@click="toggleAdvancedSearch"`（`src/views/member/memberOffer/memberOfferList.vue#L20-L24`）
  1. 条件：无条件 → toggleAdvancedSearch() 对 this.showAdvancedSearch 取反；面板容器为 v-show="showAdvancedSearch"，同时按钮通过 :class="{ active: showAdvancedSearch }" 高亮。面板内是「任职类型」「会籍状态」「任职状态」三个 el-select。 → 结果：高级筛选面板展开或收起，不影响已发起的列表请求。 （`src/views/member/memberOffer/memberOfferList.vue#L20-L24`, `src/views/member/memberOffer/memberOfferList.vue#L57-L88`, `src/views/member/memberOffer/memberOfferList.vue#L638-L640`）

### 按综合关键字/高级筛选条件检索任职列表（`flow_search_list`）
- **触发入口**：`综合搜索输入框（placeholder「姓名、手机号、单位名称」）及其放大镜按钮；「任职类型/会籍状态/任职状态」下拉` / `@keyup.enter.native="requestListBySearch"、@clear="requestListBySearch"、放大镜 @click="requestListBySearch"；三个 el-select 的 @change="requestListBySearch"`（`src/views/member/memberOffer/memberOfferList.vue#L10-L13`, `src/views/member/memberOffer/memberOfferList.vue#L61-L62`, `src/views/member/memberOffer/memberOfferList.vue#L73-L74`, `src/views/member/memberOffer/memberOfferList.vue#L81-L82`）
- **前置条件**：综合搜索框使用 v-model.trim="comprehensiveSearchKeyword" 且 maxlength="20"，最多 20 个字符；三个高级筛选下拉位于 v-show="showAdvancedSearch" 面板内，需先点「筛选」展开才能操作；「任职类型」下拉选项由 offerSourceFilterOptions 生成（$memberTypeOptions 叠加「非会员」value: -1）
  1. 条件：无条件 → requestListBySearch(type) 先取 moreSearch 的 getRequestMoreParams(this.searchFields || []) 组装 moreSearchParams；非 'created' 路径调用 debounce 包装的 _search()，把 page 重置为 1 后进入 requestList()。 → 结果：每次条件变更都回到第 1 页，避免停留在已失效的页码。 （`src/views/member/memberOffer/memberOfferList.vue#L828-L839`, `src/views/member/memberOffer/memberOfferList.vue#L1162-L1166`）
  2. 条件：无条件 → requestList() 以新的 keyword / offerStatus / jobId / branchId 或 orgId / offerSource / expired 重新 POST /admin/memberOffer/offerList，成功后刷新 tableData 与 count、清空勾选，并调用 setInitDataToStorage() 回写 localStorage。（`callId`: org__memberOfferList__c008__offerList） → 结果：表格按新条件刷新第一页数据，总条数同步更新到 el-pagination。 （`src/views/member/memberOffer/memberOfferList.vue#L1207-L1227`, `src/views/member/memberOffer/memberOfferList.vue#L1168-L1205`）

### 使用「更多搜索」按会员字段组合筛选（`flow_more_search`）
- **触发入口**：`「更多搜索」按钮（more-search 共享组件）` / `@requestListBySearch="requestListBySearch"`（`src/views/member/memberOffer/memberOfferList.vue#L16-L18`）
- **前置条件**：组件参数 :list-type="14"、:sub-type="memberType"、:searchFields="searchFields"、:fieldIds="tableColumn"，候选项仅取当前任职列表已配置的可搜索字段；requestListMap 为下拉字段提供实时选项：branchId → getBranchSearchOptionList、jobId/applyJob → getOfferJobSearchOptionList、committees → getCommitteeSearchOptionList（仅 branchType === 2 的专委会）
  1. 条件：无条件 → 在 more-search 内确认搜索后抛出 requestListBySearch 事件，本页 requestListBySearch 再走 _search() → requestList()，把 getRequestMoreParams 展开的 searchCondition 与 params 一并提交。（`callId`: org__memberOfferList__c008__offerList） → 结果：列表按更多搜索条件过滤并回到第 1 页。 （`src/views/member/memberOffer/memberOfferList.vue#L16-L18`, `src/views/member/memberOffer/memberOfferList.vue#L828-L839`, `src/views/member/memberOffer/memberOfferList.vue#L1136-L1160`）

### 切换机构/分支机构并联动刷新职务与列表（`flow_change_org`）
- **触发入口**：`机构二级级联选择（org-cascader）` / `@change="handleChangeOrg"`（`src/views/member/memberOffer/memberOfferList.vue#L5-L7`）
- **前置条件**：:show-condition="!isEmbedMode && (!branchIdMixin || isBranchTypeFour)" 为真时组件才实际展示（内嵌模式隐藏，由 embedBranchId 锁定）；选中值格式为 org_<机构ID> 或 branch_<分会ID>
  1. 条件：无条件 → handleChangeOrg(val) 用 parseOrgSelectValue 解析 org_/branch_ 前缀得到 orgType 与 orgId，写回 this.orgType/this.orgId，this.branchId = orgType === 'branch' ? (orgId || 0) : 0，并清空 this.jobId。 → 结果：当前机构上下文（总会/分会）切换完成，旧的职务筛选被重置。 （`src/views/member/memberOffer/memberOfferList.vue#L1106-L1118`）
  2. 条件：无条件（await 串行） → await getJobList() 按新机构上下文重新拉取 /admin/job/listV2（shId、branchId: branchIdForJob、type: 2），刷新 this.userJobList。（`callId`: org__memberOfferList__c007__memberJobList） → 结果：更多搜索里的「任职职务 / 申请职务」候选项与新机构一致。 （`src/views/member/memberOffer/memberOfferList.vue#L1119`, `src/views/member/memberOffer/memberOfferList.vue#L1127-L1134`）
  3. 条件：无条件 → 把 searchFields 中 fieldProperty === 'searchJob' 的项 optionList 清空，避免沿用上一机构的职务候选；随后 requestListBySearch() 经 _search() 重置页码并重新 POST /admin/memberOffer/offerList（branch 时用 branchId=orgId，chamber 时用 orgId）。（`callId`: org__memberOfferList__c008__offerList） → 结果：列表按新机构范围刷新第一页。 （`src/views/member/memberOffer/memberOfferList.vue#L1120-L1124`, `src/views/member/memberOffer/memberOfferList.vue#L1187-L1196`）

### 新增任职（跳转「添加任职」页）（`flow_view_add_offer`）
- **触发入口**：`「添加任职」按钮` / `@click="addOffer()"`（`src/views/member/memberOffer/memberOfferList.vue#L51-L53`）
- **前置条件**：按钮受 v-perm="'memberOfferList.edit'" 权限指令控制，无该权限时不渲染
  1. 条件：无条件 → addOffer() 先算 branchId（orgType === 'branch' 时取 (orgId || branchId)，否则 0），再 this.$router.push 到 /user/memberOfferAdd 并携带 query { memberType: 1, branchId }。 → 结果：离开本页进入「添加任职」表单页，机构上下文以 query 透传。 （`src/views/member/memberOffer/memberOfferList.vue#L1243-L1249`）

### 查看/编辑任职详情（跳转任职详情页）（`flow_view_offer_detail`）
- **触发入口**：`行内「编辑」按钮；会员姓名单元格、代表人单元格链接` / `@click.stop="popupDialog_modify(scope.row)"；@click="popupDialog_modify(row)"`（`src/views/member/memberOffer/memberOfferList.vue#L227-L229`, `src/views/member/memberOffer/memberOfferList.vue#L116-L121`, `src/views/member/memberOffer/memberOfferList.vue#L136-L143`）
- **前置条件**：「编辑」按钮受 v-perm="'memberOfferList.edit'" 控制；姓名/代表人单元格点击无额外权限指令；row.id 为空时方法直接 return，不跳转；姓名/代表人单元格仅在对应列 column.show 为真且 column.prop 命中 memberName / username 时由表格自定义列渲染
  1. 条件：仅在 row.id 存在时 → popupDialog_modify(row) 判断 !row.id 直接 return，否则 this.$router.push 到 /user/memberOfferView 并携带 query { id: row.id }。 → 结果：离开本页进入任职详情页查看或修改该条任职。 （`src/views/member/memberOffer/memberOfferList.vue#L1251-L1258`）

### 查看任职关联会员的会籍（跳转会员视图）（`flow_view_member`）
- **触发入口**：`行内「会籍」按钮` / `@click.stop="goMemberView(scope.row)"`（`src/views/member/memberOffer/memberOfferList.vue#L231-L239`）
- **前置条件**：按钮仅在 v-if="scope.row.memberId && Number(scope.row.memberId) !== -1 && scope.row.offerSource !== '非会员'" 时渲染；goMemberView 内部对 !row.memberId 或 Number(row.memberId) === -1 再次 return
  1. 条件：仅在 row.memberId 存在且不为 -1 时 → goMemberView(row) 执行 this.$router.push 到 /user/memberView 并携带 query { id: row.memberId }。 → 结果：离开本页进入该会员的会籍视图。 （`src/views/member/memberOffer/memberOfferList.vue#L1260-L1267`）

### 单条任职离任（含附件上传与二次确认）（`flow_single_offer_depart`）
- **触发入口**：`行内「•••」→「离任」` / `el-dropdown @command="cmd => cmd === 'delMember' ? delMember(scope.row) : cmd === 'offerDepart' ? openOfferDepart(scope.row) : null"；菜单项 @click.stop="openOfferDepart(scope.row)"`（`src/views/member/memberOffer/memberOfferList.vue#L243-L252`）
- **前置条件**：「离任」菜单项仅在 v-if="Number(scope.row.offerStatus) !== 0" 时渲染（已离任行不提供重复离任入口）；openOfferDepart 内部对 !row.id 直接 return；弹窗为 el-dialog :close-on-click-modal="false"，标题按 offerDepartForm.offerIds.length 显示「任职离任」
  1. 条件：无条件 → openOfferDepart(row) 以 row.id 初始化 offerDepartForm（offerId: row.id、offerIds: []、departTime/note/attachment 置空），并置 offerDepartVis = true 打开「任职离任」弹窗。 → 结果：弹出只针对该条任职的离任表单。 （`src/views/member/memberOffer/memberOfferList.vue#L878-L888`, `src/views/member/memberOffer/memberOfferList.vue#L324-L325`）
  2. 条件：仅在用户点击「上传附件」/「重新上传」并选择文件时 → el-upload 的 :http-request="offerDepartHttpRequest" 接管上传：cosUploadFileObj({ filePath: file, typeName: 'member', type: 'offerDepart' }) 直传 COS，成功后 onSuccess 回调 offerDepartUploadOk 把返回路径写入 offerDepartForm.attachment 并提示「附件上传成功」；已上传后可点「删除」由 clearOfferDepartAttachment 清空。 → 结果：附件路径回填到表单，提交时随 offerDepart 一并上送。 （`src/views/member/memberOffer/memberOfferList.vue#L334-L356`, `src/views/member/memberOffer/memberOfferList.vue#L998-L1015`）
  3. 条件：仅在 offerDepartForm.departTime 非空时（否则 warning「请选择离任时间！」并 return） → 点「确 定」触发 submitOfferDepart()：offerIds 为空数组故 batchDepart = false，弹 $confirm「确认提交离任？」；确认后调用 offerDepart({ shId, offerId: offerDepartForm.offerId, departTime, note, attachment })，成功提示「操作成功」、置 offerDepartVis = false 并 requestList() 刷新列表。（`callId`: org__memberOfferList__c003__offerDepart） → 结果：该条任职状态变为离任，列表重新加载最新数据。 （`src/views/member/memberOffer/memberOfferList.vue#L967-L996`, `src/views/member/memberOffer/memberOfferList.vue#L979-L985`）

### 批量任职离任（勾选多行后一次提交）（`flow_batch_offer_depart`）
- **触发入口**：`表格批量操作区的「离任」` / `@click="openBatchOfferDepart"（xhy-table 的 #batch 插槽）`（`src/views/member/memberOffer/memberOfferList.vue#L93-L97`）
- **前置条件**：必须先勾选表格行；已离任行被 isOfferSelectable（Number(row.offerStatus) !== 0）置为不可勾选；selectedRows 为空时提示「请选择至少1条记录！」；含 Number(row.offerStatus) === 0 的行时提示「已离任记录不能重复离任，请重新选择！」
  1. 条件：仅在已勾选行且所选行状态均不为 0 时 → openBatchOfferDepart() 完成两项前置校验后，用 selectedRows.map(row => row.id) 生成 offerIds，offerId 置 null，departTime/note/attachment 置空，打开弹窗（因 offerIds.length > 0，标题显示「批量任职离任」）。 → 结果：打开批量离任表单，弹窗标题与单条离任区分。 （`src/views/member/memberOffer/memberOfferList.vue#L890-L905`, `src/views/member/memberOffer/memberOfferList.vue#L862-L864`）
  2. 条件：仅在用户选择文件时 → 附件同样走 el-upload 的 offerDepartHttpRequest → cosUploadFileObj(typeName: 'member', type: 'offerDepart') → offerDepartUploadOk 回填 offerDepartForm.attachment。 → 结果：批量离任可携带同一份附件材料。 （`src/views/member/memberOffer/memberOfferList.vue#L340-L355`, `src/views/member/memberOffer/memberOfferList.vue#L998-L1011`）
  3. 条件：仅在 offerDepartForm.departTime 非空时（否则 warning「请选择离任时间！」并 return） → 点「确 定」触发 submitOfferDepart()：offerIds.length > 0 故 batchDepart = true，弹 $confirm「确认将已选择的N条任职批量离任？」；确认后调用 batchOfferDepart({ shId, offerIds, departTime, note, attachment })，成功提示「操作成功」、关闭弹窗并 requestList() 刷新。（`callId`: org__memberOfferList__c002__batchOfferDepart） → 结果：所选任职全部置为离任，列表重新加载。 （`src/views/member/memberOffer/memberOfferList.vue#L967-L996`, `src/views/member/memberOffer/memberOfferList.vue#L973-L979`）

### 查看并修改已离任任职的离任信息（`flow_offer_depart_detail`）
- **触发入口**：`「任职状态」列已离任行的「详情」按钮` / `@click.stop="openOfferDepartDetail(row)"`（`src/views/member/memberOffer/memberOfferList.vue#L184-L198`）
- **前置条件**：「详情」按钮仅在 v-if="Number(row.offerStatus) === 0" 时渲染；openOfferDepartDetail 内部对 !row.id 直接 return；弹窗为「离任信息」el-dialog（append-to-body、:close-on-click-modal="false"）
  1. 条件：无条件 → openOfferDepartDetail(row) 兼容 departReason/departreason 与 departAttachment/departattachment 两种字段名回填；departTime 取 row.expireTime 的日期部分（以 9999 开头的终身值不回填）；置 offerDepartDetailVis = true 打开弹窗。 → 结果：离任时间、原因、附件均回显，可修改后保存。 （`src/views/member/memberOffer/memberOfferList.vue#L907-L926`, `src/views/member/memberOffer/memberOfferList.vue#L364-L369`）
  2. 条件：仅在用户点击附件上传时 → offerDepartDetailHttpRequest 调 cosUploadFileObj({ filePath: file, typeName: 'member', type: 'offerDepart' })，成功后 offerDepartDetailUploadOk 把路径写入 offerDepartDetail.departAttachment；「删除」由 clearOfferDepartDetailAttachment 清空。 → 结果：离任信息附件可替换或清除。 （`src/views/member/memberOffer/memberOfferList.vue#L379-L394`, `src/views/member/memberOffer/memberOfferList.vue#L948-L965`）
  3. 条件：仅在 departTime 非空且 offerId 存在时（否则分别 warning「请选择离任时间！」或直接 return） → 点「保 存」触发 submitOfferDepartDetail()：调用与单条离任同一个接口 offerDepart({ shId, offerId: offerDepartDetail.offerId, departTime, note: departReason || '', attachment: departAttachment || '' })，成功后提示「保存成功」、关闭弹窗并 requestList()。（`callId`: org__memberOfferList__c001__offerDepart） → 结果：已离任任职的离任时间/原因/附件被更新，列表刷新。 （`src/views/member/memberOffer/memberOfferList.vue#L929-L946`, `src/views/member/memberOffer/memberOfferList.vue#L928`）

### 删除任职记录（`flow_delete_offer`）
- **触发入口**：`行内「•••」→「删除」` / `el-dropdown @command 命中 delMember(scope.row)；菜单项按钮 @click.stop="delMember(scope.row)"`（`src/views/member/memberOffer/memberOfferList.vue#L243-L265`）
- **前置条件**：「删除」菜单项受 v-permission="3" 控制，并加了 v-prevent-re-click 防止连点；删除前必须通过 $confirm 二次确认
  1. 条件：无条件 → delMember(row) 先 await this.$confirm('确认删除吗？请谨慎操作！', '提示', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' })；方法内未 catch，用户点取消时 Promise 被 reject，后续删除请求不会执行。 → 结果：取消则不发生任何后端变更。 （`src/views/member/memberOffer/memberOfferList.vue#L1270-L1273`）
  2. 条件：仅在用户确认删除时 → await deleteOffer({ shId, offerId: row.offerId })（POST /admin/memberOffer/deleteOffer），按 res.errno 选择 success/warning 展示 res.errmsg，errno === 0 时 requestList() 刷新列表。（`callId`: org__memberOfferList__c009__deleteOffer） → 结果：该条任职被删除，列表重新加载并回显后端提示。 （`src/views/member/memberOffer/memberOfferList.vue#L1273-L1280`）

### 批量生成任职证书（`flow_batch_generate_cert`）
- **触发入口**：`「更多功能」→「批量生成证书」` / `@command="handleMore" → handleMore('batchGenerateMemberCert')`（`src/views/member/memberOffer/memberOfferList.vue#L28-L38`, `src/views/member/memberOffer/memberOfferList.vue#L872-L876`）
- **前置条件**：协会需已设置默认任职证书模板（/admin/cert/getDefaultCert 返回 data.defaultOfferCert 非空）
  1. 条件：无条件 → batchGenerateMemberCert() 先 GET /admin/cert/getDefaultCert（shId），读 res.data.defaultOfferCert；为空时提示「请先设置任职证书模板！」并结束，不弹确认也不发建证请求。（`callId`: org__memberOfferList__c004__getTemplateCertSet） → 结果：确认当前协会是否配置了默认任职证书模板。 （`src/views/member/memberOffer/memberOfferList.vue#L1017-L1020`, `src/views/member/memberOffer/memberOfferList.vue#L1046-L1048`）
  2. 条件：仅在 defaultOfferCert 非空时 → 弹 $confirm「确定批量生成证书！发证日期按证书模板默认值、任职开始时间、发证当天依次取值。」（确定/取消）。 → 结果：用户确认后才进入批量生成。 （`src/views/member/memberOffer/memberOfferList.vue#L1020-L1024`）
  3. 条件：仅在用户确认后 → 开全屏 $loading「证书批量生成中...」，用 runBatchCreateCert 以 request 闭包反复调用 batchCreateMemberCert({ shId, isOffer: 1 })（服务端按任职 id 游标推进，连续调用直到处理完，bug 7459），onProgress 回调把遮罩文案改为「证书批量生成中...已处理 N 条」。（`callId`: org__memberOfferList__c005__batchCreateMemberCert） → 结果：逐批生成任职证书并实时展示已处理条数。 （`src/views/member/memberOffer/memberOfferList.vue#L1025-L1037`, `src/views/member/memberOffer/memberOfferList.vue#L1034`）
  4. 条件：无条件（成功与异常均走 finally） → 成功时 this.$message.success(batchCertSummaryText(summary)) 汇总结果；异常时 console.error('批量生成任职证书失败') 并 warning e?.message || '批量生成任职证书失败'；finally 中 loading.close()。 → 结果：遮罩关闭并给出批量建证结果。 （`src/views/member/memberOffer/memberOfferList.vue#L1037-L1043`）

### 批量生成任职编号（`flow_batch_gen_offer_no`）
- **触发入口**：`「更多功能」→「生成任职编号」` / `@command="handleMore" → handleMore('batchGenOfferNo')`（`src/views/member/memberOffer/memberOfferList.vue#L39-L41`, `src/views/member/memberOffer/memberOfferList.vue#L872-L876`）
- **前置条件**：只处理「正常状态且没有任职编号」的任职，已离任或已有编号的不处理
  1. 条件：无条件 → batchGenOfferNo() 先弹 $confirm「将为「正常状态且没有任职编号」的任职生成编号（已离任的、已有编号的不处理），确定继续？」。 → 结果：用户明确知悉补号范围后才会发包。 （`src/views/member/memberOffer/memberOfferList.vue#L1052-L1057`）
  2. 条件：仅在用户确认后 → 开全屏 $loading「任职编号生成中...」，POST /admin/memberOffer/batchGenOfferNo（仅传 shId），按 res.errno 用 success/warning 展示 res.errmsg || '处理完成'；errno === 0 时再 requestListBySearch() 刷新列表。（`callId`: org__memberOfferList__c006__batchGenOfferNo） → 结果：缺失编号的任职补号完成并刷新列表（异常路径同样关闭 loading）。 （`src/views/member/memberOffer/memberOfferList.vue#L1058-L1070`）

### 跳转任职缴费统计（携带当前机构上下文）（`flow_offer_pay_stat`）
- **触发入口**：`「更多功能」→「任职缴费统计」` / `@command="handleMore" → handleMore('offerPayStat')`（`src/views/member/memberOffer/memberOfferList.vue#L42-L44`, `src/views/member/memberOffer/memberOfferList.vue#L872-L876`）
  1. 条件：无条件 → offerPayStat() 计算 branchId：内嵌模式取 Number(embedBranchId)；否则 orgType === 'branch' 时取 Number(orgId || 0)，其他情况为 0；再从 branchList 中按 branchId 找 branchName，找不到时 branchId === 0 用 chamberDisplayName、否则空串。 → 结果：得到与当前列表一致的机构上下文参数。 （`src/views/member/memberOffer/memberOfferList.vue#L1084-L1089`, `src/views/member/memberOffer/memberOfferList.vue#L575`）
  2. 条件：无条件 → this.$router.push({ path: '/org/offerPayStat', query: { branchId, branchName } }) 跳转到「任职缴费统计」页。 → 结果：离开本页进入统计页，机构筛选自动带上。 （`src/views/member/memberOffer/memberOfferList.vue#L1090`）

### 导出任职数据（`flow_export_offer`）
- **触发入口**：`「更多功能」→「导出」` / `@command="handleMore" → handleMore('exportOffer')`（`src/views/member/memberOffer/memberOfferList.vue#L45-L47`, `src/views/member/memberOffer/memberOfferList.vue#L872-L876`）
- **前置条件**：页面已渲染共享导出组件 member-export（:currentRequestListParams 与 :selectedIds 已绑定）
  1. 条件：无条件 → exportOffer() 执行 this.$refs.offerExport?.open({ memberType: 'offer' })，唤起共享导出组件 member-export 并传入 memberType='offer'；组件同时持有当前列表请求参数 currentRequestListParams 与勾选会员 ID（selectedIds 由 selectedRows.map(item => item.memberId) 计算）。 → 结果：弹出导出配置界面，导出范围默认与当前筛选/勾选一致。 （`src/views/member/memberOffer/memberOfferList.vue#L1076-L1078`, `src/views/member/memberOffer/memberOfferList.vue#L403`, `src/views/member/memberOffer/memberOfferList.vue#L577-L582`）

### 任职数据导入（下载模板 → 选择文件 → 预检 → 确认 → 导入）（`flow_import_offer`）
- **触发入口**：`「更多功能」→「任职导入」` / `@command="handleMore" → handleMore('importOffer')`（`src/views/member/memberOffer/memberOfferList.vue#L33-L35`, `src/views/member/memberOffer/memberOfferList.vue#L872-L876`）
- **前置条件**：弹窗为「任职数据导入」xhy-el-dialog（width 680px、:close-on-click-modal="false"）；任职来源初始值取 $fixedMemberType() || 1；仅 $isMixedMemberType() 为真时显示单位/个人会员切换开关
  1. 条件：无条件 → importOffer() 先把 offerImportData.linkType 置为 this.$fixedMemberType() || 1，再置 offerImportData.vis = true 打开「任职数据导入」弹窗；弹窗顶部按 $isMixedMemberType() / $allowMemberType(1) / $allowMemberType(2) 显示不同的导入须知文案。 → 结果：导入弹窗打开，任职来源与本会会员类型体系对齐。 （`src/views/member/memberOffer/memberOfferList.vue#L1303-L1306`, `src/views/member/memberOffer/memberOfferList.vue#L279-L299`）
  2. 条件：仅在用户点击「下载模板」时 → downloadImportTemp() 调 GET /admin/import_exl/getMemberImportExcel（shId、memberType: 4）；res.errno !== 0 时只 warning res.errmsg 不下载，否则用 downloadFileMixin({ fileUrl: res.data, fileName: '任职导入模板' }) 下载模板。（`callId`: org__memberOfferList__c010__getMemberImportExcel） → 结果：拿到任职导入模板文件（失败则给出后端错误文案）。 （`src/views/member/memberOffer/memberOfferList.vue#L1308-L1317`, `src/views/member/memberOffer/memberOfferList.vue#L300-L303`）
  3. 条件：仅在用户点击「上传文件」并选择 .xls/.xlsx 文件时 → el-upload 的 :before-upload="beforeUpload" 拦截上传：只记录 offerImportData.fileName 与 offerImportData.file 并提示「上传成功！」，return false 阻止 el-upload 的 :action 地址自行上传（文件留在内存，导入时随 FormData 提交）；:limit="1"、:multiple="false"，超限时提示「只能上传一个文件！」。 → 结果：文件仅登记在页面状态中，不发任何请求。 （`src/views/member/memberOffer/memberOfferList.vue#L305-L315`, `src/views/member/memberOffer/memberOfferList.vue#L1319-L1325`）
  4. 条件：无条件 → 点「开始导入」触发 startingImport()：handleSpecialParams() 组装 FormData（shId、file、branchId: offerImportData.branchId || 0、linkType: offerImportData.linkType || 1），打开全屏 loading「正在预检，大约需2-5分钟，请耐心等待！」，然后 await POST /admin/import_exl/offerPreview（multipart/form-data）。（`callId`: org__memberOfferList__c011__offerPreview） → 结果：服务端预检 Excel，返回有效行数 allRowCount 与临时文件 saveFilePath。 （`src/views/member/memberOffer/memberOfferList.vue#L1337-L1348`, `src/views/member/memberOffer/memberOfferList.vue#L1327-L1335`）
  5. 条件：仅在预检 res.errno === 0 时 → 关闭预检 loading，用 res.data.allRowCount 弹 $confirm「N条有效数据，是否开始导入？」（type: success），确认后调用 this.importRequest(res.data.saveFilePath)。 → 结果：用户二次确认后进入真正导入。 （`src/views/member/memberOffer/memberOfferList.vue#L1349-L1366`）
  6. 条件：仅在用户确认导入后 → importRequest(filePath) 以 shId / filePath / branchId: offerImportData.branchId || 0 / linkType: offerImportData.linkType || 1 组参，开全屏 loading「正在导入，大约需2-5分钟，请耐心等待！」，await POST /admin/import_exl/offerImport；成功后提示「导入成功！」、requestList() 刷新列表、关闭导入弹窗并清空 file/fileName。（`callId`: org__memberOfferList__c012__offerImport） → 结果：任职数据落库，列表自动刷新到最新结果。 （`src/views/member/memberOffer/memberOfferList.vue#L1372-L1399`, `src/views/member/memberOffer/memberOfferList.vue#L1389-L1396`）

### 分页与每页条数切换（`flow_pagination`）
- **触发入口**：`表格底部分页器（total / sizes / prev / pager / next / jumper）` / `@size-change="_search"、@current-change="handleCurrentChange"`（`src/views/member/memberOffer/memberOfferList.vue#L274-L276`）
- **前置条件**：page-sizes 取 mixin 提供的 pageSizeArrayMixin；:current-page.sync="page"、:page-size.sync="size"、:total="count"
  1. 条件：无条件 → 切换每页条数触发 _search()（debounce 包装）：page 重置为 1 后 requestList() 重新拉取第一页。 → 结果：列表按新页大小重新渲染。 （`src/views/member/memberOffer/memberOfferList.vue#L1162-L1166`）
  2. 条件：无条件 → 切换页码触发 handleCurrentChange(val)：val > 3000 时提示「页码大于3000，暂不支持！」并把 val 压到 3000，再 this.page = val 并 requestList()。 → 结果：翻页成功；超过上限时被强制压到第 3000 页并给出提示。 （`src/views/member/memberOffer/memberOfferList.vue#L1229-L1237`）

### 调整表格列配置（操作列表头的列设置）（`flow_table_columns`）
- **触发入口**：`「操作」列表头的列配置入口（custom-table-column）` / `@updateTableColumns="updateTableColumns"`（`src/views/member/memberOffer/memberOfferList.vue#L215-L223`）
- **前置条件**：custom-table-column 以 :list-type="14"、:sub-type="memberType" 拉取并回吐列配置
  1. 条件：无条件 → updateTableColumns(newTableColumns) 深拷贝列配置，在 $nextTick 中把每一列 sortable 强制置为 false（任职列表后端为固定顺序，避免「能点但没反应」的排序箭头）后写入 this.tableColumn；表格列随后按 column.show / column.prop / column.label / column.width 渲染，fixed 由 getFixed 决定（offerStatus → right，jobId/username → left）；未命中任何 prop 分支的列统一交给 field-table-column 渲染。 → 结果：表格按最新列配置重排，且不出现无效的列排序入口。 （`src/views/member/memberOffer/memberOfferList.vue#L841-L853`, `src/views/member/memberOffer/memberOfferList.vue#L111-L113`, `src/views/member/memberOffer/memberOfferList.vue#L206-L208`, `src/views/member/memberOffer/memberOfferList.vue#L648-L654`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `org__memberOfferList__c001__offerDepart` | 保 存 | `POST /admin/memberOffer/offerDepart` | `7b866bb0df33eba913e516071971eb9430bda5625d053d82b7c8bd4acaed3721` | if (!this.offerDepartDetail.departTime) { return this.$message.warning('请选择离任时间！'); } ; if (!this.offerDepartDetail.offerId) return; | `src/views/member/memberOffer/memberOfferList.vue#L934-L940` |
| `org__memberOfferList__c002__batchOfferDepart` | 确 定 | `POST /admin/memberOffer/batchOfferDepart` | `c88d0c938b98ea7736c89898a4fd2a163afa50a576829f4993def591761d05da` | if (!this.offerDepartForm.departTime) { return this.$message.warning('请选择离任时间！'); } | `src/views/member/memberOffer/memberOfferList.vue#L973-L979` |
| `org__memberOfferList__c003__offerDepart` | 确 定 | `POST /admin/memberOffer/offerDepart` | `7b866bb0df33eba913e516071971eb9430bda5625d053d82b7c8bd4acaed3721` | if (!this.offerDepartForm.departTime) { return this.$message.warning('请选择离任时间！'); } | `src/views/member/memberOffer/memberOfferList.vue#L979-L985` |
| `org__memberOfferList__c004__getTemplateCertSet` | batchGenerateMemberCert | `GET /admin/cert/getDefaultCert` | `9452ecf5263f9a959cbddc083e27ab001360d1d7f4864317461b54a808942a3a` | - | `src/views/member/memberOffer/memberOfferList.vue#L1018` |
| `org__memberOfferList__c005__batchCreateMemberCert` | request | `POST /admin/cert/batchCreateMemberCert` | `5521618c4f4f4d9959bba606396db80bad9d565029bac36ee106da9fffac90f9` | - | `src/views/member/memberOffer/memberOfferList.vue#L1034` |
| `org__memberOfferList__c006__batchGenOfferNo` | batchGenOfferNo | `POST /admin/memberOffer/batchGenOfferNo` | `546512faaed82687a11fae322c099d2e3e78af32895f676761d5c9363fa14e88` | - | `src/views/member/memberOffer/memberOfferList.vue#L1064` |
| `org__memberOfferList__c007__memberJobList` | getJobList | `GET /admin/job/listV2` | `ec6caabed992e66bb1d1262d2d2cfcfac9c63ac7b7e62b9587eea1c42727e8c9` | - | `src/views/member/memberOffer/memberOfferList.vue#L1130` |
| `org__memberOfferList__c008__offerList` | requestList | `POST /admin/memberOffer/offerList` | `3d0ae08e3b4f8455abf5d26abff4cad2976f070d62e3c361966f28d25017580f` | - | `src/views/member/memberOffer/memberOfferList.vue#L1215` |
| `org__memberOfferList__c009__deleteOffer` | 删除 | `POST /admin/memberOffer/deleteOffer` | `c0811881ae871c96742a7f9ab3c2c354486b69856fe776583df4ea42afec5d52` | - | `src/views/member/memberOffer/memberOfferList.vue#L1273-L1276` |
| `org__memberOfferList__c010__getMemberImportExcel` | 下载模板 | `GET /admin/import_exl/getMemberImportExcel` | `1c5abedd4d2c20f6f203d050c3ff2b77f3594166793774ae62dd476a3a31ce4c` | - | `src/views/member/memberOffer/memberOfferList.vue#L1310` |
| `org__memberOfferList__c011__offerPreview` | 开始导入 | `POST /admin/import_exl/offerPreview` | `f94e346f9945c4a14d7aa8b7fa0c9bf8ff7d3aa4aa77bde188eb2523b7abea0a` | - | `src/views/member/memberOffer/memberOfferList.vue#L1348` |
| `org__memberOfferList__c012__offerImport` | importRequest | `POST /admin/import_exl/offerImport` | `83f9d94d7daa1d9c6eb2b9dff82cb33201f38825a9e57994754eab713b3c21fe` | - | `src/views/member/memberOffer/memberOfferList.vue#L1389` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `org__memberOfferList__c004__getTemplateCertSet` | `data.defaultOfferCert` | `defaultOfferCert` | 是 | - | `src/views/member/memberOffer/memberOfferList.vue#L1020` |
| `org__memberOfferList__c007__memberJobList` | `data.list` | `list` | 是 | - | `src/views/member/memberOffer/memberOfferList.vue#L1131` |
| `org__memberOfferList__c011__offerPreview` | `data.allRowCount` | `allRowCount` | 是 | - | `src/views/member/memberOffer/memberOfferList.vue#L1360` |
| `org__memberOfferList__c011__offerPreview` | `data.saveFilePath` | `saveFilePath` | 是 | - | `src/views/member/memberOffer/memberOfferList.vue#L1366` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__orgCascader__orgCascader`（`src/components/orgCascader/orgCascader.vue`，确定性：`confirmed`）
  - `comp__components__util__moreSearch`（`src/components/util/moreSearch.vue`，确定性：`conditional`）
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
  - `comp__components__xhyTable__fieldTableColumn`（`src/components/xhyTable/fieldTableColumn.vue`，确定性：`conditional`）
  - `comp__components__table__CustomTableColumn`（`src/components/table/CustomTableColumn.vue`，确定性：`confirmed`）
  - `comp__components__aboutMember__memberExport`（`src/components/aboutMember/memberExport.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `user__memberFollowType`（参数：无，`src/views/member/memberOffer/memberOfferList.vue#L643-L645`）
  - `push` → `org__offerPayStat`（参数：branchId, branchName，`src/views/member/memberOffer/memberOfferList.vue#L1090`）
  - `push` → `user__memberOfferAdd`（参数：memberType, branchId，`src/views/member/memberOffer/memberOfferList.vue#L1245-L1248`）
  - `push` → `user__memberOfferView`（参数：id，`src/views/member/memberOffer/memberOfferList.vue#L1254-L1257`）
  - `push` → `user__memberView`（参数：id，`src/views/member/memberOffer/memberOfferList.vue#L1263-L1266`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__util__moreSearch (more-search)`：顶部渲染共享「更多搜索」组件（list-type=14、sub-type=memberType、searchFields、fieldIds=tableColumn、requestListMap），通过 ref 调用 getRequestMoreParams 取条件、getSearchValNum 刷新已选条件计数；组件内部自身发起 8 个选择项接口。（`src/views/member/memberOffer/memberOfferList.vue#L15-L18`, `src/views/member/memberOffer/memberOfferList.vue#L755-L779`）
- **[shared_component_open]** `comp__components__xhyTable__xhyTable (xhy-table)`：主表格容器：透传 :loading/:data/:row-key/:header-cell-style/:height-offset，监听 @selection-change（写入 selectedRows）与 @sort-change（sortChange → _search），并通过 #batch 插槽提供批量离任入口、#column 插槽定义全部列。（`src/views/member/memberOffer/memberOfferList.vue#L90-L97`, `src/views/member/memberOffer/memberOfferList.vue#L1239-L1241`, `src/views/member/memberOffer/memberOfferList.vue#L803-L813`）
- **[shared_component_open]** `comp__components__xhyTable__fieldTableColumn (field-table-column)`：任一未命中 memberName/jobId/companyName/username/adminName/memberTags/memberType/showType/offerSource/branchId/expireTime/offerStatus/payedTo 分支的列，统一由 field-table-column 按字段配置渲染取值。（`src/views/member/memberOffer/memberOfferList.vue#L206-L208`）
- **[shared_component_open]** `comp__components__table__CustomTableColumn (custom-table-column)`：挂在「操作」列表头（el-table 的 fixed 三表头会让 header slot 内组件 created 多次，组件内部用 RequestCacheDecorator 对列配置请求做共享去重），负责列配置与 @updateTableColumns 回吐，内部调用 src/api/activity.js 的 /listColumnConfig/getListColumns 与 /listColumnConfig/updateListColumns（经 baseURL 拼成 /admin/listColumnConfig/…）。（`src/views/member/memberOffer/memberOfferList.vue#L215-L223`, `src/components/table/CustomTableColumn.vue#L275-L294`, `src/api/activity.js#L464-L470`）
- **[shared_component_open]** `comp__components__aboutMember__memberExport (member-export)`：页面底部常驻共享导出组件（offer 模式），由「更多功能 → 导出」通过 ref.open({ memberType: 'offer' }) 唤起，并接收 :currentRequestListParams 与 :selectedIds。（`src/views/member/memberOffer/memberOfferList.vue#L403`, `src/views/member/memberOffer/memberOfferList.vue#L1076-L1078`）
- **[shared_component_open]** `comp__components__orgCascader__orgCascader (org-cascader)`：机构二级级联选择器（v-model=orgSelectValue），选中后抛出 change 交 handleChangeOrg；组件内部 created 调 src/api/job.js#organizationList（shId、branchId: 0、jobType: 2）取理事会机构列表作为「总会」二级选项，分支机构选项来自 mixin 的 branchListMixin。（`src/views/member/memberOffer/memberOfferList.vue#L5-L7`, `src/components/orgCascader/orgCascader.vue#L120-L136`, `src/api/job.js#L76-L78`）
- **[storage_write]** `localStorage:_XHY_MEMBER_OFFER_LIST_<shId>_<adminInfo.isAdmin>`：setInitDataToStorage 把 params（含 currentRequestListParams、orgSelectValue/orgType/orgId）、toggleType、searchFieldsMapByMemberType 写回 localStorage；isEmbedMode 为 true 时直接 return 不写。getInitDataByStorage 在迁移旧格式 searchFields（joinTimeArr → timeArr）时也会立即回写。（`src/views/member/memberOffer/memberOfferList.vue#L755-L779`, `src/views/member/memberOffer/memberOfferList.vue#L742-L749`, `src/views/member/memberOffer/memberOfferList.vue#L684-L686`）
- **[file_upload_cos]** `src/api/cos.js#cosUploadFileObj`：两个离任弹窗的附件均直传 COS：typeName: 'member'、type: 'offerDepart'，成功后把返回路径写入 offerDepartForm.attachment / offerDepartDetail.departAttachment（不走后端中转上传）。（`src/views/member/memberOffer/memberOfferList.vue#L948-L956`, `src/views/member/memberOffer/memberOfferList.vue#L998-L1006`, `src/views/member/memberOffer/memberOfferList.vue#L411`）
- **[file_export]** `comp__components__aboutMember__memberExport (member-export)`：「更多功能 → 导出」不在本页直接发导出请求，而是把 memberType='offer' 交给 member-export 组件，由组件内部（getFormConfig、memberFields 等）完成导出配置与实际下载。（`src/views/member/memberOffer/memberOfferList.vue#L1076-L1078`, `src/views/member/memberOffer/memberOfferList.vue#L403`）
- **[route_navigation]** `user__memberFollowType (/user/memberFollowType)`：addQuest() 方法体是一条 this.$router.push({ path: '/user/memberFollowType' })，但模板与脚本中都没有任何事件或调用引用它，属于未绑定死代码：页面无入口、不可达，正常操作不会跳转到「会员跟进类型」页。（`src/views/member/memberOffer/memberOfferList.vue#L642-L646`）

- **边界/异常**：脚本方法 addQuest()（第 642–646 行）向 /user/memberFollowType 发起 this.$router.push，但模板中没有任何 @click 绑定、也无其他方法调用它 → 该方法为未绑定死代码，页面上无入口、不可达，正常操作不会跳转 user__memberFollowType；同一文件里残留的 showFollowVis / followForm 数据也无人使用。（`src/views/member/memberOffer/memberOfferList.vue#L642-L646`, `src/views/member/memberOffer/memberOfferList.vue#L514-L521`）
- **边界/异常**：「更多功能」下拉抛出 handleMore 未覆盖的命令名（下拉五项与脚本方法一一对应，正常不会出现） → handleMore 只在 this[command] 是函数时调用，其余情况静默忽略，无任何提示与请求。（`src/views/member/memberOffer/memberOfferList.vue#L872-L876`）
- **边界/异常**：点击批量操作区「离任」时未勾选任何行，或所选行中存在 Number(row.offerStatus) === 0 的已离任记录 → 前者提示「请选择至少1条记录！」、后者提示「已离任记录不能重复离任，请重新选择！」，两种情况都不会打开离任弹窗、不发包。（`src/views/member/memberOffer/memberOfferList.vue#L890-L896`, `src/views/member/memberOffer/memberOfferList.vue#L862-L864`）
- **边界/异常**：submitOfferDepart / submitOfferDepartDetail 执行时离任时间为空（el-form-item 只有 class="required" 样式，未绑定 form rules） → 分别提示「请选择离任时间！」并 return，不发起 offerDepart / batchOfferDepart 请求。（`src/views/member/memberOffer/memberOfferList.vue#L967-L970`, `src/views/member/memberOffer/memberOfferList.vue#L929-L933`）
- **边界/异常**：点击「删除」后在 $confirm 弹窗选择取消 → delMember 内的 await this.$confirm 被 reject 且方法未捕获该分支，await 之后的 deleteOffer 不会执行，不产生后端变更（也不会弹出成功/失败提示）。（`src/views/member/memberOffer/memberOfferList.vue#L1270-L1280`）
- **边界/异常**：点击列头尝试排序，或 localStorage 缓存里残留了历史 sortField / sortType → updateTableColumns 已把每列 sortable 强制置为 false（模板无有效排序入口），getRequestMemberListParams 也不再透传 sortField/sortType，回填时直接把两者清空，避免后端按白名单校验后返回「排序条件不合法！」。（`src/views/member/memberOffer/memberOfferList.vue#L841-L853`, `src/views/member/memberOffer/memberOfferList.vue#L724-L725`, `src/views/member/memberOffer/memberOfferList.vue#L1179-L1180`）
- **边界/异常**：分页切换的页码大于 3000 → 提示「页码大于3000，暂不支持！」并把 val 强制压到 3000，再按第 3000 页发起列表请求。（`src/views/member/memberOffer/memberOfferList.vue#L1229-L1237`）
- **边界/异常**：任职导入预检 /admin/import_exl/offerPreview 返回 errno !== 0 → 关闭预检 loading，并以「数据错误」标题、仅「确定」按钮的形式弹出后端 errmsg，随后 return，不再调用 /admin/import_exl/offerImport。（`src/views/member/memberOffer/memberOfferList.vue#L1351-L1358`）
- **边界/异常**：未点「上传文件」而直接点「开始导入」 → offerImportData.file 仍是初始空对象 {}，handleSpecialParams 没有任何空值校验就把它 append 进 FormData，仍会发起预检请求（后端会因文件非法而返回错误）。（`src/views/member/memberOffer/memberOfferList.vue#L1327-L1335`, `src/views/member/memberOffer/memberOfferList.vue#L562-L570`）
- **边界/异常**：/admin/cert/getDefaultCert 未返回 data.defaultOfferCert（协会未设置默认任职证书模板） → 提示「请先设置任职证书模板！」，不弹二次确认、也不调用 batchCreateMemberCert。（`src/views/member/memberOffer/memberOfferList.vue#L1018-L1020`, `src/views/member/memberOffer/memberOfferList.vue#L1046-L1048`）
- **边界/异常**：本次进入是内嵌模式（props.embedBranchId 不为 null 且 >= 0） → getInitDataByStorage 忽略 $route.query 与缓存里的机构条件，强制 orgSelectValue = branch_<embedBranchId>、orgType='branch'、orgId/branchId 都锁定为该分支；同时 setInitDataToStorage 直接 return，不写 localStorage，容器 id 也从 memberList 变为 embedOfferList。（`src/views/member/memberOffer/memberOfferList.vue#L692-L696`, `src/views/member/memberOffer/memberOfferList.vue#L756`, `src/views/member/memberOffer/memberOfferList.vue#L619-L621`, `src/views/member/memberOffer/memberOfferList.vue#L2`）
- **边界/异常**：created 阶段执行 requestListBySearch('created')（此时组件尚未 mounted） → this.$refs.moreSearch 还不存在，代码用 this.$refs.moreSearch?.getRequestMoreParams(...) 安全取值，首屏请求不带更多搜索条件；挂载后由 more-search 的交互再补充条件。（`src/views/member/memberOffer/memberOfferList.vue#L828-L837`, `src/views/member/memberOffer/memberOfferList.vue#L624-L630`）
- **边界/异常**：列表接口 /admin/memberOffer/offerList 返回 row 缺少 departReason/departAttachment 字段名（后端使用了 departreason/departattachment 命名） → openOfferDepartDetail 用两种字段名兼容取值，缺失时回填空串，保证「离任信息」弹窗不因字段命名差异报错。（`src/views/member/memberOffer/memberOfferList.vue#L907-L924`）
- **边界/异常**：请求层失败（网络异常 / HTTP 非 2xx）：axios 响应拦截器提示后 reject；requestList、created 与 handleChangeOrg 里的 getJobList、delMember 的 deleteOffer、batchGenerateMemberCert 的 getTemplateCertSet、downloadImportTemp 的 getMemberImportExcel 都没有 catch → 这些 rejection 均未被捕获（全局 axios 拦截器已先提示，401/556 走登录过期处理）；其中 requestList 失败时 tableLoading 停在 true、tableData/count 保持原值；首屏 created 中 await getJobList() 失败会中断 created，使后续 requestListBySearch('created') 不执行（首屏无列表请求）；handleChangeOrg 中该 await 失败同样跳过 searchFields 清空与 requestListBySearch。业务 errno !== 0 时只有 http.resFn 包装的接口（offerList / offerDepart / batchOfferDepart / offerImport）会先 warning 再 reject，其余普通 http 接口由页面自行按 res.errno 分支处理（getJobList 只取 res.data.list，errno !== 0 时静默得到空职务列表）。（`src/views/member/memberOffer/memberOfferList.vue#L624-L630`, `src/views/member/memberOffer/memberOfferList.vue#L1128-L1134`, `src/views/member/memberOffer/memberOfferList.vue#L1207-L1226`, `src/views/member/memberOffer/memberOfferList.vue#L1270-L1280`, `src/views/member/memberOffer/memberOfferList.vue#L1017-L1020`, `src/views/member/memberOffer/memberOfferList.vue#L1308-L1317`, `src/plugins/axios.js#L264-L285`, `src/plugins/axios.js#L177-L196`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：更多搜索逻辑封装在共享组件 more-search（内部 8 个接口：getPhoneArea、regionList、searchAbleFields、classificationList、getDataList、branchList、previewStatFields 等，均在组件内发起），本页只通过 ref 调用 getRequestMoreParams / getSearchValNum 并接收 requestListBySearch 事件，其条件构造与候选项裁剪细节未在入口切片内展开。（`src/views/member/memberOffer/memberOfferList.vue#L15-L18`, `src/views/member/memberOffer/memberOfferList.vue#L778`, `src/views/member/memberOffer/memberOfferList.vue#L830`）
- **[conditional_shared_component]**（`refId=None`）：表格列配置由 custom-table-column 组件在挂载后 emit（初始 tableColumn 为空数组，因此首屏只渲染选择/序号/操作列，列配置到位后才追加业务列），组件内部的列配置接口与交互未展开；xhy-table 的批量选择与 fixed 三表头实现同样未展开。（`src/views/member/memberOffer/memberOfferList.vue#L523`, `src/views/member/memberOffer/memberOfferList.vue#L111-L112`, `src/views/member/memberOffer/memberOfferList.vue#L841-L853`）
- **[conditional_shared_component]**（`refId=None`）：导出流程委托给共享组件 member-export（内部至少 getFormConfig 与 memberFields 两个接口），本页只负责传 memberType='offer'、currentRequestListParams 与 selectedIds，导出字段选择、任务创建与下载动作未在本页切片内展开。（`src/views/member/memberOffer/memberOfferList.vue#L403`, `src/views/member/memberOffer/memberOfferList.vue#L1076-L1078`）
- **[runtime_dependent]**（`refId=None`）：机构级联的可选项与 org_/branch_ 取值完全依赖后端机构树（org-cascader 内部 organizationList）与 mixin 的 branchListMixin；页面只处理 orgType==='branch' 与 'chamber' 两种上下文，实际可选机构范围在运行时由协会组织架构决定。（`src/views/member/memberOffer/memberOfferList.vue#L5-L7`, `src/views/member/memberOffer/memberOfferList.vue#L1106-L1117`, `src/views/member/memberOffer/memberOfferList.vue#L1282-L1300`）
- **[other]**（`refId=None`）：会员类型相关判定（$isMixedMemberType、$allowMemberType、$fixedMemberType、$memberTypeOptions、$getShId、downloadFileMixin、getFileNameByUrlSyncMixin、beforeUploadFileImgMixin 等）由全局插件与 src/common/mixin.js 注入，本页只消费其返回值，判定内部实现未在本页展开；批量生成证书的循环终止条件也取决于服务端游标（runBatchCreateCert 内部逻辑未展开）。（`src/views/member/memberOffer/memberOfferList.vue#L282-L299`, `src/views/member/memberOffer/memberOfferList.vue#L614-L618`, `src/views/member/memberOffer/memberOfferList.vue#L428`, `src/views/member/memberOffer/memberOfferList.vue#L1031-L1036`）
