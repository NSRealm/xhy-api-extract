# `/activity/raffle` — raffle

- **`pageId`**：`constant__activity__raffle` · **菜单域**：`constant` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activityLive/raffle.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L201-L209`

## 一、页面概览

「活动抽奖表」页（/activity/raffle，constantRouterMap 下 /activity 的子路由）在 created 串行拉取 /admin/activity_prize/list 奖品列表，仅当 errno === 0 且 data 非空才继续调用 /admin/prize_user/all_list 统计各奖项的中奖人数。表格展示奖项、奖品、抽奖人数/总数、状态与操作，状态与按钮文案由 winnerList[row.id] 与 row.prizeCount 比较实时推导（=== 0 待抽奖/开始抽奖、< prizeCount 进行中/继续抽奖、其余 已抽完/重新抽奖）。点击操作按钮执行 btnGroup：把当前行写入 xhyStorage('prize') 并 $router.push('/activity/raffleing') 进入抽奖进行页（constant__activity__raffleing）。页面无 v-if / :disabled 守卫，菜单因父级 meta.hidden 不展示，两个接口均由 Token 鉴权保护。

## 二、四层权限与入口约束

- **访问入口**：在活动现场布局 /activity 中点击右侧「抽奖」悬浮图标，activityType('raffle') 执行 $router.push({path: '/activity/raffle'}) 进入；也可在已登录状态下直接访问 /activity/raffle。左侧导航不提供入口（父级 /activity 静态 meta.hidden: true）。
- **URL 参数**：无路由 query/params：activityId 与 shId 由 getActivityId() / getShId() 从 localStorage 读取，并在 raffle.vue 模块加载时缓存到模块级变量

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`False`（路径：`None`） · 静态隐藏：`False`
- 本路由自身在 constantRouterMap 中未声明 hidden（src/router/index.js#L201-L209 只有 title / icon）
- 父级 /activity 静态声明 meta.hidden: true（src/router/index.js#L183-L190）：navbar 的 displayedRoutes 先按 !item.meta.hidden 过滤父级（src/components/navbar/index.vue#L55-L58），visibleMenuEntries 也在 parent.meta?.hidden 时跳过整组（src/utils/commonMenu.js#L75-L78），因此 /activity/raffle 与同组子页都不出现在左侧导航
- 本路由不属于后端 res.path 动态菜单计算范围（routerMapKind=constantRouterMap），左侧菜单显隐不随后端菜单接口返回结果变化

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- requiresLogin=true 且 isWhiteList=false：本路由不在 whiteList（['/printf','/certAutoForNode','/member-view-iframe','/audit-user-iframe','/subFormList']，src/permission.js#L135）内；缺少 shId / adminId / Authorization 时 beforeEach 重定向至 /login（src/permission.js#L160-L168）
- 登录后 loadChamberRoutes 把动态路由全量 addRoutes 注册（src/permission.js#L100-L117），beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截（src/permission.js#L170-L178）；本路由无 meta.adminPerm，后端菜单路径只影响左侧菜单显隐、不影响 URL 直达

### 2.3 页内控件门控（`uiElementGuards`）
- 页面没有按钮级 v-if / :disabled 守卫：el-table 直接渲染 list，列头固定为「奖项 / 奖品 / 抽奖人数/总数 / 状态 / 操作」
- 「抽奖人数/总数」列文案为 {{ winnerList[scope.row.id] }}/{{ scope.row.prizeCount }}，中奖人数尚未返回时该插值取到 undefined，Vue 文本插值把它渲染为空串，单元格实际显示为「/{{ prizeCount }}」
- 「状态」列文案与样式由 getStatusText / getStatusClass 依据 winnerList[row.id] 与 row.prizeCount 比较结果决定（待抽奖 / 进行中 / 已抽完）
- 操作按钮文案由 getButtonText 动态返回（开始抽奖 / 继续抽奖 / 重新抽奖），:type="getButtonType(scope.row)" 恒为 primary，class 由 getButtonClass 在 start-btn / continue-btn / restart-btn 间切换

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：2 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接调用 2 条 xhy-api 后端接口 /admin/activity_prize/list 与 /admin/prize_user/all_list（均为 GET，调用处已显式传入 shId / activityId；handleCommonParams 只在参数缺省时才补 shId、在存在分会且未传时补 branchId）。契约 authLevelsObserved 为 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager，需携带 Bearer Token：全局 Axios 请求拦截器附加 Authorization: Bearer <token> 与 X-CONSOLE-VERSION，并按 MD5 生成 sign / signTimeStamp 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 调用 getPrizeList()：以 {shId, activityId} 请求 GET /admin/activity_prize/list 拉取奖品列表。（覆盖 `callId`: constant__activity__raffle__c001__list）；结果：res.errno === 0 且 res.data.length 为真时 this.list = res.data 并串行触发 getWinList()；否则 list 保持 []，表格无数据且不再请求中奖名单（本方法没有 errno !== 0 的提示分支）。 （证据：`src/views/activityLive/raffle.vue#L70-L72`, `src/views/activityLive/raffle.vue#L76-L88`）
2. **[created]** 条件：仅在 /admin/activity_prize/list 返回 res.errno === 0 且 res.data.length 为真时（在 getPrizeList 的 then 内串行调用，无 await） → getWinList() 以 {shId, activityId} 请求 GET /admin/prize_user/all_list 取中奖总表，随后遍历 this.list，对每个奖品行用 it.prizeId * 1 === i.id * 1 过滤出中奖记录数，并通过 this.$set(this.winnerList, i.id, 数量) 写入。（覆盖 `callId`: constant__activity__raffle__c002__all_list）；结果：winnerList 被逐行填充，驱动「抽奖人数/总数」列、状态列与操作按钮文案/样式；res.errno !== 0 时 winnerList 保持空对象并直接返回。 （证据：`src/views/activityLive/raffle.vue#L84-L103`）

## 四、用户核心交互流

### 从奖励行进入抽奖进行页（`flow_enter_raffleing`）
- **触发入口**：`操作列按钮「开始抽奖 / 继续抽奖 / 重新抽奖」（文案由 getButtonText(scope.row) 动态返回）` / `@click="btnGroup(scope.row)"`（`src/views/activityLive/raffle.vue#L38-L46`）
- **前置条件**：奖品列表已加载（list 非空），当前行由表格 slot-scope 提供；按钮文案/样式由 winnerList[row.id] 判定：=== 0 为「开始抽奖」，< prizeCount 为「继续抽奖」，其余为「重新抽奖」
  1. 条件：无条件 → btnGroup(row) 先执行 xhyStorage.set('prize', row) 把当前奖品行写入 localStorage（实际键为 ${shId}_prize，对象序列化为 JSON），再执行 this.$router.push({path: '/activity/raffleing'})。 → 结果：跳转到 constant__activity__raffleing（/activity/raffleing）抽奖动画页，该页从 xhyStorage 的 prize 键读取本次抽奖的奖项与奖品数据。 （`src/views/activityLive/raffle.vue#L105-L111`, `src/utils/xhyStorage.js#L134-L139`, `src/utils/xhyStorage.js#L18-L20`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `constant__activity__raffle__c001__list` | getPrizeList | `GET /admin/activity_prize/list` | `94774688789bfb6fc63396814280cee8e194fe90e20fd99d15535d68a4047c8b` | - | `src/views/activityLive/raffle.vue#L77-L80` |
| `constant__activity__raffle__c002__all_list` | getWinList | `GET /admin/prize_user/all_list` | `598379ac4ef6bd550c4f0033fcb1da0672fab7bc9e93eda2310f1759cd6bb1d3` | - | `src/views/activityLive/raffle.vue#L92-L95` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `constant__activity__raffleing`（参数：无，`src/views/activityLive/raffle.vue#L108-L110`）

## 七、副作用与异常边界

- **[storage_write]** `localStorage:${shId}_prize`：btnGroup 调用 xhyStorage.set('prize', row)：键名加当前 shId 前缀后写入 localStorage，对象经 JSON.stringify 序列化，供 /activity/raffleing 读取本次抽奖的奖项。（`src/views/activityLive/raffle.vue#L107`, `src/utils/xhyStorage.js#L134-L139`）
- **[route_navigation]** `constant__activity__raffleing`：$router.push({path: '/activity/raffleing'}) 跳转抽奖进行页（不携带 query/params，靠 localStorage 的 prize 键传递数据）。（`src/views/activityLive/raffle.vue#L108-L110`）

- **边界/异常**：/admin/activity_prize/list 返回 res.errno !== 0 或 res.data 为空数组 → 不赋值 this.list，也不触发 getWinList()；页面表格为空，且本方法没有 errno !== 0 的 $message 提示分支，失败对用户完全静默。（`src/views/activityLive/raffle.vue#L80-L88`）
- **边界/异常**：/admin/prize_user/all_list 返回 res.errno !== 0，或响应尚未返回而表格已渲染 → winnerList 保持空对象，getStatusText / getButtonText 以 undefined 参与比较：undefined === 0 为 false、undefined < prizeCount 为 false，于是状态显示「已抽完」、按钮显示「重新抽奖」；响应返回后随 Vue 响应式更新纠正。（`src/views/activityLive/raffle.vue#L96-L102`, `src/views/activityLive/raffle.vue#L113-L129`）
- **边界/异常**：某奖品行在 /admin/prize_user/all_list 里没有匹配的中奖记录 → filter 长度为 0，winnerList[该奖品行 id] = 0，状态显示「待抽奖」、按钮显示「开始抽奖」（class 为 start-btn）。（`src/views/activityLive/raffle.vue#L98-L100`, `src/views/activityLive/raffle.vue#L114`, `src/views/activityLive/raffle.vue#L126`）
- **边界/异常**：中奖人数已达到 prizeCount（winnerList[row.id] >= row.prizeCount） → 状态显示「已抽完」（class completed）、按钮显示「重新抽奖」（class restart-btn），仍可点击再次进入 /activity/raffleing。（`src/views/activityLive/raffle.vue#L113-L123`, `src/views/activityLive/raffle.vue#L125-L139`）
- **边界/异常**：重复进入该页（布局 keep-alive 的 exclude 含 raffle） → raffle 不被缓存，每次进入都重新 created 并重新拉取奖品列表与中奖人数，不沿用上一次的 list / winnerList。（`src/views/activityLive/index.vue#L9-L11`, `src/views/activityLive/raffle.vue#L70-L72`）
- **边界/异常**：请求层失败（网络异常 / HTTP 错误码）：getPrizeList 与 getWinList 的 .then 均无 .catch → 全局 axios 响应拦截器先 $message 弹「后台不能连接，请检查网络或联系协会易系统管理员」再 reject（401/556 则改走登录过期提示并跳 /login）；本页 .then 不执行，list / winnerList 保持原值（表格无数据或不刷新状态），返回的 Promise 无人 catch，产生未捕获 rejection。（`src/views/activityLive/raffle.vue#L76-L88`, `src/views/activityLive/raffle.vue#L91-L103`, `src/plugins/axios.js#L177-L196`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：状态列与按钮文案依赖 /admin/prize_user/all_list 的异步结果：list 先赋值触发渲染、winnerList 后到，首次渲染会短暂按 undefined 计算为「已抽完 / 重新抽奖」，实际呈现取决于两个请求的时序，静态无法确定。（`src/views/activityLive/raffle.vue#L81-L102`, `src/views/activityLive/raffle.vue#L113-L129`）
- **[other]**（`refId=None`）：xhyStorage('prize') 写入后的消费逻辑位于 /activity/raffleing 抽奖进行页，不在本页入口切片内；本页只负责把奖品行写入存储并跳转。（`src/views/activityLive/raffle.vue#L105-L111`）
