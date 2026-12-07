# `/activitySet/dataStatistics` — 活动管理 > 数据统计

- **`pageId`**：`activitySet__dataStatistics` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/dataReport/dataStatistics.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2216-L2224`

## 一、页面概览

该页面为「活动管理 / 数据统计」（`/activitySet/dataStatistics`）动态表单多维统计分析页，路由静态配置 `meta.hidden: true` 不在左侧菜单展示，URL 直达仅校验登录态且不按 `res.path` 拦截。页面强依赖 query 参数 `formId`（缺失时警告并跳转 `/questionList`），首屏并行拉取表单字段定义与已配置统计表列表（`GET /admin/form/formStatList`）后加载首个统计表结果（`POST /admin/form/getFormStat`）。用户可在多 Tab 间切换查看聚合统计表，新增/编辑/删除统计表配置（含分组字段、一次聚合、联合统计、二次统计、排序及内置子组件 `search-fields` 筛选条件，调用 `POST /admin/form/saveFormStat` 与 `POST /admin/form/removeFormStat`），并支持配置及通过 ECharts 弹窗查看折线统计图表。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 数据统计」（`/activitySet/dataStatistics`），静态配置 `meta.hidden: true` 不在左侧菜单展示，由上游数据上报/表单列表携带 `formId` 跳转进入。
- **URL 参数**：`formId`（必填）：待统计的表单 ID，缺失时在 `created` 中提示「缺少必要参数」并跳转 `/questionList`。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/dataStatistics`） · 静态隐藏：`True`
- 静态路由已声明 `meta.hidden: true`，无论后端 `res.path` 是否包含 `/activitySet/dataStatistics`，左侧导航栏均保持隐藏。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未配置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 物理路由裁剪；全局 `beforeEach` 守卫不按 `res.path` 拦截 URL 直达，已登录管理员携带有效 `formId` 可直接访问。

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部「查看图表」按钮仅在 `v-if="showChart"`（当前存在激活 Tab、表格有数据且已配置 `chartConfig.fieldX`）时渲染。
- 统计结果表格中，若列 `field.id.includes('qoq')` 且单元格有值，会在数值后附加 `%` 后缀；空值显示 `—`。
- 统计表配置弹窗内的联合统计配置列表仅在 `v-if="statisticsForm.unionItems.length"` 时显示；内嵌子组件 `search-fields` 中已被选中的字段在下拉项上受 `:disabled="searchFields.some(v => v.fieldName === field.fieldName)"` 禁用防重复。
- 引用字段（`refId != null && refId !== '' && Number(refId) !== -1`）在分组、统计结果、联合统计、排序、筛选与图表 X 轴候选中均被过滤排除；分组字段与统计结果字段互斥。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 4 个去重后端接口（5 个调用点）均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：仅在 `!this.formId` 时 → 弹出「缺少必要参数」警告并调用 `this.$router.push('/questionList')` 跳离页面，中止后续初始化。；结果：阻止缺少 `formId` 时发起无效统计查询。 （证据：`src/views/activity/dataReport/dataStatistics.vue#L339-L341`, `src/views/activity/dataReport/dataStatistics.vue#L611-L616`）
2. **[created]** 条件：仅在 `this.formId` 存在时 → 通过 `Promise.all` 并行执行 `getFieldList()`（经 `FormUtils.getFirstFieldList({formId})` 拉取字段列表并构建 `fieldsMap`）与 `getFormStatList()`（携带 `shId` 与 `formId` 调用 `formStatList` 拉取该表单已保存的统计表配置列表）。（覆盖 `callId`: activitySet__dataStatistics__c001__formStatList）；结果：填充 `fieldList`/`fieldsMap` 与 `formStatList`，若首次加载且存在统计表则将 `activeTab` 默认设为第一张统计表 ID。 （证据：`src/views/activity/dataReport/dataStatistics.vue#L618-L658`, `src/views/activity/dataReport/dataStatistics.vue#L830-L843`）
3. **[created]** 条件：仅在并行初始化完成且 `this.activeTab` 非空、对应统计表不含非法或引用字段时 → 调用 `getStatData()`，先校验分组与结果字段合法性，再携带 `shId` 与 `formStatId: activeTab` 调用 `getFormStat` 获取统计表格数据。（覆盖 `callId`: activitySet__dataStatistics__c003__getFormStat）；结果：渲染当前激活 Tab 对应的多维统计表格 `tableData`；若字段不合法则警告并置空表格数据。 （证据：`src/views/activity/dataReport/dataStatistics.vue#L622-L627`, `src/views/activity/dataReport/dataStatistics.vue#L889-L931`）

## 四、用户核心交互流

### 切换统计表 Tab 查看对应聚合数据（`switch_stat_tab`）
- **触发入口**：`统计表选项卡` / `@tab-click="handleTabClick" / watch.activeTab`（`src/views/activity/dataReport/dataStatistics.vue#L5-L22`, `src/views/activity/dataReport/dataStatistics.vue#L592-L598`）
- **前置条件**：存在至少一个已配置的统计表且新选 Tab 包含合法字段。
  1. 条件：点击切换 Tab 时 → `handleTabClick` 先销毁可能存在的 ECharts 实例 `myChart`，再调用 `getStatData()` 携带新 `activeTab` 请求 `getFormStat`。（`callId`: activitySet__dataStatistics__c003__getFormStat） → 结果：重新计算表格列 `currentFields` 并刷新 `tableData`。 （`src/views/activity/dataReport/dataStatistics.vue#L661-L669`, `src/views/activity/dataReport/dataStatistics.vue#L889-L931`）

### 添加或编辑统计表配置（含分组、聚合、联合/二次统计、排序与筛选）（`create_or_edit_stat_table`）
- **触发入口**：`添加统计表 / Tab 内编辑图标 / 弹窗「确 定」` / `@click="showAddStatistics" / @click.stop="editStatTable(item)" / @click="submitStatistics"`（`src/views/activity/dataReport/dataStatistics.vue#L11-L13`, `src/views/activity/dataReport/dataStatistics.vue#L33-L35`, `src/views/activity/dataReport/dataStatistics.vue#L53-L180`）
- **前置条件**：表名必填；一次/二次统计字段不可只填一半且不可重复（同一字段同统计方式）；联合统计需字段、类型、别名完整且别名不重复、`resultField` 满足 `[A-Za-z0-9_]+`；不可包含引用字段；排序配置须字段与方向完整。
  1. 条件：点击「添加统计表」或 Tab 内编辑图标打开配置弹窗 → 初始化空白表单或回显已有统计表配置（编辑时通过 `pruneReferenceFieldsInStatisticsForm()` 清理历史引用字段与无效排序），并在弹窗内通过 `search-fields` 本地子组件增删与切换筛选条件、增删一次统计/联合统计/二次统计与排序项。 → 结果：完成统计表表单数据编辑。 （`src/views/activity/dataReport/dataStatistics.vue#L167-L173`, `src/views/activity/dataReport/dataStatistics.vue#L672-L730`, `src/views/activity/dataReport/dataStatistics.vue#L756-L827`, `src/views/activity/dataReport/dataStatistics.vue#L856-L886`, `src/components/util/searchFields.vue#L1-L116`）
  2. 条件：点击「确 定」且全部表单完整性、去重与引用字段校验通过后 → 转换 `searchFields` 并组装 `groupFields`、`resultFieldConfig`、`secondStatConfig`、`unionStatConfig`、`sortConfig`（编辑时附加 `id`），调用 `saveFormStat` 提交保存。（`callId`: activitySet__dataStatistics__c004__saveFormStat） → 结果：返回 `errno === 0` 时提示「添加成功」或「编辑成功」并关闭弹窗。 （`src/views/activity/dataReport/dataStatistics.vue#L934-L1140`）
  3. 条件：仅在 `saveFormStat` 返回 `errno === 0` 时 → 调用 `getFormStatList()` 刷新统计表列表；若为编辑模式（`isEdit`）同时调用 `getStatData()` 重新拉取统计结果。（`callId`: activitySet__dataStatistics__c001__formStatList, activitySet__dataStatistics__c003__getFormStat） → 结果：页面 Tab 列表与当前统计结果表格同步更新。 （`src/views/activity/dataReport/dataStatistics.vue#L1128-L1133`）

### 删除统计表（`delete_stat_table`）
- **触发入口**：`Tab 内删除图标` / `@click.stop="deleteStatTable(item)"`（`src/views/activity/dataReport/dataStatistics.vue#L14-L16`）
- **前置条件**：需通过 `$confirm('确认删除该统计表吗？')` 二次确认。
  1. 条件：二次确认通过后 → 调用 `removeFormStat` 提交 `id: item.id` 删除统计表。（`callId`: activitySet__dataStatistics__c002__removeFormStat） → 结果：返回 `errno === 0` 时提示「删除成功」，否则提示 warning。 （`src/views/activity/dataReport/dataStatistics.vue#L733-L753`）
  2. 条件：仅在 `removeFormStat` 返回 `errno === 0` 时 → 重新调用 `getFormStatList()` 刷新统计表列表（若当前激活 Tab 被删除则自动切换至首个 Tab）。（`callId`: activitySet__dataStatistics__c001__formStatList） → 结果：移除已删统计表标签并保持有效默认选中项。 （`src/views/activity/dataReport/dataStatistics.vue#L644-L650`, `src/views/activity/dataReport/dataStatistics.vue#L743-L745`）

### 配置统计图表并弹窗查看 ECharts 可视化图表（`configure_and_view_chart`）
- **触发入口**：`图表配置 / 图表配置弹窗「确 定」/ 查看图表` / `@click="showChartConfig" / @click="submitChartConfig" / @click="showChartDialog"`（`src/views/activity/dataReport/dataStatistics.vue#L26-L32`, `src/views/activity/dataReport/dataStatistics.vue#L183-L259`）
- **前置条件**：打开「图表配置」要求存在当前激活 Tab（`activeTab` 非空）。；提交图表配置要求已选非引用 X 轴字段、至少 1 项 Y 轴数据且每项 `fieldY` 与 `name` 完整。；「查看图表」按钮仅在当前统计表已保存 `chartConfig.fieldX` 且 `tableData` 非空时可见。
  1. 条件：点击「图表配置」并配置标题、类型（折线图）、X/Y 轴字段、单位、显示记录数与曲线颜色后点击「确 定」 → 校验 X/Y 轴配置合法性后，携带当前统计表 `id`、`shId` 与 `chartConfig` 调用 `saveFormStat` 保存图表配置。（`callId`: activitySet__dataStatistics__c005__saveFormStat） → 结果：成功时提示「图表配置保存成功」、关闭配置弹窗并调用 `getFormStatList()` 同步最新 `chartConfig`。 （`src/views/activity/dataReport/dataStatistics.vue#L1143-L1243`）
  2. 条件：点击「查看图表」按钮时 → 打开 `chartDialogVis` 弹窗，延迟 100ms 执行 `initChart()` 初始化 ECharts 实例并注册 `window` 的 `resize` 监听，按 `chartConfig` 与 `tableData`（受 `showNum` 截断）渲染折线图；弹窗关闭或页面销毁时释放图表实例。 → 结果：在弹窗中展示当前统计表的 ECharts 折线图并响应窗口缩放及表格数据变化。 （`src/views/activity/dataReport/dataStatistics.vue#L599-L608`, `src/views/activity/dataReport/dataStatistics.vue#L1246-L1350`, `src/views/activity/dataReport/dataStatistics.vue#L1444-L1455`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__dataStatistics__c001__formStatList` | getFormStatList | `GET /admin/form/formStatList` | `d510e13f7d5faca9b2c07d0c37a9eb3a82782c4f8acf78c223a6d0bbaf37df2d` | - | `src/views/activity/dataReport/dataStatistics.vue#L634-L637` |
| `activitySet__dataStatistics__c002__removeFormStat` | i | `POST /admin/form/removeFormStat` | `7cda7439493e9711b4916b4ad76b1f0fa6358d45d56bfeb9e315e68f645d843f` | - | `src/views/activity/dataReport/dataStatistics.vue#L739-L741` |
| `activitySet__dataStatistics__c003__getFormStat` | getStatData | `POST /admin/form/getFormStat` | `36cb3414e313c1398cff5715dc106e3f3f4f787d015a7fa3bd830970242fb98a` | if (!currentStat) return ; if (hasInvalidFields) { this.$message.warning('当前统计表包含不支持的字段类型或引用字段，请重新配置') this.tableData = [] | `src/views/activity/dataReport/dataStatistics.vue#L913-L916` |
| `activitySet__dataStatistics__c004__saveFormStat` | 确 定 | `POST /admin/form/saveFormStat` | `15b9834f2f1b666db93215479d1b690b4c36ff4b5d5d7928fb687c99ea7b988c` | if (invalidSort) { return this.$message.warning('请完善排序配置') } | `src/views/activity/dataReport/dataStatistics.vue#L1126` |
| `activitySet__dataStatistics__c005__saveFormStat` | 确 定 | `POST /admin/form/saveFormStat` | `15b9834f2f1b666db93215479d1b690b4c36ff4b5d5d7928fb687c99ea7b988c` | if (!this.chartForm.fieldYList.length) { return this.$message.warning('请至少添加一个Y轴数据') } ; if (invalidY) { return this.$message.warning('请完善Y轴数据配置') } | `src/views/activity/dataReport/dataStatistics.vue#L1230` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `/questionList`（参数：无，`src/views/activity/dataReport/dataStatistics.vue#L614`）

## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/form/saveFormStat`：新增/编辑统计表多维聚合配置，或保存统计表关联的图表配置 `chartConfig`。（`src/views/activity/dataReport/dataStatistics.vue#L1126`, `src/views/activity/dataReport/dataStatistics.vue#L1230`）
- **[api_mutation]** `POST /admin/form/removeFormStat`：删除指定 ID 的统计表配置。（`src/views/activity/dataReport/dataStatistics.vue#L739-L741`）
- **[route_navigation]** `/questionList`：缺少 `query.formId` 参数时在 `created` 中重定向至 `/questionList`。（`src/views/activity/dataReport/dataStatistics.vue#L612-L615`）
- **[other]** `echarts.init + window.resize`：打开图表弹窗时创建 ECharts 实例并挂载 `window.resize` 监听，关闭弹窗或组件销毁时释放资源。（`src/views/activity/dataReport/dataStatistics.vue#L1246-L1258`, `src/views/activity/dataReport/dataStatistics.vue#L1444-L1455`）

- **边界/异常**：缺少路由参数 `formId` → `created` 中提示「缺少必要参数」并执行 `this.$router.push('/questionList')`（注意该路径不带 `/activitySet` 前缀，非已注册业务子路由全路径）。（`src/views/activity/dataReport/dataStatistics.vue#L612-L616`）
- **边界/异常**：历史统计表配置包含当前已不支持的字段类型、已被删除字段或表单引用字段（`isFormReferenceField`） → `getStatData()` 拦截请求并弹出「当前统计表包含不支持的字段类型或引用字段，请重新配置」警告，同时将 `tableData` 清空。（`src/views/activity/dataReport/dataStatistics.vue#L897-L909`）
- **边界/异常**：在 `search-fields` 中点击「添加」但所有可用分组字段均已添加为筛选条件 → `addField()` 提示「暂无更多搜索选项！」并阻止继续添加重复筛选行。（`src/components/util/searchFields.vue#L79-L82`）
- **边界/异常**：点击「图表配置」时当前表单尚未创建任何统计表（`!activeTab`） → 提示「请先选择一个统计表」并不打开图表配置弹窗。（`src/views/activity/dataReport/dataStatistics.vue#L1143-L1146`）
- **边界/异常**：获取字段列表、统计表列表、统计数据或保存配置发生异常 → 各自 `try/catch` 捕获错误并弹出对应 `this.$message.error(...)` 提示，同时在 `finally` 中重置 `tableLoading = false`。（`src/views/activity/dataReport/dataStatistics.vue#L654-L657`, `src/views/activity/dataReport/dataStatistics.vue#L839-L842`, `src/views/activity/dataReport/dataStatistics.vue#L924-L930`, `src/views/activity/dataReport/dataStatistics.vue#L1136-L1139`, `src/views/activity/dataReport/dataStatistics.vue#L1239-L1242`）

## 八、待核实项与不确定性

- 无显式不确定项。
