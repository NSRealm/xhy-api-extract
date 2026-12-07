# `/new/projectInvest` — 信息发布 > 项目地图

- **`pageId`**：`new__projectInvest` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/publish/projectInvest/projectInvest.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L634-L641`

## 一、页面概览

「项目地图」页（/new/projectInvest）位于左侧菜单「信息发布 -> 项目地图」，是协会项目（企业展示数据 type=3）的列表管理页，顶部展示项目数量并支持状态、分类、关键字三种筛选。页面进入后立即并发拉取项目列表与项目地图分类树，并在 mounted 中把表格 tbody 初始化为可拖拽排序（排序结果通过 /admin/companyShow/move 落库）。行内提供「编辑/审核」、「删除」、「上线/下线」，条件满足时提供「上轮播」，右上角另有「申请提示」（读写小程序项目地图的申请提示文案 adDesc，type=3）、「地图分类」跳转项目地图分类维护页与「代发布」跳转项目编辑页。列表与分类接口均需 Bearer Token 鉴权，菜单显隐由后端 res.path 动态重算，进入需登录且不受 meta.adminPerm 限制。

## 二、四层权限与入口约束

- **访问入口**：左侧导航「信息发布 -> 项目地图」进入（asyncRouterMap 子路由 projectInvest，fullPath /new/projectInvest，meta.title「项目地图」）；本页不读取任何 query / params 参数。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/projectInvest`） · 静态隐藏：`False`
- 本路由位于 asyncRouterMap，未设置静态隐藏（staticHidden: false），meta 仅声明 title「项目地图」，未配置 meta.adminPerm
- 左侧菜单显隐由 permission.js 的 getAddRoute 逐层重算：meta.adminPerm 为空时 child.meta.hidden = !checkPathExistence(role, route[i].path, path)，即后端 res.path 返回该路径时左侧菜单显示、未返回时隐藏（仅影响左侧导航展示，不影响路由注册）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 的 whiteList（'/printf'、'/certAutoForNode'、'/member-view-iframe'、'/audit-user-iframe'、'/subFormList'）内，进入前须通过登录态校验；缺少 shId / adminId / authorization 时会被重定向到 /login
- 登录后动态路由全量 router.addRoutes 注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 决策放行；本路由未配置 meta.adminPerm，因此后端菜单路径不会拦截 URL 直达（菜单路径只作用于第一层左侧导航显隐）

### 2.3 页内控件门控（`uiElementGuards`）
- 「上轮播」按钮仅在 v-if="scope.row.publishStatus && scope.row.auditStatus === 1"（该行已上线且审核通过）时渲染，其余行整列缺失该按钮
- 操作列首个按钮文案按行切换：scope.row.auditStatus === 0 显示「审核」，其余显示「编辑」
- 「删除」与上下线按钮常驻操作列；上下线按钮文案按行三元切换：scope.row.publishStatus 为真显示「下线」，为假显示「上线」
- 状态列按 auditStatus 分支渲染：=== 0 橙色「待审核」、=== -1 红色「已拒绝」，其余按 publishStatus 显示「已上线」或橙色「已下线」
- 分类下拉选项来自 classificationList（type=17 的项目地图分类），首项为字符串 value "0" 的「全部」，其余为 item.id / item.tagName，可 clearable

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：7 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 7 条后端接口契约，分属两个服务：xhy-api 6 条（GET /admin/chamberConfig/minaStyleConfig、POST /admin/chamberConfig/updateMinaStyleConfig、GET /admin/companyShow/list、GET /admin/classification/getList、POST /admin/companyShow/delete、POST /admin/companyShow/online），xhy-info-service 1 条（POST /admin/infoApp/homeSlide/add）；它们都由 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份。全局 Axios 封装在请求拦截器中注入 Authorization: Bearer <会话> 与 X-CONSOLE-VERSION，请求封装还会在参数缺失时自动补 shId（存在分会身份时补 branchId）并附加 MD5 签名（sign / signTimeStamp）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 中第一句调用 getCompantShowList()：组装 params {shId: this.$getShId(), page: this.page, size: this.size, keyword: this.keyword, type: 3}（type 3 = 项目地图），其中 `if (this.status !== -2) params.status = this.status;`、`if (Number(this.classificationId)) params.classificationId = this.classificationId;`，随后请求 /admin/companyShow/list。（覆盖 `callId`: new__projectInvest__c004__getCompantShowList）；结果：响应回调先同步调度 this.$nextTick 执行 this.$refs.Table.clearSelection()（回调在本轮同步代码之后运行，且该调度不区分 errno）；随后 errno !== 0 时提示 res.errmsg 并终止，list / total 保持上一次的值；成功时写入 list = res.data.list || []、total = res.data.total || 0，首屏渲染项目列表与「项目数量」。 （证据：`src/views/publish/projectInvest/projectInvest.vue#L129-L132`, `src/views/publish/projectInvest/projectInvest.vue#L206-L228`, `src/views/publish/projectInvest/projectInvest.vue#L116-L121`）
2. **[created]** 条件：无条件（与上一句之间没有 await，按源码顺序同步发起、异步并发完成） → created 中第二句调用 getClassificationList()：请求 params {shId: this.$getShId(), page: 1, size: 0, type: 17} 拉取项目地图分类（page 固定传 1、size 传 0、type 17 为项目地图分类域）。（覆盖 `callId`: new__projectInvest__c005__classificationList）；结果：errno !== 0 时提示 res.errmsg 并终止；否则 classificationList = res.data?.list || []，分类下拉填充完成。 （证据：`src/views/publish/projectInvest/projectInvest.vue#L129-L132`, `src/views/publish/projectInvest/projectInvest.vue#L241-L252`）
3. **[mounted]** 条件：无条件 → mounted 中调用 initializeSortable()，以 initDraggableUtil({context: this, apiMethod: updateCompanyShowSort, callback: this.getCompantShowList}) 找到 .el-table__body-wrapper tbody 并创建 Sortable 实例（handle: '.draggedSvg'，animation: 100，开启 3 秒节流）；表格首列的六点拖拽图标由共享组件 DraggedSvg 提供。；结果：项目列表获得行拖拽排序能力，拖动结束后由 updateCompanyShowSort 保存顺序并回调 getCompantShowList() 重新拉取列表。 （证据：`src/views/publish/projectInvest/projectInvest.vue#L33-L36`, `src/views/publish/projectInvest/projectInvest.vue#L133-L143`, `src/components/column/DraggedSvg.vue#L1-L19`, `src/utils/sortOrder.js#L39-L43`）

## 四、用户核心交互流

### 按状态、分类、关键字筛选项目列表（`flow_list_filter`）
- **触发入口**：`「状态筛选」下拉、分类下拉、项目名称输入框` / `@change="search"（状态）、@change="changeClassification"（分类）、@input="search"（关键字）`（`src/views/publish/projectInvest/projectInvest.vue#L6-L12`, `src/views/publish/projectInvest/projectInvest.vue#L16-L21`, `src/views/publish/projectInvest/projectInvest.vue#L24-L26`）
- **前置条件**：状态下拉选项：-2 全部、0 待审核、2 已上线、1 已下线、-1 已拒绝，默认 -2；分类下拉首项「全部」value 为字符串 "0"，classificationId 默认 '0'；项目名称输入框 maxlength=100，@input 即时触发
  1. 条件：仅在状态下拉 @change 触发时 → search()：先把 this.page 置 1，再调用 getCompantShowList()；请求里 `if (this.status !== -2) params.status = this.status;`，因此选「全部」（-2）时不上送 status 字段。 → 结果：按状态重取第 1 页列表并刷新「项目数量」。 （`src/views/publish/projectInvest/projectInvest.vue#L236-L239`, `src/views/publish/projectInvest/projectInvest.vue#L214-L214`）
  2. 条件：仅在分类下拉 @change 触发时 → changeClassification(val)：先把 this.classificationId 覆盖为 val、this.page 置 1，再调用 getCompantShowList()；请求里 `if (Number(this.classificationId)) params.classificationId = this.classificationId;`，选「全部」（"0"）时 Number("0") 为 0，同样不上送 classificationId。 → 结果：按项目地图分类过滤列表。 （`src/views/publish/projectInvest/projectInvest.vue#L200-L204`, `src/views/publish/projectInvest/projectInvest.vue#L215-L215`）
  3. 条件：仅在关键字输入 @input 触发时 → search() 同样先把 this.page 置 1，再调用 getCompantShowList()，keyword 作为 params.keyword 参与后端过滤。 → 结果：按项目名称关键字过滤列表。 （`src/views/publish/projectInvest/projectInvest.vue#L24-L26`, `src/views/publish/projectInvest/projectInvest.vue#L206-L213`）
  4. 条件：无条件（getCompantShowList 的响应处理） → 无论 errno 都先同步调度 this.$nextTick 执行 this.$refs.Table.clearSelection()（回调在本轮同步代码之后运行），随后 errno !== 0 只提示 res.errmsg 并终止、list/total 不变；成功时 list = res.data.list || []、total = res.data.total || 0。 → 结果：调度 clearSelection（本表没有 selection 列，勾选态本就为空）并按最新条件渲染列表与总数。 （`src/views/publish/projectInvest/projectInvest.vue#L217-L227`）

### 翻页与切换每页条数（`flow_pagination`）
- **触发入口**：`分页条 el-pagination（layout="total, sizes, prev, pager, next"）` / `@size-change="handleSizeChange"、@current-change="getCompantShowList"`（`src/views/publish/projectInvest/projectInvest.vue#L74-L76`）
- **前置条件**：分页条绑定 :current-page.sync="page"、:page-size="size"、:total="total"，page 默认 1、size 默认 10
  1. 条件：仅在用户切换每页条数（size-change）时 → handleSizeChange(val)：this.page 置 1、this.size 置为 val，再调用 getCompantShowList()。 → 结果：按新的页大小重取第 1 页数据。 （`src/views/publish/projectInvest/projectInvest.vue#L230-L234`）
  2. 条件：仅在用户点击页码（current-change）时 → 直接以 .sync 更新后的 page 值调用 getCompantShowList()，不重置 page 与 size。 → 结果：加载对应页的项目数据。 （`src/views/publish/projectInvest/projectInvest.vue#L74-L76`, `src/views/publish/projectInvest/projectInvest.vue#L206-L217`）

### 编辑或审核某个项目（`flow_edit_project`）
- **触发入口**：`操作列「审核」/「编辑」（{{ scope.row.auditStatus === 0 ? '审核' : '编辑' }}）` / `@click="update(scope.row)"`（`src/views/publish/projectInvest/projectInvest.vue#L60-L62`）
- **前置条件**：按钮文案随行状态切换：auditStatus === 0 显示「审核」，其余显示「编辑」；两个文案共用同一 update(row) 处理函数
  1. 条件：无条件 → update(row) 执行 this.$router.push({path: '/new/projectInvestDetail', query: {id: row.id}})，本页不发起任何写请求，直接进入项目编辑页的编辑/审核态。 → 结果：跳转到项目编辑页并携带 id，目标页据此回填详情并在 auditStatus === 0 时展示「批准」「拒绝」。 （`src/views/publish/projectInvest/projectInvest.vue#L268-L273`）

### 代发布新项目（`flow_create_project`）
- **触发入口**：`「代发布」` / `@click="add()"`（`src/views/publish/projectInvest/projectInvest.vue#L29`）
- **前置条件**：按钮常驻右上角，带 el-icon-plus 图标、type="success"
  1. 条件：无条件 → add() 执行 this.$router.push({path: '/new/projectInvestDetail'})，不携带 query.id，目标页因为取不到 id 而进入新增态。 → 结果：跳转到项目编辑页新增项目。 （`src/views/publish/projectInvest/projectInvest.vue#L275-L277`）

### 进入项目地图分类维护（`flow_jump_to_tag`）
- **触发入口**：`「地图分类」` / `@click="jumpToTag()"`（`src/views/publish/projectInvest/projectInvest.vue#L28`）
- **前置条件**：按钮常驻顶部工具条，无行级前置条件
  1. 条件：无条件 → jumpToTag() 执行 this.$router.push({path: '/new/projectInvestTag'})，跳转到项目地图分类维护页（分类列表用到的 type=17 分类即在该页维护）。 → 结果：离开本页进入项目地图分类维护页。 （`src/views/publish/projectInvest/projectInvest.vue#L194-L198`）

### 删除项目（`flow_delete`）
- **触发入口**：`操作列「删除」` / `@click="del(scope.row)"`（`src/views/publish/projectInvest/projectInvest.vue#L63`）
- **前置条件**：点击后必须先通过 $confirm('您确定要删除吗？删除后关联数据会丢失且不可恢复，请谨慎操作！', '提示', {type: 'warning'}) 二次确认
  1. 条件：仅在用户在确认框中点确定时 → del(row) 中 await this.$confirm(...)；点取消或关闭则 Promise 抛出，后续代码不执行。 → 结果：确认通过，进入删除请求。 （`src/views/publish/projectInvest/projectInvest.vue#L254-L255`）
  2. 条件：无条件（确认之后） → await compantShowDelete({id: row.id}) 请求 /admin/companyShow/delete，按 res.errno === 0 ? 'success' : 'warning' 提示 res.errmsg；仅当 res.errno === 0 时再调用 getCompantShowList() 刷新列表。（`callId`: new__projectInvest__c006__compantShowDelete） → 结果：项目被删除，成功时列表与「项目数量」重新拉取。 （`src/views/publish/projectInvest/projectInvest.vue#L256-L258`）

### 项目上线或下线（`flow_online_offline`）
- **触发入口**：`操作列「上线」/「下线」（{{ scope.row.publishStatus ? "下线" : "上线" }}）` / `@click="online(scope.row)"`（`src/views/publish/projectInvest/projectInvest.vue#L64-L66`）
- **前置条件**：按钮文案按行 publishStatus 反向取值：已上线显示「下线」，已下线显示「上线」；点击后必须先通过 $confirm(`您确定要${row.publishStatus ? '下线' : '上线'}吗？`, '提示', {type: 'warning'}) 二次确认
  1. 条件：仅在用户在确认框中点确定时 → online(row) 中 await this.$confirm(...)，确认文案随行的 publishStatus 动态取「下线」或「上线」。 → 结果：确认通过，进入上下线请求。 （`src/views/publish/projectInvest/projectInvest.vue#L261-L262`）
  2. 条件：无条件（确认之后） → await compantShowOnline({id: row.id, publishStatus: row.publishStatus ^ 1}) 请求 /admin/companyShow/online——目标状态用按位异或 1 对当前值取反（0 与 1 互换）；按 res.errno === 0 ? 'success' : 'warning' 提示 res.errmsg，成功后调用 getCompantShowList() 刷新。（`callId`: new__projectInvest__c007__compantShowOnline） → 结果：项目发布状态翻转，成功时列表状态列随之更新。 （`src/views/publish/projectInvest/projectInvest.vue#L263-L265`）

### 把项目加为首页轮播（`flow_slide_up`）
- **触发入口**：`操作列「上轮播」` / `@click="slideUp(scope.row)"，渲染条件 v-if="scope.row.publishStatus && scope.row.auditStatus === 1"`（`src/views/publish/projectInvest/projectInvest.vue#L67-L69`）
- **前置条件**：仅当 scope.row.publishStatus 为真且 scope.row.auditStatus === 1（已上线且审核通过）时按钮才渲染；点击后必须通过 $confirm('您确定要该项目添加至轮播吗？添加后请在轮播列表进行下一步操作，请谨慎操作！', '提示', {type: 'warning'}) 二次确认
  1. 条件：仅在 row.id 非空时（方法首行 `if (!row.id) return`） → slideUp(row) 先 await this.$confirm(...) 弹出二次确认；row.id 为空则在弹确认框之前就已返回。 → 结果：确认通过，进入轮播写入请求。 （`src/views/publish/projectInvest/projectInvest.vue#L167-L172`）
  2. 条件：无条件（确认之后） → 组装 params：articleId = row.id、infoType = 2、slideType = 0、parentSn = Math.floor(row.categorySn / 100)、publishStatus = 1、shId = this.$getShId()、slideImg = row.thumbImg、slideTitle = row.companyName、wxPath = row.appId，随后 addHomeSlide(params) 请求 /admin/infoApp/homeSlide/add；errno === 0 提示「操作成功」，否则提示 res.errmsg。（`callId`: new__projectInvest__c003__addHomeSlide） → 结果：该项目被写入首页轮播数据，后续需到轮播列表继续操作。 （`src/views/publish/projectInvest/projectInvest.vue#L173-L191`）

### 查看并保存项目地图的申请提示文案（`flow_ad_desc`）
- **触发入口**：`「申请提示」` / `@click="adDesc()"`（`src/views/publish/projectInvest/projectInvest.vue#L27`）
- **前置条件**：弹窗 el-dialog title「申请提示」，:close-on-click-modal="false"，正文为 maxlength=500、:autosize="{ minRows: 2, maxRows: 10}" 的 textarea；「确 定」按钮带 v-prevent-re-click 防连点，「取 消」为模板内联 adVis = false
  1. 条件：无条件（点击「申请提示」打开弹窗） → adDesc() 调用 minaStyleConfig({shId: this.$getShId()}) 请求 /admin/chamberConfig/minaStyleConfig；errno !== 0 时提示 res.errmsg 并终止，否则 this.adDescMsg = res.data.adDesc || ''、this.adVis = true 打开弹窗。（`callId`: new__projectInvest__c001__minaStyleConfig） → 结果：弹窗打开并回填小程序端已配置的申请提示文案。 （`src/views/publish/projectInvest/projectInvest.vue#L144-L153`, `src/views/publish/projectInvest/projectInvest.vue#L78-L86`）
  2. 条件：仅在弹窗内点击「确 定」时 → saveAd() 组装 {adDesc: this.adDescMsg, shId: this.$getShId(), type: 3}（type 3 = 项目地图）调用 updateMinaStyleConfig(params) 请求 /admin/chamberConfig/updateMinaStyleConfig；按 res.errno === 0 ? 'success' : 'warning' 提示 res.errmsg，成功时 this.adVis = false 关闭弹窗（失败时弹窗保持打开以便重试）。（`callId`: new__projectInvest__c002__updateMinaStyleConfig） → 结果：项目地图的申请提示文案保存到后端。 （`src/views/publish/projectInvest/projectInvest.vue#L155-L165`, `src/views/publish/projectInvest/projectInvest.vue#L88-L91`）
  3. 条件：仅在弹窗内点击「取 消」时 → 模板内联 adVis = false 仅关闭弹窗，不发起任何请求，未保存的编辑内容被丢弃。 → 结果：关闭弹窗并放弃修改。 （`src/views/publish/projectInvest/projectInvest.vue#L89`）

### 拖拽调整项目展示顺序（`flow_drag_sort`）
- **触发入口**：`表格首列拖拽手柄（DraggedSvg 六点图标，style="cursor: move;"）` / `mounted → initializeSortable() → Sortable.create(tbody, {handle: '.draggedSvg'}) → onEnd → apiMethod = updateCompanyShowSort`（`src/views/publish/projectInvest/projectInvest.vue#L33-L36`, `src/views/publish/projectInvest/projectInvest.vue#L137-L143`, `src/components/column/DraggedSvg.vue#L1-L19`, `src/utils/sortOrder.js#L75-L78`）
- **前置条件**：Sortable 绑定在 .el-table__body-wrapper tbody 上，handle 限定为 .draggedSvg，enableThrottle 默认开启（3 秒）；拖动结束 oldIndex === newIndex 时视为未变化，不发请求
  1. 条件：仅在拖动产生顺序变化（oldIndex !== newIndex）时 → onEnd 取 newItem.sortOrder 作为新序号，调用 apiMethod（即 updateCompanyShowSort）传 {shId: context.$getShId(), id: getId(oldItem), sortOrder: newSortOrder}，对应 POST /admin/companyShow/move。 → 结果：项目新的展示顺序被持久化。 （`src/utils/sortOrder.js#L93-L104`）
  2. 条件：仅在 enableThrottle 且 isThrottled 为真时（上一笔排序落库后 3 秒锁未解除，或本次拖动的 onMove 100ms 节流窗口尚未结束——两者共用同一个 isThrottled 标志） → 提示「操作过于频繁，请过3秒再试」，并把 context.list 还原成拖动前的深拷贝快照，不发起请求。 → 结果：被节流拦截的拖动结果自动回滚。 （`src/utils/sortOrder.js#L83-L91`）
  3. 条件：排序接口返回后（按 errno 分支） → errno === 0 时提示 res.errmsg 并回调 callback（即本页 getCompantShowList）重新拉取列表；errno !== 0 时提示 res.errmsg 并把列表回滚为拖动前的快照；异常时仅 console.error('排序操作失败:', err)。 → 结果：成功则按后端排序重新渲染列表，失败则回滚本地顺序。 （`src/utils/sortOrder.js#L104-L117`, `src/views/publish/projectInvest/projectInvest.vue#L137-L143`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `new__projectInvest__c001__minaStyleConfig` | 申请提示 | `GET /admin/chamberConfig/minaStyleConfig` | `f7291420f7fccfe2f37fb4224aef8f387adfc9f7de5173949aae0f7f827eab6c` | - | `src/views/publish/projectInvest/projectInvest.vue#L145-L147` |
| `new__projectInvest__c002__updateMinaStyleConfig` | 确 定 | `POST /admin/chamberConfig/updateMinaStyleConfig` | `3d11114767813235b08454a4eadf7fc664aef8c24d9f6661de78a67afb4b5ae9` | - | `src/views/publish/projectInvest/projectInvest.vue#L161` |
| `new__projectInvest__c003__addHomeSlide` | 上轮播 | `POST /admin/infoApp/homeSlide/add` | `9031d33138f122426fc4504a7078925fa70f6b153e84cb6ae50b2d88b99f7b4e` | if (!row.id) return; | `src/views/publish/projectInvest/projectInvest.vue#L185` |
| `new__projectInvest__c004__getCompantShowList` | getCompantShowList | `GET /admin/companyShow/list` | `71e6d1cb125685e6c7d3ecd900511dee8737f5db46e309d3d9bffaf6366a4ac9` | - | `src/views/publish/projectInvest/projectInvest.vue#L217` |
| `new__projectInvest__c005__classificationList` | getClassificationList | `GET /admin/classification/getList` | `965f01305ce57eca1eed12ea263c3adaeace41e3e5ee142ae1e3a17804b2c62b` | - | `src/views/publish/projectInvest/projectInvest.vue#L248` |
| `new__projectInvest__c006__compantShowDelete` | 删除 | `POST /admin/companyShow/delete` | `b7954ad92d868d7a46f066e003e24538462c73342588bffeb3b5363872ba35ae` | - | `src/views/publish/projectInvest/projectInvest.vue#L256` |
| `new__projectInvest__c007__compantShowOnline` | {{ scope.row.publishStatus ? "下线" : "上线" }} | `POST /admin/companyShow/online` | `2eee8088c5e54683aa035450531e6d6a347be7406437cf5f11a20d9403ef1ea4` | - | `src/views/publish/projectInvest/projectInvest.vue#L263` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `new__projectInvest__c001__minaStyleConfig` | `data.adDesc` | `adDesc` | 是 | - | `src/views/publish/projectInvest/projectInvest.vue#L150` |
| `new__projectInvest__c004__getCompantShowList` | `data.list` | `list` | 是 | - | `src/views/publish/projectInvest/projectInvest.vue#L225` |
| `new__projectInvest__c004__getCompantShowList` | `data.total` | `total` | 是 | - | `src/views/publish/projectInvest/projectInvest.vue#L226` |
| `new__projectInvest__c005__classificationList` | `data.list` | `list` | 是 | - | `src/views/publish/projectInvest/projectInvest.vue#L250` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__column__DraggedSvg`（`src/components/column/DraggedSvg.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `push` → `new__projectInvestTag`（参数：无，`src/views/publish/projectInvest/projectInvest.vue#L195-L197`）
  - `push` → `new__projectInvestDetail`（参数：id，`src/views/publish/projectInvest/projectInvest.vue#L269-L272`）
  - `push` → `new__projectInvestDetail`（参数：无，`src/views/publish/projectInvest/projectInvest.vue#L276`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__column__DraggedSvg`：表格第一列（宽度 30）渲染 DraggedSvg 六点拖拽图标，作为 Sortable 的 handle: '.draggedSvg'，是本页行排序的唯一交互入口。（`src/views/publish/projectInvest/projectInvest.vue#L33-L36`, `src/components/column/DraggedSvg.vue#L1-L19`）
- **[api_mutation]** `/admin/companyShow/move`：拖拽结束后通过 src/api/sortOrder.js#updateCompanyShowSort 提交 {shId, id, sortOrder} 保存新的项目展示顺序。（`src/api/sortOrder.js#L11-L13`, `src/utils/sortOrder.js#L98-L104`, `src/views/publish/projectInvest/projectInvest.vue#L137-L143`）
- **[route_navigation]** `new__projectInvestDetail (/new/projectInvestDetail)`：两处出口均 push 到项目编辑页：操作列「编辑/审核」的 update(row) 携带 query.id；右上角「代发布」的 add() 不携带 query.id，进入新增态。（`src/views/publish/projectInvest/projectInvest.vue#L268-L277`）
- **[route_navigation]** `new__projectInvestTag (/new/projectInvestTag)`：「地图分类」按钮的 jumpToTag() 跳出本页，进入项目地图分类维护页。（`src/views/publish/projectInvest/projectInvest.vue#L194-L198`）
- **[other]** `element-ui $confirm / $message`：删除、上线/下线、上轮播三个写操作都必须先过 $confirm 二次确认，确认回调后才发请求；删除与上下线用 $message[res.errno === 0 ? 'success' : 'warning'](res.errmsg) 反馈，上轮播成功时固定提示「操作成功」、失败才提示 res.errmsg；列表、分类、申请提示的读取接口成功分支无提示、失败时只 warning(res.errmsg)。（`src/views/publish/projectInvest/projectInvest.vue#L254-L265`）

- **边界/异常**：getCompantShowList 返回 errno !== 0 → 先同步调度 $nextTick 中的 Table.clearSelection()（回调在本轮同步代码之后运行），再提示 res.errmsg 并 return，list / total 保持上一次的值（不会清空表格）。（`src/views/publish/projectInvest/projectInvest.vue#L217-L226`）
- **边界/异常**：状态选「全部」（-2）或分类选「全部」（字符串 "0"） → params 中不携带 status 与 classificationId（`this.status !== -2` 与 `Number(this.classificationId)` 双重判断），后端按不过滤处理。（`src/views/publish/projectInvest/projectInvest.vue#L214-L215`）
- **边界/异常**：「上轮播」点击时 row.id 为空 → slideUp 首行 `if (!row.id) return` 直接返回，既不弹确认框也不发 /admin/infoApp/homeSlide/add 请求。（`src/views/publish/projectInvest/projectInvest.vue#L167-L168`）
- **边界/异常**：slideUp 时行数据缺少 categorySn → parentSn = Math.floor(row.categorySn / 100) 得到 NaN，仍会随 addHomeSlide 上送，轮播父级归属需由后端兜底判断。（`src/views/publish/projectInvest/projectInvest.vue#L177`）
- **边界/异常**：getClassificationList 返回 errno !== 0 → 提示 res.errmsg 后 return，classificationList 保持为空数组，分类下拉只剩在模板中硬编码的「全部」项。（`src/views/publish/projectInvest/projectInvest.vue#L248-L251`）
- **边界/异常**：mounted 时页面中尚无 .el-table__body-wrapper tbody 节点 → initDraggableUtil 打印 console.error('Element not found for selector: .el-table__body-wrapper tbody') 并返回 null，拖拽排序不可用，但列表浏览与其它按钮不受影响。（`src/utils/sortOrder.js#L39-L43`）
- **边界/异常**：方法 renderTime(date)（脚本中定义的日期格式化函数） → 模板未绑定、无入口、不可达：所有列直接以 el-table-column 的 prop 渲染，没有任何位置调用 renderTime，属于死代码。（`src/views/publish/projectInvest/projectInvest.vue#L279-L285`, `src/views/publish/projectInvest/projectInvest.vue#L37-L57`）
- **边界/异常**：脚本从 @/api/companyShow.js 导入了 compantShowMove → 模板与脚本均未调用该函数（行排序统一走 @/api/sortOrder.js 的 updateCompanyShowSort），属于未使用的导入，不产生任何请求。（`src/views/publish/projectInvest/projectInvest.vue#L98-L98`, `src/views/publish/projectInvest/projectInvest.vue#L137-L143`, `src/api/companyShow.js#L18-L21`）
- **边界/异常**：接口在 HTTP/网络层被 reject（区别于业务响应 errno !== 0） → getCompantShowList、getClassificationList、adDesc、saveAd、slideUp 都只挂 .then 没有 .catch：请求被拒绝时业务回调不执行（列表不刷新、分类不填充、「申请提示」弹窗不打开且保存后不关闭、上轮播无成功提示），返回的 Promise 没有业务捕获（全局 axios 拦截器另有统一错误提示）；del / online 用 await 且无 try/catch，异常时跳过 errno 提示与列表刷新。（`src/views/publish/projectInvest/projectInvest.vue#L144-L165`, `src/views/publish/projectInvest/projectInvest.vue#L217-L227`, `src/views/publish/projectInvest/projectInvest.vue#L248-L265`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：行拖拽排序由 src/utils/sortOrder.js#initDraggableUtil（Sortable.js）与共享组件 DraggedSvg 组合实现，排序接口 updateCompanyShowSort 的调用点位于工具函数内部，未进入本页契约 apiCalls，其请求/响应字段仅按本页传入的 {shId, id, sortOrder} 与 res.errno / res.errmsg 描述。（`src/views/publish/projectInvest/projectInvest.vue#L137-L143`, `src/utils/sortOrder.js#L93-L117`）
- **[runtime_dependent]**（`refId=None`）：列表行的 auditStatus / publishStatus 取值域由后端决定：模板按 auditStatus === 0、auditStatus === -1 与「其余」三分支渲染状态文字，「上轮播」按钮则依赖 publishStatus 与 auditStatus === 1 同时成立，实际可见性取决于这两个字段的后端取值。（`src/views/publish/projectInvest/projectInvest.vue#L50-L57`, `src/views/publish/projectInvest/projectInvest.vue#L67-L69`）
