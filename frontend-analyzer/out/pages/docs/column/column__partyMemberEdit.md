# `/column/partyMemberEdit` — 平台版块 > 党组成员

- **`pageId`**：`column__partyMemberEdit` · **菜单域**：`column` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/column/partyCenter/partyMemberEdit.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2733-L2741`

## 一、页面概览

「党组成员」页（/column/partyMemberEdit，query.id 为党组成员 ID）是党建中心的党组成员新建与编辑页：左侧由 contentDetail 包裹「选择成员」（chose-member-user，按姓名/手机号搜索）、单位名称、党组职务、成员头像（上传后经 cropper-pic 裁剪）等表单项，右侧用 135Editor 富文本编辑简介。created 只在 query.id 非空时调用 /admin/partyMember/detail 回填详情；「保存」先用三条 if 做必填校验，再按有无 id 动态选择 partyMemberUpdate 或 partyMemberCreate 提交，成功后关闭页签返回上一页。

## 二、四层权限与入口约束

- **访问入口**：上游入口为党建中心「党组成员」Tab 内的 party-member 组件（第 98-104 行）：新增时 push /column/partyMemberEdit（不带 query），编辑时 push /column/partyMemberEdit 并携带 query.id=<党组成员ID>；已登录用户也可直接输入 URL 访问。
- **URL 参数**：id=党组成员 ID（读取 this.$route.query.id；为空或缺失表示新增态）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/column/partyMemberEdit`） · 静态隐藏：`True`
- 路由在静态路由表中声明了 meta.hidden: true 且未配置 meta.adminPerm；permission.js 第 42-44 行的 getAddRoute 在拿到后端 res.path 后会用 checkPathExistence 重算并覆盖 child.meta.hidden——后端下发 /column/partyMemberEdit 时该标记被置为 false（菜单显示），未下发时由重算结果置为隐藏。
- 父级「平台版块」分组的 meta.hidden 由其子路由汇总（任一子路由可见则父级不隐藏），因此本页对左侧导航的影响完全由后端菜单数据运行时决定，并不等于 URL 不可访问。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 whiteList（/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）内，进入前须通过登录态校验：缺少 shId / adminId / Authorization 时被重定向至 /login。
- 登录后 loadChamberRoutes 通过 router.addRoutes 全量注册动态路由；beforeEach 仅按登录态与 to.matched[].meta.adminPerm 拦截，本路由没有 adminPerm，因此后端菜单路径只影响左侧菜单显隐，不会阻断本页的 URL 直达访问。

### 2.3 页内控件门控（`uiElementGuards`）
- 「选择成员:」以 <chose-member-user ref="choseMemberUser" :selected-user-id="choseUserId" chose-type="user" placeholder="姓名，手机号搜索" @change="handleChange"> 渲染。
- 「单位名称:」输入框 :disabled="true" 恒定只读，值由所选成员回写或详情接口返回的 companyName 提供。
- 「党组职务:」输入 maxlength="20"、placeholder「请输入党组职务」；「成员头像:」仅在 thumbImg 非空时以 v-if="thumbImg" 显示 80x40 缩略图，旁边是 el-upload 的「上传头像」按钮（未设置 accept 与 before-upload）。
- contentDetail 以 :h="initialFrameHeight" 包裹左侧表单，135Editor 以 :config-height="initialFrameHeight - 82" 撑满右侧，initialFrameHeight 由 window.innerHeight - 172 计算。
- 底栏「保存」按钮 :loading="isLoading"，「返 回」始终可用；两者均为 round type="primary" 文本按钮。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 3 处前端调用点全部命中后端契约（共 3 条路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 调用 setUeditorConfig() 计算 initialFrameHeight = window.innerHeight - 172（供 contentDetail 的 :h 与 135Editor 的 :config-height 使用），并读取 this.$route.query.id 存入局部变量 partyMemberId。；结果：表单与编辑器按当前窗口高度铺满；随后按 id 是否为空决定是否进入编辑态。 （证据：`src/views/column/partyCenter/partyMemberEdit.vue#L114-L117`, `src/views/column/partyCenter/partyMemberEdit.vue#L126-L128`）
2. **[created]** 条件：仅在 `this.$route.query.id || ''` 为真（编辑态）时 → 把 disabled 置为 true、partyMemberId 记为 query.id，并调用 getDetail() 请求 partyMemberDetail({id: this.partyMemberId})；errno !== 0 时只 warning(res.errmsg) 并返回，成功时回填 userId、username、companyName、partyJob、thumbImg，choseUserId 同步为 userId，briefIntroduction 则等 `await fullTask.getHtmlStr(res.briefIntroduction)` 串行转换完成后才赋值，最后 value = this.username。（覆盖 `callId`: column__partyMemberEdit__c001__partyMemberDetail）；结果：编辑态回填成员、单位名称、党组职务、头像与富文本简介（详情 HTML 先由 fullTask 还原为编辑器可识别的结构）；新增态（无 query.id）不发包，表单保持空白。 （证据：`src/views/column/partyCenter/partyMemberEdit.vue#L118-L122`, `src/views/column/partyCenter/partyMemberEdit.vue#L142-L158`）

## 四、用户核心交互流

### 搜索并选择党组成员（`flow_select_member`）
- **触发入口**：`姓名，手机号搜索` / `@change="handleChange"`（`src/views/column/partyCenter/partyMemberEdit.vue#L10-L12`）
- **前置条件**：chose-member-user 内部按姓名或手机号检索会员后选中一条记录，再向父组件抛出 change 事件
  1. 条件：无条件 → handleChange(value) 先清空 this.briefIntroduction，再用 value.userId / value.companyName / value.username 分别赋值 this.userId、this.companyName、this.username（缺失时 userId、companyName 兜底为空串）。 → 结果：「单位名称」只读框显示所选成员的单位，「保存」时提交的 userId / username / companyName 均随之更新；富文本简介被清空以免与新成员信息混淆。 （`src/views/column/partyCenter/partyMemberEdit.vue#L161-L167`, `src/views/column/partyCenter/partyMemberEdit.vue#L15-L17`）

### 上传并裁剪成员头像（`flow_upload_avatar`）
- **触发入口**：`上传头像` / `el-upload :http-request="httpRequestCos" :on-success="uploadSuccess"`（`src/views/column/partyCenter/partyMemberEdit.vue#L37-L40`）
- **前置条件**：el-upload 未设置 accept 与 :before-upload，本地不做文件类型/大小校验
  1. 条件：无条件 → httpRequestCos({file, onSuccess}) 调用 cosUploadFileObj({filePath: file, typeName: 'partyCenter', type: 'member', tmp: true})，成功后执行 onSuccess(res)，由 el-upload 的 on-success 钩子把结果交给 uploadSuccess。 → 结果：头像原图先上传到 COS 的 partyCenter/member 临时目录（tmp: true），拿到临时地址后进入裁剪环节。 （`src/views/column/partyCenter/partyMemberEdit.vue#L196-L205`）
  2. 条件：仅在 res 非空时 → uploadSuccess(res) 先 `if (!res) return`，随后把 cropperObj.vis 置 true、cropperObj.img 置为 res，打开 cropper-pic 裁剪弹窗（:type="{ large: 'party', small: 'member' }")。 → 结果：裁剪弹窗展示刚上传的原图，用户可框选大小图区域。 （`src/views/column/partyCenter/partyMemberEdit.vue#L207-L211`, `src/views/column/partyCenter/partyMemberEdit.vue#L60-L61`）
  3. 条件：仅在裁剪弹窗确认并生成快照后 → cropper-pic 抛出 optSnapshot 事件，optSnapshot(url) 把裁剪结果地址写入 this.thumbImg。 → 结果：「成员头像:」区域按 v-if="thumbImg" 显示裁剪后的缩略图，保存时作为 thumbImg 提交。 （`src/views/column/partyCenter/partyMemberEdit.vue#L213-L215`, `src/views/column/partyCenter/partyMemberEdit.vue#L24-L35`）

### 向简介富文本插入模板或图片（`flow_insert_media`）
- **触发入口**：`contentDetail 的模板 / 图片插入确认` / `@confirmTemp="confirmTemp" / @confirmImg="confirmImg"`（`src/views/column/partyCenter/partyMemberEdit.vue#L5-L6`）
- **前置条件**：contentDetail 子组件已挂载，用户在其面板内选中模板或图片并确认
  1. 条件：无条件 → confirmTemp(html, usage)：当 usage * 1 === 1 时用 html 覆盖 this.briefIntroduction，否则把 html 追加到 this.briefIntroduction 末尾。 → 结果：135Editor 因 v-model="briefIntroduction" 同步刷新，模板内容按「替换整篇」或「追加」两种语义写入简介。 （`src/views/column/partyCenter/partyMemberEdit.vue#L130-L136`, `src/views/column/partyCenter/partyMemberEdit.vue#L48`）
  2. 条件：无条件 → confirmImg(imgNode) 把选中图片的 HTML 片段直接追加到 this.briefIntroduction 末尾。 → 结果：图片插入到简介正文末尾，编辑器内容随之更新。 （`src/views/column/partyCenter/partyMemberEdit.vue#L138-L140`）

### 保存党组成员信息（`flow_save_member`）
- **触发入口**：`保存` / `@click="save()"`（`src/views/column/partyCenter/partyMemberEdit.vue#L53`）
- **前置条件**：模板没有 el-form rules，全部校验写在 save() 内；按钮 :loading="isLoading"，但 isLoading 在 data 中只有初值 false、全页没有任何赋值，提交过程中按钮不会出现 loading 态
  1. 条件：仅在 userId / partyJob / thumbImg 任一为空时拦截 → save() 依次执行三条判空：`if (!this.userId) return this.$message.warning("请选择成员，再进行操作！")`、`if (!this.partyJob) return this.$message.warning("请输入该成员的党组职务！")`、`if (!this.thumbImg) return this.$message.warning("请上传该成员的头像！")`，命中即 return。 → 结果：缺项时只弹 warning，不发起任何写请求。 （`src/views/column/partyCenter/partyMemberEdit.vue#L170-L174`）
  2. 条件：仅在上一确定性校验全部通过后 → 组装 params {shId: this.$getShId(), userId, username, companyName, partyJob, thumbImg, briefIntroduction}；`if (this.partyMemberId) params.id = this.partyMemberId`；`let api = params.id ? partyMemberUpdate : partyMemberCreate` 动态选接口；随后 `params.briefIntroduction = await fullTask.setCosUrl(params.briefIntroduction)` 串行把简介里的临时图片转存为正式 COS 地址，再执行 api(params)。（`callId`: column__partyMemberEdit__c002__partyMemberCreate, column__partyMemberEdit__c003__partyMemberUpdate） → 结果：按 res.errno 用 success / warning 提示 res.errmsg；errno === 0 时立即调用 returnBack() 返回上一页（编辑态带 id 走更新、新增态无 id 走创建）。 （`src/views/column/partyCenter/partyMemberEdit.vue#L175-L193`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返 回` / `@click="returnBack()"`（`src/views/column/partyCenter/partyMemberEdit.vue#L54`）
- **前置条件**：按钮常驻可见，无守卫；保存成功后也会自动走同一路径
  1. 条件：无条件 → returnBack() 先调用全局注入的 this.$closeTagView() 关闭当前页签，再执行 this.$router.go(-1) 返回上一页（列表页）。 → 结果：关闭本编辑页签并回退到党建中心列表，不保留未保存的表单内容。 （`src/views/column/partyCenter/partyMemberEdit.vue#L217-L220`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `column__partyMemberEdit__c001__partyMemberDetail` | 初始化/加载 | `GET /admin/partyMember/detail` | `c628e67204d6449b2c377786ee11038ddc4428e4e507820d52a4c0b6550891d3` | - | `src/views/column/partyCenter/partyMemberEdit.vue#L143-L145` |
| `column__partyMemberEdit__c002__partyMemberCreate` | 保存 | `POST /admin/partyMember/create` | `13b97c745a164efdfb9f0eeff3cc3dbb9810248c4513af074a88c86496e6afce` | else of if (params.id) | `src/views/column/partyCenter/partyMemberEdit.vue#L190` |
| `column__partyMemberEdit__c003__partyMemberUpdate` | 保存 | `POST /admin/partyMember/update` | `e453cfe839cd33e84b2caa150371fadb74b1bb5249ffd8c6d821808ed188405b` | if (params.id) | `src/views/column/partyCenter/partyMemberEdit.vue#L190` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `column__partyMemberEdit__c001__partyMemberDetail` | `data.userId` | `userId` | 是 | - | `src/views/column/partyCenter/partyMemberEdit.vue#L148` |
| `column__partyMemberEdit__c001__partyMemberDetail` | `data.userId` | `userId` | 是 | - | `src/views/column/partyCenter/partyMemberEdit.vue#L149` |
| `column__partyMemberEdit__c001__partyMemberDetail` | `data.username` | `username` | 是 | - | `src/views/column/partyCenter/partyMemberEdit.vue#L150` |
| `column__partyMemberEdit__c001__partyMemberDetail` | `data.companyName` | `companyName` | 是 | - | `src/views/column/partyCenter/partyMemberEdit.vue#L151` |
| `column__partyMemberEdit__c001__partyMemberDetail` | `data.partyJob` | `partyJob` | 是 | - | `src/views/column/partyCenter/partyMemberEdit.vue#L152` |
| `column__partyMemberEdit__c001__partyMemberDetail` | `data.thumbImg` | `thumbImg` | 是 | - | `src/views/column/partyCenter/partyMemberEdit.vue#L153` |
| `column__partyMemberEdit__c001__partyMemberDetail` | `data.briefIntroduction` | `briefIntroduction` | 是 | - | `src/views/column/partyCenter/partyMemberEdit.vue#L154` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__contentDetail__index`（`src/components/contentDetail/index.vue`，确定性：`conditional`）
  - `comp__components__util__choseMemberUser`（`src/components/util/choseMemberUser.vue`，确定性：`conditional`）
  - `comp__components__135Editor`（`src/components/135Editor.vue`，确定性：`confirmed`）
  - `comp__components__cropperPic__cropperPic`（`src/components/cropperPic/cropperPic.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/column/partyCenter/partyMemberEdit.vue#L219`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__contentDetail__index`：contentDetail 作为左侧表单容器（:h=initialFrameHeight），并向本页抛出 confirmImg / confirmTemp 事件，用于把图片或模板插入简介正文。（`src/views/column/partyCenter/partyMemberEdit.vue#L5-L6`, `src/views/column/partyCenter/partyMemberEdit.vue#L45`）
- **[shared_component_open]** `comp__components__util__choseMemberUser`：成员选择器（chose-type="user"）承载姓名/手机号检索选人，选中后通过 @change 回写 userId / username / companyName，并以 :selected-user-id 回显已选成员。（`src/views/column/partyCenter/partyMemberEdit.vue#L10-L12`）
- **[shared_component_open]** `comp__components__135Editor`：135Editor 以 v-model="briefIntroduction" 双向绑定富文本简介，高度取 initialFrameHeight - 82。（`src/views/column/partyCenter/partyMemberEdit.vue#L47-L49`）
- **[shared_component_open]** `comp__components__cropperPic__cropperPic`：cropper-pic 接收 cropperObj（vis/img）与 :type="{ large: 'party', small: 'member' }"，裁剪完成后通过 @optSnapshot 回传最终图片地址赋给 thumbImg。（`src/views/column/partyCenter/partyMemberEdit.vue#L60-L61`）
- **[file_upload_cos]** `src/api/cos.js#cosUploadFileObj`：成员头像经 httpRequestCos → cosUploadFileObj({filePath, typeName: 'partyCenter', type: 'member', tmp: true}) 上传到 COS 临时目录，再由裁剪快照生成正式地址。（`src/views/column/partyCenter/partyMemberEdit.vue#L196-L205`, `src/views/column/partyCenter/partyMemberEdit.vue#L67`）
- **[route_navigation]** `返回上一页（this.$router.go(-1)）`：returnBack() 先 $closeTagView() 关闭页签再 $router.go(-1) 回退；「返 回」按钮与保存成功（res.errno === 0）都走此路径。（`src/views/column/partyCenter/partyMemberEdit.vue#L217-L220`, `src/views/column/partyCenter/partyMemberEdit.vue#L190-L193`）

- **边界/异常**：save() 时 userId / partyJob / thumbImg 任一为空 → 分别 warning「请选择成员，再进行操作！」「请输入该成员的党组职务！」「请上传该成员的头像！」并 return，不发起创建/更新请求。（`src/views/column/partyCenter/partyMemberEdit.vue#L170-L174`）
- **边界/异常**：URL 未携带 query.id（新增态） → created 中 `if (partyMemberId)` 不成立，既不置 disabled 也不调用 getDetail，partyMemberId 保持空串；保存时 `let api = params.id ? partyMemberUpdate : partyMemberCreate` 走 partyMemberCreate。（`src/views/column/partyCenter/partyMemberEdit.vue#L116-L122`, `src/views/column/partyCenter/partyMemberEdit.vue#L184-L186`）
- **边界/异常**：getDetail 返回 errno !== 0 → 只 warning(res.errmsg) 并 return，成员、单位名称、党组职务、头像、简介全部保持空白，不进入半回填状态。（`src/views/column/partyCenter/partyMemberEdit.vue#L145-L147`）
- **边界/异常**：上传完成但 uploadSuccess 收到空值 → `if (!res) return` 直接返回，不打开裁剪弹窗，thumbImg 保持不变。（`src/views/column/partyCenter/partyMemberEdit.vue#L207-L211`）
- **边界/异常**：el-upload 未配置 accept 与 :before-upload → 本页不做本地文件类型/大小校验，任意文件都会进入 cosUploadFileObj 上传流程，格式限制只能依赖裁剪环节与后端校验。（`src/views/column/partyCenter/partyMemberEdit.vue#L37-L40`）
- **边界/异常**：data 中声明的 disabled 与 value 字段 → 编辑态 created 会把 disabled 置 true、getDetail 会把 value 置为 username，但模板中没有任何位置引用这两个字段（成员选择器用的是 choseUserId），属未绑定的无效状态。（`src/views/column/partyCenter/partyMemberEdit.vue#L92-L99`, `src/views/column/partyCenter/partyMemberEdit.vue#L119-L120`, `src/views/column/partyCenter/partyMemberEdit.vue#L156`）
- **边界/异常**：直接输入 URL 打开本页（浏览器无站内上一页历史） → 「返 回」以及保存成功后的 this.$router.go(-1) 没有可回退的历史记录，页面可能停留在原地。（`src/views/column/partyCenter/partyMemberEdit.vue#L217-L220`）
- **边界/异常**：详情或保存接口发生技术性失败（Promise reject，而非 errno 业务失败） → getDetail 与 save 都只有 .then 没有 .catch：提示由 axios 拦截器统一给出「后台不能连接…」，rejection 未被捕获；getDetail 失败时表单保持空白，save 失败时既不提示成功也不关闭页签。（`src/views/column/partyCenter/partyMemberEdit.vue#L142-L158`, `src/views/column/partyCenter/partyMemberEdit.vue#L190-L193`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：contentDetail（模板/图片插入与预览，2 个内部接口）、chose-member-user（选人搜索，5 个内部接口）、cropper-pic（裁剪并再次上传 COS）、135Editor（v-model 内容同步与编辑器内 COS 上传，无独立后端接口）的内部交互未在本页切片中展开。（`src/views/column/partyCenter/partyMemberEdit.vue#L5-L12`, `src/views/column/partyCenter/partyMemberEdit.vue#L48`, `src/views/column/partyCenter/partyMemberEdit.vue#L60-L61`）
- **[runtime_dependent]**（`refId=None`）：briefIntroduction 的富文本 ↔ COS 地址互转由 @/utils/fullInput 的 fullTask.getHtmlStr / fullTask.setCosUrl 完成；页面无 try/catch 兜底：getHtmlStr 内部下载失败会 catch 后返回空串，而 save() 中 await fullTask.setCosUrl 一旦 reject（COS 上传失败）即产生未捕获 rejection，api() 不会发出，也不会退化为提交原始 HTML。（`src/views/column/partyCenter/partyMemberEdit.vue#L154`, `src/views/column/partyCenter/partyMemberEdit.vue#L188`）
