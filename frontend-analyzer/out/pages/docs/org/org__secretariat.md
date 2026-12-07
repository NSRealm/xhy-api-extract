# `/org/secretariat` — 机构管理 > 秘书处

- **`pageId`**：`org__secretariat` · **菜单域**：`org` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/organization/secretariat/secretariat.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L929-L937`

## 一、页面概览

「秘书处」页（/org/secretariat）位于「机构管理 -> 秘书处」，维护协会秘书处的部门（新增 / 改名 / 删除）及各部门成员（添加 / 修改部门职务 / 移除）。左侧菜单显隐由后端 res.path 匹配动态重算，但路由不因此拦截 URL 直达，缺登录态才被重定向到 /login。首屏 created 仅发一个请求 GET /admin/secretariatDept/list 拉部门分页；点击行或「成员管理」进入部门成员弹窗（GET /admin/secretariatDept/{id}/members），成员编辑弹窗通过 GET /admin/process/searchUser 远程搜索选人，保存分别落到 /admin/secretariatDept/add、/{id}/update、/{id}/member/add、/member/{id}/update、/member/{id}/remove 等模板接口。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「机构管理 -> 秘书处」进入 /org/secretariat；登录状态下也可直接通过 URL 访问。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/org/secretariat`） · 静态隐藏：`False`
- 路由静态声明 meta.title「秘书处」，未声明 hidden、也没有配置 meta.adminPerm
- 运行时由 permission.js 第 42–44 行按后端返回的 res.path 重算 child.meta.hidden：后端返回该菜单路径时左侧菜单显示，未返回时隐藏；该重算只作用于左侧导航显隐，不影响动态路由注册

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 permission.js 的 whiteList（/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）内，且 requiresLogin 为 true：缺少 shId、adminId 或 Authorization 时 beforeEach 直接 next({path: '/login'})
- 登录后 loadChamberRoutes 全量 addRoutes 注册异步路由，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截，本路由无 adminPerm、无 proRouter 物理裁剪，因此 beforeEach 不按 res.path 拦截 URL 直达

### 2.3 页内控件门控（`uiElementGuards`）
- 部门分页器仅在 deptTotal > 0 时渲染（v-if="deptTotal > 0"），每页条数选项来自全局 mixin 的 pageSizeArrayMixin
- 部门成员弹窗内分页器仅在 memberTotal > 0 时渲染（v-if="memberTotal > 0"）
- 部门弹窗标题由计算属性 deptDialogTitle 决定：XhyUtils.isIdEmpty(this.deptId) 为 true 显示「新增部门」，否则「编辑部门」；成员编辑弹窗标题 memberEditTitle 同理显示「添加成员」/「编辑成员」
- 成员编辑弹窗的「选择用户」下拉在编辑态禁用（:disabled="isMemberEdit"，isMemberEdit = !XhyUtils.isIdEmpty(this.memberId)），编辑时只允许改「部门职务」
- 部门名称、部门职务两个输入框均 maxlength=50 且 show-word-limit，后端字段上限由常量 DEPT_NAME_MAX_LENGTH / DEPT_JOB_MAX_LENGTH = 50 对齐
- 部门搜索不边输入边请求：只在输入框 @clear、@keyup.enter.native 与 append 搜索按钮 @click="onDeptSearch" 时触发 onDeptSearch
- 部门表格使用 xhy-table（:loading="deptLoading"、:row-key="row => row.id"、:height-offset="35"、highlight-current-row），整行点击 @row-click="enterMemberMode" 与操作列「成员管理」按钮进入同一入口（按钮用 @click.stop 阻止冒泡避免重复触发）
- 成员列表使用原生 el-table（max-height=600、xhy-show-empty），部门表格与成员表格分属两个组件

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：9 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 9 条 xhy-api 后端接口契约（/admin/secretariatDept/list、/admin/secretariatDept/add、/admin/secretariatDept/{id}/update、/admin/secretariatDept/{id}/delete、/admin/secretariatDept/{id}/members、/admin/process/searchUser、/admin/secretariatDept/{id}/member/add、/admin/secretariatDept/member/{id}/update、/admin/secretariatDept/member/{id}/remove），全部受 org.springframework.security.web.authentication.AuthenticationFilter 与 com.shy.common.auth.filter.TokenAuthenticationManager 的 Bearer Token 校验保护；全局 Axios 封装自动注入 shId / branchId 并附加 MD5 sign/signTimeStamp 与 X-CONSOLE-VERSION 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 内直接调用 this.loadDeptList()：置 this.deptLoading = true，组装 {page: this.deptPage, size: this.deptSize}（初始 1 / 10），并且仅当 this.deptKeyword 非空时才追加 params.keyword = this.deptKeyword，随后调用 secretariatDeptList。（覆盖 `callId`: org__secretariat__c001__secretariatDeptList）；结果：this.deptList = data?.list || []、this.deptTotal = data?.count || 0，部门表格渲染（分页器仅在 deptTotal > 0 时渲染）；catch 内 console.error('秘书处部门列表加载失败:', e) 并把 deptList 置 []、deptTotal 置 0（接口错误提示由 http.resFn 统一弹出）；finally 中 deptLoading = false。 （证据：`src/views/organization/secretariat/secretariat.vue#L199-L201`, `src/views/organization/secretariat/secretariat.vue#L208-L228`, `src/api/secretariat.js#L12-L14`）

## 四、用户核心交互流

### 按部门名称搜索（`flow_dept_search`）
- **触发入口**：`搜索部门名称（回车 / 搜索图标 / 清空输入框）` / `@clear="onDeptSearch" @keyup.enter.native="onDeptSearch"，append 插槽 el-button @click="onDeptSearch"`（`src/views/organization/secretariat/secretariat.vue#L9-L13`）
- **前置条件**：输入框 v-model.trim="deptKeyword"，关键字前后空格会被裁掉；不监听 @input，因此输入过程中不发请求
  1. 条件：无条件 → onDeptSearch 先把 this.deptPage 置 1，再调用 this.loadDeptList()；loadDeptList 内 if (this.deptKeyword) 成立时才把 keyword 放进请求参数。（`callId`: org__secretariat__c001__secretariatDeptList） → 结果：部门列表按关键字从第 1 页重新拉取；关键字为空时等价于清空筛选（不带 keyword 条件）。 （`src/views/organization/secretariat/secretariat.vue#L235-L238`, `src/views/organization/secretariat/secretariat.vue#L211-L217`）

### 部门列表翻页 / 切换每页条数（`flow_dept_pagination`）
- **触发入口**：`部门分页器（total, sizes, prev, pager, next, jumper）` / `@size-change="handleDeptSizeChange" @current-change="loadDeptList"`（`src/views/organization/secretariat/secretariat.vue#L46-L49`）
- **前置条件**：仅在 deptTotal > 0 时分页器渲染
  1. 条件：仅在每页条数变化时 → handleDeptSizeChange 先把 this.deptPage 置 1（避免停留在超出范围的页码），再调用 loadDeptList()。（`callId`: org__secretariat__c001__secretariatDeptList） → 结果：按新的 deptSize 从第 1 页重新拉取部门列表。 （`src/views/organization/secretariat/secretariat.vue#L240-L244`）
  2. 条件：仅在页码变化时 → 页码由 :current-page.sync="deptPage" 更新后直接触发 loadDeptList()。（`callId`: org__secretariat__c001__secretariatDeptList） → 结果：按新页码拉取部门列表并刷新表格。 （`src/views/organization/secretariat/secretariat.vue#L46-L49`, `src/views/organization/secretariat/secretariat.vue#L208-L219`）

### 打开「新增部门」/「编辑部门」弹窗（`flow_open_dept_dialog`）
- **触发入口**：`新增部门 / 编辑` / `@click="openDeptDialog()"（工具栏）与 @click.stop="openDeptDialog(scope.row)"（操作列）`（`src/views/organization/secretariat/secretariat.vue#L16`, `src/views/organization/secretariat/secretariat.vue#L36`）
- **前置条件**：操作列「编辑」按钮用 @click.stop，避免同时触发行点击进入成员管理
  1. 条件：无条件 → openDeptDialog(row) 先调用 clearDeptFormError() 清掉残留（该方法会重置 deptFormError、deptForm 与 deptId），再按是否传 row 分支：传 row 时 deptId = row.id、deptForm.deptName = row.deptName || ''，不传时 deptId = ''、deptForm.deptName = ''；最后 deptDialogVisible = true 打开 xhy-el-dialog。 → 结果：弹窗标题随 deptId 切换为「编辑部门」或「新增部门」，部门名称输入框回填当前行名称（编辑）或留空（新增）；顺序上先清残留再回填，避免编辑态被清成新增态。 （`src/views/organization/secretariat/secretariat.vue#L250-L269`, `src/views/organization/secretariat/secretariat.vue#L79-L90`）

### 保存部门（新增 / 改名）（`flow_save_dept`）
- **触发入口**：`保存` / `@click="saveDept"（:loading="deptSaving"）`（`src/views/organization/secretariat/secretariat.vue#L87`）
- **前置条件**：部门名称 (this.deptForm.deptName || '').trim() 非空，否则 deptFormError = '请输入部门名称' 并 return；部门名称长度不超过 DEPT_NAME_MAX_LENGTH（50），否则 deptFormError = '部门名称不能超过50个字' 并 return；this.deptSaving 为 false，否则 return（按钮 loading 之外的二次并发保护）
  1. 条件：仅在 XhyUtils.isIdEmpty(this.deptId) 成立时（新增分支） → 以 params = { deptName } 调用 secretariatDeptAdd（POST /admin/secretariatDept/add）。（`callId`: org__secretariat__c002__secretariatDeptAdd） → 结果：成功后 $message.success('保存成功')、deptDialogVisible = false 关闭弹窗，并调用 loadDeptList() 刷新部门列表；失败仅 console.error（resFn 已提示原因）。 （`src/views/organization/secretariat/secretariat.vue#L288-L303`, `src/api/secretariat.js#L31-L33`）
  2. 条件：仅在 deptId 非空时（编辑分支） → 以 params = { deptName } 与 this.deptId 调用 secretariatDeptUpdate（POST /admin/secretariatDept/{deptId}/update）。（`callId`: org__secretariat__c003__secretariatDeptUpdate） → 结果：同样提示「保存成功」、关闭弹窗并 loadDeptList() 刷新；finally 中 deptSaving = false 复位按钮 loading。 （`src/views/organization/secretariat/secretariat.vue#L290-L303`, `src/api/secretariat.js#L42-L44`）

### 删除部门（`flow_delete_dept`）
- **触发入口**：`删除` / `@click.stop="deleteDept(scope.row)"（红色文字按钮）`（`src/views/organization/secretariat/secretariat.vue#L38-L39`）
- **前置条件**：必须通过 $confirm('确定删除该部门？', '提示', { type: 'warning' })，取消时 catch 内静默 return
  1. 条件：无条件 → 先 await this.$confirm('确定删除该部门？', '提示', { type: 'warning' }) 等待二次确认。 → 结果：用户取消则整条链路结束、不发请求。 （`src/views/organization/secretariat/secretariat.vue#L308-L313`）
  2. 条件：仅在确认删除后 → await secretariatDeptDelete(row.id)（POST /admin/secretariatDept/{row.id}/delete），成功后提示「删除成功」；若 this.deptList.length === 1 && this.deptPage > 1 则 this.deptPage -= 1，最后 loadDeptList() 刷新。（`callId`: org__secretariat__c004__secretariatDeptDelete） → 结果：部门被删除，必要时回退一页避免停在空白页，列表与总数刷新；失败仅 console.error。 （`src/views/organization/secretariat/secretariat.vue#L314-L322`, `src/api/secretariat.js#L52-L54`）

### 进入某部门的成员管理弹窗（`flow_enter_member_mode`）
- **触发入口**：`成员管理（操作列） / 部门行点击` / `@click.stop="enterMemberMode(scope.row)" 与 xhy-table @row-click="enterMemberMode"`（`src/views/organization/secretariat/secretariat.vue#L35`, `src/views/organization/secretariat/secretariat.vue#L22-L23`）
- **前置条件**：row 存在且 row.id 非空：if (!row || XhyUtils.isIdEmpty(row.id)) return；点在操作列按钮上时由 @click.stop 阻止冒泡，不会因行点击重复进入
  1. 条件：无条件（通过入参守卫后） → enterMemberMode 记录 this.currentDeptId = row.id、this.currentDeptName = row.deptName || ''，把 this.memberPage 置 1，调用 clearMemberFormError() 清残留，置 memberListVisible = true 打开「${currentDeptName} - 部门成员」弹窗，最后调用 this.loadMemberList()。 → 结果：成员弹窗打开，标题显示部门名，弹窗内「共 {{ memberTotal }} 人」与成员列表待载入。 （`src/views/organization/secretariat/secretariat.vue#L326-L334`, `src/views/organization/secretariat/secretariat.vue#L53-L60`）
  2. 条件：仅在 this.currentDeptId 非空时（loadMemberList 首行守卫） → loadMemberList 置 memberLoading = true，以 { page: this.memberPage, size: this.memberSize } 与 this.currentDeptId 调用 secretariatDeptMemberList 拉取该部门成员分页。（`callId`: org__secretariat__c005__secretariatDeptMemberList） → 结果：this.memberList = data?.list || []、this.memberTotal = data?.count || 0，成员表格（部门职务/姓名/手机号/操作）渲染；异常时清空成员列表与总数并 console.error。 （`src/views/organization/secretariat/secretariat.vue#L343-L360`, `src/api/secretariat.js#L63-L65`）

### 成员列表翻页（`flow_member_pagination`）
- **触发入口**：`成员分页器（total, prev, pager, next）` / `@current-change="loadMemberList"`（`src/views/organization/secretariat/secretariat.vue#L73-L75`）
- **前置条件**：仅在 memberTotal > 0 时分页器渲染；成员弹窗处于打开状态
  1. 条件：仅在 currentDeptId 非空时 → 页码变化（:current-page.sync="memberPage"）后调用 loadMemberList()，以新 memberPage 与 currentDeptId 重新请求成员分页。（`callId`: org__secretariat__c005__secretariatDeptMemberList） → 结果：成员列表切换到对应页，memberTotal 不变。 （`src/views/organization/secretariat/secretariat.vue#L73-L75`, `src/views/organization/secretariat/secretariat.vue#L343-L352`）

### 关闭部门成员弹窗（同步成员数）（`flow_close_member_dialog`）
- **触发入口**：`成员弹窗关闭（右上角关闭按钮 / 遮罩）` / `el-dialog @close="onMemberListClosed"`（`src/views/organization/secretariat/secretariat.vue#L53-L54`）
- **前置条件**：成员弹窗已打开过
  1. 条件：无条件 → onMemberListClosed 调用 clearMemberFormError() 清理成员表单残留，再调用 loadDeptList() 重新拉部门列表。（`callId`: org__secretariat__c001__secretariatDeptList） → 结果：部门表格上的「成员数」（prop memberCount）随添加/移除操作刷新为最新值。 （`src/views/organization/secretariat/secretariat.vue#L336-L340`）

### 打开「添加成员」/「编辑成员」弹窗（`flow_open_member_edit_dialog`）
- **触发入口**：`添加成员 / 编辑` / `@click="openMemberEditDialog()"（弹窗工具栏）与 @click="openMemberEditDialog(scope.row)"（成员行操作列）`（`src/views/organization/secretariat/secretariat.vue#L59`, `src/views/organization/secretariat/secretariat.vue#L68`）
- **前置条件**：成员弹窗已打开（添加成员按钮在部门成员弹窗内）
  1. 条件：无条件 → openMemberEditDialog(row) 先 clearMemberFormError() 清残留；传 row 时置 memberId = row.id、memberForm.deptJob = row.deptJob || ''、memberForm.userId = row.userId，并把该成员塞回 this.userOptionList = [{id, name: row.username, mobile: row.mobile}] 以便下拉回显「姓名(手机号)」；不传 row 时 memberId = ''、deptJob/userId 置空、userOptionList = []；最后 memberEditVisible = true。 → 结果：弹窗标题为「编辑成员」（用户下拉禁用，只改部门职务）或「添加成员」（用户下拉可远程搜索选择）。 （`src/views/organization/secretariat/secretariat.vue#L392-L413`, `src/views/organization/secretariat/secretariat.vue#L93-L107`）

### 远程搜索并选择用户（`flow_search_users`）
- **触发入口**：`选择用户（el-select filterable remote）` / `:remote-method="searchUsers"`（`src/views/organization/secretariat/secretariat.vue#L101-L105`）
- **前置条件**：query 非空，否则 this.userOptionList = [] 并直接 return，不发请求；添加态下拉可用；编辑态 :disabled="isMemberEdit" 为 true 无法搜索
  1. 条件：仅在 query 非空时 → 以 { shId: this.$getShId(), type: 0, searchText: query } 调用 searchUser（GET /admin/process/searchUser；该 api 未走 resFn，需自行判断 errno）。（`callId`: org__secretariat__c006__searchUser） → 结果：res.errno !== 0 时清空 userOptionList 并 $message.warning(res.errmsg)；成功则 userOptionList = res.data || []，下拉选项 label 为「姓名(手机号)」（mobile 为空时只显示姓名）、value 取 userId。 （`src/views/organization/secretariat/secretariat.vue#L362-L386`, `src/api/process.js#L112-L114`）

### 保存部门成员（添加 / 修改部门职务）（`flow_save_member`）
- **触发入口**：`保存` / `@click="saveMember"（:loading="memberSaving"）`（`src/views/organization/secretariat/secretariat.vue#L109`）
- **前置条件**：部门职务 (this.memberForm.deptJob || '').trim() 非空，否则 memberFormError = '请输入部门职务' 并 return；部门职务长度不超过 DEPT_JOB_MAX_LENGTH（50），否则 memberFormError = '部门职务不能超过50个字' 并 return；添加态（!isEdit）必须已选用户：XhyUtils.isIdEmpty(this.memberForm.userId) 时 memberFormUserError = '请选择用户' 并 return；添加态若 this.memberList.some(item => String(item.userId) === String(this.memberForm.userId))，提示「该成员已在部门中」并 return（只按当前页已加载成员判重，跨页重复由后端 addMember 拦截）；this.memberSaving 为 false，否则 return
  1. 条件：仅在 isEdit 成立时（memberId 非空，编辑分支） → 以 params = { deptJob } 与 this.memberId 调用 secretariatDeptMemberUpdate（POST /admin/secretariatDept/member/{memberId}/update），编辑不提交 userId。（`callId`: org__secretariat__c007__secretariatDeptMemberUpdate） → 结果：成功后 $message.success('保存成功')、memberEditVisible = false 关闭弹窗并 loadMemberList() 刷新成员列表。 （`src/views/organization/secretariat/secretariat.vue#L450-L461`, `src/api/secretariat.js#L85-L87`）
  2. 条件：仅在 !isEdit 时（添加分支） → 先 params.userId = this.memberForm.userId 追加用户，再调用 secretariatDeptMemberAdd(params, this.currentDeptId)（POST /admin/secretariatDept/{currentDeptId}/member/add，params 含 deptJob 与 userId）。（`callId`: org__secretariat__c008__secretariatDeptMemberAdd） → 结果：同样提示「保存成功」、关闭弹窗并刷新成员列表；finally 中 memberSaving = false 复位 loading。 （`src/views/organization/secretariat/secretariat.vue#L455-L466`, `src/api/secretariat.js#L74-L76`）

### 移除部门成员（`flow_remove_member`）
- **触发入口**：`移除` / `@click="removeMember(scope.row)"（红色文字按钮）`（`src/views/organization/secretariat/secretariat.vue#L69`）
- **前置条件**：必须通过 $confirm('确定移除该成员？', '提示', { type: 'warning' })，取消时 catch 内静默 return
  1. 条件：无条件 → 先 await this.$confirm('确定移除该成员？', '提示', { type: 'warning' }) 等待二次确认。 → 结果：用户取消则整条链路结束、不发请求。 （`src/views/organization/secretariat/secretariat.vue#L471-L475`）
  2. 条件：仅在确认移除后 → await secretariatDeptMemberRemove(row.id)（POST /admin/secretariatDept/member/{row.id}/remove），成功后提示「移除成功」；若 this.memberList.length === 1 && this.memberPage > 1 则 this.memberPage -= 1，最后 loadMemberList() 刷新。（`callId`: org__secretariat__c009__secretariatDeptMemberRemove） → 结果：该成员从部门移除，必要时回退一页，成员列表与「共 N 人」刷新；成功提示后部门表格的成员数在弹窗关闭时同步。 （`src/views/organization/secretariat/secretariat.vue#L477-L485`, `src/api/secretariat.js#L95-L97`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `org__secretariat__c001__secretariatDeptList` | loadDeptList | `GET /admin/secretariatDept/list` | `36c1e3ea8d925f9d9b635e98cf6ba478ee55377a7dcb7ed55bf11c6ff2254b69` | - | `src/views/organization/secretariat/secretariat.vue#L217` |
| `org__secretariat__c002__secretariatDeptAdd` | 保存 | `POST /admin/secretariatDept/add` | `03c0ac07f4f8cda6f9aa6b82582be45f943afa05a2baa62b02000973c20b8ffb` | if (this.deptSaving) return ; if (XhyUtils.isIdEmpty(this.deptId)) | `src/views/organization/secretariat/secretariat.vue#L291` |
| `org__secretariat__c003__secretariatDeptUpdate` | 保存 | `POST /admin/secretariatDept/{*}/update` | `be7b421cdb113e74618a5816f69cec8c7898fbee250a0aa1c5415865be7d5ad6` | if (this.deptSaving) return ; else of if (XhyUtils.isIdEmpty(this.deptId)) | `src/views/organization/secretariat/secretariat.vue#L293` |
| `org__secretariat__c004__secretariatDeptDelete` | 删除 | `POST /admin/secretariatDept/{*}/delete` | `b8f0672f5e26d300f20ab1936224ad4e1dec2d8ad0e26ef53b0bd7da31942931` | - | `src/views/organization/secretariat/secretariat.vue#L315` |
| `org__secretariat__c005__secretariatDeptMemberList` | loadMemberList | `GET /admin/secretariatDept/{*}/members` | `a9862ecc1b1367db607896afbf8b3492e305c7218fdb5211d591bfc28ae441ea` | if (XhyUtils.isIdEmpty(this.currentDeptId)) return | `src/views/organization/secretariat/secretariat.vue#L347-L350` |
| `org__secretariat__c006__searchUser` | searchUsers | `GET /admin/process/searchUser` | `e83a92449a94dbbd903f38f7f1d3e29050ef412963fd17a005f68b4c00a8f869` | if (!query) { this.userOptionList = [] return } | `src/views/organization/secretariat/secretariat.vue#L372-L376` |
| `org__secretariat__c007__secretariatDeptMemberUpdate` | 保存 | `POST /admin/secretariatDept/member/{*}/update` | `ea58a06e1f40b17bb378e4599a429db6f3dc911674f7bee234996fa3ea83ae66` | if (this.memberSaving) return ; if (isEdit) | `src/views/organization/secretariat/secretariat.vue#L454` |
| `org__secretariat__c008__secretariatDeptMemberAdd` | 保存 | `POST /admin/secretariatDept/{*}/member/add` | `84e37265cd31b093c93e921577d553277a2fabb1a4790bc6d1429b7040f7eb41` | if (this.memberSaving) return ; else of if (isEdit) | `src/views/organization/secretariat/secretariat.vue#L457` |
| `org__secretariat__c009__secretariatDeptMemberRemove` | 移除 | `POST /admin/secretariatDept/member/{*}/remove` | `9eb7e4948d2ca901a71f09e21e78f159cb6e51b7add63b8a579c1b6454e72912` | - | `src/views/organization/secretariat/secretariat.vue#L478` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyTable__xhyTable`：部门列表使用共享组件 xhy-table（tagName xhy-table，:loading、:row-key、:height-offset="35"、highlight-current-row）：通过 #column 插槽声明序号/部门名称/成员数/创建时间/操作列，向外抛出 @row-click 供 enterMemberMode 使用，统一灰底表头、边框与按屏高等高。（`src/views/organization/secretariat/secretariat.vue#L22-L44`）
- **[api_mutation]** `/admin/secretariatDept/add、/{id}/update、/{id}/delete、/{id}/member/add、/member/{id}/update、/member/{id}/remove`：本页 6 条写接口：部门新增/改名/删除与部门成员添加/修改职务/移除；保存与删除成功后都会触发对应列表刷新（loadDeptList 或 loadMemberList）。（`src/views/organization/secretariat/secretariat.vue#L288-L303`, `src/views/organization/secretariat/secretariat.vue#L314-L322`, `src/views/organization/secretariat/secretariat.vue#L450-L466`, `src/views/organization/secretariat/secretariat.vue#L477-L485`）
- **[other]** `XhyUtils.isIdEmpty（新增 / 编辑分支判定）`：页面用 XhyUtils.isIdEmpty 判定 deptId / memberId 是否为空来切换「新增 vs 编辑」分支与弹窗标题，决定最终走 add 还是 update 模板接口，以及成员编辑态是否禁用用户下拉。（`src/views/organization/secretariat/secretariat.vue#L184-L197`, `src/views/organization/secretariat/secretariat.vue#L290-L294`, `src/views/organization/secretariat/secretariat.vue#L438-L457`）

- **边界/异常**：部门名称 trim 后为空 → saveDept 置 deptFormError = '请输入部门名称' 后 return，不发请求、弹窗保持打开，错误通过 el-form-item :error 展示。（`src/views/organization/secretariat/secretariat.vue#L273-L277`, `src/views/organization/secretariat/secretariat.vue#L82`）
- **边界/异常**：部门名称长度 > 50（DEPT_NAME_MAX_LENGTH） → saveDept 置 deptFormError = '部门名称不能超过50个字' 并 return，不发请求。（`src/views/organization/secretariat/secretariat.vue#L278-L281`, `src/views/organization/secretariat/secretariat.vue#L132`）
- **边界/异常**：GET /admin/secretariatDept/list 失败（resFn 已统一弹错误提示） → catch 内 console.error('秘书处部门列表加载失败:', e) 并把 this.deptList 置 []、this.deptTotal 置 0，避免展示脏数据；finally 结束 loading。（`src/views/organization/secretariat/secretariat.vue#L220-L227`）
- **边界/异常**：删除部门后当前页只剩 1 条且 deptPage > 1 → this.deptPage -= 1 后再 loadDeptList()，避免停留在删除后的空白页。（`src/views/organization/secretariat/secretariat.vue#L316-L319`）
- **边界/异常**：移除成员后当前页只剩 1 条且 memberPage > 1 → this.memberPage -= 1 后再 loadMemberList()，避免成员列表空白页。（`src/views/organization/secretariat/secretariat.vue#L479-L482`）
- **边界/异常**：添加成员时所选 userId 已在当前页成员列表中 → $message.warning('该成员已在部门中') 并 return，不发请求；只按当前页已加载成员判重，跨页重复由后端 addMember 拦截并提示（成员接口无全量查重能力）。（`src/views/organization/secretariat/secretariat.vue#L443-L446`）
- **边界/异常**：添加态未选择用户 → memberFormUserError = '请选择用户' 并 return，不发请求。（`src/views/organization/secretariat/secretariat.vue#L438-L442`）
- **边界/异常**：enterMemberMode 收到空行或 id 为空的部门 → if (!row || XhyUtils.isIdEmpty(row.id)) return，不打开成员弹窗、不发请求。（`src/views/organization/secretariat/secretariat.vue#L326-L334`）
- **边界/异常**：远程搜索关键字为空（清空下拉输入） → searchUsers 直接 this.userOptionList = [] 并 return，不发 /admin/process/searchUser 请求，避免展示上一次结果。（`src/views/organization/secretariat/secretariat.vue#L366-L370`）
- **边界/异常**：searchUser 返回 res.errno !== 0（该 api 未走 resFn） → 清空 userOptionList 并 $message.warning(res.errmsg)，由页面自行兜住错误提示。（`src/views/organization/secretariat/secretariat.vue#L377-L380`）
- **边界/异常**：同一弹窗被连续打开（上一次的校验错误残留） → 两个弹窗分别在 @closed 时执行 clearDeptFormError / clearMemberFormError，且 openDeptDialog / openMemberEditDialog 进入时先清残留再回填，避免「编辑」被清成「新增」或职务被清空。（`src/views/organization/secretariat/secretariat.vue#L79-L80`, `src/views/organization/secretariat/secretariat.vue#L93-L94`, `src/views/organization/secretariat/secretariat.vue#L250-L262`, `src/views/organization/secretariat/secretariat.vue#L392-L394`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：部门成员的添加/修改/移除走 MATCHED_TEMPLATE 模板接口（/admin/secretariatDept/{id}/member/add、/member/{id}/update、/member/{id}/remove），路径中的 id 由运行期点击行或当前部门决定；除前端「当前页判重」外，跨页重复与部门职务的额外约束由后端 addMember/updateMember 决定，前端无法静态确认。（`src/views/organization/secretariat/secretariat.vue#L443-L457`, `src/api/secretariat.js#L74-L97`）
- **[conditional_shared_component]**（`refId=None`）：xhy-table 的内部实现（表头样式、height-offset 自适应高度、空数据 xhy-show-empty、current-row 高亮）未在本页展开；另外 deptSize 的分页选项来自全局 mixin 的 pageSizeArrayMixin（本页 mixinsApplied 为空，未在页内声明）。（`src/views/organization/secretariat/secretariat.vue#L22-L44`, `src/views/organization/secretariat/secretariat.vue#L46-L49`）
