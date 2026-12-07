# `/column/skillExamScoreDetail` — 平台版块 > 职业技能认定考评详情

- **`pageId`**：`column__skillExamScoreDetail` · **菜单域**：`column` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/column/skillExam/skillExamScoreDetail.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2910-L2918`

## 一、页面概览

「职业技能认定考评详情」页（/column/skillExamScoreDetail）是单个考生在当前批次某张考卷上的只读/改分评卷页：页头展示考生姓名、准考证号、身份证号，正文按试题折叠展示每道题的评分项（共享组件 form-list 渲染），支持切换考卷、进入「修改评分」编辑态、按当前选项实时预览合计分、逐题「提交」改分与「取消」。左侧菜单项是否出现由后端 res.path 经 permission.js 动态重算 meta.hidden 决定，但已登录用户可凭 URL 直达（无 meta.adminPerm、无物理裁剪）。页面初始化串行调用 /admin/skillExam/paper/list、/admin/skillExam/paper/pages、/admin/skillExam/score/list，改分写操作走 /admin/skillExam/score/modify；页头「返回」回到 /column/skillExamScoreList 成绩列表。

## 二、四层权限与入口约束

- **访问入口**：由「职业技能认定成绩」列表（/column/skillExamScoreList）点击考生行操作列的「明细」按钮（@click="goScoreDetail(row)"，src/views/column/skillExam/skillExamScoreList.vue#L47）经 goScoreDetail 跳转进入（src/views/column/skillExam/skillExamScoreList.vue#L158-L171），query 一次性带足批次、考生、试卷与展示信息；也可由已登录管理员直接输入 URL 访问（缺少 examId 或 examUserId 时页面会提示并自动回退成绩列表）。左侧菜单「平台版块 -> 职业技能认定考评详情」仅在运行时重算后未判为隐藏时出现。
- **URL 参数**：examId=批次ID（created 读 q.examId，init 中为空的判空条件之一）；examUserId=考生用户ID（created 读 q.examUserId，init 中为空的判空条件之一）；paperId=指定试卷ID（created 读 q.paperId；缺失或不在 paperList 中时回退为 paperList[0].id）；username / admissionNo / idCard=考生姓名、准考证号、身份证号（仅用于页头 candidate-bar 展示，不参与请求参数）；title=批次名称（存为 examTitle，goBack 时作为 query.title 回传成绩列表）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/column/skillExamScoreDetail`） · 静态隐藏：`True`
- 路由静态声明了 meta.hidden: true（src/router/index.js#L2910-L2918）且未配置 meta.adminPerm；permission.js 第 42–44 行在 getAddRoute 中按后端返回的菜单路径重算 child.meta.hidden：无 adminPerm 时取 !checkPathExistence(role, route[i].path, path)，这一静态隐藏标记会被重算结果覆盖——后端 res.path 下发该菜单路径时 hidden=false、左侧菜单显示，未下发时 hidden=true 隐藏
- 该显隐只影响左侧导航渲染，不参与路由注册与 URL 直达判定；本路由不在 permission.js 第 105–111 行的硬编码隐藏名单内，也无其他硬编码隐藏覆盖

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 需要登录：不在 permission.js 第 135 行 whiteList（/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）内；缺少 shId / adminId / Authorization 任一时 beforeEach 直接 next({ path: '/login', query })
- 登录后动态路由经 router.addRoutes 全量注册（permission.js#L116-L117），beforeEach 只在 to.matched 命中 meta.adminPerm 时按当前管理员级别拦截并重定向 /dashboard/home；本路由没有 meta.adminPerm、physicalRoutePruningGates 为空，后端菜单路径只影响左侧菜单显隐，不存在按后端菜单路径过滤 URL 直达的逻辑

### 2.3 页内控件门控（`uiElementGuards`）
- 试卷切换下拉仅在 paperList.length > 1 时渲染：v-if="paperList.length > 1"，v-model="paperId"（el-option 的 :value 为 p.id），@change="onPaperChange"（src/views/column/skillExam/skillExamScoreDetail.vue#L17-L20）
- 汇总区在 scoreStatus === 3 时显示「已弃考」，否则显示「已考评试题：{{ scoredPageCount }}/{{ pageList.length }}」；「及格线：{{ currentPaper.passScore }}」仅在 currentPaper.passScore != null 时显示
- 「修改评分」按钮仅在 scoreStatus !== 3 && editingPageId !== String(p.id) 时渲染，点击为 @click.stop="startEdit(p.id)"（阻止冒泡到折叠面板标题）
- 评分项组件 form-list 的 :disabled="editingPageId !== String(p.id)"：只有该题进入编辑态才可编辑；:key="`${p.id}_${formKey}_${editingPageId === String(p.id) ? 'edit' : 'view'}`" 使编辑/退出编辑时组件按新状态重建
- 「提交」「取消」按钮仅在 editingPageId === String(p.id) 时渲染；提交按钮带 v-prevent-re-click 与 :loading="submittingPageId === String(p.id)"
- 某题的 pageFieldMap[String(p.id)] 为空数组时不渲染 form-list，正文显示「暂无评分项」；整页在 !loading && !pageList.length 时显示 el-empty「暂无考卷试题」

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 4 条 xhy-api 后端接口契约（paper/list、paper/pages、score/list、score/modify），均需经 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；全局 Axios 自动注入 shId 并附加 sign / signTimeStamp 的 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 读取 this.$route.query：examId = q.examId || ''、examUserId = q.examUserId || ''、username = q.username || ''、admissionNo = q.admissionNo || ''、idCard = q.idCard || ''、examTitle = q.title || ''、paperId = q.paperId || ''，随后立即调用 this.init()。；结果：考生信息与批次/试卷上下文就绪；是否继续初始化取决于 examId 与 examUserId 是否都非空。 （证据：`src/views/column/skillExam/skillExamScoreDetail.vue#L145-L155`）
2. **[created]** 条件：仅在 examId 与 examUserId 均非空时（否则 warning「缺少考生参数」并 return this.goBack()） → init() 置 loading = true，await GET /admin/skillExam/paper/list（examId: this.examId、shId: this.$getShId()）取该批次考卷列表；errno !== 0 时 warning(paperRes.errmsg) 后 return，paperList 为空 warning「暂无考卷」后 return；否则在 paperId 缺失或不在列表中时回退 paperList[0].id，定位 currentPaper，再 await this.loadPaperFormAndScores()。（覆盖 `callId`: column__skillExamScoreDetail__c001__skillExamPaperList）；结果：确定当前查看的考卷（paperId / currentPaper），并决定是否存在可切换的试卷下拉；finally 中 loading 复位。 （证据：`src/views/column/skillExam/skillExamScoreDetail.vue#L277-L296`）
3. **[created]** 条件：仅在 init 通过「paperList 非空」校验后（与上一步 await 串行） → loadPaperFormAndScores 第一步 await GET /admin/skillExam/paper/pages（shId: this.$getShId()、paperId: this.paperId、examUserId: this.examUserId）；errno !== 0 时 warning(pageRes.errmsg) 后 return；成功则写 scoreStatus = data.scoreStatus（== null 时为 null）、用 data.paperTitle / data.passScore / data.fullScore / data.formId 合并进 currentPaper，并把 data.pages 写入 pageList、逐页用 normalizeScoreField 归一化 p.fields 生成 pageFieldMap，最后把 activeNames 置 []（进入明细默认全部收起）。（覆盖 `callId`: column__skillExamScoreDetail__c002__skillExamPaperPages）；结果：渲染试题折叠面板与每题评分项 form-list（字段被强制 editable: false 且选项 d: true，即只读展示），并确定弃考/已考评/待考评状态。 （证据：`src/views/column/skillExam/skillExamScoreDetail.vue#L313-L342`, `src/views/column/skillExam/skillExamScoreDetail.vue#L173-L207`）
4. **[created]** 条件：仅在 paper/pages 成功返回后（同一 loadPaperFormAndScores 内第二个 await，串行依赖 paperId） → 以 shId、examUserId、paperId 请求 GET /admin/skillExam/score/list；该请求被 try/catch 包裹，errno === 0 时按 s.fieldId 建索引 map 并写 this.scoreMap，errno !== 0 时静默跳过，抛异常时仅 console.error('load score list failed:', e)。（覆盖 `callId`: column__skillExamScoreDetail__c003__skillExamScoreList）；结果：历史得分回填到各评分字段，驱动「已考评试题数 / 总得分 / 各题合计得分」的计算；失败不阻断页面渲染。 （证据：`src/views/column/skillExam/skillExamScoreDetail.vue#L344-L359`）

## 四、用户核心交互流

### 切换考卷（同一考生多张试卷时）（`flow_switch_paper`）
- **触发入口**：`试卷下拉选择框（el-select）` / `@change="onPaperChange"`（`src/views/column/skillExam/skillExamScoreDetail.vue#L17-L20`）
- **前置条件**：paperList.length > 1，否则下拉不渲染（v-if）；切换试卷会丢弃当前编辑态：editingPageId 清空、livePageScoreMap 清空
  1. 条件：无条件 → onPaperChange(id) 先定位 currentPaper，随后清空 pageFieldMap、置 editingPageId = ''、清空 livePageScoreMap、formKey += 1，loading = true 后 await this.loadPaperFormAndScores() 重新拉取该试卷的 paper/pages 与 score/list。（`callId`: column__skillExamScoreDetail__c002__skillExamPaperPages, column__skillExamScoreDetail__c003__skillExamScoreList） → 结果：试题列表、得分、弃考状态与及格线全部切换为新试卷数据；未提交的编辑内容被丢弃。 （`src/views/column/skillExam/skillExamScoreDetail.vue#L298-L311`）

### 对某道试题进入「修改评分」编辑态（`flow_start_edit_page`）
- **触发入口**：`修改评分` / `@click.stop="startEdit(p.id)"`（`src/views/column/skillExam/skillExamScoreDetail.vue#L53-L54`）
- **前置条件**：scoreStatus !== 3（已弃考时按钮不渲染，startEdit 内 if (this.scoreStatus === 3) return 再兜底一次）；editingPageId !== String(p.id)（同一题已在编辑态时不显示该按钮）
  1. 条件：无条件（未弃考） → startEdit(pageId) 置 editingPageId = String(pageId)、清空 livePageScoreMap，把该页 pageFieldMap 中所有字段经 unlockScoreField 映射为 editable: true 且 option 每项 d: false（解除只读与选项置灰），若该页未在 activeNames 中则追加（自动展开面板）。 → 结果：该题 form-list 由只读转为可编辑（:disabled 变 false 并因 :key 变化重建），面板展开，出现「提交」「取消」按钮。 （`src/views/column/skillExam/skillExamScoreDetail.vue#L368-L391`, `src/views/column/skillExam/skillExamScoreDetail.vue#L60-L74`）

### 编辑态勾选评分项时实时预览合计得分（`flow_live_score_preview`）
- **触发入口**：`form-list 评分项选项变化（无独立按钮）` / `@changeConfigList="fields => onPageAnswerChange(p.id, fields)"`（`src/views/column/skillExam/skillExamScoreDetail.vue#L60-L67`）
- **前置条件**：仅当 this.editingPageId === String(pageId) 时处理，只读态直接 return；该页字段中存在 bzType === 'score' 的评分字段，否则 return；计算值与此前相同则不再写入，避免无谓渲染
  1. 条件：仅在编辑态且存在评分字段时 → onPageAnswerChange 过滤 bzType === 'score' 的字段，用 FormUtils.calcScoreFieldScore 逐项算分求和，再经 FormUtils.clampPageScore(this.findPage(pageId), sum) 裁剪到该页 scoreMin / scoreLimit 并四舍五入两位小数，$set 写入 livePageScoreMap[pageId]；pageScoreText 与 computed totalScoreText 在编辑态优先取该实时分。 → 结果：题目标题「合计得分」与顶部「总得分」随勾选即时变化，但未点「提交」前不落库、也不改变已在 scoreMap 中的历史得分。 （`src/views/column/skillExam/skillExamScoreDetail.vue#L229-L239`, `src/views/column/skillExam/skillExamScoreDetail.vue#L209-L222`, `src/views/column/skillExam/skillExamScoreDetail.vue#L132-L142`）

### 提交单道试题的修改评分（`flow_submit_page_score`）
- **触发入口**：`提交` / `@click="submitPage(p)"`（`src/views/column/skillExam/skillExamScoreDetail.vue#L70-L72`）
- **前置条件**：editingPageId === String(p.id)，即该题处于编辑态（按钮才会渲染）；该题 form-list 已渲染且能取到实例，否则 warning「请先展开该试题」；form-list.getAnswer() 返回的 raw.status 不能是 -1（校验未通过时中止提交）；提交按钮带 v-prevent-re-click，重复点击会被拦截
  1. 条件：无条件（取得 formRef 后） → submitPage(page) 先 pageId = String(page.id)，用 getFormRef(page.id) 取 ref 'scoreForm_' + id（数组取首项）；取不到提示「请先展开该试题」并 return；再 await formRef.getAnswer()，raw && raw.status === -1 时直接 return，answers = (raw && raw.status === 1 ? raw.data : []) || []，并置 submittingPageId = pageId 触发按钮 loading。 → 结果：收集到该题当前答案数组，进入提交请求阶段。 （`src/views/column/skillExam/skillExamScoreDetail.vue#L399-L406`, `src/components/xhyForm/formList.vue#L2109`）
  2. 条件：无条件 → 以 shId、paperId: this.paperId、examUserId: this.examUserId、pageId: page.id、answers 作为 JSON body POST /admin/skillExam/score/modify；errno !== 0 时 warning(res.errmsg) 并 return（保留编辑态），成功则 success「修改成功」，await this.loadPaperFormAndScores() 先刷新最新评分与状态，再退出编辑态（editingPageId = ''、清空 livePageScoreMap、formKey += 1 重建 form-list）。（`callId`: column__skillExamScoreDetail__c004__skillExamScoreModify） → 结果：该题评分落库，页面以最新 paper/pages 与 score/list 数据重建，合计得分/已考评状态同步更新；finally 中 submittingPageId 复位。 （`src/views/column/skillExam/skillExamScoreDetail.vue#L406-L424`）

### 取消某道试题的修改评分（`flow_cancel_edit_page`）
- **触发入口**：`取消` / `@click="cancelEdit"`（`src/views/column/skillExam/skillExamScoreDetail.vue#L73`）
- **前置条件**：editingPageId === String(p.id)（按钮仅在该题编辑态渲染）
  1. 条件：无条件 → cancelEdit 置 editingPageId = ''、清空 livePageScoreMap、formKey += 1，使 form-list 按原始只读数据与 view 态 :key 重建。 → 结果：放弃本次未提交的选项改动，该题回到只读展示与历史得分。 （`src/views/column/skillExam/skillExamScoreDetail.vue#L393-L397`）

### 返回职业技能认定成绩列表（`flow_back_to_score_list`）
- **触发入口**：`返回` / `@click="goBack"`（`src/views/column/skillExam/skillExamScoreDetail.vue#L5`）
  1. 条件：无条件 → goBack 执行 this.$router.push({ path: '/column/skillExamScoreList', query: { id: this.examId, title: this.examTitle } })。 → 结果：回到该批次的成绩列表页（query 携带批次 id 与批次名称）。 （`src/views/column/skillExam/skillExamScoreDetail.vue#L158-L166`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `column__skillExamScoreDetail__c001__skillExamPaperList` | 初始化/加载 | `GET /admin/skillExam/paper/list` | `3e4f1c17b8d5a7ea491452ef64b7cf641c6f0bfae21c044b467193a64777e2ad` | if (!this.examId \|\| !this.examUserId) { this.$message.warning('缺少考生参数') return this.goBack() } | `src/views/column/skillExam/skillExamScoreDetail.vue#L284` |
| `column__skillExamScoreDetail__c002__skillExamPaperPages` | loadPaperFormAndScores | `GET /admin/skillExam/paper/pages` | `02bdd1497df6a14e4aa301be51bd7fd87174a41d7c98a6359a9505ed39a7c738` | - | `src/views/column/skillExam/skillExamScoreDetail.vue#L314-L318` |
| `column__skillExamScoreDetail__c003__skillExamScoreList` | loadPaperFormAndScores | `GET /admin/skillExam/score/list` | `d99b5d66c6ef608be2499c481cacf3242e26fd04b00bdbb57bf8eba4f6f9dc9e` | - | `src/views/column/skillExam/skillExamScoreDetail.vue#L345-L349` |
| `column__skillExamScoreDetail__c004__skillExamScoreModify` | 提交 | `POST /admin/skillExam/score/modify` | `06da4f3b261f9754eb6c5a52a9aec8415af1e39b04daa5a85c6bb9afdca8d2a0` | if (raw && raw.status === -1) return | `src/views/column/skillExam/skillExamScoreDetail.vue#L408-L414` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `column__skillExamScoreDetail__c002__skillExamPaperPages` | `data.scoreStatus` | `scoreStatus` | 是 | - | `src/views/column/skillExam/skillExamScoreDetail.vue#L322` |
| `column__skillExamScoreDetail__c002__skillExamPaperPages` | `data.paperTitle` | `paperTitle` | 是 | - | `src/views/column/skillExam/skillExamScoreDetail.vue#L323` |
| `column__skillExamScoreDetail__c002__skillExamPaperPages` | `data.paperTitle` | `paperTitle` | 是 | - | `src/views/column/skillExam/skillExamScoreDetail.vue#L326` |
| `column__skillExamScoreDetail__c002__skillExamPaperPages` | `data.passScore` | `passScore` | 是 | - | `src/views/column/skillExam/skillExamScoreDetail.vue#L327` |
| `column__skillExamScoreDetail__c002__skillExamPaperPages` | `data.fullScore` | `fullScore` | 是 | - | `src/views/column/skillExam/skillExamScoreDetail.vue#L328` |
| `column__skillExamScoreDetail__c002__skillExamPaperPages` | `data.formId` | `formId` | 是 | - | `src/views/column/skillExam/skillExamScoreDetail.vue#L329` |
| `column__skillExamScoreDetail__c002__skillExamPaperPages` | `data.pages` | `pages` | 是 | - | `src/views/column/skillExam/skillExamScoreDetail.vue#L333` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__formList`（`src/components/xhyForm/formList.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `column__skillExamScoreList`（参数：id, title，`src/views/column/skillExam/skillExamScoreDetail.vue#L159-L165`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyForm__formList`：每道试题正文挂载共享评分表单组件 form-list（:form-list-data="pageFieldMap[String(p.id)]"、:disabled="editingPageId !== String(p.id)"、:ref="'scoreForm_' + p.id"、:key 含 formKey 与编辑态、@changeConfigList 回传答案变化）；本页只做字段归一化（normalizeScoreField / unlockScoreField）与得分汇总，字段渲染、答案采集与 getAnswer 校验由该组件承担（其内部涉及 19 个接口）。（`src/views/column/skillExam/skillExamScoreDetail.vue#L60-L67`, `src/views/column/skillExam/skillExamScoreDetail.vue#L173-L207`）
- **[api_mutation]** `/admin/skillExam/score/modify`：「提交」以 JSON body 提交单页评分（shId、paperId、examUserId、pageId、answers），是全页唯一的写操作；成功后重新拉取 paper/pages 与 score/list 以刷新只读数据。（`src/views/column/skillExam/skillExamScoreDetail.vue#L408-L421`）
- **[route_navigation]** `column__skillExamScoreList`：页头「返回」固定跳回 /column/skillExamScoreList（不是 router.go(-1)）；init 在缺少 examId / examUserId 时也会调用同一 goBack 自动回退成绩列表。（`src/views/column/skillExam/skillExamScoreDetail.vue#L158-L166`, `src/views/column/skillExam/skillExamScoreDetail.vue#L278-L281`）

- **边界/异常**：进入路由时 query 缺少 examId 或 examUserId → init 直接 this.$message.warning('缺少考生参数') 并 return this.goBack()，跳回 /column/skillExamScoreList，四个接口一个都不发。（`src/views/column/skillExam/skillExamScoreDetail.vue#L278-L281`）
- **边界/异常**：GET /admin/skillExam/paper/list 返回 errno !== 0 或 data 为空数组 → errno !== 0 时 warning(paperRes.errmsg) 后 return；为空时 warning「暂无考卷」后 return；pageList 保持空数组，页面显示 el-empty「暂无考卷试题」，不会继续请求 paper/pages 与 score/list。（`src/views/column/skillExam/skillExamScoreDetail.vue#L285-L287`, `src/views/column/skillExam/skillExamScoreDetail.vue#L32`）
- **边界/异常**：paper/list、paper/pages 或 score/modify 在网络或 HTTP 层 reject（区别于 HTTP 成功但 errno !== 0 的业务失败） → 本页相关 await 链都没有 catch：created 中未 await 的 this.init() 返回值被丢弃，await skillExamPaperList 抛出后是真正的未捕获 rejection（Vue.config.errorHandler 与 window error 监听都收不到，控制台可见 Unhandled Promise Rejection；finally 仍把 loading 复位，paperList 保持空数组、不再发 paper/pages 与 score/list）；onPaperChange 的 try/finally 与 loadPaperFormAndScores 首个 await 同样无 catch，换卷时 reject 由 Vue 事件处理器兜底转给全局 errorHandler 上报、页面不提示，只复位 loading，停在「pageList 仍是旧试卷、已清空的 pageFieldMap 使各题显示暂无评分项」的中间态；submitPage 成功后 await this.loadPaperFormAndScores() 若 reject，则不执行退出编辑态（editingPageId / livePageScoreMap / formKey 均不重置），finally 只复位 submittingPageId，错误同样经全局 errorHandler 上报。一般网络 / HTTP 错误提示由全局 Axios 响应拦截器给出（「后台不能连接，请检查网络或联系协会易系统管理员」，401 / 556 走登录过期流程）；score/list 单独被 try/catch 包裹，其 reject 只 console.error。（`src/views/column/skillExam/skillExamScoreDetail.vue#L277-L296`, `src/views/column/skillExam/skillExamScoreDetail.vue#L298-L311`, `src/views/column/skillExam/skillExamScoreDetail.vue#L313-L319`, `src/views/column/skillExam/skillExamScoreDetail.vue#L406-L424`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：query.paperId 不在 paperList 中（或为空、为 null） → if (!this.paperId || !this.paperList.some(p => String(p.id) === String(this.paperId))) 成立时回退 this.paperId = this.paperList[0].id，currentPaper 取匹配项或 paperList[0]。（`src/views/column/skillExam/skillExamScoreDetail.vue#L288-L291`）
- **边界/异常**：scoreStatus === 3（已弃考） → 汇总区显示「已弃考」（不再显示已考评题数），各题与总分固定为 0（pageScoreText、totalScoreText 均先判断 scoreStatus === 3 返回 0，不再按页下限抬分），「修改评分」按钮不渲染且 startEdit 内二次 return；题目状态文案统一为「已弃考」且 class 为 abandon。（`src/views/column/skillExam/skillExamScoreDetail.vue#L23-L24`, `src/views/column/skillExam/skillExamScoreDetail.vue#L132-L134`, `src/views/column/skillExam/skillExamScoreDetail.vue#L209-L211`, `src/views/column/skillExam/skillExamScoreDetail.vue#L246-L254`, `src/views/column/skillExam/skillExamScoreDetail.vue#L368-L369`）
- **边界/异常**：GET /admin/skillExam/score/list 请求抛异常 → loadPaperFormAndScores 内 try/catch 只 console.error('load score list failed:', e)，scoreMap 保持空对象，页面继续渲染：各题合计得分与总得分均为 0；未弃考（scoreStatus !== 3）时题目状态显示「待考评」、已考评数统计为 0（scoreStatus === 3 时仍按弃考显示「已弃考」）。（`src/views/column/skillExam/skillExamScoreDetail.vue#L344-L359`）
- **边界/异常**：提交时该题 form-list 未挂载或已被销毁（例如该题 pageFieldMap 为空数组使 v-if 不成立；此时「修改评分」按钮仍可点，编辑态仍会出现「提交」「取消」） → getFormRef(page.id) 返回 undefined，warning「请先展开该试题」并 return，不发 score/modify。（`src/views/column/skillExam/skillExamScoreDetail.vue#L401-L402`, `src/views/column/skillExam/skillExamScoreDetail.vue#L61`, `src/views/column/skillExam/skillExamScoreDetail.vue#L70-L73`）
- **边界/异常**：form-list.getAnswer() 返回 status === -1（前端校验未通过） → submitPage 直接 return，不发 score/modify，也不退出编辑态，用户可修正后再次提交。（`src/views/column/skillExam/skillExamScoreDetail.vue#L403-L404`）
- **边界/异常**：提交过程中重复点击「提交」 → 按钮上的 v-prevent-re-click 指令拦截重复点击，同时 :loading="submittingPageId === String(p.id)" 在请求期间显示 loading，避免重复提交同一页答案。（`src/views/column/skillExam/skillExamScoreDetail.vue#L71-L72`）
- **边界/异常**：某道试题的 pageFieldMap[String(p.id)] 为空数组（后端未返回评分字段） → form-list 的 v-if="(pageFieldMap[String(p.id)] || []).length" 不成立，不挂载评分组件，正文显示「暂无评分项」；「修改评分」按钮的 v-if 只看 scoreStatus / editingPageId、不看字段数，仍可进入编辑态并出现「提交」「取消」，但点「提交」时 getFormRef 取不到实例，只会提示「请先展开该试题」。（`src/views/column/skillExam/skillExamScoreDetail.vue#L61`, `src/views/column/skillExam/skillExamScoreDetail.vue#L68`）
- **边界/异常**：切换试卷前已进入某题编辑态 → onPaperChange 会清空 pageFieldMap、editingPageId 与 livePageScoreMap 并 formKey += 1，未提交的选项改动被直接丢弃，且不弹二次确认。（`src/views/column/skillExam/skillExamScoreDetail.vue#L298-L305`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：评分项渲染与答案采集委托给共享组件 form-list（impactCertainty=conditional，仅在某题 pageFieldMap 非空时挂载）：其内部 19 个接口（getPhoneArea / regionList / showMemberInfo / people_member / userFields / getCompanyList / companyFields 等）、字段校验与 getAnswer 返回结构（status 1 成功、-1 校验失败）未在本页入口切片内展开，本页只消费 status 与 data。（`src/views/column/skillExam/skillExamScoreDetail.vue#L60-L67`, `src/components/xhyForm/formList.vue#L2109`）
- **[runtime_dependent]**（`refId=None`）：编辑态实时合计分依赖 FormUtils 的页上下限裁剪（clampPageScore 以每页 scoreMin / scoreLimit 为界，上限为 0 或空视为不封顶）与逐字段计分（calcScoreFieldScore 依 formParamLimit.scoreMin / scoreMax 与 scoreCalcType 走不同口径），具体数值取决于后端 paper/pages 返回的字段与页配置，前端仅做预览、最终以 score/list 回读为准。（`src/views/column/skillExam/skillExamScoreDetail.vue#L229-L238`, `src/utils/formUtils.js#L1136-L1181`）
- **[other]**（`refId=None`）：scoreStatus 取自 paper/pages 的 data.scoreStatus（源码注释：0 未开始、1 考评中、2 已完成、3 已弃考），但前端只用 === 3 区分弃考与「修改评分」按钮可见性，其余状态不再细分权限或提示。（`src/views/column/skillExam/skillExamScoreDetail.vue#L117-L118`, `src/views/column/skillExam/skillExamScoreDetail.vue#L322`）
