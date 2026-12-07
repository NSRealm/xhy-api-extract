# `/process/approvalList` — 流程管理 > OA模板

- **`pageId`**：`process__approvalList` · **菜单域**：`process` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/process/approvalProcess/approvalList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3943-L3950`

## 一、页面概览

「OA模板」页（/process/approvalList）位于左侧导航「流程管理 -> OA模板」，用于维护 OA 申请模板（模板标题、绑定流程、申请权限、是否启用）。静态路由未隐藏也未配置 meta.adminPerm，左侧菜单是否出现由 permission.js 在拿到后端角色菜单后按 res.path 动态重算，登录后可直接以 URL 直达。页面初始化仅调用 /admin/process/form/list 拉取分页列表；页内提供新建/编辑弹窗（打开时联动 /admin/process/template/list 填充绑定流程下拉）、启用/停用开关（/admin/process/form/online）、删除（/admin/process/form/delete），以及跳转 /activitySet/question 表单设计页的「表单」入口。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「流程管理 -> OA模板」进入 /process/approvalList（routeName=approvalList，menuTrail=[流程管理, OA模板]）；页面不读取任何 query/params，已登录管理员也可直接以 URL 打开。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/process/approvalList`） · 静态隐藏：`False`
- 路由在 asyncRouterMap 中异步注册，未设置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内（staticHidden=false）
- permission.js 的 getAddRoute 在拿到后端角色菜单后重算 meta.hidden：因本路由没有 meta.adminPerm，第 42–44 行走 else 分支 child.meta.hidden = !checkPathExistence(role, route[i].path, path)，后端返回 /process/approvalList 路径时左侧菜单显示、未返回时隐藏；该重算只影响左侧导航展示

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由未列入 permission.js 第 135 行的 whiteList 数组，beforeEach 第 158–168 行要求 getShId()、getAdminId()、getAuthorization() 三者齐备，缺一即被重定向至 /login
- 登录后动态路由全量 addRoutes 注册，beforeEach 仅按登录态与 to.matched[].meta.adminPerm 拦截，本路由无 meta.adminPerm 级别限制、无 proRouter 物理裁剪，也不按 res.path 拦截 URL 直达

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部「新建模板」「返回」按钮与「数量：{{total}}」均无 v-if/:disabled 条件，进入页面即可见
- 「是否启用」列用 el-switch 绑定 scope.row.online（:active-value=true、:inactive-value=false），change 时触发 openOnline($event, scope.row, scope.$index)；方法内先 if (!row.id) return 兜底
- 行内「编辑」「表单」「删除」三个文字按钮始终渲染，均以 @click.stop 调用；updateDialog、gotoForm、delApproval 的方法内兜底都只有 if (!row.id) return，gotoForm 并不校验 row.formId，formId 缺省时仍以 formId: undefined 拼进 query 跳转
- 编辑/新建弹窗标题绑定的是 approvalVis.id ? '编辑OA模板' : '新建OA模板'，而 approvalVis 是布尔量，其 .id 恒为 undefined，故标题实际恒为「新建OA模板」；是否以编辑态提交由 updateApproval 中的 Boolean(this.approvalObj.id) 决定是否附带 id
- 弹窗「申请权限」下拉选项来自硬编码 applyRoleList：{id:0,name:'用户'}、{id:1,name:'会员'}、{id:2,name:'管理员'}；「绑定流程」下拉遍历 processList（/admin/process/template/list 返回值）
- 表格首列为 type="selection" 且带 reserve-selection（依赖 :row-key="row => row.id"），但页面未监听 selection-change、也没有批量操作按钮，勾选不参与任何请求；「是否启用」列声明 sortable 但未监听 sort-change，排序只由 el-table 在当前页数据上做客户端排序，不下发排序参数、不重置分页

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页共 7 处前端调用点，其中 5 处命中后端契约（对应 5 条去重后端路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。其余 2 处调用（/admin/member_field/updateExtendMemberField{*}（UNMATCHED_FRONTEND_ONLY）、/admin/member_field/updateMemberField{*}（UNMATCHED_FRONTEND_ONLY））未匹配到后端 v1 契约路由，其服务端鉴权策略暂无法基于后端契约断言。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 钩子先把 this.needSetDataKeyMixin 赋值为 ['page','limit']（本页未引入读取该字段的 tableMixins/pageStateMixin，赋值为惰性属性、无可见副作用），随后 await this.getList()：以 shId=this.$getShId()、page=this.page、limit=this.limit 请求 /admin/process/form/list；errno !== 0 时 $message.warning(res.errmsg) 后 return，成功则把 data.count 写入 total、data.list 写入 list，并把 loading 置 false。（覆盖 `callId`: process__approvalList__c001__getApprovalList）；结果：首屏渲染 OA 模板分页表格；序号列由 getTableIndex 计算为 (this.page - 1) * this.limit + index + 1，实现跨页连续编号（规避服务端分页下 type=index 每页从 1 重数的 bug 8241）。 （证据：`src/views/process/approvalProcess/approvalList.vue#L114-L117`, `src/views/process/approvalProcess/approvalList.vue#L128-L139`, `src/views/process/approvalProcess/approvalList.vue#L119-L122`）

## 四、用户核心交互流

### 新建 OA 申请模板（`flow_new_template`）
- **触发入口**：`新建模板` / `@click="newApproval"`（`src/views/process/approvalProcess/approvalList.vue#L8-L10`）
- **前置条件**：按钮无可见性条件，进入页面即可点击；弹窗在流程下拉数据请求结束后才打开：newApproval 内先 await this.getProcess()，之后才 approvalVis = true；但 getProcess 失败只 $message.warning 后返回、不抛错，因此接口失败也会照常弹出弹窗（绑定流程下拉为空或沿用旧数据）
  1. 条件：无条件 → 把 approvalObj 重置为 {id:'', title:'', processTemplateId:'', online:false, applyRole:2}，再 await this.getProcess()：以 shId=this.$getShId()、page=1、limit=0 请求 /admin/process/template/list，errno !== 0 时 $message.warning(res.errmsg) 后 return，成功则把 data.list 写入 processList。（`callId`: process__approvalList__c005__templateList） → 结果：「绑定流程」下拉拿到模板流程选项；随后 approvalVis = true 打开「新建OA模板」弹窗，applyRole 默认 2（管理员）。 （`src/views/process/approvalProcess/approvalList.vue#L210-L220`, `src/views/process/approvalProcess/approvalList.vue#L199-L208`）
  2. 条件：无条件（弹窗内点击「确 定」时） → updateApproval() 组装 params={title, shId:this.$getShId(), processTemplateId:Number(approvalObj.processTemplateId), online, applyRole:Number(approvalObj.applyRole)}；仅当 Boolean(this.approvalObj.id) 为真才追加 params.id；再 await updateApproval(params) 请求 /admin/process/form/addOrUpdateProcessForm。（`callId`: process__approvalList__c006__updateApproval） → 结果：errno !== 0 时 $message.warning(res.errmsg) 并停留弹窗；成功则 approvalVis = false 关闭弹窗并 await this.getList() 刷新列表总数与数据。 （`src/views/process/approvalProcess/approvalList.vue#L235-L248`, `src/views/process/approvalProcess/approvalList.vue#L76`）

### 编辑已有 OA 申请模板（`flow_edit_template`）
- **触发入口**：`编辑` / `@click.stop="updateDialog(scope.row)"`（`src/views/process/approvalProcess/approvalList.vue#L34`）
- **前置条件**：行数据 row.id 非空（updateDialog 首行 if(!row.id) return）
  1. 条件：无条件（row.id 非空时） → updateDialog(row) 先把行数据回填为 approvalObj={id:row.id, title, processTemplateId, online, applyRole}，再 await this.getProcess() 重新请求 /admin/process/template/list（shId、page:1、limit:0）刷新 processList。（`callId`: process__approvalList__c005__templateList） → 结果：弹窗以回填数据展示（标题仍为「新建OA模板」，见边界说明），approvalVis = true 打开。 （`src/views/process/approvalProcess/approvalList.vue#L222-L233`, `src/views/process/approvalProcess/approvalList.vue#L199-L208`）
  2. 条件：无条件（弹窗内点击「确 定」时） → updateApproval() 因 approvalObj.id 非空而附带 params.id，await updateApproval(params) 请求 /admin/process/form/addOrUpdateProcessForm 执行更新。（`callId`: process__approvalList__c006__updateApproval） → 结果：失败仅 warning 提示；成功关闭弹窗并 await this.getList() 重新拉取列表。 （`src/views/process/approvalProcess/approvalList.vue#L235-L248`）

### 启用/停用 OA 模板（`flow_toggle_online`）
- **触发入口**：`是否启用开关（el-switch）` / `@change="openOnline($event, scope.row, scope.$index)"`（`src/views/process/approvalProcess/approvalList.vue#L24-L29`）
- **前置条件**：行数据 row.id 非空（openOnline 首行 if(!row.id) return）；v-model 已先把 scope.row.online 就地改写为新值，方法内再以 val 组装请求；二次确认弹窗：!val 时文案「是否关闭？」，否则「是否开启？」（$confirm type:warning）
  1. 条件：仅在 $confirm 被确认时（.then 分支） → 调用 /admin/process/form/online，参数 {shId:this.$getShId(), id:row.id, online:val}；回调用空实现 .then(res => {})，既不提示也不刷新列表。（`callId`: process__approvalList__c004__updateApprovalOnline） → 结果：开关在界面上保持 v-model 改写后的新状态，页面不重新拉取列表、无成功提示。 （`src/views/process/approvalProcess/approvalList.vue#L182-L193`）
  2. 条件：仅在用户在 $confirm 中取消时（.catch 分支） → 调用 this.getList() 重新请求 /admin/process/form/list。（`callId`: process__approvalList__c001__getApprovalList） → 结果：用服务端数据把被开关就地改写的 online 状态复原。 （`src/views/process/approvalProcess/approvalList.vue#L194-L196`）

### 删除 OA 申请模板（`flow_delete_template`）
- **触发入口**：`删除` / `@click.stop="delApproval(scope.row)"`（`src/views/process/approvalProcess/approvalList.vue#L36`）
- **前置条件**：行数据 row.id 非空（delApproval 首行 if (!row.id) return）；二次确认文案：「确定要删除该申请类型吗？删除后关联数据会丢失且不可恢复，请谨慎操作！」
  1. 条件：仅在 $confirm 被确认后（await 通过） → 调用 /admin/process/form/delete，参数 {id:row.id, shId:this.$getShId()}；按 res.errno === 0 选择 $message.success 或 $message.warning 提示 res.errmsg。（`callId`: process__approvalList__c007__delApproval） → 结果：删除成功后 await this.getList() 重新拉取列表；失败仅提示不刷新。 （`src/views/process/approvalProcess/approvalList.vue#L261-L267`）

### 打开模板绑定的申请表单设计页（`flow_goto_form`）
- **触发入口**：`表单` / `@click.stop="gotoForm(scope.row)"`（`src/views/process/approvalProcess/approvalList.vue#L35`）
- **前置条件**：行数据 row.id 非空（gotoForm 首行 if (!row.id) return）
  1. 条件：无条件（row.id 非空时） → this.$router.push({path:'/activitySet/question', query:{id: row.id, questionName: row.title, type: 18, formId: row.formId}})，跨页跳转到表单设计页。 → 结果：离开 OA 模板列表，携带模板 id、名称、type=18 与表单 id 进入 activitySet__question 页面编辑申请表单。 （`src/views/process/approvalProcess/approvalList.vue#L249-L260`）

### 切换页码与每页条数（`flow_pagination`）
- **触发入口**：`分页器（total, sizes, prev, pager, next）` / `@current-change="handleCurrentChange" / @size-change="handleSizeChange"`（`src/views/process/approvalProcess/approvalList.vue#L41-L45`）
- **前置条件**：分页器 :current-page.sync="page"、:page-size.sync="limit" 已把页码/条数写回 data；每页条数候选来自全局 commonMixins 的 pageSizeArrayMixin（[10, 20, 50, 100]）
  1. 条件：无条件 → handleCurrentChange(val) 先 this.page = val 再调用 getList()；handleSizeChange(val) 先 this.limit = val、this.page = 1 再调用 getList()，两者都重新请求 /admin/process/form/list。（`callId`: process__approvalList__c001__getApprovalList） → 结果：列表数据与总数按新分页参数刷新，序号列按新页码偏移重新编号。 （`src/views/process/approvalProcess/approvalList.vue#L140-L149`, `src/common/mixins/commonMixins.js#L7-L11`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/process/approvalProcess/approvalList.vue#L11`）
  1. 条件：无条件 → returnBack() 先执行 this.$closeTagView() 关闭当前多页签，再执行 this.$router.go(-1) 返回上一页。 → 结果：关闭本页标签并回退到上一个浏览历史页面（通常是流程管理入口或其来源页）。 （`src/views/process/approvalProcess/approvalList.vue#L123-L127`）

### 不可达死代码：会员字段启用开关（open）（`flow_unreachable_open`）
- **触发入口**：`无模板入口（不可达死代码）` / `open(val, row, index)（模板未绑定）`（`src/views/process/approvalProcess/approvalList.vue#L150-L181`）
- **前置条件**：模板中没有任何事件绑定到 open()（「是否启用」列实际绑定 openOnline），该流程在运行时永不触发
  1. 条件：不发起：模板无绑定入口，属不可达死代码（若执行则按 row.isExpand 区分调用 updateExtendMemberField 或 updateMemberField） → 登记死代码方法 open() 内的条件调用 `(row.isExpand ? updateExtendMemberField : updateMemberField)(param, urls)`，分别对应 `/admin/member_field/updateExtendMemberField{*}` 与 `/admin/member_field/updateMemberField{*}`。（`callId`: process__approvalList__c002__updateExtendMemberField, process__approvalList__c003__updateMemberField） → 结果：运行时永不触发，仅保留契约调用点完整登记。 （`src/views/process/approvalProcess/approvalList.vue#L171`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `process__approvalList__c001__getApprovalList` | 初始化/加载 | `GET /admin/process/form/list` | `19992e93f5815ad23cd852bd0f7655727da9f0a4b8bd45525f855793d7b5989b` | - | `src/views/process/approvalProcess/approvalList.vue#L129-L133` |
| `process__approvalList__c002__updateExtendMemberField` | open | `POST /admin/member_field/updateExtendMemberField{*}` | `UNMATCHED_FRONTEND_ONLY` | if (row.isExpand) | `src/views/process/approvalProcess/approvalList.vue#L171` |
| `process__approvalList__c003__updateMemberField` | open | `POST /admin/member_field/updateMemberField{*}` | `UNMATCHED_FRONTEND_ONLY` | else of if (row.isExpand) | `src/views/process/approvalProcess/approvalList.vue#L171` |
| `process__approvalList__c004__updateApprovalOnline` | el-switch | `POST /admin/process/form/online` | `cf061d686c89570cba92a4ae4bf512b8d0ef1a3098044e3da062ccb31e195d5c` | if(!row.id) return; | `src/views/process/approvalProcess/approvalList.vue#L188-L192` |
| `process__approvalList__c005__templateList` | getProcess | `GET /admin/process/template/list` | `27510a7da1ce8e8340992e0470f4ed642802187822d9a9aa5238369c7cfc3563` | - | `src/views/process/approvalProcess/approvalList.vue#L200-L204` |
| `process__approvalList__c006__updateApproval` | 确 定 | `POST /admin/process/form/addOrUpdateProcessForm` | `3a73b696250847b9838c7e41b953f56baaf79cb4d18f76f109bee1ffe928e935` | - | `src/views/process/approvalProcess/approvalList.vue#L244` |
| `process__approvalList__c007__delApproval` | 删除 | `POST /admin/process/form/delete` | `1a996f836c8cf647dea294dd04eeb7cbbf6f7cb8fb8ddaa2cc73ceb328f1046f` | if (!row.id) return; | `src/views/process/approvalProcess/approvalList.vue#L264` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `process__approvalList__c001__getApprovalList` | `data.count` | `count` | 是 | - | `src/views/process/approvalProcess/approvalList.vue#L136` |
| `process__approvalList__c001__getApprovalList` | `data.list` | `list` | 是 | - | `src/views/process/approvalProcess/approvalList.vue#L137` |
| `process__approvalList__c005__templateList` | `data.list` | `list` | 是 | - | `src/views/process/approvalProcess/approvalList.vue#L207` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/process/approvalProcess/approvalList.vue#L126`）
  - `push` → `activitySet__question`（参数：id, questionName, type, formId，`src/views/process/approvalProcess/approvalList.vue#L251-L259`）

## 七、副作用与异常边界

- **[route_navigation]** `activitySet__question`：行内「表单」按钮 gotoForm 以 query {id, questionName, type:18, formId} push 跳转到 /activitySet/question 表单设计页。（`src/views/process/approvalProcess/approvalList.vue#L249-L260`）
- **[route_navigation]** `router.go(-1)`：「返回」按钮 returnBack 先 $closeTagView() 关闭页签再 $router.go(-1) 返回上一页。（`src/views/process/approvalProcess/approvalList.vue#L11`, `src/views/process/approvalProcess/approvalList.vue#L123-L127`）
- **[api_mutation]** `src/api/process.js#updateApprovalOnline`：切换「是否启用」开关时经二次确认后提交 /admin/process/form/online 修改模板启用状态，成功后不刷新列表也不提示。（`src/views/process/approvalProcess/approvalList.vue#L182-L197`）

- **边界/异常**：/admin/process/form/list 返回 res.errno !== 0 → getList 进入时并没有把 loading 置 true（本页 loading 只在成功分支末尾被置 false，实际恒为 false），失败时直接 $message.warning(res.errmsg) 后 return，total/list 保持原值，表格也不会出现加载遮罩；若请求在 HTTP 层直接 reject，getList 无 try/catch，调用处（created / 分页回调）不会捕获该 rejection。（`src/views/process/approvalProcess/approvalList.vue#L134-L138`）
- **边界/异常**：开关所在行的 row.id 为空 → openOnline 首行 if(!row.id) return，不弹确认框、不发 /admin/process/form/online，但 el-switch 的 v-model 已先把 scope.row.online 改写，需重新拉取列表才能复原。（`src/views/process/approvalProcess/approvalList.vue#L182-L184`, `src/views/process/approvalProcess/approvalList.vue#L24-L29`）
- **边界/异常**：用户在启用/停用二次确认框点「取消」 → $confirm 进入 .catch 分支，调用 getList() 重新请求列表以复原被就地改写的 online 状态。（`src/views/process/approvalProcess/approvalList.vue#L194-L196`）
- **边界/异常**：启用/停用二次确认点「确定」后接口返回 errno !== 0 或请求本身 reject → 内层 updateApprovalOnline(...).then(res => {}) 既不判断 res.errno 也不接 .catch：业务失败时静默无提示、不刷新列表；请求 reject 时产生未捕获的 Promise rejection。开关仍停留在 v-model 已改写的新值，只能靠手动刷新复原。（`src/views/process/approvalProcess/approvalList.vue#L182-L193`）
- **边界/异常**：编辑已有模板时观察弹窗标题 → 标题表达式 approvalVis.id 恒为 undefined（approvalVis 是布尔量），编辑态仍显示「新建OA模板」；实际是新增还是更新取决于 updateApproval 是否附带 id。（`src/views/process/approvalProcess/approvalList.vue#L49`, `src/views/process/approvalProcess/approvalList.vue#L235-L244`）
- **边界/异常**：编辑弹窗中「绑定流程」或「申请权限」未选择（空串） → updateApproval 用 Number(...) 转换后提交，空串会被转成 0（而非 null），前端不对 title/processTemplateId/applyRole 做非空校验。（`src/views/process/approvalProcess/approvalList.vue#L235-L244`）
- **边界/异常**：删除二次确认框点「取消」（$confirm reject） → delApproval 里 await this.$confirm(...) 的 reject 没有被 try/catch 捕获，async 方法以 rejected Promise 结束；该 rejection 由 Vue 2.6 对事件处理器返回 Promise 的兜底交给全局 errorHandler，而 watchError.js 已显式过滤 $confirm 取消产生的 'cancel'/'close'，因此既不上报也不弹提示，只是静默中止——不调用 /admin/process/form/delete，也不刷新列表（与 openOnline 取消后调用 getList 复原不同）。（`src/views/process/approvalProcess/approvalList.vue#L261-L267`, `src/watchError.js#L23-L28`）
- **边界/异常**：方法 open(val, row, index)（第 150–181 行，会员字段启用/停用，调用 updateMemberField / updateExtendMemberField） → 模板中没有任何事件绑定到 open（「是否启用」列绑定的是 openOnline），该方法无入口、不可达，属死代码；同文件 import 的 getApplyTodoList、toPassCardShow 亦从未被调用。（`src/views/process/approvalProcess/approvalList.vue#L150-L181`, `src/views/process/approvalProcess/approvalList.vue#L84-L93`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：弹窗「申请权限」使用硬编码 applyRoleList（0 用户 / 1 会员 / 2 管理员）并原样作为 applyRole 提交，其与后端 /admin/process/form/addOrUpdateProcessForm 权限校验语义的映射关系不在本页前端切片内。（`src/views/process/approvalProcess/approvalList.vue#L107-L111`, `src/views/process/approvalProcess/approvalList.vue#L235-L244`）
- **[dynamic_url_partial]**（`refId=process__approvalList__d001`）：死代码方法 open() 中 updateExtendMemberField 的第 2 个参数 urls 为运行时模板串（`?shId=...&memberType=...`）拼接在 `/member_field/updateExtendMemberField` 之后，故契约产生 DYNAMIC_URL_PARTIAL 诊断；该方法在模板中无绑定入口，运行时不可达。（`src/views/process/approvalProcess/approvalList.vue#L170-L171`）
- **[dynamic_url_partial]**（`refId=process__approvalList__d002`）：死代码方法 open() 中 updateMemberField 的第 2 个参数 urls 为运行时模板串（`?shId=...`）拼接在 `/member_field/updateMemberField` 之后，故契约产生 DYNAMIC_URL_PARTIAL 诊断；该方法在模板中无绑定入口，运行时不可达。（`src/views/process/approvalProcess/approvalList.vue#L170-L171`）
