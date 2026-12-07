# `/activitySet/electionEdit` — 活动管理 > 选举详情

- **`pageId`**：`activitySet__electionEdit` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/activity/election/electionEdit.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2318-L2325`

## 一、页面概览

该页面为「活动管理 / 选举详情」新建与编辑页（`/activitySet/electionEdit`），左侧菜单显隐受后端 `res.path` 控制，路由直达仅要求登录态且无超管级别拦截。页面按 `query.id` 区分新建态与编辑态：编辑态首屏拉取选举详情（`GET /admin/election/detail`）及已设投票人明细（`GET /admin/receiptMessage/getSendUserInfos`），且对选票分类、候选对象、投票人与「人员放开」开关的变更均即时调用后端接口落库，底部「保存基本信息」提交基础配置；新建态则在本地借助 `xhy-table`、`wEditor`、`msgUserList`、`fixed-bottom-btn` 维护草稿，点击「提交」一次性调用 `POST /admin/election/create` 创建选举。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 选举详情」（`/activitySet/electionEdit`），当后端 `res.path` 包含该路径时在左侧导航可见，通常由选举列表页点击新建（无参数）或编辑（携带 `?id=<选举ID>`）跳转进入。
- **URL 参数**：`query.id`：可选参数，选举记录 ID；有值时进入编辑模式并拉取选举详情，无值时进入新建模式。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/electionEdit`） · 静态隐藏：`False`
- 静态路由未设置 `meta.hidden`，由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/activitySet/electionEdit` 动态决定左侧菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录将重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫与 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问。

### 2.3 页内控件门控（`uiElementGuards`）
- 投票人区块的「添加」按钮与已选投票人列表仅在 `v-if="!isLimitUserReversed"`（即 `election.isLimitUser === true`、未开启人员放开）时渲染；当开启「人员放开」（`v-if="isLimitUserReversed"`）时隐藏添加按钮与投票人列表，改为展示「人员放开已开启，无需预设投票人」提示。
- 底部 `fixed-bottom-btn` 操作栏按 `v-if="!election.id"` 切换按钮：新建态显示「提交」，编辑态（`v-else`）显示「保存基本信息」；两者均展示「返 回」按钮。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：10 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 10 个后端接口均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：仅在 `$route.query.id` 存在（编辑模式）时 → 将 `query.id` 写入 `election.id` 并调用 `getElection()` 请求 `electionDetail({ id })` 获取选举基础信息、选票分类、候选对象与预设投票人 ID 列表。（覆盖 `callId`: activitySet__electionEdit__c001__electionDetail）；结果：若 `errno !== 0` 则弹出警告；成功时回填 `election`（`id`、`title`、`startTime`、`endTime`、`handSigned`、`isLimitUser`）、`electionOpt`（在 `xhy-table` 渲染）与 `subjects`。 （证据：`src/views/activity/election/electionEdit.vue#L60-L72`, `src/views/activity/election/electionEdit.vue#L173-L180`, `src/views/activity/election/electionEdit.vue#L252-L275`）
2. **[created]** 条件：仅在 `electionDetail` 成功返回且 `res.data.userIds` 非空时 → 调用 `getShowUserList(res.userIds)`，将 `userIds` 逗号拼接后请求 `getSendUserInfos({ shId, userIds })` 获取投票人姓名与手机号展示信息；若 `userIds` 为空则直接置空 `showUserList` 不发请求。（覆盖 `callId`: activitySet__electionEdit__c002__getSendUserInfos）；结果：格式化每组 `memberUsers`（补齐 `u.userId = u.id`）并写入 `showUserList` 在投票人卡片中展示。 （证据：`src/views/activity/election/electionEdit.vue#L274`, `src/views/activity/election/electionEdit.vue#L277-L297`）

## 四、用户核心交互流

### 新增、编辑或删除选票分类（`manage_election_options`）
- **触发入口**：`选票分类「添加」/ 行「编辑」「删除」图标 -> 弹窗「确 定」` / `@click="addOption" / @click="editOption(row, $index)" / @click="delOption(row, $index)" / @click="confirmOption()"`（`src/views/activity/election/electionEdit.vue#L58-L70`, `src/views/activity/election/electionEdit.vue#L123-L140`）
- **前置条件**：保存分类时：分类名称非空、在 `electionOpt` 中不重名，且 `option.electionNum` 通过 `$numVerify.nonnegative` 正整数校验。；删除分类时：当前 `electionOpt.length > 1`（至少保留一个）；编辑态需通过 `$confirm` 二次确认。
  1. 条件：点击选票分类弹窗「确 定」并通过校验，且处于编辑态（`this.election.id` 非空）时 → 调用 `saveElectionOptions({ ...this.option, shId, electionId })` 实时落库（新建态跳过接口直接操作本地数组）。（`callId`: activitySet__electionEdit__c003__saveElectionOptions） → 结果：编辑态成功返回后用 `res.data` 更新 `option`，随后新增或替换 `electionOpt` 对应项并关闭弹窗。 （`src/views/activity/election/electionEdit.vue#L299-L337`）
  2. 条件：点击行删除图标、`electionOpt.length > 1`，且处于编辑态（`this.election.id` 非空）并确认弹窗时 → 调用 `deleteElectionOptions({ id: row.id })` 删除后端选票分类（新建态不弹确认框也不调接口）。（`callId`: activitySet__electionEdit__c004__deleteElectionOptions） → 结果：接口返回 `errno === 0`（或新建态）时从 `electionOpt` 移除该行。 （`src/views/activity/election/electionEdit.vue#L339-L349`）

### 新增、编辑或删除候选对象（含富文本详情）（`manage_election_subjects`）
- **触发入口**：`候选对象「添加」/ 行「编辑」「删除」图标 -> 弹窗「确 定」` / `@click="addSub" / @click="editSub(item, index)" / @click="delSub(item, index)" / @click="confirmSub()"`（`src/views/activity/election/electionEdit.vue#L82-L95`, `src/views/activity/election/electionEdit.vue#L142-L159`）
- **前置条件**：保存候选对象时：`sub.subjectName` 非空且不与现有候选对象重名，`sub.subjectDesc.length <= 5000`。；删除候选对象时：`subjects.length > 1`（至少保留一个）；编辑态需通过 `$confirm` 二次确认。
  1. 条件：打开候选对象弹窗编辑并点击「确 定」通过校验时 → 打开弹窗时经 `fullTask.getHtmlStr` 加载富文本并在共享组件 `wEditor` 中编辑；确认时先经 `fullTask.setCosUrl` 转存富文本至 COS，随后仅在编辑态（`this.election.id` 非空）调用 `saveElectionSubject({ ...this.sub, shId, electionId })`。（`callId`: activitySet__electionEdit__c005__saveElectionSubject） → 结果：编辑态保存成功时回填 `res.data.id` 到 `sub.id`，更新 `subjects` 列表并关闭弹窗。 （`src/views/activity/election/electionEdit.vue#L149-L151`, `src/views/activity/election/electionEdit.vue#L353-L391`）
  2. 条件：点击候选对象删除图标、`subjects.length > 1`，且处于编辑态并确认删除弹窗时 → 调用 `deleteElectionSubject({ id: row.id })` 删除后端候选对象（新建态仅本地删除）。（`callId`: activitySet__electionEdit__c006__deleteElectionSubject） → 结果：接口成功（或新建态）后从 `subjects` 移除该候选对象。 （`src/views/activity/election/electionEdit.vue#L393-L404`）

### 切换投票人「人员放开」开关（`toggle_limit_user_switch`）
- **触发入口**：`人员放开开关` / `v-model="isLimitUserReversed" -> computed setter -> updateIsLimitUserStatus(!value)`（`src/views/activity/election/electionEdit.vue#L104-L105`, `src/views/activity/election/electionEdit.vue#L240-L249`）
- **前置条件**：仅编辑态（`this.election.id` 非空）会发起后端请求；新建态仅切换本地 `election.isLimitUser` 状态。
  1. 条件：仅在 `this.election.id` 非空时 → 计算属性 `isLimitUserReversed` 的 `set` 同步取反更新 `election.isLimitUser`，并调用 `updateIsLimitUser({ electionId, isLimitUser })`。（`callId`: activitySet__electionEdit__c010__updateIsLimitUser） → 结果：`errno === 0` 时提示「人员放开设置已更新」；业务失败或网络异常时提示错误并将 `election.isLimitUser` 回滚至原值。 （`src/views/activity/election/electionEdit.vue#L479-L504`）

### 通过选人弹窗配置预设投票人（`select_and_save_voters`）
- **触发入口**：`投票人「添加」-> 弹窗「确 定」` / `@click="addUser" -> @click="confirmUser()"`（`src/views/activity/election/electionEdit.vue#L106`, `src/views/activity/election/electionEdit.vue#L161-L171`）
- **前置条件**：未开启人员放开（`!isLimitUserReversed`）。；确认提交时 `sendUserList.length > 0`。
  1. 条件：点击「添加」按钮打开弹窗 → 深拷贝当前 `showUserList` 至 `sendUserList` 并打开投票人弹窗，内嵌共享组件 `msgUserList`（`type="chose"`）供勾选会员用户，实时同步 `@update:sendUserList`。 → 结果：用户可在弹窗内筛选并勾选投票人。 （`src/views/activity/election/electionEdit.vue#L161-L165`, `src/views/activity/election/electionEdit.vue#L406-L409`）
  2. 条件：点击「确 定」且 `sendUserList` 非空，在编辑态（`this.election.id` 非空）时 → 拍平提取有效 `userIds` 并调用 `saveElectionUsers({ shId, electionId, userIds })`（新建态跳过接口直接更新本地展示列表）。（`callId`: activitySet__electionEdit__c007__saveElectionUsers） → 结果：编辑态保存成功后（或新建态）深拷贝 `sendUserList` 写入 `showUserList` 并关闭弹窗。 （`src/views/activity/election/electionEdit.vue#L412-L430`）

### 提交新建选举或保存选举基本信息（`create_or_update_election`）
- **触发入口**：`提交（新建态）/ 保存基本信息（编辑态）/ 返 回` / `@click="addElection()" / @click="updateElection" / @click="returnBack()"`（`src/views/activity/election/electionEdit.vue#L173-L180`）
- **前置条件**：基础表单校验：`election.title` 与 `election.startTime` 必填；若填写了 `election.endTime`，则必须严格晚于 `election.startTime`（`endTime <= startTime` 时拦截）。；新建提交时：必须至少有 1 个选票分类和 1 个候选对象；当 `election.isLimitUser` 为真（未开启人员放开）时必须至少选择 1 名投票人。
  1. 条件：新建态（`!election.id`）点击「提交」并通过完整校验时 → 打包 `shId`、`election`、`options`、`userIds`、`subjects`，调用 `electionCreate` 创建选举。（`callId`: activitySet__electionEdit__c008__electionCreate） → 结果：展示后端提示信息；创建成功（`errno === 0`）后调用 `returnBack()` 关闭页签并返回上一页。 （`src/views/activity/election/electionEdit.vue#L432-L470`, `src/common/mixin.js#L423-L426`）
  2. 条件：编辑态（`election.id` 非空）点击「保存基本信息」并通过基础字段校验时 → 调用 `saveElection(election)` 提交选举主题、开始/结束时间、手写签名开关与人员限制状态。（`callId`: activitySet__electionEdit__c009__saveElection） → 结果：按 `res.errno === 0` 展示成功或警告提示，停留在当前编辑页。 （`src/views/activity/election/electionEdit.vue#L472-L477`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__electionEdit__c001__electionDetail` | getElection | `GET /admin/election/detail` | `bfd55cabcacc37a0b4229d802dbedf3068e899734359b4e07e2280da37a60455` | - | `src/views/activity/election/electionEdit.vue#L260` |
| `activitySet__electionEdit__c002__getSendUserInfos` | getShowUserList | `GET /admin/receiptMessage/getSendUserInfos` | `b5b3126582777209a179657fd5b0738d5eceb5c5ef7306ad0db4fb5d94f58a4c` | if (!userList \|\| userList.length === 0) { this.showUserList = []; return; } | `src/views/activity/election/electionEdit.vue#L288` |
| `activitySet__electionEdit__c003__saveElectionOptions` | 确 定 | `POST /admin/election/saveElectionOptions` | `35f69d0113af7708698aa41df8f079ad4198350a2ccb3c8fab0e75d453e29cc4` | if (!this.$numVerify.nonnegative(this.option.electionNum)) { return this.$message.warning('评选数量应为正整数'); ; if (this.election.id) | `src/views/activity/election/electionEdit.vue#L323` |
| `activitySet__electionEdit__c004__deleteElectionOptions` | el-button | `POST /admin/election/deleteElectionOptions` | `d1a5cc39b58eadf104ac4be2300c02e53a712d74fc3f0ee5e1d9c76a8ee96b79` | if (this.electionOpt.length === 1) return this.$message.warning('至少保留一个') ; if (this.election.id) | `src/views/activity/election/electionEdit.vue#L343` |
| `activitySet__electionEdit__c005__saveElectionSubject` | 确 定 | `POST /admin/election/saveElectionSubject` | `3a788cc0cc60e7f64103c3abec94a99117725582c43783a1f69a641903e0adaa` | if (this.sub.subjectDesc.length > 5000) return this.$message.warning('详细太长，请缩短一些！') ; if (this.election.id) | `src/views/activity/election/electionEdit.vue#L378` |
| `activitySet__electionEdit__c006__deleteElectionSubject` | el-button | `POST /admin/election/deleteElectionSubject` | `5dc53f07218bb16f05d6449af5f6d6c77ae79c783fe1b7915a2a7889965e9dc3` | if (this.subjects.length === 1) return this.$message.warning('至少保留一个') ; if (this.election.id) | `src/views/activity/election/electionEdit.vue#L398` |
| `activitySet__electionEdit__c007__saveElectionUsers` | 确 定 | `POST /admin/election/saveElectionUsers` | `506759406255a59f0328d22bf591508ce2bfd583c8a10122b1a4f5cf2f65eff4` | if (!this.sendUserList.length) return this.$message.warning('请选择投票人！') ; if (this.election.id) | `src/views/activity/election/electionEdit.vue#L422` |
| `activitySet__electionEdit__c008__electionCreate` | 提交 | `POST /admin/election/create` | `f43e13b0da13421496db01c14d47a06d32e8e22f8e8bf24b4742641a276bbf48` | if (!this.subjects.length) return this.$message.warning('请添加候选对象！') ; if (this.election.isLimitUser && !userIds.length) return this.$message.warning('请选择投票人！'); | `src/views/activity/election/electionEdit.vue#L449` |
| `activitySet__electionEdit__c009__saveElection` | 保存基本信息 | `POST /admin/election/saveElection` | `deb9fe8df43eabcb90df47db69b70ffe9648750264e7e40999d59759d528ccb6` | if (election === -1) return; | `src/views/activity/election/electionEdit.vue#L475` |
| `activitySet__electionEdit__c010__updateIsLimitUser` | updateIsLimitUserStatus | `GET /admin/election/updateIsLimitUser` | `a9cd4f1ad1a42176da2baf6d1781793c17cc26ec2216ca4e6f198b453e578a0c` | if (!this.election.id) { // 如果是新建选举，不需要调用API return; } | `src/views/activity/election/electionEdit.vue#L491` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__electionEdit__c001__electionDetail` | `data.election.id` | `election.id` | 是 | - | `src/views/activity/election/electionEdit.vue#L264` |
| `activitySet__electionEdit__c001__electionDetail` | `data.election.title` | `election.title` | 是 | - | `src/views/activity/election/electionEdit.vue#L265` |
| `activitySet__electionEdit__c001__electionDetail` | `data.election.startTime` | `election.startTime` | 是 | - | `src/views/activity/election/electionEdit.vue#L266` |
| `activitySet__electionEdit__c001__electionDetail` | `data.election.endTime` | `election.endTime` | 是 | - | `src/views/activity/election/electionEdit.vue#L267` |
| `activitySet__electionEdit__c001__electionDetail` | `data.election.handSigned` | `election.handSigned` | 是 | - | `src/views/activity/election/electionEdit.vue#L268` |
| `activitySet__electionEdit__c001__electionDetail` | `data.election.isLimitUser` | `election.isLimitUser` | 是 | - | `src/views/activity/election/electionEdit.vue#L269` |
| `activitySet__electionEdit__c001__electionDetail` | `data.electionOptions` | `electionOptions` | 是 | - | `src/views/activity/election/electionEdit.vue#L272` |
| `activitySet__electionEdit__c001__electionDetail` | `data.electionSubjects` | `electionSubjects` | 是 | - | `src/views/activity/election/electionEdit.vue#L273` |
| `activitySet__electionEdit__c001__electionDetail` | `data.userIds` | `userIds` | 是 | - | `src/views/activity/election/electionEdit.vue#L274` |
| `activitySet__electionEdit__c005__saveElectionSubject` | `data.id` | `id` | 是 | - | `src/views/activity/election/electionEdit.vue#L381` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
  - `comp__components__wEditor__wEditor`（`src/components/wEditor/wEditor.vue`，确定性：`confirmed`）
  - `comp__components__msgUserList__msgUserList`（`src/components/msgUserList/msgUserList.vue`，确定性：`conditional`）
  - `comp__components__util__fixedBottomBtn`（`src/components/util/fixedBottomBtn.vue`，确定性：`confirmed`）

## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/election/create`：新建模式下整单创建选举及其选票分类、候选对象与预设投票人。（`src/views/activity/election/electionEdit.vue#L449-L453`）
- **[api_mutation]** `POST /admin/election/saveElection`：编辑模式下更新选举基本信息。（`src/views/activity/election/electionEdit.vue#L475-L476`）
- **[api_mutation]** `POST /admin/election/saveElectionOptions`：编辑模式下即时新增或更新选票分类。（`src/views/activity/election/electionEdit.vue#L322-L327`）
- **[api_mutation]** `POST /admin/election/deleteElectionOptions`：编辑模式下即时删除指定选票分类。（`src/views/activity/election/electionEdit.vue#L341-L346`）
- **[api_mutation]** `POST /admin/election/saveElectionSubject`：编辑模式下将候选对象详情经 COS 转存后即时保存候选对象。（`src/views/activity/election/electionEdit.vue#L375-L382`）
- **[api_mutation]** `POST /admin/election/deleteElectionSubject`：编辑模式下即时删除指定候选对象。（`src/views/activity/election/electionEdit.vue#L396-L401`）
- **[api_mutation]** `POST /admin/election/saveElectionUsers`：编辑模式下即时覆盖保存预设投票人名单。（`src/views/activity/election/electionEdit.vue#L414-L425`）
- **[api_mutation]** `GET /admin/election/updateIsLimitUser`：编辑模式下切换「人员放开」开关时通过 GET 请求即时更新 `isLimitUser` 状态。（`src/views/activity/election/electionEdit.vue#L480-L504`）
- **[shared_component_open]** `comp__components__msgUserList__msgUserList`：点击投票人「添加」打开选人弹窗并内嵌 `msgUserList` 共享组件。（`src/views/activity/election/electionEdit.vue#L161-L165`）
- **[route_navigation]** `$router.go(-1)`：新建选举成功或点击「返 回」时调用 `returnBack()` 关闭页签并回退历史记录。（`src/views/activity/election/electionEdit.vue#L178`, `src/views/activity/election/electionEdit.vue#L451-L453`, `src/common/mixin.js#L423-L426`）

- **边界/异常**：编辑态删除选票分类或候选对象时在 `$confirm` 弹窗点击取消 → `await this.$confirm(...)` 抛出未捕获的 Promise rejection 中断函数执行，不会触发删除接口调用。（`src/views/activity/election/electionEdit.vue#L341-L343`, `src/views/activity/election/electionEdit.vue#L396-L398`）
- **边界/异常**：候选对象详情超长或选票分类/候选对象名称重复 → 重名时提示「分类名称已存在」或「候选对象已存在」；详情字符长度超过 5000 时提示「详细太长，请缩短一些！」并阻断保存。（`src/views/activity/election/electionEdit.vue#L315-L320`, `src/views/activity/election/electionEdit.vue#L370-L374`）
- **边界/异常**：编辑态仅剩 1 条选票分类或 1 个候选对象时尝试删除 → 前端提示「至少保留一个」并阻断删除。（`src/views/activity/election/electionEdit.vue#L340`, `src/views/activity/election/electionEdit.vue#L394`）
- **边界/异常**：编辑态切换「人员放开」开关接口返回非 0 或网络异常 → 弹出错误提示并自动把 `election.isLimitUser` 还原为切换前的状态，防止界面与后端不一致。（`src/views/activity/election/electionEdit.vue#L494-L503`）

## 八、待核实项与不确定性

- 无显式不确定项。
