# `/expert/expertClass` — 专家管理 > 专家分类

- **`pageId`**：`expert__expertClass` · **菜单域**：`expert` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/expert/expertClass.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L3338-L3346`

## 一、页面概览

「专家分类」页（/expert/expertClass，路由名 expertClass）是一个纯壳页面：入口文件只有 17 行，模板里唯一内容就是 <Tag :type="1"></Tag>，专家分类的新增、改名、是否显示、删除、拖拽排序全部由共享组件 comp__components__tagComponents__Tag 承担（type=1 在组件的 tagMap 中对应「专家分类」），页面自身不发起任何接口调用、不读路由参数、不写 Vuex/Storage。左侧菜单显隐由 permission.js 第 42–44 行按后端 res.path 重算（静态路由写了 hidden: true，但因为没有 meta.adminPerm，判定走 checkPathExistence 分支，静态 hidden 不参与），访问准入只受登录态约束。业务上它由「专家管理 -> 专家库」页顶部的「专家分类」按钮跳入，用于维护「专家库」页顶部「专家分类」多选筛选下拉所用的分类体系。

## 二、四层权限与入口约束

- **访问入口**：由「专家管理 -> 专家库」页（src/views/expert/expertList.vue）顶部 canEditExpert 控制显示的「专家分类」文字按钮触发 goExpertTag()，push('/expert/expertClass')（不带 query）；已登录管理员亦可直接用 URL 访问。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/expert/expertClass`） · 静态隐藏：`True`
- 静态路由表为 /expert/expertClass 声明了 meta.hidden = true（title 为「专家分类」），但没有 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内
- permission.js 第 42–44 行按 meta.adminPerm 三元分支重算 hidden：本路由没有 adminPerm，走的是 !checkPathExistence(role, route[i].path, path) 分支，静态的 meta.hidden = true 在这条分支里不参与判定；后端 res.path 路由树中存在 /expert/expertClass 时 meta.hidden 被重算为 false（左侧导航显示），不存在时重算为 true（左侧导航隐藏）
- 该重算只影响左侧导航是否出现，不改变路由注册与页面可访问性

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 permission.js 第 135 行 whiteList 数组（'/printf'、'/certAutoForNode'、'/member-view-iframe'、'/audit-user-iframe'、'/subFormList'）内，命中不了第 158 行白名单直行分支
- 第 160–168 行：本地 shId / adminId / Authorization 任一缺失即 next({path: '/login'})，因此必须以登录态访问本地址
- 第 170–177 行：动态路由注册完成后只按 to.matched 中带 meta.adminPerm 的记录做级别拦截（级别不足 replace 到 /dashboard/home），本路由未写 adminPerm，命中不了该分支；登录后由 addRoutes 全量注册，后端 res.path 只参与左侧菜单计算，已登录用户可直接访问本地址

### 2.3 页内控件门控（`uiElementGuards`）
- 本页模板没有自己的 v-if / v-show / :disabled，全部可见性判断都在共享组件 Tag 内部：工具条左侧是「{{ type === 15 ? '分组' : '分类' }}数量：{{ total }}」，右侧按 type 渲染「添加分组」（type === 15）或「添加分类」（v-else，本页命中）
- 组件「返回」按钮 v-if="config.returnBack"；本页未传 config，props 默认 {returnBack: true}，故按钮渲染
- 「是否显示」列 v-if="type === 1||type === 16"，本页 type = 1 命中，行内 el-switch 的 :active-value="true"、:inactive-value="false" 直接双向绑定 scope.row.isShow
- 操作列常驻「编辑」「删除」；「添加子分类」按钮 v-if="subCategoryEnabled && isParentRow(scope.row)" 且 subCategoryEnabled 默认 false，本页不渲染；「查询配置」按钮 v-if="type === 13" 也不渲染
- 拖拽手柄列 v-if="showSort && !subCategoryEnabled"，两项默认值使该列在本页渲染；分页 v-if="!subCategoryEnabled" 同样渲染

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[created]** 条件：无条件（本页自身没有任何钩子，初始化全部由挂载的共享组件 Tag 的 created 触发） → 页面模板只渲染 <Tag :type="1"></Tag>；Tag 的 created 中执行 requestList()：subCategoryEnabled 为 false 时组装 {page: this.page, size: this.size, type: this.type, shId: this.$getShId()} 并调 apiHelper.classificationList → GET /admin/classification/getList（type=1 即「专家分类」）。；结果：组件内 tableData 取 res.data.list、total 取 res.data.total，「分类数量：N」与分类表格就绪；请求由共享组件发起，不计入本页 apiCalls。 （证据：`src/views/expert/expertClass.vue#L1-L13`, `src/components/tagComponents/Tag.vue#L233-L235`, `src/components/tagComponents/Tag.vue#L372-L397`）
2. **[mounted]** 条件：无条件 → Tag 的 mounted 调 initializeSortable()：initDraggableUtil({context: this, listName: 'tableData', apiMethod: moveTagSort, callback: this.requestList})，把 Sortable 绑到 .el-table__body-wrapper tbody（handle 为 .draggedSvg）；绑定阶段不发请求，只有拖拽结束才 POST /admin/classification/move。；结果：表格首列 DraggedSvg 手柄可拖拽；若找不到 tbody 则 console.error 并返回 null，拖拽静默不可用。 （证据：`src/components/tagComponents/Tag.vue#L17-L19`, `src/components/tagComponents/Tag.vue#L236-L238`, `src/components/tagComponents/Tag.vue#L258-L265`, `src/utils/sortOrder.js#L39-L43`）

## 四、用户核心交互流

### 新增一个专家分类（`flow_add_category`）
- **触发入口**：`添加分类` / `@click="openAddTopCategory"`（`src/components/tagComponents/Tag.vue#L10`）
- **前置条件**：工具条右侧按 type 分支渲染：type === 15 显示「添加分组」，v-else 显示「添加分类」，本页 type = 1 命中「添加分类」；分类名不能为空、也不能是「其他」，否则只提示不提交
  1. 条件：无条件 → openAddTopCategory()：把 selectObj 重置为 {id: 0, tagName: '', sortOrder: 0, parentId: null}，再置 dialogVisible = true 打开弹窗；弹窗标题按 selectObj.id > 0 ? '修改分类' : '添加分类' 计算。 → 结果：弹出「添加分类」对话框，分类名输入框 maxlength=32、show-word-limit，「上级分类」下拉仅在二级分类模式（subCategoryEnabled）下出现，本页不出现。 （`src/components/tagComponents/Tag.vue#L94-L117`, `src/components/tagComponents/Tag.vue#L351-L355`）
  2. 条件：无条件（先后经过两道前置校验） → 点「确 定」→ add()：tagName 为空时提示「${tagMap[type]}名不能为空！」，等于「其他」时提示「${tagMap[type]}名不能为 其他 ！」并 return；通过后组装 {shId, type: 1, id: selectObj.id, tagName}，按 selectObj.id 是否存在选择 apiHelper.updateClassification 或 apiHelper.addClassification → POST /admin/classification/updateOne 或 /admin/classification/addOne。 → 结果：errno === 0 时提示 success、关闭弹窗、重置 selectObj 并 requestList() 重拉列表与数量；非 0 只提示 warning。 （`src/components/tagComponents/Tag.vue#L406-L428`）

### 编辑（改名）已有专家分类（`flow_edit_category`）
- **触发入口**：`编辑` / `@click="update(scope.row)"`（`src/components/tagComponents/Tag.vue#L79`）
- **前置条件**：操作列对每一行都渲染「编辑」按钮，无额外权限判断
  1. 条件：无条件 → update(row)：type === 15 时改走分组编辑页 goGroupEdit（本页 type = 1 不触发）；否则把该行的 tagName / id / sortOrder / parentId 灌进 selectObj 并置 dialogVisible = true，复用同一个弹窗与同一个 add() 提交入口。 → 结果：弹窗标题变为「修改分类」并回显原名；点「确 定」后因 selectObj.id > 0 而走 updateClassification 分支（POST /admin/classification/updateOne）。 （`src/components/tagComponents/Tag.vue#L75-L85`, `src/components/tagComponents/Tag.vue#L339-L350`, `src/components/tagComponents/Tag.vue#L419-L420`）

### 切换专家分类的「是否显示」（`flow_toggle_show`）
- **触发入口**：`是否显示 el-switch` / `@change="changeTagIsShowStatus(scope.row)"`（`src/components/tagComponents/Tag.vue#L28-L37`）
- **前置条件**：「是否显示」列 v-if="type === 1||type === 16"，本页 type = 1 命中；开关用 :active-value="true" / :inactive-value="false" 直接绑定 scope.row.isShow
  1. 条件：仅在 $confirm 中被确认时发出请求 → changeTagIsShowStatus(data)：取 {id, isShow, tagName} 后 $confirm(`确定要${isShow ? '显示' : '隐藏'}【${tagName}】吗？`)，确认后调 changeIsShowStatus({id, isShow}) → POST /admin/classification/isShow。 → 结果：errno 0 提示 success、否则 warning；finally 一律 requestList() 重拉，使开关状态与后端数据一致；在确认框点「取消」时 catch 留空（原注释的 isShow = !isShow 回滚未启用），但 finally 的 requestList 同样会把显示状态拉回真实值。 （`src/components/tagComponents/Tag.vue#L432-L442`）

### 删除专家分类（不可恢复）（`flow_delete_category`）
- **触发入口**：`删除` / `@click="del(scope.row)"`（`src/components/tagComponents/Tag.vue#L81`）
- **前置条件**：$confirm 二次确认，文案为「您确定要删除该${tagMap[type]}吗？删除后关联数据会丢失且不可恢复，请谨慎操作！」；del 使用 .then 且没有 .catch
  1. 条件：仅在确认删除后 → del(e)：params = {shId}，params[idName] = e.id（idName 默认 'id'），调 apiHelper.deleteClassification(params) → POST /admin/classification/deleteOne。 → 结果：errno 0 提示 success，按 delUpdatePage 修正页码后 requestList() 重拉；取消时 $confirm 的 reject 没有 catch 接收，不发请求但会产生未处理的 Promise 拒绝（控制台可见）。 （`src/components/tagComponents/Tag.vue#L266-L280`）

### 拖拽调整专家分类排序（`flow_drag_sort`）
- **触发入口**：`行首拖拽手柄 DraggedSvg` / `Sortable onEnd → apiMethod(params)`（`src/components/tagComponents/Tag.vue#L17-L19`, `src/utils/sortOrder.js#L75-L104`）
- **前置条件**：拖拽手柄列 v-if="showSort && !subCategoryEnabled"，两者默认值使该列在本页渲染；mounted 中 initializeSortable() 已把 Sortable 绑到表格 tbody（handle: '.draggedSvg'）
  1. 条件：仅在拖拽结束且 oldIndex !== newIndex 时 → onEnd 取目标行 sortOrder 作为目标位置，调 apiMethod({shId, id: 被拖行 id, sortOrder})；本组件的 apiMethod 就是 moveTagSort → POST /admin/classification/move。 → 结果：errno 0 提示 success 并 callback() = requestList() 重排；非 0 提示 warning 且把 tableData 还原为拖拽前顺序；3 秒节流期内再次拖拽只提示「操作过于频繁，请过3秒再试」并还原。 （`src/components/tagComponents/Tag.vue#L258-L265`, `src/utils/sortOrder.js#L82-L126`）

### 从专家分类页返回专家库（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/components/tagComponents/Tag.vue#L11`）
- **前置条件**：「返回」按钮 v-if="config.returnBack"；本页未传 config，props 默认 {returnBack: true}
  1. 条件：无条件 → Tag 组件自己的 returnBack()：先 this.$closeTagView() 关闭当前标签页，再 this.$router.go(-1) 回退（与 src/common/mixin.js 的同名方法逻辑一致，只是组件内自带一份）。 → 结果：关闭本页标签并回到上一页，即入口来源的「专家库」页。 （`src/components/tagComponents/Tag.vue#L11`, `src/components/tagComponents/Tag.vue#L398-L401`, `src/views/expert/expertList.vue#L700-L705`）


## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__tagComponents__Tag`（`src/components/tagComponents/Tag.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__tagComponents__Tag`：页面全部业务能力来自共享组件 Tag（tagName Tag，type=1 → tagMap[1] = '专家分类'）：列表、新增/编辑弹窗、是否显示开关、删除、拖拽排序与返回都在组件内实现，页面只负责挂载。（`src/views/expert/expertClass.vue#L1-L13`, `src/components/tagComponents/Tag.vue#L139-L144`, `src/components/tagComponents/Tag.vue#L210-L212`）
- **[api_mutation]** `/admin/classification/addOne|updateOne|deleteOne|isShow|move`：分类的写操作全部由 Tag 组件发起：addOne/updateOne 走同一个 add() 入口按 selectObj.id 分流，deleteOne 由 del 发起，isShow 由 changeTagIsShowStatus 发起，move 由拖拽排序发起；页面层 apiCalls 为 0。（`src/components/tagComponents/Tag.vue#L406-L428`, `src/components/tagComponents/Tag.vue#L266-L280`, `src/components/tagComponents/Tag.vue#L432-L442`, `src/components/tagComponents/Tag.vue#L258-L265`）
- **[route_navigation]** `router.go(-1)`：组件内 returnBack() 先 $closeTagView() 再 this.$router.go(-1)，返回「专家库」页。（`src/components/tagComponents/Tag.vue#L398-L401`）

- **边界/异常**：新增/编辑分类时分类名为空，或填「其他」 → 分别提示「${tagMap[type]}名不能为空！」「${tagMap[type]}名不能为 其他 ！」，不发起 addOne / updateOne。（`src/components/tagComponents/Tag.vue#L406-L408`）
- **边界/异常**：在删除确认框点「取消」 → del 只写了 .then 没有 .catch，$confirm 的 reject 无人接收：不发 deleteOne 请求，但会产生未处理的 Promise 拒绝（控制台报错），列表不变。（`src/components/tagComponents/Tag.vue#L266-L280`）
- **边界/异常**：在「是否显示」确认框点「取消」 → catch 分支里只有被注释掉的 isShow = !isShow，不做本地回滚；随后的 finally 仍执行 requestList()，用后端数据把开关拉回真实状态。（`src/components/tagComponents/Tag.vue#L432-L442`）
- **边界/异常**：/admin/classification/getList 返回 errno !== 0 → 只 $message.warning(res.errmsg)，tableData 与 total 不更新，页面停留在空列表与「分类数量：0」。（`src/components/tagComponents/Tag.vue#L392-L396`）
- **边界/异常**：拖拽后 3 秒内再次拖拽，或把行拖回原位 → 节流期内提示「操作过于频繁，请过3秒再试」并还原列表；oldIndex === newIndex 时直接 return，不发 /admin/classification/move。（`src/utils/sortOrder.js#L83-L94`, `src/utils/sortOrder.js#L119-L125`）
- **边界/异常**：找不到表格 tbody（组件挂载时机异常或表格未渲染） → initDraggableUtil 打印 console.error('Element not found for selector: .el-table__body-wrapper tbody') 并返回 null，拖拽排序静默不可用，其余增删改与开关不受影响。（`src/utils/sortOrder.js#L39-L43`）
- **边界/异常**：type 不等于 15 / 5 / 13（本页 type = 1） → 分组相关的「表决方式」「表决二维码」列、文件库「小程序二维码」列、证书分类「查询配置」按钮、「添加子分类」按钮与分组弹窗入口都不渲染，页面只有名称、是否显示、操作三列加拖拽与序号列。（`src/components/tagComponents/Tag.vue#L38-L85`）
- **边界/异常**：组件 props 未收到 config（本页未传） → 使用默认值 {returnBack: true}，因此「返回」按钮照常渲染；若调用方显式传 config.returnBack = false 则按钮隐藏。（`src/components/tagComponents/Tag.vue#L145-L150`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：本页契约 apiCalls 为 0，全部业务接口均由挂载的共享组件 Tag 内部发起（GET /admin/classification/getList，POST /admin/classification/addOne、updateOne、deleteOne、isShow、move），其交互细节不在本页 17 行入口切片内；上列接口路径取自 src/api/tag.js 的函数定义，页面层没有直接引用。（`src/views/expert/expertClass.vue#L1-L13`, `src/api/tag.js#L5-L36`）
- **[runtime_dependent]**（`refId=None`）：拖拽排序依赖运行时 DOM：Tag.vue 调 initDraggableUtil 时只传 context/listName/apiMethod/callback，没有传 tableRef，因此目标元素取自 document.querySelector('.el-table__body-wrapper tbody')（全文档首个匹配的表格 tbody，而非本页 ref="Table" 的那个）；找不到时只打印 console.error 并返回 null，页面无任何提示。（`src/components/tagComponents/Tag.vue#L236-L238`, `src/utils/sortOrder.js#L39-L43`）
