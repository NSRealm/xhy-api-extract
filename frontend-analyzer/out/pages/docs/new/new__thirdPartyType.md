# `/new/thirdPartyType` — 信息发布 > 三方服务类型

- **`pageId`**：`new__thirdPartyType` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/publish/thirdParty/thirdPartyType.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L678-L686`

## 一、页面概览

「三方服务类型」页（/new/thirdPartyType）是「信息发布 -> 三方服务类型」下的隐藏二级路由，固定 type=2，集中维护协会三方服务（企业展示）的服务类型。左侧菜单静态声明 hidden: true，但 permission.js 会按后端 res.path 重算 meta.hidden 覆盖该静态标记；路由准入只校验登录态与 meta.adminPerm。首屏 created 调用 GET /admin/member/service/type/list 渲染类型表，「添加」「编辑」共用同一 el-dialog（标题按 form.id 显示「添加类型」/「编辑类型」），图标经 beforeUpload 校验类型与 10M 上限后交 cosUploadFile 上传到 COS，提交时把整份表单 JSON.stringify 后调 /member/service/type/create 或 /update；「删除」经确认后调用 POST /admin/member/service/type/delete，「返 回」关闭页签并回退上一页。

## 二、四层权限与入口约束

- **访问入口**：由「信息发布 -> 三方服务」列表页顶部「编辑类型」按钮 goTypeEdit() 执行 this.$router.push({ path: '/new/thirdPartyType' }) 进入；编辑三方服务页（new__thirdPartyDetail）的「编辑类型」按钮同样跳转到本页；也可由已登录管理员直接通过 URL 打开。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/thirdPartyType`） · 静态隐藏：`True`
- 静态路由 meta 声明 title: '三方服务类型' 与 hidden: true（staticHidden: true），但未配置 meta.adminPerm，不在 permission.js 的 whiteList，也不属于任何硬编码隐藏名单。
- permission.js 第 42–44 行对该静态 hidden 做运行时重算：未设置 adminPerm 时 child.meta.hidden = !checkPathExistence(role, '/new', '/new/thirdPartyType')，即静态的 hidden: true 会被后端 res.path 判定结果覆盖——后端菜单返回 /new/thirdPartyType 时该项在左侧显示，未返回时隐藏；该计算只影响左侧导航显隐。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 免登录白名单内（whiteList 仅含 /printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）；permission.js 第 160–168 行要求 getShId()、getAdminId()、getAuthorization() 三者同时非空，任一为空即 next({path: '/login'})，未登录无法进入本页。
- 登录后 loadChamberRoutes 拉取协会详情并 router.addRoutes 全量注册 asyncRouterMap 动态路由；beforeEach 只按登录态与 to.matched 上的 meta.adminPerm 拦截，本路由无 adminPerm、无 proRouter 物理裁剪，已登录管理员可直接通过 URL 直达。

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部数量统计为 `数量：{{ list.length || 0 }}`，直接取当前列表长度；data 中另有 total、publishTotal 但模板未使用。
- 操作列整段受 `v-if="!scope.row.fixed"` 控制：默认类型（fixed 为真）不渲染「编辑」「删除」按钮；「默认」列以 `scope.row.fixed ? '是' : '否'` 显示，非默认的行以橙色显示「否」。
- 「图标」列仅当 `scope.row.logo` 非空时渲染 img（class="img"，height/width 50，经 cosW(100) 缩放），无图标的行该单元格为空。
- 弹窗内图标预览 el-image 仅在 `form.logo` 非空时渲染（fit="cover"、lazy、:preview-src-list），上传控件 accept=".jpg,.jpeg,.png" 且 :show-file-list="false"；被注释的「还原」按钮（form.id 为真时可见）当前无入口。
- 弹窗标题随模式切换：`:title="form.id ? '编辑类型' : '添加类型'"`，并设置 `:close-on-click-modal="false"`；「添加」「返 回」按钮与「确 定」「取 消」按钮均无 v-if / :disabled。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 5 处前端调用点全部命中后端契约（共 5 条路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 调用 getTypeList()：serveTypeList({ shId: this.$getShId(), type: 2 }) 请求 GET /admin/member/service/type/list，把返回数组整体赋给 this.list（模板表体与「数量」统计均取该数组）。（覆盖 `callId`: new__thirdPartyType__c001__serveTypeList）；结果：errno !== 0 时 $message.warning(res.errmsg) 直接返回，列表与数量保持原值；成功则 this.list = res.data || []，渲染序号、图标、类型名称、默认标记与操作列。 （证据：`src/views/publish/thirdParty/thirdPartyType.vue#L108-L110`, `src/views/publish/thirdParty/thirdPartyType.vue#L113-L121`）

## 四、用户核心交互流

### 打开「添加类型」弹窗（`flow_add_type`）
- **触发入口**：`添加` / `@click="popupDialog_add()"`（`src/views/publish/thirdParty/thirdPartyType.vue#L6`）
- **前置条件**：已登录；列表中是否已有类型不影响本按钮（按钮无 v-if）
  1. 条件：无条件 → popupDialog_add() 先把 this.form 重置为 { logo: '', name: '' }（不带 id，即新增模式），再把 dialogVisible_add 置为 true。 → 结果：弹出标题为「添加类型」的 el-dialog，图标为空、类型名称为空，图标预览 el-image 不渲染。 （`src/views/publish/thirdParty/thirdPartyType.vue#L150-L157`, `src/views/publish/thirdParty/thirdPartyType.vue#L36-L37`, `src/views/publish/thirdParty/thirdPartyType.vue#L46`）

### 打开「编辑类型」弹窗（`flow_edit_type`）
- **触发入口**：`编辑` / `@click.stop="popupDialog_modify(scope.row)"`（`src/views/publish/thirdParty/thirdPartyType.vue#L29`）
- **前置条件**：该行 `!scope.row.fixed` 为真（默认类型不渲染「编辑」按钮，无法修改）
  1. 条件：仅在 scope.row.fixed 为假（按钮已渲染）时 → popupDialog_modify(row) 把 this.form 置为 { logo: row.logo, name: row.name, id: row.id }（带 id，即编辑模式），再把 dialogVisible_add 置为 true；@click.stop 阻止点击冒泡到表格行（配合 highlight-current-row）。 → 结果：弹出标题为「编辑类型」的弹窗，回填该行图标与类型名称，图标预览 el-image 在 form.logo 非空时显示。 （`src/views/publish/thirdParty/thirdPartyType.vue#L180-L187`, `src/views/publish/thirdParty/thirdPartyType.vue#L36-L37`, `src/views/publish/thirdParty/thirdPartyType.vue#L46-L48`）

### 上传类型图标到 COS（`flow_upload_logo`）
- **触发入口**：`上传` / `el-upload :before-upload="beforeUpload" :http-request="httpRequestCos"`（`src/views/publish/thirdParty/thirdPartyType.vue#L57-L62`）
- **前置条件**：弹窗已打开（dialogVisible_add 为真）；文件类型必须为 image/jpg、image/jpeg 或 image/png（控件 accept=".jpg,.jpeg,.png"）；单文件体积不超过 10M
  1. 条件：无条件 → beforeUpload(file) 校验 `file.type !== 'image/jpg' && file.type !== 'image/jpeg' && file.type !== 'image/png'` 时 $message.warning('只能上传jpg，png格式的图片！') 并 return false；再校验 `file.size / 1024 / 1024 > 10` 时 $message.warning('单张照片不能超过10M！') 并 return false。 → 结果：不符合类型或体积限制的文件被拦截，不产生 COS 上传请求。 （`src/views/publish/thirdParty/thirdPartyType.vue#L189-L199`）
  2. 条件：仅在 beforeUpload 未返回 false（校验通过）时 → httpRequestCos({ file, onSuccess }) 调用 cosUploadFile(file, 'memberServe', 'logo')，成功回调把返回的图片地址写入 this.form.logo。 → 结果：弹窗内图标预览立即显示新上传的图片，提交时该地址作为 form.logo 一并提交；本次上传的文件已在 COS 上，未保存前不会写入类型记录。 （`src/views/publish/thirdParty/thirdPartyType.vue#L201-L205`, `src/api/cos.js#L16-L23`）

### 确定保存类型（新增或更新）（`flow_submit`）
- **触发入口**：`确 定` / `@click="submit"`（`src/views/publish/thirdParty/thirdPartyType.vue#L72`）
- **前置条件**：form.logo 非空（已上传图标）；form.name 非空（已填类型名称，输入框 maxlength="20"）；form.id 存在即更新，否则新增
  1. 条件：无条件 → submit() 先校验 `if (!this.form.logo) return this.$message.warning('请上传图标！')`、`if (!this.form.name) return this.$message.warning('请输入服务名称！')`，任一不满足即提示并返回。 → 结果：缺图标或缺名称时不发请求，弹窗保持打开、已填内容保留。 （`src/views/publish/thirdParty/thirdPartyType.vue#L159-L161`）
  2. 条件：无条件 → 按 `this.form.id ? serveTypeUpdate : serveTypeAdd` 选定接口，把 params = JSON.stringify(Object.assign({}, this.form, { shId: this.$getShId(), type: 2 })) 整体作为请求体提交（http.json）。（`callId`: new__thirdPartyType__c004__serveTypeAdd, new__thirdPartyType__c005__serveTypeUpdate） → 结果：更新走 POST /admin/member/service/type/update，新增走 POST /admin/member/service/type/create（两者未纳入本页已解析 apiCalls）；请求体是 JSON 字符串而非表单字段。 （`src/views/publish/thirdParty/thirdPartyType.vue#L163-L171`, `src/api/memberServe.js#L104-L112`）
  3. 条件：无条件（按 res.errno 分支） → 回调中按 `res.errno === 0` 选择 success/warning 提示并展示 res.errmsg；仅当 errno === 0 时才调用 getTypeList() 刷新列表并把 dialogVisible_add 置为 false 关闭弹窗。（`callId`: new__thirdPartyType__c001__serveTypeList） → 结果：成功时列表与顶部数量更新、弹窗关闭；errno !== 0 时弹窗保持打开、表单内容保留，可修改后重试；网络层异常由 axios 响应拦截器先弹「后台不能连接，请检查网络或联系协会易系统管理员」再 reject，submit 的 .then 未接 .catch，弹窗状态不变（未处理的 Promise rejection）。 （`src/views/publish/thirdParty/thirdPartyType.vue#L171-L178`, `src/plugins/axios.js#L177-L195`）

### 删除服务类型（`flow_delete_type`）
- **触发入口**：`删除` / `@click.stop="sDelete(scope.row)"`（`src/views/publish/thirdParty/thirdPartyType.vue#L30`）
- **前置条件**：该行 `!scope.row.fixed` 为真（默认类型无删除入口）；点击后先弹 $confirm「您是否要删除该服务类型吗？」，必须点确认
  1. 条件：仅在 $confirm 确认后（.then 回调执行时） → serveTypeDelete({ id: row.id, type: 2 })，即 POST /admin/member/service/type/delete。（`callId`: new__thirdPartyType__c002__serveTypeDelete） → 结果：按 res.errno 提示成功或失败；errno === 0 时调用 getTypeList() 刷新列表与数量，否则列表保持原样。 （`src/views/publish/thirdParty/thirdPartyType.vue#L124-L136`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返 回` / `@click="returnBack"`（`src/views/publish/thirdParty/thirdPartyType.vue#L7`）
- **前置条件**：「返 回」按钮无 v-if / :disabled，列表为空时也可点击
  1. 条件：无条件 → returnBack() 先 this.$closeTagView() 关闭当前多页签（Vuex tagsView 记录），再 this.$router.go(-1) 返回上一页。 → 结果：回退到来源页（通常为「信息发布 -> 三方服务」列表 new__thirdParty）；若本页由 URL 直接打开且无历史上一页，go(-1) 不离开当前页。 （`src/views/publish/thirdParty/thirdPartyType.vue#L207-L210`, `src/common/index.js#L250-L260`, `src/main.js#L55`）

### 还原服务类型图标（模板入口已注释，当前不可达）（`flow_reduction_logo`）
- **触发入口**：`还原（模板 L63-L65 已整体注释，界面上无此按钮）` / `@click="reduction" v-if="form.id"（位于被 <!-- --> 包裹的 div 内）`（`src/views/publish/thirdParty/thirdPartyType.vue#L63-L65`）
- **前置条件**：该按钮在模板中被注释，当前版本无入口、运行时不可达；仅当取消注释且 form.id 存在（编辑模式）时才可点击
  1. 条件：当前不可达（模板入口已注释）；取消注释后仅在 form.id 存在时触发 → reduction() 调用 serveTypeDetail({ id: this.form.id * 1, type: 2 })，即 GET /admin/member/service/type/detail；成功时只把 this.form.logo 回填为 res.logo || ''，不覆盖类型名称。（`callId`: new__thirdPartyType__c003__serveTypeDetail） → 结果：把该类型在服务端的原始图标地址写回表单，用于撤销本次误改的图标；因按钮被注释，当前版本界面上无法触发该调用。 （`src/views/publish/thirdParty/thirdPartyType.vue#L138-L148`, `src/views/publish/thirdParty/thirdPartyType.vue#L63-L65`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `new__thirdPartyType__c001__serveTypeList` | getTypeList | `GET /admin/member/service/type/list` | `d6a42d619345a3b538302646c7828c7bb5c2a43b0c8a97f4a731eac78ac75851` | - | `src/views/publish/thirdParty/thirdPartyType.vue#L114-L117` |
| `new__thirdPartyType__c002__serveTypeDelete` | 删除 | `POST /admin/member/service/type/delete` | `9c3144b25913153c3c200a914945a20bb2eb67088b96b617ae73b3097674624f` | - | `src/views/publish/thirdParty/thirdPartyType.vue#L128-L131` |
| `new__thirdPartyType__c003__serveTypeDetail` | reduction | `GET /admin/member/service/type/detail` | `7822caa94bd322b043b2c7d33a8f4ca0012d36c026a58e68df8d2bed9ba04fd5` | - | `src/views/publish/thirdParty/thirdPartyType.vue#L139-L142` |
| `new__thirdPartyType__c004__serveTypeAdd` | 确 定 | `POST /admin/member/service/type/create` | `c1de108f478d39855d1a8b33c8a7ec74e5901dff05e88b1a2fcf11f5ee0d4afe` | else of if (this.form.id) ; if (!this.form.name) return this.$message.warning('请输入服务名称！') | `src/views/publish/thirdParty/thirdPartyType.vue#L171` |
| `new__thirdPartyType__c005__serveTypeUpdate` | 确 定 | `POST /admin/member/service/type/update` | `3757b2638c600f35daf9137a3222a9352e768f51fed65505b6000f197136b0a1` | if (this.form.id) ; if (!this.form.name) return this.$message.warning('请输入服务名称！') | `src/views/publish/thirdParty/thirdPartyType.vue#L171` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `new__thirdPartyType__c003__serveTypeDetail` | `data.logo` | `logo` | 是 | - | `src/views/publish/thirdParty/thirdPartyType.vue#L145` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/publish/thirdParty/thirdPartyType.vue#L209`）

## 七、副作用与异常边界

- **[file_upload_cos]** `src/api/cos.js#cosUploadFile（typeName=memberServe，对象键由服务端 authV2 生成）`：弹窗内「上传」经 el-upload 的自定义 :http-request 调用 httpRequestCos → cosUploadFile(file, 'memberServe', 'logo')，该接口先请求 /cos/authV2 申请上传凭证（只上送 shId、typeName=memberServe、fileName，第三个参数 'logo' 不参与对象键）再 putObject 上传，返回图片地址写入 form.logo；上传前由 beforeUpload 限制 jpg/png 与 10M 上限。（`src/views/publish/thirdParty/thirdPartyType.vue#L57-L62`, `src/views/publish/thirdParty/thirdPartyType.vue#L201-L205`, `src/api/cos.js#L16-L23`）
- **[api_mutation]** `POST /admin/member/service/type/create、POST /admin/member/service/type/update`：submit() 按 form.id 选择 serveTypeAdd / serveTypeUpdate，把整份表单（含 shId、type: 2）JSON.stringify 后作为请求体提交；这两个接口未纳入本页已解析 apiCalls，成功后才刷新列表并关闭弹窗。（`src/views/publish/thirdParty/thirdPartyType.vue#L163-L178`, `src/api/memberServe.js#L104-L112`）
- **[route_navigation]** `$router.go(-1)（返回/回退上一页）`：「返 回」按钮触发 returnBack()：先 $closeTagView() 关闭当前页签，再 this.$router.go(-1) 回退到来源页（通常为「信息发布 -> 三方服务」列表）。（`src/views/publish/thirdParty/thirdPartyType.vue#L7`, `src/views/publish/thirdParty/thirdPartyType.vue#L207-L210`）
- **[vuex_write]** `Vuex:tagsView.visitedViews / SET_NEED_REFRESH`：$closeTagView() 内部 store.commit('SET_NEED_REFRESH', true) 并 dispatch('delVisitedViews', 当前路由)，把本页从多页签访问记录中移除；该全局方法在 main.js 挂到 Vue.prototype.$closeTagView。（`src/common/index.js#L250-L260`, `src/main.js#L55`）

- **边界/异常**：类型列表为空（list.length === 0） → 顶部显示「数量：0」，表格显示暂无数据；「添加」按钮无 v-if 仍可点击创建首个类型。（`src/views/publish/thirdParty/thirdPartyType.vue#L4`, `src/views/publish/thirdParty/thirdPartyType.vue#L6`, `src/views/publish/thirdParty/thirdPartyType.vue#L11`）
- **边界/异常**：行数据 scope.row.fixed 为真（默认类型） → 操作列整段 `v-if="!scope.row.fixed"` 不渲染，默认类型既不能编辑也不能删除；「默认」列显示「是」，其余行显示橙色「否」。（`src/views/publish/thirdParty/thirdPartyType.vue#L21-L31`）
- **边界/异常**：删除确认框点「取消」 → $confirm 返回的 Promise 走 reject，.then 回调不执行且源码未接 .catch，既不会调用 serveTypeDelete 也没有二次提示，列表保持不变。（`src/views/publish/thirdParty/thirdPartyType.vue#L124-L131`）
- **边界/异常**：/admin/member/service/type/list 返回 errno !== 0 → getTypeList 直接 $message.warning(res.errmsg) 返回，this.list 保持上一次请求的值（首次加载为空数组），顶部数量与表格内容不变。（`src/views/publish/thirdParty/thirdPartyType.vue#L117-L120`）
- **边界/异常**：图标已上传但未点「确 定」就关闭弹窗（取 消 或关闭按钮） → COS 上已存在该图片、form.logo 也只存在于本地内存，类型记录未变化；再次打开弹窗时新增模式会重置 form（图标清空），编辑模式按 row 重新回填，本次上传的地址不会保留。（`src/views/publish/thirdParty/thirdPartyType.vue#L150-L157`, `src/views/publish/thirdParty/thirdPartyType.vue#L180-L187`, `src/views/publish/thirdParty/thirdPartyType.vue#L73`）
- **边界/异常**：还原图标按钮（模板 L63-L65） → 该按钮连同外层 div 被 HTML 注释包裹，页面无入口，reduction() 及其 serveTypeDetail 调用在当前版本不可达（死代码）；c003 的调用归属仅为源码事实说明，界面上无法触发。（`src/views/publish/thirdParty/thirdPartyType.vue#L63-L65`, `src/views/publish/thirdParty/thirdPartyType.vue#L138-L148`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：图标上传依赖 cosUploadFile 内部的申请凭证与 putObject 流程（src/api/cos.js#cosUploadFileObj / requestCosAuth），其失败与重试分支未在本页切片展开；上传失败时 form.logo 不会更新，提交会被「请上传图标！」拦截。（`src/views/publish/thirdParty/thirdPartyType.vue#L201-L205`, `src/api/cos.js#L16-L45`）
- **[other]**（`refId=None`）：type/detail（reduction() 方法）在当前模板中无事件绑定入口，属不可达代码。（`src/views/publish/thirdParty/thirdPartyType.vue#L163-L171`, `src/views/publish/thirdParty/thirdPartyType.vue#L63-L65`, `src/api/memberServe.js#L89-L112`）
