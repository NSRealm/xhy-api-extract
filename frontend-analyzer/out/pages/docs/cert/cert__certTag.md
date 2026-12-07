# `/cert/certTag` — 证书管理 > 证书分类

- **`pageId`**：`cert__certTag` · **菜单域**：`cert` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/cert/certTag.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L3248-L3255`

## 一、页面概览

「证书分类」页（/cert/certTag）位于「证书管理 -> 证书分类」，入口组件只有 17 行壳代码：模板一次性挂载共享组件 Tag 并写死 :type="13"，证书分类的列表查询、新增、编辑、删除、拖拽排序与「查询配置」全部由 Tag 组件内部承担。左侧菜单显隐由登录后 permission.js 按后端返回的 res.path 动态重算，本路由不在 beforeEach 的 whiteList 内、也没有 meta.adminPerm 级别限制，已登录用户可直接用 URL 直达。本页自身不直接发起任何后端请求（后端契约匹配数为 0），证书分类接口由组件内部以 type=13 调用 /admin/classification/getList 等接口完成，接口鉴权链路以组件契约与后端 v1 契约为准。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「证书管理 -> 证书分类」进入 /cert/certTag；模板内只有 <Tag :type="13"></Tag>，不带任何路由参数，已登录用户也可直接输入 URL 访问。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/cert/certTag`） · 静态隐藏：`False`
- 静态路由表项（path: 'certTag'，name: 'certTag'，meta.title: '证书分类'）未声明 hidden，也未配置 meta.adminPerm（src/router/index.js#L3248-L3255）
- 左侧菜单显隐在登录后由 permission.js 的 getAddRoute 依据后端返回的 res.path 动态重算：本路由无 adminPerm，走 else 分支 child.meta.hidden = !checkPathExistence(role, route[i].path, menuPath(route[i], child))——route[i].path 为 '/cert'，menuPath 拼出的目标路径为 '/cert/certTag'；后端 res.path 返回该路径时左侧「证书管理 -> 证书分类」显示，未返回时隐藏（src/permission.js#L31-L53，核心赋值在 #L42-L44）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 beforeEach 的 whiteList（['/printf', '/certAutoForNode', '/member-view-iframe', '/audit-user-iframe', '/subFormList']）中，缺少 shId / adminId / Authorization 任一登录要素时会被 next({path: '/login'}) 重定向（src/permission.js#L135、#L158-L168）
- 登录后动态路由经 store.dispatch('GenerateRoutes') 后由 router.addRoutes(addRouter) 全量注册，beforeEach 只按登录态与 to.matched 上的 meta.adminPerm 拦截（本路由无 adminPerm），不按后端菜单路径拦截 URL 直达（src/permission.js#L116-L117、#L170-L178）

### 2.3 页内控件门控（`uiElementGuards`）
- 页面模板无条件渲染 <Tag :type="13"></Tag>，无 v-if / v-show 包裹，也未传入 config / apiMethods / subCategoryEnabled 等 prop（src/views/cert/certTag.vue#L1-L3）
- Tag 内计数文案按 type 判定：type === 15 显示「分组数量」，否则显示「分类数量：{{ total }}」，本页显示「分类数量」（src/components/tagComponents/Tag.vue#L6）
- 「添加分组」按钮仅 v-if="type === 15" 渲染，本页 type=13 走 v-else 分支显示「添加分类」；「返回」按钮由 config.returnBack 控制，默认值为 { returnBack: true } 故显示（src/components/tagComponents/Tag.vue#L9-L11、#L145-L150）
- 「是否显示」开关列仅 v-if="type === 1||type === 16" 渲染，本页不出现；「查询配置」按钮仅 v-if="type === 13" 渲染，因此该入口只存在于证书分类页（src/components/tagComponents/Tag.vue#L28、#L82）
- 二级分类模式未开启（subCategoryEnabled 默认 false）：渲染「序号」列与 30px 拖拽手柄列（showSort 默认 true），并显示 el-pagination 分页（page-size 固定 10，布局 total, sizes, prev, pager, next）（src/components/tagComponents/Tag.vue#L17-L24、#L88-L91）
- 编辑弹窗标题随 selectObj.id 变化：(selectObj.id > 0 ? '修改分类' : '添加分类')；表单只有一个必填输入项，其 :label="tagMap[type]" 在本页渲染为「证书分类」（maxlength=32、show-word-limit）；「上级分类」下拉的 v-if="subCategoryEnabled && showParentCategorySelect" 因 subCategoryEnabled 默认 false 在本页恒不渲染（src/components/tagComponents/Tag.vue#L95-L116、#L101-L106）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[created]** 条件：无条件（由共享组件 Tag 的 created 钩子发起；本页组件自身未定义 created / mounted） → Tag 组件 created 钩子调用 requestList()：因 subCategoryEnabled 默认 false 走平铺分支，组装 {page: 1, size: 10, type: 13, shId: this.$getShId()} 调 apiHelper.classificationList（默认实现为 src/api/tag.js#classificationList），成功后把 res.data.list 写入 tableData、res.data.total 写入 total；res.errno !== 0 时只 $message.warning(res.errmsg)。；结果：首屏渲染「分类数量：N」与证书分类平铺列表（每页 10 条，列：序号、证书分类、操作）。 （证据：`src/views/cert/certTag.vue#L1-L2`, `src/components/tagComponents/Tag.vue#L233-L235`, `src/components/tagComponents/Tag.vue#L372-L397`）
2. **[mounted]** 条件：无条件（Tag 组件 mounted 钩子；showSort 默认 true 且未开启二级分类时渲染拖拽手柄） → Tag 组件 mounted 钩子调用 initializeSortable()，执行 initDraggableUtil({context, listName: 'tableData', apiMethod: moveTagSort, callback: this.requestList})，为本页列表挂载行拖拽排序能力。；结果：列表行可拖拽调整顺序，拖拽结束后调用 moveTagSort 持久化排序，并以 requestList 作为回调刷新列表。 （证据：`src/components/tagComponents/Tag.vue#L236-L238`, `src/components/tagComponents/Tag.vue#L258-L265`, `src/components/tagComponents/Tag.vue#L17-L19`）

## 四、用户核心交互流

### 新增证书分类（`flow_add_category`）
- **触发入口**：`添加分类` / `@click="openAddTopCategory"`（`src/components/tagComponents/Tag.vue#L10`）
- **前置条件**：本页 type=13，因此按钮走 v-else 分支渲染为「添加分类」（type === 15 时才显示「添加分组」）；编辑弹窗当前未打开（openAddTopCategory 会覆盖 selectObj 为 {id: 0, tagName: '', sortOrder: 0, parentId: null}）
  1. 条件：无条件 → 调用 openAddTopCategory()：把 selectObj 重置为 {id: 0, tagName: '', sortOrder: 0, parentId: null}，并置 dialogVisible = true 打开标题为「添加分类」的弹窗。 → 结果：弹出只含「证书分类」输入项的添加弹窗，输入框限制 32 字。 （`src/components/tagComponents/Tag.vue#L352-L355`, `src/components/tagComponents/Tag.vue#L95-L111`）
  2. 条件：无条件 → 在「证书分类」输入框（v-model.trim="selectObj.tagName"）录入名称后点击「确 定」（v-prevent-re-click 防重复提交），触发 add()：先执行名称前置校验——!selectObj.tagName 时提示「证书分类名不能为空！」，selectObj.tagName === '其他' 时提示「证书分类名不能为 其他 ！」并中止。 → 结果：名称为空或恰为「其他」时不发任何请求，仅弹出校验提示。 （`src/components/tagComponents/Tag.vue#L107-L110`, `src/components/tagComponents/Tag.vue#L114`, `src/components/tagComponents/Tag.vue#L406-L408`）
  3. 条件：仅在 selectObj.tagName 非空且不等于 '其他' 时 → 按 selectObj.id 选择提交函数：id 为 0 时调用 apiHelper.addClassification，参数 {shId: this.$getShId(), type: 13, id: 0, tagName}；按 res.errno 用 $message.success / warning 提示 res.errmsg，errno === 0 时关闭弹窗、重置 selectObj 并调用 requestList() 重新拉取列表。 → 结果：新增的证书分类落库；成功回调只关闭弹窗并调用 requestList() 按当前 page/size 重新拉取（不重置页码与排序），「分类数量」total 取接口返回值。 （`src/components/tagComponents/Tag.vue#L409-L427`）

### 编辑证书分类名称（`flow_edit_category`）
- **触发入口**：`编辑` / `@click="update(scope.row)"`（`src/components/tagComponents/Tag.vue#L79`）
- **前置条件**：列表已加载出至少一行证书分类；type 不等于 15（type === 15 的「编辑」会转调 goGroupEdit 跳转分组编辑页，本页 type=13 走弹窗分支）
  1. 条件：无条件 → 调用 update(e)：把该行 name 字段（默认为 tagName）、id、sortOrder、parentId 回填到 selectObj（parentId 为空时置 null，源码注释说明是让 el-select 显示占位；本页未开启二级分类，该「上级分类」下拉不渲染），并置 dialogVisible = true，弹窗标题变为「修改分类」。 → 结果：弹出已预填原名称的编辑弹窗。 （`src/components/tagComponents/Tag.vue#L339-L350`, `src/components/tagComponents/Tag.vue#L96`）
  2. 条件：仅在 selectObj.id 为真（编辑态）时 → 点击「确 定」触发 add()，与新增共用同一前置校验，通过后因 selectObj.id 为真调用 apiHelper.updateClassification（src/api/tag.js#updateClassification），参数 {shId, type: 13, id, tagName}；成功则关闭弹窗并 requestList() 刷新。 → 结果：证书分类名称就地更新，列表按最新数据重绘。 （`src/components/tagComponents/Tag.vue#L419-L427`）

### 删除证书分类（`flow_delete_category`）
- **触发入口**：`删除` / `@click="del(scope.row)"`（`src/components/tagComponents/Tag.vue#L81`）
- **前置条件**：列表已加载出至少一行证书分类；需在 $confirm 二次确认弹窗中点确定（取消则不发包）
  1. 条件：无条件 → 调用 del(e)：弹出 $confirm 警告「您确定要删除该${tagMap[type]}吗？删除后关联数据会丢失且不可恢复，请谨慎操作！」，本页文案为「您确定要删除该证书分类吗？…」。 → 结果：点「取消」时 $confirm 的 then 不执行、不发删除请求；源码未给该 $confirm 链挂 .catch，取消产生的 rejection 成为未处理 Promise 拒绝；确认后进入下一步。 （`src/components/tagComponents/Tag.vue#L266-L268`）
  2. 条件：仅在确认弹窗点「确定」后 → 按 idName（默认 'id'）组装 {shId, id} 调 apiHelper.deleteClassification（src/api/tag.js#deleteClassification），按 res.errno 提示；errno === 0 时先用 delUpdatePage({oldPage: this.page, data: this.tableData}) 回退可能为空的页码，再 requestList() 刷新。 → 结果：res.errno === 0 时分类消失，若当前页被删空则先回退页码再重新拉取列表；业务失败（errno !== 0）只按 res.errmsg 弹 warning，表格数据与页码不变。 （`src/components/tagComponents/Tag.vue#L269-L279`）

### 打开证书分类的「查询配置」（查询字段与列表字段）（`flow_query_config`）
- **触发入口**：`查询配置` / `@click="commonQuerySetting(scope.row)"`（`src/components/tagComponents/Tag.vue#L82`）
- **前置条件**：按钮仅在 v-if="type === 13" 时渲染，即只有证书分类页存在该入口；列表已加载出至少一行证书分类
  1. 条件：无条件 → 调用 commonQuerySetting(e)：记录 listItemId = e.id，并以 {id: e.id, tagName: e[this.tagName] || e.tagName || e.name || ''} 调用内置弹窗 cert-classification-query-dialog 的 open()。 → 结果：打开该证书分类的配置弹窗，默认停留在「查询字段」页签。 （`src/components/tagComponents/Tag.vue#L329-L337`, `src/views/cert/components/certClassificationQueryDialog.vue#L96-L113`）
  2. 条件：无条件 → 弹窗内 open() 依次 await loadCandidates()、loadColumns()，再 await $nextTick() 后调用 search-rule-panel 的 load()；弹窗提供「查询字段」「列表字段」两个页签——search-rule-panel 位于「查询字段」页签内，其 @saved="$emit('refresh')" 只在查询字段保存时向外抛 refresh；「列表字段」页签是 draggable 的列配置，没有 saved 事件。 → 结果：展示该分类下可选的查询字段与列表字段配置；loadCandidates / loadColumns 走 http.resFn（src/api/cert.js#classificationFieldCandidates / #classificationFields），业务失败时 resFn 先弹 warning 并 reject，组件 catch 再 console.error 并把候选/列置空，不阻断弹窗开合。 （`src/views/cert/components/certClassificationQueryDialog.vue#L96-L113`, `src/views/cert/components/certClassificationQueryDialog.vue#L5-L42`, `src/components/tagComponents/Tag.vue#L119-L120`, `src/api/cert.js#L484-L494`, `src/plugins/axios.js#L264-L285`）
  3. 条件：仅在弹窗保存成功后（emit('refresh')） → Tag 通过 @refresh="requestList" 接收子组件事件，重新调用 requestList() 拉取证书分类列表。 → 结果：重新拉取证书分类列表；查询/列表字段配置只作用于官网「证书分类查询」的查询条件与表头字段，不影响本页分类列表的数据。 （`src/components/tagComponents/Tag.vue#L119-L120`, `src/views/cert/components/certClassificationQueryDialog.vue#L207-L236`）

### 返回上一页（`flow_back`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/components/tagComponents/Tag.vue#L11`）
- **前置条件**：config.returnBack 为真（Tag 的 config prop 默认 { returnBack: true }，本页未覆盖）
  1. 条件：无条件 → 调用 returnBack()：先 $closeTagView() 关闭当前多页签，再 this.$router.go(-1) 返回上一页。 → 结果：关闭「证书分类」标签页并回退到进入本页之前的页面。 （`src/components/tagComponents/Tag.vue#L398-L401`, `src/components/tagComponents/Tag.vue#L145-L150`）


## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__tagComponents__Tag`（`src/components/tagComponents/Tag.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__tagComponents__Tag`：页面唯一内容即共享组件 Tag（:type="13"），证书分类列表、增删改、拖拽排序、查询配置与返回全部由该组件内部实现；页面自身不含任何业务逻辑与请求。（`src/views/cert/certTag.vue#L1-L13`）
- **[api_mutation]** `/admin/classification/addOne、/admin/classification/updateOne、/admin/classification/deleteOne、/admin/classification/move（由 Tag 组件内部经 src/api/tag.js#addClassification / updateClassification / deleteClassification / moveTagSort 发起，http.post）`：新增、编辑、删除证书分类由 Tag 组件经 apiHelper（默认展开 src/api/tag.js 的 addClassification / updateClassification / deleteClassification 等五个导出）发起写请求；拖拽排序则由 mounted 里 initDraggableUtil 直接把 src/api/tag.js#moveTagSort 当作 apiMethod 调用（不经过 apiHelper）。本页只提供 type=13 的宿主上下文，页面自身不额外发请求。（`src/components/tagComponents/Tag.vue#L180-L186`, `src/components/tagComponents/Tag.vue#L266-L280`, `src/components/tagComponents/Tag.vue#L406-L428`, `src/components/tagComponents/Tag.vue#L258-L265`, `src/api/tag.js#L14-L28`）
- **[other]** `cert-classification-query-dialog（src/views/cert/components/certClassificationQueryDialog.vue）`：type === 13 时 Tag 在模板末尾常驻挂载「查询配置」弹窗，点击行内「查询配置」才 open()，保存后以 refresh 事件驱动父组件刷新列表。（`src/components/tagComponents/Tag.vue#L118-L120`, `src/views/cert/components/certClassificationQueryDialog.vue#L96-L113`）
- **[route_navigation]** `router.go(-1)（Tag.returnBack）`：点击「返回」时执行 $closeTagView() 后 router.go(-1) 返回上一页，同时关闭当前多页签。（`src/components/tagComponents/Tag.vue#L398-L401`）

- **边界/异常**：/admin/classification/getList 返回 res.errno !== 0 → requestList 只 $message.warning(res.errmsg)，不覆写 tableData / total，列表保持上次数据或初始空数组。（`src/components/tagComponents/Tag.vue#L392-L396`）
- **边界/异常**：添加/编辑弹窗中分类名称为空，或名称恰为「其他」 → add() 直接 return 并提示「证书分类名不能为空！」/「证书分类名不能为 其他 ！」，不发起新增或更新请求。（`src/components/tagComponents/Tag.vue#L406-L408`）
- **边界/异常**：删除二次确认弹窗被取消 → $confirm 的 then 不执行，deleteClassification 不发包，列表不变；del() 未挂 .catch，取消产生的 rejection 成为未处理 Promise 拒绝。（`src/components/tagComponents/Tag.vue#L268-L280`）
- **边界/异常**：删除的是当前分页最后一条，当前 page 已无数据 → res.errno === 0 时先用 mixin 的 delUpdatePage({oldPage, data}) 计算回退页码，再 requestList()，避免停留在空页。（`src/components/tagComponents/Tag.vue#L275-L278`）
- **边界/异常**：type=13 以外的分类页复用同一组件 → 「查询配置」按钮不渲染（v-if="type === 13"）；「是否显示」列仅 type === 1||type === 16、表决分组/二维码列仅 type === 15、小程序二维码列仅 type === 5，故各类分支互斥。（`src/components/tagComponents/Tag.vue#L28-L35`, `src/components/tagComponents/Tag.vue#L38-L74`, `src/components/tagComponents/Tag.vue#L82`）
- **边界/异常**：deleteClassification 发生网络级失败（axios 响应拦截器先弹「后台不能连接，请检查网络或联系协会易系统管理员」再 reject） → del() 中 await 抛错，其后的 $message 与 delUpdatePage / requestList 都不执行；该 $confirm().then(async ...) 链没有 catch，产生未处理的 rejection，表格数据与页码保持原样。（`src/components/tagComponents/Tag.vue#L266-L280`, `src/plugins/axios.js#L177-L195`）
- **边界/异常**：addClassification / updateClassification 发生网络级失败 → api(params).then 没有 catch：axios 先弹网络错误提示并 reject，then 不执行，弹窗保持打开、selectObj 不清空、列表不刷新，同时产生未处理的 rejection。（`src/components/tagComponents/Tag.vue#L406-L428`, `src/plugins/axios.js#L177-L195`）
- **边界/异常**：「查询配置」弹窗点「确 定」保存时字段接口失败 → 先 await 查询字段面板 save()，返回 false 时直接 return；saveClassificationFields（http.resFn）失败会先弹 warning 再 reject，catch 只 return，不关闭弹窗、不 emit refresh；仅查询字段与列表字段都保存成功才提示「列表字段已保存」、关闭弹窗并 emit('refresh') 触发 Tag.requestList()。（`src/views/cert/components/certClassificationQueryDialog.vue#L207-L236`, `src/api/cert.js#L497-L505`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：本页 0 apiCalls、后端契约匹配数为 0：证书分类列表 /admin/classification/getList、新增 /admin/classification/*、拖拽排序 moveTagSort、查询配置弹窗内的字段配置接口全部封装在共享组件 Tag 与 cert-classification-query-dialog 内部，其完整接口清单以组件契约 comp__components__tagComponents__Tag 为准，本页切片（17 行）不含任何接口定义。（`src/views/cert/certTag.vue#L1-L13`, `src/components/tagComponents/Tag.vue#L180-L186`）
- **[runtime_dependent]**（`refId=None`）：Tag 内多条接口分支依赖 type 判定：表决二维码 freshCode 仅 type === 15、小程序二维码 getWxCode 仅 type === 5、显示状态 changeIsShowStatus 仅 type === 1||type === 16，本页 type=13 不会触达；因此本页实际可用的写操作只有分类增删改与拖拽排序。（`src/components/tagComponents/Tag.vue#L28-L74`, `src/components/tagComponents/Tag.vue#L299-L327`, `src/components/tagComponents/Tag.vue#L432-L442`）
