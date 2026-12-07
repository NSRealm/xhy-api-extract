# `/user/departExList` — 会员管理 > 退会字段配置

- **`pageId`**：`user__departExList` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/member/audit/joinExList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1461-L1469`

## 一、页面概览

该页面为「会员管理 / 退会字段配置」列表页（`/user/departExList`），静态路由配置 `meta.hidden: true` 且受后端 `res.path` 控制左侧菜单显隐，但路由守卫 `beforeEach` 不按 `res.path` 拦截 URL 直达，已登录管理员可直接访问。本路由与「入会字段配置」复用同一组件 `joinExList.vue`，通过计算属性 `isDepartMode`（`$route.name === 'departExList'`）切换至退会模式：首屏仅调用 `GET /admin/memberDepartApplyType/applyTypes` 加载退会申请类型列表，支持 COS 上传/删除导出 Word 模板（`POST /admin/memberDepartApplyType/updateDocTemplate`）及跳转退会字段编辑页（`/user/setDepartEx`），同时隐藏入会模式专属的拖拽排序（`comp__components__column__DraggedSvg`）、新增类型、启用开关与删除行操作。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 退会字段配置」（`/user/departExList`），静态路由标记 `meta.hidden: true`，通常由退会管理设置入口跳转进入。
- **URL 参数**：本页面未读取路由 `query` 或 `params` 参数，但通过 `this.$route.name === 'departExList'` 计算 `isDepartMode` 以区分退会模式与入会模式。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/departExList`） · 静态隐藏：`True`
- 静态路由已设置 `meta.hidden: true`，且在 `getAddRoute` 中按后端返回的 `res.path` 是否包含 `/user/departExList` 计算左侧菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部「添加」按钮、表格首列拖拽图标（`DraggedSvg`）及「是否启用」开关列均受 `v-if="!isDepartMode"` 控制，在本路由（`isDepartMode === true`）下全部隐藏。
- 导出模板列中的「删除模版」按钮及下载链接仅在 `v-if="scope.row.docTemplate"` 时展示；上传按钮文案随 `scope.row.docTemplate` 切换为「重新上传」或「上传模版」。
- 操作列中的「申请字段」按钮绑定权限指令 `v-permission="3"`；「删除」按钮受 `v-if="!isDepartMode && scope.row.practitionerType !== '0'"` 控制，在退会模式下不展示。
- 新增申请类型弹窗中的类别下拉受 `:disabled="!$isMixedMemberType()"` 控制，选项由 `this.$memberTypeOptions()` 按协会会员类型裁剪（仅入会模式 `!isDepartMode` 可触发打开）。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：7 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本组件关联的 7 个后端路由（退会模式实际触发 2 个，复用入会模式分支含其余 5 个）均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：当 `isDepartMode === true`（即本路由 `/user/departExList` 生效）时 → 执行 `getList()` 并进入 `isDepartMode` 分支调用 `getDepartList()`，携带 `shId` 请求 `departApplyTypes` 获取退会申请类型列表，并并行解析每个 `docTemplate` 链接对应的原始文件名。（覆盖 `callId`: user__departExList__c002__departApplyTypes）；结果：为列表逐项补齐 `sortOrder = index + 1` 与 `fileName`，渲染表格 `list` 与总数 `total`。 （证据：`src/views/member/audit/joinExList.vue#L130-L143`, `src/views/member/audit/joinExList.vue#L158-L169`）
2. **[created]** 条件：仅在 `!isDepartMode`（组件复用于入会字段配置路由时，本路由下不执行） → `getList()` 调用 `applyTypes` 拉取入会申请类型列表并按 `sortOrder` 排序与解析模板文件名；同时 `mounted()` 中仅在 `!isDepartMode` 时初始化表格拖拽排序（依赖 `DraggedSvg` 列与 `moveApplyType`）。（覆盖 `callId`: user__departExList__c001__applyTypes）；结果：入会模式下渲染可拖拽排序的申请类型列表；在本路由退会模式下该分支跳过。 （证据：`src/views/member/audit/joinExList.vue#L13-L15`, `src/views/member/audit/joinExList.vue#L133-L157`, `src/views/member/audit/joinExList.vue#L170-L178`）

## 四、用户核心交互流

### 上传或重新上传导出 Word 模板（`upload_export_word_template`）
- **触发入口**：`上传模版 / 重新上传` / `:before-upload="beforeUploadFile" / :http-request="httpRequestCos" / :on-success="uploadSuccess"`（`src/views/member/audit/joinExList.vue#L37-L45`）
- **前置条件**：仅允许上传后缀为 `.doc` 或 `.docx` 的 Word 文件（`beforeUploadFile` 拦截其他扩展名）。
  1. 条件：文件后缀校验通过后 → 执行 `httpRequestCos`，调用 `cosUploadFileObj({ filePath: file, typeName: 'member', type: 'appendix' })` 将 Word 模板直传腾讯云 COS。 → 结果：COS 返回模板文件地址并触发 `uploadSuccess(res, file, scope.row.id)`。 （`src/views/member/audit/joinExList.vue#L257-L274`）
  2. 条件：当 `isDepartMode === true`（本路由退会模式）时 → 调用 `updateDepartApplyDocTemplate` 绑定 `id`、`docTemplate: res`、`shId`；成功（`errno === 0`）后调用 `getList()` 刷新退会类型列表。（`callId`: user__departExList__c007__updateDepartApplyDocTemplate, user__departExList__c002__departApplyTypes） → 结果：保存退会导出模板地址并刷新列表中的下载链接与文件名。 （`src/views/member/audit/joinExList.vue#L275-L288`）
  3. 条件：仅在 `!isDepartMode`（组件复用于入会模式分支时，本路由下不执行） → 调用 `updateApplyType` 保存入会申请类型的 `docTemplate` 并刷新列表。（`callId`: user__departExList__c008__updateApplyType） → 结果：入会模式下更新导出模板地址并刷新列表。 （`src/views/member/audit/joinExList.vue#L289-L299`）

### 删除已绑定的导出 Word 模板（`delete_export_word_template`）
- **触发入口**：`删除模版` / `@click="deleteTemplate(scope.row)"`（`src/views/member/audit/joinExList.vue#L46-L48`）
- **前置条件**：目标行已存在模板地址（`v-if="scope.row.docTemplate"`）。；需通过 `$confirm('确认删除此模版吗？')` 二次确认。
  1. 条件：确认删除且 `isDepartMode === true`（本路由退会模式）时 → 调用 `updateDepartApplyDocTemplate` 传入 `id: row.id`、`shId`、`docTemplate: ''` 清空模板；成功（`errno === 0`）后刷新列表。（`callId`: user__departExList__c009__updateDepartApplyDocTemplate, user__departExList__c002__departApplyTypes） → 结果：清空退会导出模板并隐藏该行下载链接与删除按钮。 （`src/views/member/audit/joinExList.vue#L300-L313`）
  2. 条件：仅在确认删除且 `!isDepartMode`（组件复用于入会模式分支时，本路由下不执行） → 调用 `updateApplyType` 将 `docTemplate` 置空并在成功后刷新列表。（`callId`: user__departExList__c010__updateApplyType） → 结果：入会模式下清空导出模板并刷新列表。 （`src/views/member/audit/joinExList.vue#L314-L324`）

### 进入退会申请字段配置页（`navigate_to_field_config`）
- **触发入口**：`申请字段` / `@click="goJoinExSet(scope.row)"`（`src/views/member/audit/joinExList.vue#L55`）
- **前置条件**：按钮受指令 `v-permission="3"` 控制。
  1. 条件：点击行内「申请字段」时 → 执行 `goJoinExSet(row)`，在 `isDepartMode === true` 时跳转至 `/user/setDepartEx`（入会模式跳转 `/user/setJoinEx`），携带 `query: { memberType: row?.memberType || 1, formId: row?.formId || '' }`。 → 结果：打开对应会员类别与表单 ID 的退会表单字段设计页面。 （`src/views/member/audit/joinExList.vue#L250-L256`）

### 复用组件入会模式专属操作（新增类型、切换启用与删除）（`join_mode_only_apply_type_management`）
- **触发入口**：`添加 / 是否启用开关 / 删除（均仅在 `!isDepartMode` 渲染）` / `@click="popupDialog_add()" / @change="changeMemberType" / @click="confirmApplyType" / @change="changeEnableStatus(scope.row)" / @click="del(scope.row)"`（`src/views/member/audit/joinExList.vue#L6`, `src/views/member/audit/joinExList.vue#L23-L27`, `src/views/member/audit/joinExList.vue#L56`, `src/views/member/audit/joinExList.vue#L63-L90`）
- **前置条件**：以下操作入口在模板中均受 `v-if="!isDepartMode"` 控制，在 `/user/departExList` 路由下不渲染，仅当组件复用于入会配置路由时可达。
  1. 条件：仅在 `!isDepartMode` 下点击「添加」或在弹窗内切换类别（`changeMemberType`）时 → 调用 `getPractitionerList()`，携带 `shId` 与 `subjectType: form.memberType || 1` 请求 `actorTypeList` 加载人员/单位类型选项并打开弹窗。（`callId`: user__departExList__c003__actorTypeList） → 结果：填充弹窗下拉选项 `practitionerList`。 （`src/views/member/audit/joinExList.vue#L179-L202`）
  2. 条件：仅在 `!isDepartMode` 下点击弹窗「确 定」且 `memberType`、`typeName`、`practitionerType` 均非空时 → 调用 `addApplyType` 提交新申请类型（默认 `enable: false`），成功后刷新列表并关闭弹窗。（`callId`: user__departExList__c004__addApplyType） → 结果：新增一条入会申请类型记录。 （`src/views/member/audit/joinExList.vue#L204-L222`）
  3. 条件：仅在 `!isDepartMode` 下切换「是否启用」开关（`changeEnableStatus`）时 → 携带 `id` 调用 `updateApplyEnable` 切换启用状态并在成功后刷新列表。（`callId`: user__departExList__c006__updateApplyEnable） → 结果：更新申请类型启用状态。 （`src/views/member/audit/joinExList.vue#L241-L248`）
  4. 条件：仅在 `!isDepartMode && scope.row.practitionerType !== '0'` 下点击「删除」并通过 `$confirm` 后 → 调用 `updateApplyType` 传入 `deleted: true` 软删除该申请类型并在成功后刷新列表。（`callId`: user__departExList__c005__updateApplyType） → 结果：删除指定入会申请类型并刷新列表。 （`src/views/member/audit/joinExList.vue#L223-L239`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__departExList__c001__applyTypes` | 初始化/加载 | `GET /admin/user_apply_config/applyTypes` | `9802f3a2a039b866a60e1f8b070eecf674b1d523ff1c947b6e01dcb4e6f11005` | if (this.isDepartMode) { await this.getDepartList(); return; } | `src/views/member/audit/joinExList.vue#L144` |
| `user__departExList__c002__departApplyTypes` | getDepartList | `GET /admin/memberDepartApplyType/applyTypes` | `16ff44f3c0ff3639f824a1cfa193559b8361f58e3a704167e2b2db6dd4c4195a` | - | `src/views/member/audit/joinExList.vue#L159` |
| `user__departExList__c003__actorTypeList` | getPractitionerList | `GET /admin/actorType/typeList` | `24dfe64a447fe9e447dafe5dac033167907fa64d260a3cbc9c2d93f97295ea05` | - | `src/views/member/audit/joinExList.vue#L195` |
| `user__departExList__c004__addApplyType` | 确 定 | `POST /admin/user_apply_config/addApplyType` | `df57ed2b5d97322e9daac3de159b8491d3014b3d79e8257ce68c17acf1e371bd` | if(!typeName) return this.$message.warning('请输入申请类型'); ; if(!practitionerType) return this.$message.warning(`请选择${ memberType === 1 ? '人员类型' : '单位类型' }`); | `src/views/member/audit/joinExList.vue#L210-L216` |
| `user__departExList__c005__updateApplyType` | 删除 | `POST /admin/user_apply_config/updateApplyType` | `04546695592066f02e069734d6e19cb3212942400c5ba48c98b3887629236705` | - | `src/views/member/audit/joinExList.vue#L226-L234` |
| `user__departExList__c006__updateApplyEnable` | el-switch | `POST /admin/user_apply_config/updateApplyEnable` | `acdbc442809df8dcda53c3309d2cc3a8ca23bdc1f83be3a45ab56371c4285a41` | - | `src/views/member/audit/joinExList.vue#L243` |
| `user__departExList__c007__updateDepartApplyDocTemplate` | uploadSuccess | `POST /admin/memberDepartApplyType/updateDocTemplate` | `60a36626b92eb029b43fda4e67c2577c794cde3e8417a6fe9e157788bcdde178` | if (this.isDepartMode) | `src/views/member/audit/joinExList.vue#L277-L281` |
| `user__departExList__c008__updateApplyType` | uploadSuccess | `POST /admin/user_apply_config/updateApplyType` | `04546695592066f02e069734d6e19cb3212942400c5ba48c98b3887629236705` | if (this.isDepartMode) { updateDepartApplyDocTemplate({ id, docTemplate: res, | `src/views/member/audit/joinExList.vue#L289-L293` |
| `user__departExList__c009__updateDepartApplyDocTemplate` | 删除模版 | `POST /admin/memberDepartApplyType/updateDocTemplate` | `60a36626b92eb029b43fda4e67c2577c794cde3e8417a6fe9e157788bcdde178` | if (this.isDepartMode) | `src/views/member/audit/joinExList.vue#L303-L307` |
| `user__departExList__c010__updateApplyType` | 删除模版 | `POST /admin/user_apply_config/updateApplyType` | `04546695592066f02e069734d6e19cb3212942400c5ba48c98b3887629236705` | - | `src/views/member/audit/joinExList.vue#L314-L318` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `user__departExList__c001__applyTypes` | `data.sort` | `sort` | 是 | - | `src/views/member/audit/joinExList.vue#L149` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__column__DraggedSvg`（`src/components/column/DraggedSvg.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `this.isDepartMode ? '/user/setDepartEx' : '/user/setJoinEx'`（参数：memberType, formId，`src/views/member/audit/joinExList.vue#L252-L255`）

## 七、副作用与异常边界

- **[file_upload_cos]** `src/api/cos.js#cosUploadFileObj`：上传导出 Word 模板时直传腾讯云 COS（`typeName='member'`、`type='appendix'`）。（`src/views/member/audit/joinExList.vue#L266-L274`）
- **[api_mutation]** `POST /admin/memberDepartApplyType/updateDocTemplate`：退会模式下绑定或清空退会申请类型的 Word 导出模板。（`src/views/member/audit/joinExList.vue#L276-L287`, `src/views/member/audit/joinExList.vue#L302-L313`）
- **[route_navigation]** `/user/setDepartEx`：点击行内「申请字段」跳转至 `/user/setDepartEx`（携带 `memberType` 与 `formId`）。（`src/views/member/audit/joinExList.vue#L250-L256`）

- **边界/异常**：上传非 `.doc` / `.docx` 格式的模板文件 → `beforeUploadFile` 校验失败并弹出 `只能上传Word文件` 错误提示，返回 `false` 中止上传。（`src/views/member/audit/joinExList.vue#L257-L265`）
- **边界/异常**：用户取消删除模板确认框（`deleteTemplate`） → `this.$confirm(...).then(...)` 未附带 `.catch()`，取消时会产生未捕获的 Promise rejection。（`src/views/member/audit/joinExList.vue#L300-L324`）
- **边界/异常**：本路由与入会字段配置共用 `joinExList.vue` → 在 `/user/departExList` 下 `isDepartMode` 恒为 `true`，因此契约中归属 `!isDepartMode` 分支的 `applyTypes`、`actorTypeList`、`addApplyType`、`updateApplyEnable`、`updateApplyType` 均不会在本路由运行时触发。（`src/views/member/audit/joinExList.vue#L126-L128`, `src/views/member/audit/joinExList.vue#L140-L143`）

## 八、待核实项与不确定性

- 无显式不确定项。
