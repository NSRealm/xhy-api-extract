# `/pc/articleCategories` — 平台官网 > 文章栏目

- **`pageId`**：`pc__articleCategories` · **菜单域**：`pc` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/pc/category/articleCategories.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3628-L3635`

## 一、页面概览

「文章栏目」页（/pc/articleCategories）位于「平台官网 -> 文章栏目」，用 el-tree 懒加载树管理官网的全部栏目层级：一级/二级/三级栏目都在这棵树上新增、编辑、删除、上下线与排序。左侧菜单显隐由后端返回的 res.path 动态重算，但不限制已登录管理员通过 URL 直达本页，也没有 adminPerm 级别限制。核心能力包括：getArticleCategories 拉一级栏目、按节点懒加载 getArticleParentList 拉下级、弹窗新增/编辑栏目（栏目内容类型、文章列表样式、时间显示、列表标题样式、Banner 与栏目配图 COS 上传、分支机构可发布多选）、开关切换上下线（categoryOnline）、删除栏目（categoryDetele，成功后 $refs.tree.remove 就地摘除节点），以及「查看」按栏目内容类型跳转到单篇文章编辑页 /pc/ExpandEdit（pc__ExpandEdit）或新闻动态 /new/NewsEvents（new__NewsEvents）。

## 二、四层权限与入口约束

- **访问入口**：左侧导航「平台官网 -> 文章栏目」对应本路由；上游「网页配置」页（/pc/homeSet，「全局配置」页签内 global-set 的「配置文章栏目 →」按钮）触发 goArticleColumn，以 router.push({path:'/pc/articleCategories', query:{siteId}}) 进入（src/views/pc/homeSet/components/globalSet.vue#L196-L200、#L1018-L1023），但本页不读取任何 query / params 参数；也支持已登录管理员直接通过 URL 访问。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/pc/articleCategories`） · 静态隐藏：`False`
- 路由在 asyncRouterMap 中未声明 hidden（src/router/index.js#L3628-L3635），未配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内
- 运行时由 permission.js 的 getAddRoute 逐个子路由重算：child.meta.hidden = child.meta.adminPerm ? getCurrentAdminLevel() < child.meta.adminPerm || !!child.meta.hidden : !checkPathExistence(role, route[i].path, path)（src/permission.js#L42-L44）；即后端菜单数据返回该路径时左侧菜单显示、未返回时隐藏，显隐完全由后端菜单数据动态计算

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由 requiresLogin=true 且 isWhiteList=false：未登录（缺 shId/adminId/Authorization）时 beforeEach 直接 next({path:'/login'}) 重定向到登录页（src/permission.js#L158-L168）
- 登录后动态路由由 loadChamberRoutes 全量 addRoutes 注册，beforeEach 只按登录态与 to.matched 上的 meta.adminPerm 决定放行或重定向（src/permission.js#L170-L178）；本路由无 adminPerm 级别限制、physicalRoutePruningGates 为空，因此后端菜单路径只影响左侧导航显隐，不会阻断通过 URL 直达本页

### 2.3 页内控件门控（`uiElementGuards`）
- 树行「添加下级」按钮仅当 v-if="isList === 2"（栏目列表类型节点）时渲染，否则同一位置渲染 v-else 的「查看」按钮；「删除」按钮仅当 v-if="isExtend === 1" 时渲染
- 「默认栏目」列：isExtend === 1 时橙色显示「否」，v-else 显示「是」；「类型」列取 ['单篇文章','文章列表','栏目列表'][isList]
- 「发布权限」列的 el-tooltip 仅当 data.branchShow 为真时渲染，文本由 showBranchNames(data.branchUsable) 把 branchUsable 的 id 数组映射为 branchName 逗号串
- 弹窗「Banner配图」表单项仅 v-if="currentLevel === 1" 时出现；「修改栏目名称」表单项与「栏目名称」只读文本仅在 categoryObj.isExtend === 0 时出现；「栏目内容」单选组仅当 categoryObj.isExtend === 1 && hasAddCategory 时出现，其中「栏目」选项再受 v-if="currentLevel !== 3" 约束
- 「文章列表样式 / 时间显示配置 / 分支机构可发布 / 选择可发布的分支机构」整块 template 由 categoryObj.isList === 1 控制；「列表标题配置」额外要求 categoryObj.listStyle === 2；分支机构下拉与全选选项还要求 categoryObj.branchShow 为真，全选选项另受 shouldShowBranchSelectAll（branchList.length > 8）约束
- Banner 删除按钮 v-if="categoryObj.bannerImg"、栏目配图删除按钮 v-if="categoryObj.categoryImg"；树内按钮统一带 @click.stop，避免触发 el-tree 节点展开
- 弹窗标题由 computed titleVis 决定：hasAddCategory 为真显示「添加」，否则显示「编辑」

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：6 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页共 7 处前端调用点，其中 6 处命中后端契约（对应 6 条去重后端路由，属跨 2 个后端服务：`xhy-api`（1 条）、`xhy-info-service`（5 条）），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。其余 1 处调用（/admin/infoApp/category/{*}（UNMATCHED_FRONTEND_ONLY））未匹配到后端 v1 契约路由，其服务端鉴权策略暂无法基于后端契约断言。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件执行（本路由 keepAlive=false，每次进入都重新执行） → created 中第一句 this.getList()：getList() 是 async 方法，以 getArticleCategories({shId: this.$getShId()}) 发起一级栏目查询。注意 created 里 getList() 与紧接着的 getBranchList() 都没有 await，两个请求按源码顺序同步发起、无 await 阻塞、异步并发完成。（覆盖 `callId`: pc__articleCategories__c002__getArticleCategories）；结果：返回 res.data 作为数组，逐项补 list[i].isLeaf = list[i].isList !== 2（非栏目列表都是叶子节点）后写入 this.list；页面顶部按 `list.filter(item => item.online).length || 0` / `list.length || 0` 统计栏目上线数；errno !== 0 时仅 $message.warning(res.errmsg) 并终止，树保持空白。 （证据：`src/views/pc/category/articleCategories.vue#L265-L268`, `src/views/pc/category/articleCategories.vue#L333-L341`, `src/views/pc/category/articleCategories.vue#L5`）
2. **[created]** 条件：无条件执行（与 order 1 并发，未被 await 串行化） → created 中第二句 this.getBranchList()：以 branchList({shId: this.$getShId()}) 拉取分支机构列表，用于后续「分支机构可发布」多选、全选判定与发布权限列的名称回显。（覆盖 `callId`: pc__articleCategories__c001__branchList）；结果：取 res?.data?.list || [] 后再过滤 item.branchType !== 3，写入 this.branchList；errno !== 0 时仅 $message.warning(res.errmsg) 并终止，branchList 保持空数组，进而 shouldShowBranchSelectAll（branchList.length > 8）为假、全选选项不渲染。 （证据：`src/views/pc/category/articleCategories.vue#L298-L306`, `src/views/pc/category/articleCategories.vue#L255-L262`）

## 四、用户核心交互流

### 新增栏目（一级栏目 / 添加下级）（`flow_add_category`）
- **触发入口**：`添加栏目` / `@click.stop="clickCategoryAdd(1)"（树行内的「添加下级」为 @click.stop="clickCategoryAdd(level+1, data)"，渲染条件 v-if="isList === 2"）`（`src/views/pc/category/articleCategories.vue#L8`, `src/views/pc/category/articleCategories.vue#L57`）
- **前置条件**：顶部「添加栏目」固定按 level = 1 打开；行内「添加下级」仅在 isList === 2 的节点上出现，level 为当前层级 + 1
  1. 条件：无条件 → clickCategoryAdd(level, parentData) 先记录 this.dataEdit = parentData、this.currentLevel = level、this.hasAddCategory = true，再整体重置 categoryObj 为 {shId, categoryName: '', bannerImg: '', categoryImg: '', parentSn: parentData?.categorySn || 0, isList: level === 2 ? 1 : 2, listStyle: 1, sortType: 1, showTime: true, titleStyle: 1, isExtend: 1, publishTerm: 3, branchShow: false, branchUsable: []}，最后 categoryVis = true。 → 结果：弹窗以 computed titleVis = 「添加」打开；二级（level === 2）默认文章列表 isList = 1，一/三级默认栏目 isList = 2；isExtend 置 1 使「栏目内容」单选组可见，三级时「栏目」选项被 v-if="currentLevel !== 3" 隐藏。 （`src/views/pc/category/articleCategories.vue#L411-L436`, `src/views/pc/category/articleCategories.vue#L250-L253`, `src/views/pc/category/articleCategories.vue#L113-L120`）
  2. 条件：无条件（点击弹窗「确 定」），但名称为空或 branchShow 为真而 branchUsable 为空时提前 return → opt() 顺序校验：if (!this.categoryObj.categoryName) return this.$message.warning('请输入栏目名称')；if (this.categoryObj.branchShow && !this.categoryObj.branchUsable.length) return this.$message.warning('请选择可发布的分支机构')；随后 let api = this.hasAddCategory ? categoryAdd : categoryUpdate，调用 api(JSON.stringify({...this.categoryObj, online: 1, type: 1}))。（`callId`: pc__articleCategories__c006__categoryAdd） → 结果：errno !== 0 时仅 $message.warning(res.errmsg) 并 return（弹窗不关）；errno === 0 时 hint success、categoryVis = false，并把 res.data 补 res.isLeaf = res.isList !== 2 后用 this.$refs.tree.append(res, this.dataEdit) 直接把新节点挂到 dataEdit 之下，不重新拉取整棵树。 （`src/views/pc/category/articleCategories.vue#L482-L503`, `src/views/pc/category/articleCategories.vue#L186-L187`）

### 编辑栏目（`flow_edit_category`）
- **触发入口**：`编辑` / `@click.stop="categoryEdit(data, level)"`（`src/views/pc/category/articleCategories.vue#L59`）
- **前置条件**：树已加载出节点（getArticleCategories 成功）
  1. 条件：无条件 → categoryEdit(parentData, level) 置 this.dataEdit = parentData、hasAddCategory = false、currentLevel = level，并用行数据回填 categoryObj：id、shId、categoryName、originName || ''、bannerImg、categoryImg、parentSn || 0、isList、listStyle、sortType || 1、showTime、titleStyle、isExtend、publishTerm、branchShow || false、branchUsable || []，最后 categoryVis = true。 → 结果：弹窗以 titleVis = 「编辑」打开；isExtend === 0 的默认栏目会显示只读的「栏目名称」文本 + 可编辑的「修改栏目名称」输入框，非默认栏目则只显示一个可编辑的名称输入框。 （`src/views/pc/category/articleCategories.vue#L438-L465`, `src/views/pc/category/articleCategories.vue#L69-L79`）
  2. 条件：无条件（点击弹窗「确 定」），但名称为空或 branchShow 为真而 branchUsable 为空时提前 return → opt() 走同一套校验后，因 hasAddCategory 为 false 选择 categoryUpdate，仍然以 JSON.stringify({...this.categoryObj, online: 1, type: 1}) 整体提交。（`callId`: pc__articleCategories__c007__categoryUpdate） → 结果：errno === 0 时关闭弹窗并把 categoryObj 的每个键回写到 this.dataEdit（就地更新树节点数据，不重新请求列表）；errno !== 0 时只 toast warning 并停留弹窗。 （`src/views/pc/category/articleCategories.vue#L489-L502`）

### 切换栏目上线/隐藏（`flow_toggle_online`）
- **触发入口**：`状态列开关（span 包裹的 el-switch）` / `@click.stop="hasOnline(data, id-1)"`（`src/views/pc/category/articleCategories.vue#L43-L47`）
- **前置条件**：必须先通过 $confirm 二次确认（type: 'warning'），点「取消」不会发出请求
  1. 条件：无条件（确认对话框点「确定」后） → hasOnline(data, index) 先解构 {id, online, categoryName}，await this.$confirm(`确定要${online ? '隐藏' : '显示'}【${categoryName}】吗？`, '提示', {type: 'warning'})；确认后以 categoryOnline({shId: this.$getShId(), id}, data.online ? 'downLine' : 'online') 调用接口，第二个参数拼到 /infoApp/category/ 之后作为动作路径。（`callId`: pc__articleCategories__c004__categoryOnline） → 结果：以 $message[res.errno === 0 ? 'success' : 'warning'](res.errmsg) 提示；errno !== 0 时直接 return 不改动状态；errno === 0 时 data.online = !online 就地翻转树节点状态（开关立即变色，不重新拉取列表）。$confirm 被取消时 await 抛出且无 catch，接口不会发出。 （`src/views/pc/category/articleCategories.vue#L380-L394`）

### 删除栏目（`flow_delete_category`）
- **触发入口**：`删除` / `@click.stop="categoryDel(data, node)"（渲染条件 v-if="isExtend === 1"）`（`src/views/pc/category/articleCategories.vue#L60`）
- **前置条件**：仅非默认栏目可删：按钮由 v-if="isExtend === 1" 控制；必须先通过 $confirm 二次确认（文案含「删除后关联数据会丢失且不可恢复」）
  1. 条件：无条件（确认对话框点「确定」后） → categoryDel(data, node) 先 await this.$confirm('您确定要删除吗？删除后关联数据会丢失且不可恢复，请谨慎操作！', '提示', {type: 'warning'})；确认后组装 params = {shId: this.$getShId(), ...data}（把整份树节点数据平铺进请求）并调用 categoryDetele(params)。（`callId`: pc__articleCategories__c005__categoryDetele） → 结果：以 $message[res.errno === 0 ? 'success' : 'warning'](res.errmsg) 提示；errno === 0 时 this.$refs.tree.remove(node) 直接把该节点从树中摘除（不重新请求列表），errno !== 0 时保留节点。取消确认则因 reject 未捕获而不发请求。 （`src/views/pc/category/articleCategories.vue#L396-L408`）

### 查看栏目内容（跳转单篇文章编辑 / 新闻动态）（`flow_look_category`）
- **触发入口**：`查看` / `@click.stop="categoryLook(data)"（渲染条件：非 v-if="isList === 2" 时的 v-else 分支）`（`src/views/pc/category/articleCategories.vue#L58`）
- **前置条件**：文章列表类型必须已上线，否则被 if (!data.online) return this.$message.warning('请先上线！') 拦截
  1. 条件：仅在 data.isList === 0（单篇文章）时 → categoryLook(data) 执行 this.$router.push({path: '/pc/ExpandEdit', query: {categoryArticleSn: data.categorySn, categoryArticleName: data.categoryName}})。 → 结果：跳转到单篇文章编辑页 pc__ExpandEdit，并把栏目编号与名称通过 query 传过去供其 getDetailByCategorySn 回填正文。 （`src/views/pc/category/articleCategories.vue#L356-L364`）
  2. 条件：仅在 data.isList === 1（文章列表）时 → 先校验 if (!data.online) return this.$message.warning('请先上线！')；通过后执行 data.categorySn && this.$store.commit('PAGE_COMMON_STATE', ['NewsEvents', {lastCategorySn: data.categorySn}])，再 this.$router.push({path: '/new/NewsEvents', query: {jumpCarryCategorySn: data.categorySn}})。 → 结果：把当前栏目编号同时写入 Vuex（PAGE_COMMON_STATE.NewsEvents.lastCategorySn）与目标页 query.jumpCarryCategorySn，然后跳转新闻动态列表页 new__NewsEvents；未上线时只提示「请先上线！」并停留本页。 （`src/views/pc/category/articleCategories.vue#L365-L377`）

### 修改栏目排序号（`flow_change_sort_order`）
- **触发入口**：`排序号列（点击序号编辑）` / `<sort-order-update @changeSortOrder="(e) => changeSortOrder(e, data, node)">`（`src/views/pc/category/articleCategories.vue#L27-L32`）
- **前置条件**：行数据必须有 id（组件内 if (!row.id) return 拦截）；新排序号需通过组件校验：不能为空/负数，不能超过同层节点数，与原值相同则不请求
  1. 条件：无条件 → 共享组件 sort-order-update 内点击序号进入编辑态，失焦或回车触发 confirmSortOrder()；组件内部调用 src/api/pc.js#categoryMove，入参 {id, sortOrder}，并校验 orderSort > this.list.length 时提示「请输入正确的排序号，已超出！」。 → 结果：errno === 0 时 emit('changeSortOrder', {sortOrder}) 并收起输入框，否则只 toast warning。 （`src/views/pc/category/articleCategories.vue#L29-L30`, `src/components/util/sortOrderUpdate.vue#L89-L137`）
  2. 条件：仅在组件 emit changeSortOrder 后 → changeSortOrder(e, data, node) 先按 node.level 计算 defaultExpandedKeys（level 2 取 node.parent?.data?.id；level 3 取 node.parent?.parent?.data?.id 与 node.parent?.data?.id 两级），再调用 this.getList() 重新拉取整棵一级栏目树（与首屏同一个接口）。 → 结果：列表按后端最新 orderSort 重建；因为 getList() 只刷一级数据，三级节点所在层级通过 defaultExpandedKeys 恢复展开状态。 （`src/views/pc/category/articleCategories.vue#L468-L480`）

### 展开栏目树懒加载下级栏目（`flow_lazy_load_children`）
- **触发入口**：`树节点展开箭头` / `el-tree :load="loadNode" lazy :props="{isLeaf: 'isLeaf'}"`（`src/views/pc/category/articleCategories.vue#L23-L24`）
- **前置条件**：只有 isLeaf 为 false（即 isList === 2 的栏目列表节点）才会出现展开箭头并触发 loadNode
  1. 条件：仅在 node.level !== 0 时（根层级 node.level === 0 直接 resolve([]) 且不发请求） → loadNode(node, resolve) 取 node.data || {}，用其 categorySn 调用 await this.getParentList(data.categorySn)；getParentList 以 getArticleParentList({shId: this.$getShId(), parentSn}) 拉取下级栏目。（`callId`: pc__articleCategories__c003__getArticleParentList） → 结果：返回 res?.data?.list || [] 后逐项补 list[i].isLeaf = list[i].isList !== 2，再 resolve(list) 交给 el-tree 渲染下一层；errno !== 0 时仅 $message.warning(res.errmsg) 并返回空数组，该节点展开为空。 （`src/views/pc/category/articleCategories.vue#L317-L331`, `src/views/pc/category/articleCategories.vue#L343-L351`）

### 分支机构可发布开关与全选分支机构（`flow_branch_publish`）
- **触发入口**：`分支机构可发布（el-switch）` / `@change="changeBranchShowTip"（整块由 v-if="categoryObj.isList === 1" 控制）；同级下拉的全选选项为 @change="handleBranchUsableChange"`（`src/views/pc/category/articleCategories.vue#L148-L150`, `src/views/pc/category/articleCategories.vue#L152-L181`）
- **前置条件**：仅在编辑/新增的栏目 categoryObj.isList === 1（文章列表）时该区块才渲染；「选择可发布的分支机构」下拉与全选选项还要求 categoryObj.branchShow 为真，全选选项要求 branchList.length > 8
  1. 条件：仅在 this.categoryObj.isList === 1 且 val 为假（关闭开关）时继续 → changeBranchShowTip(val) 首句 if (this.categoryObj.isList !== 1 || val) return；关闭时 $confirm('关闭后分支机构已有的栏目和栏目下的新闻将被清空，确定要关闭吗？', '提示', {type: 'warning'})，确认后 this.categoryObj.branchUsable = []。 → 结果：确认关闭：清空已选分支机构；点「取消」则在 catch 里把 this.categoryObj.branchShow = true 恢复为开启状态；isList 非 1 或打开开关（val 为真）时直接 return，不弹提示。 （`src/views/pc/category/articleCategories.vue#L282-L296`）
  2. 条件：仅在 el-select 的选中值里包含 selectAllBranchValue（'__all_branch__'）时 → handleBranchUsableChange(value = []) 判断 if (!value.includes(this.selectAllBranchValue)) return；命中后计算 selectedBranchIds = value.filter(item => item !== this.selectAllBranchValue)，再按 selectedBranchIds.length === this.branchList.length 决定：已全选则置空（取消全选），否则 this.branchList.map(item => item.id) 全选。 → 结果：下拉在「全选分支机构 / 取消全选」之间整体切换（选项文案来自 computed isAllBranchSelected：branchList.length > 0 && 已选数量 === branchList.length）；普通选项变更时函数直接 return，保留用户手选结果。 （`src/views/pc/category/articleCategories.vue#L271-L280`, `src/views/pc/category/articleCategories.vue#L255-L262`）

### 上传/清除 Banner 与栏目配图（COS）（`flow_upload_image`）
- **触发入口**：`Banner配图 / 栏目配图（点击上传）` / `:http-request="httpRequestCos"（el-upload，accept=".jpg,.jpeg,.png"）`（`src/views/pc/category/articleCategories.vue#L82-L87`, `src/views/pc/category/articleCategories.vue#L98-L104`）
- **前置条件**：需先打开新增或编辑弹窗（categoryObj 已初始化）；Banner 配图仅在 currentLevel === 1 时渲染；两处上传都先经 :before-upload="beforeUploadMixin" 校验
  1. 条件：仅在 beforeUploadMixin 校验通过时 → mixin 的 beforeUploadMixin 用 acceptImgMixin 白名单校验类型（JPG/JPEG/PNG/BMP/GIF）并拦截 file.size / 1024 / 1024 > 20；通过后 httpRequestCos({file, onSuccess}) 调 cosUploadFileObj({filePath: file, typeName: 'expand', type: 'pcBg'})，成功后 onSuccess(res) 分别触发 handleAvatarSuccess（写 categoryObj.bannerImg）或 handleCategoryImgSuccess（写 categoryObj.categoryImg）。 → 结果：图片即时回显（经 cosW(250)），地址先落在弹窗表单里，需再点「确 定」才随 categoryObj 提交；格式或大小不合法时只 $message.warning 且不上传。 （`src/views/pc/category/articleCategories.vue#L505-L520`, `src/common/mixin.js#L433-L444`）
  2. 条件：仅在对应图片字段非空时（v-if="categoryObj.bannerImg" / v-if="categoryObj.categoryImg"） → 点右上角 el-icon-circle-close 分别执行内联赋值 categoryObj.bannerImg = '' 或 categoryObj.categoryImg = ''。 → 结果：配图从弹窗清空并回退为「+」占位符；仅清空前端表单值，同样需要「确 定」才写回后端。 （`src/views/pc/category/articleCategories.vue#L88-L93`, `src/views/pc/category/articleCategories.vue#L105-L110`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `pc__articleCategories__c001__branchList` | getBranchList | `GET /admin/chamber_branch/list` | `cb8bc0be942ca2778eeab13919afbbb7f49570cfa3a9357f6b78c4f76893e866` | - | `src/views/pc/category/articleCategories.vue#L300` |
| `pc__articleCategories__c002__getArticleCategories` | 初始化/加载 | `GET /admin/infoApp/category/articleCategories` | `e3d9f1ed6e1566b4d78752829fd2297be1dd3659179a2dcb99baed0df244eaee` | - | `src/views/pc/category/articleCategories.vue#L334` |
| `pc__articleCategories__c003__getArticleParentList` | getParentList | `GET /admin/infoApp/category/parent_list` | `909a2518d9f29585268f4a443a414c52c6eec4dc4a4eee641c763606f5234058` | - | `src/views/pc/category/articleCategories.vue#L348` |
| `pc__articleCategories__c004__categoryOnline` | span | `POST /admin/infoApp/category/{*}` | `UNMATCHED_FRONTEND_ONLY` | - | `src/views/pc/category/articleCategories.vue#L386-L389` |
| `pc__articleCategories__c005__categoryDetele` | 删除 | `POST /admin/infoApp/category/delete` | `63f649d3870df703514ef7c53ed5befd5468f02b09af091c45a01402340652c6` | - | `src/views/pc/category/articleCategories.vue#L403` |
| `pc__articleCategories__c006__categoryAdd` | 确 定 | `POST /admin/infoApp/category/add` | `d0961dc4d15110b1685a788a03be93ca2f0c70c788cb5bd44360363c9ecdec63` | if (this.hasAddCategory) ; if (!this.categoryObj.categoryName) return this.$message.warning('请输入栏目名称'); ; if (this.categoryObj.branchShow && !this.categoryObj.branchUsable.length) { return this.$message.w... | `src/views/pc/category/articleCategories.vue#L490` |
| `pc__articleCategories__c007__categoryUpdate` | 确 定 | `POST /admin/infoApp/category/update` | `8a222859450312aef609962110c04e24e2c6c7639319d8c5a0a2455a2745265c` | else of if (this.hasAddCategory) ; if (!this.categoryObj.categoryName) return this.$message.warning('请输入栏目名称'); ; if (this.categoryObj.branchShow && !this.categoryObj.branchUsable.length) { return this.$message.w... | `src/views/pc/category/articleCategories.vue#L490` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `pc__articleCategories__c001__branchList` | `data.list` | `list` | 是 | - | `src/views/pc/category/articleCategories.vue#L302` |
| `pc__articleCategories__c003__getArticleParentList` | `data.list` | `list` | 是 | - | `src/views/pc/category/articleCategories.vue#L350` |
| `pc__articleCategories__c006__categoryAdd` | `data.isLeaf` | `isLeaf` | 是 | - | `src/views/pc/category/articleCategories.vue#L496` |
| `pc__articleCategories__c006__categoryAdd` | `data.isList` | `isList` | 是 | - | `src/views/pc/category/articleCategories.vue#L496` |
| `pc__articleCategories__c006__categoryAdd` | `data.id` | `id` | 是 | - | `src/views/pc/category/articleCategories.vue#L497` |
| `pc__articleCategories__c007__categoryUpdate` | `data.isLeaf` | `isLeaf` | 是 | - | `src/views/pc/category/articleCategories.vue#L496` |
| `pc__articleCategories__c007__categoryUpdate` | `data.isList` | `isList` | 是 | - | `src/views/pc/category/articleCategories.vue#L496` |
| `pc__articleCategories__c007__categoryUpdate` | `data.id` | `id` | 是 | - | `src/views/pc/category/articleCategories.vue#L497` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__util__sortOrderUpdate`（`src/components/util/sortOrderUpdate.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `pc__ExpandEdit`（参数：categoryArticleSn, categoryArticleName，`src/views/pc/category/articleCategories.vue#L358-L364`）
  - `push` → `new__NewsEvents`（参数：jumpCarryCategorySn，`src/views/pc/category/articleCategories.vue#L371-L376`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__util__sortOrderUpdate`：el-tree 每层节点左侧都渲染共享组件 sort-order-update（tag: sort-order-update，:list="node.parent.childNodes.map(item => item.data)"），组件内部完成排序号校验并调用 src/api/pc.js#categoryMove，成功后 emit changeSortOrder 让父页重新拉取列表。（`src/views/pc/category/articleCategories.vue#L29-L30`, `src/components/util/sortOrderUpdate.vue#L89-L137`）
- **[vuex_write]** `Vuex:PAGE_COMMON_STATE`：categoryLook 在 data.isList === 1 且已上线时、跳转前执行 this.$store.commit('PAGE_COMMON_STATE', ['NewsEvents', {lastCategorySn: data.categorySn}])；但新闻动态页实际从 query.jumpCarryCategorySn 取值（src/views/publish/news/newsEvents.vue#L914），其 pageStateMixin 按 $route.fullPath 读取 pageCommonState（src/common/pageStateMixin.js#L10-L13），因此以 'NewsEvents' 为键的这次写入不会被目标页消费，真正传给目标页的是 query 参数。（`src/views/pc/category/articleCategories.vue#L367-L369`, `src/views/publish/news/newsEvents.vue#L911-L914`, `src/common/pageStateMixin.js#L10-L13`）
- **[route_navigation]** `pc__ExpandEdit`：「查看」命中单篇文章类型（data.isList === 0）时 this.$router.push({path: '/pc/ExpandEdit', query: {categoryArticleSn, categoryArticleName}}) 跳转单篇文章编辑页。（`src/views/pc/category/articleCategories.vue#L357-L364`）
- **[route_navigation]** `new__NewsEvents`：「查看」命中文章列表类型（data.isList === 1）且已上线时 this.$router.push({path: '/new/NewsEvents', query: {jumpCarryCategorySn: data.categorySn}}) 跳转新闻动态列表页。（`src/views/pc/category/articleCategories.vue#L371-L376`）
- **[file_upload_cos]** `COS:expand/pcBg`：Banner 配图与栏目配图共用 httpRequestCos，通过 cosUploadFileObj({filePath, typeName:'expand', type:'pcBg'}) 直传 COS，成功后分别写回 categoryObj.bannerImg / categoryObj.categoryImg。（`src/views/pc/category/articleCategories.vue#L505-L513`）

- **边界/异常**：isList === 2（栏目列表类型）的树节点 → 该类型节点的操作列渲染「添加下级」按钮（v-if="isList === 2"）、不渲染「查看」（「查看」在 v-else 分支、只对 isList 非 2 的节点出现），因此 categoryLook 不会被这类节点调用；categoryLook 只有 data.isList === 0（单篇文章）与 data.isList === 1（文章列表）两个分支、没有 else 兜底，对其它入参不做任何跳转。（`src/views/pc/category/articleCategories.vue#L57-L58`, `src/views/pc/category/articleCategories.vue#L356-L378`）
- **边界/异常**：新增/编辑弹窗中名称为空，或开启「分支机构可发布」但未选任何分支机构 → opt() 分别提示「请输入栏目名称」「请选择可发布的分支机构」并 return，不发请求、不关闭弹窗。（`src/views/pc/category/articleCategories.vue#L483-L487`）
- **边界/异常**：上下线或删除的 $confirm 被用户点「取消」 → hasOnline / categoryDel 中的 await this.$confirm(...) 抛出 reject 且无 catch，后续 categoryOnline / categoryDetele 请求不会发出，树节点状态不变。（`src/views/pc/category/articleCategories.vue#L384-L392`, `src/views/pc/category/articleCategories.vue#L397-L403`）
- **边界/异常**：懒加载根层级（node.level === 0） → loadNode 直接 return resolve([])，不发起 getArticleParentList；一级数据完全依赖 created 中的 getArticleCategories，因此 getList 失败时整棵树为空。（`src/views/pc/category/articleCategories.vue#L317-L321`）
- **边界/异常**：isAllBranchSelected / 全选选项的展示条件 → 全选选项仅在 shouldShowBranchSelectAll（this.branchList.length > 8）时渲染；isAllBranchSelected 同时要求 branchList.length > 0 且已选（剔除 __all_branch__ 标识项后）数量 === branchList.length，分支少于等于 8 个时用户只能逐个勾选。（`src/views/pc/category/articleCategories.vue#L255-L262`, `src/views/pc/category/articleCategories.vue#L161-L175`）
- **边界/异常**：branchUsable 中记录的 id 在 branchList 中不存在 → showBranchNames 会用 .find 找 branchName，取不到时 item 兜底为 {}，该 id 不贡献文本，最终只把能匹配到的机构名以逗号拼接展示。（`src/views/pc/category/articleCategories.vue#L308-L315`）
- **边界/异常**：getArticleCategories / chamber_branch/list / parent_list 返回 errno !== 0 → 三处都只 $message.warning(res.errmsg) 后终止对应流程：列表保持空、branchList 保持空数组、展开的节点解析为空数组。（`src/views/pc/category/articleCategories.vue#L335`, `src/views/pc/category/articleCategories.vue#L301`, `src/views/pc/category/articleCategories.vue#L349`）
- **边界/异常**：上传非 JPG/JPEG/PNG/BMP/GIF 或超过 20M 的图片 → beforeUploadMixin 直接 $message.warning 并 return false，不上传 COS、不写 categoryObj 的图片字段。（`src/common/mixin.js#L433-L444`）
- **边界/异常**：任一接口在网络/HTTP 层失败（超时、断网、5xx 等非业务 errno），或 COS 上传失败 → http.get / http.post / http.json 封装会 reject（src/plugins/axios.js#L298-L302、#L317-L321、#L344-L349），cosUploadFileObj 失败同样 reject；而 getList / getBranchList / getParentList / hasOnline / categoryDel / opt / httpRequestCos 均无 try/catch 或 .catch，异常不会进入源码里的 res.errno 分支、也不会弹出本页的 warning(res.errmsg)，而是成为未捕获的 Promise rejection——getList 失败时树保持原状，opt 失败时弹窗不关闭也不 append 节点；COS 上传失败由 cosUploadFileObj 内部弹错误提示后 reject（src/api/cos.js#L180-L192），图片字段不写回。（`src/plugins/axios.js#L298-L302`, `src/plugins/axios.js#L317-L321`, `src/plugins/axios.js#L344-L349`, `src/views/pc/category/articleCategories.vue#L333-L341`, `src/views/pc/category/articleCategories.vue#L482-L503`, `src/views/pc/category/articleCategories.vue#L505-L513`, `src/api/cos.js#L180-L192`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：排序号列的共享组件 sort-order-update 内部直接调用 src/api/pc.js#categoryMove 完成排序写操作，其接口字段与后端契约位于对应共享组件契约中。（`src/components/util/sortOrderUpdate.vue#L118-L136`, `src/views/pc/category/articleCategories.vue#L489-L490`）
- **[runtime_dependent]**（`refId=None`）：页面顶部「栏目上线：x/y」由 list.filter(item => item.online).length 与 list.length 前端直接计算，只统计当前已加载的一级栏目；展开懒加载出来的下级节点不会计入该分母，计数口径与实际栏目总数可能不一致。（`src/views/pc/category/articleCategories.vue#L4-L6`）
