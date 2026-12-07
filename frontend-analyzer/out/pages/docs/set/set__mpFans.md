# `/set/mpFans` — 设置管理 > 公众号粉丝列表

- **`pageId`**：`set__mpFans` · **菜单域**：`set` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/set/gzhSet/mpFans.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3774-L3782`

## 一、页面概览

「公众号粉丝列表」页（/set/mpFans）位于「设置管理 -> 公众号粉丝列表」，用于查看指定公众号的关注粉丝：顶部展示「当前公众号：{{ nickName }}」与「粉丝数量：{{ total }}」，表格分页展示微信头像、微信昵称与关注时间，并提供「群发消息」「返回」。公众号身份通过路由 query 传入（id=appId、name=昵称）；源码中没有来自其它页面的可用入口——公众号授权页 src/views/set/auth.vue 的「粉丝列表」按钮已在模板第 50 行注释掉，goFansList 成为无 UI 绑定的死方法，页内常驻 tmpMsg 弹窗的「粉丝列表」按钮 goMpFans 则是携带新 query 自跳转到本页。左侧菜单显隐由后端 res.path 动态重算，但不限制已登录管理员通过 URL 直达。首屏 created 读取 query 后调用 /admin/api/fansList 拉取粉丝，同时检查 localStorage.openTmpMsg 以便在 500ms 后自动弹出共享组件 tmpMsg 的群发消息面板。

## 二、四层权限与入口约束

- **访问入口**：左侧导航「设置管理 -> 公众号粉丝列表」可进入 /set/mpFans（该路由静态声明 hidden: true，仅当后端 res.path 下发 /set/mpFans 时菜单才显示）；源码中唯一指向本页的跳转是页内常驻共享组件 tmpMsg 的「粉丝列表」按钮 goMpFans（push {path: '/set/mpFans', query: {id: this.appId, name: this.appName}}，appId/appName 来自组件自身 getMpInfo 取到的 type===2 服务号），属于同一路由自跳转；公众号授权页 src/views/set/auth.vue 的 goFansList 方法虽在（push {path: '/set/mpFans', query: {id: row.appId, name: row.nickname}}），但模板第 50 行对应「粉丝列表」按钮已被注释、当前无 UI 入口；也可由已登录管理员在地址栏直接带 query 访问。
- **URL 参数**：id=公众号 appId（读取自 this.$route.query.id，缺省为 ''，直接作为 /admin/api/fansList 的 appId 参数）；name=公众号昵称（读取自 this.$route.query.name），只用于顶部「当前公众号」展示，不参与任何请求参数

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/set/mpFans`） · 静态隐藏：`True`
- 静态路由表在 asyncRouterMap 内声明了 meta.hidden: true，但没有配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内（hardcodedHiddenOverrides 为空）
- 运行时由 permission.js 第 42–44 行重算 child.meta.hidden：本路由 meta.adminPerm 为空，因此走 !checkPathExistence(role, route[i].path, path) 分支，按后端返回的 res.path 是否包含 /set/mpFans 计算——后端下发该路径时左侧菜单显示，未下发时隐藏（静态 hidden: true 会被这行覆盖）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 的 whiteList（仅 /printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）内，requiresLogin 为真：缺少 shId / adminId / Authorization 时 beforeEach 直接 next 到 /login
- 登录并拿到后端下发的路由后，getAddRoute 计算 hidden 完毕即 router.addRoutes 全量注册动态路由；beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截（本路由无 meta.adminPerm、无物理路由裁剪），后端菜单是否下发该路径只影响左侧菜单显隐，不构成对 URL 直达的拦截

### 2.3 页内控件门控（`uiElementGuards`）
- 模板无 v-if / v-show / :disabled 条件守卫（inlineTemplateGuards 为空）：「群发消息」「返回」按钮、表格与分页组件恒显示
- 共享组件 tmpMsg 通过 :tmpMsg="tmpMsg" 接收本页 data 中的对象（初值 {vis: false, type: 1}），其弹窗在组件模板内用 v-if="tmpMsg.vis" / :visible.sync="tmpMsg.vis" 渲染：只有点击「群发消息」（sendAll 置 vis=true、type=1）或 created 命中 localStorage.openTmpMsg 时才会打开
- 分页每页条数选项来自全局混入 commonMixins 的 pageSizeArrayMixin（[10, 20, 50, 100]，本页未声明局部 mixins，靠 main.js 的 Vue.mixin(commonMixins) 全局注入）
- 顶部「当前公众号」「粉丝数量」直接渲染 nickName / total，无空值兜底文案

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：1 · 观测鉴权级别：`allowlist`
- 说明：本页唯一后端接口 /admin/api/fansList 在后端契约中命中的 authLevelsObserved 为 allowlist，即该路由按白名单放行、不落在 Spring Security AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 的 Bearer Token 校验链上；前端仍由全局 Axios 自动注入 shId / branchId 公共参数并附加 MD5 sign + signTimeStamp 签名，页面访问本身受登录态路由守卫约束。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 中先解构 this.$route.query，把 this.appId 置为 query.id || ''、this.nickName 置为 query.name（纯本地赋值，不发包）。；结果：确定本次要查询的公众号 appId 与顶部展示的公众号昵称；query 缺省时 appId 为空字符串。 （证据：`src/views/set/gzhSet/mpFans.vue#L71-L74`, `src/views/set/gzhSet/mpFans.vue#L54-L69`）
2. **[created]** 条件：仅在 localStorage.getItem('openTmpMsg') 为真值时 → 注册一个 500ms 的 setTimeout：到期后把 this.tmpMsg.vis 置 true、this.tmpMsg.type 置为 localStorage.getItem('openTmpMsg') * 1，并随即 localStorage.removeItem('openTmpMsg') 清除标记。；结果：进入页面约 500ms 后自动弹出 tmpMsg 群发消息面板并消费掉 localStorage 标记；标记不存在时该定时器不注册，弹窗保持关闭。 （证据：`src/views/set/gzhSet/mpFans.vue#L76-L82`）
3. **[created]** 条件：无条件（在 localStorage 判断之后同步发起） → 调用 this.getFansList()：以 {appId: this.appId, page: this.page, size: this.size} 请求 mpFansList（GET /admin/api/fansList），本页 created 内只有这一个接口请求；随后渲染并挂载常驻子组件 tmpMsg，其自身 async created 会 await getMpInfo（GET /admin/api/getMpInfo）按 type===2 取服务号 appId/appName，属组件内部调用、不计入本页 apiCalls（发生在 getFansList 发起之后）。（覆盖 `callId`: set__mpFans__c001__mpFansList）；结果：res.errno !== 0 时提示 res.errmsg 且不覆盖数据；成功时 this.total = res.data.total || 0、this.fansList = res.data.fans || []，表格与「粉丝数量」渲染首屏数据。 （证据：`src/views/set/gzhSet/mpFans.vue#L84`, `src/views/set/gzhSet/mpFans.vue#L88-L99`, `src/components/tmpMsg/tmpMsg.vue#L236-L241`）

## 四、用户核心交互流

### 打开群发消息面板（`flow_open_send_all_panel`）
- **触发入口**：`群发消息` / `@click="sendAll"`（`src/views/set/gzhSet/mpFans.vue#L9`, `src/views/set/gzhSet/mpFans.vue#L114-L117`）
- **前置条件**：「群发消息」按钮无 v-if / :disabled 守卫，恒定可点击；页面只负责置位 tmpMsg.vis 与 tmpMsg.type，公众号是否已授权等前置校验在子组件 tmpMsg 内部完成
  1. 条件：无条件 → 调用 sendAll()：把 this.tmpMsg.vis 置 true、this.tmpMsg.type 置 1（该函数虽声明为 async，但体内没有任何 await 或异步调用，仅同步切换本地状态）。 → 结果：共享组件 tmpMsg 的弹窗打开，进入「群发消息」流程；本页自身不发任何请求。 （`src/views/set/gzhSet/mpFans.vue#L9`, `src/views/set/gzhSet/mpFans.vue#L114-L117`, `src/views/set/gzhSet/mpFans.vue#L38`）

### 翻页与切换每页条数刷新粉丝列表（`flow_fans_pagination`）
- **触发入口**：`分页器（页码 / 每页条数）` / `@current-change="handleCurrentChange" / @size-change="handleSizeChange"`（`src/views/set/gzhSet/mpFans.vue#L33-L36`, `src/views/set/gzhSet/mpFans.vue#L101-L107`）
- **前置条件**：page / size 由 :current-page.sync="page" 与 :page-size.sync="size" 先行同步，再触发对应事件
  1. 条件：无条件 → handleCurrentChange() / handleSizeChange() 被调用（两个方法均不接收事件参数、也不向 getFansList 传参），直接再调用 getFansList()，由后者读取已被 .sync 回写的 this.page / this.size 组包请求 mpFansList（GET /admin/api/fansList）。（`callId`: set__mpFans__c001__mpFansList） → 结果：表格按新的页码/条数重新渲染，序号列用 (page - 1) * size + scope.$index + 1 重新计算，顶部「粉丝数量」同步为 total。 （`src/views/set/gzhSet/mpFans.vue#L33-L36`, `src/views/set/gzhSet/mpFans.vue#L101-L107`, `src/views/set/gzhSet/mpFans.vue#L88-L99`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnParentPage"`（`src/views/set/gzhSet/mpFans.vue#L10`, `src/views/set/gzhSet/mpFans.vue#L109-L112`）
  1. 条件：无条件 → 调用 returnParentPage()：先 this.$closeTagView() 关闭当前标签页，再 this.$router.go(-1) 返回/回退到上一页。 → 结果：回退到进入本页前的历史路由：从菜单/直链进入时回到来源页（如「公众号授权」页 /set/Auth 或其它页）；经 tmpMsg 的「粉丝列表」按钮自跳转进入时，回到同一路由的上一份 history 记录（auth.vue 的 goFansList 因按钮已注释、并非可用上游入口）。 （`src/views/set/gzhSet/mpFans.vue#L10`, `src/views/set/gzhSet/mpFans.vue#L109-L112`, `src/views/set/auth.vue#L277-L285`, `src/views/set/auth.vue#L50`, `src/components/tmpMsg/tmpMsg.vue#L301-L311`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `set__mpFans__c001__mpFansList` | getFansList | `GET /admin/api/fansList` | `520dd792e09edf235bce98d2ff60909081f1587f853c98e5cf4fac404b58514d` | - | `src/views/set/gzhSet/mpFans.vue#L89-L93` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `set__mpFans__c001__mpFansList` | `data.total` | `total` | 是 | - | `src/views/set/gzhSet/mpFans.vue#L96` |
| `set__mpFans__c001__mpFansList` | `data.fans` | `fans` | 是 | - | `src/views/set/gzhSet/mpFans.vue#L97` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__tmpMsg__tmpMsg`（`src/components/tmpMsg/tmpMsg.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/set/gzhSet/mpFans.vue#L111`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__tmpMsg__tmpMsg`：页面常驻挂载共享组件 tmpMsg（:tmpMsg="tmpMsg"），由其承担群发消息面板的渲染与发送；「群发消息」按钮与 created 的 localStorage.openTmpMsg 分支都只是把 tmpMsg.vis 置 true 打开它，组件内部的 getMpInfo（组件挂载时其 created 即发起）与 sendTmpMsg（面板内「发 送」触发）等接口由组件自身发起；组件内「粉丝列表」按钮 goMpFans 还会 push 到 /set/mpFans（带新 appId/name query），即本页自身路由的自跳转。（`src/views/set/gzhSet/mpFans.vue#L38`, `src/views/set/gzhSet/mpFans.vue#L114-L117`）
- **[storage_write]** `localStorage:openTmpMsg`：created 先读取 localStorage.openTmpMsg 判断是否自动弹窗，命中后在 500ms 定时器里读取其数值作为 tmpMsg.type，并调用 localStorage.removeItem('openTmpMsg') 清除标记（本页只读 + 删除，不写入该键）。（`src/views/set/gzhSet/mpFans.vue#L76-L82`）
- **[route_navigation]** `this.$router.go(-1)（返回/回退上一页）`：「返回」按钮触发 returnParentPage()：先 this.$closeTagView() 关闭当前标签，再 go(-1) 回退一页。（`src/views/set/gzhSet/mpFans.vue#L109-L112`）

- **边界/异常**：GET /admin/api/fansList 返回 res.errno !== 0 → getFansList 直接 return this.$message.warning(res.errmsg)，不执行 total / fansList 赋值，表格与「粉丝数量」保持原值（首屏即为空列表、0）。（`src/views/set/gzhSet/mpFans.vue#L88-L99`）
- **边界/异常**：进入页面时未携带 query.id（appId 为空字符串） → 页面不做前置校验，仍以 appId: '' 发起 /admin/api/fansList，粉丝数量与列表取决于后端返回；顶部「当前公众号」同样因 query.name 缺失而显示为空。（`src/views/set/gzhSet/mpFans.vue#L71-L74`, `src/views/set/gzhSet/mpFans.vue#L88-L93`）
- **边界/异常**：localStorage 中没有 openTmpMsg 标记 → created 不注册 setTimeout，tmpMsg 弹窗保持关闭；由于全量前端源码中除本页的读取/removeItem 外没有任何写入 openTmpMsg 的位置，该自动弹窗分支实际上只能依赖外部/历史遗留写入才会命中。（`src/views/set/gzhSet/mpFans.vue#L76-L82`）
- **边界/异常**：handleCurrentChange / handleSizeChange 被调用 → 两个方法都不接收事件参数，直接用 this.page / this.size 组包，不做页码边界修正；分页组件回写 page/size 依赖 .sync 修饰符，若事件先于同步触发则可能仍用旧值请求。（`src/views/set/gzhSet/mpFans.vue#L33-L36`, `src/views/set/gzhSet/mpFans.vue#L101-L107`）
- **边界/异常**：sendAll() 被快速重复点击 → 没有 :disabled 或请求中状态防护，但函数体仅重复置 tmpMsg.vis=true、tmpMsg.type=1，不产生额外网络请求或脏数据。（`src/views/set/gzhSet/mpFans.vue#L114-L117`）
- **边界/异常**：GET /admin/api/fansList 在网络或 HTTP 层失败（http.get 的 Promise reject） → 全局 axios 响应拦截器先弹出「后台不能连接，请检查网络或联系协会易系统管理员」错误提示；getFansList 的 .then 不会执行，且本页未挂 .catch，rejection 未被页面捕获（控制台出现未处理的 Promise rejection），total / fansList 保持原值。（`src/plugins/axios.js#L177-L195`, `src/views/set/gzhSet/mpFans.vue#L88-L99`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：群发消息的全部业务逻辑封装在共享组件 comp__components__tmpMsg__tmpMsg 内（组件契约收录 getMpInfo、sendTmpMsg 两条 apiCall，以及自有 sendAll / goMpFans 方法；此外 querySearchAsync 通过局部变量 api = pathType === 1 ? activityList : getNewList 动态调用活动/新闻列表接口检索选项，该调用点未被组件契约 apiCalls 收录），其内部表单校验、发送成功提示与跳转细节未展开在本页入口切片内。（`src/views/set/gzhSet/mpFans.vue#L38`, `src/views/set/gzhSet/mpFans.vue#L114-L117`, `src/components/tmpMsg/tmpMsg.vue#L155-L158`, `src/components/tmpMsg/tmpMsg.vue#L244-L261`）
- **[runtime_dependent]**（`refId=None`）：created 中 tmpMsg.type 由 localStorage.getItem('openTmpMsg') * 1 决定（组件内取值语义为 1=通知模板、2=缴费模板；通知模板下再由 pathType 决定跳活动还是新闻），具体打开哪个模板取决于该数值，属运行时依赖，本页切片无法确定。（`src/views/set/gzhSet/mpFans.vue#L76-L82`）
