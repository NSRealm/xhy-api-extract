# `/column/forumDetail` — 平台版块 > 论坛详情

- **`pageId`**：`column__forumDetail` · **菜单域**：`column` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/column/forum/forumDetail.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2839-L2847`

## 一、页面概览

「论坛详情」页（/column/forumDetail）位于「平台版块 -> 论坛详情」，用于编辑单个论坛帖子的标题、分类与富文本正文。created 中先读取 $route.query.id 赋给 postId，再按源码顺序同步发起两个无 await 阻塞的请求：postId 非空时 getDetail 请求 GET /admin/forum/topic/detail 回填标题/分类/正文（正文为 COS 富文本地址时经 fullTask.getHtmlStr 下载转换），随后 getCategoryList 请求 GET /admin/forum/category/list 渲染分类标签。左侧「帖子信息」卡片含标题文本域与分类 el-tag 组，右侧由共享组件 wEditor 承载正文编辑，底部共享组件 fixed-bottom-btn 提供「保存」「返回」；保存时依次做标题/分类/内容三项前置校验，再由 fullTask.setCosUrl 把富文本上传 COS 换成地址，最后 POST /admin/forum/topic/update，成功提示「保存成功」并自动 returnBack 关闭页签、回退上一页。左侧菜单显隐由 permission.js 第 42–44 行按后端 res.path 动态重算 meta.hidden，已登录管理员可 URL 直达且无 adminPerm 限制。

## 二、四层权限与入口约束

- **访问入口**：「论坛管理」列表页（/column/forumList）行内「编辑」按钮 handleEdit(row) 执行 this.$router.push({ path: '/column/forumDetail', query: { id: row.id } }) 跳入；也可由已登录管理员直接用 URL 访问（不带 query.id 时进入空白编辑态）。
- **URL 参数**：id=论坛帖子 ID（created 中 this.postId = this.$route.query.id）；id 有值：调用 GET /admin/forum/topic/detail 回填标题、分类、正文，保存时以该 id 提交更新；id 为空：getDetail 不执行，标题/分类/正文保持 data 中的空默认值（postCategory 为 null）；保存时 params.id 为 undefined，JSON 序列化后该字段不会出现在请求体中，但 POST /admin/forum/topic/update 仍照常发起

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/column/forumDetail`） · 静态隐藏：`True`
- 静态路由表声明 meta.hidden: true 且未配置 meta.adminPerm（src/router/index.js 第 2839–2847 行），静态隐藏只是默认值。
- 运行时由 permission.js 第 31–53 行的 getAddRoute 重算 child.meta.hidden：本路由无 meta.adminPerm，走第 44 行的 !checkPathExistence(role, '/column', '/column/forumDetail') 分支——后端返回到当前管理员角色菜单的 res.path 含 /column/forumDetail 时左侧菜单显示，未含时隐藏（静态 hidden 值被重算覆盖）。
- 上述重算仅影响左侧导航显隐；permission.js 第 11 行的产品黑名单 productNot 为空数组，proRouter 不会裁剪本路由。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 第 135 行 whiteList（'/printf'、'/certAutoForNode'、'/member-view-iframe'、'/audit-user-iframe'、'/subFormList'）内，进入前须通过登录态校验。
- getShId()、getAdminId()、getAuthorization() 任一为空时，beforeEach 第 160–168 行重定向到 /login（localStorage.hiddenXhy === '1' 时附带 query.type=1），未登录无法进入本页。
- 登录后动态路由经 router.addRoutes 全量注册，beforeEach 第 170–178 行仅在 to.matched 中存在 meta.adminPerm 且当前管理员级别不足时重定向 /dashboard/home；本路由无 meta.adminPerm，因此不拦截 URL 直达，也不按后端菜单路径拦截直达。

### 2.3 页内控件门控（`uiElementGuards`）
- 「标题」为 el-input type="textarea"、:autosize="{ minRows: 2, maxRows: 5 }"，v-model="postTitle"，placeholder「请输入标题」。
- 「分类」为 el-tag 列表 v-for="item in categoryOptions"，选中态完全由 :type="postCategory === Number(item.id) ? 'primary' : 'info'" 计算，点击标签即赋值，没有独立的「选择分类」确认动作。
- 正文编辑区仅在右侧卡片内渲染共享组件 wEditor（v-model="content"、:min-height="800"），外层 .editor-wrapper 固定 height: 600px、width: 370px。
- 底部按钮由共享组件 fixed-bottom-btn 的 btn 插槽承载：「保存」（type="primary"）与「返回」均无条件渲染，无 :disabled、无 v-if 权限判断，也不进入 loading 状态。
- 模板中无任何按钮级权限判断（无 v-if / v-permission / :disabled 条件），所有已登录管理员均可保存。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 3 条 xhy-api 后端接口契约（GET /admin/forum/category/list、GET /admin/forum/topic/detail、POST /admin/forum/topic/update），均受 Spring Security AuthenticationFilter 与 com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；全局 Axios 封装在发包前自动注入 shId（页面亦显式传入 shId），并附加 MD5 签名（sign + signTimeStamp）与 X-CONSOLE-VERSION 头。保存前的富文本上传使用 src/api/cos.js#uploadRichTextContent：先经该 Axios 封装请求 /cos/authV2 换取临时凭证（携带 Bearer Token 与签名），正文再由 COS SDK putObject 直传对象存储，不经控制台 Token 鉴权链。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 钩子（第 78–79 行）先执行 this.postId = this.$route.query.id，把 URL query 中的帖子 ID 固化为 postId，作为详情请求与保存提交的唯一依据。；结果：postId 非空进入编辑回填流程，为空则跳过详情请求直接呈现空白编辑态。 （证据：`src/views/column/forum/forumDetail.vue#L78-L79`）
2. **[created]** 条件：仅在 this.postId 非空时（第 80 行 if (this.postId)）——与第 3 步按源码顺序同步发起、无 await 阻塞、异步并发完成 → 调用 this.getDetail()，其中 await getForumTopicDetail({ id: this.postId, shId: this.$getShId() })，即 GET /admin/forum/topic/detail。（覆盖 `callId`: column__forumDetail__c002__getForumTopicDetail）；结果：res.errno !== 0 时 $message.warning(res.message) 并 return，不回填；成功时 postTitle = data.title、postCategory = Number(data.categoryId)、content = await fullTask.getHtmlStr(data.content)（正文为 COS 富文本 txt 地址时先下载转成 HTML 字符串再回填编辑器）。 （证据：`src/views/column/forum/forumDetail.vue#L80-L82`, `src/views/column/forum/forumDetail.vue#L96-L108`, `src/api/forum.js#L34-L37`）
3. **[created]** 条件：无条件（在第 2 步之后同步发起，同样无 await 阻塞） → 调用 this.getCategoryList()，其中 await getForumCategoryList({ shId: this.$getShId() })，即 GET /admin/forum/category/list。（覆盖 `callId`: column__forumDetail__c001__getForumCategoryList）；结果：res.errno === 0 时 this.categoryOptions = res.data || []，分类标签组按数组渲染；errno !== 0 时提示 res.message（本页未用 errmsg）；请求异常时 catch 内 console.error('获取分类列表失败:', error) 吞掉，分类区为空。 （证据：`src/views/column/forum/forumDetail.vue#L83`, `src/views/column/forum/forumDetail.vue#L86-L95`, `src/api/forum.js#L3-L6`）

## 四、用户核心交互流

### 点选帖子分类标签（`flow_select_category`）
- **触发入口**：`分类标签（el-tag，文案 {{ item.name }}）` / `@click="postCategory = Number(item.id)"`（`src/views/column/forum/forumDetail.vue#L16-L23`）
- **前置条件**：categoryOptions 非空（GET /admin/forum/category/list 成功返回且 data 非空）
  1. 条件：无条件 → 点击任一分类标签，直接把 postCategory 置为 Number(item.id)，不发起任何请求；标签样式由 :type="postCategory === Number(item.id) ? 'primary' : 'info'" 重新计算。 → 结果：被点标签变为 primary 高亮，其余为 info 灰色；该值在「保存」时以 categoryId: Number(this.postCategory) 提交。 （`src/views/column/forum/forumDetail.vue#L14-L25`, `src/views/column/forum/forumDetail.vue#L122-L128`）

### 保存帖子标题/分类/正文（`flow_save_topic`）
- **触发入口**：`保存` / `@click="handleSave"`（`src/views/column/forum/forumDetail.vue#L48`）
- **前置条件**：标题、分类、正文三项均非空（按 handleSave 的前置校验顺序拦截）；底部按钮无 :disabled 与 loading 绑定，校验失败或保存进行中均可再次点击
  1. 条件：无条件 → handleSave() 依次校验 this.postTitle、this.postCategory、this.content：为空时分别 $message.warning('请输入标题')、'请选择分类'、'请输入内容' 并立即 return。 → 结果：三项任一为空即终止流程，不组装参数、不上传 COS、不发起更新请求。 （`src/views/column/forum/forumDetail.vue#L111-L119`）
  2. 条件：仅在标题/分类/正文三项校验全部通过后 → 组装 params = { id: this.postId, title: this.postTitle, categoryId: Number(this.postCategory), content: this.content, shId: this.$getShId() }，随后 params.content = await fullTask.setCosUrl(params.content)：内容已是 COS 富文本地址（isFullInputTxtFile 为真），或与加载时缓存的 htmlStr 完全一致且 oldDataMap 中存有 cosUrl 时复用旧 cosUrl，否则调用 uploadRichTextContent({ content }) 上传并把返回值作为新地址。 → 结果：提交前正文被替换为 COS 地址，避免把整段 HTML 放进请求体；上传耗时期间保存按钮不进入 loading，页面也无遮罩提示。 （`src/views/column/forum/forumDetail.vue#L121-L129`, `src/utils/fullInput.js#L88-L104`）
  3. 条件：无条件 → await updateForumTopic(params)，即 POST /admin/forum/topic/update（http.json）。（`callId`: column__forumDetail__c003__updateForumTopic） → 结果：res.errno !== 0 时 $message.warning(res.message) 并 return，停留在本页保留已填内容；errno === 0 时 $message.success('保存成功') 并继续调用 returnBack()。 （`src/views/column/forum/forumDetail.vue#L130-L133`, `src/api/forum.js#L39-L42`）
  4. 条件：仅在更新成功（res.errno === 0）后 → 调用 mixin 注入的 returnBack()：先 this.$closeTagView() 提交 SET_NEED_REFRESH 并 dispatch delVisitedViews 关闭当前页签，再 this.$router.go(-1) 回退到浏览器历史上一页。 → 结果：保存成功后自动离开编辑页，通常回到「论坛管理」列表页 /column/forumList；该列表页无 keep-alive 缓存，返回时重新挂载并在 created 中再次调用 getList，新标题与分类随这次自动加载出现。 （`src/views/column/forum/forumDetail.vue#L132-L133`, `src/common/mixin.js#L422-L426`, `src/common/index.js#L249-L260`, `src/views/column/forum/forumList.vue#L122-L125`）

### 放弃编辑返回列表（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/column/forum/forumDetail.vue#L49`）
  1. 条件：无条件 → 调用 mixin（src/common/mixin.js）提供的 returnBack()：this.$closeTagView() 关闭当前页签（commit('SET_NEED_REFRESH', true) 与 dispatch('delVisitedViews')），随后 this.$router.go(-1) 回退上一页。 → 结果：未保存的标题/分类/正文修改被直接丢弃（无二次确认），页面回到进入本页的来源页（通常为 /column/forumList）。 （`src/views/column/forum/forumDetail.vue#L49`, `src/common/mixin.js#L422-L426`, `src/common/index.js#L249-L260`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `column__forumDetail__c001__getForumCategoryList` | getCategoryList | `GET /admin/forum/category/list` | `7081cf29e7c1d21d31dd8d9eb4cbebd045a8a0add5d1d741bdf659733f9ccb87` | - | `src/views/column/forum/forumDetail.vue#L89` |
| `column__forumDetail__c002__getForumTopicDetail` | 初始化/加载 | `GET /admin/forum/topic/detail` | `ad2ca97fdb3e8a50116d0d488299b5bf878c429e6ed0eaf9d0843f274afb3ee9` | - | `src/views/column/forum/forumDetail.vue#L99` |
| `column__forumDetail__c003__updateForumTopic` | 保存 | `POST /admin/forum/topic/update` | `0f531e751f154b729427117623e78b2a2770995af56ce22f63b0d9cc76c7b789` | if (!this.postCategory) { return this.$message.warning('请选择分类') } ; if (!this.content) { return this.$message.warning('请输入内容') } | `src/views/column/forum/forumDetail.vue#L130` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `column__forumDetail__c002__getForumTopicDetail` | `data.title` | `title` | 是 | - | `src/views/column/forum/forumDetail.vue#L102` |
| `column__forumDetail__c002__getForumTopicDetail` | `data.categoryId` | `categoryId` | 是 | - | `src/views/column/forum/forumDetail.vue#L103` |
| `column__forumDetail__c002__getForumTopicDetail` | `data.content` | `content` | 是 | - | `src/views/column/forum/forumDetail.vue#L104` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__wEditor__wEditor`（`src/components/wEditor/wEditor.vue`，确定性：`confirmed`）
  - `comp__components__util__fixedBottomBtn`（`src/components/util/fixedBottomBtn.vue`，确定性：`confirmed`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__wEditor__wEditor`：右侧「内容编辑」卡片内挂载共享富文本编辑器 wEditor（v-model="content"、:min-height="800"，外层 .editor-wrapper 固定 600px 高、370px 宽）；工具栏文本格式化、图片上传（uploadImage）与素材选择（choosePic）等编辑能力在组件内部展开，本页只通过 v-model 读写 content。（`src/views/column/forum/forumDetail.vue#L30-L43`）
- **[shared_component_open]** `comp__components__util__fixedBottomBtn`：底部固定按钮条 fixed-bottom-btn 通过 btn 插槽承载「保存」（type="primary"，@click="handleSave"）与「返回」（@click="returnBack"）两个按钮，页面无其他提交入口。（`src/views/column/forum/forumDetail.vue#L46-L51`）
- **[file_upload_cos]** `src/api/cos.js#uploadRichTextContent（经 src/utils/fullInput.js#setCosUrl）`：保存前 await fullTask.setCosUrl(params.content) 把富文本正文上传 COS 并替换为地址；若正文已是 COS txt 地址，或与单例 fullTask 在 oldDataMap（默认 key 'default'）中缓存的 htmlStr 一致且缓存了 cosUrl，则复用旧地址、不重复上传。（`src/views/column/forum/forumDetail.vue#L129`, `src/utils/fullInput.js#L88-L104`）
- **[other]** `src/utils/fullInput.js#getHtmlStr（axios.get 下载 COS 富文本 txt）`：回填详情时若后端 content 是 COS 富文本 txt 地址，getHtmlStr 会经 downloadFileAndReadAsString 用裸 axios.get（不走 src/plugins/axios.js 封装，不带 Token 与签名）下载该文件正文，仅当下载到的内容本身仍是 fullInput 地址或 HTML 包裹的地址时才递归并做 replaceCDN，否则原样回填编辑器；这是本页除契约登记接口外唯一的外部读取请求，失败时静默返回空串。（`src/views/column/forum/forumDetail.vue#L104`, `src/utils/fullInput.js#L30-L50`, `src/utils/fullInput.js#L57-L68`）
- **[route_navigation]** `this.$router.go(-1)（回退上一页，通常为 /column/forumList）`：保存成功（errno === 0）后的自动返回与底部「返回」按钮都调用 mixin 的 returnBack()：$closeTagView() 后 $router.go(-1)，属于浏览器历史回退。（`src/common/mixin.js#L422-L426`, `src/views/column/forum/forumDetail.vue#L133`）
- **[vuex_write]** `Vuex:tagsView.visitedViews / SET_NEED_REFRESH`：returnBack() 内的 $closeTagView() 执行 commit('SET_NEED_REFRESH', true) 与 dispatch('delVisitedViews', 当前路由)，关闭本页对应的多页签。（`src/common/index.js#L249-L260`, `src/common/mixin.js#L423-L425`）

- **边界/异常**：URL 未携带 query.id（postId 为 undefined） → 第 80 行 if (this.postId) 不成立，getDetail 不执行，标题/分类/正文保持 data 中的空默认值（postCategory 为 null）；保存时 params.id 为 undefined，JSON 序列化后 id 字段不会进入请求体，但 POST /admin/forum/topic/update 照常发出，成败由后端返回决定。（`src/views/column/forum/forumDetail.vue#L78-L83`, `src/views/column/forum/forumDetail.vue#L121-L130`）
- **边界/异常**：GET /admin/forum/topic/detail 返回 res.errno !== 0 → 执行 $message.warning(res.message) 并 return，标题/分类/正文均不回填（注意本页取 res.message，而非 errmsg）；分类标签仍可能因分类请求成功而正常渲染。（`src/views/column/forum/forumDetail.vue#L99-L101`）
- **边界/异常**：详情正文为 COS 富文本地址且下载失败 → downloadFileAndReadAsString 内部 catch 后返回空串，getHtmlStr 把 content 置为 ''，编辑器正文为空；此时再次「保存」会被「请输入内容」前置校验拦截，需重新填写。（`src/utils/fullInput.js#L30-L50`, `src/utils/fullInput.js#L57-L68`, `src/views/column/forum/forumDetail.vue#L117-L119`）
- **边界/异常**：GET /admin/forum/category/list 请求异常 → catch 内 console.error('获取分类列表失败:', error) 吞掉异常，categoryOptions 保持 []，分类标签区为空，保存时会一直被「请选择分类」拦截。（`src/views/column/forum/forumDetail.vue#L90-L94`, `src/views/column/forum/forumDetail.vue#L114-L116`）
- **边界/异常**：标题 / 分类 / 正文任一为空时点击「保存」 → 按 order 依次提示「请输入标题」「请选择分类」「请输入内容」并立即 return，不组装 params、不上传 COS、不发起 /admin/forum/topic/update。（`src/views/column/forum/forumDetail.vue#L111-L119`）
- **边界/异常**：POST /admin/forum/topic/update 返回 res.errno !== 0 → $message.warning(res.message) 后 return，不调用 returnBack，停留在编辑页保留当前内容供修改后重试。（`src/views/column/forum/forumDetail.vue#L130-L131`）
- **边界/异常**：保存请求抛异常（网络错误等） → 进入 catch：console.error('保存失败:', error) 并 $message.error('保存失败')，页面不跳转。（`src/views/column/forum/forumDetail.vue#L134-L137`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：正文编辑器 wEditor（src/components/wEditor/wEditor.vue）内部展开逻辑未包含在本页入口切片中：其工具栏文本格式化、图片上传（uploadImage）与素材选择（choosePic）能力均由组件自身实现，页面只通过 v-model="content" 双向绑定；组件只声明 value、enableImageUpload 两个 prop，页面传入的 :min-height="800" 并非组件 prop，只会作为普通属性透传到组件根节点、不参与布局（实际高度由外层 .editor-wrapper 的 600px 决定）；空内容判定在组件内部完成——html watcher 只把 '<p><br></p>'、'<p></p>' 归一为空串再 $emit('change')，其它仅含 <br> 的内容会原样回传。fixed-bottom-btn 仅提供底部固定布局与 btn 插槽，不含业务逻辑。（`src/views/column/forum/forumDetail.vue#L30-L51`, `src/components/wEditor/wEditor.vue#L43-L58`, `src/components/wEditor/wEditor.vue#L70-L73`, `src/components/wEditor/wEditor.vue#L120-L131`）
- **[runtime_dependent]**（`refId=None`）：fullTask（src/utils/fullInput.js 导出的模块级单例）以 key 'default' 在 oldDataMap 中缓存加载时的 htmlStr 与 cosUrl，保存时是否真正触发 COS 上传取决于运行时正文是否被改动、是否已是 COS 地址；该缓存跨页面共享，同一浏览器会话内再次进入本页会覆盖上一帖子的缓存项。（`src/utils/fullInput.js#L52-L54`, `src/utils/fullInput.js#L88-L104`, `src/views/column/forum/forumDetail.vue#L104`）
