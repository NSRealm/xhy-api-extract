# `/training/exam` — 在线培训 > 在线考试

- **`pageId`**：`training__exam` · **菜单域**：`training` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/onlineTraining/exam/exam.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3047-L3054`

## 一、页面概览

「在线考试」列表页（/training/exam）位于左侧导航「在线培训 -> 在线考试」，用于维护协会在线考试（组件同时支持 examType=2 的知识竞赛轮次列表）列表。首屏在 created 中先拉考试分类（type=18）、再按 examType 拉考试列表；行内提供编辑、上线/下线、复制考试、短链接、报名二维码生成与预览、报名列表、考试结果、刷题记录与删除等操作。本路由在左侧菜单的显隐由后端 res.path 重算（permission.js 第 42–44 行），登录后可直接通过地址栏访问且无 meta.adminPerm 限制。页面直接关联 8 条已匹配的 xhy-api 接口（另有 1 条 /admin/examination/updateExaminationSetting 后端未匹配），均需 Bearer Token 身份；报名二维码预览由共享组件 xhy-image-preview-viewer 承担。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「在线培训 -> 在线考试」进入 /training/exam；也可由已登录管理员直接输入地址访问。同一组件在父级传 examType=2 时复用为「知识竞赛轮次」列表，但本路由的路由记录未透传该 prop，因此按 prop 默认值 1 运行。
- **URL 参数**：id=知识竞赛 ID，来自 this.$route.query.id；仅在 hasRace（examType===2）为真时读取并存入 examTypeId，作为 raceId 查询赛事轮次列表（src/views/onlineTraining/exam/exam.vue#L328）；examType=组件 prop（Number，默认 1）：1 正常考试 / 2 知识竞赛的考试 / 3 每日答题 / 4 培训的考试 / 5 继续教育考试；来源为父级 prop，本路由未传，恒为 1（故 hasRace 恒为 false）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/training/exam`） · 静态隐藏：`False`
- 运行时由 permission.js 第 42–44 行按后端返回的 res.path 重算 child.meta.hidden：本路由未配置 meta.adminPerm，走 !checkPathExistence(role, 父级 path, '/training/exam') 分支——后端下发该菜单路径时左侧菜单显示，未下发时隐藏
- 该计算结果只影响左侧导航显隐，不改变路由注册与地址栏可达性

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 第 158 行的 whiteList 数组内，属于需登录路由：shId / adminId / Authorization 任一缺失时被重定向到 /login（第 160–168 行）
- 登录后由 loadChamberRoutes 拉取后端菜单并 router.addRoutes 全量注册动态路由，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截（第 170–178 行）；本路由未配置 meta.adminPerm，不会触发第 173–176 行的非超管重定向 /dashboard/home，也不按后端菜单的 res.path 对地址栏直达做拦截

### 2.3 页内控件门控（`uiElementGuards`）
- 「分类」下拉与「分类管理」按钮仅在 !hasRace（examType !== 2）时渲染
- 「返回」按钮仅在 hasRace（examType === 2 的知识竞赛模式）时渲染，点击执行 returnBack()
- 「结果」按钮同时受 v-if="!hasRace" 与 v-perm="'exam.result'" 控制：协会 chamberInfo.buttonPermission 未包含 exam.result 时指令把元素 display 置为 none（src/common/vueUtils.js 第 91–98 行）
- 「删除」按钮受 v-if="!scope.row.courseSelected && !scope.row.examDelete" 控制（课程占用或后端标记不可删时隐藏）
- 表格「状态」「分类」「报名二维码」三列均受 v-if="!hasRace" 控制；「上线/下线」按钮文案由 {{ scope.row.showType ? '下线' : '上线' }} 决定
- 报名二维码列：行内 signUpCode 非空时渲染二维码预览按钮，否则渲染刷新图标用于生成报名码
- 报名二维码预览组件 xhy-image-preview-viewer 仅在 signUpCodePreview.visible 为真时挂载

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：10 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页共 11 处前端调用点，其中 10 处命中后端契约（对应 10 条去重后端路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。其余 1 处调用（/admin/examination/updateExaminationSetting（UNMATCHED_FRONTEND_ONLY））未匹配到后端 v1 契约路由，其服务端鉴权策略暂无法基于后端契约断言。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件 → pageStateMixin 的 created 先执行：以 this.$route.fullPath 为 key 读取 Vuex pageCommonState 快照，并把与当前实例同名（hasOwnProperty）的字段回填（page / size / publishStatus / title / classificationId 等）。；结果：分页与筛选条件恢复为上次离开本页时的取值；本页组件 created 随后把 needSetDataKeyMixin 设为 ["page", "size", "publishStatus", "title", "classificationId"]，供离开页面时回写。 （证据：`src/common/pageStateMixin.js#L10-L20`, `src/common/pageStateMixin.js#L35-L39`, `src/views/onlineTraining/exam/exam.vue#L324`）
2. **[created]** 条件：按 hasRace 分支：非竞赛模式（examType !== 2）拉考试分类；竞赛模式（examType === 2）不拉分类，改写 questionTypeMap 并读取 $route.query.id → 组件 created 按 hasRace 分支：非竞赛模式调用 getClassificationList()，以 shId + type=18 + page=1 + size=0 调用 classificationList 拉取考试分类；竞赛模式则把 questionTypeMap 改写为单选/多选/不定项/判断四类（去掉填空与问答题型）并把 this.$route.query.id 存入 examTypeId。该请求按源码顺序同步发起、无 await 阻塞，与下一步的列表请求异步并发完成。（覆盖 `callId`: training__exam__c004__classificationList）；结果：填充分类下拉选项（res.data?.list || []），表格「分类」列由 getCategoryName(categoryId) 显示分类名；errno !== 0 时静默返回不提示。 （证据：`src/views/onlineTraining/exam/exam.vue#L323-L340`, `src/views/onlineTraining/exam/exam.vue#L434-L444`）
3. **[created]** 条件：首屏无条件发起；若 hasRace 为真且 examTypeId 为空，getList 会在设置 tableLoading 前提前 return、不发起列表请求（本路由 hasRace 恒为 false，不会触发） → 接着调用 getList()：以 page / size / shId / showCourseSelected=false 组装参数，title 非空时传 title，publishStatus !== -1 时传 publishStatus，classificationId 非 '' 且非 null 且非 undefined 时传 categoryId；hasRace 为真则改用 getRaceExamList 并传 raceId=examTypeId，否则用 examinationList。（覆盖 `callId`: training__exam__c005__getRaceExamList, training__exam__c006__examinationList）；结果：渲染考试列表（getRaceExamList 时把 examinationId 映射为行 id、thumbImg 取逗号前第一段），随后 this.tableLoading = false、selectedRow 存在时 resetChoose()（先 clearSelection 再按 id 重新 toggle 选中）、写入 total 并执行 handList()：endTime 为空、或 endTime ≥ 当前时间（未过期，含恰好相等）时 showType=publishStatus，否则 showType=false。 （证据：`src/views/onlineTraining/exam/exam.vue#L339`, `src/views/onlineTraining/exam/exam.vue#L461-L498`, `src/views/onlineTraining/exam/exam.vue#L500-L510`）

## 四、用户核心交互流

### 按上线状态/考试分类/考试名称筛选考试列表（`flow_search_exam`）
- **触发入口**：`「请选择」状态下拉、选择分类下拉与考试名称输入框` / `@change="search"（状态与分类各一处）/ @input="search"（名称输入框）`（`src/views/onlineTraining/exam/exam.vue#L6-L11`, `src/views/onlineTraining/exam/exam.vue#L12-L20`, `src/views/onlineTraining/exam/exam.vue#L23-L24`）
- **前置条件**：分类下拉仅在 !hasRace 时渲染且 clearable；清空后 classificationId 为空值，getList 的 categoryId 判定不成立、不携带该参数（即不限分类）；名称输入框 maxlength=100，@input 即触发（无防抖）
  1. 条件：无条件 → search() 先把 page 重置为 1，再调用 getList() 按当前 title / publishStatus / classificationId 重新请求列表；publishStatus 默认 -1（全部）时不传该参数。 → 结果：列表数据、total 与「考试数量：N」同步刷新。 （`src/views/onlineTraining/exam/exam.vue#L456-L459`, `src/views/onlineTraining/exam/exam.vue#L461-L473`）

### 添加考试（按模式跳转新建页）（`flow_add_exam`）
- **触发入口**：`添加考试` / `@click="popupDialog_add()"`（`src/views/onlineTraining/exam/exam.vue#L25`）
  1. 条件：hasRace 为真（examType===2）时跳 /activitySet/raceExamEdit，否则跳 /training/examUpdate → popupDialog_add() 按 hasRace 分支 $router.push：竞赛模式 push { path: '/activitySet/raceExamEdit', query: { raceId: this.examTypeId } }，普通模式 push { path: '/training/examUpdate' }。 → 结果：离开列表进入考试新建/编辑页；本路由 examType 恒为 1，实际只会走 /training/examUpdate。 （`src/views/onlineTraining/exam/exam.vue#L562-L573`）

### 编辑已有考试（`flow_edit_exam`）
- **触发入口**：`编辑` / `@click.stop="popupDialog_modify(scope.row)"`（`src/views/onlineTraining/exam/exam.vue#L93`）
  1. 条件：hasRace 为真时跳 /activitySet/raceExamEdit，否则跳 /training/examUpdate → popupDialog_modify(row) 按 hasRace 分支 push：竞赛模式 { path: '/activitySet/raceExamEdit', query: { raceId: this.examTypeId, id: row.id } }，普通模式 { path: '/training/examUpdate', query: { id: row.id } }。 → 结果：进入带 id 的考试编辑页。 （`src/views/onlineTraining/exam/exam.vue#L575-L587`）

### 进入考试分类管理（`flow_exam_classification`）
- **触发入口**：`分类管理` / `@click="goClassification()"`（`src/views/onlineTraining/exam/exam.vue#L26`）
- **前置条件**：按钮仅在 !hasRace 时渲染
  1. 条件：无条件 → goClassification() 直接 $router.push({ path: '/training/examClassification' })，不带 query。 → 结果：进入考试分类管理页（该页为 Tag 组件壳，见 training__examClassification 说明）。 （`src/views/onlineTraining/exam/exam.vue#L452-L454`）

### 查看某场考试的报名列表（`flow_sign_up_list`）
- **触发入口**：`报名列表` / `@click.stop="goSignUp(scope.row)"`（`src/views/onlineTraining/exam/exam.vue#L97`）
- **前置条件**：按钮仅在 !hasRace 时渲染
  1. 条件：无条件 → goSignUp(row) 执行 $router.push({ path: '/training/examSignList', query: { id: row.id, title: row.title } })。 → 结果：进入该考试的报名名单页，标题透传考试名。 （`src/views/onlineTraining/exam/exam.vue#L411-L417`）

### 查看某场考试的考试结果（`flow_exam_results`）
- **触发入口**：`结果` / `@click="goResults(scope.row)"`（`src/views/onlineTraining/exam/exam.vue#L99-L101`）
- **前置条件**：按钮同时受 v-if="!hasRace" 与 v-perm="'exam.result'" 限制，无该按钮权限时元素被隐藏
  1. 条件：无条件 → goResults(row) 执行 $router.push({ path: '/training/examResults', query: { examinationId: row.id } })。 → 结果：进入考试结果页，按 examinationId 查询并展示该考试的成绩列表。 （`src/views/onlineTraining/exam/exam.vue#L531-L536`）

### 生成并预览考试报名二维码（`flow_exam_signup_code`）
- **触发入口**：`报名二维码列（刷新图标 / 二维码缩略图按钮）` / `@click="getSignUpCode(scope.row)" / @click.stop="previewSignUpCode(scope.row)"`（`src/views/onlineTraining/exam/exam.vue#L66-L78`）
- **前置条件**：该列仅在 !hasRace 时渲染；signUpCode 为空时显示刷新图标（生成入口），非空时显示预览按钮
  1. 条件：仅在 row.id 为真时（if (!row.id) return 不成立） → getSignUpCode(row) 调 getExamSignUpCode({ shId: this.$getShId(), examinationId: row.id })，成功后把返回值写入 row.signUpCode，并按 id 用 list.splice 替换列表中的对应项，使该行切换为二维码预览按钮。（`callId`: training__exam__c010__getExamSignUpCode） → 结果：res.data 非空时该行出现二维码缩略图；res.data 为空时 signUpCode 置空、该行仍显示刷新图标；errno !== 0 时 $message.warning(res.errmsg) 且不回写该行。 （`src/views/onlineTraining/exam/exam.vue#L640-L651`）
  2. 条件：仅在 row.signUpCode 非空时 → previewSignUpCode(row) 先自增 signUpCodePreviewRequestId，再以 createQrCodeImage(row.signUpCode, title || '考试报名码') 生成图片，按 requestId 丢弃过期结果后置 signUpCodePreview = { visible: true, image, fileName }，挂载共享组件 xhy-image-preview-viewer（传入 url-list、data-download-file-name 与 on-close）。 → 结果：弹出二维码预览层并支持按「考试名-报名二维码.png」下载；生成失败提示「二维码生成失败，请检查图片访问权限后重试」。 （`src/views/onlineTraining/exam/exam.vue#L653-L666`, `src/views/onlineTraining/exam/exam.vue#L125-L130`）

### 获取考试短链接并复制（`flow_short_link_copy`）
- **触发入口**：`短链接` / `@click.stop="clickShorLink(scope.row)"`（`src/views/onlineTraining/exam/exam.vue#L109`）
- **前置条件**：按钮位于操作列「•••」气泡菜单内，且被 <template v-if="!hasRace"> 包裹
  1. 条件：仅在 id（row.id 或 shortLinkObj.id）非空时（if (!id) return 不成立） → clickShorLink(row) 调 getShortLink({ shId: this.$getShId(), pagePath: 'package-training/pages/examDetail/examDetail', query: `id=${id}` })；成功后把 shortLinkObj 合并为 { shortLinkDialog: true, shortLinkTit: `${row.title}-短链接`, shortLinkUrl: res?.data || '' }（row.title 为空时 shortLinkTit 沿用上一次的值）。（`callId`: training__exam__c011__getShortLink） → 结果：弹出短链接弹窗并展示可点击的链接文本。 （`src/views/onlineTraining/exam/exam.vue#L683-L702`, `src/views/onlineTraining/exam/exam.vue#L132-L141`）
  2. 条件：无条件 → 点击弹窗内链接文本 {{ shortLinkObj.shortLinkUrl }} 触发 copyToClipboard(url)：动态创建 textarea、select() 后 document.execCommand('copy')，再移除节点并提示「链接已复制到剪贴板」。 → 结果：短链接写入系统剪贴板。 （`src/views/onlineTraining/exam/exam.vue#L139`, `src/views/onlineTraining/exam/exam.vue#L673-L681`）

### 上线/下线考试（`flow_toggle_online`）
- **触发入口**：`{{ scope.row.showType ? '下线' : '上线' }}` / `@click="setOnline(scope.row)"`（`src/views/onlineTraining/exam/exam.vue#L111-L113`）
- **前置条件**：按钮位于「•••」气泡菜单内的 <template v-if="!hasRace"> 块中；先弹出 $confirm 二次确认（取消则不发起请求）
  1. 条件：仅在 item.endTime 为空、或 new Date(item.endTime) <= new Date() 不成立（未过期）时进入接口调用 → setOnline(item) 在二次确认后组装 { shId: this.$getShId(), examinationId: item.id, publishStatus: !item.showType }，调 updatePublishStatus；按 errno 提示 res.errmsg，errno===0 时再 getList() 刷新。（`callId`: training__exam__c001__updatePublishStatus） → 结果：发布状态取反（!item.showType）；若考试已过期则直接 return，不调用接口，改为 $confirm 提示「考试【…】已于…过期，请修改考试结束时间再上线！」。 （`src/views/onlineTraining/exam/exam.vue#L358-L374`）

### 复制考试并进入新考试编辑页（`flow_copy_exam`）
- **触发入口**：`复制` / `@click="examinationCopyClick(scope.row)"`（`src/views/onlineTraining/exam/exam.vue#L110`）
- **前置条件**：按钮位于「•••」气泡菜单内的 <template v-if="!hasRace"> 块中
  1. 条件：无条件 → examinationCopyClick(row) 打开「考试复制」弹窗，并把 copyParams.examinationId 置为 row.id、copyParams.newExaminationName 预填 row.title。 → 结果：弹窗出现，可修改新考试名称。 （`src/views/onlineTraining/exam/exam.vue#L589-L595`, `src/views/onlineTraining/exam/exam.vue#L187-L205`）
  2. 条件：仅在按钮不处于 btnLoading、copyParams.examinationId 非空且 copyParams.newExaminationName 非空时 → confirmCopyExamination() 调 copyExamination({ shId: this.$getShId(), examinationId: copyParams.examinationId, newExaminationName: copyParams.newExaminationName })；errno===0 时关闭弹窗、getList() 刷新，并在 res.data 非空时 $router.push({ path: '/training/examUpdate', query: { id: String(newId) } })。（`callId`: training__exam__c009__copyExamination） → 结果：复制成功跳转新考试编辑页（新考试无题库，需重新选题）；名称为空时提示「考试名称不能为空！」；「请重新点击复制！」仅在 copyParams.examinationId 为空时触发，而弹窗只能由 examinationCopyClick 打开且打开即写入 row.id，正常 UI 下该分支不可达，属防御性兜底。 （`src/views/onlineTraining/exam/exam.vue#L597-L638`）

### 删除考试（`flow_delete_exam`）
- **触发入口**：`删除` / `@click="sDelete(scope.row)"`（`src/views/onlineTraining/exam/exam.vue#L116-L117`）
- **前置条件**：按钮受 v-if="!scope.row.courseSelected && !scope.row.examDelete" 控制；$confirm 二次确认，实际可达文案为「您确定要删除吗？请谨慎操作！」；courseSelected 为真时追加「该考试有课程正在使用，」的分支在当前 UI 下不可达（courseSelected 为真时删除按钮本身被 v-if 隐藏），属防御性兜底
  1. 条件：hasRace 为真时调 deleteRaceExamination，否则调 deleteExamination → sDelete(row) 在确认后按 hasRace 分支 await 删除接口；errno===0 时先用 delUpdatePage({ oldPage: this.page, data: this.list }) 回退页码（data 仍是删除前的 this.list：删除前本页仅 1 条且 page>1 时 page-1），再 getList() 刷新。（`callId`: training__exam__c007__deleteRaceExamination, training__exam__c008__deleteExamination） → 结果：删除成功后列表与分页同步刷新；失败只提示 res.errmsg。 （`src/views/onlineTraining/exam/exam.vue#L512-L529`, `src/common/mixins/commonMixins.js#L67-L73`）

### 查看该考试的刷题记录（`flow_exercise_record`）
- **触发入口**：`刷题记录` / `@click="exportExerciseRecords(scope.row)"`（`src/views/onlineTraining/exam/exam.vue#L115`）
- **前置条件**：该按钮在「•••」气泡菜单内始终渲染（无 v-if 限制，知识竞赛模式下同样可见）
  1. 条件：无条件 → exportExerciseRecords(row) 执行 $router.push({ path: '/training/exerciseRecord', query: { examinationId: row.id, questionName: row.title } })。 → 结果：进入刷题记录页并按考试 id 过滤。 （`src/views/onlineTraining/exam/exam.vue#L351-L356`, `src/views/onlineTraining/exam/exam.vue#L706-L714`）

### 返回上一页（知识竞赛模式）（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack()"`（`src/views/onlineTraining/exam/exam.vue#L27`）
- **前置条件**：按钮受 v-if="hasRace" 控制；本路由未透传 examType，hasRace 恒为 false，因此在 /training/exam 上该按钮不渲染
  1. 条件：无条件 → returnBack()（src/common/mixin.js）先 $closeTagView() 关闭当前标签页并触发 SET_NEED_REFRESH，再 $router.go(-1) 返回上一页。 → 结果：回退到上一个页面并移除当前页签。 （`src/common/mixin.js#L422-L426`, `src/common/index.js#L250-L260`）

### 「题目数量」弹窗设置与保存（源码存在但模板无入口，当前不可达）（`flow_question_set_unreachable`）
- **触发入口**：`「题目数量」弹窗（无任何模板入口）` / `questionSet(row)（模板未绑定任何 @click，questionSetVis 恒为 false）`（`src/views/onlineTraining/exam/exam.vue#L392-L408`, `src/views/onlineTraining/exam/exam.vue#L149-L185`）
- **前置条件**：questionSet 方法在模板中没有任何 @click 绑定，弹窗无法打开；本流程仅为记录该打开/保存路径的真实实现，属不可达死代码
  1. 条件：无条件（仅当 questionSet 被调用时） → questionSet(row) 以 { examinationId: this.questionSetId } 调 getExaminationSetting，errno !== 0 时提示 errmsg；否则按 questionTypeMap 把返回的各题型设置映射成 examSetList 数组，并置 questionSetVis = true 打开「题目数量」弹窗。（`callId`: training__exam__c002__getExaminationSetting） → 结果：（不可达）弹窗展示各题型的题目数量、每题分值、题库总题数与已选总分。 （`src/views/onlineTraining/exam/exam.vue#L392-L408`）
  2. 条件：仅在每种题型的 num 与 score 均通过 /^[0-9]\d*$/ 校验、且 Number(item.num) <= Number(item.questionCount) 时 → 点击弹窗底部「保存」触发 examSave()：先为每个题型补 shId，再调 updateExaminationSetting(JSON.stringify(this.examSetList), this.questionSetId)（POST，URL 带 examinationId），errno===0 时关闭弹窗。（`callId`: training__exam__c003__updateExaminationSetting） → 结果：（不可达）保存各题型抽题数量与分值；校验失败分别提示「请输入题目数量！」「请输入正确的题目数量！」「请输入正确的题目分值！」「请输入正确的题目数量,不能超过题库数！」。 （`src/views/onlineTraining/exam/exam.vue#L182`, `src/views/onlineTraining/exam/exam.vue#L419-L431`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `training__exam__c001__updatePublishStatus` | {{ scope.row.showType ? '下线' : '上线' }} | `POST /admin/examination/updatePublishStatus` | `37a4023eebf546475ce0bbdd9adba76e71815c18a31cad58611c257c73fa783f` | if (item.endTime && new Date(item.endTime) <= new Date()) { return this.$confirm(`考试【${item.title}】已于${item.endTime | `src/views/onlineTraining/exam/exam.vue#L370` |
| `training__exam__c002__getExaminationSetting` | questionSet | `GET /admin/examination/getExaminationSetting` | `ec680a9ae030e1faa92814a27c99db4eb31b5f105ec5530b253dfd543a809b0a` | - | `src/views/onlineTraining/exam/exam.vue#L395-L397` |
| `training__exam__c003__updateExaminationSetting` | 保存 | `POST /admin/examination/updateExaminationSetting` | `UNMATCHED_FRONTEND_ONLY` | - | `src/views/onlineTraining/exam/exam.vue#L428` |
| `training__exam__c004__classificationList` | getClassificationList | `GET /admin/classification/getList` | `965f01305ce57eca1eed12ea263c3adaeace41e3e5ee142ae1e3a17804b2c62b` | - | `src/views/onlineTraining/exam/exam.vue#L435-L440` |
| `training__exam__c005__getRaceExamList` | 初始化/加载 | `GET /admin/knowledgeRace/getRaceExamList` | `960c9869cef171a05cd6f99d6e112a96ca2b467472b98fb09087292b1ed385fc` | if (this.hasRace) | `src/views/onlineTraining/exam/exam.vue#L483` |
| `training__exam__c006__examinationList` | 初始化/加载 | `GET /admin/examination/list` | `f3cfea41672fa2e6db1014b904d87d84e63b1bb0dc339337de380d47b734efb4` | - | `src/views/onlineTraining/exam/exam.vue#L483` |
| `training__exam__c007__deleteRaceExamination` | 删除 | `POST /admin/knowledgeRace/deleteRaceExamination` | `a6da0280cc2cf04083e34282ee52ee412b34b922e9eeede8de27e11ceaebd6e9` | if (this.hasRace) | `src/views/onlineTraining/exam/exam.vue#L518` |
| `training__exam__c008__deleteExamination` | 删除 | `POST /admin/examination/deleteExamination` | `d46207ff61a7d5e2b5aa72737ee2edb87056082a6c61373329a887ad60b5c64a` | else of if (this.hasRace) | `src/views/onlineTraining/exam/exam.vue#L520` |
| `training__exam__c009__copyExamination` | 确 定 | `POST /admin/examination/copyExamination` | `9447f95ab3e37bf12e03ce97862d35234f9224cb8c7b87ccb7dce210805aacc4` | if (!copyParams.examinationId) { return this.$message.info("请重新点击复制！"); } ; if (!copyParams.newExaminationName) { return this.$message.warning("考试名称不能为空！"); } | `src/views/onlineTraining/exam/exam.vue#L618` |
| `training__exam__c010__getExamSignUpCode` | div | `GET /admin/examination/getSignUpCode` | `582f1b18e2146c704c14f73cd4f60b64ab6bf2debd8d472f8b26c7d333cea53d` | if (!row.id) return; | `src/views/onlineTraining/exam/exam.vue#L643` |
| `training__exam__c011__getShortLink` | 短链接 | `GET /admin/sms/getShortLink` | `a7353e1a607247881daeaf7d327f12df71930fbe8cffd9b878733b88d3628032` | if (!id) return | `src/views/onlineTraining/exam/exam.vue#L691-L695` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `training__exam__c004__classificationList` | `data.list` | `list` | 是 | - | `src/views/onlineTraining/exam/exam.vue#L442` |
| `training__exam__c005__getRaceExamList` | `data.list` | `list` | 是 | - | `src/views/onlineTraining/exam/exam.vue#L487` |
| `training__exam__c005__getRaceExamList` | `data.total` | `total` | 是 | - | `src/views/onlineTraining/exam/exam.vue#L494` |
| `training__exam__c006__examinationList` | `data.list` | `list` | 是 | - | `src/views/onlineTraining/exam/exam.vue#L487` |
| `training__exam__c006__examinationList` | `data.total` | `total` | 是 | - | `src/views/onlineTraining/exam/exam.vue#L494` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyImagePreviewViewer__xhyImagePreviewViewer`（`src/components/xhyImagePreviewViewer/xhyImagePreviewViewer.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `training__exerciseRecord`（参数：examinationId, questionName，`src/views/onlineTraining/exam/exam.vue#L352-L355`）
  - `push` → `training__examSignList`（参数：id, title，`src/views/onlineTraining/exam/exam.vue#L413-L416`）
  - `push` → `training__examClassification`（参数：无，`src/views/onlineTraining/exam/exam.vue#L453`）
  - `push` → `training__examResults`（参数：examinationId，`src/views/onlineTraining/exam/exam.vue#L532-L535`）
  - `push` → `activitySet__raceExamEdit`（参数：raceId，`src/views/onlineTraining/exam/exam.vue#L564-L567`）
  - `push` → `training__examUpdate`（参数：无，`src/views/onlineTraining/exam/exam.vue#L569-L571`）
  - `push` → `activitySet__raceExamEdit`（参数：raceId, id，`src/views/onlineTraining/exam/exam.vue#L577-L580`）
  - `push` → `training__examUpdate`（参数：id，`src/views/onlineTraining/exam/exam.vue#L582-L585`）
  - `push` → `training__examUpdate`（参数：id，`src/views/onlineTraining/exam/exam.vue#L629-L632`）
  - `push` → `training__exerciseRecord`（参数：examinationId, questionName，`src/views/onlineTraining/exam/exam.vue#L707-L713`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyImagePreviewViewer__xhyImagePreviewViewer`：报名二维码预览层：signUpCodePreview.visible 为真时挂载 xhy-image-preview-viewer，传入 url-list=[image]、data-download-file-name 与 on-close=closeSignUpCodePreview。（`src/views/onlineTraining/exam/exam.vue#L125-L130`, `src/views/onlineTraining/exam/exam.vue#L222-L228`）
- **[clipboard]** `剪贴板（document.execCommand('copy')）`：短链接弹窗内点击链接文本，copyToClipboard 通过临时 textarea + execCommand('copy') 写入剪贴板。（`src/views/onlineTraining/exam/exam.vue#L673-L681`）
- **[vuex_write]** `Vuex:pageCommonState[$route.fullPath]`：离开页面时 pageStateMixin 的 beforeDestroy 把 needSetDataKeyMixin（page / size / publishStatus / title / classificationId）合并写回 Vuex 页面状态缓存。（`src/common/pageStateMixin.js#L22-L39`, `src/views/onlineTraining/exam/exam.vue#L324`）
- **[api_mutation]** `/admin/examination/updatePublishStatus`：上线/下线为写操作：以 publishStatus=!item.showType 更新考试发布状态，成功后刷新列表。（`src/views/onlineTraining/exam/exam.vue#L364-L373`）
- **[route_navigation]** `history:$router.go(-1)`：「返回」按钮（hasRace 模式）经 returnBack 先关闭当前页签再回退历史；正常模式下改用各业务按钮跳转 /training/examUpdate、/training/examSignList、/training/examResults、/training/examClassification、/training/exerciseRecord。（`src/common/mixin.js#L422-L426`, `src/views/onlineTraining/exam/exam.vue#L562-L587`）

- **边界/异常**：点击「上线」时该考试 endTime 非空且早于或等于当前时间 → 不调用 updatePublishStatus，直接 return this.$confirm(`考试【${item.title}】已于${item.endTime}过期，请修改考试结束时间再上线！`)。（`src/views/onlineTraining/exam/exam.vue#L358-L362`）
- **边界/异常**：列表接口返回 errno !== 0 → getList 的 then 中直接 $message.warning(res.errmsg) 并 return，未执行 this.tableLoading = false，表格 loading 遮罩会保留到下一次成功请求为止。（`src/views/onlineTraining/exam/exam.vue#L482-L492`）
- **边界/异常**：hasRace 为真（examType===2）但 examTypeId 为空（$route.query.id 缺失） → getList 内直接 return，不发起任何列表请求，列表保持上一状态。（`src/views/onlineTraining/exam/exam.vue#L476-L481`）
- **边界/异常**：考试复制弹窗点击「确定」时新考试名称为空（清空输入框可达），或 copyParams.examinationId 为空（防御性兜底，正常 UI 下弹窗只能由 examinationCopyClick 打开并写入 row.id，该分支不可达） → 分别提示「请重新点击复制！」与「考试名称不能为空！」并 return，不调用 copyExamination；按钮加载态仅在实际发包期间置为 true 并在 finally 复位（finally 无 catch，请求 reject 时仍产生未捕获 rejection）。（`src/views/onlineTraining/exam/exam.vue#L598-L638`）
- **边界/异常**：「题目数量」弹窗路径（questionSet / examSave） → 模板中无任何 @click 绑定 questionSet，questionSetVis 恒为 false 且弹窗不可达，属未绑定死代码；其内部两条接口 getExaminationSetting、updateExaminationSetting 因此在本页无入口。（`src/views/onlineTraining/exam/exam.vue#L149-L185`, `src/views/onlineTraining/exam/exam.vue#L392-L408`）
- **边界/异常**：知识竞赛分支（examType===2）相关逻辑 → 本路由的路由记录未透传 examType（prop 默认 1），hasRace 恒为 false，因此 $route.query.id 读取、「返回」按钮、deleteRaceExamination 与 /activitySet/raceExamEdit 跳转在当前路由下不可达，属仅由父子组件复用才生效的分支。（`src/views/onlineTraining/exam/exam.vue#L230-L236`, `src/views/onlineTraining/exam/exam.vue#L308-L310`, `src/views/onlineTraining/exam/exam.vue#L327-L337`, `src/router/index.js#L3047-L3054`）
- **边界/异常**：exportExerciseRecords 在文件中被重复定义 → 同名方法在 L351-L356 与 L706-L714 各定义一次，后者覆盖前者，二者实现一致（都 push /training/exerciseRecord 并传 examinationId、questionName），不产生行为差异。（`src/views/onlineTraining/exam/exam.vue#L351-L356`, `src/views/onlineTraining/exam/exam.vue#L706-L714`）
- **边界/异常**：生成报名码后该行已不在当前页（如异步返回时已翻页或筛选） → getSignUpCode 用 list.findIndex(item => item.id === row.id) 定位，找不到时 foundIndex === -1 直接跳过，不回写 UI，row 上的 signUpCode 只在局部对象生效。（`src/views/onlineTraining/exam/exam.vue#L646-L650`）
- **边界/异常**：报名码获取或二维码生成失败 → getSignUpCode 在 !row.id 时直接 return；previewSignUpCode 在 !row.signUpCode 时直接 return；createQrCodeImage 抛错时提示「二维码生成失败，请检查图片访问权限后重试」，且按 signUpCodePreviewRequestId 丢弃过期回调。（`src/views/onlineTraining/exam/exam.vue#L642-L645`, `src/views/onlineTraining/exam/exam.vue#L653-L666`）
- **边界/异常**：接口请求在 HTTP 层失败（网络异常/超时/401 等 reject）或用户取消二次确认 → 全局 axios 响应拦截器先提示（网络类错误弹「后台不能连接，请检查网络或联系协会易系统管理员」，401/556 走登录过期处理）后 reject；本页接口调用点均无 .catch（getList、setOnline、sDelete、getSignUpCode、clickShorLink、examSave、questionSet；confirmCopyExamination 只有 .finally 没有 .catch），因此 await/.then 之后的提示与刷新不执行并产生未捕获的 Promise rejection：getList 的 tableLoading 停在 true；setOnline/sDelete 取消 $confirm 或请求 reject 均不会被捕获；confirmCopyExamination 仅由 finally 复位 btnLoading。（`src/views/onlineTraining/exam/exam.vue#L358-L374`, `src/views/onlineTraining/exam/exam.vue#L482-L492`, `src/views/onlineTraining/exam/exam.vue#L512-L529`, `src/views/onlineTraining/exam/exam.vue#L597-L638`, `src/views/onlineTraining/exam/exam.vue#L640-L651`, `src/views/onlineTraining/exam/exam.vue#L683-L702`, `src/plugins/axios.js#L177-L196`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：共享组件 xhy-image-preview-viewer 的预览层与下载按钮内部实现（图片加载、下载文件名处理）未展开在入口切片内；本页只绑定 url-list、on-close 与 data-download-file-name；后者并非该组件声明的 prop，而是经 v-bind="$attrs" 透传到内部 el-image-viewer 根元素，由全局图片下载 mixin 读取该属性注入「下载」按钮并按该文件名保存。（`src/views/onlineTraining/exam/exam.vue#L125-L130`, `src/components/xhyImagePreviewViewer/xhyImagePreviewViewer.vue#L1-L11`, `src/components/xhyImagePreviewViewer/xhyImagePreviewViewer.vue#L30-L61`, `src/plugins/imageDownloadMixin.js#L148-L162`）
- **[runtime_dependent]**（`refId=None`）：报名二维码由前端 createQrCodeImage 合成，能否成功取决于 signUpCode 指向的图片是否可被跨域读取（失败分支提示检查图片访问权限），属运行时依赖，无接口契约可核。（`src/views/onlineTraining/exam/exam.vue#L653-L666`）
