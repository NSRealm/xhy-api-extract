# `/training/exerciseRecord` — 在线培训 > 刷题记录

- **`pageId`**：`training__exerciseRecord` · **菜单域**：`training` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/onlineTraining/exam/exerciseRecord.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3080-L3087`

## 一、页面概览

「刷题记录」页（/training/exerciseRecord）位于「在线培训 -> 刷题记录」，是从「在线考试」列表行内「刷题记录」按钮（或「考试结果」页的「刷题记录」按钮）跳入的练习成绩列表页：接收 query.examinationId 与 query.questionName，初始化时按考试ID分页拉取 /admin/examination/exerciseRecords 并渲染练习人、单位、联系方式、起止时间、总题数/正确数/错误数/正确率。页面提供「导出刷题记录」（取 /admin/examination/exportExerciseRecords 返回的地址后 window.open 下载）与「返 回」（$closeTagView + $router.go(-1)）两个操作，并支持分页切换重新加载列表。

## 二、四层权限与入口约束

- **访问入口**：从「在线培训 -> 在线考试」（src/views/onlineTraining/exam/exam.vue）列表「操作」列的 ••• 浮层内「刷题记录」按钮（L115，@click="exportExerciseRecords(scope.row)"）跳入：该方法在 exam.vue 中同名定义两次（L351-L356 被 L706-L714 覆盖，重复键后者生效、实现一致），以 path: '/training/exerciseRecord'、query: {examinationId: row.id, questionName: row.title} 执行 this.$router.push；另可从「考试结果」页（src/views/onlineTraining/exam/examResults.vue）页头「刷题记录」按钮（L29，v-if="resType !== 'educ'"）跳入，该方法以相同 path、query: {examinationId: this.examinationId, questionName: this.questionName} 执行 push（examinationId 取自 $route.query，questionName 先取 query.title、getDetail 返回后可能被接口 title 覆盖；examResults 的 examinationId 为空时本页不加载列表）；也可在左侧菜单「在线培训 -> 刷题记录」直接进入，但未携 examinationId 时不会加载任何数据。
- **URL 参数**：examinationId=考试ID（来自 $route.query.examinationId，写入 this.examinationId；为真时才触发首次 getList）；questionName=考试名称（来自 $route.query.questionName，仅用于页头「考试名：{{ questionName }}」展示）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/training/exerciseRecord`） · 静态隐藏：`False`
- 路由注册在 asyncRouterMap，静态未声明 hidden（staticHidden: false，src/router/index.js 第 3080-3087 行仅配置 meta.title「刷题记录」）
- 左侧菜单显隐由 permission.js 第 42-44 行在 ChamberDetail 返回后重算 child.meta.hidden：本路由未配置 meta.adminPerm，故 child.meta.hidden = !checkPathExistence(role, '/training', '/training/exerciseRecord')（第三个实参是 path = menuPath(route[i], child) 拼出的完整路径，而非裸 'exerciseRecord'）——后端 res.path 下发 /training/exerciseRecord 时菜单显示，未下发时隐藏，且该结果只影响左侧导航展示，不影响路由注册

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 第 135 行 whiteList 数组（/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）内，且 requiresLogin 为 true：getShId()/getAdminId()/getAuthorization() 任一缺失时 beforeEach 直接 next({path: '/login'})（第 160-168 行）
- 登录后 loadChamberRoutes 会依据后端 res.path 重算菜单并把 asyncRouterMap 全量 router.addRoutes 注册（第 117 行），beforeEach 仅按登录态与 to.matched[].meta.adminPerm 拦截 URL 直达（第 170-178 行）；本路由无 meta.adminPerm、无产品级别 proRouter 物理裁剪门槛，因此不以菜单权限拦截直达访问

### 2.3 页内控件门控（`uiElementGuards`）
- 页头「考试名：{{ questionName }}」始终展示，值直接来自 query.questionName（L5）
- 「导出刷题记录」按钮无 v-if / :disabled 守卫，页面渲染后始终可点击（L8）
- 「返 回」按钮无 v-if / :disabled 守卫，始终可点击（L9）
- 表格 el-table v-loading="tableLoading" :data="list"：列表为空时渲染空表体，无自定义空态提示（L13、L52-L58）
- 「正确率」列用 scope.row.total > 0 ? ((scope.row.correct / scope.row.total) * 100).toFixed(1) : 0 计算，总量为 0 时固定展示 0（避免除零）（L27-L31）
- 分页组件 :current-page.sync="page" :page-size.sync="size" :page-sizes="pageSizeArrayMixin" :total="total" @current-change="getList" @size-change="search"（L34-L38）
- 首次加载受 examinationId 控制：created 中仅 if (this.examinationId) 才调用 getList（L65-L67）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：2 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 2 条 xhy-api 后端接口契约（GET /admin/examination/exerciseRecords、GET /admin/examination/exportExerciseRecords），均受 Spring Security AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 保护；全局 Axios 封装自动注入 shId / branchId 并做 MD5 请求加签。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 从 this.$route.query 读取 examinationId 与 questionName，分别写入 this.examinationId、this.questionName；随后仅当 this.examinationId 为真时才进入列表加载分支。；结果：页头展示考试名；列表是否加载由 examinationId 是否存在决定。 （证据：`src/views/onlineTraining/exam/exerciseRecord.vue#L62-L67`）
2. **[created]** 条件：仅在 this.examinationId 为真时（源码为 if (this.examinationId) this.getList()） → 调用 getList()：置 this.tableLoading = true，请求 /admin/examination/exerciseRecords（params: examinationId、page: this.page、size: this.size、shId: this.$getShId()；接口由 http.resFn 包装，errno === 0 时 then 收到的 res 即响应 data）；成功时 list = res.exerciseRecord || []、total = res.total || 0 并结束 loading，catch 中仅把 tableLoading 置回 false。（覆盖 `callId`: training__exerciseRecord__c001__examinationExerciseRecords）；结果：首屏加载当前页刷题记录并显示总条数；未携 examinationId 时整步跳过，列表与总数保持空数组/0。 （证据：`src/views/onlineTraining/exam/exerciseRecord.vue#L71-L88`, `src/api/training.js#L261-L263`）

## 四、用户核心交互流

### 导出刷题记录（`flow_export_records`）
- **触发入口**：`导出刷题记录` / `@click="exportExerciseRecords()"`（`src/views/onlineTraining/exam/exerciseRecord.vue#L8`）
- **前置条件**：按钮无可见/禁用守卫，页面渲染后即可点击；请求携带当前 this.examinationId 与 $getShId()，不携带分页参数（导出全部记录）
  1. 条件：无条件 → exportExerciseRecords() 组装 params = {examinationId: this.examinationId, shId: this.$getShId()}，调用 /admin/examination/exportExerciseRecords 获取导出文件地址。（`callId`: training__exerciseRecord__c002__exportExerciseRecords） → 结果：http.resFn 判定 errno === 0 后把响应 data 交给 then，即导出文件地址（运行期值），进入成功分支。 （`src/views/onlineTraining/exam/exerciseRecord.vue#L95-L101`, `src/api/training.js#L266-L268`, `src/plugins/axios.js#L264-L285`）
  2. 条件：仅在响应 res 为真值时 → window.open(res, '_blank') 在新窗口打开该下载地址完成导出。 → 结果：浏览器新标签页触发刷题记录文件下载；res 为空时什么也不做。 （`src/views/onlineTraining/exam/exerciseRecord.vue#L101-L103`）

### 分页切换与每页条数切换（`flow_pagination`）
- **触发入口**：`分页器（上一页/下一页/页码/每页条数）` / `@current-change="getList" / @size-change="search"`（`src/views/onlineTraining/exam/exerciseRecord.vue#L34-L38`）
- **前置条件**：已携 examinationId 进入并完成首屏加载
  1. 条件：仅在页码变化时（@current-change） → 直接以 sync 更新后的 this.page 调用 getList()，重新请求 /admin/examination/exerciseRecords（同一接口，params 携带新的 page）。 → 结果：表格刷新为对应页的刷题记录。 （`src/views/onlineTraining/exam/exerciseRecord.vue#L37`, `src/views/onlineTraining/exam/exerciseRecord.vue#L71-L88`）
  2. 条件：仅在每页条数变化时（@size-change） → search() 先把 this.page 重置为 1，再调用 getList()。 → 结果：页码回到第一页并按新 size 重新加载列表。 （`src/views/onlineTraining/exam/exerciseRecord.vue#L38`, `src/views/onlineTraining/exam/exerciseRecord.vue#L90-L93`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返 回` / `@click="returnParentPage()"`（`src/views/onlineTraining/exam/exerciseRecord.vue#L9`）
  1. 条件：无条件 → returnParentPage() 先调用 this.$closeTagView() 关闭当前页签，再执行 this.$router.go(-1) 返回上一页。 → 结果：关闭刷题记录页签并回退浏览器历史上一页（从在线考试 / 考试结果跳入时即来源列表页；直接打开本页时回到上一历史页）。 （`src/views/onlineTraining/exam/exerciseRecord.vue#L106-L109`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `training__exerciseRecord__c001__examinationExerciseRecords` | 初始化/加载 | `GET /admin/examination/exerciseRecords` | `4daf393e8cdda219dd39fbb12d420e02c50c191699f4279ee97a05c5355af730` | - | `src/views/onlineTraining/exam/exerciseRecord.vue#L80` |
| `training__exerciseRecord__c002__exportExerciseRecords` | 导出刷题记录 | `GET /admin/examination/exportExerciseRecords` | `5d57807981f7b38941786712c5db89d98233fb8b0eb15c127372209565295451` | - | `src/views/onlineTraining/exam/exerciseRecord.vue#L101` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `window_open` → `res`（参数：无，`src/views/onlineTraining/exam/exerciseRecord.vue#L102`）
  - `go` → `-1`（参数：无，`src/views/onlineTraining/exam/exerciseRecord.vue#L108`）

## 七、副作用与异常边界

- **[file_export]** `window.open(res, '_blank')`：「导出刷题记录」拿到 /admin/examination/exportExerciseRecords 返回的文件地址后，用 window.open 在新窗口下载刷题记录文件。（`src/views/onlineTraining/exam/exerciseRecord.vue#L101-L103`）
- **[route_navigation]** `router.go(-1)`：「返 回」调用 returnParentPage()：$closeTagView() 关闭页签后 $router.go(-1) 返回上一页。（`src/views/onlineTraining/exam/exerciseRecord.vue#L106-L109`）

- **边界/异常**：未携带 query.examinationId 直接进入本路由 → created 中 if (this.examinationId) 不成立，getList 不执行：list = []、total = 0、questionName 为空，表格为空且无任何错误提示。（`src/views/onlineTraining/exam/exerciseRecord.vue#L62-L67`, `src/views/onlineTraining/exam/exerciseRecord.vue#L52-L58`）
- **边界/异常**：/admin/examination/exerciseRecords 请求失败（catch 分支） → 业务失败（errno !== 0）时 http.resFn 先用 ELEMENT.Message warning 弹出 res.errmsg 再 reject；网络 / 非登录态的 HTTP 异常由 axios 响应拦截器先弹「后台不能连接，请检查网络或联系协会易系统管理员」再 reject（401/556 则走登录过期清理并跳转登录页）。页面 .catch 只把 this.tableLoading 置回 false，不弹自定义错误、不清空已有列表，页面保持上一次的数据或空表。（`src/views/onlineTraining/exam/exerciseRecord.vue#L85-L87`, `src/plugins/axios.js#L264-L285`, `src/plugins/axios.js#L177-L197`, `src/plugins/axios.js#L78-L128`）
- **边界/异常**：导出接口返回空值/falsy → if (res) window.open(...) 不成立，不打开新窗口，也不提示失败。（`src/views/onlineTraining/exam/exerciseRecord.vue#L101-L103`）
- **边界/异常**：导出请求本身异常（无 .catch 分支） → exportExerciseRecords() 经 http.resFn 包装：业务失败（errno !== 0）时先 warning 弹出 res.errmsg 再 reject，网络 / HTTP 异常由 axios 拦截器先弹提示后 reject（401/556 走登录过期清理）；但页面链式调用只写了 .then、没有 .catch，rejection 无人处理，产生未捕获的 Promise rejection（控制台报错），页面无本地提示或重试逻辑。（`src/views/onlineTraining/exam/exerciseRecord.vue#L95-L104`, `src/plugins/axios.js#L264-L285`）
- **边界/异常**：记录的 total 为 0 或缺失 → 正确率列按 total > 0 ? ... : 0 计算，展示 0%，不会出现 NaN 或 Infinity。（`src/views/onlineTraining/exam/exerciseRecord.vue#L27-L31`）
- **边界/异常**：列表接口返回体缺少 exerciseRecord / total 字段 → res = res || {} 后 list = res.exerciseRecord || []、total = res.total || 0，前端退化为空列表与 0 条总数，不抛异常。（`src/views/onlineTraining/exam/exerciseRecord.vue#L81-L83`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：导出接口返回的下载地址为运行期值（res 原样传给 window.open），无法静态确定下载域名与文件格式；页面没有导出进度或失败提示逻辑。（`src/views/onlineTraining/exam/exerciseRecord.vue#L101-L103`）
