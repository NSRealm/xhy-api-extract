# `/training/training` — 在线培训 > 在线课程

- **`pageId`**：`training__training` · **菜单域**：`training` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/onlineTraining/training.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2995-L3002`

## 一、页面概览

「在线课程」页（/training/training）位于「在线培训 -> 在线课程」，是培训课程的列表管理页：顶部提供发布状态、培训分类两个下拉与课程名称输入框做筛选，表格按行提供编辑、报名列表、课程内容、考试结果、通知、短链接、上轮播、复制、上下线/私密切换、删除以及序号拖拽排序能力。左侧菜单显隐由后端返回的 res.path 经 permission.js 第 42–44 行动态重算，本路由不在 whiteList、也未配置 meta.adminPerm，因此已登录用户可直接通过 URL 直达本页。首屏 created 中在同一 tick 内按源码顺序同步发起 4 个请求（classificationTree 培训分类树 → training/courseList 课程列表 → cert/certList 证书列表 → examination/list 考试列表），其余 6 个写/查接口全部由按钮交互触发；页面挂载共享组件 DraggedSvg 与 sort-order 承担排序交互，并通过 this.$router.push 跳转到课程编辑（training__trainingUpdate）、报名列表（training__trainingSignList）、课程内容（training__classes）、考试结果（training__examResults）、阅读记录（new__specRead）、消息发送（notice__msgSend）与培训分类（training__trainingTag）等页面；另有 goSetSign 构造的 activitySet__signUpSet 跳转在模板中无绑定入口，为不可达死代码。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「在线培训 -> 在线课程」进入 /training/training；已登录且协会上下文就绪的用户也可直接通过地址栏访问。仓库中可检索到的唯一页内入边是「平台官网 -> 功能模块」（/pc/moduleList）列表里 categorySn=29 行的「查看」按钮 categoryLook → this.$router.push({path: '/training/training'})（不带 query）；本页自身不读取 $route.query / params，页内出站跳转见 userFlows。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/training/training`） · 静态隐藏：`False`
- asyncRouterMap 中 /training/training 只声明 meta.title「在线课程」，没有配置 meta.adminPerm，也不在硬编码隐藏名单内（staticHidden: false）
- 左侧菜单显隐由 permission.js 的 getAddRoute 按后端返回的 res.path 动态重算：child.meta.hidden = !checkPathExistence(role, route[i].path, path)（第 42–44 行）——后端菜单数据返回该路径时左侧菜单显示，未返回时隐藏；该计算只作用于导航渲染，不改变路由注册结果

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由 requiresLogin 为真且不在 whiteList 内，进入前须通过登录态校验：permission.js 第 158 行白名单判断不命中，第 160–168 行检测 shId / adminId / Authorization 缺失时 redirect 至 /login
- 登录后 loadChamberRoutes 取协会详情并 router.addRoutes 全量注册动态路由，beforeEach 对已加载路由只按登录态与 to.matched 上的 meta.adminPerm 拦截（第 170–178 行）；本路由未声明 meta.adminPerm，不受该级别拦截，也不存在 proRouter 物理裁剪
- 后端菜单数据只参与 meta.hidden（导航展示层）计算，不改变已登录用户通过地址栏直达本页的能力

### 2.3 页内控件门控（`uiElementGuards`）
- 序号列与首列拖拽手柄仅在 sortOrderInteractionEnabled 为真时渲染，该计算属性为 this.tagId === '' || this.tagId === null，即选中任一培训分类后拖拽与序号编辑一并关闭（表格显示 displayRowIndex 计算的当前页连续序号）
- 「考试结果」按钮与其前置分隔符同时受 v-if="scope.row.examinationId * 1 > 0" 与 v-perm="'training.examResult'" 控制；v-perm 指令从 store.state.chamberInfo.buttonPermission 判断，不含该 action 时把元素 style.display 置为 'none'
- 状态列的行内 loading 图标仅在 statusLoadingMap[scope.row.id] 为真时显示（i 元素 v-if），配合方法内 if (this.statusLoadingMap[row.id]) return 防止上下线/私密切换重复提交
- 报名二维码列按 scope.row.signUpCode 分支渲染：有值显示 el-image 缩略图，无值显示可点击的刷新图标（@click="getSignUpCode(scope.row)"）触发报名码生成
- 课程配图列使用 scope.row.thumbImg 经 cosW(100) 过滤器渲染并支持 el-image 预览；上轮播前要求该字段非空

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：10 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 10 条后端接口契约（xhy-api 9 条 + xhy-info-service 1 条 /admin/infoApp/homeSlide/add），均受 Spring Security AuthenticationFilter 与 com.shy.common.auth.TokenAuthenticationManager 校验 Bearer Token 保护；全局 Axios 封装统一注入 Authorization、X-CONSOLE-VERSION，并由 handleCommonParams 自动补 shId / branchId、由 genSignStr 计算 MD5 签名。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件（本地 mixin 的 created 先于组件自身 created 执行） → pageStateMixin 的 created 以 this.$route.fullPath 为 key 读取 Vuex pageCommonState，把该 key 下缓存的同名字段回填到组件实例（此时 needSetDataKeyMixin 仍是 mixin 默认的空数组）；本步骤不发包。；结果：若上次离开本页时缓存过 page/size，则本次进入先恢复该分页值，后续 created 中的 getList 直接使用恢复后的 page/size。 （证据：`src/common/pageStateMixin.js#L10-L20`, `src/views/onlineTraining/training.vue#L171`）
2. **[created]** 条件：无条件 → 设置 this.needSetDataKeyMixin = ["page", "size"]；读取 localStorage 键 'training' 恢复 this.activeName，读到后立即 localStorage.removeItem('training') 清除该键。本步骤不发包。；结果：activeName 被恢复为缓存值（模板中已无 tab 绑定，该变量仅剩缓存载体作用），localStorage 临时键被清理，needSetDataKeyMixin 声明了离场时要写回的字段。 （证据：`src/views/onlineTraining/training.vue#L212-L222`）
3. **[created]** 条件：无条件（与随后 3 个请求在同一 tick 内同步发起，无 await 阻塞，4 个请求异步并发完成） → 第 1 个发出：getTagList() → classificationTree({shId: this.$getShId(), type: 6})；res.errno === 0 时用 flattenTagTree 把分类树拍平为 tagList（一级 displayName=tagName，二级拼成「一级 / 二级」），否则 $message.warning(res.errmsg)。（覆盖 `callId`: training__training__c007__classificationTree）；结果：培训分类下拉（tagList）就绪：勾选后作为 getList 的 tagId 过滤条件，并使 sortOrderInteractionEnabled 变为 false、关闭拖拽与序号编辑。 （证据：`src/views/onlineTraining/training.vue#L223`, `src/views/onlineTraining/training.vue#L510-L533`）
4. **[created]** 条件：无条件（同一 tick 内第 2 个发出，无 await） → 调用 getList() → trainingList({shId, page: this.page, size: this.size, title: this.title})（this.size 的 data 初值为 10，但 pageStateMixin 的 created 会先从 Vuex pageCommonState 恢复上次离开本页时的 size，因此再次进入时可能是 20/50/100），仅当 this.tagId 为真值时追加 tagId，仅当 this.publishStatus !== -1 时追加 publishStatus；返回后 this.list = res.data.list || []、this.total = res.data.total || 0，执行 handList() 依据 publishStatus 与 endTime 计算每行 showType，最后在 this.$nextTick 中调用 syncTrainingSortableDisabled() 同步拖拽实例的 disabled。（覆盖 `callId`: training__training__c004__trainingList）；结果：课程表格首屏数据与总数就绪；showType = publishStatus === 1 ? (endTime 已到期 ? 0 : 1) : publishStatus，状态列据此显示「已上线 / 未上线 / 私密」。 （证据：`src/views/onlineTraining/training.vue#L224`, `src/views/onlineTraining/training.vue#L360-L395`）
5. **[created]** 条件：无条件（同一 tick 内第 3 个发出，无 await） → 调用 getCertList() → certList({shId: this.$getShId(), type: 2})；res.errno !== 0 时 $message.warning(res.errmsg) 并直接 return，否则 this.certList = res.data || []。（覆盖 `callId`: training__training__c002__certList）；结果：证书列表被写入 this.certList，但当前模板与其余脚本均未读取该字段（迁移后遗留的数据加载）。 （证据：`src/views/onlineTraining/training.vue#L226`, `src/views/onlineTraining/training.vue#L330-L334`）
6. **[created]** 条件：无条件（同一 tick 内第 4 个发出，无 await） → 调用 getQuestionList()：先把 this.tableLoading 置 true，再 examinationList({page: 1, size: 1000000, shId: this.$getShId(), type: 1})；res.errno !== 0 时 $message.warning 并提前 return（tableLoading 不会被复位），否则 this.questionList = res.data.list || [] 且 this.tableLoading = false。（覆盖 `callId`: training__training__c003__examinationList）；结果：questionList 被写入组件（模板未消费），表格的 loading 遮罩实际上由这个考试列表请求结束时解除，而非由课程列表请求解除。 （证据：`src/views/onlineTraining/training.vue#L227`, `src/views/onlineTraining/training.vue#L336-L349`）
7. **[mounted]** 条件：无条件 → 调用 initializeSortable() → initDraggableUtil({context: this, apiMethod: updateCourseSort, sortableOptions: {disabled: !this.sortOrderInteractionEnabled}})：在 document.querySelector('.el-table__body-wrapper tbody') 上创建 Sortable 实例，handle 为 '.draggedSvg'，拖拽结束以 {shId, id, sortOrder} 调用 updateCourseSort，成功后通过默认 callback（context.getList）刷新列表；本步骤自身不发包。；结果：未选培训分类时表格首列渲染 DraggedSvg 拖拽手柄、序号列渲染 sort-order 组件可直接改排序号；若 tbody 元素不存在，initDraggableUtil 打印错误并返回 null（拖拽不可用）。 （证据：`src/views/onlineTraining/training.vue#L229-L231`, `src/views/onlineTraining/training.vue#L246-L252`, `src/views/onlineTraining/training.vue#L26-L33`, `src/utils/sortOrder.js#L75-L117`）

## 四、用户核心交互流

### 按发布状态 / 培训分类 / 课程名称筛选课程列表（`flow_filter_and_search`）
- **触发入口**：`「请选择状态」下拉、「请选择培训分类」下拉、「请输入课程名称搜索」输入框` / `@change="search()"（两个 el-select）；@input="iptSearch" 与 @keyup.enter.native="search"（el-input）`（`src/views/onlineTraining/training.vue#L5-L16`）
- **前置条件**：课程列表已完成首次加载，tagList 已由 getTagList 填充（分类下拉选项来源）
  1. 条件：无条件（状态或分类下拉变更时立即触发） → el-select 变更触发 search()：this.page = 1 后调用 getList()，按新的 publishStatus / tagId 重新请求第 1 页数据。（`callId`: training__training__c004__trainingList） → 结果：列表回到第 1 页并展示符合新筛选条件的课程，total 同步更新。 （`src/views/onlineTraining/training.vue#L5-L16`, `src/views/onlineTraining/training.vue#L351-L354`）
  2. 条件：仅在课程名称输入框触发 input 事件且 300ms 内无新输入（debounce）时；回车输入时立即触发 → iptSearch = debounce(function () { this.search() }, 300) 延时后走同一个 search() → getList()；标题通过 v-model.trim 去除首尾空格后作为 title 参数。（`callId`: training__training__c004__trainingList） → 结果：输入停顿 300ms 或回车后按课程名称模糊过滤列表，页码重置为 1。 （`src/views/onlineTraining/training.vue#L11-L12`, `src/views/onlineTraining/training.vue#L356-L358`）

### 翻页与切换每页条数（`flow_pagination`）
- **触发入口**：`底部 el-pagination 的页码与每页条数选择器` / `@current-change="handlePageChange" 与 @size-change="search"`（`src/views/onlineTraining/training.vue#L147-L151`）
- **前置条件**：total 大于 0（课程列表至少有 1 条数据）
  1. 条件：仅在点击页码触发 current-change 时 → handlePageChange(val)：this.page = val 后调用 getList()，随后在 $nextTick 中把 .el-table 滚动到视口顶部（scrollIntoView({behavior: 'smooth', block: 'start'})）。（`callId`: training__training__c004__trainingList） → 结果：展示目标页课程数据，表格自动平滑滚动回顶部。 （`src/views/onlineTraining/training.vue#L595-L602`）
  2. 条件：仅在切换每页条数触发 size-change 时 → size-change 直接绑定 search()：page 重置为 1，再以新的 this.size 调用 getList()；可选条数为 pageSizeArrayMixin 提供的 [10, 20, 50, 100]。（`callId`: training__training__c004__trainingList） → 结果：按新条数从第 1 页重新拉取列表，total 不变。 （`src/views/onlineTraining/training.vue#L147-L151`, `src/common/mixins/commonMixins.js#L9`）

### 新增或编辑课程（跳转课程编辑页）（`flow_open_course_editor`）
- **触发入口**：`「添加课程」按钮 / 行内「编辑」按钮` / `@click="update()" / @click="update(scope.row)"`（`src/views/onlineTraining/training.vue#L20`, `src/views/onlineTraining/training.vue#L106`）
- **前置条件**：已登录且协会上下文（shId）可用；编辑场景要求行数据带有 id
  1. 条件：仅在点击顶部「添加课程」按钮（update() 无参，row 取默认空对象）时 → update(row = {}) → this.$router.push({path: '/training/trainingUpdate', query: row.id ? {id: row.id} : {}})，新增场景 query 为空对象。 → 结果：跳转到 /training/trainingUpdate 的新增课程表单页（不带 id）。 （`src/views/onlineTraining/training.vue#L20`, `src/views/onlineTraining/training.vue#L409-L414`）
  2. 条件：仅在点击行内「编辑」按钮（传入 scope.row）时 → update(scope.row) → this.$router.push({path: '/training/trainingUpdate', query: {id: row.id}})。 → 结果：跳转课程编辑页并携带该课程 id 进入编辑态。 （`src/views/onlineTraining/training.vue#L106`, `src/views/onlineTraining/training.vue#L409-L414`）

### 查看课程阅读记录（`flow_view_reads`）
- **触发入口**：`「浏览次数」列的眼睛图标（icon-shy icon-eye）` / `@click="handle_view(scope.row)"`（`src/views/onlineTraining/training.vue#L60-L65`）
- **前置条件**：当前行存在 id
  1. 条件：无条件 → handle_view(row) → this.$router.push({path: '/new/specRead', query: {id: row.id, title: row.title, type: 'training'}})。 → 结果：跳转到阅读记录页，按 type='training' 与课程 id 展示该课程的浏览明细。 （`src/views/onlineTraining/training.vue#L60-L65`, `src/views/onlineTraining/training.vue#L286-L295`）

### 查看课程考试结果（`flow_exam_results`）
- **触发入口**：`行内「考试结果」按钮` / `@click="goResults(scope.row)"`（`src/views/onlineTraining/training.vue#L112`）
- **前置条件**：scope.row.examinationId * 1 > 0 且当前管理员具备 v-perm="'training.examResult'" 按钮权限，否则按钮被 v-if 移除或 display:none
  1. 条件：无条件（按钮可见即表示已满足考试 id 与权限前置） → goResults(row) → this.$router.push({path: '/training/examResults', query: {courseId: row.id, type: 'training', title: row.title, examinationId: row.examinationId}})。 → 结果：跳转考试结果页，按 courseId + examinationId 展示该课程关联考试的学员成绩。 （`src/views/onlineTraining/training.vue#L111-L112`, `src/views/onlineTraining/training.vue#L298-L303`）

### 查看课程报名列表（`flow_sign_list`）
- **触发入口**：`「报名人数」数字 / 行内「报名列表」按钮` / `@click="goSignList(scope.row)"（两处入口）`（`src/views/onlineTraining/training.vue#L81-L85`, `src/views/onlineTraining/training.vue#L108`）
- **前置条件**：row.id 存在（方法内 if (!row.id) return 直接中止）
  1. 条件：仅在 row.id 为真值时 → goSignList(row) → this.$router.push({path: '/training/trainingSignList', query: {id: row.id, title: row.title || '', examinationId: row.examinationId || ''}})；报名人数显示为 scope.row.payNum ? (payNum < 0 ? 0 : payNum) : 0。 → 结果：跳转报名列表页，携带课程 id、标题与考试 id（无考试时为空串）。 （`src/views/onlineTraining/training.vue#L81-L85`, `src/views/onlineTraining/training.vue#L305-L316`）

### 进入课程内容（章节课时）管理（`flow_course_content`）
- **触发入口**：`行内「课程内容」按钮` / `@click="goContent(scope.row)"`（`src/views/onlineTraining/training.vue#L110`）
- **前置条件**：row.id 存在（方法内 if (!row.id) return）
  1. 条件：仅在 row.id 为真值时 → goContent(row) → this.$router.push({path: '/training/classes', query: {id: row.id, tit: row.title}})。 → 结果：跳转课程内容页，按 id 与标题（tit）管理该课程的章节与课时。 （`src/views/onlineTraining/training.vue#L416-L425`）

### 向课程学员发送通知（`flow_notify_students`）
- **触发入口**：`状态列的「通知」小铃铛图标（icon-xiaoxi msg-icon）` / `@click.stop="dialogShow(scope.row)"`（`src/views/onlineTraining/training.vue#L99`）
- **前置条件**：row.id 存在（方法内 if (!row.id) return）
  1. 条件：仅在 row.id 为真值时 → dialogShow(row) → this.$router.push({path: '/notice/msgSend', query: {msgType: 97, id: row.id}})。 → 结果：跳转消息发送页，msgType=97 表示课程相关消息模板，id 为该课程 id。 （`src/views/onlineTraining/training.vue#L99`, `src/views/onlineTraining/training.vue#L435-L441`）

### 进入培训分类管理（`flow_jump_tag_manage`）
- **触发入口**：`顶部「培训分类」按钮` / `@click="jumpToTag()"`（`src/views/onlineTraining/training.vue#L19`）
  1. 条件：无条件 → jumpToTag() → this.$router.push({path: '/training/trainingTag'})（不携带 query）。 → 结果：跳转培训分类维护页，返回后分类下拉数据需重新进入本页才会刷新。 （`src/views/onlineTraining/training.vue#L19`, `src/views/onlineTraining/training.vue#L504-L508`）

### 生成课程报名二维码（`flow_generate_signup_code`）
- **触发入口**：`「报名二维码」列的空占位刷新图标（el-icon-refresh-right）` / `@click="getSignUpCode(scope.row)"（仅在 scope.row.signUpCode 为空时渲染）`（`src/views/onlineTraining/training.vue#L68-L79`）
- **前置条件**：row.id 存在；该行 signUpCode 为空（v-if / v-else 分支决定显示刷新图标）
  1. 条件：仅在 row.id 为真值时 → getSignUpCode(row) → await getTrainingSignUpCode({shId: this.$getShId(), courseId: row.id})；res.errno !== 0 时 $message.warning(res.errmsg) 并返回。（`callId`: training__training__c008__getTrainingSignUpCode） → 结果：成功后 row.signUpCode = res.data || ''，并按 id 找到列表索引后用 splice 替换该行，二维码列就地变为可预览图片。 （`src/views/onlineTraining/training.vue#L75-L77`, `src/views/onlineTraining/training.vue#L547-L557`）

### 生成课程短链接并复制（`flow_short_link_and_copy`）
- **触发入口**：`「•••」展开菜单里的「短链接」，以及弹窗内的链接文本` / `@click.stop="clickShorLink(scope.row)" 与 @click="copyToClipboard(shortLinkObj.shortLinkUrl)"`（`src/views/onlineTraining/training.vue#L114-L117`, `src/views/onlineTraining/training.vue#L137`）
- **前置条件**：取到 id（row?.id 或 shortLinkObj.id 至少其一为真，否则 if (!id) return）
  1. 条件：仅在 id 为真值时 → clickShorLink(row)：id = row?.id || this.shortLinkObj.id，写入 shortLinkObj.id，按 `${row.title}-短链接` 生成临时标题（无 title 时沿用既有 shortLinkTit），await getShortLink({shId, pagePath: 'package-training/pages/content/content', query: `id=${id}`})。（`callId`: training__training__c009__getShortLink） → 结果：res.errno !== 0 时只 $message.warning 不弹窗；成功时把 shortLinkDialog 置 true、shortLinkTit 置临时标题、shortLinkUrl 置 res.data，打开短链接弹窗。 （`src/views/onlineTraining/training.vue#L569-L589`）
  2. 条件：仅在弹窗已打开且点击链接文本时 → copyToClipboard(text)：动态创建 textarea 写入短链、appendChild 后 select()、document.execCommand('copy')，最后移除 textarea 并提示。 → 结果：短链接写入系统剪贴板，页面提示「链接已复制到剪贴板」。 （`src/views/onlineTraining/training.vue#L137`, `src/views/onlineTraining/training.vue#L559-L567`）

### 复制课程（`flow_copy_course`）
- **触发入口**：`「•••」展开菜单里的「复制」` / `@click="handleCopy(scope.row)"`（`src/views/onlineTraining/training.vue#L119`）
- **前置条件**：row.id 存在（if (!row.id) return）；二次确认弹窗「确认复制该课程吗？复制的课程为未发布状态，请注意查看更改！」点击确定
  1. 条件：仅在确认弹窗点击确定后 → await copyTrainingCourse({id: row.id, shId: this.$getShId()})；res.errno === 0 时提示 res.errmsg || '复制成功'，否则提示 res.errmsg || '复制失败'。（`callId`: training__training__c010__copyTrainingCourse） → 结果：后端生成一条未发布状态的课程副本；失败时走 $message.error('复制失败') 兜底。 （`src/views/onlineTraining/training.vue#L605-L626`）
  2. 条件：仅在复制成功后 → 调用 getList() 重新拉取当前页课程列表，展示新增的副本行。（`callId`: training__training__c004__trainingList） → 结果：列表刷新，复制出的未发布课程出现在当前分页中。 （`src/views/onlineTraining/training.vue#L614-L617`）

### 切换课程上下线状态（`flow_toggle_online_status`）
- **触发入口**：`「状态」列的可点击状态文字（已上线 / 未上线 / 私密）` / `@click.stop="toggleOnline(scope.row)"`（`src/views/onlineTraining/training.vue#L89-L98`）
- **前置条件**：row.id 存在且 statusLoadingMap[row.id] 为假（请求进行中禁止重复点击）；二次确认弹窗：私密行提示「取消私密并上线」，其余提示「上线 / 下线」
  1. 条件：无条件（进入方法即先置 loading） → 置 this.$set(this.statusLoadingMap, row.id, true)，计算 nextStatus = row.showType === 1 ? 0 : 1 与确认文案后 await this.$confirm(...)；若 row.endTime && new Date(row.endTime) <= new Date() 则复位 loading 并提示「课程【…】已于…过期，请修改截止时间再上线！」后中止。 → 结果：未过期时进入第 2 步；已过期时只弹提示、不发起任何写请求。 （`src/views/onlineTraining/training.vue#L443-L454`）
  2. 条件：仅在用户确认且课程未过期时 → updateApi({id: row.id, publishStatus: nextStatus}, row.id) → trainingUpdate 提交上下线状态；$message[res.errno === 0 ? 'success' : 'warning'](res.errmsg)。（`callId`: training__training__c005__trainingUpdate） → 结果：后端切换课程发布状态；无论成功失败都会把 statusLoadingMap[row.id] 复位为 false。 （`src/views/onlineTraining/training.vue#L455-L456`, `src/views/onlineTraining/training.vue#L480-L491`）
  3. 条件：仅在 res.errno === 0 时 → this.page = delUpdatePage({oldPage: this.page, data: this.list}) 修正页码后调用 getList() 刷新列表。（`callId`: training__training__c004__trainingList） → 结果：列表重新拉取，状态列文字与颜色按新的 publishStatus / endTime 重算。 （`src/views/onlineTraining/training.vue#L483-L486`, `src/common/mixins/commonMixins.js#L67-L73`）

### 设为私密 / 取消私密（`flow_set_private`）
- **触发入口**：`「•••」展开菜单里的「设为私密」/「取消私密」（文案随 showType === 2 切换）` / `@click.stop="setPrivate(scope.row)"`（`src/views/onlineTraining/training.vue#L120-L122`）
- **前置条件**：row.id 存在且 statusLoadingMap[row.id] 为假；二次确认弹窗：设为私密时提示「私密后小程序列表不会展示，只能通过我的消息跳转」，取消私密时提示「您确定要取消私密吗？」
  1. 条件：无条件 → publishStatus = row.showType === 2 ? 1 : 2，先 $set statusLoadingMap[row.id] = true，await this.$confirm(title, '提示', {type: 'warning'})。 → 结果：取消确认时在 catch 中仅复位 loading，不发请求。 （`src/views/onlineTraining/training.vue#L462-L473`）
  2. 条件：仅在用户确认后 → updateApi({id: row.id, publishStatus}, row.id) → trainingUpdate 提交私密状态；成功后 delUpdatePage 修正页码并 getList() 刷新。（`callId`: training__training__c005__trainingUpdate, training__training__c004__trainingList） → 结果：课程在已上线 / 私密之间切换，列表状态列同步刷新。 （`src/views/onlineTraining/training.vue#L474`, `src/views/onlineTraining/training.vue#L480-L491`）

### 删除课程（`flow_delete_course`）
- **触发入口**：`「•••」展开菜单里的红色「删除」` / `@click="remove(scope.row)"`（`src/views/onlineTraining/training.vue#L123`）
- **前置条件**：row.id 存在（if (!row.id) return）；二次确认弹窗「您确定要删除课程【…】吗？删除后关联数据会丢失且不可恢复，请谨慎操作！」；后端会拦截正在被引用的课程
  1. 条件：仅在确认弹窗点击确定后 → deleteApi({id: row.id}) → trainingDelete 提交删除（application/x-www-form-urlencoded）；$message[res.errno === 0 ? 'success' : 'warning'](res.errmsg)。（`callId`: training__training__c006__trainingDelete） → 结果：删除成功时后端同时清理报名、二维码、积分等关联数据；失败（如课程被引用）时直接弹出后端提示且不刷新列表。 （`src/views/onlineTraining/training.vue#L123`, `src/views/onlineTraining/training.vue#L427-L433`, `src/views/onlineTraining/training.vue#L494-L502`）
  2. 条件：仅在 res.errno === 0 时 → this.page = delUpdatePage({oldPage: this.page, data: this.list}) 后调用 getList() 刷新列表（当前页仅剩 1 条且不在第 1 页时自动回退一页）。（`callId`: training__training__c004__trainingList） → 结果：课程从列表中消失，页码按 delUpdatePage 规则修正。 （`src/views/onlineTraining/training.vue#L497-L500`, `src/common/mixins/commonMixins.js#L67-L73`）

### 把课程上到小程序首页轮播（`flow_add_to_slide`）
- **触发入口**：`「•••」展开菜单里的「上轮播」` / `@click="addToSlide(scope.row)"`（`src/views/onlineTraining/training.vue#L118`）
- **前置条件**：row.id 存在且 row.thumbImg 非空（无配图时直接 warning 并 return）；二次确认弹窗「确定将课程【…】添加到小程序首页轮播吗？」
  1. 条件：仅在确认弹窗点击确定后 → 组装 params = {shId, slideImg: row.thumbImg, articleId: row.id, slideTitle: row.title, slideType: 0, publishStatus: 1, parentSn: 0, categorySn: 0, infoType: 29} 并 addHomeSlide(params)→ POST /admin/infoApp/homeSlide/add（JSON；slideType=0 表示小程序首页，publishStatus=1 直接发布）。（`callId`: training__training__c001__addHomeSlide） → 结果：res.errno === 0 时提示「已成功添加到小程序首页轮播！」，否则提示 res.errmsg || '添加失败'。 （`src/views/onlineTraining/training.vue#L118`, `src/views/onlineTraining/training.vue#L255-L283`）

### 拖拽或直接输入排序号调整课程顺序（`flow_sort_course`）
- **触发入口**：`首列拖拽手柄（DraggedSvg）与「序号」列的可点击排序号（sort-order）` / `Sortable 的 onEnd（handle: '.draggedSvg'）与 sort-order 的 @click="updateSortOrder(row)" → @blur="confirmSortOrder"`（`src/views/onlineTraining/training.vue#L26-L33`）
- **前置条件**：sortOrderInteractionEnabled 为真（tagId === '' || tagId === null，即未选培训分类）；拖拽场景下节流标记 isThrottled 未生效：该标记被 onMove 的 100ms 自动滚动节流与 onEnd 落位后的 3 秒窗口共用，任一生效期内落位都会被判「操作过于频繁」并回滚（提示固定按 throttleTimeout=3 写「请过3秒再试」）
  1. 条件：仅在拖拽落点索引发生变化（oldIndex !== newIndex）且共享节流标记 isThrottled 未生效（onMove 的 100ms 自动滚动节流或落位后的 3 秒窗口内落位都会被拒） → Sortable onEnd 以 {shId: context.$getShId(), id: 旧行 id, sortOrder: 新位置行的 sortOrder} 调用 updateCourseSort；成功后 context.$message 提示 success 并执行 callback（默认 context.getList），失败则提示 warning 并把列表还原为拖拽前快照。 → 结果：课程排序号在后端更新，随后列表重新拉取；节流期内再次拖拽会提示「操作过于频繁，请过3秒再试」并回滚视图。 （`src/utils/sortOrder.js#L45-L56`, `src/utils/sortOrder.js#L82-L117`, `src/views/onlineTraining/training.vue#L246-L252`）
  2. 条件：仅在点击排序号进入编辑、输入合法数字后失焦/回车，且新值与 row.sortOrder 不同 → sort-order 组件 confirmSortOrder 用 apiMap 取 updateCourseSort（父页传入 api="updateCourseSort"），以 {id, sortOrder} 调用；errno === 0 时清空编辑态并 $emit('success')，父页 @success="getList" 触发列表刷新。（`callId`: training__training__c004__trainingList） → 结果：单行排序号更新成功并刷新列表；输入空值或负数时提示「请输入正确的排序号！」，与旧值相同则静默退出；接口失败时回填原排序号。 （`src/components/util/sortOrder.vue#L61-L101`, `src/views/onlineTraining/training.vue#L29-L33`）

### 点击行高亮当前课程（`flow_row_click_highlight`）
- **触发入口**：`表格行（el-table @row-click）` / `@row-click="handleRowClick"`（`src/views/onlineTraining/training.vue#L24`）
  1. 条件：无条件 → handleRowClick(row)：this.currentRow = row，并调用 this.$refs.Table.setCurrentRow(row) 让 highlight-current-row 高亮该行。 → 结果：当前行保持高亮选中态，不发起任何后端请求。 （`src/views/onlineTraining/training.vue#L24`, `src/views/onlineTraining/training.vue#L591-L594`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `training__training__c001__addHomeSlide` | 上轮播 | `POST /admin/infoApp/homeSlide/add` | `9031d33138f122426fc4504a7078925fa70f6b153e84cb6ae50b2d88b99f7b4e` | if (!row.id) return; ; if (!row.thumbImg) { return this.$message.warning("该课程没有配图，请先编辑课程添加配图后再添加到轮播"); } | `src/views/onlineTraining/training.vue#L275` |
| `training__training__c002__certList` | getCertList | `GET /admin/cert/certList` | `f8f4da8f6e2fde8c3b733f17e74c857015b5ead2af55d0b737dc456b5b2b4cb5` | - | `src/views/onlineTraining/training.vue#L331` |
| `training__training__c003__examinationList` | getQuestionList | `GET /admin/examination/list` | `f3cfea41672fa2e6db1014b904d87d84e63b1bb0dc339337de380d47b734efb4` | - | `src/views/onlineTraining/training.vue#L338-L343` |
| `training__training__c004__trainingList` | 初始化/加载 | `GET /admin/training/courseList` | `d09281afb834ef42c06fe309db45cd7d32011b03c2ac208c7bec5cfb73a012a9` | - | `src/views/onlineTraining/training.vue#L378` |
| `training__training__c005__trainingUpdate` | updateApi | `POST /admin/training/course/update` | `f5efa959fe2cf03a3517e938fe24fb0d853c42d126052e567b854cf0e4ef78b4` | - | `src/views/onlineTraining/training.vue#L481` |
| `training__training__c006__trainingDelete` | deleteApi | `POST /admin/training/course/delete` | `3888f2dbf3d2c0570487e492136160f87d79c85d1c98fe55d82879f999fd3eca` | - | `src/views/onlineTraining/training.vue#L495` |
| `training__training__c007__classificationTree` | getTagList | `GET /admin/classification/tagTree` | `81ae9117f0673a2274a2f4ce81646f2ab06073f24a37ab347a1ddc3d6065e034` | - | `src/views/onlineTraining/training.vue#L515` |
| `training__training__c008__getTrainingSignUpCode` | div | `GET /admin/training/getSignUpCode` | `2fa8ee990f50e9586c45b7e5c446dfe67e45e0f356b7718a156606752c229ffd` | if (!row.id) return; | `src/views/onlineTraining/training.vue#L549` |
| `training__training__c009__getShortLink` | 短链接 | `GET /admin/sms/getShortLink` | `a7353e1a607247881daeaf7d327f12df71930fbe8cffd9b878733b88d3628032` | if (!id) return | `src/views/onlineTraining/training.vue#L577-L581` |
| `training__training__c010__copyTrainingCourse` | 复制 | `POST /admin/training/course/copy` | `24339e0f74293a56bf32e3a66d033c7c6e00a3285c3c3879024c74306ed53eff` | if (!row.id) return; | `src/views/onlineTraining/training.vue#L613` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `training__training__c003__examinationList` | `data.list` | `list` | 是 | - | `src/views/onlineTraining/training.vue#L347` |
| `training__training__c004__trainingList` | `data.list` | `list` | 是 | - | `src/views/onlineTraining/training.vue#L381` |
| `training__training__c004__trainingList` | `data.total` | `total` | 是 | - | `src/views/onlineTraining/training.vue#L382` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__column__DraggedSvg`（`src/components/column/DraggedSvg.vue`，确定性：`conditional`）
  - `comp__components__util__sortOrder`（`src/components/util/sortOrder.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `new__specRead`（参数：id, title, type，`src/views/onlineTraining/training.vue#L287-L294`）
  - `push` → `training__examResults`（参数：courseId, type, title, examinationId，`src/views/onlineTraining/training.vue#L299-L302`）
  - `push` → `training__trainingSignList`（参数：id, title, examinationId，`src/views/onlineTraining/training.vue#L308-L315`）
  - `push` → `activitySet__signUpSet`（参数：id, title, type，`src/views/onlineTraining/training.vue#L320-L327`）
  - `push` → `training__trainingUpdate`（参数：无，`src/views/onlineTraining/training.vue#L410-L413`）
  - `push` → `training__classes`（参数：id, tit，`src/views/onlineTraining/training.vue#L418-L424`）
  - `push` → `notice__msgSend`（参数：msgType, id，`src/views/onlineTraining/training.vue#L437-L440`）
  - `push` → `training__trainingTag`（参数：无，`src/views/onlineTraining/training.vue#L505-L507`）

## 七、副作用与异常边界

- **[storage_write]** `localStorage:training`：beforeRouteLeave 时把 this.activeName 写入 localStorage 键 'training'，下次进入 created 读取后立即 removeItem；activeName 目前仅作为该缓存的载体（模板中已无 tab 绑定）。（`src/views/onlineTraining/training.vue#L212-L215`, `src/views/onlineTraining/training.vue#L219-L222`）
- **[vuex_write]** `Vuex:pageCommonState[$route.fullPath]`：pageStateMixin 的 beforeDestroy 按 needSetDataKeyMixin（本页 created 赋值为 ["page","size"]）把 page/size 以 $route.fullPath 为 key 提交到 Vuex pageCommonState，用于下次进入恢复分页。（`src/common/pageStateMixin.js#L22-L28`, `src/common/pageStateMixin.js#L35-L39`, `src/views/onlineTraining/training.vue#L218`）
- **[shared_component_open]** `comp__components__column__DraggedSvg`：表格首列在 sortOrderInteractionEnabled 为真时渲染 DraggedSvg 拖拽手柄（.draggedSvg 即 Sortable 的 handle），拖拽结束触发 updateCourseSort({shId,id,sortOrder}) 并回调 getList 刷新。（`src/views/onlineTraining/training.vue#L26-L28`, `src/components/column/DraggedSvg.vue#L1-L19`, `src/utils/sortOrder.js#L93-L117`）
- **[shared_component_open]** `comp__components__util__sortOrder`：序号列在 sortOrderInteractionEnabled 为真时渲染 sort-order 组件（:row、api="updateCourseSort"、@success="getList"）：点击序号变输入框，失焦调用 updateCourseSort，成功后 emit success 让父页刷新列表；选分类后该列改为 displayRowIndex 计算的当前页连续序号。（`src/views/onlineTraining/training.vue#L29-L33`, `src/components/util/sortOrder.vue#L61-L101`）
- **[clipboard]** `浏览器剪贴板（document.execCommand('copy')）`：短链接弹窗内点击链接文本触发 copyToClipboard：动态创建 textarea 选中复制后移除节点，并提示「链接已复制到剪贴板」。（`src/views/onlineTraining/training.vue#L137`, `src/views/onlineTraining/training.vue#L559-L567`）
- **[api_mutation]** `/admin/training/course/delete`：删除课程走独立 deleteApi → trainingDelete({id})，成功后按 delUpdatePage 修正页码再 getList 刷新；后端会拦截被引用的课程并返回提示。（`src/views/onlineTraining/training.vue#L427-L433`, `src/views/onlineTraining/training.vue#L494-L502`）
- **[other]** `el-dialog:shortLinkObj.shortLinkDialog（短链接复制弹窗）`：clickShorLink 成功后把 shortLinkObj.shortLinkDialog 置 true 打开弹窗，标题为「课程名-短链接」，内容为 /admin/sms/getShortLink 返回的短链。（`src/views/onlineTraining/training.vue#L130-L139`, `src/views/onlineTraining/training.vue#L583-L588`）
- **[route_navigation]** `training__trainingUpdate / training__classes / training__trainingSignList / training__examResults / new__specRead / notice__msgSend / training__trainingTag`：页内 7 个按钮与图标入口通过 this.$router.push 跳转到这些页面（详见各 userFlows）；另有 goSetSign 构造的 activitySet__signUpSet 跳转因模板未绑定而不可达（见 edgeCasesAndErrors）。（`src/views/onlineTraining/training.vue#L286-L316`, `src/views/onlineTraining/training.vue#L409-L425`, `src/views/onlineTraining/training.vue#L435-L441`, `src/views/onlineTraining/training.vue#L504-L508`）

- **边界/异常**：方法 goSetSign(row)（源码第 318–328 行，构造 this.$router.push({path: '/activitySet/signUpSet', query: {id, title, type: 3}})）在模板中没有任何 @click 绑定，全文件搜索不到 goSetSign 的调用点 → goSetSign 是未绑定的死代码：页面无任何按钮/图标可触发它，因此进入报名设置页 activitySet__signUpSet 的跳转不可达、无入口；报名相关入口只有行内「报名列表」与「报名人数」（走 trainingSignList）。（`src/views/onlineTraining/training.vue#L104-L127`, `src/views/onlineTraining/training.vue#L318-L328`）
- **边界/异常**：点「上轮播」但 scope.row.thumbImg 为空 → 方法在发起确认前直接 return this.$message.warning('该课程没有配图，请先编辑课程添加配图后再添加到轮播')，不会调用 /admin/infoApp/homeSlide/add。（`src/views/onlineTraining/training.vue#L255-L260`）
- **边界/异常**：点状态列切换上下线，但 row.endTime 已过期（new Date(row.endTime) <= new Date()） → 先复位 statusLoadingMap[row.id]，再弹出「课程【…】已于{endTime}过期，请修改截止时间再上线！」提示并中止，不发起 trainingUpdate。（`src/views/onlineTraining/training.vue#L451-L454`）
- **边界/异常**：删除的课程正在被其他业务引用（后端拦截删除）或 trainingDelete 返回 errno !== 0 → 只把后端 res.errmsg 以 warning 弹出，不执行 delUpdatePage 与 getList，列表保持原样；请求异常时 catch 静默。（`src/views/onlineTraining/training.vue#L494-L502`）
- **边界/异常**：表格 loading 的解除时机：tableLoading 初值为 true（第 180 行），created 中被 getQuestionList 置 true（第 337 行），仅由该请求结束置 false（第 348 行） → 课程列表 getList 的返回并不复位 tableLoading；若 examination/list（size: 1000000）较慢，课程表格会一直显示 loading 遮罩，且该请求 errno !== 0 时 tableLoading 停留在 true 不再复位。（`src/views/onlineTraining/training.vue#L180`, `src/views/onlineTraining/training.vue#L336-L349`）
- **边界/异常**：created 中仍然发起的 certList(type: 2) 与 examinationList(type: 1) 两个请求，其返回值分别写入 this.certList、this.questionList → 这两个字段在模板与脚本其余部分均未被读取（历史遗留数据加载），属于只写不读的无效载荷；examinationList 还以 size: 1000000 一次性全量拉取考试列表。（`src/views/onlineTraining/training.vue#L189-L190`, `src/views/onlineTraining/training.vue#L330-L349`）
- **边界/异常**：模板中「批量上线 / 批量下线 / 批量删除」按钮块被整体注释（第 141–145 行），对应 batchOnline / batchRemove 方法未定义、multiSelection 也不存在 → 批量操作无任何入口、不可达；删除只能逐行通过「•••」菜单的「删除」执行。（`src/views/onlineTraining/training.vue#L141-L145`, `src/views/onlineTraining/training.vue#L427-L433`）
- **边界/异常**：选中了某个培训分类（this.tagId 非空） → sortOrderInteractionEnabled 变为 false：拖拽手柄列与 sort-order 组件均不再渲染，序号列改用 displayRowIndex 显示当前页连续序号，且 getList 成功后 syncTrainingSortableDisabled 把 Sortable 实例 disabled 置 true，避免跨分类误改排序。（`src/views/onlineTraining/training.vue#L26-L33`, `src/views/onlineTraining/training.vue#L205-L209`, `src/views/onlineTraining/training.vue#L240-L244`）
- **边界/异常**：生成短链接时 /admin/sms/getShortLink 返回 errno !== 0 → 只弹出 res.errmsg 警告，shortLinkObj.shortLinkDialog 保持 false，不打开复制弹窗。（`src/views/onlineTraining/training.vue#L577-L589`）
- **边界/异常**：生成报名二维码时 /admin/training/getSignUpCode 返回 errno !== 0 → 弹出 res.errmsg 警告并 return，该行 signUpCode 不被赋值，列表也不做 splice 替换，刷新图标保持可点击。（`src/views/onlineTraining/training.vue#L547-L557`）
- **边界/异常**：删除课程时在二次确认框点「取消 / 关闭」 → remove 是 async 方法且直接 await this.$confirm(...)、没有 try/catch：取消会让 $confirm 以 'cancel' reject，该 async 方法返回的 Promise 无人消费，产生未捕获 Promise rejection（界面无提示、也不发删除请求）；本页其他确认入口 addToSlide/handleCopy 的 .catch(() => {}) 与 toggleOnline/setPrivate 的 try-catch 都会消费该 rejection，只有 remove 例外。（`src/views/onlineTraining/training.vue#L427-L433`）
- **边界/异常**：getList(hasAdd) 的 hasAdd === 'hasAdd' 分支（按 total/size 计算最后一页） → 全文件没有任何调用点传入 'hasAdd'：created、search、handlePageChange、updateApi/deleteApi 成功回调均以无参形式调用 getList()，模板 @success="getList" 也只收到 sort-order emit 的无 payload success 事件（参数为 undefined），该分支属死代码，页码恒由 this.page 决定。（`src/views/onlineTraining/training.vue#L360-L372`, `src/views/onlineTraining/training.vue#L31`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：序号列 sort-order 组件与 DraggedSvg 拖拽实例内部调用的排序接口 updateCourseSort（src/api/sortOrder.js）不在本页 apiCalls 契约内（契约未登记该调用点），其请求参数拼装（shId/id/sortOrder）、3 秒节流回滚与成功回调均封装在共享组件与 src/utils/sortOrder.js 中。（`src/components/util/sortOrder.vue#L88-L100`, `src/utils/sortOrder.js#L82-L117`）
- **[other]**（`refId=None`）：created 中发起的 certList（c002）与 examinationList（c003）返回值写入 this.certList / this.questionList 后再无任何读取点，无法从本页源码判断其业务用途，疑似迁移前的证书/题库选择器遗留。（`src/views/onlineTraining/training.vue#L189-L190`, `src/views/onlineTraining/training.vue#L330-L349`）
