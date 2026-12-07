# `/project/activityLog` — 项目评审 > 最新动态

- **`pageId`**：`project__activityLog` · **菜单域**：`project` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/project/activityLog.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`, `FE-MIXIN-01`
- **源码证据**：`src/router/index.js#L3506-L3513`

## 一、页面概览

「最新动态」页（/project/activityLog）位于「项目评审 -> 最新动态」，以共享表格组件 xhy-table（comp__components__xhyTable__xhyTable）只读展示某个申报项目的流程节点动态：节点名称、操作人、操作内容、备注、时间，并支持分页。首屏仅在 URL 携带 declarationId 时由 created 调用 getActivityList 请求 /admin/declaration/processLogs；「操作人」列在 scope.row.operateUser && scope.row.operateUserName 同时为真时渲染可点击姓名，点击经 commonMixins 的 drawerOpen({type: 'toUser'}) 打开全局用户名片抽屉 user-drawer（comp__components__xhyDrawer__userDrawer）。「返回」按钮调用 goBack() 执行 this.$router.go(-1) 回到上一页。左侧菜单显隐由后端 res.path 动态重算，路由要求登录态且无 meta.adminPerm 硬权限限制。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「项目评审 -> 最新动态」进入 /project/activityLog；实际上游入口是项目申报记录页（declarationRecord）「分析与动态」抽屉内 ActivityFeed 卡片右上角「更多>>」（goToActivityPage）携带 query.declarationId 跳转（页面本身没有任何申报项目选择器），登录后也可直接输入 URL 访问。
- **URL 参数**：declarationId=申报项目ID：created 中读取 this.$route.query.declarationId，作为 /admin/declaration/processLogs 的 declareId 参数；为空时首屏不发请求

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/project/activityLog`） · 静态隐藏：`False`
- 静态路由表该项未声明 hidden、未配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内（staticHidden: false、hardcodedHiddenOverrides 为空）
- 左侧导航显隐由 permission.js 第 42–44 行 getAddRoute 按后端返回的 res.path 重算 child.meta.hidden：后端菜单下发 /project/activityLog 时左侧菜单显示，未下发时隐藏
- 上述 hidden 只作用于左侧菜单渲染，不改变 loadChamberRoutes 的动态路由注册结果

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 whiteList 名单内且 requiresLogin 为 true：permission.js 第 158 行只对 whiteList 路径直接 next()，本路由不命中，第 160 行在 shId / adminId / Authorization 任一缺失时 next({path: '/login'})，未登录访问会被重定向到登录页
- 登录后 loadChamberRoutes 将 asyncRouterMap 全量 addRoutes 注册，beforeEach 不按 res.path 拦截 URL 直达；本路由无 meta.adminPerm，故第 173–176 行的非超管重定向 /dashboard/home 不会作用到本页

### 2.3 页内控件门控（`uiElementGuards`）
- 「操作人」列仅在 scope.row.operateUser && scope.row.operateUserName 同时为真时渲染 class="user-link" 的可点击 span（@click="handleUserClick(scope.row)"），否则渲染不可点击的纯文本 {{ scope.row.operateUserName || '-' }}
- 页面无搜索框、筛选条件区或批量操作：顶部 bar 左侧为空节点，右侧只有「返回」按钮；xhy-table 通过 #column 插槽注入 6 列，表格内无按钮列
- 分页器 :page-sizes="[10, 20, 50, 100]"、:current-page.sync="page"、:page-size.sync="size"，无分页显隐守卫
- user-drawer 以 ref="userDrawer" 常驻挂载且无 v-if，仅在点击操作人姓名时被打开

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：1 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 1 条 xhy-declare-service 后端接口契约（GET /admin/declaration/processLogs），需经 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 的 Bearer Token 校验；全局 Axios 封装自动注入 shId 公共参数，并附加 MD5 sign/signTimeStamp 与 X-CONSOLE-VERSION 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：仅在 this.declarationId 为真时（created 中 if (this.declarationId) { this.getActivityList(); }） → created 先读取 this.$route.query.declarationId 赋给 this.declarationId，再调用 getActivityList()：置 loading = true，组装 shId = this.$getShId()、declareId = this.declarationId、page（初始 1）、size（初始 20）；仅当 this.keyword 非空时才追加 params.keyword（而 keyword 没有任何 UI 赋值入口），随后 await getProcessLogs(params)。（覆盖 `callId`: project__activityLog__c001__getProcessLogs）；结果：errno === 0 时 activityList = data.list || []、total = data.total || 0，xhy-table 渲染该申报的流程动态并显示分页总数；errno !== 0 时 $message.warning(res.errmsg)，异常走 catch（console.error('获取动态列表失败:', error) + $message.error('获取动态列表失败')），finally 一律把 loading 置回 false。 （证据：`src/views/project/activityLog.vue#L72-L77`, `src/views/project/activityLog.vue#L79-L107`）

## 四、用户核心交互流

### 翻页与切换每页条数（`flow_pagination`）
- **触发入口**：`分页器（total, sizes, prev, pager, next）` / `@current-change="getActivityList" / @size-change="handleSizeChange"`（`src/views/project/activityLog.vue#L32-L41`）
- **前置条件**：已携带 declarationId 打开页面（否则 getActivityList 仍会以空 declareId 请求：getActivityList 方法内无 declarationId 守卫）
  1. 条件：仅在页码变化时 → 分页器 current-change 直接调用 this.getActivityList()：以新的 this.page 与当前 this.size 再次请求 /admin/declaration/processLogs。（`callId`: project__activityLog__c001__getProcessLogs） → 结果：表格渲染目标页码的流程节点记录，total 保持接口返回值。 （`src/views/project/activityLog.vue#L40`, `src/views/project/activityLog.vue#L79-L107`）
  2. 条件：仅在切换每页条数时 → 分页器 size-change 调用 handleSizeChange()：先将 this.page = 1，再调用 this.getActivityList() 重新请求。（`callId`: project__activityLog__c001__getProcessLogs） → 结果：列表从第 1 页按新条数重新加载，避免条数变大后页码越界出现空页。 （`src/views/project/activityLog.vue#L114-L117`）

### 点击操作人姓名打开用户名片抽屉（`flow_open_user_card`）
- **触发入口**：`操作人姓名（{{ scope.row.operateUserName }}）` / `@click="handleUserClick(scope.row)"`（`src/views/project/activityLog.vue#L17-L22`）
- **前置条件**：该行 scope.row.operateUser && scope.row.operateUserName 同时为真（否则渲染不可点击的纯文本）；行内 operateUser 非空（handleUserClick 内 if (row.operateUser) 守卫），且 userId 不属于 isIdEmpty 判定为空的情况（drawerOpen 首行再次守卫）
  1. 条件：仅在 row.operateUser 为真时 → handleUserClick(row) 调用本页 mixin（commonMixins）的 this.drawerOpen({type: 'toUser', idObj: {userId: row.operateUser}})：drawerOpen 先按 type === 'toUser' 与 isIdEmpty(idObj.userId) 做空值守卫，再在 this.$nextTick 中取 this.$refs.userDrawer 并调用其 openDrawer(idObj)。 → 结果：全局用户名片抽屉（user-drawer）打开并加载该操作人的名片信息：openDrawer 先调用 userCardInfo（src/api/member.js#userCardInfo → GET /admin/user/userCard）拉取名片；抽屉内「最新动态」tab 由 v-infinite-scroll 触发 getLates → getLatestUpdate（src/api/member.js#getLatestUpdate → GET /admin/user/getLatestUpdate）。若 userDrawer ref 未挂载则 console.warn('The Drawer component is not yet mounted.') 并静默结束。 （`src/views/project/activityLog.vue#L123-L130`, `src/common/mixins/commonMixins.js#L38-L59`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返回（页面顶部）` / `@click="goBack"`（`src/views/project/activityLog.vue#L6-L8`）
- **前置条件**：无守卫（goBack 为本页自有方法，不经过 mixin）
  1. 条件：无条件 → goBack() 执行 this.$router.go(-1)：依赖浏览器历史回退一步（不做 $closeTagView 也不做路由 push）。 → 结果：返回上一页（通常是跳转来源的项目申报记录页 declarationRecord）；在新标签页直接打开本页且无历史时，回退可能离开控制台而非回到业务页面。 （`src/views/project/activityLog.vue#L132-L134`, `src/views/project/activityLog.vue#L6-L8`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `project__activityLog__c001__getProcessLogs` | getActivityList | `GET /admin/declaration/processLogs` | `1915f7f075363697b3e22d709a629670466d48ea93b42983963f7260993174e3` | - | `src/views/project/activityLog.vue#L93` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `project__activityLog__c001__getProcessLogs` | `data.list` | `list` | 是 | - | `src/views/project/activityLog.vue#L96` |
| `project__activityLog__c001__getProcessLogs` | `data.total` | `total` | 是 | - | `src/views/project/activityLog.vue#L97` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
  - `comp__components__xhyDrawer__userDrawer`（`src/components/xhyDrawer/userDrawer.vue`，确定性：`confirmed`）
- **调用全局抽屉**：`toUser` -> `comp__components__xhyDrawer__userDrawer`
- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/project/activityLog.vue#L133`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyTable__xhyTable（xhy-table）`：列表主体委托共享表格组件 xhy-table：ref="Table"、:data="activityList"、:loading="loading"，6 个列定义全部通过 #column 插槽注入（序号、节点名称、操作人、操作内容、备注、时间），分页则由页面自带的 el-pagination 承担。（`src/views/project/activityLog.vue#L11-L30`）
- **[shared_component_open]** `comp__components__xhyDrawer__userDrawer（user-drawer / drawerType=toUser）`：页面常驻挂载全局用户名片抽屉 user-drawer（ref="userDrawer"，无 v-if），点击操作人姓名时经 commonMixins.drawerOpen({type: 'toUser'}) 触发 openDrawer 打开并加载名片数据。（`src/views/project/activityLog.vue#L43`, `src/common/mixins/commonMixins.js#L38-L59`）
- **[route_navigation]** `router.go(-1)（返回上一页）`：顶部「返回」按钮调用 goBack() 执行 this.$router.go(-1)，直接使用浏览器历史回退，不做标签页关闭。（`src/views/project/activityLog.vue#L132-L134`）

- **边界/异常**：URL 未携带 declarationId → created 中 if (this.declarationId) 不成立，首屏不调用 getActivityList、不请求接口：activityList 保持 []、loading 恒为 false，页面无报错提示，表格仅显示 el-table 默认「暂无数据」空态。（`src/views/project/activityLog.vue#L72-L77`）
- **边界/异常**：handleSearch（debounce 300ms：page = 1 后 getActivityList）在模板中无任何输入框或按钮绑定 → 该方法无入口、不可达（死代码）：this.keyword 永远保持初始空串，因此 getProcessLogs 从不携带 keyword 参数，页面实际不支持按关键词过滤。（`src/views/project/activityLog.vue#L109-L112`, `src/views/project/activityLog.vue#L89-L91`）
- **边界/异常**：某行动态缺少操作人（scope.row.operateUser 或 operateUserName 任一为假） → 渲染不可点击的纯文本 {{ scope.row.operateUserName || '-' }}，无法打开用户名片抽屉。（`src/views/project/activityLog.vue#L17-L24`）
- **边界/异常**：handleUserClick 收到 operateUser 为空/被 isIdEmpty 判空的 userId → 两层守卫各自静默 return（先 if (row.operateUser)，再 drawerOpen 内 isIdEmpty(idObj.userId)），抽屉不打开、无任何提示。（`src/views/project/activityLog.vue#L123-L130`, `src/common/mixins/commonMixins.js#L38-L42`）
- **边界/异常**：/admin/declaration/processLogs 返回 errno !== 0 → 走 else 分支 $message.warning(res.errmsg)，activityList 与 total 保持上一次的值（不置空），表格继续展示旧数据。（`src/views/project/activityLog.vue#L94-L100`）
- **边界/异常**：请求抛异常（网络错误等） → catch 中 console.error('获取动态列表失败:', error) 并 $message.error('获取动态列表失败')，finally 必定把 this.loading 置回 false，避免表格长期处于加载遮罩。（`src/views/project/activityLog.vue#L101-L106`）
- **边界/异常**：goBack() 的 this.$router.go(-1) 在新标签页首屏或外链直接打开时执行 → 浏览器历史中没有可回退的应用内页面，回退可能离开控制台（例如回到空白页或来路站点），而非回到项目申报记录页（declarationRecord）。（`src/views/project/activityLog.vue#L132-L134`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：全局用户名片抽屉 user-drawer（comp__components__xhyDrawer__userDrawer，契约中 apiCallCount=2：src/api/member.js#userCardInfo → GET /admin/user/userCard 与 src/api/member.js#getLatestUpdate → GET /admin/user/getLatestUpdate）的内部加载逻辑与请求参数未在入口切片内展开；本页只负责通过 commonMixins.drawerOpen 把 {type: 'toUser', idObj: {userId}} 交给它。（`src/views/project/activityLog.vue#L43`, `src/views/project/activityLog.vue#L123-L130`, `src/common/mixins/commonMixins.js#L43-L57`）
- **[runtime_dependent]**（`refId=None`）：本页的申报上下文完全依赖 URL query.declarationId 与浏览器历史（goBack 用 go(-1)）：页面内既无申报选择器也无 route 参数兜底，直接打开空白本页或刷新后 await 前的历史状态都会导致空表格或回退行为不确定。（`src/views/project/activityLog.vue#L72-L77`, `src/views/project/activityLog.vue#L132-L134`）
