# `/process/list` — 流程管理 > 流程列表

- **`pageId`**：`process__list` · **菜单域**：`process` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/process/list.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3859-L3866`

## 一、页面概览

「流程列表」页（/process/list）位于「流程管理 -> 流程列表」，是协会自定义审批流程模板的列表管理页。左侧菜单显隐由 permission.js 依据后端 res.path 重算 meta.hidden 决定，但本路由不在 whiteList、需登录态，且无 meta.adminPerm 限制，已登录管理员可直接通过 URL 访问。页面在 mounted 中拉取模板分页列表 /admin/process/template/list，提供创建/设置流程模板（POST /admin/process/addOrUpdateProcessTemplate）、删除模板（POST /admin/process/delProcessTemplate）、跳转用户组设置页 process__userGroup，并在弹窗内挂载共享组件 process-detail-list 维护流程节点。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「流程管理 -> 流程列表」进入 /process/list（父级路由 path 为 /process，子路由 path 为 list）；也可由已登录管理员直接在地址栏访问该 URL。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/process/list`） · 静态隐藏：`False`
- 静态路由表未声明隐藏标记（staticHidden: false），也未配置 meta.adminPerm 硬编码权限级别
- 左侧菜单显隐由 permission.js 第 42–44 行动态重算：该二级路由没有 meta.adminPerm，因此 child.meta.hidden = !checkPathExistence(role, '/process', '/process/list')——后端返回该菜单路径时左侧菜单显示，未返回时隐藏；该判定只影响左侧导航展示，不影响路由注册与 URL 直达

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 免登录白名单内，进入前须通过登录态校验，未登录时重定向至 /login
- 登录后动态路由全量 addRoutes 注册，beforeEach 不按 res.path 拦截 URL 直达，且本路由无 meta.adminPerm 级别限制、无 proRouter 物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 「创建流程」按钮受 v-perm="'processList.createProcess'" 控制
- 「用户组设置」按钮受 v-perm="'processList.userGroupSetting'" 控制
- 表格行内「设置」受 v-perm="'processList.settings'"、「流程节点」受 v-perm="'processList.processNode'"、「删除」受 v-perm="'processList.delete'" 控制
- 流程节点弹窗内的 process-detail-list 仅在 showProcessNodesVis 为真时渲染（v-if="showProcessNodesVis"），并把 processObj 以 :process-obj 传入
- 表格由 v-loading="tableLoading" 控制加载遮罩，class="xhy-show-empty" 会把数据行内的空单元格补成「—」占位（表格无数据时走 Element 默认空数据提示），行内三个操作按钮均带 v-prevent-re-click 防重复点击

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 3 条 xhy-api 后端接口（/admin/process/template/list、/admin/process/addOrUpdateProcessTemplate、/admin/process/delProcessTemplate），均受 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；全局 Axios 封装自动注入 shId / branchId 并附加 MD5 签名与 X-CONSOLE-VERSION 请求头。

## 三、首屏初始化序列

1. **[mounted]** 条件：无条件 → mounted 钩子先做兜底赋值 this.page = this.page || 1; this.pageSize = this.pageSize || 1，随后调用 this.requestList() 发起首屏列表查询：params = { shId: this.$getShId(), page: this.page, limit: this.pageSize }，仅在 this.title 为真时追加 title，并在发包前把 tableLoading 置为 true。（覆盖 `callId`: process__list__c003__templateList）；结果：GET /admin/process/template/list 返回后先校验 res.errno !== 0，成立则只弹出 this.$message.warning(res.errmsg) 并提前 return（此时 tableLoading 不会被复位）；成功则取 res.data || {}，把 res.list || [] 写入 tableData、把 tableLoading 复位为 false，再写入 res.count || 0 到 num。 （证据：`src/views/process/list.vue#L98-L102`, `src/views/process/list.vue#L169-L183`）

## 四、用户核心交互流

### 创建或设置流程模板并保存（`flow_create_or_edit_template`）
- **触发入口**：`创建流程 / 行内「设置」` / `@click="showProcessCreate()" / @click="showProcessCreate(row)"`（`src/views/process/list.vue#L14`, `src/views/process/list.vue#L32`）
- **前置条件**：「创建流程」需具备 processList.createProcess 权限（v-perm）；行内「设置」需具备 processList.settings 权限（v-perm），且 v-prevent-re-click 生效期间不可重复触发
  1. 条件：无条件 → showProcessCreate(row) 用 row?.id || "" 与 row?.name || "" 重写 processObj（新增时 id 与 processName 均为空串），再把 showProcessVis 置 true，打开 width="800px" 居中的「流程模板设置」弹窗；弹窗内仅有一个绑定 v-model="processObj.processName" 的流程名称输入框。 → 结果：弹窗展示「保存」「保存并设置节点」「取消」三个按钮，等待填写流程名称。 （`src/views/process/list.vue#L45-L55`, `src/views/process/list.vue#L111-L117`）
  2. 条件：仅当 this.processObj.processName 非空（否则 submitProcess 第一行直接 return this.$message.error("流程名称不能为空")） → submitProcess(showNodes) 组装 params = { shId: this.$getShId(), name: this.processObj.processName }，仅当 this.processObj.id 非空时追加 id: this.processObj.id，然后 POST /admin/process/addOrUpdateProcessTemplate；res.errno !== 0 时只提示 res.errmsg 并 return，成功则执行 this.processObj.id ||= res.data || ""、提示「操作成功！」、关闭弹窗，并 await this.requestList() 刷新列表。（`callId`: process__list__c001__saveProcessTemplate, process__list__c003__templateList） → 结果：新增场景后端返回的模板 id 回填到 processObj.id 并完成一次列表刷新；点击「保存并设置节点」（submitProcess(1)）时在刷新后继续判定 showNodes && this.processObj.id，成立则追加调用 showProcessNodes() 打开流程节点弹窗。 （`src/views/process/list.vue#L51-L52`, `src/views/process/list.vue#L120-L136`）

### 打开流程节点维护弹窗（`flow_open_process_nodes`）
- **触发入口**：`流程节点` / `@click="showProcessNodes(row)"`（`src/views/process/list.vue#L33`）
- **前置条件**：需具备 processList.processNode 权限（v-perm）；this.processObj.id 非空（来自行 row.id，或保存流程后回填的 id）
  1. 条件：仅在 this.processObj.id 非空时（否则 showProcessNodes 在 if (!this.processObj.id) return 处中断，弹窗不打开） → showProcessNodes(row) 先用 row?.id / row?.name 同步 processObj，再把 showProcessNodesVis 置 true，打开 title 为空、width="1300px" 的弹窗；弹窗内以 v-if="showProcessNodesVis" 挂载共享组件 process-detail-list，并传入 :process-obj="processObj"。 → 结果：流程节点的增删改（节点类型、操作人、通过/驳回节点、表单、消息通知、排序、抄送等配置）全部由 process-detail-list 承接（该组件内部另有 13 个接口调用，未在本页切片展开）。 （`src/views/process/list.vue#L57-L60`, `src/views/process/list.vue#L139-L146`）

### 删除流程模板（`flow_delete_template`）
- **触发入口**：`删除` / `@click="deleteProcessTemplate(row)"`（`src/views/process/list.vue#L34-L35`）
- **前置条件**：需具备 processList.delete 权限（v-perm）；需在 $confirm('您确定删除当前流程吗？', '提示', {type: 'warning'}) 中点击「确定」；点取消使 await 抛错、方法中断且不发包
  1. 条件：仅在确认框点击「确定」后 → deleteProcessTemplate(row) 先 await this.$confirm('您确定删除当前流程吗？', '提示', {type: 'warning'})，确认后以 params = { shId: this.$getShId(), id: row.id } 调用 POST /admin/process/delProcessTemplate；res.errno !== 0 时提示 res.errmsg 并 return，成功则提示「删除成功！」并调用 this.requestList() 刷新列表。（`callId`: process__list__c002__delProcessTemplate, process__list__c003__templateList） → 结果：删除成功提示后按当前 page / pageSize 重新查询列表，tableData 与 num 同步更新；删除失败仅提示错误信息，列表不刷新。 （`src/views/process/list.vue#L148-L159`）

### 按流程名称搜索与翻页（`flow_search_and_paginate`）
- **触发入口**：`搜索输入框（placeholder「请输入流程名称进行搜索」）/ 分页 size-change、current-change` / `@input="handleSearch" / @size-change="handleSizeChange" / @current-change="requestList"`（`src/views/process/list.vue#L5-L11`, `src/views/process/list.vue#L40-L43`）
- **前置条件**：搜索框设置了 clearable，清空时同样触发 @input
  1. 条件：仅在搜索框 @input 触发时（handleSearch 被 debounce(..., 500) 包装，500ms 内连续输入只发最后一次） → handleSearch 在防抖窗口结束后把 this.page 置 1 并调用 this.requestList()；requestList 仅在 this.title 为真时把 title 加入 params（shId、page、limit 始终携带）。（`callId`: process__list__c003__templateList） → 结果：按流程名称条件重新查询第一页数据。 （`src/views/process/list.vue#L5-L11`, `src/views/process/list.vue#L170-L175`, `src/views/process/list.vue#L185-L188`）
  2. 条件：仅在分页组件触发 @size-change 或 @current-change 时 → handleSizeChange 先把 this.page 置 1 再调用 this.requestList()；翻页由 @current-change="requestList" 直接绑定，页码与每页条数通过 :current-page.sync="page"、:page-size.sync="pageSize" 双向同步，:page-sizes 取自 pageSizeArrayMixin，:total 绑定 num。（`callId`: process__list__c003__templateList） → 结果：按新的页码 / 每页条数重新拉取模板列表并刷新表格与总数。 （`src/views/process/list.vue#L40-L43`, `src/views/process/list.vue#L190-L193`）

### 跳转用户组设置页（`flow_nav_user_group`）
- **触发入口**：`用户组设置` / `@click="addProcessGroup"`（`src/views/process/list.vue#L15`）
- **前置条件**：需具备 processList.userGroupSetting 权限（v-perm）
  1. 条件：无条件 → addProcessGroup 执行 this.$router.push({ path: '/process/userGroup' })，跳转到「流程管理 -> 用户组列表」路由 process__userGroup。 → 结果：离开流程列表进入用户组列表页，跳转不携带 query 参数。 （`src/views/process/list.vue#L161-L166`, `src/router/index.js#L3867-L3874`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/process/list.vue#L16`）
  1. 条件：无条件 → returnBack 先调用 this.$closeTagView() 关闭当前多页签，再执行 this.$router.go(-1) 回退到浏览器历史上一页。 → 结果：回到进入流程列表之前的页面（返回/回退上一页）；若本页是历史首条记录，go(-1) 无历史可退，页面保持不动。 （`src/views/process/list.vue#L16`, `src/views/process/list.vue#L105-L108`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `process__list__c001__saveProcessTemplate` | 保存 | `POST /admin/process/addOrUpdateProcessTemplate` | `80c3595ab70400585de32a772284d8bcabd4e4ff5e5702e464c26d3a1cfbd05b` | if (!this.processObj.processName) return this.$message.error("流程名称不能为空"); | `src/views/process/list.vue#L129` |
| `process__list__c002__delProcessTemplate` | 删除 | `POST /admin/process/delProcessTemplate` | `77a352f2948d710421aadb4c5352f17a874a824f9d8a1d882e03599b338e7c62` | - | `src/views/process/list.vue#L155` |
| `process__list__c003__templateList` | requestList | `GET /admin/process/template/list` | `27510a7da1ce8e8340992e0470f4ed642802187822d9a9aa5238369c7cfc3563` | - | `src/views/process/list.vue#L177` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `process__list__c003__templateList` | `data.list` | `list` | 是 | - | `src/views/process/list.vue#L180` |
| `process__list__c003__templateList` | `data.count` | `count` | 是 | - | `src/views/process/list.vue#L182` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__process__processDetailList`（`src/components/process/processDetailList.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/process/list.vue#L107`）
  - `push` → `process__userGroup`（参数：无，`src/views/process/list.vue#L163-L165`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__process__processDetailList`：流程节点弹窗内挂载共享组件 process-detail-list（tagName process-detail-list），承担流程节点与分支条件的配置写操作，仅在 showProcessNodesVis 为真时实例化。（`src/views/process/list.vue#L57-L60`）
- **[route_navigation]** `process__userGroup (/process/userGroup)`：点击「用户组设置」通过 this.$router.push({ path: '/process/userGroup' }) 跳转到用户组列表页。（`src/views/process/list.vue#L161-L166`）
- **[route_navigation]** `$router.go(-1)`：点击「返回」先 $closeTagView() 关闭页签再 $router.go(-1) 回退上一页。（`src/views/process/list.vue#L105-L108`）
- **[api_mutation]** `/admin/process/addOrUpdateProcessTemplate`：保存流程模板的新增/更新写操作，成功后回填 id 并刷新列表。（`src/views/process/list.vue#L129-L134`）
- **[api_mutation]** `/admin/process/delProcessTemplate`：删除流程模板的写操作，二次确认后执行，成功后刷新列表。（`src/views/process/list.vue#L150-L158`）

- **边界/异常**：保存时流程名称输入框为空（this.processObj.processName 为假值） → submitProcess 第一行直接 return this.$message.error("流程名称不能为空")，不发起 /admin/process/addOrUpdateProcessTemplate 请求，弹窗保持打开。（`src/views/process/list.vue#L121`）
- **边界/异常**：保存接口返回 res.errno !== 0 → 仅 this.$message.warning(res.errmsg) 并 return，不关闭弹窗、不回填 id、不刷新列表。（`src/views/process/list.vue#L130`）
- **边界/异常**：删除确认弹窗点击取消（$confirm 的 Promise reject） → await this.$confirm(...) 抛错导致 deleteProcessTemplate 中断，不会调用 /admin/process/delProcessTemplate；该方法没有 try/catch，该 rejection 未被捕获。（`src/views/process/list.vue#L150-L155`）
- **边界/异常**：删除接口返回 res.errno !== 0 → 提示 res.errmsg 后 return，不提示「删除成功！」、不刷新列表。（`src/views/process/list.vue#L156`）
- **边界/异常**：列表接口返回 res.errno !== 0 → 仅弹出 this.$message.warning(res.errmsg) 并 return，tableLoading 停留在 true（加载遮罩不消失），tableData 保持上一次结果。（`src/views/process/list.vue#L176-L181`）
- **边界/异常**：列表接口成功但未返回 data，或 data 中无 list / count → res = res.data || {}，tableData = res.list || []（空数组）、num = res.count || 0，表格无数据时展示 Element 默认空数据提示（xhy-show-empty 只负责空单元格「—」占位）。（`src/views/process/list.vue#L179-L182`）
- **边界/异常**：点击「流程节点」或「保存并设置节点」时 this.processObj.id 为空 → showProcessNodes 在 if (!this.processObj.id) return 处直接返回，流程节点弹窗不打开（避免对不存在的模板发起节点配置）。（`src/views/process/list.vue#L135`, `src/views/process/list.vue#L139-L145`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：流程节点的增删改（节点类型、操作人、表单、消息通知、排序、抄送等）封装在共享组件 process-detail-list（conditional，内部 13 个接口，含 processTemplateDetail、formListProcess、groupUsers、branchOperateOptions 等）中，其内部交互与写操作细节未在本页切片展开。（`src/views/process/list.vue#L57-L60`）
- **[other]**（`refId=None`）：本页未应用 mixin（mixinsApplied 为空），pageSizeArrayMixin 由全局 mixin 注入，分页 sizes 选项的实际取值未在页面文件中硬编码。（`src/views/process/list.vue#L40-L43`, `src/views/process/list.vue#L73-L77`）
