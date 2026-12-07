# `/new/specialFileTag` — 信息发布 > 文件库分类

- **`pageId`**：`new__specialFileTag` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/publish/specialFile/specialFileTag.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L529-L537`

## 一、页面概览

「文件库分类」页（/new/specialFileTag）位于「信息发布 -> 文件库分类」，入口模板只有一行 <Tag :type="5">，页面自身不直接发起任何后端请求（0-API）；左侧菜单显隐由 permission.js 依据后端返回的 res.path 动态重算 meta.hidden 决定，路由准入只校验登录态、不按后端菜单路径阻断 URL 直达。文件库分类的数量统计、添加/编辑/删除、小程序二维码生成、分页与拖拽排序全部委托给共享组件 comp__components__tagComponents__Tag（type=5）。业务入口是「信息发布 -> 文件库」列表页顶部「文件分类」按钮；组件「返回」按钮会先 $closeTagView 关闭页签、再 $router.go(-1) 回退到上一页（从文件库列表进入时即回到该列表）。

## 二、四层权限与入口约束

- **访问入口**：左侧导航「信息发布 -> 文件库分类」进入（后端菜单返回该路径时才在左侧显示）；业务入口为「信息发布 -> 文件库」列表页 specialFileList.vue 顶部「文件分类」按钮触发 goSpecialFileTag() → this.$router.push({ path: '/new/specialFileTag' })；已登录管理员也可直接用 URL 打开。
- **URL 参数**：本页不读取 $route.query / $route.params；分类类型由固定 prop :type="5" 传入（5 = 文件库分类），列表页码与每页条数由 Tag 组件内部 data（page=1、size=10）维护。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/specialFileTag`） · 静态隐藏：`True`
- 静态路由元信息声明了 hidden: true（staticHidden），但没有配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内，因此该静态标记不是最终结论。
- 运行时由 permission.js 第 42–44 行重算 child.meta.hidden：未设置 adminPerm 的菜单按 checkPathExistence(role, '/new', '/new/specialFileTag') 判断后端返回的 res.path 是否包含本路径——后端菜单返回该路径时左侧显示「信息发布 -> 文件库分类」，未返回时隐藏；该计算只影响左侧导航显隐。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不属于免登录白名单（whiteList 不含本路径）且 requiresLogin 为真：getShId() / getAdminId() / getAuthorization() 任一为空即 next({ path: '/login' })，未登录无法进入。
- 登录后 loadChamberRoutes 拉取协会详情并 router.addRoutes 全量注册 asyncRouterMap 动态路由；beforeEach 只按登录态与 to.matched 上的 meta.adminPerm 拦截，不按后端 res.path 阻断 URL 直达（菜单路径只影响第一层显隐）——本路由无 adminPerm，也无 proRouter 物理裁剪，已登录管理员可直接用 URL 打开。

### 2.3 页内控件门控（`uiElementGuards`）
- 页面模板为单行 <Tag :type="5"></Tag>，无 v-if / v-show 条件，也没有页面级按钮；全部操作按钮由共享组件按 type 分支决定。
- 组件顶部按钮按 type 分支渲染：type === 15 时显示「添加分组」（goGroupEdit），否则显示「添加分类」（openAddTopCategory）；本页 type=5 走「添加分类」分支。
- 「返回」按钮由组件 config.returnBack 控制；本页未传 config，取默认值 { returnBack: true }，故该按钮渲染。
- 文件库专属列「小程序二维码」仅在 type === 5 时渲染：该行 specWxCodeUrl 已存在时显示 50×50 缩略图（可点击预览大图），为空时显示「获取二维码」按钮（点击后文案变「获取中...」）。
- 表格「是否显示」开关列仅在 type === 1 || type === 16 时渲染，本页 type=5 不出现；「序号」列与底部分页器仅在 subCategoryEnabled 为 false 时渲染，本页未开启二级分类故均出现。
- 操作列固定渲染「编辑」「删除」；「添加子分类」需 subCategoryEnabled && isParentRow(scope.row)，「查询配置」需 type === 13，本页均不渲染。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[created]** 条件：无条件（入口组件自身未定义任何生命周期钩子；本步骤为渲染出的共享组件 Tag 的 created） → 页面渲染 <Tag :type="5"> 后，Tag 组件在 created 中立即调用 requestList()：因 subCategoryEnabled 默认 false，走 classificationList(params) 分支，参数为 { page: 1, size: 10, type: 5, shId: this.$getShId() }，请求 GET /admin/classification/getList。；结果：渲染「分类数量：{{ total }}」统计（本页 tagMap[5] 为「文件库分类」）、分类表格（列标题「文件库分类」）、「添加分类」「返回」按钮、小程序二维码列与底部分页器；成功时 tableData = res.data.list、total = res.data.total。 （证据：`src/views/publish/specialFile/specialFileTag.vue#L1-L2`, `src/components/tagComponents/Tag.vue#L6-L13`, `src/components/tagComponents/Tag.vue#L27`, `src/components/tagComponents/Tag.vue#L210-L229`, `src/components/tagComponents/Tag.vue#L233-L235`, `src/components/tagComponents/Tag.vue#L372-L397`）
2. **[mounted]** 条件：无条件（共享组件 Tag 的 mounted；showSort 默认 true 且 subCategoryEnabled 默认 false，拖拽列渲染） → Tag 组件 mounted 调用 initializeSortable()，通过 initDraggableUtil({ context: this, listName: 'tableData', apiMethod: moveTagSort, callback: this.requestList }) 绑定表格行拖拽排序。；结果：表格首列出现拖拽手柄 DraggedSvg，拖拽结束后 moveTagSort 提交 POST /admin/classification/move 保存排序，并以 callback 调用 requestList() 重新拉取分类列表。 （证据：`src/components/tagComponents/Tag.vue#L17-L19`, `src/components/tagComponents/Tag.vue#L236-L238`, `src/components/tagComponents/Tag.vue#L258-L265`, `src/components/tagComponents/Tag.vue#L155-L158`）

## 四、用户核心交互流

### 新增文件库分类（`flow_add_category`）
- **触发入口**：`添加分类` / `@click="openAddTopCategory"（组件顶部按钮，type !== 15 时渲染）`（`src/components/tagComponents/Tag.vue#L9-L10`, `src/components/tagComponents/Tag.vue#L352-L355`）
- **前置条件**：type 不为 15（本页 type=5 恒成立），「添加分类」按钮始终渲染，与列表是否为空无关；弹窗标题按 selectObj.id > 0 ? '修改分类' : '添加分类' 渲染，新增场景为「添加分类」
  1. 条件：无条件 → 点击「添加分类」执行 openAddTopCategory()：把 selectObj 重置为 { id: 0, tagName: '', sortOrder: 0, parentId: null } 并置 dialogVisible = true，弹出仅含一个名称输入框的弹窗（el-input maxlength=32、show-word-limit）。 → 结果：弹窗打开且名称为空；此时尚未发起任何请求。 （`src/components/tagComponents/Tag.vue#L95-L116`, `src/components/tagComponents/Tag.vue#L107-L110`, `src/components/tagComponents/Tag.vue#L352-L355`）
  2. 条件：仅在名称为非空且不等于「其他」时 → 点击「确 定」执行 add()：先 `if (!this.selectObj.tagName) return this.$message.warning(...)`、再 `if (this.selectObj.tagName === '其他') return this.$message.warning(...)`；校验通过后组装 { shId, type: 5, id: selectObj.id } 与 tagName，按 selectObj.id 三元选择 apiHelper.updateClassification 或 apiHelper.addClassification（新增走 addClassification，POST /admin/classification/addOne）。 → 结果：新增请求发出；返回 res.errno === 0 时提示成功（$message[res.errno === 0 ? 'success' : 'warning'](res.errmsg)）。 （`src/components/tagComponents/Tag.vue#L113-L114`, `src/components/tagComponents/Tag.vue#L406-L428`）
  3. 条件：仅在接口返回 errno === 0 时 → 关闭弹窗、把 selectObj 重置为初始值，并调用 requestList() 重新拉取 GET /admin/classification/getList 刷新列表与「分类数量」统计。 → 结果：列表出现新建的文件库分类，total 与「分类数量」同步增加。 （`src/components/tagComponents/Tag.vue#L420-L427`, `src/components/tagComponents/Tag.vue#L372-L397`）

### 编辑文件库分类名称（`flow_edit_category`）
- **触发入口**：`编辑` / `@click="update(scope.row)"（操作列按钮）`（`src/components/tagComponents/Tag.vue#L79`）
- **前置条件**：操作列无 v-if 条件，「编辑」按钮逐行渲染；type !== 15（本页 type=5），update() 不会转跳表决分组编辑页
  1. 条件：无条件 → 点击「编辑」执行 update(e)：以 e.tagName 回填 selectObj.tagName，并回填 id、sortOrder、parentId（e.parentId 存在则取值，否则置 null 让下拉显示占位），随后 dialogVisible = true 打开「修改分类」弹窗。 → 结果：弹窗以只读上下文展示当前分类名，用户可改为新名称；未发请求。 （`src/components/tagComponents/Tag.vue#L339-L350`, `src/components/tagComponents/Tag.vue#L95-L110`）
  2. 条件：仅在名称为非空且不等于「其他」时 → 点击「确 定」执行 add()：因 selectObj.id > 0，走 apiHelper.updateClassification 分支，提交 { shId, type: 5, id, tagName } 到 POST /admin/classification/updateOne。 → 结果：更新请求发出；errno === 0 时关弹窗并 requestList() 刷新列表。 （`src/components/tagComponents/Tag.vue#L406-L427`）

### 删除文件库分类（`flow_delete_category`）
- **触发入口**：`删除` / `@click="del(scope.row)"（操作列按钮）`（`src/components/tagComponents/Tag.vue#L81`）
- **前置条件**：弹 $confirm 二次确认，文案为「您确定要删除该文件库分类吗？删除后关联数据会丢失且不可恢复，请谨慎操作！」（模板 `${this.tagMap[this.type]}` 中 type=5 渲染为「文件库分类」）
  1. 条件：无条件 → 点击「删除」执行 del(e)：先弹 $confirm 警告框；用户确认后才在 then 内组装 { shId } 并以 idName（默认 id）为键写入 e.id（即 { shId, id }）；取消则 then 不执行、无请求（$confirm 的 rejection 未被捕获）。 → 结果：确认框阻塞等待用户选择。 （`src/components/tagComponents/Tag.vue#L266-L272`）
  2. 条件：仅在确认框点击确定后 → 调用 apiHelper.deleteClassification({ shId, id }) → POST /admin/classification/deleteOne，用 $message[res.errno === 0 ? 'success' : 'warning'](res.errmsg) 反馈。 → 结果：删除请求发出并提示结果。 （`src/components/tagComponents/Tag.vue#L273-L274`）
  3. 条件：仅在删除成功（errno === 0）时 → 用 delUpdatePage({ oldPage: this.page, data: this.tableData }) 修正页码（本页仅剩 1 条且不在第一页时页码回退），随后 requestList() 重新拉取分类列表。 → 结果：列表与「分类数量」刷新，被删分类从表格中消失。 （`src/components/tagComponents/Tag.vue#L275-L278`, `src/common/mixins/commonMixins.js#L60-L73`）

### 生成文件库分类小程序二维码（`flow_get_wx_code`）
- **触发入口**：`获取二维码` / `@click="getSpecWxCode(scope.row)"`（`src/components/tagComponents/Tag.vue#L69-L71`）
- **前置条件**：仅在 type === 5 的「小程序二维码」列渲染；仅在该行 specWxCodeUrl 为空时显示按钮；已有二维码时显示图片预览，不再显示按钮
  1. 条件：仅在 item.specWxCodeLoading 不为真时（重复点击在方法首行直接 return） → 点击「获取二维码」执行 getSpecWxCode(item)：置 item.specWxCodeLoading = true，构造 path='package-home/pages/specList/specList'、scene=`tagId-${item.id || ''}`，调用 getWxCode({ shId, path, scene }) → GET /admin/sms/getWxCode。 → 结果：按钮文案变为「获取中...」并禁用（:loading），等待接口返回。 （`src/components/tagComponents/Tag.vue#L69-L71`, `src/components/tagComponents/Tag.vue#L307-L318`）
  2. 条件：仅在接口返回 errno === 0 时 → this.$set(item, 'specWxCodeUrl', res?.data || '') 写回二维码地址；errno !== 0 时 $message.warning(res.errmsg) 提前返回；catch 分支打印错误并 $message.error('获取小程序码失败')；finally 把 specWxCodeLoading 复位为 false。 → 结果：成功时该行切换为 50×50 二维码图片（el-image + preview-src-list 可点击预览），失败时保留按钮并提示。 （`src/components/tagComponents/Tag.vue#L319-L326`, `src/components/tagComponents/Tag.vue#L61-L74`）

### 翻页与切换每页条数（`flow_pagination`）
- **触发入口**：`底部分页器（页码 / 每页条数）` / `@current-change="handleCurrentChange" @size-change="handleSizeChange"`（`src/components/tagComponents/Tag.vue#L88-L91`）
- **前置条件**：仅在 subCategoryEnabled 为 false 时分页器渲染（本页未开启二级分类）
  1. 条件：仅在点击分页器页码时 → :current-page.sync 先把 page 更新为目标页，再触发 handleCurrentChange() → requestList()，以新的 page 与当前 size 请求 GET /admin/classification/getList。 → 结果：表格切换为目标页的分类数据，序号列按 scope.$index + 1 + (page - 1) * size 重算。 （`src/components/tagComponents/Tag.vue#L20-L24`, `src/components/tagComponents/Tag.vue#L88-L91`, `src/components/tagComponents/Tag.vue#L365-L371`）
  2. 条件：仅在切换每页条数时 → handleSizeChange(val) 把 this.size 更新为 val 后调用 requestList() 重新请求（分页器 :page-size 以常量 10 传入，非 .sync）。 → 结果：按新的 size 重新拉取当前页分类数据。 （`src/components/tagComponents/Tag.vue#L88-L91`, `src/components/tagComponents/Tag.vue#L365-L368`）

### 返回文件库列表（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack"（config.returnBack 为 true 时渲染，本页取默认值 true）`（`src/components/tagComponents/Tag.vue#L11`）
- **前置条件**：config 未由本页传入，默认 { returnBack: true }，按钮始终渲染
  1. 条件：无条件 → 点击「返回」执行 returnBack()：先 this.$closeTagView() 关闭当前多页签（commit SET_NEED_REFRESH 并 dispatch delVisitedViews），再 this.$router.go(-1) 回退到上一页。 → 结果：页签被移除并回退到来源页（通常为「信息发布 -> 文件库」列表页）。 （`src/components/tagComponents/Tag.vue#L11`, `src/components/tagComponents/Tag.vue#L398-L401`, `src/common/index.js#L249-L260`）


## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__tagComponents__Tag`（`src/components/tagComponents/Tag.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__tagComponents__Tag`：本页唯一内容为共享组件 Tag（src/components/tagComponents/Tag.vue），由其渲染「分类数量」统计、文件库分类名列、小程序二维码列、操作列「编辑」「删除」、顶部「添加分类」「返回」、底部分页器与拖拽排序手柄；新增/编辑共用一个 el-dialog，标题按 selectObj.id > 0 显示「修改分类」或「添加分类」。（`src/views/publish/specialFile/specialFileTag.vue#L1-L2`, `src/components/tagComponents/Tag.vue#L93-L117`）
- **[api_mutation]** `GET /admin/classification/getList、POST /admin/classification/addOne、POST /admin/classification/updateOne、POST /admin/classification/deleteOne、POST /admin/classification/move、GET /admin/sms/getWxCode`：文件库分类的列表查询、增删改、拖拽排序与小程序二维码生成全部由共享组件 Tag 内部发起（本页契约 apiCalls 为空，页面包装层不发包）：列表走 classificationList、新增走 addClassification、编辑走 updateClassification、删除走 deleteClassification、排序走 moveTagSort、二维码走 getWxCode。（`src/components/tagComponents/Tag.vue#L372-L397`, `src/components/tagComponents/Tag.vue#L406-L428`, `src/components/tagComponents/Tag.vue#L266-L280`, `src/components/tagComponents/Tag.vue#L258-L265`, `src/components/tagComponents/Tag.vue#L307-L327`, `src/api/tag.js#L5-L28`, `src/api/sms.js#L232-L235`）
- **[route_navigation]** `this.$router.go(-1)（回退上一页）`：组件「返回」按钮触发 returnBack()：先 $closeTagView() 关闭当前页签，再 this.$router.go(-1) 回退到来源页（文件库列表）。（`src/components/tagComponents/Tag.vue#L11`, `src/components/tagComponents/Tag.vue#L398-L401`）
- **[vuex_write]** `Vuex:tagsView（SET_NEED_REFRESH / delVisitedViews）`：$closeTagView() 内部实现 closeTagView：commit('SET_NEED_REFRESH', true) 并 dispatch('delVisitedViews', 当前路由)，把本页从多页签访问记录中移除。（`src/common/index.js#L249-L260`）

- **边界/异常**：分类名称为空或等于「其他」时点击弹窗「确 定」 → add() 直接 $message.warning 并 return（本页文案为「文件库分类名不能为空！」「文件库分类名不能为 其他 ！」），不发起 addClassification / updateClassification 请求。（`src/components/tagComponents/Tag.vue#L406-L408`）
- **边界/异常**：点击「是否显示」开关（type === 1 || type === 16 才渲染该列） → 本页 type=5，该列与非空依赖的 changeTagIsShowStatus 交互在本页不可达（methods 内实现存在，但模板列缺失，无入口）。（`src/components/tagComponents/Tag.vue#L28-L37`, `src/components/tagComponents/Tag.vue#L432-L442`）
- **边界/异常**：二级分类能力（「添加子分类」按钮与 classificationTree 树形接口） → 本页未传 subCategoryEnabled（默认 false），requestList 恒走 classificationList 分页分支、「添加子分类」按钮与树形列均不可达，分页器显示。（`src/components/tagComponents/Tag.vue#L167-L172`, `src/components/tagComponents/Tag.vue#L78`, `src/components/tagComponents/Tag.vue#L374-L381`）
- **边界/异常**：后端 /admin/classification/getList 返回 errno !== 0 → requestList() 直接 $message.warning(res.errmsg) 返回，tableData 保持上一次结果、total 不变，「分类数量」仍显示旧值。（`src/components/tagComponents/Tag.vue#L392-L396`）
- **边界/异常**：组件选项声明 name: "trainingTag"，与路由 name "specialFileTag" 不一致（沿用旧命名） → 本路由 keepAlive 为 false，常规访问与切换不受影响；若后续按路由 name 做 keep-alive 缓存，将无法命中该组件。（`src/views/publish/specialFile/specialFileTag.vue#L7-L9`, `src/router/index.js#L529-L537`）
- **边界/异常**：点击「获取二维码」时 getWxCode 返回 errno !== 0 或请求抛异常 → errno !== 0 走 $message.warning(res.errmsg) 且不写回 specWxCodeUrl；异常分支 console.error 后 $message.error('获取小程序码失败')；两种情况 finally 都会把 specWxCodeLoading 复位，按钮恢复为「获取二维码」。（`src/components/tagComponents/Tag.vue#L319-L326`）
- **边界/异常**：分类接口网络异常或 HTTP 非 2xx（requestList / add / del 的请求失败） → 这三处的 .then 均未挂 .catch：请求失败时页面自身不提示、tableData / total 保持原值，并在控制台留下未捕获的 Promise rejection；可见的错误提示来自全局 Axios 响应拦截器（非 401/556 弹「后台不能连接，请检查网络或联系协会易系统管理员」，401/556 触发 handleSessionExpiration 清理会话并跳 /login）。getSpecWxCode 例外，其 try/catch 会提示「获取小程序码失败」。（`src/components/tagComponents/Tag.vue#L372-L397`, `src/components/tagComponents/Tag.vue#L406-L428`, `src/components/tagComponents/Tag.vue#L266-L280`, `src/components/tagComponents/Tag.vue#L307-L327`, `src/plugins/axios.js#L172-L197`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：本页行为 100% 委托给共享组件 Tag（src/components/tagComponents/Tag.vue）：文件库分类的列表加载、新增/编辑/删除、拖拽排序、分页、小程序二维码生成均在其内部实现（classificationList / addClassification / updateClassification / deleteClassification / moveTagSort / getWxCode），未展开在本页入口切片内，页面契约 apiCalls 也为 0 条。（`src/views/publish/specialFile/specialFileTag.vue#L1-L13`, `src/components/tagComponents/Tag.vue#L233-L265`, `src/components/tagComponents/Tag.vue#L372-L428`）
- **[other]**（`refId=None`）：页面契约 matchedBackendRouteCount 为 0，未对共享组件发起的 /admin/classification/*、/admin/sms/getWxCode 建立后端鉴权契约映射，因此本说明的 backendAuthSummary 置 null；这些请求实际经由全局 Axios 注入 shId 与 MD5 签名头发出。（`src/components/tagComponents/Tag.vue#L372-L397`, `src/components/tagComponents/Tag.vue#L307-L318`）
