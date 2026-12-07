# `/activitySet/activityGiven` — 活动管理 > 企业码

- **`pageId`**：`activitySet__activityGiven` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/activity/activityList/sign/activityGiven.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1961-L1969`

## 一、页面概览

该页面为「活动管理 / 企业码」管理页（`/activitySet/activityGiven`），静态配置 `meta.hidden: true` 并受后端菜单 `res.path` 控制导航显隐，路由直达仅要求已登录态且不按 `res.path` 拦截。首屏自动调用 `GET /admin/signUp/givenList` 加载企业码/赠送码/渠道码分页列表，支持按类别/事项（`GET /admin/signUp/lastSignInfos` 联想）、类型与关键字筛选，行内弹出编辑名额（`POST /admin/signUp/updateBuyNum`）、单条/批量赠票（`sign-given-ticket`）、新增与删除渠道码（`POST /admin/signUp/generateDisCode`、`POST /admin/signUp/deleteCode`）、查看报名详情及表单答卷（`answer-vis`）与报名审核（`POST /admin/signUp/auditRequest`），脚本中同时保留了取消报名、删除申请及自跳转企业码方法。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 企业码」（`/activitySet/activityGiven`），静态配置 `meta.hidden: true`，通常由活动/报名管理页跳转或后端菜单下发入口进入，页面右上角提供「返 回」按钮关闭当前标签页并后退。
- **URL 参数**：本页面源码未在初始化或方法中读取 `$route.query` 或 `$route.params`（脚本内保留的 `gotoActivityGiven` 方法会携带 `query.suId` 跳转至本路由 `/activitySet/activityGiven`）。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/activityGiven`） · 静态隐藏：`True`
- 静态路由配置了 `meta.hidden: true`，并由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/activitySet/activityGiven` 动态决定左侧菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接通过 URL 访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 列表「类型」列根据 `scope.row.pyId*1 === -1` 渲染「赠送」，`scope.row.pyId*1 === -2` 渲染「渠道」，其余情况渲染「购买」。
- 列表「名额」列在 `scope.row.buyNum * 1 === -1` 时直接显示「不限」，否则渲染可点击编辑名额的 `el-popover`。
- 列表操作列「删除」按钮需同时满足权限指令 `v-perm="'activityGiven.delete'"` 与条件 `v-if="scope.row.pyId*1 < 0"`（仅赠送与渠道记录显示）。
- 报名详情弹窗顶部：二维码区域仅在 `v-if="activityFeeDetailObj.qrCode"` 时渲染，标题按 `activityFeeDetailObj.codeType === 'signUp'` 区分「企业码」或「分销码」；「申领名额」仅在 `v-if="activityFeeDetailObj.codeType === 'signUp'"` 时渲染。
- 报名详情弹窗表格「姓名」列中的红色星标（报名操作人）受 `v-show="scope.row.registrationId * 1 === -1"` 控制。
- 报名详情弹窗底部「审核」按钮仅在 `v-if="regReviewObj.auditStatus ===  0"` 时渲染；报名审核弹窗中的会员职务括号仅在 `v-if="regReviewObj.jobName"` 时渲染。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：10 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 10 处前端调用点全部命中后端契约（共 10 条路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 调用 `requestList()`，传入 `shId`、`page=1`、`size=10` 及筛选参数（`buyType`、`keyword`、`suId`、`type` 为空时传 `null`），请求 `givenList` 拉取企业码分页列表。（覆盖 `callId`: activitySet__activityGiven__c002__givenList）；结果：若 `res.errno !== 0` 则弹出警告；成功时计算序号并对每项 `username` 执行 `decodeURI`，更新 `list`、`total` 与 `givenBuyNum`；若当前页非第 1 页且返回列表为空，则自动 `page - 1` 后递归重新请求。 （证据：`src/views/activity/activityList/sign/activityGiven.vue#L308-L310`, `src/views/activity/activityList/sign/activityGiven.vue#L350-L382`）
2. **[mounted]** 条件：无条件 → 挂载顶部两个共享赠票组件 `sign-given-ticket`（普通赠票与 `type="batch"` 批量赠票）以及底部共享表单答卷查看组件 `answer-vis`（`ref="answer"`），并从 Vuex 读取 `adminInfo`、从 `src/common/mixin.js` 混入分页规格与 `returnBack` 能力。；结果：完成赠票操作入口、个人报名表单查看器及公共能力初始化。 （证据：`src/views/activity/activityList/sign/activityGiven.vue#L33-L34`, `src/views/activity/activityList/sign/activityGiven.vue#L224`, `src/views/activity/activityList/sign/activityGiven.vue#L245-L252`）

## 四、用户核心交互流

### 按类别/事项、类型、关键字筛选及分页查询企业码列表（`filter_search_and_paginate_given_list`）
- **触发入口**：`类别下拉 / 事项联想输入框 / 类型下拉 / 单位或姓名输入框 / 底部分页器` / `@change="_search('type')" / :fetch-suggestions="searchSubjectName" / @select="selectSubject" / @clear="autocompleteBlur" / @change="_search" / @input="_search" / @current-change="requestList" / @size-change="_search"`（`src/views/activity/activityList/sign/activityGiven.vue#L8-L25`, `src/views/activity/activityList/sign/activityGiven.vue#L29-L31`, `src/views/activity/activityList/sign/activityGiven.vue#L113-L117`）
- **前置条件**：类别下拉支持 `''`（全部）、`1`（活动）、`2`（培训）、`3`（考试）；类型下拉支持 `''`（全部）、`1`（赠送）、`2`（购买）、`3`（渠道）。
  1. 条件：在顶部「类别/事项」联想输入框聚焦或输入事项名称时 → 执行 `searchSubjectName` -> `getLastSignInfos(title, false)`，调用 `lastSignInfos` 获取候选事项列表，为每项附加 `value = item.title` 并在头部插入 `{value: '全部事项', id: 0}` 后回调展示。（`callId`: activitySet__activityGiven__c003__lastSignInfos） → 结果：展示匹配的最近事项下拉候选并缓存至 `lastSignInfoListMap[this.type]`。 （`src/views/activity/activityList/sign/activityGiven.vue#L394-L420`）
  2. 条件：切换类别（先清空 `suId` 和 `subjectName`）、选中事项、清空事项输入框、切换类型、输入关键字或修改分页参数时 → 筛选或每页条数变更经 `_search` 将 `page` 重置为 1 后调用 `requestList()`，翻页直接调用 `requestList()`，向 `givenList` 请求企业码分页数据。（`callId`: activitySet__activityGiven__c002__givenList） → 结果：刷新企业码列表、总数量 `total` 与总名额 `givenBuyNum`。 （`src/views/activity/activityList/sign/activityGiven.vue#L350-L391`, `src/views/activity/activityList/sign/activityGiven.vue#L423-L426`, `src/views/activity/activityList/sign/activityGiven.vue#L572-L575`）

### 行内修改企业码名额（`edit_row_buy_num`）
- **触发入口**：`名额列编辑图标（el-popover）` / `@after-enter="editNum = scope.row.buyNum" / @hide="saveBuyNum(scope)"`（`src/views/activity/activityList/sign/activityGiven.vue#L62-L87`）
- **前置条件**：目标行 `scope.row.buyNum * 1 !== -1`（非「不限」名额）。；目标行存在 `row.requestId`，修改后的 `editNum` 与原 `row.buyNum` 不同，且 `editNum >= row.registerCount`。
  1. 条件：弹出层关闭触发 `saveBuyNum`，且 `row.requestId` 存在、`editNum !== row.buyNum` 且 `editNum >= row.registerCount` 时 → 调用 `updateBuyNum` 提交 `requestId`、`buyNum: this.editNum` 与 `shId`。（`callId`: activitySet__activityGiven__c001__updateBuyNum） → 结果：若 `res.errno === 0`，原地更新该行 `row.buyNum` 并通过 `list.splice` 刷新视图、提示「名额已修改」并清空 `editNum`；失败时警告提示 `res.errmsg`。 （`src/views/activity/activityList/sign/activityGiven.vue#L313-L339`）

### 通过共享赠票组件单条或批量赠票并刷新列表（`gift_ticket_via_shared_component`）
- **触发入口**：`sign-given-ticket（单条赠票 / 批量赠票）` / `@signUpTicketCallBack="_search"`（`src/views/activity/activityList/sign/activityGiven.vue#L33-L34`）
- **前置条件**：在顶部工具栏中点击 `sign-given-ticket` 共享组件内部按钮完成赠票流程。
  1. 条件：共享组件 `sign-given-ticket` 完成赠票并触发 `signUpTicketCallBack` 事件时 → 执行 `_search()` 将页码重置为 1 并重新请求 `givenList`。（`callId`: activitySet__activityGiven__c002__givenList） → 结果：列表刷新展示新生成的赠送企业码记录。 （`src/views/activity/activityList/sign/activityGiven.vue#L33-L34`, `src/views/activity/activityList/sign/activityGiven.vue#L384-L391`）

### 弹窗添加渠道码（分销码）（`add_distribution_code`）
- **触发入口**：`添加渠道码 / 确 定 / 取 消` / `@click="addDistributionCode()" / :fetch-suggestions="searchSubjectNameDistribution" / @select="selectSubjectDistribution" / @click="confirmAddDisCode"`（`src/views/activity/activityList/sign/activityGiven.vue#L36`, `src/views/activity/activityList/sign/activityGiven.vue#L197-L222`）
- **前置条件**：必须在弹窗中通过事项联想选择目标事项（`distribution.suId` 非空）并填写分销单位名称（`disCompanyName` 非空）。
  1. 条件：点击「添加渠道码」打开弹窗后，在弹窗内搜索事项时 → `addDistributionCode()` 打开弹窗并清空 `disCompanyName`；输入事项名称触发 `searchSubjectNameDistribution` -> `getLastSignInfos(title, 1)`，按 `distribution.type` 调用 `lastSignInfos` 获取可选事项（不追加「全部事项」），选中后写入 `distribution.suId`。（`callId`: activitySet__activityGiven__c003__lastSignInfos） → 结果：完成渠道码关联事项选择。 （`src/views/activity/activityList/sign/activityGiven.vue#L394-L420`, `src/views/activity/activityList/sign/activityGiven.vue#L559-L570`）
  2. 条件：点击「确 定」（带 `v-prevent-re-click`）且 `distribution.suId` 与 `disCompanyName` 均非空时 → 调用 `generateDisCode` 传入 `shId`、`suId: this.distribution.suId` 与 `disCompanyName` 创建渠道码。（`callId`: activitySet__activityGiven__c010__generateDisCode） → 结果：根据 `res.errno === 0` 弹出成功或警告提示；成功时关闭弹窗（`distributionVis = false`）。 （`src/views/activity/activityList/sign/activityGiven.vue#L578-L592`）
  3. 条件：仅在 `generateDisCode` 返回 `res.errno === 0` 时 → 调用 `requestList()` 刷新企业码列表。（`callId`: activitySet__activityGiven__c002__givenList） → 结果：主表格更新显示新建的渠道码记录。 （`src/views/activity/activityList/sign/activityGiven.vue#L588-L591`）

### 删除赠送或渠道码记录（`delete_distribute_code`）
- **触发入口**：`删除` / `@click="deleteDistributeCode(scope.row)"`（`src/views/activity/activityList/sign/activityGiven.vue#L105-L107`）
- **前置条件**：当前账号具备按钮权限 `activityGiven.delete` 且目标行 `scope.row.pyId*1 < 0`。；需通过二次确认弹窗「您确定要删除吗？删除后关联数据会丢失且不可恢复，请谨慎操作！」。
  1. 条件：用户在 `$confirm` 弹窗点击确认后 → 调用 `deleteCode` 传入 `codeId: row.codeId` 与 `shId: getShId()` 删除对应编码记录。（`callId`: activitySet__activityGiven__c008__deleteCode） → 结果：根据 `res.errno === 0` 展示成功或警告消息提示。 （`src/views/activity/activityList/sign/activityGiven.vue#L497-L505`）
  2. 条件：`deleteCode` 返回后无条件执行 → 调用 `requestList()` 重新加载主列表。（`callId`: activitySet__activityGiven__c002__givenList） → 结果：刷新表格数据，若当前页变空且非首页则自动回退上一页。 （`src/views/activity/activityList/sign/activityGiven.vue#L506`）

### 查看报名详情、查看个人答卷与提交报名审核（`view_fee_detail_and_audit_registration`）
- **触发入口**：`报名详情 / 查看 / 审核 / 通 过 / 拒 绝` / `@click="feeDetail(scope.row)" / @click="userSignUpDetail(scope.row)" / @click="handleClickFee(1)" / @click="handleSignReview(1)" / @click="handleSignReview(0)"`（`src/views/activity/activityList/sign/activityGiven.vue#L103`, `src/views/activity/activityList/sign/activityGiven.vue#L157`, `src/views/activity/activityList/sign/activityGiven.vue#L166-L168`, `src/views/activity/activityList/sign/activityGiven.vue#L192-L193`）
- **前置条件**：进入审核弹窗需满足 `regReviewObj.auditStatus === 0`（待审核）。；点击「拒 绝」时 `regReviewNote` 不可为空且需通过 `$confirm('是否拒绝该会员报名？')` 二次确认。
  1. 条件：点击行操作「报名详情」或详情弹窗内翻页时 → 打开 `activityFeeDetailVis` 弹窗，按 `row.requestId` 是否存在动态选用 `signUpDetail`（`codeType='signUp'`）或 `getSignUpDetailByDisCodeId`（`codeType='distribution'`）拉取关联报名人分页列表，并同步赋值 `regReviewObj` 与 `regReviewNote`。（`callId`: activitySet__activityGiven__c006__getSignUpDetailByDisCodeId, activitySet__activityGiven__c007__signUpDetail） → 结果：在弹窗中展示企业码/分销码二维码、名额、已报名人数与报名人员明细表。 （`src/views/activity/activityList/sign/activityGiven.vue#L161-L163`, `src/views/activity/activityList/sign/activityGiven.vue#L469-L494`）
  2. 条件：在报名详情弹窗中点击某报名人行的「查看」时 → 调用共享组件实例方法 `this.$refs.answer.getList({userId: row.userId, formId, subjectType, recordId: row.id})`。 → 结果：打开个人报名表单答卷查看弹窗。 （`src/views/activity/activityList/sign/activityGiven.vue#L224`, `src/views/activity/activityList/sign/activityGiven.vue#L512-L515`）
  3. 条件：详情弹窗点击「审核」（`handleClickFee(1)`）打开审核弹窗后，点击「通 过」或填好拒绝备注并确认「拒 绝」时 → 调用 `submitSignReview(auditStatus)`（通过传 `1`，拒绝传 `-1`），请求 `signUpAudit` 提交 `auditStatus`、`note: this.regReviewNote` 与 `requestId: this.regReviewObj.requestId`。（`callId`: activitySet__activityGiven__c009__signUpAudit） → 结果：弹出结果消息提示，重置 `regReviewObj` / `regReviewNote` 并关闭审核弹窗；成功时同步调用 `requestList()` 刷新主列表。 （`src/views/activity/activityList/sign/activityGiven.vue#L518-L557`）
  4. 条件：仅在 `signUpAudit` 返回 `res.errno === 0` 时 → 重新执行 `requestList()` 拉取最新企业码列表。（`callId`: activitySet__activityGiven__c002__givenList） → 结果：主表格刷新反映最新审核状态。 （`src/views/activity/activityList/sign/activityGiven.vue#L550`）

### 返回上一页并关闭当前标签页（`return_previous_page`）
- **触发入口**：`返 回` / `@click="returnBack()"`（`src/views/activity/activityList/sign/activityGiven.vue#L37`）
- **前置条件**：方法来自局部混入 `src/common/mixin.js`。
  1. 条件：无条件 → 执行 `returnBack()`，调用 `this.$closeTagView()` 关闭当前页签并执行 `this.$router.go(-1)` 返回上一路由。 → 结果：关闭企业码页签并返回上游页面。 （`src/common/mixin.js#L423-L426`）

### 脚本保留的取消报名、删除申请与跳转企业码逻辑（当前模板未绑定入口）（`retained_script_cancel_delete_and_self_nav`）
- **触发入口**：`脚本保留方法（cancel / del / gotoActivityGiven）` / `cancel(row) / del(row) / gotoActivityGiven()`（`src/views/activity/activityList/sign/activityGiven.vue#L341-L348`, `src/views/activity/activityList/sign/activityGiven.vue#L429-L466`）
- **前置条件**：当前模板未直接绑定这三个方法，属于脚本中保留的复用逻辑。；`cancel(row)` 与 `del(row)` 执行前均需通过 `$confirm` 二次确认。
  1. 条件：若调用 `cancel(row)` 并经 `$confirm` 确认（`row.totalFee > 0 && row.offlinePayed === 1` 时追加线下退款提示） → 调用 `cancelRequest` 传入 `requestId: row.requestId` 取消报名；若返回 `res.errno === 0` 则调用 `requestList()` 刷新。（`callId`: activitySet__activityGiven__c004__cancelRequest） → 结果：提示操作结果并在成功时刷新列表。 （`src/views/activity/activityList/sign/activityGiven.vue#L429-L447`）
  2. 条件：若调用 `del(row)` 并经 `$confirm` 确认 → 调用 `deleteSignRequest` 传入 `shId` 与 `requestId: row.requestId` 删除报名申请记录；若返回 `res.errno === 0` 则调用 `requestList()` 刷新。（`callId`: activitySet__activityGiven__c005__deleteSignRequest） → 结果：提示操作结果并在成功时刷新列表。 （`src/views/activity/activityList/sign/activityGiven.vue#L449-L466`）
  3. 条件：若调用 `gotoActivityGiven()` → 调用 `this.$router.push` 携带 `query: { suId: this.suId || '' }` 跳转至 `/activitySet/activityGiven`。 → 结果：路由跳转至企业码页并附带 `suId` 查询参数。 （`src/views/activity/activityList/sign/activityGiven.vue#L341-L348`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__activityGiven__c001__updateBuyNum` | saveBuyNum | `POST /admin/signUp/updateBuyNum` | `7158121bfc54b7e87cbead2fc5da74132d5fcbcc44ecfcb5cd6a70ab82739ed8` | if (this.editNum === row.buyNum) { this.editNum = ''; return; } ; if (this.editNum < row.registerCount) { return this.$message.warning('修改名额不能小于已报名人数'); } | `src/views/activity/activityList/sign/activityGiven.vue#L327-L331` |
| `activitySet__activityGiven__c002__givenList` | requestList | `GET /admin/signUp/givenList` | `bc8fd056f7f829e296ece02820f29c1ba79752a24f0034697081d4c01f6e5e47` | - | `src/views/activity/activityList/sign/activityGiven.vue#L361` |
| `activitySet__activityGiven__c003__lastSignInfos` | getLastSignInfos | `GET /admin/signUp/lastSignInfos` | `eced35fe19882f2049d979f7af392ddcdf4d97f99bd976a8db63337e2bc0c150` | - | `src/views/activity/activityList/sign/activityGiven.vue#L403-L407` |
| `activitySet__activityGiven__c004__cancelRequest` | cancel | `POST /admin/signUp/cancelRequest` | `a0e5ccac210cf6c53131a3813ab6ce93d6c934b36a23d332c1cf6630d74f16cd` | - | `src/views/activity/activityList/sign/activityGiven.vue#L438-L440` |
| `activitySet__activityGiven__c005__deleteSignRequest` | del | `POST /admin/signUp/deleteSignRequest` | `d6fc882bd7c00b16793ab2e2308aedbaf75d1d6f07c10f4448578e019f2bbd19` | - | `src/views/activity/activityList/sign/activityGiven.vue#L457-L460` |
| `activitySet__activityGiven__c006__getSignUpDetailByDisCodeId` | 报名详情 | `GET /admin/signUp/getSignUpDetailByDisCodeId` | `1b32811d16c6a23b12b487f203bcc3d2aa711b67f13776bf6eda8d3441ef1849` | else of if (row.requestId) | `src/views/activity/activityList/sign/activityGiven.vue#L480` |
| `activitySet__activityGiven__c007__signUpDetail` | 报名详情 | `GET /admin/signUp/signUpDetail` | `bf1108f97e7bc4956b60a13d0d14d86726bc5172404d6945673dd51f9f1d18f5` | if (row.requestId) | `src/views/activity/activityList/sign/activityGiven.vue#L480` |
| `activitySet__activityGiven__c008__deleteCode` | 删除 | `POST /admin/signUp/deleteCode` | `091cd2f08eb62f422f6829dab0a2d307654e4795ee2f6eeebbee5e4eff09b2c7` | - | `src/views/activity/activityList/sign/activityGiven.vue#L504` |
| `activitySet__activityGiven__c009__signUpAudit` | submitSignReview | `POST /admin/signUp/auditRequest` | `12ca2ecdabd0a032d84563ce42368963549ef06b8bdc41e00aae1baa6a095edd` | - | `src/views/activity/activityList/sign/activityGiven.vue#L544-L548` |
| `activitySet__activityGiven__c010__generateDisCode` | 确 定 | `POST /admin/signUp/generateDisCode` | `4cf665dfd5d95f4197d38ea2f47a20d01fe2de88d2954fc10c485b1fd55e2715` | if (!this.distribution.suId) return this.$message.warning("请先选择事项！") ; if (!this.disCompanyName) return this.$message.warning("请输入分销单位！") | `src/views/activity/activityList/sign/activityGiven.vue#L582-L586` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__activityGiven__c002__givenList` | `data.list` | `list` | 是 | - | `src/views/activity/activityList/sign/activityGiven.vue#L365` |
| `activitySet__activityGiven__c002__givenList` | `data.total` | `total` | 是 | - | `src/views/activity/activityList/sign/activityGiven.vue#L379` |
| `activitySet__activityGiven__c002__givenList` | `data.givenBuyNum` | `givenBuyNum` | 是 | - | `src/views/activity/activityList/sign/activityGiven.vue#L380` |
| `activitySet__activityGiven__c006__getSignUpDetailByDisCodeId` | `data.codeType` | `codeType` | 是 | - | `src/views/activity/activityList/sign/activityGiven.vue#L483` |
| `activitySet__activityGiven__c006__getSignUpDetailByDisCodeId` | `data.activityUsers` | `activityUsers` | 是 | - | `src/views/activity/activityList/sign/activityGiven.vue#L489` |
| `activitySet__activityGiven__c007__signUpDetail` | `data.codeType` | `codeType` | 是 | - | `src/views/activity/activityList/sign/activityGiven.vue#L483` |
| `activitySet__activityGiven__c007__signUpDetail` | `data.activityUsers` | `activityUsers` | 是 | - | `src/views/activity/activityList/sign/activityGiven.vue#L489` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhySignUp__signGivenTicket`（`src/components/xhySignUp/signGivenTicket.vue`，确定性：`conditional`）
  - `comp__components__xhyForm__answerVis`（`src/components/xhyForm/answerVis.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `activitySet__activityGiven`（参数：suId，`src/views/activity/activityList/sign/activityGiven.vue#L342-L347`）

## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/signUp/updateBuyNum`：行内名额弹窗失焦关闭时修改对应企业码申领名额。（`src/views/activity/activityList/sign/activityGiven.vue#L327-L338`）
- **[api_mutation]** `POST /admin/signUp/generateDisCode`：添加渠道码弹窗确认时为指定事项和分销单位生成渠道码。（`src/views/activity/activityList/sign/activityGiven.vue#L582-L591`）
- **[api_mutation]** `POST /admin/signUp/deleteCode`：确认删除赠送或渠道码记录并关联清理其数据。（`src/views/activity/activityList/sign/activityGiven.vue#L504-L506`）
- **[api_mutation]** `POST /admin/signUp/auditRequest`：报名审核弹窗点击通过或拒绝时提交报名申请审核结果与备注。（`src/views/activity/activityList/sign/activityGiven.vue#L544-L556`）
- **[api_mutation]** `POST /admin/signUp/cancelRequest`：脚本保留的 `cancel` 方法用于取消指定 `requestId` 的报名记录。（`src/views/activity/activityList/sign/activityGiven.vue#L438-L443`）
- **[api_mutation]** `POST /admin/signUp/deleteSignRequest`：脚本保留的 `del` 方法用于删除指定 `requestId` 的报名申请记录。（`src/views/activity/activityList/sign/activityGiven.vue#L457-L462`）
- **[shared_component_open]** `comp__components__xhySignUp__signGivenTicket`：顶部工具栏挂载单条与批量赠票组件，赠票完成后通过回调触发列表重新查询。（`src/views/activity/activityList/sign/activityGiven.vue#L33-L34`）
- **[shared_component_open]** `comp__components__xhyForm__answerVis`：点击报名详情中的「查看」后通过 `this.$refs.answer.getList(...)` 打开个人表单答卷弹窗。（`src/views/activity/activityList/sign/activityGiven.vue#L224`, `src/views/activity/activityList/sign/activityGiven.vue#L512-L515`）
- **[route_navigation]** `activitySet__activityGiven`：脚本保留的 `gotoActivityGiven()` 携带 `query.suId` 跳转至 `/activitySet/activityGiven`；页面「返 回」按钮调用混入 `returnBack()` 关闭页签并 `$router.go(-1)`。（`src/views/activity/activityList/sign/activityGiven.vue#L37`, `src/views/activity/activityList/sign/activityGiven.vue#L341-L348`, `src/common/mixin.js#L423-L426`）

- **边界/异常**：行内修改名额时缺少 `row.requestId`、未改变数值或填写的名额小于已报名人数 `row.registerCount` → 无 `requestId` 或值未变化时直接清空 `editNum` 返回；若 `editNum < row.registerCount` 则弹出警告「修改名额不能小于已报名人数」且不调用 `updateBuyNum`。（`src/views/activity/activityList/sign/activityGiven.vue#L314-L325`）
- **边界/异常**：添加渠道码时未选择事项（`!distribution.suId`）或未填写分销单位（`!disCompanyName`） → 依次拦截并弹出警告「请先选择事项！」或「请输入分销单位！」，不发起 `generateDisCode` 请求。（`src/views/activity/activityList/sign/activityGiven.vue#L579-L580`）
- **边界/异常**：报名审核点击「拒 绝」但未填写审核备注（`!regReviewNote && regReviewNote !== 0`） → 弹出 `$alert('请填写拒绝备注信息，防止误操作')` 并中止提交，不调用 `signUpAudit`。（`src/views/activity/activityList/sign/activityGiven.vue#L528-L531`）
- **边界/异常**：删除当前页最后一条数据导致非首页返回空列表（`list.length === 0 && page !== 1`） → `requestList()` 自动将 `page` 减 1 并重新请求上一页数据。（`src/views/activity/activityList/sign/activityGiven.vue#L368-L371`）
- **边界/异常**：页面脚本保留了 `cancel`、`del` 与 `gotoActivityGiven` 方法但模板中未提供触发按钮 → 用户在当前界面无法直接触发取消报名、删除申请或自跳转企业码操作，仅可通过渠道码「删除」按钮调用 `deleteCode`。（`src/views/activity/activityList/sign/activityGiven.vue#L99-L110`, `src/views/activity/activityList/sign/activityGiven.vue#L341-L348`, `src/views/activity/activityList/sign/activityGiven.vue#L429-L466`）

## 八、待核实项与不确定性

- 无显式不确定项。
