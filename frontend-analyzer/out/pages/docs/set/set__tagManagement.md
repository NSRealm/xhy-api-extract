# `/set/tagManagement` — 设置管理 > 标签管理

- **`pageId`**：`set__tagManagement` · **菜单域**：`set` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/set/tag/tagManagement.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3831-L3838`

## 一、页面概览

「标签管理」页（/set/tagManagement）位于「设置管理 -> 标签管理」，按「标签分类 → 标签」两级维护协会自定义标签：分类支持新增、改名、删除与拖拽排序，标签支持行内新增、改名与直接删除。左侧菜单显隐由后端 res.path 重算 meta.hidden 决定，但本路由登录后即可直达、无 meta.adminPerm 限制。首屏在 created 中一次性拉取全部分类（GET /admin/tag/groupList，page=1&size=0），拖拽排序发 POST /admin/tag/moveGroup，删除标签发 POST /admin/tag/deleteTag，删除分类经二次确认后发 POST /admin/tag/deleteGroup。页内无跨页跳转，仅「返回」按钮经 mixin returnBack 执行 $closeTagView + $router.go(-1) 回退上一页。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「设置管理 -> 标签管理」进入 /set/tagManagement；页内「返回」按钮走 src/common/mixin.js 的 returnBack（$closeTagView + $router.go(-1)）回退到上一页，无其他跨页跳转。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/set/tagManagement`） · 静态隐藏：`False`
- 路由以子路由形式静态声明在 asyncRouterMap 中（src/router/index.js 第 3831–3838 行），staticHidden=false，也未配置 meta.adminPerm
- 左侧菜单显隐由 permission.js 第 42–44 行按后端返回的角色路径重算 child.meta.hidden：checkPathExistence 命中后端下发的 /set/tagManagement 时显示，未下发时隐藏；该计算只影响左侧导航展示，不影响路由注册

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在登录白名单（isWhiteList=false）。permission.js 第 158–168 行先判白名单，再判登录态：getShId() / getAdminId() / getAuthorization() 任一缺失即重定向至 /login
- 登录后动态路由由 loadChamberRoutes 全量 addRoutes 注册，beforeEach 第 170–178 行只按登录态与 to.matched[].meta.adminPerm 拦截直达；本路由无 meta.adminPerm，也没有 proRouter 物理裁剪，后端菜单路径只决定左侧菜单显隐、不用于拦截 URL 直达

### 2.3 页内控件门控（`uiElementGuards`）
- 表格 :expand-row-keys="expandList" 决定哪些分类行展开，展开行内才是标签区；「展开」把 expandList 置为全部分类 id，「折叠」置为空数组
- 分类行内标签区：v-if="editTagId === item.id" 时该标签被 el-input 取代（用于改名），v-else 渲染可关闭的 el-tag（@close 触发删除）
- 新增标签输入框与「+」按钮互斥：v-if="addTagVis" 渲染输入框，v-else 渲染「+」按钮
- 表格整体 v-loading="tableLoading"，首屏请求未返回时呈现 loading 遮罩
- 分类弹窗标题按 :title="groupObj.id ? '修改标签分类' : '添加标签分类'" 切换，:visible.sync="updateGroupVis" 控制显示；弹窗内表单无 rules 校验
- 序号列显示 {{ $index + 1 }}，标签总数列显示前端按 tags 数组长度计算的 tagCount
- 「删除」按钮出现在每一行「操作」列（编辑 / 删除），删除分类无论何种行都会走二次确认

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：8 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 8 处前端调用点全部命中后端契约（共 8 条路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 为 async 钩子，先 await this.getGroupList()：置 tableLoading=true 后发起 GET /admin/tag/groupList({ page: 1, size: 0, shId: this.$getShId() })，一次取回全部分类及其标签。（覆盖 `callId`: set__tagManagement__c002__getTagGroupList）；结果：errno !== 0 时 $message.warning(res.errmsg) 并 return（tableLoading 不复位）；成功时把 res.data.list 映射为表格行：tags 为数组时 tagCount = tags.length 否则 0，并为每行初始化 addTagVis=false、editTagId=''、editTagValue=''、updatename=''；total = res.data.total || 0，最后置 tableLoading=false。 （证据：`src/views/set/tag/tagManagement.vue#L117-L119`, `src/views/set/tag/tagManagement.vue#L143-L165`）
2. **[mounted]** 条件：无条件（在 created 的 GET 尚未返回时即执行） → mounted 用 document.querySelector('.draggable-table .el-table__body-wrapper tbody') 取表格 tbody，new Sortable(tbody, { animation: 150, draggable: '.el-table__row', onEnd }) 绑定行拖拽；moveGroup 请求只在 onEnd 内发起，首屏不发。；结果：表格行获得拖拽排序能力（拖拽结束才触发排序请求），行顺序以服务端返回为准（页面代码不按 sortOrder 自行排序）。 （证据：`src/views/set/tag/tagManagement.vue#L120-L141`）

## 四、用户核心交互流

### 拖拽标签分类行调整排序（`flow_drag_sort`）
- **触发入口**：`标签分类行拖拽（Sortable 拖动表格行）` / `Sortable onEnd: (evt) => { const { oldDraggableIndex, newDraggableIndex } = evt; ... }`（`src/views/set/tag/tagManagement.vue#L120-L141`）
- **前置条件**：mounted 已对 .draggable-table .el-table__body-wrapper tbody 完成 Sortable 绑定；groupList 至少 2 行，否则拖拽位移不产生新的 sortOrder
  1. 条件：无条件 → onEnd 取 oldDraggableIndex / newDraggableIndex，targetRow = groupList[oldDraggableIndex]，POST /admin/tag/moveGroup({ groupId: targetRow.id, sortOrder: newDraggableIndex + 1, shId: this.$getShId() })。（`callId`: set__tagManagement__c001__moveGroup） → 结果：按 errno === 0 分别 $message.success 或 $message.warning(res.errmsg) 提示 res.errmsg；只要响应返回（无论业务成败）都继续重取列表；请求本身 reject 时 then 回调不执行，不会重取列表。 （`src/views/set/tag/tagManagement.vue#L127-L138`）
  2. 条件：无条件（moveGroup 的回调内） → await this.getGroupList() 重新拉取分类列表，并把 expandList 置为 []。（`callId`: set__tagManagement__c002__getTagGroupList） → 结果：重取后行顺序随服务端返回的列表顺序刷新（序号列显示 $index + 1），所有分类行统一收起（expandList 被置空）。 （`src/views/set/tag/tagManagement.vue#L136-L138`, `src/views/set/tag/tagManagement.vue#L143-L165`）

### 展开 / 折叠全部分类的标签区（`flow_expand_collapse`）
- **触发入口**：`「展开」 / 「折叠」` / `@click="expandList = groupList.map(i=>i.id)"、@click="expandList = []"`（`src/views/set/tag/tagManagement.vue#L11-L14`）
- **前置条件**：groupList 已加载（否则「展开」只是把空数组赋给 expandList）
  1. 条件：无条件 → 点「展开」把 expandList 置为全部分类 id 数组，点「折叠」把 expandList 置为空数组（均为纯前端状态变更，不发请求）。 → 结果：el-table 依据 expand-row-keys 一次性展开或收起所有分类行，显露各行下方的标签列表与「+」新增入口。 （`src/views/set/tag/tagManagement.vue#L22-L24`）

### 新增 / 修改标签分类（`flow_add_or_edit_group`）
- **触发入口**：`「添加分类」 / 行内「编辑」 / 弹窗「确 定」` / `@click="addGroup"、@click.stop="updateGroup(scope.row)"、@click="handleVis"`（`src/views/set/tag/tagManagement.vue#L9`, `src/views/set/tag/tagManagement.vue#L65`, `src/views/set/tag/tagManagement.vue#L86`）
- **前置条件**：新增入口 addGroup 先置 updateGroupVis=true，再由 initGroup() 重置 groupObj={ id: '', tags: [], groupName: '', shId: this.$getShId() }；编辑入口 updateGroup(row) 置 updateGroupVis=true 并 groupObj = Object.assign({}, row)；弹窗标题按 groupObj.id 是否为空显示「修改标签分类」或「添加标签分类」；弹窗表单无 rules，名称留空也会提交
  1. 条件：无条件 → 选择「添加分类」或行内「编辑」后，updateGroupVis 置 true 并初始化 / 回填 groupObj，弹出分类编辑弹窗。 → 结果：弹窗打开，名称输入框绑定 groupObj.groupName（添加时为空串，编辑时为原分类名）。 （`src/views/set/tag/tagManagement.vue#L72-L88`, `src/views/set/tag/tagManagement.vue#L206-L217`, `src/views/set/tag/tagManagement.vue#L259-L262`）
  2. 条件：仅在点击弹窗「确 定」时（点「取 消」只把 updateGroupVis 置 false，不发请求） → handleVis() 先用 api = this.groupObj.id ? updateGroup : addGroup 动态二选一，再以 params = { groupName: this.groupObj.groupName, shId: this.$getShId(), id: this.groupObj.id } 调用该接口。（`callId`: set__tagManagement__c006__addGroup, set__tagManagement__c007__updateGroup） → 结果：errno !== 0 时 $message.warning(res.errmsg) 并停在弹窗；成功时按是否有 id 提示「修改成功」或「添加成功」，关闭弹窗并 await getGroupList() 刷新列表。 （`src/views/set/tag/tagManagement.vue#L228-L240`）

### 删除标签分类（含二次确认）（`flow_delete_group`）
- **触发入口**：`分类行「删除」` / `@click.stop="delGroup(scope.row, scope.$index)"`（`src/views/set/tag/tagManagement.vue#L66`）
- **前置条件**：按分类行逐条删除，无批量删除入口；必须先通过 $confirm 二次确认，确认后才会调用后端删除
  1. 条件：无条件 → delGroup(row)（模板 @click 传了 scope.row 与 scope.$index，但方法签名只声明 row，$index 被忽略）用 this.$createElement 构造确认框并 await this.$confirm('确定删除该标签分类？', { type: 'warning', title: '提示', message: h('div', ...) })，message 内除标题句外还有红色提示「删除后该分类下的标签将全部删除」。 → 结果：用户点「取 消」时 $confirm reject，await 直接抛错且 delGroup 未 try/catch 捕获，后续删除请求不会发出。 （`src/views/set/tag/tagManagement.vue#L241-L250`）
  2. 条件：仅在二次确认通过后 → POST /admin/tag/deleteGroup({ shId: this.$getShId(), groupId: row.id })。（`callId`: set__tagManagement__c008__deleteGroup） → 结果：errno !== 0 时 $message.warning(res.errmsg) 且列表不变；成功时 $message.success('删除成功') 并 await getGroupList() 重新拉取分类列表。 （`src/views/set/tag/tagManagement.vue#L251-L257`）

### 在分类下新增标签（`flow_add_tag`）
- **触发入口**：`标签区「+」按钮` / `@click="addTag($index)"`（`src/views/set/tag/tagManagement.vue#L48`）
- **前置条件**：分类行需先展开（expandList 含该行 id）才能看到标签区与「+」；addTag 在新增输入框与「+」按钮之间切换：v-if="addTagVis" 显示输入框，v-else 显示「+」
  1. 条件：无条件 → addTag(index) 把该行 item.addTagVis 取反并用 this.$set(this.groupList, index, item) 回写，渲染行内新增输入框（v-model 绑定 groupList[$index].updatename，该输入框未设置 maxlength）。 → 结果：出现带 autofocus 属性的新增标签输入框并聚焦；输入框与「+」由 v-if / v-else 互斥，输入框显示期间「+」按钮不再存在，无法再点「+」收起；输入框回车或失焦且内容为空串时，handleTagConfirm 会调 this.addTag(index) 把 addTagVis 取反收起。 （`src/views/set/tag/tagManagement.vue#L39-L48`, `src/views/set/tag/tagManagement.vue#L167-L171`）
  2. 条件：仅在输入框回车（@keyup.enter.native）或失焦（@blur）时 → handleTagConfirm(updatename, index)：if (!title) 直接 return this.addTag(index) 收起输入框且不发请求；否则 api = typeof(tagIndex) === 'undefined' ? addTag : updateTag，params = { tagName: title, groupId: item.id, shId: this.$getShId() }，await api(params)。（`callId`: set__tagManagement__c003__addTag, set__tagManagement__c004__updateTag） → 结果：errno !== 0 时 $message.warning(res.errmsg)；成功时 $message.success('添加成功') 并 await getGroupList() 刷新，刷新后该分类的 tags 以服务端返回为准，且 addTagVis 被重置为 false（输入框收起）。 （`src/views/set/tag/tagManagement.vue#L172-L189`）

### 行内修改标签名称（`flow_edit_tag`）
- **触发入口**：`标签上的编辑图标（i）` / `@click.stop="editTag(item.id,$index,tagIndex)"`（`src/views/set/tag/tagManagement.vue#L33`）
- **前置条件**：标签处于展示态（editTagId !== item.id），分类行已展开；editTag 传入 id 为空时直接 return，不做处理
  1. 条件：无条件 → editTag(id, index, tagIndex) 置 item.editTagId = id、item.editTagValue = item.tags[tagIndex].tagName 并 $set 回写 groupList，使该标签被 el-input（maxlength=20）替换。 → 结果：该标签变为自动聚焦的改名输入框，初始值为原标签名。 （`src/views/set/tag/tagManagement.vue#L27-L34`, `src/views/set/tag/tagManagement.vue#L199-L205`）
  2. 条件：仅在改名输入框回车或失焦时 → handleTagConfirm(editTagValue, index, tagIndex)：若 editTagValue 为空串，首行 if (!title) 命中，直接 return this.addTag(index)——不发 updateTag 请求，只把该行 addTagVis 取反，editTagId 保持不变、改名输入框不会退出；非空时才走 typeof(tagIndex) !== 'undefined' 分支：api = updateTag，并在 params 上追加 id = item.tags[tagIndex].id。 → 结果：（仅非空改名提交时）errno !== 0 时 $message.warning(res.errmsg)；成功时 $message.success('修改成功') 并 await getGroupList() 刷新标签名。 （`src/views/set/tag/tagManagement.vue#L172-L189`）

### 删除单个标签（`flow_delete_tag`）
- **触发入口**：`标签上的关闭按钮（el-tag closable）` / `@close="delTag(item.id,$index)"`（`src/views/set/tag/tagManagement.vue#L32`）
- **前置条件**：无二次确认，点击关闭即删除；delTag 传入 id 为空时直接 return
  1. 条件：仅在 id 为真值时 → delTag(id, index) 取 item = this.groupList[index]，POST /admin/tag/deleteTag({ tagId: id, shId: this.$getShId(), groupId: item.id })。（`callId`: set__tagManagement__c005__delTag） → 结果：errno !== 0 时 $message.warning(res.errmsg) 且标签保留；成功时 $message.success('删除成功') 并 await getGroupList() 刷新列表与该分类 tagCount。 （`src/views/set/tag/tagManagement.vue#L191-L198`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`「返回」` / `@click="returnBack"`（`src/views/set/tag/tagManagement.vue#L16`）
- **前置条件**：returnBack 由 src/common/mixin.js 混入（页面自身未定义同名方法），依赖全局 $closeTagView 与 $router
  1. 条件：无条件 → returnBack() 先 this.$closeTagView() 关闭当前多页签，再 this.$router.go(-1) 回退到浏览器历史上一页。 → 结果：关闭当前页签并返回上一页；当前历史无上一页时 $router.go(-1) 无实际跳转。 （`src/common/mixin.js#L422-L426`, `src/views/set/tag/tagManagement.vue#L94-L98`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `set__tagManagement__c001__moveGroup` | onEnd | `POST /admin/tag/moveGroup` | `fe40f3acb2975d94c9aa5ea2edbd4afed27b4d06a922e966c5686d2d75809106` | - | `src/views/set/tag/tagManagement.vue#L130-L134` |
| `set__tagManagement__c002__getTagGroupList` | getGroupList | `GET /admin/tag/groupList` | `27d8d26078a403b8fce0c37488d0581ee3acbe1df9017b69fbd41ebb97d09bc4` | - | `src/views/set/tag/tagManagement.vue#L145-L149` |
| `set__tagManagement__c003__addTag` | handleTagConfirm | `POST /admin/tag/addTag` | `43c5b8fea402c728a54575a4476c460dc77f546e1ae1203f3a93f9ea25ab1d2a` | if (typeof(tagIndex) === "undefined") | `src/views/set/tag/tagManagement.vue#L185` |
| `set__tagManagement__c004__updateTag` | handleTagConfirm | `POST /admin/tag/updateTag` | `de0f18a67fd1562a961eaeb1bef3ca9fdfda1345514ae0de380cddfc2551edd4` | else of if (typeof(tagIndex) === "undefined") | `src/views/set/tag/tagManagement.vue#L185` |
| `set__tagManagement__c005__delTag` | delTag | `POST /admin/tag/deleteTag` | `e8fe99cc44784dde7ca1f70e92e3f955bfcb16bfec027da93a07fdc4f03ef29e` | if(!id) return ; | `src/views/set/tag/tagManagement.vue#L194` |
| `set__tagManagement__c006__addGroup` | 确 定 | `POST /admin/tag/addGroup` | `0137f08a5c912c3073c29bcc38c199b1781a620e2cb85c1a493e32f4078701c2` | else of if (this.groupObj.id) | `src/views/set/tag/tagManagement.vue#L235` |
| `set__tagManagement__c007__updateGroup` | 确 定 | `POST /admin/tag/updateGroup` | `1283ac6bdb9e7a771d4fb511d272f787be6b4d59ee3b8c620137c4830e5be9dc` | if (this.groupObj.id) | `src/views/set/tag/tagManagement.vue#L235` |
| `set__tagManagement__c008__deleteGroup` | 删除 | `POST /admin/tag/deleteGroup` | `2ac684f837ef6501c06bf87604aaf82605281d4ecbd4c50ea29bc2acd4e69710` | - | `src/views/set/tag/tagManagement.vue#L251-L254` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `set__tagManagement__c002__getTagGroupList` | `data.list` | `list` | 是 | - | `src/views/set/tag/tagManagement.vue#L151` |
| `set__tagManagement__c002__getTagGroupList` | `data.total` | `total` | 是 | - | `src/views/set/tag/tagManagement.vue#L163` |

## 六、共享组件与跨页跳转


## 七、副作用与异常边界

- **[route_navigation]** `$router.go(-1)（mixin returnBack + $closeTagView）`：点击「返回」先关闭当前页签再回退浏览器历史上一页，属本页唯一的路由回退副作用，无 targetPageId 形式的跨页跳转。（`src/common/mixin.js#L422-L426`, `src/views/set/tag/tagManagement.vue#L16`）
- **[api_mutation]** `/admin/tag/moveGroup`：拖拽结束后按被拖动行 id 与新位置写入 sortOrder = newDraggableIndex + 1，响应返回后重取列表刷新序号（请求 reject 时不重取）。（`src/views/set/tag/tagManagement.vue#L130-L138`）
- **[api_mutation]** `/admin/tag/deleteTag`：标签关闭按钮直接删除该标签，携带 tagId / shId / groupId，成功后重取全部分类。（`src/views/set/tag/tagManagement.vue#L194-L197`）
- **[api_mutation]** `/admin/tag/deleteGroup`：二次确认后删除整个标签分类（连带其下全部标签），携带 shId / groupId，成功后重取分类列表。（`src/views/set/tag/tagManagement.vue#L251-L257`）

- **边界/异常**：GET /admin/tag/groupList 返回 errno !== 0 → $message.warning(res.errmsg) 后直接 return，groupList 不更新且 tableLoading 保持 true，表格持续停留在 loading 遮罩状态。（`src/views/set/tag/tagManagement.vue#L150`, `src/views/set/tag/tagManagement.vue#L164`）
- **边界/异常**：拖拽后 moveGroup 返回业务错误（errno !== 0）或请求本身 reject（网络/HTTP 异常） → errno 分支由 then 回调按 res.errno === 0 选择 success 或 warning 提示 res.errmsg，随后无论业务成败都会 await getGroupList() 并把 expandList 清空；请求本身 reject 时 then 回调不执行——不重取列表、不清空 expandList，页面不弹 success/warning（axios 响应拦截器会先统一弹 error），moveGroup 未挂 .catch 形成未捕获的 Promise rejection；Sortable 只移动了 DOM 行、未改 this.groupList，前端不会因这次失败重新拉取服务端数据，界面行序与数据顺序可能不一致。（`src/views/set/tag/tagManagement.vue#L134-L139`, `src/plugins/axios.js#L177-L195`）
- **边界/异常**：页面 async 方法（getGroupList / handleVis / handleTagConfirm / delTag / delGroup）中 await 的接口请求本身 reject（网络或 HTTP 异常；errno !== 0 属业务失败，axios 封装仍 resolve） → 这些方法都没有 try/catch：rejection 会沿 async 方法向外抛出，各自 await 之后的代码（$message.success、updateGroupVis=false 关闭弹窗、total/tableLoading 赋值、再次 getGroupList() 刷新）都不会执行；created 中 getGroupList 的 rejection 无人捕获，tableLoading 停留在 true。axios 响应拦截器会先统一弹 error 提示（登录过期 401/556 除外，走会话过期流程）。（`src/plugins/axios.js#L177-L195`, `src/views/set/tag/tagManagement.vue#L117-L119`, `src/views/set/tag/tagManagement.vue#L143-L165`, `src/views/set/tag/tagManagement.vue#L228-L240`）
- **边界/异常**：分类删除确认框点击「取 消」或关闭 → $confirm 返回 reject，delGroup 未捕获该异常，deleteGroup 不会发出，列表保持原样。（`src/views/set/tag/tagManagement.vue#L243-L254`）
- **边界/异常**：新增/修改分类时分类名称为空串 → 弹窗表单没有 rules 与提交前校验，handleVis 仍以空 groupName 调用 addGroup / updateGroup；前端不拦截，结果取决于服务端——若返回 errno !== 0 才 $message.warning(res.errmsg) 并停在弹窗。（`src/views/set/tag/tagManagement.vue#L77-L82`, `src/views/set/tag/tagManagement.vue#L228-L240`）
- **边界/异常**：新增/修改标签输入框内容为空串 → handleTagConfirm 首行 if (!title) 命中：直接 return this.addTag(index)，收起新增输入框且不调用任何接口（改名输入框清空后回车/失焦同样命中该分支，只会切换该行 addTagVis，不发请求）；该判断未做 trim，仅空白字符（如一个空格）为真值，会作为 tagName 提交。（`src/views/set/tag/tagManagement.vue#L172-L189`）
- **边界/异常**：delTag / editTag 收到的标签 id 为空 → 两个方法首行都是 if (!id) return，静默不处理（不提示、不发请求）。（`src/views/set/tag/tagManagement.vue#L191-L192`, `src/views/set/tag/tagManagement.vue#L199-L200`）
- **边界/异常**：页面方法 selectCheckBox(row) 与 tagVisClose(index) 的调用入口 → 模板中没有任何绑定：表格未配置 selection 列、也无对应 @click / @change，属未绑定死代码，运行时不可达。（`src/views/set/tag/tagManagement.vue#L218-L227`, `src/views/set/tag/tagManagement.vue#L263-L267`）
- **边界/异常**：后端返回的分类行自带 tagCount 字段 → 前端在 getGroupList 里按 tags 是否为数组重新赋值 tagCount（tags.length 或 0），后端 tagCount 被覆盖，「标签总数」列始终与本地 tags 数量一致。（`src/views/set/tag/tagManagement.vue#L151-L163`）
- **边界/异常**：分类数量较多时 → 请求固定使用 page=1、size=0 一次取全部（无分页 UI；res.data.total 只写入 this.total，模板未使用），首屏一次性渲染全部分类行，标签区仅在展开行内渲染。（`src/views/set/tag/tagManagement.vue#L143-L149`, `src/views/set/tag/tagManagement.vue#L22-L24`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：Sortable 绑定目标为 document.querySelector('.draggable-table .el-table__body-wrapper tbody')，依赖 Element UI 表格内部 DOM 结构；若表格结构变化或 tbody 尚未渲染，将取到 null，new Sortable(null, ...) 会抛错（sortablejs 要求 el 为 HTMLElement），拖拽排序不会绑定而不是静默降级；首屏 loading 与挂载时序也影响该节点是否存在。（`src/views/set/tag/tagManagement.vue#L121-L124`）
