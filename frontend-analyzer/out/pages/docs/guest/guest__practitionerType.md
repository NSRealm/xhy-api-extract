# `/guest/practitionerType` — 用户管理 > 从业类型

- **`pageId`**：`guest__practitionerType` · **菜单域**：`guest` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/guest/practitioner/practitionerType.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1665-L1672`

## 一、页面概览

「从业类型」页（/guest/practitionerType）位于左侧导航「用户管理 -> 从业类型」，维护从业域的人员/机构类型及其从业配置（证书模板、管理机构、启用评价）；同一 .vue 亦被「字段管理」页以 props（embedded / onlyRegistration / showPractitionerConfig / showBasicFields / subjectType）内嵌复用，四种形态决定列表列、弹窗表单区块与请求域。左侧菜单显隐由后端 res.path 重算 meta.hidden，路由本身需登录后直达且未声明 meta.adminPerm。首屏 created 调用 init()，用 Promise.all 并发调用 getTypeList 与 getBranchOptions：类型列表请求（/admin/practitionerType/typeList，onlyRegistration 为 false 时改走 /admin/actorType/typeList）必然发出；分支机构选项仅在 this.branchOptions 为空且 Vuex 的 branchListMixin 无缓存时才请求 /admin/chamber_branch/listWithOutSettledChamber。新增/编辑弹窗确认后分两步提交：先写类型自身（practitionersCreateType / practitionersUpdateType），再调 /admin/practitionerType/saveConfig 只提交本侧负责的从业配置；行操作还可跳转 /form/fieldIntegration 配置字段，并调用 field-hidden-set（showModal）、search-rule-vis（openSearchSetting）与名片名录设置弹窗（open）。

## 二、四层权限与入口约束

- **访问入口**：左侧导航「用户管理 -> 从业类型」进入 /guest/practitionerType（subjectType 默认 1，即人员类型）；同组件被 /guest/practiceCompanyType（subjectType=2，机构类型）与「字段管理」页内嵌复用，内嵌时通过 embedded / onlyRegistration / showPractitionerConfig / showBasicFields 四个 props 切换形态。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/guest/practitionerType`） · 静态隐藏：`False`
- 静态路由表只声明 meta.title=从业类型，未设置 meta.hidden、未设置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内（src/router/index.js#L1665-L1672）
- 左侧导航显隐由 permission.js 的 getAddRoute 按后端返回的角色路由重算：child.meta.hidden = child.meta.adminPerm ? getCurrentAdminLevel() < child.meta.adminPerm || !!child.meta.hidden : !checkPathExistence(role, route[i].path, path)（第 42-44 行）；后端下发 /guest/practitionerType 时左侧菜单显示，未下发时隐藏，该计算只作用于左侧导航树

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由 requiresLogin 为 true 且未列入放行清单：beforeEach 中 whiteList.includes(to.path) 不成立，且 !getShId() || !getAdminId() || !getAuthorization() 时直接 next({path: '/login'})（permission.js 第 158-168 行）
- 登录后动态路由全量 addRoutes 注册，beforeEach 只按登录态与 to.matched 上的 meta.adminPerm 拦截（第 170-178 行），不针对后端菜单路径做 URL 直达拦截；本路由未声明 meta.adminPerm，因此没有管理员级别门槛（physicalRoutePruningGates 为空）

### 2.3 页内控件门控（`uiElementGuards`）
- 「添加」按钮常显（L6）；「返回」按钮 v-if="!embedded"，作为「字段管理」页内嵌子区块时隐藏（L8）
- 列表「人员类型名称」/「机构类型名称」列 label 按 :label="subjectType === 1 ? '人员类型名称' : '机构类型名称'" 切换（L14）
- 「从业资格证书」/「从业资质证书」列与管理机构列均 v-if="showPractitionerConfig"；管理机构单元格值由 getManageBranchName(row.manageBranchId) 渲染（L16-L21）
- 行内「从业字段」按钮 v-if="showPractitionerConfig" 且带 v-permission="3" 指令（需 3 级权限指令校验）（L27）
- 「查询设置」下拉中「查询规则设置」v-if="subjectType === 1"，「查询字段设置」常显（L34-L35）
- 编辑/新增弹窗 append-to-body 且 :visible.sync="praTypeVis"、:title="dialogTitle"（L46）
- 弹窗「基本信息」区块 v-if="showBasicFields"，含类型名称输入框与「开启登记/开启年审」开关；开关 :disabled="registrationLocked"，并在 registrationLocked 时显示提示「（必须开启，不可关闭）」（L52-L73）
- registrationLocked = this.showBasicFields && this.onlyRegistration（L249-L251）；独立路由默认 onlyRegistration=true，故开关锁死为开启
- 弹窗「从业配置」区块 v-if="showPractitionerConfig"：证书下拉选项来自 certTemplateList、「管理机构」下拉 :disabled="isBranchAdmin" 且「总会」选项 v-if="!isBranchAdmin"、「启用评价」开关 v-if="subjectType === 1"（L79-L101）
- isBranchAdmin = Number(this.branchIdMixin) > 0（L240-L242）；为真时 manageBranchSelectOptions 只保留 Number(item.id || item.branchId) === branchId 的分支（L252-L258）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：9 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 9 处前端调用点全部命中后端契约（共 9 条路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created() 直接调用 this.init()；init() 用 `await Promise.all([ this.getTypeList(), this.getBranchOptions() ])` 同步进入两个方法：getTypeList 立即发起类型列表请求；getBranchOptions 先做缓存短路（this.branchOptions 已加载则直接返回，否则 this.branchListMixin 有 Vuex 缓存则不请求），只有缓存为空才调用 fetchBranchOptions 发分支机构请求，故首屏实际发出 1 或 2 个请求。；结果：类型列表请求与分支机构选项处理在同一 tick 内并发启动、互不等待（分支机构命中缓存时不发请求）；本步本身不写页面数据，结果由后续步骤落地。 （证据：`src/views/guest/practitioner/practitionerType.vue#L224-L226`, `src/views/guest/practitioner/practitionerType.vue#L262-L267`）
2. **[created]** 条件：仅在 this.onlyRegistration 为真（独立路由 /guest/practitionerType 的默认取值）时走从业域接口 → getTypeList()（init 并发调用之一）：组装 params{shId: this.$getShId(), subjectType: this.subjectType}，先置 this.loading = true，再 await practitionerTypeList(params)。（覆盖 `callId`: guest__practitionerType__c001__practitionerTypeList）；结果：this.list = res?.data || []（服务端只返回「已开启登记」的类型子集），this.loading 复位；res.errno !== 0 时仅 $message.warning(res.errmsg) 并提前返回。 （证据：`src/views/guest/practitioner/practitionerType.vue#L277-L297`）
3. **[created]** 条件：仅在 this.onlyRegistration 为假（「字段管理」页「个人字段 / 单位字段」侧内嵌）时走 actor 域接口 → getTypeList() 的 else 分支：同样组装 params{shId, subjectType}，改调 await actorTypeList(params) 取类型全集（不看登记是否开启）。（覆盖 `callId`: guest__practitionerType__c002__actorTypeList）；结果：this.list 填充类型全集；两分支互斥，同一次首屏只发出其中一个请求。 （证据：`src/views/guest/practitioner/practitionerType.vue#L284-L289`）
4. **[created]** 条件：无条件（this.branchListMixin 已有缓存时不发请求，仅复用 Vuex 中的分支列表） → getBranchOptions()（init 并发调用之二）：if (this.branchOptions.length) 直接返回；否则 const branchList = this.branchListMixin?.length ? this.branchListMixin : await this.fetchBranchOptions()，其中 fetchBranchOptions() 调用 getBranchList({ shId: this.$getShId(), page: 1, size: 1000 })，取 res?.data?.list || []；最后 this.branchOptions = (branchList || []).filter(item => item.branchType !== 3)。（覆盖 `callId`: guest__practitionerType__c004__getBranchList）；结果：this.branchOptions 落地（剔除 branchType === 3 的分支），供「管理机构」下拉与 getManageBranchName 使用；res.errno !== 0 时仅 warning 提示并返回 undefined，branchOptions 变为空数组。 （证据：`src/views/guest/practitioner/practitionerType.vue#L309-L323`, `src/common/mixin.js#L286-L290`）

## 四、用户核心交互流

### 新增从业类型（`flow_add_type`）
- **触发入口**：`添加` / `@click="add"`（`src/views/guest/practitioner/practitionerType.vue#L6`）
- **前置条件**：证书模板或分支机构接口失败时仅提示，弹窗仍会打开（下拉为空）
  1. 条件：仅在 this.certTemplateList 为空时真正发请求（if (this.certTemplateList.length) return 直接复用缓存） → await this.getCertTemplateList()：按 const certType = this.subjectType === 2 ? 1 : 2 组装 { type: certType, shId: this.$getShId() } 并调用 certList。（`callId`: guest__practitionerType__c003__certList） → 结果：this.certTemplateList = res?.data || []，填充弹窗「从业资格证书 / 从业资质证书」下拉；errno !== 0 时 warning 后返回，下拉保持为空。 （`src/views/guest/practitioner/practitionerType.vue#L300-L307`, `src/views/guest/practitioner/practitionerType.vue#L325-L326`）
  2. 条件：无条件 → await this.getBranchOptions() 复用首屏已取的分支机构（已缓存不再发请求）；随后重置 this.form = { id: '', typeName: '', certId: '', manageBranchId: this.isBranchAdmin ? Number(this.branchIdMixin) : 0, registrationEnable: this.registrationLocked, evaluationEnable: false }，并置 this.praTypeVis = true。 → 结果：弹窗以空表单打开：管理机构默认取当前分会（分会管理员）或 0「总会」；开启登记默认值取 registrationLocked（独立路由下为 true）。 （`src/views/guest/practitioner/practitionerType.vue#L325-L339`）

### 编辑已有从业类型（`flow_edit_type`）
- **触发入口**：`编辑` / `@click.stop="update(row)"`（`src/views/guest/practitioner/practitionerType.vue#L24`）
- **前置条件**：行数据来自 getTypeList 返回的类型列表
  1. 条件：两步都带缓存短路：证书模板仅在 this.certTemplateList 为空时才请求 /admin/cert/certList，分支机构仅在 this.branchOptions 为空且 Vuex 的 branchListMixin 无缓存时才请求 /admin/chamber_branch/listWithOutSettledChamber → await this.getCertTemplateList()（缓存命中则直接返回）与 await this.getBranchOptions()，为保证弹窗下拉有值，两步按源码顺序 await 串行。 → 结果：证书模板与分支机构选项就绪；接口失败时只提示不阻断。 （`src/views/guest/practitioner/practitionerType.vue#L348-L350`）
  2. 条件：仅在 !this.onlyRegistration（「个人字段 / 单位字段」侧内嵌，行数据不含从业配置）时 → const res = await practitionerTypeInfo({ typeId: row.id })；res.errno === 0 时 config = res?.data || {}（否则沿用 row）。（`callId`: guest__practitionerType__c005__practitionerTypeInfo） → 结果：拿到该类型的从业配置用于回填；从业侧列表（onlyRegistration=true）行内已带这些字段，不再多发请求。 （`src/views/guest/practitioner/practitionerType.vue#L351-L355`）
  3. 条件：无条件 → 回填 this.form：id / typeName 取行数据，certId = config.certId || ''，manageBranchId = config.manageBranchId || 0，registrationEnable = this.registrationLocked ? true : (config.registrationEnable != null ? !!config.registrationEnable : !!config.registrationActive)（兼容新旧返回字段），evaluationEnable = !!config.evaluationEnable；最后 this.praTypeVis = true。 → 结果：弹窗以该类型当前配置打开；锁死入口的开关统一显示为开启，可配置入口按真实值回填。 （`src/views/guest/practitioner/practitionerType.vue#L356-L369`）

### 确认保存类型与从业配置（两步提交）（`flow_submit_type`）
- **触发入口**：`确 定` / `@click="submitPraType()"`（`src/views/guest/practitioner/practitionerType.vue#L106`）
- **前置条件**：类型名称必填：if (!this.form.typeName) 时提示「请输入类型名称」，不发起任何请求；第一步写类型自身失败（errno !== 0）时中止，不再提交第二步配置
  1. 条件：仅在 this.form.typeName 非空时继续 → 组装 typeParams{id: this.form.id || undefined, shId, subjectType: this.subjectType, typeName: this.form.typeName}；按 let typeApi = this.form.id ? practitionersUpdateType : practitionersCreateType 选择接口，await typeApi(JSON.stringify(typeParams)) 提交类型自身。（`callId`: guest__practitionerType__c006__practitionersCreateType, guest__practitionerType__c007__practitionersUpdateType） → 结果：typeRes.errno !== 0 时 warning 并中止；成功时 const typeId = this.form.id || typeRes.data（新建时取后端返回的新类型 id 供第二步使用）。 （`src/views/guest/practitioner/practitionerType.vue#L380-L394`）
  2. 条件：无条件（在第一步成功后执行） → 组装 configParams{id: typeId, shId}：this.showBasicFields 时 configParams.registrationEnable = this.registrationLocked ? true : !!this.form.registrationEnable；否则若 !this.form.id（从业侧兜底新建）则 registrationEnable = true；this.showPractitionerConfig 时补 certId = this.form.certId || 0、manageBranchId = this.form.manageBranchId || 0，subjectType === 1 时再补 evaluationEnable；随后 await savePractitionerTypeConfig(JSON.stringify(configParams))。（`callId`: guest__practitionerType__c008__savePractitionerTypeConfig） → 结果：按 configRes.errno === 0 ? 'success' : 'warning' 提示 configRes.errmsg；成功时 this.getTypeList() 重刷列表、this.praTypeVis = false 关闭弹窗，并 this.$emit('changed') 通知外层平铺的类型 tab 重新拉取类型（失败时弹窗保持打开、列表不刷新）。 （`src/views/guest/practitioner/practitionerType.vue#L396-L421`）

### 取消编辑弹窗（`flow_cancel_dialog`）
- **触发入口**：`取 消` / `@click="praTypeVis = false"`（`src/views/guest/practitioner/practitionerType.vue#L105`）
  1. 条件：无条件 → 直接把 this.praTypeVis 置为 false 关闭弹窗，不调用任何接口、不重置 this.form；下次「添加」或「编辑」会整体重建 form。 → 结果：弹窗关闭，列表与后端数据均不变。 （`src/views/guest/practitioner/practitionerType.vue#L105`, `src/views/guest/practitioner/practitionerType.vue#L328-L338`）

### 删除从业类型（`flow_delete_type`）
- **触发入口**：`删除` / `@click.stop="del(row)"`（`src/views/guest/practitioner/practitionerType.vue#L28`）
- **前置条件**：执行前弹出 $confirm「您确定要删除吗？删除后关联数据会丢失且不可恢复，请谨慎操作！」，$confirm 的 then 链没有 catch：点「取消」时 promise reject 无人处理（控制台出现未捕获 rejection），不会继续删除
  1. 条件：无条件（$confirm 确认后） → 调用 practitionerDeleteType({ typeId: row.id, shId: this.$getShId() })，按 res.errno === 0 ? 'success' : 'warning' 提示 res.errmsg。（`callId`: guest__practitionerType__c009__practitionerDeleteType） → 结果：删除成功后 this.getTypeList() 重刷列表并 this.$emit('changed') 通知外层把该类型所在的 tab 一并移除。 （`src/views/guest/practitioner/practitionerType.vue#L423-L441`）

### 前往「字段管理」配置该类型的字段（`flow_goto_field_setting`）
- **触发入口**：`从业字段` / `@click.stop="goSetForm(row)"`（`src/views/guest/practitioner/practitionerType.vue#L27`）
- **前置条件**：按钮 v-if="showPractitionerConfig" 且带 v-permission="3" 指令，权限不足时不渲染/不可见
  1. 条件：无条件 → goSetForm(row)：this.$router.push({ path: '/form/fieldIntegration', query: { tab: this.subjectType === 1 ? 'practitioner' : 'practiceCompany', id: row.id, typeName: row.typeName, formId: row.formId, registrationFormId: row.registrationFormId, practitionerType: this.subjectType === 1 ? 1 : 2 } })。 → 结果：跳转到字段管理页并直接定位到该类型对应的字段 tab（人员类型落 practitioner、机构类型落 practiceCompany）。 （`src/views/guest/practitioner/practitionerType.vue#L455-L470`）

### 打开查询规则设置（`flow_query_rule_setting`）
- **触发入口**：`查询设置 -> 查询规则设置` / `@click.native="queryRuleSetting(row)"`（`src/views/guest/practitioner/practitionerType.vue#L34`）
- **前置条件**：该下拉项仅 v-if="subjectType === 1" 时渲染
  1. 条件：无条件 → queryRuleSetting(row)：先赋值 this.currentTitle = this.subjectType === 1 ? '从业人员对外查询设置' : '从业机构对外查询设置'、this.currentSubjectType = this.subjectType === 1 ? 38 : 39、this.currentSubjectId = row.id，再在 this.$nextTick 中调用 this.$refs.searchRuleVis.openSearchSetting()。 → 结果：search-rule-vis 组件以 subject-type=38/39 与 subject-id=row.id 打开查询规则设置面板（组件内部逻辑未在本页切片展开）。 （`src/views/guest/practitioner/practitionerType.vue#L472-L479`, `src/views/guest/practitioner/practitionerType.vue#L111`）

### 打开查询字段设置（`flow_external_query_setting`）
- **触发入口**：`查询设置 -> 查询字段设置` / `@click.native="externalQuerySetting(row)"`（`src/views/guest/practitioner/practitionerType.vue#L35`）
- **前置条件**：「查询字段设置」下拉项常显（不受 subjectType 限制）
  1. 条件：无条件 → externalQuerySetting(row)：先构造 let params = [{ title: '从业字段', formId: row.formId }]；this.subjectType === 1 && row.registrationFormId 时追加 { title: '登记字段', formId: row.registrationFormId }；this.subjectType === 2 时把 params[0].title 置空；最后 this.$refs.fieldHiddenSet.showModal(params)。 → 结果：field-hidden-set（diglog-title=从业对外查询字段设置、hidden-list）以对应表单 id 打开字段显隐设置弹窗。 （`src/views/guest/practitioner/practitionerType.vue#L443-L452`, `src/views/guest/practitioner/practitionerType.vue#L110`）

### 打开名片名录设置（`flow_directory_setting`）
- **触发入口**：`名片名录设置` / `@click.stop="directorySetting(row)"`（`src/views/guest/practitioner/practitionerType.vue#L38`）
  1. 条件：无条件 → directorySetting(row)：调用 this.$refs.directoryDialog.open(row, this.subjectType)，把当前类型行与 subjectType 交给名录设置弹窗。 → 结果：名片名录设置弹窗打开，内部读写 selectedFields / markCover 等接口（3 个内部调用未在本页切片展开）。 （`src/views/guest/practitioner/practitionerType.vue#L482-L484`, `src/views/guest/practitioner/practitionerType.vue#L112`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/guest/practitioner/practitionerType.vue#L8`）
- **前置条件**：按钮 v-if="!embedded"：作为「字段管理」页内嵌子区块时该按钮不渲染，此场景下路由回退无意义
  1. 条件：无条件 → returnBack 由局部 mixin（src/common/mixin.js）提供：先 this.$closeTagView() 关闭当前页签，再 this.$router.go(-1) 返回上一页（浏览器历史回退）。 → 结果：关闭页签并回退到进入从业类型页前的路由。 （`src/common/mixin.js#L422-L426`, `src/views/guest/practitioner/practitionerType.vue#L8`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `guest__practitionerType__c001__practitionerTypeList` | getTypeList | `GET /admin/practitionerType/typeList` | `8218eb4b2af1f66d47e2fe8afbc53aebfae55487a8cd164c4e2d577693595244` | if (this.onlyRegistration) | `src/views/guest/practitioner/practitionerType.vue#L286` |
| `guest__practitionerType__c002__actorTypeList` | getTypeList | `GET /admin/actorType/typeList` | `24dfe64a447fe9e447dafe5dac033167907fa64d260a3cbc9c2d93f97295ea05` | else of if (this.onlyRegistration) | `src/views/guest/practitioner/practitionerType.vue#L288` |
| `guest__practitionerType__c003__certList` | getCertTemplateList | `GET /admin/cert/certList` | `f8f4da8f6e2fde8c3b733f17e74c857015b5ead2af55d0b737dc456b5b2b4cb5` | if (this.certTemplateList.length) return; | `src/views/guest/practitioner/practitionerType.vue#L304` |
| `guest__practitionerType__c004__getBranchList` | fetchBranchOptions | `GET /admin/chamber_branch/listWithOutSettledChamber` | `d775c2ed93baaefe3aea7d6bbb7ca861b399f5f1141bf06519fd1f68a247f77e` | - | `src/views/guest/practitioner/practitionerType.vue#L316-L320` |
| `guest__practitionerType__c005__practitionerTypeInfo` | 编辑 | `GET /admin/practitionerType/getTypeInfo` | `9a561cfd9aef5ab2100d98cb6968403d219b9edaa6360e6b60817fe8d96f01ed` | if (!this.onlyRegistration) | `src/views/guest/practitioner/practitionerType.vue#L353` |
| `guest__practitionerType__c006__practitionersCreateType` | 确 定 | `POST /admin/actorType/createType` | `e847ea7636a124f9940b653c72f3c95cf056c8696bf5c858550a4f068e177336` | else of if (this.form.id) ; if (!this.form.typeName) return this.$message.warning('请输入类型名称'); | `src/views/guest/practitioner/practitionerType.vue#L391` |
| `guest__practitionerType__c007__practitionersUpdateType` | 确 定 | `POST /admin/actorType/updateType` | `fa6ed5f38bf06a32b61b878570d770a9c14be0b094b50ca3123ee9991ea9e5c2` | if (this.form.id) ; if (!this.form.typeName) return this.$message.warning('请输入类型名称'); | `src/views/guest/practitioner/practitionerType.vue#L391` |
| `guest__practitionerType__c008__savePractitionerTypeConfig` | 确 定 | `POST /admin/practitionerType/saveConfig` | `a13c7e5a3159548b24074a131adef14eeb54dc646fb40450e7e2f0067b6e2f39` | - | `src/views/guest/practitioner/practitionerType.vue#L413` |
| `guest__practitionerType__c009__practitionerDeleteType` | 删除 | `POST /admin/actorType/deleteType` | `b7239c024f14d22ac2549be261624495a823f6770ff25b1b4d90308dcf5d0f73` | - | `src/views/guest/practitioner/practitionerType.vue#L429-L432` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `guest__practitionerType__c004__getBranchList` | `data.list` | `list` | 是 | - | `src/views/guest/practitioner/practitionerType.vue#L322` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__fieldHiddenSet`（`src/components/xhyForm/fieldHiddenSet.vue`，确定性：`conditional`）
  - `comp__components__vis__searchRuleVis`（`src/components/vis/searchRuleVis.vue`，确定性：`conditional`）
  - `comp__views__guest__practitioner__components__PractitionerDirectorySettingDialog`（`src/views/guest/practitioner/components/PractitionerDirectorySettingDialog.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `form__fieldIntegration`（参数：tab, id, typeName, formId, registrationFormId, practitionerType，`src/views/guest/practitioner/practitionerType.vue#L459-L469`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyForm__fieldHiddenSet`：页面常驻 <field-hidden-set ref="fieldHiddenSet" hidden-list diglog-title="从业对外查询字段设置">，由「查询字段设置」调用 showModal(params) 打开，内部调用 src/api/xhyForm.js#selectedFields。（`src/views/guest/practitioner/practitionerType.vue#L110`, `src/views/guest/practitioner/practitionerType.vue#L443-L452`）
- **[shared_component_open]** `comp__components__vis__searchRuleVis`：页面常驻 <search-rule-vis ref="searchRuleVis" :show-search-setting="false" :show-link="false" :subject-type="currentSubjectType" :subject-id="String(currentSubjectId)">，由「查询规则设置」在 $nextTick 中调用 openSearchSetting() 打开。（`src/views/guest/practitioner/practitionerType.vue#L111`, `src/views/guest/practitioner/practitionerType.vue#L472-L479`）
- **[shared_component_open]** `comp__views__guest__practitioner__components__PractitionerDirectorySettingDialog`：页面常驻 <practitioner-directory-setting-dialog ref="directoryDialog">，由「名片名录设置」调用 open(row, this.subjectType) 打开；组件内部 3 个接口（selectedFields / markCover 等）未在本页切片展开。（`src/views/guest/practitioner/practitionerType.vue#L112`, `src/views/guest/practitioner/practitionerType.vue#L482-L484`）
- **[route_navigation]** `/form/fieldIntegration`：「从业字段」按钮以 router.push 跳转到字段管理页，query 携带 tab / id / typeName / formId / registrationFormId / practitionerType 六个键用于直接定位该类型的字段 tab。（`src/views/guest/practitioner/practitionerType.vue#L455-L470`）
- **[other]** `组件事件:changed`：保存成功（submitPraType）与删除成功（del）后都会 this.$emit('changed')，通知外层（「字段管理」页平铺的类型 tab）重新拉取类型列表，使新增/改名/删除即时反映到 tab 上；独立路由下该事件无监听方。（`src/views/guest/practitioner/practitionerType.vue#L416-L419`, `src/views/guest/practitioner/practitionerType.vue#L434-L438`）

- **边界/异常**：类型名称为空时点击弹窗「确 定」 → if (!this.form.typeName) 提示「请输入类型名称」并 return，第一步（createType/updateType）与第二步（saveConfig）都不发起。（`src/views/guest/practitioner/practitionerType.vue#L380-L381`）
- **边界/异常**：第一步写类型自身返回 typeRes.errno !== 0 → 只提示 typeRes.errmsg 后 return，不提交 saveConfig，弹窗保持打开、列表不刷新（避免只改了一半）。（`src/views/guest/practitioner/practitionerType.vue#L390-L393`）
- **边界/异常**：saveConfig 返回 configRes.errno !== 0 → 按 'warning' 提示 configRes.errmsg；不执行 getTypeList()、不关闭弹窗、不 emit changed，用户可修正后重试。（`src/views/guest/practitioner/practitionerType.vue#L413-L421`）
- **边界/异常**：证书模板接口 /admin/cert/certList 或分支机构接口返回 errno !== 0 → 各自 $message.warning(res.errmsg) 后返回 undefined，add()/update() 不会中断，弹窗照常打开但证书模板或管理机构下拉为空。（`src/views/guest/practitioner/practitionerType.vue#L304-L307`, `src/views/guest/practitioner/practitionerType.vue#L320-L322`, `src/views/guest/practitioner/practitionerType.vue#L325-L328`）
- **边界/异常**：类型列表接口返回 res.errno !== 0 → this.loading 复位后 $message.warning(res.errmsg) 并提前返回，this.list 保持原值（首屏为空数组）。（`src/views/guest/practitioner/practitionerType.vue#L290-L296`）
- **边界/异常**：独立路由形态（onlyRegistration 为真）下编辑类型 → 「开启登记 / 开启年审」开关被 :disabled="registrationLocked" 锁死并显示「（必须开启，不可关闭）」，提交时 registrationEnable 强制写 true，不取开关当前值；该形态也不调用 practitionerTypeInfo，直接用行数据回填。（`src/views/guest/practitioner/practitionerType.vue#L66-L72`, `src/views/guest/practitioner/practitionerType.vue#L249-L251`, `src/views/guest/practitioner/practitionerType.vue#L398-L401`）
- **边界/异常**：当前管理员是分会管理员（Number(branchIdMixin) > 0） → 「管理机构」下拉 :disabled="isBranchAdmin" 禁用，「总会」选项 v-if="!isBranchAdmin" 不渲染，可选分支仅剩自身分会（manageBranchSelectOptions 过滤）。（`src/views/guest/practitioner/practitionerType.vue#L89-L96`, `src/views/guest/practitioner/practitionerType.vue#L240-L258`, `src/common/mixin.js#L25`）
- **边界/异常**：管理机构 id 在 branchOptions 中查不到，或 manageBranchId 为空 → getManageBranchName 在 branchId 为空时返回「总会」，查不到匹配项时返回「分支机构」（页面显示永不空白）。（`src/views/guest/practitioner/practitionerType.vue#L486-L490`）
- **边界/异常**：证书模板 / 分支选项已加载过再次打开弹窗 → getCertTemplateList 中 if (this.certTemplateList.length) return、getBranchOptions 中 if (this.branchOptions.length) return 直接复用缓存，不重复发请求。（`src/views/guest/practitioner/practitionerType.vue#L300-L302`, `src/views/guest/practitioner/practitionerType.vue#L309-L310`）
- **边界/异常**：作为「字段管理」页内嵌子区块（embedded 为真） → 「返回」按钮 v-if="!embedded" 不渲染（该场景下路由回退无意义），其余行为与独立页一致。（`src/views/guest/practitioner/practitionerType.vue#L7-L8`, `src/views/guest/practitioner/practitionerType.vue#L148-L156`）
- **边界/异常**：任一接口技术层失败（网络中断 / HTTP 非 200：http.get / http.json / http.post 均会 reject） → 页面 async 事件方法（init、getTypeList、getCertTemplateList、getBranchOptions、add、update、submitPraType、del 的 then 链）都没有 try/catch 兜底：rejection 从 created 或 @click 处理函数冒出后无人接住（未捕获 rejection），页面自身不提示；getTypeList 已在 await 前置 this.loading = true，reject 后没有 finally 复位，表格会停在 loading 态；技术层错误由全局 Axios 响应拦截器统一弹出「后台不能连接，请检查网络或联系协会易系统管理员」。（`src/views/guest/practitioner/practitionerType.vue#L262-L297`, `src/views/guest/practitioner/practitionerType.vue#L380-L421`, `src/views/guest/practitioner/practitionerType.vue#L423-L441`, `src/plugins/axios.js#L177-L196`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：三个共享组件的能力边界未在本页切片展开：field-hidden-set（内部 1 个接口 selectedFields）、practitioner-directory-setting-dialog（内部 3 个接口 selectedFields / markCover 等）、search-rule-vis（本页 apiCallCount 为 0）；本页只覆盖其调用入口 showModal / open / openSearchSetting 与传参结构。（`src/views/guest/practitioner/practitionerType.vue#L110-L112`, `src/views/guest/practitioner/practitionerType.vue#L443-L484`）
- **[runtime_dependent]**（`refId=None`）：本组件形态完全由 props 决定：subjectType（1 人员类型 / 2 机构类型）切换列名与证书类型取值，onlyRegistration 决定走 practitionerTypeList 还是 actorTypeList 并锁死开关，showPractitionerConfig 决定证书/管理机构/评价区块与「从业字段」按钮，showBasicFields 决定名称与开关区块；独立路由 /guest/practitionerType 使用全部默认值，内嵌场景的实际可见内容取决于父级传参。（`src/views/guest/practitioner/practitionerType.vue#L143-L194`, `src/views/guest/practitioner/practitionerType.vue#L284-L289`）
