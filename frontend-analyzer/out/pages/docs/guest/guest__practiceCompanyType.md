# `/guest/practiceCompanyType` — 用户管理 > 从业机构类型

- **`pageId`**：`guest__practiceCompanyType` · **菜单域**：`guest` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/guest/practiceCompany/practiceCompanyType.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L1765-L1772`

## 一、页面概览

「从业机构类型」页（/guest/practiceCompanyType）位于「用户管理 → 从业机构类型」，是薄壳容器页：本页模板只有一行 <practitioner-type :subject-type="2">，自身 created()/methods 为空实现，0 个自有接口调用。左侧菜单显隐按后端 res.path 动态重算，但不限制已登录用户 URL 直达，也无 meta.adminPerm 限制。机构类型的增删改、证书模板与管理机构配置、查询字段设置、名片名录设置、跳转字段管理页等能力全部由共享组件 practitioner-type 承担（7 个接口调用），组件在 created 中并发拉取「机构类型列表」与「分支机构列表」。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「用户管理 → 从业机构类型」进入 /guest/practiceCompanyType；也可由「从业机构」列表页「更多功能 → 机构类型」跳转（/guest/practiceCompanyList 的 practitioner-list 内 practitionerType()），或从「从业机构详情」页资质证书未配置时的「去设置」入口跳转；已登录用户也可直接在地址栏输入 URL 打开。
- **URL 参数**：本页自身不读取任何 query/params（route.queryParamsRead 为空）；子组件 practitioner-type 只通过 props 接收 subjectType=2（本页传入），不消费路由参数

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/guest/practiceCompanyType`） · 静态隐藏：`False`
- 静态路由只声明 meta.title = '从业机构类型'，既没有 meta.hidden 也没有 meta.adminPerm（src/router/index.js#L1765-L1772）
- 左侧导航显隐由 permission.js 第 42–44 行按后端返回的 res.path 重算 child.meta.hidden：后端菜单数据返回该路径时显示，未返回时隐藏；该计算只影响左侧导航渲染，不影响路由注册

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 permission.js 第 135 行 whiteList（['/printf','/certAutoForNode','/member-view-iframe','/audit-user-iframe','/subFormList']）内，进入前由 router.beforeEach 校验登录态；未登录会被第 160–168 行重定向至 /login
- 登录后动态路由一次性 addRoutes 全量注册，beforeEach 第 170–178 行只按登录态与 meta.adminPerm 拦截；本路由未配置 meta.adminPerm、physicalRoutePruningGates 为空，因此已登录用户可直接通过 URL 打开

### 2.3 页内控件门控（`uiElementGuards`）
- 本页模板没有任何 v-if / v-show / :disabled 页内守卫，全部 UI 条件位于子组件 practitioner-type 内
- 子组件内：「返回」按钮 v-if="!embedded"（本页未传 embedded，故渲染）；「从业资质证书」「管理机构」两列与「从业字段」按钮受 v-if="showPractitionerConfig"（默认 true）控制；「查询规则设置」项 v-if="subjectType === 1" 在机构模式不渲染，「查询字段设置」项无显隐条件
- 「从业字段」按钮另带 v-permission="3" 指令：getCurrentAdminLevel() < 3 时该按钮在 inserted 阶段被从 DOM 移除（不是置灰）
- 编辑弹窗内「开启年审」开关 :disabled="registrationLocked"（= showBasicFields && onlyRegistration，两个默认值均为 true，故固定置灰为开启）并显示「（必须开启，不可关闭）」提示；「管理机构」下拉 :disabled="isBranchAdmin"，且 isBranchAdmin 为真时「总会」选项 v-if="!isBranchAdmin" 不渲染

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[created]** 条件：无条件（子组件 practitioner-type 的 created 立即调用 this.init()） → 本页 created() 为空函数体，模板只渲染 <practitioner-type :subject-type="2">；该组件 created 调用 init()，执行 await Promise.all([this.getTypeList(), this.getBranchOptions()])——两个请求之间无相互 await，按源码同步发起、并发完成。getTypeList 因 onlyRegistration（默认 true）走 practitionerTypeList（GET /admin/practitionerType/typeList，入参 shId、subjectType=2）；getBranchOptions 先看 Vuex getter branchListMixin 是否已有数据，为空时 await fetchBranchOptions() 调 getBranchList（GET /admin/chamber_branch/listWithOutSettledChamber，入参 shId、page=1、size=1000），结果过滤掉 branchType === 3 的分支。；结果：机构类型列表 list 渲染为表格（序号、机构类型名称、从业资质证书、管理机构与操作列），branchOptions 供「管理机构」下拉与列表「管理机构」列的名称映射（manageBranchId 为空显示「总会」，有值但查不到显示「分支机构」）；类型列表 errno !== 0 时只 $message.warning、list 保持原值（首屏首次加载失败时才是空表），分支机构列表 errno !== 0 时只 $message.warning、branchOptions 被置空，类型表格照常渲染。 （证据：`src/views/guest/practiceCompany/practiceCompanyType.vue#L1-L5`, `src/views/guest/practiceCompany/practiceCompanyType.vue#L21-L25`, `src/views/guest/practitioner/practitionerType.vue#L224-L226`, `src/views/guest/practitioner/practitionerType.vue#L262-L267`, `src/views/guest/practitioner/practitionerType.vue#L277-L297`, `src/views/guest/practitioner/practitionerType.vue#L309-L323`）

## 四、用户核心交互流

### 新增从业机构类型并按域分两次提交（`flow_add_type`）
- **触发入口**：`顶部「添加」按钮` / `@click="add"`（`src/views/guest/practitioner/practitionerType.vue#L6`）
- **前置条件**：无前置勾选；弹窗打开时会另拉证书模板（首次）并复用已加载的分支机构选项（branchOptions 为空时会再请求一次）
  1. 条件：无条件 → add() 先 await getCertTemplateList()：因 certTemplateList 为空，按 certType = subjectType === 2 ? 1 : 2（本页为 1）请求 certList（GET /admin/cert/certList）；再 await getBranchOptions()（branchOptions 已有值则直接返回）；随后重置 form（id 为空、registrationEnable = registrationLocked = true、manageBranchId = isBranchAdmin ? 当前分支 : 0）并置 praTypeVis = true 打开弹窗。 → 结果：弹出「机构类型」编辑弹窗，证书下拉有候选值，名称输入框为空。 （`src/views/guest/practitioner/practitionerType.vue#L325-L339`, `src/views/guest/practitioner/practitionerType.vue#L300-L307`, `src/views/guest/practitioner/practitionerType.vue#L46-L108`）
  2. 条件：仅在弹窗内点「确 定」时 → submitPraType() 先校验 typeName（为空则 $message.warning('请输入类型名称') 并中断）；① 类型自身提交：form.id 为空时走 practitionersCreateType，否则走 practitionersUpdateType，以 JSON 体提交 {id, shId, subjectType: 2, typeName}；(2) 新建时取后端返回的新类型 id；② 从业配置提交：savePractitionerTypeConfig（POST /admin/practitionerType/saveConfig），机构模式下提交 id、shId、registrationEnable（registrationLocked 为真时固定 true）、certId、manageBranchId，因 subjectType !== 1 不提交 evaluationEnable。 → 结果：两次写入均成功时 $message.success，重新调用 getTypeList() 刷新列表、关闭弹窗并 $emit('changed') 通知外层平铺类型 tab 重拉；第一步类型写入失败则直接中断（不会再提交配置）。 （`src/views/guest/practitioner/practitionerType.vue#L380-L421`）

### 编辑从业机构类型（证书 / 管理机构 / 年审开关）（`flow_edit_type`）
- **触发入口**：`表格行内「编辑」` / `@click.stop="update(row)"`（`src/views/guest/practitioner/practitionerType.vue#L24`）
- **前置条件**：无额外显隐条件，所有行都可编辑
  1. 条件：无条件 → update(row) 先 await getCertTemplateList() 与 await getBranchOptions()（两者缓存非空时二次打开不再发包）；因本页 onlyRegistration 为默认 true，跳过 practitionerTypeInfo 额外读取，直接用行数据回填 form：typeName、certId、manageBranchId（缺省 0）、registrationEnable（锁死入口固定 true）、evaluationEnable，随后打开弹窗。 → 结果：弹窗标题为「机构类型」，字段按所选行回填；「开启年审」开关置灰固定为开启。 （`src/views/guest/practitioner/practitionerType.vue#L348-L369`, `src/views/guest/practitioner/practitionerType.vue#L233-L251`）

### 删除从业机构类型（`flow_delete_type`）
- **触发入口**：`表格行内「删除」` / `@click.stop="del(row)"`（`src/views/guest/practitioner/practitionerType.vue#L28`）
- **前置条件**：必须先在 $confirm 中确认（提示文案明确「删除后关联数据会丢失且不可恢复」）
  1. 条件：仅在 $confirm 被确认（then 分支）时 → del(row) 弹出 $confirm('您确定要删除吗？删除后关联数据会丢失且不可恢复，请谨慎操作！')，确认后 POST /admin/actorType/deleteType（typeId、shId）；成功则 getTypeList() 刷新并 $emit('changed')。 → 结果：该类型从列表移除，外层平铺类型 tab 同步重拉；取消确认时 then 分支不执行，不发请求。 （`src/views/guest/practitioner/practitionerType.vue#L423-L441`）

### 打开对外查询字段设置抽屉（`flow_query_field_setting`）
- **触发入口**：`行内「查询设置」下拉中的「查询字段设置」` / `@click.native="externalQuerySetting(row)"`（`src/views/guest/practitioner/practitionerType.vue#L29-L37`）
- **前置条件**：「查询规则设置」项受 v-if="subjectType === 1" 控制，机构模式下只渲染「查询字段设置」一项
  1. 条件：无条件 → externalQuerySetting(row) 组装 params = [{title: '从业字段', formId: row.formId}]；因 subjectType === 2，把该唯一项 title 置空（机构侧只处理从业字段表单，不追加登记字段），再调用 this.$refs.fieldHiddenSet.showModal(params) 打开共享组件 field-hidden-set（hidden-list、diglog-title="从业对外查询字段设置"）。 → 结果：打开「从业对外查询字段设置」抽屉，内部字段显隐保存逻辑由该共享组件承担。 （`src/views/guest/practitioner/practitionerType.vue#L443-L452`, `src/views/guest/practitioner/practitionerType.vue#L110`）

### 打开名片名录设置弹窗（`flow_directory_setting`）
- **触发入口**：`行内「名片名录设置」` / `@click.stop="directorySetting(row)"`（`src/views/guest/practitioner/practitionerType.vue#L38`）
- **前置条件**：无额外显隐条件
  1. 条件：无条件 → directorySetting(row) 调用 this.$refs.directoryDialog.open(row, this.subjectType)，把该类型行与 subjectType=2 传入本地子组件 PractitionerDirectorySettingDialog（含名片详情设置与名录列表字段设置）。 → 结果：打开名片名录设置弹窗，具体保存动作由该弹窗组件内部接口完成。 （`src/views/guest/practitioner/practitionerType.vue#L481-L484`, `src/views/guest/practitioner/practitionerType.vue#L112`）

### 跳转字段管理页配置该机构的从业字段（`flow_go_field_integration`）
- **触发入口**：`行内「从业字段」` / `@click.stop="goSetForm(row)"`（`src/views/guest/practitioner/practitionerType.vue#L27`）
- **前置条件**：按钮受 v-if="showPractitionerConfig"（默认 true）控制；按钮带 v-permission="3"：只有 getCurrentAdminLevel() >= 3 的管理员能看到，级别不足时该按钮在指令 inserted 阶段被移除 DOM
  1. 条件：仅在当前管理员级别 >= 3 时按钮存在并可点击 → goSetForm(row) 执行 router.push('/form/fieldIntegration')，query 带 tab='practiceCompany'（因 subjectType !== 1）、id=row.id、typeName、formId、registrationFormId、practitionerType=2，直接定位到该类型的机构字段 tab。 → 结果：离开本页进入「字段管理」页，并按 query 定位到该类型的机构字段配置 tab。 （`src/views/guest/practitioner/practitionerType.vue#L455-L470`, `src/common/vueUtils.js#L62-L84`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`顶部「返回」按钮` / `@click="returnBack"`（`src/views/guest/practitioner/practitionerType.vue#L8`）
- **前置条件**：按钮受 v-if="!embedded" 控制，本页未传 embedded（默认 false），故渲染可见
  1. 条件：无条件 → returnBack()（来自全局混入 src/common/mixin.js）先 $closeTagView() 关闭当前页签，再 $router.go(-1) 回退到上一页。 → 结果：关闭当前标签页并回退到进入本页之前的路由（如「从业机构」列表页）。 （`src/views/guest/practitioner/practitionerType.vue#L8`, `src/common/mixin.js#L422-L426`）


## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__views__guest__practitioner__practitionerType`（`src/views/guest/practitioner/practitionerType.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__views__guest__practitioner__practitionerType`：本页唯一主体是共享组件 practitioner-type（tagName practitioner-type），以 :subject-type="2" 挂载；机构类型的查询、新增、编辑、删除、证书模板与管理机构配置、对外查询字段设置、名录设置与字段管理跳转全部在其内部实现，共 7 个后端接口调用。（`src/views/guest/practiceCompany/practiceCompanyType.vue#L1-L5`, `src/views/guest/practiceCompany/practiceCompanyType.vue#L12-L14`）
- **[other]** `全局指令 v-permission`：「从业字段」按钮使用 v-permission="3"：getAdminPerm(3) = getCurrentAdminLevel() >= 3，权限不足时 inserted 钩子把该元素从父节点移除（隐藏 DOM，非置灰）。（`src/common/vueUtils.js#L56`, `src/common/vueUtils.js#L65-L84`）

- **边界/异常**：getTypeList 请求返回 res.errno !== 0 → 先置 loading = false 再 $message.warning(res.errmsg)，list 不更新（首屏首次加载失败时才是空白，后续刷新失败保留旧数据）。（`src/views/guest/practitioner/practitionerType.vue#L290-L296`）
- **边界/异常**：getBranchOptions 时 Vuex getter branchListMixin 已有数据 → 跳过 getBranchList 请求，直接用 Vuex 的分支列表并过滤掉 branchType === 3 的分支；getBranchList 报错时只 warning。（`src/views/guest/practitioner/practitionerType.vue#L309-L323`, `src/common/mixin.js#L286-L290`）
- **边界/异常**：提交时类型名称 typeName 为空 → $message.warning('请输入类型名称') 并 return，两次写入（actorType + practitionerType/saveConfig）都不发起。（`src/views/guest/practitioner/practitionerType.vue#L380-L382`）
- **边界/异常**：第一步 actorType 写入（createType/updateType）返回 errno !== 0 → warning 提示并直接 return，不会继续提交 saveConfig —— 不存在「类型失败仍写配置」的部分成功路径。（`src/views/guest/practitioner/practitionerType.vue#L391-L395`）
- **边界/异常**：第二步 saveConfig 返回 errno !== 0 → $message.warning(res.errmsg) 且不刷新列表、不关闭弹窗（此时类型名称可能已写入成功，可重试补齐配置）。（`src/views/guest/practitioner/practitionerType.vue#L413-L420`）
- **边界/异常**：当前管理员为分支机构管理员（isBranchAdmin = Number(branchIdMixin) > 0 为真） → 「管理机构」下拉被禁用，且「总会」选项不渲染，机构类型的管理机构只能是其所属分支；编辑时 manageBranchId 缺省为 0（留空显示为「总会」）。（`src/views/guest/practitioner/practitionerType.vue#L240-L258`, `src/views/guest/practitioner/practitionerType.vue#L89-L97`）
- **边界/异常**：「删除」二次确认点取消，或删除请求请求层 reject → del 只用 $confirm(...).then(...) 且内层 practitionerDeleteType(...).then(...) 都没有 catch：取消（$confirm reject 'cancel'）或请求层异常都成为未捕获 rejection；取消不发 deleteType、不改列表；errno !== 0 时由内层 then 的 $message.warning 处理，同样不刷新列表、不 $emit('changed')。（`src/views/guest/practitioner/practitionerType.vue#L423-L441`）
- **边界/异常**：getTypeList / getBranchList 请求层 reject（网络/HTTP 异常，而非业务 errno !== 0） → getTypeList 的 await 直接抛出，this.loading 停在 true（无 try/catch 复位）；created 中 init() 的 Promise.all 同样没有 catch，整体成为未捕获 rejection，全局响应拦截器会弹出「后台不能连接，请检查网络或联系协会易系统管理员」。（`src/views/guest/practitioner/practitionerType.vue#L262-L267`, `src/views/guest/practitioner/practitionerType.vue#L277-L297`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：submitPraType 的类型写入或配置写入请求层 reject（网络/HTTP 异常） → 两处 await（typeApi / savePractitionerTypeConfig）一旦 reject，async 方法直接以未捕获 rejection 结束：既不弹「成功/失败」提示，也不关闭弹窗、不刷新列表、不 $emit('changed')。（`src/views/guest/practitioner/practitionerType.vue#L380-L421`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：本页 0 个自有接口调用，7 个接口（practitionerTypeList、getBranchList、certList、practitionersCreateType / practitionersUpdateType、savePractitionerTypeConfig、practitionerDeleteType）全部由共享组件 practitioner-type 发起；其内部表格、弹窗与 field-hidden-set / PractitionerDirectorySettingDialog 两个子组件的具体实现未在本页入口切片展开。（`src/views/guest/practiceCompany/practiceCompanyType.vue#L1-L5`）
- **[runtime_dependent]**（`refId=None`）：getBranchOptions 是否真正发起 getBranchList 取决于运行期 Vuex getter branchListMixin 是否已有数据（全局混入 mapGetters 提供），切片无法静态判定单次进入时的取值。（`src/views/guest/practitioner/practitionerType.vue#L311`, `src/common/mixin.js#L286-L290`）
