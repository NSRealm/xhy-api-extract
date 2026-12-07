# `/info/operateRecord` — 协会信息 > 操作日志

- **`pageId`**：`info__operateRecord` · **菜单域**：`info` · **路由类型**：`page` · **复杂度**：`SIMPLE_CRUD`
- **入口组件**：`src/views/info/operateRecord.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L4108-L4115`

## 一、页面概览

「操作日志」页（/info/operateRecord）位于「协会信息 -> 操作日志」，用只读表格展示协会后台操作记录（操作内容 / 操作者 / 操作时间）与总条数。左侧菜单显隐由后端下发的菜单路径动态重算，与路由准入相互独立：本路由在「协会信息」子路由中未声明 meta.hidden，但仍未列入 whiteList，登录后可 URL 直达。页面只有一个后端接口 /admin/chamber_admin/opLogs，配合类型下拉（全部/会员/新闻/相册/活动/导出/入会审核/对公审核/订单/供求审核/会费缴纳）与分页查询；「返回」先关闭当前页签再 $router.go(-1) 回退上一页。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「协会信息 -> 操作日志」进入 /info/operateRecord；父级「协会信息」在路由表中声明了 meta.hidden: true（src/router/index.js L4085-L4088），其最终显隐由 getAddRoute 用子级结果反算，因此实际是否出现该菜单项取决于后端下发的菜单路径。另一条真实入口是工作台首页（/dashboard/home）「账户信息」卡片中的「操作日志」项：卡片 v-if="!haveBranch || !branchIdMixin"（src/views/dashboard/dashboard.vue L66-L87），点击 @click="goRouter('/info/operateRecord')"，goRouter 在 L697-L699 执行 $router.push({path})，因此该入口仅在总会身份（未切到分会）下可见。也可由已登录管理员直接在地址栏访问。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/info/operateRecord`） · 静态隐藏：`False`
- 静态路由（src/router/index.js L4108-L4115）只声明 meta.title 为「操作日志」，未声明 meta.hidden、也未配置 meta.adminPerm，且不在 permission.js 的硬编码隐藏名单内
- 左侧菜单显隐由 permission.js 的 getAddRoute 按后端返回的角色路径重算（L42-L44）：child.meta.hidden = !checkPathExistence(role, route[i].path, path)，后端下发 /info/operateRecord 时置为 false（菜单显示）、未下发时置为 true（菜单不展示）
- 父级「协会信息」的 meta.hidden 在 getAddRoute 中由子级结果反算（L45 记录是否有可见子级、L49 回写），只要有任一子级可见父级即显示；该计算只影响左侧导航渲染，不参与路由注册与直达判定

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由未列入 src/permission.js 的 whiteList（L158），进入前先做登录态校验（L160-L168）：getShId()、getAdminId()、getAuthorization() 任一为空即 next({path: '/login', query}) 重定向登录页
- 登录后由 ChamberDetail 拉取协会详情并 router.addRoutes 全量注册动态路由，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截（L170-L178）；本路由未声明 adminPerm，因此没有管理员级别拦截，也没有按后端菜单路径做的直达拦截与物理路由裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部「操作日志：{{ count }}」展示总记录数 count，初始为 null，接口返回 errno === 0 后写入 data.total || 0
- 类型筛选 el-select 绑定 v-model="type"，默认值字符串 '0'（全部），带 clearable 可清空；@change="selectChange" 触发重新查询
- 「返回」按钮无可见性/禁用条件，任何进入本页的管理员均可见
- 表格共 5 个 el-table-column：1 个 reserve-selection 勾选列 + 4 个数据列（序号 index sortable、操作内容 opContent、操作者 opUser、操作时间 opTime sortable），行内无操作按钮；@select 与 @row-click 均绑 selectCheckBox，@select-all 绑定空字符串（表头全选的父组件处理器为空、不执行页面逻辑，全选切换仍由 el-table 内部完成）
- 分页 :page-sizes="pageSizeArrayMixin"（由全局 mixin commonMixins 提供的 [10, 20, 50, 100]），size 默认 20，total 绑定 count

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：1 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 1 条 xhy-api 后端接口契约（/admin/chamber_admin/opLogs，GET query 传参），需经 Spring Security AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装自动注入 shId / branchId 公共参数并附带 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 中把 this.page 重置为 1（size 保持 data 默认的 20），created 内不发起任何网络请求。；结果：为随后的 mounted 首屏查询准备页码；本页 data 中 tableData 为空数组、count 为 null，首屏渲染空表格与「操作日志：」空文案。 （证据：`src/views/info/operateRecord.vue#L48-L60`, `src/views/info/operateRecord.vue#L64-L66`）
2. **[mounted]** 条件：无条件 → mounted 调用 requestList()：组装 {shId: this.$store.state.shId, page: this.page, size: this.size}；因 this.type 默认字符串 '0'，if (this.type * 1) 为假，首屏请求不携带 type 参数；随后 operationRecord(params) 发起 GET /admin/chamber_admin/opLogs（then 链，不 await）。（覆盖 `callId`: info__operateRecord__c001__operationRecord）；结果：仅在 res.errno === 0 时取 res.data || {}，写入 this.tableData = res.list || []、this.count = res.total || 0，并逐行补 index = (this.page - 1) * this.size + i + 1；errno 非 0 时既不提示也不改动任何数据。 （证据：`src/views/info/operateRecord.vue#L68-L70`, `src/views/info/operateRecord.vue#L78-L97`, `src/api/member.js#L736-L738`）

## 四、用户核心交互流

### 按日志类型筛选操作记录（`flow_filter_by_type`）
- **触发入口**：`日志类型下拉（全部/会员/新闻/相册/活动/导出/入会审核/对公审核/订单/供求审核/会费缴纳）` / `@change="selectChange"`（`src/views/info/operateRecord.vue#L8-L20`）
- **前置条件**：下拉已选中某一类型（「全部」的 value 为字符串 '0'）；点击 clearable 的清除按钮后 type 变为空字符串，同样会触发 selectChange
  1. 条件：无条件 → selectChange(val) 不把 val 直接拼进请求，而是先把 this.page 置 1，再调用 requestList()；requestList 内仅当 this.type * 1 为真才把 type 写入 params（选中「全部」'0' 时因 *1 为 0 而不携带 type 参数），随后再次 GET /admin/chamber_admin/opLogs。（`callId`: info__operateRecord__c001__operationRecord） → 结果：按所选类型（或全部类型）重新请求第 1 页并覆盖 tableData / count，「操作日志：」总条数随之更新。 （`src/views/info/operateRecord.vue#L73-L84`, `src/views/info/operateRecord.vue#L86-L97`）

### 翻页与调整每页条数（`flow_pagination`）
- **触发入口**：`底部分页组件（layout: total, sizes, prev, pager, next）` / `@current-change="handleCurrentChange" @size-change="handleSizeChange"`（`src/views/info/operateRecord.vue#L35-L38`）
- **前置条件**：count 已由首屏接口返回，分页 total 才非空；否则分页组件只有一页；「全部」筛选状态下 type 仍为 '0'，翻页请求同样不带 type 参数
  1. 条件：无条件 → handleCurrentChange(val) 写入 this.page 后调用 requestList()；handleSizeChange(size) 先写 this.size、把 this.page 重置为 1 再调用 requestList()；两者复用同一 requestList，组装 {shId, page, size} 并仅在 this.type * 1 为真时附加 type。（`callId`: info__operateRecord__c001__operationRecord） → 结果：当前页或每页条数变更后重新拉取日志，行序号按新的 (page - 1) * size + i + 1 重算。 （`src/views/info/operateRecord.vue#L99-L108`, `src/views/info/operateRecord.vue#L92-L94`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/info/operateRecord.vue#L21`）
  1. 条件：无条件 → returnBack() 先调用全局方法 this.$closeTagView() 关闭当前页签（内部 commit SET_NEED_REFRESH 与 dispatch delVisitedViews），再执行 this.$router.go(-1) 回退到上一页。 → 结果：当前页签从多页签栏移除并回退到上一个访问过的页面；浏览器历史中没有可回退记录时停留在当前页，页签已被关闭。 （`src/views/info/operateRecord.vue#L126-L129`, `src/common/index.js#L250-L260`, `src/main.js#L55`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `info__operateRecord__c001__operationRecord` | requestList | `GET /admin/chamber_admin/opLogs` | `cbf61c8dd9bb426ab98779708ccdea44622aee91621c539ea514e416f3442680` | - | `src/views/info/operateRecord.vue#L86` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `info__operateRecord__c001__operationRecord` | `data.list` | `list` | 是 | - | `src/views/info/operateRecord.vue#L89` |
| `info__operateRecord__c001__operationRecord` | `data.total` | `total` | 是 | - | `src/views/info/operateRecord.vue#L90` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/info/operateRecord.vue#L128`）

## 七、副作用与异常边界

- **[vuex_write]** `Vuex:tagsView（SET_NEED_REFRESH + delVisitedViews）`：「返回」调用 $closeTagView()，commit SET_NEED_REFRESH 为 true 并按当前 $route 匹配 visitedViews 后 dispatch delVisitedViews 移除该页签。（`src/common/index.js#L250-L260`, `src/views/info/operateRecord.vue#L127`）
- **[route_navigation]** `router.go(-1)`：关闭当前页签后回退浏览器历史上一页，未指定具体目标路由，去向由访问来源决定。（`src/views/info/operateRecord.vue#L128`）

- **边界/异常**：requestList 取到 res.errno !== 0 → 整体不做任何处理：既不 $message 提示错误，也不修改 tableData / count，页面静默保留旧数据（与其他页面 errno 非 0 时 warning 的做法不同）。（`src/views/info/operateRecord.vue#L86-L96`）
- **边界/异常**：类型筛选为「全部」（type 为字符串 '0'）或被 clearable 清空 → if (this.type * 1) 为假，请求参数不含 type 字段，等价于查询全部类型日志。（`src/views/info/operateRecord.vue#L58`, `src/views/info/operateRecord.vue#L84`）
- **边界/异常**：点击表头全选复选框 → @select-all 绑定的是空字符串（空处理器，父组件不执行任何页面逻辑）；但表头全选本身仍由 el-table 内部切换选中，当前页所有行会被选中且不会被清空，此时 selectedRow 仍是上一次 selectCheckBox 写入的行。行选择逻辑只在 @select 与 @row-click 的 selectCheckBox 中（先 clearSelection 再 toggleRowSelection，实现单选效果并记录 selectedRow），再点任意行才会清掉全选产生的多选态。（`src/views/info/operateRecord.vue#L25-L28`, `src/views/info/operateRecord.vue#L114-L119`）
- **边界/异常**：方法 cancelSelectAll → 已定义（清空选中并置 selectedRow 为 null）但模板没有任何事件绑定到它，无入口、不可达，属死代码；表头全选产生的多选状态不能由它清除，页面只能靠再点某行触发 selectCheckBox 的 clearSelection 恢复单选。（`src/views/info/operateRecord.vue#L121-L124`）
- **边界/异常**：表格列「序号」使用 prop="index" 且 sortable → 序号值由脚本在每次成功响应后逐行写入（index = (page - 1) * size + i + 1），排序只作用于当前页已渲染数据、不会重新请求；因此正常渲染时该列不会为空（仅列表为空时没有行可显示）。（`src/views/info/operateRecord.vue#L29`, `src/views/info/operateRecord.vue#L92-L94`）
- **边界/异常**：operationRecord 请求发生网络/HTTP 异常（Promise 被 reject） → requestList 只写了 operationRecord(params).then(...)，没有 catch：axios 响应拦截器会先弹出「后台不能连接，请检查网络或联系协会易系统管理员」并以 reject 结束（src/plugins/axios.js L177-L196），随后 .then 不执行，tableData / count 保持原值，该 rejection 未被页面捕获（Unhandled Promise Rejection）。（`src/views/info/operateRecord.vue#L86-L96`, `src/plugins/axios.js#L177-L196`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：请求的 shId 直接取 this.$store.state.shId（不同于其它页面的 $getShId() 读 localStorage）；Vuex 中的 shId 与当前登录协会是否一致取决于登录/切换协会流程的写入时机，本页切片内未见兜底校验，也未在无 shId 时提前终止请求。（`src/views/info/operateRecord.vue#L80`, `src/views/info/operateRecord.vue#L78-L86`）
- **[runtime_dependent]**（`refId=None`）：行选中态依赖 :row-key="getRowKeys"（返回 row.id）与 el-table-column reserve-selection；后端若未返回 id 字段，selectCheckBox 的 clearSelection/toggleRowSelection 与保留选中行为完全落到 Element UI 组件内部，本页切片未展开其运行时表现。（`src/views/info/operateRecord.vue#L25-L28`, `src/views/info/operateRecord.vue#L110-L119`）
- **[other]**（`refId=None`）：模板使用 :page-sizes="pageSizeArrayMixin"，但本页 script 未声明该字段，也未显式注册 mixin；它来自 src/main.js 中全局注册的 commonMixins（data 内 pageSizeArrayMixin: [10, 20, 50, 100]），故本页实际分页尺寸选项由全局 mixin 提供。（`src/views/info/operateRecord.vue#L35`, `src/main.js#L63`, `src/common/mixins/commonMixins.js#L7-L11`）
