# `/new/productList` — 信息发布 > 产品展示

- **`pageId`**：`new__productList` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/publish/product/productList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L609-L616`

## 一、页面概览

「产品展示」页（/new/productList）位于「信息发布 -> 产品展示」，是协会侧产品展示条目的列表管理页。左侧菜单显隐由 permission.js 依据后端返回的 res.path 重算 meta.hidden 决定；路由准入只校验登录态与 meta.adminPerm（本路由无 adminPerm），不按后端菜单路径拦截 URL 直达。首屏在 created 中按源码顺序同步发起服务窗口列表 /admin/member/service/list、产品分页列表 /admin/product/list 与产品分类树 /admin/supplyTag/tagTree 三个请求（无 await、异步并发完成），随后支持筛选翻页、上线/下线、置顶、删除、上轮播、修改浏览显示，并跳转产品编辑页、产品展示分类页、阅读明细页与会员服务窗口。产品咨询绑定的服务窗口配置由共享组件 comp__components__mapDialog__serviceWindow 承担，页面内另有一套未被模板绑定的同名残留实现（无入口）；10 条后端接口均需 Bearer Token。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「信息发布 -> 产品展示」进入 /new/productList（父路由 path=/new、name=new、redirect=/new/ChamberGuide）；上游入口为首页产品审核图标携带 query.statusFilter 进入本页，也可由已登录管理员直接通过 URL 打开。
- **URL 参数**：statusFilter：created 中读取 this.$route.query.statusFilter 并覆盖状态筛选值，源码注释为「首页入口 产品审核ICON 默认待审核」。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/productList`） · 静态隐藏：`False`
- 静态路由表未声明 hidden（staticHidden: false），也没有 meta.adminPerm，且不在 permission.js 的硬编码隐藏名单内。
- 运行时由 permission.js 第 42–44 行重算 child.meta.hidden：未设置 meta.adminPerm 的菜单不走 adminPerm 分支，而是以 checkPathExistence(role, route[i].path, menuPath(route[i], child)) 判断后端返回的菜单路径是否包含本路径（本页父级 route[i].path 为 '/new'，menuPath 拼出 '/new/productList'，checkPathExistence 内以 group.path === '/new' 精确匹配父级）；后端返回 /new/productList 时左侧显示「信息发布 -> 产品展示」，未返回时隐藏；该计算只影响左侧导航显隐，不影响路由注册。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不属于免登录白名单（whiteList 不含本路径）且 requiresLogin 为真：beforeEach 中 getShId() / getAdminId() / getAuthorization() 任一为空即 next({ path: '/login' })；whiteList 内的路径在鉴权之前直接放行。
- 登录后 loadChamberRoutes 拉取协会详情并 router.addRoutes 全量注册 asyncRouterMap 动态路由；beforeEach 只按登录态与 to.matched 上的 meta.adminPerm 做准入，本路由无 adminPerm，也无 proRouter 物理裁剪，已登录管理员可直接通过 URL 打开。

### 2.3 页内控件门控（`uiElementGuards`）
- 状态列按行数据分支渲染：audit === 0 显示橙色「待审核」（并绑定 @click="goUpdate({id})" 与审核图标），audit === -1 显示「已拒绝」，其余按 online 显示「已上线」或橙色「已下线」。
- 操作列「编辑」「删除」被 v-if="audit !== 0" 的 template 包裹；紧随其后的「下线」按钮为 v-if="online"、「上线」按钮为 v-else，二者不在该 template 内，任意审核状态都会出现。
- 「上轮播」按钮需同时满足外层 v-if="audit !== 0" 与内层 v-if="audit === 1 && online"，即仅「审核通过且已上线」的行显示。
- 置顶按钮文案与形态随行数据切换：{{ onTop ? '已置顶' : '置顶' }}、:type="onTop ? 'success' : 'info'"，请求期间按 :loading="topLoadingId === id" 只对该行显示 loading。
- 页面右侧操作组常驻渲染共享组件 <serviceWindow :type="1">（自带「服务窗口配置」按钮），与「产品展示分类」「添加产品」并列。
- 模板底部另有一个页面级 el-dialog（:visible.sync="serviceVis"，标题「请选择产品绑定的服务窗口」），但唯一把 serviceVis 置为 true 的 clickServiceConfig 方法没有任何模板事件或生命周期入口，因此该弹窗与解除绑定前的页面级 setServiceConfig/jumpToService 均不可达。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：10 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 10 条业务接口分别匹配 xhy-api（9 条）与 xhy-info-service（1 条 /admin/infoApp/homeSlide/add），均需经 Spring Security AuthenticationFilter + TokenAuthenticationManager 校验 Bearer Token；全局 Axios 封装统一注入 shId / branchId，并附加 sign + signTimeStamp 的 MD5 请求签名与 X-CONSOLE-VERSION 请求头。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件（先于组件自身 created 执行） → 局部混入 pageStateMixin 的 created 钩子以 this.$route.fullPath 为 key 读取 Vuex pageCommonState，把与当前 data 同名的缓存字段（page / size / tagType / statusFilter / companyName / productName）回填；首次进入无缓存对象时循环体不执行。；结果：从其他页返回本页时沿用上次的页码、每页条数与筛选条件，避免筛选状态丢失。 （证据：`src/common/pageStateMixin.js#L10-L20`, `src/common/pageStateMixin.js#L22-L28`）
2. **[created]** 条件：无条件 → 组件 created 中声明离开页面时需要写入 Vuex 缓存的字段名 needSetDataKeyMixin = ['page', 'size', 'tagType', 'statusFilter', 'companyName', 'productName']；随后判断 this.$route.query.statusFilter 是否存在，存在则覆盖 this.statusFilter（首页产品审核图标入口的默认状态）。；结果：确定本页需要缓存的筛选/分页字段，并按来源路由的 query 预置状态筛选值。 （证据：`src/views/publish/product/productList.vue#L235-L241`）
3. **[created]** 条件：无条件 → 在 created 中连续同步发起三个首屏请求（按源码顺序、无 await 阻塞、异步并发完成）：先 this.getServeList() 请求服务窗口列表并写入页面级 serveList（该数据只被模板底部不可达的页面级服务窗口弹窗引用，页面可见的「服务窗口配置」弹窗由共享组件 serviceWindow 自行加载）；再 this.getProductList() 取产品分页列表；最后 this.getSupplyTagList() 取 /admin/supplyTag/tagTree（type: 3）并拍平为「全部分类 + 叶子分类」下拉选项。（覆盖 `callId`: new__productList__c006__serveList, new__productList__c003__productListHttp, new__productList__c001__getSupplyTagTree）；结果：表格渲染 list 与 total（顶部「产品数量：{{total || 0}}」）；getProductList 依 tagType（非 0 时作 tagId）、statusFilter（pending→audit=0；rejected→audit=-1；online→audit=1 且 online=1；offline→audit=1 且 online=0）、companyName、productName 组装查询参数；分类下拉按 flattenProductLeafOptions 把含 childTags 的二级项显示为「父/子」，无子级的保留一级标签名。 （证据：`src/views/publish/product/productList.vue#L243-L246`, `src/views/publish/product/productList.vue#L251-L282`, `src/views/publish/product/productList.vue#L304-L337`, `src/views/publish/product/productList.vue#L375-L381`）

## 四、用户核心交互流

### 按状态/分类/关键词筛选并翻页浏览产品列表（`flow_filter_and_paging`）
- **触发入口**：`状态下拉框、叶子分类下拉框、单位名称输入框、产品名称输入框、底部分页器` / `@change="searchTagChange"（状态与叶子分类）、@input="_search"（单位名称/产品名称，debounce 800ms）、@current-change="getProductList" / @size-change="_search"（分页器）`（`src/views/publish/product/productList.vue#L8-L12`, `src/views/publish/product/productList.vue#L16-L20`, `src/views/publish/product/productList.vue#L25-L31`, `src/views/publish/product/productList.vue#L147-L149`）
- **前置条件**：状态下拉选项内联为：全部('')、待审核(pending)、已拒绝(rejected)、已上线(online)、已下线(offline)；叶子分类下拉数据源为 /admin/supplyTag/tagTree 拍平后的 supplyTagList，首项为「全部分类」(id=0)
  1. 条件：仅在状态筛选或叶子分类下拉发生 change 时 → searchTagChange() 先把 this.page 置 1，再调用 getProductList() 重新查询。（`callId`: new__productList__c003__productListHttp） → 结果：按新状态或新分类从第 1 页重新加载列表，total 随筛选结果更新。 （`src/views/publish/product/productList.vue#L289-L292`）
  2. 条件：仅在单位名称或产品名称输入框输入时 → 走 debounce 包装的 _search（800ms），把 this.page 置 1 后调用 getProductList()，将 companyName / productName 作为查询参数提交。（`callId`: new__productList__c003__productListHttp） → 结果：停止输入 800ms 后才发起一次查询，避免逐字符请求；输入框 maxlength=50 且 v-model.trim。 （`src/views/publish/product/productList.vue#L329-L330`, `src/views/publish/product/productList.vue#L340-L343`）
  3. 条件：仅在分页器切换页码或每页条数时 → 页码变化直接调用 getProductList（当前 page 已由 :current-page.sync 更新）；每页条数变化走 _search（置 page=1 后查询）。（`callId`: new__productList__c003__productListHttp） → 结果：按新的 page / size 组合重新拉取列表，pageSizeArrayMixin 提供可选条数。 （`src/views/publish/product/productList.vue#L147-L149`）

### 产品上线 / 下线（`flow_toggle_online`）
- **触发入口**：`「下线」（online 为真时）/「上线」（online 为假时）` / `@click="productOnline(id,0)" / @click="productOnline(id,1)"`（`src/views/publish/product/productList.vue#L137-L138`）
- **前置条件**：按钮不在 v-if="audit !== 0" 的 template 内，待审核行同样可以上下线；publishStatus 由点击时的按钮分支决定：0 表示下线、1 表示上线
  1. 条件：无条件 → await productOnlineHttp({ shId: this.$getShId(), id, publishStatus })。（`callId`: new__productList__c002__productOnlineHttp） → 结果：按 res.errno === 0 用 success / warning 弹出 res.errmsg，随后无条件调用 getProductList() 刷新列表（状态列随之切换「已上线」「已下线」）。 （`src/views/publish/product/productList.vue#L295-L303`）

### 产品置顶 / 取消置顶（`flow_toggle_top`）
- **触发入口**：`「{{ onTop ? '已置顶' : '置顶' }}」` / `@click="productTop(id, onTop ? 0 : 1, productName)"`（`src/views/publish/product/productList.vue#L118-L127`）
- **前置条件**：onTop 为真时按钮呈已置顶样式（:type="onTop ? 'success' : 'info'"），点击提交 onTop=0 取消置顶；否则提交 onTop=1；请求期间按 :loading="topLoadingId === id" 仅锁定被点击行的按钮
  1. 条件：无条件 → 先置 this.topLoadingId = id，再 await productTopHttp({ shId: this.$getShId(), id, onTop })，请求结束在 finally 中清空 topLoadingId。（`callId`: new__productList__c008__productTopHttp） → 结果：errno === 0 时提示「置顶成功」/「取消置顶成功」并 getProductList() 刷新整个列表；否则 warning(res.errmsg)；请求抛异常时 catch 提示「操作失败，请重试」，finally 始终释放 loading。 （`src/views/publish/product/productList.vue#L413-L434`）

### 删除产品（`flow_delete_product`）
- **触发入口**：`「删除」` / `@click="productDel(row)"`（`src/views/publish/product/productList.vue#L131-L136`）
- **前置条件**：仅 audit !== 0 的行渲染「编辑」「删除」（外层 template v-if="audit !== 0"）；二次确认：您确定要删除该产品吗？删除后关联数据会丢失且不可恢复，请谨慎操作！
  1. 条件：仅在 $confirm 确认后 → await productDeleteHttp({ id: row.id })（未显式传 shId，由全局 handleCommonParams 注入）。（`callId`: new__productList__c004__productDeleteHttp） → 结果：按 errno === 0 提示 res.errmsg；成功时先用 delUpdatePage({ oldPage: this.page, data: this.list }) 修正页码（当前页仅剩 1 条且 page > 1 时回退一页），再 getProductList() 刷新。 （`src/views/publish/product/productList.vue#L352-L362`）

### 将已上线的产品添加至首页轮播（`flow_add_to_slide`）
- **触发入口**：`「上轮播」` / `@click.stop="popupDialog_slide(row)"`（`src/views/publish/product/productList.vue#L139-L142`）
- **前置条件**：仅在 audit !== 0 且 audit === 1 && online 成立时渲染该按钮；二次确认文案：您确定要将【{{row.productName}}】添加至轮播吗？添加后请在轮播列表进行下一步操作，请谨慎操作！；前置校验：articleId（即 row.id）为空直接 return；slideImg（即 row.productImage）为空则提示「请上传产品配图！」并 return
  1. 条件：仅在 $confirm 确认后 → $confirm 的 then 中调用 submit_slide(row)，组装 { shId, upline: 1, slideImg: row.productImage, articleId: row.id, slideTitle: row.productName, wxPath: 7, publishStatus: 1, slideType: 0, infoType: 0, parentSn: 1 } 后调用 addHomeSlide(params)。（`callId`: new__productList__c009__addHomeSlide） → 结果：errno === 0 提示「操作成功」，否则 warning(res.errmsg)；本页不刷新列表，后续操作需到轮播列表页面完成。 （`src/views/publish/product/productList.vue#L435-L466`）

### 修改产品「浏览显示」次数（`flow_edit_view_display`）
- **触发入口**：`「浏览显示」列的数字与编辑图标（el-popover, trigger="click"）` / `@hide="saveViewDisplay(scope)"（输入结束后点击外部收起浮层触发保存）`（`src/views/publish/product/productList.vue#L74-L100`）
- **前置条件**：@after-enter 时把 productDisplayCount 初始化为该行的 viewDisplay；输入框 maxlength=8 且 oninput 正则剔除非数字字符
  1. 条件：仅在 row.id 存在且 this.productDisplayCount !== row.viewDisplay 时 → 调用 updateArticleViewDisplay({ id: row.id, viewDisplay: this.productDisplayCount, shId: this.$getShId(), type: 10 })。（`callId`: new__productList__c010__updateArticleViewDisplay） → 结果：errno !== 0 时 warning(res.errmsg)；成功时把 row.viewDisplay 置为新值并用 this.list.splice(index, 1, row) 就地更新行，提示「浏览显示已修改」，最后清空 productDisplayCount。 （`src/views/publish/product/productList.vue#L478-L502`）

### 新增 / 编辑产品（跳转产品编辑页）（`flow_goto_product_edit`）
- **触发入口**：`「添加产品」/「编辑」/「待审核」` / `@click="goUpdate"（右上角无参）与 @click="goUpdate(row)" / @click="goUpdate({id})"（行内）`（`src/views/publish/product/productList.vue#L39`, `src/views/publish/product/productList.vue#L104-L107`, `src/views/publish/product/productList.vue#L134`）
- **前置条件**：「添加产品」常驻右上角操作组；「编辑」仅在 audit !== 0 时显示；「待审核」文字仅在 audit === 0 时显示并可点击
  1. 条件：无条件 → this.$router.push({ path: '/new/productEdit', query: row?.id ? { id: row.id } : {} })。 → 结果：新增场景不带 query 直接进入编辑页；编辑与待审核场景带 id 进入并加载该产品数据。 （`src/views/publish/product/productList.vue#L345-L350`）

### 打开产品展示分类管理页（`flow_goto_product_tags`）
- **触发入口**：`「产品展示分类」` / `@click="goSupplyTagList"`（`src/views/publish/product/productList.vue#L35`）
  1. 条件：无条件 → this.$router.push({ path: '/new/productTags' })。 → 结果：跳转到「产品展示分类」页维护产品分类树，返回后本页首屏通过 pageStateMixin 缓存的筛选条件恢复。 （`src/views/publish/product/productList.vue#L284-L288`）

### 查看产品浏览次数明细（`flow_goto_spec_read`）
- **触发入口**：`「浏览次数」列的眼睛图标` / `@click="handle_view(scope.row)"`（`src/views/publish/product/productList.vue#L66-L72`）
- **前置条件**：浏览次数为空时显示 0（{{ scope.row.viewCount || 0 }}）
  1. 条件：无条件 → this.$router.push({ path: '/new/specRead', query: { id: row.id, title: row.productName, type: 'product' } })。 → 结果：进入阅读/浏览明细页，type 传 'product' 供明细页区分产品类型。 （`src/views/publish/product/productList.vue#L468-L477`）

### 按产品名称查看会员服务窗口咨询记录（`flow_goto_member_serve`）
- **触发入口**：`产品名称链接（{{ productName }}）` / `@click="goToMemberServe(productName)"`（`src/views/publish/product/productList.vue#L56-L62`）
  1. 条件：无条件 → this.$router.push({ path: '/column/memberServe', query: { type: '1', keyword: productName } })。 → 结果：跳转会员服务窗口列表，type=1 定位产品咨询，keyword 用产品名称作搜索词。 （`src/views/publish/product/productList.vue#L403-L411`）

### 配置产品咨询绑定的服务窗口（共享组件内实现）（`flow_service_window_config`）
- **触发入口**：`「服务窗口配置」（由共享组件 serviceWindow 渲染的按钮）` / `serviceWindow 组件模板 @click="clickServiceConfig"（组件自身的同名方法）`（`src/views/publish/product/productList.vue#L37`, `src/components/mapDialog/serviceWindow.vue#L1-L3`）
- **前置条件**：页面右上角操作组常驻挂载 <serviceWindow :type="1">，type=1 对应产品咨询，弹窗标题渲染为「请选择产品绑定的服务窗口」；弹窗内服务窗口下拉数据来自组件内部 getServeList()，选中项绑定到组件内部 serviceId
  1. 条件：无条件 → 组件内 clickServiceConfig() → getServeList()：先 serveList({ shId }) 取服务窗口下拉，成功后串行调用 getServiceId({ shId, type: this.type }) 取当前绑定值并把 serviceVis 置 true 打开弹窗。 → 结果：弹窗回填已绑定的服务窗口；接口 errno !== 0 时 $message.warning(res.errmsg) 且不打开弹窗。 （`src/components/mapDialog/serviceWindow.vue#L4-L32`, `src/components/mapDialog/serviceWindow.vue#L61-L84`）
  2. 条件：点击弹窗「确 定」时（组件 setServiceConfig 没有空值校验，未选择服务窗口同样提交，此时 serviceId 取 this.serviceId || 0） → 组件内 setServiceConfig() 以 { shId, type: this.type, serviceId: this.serviceId || 0 } 调用 updateSubjectService。 → 结果：成功提示「设置成功」并关闭弹窗；失败 warning(res.errmsg) 保留弹窗。弹窗标题旁链接「产品咨询可在服务窗口查看」由组件内 jumpToService 跳转 /column/memberServe?type=1。 （`src/components/mapDialog/serviceWindow.vue#L12-L14`, `src/components/mapDialog/serviceWindow.vue#L28-L31`, `src/components/mapDialog/serviceWindow.vue#L85-L104`）

### 页面内残留的服务窗口配置弹窗实现（模板未绑定、不可达）（`flow_legacy_service_dialog`）
- **触发入口**：`无 UI 入口：页面级 <el-dialog :visible.sync="serviceVis">「请选择产品绑定的服务窗口」` / `模板未绑定：clickServiceConfig 未出现在任何 @click / 生命周期钩子中，serviceVis 无其他置 true 的位置`（`src/views/publish/product/productList.vue#L150-L178`, `src/views/publish/product/productList.vue#L363-L374`）
- **前置条件**：this.serviceVis 仅在页面级 clickServiceConfig 内置为 true，而该方法在本页模板没有绑定事件或钩子，故该弹窗无法打开、其内部按钮全部不可达；保留记录的目的是说明这些 callId 对应的代码位置真实存在但运行时走不到
  1. 条件：仅在页面级 clickServiceConfig 被直接调用时（实际不可达） → 组装 { shId: this.$getShId(), type: 1 } 调用 getServiceIdByType，成功后回填 this.serviceId 并置 this.serviceVis = true。（`callId`: new__productList__c005__getServiceIdByType） → 结果：若能执行，会打开页面级服务窗口弹窗并回填绑定值；errno !== 0 时 warning(res.errmsg)。 （`src/views/publish/product/productList.vue#L363-L373`）
  2. 条件：仅在该页面级弹窗已打开且已选择服务窗口后点击「确 定」时（实际不可达） → setServiceConfig() 先执行 if (!this.serviceId) return this.$message.warning('请选择服务窗口');，再以 { shId: this.$getShId(), type: 1, serviceId: this.serviceId } 调用 updateSubjectService；弹窗「取 消」按钮只执行 serviceVis = false。（`callId`: new__productList__c007__updateSubjectService） → 结果：成功提示「设置成功」并关闭弹窗；失败 warning(res.errmsg)。 （`src/views/publish/product/productList.vue#L175-L176`, `src/views/publish/product/productList.vue#L382-L394`）
  3. 条件：仅在该页面级弹窗已打开且点击标题旁链接「产品咨询可在服务窗口查看」时（实际不可达） → 页面级 jumpToService() 执行 this.$router.push({ path: '/column/memberServe', query: { type: '1' } })。 → 结果：若能执行，会跳转会员服务窗口列表（不带 keyword，与本页产品名称入口的 goToMemberServe 区分）。 （`src/views/publish/product/productList.vue#L159`, `src/views/publish/product/productList.vue#L395-L402`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `new__productList__c001__getSupplyTagTree` | getSupplyTagList | `GET /admin/supplyTag/tagTree` | `6b6451ebbe5a581b2020c91c3a54081466def2fffb2600e842ed24c61dd1adfa` | - | `src/views/publish/product/productList.vue#L252` |
| `new__productList__c002__productOnlineHttp` | 下线 | `POST /admin/product/online` | `a4a9265652eff52f910282bc634e3eb722b2140cdd9e708807e062493dc1b5b0` | - | `src/views/publish/product/productList.vue#L296-L300` |
| `new__productList__c003__productListHttp` | getProductList | `GET /admin/product/list` | `3ea68aec0fe6facd8ef3dd48650363bc8c4abc1affc8adf9246342a43246ba63` | - | `src/views/publish/product/productList.vue#L331` |
| `new__productList__c004__productDeleteHttp` | 删除 | `POST /admin/product/delete` | `92e259850c6e91c6a9d8b27b47b4b364044321689427ac2e447c952cfd3248c7` | - | `src/views/publish/product/productList.vue#L354-L356` |
| `new__productList__c005__getServiceIdByType` | clickServiceConfig | `GET /admin/subjectService/getServiceIdByType` | `47c39eeb5cc2c759c7b1ab2f3ea89ae2bdb98e634602ec65c3a76c5e3ac9004a` | - | `src/views/publish/product/productList.vue#L368` |
| `new__productList__c006__serveList` | getServeList | `GET /admin/member/service/list` | `a5c2af4a4c7ce105a1065ddd802fe9dff8ef9b991a1d7a4aee3bba73e30055a2` | - | `src/views/publish/product/productList.vue#L377` |
| `new__productList__c007__updateSubjectService` | 确 定 | `POST /admin/subjectService/updateSubjectService` | `7a03e7babef36d9f25d8d833ccf770b52b0ac593506376e643fcb7ec675ffe72` | if(!this.serviceId) return this.$message.warning('请选择服务窗口'); | `src/views/publish/product/productList.vue#L389` |
| `new__productList__c008__productTopHttp` | {{ onTop ? '已置顶' : '置顶' }} | `POST /admin/product/onTop` | `7cbd4b6ea89cf6ffacf0a5994a9f7a7376ff8d386f7b0dd00ff8445ab3dd9d73` | - | `src/views/publish/product/productList.vue#L416-L420` |
| `new__productList__c009__addHomeSlide` | submit_slide | `POST /admin/infoApp/homeSlide/add` | `9031d33138f122426fc4504a7078925fa70f6b153e84cb6ae50b2d88b99f7b4e` | if (!params.articleId) return; ; if (!params.slideImg) return this.$message.warning('请上传产品配图！'); | `src/views/publish/product/productList.vue#L459` |
| `new__productList__c010__updateArticleViewDisplay` | saveViewDisplay | `POST /admin/interactive/updateArticleViewDisplay` | `d515d91dff342d753727fb31d5a0d8fcdd9fac1fb82afe1b7fea48158fbacca0` | if (!row.id) { this.productDisplayCount = '' return; } ; if (this.productDisplayCount === row.viewDisplay) { this.productDisplayCount = '' return; } | `src/views/publish/product/productList.vue#L489-L494` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `new__productList__c003__productListHttp` | `data.list` | `list` | 是 | - | `src/views/publish/product/productList.vue#L334` |
| `new__productList__c003__productListHttp` | `data.count` | `count` | 是 | - | `src/views/publish/product/productList.vue#L335` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__mapDialog__serviceWindow`（`src/components/mapDialog/serviceWindow.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `push` → `new__productTags`（参数：无，`src/views/publish/product/productList.vue#L285-L287`）
  - `push` → `new__productEdit`（参数：无，`src/views/publish/product/productList.vue#L346-L349`）
  - `push` → `column__memberServe`（参数：type，`src/views/publish/product/productList.vue#L396-L401`）
  - `push` → `column__memberServe`（参数：type, keyword，`src/views/publish/product/productList.vue#L404-L410`）
  - `push` → `new__specRead`（参数：id, title, type，`src/views/publish/product/productList.vue#L469-L476`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__mapDialog__serviceWindow`：页面右上角常驻挂载 <serviceWindow :type="1">，由组件自身承担产品咨询服务窗口的下拉加载、当前绑定查询与保存（内部含 serveList / getServiceIdByType / updateSubjectService 三处调用）。（`src/views/publish/product/productList.vue#L37`, `src/components/mapDialog/serviceWindow.vue#L61-L96`）
- **[api_mutation]** `POST /admin/product/online、POST /admin/product/onTop、POST /admin/product/delete、POST /admin/infoApp/homeSlide/add、POST /admin/interactive/updateArticleViewDisplay`：行内写操作直接改变后端数据：上下线写 publishStatus、置顶写 onTop、删除按 id 物理删除、上轮播写 wxPath=7 的轮播记录、浏览显示写 type=10 的展示次数。刷新策略并不统一：productOnline 在 success/warning 提示后无条件调用 getProductList()（失败也刷新，L301-L302）；productTop 仅在 errno === 0 时提示成功并刷新整个列表（L422-L425），失败只 warning，异常只提示「操作失败，请重试」；productDel 仅在 errno === 0 时先 delUpdatePage 修正页码再刷新（L358-L361）；上轮播成功只提示「操作成功」、不刷新本页列表；浏览显示成功时不重新请求 getProductList()，而是把 row.viewDisplay 改为新值并用 this.list.splice(index, 1, row) 就地更新行（L496-L498）。（`src/views/publish/product/productList.vue#L295-L303`, `src/views/publish/product/productList.vue#L352-L362`, `src/views/publish/product/productList.vue#L413-L434`, `src/views/publish/product/productList.vue#L443-L466`, `src/views/publish/product/productList.vue#L478-L502`）
- **[route_navigation]** `new__productEdit / new__productTags / new__specRead / column__memberServe`：四类跨页跳转：goUpdate → /new/productEdit（带 query.id 表示编辑）、goSupplyTagList → /new/productTags、handle_view → /new/specRead?id&title&type=product、goToMemberServe → /column/memberServe?type=1&keyword=产品名。（`src/views/publish/product/productList.vue#L284-L288`, `src/views/publish/product/productList.vue#L345-L350`, `src/views/publish/product/productList.vue#L403-L411`, `src/views/publish/product/productList.vue#L468-L477`）
- **[vuex_write]** `Vuex:pageCommonState`：离开本页（pageStateMixin.beforeDestroy）时把 needSetDataKeyMixin 声明的 page / size / tagType / statusFilter / companyName / productName 写入 this.$store.state.pageCommonState[this.$route.fullPath]，供下次进入恢复。（`src/common/pageStateMixin.js#L22-L28`, `src/common/pageStateMixin.js#L35-L39`）

- **边界/异常**：页面级 clickServiceConfig（L363）未被任何模板事件或钩子绑定 → 该方法与其打开的 serviceVis 弹窗（L150-L178）以及弹窗内的 setServiceConfig / jumpToService 均为不可达死代码，无入口；真实的服务窗口配置由共享组件 serviceWindow 内部同名方法完成。（`src/views/publish/product/productList.vue#L150-L178`, `src/views/publish/product/productList.vue#L363-L402`）
- **边界/异常**：/admin/product/list 返回 errno !== 0 → getProductList 直接 $message.warning(res.errmsg) 返回，this.list 与 this.total 保持上一次的值，表格不刷新。（`src/views/publish/product/productList.vue#L331-L336`）
- **边界/异常**：/admin/supplyTag/tagTree 返回 errno !== 0 → getSupplyTagList 提示 res.errmsg（为空时回落「加载分类失败」）并 return，分类下拉保持原值，不会写入「全部分类」占位项。（`src/views/publish/product/productList.vue#L251-L260`）
- **边界/异常**：点击「上轮播」但该产品没有配图（row.productImage 为空） → submit_slide 在发请求前 return this.$message.warning('请上传产品配图！')，不会调用 /admin/infoApp/homeSlide/add；articleId 为空时则静默 return。（`src/views/publish/product/productList.vue#L456-L457`）
- **边界/异常**：/admin/product/onTop 请求抛异常（网络或鉴权失败） → catch 提示「操作失败，请重试」，finally 仍清空 topLoadingId，置顶按钮解除 loading 并可再次点击；列表不刷新。（`src/views/publish/product/productList.vue#L429-L433`）
- **边界/异常**：浏览显示浮层收起时行无 id，或输入值与当前 viewDisplay 相同 → saveViewDisplay 直接清空 productDisplayCount 并 return，不发起 updateArticleViewDisplay 请求。（`src/views/publish/product/productList.vue#L478-L487`）
- **边界/异常**：页面级弹窗中未选择服务窗口就点「确 定」（该弹窗本身无入口，仅记录分支） → setServiceConfig 执行 if (!this.serviceId) return this.$message.warning('请选择服务窗口')，不调用 updateSubjectService。（`src/views/publish/product/productList.vue#L388`）
- **边界/异常**：删除确认框或上轮播确认框中点「取消」 → $confirm 的 reject 未被接管（productDel 用 await、popupDialog_slide 用 .then，二者都没有 catch），不会发起删除/轮播请求，浏览器控制台出现未捕获的 rejection。（`src/views/publish/product/productList.vue#L352-L353`, `src/views/publish/product/productList.vue#L435-L441`）
- **边界/异常**：/admin/product/online 或 /admin/product/delete 请求抛异常（网络/HTTP 错误） → 两个方法都只 await 而不 catch：await 之后的 $message 与 getProductList()（productDel 还含 delUpdatePage 页码修正）均不执行，错误提示由全局 axios 响应拦截器先行弹出。（`src/views/publish/product/productList.vue#L295-L303`, `src/views/publish/product/productList.vue#L352-L362`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：服务窗口配置的完整交互（下拉加载、当前绑定回填、保存后提示）实现在共享组件 comp__components__mapDialog__serviceWindow 内部，其内部调用点未在本页契约 apiCalls 中单列；本页契约的 c005 / c007 指向页面内未被模板绑定的同名残留方法，两者不可互相替代。（`src/views/publish/product/productList.vue#L37`, `src/components/mapDialog/serviceWindow.vue#L61-L96`）
- **[runtime_dependent]**（`refId=None`）：分类下拉的层级归属取决于后端返回的 childTags 结构：flattenProductLeafOptions 对含子级的父项只输出「父/子」二级项、无子级的父项原样输出，因此同一页面在不同协会数据下「叶子分类」下拉的条数与文案不同。（`src/views/publish/product/productList.vue#L251-L282`）
