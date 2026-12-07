# `/expert/expertEdit` — 专家管理 > 专家详情

- **`pageId`**：`expert__expertEdit` · **菜单域**：`expert` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/expert/expertEdit.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`, `FE-CACHE-01`
- **源码证据**：`src/router/index.js#L3311-L3319`

## 一、页面概览

「专家详情」页（/expert/expertEdit）同时承担专家新增与编辑：有 query.id 为详情（按字段各自保存），无 id 为新增（整页 formPages 一次提交），由「专家管理 -> 专家库」列表进入（「查看」带 id / userId / readonly='1'、「修改」带 id / userId、「添加」只 push 路径不带 query），路由 meta.hidden 声明为详情页。页面先按 $perm('expertList.edit') 做功能位门禁（新增模式无权限直接 replace 回 /expert/expertList），再拉 /admin/expertApplyType/list 取专家类型、按 id 拉 /admin/expert/expertDetail 或按类型拉 /admin/expert/formPages 组装页签；专家属于多个类型时个人信息页（flag 26）改为按类型折叠。字段级保存走 /admin/form/updateSingleFieldAns（多份表单页新添加的一份走 /admin/form/savePageAnswers、删除走 /admin/form/deleteAnswerById），整页保存走 POST /admin/expert/save，专家编号由 /admin/expert/getCurrentExpertNo 生成。表单渲染委托 form-list / edit-form-answer / form-list-table(-edit) 四个共享组件，底部操作条为 fixed-bottom-btn。

## 二、四层权限与入口约束

- **访问入口**：由「专家管理 -> 专家库」（/expert/expertList）列表进入 /expert/expertEdit：顶部「添加」按钮（addExpert）只 push 路径、不带 query，走新增模式；行内「查看」（employeeView）带 query id + userId + readonly='1'、「修改」（employeeEdit）带 query id + userId，走详情模式。路由在异步路由表中声明为详情页（meta.title: '专家详情'、meta.hidden: true），通常不由左侧菜单点入。已登录用户也可在地址栏直接输入该 URL：带 id 走详情、不带 id 走新增。
- **URL 参数**：id=专家 ID，赋值给 this.expertId；非空即进入详情模式（isEditMode 为 true），为空则是新增模式（来自 $route.query.id）；userId=属人记录 ID，赋值给 this.currentUserId；个人信息页（flag 26）的 recordId 取该值，详情接口返回 res.userId 时会覆盖（来自 $route.query.userId）；readonly=强制只读开关：canEditExistingExpert = isEditMode && canEditExpert && this.$route.query.readonly !== '1'，传 '1' 时详情只能看不能改（来自 $route.query.readonly）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/expert/expertEdit`） · 静态隐藏：`True`
- 路由静态声明了隐藏标记：router/index.js 中 meta 为 { title: '专家详情', hidden: true }（staticHidden: true），且未配置 meta.adminPerm、不在 permission.js 的硬编码隐藏名单内
- 运行时 permission.js L42-L44 会按分支重算 child.meta.hidden：因没有 meta.adminPerm，走 !checkPathExistence(role, '/expert', '/expert/expertEdit')，即后端 ChamberDetail 下发的 res.path 里含该二级路径时左侧菜单显示、未下发时隐藏（静态 hidden 会被这次重算覆盖）；父级「专家管理」目录的 hidden 由子项聚合决定（L45-L49）
- 该重算只决定左侧导航是否出现这一项，不影响路由注册与 URL 直达

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由未列入前端 whiteList（permission.js L158 的 whiteList.includes(to.path) 判断不成立），进入前必须有登录态
- 未登录时（getShId / getAdminId / getAuthorization 任一为空）由 L160-L168 重定向到 /login，hiddenXhy === '1' 时附带 query.type=1
- 已登录后 loadChamberRoutes 依据 ChamberDetail 结果把 asyncRouterMap 全量注册（L180-L182），beforeEach 只用 to.matched[].meta.adminPerm 做管理员级别拦截（L173-L176）；本路由未声明 meta.adminPerm，因此后端是否下发该菜单路径都不影响地址栏直达
- 无针对本路由的物理裁剪门禁（physicalRoutePruningGates 为空），动态路由注册完成后即可直达
- 进入页面后还有一层页内功能位门禁：canEditExpert = this.$perm('expertList.edit')，无该权限且又是新增模式时 created 直接 replace 回 /expert/expertList（属于页面内自查，不是路由守卫）

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部「专家类型」选择器仅在新增模式且协会配置了非默认类型时出现：v-if="!isEditMode && showTypeSelect"，其中 showTypeSelect = expertTypeOptions.some(item => Number(item.actorTypeId) !== 0)
- 编辑形态二选一由 canEditExistingExpert（isEditMode && canEditExpert && readonly !== '1'）决定：为真渲染可编辑的 edit-form-answer / form-list-table-edit；为假渲染 form-list / form-list-table 并带 :disabled="isReadOnlyMode"——只有详情只读态真正禁用，新增模式同样用这两个组件录入（此时 isReadOnlyMode 为 false）
- isReadOnlyMode = isEditMode && !canEditExistingExpert，控制「添加信息」「删除」按钮的显隐与表单组件禁用态
- 「生成」（专家编号）按钮渲染在 form-list 的 expertNo 插槽里，条件为 v-if="!isReadOnlyMode && Number(item.flag) === 28"；该插槽位于 canEditExistingExpert 为假的 v-else 分支内，此处 !isReadOnlyMode 等价于 !isEditMode，因此实际只在新增模式的专家编号页（flag 28）出现，按钮另带 v-prevent-re-click 防重复点击
- 「保 存」按钮仅在 !isEditMode && canEditExpert（新增模式且具备 expertList.edit）时渲染；「返 回」按钮无条件渲染，两者都放在 fixed-bottom-btn 的 btn 插槽里
- 行内「删除」按钮仅在 !isReadOnlyMode && fieldItem.id && item.pageFieldAnswers.length > 1 时出现（只剩一份时不允许删）
- 多类型折叠仅在 isMultiTypePersonPage(item) 成立时启用：typeGroups.length > 1 && Number(pageItem.flag) === 26 && !pageItem.multiAble && Number(pageItem.showType) !== 2 && 每个类型都取到了 personPage
- 页签容器 el-tabs 仅在 pagesList.length 非空时渲染（v-if="pagesList.length"）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：9 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 9 条接口在后端 v1 契约中均匹配到 xhy-api 服务路由，鉴权链为 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；令牌由全局 Axios 在顶层窗口注入 Authorization 头，并按 FE-HTTP-02/FE-HTTP-03 自动附加 shId 公共参数与 MD5 sign + signTimeStamp 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件执行 created 头部；重定向分支仅在 !this.canEditExpert && !this.expertId 成立时触发 → 读取 this.$route.query.id 赋给 this.expertId、query.userId 赋给 this.currentUserId；随后做页内权限门禁：if (!this.canEditExpert && !this.expertId) 时 $message.warning('暂无专家编辑权限') 并 this.$router.replace('/expert/expertList')，然后 return —— 后续类型加载与详情加载全部不发起。canEditExpert 是 computed，值为 this.$perm('expertList.edit')。；结果：无 expertList.edit 权限且 URL 无 id 时被换成专家库列表页；有 id 的无权限用户不跳转，后续按只读形态渲染详情。 （证据：`src/views/expert/expertEdit.vue#L207-L217`, `src/views/expert/expertEdit.vue#L180-L186`）
2. **[created]** 条件：仅在未命中第 1 步 return 分支时（详情模式，或有 expertList.edit 权限的新增模式） → await this.getExpertTypeOptions() 拉取专家类型清单，再用返回值填充类型选择器。（覆盖 `callId`: expert__expertEdit__c004__expertApplyTypeList）；结果：GET /admin/expertApplyType/list（shId=this.$getShId()、enable: true）errno === 0 时 expertTypeOptions = res.data || []；errno !== 0 时 warning(res.errmsg) 并置空；请求抛错时 console.error('获取专家类型失败:', e) 并置空 —— 取不到类型只影响「新增时选类型」，不阻塞详情与录入。 （证据：`src/views/expert/expertEdit.vue#L215`, `src/views/expert/expertEdit.vue#L353-L368`）
3. **[created]** 条件：仅在 this.expertId 非空（详情/编辑模式）；created 里调用 requestExpertDetail() 未加 await → requestExpertDetail() 走 if (this.expertId) 分支：await getExpertDetail({ expertId: this.expertId })，用 res.userId || this.currentUserId || '' 覆盖 currentUserId；再 await this.setTypeGroups(res.expertTypePages || []) 按专家类型分别跑一遍 FormUtils.handleFormPage 生成 typeGroups，并把 activeTypePanels 默认设为第一个类型；pagesList 取 typeGroups[0].pages，无类型分组时退回 await FormUtils.handleFormPage(res.formPages || [])。（覆盖 `callId`: expert__expertEdit__c002__getExpertDetail）；结果：页签按 res.formPages / expertTypePages 渲染；isMultiTypePersonPage 成立时个人信息页改为按类型 el-collapse 折叠（默认只展开第一个类型），否则直接把该页字段交给表单组件。 （证据：`src/views/expert/expertEdit.vue#L216`, `src/views/expert/expertEdit.vue#L223-L231`, `src/views/expert/expertEdit.vue#L285-L310`）
4. **[created]** 条件：仅在新增模式（expertId 为空）且 this.showTypeSelect 为 false（协会只配了默认专家类型，不显示类型选择器）时 → requestExpertDetail() 的 else 分支 await this.getAddModePages()：因 !showTypeSelect 成立，先 await this.getFormConfigMixin() 取 /admin/chamberConfig/formConfig（Vuex requestDataObj.formConfig 已缓存则直接返回不发请求；未命中时经 RequestCacheDecorator(getFormConfig, {cacheTimeSec: 1}) 请求并 commit REQUEST_DATA_Obj 回填缓存），再用 FormUtils.getFormPageList({ formId: formRes.expertForm }) 生成整份专家表单页。（覆盖 `callId`: expert__expertEdit__c001__getFormConfig）；结果：新增模式直接以整份专家表单（expertForm）渲染页签，同时触发 this.modifyRequiredFields() 把除 username、mobile 以外的字段 required 置 false。 （证据：`src/views/expert/expertEdit.vue#L232-L237`, `src/views/expert/expertEdit.vue#L245-L250`, `src/common/mixins/requestDataMixins.js#L27-L37`）
5. **[created]** 条件：仅在新增模式且 this.showTypeSelect 为 true 时才会进入 getAddModePages；created 首屏加载中 actorTypeId 初值为 ''、addTypeChosen 必为 false，因此该分支只 return []、不发请求 → requestExpertDetail() 的 else 分支 await this.getAddModePages()：因 !addTypeChosen 成立，getAddModePages 直接 return []，首屏不调用 expertFormPages；该请求只会在用户从类型下拉选过类型后由 handleAddTypeChange → getAddModePages 发起（见 flow_select_expert_type），命中时才调 expertFormPages({ shId: this.$getShId(), actorTypeId: this.actorTypeId }) 再经 await FormUtils.handleFormPage(res?.data || []) 转换页结构。；结果：首屏新增模式在选类型前 pagesList 为空、el-tabs 不渲染，页面只显示类型选择器与底部操作条；expertFormPages 不会在首屏发出。 （证据：`src/views/expert/expertEdit.vue#L245-L253`, `src/views/expert/expertEdit.vue#L197-L200`, `src/views/expert/expertEdit.vue#L233-L238`）

## 四、用户核心交互流

### 新增专家时选择/切换专家类型（`flow_select_expert_type`）
- **触发入口**：`请选择专家类型` / `@change="handleAddTypeChange"`（`src/views/expert/expertEdit.vue#L4-L11`）
- **前置条件**：容器 v-if="!isEditMode && showTypeSelect" 成立（新增模式且协会有非默认专家类型）；下拉选项来自 expertTypeOptions（item.actorTypeId / item.typeName）
  1. 条件：仅在 this.pagesList.length > 0（已按上一个类型渲染过表单）时弹出二次确认 → $confirm('切换专家类型会清空当前已填写的内容，是否继续？', '提示', { type: 'warning' })；用户取消时把 this.actorTypeId 恢复为 this.lastActorTypeId 并 return，不重建表单。 → 结果：取消后类型下拉回到原选项，已填写内容保留。 （`src/views/expert/expertEdit.vue#L256-L266`）
  2. 条件：仅在确认继续（或首次选择、pagesList 为空跳过确认）时 → 记录 lastActorTypeId = val，先把 this.pagesList 置空以强制 form-list / edit-form-answer 重建（它们只在 created 里读一次字段），再 await this.getAddModePages() 按新类型取字段：showTypeSelect 为真且已选类型时走 GET /admin/expert/formPages（参数 shId、actorTypeId），结果再经 FormUtils.handleFormPage 处理；抛错时 console.error 并 $message.error('获取该专家类型的字段失败，请重试') 后 return。（`callId`: expert__expertEdit__c003__expertFormPages） → 结果：页签与字段整体换成新类型的字段集，然后调用 modifyRequiredFields() 把除 username、mobile 外字段的 required 置 false。 （`src/views/expert/expertEdit.vue#L266-L278`, `src/views/expert/expertEdit.vue#L245-L253`）

### 详情中按字段保存（单个字段即时落库）（`flow_save_single_field`）
- **触发入口**：`表单内单字段保存（edit-form-answer 组件的 saveEdit 事件）` / `@saveEdit="e => saveEdit(e, getPageFirst(item), 0, item, index)"`（`src/views/expert/expertEdit.vue#L76-L79`, `src/views/expert/expertEdit.vue#L59-L61`, `src/views/expert/expertEdit.vue#L25-L29`）
- **前置条件**：canEditExistingExpert 为真（isEditMode && canEditExpert && readonly !== '1'），因此渲染的是可编辑组件 edit-form-answer / form-list-table-edit；个人信息页多类型折叠块里的保存还会经过 saveTypeField（先 saveEdit、成功后 syncPersonFieldAcrossTypes）
  1. 条件：仅在 fieldItem.id 不以 'webId-' 开头（该份表单已入库）时 → saveEdit 过滤 params.answerItems 中空答案（filter(v => v.answer)），组装 fieldParams = { fieldId: params.id, recordId: this.expertId, answers: params.answerItems, answerId: fieldItem.id } 并 POST /admin/form/updateSingleFieldAns。（`callId`: expert__expertEdit__c006__updateSingleFieldAns） → 结果：errno !== 0 时 warning(res.errmsg) 并 return false，组件缓存不更新；errno === 0 时继续下一步回写。 （`src/views/expert/expertEdit.vue#L390-L404`）
  2. 条件：仅在 updateSingleFieldAns 返回 errno === 0 后 → 用 refName 或 `multiFormsRef-${fieldItem.id}` 取组件 ref（重名 ref 时是数组，取 [0]），调用 formRef?.updateItem(params) 把最新值回写给表单组件；返回 true。若本次是在类型折叠块里保存，saveTypeField 会再调 syncPersonFieldAcrossTypes 把相同 answerMapKey 的字段同步到其它类型块的组件实例。 → 结果：单字段保存成功且界面值与后端一致；answerMapKey 为空（类型专属字段）时不做跨类型块同步。 （`src/views/expert/expertEdit.vue#L320-L346`, `src/views/expert/expertEdit.vue#L406-L410`）

### 多份表单页新增一份信息并入库（`flow_add_form_portion`）
- **触发入口**：`添加信息` / `@click="addMultiTabFormItem(item, index)"`（`src/views/expert/expertEdit.vue#L38-L43`）
- **前置条件**：当前页签 item.multiAble 为真（v-else-if="item.multiAble"），且 v-if="!isReadOnlyMode" 成立；新建的一份先以 webId- 前缀的临时 id 存在本地，不立即入库；「添加信息」在新增模式与详情可编辑模式都会渲染，但走 savePageAnswers 入库的只有详情可编辑模式（那里渲染 edit-form-answer 并绑定 saveEdit）；新增模式不触发 saveEdit，新份随整页「保 存」由 collectFormAnswers 一起提交
  1. 条件：无条件（点击按钮时） → addMultiTabFormItem 生成 { id: `webId-${getUuid()}`, fields: FormUtils.getEmptyPageFields(item) } 推入 this.pagesList[index].pageFieldAnswers，并把 item.multiActive 指向新 id 以展开它；此步不发起任何请求。 → 结果：页面上出现一份空的「NO.N 页名」折叠表单，等待填写。 （`src/views/expert/expertEdit.vue#L451-L459`）
  2. 条件：仅在填写后提交该份表单（saveEdit 收到 fieldItem.id 以 'webId-' 开头）时 → saveEdit 首行 if (fieldItem.id.startsWith('webId-')) 转调 addForm：在 fields 中按 params.id 定位字段（找不到则 return），把 answerItems 精简后写回该字段，组装 formParams = { shId, pageId: item.id, formId: fItem.formId, recordId: this.expertId, idx: fieldIndex, fields } 并 POST /admin/form/savePageAnswers。（`callId`: expert__expertEdit__c008__savePageAnswers） → 结果：errno !== 0 时 warning(res.errmsg) 并 return；res.data 为空时 console.error('添加份后没有id') 且不回填；成功时用返回的 id 覆盖 pageFieldAnswers[fieldIndex].id、把 multiActive 指向它，并给该份所有 field.answerId 赋新 id。 （`src/views/expert/expertEdit.vue#L390-L391`, `src/views/expert/expertEdit.vue#L423-L449`）

### 删除多份表单页中的一份信息（`flow_delete_form_portion`）
- **触发入口**：`删除` / `@click.stop.prevent="delForm(fieldItem, fieldIndex, item, index)"`（`src/views/expert/expertEdit.vue#L51-L54`）
- **前置条件**：折叠标题右侧的删除区仅在 !isReadOnlyMode && fieldItem.id && item.pageFieldAnswers.length > 1 时渲染（只剩一份不允许删）；点击带 .stop.prevent，不会同时触发展开/收起
  1. 条件：仅在 fieldItem.id 以 'webId-' 开头（尚未入库的临时份）时 → 直接 this.pagesList[index].pageFieldAnswers.splice(fieldIndex, 1) 移除，不弹确认、不发请求。 → 结果：临时份从页面消失，后端无变更。 （`src/views/expert/expertEdit.vue#L413-L416`）
  2. 条件：仅在 fieldItem.id 为真实答案 id（已入库）且确认框被确认后 → $confirm('确定要删除吗？删除后关联数据会丢失且不可恢复，请谨慎操作！', '删除', { type: 'warning' }) 通过后，POST /admin/form/deleteAnswerById 传 answerId: fieldItem.id。（`callId`: expert__expertEdit__c007__deleteAnswerById） → 结果：errno !== 0 时 warning(res.errmsg) 并 return，该份保留；成功时 splice 掉对应份，页签里的份数减一。 （`src/views/expert/expertEdit.vue#L417-L421`）

### 生成专家编号（`flow_generate_expert_no`）
- **触发入口**：`生成` / `@click="setExpertNo(configList, memberNoItem)"`（`src/views/expert/expertEdit.vue#L92-L95`）
- **前置条件**：该按钮渲染在 form-list 的 expertNo 插槽里：v-if="!isReadOnlyMode && Number(item.flag) === 28"；该插槽位于 canEditExistingExpert 为假的 v-else 分支，此处 !isReadOnlyMode 等价于 !isEditMode，所以按钮只在新增模式的专家编号页出现（详情模式该页渲染 edit-form-answer / form-list-table-edit，没有此插槽）；按钮带 v-prevent-re-click 指令，防重复点击；setExpertNo 用 debounce 包裹
  1. 条件：无条件（触发被 debounce 包装的 setExpertNo 后） → POST /admin/expert/getCurrentExpertNo 传 shId: this.$getShId()、expertInfoId: this.expertId || ''，向后端申请一个可用专家编号。（`callId`: expert__expertEdit__c005__getCurrentExpertNo） → 结果：errno !== 0 时 warning(res.errmsg) 且不回填；errno === 0 时把 res.data 写入 memberNoItem.answer，编号直接显示在该字段上。 （`src/views/expert/expertEdit.vue#L370-L378`）
  2. 条件：仅在生成成功后（字段值已回填） → 生成的编号只是填进表单字段 memberNoItem.answer，本方法自身不落库；由于该按钮只在新增模式出现，真正入库只能等整体「保 存」（POST /admin/expert/save 把 formPages 一起提交），详情模式的单字段保存不会经过这个按钮。 → 结果：编号字段显示新编号，用户仍需点「保 存」触发整页保存才会持久化。 （`src/views/expert/expertEdit.vue#L376`, `src/views/expert/expertEdit.vue#L526-L548`）

### 新增专家整页保存（`flow_save_expert`）
- **触发入口**：`保 存` / `@click="save"`（`src/views/expert/expertEdit.vue#L107-L111`）
- **前置条件**：按钮仅在 !isEditMode && canEditExpert（新增模式且具备 expertList.edit）时渲染；save 为 debounce(async function, 300)，连续点击 300ms 内只执行一次
  1. 条件：仅在 !this.isEditMode && this.showTypeSelect && !this.addTypeChosen（新增且需选类型但还没选）时 → 直接 warning('请选择专家类型') 并 return，不进入校验与保存。 → 结果：保存被拦截，页面停留当前状态。 （`src/views/expert/expertEdit.vue#L526-L530`）
  2. 条件：仅在类型校验通过后 → loading = true，调用 getFromAnswer() → FormUtils.collectFormAnswers({ pagesList, getComponentRef, hasVerify: true, showErrors: false, onValidationError })，逐字段校验并收集 { pageId, fieldId, answer }；校验失败时 onValidationError 里 $message.warning(message)、把 activeName 切到出错页签、多份页设置 targetPage.multiActive、$nextTick 后调 formRef.showErrorAndScroll(fieldPositionIndex) 滚动定位，collectFormAnswers 返回 -1 时 loading = false 并中止。 → 结果：表单校验失败则不提交；全部通过则进入保存请求。 （`src/views/expert/expertEdit.vue#L490-L524`, `src/views/expert/expertEdit.vue#L531-L537`）
  3. 条件：仅在 getFromAnswer 未返回 -1（校验通过）时 → POST /admin/expert/save 提交 saveExpertDetail({ formPages, expertId, userId: this.currentUserId, actorTypeId: this.currentActorTypeId() })，其中 actorTypeId = Number(this.actorTypeId) || 0。（`callId`: expert__expertEdit__c009__saveExpertDetail） → 结果：成功时 loading = false、$message.success('保存成功') 并调用 returnBack() 关闭页签返回上一页；失败时 catch (e) 只把 loading 复位，不跳转也不重试，页面自身不再追加提示（saveExpertDetail 经 http.resFn 封装：业务 errno !== 0 已由 resFn 统一 warning(res.errmsg) 后 reject，网络异常由 axios 拦截器先提示，二者随后都在这里被 catch 吞掉）。 （`src/views/expert/expertEdit.vue#L526-L552`, `src/views/expert/expertEdit.vue#L348-L351`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返 回` / `@click="returnBack"（mixin 方法）`（`src/views/expert/expertEdit.vue#L110`, `src/common/mixin.js#L422-L426`）
- **前置条件**：底部 fixed-bottom-btn 的 btn 插槽里「返 回」无条件渲染
  1. 条件：无条件 → returnBack()：先 this.$closeTagView() 关闭当前页签，再 this.$router.go(-1) 回退到进入本页之前的页面（通常是专家库列表）。 → 结果：关闭「专家详情」标签并返回上一页；未保存的新增内容不保留。 （`src/views/expert/expertEdit.vue#L110`, `src/common/mixin.js#L422-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `expert__expertEdit__c001__getFormConfig` | getFormConfigMixin | `GET /admin/chamberConfig/formConfig` | `2d634e51ae806676055857e8def08fa8e445f378df06f715ec30cc4e78ccc51d` | if (resData) return resData; | `src/common/mixins/requestDataMixins.js#L33` |
| `expert__expertEdit__c002__getExpertDetail` | requestExpertDetail | `GET /admin/expert/expertDetail` | `c76cf4044ecaee5a75a6d39710dd6b0c3967bf541250268c1add1167a7e408f5` | if (this.expertId) | `src/views/expert/expertEdit.vue#L225` |
| `expert__expertEdit__c003__expertFormPages` | getAddModePages | `GET /admin/expert/formPages` | `3a73a6bb7c656aee79c24bd387ac130ed119162f5e60845914860bfb2286973e` | if (!this.showTypeSelect) { let formRes = await this.getFormConfigMixin(); return await FormUtils.getF ; if (!this.addTypeChosen) return []; | `src/views/expert/expertEdit.vue#L251` |
| `expert__expertEdit__c004__expertApplyTypeList` | getExpertTypeOptions | `GET /admin/expertApplyType/list` | `6c1eecca018f16393ab8ac32ed652e17b245e85214548f99bd19442ce683d933` | - | `src/views/expert/expertEdit.vue#L356` |
| `expert__expertEdit__c005__getCurrentExpertNo` | <top_level> | `POST /admin/expert/getCurrentExpertNo` | `2bb6d8e4b04659dbcc4b3fd6d95c1535356d04b896018d87773f3a6b98ac7719` | - | `src/views/expert/expertEdit.vue#L371-L374` |
| `expert__expertEdit__c006__updateSingleFieldAns` | saveEdit | `POST /admin/form/updateSingleFieldAns` | `178af89bdfec4dbf39b8a10f411766ba64a4925b60faa74589a11d664320c7a7` | if (fieldItem.id.startsWith('webId-')) return this.addForm(params, fieldItem, fieldIndex, item, index); | `src/views/expert/expertEdit.vue#L400` |
| `expert__expertEdit__c007__deleteAnswerById` | 删除 | `POST /admin/form/deleteAnswerById` | `befce0c0e1ac09cc2cabdf4d353806aa475ca2c39f8092b318fcef2a99f94705` | if (fieldItem.id.startsWith('webId-')) { return this.pagesList[index].pageFieldAnswers.splice(fieldIndex, 1) | `src/views/expert/expertEdit.vue#L418` |
| `expert__expertEdit__c008__savePageAnswers` | addForm | `POST /admin/form/savePageAnswers` | `04fe0428fa82b614072750581cef42a6fc4a633bcc06a7dc92809e25e8101f4e` | - | `src/views/expert/expertEdit.vue#L440` |
| `expert__expertEdit__c009__saveExpertDetail` | <top_level> | `POST /admin/expert/save` | `ee616adaef93d9aa9614301761e10604c556122232a956c30e6b6107944177e9` | - | `src/views/expert/expertEdit.vue#L539-L544` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__formList`（`src/components/xhyForm/formList.vue`，确定性：`conditional`）
  - `comp__components__xhyForm__editFormAnswer__editFormAnswer`（`src/components/xhyForm/editFormAnswer/editFormAnswer.vue`，确定性：`conditional`）
  - `comp__components__xhyForm__formListTable`（`src/components/xhyForm/formListTable.vue`，确定性：`conditional`）
  - `comp__components__xhyForm__formListTableEdit`（`src/components/xhyForm/formListTableEdit.vue`，确定性：`conditional`）
  - `comp__components__util__fixedBottomBtn`（`src/components/util/fixedBottomBtn.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `replace` → `expert__expertList`（参数：无，`src/views/expert/expertEdit.vue#L212`）

## 七、副作用与异常边界

- **[route_navigation]** `expert__expertList（/expert/expertList）`：created 里的页内功能位门禁：!canEditExpert && !expertId 时 this.$router.replace('/expert/expertList') 换成专家库列表，避免无权限用户停留在新增页。（`src/views/expert/expertEdit.vue#L210-L214`）
- **[route_navigation]** `$router.go(-1)（历史回退到上一页）`：返回按钮与保存成功都会调用 mixin 的 returnBack：先 $closeTagView() 关闭页签再 $router.go(-1) 回退到上一页。（`src/common/mixin.js#L422-L426`, `src/views/expert/expertEdit.vue#L110`, `src/views/expert/expertEdit.vue#L548`）
- **[vuex_write]** `Vuex:REQUEST_DATA_Obj.formConfig`：新增模式的 !showTypeSelect 分支经 getFormConfigMixin 首次拉 /admin/chamberConfig/formConfig 后，把返回值 commit 进 Vuex 的 requestDataObj.formConfig 作为全局缓存，后续页面命中缓存不再发请求。（`src/common/mixins/requestDataMixins.js#L29-L36`）
- **[shared_component_open]** `comp__components__xhyForm__formList`：只读形态与新增形态共用 form-list 渲染字段（show-field、showSubForm、:disabled="isReadOnlyMode"、:searchCompanyByName、:disableSubFormRequired="!isEditMode"），专家编号页还通过 expertNo 插槽注入「生成」按钮。（`src/views/expert/expertEdit.vue#L30-L34`, `src/views/expert/expertEdit.vue#L64-L67`, `src/views/expert/expertEdit.vue#L88-L96`）
- **[shared_component_open]** `comp__components__xhyForm__editFormAnswer__editFormAnswer`：详情可编辑时用 edit-form-answer 承担单字段编辑与保存事件（:edit-field-api="updateExpertSingleFieldAns"、:record-id、:sub-form-record-id、@saveEdit）。（`src/views/expert/expertEdit.vue#L25-L29`, `src/views/expert/expertEdit.vue#L59-L61`, `src/views/expert/expertEdit.vue#L76-L79`）
- **[shared_component_open]** `comp__components__xhyForm__formListTable`：showType === 2 的页在只读/新增形态下改用表格形态的 form-list-table（:recordId、:sub-form-record-id、:form-list-data、:disabled）。（`src/views/expert/expertEdit.vue#L98-L101`）
- **[shared_component_open]** `comp__components__xhyForm__formListTableEdit`：showType === 2 的页在详情可编辑形态下改用 form-list-table-edit（:edit-field-api="updateExpertSingleFieldAns"）做表格内字段编辑。（`src/views/expert/expertEdit.vue#L81-L84`）
- **[shared_component_open]** `comp__components__util__fixedBottomBtn`：页面底部固定操作条 fixed-bottom-btn 的 btn 插槽承载「保 存」（!isEditMode && canEditExpert）与「返 回」两个按钮。（`src/views/expert/expertEdit.vue#L107-L112`）

- **边界/异常**：无 $perm('expertList.edit') 权限且 URL 不带 id（走新增模式） → created 中 warning('暂无专家编辑权限') 后 $router.replace('/expert/expertList') 并 return，getExpertTypeOptions 与 requestExpertDetail 都不发起。（`src/views/expert/expertEdit.vue#L210-L214`）
- **边界/异常**：无 $perm('expertList.edit') 权限但 URL 带 id（详情模式），或 query.readonly === '1' → canEditExistingExpert 为 false → isReadOnlyMode 为 true，表单降级为只读 form-list / form-list-table（:disabled），「添加信息」「删除」「生成」不渲染，「保 存」也不渲染（!isEditMode 不成立），只能查看与「返 回」。（`src/views/expert/expertEdit.vue#L187-L192`, `src/views/expert/expertEdit.vue#L38-L43`, `src/views/expert/expertEdit.vue#L107-L111`）
- **边界/异常**：/admin/expertApplyType/list 返回 errno !== 0 或请求抛错 → errno !== 0 时 warning(res.errmsg) 且 expertTypeOptions = []；抛错时 console.error('获取专家类型失败:', e) 并同样置空。结果 showTypeSelect 变为 false，新增模式退回「整份专家表单 + getFormConfig」路径，详情页不受影响。（`src/views/expert/expertEdit.vue#L354-L368`, `src/views/expert/expertEdit.vue#L193-L196`, `src/views/expert/expertEdit.vue#L245-L250`）
- **边界/异常**：GET /admin/expert/expertDetail 失败（业务 errno !== 0 或请求被 reject） → getExpertDetail 由 http.resFn 封装：业务失败先统一 warning(res.errmsg) 再 reject，网络异常由 axios 拦截器先弹错误提示；requestExpertDetail 没有 try/catch，created 里又是未 await 地调用，rejection 无人捕获（控制台出现未处理的 Promise 拒绝），setTypeGroups 与 pagesList 赋值都不执行，页签不渲染（pagesList 保持 []），页面只剩空的表单区与底部「返 回」。（`src/views/expert/expertEdit.vue#L216`, `src/views/expert/expertEdit.vue#L223-L231`）
- **边界/异常**：字段级写接口（updateSingleFieldAns / deleteAnswerById / savePageAnswers）或 getCurrentExpertNo 请求被 reject（网络、鉴权异常） → 这些函数直接用 http.json / http.post（未经 resFn 封装），业务 errno !== 0 由调用点自行 warning 处理；但 saveEdit、addForm、delForm、setExpertNo 都没有 try/catch（delForm 连 $confirm 取消造成的 rejection 也不捕获），请求 reject 时组件值不回写、页签份数不变，控制台出现未处理的 Promise 拒绝，网络异常由全局 axios 拦截器统一弹出错误提示。（`src/views/expert/expertEdit.vue#L400-L403`, `src/views/expert/expertEdit.vue#L417-L420`, `src/views/expert/expertEdit.vue#L440-L442`, `src/views/expert/expertEdit.vue#L370-L377`）
- **边界/异常**：新增模式已显示类型选择器但未选类型就点保存 → save 首个分支 !this.isEditMode && this.showTypeSelect && !this.addTypeChosen 成立 → warning('请选择专家类型') 并 return，不发 saveExpertDetail。（`src/views/expert/expertEdit.vue#L526-L530`）
- **边界/异常**：整页保存时表单校验不通过 → collectFormAnswers 返回 -1，save 把 loading 复位并中止；错误处理里还会自动切到出错页签、展开对应份并调 formRef.showErrorAndScroll 定位字段（showErrors: false 时由页面自己展示 message）。（`src/views/expert/expertEdit.vue#L493-L523`, `src/views/expert/expertEdit.vue#L533-L537`）
- **边界/异常**：保存 /admin/expert/save 失败（业务 errno !== 0 或网络异常，resFn / axios 拦截器处理后 reject） → catch (e) 只执行 this.loading = false，页面自身不追加提示、不跳转，停留在当前编辑态；业务失败时 resFn 已 warning(res.errmsg)，网络异常时 axios 拦截器已 error 提示，故用户仍能看到全局错误提示，而 $message.success('保存成功') 不会执行。（`src/views/expert/expertEdit.vue#L549-L551`）
- **边界/异常**：对尚未入库的临时份（id 以 'webId-' 开头）执行删除 → delForm 直接 splice 掉该份，既不弹确认也不发 deleteAnswerById，避免用临时 id 请求后端。（`src/views/expert/expertEdit.vue#L413-L416`）
- **边界/异常**：删除真实份时用户取消确认框 → $confirm 的 reject 没有被 try/catch 包裹，delForm 在 await 处提前中断，页面数据不变（控制台会出现未处理的 Promise 拒绝）。（`src/views/expert/expertEdit.vue#L417-L420`）
- **边界/异常**：/admin/form/savePageAnswers 成功但返回 data 为空 → console.error('添加份后没有id')，不回填 id / multiActive / field.answerId，该份仍带着 webId- 临时 id（再次编辑与删除会走临时分支）。（`src/views/expert/expertEdit.vue#L440-L448`）
- **边界/异常**：addForm 在 fields 里找不到 params.id（字段集合已被切换过） → fIndex < 0 时直接 return，不发保存请求。（`src/views/expert/expertEdit.vue#L424-L427`）
- **边界/异常**：生成专家编号时后端返回 errno !== 0 → setExpertNo 里 warning(res.errmsg) 并结束，memberNoItem.answer 保持原值不被覆盖。（`src/views/expert/expertEdit.vue#L374-L377`）
- **边界/异常**：详情属于多个专家类型但某个类型没取到个人信息页（personPage 为空） → isMultiTypePersonPage 的 typeGroups.every(group => group.personPage) 不成立，该页退回普通单份渲染，不启用类型折叠。（`src/views/expert/expertEdit.vue#L303-L310`, `src/views/expert/expertEdit.vue#L19-L37`）
- **边界/异常**：类型折叠块里保存的字段没有 answerMapKey（类型专属字段） → syncPersonFieldAcrossTypes 中 if (!key) return，不做跨类型块同步，仅当前块更新。（`src/views/expert/expertEdit.vue#L333-L346`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：字段渲染、内联校验与部分字段级请求封装在共享组件中：form-list（19 个接口调用，含 getPhoneArea/regionList/showMemberInfo/people_member/userFields/companyFields 等）、edit-form-answer（7 个接口调用），且页面把 :edit-field-api="updateExpertSingleFieldAns" 传给它们，组件内部也可能发起单字段保存；这些内部交互不在本页入口切片内展开。（`src/views/expert/expertEdit.vue#L25-L34`, `src/views/expert/expertEdit.vue#L59-L67`, `src/views/expert/expertEdit.vue#L88-L96`）
- **[other]**（`refId=None`）：canEditExpert 依赖全局注入的 $perm('expertList.edit') 权限位，其后端权限点映射不在本页源码内；此外 FormUtils.handleFormPage / getFormPageList / collectFormAnswers 的页结构转换与校验细节封装在 src/utils/formUtils 中，仅能看到调用点。（`src/views/expert/expertEdit.vue#L181-L183`, `src/views/expert/expertEdit.vue#L231`, `src/views/expert/expertEdit.vue#L493-L495`）
