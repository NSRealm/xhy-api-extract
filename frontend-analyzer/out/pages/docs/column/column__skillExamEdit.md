# `/column/skillExamEdit` — 平台版块 > 职业技能认定编辑

- **`pageId`**：`column__skillExamEdit` · **菜单域**：`column` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/column/skillExam/skillExamEdit.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2874-L2882`

## 一、页面概览

「职业技能认定编辑」页（/column/skillExamEdit，左侧菜单「平台版块 -> 职业技能认定编辑」）用于新建或编辑考试批次：批次信息 Tab 维护批次名称、考试时间与富文本考试内容，考卷设置 Tab 展示唯一考卷的满分/及格分并挂载打分表单 xhy-form，报名表单 Tab 在 signUpInfo.formId 存在时挂载报名表字段配置。created 只读取 this.$route.query.id，id 非空才 loadDetail；后两个 Tab 在 id 为空时被 :disabled="!id" 禁用。核心写操作是「确定」按 id 分流调用 update / add（新建成功后 replace 到带新 id 的本路由并切到考卷设置）、及格分失焦保存、打分表单 fields-updated 后自动汇总满分落库，以及「一键校验」，「返回」则 push 到 /column/skillExamList。左侧菜单显隐由 permission.js 第 42–44 行按后端菜单路径重算，路由要求登录但不按菜单路径拦截 URL 直达。

## 二、四层权限与入口约束

- **访问入口**：由「平台版块 -> 职业技能认定」列表页 /column/skillExamList 点「添加批次」/「编辑」跳入：handleAdd 与 handleEdit 分别 push /column/skillExamEdit（不带 query，新建）与 /column/skillExamEdit?id=批次ID（query 键为 id，编辑）；路由表声明 staticHidden，登录管理员也可直接在地址栏访问该路径。
- **URL 参数**：id=考试批次 ID（this.$route.query.id，第 168 行）；为空字符串表示新建批次

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/column/skillExamEdit`） · 静态隐藏：`True`
- 路由表静态声明了 meta.hidden: true（src/router/index.js#L2874-L2882），未配置 meta.adminPerm
- 左侧菜单最终显隐由 permission.js 第 42–44 行按后端返回的 role 重算：无 meta.adminPerm 时 child.meta.hidden = !checkPathExistence(role, route[i].path, path)，静态 hidden 标记在该分支被重算覆盖——后端返回该菜单路径时菜单项出现、未返回时隐藏；该重算只作用于左侧导航，不影响路由注册

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 数组内：permission.js 第 158 行先放行 whiteList，随后第 160–168 行在缺少 getShId() / getAdminId() / getAuthorization() 时 next({path: '/login', query}) 重定向，因此本路由必须登录后访问
- 登录后 loadChamberRoutes() 通过 router.addRoutes 把异步路由全量注册；beforeEach 只在第 173–176 行按 to.matched[].meta.adminPerm 做管理员级别拦截，本路由没有 adminPerm，因此不按 res.path 拦截 URL 直达

### 2.3 页内控件门控（`uiElementGuards`）
- 「考卷设置」与「报名表单」两个 Tab 在批次 ID 为空时禁用：el-tab-pane 以 :disabled="!id" 绑定（第 40 行、第 101 行）
- 「考卷设置」内容按加载状态三态渲染：paperLoaded && !currentPaper 时显示 el-empty「暂无考卷，请重新保存批次信息」；v-else-if="currentPaper" 时渲染打分表单面板；两者都不成立时该区域空白（第 43–44 行）
- 「满分」输入框只读回显：value 为 currentPaper.fullScore != null && currentPaper.fullScore !== '' ? currentPaper.fullScore : '-'，且 disabled；「及格分」输入框 v-model="passScoreDraft" 并在 @blur="savePassScore" 时保存（第 58–71 行）
- 及格分大于满分时在及格分旁显示告警图标与提示：v-if="isPassScoreExceedFull(currentPaper)"，tooltip 文案「及格分不可大于满分！」（第 72–78 行）
- 「一键校验」按钮位于 v-else-if="currentPaper" 分支内（第 80–82 行），考卷未加载时整块不渲染
- 「报名表单」Tab 内 xhy-form 仅在 v-if="signUpInfo.formId" 成立时挂载（第 104 行），并传入 :isRefField="true" 与 :requiredDisabledFields="['username', 'idCard', 'admissionNo']"

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 6 个调用点（去重后 5 条路由）均命中 xhy-api 后端契约，受 Spring Security AuthenticationFilter + TokenAuthenticationManager 的 Bearer Token 校验；全局 Axios 封装自动注入 shId（本页显式传 $getShId()）并计算 MD5 签名与 signTimeStamp 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 先执行 this.id = this.$route.query.id || ''（空字符串即新建），data 中 activeTab 初值为 'info'；后两个 Tab 的可用性由该 id 决定。组件未使用 watch / activated，地址 query 变化不会重新执行 created。；结果：确定进入编辑（id 非空）还是新建（id 为空）模式；新建时考卷设置、报名表单两个 Tab 处于禁用状态。 （证据：`src/views/column/skillExam/skillExamEdit.vue#L167-L170`, `src/views/column/skillExam/skillExamEdit.vue#L146`, `src/views/column/skillExam/skillExamEdit.vue#L40`）
2. **[created]** 条件：仅在 this.id 非空时（第 169 行 if (this.id)） → 调用 loadDetail()：以 {id: this.id, shId: this.$getShId()} 请求考试批次详情，回填 formObj（id/title/examContent/examStartTime/examEndTime/publishStatus）、examTimeRange = [examStartTime, examEndTime].filter(Boolean)、signUpInfo = data.signUpInfo || {}。（覆盖 `callId`: column__skillExamEdit__c001__skillExamDetail）；结果：批次信息 Tab 完成回填；报名表单 Tab 在 signUpInfo.formId 非空时才挂载 xhy-form。errno!==0 时 $message.warning(res.errmsg) 并中断，页面停留在空白表单。 （证据：`src/views/column/skillExam/skillExamEdit.vue#L169`, `src/views/column/skillExam/skillExamEdit.vue#L179-L193`, `src/views/column/skillExam/skillExamEdit.vue#L103-L110`）

## 四、用户核心交互流

### 编辑富文本考试内容（`flow_edit_exam_content`）
- **触发入口**：`点击编辑` / `@click="openContentEditor"`（`src/views/column/skillExam/skillExamEdit.vue#L22`）
- **前置条件**：位于「批次信息」Tab 的「考试内容」表单项；抽屉内的编辑内容只在点抽屉「确定」后写回，取消不写回
  1. 条件：无条件 → openContentEditor()：把 formObj.examContent 复制到 contentEditor.content，并把 contentEditor.visible 置 true，打开共享抽屉 RichTextDrawer（title「考试内容」，:size="840"，:editor-height="580"）。 → 结果：弹出富文本编辑抽屉，初始内容为当前考试内容。 （`src/views/column/skillExam/skillExamEdit.vue#L23-L31`, `src/views/column/skillExam/skillExamEdit.vue#L209-L212`）
  2. 条件：仅在抽屉抛出 @confirm 时 → confirmContentEditor()：把 contentEditor.content || '' 写回 formObj.examContent 并关闭抽屉。 → 结果：考试内容更新到表单，随「确定」一并作为 examContent 提交。 （`src/views/column/skillExam/skillExamEdit.vue#L216-L219`）
  3. 条件：仅在抽屉抛出 @cancel 时 → cancelContentEditor()：只把 contentEditor.visible 置 false，不写回内容。 → 结果：本次编辑丢弃，formObj.examContent 保持原值。 （`src/views/column/skillExam/skillExamEdit.vue#L213-L215`）

### 确定：保存批次信息（更新或新建）（`flow_confirm_update`）
- **触发入口**：`确定` / `@click="confirmUpdate()"`（`src/views/column/skillExam/skillExamEdit.vue#L35`）
- **前置条件**：批次名称必填：第 222 行 if (!this.formObj.title) return this.$message.warning('请填写批次名称')；按钮带 v-prevent-re-click，点击后 1000ms 内禁用，防重复提交
  1. 条件：无条件 → 校验批次名称后组装 params：shId、title、examContent || ''、examStartTime / examEndTime（从 examTimeRange 解构首尾值，缺失为 null）。 → 结果：得到提交参数；this.id 是否非空决定走更新还是新增分支。 （`src/views/column/skillExam/skillExamEdit.vue#L221-L230`）
  2. 条件：仅在 this.id 非空时（第 231 行 if (this.id)） → params.id = this.id 后 await skillExamUpdate(params) 提交更新（POST /admin/skillExam/update，application/json）。（`callId`: column__skillExamEdit__c003__skillExamUpdate） → 结果：按 errno 用 $message.success / $message.warning 显示 res.errmsg（兜底「保存成功」/「保存失败」）；errno===0 时再 await loadDetail() 刷新详情，且若 paperLoaded 为真则先置 false 再 await loadPapers() 重新拉考卷，以同步可能已改名的考卷。 （`src/views/column/skillExam/skillExamEdit.vue#L231-L242`）
  3. 条件：仅在 this.id 为空、即新建批次时（第 243 行 else 分支） → await skillExamAdd(params) 新建批次（POST /admin/skillExam/add，application/json）。（`callId`: column__skillExamEdit__c004__skillExamAdd） → 结果：errno!==0 时 $message.warning(res.errmsg) 并 return；成功时提示「创建成功，可继续设置考卷」并把响应 data 存为 this.id。 （`src/views/column/skillExam/skillExamEdit.vue#L243-L247`）
  4. 条件：仅在新建成功（skillExamAdd errno===0）后 → this.$router.replace({path: '/column/skillExamEdit', query: {id: this.id}}) 把当前地址替换为带新 id 的本路由，随后 await loadDetail()、activeTab = 'paper'、await loadPapers()。 → 结果：地址栏变为 /column/skillExamEdit?id=新批次ID，页面切到「考卷设置」Tab 并加载新批次的考卷。 （`src/views/column/skillExam/skillExamEdit.vue#L247-L251`）

### 切换「考卷设置」加载打分表单（`flow_paper_tab_load`）
- **触发入口**：`考卷设置 Tab` / `@tab-click="onTabClick"`（`src/views/column/skillExam/skillExamEdit.vue#L3`）
- **前置条件**：当前批次 ID 非空（否则该 Tab 被 :disabled="!id" 禁用，无法点击）；paperLoaded 仍为 false，即本页首次进入该 Tab
  1. 条件：仅在 tab.name === 'paper' && this.id && !this.paperLoaded 成立时（第 174 行） → loadPapers()：以 {examId: this.id, shId: this.$getShId()} 请求考卷列表，取 list[0] 作为 currentPaper（历史多卷只取第一套），用 currentPaper.passScore 初始化 passScoreDraft（null/undefined 时为 ''），清空 scoreConfigPayload 并把 paperLoaded 置 true。（`callId`: column__skillExamEdit__c002__skillExamPaperList） → 结果：渲染「打分表单」面板；xhy-form 以 :key="'paper-form-' + currentPaper.id"、:form-id="String(currentPaper.formId || '')"、with-page、:use-to="3"、:score-page-check="true" 挂载，并监听 fields-updated。 （`src/views/column/skillExam/skillExamEdit.vue#L173-L177`, `src/views/column/skillExam/skillExamEdit.vue#L198-L207`, `src/views/column/skillExam/skillExamEdit.vue#L86-L95`）

### 打分表单变更后自动汇总并落库考卷满分（`flow_paper_full_score_sync`）
- **触发入口**：`打分表单字段变更事件` / `@fields-updated="payload => onPaperFieldsUpdated(currentPaper, payload)"`（`src/views/column/skillExam/skillExamEdit.vue#L86-L95`）
- **前置条件**：currentPaper 已加载且 currentPaper.id 非空；事件 payload.formId 与 currentPaper.formId 一致
  1. 条件：仅在 paperRow 及其 id 存在、且 String(paperRow.formId) === String(payload?.formId || '') 时（第 279–280 行） → onPaperFieldsUpdated 先把 payload 缓存到 scoreConfigPayload（供「一键校验」复用），再按页汇总 bzType === 'score' 字段的满分（FormUtils.calcScoreFieldMaxScore 求和后经 FormUtils.clampPageScore 裁剪到页 scoreMin/scoreLimit）得到整卷满分，交给 syncPaperFullScore。 → 结果：得到与打分表单同源的考卷满分；无页信息时退化为全部评分字段满分之和。 （`src/views/column/skillExam/skillExamEdit.vue#L278-L285`, `src/views/column/skillExam/skillExamEdit.vue#L343-L370`）
  2. 条件：仅在满分确实变化时（第 394 行 if (prev != null && prev === next) return 不成立） → syncPaperFullScore 先 this.$set(paperRow, 'fullScore', next) 本地回写，再 await skillExamPaperUpdate({id: paperRow.id, fullScore: next}) 落库（POST /admin/skillExam/paper/update）。（`callId`: column__skillExamEdit__c006__skillExamPaperUpdate） → 结果：考卷满分与打分表单配置保持一致；errno!==0 时 $message.warning(res.errmsg || '同步考卷满分失败')，本地 fullScore 不回滚。 （`src/views/column/skillExam/skillExamEdit.vue#L391-L404`）

### 编辑及格分并在失焦时保存（`flow_pass_score_save`）
- **触发入口**：`及格分输入框（失焦）` / `@blur="savePassScore"`（`src/views/column/skillExam/skillExamEdit.vue#L66-L71`）
- **前置条件**：currentPaper 已加载且 currentPaper.id 存在，否则直接 return；及格分草稿与当前值不同才发请求
  1. 条件：仅在 this.currentPaper?.id 存在时（第 259 行） → 读取 passScoreDraft（空串转 null）与 currentPaper.passScore（null 或 String）；若 String(next ?? '') === String(prev ?? '') 则直接 return，不发请求。 → 结果：及格分未改动时静默跳过。 （`src/views/column/skillExam/skillExamEdit.vue#L258-L262`）
  2. 条件：仅在及格分与当前值不同时 → 先 this.$set(this.currentPaper, 'passScore', next) 本地更新，再 await skillExamPaperUpdate({id: this.currentPaper.id, passScore: next}) 落库。（`callId`: column__skillExamEdit__c005__skillExamPaperUpdate） → 结果：保存成功无提示；errno!==0 时 $message.warning(res.errmsg || '保存及格分失败')。 （`src/views/column/skillExam/skillExamEdit.vue#L264-L271`）

### 一键校验打分表单配置（`flow_validate_score`）
- **触发入口**：`一键校验` / `@click="validateScoreConfig"`（`src/views/column/skillExam/skillExamEdit.vue#L81`）
- **前置条件**：「一键校验」按钮只在 v-else-if="currentPaper" 分支内渲染，故点入时 currentPaper 必非空——第 293 行 if (!this.currentPaper) return $message.warning('暂无考卷') 实际不可触达（防御性死分支）；打分表单已通过 fields-updated 下发过配置（scoreConfigPayload 非空），否则 $message.warning('打分表单尚未加载完成，请稍后重试')，这是唯一可触发的校验门槛
  1. 条件：仅在 scoreConfigPayload 非空时（第 294–295 行；第 293 行的 currentPaper 判空因按钮位于 v-else-if="currentPaper" 分支内而不可触达） → 按 payload.pages 逐页筛出 bzType === 'score' 的字段：比较「题目总分」（各字段 FormUtils.calcScoreFieldMaxScore 之和，round2 取两位小数）与页面 scoreLimit（为空或 0 视为不封顶、跳过），并对 scoreCalcType === 2 的减分项检查 formParamLimit.scoreMax 是否为空/缺失。 → 结果：无问题 $message.success('校验通过')；发现问题用 $alert（dangerouslyUseHTMLString）逐条列出「校验发现 N 处问题」，页名/题目名经 escapeHtml 转义。 （`src/views/column/skillExam/skillExamEdit.vue#L292-L330`）

### 返回职业技能认定列表（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/column/skillExam/skillExamEdit.vue#L36`）
- **前置条件**：按钮无 disabled / 无二次确认框
  1. 条件：无条件 → returnBack() 覆盖了 mixin 中的同名方法（mixin 版本为 this.$closeTagView() + this.$router.go(-1)），本页改为 this.$router.push({path: '/column/skillExamList'})。 → 结果：跳转到「职业技能认定」列表页 /column/skillExamList，当前编辑页的标签页不关闭、也不做浏览器历史回退。 （`src/views/column/skillExam/skillExamEdit.vue#L406-L408`, `src/common/mixin.js#L423-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `column__skillExamEdit__c001__skillExamDetail` | 初始化/加载 | `GET /admin/skillExam/detail` | `388396d10d8650cc04fd217b4beb5089d204d990ff5eaa27e426a29e1862062f` | - | `src/views/column/skillExam/skillExamEdit.vue#L180` |
| `column__skillExamEdit__c002__skillExamPaperList` | loadPapers | `GET /admin/skillExam/paper/list` | `3e4f1c17b8d5a7ea491452ef64b7cf641c6f0bfae21c044b467193a64777e2ad` | - | `src/views/column/skillExam/skillExamEdit.vue#L199` |
| `column__skillExamEdit__c003__skillExamUpdate` | 确定 | `POST /admin/skillExam/update` | `f546c956c0459beef08f777c8f2971f66eb89c9dd68af2dafef70b8153f9714a` | if (!this.formObj.title) return this.$message.warning('请填写批次名称') ; if (this.id) | `src/views/column/skillExam/skillExamEdit.vue#L233` |
| `column__skillExamEdit__c004__skillExamAdd` | 确定 | `POST /admin/skillExam/add` | `0826325726375b0efea2b587094a2ddaf66ad683f7756e9fa06287954b30bbd8` | if (!this.formObj.title) return this.$message.warning('请填写批次名称') ; else of if (this.id) | `src/views/column/skillExam/skillExamEdit.vue#L244` |
| `column__skillExamEdit__c005__skillExamPaperUpdate` | savePassScore | `POST /admin/skillExam/paper/update` | `4bbc92632335edcc2e325dcf195e661372c4db691cebe2a9a84e7131c64eda91` | if (String(next ?? '') === String(prev ?? '')) return | `src/views/column/skillExam/skillExamEdit.vue#L265-L268` |
| `column__skillExamEdit__c006__skillExamPaperUpdate` | syncPaperFullScore | `POST /admin/skillExam/paper/update` | `4bbc92632335edcc2e325dcf195e661372c4db691cebe2a9a84e7131c64eda91` | if (prev != null && prev === next) return | `src/views/column/skillExam/skillExamEdit.vue#L397-L400` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `column__skillExamEdit__c001__skillExamDetail` | `data.id` | `id` | 是 | - | `src/views/column/skillExam/skillExamEdit.vue#L184` |
| `column__skillExamEdit__c001__skillExamDetail` | `data.title` | `title` | 是 | - | `src/views/column/skillExam/skillExamEdit.vue#L185` |
| `column__skillExamEdit__c001__skillExamDetail` | `data.examContent` | `examContent` | 是 | - | `src/views/column/skillExam/skillExamEdit.vue#L186` |
| `column__skillExamEdit__c001__skillExamDetail` | `data.examStartTime` | `examStartTime` | 是 | - | `src/views/column/skillExam/skillExamEdit.vue#L187` |
| `column__skillExamEdit__c001__skillExamDetail` | `data.examEndTime` | `examEndTime` | 是 | - | `src/views/column/skillExam/skillExamEdit.vue#L188` |
| `column__skillExamEdit__c001__skillExamDetail` | `data.publishStatus` | `publishStatus` | 是 | - | `src/views/column/skillExam/skillExamEdit.vue#L189` |
| `column__skillExamEdit__c001__skillExamDetail` | `data.examStartTime` | `examStartTime` | 是 | - | `src/views/column/skillExam/skillExamEdit.vue#L191` |
| `column__skillExamEdit__c001__skillExamDetail` | `data.examEndTime` | `examEndTime` | 是 | - | `src/views/column/skillExam/skillExamEdit.vue#L191` |
| `column__skillExamEdit__c001__skillExamDetail` | `data.signUpInfo` | `signUpInfo` | 是 | - | `src/views/column/skillExam/skillExamEdit.vue#L192` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__util__RichTextDrawer`（`src/components/util/RichTextDrawer.vue`，确定性：`confirmed`）
  - `comp__components__xhyForm__xhyForm`（`src/components/xhyForm/xhyForm.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `replace` → `column__skillExamEdit`（参数：id，`src/views/column/skillExam/skillExamEdit.vue#L248`）
  - `push` → `column__skillExamList`（参数：无，`src/views/column/skillExam/skillExamEdit.vue#L407`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__util__RichTextDrawer`：「考试内容」通过共享抽屉 RichTextDrawer（title「考试内容」、size 840、editor-height 580）编辑，v-model 绑定 contentEditor.content，confirm 写回 formObj.examContent，cancel 只关闭抽屉。（`src/views/column/skillExam/skillExamEdit.vue#L23-L31`, `src/views/column/skillExam/skillExamEdit.vue#L209-L219`）
- **[shared_component_open]** `comp__components__xhyForm__xhyForm`：考卷设置 Tab 挂载打分表单 xhy-form（form-id 取 currentPaper.formId，with-page、use-to=3、score-page-check=true，key 随考卷 id 变化），报名表单 Tab 在 signUpInfo.formId 非空时挂载另一份 xhy-form（addfieldType=['user','expand']、isRefField、requiredDisabledFields 为 username/idCard/admissionNo）。（`src/views/column/skillExam/skillExamEdit.vue#L86-L95`, `src/views/column/skillExam/skillExamEdit.vue#L103-L110`）
- **[api_mutation]** `/admin/skillExam/paper/update`：打分表单字段变更后自动把汇总出的考卷满分落库，及格分失焦后也走同一接口按 id + passScore 更新考卷。（`src/views/column/skillExam/skillExamEdit.vue#L391-L404`, `src/views/column/skillExam/skillExamEdit.vue#L264-L271`）
- **[route_navigation]** `column__skillExamEdit（/column/skillExamEdit?id=新批次ID）`：新建批次成功后用 $router.replace 把当前地址替换为带新 id 的本路由，再拉详情、切到考卷设置 Tab。（`src/views/column/skillExam/skillExamEdit.vue#L247-L251`）
- **[route_navigation]** `column__skillExamList（/column/skillExamList）`：「返回」按钮 push 到职业技能认定列表页，覆盖 mixin 中基于 $router.go(-1) 的返回实现。（`src/views/column/skillExam/skillExamEdit.vue#L406-L408`, `src/common/mixin.js#L423-L426`）

- **边界/异常**：URL 不带 id（新建批次） → created 不调用 loadDetail，formObj 保持 data() 默认空值，examTimeRange 为空数组；「考卷设置」「报名表单」Tab 因 :disabled="!id" 不可点击，只有点「确定」新建成功后才获得 id 并自动进入考卷设置。（`src/views/column/skillExam/skillExamEdit.vue#L167-L170`, `src/views/column/skillExam/skillExamEdit.vue#L40`, `src/views/column/skillExam/skillExamEdit.vue#L101`）
- **边界/异常**：loadPapers 返回空列表 → currentPaper = list[0] || null、paperLoaded 置 true，进入 el-empty 空状态「暂无考卷，请重新保存批次信息」，不渲染打分表单与「一键校验」。（`src/views/column/skillExam/skillExamEdit.vue#L201-L206`, `src/views/column/skillExam/skillExamEdit.vue#L43`）
- **边界/异常**：批次名称为空字符串时点「确定」 → 第 222 行 if (!this.formObj.title) return this.$message.warning('请填写批次名称')，不发起 update / add。（`src/views/column/skillExam/skillExamEdit.vue#L221-L222`）
- **边界/异常**：更新接口返回 errno !== 0 → 提示 res.errmsg（兜底「保存失败」），不再执行 loadDetail / loadPapers 刷新，页面保留当前输入。（`src/views/column/skillExam/skillExamEdit.vue#L233-L242`）
- **边界/异常**：及格分留空后失焦 → passScoreDraft 为空串时 next = null，请求体为 {id, passScore: null}，即清空及格分（输入框 placeholder 说明「可空则只记分不判定通过」）。（`src/views/column/skillExam/skillExamEdit.vue#L260`, `src/views/column/skillExam/skillExamEdit.vue#L265-L268`, `src/views/column/skillExam/skillExamEdit.vue#L69`）
- **边界/异常**：满分同步接口失败（errno !== 0） → 本地 currentPaper.fullScore 已被 $set 为新值且不回滚，只 $message.warning(res.errmsg || '同步考卷满分失败')。（`src/views/column/skillExam/skillExamEdit.vue#L396-L403`）
- **边界/异常**：打分表单尚未下发配置就点「一键校验」 → $message.warning('打分表单尚未加载完成，请稍后重试')，不执行任何校验。（`src/views/column/skillExam/skillExamEdit.vue#L294-L295`）
- **边界/异常**：任一接口在 HTTP/网络层失败（Promise reject，而非返回 errno !== 0） → 全局 axios 响应拦截器先 ELEMENT.Message 提示「后台不能连接，请检查网络或联系协会易系统管理员」再 Promise.reject（401/556 改走登录过期处理），页面内 await 之后的 errno 提示与刷新都不执行：created 中的 loadDetail()、onTabClick 中的 loadPapers()、onPaperFieldsUpdated 里的 syncPaperFullScore() 均未被 await/捕获，成为未捕获 Promise rejection；模板事件触发的 async confirmUpdate（@click）/ savePassScore（@blur）的 rejection 由 Vue 交给全局 errorHandler（watchError.js 只记录上报 saveExceptionLog、不弹页面提示），confirmUpdate 中 loadDetail / loadPapers 与新建后的 router.replace 全部跳过。（`src/views/column/skillExam/skillExamEdit.vue#L167-L170`, `src/views/column/skillExam/skillExamEdit.vue#L173-L177`, `src/views/column/skillExam/skillExamEdit.vue#L221-L253`, `src/views/column/skillExam/skillExamEdit.vue#L278-L285`, `src/plugins/axios.js#L177-L196`, `src/watchError.js#L23-L40`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：考卷设置 Tab 与报名表单 Tab 的 xhy-form 内部逻辑（字段配置、25 个内部接口、打分字段校验等）未在本页切片展开；本页只依赖其 form-id 参数、fields-updated 事件下发的 fields/pages 配置与 formId 回传。（`src/views/column/skillExam/skillExamEdit.vue#L86-L95`, `src/views/column/skillExam/skillExamEdit.vue#L103-L110`）
- **[other]**（`refId=None`）：RichTextDrawer 抽屉内部编辑器实现（工具栏、上传等）未展开；本页仅以 v-model 双向绑定 contentEditor.content，并通过 confirm / cancel 事件决定是否写回 formObj.examContent。（`src/views/column/skillExam/skillExamEdit.vue#L23-L31`）
