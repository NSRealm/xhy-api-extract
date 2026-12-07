# `/process/certProcessList` — 流程管理 > 证书流程

- **`pageId`**：`process__certProcessList` · **菜单域**：`process` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/process/certProcess/certProcessList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3951-L3958`

## 一、页面概览

「证书流程」页（/process/certProcessList）位于左侧导航「流程管理 -> 证书流程」，用于把证书模板绑定到审批流程与提交申请表单，区分「证书申请」与「证书变更」两种变更类型。静态路由未隐藏、未配置 meta.adminPerm，左侧菜单由 permission.js 按后端 res.path 动态重算，登录后可直接 URL 直达。初始化仅调用 /admin/certAudit/list 拉取配置分页列表；「添加/编辑」弹窗依赖 /admin/cert/certList（证书模板）、/admin/process/template/list（绑定流程）、/admin/process/formList（提交申请表单）三个数据源，删除走 /admin/certAudit/delete，另有「去设置」跳 /process/list、/process/formList 与行内「表单」跳 /process/formField。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「流程管理 -> 证书流程」进入 /process/certProcessList（routeName=certProcessList，menuTrail=[流程管理, 证书流程]）；页面不读取 query/params，已登录管理员也可直接以 URL 打开。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/process/certProcessList`） · 静态隐藏：`False`
- 路由在 asyncRouterMap 中异步注册，未设置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内（staticHidden=false）
- permission.js 的 getAddRoute 在拿到后端角色菜单后重算 meta.hidden：因本路由没有 meta.adminPerm，第 42–44 行走 else 分支 child.meta.hidden = !checkPathExistence(role, route[i].path, path)，后端返回 /process/certProcessList 路径时左侧菜单显示、未返回时隐藏；该重算只影响左侧导航展示

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由未列入 permission.js 第 135 行的 whiteList 数组，beforeEach 第 158–168 行要求 getShId()、getAdminId()、getAuthorization() 三者齐备，缺一即被重定向至 /login
- 登录后动态路由全量 addRoutes 注册，beforeEach 仅按登录态与 to.matched[].meta.adminPerm 拦截，本路由无 meta.adminPerm 级别限制、无 proRouter 物理裁剪，也不按 res.path 拦截 URL 直达

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部「添加」「返回」按钮与「数量：{{total}}」无 v-if/:disabled 条件，进入页面即可见
- 行内「表单」按钮受 v-if="scope.row.formId" 控制：只有已绑定提交申请表单的配置才显示；「编辑」「删除」按钮始终渲染
- 弹窗「证书模板」下拉 :disabled="!!certProcessObj.id"：编辑已有配置时证书模板锁定不可更换，仅新增时可选；「证书申请类型」单选组仍可切换
- 「证书申请类型」为 el-radio-group：label 1=证书申请、label 2=证书变更；列表列按 scope.row.type === 1 ? '申请' : '变更' 展示
- 弹窗中「证书模板」「证书申请类型」「绑定流程」三个 el-form-item 带 class="required" 样式，「提交申请表单」没有该样式；但 el-form 未配置 rules，必填校验只发生在 saveCertProcess 方法内（只校验 certId 与 processTemplateId）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：7 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 7 处前端调用点全部命中后端契约（共 7 条路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 钩子先把 this.needSetDataKeyMixin 赋值为 ['page','limit']（本页未引入读取该字段的 tableMixins/pageStateMixin，赋值无可见副作用），随后 await this.getList()：以 shId=this.$getShId()、page=this.page、limit=this.limit 请求 /admin/certAudit/list；errno !== 0 时 $message.warning(res.errmsg) 后 return，成功则把 data.count 写入 total、data.list 写入 list，并把 loading 置 false。（覆盖 `callId`: process__certProcessList__c001__certAuditList）；结果：首屏渲染证书流程配置分页表格（列：序号、证书模板、证书变更类型、绑定流程、提交申请表单、创建时间、操作），序号由 getTableIndex 计算为 (this.page - 1) * this.limit + index + 1 保证跨页连续。 （证据：`src/views/process/certProcess/certProcessList.vue#L125-L128`, `src/views/process/certProcess/certProcessList.vue#L144-L155`, `src/views/process/certProcess/certProcessList.vue#L130-L133`）

## 四、用户核心交互流

### 添加证书流程配置（`flow_add_cert_process`）
- **触发入口**：`添加` / `@click="addCertProcess"`（`src/views/process/certProcess/certProcessList.vue#L8-L10`）
- **前置条件**：按钮无可见性条件，进入页面即可点击；addCertProcess 中 await initFormData() 只等待 getCertList 完成（getProcess / getProcessFormList 未 await），initFormData 返回后即置 certProcessVis = true
  1. 条件：无条件 → initFormData() 先 await getCertList() 请求 /admin/cert/certList（shId=this.$getShId()，且首行 if (this.certTempList?.length) return 命中缓存即短路）；随后按源码顺序同步发起 getProcess()（/admin/process/template/list，shId、page:1、limit:0）与 getProcessFormList()（/admin/process/formList，shId、page:1、size:1000）两个请求，二者均无 await 阻塞、异步并发完成；最后把 certProcessObj 重置为 {id:'', type:1, certId:'', processTemplateId:'', formId:''}。（`callId`: process__certProcessList__c002__certList, process__certProcessList__c004__templateList, process__certProcessList__c003__formListProcess） → 结果：证书模板下拉在弹窗打开前已就绪（getProcess / getProcessFormList 仍在并发进行，弹窗打开时这两个下拉可能尚未返回），表单重置为默认值（类型默认 1「证书申请」），随后 certProcessVis = true 打开「添加」弹窗。 （`src/views/process/certProcess/certProcessList.vue#L193-L211`, `src/views/process/certProcess/certProcessList.vue#L163-L179`, `src/views/process/certProcess/certProcessList.vue#L182-L191`）
  2. 条件：无条件（弹窗内点击「确 定」时） → saveCertProcess() 先组装 params={shId:this.$getShId(), ...this.certProcessObj}；若 !params.certId 则 $message.warning('请选择证书模板！') 后 return，若 !params.processTemplateId 则 $message.warning('请选择流程！') 后 return；再以 const api = params.id ? certAuditUpdate : certAuditCreate 选择接口（新增态走 certAuditCreate）并 await api(params)。（`callId`: process__certProcessList__c005__certAuditCreate, process__certProcessList__c006__certAuditUpdate） → 结果：无论成功失败都以 $message[res.errno === 0 ? 'success' : 'warning'](res.errmsg) 提示；errno !== 0 时停留弹窗，成功则 certProcessVis = false 关闭弹窗并 await this.getList() 刷新列表。 （`src/views/process/certProcess/certProcessList.vue#L222-L236`, `src/views/process/certProcess/certProcessList.vue#L78`）

### 编辑证书流程配置（`flow_edit_cert_process`）
- **触发入口**：`编辑` / `@click.stop="updateDialog(scope.row)"`（`src/views/process/certProcess/certProcessList.vue#L33`）
- **前置条件**：行数据 row.id 非空（updateDialog 首行 if(!row.id) return）
  1. 条件：无条件（row.id 非空时） → updateDialog(row) 先 await initFormData() 重新准备三个下拉数据源：getCertList 仅在 certTempList 为空时才真正请求 /admin/cert/certList（否则命中 if (this.certTempList?.length) return 短路），getProcess() 与 getProcessFormList() 按源码顺序同步发起、异步并发完成；随后遍历 certProcessObj 的键把 row 上的同名值逐一回填。（`callId`: process__certProcessList__c002__certList, process__certProcessList__c004__templateList, process__certProcessList__c003__formListProcess） → 结果：弹窗以该行数据回显（标题为「编辑」），证书模板下拉因 :disabled="!!certProcessObj.id" 被锁定。 （`src/views/process/certProcess/certProcessList.vue#L213-L220`, `src/views/process/certProcess/certProcessList.vue#L44-L52`）
  2. 条件：无条件（弹窗内点击「确 定」时） → saveCertProcess() 同样先校验 certId 与 processTemplateId，再因 params.id 非空而选择 certAuditUpdate 提交更新。 → 结果：提示 res.errmsg；成功关闭弹窗并 await this.getList() 重新拉取列表。 （`src/views/process/certProcess/certProcessList.vue#L222-L236`）

### 删除证书流程配置（`flow_delete_cert_process`）
- **触发入口**：`删除` / `@click.stop="delCertProcess(scope.row)"`（`src/views/process/certProcess/certProcessList.vue#L35`）
- **前置条件**：行数据 row.id 非空（delCertProcess 首行 if (!row.id) return）；二次确认文案：「确定要删除该配置吗？删除后关联数据会丢失且不可恢复，请谨慎操作！」
  1. 条件：仅在 $confirm 被确认后（await 通过） → 调用 /admin/certAudit/delete，参数 {id:row.id, shId:this.$getShId()}，按 res.errno === 0 用 success/warning 提示 res.errmsg。（`callId`: process__certProcessList__c007__certAuditDelete） → 结果：成功后先用全局 commonMixins 的 delUpdatePage({oldPage:this.page, data:this.list}) 修正页码（本页仅剩一条且非第一页时页码减一），再 await this.getList() 刷新列表。 （`src/views/process/certProcess/certProcessList.vue#L249-L258`, `src/common/mixins/commonMixins.js#L67-L73`）

### 去设置绑定流程（`flow_goto_process_list`）
- **触发入口**：`去设置（绑定流程右侧）` / `@click="clickProcessList"`（`src/views/process/certProcess/certProcessList.vue#L66`）
- **前置条件**：需先打开「添加/编辑」弹窗，「去设置」按钮位于弹窗内的「绑定流程」表单项中
  1. 条件：无条件 → clickProcessList() 执行 this.$router.push({path:'/process/list'})，跳转到流程管理列表页维护审批流程。 → 结果：离开证书流程页进入 /process/list（流程管理列表），返回后可重新打开弹窗选择新建的流程。 （`src/views/process/certProcess/certProcessList.vue#L134-L138`）

### 去设置提交申请表单（`flow_goto_form_list`）
- **触发入口**：`去设置（提交申请表单右侧）` / `@click="clickFormList"`（`src/views/process/certProcess/certProcessList.vue#L74`）
- **前置条件**：需先打开「添加/编辑」弹窗，「去设置」按钮位于弹窗内的「提交申请表单」表单项中
  1. 条件：无条件 → clickFormList() 执行 this.$router.push({path:'/process/formList'})，跳转到表单管理列表页维护申请表单。 → 结果：离开证书流程页进入 /process/formList（表单管理），返回后可重新打开弹窗选择新建的表单。 （`src/views/process/certProcess/certProcessList.vue#L139-L143`）

### 打开配置绑定的申请表单设计页（`flow_goto_form_field`）
- **触发入口**：`表单` / `@click.stop="gotoForm(scope.row)"`（`src/views/process/certProcess/certProcessList.vue#L34`）
- **前置条件**：仅当 scope.row.formId 非空时该按钮才渲染（v-if="scope.row.formId"），gotoForm 内另以 if (!row.formId) return 兜底
  1. 条件：无条件（row.formId 非空时） → gotoForm(row) 执行 this.$router.push({path:'/process/formField', query:{title: row.formName, formId: row.formId}})。 → 结果：跳转到 /process/formField 表单设置页，并以 title/formId 定位到该配置绑定的申请表单。 （`src/views/process/certProcess/certProcessList.vue#L238-L247`）

### 切换页码与每页条数（`flow_pagination`）
- **触发入口**：`分页器（total, sizes, prev, pager, next）` / `@current-change="getList" / @size-change="handleSizeChange"`（`src/views/process/certProcess/certProcessList.vue#L39-L41`）
- **前置条件**：分页器 :current-page.sync="page"、:page-size.sync="limit" 已把页码/条数写回 data；每页条数候选来自全局 commonMixins 的 pageSizeArrayMixin（[10, 20, 50, 100]）
  1. 条件：无条件 → 翻页时 @current-change 直接绑定 getList（el-pagination 传入的新页码参数被 getList 忽略，实际页码来自 .sync 写回的 this.page）；改条数时 handleSizeChange() 先把 this.page 置 1 再调用 getList()，两者最终都重新请求 /admin/certAudit/list。（`callId`: process__certProcessList__c001__certAuditList） → 结果：列表按新分页参数刷新，序号列按新页码偏移重新编号。 （`src/views/process/certProcess/certProcessList.vue#L157-L160`, `src/views/process/certProcess/certProcessList.vue#L144-L155`, `src/common/mixins/commonMixins.js#L7-L11`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/process/certProcess/certProcessList.vue#L11`）
  1. 条件：无条件 → returnBack 由页面局部 mixin（src/common/mixin.js）提供：先执行 this.$closeTagView() 关闭当前多页签，再执行 this.$router.go(-1) 返回上一页。 → 结果：关闭本页标签并回退到上一个浏览历史页面。 （`src/views/process/certProcess/certProcessList.vue#L11`, `src/views/process/certProcess/certProcessList.vue#L95`, `src/common/mixin.js#L422-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `process__certProcessList__c001__certAuditList` | 初始化/加载 | `GET /admin/certAudit/list` | `5728804a7ccfaad8b1f6be0e5f04ce26eebe843068d8f2517291ac8e9e721148` | - | `src/views/process/certProcess/certProcessList.vue#L145-L149` |
| `process__certProcessList__c002__certList` | getCertList | `GET /admin/cert/certList` | `f8f4da8f6e2fde8c3b733f17e74c857015b5ead2af55d0b737dc456b5b2b4cb5` | if (this.certTempList?.length) return; | `src/views/process/certProcess/certProcessList.vue#L165` |
| `process__certProcessList__c003__formListProcess` | getProcessFormList | `POST /admin/process/formList` | `d1d8b850c268579b9210e546b92fcc44de94797aabe260b603845d239487b043` | - | `src/views/process/certProcess/certProcessList.vue#L171-L175` |
| `process__certProcessList__c004__templateList` | getProcess | `GET /admin/process/template/list` | `27510a7da1ce8e8340992e0470f4ed642802187822d9a9aa5238369c7cfc3563` | - | `src/views/process/certProcess/certProcessList.vue#L183-L187` |
| `process__certProcessList__c005__certAuditCreate` | 确 定 | `POST /admin/certAudit/create` | `f00fc819a98f0762ffeaea153655a0cdc131bd6ca6a72b95304d8596d1138d53` | else of if (params.id) ; if (!params.certId) return this.$message.warning('请选择证书模板！'); ; if (!params.processTemplateId) return this.$message.warning('请选择流程！'); | `src/views/process/certProcess/certProcessList.vue#L231` |
| `process__certProcessList__c006__certAuditUpdate` | 确 定 | `POST /admin/certAudit/update` | `6547d52db154b71adaa7677f704f4bc6216f6e89a2aa57b0bb6d9485d85ed578` | if (params.id) ; if (!params.certId) return this.$message.warning('请选择证书模板！'); ; if (!params.processTemplateId) return this.$message.warning('请选择流程！'); | `src/views/process/certProcess/certProcessList.vue#L231` |
| `process__certProcessList__c007__certAuditDelete` | 删除 | `POST /admin/certAudit/delete` | `2364d05b779d1077f1d1139140905cbbbb9c5b1e2a765f2e28209afab62eeb35` | if (!row.id) return; | `src/views/process/certProcess/certProcessList.vue#L252` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `process__certProcessList__c001__certAuditList` | `data.count` | `count` | 是 | - | `src/views/process/certProcess/certProcessList.vue#L152` |
| `process__certProcessList__c001__certAuditList` | `data.list` | `list` | 是 | - | `src/views/process/certProcess/certProcessList.vue#L153` |
| `process__certProcessList__c003__formListProcess` | `data.list` | `list` | 是 | - | `src/views/process/certProcess/certProcessList.vue#L178` |
| `process__certProcessList__c004__templateList` | `data.list` | `list` | 是 | - | `src/views/process/certProcess/certProcessList.vue#L190` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `process__list`（参数：无，`src/views/process/certProcess/certProcessList.vue#L135-L137`）
  - `push` → `process__formList`（参数：无，`src/views/process/certProcess/certProcessList.vue#L140-L142`）
  - `push` → `process__formField`（参数：title, formId，`src/views/process/certProcess/certProcessList.vue#L240-L246`）

## 七、副作用与异常边界

- **[route_navigation]** `process__list`：弹窗「绑定流程」右侧「去设置」→ clickProcessList 以 $router.push({path:'/process/list'}) 跳转到流程管理列表页。（`src/views/process/certProcess/certProcessList.vue#L66`, `src/views/process/certProcess/certProcessList.vue#L134-L138`）
- **[route_navigation]** `process__formList`：弹窗「提交申请表单」右侧「去设置」→ clickFormList 以 $router.push({path:'/process/formList'}) 跳转到表单管理列表页。（`src/views/process/certProcess/certProcessList.vue#L74`, `src/views/process/certProcess/certProcessList.vue#L139-L143`）
- **[route_navigation]** `process__formField`：行内「表单」→ gotoForm 以 query {title: row.formName, formId: row.formId} push 到 /process/formField 表单设置页。（`src/views/process/certProcess/certProcessList.vue#L238-L247`）
- **[api_mutation]** `src/api/process.js#certAuditCreate / #certAuditUpdate`：saveCertProcess 按 params.id 是否存在选择 certAuditCreate（新增）或 certAuditUpdate（更新）写入配置，成功后关闭弹窗并刷新列表。（`src/views/process/certProcess/certProcessList.vue#L222-L236`）
- **[other]** `Vue.mixin(commonMixins).delUpdatePage`：删除成功后用全局 commonMixins 的 delUpdatePage 修正当前页码（data.length <= sum && oldPage > 1 时页码减一），再按新页码拉取列表。（`src/views/process/certProcess/certProcessList.vue#L254-L257`, `src/common/mixins/commonMixins.js#L67-L73`）

- **边界/异常**：/admin/certAudit/list 返回 res.errno !== 0 → getList 直接 $message.warning(res.errmsg) 后 return，total/list 保持原值；loading 在 data 中初始为 false 且全页从未被置 true（仅成功分支再赋一次 false），因此失败分支并不会把 v-loading 遮罩留在页面上。（`src/views/process/certProcess/certProcessList.vue#L150-L154`）
- **边界/异常**：再次打开「添加/编辑」弹窗且 certTempList 已有数据 → getCertList 首行 if (this.certTempList?.length) return 短路，不再请求 /admin/cert/certList；弹窗内看不到期间新增的证书模板，需刷新页面。（`src/views/process/certProcess/certProcessList.vue#L163-L168`）
- **边界/异常**：saveCertProcess 前置校验未通过（未选证书模板或未选绑定流程） → 分别 $message.warning('请选择证书模板！') / $message.warning('请选择流程！') 后 return，不发起新增/更新请求；「提交申请表单」无必填校验，formId 可为空，此时列表行不显示「表单」按钮。（`src/views/process/certProcess/certProcessList.vue#L227-L231`, `src/views/process/certProcess/certProcessList.vue#L34`）
- **边界/异常**：编辑已有配置时尝试更换证书模板 → 证书模板下拉被 :disabled="!!certProcessObj.id" 禁用，无法更换；但「证书申请类型」单选组未禁用，仍可修改 type。（`src/views/process/certProcess/certProcessList.vue#L47-L52`, `src/views/process/certProcess/certProcessList.vue#L54-L59`）
- **边界/异常**：在删除二次确认框中点「取消」 → await this.$confirm(...) 未包裹 try/catch，取消会抛出未处理的 Promise rejection 并中断方法，/admin/certAudit/delete 不会被调用、列表不刷新。（`src/views/process/certProcess/certProcessList.vue#L249-L252`）
- **边界/异常**：任一接口在 HTTP 层 reject（网络/HTTP 异常，而非业务 res.errno !== 0） → getList、getCertList、getProcess、getProcessFormList、delCertProcess 等 await 调用均未包 try/catch，只会由全局 Axios 响应拦截器弹出连接错误提示后 reject 向上抛；created 中 await this.getList() 的 rejection 无人接管（未捕获 rejection），列表保持空白且不会继续执行后续赋值。（`src/views/process/certProcess/certProcessList.vue#L125-L128`, `src/views/process/certProcess/certProcessList.vue#L144-L155`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：created 中赋值 this.needSetDataKeyMixin = ['page','limit'] → 本页只混入局部 mixin（src/common/mixin.js）与全局 commonMixins，没有引入消费 needSetDataKeyMixin 的 tableMixins/pageStateMixin，因此该赋值不产生页面状态缓存效果。（`src/views/process/certProcess/certProcessList.vue#L125-L128`, `src/views/process/certProcess/certProcessList.vue#L95`, `src/common/pageStateMixin.js#L6-L7`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：证书模板下拉假定 /admin/cert/certList 返回数组（this.certTempList = res.data || []），并以 item.id / item.certName 取值；流程与表单下拉分别以 item.id/item.name、item.id/item.title 取值，字段结构依赖后端实际返回。（`src/views/process/certProcess/certProcessList.vue#L49-L50`, `src/views/process/certProcess/certProcessList.vue#L62-L64`, `src/views/process/certProcess/certProcessList.vue#L70-L72`, `src/views/process/certProcess/certProcessList.vue#L163-L179`）
