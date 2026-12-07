# `/column/skillExamExaminerList` — 平台版块 > 职业技能认定考评员

- **`pageId`**：`column__skillExamExaminerList` · **菜单域**：`column` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/column/skillExam/skillExamExaminerList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2892-L2900`

## 一、页面概览

「职业技能认定考评员」页（/column/skillExamExaminerList）是单个认定批次的考评员名单维护页：页头展示「批次名称 - 考评员」并提供「返回」，正文以内嵌子组件 skill-exam-examiner 承载名单表格、添加考评员弹窗与导入考评员弹窗。左侧菜单项是否出现由后端 res.path 经 permission.js 动态重算 meta.hidden 决定，但已登录用户仍可凭 URL 直达（本路由无 meta.adminPerm、无物理裁剪），两层互不影响。页面通过 /admin/skillExam/examiner/list 分页查询名单；写操作包括 /admin/skillExam/examiner/add 添加、/admin/skillExam/examiner/delete 移除、/admin/skillExam/examiner/import 批量导入，并可经 /admin/skillExam/examiner/importTemplate 下载导入模板。页头「返回」跳回 /column/skillExamList 批次列表，添加弹窗内委托共享组件 user-search-table 检索本协会用户。

## 二、四层权限与入口约束

- **访问入口**：由「平台版块 -> 职业技能认定」批次列表（/column/skillExamList）操作列「考评员」按钮经 goExaminer 跳转进入，query 携带批次 id 与 title；也可由已登录管理员直接输入 /column/skillExamExaminerList?id=...&title=... 访问。左侧菜单「平台版块 -> 职业技能认定考评员」仅在运行时重算后未判为隐藏时出现。
- **URL 参数**：id=批次ID（页面 created 中读取 this.$route.query.id 写入 examId，为空则不渲染子组件、不发起任何考评员接口调用）；title=批次名称（this.$route.query.title || '考评员'，仅用于页头「{{ title }} - 考评员」展示）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/column/skillExamExaminerList`） · 静态隐藏：`True`
- 路由静态声明了 meta.hidden: true（src/router/index.js#L2892-L2900）且未配置 meta.adminPerm；permission.js 第 42–44 行在 getAddRoute 中对每个子路由按后端返回的菜单路径重算 child.meta.hidden：无 adminPerm 时取 !checkPathExistence(role, route[i].path, path)，因此这一静态隐藏标记会被重算结果覆盖——后端 res.path 下发该菜单路径时 hidden=false、左侧菜单显示，未下发时 hidden=true 隐藏
- 该显隐只作用于左侧导航渲染，不参与路由注册与 URL 直达判定；本路由不在 permission.js 第 105–111 行的硬编码隐藏名单（该名单只覆盖 activitySet 下的 activityEditLive 等子路由）内，也无其他硬编码隐藏覆盖

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 需要登录：不在 permission.js 第 135 行 whiteList（/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）内；缺少 shId / adminId / Authorization 任一时 beforeEach 直接 next({ path: '/login', query })，不会渲染本页
- 登录后动态路由经 router.addRoutes 全量注册（permission.js#L116-L117），beforeEach 只在 to.matched 命中 meta.adminPerm 时按当前管理员级别拦截并重定向 /dashboard/home；本路由没有 meta.adminPerm、physicalRoutePruningGates 为空，后端菜单路径只影响左侧菜单显隐，不存在按后端菜单路径过滤 URL 直达的逻辑

### 2.3 页内控件门控（`uiElementGuards`）
- 页头「返回」按钮无条件渲染：@click="returnBack"（src/views/column/skillExam/skillExamExaminerList.vue#L5）
- 子组件 skill-exam-examiner 仅在 examId 非空时渲染：v-if="examId"（src/views/column/skillExam/skillExamExaminerList.vue#L9）；即进入路由时未带 query.id 时页面只剩标题与「返回」
- 子组件「导入」「添加考评员」按钮无 v-if / v-perm 限制，但 openImport / openAdd 内均以 if (!this.examId) return this.$message.warning('请先保存批次信息') 兜底（被 v-if 挡住时实际不可触达）
- 导入弹窗文件选择 el-upload 配置 :limit="1"、accept=".xls,.xlsx"、:auto-upload="false"；onImportFileChange 中 file.size > 5 * 1024 * 1024 时提示「文件大小不能超过5M！」并 clearFiles 置空，「确定」按钮带 v-prevent-re-click 与 :loading="importLoading" 防重复提交
- 考评员表格 xhy-table 使用 :data="list"、v-loading="loading"、empty-text="暂无考评员"，列为序号/姓名(username)/手机号(mobile)/操作；分页 :page-sizes="[10, 20, 50]"、@current-change="getList"、@size-change="search"

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 5 条 xhy-api 后端接口契约（对应 6 个前端调用点），均需经 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份；5 个 GET/JSON 调用点由全局 Axios 封装计算 MD5 sign / signTimeStamp 请求头（shId 均由页面显式传入，缺失时 handleCommonParams 兜底注入），导入接口走 http.upload 的 multipart/form-data 上传，只带 Bearer Token、不附加 sign / signTimeStamp 签名头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 页面 created 读取路由 query：this.examId = this.$route.query.id || ''、this.title = this.$route.query.title || '考评员'，只做本地赋值，不发任何请求。；结果：examId 为空时模板 v-if="examId" 不成立，子组件 skill-exam-examiner 不挂载，考评员相关接口一次都不发；examId 非空时进入下一步。 （证据：`src/views/column/skillExam/skillExamExaminerList.vue#L28-L31`, `src/views/column/skillExam/skillExamExaminerList.vue#L9`）
2. **[created]** 条件：仅在子组件 skill-exam-examiner 已因 examId 非空而挂载时（getList 内 if (!this.examId) return 是防御性死守卫：v-if="examId" 已保证挂载时 prop 非空，实际不会触发） → 子组件 created 调用 getList()：以 shId: this.$getShId()、examId: this.examId、page: 1、size: 10 请求 GET /admin/skillExam/examiner/list；await 返回后若 res.errno !== 0 则 this.$message.warning(res.errmsg) 并 return，否则写 this.list = data.list || []、this.total = data.total || 0，并由 data.list 映射出 examinerUserIds（.map(item => item.userId).filter(id => id != null)）。（覆盖 `callId`: column__skillExamExaminerList__c001__skillExamExaminerList）；结果：渲染考评员名单表格与分页；空名单显示 empty-text「暂无考评员」，examid 对应批次的分页总数由 data.total 驱动。 （证据：`src/views/column/skillExam/skillExamExaminer.vue#L114-L116`, `src/views/column/skillExam/skillExamExaminer.vue#L124-L142`, `src/views/column/skillExam/skillExamExaminer.vue#L11-L22`）

## 四、用户核心交互流

### 搜索本协会用户并添加为批次考评员（`flow_add_examiner`）
- **触发入口**：`添加考评员` / `@click="openAdd"（弹窗内 user-search-table 的「添加」按钮触发 @addUser="onAddUser"）`（`src/views/column/skillExam/skillExamExaminer.vue#L7`, `src/views/column/skillExam/skillExamExaminer.vue#L30`）
- **前置条件**：skill-exam-examiner 已渲染（examId 非空）；否则 openAdd 内 if (!this.examId) return this.$message.warning('请先保存批次信息')；弹窗内需先在搜索框输入姓名/手机号/单位名称并点「搜索」（或回车）触发 user-search-table 的 findMemberUsers，再用结果行「添加」按钮抛 addUser 事件；已在名单中的用户在结果行显示「已添加」标签而非「添加」按钮（按 assignedUserIds 的 userId 判重）
  1. 条件：无条件（examId 非空） → openAdd 先 await loadAllAssignedIds()：再次请求 GET /admin/skillExam/examiner/list，参数 page: 1、size: Math.max(Number(this.total) || 0, 1000)，取返回值 res.data?.list 全量映射为 examinerUserIds（不随当前分页截断）；await 返回后即 this.addVis = true 打开「添加考评员」弹窗——loadAllAssignedIds 内部 errno !== 0 只提前 return，不会阻止弹窗打开，仅请求层 reject 才会让 openAdd 中断。（`callId`: column__skillExamExaminerList__c002__skillExamExaminerList） → 结果：「添加考评员」弹窗打开并挂载 user-search-table，已添加用户被标记为「已添加」，避免重复添加。 （`src/views/column/skillExam/skillExamExaminer.vue#L147-L151`, `src/views/column/skillExam/skillExamExaminer.vue#L156-L166`, `src/views/column/skillExam/skillExamExaminer.vue#L29-L31`）
  2. 条件：仅在 user-search-table 抛出 addUser 且 user?.id 非 null 时（否则直接 return） → onAddUser 以 shId: this.$getShId()、examId: this.examId、userIds: String(userId) POST /admin/skillExam/examiner/add；按 res.errno 反馈 res.errmsg 或「添加成功/添加失败」，errno === 0 时 await this.getList() 与 await this.loadAllAssignedIds() 串行刷新列表和已添加集合。（`callId`: column__skillExamExaminerList__c003__skillExamExaminerAdd） → 结果：被选用户进入考评员名单，表格与「已添加」标记同步刷新，可继续添加其他用户。 （`src/views/column/skillExam/skillExamExaminer.vue#L172-L185`）

### 移除批次考评员（`flow_remove_examiner`）
- **触发入口**：`移除` / `@click="handleDelete(row)"`（`src/views/column/skillExam/skillExamExaminer.vue#L18`）
- **前置条件**：点击后必须先通过 this.$confirm(`确定移除考评员【${row.username || ''}】吗？`, '提示', { type: 'warning' }) 二次确认，取消则 await 抛出 rejected、流程中断
  1. 条件：仅在 $confirm 确认后（未确认不发请求） → handleDelete 以 shId: this.$getShId()、id: row.id POST /admin/skillExam/examiner/delete；按 res.errno 提示 res.errmsg 或「移除成功/移除失败」，errno === 0 时未 await 地并发发起 this.getList() 刷新列表，且若添加弹窗仍打开（this.addVis 为真）同时发起 loadAllAssignedIds() 同步已添加标记，两者都不等待完成。（`callId`: column__skillExamExaminerList__c004__skillExamExaminerDelete） → 结果：该考评员从当前批次名单中移除，列表与已添加标记刷新。 （`src/views/column/skillExam/skillExamExaminer.vue#L187-L195`）

### 按姓名、手机号批量导入考评员（`flow_import_examiners`）
- **触发入口**：`导入` / `@click="openImport"（弹窗内「下载导入模板」「确定」分别为 downloadImportTemplate、confirmImport）`（`src/views/column/skillExam/skillExamExaminer.vue#L6`, `src/views/column/skillExam/skillExamExaminer.vue#L44`, `src/views/column/skillExam/skillExamExaminer.vue#L63`）
- **前置条件**：skill-exam-examiner 已渲染（examId 非空）；否则 openImport 内 if (!this.examId) return this.$message.warning('请先保存批次信息')；导入文件需为 .xls/.xlsx、单次仅 1 个且不超过 5MB；表格需含「姓名」「手机号」两列，系统按手机号匹配本协会用户，匹配不到的跳过
  1. 条件：无条件（examId 非空） → openImport 将 this.importVis 置 true 打开「导入考评员」弹窗，弹窗内展示导入须知（需含姓名、手机号两列、以手机号匹配本协会系统用户）与「下载导入模板」入口。 → 结果：导入弹窗可见，尚未发起网络请求。 （`src/views/column/skillExam/skillExamExaminer.vue#L197-L200`, `src/views/column/skillExam/skillExamExaminer.vue#L33-L46`）
  2. 条件：仅在弹窗内点击「下载导入模板」时 → downloadImportTemplate 以 shId: this.$getShId() 请求 GET /admin/skillExam/examiner/importTemplate；errno !== 0 提示 res.errmsg 或「模板获取失败」，res.data 为空提示「未获取到模板地址」，成功则 window.location.href = res.data 直接跳转模板地址触发下载。（`callId`: column__skillExamExaminerList__c005__skillExamExaminerImportTemplate） → 结果：浏览器按后端返回的模板地址下载 Excel 模板，用户按模板填姓名与手机号。 （`src/views/column/skillExam/skillExamExaminer.vue#L44`, `src/views/column/skillExam/skillExamExaminer.vue#L203-L208`）
  3. 条件：仅在选择/移除文件时 → onImportFileChange 校验 file.size > 5 * 1024 * 1024：超限提示「文件大小不能超过5M！」并 clearFiles、importFile = null；onImportFileRemove 清空 importFile；onImportFileExceed 提示「只能上传一个文件！」；:auto-upload="false" 表示选中文件不会立即上传。 → 结果：弹窗内仅保留一个不超过 5MB 的 Excel 文件待提交。 （`src/views/column/skillExam/skillExamExaminer.vue#L47-L58`, `src/views/column/skillExam/skillExamExaminer.vue#L218-L234`）
  4. 条件：仅在点击「确定」且 importFile 非空时（否则 return this.$message.warning('请选择上传文件')） → confirmImport 用 FormData 追加 file=rawFile、shId=this.$getShId()、examId=this.examId 后 POST /admin/skillExam/examiner/import（multipart/form-data），期间 importLoading = true 驱动按钮 loading；成功读取 data.successCount / data.failCount / data.failReasons，拼成「成功 N 条」并在 failCount > 0 时追加「失败 M 条，失败原因：...」（消息级别 warning，否则 success），关闭弹窗后 await getList() 与 await loadAllAssignedIds() 刷新。（`callId`: column__skillExamExaminerList__c006__skillExamExaminerImport） → 结果：导入结果以条数+失败原因回显，名单表格与已添加集合刷新，弹窗关闭。 （`src/views/column/skillExam/skillExamExaminer.vue#L63`, `src/views/column/skillExam/skillExamExaminer.vue#L236-L262`）

### 返回职业技能认定批次列表（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/column/skillExam/skillExamExaminerList.vue#L5`）
  1. 条件：无条件 → returnBack 执行 this.$router.push({ path: '/column/skillExamList' })，不携带 query。 → 结果：跳转回「职业技能认定」批次列表页，批次列表按其自身 created 逻辑重新拉取。 （`src/views/column/skillExam/skillExamExaminerList.vue#L33-L36`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `column__skillExamExaminerList__c001__skillExamExaminerList` | 初始化/加载 | `GET /admin/skillExam/examiner/list` | `7562d7ecfb2620ca8ad581ea4c79afad73440eac93b90ed964c3948f93cde61b` | if (!this.examId) return | `src/views/column/skillExam/skillExamExaminer.vue#L128-L133` |
| `column__skillExamExaminerList__c002__skillExamExaminerList` | loadAllAssignedIds | `GET /admin/skillExam/examiner/list` | `7562d7ecfb2620ca8ad581ea4c79afad73440eac93b90ed964c3948f93cde61b` | - | `src/views/column/skillExam/skillExamExaminer.vue#L157-L162` |
| `column__skillExamExaminerList__c003__skillExamExaminerAdd` | onAddUser | `POST /admin/skillExam/examiner/add` | `4ba740782c39cfccb45436fd8cd3c79f8abfe18b3426c6688f18acf8ba37f57c` | if (userId == null) return | `src/views/column/skillExam/skillExamExaminer.vue#L175-L179` |
| `column__skillExamExaminerList__c004__skillExamExaminerDelete` | 移除 | `POST /admin/skillExam/examiner/delete` | `30ac7db4841edfdd6770faf9c7e321797b0f058833c03db6cc681bd224f679a8` | - | `src/views/column/skillExam/skillExamExaminer.vue#L189` |
| `column__skillExamExaminerList__c005__skillExamExaminerImportTemplate` | 下载导入模板 | `GET /admin/skillExam/examiner/importTemplate` | `07aedc9477484b756f50b7d3fbac85352922e3a2ae697c907c8e53425d8d7e3e` | - | `src/views/column/skillExam/skillExamExaminer.vue#L204` |
| `column__skillExamExaminerList__c006__skillExamExaminerImport` | 确定 | `POST /admin/skillExam/examiner/import` | `b2adfaec44e79e6e040490017e5b5ebd9233aebc2b5080f87d807ccade12f538` | - | `src/views/column/skillExam/skillExamExaminer.vue#L245` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `column__skillExamExaminerList__c001__skillExamExaminerList` | `data.list` | `list` | 是 | - | `src/views/column/skillExam/skillExamExaminer.vue#L136` |
| `column__skillExamExaminerList__c001__skillExamExaminerList` | `data.total` | `total` | 是 | - | `src/views/column/skillExam/skillExamExaminer.vue#L137` |
| `column__skillExamExaminerList__c002__skillExamExaminerList` | `data.list` | `list` | 是 | - | `src/views/column/skillExam/skillExamExaminer.vue#L164` |
| `column__skillExamExaminerList__c006__skillExamExaminerImport` | `data.successCount` | `successCount` | 是 | - | `src/views/column/skillExam/skillExamExaminer.vue#L248` |
| `column__skillExamExaminerList__c006__skillExamExaminerImport` | `data.failCount` | `failCount` | 是 | - | `src/views/column/skillExam/skillExamExaminer.vue#L249` |
| `column__skillExamExaminerList__c006__skillExamExaminerImport` | `data.failReasons` | `failReasons` | 是 | - | `src/views/column/skillExam/skillExamExaminer.vue#L250` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
  - `comp__components__util__userSearchTable`（`src/components/util/userSearchTable.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `column__skillExamList`（参数：无，`src/views/column/skillExam/skillExamExaminerList.vue#L35`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyTable__xhyTable`：考评员名单表格由共享组件 xhy-table 承载（v-loading="loading"、:data="list"、stripe、empty-text="暂无考评员"），列定义经 #column 插槽注入：序号、姓名 username、手机号 mobile、操作（移除）。（`src/views/column/skillExam/skillExamExaminer.vue#L11-L22`）
- **[shared_component_open]** `comp__components__util__userSearchTable`：「添加考评员」弹窗内挂载共享用户检索组件 user-search-table（:assigned-user-ids="examinerUserIds"、@addUser="onAddUser"）：内部按 keyword 请求 findMemberUsers（shId、type: 0、searchText、limit: 50），命中 50 条时提示「仅展示前 50 条匹配结果」，已添加用户显示「已添加」。（`src/views/column/skillExam/skillExamExaminer.vue#L29-L31`, `src/components/util/userSearchTable.vue#L85-L99`）
- **[file_export]** `/admin/skillExam/examiner/importTemplate`：「下载导入模板」把接口返回的模板地址直接赋给 window.location.href 触发浏览器下载，前端不做文件名或 Blob 处理，也没有失败重试。（`src/views/column/skillExam/skillExamExaminer.vue#L203-L208`）
- **[route_navigation]** `column__skillExamList`：页头「返回」按钮固定跳回 /column/skillExamList 批次列表（不是 router.go(-1) 的历史回退）。（`src/views/column/skillExam/skillExamExaminerList.vue#L33-L36`）

- **边界/异常**：进入路由时 query 未携带 id（examId 为空） → 子组件 v-if="examId" 不成立、skill-exam-examiner 根本不挂载，页面只剩「{{ title }} - 考评员」标题与「返回」按钮，六个考评员调用点（去重 5 条接口）一个都不会发；若后续以其他方式触达导入/添加，也只会提示「请先保存批次信息」。（`src/views/column/skillExam/skillExamExaminerList.vue#L28-L30`, `src/views/column/skillExam/skillExamExaminer.vue#L148`, `src/views/column/skillExam/skillExamExaminer.vue#L198`）
- **边界/异常**：GET /admin/skillExam/examiner/list 返回 errno !== 0 → getList 先 this.$message.warning(res.errmsg) 再 return，list / total / examinerUserIds 保持旧值（首次进入则为空数组与 0），finally 中 loading 复位。（`src/views/column/skillExam/skillExamExaminer.vue#L134-L141`）
- **边界/异常**：loadAllAssignedIds 返回 errno !== 0 → 方法内 if (res.errno !== 0) return 静默中止，examinerUserIds 不更新，添加弹窗仍会打开，但「已添加」标记可能滞后（可能导致重复点击添加）。（`src/views/column/skillExam/skillExamExaminer.vue#L156-L166`）
- **边界/异常**：全量已添加人数超过 loadAllAssignedIds 的 size 上限 Math.max(Number(this.total) || 0, 1000) → 接口按该 size 截断返回，超出的 userId 不会进入 examinerUserIds，弹窗内这些用户会显示「添加」而非「已添加」，存在重复提交同一 userId 的可能（后端去重行为未在前端体现）。（`src/views/column/skillExam/skillExamExaminer.vue#L157-L165`）
- **边界/异常**：导入文件超过 5MB 或一次选择多个文件 → 超限由 onImportFileChange 提示「文件大小不能超过5M！」并 clearFiles、置空 importFile；第 2 个文件由 :limit="1" 拦截并触发 onImportFileExceed 提示「只能上传一个文件！」。（`src/views/column/skillExam/skillExamExaminer.vue#L47-L58`, `src/views/column/skillExam/skillExamExaminer.vue#L218-L234`）
- **边界/异常**：导入结果部分成功（data.failCount > 0） → 仍视为接口成功：以 warning 消息展示「成功 N 条，失败 M 条，失败原因：...」（reasons.join('；')），弹窗照常关闭并刷新列表与已添加集合，不提供失败明细下载。（`src/views/column/skillExam/skillExamExaminer.vue#L246-L258`）
- **边界/异常**：移除考评员时在 $confirm 弹窗点取消 → await this.$confirm 抛出 rejected，handleDelete 在发请求前中断，既不删数据也不刷新列表。（`src/views/column/skillExam/skillExamExaminer.vue#L187-L189`）
- **边界/异常**：子组件 watch examId 触发与 created 首屏请求的关系 → watch examId 只在 examId 变化时把 page 重置为 1 并再次 getList；父组件在 created 中即完成 examId 赋值、子组件 created 时 examId 已就绪且 v-if 已通过，因此首屏只会由 created 发起一次列表请求，watch 不会额外触发。（`src/views/column/skillExam/skillExamExaminer.vue#L107-L116`, `src/views/column/skillExam/skillExamExaminerList.vue#L28-L31`）
- **边界/异常**：任一接口在 HTTP/网络层失败（Promise reject，而非返回 errno !== 0） → 全局 axios 响应拦截器先 ELEMENT.Message 提示「后台不能连接，请检查网络或联系协会易系统管理员」再 Promise.reject（401/556 改走登录过期处理），页面内 await 之后的 errno 提示与后续步骤都不执行：created 中未 await 的 this.getList()、handleDelete 成功后未 await 的 this.getList() / loadAllAssignedIds() 若 reject 则为未捕获 Promise rejection；删除接口自身 reject 时 handleDelete 由 @click 返回的 Promise 交给 Vue 全局 errorHandler（watchError.js 只记录上报、不弹页面提示）；openAdd 中 loadAllAssignedIds 请求 reject 时添加弹窗不会打开；confirmImport 中导入请求本身 reject 时 finally 会复位 importLoading，但弹窗保持打开、结果提示不出现、后续 getList / loadAllAssignedIds 不执行。（`src/views/column/skillExam/skillExamExaminer.vue#L114-L116`, `src/views/column/skillExam/skillExamExaminer.vue#L124-L142`, `src/views/column/skillExam/skillExamExaminer.vue#L187-L195`, `src/views/column/skillExam/skillExamExaminer.vue#L236-L262`, `src/plugins/axios.js#L177-L196`, `src/watchError.js#L23-L40`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：「添加考评员」弹窗内的用户检索（findMemberUsers 的搜索、50 条截断提示、按 assignedUserIds 判重显示「已添加」）全部封装在共享组件 user-search-table 中，仅在弹窗打开时挂载；其内部交互细节（含搜索防抖、空关键字清列表）未在本页入口切片内展开。（`src/views/column/skillExam/skillExamExaminer.vue#L29-L31`, `src/components/util/userSearchTable.vue#L63-L103`）
- **[runtime_dependent]**（`refId=None`）：loadAllAssignedIds 的全量名单以 Math.max(Number(this.total) || 0, 1000) 作为 size 一次性拉取，实际是否完整取决于后端对该 size 的截断策略（前端无从判断），因此「已添加」标记在名单规模较大时可能不完整。（`src/views/column/skillExam/skillExamExaminer.vue#L156-L166`）
