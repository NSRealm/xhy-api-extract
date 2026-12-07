# `/dashboard/home` — 首页 > 首页

- **`pageId`**：`constant__dashboard__home` · **菜单域**：`constant` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/dashboard/dashboard.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L103-L111`

## 一、页面概览

管理后台登录后的默认工作台首页（/dashboard/home），位于 constantRouterMap，需登录后访问且无管理员级别拦截。页面初始化时按需补查分会类型并持久化，同步拉取协会全局配置、各项待办数量、我的申请可用模板及今日运营统计，并自动加载默认「新增会员」趋势折线图。用户可点击待办事项、我的申请模板或账户信息快捷入口跳转至对应业务页，在具备权限的非分会模式下支持新窗口打开会员看板，并可切换运营看板的 5 类核心指标查看月度与近 30 天趋势。

## 二、四层权限与入口约束

- **访问入口**：位于 constantRouterMap 的首页路由 /dashboard/home（菜单路径：首页 > 首页），是管理员登录后的默认着陆页，也是非超管越权访问 meta.adminPerm 页面时的兜底重定向目标。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`False`（路径：`None`） · 静态隐藏：`False`
- 属于 constantRouterMap 常驻路由且 meta.hidden 未设为 true，不受后端 res.path 菜单隐藏控制
- 页面内部各待办事项入口与「会员看板」入口按 Vuex rolePath 权限树动态显隐（checkPathExistence / isShowCompanyParty）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 未列入 whiteList，需已登录（校验 shId、adminId 与 Authorization），未登录时跳转 /login
- 无 meta.adminPerm 级别拦截，也不按 res.path 拦截 URL 直达

### 2.3 页内控件门控（`uiElementGuards`）
- 待办事项卡片分三分支渲染：入驻商会分会（branchType * 1 === 3 且 rolePath 含 /user/JoinReview）仅显示「入会审核」；非分会/未启用分会（!haveBranch || !branchIdMixin）显示按 rolePath 过滤的 noBranchTodos（其中「发布审核」额外要求 haveBranch 为真）；其余分会显示 hasBranchTodos（其中「会费逾期」仅 branchType * 1 === 2 专委会可见，为空时显示「暂无待办事项」）
- 「我的申请」卡片仅在 myApplyList.length 非空时显示
- 「账户信息」与「运营看板」卡片仅在非分会视角（!haveBranch || !branchIdMixin）下显示；账户信息内「会员看板」按钮额外受 isShowCompanyParty() 控制，「总流量」「总存储」分别仅在 cdnFlow !== undefined 与 cosFileSize !== undefined 时展示
- 「平台升级事项」卡片仅在 logList.length 非空时展示

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：首页初始化依赖的 5 个已提取接口及运营看板切换动态调用的趋势统计接口均受 Spring Security AuthenticationFilter + TokenAuthenticationManager 令牌鉴权保护。

## 三、首屏初始化序列

1. **[created]** 条件：仅在本地无 branchType 且 localStorage.branchId * 1 > 0 时调用 branchDetail（环境变量与默认年月无条件初始化） → 初始化 env、当前年月与 shId；当满足分会类型缺失条件时，调用 branchDetail（GET /admin/chamber_branch/detail，传入 { id: branchId }）拉取分会类型并写入组件状态及 local:branchType（覆盖 `callId`: constant__dashboard__home__c001__branchDetail）；结果：确定当前分会类型 branchType，用于决定待办事项卡片的展示分支与可见项 （证据：`src/views/dashboard/dashboard.vue#L516-L534`）
2. **[created]** 条件：无条件 → 调用 globalConfig（GET /admin/chamberConfig/globalConfig，传入 { shId }）获取协会全局配置，并将 wxChannelId 与 showType 持久化到本地存储（覆盖 `callId`: constant__dashboard__home__c002__globalConfig）；结果：刷新本地缓存的 wxChannelId 与 showType 全局配置项 （证据：`src/views/dashboard/dashboard.vue#L537-L542`）
3. **[created]** 条件：无条件 → 调用 getPendingQuantity() -> getRemind（GET /admin/home/remind，传入 { shId }），遍历返回字段回填组件同名待办计数、短信余量、流量与存储用量及折线图基础字段（覆盖 `callId`: constant__dashboard__home__c003__getRemind）；结果：更新待办事项徽标数字、账户信息各项配额与未读更新日志数量 （证据：`src/views/dashboard/dashboard.vue#L545`, `src/views/dashboard/dashboard.vue#L567-L586`）
4. **[created]** 条件：无条件 → 调用 loadMyApplyList() -> getApplyEnableTemplates（GET /admin/apply/template/applyEnableTemplates，传入 { shId }）加载当前协会可用的申请入口模板（覆盖 `callId`: constant__dashboard__home__c004__getApplyEnableTemplates）；结果：将返回模板写入 myApplyList（返回非 0 时置空数组），并在 finally 结束 myApplyLoading 加载态 （证据：`src/views/dashboard/dashboard.vue#L546`, `src/views/dashboard/dashboard.vue#L589-L601`）
5. **[created]** 条件：无条件 → 调用 getStatTodayData() -> statTodayData（GET /admin/home/statTodayData，传入 { shId }）更新今日新增会员、收入（总收入及小程序支付）、新增用户（个人/单位）、报名数及文章阅读量，随后立即调用 changeOs('member') 请求 statMemberData 渲染默认折线图（覆盖 `callId`: constant__dashboard__home__c005__statTodayData）；结果：展示今日运营看板 5 项统计数值并默认激活「新增会员」月度/近 30 天趋势图 （证据：`src/views/dashboard/dashboard.vue#L547`, `src/views/dashboard/dashboard.vue#L642-L656`, `src/views/dashboard/dashboard.vue#L663-L691`）

## 四、用户核心交互流

### 点击待办事项跳转对应审批或业务页（`flow_click_todo_item`）
- **触发入口**：`待办事项卡片（TodoItem：我的待办、报名审核、对公审核、入会审核等）` / `TodoItem @click -> goRouter(item.path) 或 goRouter('/user/JoinReview')`（`src/views/dashboard/dashboard.vue#L12-L39`, `src/components/util/TodoItem.vue#L2`）
- **前置条件**：对应待办项满足当前分会模式（branchType / haveBranch / branchIdMixin）及 rolePath 权限树展示条件
  1. 条件：无条件 → 子组件 TodoItem 派发 click 事件，父页调用 goRouter(path) 执行 this.$router.push({ path }) 跳转至目标业务路由（如 /process/todoList、/user/JoinReview、/finance/tranBuss?status=0 等） → 结果：切换至对应的审核列表、待办中心或导出任务列表页面 （`src/components/util/TodoItem.vue#L2`, `src/views/dashboard/dashboard.vue#L469-L513`, `src/views/dashboard/dashboard.vue#L697-L699`）

### 点击「我的申请」模板卡片发起业务申请（`flow_click_my_apply`）
- **触发入口**：`{{ item.title }}（我的申请模板卡片）` / `click -> onMyApplyClick(item)`（`src/views/dashboard/dashboard.vue#L52-L60`）
- **前置条件**：myApplyList.length > 0
  1. 条件：按 item.processType 与 item.bizRefId 分支路由 → 若 processType === 1 且 bizRefId 存在，跳转 /process/declareApply（process__declareApply，携带 declareId 与 title）；若 processType === 2 且 bizRefId 存在，跳转 /process/oaApply（process__oaApply，携带 templateId 与 title）；若 processType === 16，跳转 /process/document/edit（process__document__edit，携带 applyTemplateId: item.id）；其余类型提示功能开发中 → 结果：进入对应的项目申报、OA 审批或公文发文编辑页，或弹出「发起申请功能开发中」提示 （`src/views/dashboard/dashboard.vue#L603-L636`）

### 新窗口打开会员数据大屏看板（`flow_open_member_dashboard`）
- **触发入口**：`会员看板` / `click -> goMemberDashboard`（`src/views/dashboard/dashboard.vue#L71-L77`）
- **前置条件**：非分会视角（!haveBranch || !branchIdMixin）；isShowCompanyParty() 为真（rolePath 包含 /memberDashboard 或 /dashboard/memberDashboard）
  1. 条件：无条件 → 调用 this.$router.resolve({ path: '/memberDashboard' }) 解析完整地址并通过 window.open(routePath, '_blank') 在新标签页打开会员看板（constant__memberDashboard） → 结果：在新浏览器标签页中打开全屏会员看板布局页 （`src/views/dashboard/dashboard.vue#L705-L708`）

### 点击账户信息快捷入口查看日志与资源余量（`flow_account_shortcuts`）
- **触发入口**：`访问日志 / 操作日志 / 会员跟进记录 / 用户更新日志 / 短信余量 / 本月流量` / `click -> goRouter(targetPath)`（`src/views/dashboard/dashboard.vue#L79-L148`）
- **前置条件**：非分会视角（!haveBranch || !branchIdMixin）
  1. 条件：无条件 → 调用 goRouter 跳转至对应明细页面：/info/visitLog、/info/operateRecord、/user/memberFollowList、/user/userChangelogs、/notice/smsRecord 或 /notice/ShFlow → 结果：进入对应的系统日志、会员跟进或短信/流量统计明细页 （`src/views/dashboard/dashboard.vue#L79-L148`, `src/views/dashboard/dashboard.vue#L697-L699`）

### 切换运营看板统计维度并刷新趋势折线图（`flow_switch_operation_metric`）
- **触发入口**：`今日 新增会员 / 收入 / 新增用户 / 报名数 / 文章阅读量 卡片` / `click -> changeOs(key)`（`src/views/dashboard/dashboard.vue#L215-L248`）
- **前置条件**：非分会视角（!haveBranch || !branchIdMixin）
  1. 条件：无条件 → 更新 currentKey = key，动态调用 operationsStatisticsList[key].api({ shId })（分别对应 statMemberData、statFeeData、statUserData、statSignUpData、statInteractiveData） → 结果：按所选维度格式化本月及近 30 天统计概览文案（收入维度经 calcOtherPayFee 计算非小程序支付金额），并刷新 ve-line 折线图 columns 与 rows （`src/views/dashboard/dashboard.vue#L400-L433`, `src/views/dashboard/dashboard.vue#L663-L691`, `src/views/dashboard/dashboard.vue#L716-L719`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `constant__dashboard__home__c001__branchDetail` | 初始化 | `GET /admin/chamber_branch/detail` | `fc364ae31919fa44de85bb43d1d3155290c2f551fe9b6d80f72e26a72d7b59da` | if (!this.branchType && branchId > 0) | `src/views/dashboard/dashboard.vue#L529` |
| `constant__dashboard__home__c002__globalConfig` | 初始化 | `GET /admin/chamberConfig/globalConfig` | `c74ce41a7914b00ea3ed122f9cda336b7918befc211c639d58d2204ac9f20fd0` | - | `src/views/dashboard/dashboard.vue#L537` |
| `constant__dashboard__home__c003__getRemind` | getPendingQuantity | `GET /admin/home/remind` | `d0b0a3960246f851f5deed45c88485cf892f1d89d155a32ac06beef216d0176c` | - | `src/views/dashboard/dashboard.vue#L568-L570` |
| `constant__dashboard__home__c004__getApplyEnableTemplates` | loadMyApplyList | `GET /admin/apply/template/applyEnableTemplates` | `aeadf6167c04902eca6f6efadd1f7fd2f518267d87f6866ebd4ad84413d96271` | - | `src/views/dashboard/dashboard.vue#L592` |
| `constant__dashboard__home__c005__statTodayData` | getStatTodayData | `GET /admin/home/statTodayData` | `fbdfe36c0cc7f560a3529c2b0f3856cf2d7a0ca1caab6888a2bb19136c6c9e2a` | - | `src/views/dashboard/dashboard.vue#L643` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `constant__dashboard__home__c001__branchDetail` | `data.branchType` | `branchType` | 是 | - | `src/views/dashboard/dashboard.vue#L531` |
| `constant__dashboard__home__c002__globalConfig` | `data.wxChannelId` | `wxChannelId` | 是 | - | `src/views/dashboard/dashboard.vue#L540` |
| `constant__dashboard__home__c002__globalConfig` | `data.showType` | `showType` | 是 | - | `src/views/dashboard/dashboard.vue#L541` |
| `constant__dashboard__home__c005__statTodayData` | `data.memberNum` | `memberNum` | 是 | - | `src/views/dashboard/dashboard.vue#L646` |
| `constant__dashboard__home__c005__statTodayData` | `data.totalFee` | `totalFee` | 是 | - | `src/views/dashboard/dashboard.vue#L647` |
| `constant__dashboard__home__c005__statTodayData` | `data.minaPayFee` | `minaPayFee` | 是 | - | `src/views/dashboard/dashboard.vue#L648` |
| `constant__dashboard__home__c005__statTodayData` | `data.userNum` | `userNum` | 是 | - | `src/views/dashboard/dashboard.vue#L649` |
| `constant__dashboard__home__c005__statTodayData` | `data.companyNum` | `companyNum` | 是 | - | `src/views/dashboard/dashboard.vue#L650` |
| `constant__dashboard__home__c005__statTodayData` | `data.signUpNum` | `signUpNum` | 是 | - | `src/views/dashboard/dashboard.vue#L651` |
| `constant__dashboard__home__c005__statTodayData` | `data.articleInteractiveNum` | `articleInteractiveNum` | 是 | - | `src/views/dashboard/dashboard.vue#L652` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `process__declareApply`（参数：declareId, title，`src/views/dashboard/dashboard.vue#L605-L611`）
  - `push` → `process__oaApply`（参数：templateId, title，`src/views/dashboard/dashboard.vue#L615-L621`）
  - `push` → `process__document__edit`（参数：applyTemplateId，`src/views/dashboard/dashboard.vue#L627-L632`）
  - `push` → `path`（参数：无，`src/views/dashboard/dashboard.vue#L698`）
  - `resolve` → `constant__memberDashboard`（参数：无，`src/views/dashboard/dashboard.vue#L706`）
  - `window_open` → `routePath`（参数：无，`src/views/dashboard/dashboard.vue#L707`）

## 七、副作用与异常边界

- **[storage_write]** `local:branchType`：当本地缺少 branchType 且存在分会 ID 时，将 branchDetail 返回的 branchType 写入本地存储（`src/views/dashboard/dashboard.vue#L528-L533`）
- **[storage_write]** `local:wxChannelId`：初始化请求 globalConfig 后将 wxChannelId 写入本地存储（`src/views/dashboard/dashboard.vue#L540`）
- **[storage_write]** `local:showType`：初始化请求 globalConfig 后将 showType 写入本地存储（`src/views/dashboard/dashboard.vue#L541`）
- **[route_navigation]** `process__declareApply`：点击 processType=1 的「我的申请」模板跳转至 /process/declareApply（`src/views/dashboard/dashboard.vue#L604-L613`）
- **[route_navigation]** `process__oaApply`：点击 processType=2 的「我的申请」模板跳转至 /process/oaApply（`src/views/dashboard/dashboard.vue#L614-L623`）
- **[route_navigation]** `process__document__edit`：点击 processType=16 的「我的申请」模板跳转至 /process/document/edit（`src/views/dashboard/dashboard.vue#L624-L634`）
- **[route_navigation]** `constant__memberDashboard`：通过 $router.resolve({ path: '/memberDashboard' }) 与 window.open 在新窗口打开会员看板（`src/views/dashboard/dashboard.vue#L705-L708`）

- **边界/异常**：branchDetail、globalConfig 或 getRemind 返回 errno !== 0 → 弹出 $message.warning(res.errmsg) 并跳过该接口的数据回填与本地存储写入（`src/views/dashboard/dashboard.vue#L530`, `src/views/dashboard/dashboard.vue#L538`, `src/views/dashboard/dashboard.vue#L571`）
- **边界/异常**：getApplyEnableTemplates 返回 errno !== 0 → 静默将 myApplyList 重置为空数组并隐藏「我的申请」卡片，finally 保证关闭 myApplyLoading（`src/views/dashboard/dashboard.vue#L593-L600`）
- **边界/异常**：点击「我的申请」中未支持的 processType（非 1/2/16）或缺少 bizRefId → 不执行路由跳转，弹出 $message.info('「{title}」发起申请功能开发中')（`src/views/dashboard/dashboard.vue#L635`）
- **边界/异常**：changeOs(key) 返回的 res.datas 为空且 res.list 为空数组 → Object.keys(res.list[0]) 会因访问 undefined 触发运行时异常（代码未对 res.list[0] 做判空保护）（`src/views/dashboard/dashboard.vue#L689-L690`）
- **边界/异常**：平台升级事项卡片渲染 logList → 模板第 269 行写出字面量 <li>item</li> 而非插值 {{ item }}，若 logList 非空会直接显示静态文本 item（`src/views/dashboard/dashboard.vue#L268-L270`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：changeOs(key) 通过 operationsStatisticsList[key].api 动态分派调用 statMemberData、statFeeData、statUserData、statSignUpData、statInteractiveData 五个趋势接口，静态调用提取未将其纳入页面 apiCalls 列表，实际运行时随所选维度触发对应接口。（`src/views/dashboard/dashboard.vue#L400-L433`, `src/views/dashboard/dashboard.vue#L663-L667`）
