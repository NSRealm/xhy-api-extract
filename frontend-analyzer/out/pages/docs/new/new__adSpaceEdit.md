# `/new/adSpaceEdit` — 信息发布 > 编辑广告

- **`pageId`**：`new__adSpaceEdit` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/publish/adSpace/adSpaceEdit.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L696-L704`

## 一、页面概览

「编辑广告」页（/new/adSpaceEdit，左侧导航「信息发布 -> 编辑广告」）是广告位的新增/编辑表单页：既由广告列表「编辑」携 ?id= 进入，也可由「添加广告位」不带参数进入。菜单显隐由 permission.js 按后端 res.path 动态重算，但不影响已登录用户以 URL 直达。首屏 created 中读取 ?id=，带 id 才请求 GET /admin/adSpace/detail 回填在线状态、正文与跳转配置（无 id 不发请求、直接进入新增表单）；页面主体由共享组件 contentDetail（基本配置/模板库/素材库/样式四 Tab）、jump-card 跳转配置卡、135Editor 富文本编辑器与 choose-pic 选图器组成。核心操作「保存」(submitPublish(0)) 与「发布」(submitPublish(1)) 共用标题/图片校验、二次确认与 adSpaceUpdate/adSpaceCreate 写库流程，成功后 returnBack 关闭页签并返回上一页（来源为广告列表 /new/adSpaceList）。

## 二、四层权限与入口约束

- **访问入口**：由「广告列表」页（/new/adSpaceList）行内「编辑」按钮携 query.id 跳转，或顶栏「添加广告位」按钮不带参数跳转；左侧导航对应「信息发布 -> 编辑广告」，也可在登录后直接以 /new/adSpaceEdit（可带 ?id=）访问。
- **URL 参数**：id=广告 ID（created 中从 this.$route.query 解构后赋给 this.adId；缺省即新增广告，getDetail 首行 `if (!this.adId) return this.showSon = true;` 不发请求）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/adSpaceEdit`） · 静态隐藏：`True`
- 静态路由表为该子路由声明了隐藏标记（meta.hidden: true），但没有配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内
- 运行时由 permission.js 第 42–44 行按后端返回的 res.path 重算 child.meta.hidden：后端返回 /new/adSpaceEdit 时按后端菜单数据显示（hidden 置 false，左侧出现「编辑广告」），未返回时 hidden 为 true；该计算只作用于左侧导航展示，不影响路由注册

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 免登录白名单内，进入前须通过登录态校验（缺少 shId / adminId / Authorization 时 beforeEach 重定向至 /login）
- 登录后动态路由全量 router.addRoutes 注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截，本路由无 meta.adminPerm，不按后端菜单路径拦截 URL 直达
- 无 proRouter 物理裁剪等注册门槛，已登录用户可直接以 /new/adSpaceEdit?id=… 直达本页

### 2.3 页内控件门控（`uiElementGuards`）
- 「保存」按钮仅在 v-if="!online" 成立时渲染：详情返回 online 为真（已上线）时隐藏保存、只保留「发布」；两个提交按钮均绑定 :loading="isLoading"
- 广告图片预览由 v-if="adForm.bannerImg" 控制，:preview-src-list="[adForm.bannerImg]"、:src="adForm.bannerImg | cosW(200)"，无图时显示「暂无」
- 跳转配置区 jump-card 受 v-if="showSon" 控制：新增态在 getDetail 首行立即置真，编辑态在 /admin/adSpace/detail 的链式 .then 中置真；:mod="[0,1]" 只渲染「小程序跳转」(name=1) 与「内部跳转」(name=0) 两个 Tab
- jump-card 的初始 Tab 由 :childActiveName="activeName" 决定，activeName 在详情回填时取 res.outer ? '1' : '0'
- 135Editor 通过 @ready="editorReady" 在编辑器实例就绪后写入 this.ueditor；未就绪时 confirmTemp/confirmImg 首行 `if (!this.ueditor) return;` 直接忽略插入
- 编辑器以 show-save-temp 显示工具栏「保存模板」按钮，:config-height="initialFrameHeight - 82" 随窗口高度自适应

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 3 处前端调用点全部命中后端契约（共 3 条路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 先执行 setUeditorConfig()：把 initialFrameHeight 置为 window.innerHeight - 172（模板再把它减 82 作为 135Editor 的 :config-height）；随后从 this.$route.query 解构 id 赋给 this.adId，并同步调用 this.getDetail()。；结果：编辑器高度按窗口高度自适应；adId 是否为空决定第二步走编辑回填还是新增空表单。 （证据：`src/views/publish/adSpace/adSpaceEdit.vue#L130-L134`, `src/views/publish/adSpace/adSpaceEdit.vue#L186-L188`, `src/views/publish/adSpace/adSpaceEdit.vue#L61-L63`）
2. **[created]** 条件：仅在 this.adId 非空（URL 携带 ?id=）时发包；否则 `if (!this.adId) return this.showSon = true;` 直接置 showSon 为真、不请求接口 → 调用 adSpaceDetail({id: this.adId}) 请求 /admin/adSpace/detail；errno !== 0 时回调内仅 $message.warning(res.errmsg) 后 return（链式 .then 仍会把 showSon 置真）；成功则回填 this.online、this.activeName（res.outer ? '1' : '0'）、正文（await fullTask.getHtmlStr(res.contentUrl || res.article)，把 fullInput txt 地址下载成 HTML）以及 adForm 的 bannerImg / title / appId / contentUrl / pagePath / path，最后在链式 .then 中置 this.showSon = true 以挂载 jump-card。（覆盖 `callId`: new__adSpaceEdit__c001__adSpaceDetail）；结果：编辑态回填在线状态（决定「保存」按钮是否渲染）与广告内容；showSon 置真后跳转配置区渲染，135Editor 通过 watch(value) 在 readyFlag 为真时 setContent 渲染正文。 （证据：`src/views/publish/adSpace/adSpaceEdit.vue#L138-L160`, `src/views/publish/adSpace/adSpaceEdit.vue#L43-L55`, `src/utils/fullInput.js#L57-L68`, `src/components/135Editor.vue#L124-L129`）

## 四、用户核心交互流

### 保存广告（不上线）（`flow_save_ad`）
- **触发入口**：`保存` / `@click="submitPublish(0)"`（`src/views/publish/adSpace/adSpaceEdit.vue#L66-L67`）
- **前置条件**：「保存」按钮仅在 v-if="!online" 成立时渲染（详情返回 online 为真时该按钮不存在）；adForm.title 非空；adForm.bannerImg 非空；弹出 `$confirm` 二次确认并点「确定」
  1. 条件：无条件 → 校验 adForm.title 与 adForm.bannerImg：为空时分别 $message.warning('请输入广告标题！') / $message.warning('请上传广告图片！') 并 return，不进入确认与发包。 → 结果：任一必填项缺失即中止保存，无任何网络请求。 （`src/views/publish/adSpace/adSpaceEdit.vue#L201-L202`）
  2. 条件：仅在标题与图片均非空时 → `await this.$confirm(`您确定要${val ? '发布' : '保存'}吗？`, '提示', {type: 'warning'})`，此处 val=0，弹窗文案为「您确定要保存吗？」。 → 结果：用户点「确定」才继续；取消使 await 抛错，函数中断且不发包。 （`src/views/publish/adSpace/adSpaceEdit.vue#L204-L206`）
  3. 条件：仅在二次确认通过后 → 按 `let api = this.adId ? adSpaceUpdate : adSpaceCreate` 选择写接口；组装 `{...this.adForm, shId: this.$getShId(), online: 0, outer: this.activeName === '1'}`，令 params.pagePath = this.adForm.path，adId 存在时补 params.id；置 isLoading = true 后 `params.contentUrl = await fullTask.setCosUrl(params.contentUrl)` 把正文上传 COS 换回地址、`delete params.article`；`await api(params)` 完成后 isLoading = false 并按 `res.errno === 0 ? 'success' : 'warning'` 提示 res.errmsg。（`callId`: new__adSpaceEdit__c002__adSpaceCreate, new__adSpaceEdit__c003__adSpaceUpdate） → 结果：以 online=0 落库保存（编辑走 /admin/adSpace/update，新增走 /admin/adSpace/create）；errno 非 0 时只提示 res.errmsg、停留在本页。 （`src/views/publish/adSpace/adSpaceEdit.vue#L208-L225`, `src/utils/fullInput.js#L88-L104`）
  4. 条件：仅在 res.errno === 0 时 → 执行 `res.errno === 0 && this.returnBack()`：先 $closeTagView() 关闭当前页签，再 $router.go(-1) 返回上一页。 → 结果：保存成功后返回来源页（正常为广告列表 /new/adSpaceList）。 （`src/views/publish/adSpace/adSpaceEdit.vue#L226`, `src/views/publish/adSpace/adSpaceEdit.vue#L229-L232`, `src/common/mixin.js#L422-L426`）

### 发布广告（上线）（`flow_publish_ad`）
- **触发入口**：`发布` / `@click="submitPublish(1)"`（`src/views/publish/adSpace/adSpaceEdit.vue#L68`）
- **前置条件**：「发布」按钮始终渲染（无 v-if 守卫），仅 :loading="isLoading"；adForm.title 非空且 adForm.bannerImg 非空；弹出 `$confirm` 二次确认并点「确定」
  1. 条件：无条件 → 同一套前置校验：标题为空提示「请输入广告标题！」、图片为空提示「请上传广告图片！」并 return。 → 结果：校验不通过则中止，不进入确认与发包。 （`src/views/publish/adSpace/adSpaceEdit.vue#L200-L202`）
  2. 条件：仅在标题与图片均非空时 → `await this.$confirm(`您确定要${val ? '发布' : '保存'}吗？`, '提示', {type: 'warning'})`，此处 val=1，弹窗文案为「您确定要发布吗？」。 → 结果：确认后继续；取消则中断。 （`src/views/publish/adSpace/adSpaceEdit.vue#L204-L206`）
  3. 条件：仅在二次确认通过后 → 与保存相同的组装逻辑，但 online 取 val=1，且 outer 取 `this.activeName === '1'`（由 jump-card 当前 Tab 决定）；正文经 fullTask.setCosUrl 上传 COS 后，按 adId 是否存在调用 adSpaceUpdate 或 adSpaceCreate。 → 结果：以 online=1 落库发布，成功后同保存流程返回上一页。 （`src/views/publish/adSpace/adSpaceEdit.vue#L208-L226`）
  4. 条件：仅在 res.errno === 0 时 → returnBack()：$closeTagView() 关闭页签 + this.$router.go(-1) 返回上一页。 → 结果：发布成功即离开编辑页回到来源列表。 （`src/views/publish/adSpace/adSpaceEdit.vue#L226-L232`）

### 从选图器选择广告图片（`flow_choose_banner`）
- **触发入口**：`选择图片` / `@click="_choosePic"`（`src/views/publish/adSpace/adSpaceEdit.vue#L18`）
- **前置条件**：choose-pic 常驻挂载于页面底部（:chooseObj="chooseObj"、:type="{ large: 'ad', small: 'banner' }"、chooseType="ad"、needCropper）
  1. 条件：无条件 → _choosePic() 将 this.chooseObj.vis 置真，choose-pic 内 v-if="chooseObj.vis" 的「选择图片」弹窗随即打开；chooseType='ad' 时弹窗展示「默认广告图片」折叠面板作为图片来源之一。 → 结果：弹出选图弹窗，可选本地/远程上传或相册图片。 （`src/views/publish/adSpace/adSpaceEdit.vue#L178-L180`, `src/components/choosePic/index.vue#L3`, `src/components/choosePic/index.vue#L52-L53`）
  2. 条件：仅在选定图片并经 needCropper 裁剪/上传成功（组件内部 this.$emit('chooseSuccess', url)）时 → 本页 chooseSuccess(item) 把 this.adForm.bannerImg 设为回传地址。 → 结果：广告图片回填后由 v-if="adForm.bannerImg" 的 el-image 立即预览，提交时作为 params.bannerImg 一并落库。 （`src/views/publish/adSpace/adSpaceEdit.vue#L182-L184`, `src/views/publish/adSpace/adSpaceEdit.vue#L74-L75`, `src/components/choosePic/index.vue#L507-L515`）

### 把模板/素材/样式插入富文本正文（`flow_insert_template_or_image`）
- **触发入口**：`contentDetail 面板「模板库 / 素材库 / 样式」Tab` / `@confirmTemp="confirmTemp" / @confirmImg="confirmImg"`（`src/views/publish/adSpace/adSpaceEdit.vue#L5-L7`）
- **前置条件**：contentDetail 的 showTopTab 默认 true，渲染「基本配置 / 模板库 / 素材库 / 样式」四个 Tab，本页表单位于默认的「基本配置」插槽内；this.ueditor 已由 135Editor 的 @ready 回调赋值，未就绪时插入被静默忽略
  1. 条件：仅在 this.ueditor 非空时 → 在「模板库」选择模板后，contentDetail 内 tempLoad 抛 confirmTemp(html, usage) 并原样转发父组件；父组件判断 `usage * 1 === 1` 成立则 this.ueditor.setContent(html || '')（整体覆盖），否则 this.ueditor.focus() 后 execCommand("inserthtml", html)（追加插入）。 → 结果：模板 HTML 覆盖或追加写入右侧 135Editor 正文，并随 v-model 同步到 adForm.contentUrl。 （`src/views/publish/adSpace/adSpaceEdit.vue#L162-L170`, `src/components/contentDetail/index.vue#L15-L16`, `src/components/contentDetail/index.vue#L139-L141`）
  2. 条件：仅在 this.ueditor 非空且在「素材库」选定图片时 → imgLibLoad 抛 confirmImg(imgNode)，父组件 confirmImg 执行 this.ueditor.focus() 与 execCommand("inserthtml", imgNode) 把图片节点插入正文。 → 结果：图片节点插入正文，提交时随富文本一并上传 COS。 （`src/views/publish/adSpace/adSpaceEdit.vue#L172-L176`, `src/components/contentDetail/index.vue#L18`, `src/components/contentDetail/index.vue#L143-L145`）
  3. 条件：仅在「样式」Tab 选定样式时 → styleTemp 抛 confirmStyle(html)，contentDetail 内部转调 this.confirmTemp(html)（usage 为 undefined，`usage * 1 === 1` 不成立，走追加分支）后再转发父组件。 → 结果：样式片段追加进正文。 （`src/components/contentDetail/index.vue#L20`, `src/components/contentDetail/index.vue#L147-L149`）

### 切换广告跳转方式（内部跳转 / 小程序跳转）（`flow_switch_jump_type`）
- **触发入口**：`「内部跳转」「小程序跳转」Tab` / `jump-card 的 el-tabs before-leave → @changeActive="e => activeName = e"`（`src/views/publish/adSpace/adSpaceEdit.vue#L43-L44`, `src/components/util/jumpCard.vue#L2`）
- **前置条件**：showSon 为真（jump-card 已由 v-if="showSon" 挂载）；jump-card 的 :mod="[0,1]" 只渲染 name='1'（小程序跳转）与 name='0'（内部跳转）两个 Tab
  1. 条件：无条件 → 切换 Tab 触发 jumpCard.beforeLeave：先把旧 Tab 的 value.path 存入 pathValMap[oldActiveName]（oldActiveName !== '3' 时），再把新 Tab 的 pathValMap[activeName] 写回 this.value.path，并 $emit('changeActive', activeName)；本页 `@changeActive="e => activeName = e"` 同步更新 this.activeName。 → 结果：Tab 与 activeName 保持一致：提交时 outer 取 this.activeName === '1'，pagePath 取当前 Tab 输入的页面路径。 （`src/views/publish/adSpace/adSpaceEdit.vue#L43-L44`, `src/components/util/jumpCard.vue#L217-L225`）
  2. 条件：仅在进入对应 Tab 后填写表单时 → 「小程序跳转」Tab 的输入框直接 v-model 到 value.appId / value.path（value 即本页 adForm），validatePath 要求非空 path 必须以 "/" 开头否则提示「小程序路径不正确，应以"/"开头！」；「内部跳转」Tab 由 internal-jump-url 组件 v-model="value.path" 选择站内页面。注意这些 rules 只在调用 jumpCard 的 formValidate() 时生效，本页 submitPublish 提交前未调用，故 appId 必填与 path 前缀校验实际不拦截保存/发布。 → 结果：跳转目标（appId / pagePath）写入 adForm，随保存或发布一起提交。 （`src/components/util/jumpCard.vue#L26-L41`, `src/components/util/jumpCard.vue#L53-L64`, `src/components/util/jumpCard.vue#L133-L140`, `src/components/util/jumpCard.vue#L152-L181`, `src/views/publish/adSpace/adSpaceEdit.vue#L200-L226`）

### 返回上一页（放弃编辑）（`flow_return_back`）
- **触发入口**：`返 回` / `@click="returnBack()"`（`src/views/publish/adSpace/adSpaceEdit.vue#L69`）
  1. 条件：无条件 → returnBack() 先执行 $closeTagView()（从 Vuex tagsView.visitedViews 移除当前页签并 commit SET_NEED_REFRESH），再 this.$router.go(-1) 返回上一页。 → 结果：当前编辑页签关闭并回退到来源页（通常为广告列表 /new/adSpaceList）；未保存的修改不保留。 （`src/views/publish/adSpace/adSpaceEdit.vue#L229-L232`, `src/common/mixin.js#L422-L426`, `src/common/index.js#L250-L260`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `new__adSpaceEdit__c001__adSpaceDetail` | 初始化/加载 | `GET /admin/adSpace/detail` | `8297c9f2fdbbbf4d9afcfe6a9e7abac54385310b26cff3bd212cebf9cfc83abe` | if (!this.adId) return this.showSon = true; | `src/views/publish/adSpace/adSpaceEdit.vue#L140-L142` |
| `new__adSpaceEdit__c002__adSpaceCreate` | 保存 | `POST /admin/adSpace/create` | `d288c2974e7fc6970a37d11e3b055d7fe58726e8deee891cd98092b0e9b822dc` | else of if (this.adId) | `src/views/publish/adSpace/adSpaceEdit.vue#L223` |
| `new__adSpaceEdit__c003__adSpaceUpdate` | 保存 | `POST /admin/adSpace/update` | `5cac8cb46e67743433f67bb5895cfb3d1b3466c3c18bcbb4b4c3dac1f1b25cec` | if (this.adId) | `src/views/publish/adSpace/adSpaceEdit.vue#L223` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `new__adSpaceEdit__c001__adSpaceDetail` | `data.online` | `online` | 是 | - | `src/views/publish/adSpace/adSpaceEdit.vue#L145` |
| `new__adSpaceEdit__c001__adSpaceDetail` | `data.outer` | `outer` | 是 | - | `src/views/publish/adSpace/adSpaceEdit.vue#L146` |
| `new__adSpaceEdit__c001__adSpaceDetail` | `data.contentUrl` | `contentUrl` | 是 | - | `src/views/publish/adSpace/adSpaceEdit.vue#L148` |
| `new__adSpaceEdit__c001__adSpaceDetail` | `data.article` | `article` | 是 | - | `src/views/publish/adSpace/adSpaceEdit.vue#L148` |
| `new__adSpaceEdit__c001__adSpaceDetail` | `data.bannerImg` | `bannerImg` | 是 | - | `src/views/publish/adSpace/adSpaceEdit.vue#L150` |
| `new__adSpaceEdit__c001__adSpaceDetail` | `data.title` | `title` | 是 | - | `src/views/publish/adSpace/adSpaceEdit.vue#L151` |
| `new__adSpaceEdit__c001__adSpaceDetail` | `data.appId` | `appId` | 是 | - | `src/views/publish/adSpace/adSpaceEdit.vue#L152` |
| `new__adSpaceEdit__c001__adSpaceDetail` | `data.contentUrl` | `contentUrl` | 是 | - | `src/views/publish/adSpace/adSpaceEdit.vue#L153` |
| `new__adSpaceEdit__c001__adSpaceDetail` | `data.pagePath` | `pagePath` | 是 | - | `src/views/publish/adSpace/adSpaceEdit.vue#L154` |
| `new__adSpaceEdit__c001__adSpaceDetail` | `data.pagePath` | `pagePath` | 是 | - | `src/views/publish/adSpace/adSpaceEdit.vue#L155` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__contentDetail__index`（`src/components/contentDetail/index.vue`，确定性：`conditional`）
  - `comp__components__util__jumpCard`（`src/components/util/jumpCard.vue`，确定性：`conditional`）
  - `comp__components__135Editor`（`src/components/135Editor.vue`，确定性：`confirmed`）
  - `comp__components__choosePic__index`（`src/components/choosePic/index.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/publish/adSpace/adSpaceEdit.vue#L231`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__contentDetail__index`：左侧内容面板容器：showTopTab 默认 true 渲染「基本配置 / 模板库 / 素材库 / 样式」四 Tab，本页把标题、广告图与 jump-card 放入基本配置插槽，并通过 confirmTemp/confirmImg 接收模板与图片插入；组件内部「保存为模板/样式」弹窗会调用 src/api/new.js#addTemplate（组件内 2 处调用），但该弹窗只能由父组件调用 addTemp 打开，本页从未调用，故在本页不可达。（`src/views/publish/adSpace/adSpaceEdit.vue#L5-L59`, `src/components/contentDetail/index.vue#L4-L21`, `src/components/contentDetail/index.vue#L159-L173`）
- **[shared_component_open]** `comp__components__util__jumpCard`：跳转配置卡：v-model=adForm、:mod="[0,1]"、:childActiveName=activeName，通过 changeActive 事件把当前 Tab 回写给父组件的 activeName；mounted 中 mod.includes(0) 时用 internal-jump-url 加载初始站内路径。（`src/views/publish/adSpace/adSpaceEdit.vue#L43-L55`, `src/components/util/jumpCard.vue#L202-L205`）
- **[shared_component_open]** `comp__components__135Editor`：右侧 135Editor 富文本编辑器（v-model=adForm.contentUrl、:config-height=initialFrameHeight-82、show-save-temp）：created 中按需注入 135editorPlugin 下的 ueditor 脚本，ready 后把实例通过 @ready 回抛给 editorReady，并把「保存模板」工具栏事件经 $bus 转成 addTemp-<id> 事件抛出；本页未监听该事件（见 edgeCases）。（`src/views/publish/adSpace/adSpaceEdit.vue#L61-L63`, `src/components/135Editor.vue#L135-L149`, `src/components/135Editor.vue#L369-L374`）
- **[shared_component_open]** `comp__components__choosePic__index`：选图器组件常驻挂载（chooseType='ad'、needCropper、:type={large:'ad', small:'banner'}），由 _choosePic 打开，选择/裁剪成功后经 chooseSuccess 回填 adForm.bannerImg；其内部相册、文件列表、分类与上传等 6 处接口由组件自身发起。（`src/views/publish/adSpace/adSpaceEdit.vue#L74-L75`, `src/views/publish/adSpace/adSpaceEdit.vue#L178-L184`）
- **[file_upload_cos]** `src/api/cos.js#uploadRichTextContent`：保存/发布前 `params.contentUrl = await fullTask.setCosUrl(params.contentUrl)`：正文非 fullInput txt 地址时先 requestCosAuth 取服务端 COS 凭证再 putObject 上传为 fullInput-*.txt，返回 https 地址回写 params.contentUrl；内容与 oldDataMap 中旧值一致时直接复用旧地址，不重复上传。（`src/views/publish/adSpace/adSpaceEdit.vue#L220`, `src/utils/fullInput.js#L88-L104`, `src/api/cos.js#L209-L237`）
- **[other]** `src/utils/fullInput.js#FullTaskClass.getHtmlStr`：详情回填时 `await fullTask.getHtmlStr(res.contentUrl || res.article)`：地址若为 fullInput txt 形式，则用原生 axios GET 下载正文并递归解包内嵌地址，转成 HTML 赋给 adForm.contentUrl（135Editor 的 ready/watch 也会对 value 做一次同样的下载转换）。（`src/views/publish/adSpace/adSpaceEdit.vue#L148`, `src/utils/fullInput.js#L57-L68`, `src/components/135Editor.vue#L177-L178`）
- **[vuex_write]** `Vuex:tagsView/SET_NEED_REFRESH`：returnBack 调 $closeTagView()：从 tagsView.visitedViews 匹配当前路由页签并 commit SET_NEED_REFRESH=true、dispatch delVisitedViews 关闭页签，随后才 router.go(-1)。（`src/common/mixin.js#L422-L426`, `src/common/index.js#L250-L260`）
- **[route_navigation]** `router.go(-1)`：保存/发布成功（res.errno === 0）与点「返 回」都会执行 this.$router.go(-1) 返回上一页，不携带任何 query。（`src/views/publish/adSpace/adSpaceEdit.vue#L226-L232`）

- **边界/异常**：URL 未携带 ?id=（新增广告） → getDetail 首行 `if (!this.adId) return this.showSon = true;` 直接返回：不请求 /admin/adSpace/detail，adForm 保持空值，jump-card 立即可用。（`src/views/publish/adSpace/adSpaceEdit.vue#L138-L139`, `src/views/publish/adSpace/adSpaceEdit.vue#L105-L112`）
- **边界/异常**：/admin/adSpace/detail 返回 errno !== 0 → 回调内只 $message.warning(res.errmsg) 后 return，adForm 不被改写；但链式 .then 仍会把 showSon 置真，于是跳转配置区仍渲染、表单为空。（`src/views/publish/adSpace/adSpaceEdit.vue#L143`, `src/views/publish/adSpace/adSpaceEdit.vue#L157-L159`）
- **边界/异常**：标题或广告图片为空时点「保存」/「发布」 → 分别提示「请输入广告标题！」「请上传广告图片！」并 return，不弹确认框、不发写请求、isLoading 保持 false。（`src/views/publish/adSpace/adSpaceEdit.vue#L200-L202`）
- **边界/异常**：二次确认框被取消或关闭 → `await this.$confirm(...)` 抛出 reject：submitPublish 没有 try/catch，该 reject 沿按钮点击形成的 Promise 链抛出（未处理的 Promise rejection，控制台报错），不调用 adSpaceUpdate / adSpaceCreate，也不会执行 contentUrl 的 COS 上传（此时 isLoading 尚未置 true）。（`src/views/publish/adSpace/adSpaceEdit.vue#L204-L206`, `src/views/publish/adSpace/adSpaceEdit.vue#L219-L223`）
- **边界/异常**：保存/发布请求或正文 COS 上传发生技术异常（axios 响应错误拦截器统一提示后 reject） → submitPublish 没有 try/catch：若 fullTask.setCosUrl 或 api(params) reject，await 之后的 isLoading = false、$message[...] 与 returnBack 均不执行；api(params) 失败时 isLoading 停在 true（按钮持续 loading），rejection 未被捕获。（`src/views/publish/adSpace/adSpaceEdit.vue#L219-L226`）
- **边界/异常**：httpRequestCos 方法（调用 src/api/cos.js#cosUploadFile 上传广告图） → 该方法在本页模板（135Editor 未绑定 http-request 之类的 prop）与脚本中均无任何调用点，属未绑定死代码、无入口不可达；广告图实际由 choose-pic 组件内部上传，正文由 fullTask.setCosUrl 上传。（`src/views/publish/adSpace/adSpaceEdit.vue#L194-L198`, `src/views/publish/adSpace/adSpaceEdit.vue#L61-L63`, `src/views/publish/adSpace/adSpaceEdit.vue#L74-L75`）
- **边界/异常**：点击 135Editor 工具栏「保存模板」按钮（show-save-temp 已开启，saveTemp 通过 bus 事件触发） → 135Editor.saveTemp 以 `addTemp-${this.id}`（本页即 addTemp-editor）事件把正文抛出，但本页 Editor 未绑定该监听，事件无处理器、点击静默无响应；本页也从未调用 contentDetail 的 addTemp，故共享组件内「保存为模板/样式」弹窗同样无入口，模板保存功能在本页整体不可达。（`src/views/publish/adSpace/adSpaceEdit.vue#L62`, `src/components/135Editor.vue#L73-L77`, `src/components/135Editor.vue#L192-L195`, `src/components/135Editor.vue#L297-L302`, `src/views/publish/adSpace/adSpaceEdit.vue#L5-L7`, `src/components/contentDetail/index.vue#L151-L157`）
- **边界/异常**：编辑器实例尚未就绪（this.ueditor 为空）时从模板库/素材库插入内容 → confirmTemp / confirmImg 首行 `if (!this.ueditor) return;` 直接返回，插入动作被静默忽略，正文保持不变。（`src/views/publish/adSpace/adSpaceEdit.vue#L162-L176`）
- **边界/异常**：保存/发布请求返回 res.errno !== 0 → 仅以 warning 提示 res.errmsg，不关闭页签也不返回（跳转被 `res.errno === 0 && this.returnBack()` 保护），用户停留在当前页可修改后重试。（`src/views/publish/adSpace/adSpaceEdit.vue#L223-L226`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：contentDetail 与 choose-pic 的内部行为未在入口切片展开：contentDetail 的「保存为模板」弹窗调用 src/api/new.js#addTemplate（提交模板名、template、type、useType=1）；choose-pic 内部还有 6 处接口（相册图片、文件列表、备注更新、分类、新增照片/相册等）并在裁剪后上传 COS，均由组件自身发起，页面不掌握其具体入参与返回处理。（`src/views/publish/adSpace/adSpaceEdit.vue#L5-L59`, `src/views/publish/adSpace/adSpaceEdit.vue#L74-L75`, `src/components/contentDetail/index.vue#L159-L173`）
- **[runtime_dependent]**（`refId=None`）：135Editor 依赖运行时注入的第三方 ueditor 脚本（135editorPlugin 下的 ueditor.config.js / ueditor.all.min.js 等）：脚本加载失败或 window.UE 不可用则 initEditor 无法完成，@ready 不触发、this.ueditor 恒为空，模板/素材插入与正文保存均退化（正文仍可作为字符串提交）。（`src/components/135Editor.vue#L135-L149`, `src/components/135Editor.vue#L360-L374`, `src/views/publish/adSpace/adSpaceEdit.vue#L190-L192`）
