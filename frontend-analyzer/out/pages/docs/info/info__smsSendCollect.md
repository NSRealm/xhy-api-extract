# `/info/smsSendCollect` — 协会信息 > 短信发送统计

- **`pageId`**：`info__smsSendCollect` · **菜单域**：`info` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/info/smsSendCollect.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L4090-L4098`

## 一、页面概览

「短信发送统计」页（/info/smsSendCollect）位于「协会信息 -> 短信发送统计」，用一张只读表格按短信类型展示发送量，并额外提供「自动触发短信」总开关、逐类型开启/关闭与「短信充值」入口。左侧菜单显隐由后端下发的菜单路径动态重算，与路由准入相互独立：本路由静态声明了 meta.hidden: true 但无 adminPerm，且未列入 whiteList，登录后仍可 URL 直达。页面在 created 内按源码顺序连续发起 /admin/sms/getRecordCountByType（统计列表 + 发送总量 + 短信余量）与 /admin/message/config/autoSmsSwitch（自动开关状态），开关变更分别走 /admin/message/config/updateAutoSmsSwitch 与 /admin/sms/updateSmsCloseById；「短信充值」跳转 finance__smsRecharge，「返回」先关闭当前页签再回退上一页。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「协会信息 -> 短信发送统计」进入 /info/smsSendCollect；父级「协会信息」在路由表中声明了 meta.hidden: true（src/router/index.js L4085-L4088），其最终显隐由 getAddRoute 用子级结果反算，故实际菜单项取决于后端下发的菜单路径。真实业务入口还有「消息通知 -> 短信记录」页（/notice/smsRecord）：「发送记录」Tab 直接渲染共享组件 smsRecordTable 并传 :show-toolbar="true"（src/views/notice/smsRecord.vue L4-L6），组件顶部「短信统计」按钮 @click="smsSendCollect" 执行 $router.push({path: '/info/smsSendCollect'})（src/components/smsRecordTable/smsRecordTable.vue L28-L32、L194-L198）。也可由已登录管理员直接在地址栏访问。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/info/smsSendCollect`） · 静态隐藏：`True`
- 静态路由（src/router/index.js L4090-L4098）声明了 meta.title 为「短信发送统计」与 meta.hidden: true，但没有配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内
- 左侧菜单显隐由 permission.js 的 getAddRoute 按后端返回的角色路径重算（L42-L44）：child.meta.hidden = !checkPathExistence(role, route[i].path, path)，后端下发 /info/smsSendCollect 时置为 false（菜单显示）、未下发时置为 true（菜单不展示）
- 父级「协会信息」的 meta.hidden 在 getAddRoute 中由子级结果反算（L45 记录是否有可见子级、L49 回写）；该计算只影响左侧导航渲染，不参与路由注册与直达判定

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由未列入 src/permission.js 的 whiteList（L158），进入前先做登录态校验（L160-L168）：getShId()、getAdminId()、getAuthorization() 任一为空即 next({path: '/login', query}) 重定向登录页
- 登录后由 ChamberDetail 拉取协会详情并 router.addRoutes 全量注册动态路由，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截（L170-L178）；本路由未声明 adminPerm，因此没有管理员级别拦截，也没有按后端菜单路径做的直达拦截与物理路由裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部「发送总量：{{ costCountTotal }} 条」「短信余量：{{ smsNumber }} 条」均由统计接口返回值渲染，未取到时为 0
- 自动触发短信 el-switch：v-model="autoSmsEnabled"、:disabled="autoSmsSwitchLoading"（请求进行中禁用）、@change="changeAutoSmsSwitch"；其右侧固定说明文案为「关闭后仅保留验证码和人工发送」
- 操作列按钮 v-if="scope.row.id !== 13"（模板写死排除 id=13 的类型，不渲染该按钮），按钮文案 {{ scope.row.close * 1 ? '开启' : '关闭' }}，并叠加 :disabled="!autoSmsEnabled"
- 外层 el-tooltip :disabled="autoSmsEnabled"，仅当自动触发短信关闭时展示提示「自动触发短信已关闭，暂不可操作」
- 发送状态列三态：v-if="scope.row.sendStatus*1 === 1" 显示「正常」、v-else-if="scope.row.sendStatus*1 === 2" 显示「禁用」、v-else-if="scope.row.sendStatus" 显示「余额不足」，三者都不成立时该单元格空白
- 分页组件在模板中被整段注释（L43-L45），列表一次性渲染 resultList 全部数据；「短信充值」「返回」按钮无可见性/禁用条件

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 4 条 xhy-api 后端接口契约（/admin/sms/getRecordCountByType、/admin/sms/updateSmsCloseById、/admin/message/config/autoSmsSwitch、/admin/message/config/updateAutoSmsSwitch），均需经 Spring Security AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装自动注入 shId / branchId 公共参数并附带 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 第一句调用 getList()：以 data 初始化时拍下的 query（{shId: this.$getShId()}）调用 getSmsList，GET /admin/sms/getRecordCountByType（超时 120000ms）；该调用为 then 链、未 await，created 立即继续执行下一句。（覆盖 `callId`: info__smsSendCollect__c001__getSmsList）；结果：res.errno !== 0 时 $message.warning(res.errmsg) 并 return；成功时写入 this.costCountTotal = res.costCountTotal || 0、this.smsNumber = res.smsNumber || 0、this.recordTotal = res.recordTotal || 0，并把 res.resultList 逐项补 index = i + 1 后写入 this.list 渲染表格。 （证据：`src/views/info/smsSendCollect.vue#L70-L73`, `src/views/info/smsSendCollect.vue#L76-L91`, `src/api/sms.js#L59-L61`）
2. **[created]** 条件：无条件 → created 第二句调用 loadAutoSmsSwitch()：组装 {shId: this.$getShId()} 后 await getAutoSmsSwitch，GET /admin/message/config/autoSmsSwitch。两个首屏请求按源码顺序同步发起、对前一个请求无 await 阻塞、异步并发完成。（覆盖 `callId`: info__smsSendCollect__c003__getAutoSmsSwitch）；结果：res.errno !== 0 时 $message.warning(res.errmsg) 后 return，开关保持 data 默认的 true；成功时 this.autoSmsEnabled = !!(res.data && res.data.autoSmsEnabled)；捕获异常时提示「获取自动短信开关状态失败」。该值同时决定操作列按钮是否可点。 （证据：`src/views/info/smsSendCollect.vue#L70-L73`, `src/views/info/smsSendCollect.vue#L130-L144`）

## 四、用户核心交互流

### 切换「自动触发短信」总开关（`flow_toggle_auto_sms`）
- **触发入口**：`自动触发短信 el-switch` / `@change="changeAutoSmsSwitch"`（`src/views/info/smsSendCollect.vue#L11`）
- **前置条件**：:disabled="autoSmsSwitchLoading" 为 false，即当前没有进行中的开关请求；el-switch 的 v-model 已先行把 this.autoSmsEnabled 更新为新的布尔值，随后才触发 change
  1. 条件：仅在 this.autoSmsSwitchLoading 为假时（首行 if (this.autoSmsSwitchLoading) return 防重入） → 先把回滚值记为 const prevStatus = !autoSmsEnabled，组装 {id: this.$getShId(), autoSmsEnabled}（id 取协会 ID），置 this.autoSmsSwitchLoading = true 后 await updateAutoSmsSwitch(params)，以 application/json 提交 POST /admin/message/config/updateAutoSmsSwitch。（`callId`: info__smsSendCollect__c004__updateAutoSmsSwitch） → 结果：res.errno === 0 时提示「操作成功！」并直接 return（保留新状态，不刷新列表）；errno !== 0 时把 this.autoSmsEnabled 回滚为 prevStatus 并 $message.warning(res.errmsg)；捕获异常时只回滚、不再额外提示（axios 响应拦截器已先弹「后台不能连接…」并 reject）；finally 一定把 autoSmsSwitchLoading 置回 false 以恢复开关可操作。 （`src/views/info/smsSendCollect.vue#L146-L167`, `src/api/sms.js#L127-L129`）

### 开启或关闭某类短信模板（`flow_open_close_sms_type`）
- **触发入口**：`{{ scope.row.close * 1 ? '开启' : '关闭' }}（操作列按钮）` / `@click="openOrClose(scope)"`（`src/views/info/smsSendCollect.vue#L31-L40`）
- **前置条件**：该行 id !== 13（模板写死排除 id=13 的类型，不渲染按钮）；:disabled="!autoSmsEnabled" 为 false，即「自动触发短信」总开关处于开启状态；$confirm 二次确认被确认：row.close * 1 为真时提示「您确定要开启该模板吗？」，为假时提示「您确定要关闭该模板吗？关闭后将不会再发送该类型的短信，请谨慎操作！」（type: 'warning'）
  1. 条件：仅在二次确认被确认后 → await openOrCloseSms({shId: this.$getShId(), id: row.id, type: row.close * 1 ^ 1})：按 row.close 与 1 做按位异或取反得到目标开关状态，以 application/x-www-form-urlencoded 提交 POST /admin/sms/updateSmsCloseById（超时 120000ms）。（`callId`: info__smsSendCollect__c002__openOrCloseSms） → 结果：统一用 this.$message[res.errno === 0 ? 'success' : 'warning'](res.errmsg) 按接口返回码展示成功或失败文案。 （`src/views/info/smsSendCollect.vue#L99-L110`, `src/api/sms.js#L63-L66`）
  2. 条件：仅在 res.errno === 0 时（源码为 res.errno === 0 && this.getList()） → 调用 getList() 重新请求 /admin/sms/getRecordCountByType。（`callId`: info__smsSendCollect__c001__getSmsList） → 结果：列表中的关闭/开启文案、发送状态与顶部发送总量、短信余量同步刷新。 （`src/views/info/smsSendCollect.vue#L110`）

### 跳转短信充值（`flow_go_recharge`）
- **触发入口**：`短信充值` / `@click="goSmsRecharge"`（`src/views/info/smsSendCollect.vue#L13`）
  1. 条件：无条件 → goSmsRecharge() 执行 this.$router.push({ path: '/finance/smsRecharge' })，不带任何 query。 → 结果：离开统计页进入财务域的短信充值页，充值主体由全局会话中的协会身份决定，本页不传 shId。 （`src/views/info/smsSendCollect.vue#L93-L97`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/info/smsSendCollect.vue#L14`）
  1. 条件：无条件 → returnBack() 先调用全局方法 this.$closeTagView() 关闭当前页签（内部 commit SET_NEED_REFRESH 与 dispatch delVisitedViews），再执行 this.$router.go(-1) 回退到上一页。 → 结果：当前页签从多页签栏移除并回退到上一个访问过的页面；没有可回退的历史记录时停留在当前页，页签已被关闭。 （`src/views/info/smsSendCollect.vue#L125-L128`, `src/common/index.js#L250-L260`, `src/main.js#L55`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `info__smsSendCollect__c001__getSmsList` | 初始化/加载 | `GET /admin/sms/getRecordCountByType` | `ca43f3e0af3fafc878e6fe486ab25c249c554b56c8ea9adf77e70e8c182e7068` | - | `src/views/info/smsSendCollect.vue#L77` |
| `info__smsSendCollect__c002__openOrCloseSms` | {{ scope.row.close * 1 ? '开启' : '关闭' }} | `POST /admin/sms/updateSmsCloseById` | `408c2824121eb198f5c40b36de9a517b860930819a4fdacebff9e1acda7f31d2` | - | `src/views/info/smsSendCollect.vue#L104-L108` |
| `info__smsSendCollect__c003__getAutoSmsSwitch` | loadAutoSmsSwitch | `GET /admin/message/config/autoSmsSwitch` | `61468dc380165423f7ad390140dfecd407aec0b1eef29721d341caa8a97892cb` | - | `src/views/info/smsSendCollect.vue#L135` |
| `info__smsSendCollect__c004__updateAutoSmsSwitch` | el-switch | `POST /admin/message/config/updateAutoSmsSwitch` | `9dd14bd4e170b0bf63497e704495a3a41d5c8e773c77f533d89e6aa704fb2f48` | if (this.autoSmsSwitchLoading) return; | `src/views/info/smsSendCollect.vue#L155` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `info__smsSendCollect__c001__getSmsList` | `data.resultList` | `resultList` | 是 | - | `src/views/info/smsSendCollect.vue#L80` |
| `info__smsSendCollect__c001__getSmsList` | `data.costCountTotal` | `costCountTotal` | 是 | - | `src/views/info/smsSendCollect.vue#L82` |
| `info__smsSendCollect__c001__getSmsList` | `data.smsNumber` | `smsNumber` | 是 | - | `src/views/info/smsSendCollect.vue#L83` |
| `info__smsSendCollect__c001__getSmsList` | `data.recordTotal` | `recordTotal` | 是 | - | `src/views/info/smsSendCollect.vue#L84` |
| `info__smsSendCollect__c003__getAutoSmsSwitch` | `data.autoSmsEnabled` | `autoSmsEnabled` | 是 | - | `src/views/info/smsSendCollect.vue#L140` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `finance__smsRecharge`（参数：无，`src/views/info/smsSendCollect.vue#L94-L96`）
  - `go` → `-1`（参数：无，`src/views/info/smsSendCollect.vue#L127`）

## 七、副作用与异常边界

- **[api_mutation]** `/admin/message/config/updateAutoSmsSwitch`：切换自动触发短信总开关：按协会 ID（id = $getShId()）写入 autoSmsEnabled，成功不刷新列表，失败回滚开关视觉状态。（`src/views/info/smsSendCollect.vue#L146-L167`, `src/api/sms.js#L127-L129`）
- **[api_mutation]** `/admin/sms/updateSmsCloseById`：逐类型开启/关闭短信模板：按短信类型 id 与其 close 状态按位取反后的 type 写入开关，成功后刷新统计。（`src/views/info/smsSendCollect.vue#L104-L110`, `src/api/sms.js#L63-L66`）
- **[route_navigation]** `/finance/smsRecharge`：「短信充值」执行 $router.push 跳转财务域短信充值页 finance__smsRecharge。（`src/views/info/smsSendCollect.vue#L93-L97`）
- **[route_navigation]** `router.go(-1)`：「返回」先关闭当前页签再回退浏览器历史上一页，目标由访问来源决定。（`src/views/info/smsSendCollect.vue#L126-L127`）
- **[vuex_write]** `Vuex:tagsView（SET_NEED_REFRESH + delVisitedViews）`：$closeTagView() 会 commit SET_NEED_REFRESH 为 true，并按当前 $route 匹配 visitedViews 后 dispatch delVisitedViews 移除该页签。（`src/common/index.js#L250-L260`, `src/views/info/smsSendCollect.vue#L126`）

- **边界/异常**：「自动触发短信」总开关为关闭（autoSmsEnabled === false） → 操作列按钮 :disabled="!autoSmsEnabled" 全部禁用，同时外层 el-tooltip 的 :disabled="autoSmsEnabled" 失效（即提示生效），悬停显示「自动触发短信已关闭，暂不可操作」，无法逐类型开启/关闭。（`src/views/info/smsSendCollect.vue#L33-L38`）
- **边界/异常**：行的 id 为 13（模板写死排除的内置类型） → v-if="scope.row.id !== 13" 不成立，该行不渲染「开启/关闭」按钮，无法通过本页切换该类型短信；源码未定义 id=13 的枚举含义，页面仅提示「关闭后仅保留验证码和人工发送」（L12），其业务语义由后端约定。（`src/views/info/smsSendCollect.vue#L12`, `src/views/info/smsSendCollect.vue#L34-L37`）
- **边界/异常**：开关请求进行中再次拨动自动触发短信开关 → changeAutoSmsSwitch 首行 if (this.autoSmsSwitchLoading) return 直接跳过本次请求；由于 v-model 已先行把 this.autoSmsEnabled 更新为新值、方法内没有回滚，开关视觉状态会停留在新值而服务端未更新；正常交互下 el-switch :disabled="autoSmsSwitchLoading" 已禁用，无入口。（`src/views/info/smsSendCollect.vue#L11`, `src/views/info/smsSendCollect.vue#L147-L153`）
- **边界/异常**：自动开关更新接口返回 errno !== 0 或请求抛异常 → 把 this.autoSmsEnabled 回滚为 prevStatus（即本次翻转前的值）；errno 分支额外 $message.warning(res.errmsg)；网络/HTTP 异常分支本方法只回滚、不再额外提示（axios 响应拦截器已先弹「后台不能连接，请检查网络或联系协会易系统管理员」并 reject）；finally 恢复 autoSmsSwitchLoading 为 false。（`src/views/info/smsSendCollect.vue#L156-L166`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：用户取消逐类型开关的二次确认，或 openOrCloseSms 抛异常 → openOrClose 外层 try/catch 的 catch 块为空：取消二次确认与请求异常都不会触发本页后续逻辑（不额外提示、不刷新、界面保持原状态）；其中网络/HTTP 异常时 axios 响应拦截器已先弹出「后台不能连接，请检查网络或联系协会易系统管理员」并 reject，空 catch 只是不再补充提示。（`src/views/info/smsSendCollect.vue#L100-L113`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：自动开关状态查询失败（res.errno !== 0） → 提示 res.errmsg 后直接 return，this.autoSmsEnabled 保持 data 默认的 true，因此操作列按钮仍可点击（前端并未按失败态降级为不可操作）。（`src/views/info/smsSendCollect.vue#L65`, `src/views/info/smsSendCollect.vue#L136-L139`）
- **边界/异常**：统计接口返回 res.errno !== 0 → getList 提示 res.errmsg 后 return，不覆盖 list / costCountTotal / smsNumber / recordTotal，页面保留上一次数据或空表。（`src/views/info/smsSendCollect.vue#L78`）
- **边界/异常**：方法与分页 → handleSizeChange / handleCurrentChange 已定义，但模板中的 el-pagination 被整段注释（L43-L45），两者无任何绑定入口、不可达（死代码）；列表一次性渲染接口返回的全部 resultList，不分页。（`src/views/info/smsSendCollect.vue#L43-L45`, `src/views/info/smsSendCollect.vue#L115-L123`）
- **边界/异常**：recordTotal（总记录数）字段 → 接口返回的 data.recordTotal 被写入 this.recordTotal，但模板未使用该字段，属预留数据，页面上看不到「总记录数」展示。（`src/views/info/smsSendCollect.vue#L64`, `src/views/info/smsSendCollect.vue#L84`）
- **边界/异常**：统计列表请求发生网络/HTTP 异常（Promise 被 reject） → getList 的 getSmsList(this.query).then(...) 没有 catch：axios 响应拦截器先弹「后台不能连接，请检查网络或联系协会易系统管理员」并 reject（src/plugins/axios.js L177-L196），随后 .then 不执行，list / costCountTotal / smsNumber / recordTotal 保持原值，该 rejection 未被捕获；openOrClose 成功后 L110 的 res.errno === 0 && this.getList() 触发的同一条链同样没有 catch。（`src/views/info/smsSendCollect.vue#L76-L91`, `src/views/info/smsSendCollect.vue#L110`, `src/plugins/axios.js#L177-L196`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：发送状态三态与开关文案均直接依赖后端原始字段：sendStatus 按 *1 === 1 / *1 === 2 / 其余 truthy 判定「正常/禁用/余额不足」，close 仅按 close * 1 做真假反义渲染（close 为真显示「开启」），页面内无对应枚举常量或注释定义，语义由后端约定。（`src/views/info/smsSendCollect.vue#L24-L29`, `src/views/info/smsSendCollect.vue#L36`）
- **[runtime_dependent]**（`refId=None`）：查询用的 shId 在 data() 初始化时以 this.query = {shId: this.$getShId()} 一次性拍快照，之后 getList 始终复用该快照；而写操作（openOrClose / changeAutoSmsSwitch / loadAutoSmsSwitch）每次调用时重新取 this.$getShId()。若同一页签内切换协会/分会身份，列表查询与写入可能使用不同的协会 ID。（`src/views/info/smsSendCollect.vue#L56-L59`, `src/views/info/smsSendCollect.vue#L77`, `src/views/info/smsSendCollect.vue#L104-L107`）
