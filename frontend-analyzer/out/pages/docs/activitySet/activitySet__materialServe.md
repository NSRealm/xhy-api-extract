# `/activitySet/materialServe` — 活动管理 > 现场码

- **`pageId`**：`activitySet__materialServe` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/activity/activityList/materialServe.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2418-L2425`

## 一、页面概览

该页面为「活动管理 / 现场码」（`/activitySet/materialServe`）管理页，左侧菜单显隐受后端 `res.path` 控制，路由直达仅要求登录态且不按 `res.path` 拦截。页面从路由 query 读取活动 ID（`id`）与标题（`title`），首屏调用 `GET /admin/signUp/materials` 展示该活动下全部现场码（物料码/验票码/环节码）及二维码预览。用户可弹窗新增或编辑现场码（打开弹窗时并行拉取票种 `GET /admin/signUp/getCheckFees` 与环节 `GET /admin/signUp/getCheckAgendas` 选项，提交时按新增/编辑动态调用保存接口）、直接删除现场码（`POST /admin/signUp/deleteMaterials`），或跳转至现场码领取/核销记录页（`/activitySet/materialReceive`）。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 现场码」（`/activitySet/materialServe`），当后端菜单 `res.path` 包含 `/activitySet/materialServe` 时在左侧导航可见，通常由上游活动管理列表携带 `id` 与 `title` 跳转进入。
- **URL 参数**：`id`：活动 ID，在 `created` 中赋给 `suId`，用于查询现场码列表、票种与环节选项及提交新增/编辑现场码。；`title`：活动标题，赋给 `activityTitle` 展示于页面左上角。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/materialServe`） · 静态隐藏：`False`
- 静态路由未设置 `meta.hidden`，由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/activitySet/materialServe` 动态决定左侧菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 物理路由裁剪；全局 `beforeEach` 守卫不按 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 新建/编辑现场码弹窗中，单选类型支持 `1`（物料码）、`2`（验票码）、`3`（环节码）。
- 「票种」多选下拉仅在 `v-if="addObj.type === 2"` 时渲染且必填；「环节」多选下拉仅在 `v-if="addObj.type === 3"` 时渲染且必填。
- 「现场码名称」输入框通过内联 `onkeyup` 实时过滤 `, . ， 。 \ / % $` 特殊字符，最大长度 50。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：6 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 6 处前端调用点全部命中后端契约（共 6 条路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 从 `this.$route.query` 读取 `id`（`suId`）与 `title`（`activityTitle`），随后调用 `getList()` 携带 `shId` 与 `suId` 请求 `materials` 拉取现场码列表。（覆盖 `callId`: activitySet__materialServe__c004__materials）；结果：返回 `errno === 0` 时渲染现场码表格 `list`（含类型映射、二维码缩略图及数量），否则弹出 warning 提示。 （证据：`src/views/activity/activityList/materialServe.vue#L121-L126`, `src/views/activity/activityList/materialServe.vue#L217-L225`）

## 四、用户核心交互流

### 打开弹窗加载票种/环节选项并新增或编辑现场码（`create_or_update_material_code`）
- **触发入口**：`添加现场码 / 编辑 / 弹窗「确 定」` / `@click="addForm" / @click="clickUpdateMat(scope.row)" / @click="submitMat"`（`src/views/activity/activityList/materialServe.vue#L7`, `src/views/activity/activityList/materialServe.vue#L44`, `src/views/activity/activityList/materialServe.vue#L84`）
- **前置条件**：提交时 `addObj.materialName` 不能为空。；当 `type === 2`（验票码）时必须选择至少一个票种；当 `type === 3`（环节码）时必须选择至少一个环节。
  1. 条件：点击「添加现场码」或行内「编辑」打开弹窗时 → 初始化空白表单或深拷贝行数据（规范化 `type` 为数字、`feeIds`/`agendaIds` 为数组），同时调用 `getBindOptions()` 通过 `Promise.all` 并行请求 `getCheckFees` 与 `getCheckAgendas` 加载可选票种和环节列表。（`callId`: activitySet__materialServe__c005__getCheckFees, activitySet__materialServe__c006__getCheckAgendas） → 结果：填充 `checkFeesList` 与 `checkAgendasList` 下拉选项并展示配置弹窗。 （`src/views/activity/activityList/materialServe.vue#L159-L179`, `src/views/activity/activityList/materialServe.vue#L206-L216`, `src/views/activity/activityList/materialServe.vue#L227-L247`）
  2. 条件：点击弹窗「确 定」且名称及类型关联项校验通过后 → 组装请求载荷（非验票码清空 `feeIds`，非环节码清空 `agendaIds`），按 `!addObj?.id` 动态选择 `addMaterials` 或 `updateMaterials` 提交保存。（`callId`: activitySet__materialServe__c002__addMaterials, activitySet__materialServe__c003__updateMaterials） → 结果：展示后端返回提示；成功时关闭弹窗并触发列表刷新。 （`src/views/activity/activityList/materialServe.vue#L181-L204`）
  3. 条件：仅在保存返回 `errno === 0` 时 → 调用 `getList()` 重新拉取现场码列表。（`callId`: activitySet__materialServe__c004__materials） → 结果：表格即时展示新增或修改后的现场码与二维码。 （`src/views/activity/activityList/materialServe.vue#L200-L203`）

### 删除现场码（`delete_material_code`）
- **触发入口**：`删除` / `@click="deleteMat(scope.row)"`（`src/views/activity/activityList/materialServe.vue#L46`）
- **前置条件**：目标行必须存在 `row.id`（未设置二次确认弹窗）。
  1. 条件：仅在 `row?.id` 非空时 → 调用 `deleteMaterials` 提交 `materialId` 删除该现场码。（`callId`: activitySet__materialServe__c001__deleteMaterials） → 结果：展示成功或警告提示；成功时继续刷新列表。 （`src/views/activity/activityList/materialServe.vue#L148-L157`）
  2. 条件：仅在 `deleteMaterials` 返回 `errno === 0` 时 → 调用 `getList()` 重新拉取现场码列表。（`callId`: activitySet__materialServe__c004__materials） → 结果：表格移除已删除记录。 （`src/views/activity/activityList/materialServe.vue#L156`）

### 查看现场码记录或返回上级页面（`navigate_to_records_or_back`）
- **触发入口**：`现场码记录 / 返回` / `@click="goMatReceive(scope.row)" / @click="returnParentPage"`（`src/views/activity/activityList/materialServe.vue#L8`, `src/views/activity/activityList/materialServe.vue#L45`）
- **前置条件**：跳转现场码记录要求 `row.id` 非空。
  1. 条件：点击行内「现场码记录」且 `row.id` 存在时 → 调用 `$router.push` 跳转 `/activitySet/materialReceive`，传递 `id: row.id`、`title: row.materialName` 与 `type: row.type`。 → 结果：进入该现场码的领取/核销记录明细页。 （`src/views/activity/activityList/materialServe.vue#L136-L146`）
  2. 条件：点击右上角「返回」按钮时 → 执行 `returnParentPage()` 关闭当前页签并调用 `this.$router.go(-1)` 返回上一页。 → 结果：返回上游活动管理页面。 （`src/views/activity/activityList/materialServe.vue#L128-L131`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__materialServe__c001__deleteMaterials` | 删除 | `POST /admin/signUp/deleteMaterials` | `75ccfea3552ef446b1dd43895f13710a958a9f8269c638d247879d3cd0b22e67` | if(!materialId) return; | `src/views/activity/activityList/materialServe.vue#L151-L153` |
| `activitySet__materialServe__c002__addMaterials` | 确 定 | `POST /admin/signUp/addMaterials` | `de51b25e4370f8da08b30fb146f67b86eebfad8bfff8aaad60e139d82e4c5211` | if (isAdd) ; if(this.addObj.type === 3 && (!this.addObj.agendaIds \|\| this.addObj.agendaIds.length === 0)) { return this.$mes | `src/views/activity/activityList/materialServe.vue#L198` |
| `activitySet__materialServe__c003__updateMaterials` | 确 定 | `POST /admin/signUp/updateMaterials` | `e508e920d1298fb5eb98cfe63573fe1ed040539728f5606d4dff213dfda1e330` | else of if (isAdd) ; if(this.addObj.type === 3 && (!this.addObj.agendaIds \|\| this.addObj.agendaIds.length === 0)) { return this.$mes | `src/views/activity/activityList/materialServe.vue#L198` |
| `activitySet__materialServe__c004__materials` | 初始化/加载 | `GET /admin/signUp/materials` | `b1edd1d60944ad192e45d4396e2ef5c89f28527b3c18441814f12a300fd53e90` | - | `src/views/activity/activityList/materialServe.vue#L218-L221` |
| `activitySet__materialServe__c005__getCheckFees` | getCheckFeesList | `GET /admin/signUp/getCheckFees` | `14ac8b17e446deb9768ca98dc3d4994acf83e44db3525603aa698b68a857e4ff` | - | `src/views/activity/activityList/materialServe.vue#L231-L234` |
| `activitySet__materialServe__c006__getCheckAgendas` | getCheckAgendasList | `GET /admin/signUp/getCheckAgendas` | `f949a3b49716e03b553db561634b0b2b40e5a925ba3ca517683abd09210134db` | - | `src/views/activity/activityList/materialServe.vue#L240-L243` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/activity/activityList/materialServe.vue#L130`）
  - `push` → `activitySet__materialReceive`（参数：id, title, type，`src/views/activity/activityList/materialServe.vue#L138-L145`）

## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/signUp/deleteMaterials`：点击行内「删除」直接删除对应现场码。（`src/views/activity/activityList/materialServe.vue#L151-L153`）
- **[api_mutation]** `src/api/activity.js#addMaterials / updateMaterials`：弹窗确认提交时按新增或编辑动态调用保存现场码接口。（`src/views/activity/activityList/materialServe.vue#L189-L198`）
- **[route_navigation]** `activitySet__materialReceive`：点击「现场码记录」跳转 `/activitySet/materialReceive` 查看领取记录。（`src/views/activity/activityList/materialServe.vue#L138-L145`）
- **[route_navigation]** `router.go(-1)`：点击「返回」关闭页签并回退上一页。（`src/views/activity/activityList/materialServe.vue#L128-L131`）

- **边界/异常**：点击操作列「删除」按钮 → `deleteMat` 未调用 `$confirm` 做二次确认，直接发起 `deleteMaterials` 删除请求；仅在 `row?.id` 缺失时静默返回。（`src/views/activity/activityList/materialServe.vue#L148-L157`）
- **边界/异常**：提交现场码时缺少必填项（名称、验票码未选票种、环节码未选环节） → 分别弹出「请填写现场码名称！」「请选择票种！」「请选择环节！」警告并中止提交。（`src/views/activity/activityList/materialServe.vue#L182-L188`）
- **边界/异常**：保存现场码通过动态变量 `let API = isAdd ? addMaterials : updateMaterials; await API(payload)` 发起 → 静态接口提取仅捕获直调的 4 个接口，新增/更新保存调用由运行时按是否存在 `addObj.id` 分发；确定按钮绑定 `v-preventReClick` 防连点。（`src/views/activity/activityList/materialServe.vue#L84`, `src/views/activity/activityList/materialServe.vue#L189-L198`）

## 八、待核实项与不确定性

- 无显式不确定项。
