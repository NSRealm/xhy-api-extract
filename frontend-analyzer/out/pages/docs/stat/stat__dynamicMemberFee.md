# `/stat/dynamicMemberFee` — 统计报表 > 会费动态统计

- **`pageId`**：`stat__dynamicMemberFee` · **菜单域**：`stat` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/stat/dynamicMemberFee.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L4069-L4076`

## 一、页面概览

「会费动态统计」页（/stat/dynamicMemberFee）位于「统计报表 -> 会费动态统计」，按会员类型、分支机构与起止年份区间统计每名会员逐年的会费缴纳与缴费时间。左侧菜单显隐由后端下发的菜单路径重算决定，但不限制已登录管理员通过 URL 直达，也没有 meta.adminPerm 级别限制。首屏 created 中先按 $fixedMemberType() 落到允许的会员类型并拼装分会下拉（全部 / 总会 / branchType !== 3 的分支机构），随后 await getList() 调用 /admin/stat/statMemberFee 拉取分页列表，再由 getColumn() 按年份区间动态生成「YYYY年会费」「YYYY年缴费时间」列。交互上四个筛选控件变更即查、分页翻页/切换条数复用 getList，「导出」经 /admin/stat/exportStatMemberFee 取回文件地址后整页跳转下载。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「统计报表 -> 会费动态统计」进入 /stat/dynamicMemberFee；已登录管理员也可直接在地址栏访问该路由。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/stat/dynamicMemberFee`） · 静态隐藏：`False`
- 路由块（asyncRouterMap 中 /stat 的 children）只声明了 meta.title: '会费动态统计'，既没有静态隐藏标记，也没有配置 meta.adminPerm
- 左侧菜单显隐由 permission.js 的 getAddRoute 按后端 ChamberDetail 返回的角色菜单路径重算 meta.hidden：有 meta.adminPerm 时按管理员级别与自身 hidden 判定，否则执行 !checkPathExistence(role, route[i].path, path)——后端返回该路径时左侧菜单显示，未返回时隐藏

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 permission.js 的 whiteList（'/printf'、'/certAutoForNode'、'/member-view-iframe'、'/audit-user-iframe'、'/subFormList'）内；缺少 shId / adminId / authorization 任一登录态时 302 到 /login，因此进入本页必须先登录
- 登录态就绪后动态路由全量 addRoutes 注册，beforeEach 只做两件事：命中 to.matched 里的 meta.adminPerm 且 getCurrentAdminLevel() < adminPerm 时重定向 /dashboard/home，否则放行；本路由没有 adminPerm，所以后端菜单未下发该路径也不会阻断 URL 直接访问（菜单路径只影响左侧菜单显隐）

### 2.3 页内控件门控（`uiElementGuards`）
- 「会员类型」筛选区块仅当 $isMixedMemberType() 为真（协会 memberTypeExist === 3，个人+单位混合）时渲染，下拉选项由 memberTypeFilterOptions → this.$memberTypeOptions() 按会员类型裁剪为「个人 / 单位」
- 单类型协会在 created 中把 memberType 默认值 1 覆盖为 this.$fixedMemberType()（memberTypeExist 为 1 或 2 时返回固定类型）
- 表格「代表人」「联络人」两列仅在 memberType === 2（单位会员）时渲染，「姓名」列仅在 memberType === 1（个人会员）时渲染
- 「待缴会费」列用 v-slot 取 totalOweFee，数值仅在 totalOweFee !== 0 时输出
- 年度列不在模板中硬编码，由 getColumn() 按 开始年..结束年 逐年后插 {label: end + '年会费', prop: 'payAmount_' + end} 与 {label: end + '年缴费时间', prop: 'payTime_' + end}
- 开始年选择器 :picker-options="startDatePicker"（beginDate 实现）、结束年选择器 :picker-options="endDatePicker"（processDate 实现：年份小于 startYear 或大于当前年时 disabledDate 返回 true）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：2 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 2 条 xhy-api 后端接口契约（/admin/stat/statMemberFee 与 /admin/stat/exportStatMemberFee），均经 Spring Security AuthenticationFilter + TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装自动注入 shId / branchId 公共参数，并附加 MD5 签名、signTimeStamp 与 X-CONSOLE-VERSION 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（在首个接口调用之前同步执行） → 先取 this.$fixedMemberType()：协会 memberTypeExist 为 1 或 2（单类型）时把 data 里默认的 memberType: 1 覆盖为固定类型，为 3（混合）时返回 null、保持 1；随后把 branchList 初始化为 [{branchId: '', branchName: '全部'}, {branchId: 0, branchName: this.chamberDisplayName}]，再把 branchListMixin 中 item.branchType !== 3 的分支 push 进去。；结果：确定本次查询的默认会员类型，并生成「请选择分支机构(默认全部)」的可选项：全部（branchId: ''）、总会（branchId: 0）与各分支机构（branchType 3 已被过滤）。 （证据：`src/views/stat/dynamicMemberFee.vue#L105-L123`, `src/views/stat/dynamicMemberFee.vue#L124-L138`, `src/common/memberType.js#L106-L118`, `src/common/mixin.js#L286-L290`）
2. **[created]** 条件：无条件（created 内唯一带 await 的调用，getColumn 必须等本请求返回后才执行） → await this.getList()：先过守卫 if(!this.startYear || !this.endYear) return;，再置 tableLoading = true，用 buildQueryParams({page, size}) 组装 shId（this.$getShId()）、memberType、startYear/endYear（Number 化）、page/size，并在 this.branchId !== '' && this.branchId != null 时附加 branchId（因此「总会」的 0 不会被当成未选），随后 GET /admin/stat/statMemberFee。（覆盖 `callId`: stat__dynamicMemberFee__c001__getDynamicStatMemberFee）；结果：请求 resolve 时：errno === 0 把 res.data.list 写入 list、res.data.total 写入 total，errno 非 0 时 $message.error(res.errmsg)；这两条 resolve 分支最后都把 tableLoading 复位为 false 并继续 await this.getColumn()。但请求在请求层 reject（网络异常 / HTTP 错误 / 超时）时没有 try/catch 兜底：tableLoading 停在 true（v-loading 遮罩不消失），getColumn 与后续流程都不执行，该 rejection 未被页面捕获。 （证据：`src/views/stat/dynamicMemberFee.vue#L139`, `src/views/stat/dynamicMemberFee.vue#L146-L157`, `src/views/stat/dynamicMemberFee.vue#L158-L174`）
3. **[created]** 条件：无条件（getList 末尾 await this.getColumn()；仅在列表请求 resolve、tableLoading 复位之后才执行，请求 reject 时不会走到） → getColumn() 用 Number(startYear) 与 Number(endYear) 从结束年递减到开始年，逐年后插「YYYY年会费」与「YYYY年缴费时间」两组列定义，真正的 this.tableColumn = column 赋值放在 this.$nextTick 回调内（方法本身未声明 async，await 不产生额外串行阻塞）。；结果：表格动态年份列按「结束年在左、开始年在右」的顺序生成并渲染；endYear < startYear 时 while (start <= end) 不执行，tableColumn 为空数组，只保留固定列。 （证据：`src/views/stat/dynamicMemberFee.vue#L173`, `src/views/stat/dynamicMemberFee.vue#L175-L200`, `src/views/stat/dynamicMemberFee.vue#L56-L75`）

## 四、用户核心交互流

### 切换会员类型 / 分支机构 / 年份区间重新统计会费（`flow_refresh_member_fee_stat`）
- **触发入口**：`会员类型下拉、分支机构下拉、选择开始年、选择结束年` / `@change="getList"（四个筛选控件都直接绑定 getList）`（`src/views/stat/dynamicMemberFee.vue#L7`, `src/views/stat/dynamicMemberFee.vue#L16-L17`, `src/views/stat/dynamicMemberFee.vue#L27-L37`, `src/views/stat/dynamicMemberFee.vue#L39-L48`）
- **前置条件**：startYear 与 endYear 均非空：任一为空时 getList 命中 if(!this.startYear || !this.endYear) return;，静默返回、不发请求也不显示 loading；「会员类型」区块仅在 $isMixedMemberType() 为真时可见，单类型协会无法切换会员类型
  1. 条件：无条件（在通过 startYear / endYear 非空校验之后） → getList() 置 tableLoading = true，buildQueryParams 重新组装 shId、memberType、startYear、endYear、page、size（branchId 仅在其 !== '' && != null 时附加），发起 GET /admin/stat/statMemberFee。（`callId`: stat__dynamicMemberFee__c001__getDynamicStatMemberFee） → 结果：列表与 total 按新筛选条件刷新，分页器总数同步更新；errno 非 0 时以 $message.error(res.errmsg) 提示。 （`src/views/stat/dynamicMemberFee.vue#L158-L172`, `src/views/stat/dynamicMemberFee.vue#L146-L157`）
  2. 条件：无条件（紧接在 getList 的 tableLoading 复位之后） → await this.getColumn() 按新的起止年份重建 tableColumn，在 $nextTick 里批量写入「YYYY年会费」与「YYYY年缴费时间」列。 → 结果：表格年度列随筛选区间增删，列顺序为结束年在前、开始年在后。 （`src/views/stat/dynamicMemberFee.vue#L173`, `src/views/stat/dynamicMemberFee.vue#L175-L200`）

### 翻页与切换每页条数（`flow_paginate_member_fee`）
- **触发入口**：`分页器页码 / 每页条数选择` / `@size-change="handleSizeChange" @current-change="handleCurrentChange"`（`src/views/stat/dynamicMemberFee.vue#L77-L79`）
- **前置条件**：分页器 :page-sizes 取自全局 mixin 的 pageSizeArrayMixin（默认 [10, 20, 50, 100]），:total 绑定 getList 返回的 total
  1. 条件：仅在每页条数变化时（size-change） → handleSizeChange(size) 先 this.size = size、this.page = 1，再 await this.getList() 重新请求第一页。（`callId`: stat__dynamicMemberFee__c001__getDynamicStatMemberFee） → 结果：回到第 1 页并按新的 page/size 组合刷新列表，同时重建年度列。 （`src/views/stat/dynamicMemberFee.vue#L201-L205`, `src/views/stat/dynamicMemberFee.vue#L161-L165`, `src/common/mixins/commonMixins.js#L9`）
  2. 条件：仅在页码变化时（current-change） → handleCurrentChange(val) 先 this.page = val，再 await this.getList() 请求目标页。（`callId`: stat__dynamicMemberFee__c001__getDynamicStatMemberFee） → 结果：列表切换到目标页码对应数据，筛选条件（会员类型 / 分会 / 年份）保持不变。 （`src/views/stat/dynamicMemberFee.vue#L207-L210`, `src/views/stat/dynamicMemberFee.vue#L161-L165`）

### 导出当前筛选条件下的会费动态统计明细（`flow_export_member_fee`）
- **触发入口**：`导出` / `@click="clickExport"`（`src/views/stat/dynamicMemberFee.vue#L52`）
- **前置条件**：无任何前置校验：clickExport 不像 getList 那样检查 startYear/endYear，年份为空时 buildQueryParams 会以 Number('') === 0 作为起止年份提交；导出期间界面挂一条 duration: 0 的常驻通知「文件正在导出中.....」，需等接口 finally 才关闭
  1. 条件：无条件 → clickExport() 调 buildQueryParams()（不带 page/size，只带 shId、memberType、startYear、endYear 与可选 branchId），并通过 this.$notify 弹出 title「提示」、message「文件正在导出中.....」、duration: 0 的常驻成功通知。 → 结果：导出参数与当前筛选条件一致，页面出现不会自动消失的导出中提示。 （`src/views/stat/dynamicMemberFee.vue#L212-L219`, `src/views/stat/dynamicMemberFee.vue#L146-L157`）
  2. 条件：无条件（在常驻通知弹出之后） → 调用 exportStatMemberFee(params) → GET /admin/stat/exportStatMemberFee；res.errno !== 0 时 $message.warning(res.errmsg) 并直接 return，否则执行 window.location.href = res.data 让浏览器跳转到后端返回的文件地址。（`callId`: stat__dynamicMemberFee__c002__exportStatMemberFee） → 结果：接口 resolve 且 errno === 0 时浏览器以整页跳转方式下载后端生成的导出文件；无论 resolve 还是 reject，finally 都会关闭并移除那条常驻通知。但 .then 没有配 .catch，请求在请求层 reject 时该 rejection 未被页面捕获。 （`src/views/stat/dynamicMemberFee.vue#L220-L222`, `src/views/stat/dynamicMemberFee.vue#L223-L229`, `src/plugins/axios.js#L177-L196`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `stat__dynamicMemberFee__c001__getDynamicStatMemberFee` | 请选择会员类型 | `GET /admin/stat/statMemberFee` | `45b76c7662a48cea8688d1e603c2f1e49ceec35edb1e5377a9fa3ed35b0a6069` | if(!this.startYear \|\| !this.endYear) return; | `src/views/stat/dynamicMemberFee.vue#L165` |
| `stat__dynamicMemberFee__c002__exportStatMemberFee` | 导出 | `GET /admin/stat/exportStatMemberFee` | `a4e64add6874e378c0d3257d49c85470527f6ebd7b488583ffef6cd5c2512ad9` | - | `src/views/stat/dynamicMemberFee.vue#L220` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `stat__dynamicMemberFee__c001__getDynamicStatMemberFee` | `data.list` | `list` | 是 | - | `src/views/stat/dynamicMemberFee.vue#L167` |
| `stat__dynamicMemberFee__c001__getDynamicStatMemberFee` | `data.total` | `total` | 是 | - | `src/views/stat/dynamicMemberFee.vue#L168` |

## 六、共享组件与跨页跳转


## 七、副作用与异常边界

- **[file_export]** `window.location.href = res.data（/admin/stat/exportStatMemberFee 返回的文件地址）`：导出不落地 blob，而是把后端返回的文件 URL 直接赋给 window.location.href 由浏览器整页跳转下载；errno !== 0 时不跳转，只 $message.warning(res.errmsg)。（`src/views/stat/dynamicMemberFee.vue#L220-L222`）
- **[other]** `ElNotification 常驻提示（duration: 0，finally 中 $notify.close 手动移除）`：导出期间挂「文件正在导出中.....」的 success 通知且不自动关闭；finally 里 $notify.close(nowNotify.$root.id, cb) 并在 setTimeout 中执行 instance.dom.remove() 清理节点。（`src/views/stat/dynamicMemberFee.vue#L214-L219`, `src/views/stat/dynamicMemberFee.vue#L223-L229`）

- **边界/异常**：methods 中的 changeMemberType()（仅 await this.getList()）在模板里没有任何绑定——四个筛选控件的 @change 都直接绑 getList → 该方法为死代码：无入口、不可达，运行时不会被任何交互触发。（`src/views/stat/dynamicMemberFee.vue#L7`, `src/views/stat/dynamicMemberFee.vue#L17`, `src/views/stat/dynamicMemberFee.vue#L35`, `src/views/stat/dynamicMemberFee.vue#L46`, `src/views/stat/dynamicMemberFee.vue#L142-L144`）
- **边界/异常**：startYear 或 endYear 被清空（年份选择器被 clearable/手工清空） → getList 命中 if(!this.startYear || !this.endYear) return;，既不发请求也不置 loading，列表与 total 保持上一次结果。（`src/views/stat/dynamicMemberFee.vue#L158-L160`）
- **边界/异常**：接口返回 res.errno !== 0 → $message.error(res.errmsg) 提示，list / total 保持旧值；tableLoading 仍在末尾复位为 false，随后照常执行 getColumn() 重建年度列。（`src/views/stat/dynamicMemberFee.vue#L166-L173`）
- **边界/异常**：getList 的列表请求在请求层 reject（网络异常 / HTTP 错误 / 超时，非 errno 业务失败） → 没有 try/catch 兜底：$message.error 不执行（由全局 axios 响应拦截器统一提示「后台不能连接，请检查网络或联系协会易系统管理员」，401/556 另走统一登出），tableLoading 停在 true、v-loading 遮罩不消失，await 之后的 getColumn 不执行，getList 的 rejection 未被页面捕获（created 的 await 与各 @change 调用都没有 catch）。（`src/views/stat/dynamicMemberFee.vue#L158-L174`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：接口成功但 res.data.list / res.data.total 字段缺失（返回体不含这两个字段） → this.list = res?.data?.list || 0、this.total = res?.data?.total || 0 会把数字 0 赋给 list（而非空数组）；el-table 的 :data 收到非数组值（Vue 会报 data prop 类型不是 Array 的警告），表格 body 按空数据渲染、展示「暂无数据」空态而非崩溃，total 归零使分页器总数为 0。（`src/views/stat/dynamicMemberFee.vue#L167-L168`, `src/views/stat/dynamicMemberFee.vue#L56`）
- **边界/异常**：分会下拉选择「全部」或「总会」或某个分支机构 → buildQueryParams 用 this.branchId !== '' && this.branchId != null 判空：全部（''）不写 branchId，总会（0）传 0，具体分会传其 branchId，避免 0 被当成未选。但参数对象不含 branchId 时，全局 axios 的 handleCommonParams 会在本地已有分会身份（haveBranch=1 且 branchId>0）时兜底补上当前分会 branchId，此时「全部」并非严格的全量查询；总会（0）与具体分会已带 branchId，不会被覆盖。（`src/views/stat/dynamicMemberFee.vue#L130-L136`, `src/views/stat/dynamicMemberFee.vue#L154-L155`, `src/plugins/axios.js#L226-L243`）
- **边界/异常**：开始年选择器 beginDate 的 disabledDate 里判断 self.endYear[1] !== ''（endYear 是 'YYYY' 字符串） → self.endYear[1] 取的是字符串下标字符（如 '2026' 的 '0'），该守卫恒为真、是无效判断；真正生效的是紧随其后的 fixedTime.getFullYear() > self.endYear——数字与字符串比较会按隐式数值转换把 '2026' 当作 2026，因此开始年实际仍被限制为不晚于结束年。结束年选择器的 processDate 是另一条独立约束（年份小于 startYear 或大于当前年不可选）。（`src/views/stat/dynamicMemberFee.vue#L233-L256`, `src/views/stat/dynamicMemberFee.vue#L27-L48`）
- **边界/异常**：结束年小于开始年 → getColumn 中 while (start <= end) 不执行，tableColumn 为空数组，表格只剩序号、会员等级、入会时间、单位名称、待缴会费等固定列（单位会员另有代表人/联络人列）。（`src/views/stat/dynamicMemberFee.vue#L176-L197`, `src/views/stat/dynamicMemberFee.vue#L62-L73`）
- **边界/异常**：clickExport 的导出请求在请求层 reject（网络异常 / HTTP 错误 / 超时，非 errno 业务失败） → window.location.href 不执行（$message.warning 也不执行，由全局 axios 响应拦截器统一提示），finally 仍会关闭并移除常驻通知，但 .then 链没有 .catch，该 rejection 未被页面捕获。（`src/views/stat/dynamicMemberFee.vue#L220-L229`, `src/plugins/axios.js#L177-L196`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：每条记录的 payAmount_YYYY / payTime_YYYY 年度字段与 totalOweFee 均由后端 /admin/stat/statMemberFee 按 created 提交的 startYear..endYear 拼装返回，前端只按 prop 命名直出、不做补列或补值；后端未返回某年度字段时对应单元格为空。（`src/views/stat/dynamicMemberFee.vue#L181-L197`, `src/views/stat/dynamicMemberFee.vue#L69-L74`）
- **[other]**（`refId=None`）：「请选择分支机构(默认全部)」的候选项来自 Vuex state.branchList（getters 映射为 branchListMixin，由 user 模块的 BranchList action 调分会列表接口后 commit BRANCH_LIST 写入），本页切片内不含该写入逻辑，故分会有无数据取决于上游是否已加载分会列表。（`src/views/stat/dynamicMemberFee.vue#L130-L138`, `src/store/getters.js#L13`, `src/store/modules/user.js#L168-L193`）
