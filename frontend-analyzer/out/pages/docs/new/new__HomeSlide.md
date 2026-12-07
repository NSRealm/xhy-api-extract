# `/new/HomeSlide` — 信息发布 > 首页轮播

- **`pageId`**：`new__HomeSlide` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/publish/slide/homeSlide.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L439-L447`

## 一、页面概览

「首页轮播」页（/new/HomeSlide）位于左侧「信息发布 -> 首页轮播」，按轮播平台（0 小程序首页 / 1 官网首页 / 2 小程序活动）管理轮播图：顶部展示「轮播上线：uplineCount/count」，小程序首页平台额外提供「小程序轮播显示标题」开关与「最多展示 N 条轮播」配置，表格支持新增/编辑（跳转 new__HomeSlideEdit）、删除、上线/下线与拖拽排序。左侧菜单显隐由后端 res.path 重算 meta.hidden 决定，不限制已登录管理员 URL 直达。首屏在 created 中先查 /admin/chamberConfig/minaStyleConfig 回填标题开关与条数，再按 slideType 拉 /admin/infoApp/homeSlide/list（page=1、limit=1000 不分页），mounted 再初始化以 DraggedSvg 为手柄的 Sortable。

## 二、四层权限与入口约束

- **访问入口**：左侧导航「信息发布 -> 首页轮播」进入 /new/HomeSlide；该路由是 /new 父路由（component: Home）的二级子路由，也可由已登录管理员在地址栏直接访问。
- **URL 参数**：slideType=轮播平台（0 小程序首页 / 1 官网首页 / 2 小程序活动），来自 $route.query.slideType，缺省回退 Vuex state.selectedHsmItem.slideType，再缺省为 0

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/HomeSlide`） · 静态隐藏：`False`
- 静态路由表里该路由只声明了 meta.title「首页轮播」与 meta.icon 'sign'，没有 meta.hidden、也没有 meta.adminPerm
- 该路由未配置 meta.adminPerm，permission.js 第 42–44 行 getAddRoute 用 !checkPathExistence(role, '/new', '/new/HomeSlide') 重新赋值 child.meta.hidden：后端菜单接口返回该路径时左侧导航显示，未返回时隐藏；这一层只影响左侧菜单显隐

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 免登录白名单内：permission.js 第 158 行 whiteList.includes(to.path) 对本路由不成立，缺少 shId/adminId/authorization 时统一 next({ path: '/login' })
- 登录后 loadChamberRoutes 依据后端菜单全量 router.addRoutes 注册动态路由，beforeEach 只在 to.matched 命中 meta.adminPerm 且管理员级别不足时改道 /dashboard/home；本路由没有 meta.adminPerm，因此不存在按管理员级别拦截 URL 直达的规则

### 2.3 页内控件门控（`uiElementGuards`）
- 「小程序轮播显示标题」复选块与「最多展示 N 条轮播」配置块整体包在 <template v-if="slideType === 0"> 中：只有小程序首页平台可见，切到官网首页/小程序活动时整块不渲染
- 「最多展示」区块内 el-input 与文本按钮互斥：showSlideNumEdit 为 true 时渲染 el-input（type="number"、:max="20"、v-focus、@blur=changeHomeSlideNum），否则渲染可点击的 {{homeSlideNum}} 文本按钮
- 行内「下线/上线」按钮文案随数据变化：{{ scope.row.publishStatus === 1 ? "下线" : "上线" }}
- 状态列「已上线/未上线」由 scope.row.publishStatus === 1 判定，未上线时文字为橙色
- 「编辑」「删除」「上下线」三个行内按钮均无额外 v-if，任意行都可见（删除与上下线各自带二次确认）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联 5 条后端接口契约（xhy-api 2 条：minaStyleConfig、updateMinaStyleConfig；xhy-info-service 3 条：homeSlide/list、homeSlide/{id}/delete、homeSlide/online），共 6 个调用点（updateMinaStyleConfig 在「显示标题」与「轮播条数」两处各调用一次），均受 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；全局 Axios 自动注入 shId/branchId 并附加 MD5 签名（sign 与 signTimeStamp）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（调用未 await，与第 2 步的列表请求按源码顺序同步发起、异步并发完成） → created 中先取 Vuex state.selectedHsmItem 与 $route.query.slideType 作为后续兜底，紧接着调用 getShowSliceTitleStatus()：minaStyleConfig({ shId: this.$getShId() }) → GET /admin/chamberConfig/minaStyleConfig，成功后回填 this.showSliceTitle = res.showSliceTitle || false 与 this.homeSlideNum = res.homeSlideNum || ''。（覆盖 `callId`: new__HomeSlide__c001__minaStyleConfig）；结果：小程序轮播标题开关状态与「最多展示 N 条轮播」的当前数值被填充；errno !== 0 时只 warning(res.errmsg) 并 return，两个字段保持初始值（showSliceTitle=false、homeSlideNum=''）。 （证据：`src/views/publish/slide/homeSlide.vue#L130-L137`, `src/views/publish/slide/homeSlide.vue#L152-L159`）
2. **[created]** 条件：无条件 → 随后执行 this.slideType = Number(slideType || item.slideType || 0)（query 优先 → Vuex 兜底 → 0），并调用 requestList()：homeSlideList({ shId: this.$getShId(), page: 1, limit: 1000, slideType: this.slideType }) → GET /admin/infoApp/homeSlide/list。（覆盖 `callId`: new__HomeSlide__c005__homeSlideList）；结果：一次取回该平台全部轮播（limit 1000，无分页），逐行补 index 后写入 tableData，并回填 count = res.count、uplineCount = res.onlineCount、nextMaxSort；$nextTick 中调用 $refs.Table.clearSelection()——但该表只配置了 highlight-current-row、没有 selection 列，这次调用不会清掉当前行高亮，实际无可观察效果。 （证据：`src/views/publish/slide/homeSlide.vue#L135-L136`, `src/views/publish/slide/homeSlide.vue#L199-L226`）
3. **[mounted]** 条件：无条件 → mounted 中调用 initializeSortable()，用 initDraggableUtil 在 .el-table__body-wrapper tbody 上创建 Sortable（handle 固定为 '.draggedSvg'，listName 'tableData'，apiMethod = updateHomeSlideSort，getId 取默认 item => item.id，callback = this.requestList）。；结果：表格首列 DraggedSvg 成为唯一拖拽手柄，拖拽落点确定后调用 POST /admin/infoApp/homeSlide/move 并回调 requestList 刷新列表。 （证据：`src/views/publish/slide/homeSlide.vue#L138-L140`, `src/views/publish/slide/homeSlide.vue#L143-L150`, `src/utils/sortOrder.js#L75-L104`）

## 四、用户核心交互流

### 切换轮播平台（`flow_switch_slide_platform`）
- **触发入口**：`请选择轮播平台（小程序首页 / 官网首页 / 小程序活动）` / `@change="_search"`（`src/views/publish/slide/homeSlide.vue#L6-L11`）
- **前置条件**：无（下拉框始终渲染）
  1. 条件：无条件 → _search() 只调用 requestList()，按新的 this.slideType 重新请求 GET /admin/infoApp/homeSlide/list（page=1、limit=1000、slideType 为新平台值）。（`callId`: new__HomeSlide__c005__homeSlideList） → 结果：表格切换为该平台的轮播列表，count/uplineCount 同步刷新；同时 v-if="slideType === 0" 使标题开关与条数配置块只在切回小程序首页时出现。 （`src/views/publish/slide/homeSlide.vue#L188-L190`, `src/views/publish/slide/homeSlide.vue#L199-L226`）

### 开关小程序轮播标题显示（`flow_toggle_show_slice_title`）
- **触发入口**：`小程序轮播显示标题` / `@change="changeShowSliceTitle"`（`src/views/publish/slide/homeSlide.vue#L13-L16`）
- **前置条件**：仅在 slideType === 0（小程序首页）时渲染该复选块；初始勾选状态来自 minaStyleConfig 返回的 showSliceTitle
  1. 条件：无条件 → changeShowSliceTitle(val) 以 { shId: this.$getShId(), showSliceTitle: val } 调用 updateMinaStyleConfig → POST /admin/chamberConfig/updateMinaStyleConfig（api 层用 http.json，application/json 提交）。（`callId`: new__HomeSlide__c002__updateMinaStyleConfig） → 结果：以 $message[res.errno === 0 ? 'success' : 'warning'](res.errmsg) 提示；前端不回滚勾选状态，重新进入页面时以接口返回值重新回填。 （`src/views/publish/slide/homeSlide.vue#L162-L169`, `src/api/chamber.js#L195-L197`）

### 设置小程序首页最多展示的轮播条数（`flow_set_home_slide_num`）
- **触发入口**：`「最多展示 {{homeSlideNum}} 条轮播」中的数字文本按钮` / `@click="showSlideNumEdit = true"`（`src/views/publish/slide/homeSlide.vue#L17-L21`）
- **前置条件**：仅在 slideType === 0（小程序首页）时渲染该配置块；showSlideNumEdit 为 false 时才显示文本按钮
  1. 条件：无条件 → 点击 {{homeSlideNum}} 文本把 showSlideNumEdit 置 true，同一位置换成 el-input（v-model.trim="homeSlideNum"、type="number"、:max="20"、v-focus）。 → 结果：条数进入就地编辑态并自动聚焦。 （`src/views/publish/slide/homeSlide.vue#L17-L21`）
  2. 条件：输入框失焦（@blur="changeHomeSlideNum"） → changeHomeSlideNum() 先 if (!this.$positiveInteger(val)) return this.$message.warning("请输入正确的数量！")；再 if (val > 20) { this.homeSlideNum = 20; return this.$message.warning("最多设置为20条！") }；两项都通过后才把 showSlideNumEdit 置 false，并以 { shId: this.$getShId(), homeSlideNum: val } 调用 updateMinaStyleConfig → POST /admin/chamberConfig/updateMinaStyleConfig。（`callId`: new__HomeSlide__c003__updateMinaStyleConfig） → 结果：合法条数保存成功并提示服务端 errmsg，编辑态关闭；校验失败时提示文案保留编辑态，不发请求。 （`src/views/publish/slide/homeSlide.vue#L172-L186`）

### 新增轮播（跳转编辑首页轮播页）（`flow_add_home_slide`）
- **触发入口**：`添加轮播` / `@click="popupDialog_add()"`（`src/views/publish/slide/homeSlide.vue#L26`）
- **前置条件**：无（按钮始终渲染）
  1. 条件：无条件 → popupDialog_add() 直接 $router.push({ path: '/new/HomeSlideEdit', query: { slideType: this.slideType } })，把当前平台带给新增页。 → 结果：进入 new__HomeSlideEdit 的新增态，目标页按 query.slideType 预置轮播平台。 （`src/views/publish/slide/homeSlide.vue#L239-L244`）

### 编辑已有轮播（`flow_modify_home_slide`）
- **触发入口**：`编辑` / `@click="popupDialog_modify(scope.row)"`（`src/views/publish/slide/homeSlide.vue#L67`）
- **前置条件**：行数据由 scope.row 传入，无额外条件
  1. 条件：仅在 row 为真值时（模板始终传入 scope.row） → popupDialog_modify(row) 执行 $router.push({ path: '/new/HomeSlideEdit', query: { id: row.id, wxPath: row.wxPath, slideType: row.slideType } })。 → 结果：进入 new__HomeSlideEdit 的编辑态，携带轮播 ID、公众号路径 wxPath 与该行所属平台。 （`src/views/publish/slide/homeSlide.vue#L246-L253`）

### 删除轮播（`flow_delete_home_slide`）
- **触发入口**：`删除` / `@click.stop="popupDialog_delete(scope.row)"`（`src/views/publish/slide/homeSlide.vue#L68`）
- **前置条件**：必须通过 Element $confirm 二次确认（center、closeOnClickModal: false，确认按钮「确 定」、取消按钮「取 消」）
  1. 条件：仅在 row 为真值时 → popupDialog_delete(row) 先记录 this.id = row.id，再把 deleteMsgTemplate 的 %CATEGORY% 替换为 row.slideTitle、%TYPE% 替换为 row.slideType ? '官网' : '小程序'，然后用 $confirm 弹出「删除」确认框。 → 结果：弹出带轮播标题与平台名的删除确认文案；取消时 .catch(() => {}) 静默吞掉，不发请求。 （`src/views/publish/slide/homeSlide.vue#L255-L272`, `src/views/publish/slide/homeSlide.vue#L100`）
  2. 条件：在确认框中点击「确 定」 → requestDelete(row.id) → homeSlideDelete({ shId: this.$getShId() }, id)，即 POST /admin/infoApp/homeSlide/{id}/delete（id 由 api 层拼进路径模板）。（`callId`: new__HomeSlide__c004__homeSlideDelete） → 结果：以 $message[res.errno === 0 ? 'success' : 'warning'](res.errmsg) 提示；errno === 0 时 requestList() 重拉列表，被删轮播立即消失。 （`src/views/publish/slide/homeSlide.vue#L192-L197`, `src/api/new.js#L289-L291`）

### 轮播上线 / 下线（`flow_toggle_home_slide_status`）
- **触发入口**：`「下线」/「上线」（按 scope.row.publishStatus === 1 ? "下线" : "上线" 动态显示）` / `@click="popupDialog_offline(scope.row)"`（`src/views/publish/slide/homeSlide.vue#L69-L71`）
- **前置条件**：行的 publishStatus 决定走下线还是上线分支；必须通过 $confirm 二次确认
  1. 条件：仅在 row.publishStatus === 1 时（下线分支） → 用 offlineMsgTemplate 生成 offlineMsg（%CATEGORY% 换成 slideTitle、%TYPE% 换成 row.slideType ? '官网' : '小程序'）并 $confirm 弹出，确认后调用 this.stateChange({ id: row.id, publishStatus: 0 })。 → 结果：确认后进入统一的上/下线请求步骤；取消时静默不处理。 （`src/views/publish/slide/homeSlide.vue#L274-L288`）
  2. 条件：仅在 row.publishStatus !== 1 时（上线分支） → 用 onlineMsgTemplate 生成 onlineMsg 并 $confirm 弹出，确认后调用 this.stateChange({ id: row.id, publishStatus: 1 })。 → 结果：确认后进入统一的上/下线请求步骤。 （`src/views/publish/slide/homeSlide.vue#L289-L303`）
  3. 条件：无条件（stateChange 被调用时） → stateChange({ id, publishStatus }) 以 { id: id, publishStatus: publishStatus } 调用 homeSlideOnline → POST /admin/infoApp/homeSlide/online（未显式传 shId，由全局 Axios handleCommonParams 自动注入）。（`callId`: new__HomeSlide__c006__homeSlideOnline） → 结果：以 $message[res.errno === 0 ? 'success' : 'warning'](res.errmsg) 提示；errno === 0 时 requestList() 刷新状态列与顶部「轮播上线」计数。 （`src/views/publish/slide/homeSlide.vue#L228-L236`, `src/api/new.js#L307-L309`）

### 拖拽手柄调整轮播顺序（`flow_drag_sort`）
- **触发入口**：`表格首列拖拽手柄（DraggedSvg，内部 class 为 draggedSvg）` / `Sortable onEnd（handle: '.draggedSvg'）`（`src/views/publish/slide/homeSlide.vue#L30-L33`, `src/utils/sortOrder.js#L75-L78`）
- **前置条件**：mounted 中 initializeSortable 已成功找到 .el-table__body-wrapper tbody；不在 3 秒节流窗口内
  1. 条件：拖拽结束且 oldIndex !== newIndex → onEnd 以 { shId: context.$getShId(), [idParamKey='id']: getId(oldItem) 即 oldItem.id, sortOrder: newItem.sortOrder } 调用 apiMethod = updateHomeSlideSort（POST /admin/infoApp/homeSlide/move）。 → 结果：errno !== 0 时把 tableData 还原为拖拽前顺序；errno === 0 时执行 callback（this.requestList）重拉列表。 （`src/utils/sortOrder.js#L93-L117`, `src/views/publish/slide/homeSlide.vue#L143-L150`）
  2. 条件：仅在 3 秒节流窗口内再次拖拽 → 命中 isThrottled，提示「操作过于频繁，请过3秒再试」并把 tableData 还原后 return，不发请求。 → 结果：避免高频排序请求。 （`src/utils/sortOrder.js#L82-L92`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `new__HomeSlide__c001__minaStyleConfig` | getShowSliceTitleStatus | `GET /admin/chamberConfig/minaStyleConfig` | `f7291420f7fccfe2f37fb4224aef8f387adfc9f7de5173949aae0f7f827eab6c` | - | `src/views/publish/slide/homeSlide.vue#L153` |
| `new__HomeSlide__c002__updateMinaStyleConfig` | 小程序轮播显示标题 | `POST /admin/chamberConfig/updateMinaStyleConfig` | `3d11114767813235b08454a4eadf7fc664aef8c24d9f6661de78a67afb4b5ae9` | - | `src/views/publish/slide/homeSlide.vue#L163-L166` |
| `new__HomeSlide__c003__updateMinaStyleConfig` | changeHomeSlideNum | `POST /admin/chamberConfig/updateMinaStyleConfig` | `3d11114767813235b08454a4eadf7fc664aef8c24d9f6661de78a67afb4b5ae9` | if (!this.$positiveInteger(val)) return this.$message.warning("请输入正确的数量！"); ; if (val > 20) { this.homeSlideNum = 20; return this.$message.warning("最多设置为20条！"); } | `src/views/publish/slide/homeSlide.vue#L180-L183` |
| `new__HomeSlide__c004__homeSlideDelete` | requestDelete | `POST /admin/infoApp/homeSlide/{*}/delete` | `3fe9854b67080be231c7cdb9afba85627f89d9240a3b565fd5860f7972cfd2f2` | - | `src/views/publish/slide/homeSlide.vue#L193` |
| `new__HomeSlide__c005__homeSlideList` | requestList | `GET /admin/infoApp/homeSlide/list` | `9ad2c667b7d9c4f4744fa2e5a65fb4df0a70b74fdf718cca2ae7c1d348e241b8` | - | `src/views/publish/slide/homeSlide.vue#L201-L206` |
| `new__HomeSlide__c006__homeSlideOnline` | stateChange | `POST /admin/infoApp/homeSlide/online` | `ebe5cd2b418400d3e9e143aa32d79317102ca804f44aabf29da125584fb9031b` | - | `src/views/publish/slide/homeSlide.vue#L229-L232` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `new__HomeSlide__c001__minaStyleConfig` | `data.showSliceTitle` | `showSliceTitle` | 是 | - | `src/views/publish/slide/homeSlide.vue#L156` |
| `new__HomeSlide__c001__minaStyleConfig` | `data.homeSlideNum` | `homeSlideNum` | 是 | - | `src/views/publish/slide/homeSlide.vue#L157` |
| `new__HomeSlide__c005__homeSlideList` | `data.list` | `list` | 是 | - | `src/views/publish/slide/homeSlide.vue#L214` |
| `new__HomeSlide__c005__homeSlideList` | `data.count` | `count` | 是 | - | `src/views/publish/slide/homeSlide.vue#L222` |
| `new__HomeSlide__c005__homeSlideList` | `data.onlineCount` | `onlineCount` | 是 | - | `src/views/publish/slide/homeSlide.vue#L223` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__column__DraggedSvg`（`src/components/column/DraggedSvg.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `push` → `new__HomeSlideEdit`（参数：slideType，`src/views/publish/slide/homeSlide.vue#L240-L243`）
  - `push` → `new__HomeSlideEdit`（参数：id, wxPath, slideType，`src/views/publish/slide/homeSlide.vue#L248-L251`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__column__DraggedSvg`：表格首列渲染无接口的 DraggedSvg 作为拖拽手柄（内部 div 的 class 为 draggedSvg），Sortable 以 handle: '.draggedSvg' 限定只能从该手柄拖动整行调整轮播顺序。（`src/views/publish/slide/homeSlide.vue#L30-L33`, `src/components/column/DraggedSvg.vue#L2-L4`, `src/utils/sortOrder.js#L75-L78`）
- **[vuex_write]** `Vuex:selectHsmItem`：beforeDestroy 中 commit('selectHsmItem', { slideType: this.slideType || '' })，把离开页面时的轮播平台写回 Vuex 根 state.selectedHsmItem；全仓仅本页 created 读取该字段做 slideType 兜底（未传 query 时沿用上次平台），没有其他页面引用 selectedHsmItem。（`src/views/publish/slide/homeSlide.vue#L124-L128`, `src/views/publish/slide/homeSlide.vue#L131-L135`）
- **[route_navigation]** `new__HomeSlideEdit`：「添加轮播」与行内「编辑」都 $router.push 到 /new/HomeSlideEdit，新增只带 slideType，编辑额外带 id 与 wxPath。（`src/views/publish/slide/homeSlide.vue#L239-L244`, `src/views/publish/slide/homeSlide.vue#L246-L253`）

- **边界/异常**：模板中没有分页组件，requestList 固定以 page: 1、limit: 1000 请求 → 一次拉取该平台全部轮播（假设不超过 1000 条），表格无翻页入口；总数与上线数取自返回的 count/onlineCount 并显示在顶部「轮播上线：uplineCount/count」。（`src/views/publish/slide/homeSlide.vue#L5`, `src/views/publish/slide/homeSlide.vue#L199-L206`, `src/views/publish/slide/homeSlide.vue#L222-L223`）
- **边界/异常**：GET /admin/infoApp/homeSlide/list 返回 errno !== 0（或请求抛异常） → then 中直接 return this.$message.warning(res.errmsg)，不会执行 tableLoading = false（该赋值在成功分支末尾），表格 loading 遮罩会一直停留；且整条链没有 .catch，HTTP 异常同样不会复位。（`src/views/publish/slide/homeSlide.vue#L199-L225`）
- **边界/异常**：slideType 切到 1（官网首页）或 2（小程序活动） → <template v-if="slideType === 0"> 整块不渲染，标题开关与「最多展示 N 条轮播」配置消失，只剩轮播列表与增删改查/上下线/拖拽能力。（`src/views/publish/slide/homeSlide.vue#L13-L22`）
- **边界/异常**：changeHomeSlideNum 中输入非正整数，或数值大于 20 → 非正整数时提示「请输入正确的数量！」后 return；大于 20 时把 this.homeSlideNum 强制置为 20 并提示「最多设置为20条！」后 return——两个分支都不会把 showSlideNumEdit 置 false，因此输入框保持编辑态且不发请求。（`src/views/publish/slide/homeSlide.vue#L172-L186`）
- **边界/异常**：删除接口的调用形态 → api 签名是 homeSlideDelete(params, id)，页面以 homeSlideDelete({ shId: this.$getShId() }, id) 调用，id 被拼进 URL 模板 /admin/infoApp/homeSlide/{id}/delete（后端契约状态为 MATCHED_TEMPLATE，而非 query/body 传 id）。（`src/views/publish/slide/homeSlide.vue#L192-L197`, `src/api/new.js#L289-L291`）
- **边界/异常**：上线/下线请求的参数 → stateChange 只提交 { id, publishStatus }，没有显式 shId，依赖 src/plugins/axios.js 的 handleCommonParams 自动注入当前协会 ID；若请求体被直接复用（如绕过全局封装）才会缺 shId。（`src/views/publish/slide/homeSlide.vue#L228-L232`, `src/plugins/axios.js#L226-L243`）
- **边界/异常**：homeSlideMove 虽然从 @/api/new 导入，但页面中没有任何方法引用它 → 该导入是死引用；拖拽排序实际走 @/api/sortOrder 的 updateHomeSlideSort（同样 POST /infoApp/homeSlide/move），即同一后端路径由排序工具而非页面方法发起。（`src/views/publish/slide/homeSlide.vue#L81`, `src/views/publish/slide/homeSlide.vue#L143-L150`, `src/api/sortOrder.js#L7-L9`）
- **边界/异常**：除 requestList 之外，getShowSliceTitleStatus / changeShowSliceTitle / changeHomeSlideNum / requestDelete / stateChange 在 HTTP 层失败（网络异常、5xx，或 401/556 触发登录过期处理） → 这五处调用都只在 .then 中处理业务 errno、没有追加 .catch：axios 响应拦截器先弹全局提示（网络/技术性错误为「后台不能连接，请检查网络或联系协会易系统管理员」，401/556 改走「登录过期，请重新登录」登出流程）并让请求失败，页面 then 不再执行——标题开关、条数、删除、上下线都拿不到业务提示，勾选与输入值保持用户操作后的状态（不回滚），列表不刷新，rejection 悬空未被捕获。（`src/views/publish/slide/homeSlide.vue#L152-L159`, `src/views/publish/slide/homeSlide.vue#L162-L169`, `src/views/publish/slide/homeSlide.vue#L172-L186`, `src/views/publish/slide/homeSlide.vue#L192-L197`, `src/views/publish/slide/homeSlide.vue#L228-L236`, `src/plugins/axios.js#L177-L196`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：拖拽排序结果由 Sortable 运行时计算：initDraggableUtil 依赖 DOM 选择器 .el-table__body-wrapper tbody（找不到元素时只 console.error 并返回 null，拖拽静默失效），并带 3 秒节流；落点后的 sortOrder 与后端重排结果需运行时核对。（`src/utils/sortOrder.js#L39-L48`, `src/utils/sortOrder.js#L82-L92`）
- **[other]**（`refId=None`）：标题开关与条数限制只写入 /admin/chamberConfig/updateMinaStyleConfig 的小程序样式配置（showSliceTitle/homeSlideNum），其在前端小程序的实际生效范围、以及官网/活动平台的轮播展示逻辑不在本页切片内，需结合后端与小程序端确认。（`src/views/publish/slide/homeSlide.vue#L162-L186`, `src/api/chamber.js#L191-L197`）
