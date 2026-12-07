# `/new/productTags` — 信息发布 > 产品展示分类

- **`pageId`**：`new__productTags` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/publish/product/productTags.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L625-L632`

## 一、页面概览

「产品展示分类」页（/new/productTags）位于「信息发布 -> 产品展示分类」，入口模板只有一行 <supplyTag :pageType="3">，页面自身不直接发起任何后端请求（0-API）。左侧菜单显隐由 permission.js 依据后端返回的 res.path 重算 meta.hidden 决定；路由准入只校验登录态（本路由不在免登录白名单内），不按后端菜单路径拦截 URL 直达。产品分类的树形列表、一级/子分类新增与编辑、删除、分类图片上传裁剪、懒加载子节点、点击序号修改排序号（sort-order-update 组件）与分页全部由共享组件 comp__views__publish__supplydemand__supplyTag 内部完成（列表 /admin/supplyTag/list、新增 /add、编辑 /update、删除 /delete、序号调整 /admin/supplyTag/move）；组件「返回」按钮先 $closeTagView() 关闭页签再 $router.go(-1) 回退到来源列表（通常为「产品展示」页）。

## 二、四层权限与入口约束

- **访问入口**：由左侧导航「信息发布 -> 产品展示分类」进入 /new/productTags（父路由 path=/new、name=new）；上游入口为「产品展示」列表页 productList.vue 右上角「产品展示分类」按钮 goSupplyTagList() 执行 this.$router.push({ path: '/new/productTags' })，已登录管理员也可直接通过 URL 打开。
- **URL 参数**：本页不读取 $route.query 与 $route.params；分类类型由固定的 prop :pageType="3" 传入组件，分页 page / limit 由组件内部 data（page=1、limit=10）维护。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/productTags`） · 静态隐藏：`False`
- 静态路由表未声明 hidden（staticHidden: false），也没有 meta.adminPerm，且不在 permission.js 的硬编码隐藏名单内。
- 运行时由 permission.js 第 42–44 行重算 child.meta.hidden：未设置 adminPerm 的菜单按 checkPathExistence(role, '/new', '/new/productTags') 判断后端返回的菜单路径是否包含本路径——后端返回 /new/productTags 时左侧显示「信息发布 -> 产品展示分类」，未返回时隐藏；该计算只影响左侧导航显隐，不影响路由注册。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不属于免登录白名单（whiteList 不含本路径）且 requiresLogin 为真：beforeEach 中 getShId() / getAdminId() / getAuthorization() 任一为空即 next({ path: '/login' })；whiteList 内的路径在鉴权之前直接放行。
- 登录后 loadChamberRoutes 拉取协会详情并 router.addRoutes 全量注册 asyncRouterMap 动态路由；beforeEach 只按登录态与 to.matched 上的 meta.adminPerm 做准入，本路由无 adminPerm，也无 proRouter 物理裁剪，已登录管理员可直接通过 URL 打开。

### 2.3 页内控件门控（`uiElementGuards`）
- 入口模板本身无 v-if / v-show，也没有页面级按钮；全部按钮由共享组件 supplyTag 渲染。
- 组件计算属性 subCategoryEnabled = (this.pageType === 1 || this.pageType === 3)，本页 pageType=3 为真：一级分类行同时显示「编辑」（v-else 分支）与「添加子分类」（v-if="scope.row.level === 1 && subCategoryEnabled"）；二级分类行只显示「编辑子分类」（v-if="scope.row.level === 2 && subCategoryEnabled"），此时 v-else 的「编辑」按钮不渲染；「删除」按钮无 v-if，一级/二级行都显示。
- 「编辑/编辑分类」弹窗中的「联系按钮文字」「展开全文文字」仅在 pageType !== 3 时渲染，本页隐藏；「添加/编辑子分类」弹窗中的同名字段仅在 pageType === 1 时渲染，本页同样不出现。
- 「返回」按钮无 v-if 条件、常驻显示；顶部「总数：{{ count }}」直接取自列表接口返回的 count。
- 表格为懒加载树表（lazy + :load="childrenLoad" + :tree-props="{children: 'children', hasChildren: 'hasChildren'}"），仅当行数据 childNum 非 0 时 hasChildren 为真并出现展开箭头。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[created]** 条件：无条件（本页 created 为空实现，首屏请求由子组件 supplyTag 的 created 钩子发起，位于父页 created 之后、mounted 之前） → 子组件 supplyTag 的 created 调用 getSupplyTagList()：以 { shId: this.$getShId(), page: 1, limit: 10, parentId: 0, type: 3 } 请求 /admin/supplyTag/list（pageType === 3 时 params.type = 3），把返回的 res.data.list 映射成 level=1、children=[]、hasChildren=Boolean(item.childNum) 的树表行数据，并写入 count 与 parentModuleId = 0。；结果：渲染「总数：{{ count }}」、分类名称/分类图片表格、顶部「添加」「返回」按钮与分页器；分类类型固定为 3（产品展示分类），一级行按 childNum 决定是否可展开。 （证据：`src/views/publish/product/productTags.vue#L1-L2`, `src/views/publish/supplydemand/supplyTag.vue#L191-L193`, `src/views/publish/supplydemand/supplyTag.vue#L261-L294`）

## 四、用户核心交互流

### 新增一级产品展示分类（`flow_add_top_category`）
- **触发入口**：`「添加」` / `@click="add"`（`src/views/publish/supplydemand/supplyTag.vue#L6`, `src/views/publish/supplydemand/supplyTag.vue#L334-L345`）
- **前置条件**：add() 先把 parentModuleId 置 0、tit 置「添加分类」，并重置 item = { tagName: '', tagImg: '', sortOrder: this.count + 1 || '' }；弹窗字段：「分类名称」「分类图片」常驻；联系按钮文字/展开全文文字在本页（pageType=3）隐藏
  1. 条件：仅在点击分类图片「上传图片」时 → el-upload 的 :http-request="httpRequestCos" 调 cosUploadFileObj({ filePath: file, typeName: 'supply', type: 'tag', tmp: true })，成功后 on-success 触发 uploadSuccess 打开 cropperPic 裁剪器；裁剪完成 optSnapshot(url) 把 URL 回填到 item.tagImg。 → 结果：分类图片先上传到 COS 临时目录再按 1:1 裁剪（组件提示「图片尺寸裁剪需保持1:1的比例，建议80*80或更多」），回填后弹窗内预览图随之更新。 （`src/views/publish/supplydemand/supplyTag.vue#L69-L73`, `src/views/publish/supplydemand/supplyTag.vue#L130-L132`, `src/views/publish/supplydemand/supplyTag.vue#L218-L240`）
  2. 条件：仅在点击弹窗「确 定」时 → submit() 先做前置校验（分类名称必填、分类图片必填），再按 pageType 分支把 params.type 置 3（case 3），tit 属于「添加分类」时调用 supplyTagListAdd(params)。 → 结果：按 errno === 0 用 success / warning 弹出 res.errmsg；成功时关闭 supplyVis 与 typeAddVis 两个弹窗并调用 getList() 刷新分类列表。 （`src/views/publish/supplydemand/supplyTag.vue#L386-L420`）

### 编辑一级分类 / 编辑子分类（`flow_edit_category`）
- **触发入口**：`一级行「编辑」、二级行「编辑子分类」` / `@click.stop="update(scope.row)"（v-else 分支）/ @click="editType(scope.row)"（v-if="scope.row.level === 2 && subCategoryEnabled"）`（`src/views/publish/supplydemand/supplyTag.vue#L36-L43`）
- **前置条件**：update(row) 先判断 if (!row.id) return；editType(row) 会把 parentModuleId 置为 row.level === 1 ? 0 : row.parentId，item 直接展开为整行数据
  1. 条件：仅在选中一级分类点「编辑」时 → update(row) 置 tit = '编辑分类'，item = { id, tagName, tagImg }，并回填 btnText / unfoldText 后打开 supplyVis 弹窗。 → 结果：弹窗标题为「编辑分类」并带入该分类的名称与图片，可重新上传图片后保存。 （`src/views/publish/supplydemand/supplyTag.vue#L347-L359`）
  2. 条件：仅在选中二级分类点「编辑子分类」时 → editType(row) 置 tit = '编辑子分类'，item = { ...row }，打开 typeAddVis 弹窗。 → 结果：弹窗标题为「编辑子分类」，字段同样只有分类名称与分类图片（pageType=3 不出现联系按钮文字/展开全文文字）。 （`src/views/publish/supplydemand/supplyTag.vue#L374-L384`, `src/views/publish/supplydemand/supplyTag.vue#L92-L128`）
  3. 条件：仅在弹窗点击「确 定」时 → submit() 校验通过后按 tit 判断：既非「添加分类」也非「添加子分类」时调用 supplyTagListUpdate(params)（含 id，type 置 3）。 → 结果：成功提示并关闭弹窗、getList() 刷新；失败仅 warning 且弹窗保持打开以便修正。 （`src/views/publish/supplydemand/supplyTag.vue#L397-L420`）

### 为一级分类添加子分类（`flow_add_sub_category`）
- **触发入口**：`「添加子分类」` / `@click="addType(scope.row)"（v-if="scope.row.level === 1 && subCategoryEnabled"）`（`src/views/publish/supplydemand/supplyTag.vue#L40`, `src/views/publish/supplydemand/supplyTag.vue#L361-L372`）
- **前置条件**：本页 pageType=3 使 subCategoryEnabled 为真，一级行才会出现该按钮；addType(row) 把 parentModuleId 置为 row.id，并重置 item = { tagName: '', tagImg: '' }
  1. 条件：仅在弹窗点击「确 定」时 → submit() 校验后，因 tit 属于「添加子分类」，额外写入 params.parentId = this.parentModuleId，再调用 supplyTagListAdd(params)。 → 结果：新增成功后关闭两个弹窗并 getList() 刷新；getList 发现 parentModuleId 命中 loadMap 时走 childrenLoad 重载该父节点的子分类，否则重载一级列表。 （`src/views/publish/supplydemand/supplyTag.vue#L408-L419`, `src/views/publish/supplydemand/supplyTag.vue#L247-L259`）

### 删除分类（`flow_delete_category`）
- **触发入口**：`「删除」` / `@click.stop="del(scope.row)"`（`src/views/publish/supplydemand/supplyTag.vue#L41`）
- **前置条件**：二次确认文案：确定要删除该分类吗？删除后关联数据会丢失且不可恢复，请谨慎操作！；del(row) 会先把 parentModuleId 置为 row.level === 1 ? 0 : row.parentId
  1. 条件：仅在 $confirm 确认后 → supplyTagListDelete({ shId: this.$getShId(), id: row.id })，成功后按 getList() 刷新（parentModuleId 非 0 时重载对应父节点的子分类）。 → 结果：按 errno === 0 提示 res.errmsg 并刷新列表；取消确认时不发起任何请求（$confirm 的 reject 未被 catch，控制台会出现未处理的 Promise 拒绝）。 （`src/views/publish/supplydemand/supplyTag.vue#L422-L435`）

### 展开一级分类按需加载子分类（`flow_lazy_load_children`）
- **触发入口**：`表格一级分类行的展开箭头` / `el-table lazy :load="childrenLoad" + :tree-props="{children: 'children', hasChildren: 'hasChildren'}"`（`src/views/publish/supplydemand/supplyTag.vue#L11-L15`）
- **前置条件**：行数据 hasChildren = Boolean(item.childNum)，childNum 为 0 的一级分类不出现展开箭头
  1. 条件：仅在点击展开箭头时 → childrenLoad(tree, treeNode, resolve) 先把 { tree, treeNode, resolve } 存入 loadMap，再以 { shId, page: 1, limit: 10000, parentId: tree.id, type: 3 } 请求 /admin/supplyTag/list，把返回项标记 level=2 后写入 loadListMap 并 resolve。 → 结果：子分类按需渲染为二级行（操作列变为「编辑子分类」）；若子列表为空则 resolve([])，并且仅当 this.parentModuleId 非 0 时才清空该父节点的懒加载子节点缓存（普通展开时通常为 0，不清缓存）；childrenLoad 的 await 无 try/catch，接口 rejection 时不会调用 resolve，展开行会停留在加载状态。 （`src/views/publish/supplydemand/supplyTag.vue#L296-L323`）

### 调整分类排序（`flow_sort_order`）
- **触发入口**：`「序号」列的排序操作（sort-order-update 组件）` / `@confirmSortOrderCallback="parentModuleId = row.level === 1 ? 0 : row.parentId" + @changeSortOrder="getList"，组件 api="updateSupplyTagSort"`（`src/views/publish/supplydemand/supplyTag.vue#L20-L27`）
- **前置条件**：一级行传入 :list="supplyTagList"，二级行传入 loadListMap.get(row.parentId)；:table-margin="Boolean(row.level === 2 && row.parentId)" 控制二级行的缩进样式
  1. 条件：仅在排序组件发出 changeSortOrder 事件时 → getList() 依据 parentModuleId 决定刷新范围：命中 loadMap 时用保存的 (tree, treeNode, resolve) 重新执行 childrenLoad 并复位 parentModuleId，否则调用 getSupplyTagList() 重载一级列表。 → 结果：排序结果由 sort-order-update 组件内部提交（api="updateSupplyTagSort" 映射到 @/api/sortOrder.js#updateSupplyTagSort，即 POST /admin/supplyTag/move），errno === 0 时发出 changeSortOrder 回调，本页再由 getList() 按后端最新数据重排。 （`src/views/publish/supplydemand/supplyTag.vue#L247-L259`, `src/views/publish/supplydemand/supplyTag.vue#L20-L27`, `src/components/util/sortOrderUpdate.vue#L118-L136`）

### 分页浏览一级分类（`flow_paging`）
- **触发入口**：`底部分页器（页码 / 每页条数）` / `@current-change="handleCurrentChange" / @size-change="handleSizeChange"`（`src/views/publish/supplydemand/supplyTag.vue#L46-L48`）
  1. 条件：仅在页码或每页条数变化时 → handleCurrentChange(val) 置 this.page = val 后调用 getSupplyTagList()；handleSizeChange(val) 置 this.limit = val 后调用 getSupplyTagList()。 → 结果：按新的 page / limit 重新拉取一级分类并更新 count；因模板 :page-size 固定为 10（未 .sync 绑定 this.limit），分页组件内部 pageSize 始终为 10、仍按 10 条/页计算页数，而请求已按新的 limit 取数，两者口径不一致（见边界情况）。 （`src/views/publish/supplydemand/supplyTag.vue#L325-L332`）

### 返回上一页（来源列表）（`flow_return_back`）
- **触发入口**：`「返回」` / `@click="returnBack"`（`src/views/publish/supplydemand/supplyTag.vue#L7`, `src/views/publish/supplydemand/supplyTag.vue#L437-L440`）
  1. 条件：无条件 → returnBack() 先 this.$closeTagView() 关闭当前页签（内部 commit SET_NEED_REFRESH 并 dispatch delVisitedViews），再 this.$router.go(-1) 回退上一页。 → 结果：关闭「产品展示分类」页签并回退到来源页（通常为「信息发布 -> 产品展示」列表 /new/productList）。 （`src/views/publish/supplydemand/supplyTag.vue#L437-L440`, `src/common/index.js#L250-L260`）


## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__views__publish__supplydemand__supplyTag`（`src/views/publish/supplydemand/supplyTag.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__views__publish__supplydemand__supplyTag`：本页唯一内容为共享组件 supplyTag（src/views/publish/supplydemand/supplyTag.vue），由其渲染「总数」统计、分类名称/分类图片树表、操作列「编辑」「编辑子分类」「添加子分类」「删除」、顶部「添加」「返回」、排序控件、图片上传裁剪与分页器。（`src/views/publish/product/productTags.vue#L1-L2`, `src/views/publish/supplydemand/supplyTag.vue#L3-L44`）
- **[api_mutation]** `GET /admin/supplyTag/list、POST /admin/supplyTag/add、POST /admin/supplyTag/update、POST /admin/supplyTag/delete、POST /admin/supplyTag/move`：产品展示分类的列表查询与增删改全部由共享组件 supplyTag 内部发起（本页契约 apiCalls 为 0，这些调用点未单列在页面契约中）；列表、新增、编辑按 pageType=3 附带 params.type=3，删除只传 shId 与 id（不带 type）；序号调整另由 sort-order-update 组件经 @/api/sortOrder.js#updateSupplyTagSort 提交 POST /admin/supplyTag/move（参数 { id, sortOrder }，不带 type）。（`src/views/publish/supplydemand/supplyTag.vue#L261-L294`, `src/views/publish/supplydemand/supplyTag.vue#L386-L420`, `src/views/publish/supplydemand/supplyTag.vue#L422-L435`, `src/views/publish/supplydemand/supplyTag.vue#L20-L27`, `src/components/util/sortOrderUpdate.vue#L118-L136`, `src/api/sortOrder.js#L51-L53`）
- **[file_upload_cos]** `src/api/cos.js#cosUploadFileObj（typeName='supply', type='tag', tmp=true）`：分类图片由 el-upload 的 http-request 钩子上传到 COS 临时目录，成功后打开 cropperPic 按 1:1 裁剪，裁剪结果回填 item.tagImg 并随新增/编辑请求提交。（`src/views/publish/supplydemand/supplyTag.vue#L69-L73`, `src/views/publish/supplydemand/supplyTag.vue#L218-L240`）
- **[route_navigation]** `this.$router.go(-1)（回退上一页）`：「返回」按钮 returnBack() 先 $closeTagView() 移除当前页签并置 SET_NEED_REFRESH，再 $router.go(-1) 回退到来源页。（`src/views/publish/supplydemand/supplyTag.vue#L437-L440`, `src/common/index.js#L250-L260`）
- **[vuex_write]** `Vuex:tagsView.visitedViews / SET_NEED_REFRESH`：$closeTagView() 内部从 store.state.tagsView.visitedViews 中按 path + name 定位本页并 commit SET_NEED_REFRESH、dispatch delVisitedViews，把本页从多页签访问记录中移除。（`src/common/index.js#L250-L260`）

- **边界/异常**：弹窗中分类名称为空时点击「确 定」 → submit() 执行 if (!params.tagName) return this.$message.warning('请输入分类名称！')，不发起新增/编辑请求。（`src/views/publish/supplydemand/supplyTag.vue#L394`）
- **边界/异常**：「添加分类」或「编辑分类」时未上传分类图片 → submit() 执行 if (!params.tagImg && ['编辑分类','添加分类'].includes(this.tit)) return this.$message.warning('请上传分类图片！')；该图片校验只在 tit 为添加分类/编辑分类时生效，添加子分类与编辑子分类不强制图片。（`src/views/publish/supplydemand/supplyTag.vue#L395`）
- **边界/异常**：/admin/supplyTag/add 或 /admin/supplyTag/update 返回 errno !== 0 → 仅用 warning 弹出 res.errmsg，两个弹窗都保持打开、列表不刷新，便于修正后再次提交。（`src/views/publish/supplydemand/supplyTag.vue#L412-L419`）
- **边界/异常**：/admin/supplyTag/list 返回 errno !== 0 → getSupplyTagList 提示 res.errmsg 且不覆盖 supplyTagList / count；若请求进入 catch 分支则仅把 parentModuleId 复位为 0。（`src/views/publish/supplydemand/supplyTag.vue#L271-L293`）
- **边界/异常**：一级分类的 childNum 为 0 → 映射后 hasChildren 为 false，行首不出现展开箭头，也就不会触发 childrenLoad；该一级分类按叶子节点处理。（`src/views/publish/supplydemand/supplyTag.vue#L275-L282`）
- **边界/异常**：在分页器切换「每页条数」 → handleSizeChange 会更新 this.limit 并重新请求，但模板 el-pagination 的 :page-size 是固定值 10（没有 .sync 绑定 limit），分页组件内部 pageSize 始终为 10、页码总数按 10 条/页计算，而请求已按新的 limit 取数，每页条数与页码口径不一致；刷新回到 page=1、limit=10 后才重新一致。（`src/views/publish/supplydemand/supplyTag.vue#L46-L48`, `src/views/publish/supplydemand/supplyTag.vue#L329-L332`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：本页为纯包装页（模板仅 <supplyTag :pageType="3">），分类列表加载、一级/子分类增删改、图片上传裁剪、点击序号修改排序号与分页全部在共享组件 supplyTag 内部实现，页面契约 apiCalls 为 0；组件内部的 /admin/supplyTag/list、/add、/update、/delete、/move 调用点未在本页契约中单列，因此 steps.coveredCallIds 全为空数组。（`src/views/publish/product/productTags.vue#L1-L2`, `src/views/publish/supplydemand/supplyTag.vue#L261-L294`, `src/views/publish/supplydemand/supplyTag.vue#L386-L435`）
- **[runtime_dependent]**（`refId=None`）：一级分类是否可展开、子分类归属依赖后端返回的 childNum / parentId（level 由前端映射赋值：一级为 1、子级为 2）；sort-order-update 组件内部经 @/api/sortOrder.js#updateSupplyTagSort 提交 POST /admin/supplyTag/move，其请求参数 { id, sortOrder } 未展开在当前切片中。（`src/views/publish/supplydemand/supplyTag.vue#L275-L282`, `src/views/publish/supplydemand/supplyTag.vue#L296-L323`, `src/views/publish/supplydemand/supplyTag.vue#L20-L27`, `src/components/util/sortOrderUpdate.vue#L118-L136`, `src/api/sortOrder.js#L51-L53`）
