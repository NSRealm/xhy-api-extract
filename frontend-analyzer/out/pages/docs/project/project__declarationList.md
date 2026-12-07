# `/project/declarationList` — 项目评审 > 项目申报

- **`pageId`**：`project__declarationList` · **菜单域**：`project` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/project/declaration/declarationList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3409-L3416`

## 一、页面概览

「项目申报」页（/project/declarationList）位于「项目评审 -> 项目申报」，是项目申报主题的列表管理页：顶部可切换协会、输入主题关键词、选择上线状态（500ms 防抖搜索），中部为可排序表格并分页，行操作提供「申报记录」「编辑」与「•••」下拉中的「复制 / 上线（下线）/ 删除 / 去申报（内部测试）」。首屏由 created 调用 getList 请求 /admin/declaration/list；上下线与删除共用 /admin/declaration/update，复制请求 /admin/declaration/copy。添加与编辑跳转 project__declarationDetail，「申报记录」及主题/申报数量链接跳转 project__declarationRecord，去申报/内部测试以 window.open 新窗口打开 MMS 移动端入口。左侧菜单显隐由后端 res.path 动态重算，路由要求登录态且无 meta.adminPerm 硬权限限制。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「项目评审 -> 项目申报」进入 /project/declarationList；登录后也可直接通过 URL 访问，本页不读取任何 query/params 参数。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/project/declarationList`） · 静态隐藏：`False`
- 静态路由表该项未声明 hidden、未配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内（staticHidden: false、hardcodedHiddenOverrides 为空）
- 左侧导航显隐由 permission.js 第 42–44 行 getAddRoute 按后端返回的 res.path 重算 child.meta.hidden：后端菜单下发 /project/declarationList 时左侧菜单显示，未下发时隐藏
- 上述 hidden 只作用于左侧菜单渲染，不改变 loadChamberRoutes 中 asyncRouterMap 的全量 addRoutes 注册结果

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 whiteList 名单内且 requiresLogin 为 true：permission.js 第 158 行只对 whiteList 路径直接 next()，本路由不命中；第 160 行在 shId / adminId / Authorization 任一缺失时 next({ path: '/login' })，未登录访问会被重定向到登录页
- 登录后 loadChamberRoutes 把 asyncRouterMap 全量 addRoutes 注册，beforeEach 不按后端菜单路径裁剪 URL 直达；本路由没有 meta.adminPerm，第 173–176 行「非超管重定向 /dashboard/home」不会作用到本页

### 2.3 页内控件门控（`uiElementGuards`）
- 协会筛选 el-select 仅在 v-if="!branchIdMixin && haveBranch" 时渲染（当前登录身份未绑定分会且协会存在分会时才出现），绑定 branchId 与 @change="search"；表格「所属」列同样仅在 v-if="haveBranch && !branchIdMixin" 时渲染，值由 showBranchNameById(row.branchId) 计算
- 上线状态列按行渲染：span v-if="row.publishStatus" 显示「已上线」，否则显示橙色「已下线」
- 行操作「•••」下拉（@command="command => handleRowCommand(command, row)"）中：「复制」仅 v-if="$adminPerm(3)" 为真时渲染；「去申报/内部测试」仅 v-if="websiteUrl" 非空时渲染，文案按 row.publishStatus 切换；「上线/下线」与「删除」恒显示
- 顶部「添加项目申报」按钮与「数量：{{ total }}」无显隐守卫；表格 v-loading="tableLoading"，data 为 list、row-key 为 row => row.id，tableLoading 初值 true，列表请求结束（成功或失败）后在 finally 置 false
- 分页器 :page-sizes="pageSizeArrayMixin"（全局 commonMixins 提供 [10, 20, 50, 100]）、layout="total, sizes, prev, pager, next"，无显隐守卫

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 3 条 xhy-declare-service 后端接口契约（GET /admin/declaration/list、POST /admin/declaration/update、POST /admin/declaration/copy），均需经 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；全局 Axios 自动注入 shId / branchId 公共参数并附加 MD5 sign/signTimeStamp 与 X-CONSOLE-VERSION 请求头。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件 → pageStateMixin 的 created 钩子先于组件自身 created 执行：把 this.$route.fullPath 记为 currentRouteName，并从 Vuex pageCommonState 中按该 key 取出缓存对象，逐个 key 回填到组件上（仅当 this.hasOwnProperty(key) 成立，即字段在 data 中已声明；本页在自身 created 中声明需缓存的字段为 ['page', 'size', 'title', 'branchId', 'publishStatus']）。；结果：再次进入本页时恢复上次离开时的页码、每页条数、关键词与筛选条件；首次进入时 pageCommonState 无该 key，data 默认值保持不变（publishStatus 默认 1，即默认只看已上线）。 （证据：`src/common/pageStateMixin.js#L10-L20`, `src/views/project/declaration/declarationList.vue#L129-L133`）
2. **[created]** 条件：无条件 → 组件 created 先赋值 needSetDataKeyMixin = ['page', 'size', 'title', 'branchId', 'publishStatus']，紧接着同步调用 getList()（未加 await，首屏渲染不等待响应）：getList 先组装 params = { shId: this.$getShId(), page: this.page, size: this.size }，仅在 this.title 非空时追加 params.title，仅在 this.publishStatus !== -1 && this.publishStatus !== null && this.publishStatus !== undefined 时追加 params.publishStatus，仅在 this.branchId !== '' && this.branchId !== null && this.branchId !== undefined 时追加 params.branchId，再置 this.tableLoading = true，然后 await getDeclarationList(params)。（覆盖 `callId`: project__declarationList__c001__getDeclarationList）；结果：res.errno !== 0 时清空 list/total 并 $message.warning(res.errmsg)；成功时 res = res.data || {}，this.list = res.list || []、this.total = Number(res.total) || 0，表格与「数量：{{ total }}」渲染申报主题列表；catch 分支 console.error('获取项目申报列表失败:', e) 并同样清空 list/total；finally 一律把 tableLoading 置回 false。 （证据：`src/views/project/declaration/declarationList.vue#L129-L133`, `src/views/project/declaration/declarationList.vue#L137-L171`）

## 四、用户核心交互流

### 按主题关键词 / 上线状态 / 协会筛选列表（`flow_search`）
- **触发入口**：`主题搜索框（请输入主题进行搜索）/ 上线状态下拉（全部、已上线、已下线）/ 协会下拉（请选择协会(默认全部)）` / `@input="search"（主题输入框）/ @change="search"（上线状态下拉、协会下拉）`（`src/views/project/declaration/declarationList.vue#L6-L22`）
- **前置条件**：协会下拉仅在 v-if="!branchIdMixin && haveBranch" 时渲染；主题输入框与上线状态下拉恒显示；上线状态初值为 1（已上线），选择「全部」（:value="-1"）时 getList 不下发 publishStatus 参数
  1. 条件：无条件（输入/选择后经 debounce(fn, 500) 延迟 500ms 触发，连续输入只执行最后一次） → search() 先把 this.page 重置为 1，再调用 this.getList()——与首屏 created 共用同一个 getList 调用点，按新的 title / publishStatus / branchId 重新组装参数请求 /admin/declaration/list。（`callId`: project__declarationList__c001__getDeclarationList） → 结果：列表回到第 1 页并按新筛选条件刷新；若接口 errno !== 0 则清空列表并提示 res.errmsg，不会保留上一次的筛选结果。 （`src/views/project/declaration/declarationList.vue#L173-L176`, `src/views/project/declaration/declarationList.vue#L137-L152`, `src/common/index.js#L122-L124`）

### 翻页与切换每页条数（`flow_pagination`）
- **触发入口**：`分页器（total, sizes, prev, pager, next）` / `@size-change="search" / @current-change="getList"`（`src/views/project/declaration/declarationList.vue#L92-L95`）
- **前置条件**：:current-page.sync="page"、:page-size.sync="size"、:page-sizes="pageSizeArrayMixin"（全局 commonMixins 的 [10, 20, 50, 100] 均可选）
  1. 条件：仅在切换每页条数时 → size-change 绑定 search：先把 this.page 置 1，再经 500ms 防抖调用 getList() 以新的 this.size 重新请求。（`callId`: project__declarationList__c001__getDeclarationList） → 结果：列表从第 1 页按新条数重新加载，避免条数变化后页码越界出现空页。 （`src/views/project/declaration/declarationList.vue#L94`, `src/views/project/declaration/declarationList.vue#L173-L176`）
  2. 条件：仅在点击页码 / 上一页 / 下一页时 → current-change 直接绑定 getList：:current-page.sync 已把新页码写回 this.page，随即以该页码请求 /admin/declaration/list（不走防抖、不重置 page）。（`callId`: project__declarationList__c001__getDeclarationList） → 结果：表格渲染目标页码的申报主题记录，total 取接口返回值。 （`src/views/project/declaration/declarationList.vue#L94`, `src/views/project/declaration/declarationList.vue#L137-L161`）

### 添加项目申报（`flow_add_declaration`）
- **触发入口**：`添加项目申报` / `@click="add()"`（`src/views/project/declaration/declarationList.vue#L25`）
  1. 条件：无条件 → add() 执行 this.$router.push({ path: '/project/declarationDetail' })，不携带 query.id，按新增模式进入编辑页。 → 结果：跳转「编辑项目申报」页新增一条项目申报主题；本页未启用 keep-alive，返回列表时组件会重新创建并再次调用 getList 拉取最新列表，页码等筛选状态由 pageStateMixin 从 Vuex 恢复，新增数据是否立即可见取决于当前筛选条件与分页位置。 （`src/views/project/declaration/declarationList.vue#L179-L183`）

### 编辑已有项目申报（`flow_edit_declaration`）
- **触发入口**：`编辑（行操作按钮）` / `@click="goDetail(row)"`（`src/views/project/declaration/declarationList.vue#L76`）
  1. 条件：无条件 → goDetail({id}) 从行数据解构出 id，执行 this.$router.push({ path: '/project/declarationDetail', query: { id } })。 → 结果：跳转「编辑项目申报」页，目标页以 query.id 区分编辑模式并加载该申报详情。 （`src/views/project/declaration/declarationList.vue#L186-L191`）

### 查看某个申报主题的申报记录（`flow_open_declaration_records`）
- **触发入口**：`「申报记录」按钮 / 主题列文字链接 / 申报数量列数字链接` / `@click="goRecordList(row)"`（`src/views/project/declaration/declarationList.vue#L47`, `src/views/project/declaration/declarationList.vue#L61`, `src/views/project/declaration/declarationList.vue#L75`）
  1. 条件：无条件 → 三个入口共用 goRecordList({id})：执行 this.$router.push({ path: '/project/declarationRecord', query: { id } })。 → 结果：跳转「项目申报记录」页，按 query.id 展示该申报主题下已提交的申报记录。 （`src/views/project/declaration/declarationList.vue#L194-L199`）

### 上线 / 下线某个项目申报（`flow_toggle_online`）
- **触发入口**：`行操作「•••」下拉 ->「上线」或「下线」（文案随 row.publishStatus 切换）` / `@command="command => handleRowCommand(command, row)" -> handleRowCommand 分发 commandHandlers.online -> changeOnline(row)`（`src/views/project/declaration/declarationList.vue#L78-L86`, `src/views/project/declaration/declarationList.vue#L202-L210`）
- **前置条件**：二次确认：$confirm(`确定要${row.publishStatus ? '下线' : '上线'}【${row.title}】吗？`, '提示', {type: 'warning'})，用户取消则不发送请求
  1. 条件：仅在用户点击确认后 → changeOnline(row) 以 params = { ...row, publishStatus: !row.publishStatus } 取反当前状态，JSON.stringify(params) 后 await getDeclarationUpdate(...) 提交 POST /admin/declaration/update。（`callId`: project__declarationList__c002__getDeclarationUpdate） → 结果：按 res.errno === 0 选择 $message.success 或 $message.warning 输出 res.errmsg；errno === 0 时 await this.getList() 刷新当前页，使状态列与上下线文案同步。 （`src/views/project/declaration/declarationList.vue#L218-L228`）

### 删除某个项目申报（`flow_delete_declaration`）
- **触发入口**：`行操作「•••」下拉 ->「删除」` / `@command="command => handleRowCommand(command, row)" -> handleRowCommand 分发 commandHandlers.delete -> del(row)`（`src/views/project/declaration/declarationList.vue#L78-L86`, `src/views/project/declaration/declarationList.vue#L202-L210`）
- **前置条件**：二次确认：$confirm(`您确定要删除【${row.title}】吗？删除后关联数据会丢失且不可恢复，请谨慎操作！`, '提示', {type: 'warning'})，用户取消则不发送请求
  1. 条件：仅在用户点击确认后 → del(row) 以 params = { ...row, deleted: 1 } 提交整行数据，JSON.stringify 后 await getDeclarationUpdate(...) 请求 POST /admin/declaration/update。（`callId`: project__declarationList__c003__getDeclarationUpdate） → 结果：$message 输出 res.errmsg；errno === 0 时先 this.page = this.delUpdatePage({oldPage: this.page, data: this.list})——当前页只剩 1 条且 page > 1 时回退一页——再 await this.getList() 刷新列表。 （`src/views/project/declaration/declarationList.vue#L231-L246`, `src/common/mixins/commonMixins.js#L67-L73`）

### 复制某个项目申报（`flow_copy_declaration`）
- **触发入口**：`行操作「•••」下拉 ->「复制」（仅 $adminPerm(3) 时可见）` / `@command="command => handleRowCommand(command, row)" -> handleRowCommand 分发 commandHandlers.copy -> copy(row)`（`src/views/project/declaration/declarationList.vue#L81`, `src/views/project/declaration/declarationList.vue#L202-L210`）
- **前置条件**：「复制」下拉项仅在 v-if="$adminPerm(3)" 为真时渲染；row.id 为空时方法首行 if (!row.id) return 直接结束，不弹确认、不显示 loading、不发请求；二次确认 $confirm(`您确定要复制【${row.title}】吗？`, '提示', {type: 'warning'})，取消时进入 catch 并忽略 'cancel' / 'close'
  1. 条件：仅在 row.id 非空且用户点击确认后 → copy(row) 先以 { lock: true, text: '复制中...' } 打开全屏 $loading 遮罩，再以 params = { shId: this.$getShId(), declarationId: row.id } 调用 getDeclarationCopy(params)，提交 POST /admin/declaration/copy。（`callId`: project__declarationList__c004__getDeclarationCopy） → 结果：$message 输出 res.errmsg；errno === 0 时 await this.getList() 刷新列表以出现复制出的新申报主题；finally 中 loading && loading.close() 必定关闭遮罩，异常仅在 e !== 'cancel' && e !== 'close' 时 console.error 记录。 （`src/views/project/declaration/declarationList.vue#L248-L272`）

### 新窗口打开 MMS 移动端申报入口（去申报 / 内部测试）（`flow_go_apply`）
- **触发入口**：`行操作「•••」下拉 ->「去申报」或「内部测试」（v-if="websiteUrl"）` / `@command="command => handleRowCommand(command, row)" -> handleRowCommand 分发 commandHandlers.apply -> goApply(row)`（`src/views/project/declaration/declarationList.vue#L84`, `src/views/project/declaration/declarationList.vue#L202-L210`）
- **前置条件**：该下拉项仅在 Vuex getter websiteUrl（computed 中 mapGetters(['websiteUrl'])）非空时渲染；文案随状态切换：row.publishStatus 为真显示「去申报」，为假显示「内部测试」
  1. 条件：无条件（无二次确认、无守卫） → goApply(row) 拼接 url = `${this.websiteUrl}/mms?goto=project&id=${row.id}&shId=${this.$getShId()}`，随后 window.open(url, '_blank') 在新标签页打开该申报的 MMS 移动端入口。 → 结果：不离开当前控制台页面，新窗口中打开移动端申报页（上线状态为「去申报」，下线状态为「内部测试」）；不发起任何本页接口请求。 （`src/views/project/declaration/declarationList.vue#L212-L215`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `project__declarationList__c001__getDeclarationList` | 初始化/加载 | `GET /admin/declaration/list` | `7dcdab9c17264ee09ca7bb15cb8961b9fd81afa8f9444d70d7da6a5d9b6b6b28` | - | `src/views/project/declaration/declarationList.vue#L152` |
| `project__declarationList__c002__getDeclarationUpdate` | changeOnline | `POST /admin/declaration/update` | `dcf38cdaa0e2cecd18b731246f2564c8ba321ee99a5d993afa17a66e463d5485` | - | `src/views/project/declaration/declarationList.vue#L225` |
| `project__declarationList__c003__getDeclarationUpdate` | del | `POST /admin/declaration/update` | `dcf38cdaa0e2cecd18b731246f2564c8ba321ee99a5d993afa17a66e463d5485` | - | `src/views/project/declaration/declarationList.vue#L239` |
| `project__declarationList__c004__getDeclarationCopy` | copy | `POST /admin/declaration/copy` | `dfaedfaa77a3903248db9712b3c46b86f8ddf1b06c9aeb303b6545be28585803` | if (!row.id) return; | `src/views/project/declaration/declarationList.vue#L263` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `project__declarationList__c001__getDeclarationList` | `data.list` | `list` | 是 | - | `src/views/project/declaration/declarationList.vue#L160` |
| `project__declarationList__c001__getDeclarationList` | `data.total` | `total` | 是 | - | `src/views/project/declaration/declarationList.vue#L161` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `project__declarationDetail`（参数：无，`src/views/project/declaration/declarationList.vue#L180-L182`）
  - `push` → `project__declarationDetail`（参数：id，`src/views/project/declaration/declarationList.vue#L187-L190`）
  - `push` → `project__declarationRecord`（参数：id，`src/views/project/declaration/declarationList.vue#L195-L198`）
  - `window_open` → `url`（参数：无，`src/views/project/declaration/declarationList.vue#L214`）

## 七、副作用与异常边界

- **[api_mutation]** `/admin/declaration/update`：「上线/下线」与「删除」共用同一 POST 更新接口，分别以 publishStatus 取反、deleted: 1 提交整行 JSON；成功后都会复用 getList 刷新列表。（`src/views/project/declaration/declarationList.vue#L221-L227`, `src/views/project/declaration/declarationList.vue#L234-L244`）
- **[api_mutation]** `/admin/declaration/copy`：「复制」以 { shId: this.$getShId(), declarationId: row.id } 调用复制接口，在服务端生成一条新的项目申报，成功后刷新列表。（`src/views/project/declaration/declarationList.vue#L258-L266`）
- **[route_navigation]** `/project/declarationDetail（targetPageId: project__declarationDetail）`：「添加项目申报」（不带 query）与行操作「编辑」（携带 query.id）共用同一目标页 /project/declarationDetail，通过 this.$router.push 跳转。（`src/views/project/declaration/declarationList.vue#L179-L191`）
- **[route_navigation]** `/project/declarationRecord（targetPageId: project__declarationRecord）`：主题文字、申报数量数字与「申报记录」按钮三处入口共用 goRecordList(row)，push 到 /project/declarationRecord 并携带 query.id。（`src/views/project/declaration/declarationList.vue#L47`, `src/views/project/declaration/declarationList.vue#L61`, `src/views/project/declaration/declarationList.vue#L75`, `src/views/project/declaration/declarationList.vue#L194-L199`）
- **[external_link]** `window.open(`${websiteUrl}/mms?goto=project&id=${row.id}&shId=${shId}`, '_blank')`：「去申报/内部测试」在下拉中点击后以 window.open 新标签页打开 MMS 移动端项目申报入口，不离开当前控制台页面。（`src/views/project/declaration/declarationList.vue#L212-L215`）
- **[vuex_write]** `Vuex:PAGE_COMMON_STATE（pageCommonState[$route.fullPath]）`：页面销毁时 pageStateMixin 的 beforeDestroy 按 needSetDataKeyMixin（['page','size','title','branchId','publishStatus']）把这些字段收集成对象，commit('PAGE_COMMON_STATE', [currentRouteName, {...旧值, ...新值}]) 写回 Vuex，供下次进入本页恢复。（`src/common/pageStateMixin.js#L22-L28`, `src/common/pageStateMixin.js#L35-L39`, `src/views/project/declaration/declarationList.vue#L130`）

- **边界/异常**：/admin/declaration/list 返回 res.errno !== 0（源码注释举例：后端取部门报错） → 清空 this.list 与 this.total 后 return this.$message.warning(res.errmsg)，避免切换筛选条件后仍显示上一次的列表；tableLoading 在 finally 中复位。（`src/views/project/declaration/declarationList.vue#L153-L158`, `src/views/project/declaration/declarationList.vue#L167-L170`）
- **边界/异常**：列表请求抛异常（网络错误等 reject） → catch 中 console.error('获取项目申报列表失败:', e) 并同样把 list/total 清空，finally 必定把 tableLoading 置回 false，表格不会长期停留在加载遮罩。（`src/views/project/declaration/declarationList.vue#L162-L170`）
- **边界/异常**：用户在「上线/下线」或「删除」的 $confirm 弹窗点取消 → await this.$confirm(...) 抛出 'cancel'，changeOnline / del 内部没有 try/catch 兜底，Promise 拒绝未被捕获（控制台出现 unhandled rejection），不发送任何请求、不刷新列表；相比之下 copy 在 catch 中显式忽略 'cancel' / 'close'。（`src/views/project/declaration/declarationList.vue#L219`, `src/views/project/declaration/declarationList.vue#L232`, `src/views/project/declaration/declarationList.vue#L267-L268`）
- **边界/异常**：「上线/下线」或「删除」的更新请求在请求层失败（网络异常 / HTTP 错误，getDeclarationUpdate reject） → changeOnline / del 仅 await 而无 try/catch：await 之后的 $message 与刷新 getList 都不会执行，Promise 拒绝未被捕获（控制台出现 unhandled rejection）；全局 axios 错误拦截器对非 401/556 的请求错误会先弹出「后台不能连接，请检查网络或联系协会易系统管理员」再 reject，401/556 则交给 handleSessionExpiration 处理登录过期。（`src/views/project/declaration/declarationList.vue#L218-L228`, `src/views/project/declaration/declarationList.vue#L231-L246`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：行数据缺少 id 时点击「复制」 → copy(row) 首行 if (!row.id) return，既不弹确认框也不显示「复制中...」loading，更不会请求 /admin/declaration/copy。（`src/views/project/declaration/declarationList.vue#L249`）
- **边界/异常**：删除成功后当前页仅剩 1 条且 this.page > 1 → this.page 先被 delUpdatePage({oldPage, data, sum = 1}) 回退一页（data.length <= 1 && oldPage > 1 时返回 oldPage - 1），再调用 getList 刷新，避免停留在空页。（`src/views/project/declaration/declarationList.vue#L242-L245`, `src/common/mixins/commonMixins.js#L67-L73`）
- **边界/异常**：上线状态选择「全部」（publishStatus = -1） → getList 中 if (this.publishStatus !== -1 && this.publishStatus !== null && this.publishStatus !== undefined) 不成立，请求参数不带 publishStatus，由后端返回全部状态的数据；默认值 1 时则始终带上 publishStatus=1。（`src/views/project/declaration/declarationList.vue#L122`, `src/views/project/declaration/declarationList.vue#L144-L146`）
- **边界/异常**：协会下拉被清空（el-select 带 clearable）或选中 :value="0" 的协会项（选项文案为 chamberDisplayName） → 清空后 branchId 为空串，getList 的 if (this.branchId !== '' && ...) 不成立、不下发 branchId；选中 :value=0 的项时 branchId 为数字 0，0 !== '' 成立，会显式下发 branchId=0。（`src/views/project/declaration/declarationList.vue#L6-L9`, `src/views/project/declaration/declarationList.vue#L147-L149`）
- **边界/异常**：Vuex getter websiteUrl 为空 → 下拉中「去申报/内部测试」项因 v-if="websiteUrl" 不成立而整项不渲染，goApply 无入口，避免拼出以 undefined 开头的 MMS 地址。（`src/views/project/declaration/declarationList.vue#L84`, `src/views/project/declaration/declarationList.vue#L111`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：「复制」入口依赖全局方法 $adminPerm(3)（管理员级别判定），「去申报/内部测试」依赖 Vuex getter websiteUrl（协会官网地址）与 $getShId()；这两个全局能力的取值来源（管理员级别、官网配置）不在本页切片内，因此「复制」是否可见、MMS 链接指向哪个域名取决于运行时登录身份与配置。（`src/views/project/declaration/declarationList.vue#L81`, `src/views/project/declaration/declarationList.vue#L84`, `src/views/project/declaration/declarationList.vue#L111`, `src/views/project/declaration/declarationList.vue#L213`）
