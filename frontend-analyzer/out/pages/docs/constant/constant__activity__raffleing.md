# `/activity/raffleing` — raffleing

- **`pageId`**：`constant__activity__raffleing` · **菜单域**：`constant` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activityLive/raffleing.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L210-L218`

## 一、页面概览

「抽奖进行中」页（/activity/raffleing）是活动现场大屏（父级布局 /activity 默认重定向到 /activity/sign）下的抽奖执行屏，本身不配置奖品：奖品对象由上一步 /activity/raffle 页的按钮写入 localStorage（键 `${shId}_prize`）后再跳转进本页。菜单层不可见——父级 /activity 在 constantRouterMap 中声明了 meta: {hidden: true}，且后端 res.path 重算只作用于 asyncRouterMap 动态路由；但本页不在白名单内、需登录，登录后仍可直接通过 URL 打开。核心交互是「开始抽奖 → 50ms 头像随机滚动 → 停止抽奖（后端落库中奖人）→ 继续抽奖 / 查看总榜 / 删除中奖者 / 放大奖品图」，共调用 4 个后端接口 /admin/prize_user/list、/admin/activity_user/check_list、/admin/prize_user/getPrizeUserByCheckListV2、/admin/prize_user/delete，并通过 goWinList 跨页跳转到中奖总榜 constant__activity__winList。

## 二、四层权限与入口约束

- **访问入口**：活动列表页行操作「管理」中的「LIVE现场」（src/views/activity/activityList/chamberActivity.vue#L339、#L1296-L1305，仅在 [1, 6].includes(row.activityType) 的活动行渲染）跳转 /activitySet/ChamberActivityLive 进入 LIVE 现场配置页（含常规设置 / 抽奖设置 / 抽奖结果标签页），再点该页右上角的「LIVE现场」按钮（src/views/activity/activityList/chamberActivityLive.vue#L35、#L76-L84）先 setActivityId(this.id) 再用 openWin(href)（href 由 $router.resolve({path: '/activity'}) 解析）以 target=_blank 打开大屏新标签页，/activity 随即重定向到 /activity/sign；在大屏右侧导航点击「抽奖」图标触发 activityType('raffle') 进入 /activity/raffle，再点击奖品行按钮触发 btnGroup(row)：xhyStorage.set('prize', row) 写入奖品对象后 this.$router.push({path: '/activity/raffleing'}) 进入本页。
- **URL 参数**：本路由不读取 route.query / route.params（queryParamsRead、routeParamsRead 均为空）；activityId 与 shId 在模块级由 getActivityId()、getShId() 从 localStorage 读取，奖品参数则取自 localStorage 的 `${shId}_prize`

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`False`（路径：`None`） · 静态隐藏：`False`
- 父级 /activity 在 constantRouterMap 中声明 meta: {hidden: true} 且 redirect 到 /activity/sign（src/router/index.js#L183-L191），因此「活动现场」分组及其子路由 /activity/sign、/activity/raffle、/activity/raffleing、/activity/vote、/activity/winList、/activity/message 在左侧导航中固定不展示；本页记录自身未声明 hidden，也无 meta.adminPerm
- permission.js 的 getAddRoute 只对 asyncRouterMap 动态路由按后端 res.path 重算 meta.hidden（src/permission.js#L100 把 asyncRouterMap 传入、#L31-L53 逐层计算），constantRouterMap 静态路由不参与该重算，故本页的菜单可见性与后端菜单数据无关

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- requiresLogin = true 且本路由不在 whiteList 名单（名单仅 /printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）内：permission.js 的 beforeEach 在 localStorage 缺 shId / adminId / Authorization 时把访问重定向到 /login（src/permission.js#L135、#L158-L168）
- 登录后 loadChamberRoutes 用 router.addRoutes 全量注册动态路由，beforeEach 在登录态就绪后只按 to.matched 上的 meta.adminPerm 拦截地址栏直达（本页无 meta.adminPerm，非超管也可直接访问），不依据后端菜单路径做直达拦截；proRouter 物理裁剪只在 productId 为 0 时作用于动态路由，不影响本页

### 2.3 页内控件门控（`uiElementGuards`）
- 「开始抽奖」按钮渲染条件 v-if="status === 1"、「停止抽奖」v-if="status === 2"、「继续抽奖」v-if="status === 3"，三态互斥；status 初值为 1（src/views/activityLive/raffleing.vue#L43-L63、#L817）
- 抽奖展示区严格按 status 分派：status === 2 渲染滚动头像 div（取 rUserLsit[indexIng].userImage / username），v-else-if="status === 3" 渲染中奖卡片列表（v-for winner），v-else 渲染待开始占位头像（src/views/activityLive/raffleing.vue#L74、#L106、#L122）
- 奖品信息块绑定 :class="{ 'hidden': status === 2 }"，抽奖滚动中 .hidden 规则把 .prize-image、.allRankBtn、.prize-details 置为 display: none，因此抽奖进行时看不到奖品图、「查看总榜」按钮与奖品描述（src/views/activityLive/raffleing.vue#L30、#L782-L790）
- 「价值{{ prize.worth }}」由 v-if="prize.worth" 控制、「由{{ prize.sponsor }}赞助」由 v-if="prize.sponsor" 控制，二者外层包裹 v-if="prize.worth || prize.sponsor"（src/views/activityLive/raffleing.vue#L36-L39）
- 奖品图片预览 el-dialog 由 :visible.sync="lookImg" 控制，仅 _lookImg 中 this.lookImg = true 时弹出；:append-to-body="true"、:close-on-click-modal="false"、center、width="45%"（src/views/activityLive/raffleing.vue#L131-L135）
- 获奖榜区域按 v-for="(item, index) in winList" 渲染，winList 为空时该区域无任何行（保留卡片标题「{{ prize.prizeLevel }}获奖榜」）（src/views/activityLive/raffleing.vue#L16-L23）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 4 条接口均命中 xhy-api 后端契约，受 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份；这 4 个调用都显式传入 shId（handleCommonParams 只在参数缺省时补 shId、在存在分会且未传时补 branchId）。全局 Axios 请求拦截器统一注入 Authorization: Bearer 与 X-CONSOLE-VERSION，并按 MD5 生成 sign 与 signTimeStamp 加签。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（本页在父级布局 keep-alive 的 exclude="winList,raffleing,raffle,message" 名单内，不被缓存，每次进入都会重新执行 created） → 模块级先从 localStorage 取出 activityId 与 shId（getActivityId / getShId）；created 中执行 this.prize = xhyStorage.get('prize') || {} 读取上游 /activity/raffle 页写入的奖品对象（localStorage 键为 `${shId}_prize`，由 xhyStorage._getLocalKey 拼接），并在 !this.prize.useNum 时把 winList 置空。；结果：奖品展示区（prizeLevel / prizeName / prizeImage / worth / sponsor / prizeCount）与停止抽奖所需参数（prizeId / prizeLevel / note / reserveNum / batchLottery / agendaNum）就位；localStorage 中没有奖品时 prize 退化为空对象，页面仍可渲染但奖品信息为空。 （证据：`src/views/activityLive/raffleing.vue#L793-L798`, `src/views/activityLive/raffleing.vue#L803-L819`, `src/views/activityLive/raffleing.vue#L827-L831`, `src/utils/xhyStorage.js#L18-L20`, `src/utils/xhyStorage.js#L109-L121`, `src/views/activityLive/raffle.vue#L105-L111`）
2. **[created]** 条件：无条件（与上一步在同一次 created 内同步连续发起，两处均无 await 阻塞，异步并发完成） → 紧接其后依次调用 getWinList() 发 GET /admin/prize_user/list（参数 shId、activityId、prizeId = this.prize.id）与 getSignList() 发 GET /admin/activity_user/check_list（参数 shId、activityId）；两者都是 this.$http.get(...).then(...) 形态，响应回调里各自判断 res.errno === 0 后赋值。（覆盖 `callId`: constant__activity__raffleing__c001__list, constant__activity__raffleing__c002__check_list）；结果：winList 填本次奖品的已中奖用户（驱动左侧「{{ prize.prizeLevel }}获奖榜」与「抽奖次序：第{{ winList.length + 1 }}名」），rUserLsit 填该活动已签到用户池（抽奖滚动与候选判定的唯一数据源）；任一接口非 0 返回时对应列表保持原值，页面无额外错误提示。 （证据：`src/views/activityLive/raffleing.vue#L832-L833`, `src/views/activityLive/raffleing.vue#L847-L857`, `src/views/activityLive/raffleing.vue#L860-L869`, `src/views/activityLive/raffleing.vue#L16-L23`, `src/views/activityLive/raffleing.vue#L40`）

## 四、用户核心交互流

### 开始抽奖（启动 50ms 头像随机滚动）（`flow_start_raffle`）
- **触发入口**：`开始抽奖` / `@click="start"（按钮 v-if="status === 1"）`（`src/views/activityLive/raffleing.vue#L43-L49`）
- **前置条件**：「开始抽奖」按钮仅在 status === 1（待开始）时渲染，status 初值即 1；rUserLsit 在剔除已中奖者后仍非空，否则 start 内直接提示「人数不足，无法抽奖！」并中止
  1. 条件：无条件 → start() 先遍历 this.winList，对每个中奖者用 this.rUserLsit.findIndex(v => v.userId === item.userId) 在候选池中定位同一 userId 并 splice 移除；若移除位置正好是当前 indexIng，则把 indexIng 回退（indexIng === 0 时取 this.rUserLsit.length - 1，否则 indexIng - 1）；被移除下标小于 indexIng 时 indexIng 不回退，下一次 50ms 定时器触发前可能指向缩短后候选池之外。 → 结果：候选池只保留「已签到且尚未中奖」的用户，本轮不会重复抽出已中奖者；indexIng 只在被移除下标正好等于自身时回退，其余情形可能短暂越界（下一次 setInterval 首次赋值前模板取到 undefined）。 （`src/views/activityLive/raffleing.vue#L872-L882`）
  2. 条件：仅在 this.rUserLsit.length >= 1 时 → 调用 this.$parent.startRaffleMusic() 让父级布局暂停背景音乐并播放 raffle.mp3，随后 this.status = 2，再用 [...new Array(this.rUserLsit.length).keys()] 生成序号池并 setInterval 每 50ms 随机 splice 一个下标赋给 indexIng（序号池取空后自动重新铺满）。 → 结果：模板切到抽奖中态（status === 2）：奖品信息块加 .hidden 隐藏奖品图与「查看总榜」，滚动区以 rUserLsit[indexIng] 的头像与姓名高频闪烁。 （`src/views/activityLive/raffleing.vue#L883-L896`, `src/views/activityLive/raffleing.vue#L74-L103`, `src/views/activityLive/index.vue#L280-L286`）

### 停止抽奖并落库本轮中奖名单（`flow_stop_raffle`）
- **触发入口**：`停止抽奖` / `@click="stop"（按钮 v-if="status === 2"，stop 为 debounce 包装函数）`（`src/views/activityLive/raffleing.vue#L50-L56`, `src/views/activityLive/raffleing.vue#L899-L901`）
- **前置条件**：「停止抽奖」按钮仅在 status === 2（抽奖滚动中）时渲染；stop 由 debounce(fn, wait = 300) 包装（src/common/index.js#L122-L124），默认 300ms 防抖后才真正执行 winPrize，连点只会触发一次
  1. 条件：无条件 → winPrize() 先把 this.winner 置空，再组装 GET /admin/prize_user/getPrizeUserByCheckListV2 参数：shId、activityId、prizeId（this.prize.id）、prizeLevel、note、reserveNum、cancel: 0、deleted: 0、batchLottery、agendaNum，全部取自 created 阶段读入的 prize 对象。（`callId`: constant__activity__raffleing__c003__getPrizeUserByCheckListV2） → 结果：后端按获奖次序在本奖品下挑选并落库本轮中奖用户（自动排除已中奖者），返回值用于前端展示。 （`src/views/activityLive/raffleing.vue#L904-L921`）
  2. 条件：无条件（在响应回调内按 res.errno 与 res.data 分支处理） → 回调开头 clearInterval(this.timer) 并置空定时器，再调用 this.$parent.stopRaffleMusic() 停止抽奖音乐并恢复背景乐；随后分支：errno === 0 且 res.data === -1 → warning「签到人数不足，无法抽奖！」且 status = 1；errno === 0 且 data 为非空数组 → winner = data、winList = winList.concat(data)、status = 3；errno === 0 且 data 为空数组 → warning「人数不足或奖品已抽完，无法抽奖！」但仍置 status = 3；errno !== 0 → warning「网络忙碌，请重试！」且 status = 1。 → 结果：50ms 滚动定时器停止；成功路径切到中奖结果态（status === 3）渲染 winner 卡片，并把本轮中奖者并入左侧获奖榜、「抽奖次序」顺延到下一名。 （`src/views/activityLive/raffleing.vue#L920-L945`, `src/views/activityLive/raffleing.vue#L106-L119`, `src/views/activityLive/index.vue#L288-L295`）

### 继续抽奖（复用开始抽奖逻辑再抽一轮）（`flow_next_raffle`）
- **触发入口**：`继续抽奖` / `@click="next"（按钮 v-if="status === 3"）`（`src/views/activityLive/raffleing.vue#L57-L63`）
- **前置条件**：「继续抽奖」按钮仅在 status === 3（上一轮结果展示中）时渲染；上一轮的抽奖定时器已在 winPrize 回调开头清除，因此不会出现两个 setInterval 叠加
  1. 条件：无条件 → next() 仅有一句 this.start()，因此完整复用 start 的「遍历 winList 从 rUserLsit 剔除已中奖者 → 校验候选池 → this.$parent.startRaffleMusic() → status = 2 → 每 50ms 随机切换 indexIng」流程。 → 结果：进入下一轮抽奖滚动；因为开始前会剔除所有已中奖用户，同一用户不会在本次奖品中重复中奖（若候选池被抽空则只提示「人数不足，无法抽奖！」）。 （`src/views/activityLive/raffleing.vue#L948-L950`, `src/views/activityLive/raffleing.vue#L872-L897`）

### 从获奖榜删除某位中奖者（撤销中奖）（`flow_cancel_winner`）
- **触发入口**：`获奖榜行右侧关闭图标 i.el-icon-circle-close.delete-icon` / `@click="cancalWin(item, index)"`（`src/views/activityLive/raffleing.vue#L21`）
- **前置条件**：获奖榜 winList 非空——图标随 v-for="(item, index) in winList" 渲染，每个中奖者一行一个；无二次确认弹窗：点击即直接发删除请求
  1. 条件：无条件 → cancalWin(item, index) 先把该用户 push 回 this.rUserLsit（重新进入可抽奖候选池），再 POST /admin/prize_user/delete，参数 shId 与 id = item.id。（`callId`: constant__activity__raffleing__c004__delete） → 结果：res.errno === 0 时 this.winList.splice(index, 1) 从获奖榜移除该行；errno !== 0 时 warning(res.errmsg)；请求异常走 catch 分支 warning(err.errmsg)。 （`src/views/activityLive/raffleing.vue#L952-L967`）

### 查看中奖总榜（跳转 /activity/winList）（`flow_view_win_list`）
- **触发入口**：`查看总榜` / `@click="goWinList"`（`src/views/activityLive/raffleing.vue#L64-L68`）
- **前置条件**：奖品信息块带 :class="{ 'hidden': status === 2 }"，抽奖滚动中 .allRankBtn 被 display: none 隐藏，此时看不到也点不到该按钮
  1. 条件：无条件 → goWinList() 执行 this.$router.push({ path: '/activity/winList' })，不携带 query 参数、不写入任何状态。 → 结果：跳转到中奖总榜页 constant__activity__winList（与大屏同属 /activity 分组，同样不在左侧导航展示）。 （`src/views/activityLive/raffleing.vue#L969-L973`, `src/router/index.js#L228-L236`）

### 点击奖品图片放大预览（`flow_preview_prize_image`）
- **触发入口**：`奖品图片容器 div.prize-image` / `@click="_lookImg"`（`src/views/activityLive/raffleing.vue#L31-L33`）
- **前置条件**：prize.prizeImage 非空——_lookImg 内 if (!this.prize.prizeImage) return 直接返回；抽奖滚动中（status === 2）奖品信息块带 .hidden，.prize-image 被 display: none 隐藏，无法点击
  1. 条件：仅在 this.prize.prizeImage 为真时 → this.lookImg = true 打开 :visible.sync="lookImg" 的 el-dialog（:append-to-body="true"、:close-on-click-modal="false"、center、width="45%"），在弹窗内渲染同一张 prize.prizeImage。 → 结果：奖品原图放大展示；点击遮罩不会关闭（close-on-click-modal 为 false），只能点关闭按钮或再次触发 visible 变更。 （`src/views/activityLive/raffleing.vue#L841-L844`, `src/views/activityLive/raffleing.vue#L131-L135`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `constant__activity__raffleing__c001__list` | getWinList | `GET /admin/prize_user/list` | `225e8c30593ea017611d45e15df1e3c4e64f5fb4f24241643a034c00265ec5eb` | - | `src/views/activityLive/raffleing.vue#L848-L852` |
| `constant__activity__raffleing__c002__check_list` | getSignList | `GET /admin/activity_user/check_list` | `432bd8416e0e0b86563fc508b1c081b874a70c39945f10aae3700d2d463ce88b` | - | `src/views/activityLive/raffleing.vue#L861-L864` |
| `constant__activity__raffleing__c003__getPrizeUserByCheckListV2` | winPrize | `GET /admin/prize_user/getPrizeUserByCheckListV2` | `dadaa64e3725d1dbc0843e25431c38589b03e0be89de2e349b13647198e1d7ab` | - | `src/views/activityLive/raffleing.vue#L919` |
| `constant__activity__raffleing__c004__delete` | i | `POST /admin/prize_user/delete` | `56d881958d1955dfa9c9d47e4ed085af285fec8b0b2cec0a127e506e31664cd7` | - | `src/views/activityLive/raffleing.vue#L955-L958` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `constant__activity__winList`（参数：无，`src/views/activityLive/raffleing.vue#L970-L972`）

## 七、副作用与异常边界

- **[timer_poll]** `Timer:setInterval(50ms) indexIng`：start/next 中创建 50ms 定时器随机切换 indexIng 制造头像闪烁；winPrize 响应回调开头 clearInterval(this.timer) 并置 null，因此正常响应路径下停止抽奖会清理定时器；若该请求 reject（无 .catch），回调不执行，定时器继续滚动、status 停在 2。（`src/views/activityLive/raffleing.vue#L889-L896`, `src/views/activityLive/raffleing.vue#L920-L921`）
- **[route_navigation]** `constant__activity__winList`：点击「查看总榜」执行 this.$router.push({path: '/activity/winList'})，跳转到中奖总榜页（/activity/winList），不传递 query。（`src/views/activityLive/raffleing.vue#L969-L973`）
- **[other]** `src/views/activityLive/index.vue#startRaffleMusic / #stopRaffleMusic`：通过 this.$parent 调用父级布局的音乐控制：开始抽奖时暂停背景乐并播放 raffle.mp3，停止抽奖时暂停抽奖音乐并恢复背景乐（仅当 isMusicPlaying 为真时真正播放）。（`src/views/activityLive/raffleing.vue#L886-L886`, `src/views/activityLive/raffleing.vue#L924-L924`, `src/views/activityLive/index.vue#L280-L295`）

- **边界/异常**：候选池被抽空：winList 已覆盖全部已签到用户，start() 中 this.rUserLsit.length < 1 → 仅 this.$message.warning('人数不足，无法抽奖！') 后 return：status 保持 1、不播放抽奖音乐、不创建 50ms 定时器。（`src/views/activityLive/raffleing.vue#L883-L883`）
- **边界/异常**：/admin/prize_user/getPrizeUserByCheckListV2 返回 errno === 0 且 res.data === -1（后端判定签到人数不足） → 提示「签到人数不足，无法抽奖！」，status 回退为 1 回到待开始态；定时器已在回调开头清除，抽奖音乐已被 stopRaffleMusic 停掉。（`src/views/activityLive/raffleing.vue#L926-L931`）
- **边界/异常**：接口返回 errno === 0 但 res.data 为空数组（人数不足或该奖品已抽完，后端未报 -1） → 提示「人数不足或奖品已抽完，无法抽奖！」，但代码随后仍无条件执行 this.status = 3——界面会切到中奖结果态并展示空的中奖区域，获奖榜不新增行。（`src/views/activityLive/raffleing.vue#L932-L940`）
- **边界/异常**：接口返回 errno !== 0 → 提示「网络忙碌，请重试！」，status 回退为 1（回到待开始），本轮的滚动定时器已停止，需要重新点击「开始抽奖」。（`src/views/activityLive/raffleing.vue#L941-L944`）
- **边界/异常**：localStorage 中缺少 `${shId}_prize`（未从 /activity/raffle 进入而直接访问 URL）或写入值为空 → prize = {}：奖品图/名称/价值/赞助均为空，「抽奖次序：第1名（总共名）」照常渲染（prize.* 为 undefined 时 Vue 文本插值渲染为空串），_lookImg 因 !this.prize.prizeImage 直接 return 不弹窗，winPrize 请求里的 prizeId / prizeLevel / note / reserveNum / batchLottery / agendaNum 全部为 undefined。（`src/views/activityLive/raffleing.vue#L827-L831`, `src/views/activityLive/raffleing.vue#L841-L844`, `src/views/activityLive/raffleing.vue#L904-L919`）
- **边界/异常**：组件销毁清理逻辑：beforeDestroy 被写成 methods 对象内部的一个方法（L975-L983）而不是组件根级生命周期钩子 → Vue 不会把 methods.beforeDestroy 当作生命周期调用，属于未绑定/不可达死代码：离开本页时既不会 clearInterval(this.timer) 也不会调用 this.$parent.stopRaffleMusic()，抽奖滚动定时器与抽奖音乐只能靠 winPrize 正常回调或整页卸载收尾。（`src/views/activityLive/raffleing.vue#L975-L983`）
- **边界/异常**：删除中奖者时 cancalWin 先 this.rUserLsit.push(item) 再发 /prize_user/delete → 若删除接口返回 errno !== 0，则 warning(res.errmsg)、获奖榜该行仍在；网络异常时全局 axios 拦截器先弹「后台不能连接…」，随后 catch 里再 warning(err.errmsg)（Axios 错误对象无 errmsg，提示内容为空）。两种失败都不回滚 this.rUserLsit.push(item)：候选池已多出该用户（状态不回滚），此时若再次抽奖该用户可能被重复抽出。（`src/views/activityLive/raffleing.vue#L952-L966`）
- **边界/异常**：首屏 getWinList / getSignList 或 winPrize 的请求层失败（网络异常 / HTTP 错误码）：三处 .then 均无 .catch，只有 cancalWin 带 catch → 全局 axios 响应拦截器先 $message 弹「后台不能连接，请检查网络或联系协会易系统管理员」再 reject（401/556 则改走登录过期提示并跳 /login），本页回调不执行：首屏失败时 winList / rUserLsit 保持空数组，页面仍可操作但候选池为空（开始抽奖先提示人数不足）；winPrize 失败时 clearInterval(this.timer)、$parent.stopRaffleMusic() 与 status 复位全部跳过，50ms 定时器继续滚动、抽奖音乐不停、status 停在 2，只能再点一次「停止抽奖」重试；三处 Promise 均无人 catch，产生未捕获 rejection。（`src/views/activityLive/raffleing.vue#L847-L857`, `src/views/activityLive/raffleing.vue#L860-L869`, `src/views/activityLive/raffleing.vue#L919-L945`, `src/plugins/axios.js#L177-L196`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：抽奖音乐/背景音乐的切换由父级布局 startRaffleMusic / stopRaffleMusic 完成，实际是否出声取决于布局的 isMusicPlaying 开关与浏览器自动播放策略；本页只负责调用，不持有音频元素。（`src/views/activityLive/raffleing.vue#L886-L886`, `src/views/activityLive/index.vue#L280-L295`）
- **[other]**（`refId=None`）：中奖结果展示完全依赖 /admin/prize_user/getPrizeUserByCheckListV2 的返回结构（每条需含 id / userId / username / userImage），前端未做字段兜底转换，仅对 username 应用 unescape 过滤器。（`src/views/activityLive/raffleing.vue#L821-L825`, `src/views/activityLive/raffleing.vue#L919-L945`）
