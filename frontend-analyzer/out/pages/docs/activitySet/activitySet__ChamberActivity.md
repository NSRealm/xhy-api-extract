# `/activitySet/ChamberActivity` — 活动管理 > 活动列表

- **`pageId`**：`activitySet__ChamberActivity` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/activity/activityList/chamberActivity.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1801-L1808`

## 一、页面概览

本页是「活动管理 > 活动列表」核心业务列表页（`/activitySet/ChamberActivity`），提供多维筛选检索、带模板选择的活动创建、批量设置管理员，以及单条活动的详情抽屉、数据看板、编辑、参会者、报名订单、报名审核、活动表决、会议排座、资源分配、报告、评论、捐款、LIVE现场、赛事成绩、对阵表、拍摄服务、现场码、活动文档、上下线、复制、删除、上轮播、上头条、上下热门、置顶、浏览显示修改、报名二维码生成预览与短链接复制等全生命周期操作。菜单显隐由后端 `res.path` 控制，路由守卫仅校验登录态；首屏经 `pageStateMixin` 恢复筛选状态后先拉取活动分类（`classificationList`），再自动加载活动分页列表（`activityList`）。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航菜单「活动管理 > 活动列表」（`/activitySet/ChamberActivity`）进入，或由活动编辑页等子页面携带 `page` query 参数返回。
- **URL 参数**：page：可选页码参数；在首屏 `getClassificationList` 回调中优先用于恢复分页页码（`($route.query.page || this.page) * 1 || 1`）。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/ChamberActivity`） · 静态隐藏：`False`
- 挂在 `asyncRouterMap` 下，左侧导航显隐受后端返回菜单权限 `res.path`（匹配 `/activitySet/ChamberActivity`）控制，静态路由 `meta.hidden` 未隐藏，无硬编码隐藏覆盖。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 非白名单路由，全局前置守卫 `beforeEach` 校验用户登录态（未登录重定向至 `/login`）。
- 无 `meta.adminPerm` 管理员级别限制，`beforeEach` 不按后端 `res.path` 阻断 URL 直达，无 `proRouter` 物理路由裁剪。

### 2.3 页内控件门控（`uiElementGuards`）
- 版本级别门控：操作列「管理」浮层中的「会议排座」按钮受 `v-if="productLevel*1 >= 1"` 控制（`productLevel` 于 `created` 读自 `localStorage.productLevel`），仅产品等级 >= 1 时显示。
- 分会门控：所属协会下拉与表格「所属」列仅在 `!branchIdMixin && haveBranch` 时显示；顶部「更多功能」下拉与操作列「上线/下线」按钮仅在总会视角 `!branchIdMixin` 时显示；「批量设置管理员」工具条与勾选列仅在 `canBatchSetAdmin`（`!branchIdMixin || branchIdMixin === '0'`）时显示，且审核中行（`auditStatus === 0`）不可勾选。
- 审核与业务状态门控：操作列在 `row.auditStatus === 1` 时展示完整操作组，在 `row.auditStatus === -1`（驳回修改）时仅展示「编辑」和「删除」，在 `auditStatus === 0`（审核中）时不显示任何操作按钮；「参会者列表」「报名订单」「报名审核」均受 `v-if="row.needSign || row.needRegistration"` 控制；「活动表决」受 `row.attendMemberEnabled`（`!isIdEmpty(row.orgId)`）控制；「捐款」受 `row.allowDonate` 控制；「LIVE现场」受 `[1, 6].includes(row.activityType)` 控制；「赛事成绩」受 `activityType === 4 || activityType === 5` 控制；「对阵表」受 `activityType === 5` 控制；「上轮播」「上头条」受 `row.publishShow !== '未发布'` 控制；状态列「通知」图标受 `publishShow !== '未发布' && publishShow !== '已取消'` 控制。
- 按钮权限指令与创建菜单：「删除」按钮受 `v-perm="'chamberActivity.delete'"` 控制；顶部「创建活动」按 `filterCreateActivityOptions(rolePath)` 过滤可用活动类型，仅 1 项时渲染单按钮，多项时渲染下拉菜单。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：17 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：关联 17 个后端接口（15 个属 `xhy-api`，2 个首页轮播/头条接口属 `xhy-info-service`），均需经 `AuthenticationFilter + TokenAuthenticationManager` 登录态 Token 鉴权；由全局 Axios 拦截器统一附加认证头、公共参数 `shId`/`branchId` 及 MD5 请求签名。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件（`pageStateMixin` `created` 先于页面 `created` 执行） → 记录 `currentRouteName = this.$route.fullPath`，从 Vuex `this.$store.state.pageCommonState[currentRouteName]` 恢复上次离开本页时缓存的筛选条件与分页参数（`page`, `size`, `branchId`, `title`, `classificationId`, `activityListType`, `year`, `status`, `myActivity`）。；结果：无感恢复返回列表时的筛选态与页码；离开页面时在 `beforeDestroy` 中通过 `PAGE_COMMON_STATE` 重新持久化。 （证据：`src/common/pageStateMixin.js#L10-L39`, `src/views/activity/activityList/chamberActivity.vue#L511`, `src/views/activity/activityList/chamberActivity.vue#L622`）
2. **[created]** 条件：无条件 → 设置需缓存字段列表 `needSetDataKeyMixin`，从 `localStorage.productLevel` 读取产品版本等级 `this.productLevel`，随后调用 `getClassificationList()` 发起 `classificationList({ shId, page: 1, size: 0, type: 16 })`（`GET /admin/classification/getList`）。（覆盖 `callId`: activitySet__ChamberActivity__c004__classificationList）；结果：成功（`errno === 0`）时填充 `classificationList` 下拉选项，按 `$router.classificationId` 与 `$route.query.page` 修正分类和页码，并串联触发首屏活动列表加载。 （证据：`src/views/activity/activityList/chamberActivity.vue#L621-L627`, `src/views/activity/activityList/chamberActivity.vue#L810-L828`）
3. **[created]** 条件：仅在首屏 `classificationList` 返回 `res.errno === 0` 后 → 调用 `requestList()` 发起 `activityList(params)`（`GET /admin/activity/list`），按 `shId`、`page`、`limit`、`branchId`（总会选全部时置 `-1`）、`title`、`year`、`myActivity`、`status`、`type`、`classificationId` 查询活动分页列表，并在回调中调用 `xhy-table` 的 `clearSelection()`。（覆盖 `callId`: activitySet__ChamberActivity__c011__activityList）；结果：经 `handleList` 格式化时间、计算状态标签 `publishShow` 及表决可用标识 `attendMemberEnabled`，回填 `tableData` 与总数 `num` 渲染主表格。 （证据：`src/views/activity/activityList/chamberActivity.vue#L824-L826`, `src/views/activity/activityList/chamberActivity.vue#L1023-L1118`）

## 四、用户核心交互流

### 多维筛选、关键字搜索与分页查询活动列表（`flow_filter_search_paginate`）
- **触发入口**：`全部活动/我的活动、所属协会、活动类型、选择分类、活动状态、活动名称搜索框、选择年份、分页器` / `change / input -> toggleMyActivity / handleChangeBranch / requestList / handleClassificationChange / search(debounce 300ms) / handleSizeChange / handleCurrentChange`（`src/views/activity/activityList/chamberActivity.vue#L7-L65`, `src/views/activity/activityList/chamberActivity.vue#L387-L392`）
- **前置条件**：所属协会筛选仅在 `!branchIdMixin && haveBranch` 时可见；活动类型筛选仅在 `activityCategoryType === 0` 时可见。
  1. 条件：切换所属协会（`handleChangeBranch`） → 重置 `page = 1` 并重新调用 `getClassificationList()`（`GET /admin/classification/getList`），随后在回调中拉取 `activityList`。（`callId`: activitySet__ChamberActivity__c004__classificationList, activitySet__ChamberActivity__c011__activityList） → 结果：按所选协会更新分类下拉与活动列表。 （`src/views/activity/activityList/chamberActivity.vue#L980-L985`, `src/views/activity/activityList/chamberActivity.vue#L810-L828`）
  2. 条件：切换其他筛选条件、输入名称（300ms 防抖）或翻页/改每页条数 → 按筛选条件重置页码（活动类型直接调 `requestList` 未重置页码），调用 `requestList()` 发起 `activityList`（`GET /admin/activity/list`）并清空表格勾选。（`callId`: activitySet__ChamberActivity__c011__activityList） → 结果：关闭可能打开的二维码预览并刷新主表格数据与总条数。 （`src/views/activity/activityList/chamberActivity.vue#L800-L808`, `src/views/activity/activityList/chamberActivity.vue#L848-L856`, `src/views/activity/activityList/chamberActivity.vue#L1014-L1056`）

### 创建活动（先选活动模板再进入创建页）（`flow_create_activity_with_template`）
- **触发入口**：`创建活动（单按钮或下拉菜单项）` / `click / command -> createActivity(command) -> confirmSettingTemplate / skipSettingTemplate`（`src/views/activity/activityList/chamberActivity.vue#L79-L105`, `src/views/activity/activityList/chamberActivity.vue#L430-L449`）
- **前置条件**：`availableCreateActivities` 依据 Vuex `rolePath` 过滤后至少包含 1 个可创建活动类型。
  1. 条件：路由映射 `routeMap[command]` 存在 → 记录 `pendingCreatePath`，调用 `activitySettingTemplateList({ activityType, forAdd: true })`（`GET /admin/activitySettingTemplate/list`）查询该类活动的可用模板。（`callId`: activitySet__ChamberActivity__c008__activitySettingTemplateList） → 结果：若无模板直接跳转创建页；若有可用模板则打开「选择活动模板配置」弹窗供单选。 （`src/views/activity/activityList/chamberActivity.vue#L899-L920`）
  2. 条件：无模板直跳，或在弹窗点击「使用模板」（需已选 `selectedTemplateId`）/「不使用模板」 → 调用 `goCreateActivityPage(settingTemplateId?)`，关闭弹窗并 `router.push` 到动态目标 `this.pendingCreatePath`（选中模板时携带 `query.settingTemplateId`）。 → 结果：跳转对应活动类型创建页面。 （`src/views/activity/activityList/chamberActivity.vue#L922-L938`）

### 顶部「更多功能」入口跳转配置页（`flow_more_features_menu`）
- **触发入口**：`更多功能（活动模板配置 / 活动文档配置 / 分类管理）` / `command -> moreCommand`（`src/views/activity/activityList/chamberActivity.vue#L67-L77`）
- **前置条件**：总会视角（`!branchIdMixin`）可见。
  1. 条件：选择对应下拉菜单项 → 分别调用 `goActivitySettingTemplate()` 跳转 `activitySet__activitySettingTemplateList`（`/activitySet/activitySettingTemplateList`）、`goDocumentSet()` 跳转 `activitySet__documentSet`（`/activitySet/documentSet`）或 `goEdit()` 跳转 `activitySet__activityClassification`（`/activitySet/activityClassification`）。 → 结果：进入对应的活动模板、活动文档或活动分类配置页面。 （`src/views/activity/activityList/chamberActivity.vue#L889-L894`, `src/views/activity/activityList/chamberActivity.vue#L1236-L1251`, `src/views/activity/activityList/chamberActivity.vue#L1273-L1283`）

### 批量设置活动管理员（`flow_batch_set_admin`）
- **触发入口**：`批量设置管理员 -> 弹窗「确 定」` / `click -> openBatchSetAdminDialog / submitBatchSetAdmin`（`src/views/activity/activityList/chamberActivity.vue#L118-L141`）
- **前置条件**：`canBatchSetAdmin` 为真（总会视角），且表格已勾选至少一条非审核中（`auditStatus !== 0`）活动；若开启 `independentManage` 需至少选择一位活动管理人。
  1. 条件：点击「批量设置管理员」且已勾选活动 → 重置 `batchManageForm` 并打开「批量设置活动管理员」弹窗，加载共享组件 `comp__components__activity__activityManage`（`activity-mange`）供选择独立管理开关与管理员列表。 → 结果：打开批量管理员配置弹窗。 （`src/views/activity/activityList/chamberActivity.vue#L128`, `src/views/activity/activityList/chamberActivity.vue#L646-L666`）
  2. 条件：点击弹窗「确 定」并通过前置校验 → 开启全屏 loading，调用 `batchUpdateManage({ shId, ids, independentManage, adminUserList? })`（`POST /admin/activity/batchUpdateManage`），成功后关闭弹窗、调用 `xhy-table` 的 `clearSelection()` 并重新拉取 `activityList`。（`callId`: activitySet__ChamberActivity__c001__batchUpdateManage, activitySet__ChamberActivity__c011__activityList） → 结果：批量更新所选活动的独立管理人与权限状态并刷新列表。 （`src/views/activity/activityList/chamberActivity.vue#L668-L715`）

### 查看活动详情抽屉与活动数据看板（`flow_open_drawer_and_board`）
- **触发入口**：`活动名称链接 / 操作列「看板」` / `click -> openActivityCard(row) / openActivityBoard(row)`（`src/views/activity/activityList/chamberActivity.vue#L182-L192`, `src/views/activity/activityList/chamberActivity.vue#L318`）
- **前置条件**：「看板」按钮仅在 `row.auditStatus === 1` 时可见；点击活动名称无审核状态限制。
  1. 条件：点击活动名称 → 解析 `branchName` 并调用共享抽屉组件 `comp__components__xhyDrawer__activityDrawer`（`activity-drawer`）的 `openDrawer({ id, row })`。 → 结果：滑出活动详情抽屉展示活动概览与详情。 （`src/views/activity/activityList/chamberActivity.vue#L473`, `src/views/activity/activityList/chamberActivity.vue#L1152-L1165`）
  2. 条件：点击「看板」 → 将当前行写入 `activityBoardRow` 并置 `activityBoardVisible = true`，打开共享看板组件 `comp__components__activity__activityBoard`（`activity-board`）。 → 结果：弹出活动报名/缴费/参会数据看板弹窗。 （`src/views/activity/activityList/chamberActivity.vue#L469-L472`, `src/views/activity/activityList/chamberActivity.vue#L1479-L1483`）

### 生成/刷新与大图预览活动报名二维码（`flow_signup_qrcode_generate_and_preview`）
- **触发入口**：`报名二维码列刷新图标 / 二维码缩略图按钮` / `click -> getSignUpCode(row) / previewSignUpCode(row)`（`src/views/activity/activityList/chamberActivity.vue#L214-L223`）
- **前置条件**：行内 `signUpCode` 为空时展示刷新图标，非空时展示可预览缩略图。
  1. 条件：点击刷新图标生成报名二维码 → 调用 `getSignUpCode({ shId, activityId: item.id })`（`GET /admin/activity/getSignUpCode`）生成小程序报名码并原地更新该行 `tableData` 的 `signUpCode`。（`callId`: activitySet__ChamberActivity__c017__getSignUpCode） → 结果：表格该行即时显示报名二维码缩略图。 （`src/views/activity/activityList/chamberActivity.vue#L1504-L1523`）
  2. 条件：点击已有报名二维码缩略图 → 通过 `createQrCodeImage(row.signUpCode, title)` 合成带标题的二维码图片并打开共享预览组件 `comp__components__xhyImagePreviewViewer__xhyImagePreviewViewer`（`xhy-image-preview-viewer`），提供带清洗文件名的下载能力。 → 结果：弹出二维码大图预览器；生成失败时提示错误。 （`src/views/activity/activityList/chamberActivity.vue#L380-L385`, `src/views/activity/activityList/chamberActivity.vue#L1485-L1502`）

### 行内修改浏览显示次数与切换置顶状态（`flow_inline_view_display_and_top`）
- **触发入口**：`浏览显示列编辑 Popover / 置顶列「已置顶/未置顶」按钮` / `popover hide -> saveViewDisplay / click -> popupDialog_onTop`（`src/views/activity/activityList/chamberActivity.vue#L240-L276`）
- **前置条件**：修改浏览显示需 `row.id` 存在且新值不等于原 `row.viewDisplay`；切换置顶需通过 `$confirm` 二次确认。
  1. 条件：修改浏览显示次数并收起 Popover 且数值发生变化 → 调用 `updateActivityViewDisplay({ id: row.id, viewDisplay: activityDisplayCount, shId })`（`POST /admin/activity/updateActivityViewDisplay`），成功后就地更新该行 `viewDisplay`。（`callId`: activitySet__ChamberActivity__c003__updateActivityViewDisplay） → 结果：更新前台展示的浏览次数并提示「浏览显示已修改」。 （`src/views/activity/activityList/chamberActivity.vue#L775-L798`）
  2. 条件：点击置顶/取消置顶并确认 → 调用 `activityOnTop({ shId, onTop: !row.onTop }, row.id)`（`POST /admin/activity/{*}/onTop`），成功后刷新活动列表。（`callId`: activitySet__ChamberActivity__c005__activityOnTop, activitySet__ChamberActivity__c011__activityList） → 结果：变更活动置顶状态并重新拉取列表排序。 （`src/views/activity/activityList/chamberActivity.vue#L831-L846`）

### 行内与操作列跳转各业务子页（编辑、报名订单、会议排座等）（`flow_row_primary_and_manage_navigations`）
- **触发入口**：`编辑、参会者列表/报名成功人数、报名订单、浏览次数图标、状态列通知图标，以及「管理」浮层内各业务入口` / `click -> popupDialog_modify / popupDialog_list / goSignUpPayList / popupDialog_listAudit / goActivityVote / goMeetingSeat / popupDialog_banquet / gotoActivityReport / goActivityReply / donateList / goActivityLive / popupDialog_sportsResult / goMatchList / goShotServe / goMaterialServe / goDocumentSetEdit / handle_view / dialogShow`（`src/views/activity/activityList/chamberActivity.vue#L228-L236`, `src/views/activity/activityList/chamberActivity.vue#L291-L294`, `src/views/activity/activityList/chamberActivity.vue#L313-L346`, `src/views/activity/activityList/chamberActivity.vue#L367-L368`）
- **前置条件**：除「编辑」（支持 `auditStatus === 1 || auditStatus === -1`）和行内「报名成功人数」「浏览次数」外，其余操作列入口均要求 `row.auditStatus === 1`。；「参会者列表」「报名订单」「报名审核」仅在 `row.needSign || row.needRegistration` 成立时显示。；「会议排座」仅在产品版本等级 `productLevel*1 >= 1` 成立时显示。；「活动表决」要求 `row.attendMemberEnabled`（`!isIdEmpty(row.orgId)`）；「捐款」要求 `row.allowDonate`；「LIVE现场」要求 `[1, 6].includes(row.activityType)`；「赛事成绩」要求 `activityType` 为 4 或 5；「对阵表」要求 `activityType === 5`；「现场码」「活动文档」在方法内校验 `row.suId` 非空。
  1. 条件：点击「编辑」「参会者列表」「报名订单」或行内浏览/通知图标 → 「编辑」先 commit `selectActItem` 再跳 `activitySet__ChamberActivityEdit`（`query: id, page, type`）；「参会者列表」或点击报名成功人数跳 `activitySet__ActivitySignList`（`query: id`）；「报名订单」（满足 `row.needSign || row.needRegistration`）调用 `goSignUpPayList` 跳 `finance__signUpPay`（`/finance/signUpPay`，`query: orderType=3, subjectId=row.id, subjectName=row.title`）；浏览次数眼睛图标跳 `new__specRead`（`query: id, title, type='activity'`）；状态列通知图标跳 `notice__msgSend`（`query: msgType=2, id`）。 → 结果：路由跳转至对应编辑、参会者、财务报名订单、阅读统计或消息发送页面。 （`src/views/activity/activityList/chamberActivity.vue#L314-L324`, `src/views/activity/activityList/chamberActivity.vue#L763-L772`, `src/views/activity/activityList/chamberActivity.vue#L940-L945`, `src/views/activity/activityList/chamberActivity.vue#L1134-L1197`）
  2. 条件：点击「管理」浮层中的「会议排座」「报名审核」「活动表决」「资源分配」「报告」「评论」「捐款」「LIVE现场」「赛事成绩」「对阵表」「拍摄服务」「现场码」「活动文档」 → 「会议排座」（需 `productLevel*1 >= 1`）调用 `goMeetingSeat` 跳 `activitySet__meetingSeat`（`/activitySet/meetingSeat`，`query: id, title`）；其余入口分别跳转 `constant__dashboard__signUpAudit`（报名审核）、`activitySet__ActivityVote`（活动表决）、`activitySet__resource`（资源分配）、`activitySet__activityReport`（报告）、`constant__dashboard__reply`（评论，`type=1`）、`finance__donateList`（捐款，先 commit `selectActItem`）、`activitySet__ChamberActivityLive`（LIVE现场）、`activitySet__activitySportsResult`（赛事成绩）、`activitySet__activityMatchList`（对阵表）、`activitySet__shotServe`（拍摄服务）、`activitySet__materialServe`（现场码，`id=row.suId`）与 `activitySet__documentSetEdit`（活动文档）。 → 结果：路由跳转至相应的活动管理子模块页面。 （`src/views/activity/activityList/chamberActivity.vue#L330-L345`, `src/views/activity/activityList/chamberActivity.vue#L989-L1003`, `src/views/activity/activityList/chamberActivity.vue#L1178-L1185`, `src/views/activity/activityList/chamberActivity.vue#L1213-L1233`, `src/views/activity/activityList/chamberActivity.vue#L1286-L1342`, `src/views/activity/activityList/chamberActivity.vue#L1403-L1441`）

### 「更多」浮层中的上下线、复制、删除、上轮播、上头条、上下热门与短链接（`flow_row_more_mutations`）
- **触发入口**：`操作列「更多」浮层按钮（上线/下线、复制、删除、上轮播、上头条、上/下热门、短链接）及对应弹窗确认按钮` / `click -> changeStatus / copyActivity / popupDialog_delete+submit_delete / popupDialog_slide+submit_slide / popupDialog_headLines / hotActivity / clickShorLink+copyToClipboard`（`src/views/activity/activityList/chamberActivity.vue#L354-L363`, `src/views/activity/activityList/chamberActivity.vue#L109-L116`, `src/views/activity/activityList/chamberActivity.vue#L394-L409`, `src/views/activity/activityList/chamberActivity.vue#L452-L467`）
- **前置条件**：「上线/下线」仅总会 `!branchIdMixin` 可见；「删除」受 `v-perm="'chamberActivity.delete'"` 控制（在 `auditStatus === 1` 与 `-1` 均可用）；「上轮播」「上头条」需 `publishShow !== '未发布'`（且上轮播要求 `row.publishStatus` 为真并存在封面图 `thumbImg`）。
  1. 条件：执行「上线/下线」「复制」或「删除」并确认 → 上下线调用 `activityStatus({ activityId, publishStatus: !row.publishStatus * 1 })`（`POST /admin/activity/online`）；复制开启 loading 后调用 `copyActivity({ id: row.id })`（`GET /admin/activity/copyActivity`）；删除打开确认弹窗点击「确定」后直调 `this.$http.post('activity/' + id + '/delete', { shId })`（`POST /admin/activity/{*}/delete`）并按 `delUpdatePage` 修正页码；三者成功后均调用 `requestList()` 刷新。（`callId`: activitySet__ChamberActivity__c014__activityStatus, activitySet__ChamberActivity__c016__copyActivity, activitySet__ChamberActivity__c012__delete, activitySet__ChamberActivity__c011__activityList） → 结果：完成活动发布态切换、活动克隆或活动删除，并刷新列表。 （`src/views/activity/activityList/chamberActivity.vue#L1120-L1128`, `src/views/activity/activityList/chamberActivity.vue#L1199-L1210`, `src/views/activity/activityList/chamberActivity.vue#L1354-L1376`, `src/views/activity/activityList/chamberActivity.vue#L1443-L1474`）
  2. 条件：执行「上轮播」「上头条」或「上热门/下热门」 → 「上轮播」先在弹窗单选平台（0=小程序首页 / 2=小程序活动）后调用 `addHomeSlide`（`POST /admin/infoApp/homeSlide/add`，校验 `slideImg` 非空）；「上头条」二次确认后调用 `addHeadLines({ title, linkId, shId, type: 5 })`（`POST /admin/infoApp/headline/toHomeHeadline`）；「上/下热门」二次确认后调用 `activityHot({ shId, onHot: !onHot }, id)`（`POST /admin/activity/{*}/onHot`）并刷新列表。（`callId`: activitySet__ChamberActivity__c015__addHomeSlide, activitySet__ChamberActivity__c009__addHeadLines, activitySet__ChamberActivity__c010__activityHot） → 结果：将活动推荐至小程序轮播、首页头条或热门榜单。 （`src/views/activity/activityList/chamberActivity.vue#L947-L978`, `src/views/activity/activityList/chamberActivity.vue#L1344-L1352`, `src/views/activity/activityList/chamberActivity.vue#L1378-L1401`）
  3. 条件：点击「短链接」或在短链接弹窗内切换「弹出入场码」开关/点击链接 → 调用 `getShortLink({ shId, pagePath: '/pages/activity/detail/activityDetail', query })`（`GET /admin/sms/getShortLink`，开启入场码时附加 `&showSignCode=true`）生成短链接并弹出短链对话框；点击短链文本调用 `copyToClipboard` 复制到剪贴板。（`callId`: activitySet__ChamberActivity__c002__getShortLink） → 结果：展示可复制的小程序活动短链接并支持一键复制提示。 （`src/views/activity/activityList/chamberActivity.vue#L394-L409`, `src/views/activity/activityList/chamberActivity.vue#L718-L760`）

### 会员活动统计导出（菜单入口当前注释隐藏）（`flow_hidden_member_stat_export`）
- **触发入口**：`会员活动统计导出弹窗「导出」（下拉入口 L75 已注释隐藏）` / `moreCommand('memberActivityStatistics') -> click -> memberActivityStatisticsExport`（`src/views/activity/activityList/chamberActivity.vue#L75`, `src/views/activity/activityList/chamberActivity.vue#L411-L428`, `src/views/activity/activityList/chamberActivity.vue#L1247-L1270`）
- **前置条件**：顶部「更多功能」中 `memberActivityStatistics` 菜单项在模板 L75 被注释隐藏；仅当弹窗被代码/事件打开后可点击「导出」。
  1. 条件：弹窗内选定年份并点击「导出」 → 调用 `memberActivityStatExport({ shId, year: memberActivityStatisticsYear })`（`GET /admin/stat/memberActivityStatExport`），并通过 `openWin(res)` 打开下载。（`callId`: activitySet__ChamberActivity__c013__memberActivityStatExport） → 结果：触发按年份统计的会员活动数据文件导出。 （`src/views/activity/activityList/chamberActivity.vue#L1254-L1270`）

### 遗留方法：加载职务列表与协会折扣配置（模板未绑定入口）（`flow_legacy_discount_and_jobs`）
- **触发入口**：`组件内部预留方法（当前模板与生命周期未直接调用）` / `getJobs / _getChamberDiscount`（`src/views/activity/activityList/chamberActivity.vue#L858-L887`）
- **前置条件**：仅当外部通过组件实例引用手动调用 `getJobs()` 或 `_getChamberDiscount()` 时才会执行。
  1. 条件：调用 `getJobs()` 与 `_getChamberDiscount()` → `getJobs()` 请求 `memberJobsByBranch({ shId, branchId: 0 })`（`GET /admin/job/memberJobs`）初始化默认 10 折的 `jobs` 列表；`_getChamberDiscount()` 请求 `getChamberDiscount({ shId })`（`GET /admin/chamber/getChamberDiscount`）将折扣配置回填至 `this.jobs`。（`callId`: activitySet__ChamberActivity__c007__memberJobsByBranch, activitySet__ChamberActivity__c006__getChamberDiscount） → 结果：在组件内存中更新职务及其对应协会折扣映射。 （`src/views/activity/activityList/chamberActivity.vue#L858-L887`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__ChamberActivity__c001__batchUpdateManage` | 确 定 | `POST /admin/activity/batchUpdateManage` | `5a5be94ec5a21e03b33feece44e756081e0b83a022f0395fe30a96727cd42dc8` | if (!this.selectedRowList.length) { this.$message.warning('请选择要设置的活动'); return; } ; if (this.batchManageForm.independentManage && !this.batchManageForm.adminUserList.length) { t... | `src/views/activity/activityList/chamberActivity.vue#L699` |
| `activitySet__ChamberActivity__c002__getShortLink` | 短链接 | `GET /admin/sms/getShortLink` | `a7353e1a607247881daeaf7d327f12df71930fbe8cffd9b878733b88d3628032` | - | `src/views/activity/activityList/chamberActivity.vue#L750` |
| `activitySet__ChamberActivity__c003__updateActivityViewDisplay` | saveViewDisplay | `POST /admin/activity/updateActivityViewDisplay` | `89263cc1d205d39e919659e5c6a0ccde04246822b7b13113ecb290de3b147e0f` | if (!row.id) { this.activityDisplayCount = ''; return; } ; if (this.activityDisplayCount === row.viewDisplay) { this.activityDisplayCount = ''; return; } | `src/views/activity/activityList/chamberActivity.vue#L786-L790` |
| `activitySet__ChamberActivity__c004__classificationList` | getClassificationList | `GET /admin/classification/getList` | `965f01305ce57eca1eed12ea263c3adaeace41e3e5ee142ae1e3a17804b2c62b` | - | `src/views/activity/activityList/chamberActivity.vue#L811-L816` |
| `activitySet__ChamberActivity__c005__activityOnTop` | {{ row.onTop ? "已置顶" : "未置顶" }} | `POST /admin/activity/{*}/onTop` | `28aa6e548a407e464c8b0f32c1fdf41f11035e637d6f180bbef796b3af60bf11` | - | `src/views/activity/activityList/chamberActivity.vue#L840` |
| `activitySet__ChamberActivity__c006__getChamberDiscount` | _getChamberDiscount | `GET /admin/chamber/getChamberDiscount` | `eec9167dc36e1f5ea3242afc4ceb5b66d677e3a07cd50002c70a2492848e844f` | - | `src/views/activity/activityList/chamberActivity.vue#L859` |
| `activitySet__ChamberActivity__c007__memberJobsByBranch` | getJobs | `GET /admin/job/memberJobs` | `76a17e9ba23705c7bbd1195a89960993d84b0e6f8de95bb530512c2915793dcf` | - | `src/views/activity/activityList/chamberActivity.vue#L879` |
| `activitySet__ChamberActivity__c008__activitySettingTemplateList` | 创建活动 | `GET /admin/activitySettingTemplate/list` | `2f8ef2729d0e0a4d43b7cf98669916f7c72e571489fba71c7668c2cb294a9800` | if (!path) return; | `src/views/activity/activityList/chamberActivity.vue#L905-L908` |
| `activitySet__ChamberActivity__c009__addHeadLines` | 上头条 | `POST /admin/infoApp/headline/toHomeHeadline` | `7707081f250b58fce747b69861cfeade4b3d5257b811206496bbcfd993c3c20c` | - | `src/views/activity/activityList/chamberActivity.vue#L958` |
| `activitySet__ChamberActivity__c010__activityHot` | {{ row.onHot ? '下热门' : '上热门' }} | `POST /admin/activity/{*}/onHot` | `e9d5310ffe950c765efff03668d1c0366c777e8f0a7b8a4a1bcbaca02a46f177` | - | `src/views/activity/activityList/chamberActivity.vue#L975` |
| `activitySet__ChamberActivity__c011__activityList` | 活动类型 | `GET /admin/activity/list` | `3a50866f0ab4e6086e04e825f2c7213cbf7865b9b33c20e740742dafb5d38005` | - | `src/views/activity/activityList/chamberActivity.vue#L1045` |
| `activitySet__ChamberActivity__c012__delete` | requestDelete | `POST /admin/activity/{*}/delete` | `3f48c1f5271827cef96172706497e0ba19a216e867cacea2dc26461a540bf2fe` | - | `src/views/activity/activityList/chamberActivity.vue#L1121-L1123` |
| `activitySet__ChamberActivity__c013__memberActivityStatExport` | 导出 | `GET /admin/stat/memberActivityStatExport` | `9896587d1c55041a1c6cb2d78475e845b8ef479140b3cdfcc73c3d185a108223` | - | `src/views/activity/activityList/chamberActivity.vue#L1264-L1267` |
| `activitySet__ChamberActivity__c014__activityStatus` | change_status | `POST /admin/activity/online` | `8b72e43a7d6d3c5c6a01803ad3147b664e512aa2dc96fa1b8fc4ba9f15d30ad8` | - | `src/views/activity/activityList/chamberActivity.vue#L1368` |
| `activitySet__ChamberActivity__c015__addHomeSlide` | 确 定 | `POST /admin/infoApp/homeSlide/add` | `9031d33138f122426fc4504a7078925fa70f6b153e84cb6ae50b2d88b99f7b4e` | if (!params.articleId) return; ; if (!params.slideImg) return this.$message.warning('请上传配图！'); | `src/views/activity/activityList/chamberActivity.vue#L1393` |
| `activitySet__ChamberActivity__c016__copyActivity` | 复制 | `GET /admin/activity/copyActivity` | `e3a02f495d574111d7781f1ff759b7ff17b87d0c805daca1d9e8255aa2159367` | - | `src/views/activity/activityList/chamberActivity.vue#L1457` |
| `activitySet__ChamberActivity__c017__getSignUpCode` | i | `GET /admin/activity/getSignUpCode` | `23dbd6501f312d4205a126d40cc4365b0ad46d222a7f4edd4c62016a2b04f606` | - | `src/views/activity/activityList/chamberActivity.vue#L1509-L1512` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__ChamberActivity__c004__classificationList` | `data.list` | `list` | 是 | - | `src/views/activity/activityList/chamberActivity.vue#L818` |
| `activitySet__ChamberActivity__c006__getChamberDiscount` | `data.config` | `config` | 是 | - | `src/views/activity/activityList/chamberActivity.vue#L860` |
| `activitySet__ChamberActivity__c006__getChamberDiscount` | `data.id` | `id` | 是 | - | `src/views/activity/activityList/chamberActivity.vue#L860` |
| `activitySet__ChamberActivity__c006__getChamberDiscount` | `data.config` | `config` | 是 | - | `src/views/activity/activityList/chamberActivity.vue#L861` |
| `activitySet__ChamberActivity__c011__activityList` | `data.list` | `list` | 是 | - | `src/views/activity/activityList/chamberActivity.vue#L1052` |
| `activitySet__ChamberActivity__c011__activityList` | `data.total` | `total` | 是 | - | `src/views/activity/activityList/chamberActivity.vue#L1053` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__activity__activityManage`（`src/components/activity/activityManage.vue`，确定性：`confirmed`）
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`conditional`）
  - `comp__components__xhyImagePreviewViewer__xhyImagePreviewViewer`（`src/components/xhyImagePreviewViewer/xhyImagePreviewViewer.vue`，确定性：`conditional`）
  - `comp__components__activity__activityBoard`（`src/components/activity/activityBoard.vue`，确定性：`conditional`）
  - `comp__components__xhyDrawer__activityDrawer`（`src/components/xhyDrawer/activityDrawer.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `new__specRead`（参数：id, title, type，`src/views/activity/activityList/chamberActivity.vue#L764-L771`）
  - `push` → `activitySet__activityClassification`（参数：无，`src/views/activity/activityList/chamberActivity.vue#L890-L893`）
  - `push` → `this.pendingCreatePath`（参数：settingTemplateId，`src/views/activity/activityList/chamberActivity.vue#L928`）
  - `push` → `notice__msgSend`（参数：msgType, id，`src/views/activity/activityList/chamberActivity.vue#L941-L944`）
  - `push` → `finance__donateList`（参数：id, title，`src/views/activity/activityList/chamberActivity.vue#L995-L1001`）
  - `push` → `activitySet__ChamberActivityEdit`（参数：id, page, type，`src/views/activity/activityList/chamberActivity.vue#L1141-L1148`）
  - `push` → `activitySet__ActivitySignList`（参数：id，`src/views/activity/activityList/chamberActivity.vue#L1169-L1174`）
  - `push` → `constant__dashboard__signUpAudit`（参数：id，`src/views/activity/activityList/chamberActivity.vue#L1179-L1184`）
  - `push` → `finance__signUpPay`（参数：orderType, subjectId, subjectName，`src/views/activity/activityList/chamberActivity.vue#L1189-L1196`）
  - `push` → `activitySet__shotServe`（参数：id，`src/views/activity/activityList/chamberActivity.vue#L1215-L1220`）
  - `push` → `activitySet__materialServe`（参数：id, title，`src/views/activity/activityList/chamberActivity.vue#L1226-L1232`）
  - `push` → `activitySet__documentSet`（参数：无，`src/views/activity/activityList/chamberActivity.vue#L1274-L1276`）
  - `push` → `activitySet__activitySettingTemplateList`（参数：无，`src/views/activity/activityList/chamberActivity.vue#L1280-L1282`）
  - `push` → `activitySet__documentSetEdit`（参数：id，`src/views/activity/activityList/chamberActivity.vue#L1288-L1293`）
  - `push` → `activitySet__ChamberActivityLive`（参数：id，`src/views/activity/activityList/chamberActivity.vue#L1299-L1304`）
  - `push` → `activitySet__ActivityVote`（参数：id，`src/views/activity/activityList/chamberActivity.vue#L1310-L1315`）
  - `push` → `activitySet__activityReport`（参数：id，`src/views/activity/activityList/chamberActivity.vue#L1321-L1326`）
  - `push` → `constant__dashboard__reply`（参数：id, title, type，`src/views/activity/activityList/chamberActivity.vue#L1333-L1340`）
  - `push` → `activitySet__resource`（参数：id, title，`src/views/activity/activityList/chamberActivity.vue#L1404-L1411`）
  - `push` → `activitySet__meetingSeat`（参数：id, title，`src/views/activity/activityList/chamberActivity.vue#L1416-L1422`）
  - `push` → `activitySet__activitySportsResult`（参数：id，`src/views/activity/activityList/chamberActivity.vue#L1427-L1432`）
  - `push` → `activitySet__activityMatchList`（参数：id，`src/views/activity/activityList/chamberActivity.vue#L1435-L1440`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyTable__xhyTable / comp__components__activity__activityManage / comp__components__xhyImagePreviewViewer__xhyImagePreviewViewer / comp__components__activity__activityBoard / comp__components__xhyDrawer__activityDrawer`：主列表由 `xhy-table` 承载（支持 `clearSelection`）；批量管理员弹窗嵌入 `activity-mange`；二维码大图预览打开 `xhy-image-preview-viewer`；看板弹窗打开 `activity-board`；活动标题点击打开 `activity-drawer` 抽屉。（`src/views/activity/activityList/chamberActivity.vue#L128`, `src/views/activity/activityList/chamberActivity.vue#L135-L385`, `src/views/activity/activityList/chamberActivity.vue#L469-L473`）
- **[vuex_write]** `commit:selectActItem / commit:PAGE_COMMON_STATE`：点击「编辑」或「捐款」前将当前活动 `{ id, title }` 写入 Vuex `selectActItem`；离开页面时由 `pageStateMixin` 将筛选条件缓存至 `PAGE_COMMON_STATE`。（`src/views/activity/activityList/chamberActivity.vue#L991-L994`, `src/views/activity/activityList/chamberActivity.vue#L1136-L1139`, `src/common/pageStateMixin.js#L22-L39`）
- **[route_navigation]** `activitySet__ChamberActivityEdit / activitySet__ActivitySignList / finance__signUpPay / activitySet__meetingSeat / constant__dashboard__signUpAudit / activitySet__ActivityVote / activitySet__resource / activitySet__activityReport / constant__dashboard__reply / finance__donateList / activitySet__ChamberActivityLive / activitySet__activitySportsResult / activitySet__activityMatchList / activitySet__shotServe / activitySet__materialServe / activitySet__documentSetEdit / activitySet__documentSet / activitySet__activitySettingTemplateList / activitySet__activityClassification / new__specRead / notice__msgSend`：涵盖顶部「更多功能」、创建活动动态路由、行内链接及操作列/「管理」浮层共计 21 条确定性子页面跳转和 1 条基于活动类型的动态创建路由跳转。（`src/views/activity/activityList/chamberActivity.vue#L764-L771`, `src/views/activity/activityList/chamberActivity.vue#L890-L944`, `src/views/activity/activityList/chamberActivity.vue#L995-L1001`, `src/views/activity/activityList/chamberActivity.vue#L1141-L1232`, `src/views/activity/activityList/chamberActivity.vue#L1274-L1340`, `src/views/activity/activityList/chamberActivity.vue#L1404-L1440`）
- **[clipboard]** `document.execCommand('copy')`：短链接弹窗点击生成的短链地址时，通过临时 `textarea` 将短链接复制到系统剪贴板并弹出成功提示。（`src/views/activity/activityList/chamberActivity.vue#L406`, `src/views/activity/activityList/chamberActivity.vue#L718-L733`）
- **[file_export]** `GET /admin/stat/memberActivityStatExport`：会员活动统计导出接口返回结果交由 `openWin(res)` 触发导出下载。（`src/views/activity/activityList/chamberActivity.vue#L1263-L1270`）

- **边界/异常**：尝试对未发布或缺少封面图 `thumbImg` 的活动执行「上轮播」 → 打开弹窗前若 `!row.publishStatus` 拦截提示「该活动未发布，无法上轮播」；提交时若 `slideImg` 为空拦截提示「请上传配图！」。（`src/views/activity/activityList/chamberActivity.vue#L1344-L1348`, `src/views/activity/activityList/chamberActivity.vue#L1390-L1391`）
- **边界/异常**：操作列点击「现场码」或「活动文档」但行数据缺少 `suId` → `goMaterialServe` 与 `goDocumentSetEdit` 命中 `if (!row.suId) return` 静默返回，不执行路由跳转。（`src/views/activity/activityList/chamberActivity.vue#L1224-L1225`, `src/views/activity/activityList/chamberActivity.vue#L1286-L1287`）
- **边界/异常**：在 `deactivated` / `beforeDestroy` 离开页面或重新请求列表时二维码大图预览仍处于打开态 → 自动调用 `closeSignUpCodePreview()` 递增 `signUpCodePreviewRequestId` 并关闭预览，防止异步生成的旧二维码图片覆盖展示。（`src/views/activity/activityList/chamberActivity.vue#L629-L635`, `src/views/activity/activityList/chamberActivity.vue#L1024`, `src/views/activity/activityList/chamberActivity.vue#L1485-L1502`）
- **边界/异常**：批量设置管理员开启独立管理但未选任何管理员，或未勾选任何活动 → 分别弹出 warning 拦截提交，不发起 `batchUpdateManage` 接口请求。（`src/views/activity/activityList/chamberActivity.vue#L668-L680`）

## 八、待核实项与不确定性

- **[other]**（`refId=None`）：`_getChamberDiscount`（`c006`）与 `getJobs`（`c007`）仅定义在 `methods` 中而未被本页模板或生命周期调用；「会员活动统计导出」入口在模板 L75 已被注释隐藏（`c013`），均属页面内保留代码。（`src/views/activity/activityList/chamberActivity.vue#L75`, `src/views/activity/activityList/chamberActivity.vue#L858-L887`, `src/views/activity/activityList/chamberActivity.vue#L1247-L1270`）
