# `/activitySet/activitySportsResult` — 活动管理 > 赛事成绩

- **`pageId`**：`activitySet__activitySportsResult` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/activityList/sports/activitySportsResult.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1918-L1925`

## 一、页面概览

该页面为「活动管理 / 赛事成绩」管理页（`/activitySet/activitySportsResult`），左侧菜单显隐受后端 `res.path` 控制，路由直达仅校验登录态且无超管级别拦截。首屏按 `query.id` 拉取活动详情（`GET /admin/activity/{*}/detailV3`），再并发查询参赛成绩列表、活动分组及可选项目/环节，支持标准比赛模式与象棋比赛模式切换；用户可筛选排序、在线录入/修改成绩与名次奖项（`POST /admin/activity/updateAgendaUser`），并通过共享组件 `member-import` 批量导入成绩或通过 `add-or-edit-cert` 颁发/编辑参赛证书。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 赛事成绩」（`/activitySet/activitySportsResult`），当后端 `res.path` 包含该路径时在左侧菜单可见，通常从活动列表携带 `?id=<活动ID>` 跳转进入。
- **URL 参数**：`query.id`：必填业务上下文，表示目标活动 ID，用于查询活动详情、活动环节、参赛成绩列表以及传递给成绩导入组件。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/activitySportsResult`） · 静态隐藏：`False`
- 静态路由未配置 `meta.hidden`，由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/activitySet/activitySportsResult` 动态决定左侧导航显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未配置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问。

### 2.3 页内控件门控（`uiElementGuards`）
- 比赛模式切换下拉框仅在 `v-if="showCHChessSwitch && (activityType * 1 === 4 || activityType * 1 === 5)"` 成立时显示（`showCHChessSwitch = Boolean((activityType * 1 === 4 || activityType * 1 === 5) && needSign === 2 && path)`），提供 `1`（标准比赛模式）与 `2`（象棋比赛模式）；满足条件时初始化默认置 `matchModel = 2`。
- 「成绩导入」按钮、表格「号码布」「比赛成绩」「名次奖项」「操作」列以及行内「成绩」按钮均仅在 `v-if="matchModel === 1"`（标准比赛模式）下渲染。
- 当 `v-if="matchModel === 2"`（象棋比赛模式）时，表格动态渲染接口返回 `extraRaceResultFieldList` 聚合生成的 `labelList` 扩展列，不展示标准模式成绩列与操作列。
- 活动项目/环节下拉筛选框仅在 `v-if="agendaList.length"` 时显示，占位符根据 `activityType === 4 || activityType === 5` 动态显示为「选择活动项目」或「选择活动环节」。
- 行内证书操作按钮受外层 `v-if="activityCertId"`（活动已关联证书）控制：当 `row.mcId !== '0' && row.mcId > 0` 时渲染绿色「已发证」按钮，否则渲染「发证」按钮。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 5 个后端接口均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 读取 `this.$route.query.id` 赋值给 `id`，随后调用 `activityDetail({ shId }, this.id)` 拉取活动详情（底层响应经 `flattenActivityDetailVo` 扁平化）。（覆盖 `callId`: activitySet__activitySportsResult__c001__activityDetail）；结果：若 `errno !== 0` 则弹出警告并中止后续初始化；成功时写入 `suId`、`activityName`、`activityType`、`activityCertId`、`agendaTit`，并根据 `(activityType * 1 === 4 || activityType * 1 === 5) && needSign === 2 && path` 计算 `showCHChessSwitch`（为真时将 `matchModel` 设为 `2`）。 （证据：`src/views/activity/activityList/sports/activitySportsResult.vue#L161-L183`）
2. **[created]** 条件：仅在 `activityDetail` 返回 `res.errno === 0` 时 → 并发调用 `requestList()`（拉取参赛成绩分页列表）、`getNeedChosenAgenda()`（拉取可选活动项目/环节）与 `getGroupList()`（按 `suId` 拉取报名分组列表）。（覆盖 `callId`: activitySet__activitySportsResult__c004__getActivityAgendaUsers, activitySet__activitySportsResult__c003__needChosenAgenda, activitySet__activitySportsResult__c002__getActivityGroupList）；结果：更新成绩表格 `list` 与 `total`（若 `showCHChessSwitch` 为真则收集各行 `extraRaceResultFieldList` 去重生成动态列头 `labelList`），并填充 `agendaList` 与 `groupList` 下拉选项。 （证据：`src/views/activity/activityList/sports/activitySportsResult.vue#L184-L197`, `src/views/activity/activityList/sports/activitySportsResult.vue#L234-L241`, `src/views/activity/activityList/sports/activitySportsResult.vue#L248-L284`）

## 四、用户核心交互流

### 筛选分组/项目、切换排序与分页查询赛事成绩（`filter_sort_and_paginate_results`）
- **触发入口**：`排序方式下拉 / 分组下拉 / 活动项目（环节）下拉 / 底部分页器` / `@change="requestList" / @change="_search" / @current-change="requestList" / @size-change="_search"`（`src/views/activity/activityList/sports/activitySportsResult.vue#L7-L22`, `src/views/activity/activityList/sports/activitySportsResult.vue#L31-L36`, `src/views/activity/activityList/sports/activitySportsResult.vue#L80-L82`）
- **前置条件**：活动项目/环节下拉框仅在 `agendaList.length > 0` 时展示。
  1. 条件：切换活动项目/环节或修改每页条数（`_search`）时先重置 `page = 1`；切换排序方式、分组或翻页时直接保留当前 `page` → 组装 `shId`、`activityId`、`suId`、`page`、`size`、`sortBy`、`groupId`（及非空时的 `agendaId`），调用 `getActivityAgendaUsers` 查询参赛人员成绩。（`callId`: activitySet__activitySportsResult__c004__getActivityAgendaUsers） → 结果：成功时刷新 `list`、`total` 与象棋模式扩展列 `labelList`；`errno !== 0` 时弹出 warning 提示。 （`src/views/activity/activityList/sports/activitySportsResult.vue#L243-L284`）

### 录入或修改单个参赛者比赛成绩与名次奖项（`edit_participant_result`）
- **触发入口**：`成绩 -> 确 定` / `@click="updataRes(row)" -> @click="submitResult"`（`src/views/activity/activityList/sports/activitySportsResult.vue#L62`, `src/views/activity/activityList/sports/activitySportsResult.vue#L85-L100`）
- **前置条件**：当前处于标准比赛模式（`matchModel === 1`）。
  1. 条件：点击表格行「成绩」按钮时 → 执行 `updataRes(row)`，回填当前行的 `result`、`prize`、`id` 至弹窗表单并打开「参赛成绩」弹窗（`resultVis = true`）。 → 结果：展示编辑成绩弹窗，用户可输入或清空比赛成绩与名次奖项。 （`src/views/activity/activityList/sports/activitySportsResult.vue#L85-L99`, `src/views/activity/activityList/sports/activitySportsResult.vue#L286-L291`）
  2. 条件：点击弹窗「确 定」按钮时 → 调用 `updateActivityAgendaUser` 提交 `shId`、`id`、`prize`、`result`。（`callId`: activitySet__activitySportsResult__c005__updateActivityAgendaUser） → 结果：按 `res.errno === 0` 展示成功或警告提示；成功时关闭弹窗（`resultVis = false`）。 （`src/views/activity/activityList/sports/activitySportsResult.vue#L293-L305`）
  3. 条件：仅在 `updateActivityAgendaUser` 返回 `res.errno === 0` 时 → 重新调用 `requestList()` 刷新参赛成绩表格。（`callId`: activitySet__activitySportsResult__c004__getActivityAgendaUsers） → 结果：表格刷新为最新成绩与名次奖项。 （`src/views/activity/activityList/sports/activitySportsResult.vue#L302`）

### 通过共享导入组件批量导入赛事成绩（`import_race_results`）
- **触发入口**：`成绩导入` / `@click="gradeImport"`（`src/views/activity/activityList/sports/activitySportsResult.vue#L30`, `src/views/activity/activityList/sports/activitySportsResult.vue#L104-L105`）
- **前置条件**：当前处于标准比赛模式（`matchModel === 1`）。
  1. 条件：无条件 → 调用共享组件 `member-import`（`importType="raceResults"`、`:activityId="id"`）实例方法 `clickImport()` 打开成绩导入弹窗。 → 结果：由 `member-import` 承接模板下载与成绩 Excel 上传导入。 （`src/views/activity/activityList/sports/activitySportsResult.vue#L104-L105`, `src/views/activity/activityList/sports/activitySportsResult.vue#L306-L308`）
  2. 条件：共享组件触发 `@importSuccess` 事件后 → 执行 `importSuccess()` 重新调用 `requestList()` 刷新赛事成绩列表。（`callId`: activitySet__activitySportsResult__c004__getActivityAgendaUsers） → 结果：列表同步展示批量导入后的成绩数据。 （`src/views/activity/activityList/sports/activitySportsResult.vue#L105`, `src/views/activity/activityList/sports/activitySportsResult.vue#L310-L312`）

### 为参赛者颁发证书或编辑已发证书（`issue_or_edit_cert`）
- **触发入口**：`发证 / 已发证` / `@click="addCert(row)" / @click="certEdit(row)"`（`src/views/activity/activityList/sports/activitySportsResult.vue#L63-L67`, `src/views/activity/activityList/sports/activitySportsResult.vue#L102`）
- **前置条件**：当前处于标准比赛模式（`matchModel === 1`）且活动已配置证书模板（`activityCertId` 非空）。；点击「已发证」要求行记录存在有效证书 ID（`row.mcId !== '0' && row.mcId > 0`）。
  1. 条件：点击「发证」且 `activityCertId` 非空时调用 `addCert(row)`；点击「已发证」且 `row.mcId` 非空时调用 `certEdit(row)` → 分别调用共享组件 `add-or-edit-cert` 的 `addCertByIdOpen({ certId, certSubject, signUserId, requestParams })` 或 `editCertOpen({ mcId: row.mcId })` 打开证书弹窗。 → 结果：打开证书颁发或编辑弹窗，由共享组件完成证书保存。 （`src/views/activity/activityList/sports/activitySportsResult.vue#L102`, `src/views/activity/activityList/sports/activitySportsResult.vue#L208-L232`）
  2. 条件：共享组件保存完成后触发 `@afterSubmit` 事件时 → 重新执行 `requestList()` 拉取最新成绩列表与发证状态。（`callId`: activitySet__activitySportsResult__c004__getActivityAgendaUsers） → 结果：更新对应行的 `mcId` 与「已发证 / 发证」按钮状态。 （`src/views/activity/activityList/sports/activitySportsResult.vue#L102`）

### 关闭标签页并返回上一页（`return_previous_page`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/activity/activityList/sports/activitySportsResult.vue#L37`）
  1. 条件：无条件 → 执行来自 `src/common/mixin.js` 的 `returnBack()`，关闭当前页签并调用 `this.$router.go(-1)` 返回上一路由。 → 结果：关闭当前标签页并回退至上游页面。 （`src/common/mixin.js#L423-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__activitySportsResult__c001__activityDetail` | 初始化 | `GET /admin/activity/{*}/detailV3` | `675ee4dc9551bc3916c62ba16a89e963407f02b37dcd060eae934284721e76fc` | - | `src/views/activity/activityList/sports/activitySportsResult.vue#L165-L167` |
| `activitySet__activitySportsResult__c002__getActivityGroupList` | getGroupList | `GET /admin/activity/groupList` | `0e326d6310125a82b742a54d2a29095c03559efb8a2b320b71442140e2393b2c` | - | `src/views/activity/activityList/sports/activitySportsResult.vue#L191-L193` |
| `activitySet__activitySportsResult__c003__needChosenAgenda` | getNeedChosenAgenda | `GET /admin/activity/needChosenAgenda` | `cd0931a2fb8a652142d88593c5ce68ef0f009752b1ffe1ee78115e6cc77db5c0` | - | `src/views/activity/activityList/sports/activitySportsResult.vue#L235-L237` |
| `activitySet__activitySportsResult__c004__getActivityAgendaUsers` | 请选择排序方式 | `GET /admin/activity/agendaUsers` | `75039ecaf464578c2e229aff926374a987408f3e4104b6211d677e2d78915276` | - | `src/views/activity/activityList/sports/activitySportsResult.vue#L262` |
| `activitySet__activitySportsResult__c005__updateActivityAgendaUser` | 确 定 | `POST /admin/activity/updateAgendaUser` | `c38bd658e2313490e85f5b17dd58bc31a9d2b086627782cdb5c7ce4f934c3844` | - | `src/views/activity/activityList/sports/activitySportsResult.vue#L294-L299` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__activitySportsResult__c001__activityDetail` | `<untraceable>` | `activityJump.path` | 否 | `src/views/activity/activityList/constants/activityEditConstants.js#flattenActivityDetailVo` | `src/views/activity/activityList/sports/activitySportsResult.vue#L172` |
| `activitySet__activitySportsResult__c001__activityDetail` | `data.signUpInfo.id` | `suId` | 是 | `src/views/activity/activityList/constants/activityEditConstants.js#flattenActivityDetailVo` | `src/views/activity/activityList/sports/activitySportsResult.vue#L178`, `src/views/activity/activityList/constants/activityEditConstants.js#L327`, `src/views/activity/activityList/constants/activityEditConstants.js#L343` |
| `activitySet__activitySportsResult__c001__activityDetail` | `<untraceable>` | `title` | 否 | `src/views/activity/activityList/constants/activityEditConstants.js#flattenActivityDetailVo` | `src/views/activity/activityList/sports/activitySportsResult.vue#L179` |
| `activitySet__activitySportsResult__c001__activityDetail` | `<untraceable>` | `activityType` | 否 | `src/views/activity/activityList/constants/activityEditConstants.js#flattenActivityDetailVo` | `src/views/activity/activityList/sports/activitySportsResult.vue#L180` |
| `activitySet__activitySportsResult__c001__activityDetail` | `<untraceable>` | `certId` | 否 | `src/views/activity/activityList/constants/activityEditConstants.js#flattenActivityDetailVo` | `src/views/activity/activityList/sports/activitySportsResult.vue#L181` |
| `activitySet__activitySportsResult__c004__getActivityAgendaUsers` | `data.list` | `list` | 是 | - | `src/views/activity/activityList/sports/activitySportsResult.vue#L265` |
| `activitySet__activitySportsResult__c004__getActivityAgendaUsers` | `data.total` | `total` | 是 | - | `src/views/activity/activityList/sports/activitySportsResult.vue#L282` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__certComponents__addOrEditCert`（`src/components/certComponents/addOrEditCert.vue`，确定性：`conditional`）
  - `comp__components__memberImport__memberImport`（`src/components/memberImport/memberImport.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/activity/updateAgendaUser`：提交修改参赛人员的比赛成绩 `result` 与名次奖项 `prize`。（`src/views/activity/activityList/sports/activitySportsResult.vue#L294-L304`）
- **[shared_component_open]** `comp__components__certComponents__addOrEditCert`：通过 `certRef` 打开证书颁发/编辑弹窗，并在提交后刷新本页列表。（`src/views/activity/activityList/sports/activitySportsResult.vue#L214-L231`）
- **[shared_component_open]** `comp__components__memberImport__memberImport`：通过 `past-member-import` 打开赛事成绩 Excel 批量导入流程，并在导入成功后刷新本页列表。（`src/views/activity/activityList/sports/activitySportsResult.vue#L306-L312`）
- **[route_navigation]** `$router.go(-1)`：点击「返回」时关闭当前页签并回退历史栈。（`src/common/mixin.js#L423-L426`）

- **边界/异常**：切换排序方式或切换分组时处于第 2 页及以上 → 排序与分组下拉框 `@change` 直接绑定 `requestList` 而非 `_search`，不会将 `page` 重置为 1，筛选结果变少时可能出现当前页为空。（`src/views/activity/activityList/sports/activitySportsResult.vue#L7-L22`, `src/views/activity/activityList/sports/activitySportsResult.vue#L243-L246`）
- **边界/异常**：`activityDetail` 返回 `res.errno !== 0` → 弹出 `res.errmsg` 警告并提前返回，不再触发 `requestList`、`getNeedChosenAgenda` 和 `getGroupList`。（`src/views/activity/activityList/sports/activitySportsResult.vue#L168-L186`）
- **边界/异常**：编辑成绩弹窗未做非空校验即点击「确 定」 → 前端允许提交空 `result` 或空 `prize`，直接调用 `updateActivityAgendaUser` 由后端决定是否接受。（`src/views/activity/activityList/sports/activitySportsResult.vue#L293-L305`）

## 八、待核实项与不确定性

- **[untraceable_response_transform]**（`refId=activitySet__activitySportsResult__d001`）：`activityDetail`（`activitySet__activitySportsResult__c001__activityDetail`）响应经 `flattenActivityDetailVo` 双轨展开/重塑（仅在存在 `vo.activity` 时扁平化，否则原样透传），导致 `activityJump.path`、`title`、`activityType`、`certId` 无法在静态契约中唯一追溯原始响应路径。（`src/views/activity/activityList/sports/activitySportsResult.vue#L165-L181`）
