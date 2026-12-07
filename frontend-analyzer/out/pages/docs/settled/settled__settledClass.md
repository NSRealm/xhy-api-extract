# `/settled/settledClass` — 商会入驻 > 商会分类

- **`pageId`**：`settled__settledClass` · **菜单域**：`settled` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/settled/settledClass.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2528-L2535`

## 一、页面概览

「商会分类」页（/settled/settledClass）位于左侧「商会入驻 -> 商会分类」，维护商会分类（supplyTag，type = 2）的分页列表、新增/编辑、删除与拖拽排序。左侧菜单显隐由后端返回的 res.path 重算决定，但已登录用户可直接通过 URL 访问，本路由无 meta.adminPerm 级别限制。首屏 created 请求 /admin/supplyTag/list 拉取列表与总数，mounted 调用 initDraggableUtil 把表格挂成可拖拽（handle 为 DraggedSvg 渲染的 .draggedSvg 手柄），拖动落位后以回调方式调用 /admin/supplyTag/move 持久化并刷新列表。行内「编辑」「标签」「删除」分别打开分类编辑弹窗、「标签管理」弹窗与删除确认；「标签管理」弹窗内可拖拽标签顺序、改名/删除单个标签、+添加新标签，并以 /admin/supplyTag/saveTagSort 保存整体顺序。右上「返回」按钮执行 $closeTagView + $router.go(-1)。

## 二、四层权限与入口约束

- **访问入口**：左侧导航「商会入驻 -> 商会分类」进入 /settled/settledClass；也可由「商会入驻审核」页右上「商会分类」按钮经 this.$router.push({path: '/settled/settledClass'}) 跳转进入。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/settled/settledClass`） · 静态隐藏：`False`
- 静态路由表未声明 hidden（staticHidden: false），未配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内
- 左侧菜单显隐由 permission.js 的 getAddRoute 在第 42–44 行按后端返回的 res.path 重算 child.meta.hidden：后端下发 /settled/settledClass 时「商会入驻 -> 商会分类」菜单显示，未下发时隐藏；该重算只影响左侧导航，不影响动态路由注册与 URL 直达

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 免登录白名单内，进入前须通过登录态校验（getShId / getAdminId / getAuthorization 任一缺失即 next({path: '/login'})）
- 登录后动态路由全量 addRoutes 注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截；本路由无 meta.adminPerm、无 proRouter 物理裁剪，因此不按 res.path 拦截 URL 直达

### 2.3 页内控件门控（`uiElementGuards`）
- 表格首列（width=30）渲染 DraggedSvg 拖拽手柄图标，Sortable 以 .draggedSvg 为 handle，是拖拽排序的唯一触控点
- 顶部「总数：{{ count }}」取列表接口返回的 data.count；「添加」「返回」按钮始终显示
- 「标签管理」弹窗内每个标签按状态二选一渲染：editTagNameId === tag.id 时渲染可编辑 el-input（@blur 与 @keyup.enter.native 提交改名），否则渲染 closable 的 el-tag（关闭图标 @close 删除该标签）+ 标签上的编辑图标 i
- 「+ 添加」按钮与新增输入框互斥：inputVisible 为 true 时渲染 el-input（@blur 与 @keyup.enter.native 提交），否则渲染「+ 添加」按钮（v-if / v-else）
- 分类弹窗标题由 this.tit 决定（初始「添加分类」，编辑时为「编辑分类」），弹窗 :close-on-click-modal="false"，点遮罩不关闭
- 「标签管理」弹窗的 draggable 只绑定 :list="tagList" 与样式类，没有 @end/@change 处理器，拖拽仅改动本地顺序

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 9 处前端调用点全部命中后端契约（对应 5 条去重后端路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 调用 this.getSupplyTagList()，以 {shId: this.$getShId(), page: this.page(=1), limit: this.limit(=10), type: 2} 请求商会分类分页列表，响应在 .then 内处理。（覆盖 `callId`: settled__settledClass__c006__supplyTagList）；结果：errno === 0 时把 res.data.list 写入 this.supplyTagList、res.data.count 写入 this.count（顶部「总数」）；否则 $message.warning(res.errmsg)，表格保持空。 （证据：`src/views/settled/settledClass.vue#L133-L135`, `src/views/settled/settledClass.vue#L257-L275`）
2. **[mounted]** 条件：无条件（DOM 挂载后执行） → 调用 this.initializeSortable() → initDraggableUtil({context: this, listName: 'supplyTagList', apiMethod: updateSupplyTagSort, callback: this.getSupplyTagList})：在 document.querySelector('.el-table__body-wrapper tbody') 上创建 Sortable，handle 为 .draggedSvg、animation 100，并注册 onMove 越界自动滚动与 onEnd 排序落库逻辑。；结果：表格行可被 DraggedSvg 手柄拖动；初始化阶段不发起任何接口请求，只注册拖拽能力（排序持久化发生在拖拽落位时）。 （证据：`src/views/settled/settledClass.vue#L136-L138`, `src/views/settled/settledClass.vue#L157-L164`, `src/utils/sortOrder.js#L39-L43`, `src/utils/sortOrder.js#L75-L77`）

## 四、用户核心交互流

### 分页切换商会分类列表（`flow_paginate`）
- **触发入口**：`分页器（页码 / 每页条数）` / `@current-change="handleCurrentChange"，@size-change="handleSizeChange"`（`src/views/settled/settledClass.vue#L32-L34`）
- **前置条件**：分页器 :page-size 绑定常量 10（未使用 .sync），每页条数变化只通过 handleSizeChange 写入 this.limit
  1. 条件：无条件 → handleCurrentChange(val) 把 this.page 设为 val、handleSizeChange(val) 把 this.limit 设为 val，两者随后都调用 this.getSupplyTagList() 以新的 page / limit 重新请求列表。（`callId`: settled__settledClass__c006__supplyTagList） → 结果：表格 supplyTagList 与顶部总数 count 按新分页刷新。 （`src/views/settled/settledClass.vue#L277-L285`, `src/views/settled/settledClass.vue#L257-L275`）

### 拖拽调整商会分类顺序（`flow_drag_sort`）
- **触发入口**：`行首拖拽手柄（DraggedSvg 图标）` / `Sortable handle: '.draggedSvg' → onEnd`（`src/views/settled/settledClass.vue#L12-L14`, `src/utils/sortOrder.js#L75-L77`）
- **前置条件**：mounted 已执行 initializeSortable() 且页面存在 .el-table__body-wrapper tbody 元素（不存在时 initDraggableUtil 打印 console.error 并返回 null）；一次有效落位（oldIndex !== newIndex）后会锁 3 秒节流：窗口内重复拖拽会提示「操作过于频繁，请过3秒再试」，把列表还原为拖拽前顺序且不发请求。该 isThrottled 标志与 initDraggableUtil 内 onMove 自动滚动的 100ms 节流共用同一变量（throttle 内先置 isThrottled = true），因此拖拽期间 onMove 刚触发过时，onEnd 也可能命中同一个节流分支。
  1. 条件：仅在 oldIndex !== newIndex 成立时（拖到原位直接返回） → onEnd 取被移动行与目标行的 sortOrder，调用 apiMethod = src/api/sortOrder.js#updateSupplyTagSort，以 {shId: this.$getShId(), id: 被移动行 id, sortOrder: 目标行 sortOrder} POST /admin/supplyTag/move 持久化新顺序。 → 结果：errno === 0 时 $message.success(res.errmsg) 并进入下一个刷新步骤；errno !== 0 时 $message.warning 并把本地列表顺序回滚到拖拽前。 （`src/views/settled/settledClass.vue#L157-L164`, `src/utils/sortOrder.js#L93-L118`, `src/api/sortOrder.js#L51-L53`）
  2. 条件：仅在排序接口返回 errno === 0 成立时 → 执行初始化时传入的 callback = this.getSupplyTagList()，重新拉取当前页分类列表。（`callId`: settled__settledClass__c006__supplyTagList） → 结果：列表按后端已保存的 sortOrder 重新渲染，序号列显示最新排序值。 （`src/views/settled/settledClass.vue#L157-L164`, `src/utils/sortOrder.js#L112-L114`, `src/views/settled/settledClass.vue#L257-L275`）

### 新增或编辑商会分类（`flow_add_edit_category`）
- **触发入口**：`添加 / 编辑` / `@click="add" / @click.stop="update(scope.row)"`（`src/views/settled/settledClass.vue#L6`, `src/views/settled/settledClass.vue#L25`）
- **前置条件**：「分类名称」必填：submit() 中 if (!params.tagName) 直接 $message.warning('请输入分类名称！') 并中断，弹窗不关闭；编辑入口要求行数据有 id：update(row) 中 if (!row.id) return
  1. 条件：无条件 → add() 把 this.tit 置为「添加分类」、supplyVis 置 true，并重置 item = {tagName: '', tagImg: '', sortOrder: this.count + 1 || ''}；update(row) 把 tit 置为「编辑分类」、item = {id: row.id, tagName: row.tagName, tagImg: row.tagImg} 并打开弹窗（预填分类名称）。 → 结果：分类弹窗以新增或编辑标题打开，表单预填对应数据。 （`src/views/settled/settledClass.vue#L286-L306`, `src/views/settled/settledClass.vue#L36-L46`）
  2. 条件：仅在「确 定」被点击且 tagName 非空成立时 → submit() 组装 params = {shId: this.$getShId(), ...this.item} 并追加 type = 2，再按 this.tit === '添加分类' 选择 supplyTagListAdd（/admin/supplyTag/add）或 supplyTagListUpdate（/admin/supplyTag/update）提交。（`callId`: settled__settledClass__c007__supplyTagListAdd, settled__settledClass__c008__supplyTagListUpdate） → 结果：$message 按 errno === 0 ? success : warning 提示；成功时关闭弹窗并刷新列表（下一个步骤），失败时弹窗保持打开供修改。 （`src/views/settled/settledClass.vue#L308-L326`, `src/api/new.js#L157-L168`）
  3. 条件：仅在 submit 返回 errno === 0 成立时 → supplyVis = false 关闭弹窗，并调用 this.getSupplyTagList() 重新拉取列表。（`callId`: settled__settledClass__c006__supplyTagList） → 结果：列表与顶部总数按当前 page/limit 重新拉取，被编辑的分类显示新名称；新增项提交时 sortOrder 取 count+1，是否出现在当前页由后端分页与排序结果决定。 （`src/views/settled/settledClass.vue#L321-L324`）
  4. 条件：仅在「取 消」被点击成立时 → supplyVis = false 关闭弹窗，不发起任何请求；item 中已键入的未提交内容不会被清空（仍留在内存），只是不提交，下次 add() 会整体重置 item、update(row) 会按行数据重建。 → 结果：回到列表，分类数据保持不变。 （`src/views/settled/settledClass.vue#L43`）

### 删除商会分类（`flow_delete_category`）
- **触发入口**：`删除` / `@click.stop="del(scope.row)"`（`src/views/settled/settledClass.vue#L27`）
- **前置条件**：二次确认：$confirm('确定要删除该分类吗？删除后关联数据会丢失且不可恢复，请谨慎操作！', '提示', {type: 'warning'})，点取消不会发请求
  1. 条件：仅在二次确认被确认成立时 → del(row) 调用 supplyTagListDelete，以 {shId: this.$getShId(), id: row.id} POST /admin/supplyTag/delete。（`callId`: settled__settledClass__c009__supplyTagListDelete） → 结果：$message 按 errno === 0 ? success : warning 提示；成功时刷新列表（下一步骤），失败时列表保持原样。 （`src/views/settled/settledClass.vue#L328-L339`, `src/api/new.js#L165-L168`）
  2. 条件：仅在删除接口返回 errno === 0 成立时 → res.errno === 0 && this.getSupplyTagList()，重新拉取当前页分类列表。（`callId`: settled__settledClass__c006__supplyTagList） → 结果：被删除分类从表格消失，count 同步减少。 （`src/views/settled/settledClass.vue#L337`）

### 打开「标签管理」弹窗（`flow_open_tag_dialog`）
- **触发入口**：`标签` / `@click.stop="tagShow(scope.row)"`（`src/views/settled/settledClass.vue#L26`）
- **前置条件**：行数据必须有 id：tagShow 中先执行 this.parentId = row.id，再 if (!row.id) return 直接返回（不打开弹窗、不发请求）
  1. 条件：仅在 row.id 为真值成立时 → tagShow(row) 以 {shId: this.$getShId(), page: 1, limit: 100000, type: 2, parentId: row.id} 请求该分类下的标签列表。（`callId`: settled__settledClass__c003__supplyTagList） → 结果：errno !== 0 时 $message.warning(res.errmsg) 并中断（弹窗不打开）；成功后把 res.data.list 写入 this.tagList 并置 tagVis = true 打开「标签管理」弹窗。 （`src/views/settled/settledClass.vue#L201-L216`, `src/views/settled/settledClass.vue#L48-L52`）

### 在「标签管理」弹窗内排序并保存（`flow_save_tag_sort`）
- **触发入口**：`确 定 / 取 消（标签管理弹窗底部）` / `@click="saveTagSort" / @click="tagVis = false"`（`src/views/settled/settledClass.vue#L83-L84`）
- **前置条件**：弹窗内的 draggable 只把 :list="tagList" 双向绑定到本地数组，没有 @end 落库回调
  1. 条件：无条件 → 用户在 draggable 区域拖动标签调整顺序，本次调整只改变 this.tagList 的内存顺序，不发起请求。 → 结果：弹窗内标签展示顺序变化，尚未持久化。 （`src/views/settled/settledClass.vue#L50-L53`, `src/views/settled/settledClass.vue#L48-L52`）
  2. 条件：仅在点击「确 定」成立时 → saveTagSort() 以 {tags: JSON.stringify(this.tagList)} POST /admin/supplyTag/saveTagSort 保存整份标签顺序。（`callId`: settled__settledClass__c002___saveTagSort） → 结果：errno === 0 时 $message.success('保存成功')；否则 $message.warning(res.errmsg)。两种结果都不关闭弹窗。 （`src/views/settled/settledClass.vue#L189-L199`, `src/api/new.js#L153-L156`）
  3. 条件：仅在点击「取 消」成立时 → tagVis = false 直接关闭弹窗，不调用 /admin/supplyTag/saveTagSort，本次拖拽顺序被丢弃。 → 结果：弹窗关闭，标签顺序维持服务端已保存的顺序（下次 tagShow 重新拉取）。 （`src/views/settled/settledClass.vue#L83`）

### 编辑单个标签名称（`flow_edit_tag_name`）
- **触发入口**：`标签上的编辑图标 i` / `@click="editTagName(tag)"，输入框 @blur / @keyup.enter.native="editTagNameConfirm"`（`src/views/settled/settledClass.vue#L66`, `src/views/settled/settledClass.vue#L60-L61`）
- **前置条件**：标签条目处于 el-tag 展示态（editTagNameId !== tag.id）时才渲染编辑图标；提交入口有两个：输入框失焦 @blur 与回车 @keyup.enter.native
  1. 条件：无条件 → editTagName(item) 中若 !item.id || !item.tagName 直接 return；否则写入 editTagNameId / editTagNameTagName / editTagNameVal，使该标签切换为 el-input 编辑态。 → 结果：该标签渲染为输入框并自动聚焦（v-focus），其余标签仍为 el-tag。 （`src/views/settled/settledClass.vue#L165-L170`, `src/views/settled/settledClass.vue#L53-L68`）
  2. 条件：仅在名称已改动且 editTagNameId 非空成立时（两者相等或 id 为空则只重置状态、不发请求） → editTagNameConfirm() 以 {id: this.editTagNameId, tagName: this.editTagNameVal} POST /admin/supplyTag/update 提交改名。（`callId`: settled__settledClass__c001__supplyTagListUpdate） → 结果：$message 按 errno === 0 ? success : warning 提示；失败（errno !== 0）时只提示、不刷新列表，editTagNameId 不被清空，该标签继续停留在 el-input 编辑态。 （`src/views/settled/settledClass.vue#L172-L186`, `src/api/new.js#L161-L164`）
  3. 条件：仅在改名接口返回 errno === 0 成立时 → 调用 this.tagShow({id: this.parentId}) 重新拉取该分类下的标签列表（复用 tagShow 的请求），并把 editTagNameId 置空退出编辑态。（`callId`: settled__settledClass__c003__supplyTagList） → 结果：弹窗内标签列表刷新为新名称，输入框回到 el-tag 展示态。 （`src/views/settled/settledClass.vue#L181-L184`, `src/views/settled/settledClass.vue#L201-L216`）

### 删除单个标签（`flow_delete_tag`）
- **触发入口**：`标签的关闭图标（el-tag closable）` / `@close="handleClose(tag)"`（`src/views/settled/settledClass.vue#L64`）
- **前置条件**：二次确认：$confirm('您确定要删除吗？删除后关联数据会丢失且不可恢复，请谨慎操作！', '提示', {type: 'warning'})，点取消不会发请求
  1. 条件：仅在二次确认被确认成立时 → handleClose(item) 调用 supplyTagListDelete，以 {shId: this.$getShId(), id: item.id} POST /admin/supplyTag/delete。（`callId`: settled__settledClass__c004__supplyTagListDelete） → 结果：$message 按 errno === 0 ? success : warning 提示；失败时标签保留。 （`src/views/settled/settledClass.vue#L218-L229`, `src/api/new.js#L165-L168`）
  2. 条件：仅在删除接口返回 errno === 0 成立时 → res.errno === 0 && this.tagShow({id: this.parentId})，重新拉取当前分类的标签列表。（`callId`: settled__settledClass__c003__supplyTagList） → 结果：被删除标签从弹窗中消失，弹窗保持打开。 （`src/views/settled/settledClass.vue#L227`）

### 新增标签（`flow_add_tag`）
- **触发入口**：`+ 添加` / `@click="showInput"，输入框 @blur / @keyup.enter.native="handleInputConfirm"`（`src/views/settled/settledClass.vue#L80`, `src/views/settled/settledClass.vue#L76-L77`）
- **前置条件**：输入值为空时不发请求，只复位输入态
  1. 条件：无条件 → showInput() 把 inputVisible 置 true，把「+ 添加」按钮替换为 el-input（v-focus）供输入标签名。 → 结果：弹窗内出现新增标签输入框。 （`src/views/settled/settledClass.vue#L232-L234`, `src/views/settled/settledClass.vue#L70-L80`）
  2. 条件：仅在 inputValue 非空成立时 → handleInputConfirm() 以 {shId: this.$getShId(), tagName: inputValue, type: 2, parentId: this.parentId} POST /admin/supplyTag/add 新增标签。（`callId`: settled__settledClass__c005__supplyTagListAdd） → 结果：supplyTagListAdd 返回后 $message 按 errno === 0 ? success : warning 提示，业务失败（errno !== 0）也照常执行复位；但请求本身 reject（网络/HTTP 异常）时 await 直接抛错、函数内无 try/catch，第 248–249 行的 inputVisible = false / inputValue = '' 不会执行（输入框保持打开且内容保留），后续 tagShow 刷新也不会触发，并产生未捕获的 Promise 拒绝。 （`src/views/settled/settledClass.vue#L236-L250`, `src/api/new.js#L157-L160`）
  3. 条件：仅在新增接口返回 errno === 0 成立时 → res.errno === 0 && this.tagShow({id: this.parentId})，重新拉取当前分类的标签列表。（`callId`: settled__settledClass__c003__supplyTagList） → 结果：新标签出现在「标签管理」弹窗的标签列表中（顺序取后端返回结果）。 （`src/views/settled/settledClass.vue#L246`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/settled/settledClass.vue#L7`）
  1. 条件：无条件 → returnBack() 先 this.$closeTagView() 关闭当前标签页，再 this.$router.go(-1) 回退到上一页，不发起接口请求。 → 结果：回到浏览器历史中的上一页：若由「商会入驻审核」页 /settled/settledBranch 的「商会分类」按钮进入，则回到该页；从左侧菜单进入时回到进入本页前的页面。 （`src/views/settled/settledClass.vue#L342-L345`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `settled__settledClass__c001__supplyTagListUpdate` | editTagNameConfirm | `POST /admin/supplyTag/update` | `71a54e78f57b64f236e5278a974cf31f3b6ca65f64c0b2d7fc1ee986b08b2afc` | else of if (this.editTagNameTagName === this.editTagNameVal \|\| !this.editTagNameId) | `src/views/settled/settledClass.vue#L176-L179` |
| `settled__settledClass__c002___saveTagSort` | 确 定 | `POST /admin/supplyTag/saveTagSort` | `2b3bbe8226fa6a171e7f5139b456a8cfe794a64b9cec9c42566e101582019f7d` | - | `src/views/settled/settledClass.vue#L190-L192` |
| `settled__settledClass__c003__supplyTagList` | 标签 | `GET /admin/supplyTag/list` | `4554d3182512a3d534beb133c9aba27737c3b4ff117b57b5227ea10be5bf8132` | if (!row.id) return; | `src/views/settled/settledClass.vue#L204-L210` |
| `settled__settledClass__c004__supplyTagListDelete` | handleClose | `POST /admin/supplyTag/delete` | `63543ce49cca5b5a141c5a7264140225dfc993381d109b7d006f2b59f97f26bf` | - | `src/views/settled/settledClass.vue#L222-L225` |
| `settled__settledClass__c005__supplyTagListAdd` | handleInputConfirm | `POST /admin/supplyTag/add` | `ffa3da47cf5ee787f6f62497cf75b9d4ab2f079657a5c5bb810451994317371b` | if (inputValue) | `src/views/settled/settledClass.vue#L239-L244` |
| `settled__settledClass__c006__supplyTagList` | getSupplyTagList | `GET /admin/supplyTag/list` | `4554d3182512a3d534beb133c9aba27737c3b4ff117b57b5227ea10be5bf8132` | - | `src/views/settled/settledClass.vue#L265` |
| `settled__settledClass__c007__supplyTagListAdd` | 确 定 | `POST /admin/supplyTag/add` | `ffa3da47cf5ee787f6f62497cf75b9d4ab2f079657a5c5bb810451994317371b` | if (this.tit === '添加分类') ; if (!params.tagName) return this.$message.warning('请输入分类名称！'); | `src/views/settled/settledClass.vue#L319` |
| `settled__settledClass__c008__supplyTagListUpdate` | 确 定 | `POST /admin/supplyTag/update` | `71a54e78f57b64f236e5278a974cf31f3b6ca65f64c0b2d7fc1ee986b08b2afc` | else of if (this.tit === '添加分类') ; if (!params.tagName) return this.$message.warning('请输入分类名称！'); | `src/views/settled/settledClass.vue#L319` |
| `settled__settledClass__c009__supplyTagListDelete` | 删除 | `POST /admin/supplyTag/delete` | `63543ce49cca5b5a141c5a7264140225dfc993381d109b7d006f2b59f97f26bf` | - | `src/views/settled/settledClass.vue#L332-L335` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `settled__settledClass__c003__supplyTagList` | `data.list` | `list` | 是 | - | `src/views/settled/settledClass.vue#L213` |
| `settled__settledClass__c006__supplyTagList` | `data.list` | `list` | 是 | - | `src/views/settled/settledClass.vue#L268` |
| `settled__settledClass__c006__supplyTagList` | `data.count` | `count` | 是 | - | `src/views/settled/settledClass.vue#L270` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__column__DraggedSvg`（`src/components/column/DraggedSvg.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/settled/settledClass.vue#L344`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__column__DraggedSvg`：表格首列（width=30）为每行渲染 DraggedSvg 六点拖拽手柄图标（纯静态 SVG，无 props / 事件 / 接口），Sortable 以 .draggedSvg 类名为 handle 选择器，是拖拽排序的唯一触控点。（`src/views/settled/settledClass.vue#L12-L14`, `src/components/column/DraggedSvg.vue#L1-L19`, `src/utils/sortOrder.js#L75-L77`）
- **[api_mutation]** `src/api/sortOrder.js#updateSupplyTagSort（POST /admin/supplyTag/move）`：拖拽排序落位后，由 src/utils/sortOrder.js#initDraggableUtil 的 onEnd 以回调方式调用 updateSupplyTagSort({shId, id, sortOrder}) 持久化顺序，成功后回调 this.getSupplyTagList 刷新列表；errno !== 0 时会提示并把本地顺序回滚（请求 reject 时只 console.error、不回滚）。（`src/views/settled/settledClass.vue#L157-L164`, `src/utils/sortOrder.js#L98-L118`, `src/api/sortOrder.js#L51-L53`）
- **[route_navigation]** `上一页（this.$router.go(-1)）`：「返回」按钮执行 returnBack()：$closeTagView() 关闭当前标签页 + $router.go(-1) 回退上一页。（`src/views/settled/settledClass.vue#L342-L345`, `src/views/settled/settledClass.vue#L7`）

- **边界/异常**：/admin/supplyTag/list 返回 errno !== 0（首屏、分页或刷新） → $message.warning(res.errmsg)，supplyTagList 与 count 保持原值，顶部总数不变。（`src/views/settled/settledClass.vue#L265-L274`）
- **边界/异常**：拖拽落位与起始位置相同（oldIndex === newIndex） → onEnd 直接 return，不调用 /admin/supplyTag/move，列表顺序与服务端保持一致。（`src/utils/sortOrder.js#L93-L94`）
- **边界/异常**：3 秒节流窗口内连续拖拽 → $message.warning('操作过于频繁，请过3秒再试')，本地列表被还原为拖拽前顺序且不发请求。（`src/utils/sortOrder.js#L83-L91`）
- **边界/异常**：排序持久化接口返回 errno !== 0 或请求异常 → errno !== 0 时 warning 提示并回滚本地顺序；请求 Promise reject 时全局 axios 响应拦截器先处理：非 401/556 弹「后台不能连接，请检查网络或联系协会易系统管理员」并 reject；401/556 走 handleSessionExpiration（提示「登录过期，请重新登录！」、1 秒后跳 /login）。sortOrder 内只有 console.error('排序操作失败:', err)，本地拖拽顺序不会回滚（与 errno !== 0 分支不同）。（`src/utils/sortOrder.js#L104-L118`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：本页各接口请求技术性失败（Promise reject，而非返回 errno !== 0） → getSupplyTagList / editTagNameConfirm / handleClose / del / submit / saveTagSort 的 .then 链均未接 .catch，401/556 以外的 HTTP/网络异常除全局拦截器弹「后台不能连接，请检查网络或联系协会易系统管理员」外，不会进入本页 errno 分支、不刷新列表、也不清空编辑态，并产生未捕获 Promise 拒绝；401/556 由全局 handleSessionExpiration 统一清会话并跳登录页。handleInputConfirm 的 await 同上（见 flow_add_tag 步骤 2）。（`src/plugins/axios.js#L129-L197`, `src/views/settled/settledClass.vue#L236-L250`）
- **边界/异常**：页面没有 .el-table__body-wrapper tbody 元素（例如表格 v-if 未渲染） → initDraggableUtil 打印 console.error('Element not found for selector: .el-table__body-wrapper tbody') 并返回 null，拖拽能力不生效。（`src/utils/sortOrder.js#L39-L43`）
- **边界/异常**：编辑标签名时名称未改动或 editTagNameId 为空 → editTagNameConfirm 只把 editTagNameId 置空退出编辑态，不调用 /admin/supplyTag/update。（`src/views/settled/settledClass.vue#L172-L175`）
- **边界/异常**：新增标签输入框内容为空（直接失焦或回车） → handleInputConfirm 不发请求，只把 inputVisible 复位为 false、inputValue 清空。（`src/views/settled/settledClass.vue#L236-L250`）
- **边界/异常**：分类名称留空点「确 定」 → submit() 直接 $message.warning('请输入分类名称！') 并中断，弹窗不关闭、不发请求。（`src/views/settled/settledClass.vue#L308-L315`）
- **边界/异常**：tagShow 传入无 id 的行数据 → 先把 this.parentId 赋为 row.id（可能为 undefined），随后 if (!row.id) return，弹窗不打开且不发请求，parentId 已被污染为空值。（`src/views/settled/settledClass.vue#L201-L203`）
- **边界/异常**：在「删除分类」/「删除标签」的 $confirm 中点取消 → $confirm(...).then(...) 未写 catch，取消时 Promise 拒绝不会被处理，不会调用 /admin/supplyTag/delete，列表保持不变（控制台会出现一次未处理的 promise rejection）。（`src/views/settled/settledClass.vue#L328-L339`, `src/views/settled/settledClass.vue#L218-L229`）
- **边界/异常**：「标签管理」弹窗内拖拽标签后直接关闭弹窗 → draggable 没有 @end 落库回调，未点「确 定」即关闭时本次顺序调整完全丢失；只有 saveTagSort 会把 JSON.stringify(this.tagList) 提交到 /admin/supplyTag/saveTagSort。（`src/views/settled/settledClass.vue#L48-L86`, `src/views/settled/settledClass.vue#L189-L199`）
- **边界/异常**：computed showJobName（L141-L153）与 item.tagImg 字段 → showJobName 在模板中未被任何位置引用，属于无入口、不可达的死代码；分类图片列（prop="tagImg"）整段被注释，item.tagImg 只在新增/编辑弹窗之间传递，界面上不再渲染和编辑。（`src/views/settled/settledClass.vue#L140-L154`, `src/views/settled/settledClass.vue#L17-L22`, `src/views/settled/settledClass.vue#L110-L114`）

## 八、待核实项与不确定性

- **[parse_partial]**（`refId=None`）：拖拽排序经 src/utils/sortOrder.js#initDraggableUtil 以工具函数回调方式间接调用 src/api/sortOrder.js#updateSupplyTagSort（POST /admin/supplyTag/move），该调用未在页面契约 apiCalls 中单列，因此拖拽落库步骤的 coveredCallIds 为空，仅其回调刷新步骤覆盖 getSupplyTagList。（`src/views/settled/settledClass.vue#L157-L164`, `src/utils/sortOrder.js#L98-L114`, `src/api/sortOrder.js#L51-L53`）
- **[other]**（`refId=None`）：DraggedSvg 是纯静态 SVG 组件（无 props / 事件 / 接口），它与拖拽能力的关联只体现在 .draggedSvg 类名被 Sortable 选作 handle；分页器 :page-size 绑定常量 10（非 .sync），每页条数展示与 this.limit 的一致性依赖组件内部状态，本页未做显式同步。（`src/components/column/DraggedSvg.vue#L1-L19`, `src/utils/sortOrder.js#L39-L43`, `src/views/settled/settledClass.vue#L32-L34`）
