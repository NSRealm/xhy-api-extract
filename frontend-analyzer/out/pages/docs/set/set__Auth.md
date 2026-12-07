# `/set/Auth` — 设置管理 > 一键授权

- **`pageId`**：`set__Auth` · **菜单域**：`set` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/set/auth.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3748-L3755`

## 一、页面概览

「一键授权」页（/set/Auth，左侧菜单「设置管理 -> 一键授权」，组件 src/views/set/auth.vue）是协会后台的微信生态授权控制台：上半屏展示小程序授权状态与已授权公众号列表（名称、图标、类型、appId、授权时间），下半屏是企业微信「客户联系」接入的四步图文指引。左侧菜单显隐由后端 res.path 决定（permission.js 第 42–44 行重算 meta.hidden），但本路由既无 meta.adminPerm 也不在登录白名单内，登录后异步路由被全量 addRoutes 注册，URL 直达只按登录态拦截。created 阶段按源码顺序同步发起 4 个请求——/admin/api/auth/goto_auth_url、/admin/api/getAuthorizerInfo、/admin/api/getMpInfo、/admin/wechatWork/getWechatWork——完成首屏，「去授权」经 /admin/wechatWork/getTempAuthCodeUrl 取链接后 openWin 新窗口打开，「保存」经 /admin/wechatWork/updateContactSecret 提交客户联系密钥，「复制」把企业微信配置页面 URL 写入剪贴板。表格操作列「设置菜单」「搬运文章」分别跳转 set__gzhSet（/set/gzhSet）与 set__mpNew（/set/mpNew）；另有模板未绑定的 syncExternalUsers 方法与已被注释入口的 goFansList（/set/mpFans 粉丝列表），均属不可达死代码。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「设置管理 -> 一键授权」进入 /set/Auth（asyncRouterMap 中 /set 分组下的子路由，path 'Auth'、meta.title '一键授权'、component 为 src/views/set/auth），也已登录管理员直接输入 URL 访问。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/set/Auth`） · 静态隐藏：`False`
- 本路由在 asyncRouterMap 中静态声明（path 'Auth'、meta.title '一键授权'），未设置 meta.hidden、未配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内
- 左侧菜单显隐在运行时由 permission.js 第 42–44 行按后端返回的 res.path 重算：无 meta.adminPerm 的子路由取 child.meta.hidden = !checkPathExistence(role, route[i].path, path)，后端下发 /set/Auth 时左侧菜单显示、未下发时隐藏；该计算只影响左侧导航展示
- 因本路由没有 meta.adminPerm，不会进入 getCurrentAdminLevel() < child.meta.adminPerm 的写死权限分支，菜单显隐与当前管理员级别无关

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 登录白名单 whiteList 仅含 '/printf'、'/certAutoForNode'、'/member-view-iframe'、'/audit-user-iframe'、'/subFormList'，本路由不属于其中；缺少 shId / adminId / authorization 时 beforeEach 直接 next({path:'/login', query}) 重定向登录页
- 登录态就绪后由 loadChamberRoutes 拉取 ChamberDetail 并将异步路由全量 router.addRoutes 注册，beforeEach 只校验登录态与 to.matched 上的 meta.adminPerm，不依据后端菜单路径拦截地址栏直达——后端菜单路径只作用于左侧菜单显隐这一层
- 本路由 meta 仅有 title、没有 adminPerm，因此 getCurrentAdminLevel() < hardPermRoute.meta.adminPerm 时重定向 /dashboard/home 的强制权限分支不会命中本路由

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部小程序状态区整体包在 v-if="!loading" 内：内部 v-if="!minaAuth" 渲染「小程序尚未授权给协会易平台」+「去授权」，v-else 渲染「小程序已授权给协会易平台」+「重新授权」；两个授权按钮与红色提示各自由 v-if="minaUrl" 控制，minaUrl 为空时按钮与提示都不渲染
- 公众号列表区同样受 v-if="!loading" 控制：标题行右侧「去授权」链接由 v-if="mpUrl" 控制；el-table :data="list" 为空时显示 empty-text「暂无授权公众号，请点击上方‘去授权’按钮授权」
- 操作列使用 <template v-if="scope.row.authorized">：仅 authorized 为真的公众号行渲染「设置菜单」「搬运文章」；同模板中「粉丝列表」按钮在第 50 行被注释，不渲染
- 类型列文案由 scope.row.type === 1 ? '订阅号' : '服务号' 决定；图标列 img 由 v-if="scope.row.headImg" 控制
- 「企业微信使用步骤」区块（第 82–114 行）不受 loading 控制、恒显示；「去授权」「保存」「复制」三个按钮均无 v-if 与 :disabled 限制，只有「保存」在方法内部做空值校验
- 四张步骤图通过 :preview-src-list="wechatWork.stepImages" 与 :src="wechatWork.stepImages[0..3]" 渲染，图片地址为硬编码的 https://static.xiehuiyi.com/wechatWork/step_1..4.png

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：6 · 观测鉴权级别：`allowlist`, `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 7 个前端调用中 6 条匹配到 xhy-api 后端契约，鉴权为混合模式：`/admin/wechatWork/getWechatWork`、`/admin/wechatWork/getTempAuthCodeUrl`、`/admin/wechatWork/updateContactSecret` 三条需经 Spring Security AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份；`/admin/api/auth/goto_auth_url`、`/admin/api/getAuthorizerInfo`、`/admin/api/getMpInfo` 三条为 allowlist（后端 authLevel=public_ignore_path）放行；全局 Axios 封装仍自动注入 shId / branchId，并附加 sign + signTimeStamp 的 MD5 请求签名。第 7 条 `/admin/wechatWork/syncExternalUsers` 未匹配到后端契约（UNMATCHED_FRONTEND_ONLY / candidate），其鉴权无法从前端判定。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（首屏 created 内执行，与下一步 getAuthorizerInfo 在同一个 Promise.all 数组里按源码顺序同步发起、无 await 阻塞、异步并发完成） → 调用 requestAuthUrl()：内部 new Promise，立即以 id=this.$getShId() 发起 GET /admin/api/auth/goto_auth_url，成功后把 res.data.minaUrl、res.data.mpUrl 分别写入 data.minaUrl / data.mpUrl；errno !== 0 时 $message.warning(res.errmsg)，catch 分支同样 resolve。（覆盖 `callId`: set__Auth__c005__getAuthUrl）；结果：data.minaUrl 与 data.mpUrl 被填充，决定小程序区与公众号区「去授权 / 重新授权」直链及红色时限提示是否渲染（v-if="minaUrl" / v-if="mpUrl"）。 （证据：`src/views/set/auth.vue#L158-L161`, `src/views/set/auth.vue#L215-L229`, `src/views/set/auth.vue#L221-L223`）
2. **[created]** 条件：无条件（紧接上一步在同一 Promise.all 数组内同步发起，无 await） → 调用 getAuthorizerInfo()：内部 new Promise，以 shId=this.$getShId() 发起 GET /admin/api/getAuthorizerInfo，成功后把 res.data.minaAuth、res.data.mpAuth 写入 data；errno !== 0 时 $message.warning(res.errmsg)，catch 分支同样 resolve。（覆盖 `callId`: set__Auth__c006__getAuthorizerInfo）；结果：data.minaAuth 被赋值后驱动顶部小程序状态文案在「尚未授权」与「已授权」之间切换；data.mpAuth 同样被赋值，但引用它的公众号授权状态区块（第 55–80 行 v-if="!mpAuth" / v-else）整段已被注释，当前模板与脚本都不再有 mpAuth 的消费点。 （证据：`src/views/set/auth.vue#L158-L161`, `src/views/set/auth.vue#L231-L245`, `src/views/set/auth.vue#L237-L239`, `src/views/set/auth.vue#L55-L80`）
3. **[created]** 条件：无条件（同步执行，早于 Promise.all 的 then 回调） → 把 data.wechatWork.chatPageUrl 赋值为硬编码常量 'https://www.shanghuiyi.com/wechatWorkWeb'，该值即第 3 步要复制的「配置页面URL」。；结果：「配置页面URL」文案立即显示为 https://www.shanghuiyi.com/wechatWorkWeb，为「复制」按钮提供可复制文本。 （证据：`src/views/set/auth.vue#L162`, `src/views/set/auth.vue#L101-L104`）
4. **[created]** 条件：无条件（created 中在 Promise.all 之后按源码顺序同步发起，未 await，与前述请求并发完成） → 调用 getMpInfo()：以 shId=this.$getShId() 发起 GET /admin/api/getMpInfo，成功后 this.list = res.data || [] 作为公众号表格数据源；errno !== 0 时 $message.warning(res.errmsg) 并 return。（覆盖 `callId`: set__Auth__c007__getMpInfo）；结果：data.list 填充为已授权公众号数组，el-table 逐行渲染名称、图标、类型、appId、授权时间，并按行控制操作列按钮。 （证据：`src/views/set/auth.vue#L163`, `src/views/set/auth.vue#L247-L255`, `src/views/set/auth.vue#L29-L30`）
5. **[created]** 条件：无条件（created 中最后一个请求，与前面三个请求同步发起、无 await 串行） → 调用 getWechatWork()：以 shId=this.$getShId() 发起 GET /admin/wechatWork/getWechatWork，若 res.data !== null 则把 res.data?.contactSecret || "" 回填到 data.wechatWork.contactSecret；errno !== 0 时 $message.warning(res.errmsg)。（覆盖 `callId`: set__Auth__c001___getWechatWork）；结果：客户联系密钥输入框回填已保存的 contactSecret（未配置时为空字符串），供用户修改后点「保存」重新提交。 （证据：`src/views/set/auth.vue#L164`, `src/views/set/auth.vue#L175-L184`, `src/views/set/auth.vue#L180-L182`）
6. **[created]** 条件：仅在 requestAuthUrl 与 getAuthorizerInfo 两个 Promise 都 resolve 后（网络异常走 catch 时也会 resolve；但任一请求返回 errno !== 0 时 then 回调直接 return、不调用 resolve，此时 Promise.all 永不完成） → 执行 Promise.all([requestAuthUrl(), getAuthorizerInfo()]).then 回调，把 data.loading 由初始 true 置为 false。；结果：两个请求均为 errno === 0（或网络异常被 catch 吞掉）时 v-if="!loading" 成立，顶部小程序授权状态区与公众号列表区才真正渲染；若任一请求返回业务错误码，Promise.all 永不完成、loading 恒为 true，页面始终只剩恒定的「企业微信使用步骤」区块。 （证据：`src/views/set/auth.vue#L159-L161`, `src/views/set/auth.vue#L215-L229`, `src/views/set/auth.vue#L231-L245`, `src/views/set/auth.vue#L133-L135`, `src/views/set/auth.vue#L3-L19`）

## 四、用户核心交互流

### 通过「去授权 / 重新授权」直链进入微信扫码授权页（`flow_mina_mp_authorize_link`）
- **触发入口**：`小程序区「去授权 / 重新授权」与公众号区「去授权」` / `<a :href="minaUrl" target="_blank"> / <a :href="mpUrl" target="_blank">（原生链接，无 @click）`（`src/views/set/auth.vue#L6-L15`, `src/views/set/auth.vue#L23-L25`）
- **前置条件**：loading 为 false（两处授权区都在 v-if="!loading" 容器内）；minaUrl / mpUrl 非空；链接与红色时限提示各自由 v-if="minaUrl" / v-if="mpUrl" 控制
  1. 条件：仅在 !minaAuth（未授权）且 minaUrl 非空时 → 点击小程序区「去授权」，由浏览器新标签页直接打开 minaUrl（即 GET /admin/api/auth/goto_auth_url 返回的 data.minaUrl，微信小程序授权扫码地址），不额外发起前端请求。 → 结果：跳到微信扫码授权页；页面无回调轮询，扫码授权后需手动刷新本页重新执行 requestAuthUrl / getAuthorizerInfo 才能看到「已授权」文案。 （`src/views/set/auth.vue#L4-L9`, `src/views/set/auth.vue#L222`）
  2. 条件：仅在 minaAuth 为真（v-else 分支）且 minaUrl 非空时 → 点击「重新授权」在新标签页打开同一个 minaUrl，重新走一次微信扫码授权流程。 → 结果：进入微信扫码授权页重新授权，后端授权结果同样需刷新本页才可见。 （`src/views/set/auth.vue#L11-L15`）
  3. 条件：仅在 mpUrl 非空时 → 点击公众号列表标题右侧「去授权」，在新标签页打开 mpUrl（GET /admin/api/auth/goto_auth_url 返回的 data.mpUrl，公众号授权扫码地址）。 → 结果：跳转公众号扫码授权页；授权完成后公众号表格需刷新页面（重新执行 getMpInfo）才会出现新授权公众号。 （`src/views/set/auth.vue#L20-L26`, `src/views/set/auth.vue#L223`）

### 获取企业微信授权链接并新窗口授权（`flow_wechat_work_authorize`）
- **触发入口**：`去授权（企业微信使用步骤第 1 步）` / `@click="getTempAuthCodeUrl"`（`src/views/set/auth.vue#L84-L87`）
- **前置条件**：按钮位于「企业微信使用步骤」区块内，该区块不受 loading 控制、无 v-if / :disabled 限制，页面一进入即可点击
  1. 条件：无条件 → 调用 getTempAuthCodeUrl()：GET /admin/wechatWork/getTempAuthCodeUrl，参数 state=this.$getShId()（以协会 ID 作为授权 state）。（`callId`: set__Auth__c003___getTempAuthCodeUrl） → 结果：res.errno !== 0 时 $message.warning(res.errmsg) 并 return，不打开任何窗口。 （`src/views/set/auth.vue#L192-L196`）
  2. 条件：仅在 res.errno === 0 时 → 执行 openWin(res.data)：动态创建 a[href=res.data][target=_blank] 插入 body 并 click()，随后移除该节点，在新标签页打开企业微信授权页。 → 结果：在新窗口按页面提示选择「所有具有添加外部联系人权限的人员」为可见范围并扫码授权；页面自身不轮询授权结果，返回后需刷新页面才会重新拉取状态。 （`src/views/set/auth.vue#L197`, `src/common/index.js#L239-L247`, `src/views/set/auth.vue#L85`）

### 从公众号列表进入公众号菜单设置（`flow_menu_set`）
- **触发入口**：`设置菜单` / `@click="goMenuSet(scope.row)"`（`src/views/set/auth.vue#L48`）
- **前置条件**：所属表格与顶部区块受 v-if="!loading" 控制，loading 为 false 时才渲染表格与按钮；按钮包在 <template v-if="scope.row.authorized"> 内，仅 authorized 为真的公众号行显示
  1. 条件：无条件 → 调用 goMenuSet(row)：this.$router.push({path: '/set/gzhSet', query: {id: row.appId, name: row.nickname}})。 → 结果：跳转到「公众号菜单设置」页 set__gzhSet，query 携带所选公众号的 appId 与昵称。 （`src/views/set/auth.vue#L48`, `src/views/set/auth.vue#L257-L265`）

### 从公众号列表进入文章搬运（`flow_move_mp_articles`）
- **触发入口**：`搬运文章` / `@click="goMoveMp(scope.row)"`（`src/views/set/auth.vue#L49`）
- **前置条件**：所属表格与顶部区块受 v-if="!loading" 控制，loading 为 false 时才渲染；按钮包在 <template v-if="scope.row.authorized"> 内，仅 authorized 为真的公众号行显示
  1. 条件：无条件 → 调用 goMoveMp(row)：this.$router.push({path: '/set/mpNew', query: {id: row.appId, name: row.nickname}})。 → 结果：跳转到 set__mpNew 页，query 携带所选公众号的 appId 与昵称，用于搬运该公众号文章。 （`src/views/set/auth.vue#L49`, `src/views/set/auth.vue#L267-L275`）

### 保存企业微信客户联系密钥（`flow_save_contact_secret`）
- **触发入口**：`保存` / `@click="updateContactSecret"`（`src/views/set/auth.vue#L92-L96`）
- **前置条件**：密钥输入框使用 v-model="wechatWork.contactSecret"，无 el-form / 校验规则，空值校验写在 updateContactSecret 方法内部；「保存」按钮无 v-if / :disabled 限制，页面一进入即可点击
  1. 条件：仅在 !this.wechatWork.contactSecret（密钥为空）时 → 直接 return this.$message.warning("客户联系密钥不能为空")，不发起任何请求。 → 结果：页面停留在原地并弹出「客户联系密钥不能为空」提示，密钥不会被提交到后端。 （`src/views/set/auth.vue#L200-L203`）
  2. 条件：仅在 this.wechatWork.contactSecret 为真值时 → POST /admin/wechatWork/updateContactSecret（application/x-www-form-urlencoded），参数 shId=this.$getShId()、contactSecret=this.wechatWork.contactSecret。（`callId`: set__Auth__c004___updateContactSecret） → 结果：res.errno !== 0 时 $message.warning(res.errmsg)；否则 $message.success("操作成功")，密钥写入后端。 （`src/views/set/auth.vue#L204-L213`）

### 复制企业微信聊天工具栏配置页面URL（`flow_copy_chat_page_url`）
- **触发入口**：`复制` / `@click="copy"`（`src/views/set/auth.vue#L101-L104`）
- **前置条件**：待复制文本来自 data.wechatWork.chatPageUrl，该值在 created 中已无条件赋值为 https://www.shanghuiyi.com/wechatWorkWeb
  1. 条件：仅在 this.wechatWork.chatPageUrl 为真值时 → 调用 mixin 的 copyTextMixin(this.wechatWork.chatPageUrl)（showMsg 取默认 true）：创建临时 input 写入文本、选中、执行 document.execCommand('copy')，再移除临时节点。 → 结果：配置页面URL 被写入系统剪贴板，并弹出「复制成功」提示。 （`src/views/set/auth.vue#L168-L171`, `src/common/mixin.js#L576-L584`）

### 同步企业微信外部联系人（方法存在但模板无绑定入口）（`flow_sync_external_users_unbound`）
- **触发入口**：`（页面无可点击入口）` / `无 @click 绑定：操作列仅有 goMenuSet / goMoveMp 两个 @click，「粉丝列表」按钮已在第 50 行注释，syncExternalUsers 在模板中没有任何入口`（`src/views/set/auth.vue#L46-L52`, `src/views/set/auth.vue#L185-L191`）
- **前置条件**：页面 UI 不可达，只有在浏览器控制台手动调用组件实例的 syncExternalUsers() 时才会执行
  1. 条件：仅在手动调用该方法时（无 UI 入口） → 以 shId=this.$getShId() 发起 GET /admin/wechatWork/syncExternalUsers。（`callId`: set__Auth__c002___syncExternalUsers） → 结果：res.errno !== 0 时提示「同步完成」（判据与文案相反），errno === 0 时无任何提示；因无入口，正常业务操作永远触发不到该请求。 （`src/views/set/auth.vue#L185-L191`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `set__Auth__c001___getWechatWork` | getWechatWork | `GET /admin/wechatWork/getWechatWork` | `854e84c2dcce0a1941b835475ac6c6a824ee16e8256dbdb469fd4fa78900d414` | - | `src/views/set/auth.vue#L176` |
| `set__Auth__c002___syncExternalUsers` | syncExternalUsers | `GET /admin/wechatWork/syncExternalUsers` | `UNMATCHED_FRONTEND_ONLY` | - | `src/views/set/auth.vue#L186` |
| `set__Auth__c003___getTempAuthCodeUrl` | 去授权 | `GET /admin/wechatWork/getTempAuthCodeUrl` | `ed1d17103bee997ef4c9e59406c33ed8aaac1159aa6e8d185717e4b1c9f2a00c` | - | `src/views/set/auth.vue#L193` |
| `set__Auth__c004___updateContactSecret` | 保存 | `POST /admin/wechatWork/updateContactSecret` | `d900a422292b773fe6734f18fcdb8779eb1f2bc62c905a680e5aac58ada8b567` | if (!this.wechatWork.contactSecret) { return this.$message.warning("客户联系密钥不能为空"); } | `src/views/set/auth.vue#L204-L207` |
| `set__Auth__c005__getAuthUrl` | requestAuthUrl | `GET /admin/api/auth/goto_auth_url` | `202246c029e3d759d690db2835a51a49da1f94211eb974d5a739f176acb68076` | - | `src/views/set/auth.vue#L217-L219` |
| `set__Auth__c006__getAuthorizerInfo` | getAuthorizerInfo | `GET /admin/api/getAuthorizerInfo` | `c60bd5881c182236945433df87a8b209ff1c7022bf8020686f7768be210d67da` | - | `src/views/set/auth.vue#L233-L235` |
| `set__Auth__c007__getMpInfo` | getMpInfo | `GET /admin/api/getMpInfo` | `19e6c520e3fb094cb5acfba21f019dcdce128c7b18101a6244746bbfd8b6039b` | - | `src/views/set/auth.vue#L248-L250` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `set__Auth__c001___getWechatWork` | `data.contactSecret` | `contactSecret` | 是 | - | `src/views/set/auth.vue#L181` |
| `set__Auth__c005__getAuthUrl` | `data.minaUrl` | `minaUrl` | 是 | - | `src/views/set/auth.vue#L222` |
| `set__Auth__c005__getAuthUrl` | `data.mpUrl` | `mpUrl` | 是 | - | `src/views/set/auth.vue#L223` |
| `set__Auth__c006__getAuthorizerInfo` | `data.minaAuth` | `minaAuth` | 是 | - | `src/views/set/auth.vue#L238` |
| `set__Auth__c006__getAuthorizerInfo` | `data.mpAuth` | `mpAuth` | 是 | - | `src/views/set/auth.vue#L239` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `set__gzhSet`（参数：id, name，`src/views/set/auth.vue#L258-L264`）
  - `push` → `set__mpNew`（参数：id, name，`src/views/set/auth.vue#L268-L274`）
  - `push` → `set__mpFans`（参数：id, name，`src/views/set/auth.vue#L278-L284`）

## 七、副作用与异常边界

- **[external_link]** `minaUrl / mpUrl（微信授权页，a[target=_blank]）`：小程序区与公众号区的「去授权 / 重新授权」不是 @click，而是 a :href="minaUrl" / :href="mpUrl" 的直链，点击在新标签页打开由 /admin/api/auth/goto_auth_url 返回的授权地址；两处链接均受 v-if="minaUrl" / v-if="mpUrl" 控制。（`src/views/set/auth.vue#L6-L15`, `src/views/set/auth.vue#L23-L26`）
- **[external_link]** `src/common/index.js#openWin（企业微信授权页新窗口）`：企业微信「去授权」拿到 /admin/wechatWork/getTempAuthCodeUrl 返回的 res.data 后，openWin 动态创建 a[target=_blank] 并 click() 打开外部授权页，属离开本系统的跨站跳转。（`src/views/set/auth.vue#L192-L199`, `src/common/index.js#L239-L247`）
- **[clipboard]** `document.execCommand('copy')（copyTextMixin）`：「复制」按钮经 mixin 的 copyTextMixin 把硬编码的聊天工具栏页面 URL 写入系统剪贴板，并提示「复制成功」。（`src/views/set/auth.vue#L168-L174`, `src/common/mixin.js#L576-L584`）
- **[route_navigation]** `set__gzhSet（/set/gzhSet）`：点击已授权公众号行的「设置菜单」调用 goMenuSet，$router.push 到 set__gzhSet 并携带 query id=appId、name=nickname。（`src/views/set/auth.vue#L257-L265`）
- **[route_navigation]** `set__mpNew（/set/mpNew）`：点击已授权公众号行的「搬运文章」调用 goMoveMp，$router.push 到 set__mpNew 并携带 query id=appId、name=nickname。（`src/views/set/auth.vue#L267-L275`）
- **[api_mutation]** `/admin/wechatWork/updateContactSecret`：「保存」以 POST（form-urlencoded）提交 shId 与 contactSecret，写入协会的企业微信客户联系密钥，是本页唯一的写接口调用。（`src/views/set/auth.vue#L204-L213`）

- **边界/异常**：小程序授权状态决定顶部文案：minaAuth 为假时显示「小程序尚未授权给协会易平台」+「去授权」，为真时显示「小程序已授权给协会易平台」+「重新授权」 → 两种文案互斥渲染；但两个授权按钮与红色提示都额外要求 minaUrl 非空，getAuthUrl 未返回 minaUrl 时只显示文字、无任何可点按钮。（`src/views/set/auth.vue#L4-L16`, `src/views/set/auth.vue#L237-L239`）
- **边界/异常**：requestAuthUrl() 或 getAuthorizerInfo() 收到 errno !== 0 的业务错误响应 → 两者的 then 回调都只执行 $message.warning(res.errmsg) 后 return，未调用 resolve()，Promise.all 永不完成 → loading 恒为 true，两个 v-if="!loading" 区块（小程序授权状态区、公众号列表区）始终不渲染，页面只剩恒定的「企业微信使用步骤」区块；字段写入彼此独立且互不等待：失败的那条请求对应字段保持初始值（requestAuthUrl 失败则 minaUrl / mpUrl 为空，getAuthorizerInfo 失败则 minaAuth / mpAuth 保持 false），另一条并发请求若成功仍会写入自己的字段，但因 loading 恒为 true 不会展示。（`src/views/set/auth.vue#L159-L161`, `src/views/set/auth.vue#L215-L229`, `src/views/set/auth.vue#L231-L245`, `src/views/set/auth.vue#L3-L19`）
- **边界/异常**：requestAuthUrl() / getAuthorizerInfo() 因网络异常进入 catch 分支 → 两处 catch 都直接 resolve()，Promise.all 正常完成、loading 置为 false；但失败请求对应的字段保持初始值（requestAuthUrl 异常时 minaUrl / mpUrl 为空，getAuthorizerInfo 异常时 minaAuth / mpAuth 为 false），另一条成功的请求仍会写入自己的字段——例如只有 requestAuthUrl 失败时，getAuthorizerInfo 仍可能把 minaAuth 置真，页面显示「小程序已授权给协会易平台」但 minaUrl 为空、没有任何按钮；只有 getAuthorizerInfo 失败时，requestAuthUrl 仍可能写入 minaUrl / mpUrl，但小程序区按 minaAuth 初值 false 显示「小程序尚未授权给协会易平台」；两者都失败时小程序区无「去授权」按钮（v-if="minaUrl" 不成立），公众号区也无「去授权」链接，表格展示空数据提示。（`src/views/set/auth.vue#L225-L228`, `src/views/set/auth.vue#L241-L243`, `src/views/set/auth.vue#L4-L10`, `src/views/set/auth.vue#L23-L26`）
- **边界/异常**：getMpInfo / getWechatWork / getTempAuthCodeUrl / updateContactSecret / syncExternalUsers 因网络或 HTTP 异常 reject（业务 errno !== 0 时 http.get / http.post 仍以完整响应体 resolve，不会走到此分支） → 这 5 处调用都只挂 .then、没有 .catch（requestAuthUrl / getAuthorizerInfo 才有 catch），rejection 成为未捕获 rejection；全局拦截器对非 401/556 先弹「后台不能连接，请检查网络或联系协会易系统管理员」再 reject、401/556 走 handleSessionExpiration，页面 .then 内的 errno 分支不会执行，也不会发生 openWin、$message.success("操作成功")、list 回填或 contactSecret 回填等后续动作。（`src/views/set/auth.vue#L175-L213`, `src/views/set/auth.vue#L247-L255`, `src/plugins/axios.js#L177-L195`）
- **边界/异常**：/admin/api/getMpInfo 返回空数组或 errno !== 0 → this.list = res.data || [] 使表格无数据，展示 empty-text「暂无授权公众号，请点击上方‘去授权’按钮授权」；errno !== 0 时先 warning(res.errmsg) 并 return，列表保持空。（`src/views/set/auth.vue#L29-L30`, `src/views/set/auth.vue#L247-L255`）
- **边界/异常**：公众号某行 scope.row.authorized 为假（未授权完成） → 操作列的 <template v-if="scope.row.authorized"> 不成立，该行不渲染「设置菜单」「搬运文章」按钮，其他列仍正常展示。（`src/views/set/auth.vue#L46-L52`）
- **边界/异常**：goFansList（粉丝列表）方法存在，但模板第 50 行的「粉丝列表」按钮已被注释 → 该入口未绑定、不可达，属死代码；只有手动调用才会 $router.push 到 /set/mpFans（set__mpFans）并带 query id=appId、name=nickname，正常页面操作无任何入口。（`src/views/set/auth.vue#L50`, `src/views/set/auth.vue#L277-L285`）
- **边界/异常**：syncExternalUsers 在模板中未绑定任何 @click（页面无入口的死代码方法），且其返回判据写反 → res.errno !== 0（失败）时提示「同步完成」，res.errno === 0（成功）时什么都不提示；由于无入口，该请求在正常使用中永远不会被触发。（`src/views/set/auth.vue#L185-L191`, `src/views/set/auth.vue#L46-L52`）
- **边界/异常**：「保存」时客户联系密钥输入框为空 → 方法内先做 !this.wechatWork.contactSecret 判断，直接 warning("客户联系密钥不能为空") 并 return，/admin/wechatWork/updateContactSecret 不会被调用。（`src/views/set/auth.vue#L200-L203`）
- **边界/异常**：/admin/wechatWork/getWechatWork 返回 res.data === null 或 errno !== 0 → res.data === null 时跳过回填，输入框保持空字符串（用户需手工填写密钥）；errno !== 0 时仅 warning(res.errmsg)，不改变输入框。（`src/views/set/auth.vue#L176-L184`）
- **边界/异常**：copy() 的 else 分支（提示「去授权之后刷新页面再复制」）在实际运行时基本不可达 → created 第 162 行已把 chatPageUrl 无条件赋值为固定地址，除非手动置空，否则永远走 copyTextMixin 复制分支；该 else 属遗留兜底逻辑。（`src/views/set/auth.vue#L162`, `src/views/set/auth.vue#L168-L174`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：小程序与公众号的授权状态只在 created 首屏通过 requestAuthUrl + getAuthorizerInfo 拉取一次，页面既无 activated 钩子也无轮询/定时器，mounted 为空实现；在微信侧扫码授权并回跳后必须手动刷新页面，否则顶部文案与列表不会更新（模板红色提示也只说明有效时限半小时）。（`src/views/set/auth.vue#L154-L165`, `src/views/set/auth.vue#L9`）
- **[other]**（`refId=None`）：「配置页面URL」不是由任何接口按协会生成，而是 created 中硬编码的 https://www.shanghuiyi.com/wechatWorkWeb，多协会/多环境下复制得到的是同一固定地址，是否符合后端期望无法从前端判定。（`src/views/set/auth.vue#L162`, `src/views/set/auth.vue#L101-L103`）
- **[other]**（`refId=None`）：syncExternalUsers 对应 GET /admin/wechatWork/syncExternalUsers 在后端契约中未匹配到路由（UNMATCHED_FRONTEND_ONLY / candidate），前端又无模板入口，无法确认该接口当前是否仍可用、以及是否已被其他页面替代。（`src/views/set/auth.vue#L185-L191`）
