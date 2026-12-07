# `/activitySet/knowledgeRaceEdit` — 活动管理 > 添加知识竞赛

- **`pageId`**：`activitySet__knowledgeRaceEdit` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/knowledgeRace/knowledgeRaceEdit.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2341-L2348`

## 一、页面概览

该页面为「活动管理 / 添加知识竞赛」（`/activitySet/knowledgeRaceEdit`）新增与编辑表单页，左侧菜单显隐受后端 `res.path` 控制，路由直达仅校验登录态且不按 `res.path` 拦截。编辑模式下（携带 `query.id`），首屏更新页签标题并调用 `GET /admin/knowledgeRace/getKnowledgeRaceDetail` 回显竞赛标题、起止时间、提交次数、排名规则及富文本介绍（集成共享组件 `Editor`）。点击「保存」校验表单并将富文本转存 COS 后，按是否存在 `id` 动态调用创建或更新知识竞赛接口，成功后提示确认是否返回上一级。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 添加知识竞赛」（`/activitySet/knowledgeRaceEdit`），当后端菜单 `res.path` 包含 `/activitySet/knowledgeRaceEdit` 时在左侧导航可见，也可由知识竞赛列表页携带 `id` 跳转进入编辑模式。
- **URL 参数**：`id`（选填）：知识竞赛 ID；存在时进入编辑模式，触发详情回显并将标签页标题改为「编辑知识赛题」，缺省时为新建模式。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/knowledgeRaceEdit`） · 静态隐藏：`False`
- 静态路由未设置 `meta.hidden`，由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/activitySet/knowledgeRaceEdit` 动态决定左侧菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 物理路由裁剪；全局 `beforeEach` 守卫不按 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 页面表单无基于权限指令或角色的条件隐藏，所有表单项（标题、开始/结束时间、提交次数、排名规则单选 `0=得分/用时` / `1=得分/完成时间`、135 富文本 `Editor`）及「保存」「返回」按钮对进入者均可见。
- 提交次数输入框设置 `type="number"`、`:min="1"`、`:max="100"`，保存时再做正整数及 `<= 100` 校验。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 3 处前端调用点全部命中后端契约（共 3 条路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 从 `this.$route.query` 读取 `id` 并存入 `this.id`，随后调用 `getDetail()`。；结果：确定当前为新建（`id === ''`）或编辑（`id` 非空）模式。 （证据：`src/views/activity/knowledgeRace/knowledgeRaceEdit.vue#L92-L96`）
2. **[created]** 条件：仅在 `this.id` 非空时 → 在 `getDetail()` 中携带 `shId` 与 `raceId: this.id` 调用 `getKnowledgeRaceDetail` 拉取竞赛详情，并经 `fullTask.getHtmlStr` 还原富文本 HTML。（覆盖 `callId`: activitySet__knowledgeRaceEdit__c001__getKnowledgeRaceDetail）；结果：回填 `title`、`partakeNum`、`startTime`、`endTime`、`introduction`（交由 `Editor` 展示）与 `rankRule`；非 0 状态码时弹出 warning。 （证据：`src/views/activity/knowledgeRace/knowledgeRaceEdit.vue#L47`, `src/views/activity/knowledgeRace/knowledgeRaceEdit.vue#L103-L118`）
3. **[mounted]** 条件：仅在 `this.id` 非空时 → 调用 `mixin.js` 提供的 `updateViewsTagTitleMixin('编辑知识赛题')`，派发 Vuex action `updateViewsTagTitle` 更新当前标签页标题。；结果：多页签栏标题由「添加知识竞赛」切换为「编辑知识赛题」。 （证据：`src/views/activity/knowledgeRace/knowledgeRaceEdit.vue#L98-L100`, `src/common/mixin.js#L520-L522`）

## 四、用户核心交互流

### 校验表单并保存（新增或修改）知识竞赛（`save_knowledge_race`）
- **触发入口**：`保存` / `@click="save"`（`src/views/activity/knowledgeRace/knowledgeRaceEdit.vue#L54`）
- **前置条件**：`title` 不能为空。；`partakeNum` 须满足 `positiveInteger(params.partakeNum)` 且不超过 `100`。
  1. 条件：点击「保存」按钮后 → 校验标题非空、提交次数为正整数且 `<= 100`，通过后调用 `fullTask.setCosUrl(params.introduction)` 将富文本内容上传并转换为 COS 地址（复用共享组件 `Editor` 编辑的内容）。 → 结果：完成表单前置校验与富文本 HTML 转存，若校验不通过则弹出对应 warning 中止提交。 （`src/views/activity/knowledgeRace/knowledgeRaceEdit.vue#L120-L136`）
  2. 条件：前置校验与富文本转存完成后 → 按 `this.id` 是否存在动态选择 `updateKnowledgeRace` 或 `createKnowledgeRace` 提交竞赛表单（编辑时附加 `params.id`）。（`callId`: activitySet__knowledgeRaceEdit__c002__createKnowledgeRace, activitySet__knowledgeRaceEdit__c003__updateKnowledgeRace） → 结果：返回 `errno === 0` 时弹出 `$confirm` 询问是否返回上一级，点击「返回上级」调用 `returnBack()` 关闭页签并回退；失败时弹出 warning 提示。 （`src/views/activity/knowledgeRace/knowledgeRaceEdit.vue#L135-L152`）

### 点击返回关闭当前页签并退回上一页（`return_previous_page`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/activity/knowledgeRace/knowledgeRaceEdit.vue#L55`）
- **前置条件**：无前置校验，随时可点击。
  1. 条件：点击「返回」按钮时 → 执行 `mixin.js` 混入的 `returnBack()`，关闭当前页签并执行 `this.$router.go(-1)`。 → 结果：返回上一页面，不保存当前未提交改动。 （`src/views/activity/knowledgeRace/knowledgeRaceEdit.vue#L55`, `src/common/mixin.js#L423-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__knowledgeRaceEdit__c001__getKnowledgeRaceDetail` | 初始化/加载 | `GET /admin/knowledgeRace/getKnowledgeRaceDetail` | `dfb85557190610615f024cbc74e4c8722897c9dcbabe2a2a5efe17aa1d35d8c0` | if (!this.id) return; | `src/views/activity/knowledgeRace/knowledgeRaceEdit.vue#L105-L108` |
| `activitySet__knowledgeRaceEdit__c002__createKnowledgeRace` | 保存 | `POST /admin/knowledgeRace/createKnowledgeRace` | `9e102c24180ff9906a2cf14b605cdd823b09c65b2f5620db55146f2749077e29` | else of if (this.id) ; if (params.partakeNum > 100) return this.$message.warning('次数最多100次！') | `src/views/activity/knowledgeRace/knowledgeRaceEdit.vue#L139` |
| `activitySet__knowledgeRaceEdit__c003__updateKnowledgeRace` | 保存 | `POST /admin/knowledgeRace/updateKnowledgeRace` | `71a1dfa2e1d233693fb5783c0f25e08fca37c171bb80116fe997c2f6306f105f` | if (this.id) ; if (params.partakeNum > 100) return this.$message.warning('次数最多100次！') | `src/views/activity/knowledgeRace/knowledgeRaceEdit.vue#L139` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__knowledgeRaceEdit__c001__getKnowledgeRaceDetail` | `data.title` | `title` | 是 | - | `src/views/activity/knowledgeRace/knowledgeRaceEdit.vue#L111` |
| `activitySet__knowledgeRaceEdit__c001__getKnowledgeRaceDetail` | `data.partakeNum` | `partakeNum` | 是 | - | `src/views/activity/knowledgeRace/knowledgeRaceEdit.vue#L112` |
| `activitySet__knowledgeRaceEdit__c001__getKnowledgeRaceDetail` | `data.startTime` | `startTime` | 是 | - | `src/views/activity/knowledgeRace/knowledgeRaceEdit.vue#L113` |
| `activitySet__knowledgeRaceEdit__c001__getKnowledgeRaceDetail` | `data.endTime` | `endTime` | 是 | - | `src/views/activity/knowledgeRace/knowledgeRaceEdit.vue#L114` |
| `activitySet__knowledgeRaceEdit__c001__getKnowledgeRaceDetail` | `data.introduction` | `introduction` | 是 | - | `src/views/activity/knowledgeRace/knowledgeRaceEdit.vue#L115` |
| `activitySet__knowledgeRaceEdit__c001__getKnowledgeRaceDetail` | `data.rankRule` | `rankRule` | 是 | - | `src/views/activity/knowledgeRace/knowledgeRaceEdit.vue#L116` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__135Editor`（`src/components/135Editor.vue`，确定性：`confirmed`）

## 七、副作用与异常边界

- **[file_upload_cos]** `fullTask.setCosUrl / cosUploadFile`：保存竞赛时调用 `fullTask.setCosUrl` 将富文本介绍上传至 COS；源码另保留未绑定模板的 `httpRequestCos` 调用 `cosUploadFile`。（`src/views/activity/knowledgeRace/knowledgeRaceEdit.vue#L136`, `src/views/activity/knowledgeRace/knowledgeRaceEdit.vue#L154-L158`）
- **[api_mutation]** `src/api/knowledgeRace.js#createKnowledgeRace / updateKnowledgeRace`：按是否存在 `id` 动态调用创建或更新知识竞赛接口保存数据。（`src/views/activity/knowledgeRace/knowledgeRaceEdit.vue#L137-L139`）
- **[vuex_write]** `updateViewsTagTitle`：编辑模式下在 `mounted` 阶段更新顶部页签标题为「编辑知识赛题」。（`src/views/activity/knowledgeRace/knowledgeRaceEdit.vue#L99`, `src/common/mixin.js#L520-L522`）
- **[route_navigation]** `router.go(-1)`：保存成功后确认返回或点击「返回」按钮时关闭当前标签页并回退上一页。（`src/views/activity/knowledgeRace/knowledgeRaceEdit.vue#L55`, `src/views/activity/knowledgeRace/knowledgeRaceEdit.vue#L146`, `src/common/mixin.js#L423-L426`）

- **边界/异常**：点击「保存」时未填标题或提交次数非正整数 / 大于 100 → 分别弹出「请输入标题！」「请输入正确的次数！」「次数最多100次！」警告并中止提交；未对开始/结束时间先后顺序做前端校验。（`src/views/activity/knowledgeRace/knowledgeRaceEdit.vue#L131-L133`）
- **边界/异常**：保存时通过局部动态变量 `let api = this.id ? updateKnowledgeRace : createKnowledgeRace; api(params)` 调用 → 静态接口提取仅捕获直调的 `getKnowledgeRaceDetail`，保存接口为运行时二选一调用；保存成功弹窗点击「取消」时停留在当前编辑页。（`src/views/activity/knowledgeRace/knowledgeRaceEdit.vue#L137-L147`）
- **边界/异常**：源码定义了 `httpRequestCos` 方法调用 `cosUploadFile` → 模板中未绑定任何 `el-upload` 控件，且 `data()` 未声明 `thumbImg`，该方法为历史遗留未触发代码。（`src/views/activity/knowledgeRace/knowledgeRaceEdit.vue#L1-L58`, `src/views/activity/knowledgeRace/knowledgeRaceEdit.vue#L154-L158`）

## 八、待核实项与不确定性

- 无显式不确定项。
