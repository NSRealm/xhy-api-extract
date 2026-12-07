# `/activitySet/meetingSeat` — 活动管理 > 会议排座

- **`pageId`**：`activitySet__meetingSeat` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/activity/activityList/meetingSeat/meetingSeat.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2024-L2032`

## 一、页面概览

该页面为「活动管理 / 会议排座」可视化排座工作台（`/activitySet/meetingSeat`），静态路由标记 `meta.hidden: true` 不在左侧菜单直接展示，路由直达仅要求登录态且不按 `res.path` 拦截。首屏按 `query.id` 并行拉取座位布局、座位列表、排座统计、报名签到状态、活动详情与分支机构会员等级（必要时回显引导文章）；支持设置行列布局与座号顺序、关联引导文章、单人入座/拖拽入座/座位间拖拽移动或交换、顺序自动排座、右键清空/禁排/解禁/设置与清除签到排座锚点、导出 Excel 以及跳转 `/notice/msgSend` 发送排座通知。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 会议排座」（`/activitySet/meetingSeat`），因 `meta.hidden: true` 不展示在左侧导航菜单，通常由活动列表或活动管理入口携带 `id` 与 `title` 跳转进入。
- **URL 参数**：`id`（query）：活动 ID，赋值 `activityId`，用于所有会议排座及报名查询接口；缺失时各初始化方法直接返回 `Promise.resolve()`。；`title`（query）：活动标题，赋值 `activityName` 显示于页面左上角。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/meetingSeat`） · 静态隐藏：`True`
- 静态路由已配置 `meta.hidden: true`，不直接显示在左侧导航栏；同时属于 `asyncRouterMap`，由 `getAddRoute` 结合后端 `res.path`（`/activitySet/meetingSeat`）计算显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按 `res.path` 拦截 URL 直达，仅按 `whiteList`/登录态/`meta.adminPerm`/`proRouter` 控制，已登录管理员可直接通过 URL 访问。

### 2.3 页内控件门控（`uiElementGuards`）
- 「自动排座」「导出」「设为签到锚点」按钮及顶部统计摘要仅在 `v-if="layout.rowNum && layout.colNum"` 成立时渲染；「自动排座」在 `:disabled="autoArrangeLoading"` 为真时禁用并切换文案为「自动排座中...」；「清除签到锚点」仅在 `v-if="layout.rowNum && layout.colNum && hasCheckInAnchor"` 成立时渲染。
- 左侧网格在 `v-if="!layout.rowNum || !layout.colNum"` 时展示空布局引导及「设置座位」按钮；已配置布局时按单元格状态切换展示：有人（`v-if="getSeatInfo(row, col).actUserId"`，按签到状态区分样式）、禁排（`v-else-if="isSeatDisabled(row, col)"` 显示「—」）、空位（`v-else` 中 `v-if="isCheckInAnchor(row, col)"` 显示「当前锚点」，否则显示「空」）。
- 右侧悬浮「宾客列表」入口按钮仅在 `v-if="!isShow"` 时展示，展开后显示未分配宾客侧栏。
- 座位右键菜单仅在 `v-if="seatContextMenu.visible"` 时渲染，菜单项按 `seatContextMenu.type` 与 `seatContextMenu.isAnchor` 显隐：`type === 'clear'` 显示「清空当前座位」；`(type === 'disable' || type === 'empty') && !isAnchor` 显示「设为签到锚点」；`(type === 'disable' || type === 'empty') && isAnchor` 显示「清除签到锚点」；`type === 'enable'` 显示「解禁排座」；`type === 'disable' || type === 'empty'` 显示「禁止排座」。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：18 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 18 个后端接口分布于 `xhy-api`（16 个排座/活动/职务接口）与 `xhy-info-service`（2 个资讯文章检索接口），统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：仅在 `this.activityId`（来自 `query.id`）存在时 → 调用 `loadLayout()` 请求 `getLayout` 拉取活动排座布局（行列数、座号顺序 `colOrderType`、签到锚点与 `guideArticleId`）。（覆盖 `callId`: activitySet__meetingSeat__c001__getLayout）；结果：更新 `layout` 与 `guideArticleId`，若配置了引导文章则联动调用 `getArticleListByIds()`，若存在有效行列数则计算 `totalSeats` 并联动调用 `loadSeatList()`。 （证据：`src/views/activity/activityList/meetingSeat/meetingSeat.vue#L463-L467`, `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L487-L511`）
2. **[created]** 条件：仅在 `loadLayout()` 返回的 `layout.guideArticleId` 非空时 → 调用 `getArticleListByIds()` 请求 `articleListByIds` 按文章 ID 回显引导配置下拉选项。（覆盖 `callId`: activitySet__meetingSeat__c009__articleListByIds）；结果：将返回的文章列表标准化 `id` 为数值后写入 `articleList`，保证引导配置弹窗能回显已绑定的文章标题。 （证据：`src/views/activity/activityList/meetingSeat/meetingSeat.vue#L500-L505`, `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L868-L890`）
3. **[created]** 条件：仅在 `this.activityId` 存在且 `layout.rowNum && layout.colNum` 成立时 → 开启网格 `loading = true`，调用 `loadSeatList()` 请求 `getSeatList` 拉取全部座位详情。（覆盖 `callId`: activitySet__meetingSeat__c002__getSeatList）；结果：更新 `seatList` 并构建按 `rowNum_colNum` 索引的 `seatInfoMap`，在 `finally` 中关闭 `loading`。 （证据：`src/views/activity/activityList/meetingSeat/meetingSeat.vue#L506-L509`, `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L514-L532`）
4. **[created]** 条件：仅在 `this.activityId` 存在时 → 与 `loadLayout` 并行执行 `loadStatistics()` 与 `loadSeatUserStatus()`，分别请求 `getSeatStatistics` 获取总座位数/已排座数，并请求 `signList`（`page=1, size=10000`）拉取参会者签到状态。（覆盖 `callId`: activitySet__meetingSeat__c003__getSeatStatistics, activitySet__meetingSeat__c004__signList）；结果：更新顶部 `assignedSeats`、`totalSeats`，并将报名记录的 `checkStatus` 映射至 `seatUserStatusMap` 用于区分座位已签到/未签到样式。 （证据：`src/views/activity/activityList/meetingSeat/meetingSeat.vue#L468-L469`, `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L535-L569`）
5. **[created]** 条件：仅在 `this.activityId` 存在时 → 执行 `loadJobList()`：先调用 `activityDetail` 获取活动详情（经 `flattenActivityDetailVo` 展平响应）提取 `branchId`，再调用 `memberJobList` 拉取对应分支机构的会员等级列表。（覆盖 `callId`: activitySet__meetingSeat__c011__activityDetail, activitySet__meetingSeat__c012__memberJobList）；结果：填充右侧宾客列表的会员等级筛选下拉 `jobList`；若失败仅打印控制台错误，不阻塞排座主流程。 （证据：`src/views/activity/activityList/meetingSeat/meetingSeat.vue#L470`, `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L950-L969`）
6. **[mounted]** 条件：无条件 → 在 `document` 上注册全局 `click`（`handleGlobalClick`）与 `contextmenu`（`handleGlobalContextMenu`）监听，用于点击或右键座位外区域时关闭自定义右键菜单（`beforeDestroy` 时清理）。；结果：保证座位右键菜单在空白区域操作时自动收起。 （证据：`src/views/activity/activityList/meetingSeat/meetingSeat.vue#L473-L483`, `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L1286-L1301`）

## 四、用户核心交互流

### 设置或调整会议座位行列布局与座号顺序（`configure_seat_layout`）
- **触发入口**：`设置座位 / 确 定` / `@click="showLayoutDialog" -> @click="saveLayout"`（`src/views/activity/activityList/meetingSeat/meetingSeat.vue#L25`, `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L81`, `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L288`）
- **前置条件**：行数与列数必须为 1~100 的正整数（组件 `el-input-number` 上限为 50，脚本校验上限为 100）。；若缩小行列导致已排座人员被删、或导致签到锚点超出新范围、或已有人入座且变更 `colOrderType`，需通过对应的 `$confirm` 二次确认。
  1. 条件：点击「设置座位」打开布局弹窗，填写 `colOrderType`（1=从左到右、2=左单右双、3=左双右单）、`rowNum`、`colNum` 后点击「确 定」并通过校验与必要二次确认 → 执行 `doSaveLayout()`，调用 `initLayout` 提交新布局及当前 `guideArticleId || 0`。（`callId`: activitySet__meetingSeat__c007__initLayout） → 结果：保存成功后关闭弹窗，更新本地 `layout` 与 `totalSeats`，并调用 `refreshSeatPageData()` 刷新布局、座位列表、统计、签到状态与待分配宾客列表。 （`src/views/activity/activityList/meetingSeat/meetingSeat.vue#L711-L848`）

### 搜索并保存会议排座引导文章配置（`configure_guide_article`）
- **触发入口**：`引导配置 / 选择文章远程搜索 / 确 定` / `@click="openGuideDialog" -> :remote-method="querySearchAsync" -> @click="confirmGuideArticle"`（`src/views/activity/activityList/meetingSeat/meetingSeat.vue#L14-L16`, `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L300-L320`）
- **前置条件**：保存引导文章前必须已配置座位布局（`layout.rowNum && layout.colNum`），否则提示「请先设置座位布局」。
  1. 条件：打开引导配置弹窗且已存在 `guideArticleIdDraft` 时 → 调用 `getArticleListByIds()` 回显当前已关联文章。（`callId`: activitySet__meetingSeat__c009__articleListByIds） → 结果：下拉列表回显当前引导文章标题。 （`src/views/activity/activityList/meetingSeat/meetingSeat.vue#L868-L898`）
  2. 条件：在文章下拉框输入非空关键词触发远程搜索时 → 调用 `querySearchAsync(queryString)` 请求 `getDistinctList`（`page=1, limit=100, publishStatus=1`）搜索已发布文章。（`callId`: activitySet__meetingSeat__c008__getDistinctList） → 结果：更新 `articleList` 供选择或清空引导文章。 （`src/views/activity/activityList/meetingSeat/meetingSeat.vue#L850-L866`）
  3. 条件：点击「确 定」且已设置座位布局时 → 置 `guideSaving = true`，调用 `confirmGuideArticle()` 复调 `initLayout` 保存当前布局与 `guideArticleIdDraft || 0`。（`callId`: activitySet__meetingSeat__c010__initLayout） → 结果：保存成功后更新 `guideArticleId` 与 `layout.guideArticleId`，若仍有关联文章则重新回显文章信息，关闭弹窗并提示「引导配置已保存」。 （`src/views/activity/activityList/meetingSeat/meetingSeat.vue#L900-L932`）

### 展开待分配宾客列表并筛选、排序、分页及点选/拖拽入座（`browse_filter_and_assign_guest`）
- **触发入口**：`宾客列表 / 点击空位 / 筛选排序分页 / 入座 / 拖拽句柄` / `@click="showParticipantList" / @click.stop="selectSeat(row, col)" / @change="_search" / @input="_search" / @sort-change="sortChange" / @click.stop="assignToSeat(scope.row)" / @dragstart="handleDragStart($event, row)" + @drop="onSeatDrop"`（`src/views/activity/activityList/meetingSeat/meetingSeat.vue#L102`, `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L148-L234`, `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L241-L250`）
- **前置条件**：点击「入座」前需已选中一个未禁排座位；若目标座位已有人员则弹出替换确认弹窗。；拖拽宾客到座位时目标座位不可处于 `disabled` 禁排状态。
  1. 条件：点击右侧「宾客列表」、点击空位自动展开列表、修改会员等级/关键字搜索、切换排序列或分页时 → 调用 `getCustomerList()` 请求 `meetingSeatCustomerList` 分页拉取未排座宾客列表（默认 `sortFiled=1, sortType=0`；按会员身份排序时 `sortFiled=3`，单位排序时 `sortFiled=2`）。（`callId`: activitySet__meetingSeat__c013__meetingSeatCustomerList） → 结果：刷新右侧 `cusList`（带分页序号）与 `count` 待分配人数。 （`src/views/activity/activityList/meetingSeat/meetingSeat.vue#L697-L708`, `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L935-L938`, `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L972-L994`, `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L1185-L1210`）
  2. 条件：点击「入座」（已有人员时确认替换）或将宾客拖放至未禁排座位时 → 执行 `doAssignSeat(row)`，校验座位 `id` 存在且未禁排后调用 `assignSeat` 提交 `seatId` 与 `actUserId`。（`callId`: activitySet__meetingSeat__c017__assignSeat） → 结果：成功后提示「分配成功」，刷新页面排座/统计/签到状态与待分配宾客列表，并清空 `selectedSeat`。 （`src/views/activity/activityList/meetingSeat/meetingSeat.vue#L1213-L1246`, `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L1344-L1369`, `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L1424-L1433`）

### 从选中空位开始顺序自动排座（`auto_arrange_seats`）
- **触发入口**：`{{ autoArrangeLoading ? '自动排座中...' : '自动排座' }}` / `@click="handleAutoArrange"`（`src/views/activity/activityList/meetingSeat/meetingSeat.vue#L26-L34`）
- **前置条件**：已设置座位布局且已选中一个未禁排、无人员的起始空位。；选中位置及之后存在可用空位，且存在未分配宾客，用户确认 `$confirm` 提示。
  1. 条件：前置校验通过后 → 调用 `fetchAllUnassignedUsers()` 请求 `meetingSeatCustomerList`（`page=1, size=10000`）全量拉取待分配宾客名单，并与 `getSeatSequenceFromSelected()` 计算出的后续可用空位配对弹出确认框。（`callId`: activitySet__meetingSeat__c014__meetingSeatCustomerList） → 结果：获取待安排人数 `Math.min(users.length, targetSeats.length)` 并展示二次确认弹窗；若无待分配宾客或用户取消则中止。 （`src/views/activity/activityList/meetingSeat/meetingSeat.vue#L1026-L1041`, `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L1052-L1091`）
  2. 条件：用户确认自动排座后 → 展示全屏 loading 并置 `autoArrangeLoading = true`，按座号顺序循环串行调用 `assignSeat` 为每位宾客分配对应空位。（`callId`: activitySet__meetingSeat__c015__assignSeat） → 结果：全部完成或中途报错后均执行 `refreshSeatPageData()` 刷新全页数据并弹出成功/中断提示，最后在 `finally` 中关闭 loading 与复位按钮状态。 （`src/views/activity/activityList/meetingSeat/meetingSeat.vue#L1093-L1125`）

### 管理签到排座锚点及座位右键操作（清空/禁排/解禁）（`seat_context_menu_and_anchor_ops`）
- **触发入口**：`设为签到锚点 / 清除签到锚点 / 座位右键菜单（清空当前座位、设为签到锚点、清除签到锚点、解禁排座、禁止排座）` / `@click="handleSetCheckInAnchor()" / @click="handleClearCheckInAnchor" / @contextmenu.prevent.stop="openSeatContextMenu" -> @click.stop="handleSeatContextCommand(...)"`（`src/views/activity/activityList/meetingSeat/meetingSeat.vue#L43-L58`, `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L103`, `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L325-L355`）
- **前置条件**：设置签到锚点要求目标座位已选中且未禁排、无人员占用。；右键菜单仅在对应坐标存在 `seatInfoMap` 记录时弹出；清空座位与清除签到锚点需通过 `$confirm` 二次确认。
  1. 条件：点击工具栏「设为签到锚点」或右键空位选择 `setAnchor` 且校验通过时 → 调用 `setCheckInAnchor` 提交 `shId`、`activityId`、`rowNum`、`colNum`。（`callId`: activitySet__meetingSeat__c005__setCheckInAnchor） → 结果：成功后提示「已设置当前签到排座锚点」并调用 `loadLayout()` 刷新锚点标记。 （`src/views/activity/activityList/meetingSeat/meetingSeat.vue#L647-L671`, `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L1325-L1327`）
  2. 条件：点击工具栏「清除签到锚点」或右键锚点空位选择 `clearAnchor` 并确认弹窗后 → 调用 `clearCheckInAnchor` 提交 `shId` 与 `activityId`。（`callId`: activitySet__meetingSeat__c006__clearCheckInAnchor） → 结果：成功后提示「已清除当前签到排座锚点」并调用 `loadLayout()` 刷新布局状态。 （`src/views/activity/activityList/meetingSeat/meetingSeat.vue#L673-L688`, `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L1328-L1330`）
  3. 条件：右键已排座单元格点击「清空当前座位」（`command === 'clear'`）并确认 `$confirm` 后 → 调用 `clearSeat({ id: seat.id })` 清空该座位人员。（`callId`: activitySet__meetingSeat__c018__clearSeat） → 结果：提示「已清空座位」并执行 `refreshSeatPageData()`，该参会者回到未分配宾客列表。 （`src/views/activity/activityList/meetingSeat/meetingSeat.vue#L1304-L1317`）
  4. 条件：右键空位点击「禁止排座」（`command === 'disable'`）时 → 调用 `setSeatDisabled({ id: seat.id, disabled: true })` 禁用该座位。（`callId`: activitySet__meetingSeat__c019__setSeatDisabled） → 结果：提示「已禁止排座」并刷新排座数据，座位格子显示「—」。 （`src/views/activity/activityList/meetingSeat/meetingSeat.vue#L1318-L1324`）
  5. 条件：右键已禁排座位点击「解禁排座」（`command === 'enable'`）时 → 调用 `setSeatDisabled({ id: seat.id, disabled: false })` 恢复该座位可用状态。（`callId`: activitySet__meetingSeat__c020__setSeatDisabled） → 结果：提示「已解禁排座」并刷新排座数据，座位恢复为空位。 （`src/views/activity/activityList/meetingSeat/meetingSeat.vue#L1331-L1337`）

### 座位间拖拽移动或互换座位（`drag_move_or_swap_seats`）
- **触发入口**：`已排座座位单元格拖拽放置` / `@dragstart="onSeatDragStart" -> @drop="onSeatDrop" -> handleSeatDragCompleted`（`src/views/activity/activityList/meetingSeat/meetingSeat.vue#L104-L110`）
- **前置条件**：起始座位必须已有人员（`:draggable="!!getSeatInfo(row, col).actUserId"`），目标座位不能是同一位置且不能处于禁排状态（`!toSeat.disabled`）。
  1. 条件：仅在目标座位也已有人员（`from.seat.actUserId && to.seat.actUserId`）时 → 调用 `swapSeat({ fromSeatId: from.seat.id, toSeatId: to.seat.id })` 交换两位参会者座位。（`callId`: activitySet__meetingSeat__c021__swapSeat） → 结果：成功后提示「成功」，执行 `refreshSeatPageData()` 并清空 `selectedSeat`。 （`src/views/activity/activityList/meetingSeat/meetingSeat.vue#L1424-L1492`）
  2. 条件：仅在起始座位有人员且目标座位为空位（`!to.seat.actUserId`）时 → 调用 `moveSeat({ fromSeatId: from.seat.id, toSeatId: to.seat.id })` 将人员移动至目标空位。（`callId`: activitySet__meetingSeat__c022__moveSeat） → 结果：成功后提示「成功」，执行 `refreshSeatPageData()` 并清空 `selectedSeat`。 （`src/views/activity/activityList/meetingSeat/meetingSeat.vue#L1478-L1492`）

### 导出会议排座 Excel 文件（`export_meeting_seat_excel`）
- **触发入口**：`导出` / `@click="handleExport"`（`src/views/activity/activityList/meetingSeat/meetingSeat.vue#L35-L42`）
- **前置条件**：已设置座位布局（`layout.rowNum && layout.colNum`）并确认 `$confirm` 提示。
  1. 条件：确认导出弹窗后 → 开启全屏 loading，调用 `exportMeetingSeatExcel` 传入 `activityId` 与 `shId` 获取导出文件下载链接。（`callId`: activitySet__meetingSeat__c016__exportMeetingSeatExcel） → 结果：成功时通过 `window.location.href = res.data` 触发浏览器下载导出文件，在 `finally` 中关闭 loading。 （`src/views/activity/activityList/meetingSeat/meetingSeat.vue#L1127-L1154`）

### 跳转发送会议排座消息通知或返回上一页（`send_seat_notice_or_return`）
- **触发入口**：`消息通知 / 返回` / `@click="resourceSend" / @click="returnBack"`（`src/views/activity/activityList/meetingSeat/meetingSeat.vue#L8-L11`, `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L17`）
- **前置条件**：页面顶部标题栏已渲染。
  1. 条件：点击「消息通知」时 → 调用 `this.$router.push` 跳转至 `/notice/msgSend`，携带 `msgType: 23`、`id: activityId`、`subjectId: activityId`、`subjectType: 3`、`noticeScene: 'meetingSeat'`。 → 结果：进入消息发送页面并预填会议排座通知上下文。 （`src/views/activity/activityList/meetingSeat/meetingSeat.vue#L1157-L1168`）
  2. 条件：点击「返回」时 → 调用本地混入 `src/common/mixin.js` 中的 `returnBack()` 关闭当前页签并执行 `this.$router.go(-1)`。 → 结果：返回来源页面。 （`src/views/activity/activityList/meetingSeat/meetingSeat.vue#L17`, `src/common/mixin.js#L423-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__meetingSeat__c001__getLayout` | loadLayout | `GET /admin/meetingSeat/layout` | `80f4ada1b27094e6451fef61972736499501d90abd221eeb40438bfb79d623bd` | if (!this.activityId) { return Promise.resolve() } | `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L491-L494` |
| `activitySet__meetingSeat__c002__getSeatList` | loadSeatList | `GET /admin/meetingSeat/seatList` | `6d4f10e323bb2c4d6aab8bf5dccefa34b0658f0373bf2fd8e9e3b2688e9c11e2` | if (!this.activityId) { return Promise.resolve() } | `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L519-L522` |
| `activitySet__meetingSeat__c003__getSeatStatistics` | loadStatistics | `GET /admin/meetingSeat/statistics` | `63324b09a9b722f309cfa60727838b60dacdd2d303a87a7cf3fffca08bb962e7` | if (!this.activityId) { return Promise.resolve() } | `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L539-L542` |
| `activitySet__meetingSeat__c004__signList` | loadSeatUserStatus | `POST /admin/activity_user/list` | `6705b5093865b658e4c5c529a4acb5cb7bdcc0baf97aebc881018637f615f82a` | if (!this.activityId) { return Promise.resolve() } | `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L554-L559` |
| `activitySet__meetingSeat__c005__setCheckInAnchor` | 设为签到锚点 | `POST /admin/meetingSeat/setCheckInAnchor` | `172491d8eccbb85e43984b2a59734fbc23950b35f8202eac0c3900a4e1089364` | if (this.isSeatDisabled(targetRow, targetCol)) { return this.$message.warning('该座位已禁止排座，请选择其他空位') } ; if (seatInfo.actUserId) { return this.$message.warning('签到锚点必须为空位') } | `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L661-L666` |
| `activitySet__meetingSeat__c006__clearCheckInAnchor` | 清除签到锚点 | `POST /admin/meetingSeat/clearCheckInAnchor` | `49925a6c376924432f0ad668392714dc91c939906f2156ec7ffcb96788358e23` | - | `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L675-L678` |
| `activitySet__meetingSeat__c007__initLayout` | doSaveLayout | `POST /admin/meetingSeat/initLayout` | `2972c3eca3494cb18239b481af9385eaf5a77ac0807342f4bf6385e4cb7987dd` | - | `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L825-L832` |
| `activitySet__meetingSeat__c008__getDistinctList` | querySearchAsync | `GET /admin/infoApp/article/getDistinctList` | `d6410cee7076e153a9237b6abc277ab8d98f29a982df2b87e642a148bab02c19` | if (!queryString \|\| !queryString.trim()) { return } | `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L856-L862` |
| `activitySet__meetingSeat__c009__articleListByIds` | getArticleListByIds | `GET /admin/infoApp/article/getListByIds` | `65b2107502a2113cac4bec97e7b6242581a4db2dbfd860cfb47358f634fbdf5f` | if (!this.guideArticleId) { this.articleList = [] return } | `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L873-L876` |
| `activitySet__meetingSeat__c010__initLayout` | 确 定 | `POST /admin/meetingSeat/initLayout` | `2972c3eca3494cb18239b481af9385eaf5a77ac0807342f4bf6385e4cb7987dd` | if (!this.layout.rowNum \|\| !this.layout.colNum) { return this.$message.warning('请先设置座位布局') } | `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L906-L913` |
| `activitySet__meetingSeat__c011__activityDetail` | loadJobList | `GET /admin/activity/{*}/detailV3` | `675ee4dc9551bc3916c62ba16a89e963407f02b37dcd060eae934284721e76fc` | if (!this.activityId) { return Promise.resolve() } | `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L954` |
| `activitySet__meetingSeat__c012__memberJobList` | loadJobList | `GET /admin/job/listV2` | `ec6caabed992e66bb1d1262d2d2cfcfac9c63ac7b7e62b9587eea1c42727e8c9` | if (!this.activityId) { return Promise.resolve() } | `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L960` |
| `activitySet__meetingSeat__c013__meetingSeatCustomerList` | getCustomerList | `GET /admin/meetingSeat/customerList` | `4ea5f458ddf950296bd6228741637ae056ac0c2977a4e983423a2b32f7d5bd2d` | - | `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L985` |
| `activitySet__meetingSeat__c014__meetingSeatCustomerList` | fetchAllUnassignedUsers | `GET /admin/meetingSeat/customerList` | `4ea5f458ddf950296bd6228741637ae056ac0c2977a4e983423a2b32f7d5bd2d` | - | `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L1027-L1035` |
| `activitySet__meetingSeat__c015__assignSeat` | {{ autoArrangeLoading ? '自动排座中...' : '自动排座' }} | `POST /admin/meetingSeat/assignSeat` | `c7e90a249aefa8a53519df9ef2e5d77459dc90de414c2b7993845120f3074fad` | - | `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L1106-L1109` |
| `activitySet__meetingSeat__c016__exportMeetingSeatExcel` | 导出 | `GET /admin/meetingSeat/exportToExcel` | `880934a02d24edd82a7e86b26ce593a1c3ab5ea35b53fad2a1b467af8cb711e9` | if (!this.layout.rowNum \|\| !this.layout.colNum) { return this.$message.warning('请先设置座位布局') } | `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L1142-L1145` |
| `activitySet__meetingSeat__c017__assignSeat` | doAssignSeat | `POST /admin/meetingSeat/assignSeat` | `c7e90a249aefa8a53519df9ef2e5d77459dc90de414c2b7993845120f3074fad` | if (!seatInfo.id) return this.$message.warning('座位不存在') ; if (seatInfo.disabled) return this.$message.warning('该座位已禁止排座') | `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L1237-L1240` |
| `activitySet__meetingSeat__c018__clearSeat` | 清空当前座位 | `POST /admin/meetingSeat/clearSeat` | `29cf9ea071da5646e58b3a4407fcff5ed01f2400cfbf01e48f533c57d1485ac9` | if (!seat) return ; if (command === 'clear') | `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L1312` |
| `activitySet__meetingSeat__c019__setSeatDisabled` | 清空当前座位 | `POST /admin/meetingSeat/setSeatDisabled` | `92ff143010b95f89ff01cd1645af2bdd01ba6bc6cebd03dc074b3433fa4ad133` | else of if (command === 'clear') ; if (command === 'disable') | `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L1320` |
| `activitySet__meetingSeat__c020__setSeatDisabled` | 清空当前座位 | `POST /admin/meetingSeat/setSeatDisabled` | `92ff143010b95f89ff01cd1645af2bdd01ba6bc6cebd03dc074b3433fa4ad133` | else of if (command === 'clearAnchor') ; if (command === 'enable') | `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L1333` |
| `activitySet__meetingSeat__c021__swapSeat` | handleSeatDragCompleted | `POST /admin/meetingSeat/swapSeat` | `41d3d07533f1358ee8604b62e5c8e64ea206e95eb8e030a86cbbed440ecf986c` | if (!from.seat.actUserId) return; ; if (from.seat.actUserId && to.seat.actUserId) | `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L1483` |
| `activitySet__meetingSeat__c022__moveSeat` | handleSeatDragCompleted | `POST /admin/meetingSeat/moveSeat` | `8c1a286289fcb0f7962e2f0bf2e4e43804280b85b061501fa39261102f434294` | if (!from.seat.actUserId) return; ; else of if (from.seat.actUserId && to.seat.actUserId) | `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L1485` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__meetingSeat__c003__getSeatStatistics` | `data.arrangedSeats` | `arrangedSeats` | 是 | - | `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L545` |
| `activitySet__meetingSeat__c003__getSeatStatistics` | `data.totalSeats` | `totalSeats` | 是 | - | `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L546` |
| `activitySet__meetingSeat__c004__signList` | `data.list` | `list` | 是 | - | `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L563` |
| `activitySet__meetingSeat__c008__getDistinctList` | `data.list` | `list` | 是 | - | `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L864` |
| `activitySet__meetingSeat__c011__activityDetail` | `<untraceable>` | `branchId` | 否 | `src/views/activity/activityList/constants/activityEditConstants.js#flattenActivityDetailVo` | `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L959` |
| `activitySet__meetingSeat__c013__meetingSeatCustomerList` | `data.list` | `list` | 是 | - | `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L988` |
| `activitySet__meetingSeat__c013__meetingSeatCustomerList` | `data.count` | `count` | 是 | - | `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L992` |
| `activitySet__meetingSeat__c014__meetingSeatCustomerList` | `data.list` | `list` | 是 | - | `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L1039` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `notice__msgSend`（参数：msgType, id, subjectId, subjectType, noticeScene，`src/views/activity/activityList/meetingSeat/meetingSeat.vue#L1158-L1167`）

## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/meetingSeat/initLayout`：保存行列布局、座号顺序与引导文章配置（包含缩小行列清空越界人员座位与锚点）。（`src/views/activity/activityList/meetingSeat/meetingSeat.vue#L825-L847`, `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L906-L931`）
- **[api_mutation]** `POST /admin/meetingSeat/assignSeat | clearSeat | setSeatDisabled | swapSeat | moveSeat | setCheckInAnchor | clearCheckInAnchor`：执行单人/自动排座、清空座位、禁排/解禁、座位移动与互换以及设置/清除签到排座锚点。（`src/views/activity/activityList/meetingSeat/meetingSeat.vue#L661-L686`, `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L1106-L1114`, `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L1237-L1245`, `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L1312-L1337`, `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L1482-L1486`）
- **[file_export]** `GET /admin/meetingSeat/exportToExcel`：获取会议排座 Excel 下载地址并通过 `window.location.href` 触发浏览器下载。（`src/views/activity/activityList/meetingSeat/meetingSeat.vue#L1142-L1150`）
- **[route_navigation]** `notice__msgSend`：点击「消息通知」携带会议排座场景参数跳转 `/notice/msgSend`。（`src/views/activity/activityList/meetingSeat/meetingSeat.vue#L1158-L1167`）

- **边界/异常**：未传 `query.id` 直接访问页面 → `loadLayout`、`loadSeatList`、`loadStatistics`、`loadSeatUserStatus`、`loadJobList` 均提前返回 `Promise.resolve()`，页面展示「请先设置座位布局」空态。（`src/views/activity/activityList/meetingSeat/meetingSeat.vue#L488-L490`, `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L515-L517`, `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L536-L538`, `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L551-L553`, `src/views/activity/activityList/meetingSeat/meetingSeat.vue#L951-L953`）
- **边界/异常**：自动排座循环中途某个 `assignSeat` 返回非 0 或网络异常 → 立即抛出异常中断后续排座，在 `catch` 中刷新页面数据并提示已安排人数与错误信息，不自动回滚已成功的排座。（`src/views/activity/activityList/meetingSeat/meetingSeat.vue#L1103-L1124`）
- **边界/异常**：缩小座位布局行列导致已排座人员或签到锚点越界 → `saveLayout` 先筛选越界已分配人员（展示前 3 人姓名及总数）与锚点移除提示，要求二次确认后才调用 `initLayout`。（`src/views/activity/activityList/meetingSeat/meetingSeat.vue#L740-L780`）
- **边界/异常**：未设置布局时点击「引导配置」并提交确定 → `confirmGuideArticle` 拦截并弹出「请先设置座位布局」警告，不调用 `initLayout`。（`src/views/activity/activityList/meetingSeat/meetingSeat.vue#L900-L903`）

## 八、待核实项与不确定性

- **[untraceable_response_transform]**（`refId=activitySet__meetingSeat__d001`）：`loadJobList` 中调用 `activityDetail`（`activitySet__meetingSeat__c011__activityDetail`）后响应经 `flattenActivityDetailVo` 进行双轨 VO 扁平化转换（存在 `vo.activity` 时展开，否则原样透传），消费的 `branchId` 字段无法静态唯一映射到单一原始响应路径。（`src/views/activity/activityList/meetingSeat/meetingSeat.vue#L954-L959`）
