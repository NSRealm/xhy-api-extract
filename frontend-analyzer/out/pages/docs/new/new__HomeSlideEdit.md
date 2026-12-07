# `/new/HomeSlideEdit` — 信息发布 > 编辑首页轮播

- **`pageId`**：`new__HomeSlideEdit` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/publish/slide/homeSlideEdit.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L448-L456`

## 一、页面概览

「编辑首页轮播」页（/new/HomeSlideEdit，信息发布 -> 编辑首页轮播）是首页/小程序轮播位的新增与编辑表单，由轮播列表页 /new/HomeSlide 顶部「添加轮播」按钮（query 仅带 slideType）或行内「编辑」按钮（query 带 id / wxPath / slideType）跳转进入，?slideType= 指定平台、?id= 进入编辑；各内容列表页上的「上轮播」按钮走各自页面的 popupDialog_slide 弹窗直接调用新增轮播接口，不跳转本页。左侧菜单显隐由后端返回的 res.path 重算 meta.hidden 决定，路由本身只需登录态即可直达，无 adminPerm 级别限制。页面按「选择平台 -> 内容类型 / 活动分类 -> 栏目 -> 具体内容」逐级收敛，最终向 /infoApp/homeSlide/add 或 /infoApp/homeSlide/update 提交轮播记录，轮播图通过共享组件 choose-pic 选择；全页共 11 处接口级调用，其中 created 阶段即发起栏目、官网模块、活动分类/活动列表与详情查询，其余由选择器联动与提交触发。

## 二、四层权限与入口约束

- **访问入口**：由左侧导航「信息发布 -> 编辑首页轮播」（是否显示取决于后端是否下发该菜单路径，见 menuVisibilityRules）或轮播列表页 /new/HomeSlide 的「添加轮播」（顶部按钮，query 仅带 slideType）、行内「编辑」（query 带 id / wxPath / slideType）入口跳转进入；也可由已登录管理员直接在地址栏输入 /new/HomeSlideEdit?slideType=0 或 /new/HomeSlideEdit?id=xxx 访问。全 src 仅 homeSlide.vue 的 popupDialog_add / popupDialog_modify 两处 push 本路由，内容列表页的「上轮播」不进入本页。
- **URL 参数**：id=待编辑的轮播记录 ID（this.$route.query.id，非空即走修改流程，并让「选择平台」下拉进入禁用态）；slideType=轮播平台，0 小程序首页 / 1 官网首页 / 2 小程序活动（this.$route.query.slideType，缺省时按 Number(slideType || 0) 回落到 0）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/HomeSlideEdit`） · 静态隐藏：`True`
- 路由在 asyncRouterMap 中静态声明了 meta.hidden: true（src/router/index.js L448-L456）
- permission.js 的 getAddRoute 在 L42-L44 重算 child.meta.hidden：本路由未配置 meta.adminPerm，走 else 分支直接以 !checkPathExistence(role, route[i].path, path) 覆盖 meta.hidden（本页父级 route[i].path 即 '/new'，见 src/router/index.js L352）——后端下发该路径时 meta.hidden 被改写为 false、左侧导航显示，未下发时保持隐藏（仅影响左侧菜单展示）
- 本路由不在 permission.js 的硬编码隐藏名单内；由于未配置 meta.adminPerm，静态 hidden: true 不参与该重算、会被 L44 的结果整体覆盖，菜单可见性完全取决于后端菜单数据，不存在脱离后端菜单的强制隐藏

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 该路径不在 permission.js L135 的 whiteList（/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）之中，进入前必须具备登录态
- beforeEach（permission.js L158-L178）在缺少 shId / adminId / Authorization 时统一 next({path: '/login'})；登录后动态路由全量 addRoutes 注册，仅按登录态与 to.matched[].meta.adminPerm 拦截
- 本路由无 meta.adminPerm 级别限制，也不按后端菜单路径拦截地址栏直达：菜单路径只参与左侧导航显隐，不影响 URL 直达与路由注册

### 2.3 页内控件门控（`uiElementGuards`）
- 「选择平台」下拉所在容器受 v-show="titShow"（data 初始 true）控制，下拉本身绑定 :disabled="!!id"：带 id 编辑时平台不可切换
- 「开启外链」开关仅在 v-if="slideType" 为真时显示；slideTypeChange 会把 haveLink 复位为 false
- 「内容类型」单选组仅在 slideType === 0 && !haveLink 时渲染；「栏目选择」级联仅在 slideType !== 2 && !haveLink && contentType === 0 时渲染
- 「文章选择」容器受 v-if="slideType !== 2 && !haveLink && contentType === 0" 与 v-show="titShow" 双重控制，标签带 :class="{required : slideType === 0}" 必填样式
- 「活动分类」「活动选择」两个下拉受 template 级 v-if="slideType === 2 && !haveLink" 控制；课程/供求/产品下拉分别在 !haveLink && contentType === 1 / 2 / 3 时渲染，并叠加 v-show="titShow"
- 「保 存」按钮仅在 publishStatus !== 1 时渲染（v-if），「发 布」与「返 回」恒显示；底部「提示框」el-dialog 的 :visible.sync="release_alert" 在脚本中从未被置为 true，实际不会弹出

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：8 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 11 个接口调用点中 10 个命中后端路由契约（去重后 8 条：xhy-api 4 条 + xhy-info-service 4 条），另 1 个是 addrelease 里由 this.id 决定 /infoApp/homeSlide/add 或 /update 的动态 URL、契约状态为 UNRESOLVED_DYNAMIC_URL；命中的 8 条均处于 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 的 Bearer Token 校验范围内；全局 Axios 封装自动注入 Authorization、shId / branchId 公共参数与 sign + signTimeStamp 的 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 首行 await this.getCategoryList()：以 $http.get('/infoApp/homeSlide/categoryList', {shId: this.$getShId(), isHomeSlide: true}) 拉取官网栏目树作为「栏目选择」级联的数据源；该方法把请求发出后立即 resolve(1)，因此 await 只保证调用已发起，不等待响应体返回，后续 created 逻辑不被网络阻塞。（覆盖 `callId`: new__HomeSlideEdit__c005__categoryList）；结果：成功时 this.newsCateList 填充栏目树（el-cascader 以 categorySn / categoryName / list 作为值、标签与子节点字段），失败静默保留空数组。 （证据：`src/views/publish/slide/homeSlideEdit.vue#L254-L255`, `src/views/publish/slide/homeSlideEdit.vue#L434-L447`）
2. **[created]** 条件：无条件 → this.shId = this.$getShId() * 1 后调用 getHomeList() 拉取官网模块列表 getModulesList({shId})，在 .then 回调里筛出 showType === 1 的模块写入 this.indexBannerObj（取 result[0] || {}），并用 settings.bannerHeight 覆盖首页轮播高度 indexBannerHeight（默认 500）、按 settings.bannerWidth === 2 ? 1200 : 1920 设定 pcBannerWidth。（覆盖 `callId`: new__HomeSlideEdit__c004__getModulesList）；结果：成功且返回列表中含 showType === 1 的模块时确定首页轮播模块的 templateId / id / 轮播高度 / 轮播宽度，供图片规格提示（推荐 1920*500 或 1200*500）与 choose-pic 的 pcBannerHeight、pc-banner-width 入参使用；该请求未 await，与后续步骤并发完成。getModulesList 返回 errno !== 0 时只 warning(res.errmsg) 并 return，而 getHomeList 的 resolve(1) 只在成功分支与 .catch 中调用，因此 created 里注册的 .then 回调不会执行，indexBannerObj 保持初始 {templateId: null, id: null}、indexBannerHeight 保持 500、pcBannerWidth 保持 1920。 （证据：`src/views/publish/slide/homeSlideEdit.vue#L257-L270`, `src/views/publish/slide/homeSlideEdit.vue#L412-L424`, `src/views/publish/slide/homeSlideEdit.vue#L116-L118`）
3. **[created]** 条件：无条件 → 从 this.$route.query 解构 {id, slideType}：this.id = id || ''，this.slideType = Number(slideType || 0)，据此决定后续是新增还是编辑、以及平台分支。；结果：无 query 时 this.id 为空串、slideType 为 0（小程序首页）；带 id 时进入编辑回显分支。 （证据：`src/views/publish/slide/homeSlideEdit.vue#L272-L275`）
4. **[created]** 条件：仅在 this.slideType === 2 && !this.id（新增「小程序活动」轮播）成立时 → 同步连续发起 getActivityClassificationList()（classificationList，shId、page=1、size=0、type=16 取活动域分类）与 getActivityList()（$http.get /infoApp/homeSlide/articleOrNewsList，categorySn 取 this.activityClassificationId || 0、parentSn 固定 14），两者均未 await，按源码顺序连发、异步并发完成。（覆盖 `callId`: new__HomeSlideEdit__c006__classificationList, new__HomeSlideEdit__c007__articleOrNewsList）；结果：活动分类写入 activityClassList（下拉 label 取 tagName、value 取 id），可上轮播的活动写入 activities（label 取 title），供「活动分类」「活动选择」下拉使用；编辑场景由步骤 6 复用同一对方法重新拉取。 （证据：`src/views/publish/slide/homeSlideEdit.vue#L278-L281`, `src/views/publish/slide/homeSlideEdit.vue#L450-L463`, `src/views/publish/slide/homeSlideEdit.vue#L465-L480`）
5. **[created]** 条件：仅在 this.id 非空（编辑既有轮播记录）时 → this.id && this.requestDetail(this.id) → $http.get('/infoApp/homeSlide/detail', {shId, id})；成功（res.errno == '0' 且有 data）时把 data 整体存到 this.obj，并回显 slideImg、slideTitle、link、slideType、articleIdReal、publishStatus，同时按 link !== null && link !== undefined && link !== '' 推导 haveLink。（覆盖 `callId`: new__HomeSlideEdit__c008__detail）；结果：编辑态表单完成基础回显，随后按记录类型进入「活动 / 课程 / 供求 / 产品 / 文章」五个互斥分支继续补数据。 （证据：`src/views/publish/slide/homeSlideEdit.vue#L283`, `src/views/publish/slide/homeSlideEdit.vue#L499-L518`）
6. **[created]** 条件：仅在 requestDetail 返回的 this.slideType * 1 === 2（活动轮播回显）成立时 → 用 res.infoType 还原活动分类（res.infoType * 1 > 0 ? res.infoType * 1 : ''），回填 articleId，再依次调用 getActivityClassificationList() 与 getActivityList(callback)（与步骤 4 同一对方法、同一 callId）；回调内若 activities 找不到该 articleId 且 res.slideTitle 存在，则把 articleId 换成 slideTitle 文本兜底回显。；结果：活动分类与活动下拉按记录回填；活动已下线或已换分类导致列表内找不到时，选择框仍显示原标题而不空白。 （证据：`src/views/publish/slide/homeSlideEdit.vue#L520-L529`）
7. **[created]** 条件：仅在 requestDetail 返回 res.infoType === 29（培训课程轮播回显）成立时 → contentType 置 1 并调用 getCourseList() 拉 /admin/training/courseList（shId、pageNo=1、pageSize=1000），随后回填 articleId。；结果：课程下拉候选 courses 取 res.data.list（最多 1000 条），供「课程选择」回显；errno 非 0 时 $message.warning 提示。 （证据：`src/views/publish/slide/homeSlideEdit.vue#L530-L533`, `src/views/publish/slide/homeSlideEdit.vue#L291-L303`）
8. **[created]** 条件：仅在 Number(res.wxPath || '') === 5（供求信息轮播回显）成立时 → contentType 置 2，调用 getSupplyDemandList()（supplyDemandList，shId、page=1、size=1000、audit=1、online=1）后回填 articleId 与 selectedSupplyType(res.infoType)。；结果：供求下拉 supplyDemandItems 只含已审核且已上线的记录，选项 label 前缀为【供应】或【需求】。 （证据：`src/views/publish/slide/homeSlideEdit.vue#L534-L538`, `src/views/publish/slide/homeSlideEdit.vue#L337-L352`）
9. **[created]** 条件：仅在 Number(res.wxPath || '') === 7（产品展示轮播回显）成立时 → contentType 置 3，调用 getProductList()（productListHttp，shId、page=1、size=1000、audit=1、online=1）后回填 articleId。；结果：产品下拉 productItems 只含已审核且已上线的记录，选项 label 取 productName。 （证据：`src/views/publish/slide/homeSlideEdit.vue#L539-L542`, `src/views/publish/slide/homeSlideEdit.vue#L369-L384`）
10. **[created]** 条件：仅在 requestDetail 走 else 文章分支（slideType 非 2、infoType !== 29、wxPath 非 5/7）且 res.articleId 非空时 → 先用 res.parentSn / res.categorySn 还原 el-cascader 的 value（parentSn === 12 时直接 [parentSn, categorySn]，否则在 while (categorySn && categorySn > 1) 中反复 Math.floor(categorySn / 100) 逐级上溯 unshift），再 GET /infoApp/homeSlide/articleOrNewsList（shId 取 this.$store.state.shId、categorySn = res.categorySn * 1、parentSn = this.value.length > 0 ? this.value[0] : 0）；回调内回填 articles，把 articleId 设为列表命中的 id（未命中时用 res.slideTitle 兜底），最后 handleImgArr 组装 chooseObj.list。（覆盖 `callId`: new__HomeSlideEdit__c009__articleOrNewsList）；结果：文章级联路径与文章下拉完成回显，选图弹窗的候选图列表 = 文章缩略图（thumbImg 逗号分割）+ 正文图片（getImgSrc 解析 article 内容）。 （证据：`src/views/publish/slide/homeSlideEdit.vue#L543-L572`, `src/views/publish/slide/homeSlideEdit.vue#L731-L736`）

## 四、用户核心交互流

### 切换轮播平台（小程序首页 / 官网首页 / 小程序活动）（`flow_switch_platform`）
- **触发入口**：`选择平台（小程序首页 / 官网首页 / 小程序活动）` / `@change="slideTypeChange"`（`src/views/publish/slide/homeSlideEdit.vue#L6-L10`）
- **前置条件**：下拉所在容器受 v-show="titShow"（初始 true）控制；编辑既有轮播时 :disabled="!!id" 生效，平台不可切换
  1. 条件：无条件 → slideTypeChange() 先把 haveLink 复位 false、contentType 复位 0，再判断 this.slideType * 1 === 2：成立时调用 getActivityClassificationList() 与 getActivityList() 重新加载活动分类（type=16）与可上轮播活动（parentSn=14，与生命周期步骤 4 同一对方法、同一 callId）。 → 结果：表单按新平台重排（slideTypeChange 本身只复位 haveLink=false、contentType=0，L687-L694，其余结构由模板条件即时决定）：选「小程序首页」（slideType === 0）渲染「内容类型」单选及其下级栏目/文章或课程/供求/产品选择；选「小程序活动」（slideType === 2）隐藏内容类型与文章相关区块、改为渲染「活动分类」与「活动选择」；选「官网首页」（slideType === 1）只会隐藏「内容类型」单选（其条件为 slideType === 0）以及活动、课程、供求、产品区块，而「栏目选择」（L31）与「文章选择」（L41）的条件是 slideType !== 2 && !haveLink && contentType === 0，此时仍然成立并照常渲染，标题、轮播图片与「开启外链」开关也都在。 （`src/views/publish/slide/homeSlideEdit.vue#L687-L695`, `src/views/publish/slide/homeSlideEdit.vue#L20-L29`, `src/views/publish/slide/homeSlideEdit.vue#L31-L48`, `src/views/publish/slide/homeSlideEdit.vue#L51-L68`）

### 切换内容类型（文章 / 培训课程 / 供求信息 / 产品展示）并加载候选列表（`flow_switch_content_type`）
- **触发入口**：`内容类型（文章 / 培训课程 / 供求信息 / 产品展示）` / `@change="contentTypeChange"`（`src/views/publish/slide/homeSlideEdit.vue#L22-L27`）
- **前置条件**：单选组仅在 slideType === 0 && !haveLink 时渲染；切换后已选的轮播标题、轮播图会被清空
  1. 条件：无条件 → contentTypeChange() 先清空 articleId / slideImg / slideTitle / selectedSupplyType，再按 contentType 分支：=== 1 调 getCourseList()、=== 2 调 getSupplyDemandList()、=== 3 调 getProductList()；=== 0（文章）不额外发请求，改用已加载的栏目树与文章列表。（`callId`: new__HomeSlideEdit__c001__trainingList, new__HomeSlideEdit__c002__supplyDemandList, new__HomeSlideEdit__c003__productListHttp） → 结果：对应下拉候选列表被加载：课程取 /admin/training/courseList 的 data.list；供求与产品均按 audit=1、online=1 取前 1000 条；errno 非 0 时 $message.warning 提示 errmsg，该候选列表不更新——首次加载失败时为空，重复切换失败时保留上一次成功加载的数据。 （`src/views/publish/slide/homeSlideEdit.vue#L306-L320`, `src/views/publish/slide/homeSlideEdit.vue#L291-L303`, `src/views/publish/slide/homeSlideEdit.vue#L337-L352`, `src/views/publish/slide/homeSlideEdit.vue#L369-L384`）

### 选择栏目并联动文章列表、再选择具体文章（`flow_pick_category_and_article`）
- **触发入口**：`栏目选择（el-cascader）` / `@change="handleChange"`（`src/views/publish/slide/homeSlideEdit.vue#L33-L37`）
- **前置条件**：级联仅在 slideType !== 2 && !haveLink && contentType === 0 时渲染；清空级联（clearable）时不发请求
  1. 条件：无条件 → handleChange(value) 先清空 articleId / articles / slideImg / slideTitle，再取 value[value.length - 1] 为 categorySn、value[0] 为 parentSn。 → 结果：若 categorySn 或 parentSn 任一为空则直接 return，不会发出文章列表请求。 （`src/views/publish/slide/homeSlideEdit.vue#L698-L706`）
  2. 条件：仅在 handleChange 中 let categorySn = value.length ? value[value.length - 1] : '' 与 let parentSn = value.length ? value[0] : '' 均非空（通过 if (!categorySn || !parentSn) return;）时 → GET /infoApp/homeSlide/articleOrNewsList，参数 shId 取 this.$store.state.shId、categorySn 取最末级、parentSn 取第一级，成功后把 res.data 写入 articles 作为「文章选择」下拉。（`callId`: new__HomeSlideEdit__c011__articleOrNewsList） → 结果：文章下拉按所辖栏目刷新；errno != '0' 时 $message.warning 提示 errmsg。 （`src/views/publish/slide/homeSlideEdit.vue#L708-L718`）
  3. 条件：无条件 → 在「文章选择」下拉选中一条后触发 articleChange(value)：回填 articleId，以文章 title 覆盖 slideTitle，并调用 handleImgArr 把 thumbImg 与正文图片合并进 chooseObj.list。 → 结果：轮播标题自动带出文章标题，选图弹窗的候选图随之更新；列表里找不到该值时静默返回。 （`src/views/publish/slide/homeSlideEdit.vue#L721-L736`）

### 按活动分类筛选并选择一条已发布活动（`flow_activity_category_and_pick`）
- **触发入口**：`活动分类（占位符「全部」）/ 活动选择（占位符「请选择」）` / `@change="activityClassificationChange" / @change="activityChange"`（`src/views/publish/slide/homeSlideEdit.vue#L54-L57`, `src/views/publish/slide/homeSlideEdit.vue#L62-L65`）
- **前置条件**：两个下拉受 template 级 v-if="slideType === 2 && !haveLink" 控制；活动列表固定 parentSn=14（协会活动），分类为空时 categorySn 传 0 表示全部
  1. 条件：无条件 → activityClassificationChange() 先清空 articleId / slideTitle / slideImg，再调用 getActivityList() 按新分类重新拉 /infoApp/homeSlide/articleOrNewsList（categorySn = this.activityClassificationId || 0、parentSn = 14；与生命周期步骤 4/6 同一方法、同一 callId）。 → 结果：活动下拉候选按分类刷新；切换分类不会自动选中活动，必须重新选择后才能提交。 （`src/views/publish/slide/homeSlideEdit.vue#L482-L488`）
  2. 条件：无条件 → 在「活动选择」下拉选中后触发 activityChange(value)：回填 articleId，从 activities 中按 id 找到该活动并以 title 覆盖 slideTitle，再用 item.thumbImg ? item.thumbImg.split(',') : [] 作为 chooseObj.list 候选图。 → 结果：轮播标题自动带出活动标题，选图弹窗候选图随活动封面更新；id 未命中时直接 return——但此时 this.articleId 已被赋为所选值（this.articleId = value 在 find 之前执行，L492），只有 slideTitle 与 chooseObj.list 保持原值。 （`src/views/publish/slide/homeSlideEdit.vue#L490-L497`）

### 选择培训课程 / 供求信息 / 产品后联动标题与候选配图（`flow_pick_content_item`）
- **触发入口**：`课程选择 / 供求选择 / 产品选择（占位符「请选择」）` / `@change="courseChange" / @change="supplyDemandChange" / @change="productChange"`（`src/views/publish/slide/homeSlideEdit.vue#L72-L75`, `src/views/publish/slide/homeSlideEdit.vue#L81-L85`, `src/views/publish/slide/homeSlideEdit.vue#L91-L94`）
- **前置条件**：课程下拉仅在 !haveLink && contentType === 1 时渲染；供求在 !haveLink && contentType === 2；产品在 !haveLink && contentType === 3（均叠加 v-show="titShow"）；三个下拉的 el-form-item 均带 class="required" 必填样式（非 el-form rules，无 formValidationRules）
  1. 条件：无条件 → courseChange(value)：回填 articleId，从 courses 里 findIndex 找到课程后以 title 覆盖 slideTitle；课程可能没有配图，仅当 thumbImg 存在时把 split(',') 结果写入 chooseObj.list，否则清空候选。 → 结果：轮播标题与候选配图按课程联动；index < 0（未命中）时直接 return。 （`src/views/publish/slide/homeSlideEdit.vue#L322-L335`）
  2. 条件：无条件 → supplyDemandChange(value)：回填 articleId，取 item.title 覆盖 slideTitle、item.type 记入 selectedSupplyType（提交时作为 infoType），thumbImg 有值才作为候选图。 → 结果：供求类型（0 需求 / 1 供应）被记住并随提交带上；未命中则直接 return。 （`src/views/publish/slide/homeSlideEdit.vue#L354-L367`）
  3. 条件：无条件 → productChange(value)：回填 articleId，以 item.productName 覆盖 slideTitle，productImage 有值才 split(',') 作为候选图。 → 结果：产品名称作为轮播标题、产品图作为候选配图；未命中则直接 return。 （`src/views/publish/slide/homeSlideEdit.vue#L386-L398`）

### 打开选图弹窗并选择/上传轮播图（`flow_choose_slide_image`）
- **触发入口**：`选择轮播图` / `@click="_choosePic"`（`src/views/publish/slide/homeSlideEdit.vue#L121-L122`）
- **前置条件**：「选择轮播图」按钮无额外显隐条件，始终渲染；轮播图片el-form-item 带 required 样式，提交前必须有值；推荐规格随平台变化：slideType 为真时显示 {pcBannerWidth || 1920}*{indexBannerHeight}，否则 800*370
  1. 条件：无条件 → _choosePic() 把 this.chooseObj.vis 置 true，唤起页面底部常驻挂载的共享组件 choose-pic（chooseType="slide"、:type="{ large: 'new', small: 'slide' }"、:needCropper="shId !== 161"、:pcBannerHeight="slideType === 1 ? indexBannerHeight*1 : 0"、:pc-banner-width="pcBannerWidth"）。 → 结果：打开图片选择 / 上传弹窗，弹窗内的相册列表、COS 上传与裁剪逻辑由 choose-pic 组件内部完成。 （`src/views/publish/slide/homeSlideEdit.vue#L121-L122`, `src/views/publish/slide/homeSlideEdit.vue#L166-L168`, `src/views/publish/slide/homeSlideEdit.vue#L430-L432`）
  2. 条件：无条件 → 组件选中图片后 emit chooseSuccess，页面 chooseSuccess(res) 把图片地址写入 this.slideImg。 → 结果：下方 el-image（:src="slideImg | cosW"）预览所选轮播图，提交时 slideImg 作为轮播图片入参。 （`src/views/publish/slide/homeSlideEdit.vue#L426-L428`, `src/views/publish/slide/homeSlideEdit.vue#L140-L149`）

### 保存或发布轮播记录并回到轮播列表（`flow_save_or_publish`）
- **触发入口**：`保 存 / 发 布 / 返 回` / `@click="addrelease(0)" / @click="releaseAlert" / @click="returnHomeSlideList()"`（`src/views/publish/slide/homeSlideEdit.vue#L152-L156`）
- **前置条件**：「保 存」按钮仅在 publishStatus !== 1 时渲染（v-if），「发 布」「返 回」恒显示；slideType * 1 === 0（小程序首页）时必须先选内容：按 contentType 提示「请先选择文章 / 请先选择培训课程 / 请先选择供求信息 / 请先选择产品」，并填写轮播标题；slideType * 1 === 2 && !haveLink（小程序活动）时必须先选中一条活动；轮播图必传：!this.slideImg 时提示「请上传轮播图」；「发 布」需在 $confirm 确认框点确定后才真正提交
  1. 条件：无条件（前置校验全部通过后） → addrelease(0) 组装 params（shId、slideImg、articleId、slideTitle、slideType、publishStatus、link，并按平台/内容类型补 parentSn、infoType、categorySn、wxPath），this.id 存在时补 params.id 走修改、否则以 Object.assign(this.obj, params) 走新增；haveLink 为真时清空 articleId/parentSn/categorySn/infoType/wxPath，否则清空 link；最后按 let api = this.id ? '/infoApp/homeSlide/update' : '/infoApp/homeSlide/add' 以 $http.json 提交。（`callId`: new__HomeSlideEdit__c010__direct） → 结果：保存（state=0）成功且为新增场景时，把 res.data 写回 this.id 并提示「新增成功，当前属于未发布状态！」以阻止再次点发布产生两条记录；errno 非 '0' 时 $message.warning 提示 errmsg。 （`src/views/publish/slide/homeSlideEdit.vue#L587-L675`, `src/views/publish/slide/homeSlideEdit.vue#L601-L635`）
  2. 条件：仅在点击「发 布」并在 this.$confirm 弹窗确认后 → releaseAlert() 弹出「发布成功后,将会回到上一级,是否继续操作」确认框，确认后调用 addrelease(1)；提交成功（state 为真）时再调用 returnHomeSlideList() 以 query.slideType 回跳 /new/HomeSlide。 → 结果：提示「保存成功！」（编辑）或「新增成功并已发布！」，并跳转回轮播列表页 /new/HomeSlide（targetPageId new__HomeSlide）。 （`src/views/publish/slide/homeSlideEdit.vue#L580-L584`, `src/views/publish/slide/homeSlideEdit.vue#L656-L674`, `src/views/publish/slide/homeSlideEdit.vue#L677-L685`）
  3. 条件：无条件 → 「返 回」按钮直接调用 returnHomeSlideList()，不发任何保存请求。 → 结果：放弃编辑，携带当前 slideType 回到 /new/HomeSlide 轮播列表。 （`src/views/publish/slide/homeSlideEdit.vue#L155`, `src/views/publish/slide/homeSlideEdit.vue#L677-L685`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `new__HomeSlideEdit__c001__trainingList` | getCourseList | `GET /admin/training/courseList` | `d09281afb834ef42c06fe309db45cd7d32011b03c2ac208c7bec5cfb73a012a9` | - | `src/views/publish/slide/homeSlideEdit.vue#L293-L297` |
| `new__HomeSlideEdit__c002__supplyDemandList` | getSupplyDemandList | `GET /admin/supplyDemand/list` | `0205c7f2050baf4a4b91932574bf603c8a11b36e0b0a62550e8ebfa96d179caa` | - | `src/views/publish/slide/homeSlideEdit.vue#L339-L345` |
| `new__HomeSlideEdit__c003__productListHttp` | getProductList | `GET /admin/product/list` | `3ea68aec0fe6facd8ef3dd48650363bc8c4abc1affc8adf9246342a43246ba63` | - | `src/views/publish/slide/homeSlideEdit.vue#L371-L377` |
| `new__HomeSlideEdit__c004__getModulesList` | getHomeList | `GET /admin/infoApp/web/getModules` | `d3af7c7cc597832cf157130404b95f43f37a383c8b79e74fa1e8a0e36f1a8873` | - | `src/views/publish/slide/homeSlideEdit.vue#L414-L416` |
| `new__HomeSlideEdit__c005__categoryList` | getCategoryList | `GET /admin/infoApp/homeSlide/categoryList` | `f1fc8fc70b37f541492275f1b4a4b2ece6168a6dc45ea538feff33ba2c0486cf` | - | `src/views/publish/slide/homeSlideEdit.vue#L437-L440` |
| `new__HomeSlideEdit__c006__classificationList` | getActivityClassificationList | `GET /admin/classification/getList` | `965f01305ce57eca1eed12ea263c3adaeace41e3e5ee142ae1e3a17804b2c62b` | - | `src/views/publish/slide/homeSlideEdit.vue#L451-L456` |
| `new__HomeSlideEdit__c007__articleOrNewsList` | getActivityList | `GET /admin/infoApp/homeSlide/articleOrNewsList` | `8f51aa044e0d8fefb620bd3105f04e8d83f107e36711f8f19f9127bdde986abc` | - | `src/views/publish/slide/homeSlideEdit.vue#L468-L472` |
| `new__HomeSlideEdit__c008__detail` | requestDetail | `GET /admin/infoApp/homeSlide/detail` | `8a3c6f7648c2bbbdeb7bf4617b6d6b853fce6420de3cdcf1d3434eebbb253560` | - | `src/views/publish/slide/homeSlideEdit.vue#L501-L504` |
| `new__HomeSlideEdit__c009__articleOrNewsList` | requestDetail | `GET /admin/infoApp/homeSlide/articleOrNewsList` | `8f51aa044e0d8fefb620bd3105f04e8d83f107e36711f8f19f9127bdde986abc` | else of if (Number(res.wxPath \|\| '') === 5) ; else of if (Number(res.wxPath \|\| '') === 7) | `src/views/publish/slide/homeSlideEdit.vue#L558-L562` |
| `new__HomeSlideEdit__c010__direct` | 保 存 | `POST api` | `UNRESOLVED_DYNAMIC_URL` | - | `src/views/publish/slide/homeSlideEdit.vue#L658` |
| `new__HomeSlideEdit__c011__articleOrNewsList` | el-cascader | `GET /admin/infoApp/homeSlide/articleOrNewsList` | `8f51aa044e0d8fefb620bd3105f04e8d83f107e36711f8f19f9127bdde986abc` | if (!categorySn \|\| !parentSn) return; | `src/views/publish/slide/homeSlideEdit.vue#L708-L712` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `new__HomeSlideEdit__c001__trainingList` | `data.list` | `list` | 是 | - | `src/views/publish/slide/homeSlideEdit.vue#L299` |
| `new__HomeSlideEdit__c002__supplyDemandList` | `data.list` | `list` | 是 | - | `src/views/publish/slide/homeSlideEdit.vue#L347` |
| `new__HomeSlideEdit__c003__productListHttp` | `data.list` | `list` | 是 | - | `src/views/publish/slide/homeSlideEdit.vue#L379` |
| `new__HomeSlideEdit__c006__classificationList` | `data.list` | `list` | 是 | - | `src/views/publish/slide/homeSlideEdit.vue#L458` |
| `new__HomeSlideEdit__c008__detail` | `data.slideImg` | `slideImg` | 是 | - | `src/views/publish/slide/homeSlideEdit.vue#L509` |
| `new__HomeSlideEdit__c008__detail` | `data.slideTitle` | `slideTitle` | 是 | - | `src/views/publish/slide/homeSlideEdit.vue#L510` |
| `new__HomeSlideEdit__c008__detail` | `data.link` | `link` | 是 | - | `src/views/publish/slide/homeSlideEdit.vue#L511` |
| `new__HomeSlideEdit__c008__detail` | `data.slideType` | `slideType` | 是 | - | `src/views/publish/slide/homeSlideEdit.vue#L512` |
| `new__HomeSlideEdit__c008__detail` | `data.articleId` | `articleId` | 是 | - | `src/views/publish/slide/homeSlideEdit.vue#L516` |
| `new__HomeSlideEdit__c008__detail` | `data.publishStatus` | `publishStatus` | 是 | - | `src/views/publish/slide/homeSlideEdit.vue#L518` |
| `new__HomeSlideEdit__c008__detail` | `data.infoType` | `infoType` | 是 | - | `src/views/publish/slide/homeSlideEdit.vue#L522` |
| `new__HomeSlideEdit__c008__detail` | `data.articleId` | `articleId` | 是 | - | `src/views/publish/slide/homeSlideEdit.vue#L523` |
| `new__HomeSlideEdit__c008__detail` | `data.articleId` | `articleId` | 是 | - | `src/views/publish/slide/homeSlideEdit.vue#L527` |
| `new__HomeSlideEdit__c008__detail` | `data.slideTitle` | `slideTitle` | 是 | - | `src/views/publish/slide/homeSlideEdit.vue#L528` |
| `new__HomeSlideEdit__c008__detail` | `data.infoType` | `infoType` | 是 | - | `src/views/publish/slide/homeSlideEdit.vue#L530` |
| `new__HomeSlideEdit__c008__detail` | `data.articleId` | `articleId` | 是 | - | `src/views/publish/slide/homeSlideEdit.vue#L533` |
| `new__HomeSlideEdit__c008__detail` | `data.wxPath` | `wxPath` | 是 | - | `src/views/publish/slide/homeSlideEdit.vue#L534` |
| `new__HomeSlideEdit__c008__detail` | `data.articleId` | `articleId` | 是 | - | `src/views/publish/slide/homeSlideEdit.vue#L537` |
| `new__HomeSlideEdit__c008__detail` | `data.infoType` | `infoType` | 是 | - | `src/views/publish/slide/homeSlideEdit.vue#L538` |
| `new__HomeSlideEdit__c008__detail` | `data.wxPath` | `wxPath` | 是 | - | `src/views/publish/slide/homeSlideEdit.vue#L539` |
| `new__HomeSlideEdit__c008__detail` | `data.articleId` | `articleId` | 是 | - | `src/views/publish/slide/homeSlideEdit.vue#L542` |
| `new__HomeSlideEdit__c008__detail` | `data.parentSn` | `parentSn` | 是 | - | `src/views/publish/slide/homeSlideEdit.vue#L546` |
| `new__HomeSlideEdit__c008__detail` | `data.categorySn` | `categorySn` | 是 | - | `src/views/publish/slide/homeSlideEdit.vue#L547` |
| `new__HomeSlideEdit__c008__detail` | `data.articleId` | `articleId` | 是 | - | `src/views/publish/slide/homeSlideEdit.vue#L558` |
| `new__HomeSlideEdit__c008__detail` | `data.categorySn` | `categorySn` | 是 | - | `src/views/publish/slide/homeSlideEdit.vue#L560` |
| `new__HomeSlideEdit__c008__detail` | `data.articleId` | `articleId` | 是 | - | `src/views/publish/slide/homeSlideEdit.vue#L565` |
| `new__HomeSlideEdit__c008__detail` | `data.slideTitle` | `slideTitle` | 是 | - | `src/views/publish/slide/homeSlideEdit.vue#L566` |
| `new__HomeSlideEdit__c008__detail` | `data.articleId` | `articleId` | 是 | - | `src/views/publish/slide/homeSlideEdit.vue#L566` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__choosePic__index`（`src/components/choosePic/index.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `/pc/homeModule`（参数：id, tId, defaultFixed, title，`src/views/publish/slide/homeSlideEdit.vue#L402-L410`）
  - `push` → `new__HomeSlide`（参数：slideType，`src/views/publish/slide/homeSlideEdit.vue#L679-L684`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__choosePic__index`：页面底部常驻挂载 choose-pic（choose-pic 标签、chooseType="slide"、type={large:'new',small:'slide'}、:needCropper="shId !== 161"），由 chooseObj.vis 控制打开、@chooseSuccess 回传图片地址；组件内部承担相册图片列表、COS 上传与裁剪能力。（`src/views/publish/slide/homeSlideEdit.vue#L166-L168`, `src/views/publish/slide/homeSlideEdit.vue#L430-L432`, `src/views/publish/slide/homeSlideEdit.vue#L426-L428`）
- **[api_mutation]** `/infoApp/homeSlide/add | /infoApp/homeSlide/update`：保存与发布共用 addrelease(state)：新增走 /infoApp/homeSlide/add、编辑走 /infoApp/homeSlide/update，POST JSON body 含 shId/slideImg/articleId/slideTitle/slideType/publishStatus/link 及按平台补齐的 parentSn/infoType/categorySn/wxPath/id。（`src/views/publish/slide/homeSlideEdit.vue#L656-L658`, `src/views/publish/slide/homeSlideEdit.vue#L601-L635`）
- **[route_navigation]** `new__HomeSlide (/new/HomeSlide)`：保存并发布成功或点击「返 回」时，returnHomeSlideList() 以 query.slideType 跳回轮播列表页 new__HomeSlide。（`src/views/publish/slide/homeSlideEdit.vue#L677-L685`, `src/views/publish/slide/homeSlideEdit.vue#L155`）
- **[route_navigation]** `/pc/homeModule`：toBannerSet() 会 push /pc/homeModule 并携带 id / tId / defaultFixed / title 四个 query，但模板未绑定该方法（属死代码，见边界说明）；且 /pc 下并无 homeModule 子路由（src/router/index.js L3610-L3662），该目标无对应页面，本页无法真正触发这一跳转。（`src/views/publish/slide/homeSlideEdit.vue#L400-L411`, `src/router/index.js#L3601-L3663`）

- **边界/异常**：提交前校验失败：slideType * 1 === 0 时未选内容或未填轮播标题 → 按 contentType 取 tipMap 提示「请先选择文章 / 请先选择培训课程 / 请先选择供求信息 / 请先选择产品」，或提示「请输入轮播图标题」，均为 $message.warning 并 return，不发起提交。（`src/views/publish/slide/homeSlideEdit.vue#L588-L594`）
- **边界/异常**：提交前校验失败：slideType * 1 === 2 && !haveLink 时未选中活动，或未上传轮播图 → 分别提示「请先选择活动」「请上传轮播图」并 return，不发起提交。（`src/views/publish/slide/homeSlideEdit.vue#L595-L599`）
- **边界/异常**：详情接口返回 errno != '0'（res.errno == '0' 不成立） → 仅 $message.warning(res.errmsg)，this.obj 与各回显字段保持默认值，slideType 仍是 URL query 传入的平台，表单呈现为空白待填状态；但 this.id 已在 created 中按 query 赋好，此时点「保 存」仍走 /infoApp/homeSlide/update（编辑分支）而不是新增，且 publishStatus 默认 -1 使「保 存」按钮可见。（`src/views/publish/slide/homeSlideEdit.vue#L505-L518`, `src/views/publish/slide/homeSlideEdit.vue#L574-L576`）
- **边界/异常**：编辑回显时文章下拉列表里找不到记录对应的 articleId（文章被删除或调换栏目） → articleId 被回填为 res.slideTitle 文本以保留原展示；提交时由 isNaN(this.articleId) 判定改传 articleIdReal。（`src/views/publish/slide/homeSlideEdit.vue#L565-L566`, `src/views/publish/slide/homeSlideEdit.vue#L604`）
- **边界/异常**：拨动「开启外链」开关（el-switch v-model="haveLink"，未绑定 @change） → 不触发任何请求或方法，仅由模板 v-if 立即改变表单结构：开启时隐藏内容类型/栏目/各类内容选择，显示「外链地址」输入框（maxlength=1000、minlength=2）；关闭时恢复内容选择区。（`src/views/publish/slide/homeSlideEdit.vue#L13-L17`, `src/views/publish/slide/homeSlideEdit.vue#L98-L103`）
- **边界/异常**：开启外链（haveLink 为真）提交 → params 的 articleId / parentSn / categorySn / infoType / wxPath 全部被清空，内容来源只剩 link（shId / slideImg / slideTitle / slideType / publishStatus 仍照常提交）；未开外链时相反，link 被清空。（`src/views/publish/slide/homeSlideEdit.vue#L646-L654`）
- **边界/异常**：方法 toBannerSet()（L400-L411）向 /pc/homeModule 的跳转 → 模板中没有任何 @click 绑定该方法、无入口，属未绑定死代码，本页不可达；且该 push 目标并不存在：/pc 下只注册了 homeSet、moduleList、articleCategories、navBarList、ColumnEdit、ExpandEdit（src/router/index.js L3610-L3662），全仓无 /pc/homeModule 路由。PC 官网轮播配置实际在 /pc/homeSet 的 module1 区块（轮播高度 bannerHeight、轮播宽度 bannerWidth，并以「去设置」链接到 /new/HomeSlide?slideType=1）。（`src/views/publish/slide/homeSlideEdit.vue#L400-L411`, `src/views/publish/slide/homeSlideEdit.vue#L152-L156`, `src/router/index.js#L3601-L3663`, `src/views/pc/homeSet/components/module/module1.vue#L21-L45`）
- **边界/异常**：底部 el-dialog title="提示框"（:visible.sync="release_alert"）与其内的「确 定 / 关 闭」按钮 → 脚本中 release_alert 只在 data 中初始化为 false、在「关 闭」中被置 false，从未被置 true，因此该弹窗无入口、不可达；实际发布确认走 $confirm（releaseAlert）。（`src/views/publish/slide/homeSlideEdit.vue#L158-L164`, `src/views/publish/slide/homeSlideEdit.vue#L580-L584`）
- **边界/异常**：方法 preview(item, index) 与 data 中的 imageVis / imageUrl → 模板未绑定 preview（无 @click / @mouseenter），imageVis、imageUrl 也无任何模板引用，属未绑定死代码，图片预览弹窗不可达。（`src/views/publish/slide/homeSlideEdit.vue#L738-L746`, `src/views/publish/slide/homeSlideEdit.vue#L232-L234`）
- **边界/异常**：点击轮播提示文案区域（@click="chooseVis = true"） → 仅把 chooseVis 置 true，但模板中没有任何元素绑定 chooseVis，无可见效果；真正打开选图弹窗的是「选择轮播图」按钮的 _choosePic（chooseObj.vis = true）。（`src/views/publish/slide/homeSlideEdit.vue#L128-L134`, `src/views/publish/slide/homeSlideEdit.vue#L121-L122`, `src/views/publish/slide/homeSlideEdit.vue#L430-L432`）
- **边界/异常**：本页接口调用（getCategoryList / getHomeList / getCourseList / getSupplyDemandList / getProductList / getActivityClassificationList / getActivityList / requestDetail / handleChange / addrelease）在 HTTP 层失败（网络异常或技术性错误） → 这些方法都只在 .then 里判 errno、没有追加 .catch：axios 响应拦截器先弹全局「后台不能连接，请检查网络或联系协会易系统管理员」并 reject，页面里的业务提示与后续赋值都不执行（addrelease 失败时不回写 this.id、表单停留原状；getCategoryList / getHomeList 的网络失败也不影响 created 继续执行，因为 await 已提前放行），rejection 悬空未被捕获。另外 releaseAlert 的 $confirm 未追加 .catch，点「取消」时该 rejection 同样未捕获。（`src/views/publish/slide/homeSlideEdit.vue#L412-L424`, `src/views/publish/slide/homeSlideEdit.vue#L580-L584`, `src/views/publish/slide/homeSlideEdit.vue#L658-L674`, `src/plugins/axios.js#L177-L196`）

## 八、待核实项与不确定性

- **[unresolved_dynamic_url]**（`refId=new__HomeSlideEdit__d001`）：提交地址由 let api = this.id ? '/infoApp/homeSlide/update' : '/infoApp/homeSlide/add' 在三元表达式中动态决定，静态无法唯一解析：编辑态（URL 带 id）提交到 /infoApp/homeSlide/update，新增态提交到 /infoApp/homeSlide/add；契约将调用点登记为未解析动态 URL。（`src/views/publish/slide/homeSlideEdit.vue#L656`, `src/views/publish/slide/homeSlideEdit.vue#L658`）
- **[conditional_shared_component]**（`refId=None`）：轮播图选择依赖共享组件 choose-pic（impactCertainty=conditional，含 6 处内部接口：album.getAlbumImgList、cosInfo.getFileListByShId、cosInfo.updateRemark、tag.classificationList、album.addPhoto、album.addAlbum），其相册分页、COS 上传、裁剪开关（shId !== 161）等内部交互不在本页切片范围内，仅能确认打开与回传两个连接点。（`src/views/publish/slide/homeSlideEdit.vue#L166-L168`, `src/views/publish/slide/homeSlideEdit.vue#L426-L432`）
