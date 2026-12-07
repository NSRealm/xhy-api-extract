# `/user/memberFollowList` — 会员管理 > 跟进记录

- **`pageId`**：`user__memberFollowList` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/member/memberFollow/memberFollowList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1567-L1575`

## 一、页面概览

该页面为「会员管理 / 跟进记录」管理列表页（`/user/memberFollowList`），静态路由配置 `meta.hidden: true` 不在左侧导航栏展示，路由守卫仅要求已登录态且不按 `res.path` 拦截 URL 直达。首屏并行拉取跟进记录分页列表（`GET /admin/memberFollow/list`）、协会管理员列表（`GET /admin/chamber_admin/adminList`）及已启用的跟进类型列表（`GET /admin/memberFollow/type/list`）。支持多条件筛选、新增跟进记录（`POST /admin/memberFollow/create`，集成 `chose-member-user` 与自定义动态表单 `form-list`）、查看详情（含 `xhy-answer` 动态答案）、批量导入（`member-import`）与按类型导出（`GET /admin/memberFollow/export`），并可跳转至跟进分类设置页（`/user/memberFollowType`）和单个对象的历史跟进页（`/user/memberFollowUserList`）。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 跟进记录」（`/user/memberFollowList`），因静态路由声明 `meta.hidden: true` 不在左侧菜单栏直接显示，通常由会员管理相关入口或页内导航进入。
- **URL 参数**：本页面未读取路由 `query` 或 `params` 参数。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/memberFollowList`） · 静态隐藏：`True`
- 静态路由已声明 `meta.hidden: true`，并归属 `asyncRouterMap` 受后端菜单路径 `res.path`（`/user/memberFollowList`）匹配逻辑控制，因此在左侧导航栏默认隐藏。
- 无 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录将重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部「搜索类型」下拉选项中，「单位名称」（`value=1`）受 `v-if="$allowMemberType(2)"` 控制，「姓名」（`value=2`）受 `v-if="$allowMemberType(1)"` 控制，「备注」（`value=3`）始终展示。
- 顶部「导出」按钮仅在已选择跟进类型（`v-if="typeId"`）时显示；「添加」「导入」按钮始终显示。
- 列表操作列的「历史」按钮仅在行数据存在 `scope.row.subjectId`（`v-if="scope.row.subjectId"`）时显示；「查看」按钮始终显示。
- 「添加跟进记录」弹窗中，跟进类型单选框「个人」受 `v-if="$allowMemberType(1)"` 控制，「单位」受 `v-if="$allowMemberType(2)"` 控制；自定义表单 `form-list` 仅在所选类型绑定了 `formId`（`v-if="formId"`）时渲染且 `:disabled="false"`。
- 「跟进记录」查看弹窗中，「跟进主体」仅在 `v-if="form.companyName || form.userName"` 时展示，`xhy-answer` 答案组件仅在 `v-if="showVis && formId"` 时渲染。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接调用的 5 个后端接口均归属 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；全局 Axios 封装自动注入 `shId` / `branchId` 公共参数并计算 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 调用 `getRequestList()` 发起 `memberFollowList` 请求，默认携带 `shId`、`page=1`、`size=10` 拉取跟进记录分页数据。（覆盖 `callId`: user__memberFollowList__c005__memberFollowList）；结果：若 `res.errno !== 0` 弹出警告；成功时更新表格 `followList` 与总记录数 `total`。 （证据：`src/views/member/memberFollow/memberFollowList.vue#L272-L276`, `src/views/member/memberFollow/memberFollowList.vue#L456-L478`）
2. **[created]** 条件：无条件 → 调用 `getAdminList()` 发起 `getUserAdminList({ shId })` 获取协会管理员名单。（覆盖 `callId`: user__memberFollowList__c004__getUserAdminList）；结果：过滤出 `item.isAdmin * 1 < 3` 的管理员写入 `allocateAdminList`，供顶部「跟进人」筛选下拉框使用。 （证据：`src/views/member/memberFollow/memberFollowList.vue#L272-L276`, `src/views/member/memberFollow/memberFollowList.vue#L419-L425`）
3. **[created]** 条件：无条件 → 调用 `getTypeList()` 发起 `memberFollowTypeList({ page: 1, size: 1000, shId, isOpen: true })` 获取已启用的跟进类型配置。（覆盖 `callId`: user__memberFollowList__c001__memberFollowTypeList）；结果：若 `res.errno !== 0` 弹出警告；成功时写入 `formTypeList`，供顶部类型筛选和新增弹窗类型选择（含关联 `formId`）使用。 （证据：`src/views/member/memberFollow/memberFollowList.vue#L272-L276`, `src/views/member/memberFollow/memberFollowList.vue#L287-L301`）

## 四、用户核心交互流

### 多条件筛选与分页查询跟进记录（`filter_and_paginate_follow_list`）
- **触发入口**：`跟进人 / 跟进时间 / 跟进类型 / 会员类型 / 搜索类型 / 关键词输入框 / 分页器` / `@change="_search" / @input="_search" / @size-change="handleSizeChange" / @current-change="getRequestList"`（`src/views/member/memberFollow/memberFollowList.vue#L9-L65`, `src/views/member/memberFollow/memberFollowList.vue#L101-L111`）
  1. 条件：修改筛选条件、输入搜索关键词、调整每页条数或切换页码时 → 组装查询参数（按需附加 `adminId`、`startTime`/`endTime`、`keyword`+`searchType`、`typeId`、`isMember: Boolean(this.isMember)`），调用 `getRequestList()` 请求 `memberFollowList`。（`callId`: user__memberFollowList__c005__memberFollowList） → 结果：刷新表格 `followList` 与 `total`；调整每页条数时先将 `query.page` 置为 1。 （`src/views/member/memberFollow/memberFollowList.vue#L427-L430`, `src/views/member/memberFollow/memberFollowList.vue#L456-L478`, `src/views/member/memberFollow/memberFollowList.vue#L492-L495`）

### 新增会员跟进记录（含动态表单填写）（`create_member_follow`）
- **触发入口**：`添加 -> 确 定` / `@click="add()" -> @click="saveFollow"`（`src/views/member/memberFollow/memberFollowList.vue#L68`, `src/views/member/memberFollow/memberFollowList.vue#L114-L169`）
- **前置条件**：已在弹窗中通过 `chose-member-user` 选择跟进对象（`currentUserId` 或 `currentCompanyId` 非空）。；若所选跟进类型绑定了自定义表单（`formId` 非空），需通过 `FormUtils.getFormValidationResult(this.$refs.visitVis)` 校验。
  1. 条件：点击顶部「添加」按钮时 → 执行 `add()`，默认填入当前登录管理员（`$getAdminId()` / `localStorage.username`）与当前时间，根据 `$fixedMemberType() === 1` 决定默认 `followType` 为 `'user'` 或 `'company'`，清空已选对象并打开 `addShowVis` 弹窗；若 `form.typeId` 已有值则触发 `changeTypeId`。 → 结果：打开「添加跟进记录」弹窗，用户可切换个人/单位（触发 `changeBranch` 重置选择器）、选定跟进对象（`changeMember`）及跟进人（`handleChoseMemberUserChange`）。 （`src/views/member/memberFollow/memberFollowList.vue#L118-L159`, `src/views/member/memberFollow/memberFollowList.vue#L307-L326`, `src/views/member/memberFollow/memberFollowList.vue#L404-L417`）
  2. 条件：在弹窗中选择「类型」（`@change="changeTypeId"`）且匹配项绑定了 `formId` 时 → 将 `this.formId` 更新为所选类型的 `formId`，在 `$nextTick` 后调用共享组件 `this.$refs.visitVis.getConfigList()` 加载该跟进类型的自定义表单配置。 → 结果：弹窗内动态渲染对应跟进表单供管理员填写。 （`src/views/member/memberFollow/memberFollowList.vue#L147-L163`, `src/views/member/memberFollow/memberFollowList.vue#L279-L286`）
  3. 条件：点击「确 定」且已选择跟进对象（及通过动态表单校验）时 → 执行 `saveFollow()`，按 `followType` 设置 `subjectId` 与 `type`（`0` 个人 / `1` 单位），如有 `formId` 则附加 `answers`（`subjectType: 8`）与 `formId`，调用 `memberFollowCreate(JSON.stringify(params))` 提交创建。（`callId`: user__memberFollowList__c003__memberFollowCreate） → 结果：按 `res.errno === 0` 展示成功或警告提示；成功时关闭新增弹窗、重置 `query.page = 1` 并调用 `getRequestList()` 刷新列表。 （`src/views/member/memberFollow/memberFollowList.vue#L363-L402`）
  4. 条件：仅在 `memberFollowCreate` 返回 `res.errno === 0` 时 → 重新调用 `getRequestList()` 拉取第一页跟进记录列表。（`callId`: user__memberFollowList__c005__memberFollowList） → 结果：列表展示新创建的跟进记录。 （`src/views/member/memberFollow/memberFollowList.vue#L396-L400`）

### 查看单条跟进记录详情及动态表单答案（`view_follow_detail`）
- **触发入口**：`查看` / `@click="lookDetail(scope.row)"`（`src/views/member/memberFollow/memberFollowList.vue#L95`）
- **前置条件**：目标行存在 `row.id`。
  1. 条件：仅在 `row.id` 存在时 → 执行 `lookDetail(row)` 将行信息写入 `form` 与 `formId` 并打开详情弹窗（`showVis = true`）；若存在 `row.formId`，则执行 `getVisitFormAnswer(row.id)`，在 `$nextTick` 后调用共享组件 `this.$refs.xhyanswer.getList({ recordId: id })`。 → 结果：弹窗展示时间、跟进主体、类型、跟进人及关联动态表单答案，点击「关 闭」关闭弹窗。 （`src/views/member/memberFollow/memberFollowList.vue#L171-L197`, `src/views/member/memberFollow/memberFollowList.vue#L432-L454`）

### 批量导入跟进记录（`import_member_follows`）
- **触发入口**：`导入` / `@click="importFollow()"`（`src/views/member/memberFollow/memberFollowList.vue#L69`）
  1. 条件：点击「导入」按钮时 → 执行 `importFollow()` 调用共享组件 `this.$refs.memberImport.clickImport()`（`import-type="memberFollowImport"`）打开批量导入流程。 → 结果：在导入组件内完成模板下载与数据导入。 （`src/views/member/memberFollow/memberFollowList.vue#L69`, `src/views/member/memberFollow/memberFollowList.vue#L199`, `src/views/member/memberFollow/memberFollowList.vue#L328-L330`）
  2. 条件：共享组件 `member-import` 触发 `@importSuccess` 事件时 → 执行 `importSuccess()`，提示「导入成功」，重置 `query.page = 1` 并调用 `getRequestList()` 刷新列表。（`callId`: user__memberFollowList__c005__memberFollowList） → 结果：列表刷新展示最新导入的跟进记录。 （`src/views/member/memberFollow/memberFollowList.vue#L199`, `src/views/member/memberFollow/memberFollowList.vue#L332-L336`）

### 按筛选条件导出跟进记录（`export_member_follows`）
- **触发入口**：`导出` / `@click="exportFollow()"`（`src/views/member/memberFollow/memberFollowList.vue#L70`）
- **前置条件**：已在顶部筛选栏选定具体跟进类型（`typeId` 非空，「导出」按钮才可见）。
  1. 条件：点击「导出」按钮时 → 组装当前筛选参数（剔除 `date`/`page`/`size`，按需附加 `adminId`、`startTime`/`endTime`、`keyword`+`searchType`、`typeId`、`isMember`），调用 `memberFollowExport(params)`。（`callId`: user__memberFollowList__c002__memberFollowExport） → 结果：若 `res.errno !== 0` 弹出警告；成功时通过 `window.location.href = res.data` 触发浏览器下载导出文件。 （`src/views/member/memberFollow/memberFollowList.vue#L338-L361`）

### 跳转跟进分类设置页（`navigate_to_follow_type_settings`）
- **触发入口**：`设置` / `@click="addQuest()"`（`src/views/member/memberFollow/memberFollowList.vue#L152`）
- **前置条件**：处于「添加跟进记录」弹窗中。
  1. 条件：点击类型下拉框右侧「设置」按钮时 → 调用 `addQuest()` 执行 `this.$router.push({ path: '/user/memberFollowType' })`。 → 结果：跳转至跟进分类管理页配置跟进类型及关联表单。 （`src/views/member/memberFollow/memberFollowList.vue#L302-L306`）

### 跳转查看单个对象的历史跟进记录（`navigate_to_member_follow_history`）
- **触发入口**：`历史` / `@click="goUserFollowList(scope.row)"`（`src/views/member/memberFollow/memberFollowList.vue#L96`）
- **前置条件**：行数据存在 `scope.row.subjectId`。
  1. 条件：仅在 `row.subjectId` 存在时 → 调用 `goUserFollowList(row)` 执行 `this.$router.push`，跳转至 `/user/memberFollowUserList`，携带 `query: { subjectId: row.subjectId, type: row.type || 0 }`。 → 结果：跳转至该个人或单位主体的历史跟进记录列表页。 （`src/views/member/memberFollow/memberFollowList.vue#L480-L490`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__memberFollowList__c001__memberFollowTypeList` | getTypeList | `GET /admin/memberFollow/type/list` | `ad40cb3d5fb8c0188219bc8755cebf27b2c4711dcd74d0be1f4a3b9580f7fe33` | - | `src/views/member/memberFollow/memberFollowList.vue#L294` |
| `user__memberFollowList__c002__memberFollowExport` | 导出 | `GET /admin/memberFollow/export` | `8808b8d16283959de83288bfba51c2610da179e89a7ea79c81b2e2e82bc8cc71` | - | `src/views/member/memberFollow/memberFollowList.vue#L357` |
| `user__memberFollowList__c003__memberFollowCreate` | 确 定 | `POST /admin/memberFollow/create` | `ec10d8cf7386af6e0c29e36e17419b34d5bdc75d9f229779c20e920ece1dcaf2` | if (!this.currentUserId && !this.currentCompanyId) return this.$message.warning(`请先选择${this.followType === 'user' ? '个人' | `src/views/member/memberFollow/memberFollowList.vue#L394` |
| `user__memberFollowList__c004__getUserAdminList` | getAdminList | `GET /admin/chamber_admin/adminList` | `d09b491399c73a760aa2880867b48e8d03d41c85fff3c914d6cab92c46d61963` | - | `src/views/member/memberFollow/memberFollowList.vue#L420` |
| `user__memberFollowList__c005__memberFollowList` | getRequestList | `GET /admin/memberFollow/list` | `3a6f67f463c8ad3dc876ac65ed940b5325f07efe7b93137052c1f11457a42697` | - | `src/views/member/memberFollow/memberFollowList.vue#L472` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `user__memberFollowList__c001__memberFollowTypeList` | `data.list` | `list` | 是 | - | `src/views/member/memberFollow/memberFollowList.vue#L298` |
| `user__memberFollowList__c005__memberFollowList` | `data.list` | `list` | 是 | - | `src/views/member/memberFollow/memberFollowList.vue#L475` |
| `user__memberFollowList__c005__memberFollowList` | `data.total` | `total` | 是 | - | `src/views/member/memberFollow/memberFollowList.vue#L476` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__util__choseMemberUser`（`src/components/util/choseMemberUser.vue`，确定性：`conditional`）
  - `comp__components__xhyForm__formList`（`src/components/xhyForm/formList.vue`，确定性：`conditional`）
  - `comp__components__xhyForm__xhyAnswer`（`src/components/xhyForm/xhyAnswer.vue`，确定性：`conditional`）
  - `comp__components__memberImport__memberImport`（`src/components/memberImport/memberImport.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `user__memberFollowType`（参数：无，`src/views/member/memberFollow/memberFollowList.vue#L303-L305`）
  - `push` → `user__memberFollowUserList`（参数：subjectId, type，`src/views/member/memberFollow/memberFollowList.vue#L483-L489`）
  - `go` → `-1`（参数：无，`src/views/member/memberFollow/memberFollowList.vue#L520`）

## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/memberFollow/create`：提交新增会员跟进记录及关联动态表单答案。（`src/views/member/memberFollow/memberFollowList.vue#L394-L401`）
- **[file_export]** `GET /admin/memberFollow/export`：请求后端生成导出链接并通过 `window.location.href = res.data` 下载跟进记录文件。（`src/views/member/memberFollow/memberFollowList.vue#L357-L360`）
- **[route_navigation]** `user__memberFollowType`：在新增弹窗中点击「设置」跳转至 `/user/memberFollowType`。（`src/views/member/memberFollow/memberFollowList.vue#L302-L306`）
- **[route_navigation]** `user__memberFollowUserList`：点击列表行「历史」跳转至 `/user/memberFollowUserList`，传递 `subjectId` 与 `type`。（`src/views/member/memberFollow/memberFollowList.vue#L480-L490`）
- **[shared_component_open]** `comp__components__memberImport__memberImport`：点击「导入」调用 `member-import` 共享组件的 `clickImport()` 执行批量导入。（`src/views/member/memberFollow/memberFollowList.vue#L199`, `src/views/member/memberFollow/memberFollowList.vue#L328-L330`）
- **[shared_component_open]** `comp__components__xhyForm__formList`：在新增跟进弹窗内根据所选类型 `formId` 渲染 `form-list` 并拉取表单配置。（`src/views/member/memberFollow/memberFollowList.vue#L162`, `src/views/member/memberFollow/memberFollowList.vue#L283-L285`）
- **[shared_component_open]** `comp__components__xhyForm__xhyAnswer`：在详情弹窗内根据 `formId` 渲染 `xhy-answer` 并拉取对应记录答案。（`src/views/member/memberFollow/memberFollowList.vue#L191`, `src/views/member/memberFollow/memberFollowList.vue#L450-L454`）

- **边界/异常**：筛选条件变更触发 `_search()` 时分页页码重置逻辑 → `_search()` 赋值 `this.page = 1` 而非 `this.query.page = 1`，导致在第 2 页及以上修改筛选条件时仍沿用旧的 `query.page` 请求后端。（`src/views/member/memberFollow/memberFollowList.vue#L221-L227`, `src/views/member/memberFollow/memberFollowList.vue#L427-L430`）
- **边界/异常**：新增弹窗内「跟进对象」与「跟进人」两个 `chose-member-user` 组件复用同名 `ref="choseMemberUser"` → 切换个人/单位触发 `changeBranch()` 调用 `this.$refs.choseMemberUser?.reset()` 时，可能仅作用于后注册的「跟进人」选择器而非「跟进对象」选择器。（`src/views/member/memberFollow/memberFollowList.vue#L136-L137`, `src/views/member/memberFollow/memberFollowList.vue#L156-L158`, `src/views/member/memberFollow/memberFollowList.vue#L415-L417`）
- **边界/异常**：点击「确 定」保存跟进记录时未选择个人/单位对象或动态表单校验失败 → 未选对象时弹出「请先选择个人/单位！」警告并返回；动态表单校验返回 `-1` 时直接中止提交，均不发起 `memberFollowCreate`。（`src/views/member/memberFollow/memberFollowList.vue#L364`, `src/views/member/memberFollow/memberFollowList.vue#L380-L382`）
- **边界/异常**：脚本保留了未绑定到模板的 `handleCurrentChange`（调用不存在的 `this.requestList()`）与 `returnBack()` → 分页器实际绑定 `@current-change="getRequestList"`，且页面无返回按钮，这两处方法当前不可达。（`src/views/member/memberFollow/memberFollowList.vue#L110`, `src/views/member/memberFollow/memberFollowList.vue#L497-L500`, `src/views/member/memberFollow/memberFollowList.vue#L518-L521`）

## 八、待核实项与不确定性

- 无显式不确定项。
