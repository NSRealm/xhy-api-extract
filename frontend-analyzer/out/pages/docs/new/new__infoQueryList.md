# `/new/infoQueryList` — 信息发布 > 信息查询

- **`pageId`**：`new__infoQueryList` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/infoQuery/infoQueryList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L732-L739`

## 一、页面概览

「信息查询」页（/new/infoQueryList）位于「信息发布 -> 信息查询」，是信息查询模板的列表与运营入口：列表来自 /admin/infoApp/infoQuery/list，支持翻页与切换每页条数，行内提供「编辑」（先拉 sortFields 再弹窗提交 /update）、「配置」（跳 /new/infoQuerySet）、「内容」（跳 /new/infoQueryContent）、「小程序码」（/admin/sms/getWxCode 生成后 $alert 展示）与「删除」（/delete），顶部提供「数据导入」（/importInfo multipart 上传 xls/xlsx）与「添加信息查询模板」（跳 /new/addInfoQuery）。左侧菜单显隐由后端 res.path 动态重算，但路由不按菜单路径拦截 URL 直达、也无 meta.adminPerm 限制，未登录一律重定向 /login。页面通过 pageStateMixin 以 $route.fullPath 为 key 在 Vuex pageCommonState 缓存 page/size，并借助本地混入 assignFieldsMixin 复位编辑表单。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「信息发布 -> 信息查询」进入 /new/infoQueryList；页内「配置」「内容」「添加信息查询模板」分别跳转到同模块的配置页、内容页与新增模板页。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/infoQueryList`） · 静态隐藏：`False`
- 路由在 asyncRouterMap 中声明，staticHidden: false，且未配置 meta.adminPerm、不在 permission.js 的硬编码隐藏名单内
- 左侧菜单显隐在 permission.js 第 42–44 行的 getAddRoute 中按后端返回的 res.path 动态重算：child.meta.hidden = child.meta.adminPerm ? getCurrentAdminLevel() < child.meta.adminPerm || !!child.meta.hidden : !checkPathExistence(role, route[i].path, path)；本路由无 adminPerm，退化为 !checkPathExistence——后端返回 /new/infoQueryList 时左侧菜单显示，未返回时隐藏

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 第 135 行的 whiteList（仅 /printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）内，进入前须通过登录态校验；缺少 shId/adminId/Authorization 时 next({path: '/login', query}) 重定向
- 登录后动态路由由 router.addRoutes 全量注册；beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截（本路由无 adminPerm，adminPermGuardLevel 为 null），不依据后端返回的 res.path 决定 URL 直达是否放行，也无 proRouter 物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 「数据导入」「添加信息查询模板」两个按钮无 v-if 与权限指令，始终渲染
- 表格行内「编辑」「配置」「内容」「小程序码」「删除」五个 text 按钮均无 guard 表达式，随数据行渲染；「小程序码」使用 @click.stop 阻止事件冒泡
- 导入弹窗 el-upload 配置 :limit="1"、:auto-upload="false"、accept=".xls,.xlsx"，且「上传文件」按钮 v-if="!file"（选中文件后隐藏）
- 编辑弹窗「排序字段」下拉固定含「不设置排序」（value '0'）选项，其余选项来自 sortFields（/admin/infoApp/infoQuery/sortFields）
- 编辑弹窗「确 定」按钮带 v-prevent-re-click 防重复点击指令
- 分页组件 :page-sizes="pageSizeArrayMixin"（10/20/50/100，来自 src/common/mixins/commonMixins.js），layout 为 total, sizes, prev, pager, next

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：6 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 6 条 xhy-api / xhy-info-service 后端接口契约（/admin/infoApp/infoQuery/list、/admin/infoApp/infoQuery/sortFields、/admin/infoApp/infoQuery/update、/admin/infoApp/infoQuery/delete、/admin/infoApp/infoQuery/importInfo 与 /admin/sms/getWxCode），均需通过 Spring Security AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装自动注入 shId / branchId 公共参数并附加 MD5 sign 与 signTimeStamp 请求头。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件（混入 hook 先于组件自身的 created 执行） → pageStateMixin 的 created 以 this.$route.fullPath 为 key 读取 Vuex state.pageCommonState，把缓存的字段回填到实例：this[pageStateObjKey] = pageStateObj[pageStateObjKey] ?? this[pageStateObjKey]。；结果：page/size 从上次离开本页时的缓存恢复（无缓存则保持 data 中的默认值 page=1、size=10），随后组件 created 的列表请求就会使用恢复后的分页。 （证据：`src/common/pageStateMixin.js#L10-L20`, `src/views/infoQuery/infoQueryList.vue#L123`）
2. **[created]** 条件：无条件（在混入 created 复原分页之后执行） → 声明 this.needSetDataKeyMixin = ['page', 'size']，随后调用 this.getList()：以 {page: this.page, size: this.size, shId: this.$getShId()} 请求 getInfoQueryList。该方法内部为 .then 回调、不 await，首屏只有这一个请求，无并发。（覆盖 `callId`: new__infoQueryList__c001__getInfoQueryList）；结果：res.errno !== 0 时 this.$message.warning(res.msg)；成功时 list = res.data?.list || []、total = res.data?.total ?? 0，表格与分页渲染。 （证据：`src/views/infoQuery/infoQueryList.vue#L141-L157`, `src/views/infoQuery/infoQueryList.vue#L10-L31`）

## 四、用户核心交互流

### 导入信息查询数据（Excel）（`flow_import_info_query`）
- **触发入口**：`数据导入` / `@click="importInfoQuery"`（`src/views/infoQuery/infoQueryList.vue#L5`）
- **前置条件**：按钮无可见性条件（无 v-if 与权限指令）；前端只硬校验文件：this.file 为空时提示「请选择上传文件!」并中止；「选择信息查询」下拉（importInfoId，选项来自当前 list 的 id/title）没有校验，未选中时提交的 infoId 为空字符串；开始导入前二次确认：this.$confirm('您确定要导入吗，导入后不可修改，请仔细核查', '提示', {type: 'warning'})
  1. 条件：无条件 → importInfoQuery() 仅置 importInfoQueryVis = true，打开「信息查询数据导入」弹窗。 → 结果：弹窗展示「选择信息查询」下拉与 el-upload 上传区（带「开始导入」「取 消」按钮）。 （`src/views/infoQuery/infoQueryList.vue#L5`, `src/views/infoQuery/infoQueryList.vue#L71-L104`, `src/views/infoQuery/infoQueryList.vue#L274-L276`）
  2. 条件：无条件 → 选择下拉项写入 importInfoId；选择文件触发 el-upload 的 :on-change="handleAdd"（this.file = file 并提示「添加文件成功！」，函数返回 false；文件不会随选随传是 :auto-upload="false" 的作用），移除文件触发 :on-remove="handleRemove"（this.file = ''），超出 :limit="1" 触发 :on-exceed="handleExceed"（提示「只能上传一个文件！」）。 → 结果：文件只暂存在组件 data（this.file）里，尚未提交到后端（:auto-upload="false"）。 （`src/views/infoQuery/infoQueryList.vue#L80-L96`, `src/views/infoQuery/infoQueryList.vue#L283-L299`）
  3. 条件：仅在 this.file 非空且二次确认被确认后 → 以 new FormData() 依次 append('file', this.file.raw)、('shId', this.$getShId())、('infoId', this.importInfoId)，开启全屏 $loading 遮罩（文案「正在导入，大约需2-5分钟，请耐心等待！」）后 await importInfoQuery 提交 multipart 请求。（`callId`: new__infoQueryList__c006__importInfoQuery） → 结果：响应后关闭 loading；errno !== 0 时 warning(errmsg || '导入失败') 并中止，导入弹窗保持打开、文件保留。 （`src/views/infoQuery/infoQueryList.vue#L301-L324`）
  4. 条件：仅在导入返回 errno === 0 时 → 调用 closeImportCertDialog()：清空上传组件文件列表（this.$refs['infoQueryImportUpload'].clearFiles()）、清空 importInfoId/file 并关闭弹窗；随后 getList() 刷新列表，最后提示后端返回的 errmsg。（`callId`: new__infoQueryList__c001__getInfoQueryList） → 结果：列表刷新为导入后的数据，弹窗关闭且上传状态被重置。 （`src/views/infoQuery/infoQueryList.vue#L325-L345`）

### 添加信息查询模板（`flow_add_info_query`）
- **触发入口**：`添加信息查询模板` / `@click="addInfoQuery"`（`src/views/infoQuery/infoQueryList.vue#L6`）
- **前置条件**：无（按钮无 v-if 与权限指令）
  1. 条件：无条件 → this.$router.push('/new/addInfoQuery') 跳转到新增/编辑信息查询模板页。 → 结果：离开当前列表页，进入 /new/addInfoQuery。 （`src/views/infoQuery/infoQueryList.vue#L216-L218`）

### 打开编辑信息查询弹窗（`flow_open_edit_dialog`）
- **触发入口**：`编辑` / `@click="certEdit(scope.row)"`（`src/views/infoQuery/infoQueryList.vue#L18`）
- **前置条件**：列表存在数据行（行内按钮随数据渲染，无 guard 表达式）；打开弹窗前会先请求 sortFields，即使失败也仍会打开弹窗
  1. 条件：无条件 → 用 assignFieldsMixin({target: initialUpdateForm, source: row, configs: {sortFieldId: {defaultValue: '0'}}}) 按初始表单字段把整行数据重置为 updateInfoQueryFrom（缺失字段回落到默认值，sortFieldId 缺省填 '0'）。 → 结果：updateInfoQueryFrom 得到 {id, title, note, sortFieldId} 四个字段。 （`src/views/infoQuery/infoQueryList.vue#L171-L179`, `src/common/mixin.js#L663-L690`）
  2. 条件：无条件 → await sortFields({shId: this.$getShId(), subjectId: row.id}) 拉取该信息查询模板可用的排序字段。（`callId`: new__infoQueryList__c002__sortFields） → 结果：errno === 0 时 this.sortFields = res.data || []；errno !== 0 时 warning(res.errmsg) 且 sortFields = []；请求抛异常时 warning('获取排序字段失败') 且 sortFields = []。 （`src/views/infoQuery/infoQueryList.vue#L180-L195`）
  3. 条件：无条件（即使排序字段请求失败也会执行） → 置 updateInfoQueryVis = true 打开「编辑信息查询」弹窗（标题必填、备注、排序字段三栏）。 → 结果：弹窗展示待编辑的标题/备注/排序字段；排序字段请求失败时下拉只剩「不设置排序」一项。 （`src/views/infoQuery/infoQueryList.vue#L35-L69`, `src/views/infoQuery/infoQueryList.vue#L197`）

### 取消编辑信息查询弹窗（`flow_cancel_edit`）
- **触发入口**：`取 消` / `@click="updateInfoQueryVis = false"`（`src/views/infoQuery/infoQueryList.vue#L67`）
- **前置条件**：编辑弹窗已打开
  1. 条件：无条件 → 直接置 updateInfoQueryVis = false 关闭弹窗，不发起任何请求。 → 结果：弹窗关闭，updateInfoQueryFrom 保留本次填充值（下次打开会被 certEdit 重新覆盖）。 （`src/views/infoQuery/infoQueryList.vue#L67`, `src/views/infoQuery/infoQueryList.vue#L35-L36`）

### 提交编辑信息查询（`flow_submit_edit`）
- **触发入口**：`确 定` / `@click="clickUpdateInfoQuery"`（`src/views/infoQuery/infoQueryList.vue#L64-L66`）
- **前置条件**：updateInfoQueryFrom.id 非空（为空时方法静默 return，无提示也不发包）；标题非空（为空时提示「信息查询的标题禁止为空！」并中止）；按钮带 v-prevent-re-click 防重复点击指令
  1. 条件：无条件 → 校验 id 与 title 后组装 {id, note, title, sortFieldId: this.updateInfoQueryFrom.sortFieldId || '0', shId: this.$getShId()} 并调用 updateInfoQuery。（`callId`: new__infoQueryList__c003__updateInfoQuery） → 结果：按 res.errno === 0 选择 message.success 或 message.warning，提示内容均为 res.errmsg；finally 中无条件把 updateInfoQueryVis 置 false 关闭弹窗。 （`src/views/infoQuery/infoQueryList.vue#L200-L214`）
  2. 条件：仅在 updateInfoQuery 返回 errno === 0 时 → 调用 getList() 以当前 page/size 重新拉取列表。（`callId`: new__infoQueryList__c001__getInfoQueryList） → 结果：列表与 total 刷新为修改后的数据。 （`src/views/infoQuery/infoQueryList.vue#L212`, `src/views/infoQuery/infoQueryList.vue#L146-L157`）

### 配置信息查询字段（跳转配置页）（`flow_goto_set`）
- **触发入口**：`配置` / `@click="infoQuerySet(scope.row)"`（`src/views/infoQuery/infoQueryList.vue#L19`）
- **前置条件**：列表存在数据行
  1. 条件：无条件 → this.$router.push({path: '/new/infoQuerySet', query: {formId: row.formId, infoId: row.id, title: row.title}}) 携带模板表单与信息查询 ID 跳转到配置页。 → 结果：进入「信息查询模版」配置页，字段配置由该页挂载的共享组件 xhy-form 接管。 （`src/views/infoQuery/infoQueryList.vue#L235-L244`）

### 查看/维护信息查询内容（跳转内容页）（`flow_goto_content`）
- **触发入口**：`内容` / `@click="gotoInfoList(scope.row)"`（`src/views/infoQuery/infoQueryList.vue#L20`）
- **前置条件**：列表存在数据行
  1. 条件：无条件 → this.$router.push({path: '/new/infoQueryContent', query: {formId: row.formId, infoId: row.id, title: row.title}}) 携带同样三个 query 参数跳转到内容页。 → 结果：进入「信息查询内容」页，按 formId 取字段、按 infoId 拉检索条件并查询结果。 （`src/views/infoQuery/infoQueryList.vue#L246-L255`）

### 生成并展示小程序码（`flow_wx_code`）
- **触发入口**：`小程序码` / `@click.stop="clickWxCode(scope.row)"`（`src/views/infoQuery/infoQueryList.vue#L21`）
- **前置条件**：row.id 非空（!row?.id 时静默 return）；点击使用 @click.stop，不触发行点击等其他事件
  1. 条件：无条件 → 以 {shId: this.$getShId(), path: 'package-home/pages/infoQuerySearch/infoQuerySearch', scene: `${row.id}`} 调用 getWxCode 生成小程序码。（`callId`: new__infoQueryList__c005__getWxCode） → 结果：errno !== 0 时 warning(res.errmsg) 并返回；成功时用 $alert 以 dangerouslyUseHTMLString 渲染 `<p>${row.title}</p><img src="...">`，弹窗标题「小程序码」，仅展示不可下载。 （`src/views/infoQuery/infoQueryList.vue#L257-L272`）

### 删除信息查询模板（`flow_delete_info_query`）
- **触发入口**：`删除` / `@click="infoQueryDel(scope.row)"`（`src/views/infoQuery/infoQueryList.vue#L22`）
- **前置条件**：row.id 非空（!row.id 时静默 return）；二次确认：this.$confirm('您确定要删除该信息查询吗？删除后关联数据会丢失且不可恢复，请谨慎操作！', '提示', {type: 'warning'})
  1. 条件：仅在二次确认被确认后 → await delInfoQuery({id: row.id}) 删除该信息查询模板。（`callId`: new__infoQueryList__c004__delInfoQuery） → 结果：按 res.errno === 0 提示 success 或 warning，提示内容均为 res.errmsg。 （`src/views/infoQuery/infoQueryList.vue#L220-L232`）
  2. 条件：仅在 delInfoQuery 返回 errno === 0 时 → 调用 getList() 以当前 page/size 重新拉取列表。（`callId`: new__infoQueryList__c001__getInfoQueryList） → 结果：列表与 total 刷新，被删除的模板不再出现。 （`src/views/infoQuery/infoQueryList.vue#L230-L231`）

### 翻页与切换每页条数（`flow_paging`）
- **触发入口**：`分页组件（页码 / 每页条数）` / `@size-change="handleSizeChange" @current-change="handleCurrentChange"`（`src/views/infoQuery/infoQueryList.vue#L27-L31`）
  1. 条件：无条件 → handleSizeChange(size) 设置 this.size = size 并把 page 重置为 1 后调用 getList()；handleCurrentChange(val) 设置 this.page = val 后调用 getList()。（`callId`: new__infoQueryList__c001__getInfoQueryList） → 结果：以新的 page/size 重新请求列表并覆盖 list/total。 （`src/views/infoQuery/infoQueryList.vue#L159-L168`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `new__infoQueryList__c001__getInfoQueryList` | 初始化/加载 | `GET /admin/infoApp/infoQuery/list` | `0aee7cef007b0e252191a323eb5a64972efb874b95caa7443573b5252ce048e3` | - | `src/views/infoQuery/infoQueryList.vue#L152` |
| `new__infoQueryList__c002__sortFields` | 编辑 | `GET /admin/infoApp/infoQuery/sortFields` | `35bbccc3d696e8a01856da7f358b08bc5110ec52b8ac9d9de9ee35f7793274f0` | - | `src/views/infoQuery/infoQueryList.vue#L182-L185` |
| `new__infoQueryList__c003__updateInfoQuery` | 确 定 | `POST /admin/infoApp/infoQuery/update` | `b922b395a19b877fde25359c108ce2c2f5c1207dc67a4f04a739a64bb1983425` | if(!this.updateInfoQueryFrom.id) return; ; if (!this.updateInfoQueryFrom.title) return this.$message.warning('信息查询的标题禁止为空！'); | `src/views/infoQuery/infoQueryList.vue#L210` |
| `new__infoQueryList__c004__delInfoQuery` | 删除 | `POST /admin/infoApp/infoQuery/delete` | `3ec480373047b1081e0538bd72199e456fd30b2aee255083a50fb04623c315b3` | if (!row.id) return; | `src/views/infoQuery/infoQueryList.vue#L229` |
| `new__infoQueryList__c005__getWxCode` | 小程序码 | `GET /admin/sms/getWxCode` | `cf4199b7538c2d3e3e9db44ade012b78f75e4f9805bc81903dc8a9619da243c8` | if (!row?.id) return; | `src/views/infoQuery/infoQueryList.vue#L260-L264` |
| `new__infoQueryList__c006__importInfoQuery` | 开始导入 | `POST /admin/infoApp/infoQuery/importInfo` | `9ed8a3595c050dd810ec2301e2b7198f2b2f74ba2f738cff37aa27033f1cdb6a` | - | `src/views/infoQuery/infoQueryList.vue#L321` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `new__infoQueryList__c001__getInfoQueryList` | `data.list` | `list` | 是 | - | `src/views/infoQuery/infoQueryList.vue#L154` |
| `new__infoQueryList__c001__getInfoQueryList` | `data.total` | `total` | 是 | - | `src/views/infoQuery/infoQueryList.vue#L155` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `new__addInfoQuery`（参数：无，`src/views/infoQuery/infoQueryList.vue#L217`）
  - `push` → `new__infoQuerySet`（参数：formId, infoId, title，`src/views/infoQuery/infoQueryList.vue#L236-L243`）
  - `push` → `new__infoQueryContent`（参数：formId, infoId, title，`src/views/infoQuery/infoQueryList.vue#L247-L254`）

## 七、副作用与异常边界

- **[vuex_write]** `Vuex:pageCommonState`：pageStateMixin 的 beforeDestroy 在离开本路由时，按 needSetDataKeyMixin 声明的 ['page','size'] 组装对象并以 this.currentRouteName（$route.fullPath）为 key commit PAGE_COMMON_STATE，供下次进入时回填分页。（`src/common/pageStateMixin.js#L22-L28`, `src/common/pageStateMixin.js#L35-L39`, `src/views/infoQuery/infoQueryList.vue#L142`）
- **[route_navigation]** `new__addInfoQuery`：点击「添加信息查询模板」执行 this.$router.push('/new/addInfoQuery')。（`src/views/infoQuery/infoQueryList.vue#L216-L218`）
- **[route_navigation]** `new__infoQuerySet`：点击行内「配置」执行 this.$router.push({path: '/new/infoQuerySet', query: {formId, infoId, title}})。（`src/views/infoQuery/infoQueryList.vue#L235-L244`）
- **[route_navigation]** `new__infoQueryContent`：点击行内「内容」执行 this.$router.push({path: '/new/infoQueryContent', query: {formId, infoId, title}})。（`src/views/infoQuery/infoQueryList.vue#L246-L255`）
- **[other]** `el-upload 本地文件队列（infoQueryImportUpload）`：导入弹窗的 el-upload 设置 :auto-upload="false"，选中的文件仅保存在 this.file，由「开始导入」手工组装 FormData 提交；关闭弹窗时 clearFiles() 清空本地队列。（`src/views/infoQuery/infoQueryList.vue#L90-L94`, `src/views/infoQuery/infoQueryList.vue#L336-L345`）

- **边界/异常**：脚本中保留的 getInfoQueryExcel() 方法 → 该方法方法体为空，模板里对应的「excel模板」按钮已整段注释（第 85 行），属于无入口、不可达的死代码，点击不到。（`src/views/infoQuery/infoQueryList.vue#L278-L280`, `src/views/infoQuery/infoQueryList.vue#L77-L86`）
- **边界/异常**：certEdit 中 sortFields 返回 errno !== 0 或请求抛异常 → 分别提示 res.errmsg 或「获取排序字段失败」，sortFields 置为 []，但随后仍会打开编辑弹窗，排序字段下拉只剩「不设置排序」。（`src/views/infoQuery/infoQueryList.vue#L180-L197`）
- **边界/异常**：clickUpdateInfoQuery 时 updateInfoQueryFrom.id 为空 → 直接 return，无任何提示、也不发包（弹窗保持打开状态）。（`src/views/infoQuery/infoQueryList.vue#L201`）
- **边界/异常**：标题为空时点击「确 定」 → 提示「信息查询的标题禁止为空！」，不组装参数、不发起 /admin/infoApp/infoQuery/update 请求，弹窗保持打开。（`src/views/infoQuery/infoQueryList.vue#L202`）
- **边界/异常**：updateInfoQuery 返回 errno !== 0 → message.warning(res.errmsg) 提示失败，但 finally 仍把 updateInfoQueryVis 置 false 关闭弹窗，且不刷新列表。（`src/views/infoQuery/infoQueryList.vue#L210-L213`）
- **边界/异常**：updateInfoQuery 在技术层失败（网络错误 / HTTP 非 200，Promise reject） → http.json 的 Promise reject，.then 内的提示被跳过、.finally 仍把 updateInfoQueryVis 置 false 关闭弹窗；该方法未接 .catch，rejection 冒泡为未捕获的 Promise rejection（axios 响应拦截器已先提示「后台不能连接，请检查网络或联系协会易系统管理员」），列表不刷新。（`src/views/infoQuery/infoQueryList.vue#L210-L213`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：infoQueryDel 的 $confirm 被取消 → 方法未包裹 try/catch，await this.$confirm 的 reject 直接冒泡为未捕获的 Promise rejection（控制台报错），不发起 delInfoQuery、不刷新列表。（`src/views/infoQuery/infoQueryList.vue#L220-L229`）
- **边界/异常**：clickWxCode 时 row.id 缺失或 getWxCode 返回 errno !== 0 → row.id 缺失时静默 return；errno !== 0 时 warning(res.errmsg) 并返回，不弹二维码。（`src/views/infoQuery/infoQueryList.vue#L257-L266`）
- **边界/异常**：beginImportInfoQuery 未选择文件、取消二次确认或请求抛异常 → 未选文件提示「请选择上传文件!」；取消确认则 return 不导入；importInfoQuery 抛异常时 catch 只关闭 loading 遮罩，本方法不再额外提示（网络/HTTP 类失败的提示来自 axios 响应拦截器统一弹出的「后台不能连接，请检查网络或联系协会易系统管理员」）。（`src/views/infoQuery/infoQueryList.vue#L301-L307`, `src/views/infoQuery/infoQueryList.vue#L330-L332`）

## 八、待核实项与不确定性

- **[other]**（`refId=None`）：「配置」「内容」两个跳转都用 row.formId 作为目标页 query.formId，但本页对列表接口只消费 data.list 与 data.total，源码未对 row.formId 做任何判空或提示；formId 由后端列表接口隐式返回，行数据缺失 formId 时目标页会收到 undefined。（`src/views/infoQuery/infoQueryList.vue#L239-L242`, `src/views/infoQuery/infoQueryList.vue#L250-L252`）
- **[runtime_dependent]**（`refId=None`）：pageStateMixin 会从 Vuex pageCommonState（key 为 $route.fullPath）还原 page/size，因此首屏页码不一定是 1，取决于上次离开本页时的分页状态与 store 是否被重置。（`src/common/pageStateMixin.js#L10-L20`）
- **[other]**（`refId=None`）：导入进度提示为固定文案「正在导入，大约需2-5分钟」，前端没有进度轮询或取消能力，实际耗时完全由 /admin/infoApp/infoQuery/importInfo 决定。（`src/views/infoQuery/infoQueryList.vue#L312-L320`）
