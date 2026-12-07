# `/user/archives` — 会员管理 > 会员档案

- **`pageId`**：`user__archives` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/member/memberList/archives/archives.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1516-L1524`

## 一、页面概览

该页面为「会员管理 / 会员档案」隐藏子页（`/user/archives`），静态配置 `meta.hidden: true` 不展示在左侧菜单，路由直达仅要求已登录态且不按后端菜单路径拦截。页面通过路由 query 接收会员 `id` 与 `memberName`，首屏自动拉取该会员的档案分页列表（`GET /admin/user/getUserArchivesList`），支持新增/编辑会员重大事件档案（动态调用 `addUserArchives` / `updateUserArchives`）、删除档案（`POST /admin/user/deleteUserArchives`）、分页切换以及关闭当前页签并返回上一页。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 会员档案」（`/user/archives`），静态配置 `meta.hidden: true`，不显示在左侧菜单中，由会员列表等上游页面携带会员 `id` 与 `memberName` 跳转进入。
- **URL 参数**：`query.id`：目标会员 ID（赋值给 `memberId`），作为查询与新增/编辑档案列表的核心参数；缺失时首屏不会触发列表查询。；`query.memberName`：目标会员的单位名称或个人姓名，展示在页面顶部栏左侧。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/archives`） · 静态隐藏：`True`
- 静态路由已配置 `meta.hidden: true`，同时受 `getAddRoute` 对后端 `res.path` 的匹配逻辑控制，默认不在左侧导航菜单中展示。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 表格操作列中的「修改」「删除」按钮组仅在 `v-if="scope.row.audit != 0"` 成立时显示（`audit == 0` 时隐藏操作按钮）。
- 编辑弹窗标题根据操作入口动态显示为「新增档案记录」或「编辑档案记录」，时间与内容表单项均标记 `.required`。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 4 处前端调用点全部命中后端契约（共 4 条路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：仅在 `this.$route.query.id` 存在（真值）时发起请求（`memberName` 总是从 `this.$route.query.memberName` 读取） → 读取路由参数 `id` 赋值给 `memberId`、读取 `memberName` 展示在顶部栏，随后调用 `requestList()` 携带 `shId`、`memberId`、`page=1`、`limit=10`（及非空 `keyWord`）请求 `getUserArchivesList`。（覆盖 `callId`: user__archives__c003__getUserArchivesList）；结果：接口返回 `errno == '0'` 时清空表格勾选状态与 `selectedRow`，为每条档案计算分页序号 `index` 并更新 `tableData` 与总条数 `num`；否则弹出警告提示 `res.errmsg`。 （证据：`src/views/member/memberList/archives/archives.vue#L117-L125`, `src/views/member/memberList/archives/archives.vue#L186-L215`）

## 四、用户核心交互流

### 调整分页条数或翻页查询会员档案（`paginate_archives_list`）
- **触发入口**：`底部分页器` / `@size-change="handleSizeChange" / @current-change="handleCurrentChange"`（`src/views/member/memberList/archives/archives.vue#L70-L73`）
- **前置条件**：页面已完成初始化并持有当前 `memberId`。
  1. 条件：切换每页条数时将 `page` 重置为 1；切换页码时更新 `page` → 调用 `requestList()` 请求 `getUserArchivesList` 获取对应页码的会员档案数据。（`callId`: user__archives__c003__getUserArchivesList） → 结果：重置选中行并刷新 `tableData` 列表与分页总数 `num`。 （`src/views/member/memberList/archives/archives.vue#L148-L163`, `src/views/member/memberList/archives/archives.vue#L186-L215`）

### 新增或修改会员档案记录（`add_or_edit_archive`）
- **触发入口**：`新增 / 修改 -> 弹窗「确 定」` / `@click="popupDialog_add()" / @click="popupDialog_modify(scope.row)" -> @click="submitInfo()"`（`src/views/member/memberList/archives/archives.vue#L8`, `src/views/member/memberList/archives/archives.vue#L44`, `src/views/member/memberList/archives/archives.vue#L64`）
- **前置条件**：点击行「修改」需满足 `scope.row.audit != 0`。；提交前必须填写时间 `edit.eventTime` 与内容 `edit.content`（最长 500 字）。
  1. 条件：点击顶部「新增」或表格行「修改」时 → 新增模式下清空 `id` 与表单并置 `editMsg='新增档案记录'`；修改模式下回填 `row.id`、`row.content`、`row.eventTime` 并置 `editMsg='编辑档案记录'`；打开编辑弹窗 `dialogVisible_edit = true`。 → 结果：弹出档案表单对话框供用户填写时间与事件内容。 （`src/views/member/memberList/archives/archives.vue#L23-L46`, `src/views/member/memberList/archives/archives.vue#L253-L273`）
  2. 条件：点击弹窗「确 定」且 `edit.eventTime` 与 `edit.content` 均非空时 → 执行 `submitInfo()`，组装 `params`（含 `shId`、`content`、`eventTime`、`memberId`、`id`），按 `this.id` 是否存在通过三元表达式动态选择 `updateUserArchives` 或 `addUserArchives` 提交保存。（`callId`: user__archives__c001__addUserArchives, user__archives__c002__updateUserArchives） → 结果：提交成功（`res.errno == '0'`）时弹出「操作成功」提示并准备刷新列表，否则弹出 `res.errmsg` 警告；无论成功与否均关闭弹窗 `dialogVisible_edit = false`。 （`src/views/member/memberList/archives/archives.vue#L80`, `src/views/member/memberList/archives/archives.vue#L165-L184`）
  3. 条件：仅在保存接口返回 `res.errno == '0'` 时 → 调用 `requestList()` 重新拉取当前页的会员档案列表。（`callId`: user__archives__c003__getUserArchivesList） → 结果：表格同步显示最新新增或修改后的档案记录。 （`src/views/member/memberList/archives/archives.vue#L176-L179`, `src/views/member/memberList/archives/archives.vue#L186-L215`）

### 删除会员档案记录（`delete_archive`）
- **触发入口**：`删除 -> 删除确认弹窗「确 定」` / `@click="popupDialog_delete(scope.row)" -> @click="submit_delete"`（`src/views/member/memberList/archives/archives.vue#L14-L21`, `src/views/member/memberList/archives/archives.vue#L65`）
- **前置条件**：目标行需满足 `scope.row.audit != 0` 才会渲染「删除」按钮。
  1. 条件：点击行「删除」按钮时 → 执行 `popupDialog_delete(row)`，记录目标记录 `this.id = row.id` 并打开删除确认弹窗 `dialogVisible_delete = true`。 → 结果：弹窗展示不可恢复删除警示语并等待用户确认或取消。 （`src/views/member/memberList/archives/archives.vue#L14-L21`, `src/views/member/memberList/archives/archives.vue#L92`, `src/views/member/memberList/archives/archives.vue#L275-L280`）
  2. 条件：点击删除弹窗「确 定」按钮时 → 执行 `submit_delete()`，携带 `id` 与 `shId` 调用 `deleteUserArchives` 删除指定档案，并同步关闭确认弹窗 `dialogVisible_delete = false`。（`callId`: user__archives__c004__deleteUserArchives） → 结果：后端返回 `res.errno == '0'` 时调用 `delUpdatePage` 修正删除后的页码，否则弹出 `res.errmsg` 警告。 （`src/views/member/memberList/archives/archives.vue#L282-L296`）
  3. 条件：仅在 `deleteUserArchives` 返回 `res.errno == '0'` 时 → 使用修正后的 `page` 调用 `requestList()` 重新拉取档案列表。（`callId`: user__archives__c003__getUserArchivesList） → 结果：表格刷新并移除已删除的档案记录。 （`src/views/member/memberList/archives/archives.vue#L287-L290`, `src/views/member/memberList/archives/archives.vue#L186-L215`）

### 关闭页签并返回上一页（`return_to_previous_page`）
- **触发入口**：`返 回` / `@click="returnBack()"`（`src/views/member/memberList/archives/archives.vue#L9`）
  1. 条件：无条件 → 调用混入 `src/common/mixin.js` 提供的 `returnBack()`，关闭当前页签（`$closeTagView()`）并执行 `$router.go(-1)` 返回上一路由。 → 结果：当前会员档案页签关闭，浏览器回退至来源页面。 （`src/views/member/memberList/archives/archives.vue#L9`, `src/views/member/memberList/archives/archives.vue#L84`, `src/common/mixin.js#L423-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__archives__c001__addUserArchives` | 确 定 | `POST /admin/user/addUserArchives` | `8873972dc895171552097b6de03cbd4a624a3b056c63d27e74cd4a29ecd7a621` | else of if (this.id) ; if (!this.edit.eventTime) return this.$message.warning("请选择时间"); ; if (!this.edit.content) return this.$message.warning("请输入内容"); | `src/views/member/memberList/archives/archives.vue#L175` |
| `user__archives__c002__updateUserArchives` | 确 定 | `POST /admin/user/updateUserArchives` | `c01ff9d01fa49196fb774619b6ee628143a54e33709bd35d8482e7b6ca12283f` | if (this.id) ; if (!this.edit.eventTime) return this.$message.warning("请选择时间"); ; if (!this.edit.content) return this.$message.warning("请输入内容"); | `src/views/member/memberList/archives/archives.vue#L175` |
| `user__archives__c003__getUserArchivesList` | requestList | `GET /admin/user/getUserArchivesList` | `ed8097aee4f1d3b6ebbb237eb611cf6b489e02c5faf4944aea0ba68bd75dc0f8` | - | `src/views/member/memberList/archives/archives.vue#L195` |
| `user__archives__c004__deleteUserArchives` | 确 定 | `POST /admin/user/deleteUserArchives` | `8fa21aa316eadb6555e29f6610246137d49e92497bfda901fa06ab32defac18a` | - | `src/views/member/memberList/archives/archives.vue#L283-L286` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `user__archives__c003__getUserArchivesList` | `data.list` | `list` | 是 | - | `src/views/member/memberList/archives/archives.vue#L202` |
| `user__archives__c003__getUserArchivesList` | `data.count` | `count` | 是 | - | `src/views/member/memberList/archives/archives.vue#L208` |

## 六、共享组件与跨页跳转


## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/user/deleteUserArchives`：确认删除后调用 `deleteUserArchives` 永久删除单条会员档案记录。（`src/views/member/memberList/archives/archives.vue#L283-L286`）
- **[api_mutation]** `src/api/user.js#addUserArchives / updateUserArchives`：编辑弹窗点击「确 定」时按 `this.id` 存在性动态调用 `updateUserArchives` 或 `addUserArchives` 新增或更新会员档案记录。（`src/views/member/memberList/archives/archives.vue#L173-L175`）
- **[route_navigation]** `$router.go(-1)`：点击「返 回」后通过 `mixin.js` 的 `returnBack()` 关闭当前 TagView 并后退一页。（`src/views/member/memberList/archives/archives.vue#L9`, `src/common/mixin.js#L423-L426`）

- **边界/异常**：直接访问 `/user/archives` 且路由未携带 `query.id` → `created` 中 `if (memberId)` 不成立，首屏不会调用 `getUserArchivesList`，表格保持为空。（`src/views/member/memberList/archives/archives.vue#L118-L124`）
- **边界/异常**：新增/编辑弹窗提交时未选择时间或未输入内容 → `submitInfo()` 分别拦截并弹出「请选择时间」或「请输入内容」警告提示，不发起接口请求。（`src/views/member/memberList/archives/archives.vue#L166-L167`）
- **边界/异常**：表格单选交互与 `getRowKeys` 实现细节 → 点击行或勾选复选框时 `selectCheckBox` 会先清空选择再勾选当前行（实现单选行为），但 `getRowKeys` 返回 `row.event_id` 而删除/修改使用 `row.id`，若接口未返回 `event_id` 可能影响 `reserve-selection` 跨页勾选保持。（`src/views/member/memberList/archives/archives.vue#L48-L51`, `src/views/member/memberList/archives/archives.vue#L236-L245`）
- **边界/异常**：`submitInfo()` 通过变量 `let api = this.id ? updateUserArchives : addUserArchives` 间接调用接口 → 静态契约仅提取直接调用的 `getUserArchivesList` 与 `deleteUserArchives`，但运行时新增/修改会实际触发 `addUserArchives` 或 `updateUserArchives`。（`src/views/member/memberList/archives/archives.vue#L80`, `src/views/member/memberList/archives/archives.vue#L173-L175`）

## 八、待核实项与不确定性

- 无显式不确定项。
