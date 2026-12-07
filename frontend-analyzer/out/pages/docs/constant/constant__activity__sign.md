# `/activity/sign` — sign

- **`pageId`**：`constant__activity__sign` · **菜单域**：`constant` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activityLive/sign.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L192-L200`

## 一、页面概览

「活动签到」页（/activity/sign）是活动现场大屏的签到展示屏：左侧展示活动签到二维码，右侧以「最新签到」滚动条实时播报刚签到的用户。它是 /activity 分组的默认入口（父级 redirect 到本路径），自身只有 2 个事件无关的初始化请求——/admin/activity_user/check_list 取历史签到名单、/admin/activity_checkImg/getwxacode_preserve 取签到二维码，真正的实时刷新由折叠子组件 sign-scroll 在 activated 钩子里用 3 秒 setInterval 轮询 /admin/activityLive/getDataByType 完成，并把后端返回的 checkTime 提交到 Vuex 作为下一轮增量游标。菜单层不可见（父级 /activity 在 constantRouterMap 中声明 meta: {hidden: true}），但不在白名单内、需登录，登录后可直接通过 URL 打开；页面模板没有任何 @click/@change 绑定，因此 userFlows 为空数组。

## 二、四层权限与入口约束

- **访问入口**：活动详情页右上角「LIVE现场」按钮（src/views/activity/activityList/chamberActivityLive.vue#L35、#L76-L84）先 setActivityId(this.id)，再用 openWin(href)（href = this.$router.resolve({path: '/activity'}).href，以 target=_blank 打开新标签页）打开大屏；父级路由 /activity 的 redirect 就是 '/activity/sign'（src/router/index.js#L187），因此打开大屏默认落在本页；在大屏右侧导航点击「签到」图标也会触发 activityType('sign') 把路由切回 /activity/sign。
- **URL 参数**：本路由不读取 route.query / route.params（queryParamsRead、routeParamsRead 均为空）；activityId 与 shId 在模块级由 getActivityId()、getShId() 从 localStorage 读取，签到用户集合完全由后端按 activityId 过滤

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`False`（路径：`None`） · 静态隐藏：`False`
- 父级 /activity 在 constantRouterMap 中声明 meta: {hidden: true} 且 redirect 到 /activity/sign（src/router/index.js#L183-L191），所以「活动现场」分组及其子路由 /activity/sign、/activity/raffle、/activity/raffleing、/activity/vote、/activity/winList、/activity/message 在左侧导航中固定不展示；本页记录自身未声明 hidden，也无 meta.adminPerm
- permission.js 的 getAddRoute 只对 asyncRouterMap 动态路由按后端 res.path 重算 meta.hidden（src/permission.js#L100 传入 asyncRouterMap、#L31-L53 逐层计算），constantRouterMap 静态路由不参与该重算，故本页的菜单可见性与后端菜单数据无关

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- requiresLogin = true 且本路由不在 whiteList 名单（名单仅 /printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）内：permission.js 的 beforeEach 在 localStorage 缺 shId / adminId / Authorization 时把访问重定向到 /login（src/permission.js#L135、#L158-L168）
- 登录后 loadChamberRoutes 用 router.addRoutes 全量注册动态路由，beforeEach 在登录态就绪后只按 to.matched 上的 meta.adminPerm 拦截地址栏直达（本页无 meta.adminPerm，非超管也可直接访问），不依据后端菜单路径做直达拦截；proRouter 物理裁剪只在 productId 为 0 时作用于动态路由，不影响本页

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部「已签到 N」统计卡固定不渲染：模板条件就是 v-if="false"（src/views/activityLive/sign.vue#L9-L12），签到人数不会在大屏上显示
- 签到二维码图片 :src="wxaCode"，getActivityCode 未取到 data.activityWxacode 时 wxaCode 保持空字符串，img 的 src 为空（src/views/activityLive/sign.vue#L18-L24、#L235-L239）
- 滚动签到区 <sign-scroll v-if="isRequestAfter" :list="listData">：isRequestAfter 初值为 true，签到接口成功后仍是 true（不会被置 false），因此子组件实际始终挂载（src/views/activityLive/sign.vue#L32、#L216、#L249-L250）
- 列表项头像 :src="showImage(item.userImage) || userAvatar"，非 http 开头的图片地址一律回退默认头像；职务仅当 item.jobName !== '用户' 时拼接（jobName 为空回退「嘉宾」），公司名由 v-if="item.companyName" 控制（src/views/activityLive/components/signScroll.vue#L7-L14、#L116-L121）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联 3 条 xhy-api 后端接口契约，均受 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 请求拦截器统一注入 Authorization: Bearer 与 X-CONSOLE-VERSION，并由 handleCommonParams 自动补 shId / branchId、按 MD5 生成 sign 与 signTimeStamp 加签。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 中第一句调用 getSignList()：GET /admin/activity_user/check_list，参数 shId、activityId，回调里判断 res.errno === 0 后把 isRequestAfter 置 true，并把 res.data 逐条 unescape(username) 后赋给 listData。（覆盖 `callId`: constant__activity__sign__c003__check_list）；结果：历史签到名单写入 listData；但 listData 只绑定在 v-if="false" 的「已签到 N」统计卡（永不渲染）上，并作为 <sign-scroll :list> 的 prop 传入——子组件在接口返回前已用空数组初始化 scrollList（data 中 this.list.slice() 只执行一次），因此该赋值对本页可见渲染没有影响；errno !== 0 时不赋值，listData 保持为空。 （证据：`src/views/activityLive/sign.vue#L204-L205`, `src/views/activityLive/sign.vue#L222-L225`, `src/views/activityLive/sign.vue#L242-L260`）
2. **[created]** 条件：无条件（与第 1 步在同一次 created 内同步连续发起，无 await 阻塞，两请求异步并发完成） → 紧接着调用 getActivityCode()：内部先执行 if (!activityId) return 守卫，再以 activityWxCode(params)（src/api/activity.js#activityWxCode → GET /admin/activity_checkImg/getwxacode_preserve）请求签到二维码，参数 shId、activityId；errno !== 0 时 warning(res.errmsg) 并返回，成功则取 res.data.activityWxacode 赋给 wxaCode。（覆盖 `callId`: constant__activity__sign__c002__activityWxCode）；结果：大屏二维码区渲染出可供微信扫码的签到码；接口失败或 activityId 缺失时二维码区为空。 （证据：`src/views/activityLive/sign.vue#L228-L240`, `src/api/activity.js#L35-L37`）
3. **[activated]** 条件：无条件（父级布局 <keep-alive exclude="winList,raffleing,raffle,message"> 未排除 sign，子组件 sign-scroll 首次挂载即触发 activated，之后每次重新激活再触发一次） → sign-scroll 的 activated 执行 this.pollingMethod(this.getSignList)：先 clearInterval(this.pollingTimer) 并置空，立即调用一次 getSignList()，再注册 setInterval(() => setTimeout(method, 0), 3000) 每 3 秒重复。getSignList 内部 await this.$http.get('/activityLive/getDataByType', { shId: this.$getShId(), activityId, type: 1, checkTime: this.activityLiveCheckTime })；errno !== 0 时 warning(res.errmsg)，成功则 this.$store.commit('ACTIVITY_LIVE_CHECK_TIME', res.checkTime)，取 res.checkUserList 并逐条 unescape(username)，若子组件 scrollList 为空则 checkList.reverse() 后 push 并启动滚动动画，否则把新数据攒进 newDate 等待滚动轮换插入。（覆盖 `callId`: constant__activity__sign__c001__getDataByType）；结果：「最新签到」滚动区拿到增量签到数据并开始自动滚动播报；checkTime 游标回写 Vuex，下一轮请求只取新签到（父级布局 created 会把该值重置为 ''，故新开大屏窗口的首轮为全量）。 （证据：`src/views/activityLive/index.vue#L9-L11`, `src/views/activityLive/index.vue#L162-L163`, `src/views/activityLive/components/signScroll.vue#L66-L115`, `src/views/activityLive/components/signScroll.vue#L194-L203`, `src/store/modules/chamberInfo.js#L149-L150`）

## 四、用户核心交互流

无独立用户交互流（纯重定向、共享布局壳层或只读页面）。

## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `constant__activity__sign__c001__getDataByType` | getSignList | `GET /admin/activityLive/getDataByType` | `815172ec15d2c83de144cc0fd2f5b96b00ccd07768de67185ff9a7ec7f221682` | - | `src/views/activityLive/components/signScroll.vue#L84-L89` |
| `constant__activity__sign__c002__activityWxCode` | getActivityCode | `GET /admin/activity_checkImg/getwxacode_preserve` | `ea9d954d127d0853adc204193faee137bc9dcd80a5c802df77c6f13eea17fca2` | if (!activityId) return; | `src/views/activityLive/sign.vue#L235` |
| `constant__activity__sign__c003__check_list` | getSignList | `GET /admin/activity_user/check_list` | `432bd8416e0e0b86563fc508b1c081b874a70c39945f10aae3700d2d463ce88b` | - | `src/views/activityLive/sign.vue#L244-L247` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `constant__activity__sign__c001__getDataByType` | `data.checkTime` | `checkTime` | 是 | - | `src/views/activityLive/components/signScroll.vue#L93` |
| `constant__activity__sign__c001__getDataByType` | `data.checkUserList` | `checkUserList` | 是 | - | `src/views/activityLive/components/signScroll.vue#L95` |
| `constant__activity__sign__c002__activityWxCode` | `data.activityWxacode` | `activityWxacode` | 是 | - | `src/views/activityLive/sign.vue#L238` |

## 六、共享组件与跨页跳转


## 七、副作用与异常边界

- **[timer_poll]** `Timer:setInterval(3000ms) signScroll.getSignList`：activated 中通过 pollingMethod 注册 3 秒轮询（外层 setInterval 3000ms + 内层 setTimeout 0），每轮请求 /admin/activityLive/getDataByType 拉增量签到；轮询前先 clearInterval 旧定时器，避免重复堆叠。（`src/views/activityLive/components/signScroll.vue#L66-L80`, `src/views/activityLive/components/signScroll.vue#L194-L203`）
- **[timer_poll]** `Timer:setInterval(18ms) 滚动位移动画`：signScroll() 用 18ms 定时器把 scrollStyle 的 translateY 每次加 1.5px，累计超过 150px 时归零并调用 repeatSignScroll() 轮换滚动数据（新数据插入、旧数据回收、unique 去重）。（`src/views/activityLive/components/signScroll.vue#L123-L167`）
- **[vuex_write]** `Vuex:chamberInfo.activityLiveCheckTime`：每次轮询成功后 commit('ACTIVITY_LIVE_CHECK_TIME', res.checkTime)，把后端返回的上一次签到时间写成下一轮请求的 checkTime 增量游标；该值通过 mapGetters(['activityLiveCheckTime']) 读回组件。（`src/views/activityLive/components/signScroll.vue#L35-L36`, `src/views/activityLive/components/signScroll.vue#L88-L93`, `src/store/getters.js#L43`, `src/store/modules/chamberInfo.js#L149-L150`）

- **边界/异常**：localStorage 中没有 activityId（未从活动详情页进入大屏） → getActivityCode 的 if (!activityId) return 直接返回：不发二维码请求、也不提示，二维码区 img 的 src 为空；check_list 与 getDataByType 仍会照常发出（activityId 是本地读到的空值）。（`src/views/activityLive/sign.vue#L204-L205`, `src/views/activityLive/sign.vue#L229-L230`）
- **边界/异常**：二维码接口返回 errno !== 0 → this.$message.warning(res.errmsg) 后 return，wxaCode 保持空字符串，二维码区显示空白图片；页面其余部分不受影响。（`src/views/activityLive/sign.vue#L235-L239`）
- **边界/异常**：/admin/activity_user/check_list 返回 errno !== 0 或 data 为空 → if (res.errno === 0) 分支不成立：isRequestAfter 与 listData 都不更新，签到列表为空；子组件 sign-scroll 因 isRequestAfter 初值即为 true 仍会挂载并沿用初始化时的空 scrollList，滚动区初始为空（随后仍可能由子组件自身轮询的 checkUserList 填充）。（`src/views/activityLive/sign.vue#L243-L259`）
- **边界/异常**：轮询返回的 checkUserList 为空（这段时间没有新签到） → if (!checkList.length) return：不修改 scrollList、不启动滚动，只静默结束本轮；若首次轮询就为空，滚动动画在本轮不会启动，但只要之后某轮取到数据且 scrollList 仍为空，会补调用 signScroll() 启动动画。（`src/views/activityLive/components/signScroll.vue#L95-L113`）
- **边界/异常**：getDataByType 请求抛异常（断网、超时、4xx/5xx） → catch (e) {} 只吞掉该次 rejection（源码不再额外提示）；axios 响应拦截器在 reject 前已统一弹出「后台不能连接，请检查网络或联系协会易系统管理员」（401/556 走登录过期流程、COS 404 静默），因此并非完全无提示。本轮滚动列表不更新，下一轮 3 秒后继续重试。（`src/views/activityLive/components/signScroll.vue#L114-L114`）
- **边界/异常**：check_list / getwxacode_preserve 请求在网络层失败（断网、超时、HTTP 非 2xx） → 两条请求链（activityWxCode(params).then(...)、this.$http.get('/activity_user/check_list').then(...)）都没有 catch，rejection 无人接管而成为未处理的 Promise 拒绝；axios 响应拦截器已先统一提示连接失败（401/556 走登录过期流程），wxaCode 与 listData 保持空值。（`src/views/activityLive/sign.vue#L235-L239`, `src/views/activityLive/sign.vue#L243-L259`）
- **边界/异常**：大屏切到其它活动页（抽奖/表决/弹幕）导致 sign 被 keep-alive 停用 → deactivated 中 clearInterval(this.pollingTimer) 并 stopTimer() 停止两类定时器，轮询与滚动一起暂停；重新点击「签到」激活时 activated 再次启动轮询。离开 /activity 分组彻底销毁时 beforeDestroy 再清理一次，避免定时器泄漏。（`src/views/activityLive/components/signScroll.vue#L205-L215`）
- **边界/异常**：父组件 created 的 check_list 结果与子组件初始 scrollList 的时序 → 子组件在父组件请求返回前就已被创建（isRequestAfter 初值 true），其 data() 中 scrollList: this.list.slice() 拷贝到的是空数组；父组件 listData 随后的赋值不会同步到子组件的 scrollList（data 只初始化一次）。因此「最新签到」滚动区内容实际完全由 sign-scroll 自身轮询的 checkUserList 驱动，listData 在本页不参与任何可见渲染（顶部统计卡被 v-if="false" 关闭）。（`src/views/activityLive/sign.vue#L32-L32`, `src/views/activityLive/sign.vue#L216-L218`, `src/views/activityLive/components/signScroll.vue#L38-L51`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：本页唯一的数据刷新链路（/admin/activityLive/getDataByType）挂在折叠子组件 sign-scroll 的 activated 钩子上，属于 keep-alive 生命周期钩子；其能否触发取决于父级布局是否用 <keep-alive exclude="winList,raffleing,raffle,message"> 缓存 sign（当前未排除，首次挂载即触发一次）。（`src/views/activityLive/index.vue#L9-L11`, `src/views/activityLive/components/signScroll.vue#L194-L203`）
- **[other]**（`refId=None`）：sign.vue 与 signScroll.vue 的模板中不存在任何 @click / @change / @submit 等事件绑定（唯一动态行为是定时器驱动的轮询与位移动画），因此本页 userFlows 为空数组是源码事实，而非漏写交互流。（`src/views/activityLive/sign.vue#L1-L38`, `src/views/activityLive/components/signScroll.vue#L1-L20`）
