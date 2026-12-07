# `/column/classroomCategory` — 平台版块 > 编辑课程栏目

- **`pageId`**：`column__classroomCategory` · **菜单域**：`column` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/column/classroom/classroomCategory.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2786-L2793`

## 一、页面概览

「编辑课程栏目」页（/column/classroomCategory）位于「平台版块 -> 编辑课程栏目」，用 el-tree 维护在线课堂的栏目树（排序号、栏目名称、栏目类型、上下线状态）。左侧菜单显隐由后端 res.path 动态重算，本路由无 meta.adminPerm，已登录管理员可直接通过 URL 访问。创建时调用 /admin/infoApp/category/categoryList（parentSn=0、online=false、type=2）拉取整棵栏目树；页内支持添加顶级/下级栏目、编辑、删除（/admin/infoApp/category/delete）、上下线（/admin/infoApp/category/{online|downLine}）。排序号编辑交给共享组件 sort-order-update，其内部通过 /infoApp/category/move 落地并在成功后触发页面重新拉取栏目树；「返回」按钮先关闭当前标签页再回退上一页（一般回到 /column/classroom）。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「平台版块 -> 编辑课程栏目」进入 /column/classroomCategory；更常见的入口是「在线课堂」列表页（/column/classroom）与课程编辑页（/column/classroomUpdate）上的「编辑栏目」按钮跳转。已登录管理员也可直接输入 URL 访问。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/column/classroomCategory`） · 静态隐藏：`False`
- 静态路由表中本路由未声明 hidden、也未配置 meta.adminPerm（src/router/index.js#L2786-L2793），因此不属于写死权限菜单
- 左侧导航显隐由 permission.js 的 getAddRoute 在拿到后端菜单数据后逐个子路由重算 child.meta.hidden（src/permission.js#L42-L44）：后端返回 /column/classroomCategory 时菜单显示，未返回时隐藏；该计算只影响左侧导航展示，不影响路由注册与访问

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 whiteList 内且 requiresLogin=true，未登录访问会被 permission.js 重定向到 /login（src/permission.js#L158-L168）
- 登录后动态路由经 loadChamberRoutes 全量 addRoutes 注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截；本路由没有 adminPerm，不会重定向到 /dashboard/home，故不按后端菜单路径拦截 URL 直达（src/permission.js#L170-L178）

### 2.3 页内控件门控（`uiElementGuards`）
- 节点「添加下级」按钮仅在 isList === 2（栏目列表类型）时渲染（v-if="isList === 2"），课程列表类型节点没有该按钮（src/views/column/classroom/classroomCategory.vue#L40-L42）
- 状态列的 el-switch 只有 :value="!!data.online" 用于展示，切换动作由外层 <span @click.stop="hasOnline(data)"> 承担（源码未绑定 switch 的 change 事件）（src/views/column/classroom/classroomCategory.vue#L34-L38）
- 顶部「栏目总数」显示当前树数据长度 {{ list.length }}，树加载中由 v-loading="loading" 覆盖（src/views/column/classroom/classroomCategory.vue#L4-L11）
- 弹窗标题按 categoryObj.id 切换：有 id 为「编辑课程栏目」，否则「添加课程栏目」（src/views/column/classroom/classroomCategory.vue#L50）
- 「栏目类型」单选仅在新增且 dataEdit 为空时渲染（v-if="!categoryObj.id && !dataEdit"），因此「添加下级」进入的新增弹窗没有类型选项（src/views/column/classroom/classroomCategory.vue#L56-L61）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页共 5 处前端调用点，其中 4 处命中后端契约（对应 4 条去重后端路由，属`xhy-info-service` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。其余 1 处调用（/admin/infoApp/category/{*}（UNMATCHED_FRONTEND_ONLY））未匹配到后端 v1 契约路由，其服务端鉴权策略暂无法基于后端契约断言。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 调用 getCategoryList()：先组参 {shId: this.$getShId(), parentSn: 0, online: false, type: 2}（只取顶级栏目，type=2 对应课程栏目），再把 this.loading 置 true，await newsCategoryList(params) 返回后立即复位 loading（早于 errno 判断）。（覆盖 `callId`: column__classroomCategory__c001__newsCategoryList）；结果：res.errno !== 0 时 this.$message.warning(res.errmsg) 后 return，this.list 不更新；成功则取 list = res.data || []，逐项设置 isLeaf = isList !== 2（非「栏目列表」类型视为叶子）后赋给 this.list，交给 el-tree（props: isLeaf='isLeaf'、children='list'、node-key='id'）渲染，每个节点的排序号列挂载共享组件 sort-order-update。 （证据：`src/views/column/classroom/classroomCategory.vue#L111-L113`, `src/views/column/classroom/classroomCategory.vue#L137-L155`, `src/views/column/classroom/classroomCategory.vue#L20-L30`）

## 四、用户核心交互流

### 添加顶级或下级课程栏目（`flow_add_category`）
- **触发入口**：`右上「添加」按钮 / 节点操作列「添加下级」按钮` / `@click="clickCategoryAdd(1)" / @click.stop="clickCategoryAdd(2, data)"`（`src/views/column/classroom/classroomCategory.vue#L6`, `src/views/column/classroom/classroomCategory.vue#L41-L42`）
- **前置条件**：「添加下级」仅在 isList === 2 的节点上渲染；「栏目类型」单选仅在 dataEdit 为空（顶级添加）时可见
  1. 条件：无条件 → clickCategoryAdd(level, parentData)：this.tit = '添加课程栏目'；this.dataEdit = parentData；重置 this.categoryObj = {parentSn: parentData?.categorySn || 0, type: 2, categoryName: '', id: '', isList: 1, orderSort: ''}，随后 categoryVis = true 打开弹窗。 → 结果：弹出「添加课程栏目」对话框：顶级添加时 parentSn=0 且显示栏目类型单选（默认「课程列表」isList=1），添加下级时 parentSn 为父节点 categorySn 且隐藏类型单选。 （`src/views/column/classroom/classroomCategory.vue#L157-L171`, `src/views/column/classroom/classroomCategory.vue#L50-L61`）
  2. 条件：仅在 this.categoryObj.categoryName 非空时 → opt()：栏目名称为空则提示「请输入栏目名称」并 return；因 categoryObj.id 为空，api 取 categoryAdd，以 categoryAdd(JSON.stringify({...this.categoryObj, online: 1, type: 2, shId: this.$getShId()})) 提交到 /infoApp/category/add。（`callId`: column__classroomCategory__c002__categoryAdd） → 结果：按 res.errno 弹 success/warning 提示；成功后关闭弹窗，若 res.data.id 存在则设置 res.data.isLeaf = res.isList !== 2 并 this.$refs.tree.append(res, this.dataEdit) 把新栏目挂到当前节点（顶级时挂到根），无需重新请求列表。 （`src/views/column/classroom/classroomCategory.vue#L189-L207`）

### 编辑课程栏目名称（`flow_edit_category`）
- **触发入口**：`节点操作列「编辑」按钮` / `@click.stop="categoryEdit(data, level)"`（`src/views/column/classroom/classroomCategory.vue#L43`, `src/views/column/classroom/classroomCategory.vue#L173-L186`）
- **前置条件**：节点数据带 id（categoryEdit 内 if (!parentData.id) return）
  1. 条件：仅在 parentData.id 非空时 → categoryEdit(parentData)：this.dataEdit = parentData；this.tit = '编辑课程栏目'；重置 this.categoryObj = {id: parentData.id, categoryName: parentData.categoryName, parentSn: parentData?.parentSn || 0, isList: parentData.isList}，categoryVis = true 打开弹窗。 → 结果：弹窗标题为「编辑课程栏目」，只可修改栏目名称（类型单选因 categoryObj.id 非空而隐藏）。 （`src/views/column/classroom/classroomCategory.vue#L173-L186`, `src/views/column/classroom/classroomCategory.vue#L50-L61`）
  2. 条件：仅在 this.categoryObj.categoryName 非空时 → opt()：因 categoryObj.id 非空，api 取 categoryUpdate，以 categoryUpdate(JSON.stringify({...this.categoryObj, online: 1, type: 2, shId: this.$getShId()})) 提交到 /infoApp/category/update。（`callId`: column__classroomCategory__c003__categoryUpdate） → 结果：成功后关闭弹窗，并把 this.categoryObj 的每个键逐字段回写到 this.dataEdit（即 el-tree 的节点数据对象），不重新请求栏目列表。 （`src/views/column/classroom/classroomCategory.vue#L189-L206`）

### 取消添加/编辑弹窗（`flow_cancel_dialog`）
- **触发入口**：`弹窗底部「取 消」按钮` / `@click="categoryVis = false"`（`src/views/column/classroom/classroomCategory.vue#L64-L65`）
- **前置条件**：弹窗已打开（categoryVis === true）
  1. 条件：无条件 → 直接把 categoryVis 置 false 关闭弹窗，不调用任何接口，也不回写 categoryObj 到树数据。 → 结果：弹窗关闭，栏目树保持不变；下次打开弹窗时 categoryObj 会被 clickCategoryAdd / categoryEdit 重新赋值。 （`src/views/column/classroom/classroomCategory.vue#L64-L67`）

### 删除课程栏目（`flow_delete_category`）
- **触发入口**：`节点操作列「删除」按钮` / `@click.stop="categoryDel(data, node)"`（`src/views/column/classroom/classroomCategory.vue#L44`, `src/views/column/classroom/classroomCategory.vue#L210-L221`）
- **前置条件**：二次确认弹窗文案：您确定要删除吗？删除后关联数据会丢失且不可恢复，请谨慎操作！
  1. 条件：仅在 $confirm 被确认后 → categoryDel(data, node)：await this.$confirm(...) 通过后组参 {shId: this.$getShId(), id: data.id}，await categoryDetele(params) 提交到 POST /infoApp/category/delete。（`callId`: column__classroomCategory__c004__categoryDetele） → 结果：按 res.errno 弹 success/warning 提示；errno === 0 时调用 getCategoryList() 重新拉取整棵栏目树（未使用传入的 node 做 el-tree 局部移除）。 （`src/views/column/classroom/classroomCategory.vue#L210-L221`, `src/views/column/classroom/classroomCategory.vue#L137-L155`）

### 切换栏目上线/下线（`flow_toggle_online`）
- **触发入口**：`节点「状态」列的开关（外层 span 可点击）` / `@click.stop="hasOnline(data)"，el-switch :value="!!data.online" 仅回显`（`src/views/column/classroom/classroomCategory.vue#L34-L38`, `src/views/column/classroom/classroomCategory.vue#L223-L237`）
- **前置条件**：二次确认文案按当前状态拼接：确定要上线/下线【categoryName】吗？，下线时追加「下线后该栏目不会在小程序端显示！」
  1. 条件：仅在 $confirm 被确认后 → hasOnline(data)：解构 {id, online, categoryName}；await this.$confirm(...) 通过后按 data.online 选择路径参数 'downLine' 或 'online'，调用 categoryOnline({shId: this.$getShId(), id}, data.online ? 'downLine' : 'online')，最终请求 POST /infoApp/category/${path}。（`callId`: column__classroomCategory__c005__categoryOnline） → 结果：按 res.errno 弹提示；errno !== 0 直接 return，成功则本地执行 data.online = !online（el-switch 随 :value 立即翻转），不重新请求栏目树。 （`src/views/column/classroom/classroomCategory.vue#L223-L237`）

### 修改栏目排序号（`flow_update_sort_order`）
- **触发入口**：`节点「排序号」列（sort-order-update 组件内的排序号文本）` / `组件内 @click="updateSortOrder(row)" 进入编辑，输入框 @blur="confirmSortOrder" / @keyup.enter.native="$event.target.blur()"，成功后 @changeSortOrder="(e) => changeSortOrder(e, data)"`（`src/views/column/classroom/classroomCategory.vue#L28-L29`, `src/components/util/sortOrderUpdate.vue#L7-L19`）
- **前置条件**：组件入参：:list="node.parent.childNodes.map(item => item.data)"、:row="data"；未传 api 与 onlyStyle（走组件内部默认的 categoryMove 分支）；输入受 sortOrderInput 过滤：非数字、负数、含小数的末位字符会被回退
  1. 条件：无条件 → 组件内 updateSortOrder(row)：row.id 为空直接 return；否则把 row.id 与 orderSort（未传 orderSort prop 时取 row.orderSort）写入 updateSortOrderObj，模板切换为 el-input 并 v-focus。 → 结果：该行排序号变为可编辑输入框，原值被带入。 （`src/components/util/sortOrderUpdate.vue#L70-L74`, `src/components/util/sortOrderUpdate.vue#L8-L11`）
  2. 条件：仅在输入值与旧值不同、且 0 <= orderSort <= list.length 时 → 组件内 confirmSortOrder()：旧值相同则复位返回；onlyStyle 为 false 时先 $emit('confirmSortOrderCallback')；orderSort 为空或 < 0 提示「请输入正确的排序号！」，orderSort > this.list.length 提示「请输入正确的排序号，已超出！」；随后以 api = categoryMove 组参 {id, sortOrder} 调用 POST /infoApp/category/move（组件未传 shId，由全局 handleCommonParams 自动注入）。 → 结果：按接口 errno 弹提示；成功时 $emit('changeSortOrder', {sortOrder}) 并清空编辑态，页面 changeSortOrder() 收到事件后调用 getCategoryList() 重新拉取栏目树使新排序生效。 （`src/components/util/sortOrderUpdate.vue#L89-L136`, `src/views/column/classroom/classroomCategory.vue#L132-L135`, `src/plugins/axios.js#L226-L243`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`右上「返回」按钮` / `@click="returnBack"`（`src/views/column/classroom/classroomCategory.vue#L7`）
  1. 条件：无条件 → returnBack()：先 this.$closeTagView() 关闭当前标签页（内部 commit SET_NEED_REFRESH 并 dispatch delVisitedViews），再 this.$router.go(-1) 执行浏览器历史回退。 → 结果：当前 tab 从多标签页中移除并回退到上一页（通常回到「在线课堂」/column/classroom 列表页）。 （`src/views/column/classroom/classroomCategory.vue#L239-L242`, `src/common/index.js#L250-L260`, `src/main.js#L53-L55`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `column__classroomCategory__c001__newsCategoryList` | getCategoryList | `GET /admin/infoApp/category/categoryList` | `ccf783395dc51fb1808de0d85041086b85fe6b8c15f8f66695d149002b4ee1a4` | - | `src/views/column/classroom/classroomCategory.vue#L146` |
| `column__classroomCategory__c002__categoryAdd` | 确 定 | `POST /admin/infoApp/category/add` | `d0961dc4d15110b1685a788a03be93ca2f0c70c788cb5bd44360363c9ecdec63` | else of if (this.categoryObj.id) ; if (!this.categoryObj.categoryName) return this.$message.warning('请输入栏目名称'); | `src/views/column/classroom/classroomCategory.vue#L193` |
| `column__classroomCategory__c003__categoryUpdate` | 确 定 | `POST /admin/infoApp/category/update` | `8a222859450312aef609962110c04e24e2c6c7639319d8c5a0a2455a2745265c` | if (this.categoryObj.id) ; if (!this.categoryObj.categoryName) return this.$message.warning('请输入栏目名称'); | `src/views/column/classroom/classroomCategory.vue#L193` |
| `column__classroomCategory__c004__categoryDetele` | 删除 | `POST /admin/infoApp/category/delete` | `63f649d3870df703514ef7c53ed5befd5468f02b09af091c45a01402340652c6` | - | `src/views/column/classroom/classroomCategory.vue#L216` |
| `column__classroomCategory__c005__categoryOnline` | span | `POST /admin/infoApp/category/{*}` | `UNMATCHED_FRONTEND_ONLY` | - | `src/views/column/classroom/classroomCategory.vue#L229-L232` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `column__classroomCategory__c002__categoryAdd` | `data.isLeaf` | `isLeaf` | 是 | - | `src/views/column/classroom/classroomCategory.vue#L204` |
| `column__classroomCategory__c002__categoryAdd` | `data.isList` | `isList` | 是 | - | `src/views/column/classroom/classroomCategory.vue#L204` |
| `column__classroomCategory__c002__categoryAdd` | `data.id` | `id` | 是 | - | `src/views/column/classroom/classroomCategory.vue#L205` |
| `column__classroomCategory__c003__categoryUpdate` | `data.isLeaf` | `isLeaf` | 是 | - | `src/views/column/classroom/classroomCategory.vue#L204` |
| `column__classroomCategory__c003__categoryUpdate` | `data.isList` | `isList` | 是 | - | `src/views/column/classroom/classroomCategory.vue#L204` |
| `column__classroomCategory__c003__categoryUpdate` | `data.id` | `id` | 是 | - | `src/views/column/classroom/classroomCategory.vue#L205` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__util__sortOrderUpdate`（`src/components/util/sortOrderUpdate.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/column/classroom/classroomCategory.vue#L241`）

## 七、副作用与异常边界

- **[api_mutation]** `/admin/infoApp/category/delete`：删除栏目：categoryDel 经 $confirm 后以 {shId, id} 调用 categoryDetele，成功后整棵栏目树重新拉取。（`src/views/column/classroom/classroomCategory.vue#L210-L221`, `src/api/pc.js#L12-L14`）
- **[api_mutation]** `/admin/infoApp/category/{online|downLine}`：栏目上下线：categoryOnline(params, path) 以模板字符串 /infoApp/category/${path} 拼路径，path 按当前 data.online 取 'downLine' 或 'online'，成功后仅本地翻转 data.online。（`src/views/column/classroom/classroomCategory.vue#L229-L236`, `src/api/pc.js#L16-L18`）
- **[api_mutation]** `/infoApp/category/add`：新增栏目：opt() 在 categoryObj.id 为空时选 categoryAdd，提交 {...categoryObj, online: 1, type: 2, shId}，成功后用 el-tree 的 append 局部插入新节点。（`src/views/column/classroom/classroomCategory.vue#L192-L206`, `src/api/pc.js#L4-L6`）
- **[api_mutation]** `/infoApp/category/update`：编辑栏目：opt() 在 categoryObj.id 非空时选 categoryUpdate，提交同结构参数，成功后把结果逐字段回写到树节点数据而非刷新列表。（`src/views/column/classroom/classroomCategory.vue#L192-L206`, `src/api/pc.js#L8-L10`）
- **[api_mutation]** `/infoApp/category/move`：排序变更：由共享组件 sort-order-update 的 confirmSortOrder 内部调用 categoryMove({id, sortOrder}) 落地，页面只负责在 changeSortOrder 事件后重新拉取列表。（`src/components/util/sortOrderUpdate.vue#L118-L136`, `src/api/pc.js#L20-L22`）
- **[shared_component_open]** `comp__components__util__sortOrderUpdate`：每个 el-tree 节点的「排序号」列挂载 sort-order-update 组件，承担排序号的行内编辑、数值校验与 /infoApp/category/move 请求，并通过 changeSortOrder 事件通知父页面刷新。（`src/views/column/classroom/classroomCategory.vue#L26-L30`, `src/components/util/sortOrderUpdate.vue#L89-L136`）
- **[vuex_write]** `Vuex:tagsView（SET_NEED_REFRESH / delVisitedViews）`：「返回」时 $closeTagView() 先 commit SET_NEED_REFRESH 标记需要刷新，再 dispatch delVisitedViews 删除当前访问记录，实现关闭当前标签页。（`src/common/index.js#L250-L260`, `src/main.js#L55`）
- **[route_navigation]** `this.$router.go(-1)`：「返回」按钮在关闭标签页后执行 router.go(-1) 回退上一页（通常为 /column/classroom），属浏览器历史回退而非命名路由跳转。（`src/views/column/classroom/classroomCategory.vue#L239-L242`）

- **边界/异常**：/admin/infoApp/category/categoryList 返回 errno !== 0 → this.$message.warning(res.errmsg) 后 return，this.list 不被赋值（loading 已在 return 前复位为 false），栏目树保持原状；若 newsCategoryList 直接 reject（getCategoryList 未包 try/catch，created 也没有 await/捕获），则 await 之后的 loading = false 不会执行，loading 停在 true、栏目树为空，并产生未捕获 rejection。（`src/views/column/classroom/classroomCategory.vue#L144-L150`）
- **边界/异常**：categoryEdit 收到的节点没有 id → categoryEdit 内 if (!parentData.id) return 直接返回，不打开弹窗、不发请求。（`src/views/column/classroom/classroomCategory.vue#L173-L175`）
- **边界/异常**：opt() 时栏目名称为空 → 提示「请输入栏目名称」并 return，不发起 categoryAdd / categoryUpdate 请求，弹窗保持打开。（`src/views/column/classroom/classroomCategory.vue#L190`）
- **边界/异常**：删除或上下线时用户在 $confirm 中点了取消 → categoryDel 与 hasOnline 的 await this.$confirm(...) 都没有 try/catch 包裹，取消会让 Promise reject 直接抛到控制台（未捕获 rejection）；删除不发起 categoryDetele、上下线不发起 /infoApp/category/{path} 请求，data.online 不翻转、列表与 loading 均不变。（`src/views/column/classroom/classroomCategory.vue#L210-L211`, `src/views/column/classroom/classroomCategory.vue#L224-L232`）
- **边界/异常**：通过「添加下级」新增（dataEdit 为父节点对象） → 「栏目类型」单选因 v-if="!categoryObj.id && !dataEdit" 不渲染，isList 固定提交初始值 1（课程列表），子栏目创建后由后端返回的 res.isList 决定 isLeaf。（`src/views/column/classroom/classroomCategory.vue#L56-L61`, `src/views/column/classroom/classroomCategory.vue#L161-L168`, `src/views/column/classroom/classroomCategory.vue#L203-L205`）
- **边界/异常**：删除成功后需要移除节点 → categoryDel 的第二个参数 node 在方法体内未被引用，页面没有调用 el-tree 的 node.remove/tree.remove，而是整棵栏目树重新拉取，因此删除后光标/展开状态会重置。（`src/views/column/classroom/classroomCategory.vue#L210-L221`）
- **边界/异常**：把排序号改到超出同级栏目数量 → 共享组件 sortOrderUpdate 在 confirmSortOrder 中拦截：orderSort > this.list.length 时提示「请输入正确的排序号，已超出！」，不发起 categoryMove。（`src/components/util/sortOrderUpdate.vue#L108-L110`）
- **边界/异常**：计算属性 showJobName（按 / 与 _ 拆分会籍名称） → 模板与脚本中均无任何引用（无入口），属未绑定的死代码，渲染期不会被求值。（`src/views/column/classroom/classroomCategory.vue#L116-L128`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：共享组件 sort-order-update 在排序号确认流程中自行调用 /infoApp/category/move（categoryMove），该请求未登记在本页 apiCalls 中；组件未传 shId，依赖全局 handleCommonParams 注入，接口失败时只弹提示并保留编辑态。（`src/components/util/sortOrderUpdate.vue#L118-L136`, `src/plugins/axios.js#L226-L243`）
- **[dynamic_url_partial]**（`refId=column__classroomCategory__c005__categoryOnline`）：上下线接口路径由 categoryOnline(params, path) 运行时拼接为 /infoApp/category/${path}，path 取值 'downLine' 或 'online' 取决于当前 data.online；契约中该调用为 UNMATCHED_FRONTEND_ONLY，未匹配到后端路由定义。（`src/api/pc.js#L16-L18`, `src/views/column/classroom/classroomCategory.vue#L229-L232`）
- **[runtime_dependent]**（`refId=None`）：编辑成功采用把 categoryObj 逐字段回写 this.dataEdit（el-tree 的 :data 节点对象）的方式，源码未调用 getCategoryList()；树节点文本是否即时重绘取决于该对象引用与 el-tree 渲染时机。（`src/views/column/classroom/classroomCategory.vue#L198-L206`, `src/views/column/classroom/classroomCategory.vue#L20`）
