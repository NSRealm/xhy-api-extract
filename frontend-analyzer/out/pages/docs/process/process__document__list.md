# `/process/document/list` — 流程管理 > 公文管理

- **`pageId`**：`process__document__list` · **菜单域**：`process` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/process/document/docList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3959-L3967`

## 一、页面概览

「公文管理」页（/process/document/list，路由 name=documentList）挂在「流程管理 / 公文管理」下，是协会已发起公文的列表页：按发文字号/标题与状态筛选、分页浏览，并支持查看、编辑草稿、删除草稿与进入「发文模板」配置。页面自身不提供「新建发文」入口（发起入口在首页「我的申请」）。列表首屏只发 1 个请求 GET /admin/document/list，删除草稿走 POST /admin/document/remove；「查看」「编辑」跳转 /process/document/edit，「发文模板」跳转 /process/document/config。左侧菜单显隐由后端 res.path 动态重算，但该路由不在免登录 whiteList 内、进入须登录，且无 adminPerm 级别拦截、也不按后端菜单路径拦截 URL 直达。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「流程管理 -> 公文管理」进入 /process/document/list（父路由 /process 的 name=process、meta.title=流程管理，子路由 path='document/list'）；已登录用户也可在地址栏直接输入该 URL 直达。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/process/document/list`） · 静态隐藏：`False`
- 路由静态声明未加 hidden（meta 只有 title「公文管理」，既无 meta.hidden 也无 meta.adminPerm），其显示与否完全由运行时按后端菜单重算
- permission.js 的 getAddRoute 遍历本地路由树，对无 meta.adminPerm 的子路由按 child.meta.hidden = !checkPathExistence(role, route[i].path, menuPath(route[i], child)) 计算：后端返回的 res.path 命中 /process/document/list 时左侧菜单显示，未返回时隐藏；该计算只回写 meta.hidden，仅影响左侧导航展示

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 免登录白名单内：permission.js 只对 whiteList.includes(to.path) 直接放行，其余路径要求 getShId()、getAdminId()、getAuthorization() 三者齐备，缺任一即 next({path:'/login'}) 重定向
- 登录后 loadChamberRoutes() 拉取后端菜单并 router.addRoutes 全量注册异步路由，beforeEach 只按登录态与 to.matched 上的 meta.adminPerm 拦截；本路由无 meta.adminPerm，因此不存在按管理员级别拦截，也不存在 proRouter 物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 「编辑」「删除」按钮受 v-if="canEditRow(row)" 控制：Number(row.status) === 0（草稿）且 applyUser 为空（undefined / null / ''）或 String(row.applyUser) === String(this.$getAdminId()) 时才渲染
- 「查看」按钮无 v-if 守卫，任意行均可见
- 顶部按需求不放「新建发文」按钮（模板注释：发起入口只有首页「我的申请」；印章管理已挪到「基础设置」页签），只保留「发文模板」与「返 回」
- 关键词输入框 maxlength="50"、clearable，placeholder「搜索发文字号、标题」；状态下拉 clearable，选项固定为 statusOptions 六项（草稿（仅我拟稿）/ 签发中 / 已签发 / 已拒绝 / 盖章中 / 盖章失败）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：2 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 2 条 xhy-api 后端接口契约：GET /admin/document/list 与 POST /admin/document/remove，二者均受 Spring Security AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 的 Bearer Token 校验；全局 Axios 封装统一注入 Authorization、shId / branchId 公共参数与 MD5 签名请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 先执行 this.needSetDataKeyMixin = ['page', 'size', 'keyword', 'status'] 赋值（本页未混入 src/common/pageStateMixin.js，应用启动也只全局混入 mixinAlive 与 commonMixins，该字段在本页无读取方），随后立即调用 this.getList()：params 先固定带上 page、size，仅在 this.keyword 为真时附加 keyword，仅当 this.status !== '' && this.status !== null && this.status !== undefined 时才附加 status（0 是合法草稿筛选值，不能用 falsy 判断）。（覆盖 `callId`: process__document__list__c001__getDocumentList）；结果：getDocumentList 返回后把 data.list 写入 this.list、Number(data.total) 写入 this.total；loading 先置 true，最终在 finally 中复位。 （证据：`src/views/process/document/docList.vue#L130-L133`, `src/views/process/document/docList.vue#L109`, `src/views/process/document/docList.vue#L139-L159`, `src/views/process/document/docList.vue#L151`, `src/api/document.js#L19-L21`）

## 四、用户核心交互流

### 按发文字号/标题关键词与状态筛选公文（`flow_search_document`）
- **触发入口**：`搜索发文字号、标题输入框 / 状态下拉「状态」` / `@input="_search"、@change="_search"`（`src/views/process/document/docList.vue#L6-L25`）
- **前置条件**：输入框 clearable、maxlength="50"；状态下拉 clearable；_search 在 methods 中被 debounce(function () {...}) 包装（@/common 的 debounce 默认 wait = 300，委托 XhyUtils.debounce），连续输入只在停止输入后触发一次
  1. 条件：无条件 → 防抖回调触发后先把 this.page 重置为 1，再调用 this.getList() 按新的 keyword / status 重新请求（同一 getList 调用点已在首屏初始化步骤覆盖，此处复用该请求路径）。 → 结果：列表按筛选条件刷新并回到第 1 页，避免停留在越界页码上。 （`src/views/process/document/docList.vue#L162-L165`, `src/views/process/document/docList.vue#L139-L159`）

### 翻页与切换每页条数（`flow_paginate_document`）
- **触发入口**：`列表分页器（页码 / 每页条数）` / `@current-change="getList"、@size-change="handleSizeChange"`（`src/views/process/document/docList.vue#L76-L86`）
- **前置条件**：pageSizeArrayMixin 由 main.js 全局混入的 commonMixins 提供，取值 [10, 20, 50, 100]
  1. 条件：仅在页码变化时（@current-change） → getList() 忽略 current-change 传入的页码参数，实际以 .sync 回写后的 this.page 发包重查。 → 结果：按新页码渲染对应页数据，total 与分页器同步。 （`src/views/process/document/docList.vue#L76-L86`, `src/views/process/document/docList.vue#L139-L159`）
  2. 条件：仅在每页条数变化时（@size-change） → handleSizeChange() 先把 this.page 置为 1，再调用 this.getList()。 → 结果：切换每页条数后从第 1 页重新加载，避免页码越界。 （`src/views/process/document/docList.vue#L167-L170`, `src/common/mixins/commonMixins.js#L9`）

### 查看公文（进入统一编辑/查看页）（`flow_view_document`）
- **触发入口**：`行内「查看」` / `@click.stop="goDetail(row)"`（`src/views/process/document/docList.vue#L67`）
- **前置条件**：「查看」无 v-if 守卫，任意行均可点击；row 存在且 XhyUtils.isIdEmpty(row.id) 为假，否则 goDetail 直接 return 不跳转
  1. 条件：仅在 row 存在且 row.id 非空时 → goDetail(row) 执行 this.$router.push({ path: '/process/document/edit', query: { id: String(row.id) } })；源码注释说明详情页已并入编辑页，查看与编辑同页按状态切换。 → 结果：跳转到公文统一页面 /process/document/edit，并以字符串化 id 作为 query 参数。 （`src/views/process/document/docList.vue#L223-L227`）

### 编辑本人草稿（`flow_edit_draft`）
- **触发入口**：`行内「编辑」` / `@click.stop="goEdit(row)"（v-if="canEditRow(row)"）`（`src/views/process/document/docList.vue#L69`）
- **前置条件**：canEditRow(row) 为真：Number(row.status) === 0 且（applyUser 为空 或 String(row.applyUser) === String(this.$getAdminId())）；row.id 非空（XhyUtils.isIdEmpty(row.id) 为假）
  1. 条件：仅在 row 存在且 row.id 非空时 → goEdit(row) 同样执行 this.$router.push({ path: '/process/document/edit', query: { id: String(row.id) } })，与「查看」进入同一页面。 → 结果：跳转到 /process/document/edit，由该页按公文状态进入草稿编辑形态。 （`src/views/process/document/docList.vue#L229-L232`）

### 删除本人草稿（`flow_delete_draft`）
- **触发入口**：`行内「删除」` / `@click.stop="handleDelete(row)"（v-if="canEditRow(row)"）`（`src/views/process/document/docList.vue#L70`）
- **前置条件**：canEditRow(row) 为真（草稿且本人拟稿）；二次确认弹窗文案「删除后不可恢复，发文字号不回收，确定删除该草稿吗？」需点击确认才会继续；row 存在且 row.id 非空
  1. 条件：仅在 row 存在且 row.id 非空时 → await this.$confirm('删除后不可恢复，发文字号不回收，确定删除该草稿吗？', '提示', { type: 'warning' }) 弹出二次确认；用户取消/关闭时该 await 抛错，被 catch 捕获后直接 return，不发起删除请求。 → 结果：未确认则中止操作，列表与页码保持不变。 （`src/views/process/document/docList.vue#L239-L245`）
  2. 条件：仅在二次确认通过后 → await removeDocument({ id: row.id }) 发起删除；成功后 $message.success('删除成功')，并在 this.list.length === 1 && this.page > 1 时先把 this.page 减 1，再调用 this.getList() 刷新。（`callId`: process__document__list__c002__removeDocument） → 结果：删除成功；若删掉的是当前页唯一一条，则回退一页再刷新，避免停在空列表上。 （`src/views/process/document/docList.vue#L246-L251`, `src/views/process/document/docList.vue#L247`, `src/api/document.js#L104-L106`）

### 打开发文模板配置页（`flow_go_config`）
- **触发入口**：`「发文模板」` / `@click="goConfig"`（`src/views/process/document/docList.vue#L31`）
  1. 条件：无条件 → goConfig() 执行 this.$router.push({ path: '/process/document/config' })，不携带 query。 → 结果：进入发文模板配置页。 （`src/views/process/document/docList.vue#L257-L259`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`「返 回」` / `@click="returnBack"`（`src/views/process/document/docList.vue#L32`）
  1. 条件：无条件 → returnBack 来自局部混入 src/common/mixin.js：先 this.$closeTagView() 关闭当前多标签页，再 this.$router.go(-1) 回退上一页。 → 结果：关闭当前标签页并回退到上一页。 （`src/common/mixin.js#L423-L426`, `src/views/process/document/docList.vue#L32`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `process__document__list__c001__getDocumentList` | 初始化/加载 | `GET /admin/document/list` | `acf998d5ca70f37f86d0fbb6cde22ee9e2560781520374039d4d2ab0ddd8d6b3` | - | `src/views/process/document/docList.vue#L151` |
| `process__document__list__c002__removeDocument` | 删除 | `POST /admin/document/remove` | `85265c225f5cebddb1a38ed79917fb1e3b3ac48aff7d4e5658f34b7d51a2f0a2` | if (!row \|\| XhyUtils.isIdEmpty(row.id)) return | `src/views/process/document/docList.vue#L247` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `process__document__edit`（参数：id，`src/views/process/document/docList.vue#L226`）
  - `push` → `process__document__edit`（参数：id，`src/views/process/document/docList.vue#L231`）
  - `push` → `process__document__config`（参数：无，`src/views/process/document/docList.vue#L258`）

## 七、副作用与异常边界

- **[route_navigation]** `process__document__edit`：「查看」与「编辑」两个按钮都 push 到 /process/document/edit 并携带 query.id（String(row.id)）；详情页已并入编辑页，查看与编辑在同一页面按公文状态切换。（`src/views/process/document/docList.vue#L223-L232`）
- **[route_navigation]** `process__document__config`：「发文模板」按钮 goConfig 执行 this.$router.push({ path: '/process/document/config' })，打开发文模板配置页且不携带 query。（`src/views/process/document/docList.vue#L257-L259`）
- **[route_navigation]** `router.go(-1) 返回上一页`：「返 回」调用局部 mixin 的 returnBack：先 $closeTagView() 关闭当前多标签页，再 $router.go(-1) 回退上一页。（`src/views/process/document/docList.vue#L32`, `src/common/mixin.js#L423-L426`）

- **边界/异常**：getDocumentList 请求失败（进入 catch 分支） → getDocumentList 内部是 http.resFn(http.get('/document/list', params))：业务失败（errno !== 0）时 resFn 先按后端 errmsg 弹 ELEMENT.Message warning 再 reject；HTTP/网络异常（非 401/556）由 axios 响应拦截器先弹「后台不能连接，请检查网络或联系协会易系统管理员」再 reject；errno 或 HTTP 状态为 401/556 时走 handleSessionExpiration 清会话并跳登录。页面 catch 只 console.error('获取发文列表失败:', e)，不追加提示；this.list 保持上一次数据，loading 在 finally 中复位。（`src/views/process/document/docList.vue#L154-L158`, `src/api/document.js#L5-L7`, `src/plugins/axios.js#L272-L278`, `src/plugins/axios.js#L177-L194`）
- **边界/异常**：列表接口返回缺少 data 或 data.list / data.total → this.list 回退为 []、this.total 回退为 0，顶部显示「共 0 条」；el-table 无行时按组件默认空数据展示（模板 class="xhy-show-empty" 的全局样式只在有行时给空单元格补「—」，列表为空时没有行可作用，并不构成列表级空态占位）。（`src/views/process/document/docList.vue#L152-L153`, `src/views/process/document/docList.vue#L26`, `src/views/process/document/docList.vue#L39`, `src/App.vue#L202-L209`）
- **边界/异常**：状态筛选选中「草稿（仅我拟稿）」（status=0） → getList 用 this.status !== '' && this.status !== null && this.status !== undefined 判定，status=0 会正常附加到请求；源码注释说明后端此时只返回当前登录人的草稿，管理员同样受此限制。（`src/views/process/document/docList.vue#L147-L150`, `src/views/process/document/docList.vue#L119-L127`）
- **边界/异常**：行数据缺少 applyUser（列表接口未回该字段） → canEditRow 在 applyUser 为 undefined / null / '' 时按 status=0 兜底视为本人可编辑；applyUser 有值但不等于当前管理员 ID 时「编辑」「删除」按钮不渲染。（`src/views/process/document/docList.vue#L172-L183`, `src/views/process/document/docList.vue#L68-L70`）
- **边界/异常**：行数据缺少 processUserBo 或 processUserBo.nodeName 为空（流程结束 / 无流程） → 「当前环节」列统一显示「结束」。（`src/views/process/document/docList.vue#L191-L194`, `src/views/process/document/docList.vue#L51-L56`）
- **边界/异常**：删除时在二次确认弹窗点取消或关闭 → await this.$confirm(...) 抛错并被 catch 捕获后 return，不调用 removeDocument，列表不变。（`src/views/process/document/docList.vue#L241-L245`）
- **边界/异常**：删除接口 removeDocument 失败 → removeDocument 同样经 http.resFn 封装（src/api/document.js 顶部注释即写明失败时 resFn 已按后端 errmsg 弹出提示并 reject）：业务失败（errno !== 0）时先弹 warning 再 reject，HTTP/网络异常由全局拦截器先弹「后台不能连接，请检查网络或联系协会易系统管理员」后 reject（401/556 走 handleSessionExpiration 会话过期处理）；因此 await 之后的 $message.success('删除成功')、页码回退与 this.getList() 刷新都不会执行，页面 catch 只 console.error('删除草稿失败:', e)。（`src/views/process/document/docList.vue#L252-L254`, `src/api/document.js#L5-L7`, `src/plugins/axios.js#L272-L278`, `src/plugins/axios.js#L177-L194`）
- **边界/异常**：needSetDataKeyMixin 声明了但本页没有消费方 → docList.vue 只在 created 里给 needSetDataKeyMixin 赋值，并未混入 src/common/pageStateMixin.js（应用启动只全局混入 mixinAlive 与 commonMixins），因此该字段没有读取方，页面不会通过 Vuex pageCommonState 缓存或恢复 page、size、keyword、status。（`src/views/process/document/docList.vue#L109`, `src/views/process/document/docList.vue#L131`, `src/common/pageStateMixin.js#L22-L28`, `src/main.js#L62-L63`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：「盖章状态」列的文案依赖接口是否返回盖章件字段：源码注释说明一期列表出参未列 sealPdfUrl，页面同时兼容 sealPdfUrl / sealPdf / hasSealPdf，status=2（已签发）时拿不到盖章件字段会显示「未盖章」，status=4/5 直接显示「盖章中」/「盖章失败」，其余状态返回空串；实际展示随后端出参而定。（`src/views/process/document/docList.vue#L206-L221`, `src/views/process/document/docList.vue#L58-L63`）
