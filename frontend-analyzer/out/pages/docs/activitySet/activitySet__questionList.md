# `/activitySet/questionList` — 活动管理 > 问卷调查

- **`pageId`**：`activitySet__questionList` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/activity/question/questionList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2162-L2169`

## 一、页面概览

该页面为「活动管理 / 问卷调查」列表管理页（`/activitySet/questionList`），左侧菜单显隐由后端 `res.path` 动态控制，路由直达仅要求登录态且无超管级别拦截。该组件同时通过 `pageType` prop 复用支撑问卷（默认 `type=1`）、信息收集（`type=4`）、作品投稿（`type=6`）与数据上报（`type=7`）四类业务列表：首屏恢复 `pageStateMixin` 缓存的分页参数并调用 `GET /admin/questionnaire/questionnaireList`，支持标题实时搜索、上/下线与私密状态切换、复制、删除、推上首页轮播（`xhy-info-service`）、生成小程序码与短链接、数据上报导入（`comp__components__memberImport__memberImport`）及跳转题目配置、答卷列表、统计分析、消息通知、人员设置和任务创建等下游页面。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 问卷调查」（`/activitySet/questionList`），当后端返回的菜单路径包含 `/activitySet/questionList` 时在左侧导航栏可见，点击进入（默认 `pageType={ type: 1, title: '问卷' }`；亦被信息收集/作品投稿/数据上报页面以组件方式复用）。
- **URL 参数**：本页面未直接读取路由 `query` 或 `params` 参数（`pageStateMixin` 使用 `this.$route.fullPath` 作为 Vuex `pageCommonState` 的缓存键）。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/questionList`） · 静态隐藏：`False`
- 静态路由未设置 `meta.hidden`，由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/activitySet/questionList` 动态决定左侧菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接通过 URL 访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部「数据上报导入」按钮与 `<member-import>` 弹窗仅在 `v-if="pageType.type === 7"` 时渲染。
- 状态列按 `pageType.type !== 6` 分支：非作品投稿按派生字段 `showType` 展示 `0`（已下线）/ `1`（已上线）/ `2`（私密）并附带「通知」图标；作品投稿（`type === 6`）按 `publishStatus` 展示 `0`（已下线）或 `1`（根据 `computeTimeIsExpired(endTime)` 渲染「已结束」或「进行中」），不显示通知图标。
- 主操作列文案随 `pageType.type` 变化：设置题目（`[1, 6]`）/ 表单（`[4, 7]`）；查看答卷（`1`）/ 结果（`[4, 7]`）/ 投稿作品（`6`）。
- 「•••」悬浮菜单中按钮按业务类型和权限控制：「设为任务」仅 `[4].includes(pageType.type)`；「问卷统计」仅 `pageType.type === 1`；「设为/取消私密」仅 `[1, 4].includes(pageType.type)`；「上轮播」仅 `scope.row.showType === 1 && pageType.type !== 7`；「复制」「小程序码」「短链接」仅 `[1, 4, 7].includes(pageType.type)`；「设置人员」「数据统计」仅 `pageType.type === 7`；「删除」受 `v-if="canDeleteCurrentItem"` 控制（`type===1` 校验 `$perm('questionList.delete')`，`type===4` 校验 `$perm('collectInfoList.delete')`，其余类型恒为 `true`）。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：7 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 7 个后端接口中，6 个位于 `xhy-api` 服务、1 个（`POST /admin/infoApp/homeSlide/add`）位于 `xhy-info-service` 服务，均统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；Axios 封装自动注入 `shId` / `branchId` 及 MD5 请求签名。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件（由局部混入 `pageStateMixin.js` 的 `created` 钩子优先执行） → 以 `this.$route.fullPath` 为键，从 Vuex `state.pageCommonState` 读取上次离开本页时缓存的 `page` 与 `limit` 并恢复到组件实例。；结果：若存在历史分页缓存则恢复对应页码与每页条数；页面销毁时 `beforeDestroy` 会将 `needSetDataKeyMixin`（`['page', 'limit']`）通过 `commit('PAGE_COMMON_STATE', ...)` 写回 Vuex。 （证据：`src/common/pageStateMixin.js#L10-L39`, `src/views/activity/question/questionList.vue#L191`, `src/views/activity/question/questionList.vue#L246-L249`）
2. **[created]** 条件：无条件 → 设置 `needSetDataKeyMixin = ['page', 'limit']` 后调用 `getList()`，传入 `page`、`limit`、`shId`、`title` 以及映射后的 `type`（`pageType.type === 1 ? 0 : pageType.type`）请求 `questionList`。（覆盖 `callId`: activitySet__questionList__c003__questionList）；结果：成功时写入 `list` 与 `count`，计算行序号 `index`，若存在 `selectedRow` 则调用 `resetChoose()` 恢复勾选，最后调用 `handList()` 结合 `publishStatus` 与 `endTime` 派生每行 `showType`。 （证据：`src/views/activity/question/questionList.vue#L246-L249`, `src/views/activity/question/questionList.vue#L344-L377`）

## 四、用户核心交互流

### 按标题搜索与分页查询问卷列表（`search_and_paginate_question_list`）
- **触发入口**：`标题搜索框 / 底部分页器` / `@input="getList" / @current-change="handleCurrentChange" / @size-change="handleSizeChange"`（`src/views/activity/question/questionList.vue#L8-L9`, `src/views/activity/question/questionList.vue#L133-L136`）
- **前置条件**：无额外门禁；每页条数变化时重置 `page = 1`。
  1. 条件：输入搜索关键词或切换页码/每页条数时 → 调用 `getList()` 携带最新 `title`、`page`、`limit` 重新请求 `questionList`。（`callId`: activitySet__questionList__c003__questionList） → 结果：刷新表格数据、总数与派生状态 `showType`。 （`src/views/activity/question/questionList.vue#L344-L377`, `src/views/activity/question/questionList.vue#L541-L550`）

### 切换问卷上线、下线或私密状态（`toggle_publish_and_privacy_status`）
- **触发入口**：`已下线 / 已上线 / 私密 / 进行中 / 已结束 / 设为私密 / 取消私密` / `@click.stop="publish(scope.row, scope.$index, targetStatus)"`（`src/views/activity/question/questionList.vue#L42-L60`, `src/views/activity/question/questionList.vue#L67-L78`, `src/views/activity/question/questionList.vue#L113-L116`）
- **前置条件**：非作品投稿（`pageType.type !== 6`）在上线（`publishStatus === 1`）前，若 `row.endTime && new Date(row.endTime) <= new Date()` 会拦截并提示修改截止时间后再上线。；需通过 `$confirm` 二次确认。
  1. 条件：通过过期前置检查且用户确认弹窗后 → 调用 `questionPubulish` 提交 `shId`、`id: row.id`、`publishStatus`（字符串形式）与 `publishTime: ''`。（`callId`: activitySet__questionList__c004__questionPubulish） → 结果：成功时原地重算 `row.showType`（`type === 6` 时同步更新 `row.publishStatus`）并 `splice` 替换当前行，弹出「操作成功」；失败时弹出警告提示。 （`src/views/activity/question/questionList.vue#L391-L429`）

### 弹窗输入新标题并复制问卷（`copy_questionnaire_with_dialog`）
- **触发入口**：`复制 -> 确 定` / `@click="questionnaireCopyClick(scope.row)" / @click="confirmCopyCert()"`（`src/views/activity/question/questionList.vue#L118`, `src/views/activity/question/questionList.vue#L137-L155`）
- **前置条件**：`[1, 4, 7].includes(pageType.type)` 时「复制」按钮可见。；提交时 `btnLoading` 为 `false`，且 `questionnaireId` 与 `newQuestionnaireName` 均非空。
  1. 条件：点击行内「复制」 → 打开复制弹窗 `questionnaireCopyOperateDia.visible = true`，记录 `questionnaireId: row.id` 与 `type: this.pageType.type`。 → 结果：展示输入新标题弹窗。 （`src/views/activity/question/questionList.vue#L597-L602`）
  2. 条件：填写非空新标题并点击「确 定」后 → 置 `btnLoading = true` 并调用 `copyQuestionnaire` 传入 `shId`、`questionnaireId`、`newQuestionnaireName` 与映射后 `type`（`1 -> 0`）。（`callId`: activitySet__questionList__c007__copyQuestionnaire） → 结果：弹出结果提示并在 `finally` 复位 `btnLoading`；成功时关闭弹窗并进入列表刷新。 （`src/views/activity/question/questionList.vue#L603-L637`）
  3. 条件：仅在 `copyQuestionnaire` 返回 `res.errno === 0` 时 → 重新调用 `getList()` 拉取最新列表。（`callId`: activitySet__questionList__c003__questionList） → 结果：表格刷新显示复制生成的新记录。 （`src/views/activity/question/questionList.vue#L630-L633`）

### 删除问卷调查记录（`delete_questionnaire`）
- **触发入口**：`删除` / `@click.stop="del(scope.row, scope.$index)"`（`src/views/activity/question/questionList.vue#L119`）
- **前置条件**：`canDeleteCurrentItem` 为 `true`（问卷页需 `$perm('questionList.delete')`，信息收集页需 `$perm('collectInfoList.delete')`）。；需通过 `$confirm('确认删除此条问卷调查吗？')` 二次确认。
  1. 条件：校验 `canDeleteCurrentItem` 通过且用户确认删除后 → 调用 `delQuestionList(row.id, { shId })` 删除目标问卷。（`callId`: activitySet__questionList__c005__delQuestionList） → 结果：失败时弹出 warning；成功时调整页码并触发列表刷新与成功提示。 （`src/views/activity/question/questionList.vue#L431-L449`）
  2. 条件：仅在 `delQuestionList` 返回 `res.errno === 0` 时 → 通过 `delUpdatePage` 修正页码并重新调用 `getList()`。（`callId`: activitySet__questionList__c003__questionList） → 结果：列表同步移除已删除条目。 （`src/views/activity/question/questionList.vue#L440-L444`）

### 将已上线问卷推送至首页轮播（`push_questionnaire_to_home_slide`）
- **触发入口**：`上轮播` / `@click="popupDialog_slide(scope.row)"`（`src/views/activity/question/questionList.vue#L117`）
- **前置条件**：`scope.row.showType === 1 && pageType.type !== 7`。；需通过 `$confirm` 二次确认，且 `row.id` 与 `row.thumbImg` 均非空。
  1. 条件：用户确认推送且 `params.articleId`、`params.slideImg` 均有效时 → 构造轮播参数（`infoType: slideType[pageType.type]`，`slideType: 0`，`publishStatus: 1`，`slideImg: row.thumbImg`，`slideTitle: row.title`），调用 `addHomeSlide(params)`。（`callId`: activitySet__questionList__c006__addHomeSlide） → 结果：向 `xhy-info-service` 添加首页轮播记录，按返回码弹出成功或警告提示。 （`src/views/activity/question/questionList.vue#L568-L596`）

### 生成并查看小程序码与短链接（`generate_wxcode_and_short_link`）
- **触发入口**：`小程序码 / 短链接 -> 点击链接复制` / `@click.stop="clickWxCode(scope.row,pageType.type)" / @click.stop="clickShorLink(scope.row,pageType.type)" / @click="copyToClipboard(shortLinkUrl)"`（`src/views/activity/question/questionList.vue#L124-L125`, `src/views/activity/question/questionList.vue#L157-L166`）
- **前置条件**：`[1, 4, 7].includes(pageType.type)` 且 `row?.id` 非空。
  1. 条件：点击「小程序码」且 `row?.id` 存在时 → 调用 `getWxCode` 传入 `shId`、`path: 'pages/question/questStart/questStart'` 与 `scene: `${row.id}``。（`callId`: activitySet__questionList__c001__getWxCode） → 结果：成功时通过 `$alert`（`dangerouslyUseHTMLString: true`）弹窗展示小程序码图片。 （`src/views/activity/question/questionList.vue#L256-L280`）
  2. 条件：点击「短链接」且 `row?.id` 存在时 → 调用 `getShortLink` 传入 `shId`、`pagePath: 'pages/question/questStart/questStart'` 与 `query: `scene=${row.id}``；用户点击弹窗内链接时调用 `copyToClipboard(shortLinkUrl)` 执行剪贴板复制。（`callId`: activitySet__questionList__c002__getShortLink） → 结果：成功时打开短链接弹窗 `shortLinkDialog`，点击链接通过临时 `textarea` + `document.execCommand('copy')` 复制并提示成功。 （`src/views/activity/question/questionList.vue#L282-L322`）

### 触发数据上报导入弹窗（仅 pageType.type === 7）（`data_report_import`）
- **触发入口**：`数据上报导入` / `@click="dataReportImport"`（`src/views/activity/question/questionList.vue#L13`, `src/views/activity/question/questionList.vue#L169-L174`）
- **前置条件**：仅当组件以数据上报模式（`pageType.type === 7`）复用时展示按钮与 `<member-import>`。
  1. 条件：点击「数据上报导入」且 `this.$refs.dataReportImportRef` 存在时 → 调用共享组件 `member-import` 的实例方法 `clickImport()`（`import-type="dataReport"`）；导入成功触发 `@importSuccess="getList"` 刷新列表。（`callId`: activitySet__questionList__c003__questionList） → 结果：打开数据上报批量导入流程，并在导入完成后重新加载列表。 （`src/views/activity/question/questionList.vue#L169-L174`, `src/views/activity/question/questionList.vue#L252-L254`）

### 跳转新增/编辑、题目配置、答卷/结果、统计、通知、人员设置与任务页（`navigate_to_downstream_pages`）
- **触发入口**：`添加 / 编辑 / 设置题目(表单) / 查看答卷(结果/投稿作品) / 通知 / 问卷统计 / 数据统计 / 设置人员 / 设为任务` / `add / update / detailList / answerList / dialogShow / getPercent / goToStatistics / clickSetUsers / setItAsATask`（`src/views/activity/question/questionList.vue#L14`, `src/views/activity/question/questionList.vue#L62`, `src/views/activity/question/questionList.vue#L85-L124`）
- **前置条件**：各跳转入口遵循各自 `pageType.type` 显示条件（如问卷统计仅 `type===1`，设为任务仅 `type===4`，设置人员与数据统计仅 `type===7`）。
  1. 条件：点击对应操作按钮时按目标业务路由跳转 → 分别调用 `$router.push` 跳转至：新增/编辑 `/activitySet/questionDetail`（传 `type` 及编辑态 `id`）；题目/表单配置 `/activitySet/question`（传 `id, questionName, formId, type, pageShowStyle`）；答卷/结果页动态 `routeData`（`type===6` 跳 `/activitySet/worksList`，其余跳 `/activitySet/answerList`）；消息通知 `/notice/msgSend`（`msgType` 映射 `1->15, 4/7->18`）；问卷统计 `/activitySet/answerPercent`；数据统计 `/activitySet/dataStatistics`；设置人员 `/activitySet/setUsers`；设为任务 `/notice/taskDetail`（`linkType: 18`）。 → 结果：离开列表页（`beforeDestroy` 自动缓存当前 `page` 与 `limit` 至 Vuex `pageCommonState`）并进入目标子页面。 （`src/views/activity/question/questionList.vue#L323-L342`, `src/views/activity/question/questionList.vue#L452-L537`, `src/views/activity/question/questionList.vue#L638-L656`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__questionList__c001__getWxCode` | 小程序码 | `GET /admin/sms/getWxCode` | `cf4199b7538c2d3e3e9db44ade012b78f75e4f9805bc81903dc8a9619da243c8` | if(!row?.id) return | `src/views/activity/question/questionList.vue#L269-L273` |
| `activitySet__questionList__c002__getShortLink` | 短链接 | `GET /admin/sms/getShortLink` | `a7353e1a607247881daeaf7d327f12df71930fbe8cffd9b878733b88d3628032` | if(!row?.id) return | `src/views/activity/question/questionList.vue#L294-L298` |
| `activitySet__questionList__c003__questionList` | 初始化/加载 | `GET /admin/questionnaire/questionnaireList` | `382f333a5b3255a52f0bb4ab91334dcdb5c85ad2cbfdf8769318d72dd76b22af` | - | `src/views/activity/question/questionList.vue#L353` |
| `activitySet__questionList__c004__questionPubulish` | 已下线 | `POST /admin/questionnaire/publish` | `19603f019cd5f43b2425b37ae6fc49e9e33f45d3c92c193dd08b43e1f5f3599f` | if (this.pageType.type !== 6 && row.endTime && new Date(row.endTime) <= new Date() && publishStatus === 1) { return | `src/views/activity/question/questionList.vue#L412-L417` |
| `activitySet__questionList__c005__delQuestionList` | 删除 | `POST /admin/questionnaire/{*}/questionnaireDelete` | `9591a7db11efc52936a000db99571ff31d322898b4e7e32993bf28e21656c422` | if (!this.canDeleteCurrentItem) return this.$message.warning('暂无删除权限') | `src/views/activity/question/questionList.vue#L437-L439` |
| `activitySet__questionList__c006__addHomeSlide` | submit_slide | `POST /admin/infoApp/homeSlide/add` | `9031d33138f122426fc4504a7078925fa70f6b153e84cb6ae50b2d88b99f7b4e` | if (!params.articleId) return; ; if (!params.slideImg) return this.$message.warning('请上传配图！'); | `src/views/activity/question/questionList.vue#L589` |
| `activitySet__questionList__c007__copyQuestionnaire` | 确 定 | `POST /admin/questionnaire/copyQuestionnaire` | `30da00908d0a881592f5f787867f4236654246de61da22a13a5c65405ae4c966` | if (!copyParams.questionnaireId) { return this.$message.info("请重新点击复制！"); } ; if (!copyParams.newQuestionnaireName) { return this.$message.warning("标题不能为空！"); } | `src/views/activity/question/questionList.vue#L624` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__questionList__c003__questionList` | `data.list` | `list` | 是 | - | `src/views/activity/question/questionList.vue#L357` |
| `activitySet__questionList__c003__questionList` | `data.count` | `count` | 是 | - | `src/views/activity/question/questionList.vue#L363` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__memberImport__memberImport`（`src/components/memberImport/memberImport.vue`，确定性：`conditional`）
  - `comp__components__waterImgSet__waterImgSet`（`src/components/waterImgSet/waterImgSet.vue`，确定性：`candidate`）
- **跨页跳转**：
  - `push` → `activitySet__setUsers`（参数：id，`src/views/activity/question/questionList.vue#L324-L327`）
  - `push` → `notice__msgSend`（参数：msgType, id，`src/views/activity/question/questionList.vue#L338-L341`）
  - `push` → `activitySet__question`（参数：id, questionName, formId, type, pageShowStyle，`src/views/activity/question/questionList.vue#L466-L469`）
  - `push` → `routeData`（参数：无，`src/views/activity/question/questionList.vue#L506`）
  - `push` → `activitySet__questionDetail`（参数：id, type，`src/views/activity/question/questionList.vue#L511-L517`）
  - `push` → `activitySet__questionDetail`（参数：type，`src/views/activity/question/questionList.vue#L521-L526`）
  - `push` → `activitySet__answerPercent`（参数：id, questionName，`src/views/activity/question/questionList.vue#L530-L536`）
  - `push` → `activitySet__dataStatistics`（参数：id, formId，`src/views/activity/question/questionList.vue#L639-L645`）
  - `push` → `notice__taskDetail`（参数：linkId, linkType, title，`src/views/activity/question/questionList.vue#L648-L655`）

## 七、副作用与异常边界

- **[vuex_write]** `commit:PAGE_COMMON_STATE`：经 `pageStateMixin` 在组件销毁时将当前路由下的 `page` 与 `limit` 缓存到 Vuex `pageCommonState`。（`src/common/pageStateMixin.js#L22-L39`, `src/views/activity/question/questionList.vue#L247`）
- **[api_mutation]** `POST /admin/questionnaire/publish`：修改问卷上线、下线或私密发布状态。（`src/views/activity/question/questionList.vue#L412-L417`）
- **[api_mutation]** `POST /admin/questionnaire/{*}/questionnaireDelete`：删除指定问卷调查记录。（`src/views/activity/question/questionList.vue#L437-L439`）
- **[api_mutation]** `POST /admin/questionnaire/copyQuestionnaire`：按用户输入的新标题复制问卷。（`src/views/activity/question/questionList.vue#L624`）
- **[api_mutation]** `POST /admin/infoApp/homeSlide/add`：将已上线问卷推送到 `xhy-info-service` 首页轮播。（`src/views/activity/question/questionList.vue#L589`）
- **[clipboard]** `document.execCommand('copy')`：在短链接弹窗中点击链接时将 `shortLinkUrl` 复制到剪贴板。（`src/views/activity/question/questionList.vue#L307-L322`）
- **[shared_component_open]** `comp__components__memberImport__memberImport`：数据上报模式（`pageType.type === 7`）下点击「数据上报导入」调用 `member-import` 的 `clickImport()`。（`src/views/activity/question/questionList.vue#L169-L174`, `src/views/activity/question/questionList.vue#L252-L254`）
- **[route_navigation]** `activitySet__questionDetail`：点击「添加」或「编辑」跳转至 `/activitySet/questionDetail`。（`src/views/activity/question/questionList.vue#L510-L527`）
- **[route_navigation]** `activitySet__question`：点击「设置题目 / 表单」跳转至 `/activitySet/question`。（`src/views/activity/question/questionList.vue#L452-L470`）
- **[route_navigation]** `notice__msgSend`：点击「通知」跳转至 `/notice/msgSend`。（`src/views/activity/question/questionList.vue#L332-L342`）
- **[route_navigation]** `activitySet__answerPercent`：点击「问卷统计」跳转至 `/activitySet/answerPercent`。（`src/views/activity/question/questionList.vue#L529-L537`）
- **[route_navigation]** `activitySet__dataStatistics`：点击「数据统计」跳转至 `/activitySet/dataStatistics`。（`src/views/activity/question/questionList.vue#L638-L646`）
- **[route_navigation]** `activitySet__setUsers`：点击「设置人员」跳转至 `/activitySet/setUsers`。（`src/views/activity/question/questionList.vue#L323-L328`）
- **[route_navigation]** `notice__taskDetail`：点击「设为任务」跳转至 `/notice/taskDetail`。（`src/views/activity/question/questionList.vue#L647-L656`）

- **边界/异常**：尝试上线已过截止时间（`row.endTime && new Date(row.endTime) <= new Date()`）的非作品投稿问卷 → `publish()` 直接拦截并弹出 `$confirm` 警告「已于...过期，请修改截止时间再上线！」，不发起上线接口请求。（`src/views/activity/question/questionList.vue#L405-L407`）
- **边界/异常**：推送上轮播时该记录未配置配图 `row.thumbImg` → `submit_slide()` 校验 `!params.slideImg` 后弹出「请上传配图！」警告并中止调用 `addHomeSlide`。（`src/views/activity/question/questionList.vue#L586-L587`）
- **边界/异常**：`handleCurrentChange(val)` 误写 `this.pager = val`，且标题搜索框 `@input="getList"` 未将 `page` 重置为 1 → 翻页依靠 `:current-page.sync="page"` 正常工作；但在第 2 页及以上直接输入搜索关键词时，请求不会自动回到第 1 页。（`src/views/activity/question/questionList.vue#L8-L9`, `src/views/activity/question/questionList.vue#L133`, `src/views/activity/question/questionList.vue#L541-L544`）
- **边界/异常**：注册了共享组件 `waterImgSet` 但在模板第 11 行被注释掉 → `waterImgSet` 仅作为静态候选依赖存在，运行时不会被渲染或调用。（`src/views/activity/question/questionList.vue#L11`, `src/views/activity/question/questionList.vue#L193-L196`）

## 八、待核实项与不确定性

- 无显式不确定项。
