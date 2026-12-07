# `/user/pastMember` — 会员管理 > 历届会员

- **`pageId`**：`user__pastMember` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/member/memberList/pastMember/pastMember.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1550-L1557`

## 一、页面概览

该页面为「会员管理 / 历届会员」列表页（`/user/pastMember`），左侧菜单显隐受后端 `res.path` 动态控制，路由直达仅要求已登录态且不按后端菜单路径拦截。首屏先拉取协会历届列表（`GET /admin/chamberSession/list`）并默认选中末届，再分页拉取该届会员数据（`GET /admin/chamberSession/members`）；页面依托 `xhy-table`、`member-import` 与 `member-drawer` 三个共享组件，支持按届切换、按单位/姓名搜索、行内弹出框修改备注（`POST /admin/chamberSession/updateSessionNote`）、删除历届会员记录（`POST /admin/chamberSession/deleteSession`）、按届导出 Excel（`GET /admin/chamberSession/exportMemberSession`）、打开会员名片抽屉，以及跳转至历届设置（`user__sessionSet`）、历届会员新增/编辑（`user__pastMemberAdd`）与保留的历届会员查看路由（`user__pastMemberCat`）。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 历届会员」（`/user/pastMember`），当后端返回的菜单路径包含 `/user/pastMember` 时在左侧导航栏可见，点击进入。
- **URL 参数**：本页面未读取路由 `query` 或 `params` 参数。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/pastMember`） · 静态隐藏：`False`
- 静态路由未设置 `meta.hidden`，由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/user/pastMember` 动态控制左侧导航菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 表格「单位名称」列仅在 `v-if="scope.row.memberType === 2 && scope.row.memberId"` 时渲染为可点击打开会员抽屉的高亮链接，否则展示纯文本。
- 表格「代表人」列仅在 `v-if="scope.row.memberType === 1 && scope.row.memberId"` 时渲染为可点击打开会员抽屉的高亮链接，否则展示纯文本。
- 表格「退会时间」列当 `formatDateTime(scope.row.endTime, 'ymd')` 与当前届期结束时间（`timeStartWithEnd.slice(13)`）一致时显示为空，仅展示提前退会日期。
- 导出弹窗的「确定」按钮附带 `v-prevent-re-click` 防重复点击指令；表格高度通过 `window.onresize` 动态计算为 `clientHeight - 300`。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 5 个后端接口均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 执行 `getPastMemberTime()`，从 Vuex 读取 `state.shId` 调用 `chamberSession` 获取历届时间列表，过滤出起止时间完整的届期并生成 `第X届` 标签；同时绑定 `window.onresize` 监听以自适应 `xhy-table` 高度。（覆盖 `callId`: user__pastMember__c005__chamberSession）；结果：若存在历届记录（`res.list.length >= 1`），默认选中末项设置 `sessionNum` 与 `timeStartWithEnd` 并 resolve 进入下一步；若无历届记录，弹出 `$confirm('暂无历届信息，请先去设置历届时间')`，用户确认后跳转 `sessionSet`（`user__sessionSet`）。 （证据：`src/views/member/memberList/pastMember/pastMember.vue#L192-L207`, `src/views/member/memberList/pastMember/pastMember.vue#L350-L388`）
2. **[created]** 条件：仅在 `getPastMemberTime()` 成功 resolve（获取到有效默认届数）时 → 执行 `getList()`，携带 `shId`、`sessionNum`、`page=1`、`size=10`（及非空 `username`、分会模式下 `branchIdMixin`）调用 `pastMember` 拉取当前届会员分页数据。（覆盖 `callId`: user__pastMember__c004__pastMember）；结果：接口返回 `errno === 0` 时对 `username` 执行 `unescape` 解码并生成分页序号 `index`，更新 `tableData` 与总数 `count` 渲染至 `xhy-table`。 （证据：`src/views/member/memberList/pastMember/pastMember.vue#L193-L195`, `src/views/member/memberList/pastMember/pastMember.vue#L325-L348`）

## 四、用户核心交互流

### 切换届数、关键词搜索与分页查询历届会员（`filter_search_and_paginate_past_members`）
- **触发入口**：`届数下拉选择框 / 单位名称或姓名搜索框及搜索按钮 / 底部分页器` / `@change="selectChange" / @input="_search" / @click="_search" / @size-change="handleSizeChange" / @current-change="handleCurrentChange"`（`src/views/member/memberList/pastMember/pastMember.vue#L9-L20`, `src/views/member/memberList/pastMember/pastMember.vue#L112-L116`）
- **前置条件**：已完成历届列表初始化。
  1. 条件：切换届数时同步更新 `timeStartWithEnd`；搜索或调整每页条数时将 `page` 重置为 1；翻页时更新 `page` → 调用 `getList()` 请求 `pastMember` 接口拉取对应届数与筛选条件的历届会员列表。（`callId`: user__pastMember__c004__pastMember） → 结果：刷新表格数据、分页序号与总人数显示。 （`src/views/member/memberList/pastMember/pastMember.vue#L320-L348`, `src/views/member/memberList/pastMember/pastMember.vue#L390-L407`）

### 行内弹窗修改历届会员备注（`edit_member_session_note_inline`）
- **触发入口**：`备注列编辑图标与 Popover` / `@after-enter="note = scope.row.note" / @hide="saveNote(scope)"`（`src/views/member/memberList/pastMember/pastMember.vue#L70-L91`）
- **前置条件**：目标行必须存在 `row.id`，且关闭 Popover 时输入的 `note` 与原值 `row.note` 不同（最多 20 字）。
  1. 条件：仅在 `row.id` 存在且 `this.note !== row.note` 时（否则重置 `note=''` 直接返回） → Popover 关闭时触发 `saveNote`，携带 `id: row.id`、`note: this.note`、`shId` 调用 `updateSessionNote` 保存备注。（`callId`: user__pastMember__c002__updateSessionNote） → 结果：返回 `errno === 0` 时即时更新当前行 `row.note`、提示「备注已修改」并清空临时变量 `note`；否则弹出 `res.errmsg` 警告。 （`src/views/member/memberList/pastMember/pastMember.vue#L253-L273`）

### 删除单条历届会员记录（`delete_past_member_session`）
- **触发入口**：`删除 -> 删除确认弹窗「确 定」` / `@click.stop="membersDelete(scope.row)" -> @click="submit_delete"`（`src/views/member/memberList/pastMember/pastMember.vue#L106`, `src/views/member/memberList/pastMember/pastMember.vue#L123-L130`）
- **前置条件**：待删除记录必须具备有效 `id`（`this.value` 非空）。
  1. 条件：点击行「删除」时 → 记录 `deleteSessionDetail = row`、`value = row.id`，拼装包含 `row.username` 的删除警示语并打开确认弹窗 `dialogVisible_delete = true`。 → 结果：展示「删除会员」确认对话框。 （`src/views/member/memberList/pastMember/pastMember.vue#L291-L299`）
  2. 条件：点击弹窗「确 定」且 `this.value` 存在时（否则提示「数据错误，没有id, 无法删除！」） → 关闭确认弹窗，携带 `memberSessionId`、`shId`、`memberId`（缺失时传 `'-999'`）及 `sessionNum` 字符串调用 `deleteSession`。（`callId`: user__pastMember__c003__deleteSession） → 结果：根据 `res.errno === 0` 展示成功或警告提示；成功时经 `delUpdatePage` 修正页码。 （`src/views/member/memberList/pastMember/pastMember.vue#L274-L290`）
  3. 条件：仅在 `deleteSession` 返回 `res.errno === 0` 时 → 调用 `getList()` 重新拉取当前届会员列表。（`callId`: user__pastMember__c004__pastMember） → 结果：表格刷新并移除已删除的历届会员记录。 （`src/views/member/memberList/pastMember/pastMember.vue#L285-L288`, `src/views/member/memberList/pastMember/pastMember.vue#L325-L348`）

### 通过「更多操作」新增、批量导入或按届导出历届会员（`more_actions_add_import_export`）
- **触发入口**：`更多操作（添加 / 导入 / 导出） -> 导出弹窗「确定」` / `@command="handleMoreCommand" / @importSuccess="importSuccess" / @click="memberExport"`（`src/views/member/memberList/pastMember/pastMember.vue#L29-L38`, `src/views/member/memberList/pastMember/pastMember.vue#L118-L119`, `src/views/member/memberList/pastMember/pastMember.vue#L132-L145`）
- **前置条件**：导出前必须在「历届会员导出」弹窗中选择目标届数 `exportSessionNum`。
  1. 条件：选择菜单项 `command === 'add'` 时 → 执行 `memberAdd()` 跳转至 `/user/pastMemberAdd`（`user__pastMemberAdd`）新增历届会员。 → 结果：进入历届会员新增表单页。 （`src/views/member/memberList/pastMember/pastMember.vue#L215-L232`）
  2. 条件：选择菜单项 `command === 'import'` 时 → 调用共享导入组件 `member-import`（`comp__components__memberImport__memberImport`）的 `$refs['past-member-import'].clickImport()` 打开历届会员导入流程；导入成功后触发 `@importSuccess="importSuccess"` 重新调用 `getList()`。（`callId`: user__pastMember__c004__pastMember） → 结果：完成历届会员批量导入并刷新当前表格数据。 （`src/views/member/memberList/pastMember/pastMember.vue#L118-L119`, `src/views/member/memberList/pastMember/pastMember.vue#L233-L235`, `src/views/member/memberList/pastMember/pastMember.vue#L434-L436`）
  3. 条件：选择菜单项 `command === 'export'` 打开导出弹窗，选定 `exportSessionNum` 后点击「确定」（未选届数则提示「请选择要导出的届数！」） → 调用 `excelSession` 携带 `shId` 与 `sessionNum: this.exportSessionNum` 生成导出文件链接，并关闭导出弹窗 `exportPastMemberVis = false`。（`callId`: user__pastMember__c001__excelSession） → 结果：返回 `errno === 0` 时通过 `window.location.href = res.data` 触发浏览器下载导出 Excel；否则弹出 `res.errmsg` 警告。 （`src/views/member/memberList/pastMember/pastMember.vue#L223-L225`, `src/views/member/memberList/pastMember/pastMember.vue#L236-L252`）

### 打开会员名片抽屉及跳转历届设置、编辑或详情查看页（`open_member_drawer_and_navigate_detail`）
- **触发入口**：`历届设置 / 单位名称或代表人链接 / 编辑（及保留方法 membersCheck）` / `@click="popupDialog_modify()" / @click.stop="openMemberCard(scope.row)" / @click.stop="membersEdit(scope.row)" / membersCheck(row)`（`src/views/member/memberList/pastMember/pastMember.vue#L28`, `src/views/member/memberList/pastMember/pastMember.vue#L49-L63`, `src/views/member/memberList/pastMember/pastMember.vue#L105`, `src/views/member/memberList/pastMember/pastMember.vue#L121`）
- **前置条件**：打开会员抽屉要求存在 `row.memberId`（且单位列需 `memberType === 2`、代表人列需 `memberType === 1`）。；点击「编辑」要求 `row.id` 非空。
  1. 条件：点击「单位名称」或「代表人」链接且 `row.memberId` 存在时 → 调用共享抽屉组件 `member-drawer`（`comp__components__xhyDrawer__memberDrawer`）的 `openDrawer({ memberId: row.memberId })`。 → 结果：侧边划出会员档案名片抽屉展示该会员的详细资料。 （`src/views/member/memberList/pastMember/pastMember.vue#L121`, `src/views/member/memberList/pastMember/pastMember.vue#L428-L433`）
  2. 条件：点击「历届设置」或点击行「编辑」（`row.id` 存在）或触发保留方法 `membersCheck(row)`（`row.id` 存在）时 → 分别通过 `$router.push` 跳转至 `sessionSet`（`user__sessionSet`）、`/user/pastMemberAdd`（`user__pastMemberAdd`，携带 `id`）或 `/user/pastMemberCat`（`user__pastMemberCat`，携带 `id`）。 → 结果：进入对应的历届时间设置页、历届会员编辑页或查看页。 （`src/views/member/memberList/pastMember/pastMember.vue#L300-L318`, `src/views/member/memberList/pastMember/pastMember.vue#L425-L427`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__pastMember__c001__excelSession` | 确定 | `GET /admin/chamberSession/exportMemberSession` | `232dacc34c31891df9d3e6ffea8e46fe265c8f064d47286eb522d184404f4fd5` | if (!this.exportSessionNum) { return this.$message.warning('请选择要导出的届数！') } | `src/views/member/memberList/pastMember/pastMember.vue#L244` |
| `user__pastMember__c002__updateSessionNote` | saveNote | `POST /admin/chamberSession/updateSessionNote` | `14aa91241cc498ea7773e276cb9d3db400d2544be5e8fc39c7a975803c14dfab` | if (!row.id) { this.note = ''; return; } ; if (this.note === row.note) { this.note = ''; return; } | `src/views/member/memberList/pastMember/pastMember.vue#L262-L266` |
| `user__pastMember__c003__deleteSession` | 确 定 | `POST /admin/chamberSession/deleteSession` | `54a9991f769701aecc66069d734f5a906dc09dabf48c776b49f2f7f907a17f61` | if (!this.value) return this.$message.warning('数据错误，没有id, 无法删除！') | `src/views/member/memberList/pastMember/pastMember.vue#L283` |
| `user__pastMember__c004__pastMember` | 初始化/加载 | `GET /admin/chamberSession/members` | `42a5e09267d3c0872738610f9a93c6b73c5c8194e97a3d40ee378fec16a15ac2` | - | `src/views/member/memberList/pastMember/pastMember.vue#L336` |
| `user__pastMember__c005__chamberSession` | getPastMemberTime | `GET /admin/chamberSession/list` | `e281e5fb2fb07f988413097caf77a42a8f7b912faaeec70e6271ed27d83e0374` | - | `src/views/member/memberList/pastMember/pastMember.vue#L352-L354` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `user__pastMember__c004__pastMember` | `data.list` | `list` | 是 | - | `src/views/member/memberList/pastMember/pastMember.vue#L339` |
| `user__pastMember__c004__pastMember` | `data.total` | `total` | 是 | - | `src/views/member/memberList/pastMember/pastMember.vue#L340` |
| `user__pastMember__c005__chamberSession` | `data.list` | `list` | 是 | - | `src/views/member/memberList/pastMember/pastMember.vue#L358` |
| `user__pastMember__c005__chamberSession` | `data.list.length` | `list.length` | 是 | - | `src/views/member/memberList/pastMember/pastMember.vue#L366` |
| `user__pastMember__c005__chamberSession` | `data.list.length` | `list.length` | 是 | - | `src/views/member/memberList/pastMember/pastMember.vue#L367` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`conditional`）
  - `comp__components__memberImport__memberImport`（`src/components/memberImport/memberImport.vue`，确定性：`conditional`）
  - `comp__components__xhyDrawer__memberDrawer`（`src/components/xhyDrawer/memberDrawer.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `user__pastMemberAdd`（参数：无，`src/views/member/memberList/pastMember/pastMember.vue#L229-L231`）
  - `push` → `user__pastMemberCat`（参数：id，`src/views/member/memberList/pastMember/pastMember.vue#L303-L308`）
  - `push` → `user__pastMemberAdd`（参数：id，`src/views/member/memberList/pastMember/pastMember.vue#L312-L317`）
  - `push` → `user__sessionSet`（参数：无，`src/views/member/memberList/pastMember/pastMember.vue#L377`）
  - `push` → `user__sessionSet`（参数：无，`src/views/member/memberList/pastMember/pastMember.vue#L426`）

## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/chamberSession/updateSessionNote`：备注 Popover 关闭且内容变化时更新单条历届会员备注。（`src/views/member/memberList/pastMember/pastMember.vue#L262-L266`）
- **[api_mutation]** `POST /admin/chamberSession/deleteSession`：确认删除后移除指定历届会员记录。（`src/views/member/memberList/pastMember/pastMember.vue#L283`）
- **[file_export]** `GET /admin/chamberSession/exportMemberSession`：按选定届数调用 `excelSession` 获取导出文件地址并通过 `window.location.href` 触发浏览器下载。（`src/views/member/memberList/pastMember/pastMember.vue#L244-L250`）
- **[shared_component_open]** `comp__components__memberImport__memberImport`：通过 `$refs['past-member-import'].clickImport()` 打开历届会员导入组件弹窗。（`src/views/member/memberList/pastMember/pastMember.vue#L118-L119`, `src/views/member/memberList/pastMember/pastMember.vue#L233-L235`）
- **[shared_component_open]** `comp__components__xhyDrawer__memberDrawer`：点击单位名称或代表人链接时调用 `$refs.memberDrawer.openDrawer({ memberId })` 打开会员抽屉。（`src/views/member/memberList/pastMember/pastMember.vue#L121`, `src/views/member/memberList/pastMember/pastMember.vue#L428-L433`）
- **[route_navigation]** `user__pastMemberAdd`：点击「添加」或行「编辑」跳转至 `/user/pastMemberAdd`（编辑时携带 `query.id`）。（`src/views/member/memberList/pastMember/pastMember.vue#L228-L232`, `src/views/member/memberList/pastMember/pastMember.vue#L310-L318`）
- **[route_navigation]** `user__sessionSet`：点击「历届设置」或在无历届数据时确认提醒弹窗后跳转至 `sessionSet`。（`src/views/member/memberList/pastMember/pastMember.vue#L374-L378`, `src/views/member/memberList/pastMember/pastMember.vue#L425-L427`）
- **[route_navigation]** `user__pastMemberCat`：脚本保留 `membersCheck(row)` 方法跳转至 `/user/pastMemberCat` 并传递 `query.id`。（`src/views/member/memberList/pastMember/pastMember.vue#L300-L309`）

- **边界/异常**：`chamberSession` 返回数据中存在缺少起止时间的脏数据，或返回空列表 → `getPastMemberTime()` 过滤 `pastTimeList` 后仍用未过滤的 `res.list.length - 1` 下标取值，若过滤后数组变短会导致 `item` 为空并直接 `return`（Promise 永不 resolve，列表不加载）；空列表时弹出「历届设置提醒」确认框引导跳转 `sessionSet`。（`src/views/member/memberList/pastMember/pastMember.vue#L358-L379`）
- **边界/异常**：下拉切换届数（`selectChange`） → `selectChange` 未将 `page` 重置为 1，且将 `timeStartWithEnd` 格式化为斜杠分隔（`YYYY/MM/DD至YYYY/MM/DD`），与首屏的 `YYYY-MM-DD 至 YYYY-MM-DD` 格式不一致，会影响退会时间列中 `timeStartWithEnd.slice(13)` 的等值判断。（`src/views/member/memberList/pastMember/pastMember.vue#L98-L100`, `src/views/member/memberList/pastMember/pastMember.vue#L371`, `src/views/member/memberList/pastMember/pastMember.vue#L390-L396`）
- **边界/异常**：脚本中定义了 `membersCheck` 跳转 `/user/pastMemberCat` 但模板无绑定按钮；组件 `name` 大小写与路由名不一致 → 当前界面操作列仅提供「编辑」「删除」按钮，`membersCheck` 无直接触发入口；组件声明 `name: 'pastmember'` 与路由 `name: 'pastMember'` 存在大小写差异。（`src/views/member/memberList/pastMember/pastMember.vue#L103-L108`, `src/views/member/memberList/pastMember/pastMember.vue#L158`, `src/views/member/memberList/pastMember/pastMember.vue#L300-L309`）

## 八、待核实项与不确定性

- 无显式不确定项。
