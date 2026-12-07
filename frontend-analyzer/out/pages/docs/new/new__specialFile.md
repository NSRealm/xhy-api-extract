# `/new/specialFile` — 信息发布 > 文件库

- **`pageId`**：`new__specialFile` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/publish/specialFile/specialFileList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L716-L723`

## 一、页面概览

「文件库」页（/new/specialFile）位于「信息发布 -> 文件库」，是协会可下载文件的分类、阅读权限与上下线管理台。created 以 await 串行先取文件库分类（GET /admin/classification/getList，type=5）再取列表（GET /admin/specialFile/list），并在列表存在 sortOrder 为 0 的行时自动调用 GET /admin/specialFile/initSort 初始化排序号，同时（不等待 initSort 返回）再拉一次列表；mounted 绑定拖拽排序。表格由共享组件 xhy-table 承载勾选与批量删除，序号列由 sort-order 组件改排序号、DraggedSvg 提供拖拽手柄（落点经 specialFileMove 提交，该函数不在本页契约 apiCalls 中）。添加/编辑弹窗按「按会员等级 / 按会员标签」维护阅读权限，文件先经 cosUploadFileObj 直传 COS，再提交 POST /admin/specialFile/save 或 /admin/specialFile/batchSave；行内另有上线/下线（save）、下载（XMLHttpRequest 取 Blob 后经 a 标签 download 属性另存）、单条删除、小程序码与阅读列表跳转。「短链接」按钮写死 v-if="false"、置顶列被整段注释，两者对应的方法在现网无入口、不可达。左侧菜单显隐由 permission.js 按后端 res.path 重算，路由准入只校验登录态；15 个调用点中 14 个为 MATCHED_EXACT、汇聚为 13 条 xhy-api 路由（/admin/specialFile/save 由 c006、c013 共用）均需 Bearer Token；另有 1 个调用点（/admin/specialFile/onTop，c015）只有前端地址、后端无对应映射且置顶列已注释无入口。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「信息发布 -> 文件库」进入 /new/specialFile，也可由已登录管理员通过 URL 直接打开。页内可跳出三条路径：「文件分类」push 到 /new/specialFileTag、「阅读次数」图标 push 到 /new/specRead（带 id/title/type=special）、状态列「通知」图标 push 到 /notice/msgSend（带 msgType=94 与 id）。
- **URL 参数**：本页不读取 $route.query 与 $route.params：page（默认 1）、size（默认 10）、keyword、tagId 均由 data 与页面控件维护，跳转时只向子页面传参（不接收参数）。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/specialFile`） · 静态隐藏：`False`
- 路由在 asyncRouterMap 中声明，未设置 staticHidden、未配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内，因此静态声明不构成最终显隐结论。
- 运行时由 permission.js 第 42–44 行重算 child.meta.hidden：本路由没有 adminPerm，于是按后端返回的 res.path 是否包含 /new/specialFile 决定——后端菜单下发该路径时左侧显示「信息发布 -> 文件库」，未下发时隐藏；该计算只影响左侧导航显隐。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 whiteList 免登录白名单内（isWhiteList: false）且 requiresLogin 为真：permission.js 第 160–168 行检查 getShId() / getAdminId() / getAuthorization()，任一为空即 next({ path: '/login' })，未登录无法进入。
- 登录后 router.addRoutes 全量注册 asyncRouterMap 动态路由，beforeEach 只按登录态与 to.matched 上的 meta.adminPerm 拦截；本路由无 adminPerm、无 proRouter 物理裁剪，已登录管理员可直接通过 URL 打开，菜单路径只作用于第一层显隐。

### 2.3 页内控件门控（`uiElementGuards`）
- 批量删除入口位于 xhy-table 的 #batch 插槽（表格勾选后出现的批量操作条），点击执行 batchDeleteSpecialFiles；勾选状态由 @selection-change="handleTableSelectionChange" 维护到 selectedRowList。
- 「短链接」按钮写死 v-if="false"，现网恒不渲染；「置顶」列在模板中被 <!-- ... --> 整段注释，行内不出现「已置顶 / 未置顶」按钮。
- 「通知」图标仅在该行 scope.row.publishStatus === true 时渲染（已上线文件可推送）；状态列同条件显示「已上线」，否则显示橙色「已下线」。
- 添加/编辑弹窗的「上传方式」开关仅在新增态渲染（v-if="isAdd"）；「文件名:」表单项在批量态隐藏（v-show="!isBatch"）；「已选文件」列表仅在 isBatch && batchFiles.length 时出现。
- 阅读权限 radio 决定后续字段：addObj.permissionType === 1 渲染「会员等级」下拉（v-if），否则渲染「会员标签」下拉（v-else，filterable）；切换 radio 时 handlePermissionTypeChange 会同时清空 roleCode 与 permissionTagId。
- 会员标签下拉在选择值已不在标签分组内、且 permissionTagsLoaded 为真时，额外渲染一条 disabled 的「原会员标签已删除」选项（v-if="addObj.permissionTagId && !permissionTagExists && permissionTagsLoaded"）。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：13 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 15 个调用点落在 14 条不同请求路径上（13 条为已匹配的 xhy-api 后端路由、1 条仅前端有地址）：其中 14 个调用点的 backendMatch 状态为 MATCHED_EXACT、服务归属为 xhy-api，覆盖 /admin/classification/getList、/admin/tag/groupList、/admin/specialFile/list、/admin/specialFile/roleCodes、/admin/specialFile/initSort、/admin/specialFile/save（c006 与 c013 共用）、/admin/specialFile/batchSave、/admin/specialFile/batchDelete、/admin/specialFile/delete、/admin/sms/getWxCode、/admin/sms/getShortLink、/admin/chamberConfig/globalConfig 与 /admin/chamberConfig/updateGlobalConfig 共 13 条路径；仅 /admin/specialFile/onTop（c015）为 UNMATCHED_FRONTEND_ONLY——后端 AdminSpecialFileController 只映射 list/roleCodes/initSort/save/batchSave/delete/batchDelete/move，没有 onTop，且模板中的置顶列已被整段注释、无调用入口。已匹配的接口都需经 Spring Security AuthenticationFilter 与 com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；全局 Axios 封装自动注入 shId / branchId，并附加 MD5 签名（sign + signTimeStamp）与 X-CONSOLE-VERSION 头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（created 的首个动作：await 阻塞 created 内的后续步骤，但不阻塞随后同步进入的 mounted） → created 首个动作是 await this.getSpecialFileTags()：内部以 { shId: this.$getShId(), page: 1, size: 1000, type: 5 } 调用 classificationList（type 5 表示文件库分类），成功后 this.specialFileTagList = res.data.list，并向数组追加哨兵项 { id: -1, tagName: '未分类' }；该函数用 new Promise 包裹并在 then 内 resolve(1) 以支持 await 串行。（覆盖 `callId`: new__specialFile__c011__classificationList）；结果：顶部「分类」下拉与表单「分类」下拉获得选项（含「未分类」= -1），并成为后续 getList 反查 tagName 的数据源；errno !== 0 时只 $message.warning(res.errmsg)，specialFileTagList 保持空数组且不追加「未分类」。 （证据：`src/views/publish/specialFile/specialFileList.vue#L308-L309`, `src/views/publish/specialFile/specialFileList.vue#L621-L643`, `src/views/publish/specialFile/specialFileList.vue#L631-L636`）
2. **[mounted]** 条件：无条件（created 因首个 await 让出控制权后 Vue 同步进入 mounted，此时分类请求尚未返回、列表请求也还没发出） → mounted 调用 initializeSortable() → initDraggableUtil({ context: this, apiMethod: specialFileMove })：以页面中 .el-table__body-wrapper tbody 为容器、`.draggedSvg` 为拖拽手柄创建 Sortable 实例（默认 3 秒节流、拖动时自动滚动），callback 默认取 context.getList。；结果：表格 tbody 上挂好 Sortable 实例（此后 getList 填充的行同样可拖），行可按住 DraggedSvg 手柄拖动；落点变化后由工具方法调用 specialFileMove 提交新顺序，errno === 0 时回调 getList() 刷新，errno !== 0 时把列表还原为拖动前顺序；Promise 异常分支只 console.error('排序操作失败:', err)，不回滚也不提示。 （证据：`src/views/publish/specialFile/specialFileList.vue#L362-L364`, `src/views/publish/specialFile/specialFileList.vue#L435-L440`, `src/utils/sortOrder.js#L75-L127`）
3. **[created]** 条件：无条件（分类请求 resolve 后，由 created 内的第二个 await 串行发起） → await this.getList()：组装 params = { shId: this.$getShId(), page: this.page, size: this.size, keyword: this.keyword }，`if (this.tagId)` 成立时追加 tagId；await listSpecialFile(params) 后先清空选中态（this.selectedRowList = [] 与 this.$refs.Table?.clearSelection?.()），再取 res.data.total，并把 res.data.list 逐行补 handledFileSize = bytesToSize(item.fileSize)、index = (page - 1) * size + i + 1 以及按 specialFileTagList 反查的 tagName。（覆盖 `callId`: new__specialFile__c008__listSpecialFile）；结果：表格渲染文件名 / 类型 / 大小 / 阅读权限 / 分类 / 阅读次数 / 状态等列，顶部「文件数量」取 total；errno !== 0 时提示 res.errmsg 并在 then 内提前返回，列表保持上一次结果。 （证据：`src/views/publish/specialFile/specialFileList.vue#L311`, `src/views/publish/specialFile/specialFileList.vue#L544-L571`, `src/views/publish/specialFile/specialFileList.vue#L554-L569`）
4. **[created]** 条件：仅在 `this.list.filter(e => e.sortOrder === 0).length > 0`（列表中存在排序号为 0 的记录）时成立 → 列表请求返回后 created 第三步调用 this.checkIfInit()（未 await）：过滤出 sortOrder === 0 的行，若存在则发起 initSortOrder({ shId: this.$getShId() }) 初始化排序号，紧接着再调用一次 this.getList() 重新拉取列表。（覆盖 `callId`: new__specialFile__c010__initSortOrder）；结果：首次进入（后端尚未分配排序号）时发起排序号初始化并立即再拉一次列表；两处调用都没有 await，initSortOrder 与随后那次 listSpecialFile 可能并发返回，序号列显示第二次列表返回时的值，initSort 完成后不会再自动刷新。 （证据：`src/views/publish/specialFile/specialFileList.vue#L312`, `src/views/publish/specialFile/specialFileList.vue#L591-L602`, `src/views/publish/specialFile/specialFileList.vue#L599-L600`）

## 四、用户核心交互流

### 按文件分类或文件名筛选列表（`flow_filter_and_search`）
- **触发入口**：`「请选择类别(默认全选)」下拉 / 「输入文件名搜索」输入框` / `@change="handleChangeTag"（分类）；@input="searchFile"（文件名）`（`src/views/publish/specialFile/specialFileList.vue#L7-L15`）
- **前置条件**：分类下拉选项来自 created 的 classificationList（含 id = -1 的「未分类」）
  1. 条件：仅在分类下拉变更时 → handleChangeTag() 直接调用 getList()，params 中 `if (this.tagId)` 成立才追加 tagId（选「未分类」时 tagId = -1 也会上送）；方法内不重置页码。 → 结果：按所选分类重新拉取当前页列表，分类列由 tagName 反查展示（与首屏同一调用点，已由 lifecycleInit 覆盖）。 （`src/views/publish/specialFile/specialFileList.vue#L611-L613`, `src/views/publish/specialFile/specialFileList.vue#L544-L553`）
  2. 条件：仅在文件名输入框输入（含 clearable 清空）时 → searchFile() 先把 this.page 置 1，再调用 getList()，keyword 进入查询参数。 → 结果：从第 1 页按文件名匹配重新拉取，表格与「文件数量」刷新。 （`src/views/publish/specialFile/specialFileList.vue#L14-L15`, `src/views/publish/specialFile/specialFileList.vue#L461-L464`）

### 打开文件设置并保存下载/展示开关（`flow_special_setting`）
- **触发入口**：`文件设置` / `@click="specialSet"`（`src/views/publish/specialFile/specialFileList.vue#L18`）
- **前置条件**：弹窗标题固定为「文件设置」，两个开关分别为「文件列表完全展示」与「允许用户下载文件」
  1. 条件：无条件 → specialSet() 调用 globalConfig({ shId: this.$getShId() })，在 then 内直接置 specialVis = true 打开弹窗，并把 res.data 的 fileDownloadEnable / fileShowAll 回填到两个 el-switch。（`callId`: new__specialFile__c004__globalConfig） → 结果：弹窗展示当前「文件列表完全展示」「允许用户下载文件」的开关状态；该 then 回调没有 errno 判断，errno !== 0 或 res.data 缺失时两个开关取到 undefined；若请求在网络 / HTTP 层直接 reject，then 不执行、弹窗不打开，且该 promise 没有 catch。 （`src/views/publish/specialFile/specialFileList.vue#L441-L448`, `src/views/publish/specialFile/specialFileList.vue#L249-L267`）
  2. 条件：仅在点击弹窗「确 定」时 → submitSpecial() 调用 updateGlobalConfig({ fileDownloadEnable: this.fileDownloadEnable, fileShowAll: this.fileShowAll, shId: this.$getShId() }) 提交，并按 `this.$message[res.errno === 0 ? 'success' : 'warning'](res.errmsg)` 提示，errno === 0 时置 specialVis = false 关闭弹窗。（`callId`: new__specialFile__c005__updateGlobalConfig） → 结果：配置写回后端并关闭弹窗；errno !== 0 时保留弹窗并展示后端提示；网络 / HTTP 层失败时 then 不执行（无 catch），弹窗保持打开。 （`src/views/publish/specialFile/specialFileList.vue#L450-L459`, `src/views/publish/specialFile/specialFileList.vue#L264`）

### 跳转文件分类设置页（`flow_go_special_file_tag`）
- **触发入口**：`文件分类` / `@click="goSpecialFileTag"`（`src/views/publish/specialFile/specialFileList.vue#L19`）
  1. 条件：无条件 → goSpecialFileTag() 执行 this.$router.push({ path: '/new/specialFileTag' })。 → 结果：离开文件库列表，进入「文件分类」设置页。 （`src/views/publish/specialFile/specialFileList.vue#L604-L609`）

### 添加单个文件并提交（`flow_add_file`）
- **触发入口**：`添加文件` / `@click="clickAddFile"`（`src/views/publish/specialFile/specialFileList.vue#L20`）
- **前置条件**：弹窗内须先上传文件（COS）并填写文件名；阅读权限为「按会员等级」时须选会员等级；为「按会员标签」时须选到有效的会员标签
  1. 条件：无条件 → clickAddFile()：initAddObjValue() 重置 addObj（permissionType 1、publishStatus true、tagId -1）与 isBatch / batchFiles，置 dialogVisible_add = true、isAdd = true；随后按源码顺序同步连续调用 getRoleCode() 与 getPermissionTagGroups()（两者均未 await，请求异步并发完成）。（`callId`: new__specialFile__c009__getRoleCodesList, new__specialFile__c001__getTagGroupList） → 结果：弹窗打开且标题为「文件添加」；会员等级下拉由 roleCodes 数组（每项 { roleCode: Object.keys(list[i])[0] * 1, value: Object.values(list[i])[0] }）填充，会员标签下拉按 permissionTagGroups 的 groupName 分组渲染，permissionTagsLoaded 置真表示加载完成。 （`src/views/publish/specialFile/specialFileList.vue#L680-L687`, `src/views/publish/specialFile/specialFileList.vue#L573-L589`, `src/views/publish/specialFile/specialFileList.vue#L370-L387`）
  2. 条件：仅在单个上传模式（新增态默认 isBatch = false） → 选择文件触发 el-upload 的 :http-request="httpRequestCos" → cosUploadFileObj({ filePath: file, typeName: 'spec', type: 'file' })；成功后进 on-success 的 uploadSuccess(res, file)：把返回地址写入 addObj.fileUrl，并按文件名去扩展名得到 addObj.fileName / fileSuffix、按 file.size 得到 fileSize，提示「上传成功」。 → 结果：文件二进制经 COS SDK 直传（不走业务接口的 multipart 上传），弹窗内按钮文案变为「重新上传」，提交时只上送 COS 地址与元信息。 （`src/views/publish/specialFile/specialFileList.vue#L139-L153`, `src/views/publish/specialFile/specialFileList.vue#L689-L718`）
  3. 条件：仅在点击弹窗「确 定」时 → submit_add() 先按阅读权限校验：addObj.permissionType === 2 时依次校验 permissionTagsLoading（提示「会员标签加载中」）、permissionTagsLoaded（「会员标签未加载成功，请重新打开后重试」）、permissionTagExists（「请选择有效的会员标签！」）；否则 roleCode 为空提示「请选择会员等级！」。通过后 isBatch 为真走 handleBatchUpload()，否则 handleSingleUpload()。 → 结果：校验不通过时只提示不发请求；通过后进入对应的提交分支。 （`src/views/publish/specialFile/specialFileList.vue#L466-L480`, `src/views/publish/specialFile/specialFileList.vue#L243`）
  4. 条件：仅在单个上传分支（isBatch 为 false） → handleSingleUpload()：再校验 addObj.fileName（「请输入文件名！」）与 addObj.fileUrl / fileSize / fileSuffix（「请上传文件！」），组装 shId、fileName、fileUrl、fileSize、fileSuffix、roleCode（permissionType === 1 时取值，否则 null）、permissionType、permissionTagId（permissionType === 2 时取值，否则 0）、publishStatus、tagId；编辑态（isAdd === false 且 addObj.id 存在）额外附加 id，然后调用 saveSpecialFile。（`callId`: new__specialFile__c006__saveSpecialFile） → 结果：按 res.errno 提示 success / warning；errno === 0 时依次 getList() 刷新列表、initAddObjValue() 重置表单、dialogVisible_add = false 关闭弹窗。 （`src/views/publish/specialFile/specialFileList.vue#L483-L514`, `src/views/publish/specialFile/specialFileList.vue#L502-L504`）

### 批量上传文件并批量提交（`flow_batch_upload`）
- **触发入口**：`「批量上传」开关 / 「选择文件(最多10个)」按钮 / 隐藏 file input` / `el-switch v-model="isBatch"（active-text 批量上传）；@click="triggerBatchFileSelect"；input @change="handleBatchFileSelect"`（`src/views/publish/specialFile/specialFileList.vue#L128-L132`, `src/views/publish/specialFile/specialFileList.vue#L156-L166`）
- **前置条件**：处于新增态（「上传方式」开关 v-if="isAdd" 才渲染）并已切到批量上传；单次选择后累计文件数不超过 10 个
  1. 条件：无条件（选择文件后立即处理） → triggerBatchFileSelect() 触发 this.$refs.batchFileInput.click()；input 变更后 handleBatchFileSelect(event)：先做总量校验 `this.batchFiles.length + files.length > 10`（提示「最多支持10个文件，当前已有 N 个，只能再选择 M 个」并清空 input 返回），再以统一 loading 逐个 `await this.uploadSingleFile(file, true)`（内部同样是 cosUploadFileObj），每个成功结果交 processBatchFile 按 fileName + fileSuffix 去重（重复即提示「文件 X 已存在，跳过重复文件」并返回 false）。 → 结果：结束后清空 input 并汇总提示「处理完成：新增 X 个文件，跳过 Y 个重复文件，Z 个文件上传失败，共 N 个文件」，成功的文件累积进 batchFiles 待提交。 （`src/views/publish/specialFile/specialFileList.vue#L725-L845`）
  2. 条件：仅在 isBatch && batchFiles.length 成立时（已选文件列表渲染） → 「清空」调用 clearBatch() 把 batchFiles 置空；每项「删除」调用 removeBatchItem(idx)，用 splice 移除对应项；文件大小由 formatBytes 现算展示。 → 结果：待上传列表实时更新，数量角标与「继续添加文件 / 选择文件」文案随之变化。 （`src/views/publish/specialFile/specialFileList.vue#L177-L199`, `src/views/publish/specialFile/specialFileList.vue#L846-L860`）
  3. 条件：仅在点击弹窗「确 定」且 isBatch 为真时 → submit_add() → handleBatchUpload()：校验 batchFiles 非空（「请先上传文件」）与不超过 10（「最多支持上传10个文件」），把每个文件映射为含 shId / fileName / fileUrl / fileSize / fileSuffix / roleCode / permissionType / permissionTagId / publishStatus / tagId 的对象数组，整数组调用 batchSaveSpecialFile(files)。（`callId`: new__specialFile__c007__batchSaveSpecialFile） → 结果：按 res.errno 提示；errno === 0 时 getList() 刷新、initAddObjValue() 重置、关闭弹窗，一次写入整批文件。 （`src/views/publish/specialFile/specialFileList.vue#L517-L542`）

### 编辑已有文件的权限与分类（`flow_edit_file`）
- **触发入口**：`编辑` / `@click="handle_update(scope.row)"（行内按钮）`（`src/views/publish/specialFile/specialFileList.vue#L101`）
- **前置条件**：该行存在 id，否则提示「操作有误」
  1. 条件：无条件（点击后先校验 row.id） → handle_update(row)：`if (!row.id) return this.$message.warning("操作有误")`；随后 initAddObjValue() 再 Object.assign(this.addObj, row)，并把 permissionType 规范为 Number(row.permissionType || 1)、permissionTagId 与 roleCode 转为 Number 或 null；同样调用 getRoleCode() 与 getPermissionTagGroups()（未 await），最后置 isAdd = false、isBatch = false、batchFiles = []、dialogVisible_add = true。（`callId`: new__specialFile__c009__getRoleCodesList, new__specialFile__c001__getTagGroupList） → 结果：弹窗标题变为「文件修改」并回填该行数据，「上传方式」开关隐藏（v-if="isAdd" 不成立），再次「确 定」时由 handleSingleUpload 带上 addObj.id 走覆盖保存（对应 saveSpecialFile 的编辑分支）。 （`src/views/publish/specialFile/specialFileList.vue#L861-L877`, `src/views/publish/specialFile/specialFileList.vue#L125-L132`, `src/views/publish/specialFile/specialFileList.vue#L502-L504`）

### 上线或下线文件（`flow_toggle_publish_status`）
- **触发入口**：`{{ scope.row.publishStatus === true ? '下线' : '上线' }}` / `@click="handle_offline(scope.row)"（行内按钮）`（`src/views/publish/specialFile/specialFileList.vue#L105-L107`）
- **前置条件**：row.id 非空，否则提示「操作有误」；需在 $confirm 二次确认框点「确定」
  1. 条件：无条件（点击后先校验 row.id） → handle_offline(row)：`if (!row.id)` 提示「操作有误」；await this.$confirm(`您确定要${row.publishStatus ? '下线' : '上线'}此文件吗？`, '提示', { type: 'warning' })，确认后调用 saveSpecialFile({ shId: this.$getShId(), publishStatus: !row.publishStatus, id: row.id })——只提交这三个字段完成状态翻转。（`callId`: new__specialFile__c013__saveSpecialFile） → 结果：按 res.errno 提示 res.errmsg 并 getList() 刷新，状态列在「已上线」与「已下线」之间切换。 （`src/views/publish/specialFile/specialFileList.vue#L918-L932`）

### 把已上传的文件下载到本地（`flow_download_file`）
- **触发入口**：`下载` / `@click="handle_download(scope.row)"（操作列行内按钮）`（`src/views/publish/specialFile/specialFileList.vue#L102`）
- **前置条件**：该行 fileUrl 可访问；按钮本身不校验 row.id、上下线状态，也不读取「文件设置」里的「允许用户下载文件」开关
  1. 条件：无条件（点击即触发） → handle_download(row) 直接转调 handleDownload(row.fileUrl, row.fileName)：新建 window.XMLHttpRequest() 对 fileUrl 发 GET、responseType = 'blob'；onload 内用 window.URL.createObjectURL(x.response) 生成临时地址并创建 <a> 元素（href 指向该 blob、download = filename + fileType）后 a.click() 触发浏览器另存；fileType 取自 fileUrl 中最后一个点之后的片段。 → 结果：浏览器把该文件按「fileName + 地址末段后缀」另存到本地；全程直连 fileUrl、不经过业务后端，也没有 errno 判断与进度展示；onerror 时只提示「下载失败!」。 （`src/views/publish/specialFile/specialFileList.vue#L102`, `src/views/publish/specialFile/specialFileList.vue#L895-L915`）

### 删除单个文件（`flow_delete_one`）
- **触发入口**：`删除` / `@click="handle_deleted(scope.row)"（行内按钮）`（`src/views/publish/specialFile/specialFileList.vue#L104`）
- **前置条件**：row.id 非空，否则提示「操作有误」；需在 $confirm 二次确认框点「确定」
  1. 条件：无条件（点击后先校验 row.id） → handle_deleted(row)：await this.$confirm('您确定要删除此文件吗？删除后关联数据会丢失且不可恢复，请谨慎操作！', '提示', { type: 'warning' })，确认后调用 deleteSpecialFile({ shId: this.$getShId(), fileId: row.id })。（`callId`: new__specialFile__c014__deleteSpecialFile） → 结果：按 res.errno 提示后，用 this.delUpdatePage({ oldPage: this.page, data: this.list }) 修正页码（当前页删空且 oldPage > 1 时回退一页），再 getList() 刷新。 （`src/views/publish/specialFile/specialFileList.vue#L933-L946`, `src/common/mixins/commonMixins.js#L67-L73`）

### 批量删除勾选的文件（`flow_batch_delete`）
- **触发入口**：`删除（批量操作条）` / `@click="batchDeleteSpecialFiles"（xhy-table #batch 插槽内）`（`src/views/publish/specialFile/specialFileList.vue#L33-L37`）
- **前置条件**：表格已勾选至少一行（@selection-change="handleTableSelectionChange" 维护 selectedRowList）
  1. 条件：无条件（点击后先校验勾选数量） → batchDeleteSpecialFiles()：`if (!this.selectedRowList.length) return this.$message.warning('请至少选择一个文件！')`；await this.$confirm(`确定要批量删除 ${this.selectedRowList.length} 个文件吗？删除后关联数据会丢失且不可恢复，请谨慎操作！`, '提示', { type: 'warning' }) 包在 try/catch 中（取消即 return）；确认后调用 batchDeleteSpecialFile({ shId: this.$getShId(), fileIds: this.selectedRowList.map(row => row.id).join(',') })。（`callId`: new__specialFile__c012__batchDeleteSpecialFile） → 结果：errno 非 0 时提示后直接 return（不刷新）；成功时 page = this.delUpdatePage({ oldPage, data: this.list, sum: count }) 修正页码，再 await this.getList() 刷新列表与「文件数量」。 （`src/views/publish/specialFile/specialFileList.vue#L653-L677`, `src/views/publish/specialFile/specialFileList.vue#L31-L37`）

### 查看文件的阅读明细列表（`flow_view_reads`）
- **触发入口**：`阅读次数后的眼睛图标（icon-eye）` / `@click="handle_view(scope.row)"`（`src/views/publish/specialFile/specialFileList.vue#L68-L76`）
  1. 条件：无条件 → handle_view(row) 执行 this.$router.push({ path: '/new/specRead', query: { id: row.id, title: row.fileName, type: 'special' } })。 → 结果：进入「文件阅读列表」页，以该文件 id 为 subjectId、type=special 展示阅读明细。 （`src/views/publish/specialFile/specialFileList.vue#L947-L957`）

### 生成文件下载页小程序码（`flow_wx_code`）
- **触发入口**：`小程序码` / `@click.stop="clickWxCode(scope.row)"（行内按钮）`（`src/views/publish/specialFile/specialFileList.vue#L108`）
- **前置条件**：row.id 非空，否则方法首行直接 return
  1. 条件：仅在 row.id 存在时 → clickWxCode(row)：`if(!row?.id) return`；getWxCode({ shId: this.$getShId(), path: 'package-home/pages/fileDown/fileDown', scene: `${row.id}` }) 取小程序码，errno !== 0 时提示后返回；成功时用 this.$alert 以 dangerouslyUseHTMLString 渲染「<p>文件名</p><img src=…>」，标题「小程序码」。（`callId`: new__specialFile__c002__getWxCode） → 结果：弹出带小程序码图片的 MessageBox，可用于分享该文件的下载页入口。 （`src/views/publish/specialFile/specialFileList.vue#L388-L402`）

### 生成并复制文件短链接（现网不可达）（`flow_short_link_unreachable`）
- **触发入口**：`短链接` / `@click.stop="clickShorLink(scope.row)"，按钮同时带 v-if="false"`（`src/views/publish/specialFile/specialFileList.vue#L109`）
- **前置条件**：按钮渲染条件写死为 v-if="false"，恒不成立 —— 该入口在现网无按钮、不可达
  1. 条件：仅在按钮被渲染时（现网 v-if="false" 恒不成立，实际不可达） → clickShorLink(row)：`if(!row?.id) return`；getShortLink({ shId: this.$getShId(), pagePath: 'package-home/pages/fileDown/fileDown', query: `id=${row.id}` })，errno !== 0 时提示后返回；成功时置 shortLinkDialog = true、shortLinkTit = `${row.fileName}-短链接`、shortLinkUrl = res.data；弹窗内点击链接文案调用 copyToClipboard(shortLinkUrl)（创建隐藏 textarea + document.execCommand('copy') 后提示「链接已复制到剪贴板」）。（`callId`: new__specialFile__c003__getShortLink） → 结果：因入口按钮 v-if="false" 恒不渲染，clickShorLink 及其后的短链接弹窗、复制动作在现网均无入口、不可达，属死代码。 （`src/views/publish/specialFile/specialFileList.vue#L109`, `src/views/publish/specialFile/specialFileList.vue#L404-L434`, `src/views/publish/specialFile/specialFileList.vue#L270-L279`）

### 手工修改排序号（`flow_sort_order_input`）
- **触发入口**：`序号列（sort-order 组件，点击排序号变为输入框）` / `@click="updateSortOrder(row)" → el-input @blur="confirmSortOrder" / @keyup.enter.native 触发 blur`（`src/views/publish/specialFile/specialFileList.vue#L43-L47`）
- **前置条件**：该行有 id；确认时排序号需通过 `!sortOrder || sortOrder < 0` 校验，否则提示「请输入正确的排序号！」
  1. 条件：无条件 → sort-order 组件 updateSortOrder(row) 把该行 id 与 sortOrder 写入内部 updateSortOrderObj 并用 v-focus 的 el-input 编辑；sortOrderInput 逐字符过滤非数字 / 负数 / 小数；confirmSortOrder() 用 `!sortOrder || sortOrder < 0` 校验（不通过则提示「请输入正确的排序号！」并退出）、再用 `this.row.sortOrder === sortOrder` 严格相等判断（el-input 输入后是字符串，只有点开未改动直接失焦时命中；重新输入与原值相同的数字仍会提交），通过后按 apiMap['specialFileMove'] 调 specialFileMove({ id, sortOrder })。 → 结果：成功时 $emit('success')，父页 @success="getList" 刷新列表；失败或异常时把输入框还原为该行原 sortOrder。 （`src/views/publish/specialFile/specialFileList.vue#L43-L47`, `src/components/util/sortOrder.vue#L43-L101`, `src/components/util/sortOrder.vue#L1-L10`）

### 拖拽调整文件顺序（`flow_drag_sort`）
- **触发入口**：`行首拖拽手柄（DraggedSvg）` / `mounted 内 initDraggableUtil 以 handle='.draggedSvg' 绑定 Sortable 的 onEnd`（`src/views/publish/specialFile/specialFileList.vue#L40-L42`, `src/utils/sortOrder.js#L75-L78`）
- **前置条件**：表格 body 已渲染（否则 initDraggableUtil 取不到 tbody 会 console.error 并返回 null）；未命中节流：onMove 的自动滚动与 onEnd 共用同一个 isThrottled 标记（onMove 经 throttle 置真、100ms 后复位），拖动末尾 100ms 内松手也会被判为节流中；完成一次落点提交后还有 3 秒冷却（与接口结果无关）
  1. 条件：仅在拖动落点与原点不同（oldIndex !== newIndex）时 → onEnd 取目标行的 sortOrder 作为新值，调用 apiMethod（即 specialFileMove）并附加 shId 与 idParamKey='id'；errno === 0 时执行 callback（默认 context.getList）刷新列表；res.errno !== 0 的分支与节流拦截分支都会把列表深拷贝、清空后重新推回以还原拖动前顺序；Promise 走 .catch 时只 console.error('排序操作失败:', err)，既不回滚也不提示。命中节流（3 秒窗口内再次拖拽，或拖动末尾 100ms 内松手）时先提示「操作过于频繁，请过3秒再试」并还原列表、不提交 API。 → 结果：落点不同才进入提交：errno === 0 时回调 getList() 刷新列表；res.errno !== 0 或命中节流时列表顺序回滚且不提交，请求异常（.catch）时顺序不回滚、只 console.error，也不弹提示或刷新。 （`src/views/publish/specialFile/specialFileList.vue#L40-L42`, `src/utils/sortOrder.js#L45-L56`, `src/utils/sortOrder.js#L79-L81`, `src/utils/sortOrder.js#L82-L127`）

### 置顶 / 取消置顶文件（现网不可达）（`flow_on_top_unreachable`）
- **触发入口**：`已置顶 / 未置顶（该列已被模板注释）` / `原设计为 @click="popupDialog_onTop(row)"，但整列被 <!-- ... --> 注释，现网无绑定`（`src/views/publish/specialFile/specialFileList.vue#L88-L95`）
- **前置条件**：列已被注释，方法无按钮绑定 —— 现网无入口、不可达
  1. 条件：仅在按钮存在时（现网整列注释，实际不可达） → popupDialog_onTop(row)：按 row.onTop 拼「置顶 / 取消置顶」确认文案并 await this.$confirm（整体包在 try/catch 中，取消即静默返回），确认后 onTopSpecialFile({ shId: this.$getShId(), onTop: !row.onTop, id: row.id })，提示 res.errmsg 且 `res.errno === 0 && await this.getList()`。（`callId`: new__specialFile__c015__onTopSpecialFile） → 结果：模板中置顶列被整段注释，该方法无按钮绑定、无入口，属不可达死代码；onTopSpecialFile 在现网不会被触发。 （`src/views/publish/specialFile/specialFileList.vue#L88-L95`, `src/views/publish/specialFile/specialFileList.vue#L959-L975`）

### 对该文件发起消息推送（`flow_send_msg`）
- **触发入口**：`通知（icon-xiaoxi）` / `@click.stop="sendMsg(scope.row)"，渲染条件 v-if="scope.row.publishStatus === true"`（`src/views/publish/specialFile/specialFileList.vue#L83`）
- **前置条件**：该行 publishStatus === true（已上线）才渲染通知图标
  1. 条件：仅在该行已上线时 → sendMsg(row) 执行 this.$router.push({ path: '/notice/msgSend', query: { msgType: 94, id: row.id } })，msgType=94 表示文件库。 → 结果：跳转到消息发送页并预置资源类型 94 与该文件 id，由下游页面完成推送。 （`src/views/publish/specialFile/specialFileList.vue#L977-L983`）

### 翻页或切换每页条数重新加载文件列表（`flow_pagination`）
- **触发入口**：`分页器（layout: total, sizes, prev, pager, next）` / `@size-change="handleSizeChange" / @current-change="handleChangeTag"`（`src/views/publish/specialFile/specialFileList.vue#L117-L121`）
- **前置条件**：首屏 listSpecialFile 已返回并驱动 :total
  1. 条件：仅在切换每页条数时（@size-change） → handleSizeChange(val) 把 this.page 置 1、this.size = val 后调用 getList()。 → 结果：页码回到第 1 页并按新的 size 重新拉取列表。 （`src/views/publish/specialFile/specialFileList.vue#L615-L619`）
  2. 条件：仅在翻页时（@current-change） → 该事件绑定的是 handleChangeTag()（并非分页专用方法），其实现只调用 getList()，沿用 :current-page.sync 已更新的 page（与首屏同一调用点，已由 lifecycleInit 覆盖）。 → 结果：按新页码拉取列表，「文件数量」与表格同步更新。 （`src/views/publish/specialFile/specialFileList.vue#L117-L121`, `src/views/publish/specialFile/specialFileList.vue#L611-L613`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `new__specialFile__c001__getTagGroupList` | getPermissionTagGroups | `GET /admin/tag/groupList` | `27d8d26078a403b8fce0c37488d0581ee3acbe1df9017b69fbd41ebb97d09bc4` | - | `src/views/publish/specialFile/specialFileList.vue#L375` |
| `new__specialFile__c002__getWxCode` | 小程序码 | `GET /admin/sms/getWxCode` | `cf4199b7538c2d3e3e9db44ade012b78f75e4f9805bc81903dc8a9619da243c8` | if(!row?.id) return | `src/views/publish/specialFile/specialFileList.vue#L391-L395` |
| `new__specialFile__c003__getShortLink` | 短链接 | `GET /admin/sms/getShortLink` | `a7353e1a607247881daeaf7d327f12df71930fbe8cffd9b878733b88d3628032` | if(!row?.id) return | `src/views/publish/specialFile/specialFileList.vue#L407-L411` |
| `new__specialFile__c004__globalConfig` | 文件设置 | `GET /admin/chamberConfig/globalConfig` | `c74ce41a7914b00ea3ed122f9cda336b7918befc211c639d58d2204ac9f20fd0` | - | `src/views/publish/specialFile/specialFileList.vue#L442` |
| `new__specialFile__c005__updateGlobalConfig` | 确 定 | `POST /admin/chamberConfig/updateGlobalConfig` | `e179183d22b6b71103fe6c34f6cdcebdca1bdf2afa25d3a8a77bbc16e80658d1` | - | `src/views/publish/specialFile/specialFileList.vue#L451-L455` |
| `new__specialFile__c006__saveSpecialFile` | handleSingleUpload | `POST /admin/specialFile/save` | `375db444d5bd51df7dc19c0f3809bd5afecad938008ba92596a29455997ddad2` | if (!this.addObj.fileName) return this.$message.warning("请输入文件名！"); ; if (!this.addObj.fileUrl \|\| !this.addObj.fileSize \|\| !this.addObj.fileSuffix) { return this.$message.warnin... | `src/views/publish/specialFile/specialFileList.vue#L506` |
| `new__specialFile__c007__batchSaveSpecialFile` | handleBatchUpload | `POST /admin/specialFile/batchSave` | `441c6291be2c3bfb699c0bacce54c2a41fcd07b420beee2c7448ca4eac14413c` | if (!this.batchFiles.length) return this.$message.warning('请先上传文件'); ; if (this.batchFiles.length > 10) return this.$message.warning('最多支持上传10个文件'); | `src/views/publish/specialFile/specialFileList.vue#L534` |
| `new__specialFile__c008__listSpecialFile` | 初始化/加载 | `GET /admin/specialFile/list` | `b896b52a42893c151edab8b73b686b41aa4069209585d6e15bd5bfe9fc15835d` | - | `src/views/publish/specialFile/specialFileList.vue#L554` |
| `new__specialFile__c009__getRoleCodesList` | getRoleCode | `GET /admin/specialFile/roleCodes` | `f2d4aee035ac49551c4694ca153ed9c3b07487341b102c677db67006b8172992` | - | `src/views/publish/specialFile/specialFileList.vue#L574-L576` |
| `new__specialFile__c010__initSortOrder` | checkIfInit | `GET /admin/specialFile/initSort` | `9aa06f85474299efe957f95ea4a51e577caf2063fbcd97bac9900e466333a351` | if (ifInit.length > 0) | `src/views/publish/specialFile/specialFileList.vue#L599` |
| `new__specialFile__c011__classificationList` | getSpecialFileTags | `GET /admin/classification/getList` | `965f01305ce57eca1eed12ea263c3adaeace41e3e5ee142ae1e3a17804b2c62b` | - | `src/views/publish/specialFile/specialFileList.vue#L631` |
| `new__specialFile__c012__batchDeleteSpecialFile` | 删除 | `POST /admin/specialFile/batchDelete` | `538510bce2c96612053a9957c6ce230c482986a473635e05693318e00a0ea55a` | if (!this.selectedRowList.length) { return this.$message.warning('请至少选择一个文件！'); } | `src/views/publish/specialFile/specialFileList.vue#L667-L670` |
| `new__specialFile__c013__saveSpecialFile` | {{ scope.row.publishStatus === true ? '下线' : '上线' }} | `POST /admin/specialFile/save` | `375db444d5bd51df7dc19c0f3809bd5afecad938008ba92596a29455997ddad2` | if (!row.id) return this.$message.warning("操作有误") | `src/views/publish/specialFile/specialFileList.vue#L924-L928` |
| `new__specialFile__c014__deleteSpecialFile` | 删除 | `GET /admin/specialFile/delete` | `25aab22486957af06b6010f0cdff4ce367532f709e11a888669df6e01176eefe` | if (!row.id) return this.$message.warning("操作有误") | `src/views/publish/specialFile/specialFileList.vue#L938-L941` |
| `new__specialFile__c015__onTopSpecialFile` | popupDialog_onTop | `POST /admin/specialFile/onTop` | `UNMATCHED_FRONTEND_ONLY` | - | `src/views/publish/specialFile/specialFileList.vue#L969` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `new__specialFile__c001__getTagGroupList` | `data.list` | `list` | 是 | - | `src/views/publish/specialFile/specialFileList.vue#L377` |
| `new__specialFile__c004__globalConfig` | `data.fileDownloadEnable` | `fileDownloadEnable` | 是 | - | `src/views/publish/specialFile/specialFileList.vue#L445` |
| `new__specialFile__c004__globalConfig` | `data.fileShowAll` | `fileShowAll` | 是 | - | `src/views/publish/specialFile/specialFileList.vue#L446` |
| `new__specialFile__c008__listSpecialFile` | `data.total` | `total` | 是 | - | `src/views/publish/specialFile/specialFileList.vue#L558` |
| `new__specialFile__c008__listSpecialFile` | `data.list` | `list` | 是 | - | `src/views/publish/specialFile/specialFileList.vue#L560` |
| `new__specialFile__c011__classificationList` | `data.list` | `list` | 是 | - | `src/views/publish/specialFile/specialFileList.vue#L634` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
  - `comp__components__column__DraggedSvg`（`src/components/column/DraggedSvg.vue`，确定性：`confirmed`）
  - `comp__components__util__sortOrder`（`src/components/util/sortOrder.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `new__specialFileTag`（参数：无，`src/views/publish/specialFile/specialFileList.vue#L606-L608`）
  - `push` → `new__specRead`（参数：id, title, type，`src/views/publish/specialFile/specialFileList.vue#L949-L956`）
  - `push` → `notice__msgSend`（参数：msgType, id，`src/views/publish/specialFile/specialFileList.vue#L979-L982`）

## 七、副作用与异常边界

- **[file_upload_cos]** `COS（src/api/cos.js#cosUploadFileObj，typeName='spec'、type='file'）`：单个上传经 el-upload 的 :http-request="httpRequestCos"、批量上传经 uploadSingleFile 调用 cosUploadFileObj 把文件直传 COS，返回地址再作为 fileUrl 提交业务接口。（`src/views/publish/specialFile/specialFileList.vue#L689-L697`, `src/views/publish/specialFile/specialFileList.vue#L807-L820`）
- **[shared_component_open]** `comp__components__xhyTable__xhyTable`：主表格由共享组件 xhy-table 承载，提供 #batch 批量操作插槽、#column 列插槽与 @selection-change 勾选事件（勾选结果维护 selectedRowList 供批量删除使用）。（`src/views/publish/specialFile/specialFileList.vue#L24-L115`）
- **[shared_component_open]** `comp__components__util__sortOrder`：序号列使用共享组件 sort-order 编辑排序号，api="specialFileMove"，成功后 $emit('success') 由父页 getList 刷新。（`src/views/publish/specialFile/specialFileList.vue#L43-L47`）
- **[shared_component_open]** `comp__components__column__DraggedSvg`：行首拖拽手柄由共享组件 DraggedSvg 渲染（内含 .draggedSvg 类，供 Sortable 的 handle 匹配）。（`src/views/publish/specialFile/specialFileList.vue#L40-L42`, `src/components/column/DraggedSvg.vue#L1-L19`）
- **[route_navigation]** `new__specialFileTag (/new/specialFileTag)`：「文件分类」按钮 goSpecialFileTag() 通过 this.$router.push({ path: '/new/specialFileTag' }) 跳转文件分类设置页。（`src/views/publish/specialFile/specialFileList.vue#L604-L609`）
- **[route_navigation]** `new__specRead (/new/specRead)`：阅读次数图标 handle_view(row) push 到 /new/specRead，并带 query { id, title: row.fileName, type: 'special' }。（`src/views/publish/specialFile/specialFileList.vue#L947-L957`）
- **[route_navigation]** `notice__msgSend (/notice/msgSend)`：已上线文件的「通知」图标 sendMsg(row) push 到 /notice/msgSend，并带 query { msgType: 94, id: row.id }。（`src/views/publish/specialFile/specialFileList.vue#L977-L983`）
- **[file_export]** `浏览器本地另存（XMLHttpRequest 取 Blob + a[download]，直连该行 fileUrl）`：操作列行内「下载」经 handle_download → handleDownload 对 row.fileUrl 发起 XHR（responseType='blob'），onload 用 createObjectURL 生成临时地址并以 a[download] 触发浏览器把文件保存到本地；失败分支只提示「下载失败!」，不调用任何业务接口，也不读取「文件设置」的 fileDownloadEnable。（`src/views/publish/specialFile/specialFileList.vue#L102`, `src/views/publish/specialFile/specialFileList.vue#L895-L915`）
- **[clipboard]** `document.execCommand('copy')（短链接弹窗）`：短链接弹窗内点击链接文案执行 copyToClipboard：创建隐藏 textarea、select 后 execCommand('copy')，再提示「链接已复制到剪贴板」；因入口按钮 v-if="false"，该能力现网不可达。（`src/views/publish/specialFile/specialFileList.vue#L277`, `src/views/publish/specialFile/specialFileList.vue#L419-L434`）

- **边界/异常**：GET /admin/classification/getList 返回 errno !== 0 → 只 $message.warning(res.errmsg)，specialFileTagList 保持空数组且不追加 { id: -1, tagName: '未分类' }；created 仍继续执行 getList，列表照常展示但分类下拉为空、行分类列反查不到 tagName。（`src/views/publish/specialFile/specialFileList.vue#L631-L641`）
- **边界/异常**：GET /admin/classification/getList 在网络 / HTTP 层直接失败（axios reject，而非 errno !== 0） → getSpecialFileTags 只在 classificationList 的 then 里 resolve(1) 且没有 catch：请求 reject 时外层 Promise 既不 resolve 也不 reject，created 停在第一个 await，后续 getList 与 checkIfInit 都不会执行，列表保持空表；classificationList 的 rejection 也无人处理。（`src/views/publish/specialFile/specialFileList.vue#L621-L643`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：GET /admin/specialFile/list 返回 errno !== 0 → 在 then 内 `if (res.errno !== 0) return this.$message.warning(res.errmsg)` 提前返回：selectedRowList 与 clearSelection 都不会执行，this.list / this.total 保持上一次结果（首屏为空表）。（`src/views/publish/specialFile/specialFileList.vue#L554-L558`）
- **边界/异常**：列表中存在 sortOrder === 0 的记录（后端尚未初始化排序号） → checkIfInit 不加 await 地调用 initSortOrder 并立刻再 getList 一次，两个请求可能并发；若第二次列表先返回，页面会显示排序号为 0 且不会自动再刷新（initSort 完成后没有后续 getList），需手动翻页 / 搜索 / 刷新页面才会恢复；只有 initSort 先返回时第二次列表才带回已初始化的序号。（`src/views/publish/specialFile/specialFileList.vue#L591-L602`）
- **边界/异常**：「短链接」按钮的 v-if="false" → clickShorLink / getShortLink / shortLinkDialog / copyToClipboard 整条链路无按钮入口、不可达（死代码），现网用户无法生成或复制短链接。（`src/views/publish/specialFile/specialFileList.vue#L109`, `src/views/publish/specialFile/specialFileList.vue#L270-L279`, `src/views/publish/specialFile/specialFileList.vue#L404-L434`）
- **边界/异常**：模板中的置顶列被整段 <!-- ... --> 注释 → popupDialog_onTop 无按钮绑定、无入口、不可达（死代码），onTopSpecialFile 在现网不会被调用。（`src/views/publish/specialFile/specialFileList.vue#L88-L95`, `src/views/publish/specialFile/specialFileList.vue#L959-L975`）
- **边界/异常**：「上线/下线」或「删除」的二次确认框点击「取消」，以及确认后请求在网络层失败 → 两个 async 方法都用 await this.$confirm 且方法内没有 try/catch：取消时 $confirm 以 'cancel' reject，await 之后的 saveSpecialFile / deleteSpecialFile 不执行、列表不刷新；该 reject 由 Vue 的事件处理包装交给全局 errorHandler，被 watchError 的 cancel/close 白名单静默忽略，控制台不报错。确认后请求若在网络层失败，saveSpecialFile / deleteSpecialFile 的 .then 链没有 .catch 且未 return 给调用方，会产生浏览器未处理的 rejection，同样不提示 errno、不刷新列表。（`src/views/publish/specialFile/specialFileList.vue#L918-L946`, `src/watchError.js#L27-L28`, `src/plugins/axios.js#L189-L194`）
- **边界/异常**：阅读权限选「按会员标签」但标签仍在加载 / 加载失败 / 所选标签不存在 → submit_add 依次被 permissionTagsLoading（「会员标签加载中」）、permissionTagsLoaded（「会员标签未加载成功，请重新打开后重试」）、permissionTagExists（「请选择有效的会员标签！」）拦截，不发起保存请求。（`src/views/publish/specialFile/specialFileList.vue#L466-L473`, `src/views/publish/specialFile/specialFileList.vue#L357-L361`）
- **边界/异常**：单文件提交时 fileName 为空，或 fileUrl / fileSize / fileSuffix 任一缺失 → handleSingleUpload 分别提示「请输入文件名！」与「请上传文件！」后返回，不发起 saveSpecialFile 请求。（`src/views/publish/specialFile/specialFileList.vue#L483-L487`）
- **边界/异常**：批量选择的文件使累计数超过 10 个 → handleBatchFileSelect 先拦截并提示「最多支持10个文件，当前已有 N 个，只能再选择 M 个」，清空 input 且不上传；提交侧 handleBatchUpload 另有 `this.batchFiles.length > 10` 的二次拦截，提示「最多支持上传10个文件」。（`src/views/publish/specialFile/specialFileList.vue#L736-L740`, `src/views/publish/specialFile/specialFileList.vue#L517-L519`）
- **边界/异常**：顶部分类下拉选中「未分类」（id = -1） → `if (this.tagId)` 对 -1 成立，tagId=-1 会随查询上送；列表行 tagName 按 `specialFileTagList.find(tagItem => tagItem.id === item.tagId)` 反查，行数据 tagId 与分类列表都对不上时分类列显示空字符串。（`src/views/publish/specialFile/specialFileList.vue#L10-L12`, `src/views/publish/specialFile/specialFileList.vue#L551-L553`, `src/views/publish/specialFile/specialFileList.vue#L565-L566`）
- **边界/异常**：行内「编辑」时该行 id 为空 → handle_update 首行 `if (!row.id) return this.$message.warning("操作有误")`，弹窗不打开、不请求角色与标签数据。（`src/views/publish/specialFile/specialFileList.vue#L861-L862`）
- **边界/异常**：批量删除确认框「取消」 → try/catch 捕获 reject 后直接 return，不调用 batchDeleteSpecialFile，勾选状态保持不变。（`src/views/publish/specialFile/specialFileList.vue#L657-L665`）
- **边界/异常**：行内「下载」时 fileUrl 请求失败或返回错误响应 → XHR 的 onerror 只 $message.warning('下载失败!')，不说明原因、不重试、不刷新列表；handleDownload 也没有检查 x.status，HTTP 4xx/5xx 这类有响应的错误仍会走 onload 把错误响应当文件另存。另外下载名后缀由 fileUrl 最后一个点之后的片段拼成，地址末尾不带扩展名时会取到域名/路径片段。（`src/views/publish/specialFile/specialFileList.vue#L899-L915`）

## 八、待核实项与不确定性

- **[other]**（`refId=None`）：拖拽排序与序号列编辑最终都调用 specialFileMove（src/api/specialFile.js），但调用点分别落在 src/utils/sortOrder.js 与 src/components/util/sortOrder.vue 内部，未出现在本页 apiCalls 契约中，因此没有占用任何 callId；其返回结构与 errno 处理按工具方法源码描述。（`src/utils/sortOrder.js#L98-L117`, `src/components/util/sortOrder.vue#L74-L100`）
- **[conditional_shared_component]**（`refId=None`）：xhy-table、sort-order、DraggedSvg 三个共享组件的内部实现（批量操作条渲染细节、排序输入校验、Sortable 实例行为）只按源码可见部分描述，组件内部若再发请求不在本页契约范围。（`src/views/publish/specialFile/specialFileList.vue#L24-L47`）
- **[runtime_dependent]**（`refId=None`）：fileName 与 fileSuffix 并不由上传接口决定：uploadSuccess 与 processBatchFile 都用本地 file.name 经 lastIndexOf('.') 拆分——无点号时 fileName 取原名、fileSuffix 取空串；fileSize 直接取本地 file.size；只有最终落库的 fileUrl 来自 cosUploadFileObj 上传成功后返回的地址，业务后端只保存这些元信息。文件能否被终端用户下载还受「允许用户下载文件」(fileDownloadEnable) 全局开关影响，该开关本身经 /admin/chamberConfig/updateGlobalConfig 修改（后台列表的行内「下载」直连 fileUrl，不读该开关）。（`src/views/publish/specialFile/specialFileList.vue#L689-L697`, `src/views/publish/specialFile/specialFileList.vue#L702-L705`, `src/views/publish/specialFile/specialFileList.vue#L823-L826`, `src/views/publish/specialFile/specialFileList.vue#L450-L458`）
