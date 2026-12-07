# `/user/committeeUserList` — 会员管理 > 专委会关注

- **`pageId`**：`user__committeeUserList` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/member/committee/committeeUserList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1349-L1356`

## 一、页面概览

该页面为「会员管理 / 专委会关注」（`/user/committeeUserList`），左侧菜单显隐受后端 `res.path` 控制，路由守卫不按后端菜单 `res.path` 拦截 URL 直达且无超管级别拦截。页面按协会允许的会员类型渲染「个人」「单位」页签及末尾「关注记录」页签：关注会员页签先按会员类型拉取独立列配置（`GET /admin/listColumnConfig/getListColumns`，`listType=20`）再分页拉取专委会关注会员（`GET /admin/user/committeeMembers`），支持总会身份自定义列（`custom-table-column`）与通用字段渲染（`field-table-column`）；关注记录页签拉取关注/取关日志（`GET /admin/user/committeeFollowLogs`），两类页签点击会员名称均可打开只读会员抽屉（`member-drawer`）。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 专委会关注」（`/user/committeeUserList`），当后端返回的菜单路径包含 `/user/committeeUserList` 时在左侧导航栏显示，也可由上游专委会入口带 `?id=<branchId>` 跳转进入。
- **URL 参数**：`id`（可选，专委会 `branchId`；存在时作为默认选中的专委会 ID，否则默认选中 `branchListMixin` 中首个 `branchType === 2` 的专委会）。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/committeeUserList`） · 静态隐藏：`False`
- 静态路由未设置 `meta.hidden`，由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/user/committeeUserList` 动态控制左侧导航显隐。
- 无 `permission.js` 硬编码隐藏覆盖，未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 会员页签列表由 `$memberTypeOptions()` 按协会配置动态生成（个人=`'1'`、单位=`'2'`），末尾固定追加「关注记录」（`name='log'`）。
- 专委会下拉选择框仅在 `isHqIdentity && committeeList.length`（即 `Number(branchIdMixin || 0) === 0` 且存在 `branchType === 2` 的专委会）时渲染；分会身份仅只读展示本专委会名称 `committeeName || '—'`。
- 自定义列配置按钮 `custom-table-column` 仅在 `showColumnConfig`（`isHqIdentity && !isLogTab`，即总会身份且处于关注会员页签）时渲染。
- 关注会员表格中字段名属于 `linkProps`（`['memberName', 'username', 'companyName']`）的单元格渲染为可点击链接；关注记录页签中仅当 `scope.row.memberId && scope.row.memberName` 成立时可点击打开抽屉，孤儿记录仅渲染静态文本。
- 表格动态列按 `column.prop` 区分分支机构（`branchId`）、标签（`memberTags`）、会员类型（`memberType`/`showType`）、日期（`joinTime`/`payedTo`/`expireTime`）、职务（`jobId`）、纯文本（`adminName`/`offerInfo`）及自定义表单字段（`field-table-column`）。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 3 个后端接口均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（若 `columnCache[memberType]` 未命中时发起接口请求） → 筛选 `branchListMixin` 中 `branchType * 1 === 2` 的专委会列表，优先按 `$route.query.id` 设定 `branchId`（否则取首项），取 `$memberTypeOptions()[0]` 作为默认 `memberType` 与 `activeTab`，随后调用 `loadTableColumns()` 携带 `shId`、`listType=20`、`subType=memberType`、`subjectId=''` 请求 `getListColumns`。（覆盖 `callId`: user__committeeUserList__c001__getListColumns）；结果：过滤 `item.show` 为真的列写入 `columnCache[memberType]` 与 `tableColumn`，动态渲染表头与自定义字段列（`field-table-column`）。 （证据：`src/views/member/committee/committeeUserList.vue#L261-L274`, `src/views/member/committee/committeeUserList.vue#L300-L330`）
2. **[created]** 条件：仅在 `params.branchId`（即 `this.branchIdMixin || this.branchId`）存在时 → 在列配置加载完成后调用 `requestList()`，使用递增序号 `requestSeq` 防并发乱序，携带 `branchId`、`memberType`、`page`、`size`、`shId` 请求 `committeeMembers`。（覆盖 `callId`: user__committeeUserList__c002__committeeMembers）；结果：仅采纳最新序号响应，更新关注会员列表 `list`（`data.list`）与总数 `total`（`data.total`），并在 `finally` 中关闭 `tableLoading`。 （证据：`src/views/member/committee/committeeUserList.vue#L272-L274`, `src/views/member/committee/committeeUserList.vue#L339-L365`）

## 四、用户核心交互流

### 切换会员类型/关注记录页签与筛选分页（`switch_tabs_and_filter_members`）
- **触发入口**：`顶部页签（个人/单位/关注记录）、专委会下拉框、分页器` / `@tab-click="changeTab" / @change="_search" / @size-change="_search" / @current-change="requestList"`（`src/views/member/committee/committeeUserList.vue#L3-L8`, `src/views/member/committee/committeeUserList.vue#L18-L22`, `src/views/member/committee/committeeUserList.vue#L105-L109`）
- **前置条件**：查询关注会员要求 `branchIdMixin || branchId` 非空。
  1. 条件：切换至个人/单位页签（`tab.name !== 'log'`）且当前 `memberType` 未命中 `columnCache` 时 → 重置 `list = []` 与 `page = 1`，调用 `loadTableColumns()` 拉取对应会员类型的列配置；若已命中缓存则直接复用。（`callId`: user__committeeUserList__c001__getListColumns） → 结果：更新当前页签的动态表头与左固定名称列（`fixedNameProp`）。 （`src/views/member/committee/committeeUserList.vue#L283-L330`）
  2. 条件：在个人/单位页签下切换专委会、切换页签或翻页/改每页条数且 `branchId` 存在时 → 执行 `requestList()` 携带 `branchId`、`memberType`、`page`、`size`、`shId` 调用 `committeeMembers`。（`callId`: user__committeeUserList__c002__committeeMembers） → 结果：刷新当前专委会与会员类型下的关注会员列表与分页总数。 （`src/views/member/committee/committeeUserList.vue#L277-L294`, `src/views/member/committee/committeeUserList.vue#L339-L365`）

### 查看与筛选专委会关注/取关记录（`view_and_filter_follow_logs`）
- **触发入口**：`关注记录页签、专委会筛选下拉框、动作筛选下拉框、日志分页器` / `@tab-click="changeTab" / @change="searchLog" / @size-change="searchLog" / @current-change="requestLogs"`（`src/views/member/committee/committeeUserList.vue#L7`, `src/views/member/committee/committeeUserList.vue#L27-L38`, `src/views/member/committee/committeeUserList.vue#L143-L147`）
- **前置条件**：处于「关注记录」页签（`activeTab === 'log'`）；总会身份可按专委会与动作（`1=关注`、`2=取关`）筛选，分会身份不传 `branchId` 由后端限定本机构。
  1. 条件：切入关注记录页签、变更筛选条件（先重置 `logPage = 1`）或翻页时 → 执行 `requestLogs()`，递增 `logSeq` 防旧响应覆盖，携带 `shId`、`page`、`size` 及可选 `branchId`（仅总会）、`opType` 调用 `committeeFollowLogs`。（`callId`: user__committeeUserList__c003__committeeFollowLogs） → 结果：更新 `logList`（`data.list`）与 `logTotal`（`data.total`），展示时间、会员（含个人/单位标签）、动作、专委会与操作人。 （`src/views/member/committee/committeeUserList.vue#L284-L288`, `src/views/member/committee/committeeUserList.vue#L368-L399`）

### 总会身份自定义关注列表显示列（`customize_table_columns`）
- **触发入口**：`自定义列配置组件（custom-table-column）` / `@updateTableColumns="updateTableColumns"`（`src/views/member/committee/committeeUserList.vue#L44-L45`）
- **前置条件**：仅在 `showColumnConfig`（总会身份且不在关注记录页签）时渲染。
  1. 条件：用户在 `custom-table-column` 中保存列配置后 → 触发 `updateTableColumns(newTableColumns)` 深拷贝并过滤 `item.show` 为真的列，更新本地 `columnCache[this.memberType]` 与 `tableColumn`。 → 结果：表格即时按最新勾选与顺序重新渲染列，且不重复请求列配置接口。 （`src/views/member/committee/committeeUserList.vue#L44-L45`, `src/views/member/committee/committeeUserList.vue#L333-L337`）

### 点击会员名称打开只读会员详情抽屉（`open_readonly_member_drawer`）
- **触发入口**：`关注列表会员名称/姓名/单位名称 或 关注记录会员名称` / `@click="previewCard(scope.row)"`（`src/views/member/committee/committeeUserList.vue#L70-L72`, `src/views/member/committee/committeeUserList.vue#L124-L126`, `src/views/member/committee/committeeUserList.vue#L151`）
- **前置条件**：行数据 `row.memberId` 存在。
  1. 条件：仅在 `row.memberId` 存在时 → 执行 `previewCard(row)` 调用 `this.$refs.memberDrawer.openDrawer(row)` 打开只读模式（`readonly`）会员详情抽屉。 → 结果：右侧滑出只读会员详情抽屉展示该会员档案。 （`src/views/member/committee/committeeUserList.vue#L151`, `src/views/member/committee/committeeUserList.vue#L401-L404`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__committeeUserList__c001__getListColumns` | loadTableColumns | `GET /admin/listColumnConfig/getListColumns` | `28b6184f1251f94f894183338bd7037b376c5822241e4c4e5261ebd3b1454b87` | if (this.columnCache[memberType]) { if (this.memberType === memberType) this.tableColumn = this.columnCache[memberTy | `src/views/member/committee/committeeUserList.vue#L308-L313` |
| `user__committeeUserList__c002__committeeMembers` | requestList | `GET /admin/user/committeeMembers` | `700870904005dbe2f993cc1aa80ec9d3f3674c083f7c8caf792e08b2126c491c` | if (!params.branchId) return; | `src/views/member/committee/committeeUserList.vue#L353` |
| `user__committeeUserList__c003__committeeFollowLogs` | requestLogs | `GET /admin/user/committeeFollowLogs` | `c2caa794f4a96c7b7150bb5c89430ce5a7a0d7813c75b9ced1477a9dffc83088` | - | `src/views/member/committee/committeeUserList.vue#L388` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `user__committeeUserList__c002__committeeMembers` | `data.list` | `list` | 是 | - | `src/views/member/committee/committeeUserList.vue#L357` |
| `user__committeeUserList__c002__committeeMembers` | `data.total` | `total` | 是 | - | `src/views/member/committee/committeeUserList.vue#L358` |
| `user__committeeUserList__c003__committeeFollowLogs` | `data.list` | `list` | 是 | - | `src/views/member/committee/committeeUserList.vue#L392` |
| `user__committeeUserList__c003__committeeFollowLogs` | `data.total` | `total` | 是 | - | `src/views/member/committee/committeeUserList.vue#L393` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__table__CustomTableColumn`（`src/components/table/CustomTableColumn.vue`，确定性：`conditional`）
  - `comp__components__xhyTable__fieldTableColumn`（`src/components/xhyTable/fieldTableColumn.vue`，确定性：`conditional`）
  - `comp__components__xhyDrawer__memberDrawer`（`src/components/xhyDrawer/memberDrawer.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyDrawer__memberDrawer`：点击会员名称或关注记录中的会员名时调用 `memberDrawer.openDrawer(row)` 打开只读会员抽屉。（`src/views/member/committee/committeeUserList.vue#L151`, `src/views/member/committee/committeeUserList.vue#L401-L404`）
- **[shared_component_open]** `comp__components__table__CustomTableColumn`：总会身份可通过 `custom-table-column` 修改并保存专委会关注列表（`listType=20`）的显示列配置。（`src/views/member/committee/committeeUserList.vue#L44-L45`）
- **[shared_component_open]** `comp__components__xhyTable__fieldTableColumn`：通过 `field-table-column` 渲染除特殊字段外的协会自定义表单字段列。（`src/views/member/committee/committeeUserList.vue#L95`）

- **边界/异常**：协会未配置任何专委会（`committeeList` 为空且 `branchIdMixin` 为 0） → `requestList()` 因 `if (!params.branchId) return` 直接返回，不发起 `committeeMembers` 请求，列表为空且顶部专委会区域显示「—」。（`src/views/member/committee/committeeUserList.vue#L23`, `src/views/member/committee/committeeUserList.vue#L263-L268`, `src/views/member/committee/committeeUserList.vue#L347`）
- **边界/异常**：列配置接口 `getListColumns` 请求失败或返回非 0 状态码 → `loadTableColumns()` 捕获异常并将 `tableColumn` 降级为空数组（仅展示左固定「序号」与右固定「关注时间」），不阻塞后续会员列表加载。（`src/views/member/committee/committeeUserList.vue#L314-L325`）
- **边界/异常**：快速切换页签或筛选条件导致前序请求晚于最新请求返回 → `loadTableColumns` 校验 `this.memberType !== memberType`，`requestList` 与 `requestLogs` 分别校验 `seq !== this.requestSeq` / `seq !== this.logSeq`，自动丢弃过期响应防止数据错位。（`src/views/member/committee/committeeUserList.vue#L321`, `src/views/member/committee/committeeUserList.vue#L350-L364`, `src/views/member/committee/committeeUserList.vue#L378-L398`）
- **边界/异常**：关注记录中存在非会员或已物理删除会员的孤儿行（缺少 `memberId` 或 `memberName`） → 模板仅渲染静态文本（缺失名称时显示「—」），不绑定点击事件；且 `previewCard` 内亦校验 `!row.memberId` 直接返回。（`src/views/member/committee/committeeUserList.vue#L124-L128`, `src/views/member/committee/committeeUserList.vue#L401-L403`）

## 八、待核实项与不确定性

- 无显式不确定项。
