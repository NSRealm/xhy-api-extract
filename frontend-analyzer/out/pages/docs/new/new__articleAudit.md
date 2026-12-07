# `/new/articleAudit` — 信息发布 > 文章审核

- **`pageId`**：`new__articleAudit` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/publish/news/articleAudit.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L429-L437`

## 一、页面概览

「文章审核」页（/new/articleAudit）位于「信息发布 -> 文章审核」，用于审核分会提交的新闻文章：列表展示所属分会、发布栏目、文章标题、提交人/提交时间、审核人与审核状态，对可审核的行打开手机端样式弹窗执行「审核通过」或填写驳回意见后「驳回」。左侧菜单显隐由后端 res.path 动态重算，但不限制已登录管理员通过 URL 直达，本路由无 meta.adminPerm 级别限制。初始化由 created 调用 /admin/infoApp/article/auditList（默认 type=0 待审核），审核动作提交 /admin/infoApp/article/audit，查看/审核前的详情加载走 /admin/infoApp/article/{articleId}/detail。页面不引用共享组件、无 Vuex/Storage 读写，也不存在跨页跳转。

## 二、四层权限与入口约束

- **访问入口**：通过左侧「信息发布 -> 文章审核」菜单进入 /new/articleAudit（后端 res.path 返回该路径时菜单可见）；页面自身不读取任何 query/params，源码中亦未发现其他页面通过 router.push 跳转到该路径（dashboard / operations 中虽有 articleAuditNum 的 data 字段声明，但两处模板均未引用该字段，不构成跳转入口），因此除菜单外仅能由已登录管理员在地址栏直接输入。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/articleAudit`） · 静态隐藏：`True`
- 静态路由 src/router/index.js#L429-L437 为该子路由声明 meta.hidden: true 的静态隐藏标记，但未配置 meta.adminPerm，也不在 permission.js 的任何硬编码隐藏名单内
- 运行时 permission.js#L42-L44 对无 meta.adminPerm 的子路由执行 child.meta.hidden = !checkPathExistence(role, 父级 path, menuPath)：后端 res.path 返回 /new/articleAudit 时左侧「信息发布 -> 文章审核」菜单显示，未返回时隐藏
- 上述重算只决定左侧导航是否出现该条目，不参与路由注册与 URL 直达判定

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由 isWhiteList: false，不在 whiteList 内；permission.js#L160-L167 在缺少 shId / adminId / Authorization 任一凭据时执行 next({path: '/login', query}) 跳转登录页
- 通过登录态后 loadChamberRoutes 动态路由全量 addRoutes 注册，beforeEach 仅按登录态与 to.matched[].meta.adminPerm 拦截；本路由无 meta.adminPerm 且无 proRouter 物理裁剪，因此不以后端菜单路径作为 URL 直达的拦截条件

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部左侧展示「总数：{{ total || 0 }}」，右侧审核状态下拉 el-select（v-model="auditStatus"，默认 0；选项：全部 ''、待审核 0、已驳回 -1、已通过 1，@change="search"）
- 审核状态列按 row.auditStatus 渲染：0 显示橙色「待审核」、-1 显示红色「已驳回」、1 显示「已通过」；审核时间列仅在 v-if="auditStatus !== 0" 时展示 updateTime
- 操作列双分支：外层 div.btn-group 始终渲染，「审核」按钮位于其内层 <div v-if="row.branchId === 0 && row.auditStatus === 0"> 分支；其余行落入 <el-button v-else> 分支，按钮文案为 {{ row.auditStatus === 0 ? '审核' : '查看' }}，两个分支都绑定 @click.stop="update(row)"
- 审核弹窗按钮由 currentArticle.auditStatus 决定：v-if === 0 时显示「审核通过」「审核拒绝」；v-else-if === 1 显示 disabled 的「已通过」；v-else-if === -1 显示 disabled 的「已驳回」
- 驳回意见区由 v-show="rejectReasonShow || currentArticle.auditStatus === -1" 控制，文本框在 :disabled="currentArticle.auditStatus === -1" 时只读；「驳 回」「取 消」按钮仅在 v-if="currentArticle.auditStatus === 0" 时渲染
- 模板中的标题搜索输入框已被注释（L12-L13），this.title 恒为 ''，因此 keyword 参数始终为空串，筛选只剩审核状态下拉

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：1 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 3 个调用点中仅 1 条命中后端契约：查看/审核前的详情接口 GET /admin/infoApp/article/{articleId}/detail（MATCHED_TEMPLATE，命中 xhy-info-service）；列表 /admin/infoApp/article/auditList 与审核提交 POST /admin/infoApp/article/audit 均在前端已解析但后端契约未匹配（UNMATCHED_FRONTEND_ONLY）；命中的详情接口需经 Spring Security AuthenticationFilter + TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装会在参数缺失时自动补 shId（以及存在分会身份时的 branchId），并附加 MD5 sign/signTimeStamp 与 X-CONSOLE-VERSION 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 直接调用 this.getList()：组装 {page: 1, size: 10, shId: this.$getShId(), keyword: this.title（初始 ''）, type: this.auditStatus === '' ? null : this.auditStatus}（默认 auditStatus = 0，故首屏 type = 0 只拉待审核），发起 GET /admin/infoApp/article/auditList。（覆盖 `callId`: new__articleAudit__c001__articleAuditList）；结果：res.errno !== 0 时 this.$message.warning(res.errmsg) 并中断；否则 res = res.data || {}，this.list = res.list || []、this.total = res.total，表格以 stripe / highlight-current-row 渲染待审核文章。 （证据：`src/views/publish/news/articleAudit.vue#L130-L132`, `src/views/publish/news/articleAudit.vue#L142-L157`）

## 四、用户核心交互流

### 按审核状态筛选文章（`flow_filter_by_status`）
- **触发入口**：`审核状态下拉（请选择 / 全部 / 待审核 / 已驳回 / 已通过）` / `@change="search"`（`src/views/publish/news/articleAudit.vue#L6-L11`）
- **前置条件**：auditStatus 选中项发生变化（选「全部」时值为空串 ''）；search 为 debounce(...) 包装的方法，快速连续切换只执行最后一次
  1. 条件：无条件 → search() 先把 this.page 置 1，再调用 getList()；type 参数按 this.auditStatus === '' ? null : this.auditStatus 计算，选「全部」时传 null，其余传 0 / -1 / 1。（`callId`: new__articleAudit__c001__articleAuditList） → 结果：list 与 total 按所选审核状态刷新，页面回到第 1 页；接口非 0 errno 时只 warning 提示、列表不更新。 （`src/views/publish/news/articleAudit.vue#L136-L139`, `src/views/publish/news/articleAudit.vue#L142-L157`）

### 分页与每页条数切换（`flow_pagination`）
- **触发入口**：`分页条（layout: total, sizes, prev, pager, next）` / `@current-change="getList" / @size-change="search"`（`src/views/publish/news/articleAudit.vue#L55-L59`）
- **前置条件**：首次列表请求已返回，this.total 大于当前 size
  1. 条件：点击页码（current-change） → 直接触发 getList()，按 :current-page.sync 同步后的 this.page 重新请求 GET /admin/infoApp/article/auditList。（`callId`: new__articleAudit__c001__articleAuditList） → 结果：list 与 total 按新页码刷新，序号列按 (page - 1) * size + scope.$index + 1 重算。 （`src/views/publish/news/articleAudit.vue#L142-L157`, `src/views/publish/news/articleAudit.vue#L19-L23`）
  2. 条件：切换每页条数（size-change） → 触发 search()：先把 this.page 置 1（同时 :page-size.sync 已更新 this.size），再调用 getList() 重新请求列表。（`callId`: new__articleAudit__c001__articleAuditList） → 结果：列表回到第 1 页并按新的 size 展示，total 不变。 （`src/views/publish/news/articleAudit.vue#L136-L139`, `src/views/publish/news/articleAudit.vue#L55-L59`）

### 打开文章审核弹窗（审核或查看）（`flow_open_audit_dialog`）
- **触发入口**：`{{ row.auditStatus === 0 ? '审核' : '查看' }}（branchId === 0 且待审核时另渲染「审核」按钮）` / `@click.stop="update(row)"`（`src/views/publish/news/articleAudit.vue#L43-L52`）
- **前置条件**：row.articleId 非空（update 首行 if (!articleId) return 拦截）；行内同时带出 articleId 与审核流水 auditId
  1. 条件：无条件 → update({articleId, auditId}) 先取出行内的 articleId 与审核流水 auditId，再 await getNewDetail({shId: this.$getShId(), auditId}, articleId)，由 `/infoApp/article/${id}/detail` 模板拼成 GET /admin/infoApp/article/{articleId}/detail 并携带 shId、auditId。（`callId`: new__articleAudit__c003__getNewDetail） → 结果：errno !== 0 时 warning 提示并中断；否则 this.currentArticle = {...res, auditId}、auditVis = true、rejectReasonShow = false，弹窗展示标题与 v-html="currentArticle.article" 的正文，并按 currentArticle.auditStatus 渲染审核/已通过/已驳回按钮。 （`src/views/publish/news/articleAudit.vue#L186-L202`, `src/views/publish/news/articleAudit.vue#L61-L91`）

### 审核通过文章（`flow_approve`）
- **触发入口**：`审核通过` / `@click.stop="changeStatus(1)"`（`src/views/publish/news/articleAudit.vue#L70-L75`）
- **前置条件**：currentArticle.auditStatus === 0（v-if 守卫，已通过/已驳回的行只显示 disabled 按钮）；二次确认弹窗 $confirm「您确定要审核通过吗？」
  1. 条件：status === 1 时先 await this.$confirm 并点击确定 → changeStatus(1) 在 await this.$confirm(`您确定要审核通过吗？`, '提示', {type: 'warning'}) 通过后，await articleAudit({articleId: this.currentArticle.id, auditStatus: 1, rejectReason: this.currentArticle.rejectReason || null, auditId: this.currentArticle.auditId || null})，即 POST /admin/infoApp/article/audit。（`callId`: new__articleAudit__c002__articleAudit） → 结果：按 res.errno === 0 选择 success / warning 提示 res.errmsg；成功时 auditVis = false 关闭弹窗并调用 getList() 重新拉取当前页列表。 （`src/views/publish/news/articleAudit.vue#L159-L183`）

### 填写驳回意见并驳回文章（`flow_reject`）
- **触发入口**：`审核拒绝 / 驳 回 / 取 消` / `@click.stop="rejectReasonShow = !rejectReasonShow" 与 @click.stop="changeStatus(-1)"`（`src/views/publish/news/articleAudit.vue#L73`, `src/views/publish/news/articleAudit.vue#L85-L86`）
- **前置条件**：currentArticle.auditStatus === 0（「审核拒绝」「驳 回」「取 消」均受该 v-if 守卫）；驳回意见非空且长度不超过 200（否则只弹 warning、不发请求）
  1. 条件：currentArticle.auditStatus === 0 → 点击「审核拒绝」执行 rejectReasonShow = !rejectReasonShow，展开/收起驳回意见输入区（该区受 v-show="rejectReasonShow || currentArticle.auditStatus === -1" 控制），输入框 v-model 绑定 currentArticle.rejectReason。 → 结果：显示驳回意见 textarea 与「驳 回」「取 消」按钮，此时不产生任何写请求。 （`src/views/publish/news/articleAudit.vue#L73`, `src/views/publish/news/articleAudit.vue#L80-L88`）
  2. 条件：status === -1 且 this.currentArticle.rejectReason 非空、长度 <= 200 → 点击「驳 回」调用 changeStatus(-1)：先校验 if (!this.currentArticle.rejectReason) return this.$message.warning('请输入您的驳回意见')，再校验 if (this.currentArticle.rejectReason.length > 200) return this.$message.warning('字数不能超过200')；通过后 await articleAudit({articleId, auditStatus: -1, rejectReason, auditId})。（`callId`: new__articleAudit__c002__articleAudit） → 结果：成功（errno === 0）时提示 res.errmsg、关闭 auditVis 并 getList() 刷新列表；校验不通过只 warning 提示，不发送请求。 （`src/views/publish/news/articleAudit.vue#L159-L183`, `src/views/publish/news/articleAudit.vue#L85`）
  3. 条件：放弃驳回（意见区已展开） → 点击「取 消」执行 rejectReasonShow = false 收起驳回意见区，弹窗保持打开。 → 结果：驳回意见区隐藏，用户可在同一弹窗内改选「审核通过」。 （`src/views/publish/news/articleAudit.vue#L86`, `src/views/publish/news/articleAudit.vue#L80-L83`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `new__articleAudit__c001__articleAuditList` | 初始化/加载 | `GET /admin/infoApp/article/auditList` | `UNMATCHED_FRONTEND_ONLY` | - | `src/views/publish/news/articleAudit.vue#L151` |
| `new__articleAudit__c002__articleAudit` | 审核通过 | `POST /admin/infoApp/article/audit` | `UNMATCHED_FRONTEND_ONLY` | - | `src/views/publish/news/articleAudit.vue#L168-L173` |
| `new__articleAudit__c003__getNewDetail` | {{ row.auditStatus === 0 ? '审核' : '查看' }} | `GET /admin/infoApp/article/{*}/detail` | `9c3393b11c449d415eecf5403c88a90775444103f0492680fc99141dc23d96c1` | if (!articleId) return; | `src/views/publish/news/articleAudit.vue#L190` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `new__articleAudit__c001__articleAuditList` | `data.list` | `list` | 是 | - | `src/views/publish/news/articleAudit.vue#L154` |
| `new__articleAudit__c001__articleAuditList` | `data.total` | `total` | 是 | - | `src/views/publish/news/articleAudit.vue#L155` |

## 六、共享组件与跨页跳转


## 七、副作用与异常边界

- **[api_mutation]** `/admin/infoApp/article/audit`：「审核通过」（auditStatus=1）与「驳 回」（auditStatus=-1，附 rejectReason 与审核流水 auditId）都会改写后端文章审核状态，成功后关闭审核弹窗并调用 getList() 重新拉取当前页。（`src/views/publish/news/articleAudit.vue#L168-L179`）

- **边界/异常**：行数据缺少 articleId 时点击「审核 / 查看」 → update 首行 if (!articleId) return 直接返回，不请求详情、不打开弹窗，界面无任何反馈。（`src/views/publish/news/articleAudit.vue#L186-L187`）
- **边界/异常**：详情接口 /admin/infoApp/article/{articleId}/detail 返回 errno !== 0 → 执行 this.$message.warning(res.errmsg) 后 return，auditVis 保持 false，审核弹窗不打开。（`src/views/publish/news/articleAudit.vue#L190-L192`）
- **边界/异常**：「审核通过」二次确认弹窗中点击取消 → $confirm 返回的 rejected Promise 进入 catch (e) {}（空 catch），页面无任何提示与状态变化，也不会调用 /admin/infoApp/article/audit。（`src/views/publish/news/articleAudit.vue#L160-L162`, `src/views/publish/news/articleAudit.vue#L180-L182`）
- **边界/异常**：驳回意见为空时点击「驳 回」 → changeStatus(-1) 中 if (!this.currentArticle.rejectReason) 成立，提示「请输入您的驳回意见」并返回，不发送审核请求。（`src/views/publish/news/articleAudit.vue#L163-L164`）
- **边界/异常**：驳回意见长度超过 200 字 → 提示「字数不能超过200」并返回，不发送审核请求；输入框本身未设置 maxlength。（`src/views/publish/news/articleAudit.vue#L165-L166`, `src/views/publish/news/articleAudit.vue#L81-L83`）
- **边界/异常**：列表接口 /admin/infoApp/article/auditList 返回 errno !== 0 → 只执行 this.$message.warning(res.errmsg) 并中断，this.list 与 this.total 保持上一次的值。（`src/views/publish/news/articleAudit.vue#L151-L156`）
- **边界/异常**：三个请求在 HTTP/网络层被 reject（非业务 errno 失败） → getList 的 articleAuditList 只挂 .then 未挂 .catch，请求被拒绝时 then 不执行、list/total 不变，异常表现为未捕获的 rejected Promise；changeStatus 与 update 的 await 失败则落入各自的空 catch (e) {}，页面无任何提示，只有全局 axios 拦截器的「后台不能连接…」消息。（`src/views/publish/news/articleAudit.vue#L151-L156`, `src/views/publish/news/articleAudit.vue#L180-L182`, `src/views/publish/news/articleAudit.vue#L199-L201`）
- **边界/异常**：模板中的标题搜索输入框已被注释（L12-L13） → this.title 恒为空字符串，getList 的 keyword 参数始终为空，无法按标题筛选，筛选维度只剩审核状态下拉。（`src/views/publish/news/articleAudit.vue#L12-L13`, `src/views/publish/news/articleAudit.vue#L142-L149`）

## 八、待核实项与不确定性

- **[other]**（`refId=new__articleAudit__c001__articleAuditList`）：/admin/infoApp/article/auditList 与 /admin/infoApp/article/audit 在前端契约中为 UNMATCHED_FRONTEND_ONLY（未匹配到后端路由），路径由前端 rawUrlExpr 归一化到 /admin 前缀；后端是否真实受理这两个路径无法仅凭前端切片确认。（`src/views/publish/news/articleAudit.vue#L142-L157`, `src/views/publish/news/articleAudit.vue#L168-L173`）
- **[runtime_dependent]**（`refId=None`）：审核弹窗内容来自 this.currentArticle = {...res, auditId} 整体展开详情响应，正文以 v-html="currentArticle.article" 直接渲染；所属分会名、发布栏目等展示字段依赖后端返回结构，前端未做字段映射或兜底。（`src/views/publish/news/articleAudit.vue#L61-L67`, `src/views/publish/news/articleAudit.vue#L190-L198`）
