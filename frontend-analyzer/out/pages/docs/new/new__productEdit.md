# `/new/productEdit` — 信息发布 > 编辑产品展示

- **`pageId`**：`new__productEdit` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/publish/product/productEdit.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L616-L624`

## 一、页面概览

「编辑产品展示」页（/new/productEdit）位于「信息发布 -> 编辑产品展示」，是产品新建与编辑共用的表单页。created 中先读取 $route.query.id 赋给 productId，再按源码顺序连续发起两个请求（均无 await 阻塞）：GET /admin/supplyTag/tagTree 拉取 type=3 项目分类树、GET /admin/product/detail 回填产品详情（无 id 时不请求）。表单由 contentDetail 外框、search-company 发布单位选择与 135Editor 富文本（v-model productDesc）构成，右侧按钮按 audit 分支渲染「通过/拒绝」或「保存/发布」；提交时先做三项必填校验与 $confirm 二次确认，再由 fullTask.setCosUrl 把富文本上传 COS，最后按是否有 id 调用 /admin/product/update 或 /admin/product/create，errno === 0 时自动 returnBack 关闭页签并由 $router.go(-1) 回退上一页（通常为「产品展示」列表）。「项目分类」提示中的「点击此处」跳转 new__productTags 分类维护页。

## 二、四层权限与入口约束

- **访问入口**：由「信息发布 -> 产品展示」列表页 productList.vue 的 goUpdate(row) 执行 this.$router.push({ path: '/new/productEdit', query: row?.id ? { id: row.id } : {} }) 进入（带 id 为编辑、不带为新建）；会展产品页 exhibitionProduct.vue 与搜索弹窗 SearchPopup.vue 也会以 /new/productEdit?id=xx 跳入。也可由已登录管理员通过 URL 直达。左侧菜单归属「信息发布 -> 编辑产品展示」。
- **URL 参数**：id=产品 ID（created 中 const { id } = this.$route.query 后赋给 this.productId）；id 有值：调用 /admin/product/detail 回填表单，提交时走 productUpdateHttp（POST /admin/product/update）；id 为空：getDetail 首行 return 不发详情请求，publishTime 默认当前时间，提交时走 productCreateHttp（POST /admin/product/create）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/productEdit`） · 静态隐藏：`True`
- 静态路由元信息声明 hidden: true（staticHidden），但未配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内，因此该静态 hidden 不是最终结论。
- 运行时由 permission.js 第 42–44 行重算 child.meta.hidden：未设置 adminPerm 的菜单按后端返回的 res.path 是否包含 /new/productEdit 决定——后端菜单返回该路径时左侧显示「信息发布 -> 编辑产品展示」，未返回时隐藏；该计算只影响左侧导航显隐。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不属于免登录白名单（whiteList 不含本路径）且 requiresLogin 为真：getShId() / getAdminId() / getAuthorization() 任一为空即 next({ path: '/login' })，未登录无法进入。
- 登录后 router.addRoutes 全量注册 asyncRouterMap 动态路由，beforeEach 只按登录态与 to.matched 上的 meta.adminPerm 拦截；本路由无 adminPerm，也无 proRouter 物理裁剪，已登录管理员可直接通过 URL 打开。

### 2.3 页内控件门控（`uiElementGuards`）
- 「项目分类」级联选择器（el-cascader，multiple / checkStrictly / emitPath: false）与「可多选；有二级时请选叶子分类。 点击此处 维护分类」提示整块受 v-if="supplyTagList.length" 控制，分类树为空时整区不渲染。
- 右侧按钮区按审核态分支：v-if="audit === 0 || audit === -1" 时渲染「通过」(submitPublish(1)) 与「拒绝」(submitPublish(-1))；v-else 分支渲染「保存」(v-if="!online"，submitPublish(0)) 与「发布」(submitPublish(1))。
- 「保存」按钮额外受 v-if="!online" 限制：已上线产品只能「发布」不能「保存」；四个按钮均绑定 :loading="isLoading" 防重复提交。
- 产品配图预览 el-image 与右上角删除图标均受 v-if="productImage" 控制，未选图时只显示「选择图片」按钮。
- 产品名称输入框 maxlength=64；发布时间选择器 :editable="false"、type="datetime"、value-format="yyyy-MM-dd HH:mm:ss"（default-time 12:00:00）。
- 「返 回」按钮无条件渲染；「产品详情」区域仅有一行提示「请在右侧编辑」，实际编辑区为右侧 Editor。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 4 处前端调用点全部命中后端契约（共 4 条路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 钩子执行 const { id } = this.$route.query; this.productId = id，先把路由 query 中的产品 ID 固化为 productId，作为后续详情请求与提交接口的分支依据。；结果：productId 有值进入编辑态，为空进入新建态（后续决定不请求详情、提交走新建接口）。 （证据：`src/views/publish/product/productEdit.vue#L162-L164`）
2. **[created]** 条件：无条件（与第 3 步按源码顺序同步发起、无 await 阻塞、异步并发完成） → 调用 this.getSupplyTagList()，即以 getSupplyTagTree({ shId: getShId(), type: 3 }) 请求 type=3 的项目分类树。（覆盖 `callId`: new__productEdit__c001__getSupplyTagTree）；结果：errno !== 0 时 $message.warning(res.errmsg || '加载分类失败') 并 return；成功时先经 deepDeleteEmptyChildTags 递归剔除空 childTags，再赋给 this.supplyTagList，驱动级联选择器渲染。 （证据：`src/views/publish/product/productEdit.vue#L165`, `src/views/publish/product/productEdit.vue#L174-L196`）
3. **[created]** 条件：仅在 this.productId 非空时（getDetail 首行为 if (!this.productId) return） → 调用 this.getDetail()，即 productDetailHttp({ id: this.productId })，与上一步同步发起、无 await 阻塞。（覆盖 `callId`: new__productEdit__c002__productDetailHttp）；结果：errno !== 0 时 $message.warning(res.errmsg) 且不回填；成功时回填 productName、publishTime、companyId、companyIdVal(companyName)、productImage、online、audit（Number(res?.audit || '')）、supplyTagIds（字符串先 JSON.parse 再转 Number 数组），productDesc 经 await fullTask.getHtmlStr 转换后回填编辑器。 （证据：`src/views/publish/product/productEdit.vue#L167`, `src/views/publish/product/productEdit.vue#L205-L230`）
4. **[created]** 条件：仅在 !this.productId（新建）时 → this.publishTime = formatDateTime(new Date())，把发布时间默认成当前时刻。；结果：新建产品的「发布时间」预填为当前时间（格式 yyyy-MM-dd HH:mm:ss）；编辑态保留后端回填值。 （证据：`src/views/publish/product/productEdit.vue#L168-L170`）

## 四、用户核心交互流

### 打开图库选择产品配图（`flow_choose_product_image`）
- **触发入口**：`选择图片` / `@click="_choosePic"`（`src/views/publish/product/productEdit.vue#L56`）
- **前置条件**：页面已渲染，「产品配图」区域的「选择图片」按钮恒定展示
  1. 条件：无条件 → _choosePic() 先清空 chooseObj.list，再用 getImgSrc(this.productDesc) 提取富文本中已引用图片填充 chooseObj.list，最后置 chooseObj.vis = true 打开图库选择弹窗。 → 结果：打开 choose-pic 选图弹窗（:needCropper="true"、:type="{ large: 'product', small: 'thumbImg' }"、chooseType="product"）。 （`src/views/publish/product/productEdit.vue#L87`, `src/views/publish/product/productEdit.vue#L232-L238`）
  2. 条件：仅在 choose-pic 选中图片并抛出 chooseSuccess 事件后 → chooseSuccess(item) 把选中图片地址写入 this.productImage。 → 结果：「产品配图」区域显示缩略图（el-image 预览 src 经 cosW(650)，fit="contain"），删除图标随之出现。 （`src/views/publish/product/productEdit.vue#L240-L242`, `src/views/publish/product/productEdit.vue#L50-L55`）

### 清除已选产品配图（`flow_clear_product_image`）
- **触发入口**：`配图右上角圆叉删除图标（el-icon-circle-close）` / `@click="productImage = ''"（渲染条件 v-if="productImage"）`（`src/views/publish/product/productEdit.vue#L54-L55`）
- **前置条件**：this.productImage 非空（已选择或由详情回填）
  1. 条件：无条件 → 点击删除图标直接把 this.productImage 置为空字符串，不弹确认框、不调用接口。 → 结果：配图预览与删除图标同时消失；此后点「保存/发布/通过/拒绝」会被「请上传产品配图！」拦截。 （`src/views/publish/product/productEdit.vue#L54-L55`, `src/views/publish/product/productEdit.vue#L260`）

### 跳转产品展示分类维护页（`flow_maintain_supply_tags`）
- **触发入口**：`提示文案「可多选；有二级时请选叶子分类。 点击此处 维护分类」中的「点击此处」链接` / `@click="goSupplyTagList"`（`src/views/publish/product/productEdit.vue#L31-L34`）
- **前置条件**：supplyTagList.length 非空（项目分类树加载成功后才渲染该提示区，v-if="supplyTagList.length"）
  1. 条件：无条件 → goSupplyTagList() 执行 this.$router.push({ path: '/new/productTags' })，跳转「产品展示分类」页 new__productTags。 → 结果：离开当前编辑页进入分类维护页；本页未启用 keep-alive（Home.vue 中 keep-alive 已注释），返回时组件重新创建、created 再次调用 getSupplyTagList，可直接看到新分类。 （`src/views/publish/product/productEdit.vue#L199-L203`, `src/views/publish/product/productEdit.vue#L21`, `src/views/Home.vue#L183-L186`）

### 保存 / 发布 / 审核通过或拒绝产品（`flow_submit_product`）
- **触发入口**：`通过、拒绝、保存、发布` / `@click="submitPublish(1)" / "submitPublish(-1)" / "submitPublish(0)"（保存）/ "submitPublish(1)"（发布），handler 均为 submitPublish(val)`（`src/views/publish/product/productEdit.vue#L72-L80`）
- **前置条件**：审核分支（audit === 0 || audit === -1）才能看到「通过」「拒绝」；否则显示「保存」（v-if="!online"）与「发布」；发布单位、产品名称、产品配图三项必填；按钮绑定 :loading="isLoading"，提交过程中不可重复点击
  1. 条件：无条件 → submitPublish(val) 组装 params：shId=$getShId()、companyId（$positiveInteger(companyIdVal) 为真时取 companyIdVal，否则回落 this.companyId）、productName、publishTime、productImage、productDesc、audit（val === -1 ? -1 : 1）、online（val === -1 ? 0 : val）、supplyTagIds（数组 join(',')，为空则空串）；有 productId 时补 params.id。 → 结果：按按钮语义组装：拒绝→audit=-1/online=0，保存→audit=1/online=0（保存也会把 audit 置 1），发布/通过→audit=1/online=val。 （`src/views/publish/product/productEdit.vue#L244-L256`）
  2. 条件：仅在 companyId、productName、productImage 均非空时继续 → 必填校验：companyId 为空 → $message.warning('请选择发布单位！')；productName 为空 → '请输入产品名称！'；productImage 为空 → '请上传产品配图！'，命中任一直接 return。 → 结果：校验不通过时终止提交，不弹确认框、不上传 COS、不发保存请求。 （`src/views/publish/product/productEdit.vue#L258-L260`）
  3. 条件：无条件 → 构造确认文案并 await this.$confirm(msg, '提示', { type: 'warning' })：audit === -1 || audit === 0 时 msg 为「您确定要审核通过吗？」/「您确定要审核拒绝吗？」，否则为「您确定要发布吗？」/「您确定要保存吗？」。 → 结果：点击「取消」时 $confirm reject，后续 COS 上传与保存/更新接口都不执行。 （`src/views/publish/product/productEdit.vue#L262-L271`）
  4. 条件：无条件 → await fullTask.setCosUrl(params.productDesc)：若内容已是 COS 富文本地址（isFullInputTxtFile 为真）或与旧值一致则复用旧地址，否则调用 uploadRichTextContent 把富文本上传 COS 并用返回地址替换 params.productDesc；同时 this.isLoading = true 让按钮进入 loading。 → 结果：产品详情富文本以 COS 地址形式提交，避免把整段 HTML 放进请求体。 （`src/views/publish/product/productEdit.vue#L273-L278`, `src/utils/fullInput.js#L88-L104`）
  5. 条件：无条件 → 按 params.id 选择接口：有 id 调 productUpdateHttp（POST /admin/product/update），无 id 调 productCreateHttp（POST /admin/product/create），await 返回后 this.isLoading = false。（`callId`: new__productEdit__c003__productCreateHttp, new__productEdit__c004__productUpdateHttp） → 结果：$message[res.errno === 0 ? 'success' : 'warning'](res.errmsg) 提示保存结果，按钮退出 loading。 （`src/views/publish/product/productEdit.vue#L273-L279`, `src/api/product.js#L13-L21`）
  6. 条件：仅在 res.errno === 0 时 → 执行 res.errno === 0 && this.returnBack()，returnBack 来自 src/common/mixin.js：先 $closeTagView() 关闭当前页签，再 $router.go(-1) 回退上一页。 → 结果：保存/发布/审核成功后自动关闭编辑页并由 $router.go(-1) 回退浏览器历史上一页（通常为「产品展示」列表；从展会产品页或全局搜索弹窗进入时回到对应来源页）；失败则停留本页等待修改。 （`src/views/publish/product/productEdit.vue#L280`, `src/common/mixin.js#L422-L426`, `src/common/index.js#L250-L260`）

### 放弃编辑返回列表（`flow_return_back`）
- **触发入口**：`返 回` / `@click="returnBack()"`（`src/views/publish/product/productEdit.vue#L82`）
  1. 条件：无条件 → returnBack()（src/common/mixin.js 提供）先执行 this.$closeTagView() 关闭页签，再 this.$router.go(-1) 回退上一页。 → 结果：未保存的编辑内容被直接丢弃（无二次确认），$router.go(-1) 回退到浏览器历史上一页（通常为「产品展示」列表；从展会产品页或全局搜索弹窗进入时回到对应来源页）。 （`src/views/publish/product/productEdit.vue#L82`, `src/common/mixin.js#L422-L426`, `src/common/index.js#L250-L260`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `new__productEdit__c001__getSupplyTagTree` | getSupplyTagList | `GET /admin/supplyTag/tagTree` | `6b6451ebbe5a581b2020c91c3a54081466def2fffb2600e842ed24c61dd1adfa` | - | `src/views/publish/product/productEdit.vue#L175` |
| `new__productEdit__c002__productDetailHttp` | 初始化/加载 | `GET /admin/product/detail` | `eb8d350846eab498edd6d73519288bfaba5e4cd1a4b7ec3caed0cfa9d92a2b25` | if (!this.productId) return; | `src/views/publish/product/productEdit.vue#L207-L209` |
| `new__productEdit__c003__productCreateHttp` | 保存 | `POST /admin/product/create` | `6934888d367182ab98678d3736b0214f143c043032410f3393973679a3dc17aa` | else of if (params.id) | `src/views/publish/product/productEdit.vue#L277` |
| `new__productEdit__c004__productUpdateHttp` | 保存 | `POST /admin/product/update` | `e5b89b25b2599f1fd97a6161f41e7fc82650103613d4ed1df6987e550872923c` | if (params.id) | `src/views/publish/product/productEdit.vue#L277` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `new__productEdit__c002__productDetailHttp` | `data.productName` | `productName` | 是 | - | `src/views/publish/product/productEdit.vue#L213` |
| `new__productEdit__c002__productDetailHttp` | `data.publishTime` | `publishTime` | 是 | - | `src/views/publish/product/productEdit.vue#L214` |
| `new__productEdit__c002__productDetailHttp` | `data.productDesc` | `productDesc` | 是 | - | `src/views/publish/product/productEdit.vue#L215` |
| `new__productEdit__c002__productDetailHttp` | `data.companyId` | `companyId` | 是 | - | `src/views/publish/product/productEdit.vue#L216` |
| `new__productEdit__c002__productDetailHttp` | `data.companyName` | `companyName` | 是 | - | `src/views/publish/product/productEdit.vue#L217` |
| `new__productEdit__c002__productDetailHttp` | `data.productImage` | `productImage` | 是 | - | `src/views/publish/product/productEdit.vue#L218` |
| `new__productEdit__c002__productDetailHttp` | `data.online` | `online` | 是 | - | `src/views/publish/product/productEdit.vue#L219` |
| `new__productEdit__c002__productDetailHttp` | `data.audit` | `audit` | 是 | - | `src/views/publish/product/productEdit.vue#L220` |
| `new__productEdit__c002__productDetailHttp` | `data.supplyTagIds` | `supplyTagIds` | 是 | - | `src/views/publish/product/productEdit.vue#L224` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__contentDetail__index`（`src/components/contentDetail/index.vue`，确定性：`conditional`）
  - `comp__components__util__searchCompany`（`src/components/util/searchCompany.vue`，确定性：`confirmed`）
  - `comp__components__135Editor`（`src/components/135Editor.vue`，确定性：`confirmed`）
  - `comp__components__choosePic__index`（`src/components/choosePic/index.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `new__productTags`（参数：无，`src/views/publish/product/productEdit.vue#L200-L202`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__contentDetail__index`：表单左侧外框为 contentDetail（ref="edit"、:h="initialFrameHeight"、:show-top-tab="false"）：:show-top-tab="false" 时顶部「基本配置/模板库/素材库/样式」页签整体不渲染（v-if="showTopTab"），只渲染 cardType === 'base' 的插槽表单，右侧折叠箭头（isHidden 切换）保留；模板库/素材库与 addTemplate 保存能力在本页不可达。（`src/views/publish/product/productEdit.vue#L5-L12`, `src/components/contentDetail/index.vue#L4-L21`, `src/components/contentDetail/index.vue#L74-L77`）
- **[shared_component_open]** `comp__components__util__searchCompany`：「发布单位」使用 search-company 组件并以 v-model="companyIdVal" 双向绑定：组件 model.event 为 change，用户选择公司后 companyIdVal 只接收首个参数即所选公司 ID；编辑回填时 getDetail 把 companyIdVal 写成 companyName，因此提交时用 $positiveInteger(companyIdVal) 判断——是正整数 ID 时直接作为 companyId，否则回落到详情回填的 this.companyId。（`src/views/publish/product/productEdit.vue#L8-L12`, `src/views/publish/product/productEdit.vue#L247`, `src/components/util/searchCompany.vue#L20-L22`, `src/components/util/searchCompany.vue#L61-L63`）
- **[shared_component_open]** `comp__components__135Editor`：「产品详情」实际由 135Editor（id="productEditor"、:config-height="initialFrameHeight - 80"、v-model="productDesc"）承载；组件内部自带 choose-pic（chooseType="editor"）、视频插入与跳转配置弹窗，并通过 cosUploadFileObj 上传素材。（`src/views/publish/product/productEdit.vue#L67-L69`, `src/components/135Editor.vue#L1-L13`）
- **[shared_component_open]** `comp__components__choosePic__index`：「选择图片」通过 choose-pic 图库弹窗选图（:chooseObj="chooseObj"、:needCropper="true"、chooseType="product"），选中后由 chooseSuccess 回填 productImage。（`src/views/publish/product/productEdit.vue#L87`, `src/views/publish/product/productEdit.vue#L232-L242`）
- **[file_upload_cos]** `src/api/cos.js#uploadRichTextContent（经 src/utils/fullInput.js#setCosUrl）`：提交前 await fullTask.setCosUrl(params.productDesc) 把产品详情富文本上传 COS 并替换为地址；若详情已是 COS txt 地址或内容未变则复用旧地址，不重复上传。（`src/views/publish/product/productEdit.vue#L276`, `src/utils/fullInput.js#L88-L104`）
- **[api_mutation]** `POST /admin/product/create、POST /admin/product/update`：保存/发布/审核的最终落地接口：params.id 存在时 productUpdateHttp，否则 productCreateHttp，均为 http.json 提交。（`src/views/publish/product/productEdit.vue#L273-L277`, `src/api/product.js#L13-L21`）
- **[route_navigation]** `new__productTags（/new/productTags）`：「项目分类」提示中的「点击此处」触发 goSupplyTagList()，$router.push 到产品展示分类维护页。（`src/views/publish/product/productEdit.vue#L199-L203`）
- **[route_navigation]** `this.$router.go(-1)（回退上一页）`：提交成功（errno === 0）与「返 回」按钮都调用 mixin 的 returnBack()，先 $closeTagView() 关闭页签再 $router.go(-1)。（`src/common/mixin.js#L422-L426`, `src/views/publish/product/productEdit.vue#L280`）
- **[vuex_write]** `Vuex:tagsView.visitedViews / SET_NEED_REFRESH`：returnBack() 内 $closeTagView() 执行 commit('SET_NEED_REFRESH', true) 与 dispatch('delVisitedViews', 当前路由)，关闭本页对应的多页签。（`src/common/index.js#L250-L260`）

- **边界/异常**：未传 query.id（新建产品） → getDetail 首行 if (!this.productId) return，不请求 /admin/product/detail；publishTime 被设为当前时间；提交时 params.id 不存在，走 productCreateHttp 新建。（`src/views/publish/product/productEdit.vue#L168-L170`, `src/views/publish/product/productEdit.vue#L205-L208`, `src/views/publish/product/productEdit.vue#L256`）
- **边界/异常**：GET /admin/supplyTag/tagTree 返回 errno !== 0 → $message.warning(res.errmsg || '加载分类失败') 并 return；supplyTagList 保持 []，「项目分类」级联选择器与「点击此处 维护分类」提示整块不渲染。（`src/views/publish/product/productEdit.vue#L176-L182`, `src/views/publish/product/productEdit.vue#L21`）
- **边界/异常**：GET /admin/product/detail 返回 errno !== 0 → $message.warning(res.errmsg) 直接 return，表单不回填（保持 data 中的空默认值），audit 仍为空串。（`src/views/publish/product/productEdit.vue#L210-L211`）
- **边界/异常**：后端返回的 productDesc 是 COS 富文本 txt 地址 → getDetail 用 await fullTask.getHtmlStr 下载该文件并转回富文本再回填编辑器；非地址形式则直接使用原字符串，此下载过程页面无 loading 提示。（`src/views/publish/product/productEdit.vue#L215`, `src/utils/fullInput.js#L57-L68`）
- **边界/异常**：后端返回的 supplyTagIds 为 JSON 字符串或非法内容 → 先按 typeof === 'string' 走 JSON.parse，再映射为 Number 数组；解析抛错被 try/catch 捕获后 tagIds 回落 []，级联选择器不选中任何分类。（`src/views/publish/product/productEdit.vue#L222-L228`）
- **边界/异常**：后端未返回 audit 字段（或返回空值） → this.audit = Number(res?.audit || '') 得到 0，命中 v-if="audit === 0 || audit === -1"，按钮区显示「通过」「拒绝」而非「保存」「发布」；此时 submitPublish 的确认文案也走「您确定要审核通过/拒绝吗？」分支。（`src/views/publish/product/productEdit.vue#L220`, `src/views/publish/product/productEdit.vue#L72-L75`, `src/views/publish/product/productEdit.vue#L262-L267`）
- **边界/异常**：提交时发布单位 / 产品名称 / 产品配图 为空 → 依次 $message.warning('请选择发布单位！')、'请输入产品名称！'、'请上传产品配图！' 并 return，不弹确认框、不发起 COS 上传与保存请求。（`src/views/publish/product/productEdit.vue#L258-L260`）
- **边界/异常**：在 $confirm 提示框点击「取消」 → await this.$confirm 抛出的 reject 使 submitPublish 中断，COS 上传与 productCreateHttp/productUpdateHttp 均不执行，isLoading 也未被置 true，按钮保持可用。（`src/views/publish/product/productEdit.vue#L269-L278`）
- **边界/异常**：接口返回 res.errno !== 0 → $message.warning(res.errmsg) 提示失败，且 res.errno === 0 条件不成立，不会执行 returnBack()，停留在编辑页保留已填内容。（`src/views/publish/product/productEdit.vue#L279-L280`）
- **边界/异常**：fullTask.setCosUrl 的 COS 上传或 /admin/product/create|update 请求抛异常（上传凭证/网络/HTTP 错误） → submitPublish 没有 try/catch，await 抛出的 rejection 直接让该方法 reject（Vue 事件绑定不接管异步 rejection），this.isLoading 停在 true、提交按钮持续 loading；L279 的 $message 与 L280 的 returnBack 均不执行，错误提示由全局 axios 响应拦截器先行弹出。（`src/views/publish/product/productEdit.vue#L275-L279`, `src/api/cos.js#L229-L241`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：contentDetail 外框在本页以 :show-top-tab="false" 关闭了「基本配置/模板库/素材库/样式」页签，其模板保存（addTemplate，契约记录的 2 次调用）与素材库能力在本页不可达；choose-pic（6 个相册/文件库接口）、search-company、135Editor 的内部展开逻辑未包含在本页入口切片内，页面仅通过 chooseSuccess / v-model 与它们交互。（`src/views/publish/product/productEdit.vue#L5-L12`, `src/views/publish/product/productEdit.vue#L87`, `src/components/contentDetail/index.vue#L4-L21`）
- **[runtime_dependent]**（`refId=None`）：产品详情富文本以 COS 地址存储时，getDetail 的 fullTask.getHtmlStr 需要额外下载该 txt 文件（downloadFileAndReadAsString）才能回填编辑器，回填时机取决于该网络请求完成时间，页面既无 loading 也无失败提示；同样地 setCosUrl 的上传耗时只体现在按钮 loading 上。（`src/views/publish/product/productEdit.vue#L215`, `src/views/publish/product/productEdit.vue#L276`, `src/utils/fullInput.js#L57-L68`）
