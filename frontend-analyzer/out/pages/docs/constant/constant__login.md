# `/login` — /login

- **`pageId`**：`constant__login` · **菜单域**：`constant` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/Login.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L25-L32`

## 一、页面概览

本页是秘书处工作台登录页（`/login`），位于 `constantRouterMap` 下且免登录可访问，支持微信/小程序扫码登录（优先 v2 票据 `getQrV2Ticket` + `qrV2Status` 轮询，失败自动回退旧接口 `getMinaCode`/`getQrCode` + `qrStatus`）、手机短信验证码登录、非生产环境密码登录、预留的双因子扫码短信验证以及多管理身份选择弹窗。登录成功并通过多身份确认后，持久化协会/管理员/分会上下文至 `localStorage`、触发 Vuex `BranchList` 拉取，并跳转至工作台首页 `constant__dashboard__home`（`/dashboard/home`）。

## 二、四层权限与入口约束

- **访问入口**：静态登录路由 `/login`，未登录用户访问受保护路由时由全局守卫自动重定向至此，也可携带 `xhid` 参数直达独立协会专属登录页。
- **URL 参数**：xhid：可选协会 ID；存在时进入协会定制登录模式（请求 `chamberMiniDetail`、隐藏协会易品牌元素并在协会开通小程序时展示微信扫一扫小程序码）。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`False`（路径：`None`） · 静态隐藏：`True`
- 定义在 `constantRouterMap` 且设置 `meta.hidden = true`，不出现在左侧导航菜单中，也不受后端 `res.path` 菜单裁剪控制。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`False` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 登录入口自身免登录访问（`requiresLogin = false`），未登录状态可直接打开 `/login`；无 `meta.adminPerm` 或 `proRouter` 拦截。
- 若用户已在其他标签页完成登录（`getAuthorization()`、`this.$getShId()`、`this.$getAdminId()` 均存在），本页切回前台触发 `visibilitychange` 事件时会自动跳转 `/dashboard/home`。

### 2.3 页内控件门控（`uiElementGuards`）
- 「密码登录」切换按钮受 `v-if="loginType !== 1 && env !== 'prod'"` 限制，生产环境（`VUE_APP_NODE_ENV === 'prod'`）下隐藏密码登录入口。
- 扫码区域在 `xhid && chamberInfo.name && !hasMiniProgram` 时展示「请开通小程序」占位提示，不展示二维码；二维码过期蒙层仅在 `expire && (!xhid || !chamberInfo.name)` 时展示「二维码已失效 点击刷新」。
- 双因子短信验证面板受 `v-show="is2FAEnabled && !loginType && twoFactorStep === 'verify'"` 控制（源码中 `is2FAEnabled` 默认为 `false`），其内协会名称受 `v-if="scanChamberName"` 门控。
- 品牌 Logo、标语与页脚受 `hiddenXhy`（由 `localStorage.hiddenXhy` 或有效 `xhid` 模式置真）控制显隐；多身份弹窗 `identityDialogVisible` 在登录返回 `identityList.length > 1` 时强制打开且禁止遮罩/ESC 关闭。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：9 · 观测鉴权级别：`allowlist`, `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：关联 9 个 `xhy-api` 后端路由：登录前流程涉及的协会简要详情、二维码票据签发/状态轮询、手机号校验与短信验证码接口均为 `allowlist` 免登录放行；多管理身份切换接口 `POST /admin/chamber_admin/switchIdentity` 需携带登录所得 Token 经 `AuthenticationFilter + TokenAuthenticationManager` 鉴权。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 注册 `window` 的 `visibilitychange` 监听（`visibilitychangefunction`），读取 `$route.query.xhid` 与 `getLocal('hiddenXhy')`，并在 `window.TencentCaptcha` 不存在时动态加载腾讯云滑块验证码脚本 `TCaptcha.js`。；结果：完成多标签页登录态同步监听、品牌隐身开关读取及滑块验证码 SDK 预加载。 （证据：`src/views/Login.vue#L304-L319`）
2. **[created]** 条件：仅在 `this.xhid` 存在时 → 执行 `initWithChamberInfo()` 调用 `chamberMiniDetail({ shId: this.xhid })`（`GET /admin/chamber/detail_mini`）拉取协会简要信息，并设置 `hiddenXhy = true`、根据 `chamberInfo.wxacode` 判定 `hasMiniProgram`。（覆盖 `callId`: constant__login__c001__chamberMiniDetail）；结果：成功且开通小程序时进入 `getWxQrCode()`；未开通小程序时清空 `logoCode` 显示提示；接口失败或异常时调用 `handleChamberError()` 移除 URL 中的 `xhid` 并降级调用 `getLoginQrCode()`。 （证据：`src/views/Login.vue#L310-L311`, `src/views/Login.vue#L364-L414`）
3. **[created]** 条件：仅在 `this.xhid` 存在且 `hasMiniProgram` 为真时 → 执行 `getWxQrCode()`：先生成反爬参数 `anti`，优先调用 `getQrV2Ticket({ anti, actionId: 1, shId: xhid, qrType: 'MINA' })`（`POST /qr/v2/ticket`）；若返回 `res.errno !== 0` 则回退调用 `getMinaCode({ anti, actionId: 2, shId: xhid })`（`GET /qr/minaCode`）。（覆盖 `callId`: constant__login__c002__getQrV2Ticket, constant__login__c003__getMinaCode）；结果：成功时写入 `logoCode`（`data.qrUrl`）、`ticket`（`data.ticket`）与 v2 的 `pollSecret`，启动 2500ms 轮询（`pollingLogin(1)`）及 5 分钟过期定时器；若均失败则置 `hasMiniProgram = false` 并清空 `logoCode`。 （证据：`src/views/Login.vue#L379-L380`, `src/views/Login.vue#L417-L458`）
4. **[created]** 条件：仅在 `!this.xhid` 或 `initWithChamberInfo` 异常触发 `handleChamberError()` 时 → 执行 `getLoginQrCode()`：生成反爬参数 `anti`，优先调用 `getQrV2Ticket({ anti, actionId: 1, shId: xhid || -1, qrType: 'NORMAL' })`（`POST /qr/v2/ticket`）；若返回 `res.errno !== 0` 则回退调用 `getQrCode({ anti, actionId: 1, shId: xhid || -1 })`（`GET /qr/qrCode`）。（覆盖 `callId`: constant__login__c004__getQrV2Ticket, constant__login__c005__getQrCode）；结果：成功时写入 `logoCode`（`data.qrUrl`）、`ticket`（`data.ticket`）及 v2 的 `pollSecret`，启动 2500ms 轮询及 5 分钟过期定时器；失败时弹出 warning 提示。 （证据：`src/views/Login.vue#L312-L314`, `src/views/Login.vue#L392-L407`, `src/views/Login.vue#L461-L490`）
5. **[mounted]** 条件：无条件 → 从 `localStorage` 恢复上次记忆的协会名 `name`、手机号 `mobile` 与 `clientId` 到表单状态。；结果：自动预填短信验证码/密码登录表单中的协会名与手机号。 （证据：`src/views/Login.vue#L321-L331`）

## 四、用户核心交互流

### 扫码登录状态轮询与扫码完成登录（`flow_qr_poll_and_login`）
- **触发入口**：`二维码扫码区（2500ms 定时轮询）` / `setInterval(2500ms) -> loginByCode`（`src/views/Login.vue#L593-L604`, `src/views/Login.vue#L624-L676`）
- **前置条件**：当前处于扫码登录模式（`!loginType`）且已成功获取 `ticket` 并开启 `pollingLogin(1)`。
  1. 条件：每 2500ms 触发一次 `loginByCode()` → 获取反爬参数 `anti`；若存在 `this.pollSecret`（v2 票据）则调用 `qrV2Status({ anti, ticket, pollSecret, shId })`（`POST /qr/v2/status/{*}`），否则回退调用 `qrStatus({ anti, ticket, shId })`（`POST /qr/qrStatus/{*}`）。（`callId`: constant__login__c008__qrV2Status, constant__login__c009__qrStatus） → 结果：按返回 `errno` 分流：0 表示扫码成功并停止轮询；567 表示非管理员并切换至验证码登录提示 6 秒；456 表示二维码过期并切换至验证码登录提示。 （`src/views/Login.vue#L624-L676`）
  2. 条件：仅在 `res.errno === 0` 且不命中双因子（`!(is2FAEnabled && chamberInfo.id === 225)`）时 → 执行 `byCodeLogin(res)`：提交 `chamberLogo` mutation，写入 token（`setAuthorization`）与 `adminId`（`setAdminId`），再进入 `handleLoginSuccess(res, byCodeLoginAfter)`；单身份直接写入本地存储、按 `haveBranch` 派发 `BranchList` 并跳转 `constant__dashboard__home`（`/dashboard/home`），多身份则弹出身份选择弹窗。 → 结果：完成扫码登录并进入工作台首页，或等待用户选择管理身份。 （`src/views/Login.vue#L641-L649`, `src/views/Login.vue#L789-L798`, `src/views/Login.vue#L848-L860`, `src/views/Login.vue#L1000-L1031`）

### 刷新失效二维码与切换登录方式（`flow_refresh_qr_or_switch_mode`）
- **触发入口**：`二维码已失效 点击刷新 / 验证码登录 / 密码登录 / 扫码登录` / `click -> getLoginQrCode / changeLoginType(0|1|2)`（`src/views/Login.vue#L142-L146`, `src/views/Login.vue#L169-L177`）
- **前置条件**：点击「二维码已失效 点击刷新」需满足 `expire && (!xhid || !chamberInfo.name)`；点击「密码登录」仅在非生产环境可见。
  1. 条件：点击刷新失效普通二维码或切回非协会小程序扫码模式 → 调用 `getLoginQrCode()`：优先请求 `getQrV2Ticket`（`qrType: 'NORMAL'`），失败时回退 `getQrCode`，重置 5 分钟过期定时并重启轮询。（`callId`: constant__login__c004__getQrV2Ticket, constant__login__c005__getQrCode） → 结果：重新渲染普通登录二维码并开始轮询状态。 （`src/views/Login.vue#L461-L490`, `src/views/Login.vue#L605-L622`）
  2. 条件：切回协会专属扫码模式（`xhid && hasMiniProgram`）或切换至验证码/密码模式 → 切回协会扫码时调用 `getWxQrCode()`（`getQrV2Ticket(MINA)` 失败回退 `getMinaCode`）并开启轮询；切换至 `type !== 0` 时清除轮询定时器 `this.timer`。（`callId`: constant__login__c002__getQrV2Ticket, constant__login__c003__getMinaCode） → 结果：按目标登录模式更新界面面板与轮询定时器状态。 （`src/views/Login.vue#L417-L458`, `src/views/Login.vue#L605-L622`）

### 手机短信验证码登录（含手机号预检与腾讯滑块校验）（`flow_sms_verify_code_login`）
- **触发入口**：`获取验证码 / 登 录（验证码登录面板）` / `click -> clickGetVerifyCode / loginByVerifyCode`（`src/views/Login.vue#L72-L80`）
- **前置条件**：处于验证码登录模式（`loginType === 2`），且已填写协会名、有效手机号；获取验证码需 `countDown === 0` 且非发送中（`!clickGetVerifyCodeIng`）。
  1. 条件：点击「获取验证码」且基础字段与手机号正则 `$mobile(mobile)` 校验通过 → 调用 `checkMobileCode({ mobile, chamberName: name, shId: -1 })`（`POST /admin/chamber_admin/checkMobile`）预校验协会名与手机号匹配性。（`callId`: constant__login__c006__checkMobileCode） → 结果：若 `res.errno !== 0` 则提示「请输入正确的协会名或手机号！」并中止；若尚未取得 `tcTicket`，则弹出 `TencentCaptcha` 滑块验证并在回调 `setTicket` 后自动重入本方法。 （`src/views/Login.vue#L492-L514`, `src/views/Login.vue#L1049-L1072`）
  2. 条件：手机号预检通过且已持有 `this.tcTicket` → 生成反爬参数 `anti` 并调用 `getVerifyCode({ mobile, anti, tcTicket, tcRandStr, chamberName: name, shId: -1 })`（`POST /qr/verifyCode`），随后清空 `tcTicket`。（`callId`: constant__login__c007__getVerifyCode） → 结果：成功时提示「验证码已发送！」并启动 60 秒 `verifyCodeTimer` 倒计时；失败时弹出 warning。 （`src/views/Login.vue#L516-L542`）
  3. 条件：填写短信验证码后点击「登 录」或回车 → 清除 `localStorage` 中的 `_XHY_AUTHORIZATION_` 与 `_XHY_Z_TOKEN_`，派发 Vuex action `LoginByUsername` 提交 `{ chamberName, mobile, verifyCode, loginType }`，成功后调用 `handleLoginSuccess(res, byCodeLoginAfter)`。 → 结果：单身份直接写入本地存储、按需派发 `BranchList` 并跳转 `/dashboard/home`；多身份弹出管理身份选择框；若 `res.data.binding === false` 提示账号已被绑定。 （`src/views/Login.vue#L544-L576`, `src/views/Login.vue#L848-L860`, `src/views/Login.vue#L1000-L1031`）

### 账号密码登录（非生产环境）（`flow_password_login`）
- **触发入口**：`登 录（密码登录面板）` / `click / keyup.enter -> login`（`src/views/Login.vue#L40-L48`）
- **前置条件**：非生产环境且已切换至密码登录模式（`loginType === 1`），协会名、手机号与密码均非空；若未通过腾讯滑块（`!tcTicket`）则先弹出滑块验证。
  1. 条件：已通过腾讯滑块验证取得 `tcTicket` → 清除 `_XHY_AUTHORIZATION_` 与 `_XHY_Z_TOKEN_`，派发 Vuex action `LoginByUsername` 提交 `{ username, mobile, password, tcTicket, tcRandStr, loginType, ticket? }`，成功后调用 `handleLoginSuccess(res, loginAfter)` 并清空滑块票据。 → 结果：单身份写入本地协会与身份信息并跳转 `/dashboard/home`；多身份弹出身份选择框。 （`src/views/Login.vue#L808-L846`, `src/views/Login.vue#L947-L979`）

### 双因子认证（扫码后短信二次验证，默认关闭）（`flow_two_factor_sms_verify`）
- **触发入口**：`获取验证码 / 确认登录 / 重新扫码（双因子面板）` / `click -> send2FAVerifyCode / login2FAByVerifyCode / backToScan`（`src/views/Login.vue#L84-L119`）
- **前置条件**：组件内 `is2FAEnabled === true` 且扫码返回协会 ID 为 `225`，经 `onScanSuccessFor2FA` 进入 `twoFactorStep === 'verify'` 状态。
  1. 条件：点击双因子面板「获取验证码」且已通过腾讯滑块获得 `tcTicket` → 调用 `getVerifyCode({ mobile, tcTicket, tcRandStr, chamberName: name, shId: xhid || -1 })`（`POST /qr/verifyCode`）发送二次验证短信。（`callId`: constant__login__c010__getVerifyCode） → 结果：成功时提示「验证码已发送」并启动 60 秒倒计时；点击「重新扫码」则重置双因子态并重新拉取二维码。 （`src/views/Login.vue#L679-L737`, `src/views/Login.vue#L772-L786`）
  2. 条件：输入短信验证码并点击「确认登录」 → 清除旧 token 缓存并派发 `LoginByUsername`（携带 `loginType: 2` 与 `loginTicket`），成功后进入 `handleLoginSuccess(res, byCodeLoginAfter)`。 → 结果：完成双因子登录并进入身份选择或工作台首页。 （`src/views/Login.vue#L740-L769`）

### 多管理身份选择与身份切换（`flow_select_admin_identity`）
- **触发入口**：`管理身份卡片项（请选择管理身份弹窗）` / `click -> confirmIdentity(item)`（`src/views/Login.vue#L193-L210`）
- **前置条件**：登录返回 `identityList.length > 1`，弹窗 `identityDialogVisible` 已打开。
  1. 条件：选中的 `selectedIdentity.branchId !== currentBranchId` → 调用 `switchAdminIdentity({ shId, branchId: selectedIdentity.branchId })`（`POST /admin/chamber_admin/switchIdentity`）切换当前登录管理身份，并使用返回的 `data.token` 刷新认证凭据 `setAuthorization(switchData.token)`。（`callId`: constant__login__c011__switchAdminIdentity） → 结果：合并切换后的身份响应数据；若接口失败则提示 warning 并停留在弹窗。 （`src/views/Login.vue#L890-L929`）
  2. 条件：身份无需切换或切换成功 → 关闭身份选择弹窗，执行暂存回调 `pendingLoginAfter`（`loginAfter` 或 `byCodeLoginAfter`）持久化 `shId`/`branchId`/`branchName`/`branchType`/`identityList`/`currentIdentity` 及协会信息，按 `haveBranch` 派发 `BranchList`，最后跳转 `constant__dashboard__home`（`/dashboard/home`）。 → 结果：以选定管理身份正式进入工作台首页并清理临时待选身份状态。 （`src/views/Login.vue#L931-L1031`）

### 点击顶部 Logo 返回站点首页（`flow_logo_goto_home`）
- **触发入口**：`顶部品牌/协会 Logo 图片` / `click -> gotoHome()`（`src/views/Login.vue#L5-L8`）
- **前置条件**：非隐藏态（`!hiddenXhy`）或隐藏态下协会存在 `chamberInfo.logo`。
  1. 条件：无条件 → 截取 `this.$config.root_url` 中 `/admin` 之前的域名部分，通过 `window.location.href = url` 整页跳转至官网首页。 → 结果：浏览器离开控制台登录页并跳转站点主域名。 （`src/views/Login.vue#L1039-L1044`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `constant__login__c001__chamberMiniDetail` | 初始化/加载 | `GET /admin/chamber/detail_mini` | `86ecd8e21ac5e32d94c18b0629888b9bf27e089c1fdb70cfc168ff4136c50b3e` | - | `src/views/Login.vue#L366` |
| `constant__login__c002__getQrV2Ticket` | getWxQrCode | `POST /qr/v2/ticket` | `f45992b924bc513c068ff7508cd7d952bba4b9bcb9d00813ae4c5fad522401a6` | - | `src/views/Login.vue#L423` |
| `constant__login__c003__getMinaCode` | getWxQrCode | `GET /qr/minaCode` | `5bda9866198aacae9cd29484ec18351724f8f49dfd7422f9808c7b156bc96e93` | if (res.errno !== 0) | `src/views/Login.vue#L426` |
| `constant__login__c004__getQrV2Ticket` | 二维码已失效 点击刷新 | `POST /qr/v2/ticket` | `f45992b924bc513c068ff7508cd7d952bba4b9bcb9d00813ae4c5fad522401a6` | - | `src/views/Login.vue#L468` |
| `constant__login__c005__getQrCode` | 二维码已失效 点击刷新 | `GET /qr/qrCode` | `8889435b894d49e7bd4c6a2188edf1bf9e8f77fd469503449995072f4db6640a` | if (res.errno !== 0) | `src/views/Login.vue#L471` |
| `constant__login__c006__checkMobileCode` | 获取验证码 | `POST /admin/chamber_admin/checkMobile` | `842eeb871f09ace8b096bc5b16dcd88f326d0b98c803e6f9be3b2ecf80498488` | if (!this.$mobile(this.mobile)) return this.$message.warning("请输入正确的手机号！"); ; if (this.clickGetVerifyCodeIng) return; | `src/views/Login.vue#L501-L505` |
| `constant__login__c007__getVerifyCode` | 获取验证码 | `POST /qr/verifyCode` | `0213a4684807fd49cde63c79ea36e5a2c0f1d3470203dbf089adda815ceb99db` | if (res.errno !== 0) { this.clickGetVerifyCodeIng = false; return this.$message.warning("请输入正确的协会名或手机号！"); ; if (!this.tcTicket){ this.clickGetVerifyCodeIng = false; return this... | `src/views/Login.vue#L525` |
| `constant__login__c008__qrV2Status` | loginByCode | `POST /qr/v2/status/{*}` | `fc251572d0ac7e7fe73bc0ac1accf8d0ae4afc78cce7822634acfff2069774eb` | - | `src/views/Login.vue#L629-L634` |
| `constant__login__c009__qrStatus` | loginByCode | `POST /qr/qrStatus/{*}` | `fddb2eb7c5c898a3abc84b57e1726db5a15faa144bfcdc3796b2e1a1d4830e6b` | - | `src/views/Login.vue#L635-L639` |
| `constant__login__c010__getVerifyCode` | 获取验证码 | `POST /qr/verifyCode` | `0213a4684807fd49cde63c79ea36e5a2c0f1d3470203dbf089adda815ceb99db` | if (this.clickGetVerifyCodeIng) return ; if (!this.tcTicket) { return this.showTcCaptcha() } | `src/views/Login.vue#L715` |
| `constant__login__c011__switchAdminIdentity` | {{ identityDisplayName(item) }} {{ getIdentityLevelName(item | `POST /admin/chamber_admin/switchIdentity` | `8e00af947d6d0ba96b2840d9a994f31492b9c51861da461cd741864b094ca182` | if (!selectedIdentity) { this.$message.warning('请选择管理身份'); return; } ; if (selectedIdentity.branchId !== currentBranchId) | `src/views/Login.vue#L909-L912` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `constant__login__c002__getQrV2Ticket` | `data.qrUrl` | `qrUrl` | 是 | - | `src/views/Login.vue#L438` |
| `constant__login__c002__getQrV2Ticket` | `data.ticket` | `ticket` | 是 | - | `src/views/Login.vue#L439` |
| `constant__login__c003__getMinaCode` | `data.qrUrl` | `qrUrl` | 是 | - | `src/views/Login.vue#L438` |
| `constant__login__c003__getMinaCode` | `data.ticket` | `ticket` | 是 | - | `src/views/Login.vue#L439` |
| `constant__login__c004__getQrV2Ticket` | `data.qrUrl` | `qrUrl` | 是 | - | `src/views/Login.vue#L478` |
| `constant__login__c004__getQrV2Ticket` | `data.ticket` | `ticket` | 是 | - | `src/views/Login.vue#L479` |
| `constant__login__c005__getQrCode` | `data.qrUrl` | `qrUrl` | 是 | - | `src/views/Login.vue#L478` |
| `constant__login__c005__getQrCode` | `data.ticket` | `ticket` | 是 | - | `src/views/Login.vue#L479` |
| `constant__login__c011__switchAdminIdentity` | `data.token` | `token` | 是 | - | `src/views/Login.vue#L918` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `constant__dashboard__home`（参数：无，`src/views/Login.vue#L357-L359`）
  - `replace` → `this.$route.path`（参数：无，`src/views/Login.vue#L397-L400`）
  - `push` → `constant__dashboard__home`（参数：无，`src/views/Login.vue#L976-L978`）
  - `push` → `constant__dashboard__home`（参数：无，`src/views/Login.vue#L1027-L1029`）

## 七、副作用与异常边界

- **[timer_poll]** `setInterval(loginByCode, 2500) / setTimeout(expire, 300000) / setInterval(countDown, 1000)`：扫码登录开启 2500ms 轮询定时器与 5 分钟过期定时器；发送短信验证码开启 60 秒倒计时定时器；`beforeDestroy` 阶段统一清理定时器并移除 `visibilitychange` 监听。（`src/views/Login.vue#L294-L302`, `src/views/Login.vue#L446-L451`, `src/views/Login.vue#L535-L541`, `src/views/Login.vue#L593-L604`）
- **[vuex_write]** `dispatch:LoginByUsername / dispatch:BranchList / commit:chamberLogo`：验证码/密码/双因子登录通过 `LoginByUsername` 写入会话，扫码登录提交 `chamberLogo`，登录成功后在存在分会时派发 `BranchList`。（`src/views/Login.vue#L561-L562`, `src/views/Login.vue#L754-L755`, `src/views/Login.vue#L793`, `src/views/Login.vue#L831`, `src/views/Login.vue#L971`, `src/views/Login.vue#L1022`）
- **[storage_write]** `localStorage:_XHY_AUTHORIZATION_,_XHY_Z_TOKEN_,_ClientId_,branchId,branchType,identityList,currentIdentity,mobile,address,username,logo,name,shortName,branchName,haveBranch`：登录发起前清除旧 token 键；获取反爬参数时按需生成并持久化 `_ClientId_`；登录成功后写入协会、管理员及身份信息集合。（`src/views/Login.vue#L558-L559`, `src/views/Login.vue#L957-L998`, `src/views/Login.vue#L1009-L1018`, `src/views/Login.vue#L1076-L1080`）
- **[route_navigation]** `constant__dashboard__home`：登录完成、多身份确认完成或标签页切回时检测到已登录态均跳转 `/dashboard/home`；`xhid` 查询失败时 `router.replace` 剔除 URL 中的 `xhid`。（`src/views/Login.vue#L355-L361`, `src/views/Login.vue#L397-L400`, `src/views/Login.vue#L976-L978`, `src/views/Login.vue#L1027-L1030`）
- **[external_link]** `TCaptcha.js / root_url 官网首页`：动态加载腾讯云滑块验证码脚本；点击 Logo 通过 `window.location.href` 跳转站点首页。（`src/views/Login.vue#L318`, `src/views/Login.vue#L1039-L1044`）

- **边界/异常**：携带无效 `xhid` 或 `chamberMiniDetail` 请求失败 → `handleChamberError()` 从当前路由 query 删除 `xhid` 并 `router.replace`，重置协会信息并恢复 `localStorage.hiddenXhy` 设置，自动降级拉取普通登录二维码。（`src/views/Login.vue#L367-L370`, `src/views/Login.vue#L385-L407`）
- **边界/异常**：v2 二维码接口 `getQrV2Ticket` 返回非 0 错误码（如后端开关未开或未上线） → 小程序码模式自动回退 `getMinaCode`，普通二维码模式自动回退 `getQrCode`，并将 `pollSecret` 留空，后续轮询自动走旧接口 `qrStatus`。（`src/views/Login.vue#L422-L429`, `src/views/Login.vue#L467-L474`, `src/views/Login.vue#L627-L639`）
- **边界/异常**：扫码轮询返回 `errno === 567` 或 `errno === 456` → 停止轮询并清空 `pollSecret`，自动将 `loginType` 切换为 `2`（手机验证码登录）：567 记录 `loginTicket` 并提示「当前账号非管理员，无法登录！」（6s）；456 提示后端过期文案 `res.errmsg`。（`src/views/Login.vue#L650-L674`）
- **边界/异常**：登录响应缺少 `chamber.id`/`admin.id` 或多身份切换失败 → 提示「登录数据异常，请重试」或切换接口的 `errmsg`，不执行跳转。（`src/views/Login.vue#L904-L916`, `src/views/Login.vue#L951-L954`, `src/views/Login.vue#L1004-L1007`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：源码中双因子开关 `is2FAEnabled` 硬编码默认为 `false`，且仅针对 `chamberInfo.id === 225` 生效；常规运行时不会进入双因子短信验证流程。（`src/views/Login.vue#L229`, `src/views/Login.vue#L644-L649`）
