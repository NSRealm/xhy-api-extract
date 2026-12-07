# `/memberDashboard/memberList` — 会员看板 > 会员列表

- **`pageId`**：`constant__memberDashboard__memberList` · **菜单域**：`constant` · **路由类型**：`page` · **复杂度**：`SIMPLE_CRUD`
- **入口组件**：`src/views/memberDashboard/memberList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L77-L85`

## 一、页面概览

「会员看板/会员列表」（/memberDashboard/memberList）是由会员区域分布地图点击地市/台湾跳转进入的区域会员清单页：属于 constantRouterMap 静态路由并声明 meta.hidden: true，左侧导航不展示，登录后可直接访问。页面靠 watch(code, immediate) 读取 $route.query.code 驱动首屏：code 非空时立即调用 POST /admin/user/memberList（shId、page=1、size=42、memberType=0、memberRegionCode）拉取会员卡片，code 为空时不发包并置空列表；点「返回」push 回 /memberDashboard/home 会员看板首页，分页器仅在 total > pageSize 时出现并按 current-change 重拉同一接口。

## 二、四层权限与入口约束

- **访问入口**：唯一业务入口是会员看板首页的区域分布地图：点击地市或台湾时 RegionMap.goMemberList 执行 $router.push({ path: '/memberDashboard/memberList', query: { code } })；此外可在登录后于地址栏直接访问 /memberDashboard/memberList?code=区域编码。左侧导航不提供入口（父级 /memberDashboard 与子路由都静态声明 hidden）。
- **URL 参数**：code=区域行政区划编码（adcode 字符串，来自 $route.query.code；computed code 返回 this.$route.query.code || ''），缺失或为空串时页内不发列表请求

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`False`（路径：`None`） · 静态隐藏：`True`
- 本路由属于 constantRouterMap（src/router/index.js#L19 声明、src/router/index.js#L276-L283 创建 Router 时静态注册），不参与 permission.js getAddRoute 按后端 res.path 重算子路由 meta.hidden 的逻辑（该逻辑只作用于 asyncRouterMap，src/permission.js#L31-L53）
- 本路由 meta.hidden 恒为 true，父级 /memberDashboard 也声明 meta.hidden: true（src/router/index.js#L58-L86），navbar 的 displayedRoutes 先按 !item.meta.hidden 过滤父级、再按 !child.meta.hidden 过滤子项（src/components/navbar/index.vue#L55-L58），visibleMenuEntries 同样在 parent.meta?.hidden 时跳过整组（src/utils/commonMenu.js#L75-L89），因此左侧导航不展示本页——隐藏来源是路由表静态声明
- 本路由不受后端菜单路径控制（controlledByBackendMenuPath=false、无 meta.adminPerm、不在硬编码隐藏名单内），菜单显隐不随后端菜单接口返回结果变化

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- requiresLogin=true 且 isWhiteList=false：本路由不在 whiteList（['/printf','/certAutoForNode','/member-view-iframe','/audit-user-iframe','/subFormList']，src/permission.js#L135）内，缺少 shId / adminId / Authorization 时 beforeEach 重定向至 /login（src/permission.js#L160-L168）
- 登录后 loadChamberRoutes 把动态路由全量 addRoutes 注册（src/permission.js#L100-L117），beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截（src/permission.js#L170-L178）；本路由无 meta.adminPerm、无 proRouter 裁剪，后端菜单路径只影响左侧菜单显隐，不影响已登录用户直达本页 URL（含带 code 的直达）

### 2.3 页内控件门控（`uiElementGuards`）
- 加载遮罩 dv-loading 仅在 v-if="loading" 成立时渲染（src/views/memberDashboard/memberList.vue#L14）
- 空态「该区域暂无会员」仅在 v-else-if="!list.length" 成立时渲染（src/views/memberDashboard/memberList.vue#L15-L18）
- 会员卡片网格走 v-else：姓名 {{ item.memberName || '-' }}、职务标签 {{ item.jobName || '普通会员' }}、头像首字 {{ (item.memberName || '?').charAt(0) }}（src/views/memberDashboard/memberList.vue#L19-L35）
- 分页器仅在 v-if="total > pageSize" 成立时出现，layout="prev, pager, next"、:page-size="pageSize"（42）（src/views/memberDashboard/memberList.vue#L37-L46）
- 标题区 {{ regionName || '区域会员列表' }} 与「共 N 位会员」中的 N=total 无条件渲染，regionName 由 getRegionName() 依 code 推断（src/views/memberDashboard/memberList.vue#L8-L11、#L117-L126）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：1 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 1 条 xhy-api 后端接口契约 POST /admin/user/memberList（body 为 JSON 字符串），其 authLevelsObserved 为 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager，需携带 Bearer Token 身份校验；请求经全局 Axios 封装附加 MD5 签名（sign / signTimeStamp），但本页把参数先 JSON.stringify 成字符串再传给 http.json，handleCommonParams 对字符串原样返回，不会再补 shId / branchId——shId 由 apiParams 显式写入请求体，branchId 不随该请求发送。

## 三、首屏初始化序列

1. **[watch_immediate]** 条件：无条件（watch code 带 immediate: true，组件创建即执行一次） → handler(val) 判断 computed code（$route.query.code || ''）是否非空：val 为真时把 page 重置为 1 并调用 loadList()；val 为空串（URL 未携带 code 或 code 为空串）时直接 this.list = []、this.total = 0，不发任何请求。；结果：决定首屏是否请求会员列表；带 code 直达则进入下一步发包，无 code 则页面直接呈现空态「该区域暂无会员」。 （证据：`src/views/memberDashboard/memberList.vue#L66-L68`, `src/views/memberDashboard/memberList.vue#L73-L86`）
2. **[watch_immediate]** 条件：仅在 this.code 非空时（loadList 首行 if (!this.code) return 直接短路） → loadList 置 loading = true，组装 params = { ...apiParams（{ shId: this.$getShId() }）, page: this.page, size: this.pageSize（42）, memberType: 0, memberRegionCode: parseInt(this.code, 10) || this.code }，再 await allMemberList(JSON.stringify(params))（POST /admin/user/memberList，content-type application/json，body 为 JSON 字符串）。（覆盖 `callId`: constant__memberDashboard__memberList__c001__allMemberList）；结果：res.errno === 0 时 list = data.list || []、total = data.count || 0、regionName = getRegionName() 并取消 loading；errno !== 0 时 $message.warning(res.errmsg || '加载失败') 后 return（loading 已置 false，保留上一次列表数据）。 （证据：`src/views/memberDashboard/memberList.vue#L91-L116`, `src/views/memberDashboard/memberList.vue#L69-L71`）

## 四、用户核心交互流

### 返回会员看板首页（`flow_back_to_dashboard`）
- **触发入口**：`「返回」` / `@click="goBack"`（`src/views/memberDashboard/memberList.vue#L4-L7`）
- **前置条件**：无条件（头部返回按钮始终渲染）
  1. 条件：无条件 → goBack 执行 this.$router.push('/memberDashboard/home')，用 push（非 replace）回到会员看板首页，保留本页历史记录。 → 结果：回到会员看板首页（区域分布地图与图表重新挂载），浏览器后退可再次回到本列表页。 （`src/views/memberDashboard/memberList.vue#L88-L90`）

### 翻页查看该区域更多会员（`flow_change_page`）
- **触发入口**：`分页器页码 / 上一页 / 下一页` / `@current-change="handlePageChange"`（`src/views/memberDashboard/memberList.vue#L37-L46`）
- **前置条件**：v-if="total > pageSize" 成立（会员数超过 42 条才渲染分页器）；当前 query.code 非空
  1. 条件：无条件 → handlePageChange(p) 先把 this.page 置为 p，再调用 loadList()：以新的 page 重新组装 params（size、memberType、memberRegionCode 与首屏一致）并再次 POST /admin/user/memberList（与首屏同一调用点）。（`callId`: constant__memberDashboard__memberList__c001__allMemberList） → 结果：列表替换为第 p 页数据，头部「共 N 位会员」中的 total 随响应刷新；请求失败按 errno !== 0 弹提示且保留原列表。 （`src/views/memberDashboard/memberList.vue#L127-L130`, `src/views/memberDashboard/memberList.vue#L91-L116`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `constant__memberDashboard__memberList__c001__allMemberList` | loadList | `POST /admin/user/memberList` | `0bc6c104fa6878e17e906903f6dd612fa703297906754e8e70caa04f676cb345` | if (!this.code) return | `src/views/memberDashboard/memberList.vue#L102` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `constant__memberDashboard__memberList__c001__allMemberList` | `data.list` | `list` | 是 | - | `src/views/memberDashboard/memberList.vue#L109` |
| `constant__memberDashboard__memberList__c001__allMemberList` | `data.count` | `count` | 是 | - | `src/views/memberDashboard/memberList.vue#L110` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `constant__memberDashboard__home`（参数：无，`src/views/memberDashboard/memberList.vue#L89`）

## 七、副作用与异常边界

- **[route_navigation]** `constant__memberDashboard__home（/memberDashboard/home）`：「返回」按钮 goBack 用 $router.push 跳回会员看板首页，形成 首页(地图) → 区域会员列表 → 首页 的往返回路。（`src/views/memberDashboard/memberList.vue#L88-L90`）

- **边界/异常**：URL 未携带 query.code（或 code 为空串） → watch code 走 else 分支：list = []、total = 0，不发 /admin/user/memberList 请求，页面直接显示空态「该区域暂无会员」，标题回退为「区域会员列表」。（`src/views/memberDashboard/memberList.vue#L73-L86`, `src/views/memberDashboard/memberList.vue#L8-L18`）
- **边界/异常**：/admin/user/memberList 返回 res.errno !== 0 → 先置 loading = false，再 $message.warning(res.errmsg || '加载失败') 后 return；列表与 total 保持上一次结果，不覆盖为空。（`src/views/memberDashboard/memberList.vue#L103-L107`）
- **边界/异常**：请求过程抛异常（网络错误、反序列化失败等） → catch 内 loading = false 并 $message.warning('加载失败')，页面停留在上一次列表或空态。（`src/views/memberDashboard/memberList.vue#L112-L115`）
- **边界/异常**：code 不是 6 位行政区划编码，或 parseInt(this.code, 10) 得到 NaN → parseInt 结果为 NaN 时 memberRegionCode 回退为原始字符串（NaN || this.code）；getRegionName 对非 6 位 code 统一返回「区域会员」，标题即显示「区域会员」。（`src/views/memberDashboard/memberList.vue#L95-L101`, `src/views/memberDashboard/memberList.vue#L117-L126`）
- **边界/异常**：total 不大于 pageSize（会员数 ≤ 42） → 分页器整块不渲染（v-if="total > pageSize"），页面只展示单页卡片与「共 N 位会员」。（`src/views/memberDashboard/memberList.vue#L37-L46`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：接口请求参数 memberType 固定传 0（不区分个人/单位会员），memberRegionCode 由 code 数值化后传给后端；该区域最终返回哪些会员、total 口径完全取决于后端 /admin/user/memberList 对该参数的过滤实现，前端未做二次过滤或分页兜底。（`src/views/memberDashboard/memberList.vue#L95-L111`, `src/api/member.js#L493-L495`）
- **[other]**（`refId=None`）：标题文案由 getRegionName() 纯前端按 code 位数与后缀推断（6 位且以 '0000' 结尾 → 「省/直辖市会员」、6 位以 '00' 结尾 → 「市/区会员」、其余 6 位 → 「区/县会员」），代码注释已注明「可从 code 解析或调用区域接口，此处简化显示」，因此标题不代表后端返回的真实行政区名称。（`src/views/memberDashboard/memberList.vue#L117-L126`）
