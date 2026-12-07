# `/stat/statMember` — 统计报表 > 会员统计

- **`pageId`**：`stat__statMember` · **菜单域**：`stat` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/stat/statMember.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L4029-L4036`

## 一、页面概览

「会员统计」页（/stat/statMember）位于「统计报表 -> 会员统计」，用于按起止年份（可选 2022 起至今）与会员等级多选组合，展示历年全部会员的人数统计表（首列 year 标识 + 由 xData 动态生成的列 + 总计列）与按年分组的柱状图（单元素 xAxis 分类轴，series 由 memberData 各键生成、name 为 key+'年'，未设置 stack）。左侧菜单显隐由后端 res.path 动态重算，但不影响已登录管理员通过 URL 直达，也无 meta.adminPerm 级别限制。首屏在 created 中先请求 /admin/job/listV2 拉取会员等级，再在其 then/catch 回调里串行请求 /admin/stat/memberFeeResults 出表并调用 drawChart 重建 Echart 配置；页面无跨页共享组件、无全局抽屉、无跨页跳转，仅本地折叠子组件 src/components/datav/echart/index.vue。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「统计报表 -> 会员统计」（父路由 /stat，component: Home）进入 /stat/statMember；也可由已登录管理员直接在地址栏访问该 URL。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/stat/statMember`） · 静态隐藏：`False`
- 路由声明在 asyncRouterMap 的 /stat 父路由下（path 'statMember'、meta.title「会员统计」），未设置静态隐藏（staticHidden: false），未配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏覆盖名单内
- 左侧导航菜单显隐由 permission.js 的 getAddRoute 在 ChamberDetail 返回后重算 child.meta.hidden：第 42–44 行未配置 adminPerm 时取 !checkPathExistence(role, '/stat', '/stat/statMember')，即后端返回的菜单里存在该路径时左侧菜单显示、未返回时隐藏；该计算只决定菜单展示，不改动路由注册与 URL 直达能力

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 登录白名单数组（/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）内，缺少 shId / adminId / Authorization 时 beforeEach 统一重定向至 /login
- 登录后动态路由全量 addRoutes 注册，beforeEach 不按 res.path 拦截 URL 直达，本路由无 meta.adminPerm 级别限制、无 proRouter 物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 「选择开始年份」「选择结束年份」两个 el-date-picker 均为 type="year"、value-format="yyyy"，且 pickerOptions.disabledDate 把可选年份限定为 2022 ≤ 年份 ≤ 当前系统年份（new Date(v).getFullYear() < 2022 || new Date(v).getFullYear() > new Date().getFullYear()）
- 会员等级为 el-select multiple（width: 600px、placeholder「请选择」），选项由 v-for="job in jobs" 以 job.id / job.jobName 渲染，无 disabled 与 v-if 限制
- 表格标题常显「{{startYear}} - {{endYear}}年全部会员统计表」；数据列由 v-for="item in xData" 动态生成，单元格与「总计」列统一经 getTableValue 把 null / undefined / '' 补 0，年份列单独用 scope.row.year || '' 展示
- Echart 图表区块常显（height="400px" width="100%"），options 由 drawChart() 在每次 memberFeeResults 成功/失败回调中重建后通过组件 watch(deep: true) 触发 setOption

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：2 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 2 条 xhy-api 后端接口（/admin/job/listV2、/admin/stat/memberFeeResults），均处于 Spring Security AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 的 Bearer Token 登录态校验之下；两处调用都显式传入 shId，全局 Axios 请求拦截器附加 Authorization: Bearer <token> 与 X-CONSOLE-VERSION，请求封装在参数缺省时补 shId / branchId 并附加 MD5 计算的 sign 与 signTimeStamp 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 调用 this.getJobList()：以 { shId: this.$getShId(), jobLevel: 0, branchId: 0 } 请求 /admin/job/listV2（memberJobList）。成功分支先取 res = res.data || {}，把 res.list || [] 赋给 this.jobs，再遍历 jobs 生成 jobMap[item.id] = item.jobName，随后在同一个 then 回调里调用 this.statMemberFee()。（覆盖 `callId`: stat__statMember__c001__memberJobList）；结果：会员等级多选项（jobs）与 id→名称映射 jobMap 就绪，并驱动下一步统计请求；catch 分支（获取职位列表失败）同样把 jobs / jobMap 置空后调用 this.statMemberFee()，此时 jobIds 回退表达式 Array.from([], ({id}) => id).join(',') 得到空字符串一并提交，后端如何解释空 jobIds 见 uncertainties。 （证据：`src/views/stat/statMember.vue#L98-L100`, `src/views/stat/statMember.vue#L111-L134`）
2. **[created]** 条件：仅在 /admin/job/listV2 的 then 或 catch 回调执行后（串行依赖，非并发发起） → 调用 statMemberFee() 请求 /admin/stat/memberFeeResults（memberFeeResults），入参 shId、startYear（data 默认 '2022'）、endYear（data 默认 '2022'）、jobIds = this.checkedJobs.length > 0 ? this.checkedJobs.join(',') : Array.from(this.jobs, ({id}) => id).join(',')（未勾选任何等级时回退为全部等级 id 逗号拼接）；成功后回填 xData / unPayData / payData / yearData / memberData / statMemberList，并把 memberData 逐键展开为 seriesData（name: key + '年'、type: 'bar'），最后调用 this.drawChart()。（覆盖 `callId`: stat__statMember__c002__memberFeeResults）；结果：渲染历年会员人数统计表与按年分组的柱状图：xAxis 为单元素分类轴（data 取 xData，axisLabel.formatter 把每个标签按字符拆行），series 直接取由 memberData 各键生成的 seriesData（name 为 key+'年'、type 'bar'，未设置 stack）；接口报错时 catch 将 xData、unPayData、payData、yearData、memberData、statMemberList、seriesData 全部清空后仍调用 drawChart()，页面呈现空表与空图表（unPayData / payData / yearData 仅被赋值，模板与 drawChart 均未消费）。 （证据：`src/views/stat/statMember.vue#L141-L180`, `src/views/stat/statMember.vue#L189-L231`）

## 四、用户核心交互流

### 切换统计起止年份刷新会员统计表与图表（`flow_change_year_range`）
- **触发入口**：`选择开始年份 / 选择结束年份` / `@change="statMemberFee"`（`src/views/stat/statMember.vue#L4-L8`）
- **前置条件**：所选年份须落在 pickerOptions.disabledDate 允许范围内（2022 至当前年份），范围外日期在选择器中被禁用；本流程的 statMemberFee 请求只在 el-date-picker 的 change 事件触发时发起（created 链与 jobChange 同样会调用 statMemberFee），v-model 已先更新 startYear / endYear
  1. 条件：无条件（任一 year picker 的 change 事件） → 以新的 startYear / endYear 调用 statMemberFee()，重新请求 /admin/stat/memberFeeResults，jobIds 仍按 checkedJobs 是否为空决定是所选 id 拼接还是全部等级 id 拼接。（`callId`: stat__statMember__c002__memberFeeResults） → 结果：表格动态列（xData）、各年人数（memberData）与图表 series 随新年份区间整体刷新，标题同步显示「{{startYear}} - {{endYear}}年全部会员统计表」。 （`src/views/stat/statMember.vue#L4-L8`, `src/views/stat/statMember.vue#L28`, `src/views/stat/statMember.vue#L141-L155`）

### 多选会员等级后刷新统计（`flow_select_job_levels`）
- **触发入口**：`会员等级多选下拉（placeholder「请选择」）` / `@change="jobChange"`（`src/views/stat/statMember.vue#L10-L17`）
- **前置条件**：等级选项来自首屏 /admin/job/listV2 返回的 jobs，列表为空时下拉无任何可选项；下拉为 multiple，可同时勾选多个等级
  1. 条件：无条件 → jobChange(value) 先按 value.length 计算 checkedCount，更新 checkAll = checkedCount === this.jobs.length 与 isIndeterminate = checkedCount > 0 && checkedCount < this.jobs.length，再调用 this.statMemberFee()。 → 结果：仅维护全选/半选辅助状态（模板中对应的「全选」checkbox 区块已整体注释，这两个状态在视图中无消费方），随后在同一次调用栈内进入统计请求。 （`src/views/stat/statMember.vue#L182-L187`）
  2. 条件：无条件（紧随上一步同步发起，无 await 阻塞） → statMemberFee() 以 checkedJobs.length > 0 ? this.checkedJobs.join(',') : Array.from(this.jobs, ({id}) => id).join(',') 作为 jobIds 请求 /admin/stat/memberFeeResults，并回填表格与图表。（`callId`: stat__statMember__c002__memberFeeResults） → 结果：表格与柱状图只统计所选等级；清空全部勾选时 jobIds 回退为全部等级 id 拼接，等价于不限等级。 （`src/views/stat/statMember.vue#L141-L148`, `src/views/stat/statMember.vue#L182-L187`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `stat__statMember__c001__memberJobList` | getJobList | `GET /admin/job/listV2` | `ec6caabed992e66bb1d1262d2d2cfcfac9c63ac7b7e62b9587eea1c42727e8c9` | - | `src/views/stat/statMember.vue#L113-L117` |
| `stat__statMember__c002__memberFeeResults` | 选择开始年份 | `GET /admin/stat/memberFeeResults` | `5514e1f9af81e54b49302ccb3ce4a219c4cf334345e3f59ee7e7807e063b74e5` | - | `src/views/stat/statMember.vue#L143-L148` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `stat__statMember__c001__memberJobList` | `data.list` | `list` | 是 | - | `src/views/stat/statMember.vue#L119` |
| `stat__statMember__c002__memberFeeResults` | `data.xData` | `xData` | 是 | - | `src/views/stat/statMember.vue#L150` |
| `stat__statMember__c002__memberFeeResults` | `data.unPayData` | `unPayData` | 是 | - | `src/views/stat/statMember.vue#L151` |
| `stat__statMember__c002__memberFeeResults` | `data.payData` | `payData` | 是 | - | `src/views/stat/statMember.vue#L152` |
| `stat__statMember__c002__memberFeeResults` | `data.yearData` | `yearData` | 是 | - | `src/views/stat/statMember.vue#L153` |
| `stat__statMember__c002__memberFeeResults` | `data.memberData` | `memberData` | 是 | - | `src/views/stat/statMember.vue#L154` |
| `stat__statMember__c002__memberFeeResults` | `data.statMemberList` | `statMemberList` | 是 | - | `src/views/stat/statMember.vue#L155` |

## 六、共享组件与跨页跳转


## 七、副作用与异常边界

- **[other]** `Echart（src/components/datav/echart/index.vue）`：页面挂载的本地折叠子组件 Echart 内部 mixinsApplied resizeMixins：created 时 window.addEventListener('resize', 300ms 防抖 resize 方法)，beforeDestroy 时移除监听并 dispose 图表；其 watch 对 options 做 deep 监听后执行 this.chart.setOption(options, true) 覆盖式重绘，因此本页每次 drawChart() 重建 options 都会触发整图重绘。（`src/views/stat/statMember.vue#L47-L54`, `src/components/datav/echart/index.vue#L39-L58`, `src/components/datav/echart/resizeMixins.js#L21-L32`）

- **边界/异常**：脚本中的 handleCheckAllChange(val)（一键全选等级） → 模板中对应的 el-checkbox / el-checkbox-group 区块整段被注释（第 19–26 行），唯一引用也只出现在注释里（第 126 行 // this.handleCheckAllChange(true)），该方法没有任何触发入口、不可达，属死代码；页面上不存在「全选」按钮，全量等级只能通过清空 checkedJobs 让 jobIds 回退为全部等级 id 达成。（`src/views/stat/statMember.vue#L19-L26`, `src/views/stat/statMember.vue#L126`, `src/views/stat/statMember.vue#L135-L139`）
- **边界/异常**：/admin/stat/memberFeeResults 在 HTTP/网络层失败（进入 catch 分支；业务 errno !== 0 不会进 catch，http.get 原样 resolve 响应体） → console.error('获取会员统计数据失败:', err) 后把 xData、unPayData、payData、yearData、memberData（置 {}）、statMemberList、seriesData 全部清空，仍调用 drawChart()，页面呈现空表格与空系列图表；本页自身不追加提示，网络/HTTP 类失败的用户可见提示来自全局 axios 响应拦截器——非 401/556 先弹「后台不能连接，请检查网络或联系协会易系统管理员」并 reject，401/556 走 handleSessionExpiration 登录过期流程。（`src/views/stat/statMember.vue#L169-L179`, `src/plugins/axios.js#L177-L196`, `src/plugins/axios.js#L172-L174`）
- **边界/异常**：/admin/job/listV2 请求失败（catch 分支） → console.error('获取职位列表失败:', err) 后 jobs 与 jobMap 置空，仍调用 statMemberFee()；此时 jobIds 表达式 Array.from([], ({id}) => id).join(',') 得到空字符串并原样提交给 /admin/stat/memberFeeResults。（`src/views/stat/statMember.vue#L128-L133`, `src/views/stat/statMember.vue#L147`）
- **边界/异常**：接口未返回 memberData（null）或返回空对象 → 第 154 行已用 `res.memberData || {}` 把 null / undefined 归一为 {}，因此第 157 行 `if (that.memberData)` 恒成立；随后 `that.seriesData = []` 重置，空对象 for...in 无迭代，seriesData 保持空数组，柱状图无 series 数据但仍会渲染坐标轴；表格仍按 statMemberList 正常渲染。（`src/views/stat/statMember.vue#L154-L168`）
- **边界/异常**：表格单元格值为 null / undefined / 空字符串 → getTableValue 统一返回数字 0，动态列与「总计」列不出现空白格；年份列使用 `scope.row.year || ''` 单独处理，无年份时显示为空而非 0。（`src/views/stat/statMember.vue#L30-L44`, `src/views/stat/statMember.vue#L104-L109`）
- **边界/异常**：首次进入页面时 mounted 钩子 → mounted() 为空实现（无任何请求或副作用），首屏 2 个请求全部由 created -> getJobList 的链式回调发起；路由 keepAlive 为 false，因此不存在 activated 重复激活时的刷新逻辑。（`src/views/stat/statMember.vue#L95-L100`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：jobIds 在未勾选任何等级时由 Array.from(this.jobs, ({id}) => id).join(',') 生成；若 /admin/job/listV2 返回空列表或列表项缺少 id，该表达式为空字符串，jobIds 会以空串提交，后端对空 jobIds 的解释（全部等级 / 无匹配）需运行时确认。（`src/views/stat/statMember.vue#L143-L148`）
- **[conditional_shared_component]**（`refId=None`）：图表渲染完全委托给本地折叠子组件 Echart 及其 resizeMixins（echarts 主题注册、init、resize 防抖），其内部对 options 的渲染细节未在本页入口切片内展开；本页只负责构造 options（tooltip trigger 'axis' + axisPointer 'shadow'、单元素 xAxis 分类轴、series 取 seriesData 的 bar 系列，无 stack），payData / unPayData / yearData 虽被回填但未参与绘图。（`src/components/datav/echart/index.vue#L39-L66`, `src/views/stat/statMember.vue#L189-L231`）
