# `/training/classes` — 在线培训 > 课程内容

- **`pageId`**：`training__classes` · **菜单域**：`training` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/onlineTraining/classes.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3029-L3037`

## 一、页面概览

「课程内容」列表页（/training/classes）位于「在线培训 -> 课程内容」，按 query.id（课程 ID）与 query.tit（课程标题）列出该培训课程下的视频 / 腾讯会议 / 公众号视频 / 文件四类内容，提供章节与发布状态筛选、分页、拖拽与序号排序、单行上线/下线/复制/删除、批量上线/下线/必修/选修/删除、分配章节等管理能力。左侧菜单显隐由后端 res.path 动态重算（只影响导航展示），登录后 URL 直达不被后端菜单路径拦截。列表主体是共享组件 xhy-table（批量操作条走 #batch 插槽，仅有勾选时出现），排序依赖 DraggedSvg 拖拽手柄与 sort-order 序号编辑器；首屏直连 /admin/onlineClassroom/list、/admin/training/sections、/admin/training/courseDetail 三条 xhy-api 接口。页面经「添加/编辑」跳转课程内容编辑页 training__classesEdit，经浏览量图标跳转阅读统计页 new__specRead，经「返 回」执行 router.go(-1)。

## 二、四层权限与入口约束

- **访问入口**：真实可查的入口是「在线课程」列表（/training/training）行内「课程内容」按钮（goContent，query {id, tit}）；继续教育课程列表与继续教育编辑页课程包行内同名的「课程内容」按钮（goTrainingContent）会额外带 isEduc=1；新增课程成功后 trainingUpdate 的「去设置课程内容」确认也会以 {id, tit} 直接跳入。已登录管理员也可直接通过 URL 访问：无 id 时不请求内容列表与课程引用信息，章节请求仍会发出一次（courseId 为 undefined，axios 序列化时省略该参数）。
- **URL 参数**：id=课程 ID（this.id，作为 classroomList 的 courseId、sections 的 courseId、tencentMeetingList 的 subjectId、courseDetail 的 courseId；来自 $route.query.id）；tit=课程标题（写入 this.title 并显示在顶部标题栏与 :title 提示；来自 $route.query.tit）；isEduc=继续教育标记（this.isEduc = Boolean(isEduc || '')，为真时隐藏「腾讯会议」内容类型与「学时」列；来自 $route.query.isEduc）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/training/classes`） · 静态隐藏：`True`
- 本页在异步路由表 asyncRouterMap 中声明了 meta.hidden: true（staticHidden），未配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内
- permission.js 第 42-44 行在登录后按后端返回的角色路径重算 child.meta.hidden：无 adminPerm 的路由取 !checkPathExistence(role, 父路径, /training/classes)，即后端下发该菜单路径时左侧菜单显示、未下发时隐藏（仅决定导航显隐，不影响路由注册与 URL 直达）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由未列入 whiteList 且 requiresLogin 为 true：缺少 shId / adminId / Authorization 时 beforeEach 直接 next({path: '/login'}) 重定向登录页
- 登录后 loadChamberRoutes 拉取协会详情并 router.addRoutes 全量注册动态路由，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截；本路由无 meta.adminPerm，因此不按后端菜单路径拦截 URL 直达，菜单路径只作用于第一层左侧导航显隐，也不存在 proRouter 物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 章节下拉仅在 `sectionList.length` 非 0 时渲染（v-if=`sectionList.length`），「章节」表格列同理；未下发章节时页面无章节筛选
- 内容类型下拉中「腾讯会议」选项受 v-if=`!isEduc` 控制；「学时」列同样受 v-if=`!isEduc` 控制
- 「分配章节 / 批量上线 / 批量下线 / 批量必修 / 批量选修 / 批量删除」整组按钮位于 xhy-table 的 #batch 插槽，而批量条仅在已勾选行数 > 0 时渲染（xhyTable.showBatch = selectedRows.length && $slots.batch）
- 「批量必修」「批量选修」额外受 v-if=`contentType === 1 || contentType === 4` 限制
- 拖拽列（DraggedSvg 手柄）与「序号」列均受计算属性 showSort 控制：`if (this.contentType === 2) return false; if (this.sectionList.length && !this.sectionId) return false;`，即腾讯会议类型或「已有章节但未选章节」时不显示排序能力
- 「浏览」列受 v-if=`[1, 3, 4].includes(contentType)` 控制，列内提供阅读统计图标（点击 handle_view）
- 顶部「内容引用」告警受 v-if=`contentSourceTitle || refCount > 0` 控制；「视频封面/文件封面/课程配图」列头与「课程标题/文件标题」列头按 contentType 动态切换

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：13 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 13 处前端调用点全部命中后端契约（共 13 条路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件（pageStateMixin 的 created 先于页面自身 created 执行；仅当 Vuex pageCommonState 中存有当前 $route.fullPath 的历史快照时才回填到字段） → pageStateMixin.created 把 this.currentRouteName 置为 this.$route.fullPath，再从 this.$store.state.pageCommonState 取出该 key 的历史对象，遍历其属性并在本组件实例存在同名属性时用历史值回填（pageStateObj[pageStateObjKey] ?? this[pageStateObjKey]）；页面随后在 created 里把 needSetDataKeyMixin 设为 ['sectionId', 'contentType', 'publishStatus']，供 beforeDestroy 写回。；结果：再次进入本页时自动恢复上次的章节、内容类型、发布状态三个筛选值。 （证据：`src/common/pageStateMixin.js#L10-L20`, `src/views/onlineTraining/classes.vue#L221-L223`）
2. **[created]** 条件：仅在 `id && this.getVideoAndMeetingList()` 成立（$route.query.id 非空）时发包；pageStateMixin 的 created 已先于页面 created 执行，会把上次留在同一 $route.fullPath 下的 contentType / sectionId / publishStatus 回填，因此 contentType 不一定是初值 1（首次进入才是 1），首屏分支随之为 getList 或 getTencentMeetingList → 解析 $route.query 的 id / tit / isEduc 并赋值 this.id / this.title / this.isEduc（isEduc = Boolean(isEduc || '')），随后 getVideoAndMeetingList() 按（可能已被回填的）contentType 分流：`[1,3,4].includes(contentType)` 时 getList() 以 shId=$getShId()、page、size、courseId=this.id、type=this.contentType 组装参数，sectionId 非空与 publishStatus !== -1 时才追加，GET /admin/onlineClassroom/list；`contentType === 2` 时改走 getTencentMeetingList()（subjectId=this.id、type=1，GET /admin/tencentMeeting/list）。本步与后续 getSectionList（L232）、loadCourseReferenceInfo（L233）按源码顺序同步发起、均未 await，三个请求异步并发完成。（覆盖 `callId`: training__classes__c008__classroomList）；结果：res.errno !== 0 时 $message.warning(res.errmsg) 且列表保持空；成功时 getList 分支写入 list 与 total，腾讯会议分支则仅在 res.data.list 为非空数组时映射为 {…item, type: 2} 写入 list（不改 total）；xhy-table 渲染内容列表，分页条（el-pagination）按 total 独立渲染。 （证据：`src/views/onlineTraining/classes.vue#L225-L230`, `src/views/onlineTraining/classes.vue#L311-L317`, `src/views/onlineTraining/classes.vue#L385-L402`, `src/views/onlineTraining/classes.vue#L318-L337`）
3. **[created]** 条件：无条件（created 中 `this.getSectionList()` 无守卫直接调用，仅内部按 errno 分支） → getSectionList() 以 courseId=this.id 调用 GET /admin/training/sections（未 await），errno !== 0 时 $message.warning(res.errmsg)，否则 this.sectionList = res.data || []。（覆盖 `callId`: training__classes__c002__getSectionList）；结果：章节下拉（v-if=`sectionList.length`）与「章节」列获得数据；同时影响 showSort（有章节但未选章节时隐藏排序列）。 （证据：`src/views/onlineTraining/classes.vue#L232`, `src/views/onlineTraining/classes.vue#L260-L264`, `src/views/onlineTraining/classes.vue#L61-L67`）
4. **[created]** 条件：无条件调用 loadCourseReferenceInfo()，但方法首行 `if (!this.id) return;` 使无课程 id 时直接返回、不发包 → loadCourseReferenceInfo() 以 courseId=this.id 调用 GET /admin/training/courseDetail（未 await），errno !== 0 时直接 return，否则读取 res.data?.refCount 与 res.data?.contentSourceTitle 写入 this.refCount / this.contentSourceTitle。（覆盖 `callId`: training__classes__c001__courseDetail）；结果：顶部「内容引用」告警按 contentSourceTitle / refCount 展示「本课程内容引用自 X」或「该内容被 N 门课程引用，修改会同步到全部」；refCount 同时作为单行删除、批量删除前的同步确认依据。 （证据：`src/views/onlineTraining/classes.vue#L233`, `src/views/onlineTraining/classes.vue#L239-L246`, `src/views/onlineTraining/classes.vue#L32-L37`）
5. **[mounted]** 条件：无条件（mounted 直接调用 `this.initializeSortable()`） → initializeSortable() 调用 initDraggableUtil({context: this, apiMethod: onlineClassroomMove})：在 DOM 中查找 .el-table__body-wrapper tbody 并以 Sortable 绑定（handle: '.draggedSvg'、animation: 100、默认 3 秒节流、callback 默认 context.getList）。此步只注册拖拽事件，不发起任何请求。；结果：表格行可拖拽排序；若 tbody 尚未存在则 console.error 并返回 null，拖拽排序不可用。 （证据：`src/views/onlineTraining/classes.vue#L235-L237`, `src/views/onlineTraining/classes.vue#L287-L292`, `src/utils/sortOrder.js#L27-L43`, `src/utils/sortOrder.js#L75-L77`）

## 四、用户核心交互流

### 按章节 / 内容类型 / 发布状态筛选课程内容（`flow_filter_content`）
- **触发入口**：`章节下拉（选择章节）、内容类型下拉（请选择类型）、状态下拉（请选择状态）` / `@change=「changeType()」（章节、内容类型）与 @change=「search()」（发布状态）`（`src/views/onlineTraining/classes.vue#L7-L23`）
- **前置条件**：章节下拉仅在 sectionList.length 非 0 时渲染；「腾讯会议」类型选项受 !isEduc 控制，继续教育场景下不可选
  1. 条件：无条件 → changeType() 先把 this.list 置空、page 重置为 1，再调用 getVideoAndMeetingList() 按 contentType 分流；状态下拉走 search() → changeType()（同样清空并回到第 1 页）。 → 结果：旧列表立即清空，避免筛选后短暂展示上一条件的数据。 （`src/views/onlineTraining/classes.vue#L305-L317`, `src/views/onlineTraining/classes.vue#L381-L383`）
  2. 条件：仅在 `[1,3,4].includes(this.contentType)` 成立时 → getList() 组装 shId、page、size、courseId=this.id、type=this.contentType，sectionId 非空与 publishStatus !== -1 时追加，GET /admin/onlineClassroom/list。（`callId`: training__classes__c008__classroomList） → 结果：列表与 total 更新为对应类型（视频 / 公众号视频 / 文件）的内容。 （`src/views/onlineTraining/classes.vue#L385-L402`）
  3. 条件：仅在 `this.contentType === 2` 成立时 → getTencentMeetingList() 以 shId=$getShId()、subjectId=this.id、type=1、page、size（并按需追加 sectionId、publishStatus）调用 GET /admin/tencentMeeting/list；成功后把 res.data.list 逐项映射为 { ...item, type: 2 } 覆盖写入 this.list。（`callId`: training__classes__c005__tencentMeetingList） → 结果：列表切换为腾讯会议内容；仅当 `Array.isArray(res.data.list) && res.data.list.length` 为真时赋值，否则列表保持清空后的空数组。 （`src/views/onlineTraining/classes.vue#L318-L337`）

### 翻页与切换每页条数重新拉取内容（`flow_pagination`）
- **触发入口**：`分页条（total、sizes、prev、pager、next）` / `@current-change=「getVideoAndMeetingList」 / @size-change=「search」`（`src/views/onlineTraining/classes.vue#L139-L143`）
- **前置条件**：有数据（total > 0）时才产生可翻页页码；page-size 可选 pageSizeArrayMixin（全局 commonMixins 提供的 [10, 20, 50, 100]）
  1. 条件：无条件 → 页码变化直接触发 getVideoAndMeetingList() 按 contentType 再次请求 GET /admin/onlineClassroom/list 或 GET /admin/tencentMeeting/list；每页条数变化走 search() → changeType()，把 page 重置为 1 后再请求。 → 结果：按新页码/新条数刷新列表与 total，保留当前章节、类型、发布状态筛选条件。 （`src/views/onlineTraining/classes.vue#L139-L143`, `src/views/onlineTraining/classes.vue#L305-L317`）

### 新增或编辑课程内容（跳转编辑页）（`flow_add_edit_navigate`）
- **触发入口**：`右上角「添加」按钮、行内「编辑」按钮` / `@click=「update()」 / @click=「update(scope.row)」`（`src/views/onlineTraining/classes.vue#L26`, `src/views/onlineTraining/classes.vue#L128`）
- **前置条件**：新增时 row 为空对象；编辑时行数据需带 id；type 取当前列表的 contentType（视频 / 腾讯会议 / 公众号视频 / 文件）
  1. 条件：无条件 → update(row = {}) 组装 query = {id: row.id, type: this.contentType, isEduc: this.isEduc*1}；`if (!query.id) query.courseId = this.id` 为新增补上所属课程 ID，随后 $router.push({path: '/training/classesEdit', query}) 跳转课程内容编辑页 training__classesEdit。 → 结果：进入编辑页；编辑已有内容时 query 带 id（编辑页据此拉详情并锁定内容类型），新增时带 courseId。 （`src/views/onlineTraining/classes.vue#L339-L351`）

### 查看内容阅读统计（`flow_view_read_stats`）
- **触发入口**：`「浏览」列内的眼睛图标（icon-eye）` / `@click=「handle_view(scope.row)」`（`src/views/onlineTraining/classes.vue#L118-L124`）
- **前置条件**：「浏览」列仅在 `[1, 3, 4].includes(contentType)` 时渲染，腾讯会议类型无此入口
  1. 条件：无条件 → $router.push({path: '/new/specRead', query: {id: row.id, title: row.title, type: 'trainingVideo'}}) 跳转阅读统计页 new__specRead，把内容 id、标题与固定 type=trainingVideo 传给目标页。 → 结果：打开该条培训内容的阅读（浏览）记录列表。 （`src/views/onlineTraining/classes.vue#L293-L303`）

### 上线或下线单条内容（`flow_toggle_online`）
- **触发入口**：`行内按钮文案随状态切换：publishStatus 为真显示「下线」，否则「上线」` / `@click=「online(scope.row)」`（`src/views/onlineTraining/classes.vue#L129-L131`）
- **前置条件**：行数据需带 id（`if (!id) return`）；$confirm 二次确认，取消则中断
  1. 条件：无条件 → 弹 $confirm(`您确定要将【${title}】${publishStatus ? '下线' : '上线'}吗？`, '提示', {type: 'warning'})，确认后取 params = {id, publishStatus: publishStatus ^ 1}。 → 结果：用户取消时接口不调用，按钮状态保持不变。 （`src/views/onlineTraining/classes.vue#L363-L369`）
  2. 条件：仅在 `[1,3,4].includes(this.contentType)` 成立时用 classroomUpdate，否则（contentType === 2）用 tencentMeetingUpdate → classroomUpdateApi(params) 选择 api 后以 JSON.stringify(params) 提交（/admin/onlineClassroom/update 或 /admin/tencentMeeting/update），随后 $message 按 errno 提示成功/告警，用 delUpdatePage 计算新页码，`res.errno === 0 && this.changeType()` 重新拉取列表。（`callId`: training__classes__c006__classroomUpdate, training__classes__c007__tencentMeetingUpdate） → 结果：状态切换成功并刷新列表（含页码回退到上一条数变化后的有效页）。 （`src/views/onlineTraining/classes.vue#L371-L379`, `src/common/mixins/commonMixins.js#L67-L73`）

### 删除单条内容（含引用同步确认）（`flow_remove`）
- **触发入口**：`行内「删除」按钮` / `@click=「remove(scope.row)」`（`src/views/onlineTraining/classes.vue#L133`）
- **前置条件**：行数据需带 id（`if (!row.id) return`）；内容被引用（refCount > 0）时先弹同步确认；二次删除确认取消则中止
  1. 条件：仅在 refCount 非 0 时真正弹窗（refCount 为 0 时 confirmSyncContent 直接返回 true） → confirmSyncContent('删除')：$confirm(`该内容被 ${this.refCount} 门课程引用，删除会同步到全部引用课程，是否继续？`)，确认返回 true，取消走 catch 返回 false。 → 结果：取消时后续删除流程静默终止，无任何提示。 （`src/views/onlineTraining/classes.vue#L249-L258`）
  2. 条件：仅在同步确认通过后 → 再弹 $confirm(`您确定要删除【${row.title}】吗？删除后关联数据会丢失且不可恢复，请谨慎操作！`) 并组装 params = {id: row.id, deleted: 1}，交给 classroomUpdateApi（视频/公众号视频/文件走 classroomUpdate，腾讯会议走 tencentMeetingUpdate）提交。 → 结果：删除标识提交成功后提示结果并刷新列表。 （`src/views/onlineTraining/classes.vue#L353-L361`, `src/views/onlineTraining/classes.vue#L371-L379`）

### 复制课程内容（`flow_copy`）
- **触发入口**：`行内「复制」按钮` / `@click=「handleCopy(scope.row)」`（`src/views/onlineTraining/classes.vue#L132`）
- **前置条件**：$confirm 提示「确认复制该课程内容吗？复制的内容为未发布状态，请注意查看更改！」，取消则静默结束
  1. 条件：无条件 → 确认后调用 copyOnlineClassroom({id: row.id})（GET /admin/onlineClassroom/copy）；res.errno === 0 时 $message.success(res.errmsg || '复制成功') 并 getList() 刷新，非 0 时 warning，抛错时 $message.error('复制失败')。（`callId`: training__classes__c010__copyOnlineClassroom） → 结果：生成一条未发布状态的副本内容；刷新调用固定是 getList()（GET /admin/onlineClassroom/list），因此 contentType === 2 的腾讯会议分支不会重新拉取 tencentMeetingList。 （`src/views/onlineTraining/classes.vue#L446-L467`）

### 批量上线 / 批量下线（`flow_batch_online`）
- **触发入口**：`批量操作条「批量上线」「批量下线」` / `@click=「batchOnline(true)」 / @click=「batchOnline(false)」`（`src/views/onlineTraining/classes.vue#L44-L45`）
- **前置条件**：批量条仅在勾选行数 > 0 时渲染；方法内守卫 `if (!this.multipleSelection || this.multipleSelection.length === 0)` 提示「请先选择要操作的数据」；$confirm 二次确认
  1. 条件：仅在已勾选至少一行时继续；否则 warning 后 return → 校验 multipleSelection，弹 $confirm(`您确定要将选中的 ${this.multipleSelection.length} 条数据${action}吗？`)，并取 ids = multipleSelection.map(item => item.id).join(',')。 → 结果：未勾选或取消确认时不发请求。 （`src/views/onlineTraining/classes.vue#L469-L476`）
  2. 条件：仅在确认通过后 → POST /admin/onlineClassroom/batchUpdateOnline，参数 {ids, isOnline: isOnline ? 1 : 0}；按 errno 提示成功/告警，成功时 getVideoAndMeetingList() 刷新，异常时 $message.error(`批量${action}失败`)。（`callId`: training__classes__c011__classroomBatchUpdateOnline） → 结果：所选内容批量上线或下线，列表按当前筛选刷新。 （`src/views/onlineTraining/classes.vue#L477-L487`）

### 批量设置为必修 / 选修（`flow_batch_choice`）
- **触发入口**：`批量操作条「批量必修」「批量选修」` / `@click=「batchChoice(false)」 / @click=「batchChoice(true)」`（`src/views/onlineTraining/classes.vue#L46-L47`）
- **前置条件**：按钮可见条件 `contentType === 1 || contentType === 4`（仅视频、文件类型）；至少勾选一行，否则 warning「请先选择要操作的数据」；contentType 非 1/4 时方法内再拦截一次并提示「只有视频、文件类型的内容支持必修/选修操作」
  1. 条件：仅在已勾选且 contentType 为 1 或 4 时继续 → 校验勾选与 contentType，按 `isChoice ? '选修' : '必修'` 与 `contentType === 4 ? '文件' : '视频'` 生成 $confirm 文案后确认。 → 结果：不满足前置条件时仅提示，不发请求。 （`src/views/onlineTraining/classes.vue#L489-L498`）
  2. 条件：仅在确认通过后 → POST /admin/onlineClassroom/batchUpdateChoice，参数 {ids, isChoice: isChoice ? 1 : 0}；成功提示后 getVideoAndMeetingList() 刷新，异常提示 `批量${action}失败`。（`callId`: training__classes__c012__classroomBatchUpdateChoice） → 结果：所选视频/文件内容统一改为必修或选修。 （`src/views/onlineTraining/classes.vue#L500-L510`）

### 批量删除内容（含引用同步确认）（`flow_batch_delete`）
- **触发入口**：`批量操作条「批量删除」` / `@click=「batchDelete()」`（`src/views/onlineTraining/classes.vue#L48`）
- **前置条件**：至少勾选一行，否则 warning「请先选择要删除的数据」；引用同步确认与删除确认两次弹窗均需确认
  1. 条件：仅在已勾选时继续；refCount > 0 时先弹同步确认 → 校验 multipleSelection 后调用 confirmSyncContent('删除')（refCount 为 0 直接通过），再弹 $confirm(`您确定要删除选中的 N 条数据吗？删除后关联数据会丢失且不可恢复，请谨慎操作！`)。 → 结果：任一确认被取消时流程终止，不发请求。 （`src/views/onlineTraining/classes.vue#L512-L519`, `src/views/onlineTraining/classes.vue#L249-L258`）
  2. 条件：仅在两次确认均通过后 → POST /admin/onlineClassroom/batchDelete，参数 {ids}；成功提示后 page = delUpdatePage({oldPage: this.page, data: this.list}) 并 getVideoAndMeetingList() 刷新，异常提示「批量删除失败」。（`callId`: training__classes__c013__classroomBatchDelete） → 结果：所选内容被删除，若当前页数据条数不足以支撑该页则页码自动回退一页。 （`src/views/onlineTraining/classes.vue#L520-L531`, `src/common/mixins/commonMixins.js#L67-L73`）

### 为选中内容分配章节（`flow_assign_section`）
- **触发入口**：`批量操作条「分配章节」` / `@click=「choseSection()」`（`src/views/onlineTraining/classes.vue#L43`, `src/views/onlineTraining/classes.vue#L145-L156`）
- **前置条件**：「选择章节」弹窗（el-dialog，:close-on-click-modal=false）中章节下拉需选择具体章节；章节列表来自 /admin/training/sections 的 sectionList
  1. 条件：无条件 → choseSection() 把 this.sectionVis 置 true 打开「选择章节」弹窗；弹窗内 el-select 绑定 choseSectionId，取消按钮直接把 sectionVis 置 false。 → 结果：弹窗打开并可选择章节；未选择时「确定」会被前置校验拦截。 （`src/views/onlineTraining/classes.vue#L145-L156`, `src/views/onlineTraining/classes.vue#L268-L270`）
  2. 条件：仅在 choseSectionId 非空时继续；否则 warning「请选择章节」 → confirmSection() 取 classRoomIds = multipleSelection.map(v => v.id).join(',')，按类型选择接口：`[1,3,4].includes(this.contentType)` 用 bindingSection（POST /admin/onlineClassroom/bindingSection），`this.contentType === 2` 用 tencentMeetingBindingSection（POST /admin/tencentMeeting/bindingSection）。（`callId`: training__classes__c003__bindingSection, training__classes__c004__tencentMeetingBindingSection） → 结果：所选内容被绑定到指定章节；$message 按 errno 提示 res.errmsg，errno !== 0 时弹窗保持打开。 （`src/views/onlineTraining/classes.vue#L271-L285`）
  3. 条件：仅在接口返回 errno === 0 时 → 打开状态复位：this.sectionVis = false 并调用 getVideoAndMeetingList() 重新拉取当前筛选下的内容列表（章节列随之更新）。 → 结果：弹窗关闭，列表反映最新章节归属。 （`src/views/onlineTraining/classes.vue#L282-L284`）

### 点击序号直接修改排序号（`flow_sort_order`）
- **触发入口**：`「序号」列内的排序号文本（sort-order 组件）` / `sort-order 内部 @click=「updateSortOrder(row)」切换到输入框，输入框 @blur=「confirmSortOrder」提交`（`src/views/onlineTraining/classes.vue#L56-L60`, `src/components/util/sortOrder.vue#L2-L9`）
- **前置条件**：showSort 为真（contentType !== 2 且「无章节或已选章节」）时该列才渲染；输入值需为非负且不等于原值（`if (!sortOrder || sortOrder < 0)` 与 `this.row.sortOrder === sortOrder` 都会直接退出）
  1. 条件：无条件（点击行内序号后） → sort-order 的 updateSortOrder(row) 把 updateSortOrderObj.id / sortOrder 置为当前行值，模板据 updateSortOrderObj.id === row.id 把文本切换为 el-input（自动聚焦），输入过程由 @input=「sortOrderInput」过滤非数字、负数与小数点。 → 结果：序号进入可编辑态，非法字符在输入阶段即被剔除。 （`src/components/util/sortOrder.vue#L2-L9`, `src/components/util/sortOrder.vue#L43-L59`）
  2. 条件：仅在输入合法且与原序号不同时提交；回车会先触发 blur 再提交 → sort-order 的 confirmSortOrder 从 apiMap 取 'onlineClassroomMove'（即 src/api/training.js#onlineClassroomMove）以 {id, sortOrder} 提交 POST /admin/onlineClassroom/move（shId 未显式传入，由全局 handleCommonParams 自动注入）。（`callId`: training__classes__c009__onlineClassroomMove） → 结果：成功时 $message.success 并 $emit('success') → 父页面 getList() 刷新；失败时还原展示原序号。 （`src/components/util/sortOrder.vue#L61-L101`, `src/views/onlineTraining/classes.vue#L58`）

### 拖拽卡片调整内容顺序（`flow_drag_sort`）
- **触发入口**：`表格每行首列的拖拽手柄（DraggedSvg 的 .draggedSvg 图标）` / `Sortable onEnd（handle: '.draggedSvg'）`（`src/views/onlineTraining/classes.vue#L53-L55`, `src/utils/sortOrder.js#L75-L82`）
- **前置条件**：showSort 为真时拖拽列才渲染；mounted 已成功注册 Sortable（tbody 存在）；isThrottled 为真时落位会被拒绝：既包括落位后开启的 3 秒窗口，也包括拖拽过程中 onMove 的 100ms 自动滚动节流尚未释放的瞬间（两者共用同一个 isThrottled 标志）
  1. 条件：仅在拖拽产生位置变化（oldIndex !== newIndex）时继续 → onEnd 读取 context.list 的 oldItem / newItem，取 newItem.sortOrder 作为目标序号，调用 apiMethod（mounted 传入的 onlineClassroomMove）提交 {shId: context.$getShId(), id: oldItem.id, sortOrder: newItem.sortOrder} → POST /admin/onlineClassroom/move。（`callId`: training__classes__c009__onlineClassroomMove） → 结果：成功时 $message 提示并 callback()（默认 context.getList）刷新；res.errno !== 0 时把列表快照回滚到拖拽前顺序；请求 reject 时 catch 只 console.error('排序操作失败')，既不回滚也不提示。 （`src/utils/sortOrder.js#L82-L118`, `src/views/onlineTraining/classes.vue#L287-L292`）
  2. 条件：仅在 onEnd 首行 `if (enableThrottle && isThrottled)` 成立时（落位后的 3 秒窗口内，或 onMove 的 100ms 节流刚置位尚未释放） → 提示 `操作过于频繁，请过${throttleTimeout}秒再试`，并用列表快照 splice + $nextTick 重建数组以回滚到拖拽前顺序，不调用接口。 → 结果：避免高频拖拽触发重复排序请求。 （`src/utils/sortOrder.js#L45-L56`, `src/utils/sortOrder.js#L82-L91`）

### 返回上一页（关闭当前标签）（`flow_return_back`）
- **触发入口**：`右上角「返 回」按钮` / `@click=「returnBack()」`（`src/views/onlineTraining/classes.vue#L27`）
  1. 条件：无条件 → returnBack() 先调用 this.$closeTagView() 关闭当前标签页（Vue.prototype.$closeTagView ← closeTagView：commit SET_NEED_REFRESH 并 dispatch delVisitedViews 删除当前 fullPath 的标签），再执行 this.$router.go(-1) 返回上一页。 → 结果：回到进入本页前的课程列表/上一页，并移除本页标签。 （`src/views/onlineTraining/classes.vue#L404-L407`, `src/common/index.js#L250-L260`, `src/main.js#L55`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `training__classes__c001__courseDetail` | loadCourseReferenceInfo | `GET /admin/training/courseDetail` | `f12c0c95f08a7a81c8d8c873cc2b72b65aad1be4db59fcd3dba40cf2f1bc9af2` | if (!this.id) return; | `src/views/onlineTraining/classes.vue#L242` |
| `training__classes__c002__getSectionList` | getSectionList | `GET /admin/training/sections` | `4f4eec694093bac700e0f1e8d72271c8f054cf59cfa37b2e6bee93304d5e850e` | - | `src/views/onlineTraining/classes.vue#L261` |
| `training__classes__c003__bindingSection` | 确定 | `POST /admin/onlineClassroom/bindingSection` | `20d2fe1c672fdd0487bab5b11ab9131c34d7e40fcbedf745960a237ced650705` | if ([1,3,4].includes(this.contentType)) ; if (!this.choseSectionId) return this.$message.warning('请选择章节'); | `src/views/onlineTraining/classes.vue#L280` |
| `training__classes__c004__tencentMeetingBindingSection` | 确定 | `POST /admin/tencentMeeting/bindingSection` | `5c27b6c0598edc5bdab2fbbe31d30588c7edf025b3169432395e61cc17f4e35c` | else of if ([1,3,4].includes(this.contentType)) ; if (this.contentType === 2) ; if (!this.choseSectionId) return this.$message.warning('请选择章节'); | `src/views/onlineTraining/classes.vue#L280` |
| `training__classes__c005__tencentMeetingList` | getTencentMeetingList | `GET /admin/tencentMeeting/list` | `c9c68ef240dd1c397f6188a1a3a842838dc9b4fbf077a900e93f4e5adf1b98f8` | - | `src/views/onlineTraining/classes.vue#L330` |
| `training__classes__c006__classroomUpdate` | classroomUpdateApi | `POST /admin/onlineClassroom/update` | `70dac59bd3559bbcc5a4939064df726730deedf2b926d932b5b4526a951d38c1` | if ([1,3,4].includes(this.contentType)) | `src/views/onlineTraining/classes.vue#L373` |
| `training__classes__c007__tencentMeetingUpdate` | classroomUpdateApi | `POST /admin/tencentMeeting/update` | `8f7c7037147ef6d33f5a49b2f4e727cf6401728c3dd32e6e7b1ab01ef3895faf` | else of if ([1,3,4].includes(this.contentType)) | `src/views/onlineTraining/classes.vue#L373` |
| `training__classes__c008__classroomList` | 初始化/加载 | `GET /admin/onlineClassroom/list` | `038284621086739a08d6e68ec2dea0eac81aa2edd24007516999fc17039d0711` | - | `src/views/onlineTraining/classes.vue#L396` |
| `training__classes__c009__onlineClassroomMove` | confirmSortOrder | `POST /admin/onlineClassroom/move` | `a53752cfbcf89bb2752828d74689d019205006b3261886f0da79940d9a7424fa` | if (!this.updateSortOrderObj.sortOrder) return this.$message.warning('请输入正确的排序号！'); ; if (selectObj.sortOrder === this.updateSortOrderObj.sortOrder) { this.updateSortOrderObj.id... | `src/views/onlineTraining/classes.vue#L439` |
| `training__classes__c010__copyOnlineClassroom` | 复制 | `GET /admin/onlineClassroom/copy` | `8c92a4810a3677fbd1480fc91fcc0d4afc5b278395c0a8b3bed87d3387b5d2f2` | - | `src/views/onlineTraining/classes.vue#L454` |
| `training__classes__c011__classroomBatchUpdateOnline` | 批量上线 | `POST /admin/onlineClassroom/batchUpdateOnline` | `1bd05630cf7a86167f2dbf671219cac3bb3ff4e10b2130e99a345b73ef339b25` | if (!this.multipleSelection \|\| this.multipleSelection.length === 0) { return this.$message.warning('请先选择要操作的数据' | `src/views/onlineTraining/classes.vue#L478` |
| `training__classes__c012__classroomBatchUpdateChoice` | 批量必修 | `POST /admin/onlineClassroom/batchUpdateChoice` | `c645941a03cf64f74e182b3b662c8aea0e83a209d599524a24c71125e68fba1a` | - | `src/views/onlineTraining/classes.vue#L502` |
| `training__classes__c013__classroomBatchDelete` | 批量删除 | `POST /admin/onlineClassroom/batchDelete` | `8ed62b95a6057edb06c484875615eddab4bf2d7561aa6bc51a4e3fbab419292e` | if (!this.multipleSelection \|\| this.multipleSelection.length === 0) { return this.$message.warning('请先选择要删除的数据' ; if (!(await this.confirmSyncContent('删除'))) return; | `src/views/onlineTraining/classes.vue#L522` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `training__classes__c001__courseDetail` | `data.refCount` | `refCount` | 是 | - | `src/views/onlineTraining/classes.vue#L244` |
| `training__classes__c001__courseDetail` | `data.contentSourceTitle` | `contentSourceTitle` | 是 | - | `src/views/onlineTraining/classes.vue#L245` |
| `training__classes__c005__tencentMeetingList` | `data.list` | `list` | 是 | - | `src/views/onlineTraining/classes.vue#L333` |
| `training__classes__c005__tencentMeetingList` | `data.list.length` | `list.length` | 是 | - | `src/views/onlineTraining/classes.vue#L333` |
| `training__classes__c005__tencentMeetingList` | `data.list.map` | `list.map` | 是 | - | `src/views/onlineTraining/classes.vue#L334` |
| `training__classes__c008__classroomList` | `data.list` | `list` | 是 | - | `src/views/onlineTraining/classes.vue#L399` |
| `training__classes__c008__classroomList` | `data.total` | `total` | 是 | - | `src/views/onlineTraining/classes.vue#L400` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
  - `comp__components__column__DraggedSvg`（`src/components/column/DraggedSvg.vue`，确定性：`conditional`）
  - `comp__components__util__sortOrder`（`src/components/util/sortOrder.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `new__specRead`（参数：id, title, type，`src/views/onlineTraining/classes.vue#L295-L302`）
  - `push` → `training__classesEdit`（参数：id, type, isEduc, courseId，`src/views/onlineTraining/classes.vue#L347-L350`）
  - `go` → `-1`（参数：无，`src/views/onlineTraining/classes.vue#L406`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyTable__xhyTable`：列表主体由共享表格组件 xhy-table 渲染（tagName xhy-table）：承载数据与 #column 列插槽（分页条 el-pagination 在页面模板中与 xhy-table 平级，由本页独立渲染，不在组件内部），其 #batch 插槽（批量按钮条）只在已勾选行数 > 0 时出现，data 变化时会 clearSelection 清空勾选。（`src/views/onlineTraining/classes.vue#L39-L137`, `src/components/xhyTable/xhyTable.vue#L4-L13`, `src/components/xhyTable/xhyTable.vue#L58-L61`）
- **[shared_component_open]** `comp__components__column__DraggedSvg`：「拖拽排序」列内嵌 DraggedSvg 组件，其根节点带 .draggedSvg 类，作为 Sortable 的 handle 供行拖拽排序使用（showSort 为假时整列不渲染）。（`src/views/onlineTraining/classes.vue#L53-L55`, `src/components/column/DraggedSvg.vue#L1-L20`）
- **[shared_component_open]** `comp__components__util__sortOrder`：「序号」列内嵌 sort-order 组件（:row、api=「onlineClassroomMove」、@success=「getList」），负责点击序号行内编辑、输入校验与提交 /admin/onlineClassroom/move，成功后 emit success 触发父页面刷新。（`src/views/onlineTraining/classes.vue#L56-L60`, `src/components/util/sortOrder.vue#L41-L101`）
- **[vuex_write]** `Vuex:pageCommonState`：pageStateMixin 的 beforeDestroy 按 needSetDataKeyMixin（['sectionId','contentType','publishStatus']）把当前筛选值写入 Vuex pageCommonState[$route.fullPath]，供下次进入本页恢复。（`src/common/pageStateMixin.js#L22-L40`, `src/views/onlineTraining/classes.vue#L221-L223`）
- **[vuex_write]** `Vuex:tagsView / SET_NEED_REFRESH`：「返 回」与表单提交后的 returnBack 调用 this.$closeTagView()，内部 commit('SET_NEED_REFRESH', true) 并 dispatch('delVisitedViews', view) 关闭当前标签页。（`src/views/onlineTraining/classes.vue#L404-L407`, `src/common/index.js#L250-L260`, `src/main.js#L55`）
- **[route_navigation]** `new__specRead、training__classesEdit、history 上一页（this.$router.go(-1)）`：浏览图标 push 到 /new/specRead（query: id、title、type=trainingVideo）；添加/编辑 push 到 /training/classesEdit（query: id、type、isEduc、courseId）；「返 回」push 历史回退 go(-1)。（`src/views/onlineTraining/classes.vue#L293-L303`, `src/views/onlineTraining/classes.vue#L339-L351`, `src/views/onlineTraining/classes.vue#L404-L407`）

- **边界/异常**：无 $route.query.id（例如直接输入 /training/classes 未带课程参数） → created 中 `id && this.getVideoAndMeetingList()` 不成立，不请求内容列表；loadCourseReferenceInfo 首行 `if (!this.id) return;` 直接返回；getSectionList 仍会以 courseId=undefined 调用一次 GET /admin/training/sections（axios 序列化时省略该参数），首屏列表为空。此后用户改内容类型/发布状态或翻页仍会触发 getVideoAndMeetingList（getList 的 courseId / getTencentMeetingList 的 subjectId 均为 undefined，请求不带课程过滤），回包会直接覆盖 list/total。（`src/views/onlineTraining/classes.vue#L225-L233`, `src/views/onlineTraining/classes.vue#L241`, `src/views/onlineTraining/classes.vue#L261`）
- **边界/异常**：/admin/training/courseDetail 返回 errno !== 0 → loadCourseReferenceInfo 直接 return，refCount 保持 0、contentSourceTitle 为空，顶部引用告警（v-if=`contentSourceTitle || refCount > 0`）不渲染，删除前也不会额外弹同步确认。（`src/views/onlineTraining/classes.vue#L242-L245`, `src/views/onlineTraining/classes.vue#L249-L250`, `src/views/onlineTraining/classes.vue#L32-L37`）
- **边界/异常**：/admin/training/sections 返回 errno !== 0 → $message.warning(res.errmsg) 后提前返回，sectionList 保持空数组：章节下拉与「章节」列（v-if=`sectionList.length`）均不渲染，分配章节弹窗里的章节下拉同时为空。（`src/views/onlineTraining/classes.vue#L261-L263`, `src/views/onlineTraining/classes.vue#L7-L10`, `src/views/onlineTraining/classes.vue#L147-L150`）
- **边界/异常**：腾讯会议列表返回的 res.data.list 不是数组或为空数组 → `if (Array.isArray(res.data.list) && res.data.list.length)` 不成立，this.list 不被赋值，页面保持 changeType() 清空后的空列表。（`src/views/onlineTraining/classes.vue#L330-L336`, `src/views/onlineTraining/classes.vue#L305-L308`）
- **边界/异常**：批量按钮在未勾选任何行时被点击（例如勾选后又被 data 刷新清空） → batchOnline / batchChoice / batchDelete 均先判断 `!this.multipleSelection || this.multipleSelection.length === 0`，仅弹 warning（「请先选择要操作的数据」/「请先选择要删除的数据」）并 return，不调用接口。（`src/views/onlineTraining/classes.vue#L470-L472`, `src/views/onlineTraining/classes.vue#L490-L492`, `src/views/onlineTraining/classes.vue#L513-L515`）
- **边界/异常**：在弹窗中未选择章节就点「确定」 → confirmSection 首行 `if (!this.choseSectionId) return this.$message.warning('请选择章节')`，弹窗保持打开且不发请求。（`src/views/onlineTraining/classes.vue#L271-L272`）
- **边界/异常**：contentType 非 1/4 时调用 batchChoice（例如通过脚本直接触发） → 方法内 `if (this.contentType !== 1 && this.contentType !== 4)` 拦截并提示「只有视频、文件类型的内容支持必修/选修操作」，不调用接口。（`src/views/onlineTraining/classes.vue#L493-L495`）
- **边界/异常**：mounted 时表格 tbody 尚未渲染（例如页面数据为空导致 el-table 结构未就绪） → initDraggableUtil 中 `document.querySelector('.el-table__body-wrapper tbody')` 返回 null，console.error 后返回 null，拖拽排序不可用（序号列编辑仍可用）。（`src/utils/sortOrder.js#L39-L43`, `src/views/onlineTraining/classes.vue#L235-L237`）
- **边界/异常**：排序号输入为空、负数或与原值相同 → sort-order 的 confirmSortOrder 直接清空编辑态：空值/负数提示「请输入正确的排序号！」，与原值相同则静默退出，均不调用 /admin/onlineClassroom/move。（`src/components/util/sortOrder.vue#L61-L72`）
- **边界/异常**：页面脚本中的 confirmSortOrder / updateSortOrder / sortOrderInput（classes.vue 内同名副本） → 这三个方法与模板未绑定、无入口，属于死代码不可达；实际排序提交由 sort-order 组件内部的同名方法完成（同一 src/api/training.js#onlineClassroomMove），页面级副本仅保留未使用状态。（`src/views/onlineTraining/classes.vue#L409-L445`）
- **边界/异常**：用户在 remove / online / batchOnline / batchChoice / batchDelete 的 $confirm 二次确认里点「取消」 → 这些方法只写 `await this.$confirm(...)`，外层没有 try/catch，取消会让 $confirm 以 'cancel' reject，从而使这些 async 方法返回的 Promise 成为未捕获 rejection（控制台报错）；接口不调用，页面数据与按钮状态保持不变。confirmSyncContent 与 handleCopy 的取消已各自 catch，不会产生未捕获 rejection。（`src/views/onlineTraining/classes.vue#L353-L379`, `src/views/onlineTraining/classes.vue#L469-L531`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：批量操作条的显示条件封装在共享组件 xhy-table 内部状态（showBatch = selectedRows.length && $slots.batch、data 变化时 clearSelection），本页只通过 #batch/#column 插槽与 @selection-change 接入，未展开组件内部的布局高度与清选逻辑。（`src/components/xhyTable/xhyTable.vue#L41-L44`, `src/components/xhyTable/xhyTable.vue#L58-L61`, `src/views/onlineTraining/classes.vue#L39-L50`）
- **[runtime_dependent]**（`refId=None`）：拖拽排序依赖运行时 DOM（.el-table__body-wrapper tbody）与 Sortable 实例存在，且 3 秒节流的实际触发时机取决于用户操作频率，无法从静态切片完全确定。（`src/utils/sortOrder.js#L39-L56`, `src/views/onlineTraining/classes.vue#L271-L285`）
