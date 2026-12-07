# `/new/allChamberNews` — 信息发布 > 友商动态

- **`pageId`**：`new__allChamberNews` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/publish/news/allChamberNews.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L420-L428`

## 一、页面概览

「友商动态」页（/new/allChamberNews）位于「信息发布 -> 友商动态」，用于浏览其他协会最近发布的文章，并把看中的文章「引用」到本协会指定栏目（可选仅引用或引用并上线）。左侧菜单显隐由后端 res.path 动态重算，但不限制已登录管理员通过 URL 直达，本路由无 meta.adminPerm 级别限制。初始化在 created 中按源码顺序同步发起 /admin/infoApp/article/recentNews（列表）与 /admin/infoApp/category/categoryList（引用栏目树），交互侧另有 /admin/chamber/chamberList（协会远程搜索）、/admin/infoApp/article/{id}/detail（预览）与 /admin/infoApp/article/copyNews（引用落库）。页面不引用共享组件，业务代码不写 Vuex（仅用 mapGetters 读取 chamberName），唯一跨页行为是「返 回」按钮的 $closeTagView()（commit SET_NEED_REFRESH、dispatch delVisitedViews 关闭标签页）+ router.go(-1)。

## 二、四层权限与入口约束

- **访问入口**：主要入口为「新闻动态」列表页 src/views/publish/news/newsEvents.vue 顶部「更多功能」下拉中的「友商动态」项（L42，带 v-if="!branchIdMixin"，分会身份不展示）→ moreFunClick 的 case 4（#L1096-L1098）→ copyNew()（#L1565-L1569）：router.push({path: '/new/allChamberNews'})，不携带任何 query；后端 res.path 返回该路径时左侧「信息发布 -> 友商动态」菜单亦可直达；已登录管理员还可直接在地址栏输入 /new/allChamberNews。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/allChamberNews`） · 静态隐藏：`True`
- 静态路由 src/router/index.js#L420-L428 为该子路由声明 meta.hidden: true 的静态隐藏标记，但未配置 meta.adminPerm，也不在 permission.js 的任何硬编码隐藏名单内
- 运行时 permission.js#L42-L44 对无 meta.adminPerm 的子路由执行 child.meta.hidden = !checkPathExistence(role, 父级 path, menuPath)：后端 res.path 返回 /new/allChamberNews 时左侧「信息发布 -> 友商动态」菜单显示，未返回时隐藏
- 上述重算只决定左侧导航是否出现该条目，不参与路由注册与 URL 直达判定

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由 isWhiteList: false，不在 whiteList 内；permission.js#L160-L167 在缺少 shId / adminId / Authorization 任一凭据时执行 next({path: '/login', query}) 跳转登录页
- 通过登录态后 loadChamberRoutes 动态路由全量 addRoutes 注册，beforeEach 仅按登录态与 to.matched[].meta.adminPerm 拦截；本路由无 meta.adminPerm 且无 proRouter 物理裁剪，因此不以后端菜单路径作为 URL 直达的拦截条件

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部左侧展示「动态：{{ total }}」，右侧为标题搜索输入框（v-model="title"、clearable、maxlength="100"、@input="handleSizeChange"）与常显的「返 回」按钮
- 协会筛选 el-select 为远程搜索（remote / filterable / reserve-keyword、:remote-method="querySearchAsync"、:placeholder="`输入协会名搜索协会筛选`"、@change="handleChange"），选项来自 chamberList（:key="item.shId"、:label="item.chamberName"、:value="item.shId"）
- 表格列为序号（scope.$index + 1 + (page - 1) * size）/ 标题配图（仅 scope.row.thumbImg 为真时以 cosW(100) 渲染）/ 所属协会 / 标题 / 发布时间 / 操作；模板中的「栏目」列已被注释（L36）
- 操作列「预览」「引用」两个 text 按钮常显、无 v-if 守卫，行 id 为空时在方法内部提前 return
- 「引用」弹窗 copyVis 标题为「您确定要引用此文到本协会吗？」，栏目使用 el-cascader 多选（:props = {value: 'id', label: 'categoryName', children: 'list', multiple: true, checkStrictly: true}），底部「确定引用」「引用并上线」带 v-prevent-re-click 防重复点击，「取 消」只关闭弹窗
- 「预览」弹窗由 v-if="previewVis" 与 :visible.sync="previewVis" 双重控制，正文用 v-cdn-html="html" 渲染

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联 5 条已匹配后端契约的接口：/admin/infoApp/article/recentNews、/admin/infoApp/category/categoryList、/admin/infoApp/article/{*}/detail（契约模板路径）、/admin/infoApp/article/copyNews 属 xhy-info-service，/admin/chamber/chamberList 属 xhy-api；均需经 Spring Security AuthenticationFilter + TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装自动注入 shId / branchId，并附加 MD5 sign/signTimeStamp 与 X-CONSOLE-VERSION 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 首行调用 this.recentNews()：组装 {title: this.title（初始 ''）, page: 1, size: 10, shId: this.$getShId()}，仅当 this.otherShId 为真时追加 params.otherShId，发起 GET /admin/infoApp/article/recentNews。（覆盖 `callId`: new__allChamberNews__c004__recentNews）；结果：res.errno !== 0 时 this.$message.warning(res.errmsg) 并中断；否则 res = res.data || {}，this.total = res.total || 0、this.list = res.list || []，表格渲染友商文章列表。 （证据：`src/views/publish/news/allChamberNews.vue#L135-L138`, `src/views/publish/news/allChamberNews.vue#L189-L205`）
2. **[created]** 条件：无条件（与 order 1 的 recentNews 按源码顺序同步发起、无 await 阻塞、异步并发完成） → 紧接着 created 第二行调用 this.getCategoryOptions()：以 {shId: this.$getShId()} 发起 GET /admin/infoApp/category/categoryList，填充「引用到栏目」级联选项 categoryOptions。（覆盖 `callId`: new__allChamberNews__c001__newsCategoryList）；结果：res.errno !== 0 时 warning 提示并中断；否则 this.categoryOptions = res.data || []，作为 copyVis 弹窗 el-cascader 的栏目树数据。 （证据：`src/views/publish/news/allChamberNews.vue#L135-L138`, `src/views/publish/news/allChamberNews.vue#L141-L149`）

## 四、用户核心交互流

### 远程搜索协会名以筛选友商动态（`flow_remote_search_chamber`）
- **触发入口**：`el-select（placeholder: 输入协会名搜索协会筛选）` / `:remote-method="querySearchAsync"`（`src/views/publish/news/allChamberNews.vue#L7-L13`）
- **前置条件**：在下拉中输入关键词触发 remote-method；关键词 trim() 后非空（方法内每次都先清空 chamberList，再 if (!queryString.trim()) return）
  1. 条件：仅在 queryString.trim() 为真时发包 → querySearchAsync(queryString) 先执行 this.chamberList = []，再判断 if (!queryString.trim()) return；非空时组装 {shId: this.$getShId(), chamberName: queryString} 发起 GET /admin/chamber/chamberList。（`callId`: new__allChamberNews__c005__getChamberList） → 结果：this.chamberList = res.data || [] 回填下拉选项；errno !== 0 时 warning 提示且下拉保持为空。 （`src/views/publish/news/allChamberNews.vue#L216-L229`）

### 按所选协会过滤动态列表（`flow_filter_by_chamber`）
- **触发入口**：`协会筛选下拉（选中/清空后）` / `@change="handleChange"`（`src/views/publish/news/allChamberNews.vue#L7-L13`）
- **前置条件**：已在下拉中选中某个协会或点击 clearable 清空（v-model="otherShId" 变化）
  1. 条件：无条件 → handleChange() 将 this.page 重置为 1 后调用 recentNews()；recentNews 在 this.otherShId 为真时追加 params.otherShId，向 GET /admin/infoApp/article/recentNews 提交 {title, page, size, shId, otherShId}。（`callId`: new__allChamberNews__c004__recentNews） → 结果：按所选协会过滤后的 total 与 list 刷新；清空筛选（otherShId 为空）时该参数不再提交给后端。 （`src/views/publish/news/allChamberNews.vue#L231-L234`, `src/views/publish/news/allChamberNews.vue#L189-L197`）

### 按文章标题实时搜索（`flow_search_by_title`）
- **触发入口**：`标题搜索输入框（请输入文章标题搜索）` / `@input="handleSizeChange"`（`src/views/publish/news/allChamberNews.vue#L17-L18`）
- **前置条件**：输入框内容发生变化（每次 input 即触发，方法本身无防抖）
  1. 条件：无条件 → handleSizeChange() 先把 this.page 置 1，再调用 recentNews()，把 this.title 作为 title 参数一并提交给 GET /admin/infoApp/article/recentNews。（`callId`: new__allChamberNews__c004__recentNews） → 结果：列表按标题关键词刷新并回到第 1 页；由于没有防抖，每次按键都会发出一次请求。 （`src/views/publish/news/allChamberNews.vue#L211-L214`, `src/views/publish/news/allChamberNews.vue#L189-L196`）

### 分页与每页条数切换（`flow_pagination`）
- **触发入口**：`分页条（layout: total, sizes, prev, pager, next）` / `@current-change="handleCurrentChange" / @size-change="handleSizeChange"`（`src/views/publish/news/allChamberNews.vue#L49-L52`）
- **前置条件**：首次列表请求已返回，this.total 大于当前 size
  1. 条件：点击页码（current-change） → handleCurrentChange() 直接调用 recentNews()，按 :current-page.sync 同步后的 this.page 重新请求 GET /admin/infoApp/article/recentNews。（`callId`: new__allChamberNews__c004__recentNews） → 结果：list 与 total 按新页码刷新，序号列按 scope.$index + 1 + (page - 1) * size 重新计算。 （`src/views/publish/news/allChamberNews.vue#L207-L209`, `src/views/publish/news/allChamberNews.vue#L24-L28`）
  2. 条件：切换每页条数（size-change） → handleSizeChange() 把 this.page 置回 1（同时 :page-size.sync 已更新 this.size），再调用 recentNews() 重新请求列表。（`callId`: new__allChamberNews__c004__recentNews） → 结果：列表回到第 1 页并按新的 size 展示，total 不变。 （`src/views/publish/news/allChamberNews.vue#L211-L214`, `src/views/publish/news/allChamberNews.vue#L49-L52`）

### 预览友商文章的手机端样式（`flow_preview_article`）
- **触发入口**：`预览` / `@click="preview(scope.row)"`（`src/views/publish/news/allChamberNews.vue#L43`）
- **前置条件**：row.id 非空（方法首行 if (!row.id) return 拦截）
  1. 条件：无条件 → preview(row) 调用 getNewDetail({}, row.id)，由 src/api/new.js 内 `/infoApp/article/${id}/detail` 模板拼成 GET /admin/infoApp/article/{row.id}/detail，不额外传查询参数。（`callId`: new__allChamberNews__c002__getNewDetail） → 结果：errno !== 0 时 warning 提示并中断；否则 res = res.data || {}，置 previewVis = true，html = res.contentUrl || res.article || ''，prePublistTime = res.publishTime、currentTitle = res.title，弹窗内以 v-cdn-html 渲染正文；头部 {{ chamberName }} 取自 Vuex getter，是当前登录协会名而非被预览文章的所属协会。 （`src/views/publish/news/allChamberNews.vue#L151-L161`, `src/views/publish/news/allChamberNews.vue#L76-L90`）

### 引用友商文章到本协会栏目（`flow_copy_article`）
- **触发入口**：`引用` / `@click="copy(scope.row)"`（`src/views/publish/news/allChamberNews.vue#L44`）
- **前置条件**：row.id 非空（方法首行 if (!row.id) return 拦截）；弹窗内至少选择一个引用栏目（否则提交时提示「请选择引用栏目！」）
  1. 条件：无条件 → copy(row) 记录 this.articleId = row.id、this.currentTitle = row.title，并置 copyVis = true 打开「您确定要引用此文到本协会吗？」弹窗，栏目选择使用 el-cascader 多选（multiple: true、checkStrictly: true，选项来自 categoryOptions）。 → 结果：弹窗展示被引用文章标题与栏目树，此时尚未产生任何写请求。 （`src/views/publish/news/allChamberNews.vue#L163-L169`, `src/views/publish/news/allChamberNews.vue#L54-L74`）
  2. 条件：「确定引用」传 publishStatus = 0，「引用并上线」传 publishStatus = 1 → submitCopy(publishStatus) 先 if (!this.articleId) return，再 if (!this.categorySnOptions.length) return this.$message.warning('请选择引用栏目！')；校验通过后组装 {shId: this.$getShId(), articleId: this.articleId, categoryIds: this.categorySnOptions.map(v => v.at(-1)).join(','), publishStatus} 发起 POST /admin/infoApp/article/copyNews。（`callId`: new__allChamberNews__c003__copyNews） → 结果：按 res.errno === 0 选择 success / warning 提示 res.errmsg；成功时 copyVis = false 关闭弹窗，但没有调用 recentNews 刷新当前「友商动态」列表（引用落库到本协会栏目）。 （`src/views/publish/news/allChamberNews.vue#L171-L187`, `src/views/publish/news/allChamberNews.vue#L69-L73`）

### 关闭标签页并返回上一页（`flow_return_back`）
- **触发入口**：`返 回` / `@click="returnBack()"`（`src/views/publish/news/allChamberNews.vue#L19`）
- **前置条件**：无（按钮常显）
  1. 条件：无条件 → returnBack() 先执行 this.$closeTagView() 关闭当前「友商动态」标签页，再执行 this.$router.go(-1) 返回上一页（通常回到文章列表页 newsEvents）。 → 结果：当前标签页被移除且历史回退一级，不发起任何后端请求。 （`src/views/publish/news/allChamberNews.vue#L236-L239`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `new__allChamberNews__c001__newsCategoryList` | getCategoryOptions | `GET /admin/infoApp/category/categoryList` | `ccf783395dc51fb1808de0d85041086b85fe6b8c15f8f66695d149002b4ee1a4` | - | `src/views/publish/news/allChamberNews.vue#L145` |
| `new__allChamberNews__c002__getNewDetail` | 预览 | `GET /admin/infoApp/article/{*}/detail` | `9c3393b11c449d415eecf5403c88a90775444103f0492680fc99141dc23d96c1` | if (!row.id) return; | `src/views/publish/news/allChamberNews.vue#L153` |
| `new__allChamberNews__c003__copyNews` | 确定引用 | `POST /admin/infoApp/article/copyNews` | `4f0932b17f95d6f306ee9483b90fcde4ae2e968a927ae1081074e0edab1c7b9e` | if (!this.articleId) return; ; if (!this.categorySnOptions.length) return this.$message.warning('请选择引用栏目！') | `src/views/publish/news/allChamberNews.vue#L183` |
| `new__allChamberNews__c004__recentNews` | recentNews | `GET /admin/infoApp/article/recentNews` | `592e86b9ecdc8f41b45063ffe15ee2d729e72cc991246f229aec56444b73dc79` | - | `src/views/publish/news/allChamberNews.vue#L199` |
| `new__allChamberNews__c005__getChamberList` | querySearchAsync | `GET /admin/chamber/chamberList` | `3ace23f386ac87f525a675b859221e5d123c6d5439ab3ed901688444b6fc64e0` | if (!queryString.trim()) return; | `src/views/publish/news/allChamberNews.vue#L225` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `new__allChamberNews__c002__getNewDetail` | `data.contentUrl` | `contentUrl` | 是 | - | `src/views/publish/news/allChamberNews.vue#L157` |
| `new__allChamberNews__c002__getNewDetail` | `data.article` | `article` | 是 | - | `src/views/publish/news/allChamberNews.vue#L157` |
| `new__allChamberNews__c002__getNewDetail` | `data.publishTime` | `publishTime` | 是 | - | `src/views/publish/news/allChamberNews.vue#L158` |
| `new__allChamberNews__c002__getNewDetail` | `data.title` | `title` | 是 | - | `src/views/publish/news/allChamberNews.vue#L159` |
| `new__allChamberNews__c004__recentNews` | `data.total` | `total` | 是 | - | `src/views/publish/news/allChamberNews.vue#L202` |
| `new__allChamberNews__c004__recentNews` | `data.list` | `list` | 是 | - | `src/views/publish/news/allChamberNews.vue#L203` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/publish/news/allChamberNews.vue#L238`）

## 七、副作用与异常边界

- **[route_navigation]** `this.$router.go(-1)（返回上一页）`：「返 回」按钮 returnBack() 在 $closeTagView() 关闭标签页之后回退一级路由历史，返回来源的文章列表页；本页不存在 router.push 类正向跳转。（`src/views/publish/news/allChamberNews.vue#L236-L239`）
- **[other]** `Vuex getter chamberName`：页面通过 mapGetters(['chamberName']) 读取当前登录协会名称，用于「预览」弹窗头部展示（{{ chamberName }}）；业务代码只读该 getter，唯一 Vuex 写入来自「返 回」调用的 $closeTagView()（标签页状态 SET_NEED_REFRESH / delVisitedViews）。（`src/views/publish/news/allChamberNews.vue#L129-L133`, `src/views/publish/news/allChamberNews.vue#L84`）

- **边界/异常**：协会远程搜索的关键词 trim() 后为空 → querySearchAsync 先把 this.chamberList 清空，随后 if (!queryString.trim()) return 直接返回，不发 /admin/chamber/chamberList，下拉为空。（`src/views/publish/news/allChamberNews.vue#L216-L219`）
- **边界/异常**：点击「确定引用」/「引用并上线」但未选择任何引用栏目 → submitCopy 中 if (!this.categorySnOptions.length) 成立，执行 this.$message.warning('请选择引用栏目！') 并返回，不发起 /admin/infoApp/article/copyNews。（`src/views/publish/news/allChamberNews.vue#L171-L174`）
- **边界/异常**：引用接口 /admin/infoApp/article/copyNews 返回 errno !== 0 → 弹出 warning 提示 res.errmsg，copyVis 保持 true（只有 errno === 0 才置 false），弹窗不关闭，用户可改选栏目重试。（`src/views/publish/news/allChamberNews.vue#L183-L186`）
- **边界/异常**：行数据 row.id 为空时点击「预览」或「引用」 → preview / copy 方法首行的 if (!row.id) return 直接返回，既不请求详情也不打开弹窗，界面无任何反馈。（`src/views/publish/news/allChamberNews.vue#L151-L153`, `src/views/publish/news/allChamberNews.vue#L163-L165`）
- **边界/异常**：文章列表接口 /admin/infoApp/article/recentNews 返回 res.errno !== 0 → 只执行 this.$message.warning(res.errmsg) 并中断，this.total 与 this.list 保持上一次的值。（`src/views/publish/news/allChamberNews.vue#L199-L200`）
- **边界/异常**：在弹窗中连续快速点击「确定引用」或「引用并上线」 → 两个按钮都带 v-prevent-re-click 指令，重复点击被指令拦截，避免同一文章被重复引用落库。（`src/views/publish/news/allChamberNews.vue#L70-L71`）
- **边界/异常**：模板中「栏目」列已被注释（L36） → 列表不渲染栏目维度列，无法从列表直接看出友商文章所属栏目，只能通过「预览」弹窗查看正文。（`src/views/publish/news/allChamberNews.vue#L36`, `src/views/publish/news/allChamberNews.vue#L35-L37`）
- **边界/异常**：任一请求在 HTTP/网络层失败（非业务 errno 非 0，如断网、超时、5xx） → 全局 axios 响应拦截器先 ELEMENT.Message 提示「后台不能连接，请检查网络或联系协会易系统管理员」再 Promise.reject；本页 recentNews / getCategoryOptions / preview / submitCopy / querySearchAsync 五处调用都没有 .catch，因此 .then 不执行并产生未捕获 rejection：列表、栏目树、预览与引用弹窗状态保持原样，querySearchAsync 已先清空的 chamberList 保持为空。（`src/plugins/axios.js#L177-L196`, `src/views/publish/news/allChamberNews.vue#L199-L204`, `src/views/publish/news/allChamberNews.vue#L216-L228`）

## 八、待核实项与不确定性

- **[other]**（`refId=new__allChamberNews__c002__getNewDetail`）：/admin/infoApp/article/{*}/detail 在契约中为模板路径（MATCHED_TEMPLATE）：实际 URL 由 src/api/new.js#getNewDetail(params, id) 内的 `/infoApp/article/${id}/detail` 模板拼接，本页以 getNewDetail({}, row.id) 调用、首参为空对象，故除全局注入的 shId 外不携带额外查询参数。（`src/views/publish/news/allChamberNews.vue#L151-L161`, `src/api/new.js#L14-L16`）
- **[runtime_dependent]**（`refId=None`）：预览正文取 res.contentUrl || res.article || ''，交由全局指令 v-cdn-html（src/common/vueUtils.js#cdnHtml，L120-L133）渲染：绑定值为全字段富文本 txt 文件地址时，指令内部先用 axios（非页面 $http 封装）GET 下载该文本并写入 innerHTML（若下载内容本身仍是嵌套的 txt 文件 URL，会经 replaceCDN 后递归下载）；否则直接把 HTML 字符串写入 innerHTML。引用时 categoryIds 由 categorySnOptions.map(v => v.at(-1)).join(',') 取每个多选项的最后一级拼接，栏目层级与 id 语义依赖 /admin/infoApp/category/categoryList 的返回结构。（`src/views/publish/news/allChamberNews.vue#L76-L90`, `src/views/publish/news/allChamberNews.vue#L171-L182`, `src/common/vueUtils.js#L120-L133`, `src/utils/fullInput.js#L30-L33`）
