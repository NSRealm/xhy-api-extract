# `/activity/message` — message

- **`pageId`**：`constant__activity__message` · **菜单域**：`constant` · **路由类型**：`page` · **复杂度**：`SIMPLE_CRUD`
- **入口组件**：`src/views/activityLive/message.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L237-L245`

## 一、页面概览

「实时互动墙」弹幕子页（/activity/message，constantRouterMap 下 /activity 的子路由），以 created 启动的 3 秒轮询调用 /admin/activityLive/getDataByType（type=2）取最新弹幕，把新消息 unescape 后 unshift 进 newList，再插入滚动列表；随后用 20ms 步进 1px 的 transform 位移做向上无缝滚动，消息不足 1.5 屏时自动复制列表补齐。页面没有任何 @click 类模板触发器，全部行为是自动轮询 + 自动滚动动画。菜单层面父级 /activity 声明 meta.hidden: true 使整组不出现在左侧导航，可从活动现场布局的「弹幕」图标进入或登录后直达 URL；接口受 Token 鉴权保护，组件销毁时清理两个定时器。

## 二、四层权限与入口约束

- **访问入口**：在活动现场布局 /activity 中先点开右侧悬浮导航（show 初值 false，收起时只剩箭头开关），再点击「弹幕」悬浮图标，activityType('message') 执行 $router.push({path: '/activity/message'}) 进入；也可在已登录状态下直接访问 /activity/message。左侧导航不提供入口（父级 /activity 静态 meta.hidden: true）。
- **URL 参数**：无路由 query/params：活动 ID 由 getActivityId() 从 localStorage.activityId 读取（message.vue 模块加载时缓存到 activityId 变量），弹幕类型固定传 type=2

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`False`（路径：`None`） · 静态隐藏：`False`
- 本路由自身在 constantRouterMap 中未声明 hidden（src/router/index.js#L237-L245 只有 title / icon）
- 父级 /activity 静态声明 meta.hidden: true（src/router/index.js#L183-L190）：navbar 的 displayedRoutes 先按 !item.meta.hidden 过滤父级（src/components/navbar/index.vue#L55-L58），visibleMenuEntries 也在 parent.meta?.hidden 时跳过整组（src/utils/commonMenu.js#L75-L78），因此 /activity/message 与同组子页都不出现在左侧导航
- 本路由不属于后端 res.path 动态菜单计算范围（routerMapKind=constantRouterMap），左侧菜单显隐不随后端菜单接口返回结果变化

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- requiresLogin=true 且 isWhiteList=false：本路由不在 whiteList（['/printf','/certAutoForNode','/member-view-iframe','/audit-user-iframe','/subFormList']，src/permission.js#L135）内；缺少 shId / adminId / Authorization 时 beforeEach 重定向至 /login（src/permission.js#L160-L168）
- 登录后 loadChamberRoutes 把动态路由全量 addRoutes 注册（src/permission.js#L100-L117），beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截（src/permission.js#L170-L178）；本路由无 meta.adminPerm，后端菜单路径只影响左侧菜单显隐、不影响 URL 直达

### 2.3 页内控件门控（`uiElementGuards`）
- 页面没有按钮级 v-if / :disabled 守卫（契约 inlineTemplateGuards 为空）：标题「实时互动墙」与「实时更新中」状态块无条件渲染
- 消息卡片中职务标签仅在 v-if="item.userJob" 成立时显示
- 消息图片容器仅在 v-if="item.messageImg" 成立时显示
- 头像 :src="showImage(item.userImg) || userAvatar"：userImg 不含 http 时 showImage 返回空串，回退到默认头像 @/assets/activity-live/avatar.png
- 滚动位移由 div.msg-box 的 :style="scrollStyle" 动态写入 transform: translate(0px,-Npx)
- 页面无空列表占位：scrollList 为空时消息区域为空白，仅保留标题与状态块

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：1 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接调用 1 条 xhy-api 后端接口 /admin/activityLive/getDataByType（GET，参数 shId / activityId / type），该接口契约的 authLevelsObserved 为 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager，需携带 Bearer Token；全局 Axios 自动注入 shId / branchId 并附加 MD5 签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 调用 pollingMethod(this.getMsgList)：方法内先把模块级 pollingTimer 置 null 再 clearInterval(pollingTimer)（此时清的是 null，既有定时器 id 已丢失、不会被真正清理），随后立即执行一次 getMsgList，再由 setInterval 每 3000ms（回调内再 setTimeout 0）重复调用 getMsgList，轮询 GET /admin/activityLive/getDataByType 拉取 type=2 的弹幕数据。（覆盖 `callId`: constant__activity__message__c001__getDataByType）；结果：首次响应成功后：res.data 非空则逐条 unescape(userName)、filter 后 unshift 进 newList 并调用 wMsgDate() 入队显示；res.data 为空数组时清空 scrollList 并 return；res.errno !== 0 时 $message.warning(res.errmsg) 并放弃本次数据。 （证据：`src/views/activityLive/message.vue#L71-L73`, `src/views/activityLive/message.vue#L94-L105`, `src/views/activityLive/message.vue#L177-L205`）
2. **[mounted]** 条件：无条件（延时 50ms 后判断 scrollList.length 是否非空） → mounted 延时 50ms，若 scrollList 非空则调用 getItemH() 测量每条消息卡片高度（item[i].clientHeight + margin）并在总高 sum < scrollH * 1.5 时复制整个列表补足，随后 scroll() 用 20ms 步进 1px 的 setInterval 写入 transform 位移实现向上无缝滚动。；结果：弹幕墙开始自动向上滚动；位移超过首条消息高度（startDis > this.disArr[0]）时调用 repeatSignScroll()：把首条移出到 oldList，newList 为空时从 oldList 取回一条补到队尾形成循环，newList 非空时按 disArr 累计高度在 sum >= scrollH * 1.5 的索引处插入 newList 首条。若 mounted 时列表仍为空，则由首屏响应触发的 wMsgDate() 在 scrollList 为空时 push newList 并延时 50ms 启动 getItemH / scroll。 （证据：`src/views/activityLive/message.vue#L75-L82`, `src/views/activityLive/message.vue#L114-L148`, `src/views/activityLive/message.vue#L150-L175`, `src/views/activityLive/message.vue#L207-L215`）

## 四、用户核心交互流

无独立用户交互流（纯重定向、共享布局壳层或只读页面）。

## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `constant__activity__message__c001__getDataByType` | getMsgList | `GET /admin/activityLive/getDataByType` | `815172ec15d2c83de144cc0fd2f5b96b00ccd07768de67185ff9a7ec7f221682` | - | `src/views/activityLive/message.vue#L179-L183` |

## 六、共享组件与跨页跳转


## 七、副作用与异常边界

- **[timer_poll]** `setInterval(getMsgList, 3000ms)`：pollingMethod 在 created 中建立 3 秒弹幕轮询定时器并存入模块级变量 pollingTimer（方法内先把 pollingTimer 置 null 再 clearInterval，实际清的是 null，重入时旧定时器不会被清理）；每次轮询请求 /admin/activityLive/getDataByType（type=2）。（`src/views/activityLive/message.vue#L51`, `src/views/activityLive/message.vue#L94-L105`）
- **[timer_poll]** `setInterval(scroll, 20ms)`：scroll() 建立每 20ms 位移 1px 的滚动定时器并保存到 this.time，反复覆盖 scrollStyle 的 transform；beforeDestroy 中与 pollingTimer 一起 clearInterval 清理。（`src/views/activityLive/message.vue#L137-L148`, `src/views/activityLive/message.vue#L84-L90`）

- **边界/异常**：/admin/activityLive/getDataByType 返回 res.errno !== 0 → $message.warning(res.errmsg) 后 return，本次响应不进入滚动列表，下一个 3 秒轮询周期继续请求。（`src/views/activityLive/message.vue#L184`）
- **边界/异常**：接口返回 res.data 为空（null / 空数组，代码按 res?.data || [] 处理后 length 为 0） → 若 scrollList 已有内容则整体清空并 return，消息墙回到空白；newList 不做任何追加。注意清空只置空列表、未停 scroll() 的 20ms 定时器：下一次位移超过旧 disArr[0] 时 repeatSignScroll 对空列表 shift() 得到 undefined，执行 item.state = -1 会抛 TypeError（定时器内未捕获、按周期重复）；若之后再有新数据，wMsgDate 会再调用 scroll() 新建定时器并覆盖 this.time，旧定时器无法被清理。（`src/views/activityLive/message.vue#L186-L193`, `src/views/activityLive/message.vue#L137-L148`, `src/views/activityLive/message.vue#L150-L175`）
- **边界/异常**：请求异常（网络错误、超时等） → getMsgList 的 try/catch 为空 catch (e) {}，异常在页面侧被静默吞掉；但全局 axios 响应拦截器对非 401/556 会先弹「后台不能连接，请检查网络或联系协会易系统管理员」再 reject，401/556 走 handleSessionExpiration（清会话、提示「登录过期，请重新登录！」、1 秒后跳 /login），并非完全无提示；后续靠下一个 3 秒轮询周期自行恢复。（`src/views/activityLive/message.vue#L177-L205`, `src/plugins/axios.js#L78-L128`, `src/plugins/axios.js#L172-L196`）
- **边界/异常**：已加载消息总高度 sum < scrollH * 1.5（消息不足 1.5 屏） → getItemH 把 scrollList 复制一份（副本标记 isNeedDel = true）追加到列表末尾并通过 $nextTick 递归重算，同一条消息可能在滚动区重复出现多次以撑满屏幕。（`src/views/activityLive/message.vue#L124-L133`）
- **边界/异常**：离开 /activity/message 或切换到其他活动现场子页 → beforeDestroy 清理 pollingTimer 与 this.time 两个定时器；布局 keep-alive 的 exclude 含 message（src/views/activityLive/index.vue#L9），再次进入会重新 created 并重建轮询。（`src/views/activityLive/message.vue#L84-L90`, `src/views/activityLive/index.vue#L9-L11`）
- **边界/异常**：wMsgDate 被调用时 scrollList 已非空（滚动已启动） → wMsgDate 首行 if (this.scrollList.length) return 直接返回，新消息只留在 newList，等 repeatSignScroll 触发时按 disArr 累计高度（sum >= scrollH * 1.5 的列表索引）插入滚动列表，而不是按当前滚动位置。（`src/views/activityLive/message.vue#L207-L215`, `src/views/activityLive/message.vue#L162-L174`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：新弹幕最终插入滚动列表的位置由运行时测量的 disArr 累计高度（sum >= this.scrollH * 1.5 时 splice(i, 0, ...)）决定，且只在 scrollList 为空时才整体入队，静态无法确定某条消息出现在第几条之后。（`src/views/activityLive/message.vue#L162-L174`, `src/views/activityLive/message.vue#L207-L215`）
