# `/pc/ExpandEdit` — 平台官网 > 编辑栏目文章

- **`pageId`**：`pc__ExpandEdit` · **菜单域**：`pc` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/pc/expand/expandEdit.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3654-L3662`

## 一、页面概览

「编辑栏目文章」页（/pc/ExpandEdit）位于「平台官网 -> 编辑栏目文章」，用于编辑某个「单篇文章」类型栏目下的唯一一篇文章：左侧是栏目/发布时间/标题配图/标题/摘要表单，中间挂载 135 编辑器写正文，右侧按钮组提供「发布」与「返回」（「保存」按钮因 publishStatus 恒为 1 实际不渲染）。左侧菜单显隐由后端 res.path 动态重算，但不限制已登录管理员通过 URL 直达，也没有 adminPerm 级别限制。页面在 created 中按 query.categoryArticleSn 调 /admin/infoApp/chamber_guide/getDetailByCategorySn 回填文章，正文经 fullTask.getHtmlStr 还原后交给共享组件内容区（contentDetail + 135Editor）编辑，配图通过共享组件 choose-pic 选图，「发布」提交时按 query.id 是否为空选择 chamberGuideUpdate 或 chamberGuideAdd，成功后 returnBack() 回退。

## 二、四层权限与入口约束

- **访问入口**：左侧导航「平台官网 -> 编辑栏目文章」对应本路由；实际入口为「平台官网 -> 文章栏目」页 src/views/pc/category/articleCategories.vue#L356-L364 的「查看」按钮 categoryLook：当 data.isList === 0（单篇文章类型）时以 router.push({path:'/pc/ExpandEdit', query:{categoryArticleSn: data.categorySn, categoryArticleName: data.categoryName}}) 携带栏目编号与名称进入；也支持已登录管理员直接通过 URL 访问。
- **URL 参数**：categoryArticleSn=栏目编号，取自 $route.query.categoryArticleSn，作为 getDetailByCategorySn 的 categorySn 请求参数，并决定本页是否进入编辑态；categoryArticleName=栏目名称，取自 $route.query.categoryArticleName，非空时「栏目」字段只渲染文本、不再渲染级联选择器

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/pc/ExpandEdit`） · 静态隐藏：`True`
- 路由在 asyncRouterMap 中静态声明了 meta.hidden: true（src/router/index.js#L3654-L3662），未配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内
- 运行时由 permission.js 的 getAddRoute 逐个子路由重算：child.meta.hidden = child.meta.adminPerm ? getCurrentAdminLevel() < child.meta.adminPerm || !!child.meta.hidden : !checkPathExistence(role, route[i].path, path)（src/permission.js#L42-L44）；即后端菜单数据返回该路径时左侧菜单显示、未返回时隐藏，显隐完全由后端菜单数据动态计算

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由 requiresLogin=true 且 isWhiteList=false：未登录（缺 shId/adminId/Authorization）时 beforeEach 直接 next({path:'/login'}) 重定向到登录页（src/permission.js#L158-L168）
- 登录后动态路由由 loadChamberRoutes 全量 addRoutes 注册，beforeEach 只按登录态与 to.matched 上的 meta.adminPerm 决定放行或重定向（src/permission.js#L170-L178）；本路由无 adminPerm 级别限制、physicalRoutePruningGates 为空，因此后端菜单路径只影响左侧导航显隐，不会阻断通过 URL 直达本页

### 2.3 页内控件门控（`uiElementGuards`）
- 「保存」按钮由 v-if="publishStatus !== 1" 控制；data 中 publishStatus 初值为 1，save()/saveCategoryArtice() 全程未改写该字段（仅把它作为 publishStatus 参数塞进请求体），因此当前实现下该按钮不会渲染，实际只能通过「发布」(save(1)) 提交
- 「栏目」字段：categoryArticleName 非空时渲染 <span>{{ categoryArticleName }}</span>，否则 v-else 渲染 el-cascader（:props="{ value: 'categorySn', label: 'categoryName', children: 'list' }"，@change="handleChange"）；但本页 categoryOptions 在 data 中只初始化为空数组、全文件没有任何赋值入口，级联选择器实际没有可选项，handleChange 无从触发
- 「标题配图」的 el-image 预览仅在 query.thumbImg 非空时渲染；「展示阅读列表」el-switch 双向绑定 query.showViews，无 change 处理函数
- 整页 v-loading.fullscreen.lock="loading"，加载文案固定为「文章搬运中，请稍等...」；但 data 中 loading 恒为 false 且本页无任何赋值，全屏遮罩不会出现，按钮级 loading 用的是另一个字段 isLoading

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 3 处前端调用点全部命中后端契约（共 3 条路由，属`xhy-info-service` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件执行（本路由 keepAlive=false，每次进入都重新执行） → 先调用 setUeditorConfig() 把 this.initialFrameHeight 设为 window.innerHeight - 172（该值同时驱动 contentDetail 的 :h 与 135Editor 的 :config-height="initialFrameHeight - 82"），再从 this.$route.query 解构 categoryArticleSn 与 categoryArticleName。；结果：页面各内容区高度按窗口高度自适应；categoryArticleName 非空时「栏目」字段走文本分支，为空时走 el-cascader 分支；但 categoryOptions 在本页恒为空数组且无赋值入口，级联没有可选项，实际无法通过界面选栏目。 （证据：`src/views/pc/expand/expandEdit.vue#L212-L222`, `src/views/pc/expand/expandEdit.vue#L255-L257`, `src/views/pc/expand/expandEdit.vue#L8`, `src/views/pc/expand/expandEdit.vue#L67`）
2. **[created]** 条件：仅在 $route.query.categoryArticleSn 为真时（无该参数则停留在新增态：本页唯一的接口调用 getDetailByCategorySn 被开头的 if 拦截，首屏不发起任何请求） → 把 categoryArticleSn / categoryArticleName 写入 data 后调用 this.getDetailByCategorySn()；该方法开头再拦一次 if (!this.categoryArticleSn) return，随后以 getDetailByCategorySn({shId: this.$getShId(), categorySn: this.categoryArticleSn}) 发起查询。（覆盖 `callId`: pc__ExpandEdit__c001__getDetailByCategorySn）；结果：返回后取 res.data，先 res.contentUrl = await fullTask.getHtmlStr(res.contentUrl || res.article) 把正文还原成 HTML，再用 {id, thumbImg, title, publishTime, contentUrl, foreword, showViews} 整体覆盖 this.query（逐字段 || '' 兜底，showViews 用 res.showViews || false），最后 this.categoryIds = res.categoryIds 留待保存时使用；接口异常时无 catch（未捕获 rejection），表单保持初始值（query.showViews 初值为 true，其余字段为空串）。 （证据：`src/views/pc/expand/expandEdit.vue#L217-L253`）

## 四、用户核心交互流

### 发布（保存）当前栏目文章（`flow_publish_article`）
- **触发入口**：`发布` / `@click="save(1)"`（`src/views/pc/expand/expandEdit.vue#L75`）
- **前置条件**：本页需以 query.categoryArticleSn 进入，否则 this.categoryArticleSn 为空、save() 内不进入任何分支；「保存」按钮因 publishStatus 恒为 1 不渲染，实际提交入口只有「发布」；进入时未做任何必填校验（标题/正文为空也会直接提交）
  1. 条件：无条件（点击「发布」） → save(type) 先做栏目文章分支判断：if (this.categoryArticleSn) return this.saveCategoryArtice(type)。 → 结果：命中 categoryArticleSn 时转交 saveCategoryArtice(type)；未命中（新增态）时函数直接结束，不发请求、无任何提示。 （`src/views/pc/expand/expandEdit.vue#L281-L285`）
  2. 条件：仅在 this.categoryArticleSn 非空时 → saveCategoryArtice(type) 组装 params = {...this.query, shId: this.$getShId(), categorySn: this.categoryArticleSn, contentUrl: this.query.contentUrl, publishStatus: type, thumbImg: this.query.thumbImg || ''}；this.categoryIds?.length 为真时补 params.categoryIds = this.categoryIds.join(',')；this.query.id 非空时补 params.id；按 this.query.id ? chamberGuideUpdate : chamberGuideAdd 选择接口；先置 isLoading = true，再 params.contentUrl = await fullTask.setCosUrl(params.contentUrl)，最后调用选定的接口。（`callId`: pc__ExpandEdit__c002__chamberGuideAdd, pc__ExpandEdit__c003__chamberGuideUpdate） → 结果：errno === 0 时 $message.success(res.errmsg)、isLoading = false 并调用 this.returnBack() 关闭页签返回上一页；errno !== 0 时同样 isLoading = false，但只 $message.warning(res.errmsg) 且停留本页保留已填内容。 （`src/views/pc/expand/expandEdit.vue#L287-L308`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返 回` / `@click="returnBack()"`（`src/views/pc/expand/expandEdit.vue#L76`）
- **前置条件**：无守卫；未保存的正文与表单修改会直接丢弃（仅新增态会在 beforeDestroy 写本地草稿）
  1. 条件：无条件 → 本页自定义的 returnBack() 覆盖了 mixin 同名方法：先 this.$closeTagView() 关闭当前多页签，再 this.$router.go(-1) 回退。 → 结果：关闭页签并回退到上一页，即来源的文章栏目页 /pc/articleCategories；发布成功时也会自动走同一条返回上一页的路径。 （`src/views/pc/expand/expandEdit.vue#L314-L317`, `src/views/pc/expand/expandEdit.vue#L306`）

### 选择标题配图（choose-pic 选图弹窗）（`flow_choose_thumb_image`）
- **触发入口**：`选择图片` / `@click="_choosePic"`（`src/views/pc/expand/expandEdit.vue#L35`）
- **前置条件**：无需前置条件，按钮常驻
  1. 条件：无条件 → _choosePic() 先把 this.chooseObj.list 清空；若 this.query.contentUrl 非空则用 getImgSrc(this.query.contentUrl) 抽出正文中已有图片填入 chooseObj.list；随后 this.chooseObj.vis = true 打开共享选图组件 choose-pic（:chooseObj / :needCropper="true" / :query / :type="{ large: 'new', small: 'expand' }"）。 → 结果：弹出相册/文件选图窗口（组件内部自带 album / cosInfo / tag 等接口），正文里已有的图片会被列出来供复用。 （`src/views/pc/expand/expandEdit.vue#L319-L328`, `src/views/pc/expand/expandEdit.vue#L82-L83`）
  2. 条件：仅在 choose-pic 抛出 @chooseSuccess 事件时 → chooseSuccess(res) 把子组件回传的图片地址写入 this.query.thumbImg。 → 结果：「标题配图」区域立即显示所选图片（经 cosW(100) 缩略）；仅是前端赋值，需再点「发布」才落库。 （`src/views/pc/expand/expandEdit.vue#L310-L312`, `src/views/pc/expand/expandEdit.vue#L29-L37`）

### 正文区插入模板与图片（contentDetail 事件）（`flow_rich_content_edit`）
- **触发入口**：`contentDetail 内容区「模板库插入模板 / 素材库插入图片」回调` / `@confirmTemp="confirmTemp" / @confirmImg="confirmImg"`（`src/views/pc/expand/expandEdit.vue#L8-L9`）
- **前置条件**：contentDetail 包住表单且 135Editor 通过 v-model="query.contentUrl" 同步正文
  1. 条件：无条件 → confirmTemp(html, usage) 按使用方式写正文：usage * 1 === 1 时 this.query.contentUrl = html（整体替换），否则 this.query.contentUrl += html（追加）；confirmImg(imgNode) 则固定执行 this.query.contentUrl += imgNode 追加图片节点。 → 结果：正文 HTML 被替换或追加，135Editor（含 show-save-temp）与 v-model 立即回显，最终随 params.contentUrl 提交。 （`src/views/pc/expand/expandEdit.vue#L259-L269`, `src/views/pc/expand/expandEdit.vue#L67`）

### 选择所属栏目（无 categoryArticleName 时）（`flow_pick_category`）
- **触发入口**：`请选择栏目` / `@change="handleChange"`（`src/views/pc/expand/expandEdit.vue#L15-L18`）
- **前置条件**：仅在 categoryArticleName 为空时渲染该 el-cascader（v-else 分支）；本页 categoryOptions 恒为空数组且没有任何赋值入口，el-cascader 没有可选项，@change 在本页没有可触发的数据来源（新增态实际无法通过界面选中栏目）
  1. 条件：仅在 this.categorySnOptions.length 为真时 → handleChange() 取 cascader 选中路径的最后一级写入 this.query.categorySn。 → 结果：query.categorySn 记为所选栏目编号；清空选择（数组为空）时不做任何赋值，query.categorySn 保持上一次的取值。 （`src/views/pc/expand/expandEdit.vue#L225-L229`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `pc__ExpandEdit__c001__getDetailByCategorySn` | getDetailByCategorySn | `GET /admin/infoApp/chamber_guide/getDetailByCategorySn` | `8b93c96dd82ae52dfad46abf6421c2f94c417ec425cb2a307cb36f6a078e164e` | if (!this.categoryArticleSn) return; | `src/views/pc/expand/expandEdit.vue#L235-L238` |
| `pc__ExpandEdit__c002__chamberGuideAdd` | saveCategoryArtice | `POST /admin/infoApp/chamber_guide/add` | `fbe0d1355adae6d9bba08695a66e98e29baca128689d6041c2275a7c7e9b2a54` | else of if (this.query.id) | `src/views/pc/expand/expandEdit.vue#L303` |
| `pc__ExpandEdit__c003__chamberGuideUpdate` | saveCategoryArtice | `POST /admin/infoApp/chamber_guide/update` | `f3ae0f95afc6db83a6cbb91642d11505a5faa3260a85275622044e5833bbaafb` | if (this.query.id) | `src/views/pc/expand/expandEdit.vue#L303` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `pc__ExpandEdit__c001__getDetailByCategorySn` | `data.contentUrl` | `contentUrl` | 是 | - | `src/views/pc/expand/expandEdit.vue#L241` |
| `pc__ExpandEdit__c001__getDetailByCategorySn` | `data.article` | `article` | 是 | - | `src/views/pc/expand/expandEdit.vue#L241` |
| `pc__ExpandEdit__c001__getDetailByCategorySn` | `data.id` | `id` | 是 | - | `src/views/pc/expand/expandEdit.vue#L243` |
| `pc__ExpandEdit__c001__getDetailByCategorySn` | `data.thumbImg` | `thumbImg` | 是 | - | `src/views/pc/expand/expandEdit.vue#L244` |
| `pc__ExpandEdit__c001__getDetailByCategorySn` | `data.title` | `title` | 是 | - | `src/views/pc/expand/expandEdit.vue#L245` |
| `pc__ExpandEdit__c001__getDetailByCategorySn` | `data.publishTime` | `publishTime` | 是 | - | `src/views/pc/expand/expandEdit.vue#L246` |
| `pc__ExpandEdit__c001__getDetailByCategorySn` | `data.contentUrl` | `contentUrl` | 是 | - | `src/views/pc/expand/expandEdit.vue#L247` |
| `pc__ExpandEdit__c001__getDetailByCategorySn` | `data.foreword` | `foreword` | 是 | - | `src/views/pc/expand/expandEdit.vue#L248` |
| `pc__ExpandEdit__c001__getDetailByCategorySn` | `data.showViews` | `showViews` | 是 | - | `src/views/pc/expand/expandEdit.vue#L249` |
| `pc__ExpandEdit__c001__getDetailByCategorySn` | `data.categoryIds` | `categoryIds` | 是 | - | `src/views/pc/expand/expandEdit.vue#L251` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__contentDetail__index`（`src/components/contentDetail/index.vue`，确定性：`conditional`）
  - `comp__components__135Editor`（`src/components/135Editor.vue`，确定性：`confirmed`）
  - `comp__components__choosePic__index`（`src/components/choosePic/index.vue`，确定性：`conditional`）
  - `comp__components__readList__index`（`src/components/readList/index.vue`，确定性：`confirmed`）
  - `comp__components__wxGzhMove__wxGzhMove`（`src/components/wxGzhMove/wxGzhMove.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/pc/expand/expandEdit.vue#L316`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__contentDetail__index`：页面左侧表单整体被共享组件 contentDetail（tag: contentDetail）包裹，通过 @confirmImg / @confirmTemp 回传正文片段，并按 :h="initialFrameHeight" 控制内容区高度。（`src/views/pc/expand/expandEdit.vue#L8-L64`）
- **[shared_component_open]** `comp__components__135Editor`：右侧正文编辑器为共享组件 135Editor（tag: Editor，id="editor"、show-save-temp、:config-height="initialFrameHeight - 82"），v-model 直接绑定 query.contentUrl。（`src/views/pc/expand/expandEdit.vue#L66-L68`）
- **[shared_component_open]** `comp__components__choosePic__index`：共享选图组件 choose-pic（tag: choose-pic）常驻挂载，由 chooseObj.vis 控制显隐；«选择图片» 触发 _choosePic() 置 vis=true 打开，选完通过 @chooseSuccess 回写 query.thumbImg。（`src/views/pc/expand/expandEdit.vue#L82-L83`, `src/views/pc/expand/expandEdit.vue#L319-L328`）
- **[shared_component_open]** `comp__components__readList__index`：共享阅读列表组件 readList（tag: readList）以 :readObj 挂载，但本页 readObj.vis 初值 false 且没有任何赋值入口，弹窗不会被打开（保留能力、暂无入口）。（`src/views/pc/expand/expandEdit.vue#L85`, `src/views/pc/expand/expandEdit.vue#L171-L175`）
- **[shared_component_open]** `comp__components__wxGzhMove__wxGzhMove`：公众号搬运组件 wxGzhMove（tag: wxGzhMove）以 :wxNews 挂载并监听 @moveSuccess，但本页 wxNews.vis 恒为 false，没有打开入口，搬运成功回调 moveSuccess 当前无触发路径。（`src/views/pc/expand/expandEdit.vue#L86`, `src/views/pc/expand/expandEdit.vue#L130-L133`）
- **[route_navigation]** `router.go(-1)`：「返 回」按钮与发布成功后的回调都调用 returnBack()：$closeTagView() 关闭页签后 $router.go(-1) 返回上一页（来源的文章栏目页 /pc/articleCategories）。（`src/views/pc/expand/expandEdit.vue#L314-L317`）
- **[storage_write]** `localStorage:expandDditAddObj_<shId>`：beforeDestroy 中，当 this.id 与 this.categoryArticleSn 都为空（新增态）时，把 {categorySnOptions, publishTime, thumbImg, title, foreword, contentUrl, showViews} 序列化写入 localStorage 键 `expandDditAddObj_${this.$getShId()}` 作为草稿。（`src/views/pc/expand/expandEdit.vue#L193-L206`）

- **边界/异常**：未携带 query.categoryArticleSn 直接进入本页（新增态） → created 只执行 setUeditorConfig 与解构，不发起 getDetailByCategorySn；此时点「发布」save() 内 if 不成立、函数直接结束，既不发请求也无任何提示（静默无响应）。（`src/views/pc/expand/expandEdit.vue#L217-L222`, `src/views/pc/expand/expandEdit.vue#L282-L285`）
- **边界/异常**：任何状态下查看「保存」按钮 → publishStatus 在 data 中固定为 1 且页面从不修改它，v-if="publishStatus !== 1" 恒为假，「保存」按钮不会渲染；提交只能通过 save(1)。（`src/views/pc/expand/expandEdit.vue#L72-L74`, `src/views/pc/expand/expandEdit.vue#L177`, `src/views/pc/expand/expandEdit.vue#L293`）
- **边界/异常**：观察全屏遮罩 v-loading.fullscreen.lock="loading" → loading 在 data 中恒为 false 且全页无赋值语句，全屏「文章搬运中，请稍等...」遮罩不会出现；提交期间只有按钮上的 isLoading 生效。（`src/views/pc/expand/expandEdit.vue#L2-L4`, `src/views/pc/expand/expandEdit.vue#L122-L123`, `src/views/pc/expand/expandEdit.vue#L301-L304`）
- **边界/异常**：新增态（无 id 且无 categoryArticleSn）离开页面 → beforeDestroy 会写 localStorage 草稿；清除分支 if (this.beforAdd) localStorage.removeItem(...) 因 beforAdd 始终为 false 而不可达，草稿不会被本页清理。（`src/views/pc/expand/expandEdit.vue#L193-L210`, `src/views/pc/expand/expandEdit.vue#L188`）
- **边界/异常**：readList 与 wxGzhMove 两个共享组件的弹窗入口 → 两个组件都已挂载，但 readObj.vis 与 wxNews.vis 在本页始终为 false，没有任何代码把它们置 true，因此阅读列表弹窗与公众号搬运弹窗无入口可打开，moveSuccess 回调不可达。（`src/views/pc/expand/expandEdit.vue#L85-L86`, `src/views/pc/expand/expandEdit.vue#L171-L175`, `src/views/pc/expand/expandEdit.vue#L130-L133`）
- **边界/异常**：getDetailByCategorySn 返回的正文为空 → fullTask.getHtmlStr(res.contentUrl || res.article) 两者都为空时 contentUrl 写入空串，右侧编辑器打开为空正文，表单其余字段按 || '' 兜底。（`src/views/pc/expand/expandEdit.vue#L239-L250`）
- **边界/异常**：保存/发布接口返回 errno !== 0 → isLoading 复位为 false 并 $message.warning(res.errmsg)，不调用 returnBack()，页面停留在编辑态保留已填内容。（`src/views/pc/expand/expandEdit.vue#L303-L307`）
- **边界/异常**：正文为内联 HTML（尚未转成 COS 富文本地址）时提交 → 提交前 params.contentUrl = await fullTask.setCosUrl(params.contentUrl) 会先把富文本内容上传为 COS txt 地址再发给后端（内容与加载时一致且已有旧地址时直接复用旧地址、不再上传）；上传失败时该 await 抛出且无 catch，接口不会发出、isLoading 停在 true。（`src/views/pc/expand/expandEdit.vue#L300-L303`）
- **边界/异常**：详情或提交请求在网络层失败（promise reject） → getDetailByCategorySn 与 saveCategoryArtice 的 .then 链都没有 catch：详情失败时表单保持初始值；提交失败时 .then 不执行、isLoading 停在 true（「发布」按钮一直显示 loading）；业务侧无提示，仅全局 axios 响应拦截器统一弹「后台不能连接，请检查网络或联系协会易系统管理员」（登录过期/401/556 等分支除外）。（`src/plugins/axios.js#L177-L196`, `src/views/pc/expand/expandEdit.vue#L287-L308`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：页面依赖的 contentDetail（内部 2 个接口，含 src/api/new.js#addTemplate）、choose-pic（内部 6 个接口：相册/文件列表/备注/分类/加图/建相册）、wxGzhMove（内部 1 个接口 src/api/new.js#getArticleFromWx）的交互细节封装在各自组件内，未在本页切片展开，也未计入本页 apiCalls。（`src/views/pc/expand/expandEdit.vue#L8-L9`, `src/views/pc/expand/expandEdit.vue#L82-L86`）
- **[untraceable_response_transform]**（`refId=None`）：getDetailByCategorySn 返回后正文经 await fullTask.getHtmlStr(res.contentUrl || res.article) 还原为 HTML，提交前又经 fullTask.setCosUrl(...) 转存资源；这两个由 @/utils/fullInput 提供的异步转换未在本页展开，其内部 COS 读写与失败分支属运行时行为。（`src/views/pc/expand/expandEdit.vue#L241`, `src/views/pc/expand/expandEdit.vue#L302`）
- **[runtime_dependent]**（`refId=None`）：initialFrameHeight = window.innerHeight - 172 依赖浏览器窗口高度，直接决定 contentDetail 的 :h 与 135Editor 的 :config-height，属运行时动态值；同时 categoryOptions 在本页 data 中仅为空数组、全文件无赋值入口（created 也未拉取），级联选择器实际没有可选项，新增态的栏目选择在本页没有可用数据来源。（`src/views/pc/expand/expandEdit.vue#L255-L257`, `src/views/pc/expand/expandEdit.vue#L15-L18`）
