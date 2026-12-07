# `/finance/wxRecord` — 财务管理 > 支付流水

- **`pageId`**：`finance__wxRecord` · **菜单域**：`finance` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/finance/wxRecord.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2668-L2676`

## 一、页面概览

「支付流水」页（/finance/wxRecord）位于「财务管理 -> 支付流水」，展示微信支付与对公转账的交易流水明细（订单号、金额、交易日期、姓名、单位名称、手机号、支付状态、状态）以及当前筛选条件下的收入金额与退款金额汇总。左侧菜单显隐由后端返回的角色路由 res.path 动态重算，登录后可直接用 URL 访问，本路由无 meta.adminPerm 级别限制。核心交互为：支付方式/状态/日期区间/类别事项（共享组件 chose-matter）/分支机构多维筛选（change 即触发 200ms 防抖查询）、翻页与切换每页条数、按当前筛选条件导出（先二次确认，成功后整窗跳转到后端返回的下载地址）。后端仅 2 条接口：GET /admin/pay_notify/wxPayRecordList 与 GET /admin/pay_notify/exportWxPayRecord，均需 Bearer Token 鉴权。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「财务管理 -> 支付流水」进入 /finance/wxRecord；页面无对外跳转，导出通过 window.location.href 跳转到后端返回的文件地址。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/finance/wxRecord`） · 静态隐藏：`True`
- 路由在 asyncRouterMap 中静态声明 meta.hidden: true（staticHidden 为真），未配置 meta.adminPerm，也不在 permission.js 的 whiteList 与任何硬编码隐藏名单内。
- 运行时由 permission.js 第 42–44 行按后端返回的角色路由重算 child.meta.hidden：child.meta.adminPerm 为空时取 !checkPathExistence(role, '/finance', '/finance/wxRecord')，后端 res.path 含该路径则左侧菜单显示、未含则隐藏——该重算只决定左侧导航显隐。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 集合（['/printf', '/certAutoForNode', '/member-view-iframe', '/audit-user-iframe', '/subFormList']）内，进入前必须先通过登录态校验：getShId()/getAdminId()/getAuthorization() 任一为空即 next({path:'/login'})。
- 登录态就绪后动态路由由 addRoutes 全量注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截；本路由 meta 中不含 adminPerm，因此不会因后端未下发该菜单路径而被拦截，菜单路径只影响第一层左侧导航显隐。

### 2.3 页内控件门控（`uiElementGuards`）
- 分支机构筛选下拉仅在 v-if="!branchIdMixin && haveBranch" 成立时渲染（当前管理员未绑定分会且协会存在分会），否则整块不显示、branchId 保持初值 ''。
- 类别/事项输入框在 [1,7].includes(matterObj.orderType)（会费缴纳、入会申请）时 :disabled，即这两种订单类型下只能按类型筛选、不能输入具体事项名。
- 状态列当 scope.row.status === '退款' 时文字标橙（:style="scope.row.status === '退款' ? `color: orange;` : ''"）。
- 金额列仅在 scope.row.totalFee 为真时渲染「xx.xx 元」，为 0/空则显示空白。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：2 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联 2 条 xhy-api 后端接口契约（/admin/pay_notify/wxPayRecordList 与 /admin/pay_notify/exportWxPayRecord），均需经 org.springframework.security.web.authentication.AuthenticationFilter 配合 com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装自动注入 shId 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件 → 组件 mixins 声明为 [mixin, pageStateMixin]，pageStateMixin 的 created 先于组件自身 created 执行：以 this.$route.fullPath 为 key 从 Vuex pageCommonState 还原同名字段到实例；src/common/mixin.js 注入 branchIdMixin/haveBranch（getLocal('branchId') * 1、getLocal('haveBranch') * 1）以及 branchListMixin/chamberDisplayName/chamberTypeMixin 三个 mapGetters。；结果：本页未声明 needSetDataKeyMixin，还原阶段没有字段被覆盖；页内 computed branchList 依赖的 branchListMixin 来自 Vuex getters，分支机构下拉的候选项由此确定。 （证据：`src/common/pageStateMixin.js#L10-L20`, `src/common/mixin.js#L25-L26`, `src/common/mixin.js#L286-L290`, `src/views/finance/wxRecord.vue#L83-L86`）
2. **[created]** 条件：无条件 → async created() 中调用 this.getList()（未 await、无串行依赖）：getList 先由 setDateParams() 组装 shId=$getShId()、page、limit=size、subjectId/orderType（来自 matterObj）、payType/branchId/flowType（三者在 data 中的初值均为 ''，`?? null` 只兜底 null/undefined，故未选时仍以空字符串上送，不会变成 null），再从 timePickArr 解出 startTime/endTime 默认 ''，随后 await wxPayRecordList(params) 请求 /admin/pay_notify/wxPayRecordList。（覆盖 `callId`: finance__wxRecord__c002__wxPayRecordList）；结果：res.errno === 0 时 list = (res?.data?.list || []).map(...) 且逐行补 index = (this.page - 1) * this.size + index + 1，同时回写 total = res?.data?.count || 0、income = res?.data?.income || 0、refund = res?.data?.refund || 0；errno !== 0 时 $message.warning(res.errmsg) 并 return，列表与汇总保持初值。 （证据：`src/views/finance/wxRecord.vue#L137-L139`, `src/views/finance/wxRecord.vue#L178-L193`, `src/views/finance/wxRecord.vue#L194-L206`）

## 四、用户核心交互流

### 按支付方式/状态/日期区间/分支机构筛选流水（`flow_filter_basic`）
- **触发入口**：`支付方式（微信支付 / 对公转账）、状态（收入 / 支出）、交易日期区间、分支机构下拉` / `@change="_search"`（`src/views/finance/wxRecord.vue#L10-L14`, `src/views/finance/wxRecord.vue#L19-L23`, `src/views/finance/wxRecord.vue#L30-L33`, `src/views/finance/wxRecord.vue#L35-L40`）
- **前置条件**：分支机构下拉仅在 !branchIdMixin && haveBranch 时渲染；其选项由 computed branchList 产生：先固定「全部（branchId=''）」与「协会名称（branchId=0）」，再拼接 branchListMixin.filter(item => item.branchType !== 3)；支付方式选项 payTypeOpt 为 [{value:-1,label:'微信支付'},{value:3,label:'对公转账'}]，状态选项 flowTypeOpt 为 [{value:1,label:'收入'},{value:2,label:'支出'}]，两者均带 clearable
  1. 条件：无条件 → _search 是 debounce(function () { this.page = 1; this.getList() }, 200)：任一筛选项 change 都会把页码复位为 1 并重新请求 /admin/pay_notify/wxPayRecordList，200ms 内的连续改选只发最后一次；请求参数由 setDateParams 统一组装（payType/branchId/flowType 未选时保持 ''，`?? null` 不改变空串、原样上送；subjectId/orderType 取 matterObj，startTime/endTime 取 timePickArr）。 → 结果：列表行与顶部「收入金额」「退款金额」汇总按新筛选条件刷新。 （`src/views/finance/wxRecord.vue#L154-L157`, `src/views/finance/wxRecord.vue#L178-L193`）

### 按类别/事项与订单类型筛选流水（`flow_filter_matter`）
- **触发入口**：`类别/事项（chose-matter：前置订单类型下拉 + 事项名称自动补全）` / `@selectSubject="selectSubject" @clearSelectSubject="clearSelectSubject" @changeOrderType="clearSelectSubject"`（`src/views/finance/wxRecord.vue#L28-L29`, `src/components/util/choseMatter.vue#L4-L12`）
- **前置条件**：chose-matter 绑定 :matterObj="matterObj"（含 subjectName/subjectId/orderType），父页通过事件回写 subjectId 并触发查询；事项名称输入框（el-autocomplete）在 [1,7].includes(matterObj.orderType) 时 :disabled（其 prepend 槽里的订单类型下拉仍可切换）
  1. 条件：仅在用户从自动补全候选中选中一项（chose-matter emit selectSubject）时 → selectSubject(item) 把 item.subjectId || '' 写入 this.matterObj.subjectId，随后调用 this._search()。 → 结果：setDateParams 中 subjectId 变为所选事项，列表按该事项重新查询。 （`src/views/finance/wxRecord.vue#L142-L145`, `src/components/util/choseMatter.vue#L89-L92`）
  2. 条件：仅在清空事项输入框（@clear）或切换订单类型（@changeOrderType）时 → clearSelectSubject() 把 matterObj.subjectId 与 matterObj.subjectName 同时置空，随后调用 this._search()。 → 结果：恢复不限事项的流水结果；切换订单类型同样走该分支，避免残留旧事项过滤。 （`src/views/finance/wxRecord.vue#L147-L151`, `src/components/util/choseMatter.vue#L94-L101`）
  3. 条件：仅在用户在事项输入框输入关键字（触发 el-autocomplete 的 :fetch-suggestions）时 → chose-matter 内部 searchSubjectName(title, cb) → getLastSignInfos(title)：调用 src/api/signUp.js#lastSignInfos，参数 { shId: this.$getShId(), type: typeMap[this.matterObj.orderType] || null, title }（typeMap 为 {3:1, 5:2, 6:3}），把返回项映射 value = item.title 并在首位插入「全部事项」。 → 结果：下拉候选项随输入实时刷新，供用户选择具体事项；该请求由共享组件内部发起，不计入本页 2 条 apiCalls。 （`src/components/util/choseMatter.vue#L4-L12`, `src/components/util/choseMatter.vue#L56-L87`）

### 翻页与切换每页条数（`flow_pagination`）
- **触发入口**：`分页条（layout: total, sizes, prev, pager, next）` / `@size-change="handleSizeChange" @current-change="handleCurrentChange"`（`src/views/finance/wxRecord.vue#L69-L72`）
  1. 条件：无条件 → handleSizeChange(size) 先 this.size = size 再 this.getList()；handleCurrentChange(page) 先 this.page = page 再 this.getList()（两处都显式回写后重新请求列表）。 → 结果：列表按新的 page/size 重新渲染，行序号按 (this.page - 1) * this.size + index + 1 重算；顶部收入/退款汇总取后端同一响应中的 income/refund。 （`src/views/finance/wxRecord.vue#L159-L166`, `src/views/finance/wxRecord.vue#L199-L205`）

### 按当前筛选条件导出支付流水（`flow_export_records`）
- **触发入口**：`导出` / `@click="exportWxRecord"`（`src/views/finance/wxRecord.vue#L42`）
- **前置条件**：先弹 this.$confirm('您确定要导出当前搜索的记录吗？', '提示', {type: 'warning'})，取消则 await 抛出 rejection，后续导出请求与跳转都不执行
  1. 条件：仅在二次确认通过后 → let params = this.setDateParams()（与列表同源的筛选参数，含 page/limit、subjectId/orderType、payType/branchId/flowType、startTime/endTime），随后 let res = await exportWxPayRecord(params) 发出 GET /admin/pay_notify/exportWxPayRecord。（`callId`: finance__wxRecord__c001__exportWxPayRecord） → 结果：后端按当前筛选条件与分页参数生成导出文件并返回下载地址（res.data）。 （`src/views/finance/wxRecord.vue#L168-L172`, `src/views/finance/wxRecord.vue#L178-L193`）
  2. 条件：仅在 res.errno === 0 且 res.data 非空时 → 先 if (res.errno !== 0) return this.$message.warning(res.errmsg)；通过后 if (res.data) window.location.href = res.data 整窗跳转到后端返回的下载地址。 → 结果：浏览器直接下载导出文件；res.data 为空则既不提示也不跳转。 （`src/views/finance/wxRecord.vue#L174-L175`）

### 导出前二次确认（取消即中止）（`flow_export_confirm_guard`）
- **触发入口**：`确认框「提示 / 您确定要导出当前搜索的记录吗？」` / `await this.$confirm('您确定要导出当前搜索的记录吗？', '提示', {type: 'warning'})`（`src/views/finance/wxRecord.vue#L169`）
  1. 条件：仅在用户点「取消」时 → await this.$confirm 抛出 'cancel' rejection 后，exportWxPayRecord 内没有 try/catch，函数立即中断，setDateParams 与 exportWxPayRecord 都不会执行；该拒绝由 Vue 全局 errorHandler（main.js 第 75 行注册的 src/watchError.js）按 $confirm 取消的 'cancel' / 'close' 白名单静默忽略，既无页面提示也不上报异常。 → 结果：不产生导出请求、不下载文件，页面停留在当前筛选结果。 （`src/views/finance/wxRecord.vue#L168-L172`, `src/main.js#L75`, `src/watchError.js#L23-L39`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `finance__wxRecord__c001__exportWxPayRecord` | 导出 | `GET /admin/pay_notify/exportWxPayRecord` | `431935e88afedec305fe6dad9a89dbd1bbb844eec8de5baa0ac9ae1c5a9ee24b` | - | `src/views/finance/wxRecord.vue#L172` |
| `finance__wxRecord__c002__wxPayRecordList` | 初始化/加载 | `GET /admin/pay_notify/wxPayRecordList` | `60ede2f313956deac07a9ae5e149d0e1d291fcfee00656162bd7bcd4db96b000` | - | `src/views/finance/wxRecord.vue#L197` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `finance__wxRecord__c002__wxPayRecordList` | `data.list` | `list` | 是 | - | `src/views/finance/wxRecord.vue#L199` |
| `finance__wxRecord__c002__wxPayRecordList` | `data.count` | `count` | 是 | - | `src/views/finance/wxRecord.vue#L203` |
| `finance__wxRecord__c002__wxPayRecordList` | `data.income` | `income` | 是 | - | `src/views/finance/wxRecord.vue#L204` |
| `finance__wxRecord__c002__wxPayRecordList` | `data.refund` | `refund` | 是 | - | `src/views/finance/wxRecord.vue#L205` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__util__choseMatter`（`src/components/util/choseMatter.vue`，确定性：`confirmed`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__util__choseMatter`：筛选区右侧挂载共享组件 chose-matter（:matterObj="matterObj"），内部为「类别/事项」订单类型下拉 + 事项名称 el-autocomplete；输入时经 src/api/signUp.js#lastSignInfos 拉取候选，选中/清空/切类型分别向父页 emit selectSubject / clearSelectSubject / changeOrderType，三类事件都最终落到 _search 重新查询。（`src/views/finance/wxRecord.vue#L28-L29`, `src/components/util/choseMatter.vue#L1-L14`, `src/components/util/choseMatter.vue#L56-L101`）
- **[file_export]** `/admin/pay_notify/exportWxPayRecord`：按当前筛选条件（含分页 page/limit）导出支付流水文件，是页面唯一的导出能力，需先经 $confirm 二次确认。（`src/views/finance/wxRecord.vue#L168-L175`）
- **[external_link]** `window.location.href = res.data`：导出接口成功后把整窗地址改写为后端返回的下载 URL（非新标签页、非 $router 跳转），浏览器据此直接下载文件。（`src/views/finance/wxRecord.vue#L175`）
- **[vuex_write]** `Vuex:PAGE_COMMON_STATE`：页面销毁时 pageStateMixin.beforeDestroy 以 $route.fullPath 为 key 组装 needSetDataKeyMixin 指定字段并 commit('PAGE_COMMON_STATE')；本页未声明 needSetDataKeyMixin，因此只提交空占位对象，筛选条件不会被缓存。（`src/common/pageStateMixin.js#L22-L28`, `src/common/pageStateMixin.js#L35-L39`, `src/views/finance/wxRecord.vue#L86`）
- **[other]** `debounce(_search, 200)`：支付方式/状态/日期区间/分支机构下拉与 chose-matter 的事件全部汇聚到 200ms 防抖的 _search，连续操作只触发最后一次查询。（`src/views/finance/wxRecord.vue#L154-L157`）

- **边界/异常**：/admin/pay_notify/wxPayRecordList 返回 errno !== 0 → return this.$message.warning(res.errmsg)，list/total/income/refund 保持上一次的值，不覆盖界面数据。（`src/views/finance/wxRecord.vue#L197-L198`）
- **边界/异常**：列表接口抛出网络异常 → getList 内无 try/catch，且 async created 中 this.getList() 未 await，异常只会形成未捕获的 Promise 拒绝；全局 axios 响应拦截器会先 ELEMENT.Message 提示「后台不能连接，请检查网络或联系协会易系统管理员」再 reject，本页不再追加自己的错误提示，list/total/income/refund 保持原状。（`src/views/finance/wxRecord.vue#L137-L139`, `src/views/finance/wxRecord.vue#L194-L206`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：导出二次确认被取消 → await this.$confirm 抛出 'cancel' rejection，exportWxPayRecord 与 window.location.href 均不执行；该拒绝被 Vue 全局 errorHandler 按 $confirm 取消白名单静默忽略，不产生页面提示或异常上报。（`src/views/finance/wxRecord.vue#L168-L172`, `src/main.js#L75`, `src/watchError.js#L23-L39`）
- **边界/异常**：/admin/pay_notify/exportWxPayRecord 返回 errno !== 0 → return this.$message.warning(res.errmsg)，不跳转下载地址。（`src/views/finance/wxRecord.vue#L174`）
- **边界/异常**：导出接口成功但 res.data 为空 → if (res.data) 不成立，既不提示也不跳转，页面保持当前流水列表。（`src/views/finance/wxRecord.vue#L175`）
- **边界/异常**：当前管理员已绑定分会（branchIdMixin 非 0）或协会无分会（haveBranch 为 0） → 分支机构筛选下拉整体不渲染（v-if="!branchIdMixin && haveBranch" 不成立），branchId 保持 data 初值 ''，查询参数里 branchId 因而以空字符串 '' 上送（`?? null` 不改变空串）。（`src/views/finance/wxRecord.vue#L35-L40`, `src/views/finance/wxRecord.vue#L102`, `src/views/finance/wxRecord.vue#L121-L127`）
- **边界/异常**：行金额为 0 或空值 → 汇总区先把 income / refund 用 toFixed(2) 变成字符串（0 → '0.00'）再交给 numberFormat，传参恒为真值，故 filters.numberFormat 里 if (!value) return '0.00 元' 的兜底分支在本页不会被触发，实际显示「0.00元」；表格金额列则因 scope.row.totalFee 为假而渲染空白。（`src/views/finance/wxRecord.vue#L5-L6`, `src/views/finance/wxRecord.vue#L49-L53`, `src/views/finance/wxRecord.vue#L129-L136`）
- **边界/异常**：行状态为「退款」 → 状态列文字单独标橙（:style="scope.row.status === '退款' ? `color: orange;` : ''"），其余状态保持默认色。（`src/views/finance/wxRecord.vue#L60-L66`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：共享组件 chose-matter（src/components/util/choseMatter.vue）内部自行调用 src/api/signUp.js#lastSignInfos 拉取事项候选，该请求不属于本页 2 条 apiCalls，其返回条数与内容由后端决定；组件的「全部事项」首项与 typeMap（{3:1, 5:2, 6:3}）映射逻辑未在本页切片展开。（`src/views/finance/wxRecord.vue#L28-L29`, `src/components/util/choseMatter.vue#L56-L87`）
- **[runtime_dependent]**（`refId=None`）：左侧菜单是否显示本页取决于运行时后端角色路由是否含 /finance/wxRecord（permission.js 的 checkPathExistence）；分支机构下拉的候选项来自 Vuex getter branchListMixin，收入/退款汇总金额完全由 /admin/pay_notify/wxPayRecordList 响应的 income/refund 决定，均无法从静态源码判定具体取值。（`src/permission.js#L42-L44`, `src/common/mixin.js#L286-L290`, `src/views/finance/wxRecord.vue#L203-L205`）
