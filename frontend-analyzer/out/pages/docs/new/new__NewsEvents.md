# `/new/NewsEvents` — 信息发布 > 新闻动态

- **`pageId`**：`new__NewsEvents` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/publish/news/newsEvents.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L401-L409`

## 一、页面概览

「新闻动态」页（/new/NewsEvents）位于「信息发布 -> 新闻动态」，是协会新闻文章的分页列表与批量维护工作台。页面在左侧菜单中的显隐由后端返回的 res.path 匹配重算，但本路由未列入 whiteList 且不按后端菜单路径拦截 URL 直达，亦无 adminPerm 级别守卫。首屏按序初始化栏目、引用栏目、已授权公众号、文章标签、管理员与文章来源六类基础数据（其中引用栏目与已授权公众号两个请求只是发起、未阻塞 created 后续步骤），随后由列表、更多搜索、表格、图片选择/裁剪、审批日志等共享组件承担筛选与文章全生命周期操作（编辑/审核/删除/上下线/置顶/上轮播/上头条/外链/公众号预览与同步/批量换栏目/批量换配图/清除配图/导出新闻），并通过 12 处可达跨页跳转衔接新闻浏览列表、智能审校、评论、发布记录、授权设置与导出任务列表（另有 1 条 returnBack 的 $router.go(-1) 无模板入口、不可达）。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「信息发布 -> 新闻动态」进入 /new/NewsEvents；已登录管理员也可在地址栏直接输入该路径访问，并可由其它页面携带 jumpCarryCategorySn 参数跳入以预置栏目筛选。
- **URL 参数**：jumpCarryCategorySn=栏目分类号（created 第 914 行读取 this.$route.query.jumpCarryCategorySn，非空时覆盖 lastCategorySn，实现跨页携带栏目筛选）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/NewsEvents`） · 静态隐藏：`False`
- 该路由是 asyncRouterMap（信息发布）下的子路由，静态声明既无 meta.hidden 也无 meta.adminPerm，且不在 permission.js 的硬编码隐藏名单内
- 左侧菜单显隐由 permission.js getAddRoute 第 42-44 行按后端返回的角色菜单重算：child.meta.hidden = child.meta.adminPerm ? ... : !checkPathExistence(role, route[i].path, path)，即后端返回「信息发布 -> /new/NewsEvents」时菜单项显示、未返回时隐藏；该计算只决定左侧导航是否出现，不参与路由注册与直达判定

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 whiteList 内（isWhiteList: false）；permission.js 第 158-168 行先判断 whiteList，再要求 getShId()、getAdminId()、getAuthorization() 三者齐备，否则 next({path: '/login', query}) 重定向登录页
- 登录后 permission.js 第 180-182 行调用 loadChamberRoutes() 把动态路由全量 addRoutes 注册，beforeEach 的第 170-177 行仅按登录态与 to.matched[].meta.adminPerm 拦截；本路由无 adminPerm、无 proRouter 物理裁剪，因此后端菜单路径只影响左侧菜单显隐，不拦截 URL 直达

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部筛选区：分支机构下拉整块受 v-if="!branchIdMixin && haveBranch" 控制（第 8-19 行）；栏目级联 v-model="categorySnOptions" 始终渲染（第 20-24 行）；标题搜索框 xhy-el-input 受 @input="searchByTit" 驱动（第 27-28 行）
- 更多搜索组件受 v-if="searchFieldList.length" 控制，由 setMoreSearchList() 填充 6 个搜索项后出现（第 31-32 行、第 938-952 行）
- 「更多功能」下拉中「友商动态」项受 v-if="!branchIdMixin" 控制（第 42 行）；「智能审校结果」项受 v-if="proofreadEnabled" 控制（第 44 行），其中 proofreadEnabled = this.checkPathExistence(this.rolePath || [], '/new', '/new/proofread')（第 906-908 行、第 1113-1117 行）
- 批量条由 xhy-table 的 #batch 插槽渲染：「批量智能审校」span 受 v-if="proofreadEnabled" 控制（第 62 行），「清除配图」span 受 v-if="env !== 'prod'" 控制（第 63-65 行），env 取自 config.env（第 763 行）
- 表格列级分支机构闸门：「所属」列 v-if="haveBranch && !branchIdMixin"（第 81 行），「置顶」列 v-if="!branchIdMixin"（第 156 行）；行内「上轮播」「上头条」按钮 v-if="row.publishStatus === 1 && !branchIdMixin"（第 253-256 行）
- 两个弹窗内的分支机构选择项受 v-if="!branchIdMixin && haveBranch" 控制（修改栏目弹窗第 279-290 行、批量搬运弹窗第 329-340 行）
- 标题列按资源类型分流：isOuterArticle(row) || isFileAttach(row) 时渲染 a 外链/附件下载链接（第 100-106 行），v-else-if="isAudioArticle(scope.row)" 渲染音频提示文本（第 107-110 行），其余在 scope.row.visible!==2 时渲染官网预览链接（第 112-115 行）
- 状态列：auditStatus === 1 时渲染「已发布/未发布」el-link（第 179-184 行），且仅在 publishStatus === 1 的嵌套 template 内显示通知、公众号预览、同步到公众号三个图标（第 188-198 行）；auditStatus === 0 显示「未发布」或「审核中(节点名)」（第 201-209 行）；auditStatus === -1 显示「驳回修改」并按 rejectReason 渲染驳回意见 tooltip（第 210-217 行）
- 行内操作区外层 gate 为 row.isReference !== 1（第 225 行）；「审核」按钮需 row.processId && processUserBo && hasCurUser(row.processUserBo.userIds) && !(processUserBo.nodeType === 'end' || processUserBo.nodeType === 'start')，不满足时降级渲染「编辑」（第 229-234 行）；「查看」「审批记录」需 row.processId（第 248-249 行）；「上线/下线」需 row.auditStatus === 1（第 251-252 行）；「外链」需 row.auditStatus === 1 && !isAudioArticle(row)（第 257 行）
- 「修改发布终端」弹窗中 canModifyTerm 为假时显示红字提示且「确 定」按钮 :disabled="!!!canModifyTerm"（第 627-633 行）；上轮播弹窗的「同时上官网的视图轮播」复选框受 v-if="slideEligible" 控制（第 695 行）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：25 · 观测鉴权级别：`allowlist`, `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 30 个调用点中 28 个命中 25 条后端 v1 契约路由（26 个 MATCHED_EXACT + 2 个 MATCHED_TEMPLATE；未命中的两条是 c017 referenceArticles 的 UNMATCHED_FRONTEND_ONLY 与 c029 clearArticlesImg 的 EXTERNAL；25 为去重后的路由数——categoryList 由 c007/c015/c016 三点共用、branchCategory 由 c006/c014 两点共用）：其中 24 条（/admin/infoApp/article/**、/admin/infoApp/category/**、/admin/infoApp/headline/toHomeHeadline、/admin/infoApp/homeSlide/add、/admin/infoApp/web/**、/admin/classification/getList、/admin/chamber_admin/adminList、/admin/interactive/updateArticleViewDisplay 等）由 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份，令牌从 Authorization 头读取并到 Redis 读取会话，租户只认会话里的 shId；仅 /admin/api/getMpInfo 这 1 条命中 allowlist（SecurityConfig 的 web.ignoring().antMatchers(ignorePath) 含 /admin/api/**，跳过本地安全链）而不参与该 Token 校验。全局 Axios 封装在参数缺失时自动补 shId（存在分会身份且未显式传 branchId 时再补 branchId）并附加 sign=md5(genSignStr(data)+timeStamp+secret) 与 signTimeStamp。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件（局部混入 pageStateMixin 的 created，先于组件自身 created 执行） → pageStateMixin 的 created 以 this.$route.fullPath 为 key 读取 Vuex pageCommonState[currentRouteName]，遍历该缓存对象的所有键：仅当组件自身存在同名属性时按 this[key] = 缓存值 ?? this[key] 回填（?? 语义：缓存值为 null/undefined 时不覆盖）。；结果：把上次离开本页时缓存的 page / limit / branchId / publishStatus / lastCategorySn / keyword 等筛选与分页条件恢复到 data，首屏即按上次的筛选态请求；无缓存时保持 data 默认值（page=1、limit=10）。 （证据：`src/common/pageStateMixin.js#L10-L20`, `src/views/publish/news/newsEvents.vue#L742`）
2. **[created]** 条件：无条件 → 声明需要持久化的字段数组 this.needSetDataKeyMixin = ["page", "limit", "branchId", "publishStatus", "lastCategorySn", "keyword"]，随后从 this.$route.query.jumpCarryCategorySn 取跨页携带的栏目号覆盖 this.lastCategorySn（query 为空时保留第 1 步回填的缓存值或空字符串）。；结果：确定本次首屏的栏目筛选基准 lastCategorySn 与需要写回缓存的分页/筛选字段清单；本步不发起网络请求。 （证据：`src/views/publish/news/newsEvents.vue#L911-L914`）
3. **[created]** 条件：无条件 → await this.getCategoryOptions()：当 this.branchId 或混入字段 branchIdMixin 非空时调用 branchCategory({shId, branchId})，否则调用 newsCategoryList({shId}) 并在返回数组末尾 push {categoryName:'未分类文章', categorySn:0}；随后在方法末尾调用 this.requestList() 发起 getNewList（该请求未被 await，created 继续向下执行）。（覆盖 `callId`: new__NewsEvents__c014__branchCategory, new__NewsEvents__c015__newsCategoryList, new__NewsEvents__c020__getNewList）；结果：栏目级联选项 categoryOptions 就绪：本会模式（branchId 与 branchIdMixin 均为空）下按 lastCategorySn 逐 2 位切片得到选中路径并 push 进（初始为空的）categorySnOptions（lastCategorySn 为 0 时切片结果为空、不选中），分会模式下 lastCategorySn 非空则直接置为 [lastCategorySn]、lastCategorySn === 0 时清空 lastCategorySn 与 categorySnOptions；随后 requestList 以 shId/page/size/publishStatus/branchId/tagId/...moreSearchParams 构建参数（lastCategorySn 非空或为 0 时追加 categorySn，keyword 非空时追加 keyword）请求文章列表，成功后在 $nextTick 清空表格选中态、为每行补 index=(page-1)*limit+i+1、把 top 转成「已置顶/未置顶」文案并补 needOpenComment/annexLink，写回 tableData/num/uplineCount 并复位 tableLoading；若 branchCategory/newsCategoryList 返回 errno !== 0 则 getCategoryOptions 提前 return（仅 warning），categoryOptions 不改写且本次 requestList 不发起；该列表请求与后续 created 初始化请求异步并发完成。 （证据：`src/views/publish/news/newsEvents.vue#L1661-L1698`, `src/views/publish/news/newsEvents.vue#L1841-L1884`, `src/views/publish/news/newsEvents.vue#L52-L53`）
4. **[created]** 条件：仅在 this.branchIdMixin 为假（本会身份）时真正发包；分会身份直接 return；方法既非 async 也不 return 内部 .then 的 Promise，created 的 await 立即放行，该请求与第 5 步 getMpInfo、第 6 步 getTagList 的请求并发在途 → await this.getNewsCategoryList()（await 空转，方法体只发起请求、不返回 Promise）：调用 newsCategoryList({shId, publishStatus: 1, parentSn: 13, branchId: 0})，在 .then 回调里用 (res.data || []).filter(item => !item.isExtend) 得到 NewsCategoryList，并把首项 categorySn 写入 this.newsCat。（覆盖 `callId`: new__NewsEvents__c016__newsCategoryList）；结果：异步缓存「新闻动态」父栏目（parentSn=13）下已发布、非扩展的默认引用栏目及默认栏目号 newsCat，不阻塞 created 后续步骤；errno !== 0 时仅 warning 提示且不赋值。 （证据：`src/views/publish/news/newsEvents.vue#L1713-L1728`）
5. **[created]** 条件：无条件（getMpInfo 未 return Promise，await 立即继续） → await this.getMpInfo()：GET /admin/api/getMpInfo（仅带 shId）拉取已授权公众号列表。（覆盖 `callId`: new__NewsEvents__c011__getMpInfo）；结果：res.data 写入 mpList，供后续「公众号预览 / 同步到公众号」弹窗选择公众号；errno !== 0 时 warning(errmsg) 且 mpList 保持空数组，从而使公众号相关入口走「暂无已授权公众号」授权引导分支。 （证据：`src/views/publish/news/newsEvents.vue#L1455-L1463`）
6. **[created]** 条件：无条件 → await this.getTagList()：以 {page: 1, size: 1000, type: 9, shId} 调用 classificationList 拉取文章标签。（覆盖 `callId`: new__NewsEvents__c003__classificationList）；结果：res.data?.list 写入 tagList（最多 1000 条 type=9 标签）；errno !== 0 时先 warning(errmsg) 再继续赋值，标签列表供更多搜索的「文章标签」下拉使用。 （证据：`src/views/publish/news/newsEvents.vue#L980-L993`）
7. **[created]** 条件：无条件 → await this.getAdminList()：GET /admin/chamber_admin/adminList（仅带 shId）拉取管理员列表，并用 item.isAdmin * 1 < 3 过滤掉高级别管理员。（覆盖 `callId`: new__NewsEvents__c002__getUserAdminList）；结果：过滤后的管理员数组写入 allocateAdminList，供更多搜索的「发布人」下拉选项使用。 （证据：`src/views/publish/news/newsEvents.vue#L931-L937`）
8. **[created]** 条件：无条件 → await this.getSourceList()：GET /admin/infoApp/article/sourceList（仅带 shId）拉取文章来源枚举。（覆盖 `callId`: new__NewsEvents__c001__sourceList）；结果：res.data 写入 sourceList，供更多搜索的「文章来源」下拉选项使用。 （证据：`src/views/publish/news/newsEvents.vue#L926-L930`）
9. **[created]** 条件：无条件 → 调用 this.setMoreSearchList() 组装六项高级搜索字段：文章内容（contentKeyword,input）、文章标签（tagId,select，选项取 tagList）、发布状态（publishStatus,select，全部/已发布/未发布）、时间筛选（publishTime,date）、发布人（adminId,select，选项取 allocateAdminList）、文章来源（source,select，选项取 sourceList），写入 this.searchFieldList。；结果：searchFieldList 长度由 0 变为 6，模板中 v-if="searchFieldList.length" 的 more-search 组件随之渲染出「更多搜索」入口；此后用户在组件内点搜索会经 requestListBySearch 汇入列表请求。 （证据：`src/views/publish/news/newsEvents.vue#L938-L952`, `src/views/publish/news/newsEvents.vue#L31-L32`）

## 四、用户核心交互流

### 按分支机构筛选新闻列表（`flow_filter_branch`）
- **触发入口**：`请选择分支机构(默认本会)` / `@change="handleChangeBranch"`（`src/views/publish/news/newsEvents.vue#L9-L11`）
- **前置条件**：整个下拉块仅在 v-if="!branchIdMixin && haveBranch" 成立时渲染（第 8-19 行），即本会身份且协会存在分支机构；选项数据来自 mixin 的 mapGetters branchListMixin，未匹配到分支时 showBranchNameById 回退显示协会名称
  1. 条件：无条件 → handleChangeBranch() 先把 this.page 置 1、清空 categorySnOptions，再调用 getCategoryOptions()：branchId 非空走 branchCategory({shId, branchId})，清空为「默认本会」时走 newsCategoryList({shId})，随后方法末尾调用 requestList() 重新拉列表。 → 结果：栏目级联切换为该分支下的栏目树（分支下无「未分类文章」，若此前选中的是 categorySn=0 会被清空），表格回到第 1 页并按新分支重新请求数据；此步复用的分支/栏目/列表调用与首屏同一调用点，callId 见 lifecycleInit 第 3 步。 （`src/views/publish/news/newsEvents.vue#L1162-L1166`, `src/views/publish/news/newsEvents.vue#L1661-L1698`）

### 按栏目级联筛选新闻列表（`flow_filter_category`）
- **触发入口**：`请选择栏目,默认全部` / `@change="handleChange"`（`src/views/publish/news/newsEvents.vue#L20-L24`）
- **前置条件**：栏目级联选项来自 categoryOptions（本会模式额外追加 {categoryName:'未分类文章', categorySn:0}）
  1. 条件：无条件 → handleChange() 若 moreSearchParams.categorySnOptions 非空则先回填 categorySnOptions；随后取数组末项写入 categorySn、lastCategorySn，首项写入 rootSn，页码置 1，再调用 requestList()。 → 结果：列表按所选最末级栏目（lastCategorySn 非空或为 0 时写入 params.categorySn）重新分页请求，顶部「文章总数」随 count 更新。 （`src/views/publish/news/newsEvents.vue#L1700-L1710`）

### 按标题关键词搜索新闻（`flow_search_by_title`）
- **触发入口**：`搜索标题` / `xhy-el-input @input="searchByTit"`（`src/views/publish/news/newsEvents.vue#L27-L28`）
- **前置条件**：无需前置条件；输入框 clearable，清空即恢复全量标题匹配
  1. 条件：每次输入触发 → searchByTit(val) 把 val 写入 this.newTitle、page 置 1，再调用 requestList()（keyword 非空时写入 params.keyword，走数据库纯标题模糊匹配）。 → 结果：表格回到第 1 页并按新关键词重查；newTitle 同时被 add()/popupDialog_modify 带入 selectNewItem，供编辑页沿用搜索上下文。 （`src/views/publish/news/newsEvents.vue#L1793-L1797`）

### 使用更多搜索（内容/标签/发布状态/时间/发布人/来源）（`flow_more_search`）
- **触发入口**：`更多搜索（more-search 组件内搜索按钮）` / `more-search @requestListBySearch="requestListBySearch"`（`src/views/publish/news/newsEvents.vue#L31-L32`）
- **前置条件**：searchFieldList.length 非 0（created 末尾 setMoreSearchList 后恒为 6），组件才渲染；六个搜索项的选项依赖 tagList / allocateAdminList / sourceList 已由首屏初始化完成
  1. 条件：无条件 → requestListBySearch() 调用 this.$refs.moreSearch?.getRequestMoreParams(this.searchFields || [])，把返回的 searchCondition 与 params 合并写入 this.moreSearchParams，然后调用 handleChange()。 → 结果：更多筛选条件经 moreSearchParams 展开进 requestList 的请求参数（并剔除其中的 categorySnOptions），随后按新条件回到第 1 页请求列表；handleChange 里还会用 moreSearchParams.categorySnOptions 覆盖栏目级联选中值并重算 lastCategorySn/rootSn。 （`src/views/publish/news/newsEvents.vue#L954-L962`, `src/views/publish/news/newsEvents.vue#L1700-L1710`）

### 更多功能菜单的跨页跳转入口（`flow_more_functions_nav`）
- **触发入口**：`更多功能（同步公众号记录 / 搬运公众号文章 / 文章发布记录 / 友商动态 / 导出新闻 / 智能审校结果）` / `el-dropdown @command="moreFunClick"`（`src/views/publish/news/newsEvents.vue#L34-L46`）
- **前置条件**：「友商动态」项仅在 !branchIdMixin 时渲染（第 42 行）；「智能审校结果」项仅在 proofreadEnabled 为真（角色菜单包含 /new/proofread）时渲染（第 44 行）
  1. 条件：仅在 command === 2（同步公众号记录）时 → moreFunClick 调用 goMpMoveLog()，执行 this.$router.push({path: '/new/mpMoveLog'})。 → 结果：离开本页进入「公众号同步记录」页（/new/mpMoveLog）。 （`src/views/publish/news/newsEvents.vue#L1086-L1091`, `src/views/publish/news/newsEvents.vue#L1252-L1257`）
  2. 条件：仅在 command === 3（搬运公众号文章）时 → moreFunClick 调用 batchMove()：先 await handleChangeUpdateSnBranch(this.categorySnUpdateBranchId) 依据当前分支机构加载「选择栏目」选项并清空 categorySnUpdateArr，再把 batchWxNews.vis 置 true 打开「从微信公众号批量搬运文章」弹窗。 → 结果：弹窗内出现所属分支机构下拉（受 !branchIdMixin && haveBranch 控制）、可多选栏目级联、文章地址文本域（一行一个）、「搬运完成后直接上线」开关；此步复用的分支/栏目调用与批量更改栏目同一调用点，callId 见 flow_batch_change_column（branchCategory/newsCategoryList 返回 errno 非 0 时只 warning，categorySnUpdateArr 与 categoryOptionsUpdateSn 保持原值，弹窗仍会打开）。 （`src/views/publish/news/newsEvents.vue#L1092-L1095`, `src/views/publish/news/newsEvents.vue#L1590-L1593`, `src/views/publish/news/newsEvents.vue#L326-L371`）
  3. 条件：仅在 command === 4 且 !branchIdMixin 时 → moreFunClick 调用 copyNew()，执行 this.$router.push({path: '/new/allChamberNews'})。 → 结果：进入友商动态页浏览同行业其它协会已发布文章（分会身份不提供该入口）。 （`src/views/publish/news/newsEvents.vue#L1096-L1099`, `src/views/publish/news/newsEvents.vue#L1565-L1569`）
  4. 条件：仅在 command === 5（导出新闻）时 → moreFunClick 直接把 this.exportNewsVis 置 true，打开「导出新闻」弹窗（不跳页）。 → 结果：弹窗内渲染 el-form（ref="exportForm"、:rules="exportRules"）的日期范围选择器；提交行为见 flow_export_news。 （`src/views/publish/news/newsEvents.vue#L1100-L1103`, `src/views/publish/news/newsEvents.vue#L667-L687`）
  5. 条件：仅在 command === 6（文章发布记录）时 → moreFunClick 调用 newsPublishRecord()，执行 this.$router.push({path: '/new/record'})。 → 结果：进入文章发布记录页（跨页无 query 参数）。 （`src/views/publish/news/newsEvents.vue#L1104-L1107`, `src/views/publish/news/newsEvents.vue#L1783-L1787`）
  6. 条件：仅在 command === 7 且 proofreadEnabled 为真时 → moreFunClick 执行 this.$router.push({path: '/new/proofread'})。 → 结果：进入智能审校结果页查看本协会文章的审校结论。 （`src/views/publish/news/newsEvents.vue#L1108-L1110`）

### 从微信公众号批量搬运文章（`flow_batch_move_articles`）
- **触发入口**：`开始搬运` / `@click="batchMoveArticle()"`（`src/views/publish/news/newsEvents.vue#L368-L369`）
- **前置条件**：弹窗由「更多功能 -> 搬运公众号文章」打开，栏目与所属分支已在上一步加载；单选开关「搬运完成后直接上线」对应 batchWxNews.publishStatus（默认 true）
  1. 条件：仅在 categorySnUpdateArr 为空时 → 先 await this.$confirm('栏目为空，将搬运到【未分类】', '提示') 二次确认，再继续。 → 结果：用户确认后继续搬运（不选栏目即落入未分类）；取消则整段搬运逻辑不再执行。 （`src/views/publish/news/newsEvents.vue#L1595-L1598`）
  2. 条件：无条件 → 把文本域按换行拆分、过滤空行并去重得到 arr；arr 为空 warning('请输入文章地址！') 并终止，长度大于 500 warning('最多支持500个文章地址！') 并终止；通过后置 fullscreenLoading=true，逐篇串行 await this.moveArticle(arr[i]) 并在每轮更新 loadingTxt 为「正在搬运: i+1/len , 请耐心等待！」。 → 结果：进入全屏遮罩加载态，逐篇搬运；单篇成功计入 successNum，失败累积红字提示，全部结束后 $alert 汇总「共搬运 N 篇文章，搬运成功: M 篇!」；用户确认 alert 后关闭弹窗、清空 url 并调用 handleChange 刷新列表（$alert 被取消则落入外层 catch，仅清空 url 并复位 fullscreenLoading，弹窗保持打开、不刷新列表）。 （`src/views/publish/news/newsEvents.vue#L1600-L1628`）
  3. 条件：仅在串行循环的每一篇中（单篇失败即返回 -1） → moveArticle(url) 先 POST /admin/infoApp/wechatNews/getArticle（{shId, url}）抓取微信文章正文/标题/发布时间/图片；errno !== 0 直接 resolve(-1)。成功后组装 articleObj：shId、contentUrl（await fullTask.setCosUrl(resUrl.content) 转存 COS）、title、publishTime、foreword（正文去标签后截前 50 字）、publishStatus（batchWxNews.publishStatus * 1）、categoryIds（所选栏目末级 id 数组）、可选 branchId 与 thumbImg（取 resUrl.imgs[0]），再 POST /admin/infoApp/article/add 新增文章；errno !== 0 同样 resolve(-1)。（`callId`: new__NewsEvents__c012__getArticleFromWx, new__NewsEvents__c013__newAdd） → 结果：每篇公众号文章被抓取并落库为本协会草稿/已上线文章（取决于开关），返回 0 计入成功、-1 计入失败清单。 （`src/views/publish/news/newsEvents.vue#L1630-L1655`）
  4. 条件：仅在点击「放弃搬运」时 → batchMoveArticle_cancel() 直接把 this.batchWxNews.vis 置 false 关闭弹窗，已输入的 url 保留在 data 中。 → 结果：中断本次搬运入口，不发起任何抓取或新增请求。 （`src/views/publish/news/newsEvents.vue#L1657-L1659`, `src/views/publish/news/newsEvents.vue#L369`）

### 按日期范围导出新闻并查看导出任务（`flow_export_news`）
- **触发入口**：`确 定` / `@click="handleExportNews"`（`src/views/publish/news/newsEvents.vue#L683-L686`）
- **前置条件**：弹窗由「更多功能 -> 导出新闻」打开 exportNewsVis；表单 validate 通过：exportRules.dateRange 为 [{ required: true, message: '请选择日期范围', trigger: 'change' }]
  1. 条件：仅在 this.$refs.exportForm.validate 回调 valid 为真时 → 解构 dateRange 为 [startTime, endTime]，拼接 exportTitle = `${startTime}至${endTime}的新闻导出`，调用 GET /admin/infoApp/article/exportArticles（{shId, startTime, endTime, exportTitle}）。（`callId`: new__NewsEvents__c030__exportArticles） → 结果：errno === 0 时关闭弹窗并 this.$router.push('/dashboard/exportTaskList') 跳转导出任务列表查看生成进度；errno 非 0 时 warning(errmsg)；请求异常时 error('导出失败')。校验未通过则不发请求。 （`src/views/publish/news/newsEvents.vue#L2284-L2307`, `src/views/publish/news/newsEvents.vue#L896-L900`）
  2. 条件：仅在上一请求 errno === 0 时 → 前端执行 this.$router.push('/dashboard/exportTaskList') 跳转导出任务列表页。 → 结果：离开本页在导出任务列表页查看异步导出结果并下载。 （`src/views/publish/news/newsEvents.vue#L2296-L2299`）

### 新增文章（`flow_add_article`）
- **触发入口**：`添加文章` / `@click="add()"`（`src/views/publish/news/newsEvents.vue#L48`）
- **前置条件**：无按钮级显隐条件（顶部工具条常显）
  1. 条件：无条件 → add() 组装 selectNewItem = {id: '', page: this.page, limit: this.limit}；若 lastCategorySn 非空则带入 categorySn，否则从 categoryOptions 中找 categorySn === 13 的「新闻动态」父栏目并取其 list[0].categorySn；若 newTitle 非空则带入 newTitle；随后 this.$store.commit('selectNewItem', selectNewItem)。 → 结果：编辑页所需的来源分页、栏目与搜索上下文写入 Vuex，供 /new/NewsEventsEdit 读取后返回本页时保持原筛选。 （`src/views/publish/news/newsEvents.vue#L1926-L1946`）
  2. 条件：无条件 → this.$router.push({path: '/new/NewsEventsEdit'})。 → 结果：进入新闻编辑页以新增模式创建文章（无 query，由 Vuex 的 selectNewItem 判定为新增）。 （`src/views/publish/news/newsEvents.vue#L1943-L1945`）

### 进入文章编辑 / 审核 / 查看（`flow_edit_audit_view_article`）
- **触发入口**：`编辑 / 审核 / 查看` / `@click.stop="popupDialog_modify(row)" / popupDialog_modify(row, 'audit') / popupDialog_modify(row, 'look')`（`src/views/publish/news/newsEvents.vue#L229-L234`, `src/views/publish/news/newsEvents.vue#L248`）
- **前置条件**：外层 row.isReference !== 1 才渲染操作组（第 225 行）；「审核」仅在 row.processId && processUserBo && hasCurUser(row.processUserBo.userIds) && !(processUserBo.nodeType === 'end' || processUserBo.nodeType === 'start') 时替换「编辑」出现（第 229-233 行）；「查看」仅在 row.processId 存在时出现（第 248 行）
  1. 条件：仅在渲染的是「编辑」按钮时（type 为 undefined） → popupDialog_modify(row) 组装 selectNewItem = {id: row.id, page, limit}，lastCategorySn 非空时带 categorySn、newTitle 非空时带 newTitle，commit('selectNewItem') 后 push 到 /new/NewsEventsEdit，query 为 {id: row.id}。 → 结果：以编辑模式打开该文章的编辑页（query.id 指定文章，供返回时保持列表上下文）。 （`src/views/publish/news/newsEvents.vue#L1953-L1972`）
  2. 条件：仅在渲染的是「审核」按钮时（type === 'audit'） → 同一方法内 query = {id: row.id, audit: '1'}，并因 type 非空追加 query.type = 'audit'，其余 Vuex 提交逻辑相同。 → 结果：编辑页以审核模式打开当前审批节点待办，可按审核态处理该文章。 （`src/views/publish/news/newsEvents.vue#L1966-L1971`）
  3. 条件：仅在渲染的是「查看」按钮时（type === 'look'） → 同上分支，query 为 {id: row.id, type: 'look'}。 → 结果：编辑页以只读查看模式打开该文章（流程内文章）。 （`src/views/publish/news/newsEvents.vue#L1966-L1971`）

### 修改文章发布终端（官网 / 小程序 / 所有）（`flow_publish_term`）
- **触发入口**：`已发布 / 未发布（状态列 el-link）` / `@click="settingTerm(row)"`（`src/views/publish/news/newsEvents.vue#L179-L184`）
- **前置条件**：状态列该链接仅在 auditStatus === 1 时渲染（外层 v-if）；音频直达文章（isAudioArticle）不允许修改，点击只弹提示不打开弹窗
  1. 条件：仅在 !isAudioArticle(row) 时打开弹窗 → settingTerm(row) 先把 modifyTermVis 置 true、publishTerm 取 row['visible']、modifyTermRow 记当前行，再用 this.$getCategoryItemBySn(row['categorySn'], this.categoryOptions) 计算 canModifyTerm = !!(categoryInfo && categoryInfo['publishTerm'] === 3)；音频文章直接 return this.$message.warning('直达音频文章仅可发布到小程序，不支持修改发布终端')。 → 结果：「修改发布终端」弹窗显示三个单选（所有=3 / 小程序=2 / 官网=1）；所属栏目发布终端不为 3 时显示红字提示「因文章自动继承栏目的发布终端属性，故不支持修改」且确定按钮被禁用。 （`src/views/publish/news/newsEvents.vue#L1578-L1588`, `src/views/publish/news/newsEvents.vue#L619-L635`）
  2. 条件：仅在 publishTerm !== modifyTermRow.visible 时发请求 → onModifyTermSubmit() 调用 POST /admin/infoApp/article/updatePublishTerm（{id: modifyTermRow.id, visible: publishTerm}）。（`callId`: new__NewsEvents__c027__updatePublishTerm） → 结果：errno === 0 时 success('修改成功!')、把行内 visible 就地改为新值并调用 onModifyTermCancel 关闭弹窗；errno 非 0 warning(errmsg)；异常 error('修改失败!')；未做修改时 warning('您没有做任何修改!') 且不发请求。 （`src/views/publish/news/newsEvents.vue#L2159-L2180`）
  3. 条件：仅在点击「取 消」时 → onModifyTermCancel() 关闭弹窗并把 modifyTermRow 置 null。 → 结果：放弃本次发布终端修改，不发起请求。 （`src/views/publish/news/newsEvents.vue#L2154-L2157`, `src/views/publish/news/newsEvents.vue#L632`）

### 设置或取消文章外链（`flow_set_outer_link`）
- **触发入口**：`外链` / `@click.stop="settingOuterLink(row)"`（`src/views/publish/news/newsEvents.vue#L257`）
- **前置条件**：按钮仅在 row.isReference !== 1 && row.auditStatus === 1 && !isAudioArticle(row) 时渲染（第 257 行位于操作组内）
  1. 条件：无条件 → settingOuterLink(row) 打开 modifyOuterLinkVis、记录 modifyOutLinkRow，并把 outerLink 预填为 row['remoteUrl'] || ''。 → 结果：「编辑文章外链」弹窗打开，文本域提示外链生效后点击文章会跳转到该地址、原内容失效。 （`src/views/publish/news/newsEvents.vue#L1190-L1194`, `src/views/publish/news/newsEvents.vue#L638-L652`）
  2. 条件：仅在「原外链非空且新值为空」或「新值非空且与原外链不同」时 → onModifyOuterLinkSubmit() 按分支选提示语（取消外链：'确定取消文章链接到原网络地址，取消后将恢复文章内容显示？'；设置外链：'确定设置文章链接到此网络地址，设置生效后将不再显示文章内容?'）弹 $confirm，确认后调用 POST /admin/infoApp/article/updateOuterLink（{id, remoteUrl: this.outerLink}）。（`callId`: new__NewsEvents__c028__updateOuterLink） → 结果：errno === 0 时 success('设置外链成功！')、关闭弹窗并 requestList() 刷新列表（标题列随 resourceType/remoteUrl 变为外链样式）；否则 warning('设置外链失败！')；无实际变化时 warning('未执行任何操作！') 且直接关闭弹窗。 （`src/views/publish/news/newsEvents.vue#L2187-L2226`）
  3. 条件：仅在点击「取 消」时 → onModifyOuterLinkCancel() 关闭弹窗并把 modifyOutLinkRow 置 null。 → 结果：放弃本次外链编辑，不发起请求。 （`src/views/publish/news/newsEvents.vue#L2182-L2185`, `src/views/publish/news/newsEvents.vue#L649`）

### 删除文章 / 删除引用（`flow_delete_article`）
- **触发入口**：`{{ row.isReference === 1 ? "删除引用" : "删除" }}` / `@click.stop="popupDialog_delete(row)"`（`src/views/publish/news/newsEvents.vue#L238-L240`）
- **前置条件**：操作组外层 gate 为 row.isReference !== 1（第 225 行）
  1. 条件：无条件 → popupDialog_delete(row) 弹 $confirm('确定删除【' + row.title + '】文章吗?')，确认后调用 requestDelete(row)。 → 结果：用户确认后进入真实删除请求；取消则不发请求。 （`src/views/publish/news/newsEvents.vue#L1974-L1982`）
  2. 条件：无条件 → requestDelete(row) 调用 POST /infoApp/article/{row.id}/delete，参数 {shId, isReference: row.isReference, categorySn: row.categorySn}。（`callId`: new__NewsEvents__c021__delete） → 结果：errno == 0 时 success('删除成功！')，按 delUpdatePage({oldPage, data: tableData}) 回退页码后 requestList() 刷新；否则 warning(errmsg)。 （`src/views/publish/news/newsEvents.vue#L1886-L1900`）

### 单篇文章上线 / 下线（`flow_toggle_online`）
- **触发入口**：`{{ row.publishStatus === 1 ? ("下线") : ("上线") }}` / `@click.stop="popupDialog_offline(row)"`（`src/views/publish/news/newsEvents.vue#L251-L252`）
- **前置条件**：按钮仅在 row.auditStatus === 1 时渲染（第 251 行）
  1. 条件：无条件 → popupDialog_offline(row) 按当前 publishStatus 选择提示语（已发布则「您确定要将【标题】下线吗？」，否则「您确定要上线【标题】吗？」）弹 $confirm。 → 结果：确认后进行状态切换请求；取消则保持原状态。 （`src/views/publish/news/newsEvents.vue#L1984-L1999`）
  2. 条件：无条件（按 row.publishStatus === 1 决定 online 传 0 还是 1） → stateChange(online, id) 调用 POST /infoApp/article/online，参数 {id, online}。（`callId`: new__NewsEvents__c019__online） → 结果：errno == 0 时 success('操作成功') 并 requestList() 刷新列表状态；否则 warning(errmsg)。 （`src/views/publish/news/newsEvents.vue#L1827-L1839`）

### 设置 / 取消文章置顶（`flow_top_article`）
- **触发入口**：`{{ row.isTop ? "已置顶" : "未置顶" }}` / `@click="popupDialog_onTop(row)"`（`src/views/publish/news/newsEvents.vue#L156-L165`）
- **前置条件**：「置顶」列仅在 !branchIdMixin 时渲染（第 156 行）；popupDialog_onTop 内部还有 this.branchIdMixin && this.branchIdMixin !== '0' 时直接 return 的兜底
  1. 条件：无条件 → popupDialog_onTop(row) 按 row.isTop 选择提示语（置顶/取消置顶）弹 $confirm，确认后按 row.isTop 调用 this.onTop(row.id, 0) 或 this.onTop(row.id, 1)。 → 结果：确认后进入置顶状态写入请求；取消则保持原置顶状态。 （`src/views/publish/news/newsEvents.vue#L2001-L2017`）
  2. 条件：无条件 → onTop(data, top) 调用 POST /infoApp/article/{data}/onTop，请求体 {top}。（`callId`: new__NewsEvents__c018__onTop） → 结果：errno == 0 时 requestList() 刷新并 success('操作成功')；否则 warning(errmsg)。 （`src/views/publish/news/newsEvents.vue#L1804-L1814`）

### 把文章加入首页头条（`flow_headline`）
- **触发入口**：`上头条` / `@click.stop="popupDialog_headLines(row)"`（`src/views/publish/news/newsEvents.vue#L255-L256`）
- **前置条件**：按钮仅在 row.isReference !== 1 && row.publishStatus === 1 && !branchIdMixin 时渲染（第 255-256 行）
  1. 条件：无条件 → popupDialog_headLines(row) 弹 $confirm（提示添加后需在头条列表继续下一步操作），确认后调用 submit_headLines(row)。 → 结果：确认后发起头条写入；取消则不发请求。 （`src/views/publish/news/newsEvents.vue#L1182-L1188`）
  2. 条件：仅在 params.linkId（即 row.id）非空时 → submit_headLines(row) 组装 {title: row.title, linkId: row.id, shId, type: 2} 并调用 POST /admin/infoApp/headline/toHomeHeadline。（`callId`: new__NewsEvents__c008__addHeadLines） → 结果：errno === 0 时 success('操作成功')（本页不刷新列表）；否则 warning(errmsg)。 （`src/views/publish/news/newsEvents.vue#L1196-L1212`）

### 把文章加入首页轮播（可选同步官网视图轮播）（`flow_slide_home_carousel`）
- **触发入口**：`上轮播` / `@click.stop="popupDialog_slide(row)"`（`src/views/publish/news/newsEvents.vue#L253-L254`）
- **前置条件**：按钮仅在 row.isReference !== 1 && row.publishStatus === 1 && !branchIdMixin 时渲染（第 253-254 行）；「同时上官网的视图轮播」复选框仅在 slideEligible 为真时出现（第 695 行）
  1. 条件：无条件 → popupDialog_slide(row) 记录 slideDialogRow、重置 slideSyncViewCarousel=false 与 slideEligible=false、打开 slideDialogVis，随后直接（无 await，该方法本身非 async）调用 loadSlideViewCarouselEligible() 异步发起 GET /admin/infoApp/web/viewCarouselSyncEligible（{shId}）。（`callId`: new__NewsEvents__c022__getViewCarouselSyncEligible） → 结果：弹窗先以 slideEligible=false 打开（「同时上官网的视图轮播」复选框暂不渲染），资格接口返回后 slideEligible = !!(res.data && res.data.eligible)：协会开通官网视图轮播能力时复选框随后出现，否则保持隐藏；errno !== 0 时直接 return 保持 false，请求异常被 try/catch 吞掉并 console.error，不影响弹窗可用。 （`src/views/publish/news/newsEvents.vue#L2019-L2035`, `src/views/publish/news/newsEvents.vue#L689-L701`）
  2. 条件：无条件（articleId 为空直接 return；slideImg 为空则仅提示） → confirmSlide() 以 slideDialogRow 与 slideSyncViewCarousel 调用 submit_slide(row, syncViewCarousel)：组装 {articleId: row.id, infoType: row.categorySn, slideType: 0, publishStatus: 1, shId, slideImg: row.thumbImg, slideTitle: row.title} 后 POST /admin/infoApp/homeSlide/add。（`callId`: new__NewsEvents__c023__addHomeSlide） → 结果：errno 非 0 时 warning(errmsg) 并保留弹窗；errno === 0 且未勾选同步时关闭弹窗并 success('操作成功')；勾选同步时继续第 3 步。 （`src/views/publish/news/newsEvents.vue#L2037-L2064`）
  3. 条件：仅在 addHomeSlide 成功且 slideSyncViewCarousel 为真时 → 调用 POST /admin/infoApp/web/addArticleToViewCarousel（{shId, articleId: row.id}）把该文章再加入官网视图轮播。（`callId`: new__NewsEvents__c024__addArticleToViewCarousel） → 结果：无论同步成功与否都先关闭弹窗：errno === 0 时 success('操作成功')，否则 warning('已加入小程序轮播，但同步官网视图轮播失败')；抛异常时同样关闭弹窗并给出该降级提示（小程序轮播已生效）。 （`src/views/publish/news/newsEvents.vue#L2065-L2084`）

### 单篇文章公众号预览 / 同步到公众号（`flow_single_sync_mp`）
- **触发入口**：`公众号预览 / 同步到公众号（状态列图标）` / `@click.stop="clickHandleMp('gzhPre', row)" / @click.stop="clickHandleMp('sendGzh', row)"`（`src/views/publish/news/newsEvents.vue#L191-L197`）
- **前置条件**：两个图标位于 auditStatus === 1 且 publishStatus === 1 的嵌套 template 内（第 188-198 行）；mpList（已授权公众号）来自首屏 getMpInfo 调用
  1. 条件：无条件（mpList 为空时转授权引导） → clickHandleMp(clickMpType, row) 先记录 clickMpType；若 mpList 为空则弹 $confirm('暂无已授权公众号，无法预览，要去授权吗？', '提示', {type:'error'}) 并在确认后 this.$router.push({path: '/set/Auth'}) 后 return；否则打开「公众号预览 / 公众号同步」弹窗，回填 gzhObj.row/id、articleType=1、appId=mpList[0].appId，预览模式从 localStorage 读取 gzhPreObj_openId_{shId}，并清空 annexLink、重置 needOpenComment=true、chooseObj.list=[row.thumbImg]，同时清空 mpThumb/mpThumbSmall/mpThumbMini 与 picCrop11/picCrop2351。 → 结果：无授权公众号时把用户引导到公众号授权页；有授权时弹窗以干净状态打开，等待配图与封面选择。 （`src/views/publish/news/newsEvents.vue#L1469-L1501`）
  2. 条件：仅在点击「选择图片」时 → choseMp() 把 this.chooseObj.vis 置 true，唤起共享组件 choose-pic（chooseObj + chooseType="mp"），选图成功回调 chooseSuccess 把图片地址写入 this.mpThumb。 → 结果：公众号配图 mpThumb 就绪；弹窗中「图文封面(7:3)/(1:1)」的「截取配图」按钮因 v-if="mpThumb" 出现。 （`src/views/publish/news/newsEvents.vue#L409`, `src/views/publish/news/newsEvents.vue#L655-L656`, `src/views/publish/news/newsEvents.vue#L1416-L1418`, `src/views/publish/news/newsEvents.vue#L1553-L1555`）
  3. 条件：仅在 mpThumb 非空时点击「截取配图」 → cutMpThumbSmall() 设 cropperObj.autoCropWidth=700、fixedNumber=[7,3] 后打开 cropper-pic；cutMpThumbMini() 设 autoCropWidth=300、fixedNumber=[1,1]。裁剪回调 optSnapshot(res, cInfo) 按 imgAxis/cropAxis 归一化出 x1_y1_x2_y2（保留 6 位小数），autoCropWidth===300 时写 mpThumbMini + picCrop11，===700 时写 mpThumbSmall + picCrop2351。 → 结果：两张公众号封面与对应裁剪坐标就绪，作为后续 sendWxSub 请求的 mpThumb/picCrop2351/picCrop11 参数。 （`src/views/publish/news/newsEvents.vue#L419-L433`, `src/views/publish/news/newsEvents.vue#L1420-L1453`, `src/views/publish/news/newsEvents.vue#L658`）
  4. 条件：仅在点击「发送预览」(clickMpType === 'gzhPre') 或「确定」(clickMpType === 'sendGzh') 时 → handleNewsToMp(handleType) 组装 articleInfoList 与请求参数（shId/type=1/articleType/appId/saveMt/mpThumb/sendTime，有裁剪坐标时追加 picCrop2351、picCrop11）；预览分支追加 openId 与 preview=1 并把微信号写入 localStorage；随后根据 handleType 弹 $confirm 二次确认，再 await this.batchSyncPre(row.id) 做视频过滤预检，通过后调用 submitApiHandleNewsToMp。（`callId`: new__NewsEvents__c009__checkSyncArticle） → 结果：点击前有 appId/配图/7:3 封面/预览微信号四道前置校验；batchSyncPre 返回非 0（用户取消视频过滤确认或接口失败）时整体中止，不发公众号推送。 （`src/views/publish/news/newsEvents.vue#L1508-L1552`, `src/views/publish/news/newsEvents.vue#L1284-L1313`）
  5. 条件：仅在 batchSyncPre 返回 0 时 → submitApiHandleNewsToMp(params, callFun)：先 this.$loading({lock:true, text:'文章发送中，请稍等...'})，再 POST /admin/infoApp/article/sendWxSub(params)；返回后关闭 loading，按 res.errno 选择 success/warning 展示 errmsg。（`callId`: new__NewsEvents__c010__sendWxSub） → 结果：errno === 0 时执行 callFun 关闭公众号弹窗并 requestList() 刷新（hasPreview/hasSync 图标状态随后端变化）；失败仅提示不刷新；请求异常时仅关闭 loading。 （`src/views/publish/news/newsEvents.vue#L1391-L1408`）

### 多篇文章批量同步 / 预览到公众号（多图文）（`flow_batch_sync_mp`）
- **触发入口**：`同步到公众号（批量条）` / `@click="changeBatchOperation(7)"`（`src/views/publish/news/newsEvents.vue#L61`）
- **前置条件**：需先在表格勾选文章（handleSelectionChange 维护 multipleSelection）；mpList 非空，否则弹授权引导
  1. 条件：无条件（未选文章时仅提示；mpList 为空时转授权引导） → changeBatchOperation(7) → mpDialog()：multipleSelection 为空时 warning('请先选择文章！') 并 return；mpList 为空时弹 $confirm('暂无已授权公众号，无法预览，要去授权吗？') 并在确认后 push('/set/Auth')；否则 moveMpList = multipleSelection.slice() 并为每项补 needOpenComment ??= false、annexLink ||= ''，置 mpVis=true、mpAppId=mpList[0].appId。 → 结果：打开「公众号多图文同步」弹窗，按勾选顺序列出文章（可拖拽排序）、逐篇可填原文外链与留言开关，并可选公众号、同步到草稿箱、定时发送。 （`src/views/publish/news/newsEvents.vue#L1054-L1084`, `src/views/publish/news/newsEvents.vue#L1259-L1282`, `src/views/publish/news/newsEvents.vue#L503-L616`）
  2. 条件：仅在点击「选择图片」时 → choseMps() 取 multipleSelection[0] 的 thumbImg 作为 batchThumbObj.list、batchArtImg=false、vis=true，唤起带 needCropper 的 choose-pic（:chooseType="batchThumbObj.batchArtImg ? 'new' : 'mp'"），选图回调 chooseBathThumb 在 batchArtImg 为假时写入 mpThumb。 → 结果：多图文配图 mpThumb 就绪（该配图只用于多图文第一篇文章，需 7:3 尺寸）。 （`src/views/publish/news/newsEvents.vue#L1410-L1415`, `src/views/publish/news/newsEvents.vue#L537`, `src/views/publish/news/newsEvents.vue#L660-L663`）
  3. 条件：仅在点击「预览」(mpPre) 或「同步到公众号」(confirmMp) 时 → handleMultiNewsToMp(syncType)：mpThumb 为空时 warning('请上传多图文配图！')；预览分支用 $prompt 输入关注公众号用户的微信号（回填 localStorage 缓存值，输入校验非空）并写回缓存，同步分支先 $confirm('确定要同步到公众号吗？同步后公众号粉丝将会收到推送文章！')；随后按 moveMpList 组装 articleInfoList 与 params（shId/type=1/articleType=1/preview/appId/mpThumb/saveMt/sendTime），await batchSyncPre(arr.join(',')) 预检后调用 submitApiHandleNewsToMp。 → 结果：校验/预检通过后整体推送多图文；成功时同步分支关闭弹窗并 requestList() 刷新，预览分支保持弹窗；失败仅提示 errmsg。此步复用的预检与发送调用与单篇同步同一调用点，callId 见 flow_single_sync_mp。 （`src/views/publish/news/newsEvents.vue#L1320-L1384`）

### 批量更改文章栏目（含行内栏目编辑入口）（`flow_batch_change_column`）
- **触发入口**：`更改栏目 / 行内栏目编辑图标` / `@click="changeBatchOperation(1)" / @click.stop="editCategoryName(scope.row)"`（`src/views/publish/news/newsEvents.vue#L56`, `src/views/publish/news/newsEvents.vue#L91-L93`）
- **前置条件**：需勾选文章；行内入口会先 clearSelection 再 toggleRowSelection(row, true) 把该行设为唯一选中；修改栏目弹窗内的分支机构下拉仅在 !branchIdMixin && haveBranch 时渲染
  1. 条件：无条件（未选文章时仅提示） → batchChangeColumn()：multipleSelection 为空时 warning('请先选择文章！') 并 return；否则 await handleChangeUpdateSnBranch(this.categorySnUpdateBranchId) —— branchId 非空时调用 GET /admin/infoApp/category/branchCategory（{shId, branchId}），为空时调用 GET /admin/infoApp/category/categoryList（{shId}）；成功（errno === 0）后清空 categorySnUpdateArr 并把 res.data 写入 categoryOptionsUpdateSn；最后打开 categoryVis 弹窗。（`callId`: new__NewsEvents__c006__branchCategory, new__NewsEvents__c007__newsCategoryList） → 结果：「修改栏目」弹窗打开，栏目级联（multiple + checkStrictly）以 `:options="categoryOptionsUpdateSn"` 渲染可选栏目树；errno 非 0 时 warning(errmsg) 且仍会打开弹窗（后续提交可能因栏目为空走「未分类」确认）。 （`src/views/publish/news/newsEvents.vue#L2092-L2096`, `src/views/publish/news/newsEvents.vue#L1168-L1179`, `src/views/publish/news/newsEvents.vue#L276-L303`）
  2. 条件：仅在 categorySnUpdateArr 为空时先二次确认，确认后继续 → optUpdateCategorySn()：未选文章 warning('请先选择文章！')；categorySnUpdateArr 为空时 await this.$confirm('栏目为空，将更改到【未分类】', '提示')；随后组装 {shId, articleIds: 勾选行 id 以逗号拼接, categoryIds: categorySnUpdateArr 各末级 id 以逗号拼接}，categoryIds 为空时删除该字段，再 POST /admin/infoApp/article/updateCategorySn。（`callId`: new__NewsEvents__c026__updateCategorySn） → 结果：按 res.errno 选择 success/warning 展示 errmsg；errno === 0 时关闭弹窗并 requestList() 刷新（勾选行的栏目与新分支归属随之更新）。 （`src/views/publish/news/newsEvents.vue#L2131-L2153`, `src/views/publish/news/newsEvents.vue#L301`）

### 批量更换文章标题配图（`flow_batch_change_thumb`）
- **触发入口**：`更换配图` / `@click="changeBatchOperation(6)"`（`src/views/publish/news/newsEvents.vue#L60`）
- **前置条件**：需勾选文章；batchArtImgUrl 每次打开弹窗时重置为空
  1. 条件：无条件（未选文章时仅提示） → batchChangeArticlesImg()：multipleSelection 为空时 warning('请先选择文章！') 并 return；否则 batchArtImgUrl=''、batchArtImgVis=true 打开「批量更换配图」弹窗。 → 结果：弹窗打开时 batchArtImgUrl 已被置为空串，模板中的 el-image 预览受 v-if="batchArtImgUrl" 控制，因此上传前不显示任何缩略图（即使勾选行已有配图），需点「上传」选图后才出现预览。 （`src/views/publish/news/newsEvents.vue#L2099-L2103`, `src/views/publish/news/newsEvents.vue#L305-L324`）
  2. 条件：仅在点击「上传」时 → clickBatchArtImg() 取勾选行 thumbImg 去重后写入 batchThumbObj.list，置 batchThumbObj.batchArtImg=true、vis=true，唤起 choose-pic（:needCropper="true"、chooseType 因 batchArtImg 为真取 'new'），选图回调 chooseBathThumb 写入 this.batchArtImgUrl。 → 结果：新配图地址在弹窗内以 el-image 预览（cosW(200) 缩略），等待提交。 （`src/views/publish/news/newsEvents.vue#L964-L972`, `src/views/publish/news/newsEvents.vue#L315`, `src/views/publish/news/newsEvents.vue#L660-L663`）
  3. 条件：仅在已勾选文章且 batchArtImgUrl 非空时 → confirmBatchSaveArtImgUrl()：未选文章 warning('请先选择文章！')、未上传配图 warning('请上传文章配图！')；通过后调用 POST /admin/infoApp/article/batchModifyThumbImg（{shId, articleIds: 勾选行 id 数组, thumbImg: batchArtImgUrl}）。（`callId`: new__NewsEvents__c025__batchModifyThumbImg） → 结果：按 res.errno 选择 success/warning 展示 errmsg；成功时关闭弹窗并 requestList() 刷新（列表标题配图列更新为新图）。 （`src/views/publish/news/newsEvents.vue#L2112-L2129`, `src/views/publish/news/newsEvents.vue#L322`）

### 批量清除文章标题配图（仅非生产环境）（`flow_batch_clear_thumb`）
- **触发入口**：`清除配图` / `@click="changeBatchOperation(5)"`（`src/views/publish/news/newsEvents.vue#L63-L65`）
- **前置条件**：入口受 v-if="env !== 'prod'" 控制，生产环境不出现；需勾选文章
  1. 条件：无条件（未选文章时仅提示） → clearArticlesImg()：multipleSelection 为空时 warning('请先选择文章！')；否则弹 $confirm(`确定清除这[N]篇文章的标题配图？`, '警告', {type:'error'})，确认后组装 {shId, articleIds: 勾选行 id 以逗号拼接, delCos: 0}（0=不删除 COS 图片）。 → 结果：确认后进入清除请求；取消则不做任何修改。 （`src/views/publish/news/newsEvents.vue#L2253-L2269`）
  2. 条件：无条件 → 调用 src/api/new.js 导出的 clearArticlesImg(params)：该函数把地址硬编码为绝对 URL https://www.zhipingtech.net/admin/infoApp/article/clearArticlesImg（跨主机固定域名，仍带 /admin 前缀），分析器因此将其标记为 EXTERNAL 而非本仓后端契约路由；成功判据为 res.data.status >= 1。（`callId`: new__NewsEvents__c029__clearArticlesImg） → 结果：status >= 1 时 success('清除成功！') 并 requestList() 刷新；否则 error('清除失败！')；请求异常时 error('清除失败！' + err.stack)。 （`src/views/publish/news/newsEvents.vue#L2270-L2281`, `src/api/new.js#L231-L234`）

### 批量上线 / 下线 / 删除文章（`flow_batch_online_offline_delete`）
- **触发入口**：`上线 / 下线 / 删除（批量条）` / `@click="changeBatchOperation(2)" / (3) / (4)`（`src/views/publish/news/newsEvents.vue#L57-L59`）
- **前置条件**：需勾选文章，否则 batchArticle 内 warning('请先选择文章！') 直接返回；每次操作均需通过 $confirm 二次确认
  1. 条件：仅在 command === 2（上线）或 3（下线）时 → changeBatchOperation 调用 batchArticle('batchOnlineOffline', command === 2 ? 1 : 0)：按 type 取配置（msg 形如「确定要批量上线/下线 N 篇文章吗？」、api=batchOnline、params={online}），$confirm 通过后组装 {shId, articleIds: 勾选行 id 数组, online} 调用 batchOnline。 → 结果：errno !== 0 时 warning(errmsg)；成功时 success('操作成功！') 并 requestList() 刷新列表状态（该批量接口未进入本页 30 条契约调用点）。 （`src/views/publish/news/newsEvents.vue#L1006-L1052`, `src/views/publish/news/newsEvents.vue#L1060-L1066`）
  2. 条件：仅在 command === 4（删除）时 → changeBatchOperation 调用 batchArticle('batchDeleteArticle')：$confirm('确定要批量删除 N 篇文章吗？') 通过后组装 {shId, articleIds} 调用 batchDelete，成功后另按 delUpdatePage 修正页码。 → 结果：成功提示「操作成功！」后刷新列表并回退到有数据的页码；失败 warning(errmsg) 或 error('操作失败！' + err.stack)。 （`src/views/publish/news/newsEvents.vue#L1010-L1013`, `src/views/publish/news/newsEvents.vue#L1043-L1051`, `src/views/publish/news/newsEvents.vue#L1067-L1070`）

### 批量智能审校（`flow_batch_proofread`）
- **触发入口**：`批量智能审校` / `@click="batchProofread"`（`src/views/publish/news/newsEvents.vue#L62`）
- **前置条件**：入口受 v-if="proofreadEnabled" 控制（角色菜单包含 /new/proofread）；proofreadBatching 为真时点击直接忽略（防重复提交，span 另有 is-disabled 样式类）
  1. 条件：无条件 → batchProofread()：先判 proofreadBatching 重入；再遍历 multipleSelection 收集去重后的 row.id，空则 warning('请选择文章')，超过 20 篇 warning('单次最多审校 20 篇')；通过后置 proofreadBatching=true 并调用 POST /admin/infoApp/article/proofread/batch（{articleIds: ids}）。（`callId`: new__NewsEvents__c004__proofreadBatch） → 结果：errno !== 0 时 warning(errmsg)；成功时把 res.data.message（无则回退 '已提交'）作为 success 文案提示；无论成功失败 finally 都把 proofreadBatching 复位，允许再次提交。 （`src/views/publish/news/newsEvents.vue#L1118-L1135`）

### 查看文章阅读（浏览）明细（`flow_view_count_detail`）
- **触发入口**：`浏览次数右侧眼睛图标` / `@click="handle_view(scope.row)"`（`src/views/publish/news/newsEvents.vue#L119-L124`）
- **前置条件**：行数据存在 id 与 title
  1. 条件：无条件 → handle_view(row) 执行 this.$router.push({path: '/new/specRead', query: {id: row.id, title: row.title, type: 'new'}})。 → 结果：跳转到该文章的新闻浏览列表页（/new/specRead 按 query.type='new' 显示「新闻浏览列表」并列出浏览记录），携带文章 id/标题与类型标记供目标页查询。 （`src/views/publish/news/newsEvents.vue#L995-L1004`）

### 修改文章「浏览显示」次数（`flow_view_display_edit`）
- **触发入口**：`浏览显示列数值 + 编辑图标（el-popover）` / `el-popover @hide="saveViewDisplay(scope)"`（`src/views/publish/news/newsEvents.vue#L127-L152`）
- **前置条件**：@after-enter 先把 articleDisplayCount 重置为当前行的 viewDisplay；输入框 maxlength=8 且 oninput 过滤非数字字符
  1. 条件：仅在 row.id 存在且 articleDisplayCount !== row.viewDisplay 时（否则仅清空输入框直接返回） → saveViewDisplay({row, $index: index}) 调用 POST /admin/interactive/updateArticleViewDisplay（{id: row.id, viewDisplay: this.articleDisplayCount, shId}）。（`callId`: new__NewsEvents__c005__updateArticleViewDisplay） → 结果：errno === 0 时把行内 viewDisplay 就地更新并用 tableData.splice(index, 1, row) 触发视图刷新、success('浏览显示已修改')、清空 articleDisplayCount；errno 非 0 时 warning(errmsg)。 （`src/views/publish/news/newsEvents.vue#L1137-L1160`）

### 查看文章审批记录（`flow_approval_log`）
- **触发入口**：`审批记录` / `@click.stop="processDetailList(row)"`（`src/views/publish/news/newsEvents.vue#L249`）
- **前置条件**：按钮仅在 row.isReference !== 1 && row.processId 存在时渲染（第 225/249 行）
  1. 条件：仅在 row?.processId 存在时 → processDetailList(row) 调用 this.$refs['processLogVis'].showProcessLog(row.processId)，唤起页面常驻的共享组件 process-log-vis（process-type="article"）展示该文章流程日志。 → 结果：页内弹层展示审批节点流转记录；组件内部另含 exportProcessLog2Doc 导出能力。processId 为空时方法直接 return，不打开组件。 （`src/views/publish/news/newsEvents.vue#L973-L977`, `src/views/publish/news/newsEvents.vue#L665`）

### 跳转查看文章评论（`flow_comment_list`）
- **触发入口**：`评论` / `@click.stop="goCommentList(row)"`（`src/views/publish/news/newsEvents.vue#L250`）
- **前置条件**：按钮位于 row.isReference !== 1 的操作组内（第 225 行），无其它显隐条件
  1. 条件：仅在 row 非空时 → goCommentList(row) 执行 this.$router.push({path: '/dashboard/reply', query: {id: row.id, title: row.title, type: 2}})。 → 结果：跳转到「评论列表」页（/dashboard/reply）并按 type=2（文章）定位到该文章的评论列表。 （`src/views/publish/news/newsEvents.vue#L1214-L1226`）

### 向会员发送文章通知（`flow_notify_send`）
- **触发入口**：`通知（状态列 icon-xiaoxi）` / `@click.stop="sendMsg(row)"`（`src/views/publish/news/newsEvents.vue#L189`）
- **前置条件**：仅在 auditStatus === 1 && publishStatus === 1（已发布且在审核态下）时渲染该图标（第 179-198 行）
  1. 条件：无条件 → sendMsg(row) 执行 this.$router.push({path: '/notice/msgSend', query: {msgType: 1, id: row.id}})。 → 结果：跳转到消息发送页，以 msgType=1 与文章 id 预置通知内容与关联对象。 （`src/views/publish/news/newsEvents.vue#L1571-L1576`）

### 查询可引用的栏目文章（历史遗留逻辑，当前无界面入口）（`flow_reference_articles_unreachable`）
- **触发入口**：`（无模板入口）引用栏目文章查询` / `newsCatChange() / newsSizeChange() / newsPageChange() → queryReferNews()`（`src/views/publish/news/newsEvents.vue#L1741-L1757`, `src/views/publish/news/newsEvents.vue#L1758-L1779`）
- **前置条件**：模板中不存在绑定 newsCatChange / newsSizeChange / newsPageChange 的元素，也不存在引用文章列表弹窗（newsList/newsCat/referIdList/newsTotal 在 template 内出现 0 次），本链路无界面入口、不可达
  1. 条件：仅当上述未绑定的方法被调用时（正常使用不可达） → queryReferNews() 组装 {shId, page: newsPage, size: newsLimit, sourceCategorySn: newsCat, destCategorySn: lastCategorySn} 后 this.$http.get('/infoApp/article/referenceArticles', params)。（`callId`: new__NewsEvents__c017__referenceArticles） → 结果：errno == '0' 时清空 selectedRow 并把 res.data.list / res.data.total 写入 newsList / newsTotal（这两个字段在模板中不参与渲染）；否则调用 this.message.warning（this.message 未定义，会抛 TypeError）。该接口在后端 v1 契约中亦未匹配到对应路由（UNMATCHED_FRONTEND_ONLY）。 （`src/views/publish/news/newsEvents.vue#L1758-L1779`, `src/views/publish/news/newsEvents.vue#L754-L802`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `new__NewsEvents__c001__sourceList` | getSourceList | `GET /admin/infoApp/article/sourceList` | `f0d51f8f5d56d606072d4e8a2f549cfcfc2754b007fa9344102206cb8ff0082b` | - | `src/views/publish/news/newsEvents.vue#L927` |
| `new__NewsEvents__c002__getUserAdminList` | getAdminList | `GET /admin/chamber_admin/adminList` | `d09b491399c73a760aa2880867b48e8d03d41c85fff3c914d6cab92c46d61963` | - | `src/views/publish/news/newsEvents.vue#L933` |
| `new__NewsEvents__c003__classificationList` | getTagList | `GET /admin/classification/getList` | `965f01305ce57eca1eed12ea263c3adaeace41e3e5ee142ae1e3a17804b2c62b` | - | `src/views/publish/news/newsEvents.vue#L988` |
| `new__NewsEvents__c004__proofreadBatch` | 批量智能审校 | `POST /admin/infoApp/article/proofread/batch` | `a1dfbc301b571247b3ac8ec0e47433ca5eb1621a1e1ec6f6793863ef816fecc1` | if (!ids.length) return this.$message.warning('请选择文章') ; if (ids.length > 20) return this.$message.warning('单次最多审校 20 篇') | `src/views/publish/news/newsEvents.vue#L1128` |
| `new__NewsEvents__c005__updateArticleViewDisplay` | saveViewDisplay | `POST /admin/interactive/updateArticleViewDisplay` | `d515d91dff342d753727fb31d5a0d8fcdd9fac1fb82afe1b7fea48158fbacca0` | if (!row.id) { this.articleDisplayCount = '' return; } ; if (this.articleDisplayCount === row.viewDisplay) { this.articleDisplayCount = '' return; } | `src/views/publish/news/newsEvents.vue#L1148-L1152` |
| `new__NewsEvents__c006__branchCategory` | 请选择分支机构(默认本会) | `GET /admin/infoApp/category/branchCategory` | `34b39851b6b9a93d98dc55f5de72082e7f11a128af675812fecf26df43acdd4d` | if (branchId) | `src/views/publish/news/newsEvents.vue#L1171` |
| `new__NewsEvents__c007__newsCategoryList` | 请选择分支机构(默认本会) | `GET /admin/infoApp/category/categoryList` | `ccf783395dc51fb1808de0d85041086b85fe6b8c15f8f66695d149002b4ee1a4` | else of if (branchId) | `src/views/publish/news/newsEvents.vue#L1173` |
| `new__NewsEvents__c008__addHeadLines` | submit_headLines | `POST /admin/infoApp/headline/toHomeHeadline` | `7707081f250b58fce747b69861cfeade4b3d5257b811206496bbcfd993c3c20c` | if (!params.linkId) return; | `src/views/publish/news/newsEvents.vue#L1205` |
| `new__NewsEvents__c009__checkSyncArticle` | batchSyncPre | `GET /admin/infoApp/article/checkSyncArticle` | `2ff7c61cb538a3b8af5f9111ef3757abb5d833de06d56c1dcce007d1b343fbc3` | - | `src/views/publish/news/newsEvents.vue#L1287-L1289` |
| `new__NewsEvents__c010__sendWxSub` | submitApiHandleNewsToMp | `POST /admin/infoApp/article/sendWxSub` | `d971476b43450ed278b2a424c08fc0c087ca434b3fee2318ee8b52da2f4314d8` | - | `src/views/publish/news/newsEvents.vue#L1399` |
| `new__NewsEvents__c011__getMpInfo` | getMpInfo | `GET /admin/api/getMpInfo` | `19e6c520e3fb094cb5acfba21f019dcdce128c7b18101a6244746bbfd8b6039b` | - | `src/views/publish/news/newsEvents.vue#L1457-L1459` |
| `new__NewsEvents__c012__getArticleFromWx` | moveArticle | `POST /admin/infoApp/wechatNews/getArticle` | `9a439742eecd77ca13436adacc528f163867fc4327929305df174b19d8916ee9` | - | `src/views/publish/news/newsEvents.vue#L1632` |
| `new__NewsEvents__c013__newAdd` | moveArticle | `POST /admin/infoApp/article/add` | `55d6e08dd6c2701df140d79fb63d42a567fe5132eebd6d57b6aa7ad26a5e31cc` | - | `src/views/publish/news/newsEvents.vue#L1650` |
| `new__NewsEvents__c014__branchCategory` | getCategoryOptions | `GET /admin/infoApp/category/branchCategory` | `34b39851b6b9a93d98dc55f5de72082e7f11a128af675812fecf26df43acdd4d` | if (this.branchId \|\| this.branchIdMixin) | `src/views/publish/news/newsEvents.vue#L1665` |
| `new__NewsEvents__c015__newsCategoryList` | getCategoryOptions | `GET /admin/infoApp/category/categoryList` | `ccf783395dc51fb1808de0d85041086b85fe6b8c15f8f66695d149002b4ee1a4` | else of if (this.branchId \|\| this.branchIdMixin) | `src/views/publish/news/newsEvents.vue#L1676` |
| `new__NewsEvents__c016__newsCategoryList` | getNewsCategoryList | `GET /admin/infoApp/category/categoryList` | `ccf783395dc51fb1808de0d85041086b85fe6b8c15f8f66695d149002b4ee1a4` | if (this.branchIdMixin) return; | `src/views/publish/news/newsEvents.vue#L1717-L1722` |
| `new__NewsEvents__c017__referenceArticles` | queryReferNews | `GET /admin/infoApp/article/referenceArticles` | `UNMATCHED_FRONTEND_ONLY` | - | `src/views/publish/news/newsEvents.vue#L1767` |
| `new__NewsEvents__c018__onTop` | onTop | `POST /admin/infoApp/article/{*}/onTop` | `7006c57fa3489a237e9c0359c03a78d1979c2ee054100d2233cf3ba1077cd7b8` | - | `src/views/publish/news/newsEvents.vue#L1806` |
| `new__NewsEvents__c019__online` | stateChange | `POST /admin/infoApp/article/online` | `d27fcf62f7424cbf6131841b2339a59027ae9d91d32e3661e4ddf714dc9c3071` | - | `src/views/publish/news/newsEvents.vue#L1828-L1831` |
| `new__NewsEvents__c020__getNewList` | requestList | `POST /admin/infoApp/article/list` | `25ee97766422dfd0ec3040dd8a1958839e9fb8af7292b2dc6877bafa7598765e` | - | `src/views/publish/news/newsEvents.vue#L1856` |
| `new__NewsEvents__c021__delete` | requestDelete | `POST /admin/infoApp/article/{*}/delete` | `3fa8665826bc47f4ea9a5e4e9c04991a0ebfd890ffed85a5e5909ecb762098a1` | - | `src/views/publish/news/newsEvents.vue#L1887-L1891` |
| `new__NewsEvents__c022__getViewCarouselSyncEligible` | loadSlideViewCarouselEligible | `GET /admin/infoApp/web/viewCarouselSyncEligible` | `f0ea9d9985e44e36d61ad0bd07b6fa7177eb1948a4cff52a1ddf827068f431f8` | - | `src/views/publish/news/newsEvents.vue#L2029` |
| `new__NewsEvents__c023__addHomeSlide` | submit_slide | `POST /admin/infoApp/homeSlide/add` | `9031d33138f122426fc4504a7078925fa70f6b153e84cb6ae50b2d88b99f7b4e` | if (!params.articleId) return; ; if (!params.slideImg) return this.$message.warning('请上传配图！'); | `src/views/publish/news/newsEvents.vue#L2055` |
| `new__NewsEvents__c024__addArticleToViewCarousel` | submit_slide | `POST /admin/infoApp/web/addArticleToViewCarousel` | `36ca9af8bd17c7885d494a5fb15ed40adea7461e629d28c3b20efc804480e632` | if (!params.articleId) return; ; if (!params.slideImg) return this.$message.warning('请上传配图！'); | `src/views/publish/news/newsEvents.vue#L2066-L2069` |
| `new__NewsEvents__c025__batchModifyThumbImg` | 确 定 | `POST /admin/infoApp/article/batchModifyThumbImg` | `af393dd60803ab80397fd94949a5fa9a2e1b29577f03cd7a0935eb5a24b5eccf` | if (!this.multipleSelection.length) return this.$message.warning('请先选择文章！'); ; if (!this.batchArtImgUrl) return this.$message.warning('请上传文章配图！'); | `src/views/publish/news/newsEvents.vue#L2118-L2122` |
| `new__NewsEvents__c026__updateCategorySn` | 确 定 | `POST /admin/infoApp/article/updateCategorySn` | `b8e0c5869dab9aec88285776c615d56fbb42b232e2333bd06feacfda9762eb6f` | - | `src/views/publish/news/newsEvents.vue#L2146` |
| `new__NewsEvents__c027__updatePublishTerm` | 确 定 | `POST /admin/infoApp/article/updatePublishTerm` | `393bad432117dc26bf8caed77571337b6a1907ecaa6455dc2a15ce15b0c29159` | if (this.publishTerm !== this.modifyTermRow.visible) | `src/views/publish/news/newsEvents.vue#L2163-L2166` |
| `new__NewsEvents__c028__updateOuterLink` | 确 定 | `POST /admin/infoApp/article/updateOuterLink` | `bb8d606cf1ecb67ba7aa87ab76d9ddd006a96d0b3bb41e629c6fab468c0cd587` | if (opFlg) | `src/views/publish/news/newsEvents.vue#L2212` |
| `new__NewsEvents__c029__clearArticlesImg` | clearArticlesImg | `POST 'https://www.zhipingtech.net/admin/infoApp/article/clearArticlesImg'` | `EXTERNAL` | if (!this.multipleSelection.length) return this.$message.warning('请先选择文章！'); | `src/views/publish/news/newsEvents.vue#L2270` |
| `new__NewsEvents__c030__exportArticles` | 确 定 | `GET /admin/infoApp/article/exportArticles` | `363c011c22bf1b383b7d810b068f092e36e207bec74e8c9eee6528c7d1e4e097` | if (valid) | `src/views/publish/news/newsEvents.vue#L2290-L2295` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `new__NewsEvents__c003__classificationList` | `data.list` | `list` | 是 | - | `src/views/publish/news/newsEvents.vue#L990` |
| `new__NewsEvents__c004__proofreadBatch` | `data.message` | `message` | 是 | - | `src/views/publish/news/newsEvents.vue#L1130` |
| `new__NewsEvents__c012__getArticleFromWx` | `data.content` | `content` | 是 | - | `src/views/publish/news/newsEvents.vue#L1638` |
| `new__NewsEvents__c012__getArticleFromWx` | `data.title` | `title` | 是 | - | `src/views/publish/news/newsEvents.vue#L1639` |
| `new__NewsEvents__c012__getArticleFromWx` | `data.publishTime` | `publishTime` | 是 | - | `src/views/publish/news/newsEvents.vue#L1640` |
| `new__NewsEvents__c012__getArticleFromWx` | `data.content` | `content` | 是 | - | `src/views/publish/news/newsEvents.vue#L1641` |
| `new__NewsEvents__c012__getArticleFromWx` | `data.imgs.length` | `imgs.length` | 是 | - | `src/views/publish/news/newsEvents.vue#L1648` |
| `new__NewsEvents__c017__referenceArticles` | `data.list` | `list` | 是 | - | `src/views/publish/news/newsEvents.vue#L1772` |
| `new__NewsEvents__c017__referenceArticles` | `data.total` | `total` | 是 | - | `src/views/publish/news/newsEvents.vue#L1774` |
| `new__NewsEvents__c020__getNewList` | `data.list` | `list` | 是 | - | `src/views/publish/news/newsEvents.vue#L1864` |
| `new__NewsEvents__c020__getNewList` | `data.count` | `count` | 是 | - | `src/views/publish/news/newsEvents.vue#L1880` |
| `new__NewsEvents__c020__getNewList` | `data.uplineCount` | `uplineCount` | 是 | - | `src/views/publish/news/newsEvents.vue#L1881` |
| `new__NewsEvents__c022__getViewCarouselSyncEligible` | `data.eligible` | `eligible` | 是 | - | `src/views/publish/news/newsEvents.vue#L2031` |
| `new__NewsEvents__c029__clearArticlesImg` | `data.status` | `status` | 是 | - | `src/views/publish/news/newsEvents.vue#L2271` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__util__moreSearch`（`src/components/util/moreSearch.vue`，确定性：`conditional`）
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
  - `comp__components__readList__index`（`src/components/readList/index.vue`，确定性：`confirmed`）
  - `comp__components__choosePic__index`（`src/components/choosePic/index.vue`，确定性：`conditional`）
  - `comp__components__cropperPic__cropperPic`（`src/components/cropperPic/cropperPic.vue`，确定性：`confirmed`）
  - `comp__components__declaration__processLogVis`（`src/components/declaration/processLogVis.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `new__specRead`（参数：id, title, type，`src/views/publish/news/newsEvents.vue#L996-L1003`）
  - `push` → `new__proofread`（参数：无，`src/views/publish/news/newsEvents.vue#L1109`）
  - `push` → `constant__dashboard__reply`（参数：id, title, type，`src/views/publish/news/newsEvents.vue#L1217-L1224`）
  - `push` → `new__mpMoveLog`（参数：无，`src/views/publish/news/newsEvents.vue#L1254-L1256`）
  - `push` → `set__Auth`（参数：无，`src/views/publish/news/newsEvents.vue#L1268-L1270`）
  - `push` → `set__Auth`（参数：无，`src/views/publish/news/newsEvents.vue#L1479-L1481`）
  - `push` → `new__allChamberNews`（参数：无，`src/views/publish/news/newsEvents.vue#L1566-L1568`）
  - `push` → `notice__msgSend`（参数：msgType, id，`src/views/publish/news/newsEvents.vue#L1572-L1575`）
  - `push` → `new__record`（参数：无，`src/views/publish/news/newsEvents.vue#L1784-L1786`）
  - `go` → `-1`（参数：无，`src/views/publish/news/newsEvents.vue#L1790`）
  - `push` → `new__NewsEventsEdit`（参数：无，`src/views/publish/news/newsEvents.vue#L1943-L1945`）
  - `push` → `new__NewsEventsEdit`（参数：type，`src/views/publish/news/newsEvents.vue#L1968-L1971`）
  - `push` → `constant__dashboard__exportTaskList`（参数：无，`src/views/publish/news/newsEvents.vue#L2298`）

## 七、副作用与异常边界

- **[vuex_write]** `Vuex:selectNewItem`：点击「添加文章」或行内「编辑/审核/查看」时 commit('selectNewItem', {id, page, limit, categorySn?, newTitle?})，把列表分页、栏目筛选与标题搜索上下文交给 /new/NewsEventsEdit 读取，返回后仍能保持原筛选态。（`src/views/publish/news/newsEvents.vue#L1942`, `src/views/publish/news/newsEvents.vue#L1964`）
- **[vuex_write]** `Vuex:pageCommonState`：页面销毁前 pageStateMixin 的 beforeDestroy 按 needSetDataKeyMixin 收集 page/limit/branchId/publishStatus/lastCategorySn/keyword，调用 setPageStateToVuexMixin 把 {needSetDataKey 各字段} 合并写入 pageCommonState[this.currentRouteName]（key 为带 query 的 fullPath），供下次进入本页恢复筛选。（`src/common/pageStateMixin.js#L22-L28`, `src/common/pageStateMixin.js#L35-L39`）
- **[storage_write]** `localStorage:gzhPreObj_openId_{shId}`：公众号预览场景把本次输入的「关注公众号用户的微信号」按 gzhPreObj_openId_{shId} 写入 localStorage，单篇与多图文两条预览链路都会写；再次打开预览弹窗时会作为默认值回填（第 1491 行读取）。（`src/views/publish/news/newsEvents.vue#L1372-L1373`, `src/views/publish/news/newsEvents.vue#L1538-L1539`, `src/views/publish/news/newsEvents.vue#L1491`）
- **[shared_component_open]** `comp__components__readList__index`：页面模板常驻挂载 readList 组件（:readObj="readObj"），但 readObj.vis 恒为 false 且唯一填充方法 getReadList 已被整体注释（第 1228-1250 行），实际不会弹出已读列表——属可见挂载、业务休眠的共享组件。（`src/views/publish/news/newsEvents.vue#L274`, `src/views/publish/news/newsEvents.vue#L781-L785`, `src/views/publish/news/newsEvents.vue#L1228-L1250`）
- **[file_export]** `src/api/new.js#exportArticles`：「导出新闻」提交后由后端异步生成导出文件（前端不做本地下载），成功即跳转导出任务列表页 constant__dashboard__exportTaskList 查看与下载。（`src/views/publish/news/newsEvents.vue#L2284-L2307`）
- **[external_link]** `http://tencent.xiehuiyi.com/article/{id}.html`：标题列对普通文章渲染 target="_blank" 的预览链接（previewArticle(row)）：生产环境指向 tencent.xiehuiyi.com，其它环境指向 pcweb.zhipingtech.net，均追加 ?shId=…&isPreview=1；visible === 2（仅小程序）时返回 "#" 不跳转。资源类型分流：外链文章（resourceType === 0 且有 remoteUrl）与附件文章（resourceType 为 1~3 且有 remoteUrl）才以 :href="remoteUrl" 渲染 target="_blank" 的 a 标签（附件 title 提示「点击下载附件」）；音频直达文章（resourceType === 4 且有 remoteUrl）走 v-else-if 分支，只渲染纯 span 文本 + el-icon-headset（span 的 title 为文章标题追加「（直达音频·仅小程序）」），没有 a/href，不会指向 remoteUrl；其余文章落回 previewArticle 官网预览链接分支。（`src/views/publish/news/newsEvents.vue#L100-L115`, `src/views/publish/news/newsEvents.vue#L2228-L2252`）

- **边界/异常**：「浏览显示」弹层关闭时 row.id 为空，或输入值 articleDisplayCount === row.viewDisplay 未发生变化 → saveViewDisplay 直接清空 articleDisplayCount 并 return，不发起 updateArticleViewDisplay 请求。（`src/views/publish/news/newsEvents.vue#L1137-L1146`）
- **边界/异常**：requestList 的 getNewList 返回 res.errno !== 0 → 在 then 回调中直接 return this.$message.warning(res.errmsg)，此前已置的 tableLoading = true 不会被复位，表格会停留在 loading 遮罩态（源码层缺陷，需手动重试其它操作触发刷新）。（`src/views/publish/news/newsEvents.vue#L1855-L1857`, `src/views/publish/news/newsEvents.vue#L1877-L1878`）
- **边界/异常**：单篇公众号同步时 gzhObj.appId 为空（handleNewsToMp 内 !appId 分支） → 执行 return this.message.warning('请选择公众号！')；但组件上只定义了 $message 而 this.message 为 undefined，该分支会抛 TypeError 而不是弹出提示（真实源码缺陷）。（`src/views/publish/news/newsEvents.vue#L1512`）
- **边界/异常**：mpList 为空时点击「同步到公众号」（批量）或状态列的公众号预览/同步图标 → mpDialog 与 clickHandleMp 都只弹 $confirm('暂无已授权公众号，无法预览，要去授权吗？', '提示', {type: 'error'})，确认后 push('/set/Auth') 去授权，不打开同步弹窗。（`src/views/publish/news/newsEvents.vue#L1263-L1273`, `src/views/publish/news/newsEvents.vue#L1474-L1484`）
- **边界/异常**：batchSyncPre 的 checkSyncArticle 返回非空数组（文章中含视频）且用户点「取消」 → Promise resolve(1)，handleNewsToMp / handleMultiNewsToMp 中 if (resPre) return 直接中止，不再调用 sendWxSub；接口 errno 非 0 或请求异常同样 resolve(1) 中止。（`src/views/publish/news/newsEvents.vue#L1284-L1313`, `src/views/publish/news/newsEvents.vue#L1548-L1551`）
- **边界/异常**：多图文预览时 $prompt 输入的微信号为空，或未上传多图文配图 mpThumb → mpThumb 为空时 warning('请上传多图文配图！') 并 return；预览分支的 $prompt 用 inputValidator 强制去空格后非空，因此 `if (!wechatId) return this.$message.warning('请输入关注公众号用户的微信号')` 分支实际不可达（死分支，输入框校验不放行空值）；用户取消 $prompt 时 Promise reject，handleMultiNewsToMp 未捕获，流程中止并留下未捕获 rejection（无任何提示）。（`src/views/publish/news/newsEvents.vue#L1328-L1345`）
- **边界/异常**：单条/批量操作中以 .then 链或 async 方法直接 await 的 $confirm 被用户取消（删除、上线/下线、置顶、上头条、外链设置、批量改栏目、批量搬运、公众号预览/同步、无授权公众号引导等） → 这些 $confirm 调用都没有 .catch（少数只在 $confirm 之后的业务 Promise 上挂 .catch），取消产生的 rejection 未被捕获，控制台出现 Uncaught (in promise) 且界面不弹任何提示；业务上后续请求确实不会发起、弹窗与列表状态保持不变。只有 batchArticle 与 clearArticlesImg 的 $confirm 链尾挂有空 .catch() 把取消吞掉。另有 requestDelete / stateChange / onTop / submit_headLines / saveViewDisplay / confirmBatchSaveArtImgUrl / optUpdateCategorySn / requestList / getMpInfo / getAdminList / getCategoryOptions 等请求链同样没有 catch：HTTP/网络层失败时由 axios 响应拦截器先弹「后台不能连接，请检查网络或联系协会易系统管理员」，随后 rejection 同样未被捕获；这些路径也不会回滚 loading 或复位弹窗状态（如 requestList 的 tableLoading 停在 true）。（`src/views/publish/news/newsEvents.vue#L1974-L1982`, `src/views/publish/news/newsEvents.vue#L1984-L1999`, `src/views/publish/news/newsEvents.vue#L2001-L2017`, `src/views/publish/news/newsEvents.vue#L1043-L1051`, `src/views/publish/news/newsEvents.vue#L2270-L2281`）
- **边界/异常**：settingTerm 点击的是音频直达文章（isAudioArticle 为真），或所属栏目的 publishTerm !== 3 → 音频文章直接 warning('直达音频文章仅可发布到小程序，不支持修改发布终端') 且不打开弹窗；栏目发布终端不为 3 时 canModifyTerm 为假，弹窗显示红字提示且「确 定」按钮 :disabled="!!!canModifyTerm"。（`src/views/publish/news/newsEvents.vue#L1578-L1588`, `src/views/publish/news/newsEvents.vue#L627-L633`）
- **边界/异常**：onModifyTermSubmit 中 publishTerm === modifyTermRow.visible（未改动） → warning('您没有做任何修改!') 且不发起 updatePublishTerm 请求。（`src/views/publish/news/newsEvents.vue#L2177-L2179`）
- **边界/异常**：onModifyOuterLinkSubmit 中既未取消外链也未设置新外链（oldLink 与新值相同或都为空） → opFlg 保持 false，warning('未执行任何操作！') 并直接 onModifyOuterLinkCancel() 关闭弹窗，不发请求。（`src/views/publish/news/newsEvents.vue#L2222-L2225`）
- **边界/异常**：submit_slide 时 row.id 为空，或 row.thumbImg 为空 → articleId 为空直接 return（静默无请求）；slideImg 为空 warning('请上传配图！') 并 return，不创建轮播。（`src/views/publish/news/newsEvents.vue#L2052-L2053`）
- **边界/异常**：addHomeSlide 成功但 addArticleToViewCarousel 返回 errno !== 0 或抛异常 → 弹窗仍会关闭，并 warning('已加入小程序轮播，但同步官网视图轮播失败')——小程序轮播已生效，官网视图轮播失败不回滚。（`src/views/publish/news/newsEvents.vue#L2071-L2080`）
- **边界/异常**：批量搬运时未选栏目、地址为空或地址超过 500 条 → 未选栏目先 $confirm('栏目为空，将搬运到【未分类】')；去重后地址为空 warning('请输入文章地址！')；超过 500 条 warning('最多支持500个文章地址！')；两处 warning 都会在置 fullscreenLoading 之前 return，不进入搬运循环。（`src/views/publish/news/newsEvents.vue#L1595-L1602`）
- **边界/异常**：批量搬运单篇 getArticleFromWx 或 newAdd 返回 errno !== 0 → moveArticle resolve(-1)，该篇计入失败清单（红字「文章地址：xxx 搬运失败！」），循环继续；全部结束后 $alert 汇总「共搬运 N 篇文章，搬运成功: M 篇!」。（`src/views/publish/news/newsEvents.vue#L1607-L1619`, `src/views/publish/news/newsEvents.vue#L1632-L1653`）
- **边界/异常**：批量清除配图接口返回 res.data.status < 1 或 res.data 缺失 → error('清除失败！')，不刷新列表；请求异常时 error('清除失败！' + err.stack)。此外该入口在 env === 'prod' 时根本不渲染。（`src/views/publish/news/newsEvents.vue#L2271-L2280`, `src/views/publish/news/newsEvents.vue#L63-L65`）
- **边界/异常**：「导出新闻」未选择日期范围（exportForm.dateRange 为空） → el-form validate 的 dateRange required 校验不通过，handleExportNews 的 valid 为假，不发 exportArticles 请求。（`src/views/publish/news/newsEvents.vue#L896-L900`, `src/views/publish/news/newsEvents.vue#L2285-L2286`）
- **边界/异常**：getNewsCategoryList 在分会身份（branchIdMixin 非 0）下被调用，或接口返回的 data 为空数组 → 分会身份直接 return 不发请求；本会身份下若 res.data 为空，filter 后 this.NewsCategoryList 为 []，随后读取 [0].categorySn 会抛 TypeError（源码层缺陷）。（`src/views/publish/news/newsEvents.vue#L1714-L1727`）
- **边界/异常**：方法 returnBack：this.$closeTagView(); this.$router.go(-1) → 该方法在模板中未被任何 @click 绑定，属无入口的死代码，不可达——因此页面不存在「返回上一页」按钮，13 条出站导航中的 go(-1) 无法从界面触发。（`src/views/publish/news/newsEvents.vue#L1788-L1791`, `src/views/publish/news/newsEvents.vue#L1-L704`）
- **边界/异常**：方法 queryReferNews 及其调用方 newsCatChange / newsSizeChange / newsPageChange，以及 handleSelectionAll / selectCheckBox / changeCheck / statusChange / categoryChange / cancelSelectAll → 除被调用的 queryReferNews 外均无任何调用点，且对应 UI（引用文章列表弹窗）在模板中不存在，整条链路未绑定、无入口、不可达；queryReferNews 内 else 分支调用的 this.message.warning 同样因 this.message 未定义而会抛错。（`src/views/publish/news/newsEvents.vue#L1730-L1757`, `src/views/publish/news/newsEvents.vue#L1776-L1787`, `src/views/publish/news/newsEvents.vue#L1921-L1924`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：更多搜索 more-search 内部 8 个接口（searchAbleFields、getDataList、branchList、classificationList、getPhoneArea、regionList、previewStatFields 等）、选图 choose-pic 内部 6 个接口（getAlbumImgList、getFileListByShId、updateRemark、classificationList、addPhoto、addAlbum）以及审批日志 process-log-vis 的 exportProcessLog2Doc 均封装在共享组件内部，未在本页入口切片展开；本页只通过 getRequestMoreParams / @chooseSuccess / chooseBathThumb / @optSnapshot / showProcessLog 与之交互。（`src/views/publish/news/newsEvents.vue#L31-L32`, `src/views/publish/news/newsEvents.vue#L655-L665`, `src/views/publish/news/newsEvents.vue#L954-L962`）
- **[runtime_dependent]**（`refId=None`）：批量搬运公众号文章为逐篇串行：最多 500 轮，每轮先抓取微信文章再转存 COS 后落库，实际耗时与失败条数取决于外部微信文章接口与 COS 上传，前端仅以全屏 loading + 「正在搬运: i/len」文案跟随进度，结束维度由后端与网络决定。（`src/views/publish/news/newsEvents.vue#L1604-L1628`, `src/views/publish/news/newsEvents.vue#L1630-L1655`）
- **[other]**（`refId=None`）：本页存在两处模板未绑定的历史逻辑：returnBack（含 $router.go(-1)）与 queryReferNews 引用文章查询链路（newsCatChange/newsSizeChange/newsPageChange/statusChange/categoryChange 等）。按源码事实它们无入口、不可达，故 go(-1) 未写成交互流，c017 以「无界面入口」的查询流形式保留调用点记录。（`src/views/publish/news/newsEvents.vue#L1758-L1791`）
