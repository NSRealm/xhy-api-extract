# `/new/thirdParty` — 信息发布 > 三方服务

- **`pageId`**：`new__thirdParty` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/publish/thirdParty/thirdParty.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L661-L668`

## 一、页面概览

「三方服务」页（/new/thirdParty）是「信息发布 -> 三方服务」下的二级路由，固定以 type=2 维护协会第三方服务（企业展示）记录。左侧菜单显隐由 permission.js 依据后端返回的 res.path 重算 meta.hidden 决定，路由准入只校验登录态与 meta.adminPerm，不按后端菜单路径拦截 URL 直达。首屏 created 按源码顺序连续发起 /admin/companyShow/list 与 /admin/member/service/type/list（无 await 阻塞、异步并发完成），表格提供状态/类型/关键字检索、分页与拖拽排序，行内提供「审核/编辑」「删除」「上线/下线」。顶部「编辑类型」「添加服务」分别跳转 /new/thirdPartyType 与 /new/thirdPartyDetail；拖拽手柄由共享组件 DraggedSvg 渲染，排序经 src/utils/sortOrder.js#initDraggableUtil 提交 /admin/companyShow/move。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「信息发布 -> 三方服务」进入 /new/thirdParty；行内「审核/编辑」按钮 update(row) 携带 query.id 跳转 /new/thirdPartyDetail，「添加服务」按钮 add() 无参跳转 /new/thirdPartyDetail，顶部「编辑类型」按钮 goTypeEdit() 跳转 /new/thirdPartyType；也可由已登录管理员直接通过 URL 访问。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/thirdParty`） · 静态隐藏：`False`
- 静态路由 meta 仅声明 title: '三方服务'，未声明 hidden（staticHidden: false），未配置 meta.adminPerm，不在 permission.js 的 whiteList，也不属于任何硬编码隐藏名单。
- 左侧菜单显隐由 permission.js 第 42–44 行重算：未设置 adminPerm 的菜单按 checkPathExistence(role, '/new', '/new/thirdParty') 判断后端返回的 res.path 是否包含本路径——后端菜单返回 /new/thirdParty 时左侧显示「信息发布 -> 三方服务」，未返回时隐藏；该计算只影响左侧导航显隐。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 免登录白名单内（whiteList 仅含 /printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）；permission.js 第 160–168 行要求 getShId()、getAdminId()、getAuthorization() 三者同时非空，任一为空即 next({path: '/login'})，未登录无法进入本页。
- 登录后 loadChamberRoutes 拉取协会详情并 router.addRoutes 全量注册 asyncRouterMap 动态路由；beforeEach 只按登录态与 to.matched 上的 meta.adminPerm 拦截（命中 adminPerm 且级别不足时 replace 到 /dashboard/home），本路由无 adminPerm，也无 proRouter 物理裁剪，已登录管理员可直接通过 URL 直达。

### 2.3 页内控件门控（`uiElementGuards`）
- 状态列三段渲染：`scope.row.auditStatus === 0` 显示橙色「待审核」，`scope.row.auditStatus === -1` 显示红色「已拒绝」，第三段 span 未接入 v-if/v-else 链因而始终渲染，按 `scope.row.publishStatus` 显示「已上线」/「已下线」，并带 `:style="scope.row.publishStatus ? '' : 'color: orange;'"`。
- 「企业配图」列仅当 `scope.row.thumbImg` 非空时渲染 el-image（v-if="scope.row.thumbImg"，图片经 cosW(100) 过滤器缩放，:preview-src-list 支持点击预览）。
- 操作列三枚文字按钮无 v-if / :disabled 限制，始终渲染：第一枚文案随 `scope.row.auditStatus === 0` 在「审核」/「编辑」间切换，第二枚固定「删除」，第三枚随 `scope.row.publishStatus` 在「下线」/「上线」间切换。
- 顶部工具区：`服务数量：{{ total || 0 }}`、状态筛选 el-select（-2 全部 / 2 已上线 / 1 已下线，@change="search"）、类型筛选 el-select（-2 全部 + typeList 循环，@change="search"）、名称输入框（maxlength="100"、clearable、@input="search"）、「编辑类型」「添加服务」按钮；分页器 layout="total, sizes, prev, pager, next"，@size-change="handleSizeChange"、@current-change="getCompantShowList"。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 4 条 xhy-api 后端接口契约（GET /admin/member/service/type/list、GET /admin/companyShow/list、POST /admin/companyShow/delete、POST /admin/companyShow/online），均需经 Spring Security AuthenticationFilter + TokenAuthenticationManager 校验 Bearer Token 与管理端身份；全局 Axios 封装自动注入 shId / branchId，并附加 MD5 签名与 X-CONSOLE-VERSION 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 钩子按源码顺序先调用 this.getCompantShowList()：方法内拼装 params（shId: this.$getShId()、page、size、keyword、type: 2），仅在 `this.status !== -2` 时追加 status、仅在 `this.serviceTypeId !== -2` 时追加 serviceTypeId，随后 GET /admin/companyShow/list；该调用未加 await，与下一步的 getServeTypeList 同步连续发起、各自异步完成。（覆盖 `callId`: new__thirdParty__c002__getCompantShowList）；结果：响应回调先 $nextTick 清空表格选中（this.$refs.Table.clearSelection()）；errno !== 0 时 $message.warning(res.errmsg) 直接返回，成功则 this.list = res.data.list || []、this.total = res.data.total || 0，渲染「服务数量」与表格数据。 （证据：`src/views/publish/thirdParty/thirdParty.vue#L101-L104`, `src/views/publish/thirdParty/thirdParty.vue#L132-L154`）
2. **[created]** 条件：无条件 → 同一 created 钩子内继续调用 this.getServeTypeList()：serveTypeList({ shId: this.$getShId(), type: 2 }) 请求 GET /admin/member/service/type/list，用于填充顶部「类型筛选」下拉的 typeList；同样未加 await，与列表请求并发。（覆盖 `callId`: new__thirdParty__c001__serveTypeList）；结果：errno !== 0 时 $message.warning(res.errmsg) 返回，下拉仅剩「全部」；成功则 this.typeList = res.data || []，类型筛选下拉出现各服务类型选项。 （证据：`src/views/publish/thirdParty/thirdParty.vue#L101-L104`, `src/views/publish/thirdParty/thirdParty.vue#L116-L124`）
3. **[mounted]** 条件：无条件（依赖页面渲染出 .el-table__body-wrapper tbody） → mounted 调用 initializeSortable()，通过 initDraggableUtil({ context: this, apiMethod: updateCompanyShowSort, callback: this.getCompantShowList }) 用 sortablejs 绑定表格 tbody 拖拽，handle 选择器为 .draggedSvg（即首列共享组件 DraggedSvg 的六点手柄），排序成功后回调 getCompantShowList 重拉列表。；结果：表格首列出现可拖拽手柄；拖拽结束后提交 POST /admin/companyShow/move（参数 shId、id、sortOrder）。若页面上找不到 tbody，initDraggableUtil 只 console.error 并返回 null，拖拽排序不可用但页面其余功能正常。 （证据：`src/views/publish/thirdParty/thirdParty.vue#L105-L115`, `src/views/publish/thirdParty/thirdParty.vue#L29-L31`, `src/utils/sortOrder.js#L27-L43`, `src/utils/sortOrder.js#L75-L127`）

## 四、用户核心交互流

### 按状态/类型/名称筛选三方服务（`flow_search_by_filter`）
- **触发入口**：`状态筛选下拉、类型筛选下拉、名称输入框` / `@change="search"（状态、类型下拉）/ @input="search"（名称输入框）`（`src/views/publish/thirdParty/thirdParty.vue#L6-L17`, `src/views/publish/thirdParty/thirdParty.vue#L21-L22`）
- **前置条件**：状态下拉固定三档（-2 全部、2 已上线、1 已下线），默认 -2；类型下拉业务选项由 typeList 提供，typeList 为空时只有「全部」可选；名称输入框 maxlength="100" 且 clearable，无防抖
  1. 条件：无条件 → search() 先把 this.page 置为 1，再调用 this.getCompantShowList()；状态或类型不等于 -2 时对应筛选值被追加进 params.status / params.serviceTypeId。（`callId`: new__thirdParty__c002__getCompantShowList） → 结果：列表与「服务数量」按当前筛选条件刷新，页码回到第 1 页。 （`src/views/publish/thirdParty/thirdParty.vue#L162-L165`, `src/views/publish/thirdParty/thirdParty.vue#L140-L143`）

### 分页翻页与每页条数切换（`flow_pagination`）
- **触发入口**：`分页器「总数 / 每页条数 / 上一页 / 下一页 / 页码」` / `@current-change="getCompantShowList" / @size-change="handleSizeChange"`（`src/views/publish/thirdParty/thirdParty.vue#L66-L68`）
- **前置条件**：列表接口已返回 total，分页器 :total 绑定 this.total，:page-size 绑定 this.size（默认 10）
  1. 条件：无条件 → 点击页码或上一页/下一页：el-pagination 的 :current-page.sync 先把 this.page 同步为选中页，@current-change 直接调用 getCompantShowList() 拉取该页数据。（`callId`: new__thirdParty__c002__getCompantShowList） → 结果：表格切换到目标页，list 与 total 更新，选中行在 $nextTick 中被清空。 （`src/views/publish/thirdParty/thirdParty.vue#L66-L68`, `src/views/publish/thirdParty/thirdParty.vue#L132-L146`）
  2. 条件：仅在切换「每页条数」时 → handleSizeChange(size)：先把 this.page 置回 1、this.size = size，再调用 getCompantShowList()。（`callId`: new__thirdParty__c002__getCompantShowList） → 结果：每页条数变更后回到第 1 页重新加载，分页器按新条数重新计算总页数。 （`src/views/publish/thirdParty/thirdParty.vue#L156-L160`）

### 拖拽调整三方服务排序（`flow_drag_sort`）
- **触发入口**：`表格首列拖拽手柄（DraggedSvg 六点图标，cursor: move）` / `sortablejs onEnd（handle: '.draggedSvg'）→ updateCompanyShowSort`（`src/views/publish/thirdParty/thirdParty.vue#L28-L31`, `src/components/column/DraggedSvg.vue#L3-L19`, `src/utils/sortOrder.js#L75-L82`）
- **前置条件**：mounted 中 initDraggableUtil 已成功绑定 tbody（否则返回 null，本流程不可用）；拖拽后 oldIndex !== newIndex；距上一次拖拽结束已超过 3 秒（上一次排序结束后 isThrottled 会保持 3 秒）；且松手时距最近一次 onMove 已超过 100ms（onMove 的自动滚动节流与 onEnd 共用同一 isThrottled，onMove 触发后 100ms 内松手也会命中节流分支）
  1. 条件：仅在 oldIndex !== newIndex 时 → onEnd 取 oldItem/newItem，以 newItem.sortOrder 作为目标排序值，调用 apiMethod（updateCompanyShowSort）提交 { shId: context.$getShId(), id: getId(oldItem), sortOrder: newSortOrder }，即 POST /admin/companyShow/move。 → 结果：errno === 0 时提示成功并执行 callback（this.getCompantShowList）重拉列表；errno !== 0 时提示服务端消息，并通过清空后重填 context.list 强制重渲染，把表格行顺序恢复为拖拽前顺序（list 数组本身未被拖拽修改）。 （`src/utils/sortOrder.js#L93-L118`）
  2. 条件：仅在 enableThrottle 为真且 isThrottled 已为真时（可能来自上一次排序结束后的 3 秒节流窗口，也可能来自 onMove 自动滚动节流的 100ms 窗口——两者共用同一 isThrottled 标志） → onEnd 直接 $message.warning(`操作过于频繁，请过${throttleTimeout}秒再试`)，通过清空后重填 context.list 强制重渲染、把表格行顺序恢复为拖拽前顺序后 return，不再发起排序请求。 → 结果：列表顺序回到拖拽前状态，不产生任何写请求。 （`src/utils/sortOrder.js#L45-L56`, `src/utils/sortOrder.js#L79-L91`）

### 打开三方服务类型管理页（`flow_go_type_edit`）
- **触发入口**：`编辑类型` / `@click="goTypeEdit()"`（`src/views/publish/thirdParty/thirdParty.vue#L18`）
- **前置条件**：已登录且动态路由已注册（否则 beforeEach 会先跳 /login）
  1. 条件：无条件 → goTypeEdit() 执行 this.$router.push({ path: '/new/thirdPartyType' })，不携带任何 query 参数。 → 结果：路由跳转到「信息发布 -> 三方服务类型」页（new__thirdPartyType），可在该页维护服务类型。 （`src/views/publish/thirdParty/thirdParty.vue#L126-L130`）

### 添加三方服务（`flow_add_service`）
- **触发入口**：`添加服务` / `@click="add()"`（`src/views/publish/thirdParty/thirdParty.vue#L24`）
- **前置条件**：已登录；本操作不受列表筛选与分页状态影响
  1. 条件：无条件 → add() 执行 this.$router.push({ path: '/new/thirdPartyDetail' })，不携带 id。 → 结果：进入编辑页的新建模式：详情页 created 中 `this.id && this.requestDetail()` 因 query.id 为空而短路，不请求 /admin/companyShow/detail。 （`src/views/publish/thirdParty/thirdParty.vue#L188-L190`, `src/views/publish/thirdParty/thirdPartyDetail.vue#L155-L156`）

### 审核或编辑单条三方服务（`flow_edit_or_audit`）
- **触发入口**：`{{ scope.row.auditStatus === 0 ? '审核' : '编辑' }}` / `@click="update(scope.row)"`（`src/views/publish/thirdParty/thirdParty.vue#L55-L57`）
- **前置条件**：表格行存在（list 非空）；该按钮无 v-if / :disabled，待审核与已发布记录均可点击
  1. 条件：无条件 → update(row) 执行 this.$router.push({ path: '/new/thirdPartyDetail', query: { id: row.id } })，把记录 ID 通过 query 传给编辑页。 → 结果：进入编辑页并携带 id，详情页 created 读取 $route.query.id 后请求详情；auditStatus === 0 的待审核记录在编辑页显示「批准」「拒绝」按钮。 （`src/views/publish/thirdParty/thirdParty.vue#L181-L186`, `src/views/publish/thirdParty/thirdPartyDetail.vue#L82-L90`）

### 删除三方服务（`flow_delete`）
- **触发入口**：`删除` / `@click="del(scope.row)"`（`src/views/publish/thirdParty/thirdParty.vue#L58`）
- **前置条件**：点击后先弹 $confirm「您确定要删除吗？删除后关联数据会丢失且不可恢复，请谨慎操作！」，必须点确认
  1. 条件：仅在 $confirm 确认后 → await this.$confirm(...) 通过后调用 compantShowDelete({ id: row.id })，即 POST /admin/companyShow/delete。（`callId`: new__thirdParty__c003__compantShowDelete） → 结果：按 res.errno 选择 success/warning 提示并展示 res.errmsg；errno === 0 时再调用 getCompantShowList() 刷新列表与服务数量。 （`src/views/publish/thirdParty/thirdParty.vue#L167-L172`）

### 上线或下线三方服务（`flow_online_offline`）
- **触发入口**：`{{ scope.row.publishStatus ? "下线" : "上线" }}` / `@click="online(scope.row)"`（`src/views/publish/thirdParty/thirdParty.vue#L59-L61`）
- **前置条件**：点击后先弹 $confirm「您确定要上线/下线吗？」（文案随 row.publishStatus 切换），必须点确认
  1. 条件：仅在 $confirm 确认后 → await this.$confirm(...) 通过后调用 compantShowOnline({ id: row.id, publishStatus: row.publishStatus ^ 1 })，即 POST /admin/companyShow/online；publishStatus 以按位异或 ^ 1 取反后提交。（`callId`: new__thirdParty__c004__compantShowOnline） → 结果：按 res.errno 提示成功后，errno === 0 时调用 getCompantShowList() 刷新；行内状态列文案与第三枚按钮文案随新的 publishStatus 切换。 （`src/views/publish/thirdParty/thirdParty.vue#L174-L179`, `src/views/publish/thirdParty/thirdParty.vue#L44-L51`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `new__thirdParty__c001__serveTypeList` | getServeTypeList | `GET /admin/member/service/type/list` | `d6a42d619345a3b538302646c7828c7bb5c2a43b0c8a97f4a731eac78ac75851` | - | `src/views/publish/thirdParty/thirdParty.vue#L117-L120` |
| `new__thirdParty__c002__getCompantShowList` | getCompantShowList | `GET /admin/companyShow/list` | `71e6d1cb125685e6c7d3ecd900511dee8737f5db46e309d3d9bffaf6366a4ac9` | - | `src/views/publish/thirdParty/thirdParty.vue#L143` |
| `new__thirdParty__c003__compantShowDelete` | 删除 | `POST /admin/companyShow/delete` | `b7954ad92d868d7a46f066e003e24538462c73342588bffeb3b5363872ba35ae` | - | `src/views/publish/thirdParty/thirdParty.vue#L169` |
| `new__thirdParty__c004__compantShowOnline` | {{ scope.row.publishStatus ? "下线" : "上线" }} | `POST /admin/companyShow/online` | `2eee8088c5e54683aa035450531e6d6a347be7406437cf5f11a20d9403ef1ea4` | - | `src/views/publish/thirdParty/thirdParty.vue#L176` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `new__thirdParty__c002__getCompantShowList` | `data.list` | `list` | 是 | - | `src/views/publish/thirdParty/thirdParty.vue#L151` |
| `new__thirdParty__c002__getCompantShowList` | `data.total` | `total` | 是 | - | `src/views/publish/thirdParty/thirdParty.vue#L152` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__column__DraggedSvg`（`src/components/column/DraggedSvg.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `push` → `new__thirdPartyType`（参数：无，`src/views/publish/thirdParty/thirdParty.vue#L127-L129`）
  - `push` → `new__thirdPartyDetail`（参数：id，`src/views/publish/thirdParty/thirdParty.vue#L182-L185`）
  - `push` → `new__thirdPartyDetail`（参数：无，`src/views/publish/thirdParty/thirdParty.vue#L189`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__column__DraggedSvg`：表格首列（el-table-column width=30，无标题）以 <template><DraggedSvg/></template> 渲染六点拖拽手柄，组件根节点类名 draggedSvg / x-w-17px / x-mb-2px 被 initDraggableUtil 作为 sortablejs 的 handle 选择器；该手柄仅用于排序拖拽，不承载点击事件。（`src/views/publish/thirdParty/thirdParty.vue#L29-L31`, `src/components/column/DraggedSvg.vue#L1-L19`, `src/utils/sortOrder.js#L75-L77`）
- **[api_mutation]** `POST /admin/companyShow/move（src/api/sortOrder.js#updateCompanyShowSort）`：拖拽排序写请求由 sortOrder 工具发起，成功后回调 getCompantShowList 重拉列表；页面虽从 @/api/companyShow.js 一并 import 了 compantShowMove，但源码中并未使用它（排序实际走 updateCompanyShowSort，两者同指向 /companyShow/move）。（`src/api/sortOrder.js#L11-L13`, `src/api/companyShow.js#L19-L21`, `src/views/publish/thirdParty/thirdParty.vue#L75-L78`, `src/utils/sortOrder.js#L98-L114`）
- **[route_navigation]** `new__thirdPartyType、new__thirdPartyDetail`：「编辑类型」goTypeEdit() push /new/thirdPartyType；行内 update(row) push /new/thirdPartyDetail 并携带 query.id；「添加服务」add() push /new/thirdPartyDetail 不带参数。三处跳转均直接改写浏览器路由与多页签记录。（`src/views/publish/thirdParty/thirdParty.vue#L126-L130`, `src/views/publish/thirdParty/thirdParty.vue#L181-L190`）

- **边界/异常**：/admin/companyShow/list 返回 errno !== 0 → getCompantShowList 在 $nextTick 清空选中后判断 errno，直接 $message.warning(res.errmsg) 返回，this.list 与 this.total 保持上一次请求的值（首次加载则为 [] 与 0）。（`src/views/publish/thirdParty/thirdParty.vue#L143-L153`）
- **边界/异常**：列表或类型列表请求发生 HTTP 层失败（axios reject，而非业务 errno !== 0） → http 封装返回的 Promise 直接 reject，getCompantShowList / getServeTypeList 的 .then 均无 catch，产生未捕获的 Promise rejection；全局 axios 拦截器会弹出「后台不能连接，请检查网络或联系协会易系统管理员」，this.list / this.total / this.typeList 保持原值。（`src/views/publish/thirdParty/thirdParty.vue#L116-L124`, `src/views/publish/thirdParty/thirdParty.vue#L143-L153`）
- **边界/异常**：删除/上线/下线确认框点「取消」 → await this.$confirm(...) 以 cancel reject 结束，del()/online() 的 async 流程在此中断，不会调用 compantShowDelete / compantShowOnline，列表不刷新、也无页面内二次提示；由于 @click 直接调用 async 方法且没有 catch，控制台会出现未捕获的 Promise rejection（写接口 HTTP 层失败时同样无 catch）。（`src/views/publish/thirdParty/thirdParty.vue#L167-L179`）
- **边界/异常**：名称输入框逐字符输入 → @input="search" 未做防抖，每输入一个字符就触发一次 search()，把 page 重置为 1 并发起一次 GET /admin/companyShow/list。（`src/views/publish/thirdParty/thirdParty.vue#L21-L22`, `src/views/publish/thirdParty/thirdParty.vue#L162-L165`）
- **边界/异常**：页面未渲染出 .el-table__body-wrapper tbody（如列表为空且表格高度为 0） → initDraggableUtil 执行 console.error('Element not found for selector: .el-table__body-wrapper tbody') 并返回 null，排序能力未绑定，页面其余请求与操作不受影响。（`src/utils/sortOrder.js#L39-L43`, `src/views/publish/thirdParty/thirdParty.vue#L105-L115`）
- **边界/异常**：行的 auditStatus 为 0（待审核）或 -1（已拒绝） → 状态列会同时渲染两段文本：先出现橙色「待审核」或红色「已拒绝」，第三段 span 因未接入 v-if/v-else 链依旧渲染「已上线」/「已下线」；操作列第一枚按钮在 auditStatus === 0 时显示「审核」，其余情况显示「编辑」。（`src/views/publish/thirdParty/thirdParty.vue#L44-L51`, `src/views/publish/thirdParty/thirdParty.vue#L55-L57`）
- **边界/异常**：首次进入时 typeList 为空（/admin/member/service/type/list 未返回或报错） → 类型筛选下拉仍显示「全部」（-2），业务类型选项缺失；此时 data.serviceTypeId 默认 -2，getCompantShowList 不会追加 serviceTypeId 参数，列表退化为仅按状态与关键字过滤。（`src/views/publish/thirdParty/thirdParty.vue#L13-L17`, `src/views/publish/thirdParty/thirdParty.vue#L116-L124`, `src/views/publish/thirdParty/thirdParty.vue#L140-L141`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：拖拽排序依赖 sortablejs 与页面 tbody 的运行时存在性，并受 3 秒节流窗口约束；排序接口 /admin/companyShow/move 未纳入本页已解析 apiCalls（页面 import 的 compantShowMove 未被调用，实际由 src/utils/sortOrder.js 内的 updateCompanyShowSort 发起），其成败与列表回滚逻辑在工具方法中完成，未在本页切片展开。（`src/utils/sortOrder.js#L75-L127`, `src/views/publish/thirdParty/thirdParty.vue#L75-L78`）
- **[runtime_dependent]**（`refId=None`）：状态筛选枚举为 -2 全部 / 2 已上线 / 1 已下线，而行内上下线请求提交的是 `row.publishStatus ^ 1`（按位取反），前端未做显式数值映射；publishStatus 的最终取值语义以服务端解释为准，前端只按真/假决定文案与请求值。（`src/views/publish/thirdParty/thirdParty.vue#L6-L11`, `src/views/publish/thirdParty/thirdParty.vue#L174-L179`）
