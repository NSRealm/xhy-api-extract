# `/activitySet/questionDetail` — 活动管理 > 问卷详情

- **`pageId`**：`activitySet__questionDetail` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/question/questionDetail.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2170-L2178`

## 一、页面概览

该页面为「活动管理 / 问卷详情」新增与编辑页（`/activitySet/questionDetail`），通过 `query.type` 复用支持问卷（`1`）、信息收集（`4`）、作品投稿（`6`）与数据上报（`7`）的基础配置与富文本说明维护；静态配置 `meta.hidden: true` 并受后端 `res.path` 控制左侧菜单显隐，路由直达仅要求已登录态且不按 `res.path` 拦截。编辑模式（存在 `query.id`）首屏调用 `GET /admin/questionnaire/questionnaireDetail` 回填基础属性、参与权限与经 `fullTask.getHtmlStr` 还原的富文本内容，支持经 COS 上传问卷背景图与标题配图（非 GIF 走 `cropper-pic` 裁剪）、配置积分规则（`set-point-rule`）及前言/结语/抬头/通告（`Editor`），保存时先通过 `fullTask.setCosUrl` 上传富文本再按是否含 `id` 动态调用更新或新增接口。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 问卷详情」（`/activitySet/questionDetail`），静态配置 `meta.hidden: true`，通常由问卷/信息收集/作品投稿/数据上报列表页点击新增或编辑携带 `query.type`（及编辑时的 `query.id`）进入。
- **URL 参数**：`query.id`（可选）：问卷/收集/投稿/上报记录 ID；存在时在 `created()` 中调用 `getDetail()` 回显，保存时走 `updateQuestionList`，否则走 `addQuestionList`。；`query.type`（可选，默认 `1`）：业务类型，`1`=问卷（页签标题更新为「编辑问卷」）、`4`=信息收集（「编辑信息收集」）、`6`=作品投稿（「编辑作品投稿」）、`7`=数据上报（「编辑数据上报」，并将默认 `cover` 设为 `false`）。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/questionDetail`） · 静态隐藏：`True`
- 静态路由配置了 `meta.hidden: true`，并由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/activitySet/questionDetail` 动态决定左侧菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接通过 URL 访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 标题输入框宽度按 `pageType === 6 ? '840' : '340'` 动态设置；「参与积分规则」（`<set-point-rule>`）仅在 `v-if="![6, 7].includes(pageType)"` 时显示；「参与人次限制」仅在 `v-if="pageType === 6"` 时显示。
- 「问卷背景」上传、「显示方式」（`1`=分页显示、`2`=分栏目显示）以及「允许修改提交记录」开关仅在 `v-if="pageType === 1"`（问卷模式）时显示。
- 「参与权限」下拉中「用户」（`:value="3"`）选项仅在 `v-if="[1, 4, 7].includes(pageType)"` 时显示；当 `v-if="partakeRole === 0"`（访客）时常驻显示警告文案「访客（未登录）不支持上传附件」，而「只允许提交一份」开关仅在 `v-if="partakeRole !== 0"` 时显示。
- 问卷背景图与标题配图的预览图及删除图标分别受 `v-if="backgroundImg"` 与 `v-if="thumbImg"` 控制。
- 富文本标签页中，「抬头」Tab 仅在 `v-if="![7].includes(pageType)"` 时显示，「通告」Tab 仅在 `v-if="[1, 4].includes(pageType)"` 时显示，四个 `<Editor>` 均按 `v-if="activeName === '...'"` 随激活页签按需渲染。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 3 处前端调用点全部命中后端契约（共 3 条路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：当 `this.$route.query.type` 存在时（以及无条件初始化 `localStorage.version` 和共享组件） → 设置 `pageType = type * 1`，派发 Vuex action `updateViewsTagTitle` 更新顶部标签页标题；若 `pageType === 7` 则将 `cover` 默认置为 `false`；同时在模板挂载共享组件 `set-point-rule`、`Editor` 与 `cropper-pic`。；结果：根据业务类型切换表单字段布局、页签标题与默认开关状态。 （证据：`src/views/activity/question/questionDetail.vue#L15`, `src/views/activity/question/questionDetail.vue#L153-L190`, `src/views/activity/question/questionDetail.vue#L237`, `src/views/activity/question/questionDetail.vue#L252-L270`）
2. **[created]** 条件：仅在 `this.$route.query.id` 存在（编辑模式）时 → 调用 `getDetail()`，传入 `shId` 与 `id` 请求 `detailList` 拉取详情；随后经 `fullTask.getHtmlStr` 异步还原 `note`、`introduction`、`conclusion`、`announcement` 四段富文本内容，将 `commitLimit === -1` 转为界面 `0`，并将历史匿名权限 `partakeRole === 2` 兼容映射为 `0`（访客）。（覆盖 `callId`: activitySet__questionDetail__c001__detailList）；结果：完成全部基础字段、图片、开关、权限及四段富文本编辑器内容的回填。 （证据：`src/views/activity/question/questionDetail.vue#L253-L256`, `src/views/activity/question/questionDetail.vue#L286-L318`）

## 四、用户核心交互流

### 上传、裁剪及清除问卷背景图或标题配图（`upload_crop_or_delete_images`）
- **触发入口**：`上传图片 / 图片清除图标 / 裁剪弹窗确认` / `:http-request="httpRequestCos" / :on-success="uploadSuccess" / @optSnapshot="optSnapshot" / @click="delThumbImg(...)"`（`src/views/activity/question/questionDetail.vue#L48-L67`, `src/views/activity/question/questionDetail.vue#L124-L143`, `src/views/activity/question/questionDetail.vue#L189-L190`）
- **前置条件**：上传前经过 `beforeUploadMixin` 校验格式（JPG/JPEG/PNG/BMP/GIF）与大小（不超过 20M）。；问卷背景图上传入口仅在 `pageType === 1` 时展示。
  1. 条件：选择图片触发自定义上传 `httpRequestCos` 时 → 调用 `cosUploadFileObj` 将图片上传至腾讯云 COS（`typeName: 'questionDetail'`, `type: 'thumbImg'`, 非 GIF 传 `tmp: true` 上传至临时目录）。 → 结果：问卷背景图直接将返回 URL 写入 `backgroundImg`；标题配图若是 GIF 直接写入 `thumbImg`，否则打开共享裁剪组件 `cropper-pic`（5:4 比例），确认裁剪后在 `optSnapshot` 中写入 `thumbImg`；点击清除图标则调用 `delThumbImg` 置空对应字段。 （`src/views/activity/question/questionDetail.vue#L274-L277`, `src/views/activity/question/questionDetail.vue#L388-L412`, `src/common/mixin.js#L433-L444`）

### 校验并保存问卷/收集/投稿/上报详情（`save_question_detail`）
- **触发入口**：`保存` / `@click="save"`（`src/views/activity/question/questionDetail.vue#L185`）
- **前置条件**：`note.length <= 2000` 且 `title` 非空。
  1. 条件：校验通过后准备提交参数时 → 整理基础字段：将界面 `commitLimit === 0` 转为 `-1`；若 `partakeRole === 0` 强制 `cover = false`；`pageType === 1` 时传 `type=0`、`backgroundImg`、`pageShowStyle` 与 `allowModify`，否则传 `type=pageType`；当 `[1, 4, 7].includes(pageType)` 且未填 `publishTime` 时默认取当前时间；随后依次调用 `fullTask.setCosUrl` 将 `note`、`introduction`、`conclusion`、`announcement` 四段富文本转存 COS。 → 结果：组装完成待提交参数对象 `params`。 （`src/views/activity/question/questionDetail.vue#L320-L366`）
  2. 条件：依据 `this.id` 是否存在选择更新或新增接口 → 存在 `this.id` 时调用 `updateQuestionList(params)`，否则调用 `addQuestionList(params)` 提交保存。（`callId`: activitySet__questionDetail__c002__addQuestionList, activitySet__questionDetail__c003__updateQuestionList） → 结果：若 `res.errno === 0`，弹出确认框询问是否返回上一级：点「返回上级」执行 `returnBack()`；点「取消」则调用 `this.$router.replace({ path: '/redirect' + newPath })`（新增时会拼接 `&id=${res.data}`）原地重载编辑页；失败时弹出警告。 （`src/views/activity/question/questionDetail.vue#L354-L355`, `src/views/activity/question/questionDetail.vue#L367-L385`）

### 返回上一页并关闭当前标签页（`return_previous_page`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/activity/question/questionDetail.vue#L186`）
- **前置条件**：方法来自局部混入 `src/common/mixin.js`。
  1. 条件：无条件 → 执行 `returnBack()`，关闭当前页签并调用 `this.$router.go(-1)` 返回上一页。 → 结果：退出详情编辑页返回上游列表。 （`src/common/mixin.js#L423-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__questionDetail__c001__detailList` | 初始化/加载 | `GET /admin/questionnaire/questionnaireDetail` | `c883c0c0575ef23f1ca3bc79e087dcc52dcdbfb34be8ebe36b87a430c7e3199f` | - | `src/views/activity/question/questionDetail.vue#L287-L290` |
| `activitySet__questionDetail__c002__addQuestionList` | 保存 | `POST /admin/questionnaire/addQuestionnaire` | `4965a461bec9c9baeaa1e4892833dc9a98de565240f67f6289ed2880c5893cf1` | else of if (this.id) | `src/views/activity/question/questionDetail.vue#L367` |
| `activitySet__questionDetail__c003__updateQuestionList` | 保存 | `POST /admin/questionnaire/updateQuestionnaire` | `38db0c5905cf85bd268f99a1be7c66eb6dbbf44ecc323febe9ef04d24ea91c7d` | if (this.id) | `src/views/activity/question/questionDetail.vue#L367` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__questionDetail__c001__detailList` | `data.publishTime` | `publishTime` | 是 | - | `src/views/activity/question/questionDetail.vue#L294` |
| `activitySet__questionDetail__c001__detailList` | `data.endTime` | `endTime` | 是 | - | `src/views/activity/question/questionDetail.vue#L295` |
| `activitySet__questionDetail__c001__detailList` | `data.publishStatus` | `publishStatus` | 是 | - | `src/views/activity/question/questionDetail.vue#L296` |
| `activitySet__questionDetail__c001__detailList` | `data.title` | `title` | 是 | - | `src/views/activity/question/questionDetail.vue#L297` |
| `activitySet__questionDetail__c001__detailList` | `data.note` | `note` | 是 | - | `src/views/activity/question/questionDetail.vue#L298` |
| `activitySet__questionDetail__c001__detailList` | `data.introduction` | `introduction` | 是 | - | `src/views/activity/question/questionDetail.vue#L299` |
| `activitySet__questionDetail__c001__detailList` | `data.conclusion` | `conclusion` | 是 | - | `src/views/activity/question/questionDetail.vue#L300` |
| `activitySet__questionDetail__c001__detailList` | `data.announcement` | `announcement` | 是 | - | `src/views/activity/question/questionDetail.vue#L301` |
| `activitySet__questionDetail__c001__detailList` | `data.pointRuleId` | `pointRuleId` | 是 | - | `src/views/activity/question/questionDetail.vue#L302` |
| `activitySet__questionDetail__c001__detailList` | `data.cover` | `cover` | 是 | - | `src/views/activity/question/questionDetail.vue#L303` |
| `activitySet__questionDetail__c001__detailList` | `data.allowModify` | `allowModify` | 是 | - | `src/views/activity/question/questionDetail.vue#L304` |
| `activitySet__questionDetail__c001__detailList` | `data.thumbImg` | `thumbImg` | 是 | - | `src/views/activity/question/questionDetail.vue#L305` |
| `activitySet__questionDetail__c001__detailList` | `data.backgroundImg` | `backgroundImg` | 是 | - | `src/views/activity/question/questionDetail.vue#L307` |
| `activitySet__questionDetail__c001__detailList` | `data.pageShowStyle` | `pageShowStyle` | 是 | - | `src/views/activity/question/questionDetail.vue#L308` |
| `activitySet__questionDetail__c001__detailList` | `data.commitLimit` | `commitLimit` | 是 | - | `src/views/activity/question/questionDetail.vue#L310` |
| `activitySet__questionDetail__c001__detailList` | `data.partakeRole` | `partakeRole` | 是 | - | `src/views/activity/question/questionDetail.vue#L312` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__util__setPointRule`（`src/components/util/setPointRule.vue`，确定性：`conditional`）
  - `comp__components__135Editor`（`src/components/135Editor.vue`，确定性：`conditional`）
  - `comp__components__cropperPic__cropperPic`（`src/components/cropperPic/cropperPic.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `replace` → `'/redirect' + newPath`（参数：无，`src/views/activity/question/questionDetail.vue#L378-L380`）

## 七、副作用与异常边界

- **[file_upload_cos]** `src/api/cos.js#cosUploadFileObj`：上传问卷背景图与标题配图至 COS，以及保存前经 `fullTask.setCosUrl` 转存四段富文本 HTML。（`src/views/activity/question/questionDetail.vue#L362-L365`, `src/views/activity/question/questionDetail.vue#L388-L398`）
- **[api_mutation]** `src/api/question.js#addQuestionList / updateQuestionList`：点击「保存」后按是否存在 `id` 持久化新建或修改的问卷/收集/投稿/上报基础信息。（`src/views/activity/question/questionDetail.vue#L355`, `src/views/activity/question/questionDetail.vue#L367-L385`）
- **[vuex_write]** `Vuex:updateViewsTagTitle`：根据 `query.type` 动态更新当前顶部标签页标题。（`src/views/activity/question/questionDetail.vue#L258-L268`）
- **[route_navigation]** `'/redirect' + newPath`：保存成功弹窗点击「取消」留在当前页时，通过 `this.$router.replace({ path: '/redirect' + newPath })` 刷新页面并在新增后将 `id` 写入查询串。（`src/views/activity/question/questionDetail.vue#L375-L381`）
- **[shared_component_open]** `comp__components__cropperPic__cropperPic`：上传非 GIF 标题配图后打开 5:4 裁剪弹窗。（`src/views/activity/question/questionDetail.vue#L189-L190`, `src/views/activity/question/questionDetail.vue#L399-L409`）

- **边界/异常**：抬头富文本长度超过 2000 字符（`note.length > 2000`）或未填写标题（`!params.title`） → 依次拦截并弹出警告「抬头超过字数限制，请勿使用过于复杂的样式！」或「请输入标题！」，不执行富文本 COS 上传与保存提交。（`src/views/activity/question/questionDetail.vue#L321`, `src/views/activity/question/questionDetail.vue#L344`）
- **边界/异常**：新增页（URL 中无 `query` 参数，即不含 `?`）保存成功后在确认框点击「取消」 → 代码直接以 `${fullPath}&id=${res.data}` 拼接参数而未检测是否已有 `?`，当原始 URL 无其他 query 参数时可能拼出非标准查询串。（`src/views/activity/question/questionDetail.vue#L376-L380`）
- **边界/异常**：详情接口返回老数据 `partakeRole === 2`（原匿名权限）或 `commitLimit === -1` → 前端自动将 `partakeRole === 2` 规范化为 `0`（访客），并将 `commitLimit === -1` 转换为界面显示的 `0`（不限制），保存时再将 `0` 转回 `-1`。（`src/views/activity/question/questionDetail.vue#L309-L316`, `src/views/activity/question/questionDetail.vue#L337-L338`）

## 八、待核实项与不确定性

- 无显式不确定项。
