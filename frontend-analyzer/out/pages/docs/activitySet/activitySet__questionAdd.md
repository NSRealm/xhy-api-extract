# `/activitySet/questionAdd` — 活动管理 > 编辑每日答题

- **`pageId`**：`activitySet__questionAdd` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/activity/dailyQuestion/questionAdd.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2376-L2383`

## 一、页面概览

该页面为「活动管理 / 编辑每日答题」新增与编辑配置页（`/activitySet/questionAdd`），左侧菜单显隐由后端 `res.path` 控制，路由守卫不按 `res.path` 拦截已登录用户的 URL 直达。首屏在 `created` 按需拉取每日答题详情（`GET /admin/dailyAnswer/detail`，编辑态带 `query.id` 时触发）、题库列表（`GET /admin/questionnaire/questionnaireList`）、证书列表（`GET /admin/cert/certList`）及省市区域树（Vuex 未命中时调用 `GET /admin/region/regionList`）；页面内嵌富文本编辑器 `comp__components__135Editor` 与题型分值设置弹窗 `comp__views__onlineTraining__exam__examScoreSetting`，支持表单校验后上传规则富文本至 COS 并动态提交新增或更新每日答题任务。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 编辑每日答题」（`/activitySet/questionAdd`），当后端菜单 `res.path` 包含该路径时在左侧导航显示，通常也由每日答题列表页点击新增或编辑（携带 `?id=<考试ID>`）跳转进入。
- **URL 参数**：`id`（query，可选）：每日答题任务 ID；存在时进入编辑模式并请求 `dailyAnswerDetail` 回填表单，同时将题型分值设置弹窗切换为只读模式（`readonly: Boolean(this.id)`）。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/questionAdd`） · 静态隐藏：`False`
- 静态路由未设置 `meta.hidden`，由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/activitySet/questionAdd` 动态决定左侧菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接通过 URL 访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 「获得证书」表单项及其右侧「去设置」按钮硬编码配置 `v-if="false"`，当前界面不渲染。
- 「题库」选择器与「题目设置」区域受 `v-show="form.bitSwitch !== 1"` 控制（首屏 `created` 固定将 `form.bitSwitch` 设为 `2`）。
- 题目设置「点击编辑」按钮受 `:disabled="!Boolean(questionnaireIds && questionnaireIds.length)"` 控制，未选择任何题库时禁用。
- 保存按钮绑定防重复点击指令 `v-prevent-re-click`。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：6 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 6 处前端调用点全部命中后端契约（共 6 条路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件将 `form.bitSwitch` 设为 `2` 并读取 `query.id`；仅当 `id` 存在时调用 `getDetail()` → 在编辑模式下调用 `dailyAnswerDetail({ examinationId: this.id, shId })` 拉取每日答题详情，经 `fullTask.getHtmlStr(res.description)` 解析 COS 富文本内容后回填 `form`、`questionnaireIds`（逗号拆分为数值数组）与 `rankRegion`。（覆盖 `callId`: activitySet__questionAdd__c003__dailyAnswerDetail）；结果：表单与富文本编辑器 `<Editor>` 回填历史配置，为后续 `getRegionCode()` 匹配省市级联值提供 `rankRegion`。 （证据：`src/views/activity/dailyQuestion/questionAdd.vue#L17`, `src/views/activity/dailyQuestion/questionAdd.vue#L147-L152`, `src/views/activity/dailyQuestion/questionAdd.vue#L213-L227`）
2. **[created]** 条件：无条件（若存在 `id`，需在 `getDetail()` 完成后触发） → 调用 `getBank()` 请求 `questionList`（`page=1, limit=1000000, shId, type=1`）拉取可用题库列表。（覆盖 `callId`: activitySet__questionAdd__c002__questionList）；结果：将 `res.data.list` 赋值给 `bankList` 供题库多选下拉框渲染。 （证据：`src/views/activity/dailyQuestion/questionAdd.vue#L153`, `src/views/activity/dailyQuestion/questionAdd.vue#L199-L210`）
3. **[created]** 条件：无条件 → 调用 `getCertList()` 请求 `certList({ shId })`，过滤掉 `templateId === -1` 的会员证书后按 `type === 2`（个人证书）与 `type === 1`（单位证书）组装级联选项。（覆盖 `callId`: activitySet__questionAdd__c006__certList）；结果：填充 `certList` 数据（尽管对应「获得证书」表单项在模板中被 `v-if="false"` 隐藏）。 （证据：`src/views/activity/dailyQuestion/questionAdd.vue#L154`, `src/views/activity/dailyQuestion/questionAdd.vue#L293-L318`）
4. **[created]** 条件：优先读取 Vuex `state.regionList`；仅当 `this.$store.state.regionList.length` 为 0 时请求后端 `regionList` → 执行 `await this.getRegionArr()`：缓存未命中时调用 `regionList({})` 并将返回数据 `commit('regionList', ...)` 写入 Vuex；随后深拷贝裁剪出省-市二级结构 `regionList`（删除第三级 `childrens`），再调用 `getRegionCode()` 按 `rankRegion` 反查并填充 `regionCodeArr`。（覆盖 `callId`: activitySet__questionAdd__c001__regionList）；结果：完成统计区域省市级联下拉选项加载与编辑态区域回显。 （证据：`src/views/activity/dailyQuestion/questionAdd.vue#L155-L198`）

## 四、用户核心交互流

### 打开题目与分值设置弹窗并保存题型配比（`edit_exam_score_setting`）
- **触发入口**：`点击编辑` / `@click="openExamScoreSetting(1)"`（`src/views/activity/dailyQuestion/questionAdd.vue#L66-L72`）
- **前置条件**：`form.bitSwitch !== 1` 且已至少选择一个题库（`Boolean(questionnaireIds && questionnaireIds.length)` 为 `true`）。
  1. 条件：点击「点击编辑」按钮时 → 通过 `this.$refs.examScoreSetting.Open(...)` 打开共享组件 `exam-score-setting`，传入 `id`、`readonly: Boolean(this.id)`、`questionnaireIds`、`examinationType: 1`、`creditProps.fullCredit` 与当前 `form.formalSettings`。 → 结果：展示题型数量与分值设置弹窗（编辑态为只读，新增态可修改）。 （`src/views/activity/dailyQuestion/questionAdd.vue#L91`, `src/views/activity/dailyQuestion/questionAdd.vue#L326-L338`）
  2. 条件：子组件触发 `@examSave="examScoreSettingSave"` 回调时 → 接收回调参数 `{ list }` 并覆盖写入 `this.form.formalSettings`。 → 结果：更新当前表单中待提交的正式题型分值配置 `formalSettings`。 （`src/views/activity/dailyQuestion/questionAdd.vue#L91`, `src/views/activity/dailyQuestion/questionAdd.vue#L340-L342`）

### 校验并保存每日答题配置（`save_daily_question`）
- **触发入口**：`保 存` / `@click="submit(1)"`（`src/views/activity/dailyQuestion/questionAdd.vue#L87`）
- **前置条件**：必须填写答题任务标题 `form.title`、正整数满分 `form.fullCredit`、正整数或 `-1` 的每日答题次数 `form.formalLimit`。；当 `form.bitSwitch === 2` 时必须至少选择一个正式题库 `questionnaireIds`。；必须选择市级统计区域 `regionCodeArr` 及非空答题规则 `form.description`。
  1. 条件：点击「保 存」后按顺序执行前端校验 → 校验标题、满分正则 `/^[1-9]\d*$/`、每日答题次数（正整数或 `-1`）、正式题库非空、统计区域非空与答题规则非空；随后使用 `completeSettings(formalSettings, [0, 1, 3, 6])` 补齐缺失题型默认项（`num=0, score=0`），并调用 `fullTask.setCosUrl(params.description)` 将富文本上传至 COS。 → 结果：构造出包含 `rankRegion`、`shId`、`publishStatus: 1`、补全后 `formalSettings` 及 COS 链接 `description` 的提交载荷。 （`src/views/activity/dailyQuestion/questionAdd.vue#L229-L265`, `src/views/activity/dailyQuestion/questionAdd.vue#L273-L290`）
  2. 条件：根据 `params.id` 是否存在动态选择 `updateExamination` 或 `createExamination` → 发起 JSON POST 请求至 `/admin/dailyAnswer/updateExamination`（编辑）或 `/admin/dailyAnswer/createExamination`（新增）。（`callId`: activitySet__questionAdd__c004__createExamination, activitySet__questionAdd__c005__updateExamination） → 结果：按 `res.errno === 0` 弹出成功或警告提示；成功时调用 `returnBack()` 关闭当前页签并返回上一页。 （`src/views/activity/dailyQuestion/questionAdd.vue#L260-L271`, `src/api/dailyAnswer.js#L3-L5`, `src/api/dailyAnswer.js#L28-L30`）

### 关闭页签并返回上一页（`return_to_previous_page`）
- **触发入口**：`返 回` / `@click="returnBack"`（`src/views/activity/dailyQuestion/questionAdd.vue#L88`）
- **前置条件**：无额外门禁。
  1. 条件：点击「返 回」按钮时 → 调用局部 `mixin.js` 提供的 `returnBack()`，依次执行 `this.$closeTagView()` 与 `this.$router.go(-1)`。 → 结果：关闭当前标签页并回退至浏览器历史上一页。 （`src/views/activity/dailyQuestion/questionAdd.vue#L88`, `src/common/mixin.js#L423-L426`）

### 跳转证书设置页（当前被 v-if="false" 隐藏）（`navigate_to_cert_list_hidden`）
- **触发入口**：`去设置` / `@click="goCert()"`（`src/views/activity/dailyQuestion/questionAdd.vue#L43-L57`）
- **前置条件**：父容器 `<el-form-item label="获得证书:" v-if="false">` 当前硬编码隐藏，界面不可见。
  1. 条件：仅在源码方法 `goCert()` 被触发时 → 调用 `this.$router.push({ path: '/cert/certList' })` 跳转至证书管理列表。 → 结果：路由切换至 `/cert/certList`。 （`src/views/activity/dailyQuestion/questionAdd.vue#L320-L324`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__questionAdd__c001__regionList` | getRegionArr | `GET /admin/region/regionList` | `c5a9e598ea4806caf3c3079800e3f3aa12b79326d4ef7f052db3dd00c3519d39` | else of if (this.$store.state.regionList.length) | `src/views/activity/dailyQuestion/questionAdd.vue#L165` |
| `activitySet__questionAdd__c002__questionList` | getBank | `GET /admin/questionnaire/questionnaireList` | `382f333a5b3255a52f0bb4ab91334dcdb5c85ad2cbfdf8769318d72dd76b22af` | - | `src/views/activity/dailyQuestion/questionAdd.vue#L200-L205` |
| `activitySet__questionAdd__c003__dailyAnswerDetail` | 初始化/加载 | `GET /admin/dailyAnswer/detail` | `76fc17229e0bf0d57d8be8ad34ff029bf84b8c13af481d8d57d16ee7865e6ea4` | - | `src/views/activity/dailyQuestion/questionAdd.vue#L215` |
| `activitySet__questionAdd__c004__createExamination` | 保 存 | `POST /admin/dailyAnswer/createExamination` | `b865b99f8c9bbcd9abd16af73a581d4d9fbcf17613a6255b9fb9ec9cd224957f` | else of if (params.id) | `src/views/activity/dailyQuestion/questionAdd.vue#L266` |
| `activitySet__questionAdd__c005__updateExamination` | 保 存 | `POST /admin/dailyAnswer/updateExamination` | `fd1305919a6d5877338538ecc20cdd99018584d1ef5c8535974009e3619bc48b` | if (params.id) | `src/views/activity/dailyQuestion/questionAdd.vue#L266` |
| `activitySet__questionAdd__c006__certList` | getCertList | `GET /admin/cert/certList` | `f8f4da8f6e2fde8c3b733f17e74c857015b5ead2af55d0b737dc456b5b2b4cb5` | - | `src/views/activity/dailyQuestion/questionAdd.vue#L294` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__questionAdd__c002__questionList` | `data.list` | `list` | 是 | - | `src/views/activity/dailyQuestion/questionAdd.vue#L208` |
| `activitySet__questionAdd__c003__dailyAnswerDetail` | `data.description` | `description` | 是 | - | `src/views/activity/dailyQuestion/questionAdd.vue#L219` |
| `activitySet__questionAdd__c003__dailyAnswerDetail` | `data.certId` | `certId` | 是 | - | `src/views/activity/dailyQuestion/questionAdd.vue#L221` |
| `activitySet__questionAdd__c003__dailyAnswerDetail` | `data.rankRegion` | `rankRegion` | 是 | - | `src/views/activity/dailyQuestion/questionAdd.vue#L224` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__135Editor`（`src/components/135Editor.vue`，确定性：`confirmed`）
  - `comp__views__onlineTraining__exam__examScoreSetting`（`src/views/onlineTraining/exam/examScoreSetting.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `push` → `cert__certList`（参数：无，`src/views/activity/dailyQuestion/questionAdd.vue#L321-L323`）

## 七、副作用与异常边界

- **[vuex_write]** `commit:regionList`：当 Vuex `state.regionList` 为空时，拉取省市区数据后 commit `regionList` 缓存至全局状态。（`src/views/activity/dailyQuestion/questionAdd.vue#L165-L168`）
- **[shared_component_open]** `comp__components__135Editor`：在「答题规则」折叠面板内渲染富文本编辑器 `<Editor>` 绑定 `form.description`。（`src/views/activity/dailyQuestion/questionAdd.vue#L16-L18`）
- **[shared_component_open]** `comp__views__onlineTraining__exam__examScoreSetting`：点击「点击编辑」调用 `$refs.examScoreSetting.Open(...)` 打开题型分值设置组件。（`src/views/activity/dailyQuestion/questionAdd.vue#L91`, `src/views/activity/dailyQuestion/questionAdd.vue#L326-L338`）
- **[file_upload_cos]** `fullTask.setCosUrl`：保存每日答题前将 `params.description` 富文本内容经 `fullTask.setCosUrl` 转存为 COS 文件链接。（`src/views/activity/dailyQuestion/questionAdd.vue#L264`）
- **[api_mutation]** `POST /admin/dailyAnswer/createExamination | POST /admin/dailyAnswer/updateExamination`：按是否存在 `params.id` 动态调用新增或更新每日答题接口保存配置。（`src/views/activity/dailyQuestion/questionAdd.vue#L260-L270`, `src/api/dailyAnswer.js#L3-L5`, `src/api/dailyAnswer.js#L28-L30`）
- **[route_navigation]** `cert__certList`：保留的 `goCert()` 方法可跳转 `/cert/certList`（当前入口被 `v-if="false"` 隐藏）。（`src/views/activity/dailyQuestion/questionAdd.vue#L43-L57`, `src/views/activity/dailyQuestion/questionAdd.vue#L320-L324`）

- **边界/异常**：「获得证书」表单项被硬编码 `v-if="false"` 隐藏 → 尽管界面不展示证书选择器与「去设置」按钮，但首屏 `created` 仍无条件调用 `getCertList()` 拉取证书列表。（`src/views/activity/dailyQuestion/questionAdd.vue#L43-L57`, `src/views/activity/dailyQuestion/questionAdd.vue#L154`）
- **边界/异常**：编辑模式下 `dailyAnswerDetail` 返回 `res.errno !== 0` → `getDetail()` 内部的 `new Promise` 提前 `return this.$message.warning(res.errmsg)` 而未调用 `resolve()`，导致 `created()` 中 `await this.getDetail()` 永久挂起，后续 `getBank()`、`getCertList()` 与 `getRegionArr()` 均不会执行。（`src/views/activity/dailyQuestion/questionAdd.vue#L152-L156`, `src/views/activity/dailyQuestion/questionAdd.vue#L214-L226`）
- **边界/异常**：`getRegionCode()` 通过下标直接赋值 `this.regionCodeArr[0]` 与 `this.regionCodeArr[1]` → 在 Vue 2 响应式系统中直接按数组索引赋值可能存在级联选择器未触发响应式更新的风险（若在渲染前完成则正常回显）。（`src/views/activity/dailyQuestion/questionAdd.vue#L190-L193`）

## 八、待核实项与不确定性

- 无显式不确定项。
