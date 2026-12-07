# `/process/userGroup` — 流程管理 > 用户组列表

- **`pageId`**：`process__userGroup` · **菜单域**：`process` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/process/userGroup.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3867-L3874`

## 一、页面概览

「用户组列表」页（/process/userGroup）位于「流程管理 -> 用户组列表」，用于维护 OA 流程可指派的用户组、单位组与专家组及其组成员。左侧菜单显隐由 permission.js 依据后端返回的 res.path 重算 meta.hidden 决定，但已登录管理员仍可凭 URL 直接访问，beforeEach 既不按 res.path 也不按 meta.adminPerm 拦截直达。首屏 created 即调用 GET /admin/process/userGroupList 分页拉取当前 Tab 的组列表；新增/编辑弹窗内通过 GET /admin/process/groupDetail 回填、用远程搜索（用户走 GET /admin/process/searchUser，单位走 GET /admin/company/list）挑选成员，保存时 POST /admin/process/saveGroupUser 提交，其中的专家组弹窗改用共享组件 expert-user-table 与 expertSearch 承载成员编辑与检索。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「流程管理 -> 用户组列表」进入 /process/userGroup；已登录管理员亦可直接在地址栏访问该路由。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/process/userGroup`） · 静态隐藏：`False`
- 路由条目挂在 asyncRouterMap 的 /process 父路由（title「流程管理」）下，静态只声明 path/name/component 与 meta.title「用户组列表」，未声明 hidden、也未配置 meta.adminPerm（src/router/index.js#L3867-L3874）
- 运行时由 permission.js 的 getAddRoute 按后端返回的角色菜单 res.path 重算 child.meta.hidden：本路由无 meta.adminPerm，走 L44 的 !checkPathExistence(role,'/process','/process/userGroup') 分支——后端下发 /process/userGroup 时左侧菜单显示、未下发时隐藏；这一判定只影响左侧导航展示，不影响路由注册与 URL 直达

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 permission.js 的 whiteList 白名单内（该名单仅含 /printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList），缺少 shId/adminId/Authorization 任一登录态时 beforeEach 会重定向到 /login
- 登录且动态路由已注册后 beforeEach 直接 next() 放行；本路由无 meta.adminPerm，不做管理员级别拦截，也不按后端菜单路径拦截 URL 直达（菜单路径只用于第一层显隐）

### 2.3 页内控件门控（`uiElementGuards`）
- 「添加{{groupTypeName}}组」按钮受按钮级权限指令 v-perm="'userGroup.addUserGroup'" 控制：当前协会 chamberInfo.buttonPermission 不含该权限码时元素被置为 display:none 隐藏
- 表格操作列「编辑」按钮受 v-perm="'userGroup.editUserGroup'" 控制，无权限时同样被隐藏
- 弹窗主体按 isExpert（activeTab === '2'，即专家组 Tab）分支：v-if="!isExpert" 渲染组名称输入、远程搜索下拉与成员 el-tag 列表；v-else 改为左侧 expert-user-table（v-model=groupUserList）加右侧 expertSearch
- 弹窗宽度随 isExpert 变化（:width="isExpert ? '950px' : '620px'"），且 :close-on-click-modal="false" 点击遮罩不会关闭
- 远程搜索框只存在于非专家组分支（v-if="!isExpert"）：groupType === '0'（用户组）时 placeholder 为「可输入手机号或姓名搜索」，groupType === '1'（单位组）时为「可输入单位名称搜索」；专家组 Tab 走 v-else 分支，不渲染这个远程搜索框

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 5 条 xhy-api 后端接口契约（/admin/process/userGroupList、/admin/process/groupDetail、/admin/process/saveGroupUser、/admin/process/searchUser、/admin/company/list），均受 Spring Security AuthenticationFilter 与 com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装自动注入 shId（缺省取当前协会 ID）并附加 MD5 签名（sign / signTimeStamp）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 先对分页参数兜底（this.page = this.page || 1；this.pageSize = this.pageSize || 1），随后调用 requestList()：置 tableLoading = true，按 {shId: this.$getShId(), page, limit: pageSize, type: groupType, isExpert} 发起 GET /admin/process/userGroupList（首屏此时 activeTab 默认为 '0'，groupType 为 '0'、isExpert 为 false）。（覆盖 `callId`: process__userGroup__c005__userGroupList）；结果：返回后 res = res.data || {}，tableData = res.list || []、num = res.count || 0，tableLoading 复位为 false，渲染组名称/成员/创建时间表格与分页；errno !== 0 时先 warning 提示 res.errmsg 并提前 return。 （证据：`src/views/process/userGroup.vue#L153-L157`, `src/views/process/userGroup.vue#L264-L279`）

## 四、用户核心交互流

### 切换用户组 / 专家组 / 单位组标签页（`flow_switch_group_tab`）
- **触发入口**：`用户组 / 专家组 / 单位组（el-tabs 标签页）` / `@tab-click="handleTabClick"`（`src/views/process/userGroup.vue#L5-L9`）
  1. 条件：无条件 → handleTabClick 将 page 重置为 1 并调用 requestList()；此时计算属性 groupType 随 activeTab 切换（用户组 '0'、单位组 '1'、专家组同样映射为 '0'），isExpert 变为 activeTab === '2'，请求参数 type 与 isExpert 随之变化。 → 结果：列表按新的组成员类型重新加载，专家组 Tab 切换为专家场景数据集，表格与分页总数同步刷新。 （`src/views/process/userGroup.vue#L130-L151`, `src/views/process/userGroup.vue#L160-L163`）

### 新增或编辑组（打开组编辑弹窗）（`flow_open_group_dialog`）
- **触发入口**：`「添加{{groupTypeName}}组」按钮 / 表格行「编辑」按钮` / `@click="editProcessGroup()" / @click="editProcessGroup(scope.row)"`（`src/views/process/userGroup.vue#L12`, `src/views/process/userGroup.vue#L28`）
- **前置条件**：「添加{{groupTypeName}}组」需按钮权限含 userGroup.addUserGroup，否则被 v-perm 置为 display:none；「编辑」需按钮权限含 userGroup.editUserGroup，否则同样隐藏
  1. 条件：仅在传入 row.id（编辑已有组）时 → editProcessGroup 先记录 this.groupId = row.id 并把弹窗标题设为 `编辑${row.groupName}`，随后 await getGroupDetail(groupId) 发起 GET /admin/process/groupDetail（id=groupId、type=groupType）；成功则 groupUserList = res.data.groupUserList || []、groupName = res.data.groupName || ''，errno !== 0 时 warning 提示 res.errmsg 后返回。（`callId`: process__userGroup__c004__groupDetail） → 结果：弹窗回填组名称与全部成员；专家组场景下 expert-user-table 通过 v-model 同步展示成员行。若 groupDetail 返回 errno !== 0，仅 warning(res.errmsg) 后提前返回，groupName 与 groupUserList 保留上一次的值，editProcessGroup 仍会继续把 setProcessUserDialog 置 true 打开弹窗。 （`src/views/process/userGroup.vue#L244-L262`）
  2. 条件：仅在未传 row（新增组，row.id 为空）时 → 把标题设为 `添加${groupTypeName}组`，清空 groupName 与 groupUserList，不发起任何接口请求。 → 结果：以空白表单进入新增模式。 （`src/views/process/userGroup.vue#L256-L260`）
  3. 条件：无条件 → 最后把 setProcessUserDialog 置为 true 打开弹窗；非专家组渲染组名称输入 + 远程搜索 + 成员 el-tag，专家组渲染 expert-user-table 与 expertSearch。 → 结果：弹窗按当前组成员类型呈现对应编辑形态（宽度 '950px' 或 '620px'）。 （`src/views/process/userGroup.vue#L38-L89`, `src/views/process/userGroup.vue#L261`）

### 远程搜索可选成员（用户或单位）（`flow_remote_search_member`）
- **触发入口**：`「添加{{groupTypeName}}：」远程搜索下拉框` / `:remote-method="searchUsers"`（`src/views/process/userGroup.vue#L46-L51`）
- **前置条件**：弹窗处于非专家组分支（v-if="!isExpert"）；已在输入框键入搜索关键词
  1. 条件：仅在搜索关键词为空（!query）时 → searchUsers 直接把 userListOption 置空并 return，不发起任何请求。 → 结果：下拉候选被清空。 （`src/views/process/userGroup.vue#L223-L227`）
  2. 条件：仅在 groupType === '0'（用户组；专家组 Tab 不进入该非专家分支）时 → params 追加 searchText = query，调用 GET /admin/process/searchUser（shId、type、searchText）；errno !== 0 时 warning 提示 res.errmsg 并 return，否则 userListOption = res.data || {} 渲染候选，label 为 `${item.name}${item.mobile ? `(${item.mobile})` : ''}`。（`callId`: process__userGroup__c002__searchUser） → 结果：下拉按手机号或姓名展示匹配的用户候选，选中后可加入成员列表。 （`src/views/process/userGroup.vue#L228-L241`, `src/views/process/userGroup.vue#L48-L50`）
  3. 条件：仅在 groupType !== '0'（单位组）时 → params 追加 companyName = query，调用 GET /admin/company/list（shId、type、companyName），以 item.companyName 作为候选 label。（`callId`: process__userGroup__c003__companyListByName） → 结果：下拉按单位名称展示匹配的单位候选。 （`src/views/process/userGroup.vue#L236-L241`, `src/views/process/userGroup.vue#L49-L50`）

### 把选中成员加入成员列表（`flow_add_member`）
- **触发入口**：`「添加」按钮 / expertSearch 的 addUser 事件` / `@click="addUser()" / @addUser="addUser"`（`src/views/process/userGroup.vue#L52`, `src/views/process/userGroup.vue#L81`）
- **前置条件**：非专家组分支需先在远程搜索下拉中选定成员（addUserId 非空）；专家组分支由 expertSearch 组件回传 item
  1. 条件：仅在未传入 item 参数时 → 按 this.addUserId 从 userListOption 中查找选中的成员对象。 → 结果：得到待加入成员；找不到则不做任何处理。 （`src/views/process/userGroup.vue#L174-L177`）
  2. 条件：仅在 item 存在且 userId = item.userId || item.id 非空时 → 先判断 groupUserList 是否已有同 id 成员，已存在则 warning `${item.username || item.name || item.companyName} 已存在` 并 return；否则 push {id: userId, name: item.username || item.name || item.companyName, mobile: item.mobile || ''}。 → 结果：成员 el-tag 列表（专家组为 expert-user-table 行）新增一条成员，重复成员被拦截。 （`src/views/process/userGroup.vue#L178-L188`）

### 移除已添加的成员（`flow_remove_member`）
- **触发入口**：`成员 el-tag 的关闭图标` / `@close="delUser(item)"`（`src/views/process/userGroup.vue#L57-L59`）
- **前置条件**：非专家组分支（成员以可关闭 el-tag 呈现）
  1. 条件：仅在 item.id 存在且能在 groupUserList 中找到同 id 项时 → 按 id 查出下标后 splice 从 groupUserList 移除该成员。 → 结果：成员标签从列表中删除。 （`src/views/process/userGroup.vue#L166-L171`）

### 保存用户组 / 单位组 / 专家组（`flow_save_group`）
- **触发入口**：`「保存」按钮` / `@click="saveProcessUser"`（`src/views/process/userGroup.vue#L86`）
- **前置条件**：已在「添加 / 编辑」弹窗内；按钮带 :loading="saveProcessUserLoading" 防重复提交
  1. 条件：仅在组名称为空时 → warning「请输入组名称」并 return。 → 结果：保存被拦截，不发请求。 （`src/views/process/userGroup.vue#L192`）
  2. 条件：仅在 groupUserList 为空（!this.groupUserList?.length）时 → warning `请选择${groupTypeName}` 并 return。 → 结果：保存被拦截，不发请求。 （`src/views/process/userGroup.vue#L194-L196`）
  3. 条件：仅在 saveProcessUserLoading 为 false 时 → 置 loading = true，组装 {shId: this.$getShId(), groupName, type: groupType, isExpert, users: groupUserList.map(item => ({userId: item.id, isLeader: item.isLeader || false, isChecker: item.isChecker || false}))}，this.groupId 非空时追加 groupId，然后调用 POST /admin/process/saveGroupUser。（`callId`: process__userGroup__c001__saveProcessGroupUser） → 结果：接口经 http.resFn(http.json(...)) 封装：errno === 0 时 resolve 为 data，页面随即弹出「保存成功」。 （`src/views/process/userGroup.vue#L197-L212`, `src/api/process.js#L337-L339`）
  4. 条件：无条件（finally 始终执行；成功后的清理仅在接口 resolve 后执行） → finally 中把 saveProcessUserLoading 复位为 false；若 await saveProcessGroupUser 成功（resFn resolve），try 内依次清空 addUserId、置 setProcessUserDialog = false 关闭弹窗、groupUserList 置空，并调用 requestList() 重新拉取列表。 → 结果：弹窗关闭，表格按当前分页重新加载并显示新增/修改后的组。 （`src/views/process/userGroup.vue#L213-L220`）

### 分页浏览组列表（`flow_pagination`）
- **触发入口**：`el-pagination（total, sizes, prev, pager, next）` / `@current-change="handleCurrentChange" / @size-change="handleSizeChange"`（`src/views/process/userGroup.vue#L33-L36`）
  1. 条件：无条件 → 翻页时 this.page = val 后 requestList()；改变每页条数时 this.pageSize = val、this.page = 1 后 requestList()，两种情况都以新的 page/limit 请求 GET /admin/process/userGroupList。 → 结果：表格刷新为新一页数据并更新 num 总数。 （`src/views/process/userGroup.vue#L281-L290`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `process__userGroup__c001__saveProcessGroupUser` | 保存 | `POST /admin/process/saveGroupUser` | `0a06fef1af8722240ccc8251e7beb2ea4f100824dc171de2581a7e9de018602f` | if (this.saveProcessUserLoading) return; | `src/views/process/userGroup.vue#L212` |
| `process__userGroup__c002__searchUser` | searchUsers | `GET /admin/process/searchUser` | `e83a92449a94dbbd903f38f7f1d3e29050ef412963fd17a005f68b4c00a8f869` | if(!query){ this.userListOption = []; return; } ; if (this.groupType === '0') | `src/views/process/userGroup.vue#L235` |
| `process__userGroup__c003__companyListByName` | searchUsers | `GET /admin/company/list` | `9249b39452c69e631e4ef3008fef8faec6d61b71d3e0841db684b9f0c1097169` | if(!query){ this.userListOption = []; return; } ; else of if (this.groupType === '0') | `src/views/process/userGroup.vue#L238` |
| `process__userGroup__c004__groupDetail` | 初始化/加载 | `GET /admin/process/groupDetail` | `2515d8fcd39ff3036882e8e9492269ea6e816aa63d10669217159c7e4d3a7df1` | - | `src/views/process/userGroup.vue#L245` |
| `process__userGroup__c005__userGroupList` | requestList | `GET /admin/process/userGroupList` | `fc66434441a32012c0f2146e00026c411e919f8d74f9172dda879394ab281479` | - | `src/views/process/userGroup.vue#L273` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `process__userGroup__c004__groupDetail` | `data.groupUserList` | `groupUserList` | 是 | - | `src/views/process/userGroup.vue#L247` |
| `process__userGroup__c004__groupDetail` | `data.groupName` | `groupName` | 是 | - | `src/views/process/userGroup.vue#L248` |
| `process__userGroup__c005__userGroupList` | `data.list` | `list` | 是 | - | `src/views/process/userGroup.vue#L276` |
| `process__userGroup__c005__userGroupList` | `data.count` | `count` | 是 | - | `src/views/process/userGroup.vue#L278` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__expert__expertUserTable`（`src/components/expert/expertUserTable.vue`，确定性：`confirmed`）
  - `comp__components__expert__expertSearch`（`src/components/expert/expertSearch.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__expert__expertUserTable`：专家组弹窗左侧挂载 expert-user-table 作为成员编辑表格（v-model="groupUserList"、:row-key、name-field="name"、:show-warning-icon="false"、:show-leader-btn="true"、:show-checker-btn="true"），成员增删与组长/审核员标记由该共享组件内部承载。（`src/views/process/userGroup.vue#L70-L77`）
- **[shared_component_open]** `comp__components__expert__expertSearch`：专家组弹窗右侧挂载 expertSearch 共享搜索组件，其 @addUser 事件把选中的成员对象回传给本页 addUser。（`src/views/process/userGroup.vue#L81`）
- **[api_mutation]** `POST /admin/process/saveGroupUser`：提交组名称与成员清单（users 仅保留 userId 及 isLeader/isChecker 标记）；groupId 存在为更新、否则为新增。（`src/views/process/userGroup.vue#L199-L212`）

- **边界/异常**：GET /admin/process/userGroupList 返回 errno !== 0 → requestList 中直接 `return this.$message.warning(res.errmsg)`，tableData 与 num 不更新，且 tableLoading 未被复位为 false（v-loading 遮罩残留在表格上，直到下一次请求成功返回才复位）。（`src/views/process/userGroup.vue#L272-L279`）
- **边界/异常**：保存时接口业务失败（resFn 内 errno !== 0） → http.resFn 统一弹出 warning（res.errmsg）并 reject；saveProcessUser 只有 try/finally 没有 catch，因此「保存成功」提示、关闭弹窗与列表刷新都不会执行，仅 finally 复位 saveProcessUserLoading。（`src/views/process/userGroup.vue#L211-L220`, `src/api/process.js#L337-L339`, `src/plugins/axios.js#L264-L284`）
- **边界/异常**：远程搜索关键词为空或用户清空输入 → searchUsers 直接清空 userListOption 并 return，不会请求 /admin/process/searchUser 与 /admin/company/list。（`src/views/process/userGroup.vue#L224-L227`）
- **边界/异常**：专家组 Tab 下查看弹窗 → v-if="!isExpert" 的组名称以外的「添加 / 成员列表 / el-tag 删除」区块整体不渲染，成员编辑改由 expert-user-table 与 expertSearch 承担；delUser 仍保留 item.id 空值与存在性校验，仅影响非专家组分支。（`src/views/process/userGroup.vue#L39-L61`, `src/views/process/userGroup.vue#L166-L171`）
- **边界/异常**：新增时未填组名称或未添加任何成员就点「保存」 → 分别 warning「请输入组名称」与 `请选择${groupTypeName}` 并阻断请求。（`src/views/process/userGroup.vue#L192-L196`）
- **边界/异常**：组列表、组详情、远程搜索或保存请求发生网络异常（http.get / http.post reject） → requestList、searchUsers、getGroupDetail、saveProcessUser 都没有 catch 分支：requestList 的 tableLoading 停在 true（v-loading 不消失）；getGroupDetail 异常会让 editProcessGroup 的 await 抛出而弹窗不打开；saveProcessUser 的 rejection 在 finally 复位 loading 后继续抛给调用方；这些 async 方法由模板或 created 直接调用，无人接收 rejection，页面无兜底（axios 拦截器提示「后台不能连接，请检查网络或联系协会易系统管理员」）。（`src/views/process/userGroup.vue#L264-L279`, `src/views/process/userGroup.vue#L223-L242`, `src/views/process/userGroup.vue#L244-L249`, `src/views/process/userGroup.vue#L251-L262`, `src/views/process/userGroup.vue#L191-L221`, `src/plugins/axios.js#L177-L197`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：专家组弹窗的成员编辑与检索行为封装在共享组件 expert-user-table（成员行、组长/审核员标记）与 expertSearch（搜索面板与 @addUser 回传）内部，本页切片未展开其内部交互；两组件在本契约中 apiCallCount 均为 0（expertSearch 内部实际会调用专家列表接口 expertList，前端路径 /expert/list 经 http.json 发起 POST，属共享组件自身请求、未计入本页 apiCalls），不涉及本页 5 条契约接口。（`src/views/process/userGroup.vue#L63-L83`, `src/components/expert/expertSearch.vue#L53-L54`, `src/components/expert/expertSearch.vue#L176-L178`）
- **[runtime_dependent]**（`refId=None`）：远程搜索成功后执行 `this.userListOption = res.data || {}`（以对象 {} 兜底），而模板用 v-for 遍历 userListOption 渲染 el-option；若后端返回的不是数组，候选渲染结果取决于运行时数据结构。（`src/views/process/userGroup.vue#L241`, `src/views/process/userGroup.vue#L48-L50`）
