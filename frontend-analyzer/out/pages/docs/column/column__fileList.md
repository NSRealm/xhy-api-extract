# `/column/fileList` — 平台版块 > 重要文件

- **`pageId`**：`column__fileList` · **菜单域**：`column` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/column/file/fileList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2805-L2812`

## 一、页面概览

「重要文件」页（/column/fileList）位于「平台版块 -> 重要文件」，是协会官网/小程序重要文件资料的上传与维护页。路由表未声明 meta.hidden，左侧菜单显隐仍由 permission.js 按后端返回的菜单路径重算，登录态之外不额外拦截 URL 直达。首屏在 created 中调用 GET /admin/file/manage/list 拉取分页列表并显示「文件数量：total」；页面提供一个新增/编辑弹窗（文件直传 COS + 文件名编辑，分别落到 /admin/file/manage/create 与 /admin/file/manage/update）、下载（走 XMLHttpRequest + file-saver 本地另存）与删除（二次确认后调 POST /admin/file/manage/delete 并按 delUpdatePage 回退页码）。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「平台版块 -> 重要文件」进入 /column/fileList（该子菜单是否显示取决于后端返回的菜单路径）；已登录用户也可直接在浏览器地址栏访问该地址。
- **URL 参数**：本路由不读取任何 query / params 参数（源码无 $route.query、$route.params 访问，contract 的 queryParamsRead / routeParamsRead 均为空）；分页仅由页内 page / size 两个 data 字段驱动

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/column/fileList`） · 静态隐藏：`False`
- 路由表（src/router/index.js 第 2805-2812 行）只声明 meta: { title: '重要文件' }，没有 hidden 标记（staticHidden 为 false），也没有 meta.adminPerm，且不在 permission.js 硬编码隐藏名单内（hardcodedHiddenOverrides 为空）
- permission.js 第 42-44 行按 child.meta.hidden = child.meta.adminPerm ? (getCurrentAdminLevel() < child.meta.adminPerm || !!child.meta.hidden) : !checkPathExistence(role, route[i].path, path) 重算：本路由无 adminPerm，因此走 !checkPathExistence(...) 分支——后端返回的菜单数据（res.path）包含 /column/fileList 时左侧菜单显示该项，未返回时隐藏
- 一级分组「平台版块」（path: '/column'，第 2716-2727 行）的 hidden 由子级是否还有可见项决定（第 45 行置 hidden = false、第 49 行回写），故本路由显隐会连带影响该分组展示

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 第 135 行 whiteList 的放行名单内：该名单仅含 '/printf'、'/certAutoForNode'、'/member-view-iframe'、'/audit-user-iframe'、'/subFormList'，不含 /column/fileList，因此会执行第 158 行之后的登录态校验
- 登录态校验（第 160-168 行）：!getShId() || !getAdminId() || !getAuthorization() 成立时重定向至 /login（localStorage 中 hiddenXhy === '1' 时附带 query.type = 1）
- 登录后由 loadChamberRoutes 依据 ChamberDetail 返回的 res.path 生成动态路由并 router.addRoutes 全量注册；beforeEach（第 170-178 行）只在 to.matched 中存在 meta.adminPerm 且 getCurrentAdminLevel() < 该值时重定向 /dashboard/home，本路由无 adminPerm，故后端菜单是否下发该路径都不影响该地址的直达访问（菜单路径只决定第一层显隐）
- 标准版（chamberDetail.productId * 1 === 0）会先执行 proRouter(addRouter) 做物理裁剪（第 103 行），但黑名单 productNot 是空数组（第 11 行），当前对任何路由都不产生裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部「文件数量：{{ total }}」（第 5 行）实时显示列表总数，随每次 getList 应答更新
- 「添加文件」按钮（第 9 行）无 v-if / :disabled 条件，任何可进入本页的管理员均可见可点
- 行操作「编辑」「下载」「删除」（第 35-37 行）逐行固定渲染，无权限、状态或 disabled 条件
- 「文件大小」列通过 showFileSize(scope.row.fileSize) 换算为 KB 展示，size 为空时返回 '0'，否则 Math.ceil(size / 1024) 并做千分位格式化（第 24-28、215-222 行）
- 新增/编辑弹窗标题随 fileForm.id 切换：:title="fileForm.id ? '编辑文件' : '添加文件'"；文件名区域用 v-if="fileForm.fileUrl || fileForm.id" 决定显示已有「文件名.扩展名」还是「请上传文件」（第 50-59 行）
- 「确 定」按钮带 v-preventReClick 指令防重复点击（第 80 行）；「取 消」只把 fileVis 置 false 关闭弹窗（第 81 行）
- 「文件名」输入框为 textarea、maxlength='50' 且 show-word-limit（第 71-76 行）；el-upload 的 :accept 限定为 .doc,.docx,.ppt,.pptx,.xls,.xlsx,.pdf 等（第 119 行）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：本页存在 4 处前端接口调用，但均未匹配到后端契约路由，暂无法基于后端契约断言服务端鉴权策略。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 中直接调用 getList()：组装 page、size、shId（this.$getShId()）三个参数，并仅在 this.fileName 为真值时追加 fileName，然后请求 GET /admin/file/manage/list。（覆盖 `callId`: column__fileList__c001__fileList）；结果：应答按 res.list / res.total 回填 list 与 total（顶部「文件数量」随之更新）并渲染 el-table；应答 errno !== 0 时只 toast 提示、不覆盖列表。注意 data 里的 fileName 恒为空串（模板中没有绑定它的输入控件），因此该过滤参数实际上从未随请求发出。 （证据：`src/views/column/file/fileList.vue#L147-L149`, `src/views/column/file/fileList.vue#L152-L166`, `src/views/column/file/fileList.vue#L123`, `src/api/file.js#L3-L5`）

## 四、用户核心交互流

### 上传并新增重要文件（`flow_add_file`）
- **触发入口**：`添加文件` / `@click="update()"`（`src/views/column/file/fileList.vue#L9`）
- **前置条件**：「添加文件」按钮常显，无 v-if / :disabled 条件
  1. 条件：无条件 → update() 以默认形参 row = {} 调用：把 fileForm.id、fileUrl、fileExt、fileName、fileSize 全部写成空串，再置 fileVis = true 打开弹窗；因 fileForm.id 为空，弹窗标题是「添加文件」，文件名区域显示「请上传文件」。 → 结果：弹窗以全新空表单打开。 （`src/views/column/file/fileList.vue#L172-L180`, `src/views/column/file/fileList.vue#L50-L59`）
  2. 条件：在弹窗内选择文件（el-upload 绑定 :before-upload / :http-request / :on-success，第 63-67 行） → beforeUpload(file) 先取最后一个 '.' 之后的扩展名做白名单校验：!fileExtMap[fileExt] 时 $message.warning('抱歉，暂不支持该文件类型的上传！') 并 return false 阻断上传；通过后预填 fileForm.fileSize、fileName（去掉扩展名）、fileExt。 → 结果：非白名单扩展名被拦在上传之前；白名单文件先拿到文件名、扩展名与大小。 （`src/views/column/file/fileList.vue#L201-L213`, `src/views/column/file/fileList.vue#L92-L100`）
  3. 条件：仅在 beforeUpload 未返回 false（扩展名在白名单内） → el-upload 的 :http-request 指向 httpRequestCos，调用 cosUploadFileObj({ filePath: file, typeName: 'file', type: '' }) 把文件直传 COS；成功后 onSuccess(res) 进入 uploadSuccess，把 fileForm.fileUrl 置为 COS 返回地址，并再次用 file.name / file.size 回填 fileName、fileExt、fileSize。 → 结果：文件实体存放在 COS，表单持有 fileUrl；但 fileUrl 未在 data() 中声明、属非响应式属性，且 uploadSuccess 只是重复写入与 beforeUpload 相同的 fileName / fileExt / fileSize，通常不会触发重渲染，因此「请上传文件」到「文件名.扩展名」的文本切换一般不会在成功回调里立即发生，要等其它响应式字段变化（如在文件名输入框里继续编辑）后才刷新。 （`src/views/column/file/fileList.vue#L182-L199`, `src/api/cos.js#L39`）
  4. 条件：点击「确 定」触发 save()（按钮带 v-preventReClick 防重复提交） → save() 用 FormData 组装 fileUrl / fileName / fileExt / fileSize / shId（id 存在时才追加 id），先做两道前置校验：!fileUrl → warning('请上传文件！')、!fileName → warning('请输入文件名！')；通过后按 let api = id ? fileUpdate : fileCreate 取值——此处 id 为空，走 POST /admin/file/manage/create（http.upload multipart 提交）。（`callId`: column__fileList__c002__fileCreate） → 结果：$message[res.errno === 0 ? 'success' : 'warning'](res.errmsg)：成功则关闭弹窗并刷新列表，失败只提示、弹窗保持打开。 （`src/views/column/file/fileList.vue#L224-L245`, `src/views/column/file/fileList.vue#L80`, `src/api/file.js#L7-L9`）
  5. 条件：仅在 fileCreate 返回 res.errno === 0 时 → save() 内调用 this.getList() 重新请求 GET /admin/file/manage/list（page / size / shId）。（`callId`: column__fileList__c001__fileList） → 结果：列表与顶部「文件数量」total 同步刷新；save() 不会把 page 复位到第 1 页，新文件是否落在当前页取决于后端排序。 （`src/views/column/file/fileList.vue#L238-L244`, `src/views/column/file/fileList.vue#L152-L166`）

### 编辑已有文件信息（`flow_edit_file`）
- **触发入口**：`编辑` / `@click="update(scope.row)"`（`src/views/column/file/fileList.vue#L35`）
- **前置条件**：该行存在于当前列表中（行数据来自 /admin/file/manage/list）
  1. 条件：无条件 → update(scope.row) 把该行的 id、fileUrl、fileExt、fileName、fileSize 依次写入 fileForm，然后 fileVis = true 打开弹窗；因 fileForm.id 为真值，标题变为「编辑文件」，文件名区域因 v-if="fileForm.fileUrl || fileForm.id" 直接显示已有文件。 → 结果：弹窗以编辑态打开并带出该行全部文件信息。 （`src/views/column/file/fileList.vue#L172-L180`, `src/views/column/file/fileList.vue#L50-L58`）
  2. 条件：修改「文件名」文本域（maxlength='50'，show-word-limit） → watch 监听 'fileForm.fileName'，每次赋值都执行 this.fileForm.fileName = val.replace(/\./g, '')，把用户输入里的英文句点全部剔除。 → 结果：文件名中不会残留句点，避免与 fileExt 重复拼出 ...docx.docx 之类的文件名。 （`src/views/column/file/fileList.vue#L141-L145`, `src/views/column/file/fileList.vue#L71-L76`）
  3. 条件：点击「确 定」触发 save()，且 fileUrl 与 fileName 均非空 → save() 中 id 为真值，let api = id ? fileUpdate : fileCreate 取到 fileUpdate，以 FormData（含 id）提交 POST /admin/file/manage/update（http.upload multipart）；若不更换文件则沿用原有 fileUrl。（`callId`: column__fileList__c003__fileUpdate） → 结果：按 res.errno 弹 success 或 warning(res.errmsg)，失败时弹窗保持打开。 （`src/views/column/file/fileList.vue#L224-L245`, `src/api/file.js#L15-L17`）
  4. 条件：仅在 fileUpdate 返回 res.errno === 0 时 → save() 内调用 this.getList() 重新请求 GET /admin/file/manage/list。（`callId`: column__fileList__c001__fileList） → 结果：列表刷新并展示修改后的文件名等信息。 （`src/views/column/file/fileList.vue#L240-L243`）

### 下载重要文件到本地（`flow_download`）
- **触发入口**：`下载` / `@click="download(scope.row)"`（`src/views/column/file/fileList.vue#L36`）
- **前置条件**：该行存在；该行 fileUrl 非空且 fileExt 属于 fileExtMap 的七种类型之一，否则被守卫拦下
  1. 条件：无条件（先执行两道守卫） → download({ fileUrl, fileName, fileExt })：!fileUrl 时 $message.warning('文件丢失，无法下载！') 直接返回；fileExt 不在 fileExtMap 内时进入 if (!fileExtMap[fileExt]) 分支——其中 if (false) {…} 是死代码（被注释掉的原生 a[download] 方案），实际执行 else 分支 warning('抱歉，暂不支持该文件的下载！') 并返回。 → 结果：只允许 xls / xlsx / doc / docx / pdf / ppt / pptx 七类文件下载，其它类型仅提示不下载。 （`src/views/column/file/fileList.vue#L247-L272`, `src/views/column/file/fileList.vue#L92-L100`）
  2. 条件：仅在 fileUrl 非空且 fileExt 命中 fileExtMap 时 → 调用模块内私有函数 downloadFile(fileUrl, fileName, fileExt)：用 XMLHttpRequest 以 GET 方式请求 COS 文件地址、responseType = 'blob'，onload 时以 fileExtMap[fileExt] 作为 Blob type 构造 Blob，再调 FileSave.saveAs(file, name) 触发浏览器另存。 → 结果：另存文件名直接取原始 fileName（downloadFile 只把 fileName 传给 FileSave.saveAs，源码未把 .fileExt 拼回，正常数据下保存的文件不带扩展名），整个过程直连 COS，不经过 /admin 下载接口。 （`src/views/column/file/fileList.vue#L101-L112`, `src/views/column/file/fileList.vue#L271`）

### 删除重要文件（`flow_delete`）
- **触发入口**：`删除` / `@click="del(scope.row)"`（`src/views/column/file/fileList.vue#L37`）
- **前置条件**：row.id 非空，否则 del 首行 if (!row.id) return 静默返回
  1. 条件：仅在 row.id 为真值时 → await this.$confirm('您确定要删除吗？删除后关联数据会丢失且不可恢复，请谨慎操作！', '提示', { type: 'warning' }) 弹出二次确认；用户点取消时 Promise reject，被外层 try/catch 静默吞掉，既不发请求也不提示。 → 结果：必须显式确认才会真正删除，取消操作无任何副作用。 （`src/views/column/file/fileList.vue#L274-L288`）
  2. 条件：用户点击确认 → await fileDelete({ fileId: row.id }) 发起 POST /admin/file/manage/delete（application/x-www-form-urlencoded），随后按 res.errno 弹 success / warning(res.errmsg)。（`callId`: column__fileList__c004__fileDelete） → 结果：后端删除该文件记录并返回 errno / errmsg。 （`src/views/column/file/fileList.vue#L280-L281`, `src/api/file.js#L11-L13`）
  3. 条件：仅在 fileDelete 返回 res.errno === 0 时 → 先用 this.page = this.delUpdatePage({ oldPage: this.page, data: this.list }) 计算删除后的页码（全局混合 commonMixins 中实现为 data.length <= sum && oldPage > 1 ? oldPage - 1 : oldPage，sum 默认 1），再调用 getList() 重新请求 GET /admin/file/manage/list。（`callId`: column__fileList__c001__fileList） → 结果：列表刷新；若删掉的是当前页最后一条且当前不在第 1 页，页码自动回退一页而不是停留在空页。 （`src/views/column/file/fileList.vue#L282-L285`, `src/common/mixins/commonMixins.js#L67-L73`）

### 翻页与切换每页条数（`flow_pagination`）
- **触发入口**：`底部分页器（total, sizes, prev, pager, next）` / `@current-change="getList" 与 @size-change="search"`（`src/views/column/file/fileList.vue#L43-L47`）
- **前置条件**：列表接口已返回 total（首次应答后分页器才有可翻页的总数）
  1. 条件：点击页码或上一页/下一页（current-change） → 直接调用 getList()，用当前 page / size / shId 重新请求 GET /admin/file/manage/list（page 由 :current-page.sync 同步）。（`callId`: column__fileList__c001__fileList） → 结果：列表切换到目标页，序号列按 scope.$index + 1 + (page - 1) * size 重新编号。 （`src/views/column/file/fileList.vue#L14-L18`, `src/views/column/file/fileList.vue#L43-L47`, `src/views/column/file/fileList.vue#L152-L166`）
  2. 条件：切换每页条数（size-change） → 绑定的是 search()，而 search() 方法体为空（第 168-170 行）：:size.sync 会把新的 size 写回 data，但不会触发任何请求；需要再点一次页码（触发 current-change → getList）才会按新条数加载。 → 结果：仅切换每页条数时列表不会自动刷新（源码现状），这是本页的真实行为而非缺陷描述。 （`src/views/column/file/fileList.vue#L43-L47`, `src/views/column/file/fileList.vue#L168-L170`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `column__fileList__c001__fileList` | 初始化/加载 | `GET /admin/file/manage/list` | `UNMATCHED_FRONTEND_ONLY` | - | `src/views/column/file/fileList.vue#L160` |
| `column__fileList__c002__fileCreate` | 确 定 | `POST /admin/file/manage/create` | `UNMATCHED_FRONTEND_ONLY` | else of if (id) | `src/views/column/file/fileList.vue#L238` |
| `column__fileList__c003__fileUpdate` | 确 定 | `POST /admin/file/manage/update` | `UNMATCHED_FRONTEND_ONLY` | if (id) | `src/views/column/file/fileList.vue#L238` |
| `column__fileList__c004__fileDelete` | 删除 | `POST /admin/file/manage/delete` | `UNMATCHED_FRONTEND_ONLY` | if (!row.id) return; | `src/views/column/file/fileList.vue#L280` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `column__fileList__c001__fileList` | `data.list` | `list` | 是 | - | `src/views/column/file/fileList.vue#L163` |
| `column__fileList__c001__fileList` | `data.total` | `total` | 是 | - | `src/views/column/file/fileList.vue#L164` |

## 六、共享组件与跨页跳转


## 七、副作用与异常边界

- **[file_upload_cos]** `src/api/cos.js#cosUploadFileObj`：弹窗内的上传走 el-upload 的 :http-request="httpRequestCos"，以 { filePath: file, typeName: 'file', type: '' } 直传 COS，成功回调把 COS 地址写进 fileForm.fileUrl；该调用不在页面契约的 apiCalls 清单内。（`src/views/column/file/fileList.vue#L182-L190`, `src/views/column/file/fileList.vue#L63-L67`）
- **[file_export]** `file-saver:FileSave.saveAs`：下载不使用 /admin 下载接口，而是 XMLHttpRequest 取 blob 后由 FileSave.saveAs(file, name) 触发本地另存，Blob 的 MIME 类型取自 fileExtMap[fileExt]。（`src/views/column/file/fileList.vue#L101-L112`, `src/views/column/file/fileList.vue#L271`）
- **[api_mutation]** `/admin/file/manage/create 与 /admin/file/manage/update`：save() 按 fileForm.id 是否存在分别调用 fileCreate / fileUpdate，两者均为 http.upload（multipart FormData），提交 fileUrl / fileName / fileExt / fileSize / shId（编辑时另带 id）。（`src/views/column/file/fileList.vue#L224-L244`, `src/api/file.js#L7-L17`）
- **[api_mutation]** `/admin/file/manage/delete`：删除经 $confirm 确认后调用 fileDelete({ fileId: row.id })，成功才刷新列表并调整页码。（`src/views/column/file/fileList.vue#L274-L285`, `src/api/file.js#L11-L13`）

- **边界/异常**：/admin/file/manage/list 返回 res.errno !== 0 → if (res.errno !== 0) return this.$message.warning(res.errmsg) 直接返回，本次不回填 list / total，列表保持上一次的数据。（`src/views/column/file/fileList.vue#L160-L165`）
- **边界/异常**：期望通过文件名过滤查询文件 → data 中的 fileName 初始为空串，模板里没有任何绑定 fileName 的输入控件，「添加文件」弹窗的文件名输入框绑定的是 fileForm.fileName 而非它；因此 getList 中 if (this.fileName) params.fileName = this.fileName 恒不成立，请求实际只带 page / size / shId，本页不提供文件名搜索能力。（`src/views/column/file/fileList.vue#L121-L126`, `src/views/column/file/fileList.vue#L158`, `src/views/column/file/fileList.vue#L3-L11`）
- **边界/异常**：只切换每页条数后观察列表 → @size-change 绑定的 search() 方法体为空，size 虽被 :page-size.sync 更新但不会重新请求，列表仍是旧条数与旧数据，需再触发一次翻页才会生效。（`src/views/column/file/fileList.vue#L43-L47`, `src/views/column/file/fileList.vue#L168-L170`）
- **边界/异常**：上传扩展名不属于 xls/xlsx/doc/docx/pdf/ppt/pptx 的文件 → beforeUpload 返回 false 阻断上传，并提示「抱歉，暂不支持该文件类型的上传！」；fileSize / fileName / fileExt 不会被预填。（`src/views/column/file/fileList.vue#L201-L213`, `src/views/column/file/fileList.vue#L92-L100`）
- **边界/异常**：点击「确 定」时尚未上传文件或未填文件名 → save() 先 !fileUrl → warning('请上传文件！') 返回，再 !fileName → warning('请输入文件名！') 返回，均不发起请求、弹窗保持打开。（`src/views/column/file/fileList.vue#L224-L228`）
- **边界/异常**：下载 fileUrl 为空或扩展名不在白名单的文件 → 分别提示「文件丢失，无法下载！」与「抱歉，暂不支持该文件的下载！」并返回；其中 if (false) {…} 包裹的原生 a[download] 下载代码是不可达死代码，永远走 else 分支提示。（`src/views/column/file/fileList.vue#L247-L272`）
- **边界/异常**：删除时在 $confirm 弹窗点「取消」 → $confirm 的 reject 被 del() 外层 try/catch 静默捕获（catch 内只有 //TODO handle the exception 注释），既不提示也不发请求，页面状态无任何变化。同一个 try/catch 也会吞掉 fileDelete 的网络/HTTP 层 reject（业务 errno 非 0 仍会 resolve 并弹 warning）：此时页面自身不再提示、页码与列表都不变，只有全局 Axios 响应拦截器弹「后台不能连接…」。（`src/views/column/file/fileList.vue#L274-L290`）
- **边界/异常**：删除当前页最后一条记录且当前页码 > 1 → delUpdatePage({ oldPage: this.page, data: this.list }) 在 data.length <= sum && oldPage > 1 时返回 oldPage - 1，随后 getList 按回退后的页码请求，避免停留在已被删空的页。（`src/common/mixins/commonMixins.js#L67-L73`, `src/views/column/file/fileList.vue#L283-L285`）
- **边界/异常**：编辑态回显文件名（fileForm.fileUrl 未在 data() 中声明） → data 里的 fileForm 只声明了 id / file / fileExt / fileName / fileSize，update() 通过 this.fileForm.fileUrl = row.fileUrl || '' 动态新增该属性（Vue 2 下非响应式）；实际回显依赖同时被赋值的响应式 id 与 fileVis 置 true 引起的重渲染，所以改名/清空 fileUrl 时该字段不会独立触发视图更新。（`src/views/column/file/fileList.vue#L128-L134`, `src/views/column/file/fileList.vue#L172-L180`）
- **边界/异常**：列表请求或保存请求出现网络/HTTP 异常（http.get / http.upload 只在这种情况下 reject，业务 errno 非 0 仍会 resolve） → getList() 的 fileList(params).then(...) 与 save() 的 api(params).then(...) 都没有 catch：网络异常时页面自身不弹提示、列表/弹窗状态不变化，只有全局 Axios 响应拦截器弹「后台不能连接，请检查网络或联系协会易系统管理员」，且该 promise 处于未捕获 rejection 状态；业务 errno 非 0 时仍按 resolve 处理并弹 warning(res.errmsg)。（`src/views/column/file/fileList.vue#L160-L165`, `src/views/column/file/fileList.vue#L238-L244`, `src/plugins/axios.js#L177-L195`）

## 八、待核实项与不确定性

- **[parse_partial]**（`refId=None`）：弹窗内文件上传另走 src/api/cos.js#cosUploadFileObj 直传对象存储，不属于业务 REST 契约路由。（`src/views/column/file/fileList.vue#L88-L90`, `src/views/column/file/fileList.vue#L237-L244`, `src/api/file.js#L7-L17`）
- **[other]**（`refId=None`）：契约中本页 matchedBackendRouteCount 为 0（4 条已登记接口均为 UNMATCHED_FRONTEND_ONLY），故 backendAuthSummary 记为 null，无法基于后端路由契约断言服务端鉴权级别；仅从前端发送层看，全局 Axios 拦截器会为请求注入 Authorization: Bearer 头，其中 get / post / json 分支还会携带 shId / branchId 并加 sign=md5(签名串) 与 signTimeStamp，而 fileCreate / fileUpdate 走 http.upload 的 multipart 分支，只带 Authorization 与 FormData，不附加 sign / signTimeStamp 头。（`src/plugins/axios.js#L46-L76`, `src/api/file.js#L1-L5`）
