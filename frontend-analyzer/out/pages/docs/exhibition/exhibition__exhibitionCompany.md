# `/exhibition/exhibitionCompany` — 展会管理 > 企业展示

- **`pageId`**：`exhibition__exhibitionCompany` · **菜单域**：`exhibition` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/exhibition/exhibitionCompany.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2483-L2490`

## 一、页面概览

「企业展示」页（/exhibition/exhibitionCompany）位于「展会管理 -> 企业展示」，从上游展会列表带 query.id（展会 ID）进入，展示该展会已加入的企业展示条目（发布单位、企业配图），并在「将企业加入展会」弹窗中勾选企业展示后批量加入展会。左侧菜单显隐由后端 res.path 决定，进入须通过登录态校验；首屏 created 在无 await 阻塞的情况下先后同步发起展会详情与企业分页列表两个请求；「加入展会」弹窗打开时另发 /admin/companyShow/list 取最多 1000 条企业展示，提交走 /admin/exhibition/addCompanyShows，行内「移出展会」走 /admin/exhibition/removeCompanyShow。弹窗内可跳转企业展示设置页 new__companyShow；表格行「编辑」可跳转企业展示编辑页 new__companyShowDetail（弹窗内企业名称点击复用同一个 goUpdate，但传入的是扁平企业展示记录、没有 companyShow 嵌套字段，解构即抛错，不产生跳转）。

## 二、四层权限与入口约束

- **访问入口**：主入口为左侧导航「展会管理 -> 企业展示」；实际业务入口是上游「展会列表」（exhibition__exhibitionList）点击「企业」计数按钮 push 到 /exhibition/exhibitionCompany 并携带 query.id（展会 ID）。
- **URL 参数**：id=展会 ID（created 中 let {id} = this.$route.query 并赋值给 this.exhibitionId，作为详情查询与参展企业查询的 exhibitionId）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/exhibition/exhibitionCompany`） · 静态隐藏：`False`
- 路由静态未隐藏（staticHidden: false），也未声明 meta.adminPerm；运行时由 permission.js 第 42–44 行的 getAddRoute 按后端返回的 res.path 重算 child.meta.hidden：后端菜单下发 /exhibition/exhibitionCompany 时左侧导航显示，未下发时隐藏
- 该 hidden 只作用于左侧导航渲染，不影响动态路由注册结果，也不影响本页通过 URL 直达

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 第 135 行 whiteList 名单内且 requiresLogin 为 true：getShId/getAdminId/getAuthorization 任一缺失时由 beforeEach 重定向至 /login
- 登录后动态路由由 loadChamberRoutes 全量 addRoutes 注册；beforeEach 只按登录态与 to.matched[].meta.adminPerm 判定（本路由无 adminPerm），不以 res.path 作为 URL 直达的准入条件

### 2.3 页内控件门控（`uiElementGuards`）
- 弹窗内「企业展示」栏：exhibitionCompanyShowList 为空时渲染可点击的「请添加企业展示」文案（v-if="!exhibitionCompanyShowList.length"），非空时改为渲染「全选」复选框
- 「全选」复选框的半选态由 :indeterminate="isIndeterminate" 控制，勾选值由 v-model="checkAll" 双向绑定
- 企业配图列仅在该行 companyShow.thumbImg 为真时渲染 el-image（v-if="thumbImg"），支持点击预览
- 「移出展会」「编辑」两个行内按钮无 v-if / v-show 守卫，列表有数据即可见；企业数量以「企业数量：{{total || 0}}」展示
- 「返回」按钮无守卫，始终可点击

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联 5 条 xhy-api 后端接口契约（GET /admin/exhibition/detail、POST /admin/exhibition/getCompanyShows、POST /admin/exhibition/removeCompanyShow、GET /admin/companyShow/list、POST /admin/exhibition/addCompanyShows），全部处于 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 的 Bearer Token 校验链路内；全局 Axios 封装自动注入 shId / branchId，并附加 MD5 签名与 X-CONSOLE-VERSION 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（getDetail 内部还有 if (!this.exhibitionId) return 守卫，无 query.id 时不发包） → created 中先 let {id} = this.$route.query 并执行 this.exhibitionId = id，随即调用 getDetail()：await exhibitionDetail({id: this.exhibitionId}) 查询展会详情。（覆盖 `callId`: exhibition__exhibitionCompany__c001__exhibitionDetail）；结果：errno === 0 时取 res.data.title 写入 this.title，页头显示「当前展会：{title}」与弹窗内「当前展会：」；errno !== 0 时仅 $message.warning(res.errmsg)。 （证据：`src/views/exhibition/exhibitionCompany.vue#L120-L125`, `src/views/exhibition/exhibitionCompany.vue#L128-L134`）
2. **[created]** 条件：无条件（getCompanyList 内部同样有 if (!this.exhibitionId) return 守卫） → 紧接着调用 getCompanyList()（源码中与 getDetail 按顺序同步发起、两者之间无 await 阻塞、异步并发完成）：以 shId、page（初始 1）、size（初始 10）、exhibitionId 查询该展会的参展企业分页。（覆盖 `callId`: exhibition__exhibitionCompany__c002__getCompanyShows）；结果：errno === 0 时以 res.data.list 覆盖 this.list、res.data.count 覆盖 this.total，表格渲染企业配图与发布单位（companyShow.companyName）；errno !== 0 时 $message.warning(res.errmsg) 且列表保持空。 （证据：`src/views/exhibition/exhibitionCompany.vue#L120-L125`, `src/views/exhibition/exhibitionCompany.vue#L143-L158`）

## 四、用户核心交互流

### 打开展会加入企业弹窗并加载可选企业展示（`flow_open_join_dialog`）
- **触发入口**：`加入展会` / `@click="addProductToExhibition"`（`src/views/exhibition/exhibitionCompany.vue#L16`）
- **前置条件**：页面已带 query.id 进入（否则 exhibitionId 为空，弹窗仍可打开但提交参数缺少展会 ID）
  1. 条件：无条件 → addProductToExhibition() 先清空 this.exhibitionCompanyShowList，再把当前列表已有的 companyShowId 映射进 this.checkedCompanyShow（默认勾选已参展企业），并置 checkAll = false、isIndeterminate = true。 → 结果：弹窗复选框预选上已加入本展会的企业展示，全选框被强制置于非全选/半选初始态。 （`src/views/exhibition/exhibitionCompany.vue#L192-L199`）
  2. 条件：无条件（该方法未 await，随后立即打开弹窗） → 调用 getExhibitionCompanyShowList()：以 shId、page: 1、size: 1000 请求全部企业展示列表（最多 1000 条，用于弹窗内勾选）。（`callId`: exhibition__exhibitionCompany__c004__getCompantShowList） → 结果：errno === 0 时把 res.data.list 写入 this.exhibitionCompanyShowList 供 el-checkbox-group 渲染；errno !== 0 时 $message.warning(res.errmsg)，弹窗内列表为空并因此显示「请添加企业展示」。 （`src/views/exhibition/exhibitionCompany.vue#L201-L215`）
  3. 条件：无条件 → 置 this.joinVis = true 打开「将企业加入展会」弹窗（el-dialog，append-to-body、:close-on-click-modal="false"、width 800px、center）。 → 结果：弹窗展示当前展会名称、企业展示勾选区与「加入展会」「取 消」按钮。 （`src/views/exhibition/exhibitionCompany.vue#L49-L82`, `src/views/exhibition/exhibitionCompany.vue#L203`）

### 勾选企业展示 / 全选（`flow_select_companies`）
- **触发入口**：`「全选」复选框与企业展示复选框组` / `@change="handleCheckAllChange" / @change="handlecheckedCompanyShowChange"`（`src/views/exhibition/exhibitionCompany.vue#L59`, `src/views/exhibition/exhibitionCompany.vue#L65-L74`）
- **前置条件**：加入展会弹窗已打开且 exhibitionCompanyShowList 非空（为空时 v-if="!exhibitionCompanyShowList.length" 只显示「请添加企业展示」并隐藏「全选」复选框；el-checkbox-group 容器仍渲染在 DOM 中，只是列表为空、没有复选框条目）
  1. 条件：仅在勾选组的值变化时 → handlecheckedCompanyShowChange(val) 以 checkedCount === listCount 计算 checkAll，以 checkedCount > 0 && checkedCount < listCount 计算 isIndeterminate。 → 结果：全选复选框随勾选数量在「全选 / 半选 / 未选」三态间同步。 （`src/views/exhibition/exhibitionCompany.vue#L218-L223`）
  2. 条件：仅在点击「全选」复选框时 → handleCheckAllChange(val) 在勾选时把 exhibitionCompanyShowList 的 id 全量写入 checkedCompanyShow，取消勾选时置空，并将 isIndeterminate 置 false。 → 结果：一键全选或清空待加入的企业展示集合。 （`src/views/exhibition/exhibitionCompany.vue#L225-L228`）

### 提交「加入展会」（`flow_join_submit`）
- **触发入口**：`加入展会（弹窗底部主按钮）` / `@click="joinSubmit"`（`src/views/exhibition/exhibitionCompany.vue#L79`）
- **前置条件**：checkedCompanyShow 非空（为空时提示「请选择企业加入展会！」并中断）
  1. 条件：无条件 → joinSubmit() 先把 checkedCompanyShow 用 join(',') 拼成逗号分隔的 companyShowIds 字符串，若为空则 $message.warning('请选择企业加入展会！') 并 return。 → 结果：未勾选任何企业时弹窗保持打开且不发请求；已勾选则继续提交。 （`src/views/exhibition/exhibitionCompany.vue#L230-L232`）
  2. 条件：无条件 → 以 {shId: this.$getShId(), exhibitionId: this.exhibitionId, companyShowIds} 调用 addCompanyShows 批量把企业展示加入本展会。（`callId`: exhibition__exhibitionCompany__c005__addCompanyShows） → 结果：按 res.errno 输出 success / warning 级 $message(res.errmsg)。 （`src/views/exhibition/exhibitionCompany.vue#L233-L238`）
  3. 条件：无条件（源码不判断 errno，成功失败都会执行） → 关闭弹窗（this.joinVis = false）并调用 getCompanyList() 重新拉取该展会的参展企业列表，刷新表格与企业数量。（`callId`: exhibition__exhibitionCompany__c002__getCompanyShows） → 结果：弹窗关闭，列表按最新数据刷新；即使提交失败也已关闭弹窗并以旧数据重新渲染。 （`src/views/exhibition/exhibitionCompany.vue#L239-L240`）

### 将企业移出展会（`flow_remove_company`）
- **触发入口**：`移出展会` / `@click="removeExhibition(row)"`（`src/views/exhibition/exhibitionCompany.vue#L38`）
- **前置条件**：弹出 $confirm 二次确认「您确定要将该企业移出展会吗？」，需点击确认才继续；行数据需带 companyShow.id（方法内 let { id } = row?.companyShow 取值）
  1. 条件：无条件 → 从 row?.companyShow 解构出企业展示 id，然后 await this.$confirm(...) 等待二次确认。 → 结果：确认后继续；取消则 await 抛出 reject 并中断，不会发起移出请求。 （`src/views/exhibition/exhibitionCompany.vue#L174-L177`）
  2. 条件：无条件 → 以 {companyShowId: id, exhibitionId: this.exhibitionId, shId: this.$getShId()} 调用 removeCompanyShow 解除该企业展示与本展会的关联。（`callId`: exhibition__exhibitionCompany__c003__removeCompanyShow） → 结果：按 res.errno 输出 success / warning 级 $message(res.errmsg)。 （`src/views/exhibition/exhibitionCompany.vue#L178-L184`）
  3. 条件：仅在 res.errno === 0 时 → 用 delUpdatePage({oldPage: this.page, data: this.list}) 调整页码（data.length <= 1 且 oldPage > 1 时减 1 页），再调用 getCompanyList() 重新拉取。（`callId`: exhibition__exhibitionCompany__c002__getCompanyShows） → 结果：列表刷新为移出后的数据；若移出的是本页最后一条且非首页则自动回退一页。 （`src/views/exhibition/exhibitionCompany.vue#L185-L188`, `src/common/mixins/commonMixins.js#L67-L73`）

### 进入企业展示编辑页（表格行「编辑」可用，弹窗企业名称点击失效）（`flow_show_company_edit`）
- **触发入口**：`表格操作列「编辑」按钮 / 弹窗内企业名称文本` / `@click="goUpdate(row)"（表格行）/ @click.stop="goUpdate(item)"（弹窗企业名称）`（`src/views/exhibition/exhibitionCompany.vue#L39`, `src/views/exhibition/exhibitionCompany.vue#L70-L72`）
- **前置条件**：表格行「编辑」按钮随每行渲染（列表有数据即可见）；弹窗内企业名称仅在「将企业加入展会」弹窗打开且 exhibitionCompanyShowList 非空时存在；两个入口传入的 row 结构不同：表格行来自 /admin/exhibition/getCompanyShows，含 companyShow 嵌套对象；弹窗 item 来自 /admin/companyShow/list，是企业展示扁平记录（id / companyName / thumbImg 直接挂在行上），没有 companyShow 属性
  1. 条件：无条件 → 两个入口都调用 goUpdate：函数内 let { id } = row?.companyShow 取企业展示 id，再 push 至 /new/companyShowDetail，id 为真时 query 传 {id}，否则传空对象。表格行带 companyShow 嵌套对象，可正常跳转；弹窗内 item 的 companyShow 为 undefined，解构直接抛 TypeError，push 不会执行。 → 结果：表格行「编辑」跳转企业展示详情编辑页维护该企业展示内容（该路由未启用 keep-alive，跳走后返回会重新 created，弹窗与勾选状态丢弃）；弹窗内企业名称点击不跳转，弹窗保持打开并在控制台打印 TypeError。 （`src/views/exhibition/exhibitionCompany.vue#L165-L171`, `src/views/exhibition/exhibitionCompany.vue#L66-L71`, `src/views/publish/companyShow/companyShow.vue#L32-L40`）

### 无企业展示时前往企业展示设置页（`flow_go_company_show_set`）
- **触发入口**：`请添加企业展示` / `@click="goCompanyShowSet"`（`src/views/exhibition/exhibitionCompany.vue#L57`）
- **前置条件**：仅在 exhibitionCompanyShowList 为空时该文案存在（v-if="!exhibitionCompanyShowList.length"）
  1. 条件：无条件 → goCompanyShowSet() 直接 this.$router.push({path: '/new/companyShow'})，跳转企业展示列表页去新建企业展示。 → 结果：离开当前页进入企业展示管理页，创建企业展示后需再次打开展会弹窗才能勾选加入。 （`src/views/exhibition/exhibitionCompany.vue#L136-L140`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/exhibition/exhibitionCompany.vue#L7`）
- **前置条件**：无守卫，始终可点击
  1. 条件：无条件 → 调用 mixin 的 returnBack()：先 this.$closeTagView() 关闭当前页签并标记需刷新，再 this.$router.go(-1) 回退上一页（通常回到展会列表 exhibition__exhibitionList）。 → 结果：当前页签被移除，浏览器历史回退一页。 （`src/common/mixin.js#L423-L426`, `src/common/index.js#L250-L260`）

### 参展企业列表分页与每页条数调整（`flow_pagination`）
- **触发入口**：`底部分页器（页码 / 每页条数下拉）` / `@current-change="getCompanyList" / @size-change="_search"`（`src/views/exhibition/exhibitionCompany.vue#L44-L46`）
- **前置条件**：/admin/exhibition/getCompanyShows 返回的 count 大于当前页容量
  1. 条件：仅在页码变化（current-change）时 → 直接调用 getCompanyList()，以新的 this.page 重新请求 /admin/exhibition/getCompanyShows。（`callId`: exhibition__exhibitionCompany__c002__getCompanyShows） → 结果：表格切换到目标页，企业数量同步刷新。 （`src/views/exhibition/exhibitionCompany.vue#L44-L46`, `src/views/exhibition/exhibitionCompany.vue#L143-L158`）
  2. 条件：仅在每页条数变化（size-change）时 → _search 为 debounce(…, 800) 包裹：800ms 内连续触发只执行最后一次，执行时先 this.page = 1 再调用 getCompanyList()。（`callId`: exhibition__exhibitionCompany__c002__getCompanyShows） → 结果：按新的 pageSize 回到第 1 页重新渲染，避免条数变更多次触发连续请求。 （`src/views/exhibition/exhibitionCompany.vue#L160-L163`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `exhibition__exhibitionCompany__c001__exhibitionDetail` | 初始化/加载 | `GET /admin/exhibition/detail` | `3c1fa7665536a149a9a8d719a0cacb2530cc11cfbe6399126067f32f33d4d637` | if (!this.exhibitionId) return; | `src/views/exhibition/exhibitionCompany.vue#L130` |
| `exhibition__exhibitionCompany__c002__getCompanyShows` | getCompanyList | `POST /admin/exhibition/getCompanyShows` | `7dcd28c3fc4d6b020153307e08810f4be9575a7b96340148f03a4b3e06e89113` | if (!this.exhibitionId) return; | `src/views/exhibition/exhibitionCompany.vue#L151` |
| `exhibition__exhibitionCompany__c003__removeCompanyShow` | 移出展会 | `POST /admin/exhibition/removeCompanyShow` | `9acd288fd6ee4020c0967ccf5f045de0bba60707dae8f505c8aeb7075ce2871d` | - | `src/views/exhibition/exhibitionCompany.vue#L178-L182` |
| `exhibition__exhibitionCompany__c004__getCompantShowList` | getExhibitionCompanyShowList | `GET /admin/companyShow/list` | `71e6d1cb125685e6c7d3ecd900511dee8737f5db46e309d3d9bffaf6366a4ac9` | - | `src/views/exhibition/exhibitionCompany.vue#L208-L212` |
| `exhibition__exhibitionCompany__c005__addCompanyShows` | 加入展会 | `POST /admin/exhibition/addCompanyShows` | `4430f620f989f9cdf2db90c788a146224c6c38881c33e4747905fb30e938be22` | if(!companyShowIds) return this.$message.warning("请选择企业加入展会！") | `src/views/exhibition/exhibitionCompany.vue#L233-L237` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `exhibition__exhibitionCompany__c001__exhibitionDetail` | `data.title` | `title` | 是 | - | `src/views/exhibition/exhibitionCompany.vue#L133` |
| `exhibition__exhibitionCompany__c002__getCompanyShows` | `data.list` | `list` | 是 | - | `src/views/exhibition/exhibitionCompany.vue#L154` |
| `exhibition__exhibitionCompany__c002__getCompanyShows` | `data.count` | `count` | 是 | - | `src/views/exhibition/exhibitionCompany.vue#L156` |
| `exhibition__exhibitionCompany__c004__getCompantShowList` | `data.list` | `list` | 是 | - | `src/views/exhibition/exhibitionCompany.vue#L214` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `new__companyShow`（参数：无，`src/views/exhibition/exhibitionCompany.vue#L137-L139`）
  - `push` → `new__companyShowDetail`（参数：无，`src/views/exhibition/exhibitionCompany.vue#L167-L170`）

## 七、副作用与异常边界

- **[route_navigation]** `new__companyShowDetail (/new/companyShowDetail)`：表格行「编辑」调用 goUpdate(row) 可 push 至 /new/companyShowDetail 并携带 query.id；弹窗内点击企业名称调用 goUpdate(item)，因 item 是 /admin/companyShow/list 的扁平企业展示记录、没有 companyShow 嵌套字段，解构抛 TypeError，实际不跳转。（`src/views/exhibition/exhibitionCompany.vue#L39`, `src/views/exhibition/exhibitionCompany.vue#L70-L72`, `src/views/exhibition/exhibitionCompany.vue#L165-L171`, `src/views/publish/companyShow/companyShow.vue#L32-L40`）
- **[route_navigation]** `new__companyShow (/new/companyShow)`：弹窗内企业展示为空时点击「请添加企业展示」调用 goCompanyShowSet，push 至企业展示列表页。（`src/views/exhibition/exhibitionCompany.vue#L57`, `src/views/exhibition/exhibitionCompany.vue#L136-L140`）
- **[route_navigation]** `返回（$router.go(-1)，回到 exhibition__exhibitionList）`：页头「返回」调用 mixin returnBack，先 $closeTagView() 再 $router.go(-1) 回退上一页。（`src/views/exhibition/exhibitionCompany.vue#L7`, `src/common/mixin.js#L423-L426`）
- **[vuex_write]** `Vuex:tagsView / SET_NEED_REFRESH`：returnBack 内部的 $closeTagView 会 commit('SET_NEED_REFRESH', true) 并 dispatch('delVisitedViews') 移除当前页签缓存。（`src/common/index.js#L250-L260`, `src/common/mixin.js#L423-L426`）
- **[api_mutation]** `/admin/exhibition/addCompanyShows`：弹窗「加入展会」把勾选的企业展示 ID 以逗号串 companyShowIds 批量挂到当前展会，成功后关闭弹窗并刷新列表。（`src/views/exhibition/exhibitionCompany.vue#L230-L241`）
- **[api_mutation]** `/admin/exhibition/removeCompanyShow`：行内「移出展会」在二次确认后解除该企业展示与展会的关联（companyShowId + exhibitionId + shId）。（`src/views/exhibition/exhibitionCompany.vue#L174-L189`）

- **边界/异常**：进入页面时 $route.query.id 为空（如直接从左侧菜单进入） → this.exhibitionId 为 undefined，getDetail 与 getCompanyList 首行即 return，页头「当前展会：」为空、企业数量为 0、表格无数据；「加入展会」弹窗仍可打开，但 joinSubmit 提交的 exhibitionId 为 undefined。（`src/views/exhibition/exhibitionCompany.vue#L120-L125`, `src/views/exhibition/exhibitionCompany.vue#L129`, `src/views/exhibition/exhibitionCompany.vue#L144`）
- **边界/异常**：/admin/exhibition/detail 返回 res.errno !== 0 → 仅 $message.warning(res.errmsg)，this.title 保持空字符串，不阻断企业列表请求。（`src/views/exhibition/exhibitionCompany.vue#L130-L133`）
- **边界/异常**：/admin/companyShow/list 返回的企业展示为空（或请求失败） → 弹窗内隐藏「全选」复选框、改为渲染「请添加企业展示」可点击文案引导跳转 /new/companyShow；el-checkbox-group 仍渲染但列表为空，没有可勾选条目。（`src/views/exhibition/exhibitionCompany.vue#L57`, `src/views/exhibition/exhibitionCompany.vue#L213-L214`）
- **边界/异常**：「加入展会」提交时 checkedCompanyShow 为空 → joinSubmit 提前 $message.warning('请选择企业加入展会！') 并 return，不发 /admin/exhibition/addCompanyShows，弹窗保持打开。（`src/views/exhibition/exhibitionCompany.vue#L231-L232`）
- **边界/异常**：「加入展会」提交后 /admin/exhibition/addCompanyShows 返回 res.errno !== 0 → 源码不判断 errno：仍执行 this.joinVis = false 关闭弹窗并调用 getCompanyList() 刷新，只通过 $message.warning(res.errmsg) 提示失败信息。（`src/views/exhibition/exhibitionCompany.vue#L238-L240`）
- **边界/异常**：在「移出展会」二次确认中点击取消 → $confirm 返回 rejected Promise，async removeExhibition 在 await 处中断，不发 /admin/exhibition/removeCompanyShow，列表不变；removeExhibition 内无 try/catch，该取消 rejection 未被捕获（控制台出现 unhandled rejection）。（`src/views/exhibition/exhibitionCompany.vue#L174-L178`）
- **边界/异常**：行数据缺少 companyShow 嵌套对象（弹窗内企业展示项，或后端未返回 companyShow 的表格行） → goUpdate 与 removeExhibition 首行都执行 let { id } = row?.companyShow，解构 undefined 会抛 TypeError：goUpdate 不跳转、removeExhibition 不弹确认也不发请求。弹窗内企业名称点击正属此类（/admin/companyShow/list 返回扁平记录，id/companyName/thumbImg 直接挂在行上），而表格行来自 /admin/exhibition/getCompanyShows、带 companyShow 对象，行内「编辑」与「移出展会」不受影响。（`src/views/exhibition/exhibitionCompany.vue#L166`, `src/views/exhibition/exhibitionCompany.vue#L175`, `src/views/exhibition/exhibitionCompany.vue#L66-L71`, `src/views/publish/companyShow/companyShow.vue#L32-L40`）
- **边界/异常**：快速连续调整每页条数 → _search 为 debounce 800ms 包裹，期间的多次 size-change 只执行最后一次，不会产生并发分页请求。（`src/views/exhibition/exhibitionCompany.vue#L160-L163`）
- **边界/异常**：「加入展会」或「移出展会」的请求本身失败（网络异常 / HTTP 非 2xx，axios 响应拦截器先 ELEMENT.Message 报错再 reject） → axios 响应拦截器先弹出「后台不能连接，请检查网络或联系协会易系统管理员」错误提示，然后 reject；await addCompanyShows / await removeCompanyShow 抛出的 rejection 在 joinSubmit / removeExhibition 内均未被捕获：joinSubmit 后续 this.joinVis = false 与 getCompanyList()、removeExhibition 后续页码调整与 getCompanyList() 都不执行，弹窗/列表保持原状，控制台出现 unhandled rejection（业务 errno !== 0 的响应是 resolve，才走前面的提示与刷新分支）。（`src/views/exhibition/exhibitionCompany.vue#L233-L241`, `src/views/exhibition/exhibitionCompany.vue#L177-L188`, `src/plugins/axios.js#L177-L195`）
- **边界/异常**：首屏两个初始化请求（GET /admin/exhibition/detail、POST /admin/exhibition/getCompanyShows）请求本身失败（网络异常 / HTTP 非 2xx） → axios 响应拦截器先弹出「后台不能连接，请检查网络或联系协会易系统管理员」错误提示，然后 reject；getDetail 是 async 方法、getCompanyList 用 .then 且未配 .catch，created 对两者都不 await 也不捕获，两个 rejection 均未处理（控制台出现 unhandled rejection），页头标题为空、列表与「企业数量」保持初始空值。（`src/views/exhibition/exhibitionCompany.vue#L120-L125`, `src/views/exhibition/exhibitionCompany.vue#L128-L134`, `src/views/exhibition/exhibitionCompany.vue#L143-L158`, `src/plugins/axios.js#L177-L195`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：this.exhibitionId 未在 data() 中声明，而是在 created 中直接赋值，因此不参与 Vue 响应式；其取值完全依赖进入时的 $route.query.id，页面内部无任何回写或路由监听。（`src/views/exhibition/exhibitionCompany.vue#L100-L118`, `src/views/exhibition/exhibitionCompany.vue#L120-L125`）
- **[other]**（`refId=None`）：弹窗企业展示列表固定以 page: 1、size: 1000 一次性拉取（源码硬编码），若协会企业展示超过 1000 条，超出部分不会出现在勾选列表中（本页无分页或搜索能力弥补）。（`src/views/exhibition/exhibitionCompany.vue#L207-L215`）
