# `/training/examResults` — 在线培训 > 考试结果

- **`pageId`**：`training__examResults` · **菜单域**：`training` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/onlineTraining/exam/examResults.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3072-L3079`

## 一、页面概览

「考试结果」页（/training/examResults）展示某场考试（同一组件也服务培训课程与继续教育项目，由 query.type 区分）的考生成绩列表。页面按 $route.query.type 选择考试/培训/继续教育三套结果接口，支持按考试类型、通过状态、批改状态、关键字筛选，按分数排序，全量导出（导出按钮命中过滤后的自定义列）、勾选批量导出（跳转导出任务列表）、单条答题详情导出、人工批改/重新复核、删除成绩与跳转刷题记录。左侧菜单显隐由后端 res.path 重算（permission.js 第 42–44 行），本路由需登录、无 meta.adminPerm 限制，登录后可直接通过地址栏访问；11 个调用点命中 10 条 xhy-api 后端路由，均需 Bearer Token 身份。列表与列配置由共享组件 xhy-table、custom-table-column、field-table-column 承担。

## 二、四层权限与入口约束

- **访问入口**：「在线考试」页操作列「结果」按钮（v-if="!hasRace" 且 v-perm="'exam.result'"）执行 goResults(row) 跳转 /training/examResults?examinationId=<考试id>；培训课程与继续教育模块以 type=training / type=educ 复用同一组件。也可由已登录管理员直接输入地址访问。
- **URL 参数**：type=结果来源，exam（默认）/ training / educ，决定列表接口以及批量导出的 subType / subjectId；examinationId=考试 ID，type=exam 时必填；type=training/educ 时仅用于补充拉取考试详情（getDetail）；courseId=培训课程 ID，type=training 时必填；eduId=继续教育 ID，type=educ 时必填；title=考试名称，用于顶部标题与批量导出的 exportTitle / 导出文件名

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/training/examResults`） · 静态隐藏：`False`
- 运行时由 permission.js 第 42–44 行按后端返回的 res.path 重算 child.meta.hidden：本路由未配置 meta.adminPerm，走 !checkPathExistence(role, 父级 path, '/training/examResults') 分支——后端下发该菜单路径时左侧菜单显示，未下发时隐藏
- 该计算结果只影响左侧导航显隐，不改变路由注册与地址栏可达性

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 第 158 行的 whiteList 数组内，属于需登录路由：shId / adminId / Authorization 任一缺失时被重定向到 /login（第 160–168 行）
- 登录后由 loadChamberRoutes 拉取后端菜单并 router.addRoutes 全量注册动态路由，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截（第 170–178 行）；本路由未配置 meta.adminPerm，不会触发第 173–176 行的非超管重定向 /dashboard/home，也不按后端菜单的 res.path 对地址栏直达做拦截

### 2.3 页内控件门控（`uiElementGuards`）
- 「刷题记录」按钮受 v-if="resType !== 'educ'" 控制（继续教育来源不显示）
- 顶部「(满分X，Y分及格)」文案实际只由 resType !== 'educ' 决定：examCredit 在 data 中初始化为 {}、getDetail 只赋对象，条件里的 && examCredit 恒为真、不构成过滤，详情未取到时插值渲染为「(满分undefined，undefined分及格)」；「待批改 N」角标始终显示（needCorrectCount 为 0 时角标置灰）
- 行内批改按钮仅在 gradeActionText(scope.row) 非空时渲染：row.canCorrect === false 时该函数返回空串，题目配置异常的行不显示批改入口；已批改行文案为「重新批改」，否则「批改」
- 批改弹窗内「系统已自动评分；本次为人工复核，提交后记为已批改。」仅在 correctCurrentRow.correctStatus === 2 时显示
- 批改弹窗的 passChangeTip 仅在存在及格分、correctList 非空、本次合计分与原始总分不同、且本次预计通过状态与当前 row.pass 相反（由通过变未通过或反之）时显示，并区分正式考试（examinationType===1，联动报名通过状态与自动发证）与模拟考试两种文案
- 动态列按 tableColumn[].show 渲染；签字列是否可选由 excludedColumnProps 决定（仅为 examType === 1 && showSignColumn 时返回空数组）
- 「导出」全量按钮的可用前提：tableColumn 中勾选、非 __ 开头、且带 fieldId 的列至少一列

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：10 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 11 处前端调用点全部命中后端契约（对应 10 条去重后端路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 先检查 window.username：该全局属性存在时把它写入 keyword 搜索框并 delete window.username，用于承接上游列表页传入的搜索词；此步不发起请求。；结果：关键字搜索框预填上游传入的姓名/手机号/单位名称。 （证据：`src/views/onlineTraining/exam/examResults.vue#L286-L290`）
2. **[created]** 条件：无条件 → 解析 this.$route.query 得到 type / examinationId / eduId / courseId / title，resType 默认 'exam'；随后按来源校验必填参数：resType==='exam' 且无 examinationId、或 'training' 且无 courseId、或 'educ' 且无 eduId 时直接 return，不再发起任何请求。；结果：参数不全时页面无列表数据且不发任何网络请求；参数齐全时把 examinationId / educationId / courseId / questionName 落到 data。 （证据：`src/views/onlineTraining/exam/examResults.vue#L291-L301`）
3. **[created]** 条件：仅在来源必填参数齐全（上一步未 return）时 → 调用 getList()：以 page / size / shId / keyword / examType 为基础参数；pass !== -1 时传 pass（=== 1 转布尔），correctStatus 非 '' 且非 null 且非 undefined 时传 correctStatus，sortField 与 sortType 同时存在时附加排序；再按 resType 选择接口——'educ' 传 educationId 调 continueEducationExamResultList、'exam' 传 examinationId 调 examResultList、'training' 传 courseId 调 trainingExaminationResultList。（覆盖 `callId`: training__examResults__c009__continueEducationExamResultList, training__examResults__c010__examResultList, training__examResults__c011__trainingExaminationResultList）；结果：渲染成绩列表、total 与顶部「待批改 N」角标（needCorrectCount），并按 res.showSignColumn 决定是否允许签字列。 （证据：`src/views/onlineTraining/exam/examResults.vue#L302`, `src/views/onlineTraining/exam/examResults.vue#L620-L665`）
4. **[created]** 条件：仅在 this.examinationId 为真时 → 紧接 getList() 之后同步发起 getDetail()（无 await，与列表请求异步并发）：以 { id: this.examinationId, shId: this.$getShId() } 调 examinationDetail，成功后把返回对象写入 examCredit（批改弹窗标题中的满分/及格分来源）并用 res.title 覆盖 questionName。（覆盖 `callId`: training__examResults__c001__examinationDetail）；结果：顶部显示考试名称；考试/培训来源（resType !== 'educ'）始终渲染「(满分X，Y分及格)」文案，考试详情未取到时插值为 undefined 占位；errno !== 0 时仅提示 errmsg，examCredit 保持 {}。 （证据：`src/views/onlineTraining/exam/examResults.vue#L303-L304`, `src/views/onlineTraining/exam/examResults.vue#L381-L388`）

## 四、用户核心交互流

### 按考试类型/通过状态/批改状态/关键字筛选成绩（`flow_search`）
- **触发入口**：`三个筛选下拉（正式/模拟考试、全部/已通过/未通过、批改状态）与「请输入姓名、手机号、单位名称搜索」输入框` / `@change="search()"（三个下拉）/ @input="_search"（关键字输入框）`（`src/views/onlineTraining/exam/examResults.vue#L10-L27`）
- **前置条件**：examType 默认 1（正式考试）、pass 默认 -1（全部）、correctStatus 默认 ''（全部批改状态）；关键字输入框 maxlength=20 且使用 debounce 包装
  1. 条件：无条件 → 三个下拉 @change 触发 search()：先把 page 重置为 1，再调用 getList() 按当前 pass / correctStatus / examType 重新请求。 → 结果：列表、total 与待批改数量按新筛选条件刷新。 （`src/views/onlineTraining/exam/examResults.vue#L603-L606`）
  2. 条件：无条件（防抖结束后触发） → 关键字输入触发 _search（debounce 包装）：把 page 重置为 1 并调用 getList()，把 keyword 带入查询参数。 → 结果：按姓名/手机号/单位名称过滤成绩列表。 （`src/views/onlineTraining/exam/examResults.vue#L523-L526`）

### 按分数列排序成绩（`flow_sort_by_score`）
- **触发入口**：`表格「分数」列表头排序` / `@sort-change="sortChange"`（`src/views/onlineTraining/exam/examResults.vue#L34-L36`, `src/views/onlineTraining/exam/examResults.vue#L55`）
- **前置条件**：仅 prop === 'score' 的列设置 :sortable="column.prop === 'score' ? 'custom' : column.sortable"
  1. 条件：仅在 prop === 'score' 且 order 非空时记录排序；否则清空排序字段 → sortChange({ prop, order }) 置 sortField='score'、sortType= order === 'ascending' ? 'asc' : 'desc'（其他列则 sortField / sortType 置空），随后 page=1 并调用 getList()。 → 结果：列表按分数升降序重新拉取（sortField / sortType 作为请求参数）。 （`src/views/onlineTraining/exam/examResults.vue#L608-L618`）

### 按当前筛选与自定义列全量导出成绩（`flow_export_all`）
- **触发入口**：`导 出` / `@click="exportEx()"`（`src/views/onlineTraining/exam/examResults.vue#L28`）
- **前置条件**：currentSubjectId 非空（否则直接 return，无提示）；this.list.length !== 0（否则提示「暂无数据导出！」）；columnIds 非空（否则提示「请至少保留一列再导出」）；$confirm 二次确认「您确定要导出考试结果吗?」
  1. 条件：仅在上述三项前置校验全部通过且确认后 → exportEx() 组装 { shId, subjectId: currentSubjectId, subType: currentSubType }，pass !== -1 时追加 pass（this.pass === 1 转布尔），追加 examType、correctStatus（非 '' 时），columnIds 取 tableColumn 中 show 为真、非 __ 开头、不在 excludedColumnProps 且 fieldId 存在的列并用逗号拼接，然后调 exportExamination；errno === 0 时 window.location.href = res.data 触发下载。（`callId`: training__examResults__c008__exportExamination） → 结果：后端生成导出文件后由浏览器直接下载；errno !== 0 提示 res.errmsg。 （`src/views/onlineTraining/exam/examResults.vue#L561-L601`）

### 勾选成绩批量导出并跳转导出任务列表（`flow_batch_export`）
- **触发入口**：`批量操作区「导出」` / `@click="batchExport"`（`src/views/onlineTraining/exam/examResults.vue#L37-L41`）
- **前置条件**：$confirm 二次确认「您确认要导出选中的考试结果吗？」；选中行由 xhy-table 的 @select / @select-all 事件写入 selectedRowList
  1. 条件：无条件（未做勾选数量校验） → batchExport() 先取 selectedRowList.map(item => item.id).join(',') 作为 resultIds，确认后调 batchExportResultDetail({ shId, subjectId: currentSubjectId, subType: currentSubType, examType, exportTitle: questionName, resultIds })；errno === 0 时 $router.push({ path: '/dashboard/exportTaskList', query: {} })。（`callId`: training__examResults__c007__batchExportResultDetail） → 结果：导出任务提交成功后跳转导出任务列表页查看进度；失败提示 res.errmsg。 （`src/views/onlineTraining/exam/examResults.vue#L535-L559`）

### 查看该考试的刷题记录（`flow_exercise_record`）
- **触发入口**：`刷题记录` / `@click="exportExerciseRecords()"`（`src/views/onlineTraining/exam/examResults.vue#L29`）
- **前置条件**：按钮受 v-if="resType !== 'educ'" 控制
  1. 条件：无条件 → exportExerciseRecords() 执行 $router.push({ path: '/training/exerciseRecord', query: { examinationId: this.examinationId, questionName: this.questionName } })。 → 结果：进入刷题记录页并按当前考试与名称过滤。 （`src/views/onlineTraining/exam/examResults.vue#L390-L398`）

### 返回上一页（`flow_return`）
- **触发入口**：`返 回` / `@click="returnParentPage()"`（`src/views/onlineTraining/exam/examResults.vue#L30`）
  1. 条件：无条件 → returnParentPage() 先 $closeTagView() 关闭当前标签页并提交 SET_NEED_REFRESH，再 $router.go(-1) 返回上一页。 → 结果：返回上一页（通常是「在线考试」或培训/继续教育来源页）并移除当前页签。 （`src/views/onlineTraining/exam/examResults.vue#L680-L683`, `src/common/index.js#L250-L260`）

### 批改/重新批改考生答卷（`flow_correct_exam`）
- **触发入口**：`{{ gradeActionText(scope.row) }}（批改 / 重新批改）` / `@click.stop="correctExam(scope.row)"`（`src/views/onlineTraining/exam/examResults.vue#L86-L88`）
- **前置条件**：gradeActionText(row) 非空（row.canCorrect === false 时该行不显示入口）；批改弹窗 :close-on-click-modal="false"，尺寸 900px
  1. 条件：仅在 resType === 'educ'（继续教育来源）时 → correctExam(row) 先以 { id: row.examinationId, shId: this.$getShId() } 调 examinationDetail 刷新 examCredit，供弹窗标题显示正确的满分与及格分；考试/培训来源复用进入页面时已取得的 examCredit。（`callId`: training__examResults__c002__examinationDetail） → 结果：继续教育来源的批改弹窗标题显示该场考试的满分与及格分。 （`src/views/onlineTraining/exam/examResults.vue#L427-L439`）
  2. 条件：仅在继续教育来源的 examinationDetail 未因 errno !== 0 提前 return 时（考试/培训来源恒成立） → 随后以 { examinationResultId: row.id, shId: this.$getShId() } 调 getUserAnswerList，成功后写入 correctList、记录 correctOriginalTotal = correctTotal、记录 correctId = row.id 并打开批改弹窗（correctVis = true）。（`callId`: training__examResults__c003__getUserAnswerList） → 结果：弹窗内展示题型、题目、正确答案、考生答题、解析、满分与得分（可人工批改题型渲染输入框）。 （`src/views/onlineTraining/exam/examResults.vue#L441-L451`, `src/views/onlineTraining/exam/examResults.vue#L102-L155`）
  3. 条件：仅在存在可人工批改题型（questionType ∈ [0,4,42,43,44,45,5,6]）、其分数匹配 /^[0-9]\d*(\.\d{1})?$/ 且 item.score <= item.fullScore 时 → 点击「批改提交」触发 submitCorrect()：过滤出可人工批改题目并组装 [{ questionId, score }]，按 correctCurrentRow.correctBy 是否存在选择确认文案（已批改过则提示本次修改会覆盖上次结果），确认后调 correctExamination(JSON.stringify(paramsList), this.correctId)（POST，URL 带 examinationResultId）；errno === 0 时关闭弹窗、清空 correctCurrentRow / correctOriginalTotal 并 getList() 刷新。（`callId`: training__examResults__c006__correctExamination） → 结果：成绩与批改状态更新（正式考试还会联动报名通过状态与证书）；无可批改题目提示「该卷没有可人工批改的题目」，分数非法提示「请输入正确的分数！」，超满分提示「题目得分不能超过满分！」。 （`src/views/onlineTraining/exam/examResults.vue#L483-L511`, `src/views/onlineTraining/exam/examResults.vue#L151-L154`）

### 导出单个考生的答题详情（`flow_answer_export`）
- **触发入口**：`导出（操作列）` / `@click.stop="answerExport(scope.row)"`（`src/views/onlineTraining/exam/examResults.vue#L89`）
  1. 条件：无条件 → answerExport(row) 调 exportResultDetail({ shId: this.$getShId(), resultId: row.id })，errno !== 0 时提示 res.errmsg；errno === 0 且 res.data 存在时 window.location.href = res.data 触发下载，errno === 0 但 res.data 为空则不下载也不提示。（`callId`: training__examResults__c004__exportResultDetail） → 结果：下载该考生的答题详情文件。 （`src/views/onlineTraining/exam/examResults.vue#L453-L461`）

### 删除某条考试成绩（`flow_delete_result`）
- **触发入口**：`删除` / `@click.stop="sDelete(scope.row)"`（`src/views/onlineTraining/exam/examResults.vue#L90`）
- **前置条件**：$confirm 二次确认「您确定要删除吗？请谨慎操作！」
  1. 条件：仅在确认后 → sDelete(row) 以 { id: row.id, shId: this.$getShId() } 调 deleteExamResultById（GET）；errno === 0 时先用 delUpdatePage 回退页码，再 getList() 刷新。（`callId`: training__examResults__c005__deleteExamResultById） → 结果：该条成绩从列表移除，分页与待批改数量随之刷新。 （`src/views/onlineTraining/exam/examResults.vue#L463-L480`, `src/common/mixins/commonMixins.js#L67-L73`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `training__examResults__c001__examinationDetail` | 初始化/加载 | `GET /admin/examination/detail` | `34eeeeb6268cece3d8d0de05858a17960f461c1b7e9b30c1fc170834c2283d0b` | - | `src/views/onlineTraining/exam/examResults.vue#L382` |
| `training__examResults__c002__examinationDetail` | {{ gradeActionText(scope.row) }} | `GET /admin/examination/detail` | `34eeeeb6268cece3d8d0de05858a17960f461c1b7e9b30c1fc170834c2283d0b` | if (this.resType === 'educ') | `src/views/onlineTraining/exam/examResults.vue#L435` |
| `training__examResults__c003__getUserAnswerList` | {{ gradeActionText(scope.row) }} | `GET /admin/examination/getUserAnswerList` | `976c1bf4b609c0a62b18ed306be20d66473c55f561d7b7198dc45ad1f0130451` | - | `src/views/onlineTraining/exam/examResults.vue#L441-L444` |
| `training__examResults__c004__exportResultDetail` | 导出 | `GET /admin/examination/exportResultDetail` | `f7618bb566cbb8396f87f5e83214ec9f909cf9c7cc028cd10c6a207b5d60cae8` | - | `src/views/onlineTraining/exam/examResults.vue#L454-L457` |
| `training__examResults__c005__deleteExamResultById` | 删除 | `GET /admin/examination/deleteExamResultById` | `c785bb173520f9b0b1e5f324bc1be94bc80ee2072b8b37612d73a69c5a0b1005` | - | `src/views/onlineTraining/exam/examResults.vue#L472` |
| `training__examResults__c006__correctExamination` | 批改提交 | `POST /admin/examination/correctExamination` | `7373aed628aca157a810c3a7a9961f54f40bf95a09ed343117e831208dce0d7e` | - | `src/views/onlineTraining/exam/examResults.vue#L502` |
| `training__examResults__c007__batchExportResultDetail` | 导出 | `GET /admin/examination/batchExportResultDetail` | `1ddfd85f224c5cc38fc158b2f686d4cbb5bd0c5d84f600e8cd72338d4a6f4e30` | - | `src/views/onlineTraining/exam/examResults.vue#L543-L550` |
| `training__examResults__c008__exportExamination` | 导 出 | `GET /admin/examination/exportExamination` | `921b84fa4b7d28d1d10723116805f2f3fae39ba4859b1cfbc465c55a72eb2766` | - | `src/views/onlineTraining/exam/examResults.vue#L593` |
| `training__examResults__c009__continueEducationExamResultList` | 初始化/加载 | `GET /admin/continueEducation/getExamResultList` | `df69b8204d3fe7cb8554178086a5148c640f93efed7dea70dbbc44a6c65d8b68` | if (this.resType === 'educ') | `src/views/onlineTraining/exam/examResults.vue#L650` |
| `training__examResults__c010__examResultList` | 初始化/加载 | `GET /admin/examination/examinationResultList` | `ef2ac7141b96807b283285d44dbb0663bd8587240e8d7423b6721203378f6d49` | else of if (this.resType === 'educ') ; if (this.resType === 'exam') | `src/views/onlineTraining/exam/examResults.vue#L650` |
| `training__examResults__c011__trainingExaminationResultList` | 初始化/加载 | `GET /admin/training/examinationResultList` | `00a5a9f06c7a79db1d9a20306c5ee6f4ef9de31d5ffd086ec5bf2828e7c09253` | else of if (this.resType === 'educ') ; else of if (this.resType === 'exam') ; if (this.resType === 'training') | `src/views/onlineTraining/exam/examResults.vue#L650` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `training__examResults__c001__examinationDetail` | `data.title` | `title` | 是 | - | `src/views/onlineTraining/exam/examResults.vue#L387` |
| `training__examResults__c009__continueEducationExamResultList` | `data.showSignColumn` | `showSignColumn` | 是 | - | `src/views/onlineTraining/exam/examResults.vue#L654` |
| `training__examResults__c009__continueEducationExamResultList` | `data.list` | `list` | 是 | - | `src/views/onlineTraining/exam/examResults.vue#L655` |
| `training__examResults__c009__continueEducationExamResultList` | `data.total` | `total` | 是 | - | `src/views/onlineTraining/exam/examResults.vue#L661` |
| `training__examResults__c009__continueEducationExamResultList` | `data.needCorrectCount` | `needCorrectCount` | 是 | - | `src/views/onlineTraining/exam/examResults.vue#L662` |
| `training__examResults__c010__examResultList` | `data.showSignColumn` | `showSignColumn` | 是 | - | `src/views/onlineTraining/exam/examResults.vue#L654` |
| `training__examResults__c010__examResultList` | `data.list` | `list` | 是 | - | `src/views/onlineTraining/exam/examResults.vue#L655` |
| `training__examResults__c010__examResultList` | `data.total` | `total` | 是 | - | `src/views/onlineTraining/exam/examResults.vue#L661` |
| `training__examResults__c010__examResultList` | `data.needCorrectCount` | `needCorrectCount` | 是 | - | `src/views/onlineTraining/exam/examResults.vue#L662` |
| `training__examResults__c011__trainingExaminationResultList` | `data.showSignColumn` | `showSignColumn` | 是 | - | `src/views/onlineTraining/exam/examResults.vue#L654` |
| `training__examResults__c011__trainingExaminationResultList` | `data.list` | `list` | 是 | - | `src/views/onlineTraining/exam/examResults.vue#L655` |
| `training__examResults__c011__trainingExaminationResultList` | `data.total` | `total` | 是 | - | `src/views/onlineTraining/exam/examResults.vue#L661` |
| `training__examResults__c011__trainingExaminationResultList` | `data.needCorrectCount` | `needCorrectCount` | 是 | - | `src/views/onlineTraining/exam/examResults.vue#L662` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`conditional`）
  - `comp__components__xhyTable__fieldTableColumn`（`src/components/xhyTable/fieldTableColumn.vue`，确定性：`conditional`）
  - `comp__components__table__CustomTableColumn`（`src/components/table/CustomTableColumn.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `push` → `training__exerciseRecord`（参数：examinationId, questionName，`src/views/onlineTraining/exam/examResults.vue#L392-L398`）
  - `push` → `constant__dashboard__exportTaskList`（参数：无，`src/views/onlineTraining/exam/examResults.vue#L552-L555`）
  - `go` → `-1`（参数：无，`src/views/onlineTraining/exam/examResults.vue#L682`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyTable__xhyTable`：列表主体：xhy-table 提供 table 容器、batch 批量操作插槽（导出）、column 列插槽与 @select / @select-all / @sort-change 事件；clearSelection / toggleRowSelection 只出现在未绑定的 selectCheckBox 与不可达的 resetChoose 中，页面实际不会通过 ref="Table" 触发这两个方法。（`src/views/onlineTraining/exam/examResults.vue#L34-L94`）
- **[shared_component_open]** `comp__components__xhyTable__fieldTableColumn`：非业务列（报名表单自定义字段）由 field-table-column 按 column / row / form-answer-only 渲染答案值。（`src/views/onlineTraining/exam/examResults.vue#L72`, `src/views/onlineTraining/exam/examResults.vue#L178`, `src/views/onlineTraining/exam/examResults.vue#L372-L375`）
- **[shared_component_open]** `comp__components__table__CustomTableColumn`：操作列表头的列配置齿轮：custom-table-column 接收 list-type=15、sub-type=currentSubType、subject-id=currentSubjectId 与 excluded-props，内部维护列配置并 emit updateTableColumns，页面据此重建 tableColumn。（`src/views/onlineTraining/exam/examResults.vue#L77-L85`, `src/views/onlineTraining/exam/examResults.vue#L307-L322`）
- **[file_export]** `浏览器下载（window.location.href = res.data）`：单条答题导出与全量导出在接口返回成功后把 res.data（后端生成的下载地址）直接赋给 window.location.href 触发下载。（`src/views/onlineTraining/exam/examResults.vue#L453-L460`, `src/views/onlineTraining/exam/examResults.vue#L591-L599`）
- **[route_navigation]** `constant__dashboard__exportTaskList（/dashboard/exportTaskList）`：批量导出提交成功后跳转导出任务列表页查看导出进度。（`src/views/onlineTraining/exam/examResults.vue#L551-L556`）
- **[vuex_write]** `Vuex:tagsView.visitedViews / SET_NEED_REFRESH`：$closeTagView（「返回」按钮）提交 SET_NEED_REFRESH 并 dispatch delVisitedViews 删除当前页签。（`src/common/index.js#L250-L260`, `src/views/onlineTraining/exam/examResults.vue#L680-L683`）
- **[api_mutation]** `/admin/examination/correctExamination`：批改提交为写操作：以 { examinationResultId } 为 URL 参数提交人工评分数组，成功后刷新列表并清空批改态。（`src/views/onlineTraining/exam/examResults.vue#L502-L510`）

- **边界/异常**：$route.query 缺少来源必填参数（type=exam 无 examinationId / type=training 无 courseId / type=educ 无 eduId） → created 直接 return，既不调用列表接口也不调用 getDetail，页面保持空列表且无任何网络请求。（`src/views/onlineTraining/exam/examResults.vue#L291-L295`）
- **边界/异常**：examinationId 为空（例如从培训/继续教育入口进入且未带该参数） → created 不调用 getDetail，examCredit 保持 {}。非继续教育来源（如 type=training 且未带 examinationId）顶部仍会渲染「(满分undefined，undefined分及格)」、批改弹窗标题也显示 undefined 占位（examCredit 是对象，模板里的 && examCredit 不拦截）；继续教育来源顶部文案因 resType === 'educ' 隐藏，批改弹窗在 correctExam 内重新请求 examinationDetail 补齐。（`src/views/onlineTraining/exam/examResults.vue#L303-L304`, `src/views/onlineTraining/exam/examResults.vue#L5-L7`, `src/views/onlineTraining/exam/examResults.vue#L102-L104`）
- **边界/异常**：点击「导 出」但 currentSubjectId 为空 / 列表为空 / 无有效列 → currentSubjectId 为空时静默 return（无提示）；列表为空提示「暂无数据导出！」；过滤后无带 fieldId 的列时提示「请至少保留一列再导出」，三种情况都不发请求。（`src/views/onlineTraining/exam/examResults.vue#L561-L575`）
- **边界/异常**：未勾选任何行就点击批量「导出」 → batchExport 未校验勾选数量，selectedRowList 为空时 resultIds 为空字符串仍会调 batchExportResultDetail；是否跳转仍取决于接口返回，errno !== 0 时只 warning、不跳转。（`src/views/onlineTraining/exam/examResults.vue#L535-L556`）
- **边界/异常**：批改提交时的校验与二次确认 → 无可人工批改题目 → 「该卷没有可人工批改的题目」；分数不匹配格式 → 「请输入正确的分数！」；分数超满分 → 「题目得分不能超过满分！」；该卷已被他人批改时确认文案变为「该卷已由…批改，确定重新批改？本次修改会覆盖上次结果。」。（`src/views/onlineTraining/exam/examResults.vue#L483-L502`）
- **边界/异常**：selectable(row) / selectCheckBox(row) 与 resetChoose 的调用链 → selectable 与 selectCheckBox 两个方法在模板中未绑定（表格实际用 @select="handleSelectionChange" / @select-all="handleSelectionAll" 直接记录选中数组），属未绑定死代码；且 getList 中 if (this.selectedRow) this.resetChoose() 引用的 selectedRow 未在 data 中声明（恒为 undefined），因此排序/翻页后复位选中行的 resetChoose 逻辑不可达。（`src/views/onlineTraining/exam/examResults.vue#L513-L521`, `src/views/onlineTraining/exam/examResults.vue#L659`, `src/views/onlineTraining/exam/examResults.vue#L667-L677`）
- **边界/异常**：批改弹窗「得分」输入框的可编辑范围 → 仅 questionType ∈ [0,4,5,6,42,43,44,45] 的行渲染 el-input 可改分，其余题型（如单选 1、判断 3）只显示只读分数。（`src/views/onlineTraining/exam/examResults.vue#L141-L148`）
- **边界/异常**：列表接口返回 errno !== 0 → getList 只 $message.warning(res.errmsg) 并 return，list / total / needCorrectCount 保留上一次数据。（`src/views/onlineTraining/exam/examResults.vue#L650-L664`）
- **边界/异常**：query.type 传入 exam / training / educ 之外的值（如 type=foo） → created 的必填校验只覆盖三种来源，不会因非法 type return，resType 被赋为该值；getList 里三个分支都不命中，listApi 保持 undefined，执行 listApi(params) 时同步抛 TypeError（列表无法加载）；该异常从 getList 抛回 created，created 在 L302 处中断，紧随其后的 getDetail（即使 query 带了 examinationId）也不会执行。（`src/views/onlineTraining/exam/examResults.vue#L292-L295`, `src/views/onlineTraining/exam/examResults.vue#L302`, `src/views/onlineTraining/exam/examResults.vue#L638-L650`）
- **边界/异常**：列表 / 删除 / 答题导出 / 全量导出接口在网络层 reject（请求 Promise 被拒绝，而非 errno 业务失败），或 sDelete、exportEx 的二次确认被取消 → 这些调用都没有 .catch：getList 的 listApi(params).then、sDelete 内层 deleteExamResultById(...).then、answerExport 与 exportEx 的 .then 链均无人接管，接口异常只能由全局 Axios 拦截器统一弹「后台不能连接，请检查网络或联系协会易系统管理员」，页面自身不提示、不刷新，list 保留旧数据；sDelete / exportEx 的 $confirm 取消则产生未处理的 Promise rejection（仅控制台，无界面影响；只有 batchExport 链尾带 .catch(() => {})）。（`src/views/onlineTraining/exam/examResults.vue#L650-L664`, `src/views/onlineTraining/exam/examResults.vue#L463-L480`, `src/views/onlineTraining/exam/examResults.vue#L453-L461`, `src/views/onlineTraining/exam/examResults.vue#L590-L601`, `src/plugins/axios.js#L177-L195`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：xhy-table 的批量栏/列插槽渲染、custom-table-column 列配置齿轮弹窗（组件内部调用 src/api/activity.js#updateListColumns 持久化列配置）与 field-table-column 的答案格式化均未展开在本页切片内，本页只能确认其插槽与事件契约（@select / @select-all / @sort-change / @updateTableColumns）。（`src/views/onlineTraining/exam/examResults.vue#L34-L94`, `src/views/onlineTraining/exam/examResults.vue#L307-L322`）
- **[runtime_dependent]**（`refId=None`）：单条答题导出与全量导出都把后端返回的 res.data 直接赋给 window.location.href 触发下载，实际是否成功取决于后端返回的下载地址（COS 链接）在浏览器侧是否可用，无前端可核验逻辑。（`src/views/onlineTraining/exam/examResults.vue#L453-L460`, `src/views/onlineTraining/exam/examResults.vue#L591-L599`）
