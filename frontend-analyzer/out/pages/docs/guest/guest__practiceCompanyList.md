# `/guest/practiceCompanyList` — 用户管理 > 从业机构

- **`pageId`**：`guest__practiceCompanyList` · **菜单域**：`guest` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/guest/practiceCompany/practiceCompanyList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L1749-L1756`

## 一、页面概览

「从业机构」页（/guest/practiceCompanyList）位于「用户管理 → 从业机构」，是一个薄壳容器页：本页模板只有一行 <practitioner-list :subject-type="2">，自身 created()/methods 为空实现，不发起任何接口调用、无 vuex/Storage 写入。左侧菜单显隐由后端 res.path 动态重算，但不限制已登录用户通过 URL 直达，也无 meta.adminPerm 级别限制。机构列表的筛选、新增、审核、批量移除与小程序码刷新由共享组件 practitioner-list 承担：该组件源码共 12 个 API 调用点，本页 subjectType=2 模式下可能发起 7 个（类型列表、机构列表、auditPractitioner×2、removePractitioner×2、refreshPractitionerQrCode，其中小程序码刷新需表格渲染「小程序码」列），人员侧与导出侧调用点在本页不发起；批量导入由内嵌 member-import 完成。该组件还把「添加从业机构」「详情」跳转到 /guest/practiceCompanyUpdate、「更多功能 → 机构类型」跳转到 /guest/practiceCompanyType。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「用户管理 → 从业机构」进入 /guest/practiceCompanyList；也可由已登录用户在地址栏直接输入 URL 打开。
- **URL 参数**：本页自身不读取任何 query/params（route.queryParamsRead 为空）；挂载的子组件 practitioner-list 在其 created 中额外读取 $route.query.registrationAuditStatus：非 undefined/null/空串时 Number 化后作为「年审状态」筛选初值参与列表请求

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/guest/practiceCompanyList`） · 静态隐藏：`False`
- 静态路由只声明 meta.title = '从业机构'，既没有 meta.hidden 也没有 meta.adminPerm（src/router/index.js#L1749-L1756）
- 左侧导航显隐由 permission.js 第 42–44 行按后端返回的 res.path 重算 child.meta.hidden：后端菜单数据返回该路径时显示，未返回时隐藏；该计算只影响左侧导航渲染，不影响路由注册

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 permission.js 第 135 行 whiteList（['/printf','/certAutoForNode','/member-view-iframe','/audit-user-iframe','/subFormList']）内，进入前由 router.beforeEach 校验登录态；未登录会被第 160–168 行重定向至 /login
- 登录后动态路由一次性 addRoutes 全量注册，beforeEach 第 170–178 行只按登录态与 meta.adminPerm 拦截；本路由未配置 meta.adminPerm、physicalRoutePruningGates 为空，因此已登录用户可直接通过 URL 打开

### 2.3 页内控件门控（`uiElementGuards`）
- 本页模板没有任何 v-if / v-show / :disabled 页内守卫，全部 UI 条件位于子组件 practitioner-list 内
- 子组件内机构模式可见：「状态」筛选块 v-if="subjectType === 2"（本页成立）、「登记状态」块 v-if="subjectType === 1"（不渲染）、「年审状态」块走 v-else（渲染）、「执业登记」按钮 v-if="subjectType === 1"（不渲染）、更多搜索 more-search v-if="subjectType === 1"（不渲染）、「返回」按钮 v-if="subjectType === 3"（不渲染）
- 行内「审核」下拉 v-if="subjectType === 2 && scope.row.auditStatus === 0"；「会籍」按钮可见；「批量移除」位于 xhy-table 批量操作条，仅当表格有勾选（xhyTable 的 showBatch = selectedRows.length>0）时渲染，「评分」按钮 v-if="subjectType !== 2" 被隐藏，「•••」浮层内「移除」另受 v-if="Number(adminInfo.isAdmin) >= 2"（Vuex adminInfo）控制

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 本页 created() 为空函数体（第 21–22 行），模板第 3 行只渲染子组件 <practitioner-list :subject-type="2">。该组件的 created 同步段先读 $route.query.registrationAuditStatus（有值时 Number 化写入 registrationAuditStatus），再因 propCompanyId 未传而跳过 companyId 赋值，随后 await this.getTypeList()：GET /admin/practitionerType/typeList（shId、subjectType = 2）。；结果：类型下拉 practiTypeList 与 evaluationFormId 就绪；若 URL 里持久化的 typeId 已不在返回列表中，会回落到 practiTypeList[0].id。 （证据：`src/views/guest/practiceCompany/practiceCompanyList.vue#L1-L5`, `src/views/guest/practiceCompany/practiceCompanyList.vue#L21-L25`, `src/views/guest/practitioner/practitionerList.vue#L360-L379`, `src/views/guest/practitioner/practitionerList.vue#L595-L611`）
2. **[created]** 条件：仅在 await this.getTypeList() 返回之后（串行，有 await 阻塞） → getTypeList 返回后继续：因 subjectType === 1 不成立跳过 setMoreSearchList()（更多搜索只在人员侧初始化），登记 needSetDataKeyMixin 后 await this.getListRequest()；因 subjectType !== 2 不成立，走 getPracticeCompanyList（GET /admin/practitioner/companyList），params 为 shId、page、size、keyword ?? null、companyId，并按 subjectType === 2 额外带 auditStatus ?? null，同时因 subjectType !== 1 不合并 moreSearchParams。；结果：res.data.total / res.data.list 写入 total / list 并渲染表格；res.errno !== 0 时只 $message.warning，list / total 保持调用前的值（首次加载失败时表格才是空白）。 （证据：`src/views/guest/practitioner/practitionerList.vue#L371-L378`, `src/views/guest/practitioner/practitionerList.vue#L505-L545`）

## 四、用户核心交互流

### 按类型 / 状态 / 年审状态 / 关键字筛选从业机构列表（`flow_filter_company_list`）
- **触发入口**：`「类型」下拉、机构模式下的「状态」下拉、「年审状态」下拉、关键字输入框（机构模式 placeholder「单位名称」）` / `@change="_search"（三个下拉）、@input="_search"（关键字）、@size-change="_search"（分页条）`（`src/views/guest/practitioner/practitionerList.vue#L9-L45`, `src/views/guest/practitioner/practitionerList.vue#L216-L218`）
- **前置条件**：无前置校验；「状态」筛选块受 v-if="subjectType === 2" 控制，在本页（subjectType=2）可见，「年审状态」块走 v-else 同样可见
  1. 条件：无条件 → _search(val) 为 debounce 包装：先按 val 在 practiTypeList 中匹配出 evaluationFormId；因 subjectType !== 1 不清空 moreSearchParams / searchFields；随后清空 sortField / sortType、把 page 重置为 1，调用 getListRequest() 重新请求 GET /admin/practitioner/companyList。 → 结果：列表按新的筛选条件刷新（list / total 更新），分页回到第 1 页。 （`src/views/guest/practitioner/practitionerList.vue#L613-L627`, `src/views/guest/practitioner/practitionerList.vue#L505-L541`）

### 新增从业机构（进入从业机构详情页新增模式）（`flow_add_practice_company`）
- **触发入口**：`「添加从业机构」下拉主按钮及其下拉项（各从业类型名称）` / `@command="handleAddProfession"、@click="handleAddProfessionWithCurrentType"`（`src/views/guest/practitioner/practitionerList.vue#L53-L64`）
- **前置条件**：直接点主按钮时要求 typeId 非空，否则 $message.warning('请先选择从业类型')；主按钮方式还要求该 typeId 能在 practiTypeList 中找到，否则 $message.warning('未找到对应的从业类型')
  1. 条件：无条件（下拉项 command 传入的类型对象或当前选中类型） → handleAddProfession(item) 组装 query = {typeId: item.id, formId: item.formId || ''}（仅 subjectType === 3 时追加 affiliatedCompanyID），再 router.push 到 subjectType !== 2 ? '/guest/practitionerUpdate' : '/guest/practiceCompanyUpdate'；本页 subjectType=2，固定跳转 /guest/practiceCompanyUpdate。 → 结果：打开「从业机构详情」页的新增模式（无 practitionerId，目标页据 query.typeId / query.formId 拉取空白表单字段）。 （`src/views/guest/practitioner/practitionerList.vue#L642-L652`, `src/views/guest/practitioner/practitionerList.vue#L655-L669`）

### 查看/编辑单个从业机构详情（`flow_open_company_detail`）
- **触发入口**：`操作列「详情」` / `@click="updateUser(scope.row)"`（`src/views/guest/practitioner/practitionerList.vue#L197`）
- **前置条件**：操作列固定右侧渲染（fixed="right"），「详情」按钮无额外显隐条件
  1. 条件：无条件 → updateUser(row) 组装 query = {practitionerId: row.id}；因 subjectType === 2，当 row.subjectId 存在时额外带上 companyId，然后 router.push('/guest/practiceCompanyUpdate')。 → 结果：进入「从业机构详情」页编辑模式（URL 带 practitionerId 与 companyId，目标页据此拉取详情、仪器设备、从业人员与资质证书）。 （`src/views/guest/practitioner/practitionerList.vue#L671-L684`）

### 审核从业机构（通过 / 拒绝并填写拒绝理由）（`flow_audit_company`）
- **触发入口**：`行内「审核」下拉的「通过」「拒绝」` / `@command="e => auditPractType(scope.row, scope.$index, e)"`（`src/views/guest/practitioner/practitionerList.vue#L189-L195`）
- **前置条件**：下拉整体受 v-if="subjectType === 2 && scope.row.auditStatus === 0" 控制：机构模式下只有待审核行才出现审核入口
  1. 条件：仅在 status === 1（点「通过」）时 → 先 await $confirm('您确定要通过该审核吗？')，再 POST /admin/practitioner/auditPractitioner（id、auditStatus: 1），成功后用 list.splice(index, 1, {...原行, auditStatus: 1}) 就地更新该行。 → 结果：该行审核状态变为已通过（表格不整页刷新）；res.errno !== 0 时只 warning 提示 res.errmsg。 （`src/views/guest/practitioner/practitionerList.vue#L548-L559`）
  2. 条件：仅在 status !== 1（点「拒绝」）时 → 不直接调接口：把当前行的 id 与行下标（scope.$index）分别写入 rejectForm.id / rejectForm.index，再置 rejectDialogVisible = true 打开「填写拒绝理由」弹窗（拒绝理由为必填 textarea）。 → 结果：弹出「填写拒绝理由」对话框，等待填写理由后再提交。 （`src/views/guest/practitioner/practitionerList.vue#L560-L565`, `src/views/guest/practitioner/practitionerList.vue#L244-L264`）
  3. 条件：仅在弹窗内点「确 定」且 rejectForm.reason 非空时 → confirmReject() 校验拒绝理由为空则 $message.warning('请填写拒绝理由') 并中断；否则 POST /admin/practitioner/auditPractitioner（id、auditStatus: -1、reason），成功后就地更新该行 auditStatus = -1、关闭弹窗并清空 reason。 → 结果：该行标记为已拒绝，拒绝理由随请求提交后端。 （`src/views/guest/practitioner/practitionerList.vue#L569-L589`）

### 批量移除选中的从业机构（`flow_batch_remove`）
- **触发入口**：`表格批量操作条「批量移除」` / `@click="batchDelete"`（`src/views/guest/practitioner/practitionerList.vue#L90-L96`）
- **前置条件**：批量操作条仅在有勾选时渲染（xhyTable 的 showBatch = selectedRows.length>0），无勾选时「批量移除」不可见；选中集合为空时 batchDelete 内仍有防御性 $message.warning('请选择要移除的人员') 并中断；「注销登记」在机构模式下被 v-if="subjectType === 1" 隐藏，本页只能批量移除
  1. 条件：无条件 → await $confirm('确认移除选中的人员?') 后 POST /admin/practitioner/removePractitioner，显式入参只有 {id: selectedRowList.map(row => row.id).join(',')}（shId / branchId 由 axios 封装的 handleCommonParams 自动补齐），成功后清空选中并 await getListRequest() 刷新列表。 → 结果：选中行被移除并重新拉取当前分页列表；$confirm 被取消（reject 值为 'cancel'）时静默不处理。 （`src/views/guest/practitioner/practitionerList.vue#L433-L456`, `src/plugins/axios.js#L226-L243`）

### 通过「更多功能」进入机构类型维护 / 批量导入（`flow_more_functions`）
- **触发入口**：`「更多功能」下拉（机构模式下只剩「机构类型」「批量导入」两项）` / `@command="morePage"`（`src/views/guest/practitioner/practitionerList.vue#L65-L82`）
- **前置条件**：下拉整体受 v-if="[1,2].includes(subjectType)" 控制，本页 subjectType=2 成立；「评价导出」「查询配置」「批量导出」「评价设置」四项分别受 v-if="subjectType === 1" / v-if="subjectType !== 2" 控制，在机构模式下不渲染
  1. 条件：仅在 command === 'practitionerType'（点「机构类型」）时 → morePage('practitionerType') 转调 practitionerType()，按 subjectType !== 2 ? '/guest/practitionerType' : '/guest/practiceCompanyType' 做 router.push；本页跳转 /guest/practiceCompanyType。 → 结果：进入「从业机构类型」维护页。 （`src/views/guest/practitioner/practitionerList.vue#L718-L734`, `src/views/guest/practitioner/practitionerList.vue#L629-L634`）
  2. 条件：仅在 command === 'batchImportPractitionerCompany'（点「批量导入」）时 → morePage 调用 this.$refs['practitionerCompany-import'].clickImport()，唤起 importType="practitionerCompany" 的 member-import 导入组件对话框；导入成功后该组件 emit('importSuccess') 触发 _search 刷新列表。 → 结果：打开机构批量导入对话框，导入完成即按当前筛选条件重新拉取列表。 （`src/views/guest/practitioner/practitionerList.vue#L718-L734`, `src/views/guest/practitioner/practitionerList.vue#L231-L240`）

### 点击单位名称打开会员卡片全局抽屉（`flow_open_member_card_drawer`）
- **触发入口**：`表格「单位名称」列的蓝色链接文本` / `@click.stop="openCompanyMemberCard(scope.row)"`（`src/views/guest/practitioner/practitionerList.vue#L105-L109`）
- **前置条件**：仅当 subjectType === 2 且 column.prop === 'companyName' 时该单元格走此分支（人员侧不渲染）；row.memberId 为空时 $message.warning('该单位暂无会员卡片') 并中断
  1. 条件：仅在 row.memberId 非空时 → openCompanyMemberCard(row) 调用全局混入的 drawerOpen({type: 'toMember', idObj: {memberId: row.memberId}})，在 $nextTick 中取 this.$refs.memberDrawer 并执行 openDrawer(idObj)，打开挂在 practitioner-list 模板末尾的会员抽屉 <member-drawer ref="memberDrawer">（该组件由 commonMixins 全局注册）。 → 结果：右侧/侧滑会员卡片抽屉打开并展示该单位的会员信息；抽屉 ref 未挂载时仅 console.warn 不报错。 （`src/views/guest/practitioner/practitionerList.vue#L389-L394`, `src/views/guest/practitioner/practitionerList.vue#L242`, `src/common/mixins/commonMixins.js#L38-L59`）

### 跳转该单位的会籍视图（`flow_go_membership`）
- **触发入口**：`行内「会籍」` / `@click="goMembership(scope.row)"`（`src/views/guest/practitioner/practitionerList.vue#L198`）
- **前置条件**：「会籍」按钮受 v-if="subjectType === 2" 控制，仅机构模式渲染；row.memberId 为空时 $message.warning('该单位暂无会籍/会员信息') 并中断
  1. 条件：仅在 row.memberId 非空时 → goMembership(row) 执行 router.push({path: '/user/memberView', query: {id: row.memberId}})，打开会员详情页。 → 结果：跳转到会员详情视图 /user/memberView?id=该单位会员ID。 （`src/views/guest/practitioner/practitionerList.vue#L395-L403`）


## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__views__guest__practitioner__practitionerList`（`src/views/guest/practitioner/practitionerList.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__views__guest__practitioner__practitionerList`：本页唯一主体是共享组件 practitioner-list（tagName practitioner-list），以 :subject-type="2" 挂载；其内部承担列表查询、新增、审核、批量移除、小程序码刷新与批量导入（经内嵌 member-import）等交互。组件源码共 12 个 API 调用点，本页 subjectType=2 模式下可能发起 7 个（practitionerTypeList、getPracticeCompanyList、auditPractitioner×2、removePractitioner×2、refreshPractitionerQrCode）；getPractitionerList、batchCancelRegistration、batchAuditPractitioner、exportEvaluationList、batchExportPractitioner 共 5 个调用点在本页不可达（分别受 subjectType 三元分支、subjectType===1 的按钮守卫与批量审核入口未绑定限制）。（`src/views/guest/practiceCompany/practiceCompanyList.vue#L1-L5`, `src/views/guest/practiceCompany/practiceCompanyList.vue#L12-L14`）
- **[vuex_write]** `Vuex:pageCommonState[当前路由 fullPath]`：practitioner-list 混入 pageStateMixin：其 created 先于组件自身 created 执行（Vue 2 mixin 钩子先于组件钩子），按当前 $route.fullPath 从 Vuex pageCommonState 回填需要缓存的字段；随后组件 created 读到的 $route.query.registrationAuditStatus 与 getTypeList 的 typeId 回落会覆盖同名回填值。组件 beforeDestroy 时把 needSetDataKeyMixin 列出的字段（page、size、keyword、auditStatus、typeId、registrationStatus、registrationAuditStatus、moreSearchParams、sortField、sortType）通过 PAGE_COMMON_STATE 写回 Vuex，用于再次进入时恢复列表态。（`src/common/pageStateMixin.js#L10-L20`, `src/common/pageStateMixin.js#L22-L28`, `src/views/guest/practitioner/practitionerList.vue#L360-L379`, `src/views/guest/practitioner/practitionerList.vue#L376`, `src/views/guest/practitioner/practitionerList.vue#L293`）
- **[other]** `全局抽屉 member-drawer`：点击单位名称时通过全局混入提供的 drawerOpen({type:'toMember'}) 打开 memberDrawer 抽屉：main.js 第 63 行 Vue.mixin(commonMixins) 全局注册了 memberDrawer/UserDrawer/DepartDrawer，本页实例即模板第 242 行的 <member-drawer ref="memberDrawer">，属跨页面共享的浮层能力。（`src/views/guest/practitioner/practitionerList.vue#L242`, `src/common/mixins/commonMixins.js#L38-L59`, `src/main.js#L63`）

- **边界/异常**：GET /admin/practitioner/companyList 返回 res.errno !== 0 → 只执行 $message.warning(res.errmsg)，list / total 不更新（首次加载失败时表格才是空白，后续刷新失败保留上一批数据）。（`src/views/guest/practitioner/practitionerList.vue#L533-L541`）
- **边界/异常**：URL 里持久化的 typeId 已不在 practitionerTypeList 返回的从业类型中（该类型的登记被关闭） → 自动回落到 practiTypeList[0].id（没有类型时回落到空串），避免下拉停在不存在的选项、列表被筛空。（`src/views/guest/practitioner/practitionerList.vue#L605-L611`）
- **边界/异常**：批量移除时 $confirm 被用户取消 → catch 分支判断 e !== 'cancel' 才 console.error，取消操作静默返回，不发请求、不清选中项。（`src/views/guest/practitioner/practitionerList.vue#L453-L455`）
- **边界/异常**：点击单位名称但该行没有 memberId → drawerOpen 前先 $message.warning('该单位暂无会员卡片') 直接返回；即便进入 drawerOpen，toMember 分支在 isIdEmpty(memberId) 时也会提前 return，不会打开空抽屉。（`src/views/guest/practitioner/practitionerList.vue#L389-L394`, `src/common/mixins/commonMixins.js#L38-L41`）
- **边界/异常**：行内「审核 → 通过」后 $confirm 被取消 → auditPractType 的 await $confirm 没有 try/catch，取消时确认框返回的 Promise reject 成为未捕获 rejection（控制台报错），不发起 auditPractitioner、行状态不变，也没有取消提示。（`src/views/guest/practitioner/practitionerList.vue#L548-L559`）
- **边界/异常**：批量移除的 removePractitioner 业务失败（http.resFn 已统一 warning 并 reject） → reject 落入 batchDelete 的 catch（e 为完整响应对象、不等于 'cancel'），只 console.error；「移除成功」提示、清空选中与 getListRequest 刷新都不执行，选中项保留。（`src/views/guest/practitioner/practitionerList.vue#L433-L456`, `src/api/practitioner.js#L123-L125`）
- **边界/异常**：GET /admin/practitioner/companyList 请求层 reject（网络/HTTP 异常，而非业务 errno !== 0） → http.get 封装 reject 后 getListRequest 没有 try/catch，this.loading 停在 true（无 finally 复位）且该 async 方法成为未捕获 rejection；全局响应拦截器已弹出「后台不能连接，请检查网络或联系协会易系统管理员」。（`src/views/guest/practitioner/practitionerList.vue#L533-L541`, `src/plugins/axios.js#L177-L196`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：本页 0 个自有接口调用，列表相关业务封装在共享组件 practitioner-list 内。该组件源码共 12 个 API 调用点（10 个接口函数；列表二元分支、auditPractitioner、removePractitioner 各占两处调用点），本页 subjectType=2 模式下可能发起 7 个：practitionerTypeList、getPracticeCompanyList、auditPractitioner×2、removePractitioner×2、refreshPractitionerQrCode（需表格渲染「小程序码」列）；getPractitionerList（subjectType!==2 分支）、batchCancelRegistration / exportEvaluationList / batchExportPractitioner（按钮受 subjectType===1 控制）、batchAuditPractitioner（批量审核入口在模板第 92 行被注释、方法无绑定，不可达）在本页不发起。内嵌的 member-import 导入组件自身的预检/上传接口不在上述 12 个调用点内，其内部实现未在本页入口切片展开。（`src/views/guest/practiceCompany/practiceCompanyList.vue#L1-L5`, `src/views/guest/practitioner/practitionerList.vue#L92`, `src/views/guest/practitioner/practitionerList.vue#L534`, `src/views/guest/practitioner/practitionerList.vue#L65-L82`）
- **[runtime_dependent]**（`refId=None`）：member-drawer 抽屉由全局混入 commonMixins 全量注册、并由本页模板第 242 行实例化在 practitioner-list 内部；member-import 导入框同样挂在 practitioner-list 模板内（第 231–240 行）。drawerOpen 在 $nextTick 中取 ref，若组件尚未渲染则只 console.warn('The Drawer component is not yet mounted.')，不报错。（`src/common/mixins/commonMixins.js#L43-L58`, `src/views/guest/practitioner/practitionerList.vue#L231-L242`, `src/main.js#L63`）
