# `/notice/sendNotice` — 消息通知 > 发送通知

- **`pageId`**：`notice__sendNotice` · **菜单域**：`notice` · **路由类型**：`page` · **复杂度**：`SIMPLE_CRUD`
- **入口组件**：`src/views/notice/sendNotice.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L829-L836`

## 一、页面概览

「发送通知」页（/notice/sendNotice）位于「消息通知 -> 发送通知」，是消息发送体系的纯入口分流页：把 10 个消息类型入口以卡片网格渲染，点击任一卡片由 noticeTo(item) 按 url 决定是携带 msgType 跳到 /notice/msgSend，还是直接跳到对应业务模块页。页面没有任何后端接口调用（apiCalls 为 0），卡片数据全部来自组件 data 内硬编码的 sendList 数组，created() 为空实现。左侧菜单显隐由后端返回的菜单路径在 permission.js 中运行时重算，只影响导航展示；已登录管理员可直接通过 URL 打开本页。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「消息通知 -> 发送通知」进入 /notice/sendNotice；页内卡片点击后分别跳转到 /notice/msgSend?msgType=（回执消息 3、缴费通知 5、认领通知 6、短信通知 7、密码通知 8）以及 /new/NewsEvents、/activitySet/ChamberActivity、/activitySet/voteList、/activitySet/questionList、/user/remind。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/notice/sendNotice`） · 静态隐藏：`False`
- 路由表仅声明 meta.title='发送通知'，未设置 hidden 与 meta.adminPerm（staticHidden: false）
- 左侧菜单显隐由 permission.js 第 42–44 行在 getAddRoute 中按后端返回的 res.path 与本地路由 path 比对重算 child.meta.hidden：后端返回该路径时左侧菜单显示，未返回时隐藏；该计算只作用于左侧导航展示，不影响路由注册与 URL 访问

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 permission.js 第 135 行的 whiteList（/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）范围内；缺少 shId / adminId / authorization 时 beforeEach 统一 next({path:'/login'})
- 登录后由 loadChamberRoutes 经 getAddRoute 计算 meta.hidden 并 router.addRoutes 全量注册动态路由，beforeEach 只校验登录态与 to.matched[].meta.adminPerm；本路由未配置 meta.adminPerm，因此已登录管理员可直接通过地址栏打开 /notice/sendNotice

### 2.3 页内控件门控（`uiElementGuards`）
- 入口卡片由 v-for="item in sendList" 渲染共 10 项，整块 div.box-card 绑定 @click='noticeTo(item)'，没有任何禁用态或级别判断
- 卡片底纹 :class="item.name=='公告通知'?'noneDiv':''" 依赖名称为「公告通知」的条目，而 sendList 中并不存在该名称，红色底纹分支恒不生效（遗留样式）
- 消息类型图标由 :class="item.icon" 绑定，前缀 icon-shy 为项目图标字体；模板中不存在任何权限型 v-if

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created() 是空实现，页面不发起任何请求；卡片数据直接取自 data() 返回的硬编码常量 sendList（10 项，每项含 name / url / icon，其中跳 /notice/msgSend 的 5 项另带 msgType）。；结果：首屏直接渲染 10 个消息类型入口卡片，无网络依赖，不需要 loading 或空态处理。 （证据：`src/views/notice/sendNotice.vue#L17-L68`, `src/views/notice/sendNotice.vue#L72-L74`）

## 四、用户核心交互流

### 点击消息类型入口卡片跳转（`flow_click_entry`）
- **触发入口**：`{{ item.name }}（回执消息 / 新闻通知 / 活动通知 / 投票通知 / 问卷通知 / 认领通知 / 缴费通知 / 生日祝福 / 短信通知 / 密码通知）` / `@click='noticeTo(item)'`（`src/views/notice/sendNotice.vue#L4-L9`）
- **前置条件**：卡片对全部已登录管理员可见，无权限与状态前置判断；sendList 中所有条目 url 均非空（空 url 会被短路，不发生跳转）
  1. 条件：url === '/notice/msgSend'（回执消息/缴费通知/认领通知/短信通知/密码通知 5 张卡片） → 执行 this.$router.push({ path: url, query: { msgType: item.msgType } })，把硬编码的 msgType（3/5/6/7/8）作为 query 传给消息发送页，随后 return 结束方法。 → 结果：进入 /notice/msgSend 并携带 msgType，消息发送页 created 解析 query.msgType 后，由类型表（messageTypes.js 的 layout / channels）决定表单形态与发送通道。 （`src/views/notice/sendNotice.vue#L77-L89`）
  2. 条件：url !== '/notice/msgSend' 且 url 非空（新闻通知/活动通知/投票通知/问卷通知/生日祝福） → 执行 url && this.$router.push({ path: url })，不带任何 query，直接跳到业务模块页（/new/NewsEvents、/activitySet/ChamberActivity、/activitySet/voteList、/activitySet/questionList、/user/remind）。 → 结果：跳转到对应业务列表页，由目标页自行决定后续的通知发送入口。 （`src/views/notice/sendNotice.vue#L91-L93`）


## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `url`（参数：msgType，`src/views/notice/sendNotice.vue#L81-L86`）
  - `push` → `url`（参数：无，`src/views/notice/sendNotice.vue#L91-L93`）

## 七、副作用与异常边界

- **[route_navigation]** `/notice/msgSend（携带 query.msgType）`：noticeTo 对 url 为 /notice/msgSend 的 5 个入口统一走 $router.push({path, query:{msgType}})，是页面跳转而非新窗口打开。（`src/views/notice/sendNotice.vue#L80-L89`）
- **[route_navigation]** `item.url（/new/NewsEvents 等 5 个硬编码业务路径）`：其余入口通过 url && this.$router.push({path: url}) 直接跳转，不带 query。（`src/views/notice/sendNotice.vue#L91-L93`）

- **边界/异常**：sendList 中不存在 name 为「公告通知」的条目 → 模板 item.name=='公告通知'?'noneDiv':'' 恒为假，红色底纹这条分支永远不命中，属遗留样式死分支。（`src/views/notice/sendNotice.vue#L5`, `src/views/notice/sendNotice.vue#L19-L66`）
- **边界/异常**：某条入口 url 为空字符串 → 第二个分支 url && this.$router.push(...) 被短路，点击无反应、不报错；当前 sendList 全部条目 url 均非空，该判断属防御性代码。（`src/views/notice/sendNotice.vue#L91-L93`）
- **边界/异常**：目标业务模块未在当前协会开通（如未开通活动/投票模块） → getAddRoute 只按后端 res.path 重算 meta.hidden、不按后端菜单裁剪路由，loadChamberRoutes 会把本地 asyncRouterMap 全量 router.addRoutes 注册，因此 /notice/msgSend、/new/NewsEvents、/activitySet/ChamberActivity 等目标 push 本身都能命中路由；模块未开通体现为目标页自身的数据/权限不可用，而不是跳转不命中，本页也不做任何可访问性预判。（`src/views/notice/sendNotice.vue#L77-L93`, `src/permission.js#L100-L117`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：跳转目标全部是 data 中硬编码的 url，本页无接口、无权限判断，也不做可访问性预判；这些路径都在本地 asyncRouterMap 中且登录后经 router.addRoutes 全量注册，跳转本身可命中，但目标页能否正常使用取决于模块开通情况与目标页自身接口，无法在本页确定。（`src/views/notice/sendNotice.vue#L19-L66`）
