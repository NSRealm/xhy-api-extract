# `/column/skillExamSignList` — 平台版块 > 职业技能认定报名列表

- **`pageId`**：`column__skillExamSignList` · **菜单域**：`column` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/column/skillExam/skillExamSignList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2883-L2891`

## 一、页面概览

「职业技能认定报名列表」页（/column/skillExamSignList）位于「平台版块 -> 职业技能认定报名列表」，是某场职业技能认定考试的报名考生清单页，由考试列表页跳转进入并读取 URL 上的考试 ID 与考试名称。左侧菜单显隐由后端下发的菜单路径动态重算，与路由准入相互独立：本路由未列入 whiteList，登录后即可通过 URL 直达。页面主体是共享表格组件 xhy-table，支持关键字搜索、分页、查看考生答卷（共享组件 answer-vis）、单个删除与 Excel 批量导入考生；主要接口为 /admin/skillExam/candidate/list、/admin/skillExam/candidate/delete、/admin/signUp/getImportExcel、/admin/skillExam/candidate/import，点「返回」跳回考试列表页 column__skillExamList。

## 二、四层权限与入口约束

- **访问入口**：由「平台版块 -> 职业技能认定」下的考试列表页（/column/skillExamList）跳转进入并携带考试 ID 与考试名称两个 query；也可由已登录管理员直接在地址栏访问 /column/skillExamSignList。
- **URL 参数**：id=职业技能认定考试 ID：created 中读取 this.$route.query.id 写入 examId（缺省为空字符串），作为列表与导入接口的 examId 参数；title=页面左上角展示的考试名称：created 中读取 this.$route.query.title（缺省回退为「报名列表」），仅用于页面标题 :title 与文本渲染

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/column/skillExamSignList`） · 静态隐藏：`True`
- 静态路由（src/router/index.js L2883-L2891）声明了 meta.title 为「职业技能认定报名列表」与 meta.hidden: true，但没有配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内
- 左侧菜单显隐由 permission.js 的 getAddRoute 按后端返回的角色路径重算（L42-L44）：child.meta.hidden = !checkPathExistence(role, route[i].path, path)，后端下发 /column/skillExamSignList 时置为 false（菜单显示）、未下发时置为 true（菜单不展示）
- 上述计算只决定左侧导航是否渲染该菜单项，不参与路由注册与地址栏直达判定

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由未列入 src/permission.js 的 whiteList（L158），进入前先做登录态校验（L160-L168）：getShId()、getAdminId()、getAuthorization() 任一为空即 next({path: '/login', query}) 重定向登录页
- 登录后由 ChamberDetail 拉取协会详情并 router.addRoutes 全量注册动态路由，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截（L170-L178）；本路由未声明 adminPerm，因此没有管理员级别拦截，也没有按后端菜单路径做的直达拦截与物理路由裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部关键字输入框绑定 v-model.trim="keyword" 与 @input="debouncedSearch"（placeholder「姓名/手机/身份证/准考证号」），输入后经 300ms 防抖调用 search()
- 「导入考生」按钮无 v-if，但 openImport() 首行在 !this.suId 时直接 $message.warning('报名配置未就绪')，即导入入口的实际可用性取决于列表接口是否下发 suId
- 「下载导入模板」按钮同样受 downloadImportTemplate() 内 !this.suId 前置校验（提示「报名配置未就绪」后中止）
- 表格用 xhy-table 承载，v-loading="loading"、:data="list"、empty-text="暂无报名考生"；行内「查看」「删除」按钮无行级权限判断，删除由 onDelete 内 if (!row?.id) return 兜底
- 导入弹窗 el-dialog 仅在 importVis 为 true 时可见，:close-on-click-modal="false" 禁止点遮罩关闭，el-upload :limit="1"、accept=".xls,.xlsx"、:auto-upload="false" 限定单文件、仅 Excel 且不自动上传

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 4 条 xhy-api 后端接口契约（/admin/skillExam/candidate/list、/admin/skillExam/candidate/delete、/admin/signUp/getImportExcel、/admin/skillExam/candidate/import），均需经 Spring Security AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装会为 GET/POST 请求自动注入 shId / branchId 公共参数并附加 MD5 请求签名，但导入接口走 http.upload 的 multipart/form-data 分支，只带 Authorization 与页面显式 append 的 shId / examId，不附加 sign / signTimeStamp 头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 中先取 this.$route.query.id 写入 examId、取 this.$route.query.title（缺省「报名列表」）写入 title，随后不 await 地调用 getList()：组装 {shId: this.$getShId(), examId, page: 1, size: 10}，仅在 this.keyword 非空时追加 keyword 参数，再 await skillExamCandidateList(params) 请求考生列表。（覆盖 `callId`: column__skillExamSignList__c001__skillExamCandidateList）；结果：success 时写入 this.list = data.list || []、this.total = data.total || 0、this.formId = data.formId || ''、this.suId = data.suId || ''，xhy-table 渲染报名考生行，同级的 el-pagination 以 this.total 渲染分页总数；res.errno !== 0 时仅 $message.warning(res.errmsg) 后 return，不覆盖已有列表；finally 中把 loading 置回 false。 （证据：`src/views/column/skillExam/skillExamSignList.vue#L107-L111`, `src/views/column/skillExam/skillExamSignList.vue#L123-L143`, `src/views/column/skillExam/skillExamSignList.vue#L30-L33`）

## 四、用户核心交互流

### 关键字搜索与分页刷新报名考生列表（`flow_search_and_page`）
- **触发入口**：`关键字输入框（姓名/手机/身份证/准考证号）与底部分页组件` / `@input="debouncedSearch"；el-pagination @current-change="getList" @size-change="search"`（`src/views/column/skillExam/skillExamSignList.vue#L6-L7`, `src/views/column/skillExam/skillExamSignList.vue#L30-L33`）
- **前置条件**：examId 已由 URL query.id 带入（页面不会因为 examId 为空而拦截查询）；分页切换时 :current-page.sync / :page-size.sync 会先更新 page 或 size，再触发对应事件
  1. 条件：无条件 → 输入触发 debouncedSearch（debounce 300ms）→ search() 先把 this.page 置 1 再 getList()；点分页页码时 @current-change 直接绑 getList（沿用已同步的 page），改每页条数时 @size-change 绑 search（重置 page=1 后再 getList）；三条路径都重新调用 skillExamCandidateList 请求 /admin/skillExam/candidate/list。（`callId`: column__skillExamSignList__c001__skillExamCandidateList） → 结果：按新的关键字/页码/每页条数覆盖 this.list 与 this.total，表格回到第 1 页（搜索、改条数）或停留目标页（翻页）。 （`src/views/column/skillExam/skillExamSignList.vue#L114-L121`, `src/views/column/skillExam/skillExamSignList.vue#L30-L33`, `src/views/column/skillExam/skillExamSignList.vue#L123-L143`）

### 查看考生答卷（`flow_view_answer`）
- **触发入口**：`查看` / `@click="openAnswer(row)"`（`src/views/column/skillExam/skillExamSignList.vue#L23`）
- **前置条件**：表格已渲染出考生行（row.id 为该考生的报名记录 ID）；列表接口已返回 formId（openAnswer 直接用 this.formId 作为答卷表单 ID）
  1. 条件：仅在 this.$refs.answer 存在时（源码用可选链 this.$refs.answer?.getList 调用，无实例时静默跳过） → 调用共享组件 answer-vis 的 getList({recordId: row.id, formId: this.formId})；answer-vis 内部因 edit-form 为真先 await FormUtils.getFormPageList({formId, recordId}) 取表单分页（内部请求 /admin/form/pageWithAnswer），再置 answerVis = true 打开 el-dialog「详情」；由于 editForm 为真，弹窗渲染的是 edit-form-answer 可编辑字段区，模板中 v-if="!editForm" 的 xhy-answer 分支不渲染，getList 末尾 this.$refs?.xhyanswer?.getList(obj) 因实例不存在而短路为空操作、不会额外请求答案。 → 结果：弹出该考生的答卷详情弹窗（edit-form 可编辑模式，渲染 edit-form-answer 字段区）；弹窗关闭时触发 answer-vis 的 @close，回调父组件 getList() 重新拉取列表。 （`src/views/column/skillExam/skillExamSignList.vue#L35-L36`, `src/views/column/skillExam/skillExamSignList.vue#L145-L147`, `src/components/xhyForm/answerVis.vue#L89-L105`, `src/components/xhyForm/answerVis.vue#L5-L13`）

### 删除单个报名考生（`flow_delete_candidate`）
- **触发入口**：`删除` / `@click="onDelete(row)"`（`src/views/column/skillExam/skillExamSignList.vue#L24`）
- **前置条件**：row.id 非空（onDelete 首行 if (!row?.id) return 兜底，无 id 直接返回）；二次确认弹窗「确定删除「姓名」吗？删除后报名记录与评分将一并清除。」点击「确定」（type: 'warning'）
  1. 条件：仅在 $confirm 二次确认被确认后 → await skillExamCandidateDelete({shId: this.$getShId(), examId: this.examId, signUserId: row.id})，以 application/x-www-form-urlencoded 提交 POST /admin/skillExam/candidate/delete。（`callId`: column__skillExamSignList__c002__skillExamCandidateDelete） → 结果：res.errno !== 0 时 $message.warning(res.errmsg || '删除失败') 并终止流程；成功后 $message.success('删除成功')。 （`src/views/column/skillExam/skillExamSignList.vue#L153-L170`, `src/api/skillExam.js#L100-L103`）
  2. 条件：仅在删除接口 res.errno === 0 时 → 先判断 if (this.list.length === 1 && this.page > 1) this.page -= 1，再调用 getList() 重新请求 /admin/skillExam/candidate/list 刷新当前页。（`callId`: column__skillExamSignList__c001__skillExamCandidateList） → 结果：列表与总数同步刷新；删除的是本页最后一条且不在第 1 页时自动前移一页，避免停留在空页。 （`src/views/column/skillExam/skillExamSignList.vue#L167-L169`）

### 打开「导入考生」弹窗（`flow_open_import_dialog`）
- **触发入口**：`导入考生` / `@click="openImport"`（`src/views/column/skillExam/skillExamSignList.vue#L8`）
- **前置条件**：this.suId 非空（报名配置 ID，由列表接口下发）；否则提示「报名配置未就绪」且弹窗不打开
  1. 条件：仅在 this.suId 为真时 → 先 resetImportDialog() 把 importFile 置 null、importLoading 置 false，并在 $nextTick 中调用 this.$refs.importUpload.clearFiles() 清空上传列表；再置 importVis = true 打开「导入考生」el-dialog。 → 结果：弹窗展示导入须知（必含姓名、身份证、准考证）、「下载导入模板」入口与单文件上传控件；弹窗 @close 时再次执行 resetImportDialog 清理残留文件。 （`src/views/column/skillExam/skillExamSignList.vue#L38-L72`, `src/views/column/skillExam/skillExamSignList.vue#L173-L185`）

### 下载导入模板（`flow_download_template`）
- **触发入口**：`下载导入模板` / `@click="downloadImportTemplate"`（`src/views/column/skillExam/skillExamSignList.vue#L51`）
- **前置条件**：导入弹窗已打开；this.suId 非空，否则提示「报名配置未就绪」并中止（不发起请求）
  1. 条件：仅在 this.suId 为真时 → 调用 getImportExcel({shId: this.$getShId(), suId: this.suId})，以 query 形式 GET /admin/signUp/getImportExcel 获取与当前报名表单字段一致的 Excel 模板地址。（`callId`: column__skillExamSignList__c003__getImportExcel） → 结果：res.errno !== 0 时提示 res.errmsg || '模板获取失败'；res.data 为空时提示「未获取到模板地址」；否则执行 window.location.href = res.data 由浏览器直接下载模板文件。 （`src/views/column/skillExam/skillExamSignList.vue#L205-L215`）

### 上传 Excel 批量导入考生（`flow_import_candidates`）
- **触发入口**：`确定` / `@click="confirmImport"`（`src/views/column/skillExam/skillExamSignList.vue#L70`）
- **前置条件**：已在弹窗内通过 el-upload 选择文件（未选择时提示「请选择上传文件」并中止）；文件大小不超过 5MB：onImportFileChange 中 file.size > 5 * 1024 * 1024 时提示「文件大小不能超过5M！」并 clearFiles、importFile 置 null；同一时刻仅 1 个文件：超出 :limit="1" 时 onImportFileExceed 提示「只能上传一个文件！」
  1. 条件：仅在 this.importFile 非空时 → 取 this.importFile.raw || this.importFile 组装 FormData，依次 append('file', rawFile)、append('shId', this.$getShId())、append('examId', this.examId)，置 importLoading = true 后 await skillExamCandidateImport(formData)，以 multipart/form-data 提交 POST /admin/skillExam/candidate/import（http.upload，超时 18e4 毫秒）。（`callId`: column__skillExamSignList__c004__skillExamCandidateImport） → 结果：res.errno !== 0 时提示 res.errmsg || '导入失败' 并保留弹窗；成功后按 typeof count === 'number' 提示「成功导入 N 人」或「导入成功」，置 importVis = false 关闭弹窗；finally 中把 importLoading 置回 false。 （`src/views/column/skillExam/skillExamSignList.vue#L217-L236`, `src/api/skillExam.js#L94-L98`）
  2. 条件：仅在导入接口 res.errno === 0 时 → 调用 getList() 重新请求 /admin/skillExam/candidate/list。（`callId`: column__skillExamSignList__c001__skillExamCandidateList） → 结果：弹窗关闭后列表立即呈现新导入的考生与更新后的总数。 （`src/views/column/skillExam/skillExamSignList.vue#L232-L233`）

### 返回职业技能认定考试列表（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/column/skillExam/skillExamSignList.vue#L9`）
  1. 条件：无条件 → returnBack() 执行 this.$router.push({ path: '/column/skillExamList' }) 跳转回考试列表页。 → 结果：离开报名列表进入职业技能认定考试列表页（未携带 query，报名上下文不随跳转返回）。 （`src/views/column/skillExam/skillExamSignList.vue#L239-L241`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `column__skillExamSignList__c001__skillExamCandidateList` | 初始化/加载 | `GET /admin/skillExam/candidate/list` | `56451094baad166ad1f487bbcbc30fd9e7c0912145ddb27806d72dc30a77805e` | - | `src/views/column/skillExam/skillExamSignList.vue#L133` |
| `column__skillExamSignList__c002__skillExamCandidateDelete` | 删除 | `POST /admin/skillExam/candidate/delete` | `eab86f8998ce2314986e3a11261f7373f1239b7768933a3f8f04233ea1e1015d` | if (!row?.id) return | `src/views/column/skillExam/skillExamSignList.vue#L161-L165` |
| `column__skillExamSignList__c003__getImportExcel` | 下载导入模板 | `GET /admin/signUp/getImportExcel` | `2dd2c43a0b738f9162d508c4bc517419e407d1ac7920a6b2b0f299261ce46ad8` | if (!this.suId) return this.$message.warning('报名配置未就绪') | `src/views/column/skillExam/skillExamSignList.vue#L208-L211` |
| `column__skillExamSignList__c004__skillExamCandidateImport` | 确定 | `POST /admin/skillExam/candidate/import` | `0e7da3b09bdf84dbf981116d40e5cf78b88c8f68de85cf04d62bafab8f8b3d3f` | - | `src/views/column/skillExam/skillExamSignList.vue#L226` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `column__skillExamSignList__c001__skillExamCandidateList` | `data.list` | `list` | 是 | - | `src/views/column/skillExam/skillExamSignList.vue#L136` |
| `column__skillExamSignList__c001__skillExamCandidateList` | `data.total` | `total` | 是 | - | `src/views/column/skillExam/skillExamSignList.vue#L137` |
| `column__skillExamSignList__c001__skillExamCandidateList` | `data.formId` | `formId` | 是 | - | `src/views/column/skillExam/skillExamSignList.vue#L138` |
| `column__skillExamSignList__c001__skillExamCandidateList` | `data.suId` | `suId` | 是 | - | `src/views/column/skillExam/skillExamSignList.vue#L139` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
  - `comp__components__xhyForm__answerVis`（`src/components/xhyForm/answerVis.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `column__skillExamList`（参数：无，`src/views/column/skillExam/skillExamSignList.vue#L240`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyTable__xhyTable`：页面主体以共享表格组件 xhy-table 承载报名考生数据（#column 插槽内序号/姓名/手机号/身份证/准考证号/报名时间/操作 7 列），组件自身不含接口调用，数据与 loading 均由父组件下发。（`src/views/column/skillExam/skillExamSignList.vue#L13-L28`）
- **[shared_component_open]** `comp__components__xhyForm__answerVis`：「查看」通过 this.$refs.answer.getList({recordId, formId}) 唤起 answer-vis 弹窗（:form-id / edit-form / :editFieldApi="updateSingleFieldAnsSignUp" 三个 prop，弹窗内为 edit-form-answer 可编辑字段区、xhy-answer 分支不渲染）；该组件内部另行调用 FormUtils.getFormPageList 与 src/api/xhyForm.js#updateSingleFieldAns / savePageAnswers，本页已有 answerId 的字段保存实际走传入的 updateSingleFieldAnsSignUp（POST /admin/signUp/updateSingleFieldAns），均不属本页 apiCalls 契约；关闭时回调父组件 getList 刷新列表。（`src/views/column/skillExam/skillExamSignList.vue#L35-L36`, `src/components/xhyForm/answerVis.vue#L111-L123`, `src/components/xhyForm/answerVis.vue#L5-L13`）
- **[file_export]** `res.data（/admin/signUp/getImportExcel 返回的 Excel 模板下载地址）`：downloadImportTemplate 成功后执行 window.location.href = res.data，由浏览器直接下载导入模板，不落 Vuex/Storage。（`src/views/column/skillExam/skillExamSignList.vue#L214`）
- **[api_mutation]** `/admin/skillExam/candidate/delete`：删除报名考生，按二次确认文案与该方法的 JSDoc 注释「删除报名考生（同步清拓展记录与评分）」会连带清除该考生的报名记录与评分。（`src/views/column/skillExam/skillExamSignList.vue#L156`, `src/api/skillExam.js#L100-L103`, `src/views/column/skillExam/skillExamSignList.vue#L149-L152`）
- **[api_mutation]** `/admin/skillExam/candidate/import`：批量导入按接口注释会「创建用户 + 报名关联 + 表单答案」三类写入，属本页影响面最大的写操作。（`src/api/skillExam.js#L94-L98`）

- **边界/异常**：考生列表接口返回 res.errno !== 0 → getList 仅 $message.warning(res.errmsg) 后 return，不清空也不改动 this.list / this.total / this.formId / this.suId，页面保留上一次数据；finally 仍会把 loading 置回 false。（`src/views/column/skillExam/skillExamSignList.vue#L133-L142`）
- **边界/异常**：列表接口未下发 suId（报名配置未就绪） → 「导入考生」与「下载导入模板」都直接提示「报名配置未就绪」并中止，既不打开弹窗也不发起导入相关请求。（`src/views/column/skillExam/skillExamSignList.vue#L173-L177`, `src/views/column/skillExam/skillExamSignList.vue#L206-L207`）
- **边界/异常**：导入模板接口返回 res.data 为空 → 提示「未获取到模板地址」，不执行 window.location.href 跳转。（`src/views/column/skillExam/skillExamSignList.vue#L212-L214`）
- **边界/异常**：选择的导入文件超过 5MB → onImportFileChange 提示「文件大小不能超过5M！」，clearFiles() 清空上传列表并把 importFile 置 null 后 return false，文件不被接收。（`src/views/column/skillExam/skillExamSignList.vue#L187-L195`）
- **边界/异常**：用户取消删除二次确认（点「取消」或关闭 $confirm） → $confirm 的 .catch(() => {}) 静默吞掉，不发起删除请求、不提示、不刷新列表。（`src/views/column/skillExam/skillExamSignList.vue#L156-L170`）
- **边界/异常**：从无 query 的入口（收藏、手输地址）进入本页 → created 中 this.$route.query.id || '' 使 examId 为空字符串，title 回退为「报名列表」；getList 不做非空校验，仍以空 examId 请求列表接口，页面不会主动拦截或提示。（`src/views/column/skillExam/skillExamSignList.vue#L107-L111`, `src/views/column/skillExam/skillExamSignList.vue#L126-L133`）
- **边界/异常**：列表、导入模板、导入与查看答卷等后台请求在网络层失败（http.get / http.upload 在非 2xx 或网络异常时 reject；业务 errno 非 0 仍会 resolve 并按各方法的 warning 分支处理） → getList / downloadImportTemplate / confirmImport 都没有 catch 兜底：await 抛出后不再执行后续赋值、下载或成功提示（confirmImport 的 finally 仍把 importLoading 复位、弹窗保留），rejection 成为未捕获 Promise rejection（页面自身不额外提示，全局 Axios 响应拦截器会先弹「后台不能连接，请检查网络或联系协会易系统管理员」，401/556 走登录过期处理）；删除考生请求失败时该 rejection 被 onDelete 末尾的 .catch(() => {}) 静默吞掉，页面自身不提示、列表不刷新（网络错误提示同样由全局 Axios 拦截器弹出）；「查看」调用的 answer-vis.getList 同样未被 await/catch，组件内部 FormUtils.getFormPageList 失败时弹窗不打开且该 rejection 未捕获。（`src/views/column/skillExam/skillExamSignList.vue#L123-L143`, `src/views/column/skillExam/skillExamSignList.vue#L145-L147`, `src/views/column/skillExam/skillExamSignList.vue#L153-L170`, `src/views/column/skillExam/skillExamSignList.vue#L206-L215`, `src/views/column/skillExam/skillExamSignList.vue#L217-L236`, `src/plugins/axios.js#L177-L195`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：答卷查看与编辑的全部请求封装在共享组件 answer-vis 内部（FormUtils.getFormPageList、:editFieldApi 传入的 updateSingleFieldAnsSignUp、以及 src/api/xhyForm.js#updateSingleFieldAns / savePageAnswers），不属本页 apiCalls 契约；本页 edit-form 为真，模板中 xhy-answer 分支（v-if="!editForm"）不渲染，其 getList 不会被调用；页面仅通过 :form-id / edit-form / :editFieldApi 三个 prop 与 $refs.answer.getList 驱动，其内部交互细节未在本页入口切片中展开。（`src/views/column/skillExam/skillExamSignList.vue#L35-L36`, `src/components/xhyForm/answerVis.vue#L89-L123`, `src/components/xhyForm/answerVis.vue#L5-L13`）
- **[runtime_dependent]**（`refId=None`）：导入接口的返回形态由后端决定（res.data 为导入人数或其它结构），前端按 typeof count === 'number' 在「成功导入 N 人」与「导入成功」之间择优提示；大批量导入的实际耗时受 http.upload 的 18e4 毫秒超时约束。（`src/api/skillExam.js#L94-L98`, `src/views/column/skillExam/skillExamSignList.vue#L230-L231`）
- **[other]**（`refId=None`）：页面通过 $getShId()（src/main.js L53 挂载的全局方法）取协会 ID，其取值分支为顶层窗口读 localStorage.shId、consoleH5 iframe 读 localStorage.minaConsoleIframeShId、其它 iframe 返回 null；本页是否处于 iframe 由运行时容器决定。（`src/main.js#L53-L55`, `src/common/index.js#L43-L55`）
