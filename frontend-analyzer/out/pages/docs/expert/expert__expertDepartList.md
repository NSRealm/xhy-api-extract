# `/expert/expertDepartList` — 专家管理 > 离库专家

- **`pageId`**：`expert__expertDepartList` · **菜单域**：`expert` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/expert/expertDepartList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3357-L3364`

## 一、页面概览

「离库专家」页（/expert/expertDepartList）位于「专家管理 -> 离库专家」，展示已离库（status:1）的专家名单与离库时间，核心能力是把专家「重新入库」。左侧菜单显隐由后端 res.path 匹配动态重算，但已登录管理员可直接按 URL 直达、无 meta.adminPerm 级别限制。首屏 created 先直接调用 getList()（不 await）发起 /admin/expert/list 拉取离库名单，再 await /admin/classification/getList 拉全量专家分类供多选筛选，两个请求并发进行。表格由共享组件 xhy-table + field-table-column + custom-table-column 承载，支持单条「重新入库」、多选「批量重新入库」（按选中 id 逐条串行调用 departRecover）、跳转「专家编辑」以及「返回」专家列表页。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「专家管理 -> 离库专家」进入 /expert/expertDepartList；另一入口是「专家管理 -> 专家库」页右上「更多功能」下拉中的「离库专家」项（:command="11" → changeBatchOperation 的 case 11 调 goExpertDepartList，该项受 canEditExpert 控制显示）。页面右上「返回」按钮 push 回 /expert/expertList；已登录管理员也可直接按 URL 访问。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/expert/expertDepartList`） · 静态隐藏：`False`
- 静态路由未声明隐藏（staticHidden: false）且未配置 meta.adminPerm，仅声明 meta.title「离库专家」
- 左侧菜单显隐由 permission.js 第 42–44 行按后端 ChamberDetail 下发的 role 路由与本地 asyncRouterMap 比对后重算 child.meta.hidden：后端返回 /expert/expertDepartList 时左侧菜单显示，未返回时隐藏（只影响左侧菜单展示，不影响路由注册与 URL 直达）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 免登录白名单内，进入前须通过登录态校验，未登录时重定向至 /login
- 登录后动态路由全量注册，beforeEach 不按 res.path 拦截 URL 直达，且本路由无 meta.adminPerm 级别限制、无 proRouter 物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 「批量重新入库」入口位于 xhy-table 的 #batch 插槽 batch-btn-wrap 内，自身无 v-if / :disabled；但 xhy-table 模板对整个 batch-wrap 有 v-if="showBatch"，而 showBatch = selectedRows.length && $slots.batch && $slots.batch.length，因此未勾选任何行时该入口整体不渲染，勾选至少 1 行后才出现。batchRecover 内 if (!selectCount) 的「请选择至少1条记录！」提示在正常 UI 操作下不可达，只有代码直接调用该方法时才会出现
- 操作列「编辑」「重新入库」按钮逐行常显、无可见性或禁用条件；「编辑」在 row.id 或 row.userId 缺失时静默 return
- 列表动态列按 custom-table-column 回传的 tableColumn 渲染，每列受 v-if="column.show" 控制；username/mobile 列固定左侧，操作列固定右侧宽 150px
- 头部「离库专家数：{{ total }}」直接展示 /admin/expert/list 返回的 data.total
- 专家分类多选下拉（clearable + multiple + collapse-tags）的选项来自 /admin/classification/getList 返回的 data.list（type:1、page:1、size:10000）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 3 条 xhy-api 后端接口契约（/admin/expert/list、/admin/expert/departRecover、/admin/classification/getList），均需经 Spring Security AuthenticationFilter + TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装自动注入 shId / branchId 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 第一行调用 getList()（未加 await）：buildSearchParams 组装 query 的 page/size/keyword、固定 status:1、$getShId()，并在 expertTagIds.length > 0 时追加 tagIds 数组，随后以 JSON POST 请求 /admin/expert/list；发包前先把 tableLoading 置 true。（覆盖 `callId`: expert__expertDepartList__c001__expertDepartList）；结果：errno === 0 时 list = res.data.list、total = res.data.total（头部「离库专家数」）并复位 tableLoading；该请求按源码顺序先发起且未被 await 阻塞，与下一步的分类请求异步并发完成。 （证据：`src/views/expert/expertDepartList.vue#L128-L131`, `src/views/expert/expertDepartList.vue#L166-L176`, `src/views/expert/expertDepartList.vue#L154-L164`）
2. **[created]** 条件：无条件（created 内以 await 等待本请求返回；此前的 getList() 未 await，两个请求在首屏并发发起） → await this.getExpertTagList()：以 shId、type:1、page:1、size:10000 发起 GET /admin/classification/getList，取 res?.data?.list 填充 expertTagList，并返回 {label: item.tagName, value: item.id} 数组。（覆盖 `callId`: expert__expertDepartList__c004__classificationList）；结果：专家分类多选下拉获得选项；errno !== 0 时弹出 warning(res.errmsg) 并 return []，expertTagList 保持为空数组，created 在该 await 完成后结束。 （证据：`src/views/expert/expertDepartList.vue#L273-L288`, `src/views/expert/expertDepartList.vue#L130`）

## 四、用户核心交互流

### 按专家分类多选筛选离库专家（`flow_search_by_tag`）
- **触发入口**：`专家分类下拉（请选择专家分类（可多选））` / `@change="_search"`（`src/views/expert/expertDepartList.vue#L6-L14`）
- **前置条件**：expertTagList 已由 /admin/classification/getList 填充出可选分类；下拉为 multiple + collapse-tags + clearable，选中项写入 expertTagIds
  1. 条件：无条件 → 触发 _search()：先把 query.page 重置为 1，再调用 getList()；buildSearchParams 在 expertTagIds && expertTagIds.length > 0 成立时追加 params.tagIds = expertTagIds，重新请求 /admin/expert/list。（`callId`: expert__expertDepartList__c001__expertDepartList） → 结果：列表按所选分类过滤并回到第 1 页，total 同步刷新。 （`src/views/expert/expertDepartList.vue#L6-L14`, `src/views/expert/expertDepartList.vue#L178-L181`, `src/views/expert/expertDepartList.vue#L154-L164`）

### 按姓名/职称/从事专业关键字搜索离库专家（`flow_search_by_keyword`）
- **触发入口**：`搜索框「姓名、职称、从事专业搜索」及追加的放大镜按钮` / `@input="_search" / @clear="requestListBySearch" / @keyup.enter.native="requestListBySearch" / @click="requestListBySearch"`（`src/views/expert/expertDepartList.vue#L17-L21`）
- **前置条件**：keyword 输入框设 maxlength="20" 且 clearable；输入过程直接触发 _search；清空、回车与点击放大镜走 requestListBySearch（先合并更多搜索条件）
  1. 条件：仅在输入框内容变化（@input）时 → 每次输入触发 _search()：query.page 置 1 后 getList()；buildSearchParams 在 keyword 非空时保留 keyword，否则执行 delete params.keyword。（`callId`: expert__expertDepartList__c001__expertDepartList） → 结果：列表随输入实时按关键字重新查询（无防抖，每次输入触发一次请求）。 （`src/views/expert/expertDepartList.vue#L19`, `src/views/expert/expertDepartList.vue#L178-L181`, `src/views/expert/expertDepartList.vue#L154-L164`）
  2. 条件：仅在 @clear / @keyup.enter.native / 点击追加搜索按钮时 → 调用 requestListBySearch(type)：先读 this.$refs.moreSearch?.getRequestMoreParams(this.searchFields || []) 合并 searchCondition 与 params 到 moreSearchParams；type === 'created' 时直接 getList()，否则走 _search() 重置页码后 getList()。（`callId`: expert__expertDepartList__c001__expertDepartList） → 结果：意图是携带更多搜索条件查询列表；但本页模板未挂载 MoreSearch，读取 moreParams.searchCondition 时会抛 TypeError（详见 edgeCasesAndErrors 第 1 条），实际生效的是 @input 直连的 _search 路径。 （`src/views/expert/expertDepartList.vue#L183-L191`, `src/views/expert/expertDepartList.vue#L17-L21`）

### 翻页与切换每页条数（`flow_pagination`）
- **触发入口**：`分页器（total / sizes / prev / pager / next）` / `@current-change="getList" / @size-change="_search"`（`src/views/expert/expertDepartList.vue#L73-L77`）
- **前置条件**：分页器 page-sizes 取自全局注册的 mixin（src/common/mixins/commonMixins.js 的 pageSizeArrayMixin，main.js 用 Vue.mixin 注册；本页本地 mixin src/common/mixin.js 未定义该字段）；current-page.sync 绑定 query.page、page-size.sync 绑定 query.size
  1. 条件：仅在用户切换页码或每页条数时 → 切换页码时直接 getList()（保留当前 page/size）；切换每页条数时先 _search() 把 query.page 重置为 1 再 getList()；两者在 buildSearchParams 中携带 shId、status:1、page、size 请求 /admin/expert/list。（`callId`: expert__expertDepartList__c001__expertDepartList） → 结果：按新的 page/size 重新加载列表并刷新 total。 （`src/views/expert/expertDepartList.vue#L73-L77`, `src/views/expert/expertDepartList.vue#L166-L176`）

### 单条专家重新入库（`flow_recover_single`）
- **触发入口**：`重新入库` / `@click="expertRecover(scope.row)"`（`src/views/expert/expertDepartList.vue#L67`）
- **前置条件**：行数据 row.id 存在（方法首行 if (!row.id) return; 否则静默退出）；二次确认框「确定要将专家"{row.username}"重新入库吗？」，确认按钮文案「确定入库」
  1. 条件：仅在行 row.id 存在且用户在确认框点击「确定入库」时 → 以 {id: row.id} 以 application/x-www-form-urlencoded POST /admin/expert/departRecover，按 res.errno 选择 $message 类型（errno === 0 用 success，否则 warning），提示文案取 res.errmsg。（`callId`: expert__expertDepartList__c002__expertDepartRecover） → 结果：入库结果以 message 提示呈现。 （`src/views/expert/expertDepartList.vue#L204-L220`）
  2. 条件：仅在 res.errno === 0 时 → 调用 this.getList() 重新拉取 /admin/expert/list，被重新入库的专家从离库名单消失。（`callId`: expert__expertDepartList__c001__expertDepartList） → 结果：列表与「离库专家数」同步更新。 （`src/views/expert/expertDepartList.vue#L213-L216`, `src/views/expert/expertDepartList.vue#L166-L176`）

### 批量重新入库选中的离库专家（`flow_recover_batch`）
- **触发入口**：`批量重新入库` / `@click="batchRecover"（xhy-table #batch 插槽内的 span）`（`src/views/expert/expertDepartList.vue#L29-L33`）
- **前置条件**：已在表格勾选至少 1 条记录（selectedRows 由 xhy-table 的 @selection-change="handleSelectionChange" 维护，selectedIds 为其 id 映射）；未勾选任何行时 xhy-table 的 showBatch 为假，#batch 插槽（批量入口）整体不渲染；二次确认框「确定要将选中的 {selectCount} 位专家重新入库吗？」
  1. 条件：仅在 selectedIds.length 为 0（未勾选）时；该状态在正常 UI 操作下不可达 → 直接 return this.$message.warning('请选择至少1条记录！')，不发起任何请求，也不打开确认框。由于 xhyTable 的 batch-wrap 带 v-if="showBatch"，且 showBatch = selectedRows.length && $slots.batch && $slots.batch.length，未勾选任何行时「批量重新入库」入口本身不渲染，因此这条断言分支只有代码直接调用 batchRecover() 时才会走到，属防御性死分支。 → 结果：无勾选时用户看不到批量入口，不会收到该提示；该 warning 分支为死代码，仅在程序化调用时触发。 （`src/views/expert/expertDepartList.vue#L222-L226`, `src/components/xhyTable/xhyTable.vue#L4-L7`, `src/components/xhyTable/xhyTable.vue#L41-L45`）
  2. 条件：仅在已勾选记录且用户在确认框点击「确定入库」时 → 先开启 lock 全屏 loading（文案「批量重新入库中...」），随后 for (let id of this.selectedIds) 逐条 await expertDepartRecover({id})；每条按 res.errno === 0 累加 successCount，单条异常 catch 内 console.error 后继续循环。（`callId`: expert__expertDepartList__c003__expertDepartRecover） → 结果：循环结束后关闭 loading，提示「成功重新入库 {successCount} 位专家」；successCount 只统计成功条数，失败记录不单独提示（部分成功也走成功提示）。 （`src/views/expert/expertDepartList.vue#L233-L251`）
  3. 条件：无条件（循环结束后） → 调用 getList() 刷新列表，并执行 removeSelection() → this.$refs.Table.clearSelection() 清空 xhy-table 勾选。（`callId`: expert__expertDepartList__c001__expertDepartList） → 结果：列表刷新且多选状态被清空，可继续下一批操作。 （`src/views/expert/expertDepartList.vue#L252-L253`, `src/views/expert/expertDepartList.vue#L259-L261`）

### 跳转专家编辑页（`flow_expert_edit`）
- **触发入口**：`编辑` / `@click="expertEdit(scope.row)"`（`src/views/expert/expertDepartList.vue#L66`）
- **前置条件**：row.id 与 row.userId 均存在，否则 if (!row.id || !row.userId) return; 静默退出
  1. 条件：仅在 row.id 与 row.userId 均存在时 → this.$router.push({path: '/expert/expertEdit', query: {id: row.id, userId: row.userId}}) 跳转专家编辑页。 → 结果：进入专家编辑路由，携带 id 与 userId 查询参数。 （`src/views/expert/expertDepartList.vue#L193-L202`）

### 返回专家列表（`flow_back_to_expert_list`）
- **触发入口**：`返回` / `@click="goBack"`（`src/views/expert/expertDepartList.vue#L22`）
  1. 条件：无条件 → goBack() 执行 this.$router.push({path: '/expert/expertList'})。 → 结果：跳转到专家列表页（离库名单的反向入口）。 （`src/views/expert/expertDepartList.vue#L267-L271`）

### 调整列表动态列配置（`flow_update_table_columns`）
- **触发入口**：`操作列表头的列配置控件（custom-table-column）` / `@updateTableColumns="updateTableColumns"`（`src/views/expert/expertDepartList.vue#L61-L62`）
- **前置条件**：custom-table-column 以 :list-type="4" :sub-type="1" subject-id="0" 挂载，内部调用 updateListColumns（src/api/activity.js → /admin/listColumnConfig/updateListColumns）保存列配置
  1. 条件：无条件 → 接收 custom-table-column 回传的 newTableColumns，先深拷贝到局部 list，把 this.tableColumn 置空，再在 $nextTick 中重新赋值；item.sortable 为真时改写为 'custom'（el-table 不再本地排序，改为等待页面处理 sort-change）。但本页没有给 xhy-table 传 @sort-change 监听、buildSearchParams 也不含 sortField/sortType，点击列头排序不会发起新的查询，也没有真正的后端排序动作。 → 结果：表格按最新列配置重建，列显隐生效；排序列头可点击但没有 sort-change 监听承接，不会产生请求或真正的后端排序。 （`src/views/expert/expertDepartList.vue#L143-L152`, `src/views/expert/expertDepartList.vue#L41-L51`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `expert__expertDepartList__c001__expertDepartList` | 初始化/加载 | `POST /admin/expert/list` | `d9bac4e31b547618bc29316e62d04eb19063071159e5ab906333f1f05d8f4e0c` | - | `src/views/expert/expertDepartList.vue#L169` |
| `expert__expertDepartList__c002__expertDepartRecover` | 重新入库 | `POST /admin/expert/departRecover` | `f200cca135c9b733be1c2963336e18f74be8505f5cbe10d5f8a64f444bd13f92` | if (!row.id) return; | `src/views/expert/expertDepartList.vue#L212` |
| `expert__expertDepartList__c003__expertDepartRecover` | 批量重新入库 | `POST /admin/expert/departRecover` | `f200cca135c9b733be1c2963336e18f74be8505f5cbe10d5f8a64f444bd13f92` | if (!selectCount) { return this.$message.warning('请选择至少1条记录！'); } | `src/views/expert/expertDepartList.vue#L242` |
| `expert__expertDepartList__c004__classificationList` | getExpertTagList | `GET /admin/classification/getList` | `965f01305ce57eca1eed12ea263c3adaeace41e3e5ee142ae1e3a17804b2c62b` | - | `src/views/expert/expertDepartList.vue#L280` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `expert__expertDepartList__c001__expertDepartList` | `data.list` | `list` | 是 | - | `src/views/expert/expertDepartList.vue#L172` |
| `expert__expertDepartList__c001__expertDepartList` | `data.total` | `total` | 是 | - | `src/views/expert/expertDepartList.vue#L174` |
| `expert__expertDepartList__c004__classificationList` | `data.list` | `list` | 是 | - | `src/views/expert/expertDepartList.vue#L285` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`conditional`）
  - `comp__components__xhyTable__fieldTableColumn`（`src/components/xhyTable/fieldTableColumn.vue`，确定性：`conditional`）
  - `comp__components__table__CustomTableColumn`（`src/components/table/CustomTableColumn.vue`，确定性：`confirmed`）
  - `comp__components__util__moreSearch`（`src/components/util/moreSearch.vue`，确定性：`candidate`）
- **跨页跳转**：
  - `push` → `expert__expertEdit`（参数：id, userId，`src/views/expert/expertDepartList.vue#L195-L201`）
  - `push` → `expert__expertList`（参数：无，`src/views/expert/expertDepartList.vue#L268-L270`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyTable__xhyTable`：表格容器组件承载 :data="list"、:row-key、行选择与 #batch/#column 插槽；批量重新入库结束后通过 ref="Table" 调用其 clearSelection() 清空勾选。（`src/views/expert/expertDepartList.vue#L27-L33`, `src/views/expert/expertDepartList.vue#L259-L261`）
- **[shared_component_open]** `comp__components__xhyTable__fieldTableColumn`：动态列单元格渲染组件，按 :row + :column + :record-id 输出每个字段的展示内容，单元格内容仍由该组件内部按字段类型决定。（`src/views/expert/expertDepartList.vue#L45-L49`）
- **[shared_component_open]** `comp__components__table__CustomTableColumn`：操作列表头的列配置组件（list-type=4、sub-type=1、subject-id=0），内部调用 updateListColumns（/admin/listColumnConfig/updateListColumns）保存用户列配置，并通过 updateTableColumns 事件把最新列定义回传给页面。（`src/views/expert/expertDepartList.vue#L58-L63`, `src/api/activity.js#L468-L470`）
- **[api_mutation]** `/admin/expert/departRecover`：「重新入库」与「批量重新入库」的写操作，批量场景按选中 id 逐条串行调用并在成功后刷新列表；接口仅返回 errno/errmsg，无回写数据。（`src/views/expert/expertDepartList.vue#L212`, `src/views/expert/expertDepartList.vue#L240-L249`）
- **[route_navigation]** `expert__expertEdit`：操作列「编辑」→ expertEdit → push /expert/expertEdit（query: id、userId）。（`src/views/expert/expertDepartList.vue#L193-L202`）
- **[route_navigation]** `expert__expertList`：右上「返回」→ goBack → push /expert/expertList，回到专家列表页。（`src/views/expert/expertDepartList.vue#L267-L271`）

- **边界/异常**：点击搜索框追加的放大镜、清空（@clear）或回车（@keyup.enter.native）触发 requestListBySearch → 模板并未渲染 MoreSearch 组件（模板中无 <MoreSearch> 标签、也无 ref="moreSearch"，MoreSearch 只在 import 与 components 中注册），this.$refs.moreSearch 恒为 undefined，`moreParams.searchCondition` 处会抛 TypeError；这条读更多搜索条件的路径实为无入口/不可用，实际生效的是 @input 直连的 _search。（`src/views/expert/expertDepartList.vue#L17-L21`, `src/views/expert/expertDepartList.vue#L92-L102`, `src/views/expert/expertDepartList.vue#L183-L191`）
- **边界/异常**：/admin/expert/list 返回 errno !== 0 → this.$message.warning(res.errmsg) 后直接 return，tableLoading 停留在 true（getList 只在成功分支复位），列表与 total 保持旧值。（`src/views/expert/expertDepartList.vue#L166-L176`）
- **边界/异常**：/admin/classification/getList 返回 errno !== 0 → 弹出 warning(res.errmsg) 并 return []，expertTagList 保持空数组，专家分类下拉无任何选项。（`src/views/expert/expertDepartList.vue#L281-L284`, `src/views/expert/expertDepartList.vue#L285-L287`）
- **边界/异常**：expertEdit 触发时 row.id 或 row.userId 缺失 → 方法首行 `if (!row.id || !row.userId) return;` 静默退出，不跳转、无任何提示。（`src/views/expert/expertDepartList.vue#L193-L195`）
- **边界/异常**：批量重新入库循环中某一条 departRecover 抛异常 → catch 内仅 console.error('重新入库失败:', e)，不中断循环；最终提示的成功数只统计 errno === 0 的条数，失败记录不单独提示。（`src/views/expert/expertDepartList.vue#L240-L251`）
- **边界/异常**：用户在「重新入库」/「批量重新入库」的 $confirm 确认框点击取消 → $confirm reject 被 try/catch 捕获并静默处理（源码注释「用户取消操作」），不发起请求、无提示。（`src/views/expert/expertDepartList.vue#L217-L219`, `src/views/expert/expertDepartList.vue#L254-L256`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：候选级共享组件 MoreSearch（契约记录其内部 8 个接口：getPhoneArea、regionList、searchAbleFields、classificationList、getDataList、branchList、previewStatFields 等）虽在 import/components 中注册，但本页模板未挂载，因此其内部接口不会随本页渲染触发，内部交互细节也未在本页切片内展开。（`src/views/expert/expertDepartList.vue#L92-L102`, `src/views/expert/expertDepartList.vue#L183-L191`）
- **[conditional_shared_component]**（`refId=None`）：custom-table-column 内部接口（保存列配置 POST /admin/listColumnConfig/updateListColumns、初始化时读取已保存配置 GET /admin/listColumnConfig/getListColumns，定义在 src/api/activity.js）未计入本页 apiCalls，只在组件内部调用；本页脚本只处理其 @updateTableColumns 回传的列定义，字段顺序/默认列等内部逻辑未展开。（`src/views/expert/expertDepartList.vue#L58-L63`, `src/views/expert/expertDepartList.vue#L143-L152`, `src/api/activity.js#L464-L470`）
