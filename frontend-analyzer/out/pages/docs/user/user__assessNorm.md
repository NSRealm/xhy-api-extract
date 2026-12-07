# `/user/assessNorm` — 会员管理 > 评审指标

- **`pageId`**：`user__assessNorm` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/member/assess/assessNorm.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1397-L1405`

## 一、页面概览

该页面为「会员管理 / 评审指标」配置页（`/user/assessNorm`），静态配置 `meta.hidden: true` 不在左侧导航展示，路由守卫仅校验登录态且不按后端菜单 `res.path` 拦截 URL 直达。首屏调用 `GET /admin/honesty/indicators` 加载诚信评审指标列表，自动汇总标准指标与附加分项累计权重并默认过滤展示「启用」指标。支持按启用状态筛选，在弹窗中新增或编辑三级指标（一、二级指标下拉支持即输即创调用 `POST /admin/honesty/addIndicator` 并实时重拉层级列表），以及对列表行执行启停切换与软删除（`POST /admin/honesty/updateIndicator`），点击「返 回」退回上一页。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 评审指标」（`/user/assessNorm`），通常由上游诚信评审管理页跳转进入。
- **URL 参数**：本页面未读取路由 `query` 或 `params` 参数。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/assessNorm`） · 静态隐藏：`True`
- 路由静态声明 `meta.hidden: true`，不直接作为左侧菜单常驻项展示。
- 动态菜单处理 `getAddRoute` 依据后端返回的 `res.path` 维护菜单可见性；本路由无 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，访问前必须处于已登录态，未登录将重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 新增/编辑弹窗中，「二级指标」下拉框在 `:disabled="!formNorm.level1"`（未选择或输入一级指标）时禁用。
- 弹窗标题按 `formNorm.id ? '编辑诚信指标' : '新增诚信指标'` 动态切换。
- 列表「状态」列按 `scope.row.enabled` 动态展示「启用」（默认色 + `el-icon-circle-close` 停用图标）或「停用」（橙色 + `el-icon-circle-check` 启用图标）；「一票否决」与「附加分项」列仅当对应布尔值为真时显示「是」。
- 顶部指标状态筛选器默认选中 `normType = 1`（启用），可选 `0`（全部）、`1`（启用）、`2`（停用）。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 12 处前端调用点全部命中后端契约（对应 3 条去重后端路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 调用 `getIndicators()` 携带 `shId` 请求 `GET /admin/honesty/indicators` 拉取当前协会的全部评审指标数据。（覆盖 `callId`: user__assessNorm__c001__getIndicators）；结果：返回 `res.errno === 0` 时，更新 `normList`、`enableCount`、`total`，分别累加启用中的标准指标权重（`weight`）与附加分项权重（`addWeight`），并按默认 `normType === 1` 过滤出已启用指标并附带序号写入 `showList`；失败提示 `res.errmsg`。 （证据：`src/views/member/assess/assessNorm.vue#L174-L176`, `src/views/member/assess/assessNorm.vue#L195-L229`）

## 四、用户核心交互流

### 按启用状态筛选评审指标列表（`filter_norm_by_status`）
- **触发入口**：`指标状态下拉选择框（全部 / 启用 / 停用）` / `@change="changeNormType"`（`src/views/member/assess/assessNorm.vue#L16-L21`）
- **前置条件**：可选值为 `0`（全部）、`1`（启用）、`2`（停用）。
  1. 条件：切换 `normType` 下拉值时 → 执行 `changeNormType()` 重新调用 `getIndicators()` 请求 `GET /admin/honesty/indicators`，在前端按 `normType` 过滤 `normList` 并重排 `index`。（`callId`: user__assessNorm__c001__getIndicators） → 结果：表格 `showList` 切换展示对应状态的评审指标。 （`src/views/member/assess/assessNorm.vue#L183-L185`, `src/views/member/assess/assessNorm.vue#L195-L229`）

### 点击添加指标并加载一级指标选项（`open_add_norm_dialog`）
- **触发入口**：`添加指标` / `@click="addNorm"`（`src/views/member/assess/assessNorm.vue#L36`）
  1. 条件：点击顶部「添加指标」按钮时 → 重置 `formNorm` 表单对象（不含 `id`），携带 `shId` 与 `level: 1` 调用 `getIndicators` 拉取一级指标下拉选项。（`callId`: user__assessNorm__c002__getIndicators） → 结果：将 `data.list` 写入 `oneLevel` 并打开「新增诚信指标」弹窗（`normVis = true`）。 （`src/views/member/assess/assessNorm.vue#L232-L249`）

### 点击编辑指标并回显一二级指标选项（`open_edit_norm_dialog`）
- **触发入口**：`行操作列「编辑」` / `@click="updateNorm(scope.row)"`（`src/views/member/assess/assessNorm.vue#L72`）
- **前置条件**：目标行 `row.level1` 需能在一级指标列表中匹配到 `item.id` 才会继续拉取二级指标并打开编辑弹窗。
  1. 条件：点击行内「编辑」按钮时 → 执行 `Object.assign(this.formNorm, row, {})` 回填表单，随后携带 `shId` 与 `level: 1` 调用 `getIndicators` 加载一级指标列表。（`callId`: user__assessNorm__c003__getIndicators） → 结果：更新 `oneLevel` 并按 `indicator === row.level1` 查找对应一级指标节点。 （`src/views/member/assess/assessNorm.vue#L251-L261`）
  2. 条件：仅在查找到的一级指标存在 `item.id` 时 → 携带 `shId`、`level: 2`、`parentId: item.id` 调用 `getIndicators` 拉取所属二级指标列表。（`callId`: user__assessNorm__c004__getIndicators） → 结果：将 `data.list` 写入 `twoLevel` 并打开「编辑诚信指标」弹窗（`normVis = true`）。 （`src/views/member/assess/assessNorm.vue#L261-L271`）

### 在弹窗中选择或即输即创一级指标（`select_or_create_level1_indicator`）
- **触发入口**：`一级指标（可搜索可创建下拉框）` / `@change="changeLevel1"`（`src/views/member/assess/assessNorm.vue#L83-L89`）
- **前置条件**：弹窗已打开，输入或选择的 `val` 非空（为空时清空 `twoLevel` 与 `formNorm.level2` 后直接返回）。
  1. 条件：当 `val` 匹配已有 `oneLevel` 项（`item.id` 存在）时 → 携带 `shId`、`level: 2`、`parentId: item.id` 调用 `getIndicators` 加载该一级指标下的二级指标选项。（`callId`: user__assessNorm__c005__getIndicators） → 结果：更新 `twoLevel`，解锁并供选择二级指标。 （`src/views/member/assess/assessNorm.vue#L276-L289`）
  2. 条件：当 `val` 为新输入的自定义一级指标（`!item.id`）时 → 调用 `addIndicator({ indicator: val, level: 1, parentId: 0, shId })` 立即创建新一级指标。（`callId`: user__assessNorm__c006__addIndicator, user__assessNorm__c010__addIndicator） → 结果：若 `res.errno !== 0` 警告并中止；成功时继续刷新一级指标列表。 （`src/views/member/assess/assessNorm.vue#L290-L299`）
  3. 条件：仅在新建一级指标返回 `res.errno === 0` 后 → 携带 `shId`、`level: 1` 再次调用 `getIndicators` 刷新 `oneLevel` 选项列表以拿到新建项的 `id`。（`callId`: user__assessNorm__c007__getIndicators） → 结果：`oneLevel` 包含新建一级指标，后续新建二级指标可关联其 `parentId`。 （`src/views/member/assess/assessNorm.vue#L301-L307`）

### 在弹窗中选择或即输即创二级指标（`select_or_create_level2_indicator`）
- **触发入口**：`二级指标（可搜索可创建下拉框）` / `@change="changeLevel2"`（`src/views/member/assess/assessNorm.vue#L92-L99`）
- **前置条件**：`formNorm.level1` 已填写（否则二级指标下拉框禁用），且能在 `oneLevel` 中找到对应 `item1.id`。
  1. 条件：当 `val` 非空、未匹配已有二级指标（`!item2.id`）且所属一级指标 `item1.id` 存在时 → 调用 `addIndicator({ indicator: val, level: 2, parentId: item1.id, shId })` 立即创建新二级指标。（`callId`: user__assessNorm__c008__addIndicator） → 结果：若 `res.errno !== 0` 弹出警告并中止；成功时继续刷新二级指标列表。 （`src/views/member/assess/assessNorm.vue#L312-L326`）
  2. 条件：仅在新建二级指标返回 `res.errno === 0` 后 → 携带 `shId`、`level: 2`、`parentId: item1.id` 调用 `getIndicators` 刷新 `twoLevel` 下拉列表。（`callId`: user__assessNorm__c009__getIndicators） → 结果：`twoLevel` 包含新建二级指标及其 `id`，供最终提交三级指标时作为 `parentId`。 （`src/views/member/assess/assessNorm.vue#L328-L335`）

### 提交新增或编辑三级评审指标（`submit_level3_norm`）
- **触发入口**：`弹窗「确 定」` / `@click="submit"`（`src/views/member/assess/assessNorm.vue#L125`）
- **前置条件**：权重输入经 `scoreInput` 实时清洗为 0~100 的整数。；提交前校验：`twoLevel` 中能匹配到二级指标 `item2.id`，且 `formNorm.indicator` 与 `formNorm.weight` 均非空。
  1. 条件：校验通过后，按 `params.id` 是否存在动态分支 → 执行 `submit()` 组装 `level: 3`、`parentId: item2.id`、`weight`、`vetoPower`、`additional`、`indicator`、`shId`、`id`，当 `params.id` 存在时调用 `updateIndicator`，否则调用 `addIndicator`。 → 结果：按 `res.errno === 0` 展示成功或警告提示；成功时关闭弹窗（`normVis = false`）并刷新列表。 （`src/views/member/assess/assessNorm.vue#L187-L193`, `src/views/member/assess/assessNorm.vue#L340-L365`）
  2. 条件：仅在提交返回 `res.errno === 0` 时 → 调用 `getIndicators()` 刷新指标列表与累计权重统计。（`callId`: user__assessNorm__c001__getIndicators） → 结果：新增或修改后的指标生效，顶部启用数与累计权重同步刷新。 （`src/views/member/assess/assessNorm.vue#L360-L363`）

### 启用/停用或删除单条评审指标（`toggle_enable_or_delete_norm`）
- **触发入口**：`状态列启停图标按钮 / 操作列「删除」` / `@click="changEnabled(scope)" / @click="delNorm(scope)"`（`src/views/member/assess/assessNorm.vue#L65-L67`, `src/views/member/assess/assessNorm.vue#L73`）
- **前置条件**：需通过 `$confirm` 警告确认弹窗（停用/启用确认或不可恢复删除警告）。
  1. 条件：用户在二次确认弹窗点击确定时 → 复制当前行并翻转 `enabled: !row.enabled`（启停操作）或 `deleted: !row.deleted`（删除操作），调用封装方法 `this.updateIndicator(params)` 发起 `POST /admin/honesty/updateIndicator`。（`callId`: user__assessNorm__c012__updateIndicator, user__assessNorm__c011__updateIndicator） → 结果：根据 `res.errno === 0` 弹出成功或警告消息；成功时 resolve 并触发列表刷新。 （`src/views/member/assess/assessNorm.vue#L368-L403`）
  2. 条件：仅在 `updateIndicator` 返回 `res.errno === 0` 时 → 调用 `getIndicators()` 重新拉取列表并重算累计权重。（`callId`: user__assessNorm__c001__getIndicators） → 结果：表格展示与启用指标数、累计权重实时同步。 （`src/views/member/assess/assessNorm.vue#L375-L378`, `src/views/member/assess/assessNorm.vue#L389-L392`）

### 关闭标签并返回上一页（`return_parent_page`）
- **触发入口**：`返 回` / `@click="returnParentPage()"`（`src/views/member/assess/assessNorm.vue#L37`）
  1. 条件：点击顶部「返 回」按钮时 → 调用 `this.$closeTagView()` 关闭当前页面标签并执行 `this.$router.go(-1)` 返回上一页。 → 结果：返回进入评审指标配置前的上游页面。 （`src/views/member/assess/assessNorm.vue#L405-L408`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__assessNorm__c001__getIndicators` | getIndicators | `GET /admin/honesty/indicators` | `79a9a9f74b924e5ef83da6a428e31215abc7db12940ece04e7cccdde8b137d9f` | - | `src/views/member/assess/assessNorm.vue#L196-L198` |
| `user__assessNorm__c002__getIndicators` | 添加指标 | `GET /admin/honesty/indicators` | `79a9a9f74b924e5ef83da6a428e31215abc7db12940ece04e7cccdde8b137d9f` | - | `src/views/member/assess/assessNorm.vue#L241-L244` |
| `user__assessNorm__c003__getIndicators` | 编辑 | `GET /admin/honesty/indicators` | `79a9a9f74b924e5ef83da6a428e31215abc7db12940ece04e7cccdde8b137d9f` | - | `src/views/member/assess/assessNorm.vue#L254-L257` |
| `user__assessNorm__c004__getIndicators` | 编辑 | `GET /admin/honesty/indicators` | `79a9a9f74b924e5ef83da6a428e31215abc7db12940ece04e7cccdde8b137d9f` | if (item.id) | `src/views/member/assess/assessNorm.vue#L262-L266` |
| `user__assessNorm__c005__getIndicators` | 请输入或选择一级指标 | `GET /admin/honesty/indicators` | `79a9a9f74b924e5ef83da6a428e31215abc7db12940ece04e7cccdde8b137d9f` | if (!val) return ; if (item.id) | `src/views/member/assess/assessNorm.vue#L282-L286` |
| `user__assessNorm__c006__addIndicator` | 请输入或选择一级指标 | `POST /admin/honesty/addIndicator` | `f39b3b1a11d9e195e3ac9aaf229f27c79aa950d2ba70246fa120fa554449a638` | if (!val) return ; else of if (item.id) | `src/views/member/assess/assessNorm.vue#L298` |
| `user__assessNorm__c007__getIndicators` | 请输入或选择一级指标 | `GET /admin/honesty/indicators` | `79a9a9f74b924e5ef83da6a428e31215abc7db12940ece04e7cccdde8b137d9f` | if (!val) return ; else of if (item.id) | `src/views/member/assess/assessNorm.vue#L301-L304` |
| `user__assessNorm__c008__addIndicator` | 请输入或选择二级指标 | `POST /admin/honesty/addIndicator` | `f39b3b1a11d9e195e3ac9aaf229f27c79aa950d2ba70246fa120fa554449a638` | if (!val) return ; if (!item2.id) | `src/views/member/assess/assessNorm.vue#L325` |
| `user__assessNorm__c009__getIndicators` | 请输入或选择二级指标 | `GET /admin/honesty/indicators` | `79a9a9f74b924e5ef83da6a428e31215abc7db12940ece04e7cccdde8b137d9f` | if (!val) return ; if (!item2.id) | `src/views/member/assess/assessNorm.vue#L328-L332` |
| `user__assessNorm__c010__addIndicator` | 确 定 | `POST /admin/honesty/addIndicator` | `f39b3b1a11d9e195e3ac9aaf229f27c79aa950d2ba70246fa120fa554449a638` | else of if (params.id) ; if (!this.formNorm.indicator) return this.$message.warning('请输入三级指标'); ; if (!this.formNorm.weight) return this.$message.warning('请输入权重百分比') | `src/views/member/assess/assessNorm.vue#L358` |
| `user__assessNorm__c011__updateIndicator` | 确 定 | `POST /admin/honesty/updateIndicator` | `97fb03ced237b1e622d6417f1f3cacef4427b3ba076571dde0e2247793f6e3b8` | if (params.id) ; if (!this.formNorm.indicator) return this.$message.warning('请输入三级指标'); ; if (!this.formNorm.weight) return this.$message.warning('请输入权重百分比') | `src/views/member/assess/assessNorm.vue#L358` |
| `user__assessNorm__c012__updateIndicator` | updateIndicator | `POST /admin/honesty/updateIndicator` | `97fb03ced237b1e622d6417f1f3cacef4427b3ba076571dde0e2247793f6e3b8` | - | `src/views/member/assess/assessNorm.vue#L398` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `user__assessNorm__c001__getIndicators` | `data.list` | `list` | 是 | - | `src/views/member/assess/assessNorm.vue#L201` |
| `user__assessNorm__c001__getIndicators` | `data.enableCount` | `enableCount` | 是 | - | `src/views/member/assess/assessNorm.vue#L203` |
| `user__assessNorm__c001__getIndicators` | `data.total` | `total` | 是 | - | `src/views/member/assess/assessNorm.vue#L204` |
| `user__assessNorm__c002__getIndicators` | `data.list` | `list` | 是 | - | `src/views/member/assess/assessNorm.vue#L246` |
| `user__assessNorm__c003__getIndicators` | `data.list` | `list` | 是 | - | `src/views/member/assess/assessNorm.vue#L259` |
| `user__assessNorm__c004__getIndicators` | `data.list` | `list` | 是 | - | `src/views/member/assess/assessNorm.vue#L268` |
| `user__assessNorm__c005__getIndicators` | `data.list` | `list` | 是 | - | `src/views/member/assess/assessNorm.vue#L288` |
| `user__assessNorm__c007__getIndicators` | `data.list` | `list` | 是 | - | `src/views/member/assess/assessNorm.vue#L306` |
| `user__assessNorm__c009__getIndicators` | `data.list` | `list` | 是 | - | `src/views/member/assess/assessNorm.vue#L334` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/member/assess/assessNorm.vue#L407`）

## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/honesty/addIndicator`：下拉框即输即创新增一级/二级指标，或在点击「确 定」且无 `id` 时新增三级指标。（`src/views/member/assess/assessNorm.vue#L298`, `src/views/member/assess/assessNorm.vue#L325`, `src/views/member/assess/assessNorm.vue#L356-L358`）
- **[api_mutation]** `POST /admin/honesty/updateIndicator`：更新三级指标内容、切换指标启用/停用状态或执行指标软删除（`deleted` 取反）。（`src/views/member/assess/assessNorm.vue#L356-L358`, `src/views/member/assess/assessNorm.vue#L398`）
- **[route_navigation]** `router.go(-1)`：点击「返 回」关闭当前 TagView 并后退上一页。（`src/views/member/assess/assessNorm.vue#L405-L408`）

- **边界/异常**：编辑指标时，该行 `row.level1` 在最新一级指标列表中未找到对应 `item.id` → `updateNorm` 不会发起二级指标请求，也不会将 `normVis` 置为 `true`，导致点击「编辑」后弹窗无响应。（`src/views/member/assess/assessNorm.vue#L260-L271`）
- **边界/异常**：通过 `submit()` 提交三级指标时动态选择 `http = params.id ? updateIndicator : addIndicator` → 因通过局部变量 `http` 调用接口函数，静态契约仅直接收录显式调用点；运行时存在 `id` 走更新接口、无 `id` 走新增接口。（`src/views/member/assess/assessNorm.vue#L356-L358`）
- **边界/异常**：未完成二级指标创建/选择或三级指标、权重为空时点击「确 定」 → 依次校验并弹出警告提示「请输入或选择二级指标」/「请输入三级指标」/「请输入权重百分比」，阻断提交。（`src/views/member/assess/assessNorm.vue#L341-L344`）
- **边界/异常**：权重输入框输入非数字或超出 0~100 范围的值 → `scoreInput` 实时剥离非数字字符并将数值钳制在 `[0, 100]` 区间（且输入 `0` 在提交时因 `!this.formNorm.weight` 会被拦下）。（`src/views/member/assess/assessNorm.vue#L187-L193`, `src/views/member/assess/assessNorm.vue#L344`）

## 八、待核实项与不确定性

- 无显式不确定项。
