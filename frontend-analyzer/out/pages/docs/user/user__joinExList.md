# `/user/joinExList` — 会员管理 > 入会申请配置

- **`pageId`**：`user__joinExList` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/member/audit/joinExList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1452-L1460`

## 一、页面概览

该页面为「会员管理 / 入会申请配置」（`/user/joinExList`），静态路由标记 `meta.hidden: true` 不在左侧导航展示，路由守卫不按后端菜单 `res.path` 拦截 URL 直达且无超管级别拦截。入口组件 `joinExList.vue` 同时兼容入会申请配置（`routeName='joinExList'`）与退会申请配置（`routeName='departExList'`，`isDepartMode=true`）两种模式：在 `/user/joinExList` 下首屏拉取入会申请类型列表（`GET /admin/user_apply_config/applyTypes`）并挂载拖拽排序（`DraggedSvg` + `moveApplyType`），支持弹窗新增申请类型（`GET /admin/actorType/typeList`、`POST /admin/user_apply_config/addApplyType`）、切换启用开关（`POST /admin/user_apply_config/updateApplyEnable`）、软删除非默认类型、上传/删除 Word 导出模板（COS + `POST /admin/user_apply_config/updateApplyType`）以及跳转 `/user/setJoinEx` 配置申请字段；退会模式下则改为拉取并维护退会申请类型及其导出模板（`GET /admin/memberDepartApplyType/applyTypes`、`POST /admin/memberDepartApplyType/updateDocTemplate`）并跳转 `/user/setDepartEx`。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 入会申请配置」（`/user/joinExList`），属于静态隐藏配置页，通常从入会审核/会员设置等上游页面跳转进入。
- **URL 参数**：本页面未读取路由 `query` 或 `params` 参数，但依据 `$route.name === 'departExList'` 判断是否处于退会配置模式（`isDepartMode`）。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/joinExList`） · 静态隐藏：`True`
- 静态路由设置了 `meta.hidden: true`，因此无论后端 `res.path` 是否返回 `/user/joinExList`，均不会在左侧导航菜单显示。
- 无 `permission.js` 硬编码隐藏覆盖，未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接通过 URL 访问。

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部「添加」按钮、表格首列拖拽手柄（`DraggedSvg`）与「是否启用」开关列仅在 `!isDepartMode`（入会模式）下渲染。
- 导出模板列中的文件预览链接与「删除模版」按钮仅在 `scope.row.docTemplate` 非空时显示，上传按钮文案按 `scope.row.docTemplate` 动态显示「重新上传」或「上传模版」。
- 操作列「申请字段」按钮带有 `v-permission="3"` 指令；「删除」按钮仅在 `!isDepartMode && scope.row.practitionerType !== '0'`（入会模式且非默认 `0` 类型）时显示。
- 「添加申请类型」弹窗中的「类别」下拉框选项由 `$memberTypeOptions()` 按协会允许会员类型裁剪，且在 `!$isMixedMemberType()`（非混合会员制）时禁用（`:disabled="!$isMixedMemberType()"`）；下方类型选择项标签与占位符随 `form.memberType === 1` 动态切换为「人员类型」或「单位类型」。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：7 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 7 个后端接口均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：当 `!isDepartMode`（即 `/user/joinExList` 入会模式）时 → 执行 `getList()` 携带 `shId` 调用 `applyTypes` 拉取入会申请类型列表，按 `sortOrder` 升序排列并通过 `getFileNameByUrlMixin` 解析已上传的 `docTemplate` 文件名。（覆盖 `callId`: user__joinExList__c001__applyTypes）；结果：若 `res.errno === 0`，更新表格 `list` 与顶部总数 `total`。 （证据：`src/views/member/audit/joinExList.vue#L130-L132`, `src/views/member/audit/joinExList.vue#L139-L157`）
2. **[created]** 条件：仅在组件复用为退会模式（`isDepartMode` 为真，`$route.name === 'departExList'`）时 → `getList()` 分流执行 `getDepartList()`，携带 `shId` 调用 `departApplyTypes` 拉取退会申请类型列表并异步解析 `docTemplate` 文件名。（覆盖 `callId`: user__joinExList__c002__departApplyTypes）；结果：按索引生成 `sortOrder` 并更新表格 `list` 与 `total`。 （证据：`src/views/member/audit/joinExList.vue#L140-L143`, `src/views/member/audit/joinExList.vue#L158-L169`）
3. **[mounted]** 条件：仅在 `!isDepartMode`（入会模式）成立时 → 执行 `initializeSortable()` 调用 `initDraggableUtil` 为表格挂载行拖拽排序（配合首列 `DraggedSvg`），拖拽结束后调用 `moveApplyType`（`POST /admin/user_apply_config/moveApplyType`）并回调 `getList` 刷新。；结果：支持管理员通过拖拽调整入会申请类型的展示顺序。 （证据：`src/views/member/audit/joinExList.vue#L13-L15`, `src/views/member/audit/joinExList.vue#L133-L137`, `src/views/member/audit/joinExList.vue#L170-L178`, `src/api/member.js#L1262-L1264`）

## 四、用户核心交互流

### 入会模式：弹窗新增入会申请类型（`add_join_apply_type`）
- **触发入口**：`添加 / 类别下拉框 / 确 定` / `@click="popupDialog_add()" / @change="changeMemberType" / @click="confirmApplyType"`（`src/views/member/audit/joinExList.vue#L6`, `src/views/member/audit/joinExList.vue#L63-L90`）
- **前置条件**：仅在 `!isDepartMode`（入会模式）下可见「添加」按钮。；提交前校验 `memberType`、`typeName` 与 `practitionerType` 均非空。
  1. 条件：点击「添加」打开弹窗，或在弹窗内切换「类别」（`memberType`）时 → 初始化默认类别为 `$fixedMemberType() || 2`，并调用 `getPractitionerList()` 携带 `shId` 与 `subjectType` 请求 `actorTypeList` 获取可选的人员类型或单位类型字典。（`callId`: user__joinExList__c003__actorTypeList） → 结果：填充弹窗内人员/单位类型下拉列表 `practitionerList`（切换类别时同步清空已选 `practitionerType`）。 （`src/views/member/audit/joinExList.vue#L179-L202`）
  2. 条件：点击「确 定」且 `memberType`、`typeName`、`practitionerType` 校验全部通过后 → 执行 `confirmApplyType()`，携带 `enable: false`、`shId`、`memberType`、`practitionerType`、`typeName` 调用 `addApplyType` 新增申请类型。（`callId`: user__joinExList__c004__addApplyType） → 结果：根据 `res.errno === 0` 展示成功或警告提示；成功时关闭弹窗并调用 `getList()` 刷新列表。 （`src/views/member/audit/joinExList.vue#L204-L222`）

### 入会模式：切换申请类型启用状态与删除申请类型（`toggle_enable_and_delete_apply_type`）
- **触发入口**：`是否启用开关（el-switch） / 操作列删除按钮` / `@change="changeEnableStatus(scope.row)" / @click="del(scope.row)"`（`src/views/member/audit/joinExList.vue#L23-L27`, `src/views/member/audit/joinExList.vue#L56`）
- **前置条件**：仅在 `!isDepartMode` 下可见；删除按钮额外要求 `scope.row.practitionerType !== '0'` 且需通过二次确认。
  1. 条件：切换行内「是否启用」开关时 → 执行 `changeEnableStatus(row)` 携带 `id` 调用 `updateApplyEnable`，成功时重新拉取列表。（`callId`: user__joinExList__c006__updateApplyEnable） → 结果：根据 `res.errno === 0` 提示成功或警告，成功时刷新表格状态。 （`src/views/member/audit/joinExList.vue#L241-L248`）
  2. 条件：点击「删除」并在 `$confirm('确认删除此申请类型吗？')` 确认后 → 执行 `del(row)`，携带 `id`、`enable`、`shId`、`memberType`、`practitionerType`、`typeName` 与 `deleted: true` 调用 `updateApplyType` 逻辑删除该申请类型。（`callId`: user__joinExList__c005__updateApplyType） → 结果：根据 `res.errno === 0` 提示成功或警告；成功时调用 `getList()` 刷新列表。 （`src/views/member/audit/joinExList.vue#L223-L239`）

### 上传、重新上传或删除 Word 导出模板（`upload_and_delete_doc_template`）
- **触发入口**：`上传模版 / 重新上传 / 删除模版` / `:before-upload="beforeUploadFile" :http-request="httpRequestCos" :on-success="uploadSuccess" / @click="deleteTemplate(scope.row)"`（`src/views/member/audit/joinExList.vue#L37-L49`）
- **前置条件**：上传文件扩展名必须为 `doc` 或 `docx`，否则提示「只能上传Word文件」并拦截。；「删除模版」仅在 `scope.row.docTemplate` 非空时显示且需经过 `$confirm` 确认。
  1. 条件：校验 Word 后缀通过后 → 通过 `httpRequestCos` 调用 `cosUploadFileObj({ filePath: file, typeName: 'member', type: 'appendix' })` 上传文件至 COS 并回调 `onSuccess(res)`。 → 结果：获得上传后的模板 COS URL 并进入 `uploadSuccess` 持久化。 （`src/views/member/audit/joinExList.vue#L257-L274`）
  2. 条件：在 `uploadSuccess` 中按模式分流：退会模式（`isDepartMode`）走 `updateDepartApplyDocTemplate`，入会模式走 `updateApplyType` → 携带 `id`、`docTemplate: res`、`shId` 调用对应更新接口将 Word 模板地址绑定至该申请类型。（`callId`: user__joinExList__c007__updateDepartApplyDocTemplate, user__joinExList__c008__updateApplyType） → 结果：弹出结果提示；若 `res.errno === 0` 则重新调用 `getList()` 刷新模板名称与下载链接。 （`src/views/member/audit/joinExList.vue#L275-L299`）
  3. 条件：点击「删除模版」并在 `$confirm('确认删除此模版吗？')` 确认后 → 按 `isDepartMode` 分别调用 `updateDepartApplyDocTemplate` 或 `updateApplyType` 传入 `docTemplate: ''` 清空导出模板。（`callId`: user__joinExList__c009__updateDepartApplyDocTemplate, user__joinExList__c010__updateApplyType） → 结果：弹出结果提示；若 `res.errno === 0` 则调用 `getList()` 刷新列表，隐藏模板下载链接与删除按钮。 （`src/views/member/audit/joinExList.vue#L300-L324`）

### 点击「申请字段」跳转申请表单字段配置页（`navigate_to_apply_fields_config`）
- **触发入口**：`申请字段` / `@click="goJoinExSet(scope.row)"`（`src/views/member/audit/joinExList.vue#L55`）
- **前置条件**：按钮带有 `v-permission="3"` 权限指令。
  1. 条件：点击任意行的「申请字段」时 → 执行 `goJoinExSet(row)`，依据 `isDepartMode` 调用 `$router.push` 跳转至 `/user/setJoinEx`（入会模式）或 `/user/setDepartEx`（退会模式），传入 `query: { memberType: row?.memberType || 1, formId: row?.formId || '' }`。 → 结果：进入对应申请类型的表单字段配置页面。 （`src/views/member/audit/joinExList.vue#L250-L256`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__joinExList__c001__applyTypes` | 初始化/加载 | `GET /admin/user_apply_config/applyTypes` | `9802f3a2a039b866a60e1f8b070eecf674b1d523ff1c947b6e01dcb4e6f11005` | if (this.isDepartMode) { await this.getDepartList(); return; } | `src/views/member/audit/joinExList.vue#L144` |
| `user__joinExList__c002__departApplyTypes` | getDepartList | `GET /admin/memberDepartApplyType/applyTypes` | `16ff44f3c0ff3639f824a1cfa193559b8361f58e3a704167e2b2db6dd4c4195a` | - | `src/views/member/audit/joinExList.vue#L159` |
| `user__joinExList__c003__actorTypeList` | getPractitionerList | `GET /admin/actorType/typeList` | `24dfe64a447fe9e447dafe5dac033167907fa64d260a3cbc9c2d93f97295ea05` | - | `src/views/member/audit/joinExList.vue#L195` |
| `user__joinExList__c004__addApplyType` | 确 定 | `POST /admin/user_apply_config/addApplyType` | `df57ed2b5d97322e9daac3de159b8491d3014b3d79e8257ce68c17acf1e371bd` | if(!typeName) return this.$message.warning('请输入申请类型'); ; if(!practitionerType) return this.$message.warning(`请选择${ memberType === 1 ? '人员类型' : '单位类型' }`); | `src/views/member/audit/joinExList.vue#L210-L216` |
| `user__joinExList__c005__updateApplyType` | 删除 | `POST /admin/user_apply_config/updateApplyType` | `04546695592066f02e069734d6e19cb3212942400c5ba48c98b3887629236705` | - | `src/views/member/audit/joinExList.vue#L226-L234` |
| `user__joinExList__c006__updateApplyEnable` | el-switch | `POST /admin/user_apply_config/updateApplyEnable` | `acdbc442809df8dcda53c3309d2cc3a8ca23bdc1f83be3a45ab56371c4285a41` | - | `src/views/member/audit/joinExList.vue#L243` |
| `user__joinExList__c007__updateDepartApplyDocTemplate` | uploadSuccess | `POST /admin/memberDepartApplyType/updateDocTemplate` | `60a36626b92eb029b43fda4e67c2577c794cde3e8417a6fe9e157788bcdde178` | if (this.isDepartMode) | `src/views/member/audit/joinExList.vue#L277-L281` |
| `user__joinExList__c008__updateApplyType` | uploadSuccess | `POST /admin/user_apply_config/updateApplyType` | `04546695592066f02e069734d6e19cb3212942400c5ba48c98b3887629236705` | if (this.isDepartMode) { updateDepartApplyDocTemplate({ id, docTemplate: res, | `src/views/member/audit/joinExList.vue#L289-L293` |
| `user__joinExList__c009__updateDepartApplyDocTemplate` | 删除模版 | `POST /admin/memberDepartApplyType/updateDocTemplate` | `60a36626b92eb029b43fda4e67c2577c794cde3e8417a6fe9e157788bcdde178` | if (this.isDepartMode) | `src/views/member/audit/joinExList.vue#L303-L307` |
| `user__joinExList__c010__updateApplyType` | 删除模版 | `POST /admin/user_apply_config/updateApplyType` | `04546695592066f02e069734d6e19cb3212942400c5ba48c98b3887629236705` | - | `src/views/member/audit/joinExList.vue#L314-L318` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `user__joinExList__c001__applyTypes` | `data.sort` | `sort` | 是 | - | `src/views/member/audit/joinExList.vue#L149` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__column__DraggedSvg`（`src/components/column/DraggedSvg.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `this.isDepartMode ? '/user/setDepartEx' : '/user/setJoinEx'`（参数：memberType, formId，`src/views/member/audit/joinExList.vue#L252-L255`）

## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/user_apply_config/addApplyType`：新增入会申请类型配置（默认 `enable: false`）。（`src/views/member/audit/joinExList.vue#L210-L221`）
- **[api_mutation]** `POST /admin/user_apply_config/updateApplyType`：逻辑删除入会申请类型（`deleted: true`）或更新/清空其 Word 导出模板（`docTemplate`）。（`src/views/member/audit/joinExList.vue#L226-L238`, `src/views/member/audit/joinExList.vue#L289-L298`, `src/views/member/audit/joinExList.vue#L314-L322`）
- **[api_mutation]** `POST /admin/user_apply_config/updateApplyEnable`：切换入会申请类型的启用状态。（`src/views/member/audit/joinExList.vue#L241-L248`）
- **[api_mutation]** `POST /admin/user_apply_config/moveApplyType`：入会模式下拖拽表格行调整申请类型顺序。（`src/views/member/audit/joinExList.vue#L170-L178`, `src/api/member.js#L1262-L1264`）
- **[api_mutation]** `POST /admin/memberDepartApplyType/updateDocTemplate`：退会模式下绑定或清空退会申请类型的 Word 导出模板。（`src/views/member/audit/joinExList.vue#L276-L287`, `src/views/member/audit/joinExList.vue#L302-L312`）
- **[file_upload_cos]** `src/api/cos.js#cosUploadFileObj`：上传 `.doc`/`.docx` 导出模板至 COS `member` 附件目录。（`src/views/member/audit/joinExList.vue#L266-L274`）
- **[route_navigation]** `/user/setJoinEx | /user/setDepartEx`：点击「申请字段」按当前模式跳转至入会或退会申请字段配置页，携带 `memberType` 与 `formId`。（`src/views/member/audit/joinExList.vue#L250-L256`）

- **边界/异常**：切换「是否启用」开关但 `updateApplyEnable` 返回 `res.errno !== 0` → 仅弹出警告提示且不调用 `getList()`，也未主动回滚 `el-switch` 的 `v-model="scope.row.enable"` 本地值，界面开关状态可能与后端短暂不一致。（`src/views/member/audit/joinExList.vue#L25`, `src/views/member/audit/joinExList.vue#L241-L248`）
- **边界/异常**：上传非 Word 格式或大写后缀文件（如 `.DOCX`） → `beforeUploadFile` 使用区分大小写的 `fileExt !== 'doc' && fileExt !== 'docx'` 判断，非小写后缀将被拒绝并弹出错误提示「只能上传Word文件」。（`src/views/member/audit/joinExList.vue#L257-L265`）
- **边界/异常**：`del(row)` 或 `deleteTemplate(row)` 在确认弹窗中点击取消 → `del` 中 `await this.$confirm(...)` 未加 `try/catch`，`deleteTemplate` 中 `.then(...)` 未链式 `.catch()`，取消时会产生未捕获的 Promise rejection（不触发删除接口）。（`src/views/member/audit/joinExList.vue#L223-L225`, `src/views/member/audit/joinExList.vue#L300-L301`）

## 八、待核实项与不确定性

- 无显式不确定项。
