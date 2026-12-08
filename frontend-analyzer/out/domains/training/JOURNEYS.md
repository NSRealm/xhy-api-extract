# 跨页核心业务旅程：在线培训与考试（`training`）

> 域概览：本域挂载于布局路由 [training](../../pages/docs/training/training.md)（`/training`，共享布局组件 `comp__views__Home`），共包含 **21 个路由节点**与 **51 条跨页/返回边**，围绕「在线课程」「在线考试」「题库与试卷」「学员与学时」四大业务中枢展开。

## 域级跨页导航拓扑

```mermaid
flowchart LR
  T["在线课程 (/training/training)"]
  TU["编辑课程 (/training/trainingUpdate)"]
  TT["培训分类 (/training/trainingTag)"]
  TC["课程内容 (/training/classes)"]
  TCE["课程内容编辑 (/training/classesEdit)"]
  TSL["报名列表 (/training/trainingSignList)"]
  TEE["添加课程考试 (/training/trainingExamEdit)"]

  E["在线考试 (/training/exam)"]
  EU["编辑考试 (/training/examUpdate)"]
  EC["考试分类管理 (/training/examClassification)"]
  ESL["考试报名列表 (/training/examSignList)"]
  ER["考试结果 (/training/examResults)"]
  EXR["刷题记录 (/training/exerciseRecord)"]

  QB["考试题库 (/training/questionBank)"]
  ET["考试题目 (/training/examTopic)"]
  PL["试卷管理 (/training/paperList)"]
  PC["试卷内容 (/training/paperContent)"]

  SL["学员管理 (/training/studentList)"]
  SD["学员详情 (/training/studentDetail)"]

  CERT["证书模板 (/cert/certList)"]
  EXP["导出任务列表 (/dashboard/exportTaskList)"]
  SUS["报名配置 (/activitySet/signUpSet)"]
  SML["报名修改日志 (/activitySet/signUpModifyLogList)"]
  RACE["竞赛考试编辑 (/activitySet/raceExamEdit)"]
  MSG["消息发送 (/notice/msgSend)"]
  READ["阅读详情 (/new/specRead)"]

  T -->|"update"| TU
  T -->|"jumpToTag"| TT
  T -->|"goContent (id,tit)"| TC
  T -->|"goSignList (id,title,examinationId)"| TSL
  T -->|"goResults (courseId,type,title,examinationId)"| ER
  T -->|"goSetSign"| SUS
  T -->|"dialogShow"| MSG
  T -->|"handle_view"| READ

  TU -->|"addExam / goExam"| TEE
  TU -.->|"仅 isPackage 嵌入态: isPackageAfter (id,tit)"| TC
  TU -->|"goCert"| CERT
  TC -->|"update (id,type,isEduc,courseId)"| TCE
  TC -->|"handle_view"| READ

  TSL -->|"goResults (courseId,type,examinationId)"| ER
  TSL -->|"goSetSign"| SUS
  TSL -->|"goModifyLog (suId)"| SML
  TSL -->|"resourceSend"| MSG
  TSL -->|"exportUser"| EXP

  E -->|"popupDialog_add / modify / copy"| EU
  E -->|"popupDialog_add / modify (raceId)"| RACE
  E -->|"goClassification"| EC
  E -->|"goSignUp (id,title)"| ESL
  E -->|"goResults (examinationId)"| ER
  E -->|"exportExerciseRecords"| EXR
  EU -->|"goCert"| CERT

  ESL -->|"goSetSign"| SUS
  ESL -->|"goModifyLog (suId)"| SML
  ESL -->|"exportUser"| EXP
  ER -->|"exportExerciseRecords"| EXR
  ER -->|"batchExport"| EXP

  QB -->|"goTopic (id,questionName,fullCredit)"| ET
  QB -->|"goPaperList"| PL
  ET -->|"questionExport"| EXP
  PL -->|"goContent (id,title)"| PC

  SL -->|"goStudentDetail (userId)"| SD
  SL -->|"exportClassHours"| EXP
```

---

## 核心跨页业务旅程

### 旅程一：在线课程编排、配套考试与报名/考核闭环

- **路径链路**：
  1. **中枢入口**：[training__training](../../pages/docs/training/training__training.md)（`/training/training`）首屏并发拉取 `GET /admin/classification/tagTree`、`GET /admin/training/courseList`、`GET /admin/examination/list`、`GET /admin/cert/certList`，并依托 `comp__components__column__DraggedSvg` 与 `comp__components__util__sortOrder` 支持排序，以及 `POST /admin/training/course/copy`、`POST /admin/infoApp/homeSlide/add`、`GET /admin/training/getSignUpCode`、`GET /admin/sms/getShortLink`。
  2. **分类维护**：经 `jumpToTag` 进入 [training__trainingTag](../../pages/docs/training/training__trainingTag.md)（`/training/trainingTag`），该页为薄壳路由（0 直连 API），全量委托共享组件 `comp__components__tagComponents__Tag`（`:type="6"`）维护二级培训分类。
  3. **课程配置与关联挂接**：经 `update` 进入新增/编辑一体化表单 [training__trainingUpdate](../../pages/docs/training/training__trainingUpdate.md)（`/training/trainingUpdate`，编辑态带 `id`），串行拉取 `GET /admin/training/courseDetail` 后并发拉取 `GET /admin/signUp/signInfo`、`GET /admin/classification/tagTree`、`GET /admin/examination/list`、`GET /admin/cert/certList`、`GET /admin/chamber/version`，挂载 `comp__components__135Editor`、`comp__components__choosePic__index`、`comp__components__xhySignUp__signUpSet` 与 `comp__views__activity__activityList__sign__signUpSet`。
     - 挂接课程考试：经 `addExam` 或 `goExam`（传 `id`、`trainingSuId`）跳入 [training__trainingExamEdit](../../pages/docs/training/training__trainingExamEdit.md)（`/training/trainingExamEdit`），该纯壳页以 `<exam-update :exam-type="4">` 复用 `comp__views__onlineTraining__exam__examUpdate`。
     - 关联证书模板：经 `goCert` 跨域跳至 [cert__certList](../../pages/docs/cert/cert__certList.md)（`/cert/certList`）。
     - 保存后去向：直接访问 `/training/trainingUpdate`（普通课程，`isPackage=false`）时保存成功后会保存报名支付设置（`savePaySetting`）并调用 `returnBack()` 返回上一页；仅当继续教育页面（[column__continueEducationTrainingEdit](../../pages/docs/column/column__continueEducationTrainingEdit.md)）以 `<training-update isPackage>` 嵌入且用户在确认框选择「去设置」时，才经 `isPackageAfter`（传 `id`、`tit`）跳至 [training__classes](../../pages/docs/training/training__classes.md)。
  4. **课时内容编辑**：由 [training__training](../../pages/docs/training/training__training.md) 经 `goContent`（传 `id`、`tit`）进入 [training__classes](../../pages/docs/training/training__classes.md)（`/training/classes`），使用 `comp__components__xhyTable__xhyTable` 展示 `GET /admin/onlineClassroom/list`、`GET /admin/tencentMeeting/list`、`GET /admin/training/sections`、`GET /admin/training/courseDetail`，支持 `POST /admin/onlineClassroom/batchUpdateOnline`、`POST /admin/onlineClassroom/batchUpdateChoice`、`POST /admin/onlineClassroom/batchDelete`、`GET /admin/onlineClassroom/copy`；点击添加/编辑经 `update`（传 `id`、`type`、`isEduc`、`courseId`）进入 [training__classesEdit](../../pages/docs/training/training__classesEdit.md)（`/training/classesEdit`），按 `query.type` 切换视频/腾讯会议/公众号视频/文件四套表单，复用 `comp__components__135Editor`、`comp__components__contentDetail__videoSelect`，调用 `GET /admin/training/onlineClassroom/detail`、`GET /admin/tencentMeeting/detail`、`GET /admin/questionnaire/questionnaireList`、`GET /admin/CosInfo/getFileInfo` 及 `POST /admin/training/onlineClassroom/create`、`POST /admin/tencentMeeting/create`、`POST /admin/tencentMeeting/update`，完毕经 `returnBack`（`go(-1)`）回退。列表页与课程页亦可经 `handle_view`（传 `id`、`title`、`type`）跨域跳至 [new__specRead](../../pages/docs/new/new__specRead.md)（`/new/specRead`）。
  5. **报名、通知与成绩闭环**：由 [training__training](../../pages/docs/training/training__training.md) 经 `goSignList`（传 `id`、`title`、`examinationId`）进入 [training__trainingSignList](../../pages/docs/training/training__trainingSignList.md)（`/training/trainingSignList`），首屏拉取 `GET /admin/signUp/signInfo` 并配合 `GET /admin/training/student/courseProgress`、`GET /admin/signUp/requestOrder`、`POST /admin/training/batchCreateCert`、`POST /admin/training/exportUsers`、`POST /admin/signUp/deleteUser`、`POST /admin/signUp/batchDeleteUser`、`POST /admin/activity_user/updateCheckTime`，挂载 `comp__components__util__moreSearch`、`comp__components__xhySignUp__forSignUp`、`comp__components__xhyTable__xhyTable`、`comp__components__xhyTable__fieldTableColumn`、`comp__components__table__CustomTableColumn`、`comp__components__xhyForm__answerVis`。该页可继续跳至 [training__examResults](../../pages/docs/training/training__examResults.md)（`goResults`，传 `courseId`、`type`、`examinationId`；课程列表页亦可直接传 `courseId`、`type`、`title`、`examinationId` 进入）、[activitySet__signUpSet](../../pages/docs/activitySet/activitySet__signUpSet.md)（`goSetSign`，传 `id`、`title`、`type`）、[activitySet__signUpModifyLogList](../../pages/docs/activitySet/activitySet__signUpModifyLogList.md)（`goModifyLog`，传 `suId`）、[notice__msgSend](../../pages/docs/notice/notice__msgSend.md)（`resourceSend`，传 `msgType`、`courseId`、`id`；课程页经 `dialogShow` 传 `msgType`、`id`）以及 [constant__dashboard__exportTaskList](../../pages/docs/constant/constant__dashboard__exportTaskList.md)（`exportUser`）。
- **权限与守卫边界**：链路全部节点 `isWhiteList: false`、`adminPerm: null`；其中 `training__trainingUpdate`、`training__trainingTag`、`training__classes`、`training__classesEdit`、`training__trainingSignList`、`training__trainingExamEdit` 声明 `staticHidden: true`，该标记仅在 `permission.js` 结合后端 `res.path` 重算左侧菜单显隐，**不拦截已登录用户的 URL 直达**。

### 旅程二：在线考试发布、报名发证与阅卷/刷题导出链路

- **路径链路**：
  1. **中枢入口**：[training__exam](../../pages/docs/training/training__exam.md)（`/training/exam`）同时承接普通考试（`GET /admin/examination/list`）与 `examType=2` 知识竞赛轮次列表（`GET /admin/knowledgeRace/getRaceExamList`），拉取 `GET /admin/classification/getList`、`GET /admin/examination/getExaminationSetting`、`GET /admin/examination/getSignUpCode`、`GET /admin/sms/getShortLink`，并提供 `POST /admin/examination/copyExamination`、`POST /admin/examination/deleteExamination` 与共享预览组件 `comp__components__xhyImagePreviewViewer__xhyImagePreviewViewer`。
  2. **分类与考试编辑分流**：
     - 分类维护：经 `goClassification` 跳 [training__examClassification](../../pages/docs/training/training__examClassification.md)（`/training/examClassification`，薄壳挂载 `comp__components__tagComponents__Tag` `:type="18"`）。
     - 普通考试新增/编辑/复制：经 `popupDialog_add`、`popupDialog_modify`（传 `id`）或 `confirmCopyExamination`（传 `id`）进入 [training__examUpdate](../../pages/docs/training/training__examUpdate.md)（`/training/examUpdate`），加载 `GET /admin/examination/detail`、`GET /admin/signUp/signInfo`、`GET /admin/questionnaire/questionnaireList`、`GET /admin/examPaper/list`、`GET /admin/cert/certList`、`GET /admin/classification/getList`（并含 `POST /admin/continueEducation/createExamination`、`POST /admin/continueEducation/updateExamination` 复用分支），挂载 `comp__components__135Editor`、`comp__components__xhySignUp__signUpSet`、`comp__components__xhyPaySet__paySet`、`comp__components__xhySignUp__FeeSet` 与 `comp__views__onlineTraining__exam__examScoreSetting`；页内 `goCert` 可直跳 [cert__certList](../../pages/docs/cert/cert__certList.md)。
     - 知识竞赛轮次分支：经 `popupDialog_add`（传 `raceId`）或 `popupDialog_modify`（传 `raceId`、`id`）跨域跳至 [activitySet__raceExamEdit](../../pages/docs/activitySet/activitySet__raceExamEdit.md)（`/activitySet/raceExamEdit`）。
  3. **考试报名与发证**：经 `goSignUp`（传 `id`、`title`）进入 [training__examSignList](../../pages/docs/training/training__examSignList.md)（`/training/examSignList`），调用 `GET /admin/signUp/signInfo`、`POST /admin/examination/examinationUsers`、`POST /admin/examination/batchCreateCert`、`POST /admin/examination/exportUsers`、`POST /admin/signUp/deleteUser`，复用 `comp__components__util__moreSearch`、`comp__components__xhySignUp__forSignUp`、`comp__components__certComponents__addOrEditCert`、`comp__components__xhyForm__answerVis` 等组件，可外跳 [activitySet__signUpSet](../../pages/docs/activitySet/activitySet__signUpSet.md)（`goSetSign`，传 `id`、`title`、`type`、`setType`）、[activitySet__signUpModifyLogList](../../pages/docs/activitySet/activitySet__signUpModifyLogList.md)（`goModifyLog`，传 `suId`）与 [constant__dashboard__exportTaskList](../../pages/docs/constant/constant__dashboard__exportTaskList.md)（`exportUser`）。
  4. **成绩阅卷、刷题记录与异步导出**：经 `goResults`（传 `examinationId`）进入多模式成绩页 [training__examResults](../../pages/docs/training/training__examResults.md)（`/training/examResults`），按 `query.type` 切换 `GET /admin/examination/examinationResultList`、`GET /admin/continueEducation/getExamResultList` 等接口，支持 `GET /admin/examination/detail`、`GET /admin/examination/getUserAnswerList`、`GET /admin/examination/exportExamination`、`GET /admin/examination/exportResultDetail`、`GET /admin/examination/batchExportResultDetail`、`GET /admin/examination/deleteExamResultById`；勾选批量导出经 `batchExport` 跳 [constant__dashboard__exportTaskList](../../pages/docs/constant/constant__dashboard__exportTaskList.md)。此外，[training__exam](../../pages/docs/training/training__exam.md) 与 [training__examResults](../../pages/docs/training/training__examResults.md) 均可经 `exportExerciseRecords`（传 `examinationId`、`questionName`）进入 [training__exerciseRecord](../../pages/docs/training/training__exerciseRecord.md)（`/training/exerciseRecord`），拉取 `GET /admin/examination/exerciseRecords` 并调用 `GET /admin/examination/exportExerciseRecords` 以 `window_open` 下载，由 `returnParentPage`（`go(-1)`）返回。
- **权限与守卫边界**：本链路仅 `training__examClassification` 为 `staticHidden: true`，其余页面 `staticHidden: false`；全链路 `isWhiteList: false`、`adminPerm: null`，菜单显隐与 URL 直达解耦。

### 旅程三：题库建设、题目导入导出与试卷组卷只读预览链路

- **路径链路**：
  1. **题库中枢**：[training__questionBank](../../pages/docs/training/training__questionBank.md)（`/training/questionBank`）负责题库分页与分值配置，调用 `GET /admin/questionnaire/questionnaireList`、`GET /admin/questionnaire/scoreConfig`、`POST /admin/questionnaire/addQuestionnaire`、`POST /admin/questionnaire/updateQuestionnaire`、`POST /admin/questionnaire/updateScoreConfig`、`POST /admin/questionnaire/{*}/questionnaireDelete`。
  2. **题目明细维护与异步导出**：经 `goTopic`（传 `id`、`questionName`、`fullCredit`）进入 [training__examTopic](../../pages/docs/training/training__examTopic.md)（`/training/examTopic`），调用 `GET /admin/questionnaire/questionsList`、`GET /admin/questionnaire/questionDetail`、`GET /admin/questionnaire/scoreConfig`、`GET /admin/questionnaire/markProblem`、`POST /admin/questionnaire/addQuestionOption`、`POST /admin/questionnaire/batchAdd`、`POST /admin/questionnaire/batchDeleteQuestion`，挂载 `comp__components__xhyTable__xhyTable`、`comp__components__wEditor__wEditor`、`comp__components__questionPreview__index`、`comp__components__memberImport__memberImport`；导出题目经 `questionExport`（调用 `GET /admin/questionnaire/exportQuestions`）跳至 [constant__dashboard__exportTaskList](../../pages/docs/constant/constant__dashboard__exportTaskList.md)，返回调用 `returnParentPage`（`go(-1)`）。
  3. **试卷管理与只读检视**：由 [training__questionBank](../../pages/docs/training/training__questionBank.md) 经 `goPaperList` 进入 [training__paperList](../../pages/docs/training/training__paperList.md)（`/training/paperList`），复用 `comp__views__onlineTraining__exam__examScoreSetting`，调用 `GET /admin/questionnaire/questionnaireList`、`GET /admin/questionnaire/questionsList`、`GET /admin/examPaper/list`、`GET /admin/examPaper/detail`、`POST /admin/examPaper/create`、`POST /admin/examPaper/update`、`POST /admin/examPaper/{*}/delete`；行内经 `goContent`（传 `id`、`title`）进入只读页 [training__paperContent](../../pages/docs/training/training__paperContent.md)（`/training/paperContent`），加载 `GET /admin/examPaper/questionList` 后由 `returnBack`（`go(-1)`）返回。
- **权限与守卫边界**：`training__examTopic`、`training__paperList`、`training__paperContent` 为 `staticHidden: true`，`training__questionBank` 为 `staticHidden: false`；四页均 `isWhiteList: false`、`adminPerm: null`，登录后均可 URL 直达。

### 旅程四：学员名册、学时导入导出与单学员 360 详情链路

- **路径链路**：
  1. **学员台账入口**：[training__studentList](../../pages/docs/training/training__studentList.md)（`/training/studentList`）请求 `GET /admin/training/student/list`，挂载 `comp__components__xhyTable__xhyTable` 与 `comp__components__memberImport__memberImport`（学时批量导入）。
  2. **学时异步导出**：触发 `POST /admin/classHour/excelExportTask` 后经 `exportClassHours` 跳至 [constant__dashboard__exportTaskList](../../pages/docs/constant/constant__dashboard__exportTaskList.md)（`/dashboard/exportTaskList`）。
  3. **单学员 360 档案**：经 `goStudentDetail`（传 `userId`）进入 [training__studentDetail](../../pages/docs/training/training__studentDetail.md)（`/training/studentDetail`），首屏并发拉取 `GET /admin/training/student/profile`、`GET /admin/training/student/trainingRecords`、`GET /admin/training/student/examRecords`，按 Tab/操作拉取 `GET /admin/training/student/courseProgress`、`GET /admin/signUp/requestOrder`、`GET /admin/examination/examinationResultList`、`GET /admin/training/examinationResultList`，并复用 `comp__views__member__memberList__classHour__classHourDetail`、`comp__components__xhyDrawer__orderDetail` 等共享组件；返回调用 `returnBack`（`go(-1)`）。
  4. **身份外链溯源**：[training__studentList](../../pages/docs/training/training__studentList.md) 表格身份列通过 `router_link` 分别跳转 `/user/memberOfferView?id=${subjectId}` 与 `/expert/expertEdit?id=${subjectId}`。
  - *域内独立运营页补充*：[training__swiper](../../pages/docs/training/training__swiper.md)（`/training/swiper`，`staticHidden: false`）通过 `GET /admin/infoApp/category/categoryList`、`GET /admin/banner/list`、`POST /admin/banner/create`、`POST /admin/banner/update`、`POST /admin/banner/online`、`POST /admin/banner/delete` 及 `comp__components__column__DraggedSvg` 独立维护课程轮播图，无跨页出边。
- **权限与守卫边界**：`training__studentDetail` 静态声明 `staticHidden: true`，但同样 `isWhiteList: false`、`adminPerm: null`，登录态有效即可 URL 直达，后端各学员接口独立校验 Bearer Token。

---

## 跨域跳转与权限/守卫要点

| 维度 / 类别 | 来源页面（`pageId`） | 目标页面 / 路径 | 传参（`queryKeys`）与触发方法 | 关键说明（守卫 / 多模式复用） |
| :--- | :--- | :--- | :--- | :--- |
| **跨域 → 证书域** | [training__trainingUpdate](../../pages/docs/training/training__trainingUpdate.md)、[training__examUpdate](../../pages/docs/training/training__examUpdate.md) | [cert__certList](../../pages/docs/cert/cert__certList.md)（`/cert/certList`） | 无 query；`goCert` | 课程/考试配置证书模板时的跨域跳转入口 |
| **跨域 → 异步导出** | [training__trainingSignList](../../pages/docs/training/training__trainingSignList.md)、[training__examSignList](../../pages/docs/training/training__examSignList.md)、[training__examResults](../../pages/docs/training/training__examResults.md)、[training__examTopic](../../pages/docs/training/training__examTopic.md)、[training__studentList](../../pages/docs/training/training__studentList.md) | [constant__dashboard__exportTaskList](../../pages/docs/constant/constant__dashboard__exportTaskList.md)（`/dashboard/exportTaskList`） | 无 query；`exportUser` / `batchExport` / `questionExport` / `exportClassHours` | 报名表、答题详情、题库题目与学时统一走异步导出任务中心 |
| **跨域 → 活动报名/竞赛** | [training__training](../../pages/docs/training/training__training.md)、[training__trainingSignList](../../pages/docs/training/training__trainingSignList.md)、[training__examSignList](../../pages/docs/training/training__examSignList.md)、[training__exam](../../pages/docs/training/training__exam.md) | [activitySet__signUpSet](../../pages/docs/activitySet/activitySet__signUpSet.md)、[activitySet__signUpModifyLogList](../../pages/docs/activitySet/activitySet__signUpModifyLogList.md)、[activitySet__raceExamEdit](../../pages/docs/activitySet/activitySet__raceExamEdit.md) | `signUpSet`: `id,title,type[,setType]`（`goSetSign`）；`signUpModifyLogList`: `suId`（`goModifyLog`）；`raceExamEdit`: `raceId[,id]`（`popupDialog_add`/`modify`） | 培训与考试复用统一报名配置/日志体系；`exam` 组件在 `examType=2` 知识竞赛分支跳 `raceExamEdit` |
| **跨域 → 通知 / 资讯 / 身份外链** | [training__training](../../pages/docs/training/training__training.md)、[training__trainingSignList](../../pages/docs/training/training__trainingSignList.md)、[training__classes](../../pages/docs/training/training__classes.md)、[training__studentList](../../pages/docs/training/training__studentList.md) | [notice__msgSend](../../pages/docs/notice/notice__msgSend.md)、[new__specRead](../../pages/docs/new/new__specRead.md)、`/user/memberOfferView?id=${subjectId}`、`/expert/expertEdit?id=${subjectId}` | `msgSend`: `msgType,id[,courseId]`（`dialogShow`/`resourceSend`）；`specRead`: `id,title,type`（`handle_view`）；身份外链为 `router_link` | 承载课程/报名消息推送、内容阅读统计及学员会员/专家档案溯源 |
| **4 层权限与守卫边界** | 全域 21 个路由节点 | — | `isWhiteList: false`，`adminPerm: null`；11 个子页 `staticHidden: true` | ① 登录态必检；② 无 `meta.adminPerm` 角色拦截；③ `staticHidden` 经 `permission.js` 按后端 `res.path` 重算，**仅影响左侧菜单显隐，不阻断 URL 直达**；④ 后端接口独立校验 Bearer Token |
| **多模式组件复用** | [training__trainingUpdate](../../pages/docs/training/training__trainingUpdate.md)、[training__examUpdate](../../pages/docs/training/training__examUpdate.md)、[training__trainingExamEdit](../../pages/docs/training/training__trainingExamEdit.md)、[training__examResults](../../pages/docs/training/training__examResults.md) | — | `trainingUpdate`（`isPackage` 复用）、`examUpdate`（默认 `examType=1` vs 壳页 `:exam-type="4"`）、`examResults`（`query.type` 三态） | `trainingUpdate` 被继续教育课程编辑内嵌复用；`examUpdate` 被 `training__trainingExamEdit` 纯壳复用；`examResults` 统一承接考试/培训/继续教育成绩列表 |
