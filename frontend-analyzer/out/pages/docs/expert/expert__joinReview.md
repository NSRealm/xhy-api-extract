# `/expert/joinReview` — 专家管理 > 入库审核

- **`pageId`**：`expert__joinReview` · **菜单域**：`expert` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/expert/joinReview.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3270-L3277`

## 一、页面概览

「入库审核」页（/expert/joinReview）位于「专家管理 -> 入库审核」，用于审核专家入库（入会）申请单：顶部显示「人数」统计并提供关键词搜索与「审核状态」筛选，列表按行渲染流程节点（待审核 / 审核通过 / 审核拒绝 / 已忽略），行内可「去审核」或「查看详情」，还可查看「专家证」「审核记录」并下载「申请表」。首屏 created 不做 await 串行，按源码顺序同步连发 /admin/cert/getDefaultCert（取默认专家证 ID）与 /admin/expertApply/list（申请单列表），两请求异步并发完成。跨页流转全部由列表操作发起：expert__auditExpect（携带 answerId / id / applyStatus / onlyLook）、expert__modifyAudit、expert__expertApplyType；「导出」与「申请表」分别请求 /admin/expertApply/export 与 /admin/expertApply/exportApplyDoc，把返回地址交给 window.location.href 下载；另挂载 add-or-edit-cert 与 process-log-vis 两个共享组件。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「专家管理 -> 入库审核」进入 /expert/joinReview；本页自身不读取任何 query/params，也不接收来自其他页面的回传参数，页内操作会跳转到 expert__auditExpect、expert__modifyAudit、expert__expertApplyType。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/expert/joinReview`） · 静态隐藏：`False`
- 静态路由表未声明隐藏（staticHidden: false），没有配置 meta.adminPerm，也不在 permission.js 硬编码隐藏覆盖名单内
- 左侧菜单显隐由 permission.js 第 42–44 行按后端返回的 res.path 重算 child.meta.hidden：child.meta.hidden = !checkPathExistence(role, '/expert', '/expert/joinReview')（第二参为 route[i].path，第三参为 menuPath(route[i], child) 拼出的完整菜单路径），后端下发 /expert/joinReview 时左侧显示、未下发时隐藏（该重算只作用于左侧导航）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList（/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）名单内，未登录时 beforeEach 会重定向到 /login（并按 localStorage.hiddenXhy 附带 type:1 的 query）
- 登录后动态路由全量 addRoutes 注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截；本路由既无 adminPerm，也无 proRouter 物理裁剪，因此后端菜单路径只决定第一层导航显隐，不构成 URL 直达的拦截条件

### 2.3 页内控件门控（`uiElementGuards`）
- 流程节点列按状态分支渲染：v-if="scope.row.applyStatus === 0 && scope.row.processUserBo" 显示橙色节点名；v-if="scope.row.applyStatus === 1" 显示绿色「审核通过」；v-if="scope.row.applyStatus === 2" 显示红色「审核拒绝」并在 scope.row.rejectRemark 非空时用 el-tooltip 展示拒绝原因；v-if="scope.row.applyStatus === 3" 显示灰色「已忽略」
- 操作列首按钮文案：{{scope.row.applyStatus===0 && scope.row.processUserBo && hasCurUser(scope.row.processUserBo.userIds) ? '去审核' : '查看详情' }}
- 「专家证」按钮 v-if="scope.row.applyStatus === 1 && expertCertId && scope.row.mcId"，其中 expertCertId 来自 /admin/cert/getDefaultCert 的 data.defaultExpertCert，未配置默认专家证时整列都不显示该按钮
- 「审核记录」按钮 v-if="scope.row.processUserBo && scope.row.processUserBo.processId"
- 关键词输入框带 clearable，@input="filterKeyword" 会实时删除空格；「导出」按钮的 :loading="exportLoading" 在请求期间禁用重复点击
- 「专家分类」空值显示 '-'，「专家类型」空值显示「默认专家」，「流程执行人」仅在 row.processUserBo && row.processUserBo.name 时渲染

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联 4 条 xhy-api 后端接口契约（/admin/cert/getDefaultCert、/admin/expertApply/list、/admin/expertApply/export、/admin/expertApply/exportApplyDoc），均需经 Spring Security AuthenticationFilter + TokenAuthenticationManager 校验 Bearer Token；全局 Axios 封装自动注入 shId / branchId，并附加 MD5 sign 与 signTimeStamp 请求头。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件（mixin 的 created 钩子先于组件自身 created 执行） → pageStateMixin 的 created（先于页面自身 created 执行）以 this.$route.fullPath 为 key 从 Vuex pageCommonState 还原缓存字段；页面随后在自身 created 首行把 needSetDataKeyMixin 声明为 ['pager', 'limit']，供 beforeDestroy 写回 Vuex，从而支持下次进入时恢复页码与每页条数。；结果：pager / limit 被还原；首次进入时 Vuex 中无该 key，保持 data 默认值 pager=1、limit=10。 （证据：`src/views/expert/joinReview.vue#L134`, `src/common/pageStateMixin.js#L10-L20`）
2. **[created]** 条件：无条件（未加 await，发出后立即继续执行下一步） → 调用 getExpertCertId()：getTemplateCertSet({shId: this.$getShId()}) 请求协会默认专家证；res.errno !== 0 时 warning 提示并 return，否则 expertCertId = res?.data?.defaultExpertCert || ''。（覆盖 `callId`: expert__joinReview__c001__getTemplateCertSet）；结果：expertCertId 被赋值，决定列表「专家证」按钮是否渲染；该请求与下一步的列表请求并发返回。 （证据：`src/views/expert/joinReview.vue#L135`, `src/views/expert/joinReview.vue#L145-L151`）
3. **[created]** 条件：无条件（在 getExpertCertId 之后同步发起，无 await 阻塞，两个请求异步并发完成） → 调用 requestList()：先把 tableLoading 置 true，再 expertApplyList({shId, page: this.pager, limit: this.limit, applyStatus: this.expertApplyStatus, keyword: this.keyword})（applyStatus / keyword 始终传，空字符串 '' 表示「全部」）；返回后先给每行补 index = (this.pager - 1) * this.limit + index + 1，再写 tableData、tableLoading = false 与 count = res.data.count。（覆盖 `callId`: expert__joinReview__c002__expertApplyList）；结果：渲染入库审核列表与顶部「人数：{{ count || 0 }}」统计；本方法未判 res.errno，也未对 res.data 做空值保护。 （证据：`src/views/expert/joinReview.vue#L136`, `src/views/expert/joinReview.vue#L168-L184`）

## 四、用户核心交互流

### 按姓名或手机号搜索申请单（`flow_keyword_search`）
- **触发入口**：`关键词输入框（placeholder「请输入姓名或者手机号搜索」）+ 放大镜按钮` / `@keyup.enter.native="searchByKeyword"、@clear="searchByKeyword"、@click="searchByKeyword"（append 按钮）、@input="filterKeyword"`（`src/views/expert/joinReview.vue#L6-L15`）
- **前置条件**：输入过程中 @input="filterKeyword" 只用 value.replace(/\s/g, '') 删除空格，本身不发请求；真正触发查询的是回车、清空（clear）或点击放大镜按钮
  1. 条件：仅在回车 / 清空 / 点击搜索按钮时 → searchByKeyword() 先把 this.pager 置 1，再调用 requestList() 以当前 keyword + expertApplyStatus 重新请求。（`callId`: expert__joinReview__c002__expertApplyList） → 结果：列表回到第 1 页并按关键词过滤；顶部「人数」随接口返回的 count 更新。 （`src/views/expert/joinReview.vue#L223-L226`, `src/views/expert/joinReview.vue#L168-L184`）

### 按审核状态筛选申请单（`flow_status_filter`）
- **触发入口**：`「审核状态」下拉（全部 / 待审核 / 审核通过 / 审核拒绝 / 已忽略）` / `@change="seachByExpertApplyStatus"`（`src/views/expert/joinReview.vue#L16-L23`）
- **前置条件**：枚举取值：'' = 全部、0 = 待审核、1 = 审核通过、2 = 审核拒绝、3 = 已忽略；下拉带 clearable
  1. 条件：无条件 → seachByExpertApplyStatus() 先把 this.pager 置 1，再 requestList()，把 expertApplyStatus 作为 applyStatus 参数传给列表接口。（`callId`: expert__joinReview__c002__expertApplyList） → 结果：列表只展示所选状态的申请单（选「全部」时传空字符串），并回到第 1 页。 （`src/views/expert/joinReview.vue#L208-L211`, `src/views/expert/joinReview.vue#L170-L176`）

### 翻页与切换每页条数（`flow_pagination`）
- **触发入口**：`分页器（layout = total, sizes, prev, pager, next）` / `@current-change="handleCurrentChange"、@size-change="handleSizeChange"`（`src/views/expert/joinReview.vue#L87-L93`）
- **前置条件**：分页参数绑定 :current-page.sync="pager"、:page-size.sync="limit"，:total="count" 来自列表接口的 data.count
  1. 条件：仅在点击页码（current-change）时 → handleCurrentChange(val) 把 this.pager 置为 val 后调用 requestList()。（`callId`: expert__joinReview__c002__expertApplyList） → 结果：列表切到目标页，行号按 (pager - 1) * limit + index + 1 重算。 （`src/views/expert/joinReview.vue#L185-L188`, `src/views/expert/joinReview.vue#L178-L181`）
  2. 条件：仅在切换每页条数（size-change）时 → handleSizeChange(size) 把新页大小写入 this.size（data 中并未声明 size，声明的是 limit，因此 this.size 只是新增的非响应式属性、后续未被使用），再把 this.pager 置 1 并调用 requestList()；此时 this.limit 已由 :page-size.sync 在本事件之前同步为新值。（`callId`: expert__joinReview__c002__expertApplyList） → 结果：列表回到第 1 页并按所选的新每页条数请求（Element UI 先 $emit('update:pageSize') 让 :page-size.sync 更新 limit，再 $emit('size-change')，因此 requestList 读到的 this.limit 已是新值）。 （`src/views/expert/joinReview.vue#L190-L194`, `src/views/expert/joinReview.vue#L173`）

### 导出当前筛选条件下的申请单（`flow_export_apply_list`）
- **触发入口**：`导出` / `@click="exportApplyList"`（`src/views/expert/joinReview.vue#L26`）
- **前置条件**：导出参数只带 shId + keyword + applyStatus，与列表筛选条件一致；按钮 :loading="exportLoading" 期间不可重复点击
  1. 条件：无条件 → 先把 exportLoading 置 true，再 expertApplyExport({shId: this.$getShId(), keyword: this.keyword, applyStatus: this.expertApplyStatus})。（`callId`: expert__joinReview__c003__expertApplyExport） → 结果：errno !== 0 时 this.$message.warning(res.errmsg) 后 return；errno === 0 且 res.data 非空时执行 window.location.href = res.data 触发浏览器下载导出文件；res.data 为空提示「导出失败」；无论成功失败 finally 都会复位 exportLoading。 （`src/views/expert/joinReview.vue#L228-L249`）

### 进入专家信息修改审核（`flow_expert_info_audit`）
- **触发入口**：`专家信息修改审核` / `@click="expertInfoEditReview"`（`src/views/expert/joinReview.vue#L27`）
  1. 条件：无条件 → expertInfoEditReview() 执行 this.$router.push({path: '/expert/modifyAudit'})，不带任何 query。 → 结果：跳转到「修改信息审核」页 expert__modifyAudit。 （`src/views/expert/joinReview.vue#L158-L162`）

### 进入专家申请配置（`flow_expert_apply_config`）
- **触发入口**：`专家申请配置` / `@click="setJoinEx"`（`src/views/expert/joinReview.vue#L28`）
  1. 条件：无条件 → setJoinEx() 执行 this.$router.push({path: '/expert/expertApplyType'})（源码注释说明：专家申请配置的入口是「专家类型清单」，先有类型才有该类型的申请字段与申请表模板）。 → 结果：跳转到「专家类型」配置页 expert__expertApplyType。 （`src/views/expert/joinReview.vue#L152-L157`）

### 去审核 / 查看详情（进入审核详情页）（`flow_go_audit`）
- **触发入口**：`操作列首按钮（文案为「去审核」或「查看详情」）与「流程节点」列的可点击节点名` / `@click="detail(scope.row, scope.row.processUserBo && hasCurUser(scope.row.processUserBo.userIds))"；流程节点单元格 @click="scope.row.processUserBo && hasCurUser(scope.row.processUserBo.userIds) ? detail(scope.row, true) : null"`（`src/views/expert/joinReview.vue#L51-L53`, `src/views/expert/joinReview.vue#L73-L77`）
- **前置条件**：hasCurUser(userIds) 的实现是 userIds.includes(this.$getAdminId())，只有当前管理员在该节点执行人列表中时才具备审核资格；流程节点单元格仅在 v-if="scope.row.applyStatus === 0 && scope.row.processUserBo" 时渲染，无审核资格时点击表达式返回 null，不跳转；操作列首按钮始终可点，但只有具备审核资格且状态为待审核时才显示「去审核」
  1. 条件：无条件 → detail(row, canAudit) 用 canAudit 计算 onlyLook = !canAudit ? 1 : 0，并把 answerId、id、applyStatus、onlyLook 四个参数放进 query。 → 结果：构造出跳转参数：无审核资格时 onlyLook = 1（详情页只读），有资格时 onlyLook = 0（可审核）。 （`src/views/expert/joinReview.vue#L196-L206`）
  2. 条件：无条件 → 执行 this.$router.push({path: '/expert/auditExpect', query: {answerId, id, applyStatus, onlyLook}})。 → 结果：跳转到「入库审核详情」页 expert__auditExpect，目标页按 query.onlyLook 决定只读或可审核。 （`src/views/expert/joinReview.vue#L196-L206`）

### 查看申请人的专家证（`flow_expert_cert`）
- **触发入口**：`专家证` / `@click="clickExpertCert(scope.row)"`（`src/views/expert/joinReview.vue#L78`）
- **前置条件**：按钮渲染条件：v-if="scope.row.applyStatus === 1 && expertCertId && scope.row.mcId"（已审核通过、协会已配置默认专家证、且该申请关联了会员 mcId）；clickExpertCert 内 if (!row.mcId) return 再次兜底
  1. 条件：仅在 row.mcId 非空时 → await this.$refs.certRef.editCertOpen({mcId: row.mcId}) 调用共享组件 add-or-edit-cert 的对外方法，打开专家证编辑/查看弹窗。 → 结果：专家证弹窗打开，展示/编辑该会员的证书内容；组件内部另有 17 个证书/会员相关 API 调用点（15 个不同接口）由组件自行发起，不在本页 apiCalls 内。 （`src/views/expert/joinReview.vue#L251-L256`, `src/views/expert/joinReview.vue#L95`, `src/components/certComponents/addOrEditCert.vue#L496`）
  2. 条件：仅在 add-or-edit-cert 抛出 afterSubmit 时 → 父组件监听 @afterSubmit="requestList"，证书提交成功后重新请求申请单列表。（`callId`: expert__joinReview__c002__expertApplyList） → 结果：列表刷新，反映证书提交后的最新数据。 （`src/views/expert/joinReview.vue#L95`, `src/components/certComponents/addOrEditCert.vue#L1103`）

### 查看审核记录（`flow_process_log`）
- **触发入口**：`审核记录` / `@click="showProcessLog(scope.row.processUserBo.processId)"`（`src/views/expert/joinReview.vue#L79-L81`）
- **前置条件**：按钮渲染条件：v-if="scope.row.processUserBo && scope.row.processUserBo.processId"；showProcessLog 内 if (!processId) return 兜底
  1. 条件：仅在 processId 非空时 → this.$refs['processLogVis'].showProcessLog(processId) 调用共享组件 process-log-vis 打开「审核记录」弹窗，组件内部按 processId 拉取流程日志（并可用 exportProcessLog2Doc 导出审核记录文档）。 → 结果：审核记录弹窗弹出并展示该申请的流程节点记录；processId 为空时直接 return，不打开弹窗。 （`src/views/expert/joinReview.vue#L163-L167`, `src/views/expert/joinReview.vue#L96`, `src/components/declaration/processLogVis.vue#L45-L50`）

### 下载专家申请表（`flow_apply_report`）
- **触发入口**：`申请表` / `@click="handleApplyReport(scope.row)" → downloadFile(row)`（`src/views/expert/joinReview.vue#L83`）
- **前置条件**：点击后先弹二次确认「确定要下载专家申请表吗？」，点取消则不发请求；按钮无 v-if，所有状态行都可点
  1. 条件：仅在确认框点击确定后 → exportApplyDoc({shId: this.$getShId(), applyId: row.id}) 请求生成/获取申请表文件地址。（`callId`: expert__joinReview__c004__exportApplyDoc） → 结果：errno === 0 且 res.data 非空时执行 window.location.href = res.data 下载申请表；res.data 为空提示「下载失败！」；errno !== 0 提示 res.errmsg；请求异常时 console.error 并提示「下载申请表失败，请稍后重试」。 （`src/views/expert/joinReview.vue#L270-L294`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `expert__joinReview__c001__getTemplateCertSet` | getExpertCertId | `GET /admin/cert/getDefaultCert` | `9452ecf5263f9a959cbddc083e27ab001360d1d7f4864317461b54a808942a3a` | - | `src/views/expert/joinReview.vue#L146` |
| `expert__joinReview__c002__expertApplyList` | requestList | `GET /admin/expertApply/list` | `589c098ff8176ad921cfd92ee895eeca7738dc1c19e1e9d578d3102171e80a1a` | - | `src/views/expert/joinReview.vue#L170-L176` |
| `expert__joinReview__c003__expertApplyExport` | 导出 | `GET /admin/expertApply/export` | `1d0e5f0e87bcdcd2ddc53d9219618b07a422b19ceaa7401825301098b12eff07` | - | `src/views/expert/joinReview.vue#L230-L234` |
| `expert__joinReview__c004__exportApplyDoc` | downloadFile | `GET /admin/expertApply/exportApplyDoc` | `4f3ad708301f7fe834d19250b5c72a63907889321f883d9b80cf8231fae743c4` | - | `src/views/expert/joinReview.vue#L274-L277` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `expert__joinReview__c001__getTemplateCertSet` | `data.defaultExpertCert` | `defaultExpertCert` | 是 | - | `src/views/expert/joinReview.vue#L149` |
| `expert__joinReview__c002__expertApplyList` | `data.list.map` | `list.map` | 是 | - | `src/views/expert/joinReview.vue#L178` |
| `expert__joinReview__c002__expertApplyList` | `data.list` | `list` | 是 | - | `src/views/expert/joinReview.vue#L181` |
| `expert__joinReview__c002__expertApplyList` | `data.count` | `count` | 是 | - | `src/views/expert/joinReview.vue#L183` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__certComponents__addOrEditCert`（`src/components/certComponents/addOrEditCert.vue`，确定性：`conditional`）
  - `comp__components__declaration__processLogVis`（`src/components/declaration/processLogVis.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `expert__expertApplyType`（参数：无，`src/views/expert/joinReview.vue#L154-L156`）
  - `push` → `expert__modifyAudit`（参数：无，`src/views/expert/joinReview.vue#L159-L161`）
  - `push` → `expert__auditExpect`（参数：answerId, id, applyStatus, onlyLook，`src/views/expert/joinReview.vue#L197-L205`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__certComponents__addOrEditCert`：页面底部常驻挂载 add-or-edit-cert（ref="certRef"、@afterSubmit="requestList"），通过 ref.editCertOpen({mcId}) 打开专家证弹窗；其内部 17 个证书/会员相关 API 调用点（15 个不同接口）不在本页 apiCalls 内，提交成功后回调父组件刷新列表。（`src/views/expert/joinReview.vue#L95`, `src/views/expert/joinReview.vue#L251-L256`）
- **[shared_component_open]** `comp__components__declaration__processLogVis`：页面底部常驻挂载 process-log-vis（ref="processLogVis"），点「审核记录」时通过 ref.showProcessLog(processId) 打开审核记录弹窗，组件内部用 exportProcessLog2Doc 支持导出审核记录文档。（`src/views/expert/joinReview.vue#L96`, `src/views/expert/joinReview.vue#L163-L167`, `src/components/declaration/processLogVis.vue#L45-L63`）
- **[file_export]** `/admin/expertApply/export`：「导出」请求返回文件地址后执行 window.location.href = res.data，由浏览器下载当前筛选条件下的申请单导出文件。（`src/views/expert/joinReview.vue#L228-L249`）
- **[file_export]** `/admin/expertApply/exportApplyDoc`：「申请表」确认后请求 exportApplyDoc，返回地址同样交给 window.location.href 下载该条申请的申请表文档。（`src/views/expert/joinReview.vue#L270-L294`）
- **[vuex_write]** `Vuex:pageCommonState[/expert/joinReview]`：pageStateMixin 在 beforeDestroy 中把 needSetDataKeyMixin 声明的 pager / limit 写入 pageCommonState（commit PAGE_COMMON_STATE），下次进入本页时恢复分页位置。（`src/views/expert/joinReview.vue#L134`, `src/common/pageStateMixin.js#L22-L39`）
- **[route_navigation]** `expert__auditExpect（/expert/auditExpect）、expert__modifyAudit（/expert/modifyAudit）、expert__expertApplyType（/expert/expertApplyType）`：页内三个跨页入口：detail() 带 query(answerId, id, applyStatus, onlyLook) 跳 expert__auditExpect；expertInfoEditReview() 跳 expert__modifyAudit；setJoinEx() 跳 expert__expertApplyType，三者均为不带参数的 $router.push（auditExpect 除外，其带 4 个 query）。（`src/views/expert/joinReview.vue#L152-L162`, `src/views/expert/joinReview.vue#L196-L206`）

- **边界/异常**：列表接口返回异常（errno !== 0 或 res.data 为空） → requestList 既没有判 res.errno，也没有对 res.data 做空值保护：res.data.list.map(...) 会抛 TypeError，tableLoading 停在 true，表格一直显示 loading 遮罩且不展示任何错误提示；若请求在 HTTP 层直接失败（axios reject），requestList 的 await 抛出而 created 未捕获，同样产生未捕获的 Promise rejection 且 tableLoading 停在 true（全局 axios 响应拦截器对非 401/556 的 HTTP 错误会先提示「后台不能连接，请检查网络或联系协会易系统管理员」，401/556 则走登录过期清理）。（`src/views/expert/joinReview.vue#L168-L184`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：通过分页器切换每页条数 → handleSizeChange(size) 把新值写入 this.size，而 data 中声明与接口使用的是 this.limit；但模板 :page-size.sync="limit" 会收到 Element UI 在 size-change 之前派发的 update:pageSize 事件并同步更新 limit（Vue 的 .sync 同时监听 update:pageSize 与 update:page-size），所以切换每页条数实际生效：页码复位到第 1 页、请求按新 limit 发起；this.size 这行赋值只是未被使用的非响应式残留。（`src/views/expert/joinReview.vue#L119`, `src/views/expert/joinReview.vue#L173`, `src/views/expert/joinReview.vue#L190-L194`, `src/views/expert/joinReview.vue#L87-L93`）
- **边界/异常**：申请人配置了流程节点，但当前管理员不在该节点执行人中 → hasCurUser 返回 false，流程节点单元格的点击表达式返回 null 不跳转，操作列按钮文案显示「查看详情」，进入详情页时 onlyLook = 1（只读）。（`src/views/expert/joinReview.vue#L142-L144`, `src/views/expert/joinReview.vue#L51-L53`, `src/views/expert/joinReview.vue#L75-L77`）
- **边界/异常**：协会没有配置默认专家证（/admin/cert/getDefaultCert 未返回 data.defaultExpertCert） → expertCertId 为空字符串，即使申请已审核通过，「专家证」按钮也因 v-if 条件不成立而整体不渲染。（`src/views/expert/joinReview.vue#L145-L151`, `src/views/expert/joinReview.vue#L78`）
- **边界/异常**：申请单没有流程信息（processUserBo 为空或没有 processId） → 流程节点列不渲染可点节点，「审核记录」按钮也不渲染；即便绕过按钮调用 showProcessLog，方法内 if (!processId) return 也会直接退出。（`src/views/expert/joinReview.vue#L51-L53`, `src/views/expert/joinReview.vue#L79-L81`, `src/views/expert/joinReview.vue#L163-L167`）
- **边界/异常**：「导出」接口返回的 data 为空或请求异常 → data 为空时提示「导出失败」；axios 异常由 .catch 捕获并 this.$message.error('导出失败，请稍后重试')；无论成功失败 finally 都会把 exportLoading 复位为 false。（`src/views/expert/joinReview.vue#L234-L248`）
- **边界/异常**：「申请表」下载确认框点击取消，或下载请求异常 → 取消走 .catch(() => {}) 静默不发请求；请求异常时 console.error('下载申请表失败:', error) 并提示「下载申请表失败，请稍后重试」。（`src/views/expert/joinReview.vue#L287-L293`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：共享组件 add-or-edit-cert（editCertOpen → 组件内部 17 个证书/会员相关 API 调用点、15 个不同接口，提交成功后 $emit('afterSubmit')）与 process-log-vis（showProcessLog → 内部 process-log 子组件与 exportProcessLog2Doc 导出）的交互细节未展开在本页入口切片内，本页只通过 ref 调用其对外方法并监听回调。（`src/views/expert/joinReview.vue#L95-L96`, `src/components/certComponents/addOrEditCert.vue#L496`, `src/components/declaration/processLogVis.vue#L45-L63`）
- **[runtime_dependent]**（`refId=None`）：「去审核 / 查看详情」与流程节点点击资格依赖运行时数据：hasCurUser 用 this.$getAdminId() 与 scope.row.processUserBo.userIds 比对，能否审核、跳转后 onlyLook 取 0 还是 1 取决于后端返回的流程执行人列表，静态切片无法枚举具体分支。（`src/views/expert/joinReview.vue#L142-L144`, `src/views/expert/joinReview.vue#L196-L206`）
