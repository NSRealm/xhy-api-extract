# `/set/minaBoxCategory` — 设置管理 > 盒子小程序类型

- **`pageId`**：`set__minaBoxCategory` · **菜单域**：`set` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/set/homeIcon/minaBoxCategory.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3738-L3746`

## 一、页面概览

「盒子小程序类型」页（/set/minaBoxCategory）位于「设置管理 -> 盒子小程序类型」，是盒子小程序首页图标分类的维护页：顶部展示类别总数，中部表格列出类别名称与添加时间，顶部提供「添加类别」「返回」，行内提供「编辑」「删除」。左侧菜单显隐由后端权限接口下发的 res.path 动态重算，但不限制已登录管理员通过 URL 直达。首屏 created 即调用 /admin/homeIcon/boxCategory/list 拉取全部类别；新增与编辑共用同一个弹窗，由 (this.formData.id ? minaBoxCategoryUpdate : minaBoxCategoryCreate) 三元表达式分流，删除则以 deleted=1 复用 /admin/homeIcon/boxCategory/update 做逻辑删除。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「设置管理 -> 盒子小程序类型」进入 /set/minaBoxCategory（静态路由表声明了 hidden: true，实际显隐由后端下发的菜单路径决定）；源码中的业务入口是「盒子配置」页 src/views/set/homeIcon/minaBox.vue 的「设置类型」按钮（顶部栏与新增/编辑小程序弹窗的「小程序类别」表单项内各一个，均调用 goBoxType() 执行 this.$router.push('/set/minaBoxCategory')，不带 query）；也可由已登录管理员直接输入 URL 访问。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/set/minaBoxCategory`） · 静态隐藏：`True`
- 静态路由表在 asyncRouterMap 内声明了 meta.hidden: true，但没有配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内（hardcodedHiddenOverrides 为空）
- 运行时由 permission.js 第 42–44 行重算 child.meta.hidden：本路由 meta.adminPerm 为空，因此走 !checkPathExistence(role, route[i].path, path) 分支，即按后端返回的 res.path 是否包含 /set/minaBoxCategory 计算——后端下发该路径时左侧菜单显示，未下发时隐藏（静态 hidden: true 会被这行覆盖）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 的 whiteList（仅 /printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）内，requiresLogin 为真：缺少 shId / adminId / Authorization 时 beforeEach 直接 next 到 /login
- 登录并拿到 backend 下发的路由后，getAddRoute 计算 hidden 完毕即 router.addRoutes 全量注册动态路由；beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截（本路由无 meta.adminPerm、无物理路由裁剪），后端菜单是否下发该路径只影响左侧菜单显隐，不构成对 URL 直达的拦截

### 2.3 页内控件门控（`uiElementGuards`）
- 模板无 v-if / v-show / :disabled 条件守卫（inlineTemplateGuards 为空）：「添加类别」「返回」与每行「编辑」「删除」对所有进入页面的管理员恒显示
- 新增与编辑复用同一个 el-dialog，显隐由 :visible.sync="vis" 控制，标题取 data 里的 tit（「添加类别」/「编辑类别」），且 :close-on-click-modal="false" 表示点击遮罩不会关闭弹窗
- 类别名称输入框受 maxlength="200" 限制；「确 定」「删除」均未设 :disabled，submit() / del() 内部也没有请求进行中防护，重复点击会重复发包

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 4 处前端调用点全部命中后端契约（对应 3 条去重后端路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 钩子直接调用 this.getList()：以 {shId: this.$getShId()} 为参请求 minaBoxCategoryList（GET /admin/homeIcon/boxCategory/list），取回 res.data 作为列表；本页 created 内只有这一个请求，无其他并发初始化调用。（覆盖 `callId`: set__minaBoxCategory__c001__minaBoxCategoryList）；结果：res.errno !== 0 时提示 res.errmsg 且不覆盖 this.list / total（首屏失败时表格为空、顶部「总数：0」）；成功时 this.list = res.data || []，顶部「总数：」取 this.list.length，表格渲染类别名称与添加时间。 （证据：`src/views/set/homeIcon/minaBoxCategory.vue#L58-L60`, `src/views/set/homeIcon/minaBoxCategory.vue#L79-L85`）

## 四、用户核心交互流

### 添加盒子小程序类别（`flow_add_category`）
- **触发入口**：`添加类别` / `@click="add"`（`src/views/set/homeIcon/minaBoxCategory.vue#L6`, `src/views/set/homeIcon/minaBoxCategory.vue#L87-L93`）
- **前置条件**：「添加类别」按钮无 v-if / :disabled 守卫，进入页面即可点击；弹窗内类别名称输入框无必填校验规则（formValidationRules 为空），空名称同样可以提交
  1. 条件：无条件 → 调用 add()：把 tit 置为「添加类别」、vis 置为 true 打开弹窗，并把 formData 重置为 {categoryName: ''}（不含 id，使后续提交走新增分支）。 → 结果：弹窗以新增模式打开，类别名称输入框被清空。 （`src/views/set/homeIcon/minaBoxCategory.vue#L6`, `src/views/set/homeIcon/minaBoxCategory.vue#L23-L33`, `src/views/set/homeIcon/minaBoxCategory.vue#L87-L93`）
  2. 条件：无条件（填写类别名称后点击「确 定」） → 调用 submit()：params 先取 {shId: this.$getShId()}，再用 Object.assign 合并 this.formData；此时 formData.id 为 undefined，三元表达式 (this.formData.id ? minaBoxCategoryUpdate : minaBoxCategoryCreate) 取新增分支，调用 minaBoxCategoryCreate(JSON.stringify(params))，以 JSON 体 POST /admin/homeIcon/boxCategory/create。（`callId`: set__minaBoxCategory__c002__minaBoxCategoryCreate） → 结果：按 res.errno 提示 res.errmsg：成功时关闭弹窗并刷新列表，失败时仅 warning 提示且弹窗保持打开。 （`src/views/set/homeIcon/minaBoxCategory.vue#L106-L118`, `src/api/homeIcon.js#L35`）
  3. 条件：仅在 res.errno === 0 时 → 关闭弹窗（this.vis = false）并再次调用 getList()，重新请求 minaBoxCategoryList（GET /admin/homeIcon/boxCategory/list）刷新表格与顶部总数。（`callId`: set__minaBoxCategory__c001__minaBoxCategoryList） → 结果：列表与「总数」呈现新增后的最新数据（新增接口自身不回写列表，完全依赖这次重查）。 （`src/views/set/homeIcon/minaBoxCategory.vue#L113-L116`, `src/views/set/homeIcon/minaBoxCategory.vue#L79-L85`）

### 编辑类别名称（`flow_edit_category`）
- **触发入口**：`编辑` / `@click.stop="update(scope.row)"`（`src/views/set/homeIcon/minaBoxCategory.vue#L17`, `src/views/set/homeIcon/minaBoxCategory.vue#L95-L104`）
- **前置条件**：行内「编辑」按钮无 v-if / :disabled 守卫，每行恒显示；@click.stop 阻止事件冒泡到行选中；update(row) 内部前置校验 if (!row.id) return：行数据没有 id 时静默返回，不打开弹窗
  1. 条件：无条件（row.id 存在时） → 调用 update(row)：校验通过后把 tit 置为「编辑类别」，formData 赋为 {id: row.id, categoryName: row.categoryName}（携带 id 决定提交分支），vis 置 true 打开弹窗。 → 结果：弹窗以编辑模式打开，并回填当前行的类别名称。 （`src/views/set/homeIcon/minaBoxCategory.vue#L17`, `src/views/set/homeIcon/minaBoxCategory.vue#L95-L104`）
  2. 条件：无条件（修改名称后点击「确 定」） → 调用 submit()，此时 formData.id 为真值，三元表达式取 minaBoxCategoryUpdate 分支，调用 minaBoxCategoryUpdate(JSON.stringify(params)) 以 JSON 体 POST /admin/homeIcon/boxCategory/update 提交修改（与「删除」共用同一个 api 导出：本步骤是 submit 的编辑分支调用点，del() 的逻辑删除是另一个调用点；契约按 del 只登记了一条 callId，故编辑分支不重复计入）。（`callId`: set__minaBoxCategory__c003__minaBoxCategoryUpdate） → 结果：按 res.errno 提示 res.errmsg：成功时关闭弹窗并刷新列表，失败时仅 warning 提示且弹窗保持打开。 （`src/views/set/homeIcon/minaBoxCategory.vue#L106-L118`, `src/api/homeIcon.js#L40`）
  3. 条件：仅在 res.errno === 0 时 → 关闭弹窗（this.vis = false）并调用 getList() 重新请求 minaBoxCategoryList（GET /admin/homeIcon/boxCategory/list），刷新表格与总数。（`callId`: set__minaBoxCategory__c001__minaBoxCategoryList） → 结果：列表呈现修改后的类别名称。 （`src/views/set/homeIcon/minaBoxCategory.vue#L113-L116`）

### 删除类别（逻辑删除 deleted=1）（`flow_delete_category`）
- **触发入口**：`删除` / `@click.stop="del(scope.row)"`（`src/views/set/homeIcon/minaBoxCategory.vue#L18`, `src/views/set/homeIcon/minaBoxCategory.vue#L120-L134`）
- **前置条件**：行内「删除」按钮无 v-if / :disabled 守卫，每行恒显示；必须先在 this.$confirm('确定要删除该类别吗？删除后关联数据会丢失且不可恢复，请谨慎操作！', '提示', {type: 'warning'}) 中确认；点击「取消」则 .then 不执行、不发起请求
  1. 条件：仅在 $confirm 被确认后 → 拼装 params = {shId: this.$getShId(), id: row.id, deleted: 1}，调用 minaBoxCategoryUpdate(JSON.stringify(params)) 以 JSON 体 POST /admin/homeIcon/boxCategory/update 提交逻辑删除（deleted=1）。（`callId`: set__minaBoxCategory__c004__minaBoxCategoryUpdate） → 结果：按 res.errno 提示 res.errmsg：成功为 success，失败为 warning，页面不做乐观删除（行不会先行移除）。 （`src/views/set/homeIcon/minaBoxCategory.vue#L120-L132`）
  2. 条件：仅在 res.errno === 0 时（源码 res.errno === 0 && this.getList()） → 调用 getList() 重新请求 minaBoxCategoryList（GET /admin/homeIcon/boxCategory/list）刷新表格与总数。（`callId`: set__minaBoxCategory__c001__minaBoxCategoryList） → 结果：被删除的类别从列表消失，顶部「总数」同步减少。 （`src/views/set/homeIcon/minaBoxCategory.vue#L131`, `src/views/set/homeIcon/minaBoxCategory.vue#L79-L85`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/set/homeIcon/minaBoxCategory.vue#L7`, `src/views/set/homeIcon/minaBoxCategory.vue#L136-L139`）
  1. 条件：无条件 → 调用 returnBack()：先执行 this.$closeTagView() 关闭当前路由对应的标签页，再执行 this.$router.go(-1) 返回/回退到进入本页前的上一页。 → 结果：页面回退到上一页路由（典型来源是「盒子配置」页 /set/minaBox，其「设置类型」按钮 goBoxType 进入本页），本页标签被关闭。 （`src/views/set/homeIcon/minaBoxCategory.vue#L7`, `src/views/set/homeIcon/minaBoxCategory.vue#L136-L139`, `src/views/set/homeIcon/minaBox.vue#L186-L190`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `set__minaBoxCategory__c001__minaBoxCategoryList` | 初始化/加载 | `GET /admin/homeIcon/boxCategory/list` | `0e1afe1908543cf1f35710aa476aa9a43a6a78a70cbc7824116d7805bd89edb5` | - | `src/views/set/homeIcon/minaBoxCategory.vue#L80` |
| `set__minaBoxCategory__c002__minaBoxCategoryCreate` | 确 定 | `POST /admin/homeIcon/boxCategory/create` | `bacdeaa9c3d0e7e512a7bfd4ff3ea3b8911d2bcad156a98993ab54e863cc757b` | else of if (this.formData.id) | `src/views/set/homeIcon/minaBoxCategory.vue#L111` |
| `set__minaBoxCategory__c003__minaBoxCategoryUpdate` | 确 定 | `POST /admin/homeIcon/boxCategory/update` | `a65dfbeaf80e55074135b9cd34e05d35d660766e1d07a667d6d783d2096c6821` | if (this.formData.id) | `src/views/set/homeIcon/minaBoxCategory.vue#L111` |
| `set__minaBoxCategory__c004__minaBoxCategoryUpdate` | 删除 | `POST /admin/homeIcon/boxCategory/update` | `a65dfbeaf80e55074135b9cd34e05d35d660766e1d07a667d6d783d2096c6821` | - | `src/views/set/homeIcon/minaBoxCategory.vue#L129` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/set/homeIcon/minaBoxCategory.vue#L138`）

## 七、副作用与异常边界

- **[route_navigation]** `this.$router.go(-1)（返回/回退上一页）`：「返回」按钮触发 returnBack()：先 this.$closeTagView() 关闭当前标签，再 this.$router.go(-1) 回退一页。（`src/views/set/homeIcon/minaBoxCategory.vue#L136-L139`）
- **[other]** `el-dialog(新增/编辑类别弹窗)`：新增与编辑复用同一个 el-dialog（:visible.sync="vis"、:close-on-click-modal="false"），标题随 data tit 在「添加类别」与「编辑类别」间切换；「取 消」按钮 @click="vis = false" 只关闭弹窗，不清理 formData。（`src/views/set/homeIcon/minaBoxCategory.vue#L23-L33`, `src/views/set/homeIcon/minaBoxCategory.vue#L87-L104`）

- **边界/异常**：GET /admin/homeIcon/boxCategory/list 返回 res.errno !== 0 → getList 直接 return this.$message.warning(res.errmsg)，不执行 this.list = res.data || [] 与 total 赋值；首屏失败时表格为空、顶部「总数：0」，若是刷新阶段失败则保留上一次的列表数据。（`src/views/set/homeIcon/minaBoxCategory.vue#L79-L85`）
- **边界/异常**：行数据缺少 id（update(row) 中 !row.id 为真） → 静默 return，不打开弹窗、不赋值 formData，也没有任何提示。（`src/views/set/homeIcon/minaBoxCategory.vue#L95-L96`）
- **边界/异常**：新增或编辑提交后 res.errno !== 0 → 仅 this.$message.warning(res.errmsg)，vis 保持 true（弹窗不关闭），也不调用 getList 刷新。（`src/views/set/homeIcon/minaBoxCategory.vue#L111-L117`）
- **边界/异常**：删除二次确认弹窗点击「取消」（$confirm 未 resolve） → 不进入 .then 分支，不发起 /admin/homeIcon/boxCategory/update，列表与总数保持不变；该 $confirm 链未挂 .catch，取消时 Promise 以 'cancel' reject 且无人处理（控制台出现未处理的 Promise rejection）。（`src/views/set/homeIcon/minaBoxCategory.vue#L121-L134`）
- **边界/异常**：快速重复点击「确 定」（submit() 无请求进行中防护、按钮无 :disabled） → 会并发发起多次 /admin/homeIcon/boxCategory/create 或 /admin/homeIcon/boxCategory/update，成功分支各自关闭弹窗并各触发一次 getList，可能产生重复类别记录。（`src/views/set/homeIcon/minaBoxCategory.vue#L31`, `src/views/set/homeIcon/minaBoxCategory.vue#L106-L118`）
- **边界/异常**：computed showJobName（按 '/' 拆分并拼接分支名的格式化函数） → 模板未绑定该 computed：全模板无任何位置引用 showJobName，属死代码、不可达、无入口（组件 name 也仍为 'industry' 而非路由名 minaBoxCategory）。（`src/views/set/homeIcon/minaBoxCategory.vue#L62-L76`, `src/views/set/homeIcon/minaBoxCategory.vue#L11-L21`）
- **边界/异常**：GET/POST 请求在网络或 HTTP 层失败（http 封装的 Promise reject） → 全局 axios 响应拦截器先弹出「后台不能连接，请检查网络或联系协会易系统管理员」错误提示；页面 .then 中的 res.errno 分支不会执行，且本页各调用链均未挂 .catch，rejection 未被页面捕获（控制台出现未处理的 Promise rejection），列表与弹窗状态保持原样。（`src/plugins/axios.js#L177-L195`, `src/views/set/homeIcon/minaBoxCategory.vue#L79-L85`, `src/views/set/homeIcon/minaBoxCategory.vue#L106-L118`）

## 八、待核实项与不确定性

- 无显式不确定项。
