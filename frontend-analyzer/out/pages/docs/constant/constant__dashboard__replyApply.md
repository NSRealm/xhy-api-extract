# `/dashboard/replyApply` — 首页 > 评论审核

- **`pageId`**：`constant__dashboard__replyApply` · **菜单域**：`constant` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/dashboard/reply/replyApply.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L121-L129`

## 一、页面概览

「评论审核」页（/dashboard/replyApply）是首页模块下的小程序端评论审核工作台，入口为首页「待办事项」的「评论审核」快捷卡片（该卡片位于无分会待办列表，仅 !haveBranch || !branchIdMixin 时渲染，并按 rolePath 判定显示）。该路由位于 constantRouterMap 并静态声明 meta.hidden: true，左侧导航不展示，但登录后可由 URL 直达（不在 whiteList、无 meta.adminPerm）。首屏 created 中 getReplyList() 依默认筛选（filterForm.onShow=0 未通过）请求 /admin/comment/auditList 拉取待审评论，页面提供审核状态与关键词筛选、显示/隐藏审核、删除、投稿评论详情弹窗（含「通 过」、问答明细与视频/图片附件下载），并条件挂载共享组件 xhy-image-preview-viewer 做评论图片大图预览。

## 二、四层权限与入口约束

- **访问入口**：首页「待办事项」的「评论审核」快捷卡片进入：该卡片在 src/views/dashboard/dashboard.vue 第 479 行的无分会待办列表 noBranchTodos 中，模板仅在 !haveBranch || !branchIdMixin 时渲染该列表，卡片 show 由 checkPathExistence(this.rolePath, '/homepage', '/dashboard/replyApply') 决定，点击执行 goRouter(item.path) → this.$router.push('/dashboard/replyApply')（不携带 query）；也可由已登录用户在地址栏直接访问 /dashboard/replyApply。本页无左侧菜单入口，且不读取任何路由 query/params 作为筛选条件。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`False`（路径：`None`） · 静态隐藏：`True`
- 本路由是 constantRouterMap 中 /dashboard 的子路由，静态声明 meta.title「评论审核」与 meta.hidden: true，左侧导航菜单中固定隐藏
- 父级 /dashboard 路由自身同样声明 meta.hidden: true 与 hiddenChildren: true，一级菜单「首页」也不在左侧导航展示
- 该隐藏来自静态路由表声明，不参与 permission.js 第 100 行 getAddRoute(res.path, asyncRouterMap) 按后端菜单路径重算 meta.hidden——该重算只作用于 asyncRouterMap 动态路由，因此后端是否下发该菜单都不改变本页隐藏状态

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由 requiresLogin 且不在 whiteList（/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）内；permission.js 的 beforeEach 在 getShId()、getAdminId()、getAuthorization() 任一缺失时，带 hiddenXhy 查询参数重定向到 /login
- 登录后通过 router.addRoutes 全量注册动态路由；beforeEach 仅按登录态与 to.matched 上的 meta.adminPerm 拦截直达，本路由未声明 meta.adminPerm，不存在管理员级别门槛
- 不依据后端返回的 res.path 做 URL 直达拦截（后端菜单路径只影响第一层菜单显隐），已登录用户可直接在地址栏访问 /dashboard/replyApply

### 2.3 页内控件门控（`uiElementGuards`）
- 审核状态筛选下拉绑定 filterForm.onShow（data 默认 0=未通过），选项「未通过」=0、「已通过」=1，clearable，@change="handleSearch" 选择即查询
- 关键词输入框 placeholder「搜索标题或评论内容」，@keyup.enter.native="handleSearch"、@clear="handleSearch"，右侧 slot="append" 搜索图标按钮 @click="handleSearch"
- 「详情」按钮仅在 scope.row.type === 6（投稿）时渲染；「显示/不显示」按钮仅在 scope.row.type !== 6 时渲染，文案由 scope.row.onShow === 1 ? '不显示' : '显示' 决定，未显示态文字标红（:style="scope.row.onShow === 1 ? '' : 'color: red'"）
- 「评论图片」列缩略图仅在该行 messageImg 为真时渲染（v-if="scope.row.messageImg"），点击 @click="viewer(scope.row.messageImg)" 触发预览；图片地址经 | cosW(100) 处理
- 共享组件 xhy-image-preview-viewer 仅在 showViewer 为真时挂载（v-if="showViewer"），:on-close="closeViewer"、:url-list="previewSrcList"
- 「评论审核」弹窗内容区由 v-if="commentAnswerList.length" 包裹，而弹窗内的「暂无数据」提示写在同一容器下且条件为 v-if="!commentAnswerList.length"，两个条件互斥导致空数据提示实际渲染不出来
- 弹窗附件区按题目 paramType 分支：'fileUpload' 渲染「查看文件」el-link、'video' 渲染「查看视频」与「下载」按钮、['multiUpload','imgUpload'].includes(item.paramType) 渲染 el-image 与「下载原图」

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 4 条接口调用全部命中后端契约（/admin/comment/getSubjectDetail、/admin/comment/onShow、/admin/comment/auditList、/admin/comment/delete），由 Spring Security AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装自动注入 shId / branchId 并附加 MD5 签名与 signTimeStamp 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 中直接调用 getReplyList()：以 shId = this.$getShId()、page=1、size=10 组装参数，再按 if (this.filterForm.onShow !== '' && this.filterForm.onShow !== null && this.filterForm.onShow !== undefined) 追加 onShow（data 默认 0，故首屏必带 onShow=0 表示「未通过」），keyword 为空字符串时不追加；随后调用 commentAuditList 请求 GET /admin/comment/auditList。本页 mixins: [mixin]（src/common/mixin.js）未在 created/mounted 中另行发包，首屏只有这一条请求。（覆盖 `callId`: constant__dashboard__replyApply__c003__commentAuditList）；结果：res.errno !== 0 时 this.$message.warning(res.errmsg) 并提前 return，不覆盖已有 replyList 与 count（首次加载时表格为空）；成功时把 res.data.list 赋给 replyList（逐行 unescape(username) 并按 (this.page - 1) * this.size + i + 1 写入 index），count = res.total * 1 || 0。 （证据：`src/views/dashboard/reply/replyApply.vue#L182-L184`, `src/views/dashboard/reply/replyApply.vue#L243-L270`, `src/api/chamber.js#L130-L132`）

## 四、用户核心交互流

### 按审核状态/关键词筛选并翻页评论审核列表（`flow_filter_and_search`）
- **触发入口**：`审核状态下拉 / 关键词输入框 / 搜索图标按钮 / 分页组件` / `@change="handleSearch"、@keyup.enter.native="handleSearch"、@clear="handleSearch"、@click="handleSearch"、@current-change="handleCurrentChange"`（`src/views/dashboard/reply/replyApply.vue#L5-L8`, `src/views/dashboard/reply/replyApply.vue#L9-L17`, `src/views/dashboard/reply/replyApply.vue#L66-L68`）
- **前置条件**：首屏 created 已完成一次 getReplyList；审核状态下拉 clearable，清空后 filterForm.onShow 为 ''，此时 getReplyList 不再追加 onShow 参数（后端按全部状态返回）
  1. 条件：仅在审核状态下拉触发 change 时 → handleSearch() 先把 this.page 置 1，再调用 getReplyList() 重新请求，onShow 仅在 !== '' 且 !== null 且 !== undefined 时写入参数（`callId`: constant__dashboard__replyApply__c003__commentAuditList） → 结果：列表按审核状态刷新：未通过（onShow=0）或已通过（onShow=1），并重置到第 1 页。 （`src/views/dashboard/reply/replyApply.vue#L273-L276`, `src/views/dashboard/reply/replyApply.vue#L250-L253`）
  2. 条件：仅在关键词输入框回车、点 clear 清空或点击 append 搜索图标时 → 同样进入 handleSearch() → page=1 → getReplyList()，keyword 以 this.filterForm.keyword.trim() 写入 params（`callId`: constant__dashboard__replyApply__c003__commentAuditList） → 结果：按标题或评论内容关键词重新过滤列表，与审核状态条件同时生效。 （`src/views/dashboard/reply/replyApply.vue#L9-L17`, `src/views/dashboard/reply/replyApply.vue#L254-L256`）
  3. 条件：仅在分页组件 current-change 触发时 → handleCurrentChange(page) 设置 this.page 后调用 getReplyList()（`callId`: constant__dashboard__replyApply__c003__commentAuditList） → 结果：翻页后表格整体替换，index 按 (this.page - 1) * this.size + i + 1 重算，count 更新为 res.total * 1 || 0。 （`src/views/dashboard/reply/replyApply.vue#L304-L307`, `src/views/dashboard/reply/replyApply.vue#L262-L268`）

### 查看评论图片大图（`flow_preview_comment_image`）
- **触发入口**：`评论图片缩略图` / `@click="viewer(scope.row.messageImg)"`（`src/views/dashboard/reply/replyApply.vue#L48-L49`）
- **前置条件**：该行 messageImg 非空（缩略图有 v-if="scope.row.messageImg" 守卫）
  1. 条件：无条件 → viewer(url) 把 showViewer 置 true、previewSrcList 置为 [url]，从而挂载共享组件 xhy-image-preview-viewer 并传入 :url-list → 结果：全屏展示该条评论的图片；关闭预览时组件回调 :on-close="closeViewer"，把 showViewer 置 false 卸载预览组件。 （`src/views/dashboard/reply/replyApply.vue#L46-L51`, `src/views/dashboard/reply/replyApply.vue#L70`, `src/views/dashboard/reply/replyApply.vue#L215-L222`）

### 查看投稿评论详情（问答明细）（`flow_work_comment_detail`）
- **触发入口**：`详情` / `@click="workFormDetail(scope.row)"`（`src/views/dashboard/reply/replyApply.vue#L55`）
- **前置条件**：按钮有 v-if="scope.row.type === 6" 守卫，仅「投稿」类型行显示
  1. 条件：无条件 → workFormDetail 为 async：先把 addAnswer 置为 [`姓名：${row.username}`, `评论内容：${row.message}`]，再 await getSubjectDetail({shId: this.$getShId(), subjectId: row.subjectId, type: row.type})；用 res?.data?.questions 与 res?.data?.answer?.answers 按 questionId===id 合并（命中则 {...item, ...v}），随后 this.commentId = row.id || '' 并置 commentByWorkVis = true 打开「评论审核」弹窗（`callId`: constant__dashboard__replyApply__c001__getSubjectDetail） → 结果：await 返回后弹窗按题目顺序渲染问答明细：普通选项直接展示答案文本，fileUpload 显示「查看文件」链接，video 显示「查看视频」链接与「下载」按钮，multiUpload/imgUpload 显示图片与「下载原图」。 （`src/views/dashboard/reply/replyApply.vue#L196-L214`, `src/api/chamber.js#L275-L277`, `src/views/dashboard/reply/replyApply.vue#L72-L141`）

### 在投稿详情弹窗中通过评论审核（`flow_work_pass_comment`）
- **触发入口**：`通 过` / `@click="passCommentByWork"`（`src/views/dashboard/reply/replyApply.vue#L138`）
- **前置条件**：必须先从「详情」进入并完成 getSubjectDetail，commentId 已由 workFormDetail 写入；passCommentByWork 先同步调用 verifyReply({id: this.commentId, onShow: 0}) 拉起二次确认，再把 commentByWorkVis 置 false 关闭投稿详情弹窗
  1. 条件：仅在 confirm 弹窗点击「确定」后（.then 回调） → passCommentByWork() 以 {id: this.commentId, onShow: 0} 调用 verifyReply；verifyReply 内部按 row.onShow === 1 ? -1 : 1 重算 onShow（传入 0 因 0 === 1 为 false 被重算为 1），提示语为 params.onShow === -1 ? 隐藏文案 : 「确定要将该评论显示在小程序端吗？」，确认后 commentOnShow 提交 POST /admin/comment/onShow（`callId`: constant__dashboard__replyApply__c002__commentOnShow） → 结果：按 res.errno === 0 决定 $message.success 或 $message.warning 展示 res.errmsg；成功时再次调用 getReplyList() 刷新审核列表，该评论因 onShow=1 从「未通过」筛选中消失。 （`src/views/dashboard/reply/replyApply.vue#L188-L194`, `src/views/dashboard/reply/replyApply.vue#L225-L241`）

### 直接审核单条评论的显示/隐藏（`flow_toggle_show`）
- **触发入口**：`{{ scope.row.onShow === 1 ? '不显示' : '显示' }}` / `@click="verifyReply(scope.row)"`（`src/views/dashboard/reply/replyApply.vue#L58-L61`）
- **前置条件**：按钮有 v-if="scope.row.type !== 6" 守卫，投稿类型行走「详情」+「通 过」流程，不显示本按钮；params.onShow 由 row.onShow === 1 ? -1 : 1 取反生成，二次确认文案随之切换为隐藏或显示提示
  1. 条件：仅在 confirm 弹窗点击「确定」后 → 以 {id: row.id, onShow: row.onShow === 1 ? -1 : 1} 调用 commentOnShow，提交 POST /admin/comment/onShow（`callId`: constant__dashboard__replyApply__c002__commentOnShow） → 结果：成功提示后调用 getReplyList() 刷新列表，行内按钮在「显示」「不显示」之间切换。 （`src/views/dashboard/reply/replyApply.vue#L225-L241`, `src/api/chamber.js#L125-L127`）

### 删除单条评论（`flow_delete`）
- **触发入口**：`删除` / `@click="delReply(scope.row)"`（`src/views/dashboard/reply/replyApply.vue#L57`）
- **前置条件**：delReply 首行守卫 if (!row.id) return —— 行缺少 id 时直接返回，不弹确认框、不发包；确认框文案「确认删除此评论吗？」，确定按钮「确定」、取消按钮「取消」
  1. 条件：仅在 row.id 为真且确认框点击「确定」后 → 调用 commentDetlete({id: row.id})，提交 POST /admin/comment/delete（`callId`: constant__dashboard__replyApply__c004__commentDetlete） → 结果：按 res.errno === 0 决定 success/warning 提示；成功时 findIndex 后 splice(index, 1) 移除该行；本页不执行 count--、也不重新拉取列表。 （`src/views/dashboard/reply/replyApply.vue#L278-L297`, `src/api/chamber.js#L117-L119`）

### 下载投稿评论的视频与图片附件（`flow_download_attachment`）
- **触发入口**：`下载 / 下载原图` / `@click="downVideo(item)"、@click="downImg(item, aItme, aIndex)"`（`src/views/dashboard/reply/replyApply.vue#L100`, `src/views/dashboard/reply/replyApply.vue#L109-L112`）
- **前置条件**：仅在「评论审核」弹窗内、commentAnswerList 非空且题目 paramType 匹配时可见
  1. 条件：仅在 item.paramType === 'video' 且 item.answerItems[0].answer 非空时 → downVideo(item) 调用 mixin 的 downloadFileMixin({fileUrl: item.answerItems[0].answer, fileExt: 'mp4', fileName: item.questionTitle}) → 结果：windowOpen 默认 true 且非图片地址时 window.open(fileUrl, '_blank') 直接打开下载；consoleH5 iframe 环境下改为复制链接并弹出「请打开浏览器下载」提示。 （`src/views/dashboard/reply/replyApply.vue#L96-L101`, `src/views/dashboard/reply/replyApply.vue#L309-L317`, `src/common/mixin.js#L365-L380`）
  2. 条件：仅在 ['multiUpload', 'imgUpload'].includes(item.paramType) 且 aItme.answer 非空时 → downImg(item, aItme, aIndex) 取 aItme.answer.split('?')[0] 作为 fileUrl，拼接 fileNameTitle = item.questionTitle + '-' + (aIndex + 1)，再调用 mixin 的 downOriginalImgMixin(fileUrl, fileNameTitle)（内部转调 downloadFileMixin） → 结果：按扩展名以 XMLHttpRequest(blob) + a.download 方式下载原图，文件名形如「题目标题-序号.扩展名」。 （`src/views/dashboard/reply/replyApply.vue#L103-L115`, `src/views/dashboard/reply/replyApply.vue#L319-L331`, `src/common/mixin.js#L337-L349`）

### 返回上一页（关闭本页标签）（`flow_return_back`）
- **触发入口**：`返 回` / `@click="returnBack()"`（`src/views/dashboard/reply/replyApply.vue#L19`）
- **前置条件**：筛选条右侧常驻「返 回」按钮，无 v-if / :disabled 守卫
  1. 条件：无条件 → returnBack() 先执行 this.$closeTagView() 关闭当前标签页，再执行 this.$router.go(-1) 回退到上一页 → 结果：返回到上一页（通常为首页工作台），本页标签从标签栏移除。 （`src/views/dashboard/reply/replyApply.vue#L299-L302`, `src/main.js#L53-L55`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `constant__dashboard__replyApply__c001__getSubjectDetail` | 详情 | `GET /admin/comment/getSubjectDetail` | `352cb0d43f46addd39b02eb4b80aa7fd397130599603a7777624d36e8dad9769` | - | `src/views/dashboard/reply/replyApply.vue#L198-L202` |
| `constant__dashboard__replyApply__c002__commentOnShow` | {{ scope.row.onShow === 1 ? '不显示' : '显示' }} | `POST /admin/comment/onShow` | `6950040acff9f77427625cb103d3a5911863b11a6f76c1a3fbcd52df6c587874` | - | `src/views/dashboard/reply/replyApply.vue#L234` |
| `constant__dashboard__replyApply__c003__commentAuditList` | getReplyList | `GET /admin/comment/auditList` | `25de171f51b22f3e807fec2ca7bc8a12e51592eddeae1733f8e8a8ed1559928f` | - | `src/views/dashboard/reply/replyApply.vue#L258` |
| `constant__dashboard__replyApply__c004__commentDetlete` | 删除 | `POST /admin/comment/delete` | `f739da94dbf072c89546cae33b4ebe8fb8c761dd9eb1b180432910ebfbe68565` | if (!row.id) return | `src/views/dashboard/reply/replyApply.vue#L286-L288` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `constant__dashboard__replyApply__c001__getSubjectDetail` | `data.questions` | `questions` | 是 | - | `src/views/dashboard/reply/replyApply.vue#L205` |
| `constant__dashboard__replyApply__c001__getSubjectDetail` | `data.answer.answers` | `answer.answers` | 是 | - | `src/views/dashboard/reply/replyApply.vue#L206` |
| `constant__dashboard__replyApply__c003__commentAuditList` | `data.list` | `list` | 是 | - | `src/views/dashboard/reply/replyApply.vue#L261` |
| `constant__dashboard__replyApply__c003__commentAuditList` | `data.list` | `list` | 是 | - | `src/views/dashboard/reply/replyApply.vue#L267` |
| `constant__dashboard__replyApply__c003__commentAuditList` | `data.total` | `total` | 是 | - | `src/views/dashboard/reply/replyApply.vue#L268` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyImagePreviewViewer__xhyImagePreviewViewer`（`src/components/xhyImagePreviewViewer/xhyImagePreviewViewer.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/dashboard/reply/replyApply.vue#L301`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyImagePreviewViewer__xhyImagePreviewViewer`：点击评论图片缩略图后 viewer(url) 置 showViewer=true，条件挂载共享图片预览组件 xhy-image-preview-viewer，传入 :url-list="previewSrcList" 与 :on-close="closeViewer"。（`src/views/dashboard/reply/replyApply.vue#L70`, `src/views/dashboard/reply/replyApply.vue#L219-L222`）
- **[route_navigation]** `router.go(-1)`：「返 回」按钮触发 returnBack()，先由 $closeTagView() 关闭当前标签页，再 go(-1) 返回上一页。（`src/views/dashboard/reply/replyApply.vue#L299-L302`）
- **[file_export]** `src/common/mixin.js#downloadFileMixin`：投稿详情弹窗中的「下载」「下载原图」经 downVideo / downImg 转调 mixin 的 downloadFileMixin：图片走 XMLHttpRequest(blob)+a.download，非图片走 window.open 新窗口，consoleH5 环境改为复制链接并提示「请打开浏览器下载」。（`src/views/dashboard/reply/replyApply.vue#L309-L331`, `src/common/mixin.js#L337-L349`, `src/common/mixin.js#L365-L380`）
- **[external_link]** `COS 附件地址（el-link target="_blank"）`：弹窗内「查看文件」「查看视频」以 el-link :href="item.answerItems[0].answer" target="_blank" 在新标签页打开 COS 上的投稿附件。（`src/views/dashboard/reply/replyApply.vue#L90-L101`）

- **边界/异常**：getSubjectDetail 返回的答案为空（commentAnswerList.length === 0） → 弹窗内容区整体被 v-if="commentAnswerList.length" 隐藏，其内部 v-if="!commentAnswerList.length" 的「暂无数据」提示永远不会渲染，弹窗只剩「通 过 / 取 消」按钮。（`src/views/dashboard/reply/replyApply.vue#L74`, `src/views/dashboard/reply/replyApply.vue#L133-L141`）
- **边界/异常**：/admin/comment/auditList 返回 res.errno !== 0 → this.$message.warning(res.errmsg) 后立即 return，不覆盖 replyList 与 count，保留上一次列表结果。（`src/views/dashboard/reply/replyApply.vue#L258-L260`）
- **边界/异常**：删除时列表中已找不到该行 id（findIndex 返回 -1） → splice(-1, 1) 会误删列表最后一行；且本页成功删除后不递减 count、不重新拉取列表，总数与表格行数会短暂不一致。（`src/views/dashboard/reply/replyApply.vue#L286-L294`, `src/views/dashboard/reply/replyApply.vue#L164-L165`）
- **边界/异常**：从投稿详情弹窗点击「通 过」（passCommentByWork 传入 onShow: 0） → onShow 被 verifyReply 内的 row.onShow === 1 ? -1 : 1 重算：0 === 1 为 false 故最终下发 onShow=1，确认文案为「确定要将该评论显示在小程序端吗？」，实际效果是显示而非「未通过」。（`src/views/dashboard/reply/replyApply.vue#L188-L194`, `src/views/dashboard/reply/replyApply.vue#L225-L233`）
- **边界/异常**：downImg 中的 if (this.isWorksList) 作品投稿命名分支 → this.isWorksList 与 this.answerList 均未在 data 中声明，取值恒为 undefined（假），单图/组图 + 作品名的自定义文件名分支不可达，fileNameTitle 恒为 `${item.questionTitle}-${aIndex + 1}`。（`src/views/dashboard/reply/replyApply.vue#L319-L331`, `src/views/dashboard/reply/replyApply.vue#L162-L180`）
- **边界/异常**：workFormDetail 内 getSubjectDetail 业务返回 errno !== 0（http.get 仍以完整响应体 resolve）或返回结构缺 data.questions / data.answer.answers，或请求在网络/HTTP 层被 axios 拦截器拒绝 → 业务失败/结构缺失时用可选链 res?.data?.questions || [] 与 res?.data?.answer?.answers || [] 兜底，commentAnswerList 置空数组，commentByWorkVis 仍被置 true，弹窗打开但内容区被 v-if="commentAnswerList.length" 隐藏；若请求在网络/HTTP 层被 axios 拦截器 reject，await 抛出且 workFormDetail 未捕获（async 方法返回 rejected Promise，页面无 catch），commentId 不写入、commentAnswerList 不更新、commentByWorkVis 保持 false，弹窗不会打开，错误提示只来自全局 axios 拦截器。（`src/views/dashboard/reply/replyApply.vue#L196-L214`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：各请求在网络/HTTP 层被 axios 拦截器拒绝，或用户取消二次确认（$confirm 以 'cancel' reject） → 页面各 Promise 链（getReplyList 的 commentAuditList、verifyReply 的 $confirm 与 commentOnShow、delReply 的 $confirm 与 commentDetlete）都只有 .then、没有 .catch：网络失败时 .then 内的提示/刷新/删行逻辑不执行，并产生未处理 Promise rejection（错误提示仅来自全局 axios 拦截器，401/556 走登录过期处理）；取消二次确认同样产生未处理的 'cancel' rejection，不发起请求。（`src/views/dashboard/reply/replyApply.vue#L225-L241`, `src/views/dashboard/reply/replyApply.vue#L258-L269`, `src/views/dashboard/reply/replyApply.vue#L278-L297`, `src/plugins/axios.js#L177-L196`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：共享组件 xhy-image-preview-viewer 仅在 showViewer 为 true 时挂载，本页只传入 :url-list 与 :on-close 两个属性，其内部缩放/切换/关闭交互细节未包含在本页入口切片内。（`src/views/dashboard/reply/replyApply.vue#L70`, `src/components/xhyImagePreviewViewer/xhyImagePreviewViewer.vue#L1-L10`）
- **[runtime_dependent]**（`refId=None`）：投稿附件的下载通道委托给 src/common/mixin.js 的 downloadFileMixin / downOriginalImgMixin：实际走 window.open 新窗口、XMLHttpRequest(blob)+a.download 还是 consoleH5 复制链接，取决于运行时 window.xhyIframeSource 与文件地址是否为图片，无法静态确定。（`src/common/mixin.js#L365-L380`, `src/views/dashboard/reply/replyApply.vue#L309-L331`）
