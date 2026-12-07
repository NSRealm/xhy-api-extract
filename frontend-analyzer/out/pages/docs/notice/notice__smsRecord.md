# `/notice/smsRecord` — 消息通知 > 短信记录

- **`pageId`**：`notice__smsRecord` · **菜单域**：`notice` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/notice/smsRecord.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L883-L890`

## 一、页面概览

「短信记录」页（/notice/smsRecord）位于「消息通知 -> 短信记录」，是短信发送留痕的双 Tab 查询页：默认「发送记录」Tab 直接内嵌共享表格组件 sms-record-table（自带发送明细查询与导出，接口由组件内部发起）；「短信批次」Tab 为 lazy 面板，首次切到该 Tab 时才调用 GET /admin/sms/batch_list 拉取手动群发的批次统计，支持日期范围筛选、分页，并可点「详情」打开 sms-batch-detail 弹窗查看明细与重发。页面自身没有 created/mounted 初始化钩子，页面级唯一接口 GET /admin/sms/batch_list 也由用户交互触发；但默认「发送记录」Tab 挂载的 sms-record-table 会在自身 created 中立即发起发送明细查询（chamber.js#smsSendList → GET /sms/record_list），该请求属于组件内部调用、不计入本页 apiCalls。左侧菜单显隐由后端 res.path 动态计算，但不限制已登录用户通过 URL 直达，也无 meta.adminPerm 级别限制。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「消息通知 -> 短信记录」进入 /notice/smsRecord；路由为 asyncRouterMap 中 /notice 父路由（title「消息通知」）的子路由，也可由已登录用户在地址栏直接访问。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/notice/smsRecord`） · 静态隐藏：`False`
- 静态路由表未声明隐藏（staticHidden: false），也未配置 meta.adminPerm，且不在 permission.js 的硬编码隐藏名单内；运行时由 permission.js 第 42-44 行按后端返回的 res.path 重算 child.meta.hidden——后端返回到该路径时左侧菜单显示，未返回时隐藏（该计算只影响左侧导航展示，不影响路由注册）
- 父级「消息通知」的 meta.hidden 由子项是否全部不可见决定（permission.js 第 45-49 行），当所有子路由均被判定隐藏时父级一级菜单一并隐藏

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 白名单内（该白名单仅 /printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList），须通过 getShId()/getAdminId()/getAuthorization() 登录态校验，未登录时 next({path: '/login', query}) 重定向至登录页
- 登录后 loadChamberRoutes 依据后端返回动态路由全量 addRoutes 注册，beforeEach 只在登录态就绪后按 to.matched[].meta.adminPerm 拦截；本路由无 meta.adminPerm，因此不按后端菜单路径拦截 URL 直达

### 2.3 页内控件门控（`uiElementGuards`）
- 「短信批次」面板为 el-tab-pane lazy，未首次切到该 Tab 前不渲染批次表格、日期选择器与分页器
- 批次表格以 v-loading="batchLoading" 呈现加载态，:data="batchList"，附加 class="table-border xhy-show-empty"
- 「失败」列单元格仅在 scope.row.failCount 为真值时加橙色强调：:style="scope.row.failCount ? 'color: #e6a23c;' : ''"
- 分页器 :page-sizes="pageSizeArrayMixin"，layout 为 total, sizes, prev, pager, next，并绑定 @size-change / @current-change

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：1 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 1 条 xhy-api 后端接口契约（GET /admin/sms/batch_list），需经 Spring Security AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装在发包前自动注入 shId / branchId 公共参数并附加 MD5 sign 与 signTimeStamp 请求签名。

## 三、首屏初始化序列

无首屏初始化动作。

## 四、用户核心交互流

### 首次切换到「短信批次」Tab 加载批次列表（`flow_switch_batch_tab`）
- **触发入口**：`短信批次` / `@tab-click="handleTabClick"`（`src/views/notice/smsRecord.vue#L3-L8`）
- **前置条件**：activeTab 由「发送记录」切换为「短信批次」（tab.name === 'batch'）；batchLoaded === false，即尚未成功加载过批次列表；成功加载后该标志置 true，之后再切到「短信批次」Tab 不会重新请求，若此前加载失败（res.errno !== 0 不会把 batchLoaded 置 true）则再次切换仍会重试
  1. 条件：仅在 tab.name === 'batch' && !this.batchLoaded 成立时 → handleTabClick 判定通过后调用 getBatchList()：先把 batchLoading 置 true，再以 batchQuery（shId: this.$getShId()、startTime、endTime、page: 1、limit: 10）调用 smsBatchList 请求批次列表。（`callId`: notice__smsRecord__c001__smsBatchList） → 结果：res.errno === 0 时取 res.data || {}，写入 batchList = data.list || []、batchCount = data.count || 0 并置 batchLoaded = true，表格渲染批次号/群发时间/短信类型/发送内容/条数统计；res.errno !== 0 时 this.$message.warning(res.errmsg) 后提前返回，不改动列表。 （`src/views/notice/smsRecord.vue#L89-L93`, `src/views/notice/smsRecord.vue#L96-L109`）

### 按日期范围筛选短信批次（`flow_filter_batch_by_date`）
- **触发入口**：`开始日期 / 结束日期（daterange 日期范围选择器）` / `@change="handleBatchDateChange"`（`src/views/notice/smsRecord.vue#L12-L20`）
- **前置条件**：已切到「短信批次」Tab（该面板 lazy 渲染）
  1. 条件：无条件（组件内部再按 batchDateRange 长度分支） → handleBatchDateChange 中：当 this.batchDateRange && this.batchDateRange.length === 2 时，用 formatDate 把两端日期格式化为 yyyy-MM-dd 写入 batchQuery.startTime / batchQuery.endTime；否则把两者置空字符串。随后 batchQuery.page = 1 并调用 getBatchList() 重新请求。（`callId`: notice__smsRecord__c001__smsBatchList） → 结果：批次列表按新的时间区间与第 1 页重新拉取；清空日期区间时 startTime/endTime 置空，等价于去掉时间过滤后重查。 （`src/views/notice/smsRecord.vue#L126-L136`, `src/views/notice/smsRecord.vue#L138-L144`）

### 短信批次列表翻页与调整每页条数（`flow_batch_pagination`）
- **触发入口**：`分页器（每页条数下拉 / 页码）` / `@size-change="handleBatchSizeChange" @current-change="handleBatchCurrentChange"`（`src/views/notice/smsRecord.vue#L45-L48`）
- **前置条件**：已切到「短信批次」Tab 且批次列表已加载（batchCount 决定分页器页数）
  1. 条件：仅在触发 @size-change 时 → handleBatchSizeChange(size) 把 batchQuery.limit 改为新页大小，随即调用 getBatchList() 重新请求。（`callId`: notice__smsRecord__c001__smsBatchList） → 结果：以新的 limit 重新拉取当前页码数据，batchList 与 batchCount 整体刷新。 （`src/views/notice/smsRecord.vue#L116-L119`）
  2. 条件：仅在触发 @current-change 时 → handleBatchCurrentChange(page) 把 batchQuery.page 改为目标页码，随即调用 getBatchList() 重新请求。（`callId`: notice__smsRecord__c001__smsBatchList） → 结果：切换页码后重新拉取对应页的批次数据并覆盖 batchList。 （`src/views/notice/smsRecord.vue#L121-L124`）

### 查看批次详情并重发后刷新批次列表（`flow_view_batch_detail`）
- **触发入口**：`详情` / `@click="openBatchDetail(scope.row)"`（`src/views/notice/smsRecord.vue#L38-L42`）
- **前置条件**：已切到「短信批次」Tab 且批次列表存在数据行
  1. 条件：无条件 → openBatchDetail(row) 把 currentBatchId 置为 row.id（批次号），并把 batchDetailVisible 置 true，从而打开共享组件 sms-batch-detail 弹窗（:visible.sync="batchDetailVisible"、:batch-id="currentBatchId"）。 → 结果：批次详情弹窗按批次号展示该批短信的逐条明细：弹窗被打开时组件 watch visible 先调 src/api/sms.js#smsBatchDetail 取批次概要（成功/失败/状态不明计数），逐条记录列表复用 sms-record-table（其内部按 batchId 调 chamber.js#smsSendList 查询），重发由 src/api/sms.js#smsBatchResend 发起；这些均属组件内部调用。 （`src/views/notice/smsRecord.vue#L52-L53`, `src/views/notice/smsRecord.vue#L111-L114`, `src/components/smsBatchDetail/smsBatchDetail.vue#L35`, `src/components/smsBatchDetail/smsBatchDetail.vue#L97-L115`）
  2. 条件：仅在 sms-batch-detail 重发提交成功后触发 @refresh 事件 → 父组件监听 @refresh="getBatchList"，重新调用 smsBatchList 拉取批次列表，使成功/失败/状态不明条数与新批次状态同步。（`callId`: notice__smsRecord__c001__smsBatchList） → 结果：不关闭弹窗的前提下批次表格数据被刷新；失败/状态不明数字随之更新。 （`src/views/notice/smsRecord.vue#L53`, `src/views/notice/smsRecord.vue#L96-L109`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `notice__smsRecord__c001__smsBatchList` | getBatchList | `GET /admin/sms/batch_list` | `29fbe6f423e709d4ded84be3b934669a3bbf2dc65ca167ddcbd9a6adef93681b` | - | `src/views/notice/smsRecord.vue#L98` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `notice__smsRecord__c001__smsBatchList` | `data.list` | `list` | 是 | - | `src/views/notice/smsRecord.vue#L102` |
| `notice__smsRecord__c001__smsBatchList` | `data.count` | `count` | 是 | - | `src/views/notice/smsRecord.vue#L103` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__smsRecordTable__smsRecordTable`（`src/components/smsRecordTable/smsRecordTable.vue`，确定性：`confirmed`）
  - `comp__components__smsBatchDetail__smsBatchDetail`（`src/components/smsBatchDetail/smsBatchDetail.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__smsRecordTable__smsRecordTable`：默认「发送记录」Tab 直接挂载共享表格组件 sms-record-table（:show-toolbar="true"），组件在 created 中即调用 src/api/chamber.js#smsSendList（GET /sms/record_list）拉取发送明细，分页/筛选/导出（src/api/sms.js#exportRecords）也由其内部发起，属组件内部行为，不在本页 apiCalls 中。（`src/views/notice/smsRecord.vue#L4-L6`, `src/views/notice/smsRecord.vue#L58-L65`, `src/components/smsRecordTable/smsRecordTable.vue#L133-L135`, `src/components/smsRecordTable/smsRecordTable.vue#L143-L158`）
- **[shared_component_open]** `comp__components__smsBatchDetail__smsBatchDetail`：批次详情弹窗按批次号懒打开（:visible.sync="batchDetailVisible"），内部复用发送记录表格并提供重发，成功后 emit refresh 触发父级 getBatchList 刷新批次统计。（`src/views/notice/smsRecord.vue#L52-L53`, `src/views/notice/smsRecord.vue#L111-L114`）

- **边界/异常**：/admin/sms/batch_list 返回 res.errno !== 0 → getBatchList 内 if (res.errno !== 0) return this.$message.warning(res.errmsg)，仅弹出警告，不更新 batchList/batchCount，也不会把 batchLoaded 置 true，下次切到「短信批次」Tab 仍会重新请求。（`src/views/notice/smsRecord.vue#L99-L104`）
- **边界/异常**：批次列表请求异常（进入 .catch 分支） → batchLoading 复位为 false 并 console.error('短信批次列表获取失败:', err)；本页自身不再额外弹错误提示，但全局 axios 响应拦截器已统一弹出「后台不能连接，请检查网络或联系协会易系统管理员」，表格保留上一次成功加载的数据（getBatchList 未使用 await，不存在 await 之后的后续成功提示）。（`src/views/notice/smsRecord.vue#L105-L108`, `src/plugins/axios.js#L177-L197`）
- **边界/异常**：日期范围被清空（batchDateRange 长度不等于 2） → batchQuery.startTime 与 batchQuery.endTime 均置空字符串，page 重置为 1 后重新请求，等价于取消时间过滤。（`src/views/notice/smsRecord.vue#L130-L135`）
- **边界/异常**：首次进入页面（无 created / mounted 初始化钩子） → 默认 activeTab 为 'record'，页面自身不发请求；但默认 Tab 内嵌的 sms-record-table 会在自身 created 中立即调用 chamber.js#smsSendList（GET /sms/record_list）拉取发送明细，属组件内部调用、不计入本页 apiCalls。/admin/sms/batch_list 只在首次切到「短信批次」Tab 时由 handleTabClick → getBatchList 触发，源码注释（L70）明确说明这是为避免进页面多打一次接口的懒加载。（`src/views/notice/smsRecord.vue#L67-L72`, `src/views/notice/smsRecord.vue#L89-L93`, `src/components/smsRecordTable/smsRecordTable.vue#L133-L135`, `src/api/chamber.js#L38-L40`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：「发送记录」Tab 的明细查询、导出与「短信批次」的详情/重发逻辑分别封装在共享组件 sms-record-table（chamber.js#smsSendList、sms.js#exportRecords）与 sms-batch-detail（sms.js#smsBatchDetail、sms.js#smsBatchResend）内部，其交互细节未展开在本页入口切片内，故未在本页 userFlows 中逐步叙述。（`src/views/notice/smsRecord.vue#L4-L6`, `src/views/notice/smsRecord.vue#L52-L53`）
