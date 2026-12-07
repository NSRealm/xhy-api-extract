# `/set/branchSet` — 设置管理 > 分支机构

- **`pageId`**：`set__branchSet` · **菜单域**：`set` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/set/branchSet.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3705-L3712`

## 一、页面概览

「分支机构」页（/set/branchSet）位于「设置管理 -> 分支机构」，用于维护协会的分支机构（专委会 / 服务中心 / 分会）主数据及其在官网的栏目展示配置。左侧菜单显隐由 permission.js 在登录后按后端返回的 res.path 重算 meta.hidden 决定，路由本身只要求登录，无 meta.adminPerm 级别拦截。页面首屏先取分支机构分类与省市区树，mounted 后加载分支机构分页列表并挂载表格拖拽排序，支持按运营模式 / 分类 / 名称检索、新增与编辑（含 COS 上传 logo、服务中心模式的省市区级联）、上下线切换、删除，以及「分支机构设置」下拉中的「分类设置」（跳转 /set/branchLabel）与「显示设置」（分类显示 + 栏目显示名，确认时并发保存 globalConfig 与分类显示状态）。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「设置管理 -> 分支机构」进入 /set/branchSet（该菜单项是否出现在左侧由后端下发路径决定）；已登录管理员也可直接在地址栏访问该 URL。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/set/branchSet`） · 静态隐藏：`False`
- 静态路由未声明隐藏标记（staticHidden: false），也未设置 meta.adminPerm
- permission.js 的 getAddRoute 在登录后按后端返回的 res.path 逐级比对计算 child.meta.hidden（第 42-44 行）：本路由无 adminPerm，走 !checkPathExistence(role, '/set', '/set/branchSet') 分支——后端 res.path 下发该路径时左侧菜单显示，未下发时隐藏；该计算只影响左侧导航显隐，不影响路由注册

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 的 whiteList 数组（'/printf'、'/certAutoForNode'、'/member-view-iframe'、'/audit-user-iframe'、'/subFormList'）之列，地址栏访问前必须已有 shId / adminId / Authorization，否则 beforeEach 重定向至 /login（第 158-168 行）
- 登录后 router.addRoutes 将 asyncRouterMap 全量注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截地址栏直达；本路由无 adminPerm，因此后端菜单路径仅决定第一层左侧显隐，不参与 URL 直达拦截，也不存在 proRouter 物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部「请选择运营模式」的下拉选项由 computed branchTypeList 产出：$independentBranch 为真时返回 branchTypeListMixin 全量（专委会 2 / 服务中心 4 / 分支机构 1），为假时 filter 掉 branchType === 1（分会）
- 新增弹窗内的「分会模式」选项（:value="1"）单独受 v-if="$independentBranch" 控制
- 表格「操作」列整列仅在 v-if="branchIdMixin === 0" 时渲染，因此「编辑 / 下线 / 上线 / 删除」只在主协会身份（localStorage branchId 为 0）下可用；分会身份下该列整体不出现
- 行内「下线」按钮 v-if="scope.row.upline !== 0"，「上线」按钮为 v-else，二者互斥
- 状态列标签按 v-if="scope.row.upline === 0" 显示灰色「已下线」，v-else 显示绿色「已上线」；仅 branchIdMixin === 0 时追加可点击样式 class
- 序号列与拖拽把手列仅在 v-if="branchType"（运营模式有值，初始为 2）时渲染
- 新增弹窗「选择区域」级联选择器仅在 v-if="addObj.branchType === 4"（服务中心模式）时出现
- 显示设置弹窗中每个栏目的名称输入框 :disabled="!item.isShow"；label === '动态' 的栏目不给输入框，改显示提示「显示分支机构所属动态栏目」
- 新增 / 修改弹窗整体挂 v-if="dialogVisible_add"，标题按 addObj.branchId 在「分支机构修改」与「分支机构添加」之间切换

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：10 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 12 处前端调用点全部命中后端契约（对应 10 条去重后端路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 首先调用 getBranchTagList()，请求分类列表接口 GET /admin/classification/getList，参数 {shId: this.$getShId(), type: 2, size: 0, page: 1}，返回结果写入 this.branchTagList（顶部「请选择分支机构分类」下拉与新增弹窗「分类设置」下拉共用）。（覆盖 `callId`: set__branchSet__c011__classificationList）；结果：分类下拉数据就绪；若 errno !== 0 则仅 $message.warning(res.errmsg) 并中断，branchTagList 保持空数组。 （证据：`src/views/set/branchSet.vue#L301-L304`, `src/views/set/branchSet.vue#L551-L562`）
2. **[created]** 条件：无条件（仅当 this.$store.state.regionList 为空数组时才真正发请求；已有缓存则直接复用，不再发包） → await this.getRegionArr()：判空 this.$store.state.regionList，为空时调用 regionList({}) 拉取省市区树并 commit 到 Vuex（'regionList'），随后深拷贝到 regionList / miniRegionList，删除三级区域的 childrens 字段，并把 miniRegionList 的 regionCode 转成字符串。该步骤带 await，与第 1 步的分类请求同步发起但此处等待完成。（覆盖 `callId`: set__branchSet__c012__regionList）；结果：省市区级联数据就绪，供服务中心模式（branchType === 4）的「选择区域」使用；若接口 errno !== 0，既不 commit 也不赋值，下拉数据仍来自后续对 Vuex 的读取（可能为空）。 （证据：`src/views/set/branchSet.vue#L304`, `src/views/set/branchSet.vue#L573-L605`）
3. **[created]** 条件：无条件 → 本步在 await this.getRegionArr() 恢复之后才执行（Vue 2 不等待 async created 钩子，await 的恢复晚于同步挂载的 mounted，真实执行顺序为 1 → 2 发起请求 → 4 → 5 → 3 恢复）：先调用 getRegionCode()，以 this.rankRegion 在 regionList 的二级区域中查找并写入 regionCodeArr；随后把实例方法 this.requestList 替换为 debounce(this.requestList, 300) 的防抖版本。该替换只影响替换之后的事件调用（模板 @change/@input/@clear 在事件触发时才读取 this.requestList），不会追溯改变已在 mounted 中同步发起的首屏请求，也不会改变 initializeSortable 在 mounted 时捕获的回调（见第 4 步）。；结果：首屏之后的检索类请求被合并到 300ms 防抖窗口后统一发起；本组件 data 未声明 rankRegion，getRegionCode 实际恒不命中，regionCodeArr 仍为空数组。 （证据：`src/views/set/branchSet.vue#L305-L307`, `src/views/set/branchSet.vue#L607-L620`, `src/common/index.js#L122-L124`）
4. **[mounted]** 条件：无条件 → mounted 调用 this.requestList()。Vue 2 不等待 async created 钩子：created 停在 await this.getRegionArr() 时组件已同步挂载，mounted 先于 await 恢复执行，此刻 this.requestList 仍是原始未防抖方法（第 3 步的防抖替换尚未发生），因此首屏分页请求立即发出；initializeSortable 的 callback: this.requestList 也捕获了未防抖版本。请求 GET /admin/chamber_branch/listWithOutSettledChamber，参数 {shId, branchType: this.branchType(初值 2), tagId: this.tagId(null), branchName: this.branchName(''), page: 1, size: 10}；成功后把 res.data.list 中 branchType === 3（入驻商会）的项过滤掉后写入 tableData（保留 branchType !== 3 的行），count 取 res.data.count（不随前端过滤调整）。（覆盖 `callId`: set__branchSet__c001__getBranchList）；结果：首屏表格与「数量：{{count}}」渲染完成；当 !this.haveBranch && this.count 成立时写 localStorage haveBranch = 1，并 dispatch Vuex 'BranchList' 刷新左侧分支机构菜单（页面在此挂了 .catch 意图失败时 warning e.errmsg，但 store 的 BranchList action 对业务失败与网络异常都 resolve、不 reject，该 catch 实际不会触发）；errno !== 0 时仅 warning res.errmsg。 （证据：`src/views/set/branchSet.vue#L310-L311`, `src/views/set/branchSet.vue#L355-L385`）
5. **[mounted]** 条件：无条件（Sortable 仅在 document.querySelector('.el-table__body-wrapper tbody') 命中时创建成功） → mounted 随后调用 initializeSortable()，以 tableData 为数据源、updateChamberBranchSort 为排序接口、requestList 为回调，调用 initDraggableUtil 在表格 tbody 上创建 Sortable 实例，拖拽把手选择器固定为 '.draggedSvg'（即 DraggedSvg 组件渲染的把手）。；结果：列表获得按序号列把手拖拽重排的能力，拖拽结束时才发起排序接口请求并回调 requestList。 （证据：`src/views/set/branchSet.vue#L312`, `src/views/set/branchSet.vue#L316-L323`, `src/views/set/branchSet.vue#L164-L168`, `src/utils/sortOrder.js#L75-L81`）

## 四、用户核心交互流

### 切换运营模式筛选分支机构列表（`flow_switch_branch_type`）
- **触发入口**：`请选择运营模式（下拉）` / `@change="branchTypeChange"`（`src/views/set/branchSet.vue#L5-L9`）
- **前置条件**：下拉选项来自 computed branchTypeList：$independentBranch 为真时含「分会」branchType = 1，否则被 filter 掉
  1. 条件：无条件 → branchTypeChange(val) 先把 this.page 重置为 1，再调用 requestList()（300ms 防抖版本）按新的 branchType 重新查询 GET /admin/chamber_branch/listWithOutSettledChamber。（`callId`: set__branchSet__c001__getBranchList） → 结果：表格与 count 按新运营模式重新渲染，分页回到第 1 页。 （`src/views/set/branchSet.vue#L5-L9`, `src/views/set/branchSet.vue#L345-L348`, `src/views/set/branchSet.vue#L355-L364`）

### 按分支机构分类或名称检索列表（`flow_filter_by_tag_and_name`）
- **触发入口**：`请选择分支机构分类（下拉）/ 请输入分支机构名称（输入框）` / `@change="requestList"；@input="() => requestList()" / @clear="() => requestList()"`（`src/views/set/branchSet.vue#L11-L21`）
- **前置条件**：分类下拉数据来自 created 阶段 getBranchTagList() 写入的 branchTagList
  1. 条件：无条件 → 以当前的 tagId 或 branchName 作为查询条件调用 requestList()（名称输入受 300ms 防抖，停止输入后才发请求），请求参数包含 shId、branchType、tagId、branchName、page、size。（`callId`: set__branchSet__c001__getBranchList） → 结果：列表按过滤条件刷新，count 更新；成功的响应里 branchType === 3 的行被前端过滤掉不显示。 （`src/views/set/branchSet.vue#L11-L21`, `src/views/set/branchSet.vue#L306-L307`, `src/views/set/branchSet.vue#L355-L372`）

### 翻页与切换每页条数（`flow_pagination`）
- **触发入口**：`底部分页器（total / sizes / prev / pager / next）` / `@current-change="handleCurrentChange"；@size-change="handleSizeChange"`（`src/views/set/branchSet.vue#L225-L228`）
- **前置条件**：page-sizes 取全局 commonMixins 的 pageSizeArrayMixin（[10, 20, 50, 100]）
  1. 条件：无条件 → handleCurrentChange(page) 仅把 this.page 改为目标页后调 requestList()；handleSizeChange(size) 先把 this.size 改为新条数、this.page 重置为 1，再调 requestList()。（`callId`: set__branchSet__c001__getBranchList） → 结果：按新的 page / size 重新拉取分页数据并刷新表格。 （`src/views/set/branchSet.vue#L225-L228`, `src/views/set/branchSet.vue#L564-L572`）

### 拖拽序号列调整分支机构排序（`flow_drag_sort`）
- **触发入口**：`表格序号列左侧的拖拽把手（DraggedSvg 图标）` / `Sortable handle '.draggedSvg' 的 onEnd 回调（mounted 中 initializeSortable 绑定）`（`src/views/set/branchSet.vue#L165-L168`, `src/utils/sortOrder.js#L75-L81`）
- **前置条件**：运营模式有值（v-if="branchType"）才渲染拖拽列；页面存在 .el-table__body-wrapper tbody 元素，否则 initDraggableUtil 返回 null 不绑定；isThrottled 标志同时被 onMove 的 100ms 自动滚动节流与落位后的 3 秒窗口占用：落位时该标志仍为真（刚触发过 onMove 节流，或距上次拖拽不足 3 秒），onEnd 会直接提示「操作过于频繁」并按快照回滚、不发排序请求
  1. 条件：仅在 oldIndex !== newIndex 时 → 拖拽结束取目标位置的 sortOrder，调用 updateChamberBranchSort({shId, id: 原行 id, sortOrder: 新行 sortOrder}) 持久化排序。 → 结果：成功时 $message.success(res.errmsg) 并执行回调 requestList；errno !== 0 时把列表按拖拽前的快照回滚。 （`src/views/set/branchSet.vue#L316-L323`, `src/utils/sortOrder.js#L93-L117`）
  2. 条件：仅在排序接口返回 errno === 0 时（callback 即 this.requestList） → 回调 requestList() 重新拉取当前页列表，使表格序号与后端一致。（`callId`: set__branchSet__c001__getBranchList） → 结果：列表按后端最新排序结果重绘。 （`src/views/set/branchSet.vue#L316-L323`, `src/views/set/branchSet.vue#L355-L372`）

### 新增或编辑分支机构（含 COS 上传 logo、省市区级联）（`flow_add_or_edit_branch`）
- **触发入口**：`「新增」按钮 / 表格行「编辑」按钮` / `@click="popupDialog_add()"；@click="popupDialog_add(scope.row)"`（`src/views/set/branchSet.vue#L37`, `src/views/set/branchSet.vue#L217`）
- **前置条件**：「编辑」按钮所在「操作」列仅在 branchIdMixin === 0 时渲染；弹窗 v-if="dialogVisible_add"
  1. 条件：无条件 → popupDialog_add(row)：this.addObj = Object.assign({}, row || {}, {shId: this.$getShId()})；若 row 存在且 row.branchType === 4，则 regionCodeArr = row.serviceRegionCode || []，否则 regionCodeArr = []；最后 dialogVisible_add = true 打开弹窗。 → 结果：表单回填完毕并弹出「分支机构添加 / 分支机构修改」弹窗（标题按 addObj.branchId 判定）。 （`src/views/set/branchSet.vue#L74-L76`, `src/views/set/branchSet.vue#L460-L473`）
  2. 条件：仅在用户切换弹窗内「运营模式」下拉时 → handleBranchTypeChange(val) 清空 this.regionCodeArr；当 addObj.branchType === 4（服务中心模式）时，弹窗出现「选择区域」级联（options = regionList，label regionName / value regionCode / childrens，emitPath false）。 → 结果：切换模式会丢弃已选区域；仅服务中心模式提供区域选择。 （`src/views/set/branchSet.vue#L86-L121`, `src/views/set/branchSet.vue#L350-L352`）
  3. 条件：仅在用户点击「上传图片」并选择文件时 → el-upload 的 :http-request="httpRequestCos" 调用 cosUploadFile(file, 'branch', 'logo') 直传 COS，成功后 onSuccess 触发 uploadSuccess(res)，把返回值写入 this.addObj.branchLogo 并 $forceUpdate；点击 logo 右上角的圆形关闭图标（<i class="el-icon-circle-close del-thumb-img">）触发 delThumbImg 清空 addObj.branchLogo。 → 结果：logo 以 COS 地址回填到表单，可预览与删除。 （`src/views/set/branchSet.vue#L137-L155`, `src/views/set/branchSet.vue#L324-L338`）
  4. 条件：仅在点击弹窗「确 定」按钮时 → submit_add() 先做前置校验：if (!params.branchType) return this.$message.warning('请选择分支机构类型')、if (!params.branchName) return this.$message.warning('请输入分支机构名称')；服务中心模式（branchType === 4）时把 regionCodeArr 写入 params.serviceRegionCode；随后先把 this.loading 置 true，再按 (params.branchId ? branchUpdate : branchAdd)(params) 发出修改（branchUpdate）或新增（branchAdd）请求。（`callId`: set__branchSet__c005__branchAdd, set__branchSet__c006__branchUpdate） → 结果：校验通过则发出新增 / 修改请求；校验失败只弹 warning 且不发请求。 （`src/views/set/branchSet.vue#L158-L161`, `src/views/set/branchSet.vue#L475-L487`）
  5. 条件：仅在接口返回 errno === 0 时（否则 warning res.errmsg，仍关闭弹窗） → 提示「操作成功」，dispatch Vuex 'BranchList'（this.$getShId() * 1）刷新左侧分支机构菜单，随后 requestList() 刷新当前页列表；最后统一 dialogVisible_add = false、loading = false。（`callId`: set__branchSet__c001__getBranchList） → 结果：列表与左侧菜单同步刷新，弹窗关闭；请求异常（catch）时只复位 loading 不外抛。 （`src/views/set/branchSet.vue#L487-L499`）

### 点击状态标签切换上下线（已下线 ↔ 已上线）（`flow_toggle_upline_by_tag`）
- **触发入口**：`状态列「已下线」/「已上线」标签` / `@click.native="handleToggleBranchUpline(scope.row)"`（`src/views/set/branchSet.vue#L196-L211`）
- **前置条件**：标签仅在 branchIdMixin === 0 时带可点击样式 class 'branch-status-tag--clickable'；handleToggleBranchUpline 内部再次以 if (this.branchIdMixin !== 0) return; 拦截
  1. 条件：仅在 this.branchIdMixin === 0 时继续（否则直接 return，不发任何请求） → 按行状态分流：if (row.upline === 0) 调 handleRestoreBranch(row)，否则调 handleRevokeBranch(row)。 → 结果：已下线行进入上线确认，已上线行进入下线确认。 （`src/views/set/branchSet.vue#L415-L424`）
  2. 条件：仅在 row.upline === 0 且用户在 $confirm 中点击「确定」时 → handleRestoreBranch 发 POST /admin/chamber_branch/upline，参数 {id: row.id, upline: 1}。（`callId`: set__branchSet__c004__branchSetUpline） → 结果：errno === 0 时 $message.success('已上线') 并 requestList() 刷新列表；否则 warning res.errmsg。 （`src/views/set/branchSet.vue#L443-L458`）
  3. 条件：仅在 row.upline !== 0 且用户在 $confirm 中点击「确定」时 → handleRevokeBranch 发 POST /admin/chamber_branch/upline，参数 {id: row.id, upline: 0}。（`callId`: set__branchSet__c003__branchSetUpline） → 结果：errno === 0 时 $message.success('已下线') 并 requestList() 刷新列表；否则 warning res.errmsg。 （`src/views/set/branchSet.vue#L426-L441`）

### 下线分支机构（操作列「下线」）（`flow_revoke_branch`）
- **触发入口**：`表格行「下线」按钮` / `@click="handleRevokeBranch(scope.row)"`（`src/views/set/branchSet.vue#L218`）
- **前置条件**：「操作」列 v-if="branchIdMixin === 0"；按钮 v-if="scope.row.upline !== 0"（当前处于在线状态）
  1. 条件：无条件 → $confirm(`确定下线【${row.branchName}】？下线后对外端将不再展示该分支机构。`, '提示', {confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'})，取消则 .catch 静默结束。 → 结果：确认框弹出，未确认前不发请求。 （`src/views/set/branchSet.vue#L426-L431`）
  2. 条件：仅在用户点击「确定」后 → branchSetUpline({id: row.id, upline: 0}) 提交下线。（`callId`: set__branchSet__c003__branchSetUpline） → 结果：errno === 0 时提示「已下线」并 requestList() 刷新；否则 warning res.errmsg。 （`src/views/set/branchSet.vue#L432-L439`）

### 上线分支机构（操作列「上线」）（`flow_restore_branch`）
- **触发入口**：`表格行「上线」按钮` / `@click="handleRestoreBranch(scope.row)"`（`src/views/set/branchSet.vue#L219`）
- **前置条件**：「操作」列 v-if="branchIdMixin === 0"；按钮为「下线」的 v-else 分支，即 v-if="scope.row.upline !== 0" 不成立（当前已下线）
  1. 条件：无条件 → $confirm(`确定上线【${row.branchName}】？上线后对外端将重新展示该分支机构。`, '提示', ...)，取消则静默结束。 → 结果：确认框弹出，未确认前不发请求。 （`src/views/set/branchSet.vue#L443-L448`）
  2. 条件：仅在用户点击「确定」后 → branchSetUpline({id: row.id, upline: 1}) 提交上线。（`callId`: set__branchSet__c004__branchSetUpline） → 结果：errno === 0 时提示「已上线」并 requestList() 刷新；否则 warning res.errmsg。 （`src/views/set/branchSet.vue#L449-L456`）

### 删除分支机构（`flow_delete_branch`）
- **触发入口**：`表格行「删除」按钮` / `@click="popupDialog_delete(scope.row)"`（`src/views/set/branchSet.vue#L220`）
- **前置条件**：「操作」列 v-if="branchIdMixin === 0"
  1. 条件：仅在传入 row 非空时 → 把 row 记到 this.selectedRow，deleteMsg = deleteMsgTemplate.replace('%CATEGORY%', row.branchName)，再以 $confirm(this.deleteMsg, '提示', {type: 'warning'}) 弹出二次确认（文案含「删除分支机构将导致分支机构数据发生改变！请慎重操作！」）。 → 结果：二次确认弹窗出现，取消走 .catch 空处理。 （`src/views/set/branchSet.vue#L267`, `src/views/set/branchSet.vue#L387-L400`）
  2. 条件：仅在用户点击「确定」后 → requestDelete(id) 发 POST /admin/chamber_branch/delete，参数 {id}。（`callId`: set__branchSet__c002__branchDelete） → 结果：errno === 0 时先用 delUpdatePage({oldPage: page, data: tableData}) 修正页码（当前页仅剩一条且不是第 1 页则回退一页），再 requestList() 刷新，并 dispatch Vuex 'BranchList' 同步左侧菜单；errno !== 0 时仅 warning res.errmsg。 （`src/views/set/branchSet.vue#L402-L413`）

### 从「分支机构设置」下拉进入分支分类设置页（`flow_more_page_category`）
- **触发入口**：`「分支机构设置」下拉 -> 「分类设置」` / `@command="morePage"（el-dropdown-item command="set"）`（`src/views/set/branchSet.vue#L27-L36`）
- **前置条件**：下拉 trigger 为 click，命令值 'set' 才会走跳转分支
  1. 条件：仅在 e === 'set' 时 → morePage('set') 执行 this.$router.push('/set/branchLabel') 跳转到分支机构分类页。 → 结果：离开本页，进入「分支机构分类」页面（set__branchLabel）。 （`src/views/set/branchSet.vue#L544-L549`）

### 打开「显示设置」弹窗并加载分类与栏目配置（`flow_open_column_setting`）
- **触发入口**：`「分支机构设置」下拉 -> 「显示设置」` / `@command="morePage"（el-dropdown-item command="show"）`（`src/views/set/branchSet.vue#L27-L36`）
- **前置条件**：下拉命令值为 'show'
  1. 条件：仅在 e !== 'set' 且 e === 'show' 时 → morePage('show') 调用 columnSet()，用 Promise.all 并发发起两个请求，二者无 await 依赖、同时发出：classificationList({shId, size: 0, page: 1, type: 2}) 与 globalConfig({shId})。（`callId`: set__branchSet__c008__classificationList, set__branchSet__c007__globalConfig） → 结果：两个请求并发返回后统一处理；任一 errno !== 0 立即 warning 并 return，弹窗不打开。 （`src/views/set/branchSet.vue#L502-L508`）
  2. 条件：仅在两个接口均 errno === 0 时 → branchTagConfig 取 res1.data.list；branchColumnConfig 取 res2.data.branchColumnConfig，为字符串时 JSON.parse，空值回落 []；最后 dialogVisible_set = true 打开「分支机构设置」弹窗。 → 结果：弹窗渲染「分支机构分类显示」复选框组与「分支机构栏目显示」列表（含栏目名称输入框）。 （`src/views/set/branchSet.vue#L41-L67`, `src/views/set/branchSet.vue#L508-L512`）

### 保存显示设置（分类显示 + 栏目显示名）（`flow_submit_branch_column`）
- **触发入口**：`「分支机构设置」弹窗底部「确 定」` / `@click="submit_branchColumn"（装饰 v-preventReClick 防重复点击）`（`src/views/set/branchSet.vue#L68-L71`）
- **前置条件**：弹窗 dialogVisible_set 为 true；至少一个栏目 isShow 为真，且所有栏目 text 非空
  1. 条件：仅在 this.branchColumnConfig.find(item => item.isShow) 命中时继续 → 否则 return this.$message.warning('至少保证一个栏目可见！')；命中后继续遍历 branchColumnConfig，任一元素 text 为空则 return this.$message.warning('存在栏目显示名称为空！')，均不发请求。 → 结果：前置校验不通过时仅提示，弹窗保持打开、配置未提交。 （`src/views/set/branchSet.vue#L515-L529`）
  2. 条件：仅在校验全部通过后 → 用 Promise.all 并发提交两个写接口（无 await 串行依赖）：updateShowStateByClassification(this.branchTagConfig) 保存分类显示状态，updateGlobalConfig({shId, branchColumnConfig: JSON.stringify(this.branchColumnConfig)}) 保存栏目配置。（`callId`: set__branchSet__c010__updateShowStateByClassification, set__branchSet__c009__updateGlobalConfig） → 结果：两者 errno 均为 0 时关闭弹窗并 $message.success('修改成功')；任一 errno !== 0 时 warning res.errmsg 且弹窗不关闭。 （`src/views/set/branchSet.vue#L530-L543`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `set__branchSet__c001__getBranchList` | 请选择分支机构分类 | `GET /admin/chamber_branch/listWithOutSettledChamber` | `d775c2ed93baaefe3aea7d6bbb7ca861b399f5f1141bf06519fd1f68a247f77e` | - | `src/views/set/branchSet.vue#L364` |
| `set__branchSet__c002__branchDelete` | requestDelete | `POST /admin/chamber_branch/delete` | `25231deca98a60191a8a073c84f0ae1ec30154329a3fe04fe04ae5519c7b6f58` | - | `src/views/set/branchSet.vue#L404` |
| `set__branchSet__c003__branchSetUpline` | 下线 | `POST /admin/chamber_branch/upline` | `bb020ccaf21aa890cc878c5879aebdeafe1ce4f7fd97f7ac6a682580edd4b3f5` | - | `src/views/set/branchSet.vue#L432` |
| `set__branchSet__c004__branchSetUpline` | 上线 | `POST /admin/chamber_branch/upline` | `bb020ccaf21aa890cc878c5879aebdeafe1ce4f7fd97f7ac6a682580edd4b3f5` | - | `src/views/set/branchSet.vue#L449` |
| `set__branchSet__c005__branchAdd` | 确 定 | `POST /admin/chamber_branch/add` | `ae0e400525f4d6bf0d2bc79c70f59d2dab46a2f5cfda72f4f40c113422b98d0b` | else of if (params.branchId) ; if (!params.branchType) return this.$message.warning('请选择分支机构类型'); ; if (!params.branchName) return this.$message.warning('请输入分支机构名称'); | `src/views/set/branchSet.vue#L487` |
| `set__branchSet__c006__branchUpdate` | 确 定 | `POST /admin/chamber_branch/update` | `6e382d9f1b0efb40396b07d05477facde9d7019351238a7b8911f2a6ad260cd5` | if (params.branchId) ; if (!params.branchType) return this.$message.warning('请选择分支机构类型'); ; if (!params.branchName) return this.$message.warning('请输入分支机构名称'); | `src/views/set/branchSet.vue#L487` |
| `set__branchSet__c007__globalConfig` | columnSet | `GET /admin/chamberConfig/globalConfig` | `c74ce41a7914b00ea3ed122f9cda336b7918befc211c639d58d2204ac9f20fd0` | - | `src/views/set/branchSet.vue#L504` |
| `set__branchSet__c008__classificationList` | columnSet | `GET /admin/classification/getList` | `965f01305ce57eca1eed12ea263c3adaeace41e3e5ee142ae1e3a17804b2c62b` | - | `src/views/set/branchSet.vue#L504` |
| `set__branchSet__c009__updateGlobalConfig` | 确 定 | `POST /admin/chamberConfig/updateGlobalConfig` | `e179183d22b6b71103fe6c34f6cdcebdca1bdf2afa25d3a8a77bbc16e80658d1` | if (!mustItem) { return this.$message.warning('至少保证一个栏目可见！'); } | `src/views/set/branchSet.vue#L536` |
| `set__branchSet__c010__updateShowStateByClassification` | 确 定 | `POST /admin/classification/updateShowState` | `433b2826aef6d32fa8c18d2dfb324b76ef097b83e408cfa90210815ba4e8d466` | if (!mustItem) { return this.$message.warning('至少保证一个栏目可见！'); } | `src/views/set/branchSet.vue#L536` |
| `set__branchSet__c011__classificationList` | getBranchTagList | `GET /admin/classification/getList` | `965f01305ce57eca1eed12ea263c3adaeace41e3e5ee142ae1e3a17804b2c62b` | - | `src/views/set/branchSet.vue#L558` |
| `set__branchSet__c012__regionList` | getRegionArr | `GET /admin/region/regionList` | `c5a9e598ea4806caf3c3079800e3f3aa12b79326d4ef7f052db3dd00c3519d39` | else of if (this.$store.state.regionList.length) | `src/views/set/branchSet.vue#L580` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `set__branchSet__c001__getBranchList` | `data.list` | `list` | 是 | - | `src/views/set/branchSet.vue#L368` |
| `set__branchSet__c001__getBranchList` | `data.count` | `count` | 是 | - | `src/views/set/branchSet.vue#L371` |
| `set__branchSet__c011__classificationList` | `data.list` | `list` | 是 | - | `src/views/set/branchSet.vue#L560` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__column__DraggedSvg`（`src/components/column/DraggedSvg.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `set__branchLabel`（参数：无，`src/views/set/branchSet.vue#L546`）

## 七、副作用与异常边界

- **[storage_write]** `localStorage:haveBranch`：首屏列表请求成功且 !this.haveBranch && this.count 成立时，setLocal('haveBranch', 1) 标记该协会已有分支机构，供 permission.js 第 118 行决定是否预加载 BranchList。（`src/views/set/branchSet.vue#L374-L380`）
- **[vuex_write]** `Vuex:BranchList`：三处 dispatch 'BranchList' 同步左侧分支机构菜单：首屏首次发现分支机构、删除成功后、新增 / 修改成功后。（`src/views/set/branchSet.vue#L377`, `src/views/set/branchSet.vue#L408`, `src/views/set/branchSet.vue#L490`）
- **[vuex_write]** `Vuex:regionList`：getRegionArr 在 Vuex 无省市区缓存时 commit('regionList', res.data)，之后两级列表均从该 Vuex 状态深拷贝派生。（`src/views/set/branchSet.vue#L580-L589`）
- **[file_upload_cos]** `src/api/cos.js#cosUploadFile`：新增 / 编辑弹窗的 logo 上传走 el-upload 自定义 :http-request="httpRequestCos"，直接调用 cosUploadFile(file, 'branch', 'logo') 上传到 COS，返回地址写入 addObj.branchLogo。（`src/views/set/branchSet.vue#L148-L153`, `src/views/set/branchSet.vue#L324-L333`）
- **[shared_component_open]** `comp__components__column__DraggedSvg`：运营模式有值时表格首列渲染 DraggedSvg 拖拽把手，作为 Sortable 的 handle（'.draggedSvg'）驱动排序。（`src/views/set/branchSet.vue#L165-L167`, `src/utils/sortOrder.js#L75-L77`）
- **[route_navigation]** `set__branchLabel`：「分支机构设置」下拉选择「分类设置」时 morePage('set') 执行 $router.push('/set/branchLabel')，跳转分支机构分类配置页。（`src/views/set/branchSet.vue#L544-L547`）

- **边界/异常**：列表接口返回 errno !== 0 → 仅 $message.warning(res.errmsg)，tableData 与 count 保持上一次的值；data 中 tableLoading 初值为 true，首屏请求期间本来就有 v-loading 遮罩；.then 内的「先置 true 再置 false」发生在同一 tick，仅对后续请求无可见效果，而 errno !== 0 分支不会把 tableLoading 复位为 false，首屏业务失败时遮罩会一直停在加载态。requestList 只挂 .then 没有 .catch，请求层 reject 时同样不会复位 tableLoading。（`src/views/set/branchSet.vue#L364-L383`）
- **边界/异常**：后端返回的 list 中存在 branchType === 3（入驻商会）的数据 → 前端 list.filter(item => item.branchType !== 3) 把这些行剔除后再渲染，但 count 仍取后端原始 res.data.count，因此「数量：{{count}}」与分页总数可能大于实际可见行数。（`src/views/set/branchSet.vue#L369-L371`）
- **边界/异常**：当前身份为分会（this.branchIdMixin !== 0） → 表格「操作」列整体不渲染（无编辑 / 上下线 / 删除入口）；即使通过状态标签触发 handleToggleBranchUpline，也会在方法首行 `if (this.branchIdMixin !== 0) return;` 直接返回，不发请求。（`src/views/set/branchSet.vue#L215-L222`, `src/views/set/branchSet.vue#L415-L418`）
- **边界/异常**：新增 / 修改弹窗提交时未选运营模式或未填名称 → submit_add 分别 return this.$message.warning('请选择分支机构类型') / ('请输入分支机构名称')，不发起任何保存请求，弹窗保持打开。（`src/views/set/branchSet.vue#L475-L480`）
- **边界/异常**：显示设置弹窗中没有任何栏目 isShow 为真，或某栏目名称为空 → 分别提示「至少保证一个栏目可见！」与「存在栏目显示名称为空！」，Promise.all 提交不会发生（注：源码中针对 branchTagConfig 的「至少保证一种分支机构可见」校验已被注释掉，不生效）。（`src/views/set/branchSet.vue#L515-L529`）
- **边界/异常**：列显示设置读取到的 branchColumnConfig 为 JSON 字符串 → 代码用 (typeof list === 'string' ? JSON.parse(list) : list) || [] 容错，空值回落空数组，弹窗渲染空列表而非报错。（`src/views/set/branchSet.vue#L509-L510`）
- **边界/异常**：省市区接口 /admin/region/regionList 返回 errno !== 0 → getRegionArr 内不 commit 也不赋值，随后仍直接读 this.$store.state.regionList 派生 regionList / miniRegionList，可能导致服务中心模式的区域级联为空。（`src/views/set/branchSet.vue#L580-L589`）
- **边界/异常**：任一接口在请求层失败（Promise reject，而非返回 errno !== 0） → 页面多数请求只挂 .then 而无 .catch（getBranchList、classificationList、branchDelete、branchSetUpline、cosUploadFile、columnSet / submit_branchColumn 的 Promise.all），请求层失败时业务分支不执行，仅由 axios 响应拦截器弹「后台不能连接…」全局提示，相关 Promise rejection 页面未处理；其中 created 中 await 的 getRegionArr 若 reject，async created 会在此中断，getRegionCode() 与 requestList 防抖替换不再执行（用户检索将一直用未防抖版本），该 rejection 会被 Vue 2.6 的 async 钩子错误处理捕获并交给全局 errorHandler（info 含 Promise/async），页面自身无 catch。（`src/views/set/branchSet.vue#L301-L308`, `src/views/set/branchSet.vue#L364-L384`, `src/views/set/branchSet.vue#L573-L586`）
- **边界/异常**：页面 data 中声明的 dialogVisible_delete（第 263 行）与 this.selectedRow（第 388 行赋值） → dialogVisible_delete 在模板中无任何 el-dialog 使用、也无赋值入口，属未绑定死代码；selectedRow 未在 data 中声明，赋值后不是响应式属性，仅供删除流程内部暂存，不参与渲染。（`src/views/set/branchSet.vue#L263`, `src/views/set/branchSet.vue#L388`）
- **边界/异常**：getRegionCode 依赖的 this.rankRegion → 本组件未声明 rankRegion，条件 item2.regionCode === this.rankRegion 恒不成立，该初始化方法实际不可达（no-op），regionCodeArr 保持空数组。（`src/views/set/branchSet.vue#L607-L620`）
- **边界/异常**：拖拽排序接口返回非 0，或落位时 isThrottled 仍为真（onMove 100ms 节流窗口内 / 上次落位后 3 秒内） → isThrottled 置位期间（onMove 100ms 节流窗口内，或上次落位后 3 秒内）再次落位会提示「操作过于频繁，请过3秒再试」并按快照回滚列表；接口 errno !== 0 时同样按快照回滚顺序，不刷新列表。（`src/utils/sortOrder.js#L82-L117`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：拖拽排序由 sortablejs 在真实 DOM tbody 上创建实例，handle 为 '.draggedSvg'；若表格尚未渲染出 tbody，initDraggableUtil 返回 null 且不绑定，是否可拖拽取决于运行时 DOM 时序与浏览器拖拽事件。（`src/views/set/branchSet.vue#L316-L323`, `src/utils/sortOrder.js#L39-L43`）
- **[other]**（`refId=None`）：requestList 的 300ms 防抖由 @/zpxhy/plugins 的 XhyUtils.debounce 实现（打包依赖，源码树内未展开），其前后沿触发细节以本页注释「用户停止输入 300ms 后才发起请求」为准；created 中把防抖函数直接赋回 this.requestList，属实例方法替换而非包装调用。（`src/views/set/branchSet.vue#L306-L307`, `src/common/index.js#L122-L124`）
