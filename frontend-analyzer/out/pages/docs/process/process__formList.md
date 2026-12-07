# `/process/formList` — 流程管理 > 表单管理

- **`pageId`**：`process__formList` · **菜单域**：`process` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/process/form/formListManage.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3927-L3934`

## 一、页面概览

「表单管理」页（/process/formList，路由 name=formList）位于「流程管理 / 表单管理」，用于维护流程表单列表（列表请求固定 useTo=2）：标题搜索、分页、新建（下拉选「流程表单」或「打分表单」）、重命名、进入「表单」字段配置页与删除。首屏由 created 发起 POST /admin/process/formList（page、size、shId、title、useTo，useTo 默认 2），删除走 POST /admin/process/deleteForm；新建与重命名分别调用 createForm / updateForm（后端契约未匹配这两条，故契约 apiCalls 只收录 2 条）。页面混入 pageStateMixin，会从 Vuex pageCommonState 恢复并在离开时回写 page、size、title。左侧菜单显隐由后端 res.path 动态重算，但该路由不在免登录 whiteList 内、进入须登录，且无 adminPerm 级别拦截、也不按后端菜单路径拦截 URL 直达。行内「表单」按钮跨页跳转 /process/formField，「返回」执行 $closeTagView() + $router.go(-1)。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「流程管理 -> 表单管理」进入 /process/formList（父路由 /process 的 meta.title=流程管理）；跨页入口还有证书流程配置页（/process/certProcessList）与证书配置区（cert/certList）里的「去设置」按钮，二者都执行 clickFormList → this.$router.push({ path: '/process/formList' })。已登录用户也可直接输入该 URL。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/process/formList`） · 静态隐藏：`False`
- 路由静态声明未加 hidden（meta 只有 title「表单管理」，既无 meta.hidden 也无 meta.adminPerm），其显示与否完全由运行时按后端菜单重算
- permission.js 的 getAddRoute 遍历本地路由树，对无 meta.adminPerm 的子路由按 child.meta.hidden = !checkPathExistence(role, route[i].path, menuPath(route[i], child)) 计算：后端返回的 res.path 命中 /process/formList 时左侧菜单显示，未返回时隐藏；该计算只回写 meta.hidden，仅影响左侧导航展示

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 免登录白名单内：permission.js 只对 whiteList.includes(to.path) 直接放行，其余路径要求 getShId()、getAdminId()、getAuthorization() 三者齐备，缺任一即 next({path:'/login'}) 重定向
- 登录后 loadChamberRoutes() 拉取后端菜单并 router.addRoutes 全量注册异步路由，beforeEach 只按登录态与 to.matched 上的 meta.adminPerm 拦截；本路由无 meta.adminPerm，因此不存在按管理员级别拦截，也不存在 proRouter 物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部「新建表单」是 el-dropdown（@command="create"），两个下拉项的 command 固定为字符串 '2'（流程表单，tooltip「用于流程审核的表单，自定义字段填写，不能多页填写」）与 '3'（打分表单，tooltip「用于打分的表单，可多页填写，可设置打分项」）
- 顶部原本的流程表单/打分表单切换 el-radio-group 与列表「表单类型」列在模板中已被整段注释，页面没有可见入口修改 useTo，data 中 useTo 恒为 2（流程表单）
- 列表操作列固定渲染「编辑」「表单」「删除」三个 type="text" 按钮，均无 v-if 守卫
- 新建/编辑弹窗标题由 formObj 决定：formObj.id 存在时为「编辑表单」，否则为「新建流程表单」或「新建打分表单」（模板表达式 `新建${formObj.useTo === 2 ? '流程' : '打分'}表单`）；弹窗宽 500px、居中、:close-on-click-modal="false"
- 顶部「数量: {{ total }}」显示列表总数；标题搜索框 placeholder「请输入标题搜索」、clearable，@input 触发 _search

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 4 处前端调用点全部命中后端契约（共 4 条路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件 → 局部混入 pageStateMixin（mixins: [pageStateMixin]）的 created 先执行：以 this.$route.fullPath 为 key 从 Vuex 读取 this.$store.state.pageCommonState[当前 fullPath]，把其中与组件同名字段逐个覆盖回 data（pageStateObjKey 值 ?? 原值）。；结果：若上次离开本页时缓存过 page / size / title，则恢复上次的分页与搜索词；否则沿用 data 默认 page=1、size=10、title=''。 （证据：`src/common/pageStateMixin.js#L10-L20`, `src/views/process/form/formListManage.vue#L88-L89`, `src/views/process/form/formListManage.vue#L90-L104`）
2. **[created]** 条件：无条件 → 组件 created 先赋值 this.needSetDataKeyMixin = ['page', 'size', 'title']，再 await this.getList()：getList 组装 params = { page, size, shId: this.$getShId(), title, useTo } 后调用 formListProcess(params)（api 模块内部还有 params.useTo ??= 2 兜底，并固定 POST /process/formList）。注意 getList 未 return 请求 Promise（内部用 .then 且无 return），因此这里的 await 实际不阻塞 created，请求异步完成。（覆盖 `callId`: process__formList__c001__formListProcess）；结果：res.errno !== 0 时 $message.warning(res.errmsg) 并提前 return；errno === 0 时取 res = res.data || {}，把 res.list 写入 this.list、res.total 写入 this.total。 （证据：`src/views/process/form/formListManage.vue#L106-L110`, `src/views/process/form/formListManage.vue#L121-L137`, `src/views/process/form/formListManage.vue#L129`, `src/api/process.js#L240-L243`）

## 四、用户核心交互流

### 新建流程表单或打分表单（`flow_create_form`）
- **触发入口**：`「新建表单」下拉：流程表单 / 打分表单` / `@command="create"`（`src/views/process/form/formListManage.vue#L17-L32`）
- **前置条件**：下拉项 command 为 '2'（流程表单）或 '3'（打分表单），create 内用 Number(useTo) 归一成数字；弹窗内「表单名称」必填：this.formObj.title 为空时点「确 定」只提示「请填写标题！」，不发请求
  1. 条件：无条件 → create(useTo) 把 this.formObj 重置为 { title: '', id: '', useTo: Number(useTo) } 并置 this.formVis = true 打开弹窗；弹窗标题按 formObj.id 与 formObj.useTo 动态渲染（无 id 时为「新建流程表单」或「新建打分表单」）。 → 结果：弹出 500px 居中的表单名称输入弹窗，等待填写标题。 （`src/views/process/form/formListManage.vue#L150-L157`, `src/views/process/form/formListManage.vue#L68-L74`）
  2. 条件：仅在 this.formObj.title 非空时 → updateForm() 先执行 let api = this.formObj.id ? updateForm : createForm（新建时 formObj.id 为空串，故选 createForm），组装 param = { title, shId: this.$getShId(), useTo }（无 id 时不附加 id），再 await api(param)。（`callId`: process__formList__c002__createForm, process__formList__c003__updateForm） → 结果：res.errno !== 0 时 $message.warning(res.errmsg) 并 return（弹窗保持打开）；成功时先 this.getList() 刷新列表，再 this.formVis = false 关闭弹窗。 （`src/views/process/form/formListManage.vue#L168-L181`, `src/views/process/form/formListManage.vue#L169`, `src/api/process.js#L208-L210`）

### 编辑（重命名）已有表单（`flow_edit_form`）
- **触发入口**：`行内「编辑」` / `@click="update(row)"`（`src/views/process/form/formListManage.vue#L56`）
- **前置条件**：任意行均可点击（按钮无 v-if 守卫）
  1. 条件：无条件 → update(row) 用行数据填充 this.formObj = { title: row.title, id: row.id, useTo: row.useTo } 并置 this.formVis = true，弹窗标题因 formObj.id 非空显示「编辑表单」。 → 结果：弹出预填了原表单名称的编辑弹窗。 （`src/views/process/form/formListManage.vue#L159-L166`, `src/views/process/form/formListManage.vue#L68-L74`）
  2. 条件：仅在 formObj.title 非空时 → updateForm() 因 this.formObj.id 为真而选择 updateForm 接口，param 组装 { title, shId, useTo } 后再追加 param.id，await 调用。 → 结果：errno !== 0 时提示 res.errmsg 并保持弹窗；成功时刷新列表（getList）并关闭弹窗。 （`src/views/process/form/formListManage.vue#L168-L181`, `src/views/process/form/formListManage.vue#L176-L177`, `src/api/process.js#L216-L218`）

### 打开表单的字段配置页（`flow_open_form_fields`）
- **触发入口**：`行内「表单」` / `@click="goToUpdateForm(row)"`（`src/views/process/form/formListManage.vue#L57`）
- **前置条件**：row.id 非空，否则 goToUpdateForm 直接 return 不跳转
  1. 条件：仅在 row.id 非空时 → goToUpdateForm(row) 执行 this.$router.push({ path: '/process/formField', query: { title: row.title, formId: row.id, useTo: row.useTo } })。 → 结果：进入该表单的字段配置页 /process/formField，并把标题、表单ID、表单用途透传给目标页。 （`src/views/process/form/formListManage.vue#L188-L198`）

### 删除表单（`flow_delete_form`）
- **触发入口**：`行内「删除」` / `@click="delForm(row)"`（`src/views/process/form/formListManage.vue#L58`）
- **前置条件**：二次确认弹窗「确认删除此表单吗？」（$confirm，type: 'warning'）需点击确认；delForm 内没有 row.id 空值校验，直接以 row.id 作为 formId 提交
  1. 条件：无条件 → await this.$confirm('确认删除此表单吗？', '提示', { type: 'warning' }) 弹出二次确认；delForm 没有 try/catch，用户取消时该 await 抛错并中断方法，后续删除请求不会执行。 → 结果：未确认则不发起删除，列表保持不变。 （`src/views/process/form/formListManage.vue#L182-L183`）
  2. 条件：仅在二次确认通过后 → await delForm({ formId: row.id, shId: this.$getShId() }) 调用 POST /admin/process/deleteForm，随后按 res.errno === 0 ? 'success' : 'warning' 弹出 res.errmsg，并无条件调用 this.getList() 刷新列表。（`callId`: process__formList__c004__delForm） → 结果：删除结果以消息提示反馈，列表重新加载；本页不做删除后的页码回退。 （`src/views/process/form/formListManage.vue#L182-L187`, `src/views/process/form/formListManage.vue#L184`, `src/api/process.js#L224-L226`）

### 按标题搜索表单（`flow_search_form`）
- **触发入口**：`标题搜索框「请输入标题搜索」` / `@input="_search"`（`src/views/process/form/formListManage.vue#L14-L15`）
- **前置条件**：输入框 clearable，v-model.trim 会先去掉首尾空格
  1. 条件：无条件 → _search() 先把 this.page 置为 1，再调用 getList()，params.title 取当前 this.title（useTo 恒为 2）。 → 结果：按标题过滤并回到第 1 页重新加载列表。 （`src/views/process/form/formListManage.vue#L112-L115`, `src/views/process/form/formListManage.vue#L121-L128`）

### 翻页与切换每页条数（`flow_paginate_form`）
- **触发入口**：`列表分页器（页码 / 每页条数）` / `@current-change="handleCurrentChange"、@size-change="handleSizeChange"`（`src/views/process/form/formListManage.vue#L63-L66`）
- **前置条件**：pageSizeArrayMixin 由 main.js 全局混入的 commonMixins 提供，取值 [10, 20, 50, 100]
  1. 条件：仅在页码变化时（@current-change） → handleCurrentChange(val) 把 this.page 置为 val 后调用 getList()。 → 结果：按新页码重新请求并渲染对应页数据。 （`src/views/process/form/formListManage.vue#L139-L142`）
  2. 条件：仅在每页条数变化时（@size-change） → handleSizeChange(size) 把 this.size 置为 size、this.page 置为 1，再调用 getList()。 → 结果：切换每页条数后从第 1 页重新加载。 （`src/views/process/form/formListManage.vue#L144-L148`, `src/common/mixins/commonMixins.js#L9`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`「返回」` / `@click="returnBack"`（`src/views/process/form/formListManage.vue#L33`）
  1. 条件：无条件 → returnBack 是页面自有方法（非 mixin）：先 this.$closeTagView() 关闭当前多标签页，再 this.$router.go(-1) 回退上一页。 → 结果：关闭当前标签页并回退到上一页。 （`src/views/process/form/formListManage.vue#L117-L120`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `process__formList__c001__formListProcess` | 初始化/加载 | `POST /admin/process/formList` | `d1d8b850c268579b9210e546b92fcc44de94797aabe260b603845d239487b043` | - | `src/views/process/form/formListManage.vue#L129` |
| `process__formList__c002__createForm` | 确 定 | `POST /admin/process/createForm` | `b49d543798722a677df737fd1e201983b9ecfdc44af8c495463d7bda718ac13d` | else of if (this.formObj.id) ; if(!this.formObj.title) return this.$message.warning('请填写标题！') | `src/views/process/form/formListManage.vue#L177` |
| `process__formList__c003__updateForm` | 确 定 | `POST /admin/process/updateForm` | `003e58accc0e4c4b52a6ae1f865a9b311ed276c983289b648a32a92df9945173` | if (this.formObj.id) ; if(!this.formObj.title) return this.$message.warning('请填写标题！') | `src/views/process/form/formListManage.vue#L177` |
| `process__formList__c004__delForm` | 删除 | `POST /admin/process/deleteForm` | `467291c0ed86c3cc08535c1a593a8604b4db15b61b374cf39175d91bc5715c13` | - | `src/views/process/form/formListManage.vue#L184` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `process__formList__c001__formListProcess` | `data.list` | `list` | 是 | - | `src/views/process/form/formListManage.vue#L133` |
| `process__formList__c001__formListProcess` | `data.total` | `total` | 是 | - | `src/views/process/form/formListManage.vue#L134` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/process/form/formListManage.vue#L119`）
  - `push` → `process__formField`（参数：title, formId, useTo，`src/views/process/form/formListManage.vue#L190-L197`）

## 七、副作用与异常边界

- **[vuex_write]** `Vuex:pageCommonState[当前 $route.fullPath]`：局部混入 pageStateMixin 在 beforeDestroy 时按 needSetDataKeyMixin（['page', 'size', 'title']）收集字段，commit('PAGE_COMMON_STATE', [currentRouteName, {...旧值, ...新值}]) 写入 Vuex，供下次进入同 URL 时恢复。（`src/common/pageStateMixin.js#L22-L28`, `src/common/pageStateMixin.js#L30-L39`, `src/views/process/form/formListManage.vue#L107`）
- **[route_navigation]** `process__formField`：列表行「表单」按钮 goToUpdateForm 在 row.id 非空时 push /process/formField，携带 query { title, formId, useTo }，进入该表单的字段配置页。（`src/views/process/form/formListManage.vue#L188-L198`）
- **[route_navigation]** `router.go(-1) 返回上一页`：「返回」调用页面自有 returnBack：先 $closeTagView() 关闭当前多标签页，再 $router.go(-1) 回退上一页。（`src/views/process/form/formListManage.vue#L33`, `src/views/process/form/formListManage.vue#L117-L120`）

- **边界/异常**：弹窗内表单名称为空时点击「确 定」 → updateForm 首行 if(!this.formObj.title) return this.$message.warning('请填写标题！')，不发起任何请求，弹窗保持打开。（`src/views/process/form/formListManage.vue#L168-L170`）
- **边界/异常**：formListProcess 返回 errno !== 0 → $message.warning(res.errmsg) 后提前 return，this.list 与 this.total 保持上一次状态。（`src/views/process/form/formListManage.vue#L129-L131`）
- **边界/异常**：formListProcess 返回 errno === 0 但 data 为空 → res = res.data || {} 后 this.list 回退为 []、this.total 为 undefined，表格展示空列表。（`src/views/process/form/formListManage.vue#L131-L135`）
- **边界/异常**：删除时在二次确认弹窗点取消或关闭 → $confirm 抛错而 delForm 未包 try/catch，方法中断、删除请求不会发出，同时会产生未捕获的 Promise 拒绝（控制台警告），列表与弹窗状态不变。（`src/views/process/form/formListManage.vue#L182-L184`）
- **边界/异常**：删除成功后当前页可能已空 → delForm 无条件调用 getList() 且未做页码回退（未使用全局 commonMixins 的 delUpdatePage），若删掉当前页最后一条会停留在空列表上。（`src/views/process/form/formListManage.vue#L185-L186`, `src/common/mixins/commonMixins.js#L67-L73`）
- **边界/异常**：行数据 row.id 为空时点击「表单」 → goToUpdateForm 首行 if (!row.id) return，不跳转、不提示。（`src/views/process/form/formListManage.vue#L188-L189`）
- **边界/异常**：流程表单/打分表单筛选切换在模板中被注释 → 顶部 el-radio-group 与列表「表单类型」列都被整段注释、没有入口，this.useTo 恒为 2；列表请求始终带 useTo=2（api 模块还有 params.useTo ??= 2 兜底），因此新建「打分表单」（create 传 useTo=3）后它是否会出现在当前列表，取决于后端 /admin/process/formList 对 useTo 的过滤规则，前端无法确认（见 uncertainties）。（`src/views/process/form/formListManage.vue#L5-L8`, `src/views/process/form/formListManage.vue#L45-L52`, `src/views/process/form/formListManage.vue#L97`, `src/api/process.js#L241`）
- **边界/异常**：弹窗内点击「返 回」 → 仅把 formVis 置为 false 关闭弹窗，不发起请求、也不清空 formObj。（`src/views/process/form/formListManage.vue#L77`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：本页 useTo 固定为 data 默认 2（流程表单/打分表单切换的 radio-group 已被整段注释），list 请求的 useTo 语义与「打分表单是否可见」完全取决于后端 /admin/process/formList 对 useTo 的过滤规则；源码中不存在第二处 list 查询，无法从前端确认打分表单如何被列出。（`src/views/process/form/formListManage.vue#L5-L8`, `src/views/process/form/formListManage.vue#L121-L128`, `src/api/process.js#L240-L243`）
