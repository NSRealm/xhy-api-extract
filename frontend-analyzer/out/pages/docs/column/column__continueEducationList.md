# `/column/continueEducationList` — 平台版块 > 继续教育

- **`pageId`**：`column__continueEducationList` · **菜单域**：`column` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/column/continueEducation/continueEducationList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2858-L2865`

## 一、页面概览

「继续教育」项目列表页（/column/continueEducationList，菜单「平台版块 -> 继续教育」）是继续教育项目的维护入口，管理项目的新增、编辑、上下线与删除。页面 created 即按 Vuex 中缓存的 page/size 调用 /admin/continueEducation/list 拉取首屏列表，支持项目名称模糊搜索（300ms 防抖）、年度筛选与分页；行内「已上线/已下线」状态文本与「上线/下线」按钮共用 toggleOnline 调用 /admin/continueEducation/online，删除调用 /admin/continueEducation/delete。表格主体委托共享组件 xhy-table 渲染，离开页面时通过 pageStateMixin 把 page/size 写回 Vuex；跨页入口包括课程列表、项目编辑、报名列表与考试结果。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「平台版块 -> 继续教育」进入 /column/continueEducationList（路由 meta.title 为「继续教育」，未声明 hidden），也可由已登录用户直接输入 URL 访问；本页是继续教育模块的列表根节点；项目新增/编辑、报名列表与考试结果页均可从本页按钮或行内按钮跳转。
- **URL 参数**：不读取 $route.query 与 route.params；分页状态 page/size 保存在组件 data，并在离开页面时由 pageStateMixin 以 $route.fullPath 为 key 写入 Vuex pageCommonState（返回时回填）；筛选条件 title/eduYear 仅存于组件 data，不进入缓存

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/column/continueEducationList`） · 静态隐藏：`False`
- 路由在 asyncRouterMap 中未声明 meta.hidden（src/router/index.js 第 2858–2865 行），且无 meta.adminPerm
- permission.js 的 getAddRoute 对无 meta.adminPerm 的子路由执行 child.meta.hidden = !checkPathExistence(role, 父路径, 本路径)（第 42–44 行）：后端返回的 res.path 包含 /column/continueEducationList 时左侧菜单显示，未返回时隐藏，显隐完全由后端菜单数据动态重算
- 无 hardcodedHiddenOverrides 硬编码隐藏名单项，也不在 constantRouterMap 常驻路由内

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 登录是前置条件：whiteList 仅含 /printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList，本路由不在其中；permission.js 第 158–168 行在缺少 shId / adminId / Authorization 时 next({path: '/login'})
- 登录后动态路由全量 addRoutes 注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截直达（permission.js 第 170–178 行）；本路由无 adminPerm，不会按后端菜单路径拦截 URL 直达，菜单路径只影响左侧导航显隐
- 动态路由未注册时先 loadChamberRoutes() 再 next({...to, replace: true}) 重进，失败则 logout + RESET_SESSION_STATE 并跳 /login（permission.js 第 180–202 行）

### 2.3 页内控件门控（`uiElementGuards`）
- 状态筛选下拉（全部 / 已下线 / 已上线）在模板中被注释（第 5–9 行），页面不出现该筛选项；this.publishStatus 恒为初始值 -1，因此 getList 内 if (this.publishStatus !== -1) 分支不会追加 publishStatus 参数
- 状态列点击切换：状态文本 @click="toggleOnline(scope.row)"，行内仅在 statusLoadingMap[scope.row.id] 为真时渲染 el-icon-loading 图标（v-if="statusLoadingMap[scope.row.id]"，第 53 行），颜色按 publishStatus 取 green / orange
- 项目配图列：v-if="scope.row.thumbImg" 渲染可预览的 el-image（缩略图经 cosW(100) 处理），否则显示「-」
- 操作列固定渲染「编辑」「报名列表」「考试」「上线/下线」「删除」五个文本按钮（宽度 260），无 v-perm 或角色条件判断
- 分页每页条数可选值来自全局混入 pageSizeArrayMixin = [10, 20, 50, 100]（commonMixins.js 第 9 行），表格空数据文案为 empty-text="暂无继续教育项目"

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 3 条 xhy-api 后端接口契约（/admin/continueEducation/list、/admin/continueEducation/delete、/admin/continueEducation/online），均需经 Spring Security AuthenticationFilter + TokenAuthenticationManager 校验 Bearer Token；请求由全局 Axios 封装自动注入 shId / branchId 并附加 MD5 签名的 sign 与 signTimeStamp 请求头。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件（pageStateMixin 的 created 先于组件自身 created 执行） → pageStateMixin 的 created 以 this.$route.fullPath 作为 key 读取 Vuex pageCommonState，命中时把已缓存的字段回填到组件 data；随后组件自身 created 把 needSetDataKeyMixin 设为 ["page", "size"]，声明这两个字段在离开页面时需要缓存。；结果：从编辑页返回列表时恢复上次的页码与每页条数；首次进入则保持 data 默认值 page=1、size=10。 （证据：`src/common/pageStateMixin.js#L10-L20`, `src/views/column/continueEducation/continueEducationList.vue#L110-L113`）
2. **[created]** 条件：无条件 → 组件 created 在设置缓存字段后立即调用 getList()：先置 tableLoading = true，组装 params = {shId: this.$getShId(), page, size}，再按 if (this.title) / if (this.eduYear) / if (this.publishStatus !== -1) 三个条件追加 title、eduYear、publishStatus，然后调用 continueEducationList(params)（GET /admin/continueEducation/list）。（覆盖 `callId`: column__continueEducationList__c001__continueEducationList）；结果：成功时以 res.data.list 填充 list、res.data.total 填充 total 并关闭 loading；errno !== 0 时 warning 提示 errmsg 且不覆盖现有列表；请求异常在 catch 中仅关闭 loading。 （证据：`src/views/column/continueEducation/continueEducationList.vue#L125-L146`）

## 四、用户核心交互流

### 按项目名称/年度搜索并翻页（`flow_search_and_page`）
- **触发入口**：`请输入项目名称搜索 / 请选择年度 / 分页` / `@input="iptSearch"（300ms 防抖）、@keyup.enter.native="search"、@change="search()"、@current-change="handlePageChange"、@size-change="search"`（`src/views/column/continueEducation/continueEducationList.vue#L10-L15`, `src/views/column/continueEducation/continueEducationList.vue#L76-L80`）
  1. 条件：仅在项目名称输入框内容变化且 300ms 防抖到期，或输入框内按下回车时 → iptSearch 是 debounce(function(){ this.search() }, 300)，search() 先把 page 重置为 1，再调用 getList()；getList 中 if (this.title) 成立时把 title 追加进查询参数。（`callId`: column__continueEducationList__c001__continueEducationList） → 结果：列表按项目名称模糊匹配结果刷新，分页回到第 1 页。 （`src/views/column/continueEducation/continueEducationList.vue#L116-L123`, `src/views/column/continueEducation/continueEducationList.vue#L133-L146`）
  2. 条件：仅在年度选择器（type="year"、value-format="yyyy"，可清空）选中或清空年度并触发 change 时 → el-date-picker 的 @change="search()" 触发 search，page 重置为 1 后重查；getList 中 if (this.eduYear) 成立时把 eduYear 追加进查询参数，清空时该条件不成立、请求不带 eduYear。（`callId`: column__continueEducationList__c001__continueEducationList） → 结果：列表按所选年度过滤并回到第 1 页；清空年度后恢复全年度列表。 （`src/views/column/continueEducation/continueEducationList.vue#L13-L15`, `src/views/column/continueEducation/continueEducationList.vue#L134`）
  3. 条件：仅在点击分页页码时 → handlePageChange(val)：this.page = val 后调用 getList()，并在 $nextTick 中用 this.$el.querySelector('.el-table') 把表格平滑滚动到可视区顶部（scrollIntoView({behavior: 'smooth', block: 'start'})）。（`callId`: column__continueEducationList__c001__continueEducationList） → 结果：请求新页码数据并刷新表格，同时视口自动滚回表格顶部。 （`src/views/column/continueEducation/continueEducationList.vue#L76-L80`, `src/views/column/continueEducation/continueEducationList.vue#L227-L234`）
  4. 条件：仅在切换每页条数时 → el-pagination 的 @size-change="search" 直接调用 search：page 重置为 1，再按新的 this.size 发起 getList。（`callId`: column__continueEducationList__c001__continueEducationList） → 结果：按新页容量从第一页重新加载列表。 （`src/views/column/continueEducation/continueEducationList.vue#L76-L80`, `src/views/column/continueEducation/continueEducationList.vue#L116-L119`）

### 切换继续教育项目上下线状态（`flow_toggle_online`）
- **触发入口**：`状态列文本「已上线 / 已下线」与行内按钮「上线 / 下线」` / `@click="toggleOnline(scope.row)"`（`src/views/column/continueEducation/continueEducationList.vue#L48-L58`, `src/views/column/continueEducation/continueEducationList.vue#L68`）
- **前置条件**：row.id 存在（方法首行 if (!row.id) return）；该行当前没有进行中的切换请求（if (this.statusLoadingMap[row.id]) return 防重入）；$confirm 二次确认：文案为「您确定要将项目【${row.title}】${row.publishStatus ? '下线' : '上线'}吗？」
  1. 条件：仅在 row.id 存在且 statusLoadingMap[row.id] 为假时 → 先 this.$set(this.statusLoadingMap, row.id, true) 置行级 loading（状态列据此渲染 el-icon-loading），再 await this.$confirm(...) 弹二次确认。 → 结果：确认期间该行状态文本旁出现 loading 图标，重复点击被前置守卫拦下。 （`src/views/column/continueEducation/continueEducationList.vue#L184-L190`, `src/views/column/continueEducation/continueEducationList.vue#L53`）
  2. 条件：仅在确认弹窗点击确定后 → 调用 continueEducationOnline({ id: row.id, publishStatus: !row.publishStatus })（POST /admin/continueEducation/online，提交取反后的状态）；回调中按 res.errmsg 提示「操作成功 / 操作失败」，errno === 0 时调用 getList() 刷新列表，并始终 $set(statusLoadingMap[row.id], false) 复位。（`callId`: column__continueEducationList__c003__continueEducationOnline） → 结果：上下线状态翻转并刷新列表；接口异常或用户取消时同样复位该行 loading，状态保持原样。 （`src/views/column/continueEducation/continueEducationList.vue#L192-L203`）

### 删除继续教育项目（`flow_delete_project`）
- **触发入口**：`删除` / `@click="handleDelete(scope.row)"`（`src/views/column/continueEducation/continueEducationList.vue#L70`）
- **前置条件**：row.id 存在（方法首行 if (!row.id) return）；$confirm 二次确认：文案为「您确定要删除项目【${row.title}】吗？删除后数据不可恢复，请谨慎操作！」
  1. 条件：仅在 row.id 存在时 → await this.$confirm(`您确定要删除项目【${row.title}】吗？删除后数据不可恢复，请谨慎操作！`, '提示', {type: 'warning'})；取消则 Promise 拒绝，后续删除请求不会发出。 → 结果：未确认时仅关闭弹窗，列表数据不变。 （`src/views/column/continueEducation/continueEducationList.vue#L170-L172`）
  2. 条件：仅在确认弹窗点击确定后 → 调用 continueEducationDelete({ id: row.id, shId: this.$getShId() })（POST /admin/continueEducation/delete）；回调按 res.errno 选择 success / warning 提示 res.errmsg（缺省「删除成功 / 删除失败」），errno === 0 时先用 delUpdatePage({oldPage: this.page, data: this.list}) 修正页码（data.length <= 1 && oldPage > 1 时页码减 1），再调用 getList() 重查。（`callId`: column__continueEducationList__c002__continueEducationDelete） → 结果：删除成功后列表与总数刷新，删掉本页最后一条且非第一页时自动回退一页。 （`src/views/column/continueEducation/continueEducationList.vue#L174-L180`, `src/common/mixins/commonMixins.js#L67-L73`）

### 进入课程列表、添加项目与编辑项目（`flow_project_navigation`）
- **触发入口**：`课程列表 / 添加项目 / 行内编辑` / `@click="goTrainingList()"、@click="handleAdd()"、@click="handleEdit(scope.row)"`（`src/views/column/continueEducation/continueEducationList.vue#L18-L19`, `src/views/column/continueEducation/continueEducationList.vue#L62`）
  1. 条件：无条件 → goTrainingList() 执行 this.$router.push({path: '/column/continueEducationTraining'})，不带 query 参数。 → 结果：跳转到继续教育课程（培训）列表页。 （`src/views/column/continueEducation/continueEducationList.vue#L148-L152`）
  2. 条件：无条件 → handleAdd() 执行 this.$router.push({path: '/column/continueEducationEdit'})，不携带 id，目标页按新增项目渲染。 → 结果：进入继续教育项目编辑页的新增态。 （`src/views/column/continueEducation/continueEducationList.vue#L155-L159`）
  3. 条件：无条件（行内「编辑」按钮） → handleEdit(row) 执行 this.$router.push({path: '/column/continueEducationEdit', query: {id: row.id}})，把当前行项目 ID 作为 query.id 传给目标页。 → 结果：进入继续教育项目编辑页的编辑态（加载对应项目详情）。 （`src/views/column/continueEducation/continueEducationList.vue#L162-L167`）

### 打开项目报名列表与考试结果（`flow_sign_and_exam_navigation`）
- **触发入口**：`报名列表 / 考试` / `@click="goSignList(scope.row)"、@click="goExamList(scope.row)"`（`src/views/column/continueEducation/continueEducationList.vue#L64-L66`）
- **前置条件**：row.id 存在（两个方法首行均为 if (!row.id) return）
  1. 条件：仅在 row.id 存在时 → goSignList(row) 执行 this.$router.push({path: '/column/continueEducationSignList', query: {id: row.id, title: row.title || ''}})，把项目 ID 与标题带到报名列表页。 → 结果：进入该项目对应的继续教育报名列表页。 （`src/views/column/continueEducation/continueEducationList.vue#L207-L216`）
  2. 条件：仅在 row.id 存在时 → goExamList(row) 执行 this.$router.push({path: '/training/examResults', query: {eduId: row.id, type: 'educ', title: row.title}})。 → 结果：跳转到考试结果页并带 eduId / type=educ / title 三个 query 参数。 （`src/views/column/continueEducation/continueEducationList.vue#L219-L225`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `column__continueEducationList__c001__continueEducationList` | 初始化/加载 | `GET /admin/continueEducation/list` | `58b36a8c764c080c8b81fab9a8e151db3303e79b45fb4303af73ae75dfde1a23` | - | `src/views/column/continueEducation/continueEducationList.vue#L137` |
| `column__continueEducationList__c002__continueEducationDelete` | 删除 | `POST /admin/continueEducation/delete` | `3c6d6acb3d07144396ae8edf5fe3c40688371653e4a6a5c33be78684e7b53c14` | if (!row.id) return; | `src/views/column/continueEducation/continueEducationList.vue#L174` |
| `column__continueEducationList__c003__continueEducationOnline` | {{ scope.row.publishStatus ? '已上线' : '已下线' }} | `POST /admin/continueEducation/online` | `f3c32232bba9d86db0730f2aa0548a84308fd2bb9d7e9c13ad864c171a2c9c31` | if (!row.id) return; ; if (this.statusLoadingMap[row.id]) return; | `src/views/column/continueEducation/continueEducationList.vue#L192` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `column__continueEducationList__c001__continueEducationList` | `data.list` | `list` | 是 | - | `src/views/column/continueEducation/continueEducationList.vue#L141` |
| `column__continueEducationList__c001__continueEducationList` | `data.total` | `total` | 是 | - | `src/views/column/continueEducation/continueEducationList.vue#L142` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `push` → `column__continueEducationTraining`（参数：无，`src/views/column/continueEducation/continueEducationList.vue#L149-L151`）
  - `push` → `column__continueEducationEdit`（参数：无，`src/views/column/continueEducation/continueEducationList.vue#L156-L158`）
  - `push` → `column__continueEducationEdit`（参数：id，`src/views/column/continueEducation/continueEducationList.vue#L163-L166`）
  - `push` → `column__continueEducationSignList`（参数：id, title，`src/views/column/continueEducation/continueEducationList.vue#L209-L215`）
  - `push` → `training__examResults`（参数：eduId, type, title，`src/views/column/continueEducation/continueEducationList.vue#L221-L224`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyTable__xhyTable`：页面表格主体由共享组件 xhy-table 承载：v-loading="tableLoading"、:data="list"、empty-text="暂无继续教育项目"，列定义通过 #column 插槽传入。（`src/views/column/continueEducation/continueEducationList.vue#L23-L74`）
- **[vuex_write]** `Vuex:pageCommonState`：pageStateMixin 的 beforeDestroy 按 needSetDataKeyMixin（["page", "size"]）收集当前分页状态，调用 setPageStateToVuexMixin 以 $route.fullPath 为 key 提交 PAGE_COMMON_STATE。（`src/common/pageStateMixin.js#L22-L39`, `src/views/column/continueEducation/continueEducationList.vue#L111`）
- **[route_navigation]** `column__continueEducationTraining`：「课程列表」按钮 goTrainingList() 跳转 /column/continueEducationTraining。（`src/views/column/continueEducation/continueEducationList.vue#L18`, `src/views/column/continueEducation/continueEducationList.vue#L148-L152`）
- **[route_navigation]** `column__continueEducationEdit`：「添加项目」handleAdd() 与行内「编辑」handleEdit(row) 均跳转 /column/continueEducationEdit，后者携带 query.id。（`src/views/column/continueEducation/continueEducationList.vue#L19`, `src/views/column/continueEducation/continueEducationList.vue#L62`, `src/views/column/continueEducation/continueEducationList.vue#L155-L167`）
- **[route_navigation]** `column__continueEducationSignList`：行内「报名列表」goSignList(row) 跳转 /column/continueEducationSignList 并携带 query.id 与 query.title。（`src/views/column/continueEducation/continueEducationList.vue#L64`, `src/views/column/continueEducation/continueEducationList.vue#L207-L216`）
- **[route_navigation]** `training__examResults`：行内「考试」goExamList(row) 跳转 /training/examResults，携带 eduId、type=educ 与 title。（`src/views/column/continueEducation/continueEducationList.vue#L66`, `src/views/column/continueEducation/continueEducationList.vue#L219-L225`）
- **[other]** `DOM:.el-table scrollIntoView`：翻页成功后 handlePageChange 在 $nextTick 中对 this.$el.querySelector('.el-table') 执行 scrollIntoView({behavior: 'smooth', block: 'start'})，把视口滚回表格顶部。（`src/views/column/continueEducation/continueEducationList.vue#L230-L233`）

- **边界/异常**：/admin/continueEducation/list 返回 errno !== 0 → getList 立即 return this.$message.warning(res.errmsg)，不覆盖 list 与 total，loading 已在回调首行关闭。（`src/views/column/continueEducation/continueEducationList.vue#L137-L142`）
- **边界/异常**：列表请求抛异常（网络错误等） → catch 分支仅把 tableLoading 复位为 false，列表保留上一次结果，不弹出额外提示（全局响应拦截器负责错误提示）。（`src/views/column/continueEducation/continueEducationList.vue#L143-L145`）
- **边界/异常**：同一行的上下线请求尚未返回时再次点击状态文本或「上线/下线」 → if (this.statusLoadingMap[row.id]) return 直接拦截，不会重复发出 /admin/continueEducation/online。（`src/views/column/continueEducation/continueEducationList.vue#L186`）
- **边界/异常**：上下线确认弹窗被取消或接口异常 → 进入 catch 分支 $set(statusLoadingMap[row.id], false) 复位行级 loading，状态文本保持原值。（`src/views/column/continueEducation/continueEducationList.vue#L198-L203`）
- **边界/异常**：行数据缺少 id（异常数据） → handleDelete、toggleOnline、goSignList、goExamList 首行均为 if (!row.id) return，静默返回、不发包也不跳转。（`src/views/column/continueEducation/continueEducationList.vue#L171`, `src/views/column/continueEducation/continueEducationList.vue#L185`, `src/views/column/continueEducation/continueEducationList.vue#L208`, `src/views/column/continueEducation/continueEducationList.vue#L220`）
- **边界/异常**：删除的是当前页最后一条且当前页大于 1 → delUpdatePage 返回 oldPage - 1，getList 随即请求上一页数据，避免停留在空白页。（`src/views/column/continueEducation/continueEducationList.vue#L177-L178`, `src/common/mixins/commonMixins.js#L67-L73`）
- **边界/异常**：状态筛选下拉在模板中被注释（第 5–9 行） → this.publishStatus 恒为 -1，getList 的 if (this.publishStatus !== -1) 分支不会成立，请求永远不携带 publishStatus；列表无法按上下线状态过滤。（`src/views/column/continueEducation/continueEducationList.vue#L5-L9`, `src/views/column/continueEducation/continueEducationList.vue#L104`, `src/views/column/continueEducation/continueEducationList.vue#L135`）
- **边界/异常**：列表返回空数据 → res.data 缺失时按 {} 兜底，list 置 []、total 置 0，表格展示 empty-text「暂无继续教育项目」。（`src/views/column/continueEducation/continueEducationList.vue#L140-L142`, `src/views/column/continueEducation/continueEducationList.vue#L23`）
- **边界/异常**：删除接口 continueEducationDelete 请求异常（网络错误等） → continueEducationDelete(...).then 链没有 .catch：全局响应拦截器先弹出「后台不能连接，请检查网络或联系协会易系统管理员」，但该链的 rejection 未被页面捕获（浏览器 UnhandledPromiseRejection），页面不再追加提示、不调整页码、不调用 getList；$confirm 取消时 async handleDelete 产生的拒绝由 Vue 交给全局 errorHandler，被 src/watchError.js 的 cancel/close 白名单静默忽略，无用户提示。（`src/views/column/continueEducation/continueEducationList.vue#L170-L180`, `src/plugins/axios.js#L189-L194`, `src/watchError.js#L27-L28`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：共享组件 xhy-table 为纯表格壳组件（0 个自身接口调用），负责表头/列插槽渲染与 v-loading 呈现；其内部对 #column 插槽、空态与表格高度的处理逻辑未展开在本页切片内。（`src/views/column/continueEducation/continueEducationList.vue#L23-L74`）
- **[other]**（`refId=None`）：delUpdatePage 与 pageSizeArrayMixin 来自全局 Vue.mixin(commonMixins)（src/main.js 第 63 行），而非页面局部 mixinsApplied 清单；它们属于跨页通用能力，不在本页 apiCalls 中体现。（`src/common/mixins/commonMixins.js#L9`, `src/common/mixins/commonMixins.js#L67-L73`, `src/main.js#L63`）
