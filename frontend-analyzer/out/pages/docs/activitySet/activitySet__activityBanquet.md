# `/activitySet/activityBanquet` — 活动管理 > 资源分配

- **`pageId`**：`activitySet__activityBanquet` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/activity/activityList/banquet/activityBanquet.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1997-L2005`

## 一、页面概览

该页面为「活动管理 / 资源分配」（`/activitySet/activityBanquet`）坐席与分组编排页，路由静态配置 `meta.hidden: true` 不在左侧导航展示，URL 直达仅校验登录态且不按 `res.path` 拦截。首屏根据 query 中的 `id` 与 `resourceId` 并行加载分组与成员列表（`GET /admin/banquet/tableList`）、资源详情配置（`GET /admin/banquet/resourceDetail`）以及活动所属分支机构的会员等级下拉（`GET /admin/activity/{*}/detailV3` 与 `GET /admin/job/listV2`）。页面支持分组增删改、贵宾/普通组切换、组及组内成员拖拽排序、内联修改座位号、侧滑宾客列表筛选与单人/批量进退组、自动排座、导入（复用 `member-import`）与导出，并可跳转消息通知（`/notice/msgSend`）和排座预览（`/activitySet/banquetPreview`）。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 资源分配」（`/activitySet/activityBanquet`），因静态路由声明 `meta.hidden: true` 不会在左侧菜单展示，通常由上游活动资源管理列表携带 `id` 与 `resourceId` 跳转进入。
- **URL 参数**：`id`：活动 ID，在 `created` 中赋给 `activityId`，用于加载分组列表、会员等级、宾客列表、导入导出、自动排座及跨页跳转。；`resourceId`：资源 ID，在 `created` 中赋给 `resourceId`，用于拉取资源详情、分组与宾客数据及提交各类资源/坐席变更。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/activityBanquet`） · 静态隐藏：`True`
- 静态路由配置 `meta.hidden: true`，无论后端 `res.path` 是否返回 `/activitySet/activityBanquet`，左侧导航栏均保持隐藏。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未配置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录将重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 物理路由裁剪；全局 `beforeEach` 守卫不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接携带参数访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部活动环节标题仅在 `agendaName` 非空时渲染 `v-if="agendaName"`。
- 每组状态标签按 `getBanquetNum(item.users)` 与 `item.seatNum` 比较结果展示：`===` 显示「已排满」，`>` 显示「已超出」，其余显示「未排满」。
- 每组右上角座席人数默认展示文本（`v-if="banquetId !== item.id"`），点击后切换为聚焦输入框（`v-else`）修改容量。
- 组内成员列表的「序号」列仅在 `!autoGroupNo`（未开启隐藏序号）时渲染；成员列表为空时隐藏 `draggable` 区域并展示「暂无数据」。
- 组内成员行中，未签到图标仅在 `v-if="!user.checkStatus"` 时显示红色提示图标，座位号单元格在 `editingGroupNoId === user.id` 时切换为输入框，并渲染拖拽手柄图标 `DraggedSvg`。
- 右侧宾客抽屉中，「批量进组」按钮区块仅在 `v-if="cusQuery.seated === 'false'"`（待分配标签）时显示，且按钮受 `:disabled="!!!multipleSelection.length"` 控制；表格勾选框 `:selectable="() => cusQuery.seated === 'false'"`；「席号」列及「退组」按钮仅在 `v-if="cusQuery.seated === 'true'"`（已分配标签）显示，否则操作列显示「入组」按钮。
- 「请选择要加入的组」弹窗内，分组下拉选择框仅在 `v-if="list.length"` 时显示，否则显示 `v-if="!list.length"` 提示「请先添加组」。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：16 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 16 个后端去重接口（24 个调用点）均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；Axios 封装自动注入 `shId` / `branchId` 公共参数与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 重置 `destroyedFlag = false`，从 `this.$route.query` 提取 `id`（`activityId`）与 `resourceId`，随后并发触发分组列表、资源详情与会员等级列表初始化。；结果：完成页面上下文参数初始化，为后续所有查询与变更请求提供 `activityId` 与 `resourceId`。 （证据：`src/views/activity/activityList/banquet/activityBanquet.vue#L418-L427`）
2. **[created]** 条件：仅在组件存活（`this.isAlive()`）时 → 调用 `getBanquetList()`，携带 `page=1`、`size=10000`、`activityId`、`resourceId` 请求分组与成员列表。（覆盖 `callId`: activitySet__activityBanquet__c004__getBanquetList）；结果：回填 `list`、`selectedTableMap`、总组数 `total`、已分配人数 `customerNum` 与总容纳人数 `seatNum`，并在 `$nextTick` 关闭 `loading`，每组内成员行渲染拖拽图标 `DraggedSvg`。 （证据：`src/views/activity/activityList/banquet/activityBanquet.vue#L141-L144`, `src/views/activity/activityList/banquet/activityBanquet.vue#L424`, `src/views/activity/activityList/banquet/activityBanquet.vue#L554-L575`）
3. **[created]** 条件：无条件 → 调用 `getResourceDetail()`，携带 `resourceId` 请求资源详情配置。（覆盖 `callId`: activitySet__activityBanquet__c002__resourceDetail）；结果：解析 `data.activityTitle`、`data.agendaTitle` 与 `data.resource`，更新顶部活动/资源/环节名称以及设置弹窗中的 `noSeatMsg`、`onShow`、`autoGroupNo` 状态。 （证据：`src/views/activity/activityList/banquet/activityBanquet.vue#L425`, `src/views/activity/activityList/banquet/activityBanquet.vue#L515-L534`）
4. **[created]** 条件：仅在 `this.activityId` 非空时 → 调用 `loadJobList()`，先以 `shId` 和 `activityId` 请求活动详情 `activityDetail`，经 `flattenActivityDetailVo` 扁平化获取活动所属 `branchId`。（覆盖 `callId`: activitySet__activityBanquet__c015__activityDetail）；结果：取得活动对应的 `branchId`（无值回退 0），用于下一步加载该分支机构下的会员等级选项；若 `res.errno !== 0` 则弹出 warning 并中断链式请求。 （证据：`src/views/activity/activityList/banquet/activityBanquet.vue#L426`, `src/views/activity/activityList/banquet/activityBanquet.vue#L859-L868`）
5. **[created]** 条件：仅在 `this.activityId` 非空且 `activityDetail` 返回 `errno === 0` 时 → 携带 `shId` 与上一步解析的 `branchId` 调用 `memberJobList` 拉取会员等级列表。（覆盖 `callId`: activitySet__activityBanquet__c016__memberJobList）；结果：填充宾客抽屉筛选下拉 `jobList`；若失败仅控制台记录错误，不阻塞页面主流程。 （证据：`src/views/activity/activityList/banquet/activityBanquet.vue#L869-L878`）

## 四、用户核心交互流

### 顶部快捷定位组号、消息通知、排座预览与返回（`navigate_and_quick_position`）
- **触发入口**：`搜组号 / 消息通知 / 预览 / 返 回` / `@click="quickPosition" / @click="resourceSend" / @click="preview()" / @click="returnBack()"`（`src/views/activity/activityList/banquet/activityBanquet.vue#L14-L24`, `src/views/activity/activityList/banquet/activityBanquet.vue#L37`）
- **前置条件**：快捷搜组号时需输入 `1 ~ list.length` 范围内的有效正整数。
  1. 条件：输入组号并回车或点击搜索图标时 → 执行 `quickPosition()` 校验 `quickPositionNum` 合法性并平滑滚动定位到对应 `cusItem-<sortOrder>` 卡片。 → 结果：页面平滑滚动至目标分组卡片；若组号越界或非数字则给出 warning 提示并清空输入。 （`src/views/activity/activityList/banquet/activityBanquet.vue#L1104-L1121`）
  2. 条件：点击「消息通知」按钮时 → 执行 `resourceSend()` 跳转至 `/notice/msgSend`，携带 `msgType=23`、`id: activityId`、`resourceId`。 → 结果：进入消息发送页向已分配资源人员发送通知。 （`src/views/activity/activityList/banquet/activityBanquet.vue#L537-L542`）
  3. 条件：点击「预览」按钮时 → 执行 `preview()` 跳转至 `/activitySet/banquetPreview`，携带 `id: activityId`、`title: activityName`、`resourceId`。 → 结果：进入排座预览页面查看当前分组展示效果。 （`src/views/activity/activityList/banquet/activityBanquet.vue#L1093-L1102`）
  4. 条件：点击「返 回」按钮时 → 执行 `returnBack()` 关闭当前页签并调用 `this.$router.go(-1)` 返回上一页。 → 结果：关闭标签页并回退至上游页面。 （`src/views/activity/activityList/banquet/activityBanquet.vue#L1088-L1091`）

### 新增分组、在指定组后插入分组与删除分组（`add_and_delete_banquet_group`）
- **触发入口**：`顶部「新增一组」/ 卡片「新增一组」/ 卡片「删除此分组」` / `@click="addBanquet" / @click="addNextBanquet(item)" / @click="delDanquet(item, index)"`（`src/views/activity/activityList/banquet/activityBanquet.vue#L25`, `src/views/activity/activityList/banquet/activityBanquet.vue#L104-L111`）
- **前置条件**：新增分组受 `addRequesting` 并发锁保护，请求进行中重复点击直接返回。；删除分组前需通过二次确认弹窗。
  1. 条件：点击顶部「新增一组」且 `!addRequesting` 时 → 复用最后一组（若无则默认 `type=1, seatNum=20`）构造参数并调用 `addBanquet` 创建新组。（`callId`: activitySet__activityBanquet__c007__addBanquet） → 结果：返回 `errno === 0` 时调用 `getBanquetList()` 刷新全部分组；`finally` 中释放 `addRequesting`。 （`src/views/activity/activityList/banquet/activityBanquet.vue#L614-L635`）
  2. 条件：点击某组卡片内「新增一组」且 `!addRequesting` 时 → 沿用当前组的 `type`、`seatNum` 与 `sortOrder` 调用 `addBanquet` 在其后插入新组。（`callId`: activitySet__activityBanquet__c008__addBanquet） → 结果：返回 `errno === 0` 时调用 `getBanquetList()` 刷新全部分组；`finally` 中释放 `addRequesting`。 （`src/views/activity/activityList/banquet/activityBanquet.vue#L638-L658`）
  3. 条件：点击卡片「删除此分组」并在 `$confirm` 中确认后 → 标记 `item.deleted = true` 与 `item.resourceId = this.resourceId`，调用 `banquetUpdateTable` 删除该分组。（`callId`: activitySet__activityBanquet__c009__banquetUpdateTable） → 结果：成功时刷新分组列表（`getBanquetList`）与宾客列表（`getCustomerList`），并清空当前选中组 `cusItem = {}`。 （`src/views/activity/activityList/banquet/activityBanquet.vue#L662-L679`）

### 编辑分组名称、容量、贵宾类型及拖拽排序分组（`edit_group_properties_and_drag_sort`）
- **触发入口**：`贵宾组图标 / 组名输入框 / 座席人数输入框 / 分组拖拽手柄` / `@click.stop="changeBanqustType(...)" / @blur="saveTableName(...)" / @blur="saveSeatNum(...)" / @end="onGroupDragEnd"`（`src/views/activity/activityList/banquet/activityBanquet.vue#L45-L90`）
- **前置条件**：修改座席人数时，`verification` 会实时剔除非数字、负数与小数部分；失焦保存要求 `seatNum` 不为 0。；拖拽分组要求 `oldIndex !== newIndex` 且目标项存在。
  1. 条件：点击分组卡片顶部贵宾图标时 → 在 `1`（贵宾组）与 `2`（普通组）间切换 `item.type`，附加 `resourceId` 后调用 `banquetUpdateTable`。（`callId`: activitySet__activityBanquet__c013__banquetUpdateTable） → 结果：弹出成功或警告提示，卡片标题背景色即时反映贵宾组状态。 （`src/views/activity/activityList/banquet/activityBanquet.vue#L68-L71`, `src/views/activity/activityList/banquet/activityBanquet.vue#L781-L788`）
  2. 条件：组名输入框失焦（或回车触发失焦）且 `list[index]` 存在时 → 合并 `list[index]` 与 `resourceId` 调用 `banquetUpdateTable` 保存新组名。（`callId`: activitySet__activityBanquet__c012__banquetUpdateTable） → 结果：成功时重置 `banquetId` 并刷新分组列表 `getBanquetList()`。 （`src/views/activity/activityList/banquet/activityBanquet.vue#L74-L78`, `src/views/activity/activityList/banquet/activityBanquet.vue#L763-L778`）
  3. 条件：点击座席人数进入编辑并在失焦时 `list[index].seatNum` 非 0 时 → 合并 `list[index]` 与 `resourceId` 调用 `banquetUpdateTable` 保存容量；若为 0 则警告「组人数不能为0！」不发请求。（`callId`: activitySet__activityBanquet__c011__banquetUpdateTable） → 结果：成功时退出编辑态（`banquetId = ''`）并刷新分组列表更新总容纳人数与满员状态标签。 （`src/views/activity/activityList/banquet/activityBanquet.vue#L81-L90`, `src/views/activity/activityList/banquet/activityBanquet.vue#L726-L760`）
  4. 条件：拖拽分组卡片结束且 `oldIndex !== newIndex` 且 `movedItem` 存在时 → 展示全屏 loading，携带 `groupId`、`sortOrder: newIndex + 1`、`resourceId` 调用 `banquetTableMove` 调整顺序。（`callId`: activitySet__activityBanquet__c010__banquetTableMove） → 结果：无论成功或失败均重新调用 `getBanquetList()` 同步最新或原状排序号，并在 `finally` 中关闭 loading。 （`src/views/activity/activityList/banquet/activityBanquet.vue#L45-L64`, `src/views/activity/activityList/banquet/activityBanquet.vue#L682-L723`）

### 组内成员座位号修改、拖拽排序与卡片内退组（`manage_group_members_inline`）
- **触发入口**：`编辑座位号图标 / 成员拖拽手柄 / 成员行「退组」` / `@click.stop="showGroupNoEdit(user)" + @blur="saveNote(...)" / @end="onUserDragEnd(evt, item)" / @click.stop="leave(user, item, userIndex)"`（`src/views/activity/activityList/banquet/activityBanquet.vue#L130-L179`）
- **前置条件**：仅在分组存在已分配成员（`item.users && item.users.length`）时可操作。；保存座位号要求 `row.id` 存在且新值与原 `row.groupNo` 不同。；拖拽成员要求 `oldIndex !== newIndex` 且目标成员存在。
  1. 条件：点击编辑图标修改座位号并在失焦时值发生变化 → 调用 `updateGroupNo` 提交 `resourceUserId` 与新 `groupNo`。（`callId`: activitySet__activityBanquet__c001__updateGroupNo） → 结果：提示「座位已修改」，清空编辑态并调用 `getUsersByTableId(item.id)` 刷新该组成员列表。 （`src/views/activity/activityList/banquet/activityBanquet.vue#L147-L162`, `src/views/activity/activityList/banquet/activityBanquet.vue#L472-L514`）
  2. 条件：拖拽组内成员手柄（`DraggedSvg`）结束且位置变化时 → 调用 `banquetUserMove` 提交成员 `id` 与新 `sortOrder: newIndex + 1`。（`callId`: activitySet__activityBanquet__c014__banquetUserMove） → 结果：展示提示并调用 `getUsersByTableId(tableItem.id)` 同步组内最新排序。 （`src/views/activity/activityList/banquet/activityBanquet.vue#L130-L144`, `src/views/activity/activityList/banquet/activityBanquet.vue#L791-L811`）
  3. 条件：点击组内成员行「退组」按钮时 → 构造 `seated: false` 与成员信息调用 `banquetSeat` 执行退组。（`callId`: activitySet__activityBanquet__c021__banquetSeat） → 结果：成功时先本地移除该成员，再并行刷新宾客列表与当前分组成员。 （`src/views/activity/activityList/banquet/activityBanquet.vue#L173-L176`, `src/views/activity/activityList/banquet/activityBanquet.vue#L1027-L1049`）
  4. 条件：上述座位号修改、组内拖拽或退组完成后 → 执行 `getUsersByTableId(tableId)` 拉取该分组最新成员与统计人数。（`callId`: activitySet__activityBanquet__c022__getUsersByTableId） → 结果：局部替换 `list` 中对应分组的 `users`，同步更新顶部 `customerNum` 与 `seatNum`。 （`src/views/activity/activityList/banquet/activityBanquet.vue#L1057-L1077`）

### 宾客侧滑列表筛选、批量进组及单人进退组（`guest_drawer_filter_and_seat_assignment`）
- **触发入口**：`卡片「选中我」/ 右侧悬浮「宾客列表」/ Tab 与筛选项 / 批量进组 / 入组 / 退组 / 选择组弹窗「确 定」` / `@click="showEdit" / @tab-click="handleClick" / @change="_search" / @sort-change="sortChange" / @click="batchGrouping" / @click="leaveJoin" / @click="choseCusConfirm"`（`src/views/activity/activityList/banquet/activityBanquet.vue#L112-L117`, `src/views/activity/activityList/banquet/activityBanquet.vue#L186-L282`）
- **前置条件**：点击卡片「选中我」会绑定 `cusItem`；点击悬浮「宾客列表」未绑定当前组（未选组点击「入组」将弹出分组选择框）。；「批量进组」仅在「待分配」Tab 下可用，需已选中分组 `cusItem.id` 且勾选至少一名宾客。
  1. 条件：打开宾客抽屉、切换待分配/已分配 Tab、筛选会员等级或关键词、列排序或翻页时 → 调用 `getCustomerList()` 携带 `seated`、`jobId`、`username`、`sortFiled`、`sortType` 及分页参数请求宾客列表。（`callId`: activitySet__activityBanquet__c017__customerList） → 结果：更新 `cusList`（计算分页序号 `index`）、总宾客数 `cusTotal` 与当前页签筛选数 `count`。 （`src/views/activity/activityList/banquet/activityBanquet.vue#L814-L852`, `src/views/activity/activityList/banquet/activityBanquet.vue#L880-L909`）
  2. 条件：在待分配 Tab 勾选宾客后点击「批量进组」，且 `cusItem.id` 与 `multipleSelection.length` 非空时 → 执行 `batchGrouping()` 携带所选 `actUserIds`、`groupId: cusItem.id`、`seated: true` 调用 `banquetSeat`。（`callId`: activitySet__activityBanquet__c018__banquetSeat） → 结果：成功时调整页码并清空表格多选状态，随后刷新宾客列表与当前分组 `getUsersByTableId(cusItem.id)`。 （`src/views/activity/activityList/banquet/activityBanquet.vue#L215-L217`, `src/views/activity/activityList/banquet/activityBanquet.vue#L911-L943`）
  3. 条件：点击宾客行「退组」，或已选中组且未满员时点击「入组」 → 执行 `leaveJoin(row, type)` 调用 `banquetSeat` 提交单人进组或退组（若未选组点击入组则先打开 `choseCusVis` 弹窗，若当前组已满则警告「该组已排满！」拦截）。（`callId`: activitySet__activityBanquet__c020__banquetSeat） → 结果：成功时更新分页、取消该行勾选（入组时）并刷新宾客列表与目标分组 `getUsersByTableId`。 （`src/views/activity/activityList/banquet/activityBanquet.vue#L238-L244`, `src/views/activity/activityList/banquet/activityBanquet.vue#L981-L1025`）
  4. 条件：未预先选组而触发「请选择要加入的组」弹窗，选择 `choseCusId` 后点击「确 定」 → 执行 `choseCusConfirm()` 校验 `choseCusId` 与 `joinRow.id` 后调用 `banquetSeat` 将该宾客加入所选组。（`callId`: activitySet__activityBanquet__c019__banquetSeat） → 结果：成功时刷新宾客列表与所选分组 `getUsersByTableId(choseCusId)`，清空 `joinRow` 并关闭弹窗。 （`src/views/activity/activityList/banquet/activityBanquet.vue#L265-L282`, `src/views/activity/activityList/banquet/activityBanquet.vue#L946-L979`）

### 更多功能：资源展示设置、自动排座、导入与导出（`more_actions_settings_autoseat_import_export`）
- **触发入口**：`更多功能下拉（设置 / 自动排座 / 导入 / 导出）及设置弹窗控件` / `@command="handleCommand" / @change="changeOnShow" / @change="changeOnAutoGroupNo" / @blur="savaSeatMsg"`（`src/views/activity/activityList/banquet/activityBanquet.vue#L26-L36`, `src/views/activity/activityList/banquet/activityBanquet.vue#L41`, `src/views/activity/activityList/banquet/activityBanquet.vue#L284-L299`）
- **前置条件**：「自动排座」与「导出」均需经过 `$confirm` 二次确认。
  1. 条件：选择「设置」打开弹窗并切换「对外展示」开关时 → 调用 `updateResource` 更新 `id` 与 `onShow`（关闭对外展示时同时附带 `groupVisible: false`）。（`callId`: activitySet__activityBanquet__c005__updateResource） → 结果：弹出成功或警告提示，保存对外展示状态。 （`src/views/activity/activityList/banquet/activityBanquet.vue#L286-L288`, `src/views/activity/activityList/banquet/activityBanquet.vue#L577-L587`）
  2. 条件：在设置弹窗切换「隐藏序号」开关时 → 调用 `updateResource` 更新 `id` 与 `autoGroupNo`。（`callId`: activitySet__activityBanquet__c006__updateResource） → 结果：成功时提示并重新拉取分组列表 `getBanquetList()`，同步切换组内成员序号列显隐。 （`src/views/activity/activityList/banquet/activityBanquet.vue#L289-L291`, `src/views/activity/activityList/banquet/activityBanquet.vue#L589-L601`）
  3. 条件：在设置弹窗「未分配提示」输入框失焦或回车时 → 执行 `savaSeatMsg()` 调用 `activityNoSeatMsg` 保存 `resourceId` 与 `unallocatedSeat`。（`callId`: activitySet__activityBanquet__c003__activityNoSeatMsg） → 结果：弹出成功或警告提示保存未分配提示文案。 （`src/views/activity/activityList/banquet/activityBanquet.vue#L292-L294`, `src/views/activity/activityList/banquet/activityBanquet.vue#L544-L552`）
  4. 条件：选择「自动排座」并确认后 → 调用 `autoSeat` 提交 `activityId` 与 `resourceId` 执行自动分组排座。（`callId`: activitySet__activityBanquet__c024__autoSeat） → 结果：成功时并行刷新宾客列表与分组列表。 （`src/views/activity/activityList/banquet/activityBanquet.vue#L32`, `src/views/activity/activityList/banquet/activityBanquet.vue#L1168-L1182`）
  5. 条件：选择「导入」时 → 将共享导入组件 `member-import`（`importType="banquetImport"`）的 `importVis` 置为 `true` 打开导入弹窗；导入成功后经 `@importSuccess` 回调触发 `getBanquetList()`。 → 结果：由共享导入组件完成模板下载与上传解析，成功后自动刷新当前资源分组列表。 （`src/views/activity/activityList/banquet/activityBanquet.vue#L33`, `src/views/activity/activityList/banquet/activityBanquet.vue#L41`, `src/views/activity/activityList/banquet/activityBanquet.vue#L1147-L1154`）
  6. 条件：选择「导出」并确认后 → 开启全屏 loading，调用 `banquetExcel` 获取导出文件链接。（`callId`: activitySet__activityBanquet__c023__banquetExcel） → 结果：返回 `errno === 0` 时通过 `window.location.href = res.data` 触发浏览器下载，并在 `finally` 关闭 loading。 （`src/views/activity/activityList/banquet/activityBanquet.vue#L34`, `src/views/activity/activityList/banquet/activityBanquet.vue#L1123-L1146`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__activityBanquet__c001__updateGroupNo` | saveNote | `POST /admin/banquet/updateGroupNo` | `b89d0412d1cc1f8d135efa4b0fe261bb29414ddb12056c81f55a57c73ddcfd6d` | if (!row.id) { this.note = ''; this.editingGroupNoId = ''; return; } ; if (String(this.note \|\| '') === String(row.groupNo \|\| '')) { this.note = ''; this.editingGroupNoId = ' | `src/views/activity/activityList/banquet/activityBanquet.vue#L501-L504` |
| `activitySet__activityBanquet__c002__resourceDetail` | 初始化/加载 | `GET /admin/banquet/resourceDetail` | `a044fd63457a7e3b3341a7549d7603d4ede3325168043732db4748005dc92693` | - | `src/views/activity/activityList/banquet/activityBanquet.vue#L516-L518` |
| `activitySet__activityBanquet__c003__activityNoSeatMsg` | savaSeatMsg | `POST /admin/banquet/updateUnallocatedSeat` | `44abb7f96977940cd052f08cb9f3bd6c37ad1f00a68422e02e6306c5cce92db5` | - | `src/views/activity/activityList/banquet/activityBanquet.vue#L545-L548` |
| `activitySet__activityBanquet__c004__getBanquetList` | getBanquetList | `GET /admin/banquet/tableList` | `f712fa8e77ad97b891c7157e97486306d9ef3d07b59854cfb1e5ce82afaf5c6e` | if (!this.isAlive()) return; | `src/views/activity/activityList/banquet/activityBanquet.vue#L560` |
| `activitySet__activityBanquet__c005__updateResource` | el-switch | `POST /admin/banquet/updateResource` | `becaf324caa9808cbf4fbe2ce37260463125654f1f1c3466ca164ba7bd7580a3` | - | `src/views/activity/activityList/banquet/activityBanquet.vue#L583` |
| `activitySet__activityBanquet__c006__updateResource` | el-switch | `POST /admin/banquet/updateResource` | `becaf324caa9808cbf4fbe2ce37260463125654f1f1c3466ca164ba7bd7580a3` | - | `src/views/activity/activityList/banquet/activityBanquet.vue#L594` |
| `activitySet__activityBanquet__c007__addBanquet` | 新增一组 | `POST /admin/banquet/createTable` | `2604be81e3936968123d2c7117939b7bfd057402bba1821772f17067c730dc14` | - | `src/views/activity/activityList/banquet/activityBanquet.vue#L627` |
| `activitySet__activityBanquet__c008__addBanquet` | 新增一组 | `POST /admin/banquet/createTable` | `2604be81e3936968123d2c7117939b7bfd057402bba1821772f17067c730dc14` | if (this.addRequesting) return | `src/views/activity/activityList/banquet/activityBanquet.vue#L650` |
| `activitySet__activityBanquet__c009__banquetUpdateTable` | 删除此分组 | `POST /admin/banquet/updateTable` | `e1ac89dbe0dfef15a812dad60cabae3272d856c1bf50658ac33a8e4400f80924` | - | `src/views/activity/activityList/banquet/activityBanquet.vue#L669` |
| `activitySet__activityBanquet__c010__banquetTableMove` | onGroupDragEnd | `POST /admin/banquet/table/move` | `d43a36fce557246d679efbea76e44ab232ddcaa78bf6e2b97165fbfdb3d6a969` | if (!movedItem) return; | `src/views/activity/activityList/banquet/activityBanquet.vue#L705-L709` |
| `activitySet__activityBanquet__c011__banquetUpdateTable` | saveSeatNum | `POST /admin/banquet/updateTable` | `e1ac89dbe0dfef15a812dad60cabae3272d856c1bf50658ac33a8e4400f80924` | if (!this.list[index]) return; ; else of if (!this.list[index].seatNum) | `src/views/activity/activityList/banquet/activityBanquet.vue#L750` |
| `activitySet__activityBanquet__c012__banquetUpdateTable` | saveTableName | `POST /admin/banquet/updateTable` | `e1ac89dbe0dfef15a812dad60cabae3272d856c1bf50658ac33a8e4400f80924` | if (!this.list[index]) return; | `src/views/activity/activityList/banquet/activityBanquet.vue#L770` |
| `activitySet__activityBanquet__c013__banquetUpdateTable` | i | `POST /admin/banquet/updateTable` | `e1ac89dbe0dfef15a812dad60cabae3272d856c1bf50658ac33a8e4400f80924` | - | `src/views/activity/activityList/banquet/activityBanquet.vue#L784` |
| `activitySet__activityBanquet__c014__banquetUserMove` | onUserDragEnd | `POST /admin/banquet/user/move` | `f64e57c9c447f4fe2e824a9099cc7988f6ee113cf0559d5c5e7aada8d615c35f` | if (oldIndex === newIndex) return; ; if (!movedUser) return; | `src/views/activity/activityList/banquet/activityBanquet.vue#L799-L802` |
| `activitySet__activityBanquet__c015__activityDetail` | loadJobList | `GET /admin/activity/{*}/detailV3` | `675ee4dc9551bc3916c62ba16a89e963407f02b37dcd060eae934284721e76fc` | if (!this.activityId) { return Promise.resolve(); } | `src/views/activity/activityList/banquet/activityBanquet.vue#L863` |
| `activitySet__activityBanquet__c016__memberJobList` | loadJobList | `GET /admin/job/listV2` | `ec6caabed992e66bb1d1262d2d2cfcfac9c63ac7b7e62b9587eea1c42727e8c9` | if (!this.activityId) { return Promise.resolve(); } | `src/views/activity/activityList/banquet/activityBanquet.vue#L869` |
| `activitySet__activityBanquet__c017__customerList` | getCustomerList | `GET /admin/banquet/customerList` | `c4e0252652611338d8fe5eb40997f62e9447211740b9df5460599934865505c2` | if (!this.isAlive()) return; | `src/views/activity/activityList/banquet/activityBanquet.vue#L890` |
| `activitySet__activityBanquet__c018__banquetSeat` | 批量进组 | `POST /admin/banquet/seat` | `476e0a29a8f9aea701420e080ab7d1a0fae27b9e6d92dc750d267b257df542da` | if (!this.cusItem.id) return this.$message.warning('请先选择一个组！') ; if (!this.multipleSelection.length) return this.$message.warning('请先选择宾客！') | `src/views/activity/activityList/banquet/activityBanquet.vue#L924` |
| `activitySet__activityBanquet__c019__banquetSeat` | 确 定 | `POST /admin/banquet/seat` | `476e0a29a8f9aea701420e080ab7d1a0fae27b9e6d92dc750d267b257df542da` | if (!this.choseCusId) return this.$message.warning('请选择要加入的组！'); ; if (!this.joinRow?.id) return; | `src/views/activity/activityList/banquet/activityBanquet.vue#L959` |
| `activitySet__activityBanquet__c020__banquetSeat` | 退组 | `POST /admin/banquet/seat` | `476e0a29a8f9aea701420e080ab7d1a0fae27b9e6d92dc750d267b257df542da` | - | `src/views/activity/activityList/banquet/activityBanquet.vue#L1004` |
| `activitySet__activityBanquet__c021__banquetSeat` | 退组 | `POST /admin/banquet/seat` | `476e0a29a8f9aea701420e080ab7d1a0fae27b9e6d92dc750d267b257df542da` | - | `src/views/activity/activityList/banquet/activityBanquet.vue#L1040` |
| `activitySet__activityBanquet__c022__getUsersByTableId` | getUsersByTableId | `GET /admin/banquet/table/users` | `30574e24883544fc3f439c1ea2f26bfc4fea3b44995cbb208ff1d1646981dc3e` | - | `src/views/activity/activityList/banquet/activityBanquet.vue#L1058-L1062` |
| `activitySet__activityBanquet__c023__banquetExcel` | exportTable | `GET /admin/banquet/exportToExcel` | `b62eec5675445b03f2bdec676527b669217f1a0718287dbd727775130865c059` | - | `src/views/activity/activityList/banquet/activityBanquet.vue#L1135-L1138` |
| `activitySet__activityBanquet__c024__autoSeat` | randomGrouping | `POST /admin/banquet/autoSeat` | `fcf40baed1dcf601a0424539e2051f0ad705e928245eeb313feeefec6d1bba7d` | if (!this.isAlive()) return; | `src/views/activity/activityList/banquet/activityBanquet.vue#L1175` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__activityBanquet__c002__resourceDetail` | `data.activityTitle` | `activityTitle` | 是 | - | `src/views/activity/activityList/banquet/activityBanquet.vue#L523` |
| `activitySet__activityBanquet__c002__resourceDetail` | `data.agendaTitle` | `agendaTitle` | 是 | - | `src/views/activity/activityList/banquet/activityBanquet.vue#L524` |
| `activitySet__activityBanquet__c002__resourceDetail` | `data.resource` | `resource` | 是 | - | `src/views/activity/activityList/banquet/activityBanquet.vue#L525` |
| `activitySet__activityBanquet__c004__getBanquetList` | `data.list` | `list` | 是 | - | `src/views/activity/activityList/banquet/activityBanquet.vue#L564` |
| `activitySet__activityBanquet__c004__getBanquetList` | `data.list` | `list` | 是 | - | `src/views/activity/activityList/banquet/activityBanquet.vue#L565` |
| `activitySet__activityBanquet__c004__getBanquetList` | `data.total` | `total` | 是 | - | `src/views/activity/activityList/banquet/activityBanquet.vue#L566` |
| `activitySet__activityBanquet__c004__getBanquetList` | `data.customerNum` | `customerNum` | 是 | - | `src/views/activity/activityList/banquet/activityBanquet.vue#L567` |
| `activitySet__activityBanquet__c004__getBanquetList` | `data.seatNum` | `seatNum` | 是 | - | `src/views/activity/activityList/banquet/activityBanquet.vue#L568` |
| `activitySet__activityBanquet__c015__activityDetail` | `<untraceable>` | `branchId` | 否 | `src/views/activity/activityList/constants/activityEditConstants.js#flattenActivityDetailVo` | `src/views/activity/activityList/banquet/activityBanquet.vue#L868` |
| `activitySet__activityBanquet__c017__customerList` | `data.list` | `list` | 是 | - | `src/views/activity/activityList/banquet/activityBanquet.vue#L894` |
| `activitySet__activityBanquet__c017__customerList` | `data.total` | `total` | 是 | - | `src/views/activity/activityList/banquet/activityBanquet.vue#L900` |
| `activitySet__activityBanquet__c017__customerList` | `data.count` | `count` | 是 | - | `src/views/activity/activityList/banquet/activityBanquet.vue#L901` |
| `activitySet__activityBanquet__c022__getUsersByTableId` | `data.list` | `list` | 是 | - | `src/views/activity/activityList/banquet/activityBanquet.vue#L1070` |
| `activitySet__activityBanquet__c022__getUsersByTableId` | `data.customerNum` | `customerNum` | 是 | - | `src/views/activity/activityList/banquet/activityBanquet.vue#L1073` |
| `activitySet__activityBanquet__c022__getUsersByTableId` | `data.seatNum` | `seatNum` | 是 | - | `src/views/activity/activityList/banquet/activityBanquet.vue#L1074` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__memberImport__memberImport`（`src/components/memberImport/memberImport.vue`，确定性：`conditional`）
  - `comp__components__column__DraggedSvg`（`src/components/column/DraggedSvg.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `notice__msgSend`（参数：msgType, id, resourceId，`src/views/activity/activityList/banquet/activityBanquet.vue#L538-L541`）
  - `go` → `-1`（参数：无，`src/views/activity/activityList/banquet/activityBanquet.vue#L1090`）
  - `push` → `activitySet__banquetPreview`（参数：id, title, resourceId，`src/views/activity/activityList/banquet/activityBanquet.vue#L1094-L1101`）

## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/banquet/createTable`：顶部或分组卡片点击「新增一组」创建新坐席分组。（`src/views/activity/activityList/banquet/activityBanquet.vue#L627`, `src/views/activity/activityList/banquet/activityBanquet.vue#L650`）
- **[api_mutation]** `POST /admin/banquet/updateTable`：删除分组、修改组名、修改容纳人数或切换贵宾/普通组类型。（`src/views/activity/activityList/banquet/activityBanquet.vue#L669`, `src/views/activity/activityList/banquet/activityBanquet.vue#L750`, `src/views/activity/activityList/banquet/activityBanquet.vue#L770`, `src/views/activity/activityList/banquet/activityBanquet.vue#L784`）
- **[api_mutation]** `POST /admin/banquet/seat`：单人/批量将宾客分配进组或移出分组。（`src/views/activity/activityList/banquet/activityBanquet.vue#L924`, `src/views/activity/activityList/banquet/activityBanquet.vue#L959`, `src/views/activity/activityList/banquet/activityBanquet.vue#L1004`, `src/views/activity/activityList/banquet/activityBanquet.vue#L1040`）
- **[api_mutation]** `POST /admin/banquet/table/move`：拖拽调整分组卡片顺序。（`src/views/activity/activityList/banquet/activityBanquet.vue#L705-L709`）
- **[api_mutation]** `POST /admin/banquet/user/move`：拖拽调整同组内成员排序。（`src/views/activity/activityList/banquet/activityBanquet.vue#L799-L802`）
- **[api_mutation]** `POST /admin/banquet/updateGroupNo`：内联修改组内成员座位号备注。（`src/views/activity/activityList/banquet/activityBanquet.vue#L501-L504`）
- **[api_mutation]** `POST /admin/banquet/updateResource`：修改资源的对外展示（`onShow`/`groupVisible`）与隐藏序号（`autoGroupNo`）开关。（`src/views/activity/activityList/banquet/activityBanquet.vue#L583`, `src/views/activity/activityList/banquet/activityBanquet.vue#L594`）
- **[api_mutation]** `POST /admin/banquet/updateUnallocatedSeat`：保存未分配坐席时的提示文案。（`src/views/activity/activityList/banquet/activityBanquet.vue#L545-L548`）
- **[api_mutation]** `POST /admin/banquet/autoSeat`：触发后端对当前资源未排座人员执行自动排座。（`src/views/activity/activityList/banquet/activityBanquet.vue#L1175`）
- **[file_export]** `GET /admin/banquet/exportToExcel`：获取导出表格 URL 并经 `window.location.href` 触发浏览器下载。（`src/views/activity/activityList/banquet/activityBanquet.vue#L1135-L1141`）
- **[shared_component_open]** `comp__components__memberImport__memberImport`：通过「更多功能 -> 导入」打开 `member-import` 弹窗执行排座数据导入。（`src/views/activity/activityList/banquet/activityBanquet.vue#L41`, `src/views/activity/activityList/banquet/activityBanquet.vue#L1147-L1151`）
- **[route_navigation]** `notice__msgSend`：点击「消息通知」跳转 `/notice/msgSend` 发送资源分配通知。（`src/views/activity/activityList/banquet/activityBanquet.vue#L538-L541`）
- **[route_navigation]** `activitySet__banquetPreview`：点击「预览」跳转 `/activitySet/banquetPreview` 预览资源排座结果。（`src/views/activity/activityList/banquet/activityBanquet.vue#L1094-L1101`）

- **边界/异常**：页面卸载或切换路由时仍有未返回异步请求 → `beforeDestroy` 将 `destroyedFlag` 置为 `true` 并执行 `cleanupPageState` 清理弹窗、表格选中状态与自定义 popper DOM；各异步回调均检查 `if (!this.isAlive()) return` 防止已销毁实例状态污染。（`src/views/activity/activityList/banquet/activityBanquet.vue#L432-L468`）
- **边界/异常**：修改组容量时输入 0 或非正整数字符 → `verification` 递归剔除非数字/负数/小数部分；失焦时若 `seatNum` 为 0 则提示「组人数不能为0！」并阻止提交。（`src/views/activity/activityList/banquet/activityBanquet.vue#L726-L744`）
- **边界/异常**：当前选中组人数已达上限（`getBanquetNum(cusItem.users) >= cusItem.seatNum * 1`）时点击宾客「入组」 → `leaveJoin` 直接弹出「该组已排满！」警告并拦截，不发送 `banquetSeat` 请求；但「批量进组」与「选组弹窗确认入组」未在前端做容量上限预检。（`src/views/activity/activityList/banquet/activityBanquet.vue#L911-L924`, `src/views/activity/activityList/banquet/activityBanquet.vue#L946-L959`, `src/views/activity/activityList/banquet/activityBanquet.vue#L997-L999`）
- **边界/异常**：拖拽分组或拖拽组内成员请求失败（`errno !== 0`） → 分别重新拉取 `getBanquetList()` 或 `getUsersByTableId()` 以恢复拖拽前的真实服务端顺序。（`src/views/activity/activityList/banquet/activityBanquet.vue#L711-L716`, `src/views/activity/activityList/banquet/activityBanquet.vue#L805-L808`）
- **边界/异常**：缺少 `activityId` 或加载会员等级下拉失败 → `loadJobList()` 直接返回或静默记录错误，不阻塞页面主列表与宾客抽屉，会员等级下拉保持为空（等价「全部」）。（`src/views/activity/activityList/banquet/activityBanquet.vue#L859-L878`）

## 八、待核实项与不确定性

- **[untraceable_response_transform]**（`refId=activitySet__activityBanquet__d001`）：`loadJobList` 调用 `activityDetail`（`activitySet__activityBanquet__c015__activityDetail`）后，经 `flattenActivityDetailVo` 进行双轨 VO 扁平化转换再读取 `res.data.branchId`，无法静态唯一映射至后端原始响应路径。（`src/views/activity/activityList/banquet/activityBanquet.vue#L863-L868`）
