# `/user/activeDetail` — 会员管理 > 积分详情

- **`pageId`**：`user__activeDetail` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/member/memberList/active/activeDetail.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1245-L1253`

## 一、页面概览

该页面为「会员管理 / 积分详情」子页（`/user/activeDetail`），静态配置 `meta.hidden: true` 不在左侧导航展示，路由守卫仅要求登录态且不按后端菜单 `res.path` 拦截 URL 直达。页面通过共享表格组件 `xhy-table`（`comp__components__xhyTable__xhyTable`）分页展示指定会员/用户的积分明细，首屏并行加载积分明细列表（`GET /admin/point/searchPoint`）与加分规则下拉列表（`GET /admin/point/ruleList`）。支持按年份/关键词检索、新增积分（含实时调用 `POST /admin/point/calPoint` 试算预计加分）、行内双击编辑积分事项（`POST /admin/point/updatePointContent`）、修改积分有效期（`POST /admin/point/updatePointExpire`）及单条/批量删除积分（`POST /admin/point/deletePoint`），点击「返回」退回上一页。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 积分详情」（`/user/activeDetail`），通常由上游会员活跃度/积分列表页携带会员与年份等查询参数跳转进入。
- **URL 参数**：`memberId`：目标会员 ID，用于查询积分明细及新增积分提交。；`userId`：目标用户 ID，用于查询积分明细、新增积分及删除积分时补全行数据。；`subjectName`：主体名称，直接展示在顶部栏左侧。；`year`：初始查询年份，绑定至顶部年份选择器并透传给明细查询接口。；`type`：积分类型（读取后经 `* 1` 转为数值，未传或为 falsy 时查询明细默认传 `2`），决定拉取规则与提交积分的 `pointType`。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/activeDetail`） · 静态隐藏：`True`
- 路由静态声明 `meta.hidden: true`，不直接作为左侧菜单常驻项展示。
- 动态菜单处理 `getAddRoute` 依据后端返回的 `res.path` 控制菜单可见性；本路由无 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，访问前必须处于已登录态，未登录将重定向至 `/login`。
- 未配置 `meta.adminPerm` 级别拦截及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接通过 URL 访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部总积分展示区 `积分：{{ pointSum }}` 仅在 `v-if="!branchIdMixin"`（当前为总会视角、无分会 ID）时渲染。
- 表格「状态」列按 `expireTime` 动态渲染：`!scope.row.expireTime` 显示「永久有效」；`hasExpireMixin(scope.row.expireTime)` 为真显示「已过期」；其余显示「有效」。
- 表格「积分事项」列按 `v-if="scope.row.isEditing"` 在多行编辑输入框与只读文本（带编辑图标）间切换。
- 「积分添加」弹窗中，「积分值」表单项仅在 `v-if="ruleObj.scoreRuleType === 2"`（自定义分值规则）时渲染；底部「确 定」按钮在 `:disabled="expectedPoint === 0"` 时禁用。
- 「修改积分有效期」弹窗底部「确 定」按钮绑定防重点击指令 `v-prevent-re-click`；批量操作槽中「修改有效期」按钮在模板中被注释屏蔽，仅保留「删除」。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：7 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 9 处前端调用点全部命中后端契约（对应 7 条去重后端路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 从 `$route.query` 读取 `memberId`、`userId`、`subjectName`、`year` 与 `type`（转为数字），调用 `getActiveDetailList()` 请求 `getSelfMemberPointList` 分页拉取积分明细。（覆盖 `callId`: user__activeDetail__c001__getSelfMemberPointList）；结果：返回 `res.errno === 0` 时，将 `data.list` 映射补充 `isEditing: false` 与 `editContent` 后渲染至 `xhy-table`，同步更新总条数 `count` 与总积分 `pointSum`；非 0 时弹窗警告 `res.errmsg`。 （证据：`src/views/member/memberList/active/activeDetail.vue#L219-L227`, `src/views/member/memberList/active/activeDetail.vue#L247-L272`）
2. **[created]** 条件：无条件 → 紧接明细查询后调用 `getRuleList()`，携带 `shId`、`page: 1`、`size: 0`、`pointType: this.type` 调用 `pointRuleList` 拉取可选加分规则全量列表。（覆盖 `callId`: user__activeDetail__c007__pointRuleList）；结果：成功时将 `data.list` 写入 `ruleList` 供添加积分弹窗下拉选择；失败时提示 `res.errmsg`。 （证据：`src/views/member/memberList/active/activeDetail.vue#L226`, `src/views/member/memberList/active/activeDetail.vue#L443-L455`）

## 四、用户核心交互流

### 按年份/关键词筛选与分页浏览积分明细（`filter_search_and_paginate`）
- **触发入口**：`选择查询年份 / 请输入内容 / 底部分页器` / `@change="searchByYear" / @input="searchByKey" / @current-change="handleCurrentChange" / @size-change="handleSizeChange"`（`src/views/member/memberList/active/activeDetail.vue#L13-L22`, `src/views/member/memberList/active/activeDetail.vue#L88-L90`）
- **前置条件**：页面已完成路由查询参数初始化。
  1. 条件：切换年份、输入关键词、调整每页条数或翻页时 → 筛选或变更页大小时先将 `page` 重置为 1，再调用 `getActiveDetailList()` 发起 `getSelfMemberPointList` 请求。（`callId`: user__activeDetail__c001__getSelfMemberPointList） → 结果：表格与顶部总积分、分页总数刷新为筛选后的最新结果。 （`src/views/member/memberList/active/activeDetail.vue#L247-L281`, `src/views/member/memberList/active/activeDetail.vue#L427-L436`）

### 添加积分并实时试算预计加分（`add_point_and_calculate_expected`）
- **触发入口**：`添加 / 选择加分规则 / 积分值输入 / 积分事项输入 / 确 定` / `@click="addActive" / @change="handleChangeRule" / @input="editInput($event,'point')" / @input="getCalPoint" / @click="submit()"`（`src/views/member/memberList/active/activeDetail.vue#L23`, `src/views/member/memberList/active/activeDetail.vue#L102-L126`）
- **前置条件**：「确 定」按钮在 `expectedPoint === 0` 时被禁用，须先完成规则选择及必要字段录入使后端试算返回非 0 预计分值。；提交时要求 `eventTime`、`ruleId`、`content` 均非空，且当 `ruleObj.scoreRuleType === 2` 时 `point` 非 0。
  1. 条件：点击顶部「添加」按钮时 → 执行 `addActive()` 打开「积分添加」弹窗（`activeVis = true`），初始化 `eventTime` 为当前时间、`content` 为空、`point = 0`、`ruleId = undefined`。 → 结果：弹窗展示，等待填写时间、选择规则与积分事项。 （`src/views/member/memberList/active/activeDetail.vue#L92-L128`, `src/views/member/memberList/active/activeDetail.vue#L283-L289`）
  2. 条件：选择加分规则（`handleChangeRule`）、录入自定义分值（`editInput` 限制两位小数）或输入积分事项（`getCalPoint`）且满足 `this.ruleId` 非空、`!(scoreRuleType === 2 && !point)`、`!(scoreRuleType === 99 && !content)` 时 → 经防抖函数 `getCalPoint` 调用 `calPoint`，传入 `ruleId`、`memberId`、`userId`、`eventTime` 及可选的 `inputScore`、`ruleDesc` 试算预计加分。（`callId`: user__activeDetail__c008__calPoint） → 结果：更新 `expectedPoint = res?.data || 0`（解锁或禁用「确 定」按钮）；若 `res.errno !== 0` 提示警告信息。 （`src/views/member/memberList/active/activeDetail.vue#L457-L500`）
  3. 条件：点击「确 定」且通过时间、规则、分值（`scoreRuleType === 2`）与积分事项非空校验时 → 执行 `submit()`，依据 `this.id` 是否存在动态选择 `updatePointContent` 或 `addPoint`（新增流程 `this.id` 为空，走 `addPoint`）提交积分记录。（`callId`: user__activeDetail__c002__addPoint） → 结果：成功后提示「添加成功」、清空表单关闭弹窗并调用 `getActiveDetailList()` 刷新明细；失败提示 `res.errmsg`。 （`src/views/member/memberList/active/activeDetail.vue#L291-L321`）
  4. 条件：仅在提交返回 `res.errno === 0` 时 → 调用 `getActiveDetailList()` 刷新积分明细列表与总积分。（`callId`: user__activeDetail__c001__getSelfMemberPointList） → 结果：新增记录立即可见且总积分更新。 （`src/views/member/memberList/active/activeDetail.vue#L312-L316`）

### 行内编辑积分事项并保存（`inline_edit_point_content`）
- **触发入口**：`{{ scope.row.content }}（点击文本进入编辑）/ 失焦或回车保存` / `@click="startEdit(scope.row)" / @blur="saveEdit(scope.row)" / @keyup.enter.native="saveEdit(scope.row)" / @keyup.esc.native="cancelEdit(scope.row)"`（`src/views/member/memberList/active/activeDetail.vue#L59-L75`）
- **前置条件**：编辑内容去首尾空格后不可为空，且须与原 `row.content` 不同才会发起更新请求。
  1. 条件：点击行内积分事项文本区域时 → 执行 `startEdit(row)` 关闭其余行的编辑态，置当前行 `isEditing = true` 并聚焦输入框。 → 结果：当前行切换为可编辑多行文本框（按 Esc 调用 `cancelEdit` 恢复原值并退出编辑）。 （`src/views/member/memberList/active/activeDetail.vue#L514-L535`, `src/views/member/memberList/active/activeDetail.vue#L573-L576`）
  2. 条件：输入框失焦或按下 Enter，且 `row.editContent` 非空白且与原 `row.content` 不同时 → 执行 `saveEdit(row)` 调用 `updatePointContent({ id: row.id, content: row.editContent.trim() })` 更新积分事项。（`callId`: user__activeDetail__c009__updatePointContent, user__activeDetail__c003__updatePointContent） → 结果：成功时更新行文本、退出编辑态、提示「编辑成功」并刷新明细列表；接口失败或异常时恢复 `row.editContent` 原值并提示错误。 （`src/views/member/memberList/active/activeDetail.vue#L538-L570`）
  3. 条件：仅在 `updatePointContent` 返回 `res.errno === 0` 时 → 调用 `getActiveDetailList()` 重新拉取积分明细与积分总和。（`callId`: user__activeDetail__c001__getSelfMemberPointList） → 结果：页面列表数据与后端保持同步。 （`src/views/member/memberList/active/activeDetail.vue#L556-L561`）

### 修改单条积分记录有效期（`update_point_expire_time`）
- **触发入口**：`修改有效期 / 弹窗「确 定」` / `@click="openPointExpireDialog([scope.row.id], scope.row.expireTime)" / @click="submitPointExpire"`（`src/views/member/memberList/active/activeDetail.vue#L81`, `src/views/member/memberList/active/activeDetail.vue#L130-L148`）
- **前置条件**：目标记录具备有效非空 `id`（经 `XhyUtils.isIdEmpty` 过滤），且提交时 `pointExpireIds.length > 0`。
  1. 条件：点击行操作列「修改有效期」且过滤后 `validIds.length > 0` 时 → 执行 `openPointExpireDialog` 回填 `pointExpireIds` 与单条记录原有 `expireTime`，打开「修改积分有效期」弹窗。 → 结果：用户可选择新截止日期时间或清空日期（清空表示永久有效）。 （`src/views/member/memberList/active/activeDetail.vue#L376-L383`）
  2. 条件：点击弹窗「确 定」且 `pointExpireIds.length > 0` 时 → 执行 `submitPointExpire()` 调用 `updatePointExpire({ shId, ids: pointExpireIds, expireTime: pointExpireTime || null })`。（`callId`: user__activeDetail__c006__updatePointExpire） → 结果：成功后提示 `res.errmsg`、关闭弹窗、清空表格勾选态并刷新列表；非 0 警告，捕获异常时提示「修改有效期失败，请重试」。 （`src/views/member/memberList/active/activeDetail.vue#L395-L425`）
  3. 条件：仅在 `updatePointExpire` 返回 `res.errno === 0` 时 → 清空 `multipleSelection` 与 `Table` 勾选状态，调用 `getActiveDetailList()` 刷新明细。（`callId`: user__activeDetail__c001__getSelfMemberPointList） → 结果：表格中「有效期至」与「状态」列刷新为最新有效期状态。 （`src/views/member/memberList/active/activeDetail.vue#L409-L412`）

### 单条删除积分记录（`delete_single_point`）
- **触发入口**：`行操作列「删除」` / `@click="deleteItem(scope.row)"`（`src/views/member/memberList/active/activeDetail.vue#L82`）
- **前置条件**：需通过 `$confirm('您确认要删除吗？请谨慎操作！')` 二次确认。
  1. 条件：用户在确认弹窗中点击确定时 → 将当前行包装为数组并设置 `item.type = this.type ? 1 : 2` 与 `item.userId = this.user.userId`，序列化为 JSON 字符串调用 `deletePoint`。（`callId`: user__activeDetail__c004__deletePoint） → 结果：根据 `res.errno === 0` 展示成功或警告消息；成功时调用 `delUpdatePage` 修正末页页码并刷新列表。 （`src/views/member/memberList/active/activeDetail.vue#L324-L337`）
  2. 条件：仅在 `deletePoint` 返回 `res.errno === 0` 时 → 调整 `page` 后调用 `getActiveDetailList()` 重新查询明细。（`callId`: user__activeDetail__c001__getSelfMemberPointList） → 结果：已删记录从表格移除，总条数与总积分同步更新。 （`src/views/member/memberList/active/activeDetail.vue#L333-L336`）

### 勾选批量删除积分记录（`batch_delete_points`）
- **触发入口**：`表格批量操作栏「删除」` / `@selection-change="handleSelectionChange" / @click="deleteActive"`（`src/views/member/memberList/active/activeDetail.vue#L28-L35`）
- **前置条件**：在 `xhy-table` 中勾选待删积分行（通过 `multipleSelection` 收集），并确认 `$confirm('您确认要删除选中的所有记录吗？请谨慎操作！')` 弹窗。
  1. 条件：用户在确认弹窗中点击「确定」时 → 遍历 `multipleSelection` 补齐 `type` 与 `userId` 并 JSON 序列化，调用 `deletePoint` 执行批量删除。（`callId`: user__activeDetail__c005__deletePoint） → 结果：成功时提示「删除成功」、修正页码、清空 `multipleSelection` 并重新拉取列表；失败提示 `res.errmsg`。 （`src/views/member/memberList/active/activeDetail.vue#L340-L370`）
  2. 条件：仅在批量 `deletePoint` 返回 `res.errno === 0` 时 → 经 `delUpdatePage` 重算页码并调用 `getActiveDetailList()` 刷新明细。（`callId`: user__activeDetail__c001__getSelfMemberPointList） → 结果：表格刷新，已删除的多条记录不再显示。 （`src/views/member/memberList/active/activeDetail.vue#L354-L359`）

### 关闭当前标签并返回上一页（`return_previous_page`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/member/memberList/active/activeDetail.vue#L24`）
  1. 条件：点击顶部「返回」按钮时 → 调用 `this.$closeTagView()` 关闭当前顶部标签页，并执行 `this.$router.go(-1)` 退回历史上一页。 → 结果：返回进入积分详情页前的来源页面。 （`src/views/member/memberList/active/activeDetail.vue#L438-L441`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__activeDetail__c001__getSelfMemberPointList` | getActiveDetailList | `GET /admin/point/searchPoint` | `fb79f3244db51c3827b27016f0cb78fbeef6c2580d5b7d3af04b0d2eac34ef82` | - | `src/views/member/memberList/active/activeDetail.vue#L258` |
| `user__activeDetail__c002__addPoint` | 确 定 | `POST /admin/point/addPoint` | `8ea425bb6337ff3e6e26137cbecbc17700c584eb2678f989a5f4d883c84129fe` | else of if (this.id) ; if (!params.point && this.ruleObj.scoreRuleType === 2) return this.$message.warning('请填写积分值'); ; if (!params.content) return this.$message.warning('请填写积分事项！'); | `src/views/member/memberList/active/activeDetail.vue#L311` |
| `user__activeDetail__c003__updatePointContent` | 确 定 | `POST /admin/point/updatePointContent` | `7d545c010e0542adf33833fa88b37565c63a12c37bedac749dd5a3b5c08a9f73` | if (this.id) ; if (!params.point && this.ruleObj.scoreRuleType === 2) return this.$message.warning('请填写积分值'); ; if (!params.content) return this.$message.warning('请填写积分事项！'); | `src/views/member/memberList/active/activeDetail.vue#L311` |
| `user__activeDetail__c004__deletePoint` | 删除 | `POST /admin/point/deletePoint` | `8e84306bb107d990319111aa5ada928eb82fdfb2f6ee01dce0e7664a219b5d4d` | - | `src/views/member/memberList/active/activeDetail.vue#L331` |
| `user__activeDetail__c005__deletePoint` | 删除 | `POST /admin/point/deletePoint` | `8e84306bb107d990319111aa5ada928eb82fdfb2f6ee01dce0e7664a219b5d4d` | - | `src/views/member/memberList/active/activeDetail.vue#L353` |
| `user__activeDetail__c006__updatePointExpire` | 确 定 | `POST /admin/point/updatePointExpire` | `e22436c1dc866125be7e31978c89eb3a533103cf5a404c71c7ca6d857a271ac7` | if (!this.pointExpireIds.length) return this.$message.warning('请选择至少1条记录！'); | `src/views/member/memberList/active/activeDetail.vue#L405` |
| `user__activeDetail__c007__pointRuleList` | getRuleList | `GET /admin/point/ruleList` | `36c190292db3f772f3588ce4a05f74374815b86e6ba37b191282a40b6cdf7263` | - | `src/views/member/memberList/active/activeDetail.vue#L450` |
| `user__activeDetail__c008__calPoint` | <top_level> | `POST /admin/point/calPoint` | `8a3f1d15328db4025b513159b3815a11c2b462ce4e1694512483c4247fab43c2` | - | `src/views/member/memberList/active/activeDetail.vue#L473` |
| `user__activeDetail__c009__updatePointContent` | saveEdit | `POST /admin/point/updatePointContent` | `7d545c010e0542adf33833fa88b37565c63a12c37bedac749dd5a3b5c08a9f73` | if (!row.editContent \|\| row.editContent.trim() === '') { this.$message.warning('积分事项不能为空！'); return; ; if (row.editContent === row.content) { row.isEditing = false; return; } | `src/views/member/memberList/active/activeDetail.vue#L555` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `user__activeDetail__c001__getSelfMemberPointList` | `data.list` | `list` | 是 | - | `src/views/member/memberList/active/activeDetail.vue#L261` |
| `user__activeDetail__c001__getSelfMemberPointList` | `data.count` | `count` | 是 | - | `src/views/member/memberList/active/activeDetail.vue#L266` |
| `user__activeDetail__c001__getSelfMemberPointList` | `data.pointSum` | `pointSum` | 是 | - | `src/views/member/memberList/active/activeDetail.vue#L267` |
| `user__activeDetail__c007__pointRuleList` | `data.list` | `list` | 是 | - | `src/views/member/memberList/active/activeDetail.vue#L453` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/member/memberList/active/activeDetail.vue#L440`）

## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/point/deletePoint`：单条或批量删除会员积分明细记录并重算积分汇总。（`src/views/member/memberList/active/activeDetail.vue#L331`, `src/views/member/memberList/active/activeDetail.vue#L353`）
- **[api_mutation]** `POST /admin/point/updatePointExpire`：更新指定积分记录的有效期截止时间或设为永久有效（`expireTime: null`）。（`src/views/member/memberList/active/activeDetail.vue#L405`）
- **[api_mutation]** `POST /admin/point/updatePointContent`：行内编辑保存时修改单条积分记录的积分事项文案。（`src/views/member/memberList/active/activeDetail.vue#L555`）
- **[api_mutation]** `src/api/member.js#addPoint`：在积分添加弹窗提交新增积分记录（`submit()` 通过变量 `api` 动态调用 `addPoint` 或 `updatePointContent`）。（`src/views/member/memberList/active/activeDetail.vue#L309-L311`）
- **[route_navigation]** `router.go(-1)`：点击「返回」时关闭当前 TagView 并后退一个浏览器历史记录。（`src/views/member/memberList/active/activeDetail.vue#L438-L441`）

- **边界/异常**：行内编辑积分事项输入为空或纯空白，或未发生内容变化 → 空白时弹出「积分事项不能为空！」警告并保持编辑态；未变化时直接关闭 `row.isEditing`，不发起 `updatePointContent` 请求。（`src/views/member/memberList/active/activeDetail.vue#L539-L547`）
- **边界/异常**：新增积分时清空加分规则下拉选框（`ruleId` 变为空） → `handleChangeRule` 中 `rule` 为 `undefined`，第 461 行读取 `rule.score` 会触发运行时 `TypeError`；同时 `submit()` 通过动态变量 `const api = this.id ? updatePointContent : addPoint` 派发调用（因此静态契约仅直接收录行内编辑处的 `updatePointContent`）。（`src/views/member/memberList/active/activeDetail.vue#L309-L311`, `src/views/member/memberList/active/activeDetail.vue#L457-L462`）
- **边界/异常**：批量修改有效期入口被模板注释 → 脚本实现了 `batchUpdatePointExpire()`（限制单次最多 500 条），但模板 `#batch` 槽已将其注释，当前界面仅开放单行「修改有效期」。（`src/views/member/memberList/active/activeDetail.vue#L31-L32`, `src/views/member/memberList/active/activeDetail.vue#L387-L391`）
- **边界/异常**：行内编辑与修改有效期接口请求异常 → `saveEdit` 捕获异常后提示「编辑失败，请重试」并还原 `row.editContent`；`submitPointExpire` 捕获异常后提示「修改有效期失败，请重试」。（`src/views/member/memberList/active/activeDetail.vue#L413-L416`, `src/views/member/memberList/active/activeDetail.vue#L566-L569`）

## 八、待核实项与不确定性

- 无显式不确定项。
