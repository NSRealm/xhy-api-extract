# `/user/classHourDetail` — 会员管理 > 学时详情

- **`pageId`**：`user__classHourDetail` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/member/memberList/classHour/classHourDetail.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1254-L1262`

## 一、页面概览

该页面为「会员管理 / 学时详情」子页（`/user/classHourDetail`，同时支持通过 `embedded` prop 嵌入学员详情页复用），静态配置 `meta.hidden: true` 不在左侧导航展示，路由守卫仅校验登录态且不按后端菜单 `res.path` 拦截 URL 直达。首屏读取 `memberId`、`userId`、`subjectName`、`year`（未传默认当年）并通过共享表格 `xhy-table`（`comp__components__xhyTable__xhyTable`）分页加载学时流水（`GET /admin/classHour/detail`）。支持按年度与关键词检索、新增学时（`POST /admin/classHour/add`）、编辑学时事项/类型/年度（`POST /admin/classHour/update`，已被证书占用的记录锁定类型与年度）及单条/批量删除未被证书占用的学时（`POST /admin/classHour/delete`），独立路由模式下点击「返回」退回上一页。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 学时详情」（`/user/classHourDetail`），通常由上游会员列表/学时统计页携带查询参数跳转进入，也可作为子组件以 `embedded=true` 嵌入学员详情页。
- **URL 参数**：`memberId`：独立路由模式下读取并透传给明细查询与新增学时接口（`embedded=true` 时置空，改按用户维度查全量学时）。；`userId`：目标用户 ID（`embedded=true` 时改取 prop `studentUserId`）。；`subjectName`：主体名称，独立路由模式下展示于顶部左侧（`embedded=true` 时取 prop `studentName`）。；`year`：初始查询年度，未传时默认初始化为当前自然年（`String(new Date().getFullYear())`）。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/classHourDetail`） · 静态隐藏：`True`
- 路由静态声明 `meta.hidden: true`，不直接作为左侧菜单常驻项展示。
- 动态菜单处理 `getAddRoute` 依据后端返回的 `res.path` 维护菜单可见性；本路由无 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，访问前必须处于已登录态，未登录将重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接通过 URL 访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部主体名称与「返回」按钮仅在 `v-if="!embedded"`（独立页面模式）时渲染；学时汇总仅在 `v-if="!branchIdMixin"`（总会视角）时渲染，且在 `embedded` 模式下根据是否选择年度切换标签为「所选年度学时」或「全部学时」。
- 表格「学时类型」列按 `scope.row.classHourType === 2` 区分主题色「继续教育」与灰色「常规培训」；「年度归属」为空时显示「—」。
- 「占用状态」列依据 `isOccupied(scope.row)`（`!XhyUtils.isIdEmpty(row?.memberCertId)`）渲染「已用于证书」或「可用」；行操作列「删除」按钮在 `:disabled="isOccupied(scope.row)"` 时禁用。
- 「学时编辑」弹窗中，当 `editForm.occupied` 为真时禁用「学时类型」下拉与「学时年度」选择器（`:disabled="editForm.occupied"`），并展示红色提示「该学时已用于证书，学时类型与学时年度不可修改」。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 4 个后端接口均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 根据 `embedded` 模式从 `$route.query` 或组件 `props` 初始化 `user` 信息与查询年份 `year`（默认当年），随后调用 `getDetailList()` 携带 `shId`、`page`、`limit`、`keyword` 及非空的 `year`/`memberId`/`userId` 请求 `getMemberClassHourDetail`。（覆盖 `callId`: user__classHourDetail__c001__getMemberClassHourDetail）；结果：成功时将 `data.list`、`data.count`、`data.classHourSum` 写入表格与汇总区；非 0 时警告提示 `res.errmsg`。 （证据：`src/views/member/memberList/classHour/classHourDetail.vue#L227-L236`, `src/views/member/memberList/classHour/classHourDetail.vue#L264-L287`）

## 四、用户核心交互流

### 按年度与关键词筛选及分页查看学时流水（`filter_and_paginate_class_hour`）
- **触发入口**：`年度选择器（不选=全部年度）/ 关键词输入框 / 分页器` / `@change="searchByYear" / @input="searchByKey" / @current-change="handleCurrentChange" / @size-change="handleSizeChange"`（`src/views/member/memberList/classHour/classHourDetail.vue#L13-L24`, `src/views/member/memberList/classHour/classHourDetail.vue#L76-L79`）
- **前置条件**：清空年度选择器后不传 `year` 参数，可查看包含未设年度历史记录在内的全部年度学时。
  1. 条件：切换年度、输入搜索词、变更页大小或翻页时 → 筛选与改页大小先重置 `page = 1`，随后调用 `getDetailList()` 发起 `getMemberClassHourDetail` 请求。（`callId`: user__classHourDetail__c001__getMemberClassHourDetail） → 结果：更新明细列表、总数与学时汇总；若指定年度下无记录，空态文案提示「当前年度无学时，可清空学时年度查看全部（历史学时未设年度）」。 （`src/views/member/memberList/classHour/classHourDetail.vue#L239-L244`, `src/views/member/memberList/classHour/classHourDetail.vue#L264-L298`, `src/views/member/memberList/classHour/classHourDetail.vue#L435-L445`）

### 新增学时记录（`add_class_hour_record`）
- **触发入口**：`顶部「添加」 / 弹窗「确 定」` / `@click="addRecord" / @input="editClassHoursInput" / @click="submit"`（`src/views/member/memberList/classHour/classHourDetail.vue#L25`, `src/views/member/memberList/classHour/classHourDetail.vue#L81-L118`）
- **前置条件**：学时数值实时限制为非负且最多两位小数（`/^\d*(\.\d{0,2})?$/`）。；提交时要求 `eventTime` 非空、`classHours > 0`、`content` 非空。
  1. 条件：点击「添加」按钮时 → 执行 `addRecord()` 打开「学时添加」弹窗，默认 `eventTime` 为当前时间、`classHourType = 1`（常规培训）、`classHourYear = ''`（通用学时）。 → 结果：弹窗打开供录入时间、学时、学时事项、学时类型与可选年度。 （`src/views/member/memberList/classHour/classHourDetail.vue#L300-L307`）
  2. 条件：点击「确 定」且通过时间、正数学时与事项非空校验时 → 执行 `submit()` 调用 `addClassHour` 提交学时记录（选择年度时转数值传 `classHourYear`，独立模式附带有效 `memberId`）。（`callId`: user__classHourDetail__c002__addClassHour） → 结果：成功时向上触发 `class-hour-change` 事件（传入增量 `params.classHours`）、清空重置并关闭弹窗、提示「添加成功」并刷新列表；非 0 警告提示 `res.errmsg`。 （`src/views/member/memberList/classHour/classHourDetail.vue#L309-L335`, `src/views/member/memberList/classHour/classHourDetail.vue#L452-L471`）
  3. 条件：仅在 `addClassHour` 返回 `res.errno === 0` 时 → 调用 `getDetailList()` 重新拉取学时流水与总学时。（`callId`: user__classHourDetail__c001__getMemberClassHourDetail） → 结果：新增学时记录展示在列表中。 （`src/views/member/memberList/classHour/classHourDetail.vue#L326-L330`）

### 编辑学时记录（事项/类型/年度）（`edit_class_hour_record`）
- **触发入口**：`行操作列「编辑」 / 编辑弹窗「确 定」` / `@click="openEdit(scope.row)" / @click="submitEdit"`（`src/views/member/memberList/classHour/classHourDetail.vue#L69`, `src/views/member/memberList/classHour/classHourDetail.vue#L120-L148`）
- **前置条件**：`editForm.content` 去首尾空格后不可为空。；已被证书占用的记录（`editForm.occupied === true`）仅允许修改学时事项，学时类型与年度禁用不可变更。
  1. 条件：点击行内「编辑」按钮时 → 执行 `openEdit(row)` 回填 `editForm`（将 `classHourYear` 转为字符串避免年份选择器回显异常，标记 `occupied: this.isOccupied(row)`）并打开「学时编辑」弹窗。 → 结果：弹出学时编辑框并按占用状态控制类型与年度的编辑锁。 （`src/views/member/memberList/classHour/classHourDetail.vue#L337-L347`）
  2. 条件：点击「确 定」且 `editForm.content.trim()` 非空时 → 执行 `submitEdit()` 调用 `updateClassHour({ id, content, classHourType, classHourYear })` 保存修改。（`callId`: user__classHourDetail__c003__updateClassHour） → 结果：成功时关闭弹窗、提示「编辑成功」并刷新明细列表；失败时警告提示 `res.errmsg`。 （`src/views/member/memberList/classHour/classHourDetail.vue#L349-L369`）
  3. 条件：仅在 `updateClassHour` 返回 `res.errno === 0` 时 → 调用 `getDetailList()` 刷新表格数据。（`callId`: user__classHourDetail__c001__getMemberClassHourDetail） → 结果：修改后的学时事项、类型或年度同步更新显示。 （`src/views/member/memberList/classHour/classHourDetail.vue#L362-L365`）

### 单条删除未被证书占用的学时记录（`delete_single_class_hour`）
- **触发入口**：`行操作列「删除」` / `@click="deleteItem(scope.row)"`（`src/views/member/memberList/classHour/classHourDetail.vue#L70`）
- **前置条件**：`!isOccupied(scope.row)`（未被证书申请占用，否则按钮禁用且方法入口拦截提示）。；需通过 `$confirm('您确认要删除吗？请谨慎操作！')` 二次确认。
  1. 条件：未被占用且用户确认删除时 → 将 `[{ id: row.id }]` 序列化为 JSON 字符串调用 `deleteClassHour`。（`callId`: user__classHourDetail__c004__deleteClassHour） → 结果：展示结果消息；成功时经 `delUpdatePage` 校正页码、向上触发 `class-hour-change`（负增量）并刷新列表。 （`src/views/member/memberList/classHour/classHourDetail.vue#L371-L385`）
  2. 条件：仅在 `deleteClassHour` 返回 `res.errno === 0` 时 → 调用 `getDetailList()` 重新查询列表与学时总和。（`callId`: user__classHourDetail__c001__getMemberClassHourDetail） → 结果：该条记录从表格移除，总学时扣减更新。 （`src/views/member/memberList/classHour/classHourDetail.vue#L380-L384`）

### 批量删除勾选的未占用学时记录（`batch_delete_class_hours`）
- **触发入口**：`表格批量操作栏「删除」` / `@selection-change="handleSelectionChange" / @click="deleteSelected"`（`src/views/member/memberList/classHour/classHourDetail.vue#L31-L37`）
- **前置条件**：至少勾选一条记录（`multipleSelection.length > 0`），且所选记录中不得包含任何已被证书占用的记录（`occupiedCount === 0`）。；需通过 `$confirm` 警告确认弹窗。
  1. 条件：所选记录均未被占用且用户在确认弹窗中点击「确定」时 → 提取 `{ id }` 数组 JSON 序列化后调用 `deleteClassHour` 执行批量删除。（`callId`: user__classHourDetail__c005__deleteClassHour） → 结果：成功时校正页码、向上触发 `class-hour-change` 扣减总学时、清空勾选、提示「删除成功」并刷新列表；失败警告 `res.errmsg`。 （`src/views/member/memberList/classHour/classHourDetail.vue#L387-L433`）
  2. 条件：仅在批量 `deleteClassHour` 返回 `res.errno === 0` 时 → 调用 `getDetailList()` 重新拉取学时流水。（`callId`: user__classHourDetail__c001__getMemberClassHourDetail） → 结果：表格与学时汇总同步刷新。 （`src/views/member/memberList/classHour/classHourDetail.vue#L406-L411`）

### 关闭标签并返回上一页（`return_previous_page`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/member/memberList/classHour/classHourDetail.vue#L26`）
- **前置条件**：`!embedded`（非嵌入模式）时「返回」按钮可见。
  1. 条件：点击顶部「返回」按钮时 → 调用 `this.$closeTagView()` 关闭标签页并执行 `this.$router.go(-1)` 返回上一页。 → 结果：退回进入学时详情页前的页面。 （`src/views/member/memberList/classHour/classHourDetail.vue#L447-L450`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__classHourDetail__c001__getMemberClassHourDetail` | getDetailList | `GET /admin/classHour/detail` | `30df7da7d2228a342e2dce45c484c4b348372e85fd10d53af5cd537ce16f3fcd` | - | `src/views/member/memberList/classHour/classHourDetail.vue#L277` |
| `user__classHourDetail__c002__addClassHour` | 确 定 | `POST /admin/classHour/add` | `3f3f791c26963f9c7df99b447f8721f2073a0f10f6b83c2f62920deb5852fe20` | if (!params.classHours \|\| params.classHours <= 0) return this.$message.warning('请填写有效学时！') ; if (!params.content) return this.$message.warning('请填写学时事项！') | `src/views/member/memberList/classHour/classHourDetail.vue#L325` |
| `user__classHourDetail__c003__updateClassHour` | 确 定 | `POST /admin/classHour/update` | `f5af9392dd20f4968f8c9d1de8ae2e34cdbddf7510571c63b4fc4fae807ae38c` | if (!form.content \|\| form.content.trim() === '') { return this.$message.warning('学时事项不能为空！') } | `src/views/member/memberList/classHour/classHourDetail.vue#L361` |
| `user__classHourDetail__c004__deleteClassHour` | 删除 | `POST /admin/classHour/delete` | `9bc6a0e447ca6fc95f0d84dd521bde212688de0c391ae30cb2915d6797985d40` | if (this.isOccupied(row)) { return this.$message.warning('该学时已被证书申请占用，无法删除') } | `src/views/member/memberList/classHour/classHourDetail.vue#L378` |
| `user__classHourDetail__c005__deleteClassHour` | 删除 | `POST /admin/classHour/delete` | `9bc6a0e447ca6fc95f0d84dd521bde212688de0c391ae30cb2915d6797985d40` | - | `src/views/member/memberList/classHour/classHourDetail.vue#L405` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `user__classHourDetail__c001__getMemberClassHourDetail` | `data.list` | `list` | 是 | - | `src/views/member/memberList/classHour/classHourDetail.vue#L280` |
| `user__classHourDetail__c001__getMemberClassHourDetail` | `data.count` | `count` | 是 | - | `src/views/member/memberList/classHour/classHourDetail.vue#L281` |
| `user__classHourDetail__c001__getMemberClassHourDetail` | `data.classHourSum` | `classHourSum` | 是 | - | `src/views/member/memberList/classHour/classHourDetail.vue#L282` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/member/memberList/classHour/classHourDetail.vue#L449`）

## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/classHour/add`：为用户/会员新增一条学时记录并向父组件派发 `class-hour-change` 事件。（`src/views/member/memberList/classHour/classHourDetail.vue#L325-L328`）
- **[api_mutation]** `POST /admin/classHour/update`：修改单条学时记录的事项、类型与年度归属。（`src/views/member/memberList/classHour/classHourDetail.vue#L361`）
- **[api_mutation]** `POST /admin/classHour/delete`：单条或批量删除未被证书占用的学时记录并向父组件派发负向 `class-hour-change` 事件。（`src/views/member/memberList/classHour/classHourDetail.vue#L378-L382`, `src/views/member/memberList/classHour/classHourDetail.vue#L405-L408`）
- **[route_navigation]** `router.go(-1)`：独立页面模式下点击「返回」关闭当前 TagView 并后退上一页。（`src/views/member/memberList/classHour/classHourDetail.vue#L447-L450`）

- **边界/异常**：批量删除时未勾选任何记录，或勾选中包含已被证书申请占用的学时 → 未勾选提示「请选择要删除的记录」；包含已占用记录时由 `buildDeleteConfirmMessage` 分别提示全部占用或部分占用条数并要求取消勾选后重试，阻断删除。（`src/views/member/memberList/classHour/classHourDetail.vue#L388-L395`, `src/views/member/memberList/classHour/classHourDetail.vue#L419-L429`）
- **边界/异常**：单条删除已被证书占用的学时（`isOccupied(row)` 为真） → 按钮处于禁用状态，且方法内部再次守卫并提示「该学时已被证书申请占用，无法删除」。（`src/views/member/memberList/classHour/classHourDetail.vue#L70`, `src/views/member/memberList/classHour/classHourDetail.vue#L372-L374`）
- **边界/异常**：新增或编辑学时表单缺少必填项或输入非正数 → 新增时依次校验 `eventTime`、`classHours > 0`、`content`；编辑时校验 `content.trim()` 非空，不通过则弹出警告阻断提交。（`src/views/member/memberList/classHour/classHourDetail.vue#L321-L323`, `src/views/member/memberList/classHour/classHourDetail.vue#L351-L353`）
- **边界/异常**：当前选择年度下无学时数据（但历史存在未设置年度的学时） → `emptyText` 计算属性在 `this.year` 非空时引导用户清空年度查看全部。（`src/views/member/memberList/classHour/classHourDetail.vue#L240-L244`）

## 八、待核实项与不确定性

- 无显式不确定项。
