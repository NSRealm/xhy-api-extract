# `/activity/winList` — winList

- **`pageId`**：`constant__activity__winList` · **菜单域**：`constant` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activityLive/winList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L228-L236`

## 一、页面概览

「中奖总榜」页（/activity/winList）是「活动现场」全屏布局（ActivityLive）下的常量路由子页，按当前活动展示各奖项及其已中奖名单，并作为抽奖环节的入口看板。该路由挂在 meta.hidden 为 true 的 /activity 父级下、且不在后端 res.path 重算菜单的范围内，因此后台左侧导航不出现；但它需要登录，未登录会被 permission.js 重定向到 /login，登录后可用 URL 直达。首屏先取奖项列表 /admin/activity_prize/list，成功且非空后再按奖项取中奖明细 /admin/prize_user/all_list 拼装「奖项—中奖人」看板；点击操作列按钮会把当前奖项行写入本地存储 xhyStorage 的 prize 键，再跳转抽奖进行页 constant__activity__raffleing（/activity/raffleing）。

## 二、四层权限与入口约束

- **访问入口**：由上游抽奖进行页「查看总榜」按钮（goWinList → $router.push('/activity/winList')）进入，或由已登录管理员在地址栏直接访问 /activity/winList；该路由是常量路由表中 /activity 现场布局（ActivityLive 全屏现场页，非后台侧边栏布局）的子路由，不出现于后台左侧导航。
- **URL 参数**：不读取 $route.query / $route.params（queryParamsRead 与 routeParamsRead 均为空）；活动 ID 与协会 ID 由模块级变量从 @/common 的 getActivityId() / getShId() 取得，随每次请求以 activityId、shId 字段下发

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`False`（路径：`None`） · 静态隐藏：`False`
- 本路由位于 constantRouterMap 的 /activity 现场布局下，父路由 /activity 显式声明 meta.hidden: true；本路由自身 meta 只有 title: 'winList' 与 icon: 'winList'，未声明 hidden、未配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内（src/router/index.js#L182-L190、src/router/index.js#L228-L236）
- 该路由不属于后端菜单可配置范围（controlledByBackendMenuPath=false），permission.js 依据后端 res.path 重算 meta.hidden 的逻辑不会作用于它；因此无论如何后台菜单配置，它都不会出现在后台左侧导航，但这只影响导航展示，不影响路由注册与 URL 直达

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 免登录白名单（白名单为 /printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList，见 src/permission.js#L135）；缺少 shId / adminId / Authorization 任一项时 beforeEach 会 next({path: '/login'}) 重定向登录页
- 登录后 loadChamberRoutes 全量 addRoutes 注册动态路由，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截；本路由未设置 meta.adminPerm，也没有 proRouter 级别的物理裁剪，因此不按后端菜单路径拦截 URL 直达
- 本路由 keepAlive 为 false，且现场布局的 keep-alive 使用 exclude="winList,raffleing,raffle,message"，每次进入都会重新走 created 初始化

### 2.3 页内控件门控（`uiElementGuards`）
- 中奖人列显示 winnerList[scope.row.id] || '暂无'，即中奖总榜接口未覆盖该奖项时回落到「暂无」
- 操作列按钮文案由 getButtonText(row) 三段判断决定：winList[row.id] === 0 时为「开始抽奖」，winList[row.id] < row.prizeCount 时为「继续抽奖」，否则为「重新抽奖」
- 操作列按钮样式由 getButtonClass(row) 同步三段判断：start-btn / continue-btn / restart-btn；:type 固定为 primary（getButtonType 直接返回 'primary'）
- 页面为纯现场看板：除操作列按钮外无筛选、无分页、无表单控件

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：2 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 2 条 xhy-api 后端接口契约（GET /admin/prize_user/all_list、GET /admin/activity_prize/list），均受 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 的 Bearer Token 校验保护；全局 Axios 封装自动注入 shId / branchId 并附加 sign=md5(...) 与 signTimeStamp 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（现场布局 keep-alive exclude 含 winList，每次进入都重新执行 created） → created 中直接调用 this.getPrizeList()：以模块级 shId = getShId() 与 activityId = getActivityId() 作为 query 发起 GET /admin/activity_prize/list，拉取当前活动的奖品/奖项列表。（覆盖 `callId`: constant__activity__winList__c002__list）；结果：res.errno === 0 且 res.data.length 非空时，this.list = res.data 渲染表格，并在同一 then 回调内链式调用 this.getWinList()；errno !== 0 或返回空数组时表格为空且不再发中奖明细请求。 （证据：`src/views/activityLive/winList.vue#L44-L49`, `src/views/activityLive/winList.vue#L63-L65`, `src/views/activityLive/winList.vue#L91-L103`）
2. **[created]** 条件：仅在 /admin/activity_prize/list 返回 errno === 0 且 res.data.length 为真时（由 getPrizeList 的 then 回调链式触发，串行依赖前一次响应） → getWinList() 以同样的 shId / activityId 发起 GET /admin/prize_user/all_list 取当前活动全部中奖记录，再按 prizeId * 1 === i.id * 1 过滤出每个奖项的中奖记录：用 this.$set(this.winList, i.id, arr.length) 记录数量，并把 unescape(itme.username) 以逗号拼接后 this.$set(this.winnerList, i.id, arr) 作为「中奖人」列文本。（覆盖 `callId`: constant__activity__winList__c001__all_list）；结果：奖项行填充中奖人数与中奖人姓名串，操作列按钮文案随之在「开始抽奖 / 继续抽奖 / 重新抽奖」之间切换；errno !== 0 时不做任何赋值，中奖人列回落为「暂无」。 （证据：`src/views/activityLive/winList.vue#L69-L88`, `src/views/activityLive/winList.vue#L20-L24`, `src/views/activityLive/winList.vue#L114-L118`）

## 四、用户核心交互流

### 从奖项行跳转抽奖进行页（开始/继续/重新抽奖）（`flow_btn_group_jump_raffleing`）
- **触发入口**：`{{ getButtonText(scope.row) }}（开始抽奖 / 继续抽奖 / 重新抽奖）` / `@click="btnGroup(scope.row)"`（`src/views/activityLive/winList.vue#L28-L34`）
- **前置条件**：奖项列表非空（/admin/activity_prize/list 返回且有数据）方可渲染出操作按钮；按钮文案与样式由 getButtonText(row) / getButtonClass(row) 依据 winList[row.id] 与 row.prizeCount 计算，三种文案共用同一个 btnGroup 处理函数
  1. 条件：无条件 → btnGroup(row) 先执行 xhyStorage.set('prize', row)，把当前奖项行整体写入本地存储的 prize 键，供抽奖进行页读取奖项上下文。 → 结果：本地存储 prize 键保存当前奖项对象（含 id、prizeLevel、prizeName、prizeCount 等字段）。 （`src/views/activityLive/winList.vue#L106-L107`, `src/views/activityLive/raffleing.vue#L828`）
  2. 条件：无条件（写入存储后同步执行） → 继续执行 this.$router.push({path: '/activity/raffleing'})，不带 query 参数跳转到抽奖进行页。 → 结果：路由切换到 /activity/raffleing；目标页 raffleing 在 created() 中同步执行 this.prize = xhyStorage.get('prize') || {} 还原本次要抽的奖项（源码为 created 内直接读取，并不在 nextTick 之后），若 prize.useNum 为空还会清空其 winList，随后才发起该页自身的中奖名单/签到请求。 （`src/views/activityLive/winList.vue#L108-L110`, `src/views/activityLive/raffleing.vue#L828`, `src/views/activityLive/raffleing.vue#L827-L834`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `constant__activity__winList__c001__all_list` | getWinList | `GET /admin/prize_user/all_list` | `598379ac4ef6bd550c4f0033fcb1da0672fab7bc9e93eda2310f1759cd6bb1d3` | - | `src/views/activityLive/winList.vue#L70-L73` |
| `constant__activity__winList__c002__list` | getPrizeList | `GET /admin/activity_prize/list` | `94774688789bfb6fc63396814280cee8e194fe90e20fd99d15535d68a4047c8b` | - | `src/views/activityLive/winList.vue#L92-L95` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `constant__activity__raffleing`（参数：无，`src/views/activityLive/winList.vue#L108-L110`）

## 七、副作用与异常边界

- **[storage_write]** `xhyStorage:prize`：点击任意奖项行的操作按钮时，btnGroup 把该行奖项对象写入 xhyStorage 的 prize 键，作为跳转抽奖进行页后的奖项上下文（目标页 xhyStorage.get('prize') 读取）。（`src/views/activityLive/winList.vue#L106-L107`, `src/views/activityLive/raffleing.vue#L828`）
- **[route_navigation]** `constant__activity__raffleing`：btnGroup 写存储后 $router.push('/activity/raffleing')，离开中奖总榜进入抽奖进行页。（`src/views/activityLive/winList.vue#L108-L110`）

- **边界/异常**：/admin/activity_prize/list 返回的数据为空数组（res.data.length 为 0）或 errno !== 0 → 不赋值 this.list、也不发起 /admin/prize_user/all_list；表格为空、无奖项行，操作按钮不渲染。（`src/views/activityLive/winList.vue#L95-L102`）
- **边界/异常**：/admin/prize_user/all_list 返回 errno !== 0 → 不写入 winList / winnerList（仅 errno === 0 分支才赋值），中奖人列回落显示「暂无」，按钮文案按 winList[row.id] 为 undefined 计算，条件 undefined === 0 与 undefined < prizeCount 均不成立，最终显示「重新抽奖」。（`src/views/activityLive/winList.vue#L74-L86`, `src/views/activityLive/winList.vue#L20-L24`, `src/views/activityLive/winList.vue#L114-L118`）
- **边界/异常**：同一奖项的中奖记录数已达 prizeCount（winList[row.id] >= row.prizeCount） → 按钮文案变为「重新抽奖」、样式变为 restart-btn；未达上限且大于 0 时为「继续抽奖」，为 0 时为「开始抽奖」，三者仍统一跳转 /activity/raffleing。（`src/views/activityLive/winList.vue#L114-L127`）
- **边界/异常**：抽奖进行页被 keep-alive exclude 排除后再次返回本页 → 因为 exclude 名单包含 winList，组件不复用缓存实例，created 会重新执行，先重新请求奖项列表、再请求中奖明细，页面数据整体刷新。（`src/views/activityLive/index.vue#L9-L11`, `src/views/activityLive/winList.vue#L63-L65`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：中奖明细依赖运行期上下文：activityId 与 shId 由 getActivityId() / getShId() 从现场端本地环境取得，若未注入活动上下文则两个参数为空，接口可能返回空数据而非报错；另外 prize 存储键由抽奖进行页 xhyStorage.get('prize') 消费，其后续抽奖/写库逻辑不属本页切片范围。（`src/views/activityLive/winList.vue#L48-L49`, `src/views/activityLive/winList.vue#L106-L110`, `src/views/activityLive/raffleing.vue#L828`）
