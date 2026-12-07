# `/guest/companyParty` — 用户管理 > 党支部信息

- **`pageId`**：`guest__companyParty` · **菜单域**：`guest` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/guest/companyParty/list.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1779-L1786`

## 一、页面概览

「党支部信息」页（/guest/companyParty）位于「用户管理 -> 党支部信息」，用于按协会维度维护单位党支部（党支部名称、所属单位、党支部书记）。左侧菜单显隐由后端 res.path 动态重算，本路由不在免登录白名单内、须登录访问，且无 meta.adminPerm 级别拦截，登录后可通过 URL 直达。首屏 created 即调用 /admin/companyParty/list 拉取分页列表；行内「党组成员」调用 /admin/companyParty/findPartyUsers 弹出党组成员清单，「编辑」复用同一弹窗并预先取单位员工（/admin/user/staffList/{id}），「删除」二次确认后调用 /admin/companyParty/delete，弹窗内单位名称通过 /admin/user/getCompanyMembers 远程搜索候选；顶部「返回」关闭当前页签并回退上一页。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「用户管理 -> 党支部信息」进入 /guest/companyParty；也可由 guest__companyList 的「党支部」按钮（v-if="isShowCompanyParty()"）跳转，或已登录管理员直接在地址栏访问。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/guest/companyParty`） · 静态隐藏：`False`
- 本路由是 asyncRouterMap 中 /guest（meta.title「用户管理」）的子路由（meta.title「党支部信息」），未设置静态 hidden、无 meta.adminPerm，也不在 permission.js 硬编码隐藏名单内
- 运行时左侧菜单显隐由 permission.js 第 42–44 行动态重算：child.meta.hidden = child.meta.adminPerm ? ... : !checkPathExistence(role, '/guest', '/guest/companyParty')——后端角色路径返回该路径时左侧菜单显示，未返回时隐藏；只影响左侧导航渲染，不改变路由注册结果

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录 whiteList（'/printf'、'/certAutoForNode'、'/member-view-iframe'、'/audit-user-iframe'、'/subFormList'）内；beforeEach 在 !getShId() || !getAdminId() || !getAuthorization() 时统一重定向 /login
- 登录后 ChamberDetail 成功即 router.addRoutes 全量注册动态路由，beforeEach 仅用 to.matched 逐层查找 meta.adminPerm 做管理员级别拦截；本路由无 adminPerm，故不做级别重定向，也不依据后端菜单路径阻断 URL 直达（菜单路径只影响第一层左侧菜单显隐）

### 2.3 页内控件门控（`uiElementGuards`）
- 弹窗标题按模式切换：:title="`${ isAdd ? '添加' : '修改'}党支部信息`"，新增与编辑共用同一个 el-dialog（:visible.sync="dialogVis"）
- 「单位名称」el-select 带 :disabled="!isAdd"：编辑态（isAdd === false）禁用单位选择，避免把已有党支部挂到别的单位；选择控件同时配置 :remote-method="remoteMethodCompanyName" 与 @change / @blur 都触发 handleChangeCompanyName
- 「单位名称」与「党支部名称」两个 el-form-item 标记 required；党支部名称 el-input 限制 maxlength="50" 并在 onkeyup 中用 value.replace(/[,.，。\\\/%\$]/g,'') 过滤特殊字符
- 「党支部书记」下拉选项来自 staffList（当前所选单位的员工），label 为 `${item.username || '未知用户'}  ${item.jobName ? '(' + item.jobName + ')' : '' }`，可 clearable
- 弹窗「确 定」按钮带 v-preventReClick 指令，防止重复点击重复提交，「取 消」仅置 dialogVis = false
- 「党支部书记」列为空时展示「暂无」（<span>{{ scope.row.partyUserName || '暂无' }}</span>）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：7 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 7 处前端调用点全部命中后端契约（共 7 条路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 中直接调用 this.getList()：组装 {shId: this.$getShId(), page: this.page, size: this.size} 后 await companyPartyList(params)。（覆盖 `callId`: guest__companyParty__c007__companyPartyList）；结果：成功时 this.list = res.data?.list || []、this.total = res.data?.count || 0（顶部「总数」同步）；errno !== 0 时仅 $message.warning(res.errmsg)，列表保持空。 （证据：`src/views/guest/companyParty/list.vue#L126-L128`, `src/views/guest/companyParty/list.vue#L278-L288`）

## 四、用户核心交互流

### 新增党支部（打开添加弹窗）（`flow_add_party`）
- **触发入口**：`顶部「添加」按钮` / `@click="addForm"`（`src/views/guest/companyParty/list.vue#L7`）
- **前置条件**：无按钮级权限指令，登录即可见
  1. 条件：无条件 → addForm() 把 addObj 重置为 {id: '', partyName: '', partyUserId: -1, companyName: '', partyUserName: ''}，置 isAdd = true 后打开 dialogVis 弹窗，标题显示「添加党支部信息」。 → 结果：弹出空白表单；因 isAdd 为 true，「单位名称」下拉可选。addForm 只重置 addObj，不清空 staffList / companyNameList：「党支部书记」下拉沿用上一次编辑或上一次选定单位时 getStaffList 拉到的员工候选（首次进入页面时为空数组），「单位名称」下拉也可能先显示上一次远程搜索的残留候选。 （`src/views/guest/companyParty/list.vue#L259-L269`, `src/views/guest/companyParty/list.vue#L105-L124`, `src/views/guest/companyParty/list.vue#L235-L237`）

### 编辑党支部（回填并预取单位员工）（`flow_edit_party`）
- **触发入口**：`行内「编辑」按钮` / `@click="clickUpdate(scope.row)"`（`src/views/guest/companyParty/list.vue#L29`）
- **前置条件**：row.companyId 非空，否则 clickUpdate 直接 return（该行不响应）
  1. 条件：row.companyId 非空 → clickUpdate(row) 先以 JSON.parse(JSON.stringify({...row, id: row.companyId})) 深拷贝行数据到 addObj（含 id、partyName、companyName、partyUserName 等），再调用 this.getStaffList()、置 isAdd = false、打开 dialogVis 弹窗（标题显示「修改党支部信息」）。 → 结果：表单回填该党支部现有信息，「单位名称」因 :disabled="!isAdd" 被禁用，仅可改党支部名称与书记。 （`src/views/guest/companyParty/list.vue#L144-L152`, `src/views/guest/companyParty/list.vue#L38-L46`）
  2. 条件：addObj.id 非空（上一步已由 row.companyId 赋值） → getStaffList() 先清空 staffList，再以 {shId, id: this.addObj.id, pageNum: 1, pageSize: 10000} 调用 specificCallbookList 取该单位全部员工作为「党支部书记」候选。（`callId`: guest__companyParty__c006__specificCallbookList） → 结果：成功时 staffList = (res.data.list || []).filter(item => item.username)；errno === 401 且 errmsg === '没有数据了' 时改用顶层 res.list 过滤；其他错误 $message.warning(res.errmsg)。 （`src/views/guest/companyParty/list.vue#L235-L257`）

### 远程搜索并选择所属单位（`flow_search_company_name`）
- **触发入口**：`「请输入单位名称」下拉（remote 远程搜索）` / `:remote-method="remoteMethodCompanyName" / @change="handleChangeCompanyName"`（`src/views/guest/companyParty/list.vue#L41-L46`）
- **前置条件**：仅新增态可用（:disabled="!isAdd"）；单位名称候选来源 /admin/user/getCompanyMembers，最终提交的 addObj.id 取候选的 id 字段
  1. 条件：if (!query) 不成立（输入了非空关键字） → remoteMethodCompanyName(query) 先组装 {shId, company: query.toString()} 并同步 this.addObj.companyName = query，再调用 getCompanyList(params)，成功后把 res.data 映射为 [{value: item.companyName, label: item.companyName, id: `${item.id}`}]。（`callId`: guest__companyParty__c005__getCompanyList） → 结果：下拉候选更新为匹配的单位名称；query 为空时清空 companyNameList 并 return（不发请求），errno !== 0 时直接 return 不更新候选。 （`src/views/guest/companyParty/list.vue#L210-L234`, `src/views/guest/companyParty/list.vue#L41-L46`）
  2. 条件：已选中候选（@change 触发时 val 为选中值；@blur 也绑定同一处理函数，但 el-select 的 blur 事件参数是原生 FocusEvent 而非选中值，靠查找谓词第二项 v.value === this.addObj.companyName 命中当前候选） → handleChangeCompanyName(val) 在 companyNameList 中按 v.value === val || v.value === this.addObj.companyName 查找命中项：命中则 addObj.id = companyItem.id 并立即调用 getStaffList() 拉取该单位员工。（`callId`: guest__companyParty__c006__specificCallbookList） → 结果：「党支部书记」下拉被填充为该单位员工；未命中候选时清空 addObj 的 id / companyName / partyUserId / partyUserName 且不请求员工列表。已选中单位后单位下拉再次聚焦并失焦时（ElSelect 只静默抑制选中选项那一次的 blur，之后的 blur 会正常触发），blur 路径会按 addObj.companyName 命中同一候选并重复调用 getStaffList，同一员工列表接口会被重复发起。 （`src/views/guest/companyParty/list.vue#L196-L209`, `src/views/guest/companyParty/list.vue#L235-L257`）

### 选择党支部书记（回填 partyUserId）（`flow_select_party_secretary`）
- **触发入口**：`「请选择党支部书记」下拉` / `@change="handleChangeUserName"`（`src/views/guest/companyParty/list.vue#L57-L62`）
- **前置条件**：staffList 非空（需先选定单位，由 getStaffList 拉取）
  1. 条件：无条件 → handleChangeUserName(val) 在 staffList 中按 v.username === val 查找：命中且有 userId 时写入 addObj.partyUserId = userItem.userId；未命中则把 partyUserId 复位 -1 并清空 partyUserName。 → 结果：提交前 partyUserId 与 partyUserName 保持一一对应；清空下拉时 partyUserId 回落为 -1，表示不指定党支部书记。 （`src/views/guest/companyParty/list.vue#L185-L194`, `src/views/guest/companyParty/list.vue#L57-L63`）

### 查看党组成员清单（`flow_show_party_members`）
- **触发入口**：`行内「党组成员」按钮` / `@click="showPartyList(scope.row)"`（`src/views/guest/companyParty/list.vue#L28`）
- **前置条件**：row.companyId 非空，否则 showPartyList 直接 return
  1. 条件：row.companyId 非空 → showPartyList(row) 先清空 partyUserList，再 await findPartyUsers({shId: this.$getShId(), companyId: row?.companyId})；成功时把返回数组逐项补上 partyName: row?.partyName 后赋给 partyUserList，并打开 partyVis 弹窗。（`callId`: guest__companyParty__c004__findPartyUsers） → 结果：弹窗「党组成员」表格展示序号、党支部名称、姓名、单位名称、政治面貌；errno !== 0 时 return this.$message.warning(res.errmsg) 且不打开弹窗。 （`src/views/guest/companyParty/list.vue#L168-L183`, `src/views/guest/companyParty/list.vue#L72-L86`）

### 提交添加/修改党支部（`flow_submit_party`）
- **触发入口**：`弹窗底部「确 定」按钮` / `@click="addParty"（v-preventReClick）`（`src/views/guest/companyParty/list.vue#L66`）
- **前置条件**：弹窗已打开且已填写党支部名称、所属单位（新增态还需选择单位与可选书记）；提交体为 {...addObj, shId: this.$getShId()}
  1. 条件：按 isAdd 选择接口：isAdd 为 true 走 companyPartyCreate，为 false 走 companyPartyUpdate → addParty() 先取 let API = this.isAdd ? companyPartyCreate : companyPartyUpdate，再 await API({...this.addObj, shId: this.$getShId()})；用 $message[res.errno === 0 ? 'success' : 'warning'](res.errmsg) 反馈。（`callId`: guest__companyParty__c001__companyPartyCreate, guest__companyParty__c002__companyPartyUpdate） → 结果：res.errno === 0 时关闭弹窗并调用 getList() 刷新列表；非 0 时弹窗保留并给出告警文案。 （`src/views/guest/companyParty/list.vue#L131-L142`）

### 删除党支部（`flow_delete_party`）
- **触发入口**：`行内「删除」按钮` / `@click="clickDel(scope.row)"`（`src/views/guest/companyParty/list.vue#L30`）
- **前置条件**：row.companyId 非空，否则 clickDel 直接 return；$confirm('您确定要删除该党支部吗？删除后关联数据会丢失且不可恢复，请谨慎操作！', '提示', {type: 'warning'}) 二次确认
  1. 条件：用户在二次确认中点击「确定」 → clickDel(row) 在 try 块中 await $confirm 通过后，调用 companyPartyDelete({shId: this.$getShId(), id: row.companyId})。（`callId`: guest__companyParty__c003__companyPartyDelete） → 结果：按 res.errno === 0 提示成功或告警，成功时 getList() 刷新列表；用户点「取消」时 $confirm reject 被外层 catch 吞掉，静默不发请求。 （`src/views/guest/companyParty/list.vue#L154-L166`）

### 翻页与切换每页条数（`flow_pagination`）
- **触发入口**：`分页条（total, sizes, prev, pager, next）` / `@current-change="getList" / @size-change="refreshList"`（`src/views/guest/companyParty/list.vue#L34-L36`）
- **前置条件**：page-sizes 取自全局混入 commonMixins 的 pageSizeArrayMixin（[10, 20, 50, 100]）
  1. 条件：点击页码/上一页/下一页（current-change）时 → :current-page.sync 先写回 this.page，随后直接以该页调用 getList() 请求 /admin/companyParty/list。（`callId`: guest__companyParty__c007__companyPartyList） → 结果：表格切换到目标页，序号列按 scope.$index + 1 重新编号。 （`src/views/guest/companyParty/list.vue#L34-L36`, `src/views/guest/companyParty/list.vue#L278-L288`）
  2. 条件：切换每页条数（size-change）时 → refreshList() 先把 this.page 置为 1，再调用 getList()，避免停留在越界页码。（`callId`: guest__companyParty__c007__companyPartyList） → 结果：以新 size 从第 1 页重新加载列表。 （`src/views/guest/companyParty/list.vue#L270-L273`）

### 返回上一页（`flow_return_parent_page`）
- **触发入口**：`顶部「返回」按钮` / `@click="returnParentPage"`（`src/views/guest/companyParty/list.vue#L8`）
- **前置条件**：依赖浏览器历史记录：若本页是首次打开的入口页，go(-1) 不会发生实际跳转，仅关闭页签
  1. 条件：无条件 → returnParentPage() 先调用 this.$closeTagView() 关闭当前路由页签（内部 commit('SET_NEED_REFRESH', true) 并 dispatch('delVisitedViews', view)），随后 this.$router.go(-1) 返回上一页（回退）。 → 结果：页签被移除并回退到来源页面（通常为 /guest/companyList）；页签移除后再次进入会重新初始化。 （`src/views/guest/companyParty/list.vue#L274-L277`, `src/common/index.js#L250-L260`, `src/views/guest/companyParty/list.vue#L8`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `guest__companyParty__c001__companyPartyCreate` | 确 定 | `POST /admin/companyParty/create` | `1729c955974d46e69c1d72d0184af946f8b7ac23bcffeb35487cc1b9cecaa4b0` | if (this.isAdd) | `src/views/guest/companyParty/list.vue#L133-L136` |
| `guest__companyParty__c002__companyPartyUpdate` | 确 定 | `POST /admin/companyParty/update` | `1e55b8deeb3a7a387c87be43e70ef452afb4df4c4b2ffc23ab41ab35cb335b76` | else of if (this.isAdd) | `src/views/guest/companyParty/list.vue#L133-L136` |
| `guest__companyParty__c003__companyPartyDelete` | 删除 | `POST /admin/companyParty/delete` | `587fbfe2071a8b843dd774d449ef56bb60f36652d88c1d53f51e72886aed1def` | if(!row.companyId) return; | `src/views/guest/companyParty/list.vue#L160` |
| `guest__companyParty__c004__findPartyUsers` | 党组成员 | `GET /admin/companyParty/findPartyUsers` | `55cd5f4b58c8a6de75e8497cf986fb6134f325feaf4d14f74fc20c94214b16a7` | if(!row.companyId) return; | `src/views/guest/companyParty/list.vue#L172-L175` |
| `guest__companyParty__c005__getCompanyList` | remoteMethodCompanyName | `GET /admin/user/getCompanyMembers` | `3d4796cbe86cf18db32e2f46d7bcf515135208f20e95d561efac90d568ea382f` | if (!query) { this.companyNameList = []; return } | `src/views/guest/companyParty/list.vue#L222` |
| `guest__companyParty__c006__specificCallbookList` | getStaffList | `GET /admin/user/staffList/{*}` | `57ddff62e5cd44e264ca160b57fb7819569d3ef7363234a30af65adb570cfab2` | if(!this.addObj.id) return; | `src/views/guest/companyParty/list.vue#L239-L244` |
| `guest__companyParty__c007__companyPartyList` | 初始化/加载 | `GET /admin/companyParty/list` | `ae3198a74757bea34ef657cbca7a16095c93ee8acbf23d808ca1da26228717b8` | - | `src/views/guest/companyParty/list.vue#L279-L283` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `guest__companyParty__c006__specificCallbookList` | `data.list` | `list` | 是 | - | `src/views/guest/companyParty/list.vue#L255` |
| `guest__companyParty__c007__companyPartyList` | `data.list` | `list` | 是 | - | `src/views/guest/companyParty/list.vue#L286` |
| `guest__companyParty__c007__companyPartyList` | `data.count` | `count` | 是 | - | `src/views/guest/companyParty/list.vue#L287` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/guest/companyParty/list.vue#L276`）

## 七、副作用与异常边界

- **[vuex_write]** `Vuex:tagsView.visitedViews`：「返回」按钮经 $closeTagView() 关闭当前页签：commit('SET_NEED_REFRESH', true) 标记刷新，并 dispatch('delVisitedViews', view) 从 visitedViews 中移除本页。（`src/views/guest/companyParty/list.vue#L274-L277`, `src/common/index.js#L250-L260`）
- **[route_navigation]** `返回上一页（$router.go(-1)）`：returnParentPage 在关闭页签后执行 this.$router.go(-1) 回退到来源页面，不携带 query。（`src/views/guest/companyParty/list.vue#L274-L277`）
- **[api_mutation]** `/admin/companyParty/delete`：删除党支部为不可逆写操作，删除标识取自行数据 companyId（请求体 {shId, id: row.companyId}），成功后重新拉取列表。（`src/views/guest/companyParty/list.vue#L154-L166`）

- **边界/异常**：行内点击「编辑」「党组成员」「删除」但该行 row.companyId 为空 → clickUpdate / showPartyList / clickDel 首行均为 if(!row.companyId) return，按钮点击无任何反应（不弹窗、不请求）。（`src/views/guest/companyParty/list.vue#L145`, `src/views/guest/companyParty/list.vue#L155`, `src/views/guest/companyParty/list.vue#L169`）
- **边界/异常**：getStaffList 被调用时 this.addObj.id 为空（尚未选定单位） → 先把 staffList 置空再 if(!this.addObj.id) return，因此「党支部书记」下拉为空且不发请求。（`src/views/guest/companyParty/list.vue#L235-L237`）
- **边界/异常**：/admin/user/staffList/{id} 返回 errno !== 0 → errno === 401 && errmsg === '没有数据了' 时用顶层 res.list 过滤 username 兜底填充；其他 errno 时 $message.warning(res.errmsg) 并保持 staffList 为空。（`src/views/guest/companyParty/list.vue#L244-L256`）
- **边界/异常**：远程搜索单位名称时关键字为空（query 为假值） → remoteMethodCompanyName 把 companyNameList 置空后 return，不请求 /admin/user/getCompanyMembers。（`src/views/guest/companyParty/list.vue#L217-L220`）
- **边界/异常**：选中的单位名称在候选列表中不存在（手动输入未命中） → handleChangeCompanyName 清空 addObj.id / companyName / partyUserId / partyUserName，不拉取员工列表；其后的 if(this?.addObj?.companyName) return this.$message.warning('请选择系统存在的单位名称！') 因上一行已把 companyName 置空而恒为假，该提示不可达（死代码），用户不会看到该告警。（`src/views/guest/companyParty/list.vue#L196-L209`）
- **边界/异常**：showPartyList 调用 /admin/companyParty/findPartyUsers 返回 errno !== 0 → return this.$message.warning(res.errmsg)，partyVis 弹窗不打开，partyUserList 保持为空数组。（`src/views/guest/companyParty/list.vue#L171-L183`）
- **边界/异常**：/admin/companyParty/list 返回 errno !== 0 → getList 仅 $message.warning(res.errmsg)，list 与 total 不被覆盖（首屏保持空数组与 0，顶部显示「总数： 0」）。（`src/views/guest/companyParty/list.vue#L278-L288`）
- **边界/异常**：addParty 提交的 companyPartyCreate / companyPartyUpdate → 二者通过 let API = this.isAdd ? companyPartyCreate : companyPartyUpdate 间接调用，未被本页契约 apiCalls 登记（契约只登记 5 条直连调用），但确属真实提交入口，失败时按 res.errmsg 告警且保留弹窗。（`src/views/guest/companyParty/list.vue#L91-L97`, `src/views/guest/companyParty/list.vue#L131-L142`）
- **边界/异常**：本页为首次打开的入口页（无浏览器历史）时点击「返回」 → $closeTagView() 仍会移除页签，但 this.$router.go(-1) 无历史可回退，页面可能停留原处（仅页签被关闭）。（`src/views/guest/companyParty/list.vue#L274-L277`）
- **边界/异常**：「添加/修改党支部信息」弹窗的必填项（单位名称 / 党支部名称）未填写就点「确 定」 → el-form 未绑定 model/rules，addParty 内也无必填校验（契约 formValidationRules 为空），required 只是 el-form-item 的标签标记；点击「确 定」会直接以空字段调用 companyPartyCreate / companyPartyUpdate，是否拒绝由后端决定。（`src/views/guest/companyParty/list.vue#L38-L69`, `src/views/guest/companyParty/list.vue#L131-L142`）
- **边界/异常**：接口发生网络/HTTP 层失败（axios 拦截器 reject，非业务 errno）时 → 本页 api 封装均非 http.resFn（create/update 走 http.json，其余走 http.get/http.post），业务 errno !== 0 会正常 resolve；网络层 reject 时：getList 未接 catch，列表保持上一次结果（首屏为空、顶部「总数」为 0）；addParty 未接 catch，弹窗保留且无本页提示；getStaffList 与 remoteMethodCompanyName 的 .then 链无 catch，员工/单位候选保持原样；clickDel 的空 catch 会把删除请求的 rejection 一并吞掉（不刷新列表、无本页提示）。上述网络失败在页面层均无额外提示，仅由全局 axios 拦截器统一提示「后台不能连接，请检查网络或联系协会易系统管理员」（401/556 状态改走登录过期清理）。（`src/views/guest/companyParty/list.vue#L278-L288`, `src/views/guest/companyParty/list.vue#L131-L142`, `src/views/guest/companyParty/list.vue#L235-L257`, `src/views/guest/companyParty/list.vue#L210-L234`, `src/views/guest/companyParty/list.vue#L154-L166`, `src/plugins/axios.js#L177-L196`）

## 八、待核实项与不确定性

- **[other]**（`refId=None`）：页内两个弹窗均为本地 el-dialog（:visible.sync="dialogVis" 的表单弹窗与 :visible.sync="partyVis" 的党组成员弹窗），本页未引用共享组件也未唤起全局抽屉；局部混入 src/common/mixin.js 只提供公共 data 与工具方法，不产生额外网络请求。（`src/views/guest/companyParty/list.vue#L104`, `src/views/guest/companyParty/list.vue#L38-L86`）
- **[runtime_dependent]**（`refId=None`）：党组成员弹窗数据完全取自 /admin/companyParty/findPartyUsers 返回值，前端只补 partyName，无二次筛选或分页；党组成员实际人数与排序由后端返回顺序决定。（`src/views/guest/companyParty/list.vue#L172-L183`）
