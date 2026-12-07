# `/training/studentDetail` — 在线培训 > 学员详情

- **`pageId`**：`training__studentDetail` · **菜单域**：`training` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/onlineTraining/student/studentDetail.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3159-L3167`

## 一、页面概览

「学员详情」页（/training/studentDetail）路由名 studentDetail，属于「在线培训 -> 学员详情」，是从学员管理列表「查看详情」进入的单学员 360 视图，只带 userId 一个 query。页面分「培训记录 / 考试记录 / 学时详情」三个 Tab：首屏按 created 中同步顺序并发拉取学员资料、培训报名记录、考试报名记录三条接口，其余数据（课时进度、订单摘要、考试成绩、学时明细）由点击或挂载共享组件时再取。左侧菜单显隐由后端 res.path 重算，但登录后仍可直接 URL 直达，无 adminPerm 级别限制；所有接口均受 Bearer Token 鉴权。跨页方向为「返回」按钮关闭标签并回退到来源页（通常 /training/studentList）。

## 二、四层权限与入口约束

- **访问入口**：由左侧导航「在线培训 -> 学员详情」的对应路由进入（该路由在菜单中被后端路径重算后决定显隐），实际入口是「在线培训 -> 学员管理」列表行内的「查看详情」按钮：goStudentDetail 执行 this.$router.push({path: '/training/studentDetail', query: {userId: row.userId}})；已登录管理员也可直接以 URL 打开。
- **URL 参数**：userId=学员用户 ID（created 中读取 this.$route.query.userId；XhyUtils.isIdEmpty 判定为空时提示「缺少学员信息」并中止首屏请求）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/training/studentDetail`） · 静态隐藏：`True`
- 静态路由表声明了 meta.hidden: true（meta 仅有 title「学员详情」，未配置 meta.adminPerm）
- 运行时由 permission.js 第 42–44 行按后端返回的 res.path 重算 child.meta.hidden：本路由无 meta.adminPerm，因此 hidden = !checkPathExistence(role, '/training', '/training/studentDetail')——后端菜单返回该路径时左侧菜单显示，未返回时隐藏；该计算只影响左侧导航展示，不影响路由注册

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 白名单内：permission.js 第 158 行只让白名单路径直接 next() 放行，本路由须携带 shId / adminId / Authorization，否则第 160–168 行重定向至 /login
- 登录后 loadChamberRoutes 把动态路由全量 addRoutes 注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截（本路由无 adminPerm、physicalRoutePruningGates 为空），后端菜单路径只影响左侧导航显隐，不做 URL 直达拦截

### 2.3 页内控件门控（`uiElementGuards`）
- 页头「返回」按钮无 v-if，始终渲染（el-button plain type=primary @click="returnBack"）
- 培训记录 / 考试记录的「报名订单」列：仅当 row.feeName && hasOrder(row) 时渲染为可点击 el-button，否则渲染为纯文本 span
- 「考试结果」整列受 v-if="$perm('training.examResult')" 控制，无该按钮权限时整列不渲染（源码注释说明成绩属保密数据，避免绕过列表入口查看）
- 头像：student.ownAvatar 非空渲染 el-image（含预览列表），否则仅在 profileLoaded 为 true 时渲染默认 el-avatar 图标
- 页头累计学时徽标与「学时详情」Tab 内的 class-hour-detail 均受 v-if="profileLoaded" 控制，学员资料未返回前不展示
- 培训记录 Tab 内 course-progress 与 xhy-table 互斥：v-if="showCourseProgress" 显示课时进度组件，v-else 显示培训记录表
- 考试结果弹窗内 custom-table-column 仅在 v-if="visible && !XhyUtils.isIdEmpty(subjectId)" 时渲染

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：7 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 7 处前端调用点全部命中后端契约（共 7 条路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 中从 this.$route.query.userId 读取学员用户 ID 写入 this.student.userId；随后用 XhyUtils.isIdEmpty(this.student.userId) 判定，为空则 this.$message.warning('缺少学员信息') 后直接 return，不发起任何首屏请求。；结果：确定要展示的学员 ID；ID 缺失时页面停留在空骨架（页头无姓名/头像，三个 Tab 数据均为初始值）。 （证据：`src/views/onlineTraining/student/studentDetail.vue#L180-L186`）
2. **[created]** 条件：仅在 this.student.userId 非空（校验未被提前 return 中断）时发起 → 调用 this.requestStudentProfile()，以 shId=this.$getShId()、userId 请求 GET /admin/training/student/profile；请求前置 profileLoading=true，成功后整体替换 this.student（username / ownAvatar / mobile / companyName / companyJob / classHours），并置 profileLoaded=true。created 中未 await 本方法，与后两个请求按源码顺序同步发起、无 await 阻塞、异步并发完成。（覆盖 `callId`: training__studentDetail__c002__trainingStudentProfile）；结果：页头渲染头像、姓名、「手机号 | 单位 · 职务」组合文案（computed studentMeta）与累计学时徽标；profileLoaded 变为 true 后挂载「学时详情」Tab 的 class-hour-detail。 （证据：`src/views/onlineTraining/student/studentDetail.vue#L187`, `src/views/onlineTraining/student/studentDetail.vue#L198-L221`）
3. **[created]** 条件：仅在 this.student.userId 非空时发起（紧接上一请求同步发起，无 await） → 调用 this.requestTrainingRecords()，以 shId、userId 请求 GET /admin/training/student/trainingRecords，并把返回值规范化为 Array.isArray(data) ? data : (data?.list || []) 赋给 this.trainingRecords。（覆盖 `callId`: training__studentDetail__c003__trainingStudentTrainingRecords）；结果：「培训记录」Tab（默认 activeTab='training'）的 xhy-table 渲染课程名称 / 报名时间 / 报名订单 / 学习进度四列。 （证据：`src/views/onlineTraining/student/studentDetail.vue#L188`, `src/views/onlineTraining/student/studentDetail.vue#L233-L247`）
4. **[created]** 条件：仅在 this.student.userId 非空时发起（第三、第四个请求同样无 await） → 调用 this.requestExamRecords()，以 shId、userId 请求 GET /admin/training/student/examRecords，返回值按 Array.isArray(data) ? data : (data?.list || []) 赋给 this.examRecords。（覆盖 `callId`: training__studentDetail__c004__trainingStudentExamRecords）；结果：「考试记录」Tab 的 xhy-table 渲染考试名称 / 来源 / 报名时间 / 报名订单，并在有 training.examResult 权限时多出「考试结果」列。 （证据：`src/views/onlineTraining/student/studentDetail.vue#L189`, `src/views/onlineTraining/student/studentDetail.vue#L248-L262`）

## 四、用户核心交互流

### 打开培训记录的报名订单详情抽屉（`flow_open_order_training`）
- **触发入口**：`{{ row.feeName }}（培训记录 Tab「报名订单」列）` / `@click="openOrder(row, row.courseTitle)"`（`src/views/onlineTraining/student/studentDetail.vue#L56-L66`）
- **前置条件**：row.feeName && hasOrder(row) 成立（即 row.feeName 非空且 row.requestId 非空），否则该单元格退化为纯文本 span，没有点击入口；当前 activeTab 为 training 且 showCourseProgress 为 false（培训记录表已渲染）
  1. 条件：仅在 row.requestId 非空（XhyUtils.isIdEmpty(requestId) 为 false）时 → 以 shId、requestId 调用 requestOrder 拉取报名订单摘要；res.errno !== 0 时 this.$message.warning(res.errmsg) 并直接 return，不打开抽屉。（`callId`: training__studentDetail__c005__requestOrder） → 结果：取得 data.totalFee / refundFee / orderFee / payType / groupDiscountOrder / payId，作为订单抽屉的入参。 （`src/views/onlineTraining/student/studentDetail.vue#L277-L287`, `src/views/onlineTraining/student/studentDetail.vue#L281-L284`）
  2. 条件：无条件（requestOrder 返回 errno === 0 之后） → 先执行 this.$refs.orderDetail.modifyDetailApi(requestUserDetail) 把人员详情接口注入抽屉（抽屉默认按报名请求 id 定位，需替换为人员详情接口），再 await this.$refs.orderDetail.openDrawer({id: requestId, title, totalFee, refundFee, orderFee, orderType: 3, payType, groupDiscountOrder, payId})。 → 结果：右侧弹出报名订单详情抽屉，展示订单金额、退款金额、支付方式与订单级支付凭证（payId 用于定位支付单）；抽屉内的退款、支付通知、代收与改价能力由其内部 4 个接口承担（signUpPartRefund / getPayNotifyDetail / payByAdmin / modifyTotalFee）。 （`src/views/onlineTraining/student/studentDetail.vue#L121`, `src/views/onlineTraining/student/studentDetail.vue#L288-L300`）

### 打开考试记录的报名订单详情抽屉（`flow_open_order_exam`）
- **触发入口**：`{{ row.feeName }}（考试记录 Tab「报名订单」列）` / `@click="openOrder(row, row.examinationTitle)"`（`src/views/onlineTraining/student/studentDetail.vue#L87-L97`）
- **前置条件**：row.feeName && hasOrder(row) 成立，否则渲染纯文本 span；activeTab 已切到 exam
  1. 条件：仅在 row.requestId 非空时 → 复用同一个 openOrder(row, title) 方法，只是把标题换成 row.examinationTitle：同样先 GET /admin/signUp/requestOrder 取摘要，再 modifyDetailApi(requestUserDetail) + openDrawer 打开抽屉（与培训记录入口是同一调用点，callId training__studentDetail__c005__requestOrder 已在 flow_open_order_training 中覆盖，故此处不重复列）。 → 结果：抽屉标题显示考试名称，其余金额与支付信息展示逻辑与培训记录入口完全一致（共用一份组件，不重复实现）。 （`src/views/onlineTraining/student/studentDetail.vue#L89-L94`, `src/views/onlineTraining/student/studentDetail.vue#L277-L300`）

### 查看某门课程的课时学习进度（`flow_open_course_progress`）
- **触发入口**：`{{ formatProgress(row.progress) }}（培训记录 Tab「学习进度」列）` / `@click="openCourseProgress(row)"`（`src/views/onlineTraining/student/studentDetail.vue#L67-L73`）
- **前置条件**：row.courseId 非空（XhyUtils.isIdEmpty(row.courseId) 为 false），否则 openCourseProgress 直接 return，界面无任何反应；activeTab 为 training 且 showCourseProgress 为 false
  1. 条件：仅在 row.courseId 非空时 → openCourseProgress(row)：把整行浅拷贝到 this.progressCourse（作为课程标题与票种兜底），并置 this.showCourseProgress = true。 → 结果：模板 v-if="showCourseProgress" 成立，培训记录 xhy-table 被 v-else 让位，挂载 course-progress 组件（传入 user-id / course-id / fallback-* 与 show-back）。 （`src/views/onlineTraining/student/studentDetail.vue#L34-L43`, `src/views/onlineTraining/student/studentDetail.vue#L268-L272`）
  2. 条件：无条件（course-progress 的 created 钩子；仅当 userId 与 courseId 均非空才真正发包） → course-progress 的 created 调用 requestCourseProgress()，以 shId、userId、courseId 请求 GET /admin/training/student/courseProgress，并把结果规范化为 {...data, lessonList: data?.lessonList || data?.lessons || data?.list || []}；组件 watch 的 userId / courseId 变化时也会重新触发同一方法。（`callId`: training__studentDetail__c001__trainingStudentCourseProgress） → 结果：面板展示课程名、报名时间、总进度条（normalizeProgress 收敛到 0–100）与课时列表；单课时按 normalizeProgress 输出「已完成 100%」/「未开始 0%」/「学习中 N%」三态文字，票种按钮按 feeName && hasOrder 决定是否可点。 （`src/views/onlineTraining/student/courseProgress.vue#L124-L152`, `src/views/onlineTraining/student/courseProgress.vue#L158-L169`）

### 从课时进度切回培训记录 / 在进度面板内打开订单（`flow_back_to_training_records`）
- **触发入口**：`返回培训记录` / `@click="$emit('back')"`（`src/views/onlineTraining/student/courseProgress.vue#L10-L11`）
- **前置条件**：course-progress 以 show-back 属性挂载（学员详情内使用），showBack 为 true 时按钮才渲染；弹框场景不渲染该按钮
  1. 条件：仅在 showBack 为 true（按钮可见）时 → 子组件 $emit('back')，父组件把 showCourseProgress 置回 false，course-progress 被销毁、培训记录 xhy-table 重新挂载。 → 结果：回到培训记录列表视图，课时进度数据随组件销毁丢弃（再次点击「学习进度」会重新拉取）。 （`src/views/onlineTraining/student/studentDetail.vue#L41-L43`, `src/views/onlineTraining/student/courseProgress.vue#L11`）
  2. 条件：仅在 feeName && hasOrder 成立（computed requestId 非空）时 → 进度面板内点击票种按钮触发 handleOpenOrder() → this.$emit('open-order', {requestId: this.requestId, title: this.courseName})；父组件 handleProgressOrder 转调 this.openOrder({requestId}, title)，复用本页同一套订单抽屉。 → 结果：打开的仍是 order-detail 抽屉（订单摘要请求复用同一调用点 training__studentDetail__c005__requestOrder），订单弹窗只为进度面板保留一份实现。 （`src/views/onlineTraining/student/studentDetail.vue#L273-L276`, `src/views/onlineTraining/student/courseProgress.vue#L7-L9`, `src/views/onlineTraining/student/courseProgress.vue#L170-L174`）

### 查看学员的考试成绩（`flow_view_exam_results`）
- **触发入口**：`查看` / `@click="openExamResults(row)"`（`src/views/onlineTraining/student/studentDetail.vue#L99-L103`）
- **前置条件**：当前管理员拥有按钮权限 training.examResult（v-if="$perm('training.examResult')"），否则「考试结果」列整体不渲染；row.examinationId 非空
  1. 条件：仅在 row.examinationId 非空时（否则提示「考试信息不完整」并 return） → openExamResults(row) 调 this.$refs.examResultDialog.open(row, this.student.userId)：弹窗按 XhyUtils.isIdEmpty(row.courseId) 把 resultType 设为 'training' 或 'exam'，重置 page=1、examType=1、resultList=[]、tableColumn=[]，置 visible=true 后立即 requestResultList()。 → 结果：弹出宽度 1100px、close-on-click-modal=false 的只读考试结果弹窗（append-to-body）。 （`src/views/onlineTraining/student/studentDetail.vue#L306-L311`, `src/views/onlineTraining/student/studentExamResultDialog.vue#L137-L149`）
  2. 条件：仅在 userId 与 subjectId 均非空时（subjectId 在 training 类型取 courseId，否则取 examinationId） → 按 resultType 选择 trainingStudentCourseExamResults 或 trainingStudentStandaloneExamResults 发请求（这两个接口不在本页契约 apiCalls 内），以 data.showSignColumn / data.list / data.total 渲染；列头由 custom-table-column 下发，非业务列交由 field-table-column 渲染。（`callId`: training__studentDetail__c006__trainingStudentCourseExamResults, training__studentDetail__c007__trainingStudentStandaloneExamResults） → 结果：结果表格与分页按页渲染；切换「正式考试 / 模拟考试」或翻页会带 examType / page 重新请求，excludedColumnProps 据 examType === 1 && showSignColumn 决定是否踢掉 signPic 列。 （`src/views/onlineTraining/student/studentExamResultDialog.vue#L164-L197`, `src/views/onlineTraining/student/studentExamResultDialog.vue#L124-L131`）

### 查看「学时详情」Tab 并同步页头累计学时（学时组件在学员资料返回后即已挂载）（`flow_switch_class_hour_tab`）
- **触发入口**：`Tab「学时详情」` / `el-tabs v-model="activeTab" + el-tab-pane name="classHour"`（`src/views/onlineTraining/student/studentDetail.vue#L108-L118`）
- **前置条件**：profileLoaded 为 true（页头学员资料已返回），否则 v-if="profileLoaded" 不成立，class-hour-detail 不挂载、Tab 内容为空；el-tab-pane 未设置 lazy（Element UI 默认非懒加载），三个 Tab 的面板内容在首渲染时就已渲染、仅用 v-show 控制显隐
  1. 条件：仅在 profileLoaded 为 true 时（profileLoaded 置真即触发挂载；activeTab 是否已切到 classHour 只影响可见性，不是挂载门槛） → class-hour-detail（embedded 模式，传入 student-user-id / student-name / total-class-hours）在 profileLoaded 置真后的下一次渲染即挂载，其 created 中调用 getDetailList → getMemberClassHourDetail(shId / page / limit / keyword / year / userId) 拉取该学员学时分页明细；切换到「学时详情」Tab 只是把已挂载的组件由隐藏变为可见，不会重新挂载或重复请求。学时新增 / 修改 / 单条删除 / 批量删除与明细查询全部由该组件内部接口完成（getMemberClassHourDetail / addClassHour / updateClassHour / deleteClassHour）。 → 结果：展示该学员的学时分页明细（组件内部 4 个 member 接口、5 个调用点：deleteClassHour 在单条删除与批量删除两处调用）。 （`src/views/onlineTraining/student/studentDetail.vue#L110-L117`）
  2. 条件：无条件（子组件抛出 class-hour-change 事件时） → 监听 @class-hour-change 调用 handleClassHourChange(delta)，把 this.student.classHours 加上 delta 并用 Math.max(0, Number(...toFixed(2))) 收敛后回写。 → 结果：页头「累计学时」随明细增删即时变化，避免年度明细合计覆盖全年度累计口径。 （`src/views/onlineTraining/student/studentDetail.vue#L116`, `src/views/onlineTraining/student/studentDetail.vue#L312-L315`）

### 返回上一页并关闭当前标签（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/onlineTraining/student/studentDetail.vue#L28`）
- **前置条件**：无前置条件（按钮无 v-if / :disabled，始终可点）
  1. 条件：无条件 → returnBack()：先 this.$closeTagView() 从标签导航中移除当前页标签（commit SET_NEED_REFRESH 为 true 并 dispatch delVisitedViews），再 this.$router.go(-1) 回退到上一页。 → 结果：当前标签被关闭并返回上一页（通常回到 /training/studentList 学员管理列表）。 （`src/views/onlineTraining/student/studentDetail.vue#L316-L319`, `src/common/index.js#L250-L260`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `training__studentDetail__c001__trainingStudentCourseProgress` | requestCourseProgress | `GET /admin/training/student/courseProgress` | `492b276c45b22d1f10f70dce319f1fc485be0fe10395a43a6d5deaf0cc892355` | if (XhyUtils.isIdEmpty(this.userId) \|\| XhyUtils.isIdEmpty(this.courseId)) return | `src/views/onlineTraining/student/courseProgress.vue#L137-L141` |
| `training__studentDetail__c002__trainingStudentProfile` | requestStudentProfile | `GET /admin/training/student/profile` | `41928d52a65c24009a5cb5f4169ed072ad3bc28f9bd22edc99e93822e293cce4` | - | `src/views/onlineTraining/student/studentDetail.vue#L201-L204` |
| `training__studentDetail__c003__trainingStudentTrainingRecords` | requestTrainingRecords | `GET /admin/training/student/trainingRecords` | `dfd3e16f12778e69791b7c470d505e5bf5e28abe5b8661553995ad5524c35152` | - | `src/views/onlineTraining/student/studentDetail.vue#L236-L239` |
| `training__studentDetail__c004__trainingStudentExamRecords` | requestExamRecords | `GET /admin/training/student/examRecords` | `04870274ff8d19c0b9fd7ca289d7023628d58d9cfedbd61e2bf29835b8683a4b` | - | `src/views/onlineTraining/student/studentDetail.vue#L251-L254` |
| `training__studentDetail__c005__requestOrder` | {{ row.feeName }} | `GET /admin/signUp/requestOrder` | `c57fbcf30481270378106d7f1b0b54291e0b38fee4e2f94961ec4184586a8818` | if (XhyUtils.isIdEmpty(requestId)) return | `src/views/onlineTraining/student/studentDetail.vue#L281-L284` |
| `training__studentDetail__c006__trainingStudentCourseExamResults` | requestResultList | `GET /admin/training/examinationResultList` | `00a5a9f06c7a79db1d9a20306c5ee6f4ef9de31d5ffd086ec5bf2828e7c09253` | if (this.resultType === 'training') ; if (XhyUtils.isIdEmpty(this.userId) \|\| XhyUtils.isIdEmpty(this.subjectId)) { this.resultList = [] this | `src/views/onlineTraining/student/studentExamResultDialog.vue#L187` |
| `training__studentDetail__c007__trainingStudentStandaloneExamResults` | requestResultList | `GET /admin/examination/examinationResultList` | `ef2ac7141b96807b283285d44dbb0663bd8587240e8d7423b6721203378f6d49` | else of if (this.resultType === 'training') ; if (XhyUtils.isIdEmpty(this.userId) \|\| XhyUtils.isIdEmpty(this.subjectId)) { this.resultList = [] this | `src/views/onlineTraining/student/studentExamResultDialog.vue#L187` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `training__studentDetail__c005__requestOrder` | `data.totalFee` | `totalFee` | 是 | - | `src/views/onlineTraining/student/studentDetail.vue#L292` |
| `training__studentDetail__c005__requestOrder` | `data.refundFee` | `refundFee` | 是 | - | `src/views/onlineTraining/student/studentDetail.vue#L293` |
| `training__studentDetail__c005__requestOrder` | `data.orderFee` | `orderFee` | 是 | - | `src/views/onlineTraining/student/studentDetail.vue#L294` |
| `training__studentDetail__c005__requestOrder` | `data.payType` | `payType` | 是 | - | `src/views/onlineTraining/student/studentDetail.vue#L296` |
| `training__studentDetail__c005__requestOrder` | `data.groupDiscountOrder` | `groupDiscountOrder` | 是 | - | `src/views/onlineTraining/student/studentDetail.vue#L297` |
| `training__studentDetail__c005__requestOrder` | `data.payId` | `payId` | 是 | - | `src/views/onlineTraining/student/studentDetail.vue#L299` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
  - `comp__views__member__memberList__classHour__classHourDetail`（`src/views/member/memberList/classHour/classHourDetail.vue`，确定性：`conditional`）
  - `comp__components__xhyDrawer__orderDetail`（`src/components/xhyDrawer/orderDetail.vue`，确定性：`conditional`）
  - `comp__components__table__CustomTableColumn`（`src/components/table/CustomTableColumn.vue`，确定性：`conditional`）
  - `comp__components__xhyTable__fieldTableColumn`（`src/components/xhyTable/fieldTableColumn.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/onlineTraining/student/studentDetail.vue#L318`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyTable__xhyTable`：培训记录、考试记录、课时进度面板三处表格外壳都渲染 xhy-table（仅表壳与空态样式 xhy-show-empty，组件自身无接口），列由插槽 #column 内的 el-table-column 提供。（`src/views/onlineTraining/student/studentDetail.vue#L45-L75`, `src/views/onlineTraining/student/courseProgress.vue#L21-L38`）
- **[shared_component_open]** `comp__views__member__memberList__classHour__classHourDetail`：「学时详情」Tab 在 profileLoaded 为 true 后即挂载学时明细组件（embedded；Tab 内容非懒加载，未切到该 Tab 也已挂载），学时的新增 / 修改 / 删除 / 查询由组件内部的 4 个接口完成（getMemberClassHourDetail / addClassHour / updateClassHour / deleteClassHour，其中 deleteClassHour 在单条删除与批量删除两处调用，共 5 个调用点），本页只负责传参与接收 class-hour-change。（`src/views/onlineTraining/student/studentDetail.vue#L110-L117`）
- **[shared_component_open]** `comp__components__xhyDrawer__orderDetail`：报名订单详情抽屉，通过 modifyDetailApi(requestUserDetail) 替换数据源后 openDrawer；订单抽屉内退款 / 支付通知 / 代收款 / 改价共 4 个接口由其内部承担。（`src/views/onlineTraining/student/studentDetail.vue#L121`, `src/views/onlineTraining/student/studentDetail.vue#L288-L300`）
- **[shared_component_open]** `comp__components__table__CustomTableColumn`：考试结果弹窗顶部挂载列配置组件（list-type=15、sub-type 随 resultType 取 2/3、subject-id），维护列显隐并回调 updateTableColumns；列配置保存接口 updateListColumns 由该组件内部发起。（`src/views/onlineTraining/student/studentExamResultDialog.vue#L13-L20`）
- **[shared_component_open]** `comp__components__xhyTable__fieldTableColumn`：考试结果表格中不属于 EXAM_RESULT_BIZ_COLUMN_PROPS（createTime / examinationType / paperTitle / score / timeUsed / pass / expired / jobName / signPic）的列，统一由 field-table-column 按表单答案渲染。（`src/views/onlineTraining/student/studentExamResultDialog.vue#L48-L53`, `src/views/onlineTraining/student/studentExamResultDialog.vue#L85-L95`）
- **[vuex_write]** `Vuex:tagsView.visitedViews + SET_NEED_REFRESH`：「返回」按钮调用的 $closeTagView() 会 commit SET_NEED_REFRESH=true 并 dispatch delVisitedViews 删掉当前标签，是点击返回时的隐式状态变更。（`src/common/index.js#L250-L260`）

- **边界/异常**：$route.query.userId 为空（XhyUtils.isIdEmpty(this.student.userId) 为 true） → created 中提示「缺少学员信息」后直接 return，profile / trainingRecords / examRecords 三个首屏请求全部不发起，页面停留在空骨架。（`src/views/onlineTraining/student/studentDetail.vue#L181-L185`）
- **边界/异常**：requestOrder 返回 res.errno !== 0 → this.$message.warning(res.errmsg) 后直接 return，订单抽屉不打开，也不注入 modifyDetailApi。（`src/views/onlineTraining/student/studentDetail.vue#L285`）
- **边界/异常**：报名订单单元格的 row.requestId 为空（hasOrder(row) 为 false） → 该列渲染纯文本 span、没有点击入口；即便强行调用 openOrder，也会因 XhyUtils.isIdEmpty(requestId) 直接 return 且没有任何提示。（`src/views/onlineTraining/student/studentDetail.vue#L58-L64`, `src/views/onlineTraining/student/studentDetail.vue#L278-L279`）
- **边界/异常**：当前管理员无按钮权限 training.examResult → $perm('training.examResult') 取 store.state.chamberInfo.buttonPermission 判断为 false，「考试结果」整列不渲染，无法从学员详情侧查看成绩。（`src/views/onlineTraining/student/studentDetail.vue#L98-L103`, `src/common/vueUtils.js#L86-L89`）
- **边界/异常**：点「查看」时 row.examinationId 为空 → 提示「考试信息不完整」并 return，考试结果弹窗不打开。（`src/views/onlineTraining/student/studentDetail.vue#L306-L309`）
- **边界/异常**：首屏三个请求抛错且 error.errno 是数字（后端业务错误：api 层 http.resFn 已先 ELEMENT.Message warning 弹出 res.errmsg，再以完整响应体 reject） → 各方法只在 errno 非数字（网络层/HTTP 异常）时才本地 this.$message.error('加载…失败')，errno 为数字时仅 console.error 记录，避免与 resFn 已弹出的 warning 重复；loading 一律在 finally 中复位。（`src/views/onlineTraining/student/studentDetail.vue#L215-L220`, `src/views/onlineTraining/student/studentDetail.vue#L241-L246`, `src/views/onlineTraining/student/studentDetail.vue#L256-L261`）
- **边界/异常**：course-progress 收到的 userId 或 courseId 为空 → requestCourseProgress 在发包前直接 return，不发请求也不开启 loading，面板保留空课时表。（`src/views/onlineTraining/student/courseProgress.vue#L133-L135`）
- **边界/异常**：考试结果弹窗的 userId 或 subjectId 为空 → requestResultList 先置 showSignColumn=false，再把 resultList 置空、total 置 0 后 return，弹窗内表格为空。（`src/views/onlineTraining/student/studentExamResultDialog.vue#L164-L170`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：class-hour-detail（学时明细 4 个 member 接口、5 个调用点，其中 deleteClassHour 单条删除与批量删除各一处）与 order-detail 抽屉（signUpPartRefund / getPayNotifyDetail / payByAdmin / modifyTotalFee 4 个接口）的内部交互未在本页切片展开，本页只负责条件挂载与调用 ref 方法，其内部再发起的请求不计入本页 callId。（`src/views/onlineTraining/student/studentDetail.vue#L110-L121`）
- **[runtime_dependent]**（`refId=None`）：考试结果弹窗的实际请求随打开行的 resultType 在 trainingStudentCourseExamResults 与 trainingStudentStandaloneExamResults 之间切换；列结构由 custom-table-column 与后端下发的列配置共同决定，属运行时决定。（`src/views/onlineTraining/student/studentExamResultDialog.vue#L184-L190`, `src/views/onlineTraining/student/studentExamResultDialog.vue#L128-L131`）
