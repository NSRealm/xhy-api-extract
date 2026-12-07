# `/org/branchDetail` — 机构管理 > 分支机构详情

- **`pageId`**：`org__branchDetail` · **菜单域**：`org` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/member/organization/branchDetail.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L962-L970`

## 一、页面概览

「分支机构详情」页（/org/branchDetail）属于「机构管理」下的分支机构详情，通常由分支机构列表页 /org/branchList 携带 query 跳转进入；路由静态声明 meta.hidden: true，但运行时仍由 permission.js 按后端 res.path 重算左侧菜单显隐（只影响导航展示）。applyRouteQuery 解析 branchId/branchName/tab/sessionId 后，created 内按源码顺序同步发起机构简介列表、届期列表、机构历程、机构信息 4 组请求（简介列表返回后串行请求简介详情），届期列表返回后再按「有无届期」决定拉取届期成员或回退为机构在任任职。页面含「机构简介 / 机构成员 / 机构历程」三个页签：成员页签支持按届查看、分页与 Excel 名单导入；历程页签支持新增/修改/删除记录，并支持 COS 直传附件与附件下载；页面头部提供「任职管理」「返回」两个跳转，「机构成员」页签内另有「历届」入口。本页共 11 个后端接口，未引用共享组件与全局抽屉。

## 二、四层权限与入口约束

- **访问入口**：主入口为左侧导航「机构管理 -> 分支机构」列表页（/org/branchList，组件 orgSetting.vue）：分支机构表格行操作区「详情」按钮（showBranchDetail，行操作区由 canOperateBranch(row) 控制）push 本页，query 携带 branchId、branchName 以及本页未读取的 introduction；另一入口为「历届」页（/user/sessionSet）机构届期行的「任职」按钮，query 携带 branchId、branchName、tab='members'、sessionId。也可由已登录管理员直接通过 URL 访问（不携带 branchId 时 branchId 为 NaN）。
- **URL 参数**：branchId=分支机构 ID（applyRouteQuery 中 `Number(branchId)`；未携带时为 NaN）；branchName=分支机构名称，用作页面标题，缺省回退字符串「分支机构」，加载机构信息后会被接口返回的 branchName 回填；tab=进入时激活的页签（intro / members / progress）；sessionId=预设届期 ID，先暂存 pendingSessionId，届期列表返回后优先按它定位 currentSession

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/org/branchDetail`） · 静态隐藏：`True`
- 本路由在 asyncRouterMap 中静态声明了 meta.hidden: true（staticHidden: true），且未配置 meta.adminPerm
- 运行时由 permission.js 第 42–44 行按后端返回的 res.path 重算 child.meta.hidden：本路由无 meta.adminPerm，重算结果覆盖静态 hidden——后端返回 /org/branchDetail 时左侧菜单显示，未返回时隐藏；该计算只影响左侧导航，不影响路由注册与 URL 直达

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 whiteList 白名单内，进入前必须有登录态：permission.js 第 158–168 行在白名单之外校验 getShId()/getAdminId()/getAuthorization()，任一缺失即 next 重定向 /login
- 登录后动态路由全量 addRoutes 注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截（permission.js 第 170–178 行）；本路由无 adminPerm 级别限制，也不按后端菜单路径拦截直达

### 2.3 页内控件门控（`uiElementGuards`）
- 「总会」标签仅在 `branchId === 0` 时显示
- 「换届中」标签依赖 computed isChanging：`Number(this.changeoverStatus) === 1`，changeoverStatus 取自 /admin/organization/branchInfo 的 data.changeoverStatus
- 机构成员分页器仅在 `memberTotal > 0` 时渲染；机构历程分页器仅在 `progressTotal > progressSize` 时渲染
- 机构简介为空时显示「暂无简介」（`!intro`）；历程列表为空时显示「暂无历程记录」（`!progressList.length`）
- 历程附件仅在 `item.attachments` 非空时渲染，经 parseAttachments 按中英文逗号拆分后逐个渲染为可点击文件名，文件名优先取 getFileNameByUrlSyncMixin(url)，否则取 URL 末段
- 当前届时间区间文案仅在 currentSession 存在时显示（`formatTime(startTime) 至 formatTime(endTime)`）
- 「导入名单」按钮本身无 v-if，但 triggerImport 在 `!this.sessionId` 时提示『请先选择届期』并直接 return，不打开导入弹窗

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：11 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 11 条接口（/admin/organization/branchInfo、/admin/infoApp/chamber_guide/list、/admin/infoApp/chamber_guide/{id}/detail、/admin/organization/sessions、/admin/organization/sessionMembers、/admin/memberOffer/offerList、/admin/organization/importSessionMembers、/admin/organization/branchProgress、/admin/organization/updateBranchProgress、/admin/organization/addBranchProgress、/admin/organization/deleteBranchProgress）在后端契约中均已命中，受 Spring Security AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 自动注入 shId/branchId 公共参数并附加 MD5 签名与 X-CONSOLE-VERSION 请求头。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件 → pageStateMixin 的 created 以 $route.fullPath 为 key 读取 Vuex pageCommonState 并尝试回填同名 data 字段；本页未声明 needSetDataKeyMixin，因此没有字段被回填，离开时也仅原样回写既有条目。；结果：页面以 data() 默认值启动（branchId=null、activeTab='intro'、members/progressList 为空数组）。 （证据：`src/common/pageStateMixin.js#L10-L20`, `src/views/member/organization/branchDetail.vue#L165-L202`）
2. **[created]** 条件：无条件 → created 首行调用 applyRouteQuery() 解析 $route.query：`branchId = Number(branchId)`、`branchName = branchName || this.branchName || '分支机构'`、tab 存在时覆盖 activeTab、sessionId 暂存到 pendingSessionId；此步不发请求。；结果：页面标题、初始激活页签与后续 4 组请求共用的 branchId 确定。 （证据：`src/views/member/organization/branchDetail.vue#L231-L232`, `src/views/member/organization/branchDetail.vue#L240-L246`）
3. **[created]** 条件：无条件 → 调用 loadGuide() 第一段：GET /admin/infoApp/chamber_guide/list，参数 shId、page=1、limit=1、branchId（只取第一条机构简介）后取 res.data.list[0].id；第 3 至 6 步均在 created 内按源码顺序同步发起、无 await 阻塞，异步并发完成。（覆盖 `callId`: org__branchDetail__c002__getChamberGuideList）；结果：得到简介详情 ID（列表为空时为 undefined）。 （证据：`src/views/member/organization/branchDetail.vue#L289-L297`, `src/views/member/organization/branchDetail.vue#L231-L237`）
4. **[created]** 条件：无条件 → 调用 loadSessions()：GET /admin/organization/sessions，参数 shId、branchId；errno === 0 时把返回数组映射为 `label = 第${sessionNum}届`，并用 pendingSessionId 或 `current === true` 的届期确定 this.sessionId。（覆盖 `callId`: org__branchDetail__c004__organizationSessions）；结果：届期下拉「按届查看」选项就绪；有届期则触发第 8 步 loadMembers，无届期则触发第 9 步 loadBranchOffers。 （证据：`src/views/member/organization/branchDetail.vue#L304-L321`, `src/views/member/organization/branchDetail.vue#L15-L30`）
5. **[created]** 条件：无条件 → 调用 loadProgress()：GET /admin/organization/branchProgress，参数 shId、branchId、page=progressPage、size=progressSize；errno === 0 时写入 progressList/progressTotal。（覆盖 `callId`: org__branchDetail__c008__organizationBranchProgress）；结果：「机构历程」时间轴渲染；异常时 progressList 置空。 （证据：`src/views/member/organization/branchDetail.vue#L428-L443`, `src/views/member/organization/branchDetail.vue#L46-L78`）
6. **[created]** 条件：无条件 → 调用 loadBranchInfo()：GET /admin/organization/branchInfo，参数 shId、branchId；errno === 0 时把 data.changeoverStatus 写入 changeoverStatus，并在 data.branchName 非空时回填 branchName。（覆盖 `callId`: org__branchDetail__c001__organizationBranchInfo）；结果：页面标题与「换届中」标签状态确定。 （证据：`src/views/member/organization/branchDetail.vue#L272-L278`, `src/views/member/organization/branchDetail.vue#L5-L7`）
7. **[created]** 条件：仅在 getChamberGuideList 的 await 返回之后 → loadGuide() 第二段串行调用 chamberGuideDetail(id, {shId})（id 为空时仍会以字符串 undefined 拼出 /infoApp/chamber_guide/undefined/detail），再把 data.article 赋给 intro。（覆盖 `callId`: org__branchDetail__c003__chamberGuideDetail）；结果：「机构简介」页签以 v-cdn-html 渲染正文；article 为空时 intro 为空串并显示「暂无简介」。 （证据：`src/views/member/organization/branchDetail.vue#L298-L302`, `src/views/member/organization/branchDetail.vue#L16-L19`）
8. **[created]** 条件：仅在 organizationSessions 返回 errno === 0 且 sessions.length > 0 且选出的 this.sessionId 非空时 → loadSessions 回调内调用 loadMembers()：GET /admin/organization/sessionMembers，参数 shId、sessionId、orgId=0（写死）、page=memberPage、size=memberSize；errno === 0 时 members=res.data.list、memberTotal=res.data.total。（覆盖 `callId`: org__branchDetail__c005__organizationSessionMembers）；结果：机构成员表格与分页（memberTotal > 0 时）渲染该届名单。 （证据：`src/views/member/organization/branchDetail.vue#L311-L321`, `src/views/member/organization/branchDetail.vue#L334-L354`）
9. **[created]** 条件：仅在 organizationSessions 返回 errno === 0 且 sessions.length === 0（该机构未配置届数）时 → loadSessions 回调内回退调用 loadBranchOffers()：POST /admin/memberOffer/offerList，body 含 shId、branchId、offerStatus=1、page=memberPage、size=memberSize，并把任职记录映射为简表字段。（覆盖 `callId`: org__branchDetail__c006__offerList）；结果：members 映射为 {id: offerId, jobName, username: username||memberName, mobile, companyName, companyJob: companyJobName}、memberTotal=res.total，按在任任职兜底展示成员。 （证据：`src/views/member/organization/branchDetail.vue#L322-L326`, `src/views/member/organization/branchDetail.vue#L357-L379`）

## 四、用户核心交互流

### 按届查看机构成员并翻页（`flow_view_session_members`）
- **触发入口**：`按届查看（下拉）` / `@change="loadMembers"`（`src/views/member/organization/branchDetail.vue#L23-L26`）
- **前置条件**：届期列表 sessions 已由 loadSessions 加载；切换届期不重置 memberPage，沿用当前页码；机构成员分页器 current-change 同样绑定 loadMembers，仅在 memberTotal > 0 时渲染
  1. 条件：仅在 `!this.sessionId` 时 → loadMembers 直接 `return this.loadBranchOffers()`：以 offerStatus=1 查询该机构在任任职并映射为成员简表。（`callId`: org__branchDetail__c006__offerList） → 结果：无届期时按任职列表兜底展示成员。 （`src/views/member/organization/branchDetail.vue#L334-L338`, `src/views/member/organization/branchDetail.vue#L357-L379`）
  2. 条件：仅在 this.sessionId 非空时 → 以 shId、sessionId、orgId=0、page=memberPage、size=memberSize 请求 /admin/organization/sessionMembers，errno === 0 时 members=res.data.list、memberTotal=res.data.total；异常时 members 置空。（`callId`: org__branchDetail__c005__organizationSessionMembers） → 结果：渲染所选届期的班子成员名单。 （`src/views/member/organization/branchDetail.vue#L339-L353`）
  3. 条件：无条件 → 机构成员分页器 @current-change → loadMembers，按新的 memberPage 重复上述分支（无届期时翻页同样走 loadBranchOffers）。 → 结果：翻页查看成员。 （`src/views/member/organization/branchDetail.vue#L42-L44`）

### 导入分支机构成员名单（`flow_import_members`）
- **触发入口**：`导入名单` / `@click="triggerImport"`（`src/views/member/organization/branchDetail.vue#L32`）
- **前置条件**：this.sessionId 非空，否则提示『请先选择届期』且不打开弹窗；导入文件需为 .xls/.xlsx（accept 限制），单次只允许 1 个文件
  1. 条件：无条件 → triggerImport：校验 sessionId 后置 offerImportData.vis=true 打开「分支机构成员导入」弹窗（xhy-el-dialog，:close-on-click-modal=false），并清空上次 fileName/file。 → 结果：弹窗展示导入须知、模板下载与上传区。 （`src/views/member/organization/branchDetail.vue#L381-L389`, `src/views/member/organization/branchDetail.vue#L82-L106`）
  2. 条件：无条件 → 点击「下载模板」→ downloadImportTemp() → downloadFileMixin({fileUrl: 'https://static.xiehuiyi.com/xhy_assets/console/excel/历届会员导入模板.xlsx', fileName: '分支机构成员导入模板'})；非图片且 windowOpen 默认 true，实际以 window.open 新窗口打开静态模板地址下载。 → 结果：浏览器下载 xlsx 导入模板。 （`src/views/member/organization/branchDetail.vue#L88`, `src/views/member/organization/branchDetail.vue#L161`, `src/views/member/organization/branchDetail.vue#L391-L396`, `src/common/mixin.js#L365-L380`）
  3. 条件：无条件 → 点击「上传文件」选择文件：before-upload 的 beforeUpload 只把 File 暂存到 offerImportData.file/fileName 并提示『上传成功！』，随后 `return false` 阻断组件自身 action 上传（不会走 offerImportData.file_upload_excel）。 → 结果：文件名回显在弹窗中，文件待「开始导入」时一并提交。 （`src/views/member/organization/branchDetail.vue#L90-L100`, `src/views/member/organization/branchDetail.vue#L398-L403`）
  4. 条件：无条件 → 点击「开始导入」startingImport()：先校验 file（缺失提示『请先上传导入文件』）与 sessionId（缺失提示『届期信息已失效，请关闭后重新打开』），通过后 POST /admin/organization/importSessionMembers，multipart 字段 shId、sessionId、file。（`callId`: org__branchDetail__c007__organizationImportSessionMembers） → 结果：成功提示『导入成功』、关闭弹窗、清空文件并 loadMembers 刷新名单；organizationImportSessionMembers 经 http.resFn 包装，业务 errno≠0 时 resFn 先弹 errmsg 警告再 reject，随后被空 catch 吞掉（页面不再额外提示，弹窗与已选文件保持原状）。 （`src/views/member/organization/branchDetail.vue#L103`, `src/views/member/organization/branchDetail.vue#L405-L426`, `src/api/job.js#L151-L157`, `src/plugins/axios.js#L264-L285`）

### 新增机构历程记录（`flow_add_progress`）
- **触发入口**：`+ 添加记录` / `@click="showAddProgress"`（`src/views/member/organization/branchDetail.vue#L49`）
- **前置条件**：处于「机构历程」页签；发生时间与内容为必填（submitProgress 内校验）
  1. 条件：无条件 → showAddProgress：progressEditId=null，progressForm={shId, branchId, occurTime: 今天, content: '', attachments: ''}，attachmentFileList=[]，打开标题为「添加历程」的弹窗。 → 结果：弹窗字段预填发生时间，等待填写内容与附件。 （`src/views/member/organization/branchDetail.vue#L455-L466`, `src/views/member/organization/branchDetail.vue#L109-L140`）
  2. 条件：无条件 → 点击「确定」submitProgress：`!progressForm.occurTime || !progressForm.content` 时提示『请填写发生时间和内容』并返回；因 progressEditId 为空，调用 organizationAddBranchProgress（shId、branchId、occurTime、content、attachments 或 null）。（`callId`: org__branchDetail__c010__organizationAddBranchProgress） → 结果：errno !== 0 时仅 warning(res.errmsg)；成功提示『保存成功』、关闭弹窗并 loadProgress 刷新时间轴。 （`src/views/member/organization/branchDetail.vue#L138`, `src/views/member/organization/branchDetail.vue#L512-L539`）

### 修改机构历程记录（`flow_edit_progress`）
- **触发入口**：`修改` / `@click="editProgress(item)"`（`src/views/member/organization/branchDetail.vue#L59`）
- **前置条件**：每条历程记录都带「修改」入口，无额外权限判断；附件以中英文逗号拼接的字符串存储，编辑时按逗号拆回文件列表
  1. 条件：无条件 → editProgress(item)：progressEditId=item.id，progressForm 回填 id/occurTime/content/attachments，附件经 parseAttachments（按中英文逗号拆分）转为 attachmentFileList 的 {name, url}，弹窗标题变为「编辑历程」。 → 结果：打开编辑态弹窗并回填原有内容与附件。 （`src/views/member/organization/branchDetail.vue#L468-L482`, `src/views/member/organization/branchDetail.vue#L109-L110`, `src/views/member/organization/branchDetail.vue#L445-L448`）
  2. 条件：无条件 → 点击「确定」submitProgress：因 progressEditId 非空，调用 organizationUpdateBranchProgress（id、occurTime、content、attachments 或 null）。（`callId`: org__branchDetail__c009__organizationUpdateBranchProgress） → 结果：与新增相同的成功/失败处理：成功提示『保存成功』、关闭弹窗并 loadProgress 刷新。 （`src/views/member/organization/branchDetail.vue#L518-L524`, `src/views/member/organization/branchDetail.vue#L534-L538`）

### 删除机构历程记录（`flow_delete_progress`）
- **触发入口**：`删除` / `@click="deleteProgress(item)"`（`src/views/member/organization/branchDetail.vue#L60`）
- **前置条件**：需在二次确认弹窗中点击确定
  1. 条件：无条件 → deleteProgress(item)：`await this.$confirm('确定删除该记录吗？', '提示', {type: 'warning'})` 二次确认。 → 结果：取消时 $confirm 抛错中断，后续删除请求不发起。 （`src/views/member/organization/branchDetail.vue#L541-L543`）
  2. 条件：无条件 → 确认后 POST /admin/organization/deleteBranchProgress（application/x-www-form-urlencoded，参数 progressId=item.id）；该 api 用 http.post 返回完整响应体且页面代码未判断 errno，await 返回后（无论业务 errno 是否为 0）都会提示『删除成功』并 loadProgress 刷新。（`callId`: org__branchDetail__c011__organizationDeleteBranchProgress） → 结果：重新拉取当前页历程（未做本地删除），业务失败时同样提示『删除成功』；仅网络/HTTP 异常 reject 时不提示也不刷新（deleteProgress 无 try/catch，@click 调用未接住该 rejection，产生未捕获 rejection）。 （`src/views/member/organization/branchDetail.vue#L543-L545`, `src/api/job.js#L192-L194`, `src/plugins/axios.js#L287-L304`）

### 为历程记录上传/移除 COS 附件（`flow_upload_progress_attachments`）
- **触发入口**：`选择文件` / `el-upload :http-request="httpRequestCos"、:on-remove="attachmentRemove"、:on-exceed="onAttachmentExceed"`（`src/views/member/organization/branchDetail.vue#L119-L133`）
- **前置条件**：:limit=5，accept=`${acceptImgMixin},${acceptFileMixin}`（图片 + 常用文档/压缩包/音视频）；before-upload 走 beforeUploadFileImgMixin：扩展名不在 fileExtMapMixin 且 MIME 不在 acceptImgMixin 内时提示『抱歉，暂不支持该文件类型的上传！』并 return false 阻断上传
  1. 条件：无条件 → 选择文件 → httpRequestCos({file, onSuccess}) → cosUploadFileObj({filePath: file, typeName: 'organization', type: 'branchProgress'}) 直传 COS，成功后 onSuccess(res) 触发 attachmentUploadSuccess：把 {name, url} 追加进 attachmentFileList，并把 URL 以英文逗号拼接写回 progressForm.attachments。 → 结果：附件上传完成并同步到表单 attachments 字段，随「确定」一并提交。 （`src/views/member/organization/branchDetail.vue#L489-L500`, `src/views/member/organization/branchDetail.vue#L119-L133`, `src/common/mixin.js#L486-L497`）
  2. 条件：无条件 → 点击已选附件上的移除（on-remove → attachmentRemove）：按 url 从 attachmentFileList 删除对应项并重算 progressForm.attachments。 → 结果：已上传附件从表单中剔除。 （`src/views/member/organization/branchDetail.vue#L502-L506`）
  3. 条件：仅在已选附件数量超过 5 个时 → on-exceed → $message.warning('最多上传5个附件')。 → 结果：阻止继续追加附件。 （`src/views/member/organization/branchDetail.vue#L508-L510`, `src/views/member/organization/branchDetail.vue#L122`）

### 查看/下载历程附件（`flow_view_attachment`）
- **触发入口**：`历程附件文件名` / `@click="viewAttachment(att)"`（`src/views/member/organization/branchDetail.vue#L64-L69`）
- **前置条件**：`item.attachments` 非空，且 parseAttachments 拆分出非空 URL
  1. 条件：无条件 → viewAttachment(url)：url 为空提示『文件地址为空』；否则 downloadFileMixin({fileUrl: url})——图片走 XHR blob 下载，非图片以 window.open 新窗口打开；consoleH5 iframe 环境改为复制链接并提示『请打开浏览器下载』。 → 结果：浏览器下载或新窗口打开对应附件。 （`src/views/member/organization/branchDetail.vue#L450-L453`, `src/common/mixin.js#L365-L380`）

### 返回分支机构列表（`flow_return_branch_list`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/member/organization/branchDetail.vue#L11`）
  1. 条件：无条件 → returnBack()：先 this.$closeTagView() 关闭当前页签，再 this.$router.push('/org/branchList')；本页同名方法覆盖了 mixin 中基于 $router.go(-1) 的 returnBack。 → 结果：回到分支机构列表页。 （`src/views/member/organization/branchDetail.vue#L260-L263`, `src/common/mixin.js#L422-L426`）

### 跳转该机构任职管理（`flow_go_offer_manage`）
- **触发入口**：`任职管理` / `@click="goOfferManage"`（`src/views/member/organization/branchDetail.vue#L10`）
  1. 条件：无条件 → goOfferManage()：`$router.push({path: '/org/offerManage', query: {branchId: this.branchId, branchName: this.branchName}})`。 → 结果：进入该分支机构的任职管理页。 （`src/views/member/organization/branchDetail.vue#L265-L270`）

### 跳转历届（届期设置）（`flow_go_session_set`）
- **触发入口**：`历届` / `@click="goSessionSet"`（`src/views/member/organization/branchDetail.vue#L30`）
  1. 条件：无条件 → goSessionSet()：query={mode: 'org', orgName: this.branchName, branchId: this.branchId}；当 `Number(this.branchId) === 0` 时追加 headquarters=1，再 push /user/sessionSet。 → 结果：进入届期设置页管理该机构历届。 （`src/views/member/organization/branchDetail.vue#L280-L287`）

### 外部跳转回本页时按新 query 重新加载（`flow_route_query_watch`）
- **触发入口**：`（无按钮，路由 query 变化触发）` / `watch: '$route.query' handler(query, oldQuery)`（`src/views/member/organization/branchDetail.vue#L212-L229`）
- **前置条件**：oldQuery 存在（首次进入时 watch 不触发分支），且 sessionId/tab/branchId 至少一项发生变化，否则 return
  1. 条件：无条件 → applyRouteQuery() 重新解析 branchId/branchName/tab/sessionId。 → 结果：页面标题与激活页签同步为新 query 的值。 （`src/views/member/organization/branchDetail.vue#L216-L220`, `src/views/member/organization/branchDetail.vue#L240-L246`）
  2. 条件：仅在 branchId 变化时 → 并发调用 loadGuide()、loadProgress()、loadBranchInfo() 重新拉取简介、历程与机构信息。（`callId`: org__branchDetail__c002__getChamberGuideList, org__branchDetail__c008__organizationBranchProgress, org__branchDetail__c001__organizationBranchInfo） → 结果：三个区块按新机构刷新。 （`src/views/member/organization/branchDetail.vue#L221-L225`）
  3. 条件：无条件 → 随后调用 loadSessions() 刷新届期列表，并在回调中按新 sessionId 触发 loadMembers 或回退 loadBranchOffers。（`callId`: org__branchDetail__c004__organizationSessions） → 结果：届期与成员区块同步刷新。 （`src/views/member/organization/branchDetail.vue#L226`, `src/views/member/organization/branchDetail.vue#L304-L332`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `org__branchDetail__c001__organizationBranchInfo` | loadBranchInfo | `GET /admin/organization/branchInfo` | `4ef15d62112c318efb4889805637dd0da94e17c8f2f1d6f597f3584b21360fc6` | - | `src/views/member/organization/branchDetail.vue#L273` |
| `org__branchDetail__c002__getChamberGuideList` | loadGuide | `GET /admin/infoApp/chamber_guide/list` | `371cf397a3b1fb31bdd4c4452708d35b54c6278a94a86343e81fa1fbb33973df` | - | `src/views/member/organization/branchDetail.vue#L296` |
| `org__branchDetail__c003__chamberGuideDetail` | loadGuide | `GET /admin/infoApp/chamber_guide/{*}/detail` | `6662c7dff91455a8c904eceb5a4aa59a3cd8b4f5c7a223692ebfc2b960e5c5a1` | - | `src/views/member/organization/branchDetail.vue#L298-L300` |
| `org__branchDetail__c004__organizationSessions` | loadSessions | `GET /admin/organization/sessions` | `bc1d569a35188bc4f6424e797508fd9b35453f3fc8af4230f43b88608be1a81a` | - | `src/views/member/organization/branchDetail.vue#L306-L309` |
| `org__branchDetail__c005__organizationSessionMembers` | 按届查看 | `GET /admin/organization/sessionMembers` | `d9e99a0859ef418e7d65f1291191f42414f01531dcccb30e4529cac855a27108` | if (!this.sessionId) { return this.loadBranchOffers() } | `src/views/member/organization/branchDetail.vue#L340-L346` |
| `org__branchDetail__c006__offerList` | loadBranchOffers | `POST /admin/memberOffer/offerList` | `3d0ae08e3b4f8455abf5d26abff4cad2976f070d62e3c361966f28d25017580f` | - | `src/views/member/organization/branchDetail.vue#L359-L365` |
| `org__branchDetail__c007__organizationImportSessionMembers` | 开始导入 | `POST /admin/organization/importSessionMembers` | `4fbb7c692e51716417f5245f9f37c52e9799ce6af0955dd15ab5cfb0cf86f690` | if (!this.offerImportData.file) { this.$message.warning('请先上传导入文件') return } ; if (!this.sessionId) { this.$message.warning('届期信息已失效，请关闭后重新打开') return } | `src/views/member/organization/branchDetail.vue#L415-L419` |
| `org__branchDetail__c008__organizationBranchProgress` | loadProgress | `GET /admin/organization/branchProgress` | `4c21decd813a627de6c2273d3d608a6f3d4c3189a6e1217941870dd742b29bc7` | - | `src/views/member/organization/branchDetail.vue#L430-L435` |
| `org__branchDetail__c009__organizationUpdateBranchProgress` | 确定 | `POST /admin/organization/updateBranchProgress` | `ed1d7258f07e558929e062d6588cd254377fe00b3c5420880996e098b2bdeb08` | if (!this.progressForm.occurTime \|\| !this.progressForm.content) { return this.$message.warning('请填写发生时间和内容') } ; if (this.progressEditId) | `src/views/member/organization/branchDetail.vue#L519-L524` |
| `org__branchDetail__c010__organizationAddBranchProgress` | 确定 | `POST /admin/organization/addBranchProgress` | `7676941db1f4e93413f58d0a677c97598422ef8b9179a0f9c05c0f78c6755540` | if (!this.progressForm.occurTime \|\| !this.progressForm.content) { return this.$message.warning('请填写发生时间和内容') } ; else of if (this.progressEditId) | `src/views/member/organization/branchDetail.vue#L526-L532` |
| `org__branchDetail__c011__organizationDeleteBranchProgress` | 删除 | `POST /admin/organization/deleteBranchProgress` | `ae6ad6e2e7adeb6e4c03c99aebc2a55d684b1b670dd38c4f5ceb70dc41d1a84c` | - | `src/views/member/organization/branchDetail.vue#L543` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `org__branchDetail__c001__organizationBranchInfo` | `data.changeoverStatus` | `changeoverStatus` | 是 | - | `src/views/member/organization/branchDetail.vue#L275` |
| `org__branchDetail__c001__organizationBranchInfo` | `data.branchName` | `branchName` | 是 | - | `src/views/member/organization/branchDetail.vue#L276` |
| `org__branchDetail__c003__chamberGuideDetail` | `data.article` | `article` | 是 | - | `src/views/member/organization/branchDetail.vue#L301` |
| `org__branchDetail__c005__organizationSessionMembers` | `data.list` | `list` | 是 | - | `src/views/member/organization/branchDetail.vue#L348` |
| `org__branchDetail__c005__organizationSessionMembers` | `data.total` | `total` | 是 | - | `src/views/member/organization/branchDetail.vue#L349` |
| `org__branchDetail__c008__organizationBranchProgress` | `data.list` | `list` | 是 | - | `src/views/member/organization/branchDetail.vue#L437` |
| `org__branchDetail__c008__organizationBranchProgress` | `data.total` | `total` | 是 | - | `src/views/member/organization/branchDetail.vue#L438` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `org__branchList`（参数：无，`src/views/member/organization/branchDetail.vue#L262`）
  - `push` → `org__offerManage`（参数：branchId, branchName，`src/views/member/organization/branchDetail.vue#L266-L269`）
  - `push` → `user__sessionSet`（参数：mode, orgName, branchId, headquarters，`src/views/member/organization/branchDetail.vue#L283-L286`）

## 七、副作用与异常边界

- **[file_upload_cos]** `src/api/cos.js#cosUploadFileObj`：历程附件通过 el-upload 的自定义 http-request 直接上传 COS（typeName='organization'、type='branchProgress'），上传成功才把返回 URL 写入 progressForm.attachments。（`src/views/member/organization/branchDetail.vue#L489-L500`, `src/views/member/organization/branchDetail.vue#L119-L133`）
- **[file_export]** `分支机构成员导入模板（static.xiehuiyi.com/xhy_assets/console/excel/历届会员导入模板.xlsx）`：「下载模板」调用 downloadFileMixin 打开静态 xlsx 模板地址下载，文件名『分支机构成员导入模板』。（`src/views/member/organization/branchDetail.vue#L161`, `src/views/member/organization/branchDetail.vue#L391-L396`, `src/common/mixin.js#L365-L380`）
- **[file_export]** `历程附件下载（downloadFileMixin）`：点击历程附件文件名调用 downloadFileMixin：图片走 XHR blob 下载（带百分比 loading），非图片以 window.open 新窗口打开，consoleH5 iframe 下改为复制链接。（`src/views/member/organization/branchDetail.vue#L450-L453`, `src/common/mixin.js#L365-L420`）
- **[route_navigation]** `org__branchList（/org/branchList）`：顶部「返回」returnBack：$closeTagView() 关闭当前页签后 push /org/branchList。（`src/views/member/organization/branchDetail.vue#L260-L263`）
- **[route_navigation]** `org__offerManage（/org/offerManage）`：顶部「任职管理」goOfferManage：push /org/offerManage，query 携带 branchId、branchName。（`src/views/member/organization/branchDetail.vue#L265-L270`）
- **[route_navigation]** `user__sessionSet（/user/sessionSet）`：「历届」goSessionSet：push /user/sessionSet，query 为 {mode: 'org', orgName, branchId}，branchId 为 0（总会）时追加 headquarters=1。（`src/views/member/organization/branchDetail.vue#L280-L287`）

- **边界/异常**：直接访问 /org/branchDetail 且未携带 branchId query → applyRouteQuery 得到 `Number(undefined)` 即 NaN 的 branchId，branchName 回退为「分支机构」；随后 4 组请求都以 NaN 作为 branchId 参数发起，页面区块大概率取不到数据。（`src/views/member/organization/branchDetail.vue#L240-L246`）
- **边界/异常**：该机构未配置机构简介（chamber_guide/list 返回的 data.list 为空） → id 为 undefined，loadGuide 仍会串行发起 chamberGuideDetail(undefined)，真实路径为 /infoApp/chamber_guide/undefined/detail；article 为空时 intro=''，显示「暂无简介」。（`src/views/member/organization/branchDetail.vue#L289-L302`, `src/views/member/organization/branchDetail.vue#L17-L19`）
- **边界/异常**：机构简介或机构信息接口请求自身 reject（网络/HTTP 异常） → loadGuide 与 loadBranchInfo 均无 try/catch，await 抛出后由 created（以及 $route.query watch）中未 await 的调用形成未捕获 rejection：简介正文与标题/换届状态保持初始值（intro='' 显示「暂无简介」、branchName 回退 query 值），loadGuide 后续的 chamberGuideDetail 不再发起。（`src/views/member/organization/branchDetail.vue#L231-L237`, `src/views/member/organization/branchDetail.vue#L272-L278`, `src/views/member/organization/branchDetail.vue#L289-L302`, `src/plugins/axios.js#L325-L351`）
- **边界/异常**：/admin/organization/sessions 返回 errno !== 0 → loadSessions 的 if (res.errno === 0) 不成立且无 else 分支，既不选定届期也不回退任职列表，成员表格保持空、memberTotal 为 0。（`src/views/member/organization/branchDetail.vue#L304-L332`）
- **边界/异常**：届期列表成功但既无查询指定的 pendingSessionId 也无 current === true 的届期 → this.sessionId 置为 null，members 清空、memberTotal=0，不发起 sessionMembers 请求（也不会自动回退 offerList）。（`src/views/member/organization/branchDetail.vue#L311-L321`）
- **边界/异常**：triggerImport 时 this.sessionId 为空，或 startingImport 时 file/sessionId 为空 → 分别提示『请先选择届期』/『请先上传导入文件』/『届期信息已失效，请关闭后重新打开』并中止，均不发起导入请求。（`src/views/member/organization/branchDetail.vue#L381-L389`, `src/views/member/organization/branchDetail.vue#L405-L413`）
- **边界/异常**：submitProgress 时 occurTime 或 content 为空，或接口返回 errno !== 0 → 前者提示『请填写发生时间和内容』并 return；后者 `if (res.errno !== 0) return this.$message.warning(res.errmsg)`，不显示成功提示、不关闭弹窗、不刷新列表。（`src/views/member/organization/branchDetail.vue#L512-L538`）
- **边界/异常**：删除历程时在 $confirm 弹窗点击取消 → await this.$confirm 抛错且函数无 try/catch，deleteBranchProgress 请求不会发出，页面不会刷新；deleteProgress 为 async 而 @click 未接住该 rejection，控制台会出现未处理的 promise 异常提示。（`src/views/member/organization/branchDetail.vue#L541-L546`）
- **边界/异常**：导入弹窗中选择了 Excel 文件但未点击「开始导入」 → beforeUpload 返回 false，文件只在本地暂存（offerImportData.file），不会上传到 file_upload_excel；beforeUpload 内部也未做文件类型/大小校验，仅依赖 accept='.xls,.xlsx' 的浏览器过滤。（`src/views/member/organization/branchDetail.vue#L95-L100`, `src/views/member/organization/branchDetail.vue#L398-L403`）
- **边界/异常**：历程附件为空字符串时提交，或已选附件超过 5 个 → attachments 提交为 null（`this.progressForm.attachments || null`）；超过 5 个附件时 on-exceed 提示『最多上传5个附件』不再追加。（`src/views/member/organization/branchDetail.vue#L523`, `src/views/member/organization/branchDetail.vue#L531`, `src/views/member/organization/branchDetail.vue#L508-L510`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：导入弹窗使用全局注册的 xhy-el-dialog（非本页 components 声明的共享组件），其遮罩关闭/层级行为由全局实现决定；弹窗内 el-upload 的 :action 绑定 this.$config.file_upload_excel，但 before-upload 返回 false，实际不会走该 action 上传。（`src/views/member/organization/branchDetail.vue#L82`, `src/views/member/organization/branchDetail.vue#L95-L99`）
- **[other]**（`refId=None`）：「历届」跳转目标 /user/sessionSet 仅接收 mode='org'、orgName、branchId 以及总会场景的 headquarters=1，这些参数的语义与目标页行为由 user__sessionSet 页面定义，本页不解析返回值。（`src/views/member/organization/branchDetail.vue#L280-L287`）
