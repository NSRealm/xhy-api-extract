# `/project/expertScoreCategory` — 项目评审 > 评分模块设置

- **`pageId`**：`project__expertScoreCategory` · **菜单域**：`project` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/project/declaration/expertScoreCategory.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3514-L3522`

## 一、页面概览

「评分模块设置」页（/project/expertScoreCategory）位于「项目评审 -> 评分模块设置」，维护某次项目申报下的专家评分项（评分项名称、空项修正开关与修正公式、分数权重），并支持拖拽调整评分项顺序。该路由是 asyncRouterMap 子路由，左侧菜单显隐由 permission.js 按后端返回的 res.path 动态重算，但不限制已登录用户的地址栏直达，也无 adminPerm 级别限制。created 中先从 query 取 declarationId 再调用 GET /admin/declaration/expert/score/category/allCategory 拉取列表，mounted 中在 $nextTick 内初始化 Sortable 拖拽排序（拖拽结束调用 POST /admin/declaration/expert/score/category/move）；「添加/编辑」共用同一弹窗按 isAdd 分流提交（POST .../add 或 .../update），「删除」经 $confirm 二次确认后调 POST .../delete 并刷新列表。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「项目评审 -> 评分模块设置」进入 /project/expertScoreCategory；真实上游入口为申报详情页 /project/declarationDetail（路由 declarationDetail「编辑项目申报」）「专家评审表单」Tab 内的 expertForms.vue：其顶部「评分模块设置」按钮 goToScoreCategorySetting() 以 {name: 'expertScoreCategory', query: {declarationId}} push 到本页（declarationId 为空时该方法先提示「请先保存项目申报信息后再设置评分模块」并 return）；若 URL 未携带 declarationId，created 阶段即提示「缺少项目申报ID参数」并 returnBack() 返回来源页。
- **URL 参数**：declarationId=申报项目（申报记录）ID，取自 this.$route.query.declarationId 并写入 this.declarationId；缺失即中断初始化；存在时作为 allCategory（GET 参数）与 add/update（JSON 请求体）、move（拖拽排序参数）的归属字段，删除接口只提交 {categoryId: row.id}、不带 declarationId

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/project/expertScoreCategory`） · 静态隐藏：`True`
- 该路由是 asyncRouterMap 中 /project 的子路由（path: 'expertScoreCategory'），meta 只声明 title「评分模块设置」与 hidden: true，没有配置 meta.adminPerm
- 因为没有 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内，运行时由 permission.js 第 42–44 行按后端返回的 res.path 重新计算子菜单 meta.hidden：后端返回该路径时左侧菜单显示，未返回时该菜单项隐藏（该判定只影响左侧导航显隐，不影响路由注册与 URL 直达）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由未列入 permission.js 第 135 行的 whiteList（['/printf', '/certAutoForNode', '/member-view-iframe', '/audit-user-iframe', '/subFormList']）；缺少 shId / adminId / Authorization 时，beforeEach 第 160–168 行会重定向到 /login（hiddenXhy 为 1 时附带 type=1）
- 登录后 loadChamberRoutes 一次性 router.addRoutes 全量注册动态路由；beforeEach 第 170–178 行只按登录态与 to.matched[].meta.adminPerm 拦截，本路由没有 adminPerm，因此不影响已登录用户的地址栏直达（后端菜单路径只作用于第一层菜单显隐）

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部工具栏左侧只读展示 `总数： {{ count }}`（count 取 allCategoryList 返回数组长度），右侧固定渲染「添加」与「返回」两个按钮，无权限或状态条件
- 表格无筛选器与分页器，固定 5 列：拖拽手柄列（宽 30，渲染 DraggedSvg）、序号（sortOrder）、评分项名称（name）、分数权重（scoreWeight）、操作（编辑/删除）
- 评分项弹窗标题绑定 `:title="tit"`：add() 置为「添加评分项」，update(row) 置为「编辑评分项」；`:close-on-click-modal="false"` 点击遮罩不关闭
- 「空项修正」关闭（item.emptyItemCorrect 为假）时，整个「修正公式」表单项与公式变量标签区不渲染（外层 `<template v-if="item.emptyItemCorrect">`）
- 评分项名称 el-input 限 `maxlength="100"`；修正公式 el-input type=textarea 限 `maxlength="500"`、`:rows="3"`；分数权重 el-input-number `:min="0" :max="10" :precision="2" :step="0.1"`
- 公式变量标签由 data.formulaVariables 渲染（当前分值 [currentScore]、空项分值 [emptyScore]），点击调用 insertFormulaVar(v.token) 写入公式

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 4 处前端调用点全部命中后端契约（共 4 条路由，属`xhy-declare-service` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（先读 query，再按 declarationId 是否为空分流） → created 执行 `this.declarationId = this.$route.query.declarationId || ''`；`if (!this.declarationId)` 成立时提示「缺少项目申报ID参数」并调用 this.returnBack() 后 return，不再发起任何请求；否则调用 this.getList() 进入列表加载。；结果：参数缺失时仅提示并返回来源页；参数存在时进入 getList 拉取评分项列表。 （证据：`src/views/project/declaration/expertScoreCategory.vue#L114-L122`, `src/views/project/declaration/expertScoreCategory.vue#L273-L276`）
2. **[created]** 条件：仅在 declarationId 非空时（getList 内无其它守卫） → getList() 组装 {shId: this.$getShId(), declarationId: this.declarationId} 调用 allScoreCategoryList 请求 GET /admin/declaration/expert/score/category/allCategory；`res.errno === 0` 时对 `res.data || []` 逐项 map：`if (item.sortOrder == null) item.sortOrder = index + 1` 为缺排序值的行补前端序号，并写 `this.count = dataList.length`。（覆盖 `callId`: project__expertScoreCategory__c001__allScoreCategoryList）；结果：表格渲染全部评分项（拖拽手柄、序号、名称、权重、操作），顶部总数同步；errno 非 0 时只提示 res.errmsg，不清空已有列表也不会重试。 （证据：`src/views/project/declaration/expertScoreCategory.vue#L141-L161`）
3. **[mounted]** 条件：无条件（在 `this.$nextTick()` 回调内执行，确保表格 tbody 已渲染） → mounted 调 initializeSortable()，以 {context: this, listName: 'categoryList', apiMethod: updateScoreCategorySort, apiExtraOptions: {declarationId: this.declarationId}} 调用 src/utils/sortOrder.js 的 initDraggableUtil，对 `.el-table__body-wrapper tbody` 创建 Sortable（handle 为 '.draggedSvg'、animation 100），并注册 onEnd 回调。；结果：每行首列拖拽手柄生效；拖拽结束（oldIndex !== newIndex）时按被拖动行的 id 与新位置 sortOrder 调用 POST /admin/declaration/expert/score/category/move，errno === 0 走默认回调 context.getList() 重新拉取并刷新序号，失败则提示 res.errmsg 并回滚列表顺序；3 秒节流内重复拖拽提示「操作过于频繁，请过3秒再试」且不发请求。 （证据：`src/views/project/declaration/expertScoreCategory.vue#L123-L135`, `src/utils/sortOrder.js#L27-L43`, `src/utils/sortOrder.js#L75-L118`）

## 四、用户核心交互流

### 添加评分项（`flow_add_category`）
- **触发入口**：`添加` / `@click="add"`（`src/views/project/declaration/expertScoreCategory.vue#L8`）
- **前置条件**：页面已完成初始化（declarationId 非空），否则提交时无法带上申报归属参数
  1. 条件：无条件 → add() 依次置 `this.tit = '添加评分项'`、`this.dialogVis = true` 打开评分项弹窗，把 item 重置为 {name: '', emptyItemCorrect: false, emptyItemCorrectFormula: '', scoreWeight: 1}（空表单），最后置 `this.isAdd = true`。 → 结果：弹出标题为「添加评分项」的弹窗，名称、空项修正、分数权重均为初始值；不发起任何接口请求。 （`src/views/project/declaration/expertScoreCategory.vue#L163-L173`, `src/views/project/declaration/expertScoreCategory.vue#L27-L74`）
  2. 条件：仅在点「确 定」且通过名称与空项修正公式校验时 → submit() 先 `if (!this.item.name || !this.item.name.trim())` 提示「请输入评分项名称」并 return；再 `if (this.item.emptyItemCorrect)` 用 validateEmptyItemCorrectFormula 校验公式（空公式返回「请输入空项修正公式」，既不含 [currentScore] 也不含 [emptyScore] 返回「修正公式须包含 [currentScore]（当前分值）或 [emptyScore]（空项分值）」）；校验通过后组装 {shId, declarationId, name: trim 后名称, emptyItemCorrect: !!item.emptyItemCorrect, emptyItemCorrectFormula: 开关关闭时传空串, scoreWeight}，因 isAdd 为真走 addExpertScoreCategory（http.json）请求 POST /admin/declaration/expert/score/category/add。（`callId`: project__expertScoreCategory__c002__addExpertScoreCategory） → 结果：`res.errno === 0` 时按 res.errmsg 弹成功提示、置 dialogVis = false 并调用 this.getList() 重新拉取列表；errno 非 0 时只弹 warning 提示 res.errmsg，弹窗保持打开以便修改。 （`src/views/project/declaration/expertScoreCategory.vue#L218-L256`, `src/views/project/declaration/expertScoreCategory.vue#L207-L216`）

### 编辑评分项（`flow_edit_category`）
- **触发入口**：`编辑` / `@click.stop="update(scope.row)"`（`src/views/project/declaration/expertScoreCategory.vue#L21`）
- **前置条件**：行数据必须带 id（update 内 `if (!row.id) return` 直接返回，不打开弹窗）
  1. 条件：仅在 `if (!row.id)` 不成立时 → update(row) 依次置 `this.tit = '编辑评分项'`、把行值回填 item：{id: row.id, name: row.name, emptyItemCorrect: !!row.emptyItemCorrect, emptyItemCorrectFormula: row.emptyItemCorrectFormula || '', scoreWeight: row.scoreWeight != null ? row.scoreWeight : 1}、置 `this.isAdd = false`，最后置 dialogVis = true 打开弹窗。 → 结果：弹出标题为「编辑评分项」的弹窗并回显该行数据；缺 id 的行点击「编辑」无任何反应。 （`src/views/project/declaration/expertScoreCategory.vue#L175-L187`）
  2. 条件：仅在点「确 定」且校验通过时 → submit() 走与新增相同的名称/公式校验，只因 `this.isAdd === false` 额外写入 `params.id = this.item.id`，随后 `let API = this.isAdd ? addExpertScoreCategory : updateExpertScoreCategory` 命中后者，以 http.json 请求 POST /admin/declaration/expert/score/category/update。（`callId`: project__expertScoreCategory__c003__updateExpertScoreCategory） → 结果：`res.errno === 0` 时提示成功、关闭弹窗并 getList() 刷新列表；失败时提示 res.errmsg 且弹窗不关闭。 （`src/views/project/declaration/expertScoreCategory.vue#L232-L255`）

### 删除评分项（`flow_delete_category`）
- **触发入口**：`删除` / `@click.stop="del(scope.row)"`（`src/views/project/declaration/expertScoreCategory.vue#L22`）
- **前置条件**：必须先在 $confirm 弹窗中确认，取消则不发起删除
  1. 条件：无条件 → del(row) 先 `this.$confirm('确定要删除该评分项吗？删除后专家评分列表将不再显示该评分项，请谨慎操作！', '提示', {type: 'warning'})` 弹二次确认。 → 结果：用户确认后进入删除分支；点「取消」时 $confirm 被 reject，被 `.catch(() => {})` 静默吞掉，不产生任何请求。 （`src/views/project/declaration/expertScoreCategory.vue#L258-L261`, `src/views/project/declaration/expertScoreCategory.vue#L270`）
  2. 条件：仅在 $confirm 的 then 分支（用户点确认）内 → 以 {categoryId: row.id} 调用 deleteExpertScoreCategory 请求 POST /admin/declaration/expert/score/category/delete（application/x-www-form-urlencoded）。（`callId`: project__expertScoreCategory__c004__deleteExpertScoreCategory） → 结果：`res.errno === 0` 时提示成功并调用 this.getList() 重新拉取（被删评分项从列表与「总数」中消失）；errno 非 0 时只提示 res.errmsg，列表不变。 （`src/views/project/declaration/expertScoreCategory.vue#L262-L269`）

### 拖拽调整评分项顺序（`flow_drag_sort`）
- **触发入口**：`行首拖拽手柄（DraggedSvg）` / `mounted -> initializeSortable() -> initDraggableUtil(...).onEnd（Sortable handle: '.draggedSvg'）`（`src/views/project/declaration/expertScoreCategory.vue#L14`, `src/views/project/declaration/expertScoreCategory.vue#L129-L135`, `src/utils/sortOrder.js#L75-L82`）
- **前置条件**：Sortable 在 mounted 的 $nextTick 内绑定，且必须能取到 `.el-table__body-wrapper tbody`（取不到时 console.error 并返回 null，拖拽不可用）；拖拽后 oldIndex 与 newIndex 相同则不发起排序请求
  1. 条件：仅在拖动释放且 `oldIndex !== newIndex`、未命中 3 秒节流时 → Sortable onEnd 取 context.categoryList 中 oldItem/newItem，令 newSortOrder = newItem.sortOrder，调用 apiMethod（即 updateScoreCategorySort）并合并参数 {shId: context.$getShId(), id: getId(oldItem), sortOrder: newSortOrder, ...apiExtraOptions（declarationId）}，请求 POST /admin/declaration/expert/score/category/move。 → 结果：`res.errno === 0` 时提示 res.errmsg 并执行默认回调 callback()（即 context.getList）重新拉取列表，序号与顺序以后端为准；errno 非 0 时提示 res.errmsg 并把 categoryList 还原为拖拽前的快照顺序。 （`src/utils/sortOrder.js#L93-L117`, `src/views/project/declaration/expertScoreCategory.vue#L129-L135`）
  2. 条件：仅在 enableThrottle 为真且上一次排序请求尚未超过 3 秒（isThrottled）时 → onEnd 直接提示「操作过于频繁，请过3秒再试」，把 context.categoryList 深拷贝后 splice 清空并经 $nextTick 重新 push，还原拖拽前的顺序，不调用 updateScoreCategorySort。 → 结果：界面顺序回滚、无任何后端写请求；3 秒后再拖拽才会真正提交排序。 （`src/utils/sortOrder.js#L82-L91`, `src/utils/sortOrder.js#L119-L127`）

### 在空项修正公式中插入变量（`flow_insert_formula_var`）
- **触发入口**：`变量标签「{{ v.label }}（{{ v.token }}）」` / `@click="insertFormulaVar(v.token)"`（`src/views/project/declaration/expertScoreCategory.vue#L46-L55`）
- **前置条件**：仅在评分项弹窗打开且「空项修正」开关为真（`v-if="item.emptyItemCorrect"`）时渲染这些变量标签；修正公式输入框已渲染（ref="emptyItemCorrectFormulaInput"），否则退化为追加到公式末尾
  1. 条件：无条件 → insertFormulaVar(token) 取 `this.$refs.emptyItemCorrectFormulaInput.$refs.textarea`；若存在且 selectionStart 为数字，则把公式按 `formula.slice(0, start) + token + formula.slice(end)` 拼接（即在光标处或替换选中内容），并在 $nextTick 中把光标定位到插入内容之后；否则直接 `formula + token` 追加到末尾。 → 结果：公式文本框即时出现 [currentScore] 或 [emptyScore]；不发起接口请求，仍需点「确 定」才会提交。 （`src/views/project/declaration/expertScoreCategory.vue#L189-L205`）

### 取消并关闭评分项弹窗（`flow_close_dialog`）
- **触发入口**：`取 消` / `@click="dialogVis = false"`（`src/views/project/declaration/expertScoreCategory.vue#L71`）
  1. 条件：无条件 → 点击「取 消」直接置 `this.dialogVis = false` 关闭弹窗（:visible.sync 同步），不做字段重置也不发请求；再次点「添加」或「编辑」时由 add()/update() 重新赋值 item。 → 结果：弹窗关闭且本次输入被丢弃（未提交）；列表与总数保持不变。 （`src/views/project/declaration/expertScoreCategory.vue#L27`, `src/views/project/declaration/expertScoreCategory.vue#L71`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/project/declaration/expertScoreCategory.vue#L9`）
  1. 条件：无条件 → returnBack() 先调用 this.$closeTagView() 关闭当前页签（src/common/index.js 的 closeTagView 会 commit SET_NEED_REFRESH 并 dispatch delVisitedViews 移除 tagsView 中同 path/name 的页签），再执行 this.$router.go(-1) 回退浏览器历史。 → 结果：页签被移除并回到来源页；缺少 declarationId 时 created 也是复用该方法直接返回。 （`src/views/project/declaration/expertScoreCategory.vue#L273-L276`, `src/common/index.js#L250-L260`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `project__expertScoreCategory__c001__allScoreCategoryList` | 初始化/加载 | `GET /admin/declaration/expert/score/category/allCategory` | `f6640880b04890fde817aed5e7a013e4308fca43908382a249597cd2bb37b6db` | - | `src/views/project/declaration/expertScoreCategory.vue#L147` |
| `project__expertScoreCategory__c002__addExpertScoreCategory` | 确 定 | `POST /admin/declaration/expert/score/category/add` | `a26206d6bdffa90696464413af6d44a1639fc5da257a414ced85bb8b595a28a2` | if (this.isAdd) | `src/views/project/declaration/expertScoreCategory.vue#L249` |
| `project__expertScoreCategory__c003__updateExpertScoreCategory` | 确 定 | `POST /admin/declaration/expert/score/category/update` | `ef19d5e9edc8c15d37ac9f1bce35db46ec7a5c057671ab619fd75399e530f4a7` | else of if (this.isAdd) | `src/views/project/declaration/expertScoreCategory.vue#L249` |
| `project__expertScoreCategory__c004__deleteExpertScoreCategory` | 删除 | `POST /admin/declaration/expert/score/category/delete` | `124240363c39837233636a7e5cd867409942c28db5301cd823ff6688fdea57e2` | - | `src/views/project/declaration/expertScoreCategory.vue#L262-L264` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__column__DraggedSvg`（`src/components/column/DraggedSvg.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/project/declaration/expertScoreCategory.vue#L275`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__column__DraggedSvg`：表格第一列（宽 30）渲染拖拽手柄组件 DraggedSvg，组件内部带 class="draggedSvg" 的容器正是 Sortable 配置的 handle 选择器（.draggedSvg），带 style="cursor: move" 的 svg 作为手柄图标，是排序交互的唯一入口。（`src/views/project/declaration/expertScoreCategory.vue#L13-L15`, `src/components/column/DraggedSvg.vue#L2-L19`）
- **[api_mutation]** `POST /admin/declaration/expert/score/category/add`：submit() 在 isAdd 为真时以 http.json 提交 {shId, declarationId, name, emptyItemCorrect, emptyItemCorrectFormula, scoreWeight} 新增评分项，成功后刷新列表。（`src/views/project/declaration/expertScoreCategory.vue#L248-L255`, `src/api/project.js#L559-L561`）
- **[api_mutation]** `POST /admin/declaration/expert/score/category/update`：submit() 在 isAdd 为假时额外带上 params.id，以 http.json 提交 {id, shId, declarationId, name, emptyItemCorrect, emptyItemCorrectFormula, scoreWeight} 更新评分项。（`src/views/project/declaration/expertScoreCategory.vue#L243-L250`, `src/api/project.js#L577-L579`）
- **[api_mutation]** `POST /admin/declaration/expert/score/category/move`：拖拽排序 onEnd 调用 updateScoreCategorySort，提交 {shId, id, sortOrder, declarationId} 把被拖动行移到新位置；3 秒节流，失败时前端回滚列表顺序。（`src/utils/sortOrder.js#L93-L117`, `src/api/sortOrder.js#L70-L72`）
- **[vuex_write]** `Vuex:tagsView.visitedViews / SET_NEED_REFRESH`：returnBack 调用 $closeTagView()（Vue.prototype.$closeTagView = closeTagView）移除当前页签并 commit SET_NEED_REFRESH 为 true。（`src/views/project/declaration/expertScoreCategory.vue#L274`, `src/common/index.js#L250-L260`）

- **边界/异常**：URL 缺少 declarationId（`if (!this.declarationId)` 成立） → 提示「缺少项目申报ID参数」并调用 returnBack()（关页签 + go(-1)）返回来源页，不请求 allCategoryList，页面不留空白列表。（`src/views/project/declaration/expertScoreCategory.vue#L114-L122`）
- **边界/异常**：/admin/declaration/expert/score/category/allCategory 返回 errno !== 0 → 只执行 this.$message.warning(res.errmsg)，不重置 categoryList / count（首屏为空列表，刷新失败时保留上一次数据）。（`src/views/project/declaration/expertScoreCategory.vue#L147-L160`）
- **边界/异常**：点击「编辑」的行缺少 id → update(row) 首行 `if (!row.id) return` 直接返回，不打开弹窗、不回填 item、不发请求。（`src/views/project/declaration/expertScoreCategory.vue#L175-L176`）
- **边界/异常**：评分项名称为空，或开启空项修正但公式为空 / 公式不含 [currentScore] 与 [emptyScore] → submit() 分别提示「请输入评分项名称」「请输入空项修正公式」「修正公式须包含 [currentScore]（当前分值）或 [emptyScore]（空项分值）」并提前 return，不调用新增/更新接口。（`src/views/project/declaration/expertScoreCategory.vue#L218-L230`, `src/views/project/declaration/expertScoreCategory.vue#L207-L216`）
- **边界/异常**：删除二次确认框点「取消」或关闭 → $confirm 被 reject，由 `.catch(() => {})` 静默处理：不调用 deleteExpertScoreCategory、无成功提示、列表不变。（`src/views/project/declaration/expertScoreCategory.vue#L258-L271`）
- **边界/异常**：3 秒内连续拖拽排序（命中 enableThrottle 的 isThrottled） → 提示「操作过于频繁，请过3秒再试」，把 categoryList 深拷贝后清空并重新填充以还原顺序，不调用 /move 接口。（`src/utils/sortOrder.js#L82-L91`）
- **边界/异常**：页面 DOM 中找不到 `.el-table__body-wrapper tbody`（例如表格未渲染） → initDraggableUtil 打印 console.error('Element not found for selector: .el-table__body-wrapper tbody') 并返回 null，拖拽排序不可用，其余增删改功能不受影响。（`src/utils/sortOrder.js#L39-L43`）
- **边界/异常**：拖拽接口 /move 返回 errno !== 0 → 提示 res.errmsg（res.errmsg 为空时无文案）并把 categoryList 还原为请求前的快照顺序，不执行 getList 刷新。（`src/utils/sortOrder.js#L104-L117`）
- **边界/异常**：allCategoryList / add / update / delete 请求本身抛异常（网络错误、超时等 HTTP 失败） → 全局 axios 响应错误拦截器会先弹出「后台不能连接，请检查网络或联系协会易系统管理员」并 reject；本页 getList 与 submit 的 .then 未接 .catch，del 的内层 deleteExpertScoreCategory 同样未接 catch（外层 .catch(() => {}) 只接 $confirm 的取消，覆盖不到内层请求），因此这些 rejection 在本页未被处理（不额外提示、列表与弹窗状态不变）；仅拖拽排序的 apiMethod 链有 .catch(err => console.error('排序操作失败:', err))。（`src/views/project/declaration/expertScoreCategory.vue#L147-L160`, `src/views/project/declaration/expertScoreCategory.vue#L249-L255`, `src/views/project/declaration/expertScoreCategory.vue#L262-L270`, `src/utils/sortOrder.js#L115-L117`）

## 八、待核实项与不确定性

- **[other]**（`refId=None`）：拖拽排序接口（POST /admin/declaration/expert/score/category/move）通过第三方拖拽回调触发，未纳入本页静态 apiCalls 契约。（`src/views/project/declaration/expertScoreCategory.vue#L232-L255`, `src/views/project/declaration/expertScoreCategory.vue#L129-L135`, `src/api/sortOrder.js#L70-L72`）
- **[runtime_dependent]**（`refId=None`）：列表行字段（sortOrder / name / scoreWeight / emptyItemCorrect / emptyItemCorrectFormula）直接透传 allCategoryList 返回；sortOrder 为空的行由前端补 index+1，因此后端未返回排序值时界面显示的是前端数组序号，而非持久化的 sortOrder。（`src/views/project/declaration/expertScoreCategory.vue#L147-L160`）
