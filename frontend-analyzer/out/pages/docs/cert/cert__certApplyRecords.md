# `/cert/certApplyRecords` — 证书管理 > 证书申领

- **`pageId`**：`cert__certApplyRecords` · **菜单域**：`cert` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/cert/certApplyRecords.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3240-L3247`

## 一、页面概览

「证书申领」页（/cert/certApplyRecords）位于「证书管理 -> 证书申领」，用于查看会员提交的证书申领单（证书图片、申领人/收件人、手机号、收货地址、申领时间、快递单号）并为已填收货地址的申领单发货或修改快递单号。本路由的左侧菜单显隐由后端 res.path 动态重算，仅影响左侧导航，不影响已登录用户的 URL 直达（无 meta.adminPerm）。首屏 created 调用 GET /admin/cert/applyRecords 加载列表；行内「发货 / 修改」按钮打开「订单发货」弹窗，弹窗「确定」经 expressNo 非空校验后提交 POST /admin/cert/updateExpressNo，成功即关闭弹窗并重新拉取列表。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「证书管理 -> 证书申领」进入 /cert/certApplyRecords。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/cert/certApplyRecords`） · 静态隐藏：`False`
- 路由以 asyncRouterMap 子路由声明（path: 'certApplyRecords'、name: 'certApplyRecords'，meta 仅含 title: '证书申领'），未设置静态隐藏标记，也没有 meta.adminPerm
- 左侧菜单显隐由 permission.js 的 getAddRoute 第 42–44 行在拿到后端菜单后动态重算 child.meta.hidden：按 checkPathExistence(role, 父级 path, '/cert/certApplyRecords') 判定，后端返回该路径时左侧菜单显示、未返回时隐藏（仅影响导航展示）
- 本页不在 permission.js 的硬编码隐藏名单内，也无 hardcodedHiddenOverrides 覆盖

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- requiresLogin 为真且本路由不在 permission.js 的 whiteList 白名单数组内：beforeEach 先放行白名单（第 158 行），随后校验 getShId() / getAdminId() / getAuthorization() 三者齐备（第 160 行），任一缺失即 next({path: '/login'})
- 登录后动态路由整体 addRoutes 注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截直达；本路由未声明 adminPerm，因此不按后端菜单路径拦截 URL 直达，也无 proRouter 物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 证书图片列仅在 v-if="scope.row.certImg" 成立时渲染 el-image，绑定 :preview-src-list="[scope.row.certImg]" 支持点击放大预览，:src 经 cosW(500) 过滤器处理
- 快递单号列固定显示 scope.row.expressNo 文本，并在 v-if="scope.row.addressId" 成立时才渲染行内按钮，按钮文案按 {{ scope.row.expressNo ? '修改' : '发货' }} 切换
- 「订单发货」弹窗由 :visible.sync="sendObj.vis" 控制，标题「订单发货」、:close-on-click-modal="false"（点击遮罩不关闭），底部「确定」按钮带 v-prevent-re-click 防重复提交
- 顶部「订单」筛选下拉（orderStatus / orderStatusOption）在模板第 5–12 行整段注释，页面当前无该筛选项

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：2 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 2 条 xhy-api 后端接口契约（GET /admin/cert/applyRecords、POST /admin/cert/updateExpressNo），二者均需经 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装自动注入 shId / branchId 并附加 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created() 调用 this.getList()；getList 为 async 方法，组装参数 {shId: this.$getShId(), page: this.page（data 初值 1）、size: this.size（data 初值 20）}，先置 this.tableLoading = true，再 await certApplyRecords(params)（有 await，响应回来才继续后续赋值）。（覆盖 `callId`: cert__certApplyRecords__c001__certApplyRecords）；结果：res.errno !== 0 时 this.$message.warning(res.errmsg) 并提前返回；成功时 this.list = res?.data?.list || []、this.total = res?.data?.total || 0、this.tableLoading 置 false，首屏渲染第 1 页（每页 20 条）证书申领记录。 （证据：`src/views/cert/certApplyRecords.vue#L121-L123`, `src/views/cert/certApplyRecords.vue#L126-L139`）

## 四、用户核心交互流

### 打开发货/修改快递单号弹窗（`flow_open_express_dialog`）
- **触发入口**：`{{ scope.row.expressNo ? '修改' : '发货' }}` / `@click="sendClick(scope.row)"`（`src/views/cert/certApplyRecords.vue#L36`）
- **前置条件**：行数据 scope.row.addressId 存在（v-if="scope.row.addressId" 成立才渲染该按钮）
  1. 条件：点击行内按钮时 → sendClick(row) 在 try 中重置 this.sendObj = {vis: true, applyId: row.id, expressNo: row.expressNo || '', address: row.address || '', username: row.username || '', mobile: row.mobile || ''}，从而打开「订单发货」弹窗并回填收件地址、收件人、手机号与当前快递单号。 → 结果：弹窗展示该申领单的发货信息，快递单号输入框（v-model="sendObj.expressNo"）可录入或修改单号。 （`src/views/cert/certApplyRecords.vue#L146-L159`, `src/views/cert/certApplyRecords.vue#L48-L64`）

### 确定发货并保存快递单号（`flow_confirm_send`）
- **触发入口**：`确定` / `@click="confirmSend"`（`src/views/cert/certApplyRecords.vue#L66`）
- **前置条件**：「订单发货」弹窗已打开（sendObj.vis = true）；快递单号输入框 v-model="sendObj.expressNo" 已录入，否则方法内直接警告中止；「确定」按钮带 v-prevent-re-click 指令，短时间重复点击被拦截
  1. 条件：点击「确定」且 this.sendObj.expressNo 为空时 → confirmSend() 首行执行 if (!this.sendObj.expressNo) return this.$message.warning('请输入快递单号！')。 → 结果：不发包，弹出警告「请输入快递单号！」，弹窗保持打开。 （`src/views/cert/certApplyRecords.vue#L162-L163`）
  2. 条件：仅在 this.sendObj.expressNo 非空时 → await certUpdateExpressNo({applyId: this.sendObj.applyId, expressNo: this.sendObj.expressNo}) 提交 POST /admin/cert/updateExpressNo（表单编码）。（`callId`: cert__certApplyRecords__c002__certUpdateExpressNo） → 结果：按 res.errno 选择 $message.success 或 $message.warning 提示 res.errmsg。 （`src/views/cert/certApplyRecords.vue#L164-L169`）
  3. 条件：仅在 res.errno === 0 时 → 把 this.sendObj.vis 置 false 关闭弹窗，并调用 this.getList() 重新请求 /admin/cert/applyRecords 刷新列表。（`callId`: cert__certApplyRecords__c001__certApplyRecords） → 结果：弹窗关闭，列表回显最新的快递单号，行内按钮文案由「发货」变为「修改」。 （`src/views/cert/certApplyRecords.vue#L169-L173`）

### 取消发货弹窗（`flow_cancel_send`）
- **触发入口**：`取 消` / `@click="sendObj.vis = false"`（`src/views/cert/certApplyRecords.vue#L67`）
- **前置条件**：「订单发货」弹窗已打开
  1. 条件：无条件 → 直接把 sendObj.vis 置 false 关闭弹窗，不调用任何接口；已输入的快递单号不作保存，下次 sendClick 会用行数据重新覆盖。 → 结果：放弃本次发货/修改，列表数据不变。 （`src/views/cert/certApplyRecords.vue#L67`, `src/views/cert/certApplyRecords.vue#L146-L155`）

### 分页浏览申领记录（`flow_pagination`）
- **触发入口**：`分页器（页码 / 每页条数）` / `@current-change="getList" @size-change="_search"`（`src/views/cert/certApplyRecords.vue#L41-L45`）
- **前置条件**：每页条数候选由全局混入 src/common/mixins/commonMixins.js 的 pageSizeArrayMixin（[10,20,50,100]）提供（src/main.js 第 63 行 Vue.mixin 注册），并非本页局部混入 src/common/mixin.js；分页 total 取自 applyRecords 的 res.data.total
  1. 条件：切换页码时 → current-change 经 :current-page.sync 更新 page 后直接绑定 getList()，按当前 size 请求对应页。（`callId`: cert__certApplyRecords__c001__certApplyRecords） → 结果：列表切换到目标页数据。 （`src/views/cert/certApplyRecords.vue#L41-L45`）
  2. 条件：切换每页条数时 → size-change 绑定 _search()：先 this.page = 1，再调用 this.getList()（与 current-change 直接绑定 getList 不同，这里会重置回第一页）。（`callId`: cert__certApplyRecords__c001__certApplyRecords） → 结果：列表以新的每页条数从第 1 页重新加载。 （`src/views/cert/certApplyRecords.vue#L141-L144`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `cert__certApplyRecords__c001__certApplyRecords` | 初始化/加载 | `GET /admin/cert/applyRecords` | `cf520cca537f926a80562b255a2fb5862206e36933a4c73d21a1c1308f74ec3f` | - | `src/views/cert/certApplyRecords.vue#L134` |
| `cert__certApplyRecords__c002__certUpdateExpressNo` | 确定 | `POST /admin/cert/updateExpressNo` | `0088f614b4bd424b5182734ab8ce2332721c2e798d1aa698025a1acc406375f7` | if (!this.sendObj.expressNo) return this.$message.warning('请输入快递单号！') | `src/views/cert/certApplyRecords.vue#L165-L168` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `cert__certApplyRecords__c001__certApplyRecords` | `data.list` | `list` | 是 | - | `src/views/cert/certApplyRecords.vue#L136` |
| `cert__certApplyRecords__c001__certApplyRecords` | `data.total` | `total` | 是 | - | `src/views/cert/certApplyRecords.vue#L137` |

## 六、共享组件与跨页跳转


## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/cert/updateExpressNo`：「订单发货」弹窗点「确定」后写入申领单的快递单号（applyId + expressNo），成功后关闭弹窗并刷新列表。（`src/views/cert/certApplyRecords.vue#L162-L173`）

- **边界/异常**：点击「确定」但快递单号为空（!this.sendObj.expressNo） → warning「请输入快递单号！」并直接 return，不发包、弹窗保持打开。（`src/views/cert/certApplyRecords.vue#L163`）
- **边界/异常**：POST /admin/cert/updateExpressNo 返回 res.errno !== 0 → $message.warning(res.errmsg) 提示失败；因只在 errno === 0 分支关闭弹窗与刷新列表，弹窗保持打开可修改后重试。（`src/views/cert/certApplyRecords.vue#L169-L173`）
- **边界/异常**：GET /admin/cert/applyRecords 返回 res.errno !== 0 → return this.$message.warning(res.errmsg) 提前返回：this.list / this.total 不更新且 this.tableLoading 未复位（仍为 true），表格持续 loading。（`src/views/cert/certApplyRecords.vue#L134-L138`）
- **边界/异常**：GET /admin/cert/applyRecords 在请求层失败（网络断开 / HTTP 非 2xx），而非返回业务 errno !== 0 → getList 内 let res = await certApplyRecords(params) 没有 try/catch，created 中 this.getList() 也未接 .catch：非 401/556 的 HTTP 异常先由全局 axios 响应拦截器弹「后台不能连接，请检查网络或联系协会易系统管理员」再 reject（src/plugins/axios.js 第 177–196 行），401/556 则走 handleSessionExpiration；页面侧 this.list / this.total 不更新、this.tableLoading 停在 true（表格持续 loading），该 Promise 拒绝成为未捕获 rejection。（`src/views/cert/certApplyRecords.vue#L121-L123`, `src/views/cert/certApplyRecords.vue#L126-L139`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：POST /admin/cert/updateExpressNo 在请求层失败（网络断开 / HTTP 非 2xx），而非返回业务 errno !== 0 → confirmSend 的 try/catch 会吞掉该 rejection，catch 内只执行 console.error(e)：页面不再追加提示、不关闭「订单发货」弹窗、不回滚 sendObj.expressNo、也不刷新列表；用户可见的提示仅来自全局 axios 响应拦截器（非 401/556 为网络错误提示，401/556 为会话过期处理），与业务 errno !== 0 时弹 warning 并保持弹窗不同。（`src/views/cert/certApplyRecords.vue#L162-L177`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：GET /admin/cert/applyRecords 或 POST /admin/cert/updateExpressNo 返回 HTTP 200 但响应体 res.errno 为 401 / 556（会话失效） → 除页面按 errno !== 0 弹 warning（列表 loading 卡住 / 发货弹窗保持打开）外，全局 axios 响应拦截器还会按 needLogoutErrno=[401,556] 触发 handleSessionExpiration：清会话、提示「登录过期，请重新登录！」、1 秒后 router.push('/login')（src/plugins/axios.js 第 78 行、第 172–174 行、第 104–127 行），页面随后被强制跳走，不会停留在当前列表或弹窗重试。（`src/plugins/axios.js#L78-L127`, `src/plugins/axios.js#L172-L174`, `src/views/cert/certApplyRecords.vue#L134-L138`, `src/views/cert/certApplyRecords.vue#L169-L177`）
- **边界/异常**：行数据 scope.row.addressId 为空 → 「发货 / 修改」按钮不渲染（v-if="scope.row.addressId"），该申领记录无法在本页录入快递单号。（`src/views/cert/certApplyRecords.vue#L33-L38`）
- **边界/异常**：行数据 certImg 为空 → 该行不渲染 el-image，证书图片列留空；有图片时可点击放大预览。（`src/views/cert/certApplyRecords.vue#L20-L27`）
- **边界/异常**：脚本残留未绑定代码 → 顶部「订单」筛选下拉（orderStatus / orderStatusOption）在模板第 5–12 行整段注释且 data 中无对应字段；data 内的 type / certType / certForm / showtemplateUrlVis / templateId / userTempType / keyword 与从 @/api/pay 导入的 getShipAddress 均无模板或逻辑引用，属无入口死代码（未绑定）。（`src/views/cert/certApplyRecords.vue#L5-L12`, `src/views/cert/certApplyRecords.vue#L75-L77`, `src/views/cert/certApplyRecords.vue#L95-L117`）

## 八、待核实项与不确定性

- **[dynamic_url_partial]**（`refId=None`）：证书图片地址由模板过滤器 `certImg | cosW(500)` 在渲染期拼接（含 COS 域名与尺寸参数），后端仅返回 certImg 原值，最终可访问 URL 依赖过滤器内部规则与全局响应体的 CDN 域名替换。（`src/views/cert/certApplyRecords.vue#L22-L25`）
