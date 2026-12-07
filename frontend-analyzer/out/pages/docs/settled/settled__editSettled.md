# `/settled/editSettled` — 商会入驻 > 编辑商会

- **`pageId`**：`settled__editSettled` · **菜单域**：`settled` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/settled/editSettled.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2520-L2527`

## 一、页面概览

「编辑商会」页（/settled/editSettled）位于左侧「商会入驻 -> 编辑商会」，是商会分支机构信息的新增/编辑表单页：携带 ?id= 时为编辑（回填 /admin/chamber_branch/detail），无 id 时为新增。左侧菜单显隐由后端返回的 res.path 重算决定，但已登录用户可直接通过 URL 访问，本路由未配置 meta.adminPerm 级别限制。首屏在 created 中按源码顺序发起分类数据 /admin/supplyTag/list 与（id 存在时）商会详情两条请求，二者之间没有 await 阻塞；「提交」时按 form.branchId 是否存在选择 branchUpdate / branchAdd，成功后刷新 Vuex 的 BranchList 并返回上一页，logo 走 COS 直传。

## 二、四层权限与入口约束

- **访问入口**：左侧导航「商会入驻 -> 编辑商会」进入 /settled/editSettled；业务入口是「商会入驻列表」的 popupDialog_add：行上有 id 时 this.$router.push({path: '/settled/editSettled', query: {id: row.id}})（编辑），无 id 时 query 传空对象（新增）。
- **URL 参数**：id=商会（分支机构）ID，读取 this.$route.query.id（src/views/settled/editSettled.vue#L131）；非空时调用 /admin/chamber_branch/detail 回填详情，为空时保持表单默认值按新增处理

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/settled/editSettled`） · 静态隐藏：`False`
- 静态路由表未声明 hidden（staticHidden: false），未配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内
- 左侧菜单显隐由 permission.js 的 getAddRoute 在第 42–44 行按后端返回的 res.path 重算 child.meta.hidden：后端下发 /settled/editSettled 时「商会入驻 -> 编辑商会」菜单显示，未下发时隐藏；该重算只影响左侧导航，不影响动态路由注册与 URL 直达

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 免登录白名单内，进入前须通过登录态校验（getShId / getAdminId / getAuthorization 任一缺失即 next({path: '/login'})）
- 登录后动态路由全量 addRoutes 注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截；本路由无 meta.adminPerm、无 proRouter 物理裁剪，因此不按 res.path 拦截 URL 直达

### 2.3 页内控件门控（`uiElementGuards`）
- 「商会名称」为必填项（el-form-item required + 提交前 if (!params.branchName) 校验），输入时 onkeyup 过滤 ,.，。\/%$ 等字符且 maxlength="50"
- logo 预览 el-image 仅在 form.branchLogo 非空时渲染（v-if="form.branchLogo"），「上传图片」按钮始终显示
- 「商会分类」下拉（placeholder「请选择商会分类」）可清空，选项来自 classList；「分类标签(可多选)」下拉 filterable multiple，选项来自 tagList，只有选定商会分类（parentId 非空）后才会加载
- 「提交」按钮 :loading="loading"，请求期间显示加载态并阻断重复提交
- 小程序 AppID 与页面路径为选填输入框（AppID maxlength="20"，placeholder 提示填错将无法跳转），无必填校验

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 4 处前端调用点全部命中后端契约（共 4 条路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（created 第一行；该行未加 await，与后续语句同步连续执行，响应异步返回） → 调用 this.getSupplyTagList()（不传 parentId），以 {shId: this.$getShId(), page: 1, limit: 100000, type: 2} 请求商会分类列表，方法内部 await supplyTagList(params) 等待响应。（覆盖 `callId`: settled__editSettled__c001__supplyTagList）；结果：res.errno !== 0 时 $message.warning(res.errmsg) 并 return；否则把 res.data.list 写入 this.classList，作为「商会分类」下拉的选项数据。 （证据：`src/views/settled/editSettled.vue#L124-L125`, `src/views/settled/editSettled.vue#L136-L152`）
2. **[created]** 条件：无条件（同步语句，不发起接口请求） → 调用 this.setUeditorConfig()：以 this.$config.ueditor135Config 展开初始化 ueditor135Config（含 toolbars 配置），并设置 this.initialFrameHeight = window.innerHeight - 172 供左侧表单容器 :style 使用；随后把 this.form.createTime 置为 formatDateTime(new Date()) 作为默认创建时间。；结果：左侧表单容器高度按可视区计算（height 使用 initialFrameHeight），创建时间默认为当前时间，编辑模式下随后会被详情接口覆盖。 （证据：`src/views/settled/editSettled.vue#L127-L129`, `src/views/settled/editSettled.vue#L160-L177`, `src/views/settled/editSettled.vue#L5`）
3. **[created]** 条件：仅在 this.id = this.$route.query.id 为真值（编辑模式）成立时 → 读取路由 query 的 id 后调用 this.requestDetail()，以 {id: this.id, needTag: true} 请求商会（分支机构）详情并回填表单；其中 parentId 非空时会再次调用 this.getSupplyTagList(this.parentId) 拉取该分类下的标签（同一 callId 在此二次触发），并按 res.sonId.split(',').map(item => item * 1) 还原已选标签。（覆盖 `callId`: settled__editSettled__c002__branchDetail）；结果：表单回填 branchName / createTime / branchLogo / introduction / sortOrder / appId / appPath / parentId，chamberTagIds 还原为数字数组；errno !== 0 时只提示、不回填。 （证据：`src/views/settled/editSettled.vue#L131-L132`, `src/views/settled/editSettled.vue#L179-L206`）

## 四、用户核心交互流

### 切换「商会分类」并联动加载分类标签（`flow_change_class`）
- **触发入口**：`请选择商会分类` / `@change="changeClassVal"`（`src/views/settled/editSettled.vue#L40-L45`）
- **前置条件**：分类下拉选项来自 classList（created 中不传 parentId 的那次 /admin/supplyTag/list 返回）
  1. 条件：无条件 → changeClassVal(val) 先清空 this.tagList 与 this.chamberTagIds，再调用 this.getSupplyTagList(val)，以 parentId = val 请求该分类下的标签（同一 callId 由 getSupplyTagList 再次发起）。（`callId`: settled__editSettled__c001__supplyTagList） → 结果：parentId 非空时把 res.data.list 写入 this.tagList，「请选择分类标签(可多选)」出现该分类下的标签选项；清空下拉（clearable）后 val 为空，走无 parentId 分支覆盖写入 classList。 （`src/views/settled/editSettled.vue#L154-L158`, `src/views/settled/editSettled.vue#L136-L152`）

### 上传商会 logo 图片（COS 直传）（`flow_upload_logo`）
- **触发入口**：`上传图片` / `:http-request="httpRequestCos"，成功后 :on-success="res => uploadSuccess(res)"`（`src/views/settled/editSettled.vue#L30-L34`）
- **前置条件**：el-upload 未绑定 before-upload，页内不做图片格式/大小校验（mixin 的 beforeUploadMixin 未在此使用）；但 cosUploadFile 内部会校验文件名规范、拒绝 .svg/.html，并对超过 32MB 的图片 reject 并弹错误提示
  1. 条件：无条件（每次选择文件触发一次自定义上传） → httpRequestCos({file, onSuccess}) 调用 cosUploadFile(file, 'branch', 'logo')（内部先取上传凭证再直传 COS），成功回调中执行 onSuccess(res) 触发 el-upload 的 on-success → uploadSuccess(res) 把返回值写入 this.form.branchLogo 并 this.$forceUpdate()。 → 结果：logo 预览 el-image（v-if="form.branchLogo"）立即显示新上传图片，提交时随 params 一并提交。 （`src/views/settled/editSettled.vue#L213-L222`, `src/views/settled/editSettled.vue#L21-L36`, `src/api/cos.js#L16-L22`）

### 提交保存商会信息（新增 / 编辑）（`flow_submit`）
- **触发入口**：`提交` / `@click="submit()"`（`src/views/settled/editSettled.vue#L73`）
- **前置条件**：「商会名称」必填：if (!params.branchName) 时 $message.warning('请输入商会名称') 并中断；branchType 在 data 中固定为 3，if (!params.branchType) 的「请选择分支机构类型」校验正常不触发；「提交」按钮 :loading="loading"，请求期间拦截重复点击
  1. 条件：无条件 → 以 Object.assign({}, this.form) 复制表单，先执行 !params.branchType 与 !params.branchName 两项前置校验；if (this.parentId) 成立时在 this.classList 中用 item.id * 1 === this.parentId 查找分类，命中后追加 branchClass: branchClass.tagName、classificationIds: [branchClass.id, ...this.chamberTagIds].join(',')、chamberTags: this.getChamberTags(this.chamberTagIds)。 → 结果：参数拼装完成。源码里的 if (!branchClass.id) return 并不能兜住「分类不存在」：find 命中时 id 必为非 0 真值，该 return 分支不可达；find 未命中时 branchClass 为 undefined，读取 branchClass.id 会抛 TypeError（由 Vue 事件处理层捕获并打印），既不提交也没有用户提示。 （`src/views/settled/editSettled.vue#L224-L238`, `src/views/settled/editSettled.vue#L256-L260`）
  2. 条件：无条件（到达本步骤说明前置校验已通过） → this.loading = true 后执行 (params.branchId ? branchUpdate : branchAdd)(params)：编辑模式（requestDetail 已写入 branchId）走 /admin/chamber_branch/update，新增模式走 /admin/chamber_branch/add。（`callId`: settled__editSettled__c003__branchAdd, settled__editSettled__c004__branchUpdate） → 结果：errno === 0 进入成功分支；errno !== 0 时 $message.warning(res.errmsg)，loading 复位并停留在当前页。 （`src/views/settled/editSettled.vue#L240-L253`, `src/api/chamber.js#L78-L87`）
  3. 条件：仅在写接口返回 errno === 0 成立时 → $message.success('操作成功')，dispatch Vuex 的 BranchList（参数 this.$getShId() * 1）刷新商会列表缓存，随后调用 mixin 的 returnBack() 退出页面。 → 结果：提示成功，商会/分支机构列表缓存被刷新，页面经 $closeTagView() + $router.go(-1) 返回上一页。 （`src/views/settled/editSettled.vue#L242-L246`, `src/common/mixin.js#L422-L426`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返 回` / `@click="returnBack"`（`src/views/settled/editSettled.vue#L74`）
  1. 条件：无条件 → 本页未定义 returnBack，实际调用 src/common/mixin.js 的 returnBack()：先 this.$closeTagView() 关闭当前标签页，再 this.$router.go(-1) 回退上一页，不发起接口请求。 → 结果：回到进入本页前的页面（通常为「商会入驻列表」），表单中未提交的修改直接丢弃。 （`src/views/settled/editSettled.vue#L74`, `src/common/mixin.js#L422-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `settled__editSettled__c001__supplyTagList` | getSupplyTagList | `GET /admin/supplyTag/list` | `4554d3182512a3d534beb133c9aba27737c3b4ff117b57b5227ea10be5bf8132` | - | `src/views/settled/editSettled.vue#L144` |
| `settled__editSettled__c002__branchDetail` | requestDetail | `GET /admin/chamber_branch/detail` | `fc364ae31919fa44de85bb43d1d3155290c2f551fe9b6d80f72e26a72d7b59da` | - | `src/views/settled/editSettled.vue#L180` |
| `settled__editSettled__c003__branchAdd` | 提交 | `POST /admin/chamber_branch/add` | `ae0e400525f4d6bf0d2bc79c70f59d2dab46a2f5cfda72f4f40c113422b98d0b` | else of if (params.branchId) ; if (!params.branchType) return this.$message.warning('请选择分支机构类型'); ; if (!params.branchName) return this.$message.warning('请输入商会名称'); | `src/views/settled/editSettled.vue#L241` |
| `settled__editSettled__c004__branchUpdate` | 提交 | `POST /admin/chamber_branch/update` | `6e382d9f1b0efb40396b07d05477facde9d7019351238a7b8911f2a6ad260cd5` | if (params.branchId) ; if (!params.branchType) return this.$message.warning('请选择分支机构类型'); ; if (!params.branchName) return this.$message.warning('请输入商会名称'); | `src/views/settled/editSettled.vue#L241` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `settled__editSettled__c001__supplyTagList` | `data.list` | `list` | 是 | - | `src/views/settled/editSettled.vue#L148` |
| `settled__editSettled__c001__supplyTagList` | `data.list` | `list` | 是 | - | `src/views/settled/editSettled.vue#L150` |
| `settled__editSettled__c002__branchDetail` | `data.createTime` | `createTime` | 是 | - | `src/views/settled/editSettled.vue#L186` |
| `settled__editSettled__c002__branchDetail` | `data.branchName` | `branchName` | 是 | - | `src/views/settled/editSettled.vue#L190` |
| `settled__editSettled__c002__branchDetail` | `data.createTime` | `createTime` | 是 | - | `src/views/settled/editSettled.vue#L191` |
| `settled__editSettled__c002__branchDetail` | `data.branchLogo` | `branchLogo` | 是 | - | `src/views/settled/editSettled.vue#L192` |
| `settled__editSettled__c002__branchDetail` | `data.introduction` | `introduction` | 是 | - | `src/views/settled/editSettled.vue#L193` |
| `settled__editSettled__c002__branchDetail` | `data.sortOrder` | `sortOrder` | 是 | - | `src/views/settled/editSettled.vue#L194` |
| `settled__editSettled__c002__branchDetail` | `data.appId` | `appId` | 是 | - | `src/views/settled/editSettled.vue#L197` |
| `settled__editSettled__c002__branchDetail` | `data.appPath` | `appPath` | 是 | - | `src/views/settled/editSettled.vue#L198` |
| `settled__editSettled__c002__branchDetail` | `data.parentId` | `parentId` | 是 | - | `src/views/settled/editSettled.vue#L200` |
| `settled__editSettled__c002__branchDetail` | `data.sonId` | `sonId` | 是 | - | `src/views/settled/editSettled.vue#L202` |
| `settled__editSettled__c002__branchDetail` | `data.sonId.split` | `sonId.split` | 是 | - | `src/views/settled/editSettled.vue#L202` |

## 六、共享组件与跨页跳转


## 七、副作用与异常边界

- **[vuex_write]** `Vuex:dispatch('BranchList')`：提交保存成功（errno === 0）后 dispatch('BranchList', this.$getShId() * 1)，刷新商会/分支机构列表数据。（`src/views/settled/editSettled.vue#L244`）
- **[file_upload_cos]** `src/api/cos.js#cosUploadFile`：logo 通过 el-upload 的 :http-request="httpRequestCos" 自定义上传，调用 cosUploadFile(file, 'branch', 'logo')：内部先 POST resource 服务的 /cos/authV2 获取上传凭证，再把文件直传 COS；上传成功后 fire-and-forget 调用 /admin/CosInfo/insertCosInfo 登记文件信息（未 await，页面不消费其返回）。这些内部请求不属于本页 apiCalls 的 2 条契约。（`src/views/settled/editSettled.vue#L30-L34`, `src/views/settled/editSettled.vue#L213-L217`, `src/api/cos.js#L16-L23`, `src/plugins/cos.js#L12-L31`, `src/api/album.js#L60-L67`）
- **[route_navigation]** `上一页（this.$router.go(-1)）`：「返 回」按钮与提交成功分支都会执行 mixin 的 returnBack()：$closeTagView() 关闭当前标签页 + $router.go(-1) 回退到上一页。（`src/common/mixin.js#L422-L426`, `src/views/settled/editSettled.vue#L246`）

- **边界/异常**：/admin/supplyTag/list 返回 errno !== 0（分类列表或标签列表） → 直接 $message.warning(res.errmsg) 并 return，classList / tagList 保持原值，对应下拉为空。（`src/views/settled/editSettled.vue#L145`, `src/views/settled/editSettled.vue#L147-L151`）
- **边界/异常**：/admin/chamber_branch/detail 返回 errno !== 0 → $message.warning(res.errmsg) 并 return，表单保持 created 阶段的默认值（创建时间为当前时间），不回填详情。（`src/views/settled/editSettled.vue#L180-L182`）
- **边界/异常**：编辑模式（带 ?id=）但 /admin/chamber_branch/detail 返回 errno !== 0 或请求失败 → 表单未回填、form.branchId 未被写入；此时点「提交」时 (params.branchId ? branchUpdate : branchAdd) 会走 branchAdd 新增接口，而不是更新原分支机构。（`src/views/settled/editSettled.vue#L180-L188`, `src/views/settled/editSettled.vue#L241`）
- **边界/异常**：未携带 ?id= 进入（新增模式） → this.id 为空，this.id && this.requestDetail() 短路不请求详情；提交时 params.branchId 不存在，走 branchAdd 新增接口。（`src/views/settled/editSettled.vue#L131-L132`, `src/views/settled/editSettled.vue#L241`）
- **边界/异常**：选择了商会分类但 classList 中找不到 id 匹配项（例如分类已被删除） → this.classList.find(...) 返回 undefined，随后的 branchClass.id 读取抛 TypeError（Vue 事件处理层捕获并在控制台报错），不提交也没有用户提示；if (!branchClass.id) return 只有在 find 命中时才求值，而命中时 id 必为真，该分支不可达。（`src/views/settled/editSettled.vue#L229-L231`）
- **边界/异常**：详情返回的 parentId 为空或 sonId 为空 → parentId 置为 ''，不触发 getSupplyTagList(parentId)，标签多选下拉保持空数组；sonId 为空时 chamberTagIds 被置为 ''（非数组）。（`src/views/settled/editSettled.vue#L200-L202`）
- **边界/异常**：提交写接口返回 errno !== 0 → $message.warning(res.errmsg) 提示后端错误，loading 复位，页面不跳转，用户可修改后重试。（`src/views/settled/editSettled.vue#L247-L250`）
- **边界/异常**：提交请求异常（Promise reject，如网络中断） → .catch 分支仅 this.loading = false，页面内无额外提示，错误提示依赖全局 axios 响应拦截器。（`src/views/settled/editSettled.vue#L251-L253`）
- **边界/异常**：/admin/chamber_branch/detail 或 /admin/supplyTag/list 网络级异常（axios Promise reject） → requestDetail 的 .then 链没有 catch，getSupplyTagList 的 await 也没有 try/catch（created 与 changeClassVal 调用处均未 await），页面内无兜底；全局 axios 响应拦截器弹「后台不能连接…」后仍产生未处理的 Promise rejection，对应数据保持原值。（`src/views/settled/editSettled.vue#L136-L152`, `src/views/settled/editSettled.vue#L179-L206`）
- **边界/异常**：COS logo 上传被 cosUploadFile 内部校验拒绝（文件名不规范 / .svg / .html / 图片超过 32MB）或上传、取凭证失败 → cosUploadFile 内部先 ELEMENT.Message 报错再 reject；httpRequestCos 只有 .then 没有 catch，也未调用 el-upload 的 onError，所以 el-upload 的 on-error 不触发，失败只落成未处理的 Promise rejection，form.branchLogo 不更新。（`src/views/settled/editSettled.vue#L213-L217`, `src/api/cos.js#L49-L88`, `src/api/cos.js#L175-L192`）
- **边界/异常**：editorReady(editor) 方法（L208-L211）与 ueditor 相关内容 → 模板未渲染任何富文本/ueditor 组件，也无事件绑定调用 editorReady，属于未绑定、无入口、不可达的死代码；模板仅使用 initialFrameHeight 控制容器高度，「商会简介」表单项已被注释不再渲染。（`src/views/settled/editSettled.vue#L204`, `src/views/settled/editSettled.vue#L208-L211`, `src/views/settled/editSettled.vue#L65-L67`）

## 八、待核实项与不确定性

- **[other]**（`refId=None`）：页面初始化了 ueditor135Config 并保留 introduction / sortOrder 字段，但模板既不渲染富文本组件、也不渲染「商会简介」表单项，这些字段只存在于详情回填与提交参数中，界面上无法编辑。（`src/views/settled/editSettled.vue#L160-L177`, `src/views/settled/editSettled.vue#L65-L67`, `src/views/settled/editSettled.vue#L193-L194`）
