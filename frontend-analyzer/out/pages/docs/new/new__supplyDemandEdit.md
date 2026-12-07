# `/new/supplyDemandEdit` — 信息发布 > 供求信息详情

- **`pageId`**：`new__supplyDemandEdit` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/publish/supplydemand/supplyDemandEdit.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L511-L519`

## 一、页面概览

「供求信息详情」页（/new/supplyDemandEdit）隶属「信息发布 -> 供求信息详情」，是供求信息（pageType === 1，默认）与项目合作（pageType === 2）共用的详情/发布表单页（项目合作由 /new/projectEdit 路由的 projectEdit.vue 以 pageType=2 复用本组件；本路由 /new/supplyDemandEdit 不传 pageType，恒为默认值 1）：左侧表单维护发布会员、供求类型、标题、分类级联、发布时间、联系方式、咨询模式与发布配图，右侧挂载共享富文本编辑器 135Editor 编辑正文。路由在静态路由表中声明了 hidden，但左侧菜单显隐由 permission.js 按后端返回的 res.path 重算；本路由不在免登录白名单内、也没有 meta.adminPerm 级别限制，登录后可直接通过 URL 直达。页面 created 阶段先发分类树请求，带 query.id 时再发详情请求（两者都未 await、异步并发完成），批准/拒绝先调 /admin/supplyDemand/audit 再调保存接口，并可从分类提示链接跳转 new__supplyTag 或 new__projectTags 维护分类。

## 二、四层权限与入口约束

- **访问入口**：在「信息发布 -> 供求信息」列表页点顶部「代发布」按钮时 push 不带 query 的 /new/supplyDemandEdit（按钮位于 src/views/publish/supplydemand/supplyDemand.vue 第 58 行，addSupplyDemand 第 598–608 行），点某行编辑时 push 带 query.id 的同一路由（第 635–643 行）；已登录管理员也可直接在地址栏访问 /new/supplyDemandEdit（缺省无 query.id 即新增态）。
- **URL 参数**：id=供求信息ID，取自 this.$route.query.id（第 238 行）；存在时调用 requestDetail() 拉取详情进入审核/编辑态，为空时进入新增态并从 localStorage 回填草稿

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/supplyDemandEdit`） · 静态隐藏：`True`
- 静态路由表为该路由声明了 meta.hidden: true（src/router/index.js 第 515–518 行），但没有配置 meta.adminPerm
- 本路由不在 permission.js 的硬编码隐藏名单内，其 meta.hidden 由 permission.js 第 42–44 行按后端返回的角色路径重新计算：checkPathExistence 在「信息发布」下命中 supplyDemandEdit 时 hidden=false（左侧菜单显示），后端未下发该路径时 hidden=true（隐藏）
- 这层只决定左侧导航是否展示，不参与路由注册，也不影响 URL 直达

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 whiteList 内（permission.js 第 158 行只对 whiteList 中的路径直接放行），因此进入前必须通过登录态校验
- 缺少 shId / adminId / Authorization 时 permission.js 第 160–168 行重定向到 /login
- 动态路由已注册后，beforeEach 只按 to.matched 中的 meta.adminPerm 拦截（第 170–178 行）；本路由无 adminPerm，登录后可直接通过 URL 直达，不存在按后端菜单路径拦截 URL 直达的逻辑
- 无物理路由裁剪门禁：动态路由全量 addRoutes 注册，本路由不会被删除

### 2.3 页内控件门控（`uiElementGuards`）
- 「供求类型」下拉仅在 pageType === 1 时渲染（第 15 行）；pageType === 2 时隐藏，标题与 placeholder 文案切换为「项目名称」「项目详情」。但本路由 /new/supplyDemandEdit 未向组件传 pageType（路由表第 511–519 行无 props），组件取 props 默认值 1（第 161–166 行），故本页面实际恒走 pageType === 1 分支；pageType === 2 的分支只在 /new/projectEdit 路由下由 projectEdit.vue 以 <supplyDemandEdit :pageType="2"> 复用本组件时生效，在本页路由下不可达
- 分类级联区块整体受 v-if="supplyTagList.length" 控制（第 37 行）：分类树为空时整块（含 el-cascader 与「点击此处」提示）不渲染
- 底部按钮按 audit 二选一：v-if="audit" 渲染「提交」「返 回」（第 116–119 行），v-else 渲染「批准」「拒绝」「返 回」（第 120–124 行）
- 「提交」「批准」「拒绝」按钮带 v-prevent-re-click 防重复点击指令（第 117、121、122 行）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：6 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 6 处前端调用点全部命中后端契约（共 6 条路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 内第一句调用 getSupplyTagList()：以 {shId: getShId(), page: 1, limit: 10000}（pageType === 2 时追加 type: 1）请求分类树——pageType === 1 走 src/api/new.js#getSupplyTagTree，pageType === 2 走 src/api/new.js#supplyTagList；返回列表经 deepDeleteEmptyChildTags 递归剔除空 childTags 后写入 this.supplyTagList。该请求与随后（仅当 query.id 存在时才发起）的详情请求按源码顺序同步发起、无 await 阻塞、异步并发完成。（覆盖 `callId`: new__supplyDemandEdit__c001__getSupplyTagTree, new__supplyDemandEdit__c002__supplyTagList）；结果：分类级联候选数据就绪；数组非空时页面分类区块（v-if="supplyTagList.length"）展开渲染，否则整块隐藏。 （证据：`src/views/publish/supplydemand/supplyDemandEdit.vue#L235-L241`, `src/views/publish/supplydemand/supplyDemandEdit.vue#L261-L284`, `src/views/publish/supplydemand/supplyDemandEdit.vue#L286-L296`）
2. **[created]** 条件：仅在 this.id = this.$route.query.id 为真时（第 239 行 this.id && this.requestDetail()） → 请求 GET /admin/supplyDemand/detail/{*}（supplyDemandDetail({}, this.id)，模板路径）并逐字段回填：thumbImg、title、tags、audit、phone、displayedPublisher、type.toString()、content（callback 内 await fullTask.getHtmlStr 转换富文本）、consultModel、publishTime（缺省 formatDateTime(new Date())）、callable、supplyTagIds（按 ',' 拆分后逐项 *1 转数字）、expireTime、userId 与 choseUserId。（覆盖 `callId`: new__supplyDemandEdit__c003__supplyDemandDetail）；结果：表单回填为详情数据，底部按钮由回填的 audit 决定（audit 为 true 显示「提交」，为 false 显示「批准」「拒绝」）。 （证据：`src/views/publish/supplydemand/supplyDemandEdit.vue#L238-L239`, `src/views/publish/supplydemand/supplyDemandEdit.vue#L312-L337`）
3. **[created]** 条件：仅在 !this.id 时（第 240 行 if(!this.id) this.handleCache()） → handleCache() 读取 localStorage 键 `supplyDemandCache_${this.$getShId()}`，命中则 JSON.parse 后 Object.assign 回填整个表单对象，并把 supplyTagIds 字符串按 ',' 拆分、逐项 *1 转数字后重新赋值。；结果：新增态恢复上次未提交的表单草稿；无缓存则保持 data 默认值（type 默认 '0' 即「需求」、consultModel 默认 1、audit 默认 true）。 （证据：`src/views/publish/supplydemand/supplyDemandEdit.vue#L240-L240`, `src/views/publish/supplydemand/supplyDemandEdit.vue#L245-L260`）

## 四、用户核心交互流

### 批准或拒绝供求信息（先调审核接口再保存）（`flow_approve_or_reject`）
- **触发入口**：`「批准」/「拒绝」` / `@click="editInfo(1)" / @click="editInfo(-1)"`（`src/views/publish/supplydemand/supplyDemandEdit.vue#L121-L122`）
- **前置条件**：底部按钮走 v-else 分支，即详情回填后 audit 为 false（第 120–124 行）；pageType === 2 时该方法首行强制 this.type = 2（第 341 行）；val === 1（批准）需先通过六项前置校验（第 343–351 行）
  1. 条件：仅在 val === 1 时 → 先把 content 中 width:60%px; 批量替换为 width: 60%;，随后依次校验：`!this.id && !this.userId` → 提示「请选择发布会员」；`this.type != 0 && !this.type` → 「请选择供求类型！」；`!this.title` → 「请输入发布标题/项目名称！」；`!this.publishTime` → 「请选择发布时间！」；`this.callable && !this.phone` → 「请填写联系方式！」；`!this.content` → 「请输入发布内容/项目详情！」；任一命中即 return，不再发起任何请求。 → 结果：校验全部通过后继续组装保存参数；拒绝（val === -1）与提交（无 val）不进入本步骤。 （`src/views/publish/supplydemand/supplyDemandEdit.vue#L343-L351`）
  2. 条件：params 组装无条件执行；其中 await 审核接口仅在 this.id && val 同时成立时（第 383 行） → 组装 params（shId / type / title / tags / publishTime / thumbImg / content / phone / displayedPublisher / supplyTagIds.join(',') / supplyTagNames / consultModel / expireTime 追加 ' 23:59:59'）并按分支补 id、audit（val）、online（val === 1 时为 1）后，先 await supplyDemandAudit({id: this.id, audit: val === 1})。（`callId`: new__supplyDemandEdit__c004__supplyDemandAudit） → 结果：源码注释说明走这个接口审核才会有消息通知，故先发审核请求再保存；但 supplyDemandAudit 的返回值未被检查——业务失败（errno !== 0）不会中断流程，仍会继续执行 setCosUrl 与保存接口。只有网络/HTTP 层失败时拦截器先弹 error 再 reject，这个 await 抛出后 setCosUrl 与保存请求都不会发出，且 editInfo 无 try/catch，该 rejection 未被捕获。 （`src/views/publish/supplydemand/supplyDemandEdit.vue#L353-L388`）
  3. 条件：承接审核请求之后（若审核请求在网络/HTTP 层 reject，本步骤不执行） → params.content = await fullTask.setCosUrl(params.content) 处理正文图片后，按 this.id 选择 updateSupplyDemand 或 createSupplyDemand 提交，params.userId = this.userId。（`callId`: new__supplyDemandEdit__c005__createSupplyDemand, new__supplyDemandEdit__c006__updateSupplyDemand） → 结果：res.errno === 0 时弹出「{批准|拒绝}成功， 是否返回上一级？」二次确认框，点「返回上级」调用 returnBack() 退页；否则 $message.warning(res.errmsg) 原地报错。 （`src/views/publish/supplydemand/supplyDemandEdit.vue#L389-L407`）

### 「提交」保存供求/项目信息（新增或修改）（`flow_submit_save`）
- **触发入口**：`「提交」` / `@click="editInfo()"`（`src/views/publish/supplydemand/supplyDemandEdit.vue#L117`）
- **前置条件**：v-if="audit" 成立（详情回填 audit 为 true，或详情未成功加载时 data 中 audit 默认 true）；调用时不传 val，因此跳过 val === 1 的六项校验与 `if (this.id && val)` 审核分支
  1. 条件：无条件 → editInfo() 无参数：不进入校验块，不调用审核接口；组装 params 后——this.id 存在则 params.id = this.id，否则补 params.userName 与 params.audit = 1；末尾统一 params.userId = this.userId。 → 结果：确认提交的业务分支已确定（更新还是新建）。 （`src/views/publish/supplydemand/supplyDemandEdit.vue#L340-L382`）
  2. 条件：无条件（承接参数组装） → params.content = await fullTask.setCosUrl(params.content) 后调用 api(params)；成功且 errno === 0 时，新增场景先置 beforAdd = true，再弹出「修改成功， 是否返回上一级？」或「添加成功， 是否返回上一级？」确认框。 → 结果：点「返回上级」调用 returnBack() 退页；点「取消」留在本页；errno !== 0 时仅 $message.warning(res.errmsg)，不弹确认框。 （`src/views/publish/supplydemand/supplyDemandEdit.vue#L389-L407`）

### 从分类提示跳转到供求分类/项目合作分类维护页（`flow_go_supply_tag_list`）
- **触发入口**：`分类提示气泡内的「点击此处」（可多选，点击此处去编辑）` / `@click="goSupplyTagList"`（`src/views/publish/supplydemand/supplyDemandEdit.vue#L46-L51`）
- **前置条件**：分类区块渲染条件 v-if="supplyTagList.length" 成立（第 37 行），即分类树非空时提示与链接才存在
  1. 条件：仅在 this.pageType === 1 时 → this.$router.push({path: '/new/supplyTag'}) → 结果：跳转「供求分类」页（/new/supplyTag）维护供求分类。 （`src/views/publish/supplydemand/supplyDemandEdit.vue#L299-L303`）
  2. 条件：仅在 this.pageType !== 1（走 else 分支）时；本路由 pageType 恒取默认值 1，故该分支在本页不可达 → this.$router.push({path: '/new/projectTags'}) → 结果：跳转项目合作分类页（/new/projectTags）维护项目分类。 （`src/views/publish/supplydemand/supplyDemandEdit.vue#L304-L308`）

### 选择/切换发布会员并自动带出联系方式（`flow_change_publisher`）
- **触发入口**：`「发布人」远程搜索下拉（placeholder：姓名，手机号搜索）` / `@change="handleChange"`（`src/views/publish/supplydemand/supplyDemandEdit.vue#L9-L13`）
- **前置条件**：「发布人」表单项无条件渲染（第 9–13 行），chose-member-user 以 chose-type="user" 远程搜索用户
  1. 条件：无条件 → handleChange(val) 先取 val || {}，执行 this.article = ''（article 未在 data 与混入中声明，是无效赋值），再赋值 this.userId = val.userId、this.userName = val.username、this.companyName = val.companyName、this.phone = val.mobile（选中会员的手机号直接覆盖「联系方式」输入框；companyName 同样未在 data 中声明）。 → 结果：提交时 params.userId 随表单上送；联系方式被自动填充，用户仍可手工改写。 （`src/views/publish/supplydemand/supplyDemandEdit.vue#L410-L419`）

### 为「发布配图」从图库选择或上传图片（`flow_choose_pic`）
- **触发入口**：`「选择图片」` / `@click="_choosePic"`（`src/views/publish/supplydemand/supplyDemandEdit.vue#L104`）
- **前置条件**：「发布配图」表单项无条件渲染（第 92–106 行）
  1. 条件：无条件 → _choosePic() 先清空 chooseObj.list；若 this.content 已有正文，则用 getImgSrc(this.content) 提取正文图片作为候选，然后把 chooseObj.vis 置为 true 唤起共享组件 choose-pic 的「选择图片」弹窗。 → 结果：弹出图片选择弹窗，列出正文图片与图库候选（可继续上传）。 （`src/views/publish/supplydemand/supplyDemandEdit.vue#L421-L428`, `src/views/publish/supplydemand/supplyDemandEdit.vue#L129-L130`）
  2. 条件：无条件（子组件 emit chooseSuccess 时） → choose-pic 选中/上传成功后在内部置 chooseObj.vis = false 并 $emit('chooseSuccess', url)，页面 chooseSuccess(item) 把 this.thumbImg 置为该地址。 → 结果：「发布配图」区域即时预览新图，提交时随 params.thumbImg 上送。 （`src/views/publish/supplydemand/supplyDemandEdit.vue#L430-L432`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`「返 回」` / `@click="returnBack"`（`src/views/publish/supplydemand/supplyDemandEdit.vue#L118`, `src/views/publish/supplydemand/supplyDemandEdit.vue#L123`）
- **前置条件**：两个 audit 分支下都渲染「返 回」按钮（第 116–124 行）；returnBack 由局部混入 src/common/mixin.js 提供
  1. 条件：无条件 → returnBack() 先 this.$closeTagView() 关闭当前页签，再 this.$router.go(-1) 回退到上一页。 → 结果：页面回退/返回来源页（供求信息列表或上一级路由）。 （`src/common/mixin.js#L422-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `new__supplyDemandEdit__c001__getSupplyTagTree` | getSupplyTagList | `GET /admin/supplyTag/tagTree` | `6b6451ebbe5a581b2020c91c3a54081466def2fffb2600e842ed24c61dd1adfa` | else of if (isProject) | `src/views/publish/supplydemand/supplyDemandEdit.vue#L273` |
| `new__supplyDemandEdit__c002__supplyTagList` | getSupplyTagList | `GET /admin/supplyTag/list` | `4554d3182512a3d534beb133c9aba27737c3b4ff117b57b5227ea10be5bf8132` | if (isProject) | `src/views/publish/supplydemand/supplyDemandEdit.vue#L273` |
| `new__supplyDemandEdit__c003__supplyDemandDetail` | requestDetail | `GET /admin/supplyDemand/detail/{*}` | `55acf61bf825782b4c188d9c40fa3071e144a1290d31e5b5a7f360a2e8ffa1fe` | - | `src/views/publish/supplydemand/supplyDemandEdit.vue#L313` |
| `new__supplyDemandEdit__c004__supplyDemandAudit` | 批准 | `POST /admin/supplyDemand/audit` | `f363ec2cb3740613776e5acae9cce5a3ade4e5d0d2e0d55a87f108034d7bd879` | if (this.id && val) | `src/views/publish/supplydemand/supplyDemandEdit.vue#L384-L387` |
| `new__supplyDemandEdit__c005__createSupplyDemand` | 批准 | `POST /admin/supplyDemand/create` | `f5230a98da88f681cfef29056deba38c2cda321a329bfdc776bc5cd366213d13` | else of if (this.id) | `src/views/publish/supplydemand/supplyDemandEdit.vue#L390` |
| `new__supplyDemandEdit__c006__updateSupplyDemand` | 批准 | `POST /admin/supplyDemand/update` | `f0bf3dfa9a8f91500720d744a0e78a0f73f9048a6083bc97843b71c951876fb6` | if (this.id) | `src/views/publish/supplydemand/supplyDemandEdit.vue#L390` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `new__supplyDemandEdit__c001__getSupplyTagTree` | `data.list` | `list` | 是 | - | `src/views/publish/supplydemand/supplyDemandEdit.vue#L277` |
| `new__supplyDemandEdit__c002__supplyTagList` | `data.list` | `list` | 是 | - | `src/views/publish/supplydemand/supplyDemandEdit.vue#L277` |
| `new__supplyDemandEdit__c003__supplyDemandDetail` | `data.thumbImg` | `thumbImg` | 是 | - | `src/views/publish/supplydemand/supplyDemandEdit.vue#L317` |
| `new__supplyDemandEdit__c003__supplyDemandDetail` | `data.title` | `title` | 是 | - | `src/views/publish/supplydemand/supplyDemandEdit.vue#L318` |
| `new__supplyDemandEdit__c003__supplyDemandDetail` | `data.tags` | `tags` | 是 | - | `src/views/publish/supplydemand/supplyDemandEdit.vue#L319` |
| `new__supplyDemandEdit__c003__supplyDemandDetail` | `data.audit` | `audit` | 是 | - | `src/views/publish/supplydemand/supplyDemandEdit.vue#L320` |
| `new__supplyDemandEdit__c003__supplyDemandDetail` | `data.phone` | `phone` | 是 | - | `src/views/publish/supplydemand/supplyDemandEdit.vue#L321` |
| `new__supplyDemandEdit__c003__supplyDemandDetail` | `data.displayedPublisher` | `displayedPublisher` | 是 | - | `src/views/publish/supplydemand/supplyDemandEdit.vue#L322` |
| `new__supplyDemandEdit__c003__supplyDemandDetail` | `data.type.toString` | `type.toString` | 是 | - | `src/views/publish/supplydemand/supplyDemandEdit.vue#L323` |
| `new__supplyDemandEdit__c003__supplyDemandDetail` | `data.content` | `content` | 是 | - | `src/views/publish/supplydemand/supplyDemandEdit.vue#L324` |
| `new__supplyDemandEdit__c003__supplyDemandDetail` | `data.consultModel` | `consultModel` | 是 | - | `src/views/publish/supplydemand/supplyDemandEdit.vue#L325` |
| `new__supplyDemandEdit__c003__supplyDemandDetail` | `data.publishTime` | `publishTime` | 是 | - | `src/views/publish/supplydemand/supplyDemandEdit.vue#L327` |
| `new__supplyDemandEdit__c003__supplyDemandDetail` | `data.callable` | `callable` | 是 | - | `src/views/publish/supplydemand/supplyDemandEdit.vue#L328` |
| `new__supplyDemandEdit__c003__supplyDemandDetail` | `data.supplyTagIds` | `supplyTagIds` | 是 | - | `src/views/publish/supplydemand/supplyDemandEdit.vue#L329` |
| `new__supplyDemandEdit__c003__supplyDemandDetail` | `data.supplyTagIds.split` | `supplyTagIds.split` | 是 | - | `src/views/publish/supplydemand/supplyDemandEdit.vue#L329` |
| `new__supplyDemandEdit__c003__supplyDemandDetail` | `data.expireTime` | `expireTime` | 是 | - | `src/views/publish/supplydemand/supplyDemandEdit.vue#L332` |
| `new__supplyDemandEdit__c003__supplyDemandDetail` | `data.userId` | `userId` | 是 | - | `src/views/publish/supplydemand/supplyDemandEdit.vue#L334` |
| `new__supplyDemandEdit__c003__supplyDemandDetail` | `data.userId` | `userId` | 是 | - | `src/views/publish/supplydemand/supplyDemandEdit.vue#L335` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__util__choseMemberUser`（`src/components/util/choseMemberUser.vue`，确定性：`conditional`）
  - `comp__components__135Editor`（`src/components/135Editor.vue`，确定性：`confirmed`）
  - `comp__components__choosePic__index`（`src/components/choosePic/index.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `new__supplyTag`（参数：无，`src/views/publish/supplydemand/supplyDemandEdit.vue#L301-L303`）
  - `push` → `new__projectTags`（参数：无，`src/views/publish/supplydemand/supplyDemandEdit.vue#L305-L307`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__util__choseMemberUser`：「发布人」远程搜索下拉复用共享组件 chose-member-user（组件内部自带关键词搜索与分页请求，契约记为 5 个接口调用），选中后 emit change 回传整条用户对象。（`src/views/publish/supplydemand/supplyDemandEdit.vue#L9-L13`）
- **[shared_component_open]** `comp__components__135Editor`：右侧正文由共享富文本组件 135Editor 以 v-model="content" 承载、:configOpen="false" 关闭配置入口；正文中的图片地址在提交前经 fullTask.setCosUrl 转换。（`src/views/publish/supplydemand/supplyDemandEdit.vue#L111-L113`, `src/views/publish/supplydemand/supplyDemandEdit.vue#L389-L389`）
- **[shared_component_open]** `comp__components__choosePic__index`：点「选择图片」把 chooseObj.vis 置 true 唤起共享图片选择弹窗，chooseSuccess 事件回传 URL 写入 thumbImg。（`src/views/publish/supplydemand/supplyDemandEdit.vue#L129-L130`, `src/views/publish/supplydemand/supplyDemandEdit.vue#L421-L432`）
- **[storage_write]** `localStorage:supplyDemandCache_<shId>`：beforeDestroy 中：this.id 存在（编辑态）直接 return 不写缓存；新增态把整套表单 JSON 写入 `supplyDemandCache_${this.$getShId()}`，若 beforAdd 为 true（本次已新增成功）则 removeItem 清除该键。（`src/views/publish/supplydemand/supplyDemandEdit.vue#L434-L461`）
- **[api_mutation]** `/admin/supplyDemand/audit`：批准/拒绝时先 await 审核接口（audit: val === 1），再调用保存接口，确保审核消息先落库；该接口仅在本页编辑态且传入 val 时触发。（`src/views/publish/supplydemand/supplyDemandEdit.vue#L383-L388`）
- **[route_navigation]** `new__supplyTag（/new/supplyTag）`：pageType === 1 时点击分类提示「点击此处」push 到供求分类页。（`src/views/publish/supplydemand/supplyDemandEdit.vue#L299-L303`）
- **[route_navigation]** `new__projectTags（/new/projectTags）`：pageType !== 1 时同一入口 push 到项目合作分类页。（`src/views/publish/supplydemand/supplyDemandEdit.vue#L304-L308`）

- **边界/异常**：详情接口返回 res.errno !== 0 → $message.warning(res.errmsg) 后直接 return，表单保持 data 默认值（audit 仍为 true，底部显示「提交」「返 回」），不填充任何字段。（`src/views/publish/supplydemand/supplyDemandEdit.vue#L313-L315`）
- **边界/异常**：批准前处于新增态且未选发布会员（!this.id && !this.userId） → 提示「请选择发布会员」并 return，审核与保存请求都不会发出。（`src/views/publish/supplydemand/supplyDemandEdit.vue#L345-L345`）
- **边界/异常**：供求类型未选（this.type != 0 && !this.type；注意 value '0' 表示「需求」是合法值） → 提示「请选择供求类型！」，editInfo 终止。（`src/views/publish/supplydemand/supplyDemandEdit.vue#L346-L346`）
- **边界/异常**：callable 为 true 却未填联系方式 → 提示「请填写联系方式！」；callable 为 false 时不强制联系人手机号。（`src/views/publish/supplydemand/supplyDemandEdit.vue#L349-L349`）
- **边界/异常**：新增态（无 id）或点「提交」（val 缺省） → `if (this.id && val)` 不成立，跳过 /admin/supplyDemand/audit，仅调用 updateSupplyDemand / createSupplyDemand。（`src/views/publish/supplydemand/supplyDemandEdit.vue#L370-L390`）
- **边界/异常**：分类树接口返回空数组（后端未配置分类） → 分类区块连同「点击此处」跳转链接整块不渲染（v-if="supplyTagList.length"），无法选择分类；editInfo 的六项校验不含分类字段，保存流程本身不受影响。（`src/views/publish/supplydemand/supplyDemandEdit.vue#L37-L52`）
- **边界/异常**：保存接口返回 res.errno !== 0 → $message.warning(res.errmsg)，不弹「是否返回上一级」确认框，停留当前页可继续修改。（`src/views/publish/supplydemand/supplyDemandEdit.vue#L390-L407`）
- **边界/异常**：详情 / 审核 / 保存请求在 HTTP 层失败（网络异常、超时等，axios 拦截器先弹「后台不能连接，请检查网络或联系协会易系统管理员」再 reject） → 三个调用点都没有 catch：requestDetail 的 then 回调、editInfo 中 await supplyDemandAudit、api(params).then 的 rejection 均未被捕获（控制台出现未处理的 Promise 拒绝）。详情失败时表单保持默认值；审核失败时后续 setCosUrl 与保存请求都不会发出；保存失败时不弹「是否返回上一级」确认框，页面停留当前表单。（`src/views/publish/supplydemand/supplyDemandEdit.vue#L313-L337`, `src/views/publish/supplydemand/supplyDemandEdit.vue#L383-L388`, `src/views/publish/supplydemand/supplyDemandEdit.vue#L389-L407`）
- **边界/异常**：提交前正文转存 COS 失败（params.content = await fullTask.setCosUrl(params.content)，其内部 uploadRichTextContent 在获取上传凭证或上传失败时 reject） → await 处抛出后 api(params).then 不再执行，保存请求不会发出；editInfo 无 try/catch，该 rejection 未被捕获（控制台出现未处理的 Promise 拒绝），页面停留在表单。（`src/views/publish/supplydemand/supplyDemandEdit.vue#L389-L390`, `src/utils/fullInput.js#L88-L104`, `src/api/cos.js#L218-L241`）
- **边界/异常**：pageType === 2（项目合作复用本页；本路由 /new/supplyDemandEdit 不传 pageType，恒为默认值 1，该分支仅经 /new/projectEdit -> projectEdit.vue 以 pageType=2 渲染时生效） → 「供求类型」下拉隐藏，editInfo 首行强制 this.type = 2，分类树改走 supplyTagList 而非 getSupplyTagTree；标题/正文 label 与 placeholder 变为「项目名称」「项目详情」。在本页路由下上述分支不可达。（`src/views/publish/supplydemand/supplyDemandEdit.vue#L341-L341`, `src/views/publish/supplydemand/supplyDemandEdit.vue#L15-L30`）
- **边界/异常**：分类树中存在 childTags 长度为 0 的节点 → deepDeleteEmptyChildTags 递归删除该 childTags 字段，避免级联出现无内容的空子节点。（`src/views/publish/supplydemand/supplyDemandEdit.vue#L286-L296`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：「发布人」chose-member-user（5 个内部接口）与「选择图片」choose-pic（6 个内部接口）的搜索、相册分页与上传细节在共享组件内部实现，未展开在本页入口切片内，故其候选数据来源与失败分支不可见。（`src/views/publish/supplydemand/supplyDemandEdit.vue#L9-L13`, `src/views/publish/supplydemand/supplyDemandEdit.vue#L129-L130`）
- **[runtime_dependent]**（`refId=None`）：正文 content 的转换委托给 @/utils/fullInput 的 fullTask.getHtmlStr（详情回填）与 fullTask.setCosUrl（提交前处理），涉及富文本 HTML 解析与图片 COS 上传，内部行为随正文图片数量与格式在运行时变化。（`src/views/publish/supplydemand/supplyDemandEdit.vue#L324-L324`, `src/views/publish/supplydemand/supplyDemandEdit.vue#L389-L389`）
