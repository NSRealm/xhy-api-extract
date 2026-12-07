# `/user/memberSupplementAudit` — 会员管理 > 会员信息补录审核

- **`pageId`**：`user__memberSupplementAudit` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/member/audit/memberSupplementAudit.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1506-L1514`

## 一、页面概览

该页面为「会员管理 / 会员信息补录审核」列表页（`/user/memberSupplementAudit`），静态配置 `meta.hidden: true` 不在左侧导航展示，路由守卫仅校验登录态且不按后端菜单 `res.path` 拦截 URL 直达。首屏默认按「待审核」（`auditStatus = 0`）分页拉取会员信息补录申请列表（`GET /admin/memberSupplement/list`），列表中利用共享组件 `field-table`（`comp__components__xhyTable__fieldTable`）折叠展示申请表扫描件。支持按审核状态筛选与分页浏览、点击「详情」拉取补录表单页数据（`GET /admin/memberSupplement/detail`）并在弹窗内通过只读 `form-list`（`comp__components__xhyForm__formList`）分标签页展示，以及对待审核记录经二次确认执行「通过」或「拒绝」审核（`POST /admin/memberSupplement/audit`），点击「返回」回退上一页。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 会员信息补录审核」（`/user/memberSupplementAudit`），通常由上游会员管理相关入口跳转进入。
- **URL 参数**：本页面未读取路由 `query` 或 `params` 参数。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/memberSupplementAudit`） · 静态隐藏：`True`
- 路由静态声明 `meta.hidden: true`，不直接作为左侧菜单常驻项展示。
- 动态菜单处理 `getAddRoute` 依据后端返回的 `res.path` 维护菜单可见性；本路由无 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，访问前必须处于已登录态，未登录将重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接通过 URL 访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 「审核状态」列按 `row.auditStatus` 分别渲染：`0` 待审核（橙色）、`1` 已通过（绿色）、`2` 已拒绝（红色），其余显示 `-`。
- 「申请表」列仅在 `v-if="row.applyScanResource"` 时渲染 `<field-table field-type="multiFileUpload" collapse-multi-files>`，否则显示 `-`。
- 操作列「审核」下拉菜单（含「通过」`command=1`、「拒绝」`command=2`）仅在 `v-if="row.auditStatus === 0"`（待审核）时显示；「详情」按钮对所有行均可见。
- 「补录详情」弹窗内仅在 `v-if="pagesList.length"` 时展示多标签页表单（过滤掉 `flag === 24` 的会员基础信息页），否则显示 `<el-empty description="暂无补录详情">`；每个标签页按 `page.multiAble` 分别使用折叠面板多份只读 `<form-list :disabled="true">` 或单份只读 `<form-list :disabled="true">`（无字段时提示「暂无填写内容」）。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 3 个后端接口均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 调用 `requestList()` 开启表格 `loading`，携带 `shId`、`page: 1`、`size: 10` 及默认 `auditStatus: 0` 请求 `memberSupplementList` 拉取待审核补录申请列表。（覆盖 `callId`: user__memberSupplementAudit__c001__memberSupplementList）；结果：成功时写入 `list` 与 `total`（兼容 `data.total || data.count || 0`），存在扫描件的行通过 `field-table` 渲染；非 0 警告，异常提示「获取列表失败，请稍后重试」，`finally` 关闭 `loading`。 （证据：`src/views/member/audit/memberSupplementAudit.vue#L66-L73`, `src/views/member/audit/memberSupplementAudit.vue#L188-L190`, `src/views/member/audit/memberSupplementAudit.vue#L208-L229`）

## 四、用户核心交互流

### 按审核状态筛选与分页查询补录申请列表（`filter_and_paginate_supplement_list`）
- **触发入口**：`审核状态下拉框 / 底部分页器` / `@change="searchByAuditStatus" / @current-change="requestList" / @size-change="handleSizeChange"`（`src/views/member/audit/memberSupplementAudit.vue#L6-L17`, `src/views/member/audit/memberSupplementAudit.vue#L90-L100`）
- **前置条件**：审核状态枚举包含 `99`（全部，发包时不传 `auditStatus`）、`0`（待审核）、`1`（已通过）、`2`（已拒绝）；也支持 clearable 清空。
  1. 条件：切换审核状态、调整每页条数或翻页时 → 筛选状态与修改每页条数先将 `page` 重置为 1，再调用 `requestList()` 请求 `memberSupplementList`。（`callId`: user__memberSupplementAudit__c001__memberSupplementList） → 结果：表格与顶部总数 `total` 同步更新。 （`src/views/member/audit/memberSupplementAudit.vue#L197-L229`）

### 查看补录申请动态表单详情（`view_supplement_detail`）
- **触发入口**：`操作列「详情」` / `@click="openDetail(row)"`（`src/views/member/audit/memberSupplementAudit.vue#L78`）
  1. 条件：点击行内「详情」按钮时 → 打开「补录详情」弹窗并开启 `detailLoading`，记录 `detailRecordId = String(row.id)`，调用 `memberSupplementDetail({ shId, id: row.id })` 拉取补录表单详情。（`callId`: user__memberSupplementAudit__c002__memberSupplementDetail） → 结果：成功时经 `FormUtils.handleFormPage` 解析并过滤 `Number(item.flag) !== 24` 后写入 `pagesList`，默认激活第一个标签页并以只读 `form-list`（`record-id` 绑定补录申请 ID）渲染；非 0 警告，异常提示「获取详情失败，请稍后重试」，`finally` 关闭 `detailLoading`。 （`src/views/member/audit/memberSupplementAudit.vue#L102-L152`, `src/views/member/audit/memberSupplementAudit.vue#L235-L258`）

### 审核通过或拒绝待审补录申请（`audit_supplement_application`）
- **触发入口**：`操作列「审核 -> 通过 / 拒绝」` / `@command="command => handleAudit(row, command)"`（`src/views/member/audit/memberSupplementAudit.vue#L79-L85`）
- **前置条件**：目标行 `row.auditStatus === 0`（待审核）。；需通过 `$confirm('确定要「通过/拒绝」该补录申请吗？', '审核确认')` 二次确认。
  1. 条件：用户在审核确认弹窗点击「确定」时 → 调用 `memberSupplementAudit({ id: row.id, shId, auditStatus })` 提交审核结果（`1` 通过 / `2` 拒绝）。（`callId`: user__memberSupplementAudit__c003__memberSupplementAudit） → 结果：按 `res.errno === 0` 展示成功或警告提示；成功时经 `delUpdatePage` 修正页码并刷新列表；若发生非取消异常则提示「审核失败，请稍后重试」。 （`src/views/member/audit/memberSupplementAudit.vue#L260-L284`）
  2. 条件：仅在 `memberSupplementAudit` 返回 `res.errno === 0` 时 → 调用 `requestList()` 重新拉取补录申请列表。（`callId`: user__memberSupplementAudit__c001__memberSupplementList） → 结果：列表刷新，当前筛选视图与数量统计同步更新。 （`src/views/member/audit/memberSupplementAudit.vue#L274-L277`）

### 点击返回上一页（`return_previous_page`）
- **触发入口**：`返回` / `@click="goBack"`（`src/views/member/audit/memberSupplementAudit.vue#L19`）
  1. 条件：点击右上角「返回」按钮时 → 执行 `goBack()` 调用 `this.$router.back()` 退回上一历史记录。 → 结果：返回进入补录审核列表前的上游页面。 （`src/views/member/audit/memberSupplementAudit.vue#L193-L195`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__memberSupplementAudit__c001__memberSupplementList` | requestList | `GET /admin/memberSupplement/list` | `2ed856a7a460e73a2df47a3d290843a33b26a933b1d51b29baf418fccb47e263` | - | `src/views/member/audit/memberSupplementAudit.vue#L218` |
| `user__memberSupplementAudit__c002__memberSupplementDetail` | 详情 | `GET /admin/memberSupplement/detail` | `cd00e2b356736c2091ca1b392cea5a5cae7ea60dd83fc3fec158ed830a052e9e` | - | `src/views/member/audit/memberSupplementAudit.vue#L243-L246` |
| `user__memberSupplementAudit__c003__memberSupplementAudit` | handleAudit | `POST /admin/memberSupplement/audit` | `1c10e6bab24e7a7db5bcd5259fac541763c0940af7f91f6958982fafe21bce40` | - | `src/views/member/audit/memberSupplementAudit.vue#L268-L272` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `user__memberSupplementAudit__c001__memberSupplementList` | `data.list` | `list` | 是 | - | `src/views/member/audit/memberSupplementAudit.vue#L221` |
| `user__memberSupplementAudit__c001__memberSupplementList` | `data.total` | `total` | 是 | - | `src/views/member/audit/memberSupplementAudit.vue#L222` |
| `user__memberSupplementAudit__c001__memberSupplementList` | `data.count` | `count` | 是 | - | `src/views/member/audit/memberSupplementAudit.vue#L222` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__fieldTable`（`src/components/xhyTable/fieldTable.vue`，确定性：`conditional`）
  - `comp__components__xhyForm__formList`（`src/components/xhyForm/formList.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/memberSupplement/audit`：提交会员信息补录申请的审核通过（`auditStatus=1`）或拒绝（`auditStatus=2`）决定。（`src/views/member/audit/memberSupplementAudit.vue#L268-L272`）
- **[shared_component_open]** `comp__components__xhyForm__formList`：点击「详情」在弹窗内以只读模式渲染补录申请的动态表单及子表单内容。（`src/views/member/audit/memberSupplementAudit.vue#L122-L145`）
- **[route_navigation]** `router.back()`：点击右上角「返回」回退浏览器历史上一页。（`src/views/member/audit/memberSupplementAudit.vue#L193-L195`）

- **边界/异常**：用户清空审核状态下拉框（`clearable` 使 `auditStatus` 变为 `''`） → `requestList()` 仅判断 `this.auditStatus !== 99`，此时会将空字符串 `auditStatus: ''` 传入请求参数。（`src/views/member/audit/memberSupplementAudit.vue#L6-L12`, `src/views/member/audit/memberSupplementAudit.vue#L216`）
- **边界/异常**：补录详情仅含 `flag === 24`（会员基础信息页）或接口返回空页数组 → `filteredPages` 过滤后为空数组，弹窗展示 `<el-empty description="暂无补录详情">`。（`src/views/member/audit/memberSupplementAudit.vue#L110`, `src/views/member/audit/memberSupplementAudit.vue#L150`, `src/views/member/audit/memberSupplementAudit.vue#L248-L251`）
- **边界/异常**：列表查询、详情查询或审核提交接口发生异常 → 均由 `try/catch` 捕获并分别提示「获取列表失败，请稍后重试」/「获取详情失败，请稍后重试」/「审核失败，请稍后重试」（审核取消 `e === 'cancel'` 不报错），且在 `finally` 中正确关闭对应 `loading`。（`src/views/member/audit/memberSupplementAudit.vue#L223-L228`, `src/views/member/audit/memberSupplementAudit.vue#L252-L257`, `src/views/member/audit/memberSupplementAudit.vue#L278-L283`）

## 八、待核实项与不确定性

- 无显式不确定项。
