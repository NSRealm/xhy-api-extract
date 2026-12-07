# `/process/applyCenter` — 流程管理 > 申请中心

- **`pageId`**：`process__applyCenter` · **菜单域**：`process` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/process/applyCenter/applyCenter.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3875-L3882`

## 一、页面概览

「申请中心」页（/process/applyCenter）位于「流程管理 -> 申请中心」，管理协会对外/对内的线上申请入口模板：列表展示图标、模板名称、流程类型、关联业务、申请权限、分支机构与启用状态，支持新建/编辑模板、启用停用、删除、拖拽排序与分页。左侧菜单显隐由后端 res.path 决定，进入必须通过登录态校验，但不按菜单路径拦截 URL 直达，本路由也无 meta.adminPerm 限制。首屏 created 先 await 模板下拉 GET /admin/process/template/list，再 await 列表 GET /admin/apply/template/list；列表中的从业人员类行会再触发 GET /admin/practitionerType/typeList 补全关联业务名称。写操作共有三类：saveApplyTemplate 保存、updateApplyTemplateOnline 启停、delApplyTemplate 删除，另有拖拽排序 POST /admin/apply/template/move；弹窗内的图标能力由共享组件 icon-selector、cropper-pic 与 COS 上传共同承担，顶部「OA管理」跳转 process__applyTodo。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「流程管理 -> 申请中心」进入 /process/applyCenter；本页不读取任何 query/params，已登录管理员可直接以 URL 访问。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/process/applyCenter`） · 静态隐藏：`False`
- 静态路由表（src/router/index.js 第 3875–3882 行）只声明 path/name/component 与 meta.title，未写 hidden 也未配置 meta.adminPerm；运行时由 permission.js 第 42–44 行 getAddRoute 按后端返回的 res.path 重算 child.meta.hidden——后端菜单下发 /process/applyCenter 时左侧导航显示，未下发时隐藏
- permission.js 第 45–49 行随后决定一级菜单「流程管理」自身的 hidden；该结果只影响左侧导航渲染，不改变 router.addRoutes 注册的路由集合

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 第 135 行 whiteList 名单（['/printf','/certAutoForNode','/member-view-iframe','/audit-user-iframe','/subFormList']）内且 requiresLogin 为 true：getShId() / getAdminId() / getAuthorization() 任一为空时，beforeEach 第 160–168 行 next({path:'/login'}) 并带上 hiddenXhy 对应的 type 查询参数
- 登录后 loadChamberRoutes 第 117 行 router.addRoutes(addRouter) 全量注册动态路由；beforeEach 第 170–178 行只依据登录态与 to.matched[].meta.adminPerm 判定（本路由未配置 adminPerm，不会命中第 173–176 行非超管重定向 /dashboard/home），后端菜单路径不参与 URL 直达的准入判定

### 2.3 页内控件门控（`uiElementGuards`）
- 「关联业务」列 v-if="showBizRefColumn"，计算属性为 this.list.some(row => BIZ_REF_PROCESS_TYPES.includes(row.processType))，BIZ_REF_PROCESS_TYPES = [1, 2, 4, 11, 12, 13]；整页数据都不含这些流程类型时该列不渲染
- 「分支机构」列 v-if="showApplyBranchColumn"，计算属性为 this.list.some(row => row.applyRole === 2)；单元格内仅在 row.applyRole === 2 时显示 applyBranchLabel(row.applyBranch)，否则显示「—」
- 弹窗「关联业务」表单项 v-if="currentBizRefConfig"（= BIZ_REF_CONFIG[this.form.processType] || null），:label 用配置的 labelName，:class="{ required: currentBizRefConfig.required }"；下拉仅当 currentBizRefConfig.mode === 'search'（只有 processType 1 项目申报）时开启 :remote="true" 与 :remote-method="requestBizRefRemote"，其余为本地下拉并靠 @visible-change="onBizRefSelectVisible" 首次拉取
- 弹窗「审核流程」表单项 v-if="showProcessTemplateField"，即 PROCESS_TEMPLATE_BINDING_TYPES.includes(Number(this.form.processType))（[11, 12, 13, 15, 16]）时显示，且该表单项固定带 required 类
- 弹窗「分支机构」表单项 v-if="form.applyRole === 2"；「指定机构」表单项 v-if="form.applyRole === 2 && form.applyBranchMode === APPLY_BRANCH_SPECIFY"（常量为字符串 'specify'），并带 required 类
- 流程类型下拉选项按申请权限裁剪：filteredProcessTypeList = APPLY_ROLE_PROCESS_TYPES[this.form.applyRole]（2 -> [2,1,16]、1 -> [0,1,2,3,5,10,11,12,13,15]、0 -> [0,1,2,5,11,12,13]）过滤 PROCESS_TYPE_LIST，applyRole 未命中映射时返回完整列表
- 弹窗标题 :title="form.id ? '编辑模板' : '新建模板'"；「图标」项在 form.iconImg 非空时渲染 el-image（:preview-src-list="[form.iconImg]"）否则显示「暂无」；上传控件 :accept="acceptImgMixin"（'image/gif,image/jpeg,image/png,image/jpg,image/bmp'）、:before-upload="beforeUploadMixin"、:http-request="httpRequestCos"、:show-file-list="false"
- 「是否启用」在弹窗内为普通 el-switch v-model="form.online"；表格内为 el-switch :active-value="true" :inactive-value="false" @change="openOnline($event, scope.row)"，改动即触发二次确认

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：11 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 12 个 API 调用点匹配 11 条后端路由契约：xhy-api 侧 10 个调用点（其中 /admin/practitionerType/typeList 被 ensurePractitionerTypeNameMap 与 loadBizRefOptions 两个调用点复用，对应 9 条路由）、xhy-declare-service 侧 2 个调用点（GET /admin/declaration/getDeclareByTitle、GET /admin/declaration/list）；全部处于 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 的 Bearer Token 校验链路内；全局 Axios 封装自动注入 shId / branchId，并附加 MD5 签名（sign / signTimeStamp）与 X-CONSOLE-VERSION 请求头。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件 → pageStateMixin 的 created 先于组件 created 执行：以 this.$route.fullPath 为 key 读取 Vuex pageCommonState 中本页上次离开时缓存的对象，for...in 遍历后用 this.hasOwnProperty(key) 过滤并回填同名实例属性（page / limit / filterApplyRole 在此恢复）。；结果：回访本页时恢复上次的页码、每页条数与申请权限筛选值；首次进入时 pageCommonState 无该 key，循环不执行，保持 data 初值 page=1、limit=10、filterApplyRole=null。 （证据：`src/common/pageStateMixin.js#L10-L20`, `src/views/process/applyCenter/applyCenter.vue#L323`）
2. **[created]** 条件：无条件（async created 的第一个 await） → 声明 this.needSetDataKeyMixin = ['page','limit','filterApplyRole'] 后执行 await this.loadProcessTemplateList()，以 {shId: this.$getShId(), page: 1, limit: 0} 请求 GET /admin/process/template/list 拉取「审核流程」下拉的候选模板（limit: 0 表示不限条数）。（覆盖 `callId`: process__applyCenter__c001__templateList）；结果：res.errno !== 0 时直接 return，下拉为空；errno === 0 时 this.processTemplateList = res?.data?.list || []，供弹窗「审核流程」下拉在流程类型属于 [11,12,13,15,16] 时使用。该请求是串行首步——后续列表请求要等它 resolve 后才发起。 （证据：`src/views/process/applyCenter/applyCenter.vue#L402-L416`）
3. **[mounted]** 条件：无条件（mounted 在 created 的首个 await 之后触发） → mounted 里 this.$nextTick(() => this.initTableSortable())：先销毁旧的 Sortable 实例，再调用 initDraggableUtil({context: this, tableRef: this.$refs.Table, listName: 'list', apiMethod: updateApplyTemplateSort, getId: item => item.id, idParamKey: 'id', callback: this.getList}) 把表格 tbody 绑定为可拖拽容器（拖拽手柄选择器 '.draggedSvg'，animation: 100）。；结果：首列渲染的 DraggedSvg 图标成为拖拽手柄；本步骤只建立拖拽能力，不发包。beforeDestroy 中若 this.sortableInstance 存在则 destroy 并置 null，避免实例泄漏。 （证据：`src/views/process/applyCenter/applyCenter.vue#L363-L371`, `src/views/process/applyCenter/applyCenter.vue#L615-L629`, `src/views/process/applyCenter/applyCenter.vue#L22-L24`）
4. **[created]** 条件：无条件（等 order 2 的 await 完成后串行发起） → await this.getList()：先置 loading=true，以 {shId: this.$getShId(), page: this.page, limit: this.limit} 请求 GET /admin/apply/template/list，仅在 this.filterApplyRole != null && this.filterApplyRole !== '' 时追加 applyRole 查询参数。（覆盖 `callId`: process__applyCenter__c009__getApplyTemplateList）；结果：请求返回后先复位 loading=false；res.errno !== 0 时 $message.warning(res.errmsg) 并中止；否则 this.total = data.count || 0、list = data.list || []，再 await fillPractitionerBizRefName(list) 补全关联业务名称，最后赋值 this.list 并在 $nextTick 里重建 Sortable 绑定。 （证据：`src/views/process/applyCenter/applyCenter.vue#L405`, `src/views/process/applyCenter/applyCenter.vue#L595-L614`）
5. **[created]** 条件：仅在 order 4 的列表里存在 processType ∈ [11, 12, 13] 的行（fillPractitionerBizRefName 首行 filter 结果非空），且其中至少一行 bizRefId 非空，且 practitionerTypeNameMap 尚未建立时 → getList 内的 await this.fillPractitionerBizRefName(list) 触发 ensurePractitionerTypeNameMap：以 {shId: this.$getShId(), subjectType: 1} 请求 GET /admin/practitionerType/typeList，把返回数组转成 id -> typeName 的映射缓存到 this.practitionerTypeNameMap，再逐行写入 row.bizRefName。（覆盖 `callId`: process__applyCenter__c002__practitionerTypeList）；结果：从业人员注册登记/离职/变更执业机构三类模板的「关联业务」列显示从业类型名称；无从业类行或全部行的 bizRefId 均为空时不发该请求（后者直接把 bizRefName 置 ''），映射已存在时 ensurePractitionerTypeNameMap 首行即 return 复用缓存。 （证据：`src/views/process/applyCenter/applyCenter.vue#L417-L442`, `src/views/process/applyCenter/applyCenter.vue#L611`）

## 四、用户核心交互流

### 按申请权限筛选模板列表（`flow_filter_apply_role`）
- **触发入口**：`顶部「申请权限」下拉（用户 / 会员 / 管理员，clearable）` / `@change="onFilterApplyRoleChange"`（`src/views/process/applyCenter/applyCenter.vue#L8-L15`）
- **前置条件**：选项来自 applyRoleList：[{id:0,name:'用户'},{id:1,name:'会员'},{id:2,name:'管理员'}]；该下拉无可见性守卫，始终渲染；clearable 清空时 el-select（单选）emit ''，filterApplyRole 由 null 变成空字符串，getList 对 null 与 '' 都不下发 applyRole 参数
  1. 条件：无条件 → onFilterApplyRoleChange 先把 this.page 重置为 1，再调用 this.getList()；getList 仅在 this.filterApplyRole != null && this.filterApplyRole !== '' 时才把 applyRole 放进请求参数。（`callId`: process__applyCenter__c009__getApplyTemplateList） → 结果：列表按所选申请权限过滤刷新，「数量：{{ total }}」同步更新；filterApplyRole 同时被登记进 needSetDataKeyMixin，离开页面时会写入 Vuex 缓存。 （`src/views/process/applyCenter/applyCenter.vue#L591-L604`, `src/views/process/applyCenter/applyCenter.vue#L403`）

### 新建申请模板（打开弹窗并初始化表单）（`flow_open_new_template`）
- **触发入口**：`顶部「新建申请」按钮` / `@click="openDialog()"`（`src/views/process/applyCenter/applyCenter.vue#L16`）
- **前置条件**：无可见性守卫，任何管理员可见；openDialog 不传 row 时进入新建分支
  1. 条件：无条件 → openDialog(row=undefined) 组装默认表单：defaultApplyRole = (this.filterApplyRole != null && this.filterApplyRole !== '') ? this.filterApplyRole : 2，allowedTypes = APPLY_ROLE_PROCESS_TYPES[defaultApplyRole] || []，form 取 {id: null, title: '', iconImg: '', applyRole: defaultApplyRole, processType: allowedTypes[0] ?? null, bizRefId: null, processTemplateId: null, applyBranchMode: 0, specifiedBranchId: null, online: true}，并清空 this.bizRefSelectList。 → 结果：默认 applyRole 为 2（管理员）时 processType 取 APPLY_ROLE_PROCESS_TYPES[2][0] = 2（OA流程），弹窗标题显示「新建模板」。 （`src/views/process/applyCenter/applyCenter.vue#L639-L673`）
  2. 条件：仅在 this.needBizRef(this.form.processType) 为真（BIZ_REF_PROCESS_TYPES = [1,2,4,11,12,13] 含当前流程类型）时 → await this.loadBizRefOptions(this.form.processType)：按流程类型分支拉取「关联业务」候选（各分支见 flow_load_biz_ref_options），随后若 form.bizRefId 非空但不在候选里且存在该行的 bizRefName，则临时 unshift 一个回显项。 → 结果：「关联业务」下拉的候选列表就绪；新建时 bizRefId 为 null，不做回显补偿。 （`src/views/process/applyCenter/applyCenter.vue#L674-L689`）
  3. 条件：仅在 this.form.applyRole === 2 && this.form.applyBranchMode === APPLY_BRANCH_SPECIFY 时；否则走 else 置 this.specifyBranchOptions = [] → await this.loadSpecifyBranchOptions('') 拉取分支机构候选（见 flow_specify_branch），再 ensureSpecifiedBranchOption(this.form.specifiedBranchId) 补齐当前值选项。（`callId`: process__applyCenter__c003__getBranchList） → 结果：「指定机构」下拉提前就绪；新建默认 applyBranchMode = 0（总会）故通常不发该请求。 （`src/views/process/applyCenter/applyCenter.vue#L690-L695`, `src/views/process/applyCenter/applyCenter.vue#L518-L528`）
  4. 条件：无条件（前述 await 全部完成后） → 置 this.dialogVis = true 打开 el-dialog（:close-on-click-modal="false"，width 560px，center）。 → 结果：弹窗渲染出申请权限、流程类型、模板名称、图标、关联业务（按需）、审核流程（按需）、分支机构（applyRole === 2 时）、是否启用等表单项。 （`src/views/process/applyCenter/applyCenter.vue#L78-L84`, `src/views/process/applyCenter/applyCenter.vue#L696`）

### 编辑已有申请模板（`flow_edit_template`）
- **触发入口**：`列表操作列「编辑」` / `@click.stop="openDialog(scope.row)"`（`src/views/process/applyCenter/applyCenter.vue#L61`）
- **前置条件**：row 带 id 时进入编辑分支（if (row && row.id)）；编辑分支会按行数据重建 form，并调用 parseApplyBranchToForm(row.applyBranch) 把库字段 apply_branch 还原成 {applyBranchMode, specifiedBranchId}
  1. 条件：无条件 → openDialog(row) 用行数据回填 form：{id, title, iconImg: row.iconImg || '', processType, bizRefId: row.bizRefId != null ? normalizeBizRefValue(row.bizRefId) : null, processTemplateId: row.processTemplateId != null ? Number(row.processTemplateId) : null, applyRole, applyBranchMode, specifiedBranchId, online: row.online !== false}，并清空 bizRefSelectList。 → 结果：弹窗标题变为「编辑模板」；applyBranch 为 -1/0/-2 时映射为预设模式，正整数时映射为 'specify' 模式并把该值放入 specifiedBranchId。 （`src/views/process/applyCenter/applyCenter.vue#L641-L654`, `src/views/process/applyCenter/applyCenter.vue#L474-L483`）
  2. 条件：仅在 needBizRef(form.processType) 为真时 → await loadBizRefOptions(form.processType) 预载关联业务候选；若 form.bizRefId 不在候选中但 row.bizRefName 存在，则 unshift 一个 {[cfg.key]: bizRefId, [cfg.optionLabel]: row.bizRefName} 的临时选项保证回显。 → 结果：「关联业务」下拉能显示当前模板已绑定的业务主体，避免因候选分页缺失而显示空白。 （`src/views/process/applyCenter/applyCenter.vue#L674-L689`）
  3. 条件：仅在 form.applyRole === 2 && form.applyBranchMode === APPLY_BRANCH_SPECIFY 时 → await loadSpecifyBranchOptions('') 后 ensureSpecifiedBranchOption(form.specifiedBranchId)：候选里已存在则跳过，否则用 getBranchNameById 取到名称后 unshift 进 specifyBranchOptions 并写入 branchNameMap。（`callId`: process__applyCenter__c003__getBranchList） → 结果：指定机构下拉回显编辑前绑定的分支机构；另一种情况（非 specify 模式）在 else 分支清空 specifyBranchOptions，不发请求。 （`src/views/process/applyCenter/applyCenter.vue#L690-L695`, `src/views/process/applyCenter/applyCenter.vue#L518-L528`）
  4. 条件：无条件 → 置 dialogVis = true 打开弹窗，后续改动与保存流程同新建。 → 结果：以编辑态表单呈现；点「确 定」走 save() 且因 form.id 非空在请求体中带上 id。 （`src/views/process/applyCenter/applyCenter.vue#L696`, `src/views/process/applyCenter/applyCenter.vue#L773`）

### 按流程类型加载「关联业务」下拉候选（`flow_load_biz_ref_options`）
- **触发入口**：`弹窗「关联业务」下拉（打开下拉或输入远程搜索关键字）` / `@visible-change="onBizRefSelectVisible" / :remote-method="currentBizRefConfig.mode === 'search' ? requestBizRefRemote : undefined"`（`src/views/process/applyCenter/applyCenter.vue#L123-L143`）
- **前置条件**：currentBizRefConfig 非空（BIZ_REF_CONFIG 只覆盖流程类型 1、2、4、11、12、13；其余 0、3、5、6、8、9、10、15、16 没有关联业务配置，弹窗不渲染该表单项）；onBizRefSelectVisible 仅在下拉展开且 bizRefSelectList 为空时发起；requestBizRefRemote 仅对 mode === 'search'（流程类型 1 项目申报）生效；loadBizRefOptions 开头 const cfg = BIZ_REF_CONFIG[processType]，无配置时清空 bizRefSelectList 并直接返回
  1. 条件：仅在 processType === 1（项目申报）且 keyword 非空时 → 以 {shId, title: keyword} 调用 GET /admin/declaration/getDeclareByTitle 按标题远程搜索项目申报记录，errno === 0 时 list = res.data || []。（`callId`: process__applyCenter__c004__getDeclareByTitle） → 结果：下拉只展示标题命中关键字的申报项目；label 取配置的 optionLabel（'title'），value 经 normalizeBizRefValue 数字归一。 （`src/views/process/applyCenter/applyCenter.vue#L537-L544`, `src/views/process/applyCenter/applyCenter.vue#L579-L582`）
  2. 条件：仅在 processType === 1（项目申报）且 keyword 为空时 → 以 {shId, page: 1, size: 50} 调用 GET /admin/declaration/list 拉首页申报列表，errno === 0 时 list = res.data?.list || []。（`callId`: process__applyCenter__c005__getDeclarationList） → 结果：下拉初始展示最近 50 条申报项目，供直接选择；打开下拉（onBizRefSelectVisible）即走本分支。 （`src/views/process/applyCenter/applyCenter.vue#L541-L544`, `src/views/process/applyCenter/applyCenter.vue#L583-L587`）
  3. 条件：仅在 processType === 2（OA流程）时 → 以 {shId, page: 1, limit: 0} 调用 GET /admin/process/form/list 取全部 OA 模板，errno === 0 时 list = res.data?.list || []，并对 keyword 做前端小写包含过滤（item.title）。（`callId`: process__applyCenter__c006__getApprovalList） → 结果：下拉以 OA 模板 title 作为候选；本分支没有远程接口，搜索在前端过滤完成。 （`src/views/process/applyCenter/applyCenter.vue#L545-L553`）
  4. 条件：仅在 processType === 4（证书审核）时 → 以 {shId} 调用 GET /admin/cert/certList，errno === 0 时把返回数组映射为 {id, certName: item.certName || item.name || `证书#${item.id}`}，并对 keyword 做前端小写包含过滤。（`callId`: process__applyCenter__c007__certList） → 结果：下拉展示证书模板名称（certName 兼容 certName / name 两种字段），选择后 bizRefId 记录证书 ID。 （`src/views/process/applyCenter/applyCenter.vue#L554-L566`）
  5. 条件：仅在 PRACTITIONER_PROCESS_TYPES.includes(processType) 为真（流程类型 11 / 12 / 13）时 → 以 {shId, subjectType: 1} 调用 GET /admin/practitionerType/typeList 取从业类型，errno === 0 时 list = res.data || []，并对 keyword 做 typeName 小写包含过滤。（`callId`: process__applyCenter__c008__practitionerTypeList） → 结果：从业人员注册登记/离职/变更执业机构三类模板的下拉展示从业类型；本方法与 ensurePractitionerTypeNameMap 复用同一后端路由，但属于不同调用点（后者用于列表回显名称）。 （`src/views/process/applyCenter/applyCenter.vue#L567-L576`）

### 选择或搜索指定分支机构（`flow_specify_branch`）
- **触发入口**：`「分支机构」下拉（不限制 / 总会 / 所有分支机构 / 指定分支机构）与「指定机构」远程下拉` / `@change="onApplyBranchModeChange" / @visible-change="onSpecifyBranchVisible" / :remote-method="requestSpecifyBranchRemote"`（`src/views/process/applyCenter/applyCenter.vue#L157-L185`）
- **前置条件**：「分支机构」表单项 v-if="form.applyRole === 2"；「指定机构」表单项 v-if="form.applyRole === 2 && form.applyBranchMode === APPLY_BRANCH_SPECIFY"；候选由 loadSpecifyBranchOptions 生成，并过滤掉 branchType === 3 的分支（源码只按该字段过滤，未说明具体机构类型语义）
  1. 条件：仅在切到 APPLY_BRANCH_SPECIFY('specify') 时；切到其他预设值时清空 specifiedBranchId 与 specifyBranchOptions 且不发请求 → onApplyBranchModeChange(mode) 在 specify 分支先清空 specifyBranchOptions，再调用 loadSpecifyBranchOptions('')；后者以 {shId, page: 1, size: 10} 请求 GET /admin/chamber_branch/listWithOutSettledChamber，errno === 0 时过滤 branchType !== 3 并映射为 {value, label}，同时把 id -> branchName 写入 this.branchNameMap。（`callId`: process__applyCenter__c003__getBranchList） → 结果：「指定机构」下拉出现前 10 个可选分支机构；label 缺省时回退为 `分支机构#${id}`。 （`src/views/process/applyCenter/applyCenter.vue#L729-L737`, `src/views/process/applyCenter/applyCenter.vue#L491-L508`）
  2. 条件：仅在「指定机构」下拉展开且 specifyBranchOptions 为空时 → onSpecifyBranchVisible(true) 触发 loadSpecifyBranchOptions('')（与上一步同一方法，keyword 为空串）。（`callId`: process__applyCenter__c003__getBranchList） → 结果：首次展开即拿到候选，避免空下拉；已有候选时不再重复请求。 （`src/views/process/applyCenter/applyCenter.vue#L512-L517`）
  3. 条件：仅在远程搜索输入关键字时 → requestSpecifyBranchRemote(keyword) → loadSpecifyBranchOptions(keyword)：当 (keyword || '').trim() 非空时在参数中附加 branchName 做服务端模糊搜索。（`callId`: process__applyCenter__c003__getBranchList） → 结果：下拉随关键字刷新为匹配的分支机构；每次返回结果都会把 id -> branchName 写入 this.branchNameMap（与是否带 branchName 关键字无关），之后表格「分支机构」列可显示「指定：<名称>」。 （`src/views/process/applyCenter/applyCenter.vue#L497-L510`）

### 保存申请模板（新建或编辑）（`flow_save_template`）
- **触发入口**：`弹窗底部「确 定」` / `@click="save"`（`src/views/process/applyCenter/applyCenter.vue#L190-L193`）
- **前置条件**：「返 回」按钮只把 dialogVis 置 false，不提交；save 按固定顺序做 6 道前置校验，任一不通过即 $message.warning 并中止提交
  1. 条件：无条件（逐项校验，任一失败即 return） → save 依次校验：①!this.form.title || !this.form.title.trim() → 提示「请填写模板名称」；②processType 为 null/undefined → 「请选择流程类型」；③Number(processType) === 15 且无 processTemplateId → 「请选择审核流程模板」；④currentBizRefConfig?.required 且无 bizRefId → `请选择${currentBizRefConfig.labelName}`；⑤PROCESS_TEMPLATE_BINDING_TYPES.includes(Number(processType)) 且无 processTemplateId → 「请选择审核流程模板」；⑥form.applyRole === 2 且 buildApplyBranchForSave() 为 null → 「请选择指定分支机构」。 → 结果：全部通过后继续组装请求体；任一失败则弹窗保持打开并给出对应中文提示。 （`src/views/process/applyCenter/applyCenter.vue#L739-L757`, `src/views/process/applyCenter/applyCenter.vue#L484-L490`）
  2. 条件：仅在上一环节校验全部通过时 → 组装参数 {shId, title: form.title.trim(), iconImg: form.iconImg || null, processType: Number(form.processType), bizRefId: needBizRef(processType) ? normalizeBizRefValue(form.bizRefId) : null, processTemplateId: PROCESS_TEMPLATE_BINDING_TYPES.includes(Number(processType)) ? Number(form.processTemplateId) : null, applyRole: Number(form.applyRole), applyBranch: buildApplyBranchForSave(), online: !!form.online}，form.id 非空时再追加 id，随后调用 POST /admin/apply/template/save。（`callId`: process__applyCenter__c010__saveApplyTemplate） → 结果：applyRole !== 2 时 applyBranch 固定 -1（不限制）；applyRole === 2 且为 specify 模式时 applyBranch 取 specifiedBranchId 的 Number 值，为空则为 null 并被第⑥道校验拦截。 （`src/views/process/applyCenter/applyCenter.vue#L758-L774`, `src/views/process/applyCenter/applyCenter.vue#L484-L490`）
  3. 条件：仅在 res.errno === 0 时 → 提示 $message.success('保存成功') 后置 dialogVis = false，再 await this.getList() 重新拉取当前页列表。（`callId`: process__applyCenter__c009__getApplyTemplateList） → 结果：新建的模板出现在列表中（总数 total 增加），编辑项按新值刷新；errno !== 0 时只 $message.warning(res.errmsg) 且不关闭弹窗。 （`src/views/process/applyCenter/applyCenter.vue#L775-L779`）

### 启用 / 停用申请模板（`flow_toggle_online`）
- **触发入口**：`「是否启用」列 el-switch` / `@change="openOnline($event, scope.row)"`（`src/views/process/applyCenter/applyCenter.vue#L50-L58`）
- **前置条件**：row.id 为空时 openOnline 首行即 return（不弹确认、不发请求），但开关值已被 v-model 改动；val 为 true 时确认框标题「是否启用？」，false 时为「是否停用？」
  1. 条件：仅在 row.id 非空时 → openOnline 以 this.$confirm(val ? '是否启用？' : '是否停用？', '提示', {type: 'warning'}) 做二次确认。 → 结果：确认后进入写请求；取消则在 .catch 里调用 this.getList() 把开关回滚为服务端真实状态。 （`src/views/process/applyCenter/applyCenter.vue#L780-L789`）
  2. 条件：仅在用户点确认后 → 调用 POST /admin/apply/template/online，参数仅 {id: row.id, online: val}；无论 errno 是否成功都在 then 中调用 this.getList() 刷新列表。（`callId`: process__applyCenter__c011__updateApplyTemplateOnline） → 结果：列表按最新 online 状态重绘；由于未判断 res.errno，失败时也不弹错误提示，只能从列表刷新结果看出状态未变。 （`src/views/process/applyCenter/applyCenter.vue#L783-L789`）
  3. 条件：无条件（then 分支内） → getList() 以当前 page / limit / filterApplyRole 重新请求 POST 后的最新列表数据。（`callId`: process__applyCenter__c009__getApplyTemplateList） → 结果：开关状态与后端保持一致（成功则新状态，失败则回滚）。 （`src/views/process/applyCenter/applyCenter.vue#L595-L614`）

### 删除申请模板（`flow_delete_template`）
- **触发入口**：`列表操作列「删除」` / `@click.stop="delRow(scope.row)"`（`src/views/process/applyCenter/applyCenter.vue#L62`）
- **前置条件**：row.id 为空时 delRow 首行即 return；删除前必须通过 this.$confirm('确定删除该模板？', '提示', {type: 'warning'})
  1. 条件：仅在 row.id 非空且用户确认删除时 → await this.$confirm(...) 通过后调用 POST /admin/apply/template/delete，参数为 {id: row.id, shId: this.$getShId()}。（`callId`: process__applyCenter__c012__delApplyTemplate） → 结果：按 res.errno 选择 $message.success 或 $message.warning 提示 res.errmsg。 （`src/views/process/applyCenter/applyCenter.vue#L791-L795`）
  2. 条件：仅在 res.errno === 0 时 → await this.getList() 重新拉取当前页列表。（`callId`: process__applyCenter__c009__getApplyTemplateList） → 结果：被删行从列表消失、total 减一；删除失败时列表不动。 （`src/views/process/applyCenter/applyCenter.vue#L796`）

### 拖拽调整模板顺序（`flow_drag_sort`）
- **触发入口**：`表格首列拖拽手柄（DraggedSvg 图标）` / `Sortable 实例 onEnd（handle: '.draggedSvg'，由 initDraggableUtil 绑定）`（`src/views/process/applyCenter/applyCenter.vue#L22-L24`, `src/utils/sortOrder.js#L75-L127`）
- **前置条件**：Sortable 已在 mounted/$nextTick 与每次 getList 后由 initTableSortable 重新绑定；onEnd 中 oldIndex === newIndex 时直接 return（无位移不发请求）；enableThrottle 默认 true，节流窗口 3 秒
  1. 条件：仅在拖拽产生位移（oldIndex !== newIndex）且未处于 3 秒节流窗口内 → 取 newItem.sortOrder 作为目标排序号，调用 updateApplyTemplateSort({shId: context.$getShId(), id: getId(oldItem), sortOrder: newSortOrder})，即 POST /admin/apply/template/move。 → 结果：res.errno === 0 时提示 res.errmsg 并触发 callback（= this.getList）刷新；errno !== 0 时按拖拽前的快照回滚本地 this.list 顺序。 （`src/utils/sortOrder.js#L93-L118`）
  2. 条件：仅在上一环节成功（res.errno === 0）时 → callback 即 this.getList()，按服务端最新排序号重新拉取列表。（`callId`: process__applyCenter__c009__getApplyTemplateList） → 结果：列表顺序与后端 sortOrder 一致，「数量」同步刷新。 （`src/utils/sortOrder.js#L112-L114`, `src/views/process/applyCenter/applyCenter.vue#L620-L628`）

### 上传模板图标（COS 上传 + 裁剪）（`flow_upload_icon`）
- **触发入口**：`弹窗「图标」项「上传图片」按钮（el-upload）` / `:http-request="httpRequestCos" / :before-upload="beforeUploadMixin" / :on-success="uploadSuccess"`（`src/views/process/applyCenter/applyCenter.vue#L109-L119`）
- **前置条件**：beforeUploadMixin 校验：文件 type 必须在 acceptImgMixin（image/gif,image/jpeg,image/png,image/jpg,image/bmp）内，否则提示「上传图片只能是 JPG/JPEG/PNG/BMP/GIF 格式！」并返回 false；beforeUploadMixin 还要求 file.size / 1024 / 1024 <= 20，否则提示「单张照片不能超过20M！」并返回 false
  1. 条件：仅在文件格式与大小校验通过时 → httpRequestCos({file, onSuccess}) 调用 cosUploadFileObj({filePath: file, typeName: 'wx', type: 'icon'}) 直传 COS，成功后手动 onSuccess(res) 把地址交回 el-upload。 → 结果：拿到 COS 访问地址；上传过程 el-upload 自身不展示文件列表（:show-file-list="false"）。 （`src/views/process/applyCenter/applyCenter.vue#L801-L809`, `src/views/process/applyCenter/applyCenter.vue#L109-L119`）
  2. 条件：仅在 file.raw.type 含 'gif' 时（直接使用，跳过裁剪） → uploadSuccess 判定 type.includes('gif') 为真，直接 this.form.iconImg = res。 → 结果：「图标」项立即用 GIF 地址渲染 el-image 预览。 （`src/views/process/applyCenter/applyCenter.vue#L810-L815`）
  3. 条件：仅在 file.raw.type 不含 'gif' 时（其余图片一律进入裁剪） → uploadSuccess 把 this.cropperObj 置为 {img: res, vis: true}，驱动共享组件 cropper-pic 打开裁剪弹窗（:fixedNumber="[1, 1]"，:type="{ large: 'wx', small: 'icon' }"）。 → 结果：用户可在裁剪弹窗内旋转、缩放、预览；点「保存」后组件内部再次 cosUploadFileObj（typeName 取 type.large='wx'、type 取 type.small='icon'）并 emit optSnapshot。 （`src/views/process/applyCenter/applyCenter.vue#L816-L820`, `src/views/process/applyCenter/applyCenter.vue#L198-L202`, `src/components/cropperPic/cropperPic.vue#L258-L284`）
  4. 条件：仅在 cropper-pic emit optSnapshot 时 → optSnapshot(res) 把裁剪后上传得到的 COS 地址写回 this.form.iconImg。 → 结果：弹窗「图标」项显示裁剪后的最终图片，保存模板时随 iconImg 一起提交。 （`src/views/process/applyCenter/applyCenter.vue#L821-L823`）

### 从图标库选择模板图标（`flow_choose_icon`）
- **触发入口**：`弹窗「图标」项「选择图标」按钮` / `@click="openIconSelector" + <icon-selector :visible.sync="choseIconVis" image-only @select="handleIconSelected">`（`src/views/process/applyCenter/applyCenter.vue#L120`, `src/views/process/applyCenter/applyCenter.vue#L196`）
- **前置条件**：icon-selector 以 image-only 打开，只显示图片类图标页签（组件内 v-if="!imageOnly" 的「矢量图标」「线性图标」两个页签不渲染）
  1. 条件：无条件 → openIconSelector 置 this.choseIconVis = true，通过 :visible.sync 打开 icon-selector 弹窗；组件内 watch visible 在打开时按 typeName 取默认图标列表，并把 activeName 切到 'first'（图片类）。 → 结果：弹窗展示可选图片图标，点击某个图标会 emit select 事件并自动关闭。 （`src/views/process/applyCenter/applyCenter.vue#L824-L826`, `src/components/util/IconSelector.vue#L119-L139`）
  2. 条件：仅在 handleIconSelected 收到 data.type === 'image' 时 → handleIconSelected(data) 判定 data.type !== 'image' 直接 return，否则 this.form.iconImg = data.value。 → 结果：「图标」项立即预览所选图标地址；保存模板时随 iconImg 提交。 （`src/views/process/applyCenter/applyCenter.vue#L827-L832`）

### 跳转 OA 管理（`flow_goto_oa_manage`）
- **触发入口**：`顶部「OA管理」按钮` / `@click="gotoOaManage"`（`src/views/process/applyCenter/applyCenter.vue#L17`）
- **前置条件**：无可见性守卫，任何管理员可见；不做二次确认
  1. 条件：无条件 → gotoOaManage 执行 this.$router.push({path: '/process/applyTodo'})，跳转到目标页 process__applyTodo（OA管理）。 → 结果：离开申请中心进入 OA 管理页查看/筛选 OA 申请记录；本页不做路由参数透传。 （`src/views/process/applyCenter/applyCenter.vue#L798-L800`）

### 翻页与切换每页条数（`flow_pagination`）
- **触发入口**：`底部分页器（total / sizes / prev / pager / next）` / `@current-change="handleCurrentChange" 与 @size-change="handleSizeChange"`（`src/views/process/applyCenter/applyCenter.vue#L66-L75`）
- **前置条件**：page-size 选项来自 mixin 的 pageSizeArrayMixin（[10, 20, 50, 100]，main.js 第 63 行 Vue.mixin(commonMixins) 全局注入）；:total="total" 由首屏 getList 返回后赋值
  1. 条件：仅在页码变化时 → handleCurrentChange(val) 写入 this.page = val 后调用 getList()。（`callId`: process__applyCenter__c009__getApplyTemplateList） → 结果：加载新一页数据，序号列由 getTableIndex 重新按 (page - 1) * limit + index + 1 计算，$nextTick 后重建 Sortable 绑定。 （`src/views/process/applyCenter/applyCenter.vue#L630-L633`, `src/views/process/applyCenter/applyCenter.vue#L588-L590`）
  2. 条件：仅在每页条数变化时 → handleSizeChange(val) 写入 this.limit = val 并把 this.page 重置为 1，再调用 getList()。（`callId`: process__applyCenter__c009__getApplyTemplateList） → 结果：以新的 limit 从第 1 页重新加载，列表与总数同步刷新。 （`src/views/process/applyCenter/applyCenter.vue#L634-L638`, `src/common/mixins/commonMixins.js#L9`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `process__applyCenter__c001__templateList` | loadProcessTemplateList | `GET /admin/process/template/list` | `27510a7da1ce8e8340992e0470f4ed642802187822d9a9aa5238369c7cfc3563` | - | `src/views/process/applyCenter/applyCenter.vue#L409-L413` |
| `process__applyCenter__c002__practitionerTypeList` | ensurePractitionerTypeNameMap | `GET /admin/practitionerType/typeList` | `8218eb4b2af1f66d47e2fe8afbc53aebfae55487a8cd164c4e2d577693595244` | if (Object.keys(this.practitionerTypeNameMap).length) return; | `src/views/process/applyCenter/applyCenter.vue#L419` |
| `process__applyCenter__c003__getBranchList` | loadSpecifyBranchOptions | `GET /admin/chamber_branch/listWithOutSettledChamber` | `d775c2ed93baaefe3aea7d6bbb7ca861b399f5f1141bf06519fd1f68a247f77e` | - | `src/views/process/applyCenter/applyCenter.vue#L499` |
| `process__applyCenter__c004__getDeclareByTitle` | loadBizRefOptions | `GET /admin/declaration/getDeclareByTitle` | `c87fc84b333f23970d49d3ca6a082353771015df44c7e17108384c3599c6fe25` | if (processType === 1) ; if (keyword) | `src/views/process/applyCenter/applyCenter.vue#L539` |
| `process__applyCenter__c005__getDeclarationList` | loadBizRefOptions | `GET /admin/declaration/list` | `7dcdab9c17264ee09ca7bb15cb8961b9fd81afa8f9444d70d7da6a5d9b6b6b28` | if (processType === 1) ; else of if (keyword) | `src/views/process/applyCenter/applyCenter.vue#L542` |
| `process__applyCenter__c006__getApprovalList` | loadBizRefOptions | `GET /admin/process/form/list` | `19992e93f5815ad23cd852bd0f7655727da9f0a4b8bd45525f855793d7b5989b` | else of if (processType === 1) ; if (processType === 2) | `src/views/process/applyCenter/applyCenter.vue#L546` |
| `process__applyCenter__c007__certList` | loadBizRefOptions | `GET /admin/cert/certList` | `f8f4da8f6e2fde8c3b733f17e74c857015b5ead2af55d0b737dc456b5b2b4cb5` | else of if (processType === 2) ; if (processType === 4) | `src/views/process/applyCenter/applyCenter.vue#L555` |
| `process__applyCenter__c008__practitionerTypeList` | loadBizRefOptions | `GET /admin/practitionerType/typeList` | `8218eb4b2af1f66d47e2fe8afbc53aebfae55487a8cd164c4e2d577693595244` | else of if (processType === 4) ; if (PRACTITIONER_PROCESS_TYPES.includes(processType)) | `src/views/process/applyCenter/applyCenter.vue#L568` |
| `process__applyCenter__c009__getApplyTemplateList` | 初始化/加载 | `GET /admin/apply/template/list` | `c9701c383671f2612316a671c2b428f7cb11b4a97b58ec7d2a0c40ec627e6092` | - | `src/views/process/applyCenter/applyCenter.vue#L605` |
| `process__applyCenter__c010__saveApplyTemplate` | 确 定 | `POST /admin/apply/template/save` | `0e9f84041525f9d45fb9830a857a9029fb4750d744d9a03365470eb8db74c74d` | if (this.form.applyRole === 2 && applyBranch == null) { return this.$message.warning('请选择指定分支机构'); } | `src/views/process/applyCenter/applyCenter.vue#L774` |
| `process__applyCenter__c011__updateApplyTemplateOnline` | el-switch | `POST /admin/apply/template/online` | `2b504229622739e3741a60ee10b1df8b24d640fbcd550a4c7f8edf3f0055ea06` | if (!row.id) return; | `src/views/process/applyCenter/applyCenter.vue#L784` |
| `process__applyCenter__c012__delApplyTemplate` | 删除 | `POST /admin/apply/template/delete` | `336a68bd0205b0d879179e9603a80ebaf835add8703f02ab8e9580420680421b` | if (!row.id) return; | `src/views/process/applyCenter/applyCenter.vue#L794` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `process__applyCenter__c001__templateList` | `data.list` | `list` | 是 | - | `src/views/process/applyCenter/applyCenter.vue#L415` |
| `process__applyCenter__c003__getBranchList` | `data.list` | `list` | 是 | - | `src/views/process/applyCenter/applyCenter.vue#L501` |
| `process__applyCenter__c005__getDeclarationList` | `data.list` | `list` | 是 | - | `src/views/process/applyCenter/applyCenter.vue#L543` |
| `process__applyCenter__c006__getApprovalList` | `data.list` | `list` | 是 | - | `src/views/process/applyCenter/applyCenter.vue#L548` |
| `process__applyCenter__c009__getApplyTemplateList` | `data.count` | `count` | 是 | - | `src/views/process/applyCenter/applyCenter.vue#L609` |
| `process__applyCenter__c009__getApplyTemplateList` | `data.list` | `list` | 是 | - | `src/views/process/applyCenter/applyCenter.vue#L610` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__column__DraggedSvg`（`src/components/column/DraggedSvg.vue`，确定性：`confirmed`）
  - `comp__components__util__IconSelector`（`src/components/util/IconSelector.vue`，确定性：`confirmed`）
  - `comp__components__cropperPic__cropperPic`（`src/components/cropperPic/cropperPic.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `push` → `process__applyTodo`（参数：无，`src/views/process/applyCenter/applyCenter.vue#L799`）

## 七、副作用与异常边界

- **[route_navigation]** `/process/applyTodo（process__applyTodo）`：顶部「OA管理」经 gotoOaManage 执行 this.$router.push({path: '/process/applyTodo'})，离开本页进入 OA 管理。（`src/views/process/applyCenter/applyCenter.vue#L798-L800`）
- **[file_upload_cos]** `src/api/cos.js#cosUploadFileObj（typeName: 'wx', type: 'icon'）`：图标上传有两条 COS 通路：httpRequestCos 直接上传原图后交回 el-upload；非 GIF 图片还会经 cropper-pic 裁剪后由组件内部二次 cosUploadFileObj 上传并 emit optSnapshot。（`src/views/process/applyCenter/applyCenter.vue#L801-L809`, `src/components/cropperPic/cropperPic.vue#L266-L284`）
- **[shared_component_open]** `comp__components__util__IconSelector`：「选择图标」以 image-only 模式打开图标库弹窗（:visible.sync="choseIconVis"），选中图片类图标后 emit select 回填 form.iconImg。（`src/views/process/applyCenter/applyCenter.vue#L196`, `src/components/util/IconSelector.vue#L119-L139`）
- **[shared_component_open]** `comp__components__cropperPic__cropperPic`：非 GIF 图片上传后由 cropper-pic 打开裁剪弹窗（固定 1:1、type 映射 large='wx'/small='icon'），保存后 emit optSnapshot 回填图标地址。（`src/views/process/applyCenter/applyCenter.vue#L198-L202`, `src/views/process/applyCenter/applyCenter.vue#L816-L823`）
- **[shared_component_open]** `comp__components__column__DraggedSvg`：表格首列固定渲染 DraggedSvg 作为拖拽手柄（Sortable handle 选择器 '.draggedSvg'），拖拽结束后经 updateApplyTemplateSort 持久化排序。（`src/views/process/applyCenter/applyCenter.vue#L22-L24`, `src/utils/sortOrder.js#L75-L77`）
- **[api_mutation]** `src/api/applyCenter.js#updateApplyTemplateSort（POST /admin/apply/template/move）`：拖拽排序的写请求由 src/utils/sortOrder.js#initDraggableUtil 的 onEnd 发起，参数为 {shId, id, sortOrder}；该接口不在本页 apiCalls 直连清单中，故只在副作用中记录。（`src/utils/sortOrder.js#L93-L118`）
- **[vuex_write]** `Vuex:pageCommonState`：离开页面时 pageStateMixin 的 beforeDestroy 按 needSetDataKeyMixin（['page','limit','filterApplyRole']）提交 PAGE_COMMON_STATE，以 $route.fullPath 为 key 缓存分页位置与筛选值。（`src/common/pageStateMixin.js#L22-L40`, `src/views/process/applyCenter/applyCenter.vue#L403`）

- **边界/异常**：save() 中 currentBizRefConfig?.required 校验分支 → BIZ_REF_CONFIG 里流程类型 1/2/4/11/12/13 的 required 全部写死为 false，因此「请选择${labelName}」这条提示在当前配置下不可达；关联业务实际上始终允许留空。（`src/views/process/applyCenter/applyCenter.vue#L234-L283`, `src/views/process/applyCenter/applyCenter.vue#L748-L750`）
- **边界/异常**：processType === 15（退会申请）提交时未选审核流程 → 第③道校验先命中「请选择审核流程模板」；由于 15 同时属于 PROCESS_TEMPLATE_BINDING_TYPES，第⑤道校验与之重复，属脚本内的冗余判断（结果一致）。（`src/views/process/applyCenter/applyCenter.vue#L745-L753`, `src/views/process/applyCenter/applyCenter.vue#L230`）
- **边界/异常**：delRow 中用户在 $confirm 弹窗点「取消」 → await this.$confirm(...) 直接 reject 且 delRow 未 try/catch 也未 .catch，删除请求不会发出，但会产生未捕获的 Promise rejection（控制台报错），页面无业务提示；同一页的 openOnline 反而用 .catch(() => this.getList()) 处理了取消。（`src/views/process/applyCenter/applyCenter.vue#L791-L797`, `src/views/process/applyCenter/applyCenter.vue#L787-L789`）
- **边界/异常**：openOnline 中 updateApplyTemplateOnline 返回 errno !== 0 → 代码只链 .then 不判 errno，既不提示错误也不回滚，随后照常 getList() 刷新，用户只能从「开关弹回原态」推断启用/停用失败。（`src/views/process/applyCenter/applyCenter.vue#L783-L789`）
- **边界/异常**：3 秒内连续拖拽排序（sortOrder 的 enableThrottle 生效中） → onEnd 直接提示「操作过于频繁，请过3秒再试」并把 this.list 按拖拽前快照重排、不发 updateApplyTemplateSort；若接口返回 errno !== 0 也同样回滚本地顺序且不刷新列表。（`src/utils/sortOrder.js#L83-L111`）
- **边界/异常**：openOnline 收到 row.id 为空的行（列表数据缺 id） → 首行 if (!row.id) return 直接返回，既不弹确认也不回滚，但 el-switch 已被 v-model 改值，界面状态与后端不一致，需重新加载列表才恢复。（`src/views/process/applyCenter/applyCenter.vue#L780-L782`）
- **边界/异常**：loadBizRefOptions 收到的 processType 不在 BIZ_REF_CONFIG 中（0/3/5/6/8/9/10/15/16） → const cfg = BIZ_REF_CONFIG[processType] 为空，清空 bizRefSelectList 后直接 return，不发任何业务候选请求；对应表单项本身也因 currentBizRefConfig 为空而不渲染。（`src/views/process/applyCenter/applyCenter.vue#L529-L534`, `src/views/process/applyCenter/applyCenter.vue#L382-L384`）
- **边界/异常**：上传文件的 size / 1024 / 1024 > 20 或 MIME 不在 acceptImgMixin 内 → beforeUploadMixin 返回 false 并提示「单张照片不能超过20M！」或「上传图片只能是 JPG/JPEG/PNG/BMP/GIF 格式！」，el-upload 中止本次上传，不调用 httpRequestCos。（`src/common/mixin.js#L433-L444`, `src/common/mixin.js#L211`）
- **边界/异常**：handleIconSelected 收到 data.type !== 'image' 的图标（字体类图标） → 直接 return，form.iconImg 不变；由于 icon-selector 以 image-only 打开，字体类页签本身不渲染，实际不会出现该分支。（`src/views/process/applyCenter/applyCenter.vue#L827-L832`, `src/components/util/IconSelector.vue#L5-L14`）
- **边界/异常**：onApplyRoleChange 把 applyRole 改为非 2，或从非 2 改回 2 → role !== 2 时把 applyBranchMode 置 -1（不限制）并清空 specifiedBranchId；role === 2 且 applyBranchMode 为 null 或 -1 时改为 0（总会）。随后 syncProcessTypeForApplyRole 检查当前 processType 是否在 APPLY_ROLE_PROCESS_TYPES[role] 内，不在则改为该数组首项并重新加载关联业务候选（nextType 为 null 时只清空 bizRefId 与候选）。（`src/views/process/applyCenter/applyCenter.vue#L706-L728`）
- **边界/异常**：loadSpecifyBranchOptions 返回的分支包含 branchType === 3（入驻商会） → 候选被 filter 掉，不进 specifyBranchOptions，因此无法把申请模板指定给入驻商会；label 生成时若 branchName 缺失会退化为 `分支机构#${id}`。（`src/views/process/applyCenter/applyCenter.vue#L499-L507`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：图标裁剪与二次上传细节封装在共享组件 cropper-pic 内（内部自行调用 cosUploadFileObj、按 type.large/type.small 决定 COS 目录、保存前做 rotate/scale/pre 等交互），本页只传 cropperObj 与 fixedNumber 并接收 optSnapshot。（`src/views/process/applyCenter/applyCenter.vue#L198-L202`, `src/components/cropperPic/cropperPic.vue#L258-L284`）
- **[conditional_shared_component]**（`refId=None`）：图标库候选来源（getIconUrlByType 的静态图标清单与页签切换逻辑）在共享组件 icon-selector 内部，未在本页切片展开；本页仅以 image-only 方式使用并消费 select 事件。（`src/views/process/applyCenter/applyCenter.vue#L196`, `src/components/util/IconSelector.vue#L119-L148`）
- **[other]**（`refId=None`）：拖拽排序的写接口 updateApplyTemplateSort（POST /admin/apply/template/move）由 src/utils/sortOrder.js#initDraggableUtil 以 apiMethod 方式发起，不经过页面内显式调用点，因此不在本页 apiCalls 契约中；其参数固定为 {shId, id, sortOrder} 加 apiExtraOptions（本页未传）。（`src/views/process/applyCenter/applyCenter.vue#L620-L628`, `src/utils/sortOrder.js#L98-L104`）
- **[runtime_dependent]**（`refId=None`）：「分支机构」列名称回显依赖 Vuex getter branchListMixin；该数据由 permission.js 在 getLocal('haveBranch') * 1 === 1 时 dispatch BranchList 填充，未命中时 applyBranchLabel 退化为第 2 个分支的「指定：分支机构#<id>」文案，实际展示取决于运行时协会配置。（`src/views/process/applyCenter/applyCenter.vue#L459-L473`, `src/permission.js#L118-L125`）
- **[runtime_dependent]**（`refId=None`）：openOnline 未判断 updateApplyTemplateOnline 的 errno，启用/停用失败时不产生任何前端提示；真实失败率与后端 /admin/apply/template/online 的返回语义需运行时验证。（`src/views/process/applyCenter/applyCenter.vue#L783-L789`）
