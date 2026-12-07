# `/user/memberFollowUserList` — 会员管理 > 跟进记录历史

- **`pageId`**：`user__memberFollowUserList` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/member/memberFollow/memberFollowUserList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1585-L1593`

## 一、页面概览

该页面为「会员管理 / 跟进记录历史」子页（`/user/memberFollowUserList`），静态配置 `meta.hidden: true` 不在左侧导航展示，路由守卫仅校验登录态且不按后端菜单 `res.path` 拦截 URL 直达。首屏读取 `subjectId` 与 `type`（`0` 个人 / `1` 单位 / `2` 会员），加载管理员列表（`GET /admin/chamber_admin/adminList`）、启用中的跟进类型（`GET /admin/memberFollow/type/list`）及对应主体的跟进历史列表。支持按跟进人与日期筛选、跳转跟进类型设置页（`user__memberFollowType`）、在弹窗中借助共享组件 `form-list`（`comp__components__xhyForm__formList`）与 `chose-member-user`（`comp__components__util__choseMemberUser`）新增/编辑动态表单跟进记录、删除单条跟进记录（`POST /admin/memberFollow/delete`），以及点击「返回」退回上一页。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 跟进记录历史」（`/user/memberFollowUserList`），通常由上游会员/用户/单位管理页携带 `subjectId` 与 `type` 查询参数跳转进入。
- **URL 参数**：`subjectId`：跟进目标主体 ID（`type=0` 为 `userId`，`type=1` 为 `companyId`，`type=2` 为 `memberId`），为空时首屏不拉取历史跟进列表。；`type`：主体类型（转为数字，默认 `0`）：`0` 个人、`1` 单位、`2` 会员，决定查询与新增接口分支。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/memberFollowUserList`） · 静态隐藏：`True`
- 路由静态声明 `meta.hidden: true`，不直接作为左侧菜单常驻项展示。
- 动态菜单处理 `getAddRoute` 依据后端返回的 `res.path` 维护菜单可见性；本路由无 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，访问前必须处于已登录态，未登录将重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接通过 URL 访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 新增/编辑跟进记录弹窗标题按 `form.id ? '编辑' : '添加'` 切换；编辑已有记录时「类型」下拉框被禁用（`:disabled="!!form.id"`）。
- 弹窗内动态表单 `<form-list :disabled="false">` 仅在 `v-if="showVis && formId"`（弹窗打开且所选跟进类型绑定了 `formId`）时渲染。
- 顶部跟进人筛选下拉仅包含 `getUserAdminList` 返回中 `item.isAdmin * 1 < 3`（非超管级别）的管理员账号。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：8 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 8 处前端调用点全部命中后端契约（共 8 条路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：仅在 `$route.query.subjectId` 非空时 → 读取 `subjectId` 与 `type` 后调用 `getRequestList()`，按 `type` 动态选择 `memberFollowListByMember`（`type === 2`）或 `memberFollowList`（`type === 0 / 1`）分页拉取历史跟进记录。（覆盖 `callId`: user__memberFollowUserList__c007__memberFollowList, user__memberFollowUserList__c008__memberFollowListByMember）；结果：更新 `followList`、`total` 以及顶部主体名称 `showName`（`type === 0` 取 `userName`，其余取 `companyName`）；非 0 警告 `res.errmsg`。 （证据：`src/views/member/memberFollow/memberFollowUserList.vue#L145-L151`, `src/views/member/memberFollow/memberFollowUserList.vue#L283-L308`）
2. **[created]** 条件：无条件 → 调用 `getAdminList()` 携带 `shId` 请求 `getUserAdminList` 获取管理员名单并过滤 `item.isAdmin * 1 < 3`。（覆盖 `callId`: user__memberFollowUserList__c002__getUserAdminList）；结果：填充顶部「选择跟进人」筛选下拉列表 `allocateAdminList`。 （证据：`src/views/member/memberFollow/memberFollowUserList.vue#L152`, `src/views/member/memberFollow/memberFollowUserList.vue#L179-L185`）
3. **[created]** 条件：无条件 → 调用 `getTypeList()` 携带 `page: 1`、`size: 1000`、`shId`、`isOpen: true` 请求 `memberFollowTypeList` 拉取已开启的跟进类型列表。（覆盖 `callId`: user__memberFollowUserList__c001__memberFollowTypeList）；结果：成功时将 `data.list` 写入 `formTypeList` 供弹窗「类型」下拉选择；失败警告提示 `res.errmsg`。 （证据：`src/views/member/memberFollow/memberFollowUserList.vue#L153`, `src/views/member/memberFollow/memberFollowUserList.vue#L164-L178`）

## 四、用户核心交互流

### 按跟进人、日期筛选与分页查看跟进历史（`filter_and_paginate_follow_list`）
- **触发入口**：`选择跟进人 / 选择跟进时间 / 分页器` / `@change="_search" / @size-change="handleSizeChange" / @current-change="getRequestList"`（`src/views/member/memberFollow/memberFollowUserList.vue#L6-L14`, `src/views/member/memberFollow/memberFollowUserList.vue#L43-L53`）
- **前置条件**：`subjectId` 已初始化。
  1. 条件：筛选条件变化、调整每页条数或翻页时 → 调用 `getRequestList()` 携带 `query` 参数并按 `type` 路由至 `memberFollowList` 或 `memberFollowListByMember` 查询跟进列表（搜索场景传入 `'search'` 保持原 `showName` 不变）。 → 结果：表格 `followList` 与分页 `total` 刷新。 （`src/views/member/memberFollow/memberFollowUserList.vue#L187-L190`, `src/views/member/memberFollow/memberFollowUserList.vue#L283-L313`）

### 新增或修改跟进记录（含动态表单与跟进人选择）（`create_or_edit_follow_record`）
- **触发入口**：`顶部「新增」 / 行操作列「修改」 / 类型选择 / 跟进人搜索 / 弹窗「确 定」` / `@click="add()" / @click="editFollow(scope.row)" / @change="changeTypeId" / @change="handleChoseMemberUserChange" / @click="saveInfo"`（`src/views/member/memberFollow/memberFollowUserList.vue#L16`, `src/views/member/memberFollow/memberFollowUserList.vue#L37`, `src/views/member/memberFollow/memberFollowUserList.vue#L55-L88`）
- **前置条件**：若所选跟进类型关联了 `formId`，提交前需通过 `FormUtils.getFormValidationResult(this.$refs.visitVis)` 动态表单校验。
  1. 条件：点击「新增」（`add()`）或行内「修改」（`editFollow(row)`，需 `row.id` 存在）时 → 新增时默认填入当前登录管理员与当前时间并清空 `form.id`/`formId`/`answersList`；修改时回填行数据并在 `row.formId` 存在时调用 `FormUtils.getFirstFieldList({ formId, recordId: row.id })` 异步拉取原表单答案，随后打开弹窗。 → 结果：弹窗展示时间、类型、动态表单 `form-list`（若有 `formId`）及跟进人选择器 `chose-member-user`。 （`src/views/member/memberFollow/memberFollowUserList.vue#L73-L81`, `src/views/member/memberFollow/memberFollowUserList.vue#L196-L205`, `src/views/member/memberFollow/memberFollowUserList.vue#L248-L267`）
  2. 条件：新增态切换「类型」或重新搜索选择跟进人时 → `changeTypeId(id)` 根据所选类型更新 `formId` 并调用 `this.$refs.visitVis.getConfigList()` 刷新动态表单字段；`handleChoseMemberUserChange(value)` 同步更新 `form.adminId` 与 `form.adminName`。 → 结果：弹窗内动态字段与选中跟进人实时更新。 （`src/views/member/memberFollow/memberFollowUserList.vue#L157-L163`, `src/views/member/memberFollow/memberFollowUserList.vue#L207-L210`）
  3. 条件：点击「确 定」且（存在 `formId` 时）动态表单校验通过（返回值不为 `-1`）时 → 执行 `saveInfo()` 组装参数（`type === 2` 时改传 `memberIds: [this.subjectId]`），按 `params.id ? memberFollowUpdate : (this.type === 2 ? memberFollowCreateByMember : memberFollowCreate)` 动态选择接口提交 JSON 序列化参数。（`callId`: user__memberFollowUserList__c003__memberFollowCreate, user__memberFollowUserList__c004__memberFollowCreateByMember, user__memberFollowUserList__c005__memberFollowUpdate） → 结果：按 `res.errno === 0` 展示成功或警告提示；成功时关闭弹窗并调用 `getRequestList()` 刷新列表。 （`src/views/member/memberFollow/memberFollowUserList.vue#L212-L246`）

### 点击弹窗「设置」跳转跟进类型配置页（`navigate_follow_type_settings`）
- **触发入口**：`弹窗内类型右侧「设置」` / `@click="addQuest()"`（`src/views/member/memberFollow/memberFollowUserList.vue#L70`）
- **前置条件**：新增/编辑跟进记录弹窗处于打开状态。
  1. 条件：点击「设置」按钮时 → 执行 `addQuest()` 调用 `$router.push({ path: '/user/memberFollowType' })` 跳转至跟进类型管理页。 → 结果：路由切换至 `/user/memberFollowType` 配置跟进类型与表单模板。 （`src/views/member/memberFollow/memberFollowUserList.vue#L191-L195`）

### 删除单条跟进记录（`delete_follow_record`）
- **触发入口**：`行操作列「删除」` / `@click="delFollow(scope.row)"`（`src/views/member/memberFollow/memberFollowUserList.vue#L38`）
- **前置条件**：`row.id` 存在且通过 `$confirm('您确定要删除该跟进记录吗？删除后关联数据会丢失且不可恢复，请谨慎操作！')` 二次确认。
  1. 条件：用户在确认弹窗中点击确定时 → 调用 `memberFollowDelete({ id: row.id })` 执行删除。（`callId`: user__memberFollowUserList__c006__memberFollowDelete） → 结果：展示结果消息；成功时关闭弹窗、校正页码并调用 `getRequestList()` 刷新跟进列表。 （`src/views/member/memberFollow/memberFollowUserList.vue#L268-L281`）

### 关闭标签并返回上一页（`return_previous_page`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/member/memberFollow/memberFollowUserList.vue#L17`）
  1. 条件：点击顶部「返回」按钮时 → 调用 `this.$closeTagView()` 并执行 `this.$router.go(-1)` 返回上一页。 → 结果：退回进入跟进记录历史前的页面。 （`src/views/member/memberFollow/memberFollowUserList.vue#L336-L339`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__memberFollowUserList__c001__memberFollowTypeList` | getTypeList | `GET /admin/memberFollow/type/list` | `ad40cb3d5fb8c0188219bc8755cebf27b2c4711dcd74d0be1f4a3b9580f7fe33` | - | `src/views/member/memberFollow/memberFollowUserList.vue#L171` |
| `user__memberFollowUserList__c002__getUserAdminList` | getAdminList | `GET /admin/chamber_admin/adminList` | `d09b491399c73a760aa2880867b48e8d03d41c85fff3c914d6cab92c46d61963` | - | `src/views/member/memberFollow/memberFollowUserList.vue#L180` |
| `user__memberFollowUserList__c003__memberFollowCreate` | 确 定 | `POST /admin/memberFollow/create` | `ec10d8cf7386af6e0c29e36e17419b34d5bdc75d9f229779c20e920ece1dcaf2` | else of if (params.id) ; else of if (this.type === 2) | `src/views/member/memberFollow/memberFollowUserList.vue#L239` |
| `user__memberFollowUserList__c004__memberFollowCreateByMember` | 确 定 | `POST /admin/memberFollow/createByMember` | `c895f5fd0faceb00385bf029f5a3868053b3d8d8f81e252176b7ac5092749fc6` | else of if (params.id) ; if (this.type === 2) | `src/views/member/memberFollow/memberFollowUserList.vue#L239` |
| `user__memberFollowUserList__c005__memberFollowUpdate` | 确 定 | `POST /admin/memberFollow/update` | `7d0dece76915fd192d00bf2265411b4b2ecb4623cec663a61d7cadb26700099b` | if (params.id) | `src/views/member/memberFollow/memberFollowUserList.vue#L239` |
| `user__memberFollowUserList__c006__memberFollowDelete` | 删除 | `POST /admin/memberFollow/delete` | `a0077c2492f1a02ee399a44513e21a772a85c2a98d255303e7876955ab297e29` | if (!row.id) return; | `src/views/member/memberFollow/memberFollowUserList.vue#L272` |
| `user__memberFollowUserList__c007__memberFollowList` | getRequestList | `GET /admin/memberFollow/list` | `3a6f67f463c8ad3dc876ac65ed940b5325f07efe7b93137052c1f11457a42697` | - | `src/views/member/memberFollow/memberFollowUserList.vue#L299` |
| `user__memberFollowUserList__c008__memberFollowListByMember` | getRequestList | `GET /admin/memberFollow/listByMember` | `7fd1a0c9b550c1316ea44d23f8b3c731f92ec368958d5fbc3933bddb7cedd9cc` | else of if (this.type === 0) ; else of if (this.type === 1) ; if (this.type === 2) | `src/views/member/memberFollow/memberFollowUserList.vue#L299` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `user__memberFollowUserList__c001__memberFollowTypeList` | `data.list` | `list` | 是 | - | `src/views/member/memberFollow/memberFollowUserList.vue#L175` |
| `user__memberFollowUserList__c007__memberFollowList` | `data.list` | `list` | 是 | - | `src/views/member/memberFollow/memberFollowUserList.vue#L302` |
| `user__memberFollowUserList__c007__memberFollowList` | `data.total` | `total` | 是 | - | `src/views/member/memberFollow/memberFollowUserList.vue#L303` |
| `user__memberFollowUserList__c007__memberFollowList` | `data.userName` | `userName` | 是 | - | `src/views/member/memberFollow/memberFollowUserList.vue#L306` |
| `user__memberFollowUserList__c007__memberFollowList` | `data.companyName` | `companyName` | 是 | - | `src/views/member/memberFollow/memberFollowUserList.vue#L306` |
| `user__memberFollowUserList__c008__memberFollowListByMember` | `data.list` | `list` | 是 | - | `src/views/member/memberFollow/memberFollowUserList.vue#L302` |
| `user__memberFollowUserList__c008__memberFollowListByMember` | `data.total` | `total` | 是 | - | `src/views/member/memberFollow/memberFollowUserList.vue#L303` |
| `user__memberFollowUserList__c008__memberFollowListByMember` | `data.userName` | `userName` | 是 | - | `src/views/member/memberFollow/memberFollowUserList.vue#L306` |
| `user__memberFollowUserList__c008__memberFollowListByMember` | `data.companyName` | `companyName` | 是 | - | `src/views/member/memberFollow/memberFollowUserList.vue#L306` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__formList`（`src/components/xhyForm/formList.vue`，确定性：`conditional`）
  - `comp__components__util__choseMemberUser`（`src/components/util/choseMemberUser.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `user__memberFollowType`（参数：无，`src/views/member/memberFollow/memberFollowUserList.vue#L192-L194`）
  - `go` → `-1`（参数：无，`src/views/member/memberFollow/memberFollowUserList.vue#L338`）

## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/memberFollow/delete`：删除单条会员/用户/单位跟进记录及其关联数据。（`src/views/member/memberFollow/memberFollowUserList.vue#L272`）
- **[api_mutation]** `src/api/member.js#memberFollowCreate`：通过动态变量 `api` 在提交时调用 `memberFollowCreate` / `memberFollowCreateByMember` / `memberFollowUpdate` 写入或更新跟进记录及表单答案。（`src/views/member/memberFollow/memberFollowUserList.vue#L238-L239`）
- **[route_navigation]** `user__memberFollowType`：点击弹窗中「设置」跳转至 `/user/memberFollowType`。（`src/views/member/memberFollow/memberFollowUserList.vue#L191-L195`）
- **[route_navigation]** `router.go(-1)`：点击「返回」关闭当前 TagView 并后退上一页。（`src/views/member/memberFollow/memberFollowUserList.vue#L336-L339`）
- **[shared_component_open]** `comp__components__xhyForm__formList`：新增/编辑跟进记录弹窗在所选类型具备 `formId` 时挂载动态表单 `form-list` 并同步挂载 `chose-member-user` 选择跟进人。（`src/views/member/memberFollow/memberFollowUserList.vue#L74-L80`）

- **边界/异常**：筛选条件变化触发 `_search()` 时未重置 `query.page` → `_search()` 赋值 `this.page = 1` 而非 `this.query.page = 1`，实际发包携带的仍是旧的 `query.page`；此外 `delFollow` 成功回调调用 `this.delUpdatePage(...)`，若全局原型未注入该方法可能报错（组件未局部引入 `mixin.js`）。（`src/views/member/memberFollow/memberFollowUserList.vue#L187-L190`, `src/views/member/memberFollow/memberFollowUserList.vue#L276`）
- **边界/异常**：列表查询与保存通过局部变量 `api` 动态派发接口函数 → `getRequestList` 在 `memberFollowList` 与 `memberFollowListByMember` 间切换，`saveInfo` 在 `memberFollowUpdate`、`memberFollowCreateByMember`、`memberFollowCreate` 间切换，因此静态契约未将其直接归类为固定字面量调用。（`src/views/member/memberFollow/memberFollowUserList.vue#L238-L239`, `src/views/member/memberFollow/memberFollowUserList.vue#L284-L299`）
- **边界/异常**：路由未传 `subjectId` → `created()` 跳过 `getRequestList()`，页面仅加载管理员与跟进类型选项，表格保持为空。（`src/views/member/memberFollow/memberFollowUserList.vue#L146-L154`）

## 八、待核实项与不确定性

- 无显式不确定项。
