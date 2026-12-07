# `/user/memberFollowType` — 会员管理 > 跟进分类

- **`pageId`**：`user__memberFollowType` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/member/memberFollow/memberFollowType.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1576-L1584`

## 一、页面概览

该页面为「会员管理 / 跟进分类」管理列表页（`/user/memberFollowType`），静态路由配置 `meta.hidden: true` 不在左侧菜单显示，通常从跟进记录新增弹窗的「设置」入口跳转进入；路由守卫仅要求已登录态，不按 `res.path` 拦截 URL 直达。首屏分页拉取跟进分类列表（`GET /admin/memberFollow/type/list`）并通过 `pageStateMixin` 持久化分页状态。页面支持新建或修改跟进分类名称与启用状态（弹窗保存按 `id` 动态调用 `memberFollowTypeCreate` 或 `memberFollowTypeUpdate`）、行内切换启用开关（`POST /admin/memberFollow/type/update`）、删除非内置分类（`POST /admin/memberFollow/type/delete`），以及点击「表单」跳转至 `/process/formField` 配置该分类关联的动态表单。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 跟进分类」（`/user/memberFollowType`），因配置了 `meta.hidden: true` 不在左侧导航栏展示，通常从跟进记录页（`/user/memberFollowList`）新增弹窗中的「设置」按钮跳转进入。
- **URL 参数**：本页面未读取路由 `query` 或 `params` 参数。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/memberFollowType`） · 静态隐藏：`True`
- 静态路由已声明 `meta.hidden: true`，并归属 `asyncRouterMap` 受后端菜单路径 `res.path`（`/user/memberFollowType`）匹配规则控制，因此在左侧菜单栏默认隐藏。
- 无 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，访问前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按 `res.path` 拦截 URL 直达，已登录管理员可直接通过 URL 进入。

### 2.3 页内控件门控（`uiElementGuards`）
- 列表操作列的「删除」按钮仅在 `v-if="!scope.row.typeCode"`（非系统内置分类）时显示；「编辑」「表单」按钮及顶部「新建类型」「返回」按钮始终显示。
- 新增/编辑弹窗标题依据 `typeForm.id ? '修改分类' : '添加分类'` 动态切换。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 5 处前端调用点全部命中后端契约（对应 4 条去重后端路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 设置 `needSetDataKeyMixin = ["page", "size"]` 接入 `pageStateMixin` 分页状态记忆，并调用 `getList()` 发起 `memberFollowTypeList({ page, size, shId })` 拉取跟进分类列表。（覆盖 `callId`: user__memberFollowType__c001__memberFollowTypeList）；结果：若 `res.errno !== 0` 弹出警告；成功时写入表格 `list` 与总条数 `total`。 （证据：`src/views/member/memberFollow/memberFollowType.vue#L76`, `src/views/member/memberFollow/memberFollowType.vue#L90-L110`）

## 四、用户核心交互流

### 分页查看跟进分类列表（`paginate_follow_types`）
- **触发入口**：`底部分页器` / `@current-change="getList" / @size-change="refreshList"`（`src/views/member/memberFollow/memberFollowType.vue#L40-L42`）
  1. 条件：翻页或切换每页条数时 → 调整每页条数时 `refreshList()` 先重置 `page = 1`；随后调用 `getList()` 发起 `memberFollowTypeList` 请求。（`callId`: user__memberFollowType__c001__memberFollowTypeList） → 结果：更新当前页跟进分类列表与总数。 （`src/views/member/memberFollow/memberFollowType.vue#L96-L114`）

### 新建或编辑跟进分类（`create_or_edit_follow_type`）
- **触发入口**：`新建类型 / 编辑 -> 保 存` / `@click="add()" / @click.stop="update(scope.row)" -> @click="save"`（`src/views/member/memberFollow/memberFollowType.vue#L8`, `src/views/member/memberFollow/memberFollowType.vue#L32`, `src/views/member/memberFollow/memberFollowType.vue#L44-L60`）
- **前置条件**：编辑模式需目标行存在 `row.id`。；保存前必须填写非空分类名称 `typeForm.typeName`。
  1. 条件：点击「新建类型」或行内「编辑」时 → 新建时初始化 `typeForm = { typeName: '', isOpen: false }`，编辑时回填 `{ id, typeName, isOpen }`，打开分类弹窗 `vis = true`。 → 结果：展示分类名称输入与启用状态开关表单（点击「取 消」关闭弹窗）。 （`src/views/member/memberFollow/memberFollowType.vue#L44-L60`, `src/views/member/memberFollow/memberFollowType.vue#L115-L130`）
  2. 条件：点击「保 存」且 `typeForm.typeName` 非空时 → 执行 `save()`，按 `this.typeForm.id` 是否存在动态选取 `memberFollowTypeUpdate`（编辑）或 `memberFollowTypeCreate`（新增），携带 `{ shId, ...this.typeForm }` 提交保存。（`callId`: user__memberFollowType__c003__memberFollowTypeCreate） → 结果：根据 `res.errno === 0` 展示成功或警告提示；成功时关闭弹窗并调用 `getList()` 刷新列表。 （`src/views/member/memberFollow/memberFollowType.vue#L144-L155`）
  3. 条件：仅在保存返回 `res.errno === 0` 时 → 重新执行 `getList()` 拉取最新分类列表。（`callId`: user__memberFollowType__c001__memberFollowTypeList） → 结果：列表同步展示新增或修改后的分类信息。 （`src/views/member/memberFollow/memberFollowType.vue#L151-L154`）

### 行内切换跟进分类启用状态（`toggle_follow_type_open`）
- **触发入口**：`是否启用开关` / `@click.stop="open(row)"`（`src/views/member/memberFollow/memberFollowType.vue#L24-L26`）
- **前置条件**：需在 `$confirm` 二次确认弹窗中点击确认。
  1. 条件：点击开关外层 `span` 并确认弹窗后 → 调用 `memberFollowTypeUpdate({ ...row, shId, isOpen: !row.isOpen })` 提交启用状态取反。（`callId`: user__memberFollowType__c005__memberFollowTypeUpdate, user__memberFollowType__c004__memberFollowTypeUpdate） → 结果：按 `res.errno === 0` 弹出成功或警告提示；成功时调用 `getList()` 刷新列表。 （`src/views/member/memberFollow/memberFollowType.vue#L156-L171`）
  2. 条件：仅在 `memberFollowTypeUpdate` 返回 `res.errno === 0` 时 → 重新调用 `getList()` 刷新分类列表。（`callId`: user__memberFollowType__c001__memberFollowTypeList） → 结果：表格中「是否启用」开关同步最新状态。 （`src/views/member/memberFollow/memberFollowType.vue#L168-L170`）

### 删除自定义跟进分类（`delete_follow_type`）
- **触发入口**：`删除` / `@click.stop="clickDel(scope.row)"`（`src/views/member/memberFollow/memberFollowType.vue#L34`）
- **前置条件**：目标分类为非内置分类（`!scope.row.typeCode`）且 `row.id` 存在。；需在 `$confirm` 警告弹窗中确认删除。
  1. 条件：仅在 `row.id` 存在且用户确认删除弹窗后 → 调用 `memberFollowTypeDelete({ shId, typeId: row.id })` 执行删除。（`callId`: user__memberFollowType__c002__memberFollowTypeDelete） → 结果：按 `res.errno === 0` 展示成功或警告提示；成功时调用 `getList()` 刷新列表，取消确认弹窗则被 `catch` 吞掉不发起请求。 （`src/views/member/memberFollow/memberFollowType.vue#L131-L143`）
  2. 条件：仅在 `memberFollowTypeDelete` 返回 `res.errno === 0` 时 → 重新调用 `getList()` 拉取最新列表。（`callId`: user__memberFollowType__c001__memberFollowTypeList） → 结果：已删除分类从列表中移除。 （`src/views/member/memberFollow/memberFollowType.vue#L139`）

### 跳转配置分类关联的自定义表单字段（`navigate_to_form_field_config`）
- **触发入口**：`表单` / `@click.stop="goFormId(scope.row)"`（`src/views/member/memberFollow/memberFollowType.vue#L33`）
- **前置条件**：目标行存在 `row.id`。
  1. 条件：仅在 `row.id` 存在时 → 调用 `goFormId(row)` 执行 `this.$router.push`，跳转至 `/process/formField` 并携带 `query: { title: row.typeName, formId: row.formId }`。 → 结果：进入自定义表单字段设计页配置该跟进类型的表单项。 （`src/views/member/memberFollow/memberFollowType.vue#L172-L181`）

### 返回上一页（`return_to_previous_page`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/member/memberFollow/memberFollowType.vue#L9`）
  1. 条件：无条件 → 调用混入方法 `returnBack()` 关闭当前页签并返回上一路由。 → 结果：退出跟进分类管理页。 （`src/views/member/memberFollow/memberFollowType.vue#L9`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__memberFollowType__c001__memberFollowTypeList` | 初始化/加载 | `GET /admin/memberFollow/type/list` | `ad40cb3d5fb8c0188219bc8755cebf27b2c4711dcd74d0be1f4a3b9580f7fe33` | - | `src/views/member/memberFollow/memberFollowType.vue#L102` |
| `user__memberFollowType__c002__memberFollowTypeDelete` | 删除 | `POST /admin/memberFollow/type/delete` | `f681a926007af4254c7f4fda1f030d08087ac7aaa581f8caf746e2fe67497bc5` | if(!row.id) return; | `src/views/member/memberFollow/memberFollowType.vue#L137` |
| `user__memberFollowType__c003__memberFollowTypeCreate` | 保 存 | `POST /admin/memberFollow/type/create` | `9cfe2baa505dfeb5e58cd40d8ac827468ac8519639cb130e489ddf1689a35cb6` | else of if (this.typeForm.id) ; if (!this.typeForm.typeName) return this.$message.warning('请输入分类名称') | `src/views/member/memberFollow/memberFollowType.vue#L149` |
| `user__memberFollowType__c004__memberFollowTypeUpdate` | 保 存 | `POST /admin/memberFollow/type/update` | `4ba79602ddff3ee6d8ef17225c0c0f25198b3abad1021944b50f7423e59f0e17` | if (this.typeForm.id) ; if (!this.typeForm.typeName) return this.$message.warning('请输入分类名称') | `src/views/member/memberFollow/memberFollowType.vue#L149` |
| `user__memberFollowType__c005__memberFollowTypeUpdate` | span | `POST /admin/memberFollow/type/update` | `4ba79602ddff3ee6d8ef17225c0c0f25198b3abad1021944b50f7423e59f0e17` | - | `src/views/member/memberFollow/memberFollowType.vue#L166` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `user__memberFollowType__c001__memberFollowTypeList` | `data.list` | `list` | 是 | - | `src/views/member/memberFollow/memberFollowType.vue#L106` |
| `user__memberFollowType__c001__memberFollowTypeList` | `data.total` | `total` | 是 | - | `src/views/member/memberFollow/memberFollowType.vue#L107` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `process__formField`（参数：title, formId，`src/views/member/memberFollow/memberFollowType.vue#L174-L180`）

## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/memberFollow/type/update`：行内切换启用开关或编辑弹窗保存时更新跟进分类配置。（`src/views/member/memberFollow/memberFollowType.vue#L147-L150`, `src/views/member/memberFollow/memberFollowType.vue#L166`）
- **[api_mutation]** `src/api/member.js#memberFollowTypeCreate`：新建分类弹窗保存时通过动态变量 `API` 创建新的跟进分类。（`src/views/member/memberFollow/memberFollowType.vue#L147-L150`）
- **[api_mutation]** `POST /admin/memberFollow/type/delete`：确认删除非内置跟进分类时调用后端删除接口（将同时丢失关联数据）。（`src/views/member/memberFollow/memberFollowType.vue#L134-L139`）
- **[route_navigation]** `process__formField`：点击行内「表单」按钮跳转至 `/process/formField`，传递 `title` 与 `formId`。（`src/views/member/memberFollow/memberFollowType.vue#L172-L181`）

- **边界/异常**：点击「是否启用」开关弹出确认提示文案判断条件错误 → `open(row)` 按 `row.registrationEnable`（而非 `row.isOpen`）决定提示文案为「关闭后…」或「开启后…」，实际提交参数为 `isOpen: !row.isOpen`，且取消 `$confirm` 时未加 `try/catch` 会产生未捕获的 Promise rejection。（`src/views/member/memberFollow/memberFollowType.vue#L156-L166`）
- **边界/异常**：弹窗保存为空分类名称 → `save()` 弹出 warning「请输入分类名称」并直接返回，不发起创建/更新请求。（`src/views/member/memberFollow/memberFollowType.vue#L146`）
- **边界/异常**：保存弹窗使用动态函数引用 `let API = this.typeForm.id ? memberFollowTypeUpdate : memberFollowTypeCreate` → 静态调用图未为 `L149` 的 `API(...)` 单独生成契约 `callId`，运行时依据 `typeForm.id` 分别调用更新或新建接口。（`src/views/member/memberFollow/memberFollowType.vue#L147-L149`）

## 八、待核实项与不确定性

- 无显式不确定项。
