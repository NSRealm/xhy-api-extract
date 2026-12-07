# `/finance/donateList` — 财务管理 > 捐款列表

- **`pageId`**：`finance__donateList` · **菜单域**：`finance` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/finance/donate/donateList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2621-L2629`

## 一、页面概览

活动捐款/赞助记录管理页（/finance/donateList），属于 asyncRouterMap 动态路由且静态隐藏，需登录后访问且不按后端菜单路径拦截 URL 直达。页面进入后从 query 或 Vuex selectedActItem 获取当前活动 ID，通过直调 $http.get('/activity_donate/list') 分页加载捐款列表；用户可执行导出（donateExport）、返回上一页、远程搜索会员（people_member）后直调 POST 新增捐款、行内弹窗直调 POST 修改总价值或备注，以及二次确认后直调 POST 删除捐款记录。

## 二、四层权限与入口约束

- **访问入口**：位于 asyncRouterMap 的动态路由 /finance/donateList（菜单路径：财务管理 > 捐款列表），因静态隐藏，一般由上游活动管理或财务列表页携带 query.id 与 query.title（或预设 Vuex state.selectedActItem）跳转进入。
- **URL 参数**：query.id：活动 ID，在 created 读取；若缺失则在 mounted 回退读取 $store.state.selectedActItem.id；query.title：活动名称，在 created 读取展示于顶部「当前活动」；若缺失则在 mounted 回退读取 $store.state.selectedActItem.title

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/finance/donateList`） · 静态隐藏：`True`
- 位于 asyncRouterMap，受后端 res.path 匹配（/finance/donateList）控制且路由静态声明 meta.hidden: true，不在左侧导航菜单中展示；菜单隐藏仅影响左侧导航显隐，不拦截 URL 直达

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 未列入 whiteList，需已登录（校验 shId、adminId 与 Authorization），未登录跳转 /login
- 无 meta.adminPerm 级别拦截，动态路由全量注册，不按 res.path 拦截 URL 直达

### 2.3 页内控件门控（`uiElementGuards`）
- 新增/修改弹窗受 v-if="vis" 控制挂载与显示
- 捐款人姓名远程搜索框、手机号码、单位名称、单位职务表单项仅在新增模式（!donateId）显示；其中手机号码受 :disabled="!!donateId || !!donateObj.userId" 控制，选中已有会员或处于编辑态时禁用手动编辑
- 总价值输入框仅在 !donateId || updateType === 'totalValue' 时显示；备注输入框仅在 !donateId || updateType === 'note' 时显示
- 弹窗提交按钮绑定 :loading="requesting" 防重复提交，文本根据 title === '捐赠金额或物资详情' 显示「确认收到」或「保 存」

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：6 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：关联的 6 个后端接口（含 donateExport、people_member 两个 API 模块函数与 4 个直调 $http 接口）均受 Spring Security AuthenticationFilter + TokenAuthenticationManager 令牌鉴权保护。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 从 $route.query 读取活动 id 与 title，分别写入组件状态 this.id 与 this.activityName；结果：完成路由传参读取 （证据：`src/views/finance/donate/donateList.vue#L151-L154`）
2. **[mounted]** 条件：id/title 缺失时无条件回退读取 Vuex state.selectedActItem；仅在最终 this.id 非空时发起列表请求 → 补齐 this.id 与 this.activityName 后调用 requestList()，直调 this.$http.get('/activity_donate/list', { shId: this.$store.state.shId, activityId: this.id, page: this.page, limit: this.limit }) 拉取捐款分页数据（覆盖 `callId`: finance__donateList__c003__list）；结果：errno === 0 时为每行计算序号 index、对 username 执行 unescape 解码并回填 list 与总数 count；否则弹出 $message.warning(res.errmsg) （证据：`src/views/finance/donate/donateList.vue#L156-L161`, `src/views/finance/donate/donateList.vue#L248-L268`）

## 四、用户核心交互流

### 分页浏览活动捐款列表（`flow_paginate_donate_list`）
- **触发入口**：`底部分页组件（el-pagination）` / `current-change -> handleCurrentChange(page)`（`src/views/finance/donate/donateList.vue#L54-L56`）
- **前置条件**：存在当前活动 ID（this.id）
  1. 条件：无条件 → 更新 this.page = page 并调用 requestList() 直调 this.$http.get('/activity_donate/list') 拉取目标页数据（`callId`: finance__donateList__c003__list） → 结果：刷新表格当前页捐款记录与总条数 （`src/views/finance/donate/donateList.vue#L238-L241`, `src/views/finance/donate/donateList.vue#L248-L268`）

### 导出活动捐款/赞助列表（`flow_export_donate`）
- **触发入口**：`导出` / `click -> donateExport()`（`src/views/finance/donate/donateList.vue#L8`）
- **前置条件**：二次确认弹窗点击确定
  1. 条件：无条件 → 弹出确认框「您确定要导出赞助列表吗？」等待管理员确认 → 结果：确认后进入导出接口请求；取消则进入 catch 中止 （`src/views/finance/donate/donateList.vue#L164-L166`）
  2. 条件：仅在确认导出后 → 调用 donateExport（GET /admin/activity_donate/export，传入 { shId, activityId: this.id }），成功后将 window.location.href 指向 res.data 触发文件下载（`callId`: finance__donateList__c001__donateExport） → 结果：浏览器触发导出文件下载 （`src/views/finance/donate/donateList.vue#L168-L176`）

### 远程搜索会员并新增捐款记录（`flow_add_donate`）
- **触发入口**：`添 加 / 捐款人姓名搜索框 / 保 存` / `click -> add() -> remoteMethod(query) / handleChange(value) -> submit() -> _add()`（`src/views/finance/donate/donateList.vue#L9`, `src/views/finance/donate/donateList.vue#L62-L68`, `src/views/finance/donate/donateList.vue#L95-L98`）
- **前置条件**：提交时需通过 validation()：捐款人姓名非空、手机号码非空且符合 $mobile 校验、总价值非空且符合 isPriceValidate 金额校验
  1. 条件：无条件 → 点击「添 加」执行 add()，重置 donateId = null、title = '添 加' 与 donateObj 空表单并打开弹窗（vis = true） → 结果：展示新增捐款表单弹窗 （`src/views/finance/donate/donateList.vue#L286-L303`）
  2. 条件：仅在输入关键词 query 非空时请求接口（为空时清空 userList 直接返回） → 在捐款人姓名远程搜索框输入关键词触发 remoteMethod(query)：重置 donateObj 保留手输 username，调用 people_member（GET /admin/user/getUserListByKeyword，传入 shId、jobLevel: 'y'、keyword、containTemp: false）获取候选会员列表；选中下拉项后由 handleChange 回填 userId、username、mobile、companyName、companyJob 并禁用手机号修改（`callId`: finance__donateList__c002__people_member） → 结果：支持关联现有会员或保留手工输入的非会员捐款人信息 （`src/views/finance/donate/donateList.vue#L62-L73`, `src/views/finance/donate/donateList.vue#L179-L231`）
  3. 条件：仅在 validation() 校验通过且 !donateId 时 → 点击「保 存」执行 submit() -> _add()，合并 shId 与 activityId、删除空 userId 后直调 this.$http.post('/activity_donate/add', params) 提交新增，成功后重置 page = 1 并调用 requestList() 刷新列表（`callId`: finance__donateList__c004__add, finance__donateList__c003__list） → 结果：新增成功时提示「添加成功！」、关闭弹窗并回到第 1 页刷新捐款列表；请求结束或异常时复位 requesting = false （`src/views/finance/donate/donateList.vue#L270-L278`, `src/views/finance/donate/donateList.vue#L305-L328`, `src/views/finance/donate/donateList.vue#L415-L441`）

### 行内编辑捐款总价值或备注（`flow_update_donate`）
- **触发入口**：`总价值 / 备注列编辑图标按钮 -> 保 存` / `click -> update(scope.row, 'totalValue' | 'note') -> submit() -> _updateD()`（`src/views/finance/donate/donateList.vue#L34-L36`, `src/views/finance/donate/donateList.vue#L42-L44`, `src/views/finance/donate/donateList.vue#L95-L98`）
- **前置条件**：目标行存在 row.id；提交时通过 validation() 校验（含姓名、手机号及总价值格式）
  1. 条件：仅在 row.id 非空时 → 执行 update(row, type) 复制行数据至 donateObj（username 经 unescape 解码），设置 donateId = row.id、updateType = type、title = '修 改' 并打开弹窗，仅显示对应的总价值或备注输入项 → 结果：弹出单项修改窗口（点击「取 消」可关闭） （`src/views/finance/donate/donateList.vue#L83-L91`, `src/views/finance/donate/donateList.vue#L350-L370`）
  2. 条件：仅在 validation() 校验通过且 donateId 非空时 → 点击「保 存」执行 submit() -> _updateD()，附带 id、shId、activityId 与 confirmStatus: 1 并剔除空 userId，直调 this.$http.post('/activity_donate/update', params) 提交更新，成功后关闭弹窗并调用 requestList() 刷新列表（`callId`: finance__donateList__c006__update, finance__donateList__c003__list） → 结果：更新成功时提示 res.errmsg 并刷新当前页捐款列表；异常或完成后复位 requesting = false （`src/views/finance/donate/donateList.vue#L270-L278`, `src/views/finance/donate/donateList.vue#L372-L397`, `src/views/finance/donate/donateList.vue#L415-L441`）

### 删除单条捐款记录（`flow_delete_donate`）
- **触发入口**：`删除` / `click -> del(scope.row)`（`src/views/finance/donate/donateList.vue#L49`）
- **前置条件**：在「确认删除此捐款记录吗？」二次确认弹窗中点击确定
  1. 条件：无条件 → 弹出确认框「确认删除此捐款记录吗？」等待管理员确认 → 结果：点击确定后进入删除接口调用 （`src/views/finance/donate/donateList.vue#L330-L335`）
  2. 条件：仅在确认删除后 → 直调 this.$http.post('/activity_donate/delete', { shId: this.$getShId(), id: row.id }) 删除该捐款记录，成功后调用 requestList() 刷新列表（`callId`: finance__donateList__c005__delete, finance__donateList__c003__list） → 结果：删除成功时提示「删除成功！」并刷新捐款表格；失败则提示 res.errmsg （`src/views/finance/donate/donateList.vue#L336-L347`）

### 关闭当前标签页并返回上一页（`flow_return_back`）
- **触发入口**：`返 回` / `click -> returnBack()`（`src/views/finance/donate/donateList.vue#L10`）
  1. 条件：无条件 → 调用 this.$closeTagView() 关闭当前顶部页签并执行 this.$router.go(-1) 回退浏览器历史 → 结果：返回进入捐款列表前的上游页面 （`src/views/finance/donate/donateList.vue#L233-L236`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `finance__donateList__c001__donateExport` | 导出 | `GET /admin/activity_donate/export` | `fd5ff31c6981abb4fb997d70e6d0f38a1f4285c425c44cb9f21d5c119fdef14c` | - | `src/views/finance/donate/donateList.vue#L168-L171` |
| `finance__donateList__c002__people_member` | remoteMethod | `GET /admin/user/getUserListByKeyword` | `21500c76e2bfcdabac53952a94a3b71708974087b2aac3c05061a9a128eb85fe` | if (!query) { this.userList = []; return } | `src/views/finance/donate/donateList.vue#L207` |
| `finance__donateList__c003__list` | requestList | `GET /admin/activity_donate/list` | `36162d06dc206dc74643eb32076d490dfa5c0fabfc50cbc8a7b364ff44f24c43` | - | `src/views/finance/donate/donateList.vue#L249-L254` |
| `finance__donateList__c004__add` | _add | `POST /admin/activity_donate/add` | `b7d63e66b4ebec18b978f26ae918ef6f6deb8ace01e5dd7159528769b5bc127a` | - | `src/views/finance/donate/donateList.vue#L314` |
| `finance__donateList__c005__delete` | 删除 | `POST /admin/activity_donate/delete` | `3b26a582bd837357c3c5a94d70e3fed3647bef3a550064d8becaa0ce73ff8104` | - | `src/views/finance/donate/donateList.vue#L336-L339` |
| `finance__donateList__c006__update` | _updateD | `POST /admin/activity_donate/update` | `9d238f60c53c39e82d1f4a2ff6e496a014096ccfd22596d1660774b2da9d69e9` | - | `src/views/finance/donate/donateList.vue#L385` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `finance__donateList__c003__list` | `data.list` | `list` | 是 | - | `src/views/finance/donate/donateList.vue#L257` |
| `finance__donateList__c003__list` | `data.count` | `count` | 是 | - | `src/views/finance/donate/donateList.vue#L263` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/finance/donate/donateList.vue#L235`）

## 七、副作用与异常边界

- **[file_export]** `/admin/activity_donate/export`：调用 donateExport 获取文件 URL 后通过 window.location.href = res.data 触发赞助列表下载（`src/views/finance/donate/donateList.vue#L168-L173`）
- **[api_mutation]** `/admin/activity_donate/add`：新增活动捐款记录（表单编码 POST）（`src/views/finance/donate/donateList.vue#L314`）
- **[api_mutation]** `/admin/activity_donate/update`：更新捐款总价值或备注并提交 confirmStatus: 1（表单编码 POST）（`src/views/finance/donate/donateList.vue#L374-L385`）
- **[api_mutation]** `/admin/activity_donate/delete`：删除指定 ID 的捐款记录（表单编码 POST）（`src/views/finance/donate/donateList.vue#L336-L339`）
- **[route_navigation]** `router.go(-1)`：点击「返 回」关闭当前标签页并回退至上一路由（`src/views/finance/donate/donateList.vue#L233-L236`）

- **边界/异常**：路由 query.id 与 Vuex state.selectedActItem.id 均为空 → mounted 中 if (this.id) 不成立，页面不会请求 /activity_donate/list，表格保持空列表（`src/views/finance/donate/donateList.vue#L156-L161`）
- **边界/异常**：donateExport 返回 errno !== 0 → 源码第 172 行误写为 this.message.warning(res.errmsg)（缺少 $ 前缀），会触发异常并被外层 try/catch 静默吞掉，界面无错误提示且不下载（`src/views/finance/donate/donateList.vue#L172-L176`）
- **边界/异常**：新增或修改提交时姓名、手机号格式或总价值格式校验不通过 → validation() 弹出对应 $message.warning 提示并返回 true 中断提交；注意修改单字段时也会一并校验原记录的手机号与总价值（`src/views/finance/donate/donateList.vue#L270-L271`, `src/views/finance/donate/donateList.vue#L415-L441`）
- **边界/异常**：列表、远程搜索、新增、修改或删除接口返回 errno !== 0 → 弹出 $message.warning(res.errmsg)，新增/修改在回调与 catch 中复位 requesting = false（`src/views/finance/donate/donateList.vue#L208`, `src/views/finance/donate/donateList.vue#L265`, `src/views/finance/donate/donateList.vue#L321-L327`, `src/views/finance/donate/donateList.vue#L344`, `src/views/finance/donate/donateList.vue#L391-L396`）

## 八、待核实项与不确定性

- 无显式不确定项。
