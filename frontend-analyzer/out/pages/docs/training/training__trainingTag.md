# `/training/trainingTag` — 在线培训 > 培训分类

- **`pageId`**：`training__trainingTag` · **菜单域**：`training` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/onlineTraining/exam/trainingTag.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L3141-L3149`

## 一、页面概览

「培训分类」页（/training/trainingTag）是「在线培训」下维护培训课程分类的页面，路由组件本身只有一行模板，全部界面与增删改能力由挂载的共享组件 Tag 以 :type="6"（培训分类）、:subCategoryEnabled="true"、:showParentCategorySelect="false" 提供。左侧菜单显隐由后端返回的 res.path 重算（仅影响导航），已登录管理员可凭 URL 直达且无 adminPerm 级别限制。分类数据由 Tag 的 created→requestList() 以树形接口拉取（二级分类模式下隐藏序号列、分页器与拖拽排序列），支持新增一级分类、添加子分类、编辑与删除，成功后回拉分类树刷新；本路由自身不直接声明任何后端接口契约，分类相关请求均由挂载的共享组件发起。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「在线培训 -> 培训分类」进入 /training/trainingTag；「在线课程」列表页（/training/training）顶部工具栏的「培训分类」按钮也执行 jumpToTag() push 该路径（src/views/onlineTraining/training.vue#L19、#L503-L508）；此外已登录管理员也可直接通过 URL 访问。页面顶部的「返回」按钮由 Tag 的 config.returnBack 控制（本页未传 config，取默认 {returnBack: true}），点击后 $closeTagView() 并 $router.go(-1) 回退上一页。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/training/trainingTag`） · 静态隐藏：`True`
- 静态路由 trainingTag 声明了 meta.hidden: true（title「培训分类」），但没有配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内
- permission.js 第 42–44 行按后端返回的 res.path 是否包含 /training/trainingTag 重算 child.meta.hidden——后端返回该路径时左侧菜单显示，未返回时隐藏；该结果只控制左侧导航显隐

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 whiteList（/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）之内，进入前必须先通过登录态校验：缺少 shId/adminId/authorization 时 beforeEach 重定向到 /login
- 登录后动态路由全量 addRoutes 注册，beforeEach 仅按登录态与 to.matched[].meta.adminPerm 拦截（本路由无 adminPerm），不依据后端菜单路径阻断 URL 直达

### 2.3 页内控件门控（`uiElementGuards`）
- 组件固定以 :type="6"、:subCategoryEnabled="true"、:showParentCategorySelect="false" 挂载，因此列表走 classificationTree 树形渲染（tree-props children=childTags，:default-expand-all="subCategoryEnabled" 全展开）
- 序号列 v-if="!subCategoryEnabled" 与分页器 v-if="!subCategoryEnabled" 在二级分类模式下都不渲染，拖拽手柄列 v-if="showSort && !subCategoryEnabled" 同样不渲染
- 顶部主按钮受 v-if="type === 15" 判断：type=6 落到 v-else 分支，显示「添加分类」而不是「添加分组」；「返回」按钮 v-if="config.returnBack" 因默认 config 为 {returnBack: true} 而显示
- 行内按钮：v-if="subCategoryEnabled && isParentRow(scope.row)" 成立时（parentId 缺省或 0 的一级行）显示「添加子分类」；「编辑」「删除」始终渲染；「是否显示」列的 el-switch 只在 type === 1||type === 16 时渲染，本页不出现
- 新增/编辑弹框的「上级分类」下拉受 v-if="subCategoryEnabled && showParentCategorySelect" 控制，本页 showParentCategorySelect=false 故不显示；parentId 由代码维护——新增一级分类置 null（提交时透传 0）、点「添加子分类」预填该一级行 id、编辑时回填行上的 parentId
- 证书分类「查询配置」按钮 v-if="type === 13" 与 cert-classification-query-dialog 的 v-if="type === 13" 在 type=6 下都不渲染，组件内对应分支不可达

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[created]** 条件：无条件（本页路由组件自身未声明 created/mounted 钩子，首屏初始化由挂载的 Tag 子组件在其 created 中发起） → Tag 组件 created 调用 requestList()；因 subCategoryEnabled === true 走树形分支：调用 this.apiHelper.classificationTree({type: this.type, shId: this.$getShId()})（type 由入口固定为 6）拉取一级+二级分类树，errno !== 0 时提示 errmsg 并 return，成功后 tableData = res.data || []，total = tableData.length（不再分页）。；结果：渲染培训分类树形列表（expanded 展开 childTags），顶部显示「分类数量：N」，列头为「培训分类」（tagMap[6]），每行提供「添加子分类」「编辑」「删除」。 （证据：`src/views/onlineTraining/exam/trainingTag.vue#L2`, `src/components/tagComponents/Tag.vue#L233-L235`, `src/components/tagComponents/Tag.vue#L372-L381`, `src/components/tagComponents/Tag.vue#L14-L24`, `src/components/tagComponents/Tag.vue#L216`）
2. **[mounted]** 条件：无条件 → Tag 组件 mounted 调用 initializeSortable()，执行 initDraggableUtil({context: this, listName: 'tableData', apiMethod: moveTagSort, callback: this.requestList}) 初始化拖拽排序工具。；结果：排序工具被初始化，但二级分类模式下拖拽手柄列 v-if="showSort && !subCategoryEnabled" 不渲染，页面没有可拖拽入口，moveTagSort 实际不会被触发。 （证据：`src/components/tagComponents/Tag.vue#L236-L238`, `src/components/tagComponents/Tag.vue#L258-L265`, `src/components/tagComponents/Tag.vue#L17-L19`）

## 四、用户核心交互流

### 新增一级培训分类（`flow_add_top_category`）
- **触发入口**：`添加分类` / `@click="openAddTopCategory"`（`src/components/tagComponents/Tag.vue#L10`）
- **前置条件**：弹框内分类名为空时提交会提示「培训分类名不能为空！」，等于「其他」时提示「培训分类名不能为 其他 ！」；本页 showParentCategorySelect=false，弹框不提供「上级分类」下拉，新增一级分类的 parentId 取 null → 提交时按 subCategoryEnabled 透传 0
  1. 条件：无条件 → openAddTopCategory() 把 selectObj 重置为 {id: 0, tagName: '', sortOrder: 0, parentId: null} 并置 dialogVisible = true，弹框标题因 selectObj.id 不大于 0 显示「添加分类」。 → 结果：弹出新增分类弹框，只有名称输入框（maxlength=32，show-word-limit）与「取 消」/「确 定」按钮。 （`src/components/tagComponents/Tag.vue#L95-L116`, `src/components/tagComponents/Tag.vue#L352-L355`）
  2. 条件：仅当 tagName 非空且不等于「其他」 → 点「确 定」（v-prevent-re-click 防重复提交）执行 add()：组参 params {shId: this.$getShId(), type: 6, id: selectObj.id} 并写入 params['tagName']，因 subCategoryEnabled 为真再补 params.parentId = selectObj.parentId || 0；随后按 selectObj.id 是否为真选择 apiHelper.updateClassification 或 apiHelper.addClassification（此处 id=0 走 addClassification）。 → 结果：errno === 0 时提示成功、关闭弹框并 requestList() 重新拉取分类树；否则只按 errno 提示 warning，弹框保留以便修改。 （`src/components/tagComponents/Tag.vue#L406-L428`, `src/components/tagComponents/Tag.vue#L416-L419`）

### 给一级分类添加子分类（`flow_add_sub_category`）
- **触发入口**：`行操作「添加子分类」` / `@click="addSubCategory(scope.row)"`（`src/components/tagComponents/Tag.vue#L78`）
- **前置条件**：按钮渲染条件 v-if="subCategoryEnabled && isParentRow(scope.row)"，即只有 parentId 缺省或 0 的一级行才有该入口；名称校验同新增一级分类（不能为空、不能为「其他」）
  1. 条件：无条件 → addSubCategory(row) 把 selectObj 置为 {id: 0, tagName: '', sortOrder: 0, parentId: row.id} 并打开弹框；弹框内「上级分类」下拉因 showParentCategorySelect=false 不渲染，parentId 由代码预填而非用户选择。 → 结果：弹出「添加分类」弹框且已隐式绑定上级分类为该一级行。 （`src/components/tagComponents/Tag.vue#L357-L360`, `src/components/tagComponents/Tag.vue#L101-L106`）
  2. 条件：仅当 tagName 非空且不等于「其他」 → add() 以 params {shId, type: 6, id: 0, tagName, parentId: selectObj.parentId || 0} 调用 apiHelper.addClassification，成功后关闭弹框并 requestList() 回拉整棵分类树。 → 结果：子分类挂到该一级分类的 childTags 下，树形表在新分类处展开显示。 （`src/components/tagComponents/Tag.vue#L406-L428`, `src/components/tagComponents/Tag.vue#L188-L190`）

### 编辑培训分类名称（`flow_edit_category`）
- **触发入口**：`行操作「编辑」` / `@click="update(scope.row)"`（`src/components/tagComponents/Tag.vue#L79`）
- **前置条件**：type === 15 时「编辑」会转成 goGroupEdit 另开页面，本页 type=6 不走该分支；名称校验同新增（不能为空、不能为「其他」）
  1. 条件：仅当 type !== 15（本页 type=6 恒成立） → update(row) 把 row[this.tagName]（默认 tagName 字段）写入 selectObj.tagName、row.id 写入 selectObj.id、row.sortOrder 写入 selectObj.sortOrder，一级行把 row.parentId ? row.parentId : null 写入 selectObj.parentId（本页「上级分类」下拉不渲染，该值仍会在提交时按 parentId || 0 透传），随后 dialogVisible = true，弹框标题因 selectObj.id > 0 显示「修改分类」。 → 结果：弹出回填了当前名称的编辑弹框。 （`src/components/tagComponents/Tag.vue#L339-L350`, `src/components/tagComponents/Tag.vue#L95-L96`）
  2. 条件：仅当 tagName 非空且不等于「其他」 → add() 因 selectObj.id 非 0 改调 apiHelper.updateClassification，params 为 {shId, type: 6, id: selectObj.id, tagName, parentId: selectObj.parentId || 0}；成功后提示、关闭弹框并 requestList() 刷新树。 → 结果：该分类名称/上级分类更新，列表按新数据重渲染。 （`src/components/tagComponents/Tag.vue#L406-L428`, `src/components/tagComponents/Tag.vue#L419-L419`）

### 删除培训分类（`flow_delete_category`）
- **触发入口**：`行操作「删除」` / `@click="del(scope.row)"`（`src/components/tagComponents/Tag.vue#L81`）
- **前置条件**：需通过二次确认「您确定要删除该培训分类吗？删除后关联数据会丢失且不可恢复，请谨慎操作！」（文案由 `您确定要删除该${this.tagMap[this.type]}吗？…` 拼出）
  1. 条件：仅当二次确认通过 → del(row) 组参 {shId: this.$getShId()} 并把 params[idName]（idName 默认 'id'）设为 row.id，调用 this.apiHelper.deleteClassification(params)；errno === 0 时先 this.page = this.delUpdatePage({oldPage: this.page, data: this.tableData}) 计算删除后页码，再 requestList() 刷新。 → 结果：按 errno 提示 success/warning（内容为 res.errmsg）；成功时分类树重新加载，被删分类从列表消失。 （`src/components/tagComponents/Tag.vue#L266-L280`, `src/common/mixins/commonMixins.js#L67-L73`）

### 顶部「返回」退出本页（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack"（v-if="config.returnBack"）`（`src/components/tagComponents/Tag.vue#L11`）
- **前置条件**：config.returnBack 为真；本页未传 :config，使用组件默认值 {returnBack: true}
  1. 条件：无条件 → returnBack() 先 this.$closeTagView() 关闭当前页签，再 this.$router.go(-1) 回退上一页（Tag 内部自定义的同名方法，覆盖了 mixin 中的 returnBack）。 → 结果：回到进入本页之前的页面（通常是在线培训的课程/分类入口）。 （`src/components/tagComponents/Tag.vue#L398-L401`, `src/components/tagComponents/Tag.vue#L145-L150`）


## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__tagComponents__Tag`（`src/components/tagComponents/Tag.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__tagComponents__Tag`：本页模板只有 <Tag :type="6" :subCategoryEnabled="true" :showParentCategorySelect="false"></Tag>，分类数量统计、树形列表、新增/编辑弹框、行内操作全部由该共享组件承担；组件自身 created 拉取分类树、mounted 初始化拖拽排序工具。（`src/views/onlineTraining/exam/trainingTag.vue#L1-L3`, `src/components/tagComponents/Tag.vue#L233-L238`）
- **[api_mutation]** `src/api/tag.js#addClassification / src/api/tag.js#updateClassification / src/api/tag.js#deleteClassification`：分类的新增、改名与删除都通过 Tag 组件的 apiHelper 直接写后端分类数据（apiHelper 默认为 addClassification/deleteClassification/classificationList/classificationTree/updateClassification，本页未传 :apiMethods 覆盖）；每次写成功后都会 requestList() 回拉整棵分类树。（`src/components/tagComponents/Tag.vue#L180-L186`, `src/components/tagComponents/Tag.vue#L406-L428`, `src/components/tagComponents/Tag.vue#L266-L280`）
- **[route_navigation]** `src/components/tagComponents/Tag.vue#returnBack`：「返回」按钮执行 $closeTagView() 关闭当前页签后 $router.go(-1) 回退上一页；该 go(-1) 不携带 query，也不在 outboundNavigations 记录中。（`src/components/tagComponents/Tag.vue#L398-L401`, `src/components/tagComponents/Tag.vue#L11`）

- **边界/异常**：classificationTree 返回 errno !== 0 → this.$message.warning(res.errmsg) 后 return，不做任何赋值：首屏时 tableData 仍为空数组、total 保持 0，顶部显示「分类数量：0」且列表为空；若是写操作成功后的回拉失败，则保留上一次的 tableData/total（页面继续显示旧列表）。（`src/components/tagComponents/Tag.vue#L372-L381`）
- **边界/异常**：新增/编辑提交时分类名为空，或名称恰好等于「其他」 → add() 前置校验拦截：为空提示「培训分类名不能为空！」，为「其他」提示「培训分类名不能为 其他 ！」（提示语中的「培训分类」来自 tagMap[6]），两种情况都不会发出分类写请求、弹框保持打开。（`src/components/tagComponents/Tag.vue#L406-L410`, `src/components/tagComponents/Tag.vue#L216`）
- **边界/异常**：二级分类模式（本页 subCategoryEnabled=true）下的列表交互 → 序号列、分页器与拖拽手柄列均不渲染，因此 handleSizeChange/handleCurrentChange 无入口，mounted 初始化的 initDraggableUtil/moveTagSort 排序能力也不可达；requestList 只走 classificationTree 树形分支，classificationList 分页接口不会被调用。（`src/components/tagComponents/Tag.vue#L17-L24`, `src/components/tagComponents/Tag.vue#L88-L91`, `src/components/tagComponents/Tag.vue#L372-L397`）
- **边界/异常**：type=6 下组件内按其它 type 设计的分支 → 「是否显示」开关（type === 1||type === 16）、表决方式/表决二维码列（type === 15）、文件库小程序二维码列（type === 5）、证书分类「查询配置」按钮与弹窗（type === 13）全部不渲染，对应 changeIsShowStatus、getVoteCode/getListCode(freshCode)、getSpecWxCode(getWxCode)、goGroupEdit/voteNotice 均属不可达分支。（`src/components/tagComponents/Tag.vue#L28-L37`, `src/components/tagComponents/Tag.vue#L38-L59`, `src/components/tagComponents/Tag.vue#L61-L74`, `src/components/tagComponents/Tag.vue#L82`, `src/components/tagComponents/Tag.vue#L119-L120`）
- **边界/异常**：请求未携带协会上下文（shId 缺失） → requestList 与 add/del 都以 this.$getShId() 作为 shId 组参；shId 为空时后端按无效协会处理返回错误，页面仅按 errno 提示 errmsg，不做本地兜底。（`src/components/tagComponents/Tag.vue#L375`, `src/components/tagComponents/Tag.vue#L409-L411`）
- **边界/异常**：在删除二次确认框点「取消」 → del() 中 this.$confirm(...).then(async () => { ... }) 未配置 catch，取消会让该 Promise 拒绝且无人捕获（仅 ElementUI 关闭确认框），既不调用 deleteClassification，也不刷新列表。（`src/components/tagComponents/Tag.vue#L266-L280`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：本路由 contract 的 apiCalls 为 0 条，培训分类的查询与增删改全部封装在挂载的共享组件 Tag 内（组件声明 apiCallCount=3，其 topApiExports 为 freshCode / getWxCode / changeIsShowStatus，均属 type=15/5/1/16 分支，在 type=6 下不可达；实际生效的是组件内直接引入的 classificationTree / addClassification / updateClassification / deleteClassification）。这些调用不进入本页 callId 清单，本叙述按源码说明其触发位置。（`src/views/onlineTraining/exam/trainingTag.vue#L1-L13`, `src/components/tagComponents/Tag.vue#L125-L133`, `src/components/tagComponents/Tag.vue#L180-L186`）
- **[other]**（`refId=None`）：Tag 组件的 apiHelper 由「默认 5 个分类接口 + :apiMethods」合并而成，本页入口未传 apiMethods，因此所有写操作都落到 src/api/tag.js 的默认导出上，页面层没有任何可替换点。（`src/components/tagComponents/Tag.vue#L180-L186`, `src/views/onlineTraining/exam/trainingTag.vue#L2`）
- **[runtime_dependent]**（`refId=None`）：本页是否出现在左侧「在线培训」菜单下取决于协会后台是否给当前角色下发 /training/trainingTag 菜单路径（permission.js 按 res.path 重算 meta.hidden），页面代码本身不做判断。（`src/permission.js#L42-L44`, `src/router/index.js#L3141-L3149`）
