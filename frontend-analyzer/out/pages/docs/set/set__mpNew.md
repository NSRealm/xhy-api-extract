# `/set/mpNew` — 设置管理 > 公众号文章搬运

- **`pageId`**：`set__mpNew` · **菜单域**：`set` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/set/gzhSet/mpNew.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3765-L3773`

## 一、页面概览

「公众号文章搬运」页（/set/mpNew）位于「设置管理 -> 公众号文章搬运」，用于把公众号已发布的图文素材批量搬运为协会官网「新闻动态」文章：顶部显示「当前公众号：{{ nickName }}」与「已搬运文章：{{ syncCount }}/{{ query.total }}」，支持标题搜索、按搬运状态筛选（未搬运 / 已搬运 / 全部）、「同步刷新」拉取微信公众号素材、勾选行后「搬运到新闻动态」批量搬运，以及行内「发布」到公众号发表记录。公众号身份由路由 query 传入（id=appId、name=昵称），上游入口是「公众号列表」页 auth.vue 操作列的「搬运文章」（goMoveMp）。左侧菜单显隐由后端 res.path 动态重算但不限制 URL 直达。首屏 created 依次（无 await）发起 /admin/infoApp/category/categoryList 取栏目树与 /admin/infoApp/wxMaterial/getMaterials 取素材列表；搬运动作调用 /admin/infoApp/wechatNews/batchGetArticle，同步动作调用 /admin/infoApp/wxMaterial/syncMaterials，行内发布调用 /admin/infoApp/wxMaterial/publishDraft。

## 二、四层权限与入口约束

- **访问入口**：左侧导航「设置管理 -> 公众号文章搬运」可进入 /set/mpNew（菜单显隐见 menuVisibilityRules）；主要业务入口是「公众号列表」页 src/views/set/auth.vue（路由 /set/Auth，meta.title「一键授权」）操作列的「搬运文章」按钮 → goMoveMp(row)，push {path: '/set/mpNew', query: {id: row.appId, name: row.nickname}}；已登录管理员也可直接输入 URL 访问。
- **URL 参数**：id=公众号 appId（读取自 this.$route.query.id，缺省为 ''，作为 getMaterials / syncMaterials / publishDraft / batchGetArticle 的 appId 参数）；name=公众号昵称（读取自 this.$route.query.name），仅用于顶部「当前公众号」展示，不参与请求参数

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/set/mpNew`） · 静态隐藏：`True`
- 静态路由表在 asyncRouterMap 内声明了 meta.hidden: true，但没有配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内（hardcodedHiddenOverrides 为空）
- 运行时由 permission.js 第 42–44 行重算 child.meta.hidden：本路由 meta.adminPerm 为空，因此走 !checkPathExistence(role, route[i].path, path) 分支，按后端返回的 res.path 是否包含 /set/mpNew 计算——后端下发该路径时左侧菜单显示，未下发时隐藏（静态 hidden: true 会被这行覆盖）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 的 whiteList（仅 /printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）内，requiresLogin 为真：缺少 shId / adminId / Authorization 时 beforeEach 直接 next 到 /login
- 登录并拿到后端下发的路由后，getAddRoute 计算 hidden 完毕即 router.addRoutes 全量注册动态路由；beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截（本路由无 meta.adminPerm、无物理路由裁剪），后端菜单是否下发该路径只影响左侧菜单显隐，不构成对 URL 直达的拦截

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部「同步刷新」按钮受 :disabled="syncLoading" 控制：syncFromMp 开始前置 true，成功后 setTimeout 1500ms 才复位；失败分支不复位
- 搬运弹窗内「确认搬运」与「搬运并发布」两个按钮都受 :disabled="moveLoading" 控制：confirmMove 开始前置 true，成功后 setTimeout 1500ms 复位；失败分支不复位
- 表格勾选列 :selectable="selectable" 实现 selectable(row) { let bol = row.hasSync; return !bol }，即已搬运（hasSync 为真）的行复选框禁用；该列虽声明 reserve-selection 且表格带 :row-key="row => row.id"，但 getMaterialNews 成功回调每次都会把 checkMpIdList 置空并在 $nextTick 调 this.$refs.Table.clearSelection()，因此翻页/筛选/查询后勾选实际被清空，不会保留
- 行内「查看」按钮包在 <a v-if="scope.row.url" :href="scope.row.url" target="_blank"> 内：仅当行数据有 url 时显示，点击在新窗口打开公众号原文；「发布」按钮无 v-if / :disabled 守卫
- 表格空数据提示为 empty-text『暂无数据,可点击‘同步刷新’按钮同步,同步过程可能要超过1个小时，请耐心等待同步完成后，再刷新页面查看结果！』
- 搬运弹窗的栏目级联选择器 :props="{ value: 'id', label: 'categoryName', children: 'list', multiple: true, checkStrictly: true }"，支持多选且父子节点可独立勾选；弹窗内固定展示红字提示「若文章没有标题配图，请搬运成功后在新闻动态列表手动上传标题配图」
- 分页每页条数选项来自全局混入 commonMixins 的 pageSizeArrayMixin（[10, 20, 50, 100]，本页无局部 mixins，靠 main.js 的 Vue.mixin(commonMixins) 注入）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 5 条调用分别命中 xhy-info-service 的 /admin/infoApp/wxMaterial/getMaterials、/admin/infoApp/category/categoryList、/admin/infoApp/wxMaterial/syncMaterials、/admin/infoApp/wechatNews/batchGetArticle、/admin/infoApp/wxMaterial/publishDraft 后端契约，authLevelsObserved 为 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager，即均需经 Spring Security 过滤器链校验 Bearer Token；此外全局 Axios 自动注入 shId / branchId 公共参数并附加 MD5 sign + signTimeStamp 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 解构 this.$route.query，把 this.appId 置为 query.id || ''、this.nickName 置为 query.name（纯本地赋值，不发包）。；结果：确定本次操作的公众号 appId 与顶部展示昵称；data() 中并未声明 appId，它是在 created 里直接挂到实例上的非响应式属性。 （证据：`src/views/set/gzhSet/mpNew.vue#L126-L129`, `src/views/set/gzhSet/mpNew.vue#L95-L118`）
2. **[created]** 条件：无条件（created 内第一个接口调用） → 调用 this.getNewsCategoryList()：以 {shId: this.$getShId()} 请求 newsCategoryList（GET /admin/infoApp/category/categoryList），成功后 this.categoryList = res.data || []，作为搬运弹窗里栏目级联选择器的 options。（覆盖 `callId`: set__mpNew__c003__newsCategoryList）；结果：栏目树加载完成，搬运弹窗的「选择动态栏目」级联框才有可选项；res.errno !== 0 时仅 warning 提示，categoryList 保持空数组。 （证据：`src/views/set/gzhSet/mpNew.vue#L131`, `src/views/set/gzhSet/mpNew.vue#L198-L205`）
3. **[created]** 条件：无条件（紧跟 getNewsCategoryList 之后同步发起，两请求之间无 await，异步并发完成） → 调用 this.getMaterialNews()：params 固定带 {size: this.query.size, page: this.query.page, appId: this.appId, title: this.query.title}，仅当 if (this.query.hasSync !== -1) 成立时再追加 params.hasSync，请求 getMaterialNews（GET /admin/infoApp/wxMaterial/getMaterials）。（覆盖 `callId`: set__mpNew__c002__getMaterialNews）；结果：成功时 this.list = res.data.list || []、this.query.total = res.data.total || 0、this.syncCount = res.data.syncCount || 0，并清空 checkMpIdList、在 $nextTick 里执行 this.$refs.Table.clearSelection() 重置勾选；失败仅 warning 提示且不覆盖已有列表。 （证据：`src/views/set/gzhSet/mpNew.vue#L132`, `src/views/set/gzhSet/mpNew.vue#L173-L196`）

## 四、用户核心交互流

### 按标题与搬运状态筛选素材列表（`flow_search_and_filter`）
- **触发入口**：`标题搜索输入框 / 「请选择」搬运状态下拉` / `@input="changeHasSync" / @change="changeHasSync"（选项：未搬运=0、已搬运=1、全部=-1）`（`src/views/set/gzhSet/mpNew.vue#L9-L16`, `src/views/set/gzhSet/mpNew.vue#L163-L166`）
- **前置条件**：标题输入框 maxlength="20" 且带 clearable，无 v-if / :disabled 守卫；搬运状态默认值为 -1（全部），此时不向接口传 hasSync 参数
  1. 条件：无条件 → 触发 changeHasSync()：先把 this.query.page 重置为 1，再调用 getMaterialNews() 重新请求 /admin/infoApp/wxMaterial/getMaterials（源码未做防抖，标题输入框每输入一个字符都会发一次请求）。（`callId`: set__mpNew__c002__getMaterialNews） → 结果：列表按新标题/搬运状态从第一页重查，query.total 与 syncCount 随之更新，并清空勾选（checkMpIdList 置空 + clearSelection）。 （`src/views/set/gzhSet/mpNew.vue#L9-L16`, `src/views/set/gzhSet/mpNew.vue#L163-L166`, `src/views/set/gzhSet/mpNew.vue#L173-L196`）

### 勾选待搬运的公众号文章（`flow_select_articles`）
- **触发入口**：`表格多选列（表头全选 / 行复选框）` / `@select="selectCheckBox" / @select-all="handleSelectionAll"`（`src/views/set/gzhSet/mpNew.vue#L24-L29`, `src/views/set/gzhSet/mpNew.vue#L151-L157`）
- **前置条件**：只对未搬运的行可勾选：:selectable="selectable"，selectable(row) 返回 !row.hasSync，因此 hasSync 为真（已搬运）的行复选框禁用；勾选列声明 reserve-selection 且表格带 row-key，但每次 getMaterialNews 成功都会在 $nextTick 调 this.$refs.Table.clearSelection() 并清空 checkMpIdList，翻页/筛选后已勾选行实际被清空
  1. 条件：无条件（行可勾选时） → 选中/取消选中时触发 selectCheckBox(selection)，表头全选时触发 handleSelectionAll(val)；两者都把 this.checkMpIdList 更新为当前选中行的 id 数组（val.map(item => item.id)）。 → 结果：checkMpIdList 非空后，「搬运到新闻动态」按钮才会通过 moveDialog 的前置校验进入搬运弹窗。 （`src/views/set/gzhSet/mpNew.vue#L24-L29`, `src/views/set/gzhSet/mpNew.vue#L151-L157`, `src/views/set/gzhSet/mpNew.vue#L185-L195`）

### 从微信公众号同步素材（同步刷新）（`flow_sync_from_mp`）
- **触发入口**：`同步刷新` / `@click="syncFromMp"（:disabled="syncLoading"）`（`src/views/set/gzhSet/mpNew.vue#L17`, `src/views/set/gzhSet/mpNew.vue#L218-L236`）
- **前置条件**：按钮在 syncLoading 为真时禁用（同一时刻只能发起一次同步）
  1. 条件：无条件 → 先把 this.syncLoading 置 true，再以 {appId: this.appId, shId: this.$getShId()} 调用 syncMaterials（POST /admin/infoApp/wxMaterial/syncMaterials）。（`callId`: set__mpNew__c004__syncMaterials） → 结果：成功时提示「后台正在同步中，可能要超过1个小时，请耐心等待同步完成后，再刷新页面查看结果！」，并在 setTimeout 1500ms 后把 syncLoading 复位为 false；同步是后端异步任务，源码已注释掉同步后的自动刷新（// this.query.page = 1; // this.getMaterialNews();），列表必须手动刷新页面才更新。 （`src/views/set/gzhSet/mpNew.vue#L17`, `src/views/set/gzhSet/mpNew.vue#L218-L236`）

### 把选中的公众号文章搬运到新闻动态（`flow_move_to_news`）
- **触发入口**：`搬运到新闻动态` / `@click="moveDialog"`（`src/views/set/gzhSet/mpNew.vue#L18`, `src/views/set/gzhSet/mpNew.vue#L238-L241`）
- **前置条件**：必须先在表格中勾选文章：moveDialog 前置校验 if (!this.checkMpIdList.length) return this.$message.warning('请先选择要搬运的文章！')；弹窗内必须先选择栏目：confirmMove 前置校验 if (!this.categorySn.length) return this.$message.warning('请选择栏目！')；两个提交按钮在 moveLoading 为真时禁用
  1. 条件：无条件（checkMpIdList 非空时） → 调用 moveDialog()：校验通过后把 this.moveVis 置 true，打开标题为「搬运到新闻动态」的 el-dialog（:close-on-click-modal="false"）。 → 结果：弹窗打开，级联框选项取自 created 拉到的 categoryList，并展示红字提示「若文章没有标题配图，请搬运成功后在新闻动态列表手动上传标题配图」。 （`src/views/set/gzhSet/mpNew.vue#L18`, `src/views/set/gzhSet/mpNew.vue#L65-L84`, `src/views/set/gzhSet/mpNew.vue#L238-L241`）
  2. 条件：无条件（已选择栏目后点击「确认搬运」或「搬运并发布」） → 点击 confirmMove(0)（确认搬运，online=0）或 confirmMove(1)（搬运并发布，online=1），先校验 categorySn 非空，再拼装 params：materialIds = this.checkMpIdList.join(',')、shId = this.$getShId()、online = type、categoryIds = this.categorySn.map(v => v.at(-1)).join(",")（每个选中路径取最后一级栏目 id）、appId = this.appId，并把 this.moveLoading 置 true。 → 结果：两条按钮共用同一提交逻辑，仅 online 取值不同（0 只搬运、1 搬运并同时发布）。 （`src/views/set/gzhSet/mpNew.vue#L80-L81`, `src/views/set/gzhSet/mpNew.vue#L243-L254`）
  3. 条件：无条件（参数拼装完成后） → 调用 batchGetArticle(params)（POST /admin/infoApp/wechatNews/batchGetArticle，表单体提交 materialIds / shId / online / categoryIds / appId）。（`callId`: set__mpNew__c005__batchGetArticle） → 结果：成功时关闭弹窗（moveVis = false）、提示「后台正在努力搬运中，稍后刷新页面查看结果！」并在 setTimeout 1500ms 后复位 moveLoading；搬运为后端异步任务，源码注释掉了搬运后的自动刷新（// this.query.page = 1; // this.getMaterialNews();），列表需重新刷新查看。 （`src/views/set/gzhSet/mpNew.vue#L255-L266`）

### 把单篇文章发布到公众号发表记录（`flow_publish_draft`）
- **触发入口**：`发布` / `@click="clickPublishDraft(scope.row)"`（`src/views/set/gzhSet/mpNew.vue#L53`, `src/views/set/gzhSet/mpNew.vue#L136-L149`）
- **前置条件**：前置守卫 if (!this.appId || !row.mediaId) return：appId 或行 mediaId 缺失时静默 return，连确认框都不弹；必须通过 this.$confirm('发布文章到发表记录，内容可被自定义菜单、自动回复、合集引用、也可用于公开传播，不会群发，不占用发布数量，您确定要发布吗？', '提示', {type: 'warning'}) 二次确认
  1. 条件：仅在 this.appId 与 row.mediaId 都存在时 → 弹出 $confirm 二次确认框（文案说明不发群发、不占用发布数量）；点击取消则 .then 不执行、不发请求。 → 结果：确认后进入发布请求；点击取消会让 $confirm 返回的 Promise 以 'cancel' reject、源码未接 .catch（控制台出现未处理 rejection），.then 不执行、不发请求。 （`src/views/set/gzhSet/mpNew.vue#L136-L141`）
  2. 条件：仅在用户点击确认后 → 调用 publishDraft({appId: this.appId, articleId: row.mediaId})（POST /admin/infoApp/wxMaterial/publishDraft，表单体提交 appId / articleId）。（`callId`: set__mpNew__c001__publishDraft） → 结果：按 this.$message[res.errno === 0 ? 'success' : 'warning'](res.errmsg) 提示发布结果；页面不主动刷新列表（不改变行 hasSync 显示）。 （`src/views/set/gzhSet/mpNew.vue#L141-L148`）

### 翻页与切换每页条数（`flow_material_pagination`）
- **触发入口**：`分页器（页码 / 每页条数）` / `@current-change="handleCurrentChange" / @size-change="handleSizeChange"`（`src/views/set/gzhSet/mpNew.vue#L58-L62`, `src/views/set/gzhSet/mpNew.vue#L207-L216`）
- **前置条件**：query.page / query.size 由 :current-page.sync 与 :page-size.sync 先行同步
  1. 条件：无条件 → handleCurrentChange(page) 把 this.query.page 置为传入页码后调用 getMaterialNews()；handleSizeChange(size) 先把 this.query.page 重置为 1、this.query.size 置为新值，再调用 getMaterialNews()；两者都请求 /admin/infoApp/wxMaterial/getMaterials。（`callId`: set__mpNew__c002__getMaterialNews） → 结果：列表按新分页参数重查，query.total 同步更新，勾选被清空。 （`src/views/set/gzhSet/mpNew.vue#L207-L216`, `src/views/set/gzhSet/mpNew.vue#L173-L196`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnParentPage"`（`src/views/set/gzhSet/mpNew.vue#L19`, `src/views/set/gzhSet/mpNew.vue#L269-L272`）
  1. 条件：无条件 → 调用 returnParentPage()：先 this.$closeTagView() 关闭当前标签页，再 this.$router.go(-1) 返回/回退到上一页。 → 结果：回退到进入本页前的路由（通常是「公众号列表」页 /set/Auth，其操作列「搬运文章」按钮的 goMoveMp 即本页上游入口）。 （`src/views/set/gzhSet/mpNew.vue#L19`, `src/views/set/gzhSet/mpNew.vue#L269-L272`, `src/views/set/auth.vue#L267-L275`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `set__mpNew__c001__publishDraft` | 发布 | `POST /admin/infoApp/wxMaterial/publishDraft` | `fc32c645cd4cc58dbff19a34db3654af62cf4d90251644b80fc85ee0548d1967` | if (!this.appId \|\| !row.mediaId) return; | `src/views/set/gzhSet/mpNew.vue#L142-L145` |
| `set__mpNew__c002__getMaterialNews` | getMaterialNews | `GET /admin/infoApp/wxMaterial/getMaterials` | `249fe5a265e440f8303506ced69dd1bd93919286e68c30ec9863a91af0bf1335` | - | `src/views/set/gzhSet/mpNew.vue#L185` |
| `set__mpNew__c003__newsCategoryList` | getNewsCategoryList | `GET /admin/infoApp/category/categoryList` | `ccf783395dc51fb1808de0d85041086b85fe6b8c15f8f66695d149002b4ee1a4` | - | `src/views/set/gzhSet/mpNew.vue#L199-L201` |
| `set__mpNew__c004__syncMaterials` | 同步刷新 | `POST /admin/infoApp/wxMaterial/syncMaterials` | `d1e721f5f5a8e5317e902b1938c98f81137894ec3de0bfc9efdc9af299b16b3c` | - | `src/views/set/gzhSet/mpNew.vue#L225` |
| `set__mpNew__c005__batchGetArticle` | 确认搬运 | `POST /admin/infoApp/wechatNews/batchGetArticle` | `bd1ea78c5ac42216d9f481949adb1b3bf6857f861e65b6edadfa07411c11de42` | if (!this.categorySn.length) return this.$message.warning('请选择栏目！'); | `src/views/set/gzhSet/mpNew.vue#L255` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `set__mpNew__c002__getMaterialNews` | `data.list` | `list` | 是 | - | `src/views/set/gzhSet/mpNew.vue#L188` |
| `set__mpNew__c002__getMaterialNews` | `data.total` | `total` | 是 | - | `src/views/set/gzhSet/mpNew.vue#L189` |
| `set__mpNew__c002__getMaterialNews` | `data.syncCount` | `syncCount` | 是 | - | `src/views/set/gzhSet/mpNew.vue#L190` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/set/gzhSet/mpNew.vue#L271`）

## 七、副作用与异常边界

- **[external_link]** `scope.row.url（新窗口打开公众号原文）`：表格「操作」列的「查看」按钮包在 <a v-if="scope.row.url" :href="scope.row.url" target="_blank"> 内，点击在浏览器新标签页打开该篇公众号原文，离开本系统但不改变本页状态。（`src/views/set/gzhSet/mpNew.vue#L49-L53`）
- **[route_navigation]** `this.$router.go(-1)（返回/回退上一页）`：「返回」按钮触发 returnParentPage()：先 this.$closeTagView() 关闭当前标签，再 go(-1) 回退一页。（`src/views/set/gzhSet/mpNew.vue#L269-L272`）
- **[other]** `setTimeout(syncLoading / moveLoading 复位)`：syncFromMp 与 confirmMove 成功后各注册一个 1500ms 定时器把 syncLoading / moveLoading 复位为 false，用于避免按钮长期禁用；失败分支不注册定时器。（`src/views/set/gzhSet/mpNew.vue#L229-L231`, `src/views/set/gzhSet/mpNew.vue#L260-L262`）

- **边界/异常**：GET /admin/infoApp/wxMaterial/getMaterials 返回 res.errno !== 0 → getMaterialNews 直接 return this.$message.warning(res.errmsg)，不覆盖 this.list / this.query.total / this.syncCount，也不清空勾选（checkMpIdList 与表格 selection 保持原状）。（`src/views/set/gzhSet/mpNew.vue#L185-L195`）
- **边界/异常**：GET /admin/infoApp/category/categoryList 返回 res.errno !== 0 → 仅 this.$message.warning(res.errmsg)，this.categoryList 保持空数组，搬运弹窗里的栏目级联选择器没有可选项，后续 confirmMove 必然被 categorySn 为空的前置校验拦住。（`src/views/set/gzhSet/mpNew.vue#L198-L205`, `src/views/set/gzhSet/mpNew.vue#L243-L244`）
- **边界/异常**：点击行内「发布」但 !this.appId || !row.mediaId 成立 → clickPublishDraft 直接 return，既不弹 $confirm 二次确认、也不发请求，且没有任何提示。（`src/views/set/gzhSet/mpNew.vue#L136-L137`）
- **边界/异常**：未勾选文章就点「搬运到新闻动态」 → if (!this.checkMpIdList.length) return this.$message.warning('请先选择要搬运的文章！')，弹窗不打开。（`src/views/set/gzhSet/mpNew.vue#L238-L241`）
- **边界/异常**：已在搬运弹窗内但未选择栏目就点「确认搬运」/「搬运并发布」 → if (!this.categorySn.length) return this.$message.warning('请选择栏目！')，不发起 /admin/infoApp/wechatNews/batchGetArticle，moveLoading 也不会被置 true。（`src/views/set/gzhSet/mpNew.vue#L243-L255`）
- **边界/异常**：syncMaterials 或 batchGetArticle 返回 res.errno !== 0（业务失败） → 失败分支直接 return this.$message.warning(res.errmsg)，跳过成功分支里的 setTimeout 复位，因此 syncLoading / moveLoading 会一直保持 true，对应按钮持续禁用（搬运弹窗此时仍开着，只能点「取消」关闭）直到刷新页面重进。（`src/views/set/gzhSet/mpNew.vue#L224-L235`, `src/views/set/gzhSet/mpNew.vue#L254-L266`）
- **边界/异常**：任一接口在 HTTP/网络层失败（axios 响应拦截器 reject，而不是拿到业务 errno） → 本页 5 个接口调用（getMaterialNews、newsCategoryList、syncMaterials、batchGetArticle、publishDraft）都只写了 .then、没有 .catch：非 401/556 的 HTTP 异常会由 axios 响应拦截器先弹「后台不能连接，请检查网络或联系协会易系统管理员」再 Promise.reject，页面侧成为未捕获 Promise rejection，列表与 loading 状态不更新（syncLoading / moveLoading 同样停在 true）；HTTP 401/556 由拦截器走 handleSessionExpiration（清会话、提示「登录过期，请重新登录！」、1 秒后跳 /login）。（`src/plugins/axios.js#L78-L128`, `src/plugins/axios.js#L177-L196`, `src/views/set/gzhSet/mpNew.vue#L185`, `src/views/set/gzhSet/mpNew.vue#L225`）
- **边界/异常**：任一接口返回业务 errno 401/556 或 496（HTTP 200、res.errno 为特殊业务码） → 全局 axios 响应拦截器在成功分支先按特殊 errno 处理：401/556 触发 handleSessionExpiration（提示「登录过期，请重新登录！」、清会话、1 秒后跳 /login）；496 弹出「网站已升级，请点击确认刷新页面！」并在确认后 location.reload()。页面自身按 res.errno !== 0 的 warning 提示（publishDraft 为 warning 分支）仍会继续执行，即在跳转/刷新前与全局提示同时出现。（`src/plugins/axios.js#L160-L175`, `src/plugins/axios.js#L78-L128`）
- **边界/异常**：同步刷新或搬运成功后 → 源码把 this.query.page = 1 与 this.getMaterialNews() 都注释掉了（// this.query.page = 1; // this.getMaterialNews();），页面不会自动刷新列表，需手动刷新页面或再次触发查询才能看到结果。（`src/views/set/gzhSet/mpNew.vue#L233-L234`, `src/views/set/gzhSet/mpNew.vue#L264-L265`）
- **边界/异常**：行数据 hasSync 为真（已搬运） → selectable(row) 返回 !row.hasSync 即 false，该行复选框禁用，无法再次勾选搬运；状态列同时用橙色文字显示「已搬运」。（`src/views/set/gzhSet/mpNew.vue#L28-L29`, `src/views/set/gzhSet/mpNew.vue#L40-L46`, `src/views/set/gzhSet/mpNew.vue#L168-L171`）
- **边界/异常**：方法 changeCheck（把 checkMpIdList 过滤掉空值） → 模板未绑定该方法的任何事件：全模板无 changeCheck 引用，属死代码、不可达、无入口（勾选逻辑实际由 selectCheckBox / handleSelectionAll 承担）。（`src/views/set/gzhSet/mpNew.vue#L159-L161`, `src/views/set/gzhSet/mpNew.vue#L24-L29`）
- **边界/异常**：首屏时 this.query.title 尚未赋值（data 中 query 只有 page / size / hasSync / total） → 首次 getMaterialNews 的 params.title 为 undefined，是否随 GET 参数下发取决于 axios 序列化行为（通常会剔除 undefined）；用户一旦在标题框输入才真正带 title。（`src/views/set/gzhSet/mpNew.vue#L102-L107`, `src/views/set/gzhSet/mpNew.vue#L173-L179`）
- **边界/异常**：created 中 this.appId 的赋值方式 → appId 未在 data() 中声明，而是在 created 里直接写到组件实例上，因此它不是响应式数据（不参与视图更新），只用于请求参数与 clickPublishDraft 的前置守卫。（`src/views/set/gzhSet/mpNew.vue#L95-L118`, `src/views/set/gzhSet/mpNew.vue#L126-L129`）
- **边界/异常**：搬运弹窗点击「取消」（@click="moveVis = false"） → 仅关闭弹窗，不重置 categorySn 与 checkMpIdList，也不发起任何请求；再次打开弹窗会沿用上次的栏目选择。（`src/views/set/gzhSet/mpNew.vue#L82`, `src/views/set/gzhSet/mpNew.vue#L238-L241`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：categoryIds 由 this.categorySn.map(v => v.at(-1)).join(",") 计算，依赖 el-cascader 多选模式下 v-model 为「路径数组的数组」结构，且 Array.prototype.at 需运行环境支持 ES2022（源码未做 polyfill）；先选父级再选子级时的最终 id 组合属运行时依赖。（`src/views/set/gzhSet/mpNew.vue#L69-L71`, `src/views/set/gzhSet/mpNew.vue#L246-L253`）
- **[other]**（`refId=None`）：syncFromMp 与 confirmMove 注释掉的自动刷新（// this.query.page = 1; // this.getMaterialNews();）说明后端同步/搬运是异步任务：真实完成时间与最终 hasSync、syncCount 变化由后端任务决定，页面侧只发起任务并提示「后台正在…」，无法在前端切片中确认完成时机。（`src/views/set/gzhSet/mpNew.vue#L228-L234`, `src/views/set/gzhSet/mpNew.vue#L257-L265`）
