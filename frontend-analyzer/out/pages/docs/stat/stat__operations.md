# `/stat/operations` — 统计报表 > 运营统计

- **`pageId`**：`stat__operations` · **菜单域**：`stat` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/stat/operations.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L4021-L4028`

## 一、页面概览

本页是「统计报表 > 运营统计」页面（`/stat/operations`），面向总会管理员提供按日/按月/按年维度的运营趋势折线图统计（新增用户、登录用户、文章阅读、缴费用户、申请入会、新增会员）、数据导出及平台升级事项展示。菜单显隐由后端 `res.path` 控制，路由守卫仅校验登录态；首屏并行初始化分会类型缓存、全局配置及提醒/报表时间维度并加载默认折线图，同时在拥有权限时支持新标签页打开会员看板（`/memberDashboard`）。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航菜单「统计报表 > 运营统计」（`/stat/operations`）进入，也可在已登录状态下直接访问该 URL。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/stat/operations`） · 静态隐藏：`False`
- 挂在 `asyncRouterMap` 下，左侧导航显隐受后端返回菜单权限 `res.path`（匹配 `/stat/operations`）控制，静态路由 `meta.hidden` 未设为隐藏，无硬编码隐藏覆盖。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 非白名单页面，路由前置守卫 `beforeEach` 要求用户已登录，未登录时重定向至 `/login`。
- 动态路由全量注册且无 `meta.adminPerm` 管理员级别限制，`beforeEach` 不按后端 `res.path` 阻断 URL 直达，无 `proRouter` 物理裁剪。

### 2.3 页内控件门控（`uiElementGuards`）
- 整个「运营统计」卡片区块受 `v-if="!haveBranch || !branchIdMixin"` 门控：仅在无分会或当前处于总会视角（`branchIdMixin` 为 0/空）时渲染，分会管理员登录时不展示该统计卡片。
- 「会员看板」按钮额外受 `v-if="isShowCompanyParty()"` 门控，仅当 Vuex `rolePath` 中包含子路径 `/memberDashboard` 或 `/dashboard/memberDashboard` 时显示。
- 「年份」下拉框受 `v-if="selectValue !== 3"` 控制（按年统计时隐藏）；「月份」下拉框受 `v-if="selectValue === 1"` 控制（仅按日统计时显示）。
- 底部「平台升级事项」卡片受 `v-if="logList.length"` 控制，仅在接口返回非空升级日志时渲染。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：关联 5 个 `xhy-api` 后端接口，均要求 `AuthenticationFilter + TokenAuthenticationManager` 登录态 Token 鉴权；请求由全局 Axios 拦截器统一注入 `Authorization`、公共参数 `shId`/`branchId` 及 MD5 签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 初始化筛选默认年月为当前系统年份（`new Date().getFullYear()`）与当前月份（`new Date().getMonth() + 1`），并从 `localStorage` 读取 `branchId` 与 `branchType`。；结果：确定首屏默认按日统计（`selectValue=1`）、默认指标为新增用户（`type=2`）及当前年月。 （证据：`src/views/stat/operations.vue#L209-L210`, `src/views/stat/operations.vue#L232`, `src/views/stat/operations.vue#L244-L249`）
2. **[created]** 条件：仅在 `!this.branchType && branchId > 0` 成立时 → 调用 `branchDetail({ id: branchId })`（`GET /admin/chamber_branch/detail`）补拉当前分会类型信息。（覆盖 `callId`: stat__operations__c001__branchDetail）；结果：成功时将 `res.data.branchType` 赋值给 `this.branchType` 并持久化写入 `localStorage` 键 `branchType`；失败时提示警告。 （证据：`src/views/stat/operations.vue#L250-L256`）
3. **[created]** 条件：无条件 → 调用 `globalConfig({ shId: this.$getShId() })`（`GET /admin/chamberConfig/globalConfig`）获取协会全局配置。（覆盖 `callId`: stat__operations__c002__globalConfig）；结果：成功时将 `res.data.wxChannelId` 与 `res.data.showType` 通过 `setLocal` 写入本地存储；失败时提示警告。 （证据：`src/views/stat/operations.vue#L258-L263`）
4. **[created]** 条件：无条件 → 调用 `getRemind({ shId: this.$getShId() })`（`GET /admin/home/remind`）拉取首页提醒汇总、可用统计时间映射 `reportTimeList` 及升级事项等字段，并遍历匹配组件 data 属性回填，随后调用 `timeSel(1)` 生成 `yearOptions` 与当前年的 `monthOptions`。（覆盖 `callId`: stat__operations__c003__getRemind）；结果：回填 `reportTimeList`、`defaultStatisticsReport`、`logList` 等状态并构建年月下拉选项，随后触发首屏折线图加载。 （证据：`src/views/stat/operations.vue#L265-L287`, `src/views/stat/operations.vue#L316-L325`）
5. **[created]** 条件：仅在 `getRemind` 返回 `res.errno === 0` 后 → 调用 `this.echartData()` 发起 `getReportListByTime`（`GET /admin/home/getReportListByTime`），传入 `shId`、`year`、`type`（默认 2）及按日模式下的 `month`。（覆盖 `callId`: stat__operations__c005__getReportListByTime）；结果：返回非空数组时计算 Y 轴上限 `valueMax(res)`、设置横轴单位（日/月/年）并更新 `ve-line` 折线图 `chartData.rows`；为空时置 `dataEmpty = true`。 （证据：`src/views/stat/operations.vue#L286`, `src/views/stat/operations.vue#L401-L448`）

## 四、用户核心交互流

### 切换统计维度（按日/按月/按年）、年份或月份刷新趋势图（`flow_switch_dimension_and_time`）
- **触发入口**：`统计维度 / 年份 / 月份下拉框` / `change -> dayOrMonth / yearSelect / echartData`（`src/views/stat/operations.vue#L15-L32`）
- **前置条件**：满足 `!haveBranch || !branchIdMixin`（运营统计卡片可见）。；年份下拉在 `selectValue !== 3` 时可见；月份下拉在 `selectValue === 1` 时可见。
  1. 条件：切换统计维度（1=按日统计、2=按月统计、3=按年统计） → 触发 `dayOrMonth`，将指标重置为 `type = 2`（新增用户），并调用 `echartData()`。（`callId`: stat__operations__c005__getReportListByTime） → 结果：按新维度请求统计数据（按日携带 `month`，按年删除 `year`）并更新折线图横轴名称（日/月/年）与数据点。 （`src/views/stat/operations.vue#L15-L19`, `src/views/stat/operations.vue#L343-L347`, `src/views/stat/operations.vue#L401-L437`）
  2. 条件：切换年份或月份 → 切换年份触发 `yearSelect(e)`，依据 `reportTimeList[e]` 联动更新 `monthOptions`（若原月份不在新列表则回退至首项或空串）后调用 `echartData()`；切换月份直接触发 `echartData()` 调用 `getReportListByTime`。（`callId`: stat__operations__c005__getReportListByTime） → 结果：刷新所选时间范围内的趋势折线图数据或展示空态。 （`src/views/stat/operations.vue#L21-L32`, `src/views/stat/operations.vue#L349-L355`, `src/views/stat/operations.vue#L401-L437`）

### 切换运营统计指标类型（`flow_switch_metric`）
- **触发入口**：`指标单选按钮组（新增用户/登录用户/文章阅读/缴费用户/申请入会/新增会员）` / `change -> buttonClick`（`src/views/stat/operations.vue#L36-L45`）
- **前置条件**：满足 `!haveBranch || !branchIdMixin`。；按钮应用了 `v-preventReClick="800"` 800ms 防连点。；若当前为按日统计（`selectValue === 1`）且未选定月份（`!this.month`），直接返回不发请求。
  1. 条件：满足 `!(this.selectValue === 1 && !this.month)` → 更新 `this.type`（1登录/2新增/3阅读/4缴费/5申请入会/6新增会员），调用 `echartData()` 发起 `getReportListByTime`（`GET /admin/home/getReportListByTime`）。（`callId`: stat__operations__c005__getReportListByTime） → 结果：重新计算纵轴最大值 `chartExtend.yAxis.max` 并重绘折线图。 （`src/views/stat/operations.vue#L185-L203`, `src/views/stat/operations.vue#L358-L365`, `src/views/stat/operations.vue#L401-L448`）

### 导出当前筛选条件下的运营统计报表（`flow_export_report`）
- **触发入口**：`导出` / `click -> clickExport`（`src/views/stat/operations.vue#L8`）
- **前置条件**：满足 `!haveBranch || !branchIdMixin`。；当 `selectValue === 1`（按日统计）时必须已选择月份，否则提示「请选择月份」并中止。
  1. 条件：前置校验通过 → 弹出常驻 `$notify` 提示「文件正在导出中.....」，组装 `{ shId, year, type, month? }`（按日带 `month`，按年移除 `year`），调用 `exportReportListByTime`（`GET /admin/home/exportReportListByTime`）。（`callId`: stat__operations__c004__exportReportListByTime） → 结果：返回 `errno === 0` 时通过 `window.location.href = res.data` 触发浏览器文件下载；失败时弹出 warning；`finally` 阶段关闭并移除通知 DOM。 （`src/views/stat/operations.vue#L370-L399`）

### 新窗口打开会员看板（`flow_open_member_dashboard`）
- **触发入口**：`会员看板` / `click -> goMemberDashboard`（`src/views/stat/operations.vue#L7`）
- **前置条件**：满足 `!haveBranch || !branchIdMixin` 且 `isShowCompanyParty()` 返回 `true`（`rolePath` 含 `/memberDashboard` 或 `/dashboard/memberDashboard`）。
  1. 条件：无条件 → 通过 `this.$router.resolve({ path: '/memberDashboard' }).href` 解析路由地址，调用 `window.open(routePath, '_blank')` 打开会员看板页面 `constant__memberDashboard`。 → 结果：在新浏览器标签页打开会员看板。 （`src/views/stat/operations.vue#L295-L309`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `stat__operations__c001__branchDetail` | 初始化 | `GET /admin/chamber_branch/detail` | `fc364ae31919fa44de85bb43d1d3155290c2f551fe9b6d80f72e26a72d7b59da` | if (!this.branchType && branchId > 0) | `src/views/stat/operations.vue#L251` |
| `stat__operations__c002__globalConfig` | 初始化 | `GET /admin/chamberConfig/globalConfig` | `c74ce41a7914b00ea3ed122f9cda336b7918befc211c639d58d2204ac9f20fd0` | - | `src/views/stat/operations.vue#L258` |
| `stat__operations__c003__getRemind` | 初始化 | `GET /admin/home/remind` | `d0b0a3960246f851f5deed45c88485cf892f1d89d155a32ac06beef216d0176c` | - | `src/views/stat/operations.vue#L265-L267` |
| `stat__operations__c004__exportReportListByTime` | 导出 | `GET /admin/home/exportReportListByTime` | `749e7b86963afc5d60b7dad8fa17e8130fe500e41e3a6cdd3265f137111a7b31` | - | `src/views/stat/operations.vue#L389` |
| `stat__operations__c005__getReportListByTime` | 请选择月份 | `GET /admin/home/getReportListByTime` | `bfb1485c5fae05db4bbe2154e0c70d709179f67d2b9917b49eb94c04513c8875` | - | `src/views/stat/operations.vue#L410` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `stat__operations__c001__branchDetail` | `data.branchType` | `branchType` | 是 | - | `src/views/stat/operations.vue#L253` |
| `stat__operations__c002__globalConfig` | `data.wxChannelId` | `wxChannelId` | 是 | - | `src/views/stat/operations.vue#L261` |
| `stat__operations__c002__globalConfig` | `data.showType` | `showType` | 是 | - | `src/views/stat/operations.vue#L262` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `path`（参数：无，`src/views/stat/operations.vue#L303`）
  - `resolve` → `constant__memberDashboard`（参数：无，`src/views/stat/operations.vue#L307`）
  - `window_open` → `routePath`（参数：无，`src/views/stat/operations.vue#L308`）

## 七、副作用与异常边界

- **[storage_write]** `localStorage:branchType / local:wxChannelId / local:showType`：首屏初始化在获取到分会详情与协会全局配置后，分别写入 `branchType`、`wxChannelId`、`showType` 到本地存储。（`src/views/stat/operations.vue#L254`, `src/views/stat/operations.vue#L261-L262`）
- **[file_export]** `GET /admin/home/exportReportListByTime`：导出成功返回下载链接后直接赋值 `window.location.href = res.data` 触发文件下载。（`src/views/stat/operations.vue#L389-L391`）
- **[route_navigation]** `constant__memberDashboard`：点击「会员看板」通过 `$router.resolve('/memberDashboard')` 结合 `window.open(..., '_blank')` 在新窗口打开会员看板。（`src/views/stat/operations.vue#L306-L309`）

- **边界/异常**：分会管理员访问（`haveBranch` 为真且 `branchIdMixin` 非 0） → 主统计卡片被 `v-if="!haveBranch || !branchIdMixin"` 隐藏，页面仅展示（若有）平台升级事项列表；但 `created()` 仍会照常请求 `branchDetail`、`globalConfig`、`getRemind` 和 `getReportListByTime`。（`src/views/stat/operations.vue#L3`, `src/views/stat/operations.vue#L244-L288`）
- **边界/异常**：按日统计（`selectValue === 1`）但所选年份无对应月份数据导致 `month` 为空 → 点击指标单选按钮时 `buttonClick` 静默返回不请求；点击「导出」时弹出 warning「请选择月份」并中止导出。（`src/views/stat/operations.vue#L350-L353`, `src/views/stat/operations.vue#L363`, `src/views/stat/operations.vue#L371-L373`）
- **边界/异常**：统计接口返回空数组或非零 `errno` → 当 `res.errno !== 0` 时弹出 `this.$message.warning(res.errmsg)`；当返回数组长度为 0 时置 `dataEmpty = true` 显示图表空状态。（`src/views/stat/operations.vue#L410-L436`）

## 八、待核实项与不确定性

- **[other]**（`refId=None`）：脚本中仍保留了未在模板调用的遗留辅助方法 `goRouter(path)`、`getInitialDate()`、`checkPathExistence()` 及若干待办统计字段（原首页迁移残留）。（`src/views/stat/operations.vue#L302-L313`, `src/views/stat/operations.vue#L450-L459`）
