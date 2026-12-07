# `/column/partyNewEdit` — 平台版块 > 党建动态编辑

- **`pageId`**：`column__partyNewEdit` · **菜单域**：`column` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/column/partyCenter/partyNewEdit.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2742-L2750`

## 一、页面概览

「党建动态编辑」页（/column/partyNewEdit，query 携带 id / categoryName / categorySn）是党建文章的新增与编辑页：左侧 contentDetail 表单填写当前栏目、发布时间、标题配图与文章标题，标题配图通过 choose-pic 素材库选择；正文区挂载 135Editor，但传了 disable-editor（ready 后 setDisabled 只读）且未绑定 v-model/value，详情 article 不会写入编辑器。id 非空时 created 立刻调用 /admin/infoApp/article/{id}/detail 回填详情；「保存」「发布」共用 save(type)，新增走 /admin/infoApp/article/add、编辑走 /admin/infoApp/article/update，成功后关闭页签返回上一页。categorySn 为 2205（党史学习）时页面进一步只读：隐藏保存/发布/选图按钮并禁用发布时间与标题输入。

## 二、四层权限与入口约束

- **访问入口**：左侧菜单是否显示本页由后端菜单数据运行时决定（见 menuVisibilityRules），源码中没有存活的站内跳转入口：唯一候选入口是党建中心里渲染 party-news 的那个 Tab（partyNews.vue 第 146-156 行 popupDialog_modify，点击行内「查看」push /column/partyNewEdit 并携带 query.id、query.categoryName、query.categorySn），但 partyCenter.vue 第 84 行只在 item.categorySn === 2205 时渲染 party-news，第 276 行又用 filter 把 categorySn === 2205 的栏目从 categoryList 去掉，两个严格相等判断互相排斥，该组件当前不会挂载、入口不可达；partyNews 只有带 row.id 的编辑入口，没有不带 id 的新增按钮。新增态（URL 不带 id）只能直接输入 URL 打开，已登录用户可直接访问。
- **URL 参数**：id=文章 ID（读取 this.$route.query.id；为空表示新增）；categoryName=当前栏目名称（读取 this.$route.query.categoryName）；categorySn=当前栏目编号（读取 this.$route.query.categorySn 并 * 1 转数字）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/column/partyNewEdit`） · 静态隐藏：`True`
- 路由在静态路由表中声明了 meta.hidden: true 且未配置 meta.adminPerm；permission.js 第 42-44 行的 getAddRoute 在拿到后端 res.path 后会用 checkPathExistence 重算并覆盖 child.meta.hidden——后端下发 /column/partyNewEdit 时该标记被置为 false（菜单显示），未下发时由重算结果置为隐藏。
- 父级「平台版块」分组的 meta.hidden 由其子路由汇总（任一子路由可见则父级不隐藏），因此本页对左侧导航的影响完全由后端菜单数据运行时决定，并不等于 URL 不可访问。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 whiteList（/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）内，进入前须通过登录态校验：缺少 shId / adminId / Authorization 时被重定向至 /login。
- 登录后 loadChamberRoutes 通过 router.addRoutes 全量注册动态路由；beforeEach 仅按登录态与 to.matched[].meta.adminPerm 拦截，本路由没有 adminPerm，因此后端菜单路径只影响左侧菜单显隐，不会阻断本页的 URL 直达访问。

### 2.3 页内控件门控（`uiElementGuards`）
- 「当前栏目:」是带 disabled 的 el-select，@change="handleChange"，两个 el-option 的 :value 固定为 2202 与 2205，label 均取页面 data categoryName（created 时从 $route.query.categoryName 读入）。
- 栏目为 2205 时进入只读态：发布时间 el-date-picker 与文章标题 el-input 均为 :disabled="categorySn*1 === 2205"，「选择图片」按钮 v-if="categorySn*1 !== 2205" 不渲染。
- 底部按钮区整体被 template v-if="categorySn*1 !== 2205" 包裹；其中「保存」再受 v-if="publishStatus !== 1" 控制（详情 publishStatus 为 1 时只剩「发布」），「返 回」不受栏目限制。
- 文章标题 el-input 带 :autosize="{ minRows: 2, maxRows: 4}"、maxlength="255"、minlength="2"；标题配图区域仅在 query.thumbImg 非空时显示 v-if 缩略图（cosW(100) 取图）。
- 正文区 Editor 以 disable-editor 挂载（ready 后执行 setDisabled 变为只读），且未绑定 v-model/value（详情返回的 article 不会写入编辑器）。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 3 条 xhy-info-service 后端接口契约（详情 /admin/infoApp/article/{id}/detail、新增 /admin/infoApp/article/add、更新 /admin/infoApp/article/update），均受 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 的 Bearer Token 身份校验保护；全局 Axios 封装会自动注入 shId / branchId，并附加 MD5 签名与 X-CONSOLE-VERSION 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 调用 setUeditorConfig() 计算 initialFrameHeight = window.innerHeight - 172，供 contentDetail 的 :h 与 135Editor 的 :config-height（- 82）使用。；结果：表单区与正文编辑器区按窗口高度铺满首屏。 （证据：`src/views/column/partyCenter/partyNewEdit.vue#L151-L152`, `src/views/column/partyCenter/partyNewEdit.vue#L167-L169`）
2. **[created]** 条件：仅在 this.id（即 $route.query.id）为真时发起详情请求 → `this.id = this.$route.query.id; this.id && this.requestDetail(this.id)`：requestDetail(id) 先 `if (!id) return;`，再调用 getNewDetail({shId: this.$store.state.shId}, id)，实际请求 GET /admin/infoApp/article/<id>/detail。（覆盖 `callId`: column__partyNewEdit__c001__getNewDetail）；结果：请求在 created 内同步发起、不 await 阻塞后续代码；返回后 errno !== 0 只 warning(res.errmsg)，成功则整体替换 query（categorySn、thumbImg、title、publishTime、article = await fullTask.getHtmlStr(contentUrl || article)、draft、branchId），并回填 roleCode（roleCode === 4 || roleCode === 5 时归为 6）、strictLimit、obj、newCategory、publishStatus。 （证据：`src/views/column/partyCenter/partyNewEdit.vue#L154-L155`, `src/views/column/partyCenter/partyNewEdit.vue#L177-L205`）
3. **[created]** 条件：无条件 → 读取栏目参数：`this.categoryName = this.$route.query.categoryName || ''`、`this.categorySn = this.$route.query.categorySn * 1 || ''`、并把 this.categorySn 写入 this.query.categorySn；随后 `if (!this.id)` 成立时（新增态）把 query.publishTime 设为 formatDateTime(new Date())。；结果：「当前栏目」下拉与 2205 只读判定拿到栏目编号；新增态默认发布时间为进入页面的当前时刻，编辑态则由详情接口返回的 publishTime 覆盖。 （证据：`src/views/column/partyCenter/partyNewEdit.vue#L157-L163`）

## 四、用户核心交互流

### 从素材库选择标题配图（`flow_choose_thumb`）
- **触发入口**：`选择图片` / `@click="_choosePic"（按钮 v-if="categorySn*1 !== 2205"）`（`src/views/column/partyCenter/partyNewEdit.vue#L38-L40`）
- **前置条件**：categorySn * 1 !== 2205（2205 栏目下该按钮不渲染）
  1. 条件：无条件 → _choosePic() 先把 chooseObj.list 清空；若 this.query.article 非空，则用 getImgSrc(this.query.article) 从正文 HTML 中提取已有图片作为候选；最后置 chooseObj.vis = true 打开 choose-pic 素材库。 → 结果：素材库弹窗打开，可选内容包含正文中已引用的图片。 （`src/views/column/partyCenter/partyNewEdit.vue#L283-L291`, `src/views/column/partyCenter/partyNewEdit.vue#L75-L76`）
  2. 条件：仅在素材库中确认选择后 → choose-pic 抛出 chooseSuccess 事件，chooseSuccess(res) 把 this.query.thumbImg 置为 res。 → 结果：「标题配图:」区域按 v-if="query.thumbImg" 显示缩略图，保存/发布时作为 thumbImg 提交。 （`src/views/column/partyCenter/partyNewEdit.vue#L279-L281`, `src/views/column/partyCenter/partyNewEdit.vue#L25-L42`）

### 把编辑器内容交给 contentDetail 保存为模板或样式（`flow_insert_temp`）
- **触发入口**：`135Editor 工具栏「保存模板」按钮事件` / `@addTemp-editor="saveTemp"`（`src/views/column/partyCenter/partyNewEdit.vue#L57`）
- **前置条件**：135Editor 的 saveTemp() 只在工具栏 savetemp 按钮点击时经 $bus 的 savetemp-<id> 事件触发；该按钮仅在 show-save-temp 为 true 时保留在工具栏，本页未传该 prop（默认 false），因此 addTemp-editor 实际不会抛出；contentDetail 常驻挂载，addTemp 会打开其内置的「请选择保存类型」弹窗
  1. 条件：仅在事件可达时（需 show-save-temp 为 true） → saveTemp(cont) 先令 type = 0，若 this.newCategory === 1302 则 type = 1；随后调用 this.$refs.edit.addTemp(cont, type)：contentDetail.addTemp 把 cont 暂存进 addQuery.template、addQuery.type 并置 addType = true，弹出「请选择保存类型」弹窗，用户可再选「保存为模板」（填写模板名后调用 addTemplate 保存）或「保存为样式」（_addStyle），正文本身不会被插入或替换。 → 结果：模板内容不会进入正文；当前工具栏配置下该流程不可达（saveTemp 无触发入口）。 （`src/views/column/partyCenter/partyNewEdit.vue#L171-L175`, `src/components/135Editor.vue#L73-L77`, `src/components/135Editor.vue#L192-L195`, `src/components/135Editor.vue#L224-L227`, `src/components/135Editor.vue#L297-L302`, `src/components/contentDetail/index.vue#L151-L157`）

### 保存或发布党建动态（`flow_save_publish`）
- **触发入口**：`保存 / 发布` / `@click="save(0)" / @click="save(1)"`（`src/views/column/partyCenter/partyNewEdit.vue#L63-L66`）
- **前置条件**：按钮区整体被 template v-if="categorySn*1 !== 2205" 包裹：2205 栏目下不渲染保存与发布；「保存」额外受 v-if="publishStatus !== 1" 控制：详情返回 publishStatus === 1 时只剩「发布」；两个按钮均 :loading="isLoading"
  1. 条件：仅在 categorySn / thumbImg / title 任一为空时拦截 → save(type) 先执行 verification()：`if (!this.query.categorySn) throw ("请选择新闻栏目")`、`if (!this.query.thumbImg) throw ("请上传标题配图")`、`if (!this.query.title) throw ("请输入文章标题")`，任一命中即被 catch 后 $message.warning(err) 并返回 true，save() 随即 return。 → 结果：缺项时只弹 warning，不发起任何写请求，isLoading 也不会被置位。 （`src/views/column/partyCenter/partyNewEdit.vue#L232-L248`）
  2. 条件：仅在 !this.id 成立（新增态），校验通过后 → save(type) 调用 requestAdd(type)：params = Object.assign({}, this.query, {shId: this.$store.state.shId, foreword: 正文去标签并截取前 50 字, publishStatus: type, roleCode, strictLimit})；`if (this.branchIdMixin) params.branchId = this.branchIdMixin`；弹出 $confirm(`您确定要${type ? '发布' : '保存'}吗？`) 并在确认后置 isLoading = true，调用 newAdd(params)。（`callId`: column__partyNewEdit__c002__newAdd） → 结果：按 res.errno 用 success / warning 提示 res.errmsg；errno === 0 时调用 returnBack() 返回上一页，finally 中复位 isLoading。 （`src/views/column/partyCenter/partyNewEdit.vue#L207-L230`, `src/views/column/partyCenter/partyNewEdit.vue#L250-L253`）
  3. 条件：仅在 this.id 为真（编辑态），校验通过后 → params = Object.assign(this.obj, this.query, {publishStatus: type, roleCode: this.roleCode, strictLimit: this.strictLimit})；$confirm 确认后置 isLoading = true，先 `delete params.processUserBo`，再 `params.contentUrl = await fullTask.setCosUrl(params.article || params.contentUrl)` 串行把正文图片转存为正式 COS 地址，最后调用 expendArticleUpdate(params)。（`callId`: column__partyNewEdit__c003__expendArticleUpdate） → 结果：按 res.errno 提示 res.errmsg；errno === 0 时调用 returnBack() 返回上一页，finally 中复位 isLoading；取消确认则不发包。 （`src/views/column/partyCenter/partyNewEdit.vue#L254-L272`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返 回` / `@click="returnBack()"`（`src/views/column/partyCenter/partyNewEdit.vue#L68`）
- **前置条件**：按钮常驻可见（不在 2205 的只读隐藏范围内）
  1. 条件：无条件 → returnBack() 先调用全局注入的 this.$closeTagView() 关闭当前页签，再执行 this.$router.go(-1) 返回上一页。 → 结果：关闭本编辑页签并回退到党建动态列表，未保存内容不保留。 （`src/views/column/partyCenter/partyNewEdit.vue#L293-L296`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `column__partyNewEdit__c001__getNewDetail` | requestDetail | `GET /admin/infoApp/article/{*}/detail` | `9c3393b11c449d415eecf5403c88a90775444103f0492680fc99141dc23d96c1` | if (!id) return; | `src/views/column/partyCenter/partyNewEdit.vue#L180-L182` |
| `column__partyNewEdit__c002__newAdd` | requestAdd | `POST /admin/infoApp/article/add` | `55d6e08dd6c2701df140d79fb63d42a567fe5132eebd6d57b6aa7ad26a5e31cc` | - | `src/views/column/partyCenter/partyNewEdit.vue#L223` |
| `column__partyNewEdit__c003__expendArticleUpdate` | 保存 | `POST /admin/infoApp/article/update` | `26f849467112def151c12d3f3f46961d39c661e1ae27233ec206877a98b041be` | if (this.verification()) return ; if (!this.id) { this.requestAdd(type) return } | `src/views/column/partyCenter/partyNewEdit.vue#L266` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `column__partyNewEdit__c001__getNewDetail` | `data.categorySn` | `categorySn` | 是 | - | `src/views/column/partyCenter/partyNewEdit.vue#L186` |
| `column__partyNewEdit__c001__getNewDetail` | `data.thumbImg` | `thumbImg` | 是 | - | `src/views/column/partyCenter/partyNewEdit.vue#L187` |
| `column__partyNewEdit__c001__getNewDetail` | `data.title` | `title` | 是 | - | `src/views/column/partyCenter/partyNewEdit.vue#L188` |
| `column__partyNewEdit__c001__getNewDetail` | `data.publishTime` | `publishTime` | 是 | - | `src/views/column/partyCenter/partyNewEdit.vue#L189` |
| `column__partyNewEdit__c001__getNewDetail` | `data.contentUrl` | `contentUrl` | 是 | - | `src/views/column/partyCenter/partyNewEdit.vue#L190` |
| `column__partyNewEdit__c001__getNewDetail` | `data.article` | `article` | 是 | - | `src/views/column/partyCenter/partyNewEdit.vue#L190` |
| `column__partyNewEdit__c001__getNewDetail` | `data.draft` | `draft` | 是 | - | `src/views/column/partyCenter/partyNewEdit.vue#L191` |
| `column__partyNewEdit__c001__getNewDetail` | `data.branchId` | `branchId` | 是 | - | `src/views/column/partyCenter/partyNewEdit.vue#L192` |
| `column__partyNewEdit__c001__getNewDetail` | `data.roleCode` | `roleCode` | 是 | - | `src/views/column/partyCenter/partyNewEdit.vue#L195` |
| `column__partyNewEdit__c001__getNewDetail` | `data.strictLimit` | `strictLimit` | 是 | - | `src/views/column/partyCenter/partyNewEdit.vue#L197` |
| `column__partyNewEdit__c001__getNewDetail` | `data.categorySn` | `categorySn` | 是 | - | `src/views/column/partyCenter/partyNewEdit.vue#L201` |
| `column__partyNewEdit__c001__getNewDetail` | `data.publishStatus` | `publishStatus` | 是 | - | `src/views/column/partyCenter/partyNewEdit.vue#L203` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__contentDetail__index`（`src/components/contentDetail/index.vue`，确定性：`conditional`）
  - `comp__components__135Editor`（`src/components/135Editor.vue`，确定性：`confirmed`）
  - `comp__components__readList__index`（`src/components/readList/index.vue`，确定性：`confirmed`）
  - `comp__components__choosePic__index`（`src/components/choosePic/index.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/column/partyCenter/partyNewEdit.vue#L295`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__contentDetail__index`：contentDetail 作为左侧表单容器（:h=initialFrameHeight）承载栏目、发布时间、标题配图与文章标题；saveTemp 经 ref 方法 addTemp(cont, type) 交给它后只会弹出「请选择保存类型」弹窗（保存为模板/样式），不会插入正文。（`src/views/column/partyCenter/partyNewEdit.vue#L5-L6`, `src/views/column/partyCenter/partyNewEdit.vue#L54`）
- **[shared_component_open]** `comp__components__135Editor`：135Editor（:config-height="initialFrameHeight - 82"、disable-editor）ready 后 setDisabled 变为只读且未绑定 v-model/value，正文区实际是空白只读区；其 @addTemp-editor 事件源（savetemp 工具栏按钮）因未传 show-save-temp 而被移除，事件不会触发。（`src/views/column/partyCenter/partyNewEdit.vue#L56-L58`）
- **[shared_component_open]** `comp__components__choosePic__index`：choose-pic（:needCropper="true"、:type="{ large: 'new', small: 'list' }"、透传 :query）在点击「选择图片」后打开素材库，选中后 @chooseSuccess 回写 query.thumbImg。（`src/views/column/partyCenter/partyNewEdit.vue#L75-L76`）
- **[shared_component_open]** `comp__components__readList__index`：readList 以 :readObj="readObj" 常驻挂载在页面底部，但 readObj.vis 初始为 false 且全页没有任何赋值或打开方法，阅读列表面板实际无入口。（`src/views/column/partyCenter/partyNewEdit.vue#L74`, `src/views/column/partyCenter/partyNewEdit.vue#L135-L139`）
- **[route_navigation]** `返回上一页（this.$router.go(-1)）`：returnBack() 先 $closeTagView() 关闭页签再 $router.go(-1) 回退；「返 回」按钮与保存/发布成功（res.errno === 0）都走此路径。（`src/views/column/partyCenter/partyNewEdit.vue#L293-L296`, `src/views/column/partyCenter/partyNewEdit.vue#L225`, `src/views/column/partyCenter/partyNewEdit.vue#L268`）

- **边界/异常**：verification() 校验不通过（缺栏目 / 缺标题配图 / 缺文章标题） → catch 分支 $message.warning 对应文案（「请选择新闻栏目」/「请上传标题配图」/「请输入文章标题」）并返回 true，save() 直接 return，不发包。（`src/views/column/partyCenter/partyNewEdit.vue#L232-L248`）
- **边界/异常**：categorySn * 1 === 2205（党史学习栏目） → 隐藏「保存」「发布」与「选择图片」，并禁用发布时间选择器与文章标题输入，页面退化为只读详情；底部仅剩「返 回」。（`src/views/column/partyCenter/partyNewEdit.vue#L17`, `src/views/column/partyCenter/partyNewEdit.vue#L38-L40`, `src/views/column/partyCenter/partyNewEdit.vue#L47`, `src/views/column/partyCenter/partyNewEdit.vue#L62-L67`）
- **边界/异常**：详情返回 publishStatus === 1 → 「保存」按钮的 v-if="publishStatus !== 1" 不成立而不再渲染，用户只能继续「发布」。（`src/views/column/partyCenter/partyNewEdit.vue#L63-L66`, `src/views/column/partyCenter/partyNewEdit.vue#L203`）
- **边界/异常**：「当前栏目」下拉带 disabled 且选项 value 固定为 2202 / 2205 → @change="handleChange" 因控件被禁用而不可触发，handleChange 实际无入口（不可达），栏目编号只能来自 query.categorySn。（`src/views/column/partyCenter/partyNewEdit.vue#L8-L14`, `src/views/column/partyCenter/partyNewEdit.vue#L275-L277`）
- **边界/异常**：Editor 上绑定了 @ready="editorReady" → methods 中并未定义 editorReady，该事件处理函数未绑定/无效（Vue 运行时仅告警，不影响渲染）。（`src/views/column/partyCenter/partyNewEdit.vue#L57`, `src/views/column/partyCenter/partyNewEdit.vue#L166-L297`）
- **边界/异常**：contentDetail 在本页只作为表单容器使用 → 与党组成员页不同，本页没有监听 contentDetail 的 @confirmImg / @confirmTemp；编辑器内容只能经 saveTemp → this.$refs.edit.addTemp(cont, type) 走 ref 方法交给 contentDetail，而它只会弹出「请选择保存类型」弹窗（保存模板/样式），不会插入正文。（`src/views/column/partyCenter/partyNewEdit.vue#L5-L6`, `src/views/column/partyCenter/partyNewEdit.vue#L171-L175`）
- **边界/异常**：requestAdd 中 this.branchIdMixin 为假值（本地 localStorage.branchId * 1 为 0） → 不向 params 注入 branchId；仅当 branchIdMixin 为真时才携带分支 ID 提交。（`src/views/column/partyCenter/partyNewEdit.vue#L216`, `src/common/mixin.js#L25-L26`）
- **边界/异常**：readList 阅读列表面板 → 模板始终挂载 :readObj="readObj"，但 readObj 只有初始值 {list: [], vis: false, readCount: null}、全页无任何赋值或打开方法，属无入口的不可达面板。（`src/views/column/partyCenter/partyNewEdit.vue#L135-L139`, `src/views/column/partyCenter/partyNewEdit.vue#L74`）
- **边界/异常**：getNewDetail 返回 errno !== 0 → 只 warning(res.errmsg) 并 return，query / publishStatus 保持新增态初值（编辑态不会回填 detail 的发布时间）；2205 只读判定只看 $route.query.categorySn（created 中已独立赋值），不受详情成败影响。（`src/views/column/partyCenter/partyNewEdit.vue#L180-L184`）
- **边界/异常**：编辑态提交时 obj 中带有流程审批对象 → 发包前执行 delete params.processUserBo，避免把详情返回的流程审批数据回传给更新接口。（`src/views/column/partyCenter/partyNewEdit.vue#L254-L265`）
- **边界/异常**：从党建中心「党建动态」Tab（party-news 列表）点击「查看」进入 → party-news 只在 item.categorySn === 2205 时渲染，而 partyCenter.vue 已把 categorySn === 2205 的栏目从 categoryList 过滤掉，该组件当前不可挂载、「查看」入口不可达；即使可达，传入的 categorySn 恒为 2205，进入后即为只读态。（`src/views/column/partyCenter/partyCenter.vue#L84`, `src/views/column/partyCenter/partyCenter.vue#L276`, `src/components/column/partyCenter/partyNews.vue#L146-L156`）
- **边界/异常**：点击 $confirm 的「取消」或关闭确认框 → $confirm 以 'cancel' reject，requestAdd 与 save 中的 .then 均无 .catch，产生未捕获 rejection（控制台告警）；isLoading 未置位、不发包。（`src/views/column/partyCenter/partyNewEdit.vue#L218-L220`, `src/views/column/partyCenter/partyNewEdit.vue#L260-L262`）
- **边界/异常**：编辑态提交时 await fullTask.setCosUrl 转换失败（COS 上传失败） → await 抛错后 expendArticleUpdate 不会发出，.finally 不执行、isLoading 停留在 true，且该 rejection 未被捕获；正文不会以原始 HTML 提交。（`src/views/column/partyCenter/partyNewEdit.vue#L262-L271`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：choose-pic（6 个内部接口）、contentDetail（含 addTemp 与 2 个接口）、readList、135Editor 的内部交互未在本页切片中展开，素材库检索、模板拉取与阅读数据的请求细节需看组件自身调用链。（`src/views/column/partyCenter/partyNewEdit.vue#L74-L76`, `src/views/column/partyCenter/partyNewEdit.vue#L56-L58`）
- **[other]**（`refId=None`）：getNewDetail 的接口路径在契约中判定为模板匹配 /admin/infoApp/article/{*}/detail（MATCHED_TEMPLATE），实际 URL 由 api 层第二实参拼成 /admin/infoApp/article/<id>/detail，运行时以真实 id 替换占位符。（`src/views/column/partyCenter/partyNewEdit.vue#L180-L182`, `src/api/new.js#L14-L16`）
- **[runtime_dependent]**（`refId=None`）：正文 article 与 contentUrl 的互转依赖 @/utils/fullInput 的 fullTask.getHtmlStr / fullTask.setCosUrl；页面无 try/catch 兜底：getHtmlStr 内部下载失败会 catch 后返回空串（正文回填为空），setCosUrl 上传失败则 reject、update 请求不发出并留下未捕获 rejection；两种失败都不会提交原始 HTML。（`src/views/column/partyCenter/partyNewEdit.vue#L190`, `src/views/column/partyCenter/partyNewEdit.vue#L265`）
