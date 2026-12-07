# `/activitySet/shotServe` — 活动管理 > 拍摄服务

- **`pageId`**：`activitySet__shotServe` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/activityList/shotServe.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2411-L2418`

## 一、页面概览

该页面为「活动管理 / 拍摄服务」增值服务选购与支付宝下单页（`/activitySet/shotServe`），左侧菜单显隐受后端 `res.path` 控制，路由直达仅要求登录态且无超管级别拦截。首屏按 `query.id` 记录活动 ID 并调用 `GET /admin/pay/goodsList`（`type=3`）拉取「优拍云」拍摄服务套餐且默认选中第一项；用户可多选服务套餐、填写购买备注，点击「立即支付」二次确认后依次调用 `POST /admin/pay/create` 建单与 `POST /admin/pay/ali-prePay` 获取支付宝表单 HTML，并在隐藏容器中自动触发表单提交跳转支付。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 拍摄服务」（`/activitySet/shotServe`），当后端 `res.path` 包含该路径时在左侧导航可见，通常由活动管理列表页携带 `?id=<活动ID>` 跳转进入。
- **URL 参数**：`query.id`：必填业务上下文，目标活动 ID（赋值给 `activityId`）；缺少该参数时点击「立即支付」会被 `if (!this.activityId) return` 静默拦截。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/shotServe`） · 静态隐藏：`False`
- 静态路由未配置 `meta.hidden`，由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/activitySet/shotServe` 动态决定左侧菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫与 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问。

### 2.3 页内控件门控（`uiElementGuards`）
- 商品价格展示与「市场价」划线价受 `haveDiscount` 控制（`v-if="haveDiscount"` 渲染 `市场价：¥{{ item.originalPrice }}`，主价按 `haveDiscount ? item.goodsPrice : item.originalPrice` 切换）；当前组件内 `haveDiscount` 恒初始化为 `false` 且无变更逻辑。
- 套餐卡片选中边框（`goods_active`）与勾选角标（`icon_show`）受 `selectedGoodsIds.includes(item.goodsId)` 动态控制；「立即支付」按钮受 `:loading="loading"` 控制防重复提交。
- 顶部「返回」按钮在模板中被注释（`#L5`），仅在脚本保留 `returnBack()` 方法。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 3 个后端接口均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 读取 `$route.query.id` 写入 `activityId`，随后调用 `smsRecharge()` 请求 `getGoods({ type: 3 })` 拉取拍摄服务商品列表。（覆盖 `callId`: activitySet__shotServe__c003__getGoods）；结果：`errno === 0` 时更新 `goodsList` 渲染拍摄服务套餐卡片，并在列表非空时默认将首个商品 `goodsList[0].goodsId` 加入 `selectedGoodsIds`。 （证据：`src/views/activity/activityList/shotServe.vue#L68-L71`, `src/views/activity/activityList/shotServe.vue#L123-L133`）

## 四、用户核心交互流

### 多选或取消勾选拍摄服务套餐（`select_shot_goods`）
- **触发入口**：`拍摄服务商品卡片` / `@click="chooseGoods(item)"`（`src/views/activity/activityList/shotServe.vue#L11-L23`）
  1. 条件：点击任意商品卡片时 → 执行 `chooseGoods(item)`，在 `selectedGoodsIds` 中切换添加或移除该 `item.goodsId`。 → 结果：实时更新对应卡片选中高亮样式与勾选角标。 （`src/views/activity/activityList/shotServe.vue#L115-L122`）

### 填写购买备注、创建拍摄服务订单并跳转支付宝支付（`create_order_and_alipay`）
- **触发入口**：`立即支付` / `@click="recharge()"`（`src/views/activity/activityList/shotServe.vue#L37-L42`）
- **前置条件**：路由参数 `activityId`（`$route.query.id`）非空。；至少勾选 1 个拍摄服务套餐（`selectedGoodsIds.length > 0`），否则提示「请先选择拍摄服务！」。；需通过 `$confirm('确定要付款吗？')` 二次确认。
  1. 条件：通过校验并确认付款弹窗后 → 开启按钮 `loading = true`，组装订单参数 `{ shId, goodsId: selectedGoodsIds, activityId, note, payType: 2 }`（`payType=2` 表示支付宝转账），并附加 query 参数 `userId=${this.$getAdminId()}` 调用 `createOrder` 创建订单。（`callId`: activitySet__shotServe__c001__createOrder） → 结果：若建单失败（`res.errno !== 0`）则弹出 `res.errmsg` 警告并关闭 `loading`；成功时获取 `res.data.orderSn` 进入预下单。 （`src/views/activity/activityList/shotServe.vue#L73-L90`, `src/views/activity/activityList/shotServe.vue#L106-L109`）
  2. 条件：仅在 `createOrder` 返回 `res.errno === 0` 时 → 携带 `{ orderSn: res.data.orderSn }` 调用 `aliPrePay` 获取支付宝收银台自动提交表单 HTML。（`callId`: activitySet__shotServe__c002__aliPrePay） → 结果：关闭按钮 `loading`；若 `res2.errno === 0`，将 `res2.data` 写入隐藏容器 `#payForm` 的 `formHtml`，并在 `$nextTick` 中查找到内部 `<form>` 自动执行 `form.submit()` 跳转至支付宝支付页面。 （`src/views/activity/activityList/shotServe.vue#L47`, `src/views/activity/activityList/shotServe.vue#L90-L105`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__shotServe__c001__createOrder` | 立即支付 | `POST /admin/pay/create` | `3ab3bebbf2095bc7d468aa8057310ac77387dc28b60df4ceb6c6cb2ac6ebeab3` | if(!this.selectedGoodsIds.length) return this.$message.warning("请先选择拍摄服务！") | `src/views/activity/activityList/shotServe.vue#L88` |
| `activitySet__shotServe__c002__aliPrePay` | 立即支付 | `POST /admin/pay/ali-prePay` | `7cb2d666b23e2ea59205bdd5bc2d96fd3654b0b3d3a658fbc09c82226e5a2098` | if (res.errno === 0) | `src/views/activity/activityList/shotServe.vue#L94` |
| `activitySet__shotServe__c003__getGoods` | smsRecharge | `GET /admin/pay/goodsList` | `59b036e941bf068ef81f153753627c34fe9e4fd5aa0418f16b4d6bd6fec91c3b` | - | `src/views/activity/activityList/shotServe.vue#L127` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__shotServe__c001__createOrder` | `data.orderSn` | `orderSn` | 是 | - | `src/views/activity/activityList/shotServe.vue#L92` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/activity/activityList/shotServe.vue#L113`）

## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/pay/create`：创建包含所选拍摄服务套餐、活动 ID 与购买备注的待支付订单（`payType=2`）。（`src/views/activity/activityList/shotServe.vue#L79-L89`）
- **[api_mutation]** `POST /admin/pay/ali-prePay`：依据 `orderSn` 发起支付宝预下单，返回用于重定向收银台的表单 HTML。（`src/views/activity/activityList/shotServe.vue#L91-L97`）
- **[external_link]** `Alipay form.submit()`：将 `aliPrePay` 返回的 HTML 表单注入 `#payForm` 后自动执行 `form.submit()`，浏览器导航至支付宝支付页。（`src/views/activity/activityList/shotServe.vue#L47`, `src/views/activity/activityList/shotServe.vue#L97-L104`）
- **[route_navigation]** `$router.go(-1)`：脚本保留 `returnBack()` 关闭页签并回退历史栈的方法，但对应「返回」按钮当前在模板中处于注释状态。（`src/views/activity/activityList/shotServe.vue#L5`, `src/views/activity/activityList/shotServe.vue#L111-L114`）

- **边界/异常**：URL 缺少 `query.id`（`activityId` 为空）时点击「立即支付」 → `recharge()` 首行 `if (!this.activityId) return;` 直接静默退出，界面无任何提示。（`src/views/activity/activityList/shotServe.vue#L69`, `src/views/activity/activityList/shotServe.vue#L74`）
- **边界/异常**：`aliPrePay` 返回非 0 错误码，或 `createOrder` / `aliPrePay` 抛出网络异常 → `aliPrePay` 业务失败时仅关闭 `loading` 未弹出错误提示；若任意 `await` 请求抛出异常（未使用 `try/finally`），`loading` 不会复位导致按钮持续处于加载态；此外用户取消 `$confirm` 时产生的 rejection 未被捕获。（`src/views/activity/activityList/shotServe.vue#L77`, `src/views/activity/activityList/shotServe.vue#L87-L109`）
- **边界/异常**：模板中「返回」按钮被注释且 `haveDiscount` 固定为 `false` → 页面无界面入口触发 `returnBack()`；商品始终按 `item.originalPrice` 原价展示，折扣价与「市场价」划掉价分支当前不会生效。（`src/views/activity/activityList/shotServe.vue#L5`, `src/views/activity/activityList/shotServe.vue#L17-L18`, `src/views/activity/activityList/shotServe.vue#L65`）

## 八、待核实项与不确定性

- 无显式不确定项。
