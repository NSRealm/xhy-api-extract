# `/dashboard/reply` — 首页 > 评论列表

- **`pageId`**：`constant__dashboard__reply` · **菜单域**：`constant` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/dashboard/reply/reply.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L112-L120`

## 一、页面概览

「评论列表」页（/dashboard/reply）是首页模块下的单主题评论管理页，由活动/动态文章/相册/供求列表携带 query（id、title、type）跳入，用于查看并审核某个内容对象在小程序端的评论。该路由位于 constantRouterMap 并静态声明 meta.hidden: true，左侧导航不展示，但登录后仍可由 URL 直达（不在 whiteList、无 meta.adminPerm）。首屏 created 解析 query 后按条件请求 /admin/comment/list，页面提供显示/隐藏审核、删除与分页；模板中的「修改」按钮已被注释，导致修改评论弹窗（含 POST /admin/activity_reply/update 与 COS 图片上传）成为无入口的死代码路径。

## 二、四层权限与入口约束

- **访问入口**：从内容列表带参跳入本页：活动列表 goActivityReply 传 query {id, title, type: 1}；动态文章列表 newsEvents.goCommentList 传 type: 2；相册编辑 chamberAlbumEdit.goComment 传 {id: this.videoId, title, type: 3}；供求列表 supplyDemand.goCommentList 传 type: 4。本页没有独立的左侧菜单入口，也不在首页工作台快捷卡片中。
- **URL 参数**：id=评论主题对象 ID（created 中 this.subjectId = this.$route.query.id）；title=顶部标题文案（this.title = this.$route.query.title）；type=主题类型（data 注释为 1-活动 2-新闻 3-相册 4-供求，模板中 type===2 显示为「当前文章」），this.type = this.$route.query.type * 1 || ''；仅当 this.subjectId && this.type 同时成立时，created 才会调用 getReplyList() 发起列表请求

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`False`（路径：`None`） · 静态隐藏：`True`
- 本路由是 constantRouterMap 中 /dashboard 的子路由，静态声明 meta.title「评论列表」与 meta.hidden: true，左侧导航菜单中固定隐藏
- 父级 /dashboard 路由自身同样声明 meta.hidden: true 与 hiddenChildren: true，一级菜单「首页」也不在左侧导航展示
- 该隐藏来自静态路由表声明，不参与 permission.js 第 100 行 getAddRoute(res.path || [], asyncRouterMap) 按后端菜单路径重算 meta.hidden——该重算只作用于 asyncRouterMap 动态路由，因此后端是否下发该菜单都不改变本页隐藏状态

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由 requiresLogin 且不在 whiteList（/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）内；permission.js 的 beforeEach 在 getShId()、getAdminId()、getAuthorization() 任一缺失时执行 next({path: '/login'})，仅当 getLocal('hiddenXhy') === '1' 时附带 query {type: 1}（并非 hiddenXhy 参数）
- 登录后通过 router.addRoutes 全量注册动态路由；beforeEach 仅按登录态与 to.matched 上的 meta.adminPerm 拦截直达，本路由未声明 meta.adminPerm，不存在管理员级别门槛
- 不依据后端返回的 res.path 做 URL 直达拦截（后端菜单路径只影响第一层菜单显隐），已登录用户可直接在地址栏访问 /dashboard/reply

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部标题按类型分支渲染：v-if="type === 1" 显示「当前活动: {{ title }}」、v-else-if="type === 2" 显示「当前文章」、v-else-if="type === 3" 显示「当前相册」、v-else-if="type === 4" 显示「当前供求」
- 操作列「显示/不显示」按钮文案由 scope.row.onShow === 1 ? '不显示' : '显示' 决定，并用 :style="scope.row.onShow === 1 ? '' : 'color: red'" 把未显示态的文字标红
- 「评论图片」列缩略图仅在该行 messageImg 为真时渲染（v-if="scope.row.messageImg"），图片地址经 | cosW(100) 处理
- 「修改」操作按钮在模板中被 <!-- --> 注释，因此修改评论弹窗 :visible.sync="vis" 无 UI 入口；弹窗内的图片预览弹窗 :visible.sync="imgVis" 仅由 el-upload 的 :on-preview（handlePictureCardPreview）触发，随该弹窗一并不可达

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 4 条调用中 3 条命中 xhy-api 后端契约（/admin/comment/onShow、/admin/comment/list、/admin/comment/delete），由 Spring Security AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；全局 Axios 封装自动注入 shId / branchId 并附加 MD5 签名与 signTimeStamp 请求头。/admin/activity_reply/update 未匹配到后端契约（UNMATCHED_FRONTEND_ONLY），其真实鉴权行为无法从前端源码确认。

## 三、首屏初始化序列

1. **[created]** 条件：无条件执行 query 解析；仅在 this.subjectId && this.type 同时成立时才发起列表请求 → created 中读取 this.$route.query，把 query.title 写入 this.title、query.id 写入 this.subjectId、query.type * 1 || '' 写入 this.type；条件成立后同步调用 getReplyList()，以 subjectId、page=1、size=10、type 为参数请求 GET /admin/comment/list。本页 mixins: [mixin]（src/common/mixin.js）未在 created/mounted 钩子中额外发包，故首屏只有这一条请求，且无多个请求并发。（覆盖 `callId`: constant__dashboard__reply__c002__commentList）；结果：res.errno !== 0 时仅 this.$message.warning(res.errmsg) 并提前 return，不覆盖已有 replyList / count（首屏时表格为空）；成功时把 res.data.list 赋给 replyList（逐行 unescape(username) 并按 (this.page - 1) * this.size + i + 1 写入 index），count 取 res.total || 0。请求 reject 时 then 不执行、页面未注册 .catch，产生未捕获 rejection（axios 插件已先弹出统一错误提示）。 （证据：`src/views/dashboard/reply/reply.vue#L105-L111`, `src/views/dashboard/reply/reply.vue#L133-L152`, `src/api/chamber.js#L121-L123`）

## 四、用户核心交互流

### 分页切换评论列表（`flow_reply_paging`）
- **触发入口**：`分页组件（total, sizes, prev, pager, next）切换页码` / `@current-change="handleCurrentChange"`（`src/views/dashboard/reply/reply.vue#L40-L42`）
- **前置条件**：首屏 created 已按 query 完成一次 getReplyList（表格与分页器均已渲染）
  1. 条件：无条件 → handleCurrentChange(page) 先把 this.page 置为组件回传的页码，再调用 getReplyList()，以 subjectId、page、size=10、type 重新请求 GET /admin/comment/list（`callId`: constant__dashboard__reply__c002__commentList） → 结果：表格整体替换为新一页数据，每行重新计算 index 与 unescape(username)，count 更新为 res.total || 0。 （`src/views/dashboard/reply/reply.vue#L247-L250`, `src/views/dashboard/reply/reply.vue#L141-L151`）

### 审核评论在小程序端的显示/隐藏（`flow_reply_toggle_show`）
- **触发入口**：`{{ scope.row.onShow === 1 ? '不显示' : '显示' }}` / `@click="verifyReply(scope.row)"`（`src/views/dashboard/reply/reply.vue#L32-L35`）
- **前置条件**：「显示/不显示」按钮无 v-if 守卫，列表中每一行都渲染；点击后先弹出二次确认：params.onShow === -1 时提示「确定要从小程序端隐藏该评论吗？」，否则提示「确定要将该评论显示在小程序端吗？」；params.onShow 由 row.onShow === 1 ? -1 : 1 取反生成
  1. 条件：仅在 $confirm 中点击「确定」后（.then 回调） → 用 {id: row.id, onShow: row.onShow === 1 ? -1 : 1} 调用 commentOnShow，提交 POST /admin/comment/onShow（`callId`: constant__dashboard__reply__c001__commentOnShow） → 结果：按 res.errno === 0 选择 $message.success 或 $message.warning 展示 res.errmsg；res.errno === 0 时再调用 getReplyList() 刷新当前页列表，使按钮文案在「显示」与「不显示」间切换。 （`src/views/dashboard/reply/reply.vue#L115-L131`, `src/api/chamber.js#L125-L127`）

### 删除单条评论（`flow_reply_delete`）
- **触发入口**：`删除` / `@click="delReply(scope.row)"`（`src/views/dashboard/reply/reply.vue#L31`）
- **前置条件**：delReply 首行守卫 if (!row.id) return —— 行缺少 id 时直接返回，不弹确认框、不发包；确认框文案「确认删除此评论吗？」，确定按钮「确定」、取消按钮「取消」
  1. 条件：仅在 row.id 为真且确认框点击「确定」后 → 调用 commentDetlete({id: row.id})，提交 POST /admin/comment/delete（`callId`: constant__dashboard__reply__c003__commentDetlete） → 结果：按 res.errno === 0 决定 success/warning 提示 res.errmsg；成功时 findIndex 定位后 splice(index, 1) 移除该行并 this.count--。 （`src/views/dashboard/reply/reply.vue#L154-L176`, `src/api/chamber.js#L117-L119`）
  2. 条件：仅在 (index) % this.limit === 0 成立时 → 执行 this.page-- 并再次调用 getReplyList() 回补上一页数据 → 结果：组件 data 中只声明了 size 而未声明 limit，this.limit 为 undefined，(index) % undefined 恒为 NaN，NaN === 0 不成立，因此页码回补与重新拉列表的分支在当前源码中永不执行（实为死代码）。 （`src/views/dashboard/reply/reply.vue#L166-L174`, `src/views/dashboard/reply/reply.vue#L86-L103`）

### 修改评论弹窗内上传图片并提交修改（`flow_reply_edit_dialog_confirm`）
- **触发入口**：`确 定` / `@click="confirmUpdateReply"`（`src/views/dashboard/reply/reply.vue#L61`）
- **前置条件**：修改评论弹窗 :visible.sync="vis" 只能由 updateReply(row) 置 true 打开，而操作列的「修改」按钮在模板中被注释，因此弹窗无入口、本流程整体为不可达路径；弹窗结构：评论内容 el-input v-model="replyItem.message"（maxlength=500）+ 评论图片 el-upload :http-request="httpRequestCos" :limit="1" list-type="picture-card"；上传第 2 张图片时触发 handleExceed，提示「评论最多上传一张图片！」
  1. 条件：仅在弹窗内通过 el-upload 选择图片时（:http-request 自定义上传通道） → httpRequestCos({file, onSuccess}) 调用 cosUploadFile(file, 'activity', 'reply') 直传 COS，成功回调 onSuccess(res)，再由 :on-success="handleSuccess" 把返回的文件地址写入 this.replyItem.messageImg → 结果：评论图片上传到 COS 并把地址回填到 replyItem.messageImg；:on-remove 触发 handleRemove 时把 replyItem.messageImg 置空，:on-preview 触发 handlePictureCardPreview 时把 imgVis 置 true 打开图片预览弹窗。 （`src/views/dashboard/reply/reply.vue#L50-L57`, `src/views/dashboard/reply/reply.vue#L218-L239`）
  2. 条件：仅在 this.replyItem.message 非空时（否则 return this.$message.warning('请输入评论内容！')） → 用 this.$http.post('/activity_reply/update', {id: this.replyItem.id, shId: getShId(), message: this.replyItem.message, messageImg: this.replyItem.messageImg || ''}) 直接提交，未经 api 模块封装（`callId`: constant__dashboard__reply__c004__update） → 结果：按 res.errno === 0 决定 success/warning 提示；成功时用 splice(index, 1, this.replyItem) 原地替换列表行、vis 置 false 并调用 closeVis() 清空 fileList。 （`src/views/dashboard/reply/reply.vue#L194-L212`, `src/views/dashboard/reply/reply.vue#L214-L216`）

### 返回上一页（关闭本页标签）（`flow_reply_return_back`）
- **触发入口**：`返 回` / `@click="returnBack()"`（`src/views/dashboard/reply/reply.vue#L8`）
- **前置条件**：顶部工具条右侧常驻「返 回」按钮，无 v-if / :disabled 守卫
  1. 条件：无条件 → returnBack() 先执行 this.$closeTagView() 关闭当前标签页，再执行 this.$router.go(-1) 回退到上一页 → 结果：返回到进入本页的来源列表（活动列表 / 动态文章列表 / 相册编辑 / 供求列表），本页标签从标签栏移除。 （`src/views/dashboard/reply/reply.vue#L242-L245`, `src/main.js#L53-L55`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `constant__dashboard__reply__c001__commentOnShow` | {{ scope.row.onShow === 1 ? '不显示' : '显示' }} | `POST /admin/comment/onShow` | `6950040acff9f77427625cb103d3a5911863b11a6f76c1a3fbcd52df6c587874` | - | `src/views/dashboard/reply/reply.vue#L124` |
| `constant__dashboard__reply__c002__commentList` | getReplyList | `GET /admin/comment/list` | `41efd5d70e6bc6b0a01498305e0a5f2c3e3ed256fd7a2700a459cbcf4f7b6da9` | - | `src/views/dashboard/reply/reply.vue#L141` |
| `constant__dashboard__reply__c003__commentDetlete` | 删除 | `POST /admin/comment/delete` | `f739da94dbf072c89546cae33b4ebe8fb8c761dd9eb1b180432910ebfbe68565` | if (!row.id) return | `src/views/dashboard/reply/reply.vue#L162-L164` |
| `constant__dashboard__reply__c004__update` | 确 定 | `POST /admin/activity_reply/update` | `UNMATCHED_FRONTEND_ONLY` | if (!this.replyItem.message) { return this.$message.warning('请输入评论内容！') } | `src/views/dashboard/reply/reply.vue#L198-L203` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `constant__dashboard__reply__c002__commentList` | `data.list` | `list` | 是 | - | `src/views/dashboard/reply/reply.vue#L144` |
| `constant__dashboard__reply__c002__commentList` | `data.list` | `list` | 是 | - | `src/views/dashboard/reply/reply.vue#L149` |
| `constant__dashboard__reply__c002__commentList` | `data.total` | `total` | 是 | - | `src/views/dashboard/reply/reply.vue#L150` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/dashboard/reply/reply.vue#L244`）

## 七、副作用与异常边界

- **[route_navigation]** `router.go(-1)`：「返 回」按钮触发 returnBack()，先由 $closeTagView() 关闭当前标签页，再 go(-1) 返回上一页（内容列表页）。（`src/views/dashboard/reply/reply.vue#L242-L245`）
- **[file_upload_cos]** `src/api/cos.js#cosUploadFile`：修改评论弹窗的 el-upload 使用 :http-request="httpRequestCos" 自定义上传，调用 cosUploadFile(file, 'activity', 'reply') 直传 COS，on-success 回写 replyItem.messageImg（该弹窗本身无入口）。（`src/views/dashboard/reply/reply.vue#L52-L56`, `src/views/dashboard/reply/reply.vue#L218-L222`, `src/api/cos.js#L16`）

- **边界/异常**：地址栏直接访问 /dashboard/reply 且缺少 query.id 或 query.type → created 中 if (this.subjectId && this.type) 不成立，getReplyList() 不执行，表格为空且 count 为 0，页面只渲染空表与 total=0 的分页器。（`src/views/dashboard/reply/reply.vue#L105-L111`, `src/views/dashboard/reply/reply.vue#L40-L42`）
- **边界/异常**：/admin/comment/list 返回 res.errno !== 0 → this.$message.warning(res.errmsg) 提示后立即 return，不覆盖 replyList 与 count，保留上一次结果。（`src/views/dashboard/reply/reply.vue#L141-L143`）
- **边界/异常**：删除时 replyList 中已找不到该行 id（findIndex 返回 -1） → splice(-1, 1) 会把列表最后一行误删，且 this.count-- 仍然执行，造成表格与总数不一致。（`src/views/dashboard/reply/reply.vue#L166-L174`）
- **边界/异常**：删除成功后的页码回补判断 (index) % this.limit === 0 → this.limit 未在 data 中声明（只有 page / size），NaN === 0 恒为 false，this.page-- 与重新拉取列表的逻辑为不可达死代码。（`src/views/dashboard/reply/reply.vue#L167-L175`, `src/views/dashboard/reply/reply.vue#L86-L103`）
- **边界/异常**：updateReply(row)：打开修改评论弹窗的方法 → 模板操作列的「修改」按钮已被 <!-- --> 注释（L30），updateReply 未绑定任何事件、无入口，vis 无法被置 true，因此修改评论弹窗以及其内的 confirmUpdateReply（/admin/activity_reply/update）与 COS 上传均为不可达死代码路径。（`src/views/dashboard/reply/reply.vue#L30`, `src/views/dashboard/reply/reply.vue#L180-L192`, `src/views/dashboard/reply/reply.vue#L194-L212`）
- **边界/异常**：修改评论弹窗内选择第 2 张评论图片 → el-upload 的 :limit="1" 生效并触发 handleExceed，提示「评论最多上传一张图片！」，图片列表不追加。（`src/views/dashboard/reply/reply.vue#L52-L53`, `src/views/dashboard/reply/reply.vue#L237-L239`）
- **边界/异常**：删除 / 显示隐藏的 $confirm 二次确认框被取消或关闭，或 commentList、commentOnShow、commentDetlete、/activity_reply/update 请求被 reject（网络 / HTTP / 会话失效） → 页面各处 Promise 链都只有 .then、没有 .catch：$confirm 取消时以 'cancel' reject，接口请求失败时同样 reject，均产生未捕获 rejection（请求层错误由 axios 拦截器先弹全局提示）；失败路径不改动 replyList / count、不关闭 vis 弹窗，页面没有额外的兜底提示或回滚。（`src/views/dashboard/reply/reply.vue#L121-L131`, `src/views/dashboard/reply/reply.vue#L141-L151`, `src/views/dashboard/reply/reply.vue#L154-L176`, `src/views/dashboard/reply/reply.vue#L194-L212`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：/admin/activity_reply/update 在后端契约中无匹配（UNMATCHED_FRONTEND_ONLY，无 routeIds / services），其真实鉴权级别与服务端字段校验无法从前端源码确认；该调用同时位于「修改」按钮被注释后的不可达路径内。（`src/views/dashboard/reply/reply.vue#L194-L203`）
- **[other]**（`refId=None`）：页面通过 this.$http 直接发包（未经 src/api 模块封装）时，请求头注入、MD5 加签与 401/556 会话过期处理均由全局 axios 插件统一完成，本页切片未展开其内部实现。（`src/views/dashboard/reply/reply.vue#L198-L203`）
