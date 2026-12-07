# `/exhibition/exhibitionList` — 展会管理 > 展会列表

- **`pageId`**：`exhibition__exhibitionList` · **菜单域**：`exhibition` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/exhibition/exhibitionList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2455-L2462`

## 一、页面概览

「展会列表」页（/exhibition/exhibitionList）位于「展会管理 -> 展会列表」，以分页表格展示本协会展会（配图、名称、开始时间、参展/参观/产品/企业四项计数、发布状态）。左侧菜单显隐由后端 res.path 决定（permission.js 重算 meta.hidden），进入须通过登录态校验；首屏 created 直接调用 /admin/exhibition/list 拉取分页数据，行内「删除」经二次确认后调用 /admin/exhibition/delete，并按删除后页数回退重新拉取。「添加展会」与「编辑」均跳转 /exhibition/exhibitionEdit（新增不带 query.id、编辑带 query.id），四个计数列分别跳转参展列表 exhibition__exhibitionSignList、参观答卷 activitySet__answerList、展会产品 exhibition__exhibitionProduct 与企业展示 exhibition__exhibitionCompany。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「展会管理 -> 展会列表」进入 /exhibition/exhibitionList；亦由已登录管理员直接输入 URL 访问。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/exhibition/exhibitionList`） · 静态隐藏：`False`
- 路由静态未隐藏（staticHidden: false），也未声明 meta.adminPerm；运行时由 permission.js 第 42–44 行的 getAddRoute 按后端返回的 res.path 重算 child.meta.hidden：后端菜单下发 /exhibition/exhibitionList 时左侧导航显示，未下发时隐藏
- 上述 hidden 只作用于左侧导航渲染，不改变 loadChamberRoutes 的动态路由注册结果

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 第 135 行 whiteList 名单内且 requiresLogin 为 true：getShId/getAdminId/getAuthorization 任一缺失时由 beforeEach 重定向至 /login
- 登录后动态路由由 loadChamberRoutes 全量 addRoutes 注册；beforeEach 只按登录态与 to.matched[].meta.adminPerm 判定（本路由无 adminPerm），不以 res.path 作为 URL 直达的准入条件

### 2.3 页内控件门控（`uiElementGuards`）
- 「添加展会」与行内「编辑」「删除」按钮均无 v-if / v-show / :disabled 形式的管理员级别或业务状态守卫（inlineTemplateGuards 为空），对所有已登录管理员可见
- 「状态」列文案由 {{publishStatus ? '已发布' : '未发布'}} 决定：publishStatus 为真值显示「已发布」，为假值（0 / 空 / 未返回）显示「未发布」
- 「展会配图」列仅在 thumbImg 为真时渲染 el-image（v-if="thumbImg"），并支持 :preview-src-list 点击预览
- 分页组件 :page-sizes="pageSizeArrayMixin"（commonMixins 提供的 [10, 20, 50, 100]），@current-change 走 getExhibitionList、@size-change 走 _search

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：2 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联 2 条 xhy-api 后端接口契约（GET /admin/exhibition/list 与 POST /admin/exhibition/delete），二者均处于 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 的 Bearer Token 校验链路内；全局 Axios 封装对未显式传入的请求自动补齐 shId（存在分会时补 branchId），并附加 MD5 sign/signTimeStamp 与 X-CONSOLE-VERSION 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 钩子调用 getExhibitionList()：以 this.$getShId()、this.page（初始 1）、this.size（初始 10）组装 params，发起展会分页查询。（覆盖 `callId`: exhibition__exhibitionList__c001__exhibitionList）；结果：errno === 0 时以 res.data.list 覆盖 this.list、res.data.count 覆盖 this.total，首屏按 size=10 渲染第 1 页展会数据、顶部左侧「展会数量：{{total || 0}}」同步显示总数；errno !== 0 时仅 $message.warning(res.errmsg)，列表与总数保持初始空值。 （证据：`src/views/exhibition/exhibitionList.vue#L103-L105`, `src/views/exhibition/exhibitionList.vue#L108-L120`）

## 四、用户核心交互流

### 添加展会（进入展会编辑页新增模式）（`flow_add_exhibition`）
- **触发入口**：`添加展会` / `@click="goUpdate"`（`src/views/exhibition/exhibitionList.vue#L9`）
- **前置条件**：已登录即可（左侧菜单是否下发只影响导航显隐，不拦截登录后的 URL 访问）；本按钮无 v-if / v-perm 守卫
  1. 条件：无条件 → 工具栏按钮只绑定 goUpdate（未绑定行数据，实际入参是 click 事件对象 MouseEvent，row?.id 为 undefined），故 query 传入空对象后 this.$router.push 至 /exhibition/exhibitionEdit。 → 结果：跳转展会编辑页；因未携带 query.id，编辑页进入新增模式（不请求 /admin/exhibition/detail）。 （`src/views/exhibition/exhibitionList.vue#L127-L132`）

### 编辑展会（`flow_edit_exhibition`）
- **触发入口**：`编辑` / `@click="goUpdate(row)"`（`src/views/exhibition/exhibitionList.vue#L69`）
- **前置条件**：表格行由 /admin/exhibition/list 返回（含 id）
  1. 条件：无条件（query 内容取决于 row?.id 是否存在） → 行内「编辑」调用 goUpdate(row)，依据 row?.id 拼装 query（有 id 时为 {id: row.id}，否则为空对象），push 至 /exhibition/exhibitionEdit。 → 结果：跳转展会编辑页并携带展会 id，编辑页在 created 中据此请求展会详情并回填表单。 （`src/views/exhibition/exhibitionList.vue#L127-L132`）

### 删除展会（`flow_delete_exhibition`）
- **触发入口**：`删除` / `@click="exhDel(row)"`（`src/views/exhibition/exhibitionList.vue#L70`）
- **前置条件**：弹出 $confirm 二次确认：「您确定要删除该展会吗？删除后关联数据会丢失且不可恢复，请谨慎操作！」，需点击确认才会继续
  1. 条件：无条件 → await this.$confirm(...) 完成二次确认（用户取消时 await 抛出 reject 并中断后续逻辑）。 → 结果：确认后继续；取消则不发起删除请求。 （`src/views/exhibition/exhibitionList.vue#L135`）
  2. 条件：无条件 → 以 {id: row.id} 调用 exhibitionDelete 删除该展会（仅传 id）。（`callId`: exhibition__exhibitionList__c002__exhibitionDelete） → 结果：按 res.errno 输出 success / warning 级 $message(res.errmsg) 提示。 （`src/views/exhibition/exhibitionList.vue#L136-L139`）
  3. 条件：仅在 res.errno === 0 时 → 用 delUpdatePage({oldPage: this.page, data: this.list}) 计算删除后页码（当 data.length <= 1 且 oldPage > 1 时页码减 1），随后再次调用 getExhibitionList() 重新拉取当前页。（`callId`: exhibition__exhibitionList__c001__exhibitionList） → 结果：列表刷新为删除后的数据；若删除的是本页最后一条且非首页，则自动回退到上一页，避免停留在空页。 （`src/views/exhibition/exhibitionList.vue#L140-L143`, `src/common/mixins/commonMixins.js#L67-L73`）

### 查看展会关联数据（参展 / 参观 / 产品 / 企业）（`flow_view_related_data`）
- **触发入口**：`「参展」「参观」「产品」「企业」四列的下划线数字按钮` / `@click="goSignList(row)" / @click="goVisit(row)" / @click="goProduct(row)" / @click="goCompany(row)"`（`src/views/exhibition/exhibitionList.vue#L32-L34`, `src/views/exhibition/exhibitionList.vue#L39-L41`, `src/views/exhibition/exhibitionList.vue#L47-L49`, `src/views/exhibition/exhibitionList.vue#L55-L57`）
- **前置条件**：「参展 / 参观 / 产品 / 企业」列在无数据时显示 0（{{xxx || 0}}），按钮本身始终可点击；goVisit 需 row.infoQuestionId 非空，其余三个需 row.id 非空
  1. 条件：仅在 row.id 为真时 → goSignList(row) 先做 if (!row.id) return 守卫，然后 push 至 /exhibition/exhibitionSignList，query 传 {id: row.id, title: row.title || ''}。 → 结果：进入该展会的参展列表页，标题随 query.title 传入。 （`src/views/exhibition/exhibitionList.vue#L146-L156`）
  2. 条件：仅在 row.infoQuestionId 为真时 → goVisit(row) 先做 if (!row.infoQuestionId) return 守卫，然后 push 至 /activitySet/answerList，query 传 {id: row.infoQuestionId, type: 4}。 → 结果：进入该展会「参观申请」关联问卷的答卷列表（query.type=4 在答卷页映射为「信息收集」类问卷）。 （`src/views/exhibition/exhibitionList.vue#L158-L168`, `src/views/activity/question/answerList.vue#L203`, `src/views/activity/question/answerList.vue#L296-L301`）
  3. 条件：仅在 row.id 为真时 → goProduct(row) 先做 if (!row.id) return 守卫，然后 push 至 /exhibition/exhibitionProduct，query 传 {id: row.id}。 → 结果：进入该展会的展会产品页。 （`src/views/exhibition/exhibitionList.vue#L170-L179`）
  4. 条件：仅在 row.id 为真时 → goCompany(row) 先做 if (!row.id) return 守卫，然后 push 至 /exhibition/exhibitionCompany，query 传 {id: row.id}。 → 结果：进入该展会的企业展示页（exhibition__exhibitionCompany 以 query.id 作为 exhibitionId 加载详情与参展企业）。 （`src/views/exhibition/exhibitionList.vue#L181-L190`）

### 分页切换与每页条数调整（`flow_pagination`）
- **触发入口**：`底部分页器（页码 / 每页条数下拉）` / `@current-change="getExhibitionList" / @size-change="_search"`（`src/views/exhibition/exhibitionList.vue#L75-L77`）
- **前置条件**：/admin/exhibition/list 返回的 total 超过单页容量时页码可切换；每页条数下拉始终可选（pageSizeArrayMixin=[10,20,50,100]）
  1. 条件：仅在页码变化（current-change）时 → getExhibitionList() 直接以新的 this.page 与 this.size 重新请求 /admin/exhibition/list。（`callId`: exhibition__exhibitionList__c001__exhibitionList） → 结果：表格刷新为目标页数据，total 同步更新。 （`src/views/exhibition/exhibitionList.vue#L75-L77`, `src/views/exhibition/exhibitionList.vue#L108-L120`）
  2. 条件：仅在每页条数变化（size-change）时 → _search() 先把 this.page 重置为 1，再调用 getExhibitionList() 拉取首页数据，避免条数变化后停留在越界页码。（`callId`: exhibition__exhibitionList__c001__exhibitionList） → 结果：按新的 pageSize 重新渲染第 1 页，分页器总页数按 total 重算。 （`src/views/exhibition/exhibitionList.vue#L122-L125`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `exhibition__exhibitionList__c001__exhibitionList` | getExhibitionList | `GET /admin/exhibition/list` | `b983973e8f605db9ec1f36c49ba74704355ae76d87775db916c69fa5a6b73ec7` | - | `src/views/exhibition/exhibitionList.vue#L114` |
| `exhibition__exhibitionList__c002__exhibitionDelete` | 删除 | `POST /admin/exhibition/delete` | `06e84c27f134eb83f15069695232d4363f7485e424e86a8a6134d9e4e8bd20ea` | - | `src/views/exhibition/exhibitionList.vue#L136-L138` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `exhibition__exhibitionList__c001__exhibitionList` | `data.list` | `list` | 是 | - | `src/views/exhibition/exhibitionList.vue#L117` |
| `exhibition__exhibitionList__c001__exhibitionList` | `data.count` | `count` | 是 | - | `src/views/exhibition/exhibitionList.vue#L118` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `exhibition__exhibitionEdit`（参数：无，`src/views/exhibition/exhibitionList.vue#L128-L131`）
  - `push` → `exhibition__exhibitionSignList`（参数：id, title，`src/views/exhibition/exhibitionList.vue#L149-L155`）
  - `push` → `activitySet__answerList`（参数：id, type，`src/views/exhibition/exhibitionList.vue#L161-L167`）
  - `push` → `exhibition__exhibitionProduct`（参数：id，`src/views/exhibition/exhibitionList.vue#L173-L178`）
  - `push` → `exhibition__exhibitionCompany`（参数：id，`src/views/exhibition/exhibitionList.vue#L184-L189`）

## 七、副作用与异常边界

- **[api_mutation]** `/admin/exhibition/delete`：行内「删除」在 $confirm 确认后调用 src/api/exhibition.js#exhibitionDelete 删除该展会（仅传 id）；二次确认文案声明删除后关联数据会丢失且不可恢复。（`src/views/exhibition/exhibitionList.vue#L134-L144`）
- **[route_navigation]** `exhibition__exhibitionEdit (/exhibition/exhibitionEdit)`：「添加展会」（不携带行数据）与行内「编辑」（传 query.id）共用 goUpdate，push 至展会编辑页，构成列表页到编辑页的新增/编辑双入口。（`src/views/exhibition/exhibitionList.vue#L9`, `src/views/exhibition/exhibitionList.vue#L69`, `src/views/exhibition/exhibitionList.vue#L127-L132`）
- **[route_navigation]** `exhibition__exhibitionSignList (/exhibition/exhibitionSignList)`：点击「参展」计数按钮跳转该展会的参展列表页，query 传 id 与 title。（`src/views/exhibition/exhibitionList.vue#L146-L156`）
- **[route_navigation]** `activitySet__answerList (/activitySet/answerList)`：点击「参观」计数按钮跳转参观申请答卷列表，query 传 id=infoQuestionId 与 type=4。（`src/views/exhibition/exhibitionList.vue#L158-L168`）
- **[route_navigation]** `exhibition__exhibitionProduct (/exhibition/exhibitionProduct)`：点击「产品」计数按钮跳转该展会的展会产品页，query 传 id。（`src/views/exhibition/exhibitionList.vue#L170-L179`）
- **[route_navigation]** `exhibition__exhibitionCompany (/exhibition/exhibitionCompany)`：点击「企业」计数按钮跳转该展会的企业展示页，query 传 id。（`src/views/exhibition/exhibitionList.vue#L181-L190`）

- **边界/异常**：/admin/exhibition/list 返回 res.errno !== 0 → 仅弹出 $message.warning(res.errmsg)，不使用返回值覆盖 this.list / this.total，表格保持上一次（首屏为空）的数据。（`src/views/exhibition/exhibitionList.vue#L114-L119`）
- **边界/异常**：行数据缺少 id（如接口未返回 id） → goSignList / goProduct / goCompany 均在方法首行执行 if (!row.id) return，点击对应计数按钮不跳转、无任何提示。（`src/views/exhibition/exhibitionList.vue#L147`, `src/views/exhibition/exhibitionList.vue#L171`, `src/views/exhibition/exhibitionList.vue#L182`）
- **边界/异常**：展会未关联参观申请问卷（row.infoQuestionId 为空） → goVisit 执行 if (!row.infoQuestionId) return，点击「参观」数字不跳转 /activitySet/answerList。（`src/views/exhibition/exhibitionList.vue#L159`）
- **边界/异常**：在删除二次确认弹窗中点击取消 → this.$confirm 返回 rejected Promise，async exhDel 在 await 处中断，/admin/exhibition/delete 不会发出，列表不变；exhDel 未用 try/catch 捕获该 rejection（Element MessageBox 取消时 reject 值为 'cancel'），控制台出现未处理的 Promise 拒绝。（`src/views/exhibition/exhibitionList.vue#L134-L138`）
- **边界/异常**：删除成功且当前页仅剩被删的这一条（data.length <= sum）且 oldPage > 1 → delUpdatePage 返回 oldPage - 1，页面回退一页后重新请求 /admin/exhibition/list，避免显示空页；首页删除最后一条时页码保持 1。（`src/views/exhibition/exhibitionList.vue#L140-L143`, `src/common/mixins/commonMixins.js#L67-L73`）
- **边界/异常**：「添加展会」按钮直接绑定 goUpdate（未绑定行数据，实际入参是 click 事件对象） → row?.id 为 undefined，this.$router.push 的 query 为 {}，即以新增模式进入 /exhibition/exhibitionEdit。（`src/views/exhibition/exhibitionList.vue#L9`, `src/views/exhibition/exhibitionList.vue#L127-L132`）
- **边界/异常**：列表 / 删除等请求在请求层失败（网络异常或 HTTP 错误，非业务 errno） → 全局 Axios 响应拦截器统一处理：网络 / HTTP 错误先弹出「后台不能连接，请检查网络或联系协会易系统管理员」（401/556 走登录过期流程）并 reject；getExhibitionList 只注册 then、exhDel 的 await 后也没有 catch，业务失败提示、页码回退与删除后列表刷新都不会执行，页面层不接管该 rejection。（`src/plugins/axios.js#L177-L196`, `src/views/exhibition/exhibitionList.vue#L108-L120`, `src/views/exhibition/exhibitionList.vue#L134-L144`）

## 八、待核实项与不确定性

- 无显式不确定项。
