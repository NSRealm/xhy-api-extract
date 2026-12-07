# `/new/projectTags` — 信息发布 > 项目合作分类

- **`pageId`**：`new__projectTags` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/publish/project/projectTags.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L555-L562`

## 一、页面概览

「项目合作分类」页（/new/projectTags，路由 name projectTags）位于「信息发布 -> 项目合作分类」，是页面自身不直接发起后端请求（0-API）的壳容器页面：模板只有一行组件调用，渲染共享组件 comp__views__publish__supplydemand__supplyTag 并传入 :pageType="2"，同时局部混入 src/common/mixin.js，页面自身 created(){} / mounted(){} 为空实现、methods 为空对象。分类的分页列表、树形懒加载、新增/编辑/删除、COS 图片上传与 1:1 裁剪、排序、返回上一页都由该共享组件承担，组件内部调用 src/api/new.js 的 supplyTagList / supplyTagListAdd / supplyTagListUpdate / supplyTagListDelete；因 pageType=2 不满足 subCategoryEnabled 的 pageType === 1 || pageType === 3，本页不出现「添加子分类 / 编辑子分类」入口。左侧菜单显隐由 permission.js 按后端 res.path 动态重算，不影响已登录管理员通过 URL 直达；本页直连后端契约数为 0，故 backendAuthSummary 为 null。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「信息发布 -> 项目合作分类」进入 /new/projectTags（asyncRouterMap 动态路由，路径由父级 /new 与子级 projectTags 拼成），已登录管理员也可直接在地址栏访问；上游入口还包括「信息发布 -> 项目合作」列表页（/new/project，project.vue 以 :pageType="2" 包装 supplyDemand）右上角「项目合作分类」按钮 goSupplyTagList()（pageTypeThat !== 1 时 push /new/projectTags）与项目合作编辑页（/new/projectEdit，supplyDemandEdit 的 pageType=2）分类选择提示中的「点击此处」链接；组件内「返回」按钮通过 this.$closeTagView() 关闭当前标签页后 this.$router.go(-1) 回退到上一页。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/projectTags`） · 静态隐藏：`False`
- 静态路由表未声明隐藏标记（staticHidden: false，本路由 meta 只有 { title: '项目合作分类' }）
- 该路由没有配置 meta.adminPerm，故 permission.js 第 42–44 行按后端菜单数据重算 hidden 时走 !checkPathExistence(role, route[i].path, path) 分支：后端返回的菜单路径包含 /new/projectTags 时左侧菜单显示，未返回时隐藏；此重算仅影响左侧导航显隐
- 该路由不在 permission.js 的硬编码隐藏覆盖名单内（hardcodedHiddenOverrides 为空）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由 requiresLogin 为真且不在 whiteList（/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）内：permission.js 中 whiteList.includes(to.path) 不成立，缺少 shId / adminId / Authorization 任一项时强制 next({path: '/login'})
- 登录后由 loadChamberRoutes → router.addRoutes 全量注册动态路由；beforeEach 只做两处拦截，一是登录态，二是 to.matched[].meta.adminPerm 低于当前管理员级别时 next({path: '/dashboard/home', replace: true})；本路由无 meta.adminPerm，故已登录管理员可直达，不依据后端菜单路径拦截 URL 直达
- physicalRoutePruningGates 为空：不存在按产品级别或分会裁剪路由的物理门禁

### 2.3 页内控件门控（`uiElementGuards`）
- 操作列「编辑子分类」按钮仅当 scope.row.level === 2 && subCategoryEnabled 时渲染；「编辑」按钮在 v-else 分支渲染，本页 subCategoryEnabled 为 false，故所有行都显示「编辑」
- 操作列「添加子分类」按钮仅当 scope.row.level === 1 && subCategoryEnabled 时渲染，本页不渲染；新增一级分类统一走页首常显的「添加」按钮
- 新增/编辑弹窗内「联系按钮文字」「展开全文文字」两个输入框仅在 pageType !== 3 时渲染（v-if="pageType !== 3"），本页 pageType=2 故均显示；二级分类弹窗内的同名输入框仅在 pageType === 1 时渲染，本页不显示；且本页没有「添加子分类 / 编辑子分类」入口（addType/editType 仅在 subCategoryEnabled 为真时渲染），typeAddVis 二级分类弹窗在本页不可达
- 表格开启 lazy + :load="childrenLoad" + :tree-props="{children: 'children', hasChildren: 'hasChildren'}"，仅当行 hasChildren 为真（由首屏映射的 Boolean(childNum) 决定）时才出现展开箭头
- 序号列内嵌 sort-order-update 组件（api="updateSupplyTagSort"、@changeSortOrder="getList"），每一行都可调整顺序；表格下方 el-pagination 的 layout 为 "total, sizes, prev, pager, next"，总数取自接口返回的 res.count

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件（该 mixin 未定义 created / mounted 等生命周期钩子，仅在实例初始化阶段合并 data 与 methods，不发起任何请求） → 页面局部混入 src/common/mixin.js（704 行），其 data() 与 methods 在实例初始化阶段合并进页面实例（早于页面 created）：orderTypeOptionsMixin（业务类型字典）、branchIdMixin / haveBranch、pickerOptionsToday / pickerOptionsFuture / pickerOptionSingleMixin 等日期选择器配置，以及 acceptImgMixin、beforeUploadMixin 等通用方法。；结果：仅扩充页面实例的通用数据与工具方法；页面模板只渲染 supplyTag，未引用任何 mixin 字段，因此对首屏渲染无可见影响。子组件 supplyTag 自身也单独 mixins: [mixin]，其图片上传的 accept / before-upload 即取自同一 mixin。 （证据：`src/views/publish/project/projectTags.vue#L6-L11`, `src/views/publish/supplydemand/supplyTag.vue#L141-L146`, `src/common/mixin.js#L211`）
2. **[created]** 条件：无条件（本页 created 为空实现，首屏请求由子组件 supplyTag 的 created 钩子发起，位于父页 created 之后、mounted 之前） → 页面自身 created(){} 与 mounted(){} 均为空实现、methods 为空对象，进入路由时页面脚本不发任何请求；首屏数据由子组件 supplyTag 的 created 钩子 getSupplyTagList() 发起：参数 {shId: this.$getShId(), page: 1, limit: 10, parentId: 0}，pageType === 2 时追加 params.type = 1。；结果：errno === 0 时把 res.data.list 逐行补上 level: 1、children: []、hasChildren: Boolean(item.childNum) || false 后写入 supplyTagList，并用 res.count 更新页首「总数：N」；errno !== 0 时 $message.warning(res.errmsg)，列表保持空值。 （证据：`src/views/publish/project/projectTags.vue#L5-L28`, `src/views/publish/supplydemand/supplyTag.vue#L191-L193`, `src/views/publish/supplydemand/supplyTag.vue#L261-L294`）

## 四、用户核心交互流

### 新增项目合作分类（`flow_add_category`）
- **触发入口**：`添加` / `@click="add"`（`src/views/publish/supplydemand/supplyTag.vue#L6`）
- **前置条件**：「添加」按钮在页首 top-bar 右侧常显；分类名称必填（maxlength=100）；tit 为「添加分类」时分类图片必填，未上传会被拦截
  1. 条件：无条件 → 点击「添加」执行 add()：parentModuleId 置 0，tit 置「添加分类」，supplyVis = true 打开新增弹窗，btnText / unfoldText 清空，item 重置为 {tagName: '', tagImg: '', sortOrder: this.count + 1 || ''}。 → 结果：弹出「添加分类」弹窗，含分类名称、分类图片（预览 80x80 + 上传按钮）、联系按钮文字与展开全文文字（pageType=2 均显示）。 （`src/views/publish/supplydemand/supplyTag.vue#L334-L345`, `src/views/publish/supplydemand/supplyTag.vue#L50-L90`）
  2. 条件：仅在用户点击弹窗内「上传图片」并选择图片后 → el-upload 的 :http-request="httpRequestCos" 调用 cosUploadFileObj({filePath: file, typeName: 'supply', type: 'tag', tmp: true}) 直传 COS；on-success 回调 uploadSuccess(res) 以 {img: res, vis: true} 打开 cropper-pic 裁剪框（fixedNumber [1, 1]、type {large: 'supply', small: 'tag'}）。 → 结果：裁剪确认后 optSnapshot(url) 关闭裁剪框并把 url 回填 item.tagImg，弹窗内图片预览随即更新。 （`src/views/publish/supplydemand/supplyTag.vue#L69-L73`, `src/views/publish/supplydemand/supplyTag.vue#L218-L240`, `src/views/publish/supplydemand/supplyTag.vue#L130-L132`）
  3. 条件：仅在 params.tagName 非空且（tit 属于「添加分类」「编辑分类」时）params.tagImg 非空时 → 点击「确定」执行 submit()：组装 {shId: this.$getShId(), btnText, unfoldText, ...item}，按 pageType 走 switch——case 2 时 params.type = 1；tit 属于 ['添加分类','添加子分类'] 时调用 supplyTagListAdd。 → 结果：errno === 0 时提示成功、关闭 supplyVis 与 typeAddVis 并 getList() 重新拉取（parentModuleId 为 0 时回到 getSupplyTagList 拉一级列表）；errno !== 0 时提示 res.errmsg 且弹窗保持打开。 （`src/views/publish/supplydemand/supplyTag.vue#L386-L420`, `src/views/publish/supplydemand/supplyTag.vue#L247-L259`）

### 编辑项目合作分类（`flow_edit_category`）
- **触发入口**：`编辑（操作列）` / `@click.stop="update(scope.row)"`（`src/views/publish/supplydemand/supplyTag.vue#L39`）
- **前置条件**：row.id 存在（update 开头 if (!row.id) return 直接返回）；本页 subCategoryEnabled 为 false，操作列只渲染「编辑」不渲染「编辑子分类」；tit 为「编辑分类」时同样校验分类图片非空
  1. 条件：仅在 row.id 存在时 → 点击「编辑」执行 update(row)：tit 置「编辑分类」，item 回填 {id: row.id, tagName, tagImg}，btnText / unfoldText 回填行数据，supplyVis = true 打开弹窗。 → 结果：弹窗以该行数据回显，等待修改后提交。 （`src/views/publish/supplydemand/supplyTag.vue#L347-L359`）
  2. 条件：仅在 params.tagName 与 params.tagImg 均非空时 → 「确定」执行 submit()：因 tit === '编辑分类' 不在 ['添加分类','添加子分类'] 内，调用 supplyTagListUpdate 提交 {shId, btnText, unfoldText, ...item, type: 1}。 → 结果：errno === 0 时提示成功、关闭弹窗并 getList() 刷新；errno !== 0 时提示 res.errmsg 且列表不变。 （`src/views/publish/supplydemand/supplyTag.vue#L412-L419`）

### 删除项目合作分类（`flow_delete_category`）
- **触发入口**：`删除（操作列）` / `@click.stop="del(scope.row)"`（`src/views/publish/supplydemand/supplyTag.vue#L41`）
- **前置条件**：二次确认 el-messagebox：文案「确定要删除该分类吗？删除后关联数据会丢失且不可恢复，请谨慎操作！」；del 先把 parentModuleId 置为 row.level === 1 ? 0 : row.parentId，决定刷新哪一层
  1. 条件：仅在确认框点击「确定」后（Promise.then 分支） → 调用 supplyTagListDelete({shId: this.$getShId(), id: row.id}) 删除该分类。 → 结果：弹出 $message.success / $message.warning(res.errmsg) 提示；仅 errno === 0 时调用 getList()——parentModuleId 非 0 且 loadMap 命中时先走 childrenLoad 懒加载分支刷新该父级子分类，否则重新拉取一级列表。点击确认框「取消」时不发起请求，$confirm 的 reject 未被 catch，会留下未处理的 Promise 拒绝。 （`src/views/publish/supplydemand/supplyTag.vue#L422-L435`, `src/views/publish/supplydemand/supplyTag.vue#L247-L259`）

### 展开父分类懒加载子分类（`flow_expand_children`）
- **触发入口**：`行首展开箭头` / `:load="childrenLoad"（el-table lazy 树形加载）`（`src/views/publish/supplydemand/supplyTag.vue#L11-L15`）
- **前置条件**：该行 hasChildren 为真（首屏映射 Boolean(item.childNum) || false 计算得出）；该父行尚未加载过子分类
  1. 条件：仅在展开尚未加载过的父行时 → el-table 懒加载触发 childrenLoad(tree, treeNode, resolve)：先把 {tree, treeNode, resolve} 存入 loadMap，再以 {shId: this.$getShId(), page: 1, limit: 10000, parentId: tree.id, type: 1}（pageType === 2 分支）调用 supplyTagList 拉取子分类。 → 结果：子分类逐行标记 level: 2 后 resolve 给表格渲染，同时写入 loadListMap 供序号列 sort-order-update 使用；子列表为空时 resolve([])，且仅当 this.parentModuleId 非 0 时才用 $set 清空该父行在 lazyTreeNodeMap 里的子节点缓存（普通展开时 parentModuleId 为 0，不清缓存）。childrenLoad 的 await 无 try/catch，supplyTagList 拒绝时不会调用 resolve，展开行停留在加载状态。 （`src/views/publish/supplydemand/supplyTag.vue#L296-L323`, `src/views/publish/supplydemand/supplyTag.vue#L275-L282`）

### 调整分类显示顺序（`flow_sort_order`）
- **触发入口**：`「序号」列的数字（点击后变为输入框）` / `sort-order-update 的 api="updateSupplyTagSort"、@confirmSortOrderCallback 与 @changeSortOrder="getList"；输入新序号后失焦/回车触发 confirmSortOrder`（`src/views/publish/supplydemand/supplyTag.vue#L20-L27`）
- **前置条件**：行 level === 1 时排序作用于 supplyTagList，level === 2 时作用于 loadListMap.get(row.parentId)；没有上移/下移按钮：「序号」列显示当前序号（tooltip「点击修改排序号」），点击后该格切换为 el-input，输入非数字/负数/小数会被 sortOrderInput 逐字截断纠正；确认时序号为空、为负或大于当前列表条数 list.length 只弹 $message.warning 且不发起请求
  1. 条件：仅在 confirmSortOrder 校验通过（序号非空、非负、不超过 list.length）时 → 点击「序号」列的当前序号把该格切换为 el-input，输入新序号后失焦/回车执行 confirmSortOrder()：先 emit('confirmSortOrderCallback') 让父组件把 parentModuleId 置为 row.level === 1 ? 0 : row.parentId，再由 sort-order-update 按 api="updateSupplyTagSort" 调用 @/api/sortOrder.js#updateSupplyTagSort({id, sortOrder})（POST /admin/supplyTag/move）；errno === 0 时 emit('changeSortOrder') 触发父组件 getList() 刷新。 → 结果：排序落库后 getList() 按 parentModuleId 重新拉取一级列表或对应父级的子分类，表格顺序与序号同步更新；接口返回 errno !== 0 时只 warning(res.errmsg) 且不刷新。 （`src/views/publish/supplydemand/supplyTag.vue#L20-L27`, `src/components/util/sortOrderUpdate.vue#L7-L18`, `src/components/util/sortOrderUpdate.vue#L88-L136`, `src/api/sortOrder.js#L51-L53`, `src/views/publish/supplydemand/supplyTag.vue#L247-L259`）

### 翻页与切换每页条数（`flow_pagination`）
- **触发入口**：`分页器（页码 / 每页条数）` / `@size-change="handleSizeChange"、@current-change="handleCurrentChange"`（`src/views/publish/supplydemand/supplyTag.vue#L46-L48`）
- **前置条件**：列表请求成功且 count 大于 0
  1. 条件：无条件 → handleSizeChange(val) 把 limit 置为 val 后调用 getSupplyTagList()；handleCurrentChange(val) 把 page 置为 val 后调用 getSupplyTagList()，两者均以 {shId, page, limit, parentId: 0, type: 1} 重新请求第一层分类。 → 结果：列表与「总数：N」按新页码/条数刷新，接口成功后 parentModuleId 重置为 0。 （`src/views/publish/supplydemand/supplyTag.vue#L325-L332`, `src/views/publish/supplydemand/supplyTag.vue#L261-L294`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/publish/supplydemand/supplyTag.vue#L7`）
- **前置条件**：「返回」按钮在页首 top-bar 右侧常显（无 v-if 约束）
  1. 条件：无条件 → 点击「返回」执行 returnBack()：先 this.$closeTagView() 关闭当前标签页，再 this.$router.go(-1) 回退浏览历史。 → 结果：离开项目合作分类页，回退到打开本页之前的标签页/页面。 （`src/views/publish/supplydemand/supplyTag.vue#L437-L440`）


## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__views__publish__supplydemand__supplyTag`（`src/views/publish/supplydemand/supplyTag.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__views__publish__supplydemand__supplyTag`：页面唯一子组件（table_widget），承担分类分页列表、树形懒加载、新增/编辑/删除弹窗、图片上传裁剪与排序，内部调用 supplyTagList / supplyTagListAdd / supplyTagListUpdate / supplyTagListDelete。（`src/views/publish/project/projectTags.vue#L1-L2`, `src/views/publish/project/projectTags.vue#L13-L15`）
- **[file_upload_cos]** `src/api/cos.js#cosUploadFileObj`：分类图片经 el-upload 的 :http-request 直接上传 COS（typeName: 'supply'、type: 'tag'、tmp: true），上传成功后进入 cropper-pic 按 1:1 裁剪，裁剪结果回填 item.tagImg 后再随分类一起提交。（`src/views/publish/supplydemand/supplyTag.vue#L218-L240`, `src/views/publish/supplydemand/supplyTag.vue#L130-L132`）
- **[api_mutation]** `src/api/new.js#supplyTagListAdd / supplyTagListUpdate / supplyTagListDelete`：新增、修改、删除分类三个写接口，均携带 shId；新增/修改按 pageType=2 提交 type=1，删除只传 {shId, id}、不带 type；删除前有 el-messagebox 二次确认。（`src/views/publish/supplydemand/supplyTag.vue#L386-L435`）
- **[route_navigation]** `$router.go(-1)（返回上一页）`：组件「返回」按钮先关闭当前标签页再回退浏览历史。（`src/views/publish/supplydemand/supplyTag.vue#L437-L440`）

- **边界/异常**：submit() 时 params.tagName 为空 → $message.warning('请输入分类名称！') 并 return，不发起 supplyTagListAdd / supplyTagListUpdate 请求。（`src/views/publish/supplydemand/supplyTag.vue#L394`）
- **边界/异常**：tit 为「添加分类」或「编辑分类」且 params.tagImg 为空 → $message.warning('请上传分类图片！') 并 return，必须先上传并完成 1:1 裁剪才能提交。（`src/views/publish/supplydemand/supplyTag.vue#L395`）
- **边界/异常**：supplyTagList 返回 errno !== 0 → $message.warning(res.errmsg) 且不覆盖 supplyTagList 与 count；请求进入 catch 时把 parentModuleId 重置为 0，避免后续刷新错层级。（`src/views/publish/supplydemand/supplyTag.vue#L288-L293`）
- **边界/异常**：本页 pageType=2 时的二级分类能力 → subCategoryEnabled 仅在 pageType === 1 || pageType === 3 为真，本页为 false：不渲染「添加子分类」「编辑子分类」按钮，submit 也不透传 parentId；childrenLoad 只有在行 hasChildren（childNum > 0）被展开时才可能触发。（`src/views/publish/supplydemand/supplyTag.vue#L197-L201`, `src/views/publish/supplydemand/supplyTag.vue#L38-L41`）
- **边界/异常**：update(row) 收到无 id 的行 → if (!row.id) return 直接返回，不打开编辑弹窗、不发起修改请求。（`src/views/publish/supplydemand/supplyTag.vue#L347-L348`）
- **边界/异常**：页面组件 name 与路由 name 不一致 → projectTags.vue 的 options 声明 name: 'projectEdit'（与路由 name 'projectTags' 不同）；本路由 keepAlive: false，不参与 keep-alive 的名称匹配，故不影响页面实例复用与首屏加载。（`src/views/publish/project/projectTags.vue#L9-L11`）
- **边界/异常**：submit() 的新增/修改请求被拒绝（网络或 HTTP 异常） → (['添加分类','添加子分类'].includes(this.tit) ? supplyTagListAdd : supplyTagListUpdate)(params).then(...) 没有 catch：axios 响应拦截器先弹全局「后台不能连接…」提示后 reject，.then 不执行，成功提示、关闭弹窗与 getList() 均不发生，弹窗保持打开且该 rejection 未捕获。（`src/views/publish/supplydemand/supplyTag.vue#L412-L419`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：删除请求被拒绝（网络或 HTTP 异常） → supplyTagListDelete(...).then(...) 没有 catch：axios 拦截器先弹全局提示后 reject，成功/失败提示与 errno === 0 的 getList() 都不执行，列表保持原状且 rejection 未捕获。（`src/views/publish/supplydemand/supplyTag.vue#L422-L435`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：childrenLoad 的子分类请求被拒绝（网络或 HTTP 异常） → await supplyTagList(childParams) 没有 try/catch：resolve 不会被调用，展开行停留在加载状态；若该次 childrenLoad 由 getList() 在 parentModuleId 非 0 时 await 调用，其后的 parentModuleId = 0 也不会执行，rejection 未捕获。（`src/views/publish/supplydemand/supplyTag.vue#L296-L323`, `src/views/publish/supplydemand/supplyTag.vue#L247-L259`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：分类的增删改查、COS 图片上传与裁剪、树形懒加载、排序全部实现在共享组件 comp__views__publish__supplydemand__supplyTag（含 sort-order-update 子组件与其调用的 @/api/sortOrder.js#updateSupplyTagSort，即 POST /admin/supplyTag/move）内部，这些内部调用未计入本页 apiCalls；本页 matchedBackendRouteCount 为 0，故 backendAuthSummary 为 null，实际请求由全局 Axios 统一注入 Authorization（Bearer Token）与 X-CONSOLE-VERSION，缺少时补 shId / 分会 branchId，并在 http.post/json/get 上附加 MD5 sign 与 signTimeStamp 头（COS 上传走独立 COS SDK）。（`src/views/publish/project/projectTags.vue#L1-L2`, `src/views/publish/supplydemand/supplyTag.vue#L136-L146`, `src/views/publish/supplydemand/supplyTag.vue#L20-L27`, `src/components/util/sortOrderUpdate.vue#L126-L136`, `src/api/sortOrder.js#L51-L53`, `src/plugins/axios.js#L56-L77`, `src/plugins/axios.js#L226-L243`）
- **[other]**（`refId=None`）：父页面局部混入 src/common/mixin.js（704 行）只提供通用 data 与工具方法（如 acceptImgMixin、beforeUploadMixin），页面模板未引用任何 mixin 字段；子组件 supplyTag 自身也单独引入了同一 mixin。（`src/views/publish/project/projectTags.vue#L6-L11`, `src/common/mixin.js#L211`）
