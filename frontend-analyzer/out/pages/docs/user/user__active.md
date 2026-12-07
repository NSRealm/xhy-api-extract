# `/user/active` — 会员管理 > 会员积分

- **`pageId`**：`user__active` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/member/memberList/active/active.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1358-L1366`

## 一、页面概览

该页面为「会员管理 / 会员积分」列表页（`/user/active`），静态路由标记 `meta.hidden: true` 且受后端 `res.path` 控制左侧菜单显隐，但路由守卫 `beforeEach` 不按 `res.path` 拦截 URL 直达，已登录管理员可直接访问。首屏自动调用 `GET /admin/point/pointList` 分页加载用户、会员或专家的年度积分榜单，支持按积分类型、专家状态、年份与关键词筛选，以及调用 `GET /admin/point/excelExport` 导出积分、唤起共享导入组件 `comp__components__memberImport__memberImport` 导入积分；同时支持跳转至积分明细页（`/user/activeDetail`）与积分规则页（`/user/pointRules`），并通过用户/会员抽屉查看主体详情。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 会员积分」（`/user/active`），静态路由配置 `meta.hidden: true`，通常由上游会员管理页面跳转或 URL 直达进入。
- **URL 参数**：本页面未读取路由 `query` 或 `params` 参数。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/active`） · 静态隐藏：`True`
- 静态路由已设置 `meta.hidden: true`，且在 `getAddRoute` 中仍按后端返回的 `res.path` 是否包含 `/user/active` 计算左侧导航显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 专家状态筛选下拉框仅在 `v-if="pointType === 3"`（专家积分）时渲染，提供 `''`（全部）、`0`（正常）、`1`（离库）三个选项。
- 表格「头像」「姓名」「手机号码」「单位名称」「单位职务」列仅在 `v-if="[1,3].includes(pointType)"`（用户或专家积分）时渲染；其中头像图片仅在 `v-if="scope.row.ownAvatar"` 时展示。
- 表格「会员类型」「主体名称」「会员等级」列仅在 `v-if="pointType === 2"`（会员积分）时渲染；会员等级单元格在 `!isIdEmpty(memberId)` 时附加链接样式 `xhy-link-o`。
- 共享导入组件 `member-import`（`comp__components__memberImport__memberImport`）挂载于页面底部，仅在点击批量操作「导入当前类型积分」调用 `clickImport()` 时弹出。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：2 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 2 个后端接口均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 设置 `pageStateMixin` 需缓存的状态键 `needSetDataKeyMixin`（`page`、`limit`、`pointType`、`searchYear`、`username`、`expertStatus`），调用 `getPointList()` 携带 `shId`、`page=1`、`limit=10`、`pointType=1`（或缓存值）及当前年份 `year` 请求积分列表，并绑定 `window.onresize` 动态调整表格高度。（覆盖 `callId`: user__active__c002__getPointList）；结果：接口返回 `errno === 0` 时为 `data.list` 计算分页序号 `index` 并渲染到 `xhy-table`（`activeList`），更新总数 `count`；否则弹出 warning 提示。 （证据：`src/views/member/memberList/active/active.vue#L57-L108`, `src/views/member/memberList/active/active.vue#L171-L177`, `src/views/member/memberList/active/active.vue#L259-L285`）
2. **[mounted]** 条件：无条件 → 执行 `changeTableHeight()`，按 `document.documentElement.clientHeight - 220` 计算并设置 `xhy-table` 的 `max-height`。；结果：表格最大高度适配当前视口尺寸。 （证据：`src/views/member/memberList/active/active.vue#L179-L181`, `src/views/member/memberList/active/active.vue#L205-L208`）

## 四、用户核心交互流

### 切换积分类型、筛选条件及分页查询积分列表（`filter_search_and_paginate_points`）
- **触发入口**：`积分类型下拉（用户/会员/专家）/ 专家状态下拉 / 选择时间年份 / 搜索输入框与按钮 / 分页器` / `@change="handleChangeType" / @change="_search" / @input="_search" / @click="_search" / @current-change="handleCurrentChange" / @size-change="handleSizeChange"`（`src/views/member/memberList/active/active.vue#L6-L39`, `src/views/member/memberList/active/active.vue#L110-L115`）
- **前置条件**：专家状态下拉仅在 `pointType === 3` 时展示；搜索触发函数 `_search` 经 `debounce` 防抖处理。
  1. 条件：切换积分类型（`handleChangeType`）时 → 将 `page` 重置为 1，若切换至非专家类型（`pointType !== 3`）则清空 `expertStatus` 为 `''`，随后调用 `getPointList()` 请求对应类型的积分列表。（`callId`: user__active__c002__getPointList） → 结果：刷新表格列结构与分页数据，列表显示所选类型（用户/会员/专家）的积分排名。 （`src/views/member/memberList/active/active.vue#L259-L298`）
  2. 条件：修改专家状态、年份、关键词（`_search`），或改变每页条数（`handleSizeChange`）/翻页（`handleCurrentChange`）时 → 筛选与修改每页条数时将 `page` 置为 1；当 `username` 非空时传入 `username`，当 `pointType === 3 && expertStatus !== ''` 时传入 `expertStatus`，调用 `getPointList` 拉取最新分页结果。（`callId`: user__active__c002__getPointList） → 结果：更新 `activeList`（含重算 `index`）及总条数 `count`。 （`src/views/member/memberList/active/active.vue#L254-L285`, `src/views/member/memberList/active/active.vue#L300-L309`）

### 批量导入或导出当前类型积分（`batch_import_or_export_points`）
- **触发入口**：`批量操作（导入当前类型积分 / 导出当前类型积分）` / `@command="changeBatchOperation"`（`src/views/member/memberList/active/active.vue#L44-L52`）
- **前置条件**：导入使用当前选中的 `pointType`；导出使用当前选中的 `pointType` 与 `searchYear`。
  1. 条件：仅在下拉选择 `command === 1`（导入当前类型积分）时 → 设置 `userPoint = "userContributePoint"` 并调用 `this.$refs['user-point-import'].clickImport()` 打开共享导入组件 `member-import`（`importType="memberPoint"`）；导入成功触发 `@importSuccess="importSuccess"` 后将 `page` 重置为 1 并刷新积分列表。（`callId`: user__active__c002__getPointList） → 结果：弹出积分导入交互流程，并在导入完成后自动刷新第一页积分列表。 （`src/views/member/memberList/active/active.vue#L117`, `src/views/member/memberList/active/active.vue#L210-L215`, `src/views/member/memberList/active/active.vue#L240-L243`）
  2. 条件：仅在下拉选择 `command === 2`（导出当前类型积分）时 → 展示全屏「文件导出中...」loading，调用 `pointExcelExport` 传入 `shId`、`type: pointType`、`year: searchYear` 请求导出文件地址，并在 `finally` 中关闭 loading。（`callId`: user__active__c001__pointExcelExport） → 结果：接口返回 `errno === 0` 时通过 `window.location.href = res.data` 触发浏览器下载导出表格；否则弹出 warning 提示。 （`src/views/member/memberList/active/active.vue#L216-L237`）

### 查看积分明细、积分规则或返回上一页（`navigate_to_point_detail_or_rules`）
- **触发入口**：`积分列眼睛图标 / 积分规则 / 返回` / `@click="linkSelfMemberPoints(scope.row)" / @click="linkToPointRules" / @click="returnBack"`（`src/views/member/memberList/active/active.vue#L43`, `src/views/member/memberList/active/active.vue#L53`, `src/views/member/memberList/active/active.vue#L101-L103`）
- **前置条件**：无额外按钮权限限制。
  1. 条件：点击积分列查看图标（`linkSelfMemberPoints`）时 → 调用 `this.$router.push` 跳转至 `/user/activeDetail`，通过 `query` 传入 `subjectName`（`pointType === 1 ? row.username : row.memberName`）、`jobName`、`year: searchYear`、`memberId`、`userId`、`type: pointType`。 → 结果：进入对应主体的年度积分明细页面。 （`src/views/member/memberList/active/active.vue#L311-L323`）
  2. 条件：点击「积分规则」（`linkToPointRules`）时 → 调用 `this.$router.push` 跳转至 `/user/pointRules`，通过 `query` 传入 `pointType`。 → 结果：进入当前积分类型的规则配置页面。 （`src/views/member/memberList/active/active.vue#L325-L332`）
  3. 条件：点击「返回」（`returnBack`）时 → 执行 `mixin.js` 提供的 `returnBack()`，关闭当前页签（`$closeTagView()`）并执行 `this.$router.go(-1)`。 → 结果：关闭当前标签页并返回上一个历史路由。 （`src/views/member/memberList/active/active.vue#L53`, `src/common/mixin.js#L423-L426`）

### 点击姓名或会员等级打开详情抽屉（`open_user_or_member_drawer`）
- **触发入口**：`姓名链接 / 会员等级链接` / `@click="drawerOpen({type:'toUser',idObj:{userId:scope.row.userId}})" / @click="drawerOpen({type:'toMember',idObj:{memberId: memberId}})"`（`src/views/member/memberList/active/active.vue#L74`, `src/views/member/memberList/active/active.vue#L90-L93`）
- **前置条件**：姓名列仅在 `[1,3].includes(pointType)` 时展示；会员等级列仅在 `pointType === 2` 时展示。
  1. 条件：点击列表行中的姓名或会员等级文本时 → 调用 `drawerOpen` 分别传入 `{type: 'toUser', idObj: {userId: scope.row.userId}}` 或 `{type: 'toMember', idObj: {memberId}}`，唤起页面挂载的 `<user-drawer>` 或 `<member-drawer>`。 → 结果：在侧边抽屉中展示对应用户或会员详情。 （`src/views/member/memberList/active/active.vue#L74`, `src/views/member/memberList/active/active.vue#L90-L93`, `src/views/member/memberList/active/active.vue#L118-L119`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__active__c001__pointExcelExport` | 批量操作 导入当前类型积分 导出当前类型积分 | `GET /admin/point/excelExport` | `09f9699536ac85fb4fe924ff21f7ffcbc3f35ca1ee3a201c70fa709a497807a4` | - | `src/views/member/memberList/active/active.vue#L223-L227` |
| `user__active__c002__getPointList` | getPointList | `GET /admin/point/pointList` | `2ae3566e235c0fdd01873e9b554b94d06e483c937ff7da7f62fe51ce5d7a50f1` | - | `src/views/member/memberList/active/active.vue#L271` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `user__active__c002__getPointList` | `data.list` | `list` | 是 | - | `src/views/member/memberList/active/active.vue#L275` |
| `user__active__c002__getPointList` | `data.count` | `count` | 是 | - | `src/views/member/memberList/active/active.vue#L280` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
  - `comp__components__memberImport__memberImport`（`src/components/memberImport/memberImport.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `user__activeDetail`（参数：subjectName, jobName, year, memberId, userId, type，`src/views/member/memberList/active/active.vue#L312-L322`）
  - `push` → `user__pointRules`（参数：pointType，`src/views/member/memberList/active/active.vue#L326-L331`）
  - `push` → `/user/expertPointApply`（参数：pointType，`src/views/member/memberList/active/active.vue#L335-L340`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__memberImport__memberImport`：批量操作选择「导入当前类型积分」时调用 `member-import` 的 `clickImport()` 打开积分批量导入流程。（`src/views/member/memberList/active/active.vue#L117`, `src/views/member/memberList/active/active.vue#L212-L215`）
- **[file_export]** `GET /admin/point/excelExport`：批量操作选择「导出当前类型积分」后通过 `window.location.href = res.data` 下载后端生成的 Excel 文件。（`src/views/member/memberList/active/active.vue#L223-L235`）
- **[route_navigation]** `user__activeDetail`：点击行内积分查看图标跳转至 `/user/activeDetail` 查看该主体年度积分明细。（`src/views/member/memberList/active/active.vue#L312-L322`）
- **[route_navigation]** `user__pointRules`：点击「积分规则」跳转至 `/user/pointRules` 查看或配置当前类型积分规则。（`src/views/member/memberList/active/active.vue#L326-L331`）

- **边界/异常**：脚本保留 `exportExpertPointApply()` 方法跳转 `/user/expertPointApply`，但模板中未绑定任何触发元素且路由表中无对应已注册 `pageId` → 该方法当前属于未绑定入口的保留代码，无法通过本页 UI 触发。（`src/views/member/memberList/active/active.vue#L334-L341`）
- **边界/异常**：在专家积分（`pointType === 3`）视图下点击查看积分明细 → `linkSelfMemberPoints` 使用 `this.pointType === 1 ? row.username : row.memberName` 计算 `subjectName`，专家类型会取 `row.memberName` 而非 `row.username`。（`src/views/member/memberList/active/active.vue#L315`）
- **边界/异常**：`activeList` 初始默认值包含占位对象 `[{1: 12}]` → 在首次 `getPointList` 返回前表格会短暂存在一条空字段占位行，待接口返回后被真实列表替换。（`src/views/member/memberList/active/active.vue#L147-L149`, `src/views/member/memberList/active/active.vue#L276-L279`）
- **边界/异常**：`getPointList` 或 `pointExcelExport` 返回非 0 的 `errno` → 弹出 `this.$message.warning(res.errmsg)` 提示；导出接口无论成功或异常均在 `finally` 中关闭全屏 loading。（`src/views/member/memberList/active/active.vue#L228-L235`, `src/views/member/memberList/active/active.vue#L281-L283`）

## 八、待核实项与不确定性

- 无显式不确定项。
