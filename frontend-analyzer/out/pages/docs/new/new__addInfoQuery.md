# `/new/addInfoQuery` — 信息发布 > 编辑信息查询

- **`pageId`**：`new__addInfoQuery` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/infoQuery/addInfoQuery.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L740-L747`

## 一、页面概览

「编辑信息查询」页（/new/addInfoQuery，左侧导航「信息发布 -> 编辑信息查询」）是信息查询条目的新增表单：仅「标题」（表单 class="required" 标必填，实际校验在提交时）与「备注」两个输入框，外加「保存」「返 回」两个按钮，无列表、无弹窗、无共享组件。菜单显隐由 permission.js 按后端 res.path 动态重算，路由不按菜单路径拦截 URL 直达。核心操作 confirmAddInfoQuery 校验标题非空后以 createInfoQuery 请求 POST /admin/infoApp/infoQuery/create 写入当前协会（$getShId()）并提示结果，errno === 0 时 $closeTagView() 关闭页签并 $router.go(-1) 返回上一页。页面还保留一条按 ?id= 调 GET /admin/cert/templateDetail 的详情回填分支，但它依赖的 certForm / type / certEdit 在本组件与所用 mixin 中均未声明，运行时不可达。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「信息发布 -> 编辑信息查询」进入 /new/addInfoQuery；仓库内唯一入站跳转来自信息查询列表页（src/views/infoQuery/infoQueryList.vue）顶部「添加信息查询模板」按钮的 `this.$router.push('/new/addInfoQuery')`，不带任何 query 参数；保存成功或点「返 回」都以 $router.go(-1) 回到来源页。
- **URL 参数**：id：created 中读取 `this.$route.query.id`，但仓库内唯一入站跳转（infoQueryList#addInfoQuery）不携带该参数，实际无来源传 id；且读取目标 certForm 未声明（运行时抛错），见边界说明

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/addInfoQuery`） · 静态隐藏：`False`
- 静态路由未声明隐藏（meta 仅含 title「编辑信息查询」，无 meta.hidden、无 meta.adminPerm），也不在 permission.js 的硬编码隐藏名单内
- 运行时由 permission.js 第 42–44 行按后端返回的 res.path 重算 child.meta.hidden：后端返回 /new/addInfoQuery 时显示该菜单，未返回时隐藏；该计算只作用于左侧导航展示

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 免登录白名单内，进入前须通过登录态校验（缺少 shId / adminId / Authorization 时 beforeEach 重定向至 /login）
- 登录后动态路由全量 router.addRoutes 注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截，本路由无 meta.adminPerm，不按后端菜单路径拦截 URL 直达
- 无 proRouter 物理裁剪等注册门槛，已登录用户可直接以 /new/addInfoQuery 直达

### 2.3 页内控件门控（`uiElementGuards`）
- 「标题」表单项仅以 class="required" 呈现必填星号，无 el-form rules；真正的非空校验在 confirmAddInfoQuery 首行 `if(!this.infoQueryForm.title)`
- 「备注」表单项无必填样式，可为空提交
- 两个输入框均 v-model.trim 到 infoQueryForm.title / infoQueryForm.note，首尾空白会被自动裁剪
- 「保存」与「返 回」按钮无 v-if / :disabled 守卫，进入页面即可点击
- 表单容器固定 class="x-w-400px"，表单项 style="max-width: 400px"，无其它条件渲染区块

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：2 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 2 条后端路由（POST /admin/infoApp/infoQuery/create 属 xhy-info-service、GET /admin/cert/templateDetail 属 xhy-api），均需经 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 自动注入 shId / branchId 与 MD5 签名（sign、signTimeStamp）及 X-CONSOLE-VERSION 头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 执行 `this.certForm.id = this.$route.query.id`，把路由 query 中的 id 写入 this.certForm.id（本组件 data 只声明了 infoQueryForm，所引入的 src/common/mixin.js 也没有 certForm，因此该赋值在运行时抛 TypeError，详见边界说明）。；结果：源码意图是取得待编辑对象 ID；实际因 certForm 未声明，created 在此中断，后续判断不执行。 （证据：`src/views/infoQuery/addInfoQuery.vue#L29-L42`, `src/views/infoQuery/addInfoQuery.vue#L23-L28`）
2. **[created]** 条件：仅在 this.certForm.id 为真（URL 携带 ?id=）时调用 getDetail()；因上一步抛错，该分支运行时不可达，此处按源码静态调用点记录 → getDetail 组装 {shId: this.$getShId(), id: this.certForm.id}，并执行 `if (this.type !== -1) params.type = this.type;`（this.type 未声明，undefined !== -1 恒成立，故 params.type 被赋为 undefined）；随后 certTempDetail(params) 请求 /admin/cert/templateDetail，errno !== 0 时仅告警返回，成功则调用 this.certEdit(res.data) 回填。（覆盖 `callId`: new__addInfoQuery__c002__certTempDetail）；结果：源码意图是回填已有信息查询内容；实际因 certForm / certEdit 未声明不可达，页面仅表现为新增。 （证据：`src/views/infoQuery/addInfoQuery.vue#L41`, `src/views/infoQuery/addInfoQuery.vue#L61-L72`）

## 四、用户核心交互流

### 保存信息查询条目（`flow_save_info_query`）
- **触发入口**：`保存` / `@click="confirmAddInfoQuery"`（`src/views/infoQuery/addInfoQuery.vue#L17`）
- **前置条件**：infoQueryForm.title 非空（为空仅提示「请输入信息查询的标题！」且不发包）
  1. 条件：仅在标题非空时继续 → 校验 `if(!this.infoQueryForm.title) return this.$message.warning('请输入信息查询的标题！')`；通过后组装 params = {title, note, shId: this.$getShId()}（note 允许为空字符串）。 → 结果：标题缺失则中断；否则得到带当前协会 shId 的提交参数。 （`src/views/infoQuery/addInfoQuery.vue#L45-L51`）
  2. 条件：无条件 → 调用 createInfoQuery(params) 请求 POST /admin/infoApp/infoQuery/create（application/json），回调中按 `res.errno === 0 ? 'success' : 'warning'` 提示 res.errmsg。（`callId`: new__addInfoQuery__c001__createInfoQuery） → 结果：信息查询条目写入当前协会（shId 由 $getShId() 取，Axios 另有公共参数注入）。 （`src/views/infoQuery/addInfoQuery.vue#L52-L53`, `src/api/infoQuery.js#L4-L6`）
  3. 条件：仅在 res.errno === 0 时 → 先 `this.$closeTagView()` 关闭当前页签，再 `this.$router.go(-1)` 返回上一页。 → 结果：保存成功后离开本页返回来源页（通常为信息查询列表 /new/infoQueryList）。 （`src/views/infoQuery/addInfoQuery.vue#L54-L57`, `src/common/index.js#L250-L260`）

### 返回上一页（放弃填写）（`flow_return_back`）
- **触发入口**：`返 回` / `@click="returnBack()"`（`src/views/infoQuery/addInfoQuery.vue#L16`）
  1. 条件：无条件 → 调用 src/common/mixin.js 提供的 returnBack()（本组件未重写该方法）：先 $closeTagView() 关闭当前页签，再 this.$router.go(-1) 返回上一页。 → 结果：当前页签关闭并回退到来源页，未保存内容不保留。 （`src/views/infoQuery/addInfoQuery.vue#L16`, `src/common/mixin.js#L422-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `new__addInfoQuery__c001__createInfoQuery` | 保存 | `POST /admin/infoApp/infoQuery/create` | `01ee47688686b44250d1f86ad303e487e4cfa56d420265941782d9f5f14b97ce` | if(!this.infoQueryForm.title) return this.$message.warning('请输入信息查询的标题！'); | `src/views/infoQuery/addInfoQuery.vue#L52` |
| `new__addInfoQuery__c002__certTempDetail` | 初始化/加载 | `GET /admin/cert/templateDetail` | `908cc66cd372b93ec0c049d741f545149423a9d47da3dd58bd76664c63a5b59d` | - | `src/views/infoQuery/addInfoQuery.vue#L68` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/infoQuery/addInfoQuery.vue#L56`）

## 七、副作用与异常边界

- **[vuex_write]** `Vuex:tagsView/SET_NEED_REFRESH`：保存成功或点「返 回」时经 $closeTagView() 从 tagsView.visitedViews 移除当前路由页签：commit SET_NEED_REFRESH=true 并 dispatch delVisitedViews，页签随即关闭。（`src/views/infoQuery/addInfoQuery.vue#L55`, `src/common/index.js#L250-L260`, `src/common/mixin.js#L422-L426`）
- **[route_navigation]** `router.go(-1)`：两处跳转均无目标路由：保存成功的 `this.$router.go(-1)` 与「返 回」按钮经 returnBack 触发的 `this.$router.go(-1)`，都是返回上一页、不携带 query。（`src/views/infoQuery/addInfoQuery.vue#L56`, `src/common/mixin.js#L425`）

- **边界/异常**：created 首行执行 `this.certForm.id = this.$route.query.id`，但 this.certForm 在 data()（仅 infoQueryForm）与 src/common/mixin.js 中均未声明 → 运行时抛 TypeError（对 undefined 赋值），created 中断，`if (this.certForm.id) this.getDetail()` 不可达；因此按 ?id= 的详情回填分支（GET /admin/cert/templateDetail）属无入口死代码，页面事实上一层是纯新增页。（`src/views/infoQuery/addInfoQuery.vue#L29-L42`, `src/views/infoQuery/addInfoQuery.vue#L23-L28`）
- **边界/异常**：即便 getDetail 被触达，this.type 与 this.certEdit 同样未在组件或 mixin 中定义 → `if (this.type !== -1)` 恒成立导致 params.type 被显式赋为 undefined 一并提交；请求成功后的 `this.certEdit(res.data)` 还会抛 TypeError，回填逻辑无法完成。（`src/views/infoQuery/addInfoQuery.vue#L66`, `src/views/infoQuery/addInfoQuery.vue#L71`）
- **边界/异常**：标题（infoQueryForm.title）为空时点「保存」 → 提示「请输入信息查询的标题！」并 return，不调用 createInfoQuery、不发任何请求、不关闭页签。（`src/views/infoQuery/addInfoQuery.vue#L46`）
- **边界/异常**：备注（infoQueryForm.note）为空 → 不阻断保存：note 以空字符串随 params 提交（后端按可选字段处理）。（`src/views/infoQuery/addInfoQuery.vue#L47-L51`）
- **边界/异常**：createInfoQuery 返回 errno !== 0 → 仅以 warning 提示 res.errmsg，不关闭页签也不返回（跳转被 `if (res.errno === 0)` 保护），用户可修改后重试。（`src/views/infoQuery/addInfoQuery.vue#L52-L58`）
- **边界/异常**：createInfoQuery 请求在网络 / HTTP 层失败（全局 axios 响应拦截器先弹「后台不能连接，请检查网络或联系协会易系统管理员」并 reject） → confirmAddInfoQuery 只有 .then 无 .catch，业务回调不执行：不提示 errno 文案、不 $closeTagView、不 $router.go(-1)，停留在本页并冒泡为未捕获的 Promise rejection。（`src/views/infoQuery/addInfoQuery.vue#L52-L58`, `src/plugins/axios.js#L189-L194`）

## 八、待核实项与不确定性

- **[other]**（`refId=None`）：本组件疑似由证书模板编辑页复制而来：certForm、type、certEdit 三个标识在本组件与所用 mixin 中均无定义，契约仍按静态调用点收录了 /admin/cert/templateDetail，本文如实标注该调用在运行时不可达、不豁免其覆盖。（`src/views/infoQuery/addInfoQuery.vue#L38-L42`, `src/views/infoQuery/addInfoQuery.vue#L61-L72`）
