# `/stat/memberIndustry` — 统计报表 > 会员行业

- **`pageId`**：`stat__memberIndustry` · **菜单域**：`stat` · **路由类型**：`page` · **复杂度**：`SIMPLE_CRUD`
- **入口组件**：`src/views/stat/memberIndustry.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L4037-L4044`

## 一、页面概览

「会员行业」页（/stat/memberIndustry）位于「统计报表 -> 会员行业」，用「会员行业统计表」纵向表格与柱状图展示本协会会员按行业的数量分布。左侧菜单显隐由后端下发的菜单路径重算决定，但不限制已登录管理员通过 URL 直达，也没有 meta.adminPerm 级别限制。页面只有一个首屏请求：created 中同步调用 getData()，经 /admin/user/industry/industryStat 取回 {industry, num} 数组后映射为 {name, value} 并按会员数量倒序，再分别喂给本地子组件 vertical-table 与 ColumnChart。页面没有任何按钮、筛选或表单，交互仅为图表原生的悬浮提示与超量数据时的缩放滑块。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「统计报表 -> 会员行业」进入 /stat/memberIndustry；已登录管理员也可直接在地址栏访问该路由。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/stat/memberIndustry`） · 静态隐藏：`False`
- 路由块（asyncRouterMap 中 /stat 的 children）只声明 meta.title: '会员行业'，没有静态隐藏标记，也没有配置 meta.adminPerm
- 左侧菜单显隐由 permission.js 的 getAddRoute 按后端 ChamberDetail 返回的角色菜单路径重算 meta.hidden：有 meta.adminPerm 时按管理员级别与自身 hidden 判定，否则执行 !checkPathExistence(role, route[i].path, path)——后端返回 /stat/memberIndustry 时左侧菜单显示，未返回时隐藏

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 permission.js 的 whiteList（'/printf'、'/certAutoForNode'、'/member-view-iframe'、'/audit-user-iframe'、'/subFormList'）内；缺少 shId / adminId / authorization 任一登录态时 302 到 /login，因此进入本页必须先登录
- 登录态就绪后动态路由全量 addRoutes 注册，beforeEach 只做两件事：命中 to.matched 里的 meta.adminPerm 且 getCurrentAdminLevel() < adminPerm 时重定向 /dashboard/home，否则放行；本路由没有 adminPerm，所以后端菜单未下发该路径也不会阻断 URL 直接访问（菜单路径只影响左侧菜单显隐）

### 2.3 页内控件门控（`uiElementGuards`）
- 模板中不存在任何按钮、表单、筛选控件或 v-if / v-show / :disabled 可见性守卫：标题「会员行业统计表」、纵向表格与柱状图恒渲染，内容完全由 created 中 getData() 的返回值驱动
- vertical-table 始终接收 headers（会员行业：/ 会员数量：两行表头）与 memberData，并按 includeHeaders 默认 true 生成 'title' 首列
- ColumnChart 固定以 id="column"、width="100%"、height="600px"、theme 默认浅色渲染，数据超过 25 个行业时自动追加 dataZoom 滑块

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：1 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 1 条 xhy-api 后端接口契约（/admin/user/industry/industryStat），经 Spring Security AuthenticationFilter + TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装自动注入 shId 公共参数，并附加 MD5 签名、signTimeStamp 与 X-CONSOLE-VERSION 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 中直接 this.getData()（未 await），getData 调用 industryStat({shId: this.$getShId()}) → GET /admin/user/industry/industryStat；errno === 0 时先取 res.data || []，再 map 成 {value: item.num, name: item.industry} 并按 (a, b) => b.value - a.value 倒序，errno 非 0 时 this.$message.warning(res.errmsg)。（覆盖 `callId`: stat__memberIndustry__c001__industryStat）；结果：memberData 被填充为按会员数量倒序的行业数组，纵向表格与柱状图同源渲染；否则弹出 warning 提示且 memberData 保持空数组。 （证据：`src/views/stat/memberIndustry.vue#L42-L44`, `src/views/stat/memberIndustry.vue#L48-L64`, `src/views/stat/memberIndustry.vue#L6`, `src/views/stat/memberIndustry.vue#L12`）

## 四、用户核心交互流

无独立用户交互流（纯重定向、共享布局壳层或只读页面）。

## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `stat__memberIndustry__c001__industryStat` | getData | `GET /admin/user/industry/industryStat` | `076d478121aaef3674157bb1f16d183afa5d3d616a69544f6a15a44d13557e3c` | - | `src/views/stat/memberIndustry.vue#L49` |

## 六、共享组件与跨页跳转


## 七、副作用与异常边界

- **[other]** `ColumnChart（src/components/EChartsComponents/ColumnChart.vue#watch.data）`：created 的异步响应把 memberData 整体替换为新数组，触发 ColumnChart 的 data watcher 重新执行 createChart()（内部先 echarts.getInstanceByDom + dispose 再 init + setOption 重绘）；行业数超过 25 时追加 dataZoom 滑块（start 0 / end 60），beforeDestroy 时 dispose 实例。（`src/components/EChartsComponents/ColumnChart.vue#L34-L40`, `src/components/EChartsComponents/ColumnChart.vue#L105-L114`, `src/components/EChartsComponents/ColumnChart.vue#L132-L139`）

- **边界/异常**：接口返回 res.errno !== 0 → $message.warning(res.errmsg) 提示，memberData 保持 []；纵向表格仍会渲染「会员行业：」与「会员数量：」两行（getValues 对空数组 reduce 出仅含 title 的行），柱状图 xAxis/series 为空。（`src/views/stat/memberIndustry.vue#L60-L62`, `src/components/table/VerticalTable.vue#L38-L50`）
- **边界/异常**：industryStat 请求在请求层 reject（网络异常 / HTTP 错误 / 超时，非 errno 业务失败） → getData 只有 .then 没有 .catch，该 rejection 未被页面捕获；错误提示由全局 axios 响应拦截器统一给出（「后台不能连接，请检查网络或联系协会易系统管理员」，401/556 另走统一登出），memberData 保持 []，纵向表格与柱状图维持空态。（`src/views/stat/memberIndustry.vue#L48-L64`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：接口成功但 res.data 为 null / undefined → this.memberData = res.data || [] 归一为空数组，不会抛错，页面呈现空表 + 空图。（`src/views/stat/memberIndustry.vue#L50-L51`）
- **边界/异常**：某条行业数据缺少 num 或 industry 字段 → 映射后 value / name 为 undefined，纵向表格对应单元格显示为空；排序 (a, b) => b.value - a.value 对 undefined 相减得到 NaN，该条目的相对顺序不稳定。（`src/views/stat/memberIndustry.vue#L53-L58`, `src/components/table/VerticalTable.vue#L45-L49`）
- **边界/异常**：roundBar 组件：L20 已 import 且 L26 已注册，但模板中的 <roundBar> 调用在 L10 被注释掉 → 该组件未绑定到任何模板节点，属不可达的未使用注册（死代码），首屏不会渲染饼状图。（`src/views/stat/memberIndustry.vue#L10`, `src/views/stat/memberIndustry.vue#L19-L26`）
- **边界/异常**：页面生命周期后续无刷新入口 → mounted 为空实现，模板也没有刷新按钮/定时器，首屏之后行业数据不会自动更新，只能整页刷新重新触发 created 的 getData。（`src/views/stat/memberIndustry.vue#L42-L46`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：柱状图的轴标签、提示框与缩放交互由 ColumnChart 内部 ECharts 实现（xAxis axisLabel interval: 0、rotate: 20，tooltip trigger: 'item'），表格的列定义与取值行由 VerticalTable 的 getComputedHeaders / getValues 两个 computed 生成（每列宽度在组件模板里固定 width="100px"，不是 computed 产物），二者均不是本页入口文件的行为，行业数过多时的可读性取决于此内部实现。（`src/components/EChartsComponents/ColumnChart.vue#L57-L114`, `src/components/table/VerticalTable.vue#L38-L50`, `src/components/table/VerticalTable.vue#L8-L14`）
- **[other]**（`refId=None`）：industryStat 在页面侧只显式传 shId、不带分页与筛选参数；但全局 axios 的 handleCommonParams 在参数对象不含 branchId 且本地已有分会身份（haveBranch=1 且 branchId>0）时会兜底补上当前分会 branchId，因此实际统计范围可能随当前分会身份变化。返回体是后端聚合好的行业计数（item.industry / item.num），后端是否合并同义行业名、是否为 0 个会员的行业补零，前端不可见也无法校验。（`src/views/stat/memberIndustry.vue#L48-L58`, `src/plugins/axios.js#L226-L243`）
