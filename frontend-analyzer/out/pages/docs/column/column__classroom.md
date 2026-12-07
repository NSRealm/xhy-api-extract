# `/column/classroom` — 平台版块 > 在线课堂

- **`pageId`**：`column__classroom` · **菜单域**：`column` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/column/classroom/classroom.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2770-L2777`

## 一、页面概览

「在线课堂」页（/column/classroom）位于「平台版块 -> 在线课堂」，是协会视频课程/课程链接的列表管理与排序入口。左侧菜单显隐由后端 res.path 动态重算，但本路由未配置 meta.adminPerm，已登录管理员可直接通过 URL 访问。页面创建时先同步发起课程列表查询 /admin/onlineClassroom/list，再在同一同步批次内发起栏目树 /admin/infoApp/category/categoryList；mounted 中初始化 Sortable 拖拽排序（拖拽手柄仅在已选择栏目时渲染）。列表支持状态/栏目/标题筛选与分页，行内可上下线、删除（均走 /admin/onlineClassroom/update）、点击或拖拽调整排序（/admin/onlineClassroom/move），并可跳转 /column/classroomUpdate 新增/编辑课程、跳转 /column/classroomCategory 编辑栏目。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「平台版块 -> 在线课堂」进入 /column/classroom；已登录管理员也可直接输入 URL 访问。页内「添加视频课程」与行内「编辑」跳转 /column/classroomUpdate，「编辑栏目」跳转 /column/classroomCategory。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/column/classroom`） · 静态隐藏：`False`
- 静态路由表中本路由未声明 hidden、也未配置 meta.adminPerm（src/router/index.js#L2770-L2777），因此不属于写死权限菜单
- 左侧导航显隐由 permission.js 的 getAddRoute 在拿到后端菜单数据后逐个子路由重算 child.meta.hidden（src/permission.js#L42-L44）：后端返回 /column/classroom 时该项显示，未返回时隐藏；该计算只作用于左侧菜单，不影响路由注册与访问

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 whiteList 内且 requiresLogin=true，未登录访问会被 permission.js 统一重定向到 /login（src/permission.js#L158-L168）
- 登录后动态路由经 loadChamberRoutes 全量 addRoutes 注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截；本路由没有 adminPerm，不会被重定向到 /dashboard/home，故不按后端菜单路径拦截 URL 直达（src/permission.js#L170-L178）

### 2.3 页内控件门控（`uiElementGuards`）
- 拖拽手柄列仅在已选择栏目时渲染：<el-table-column v-if="!!categorySn" width="30"> 内挂 <DraggedSvg/>（src/views/column/classroom/classroom.vue#L33-L35）
- 序号列分支：!categorySn 时显示只读行号 $index + 1 + (page - 1) * size；categorySn 非空时切换为「点击修改排序号」的可编辑排序号（src/views/column/classroom/classroom.vue#L36-L49）
- 状态列按 scope.row.publishStatus 渲染「已发布」/「未发布」，未发布时文字为橙色（src/views/column/classroom/classroom.vue#L84-L90）
- 操作列「上下线」按钮文案随状态切换：scope.row.publishStatus ? '下线' : '上线'；操作列本身无 v-if，任何状态下「编辑」「删除」「上线/下线」均可见（src/views/column/classroom/classroom.vue#L92-L100）
- 状态筛选下拉的枚举为 全部(-1) / 已下线(0) / 已上线(1)，默认 this.publishStatus = -1 时该参数不会进入请求（src/views/column/classroom/classroom.vue#L8-L13）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 4 条关联后端路由（/admin/infoApp/category/categoryList、/admin/onlineClassroom/list、/admin/onlineClassroom/update、/admin/onlineClassroom/move）均为 admin_required，需经 Spring Security AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；全局 Axios 封装自动注入 shId / branchId 并附加 MD5 签名与 signTimeStamp 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 首行即调用 this.getList()：组参 shId=this.$getShId()、page、size，仅当 this.categorySn 为真时追加 categorySn、this.title 为真时追加 title、this.publishStatus !== -1 时追加 publishStatus；先把 this.tableLoading 置 true，再对 /admin/onlineClassroom/list 发起 GET。该调用父级未加 await，返回后立即执行下一步的栏目请求（两请求按源码顺序同步发起、异步并发完成）。（覆盖 `callId`: column__classroom__c003__classroomList）；结果：res.errno !== 0 时 this.$message.warning(res.errmsg) 并 return，列表不更新；成功则 res = res.data || {}，this.list = res.list || []、this.total = res.total || 0，并复位 tableLoading，表格渲染课程记录与分页总数。 （证据：`src/views/column/classroom/classroom.vue#L150-L151`, `src/views/column/classroom/classroom.vue#L235-L253`）
2. **[created]** 条件：无条件 → 紧接上一步继续同步调用 newsCategoryList({shId: this.$getShId(), parentSn: 0, online: false, type: 2}) 拉取栏目树，供状态/栏目筛选的 el-cascader 使用；该请求与课程列表请求之间没有 await 串行依赖。（覆盖 `callId`: column__classroom__c001__newsCategoryList）；结果：this.categoryList = (res.data || []).filter(item => item.isList !== 2 || item?.list?.length)，即剔除「栏目列表」类型但没有子项的栏目；cascader 以 value=categorySn、label=categoryName、children=list 渲染，默认占位「请选择栏目(默认全部)」。 （证据：`src/views/column/classroom/classroom.vue#L153-L161`, `src/views/column/classroom/classroom.vue#L16-L20`）
3. **[mounted]** 条件：无条件 → mounted 调用 initializeSortable()，以 initDraggableUtil({context: this, apiMethod: updateOnlineClassroomSort}) 在 document.querySelector('.el-table__body-wrapper tbody') 上创建 Sortable 实例，拖拽手柄选择器为 .draggedSvg（对应 <DraggedSvg/> 渲染的六点图标）。；结果：表格获得行拖拽能力（animation 100ms、拖拽至视口边缘自动滚动）；onEnd 中按 oldIndex/newIndex 计算结果，成功回调默认 context.getList 刷新列表，失败则把 list 深拷贝后清空重推以还原顺序；isThrottled 节流窗口 3 秒，重复拖拽提示「操作过于频繁，请过3秒再试」。 （证据：`src/views/column/classroom/classroom.vue#L164-L174`, `src/utils/sortOrder.js#L75-L127`, `src/components/column/DraggedSvg.vue#L1-L19`）

## 四、用户核心交互流

### 按状态/栏目/标题筛选并翻页课程列表（`flow_filter_and_page`）
- **触发入口**：`「请选择状态」下拉 / 「请选择栏目(默认全部)」级联选择 / 「请输入标题搜索」输入框 / 底部分页器` / `@change="search()"（状态下拉） / @change="search"（栏目级联） / @input="search"（标题输入） / @current-change="getList" 与 @size-change="getList"（分页器）`（`src/views/column/classroom/classroom.vue#L8-L20`, `src/views/column/classroom/classroom.vue#L27-L28`, `src/views/column/classroom/classroom.vue#L102-L106`）
- **前置条件**：状态下拉枚举：全部(-1)、已下线(0)、已上线(1)；标题输入框带 v-model.trim 与 clearable，仅非空时作为 title 参数下发；栏目级联 emitPath: false，选中后 this.categorySn 直接为末级 categorySn
  1. 条件：无条件 → search()：先把 this.page 置 1，再调用 getList()；getList 按当前筛选值组参（publishStatus !== -1 才带 publishStatus）请求 /admin/onlineClassroom/list。（`callId`: column__classroom__c003__classroomList） → 结果：筛选条件变化后回到第 1 页重新查询，表格与 total 同步刷新。 （`src/views/column/classroom/classroom.vue#L230-L253`）
  2. 条件：无条件（分页器事件） → 分页器 @current-change / @size-change 直接绑定 getList（不经 search，不重置 page），按当前 page、size 与既有筛选条件重新请求列表。（`callId`: column__classroom__c003__classroomList） → 结果：翻页/改每页条数后按新分页参数刷新列表；page-sizes 取自全局 mixin 的 pageSizeArrayMixin（[10, 20, 50, 100]）。 （`src/views/column/classroom/classroom.vue#L102-L106`, `src/common/mixins/commonMixins.js#L9-L10`）

### 新增/编辑视频课程并跳转编辑页（`flow_add_or_edit_lesson`）
- **触发入口**：`顶部「添加视频课程」按钮 / 列表行「编辑」按钮` / `@click="update()" / @click="update(scope.row)"`（`src/views/column/classroom/classroom.vue#L29`, `src/views/column/classroom/classroom.vue#L94`）
- **前置条件**：「添加视频课程」不传行对象，query 为空对象；行内「编辑」传入 scope.row
  1. 条件：无条件 → update(row)：let query = row ? {id: row.id} : {}，然后 this.$router.push({path: '/column/classroomUpdate', query})。 → 结果：跳转「编辑视频课程」页：新增时无 query，目标页走创建；行内编辑时携带 id=课程ID，目标页据此请求课程详情回填。 （`src/views/column/classroom/classroom.vue#L180-L186`）

### 编辑课程栏目并跳转栏目管理页（`flow_go_category`）
- **触发入口**：`栏目级联右侧「编辑栏目」按钮` / `@click="goCategory()"`（`src/views/column/classroom/classroom.vue#L22-L23`）
  1. 条件：无条件 → goCategory()：this.$router.push({path: '/column/classroomCategory', query: {}})，不携带任何 query 参数。 → 结果：跳转「编辑课程栏目」页维护栏目树；在栏目页点「返回」会 router.go(-1) 退回进入栏目页之前的页面（从本页进入则回到本页，从 /column/classroomUpdate 进入则回到课程编辑页）。本路由未启用 keep-alive（Home.vue 中 keep-alive 已注释、router-view 以 $route.name 作 key），回到本页时组件会重新创建，created 再次执行 getList 与 newsCategoryList，因此列表与栏目级联数据在返回时自动重新拉取，不需要额外刷新。 （`src/views/column/classroom/classroom.vue#L188-L193`, `src/views/column/classroom/classroom.vue#L150-L161`, `src/views/Home.vue#L183-L186`）

### 上线或下线课程（`flow_toggle_online`）
- **触发入口**：`操作列「上线」/「下线」按钮（文案随 scope.row.publishStatus 切换）` / `@click="online(scope.row)"`（`src/views/column/classroom/classroom.vue#L96-L98`, `src/views/column/classroom/classroom.vue#L211-L217`）
- **前置条件**：行数据带 id（online 内 if (!id) return）；二次确认弹窗文案：您确定要将课程【title】上线/下线吗？
  1. 条件：仅在 $confirm 被确认后 → online({id, title, publishStatus})：await this.$confirm(...) 通过后组 params = {id, publishStatus: publishStatus ^ 1}，调用 classroomUpdateApi(params)。（`callId`: column__classroom__c002__classroomUpdate） → 结果：classroomUpdateApi 以 classroomUpdate(JSON.stringify(params)) 提交（仅含 id 与取反后的 publishStatus），按 res.errno 弹 success/warning 提示；errno === 0 时先 this.page = this.delUpdatePage(...) 调整页码再 getList() 刷新列表。 （`src/views/column/classroom/classroom.vue#L211-L228`, `src/common/mixins/commonMixins.js#L67-L73`）

### 删除课程（`flow_remove_lesson`）
- **触发入口**：`操作列「删除」按钮` / `@click="remove(scope.row)"`（`src/views/column/classroom/classroom.vue#L95`, `src/views/column/classroom/classroom.vue#L195-L201`）
- **前置条件**：行数据带 id（remove 内 if (!row.id) return）；二次确认文案：您确定要删除课程【title】吗？删除后关联数据会丢失且不可恢复，请谨慎操作！
  1. 条件：仅在 $confirm 被确认后 → remove(row)：await this.$confirm(...) 通过后组 params = {id: row.id, deleted: 1}，调用 classroomUpdateApi(params)。（`callId`: column__classroom__c002__classroomUpdate） → 结果：删除复用同一个更新接口，仅下发 deleted=1（软删除）；成功提示后同样经 delUpdatePage 调页码并 getList() 刷新，被删课程从列表消失。 （`src/views/column/classroom/classroom.vue#L195-L201`, `src/views/column/classroom/classroom.vue#L219-L228`）

### 点击排序号修改课程排序（`flow_sort_by_click`）
- **触发入口**：`序号列排序号（tooltip 文案「点击修改排序号」）` / `@click="updateSortOrder(row)"，输入框 @blur="confirmSortOrder" / @keyup.enter.native="$event.target.blur()"`（`src/views/column/classroom/classroom.vue#L38-L47`）
- **前置条件**：该可编辑排序号分支是序号列内 v-if="!categorySn" 只读行号分支的 v-else（序号列本身无 v-if、始终渲染），仅在 this.categorySn 非空时出现；首列拖拽手柄另由独立的 v-if="!!categorySn" 列控制（L33-L35）；输入过程受 sortOrderInput 过滤：非数字、负数、含小数的末位字符会被回退
  1. 条件：无条件 → updateSortOrder(row)：把 row.id 与 row.sortOrder 写入 this.updateSortOrderObj，序号列切换为 el-input 并 v-focus 聚焦。 → 结果：行内出现排序号输入框，原数值被带入，可直接编辑。 （`src/views/column/classroom/classroom.vue#L40-L42`, `src/views/column/classroom/classroom.vue#L255-L259`）
  2. 条件：仅在 this.updateSortOrderObj.sortOrder 非空 且 与原 sortOrder 不同 时 → confirmSortOrder()：if (!this.updateSortOrderObj.sortOrder) 先提示「请输入正确的排序号！」并返回；随后 list.find 取原行，若 selectObj.sortOrder === this.updateSortOrderObj.sortOrder 则清空编辑态并返回；否则组 params = {shId: this.$getShId(), id: this.updateSortOrderObj.id, sortOrder: this.updateSortOrderObj.sortOrder} 调用 updateOnlineClassroomSort。（`callId`: column__classroom__c004__updateOnlineClassroomSort） → 结果：以表单方式 POST /admin/onlineClassroom/move 提交 shId、id、sortOrder；清空编辑态并按 errno 弹提示，errno === 0 时调用 getList() 刷新列表使新排序生效。 （`src/views/column/classroom/classroom.vue#L272-L291`）

### 拖拽手柄调整课程排序（`flow_sort_by_drag`）
- **触发入口**：`课程列表行首拖拽手柄（<DraggedSvg/> 六点图标）` / `Sortable 拖拽（handle: '.draggedSvg'）触发 onEnd`（`src/views/column/classroom/classroom.vue#L33-L35`, `src/utils/sortOrder.js#L75-L82`）
- **前置条件**：已选择栏目（v-if="!!categorySn" 才渲染拖拽手柄列），否则无拖拽入口；mounted 已执行 initializeSortable() 建成 Sortable 实例；isThrottled 为 false：该标志既由落位后的 3 秒窗口置位，也被 onMove 的 100ms 自动滚动节流占用，onEnd 时只要处于置位状态就会直接提示并回滚、不发起请求
  1. 条件：仅在 oldIndex !== newIndex 时 → onEnd：取 oldItem = context.list[oldIndex]、newItem = context.list[newIndex]，以 {shId: context.$getShId(), id: getId(oldItem), sortOrder: newItem.sortOrder} 调用初始化时传入的 apiMethod（即 updateOnlineClassroomSort）。 → 结果：成功（errno === 0）时执行默认 callback()（context.getList）刷新列表；errno !== 0 时把 list 深拷贝后清空重推还原拖拽前顺序，并提示接口 errmsg；随后开启 3 秒 isThrottled 窗口。 （`src/utils/sortOrder.js#L93-L126`, `src/views/column/classroom/classroom.vue#L164-L174`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `column__classroom__c001__newsCategoryList` | 初始化 | `GET /admin/infoApp/category/categoryList` | `ccf783395dc51fb1808de0d85041086b85fe6b8c15f8f66695d149002b4ee1a4` | - | `src/views/column/classroom/classroom.vue#L153-L158` |
| `column__classroom__c002__classroomUpdate` | classroomUpdateApi | `POST /admin/onlineClassroom/update` | `70dac59bd3559bbcc5a4939064df726730deedf2b926d932b5b4526a951d38c1` | - | `src/views/column/classroom/classroom.vue#L220` |
| `column__classroom__c003__classroomList` | 初始化/加载 | `GET /admin/onlineClassroom/list` | `038284621086739a08d6e68ec2dea0eac81aa2edd24007516999fc17039d0711` | - | `src/views/column/classroom/classroom.vue#L246` |
| `column__classroom__c004__updateOnlineClassroomSort` | confirmSortOrder | `POST /admin/onlineClassroom/move` | `a53752cfbcf89bb2752828d74689d019205006b3261886f0da79940d9a7424fa` | if (!this.updateSortOrderObj.sortOrder) return this.$message.warning('请输入正确的排序号！'); ; if (selectObj.sortOrder === this.updateSortOrderObj.sortOrder) { this.updateSortOrderObj.id... | `src/views/column/classroom/classroom.vue#L285` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `column__classroom__c003__classroomList` | `data.list` | `list` | 是 | - | `src/views/column/classroom/classroom.vue#L249` |
| `column__classroom__c003__classroomList` | `data.total` | `total` | 是 | - | `src/views/column/classroom/classroom.vue#L251` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__column__DraggedSvg`（`src/components/column/DraggedSvg.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `column__classroomUpdate`（参数：无，`src/views/column/classroom/classroom.vue#L182-L185`）
  - `push` → `column__classroomCategory`（参数：无，`src/views/column/classroom/classroom.vue#L189-L192`）

## 七、副作用与异常边界

- **[api_mutation]** `/admin/onlineClassroom/update`：上下线与删除复用同一接口：上线/下线提交 {id, publishStatus: publishStatus ^ 1}，删除提交 {id, deleted: 1}；均以 JSON 字符串提交，成功后按 delUpdatePage 调页码并重新拉取列表。（`src/views/column/classroom/classroom.vue#L195-L201`, `src/views/column/classroom/classroom.vue#L211-L228`）
- **[api_mutation]** `/admin/onlineClassroom/move`：排序变更写接口：点击排序号由 confirmSortOrder 直接调用，拖拽落位由 initDraggableUtil 的 apiMethod 回调调用，参数均为 shId + id + sortOrder。（`src/views/column/classroom/classroom.vue#L285`, `src/utils/sortOrder.js#L98-L104`）
- **[route_navigation]** `column__classroomUpdate`：「添加视频课程」与行内「编辑」通过 this.$router.push({path: '/column/classroomUpdate', query}) 跳转，编辑时携带 id=课程ID。（`src/views/column/classroom/classroom.vue#L180-L186`）
- **[route_navigation]** `column__classroomCategory`：「编辑栏目」通过 this.$router.push({path: '/column/classroomCategory', query: {}}) 跳转栏目树维护页。（`src/views/column/classroom/classroom.vue#L188-L193`）
- **[shared_component_open]** `comp__components__column__DraggedSvg`：拖拽手柄组件 DraggedSvg 以条件渲染方式挂载在表格首列（v-if="!!categorySn"），为 Sortable 提供 .draggedSvg 抓取柄，自身不含任何接口调用。（`src/views/column/classroom/classroom.vue#L33-L35`, `src/components/column/DraggedSvg.vue#L1-L19`）
- **[other]** `src/utils/sortOrder.js#initDraggableUtil`：mounted 阶段在表格 tbody 上绑定 Sortable 实例（DOM 事件监听 + 拖拽自动滚动 + 3 秒节流定时器复位 isThrottled）；源码中未见对应的 destroy 调用，实例随路由切换回收。（`src/views/column/classroom/classroom.vue#L164-L174`, `src/utils/sortOrder.js#L45-L127`）

- **边界/异常**：置顶功能（onTop 方法，切换 onTop 字段） → 模板中「置顶」整列早在第 70–77 行被注释掉，onTop({id, title, onTop}) 在模板与脚本中均无任何绑定入口——属未绑定的死代码，不可达，实际无法触发置顶/取消置顶。（`src/views/column/classroom/classroom.vue#L70-L77`, `src/views/column/classroom/classroom.vue#L203-L209`）
- **边界/异常**：点击 el-tabs 的「课程列表」标签（@tab-click="handleClick"） → handleClick 内只有 if (this.activeName === 'consult') 的空分支，页面也仅注册了一个 name="1" 的 tab，故点击标签没有任何业务行为。（`src/views/column/classroom/classroom.vue#L3-L4`, `src/views/column/classroom/classroom.vue#L175-L178`）
- **边界/异常**：confirmSortOrder 时排序号为空字符串 → 提示「请输入正确的排序号！」并直接 return，不发起 /admin/onlineClassroom/move 请求，编辑态保留。（`src/views/column/classroom/classroom.vue#L272-L273`）
- **边界/异常**：输入的排序号与该行原 sortOrder 相同 → 把 updateSortOrderObj.id 与 sortOrder 清空后 return，不发起请求（避免无意义的 move 调用）。（`src/views/column/classroom/classroom.vue#L274-L279`）
- **边界/异常**：/admin/onlineClassroom/list 返回 errno !== 0 → this.$message.warning(res.errmsg) 后 return，this.list 与 this.total 不更新，且 tableLoading 不会被复位为 false；若请求本身 reject（classroomList 只挂了 .then、没有 .catch），then 回调不执行，tableLoading 同样停留在 true 且无人兜底（未捕获 rejection）。（`src/views/column/classroom/classroom.vue#L245-L252`）
- **边界/异常**：在「删除」或「上线/下线」的二次确认弹窗中点「取消」 → remove / online 都是 async 方法且只写 await this.$confirm(...)，没有 try/catch：取消会让该 Promise reject 成为未捕获 rejection（控制台 Uncaught (in promise)），其后的 classroomUpdateApi 不会执行，列表、total 与 tableLoading 均不受影响。（`src/views/column/classroom/classroom.vue#L195-L201`, `src/views/column/classroom/classroom.vue#L211-L217`）
- **边界/异常**：未选择栏目（this.categorySn 为空） → 序号列只显示 $index + 1 + (page - 1) * size 的跨页连续行号，且首列拖拽手柄不渲染（v-if="!!categorySn"），此时无法通过拖拽调整排序，只能用其它筛选方式浏览列表。（`src/views/column/classroom/classroom.vue#L33-L38`）
- **边界/异常**：触发 onEnd 时 isThrottled 为 true（落位成功后的 3 秒窗口内重复拖拽，或距最后一次 onMove 自动滚动节流不足 100ms） → onEnd 首行判断 enableThrottle && isThrottled 成立，提示「操作过于频繁，请过3秒再试」并把 list 深拷贝后清空重推，不发起排序请求。（`src/utils/sortOrder.js#L82-L91`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：拖拽落位时对 /admin/onlineClassroom/move 的调用由 initDraggableUtil 以 apiMethod 参数动态回调发起，不是页面内的静态调用点，失败回滚与节流分支完全依赖运行时拖拽事件；契约只把 confirmSortOrder 这一静态调用点登记为 c004。（`src/utils/sortOrder.js#L98-L124`, `src/views/column/classroom/classroom.vue#L169-L174`）
- **[conditional_shared_component]**（`refId=None`）：共享组件 DraggedSvg 仅在 !!categorySn 时随表格列渲染，仅为 Sortable 提供 .draggedSvg 抓取柄、自身无接口；Sortable 容器通过 document.querySelector('.el-table__body-wrapper tbody') 获取，源码中未见组件销毁时调用 destroy 的逻辑。（`src/views/column/classroom/classroom.vue#L33-L35`, `src/utils/sortOrder.js#L39-L43`）
