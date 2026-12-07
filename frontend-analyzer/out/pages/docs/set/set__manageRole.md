# `/set/manageRole` — 设置管理 > 管理角色

- **`pageId`**：`set__manageRole` · **菜单域**：`set` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/set/manageRole.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3803-L3811`

## 一、页面概览

「管理角色」页（/set/manageRole）位于「设置管理 -> 管理角色」，维护协会后台的管理角色及其菜单权限、操作权限。左侧菜单显隐由后端 res.path 动态重算，本路由需登录后访问、不在登录白名单内，且无 meta.adminPerm 级别限制，登录用户可通过地址栏直达。页面 created 中按源码顺序连续发起两个请求（无 await 阻塞、异步并发）：/admin/adminRole/listRoleWithRoutes 取角色与已授权路由、/admin/adminRole/allRoutes 取完整路由树；按钮显隐由 Vuex getter adminInfo.isAdmin 级别控制。弹窗内用两棵 el-tree 配置菜单与操作权限，确定时按 this.role.id 是否存在分别调用 /admin/adminRole/addAdminRole 或 /admin/adminRole/updateAdminRole，删除调用 /admin/adminRole/removeAdminRole 并在成功后刷新列表。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「设置管理 -> 管理角色」进入 /set/manageRole；另可由「设置管理 -> 管理账号」页（src/views/set/adminList.vue）中 v-if="adminInfo.isAdmin >= 2" 的「角色权限配置」按钮经 manageRole() → this.$router.push('/set/manageRole') 跳转进入。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/set/manageRole`） · 静态隐藏：`False`
- 静态路由表未声明 meta.hidden（src/router/index.js 第 3803–3811 行仅配置 title 与 icon），运行时 permission.js 第 42–44 行对未配置 meta.adminPerm 的子路由按后端返回的 res.path 重算 child.meta.hidden = !checkPathExistence(role, '/set', '/set/manageRole')：后端返回该路径时左侧「管理角色」显示，未返回时隐藏
- 父级 /set 的 meta.hidden 由子级是否有可见项汇总得出（permission.js 第 45–49 行）
- 本路由未配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内，显隐完全由后端菜单路径决定

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 whiteList（/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）内，进入前须通过登录态校验：getShId()、getAdminId()、getAuthorization() 任一为空即 next({path: '/login'})
- 登录后由 loadChamberRoutes 依据后端 res.path 计算菜单隐藏并 router.addRoutes 全量注册动态路由，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截；后端菜单路径仅用于左侧菜单显隐，不参与 URL 直达判定
- 本路由无 meta.adminPerm，非超管身份也可通过地址栏直接访问

### 2.3 页内控件门控（`uiElementGuards`）
- 「新增角色」按钮 v-if="adminInfo.isAdmin*1 >1"，普通管理员（isAdmin 为 1）不渲染
- 行内「查看」「编辑」按钮同为 v-if="adminInfo.isAdmin*1 >1"
- 行内「删除」按钮 v-if="adminInfo.isAdmin*1 > 1 && scope.row.adminRole.roleLevel === 1 && !scope.row.adminRole.defaulted"，仅自定义（非默认）角色可删
- 顶部展示「角色总数： {{ roleWithRoutesList.length }}」
- 弹窗标题按 dialogType 切换：dialogType==='edit' 显示「编辑角色」、'detail' 显示「查看角色」、其余显示「新建角色」；角色名称输入框 :disabled="disabledFn() || role.defaulted"
- 弹窗底部「确 定」v-if="!disabledFn()"（查看态隐藏），「关 闭」常驻；disabledFn() 返回 this.dialogType === 'detail'
- 菜单权限树 defaultProps.disabled = menuDisabledFn：查看态全部禁用；当 this.role.roleName === '分会管理员' 时，/finance、/set、/process、/stat 及其 `${routing}/` 子路径的节点被禁用；操作权限树 buttonProps.disabled = disabledFn（仅查看态禁用）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 5 条 xhy-api 后端接口契约（/admin/adminRole/listRoleWithRoutes、/admin/adminRole/allRoutes、/admin/adminRole/removeAdminRole、/admin/adminRole/addAdminRole、/admin/adminRole/updateAdminRole），均受 Spring Security AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；全局 Axios 封装在发包前自动注入 shId / branchId 公共参数，并附加 MD5 sign 与 signTimeStamp 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 钩子先调用 this.getListRole()：await listRoleWithRoutes({shId: this.$getShId()}) 请求 /admin/adminRole/listRoleWithRoutes，成功后把返回数组映射为 {adminRole, roleRoutes: roleRoutes.map(({parentMenu, sonMenu}) => ({...parentMenu, sonMenu})).filter(menu => menu.sonMenu.length > 0), buttonPermission: adminRole.buttonPermission || []} 写入 this.roleWithRoutesList。（覆盖 `callId`: set__manageRole__c001__listRoleWithRoutes）；结果：成功响应后把数组映射写入 this.roleWithRoutesList，顶部「角色总数」与角色表格渲染；注意 let {data: res} 解构的是响应体的 data 字段而非响应体本身，成功时 data 为角色数组（其 errno 为 undefined，命中 !res.errno 成功分支），因此源码 else 分支的 $message.warning(res.errmsg) 实际不可达：业务错误（如后端 canManageRoles 拒绝时返回 errno:426「无访问权限！」且无 data）会让 res 为 undefined、访问 res.errno 抛 TypeError 被 try/catch 捕获，仅 console.error、页面无提示，列表保持为空。 （证据：`src/views/set/manageRole.vue#L118-L119`, `src/views/set/manageRole.vue#L123-L139`, `src/api/adminRole.js#L6-L8`）
2. **[created]** 条件：无条件（与第 1 步在同一次 created 内按源码顺序连续发起、无 await 互相阻塞、异步并发完成） → created 钩子紧接着调用 this.getAllRouterTree()：await getAllRouterTree({shId: this.$getShId()}) 请求 /admin/adminRole/allRoutes，成功后映射为 {parentMenu, sonMenu} 并过滤 sonMenu.length > 0，再 findIndex(item => item.routing === '/homepage') 命中时把该一级菜单 splice 出来 unshift 到数组首位。（覆盖 `callId`: set__manageRole__c002__getAllRouterTree）；结果：this.allRouterTree 就绪，作为弹窗「菜单权限」el-tree 的数据源（:data="allRouterTree"、node-key="id"、show-checkbox）；与第 1 步同理，res 取自响应体的 data 字段，else 分支的 $message.warning(res.errmsg) 实际不可达，业务错误会让 res 为 undefined、访问 res.errno 抛 TypeError 落入 try/catch 仅 console.error，路由树保持为空。 （证据：`src/views/set/manageRole.vue#L118-L121`, `src/views/set/manageRole.vue#L140-L159`, `src/api/adminRole.js#L41-L43`）

## 四、用户核心交互流

### 新增管理角色并勾选菜单与操作权限（`flow_add_role`）
- **触发入口**：`新增角色` / `@click="popupDialog_add()"（v-if="adminInfo.isAdmin*1 >1"）`（`src/views/set/manageRole.vue#L7`）
- **前置条件**：adminInfo.isAdmin*1 >1（普通管理员看不到新增角色按钮）；确定提交前 this.role.roleName 必须非空
  1. 条件：无条件 → popupDialog_add() → popupDialog(null, 'new')：把 role 重置为 {roleName: '', checkedKeys: [], defaulted: false, checkedButtonKeys: [一批默认操作权限，如 tranBuss.audit、signUpPay.refund、memberList.edit 等]}，$nextTick 中调用 this.$refs.menuTree.setCheckedKeys 与 this.$refs.buttonTree.setCheckedKeys 回填，最后 dialogType='new'、dialogVisible=true。 → 结果：打开「新建角色」弹窗：菜单树以 created 阶段已加载的 this.allRouterTree 为数据源、操作权限树以 BUTTON_PERMISSIONS 为数据源，并默认勾选内置操作权限清单；本步骤只打开弹窗，不发起后端请求。 （`src/views/set/manageRole.vue#L36-L68`, `src/views/set/manageRole.vue#L173-L232`）
  2. 条件：仅在点击「确 定」且 this.role.roleName 非空时 → confirmRole()：roleName 为空先 $message.warning('请输入角色名称！') 并 return；否则组装 {adminRole: {shId, roleName: this.role.roleName, buttonPermission: getCheckedSecondLevelKeys('buttonTree')}, routes: getCheckedSecondLevelKeys('menuTree')}（两者都只保留 node.level === 2 的二级节点 id），因 this.role.id 为空走 addAdminRole(params) 分支。（`callId`: set__manageRole__c004__addAdminRole） → 结果：res.errno 为 0 时 $message.success('成功！')、dialogVisible=false 关闭弹窗并调用 getListRole() 刷新角色列表；否则仅 $message.warning(res.errmsg)，弹窗保持打开。 （`src/views/set/manageRole.vue#L65`, `src/views/set/manageRole.vue#L272-L299`, `src/views/set/manageRole.vue#L301-L313`）

### 编辑既有管理角色的权限（`flow_edit_role`）
- **触发入口**：`编辑` / `@click.stop="popupDialog_modify(scope.row)"（v-if="adminInfo.isAdmin*1 >1"）`（`src/views/set/manageRole.vue#L24-L26`）
- **前置条件**：adminInfo.isAdmin*1 >1（普通管理员无编辑权限）；被编辑行需带 roleRoutes（一级菜单及其 sonMenu）与 buttonPermission（来自 adminRole.buttonPermission）才能正确回显两棵树的勾选
  1. 条件：无条件 → popupDialog_modify(row) → popupDialog(row, 'edit')：从 row.adminRole 回填 role.roleName、role.id、role.defaulted = Boolean(row.adminRole.defaulted)，role.checkedKeys = getCheckedKeysByContrast(row.roleRoutes)（展开每个一级菜单下 sonMenu 的 id 集合），role.checkedButtonKeys = row.buttonPermission || []，$nextTick 中回填两棵树后 dialogType='edit'、dialogVisible=true。 → 结果：打开「编辑角色」弹窗，菜单树与操作权限树按该角色已授权项预勾选；若角色名为「分会管理员」，受限菜单节点被禁用。 （`src/views/set/manageRole.vue#L177-L179`, `src/views/set/manageRole.vue#L185-L232`, `src/views/set/manageRole.vue#L315-L320`）
  2. 条件：仅在点击「确 定」且 this.role.roleName 非空时 → confirmRole()：roleName 为空先 warning 并 return；非空时组装同样的 adminRole/routes 参数，由于 this.role.id 存在会写入 params.adminRole.id 并走 updateAdminRole(params) 分支。（`callId`: set__manageRole__c005__updateAdminRole） → 结果：res.errno 为 0 时提示「成功！」、关闭弹窗并 getListRole() 刷新列表；否则仅 warning(res.errmsg)。 （`src/views/set/manageRole.vue#L65`, `src/views/set/manageRole.vue#L284-L299`）

### 查看角色权限（只读弹窗）（`flow_view_role`）
- **触发入口**：`查看` / `@click.stop="popupDialog_detail(scope.row)"（v-if="adminInfo.isAdmin*1 >1"）`（`src/views/set/manageRole.vue#L20-L22`）
- **前置条件**：adminInfo.isAdmin*1 >1（普通管理员不可查看）
  1. 条件：无条件 → popupDialog_detail(row) → popupDialog(row, 'detail')：与编辑同样的方式回填 role 与两棵树勾选，dialogType='detail' 后打开「查看角色」弹窗；此时 disabledFn() 为 true，角色名称输入框 :disabled="disabledFn() || role.defaulted" 生效，菜单树与操作权限树节点全部禁用，底部「确 定」因 v-if="!disabledFn()" 不渲染。 → 结果：弹窗以只读形态展示该角色的菜单权限与操作权限，不提供提交入口，不发起接口调用。 （`src/views/set/manageRole.vue#L36-L68`, `src/views/set/manageRole.vue#L160-L162`, `src/views/set/manageRole.vue#L181-L183`）
  2. 条件：点击「关 闭」时 → cancel()：dialogVisible = false，并把 role 重置为 {id: '', roleName: '', routes: []}。 → 结果：弹窗关闭，下次打开任意弹窗时由 popupDialog 重新初始化 role 数据。 （`src/views/set/manageRole.vue#L66`, `src/views/set/manageRole.vue#L263-L270`）

### 删除自定义管理角色（`flow_delete_role`）
- **触发入口**：`删除` / `@click.stop="popupDialog_delete(scope.row)"（v-if="adminInfo.isAdmin*1 > 1 && scope.row.adminRole.roleLevel === 1 && !scope.row.adminRole.defaulted"）`（`src/views/set/manageRole.vue#L28-L30`）
- **前置条件**：当前管理员级别满足 adminInfo.isAdmin*1 > 1；目标角色 roleLevel === 1 且 defaulted 为假（系统默认角色与更高层级角色不显示删除按钮）
  1. 条件：无条件 → popupDialog_delete(row) 弹出二次确认：$confirm(`此操作将删除${row.adminRole.roleName}, 是否继续?`, '提示', {confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'})。 → 结果：确认则进入下一步；取消走 .catch 分支 $message({type: 'info', message: '已取消删除'})，不发起接口。 （`src/views/set/manageRole.vue#L234-L239`, `src/views/set/manageRole.vue#L255-L260`）
  2. 条件：仅在二次确认通过后 → 调用 removeAdminRole({shId: this.$getShId(), id: row.adminRole.id}) 请求 /admin/adminRole/removeAdminRole。（`callId`: set__manageRole__c003__removeAdminRole） → 结果：res.errno 为 0 时 getListRole() 刷新角色列表、dialogVisible=false 并 $message({type: 'success', message: '删除成功!'})；否则仅 $message.warning(`${res.errmsg}`)，列表不刷新。 （`src/views/set/manageRole.vue#L240-L254`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `set__manageRole__c001__listRoleWithRoutes` | getListRole | `GET /admin/adminRole/listRoleWithRoutes` | `32418cb3c8cc207a5de6292a3e4953fed7b5686c65ed653bd60c88eaa4652ea8` | - | `src/views/set/manageRole.vue#L125` |
| `set__manageRole__c002__getAllRouterTree` | getAllRouterTree | `GET /admin/adminRole/allRoutes` | `b353d180c4819a116aa587dfde4e461ce34838d9f8ef9c36d56a8fdfd5504785` | - | `src/views/set/manageRole.vue#L142` |
| `set__manageRole__c003__removeAdminRole` | 删除 | `POST /admin/adminRole/removeAdminRole` | `a5c1168ed440bc12faf217b4917edf4f6a7df4dd176bd68869cc701f87f333f7` | - | `src/views/set/manageRole.vue#L240-L243` |
| `set__manageRole__c004__addAdminRole` | 确 定 | `POST /admin/adminRole/addAdminRole` | `49a171eda72aae7374a4fbaf06ee4e7c66a59ed266792c1e826e5c4e7928e456` | if (!this.role.roleName) return this.$message.warning("请输入角色名称！") | `src/views/set/manageRole.vue#L288` |
| `set__manageRole__c005__updateAdminRole` | 确 定 | `POST /admin/adminRole/updateAdminRole` | `23b1b6e7a949ca7963d21e92144000a5589e9ae44457a78756dc9ce3f2e94ff4` | if (!this.role.roleName) return this.$message.warning("请输入角色名称！") | `src/views/set/manageRole.vue#L288` |

## 六、共享组件与跨页跳转


## 七、副作用与异常边界

- 无显著状态/外部副作用。

- **边界/异常**：当前管理员为普通管理员（adminInfo.isAdmin*1 不大于 1） → 「新增角色」「查看」「编辑」「删除」按钮全部不渲染，页面只剩「角色总数：0」与空角色表格；两个初始化接口还会被后端 canManageRoles 拒绝（要求 isAdmin 为 2/3/4 且非分会身份，返回 errno:426「无访问权限！」且无 data），前端解构拿不到 data 后抛错被 try/catch 吞掉，列表始终为空。（`src/views/set/manageRole.vue#L7`, `src/views/set/manageRole.vue#L20-L30`, `src/views/set/manageRole.vue#L125-L135`）
- **边界/异常**：弹窗中角色名称为空时点击「确 定」 → $message.warning('请输入角色名称！') 并直接 return，不发起 addAdminRole / updateAdminRole。（`src/views/set/manageRole.vue#L273`）
- **边界/异常**：编辑/新增的角色名称为「分会管理员」（BRANCH_ADMIN_ROLE_NAME） → menuDisabledFn 对 routing 恰好等于或 startsWith(`${routing}/`) 于 /finance、/set、/process、/stat 的菜单树节点返回 true（禁用），避免给分会管理员授予受限菜单；查看态下则所有节点统一禁用。（`src/views/set/manageRole.vue#L78-L79`, `src/views/set/manageRole.vue#L163-L171`）
- **边界/异常**：查看态（dialogType === 'detail'）下尝试提交 → disabledFn() 返回 true，底部「确 定」按钮 v-if="!disabledFn()" 不渲染，两棵树的节点被禁用，无提交入口。（`src/views/set/manageRole.vue#L65`, `src/views/set/manageRole.vue#L160-L162`）
- **边界/异常**：addAdminRole / updateAdminRole 返回 errno 非 0 → 仅 $message.warning(`${res.errmsg}`)，弹窗保持打开、角色列表不刷新，用户修改的勾选内容仍留在弹窗中。（`src/views/set/manageRole.vue#L290-L298`）
- **边界/异常**：removeAdminRole 返回 errno 非 0 → 仅 $message.warning(`${res.errmsg}`)，不调用 getListRole() 刷新列表；成功分支里的 this.dialogVisible = false 也不会执行（删除由表格行触发，页面弹窗通常本就未打开，该赋值近似无副作用）。（`src/views/set/manageRole.vue#L244-L253`）
- **边界/异常**：addAdminRole / updateAdminRole / removeAdminRole 的请求层失败（网络错误或 HTTP 异常，非业务 errno） → confirmRole 的 request.then(...) 与 popupDialog_delete 内层 removeAdminRole(...).then(...) 都没有 .catch，且内层 Promise 未 return 给外层链（外层 .catch 只覆盖 $confirm 取消），故业务提示不出现、列表不刷新并产生未处理的 Promise 拒绝；用户只能看到 axios 响应拦截器的全局错误提示，HTTP 状态 401/556 则走 handleSessionExpiration 清会话并跳 /login。（`src/views/set/manageRole.vue#L288-L298`, `src/views/set/manageRole.vue#L239-L260`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：任一接口返回 errno 401/556（或 HTTP 状态 401/556，即登录过期） → 全局 axios 响应拦截器按 needLogoutErrno 调用 handleSessionExpiration：清本地会话与 Vuex、弹「登录过期，请重新登录！」、1 秒后 router.push('/login') 并卸掉动态路由；业务 errno 分支仍会在页面侧执行（弹 warning），但页面已处于会话失效状态。（`src/plugins/axios.js#L78-L127`, `src/plugins/axios.js#L172-L174`, `src/views/set/manageRole.vue#L127-L135`, `src/views/set/manageRole.vue#L290-L298`）
- **边界/异常**：created 阶段两个初始化请求失败（网络/HTTP 异常，或后端返回 errno 非 0 的业务错误响应） → getListRole 与 getAllRouterTree 各自 try/catch 仅 console.error，页面自身不发提示：网络/HTTP 异常由 axios 响应拦截器弹全局错误提示后 reject；业务错误（例如后端 canManageRoles 校验不通过时返回 errno:426 且无 data）会让解构出的 res 为 undefined、访问 res.errno 抛 TypeError，同样只 console.error，角色列表/路由树保持为空，打开弹窗时菜单权限树无数据。（`src/views/set/manageRole.vue#L125`, `src/views/set/manageRole.vue#L142`, `src/views/set/manageRole.vue#L136-L138`, `src/views/set/manageRole.vue#L156-L158`, `src/plugins/axios.js#L177-L196`）

## 八、待核实项与不确定性

- **[other]**（`refId=None`）：操作权限树的节点数据来自 @/jsonConfig 的 BUTTON_PERMISSIONS 常量（非本页接口），具体权限项集合由该常量与后端权限码约定共同决定；本页切片未展开该常量内容，故未逐项枚举权限含义。（`src/views/set/manageRole.vue#L76`, `src/views/set/manageRole.vue#L100`）
- **[runtime_dependent]**（`refId=None`）：confirmRole 只提交树中 node.level === 2 的节点 id（getCheckedSecondLevelKeys），最终授权范围还取决于后端如何把半选父节点补全为菜单路由；该补全逻辑在后端实现，前端不可见。（`src/views/set/manageRole.vue#L301-L313`）
