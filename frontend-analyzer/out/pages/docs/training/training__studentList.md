# `/training/studentList` — 在线培训 > 学员管理

- **`pageId`**：`training__studentList` · **菜单域**：`training` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/onlineTraining/student/studentList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`, `FE-MIXIN-01`
- **源码证据**：`src/router/index.js#L3151-L3158`

## 一、页面概览

「学员管理」页（/training/studentList）路由名 studentList，位于「在线培训 -> 学员管理」，是协会在线培训学员的分页名单与学时入口。首屏 created 先由 pageStateMixin 从 Vuex pageCommonState 恢复 page / limit / keyword，再以恢复后的分页参数请求 GET /admin/training/student/list；页面核心能力是关键词防抖搜索、分页、学时批量导入（共享组件 member-import）、学时导出（提交导出任务后跳转导出任务列表下载）、打开学员人员抽屉，以及沿身份列跳到会员展示页 / 专家编辑页或「查看详情」进入学员详情页。左侧菜单显隐由后端 res.path 重算，但登录后仍可直接 URL 直达，且无 adminPerm 级别限制；两条接口均需 Bearer Token。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「在线培训 -> 学员管理」进入 /training/studentList；已登录管理员也可直接以 URL 打开，或从「在线培训 -> 学员详情」点「返回」回退到本页（返回时 pageStateMixin 缓存的分页与关键词会被恢复）。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/training/studentList`） · 静态隐藏：`False`
- 静态路由表未声明隐藏（meta 仅含 title「学员管理」，无 meta.adminPerm，controller 侧 staticHidden=false）
- 运行时由 permission.js 第 42–44 行按后端返回的 res.path 重算 child.meta.hidden：本路由无 meta.adminPerm，因此 hidden = !checkPathExistence(role, '/training', '/training/studentList')——后端菜单返回该路径时左侧菜单显示，未返回时隐藏；该计算只影响左侧导航展示，不影响路由注册

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 白名单内：permission.js 第 158 行仅对白名单路径直接 next() 放行，本路由须携带 shId / adminId / Authorization，否则第 160–168 行重定向至 /login
- 登录后 loadChamberRoutes 把动态路由全量 addRoutes 注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截（本路由无 adminPerm、physicalRoutePruningGates 为空），后端菜单路径只影响左侧导航显隐，不做 URL 直达拦截

### 2.3 页内控件门控（`uiElementGuards`）
- 「学时导出」按钮带 v-prevent-re-click 指令，点击后在指令放开前不可重复触发
- 「姓名」列包成 .xhy-link-o 可点击 span（@click="openUserDrawer(row)"）；「查看详情」按钮位于固定右侧的操作列（fixed="right"）
- 身份列整体受 v-if="row.identityList && row.identityList.length" 控制，列表为空时退化为纯文本 row.jobName || '用户'
- 身份列内每条身份先过外层 v-if="subjectId"：无 subjectId 时不论 identityType 都只渲染纯文本；有 subjectId 时才按 identityType 分三层——identityType === identityEnum.Member && isOffer 渲染 router-link 到 /user/memberOfferView?id=${subjectId}；identityType === identityEnum.Member || identityType === identityEnum.Staff 渲染可点击 span 打开会员抽屉；identityType === identityEnum.Expert 渲染 router-link 到 /expert/expertEdit?id=${subjectId}；其余 identityType 为纯文本
- 头像列按 row.ownAvatar 二选一：有值渲染 el-image（带预览列表），无值渲染默认 el-avatar 图标

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：2 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 2 条 xhy-api 后端接口契约（GET /admin/training/student/list 与 POST /admin/classHour/excelExportTask），均落在 Spring Security AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 的 Bearer Token 校验链路上，逐个接口都要求携带身份令牌；发包时由全局 Axios 封装自动注入 shId（branchId 为条件注入：仅协会有分会且本地存有 branchId 时补充）并追加 MD5 sign 与 signTimeStamp 请求头。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件（局部混入 pageStateMixin 的 created 先于组件自身 created 执行） → pageStateMixin 的 created 以 this.$route.fullPath 为 key 读取 Vuex 的 pageCommonState，把命中且组件自身已有同名字段的键回填到本实例（本页声明的 needSetDataKeyMixin 为 ['page','limit','keyword']）。；结果：从学员详情返回本页时分页页码、每页条数与搜索关键词保持上次状态，不必重新检索。 （证据：`src/common/pageStateMixin.js#L10-L20`, `src/views/onlineTraining/student/studentList.vue#L138-L139`）
2. **[created]** 条件：无条件（在 mixin 回填 page / limit / keyword 之后执行） → 组件 created 先声明 this.needSetDataKeyMixin = ['page','limit','keyword']，随即调用 this.requestStudentList()：以 shId=this.$getShId()、page、limit、keyword 请求 GET /admin/training/student/list，其中 keyword 为空时传 undefined（不发送空字符串参数）。（覆盖 `callId`: training__studentList__c001__trainingStudentList）；结果：this.studentList = data?.list || []、this.count = data?.count ?? 0，表格与分页总数渲染完毕；本页无其他首屏初始化钩子（无 mounted / activated 请求）。 （证据：`src/views/onlineTraining/student/studentList.vue#L138-L141`, `src/views/onlineTraining/student/studentList.vue#L147-L163`）

## 四、用户核心交互流

### 按关键词搜索学员（`flow_search`）
- **触发入口**：`搜索框（placeholder「单位名称、姓名、身份证、手机号」）与输入框 append 的搜索按钮` / `@input="_search" / @click="_search"`（`src/views/onlineTraining/student/studentList.vue#L4-L12`）
- **前置条件**：keyword 绑定 v-model.trim（自动去首尾空格）、maxlength=20；_search 由 @/common 的 debounce 包裹，连续输入只在停下后触发一次
  1. 条件：无条件（防抖窗口结束后执行） → _search 先把 this.page 重置为 1，再调用 this.requestStudentList()，以最新 this.keyword 作为请求参数重新请求 GET /admin/training/student/list。（`callId`: training__studentList__c001__trainingStudentList） → 结果：列表按关键词（单位名称 / 姓名 / 身份证 / 手机号）过滤并回到第一页，总数一并刷新。 （`src/views/onlineTraining/student/studentList.vue#L143-L146`, `src/views/onlineTraining/student/studentList.vue#L147-L157`）

### 翻页与调整每页条数（`flow_pagination`）
- **触发入口**：`底部分页器（layout=total, sizes, prev, pager, next）` / `@current-change="requestStudentList" / @size-change="_search"`（`src/views/onlineTraining/student/studentList.vue#L78-L88`）
- **前置条件**：page-sizes 取自全局 commonMixins 的 pageSizeArrayMixin（[10, 20, 50, 100]）
  1. 条件：仅在点击页码触发 current-change 时 → el-pagination 的 :current-page.sync 先把 this.page 更新为新页码，再直接调用 requestStudentList()（不重置关键词，保留当前筛选）。（`callId`: training__studentList__c001__trainingStudentList） → 结果：加载目标页数据：studentList 与 count 被整体替换。 （`src/views/onlineTraining/student/studentList.vue#L78-L86`）
  2. 条件：仅在切换每页条数触发 size-change 时 → size-change 绑定的仍是 _search：先把 this.page 重置为 1，再以新 limit 请求列表，避免停留在超出新总页数的页码上（_search 经 debounce 包裹，page 重置与列表请求在防抖窗口结束后才执行）。（`callId`: training__studentList__c001__trainingStudentList） → 结果：按新的每页条数从第一页重新加载。 （`src/views/onlineTraining/student/studentList.vue#L87`, `src/views/onlineTraining/student/studentList.vue#L143-L146`）

### 批量导入学员学时（`flow_class_hour_import`）
- **触发入口**：`学时导入` / `@click="openClassHourImport"`（`src/views/onlineTraining/student/studentList.vue#L14`）
- **前置条件**：member-import 组件以 ref="class-hour-import"、importType="classHour" 常驻模板，点击时必然已挂载
  1. 条件：无条件 → openClassHourImport() 调用 this.$refs['class-hour-import'].clickImport()，唤起共享导入组件 member-import 的学时导入弹窗（importType 固定为 classHour）。 → 结果：弹出学时导入对话框；学时模板下载走静态 COS 文件（不请求后端），上传后由组件调用 classHourExcelImport 完成学时导入，处理结果（含行级错误明细分支）通过 importSuccess 事件抛出。组件整体共有 12 个导入相关接口调用点（按 importType 分支区分，见 uncertainties），本页不直接调用。 （`src/views/onlineTraining/student/studentList.vue#L90-L94`, `src/views/onlineTraining/student/studentList.vue#L181-L183`）
  2. 条件：仅在 member-import 抛出 importSuccess 事件时 → handleImportSuccess() 把 this.page 重置为 1 并重新调用 this.requestStudentList() 刷新名单。（`callId`: training__studentList__c001__trainingStudentList） → 结果：列表回到第一页并展示导入后的学员累计学时。 （`src/views/onlineTraining/student/studentList.vue#L93`, `src/views/onlineTraining/student/studentList.vue#L184-L187`）

### 导出学员学时（加入导出任务并跳转任务列表）（`flow_class_hour_export`）
- **触发入口**：`学时导出` / `@click="exportClassHours"`（`src/views/onlineTraining/student/studentList.vue#L15`）
- **前置条件**：按钮带 v-prevent-re-click，防重复点击；必须先在 $confirm 弹窗（标题「提示」，文案「将按当前筛选条件加入导出任务，完成后请到导出任务中下载」）中点确定
  1. 条件：无条件 → 弹出 this.$confirm(..., '提示', {type: 'warning'}) 二次确认；用户点取消或关闭时 catch 到 'cancel' / 'close'，直接 return，不发起任何请求。 → 结果：未确认则不产生导出任务，也不影响列表。 （`src/views/onlineTraining/student/studentList.vue#L188-L195`）
  2. 条件：仅在二次确认通过之后 → 以 shId、username = this.keyword || undefined、exportTitle = '学时统计' 调用 classHourExcelExportTask（POST JSON /admin/classHour/excelExportTask）；不传年份，按全部年度汇总，并带上当前关键词。res.errno !== 0 时 this.$message.warning(res.errmsg) 并 return。（`callId`: training__studentList__c002__classHourExcelExportTask） → 结果：后端建立一条名为「学时统计」的异步导出任务，前端拿到 res.errno 判定成败。 （`src/views/onlineTraining/student/studentList.vue#L196-L203`）
  3. 条件：仅在 res.errno === 0 时 → this.$message.success('已加入导出任务') 后执行 this.$router.push({path: '/dashboard/exportTaskList', query: {}}) 跳到导出任务列表页。 → 结果：离开学员管理进入导出任务列表（query 为空对象），由该页下载异步生成的学时统计 Excel。 （`src/views/onlineTraining/student/studentList.vue#L204-L205`）

### 打开学员的人员详情抽屉（`flow_open_user_drawer`）
- **触发入口**：`{{ row.username }}（姓名列链接）` / `@click="openUserDrawer(row)"`（`src/views/onlineTraining/student/studentList.vue#L37-L41`）
- **前置条件**：row.userId 非空（XhyUtils.isIdEmpty 为 false），否则 openUserDrawer 静默 return，无任何提示
  1. 条件：仅在 row.userId 非空时 → openUserDrawer(row) 调用全局混入 commonMixins 的 drawerOpen({type: 'toUser', idObj: {userId: row.userId}})；drawerOpen 先按 type 校验 idObj 非空，再在 $nextTick 中取 this.$refs.userDrawer 并执行 openDrawer(idObj)，找不到 ref 时只 console.warn。 → 结果：右侧滑出全局用户抽屉展示该学员的人员详情（模板上以 :show-job-click="true" 挂载；抽屉加载到 memberId 时，职务文字才可点击并 emit drawerOpen 转开会员抽屉）。 （`src/views/onlineTraining/student/studentList.vue#L95-L98`, `src/views/onlineTraining/student/studentList.vue#L165-L168`, `src/common/mixins/commonMixins.js#L38-L58`）
  2. 条件：仅在抽屉内抛出 drawerOpen 事件时 → user-drawer 的 @drawerOpen 把事件里的 idObj 转发为 drawerOpen({type: 'toMember', idObj}) 切到会员抽屉；member-drawer 的 @drawerOpen 反向转发为 {type: 'toUser'}，两个抽屉可在同一页内互相切换。 → 结果：人员 / 会员两个抽屉按 ref 交替打开，始终不离开学员管理列表页。 （`src/views/onlineTraining/student/studentList.vue#L95-L102`）

### 沿身份列跳转会员展示页 / 专家编辑页或打开会员抽屉（`flow_identity_link`）
- **触发入口**：`{{ identity }}（身份列，每个身份一条）` / `router-link :to + @click="drawerOpen({type:'toMember', idObj:{memberId: subjectId}})"`（`src/views/onlineTraining/student/studentList.vue#L42-L63`）
- **前置条件**：row.identityList 非空（否则整列退化为 row.jobName || '用户'）；该条身份带 subjectId，且 identityType 命中对应分支
  1. 条件：仅在 identityType === identityEnum.Member && isOffer 时 → router-link 以 tag="span" 跳到 `/user/memberOfferView?id=${subjectId}`（会员展示页）。 → 结果：进入该会员的展示页查看其对外呈现的身份信息。 （`src/views/onlineTraining/student/studentList.vue#L50-L51`）
  2. 条件：仅在 identityType === identityEnum.Member || identityType === identityEnum.Staff（且不满足上一分支的 && isOffer 条件）时 → 点击 .xhy-link-o 的 span 调 drawerOpen({type: 'toMember', idObj: {memberId: subjectId}}) 打开会员抽屉。 → 结果：在不离开列表页的前提下查看该会员详情；会员抽屉内再抛 drawerOpen 可切回人员抽屉。 （`src/views/onlineTraining/student/studentList.vue#L52-L53`, `src/common/mixins/commonMixins.js#L38-L58`）
  3. 条件：仅在 identityType === identityEnum.Expert 时 → router-link 以 tag="span" 跳到 `/expert/expertEdit?id=${subjectId}`（专家编辑页）。 → 结果：进入专家编辑页维护该专家的资料。 （`src/views/onlineTraining/student/studentList.vue#L54-L55`）
  4. 条件：其余情况：该条身份没有 subjectId（走外层 v-else），或 identityType 不命中会员/任职/专家（走内层 v-else） → 纯文本渲染 identity，不绑定任何事件。 → 结果：该身份无跳转入口。 （`src/views/onlineTraining/student/studentList.vue#L56-L58`）

### 查看学员详情（`flow_go_student_detail`）
- **触发入口**：`查看详情` / `@click="goStudentDetail(row)"`（`src/views/onlineTraining/student/studentList.vue#L70-L74`）
- **前置条件**：row.userId 非空，否则 this.$message.warning('学员信息不完整') 并 return
  1. 条件：仅在 row.userId 非空时 → goStudentDetail(row) 执行 this.$router.push({path: '/training/studentDetail', query: {userId: row.userId}})；路由只带 userId，姓名、手机号、单位与学时由详情页另行请求。 → 结果：跳转到学员详情页 training__studentDetail，并以 $route.query.userId 作为页面主键。 （`src/views/onlineTraining/student/studentList.vue#L169-L180`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `training__studentList__c001__trainingStudentList` | requestStudentList | `GET /admin/training/student/list` | `d7177cd6dc35b24d6eca76755485db1c8268fc66a3ae6b4f6b3e165523c66754` | - | `src/views/onlineTraining/student/studentList.vue#L150-L155` |
| `training__studentList__c002__classHourExcelExportTask` | 学时导出 | `POST /admin/classHour/excelExportTask` | `bbe266cefad0d59af326777079d634e9f453f800b0d69e4094abca6ccafb65a4` | - | `src/views/onlineTraining/student/studentList.vue#L198-L202` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
  - `comp__components__memberImport__memberImport`（`src/components/memberImport/memberImport.vue`，确定性：`conditional`）
- **调用全局抽屉**：`toUser` -> `comp__components__xhyDrawer__userDrawer`
- **跨页跳转**：
  - `push` → `training__studentDetail`（参数：userId，`src/views/onlineTraining/student/studentList.vue#L174-L179`）
  - `push` → `constant__dashboard__exportTaskList`（参数：无，`src/views/onlineTraining/student/studentList.vue#L205`）
  - `router_link` → ``/user/memberOfferView?id=${subjectId}``（参数：无，`src/views/onlineTraining/student/studentList.vue#L50-L51`）
  - `router_link` → ``/expert/expertEdit?id=${subjectId}``（参数：无，`src/views/onlineTraining/student/studentList.vue#L54-L55`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyTable__xhyTable`：主体名单表格使用 xhy-table 外壳（class xhy-show-empty 提供空态），列全部由 #column 插槽内的 el-table-column 提供；该组件自身无接口调用。（`src/views/onlineTraining/student/studentList.vue#L19-L76`）
- **[shared_component_open]** `comp__components__memberImport__memberImport`：学时导入弹窗由共享组件 member-import 承担（ref=class-hour-import，importType=classHour）；组件内共 12 个导入相关接口调用点（按 importType 分支区分，classHour 分支实际调用 classHourExcelImport，模板下载为静态 COS 地址），导入请求成功返回后（即使有行级错误）通过 importSuccess 事件回传本页。（`src/views/onlineTraining/student/studentList.vue#L90-L94`）
- **[shared_component_open]** `comp__components__xhyDrawer__userDrawer`：全局用户抽屉（drawerType=toUser）由全局混入 drawerOpen 通过 $refs.userDrawer 打开；同页还挂载 member-drawer，二者通过 @drawerOpen 互为入口。（`src/views/onlineTraining/student/studentList.vue#L95-L102`, `src/common/mixins/commonMixins.js#L38-L58`）
- **[file_export]** `/admin/classHour/excelExportTask`：学时导出不是浏览器同步下载，而是提交一条「学时统计」导出任务，再由前端跳转 /dashboard/exportTaskList 由导出任务中心异步生成并下载 Excel。（`src/views/onlineTraining/student/studentList.vue#L198-L205`）
- **[vuex_write]** `Vuex:pageCommonState（PAGE_COMMON_STATE）`：pageStateMixin 在 beforeDestroy 把 needSetDataKeyMixin 声明的 page / limit / keyword 合并写回 Vuex pageCommonState[this.currentRouteName]（currentRouteName 是 created 时记录的 this.$route.fullPath，避免销毁时 $route 已切到新路由导致写错 key），使页码、每页条数与关键词在页面销毁后被缓存。（`src/common/pageStateMixin.js#L22-L28`, `src/common/pageStateMixin.js#L35-L39`）

- **边界/异常**：keyword 为空串 → requestStudentList 传的是 keyword: this.keyword || undefined，请求里不带 keyword 参数，后端按全量返回。（`src/views/onlineTraining/student/studentList.vue#L150-L155`）
- **边界/异常**：学时导出的 $confirm 被用户取消或关闭（reject 值为 'cancel' / 'close'） → catch 里仅对非 cancel / close 的异常 console.error，随后 return：不发请求、不提示、不跳转。（`src/views/onlineTraining/student/studentList.vue#L190-L195`）
- **边界/异常**：classHourExcelExportTask 返回 res.errno !== 0 → this.$message.warning(res.errmsg) 后 return，页面不跳转导出任务列表，也不出现「已加入导出任务」成功提示。（`src/views/onlineTraining/student/studentList.vue#L203`）
- **边界/异常**：row.userId 为空 → openUserDrawer 静默 return（不提示）；而 goStudentDetail 会 this.$message.warning('学员信息不完整') 并 return，不跳详情。（`src/views/onlineTraining/student/studentList.vue#L166`, `src/views/onlineTraining/student/studentList.vue#L170-L172`）
- **边界/异常**：row.identityList 为空或长度为 0 → 身份列 v-if 不成立，退化为展示 row.jobName || '用户' 的纯文本，没有任何跳转入口。（`src/views/onlineTraining/student/studentList.vue#L44-L61`）
- **边界/异常**：列表请求失败且 error.errno 是数字（后端业务错误：api 层 http.resFn 已先 ELEMENT.Message warning 弹出 res.errmsg，再以完整响应体 reject） → 仅在 errno 非数字（网络层/HTTP 异常）时才本地 this.$message.error('加载学员列表失败')，否则只 console.error，避免与 resFn 已弹出的 warning 重复；loading 在 finally 中复位为 false。（`src/views/onlineTraining/student/studentList.vue#L158-L163`）
- **边界/异常**：连续快速输入关键词 → _search 被 debounce 包裹，输入过程中不逐字符发请求，只有停顿后触发一次 page=1 + 重新请求，避免请求风暴。（`src/views/onlineTraining/student/studentList.vue#L109`, `src/views/onlineTraining/student/studentList.vue#L143-L146`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：member-import 组件共有 12 个导入相关接口调用点（含考试报名导入、课程报名导入、专家导入、从业人员导入与各导入模板接口等，按 importType 分支区分）未在本页切片展开；本页 importType=classHour 分支实际只在文件上传后调用 classHourExcelImport（模板下载为静态 COS 地址），本页只负责 clickImport() 唤起与 importSuccess 后刷新列表。（`src/views/onlineTraining/student/studentList.vue#L90-L94`, `src/views/onlineTraining/student/studentList.vue#L181-L187`）
- **[runtime_dependent]**（`refId=None`）：user-drawer / member-drawer 通过全局混入 drawerOpen 走 $refs 打开，抽屉内部的数据请求与抽屉间跳转不在本页切片内；身份列的具体分支由后端返回的 identityType 运行时决定（data 中 identityEnum 为 Member=1 / Expert=2 / Staff=4）。（`src/common/mixins/commonMixins.js#L38-L58`, `src/views/onlineTraining/student/studentList.vue#L131-L135`）
