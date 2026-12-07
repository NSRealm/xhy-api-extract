# `/new/albumCommentsList` — 信息发布 > 相册评论

- **`pageId`**：`new__albumCommentsList` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/publish/album/albumCommentsList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L494-L502`

## 一、页面概览

「相册评论」页（/new/albumCommentsList）位于「信息发布 -> 相册评论」，是「相册视频」页进入的二级明细页：按 query.id 指定的相册分页展示每张相册图的评论，并在展开行内对小程序端评论执行「显示/不显示」切换与删除。左侧菜单显隐由后端 res.path 动态重算，但不限制已登录管理员通过 URL 直达，本路由无 meta.adminPerm 级别限制。初始化由 created 解析 route query 后发起 /admin/comment/albumComments，主写操作集中在 /admin/comment/onShow 与 /admin/comment/delete，而评论修改 /admin/activity_reply/update 因模板入口被注释而不可达。页面不引用任何共享组件，业务代码不直接读写 Vuex/Storage（局部 mixin 初始化时读取本地 branchId/haveBranch；「返 回」的 $closeTagView 会 commit SET_NEED_REFRESH 并 dispatch delVisitedViews 改写标签页状态），唯一跨页行为是「返 回」按钮的 $closeTagView() + router.go(-1)。

## 二、四层权限与入口约束

- **访问入口**：主要入口为「相册视频」页（src/views/publish/album/chamberAlbum.vue，路由 /new/ChamberAlbum）操作列的「评论」按钮（L135，v-if="scope.row.type === 1"）→ comment(row)（#L439-L449）：仅当 row.type === 1 时执行 router.push({path: '/new/albumCommentsList', query: {id: row.id, title: row.title}})；后端 res.path 返回该路径时左侧「信息发布 -> 相册评论」菜单亦可直达；已登录管理员还可直接在地址栏输入 /new/albumCommentsList。
- **URL 参数**：id=相册ID（created 中 this.subjectId = this.$route.query.id，作为 /admin/comment/albumComments 的 albumId 参数）；title=相册名称（created 中 this.title = this.$route.query.title || ''，渲染顶部「当前相册: {{ title }}」）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/albumCommentsList`） · 静态隐藏：`True`
- 静态路由 src/router/index.js#L494-L502 为该子路由声明 meta.hidden: true 的静态隐藏标记，但未配置 meta.adminPerm，也不在 permission.js 的任何硬编码隐藏名单内
- 运行时 permission.js#L42-L44 对无 meta.adminPerm 的子路由执行 child.meta.hidden = !checkPathExistence(role, 父级 path, menuPath)：后端 res.path 返回 /new/albumCommentsList 时左侧「信息发布 -> 相册评论」菜单显示，未返回时隐藏
- 上述重算只决定左侧导航是否出现该条目，不参与路由注册与 URL 直达判定

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由 isWhiteList: false，不在 whiteList 内；permission.js#L160-L167 在缺少 shId / adminId / Authorization 任一凭据时执行 next({path: '/login', query}) 跳转登录页
- 通过登录态后 loadChamberRoutes 动态路由全量 addRoutes 注册，beforeEach 仅按登录态与 to.matched[].meta.adminPerm 拦截；本路由无 meta.adminPerm 且无 proRouter 物理裁剪，因此不以后端菜单路径作为 URL 直达的拦截条件

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部「当前相册: {{ title }}」固定展示（超长由 .over-text 省略号截断），右侧「返 回」按钮常显，无 v-if / :disabled 守卫
- 主表格 :data="replyList"，列为序号 / 相册图片（仅 v-if="scope.row.photo" 时以 cosW(100) 缩略图渲染）/ 图片描述（.msg-wrap 三行 line-clamp）
- 行展开区嵌套评论表 :data="props.row.comments"，操作列含「删除」与「显示/不显示」两个 text 按钮；原「修改」按钮在模板 L33 被注释，updateReply 无任何模板入口
- 显示/隐藏按钮文案随行数据变化：{{ !scope.row.onShow ? '显示' : '不显示' }}，且 !scope.row.onShow 时 span 的内联 style 置 color: red
- 评论图片列仅当 scope.row.messageImg 为真时渲染 <img>；「修改评论」弹窗由 :visible.sync="vis" 控制，而 vis 只有 updateReply(row) 会置为 true
- 分页组件仅绑定 @current-change="handleCurrentChange"，未绑定 :page-size 与 @size-change，切换每页条数不会改变请求参数 size（恒为 data.size = 10）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联 3 条已匹配到 xhy-api 契约的后端接口（/admin/comment/albumComments、/admin/comment/onShow、/admin/comment/delete），均需经 Spring Security AuthenticationFilter + TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装还自动注入 shId / branchId，并附加 MD5 sign/signTimeStamp 与 X-CONSOLE-VERSION 请求头。评论修改接口 /admin/activity_reply/update 为页内直接 $http.post，未匹配到后端契约路由。

## 三、首屏初始化序列

1. **[created]** 条件：仅在 this.subjectId（即 $route.query.id）为真时发起列表请求；为假时只赋 title、不发包 → created 先读取 this.$route.query，把 query.title 写入 this.title、query.id 写入 this.subjectId；随后 if (this.subjectId) this.getReplyList()，getReplyList 组装 {albumId: this.subjectId, page: 1, size: 10, shId: this.$getShId()} 发起 GET /admin/comment/albumComments。（覆盖 `callId`: new__albumCommentsList__c002__albumComments）；结果：res.errno !== 0 时 this.$message.warning(res.errmsg) 并中断；否则对 res.list 逐项执行 unescape(username) 并写入跨页序号 index = (page - 1) * size + i + 1，最后 this.replyList = res.list || []、this.count = res.count || 0。 （证据：`src/views/publish/album/albumCommentsList.vue#L125-L131`, `src/views/publish/album/albumCommentsList.vue#L153-L171`）

## 四、用户核心交互流

### 分页切换相册评论列表（`flow_pagination`）
- **触发入口**：`分页条（layout: total, sizes, prev, pager, next）` / `@current-change="handleCurrentChange"`（`src/views/publish/album/albumCommentsList.vue#L59-L61`）
- **前置条件**：首次列表请求已返回，this.count 有值；点击分页的页码按钮
  1. 条件：无条件 → handleCurrentChange(page) 将 this.page 置为新页码后再次调用 getReplyList()，以 albumId + 新 page 重新请求 GET /admin/comment/albumComments。（`callId`: new__albumCommentsList__c002__albumComments） → 结果：replyList 与 count 按新页码刷新，行内序号 index 随 page 重新计算；接口返回非 0 errno 时只弹 warning，列表保持上一次数据。 （`src/views/publish/album/albumCommentsList.vue#L261-L264`, `src/views/publish/album/albumCommentsList.vue#L161-L171`）

### 切换评论在小程序端的显示/隐藏（`flow_toggle_comment_show`）
- **触发入口**：`{{ !scope.row.onShow ? '显示' : '不显示' }}` / `@click="verifyReply(scope.row)"`（`src/views/publish/album/albumCommentsList.vue#L36-L39`）
- **前置条件**：评论位于主表行的展开区内（先展开相册行，展示 props.row.comments 评论表）；二次确认弹窗：row.onShow 为真时文案为「确定要从小程序端隐藏该评论吗？」，为假时文案为「确定要将该评论显示在小程序端吗？」
  1. 条件：用户点击确认弹窗的确定按钮（取消则不发起请求） → verifyReply(row) 先组装 params = {id: row.id, onShow: !row.onShow}，再调用 this.$confirm(msg, '提示', {type: 'warning'}).then(...)，确认后执行 commentOnShow(params) 即 POST /admin/comment/onShow。（`callId`: new__albumCommentsList__c001__commentOnShow） → 结果：按 res.errno === 0 分别用 $message.success / $message.warning 展示 res.errmsg；成功时调用 getReplyList() 重新拉取当前页，按钮文案随 row.onShow 取反。 （`src/views/publish/album/albumCommentsList.vue#L135-L151`）

### 删除相册图片下的评论（`flow_delete_comment`）
- **触发入口**：`删除` / `@click="delReply(scope.row, props.$index)"`（`src/views/publish/album/albumCommentsList.vue#L34-L35`）
- **前置条件**：row.id 非空（方法首行 if (!row.id) return 先行拦截）；二次确认弹窗「确认删除此评论吗？」（确定 / 取消）
  1. 条件：用户在确认弹窗中点击确定 → delReply(row, index) 调用 this.$confirm('确认删除此评论吗？', '提示', {confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'}).then(...)，确认后执行 commentDetlete({id: row.id}) 即 POST /admin/comment/delete，请求体只带 id。（`callId`: new__albumCommentsList__c003__commentDetlete） → 结果：展示 res.errmsg；errno === 0 时调用 getReplyList() 刷新当前页；入参 index 在方法内未参与任何后续逻辑。 （`src/views/publish/album/albumCommentsList.vue#L174-L192`）

### 关闭标签页并返回上一页（`flow_return_back`）
- **触发入口**：`返 回` / `@click="returnBack()"`（`src/views/publish/album/albumCommentsList.vue#L5`）
- **前置条件**：无（按钮常显）
  1. 条件：无条件 → returnBack() 先执行 this.$closeTagView()（内部 commit SET_NEED_REFRESH 并 dispatch delVisitedViews 移除当前「相册评论」标签页），再执行 this.$router.go(-1) 返回上一页（通常回到「相册视频」页 /new/ChamberAlbum）。 → 结果：当前标签页被移除且历史回退一级，整个过程不发起任何后端请求。 （`src/views/publish/album/albumCommentsList.vue#L256-L259`）

### 修改评论内容并就地替换当前行（模板入口已注释）（`flow_update_reply_dialog`）
- **触发入口**：`确 定` / `@click="confirmUpdateReply"`（`src/views/publish/album/albumCommentsList.vue#L79-L80`）
- **前置条件**：this.replyItem.message 非空（为空时 return this.$message.warning('请输入评论内容！')）；弹窗 vis 必须为 true，而 vis 仅由 updateReply(row) 置 true；updateReply 的「修改」按钮已在模板 L33 被注释，故该弹窗在当前界面无入口、不可达
  1. 条件：弹窗 vis === true 且点击「确 定」 → confirmUpdateReply() 先校验 this.replyItem.message，非空后执行 this.$http.post('/activity_reply/update', {id: this.replyItem.id, shId: getShId(), message: this.replyItem.message, messageImg: this.replyItem.messageImg || ''})。（`callId`: new__albumCommentsList__c004__update） → 结果：按 res.errno === 0 提示 res.errmsg；成功时用 this.replyList.findIndex(item => item.id === this.replyItem.id) 定位并就地 splice 替换该行，置 vis = false 并调用 closeVis() 清空 fileList。 （`src/views/publish/album/albumCommentsList.vue#L208-L226`, `src/views/publish/album/albumCommentsList.vue#L228-L230`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `new__albumCommentsList__c001__commentOnShow` | {{ !scope.row.onShow ? '显示' : '不显示' }} | `POST /admin/comment/onShow` | `6950040acff9f77427625cb103d3a5911863b11a6f76c1a3fbcd52df6c587874` | - | `src/views/publish/album/albumCommentsList.vue#L144` |
| `new__albumCommentsList__c002__albumComments` | getReplyList | `GET /admin/comment/albumComments` | `52955a51519888a53ebac563fde01908b9a686eb78f2cb88d2f95b5c3d5d00a6` | - | `src/views/publish/album/albumCommentsList.vue#L161` |
| `new__albumCommentsList__c003__commentDetlete` | 删除 | `POST /admin/comment/delete` | `f739da94dbf072c89546cae33b4ebe8fb8c761dd9eb1b180432910ebfbe68565` | if (!row.id) return | `src/views/publish/album/albumCommentsList.vue#L182-L184` |
| `new__albumCommentsList__c004__update` | 确 定 | `POST /admin/activity_reply/update` | `UNMATCHED_FRONTEND_ONLY` | if (!this.replyItem.message) { return this.$message.warning('请输入评论内容！') } | `src/views/publish/album/albumCommentsList.vue#L212-L217` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `new__albumCommentsList__c002__albumComments` | `data.list` | `list` | 是 | - | `src/views/publish/album/albumCommentsList.vue#L164` |
| `new__albumCommentsList__c002__albumComments` | `data.list` | `list` | 是 | - | `src/views/publish/album/albumCommentsList.vue#L169` |
| `new__albumCommentsList__c002__albumComments` | `data.count` | `count` | 是 | - | `src/views/publish/album/albumCommentsList.vue#L170` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/publish/album/albumCommentsList.vue#L258`）

## 七、副作用与异常边界

- **[route_navigation]** `this.$router.go(-1)（返回上一页）`：「返 回」按钮 returnBack() 在 $closeTagView()（commit SET_NEED_REFRESH、dispatch delVisitedViews）关闭标签页之后回退一级路由历史，回到来源「相册视频」页（/new/ChamberAlbum）；本页不存在 router.push 类正向跳转。（`src/views/publish/album/albumCommentsList.vue#L256-L259`）
- **[file_upload_cos]** `src/api/cos.js#cosUploadFile`：「修改评论」弹窗内的 el-upload 通过 :http-request="httpRequestCos" 自定义上传，调用 cosUploadFile(file, 'activity', 'reply') 把评论图片上传到 COS，成功后 handleSuccess 将返回的文件地址写回 replyItem.messageImg；超出 :limit="1" 时 handleExceed 只提示「评论最多上传一张图片！」。该弹窗无模板入口，此上传链路实际不可达。（`src/views/publish/album/albumCommentsList.vue#L232-L235`, `src/views/publish/album/albumCommentsList.vue#L71-L75`, `src/views/publish/album/albumCommentsList.vue#L247-L253`）

- **边界/异常**：created 阶段 query.id 缺失（例如直接从地址栏访问且未带参数） → this.subjectId 为空，if (this.subjectId) 不成立，不发起 /admin/comment/albumComments；replyList 保持空数组、count 为 null，顶部「当前相册:」后为空串。（`src/views/publish/album/albumCommentsList.vue#L125-L131`）
- **边界/异常**：列表接口 /admin/comment/albumComments 返回 res.errno !== 0 → 只执行 this.$message.warning(res.errmsg) 并 return，replyList 与 count 维持上一次的值不做更新。（`src/views/publish/album/albumCommentsList.vue#L161-L163`）
- **边界/异常**：显示切换或删除接口返回非 0 errno → 仅弹出 warning 提示 res.errmsg，不调用 getReplyList()，列表保持原样，按钮文案也不会因本地状态被改写。（`src/views/publish/album/albumCommentsList.vue#L144-L149`, `src/views/publish/album/albumCommentsList.vue#L182-L189`）
- **边界/异常**：模板 L33 的「修改」按钮已被注释掉，updateReply 没有任何模板绑定 → 「修改评论」弹窗（vis）无入口、不可达；其内部的 confirmUpdateReply（/admin/activity_reply/update）、httpRequestCos（COS 上传）、handleRemove、handleSuccess、handlePictureCardPreview 均为死代码，无法通过界面触发。（`src/views/publish/album/albumCommentsList.vue#L33-L35`, `src/views/publish/album/albumCommentsList.vue#L194-L206`）
- **边界/异常**：评论图片上传超过 :limit="1" 的限制 → 触发 handleExceed，只提示「评论最多上传一张图片！」，第二个文件不会被加入 fileList。（`src/views/publish/album/albumCommentsList.vue#L71-L75`, `src/views/publish/album/albumCommentsList.vue#L251-L253`）
- **边界/异常**：后端未返回展开区数据（props.row.comments 为空或 undefined） → 展开行内的评论子表为空表，没有「删除」「显示/不显示」按钮可点，无法对该相册图做任何评论操作。（`src/views/publish/album/albumCommentsList.vue#L12`, `src/views/publish/album/albumCommentsList.vue#L32-L40`）
- **边界/异常**：任一请求在 HTTP/网络层失败（非业务 errno 非 0，如断网、超时、5xx） → 全局 axios 响应拦截器先 ELEMENT.Message 提示「后台不能连接，请检查网络或联系协会易系统管理员」再 Promise.reject；本页 albumComments / commentOnShow / commentDetlete / $http.post('/activity_reply/update') 四处调用都没有 .catch，因此 .then 不执行并产生未捕获 rejection：列表保持旧数据、切换/删除不刷新也不改本地行状态。另外 verifyReply / delReply 的 $confirm 被取消时 Element MessageBox 以 'cancel' reject，同样没有 catch，也会形成未捕获 rejection（界面无额外反馈）。（`src/plugins/axios.js#L177-L196`, `src/views/publish/album/albumCommentsList.vue#L141-L150`, `src/views/publish/album/albumCommentsList.vue#L177-L190`, `src/views/publish/album/albumCommentsList.vue#L212-L225`）

## 八、待核实项与不确定性

- **[other]**（`refId=new__albumCommentsList__c004__update`）：/admin/activity_reply/update 在后端契约中未匹配到对应路由（UNMATCHED_FRONTEND_ONLY），且其触发弹窗因「修改」按钮被注释而无入口，实际运行不会发出该请求；请求体字段 id/shId/message/messageImg 仅取自源码中的 $http.post 字面量与 getShId() 调用。（`src/views/publish/album/albumCommentsList.vue#L208-L217`）
- **[runtime_dependent]**（`refId=None`）：列表行上的 onShow、comments、photo、messageImg、jobName 等字段完全依赖 /admin/comment/albumComments 的响应结构；脚本只对 username 执行 unescape 处理、其余字段原样透传，字段语义无法仅从前端切片进一步确认。（`src/views/publish/album/albumCommentsList.vue#L161-L171`）
