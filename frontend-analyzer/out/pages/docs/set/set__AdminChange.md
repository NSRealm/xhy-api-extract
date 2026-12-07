# `/set/AdminChange` — 设置管理 > 账号编辑

- **`pageId`**：`set__AdminChange` · **菜单域**：`set` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/set/admin/adminChange.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3812-L3820`

## 一、页面概览

「账号编辑」页（/set/AdminChange?id=管理员ID）位于「设置管理」域，是协会后台管理员的单账号表单页：不带 id 时是新增态（主按钮显示「添 加」），带 id 时 created 先 GET /admin/chamber_admin/{id}/detail 回填表单（主按钮变「修 改」），提交时按有无 id 分别走 POST /admin/chamber_admin/add 与 POST /admin/chamber_admin/update，成功后关闭当前标签页并跳转到历史遗留的 /set/Admin?adminId= 路径（该路径在当前路由表中未注册）。表单包含账号名称、所属分支机构（仅 haveBranch 为真时显示）、手机号码、修改密码（强度校验）、入会申请短信与会员缴费短信两个开关。路由静态声明 meta.hidden，菜单显隐由后端 res.path 重算；本页 4 个业务接口在契约中均未匹配到后端路由，故不做后端鉴权层断言。

## 二、四层权限与入口约束

- **访问入口**：静态路由 /set/AdminChange 声明了 meta.hidden: true，且在 src 全量源码中未发现任何 push 到该路径的调用（旧版账号列表入口已被 /set/adminList 的页内弹窗编辑取代），实际只能由已登录用户直接输入 /set/AdminChange URL（带 id 为修改态、不带为新增态）或通过浏览器历史/书签进入；若后端 res.path 恰好下发该路径，左侧菜单也会出现该项（只影响菜单显隐，不影响直达）。
- **URL 参数**：id=管理员 ID（created 第 97 行 this.id = this.$route.query.id）；有值时进入修改态并先拉详情，无值时进入新增态

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/set/AdminChange`） · 静态隐藏：`True`
- 静态路由表为该子路由声明了 meta.hidden: true（staticHidden: true），另有 meta.title: '账号编辑'，未配置 meta.adminPerm
- 左侧导航显隐由 permission.js 第 42–44 行运行时重算：本路由无 meta.adminPerm，故 child.meta.hidden = !checkPathExistence(role, '/set', '/set/AdminChange')，静态 hidden 会被该赋值覆盖——后端 res.path 返回该路径时左侧菜单显示、未返回时隐藏（只决定左侧导航，不影响路由注册与直达）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 的 whiteList 名单内（第 158 行 whiteList.includes(to.path) 的放行分支对它不成立）：未取到 shId / adminId / Authorization 时统一 next({path: '/login'})，即必须登录后才能访问
- 登录后 loadChamberRoutes 把 asyncRouterMap 全量 addRoutes 注册，beforeEach 第 170–178 行只按登录态与 to.matched[].meta.adminPerm 拦截直达；本路由无 meta.adminPerm、无 proRouter 物理裁剪，后端菜单路径不参与 URL 直达拦截

### 2.3 页内控件门控（`uiElementGuards`）
- 主按钮文案与态由 id 决定：{{ id ? '修 改' : '添 加' }}，并绑定 :loading="loading"（提交期间禁用重复点击）
- 「所属」分支机构下拉仅在 haveBranch 为真时渲染（v-if="haveBranch"，haveBranch 取自 localStorage 的 haveBranch * 1，见 mixin），clearable，占位「分支机构(默认本会)」
- 「返 回」按钮无条件渲染，固定以 returnParentPage(0) 退出
- 模板中「管理角色」多选下拉整段被注释（v-if="!form.branchId" + v-if="roleList.length" 的那段），当前不渲染任何角色选择控件
- 入会申请短信 / 会员缴费短信两个 el-switch 均为 :active-value="1" / :inactive-value="0"，文案「接收短信 / 不接收短信」
- 「修改密码」输入框 clearable，占位「请输入新密码,为空将不会修改」；账号名称 maxlength=20、手机号码 maxlength=11

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：本页存在 4 处前端接口调用，但均未匹配到后端契约路由，暂无法基于后端契约断言服务端鉴权策略。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 先执行 this.id = this.$route.query.id（第 97 行）确定新增/修改模式，再执行 this.id && this.getDetail()——短路求值，只有 id 非空时才进入第二步请求；模板主按钮文案同步在「添 加」「修 改」之间切换。；结果：有 id 进入修改态、无 id 进入新增态，表单初始值为 data() 中的空串/0（roles 为空数组、roleList 为空数组）。 （证据：`src/views/set/admin/adminChange.vue#L60`, `src/views/set/admin/adminChange.vue#L96-L100`）
2. **[created]** 条件：仅在 this.id 存在时（`this.id && this.getDetail()` 为真） → getDetail 调 `let res = await adminDetail(this.id)` 即 GET /admin/chamber_admin/{id}/detail；把返回 data 按 this.form 既有 key 逐个回填（`this.form[key] = res[key] === 0 ? res[key] : (res[key] || '')`），this.roles = res.roles ? res.roles.split(',') : ['1']，form.branchId 兜底为 ''；整个过程在 try/catch 中，但不检查 res.errno：HTTP/网络层失败时全局 axios 响应拦截器先弹「后台不能连接，请检查网络或联系协会易系统管理员」再 reject，异常被空 catch 吞掉、页面无额外提示；业务 errno !== 0 则完全不判断（只取 res.data；errno 401/556/496 仍由全局响应拦截器统一处理登录过期/升级提示）。（覆盖 `callId`: set__AdminChange__c001__adminDetail）；结果：表单回填该管理员的账号名称、手机号、分支机构、两个短信开关等；无 id 时完全不发请求。 （证据：`src/views/set/admin/adminChange.vue#L103-L115`）
3. **[created]** 条件：不发起：created 中的 `// this.adminRoleList()` 已被注释（第 99 行），模板也没有任何事件绑定到该方法，属不可达死代码 → 登记 adminRoleList() 方法体本会发起的查询：它会调用 src/api/admin.js#adminRoleList 请求 GET /admin/roleResource/roleList，errno !== 0 时 warning(res.errmsg)，否则写入 this.roleList；由于方法无入口，该请求在本页永不发起。（覆盖 `callId`: set__AdminChange__c002__adminRoleList）；结果：roleList 恒为空数组，模板中依赖它的角色下拉已整段注释、不渲染；首屏实际请求数为「有 id ? 1 : 0」。 （证据：`src/views/set/admin/adminChange.vue#L16-L23`, `src/views/set/admin/adminChange.vue#L96-L100`, `src/views/set/admin/adminChange.vue#L117-L122`）

## 四、用户核心交互流

### 添加或修改管理员账号（`flow_save_admin`）
- **触发入口**：`{{ id ? '修 改' : '添 加' }}` / `@click="save()"`（`src/views/set/admin/adminChange.vue#L59-L62`）
- **前置条件**：「修改密码」非空时必须匹配 /^(?=.*[0-9].*)(?=.*[A-Z].*)(?=.*[a-z].*).{8,}$/，否则提示「密码必须包含数字，大写字母，小写字母三种组合，且不少于8位！」且不提交；提交期间 loading = true，按钮进入 loading 态
  1. 条件：无条件 → save() 组装参数：const params = Object.assign({}, this.form, {shId: this.$getShId(), roles: this.roles.join(',') || '1'})；若 params.branchId 有值则把 params.roles = ''（分支机构管理员不带角色），否则 delete params.branchId。 → 结果：得到待提交参数：所属与角色二者互斥（选了分支机构就清空 roles，不选分支机构就不传 branchId）。 （`src/views/set/admin/adminChange.vue#L124-L135`）
  2. 条件：仅在 params.newPassword 非空时 → 用正则 /^(?=.*[0-9].*)(?=.*[A-Z].*)(?=.*[a-z].*).{8,}$/ 校验新密码，不通过则 return this.$message.warning('密码必须包含数字，大写字母，小写字母三种组合，且不少于8位！')。 → 结果：弱密码被拦在提交前，不发任何请求；密码为空表示不修改密码。 （`src/views/set/admin/adminChange.vue#L137-L141`）
  3. 条件：无条件 → this.loading = true 后按模式分流：this.id 为真则 params.id = this.id 并调用 this.update(params)，否则调用 this.add(params)。 → 结果：请求发出，按钮进入 loading 态。 （`src/views/set/admin/adminChange.vue#L143-L149`）
  4. 条件：仅在 this.id 存在时（修改态） → update(params)：调用 updateAdmin(params) 即 POST /admin/chamber_admin/update，按 res.errno 弹 success / warning(res.errmsg)，errno === 0 时再调 this.returnParentPage(0) 退出；无论成功失败都把 loading 置回 false（catch 同样复位）。（`callId`: set__AdminChange__c003__updateAdmin） → 结果：修改成功提示 res.errmsg 并关闭标签页、跳转到历史遗留的 /set/Admin?adminId=0 路径（该路径未注册、没有对应列表组件承载）；业务失败只提示不跳转。 （`src/views/set/admin/adminChange.vue#L152-L162`）
  5. 条件：仅在 this.id 为空时（新增态） → add(params)：先 params.password = params.newPassword，再调用 addAdmin(params) 即 POST /admin/chamber_admin/add（请求字段含 password），按 res.errno 弹 success / warning(res.errmsg)，errno === 0 时 this.returnParentPage(res.data) 把新管理员 ID 带回列表；catch 中只复位 loading。（`callId`: set__AdminChange__c004__addAdmin） → 结果：新增成功提示 res.errmsg 并以 res.data（新账号 ID）调 returnParentPage，跳转到 /set/Admin?adminId={新账号ID}（该路径未注册、没有对应列表组件承载）；业务失败只提示不跳转。 （`src/views/set/admin/adminChange.vue#L164-L176`）

### 放弃编辑并跳转历史遗留的 /set/Admin 路径（`flow_return_parent`）
- **触发入口**：`返 回` / `@click="returnParentPage(0)"`（`src/views/set/admin/adminChange.vue#L61`）
- **前置条件**：无条件（不校验表单是否有改动、也无二次确认）
  1. 条件：无条件 → returnParentPage(0)：先 this.$closeTagView() 关闭当前标签页（commit SET_NEED_REFRESH 并 dispatch delVisitedViews），再 this.$router.push({path: '/set/Admin?adminId=' + adminId})（此处 adminId = 0）。 → 结果：当前「账号编辑」标签页被关闭并尝试跳转到 /set/Admin?adminId=0；该路径在已注册路由表中并不存在（账号列表实际是 /set/adminList），属历史遗留路径。 （`src/views/set/admin/adminChange.vue#L178-L183`, `src/common/index.js#L250-L260`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `set__AdminChange__c001__adminDetail` | 初始化/加载 | `GET /admin/chamber_admin/{*}/detail` | `UNMATCHED_FRONTEND_ONLY` | - | `src/views/set/admin/adminChange.vue#L105` |
| `set__AdminChange__c002__adminRoleList` | adminRoleList | `GET /admin/roleResource/roleList` | `UNMATCHED_FRONTEND_ONLY` | - | `src/views/set/admin/adminChange.vue#L118` |
| `set__AdminChange__c003__updateAdmin` | update | `POST /admin/chamber_admin/update` | `UNMATCHED_FRONTEND_ONLY` | - | `src/views/set/admin/adminChange.vue#L153` |
| `set__AdminChange__c004__addAdmin` | add | `POST /admin/chamber_admin/add` | `UNMATCHED_FRONTEND_ONLY` | - | `src/views/set/admin/adminChange.vue#L167` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `set__AdminChange__c001__adminDetail` | `data.roles` | `roles` | 是 | - | `src/views/set/admin/adminChange.vue#L110` |
| `set__AdminChange__c001__adminDetail` | `data.roles.split` | `roles.split` | 是 | - | `src/views/set/admin/adminChange.vue#L110` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `"/set/Admin?adminId=" + adminId`（参数：无，`src/views/set/admin/adminChange.vue#L180-L182`）

## 七、副作用与异常边界

- **[api_mutation]** `/admin/chamber_admin/add 与 /admin/chamber_admin/update`：提交按有无 id 分走 addAdmin（POST，附 password = newPassword）或 updateAdmin（POST，附 id），是本页唯一的写操作。（`src/views/set/admin/adminChange.vue#L152-L176`）
- **[route_navigation]** `/set/Admin?adminId=`：保存成功（update 用 0、add 用 res.data）与点击「返 回」都调用 returnParentPage，先 $closeTagView() 再 $router.push({path: "/set/Admin?adminId=" + adminId})；该路径未在 router 中注册。（`src/views/set/admin/adminChange.vue#L156`, `src/views/set/admin/adminChange.vue#L170`, `src/views/set/admin/adminChange.vue#L178-L183`）
- **[vuex_write]** `Vuex:tagsView（SET_NEED_REFRESH / delVisitedViews）`：returnParentPage 第一步调用全局方法 $closeTagView（src/common/index.js#L250-L260）：commit SET_NEED_REFRESH 并 dispatch delVisitedViews 关闭当前标签页。（`src/views/set/admin/adminChange.vue#L179`, `src/common/index.js#L250-L260`）

- **边界/异常**：直接访问 /set/AdminChange 而未带 id query → this.id 为 undefined（$route.query.id 不存在），`this.id && this.getDetail()` 短路、不发详情请求，表单为空白新增态，主按钮显示「添 加」，此时点击提交走 addAdmin。（`src/views/set/admin/adminChange.vue#L60`, `src/views/set/admin/adminChange.vue#L96-L100`）
- **边界/异常**：方法 adminRoleList 及其调用链 → created 中 `// this.adminRoleList()` 已注释、模板也未绑定该方法，方法无入口不可达（死代码）：GET /admin/roleResource/roleList 实际永不发起，roleList 恒为 []，模板里依赖它渲染的管理角色下拉整段被注释也不显示。（`src/views/set/admin/adminChange.vue#L16-L23`, `src/views/set/admin/adminChange.vue#L99`, `src/views/set/admin/adminChange.vue#L117-L122`）
- **边界/异常**：新密码不满足「数字 + 大写字母 + 小写字母 + 不少于 8 位」 → 直接 warning 提示并不提交，updateAdmin / addAdmin 均不发起，loading 也不会被置为 true。（`src/views/set/admin/adminChange.vue#L137-L141`）
- **边界/异常**：选择了分支机构（form.branchId 有值） → params.roles 被强制置为 ''（分支机构管理员不带角色）；反之未选分支机构时 params.branchId 会被 delete，角色使用 roles.join(',') || '1'。（`src/views/set/admin/adminChange.vue#L130-L134`）
- **边界/异常**：GET /admin/chamber_admin/{id}/detail 失败（业务 errno !== 0 或 HTTP/网络异常） → 业务 errno !== 0 时页面完全不检查 errno，res.data 为空则表单保持 data() 初始值（账号名/手机号空串、两个短信开关为 0），页面无提示；HTTP/网络层失败时全局 axios 响应拦截器先弹「后台不能连接，请检查网络或联系协会易系统管理员」再 reject，getDetail 的空 catch (err) {} 吞掉异常，页面同样不提示。（`src/views/set/admin/adminChange.vue#L103-L115`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：updateAdmin / addAdmin 请求在 HTTP/网络层失败（非业务 errno 失败） → 全局 axios 响应拦截器先弹「后台不能连接，请检查网络或联系协会易系统管理员」再 reject；update / add 的 .catch(_ => { this.loading = false; }) 只复位 loading，不弹 res.errmsg、不跳转，表单内容保留，页内没有其它失败提示。（`src/views/set/admin/adminChange.vue#L159-L161`, `src/views/set/admin/adminChange.vue#L173-L175`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：保存成功或点击「返 回」后的回退目标 /set/Admin?adminId=N → 该路径在路由表中不存在（账号列表路由实为 /set/adminList，且 legacyCommonPaths 也未把它列为兼容别名），属历史遗留路径，跳转后没有对应列表组件承载。（`src/views/set/admin/adminChange.vue#L178-L183`, `src/router/index.js#L3795-L3797`, `src/utils/commonMenu.js#L1-L6`）

## 八、待核实项与不确定性

- **[other]**（`refId=None`）：本页 4 个接口（adminDetail / adminRoleList / updateAdmin / addAdmin）在页面契约中均为 UNMATCHED_FRONTEND_ONLY，未匹配到后端 v1 路由，因此 backendAuthSummary 置 null：无法从本页切片确认它们的具体服务与鉴权档位，请求层面仍由全局 Axios 封装统一注入 Authorization: Bearer <token> 请求头、在 data / params 中补 shId / branchId，并附加 sign / signTimeStamp 的 MD5 签名头。（`src/views/set/admin/adminChange.vue#L68`, `src/plugins/axios.js#L46-L76`）
- **[runtime_dependent]**（`refId=None`）：「所属」分支机构下拉的数据源 branchListMixin 与显隐开关 haveBranch 均来自 src/common/mixin.js（haveBranch = getLocal('haveBranch') * 1，branchListMixin 走 mapGetters），其取值取决于当前协会是否开通分支机构与本地存储，页面内无法静态确定。（`src/common/mixin.js#L25-L26`, `src/common/mixin.js#L287`）
