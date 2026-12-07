# `/pc/navBarList` — 平台官网 > 导航栏管理

- **`pageId`**：`pc__navBarList` · **菜单域**：`pc` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/pc/category/zhNavBarList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3636-L3644`

## 一、页面概览

「导航栏管理」页（/pc/navBarList?siteId=）位于「平台官网」域，入口组件 zhNavBarList 先从 $route.query.siteId 取站点 ID 再渲染 navBarList 主体：页面用可拖拽的 el-tree 展示官网导航栏树（单篇文章 / 文章列表 / 栏目列表 / 单个链接 / 链接列表），支持添加导航栏、添加下级、编辑链接、编辑分支机构显示方式与删除节点，这些操作都只改内存中的树、不直接调用写接口（新增栏目时 addSubCategory 还会为展开子栏目再发 getArticleParentList / classificationList 读请求），最终由底部固定按钮栏「提交」一次性 POST /admin/infoApp/web/saveNavBars 落库。首屏在 created 中同步连发三次请求：先 GET /admin/infoApp/web/navBars 取树，再以 Promise.all 并发取从业人员的两种 subjectType 类型列表。路由静态声明 meta.hidden，但菜单显隐由后端 res.path 重算，登录后可按 URL 直达。

## 二、四层权限与入口约束

- **访问入口**：入口在「平台官网 -> 网页配置」(/pc/homeSet) 的 headSet 组件：goNavBarList() 以 this.$router.push({path: '/pc/navBarList', query: {siteId}}) 跳入（src/views/pc/homeSet/components/headSet.vue#L525-L532）；也可由已登录用户直接访问 /pc/navBarList?siteId=xx。静态路由对该子路由声明了 meta.hidden: true，但左侧菜单是否出现仍由后端 res.path 重算决定。
- **URL 参数**：siteId=官网站点 ID（zhNavBarList 第 18 行 this.siteId = this.$route.query.siteId * 1 读取，并以 :siteId 作为 prop 传给 nav-bar-list；随后 navBars 查询与保存提交都带该 siteId）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/pc/navBarList`） · 静态隐藏：`True`
- 静态路由表为该子路由声明了 meta.hidden: true（staticHidden: true），另有 meta.title: '导航栏管理'，未配置 meta.adminPerm
- 左侧导航显隐由 permission.js 第 42–44 行运行时重算：本路由无 meta.adminPerm，故 child.meta.hidden = !checkPathExistence(role, '/pc', '/pc/navBarList')，静态 hidden 会被该赋值覆盖——后端 res.path 返回该路径时左侧菜单显示、未返回时隐藏（只决定左侧导航，不影响路由注册与直达）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 的 whiteList 名单内（第 158 行 whiteList.includes(to.path) 的放行分支对它不成立）：未取到 shId / adminId / Authorization 时统一 next({path: '/login'})，即必须登录后才能访问
- 登录后 loadChamberRoutes 把 asyncRouterMap 全量 addRoutes 注册，beforeEach 第 170–178 行只按登录态与 to.matched[].meta.adminPerm 拦截直达；本路由无 meta.adminPerm、无 proRouter 物理裁剪，后端菜单路径不参与 URL 直达拦截

### 2.3 页内控件门控（`uiElementGuards`）
- 树节点「添加下级」仅在 (isList === 2 && ![27, 28, 29, 24, 12].includes(data.categorySn)) || isList === 4 时渲染（会员风采、专家风采、供求、培训、分支机构等类目不允许加下级）
- 树节点「编辑」有两个独立按钮：链接编辑仅在 isList === 3 || isList === 4 时渲染；分支机构栏目编辑仅在 [24].includes(data.categorySn) 时渲染
- 树节点「删除」无条件渲染；el-tree 启用 draggable 且 :allow-drop="allowDrop"，只有同层级同父节点的 next / prev 拖拽被允许
- 新增/编辑弹窗内三个 Tab 按可用性渲染：栏目 v-if="canAddCategory"、链接列表 v-if="canAddLinkList"、单个链接 v-if="canAddSingleLink"，由 updateAvailableTabs / addAvailableTabs 依据入口层级与 isList 计算并把 navBarTab 重置到可用项
- 「二级栏目」下拉仅在 secondaryCategoryList.length > 0 时渲染（placeholder「可选，不选则添加整个一级栏目」，clearable）
- 弹窗底部「确 定」二选一：v-if="isAddNav" 时为 opt(navBarTab)，v-if="!isAddNav" 时为 linkSave(navBarTab)；「取 消」只置 categoryVis = false
- 单个链接 Tab 内从业类型下拉仅在 showPractitionerType 为真（practitionerLinkPrefix 为 /practiceSearch/ 或 /practiceCompanyDirectory/）时渲染，:clearable="currentPractitionerSubjectType === 2"；未选类型时显示 el-alert「请选择从业人员类型，系统将自动生成对应的链接地址」（needPractitionerType && !categoryObj.practitionerTypeId）
- 「可选链接」下拉中个人/单位会员相关选项按协会权限裁剪：v-if="$allowMemberType(1)" / v-if="$allowMemberType(2)"
- 证书模板 / 证书分类 / 信息查询三个 router-link 仅在 categoryObj.singleLinkUrl 分别包含 '证书Id' / '证书分类Id' / '信息查询Id' 时显示；「项目申报id」占位符未替换时显示 el-alert 提示

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 6 处前端调用点全部命中后端契约（对应 5 条去重后端路由，属跨 2 个后端服务：`xhy-api`（2 条）、`xhy-info-service`（3 条）），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 入口组件 zhNavBarList 的 created 执行 this.siteId = this.$route.query.siteId * 1，模板以 <nav-bar-list :siteId="siteId"> 挂载主体组件 navBarList（navBarList 的 props 声明 siteId 为 Number，默认 0）。；结果：主体组件拿到数字型 siteId，后续 navBars 查询与保存均带该站点 ID。 （证据：`src/views/pc/category/zhNavBarList.vue#L1-L19`, `src/views/pc/category/navBarList.vue#L236-L241`）
2. **[created]** 条件：无条件 → 主体组件 created 第一行调用 this.getList()：以 await getNavBars({shId: this.$getShId(), siteId: this.siteId}) 发起 GET /admin/infoApp/web/navBars，成功后用 _getList 递归加工（isList !== 2 的节点标记 isLeaf = true；isList 属于 [0,1,3] 的节点删除 children；isList === 2 且有 children 时继续递归）后赋给 this.list。（覆盖 `callId`: pc__navBarList__c001__getNavBars）；结果：渲染导航栏树与顶部「总数: {{ list.length }}」；res.errno !== 0 时只弹 warning(res.errmsg) 不赋值，树为空。 （证据：`src/views/pc/category/navBarList.vue#L323-L352`）
3. **[created]** 条件：无条件（created 未 await 前一步的 getList，navBars 请求先发出后本方法立即同步发起两个类型请求，由 Promise.all 并发完成、互不阻塞） → 主体组件 created 第二行调用 this.getPractitionerTypeList()：const [personRes, companyRes] = await Promise.all([practitionerTypeList({shId, subjectType: 1}), practitionerTypeList({shId, subjectType: 2})])，两者各自 errno === 0 时才分别写入 this.practitionerTypeList / this.practitionerCompanyTypeList，异常仅 console.error('获取从业类型列表失败:', e)。（覆盖 `callId`: pc__navBarList__c004__practitionerTypeList, pc__navBarList__c005__practitionerTypeList）；结果：单个链接 Tab 的「从业人员类型 / 从业机构类型」下拉在需要时有数据源；该接口失败不影响导航栏树渲染，只是下拉为空。 （证据：`src/views/pc/category/navBarList.vue#L323-L326`, `src/views/pc/category/navBarList.vue#L398-L410`）

## 四、用户核心交互流

### 添加一级导航栏（`flow_add_nav_bar`）
- **触发入口**：`添加导航栏` / `@click.stop="clickCategoryAdd(0)"`（`src/views/pc/category/navBarList.vue#L8`）
- **前置条件**：页面已进入，顶部按钮无条件渲染
  1. 条件：无条件 → clickCategoryAdd(0)：先置 isAddNav = true、dataEdit = undefined（调用时只传了 level = 0，data 实参为 undefined）并清空 categoryObj 全部字段与 secondaryCategoryList；因 level === 0 成立，this.categoryList = await this.getParentList(data?.categorySn || 0) 拉取可选一级栏目，随后 updateAvailableTabs(0, data) 把 canAddCategory / canAddLinkList / canAddSingleLink 全置 true 并把 navBarTab 归到 '1'，最后打开 categoryVis 弹窗（标题「添加」）。 → 结果：弹出带「栏目 / 链接列表 / 单个链接」三个 Tab 的新增弹窗，「一级栏目」下拉已填充数据。 （`src/views/pc/category/navBarList.vue#L45-L54`, `src/views/pc/category/navBarList.vue#L460-L478`, `src/views/pc/category/navBarList.vue#L652-L676`）

### 给某个栏目或链接列表添加下级节点（`flow_add_child_node`）
- **触发入口**：`添加下级` / `@click.stop="clickCategoryAdd(level, data)"`（`src/views/pc/category/navBarList.vue#L34-L36`）
- **前置条件**：节点满足 v-if="(isList === 2 && ![27, 28, 29, 24, 12].includes(data.categorySn)) || isList === 4"
  1. 条件：仅在 data.isList === 2（栏目列表）时 → 清空表单后执行 this.categoryList = await this.getParentList(data?.categorySn || 0)，再 updateAvailableTabs(level, data) 按层级裁剪：level === 1 时 canAddCategory=true、canAddLinkList=false、canAddSingleLink=true；level 更深时 canAddCategory=true、canAddLinkList=false、canAddSingleLink=false，均把 navBarTab 归到 '1'，最后打开弹窗。 → 结果：弹窗以新增模式打开且只保留「栏目」Tab（更深层级连单个链接也不允许）。 （`src/views/pc/category/navBarList.vue#L468-L471`, `src/views/pc/category/navBarList.vue#L658-L669`）
  2. 条件：仅在 data.isList === 4（链接列表）时 → 把 categoryObj.singleLinkName / categoryObj.singleLinkUrl 置空，updateAvailableTabs 命中 dataEdit.isList === 4 && level === 1 分支：canAddCategory=false、canAddLinkList=false、canAddSingleLink=true、navBarTab='3'，然后打开弹窗。 → 结果：弹窗只显示「单个链接」Tab，可直接给该链接列表追加一条链接。 （`src/views/pc/category/navBarList.vue#L472-L477`, `src/views/pc/category/navBarList.vue#L670-L675`）

### 编辑单个链接或链接列表节点（`flow_edit_link_node`）
- **触发入口**：`编辑（链接）` / `@click.stop="editLink(level, data)"`（`src/views/pc/category/navBarList.vue#L37`）
- **前置条件**：节点满足 v-if="isList === 3 || isList === 4"；进入编辑模式后 isAddNav = false，弹窗底部「确 定」切到 linkSave(navBarTab)
  1. 条件：仅在 data.isList === 3（单个链接）时 → editLink 回填 categoryObj.singleLinkName = categoryName、categoryObj.singleLinkUrl = linkUrl，并用正则 /\/(practiceSearch|practiceDirectory|practiceCompanyDirectory)\/(\d+)/ 从旧链接里解析出 practitionerTypeId；addAvailableTabs 命中 isList === 3 分支锁死 navBarTab='3'（canAddCategory=false、canAddLinkList=false、canAddSingleLink=true），打开弹窗。 → 结果：弹窗回显链接名称、链接地址与从业类型，用户可改名、改地址后保存。 （`src/views/pc/category/navBarList.vue#L481-L498`, `src/views/pc/category/navBarList.vue#L678-L683`）
  2. 条件：仅在 data.isList === 4（链接列表）时 → editLink 回填 categoryObj.linkListName = categoryName，addAvailableTabs 命中 isList === 4 && level === 1 分支：canAddCategory=false、canAddLinkList=true、canAddSingleLink=false、navBarTab='2'，打开弹窗。 → 结果：弹窗只显示「链接列表」Tab，可修改列表名称。 （`src/views/pc/category/navBarList.vue#L499-L503`, `src/views/pc/category/navBarList.vue#L684-L689`）

### 编辑分支机构栏目的显示方式（`flow_edit_branch_category`）
- **触发入口**：`编辑（分支机构栏目）` / `@click.stop="editcategory(level, data)"`（`src/views/pc/category/navBarList.vue#L38`）
- **前置条件**：节点满足 v-if="[24].includes(data.categorySn)"（分支机构）
  1. 条件：无条件 → editcategory：置 isAddNav = false、dataEdit = data，branchShowType = data.branchShowType || 1，打开 editCategoryVis 弹窗，弹窗内只有「显示方式」下拉（1 按分类显示 / 2 不按分类直接显示）与一行说明「修改后点击页面底部提交按钮即可生效」。 → 结果：弹出「编辑」弹窗并回显该分支机构当前的显示方式。 （`src/views/pc/category/navBarList.vue#L191-L209`, `src/views/pc/category/navBarList.vue#L507-L513`）
  2. 条件：点击弹窗「确 定」时（@click="confirmEdit()"） → confirmEdit：把 this.branchShowType 写回树内节点 this.dataEdit.branchShowType，并置 editCategoryVis = false 关闭弹窗；不发任何接口，改动只存在树数据里，必须再点页面底部「提交」才随 saveNavBars 落库。 → 结果：弹窗关闭，树内该分支机构节点的 branchShowType 已更新但尚未保存。 （`src/views/pc/category/navBarList.vue#L201-L208`, `src/views/pc/category/navBarList.vue#L515-L518`）

### 删除导航栏树节点（`flow_delete_tree_node`）
- **触发入口**：`删除` / `@click.stop="categoryDel(data, node)"`（`src/views/pc/category/navBarList.vue#L39`）
- **前置条件**：节点无条件渲染「删除」按钮，无二次确认；若删除的是父节点，el-tree.remove(node) 会连同其整棵子树一起移除
  1. 条件：无条件 → categoryDel(data, node)：直接 this.$refs.tree.remove(node) 把该节点（及其子树）从 el-tree 数据中移除，不发任何接口请求。 → 结果：树中该节点立即消失；「总数」取的是根数组 list.length，删除子节点时该数字不变，且删除只有在点底部「提交」后才真正落库。 （`src/views/pc/category/navBarList.vue#L5`, `src/views/pc/category/navBarList.vue#L455-L457`）

### 选择一级栏目并按其下二级栏目联动（`flow_select_primary_category`）
- **触发入口**：`请选择一级栏目` / `@change="onPrimaryCategoryChange"`（`src/views/pc/category/navBarList.vue#L50-L54`）
- **前置条件**：弹窗「栏目」Tab 可见（v-if="canAddCategory"）
  1. 条件：无条件 → onPrimaryCategoryChange(primaryId)：先把 categoryObj.secondaryId = ''、secondaryCategoryList = []；`if (!primaryId) return;` 后在 categoryList 里按 id 找 primary，仅当 primary && primary.isList === 2 时 this.secondaryCategoryList = await this.getParentList(primary.categorySn || 0)，从而渲染「二级栏目」下拉。 → 结果：一级栏目为栏目列表类型时出现二级栏目下拉，其余类型不出现；清空选择时联动清空二级项。 （`src/views/pc/category/navBarList.vue#L358-L366`）
  2. 条件：仅在 primary.categorySn === 14（分类导航）时走 classificationList 分支，否则走 getArticleParentList 分支 → getParentList(parentSn)：parentSn === 14 时用 classificationList({shId, page: 1, size: 10000, type: 16})（不带 parentSn）；其余情况用 getArticleParentList({shId, parentSn, page: 1, limit: 10000})。res.errno !== 0 时 warning(res.errmsg)，成功返回 res?.data?.list || []。（`callId`: pc__navBarList__c002__getArticleParentList, pc__navBarList__c003__classificationList） → 结果：二级栏目下拉拿到候选数据；后续新增子栏目（addSubCategory）复用同一方法逐层递归。 （`src/views/pc/category/navBarList.vue#L368-L393`）

### 选择可选链接与从业类型自动生成链接地址（`flow_single_link_option`）
- **触发入口**：`可选链接` / `@change="onSingleLinkUrlChange"`（`src/views/pc/category/navBarList.vue#L79-L147`）
- **前置条件**：弹窗「单个链接」Tab 可见（v-if="canAddSingleLink"）
  1. 条件：无条件 → onSingleLinkUrlChange(val)：把 categoryObj.singleLinkUrl 直接置为 val || ''；若 val === '/practiceCompanyDirectory' 或包含 '从业人员类型id' / '从业机构类型id'，同时把 categoryObj.practitionerTypeId 清空，避免人员与机构的类型 ID 串用。 → 结果：「链接地址」输入框被预设链接覆盖，从业类型回到未选状态。 （`src/views/pc/category/navBarList.vue#L432-L437`）
  2. 条件：仅在 showPractitionerType 为真时（practitionerLinkPrefix 为 /practiceSearch/ 或 /practiceCompanyDirectory/），出现从业类型下拉并触发 onPractitionerTypeChange → onPractitionerTypeChange(typeId)：无 typeId 时若前缀为 /practiceCompanyDirectory/ 则把 singleLinkUrl 回填为 '/practiceCompanyDirectory'，否则直接返回；有 typeId 时按 `this.categoryObj.singleLinkUrl = `${prefix}${typeId}${query}`` 拼装，query 在从业机构场景为 '?hideSide=true'，从业人员场景为空串。 → 结果：链接地址被自动改写为 /practiceSearch/{类型ID} 或 /practiceCompanyDirectory/{类型ID}?hideSide=true 形式。 （`src/views/pc/category/navBarList.vue#L287-L307`, `src/views/pc/category/navBarList.vue#L416-L426`）

### 新增模式下确定并挂载节点到导航树（`flow_confirm_add_node`）
- **触发入口**：`确 定（新增模式）` / `@click="opt(navBarTab)"`（`src/views/pc/category/navBarList.vue#L186`）
- **前置条件**：isAddNav === true
  1. 条件：仅在 navBarTab === '1'（栏目）时 → opt('1')：categoryObj.id 为空则 return this.$message.warning('请选择栏目！')；否则先关闭弹窗，按 secondaryId（选了二级栏目）或 id 在 secondaryCategoryList / categoryList 中定位 data，若目标列表已存在同 id 则提示「请勿重复添加！」并 return；随后 this.$refs.tree.append(data, this.dataEdit) 挂到父节点，data.isList === 2 时再 await this.addSubCategory(data) 递归把其下所有栏目一并挂上。 → 结果：栏目节点挂到父节点下；data.isList === 2 时还会 await addSubCategory，立即为取子栏目发起 getParentList（GET /infoApp/category/parent_list，parentSn === 14 时改走 GET /classification/getList）并逐层挂入——本步会发这些读请求，但不改后端数据，落库仍靠底部「提交」。 （`src/views/pc/category/navBarList.vue#L522-L542`, `src/views/pc/category/navBarList.vue#L607-L616`）
  2. 条件：仅在 navBarTab === '2'（链接列表）时 → opt('2')：linkListName 为空则提示「请输入链接列表名称！」；否则关闭弹窗并以 Date.now() 生成 id 构造 {categoryName: linkListName, originName: '链接列表', isList: 4, isLeaf: true, children: []}，同名时提示「请勿重复添加！」，否则 this.$refs.tree.append(data, this.dataEdit)。 → 结果：树中新增一个「链接列表」类型节点（originName 固定为「链接列表」）。 （`src/views/pc/category/navBarList.vue#L543-L559`）
  3. 条件：仅在 navBarTab === '3'（单个链接）时 → opt('3')：依次校验链接名称（「请输入链接名称！」）、链接地址（「请输入链接地址！」）与 `this.needPractitionerType && !this.categoryObj.practitionerTypeId` 时的从业类型必选（「请选择从业人员类型！」）；全部通过后以 Date.now() 造 id 构造 {categoryName, originName: '单个链接', linkUrl, isList: 3, isLeaf: true}，同名提示后 append。 → 结果：树中新增一个「单个链接」类型叶子节点，linkUrl 为当前填写的地址。 （`src/views/pc/category/navBarList.vue#L560-L584`）

### 编辑模式下确定并写回树节点数据（`flow_confirm_link_save`）
- **触发入口**：`确 定（编辑模式）` / `@click="linkSave(navBarTab)"`（`src/views/pc/category/navBarList.vue#L187`）
- **前置条件**：isAddNav === false（由 editLink 进入）
  1. 条件：仅在 navBarTab === '2'（链接列表）时 → linkSave('2')：linkListName 为空则提示「链接列表名称不能为空」；否则把 this.dataEdit.categoryName 直接改写为 categoryObj.linkListName 并关闭弹窗。 → 结果：树中该链接列表节点的名称立即变化，但仍需底部「提交」才落库。 （`src/views/pc/category/navBarList.vue#L588-L591`）
  2. 条件：仅在 navBarTab === '3'（单个链接）时 → linkSave('3')：校验链接名称（「链接名称不能为空」）、链接地址（「链接地址不能为空」）与从业类型必选（「请选择从业人员类型！」）；通过后写 this.dataEdit.categoryName = categoryObj.singleLinkName、this.dataEdit.linkUrl = categoryObj.singleLinkUrl，再置 categoryVis = false 关闭弹窗。 → 结果：树中该链接节点的名称与地址被改写，未点「提交」不落库。 （`src/views/pc/category/navBarList.vue#L592-L605`）

### 提交保存官网导航栏（`flow_save_nav_bars`）
- **触发入口**：`提交` / `@click="saveNav"（位于 fixed-bottom-btn 的 btn 插槽）`（`src/views/pc/category/navBarList.vue#L211-L216`）
- **前置条件**：在 $confirm('保存后官网即时生效，确定要保存吗？', '提示', {type: 'warning'}) 弹窗中点确认；点取消会进入 catch 静默返回
  1. 条件：仅在用户确认 $confirm 后（取消则整段 catch (e) {} 吞掉，不发请求） → saveNav：用局部 getSn 递归把树转成提交结构——带 categorySn 的节点只保留 categorySn，其余节点保留 isList / categoryName（有 linkUrl 时附 linkUrl），children 递归；categorySn === 24 时额外附带 branchShowType。然后 await saveNavBars({navBars: JSON.stringify(getSn(this.list)), shId: this.$getShId(), siteId: this.siteId})，按 res.errno 弹 success / warning(res.errmsg)。（`callId`: pc__navBarList__c006__saveNavBars） → 结果：整棵导航树一次性提交，官网导航栏即时生效并提示 res.errmsg；树形中间态只在内存中，刷新页面会以服务端返回重建。 （`src/views/pc/category/navBarList.vue#L618-L648`）

### 返回网页配置页（`flow_return_home_set`）
- **触发入口**：`返回` / `@click="returnHomeSet"（位于 fixed-bottom-btn 的 btn 插槽）`（`src/views/pc/category/navBarList.vue#L214`）
- **前置条件**：无条件（不校验是否有未提交的改动）
  1. 条件：无条件 → returnHomeSet：先 this.$closeTagView() 关闭当前标签页（全局方法内部 commit SET_NEED_REFRESH 并 dispatch delVisitedViews），再 this.$router.push({path: '/pc/homeSet', query: {id: this.siteId}}) 回到网页配置页。 → 结果：当前「导航栏管理」标签页被关闭并跳转到 /pc/homeSet?id={siteId}；未点「提交」的树改动全部丢弃。 （`src/views/pc/category/navBarList.vue#L328-L334`, `src/common/index.js#L250-L260`）

### 跳转证书模板/证书分类/信息查询列表页查地址（`flow_open_reference_pages`）
- **触发入口**：`证书模板 / 证书分类 / 信息查询（router-link span）` / `<router-link to="/cert/certList" tag="span"> 等三处 router-link`（`src/views/pc/category/navBarList.vue#L171-L179`）
- **前置条件**：弹窗「单个链接」Tab 可见，且 categoryObj.singleLinkUrl 分别包含 '证书Id' / '证书分类Id' / '信息查询Id' 占位符
  1. 条件：仅在 categoryObj.singleLinkUrl.includes('证书Id') 时显示 → 点击「证书模板」router-link，路由跳转到 /cert/certList 列表页，以便在查询设置里复制完整证书地址回填。 → 结果：离开当前页进入证书模板列表页（当前弹窗内的未保存内容随之丢弃）。 （`src/views/pc/category/navBarList.vue#L171-L173`）
  2. 条件：仅在 categoryObj.singleLinkUrl.includes('证书分类Id') 时显示 → 点击「证书分类」router-link，路由跳转到 /cert/certTag 列表页。 → 结果：离开当前页进入证书分类列表页。 （`src/views/pc/category/navBarList.vue#L174-L176`）
  3. 条件：仅在 categoryObj.singleLinkUrl.includes('信息查询Id') 时显示 → 点击「信息查询」router-link，路由跳转到 /new/infoQueryList 列表页（提示语：列表页 > 配置 > 查询配置 中复制完整地址）。 → 结果：离开当前页进入信息查询列表页。 （`src/views/pc/category/navBarList.vue#L177-L179`）

### 拖拽调整同层导航栏顺序（`flow_drag_sort_nav_tree`）
- **触发入口**：`名称列提示「（可拖拽排序）」+ el-tree 节点拖拽` / `:draggable + :allow-drop="allowDrop"`（`src/views/pc/category/navBarList.vue#L14-L20`）
- **前置条件**：被拖节点与目标节点同层级、且父节点相同
  1. 条件：拖放过程中 el-tree 逐次回调 allowDrop 判定是否允许放置 → allowDrop(draggingNode, dropNode, type)：draggingNode.level !== dropNode.level 直接返回 false（禁止跨层级）；同层级时只有 draggingNode.parent.id === dropNode.parent.id 才允许 type === 'next' || type === 'prev'，跨父级返回 false。 → 结果：仅同一父节点下的相邻位置可放置，排序结果保存在树数据中，需点底部「提交」才同步到官网。 （`src/views/pc/category/navBarList.vue#L440-L452`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `pc__navBarList__c001__getNavBars` | 初始化/加载 | `GET /admin/infoApp/web/navBars` | `1a0baab251e9ce76f18846ed5719a1bdfeb87e540a6724f4a9a7a12b46136903` | - | `src/views/pc/category/navBarList.vue#L336` |
| `pc__navBarList__c002__getArticleParentList` | getParentList | `GET /admin/infoApp/category/parent_list` | `909a2518d9f29585268f4a443a414c52c6eec4dc4a4eee641c763606f5234058` | else of if (parentSn === 14) | `src/views/pc/category/navBarList.vue#L390` |
| `pc__navBarList__c003__classificationList` | getParentList | `GET /admin/classification/getList` | `965f01305ce57eca1eed12ea263c3adaeace41e3e5ee142ae1e3a17804b2c62b` | if (parentSn === 14) | `src/views/pc/category/navBarList.vue#L390` |
| `pc__navBarList__c004__practitionerTypeList` | getPractitionerTypeList | `GET /admin/practitionerType/typeList` | `8218eb4b2af1f66d47e2fe8afbc53aebfae55487a8cd164c4e2d577693595244` | - | `src/views/pc/category/navBarList.vue#L402` |
| `pc__navBarList__c005__practitionerTypeList` | getPractitionerTypeList | `GET /admin/practitionerType/typeList` | `8218eb4b2af1f66d47e2fe8afbc53aebfae55487a8cd164c4e2d577693595244` | - | `src/views/pc/category/navBarList.vue#L403` |
| `pc__navBarList__c006__saveNavBars` | 提交 | `POST /admin/infoApp/web/saveNavBars` | `0d10b85ca7415b2ece0881089bc9e1c5b07dcf3a24801612cdf9bdd5d3f82213` | - | `src/views/pc/category/navBarList.vue#L644` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `pc__navBarList__c002__getArticleParentList` | `data.list` | `list` | 是 | - | `src/views/pc/category/navBarList.vue#L392` |
| `pc__navBarList__c003__classificationList` | `data.list` | `list` | 是 | - | `src/views/pc/category/navBarList.vue#L392` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__util__fixedBottomBtn`（`src/components/util/fixedBottomBtn.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `push` → `pc__homeSet`（参数：id，`src/views/pc/category/navBarList.vue#L333`）
  - `router_link` → `cert__certList`（参数：无，`src/views/pc/category/navBarList.vue#L172`）
  - `router_link` → `cert__certTag`（参数：无，`src/views/pc/category/navBarList.vue#L175`）
  - `router_link` → `new__infoQueryList`（参数：无，`src/views/pc/category/navBarList.vue#L178`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__util__fixedBottomBtn`：页面底部挂载共享组件 fixed-bottom-btn（tagName fixed-bottom-btn），通过 btn 插槽承载「提交」与「返回」两枚 el-button，是本页保存与退出的唯一入口。（`src/views/pc/category/navBarList.vue#L211-L216`）
- **[route_navigation]** `pc__homeSet`：「返回」调用 returnHomeSet：先 $closeTagView() 关闭当前标签页，再 push 到 /pc/homeSet 并带 query.id = siteId。（`src/views/pc/category/navBarList.vue#L328-L334`）
- **[route_navigation]** `cert__certList cert__certTag new__infoQueryList`：「单个链接」Tab 内三处 router-link 分别指向 /cert/certList、/cert/certTag、/new/infoQueryList，仅在链接地址含对应占位符（证书Id / 证书分类Id / 信息查询Id）时渲染。（`src/views/pc/category/navBarList.vue#L171-L179`）
- **[vuex_write]** `Vuex:tagsView（SET_NEED_REFRESH / delVisitedViews）`：「返回」先调用全局方法 $closeTagView（src/common/index.js#L250-L260）：commit SET_NEED_REFRESH 并 dispatch delVisitedViews 关闭当前标签页。（`src/views/pc/category/navBarList.vue#L330`, `src/common/index.js#L250-L260`）
- **[api_mutation]** `/admin/infoApp/web/saveNavBars`：「提交」把整棵导航树序列化成 navBars JSON 后一次性写库，成功后官网导航栏即时生效（这是本页唯一写接口）。（`src/views/pc/category/navBarList.vue#L639-L645`）

- **边界/异常**：直接访问 /pc/navBarList 而 query 未带 siteId → zhNavBarList 的 this.$route.query.siteId * 1 得到 NaN，siteId prop 为 NaN，getNavBars 与 saveNavBars 提交的 siteId 都是 NaN，导航栏数据无法正确定位。（`src/views/pc/category/zhNavBarList.vue#L12-L18`, `src/views/pc/category/navBarList.vue#L335-L341`）
- **边界/异常**：GET /admin/infoApp/web/navBars 返回 res.errno !== 0 → 仅 this.$message.warning(res.errmsg) 后 return，this.list 保持空数组，树与「总数」都为空。（`src/views/pc/category/navBarList.vue#L335-L341`）
- **边界/异常**：从业人员类型接口报错 → 业务失败（res.errno !== 0）时两个请求都正常 resolve，代码只跳过赋值、页面不提示，两类类型数组保持空、从业类型下拉无选项；若请求在 HTTP/网络层 reject，全局 axios 响应拦截器会先弹「后台不能连接，请检查网络或联系协会易系统管理员」，随后 Promise.all 的 reject 被本方法 catch 捕获、仅 console.error，页面无额外提示。（`src/views/pc/category/navBarList.vue#L398-L410`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：点「提交」后在「保存后官网即时生效，确定要保存吗？」弹窗里点取消 → 进入 saveNav 的 catch (e) {} 分支被静默吞掉：不发 saveNavBars 请求、不提示、树数据保持不变。（`src/views/pc/category/navBarList.vue#L619-L647`）
- **边界/异常**：单个链接选了「从业人员」类预设链接但未选从业类型 → opt 提示「请选择从业人员类型！」，linkSave 同样校验并提示，节点不会被加入/改写。（`src/views/pc/category/navBarList.vue#L565-L567`, `src/views/pc/category/navBarList.vue#L597-L599`）
- **边界/异常**：点了「删除」但未点底部「提交」就刷新或返回 → categoryDel 只执行 $refs.tree.remove(node)，没有任何删除接口，因此刷新页面后该节点仍会从 navBars 重新出现。（`src/views/pc/category/navBarList.vue#L455-L457`, `src/views/pc/category/navBarList.vue#L618-L648`）
- **边界/异常**：拖拽节点到不同层级或不同父节点下 → allowDrop 返回 false，el-tree 不接受放置，节点顺序不变。（`src/views/pc/category/navBarList.vue#L440-L452`）
- **边界/异常**：GET /admin/infoApp/web/navBars 在 HTTP/网络层 reject（非业务 errno 失败） → getList 的 await 抛错：created 里 this.getList() 既未 await 也无 .catch，形成未捕获 Promise 拒绝；全局 axios 拦截器先弹「后台不能连接，请检查网络或联系协会易系统管理员」再 reject，this.list 保持 []，页面无页内错误提示。（`src/views/pc/category/navBarList.vue#L323-L326`, `src/views/pc/category/navBarList.vue#L335-L341`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：点「提交」并在确认框点确定后，POST /admin/infoApp/web/saveNavBars 在 HTTP/网络层 reject → await 抛错落入 saveNav 的 catch (e) {} 空分支：不弹 res.errmsg、不跳转也不回滚树数据（本就没落库），只有全局 axios 拦截器先弹的「后台不能连接…」提示；业务失败（errno !== 0）仍由 $message.warning(res.errmsg) 提示。（`src/views/pc/category/navBarList.vue#L619-L647`, `src/plugins/axios.js#L177-L196`）

## 八、待核实项与不确定性

- **[other]**（`refId=None`）：addSubCategory 会对每个 isList === 2 的子节点递归再次请求 getParentList，实际请求次数取决于运行时栏目树深度与节点状态。（`src/views/pc/category/navBarList.vue#L368-L393`, `src/views/pc/category/navBarList.vue#L607-L616`）
