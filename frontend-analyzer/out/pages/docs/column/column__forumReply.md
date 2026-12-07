# `/column/forumReply` — 平台版块 > 评论列表

- **`pageId`**：`column__forumReply` · **菜单域**：`column` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/column/forum/forumReply.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2830-L2838`

## 一、页面概览

「评论列表」页（/column/forumReply）位于「平台版块 -> 评论列表」，是论坛某条帖子下的评论管理页。左侧菜单显隐由后端返回的 res.path 动态重算，已登录管理员可直接通过 URL 直达本路由，本路由无 meta.adminPerm 级别限制。页面在 created 中读取 $route.query 的 topicId / title 后调用 /admin/forum/reply/list 拉取分页数据，列表交由共享组件 xhy-table 渲染，并提供按行删除评论、编辑评论正文与评论图片（图片经 COS 直传）两类写操作。顶部「返回」按钮继承自 src/common/mixin.js 的 returnBack，关闭当前页签并回退上一页。

## 二、四层权限与入口约束

- **访问入口**：本路由静态声明 meta.hidden: true（src/router/index.js 第 2830–2838 行），左侧「平台版块 -> 评论列表」菜单项只在 permission.js 按后端 res.path 重算出非隐藏时出现；实际业务入口是「平台版块 -> 论坛管理」列表页的行内「评论」操作，forumList.vue 的 handleComment 会 $router.push 到本页并携带 query（topicId=帖子ID、title=帖子标题）。
- **URL 参数**：topicId=论坛帖子ID（this.$route.query.topicId），作为 /admin/forum/reply/list 的 topicId 过滤条件；title=帖子标题（this.$route.query.title），仅用于顶栏「帖子标题：」展示，不进入任何请求参数

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/column/forumReply`） · 静态隐藏：`True`
- 静态路由表声明了 hidden: true 隐藏标记（staticHidden: true），但未配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内（hardcodedHiddenOverrides 为空）
- 运行时由 permission.js 第 42–44 行对 child.meta.hidden 重新赋值：本路由无 meta.adminPerm，故 hidden = !checkPathExistence(role, route[i].path, path)；后端菜单返回 /column/forumReply 时左侧「平台版块 -> 评论列表」显示，未返回时隐藏，显隐随协会后端菜单配置变化

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 免登录白名单内（whiteList 仅含 /printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList），进入前须通过登录态校验，未登录时按 permission.js 第 160–167 行重定向至 /login
- 登录后动态路由经 router.addRoutes 全量注册，beforeEach 仅校验登录态与 to.matched[].meta.adminPerm（本路由无 adminPerm，第 170–178 行直接放行），菜单路径只决定左侧导航显隐，不参与 URL 直达判定，也不做 proRouter 物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 「评论图片」列仅在 row.picture 为真时渲染缩略图容器（v-if="row.picture"），图片按 row.picture.split(',') 循环渲染并支持 :preview-src-list 放大预览
- 「评论对象」列仅在 row.sourceUserNickName && row.sourceContent 同时为真时显示「昵称：原评论内容」（v-if="row.sourceUserNickName && row.sourceContent"），否则渲染空 span
- 编辑弹窗的图片上传受 :before-upload="beforeUploadMixin" 限制：文件 MIME 必须在 acceptImgMixin（image/gif,image/jpeg,image/png,image/jpg,image/bmp）内且单张不超过 20MB，否则弹 warning 并阻断上传
- 弹窗「确 定」按钮绑定 :loading="submitLoading"，保存期间展示 loading；列表区 xhy-table 绑定 v-loading="loading"

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联 3 条 xhy-api 后端接口契约（/admin/forum/reply/list、/admin/forum/reply/delete、/admin/forum/reply/update），均需经 Spring Security AuthenticationFilter + TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装自动注入 shId 并附加 MD5 签名（sign 与 signTimeStamp 请求头）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 从 $route.query 读取 topicId 与 title，分别写入组件 data 的 this.topicId / this.topicTitle；两者仅做路由参数透传，不做存在性校验。；结果：顶栏渲染「帖子标题：{{ topicTitle }}」，topicId 作为下一步列表请求的过滤条件；若未携带 query 直接访问，两者均为 undefined。 （证据：`src/views/column/forum/forumReply.vue#L5-L6`, `src/views/column/forum/forumReply.vue#L162-L164`）
2. **[created]** 条件：无条件（created 中紧随参数读取后同步调用，无前置判断） → 调用 getList()：先置 loading = true，组装 pageNum=this.page.current(1)、pageSize=this.page.size(10)、topicId、shId=this.$getShId()，再 await getForumReplyList 请求 GET /admin/forum/reply/list。（覆盖 `callId`: column__forumReply__c001__getForumReplyList）；结果：res.errno !== 0 时 $message.warning(res.message) 且不写入数据；为 0 时 this.tableData = res.data.list || []、this.page.total = Number(res.data.total || 0)，由 xhy-table 渲染序号/评论内容/评论图片/评论对象/评论人/评论时间/操作共 7 列；finally 中 loading = false。 （证据：`src/views/column/forum/forumReply.vue#L165`, `src/views/column/forum/forumReply.vue#L169-L187`, `src/views/column/forum/forumReply.vue#L13-L18`）

## 四、用户核心交互流

### 翻页 / 切换每页条数刷新评论列表（`flow_paginate_reply_list`）
- **触发入口**：`底部 el-pagination（total, sizes, prev, pager, next）` / `@size-change="handleSizeChange" / @current-change="handleCurrentChange"`（`src/views/column/forum/forumReply.vue#L80-L89`）
- **前置条件**：分页条始终渲染；每页条数可选 10 / 20 / 30 / 50（page-sizes）
  1. 条件：仅在每页条数变化时（@size-change） → handleSizeChange(val) 将 this.page.size 改为目标值后调用 getList()，复用同一 getList 逻辑重新请求 /admin/forum/reply/list（pageNum 仍取当前 page.current）。 → 结果：以新的 pageSize 重查列表并刷新 tableData 与 page.total。 （`src/views/column/forum/forumReply.vue#L88`, `src/views/column/forum/forumReply.vue#L203-L207`）
  2. 条件：仅在页码变化时（@current-change） → handleCurrentChange(val) 将 this.page.current 改为目标页后调用 getList()。 → 结果：按新页码重新请求评论列表并覆盖 tableData。 （`src/views/column/forum/forumReply.vue#L89`, `src/views/column/forum/forumReply.vue#L208-L212`）

### 删除单条评论（`flow_delete_reply`）
- **触发入口**：`删除` / `@click="handleDelete(scope.row)"`（`src/views/column/forum/forumReply.vue#L74`）
- **前置条件**：操作列按钮对每一行始终渲染，无 v-if / :disabled 限制；点击后先弹出 $confirm('确认删除该评论吗？', '提示', { type: 'warning' })，取消则不发请求
  1. 条件：仅在 $confirm 被确认后（取消时 catch 到 'cancel' 直接 return） → await deleteForumReply({ id: row.id, shId: this.$getShId() })，以 GET query 请求 /admin/forum/reply/delete。（`callId`: column__forumReply__c002__deleteForumReply） → 结果：res.errno !== 0 时 $message.warning(res.message)；为 0 时 $message.success('删除成功') 并调用 getList() 重新拉取当前页评论。 （`src/views/column/forum/forumReply.vue#L189-L202`）

### 编辑评论正文与评论图片（`flow_edit_reply`）
- **触发入口**：`编辑` / `@click="handleEdit(scope.row)"`（`src/views/column/forum/forumReply.vue#L73`）
- **前置条件**：弹窗标题「编辑评论」，:close-on-click-modal="false"，只能点「取 消」/「确 定」或右上角关闭；提交前 editForm.content.trim() 必须非空
  1. 条件：无条件（点击「编辑」即回填） → handleEdit(row) 以 row 回填 editForm{ id, content, picture: row.picture || '' }；若 row.picture 存在，则按逗号切分生成 fileList（每项 name 为「图片N」、url 为图片地址）；最后 dialogVisible = true 打开弹窗。 → 结果：弹窗内展示原有评论正文与图片缩略图，「确 定」未提交前不会改动后端数据。 （`src/views/column/forum/forumReply.vue#L91-L125`, `src/views/column/forum/forumReply.vue#L214-L228`）
  2. 条件：仅在用户在弹窗内选择新图片时（el-upload :http-request="handleUpload"） → handleUpload({ file }) 调用 cosUploadFileObj({ filePath: file, typeName: 'forum', type: 'image', onProgressFn }) 直传 COS，成功后把 { name: file.name, url: res } push 进 fileList。 → 结果：新图片进入 fileList 并立即可预览；上传异常时 $message.error('上传失败')，fileList 不新增该项。 （`src/views/column/forum/forumReply.vue#L108-L117`, `src/views/column/forum/forumReply.vue#L230-L248`）
  3. 条件：仅在用户移除已选图片时（el-upload :on-remove="handleRemove"） → handleRemove(file) 在 this.fileList 中 indexOf 定位后 splice 删除该项。 → 结果：被移除图片不会再出现在提交参数 picture 中（picture 始终由 fileList 重新 map/join 得到）。 （`src/views/column/forum/forumReply.vue#L113`, `src/views/column/forum/forumReply.vue#L250-L255`）
  4. 条件：点击「确 定」且 editForm.content.trim() 非空时 → submitEdit() 置 submitLoading = true，组装 { id: editForm.id, content: editForm.content, picture: fileList.map(file => file.url).join(','), shId } 后 await updateForumReply，以 POST JSON 请求 /admin/forum/reply/update。（`callId`: column__forumReply__c003__updateForumReply） → 结果：res.errno !== 0 时 $message.warning(res.message)（弹窗保持打开）；为 0 时 $message.success('编辑成功')、dialogVisible = false 关闭弹窗并调用 getList() 刷新列表；finally 中 submitLoading = false。 （`src/views/column/forum/forumReply.vue#L121-L124`, `src/views/column/forum/forumReply.vue#L257-L280`）

### 返回上一页（关闭当前页签）（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack"（方法继承自 src/common/mixin.js）`（`src/views/column/forum/forumReply.vue#L9`, `src/views/column/forum/forumReply.vue#L133-L137`）
  1. 条件：无条件 → 调用 mixin 的 returnBack()：先 this.$closeTagView() 关闭当前多标签页签，再 this.$router.go(-1) 回退浏览器历史。 → 结果：离开评论列表页并回到来源页（通常为「平台版块 -> 论坛管理」列表）。 （`src/views/column/forum/forumReply.vue#L9`, `src/common/mixin.js#L422-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `column__forumReply__c001__getForumReplyList` | 初始化/加载 | `GET /admin/forum/reply/list` | `527b3175387fd08f2400a0b5f50d96c803349d6bd6c08dec4daca50beff9e0bd` | - | `src/views/column/forum/forumReply.vue#L178` |
| `column__forumReply__c002__deleteForumReply` | 删除 | `GET /admin/forum/reply/delete` | `8cb162fbcdaba44af6daee46b6bcaaa52ba3b7bfdc883c57d0f5c3065030446f` | - | `src/views/column/forum/forumReply.vue#L194` |
| `column__forumReply__c003__updateForumReply` | 确 定 | `POST /admin/forum/reply/update` | `6c533251d7ef765308029bc5106a5217f1ffb0e8b90c230174706fed5b64b55a` | if (!this.editForm.content.trim()) { return this.$message.warning('请输入评论内容') } | `src/views/column/forum/forumReply.vue#L270` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `column__forumReply__c001__getForumReplyList` | `data.list` | `list` | 是 | - | `src/views/column/forum/forumReply.vue#L180` |
| `column__forumReply__c001__getForumReplyList` | `data.total` | `total` | 是 | - | `src/views/column/forum/forumReply.vue#L181` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyTable__xhyTable`：列表主体挂载共享表格组件 xhy-table（:data="tableData"、v-loading="loading"、highlight-current-row、stripe），通过 #column 插槽注入序号/评论内容/评论图片/评论对象/评论人/评论时间/操作列，组件自身不发请求。（`src/views/column/forum/forumReply.vue#L13-L78`）
- **[file_upload_cos]** `src/api/cos.js#cosUploadFileObj`：编辑弹窗内图片经 COS 直传（typeName: 'forum'、type: 'image'），成功回调把图片 URL 写入 fileList，提交时以逗号拼接为 picture 参数。（`src/views/column/forum/forumReply.vue#L108-L117`, `src/views/column/forum/forumReply.vue#L230-L243`）
- **[route_navigation]** `$router.go(-1)（返回/回退上一页）`：「返回」按钮经 mixin 的 returnBack 先 $closeTagView() 关闭页签再回退历史，不携带参数、不调用业务接口。（`src/common/mixin.js#L422-L426`, `src/views/column/forum/forumReply.vue#L9`）

- **边界/异常**：列表接口返回 res.errno !== 0 → $message.warning(res.message) 后直接 return，tableData 与 page.total 不更新，表格保留上一次数据或初始空表。（`src/views/column/forum/forumReply.vue#L178-L181`）
- **边界/异常**：删除确认弹窗被取消（catch 到的 error === 'cancel'） → 静默 return，不发送 /admin/forum/reply/delete 请求，也没有任何提示。（`src/views/column/forum/forumReply.vue#L191-L200`）
- **边界/异常**：点击「确 定」时 editForm.content.trim() 为空 → $message.warning('请输入评论内容') 并直接 return，submitLoading 不会被置起，也不会调用 /admin/forum/reply/update。（`src/views/column/forum/forumReply.vue#L258-L260`）
- **边界/异常**：上传文件 MIME 不在 acceptImgMixin 列表内，或单张超过 20MB → beforeUploadMixin 返回 false：分别弹出「上传图片只能是 JPG/JPEG/PNG/BMP/GIF 格式！」或「单张照片不能超过20M！」，上传被阻断。（`src/common/mixin.js#L433-L444`, `src/common/mixin.js#L211`）
- **边界/异常**：COS 直传抛错（catch 到异常） → console.error('上传失败:', error) 并 $message.error('上传失败')，该图片不会 push 进 fileList，提交时不会进入 picture 参数。（`src/views/column/forum/forumReply.vue#L244-L247`）
- **边界/异常**：不经论坛管理页、直接以地址访问且未携带 query（topicId 为空） → this.topicId 为 undefined，getList 仍无前置校验地把它放进 params；axios 序列化会跳过 undefined 值，实际请求只带 pageNum/pageSize/shId，评论范围取决于后端对缺失 topicId 的处理。（`src/views/column/forum/forumReply.vue#L162-L178`）

## 八、待核实项与不确定性

- **[other]**（`refId=None`）：returnBack 依赖全局插件 $closeTagView（关闭当前多标签页签）与 $router.go(-1)，$closeTagView 的实现不在本页与 mixin 切片内，其页签关闭细节未展开。（`src/common/mixin.js#L422-L426`）
- **[runtime_dependent]**（`refId=None`）：接口失败时的全局兜底（401/556 强制登出跳 /login、全局错误提示）由 src/plugins/axios.js 响应拦截器统一处理，本页只处理 res.errno !== 0 的业务提示分支。（`src/views/column/forum/forumReply.vue#L169-L187`）
