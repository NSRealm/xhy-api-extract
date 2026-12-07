# `/activity` — /activity

- **`pageId`**：`constant__activity` · **菜单域**：`constant` · **路由类型**：`layout` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activityLive/index.vue` · **重定向目标**：`/activity/sign`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L183-L247`

## 一、页面概览

「活动现场」全屏互动大屏的布局壳路由（/activity，constantRouterMap，meta.hidden: true），自身不承载业务列表：访问 /activity 后由路由 redirect 落到 constant__activity__sign（/activity/sign）签到子页，并用 keep-alive exclude="winList,raffleing,raffle,message" 包裹 router-view 承载签到/抽奖/表决/弹幕等子页。布局在 created 中按源码顺序（getActivityCode → getVoteCode → getLiveImgs）同步发起签到小程序码、表决二维码、直播背景图三个请求，随后提交 Vuex ACTIVITY_LIVE_CHECK_TIME；折叠子组件 album-show 在自身 created 中分页拉取照片秀图片。右侧悬浮导航提供子页切换（$router.push('/activity/' + type)）、全屏、照片秀开关与切换背景；另有右下角固定的圆形音乐控制按钮（div.music-control）切换背景音乐。菜单层面本路由由 constantRouterMap 中的 meta.hidden 固定隐藏，路由层面只校验登录态且无 adminPerm 限制，四个接口均受 Spring Security AuthenticationFilter + TokenAuthenticationManager 的 Bearer Token 鉴权保护。

## 二、四层权限与入口约束

- **访问入口**：从「活动管理」(/activitySet) 下的 LIVE现场设置页（路由 /activitySet/ChamberActivityLive，src/views/activity/activityList/chamberActivityLive.vue）右上角「LIVE现场」按钮进入：goActivityLive() 先 this.$router.resolve({path: '/activity'}) 取绝对地址、setActivityId(this.id) 把活动 ID 写入 localStorage.activityId，再 openWin(href) 以 target=_blank 新开标签页访问 /activity，随后路由 redirect 落到 /activity/sign。左侧导航不提供 /activity 入口（父级 meta.hidden: true）。
- **URL 参数**：无路由 query/params：活动 ID 不走路由参数，而由上游 setActivityId 写入 localStorage.activityId，本页通过 getActivityId() 读取（src/common/index.js#L79-L85）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`False`（路径：`None`） · 静态隐藏：`True`
- 本路由在 constantRouterMap 中静态声明 meta.hidden: true（src/router/index.js#L188-L190），属于固定隐藏，不参与左侧导航构建
- navbar 的 displayedRoutes 按 !item.meta.hidden && item.children 过滤父级（src/components/navbar/index.vue#L55-L58），visibleMenuEntries 也在 parent.meta?.hidden 时直接跳过整组（src/utils/commonMenu.js#L75-L78），因此「活动现场」及其全部子页都不出现在左侧菜单
- 本路由不属于后端 res.path 动态菜单计算范围（routerMapKind=constantRouterMap），左侧菜单显隐不随后端菜单接口返回结果变化

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- requiresLogin=true 且 isWhiteList=false：本路由不在 whiteList（['/printf','/certAutoForNode','/member-view-iframe','/audit-user-iframe','/subFormList']，src/permission.js#L135）内；缺少 shId / adminId / Authorization 时 beforeEach 重定向至 /login（src/permission.js#L160-L168）
- 登录后 loadChamberRoutes 依据后端返回把动态路由全量 addRoutes 注册（src/permission.js#L100-L117），beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截（src/permission.js#L170-L178）；本路由无 meta.adminPerm，后端菜单路径只影响左侧菜单显隐、不影响 URL 直达

### 2.3 页内控件门控（`uiElementGuards`）
- router-view 仅在 isShowPage 为 true 时渲染子页（v-if="isShowPage"）；keep-alive 的 exclude="winList,raffleing,raffle,message" 使这 4 个子页每次进入都重新创建，sign / vote 子页则被缓存
- 「扫码参与」二维码区块仅在 $route.name === 'message' && isShowPage 时渲染；「扫码表决」区块仅在 $route.name === 'vote' && isShowPage 时渲染（分别绑定 wxaCode / voteCode）
- 照片秀浮层 album-show 自身在 show && imgList.length 成立时才渲染，show 由父级 showImg 传入（v-if="show && imgList.length"）
- 子页导航图标（签到/抽奖/表决/弹幕）高亮 class 按 $route.name === 'sign' | 'raffle' | 'vote' | 'message' && isShowPage 计算（全屏图标与照片秀图标分别按 isFull / showImg）；点击当前子页对应图标会切换 isShowPage 来隐藏/恢复该子页内容
- 大屏背景 img 绑定 bgUrls[index]，index 由「切换背景」递增并在 index >= bgUrls.length 时归零

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页（布局组件 + 折叠子组件 album-show）共关联 4 条 xhy-api 后端接口契约（/admin/activity_checkImg/getwxacode_preserve、/admin/activity/live/voteCode、/admin/activity/getLiveImg、/admin/activity/photoShow），authLevelsObserved 为 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager，即这些接口都需 Bearer Token 身份校验；全局 Axios 自动注入 shId / branchId 并附加 MD5 签名。

## 三、首屏初始化序列

1. **[route_redirect]** 条件：访问 /activity 根路径（未写入子页路径）时 → constantRouterMap 中 /activity 配置 redirect: '/activity/sign'，路由重定向到签到子页，再挂载布局组件 ActivityLive（src/views/activityLive/index.vue）及其 router-view。；结果：首屏落地签到子页（constant__activity__sign），活动现场布局的背景图、悬浮导航、照片秀组件与音乐控件一并就绪。 （证据：`src/router/index.js#L183-L190`, `src/views/activityLive/index.vue#L9-L11`）
2. **[created]** 条件：仅在 activityId（getActivityId 读取 localStorage.activityId）非空时（if (!activityId) return;） → created 首行调用 getActivityCode()：以 {shId, activityId} 调用 activityWxCode 拉取签到小程序码；同一 created 内 L157 getActivityCode → L158 getVoteCode → L160 getLiveImgs 三个请求按源码顺序同步发起、无 await 阻塞、异步并发完成。（覆盖 `callId`: constant__activity__c003__activityWxCode）；结果：成功时 this.wxaCode = res.data.activityWxacode || ''，供弹幕子页的「扫码参与」二维码使用；res.errno !== 0 时 $message.warning(res.errmsg) 并放弃本次赋值。 （证据：`src/views/activityLive/index.vue#L156-L164`, `src/views/activityLive/index.vue#L202-L214`, `src/views/activityLive/index.vue#L62-L65`）
3. **[created]** 条件：仅在 activityId 非空时（if (!activityId) return;） → created 第二行调用 getVoteCode()：以 {shId, activityId} 调用 activityVoteCode 拉取表决二维码图片地址。（覆盖 `callId`: constant__activity__c004__activityVoteCode）；结果：成功时 this.voteCode = res.data || ''，用于表决子页「扫码表决」区块；res.errno !== 0 时 $message.warning(res.errmsg) 并放弃本次赋值。 （证据：`src/views/activityLive/index.vue#L156-L164`, `src/views/activityLive/index.vue#L216-L226`, `src/views/activityLive/index.vue#L67-L70`）
4. **[created]** 条件：无条件（getLiveImgs 方法体内没有 activityId 守卫） → created 第三行调用 getLiveImgs()：以 {activityId} 调用 getLiveImgs 拉取直播背景图，取 res.data.liveImg（逗号分隔字符串）后 this.bgUrls = liveImg.split(',') || []。（覆盖 `callId`: constant__activity__c002__getLiveImgs）；结果：大屏背景 img 取 bgUrls[index]（index 初值 0）；res.errno !== 0 时 $message.warning(res.errmsg) 并保持空背景。 （证据：`src/views/activityLive/index.vue#L156-L164`, `src/views/activityLive/index.vue#L183-L192`, `src/views/activityLive/index.vue#L3-L5`）
5. **[created]** 条件：无条件 → created 末尾执行 this.$store.commit('ACTIVITY_LIVE_CHECK_TIME', '')，清空活动现场增量拉取游标 chamberInfo.activityLiveCheckTime（mutation 内 state.activityLiveCheckTime = val || []，空串实际存为 []，不是空字符串）。；结果：签到子页 signScroll 轮询 /activityLive/getDataByType（type=1）时上送的 checkTime 从 [] 开始，不会沿用上一次大屏会话的时间戳。 （证据：`src/views/activityLive/index.vue#L162-L163`, `src/store/modules/chamberInfo.js#L149-L151`, `src/views/activityLive/components/signScroll.vue#L82-L93`）
6. **[created]** 条件：仅在 hasMore 为 true 时（if (!this.hasMore) return;，首次创建时 hasMore 初值 true） → 折叠子组件 album-show 的 created 调用 getPhotoShow({activityId: getActivityId(), page: 1, size: 20})，把返回的 res.data.list 追加进 imgList（this.imgList.push(...list)）。（覆盖 `callId`: constant__activity__c001__getPhotoShow）；结果：本次返回条数 === 20 时 hasMore 保持 true 且 page++（轮播接近末尾时可续拉下一页）；不足 20 条则 hasMore=false 停止翻页；imgList 非空且父级 showImg 为 true 时才显示照片秀浮层。 （证据：`src/views/activityLive/components/albumShow.vue#L86-L89`, `src/views/activityLive/components/albumShow.vue#L92-L107`, `src/views/activityLive/components/albumShow.vue#L1-L2`）
7. **[mounted]** 条件：无条件 → mounted 阶段给 document.body 与 document.documentElement 加 no-scrollbar-gutter 类隐藏滚动条槽位，并调用 initMusic()：注册一次性的 document click 监听，首次点击时若 isMusicPlaying 且未播放过则执行 playBackgroundMusic() 播放 bgMusic。；结果：规避浏览器自动播放限制，首次用户交互后背景音乐开始循环播放；beforeDestroy 时移除 no-scrollbar-gutter 类。 （证据：`src/views/activityLive/index.vue#L171-L176`, `src/views/activityLive/index.vue#L258-L271`, `src/views/activityLive/index.vue#L166-L169`）

## 四、用户核心交互流

### 切换签到 / 抽奖 / 表决 / 弹幕子页（`flow_switch_activity_type`）
- **触发入口**：`右侧悬浮导航图标：签到 / 抽奖 / 表决 / 弹幕（el-tooltip 文案）` / `@click="activityType('sign'|'raffle'|'vote'|'message')"`（`src/views/activityLive/index.vue#L21-L31`, `src/views/activityLive/index.vue#L33-L37`, `src/views/activityLive/index.vue#L44-L48`）
- **前置条件**：布局已挂载且 router-view 由 isShowPage 控制；导航面板处于展开状态（show 为 true）时图标可见，收起时只剩箭头开关
  1. 条件：无条件 → activityType(type) 先计算 isThisPage = this.$route.name === type，再 $router.push({path: '/activity/' + type}) 切换路由，随后 this.isShowPage = isThisPage ? !this.isShowPage : true。 → 结果：路由切到对应子页（constant__activity__sign / constant__activity__raffle / constant__activity__vote / constant__activity__message）；若点击的正是当前子页图标，isShowPage 取反来隐藏或恢复该子页内容，而这次 $router.push 指向同一路径会被 vue-router 判定为重复导航并中止（返回的 Promise 未 catch）。 （`src/views/activityLive/index.vue#L238-L247`, `src/views/activityLive/index.vue#L9-L11`）

### 切换大屏浏览器全屏（`flow_fullscreen_toggle`）
- **触发入口**：`「全屏」悬浮图标` / `@click="fullToggle"`（`src/views/activityLive/index.vue#L39-L42`）
- **前置条件**：浏览器支持 Screenfull（screenfull.isEnabled 为 true），否则仅提示「浏览器不能全屏」
  1. 条件：仅在 screenfull.isEnabled 为 true 时 → 注册 screenfull.on('change') 监听同步 this.isFull = screenfull.isFullscreen，调用 screenfull.toggle() 进入或退出全屏，并立即取反 this.isFull。 → 结果：大屏在浏览器全屏与普通窗口之间切换，图标高亮 class click 跟随 isFull 变化。 （`src/views/activityLive/index.vue#L228-L236`）

### 打开/关闭照片秀浮层（`flow_photo_show_toggle`）
- **触发入口**：`「照片秀」悬浮图标` / `@click="showImg = !showImg"`（`src/views/activityLive/index.vue#L50-L54`）
- **前置条件**：仅在 album-show 已拿到照片秀图片（imgList 非空）时浮层才可见（v-if="show && imgList.length"）
  1. 条件：无条件 → 取反 this.showImg，并通过 :show="showImg" 传给折叠子组件 album-show；浮层内是以 cube 效果轮播的 swiper（loop、autoplay delay 3000、speed 800）。 → 结果：照片秀覆盖层显示或隐藏，显示时按 3 秒自动轮播图片。 （`src/views/activityLive/index.vue#L14`, `src/views/activityLive/index.vue#L50-L54`, `src/views/activityLive/components/albumShow.vue#L2-L14`, `src/views/activityLive/components/albumShow.vue#L36-L66`）

### 轮换大屏背景图（`flow_switch_background`）
- **触发入口**：`「切换背景」悬浮图标` / `@click="changeBg"`（`src/views/activityLive/index.vue#L56-L59`）
- **前置条件**：已通过 /admin/activity/getLiveImg 拿到背景图列表（bgUrls 非空时切换才有视觉效果）
  1. 条件：无条件 → this.index = this.index + 1；当 this.index >= this.bgUrls.length 时把 index 归零，背景 img 的 :src="bgUrls[index]" 随之切换。 → 结果：背景切到下一张，切到末张后再点回到第一张。 （`src/views/activityLive/index.vue#L194-L199`, `src/views/activityLive/index.vue#L3-L5`）

### 收起/展开右侧悬浮导航面板（`flow_toggle_nav_panel`）
- **触发入口**：`导航面板顶部箭头（div.nav-switch）` / `@click="show = !show"`（`src/views/activityLive/index.vue#L16-L19`）
  1. 条件：无条件 → 取反 show，外层 div 的 class 在 'show' 与 'hidden-btn' 之间切换，箭头图标在 el-icon-arrow-down / el-icon-arrow-up 之间切换。 → 结果：导航面板收起只留箭头开关，再次点击恢复全部功能图标。 （`src/views/activityLive/index.vue#L16-L19`）

### 背景音乐开关（`flow_toggle_music`）
- **触发入口**：`右下角音乐控制按钮（div.music-control，fixed right:70px bottom:20px）` / `@click="toggleMusic"`（`src/views/activityLive/index.vue#L90-L93`, `src/views/activityLive/index.vue#L344-L350`）
- **前置条件**：首次进入时 isMusicPlaying 为 true，但受浏览器自动播放策略限制，实际发声还需先发生一次 document 点击（mounted 中 initMusic 的一次性监听）
  1. 条件：无条件 → isMusicPlaying 取反：为 true 时 playBackgroundMusic() 播放 bgMusic；为 false 时 pauseAllMusic() 同时暂停 bgMusic 与 raffleMusic。 → 结果：音乐播放状态与按钮 music-playing 高亮类一起切换。 （`src/views/activityLive/index.vue#L249-L256`, `src/views/activityLive/index.vue#L267-L271`, `src/views/activityLive/index.vue#L297-L302`, `src/views/activityLive/index.vue#L91-L93`）

### 照片秀轮播接近末尾时自动续拉下一页（`flow_photo_show_pagination`）
- **触发入口**：`照片秀轮播切换结束事件（swiper 回调，无独立按钮）` / `swiperOption.on.slideChangeTransitionEnd → if (that.imgList.length - that.activeIndex <= 5) that.getPhotoShow()`（`src/views/activityLive/components/albumShow.vue#L55-L64`）
- **前置条件**：album-show 已挂载且 imgList 非空；hasMore 为 true（上一次 /admin/activity/photoShow 返回正好 20 条）
  1. 条件：仅在 this.imgList.length - this.activeIndex <= 5 且 hasMore 为 true 时 → 调用 getPhotoShow({activityId, page（已在上一页成功后自增）, size: 20})，把返回的 res.data.list 追加进 imgList。（`callId`: constant__activity__c001__getPhotoShow） → 结果：剩余图片不足 5 张时提前加载下一页，轮播不中断；返回不足 20 条时 hasMore 置为 false，此后不再续拉。 （`src/views/activityLive/components/albumShow.vue#L56-L64`, `src/views/activityLive/components/albumShow.vue#L92-L107`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `constant__activity__c001__getPhotoShow` | getPhotoShow | `GET /admin/activity/photoShow` | `2fb78404d02c2ac786c44f330a5fe35c9db48d8a6d67b581449efa3afc91ceab` | if (!this.hasMore) return; | `src/views/activityLive/components/albumShow.vue#L94-L98` |
| `constant__activity__c002__getLiveImgs` | getLiveImgs | `GET /admin/activity/getLiveImg` | `517139e04f2def27456c0a23c2251b2e445ba68683468042db94acfd023491de` | - | `src/views/activityLive/index.vue#L184-L186` |
| `constant__activity__c003__activityWxCode` | getActivityCode | `GET /admin/activity_checkImg/getwxacode_preserve` | `ea9d954d127d0853adc204193faee137bc9dcd80a5c802df77c6f13eea17fca2` | if (!activityId) return; | `src/views/activityLive/index.vue#L208` |
| `constant__activity__c004__activityVoteCode` | getVoteCode | `GET /admin/activity/live/voteCode` | `dc8fd72f61dbc240dc0c193e22bdab1bc114771224e96b8f8ef9a729543c641b` | if (!activityId) return; | `src/views/activityLive/index.vue#L222` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `constant__activity__c001__getPhotoShow` | `data.list` | `list` | 是 | - | `src/views/activityLive/components/albumShow.vue#L101` |
| `constant__activity__c002__getLiveImgs` | `data.liveImg` | `liveImg` | 是 | - | `src/views/activityLive/index.vue#L189` |
| `constant__activity__c003__activityWxCode` | `data.activityWxacode` | `activityWxacode` | 是 | - | `src/views/activityLive/index.vue#L212` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `route_redirect` → `constant__activity__sign`（参数：无，`src/router/index.js#L183-L247`）
  - `push` → `'/activity/' + type`（参数：无，`src/views/activityLive/index.vue#L240-L242`）

## 七、副作用与异常边界

- **[vuex_write]** `Vuex:chamberInfo.activityLiveCheckTime`：created 中 commit ACTIVITY_LIVE_CHECK_TIME ''（空字符串，mutation 内 val || [] 归一，state.activityLiveCheckTime 实际存为 []），重置活动现场增量拉取游标；签到子页 signScroll 轮询时把响应里的 checkTime 再 commit 回来。（`src/views/activityLive/index.vue#L162-L163`, `src/store/modules/chamberInfo.js#L149-L151`）
- **[route_navigation]** `constant__activity__sign`：访问 /activity 时由路由 redirect: '/activity/sign' 落到签到子页。（`src/router/index.js#L183-L190`）
- **[route_navigation]** `'/activity/' + type`：activityType(type) 通过 $router.push({path: '/activity/' + type}) 在 sign / raffle / vote / message 四个子页之间切换；点击当前子页时该 push 会被 vue-router 判为重复导航而中止，随后仍按 isShowPage 切换显隐。（`src/views/activityLive/index.vue#L238-L247`）
- **[shared_component_open]** `album-show`：布局常驻挂载折叠子组件 album-show（照片秀），自身 created 即请求照片秀图片，显隐由父级 showImg 控制。（`src/views/activityLive/index.vue#L14`, `src/views/activityLive/components/albumShow.vue#L86-L89`）
- **[other]** `screenfull`：fullToggle 调用 screenfull.toggle() 切换浏览器全屏（系统级显示能力，非路由跳转）。（`src/views/activityLive/index.vue#L228-L236`）

- **边界/异常**：localStorage.activityId 为空（未从 LIVE现场设置页「LIVE现场」按钮进入而直接打开 /activity） → getActivityCode 与 getVoteCode 在发包前就 return，不请求二维码；getLiveImgs 没有该守卫仍以 activityId=null 发起 /admin/activity/getLiveImg，album-show 的 getPhotoShow 也会以 activityId=getActivityId()（null）发起请求。（`src/views/activityLive/index.vue#L203`, `src/views/activityLive/index.vue#L217`, `src/views/activityLive/index.vue#L183-L186`, `src/views/activityLive/components/albumShow.vue#L92-L98`）
- **边界/异常**：任一接口返回 res.errno !== 0 → 仅在页面提示 res.errmsg 并放弃该分支赋值：背景图、签到码、表决码保持初值（空串），不抛异常也不重试。（`src/views/activityLive/index.vue#L187`, `src/views/activityLive/index.vue#L209`, `src/views/activityLive/index.vue#L223`）
- **边界/异常**：四个接口的请求层失败（网络错误、超时、HTTP 非 2xx） → activityWxCode / activityVoteCode / getLiveImgs / getPhotoShow 四个调用都只挂 .then、没有 .catch：全局 axios 响应拦截器对非 401/556 先弹「后台不能连接，请检查网络或联系协会易系统管理员」再 reject，401/556 走 handleSessionExpiration（清会话、提示「登录过期，请重新登录！」、1 秒后跳 /login）；页面侧不进入 .then、各状态保持初值，并产生未捕获 Promise 拒绝。（`src/views/activityLive/index.vue#L183-L226`, `src/views/activityLive/components/albumShow.vue#L92-L107`, `src/plugins/axios.js#L78-L128`, `src/plugins/axios.js#L172-L196`）
- **边界/异常**：/admin/activity/getLiveImg 返回的 liveImg 为空串 → liveImg.split(',') 得到 ['']，bgUrls 变成一个空图片项，背景 img 的 src 为空；此后 changeBg 因 index >= 1 立即归零，背景不会变化。（`src/views/activityLive/index.vue#L189-L198`, `src/views/activityLive/index.vue#L3-L5`）
- **边界/异常**：浏览器不支持全屏（screenfull.isEnabled === false） → $message.warning('浏览器不能全屏') 后 return，不注册 change 监听、不切换全屏。（`src/views/activityLive/index.vue#L228-L236`）
- **边界/异常**：点击当前子页对应的悬浮图标（$route.name === type） → isThisPage 为 true，isShowPage 取反：当前子页内容被隐藏（只剩背景与悬浮导航），再次点击恢复；但 $router.push({path: '/activity/' + type}) 仍会无条件执行，目标与当前路径相同时被 vue-router 判定为重复导航而中止（返回的 Promise 无人 catch，产生未捕获的 NavigationDuplicated 拒绝）。（`src/views/activityLive/index.vue#L238-L247`, `src/views/activityLive/index.vue#L10`）
- **边界/异常**：album-show 上一次 /admin/activity/photoShow 返回不足 20 条 → hasMore 置为 false，后续轮播到末尾仍会触发 slideChangeTransitionEnd → getPhotoShow()，但方法首行 if (!this.hasMore) return 直接返回、不再发请求，照片秀固定为已加载的图片集。（`src/views/activityLive/components/albumShow.vue#L93`, `src/views/activityLive/components/albumShow.vue#L104-L105`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：背景音乐是否真正发声取决于浏览器自动播放策略：mounted 的 initMusic 只在首次 document click 时调用 audio.play()，播放被拦截时没有兜底提示，静态无法确定实际是否出声。（`src/views/activityLive/index.vue#L258-L271`）
- **[runtime_dependent]**（`refId=None`）：activityId 取自 localStorage.activityId 而非路由参数；同一浏览器多标签、多次从不同活动点「LIVE现场」时该值会被上游 setActivityId 覆盖，首屏三个请求实际命中的活动取决于打开时刻的存储值。（`src/common/index.js#L79-L85`, `src/views/activity/activityList/chamberActivityLive.vue#L76-L84`）
