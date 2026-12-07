# `/activitySet/activityReport` — 活动管理 > 活动报告

- **`pageId`**：`activitySet__activityReport` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/activityList/activityreport/activityReport.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1988-L1996`

## 一、页面概览

该页面是「活动管理 / 活动报告」总结展示与打印页（`/activitySet/activityReport`），在路由静态配置中隐藏于左侧菜单，通常由活动列表携带 `query.id` 进入，路由守卫仅校验登录态。页面初始化时并发拉取活动总结报告（`GET /admin/activity_user/report`）、活动缴费统计（`GET /admin/activity_user/statActivityFeeCount`）和报名表单统计（`GET /admin/form/answerReport`），以折叠面板展示活动信息、报名统计表、概况指标及未到/实到/赞助名单；底部提供 DOM 打印及关闭标签并返回活动列表页操作。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 活动报告」（`/activitySet/activityReport`），左侧导航默认隐藏，由活动列表页 `/activitySet/ChamberActivity` 携带活动 ID 跳转进入。
- **URL 参数**：`query.id`：目标活动 ID，页面初始化赋给 `activityId` 用于拉取报告、缴费统计与报名表统计。；`query.page`：来源列表页码，点击「返 回」时原样回传给 `/activitySet/ChamberActivity` 以恢复列表分页。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/activityReport`） · 静态隐藏：`True`
- 静态路由声明 `meta.hidden = true`，左侧菜单默认不展示；`getAddRoute` 也会结合后端 `res.path` 计算菜单显隐。
- 无 `permission.js` 硬编码隐藏覆盖，无菜单级 `adminPerm` 限制。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，要求管理员处于已登录态，未登录将跳转至 `/login`。
- 未配置 `meta.adminPerm` 拦截与 `proRouter` 裁剪门禁；路由守卫不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 页面内无 `v-perm`、分支机构或产品版本门禁控制。
- 「活动时间」字段仅在 `activityStartTime` 有值时通过 `v-if="activityStartTime"` 展示起止时间区间。
- 模板中「活动缴费统计」折叠项（对应 `paymentList`）已被 HTML 注释隐藏，界面暂不渲染该子表。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 3 个后端接口均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份，并由 Axios 自动注入公共参数与 MD5 签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 从 `this.$route.query.id` 读取活动 ID 写入 `this.activityId`，并依次触发 `getDetail()`、`getActivityFeeCount()` 与 `getSignList()`。；结果：启动三个报告数据拉取任务。 （证据：`src/views/activity/activityList/activityreport/activityReport.vue#L227-L232`）
2. **[created]** 条件：仅在 `this.activityId` 存在时（否则 `getDetail` 提前 `return`） → 调用 `http.get('/activity_user/report', { shId, activityId })` 拉取活动基础信息、报名/签到/未到/赞助/评论汇总及三份人员名单。（覆盖 `callId`: activitySet__activityReport__c002__report）；结果：成功时填充活动基础信息、统计概况及 `unCheckUserList` / `checkUserList` / `activityDonateUserList` 并补充从 1 开始的序号 `index`；失败（`res.errno !== 0`）时弹出 warning 提示。 （证据：`src/views/activity/activityList/activityreport/activityReport.vue#L272-L309`）
3. **[created]** 条件：仅在 `this.activityId` 存在时（否则 `getActivityFeeCount` 提前 `return`） → 调用 `http.get('/activity_user/statActivityFeeCount', { shId, activityId })` 拉取按会员职级汇总的活动缴费统计。（覆盖 `callId`: activitySet__activityReport__c003__statActivityFeeCount）；结果：接口返回非空数组时写入 `this.paymentList`（当前模板对应折叠区已注释未展示）；`res.errno !== 0` 时弹出 warning 提示。 （证据：`src/views/activity/activityList/activityreport/activityReport.vue#L311-L321`）
4. **[created]** 条件：无条件（未对 `this.activityId` 做非空短路判断） → 调用 `answerReport({ shId, subjectId: this.activityId, subjectType: 1 })` 拉取活动报名表单答案统计矩阵。（覆盖 `callId`: activitySet__activityReport__c001__answerReport）；结果：将嵌套统计数组拍平拼接为表格行 `registerAnswers`，并从首行对象键提取动态列头 `registerAnswersHeader` 渲染「2.报名统计」表格；若无数据则置空。 （证据：`src/views/activity/activityList/activityreport/activityReport.vue#L31-L41`, `src/views/activity/activityList/activityreport/activityReport.vue#L235-L270`）

## 四、用户核心交互流

### 打印活动总结报告（`print_activity_report`）
- **触发入口**：`打印` / `@click="download"`（`src/views/activity/activityList/activityreport/activityReport.vue#L182`）
- **前置条件**：页面报告容器 `id="report"` 已渲染。
  1. 条件：无条件 → 调用工具函数 `printDom`（来自 `@/utils/print`），以 `parentDom: 'report'`、标题 `${this.activityName}(活动报告)` 及自定义表格打印样式输出打印视图。 → 结果：唤起浏览器打印预览以打印或另存 PDF 活动总结报告。 （`src/views/activity/activityList/activityreport/activityReport.vue#L190`, `src/views/activity/activityList/activityreport/activityReport.vue#L333-L340`）

### 关闭当前标签页并返回活动列表（`return_to_activity_list`）
- **触发入口**：`返 回` / `@click="returnParentPage"`（`src/views/activity/activityList/activityreport/activityReport.vue#L183`）
  1. 条件：无条件 → 调用 `this.$closeTagView()` 关闭当前顶部标签页，并执行 `this.$router.push` 跳转至 `/activitySet/ChamberActivity`（透传 `query.page`）。 → 结果：返回活动列表页并保留来源页码参数。 （`src/views/activity/activityList/activityreport/activityReport.vue#L323-L331`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__activityReport__c001__answerReport` | getSignList | `GET /admin/form/answerReport` | `8779ffe62711297145e286aaf9975979dbb82347764868f846ae5519755b8506` | - | `src/views/activity/activityList/activityreport/activityReport.vue#L236-L240` |
| `activitySet__activityReport__c002__report` | 初始化/加载 | `GET /admin/activity_user/report` | `254a7a4dcfd012e0f3aee78192042aa1ce452c27ebc5b605505b679583d4dc4c` | if (!this.activityId) return | `src/views/activity/activityList/activityreport/activityReport.vue#L274-L277` |
| `activitySet__activityReport__c003__statActivityFeeCount` | getActivityFeeCount | `GET /admin/activity_user/statActivityFeeCount` | `fea2c54e6ff300535401fef86ede06cbe62a718cc4dd3e5c78bab8166566a5b8` | if (!this.activityId) return; | `src/views/activity/activityList/activityreport/activityReport.vue#L313-L316` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__activityReport__c002__report` | `data.activityName` | `activityName` | 是 | - | `src/views/activity/activityList/activityreport/activityReport.vue#L280` |
| `activitySet__activityReport__c002__report` | `data.activityAddress` | `activityAddress` | 是 | - | `src/views/activity/activityList/activityreport/activityReport.vue#L281` |
| `activitySet__activityReport__c002__report` | `data.activityStartTime` | `activityStartTime` | 是 | - | `src/views/activity/activityList/activityreport/activityReport.vue#L282` |
| `activitySet__activityReport__c002__report` | `data.registrationBeginsTime` | `registrationBeginsTime` | 是 | - | `src/views/activity/activityList/activityreport/activityReport.vue#L283` |
| `activitySet__activityReport__c002__report` | `data.activityEndTime` | `activityEndTime` | 是 | - | `src/views/activity/activityList/activityreport/activityReport.vue#L284` |
| `activitySet__activityReport__c002__report` | `data.registrationUserCount` | `registrationUserCount` | 是 | - | `src/views/activity/activityList/activityreport/activityReport.vue#L286` |
| `activitySet__activityReport__c002__report` | `data.registrationUserCountWithOther` | `registrationUserCountWithOther` | 是 | - | `src/views/activity/activityList/activityreport/activityReport.vue#L287` |
| `activitySet__activityReport__c002__report` | `data.checkUserCount` | `checkUserCount` | 是 | - | `src/views/activity/activityList/activityreport/activityReport.vue#L288` |
| `activitySet__activityReport__c002__report` | `data.unCheckUserCount` | `unCheckUserCount` | 是 | - | `src/views/activity/activityList/activityreport/activityReport.vue#L289` |
| `activitySet__activityReport__c002__report` | `data.activityDonateMoney` | `activityDonateMoney` | 是 | - | `src/views/activity/activityList/activityreport/activityReport.vue#L290` |
| `activitySet__activityReport__c002__report` | `data.activityDonateUserCount` | `activityDonateUserCount` | 是 | - | `src/views/activity/activityList/activityreport/activityReport.vue#L291` |
| `activitySet__activityReport__c002__report` | `data.replyCount` | `replyCount` | 是 | - | `src/views/activity/activityList/activityreport/activityReport.vue#L292` |
| `activitySet__activityReport__c002__report` | `data.unCheckUserList` | `unCheckUserList` | 是 | - | `src/views/activity/activityList/activityreport/activityReport.vue#L294` |
| `activitySet__activityReport__c002__report` | `data.checkUserList` | `checkUserList` | 是 | - | `src/views/activity/activityList/activityreport/activityReport.vue#L298` |
| `activitySet__activityReport__c002__report` | `data.activityDonateUserList` | `activityDonateUserList` | 是 | - | `src/views/activity/activityList/activityreport/activityReport.vue#L302` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `activitySet__ChamberActivity`（参数：page，`src/views/activity/activityList/activityreport/activityReport.vue#L325-L330`）

## 七、副作用与异常边界

- **[print_or_pdf]** `@/utils/print#printDom`：点击「打印」按钮调用 `printDom` 将 `#report` DOM 区域输出至浏览器打印对话。（`src/views/activity/activityList/activityreport/activityReport.vue#L190`, `src/views/activity/activityList/activityreport/activityReport.vue#L333-L340`）
- **[route_navigation]** `activitySet__ChamberActivity`：点击「返 回」后关闭当前 TagView 并跳转 `/activitySet/ChamberActivity`（携带 `page` 参数）。（`src/views/activity/activityList/activityreport/activityReport.vue#L323-L331`）

- **边界/异常**：路由缺少 `query.id`（`this.activityId` 为空） → `getDetail()` 与 `getActivityFeeCount()` 会直接 `return` 不发请求，但 `getSignList()` 无前置判断仍会携带 `subjectId: undefined` 发起 `/admin/form/answerReport` 请求。（`src/views/activity/activityList/activityreport/activityReport.vue#L228-L240`, `src/views/activity/activityList/activityreport/activityReport.vue#L273`, `src/views/activity/activityList/activityreport/activityReport.vue#L312`）
- **边界/异常**：任一报告接口返回 `res.errno !== 0` → 分别弹出 `this.$message.warning(res.errmsg)` 并跳过对应区块的数据赋值；报名统计数据为空数组时清空 `registerAnswers`。（`src/views/activity/activityList/activityreport/activityReport.vue#L241-L247`, `src/views/activity/activityList/activityreport/activityReport.vue#L278`, `src/views/activity/activityList/activityreport/activityReport.vue#L317-L318`）

## 八、待核实项与不确定性

- 无显式不确定项。
