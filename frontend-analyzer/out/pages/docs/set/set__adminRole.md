# `/set/adminRole` — 设置管理 > 管理角色

- **`pageId`**：`set__adminRole` · **菜单域**：`set` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/set/adminRole.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3822-L3829`

## 一、页面概览

「管理角色」页（/set/adminRole）位于「设置管理 -> 管理角色」，把角色-资源授权关系渲染成一张矩阵表：行为资源模块（/admin/roleResource/resources），列为角色（/admin/roleResource/roleList），格子是否出现「可使用」复选框由该角色已授权资源码（/admin/roleResource/roleResources）决定。页面无共享组件、无抽屉、无跨页跳转，唯一初始化为 created → getList 的 Promise.all 并发拉取 + 串行回填授权数据。左侧菜单显隐由后端 res.path 是否下发 /set/adminRole 决定，但本路由无 meta.adminPerm，登录后可直接通过 URL 访问。当前模板的保存/取消按钮与调用 changeBox 的格子遮罩均被注释，现存的格子遮罩只绑定空处理器且叠在「可使用」复选框之上，save/restore/changeBox 均无入口、鼠标点不出任何勾选变化，页面实质退化为只看不改的授权总览。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「设置管理 -> 管理角色」进入 /set/adminRole；父级路由 /set（name=set，meta.title「设置管理」）承载左侧框架。也需注意本页与「设置管理 -> 管理账号」页的跳转目标 /set/manageRole 是另一条独立路由（name=manageRole），二者标题同为「管理角色」但组件不同。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/set/adminRole`） · 静态隐藏：`False`
- 路由静态声明于 asyncRouterMap，未设 hidden、未设 meta.adminPerm（src/router/index.js#L3822-L3829）
- 左侧菜单显隐由 permission.js 第 42-44 行在 ChamberDetail 返回后重算：meta.adminPerm 为空时按 !checkPathExistence(role, '/set', '/set/adminRole') 赋值 child.meta.hidden —— 后端菜单数据含 /set/adminRole 时左侧显示，未含时隐藏（仅影响左侧导航，不影响路由注册）
- 父级 /set 的 meta.hidden 由子菜单是否全部隐藏汇总得出（permission.js 第 45-49 行）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 第 135 行的 whiteList（['/printf','/certAutoForNode','/member-view-iframe','/audit-user-iframe','/subFormList']）内；缺少 shId / adminId / authorization 任一凭证时会被重定向到 /login（permission.js#L158-L168）
- 登录后 router.addRoutes 全量注册异步路由；beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截地址栏直达，本路由无 adminPerm 级别限制，登录用户可直接输入 /set/adminRole 访问
- proRouter 物理裁剪依赖 productNot 黑名单（当前为空数组）且只作用于会员诚信路由，不裁剪本路由（permission.js#L11-L28）

### 2.3 页内控件门控（`uiElementGuards`）
- 表格「模块\角色」首列：slot-scope 内 v-for="(resourceName, resourceCode) in scope.row" 逐项渲染 span，行数据来自 resourcesList，未设任何权限判定
- 角色列：外层 template v-for="item in roleList" 与内层 el-table-column v-for="(roleName, roleCode) in item" 双重循环动态生成，列数与表头文案完全由接口返回的角色对象键值决定
- 格子「可使用」复选框：v-if="getResourceCode(roleCode).includes(resourceCode)" 成立才渲染；v-model 绑定的是 data 中唯一的 changeVal 布尔值（非行级状态），勾选不会写回 values
- 每个格子还覆盖一层绝对定位 div（position:absolute、z-index:10、width/height 均为 100%），它叠在「可使用」复选框之上，生效的点击绑定是 @click="_ => {}"（空处理器），鼠标点击整格（含复选框与文字）都被它拦截、不产生任何行为；原用于增删授权码的 @click="changeBox(roleCode, key)" 已随 L19-L21 的注释块失效
- 「保存」「取消」按钮所在 div（L31-L34）整段被注释，页面上不存在保存/取消入口

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：本页存在 4 处前端接口调用，但均未匹配到后端契约路由，暂无法基于后端契约断言服务端鉴权策略。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 唯一动作是 this.getList()；getList 内 Promise.all([resources(), adminRoleList()]) 同时发起 /admin/roleResource/resources 与 /admin/roleResource/roleList，errno 任一非 0 时先 this.$message.warning(res.errmsg) 再 return；两者都成功后写入 resourcesList（行资源）与 roleList（角色列），并在 then 末尾串行调用 getRoleResource()。（覆盖 `callId`: set__adminRole__c002__resources, set__adminRole__c001__adminRoleList）；结果：矩阵的行集合与列集合就绪；两个请求按源码顺序同步发起、无 await 阻塞、异步并发完成，随后才进入下一步的串行依赖。 （证据：`src/views/set/adminRole.vue#L59-L61`, `src/views/set/adminRole.vue#L64-L74`）
2. **[created]** 条件：仅在 resources() 与 adminRoleList() 两个请求都成功返回（Promise.all 的 then 回调执行到 getRoleResource()）时 → getRoleResource() 以 {shId: this.$getShId()} 请求 /admin/roleResource/roleResources；errno 非 0 时 warning 并 return，否则把 res.data 写入 resValues，并用 res.data.slice() 复制一份到 values 作为矩阵勾选态数据源。（覆盖 `callId`: set__adminRole__c003__getRoleResource）；结果：values 就绪后，每个格子的显示由 getResourceCode(roleCode)（在 values 中找到 roleCode 相同项并 split(',') 出 resourceCode 列表）是否包含该资源码决定。 （证据：`src/views/set/adminRole.vue#L72`, `src/views/set/adminRole.vue#L76-L85`, `src/views/set/adminRole.vue#L87-L91`）

## 四、用户核心交互流

### 保存角色资源授权（模板保存按钮已注释，当前不可达）（`flow_save_role_resource`）
- **触发入口**：`保存（按钮所在 div 在 L31-L34 被整段注释，页面上无实际入口）` / `@click="save"（位于注释掉的 template 块内，未生效）`（`src/views/set/adminRole.vue#L31-L34`, `src/views/set/adminRole.vue#L131`）
- **前置条件**：页面当前无保存入口：L31-L34 的 el-button 注释后未绑定任何模板事件，save 不可达；若入口恢复，只需在 $confirm 中确认；save 不校验 values 是否为空，空数组也会被 JSON.stringify 成 "[]" 提交
  1. 条件：仅在 save() 被调用时（当前无入口） → save 先 await this.$confirm('确定要保存吗？', '提示', {type: 'warning'})，整体包在 try/catch 中，取消或异常时走 catch 仅 console.log(e)。 → 结果：确认后进入写请求，取消则静默退出且不提示。 （`src/views/set/adminRole.vue#L132-L136`, `src/views/set/adminRole.vue#L142-L144`）
  2. 条件：仅在 $confirm 确认后 → let params = JSON.stringify(this.values) 后 await updateRoleResource(params)，即把整个授权数组序列化成 JSON 字符串作为请求体 POST 到 /admin/roleResource/updateRoleResource。（`callId`: set__adminRole__c004__updateRoleResource, set__adminRole__c003__getRoleResource） → 结果：按 res.errno === 0 提示 success / warning(res.errmsg)；成功时再调 getRoleResource() 回填矩阵勾选态（values 被重写为最新返回值）。 （`src/views/set/adminRole.vue#L137-L141`）

### 点击授权矩阵格子（当前为空处理器，不改变任何状态）（`flow_click_matrix_cell`）
- **触发入口**：`矩阵格子覆盖层 div` / `@click="_ => {}"`（`src/views/set/adminRole.vue#L22-L23`）
- **前置条件**：resourcesList 与 roleList 均已返回且行/列已渲染
  1. 条件：无条件 → 格子上的绝对定位 div 绑定空函数 @click="_ => {}"，点击不修改 values、不打开弹窗、不发请求；原先调用 changeBox(roleCode, key) 的遮罩与 v-else 复选框同处注释块内。 → 结果：矩阵保持只读：勾选态仍由 getRoleResource 回填的 values 决定。 （`src/views/set/adminRole.vue#L19-L23`, `src/views/set/adminRole.vue#L93-L122`）

### 点击「可使用」复选框（被格子遮罩拦截，鼠标不可达、不落库）（`flow_toggle_display_checkbox`）
- **触发入口**：`可使用` / `v-model="changeVal"（el-checkbox 默认 change 事件）`（`src/views/set/adminRole.vue#L16-L18`）
- **前置条件**：该格子满足 v-if="getResourceCode(roleCode).includes(resourceCode)"，即该角色当前已拥有该资源码，复选框才会渲染；复选框与 L22-L23 的绝对定位遮罩同在 position:relative 的格子 div 内，遮罩 z-index 为 10、宽高 100%，覆盖在复选框之上，鼠标点击命中遮罩而非复选框
  1. 条件：无条件 → el-checkbox 的 v-model 指向 data.changeVal（初值 true，全页唯一一份），但该复选框被 L22-L23 的透明遮罩整体覆盖，鼠标点击（包括点在「可使用」文字或勾选框上）由遮罩的 @click="_ => {}" 消费，changeVal 不会被翻转；复选框自身也没有绑定 change 处理函数，不会写 values、不调接口。 → 结果：鼠标无法勾选/取消任何「可使用」复选框，矩阵始终显示 getRoleResource 回填的勾选态；若通过键盘等非指针方式翻转了共享的 changeVal，所有已渲染复选框会同时变化，但仍不写回 values。 （`src/views/set/adminRole.vue#L16-L18`, `src/views/set/adminRole.vue#L52-L53`, `src/views/set/adminRole.vue#L22-L23`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `set__adminRole__c001__adminRoleList` | 初始化/加载 | `GET /admin/roleResource/roleList` | `UNMATCHED_FRONTEND_ONLY` | - | `src/views/set/adminRole.vue#L65` |
| `set__adminRole__c002__resources` | 初始化/加载 | `GET /admin/roleResource/resources` | `UNMATCHED_FRONTEND_ONLY` | - | `src/views/set/adminRole.vue#L65` |
| `set__adminRole__c003__getRoleResource` | getRoleResource | `GET /admin/roleResource/roleResources` | `UNMATCHED_FRONTEND_ONLY` | - | `src/views/set/adminRole.vue#L77-L79` |
| `set__adminRole__c004__updateRoleResource` | save | `POST /admin/roleResource/updateRoleResource` | `UNMATCHED_FRONTEND_ONLY` | - | `src/views/set/adminRole.vue#L138` |

## 六、共享组件与跨页跳转


## 七、副作用与异常边界

- **[api_mutation]** `/admin/roleResource/updateRoleResource`：save() 会把整个 values 数组 JSON 序列化后 POST 提交，覆盖式写入角色-资源授权；但保存按钮所在 div 已被注释，运行时不存在该入口，本页实际上不会产生该写操作。（`src/views/set/adminRole.vue#L31-L34`, `src/views/set/adminRole.vue#L137-L141`）

- **边界/异常**：save（保存）与 restore（取消）方法：模板 L31-L34 的 `<el-button @click="save">保存</el-button>` 与 `<el-button @click="restore">取消</el-button>` 整段被注释 → 两方法在脚本中保留但未绑定任何模板事件、不可达（死代码），页面上无法提交或撤销授权变更。（`src/views/set/adminRole.vue#L31-L34`, `src/views/set/adminRole.vue#L131-L151`）
- **边界/异常**：changeBox(roleCode, key)（原用于点击格子增删 resourceCode）：其遮罩 div 与 v-else 复选框都在 L19-L21 的注释块内，当前生效的是 L22-L23 的空处理器 → 点击矩阵任意格子不改变 values；values 只由 getRoleResource 回填，即使恢复 save 也只能原样回写，产生不了新的授权差异。（`src/views/set/adminRole.vue#L19-L23`, `src/views/set/adminRole.vue#L93-L122`）
- **边界/异常**：resources() 或 adminRoleList() 返回 errno !== 0 → getList 在第一个非 0 结果处 this.$message.warning(res.errmsg) 后 return，resourcesList / roleList 保持空数组，表格既无行也无角色列，且不会继续调用 getRoleResource。（`src/views/set/adminRole.vue#L65-L73`）
- **边界/异常**：getRoleResource 返回 errno !== 0 → warning 提示后 return，values 保持初始 []；getResourceCode 对任意 roleCode 都返回空数组，所有格子的「可使用」复选框都不渲染，矩阵呈现为全空白。（`src/views/set/adminRole.vue#L76-L91`）
- **边界/异常**：多个格子共用同一个 v-model="changeVal"（Vue 2 中同一 data 变量被复用到所有复选框） → 所有复选框共享同一份 changeVal：一旦该值被翻转（例如键盘聚焦复选框按空格），页面上全部已渲染复选框的勾选态会同时变化；但它不写回 values。叠加 L22-L23 遮罩对鼠标点击的拦截，该控件不具备行级/角色级语义，页面实质是只读展示，鼠标点不出任何勾选变化。（`src/views/set/adminRole.vue#L16-L18`, `src/views/set/adminRole.vue#L52-L53`, `src/views/set/adminRole.vue#L22-L23`）
- **边界/异常**：请求在传输层失败（axios 拦截器 reject，而不是业务 errno !== 0） → getList 的 Promise.all([resources(), adminRoleList()]) 与 getRoleResource 都只挂了 .then、没有 .catch，两处都会产生未捕获的 Promise rejection；除 axios 响应拦截器的统一提示（网络错误弹「后台不能连接…」，401/556 走登录过期处理）外本页不再自行提示，resourcesList / roleList / values 保持当前值，后续 getRoleResource 回填不会执行。（`src/views/set/adminRole.vue#L64-L74`, `src/views/set/adminRole.vue#L76-L85`）

## 八、待核实项与不确定性

- **[other]**（`refId=None`）：本页 4 条接口（/admin/roleResource/roleList、/admin/roleResource/resources、/admin/roleResource/roleResources、/admin/roleResource/updateRoleResource）在契约中均为 UNMATCHED_FRONTEND_ONLY，未匹配到后端 v1 契约路由，故 backendAuthSummary 为 null；其真实鉴权方式与请求体校验无法从前端源码侧确认。（`src/views/set/adminRole.vue#L39`, `src/views/set/adminRole.vue#L64-L85`）
- **[runtime_dependent]**（`refId=None`）：矩阵的行数（resourcesList 每项为一个资源模块对象）与列数（roleList 每项为一个 {roleCode: roleName} 对象）完全取决于两个接口的返回结构，前端按对象键遍历渲染，页面结构只有在运行时才能确定。（`src/views/set/adminRole.vue#L3-L29`, `src/views/set/adminRole.vue#L69-L70`）
