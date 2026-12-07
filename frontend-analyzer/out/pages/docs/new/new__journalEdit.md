# `/new/journalEdit` — 信息发布 > 编辑电子会刊

- **`pageId`**：`new__journalEdit` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/publish/journal/journalEdit.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L572-L580`

## 一、页面概览

「编辑电子会刊」页（/new/journalEdit）位于「信息发布 -> 编辑电子会刊」，是电子会刊的新增/编辑表单页：左侧填写会刊标题、发布时间、会刊配图、会刊 PDF、会刊分类与阅读权限，右侧用 iframe 预览已上传的 PDF。本路由静态声明了隐藏标记，左侧菜单显隐由后端 res.path 在运行时重算，但已登录管理员可直接通过 URL 直达，无 adminPerm 级别限制。首屏在 created 中同步发起三个请求（均未 await、异步并发完成），按源码顺序为：会刊详情 /admin/periodical/getDetail（仅带 id 的编辑态）→ 阅读权限字典 /admin/specialFile/roleCodes → 分类字典 /admin/classification/getList；核心能力为 COS 上传配图/PDF、pdfjs 自动生成 PDF 首页封面、保存/发布（/admin/periodical/updatePeriodical 或 /admin/periodical/addPeriodical）、下载已上传 PDF，以及返回列表页 new__journalList。

## 二、四层权限与入口约束

- **访问入口**：主要入口是左侧导航「信息发布 -> 电子会刊」列表页（new__journalList）行内「编辑」按钮携带 query.id 进入编辑态，以及列表页「添加会刊」按钮不带参数进入新增态；路由本身声明了隐藏标记，通常不作为独立菜单项直接点击。
- **URL 参数**：id=会刊ID（`this.$route.query.id`，由 new__journalList 的 editJournal 以 `{ path: '/new/journalEdit', query: { id: row.id } }` 携带；为空即为新增态）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/journalEdit`） · 静态隐藏：`True`
- 路由静态声明了隐藏标记（src/router/index.js 中 meta 为 `{ title: '编辑电子会刊', hidden: true }`，即 staticHidden 为真），且未配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内
- 运行时由 permission.js 的 getAddRoute 第 42–44 行重算 child.meta.hidden：本路由无 adminPerm 时取 `!checkPathExistence(role, route[i].path, path)`，即后端返回的 res.path 包含 /new/journalEdit 时左侧菜单显示、未返回时隐藏，且该重算只影响左侧导航树，不影响路由注册

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 内：permission.js 第 158 行 `if (whiteList.includes(to.path)) return next()` 对本路由不成立，未登录（shId/adminId/Authorization 任一缺失）时第 160–168 行执行 `next({ path: '/login' })` 重定向到登录页
- 登录后动态路由通过 addRoutes 全量注册，beforeEach 只在 to.matched 命中带 meta.adminPerm 的路由且 `getCurrentAdminLevel() < hardPermRoute.meta.adminPerm` 时回 /dashboard/home（第 170–177 行）；本路由无 adminPerm 级别限制、无 proRouter 物理裁剪，因此已登录管理员可直接访问 /new/journalEdit，后端菜单路径只参与第一层菜单显隐计算

### 2.3 页内控件门控（`uiElementGuards`）
- 「保存」按钮仅在 `v-if="!query.publishStatus"` 成立时渲染（data 中 query.publishStatus 默认 1，新增态不请求详情因此不渲染「保存」、只能「发布」；编辑态由详情回填决定，回填出 0/空/缺失即出现「保存」，回填 1 时只剩「发布」）；「发布」「返 回」两个按钮无条件渲染，保存/发布按钮的 :loading 绑定 isLoading
- 会刊配图区三分支：`v-if="query.thumbImg"` 显示 el-image（`:src="query.thumbImg | cosW(100)"`，点击可预览大图），`v-else-if="isGeneratingCover"` 显示「生成中...」，其余显示「暂无」；右侧「上传」按钮（accept="image/jpg"）始终可见
- 会刊文件区：`v-if="query.resourcePath"` 显示「已上传（点击下载）」文本按钮，`v-else` 显示「请上传pdf文件」；「上传pdf」按钮（accept="application/pdf"）始终可见
- 右侧 PDF 预览 iframe 仅在 `v-if="query.resourcePath"` 成立时渲染，源码注释说明该 v-if 用于修复 firefox 动态替换 src 后二次加载 iframe 被推入路由栈顶、影响 router.go 的问题
- 发布时间选择器绑定 `:pickerOptions="pickerOptionsToday"`（来自本地 mixin 的 disabledDate：`formatDateTime(v) > formatDateTime(new Date())` 即禁止选择晚于当前时刻的时间），format 与 value-format 均为 yyyy-MM-dd HH:mm:ss
- 会刊标题 el-input 限制 maxlength="64"、minlength="2"；会刊分类下拉 clearable 且 placeholder 为「请选择的分类，可留空」；「阅读权限」el-form-item 带 class="required"（该 class 仅为样式，submitPublish 只校验标题/发布时间/配图/PDF 四项，未校验 roleCode，清空后仍可提交），选项来自 roleCodeList，query.roleCode 默认 5

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 5 条被匹配的 xhy-api 后端接口（GET /admin/specialFile/roleCodes、GET /admin/periodical/getDetail、POST /admin/periodical/updatePeriodical、POST /admin/periodical/addPeriodical、GET /admin/classification/getList）均受 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 的 Bearer Token 身份校验；全局 Axios 封装自动注入 shId/branchId 并附加 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 读取 `this.$route.query.id` 赋给 this.id，并按 `window.innerHeight - 280` 计算左右两栏容器的高度基准 initialFrameHeight（模板中 `initialFrameHeight + 105` 同时用于左侧表单区与右侧 PDF 预览区）；随后以 `this.id && this.requestDetail()` 决定是否加载会刊详情。；结果：完成编辑/新增模式判定：this.id 非空即编辑已有会刊，为空即新增会刊。 （证据：`src/views/publish/journal/journalEdit.vue#L178-L182`, `src/views/publish/journal/journalEdit.vue#L5`, `src/views/publish/journal/journalEdit.vue#L95`）
2. **[created]** 条件：仅在 this.id 非空（由列表页「编辑」携带 query.id 进入）时 → 调用 requestDetail()，以 `getJournalDetail({ id: this.id, shId: this.$getShId() })` 请求会刊详情，errno===0 时执行 `for (let key in this.query) this.query[key] = res[key] || ''` 把详情逐字段回填到 this.query。（覆盖 `callId`: new__journalEdit__c002__getJournalDetail）；结果：回填标题、配图、PDF 地址、发布时间、发布状态、分类与阅读权限；若回填出的 query.resourcePath 非空，额外调用 pdfTask（该方法体已被注释、无实际行为），同时模板渲染右侧 PDF iframe 与「已上传（点击下载）」按钮。 （证据：`src/views/publish/journal/journalEdit.vue#L219-L233`）
3. **[created]** 条件：仅在 this.id 为空（新增会刊）时 → 把 `this.query.publishTime` 设为 `formatDateTime(new Date())`，即默认发布时间取当前时刻。；结果：新增态表单带出当前时间作为默认发布时间，避免发布时间为空。 （证据：`src/views/publish/journal/journalEdit.vue#L184-L187`）
4. **[created]** 条件：无条件（created 末尾与第 5 步同步连续发起、无 await 阻塞、异步并发完成） → 调用 getRoleCode()，以 `getRoleCodesList({ shId: this.$getShId() })` 拉取阅读权限字典；errno!==0 时 `$message.warning(res.errmsg)` 后中断，否则把 res.data 每项映射为 `{ roleCode: Object.keys(list[i])[0] * 1, value: Object.values(list[i])[0] }` 写入 roleCodeList。（覆盖 `callId`: new__journalEdit__c001__getRoleCodesList）；结果：「阅读权限」下拉框填充权限角色选项，回填或默认选中 roleCode。 （证据：`src/views/publish/journal/journalEdit.vue#L193-L207`）
5. **[created]** 条件：无条件（与第 4 步同一批同步发起，无 await 阻塞） → 调用 getJournalTypeList()，以 `classificationList({ shId: this.$getShId(), type: 4, page: 1, size: 0 })` 拉取 type=4 的会刊分类字典；errno!==0 时 `$message.warning(res.errmsg)` 后中断，否则 `this.journalTypeList = res.data?.list || []`。（覆盖 `callId`: new__journalEdit__c005__classificationList）；结果：「会刊分类」下拉框填充可选分类（可留空），供保存/发布时随表单一起提交 tagId。 （证据：`src/views/publish/journal/journalEdit.vue#L428-L438`）

## 四、用户核心交互流

### 保存或发布电子会刊（`flow_submit_journal`）
- **触发入口**：`保存 / 发布` / `@click="submitPublish(0)"（保存，仅 v-if="!query.publishStatus" 时渲染）/ @click="submitPublish(1)"（发布）`（`src/views/publish/journal/journalEdit.vue#L107-L113`）
- **前置条件**：会刊标题、发布时间、会刊配图、会刊 PDF 四项均非空，否则 submitPublish 直接提示并中断；会弹出 `$confirm(`您确定要${val ? '发布' : '保存'}吗？`, '提示', {type:'warning'})` 二次确认，取消则不请求；this.id 非空走 update 分支，为空走 add 分支；「保存」分支仅在编辑态且详情回填的 query.publishStatus 为假值时可达；新增态 data 默认 publishStatus=1，不渲染「保存」，只能点「发布」即 add(1)
  1. 条件：无条件 → submitPublish(val) 依次校验 `!this.query.title`、`!this.query.publishTime`、`!this.query.thumbImg`、`!this.query.resourcePath`，任一为空即 `return this.$message.warning('请输入标题！'/'请选择发布时间！'/'请上传配图！'/'请上传会刊pdf文件！')`，不发起请求。 → 结果：四项齐备后按 this.id 分流到 update(val) 或 add(val)。 （`src/views/publish/journal/journalEdit.vue#L244-L255`）
  2. 条件：仅在 this.id 非空（编辑已有会刊）时 → update(val)：`$confirm(`您确定要${val ? '发布' : '保存'}吗？`, '提示', {type:'warning'})` 确认后，用 `Object.assign({}, this.query, { shId: this.$getShId(), id: this.id, publishStatus: val })` 组参并置 isLoading=true，调用 updateJournal(params)；无论成败在 finally 中把 isLoading 复位。（`callId`: new__journalEdit__c003__updateJournal） → 结果：按 res.errno 用 success/warning 提示 res.errmsg；errno===0 时调用 returnBack()，关闭当前页签并回退到上一页（从列表进入的常规路径即 /new/journalList）。 （`src/views/publish/journal/journalEdit.vue#L257-L275`）
  3. 条件：仅在 this.id 为空（新增会刊）时 → add(val)：同样先 `$confirm(`您确定要${val ? '发布' : '保存'}吗？`, '提示', {type:'warning'})`，再用 `Object.assign({}, this.query, { shId: this.$getShId(), publishStatus: val })`（不带 id）组参，置 isLoading=true 后调用 addJournal(params)，finally 复位 isLoading。（`callId`: new__journalEdit__c004__addJournal） → 结果：按 res.errno 提示 res.errmsg；errno===0 时 `$router.push({ path: '/new/journalList' })` 跳回电子会刊列表页 new__journalList。 （`src/views/publish/journal/journalEdit.vue#L277-L299`）

### 上传会刊配图到 COS（`flow_upload_thumb`）
- **触发入口**：`上传（会刊配图右侧按钮）` / `:http-request="httpRequestCos" :on-success="uploadSuccess"`（`src/views/publish/journal/journalEdit.vue#L41-L45`）
- **前置条件**：上传控件 accept="image/jpg"、:show-file-list="false"；配图上传未设置 before-upload 校验（200M 限制只作用于 PDF 上传）
  1. 条件：无条件 → httpRequestCos({ file, onSuccess }) 调用 `cosUploadFileObj({ filePath: file, typeName: 'journal', type: 'list' })` 把图片直传 COS，成功后回调 onSuccess(res)。 → 结果：on-success 触发 uploadSuccess(res) 把 COS 返回地址写入 `this.query.thumbImg`，配图区由「暂无」切换为 el-image 预览（`:src="query.thumbImg | cosW(100)"`）。 （`src/views/publish/journal/journalEdit.vue#L312-L320`, `src/views/publish/journal/journalEdit.vue#L308-L310`）

### 上传会刊 PDF 并自动生成封面图（`flow_upload_pdf_and_cover`）
- **触发入口**：`上传pdf（会刊文件右侧按钮）` / `:before-upload="beforeUpload" :http-request="httpRequestCosPDF" :on-success="uploadSuccessPDF"`（`src/views/publish/journal/journalEdit.vue#L64-L68`）
- **前置条件**：上传控件 accept="application/pdf"、:show-file-list="false"；文件大小上限 200M：`file.size / 1024 / 1024 > 200` 时 beforeUpload 返回 false 阻断上传
  1. 条件：仅在 `file.size / 1024 / 1024 > 200` 时 → beforeUpload 提示「文件最大不能超过200M！」并 return false，终止上传流程。 → 结果：超限文件不会发起 COS 上传，会刊文件区保持原状态。 （`src/views/publish/journal/journalEdit.vue#L301-L306`）
  2. 条件：文件大小校验通过（≤200M）时 → httpRequestCosPDF 调用 `cosUploadFileObj({ filePath: file, typeName: 'journal', type: 'resource' })` 上传 PDF，成功后 on-success 触发 uploadSuccessPDF：写入 `this.query.resourcePath`、调用 pdfTask（方法体整段被注释、无实际行为）并触发 autoGenerateCover(res)。 → 结果：会刊文件区由「请上传pdf文件」变为「已上传（点击下载）」，右侧 iframe 以该地址加载 PDF 预览。 （`src/views/publish/journal/journalEdit.vue#L341-L349`, `src/views/publish/journal/journalEdit.vue#L322-L326`, `src/views/publish/journal/journalEdit.vue#L95-L97`）
  3. 条件：autoGenerateCover 被触发后无条件执行 → 先 `$message.info('正在生成PDF封面图，请稍等...')`，再 generatePdfCover：`pdfjsLib.getDocument(pdfUrl)` 取第 1 页，按 `page.getViewport({ scale: 3.0 })` 与 devicePixelRatio 渲染到 canvas，最后 `canvas.toBlob(cb, 'image/jpeg', 0.95)` 得到封面 Blob；期间把 isGeneratingCover 置 true，finally 复位 false。 → 结果：若此时 query.thumbImg 为空，配图区显示「生成中...」（模板中 el-image 分支优先于 isGeneratingCover，已有配图时仍显示图片）；成功时返回 JPEG Blob 交给下一步上传，失败则 catch 分支提示后返回 null。 （`src/views/publish/journal/journalEdit.vue#L329-L339`, `src/views/publish/journal/journalEdit.vue#L352-L400`, `src/views/publish/journal/journalEdit.vue#L35-L37`）
  4. 条件：仅在 generatePdfCover 返回非空 Blob 时 → uploadGeneratedCover 把 Blob 包装成 `new File([blob], 'pdf-cover.jpg', { type: 'image/jpeg' })`，再调 `cosUploadFileObj({ filePath: file, typeName: 'journal', type: 'list' })` 上传封面，把返回地址写入 `this.query.thumbImg`。 → 结果：配图区自动显示 PDF 首页封面图，无需再手动点「上传」。 （`src/views/publish/journal/journalEdit.vue#L403-L415`, `src/views/publish/journal/journalEdit.vue#L332-L338`）

### 下载已上传的会刊 PDF（`flow_download_pdf`）
- **触发入口**：`已上传（点击下载）` / `@click="download(query.resourcePath)"（仅 v-if="query.resourcePath" 时渲染）`（`src/views/publish/journal/journalEdit.vue#L56-L62`）
- **前置条件**：query.resourcePath 非空（已上传过 PDF，或详情接口回填了 PDF 地址）
  1. 条件：无条件 → download(url) → downloadPDF(url, this.query.title || '')：用 XMLHttpRequest 以 `responseType = 'blob'` GET 该 COS 地址，onload 时用 `new Blob([oReq.response], { type: 'application/pdf' })` 包装并 `FileSave.saveAs(file, PDFName)` 触发浏览器保存，文件名取会刊标题。 → 结果：浏览器下载得到以会刊标题命名的 PDF 文件；纯前端下载，不产生写接口调用。 （`src/views/publish/journal/journalEdit.vue#L208-L210`, `src/views/publish/journal/journalEdit.vue#L134-L145`）

### 返回电子会刊列表页（`flow_return_back`）
- **触发入口**：`返 回` / `@click="returnBack()"`（`src/views/publish/journal/journalEdit.vue#L112`）
  1. 条件：无条件 → returnBack()：先调用全局原型方法 `this.$closeTagView()`（关闭当前多页签视图），再执行 `this.$router.go(-1)` 回退上一页。 → 结果：回退到上一页（从列表进入的常规路径即 /new/journalList）；此即 go(-1) 的「返回/回退」语义，且编辑保存成功后也会走同一方法。 （`src/views/publish/journal/journalEdit.vue#L423-L426`, `src/main.js#L55`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `new__journalEdit__c001__getRoleCodesList` | getRoleCode | `GET /admin/specialFile/roleCodes` | `f2d4aee035ac49551c4694ca153ed9c3b07487341b102c677db67006b8172992` | - | `src/views/publish/journal/journalEdit.vue#L194-L196` |
| `new__journalEdit__c002__getJournalDetail` | requestDetail | `GET /admin/periodical/getDetail` | `e3c1c78eb5010fab834d723e34f5a6fc227c20f86e8f09c822fc077bbc007b36` | - | `src/views/publish/journal/journalEdit.vue#L220-L223` |
| `new__journalEdit__c003__updateJournal` | update | `POST /admin/periodical/updatePeriodical` | `bed800a433f9dcfbbd8abed2ca3d34cadecc0fda958af5c4d6743167151d6fee` | - | `src/views/publish/journal/journalEdit.vue#L268` |
| `new__journalEdit__c004__addJournal` | add | `POST /admin/periodical/addPeriodical` | `a4a95b07db49d6a54929bf39ddb95df625f6008907e0c653f5321936b896950e` | - | `src/views/publish/journal/journalEdit.vue#L288` |
| `new__journalEdit__c005__classificationList` | getJournalTypeList | `GET /admin/classification/getList` | `965f01305ce57eca1eed12ea263c3adaeace41e3e5ee142ae1e3a17804b2c62b` | - | `src/views/publish/journal/journalEdit.vue#L429-L434` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `new__journalEdit__c005__classificationList` | `data.list` | `list` | 是 | - | `src/views/publish/journal/journalEdit.vue#L436` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `new__journalList`（参数：无，`src/views/publish/journal/journalEdit.vue#L291-L293`）
  - `go` → `-1`（参数：无，`src/views/publish/journal/journalEdit.vue#L425`）

## 七、副作用与异常边界

- **[file_upload_cos]** `src/api/cos.js#cosUploadFileObj`：三处 COS 直传：会刊配图（typeName:'journal', type:'list'）、会刊 PDF（typeName:'journal', type:'resource'）、自动生成的 PDF 首页封面（typeName:'journal', type:'list'）。（`src/views/publish/journal/journalEdit.vue#L312-L317`, `src/views/publish/journal/journalEdit.vue#L341-L346`, `src/views/publish/journal/journalEdit.vue#L409-L413`）
- **[file_export]** `FileSave.saveAs（file-saver）`：「已上传（点击下载）」把 COS 上的 PDF 以 XHR blob 形式取回并本地保存，文件名取 this.query.title。（`src/views/publish/journal/journalEdit.vue#L127`, `src/views/publish/journal/journalEdit.vue#L134-L145`）
- **[print_or_pdf]** `pdfjsLib（pdfjs-dist）`：上传 PDF 后用 pdfjsLib.getDocument 渲染首页到 canvas 生成 JPEG 封面（scale 3.0，devicePixelRatio 补偿），workerSrc 指向 cdnjs CDN 的 pdf.worker.min.js。（`src/views/publish/journal/journalEdit.vue#L129`, `src/views/publish/journal/journalEdit.vue#L131`, `src/views/publish/journal/journalEdit.vue#L352-L391`）
- **[route_navigation]** `new__journalList`：addJournal 成功（errno===0）后 `$router.push({ path: '/new/journalList' })` 跳回电子会刊列表页。（`src/views/publish/journal/journalEdit.vue#L288-L294`）
- **[route_navigation]** `router.go(-1)（返回上一页）`：「返 回」按钮以及 updateJournal 成功分支都调用 returnBack()：先 $closeTagView() 关闭页签、再 router.go(-1) 回退上一页。（`src/views/publish/journal/journalEdit.vue#L423-L426`, `src/views/publish/journal/journalEdit.vue#L268-L271`）

- **边界/异常**：会刊标题、发布时间、会刊配图、会刊 PDF 任一项为空时点击「保存」或「发布」 → submitPublish 直接 `$message.warning('请输入标题！'/'请选择发布时间！'/'请上传配图！'/'请上传会刊pdf文件！')` 并 return，不弹二次确认、不发起 updatePeriodical/addPeriodical 请求。（`src/views/publish/journal/journalEdit.vue#L244-L248`）
- **边界/异常**：getDetail / roleCodes / classification 任一接口 errno !== 0 → 各自执行 `if (res.errno !== 0) return this.$message.warning(res.errmsg)`：详情不回填、对应下拉列表保持空数组，页面仍可继续编辑（用户需手动选择或重试）。（`src/views/publish/journal/journalEdit.vue#L197`, `src/views/publish/journal/journalEdit.vue#L224`, `src/views/publish/journal/journalEdit.vue#L435`）
- **边界/异常**：http 层失败：任一业务接口发生网络异常（axios 响应拦截器 error 分支先弹「后台不能连接，请检查网络或联系协会易系统管理员」再 Promise.reject），或 cosUploadFileObj 上传失败 → 所有调用点都只写 .then/.finally、没有 .catch：requestDetail/getRoleCode/getJournalTypeList 与 updateJournal/addJournal、httpRequestCos/httpRequestCosPDF 的 rejection 均无人捕获（未处理的 Promise 拒绝）；update/add 的 res.errno 提示与跳转不会执行，但 .finally 仍把 isLoading 复位、页面停留在表单页；COS 上传失败时 el-upload 的 on-success 不触发，query.thumbImg/query.resourcePath 不更新。（`src/plugins/axios.js#L177-L195`, `src/views/publish/journal/journalEdit.vue#L219-L233`, `src/views/publish/journal/journalEdit.vue#L268-L273`, `src/views/publish/journal/journalEdit.vue#L288-L297`, `src/views/publish/journal/journalEdit.vue#L312-L320`, `src/views/publish/journal/journalEdit.vue#L341-L349`）
- **边界/异常**：详情回填时 `for (let key in this.query) this.query[key] = res[key] || ''` 对缺失或假值字段（如 publishStatus=0）的覆盖 → 该字段被覆盖为空字符串而非保留 data 默认值；publishStatus 变为 ''（假值），使「保存」按钮的 `v-if="!query.publishStatus"` 成立而继续渲染，编辑已下线会刊时仍可点「保存」。（`src/views/publish/journal/journalEdit.vue#L226-L228`, `src/views/publish/journal/journalEdit.vue#L108-L110`）
- **边界/异常**：上传的 PDF 超过 200M → beforeUpload 中 `file.size / 1024 / 1024 > 200` 成立，提示「文件最大不能超过200M！」并 return false，不触发 COS 上传，query.resourcePath 保持不变。（`src/views/publish/journal/journalEdit.vue#L301-L306`）
- **边界/异常**：pdfjs 渲染首页失败（worker CDN 不可用、PDF 加密或跨域受限） → generatePdfCover 的 catch 提示「生成PDF封面图失败，请手动上传配图」并返回 null，autoGenerateCover 因 coverBlob 为空不会覆盖已选 thumbImg；finally 把 isGeneratingCover 复位为 false，配图区不再停留在「生成中...」。（`src/views/publish/journal/journalEdit.vue#L393-L399`, `src/views/publish/journal/journalEdit.vue#L329-L339`）
- **边界/异常**：自动生成的封面图 COS 上传失败 → uploadGeneratedCover 的 catch 提示「上传封面图失败」并返回 null，query.thumbImg 保持原值（原为空时配图仍为「暂无」，需手动上传）。（`src/views/publish/journal/journalEdit.vue#L403-L421`）
- **边界/异常**：方法 getPdfName(url)（第 212–216 行）在模板与脚本中均无任何调用点 → 属未绑定的死代码，无入口、不可达；PDF 下载文件名实际由 downloadPDF 使用会刊标题（`this.query.title || ''`）而非该方法。（`src/views/publish/journal/journalEdit.vue#L208-L216`）
- **边界/异常**：方法 pdfTask(pdfUrl)（第 235–242 行）函数体内联 pdf 组件的加载逻辑被整体注释 → 虽然 requestDetail（第 230 行）与 uploadSuccessPDF（第 324 行）两处调用它，但等效空实现，data 中的 numPages/pdfUrl 始终不会被使用，页面预览改由 iframe 承担。（`src/views/publish/journal/journalEdit.vue#L235-L242`, `src/views/publish/journal/journalEdit.vue#L229-L231`）
- **边界/异常**：未登录（无 token/shId/adminId）时直接访问 /new/journalEdit → permission.js 第 158 行 whiteList 判断不成立，第 160–168 行执行 `next({ path: '/login' })` 重定向登录页，页面组件不会挂载。（`src/permission.js#L158-L168`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：PDF 自动封面行为依赖运行时：pdfjsLib 的 worker 由第 131 行从 cdnjs CDN 加载（`//cdnjs.cloudflare.com/ajax/libs/pdf.js/3.11.174/pdf.worker.min.js`），渲染结果与耗时受网络与 devicePixelRatio 影响，无法静态确定；生成成功与否只通过 $message 与 isGeneratingCover 状态体现。（`src/views/publish/journal/journalEdit.vue#L131`, `src/views/publish/journal/journalEdit.vue#L352-L364`）
- **[other]**（`refId=None`）：本页 5 个已解析 callId 全部落到生命周期/交互步骤，无截断或动态 URL 缺口；补充说明 pdfTask 方法体被注释，导致 requestDetail→pdfTask 与 uploadSuccessPDF→pdfTask 两条调用链无实际网络行为，不影响 callId 归属。（`src/views/publish/journal/journalEdit.vue#L235-L242`, `src/views/publish/journal/journalEdit.vue#L322-L326`）
