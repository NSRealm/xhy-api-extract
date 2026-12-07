# `/info/visitLog` — 协会信息 > 访问日志

- **`pageId`**：`info__visitLog` · **菜单域**：`info` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/info/visitLog.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L4099-L4107`

## 一、页面概览

「访问日志」页（/info/visitLog）位于「协会信息 -> 访问日志」，是协会后台登录/访问日志的分页列表页。路由静态声明 meta.hidden: true，但导航显隐由 permission.js 的 getAddRoute 按后端下发的菜单路径动态重算（后端返回该路径则显示、未返回则隐藏）；直达只要求登录态，本路由无 meta.adminPerm、不在 whiteList、也没有 proRouter 物理裁剪，后端菜单数据不参与 URL 直达拦截。首屏在 mounted 中调用 GET /admin/user/loginLogs（src/api/member.js#getVisitLog）拉取日志，支持「全部/手机授权/手机未授权」与「嘉宾/会员」两个下拉筛选、分页换页与换每页条数，以及「返回」按钮关闭当前标签并 router.go(-1) 回退上一页。两个接口均归属 xhy-api 且由 Spring Security AuthenticationFilter + TokenAuthenticationManager 校验 Bearer Token；脚本另保留未绑定模板入口的 remoteMethod（GET /admin/user/getUserListByKeyword）等历史遗留死代码，现有 UI 不可达。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「协会信息 -> 访问日志」进入 /info/visitLog（该一级/二级菜单是否出现在左侧导航取决于后端下发的菜单路径），也可由已登录管理员在地址栏直接输入 /info/visitLog 访问。本路由不是 iframe 入口、不在白名单，且不读取任何路由 query/params，进入页面无需上游列表页传参。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/info/visitLog`） · 静态隐藏：`True`
- 静态路由表在 src/router/index.js#L4099-L4107 为本路由声明了 meta.hidden: true（staticHidden），但本路由没有配置 meta.adminPerm：permission.js 的 getAddRoute 对未配置 meta.adminPerm 的子路由直接用后端菜单数据重算 child.meta.hidden（静态 hidden: true 会被覆盖、不参与最终结果），因此隐藏状态在运行时会被重算。
- permission.js 的 getAddRoute 对未配置 meta.adminPerm 的子路由执行 child.meta.hidden = !checkPathExistence(role, route[i].path, path)：按后端返回的菜单数据 role 中是否存在「协会信息」父级下的 /info/visitLog 子项重算隐藏状态——后端下发该路径时左侧「协会信息 -> 访问日志」显示，未下发时隐藏。
- 父级分组（协会信息）的 meta.hidden 由子项聚合：只要存在任一 child.meta.hidden 为 false，则该分组不隐藏（if (!child.meta.hidden) hidden = false），因此本页显隐还会间接影响「协会信息」一级菜单是否展示。
- 以上计算只决定左侧导航菜单是否渲染，不影响本路由是否注册、也不影响地址栏直达。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 的 whiteList 名单内（whiteList 仅含 /printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList），进入前须通过登录态校验：getShId()、getAdminId()、getAuthorization() 任一为空即 next({path: '/login'}) 重定向到登录页。
- 登录后先经 loadChamberRoutes 拉取 ChamberDetail，再 router.addRoutes 全量注册动态路由；beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截。本路由未声明 adminPerm，故已登录管理员可在地址栏直接输入 /info/visitLog 访问，后端菜单路径数据只决定左侧菜单显隐、不决定直达是否被拦截。
- physicalRoutePruningGates 为空：本页没有按产品线、分会或功能开关对路由做物理裁剪的逻辑。

### 2.3 页内控件门控（`uiElementGuards`）
- 模板中不存在任何 v-if / v-show / :disabled 表达式：两个筛选下拉与「返回」按钮对所有进入本页的管理员始终渲染且可点击，本页没有产品级/分会级/功能开关级 UI 门禁。
- 分页器每页条数取值来自 pageSizeArrayMixin = [10, 20, 50, 100]（由全局 Vue.mixin(commonMixins) 注入，src/common/mixins/commonMixins.js#L9 与 src/main.js#L63），初值 size=10、pager=1。
- 「授权手机号」列在 mobile 为空时展示「暂未授权」，「登录身份」列在 jobName 为空时渲染空字符串（模板内展示回退，不是权限门禁）。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：2 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联 2 条 xhy-api 后端接口契约：GET /admin/user/loginLogs（src/api/member.js#getVisitLog）与 GET /admin/user/getUserListByKeyword（src/api/activity.js#people_member），鉴权级别均为 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；此外全局 Axios 封装自动注入 shId / branchId 公共参数并计算 sign=md5(参数串+timeStamp+secret) 与 signTimeStamp 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 执行 created 钩子：let val = 1 后把 this.pager 置为 1（重置分页游标），不发起任何网络请求，也不读取 $route.query / $route.params。；结果：分页当前页固定从第 1 页开始，页面尚无数据（tableData = []、count = null），等待 mounted 发起首屏查询。 （证据：`src/views/info/visitLog.vue#L102-L105`, `src/views/info/visitLog.vue#L85-L86`）
2. **[mounted]** 条件：无条件 → 执行 mounted 钩子：先把 this.val 置为 1，随后同步调用 requestList(1)。requestList 以 shId = this.$store.state.shId、page = val、size = this.size（默认 10）组装查询参数；当 this.selectValue 为真值时追加 params.type = this.selectValue * 1；当 this.authMobile 为真值时追加 params.authMobile = this.authMobile。最后调用 src/api/member.js#getVisitLog 发起 GET /admin/user/loginLogs。（覆盖 `callId`: info__visitLog__c001__getVisitLog）；结果：res.errno === 0 时取 res = res.data || {}，把 res.list 赋给 tableData、res.total 赋给 count，并回填每行序号 index = (val - 1) * this.size + i + 1；同时渲染「访问日志：{{ count }}」表头、姓名/登录身份/单位名称/授权手机号/最近登录时间等列。res.errno !== 0 时不更新任何列表状态。 （证据：`src/views/info/visitLog.vue#L107-L111`, `src/views/info/visitLog.vue#L120-L143`, `src/views/info/visitLog.vue#L4-L5`）

## 四、用户核心交互流

### 按手机授权状态筛选访问日志（`flow_filter_auth_mobile`）
- **触发入口**：`「全部 / 手机授权 / 手机未授权」下拉框（v-model="authMobile"）` / `@change="selectChange"`（`src/views/info/visitLog.vue#L8-L13`）
- **前置条件**：下拉框渲染了 clearable：选中「全部」（value 为空字符串）或点击清空图标后 this.authMobile 为空字符串，requestList 中 if (this.authMobile) 不成立，请求不带 authMobile 参数。；「手机未授权」选项的 value 是字符串 "0"，在 if (this.authMobile) 中仍为真值，因此会以 authMobile=0 正常下发，不会被误判为「未选择」。
  1. 条件：下拉值变化时无条件执行（两个筛选下拉共用同一个 selectChange 处理器） → selectChange(val) 先把 this.pager 与 this.val 复位为 1，再调用 requestList(1)：以 shId = this.$store.state.shId、page = 1、size = this.size 组装参数，若 this.authMobile 为真值则追加 authMobile、若 this.selectValue 为真值则追加 type = this.selectValue * 1，随后调用 src/api/member.js#getVisitLog（GET /admin/user/loginLogs）。（`callId`: info__visitLog__c001__getVisitLog） → 结果：从第 1 页重新加载符合该手机授权状态条件的日志列表，表头「访问日志：」随 res.total 更新。 （`src/views/info/visitLog.vue#L114-L118`, `src/views/info/visitLog.vue#L126-L131`）

### 按嘉宾/会员身份筛选访问日志（`flow_filter_job_level`）
- **触发入口**：`「嘉宾 / 会员」身份下拉框（v-model="selectValue"）` / `@change="selectChange"`（`src/views/info/visitLog.vue#L15-L19`）
- **前置条件**：「嘉宾」value="0"、「会员」value="1"，两者作为非空字符串均为真值，分别以 type=0（嘉宾）、type=1（会员）下发。；下拉框 clearable：清空后 this.selectValue 为空字符串，requestList 不带 type 参数，即不按身份过滤。
  1. 条件：下拉值变化时无条件执行 → selectChange(val) 复位 this.pager / this.val 为 1 后调用 requestList(1)，requestList 内依据 if (this.selectValue) 追加 params.type = this.selectValue * 1，并调用 src/api/member.js#getVisitLog（GET /admin/user/loginLogs）。（`callId`: info__visitLog__c001__getVisitLog） → 结果：列表只保留所选身份的访问日志（嘉宾 type=0 / 会员 type=1），并回到第 1 页。 （`src/views/info/visitLog.vue#L114-L118`, `src/views/info/visitLog.vue#L126-L128`）

### 翻页与修改每页条数（`flow_pagination`）
- **触发入口**：`底部分页器（页码 / 上一页 / 下一页 / 每页条数）` / `@current-change="handleCurrentChange" 与 @size-change="handleSizeChange"`（`src/views/info/visitLog.vue#L57-L60`）
- **前置条件**：分页器 :page-sizes="pageSizeArrayMixin" 提供 10 / 20 / 50 / 100 四档；:current-page.sync="pager" 与 :page-size.sync="size" 双向同步分页器状态。；首屏后 size 为 10、pager 为 1、total 取 count。
  1. 条件：点击页码或上一页/下一页触发 current-change 时 → handleCurrentChange(val) 把 this.val 置为 val，并调用 requestList(val) 以 page = val 重新请求 src/api/member.js#getVisitLog（GET /admin/user/loginLogs）。（`callId`: info__visitLog__c001__getVisitLog） → 结果：加载目标页日志，并按 index = (val - 1) * this.size + i + 1 重算每行「序号」。 （`src/views/info/visitLog.vue#L213-L216`, `src/views/info/visitLog.vue#L138-L141`）
  2. 条件：修改每页条数触发 size-change 时 → handleSizeChange(size) 先把 this.size 置为新条数、this.pager 与 this.val 复位为 1，再调用 requestList(1)；:page-size.sync 保证 data.size 与分页器显示一致。（`callId`: info__visitLog__c001__getVisitLog） → 结果：以新的 size 从第 1 页重新加载列表，表头总数随 res.total 刷新。 （`src/views/info/visitLog.vue#L206-L211`）

### 表格内单选一行（行点击或行首勾选框）（`flow_row_single_select`）
- **触发入口**：`日志表格的行（行首 selection 勾选框 / 整行点击）` / `@select="selectCheckBox" 与 @row-click="selectCheckBox"`（`src/views/info/visitLog.vue#L24-L26`）
- **前置条件**：表格 :row-key="getRowKeys" 返回 row.id，选择列声明 reserve-selection，表格开启 highlight-current-row / stripe。
  1. 条件：点击行或行首勾选框时无条件执行 → selectCheckBox(row) 先调用 this.$refs.Table.clearSelection() 清空全部勾选，再调用 this.$refs.Table.toggleRowSelection(row) 只勾选当前行，最后把 this.selectedRow 置为该行参数。 → 结果：行点击路径下 clearSelection + toggleRowSelection(row) 使表格每次只勾选当前行（单选效果，任意时刻最多一行被选中）；勾选框路径的 @select 首参是已选行数组而非行对象，selectedRow 被写成该数组，与行点击路径不一致（见 edgeCasesAndErrors）。 （`src/views/info/visitLog.vue#L218-L227`）

### 关闭标签并返回上一页（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/info/visitLog.vue#L20`）
- **前置条件**：无前置条件：按钮始终渲染，模板未设置 v-if / :disabled。
  1. 条件：点击「返回」按钮时 → returnBack() 先调用全局注入的 this.$closeTagView() 关闭当前顶部标签，再执行 this.$router.go(-1) 回退到上一页。 → 结果：退出 /info/visitLog 并返回进入本页前的上游页面（通常为「协会信息」菜单下的其他页面），同时把本页标签从顶部标签栏移除。 （`src/views/info/visitLog.vue#L234-L237`, `src/main.js#L55`）

### 遗留逻辑：会员关键字远程搜索（模板未绑定，当前 UI 不可达）（`flow_legacy_remote_method`）
- **触发入口**：`脚本遗留方法 remoteMethod（模板 L1-L62 未挂载 el-autocomplete，无任何触发入口）` / `methods.remoteMethod(query)`（`src/views/info/visitLog.vue#L146-L179`）
- **前置条件**：本页模板中不存在 el-autocomplete 或 remote-method 绑定，也没有其他元素引用 remoteMethod，只能在外部直接调用组件实例方法时才会执行。；调用方须传入非空 query：方法体先在参数对象里执行 query.toString()，之后才进入 if (query) 判断。
  1. 条件：仅在 query 为真值、进入 if (query) 分支时（query.toString() 已在参数构造阶段先执行） → 先用 shId = this.$getShId()、jobLevel = 'y'、keyword = query.toString() 组装 params（此处尚未发请求）；进入 if (query) 分支后先遍历 this.member 把各字段清空并回填 this.member.username = query，再调用 src/api/activity.js#people_member（GET /admin/user/getUserListByKeyword）；res.errno === 0 时取 res = res.data || []，过滤 item => item.memberId !== '0' && item.memberId 得到 this.memberList，并映射为 this.options 下拉项（value 由 username&showJobName(jobName)&mobile&companyName&id&companyJob&jobId 拼接，label 为 `${username}:${mobile}`），随后 console.log 输出 options 数量；res.errno !== 0 时 options / memberList 不更新。（`callId`: info__visitLog__c002__people_member） → 结果：填充 this.options / this.memberList 供自动补全下拉消费；由于模板中不存在该自动补全控件，实际运行期不会由 UI 触发该请求，属于保留的遗留逻辑。 （`src/views/info/visitLog.vue#L146-L179`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `info__visitLog__c001__getVisitLog` | requestList | `GET /admin/user/loginLogs` | `4d8fb7941f07a371df215b7ed7d75e0b0ac7ec12eeca021d64ac5683d0b46aec` | - | `src/views/info/visitLog.vue#L132` |
| `info__visitLog__c002__people_member` | remoteMethod | `GET /admin/user/getUserListByKeyword` | `21500c76e2bfcdabac53952a94a3b71708974087b2aac3c05061a9a128eb85fe` | if (query) | `src/views/info/visitLog.vue#L159` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `info__visitLog__c001__getVisitLog` | `data.list` | `list` | 是 | - | `src/views/info/visitLog.vue#L135` |
| `info__visitLog__c001__getVisitLog` | `data.total` | `total` | 是 | - | `src/views/info/visitLog.vue#L136` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/info/visitLog.vue#L236`）

## 七、副作用与异常边界

- **[route_navigation]** `router.go(-1)`：点击「返回」时 returnBack 调用 this.$router.go(-1) 回退到进入本页前的页面；脚本中另有 selectChange/handleCurrentChange/handleSizeChange 等触发的列表重查，但不产生跨页跳转。（`src/views/info/visitLog.vue#L234-L237`）
- **[other]** `$closeTagView（顶部标签栏）`：returnBack 在 go(-1) 之前调用 Vue.prototype.$closeTagView（src/main.js#L55 注入）关闭当前页在顶部多页签中的标签。（`src/views/info/visitLog.vue#L234-L236`, `src/main.js#L55`）
- **[other]** `el-table 单选状态（selectedRow）`：selectCheckBox 在每次行点击/勾选时先 clearSelection 再 toggleRowSelection，并写入 this.selectedRow，将多选表格改造成单选语义（无接口副作用，仅本地状态变更）。（`src/views/info/visitLog.vue#L222-L227`）

- **边界/异常**：GET /admin/user/loginLogs 返回 errno !== 0 → requestList 的 then 回调只在 res.errno === 0 时更新状态，其余情况页面逻辑本身既不提示也不回滚，tableData 与 count 保持上一次的值（仅当 errno 为 401/556 时由全局 axios 响应拦截器触发登录过期处理并跳转登录页、errno 为 496 时弹出网站升级提示框，均非页面提示）；首次进入时分别为 [] 与 null，表头「访问日志：」显示为空。（`src/views/info/visitLog.vue#L132-L143`）
- **边界/异常**：GET /admin/user/loginLogs 的请求 Promise 被 reject（网络异常、超时或 HTTP 状态错误） → getVisitLog 走的是 http.get 封装：底层 axios 响应拦截器的错误分支对 401/556 先触发 handleSessionExpiration（清会话、提示「登录过期，请重新登录！」并跳转登录页），其他网络错误弹出「后台不能连接，请检查网络或联系协会易系统管理员」后 reject，封装再把 rejection 透传给调用方；而 requestList 只有 getVisitLog(params).then(...)、没有 .catch，因此该 rejection 无人处理（未捕获 rejection），tableData 与 count 保持原值，页面本身也没有 loading 状态需要复位。（`src/views/info/visitLog.vue#L132-L143`, `src/plugins/axios.js#L177-L196`, `src/plugins/axios.js#L325-L351`）
- **边界/异常**：接口返回 data 为 null / 缺失 → 执行 res = res.data || {}，tableData 被置为空数组、count 被置为 0，表格渲染为空数据状态。（`src/views/info/visitLog.vue#L134-L137`）
- **边界/异常**：「手机未授权」选项 value 为字符串 "0"，而「全部」值为空字符串 → if (this.authMobile) 对字符串 "0" 仍判真，故「手机未授权」会以 authMobile=0 下发；而「全部」为空字符串被判假，请求不带 authMobile 参数，两者语义并不相同。（`src/views/info/visitLog.vue#L8-L13`, `src/views/info/visitLog.vue#L129-L131`）
- **边界/异常**：点击行首勾选框触发 @select 事件 → Element UI 的 select 事件回调签名为 (selection, row)，而模板把 @select 与 @row-click 都绑定到只声明一个形参的 selectCheckBox(row)：勾选框路径下传入的实参是已选中行数组，clearSelection/toggleRowSelection/selectedRow 收到的是数组；行点击路径传入的才是行对象，两条路径行为不一致。（`src/views/info/visitLog.vue#L24-L26`, `src/views/info/visitLog.vue#L222-L227`）
- **边界/异常**：脚本保留 remoteMethod、handleChange、cancelSelectAll 三个方法（分别调用 GET /admin/user/getUserListByKeyword、按 & 拆分回填 this.member、清空表格勾选） → 三者在模板 L1-L62 中均未绑定任何事件或 ref 入口：remoteMethod 对应的 el-autocomplete / remote-method 控件不存在，handleChange 无人调用，cancelSelectAll 也无按钮触发，因此属于未绑定、无入口的死代码；线上不会经由 UI 触发 /admin/user/getUserListByKeyword，也无法通过界面清空 selectedRow。（`src/views/info/visitLog.vue#L146-L232`, `src/views/info/visitLog.vue#L1-L62`）
- **边界/异常**：调用 remoteMethod 时 query 为 undefined / null（历史调用方式） → 参数对象构造阶段先执行 query.toString()，会抛出 TypeError；其后 L153 的 if (query) 守卫无法兜底，else 分支的 this.options = [] 永远不会在空参场景执行。（`src/views/info/visitLog.vue#L146-L178`）

## 八、待核实项与不确定性

- **[other]**（`refId=None`）：筛选与分页参数的后端语义（type=0/1 与 authMobile=0/1 的具体过滤口径、loginLogs 返回字段是否含 total 之外的分页信息）由 /admin/user/loginLogs 服务端实现决定，前端仅按 shId、page、size、type、authMobile 透传；本页 pageSizeArrayMixin、$getShId、$closeTagView 均来自全局注入（src/main.js#L53-L63 与 src/common/mixins/commonMixins.js#L9），非本页私有实现，故其内部行为未在本页切片内展开。（`src/views/info/visitLog.vue#L120-L131`, `src/main.js#L53-L63`, `src/common/mixins/commonMixins.js#L9`）
- **[other]**（`refId=None`）：remoteMethod / handleChange / cancelSelectAll 的配套 UI（el-autocomplete 及其 remote-method、选中事件）在本模板中缺失，无法从代码判断是被删除的残留还是从其他列表页复制后未清理，因此其触发时机只能按脚本静态推断，不能确认为线上可交互能力。（`src/views/info/visitLog.vue#L146-L192`, `src/views/info/visitLog.vue#L229-L232`）
