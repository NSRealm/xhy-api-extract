# `/notice/ShFlow` — 消息通知 > 流量使用记录

- **`pageId`**：`notice__ShFlow` · **菜单域**：`notice` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/notice/ShFlow.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L891-L898`

## 一、页面概览

「流量使用记录」页（/notice/ShFlow）位于「消息通知 -> 流量使用记录」，用于查看协会官网资源消耗的按月流量统计与逐条资源访问明细。页面用一个日期区间（默认取当前月往前推 11 个月的第一天到今天）同时驱动两个接口：GET /admin/shFlowStatis/getShFlowsByShId 取「资源列表」页签的分页数据，GET /admin/shFlowStatis/statShFlowsByShId 取按月统计、总流量与平均每月流量并换算成 GB 绘制 ve-line 折线图。页面无任何写操作；除 created 首屏初始化外，网络请求只由日期区间切换与分页切换触发，另有「统计报表/资源列表」页签切换、右上角「返回」与资源链接新开页。左侧菜单显隐由后端 res.path 动态重算，路由准入只校验登录态与 meta.adminPerm。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「消息通知 -> 流量使用记录」进入 /notice/ShFlow；也支持已登录管理员直接输入 URL 访问。页面不读取任何 query/params，默认展示最近 12 个月的流量数据。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/notice/ShFlow`） · 静态隐藏：`False`
- 静态路由表声明为 asyncRouterMap 普通二级路由（hiddenInMenu=false、staticHidden=false），未设置 meta.adminPerm，仅 meta.title='流量使用记录'
- 左侧导航显隐在运行时由 permission.js 第 42-49 行按后端返回的菜单路径重算：checkPathExistence 命中 /notice/ShFlow 时 child.meta.hidden 为 false（菜单显示），后端未下发该路径时隐藏；该计算只影响左侧导航展示

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 whiteList 数组内（isWhiteList: false）；未登录（缺少 shId/adminId/Authorization）时 beforeEach 在 permission.js 第 160-167 行重定向到 /login
- 登录后动态路由全量 router.addRoutes 注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截直达；本路由无 meta.adminPerm，故不按后端菜单路径阻断 URL 直达，也无 proRouter 物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部 el-date-picker（type="daterange"、:clearable='false'、value-format="yyyy-MM-dd"、range-separator="至"、:picker-options="pickerOptionsTime"）始终渲染，v-model 绑定 computed statTimes：get 仅在 startTime 与 endTime 同时非空时返回 [startTime, endTime]，否则返回空数组
- 页签 el-tabs 默认 activeName='first'，即先展示「统计报表」，可切到「资源列表」
- 「统计报表」页签左栏 el-table 展示 statList（月份 / 总流量（GB/月）），其下固定展示「总流量：{{ totalUsedFlow }} 平均每月： {{ avgUsedFlow }}」
- 折线图 ve-line 仅在 v-if="statList.length !== 1" 时渲染，即统计月份只有 1 条时隐藏图表区块
- 「资源列表」页签 el-table 以 :data="list"、:row-key="row => row.id" 渲染并受 v-loading="tableLoading" 控制；分页 el-pagination 的 :page-sizes 取全局混入提供的 pageSizeArrayMixin（src/common/mixins/commonMixins.js#L9，值为 [10, 20, 50, 100]），layout 为 total, sizes, prev, pager, next

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：2 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 2 条 xhy-api 后端接口契约，均为 admin_required：GET /admin/shFlowStatis/getShFlowsByShId 与 GET /admin/shFlowStatis/statShFlowsByShId 都需经 Spring Security AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份，并由全局 Axios 自动注入 shId 与 MD5 签名请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 首行调用 initTime()：以 new Date() 为 end，start 取 new Date() 后 setMonth(getMonth() - 11) 并 setDate(1) 归到 11 个月前那一个月的第一天，再用 formatDateTime(start, 'ymd') / formatDateTime(end, 'ymd') 写入 this.startTime / this.endTime，作为两个页签共用的默认查询区间。；结果：startTime / endTime 就绪（形如 yyyy-MM-dd），computed statTimes 随之返回该区间；此时尚未发起任何网络请求。 （证据：`src/views/notice/ShFlow.vue#L116-L120`, `src/views/notice/ShFlow.vue#L123-L131`）
2. **[created]** 条件：无条件 → 调用 requestList()：先置 tableLoading = true，按 shId=this.$getShId()、size=this.size、page=this.page、startTime、endTime 组装查询参数，发起 GET /admin/shFlowStatis/getShFlowsByShId，成功后用 res?.data?.list || [] 赋 list、res?.data?.total || 0 赋 total。created 中未 await，与 getFlowsList() 按源码顺序同步发起、异步并发完成。（覆盖 `callId`: notice__ShFlow__c001__getShFlowsByShId）；结果：「资源列表」页签数据与分页总数就绪；errno !== 0 时 $message.warning(res.errmsg) 并提前 return，不覆盖 list/total；异常被 catch 后仅复位 tableLoading。 （证据：`src/views/notice/ShFlow.vue#L116-L120`, `src/views/notice/ShFlow.vue#L133-L153`）
3. **[created]** 条件：无条件 → 调用 getFlowsList()：以 shId=this.$getShId()、startTime、endTime 发起 GET /admin/shFlowStatis/statShFlowsByShId，分别把 res?.data?.list、res?.data?.totalUsedFlow、res?.data?.avgUsedFlow 写入 statList / totalUsedFlow / avgUsedFlow（后两者兜底空串），随后调用 handleChartData() 深拷贝 statList 并按 statMonth.localeCompare 升序排序，把 usedFlow / (1024 * 1024 * 1024) 换算为 GB 生成 chartData.columns / rows。（覆盖 `callId`: notice__ShFlow__c002__statShFlowsByShId）；结果：「统计报表」页签的月份流量表、总流量/平均每月文案与折线图数据同时就绪。 （证据：`src/views/notice/ShFlow.vue#L162-L185`）

## 四、用户核心交互流

### 切换流量统计日期区间并重查两个接口（`flow_change_stat_range`）
- **触发入口**：`el-date-picker（流量统计日期区间）` / `@change="changePickerTime"`（`src/views/notice/ShFlow.vue#L6-L19`）
- **前置条件**：日期区间不可清空（:clearable='false'），快捷选项由 mixin 的 pickerOptionsTime 提供；两个页签共用同一区间，切换后统计报表与资源列表同时刷新
  1. 条件：无条件 → 选择新的开始/结束日期后由 computed statTimes 的 set 把区间写回 startTime/endTime，触发 changePickerTime()：先调用 searchList()（把 page 重置为 1 并调用 requestList() 重取第一页资源列表），随即调用 getFlowsList() 重算按月统计与折线图；两个请求按源码顺序同步发起，均无 await。（`callId`: notice__ShFlow__c001__getShFlowsByShId, notice__ShFlow__c002__statShFlowsByShId） → 结果：资源列表回到第 1 页，统计表格、总流量/平均每月文案与折线图按新区间刷新。 （`src/views/notice/ShFlow.vue#L109-L113`, `src/views/notice/ShFlow.vue#L158-L161`, `src/views/notice/ShFlow.vue#L154-L157`, `src/views/notice/ShFlow.vue#L133-L153`, `src/views/notice/ShFlow.vue#L162-L173`）

### 资源列表翻页与切换每页条数（`flow_pagination`）
- **触发入口**：`el-pagination 页码 / 每页条数` / `@current-change="requestList"、@size-change="searchList"`（`src/views/notice/ShFlow.vue#L63-L66`）
- **前置条件**：需先切换到「资源列表」页签（name="second"）才可见分页组件；查询区间沿用当前 statTimes，不会因翻页被重置
  1. 条件：仅在页码变化（@current-change）时 → 直接调用 requestList()，沿用当前 page / size / startTime / endTime 重新请求 GET /admin/shFlowStatis/getShFlowsByShId，并用返回的 list / total 覆盖表格与总数。（`callId`: notice__ShFlow__c001__getShFlowsByShId） → 结果：列表切换到目标页，序号列按 scope.$index + 1 + (page - 1) * size 连续编号。 （`src/views/notice/ShFlow.vue#L63-L67`, `src/views/notice/ShFlow.vue#L42-L46`, `src/views/notice/ShFlow.vue#L133-L153`）
  2. 条件：仅在每页条数变化（@size-change）时 → 调用 searchList()：先把 this.page 重置为 1，再调用 requestList() 以新的 size 重取第一页数据。（`callId`: notice__ShFlow__c001__getShFlowsByShId） → 结果：分页回到第 1 页并按新页大小重新拉取列表，total 由接口返回更新。 （`src/views/notice/ShFlow.vue#L63-L66`, `src/views/notice/ShFlow.vue#L154-L157`）

### 返回上一页（`flow_return_parent`）
- **触发入口**：`返回` / `@click="returnParentPage"`（`src/views/notice/ShFlow.vue#L21`）
  1. 条件：无条件 → 调用 returnParentPage()：先 this.$closeTagView() 关闭当前标签视图，再 this.$router.go(-1) 回退到上一页，无二次确认弹窗。 → 结果：返回/回退到进入本页前的页面（通常是消息通知相关菜单页）。 （`src/views/notice/ShFlow.vue#L21`, `src/views/notice/ShFlow.vue#L186-L189`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `notice__ShFlow__c001__getShFlowsByShId` | requestList | `GET /admin/shFlowStatis/getShFlowsByShId` | `2605b11b08379cd66484c2a4303e6f1764e20daca09da762fb8041d33627ad2e` | - | `src/views/notice/ShFlow.vue#L145` |
| `notice__ShFlow__c002__statShFlowsByShId` | getFlowsList | `GET /admin/shFlowStatis/statShFlowsByShId` | `4aa33bc1c2a05d68af5db94c46a99b9724f4ad4ec6d212468895eb663f2e6d10` | - | `src/views/notice/ShFlow.vue#L163-L167` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `notice__ShFlow__c001__getShFlowsByShId` | `data.list` | `list` | 是 | - | `src/views/notice/ShFlow.vue#L148` |
| `notice__ShFlow__c001__getShFlowsByShId` | `data.total` | `total` | 是 | - | `src/views/notice/ShFlow.vue#L149` |
| `notice__ShFlow__c002__statShFlowsByShId` | `data.list` | `list` | 是 | - | `src/views/notice/ShFlow.vue#L168` |
| `notice__ShFlow__c002__statShFlowsByShId` | `data.totalUsedFlow` | `totalUsedFlow` | 是 | - | `src/views/notice/ShFlow.vue#L169` |
| `notice__ShFlow__c002__statShFlowsByShId` | `data.avgUsedFlow` | `avgUsedFlow` | 是 | - | `src/views/notice/ShFlow.vue#L170` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/notice/ShFlow.vue#L188`）

## 七、副作用与异常边界

- **[external_link]** `资源 url（https://{{scope.row.url}}）`：「资源列表」页签的「资源url」列渲染 <a :href="`https://${scope.row.url}`" target="_blank" :download="scope.row.url.split('/').pop()">，点击在新标签页打开该资源的实际访问地址。（`src/views/notice/ShFlow.vue#L48-L52`）
- **[route_navigation]** `$router.go(-1)`：右上角「返回」按钮经 returnParentPage 先 $closeTagView() 关闭标签视图再 router.go(-1) 回退上一页。（`src/views/notice/ShFlow.vue#L21`, `src/views/notice/ShFlow.vue#L186-L189`）

- **边界/异常**：GET /admin/shFlowStatis/getShFlowsByShId 返回 errno !== 0 → $message.warning(res.errmsg) 后提前 return，list 与 total 保持上一次数据不被清空，tableLoading 已在返回时置 false。（`src/views/notice/ShFlow.vue#L145-L149`）
- **边界/异常**：资源列表请求抛出异常（网络/超时等） → catch 分支只把 tableLoading 复位为 false，页面不再追加提示、不清空列表，沿用旧数据；网络/超时异常由全局 axios 响应拦截器先统一提示「后台不能连接，请检查网络或联系协会易系统管理员」（HTTP 401/556 则另走登录过期处理）。（`src/views/notice/ShFlow.vue#L150-L152`, `src/plugins/axios.js#L177-L195`）
- **边界/异常**：GET /admin/shFlowStatis/statShFlowsByShId 返回 errno !== 0 或请求抛出异常 → getFlowsList 不判断 errno、也没有 try/catch：业务失败时把缺失的 res.data 兜底成空，statList、totalUsedFlow、avgUsedFlow 与 chartData 被清空且没有任何提示；网络/HTTP 异常时 await 直接抛出，四项保持旧值，且 created 与 changePickerTime 都未 await 该 async 方法，异常成为未捕获 rejection。（`src/views/notice/ShFlow.vue#L162-L173`, `src/views/notice/ShFlow.vue#L158-L161`, `src/views/notice/ShFlow.vue#L116-L120`）
- **边界/异常**：GET /admin/shFlowStatis/statShFlowsByShId 返回的 list 为空或字段缺失 → statList 为 []、totalUsedFlow / avgUsedFlow 兜底为空串，handleChartData 生成 rows 为空的 chartData，统计表为空、图表无数据点。（`src/views/notice/ShFlow.vue#L168-L184`）
- **边界/异常**：统计结果只有 1 条月份记录（statList.length === 1） → v-if="statList.length !== 1" 不成立，折线图区块整体不渲染，仅保留左侧统计表与总/均流量文案。（`src/views/notice/ShFlow.vue#L34-L36`）
- **边界/异常**：日期区间被置空（computed statTimes 的 set 收到空值） → set 中用 val = val || [] 兜底，startTime / endTime 置为空串；虽然 :clearable='false' 使清空入口不存在，该兜底路径仍保留，此时两个接口会以空字符串作为时间条件提交。（`src/views/notice/ShFlow.vue#L100-L115`）
- **边界/异常**：资源行的 url 为空或 null → 模板直接执行 scope.row.url.split('/').pop() 生成 download 文件名，缺少空值保护，该行渲染时会因读取 null 的属性而报错。（`src/views/notice/ShFlow.vue#L48-L52`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：折线图由全局注册的 ve-line（V-Charts/echarts 封装）渲染，本页只传入 chartData.columns / rows 与 width/height；空数据、单数据点时的实际图形表现由该组件的运行时行为决定。（`src/views/notice/ShFlow.vue#L34-L36`, `src/views/notice/ShFlow.vue#L174-L185`）
