# `/exhibition/exhibitionEdit` — 展会管理 > 展会编辑

- **`pageId`**：`exhibition__exhibitionEdit` · **菜单域**：`exhibition` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/exhibition/exhibitionEdit.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2462-L2469`

## 一、页面概览

「展会编辑」页（/exhibition/exhibitionEdit）位于「展会管理 -> 展会编辑」，同一个页面承担展会新增与编辑：带 query.id 进入时先拉详情回填，不带 id 时进入新增模式。左侧菜单显隐由后端 res.path 决定，进入须通过登录态校验。首屏 created 先以 await Promise.all 并发拉取参观申请问卷与展会活动下拉，再串行拉取展会详情，最后按是否存在分会拉取文章栏目树。页面由多个折叠面板组成：展会配置（名称/配图/起止时间）、展会介绍/我的咨询/云直播三个 135 富文本编辑器、参展报名（共享组件 sign-up-set）、参观申请、展会资讯栏目、以及可动态增删的展会活动分组；底部「保存并上线」「保存」「返 回」为三大出口，保存时先调用 sign-up-set 的 getSignUpData 校验报名配置，再把富文本转为 COS 地址后按 this.id 分发到 exhibitionUpdate / exhibitionCreate。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「展会管理 -> 展会编辑」进入 /exhibition/exhibitionEdit；业务上主要由「展会列表」（exhibition__exhibitionList）的「添加展会」（不带 query.id）与行内「编辑」（带 query.id）跳转进入。
- **URL 参数**：id=展会 ID（created 中 let {id} = this.$route.query 后赋值 this.id = id || ''；为空即新增模式，非空即编辑模式）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/exhibition/exhibitionEdit`） · 静态隐藏：`False`
- 路由静态未隐藏（staticHidden: false），也未声明 meta.adminPerm；运行时由 permission.js 第 42–44 行的 getAddRoute 按后端返回的 res.path 重算 child.meta.hidden：后端菜单下发 /exhibition/exhibitionEdit 时左侧导航显示，未下发时隐藏
- 该 hidden 只作用于左侧导航渲染，不影响动态路由注册结果，也不影响通过 URL 直达

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 第 135 行 whiteList 名单内且 requiresLogin 为 true：getShId/getAdminId/getAuthorization 任一缺失时由 beforeEach 重定向至 /login
- 登录后动态路由由 loadChamberRoutes 全量 addRoutes 注册；beforeEach 只按登录态与 to.matched[].meta.adminPerm 判定（本路由无 adminPerm），不以 res.path 作为 URL 直达的准入条件

### 2.3 页内控件门控（`uiElementGuards`）
- 「保存」按钮仅在 v-if="publishStatus === 0" 时渲染（已上线展会不再显示该按钮）；「保存并上线」与「返 回」无守卫，始终渲染
- 「保存并上线」「保存」均带 v-prevent-re-click 全局指令防重复点击（src/common/vueUtils.js 中基于 setTimeout 的重复点击拦截）
- 三个 135 富文本编辑器 Editor 仅在对应折叠项展开时渲染：展会介绍 v-if="activeNameStr === '2'"、我的咨询 v-if="activeNameStr === '3'"、云直播 v-if="activeNameStr === '8'"；activeNameStr 初值为 ''，故首屏三个富文本均不挂载
- 折叠面板初始展开项由 activeNames（初值 ['1','4','5']）控制：展会配置、参展报名、参观申请默认展开，展会资讯(6)与展会活动(7)默认收起
- 展会配图、分组配图均用 el-image v-if="thumbImg" / v-if="item.thumbImg" 仅在已有图片时展示预览
- 「去设置」为声明式 router-link（无 @click 处理器）：参观申请处的 router-link to="/activitySet/collectInfoList"、展会活动处的 router-link to="/activitySet/ChamberActivity"

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：7 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 7 处前端调用点全部命中后端契约（共 7 条路由，属跨 2 个后端服务：`xhy-api`（5 条）、`xhy-info-service`（2 条）），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → async created 首先从路由取参：let {id} = this.$route.query 并执行 this.id = id || ''，据此确定当前是编辑模式还是新增模式（此步骤不发包）。；结果：this.id 为空字符串表示新增，非空表示编辑；后续 getDetail 与提交接口分支均依赖该值。 （证据：`src/views/exhibition/exhibitionEdit.vue#L197-L200`）
2. **[created]** 条件：无条件 → await Promise.all([this.questionList(), this.getActivityList()])：两个请求在同一个 Promise.all 中按数组顺序同步发起、相互之间无 await 阻塞、异步并发完成。questionList 以 shId、page: 1、limit: 1000、publishStatus: 1、type: 4 拉取已发布的参观申请问卷；getActivityList 以 shId 拉取可关联的展会活动下拉。（覆盖 `callId`: exhibition__exhibitionEdit__c004__questionList, exhibition__exhibitionEdit__c005__iconActivityList）；结果：errno === 0 时分别写入 this.qListCollect（供「参观申请」下拉）与 this.activityList（供各分组的「展会活动」多选）；两个方法各自 try/catch，任一接口异常只 console.error 不抛出，Promise.all 仍正常 resolve，不阻断后续 created 流程。 （证据：`src/views/exhibition/exhibitionEdit.vue#L201`, `src/views/exhibition/exhibitionEdit.vue#L276-L291`, `src/views/exhibition/exhibitionEdit.vue#L293-L304`）
3. **[created]** 条件：仅在 this.id 非空时发请求（getDetail 首行 if (!this.id) return） → await this.getDetail()：以 {id: this.id} 查询展会详情；随后依次 await fullTask.getHtmlStr 把 description、chatPage、livePage 三个 COS 富文本地址还原为 HTML 字符串，最后 for...in 遍历响应字段，用 Object.hasOwn(this, key) 过滤后逐项回填 form 字段。（覆盖 `callId`: exhibition__exhibitionEdit__c001__exhibitionDetail）；结果：errno === 0 时页面回填 title/thumbImg/startTime/endTime/description/infoQuestionId/chatPage/livePage/publishStatus 等字段，并以 res.activityDtos?.length ? res.activityDtos : this.activityDtos 决定活动分组（无分组时保留一个空分组）；errno !== 0 时仅 $message.warning(res.errmsg)，表单保持初始值。 （证据：`src/views/exhibition/exhibitionEdit.vue#L202`, `src/views/exhibition/exhibitionEdit.vue#L208-L221`, `src/utils/fullInput.js#L57-L68`）
4. **[created]** 条件：在 created 中 await this.getDetail() 未抛出 rejection 之后执行（getListCategory 内部按 this.branchIdMixin 二选一） → await this.getListCategory()：当 this.branchIdMixin 为真（mixin 中 branchIdMixin = getLocal('branchId') * 1）时以 {shId, branchId} 请求 branchCategory，否则以 {shId} 请求 newsCategoryList；二者互斥，同一时刻只会发出其中一个（顺序在创建请求处显式判断，非并发）。（覆盖 `callId`: exhibition__exhibitionEdit__c002__branchCategory, exhibition__exhibitionEdit__c003__newsCategoryList）；结果：errno === 0 时把 res.data 写入 this.categoryOptions 作为「选择文章栏目」级联器数据源，再把 this.articleCategory 按每 2 个字符截断并 Number 化后逐级推入 this.categorySnOptions 完成回显；errno !== 0 时仅 $message.warning(res.errmsg)，级联器为空。 （证据：`src/views/exhibition/exhibitionEdit.vue#L204`, `src/views/exhibition/exhibitionEdit.vue#L224-L236`, `src/common/mixin.js#L25`）

## 四、用户核心交互流

### 保存展会（保存 / 保存并上线）（`flow_save_exhibition`）
- **触发入口**：`「保存并上线」与「保存」按钮` / `@click="confirmUpdate(1)" / @click="confirmUpdate(0)"（「保存」另有 v-if="publishStatus === 0"）`（`src/views/exhibition/exhibitionEdit.vue#L140-L141`）
- **前置条件**：已填写展会名称（否则提示「请输入展会名称！」）；已上传展会配图（否则提示「请上传展会配图！」）；已选择参观申请（否则提示「请选择参观申请！」）；至少存在一个展会活动分组，且每个分组都填了分组标题并选了展会活动；sign-up-set 的报名配置校验通过（积分/人数限制合法），否则 getSignUpData 返回 -1；按钮带 v-prevent-re-click，短时间内重复点击只生效一次
  1. 条件：无条件（按顺序短路，命中即 return） → confirmUpdate(publishStatus) 依次校验：!this.title、!this.thumbImg、!this.infoQuestionId、!this.activityDtos.length，再逐组校验 !item?.title 与 !item?.activityIds?.length，任一不满足即 $message.warning 对应文案并中断。 → 结果：校验不通过时提示并停留当前页，不发提交请求；全部通过后进入参数组装。 （`src/views/exhibition/exhibitionEdit.vue#L306-L317`）
  2. 条件：无条件 → 组装 params（shId、title、thumbImg、startTime、endTime、description、infoQuestionId、activityDtos、publishStatus、chatPage、livePage、articleCategory），随后取报名配置：let signUpRes = this.$refs.signUp?.getSignUpData() || -1，若为 -1 则直接 return（不提示，组件内部已提示）。 → 结果：报名配置合法时拿到 {signUpInfo, feeList} 并写入 params.signUpInfo；非法时静默中断保存。 （`src/views/exhibition/exhibitionEdit.vue#L319-L337`, `src/components/xhySignUp/signUpSet.vue#L114-L134`）
  3. 条件：无条件（按 this.id 二选一注入） → 新增模式（!this.id）把 feeList 放入 params；编辑模式把 id 放入 params。随后以 let api = this.id ? exhibitionUpdate : exhibitionCreate 选择提交接口。 → 结果：确定本次是更新既有展会还是创建新展会，并决定是否携带费用列表。 （`src/views/exhibition/exhibitionEdit.vue#L338-L341`）
  4. 条件：无条件（三个字段串行 await） → 依次 await fullTask.setCosUrl(params.description, 'description')、setCosUrl(params.chatPage, 'chatPage')、setCosUrl(params.livePage, 'livePage')，把富文本 HTML 上传为 COS 文本文件并换取访问地址（内容未变化且已有旧 COS 地址时直接复用）。 → 结果：params 中三个富文本字段被替换为 COS 地址后再提交，避免把整段 HTML 塞进接口体。 （`src/views/exhibition/exhibitionEdit.vue#L343-L345`, `src/utils/fullInput.js#L88-L104`）
  5. 条件：无条件 → await api(params) 提交展会（编辑模式 POST 更新、新增模式 POST 创建），并按 res.errno 输出 success / warning 级 $message(res.errmsg)；若 res.errno !== 0 立即 return。（`callId`: exhibition__exhibitionEdit__c006__exhibitionCreate, exhibition__exhibitionEdit__c007__exhibitionUpdate） → 结果：成功时继续保存支付方式设置并返回；失败时停留在编辑页便于用户修正后重试。 （`src/views/exhibition/exhibitionEdit.vue#L347-L349`）
  6. 条件：仅在提交成功时 → 调用 this.$refs.signUp?.savePaySetting(res?.data || params.id || '') 用展会 ID 保存支付方式设置，随后 this.returnBack() 关闭当前页签并 $router.go(-1) 返回列表。 → 结果：支付设置随展会 ID 落库，页面返回上一页（通常是展会列表）并可看到新增/更新后的数据。 （`src/views/exhibition/exhibitionEdit.vue#L352-L353`, `src/components/xhySignUp/signUpSet.vue#L135-L137`, `src/common/mixin.js#L423-L426`）

### 上传展会配图与分组配图（COS）（`flow_upload_images`）
- **触发入口**：`「上传图片」按钮（展会配图 / 各分组配图）` / `el-upload :http-request="httpRequestCos"（展会配图 :on-success="res => uploadImg(res, 'thumbImg')"；分组配图 :on-success="res => uploadImg(res, 'groupThumbImg', index)" 且 :before-upload="beforeUploadMixin"）`（`src/views/exhibition/exhibitionEdit.vue#L13-L16`, `src/views/exhibition/exhibitionEdit.vue#L111-L116`）
- **前置条件**：分组配图上传带 before-upload 校验：格式须在 acceptImgMixin（image/gif,image/jpeg,image/png,image/jpg,image/bmp）内、单张不超过 20M，否则提示并阻止上传；展会配图上传未绑定 before-upload，无格式与大小前置校验
  1. 条件：无条件 → httpRequestCos({file, onSuccess}, Tmp) 调用 cosUploadFileObj({filePath: file, typeName: 'exhibition', type: 'info', tmp: Tmp || false}) 把文件直传 COS，成功后回调 onSuccess(res)。 → 结果：拿到 COS 文件地址并触发 el-upload 的 on-success。 （`src/views/exhibition/exhibitionEdit.vue#L245-L254`）
  2. 条件：仅在 on-success 回调时 → uploadImg(res, key, index)：展会配图走 this[key] = res 写入 this.thumbImg；分组配图走 this.$set(this.activityDtos[index], 'thumbImg', res) 写入对应分组。 → 结果：配图立即回显（el-image 随之出现），并在保存时随 params.thumbImg / params.activityDtos 一并提交。 （`src/views/exhibition/exhibitionEdit.vue#L267-L274`）

### 添加 / 删除展会活动分组（`flow_manage_activity_group`）
- **触发入口**：`「添加分组」与分组内的「删除组」` / `@click="addActivity" / @click="delActivity(index)"`（`src/views/exhibition/exhibitionEdit.vue#L134`, `src/views/exhibition/exhibitionEdit.vue#L95`, `src/views/exhibition/exhibitionEdit.vue#L118`）
- **前置条件**：activityDtos 始终以数组形式渲染（v-for="(item, index) in activityDtos"），默认含 1 个空分组；删除组无二次确认
  1. 条件：无条件 → addActivity() 向 this.activityDtos push 一个 {title: '', activityIds: []} 空分组。 → 结果：页面新增一组「分组标题 / 分组配图 / 展会活动」表单项，供继续填写。 （`src/views/exhibition/exhibitionEdit.vue#L256-L261`）
  2. 条件：无条件 → delActivity(index) 直接 this.activityDtos.splice(index, 1) 移除该分组（标题处与配图处两个「删除组」共用同一方法）。 → 结果：分组被立即移除；若删空则保存时被 confirmUpdate 的 !this.activityDtos.length 校验拦截。 （`src/views/exhibition/exhibitionEdit.vue#L263-L265`, `src/views/exhibition/exhibitionEdit.vue#L312`）

### 选择展会资讯文章栏目（`flow_change_article_category`）
- **触发入口**：`「选择文章栏目」级联选择器（placeholder：请选择栏目,默认全部）` / `@change="handleChange"`（`src/views/exhibition/exhibitionEdit.vue#L82-L86`）
- **前置条件**：级联器数据源 this.categoryOptions 由 created 的 getListCategory 填充（:props 映射 value=categorySn / label=categoryName / children=list）
  1. 条件：无条件 → handleChange(val) 取所选路径的最后一级 this.articleCategory = val?.at(-1) || ''（清空时为 ''）。 → 结果：articleCategory 随选择更新并在保存时随 params.articleCategory 提交，用于决定展会资讯默认栏目。 （`src/views/exhibition/exhibitionEdit.vue#L239-L241`, `src/views/exhibition/exhibitionEdit.vue#L331`）

### 前往参观申请 / 展会活动的设置页（声明式跳转）（`flow_go_to_settings`）
- **触发入口**：`参观申请与展会活动处的「去设置」链接` / `router-link to="/activitySet/collectInfoList" / router-link to="/activitySet/ChamberActivity"（无 @click 处理器）`（`src/views/exhibition/exhibitionEdit.vue#L72-L74`, `src/views/exhibition/exhibitionEdit.vue#L128-L130`）
- **前置条件**：「去设置」为 el-link 包裹的 router-link，始终可点击（无权限或状态守卫）
  1. 条件：无条件 → 点击参观申请旁的「去设置」跳转 /activitySet/collectInfoList（activitySet__collectInfoList），去配置可被展会关联的信息收集问卷。 → 结果：离开编辑页进入信息收集列表页；未保存的表单内容会因 keepAlive=false 丢失。 （`src/views/exhibition/exhibitionEdit.vue#L72-L74`）
  2. 条件：无条件 → 点击展会活动旁的「去设置」跳转 /activitySet/ChamberActivity（activitySet__ChamberActivity），去创建/维护可关联的展会活动。 → 结果：离开编辑页进入商会活动列表页。 （`src/views/exhibition/exhibitionEdit.vue#L128-L130`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返 回` / `@click="returnBack"`（`src/views/exhibition/exhibitionEdit.vue#L142`）
- **前置条件**：无守卫，始终可点击；返回不保存未提交的表单内容
  1. 条件：无条件 → 调用 mixin 的 returnBack()：先 this.$closeTagView() 移除当前页签并标记需刷新，再 this.$router.go(-1) 回退上一页。 → 结果：页签被关闭、浏览器历史回退一页（保存成功后也复用该方法返回）。 （`src/common/mixin.js#L423-L426`, `src/common/index.js#L250-L260`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `exhibition__exhibitionEdit__c001__exhibitionDetail` | 初始化/加载 | `GET /admin/exhibition/detail` | `3c1fa7665536a149a9a8d719a0cacb2530cc11cfbe6399126067f32f33d4d637` | if (!this.id) return; | `src/views/exhibition/exhibitionEdit.vue#L210` |
| `exhibition__exhibitionEdit__c002__branchCategory` | getListCategory | `GET /admin/infoApp/category/branchCategory` | `34b39851b6b9a93d98dc55f5de72082e7f11a128af675812fecf26df43acdd4d` | if (this.branchIdMixin) | `src/views/exhibition/exhibitionEdit.vue#L226` |
| `exhibition__exhibitionEdit__c003__newsCategoryList` | getListCategory | `GET /admin/infoApp/category/categoryList` | `ccf783395dc51fb1808de0d85041086b85fe6b8c15f8f66695d149002b4ee1a4` | else of if (this.branchIdMixin) | `src/views/exhibition/exhibitionEdit.vue#L227` |
| `exhibition__exhibitionEdit__c004__questionList` | questionList | `GET /admin/questionnaire/questionnaireList` | `382f333a5b3255a52f0bb4ab91334dcdb5c85ad2cbfdf8769318d72dd76b22af` | - | `src/views/exhibition/exhibitionEdit.vue#L278-L284` |
| `exhibition__exhibitionEdit__c005__iconActivityList` | getActivityList | `GET /admin/homeIcon/activityList` | `8ab5263c2ee0fdddbc57463fdecff17331e05add59ce6c1661a0097b498493ec` | - | `src/views/exhibition/exhibitionEdit.vue#L295-L297` |
| `exhibition__exhibitionEdit__c006__exhibitionCreate` | 保存并上线 | `POST /admin/exhibition/create` | `4cb740ff2d5a190d5362a4f7eb7817f7d2a6728d29ca80ab210360491a8470fe` | else of if (this.id) | `src/views/exhibition/exhibitionEdit.vue#L347` |
| `exhibition__exhibitionEdit__c007__exhibitionUpdate` | 保存并上线 | `POST /admin/exhibition/update` | `c29a41ae770efc327df412c331904619f0d05a0e15c41715f5f4323519484c02` | if (this.id) | `src/views/exhibition/exhibitionEdit.vue#L347` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `exhibition__exhibitionEdit__c001__exhibitionDetail` | `data.description` | `description` | 是 | - | `src/views/exhibition/exhibitionEdit.vue#L213` |
| `exhibition__exhibitionEdit__c001__exhibitionDetail` | `data.chatPage` | `chatPage` | 是 | - | `src/views/exhibition/exhibitionEdit.vue#L214` |
| `exhibition__exhibitionEdit__c001__exhibitionDetail` | `data.livePage` | `livePage` | 是 | - | `src/views/exhibition/exhibitionEdit.vue#L215` |
| `exhibition__exhibitionEdit__c001__exhibitionDetail` | `data.activityDtos.length` | `activityDtos.length` | 是 | - | `src/views/exhibition/exhibitionEdit.vue#L220` |
| `exhibition__exhibitionEdit__c001__exhibitionDetail` | `data.activityDtos` | `activityDtos` | 是 | - | `src/views/exhibition/exhibitionEdit.vue#L220` |
| `exhibition__exhibitionEdit__c004__questionList` | `data.list` | `list` | 是 | - | `src/views/exhibition/exhibitionEdit.vue#L287` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__135Editor`（`src/components/135Editor.vue`，确定性：`conditional`）
  - `comp__components__xhySignUp__signUpSet`（`src/components/xhySignUp/signUpSet.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `router_link` → `activitySet__collectInfoList`（参数：无，`src/views/exhibition/exhibitionEdit.vue#L72-L74`）
  - `router_link` → `activitySet__ChamberActivity`（参数：无，`src/views/exhibition/exhibitionEdit.vue#L128-L130`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__135Editor`：展会介绍、我的咨询、云直播三处均挂载共享 135 富文本编辑器 Editor（:config-height="693" 且 v-model 分别绑定 description / chatPage / livePage），仅在对应折叠项展开（activeNameStr === '2' / '3' / '8'）时渲染；编辑器内部含图片选择与 COS 上传能力。（`src/views/exhibition/exhibitionEdit.vue#L34-L56`, `src/components/135Editor.vue#L1-L23`）
- **[shared_component_open]** `comp__components__xhySignUp__signUpSet`：「参展报名」折叠项挂载共享组件 sign-up-set（:subject-type="4"、:subject-id="id"）；其 created 在 subjectId 非空时请求 /admin/signUp/signInfo 报名信息（src/api/signUp.js#getSignUpInfo），父组件在保存时调用其 getSignUpData() 取报名配置、savePaySetting(id) 保存支付方式。（`src/views/exhibition/exhibitionEdit.vue#L60-L64`, `src/components/xhySignUp/signUpSet.vue#L101-L146`, `src/api/signUp.js#L8-L10`）
- **[file_upload_cos]** `src/api/cos.js#cosUploadFileObj`：展会配图与各分组配图的 el-upload 均以 :http-request="httpRequestCos" 直传 COS（typeName: 'exhibition'、type: 'info'），不走后台中转。（`src/views/exhibition/exhibitionEdit.vue#L245-L254`, `src/views/exhibition/exhibitionEdit.vue#L13-L16`）
- **[file_upload_cos]** `src/api/cos.js#uploadRichTextContent`：保存时三个富文本字段经 fullTask.setCosUrl 上传为 COS 文本文件（uploadRichTextContent）后再提交地址，内容未变化时复用旧地址。（`src/views/exhibition/exhibitionEdit.vue#L343-L345`, `src/utils/fullInput.js#L88-L104`）
- **[api_mutation]** `src/api/exhibition.js#exhibitionUpdate / src/api/exhibition.js#exhibitionCreate（按 this.id 动态选择）`：保存时以 let api = this.id ? exhibitionUpdate : exhibitionCreate 动态选择提交接口：编辑模式下发 id 更新既有展会，新增模式下发 feeList 创建新展会；该动态分发未在页面契约 apiCalls 中拆成独立 callId。（`src/views/exhibition/exhibitionEdit.vue#L341-L347`）
- **[route_navigation]** `activitySet__collectInfoList (/activitySet/collectInfoList)`：参观申请旁的「去设置」为 router-link，声明式跳转到信息收集列表页配置问卷。（`src/views/exhibition/exhibitionEdit.vue#L72-L74`）
- **[route_navigation]** `activitySet__ChamberActivity (/activitySet/ChamberActivity)`：展会活动旁的「去设置」为 router-link，声明式跳转到商会活动列表页维护可关联活动。（`src/views/exhibition/exhibitionEdit.vue#L128-L130`）
- **[route_navigation]** `返回（$router.go(-1)，通常回到 exhibition__exhibitionList）`：「返 回」以及保存成功后的收尾都调用 mixin returnBack：$closeTagView() + $router.go(-1)。（`src/views/exhibition/exhibitionEdit.vue#L142`, `src/views/exhibition/exhibitionEdit.vue#L353`, `src/common/mixin.js#L423-L426`）
- **[vuex_write]** `Vuex:tagsView / SET_NEED_REFRESH`：returnBack 内部的 $closeTagView 会 commit('SET_NEED_REFRESH', true) 并 dispatch('delVisitedViews', view) 移除当前页签的 keep-alive 缓存。（`src/common/index.js#L250-L260`, `src/common/mixin.js#L423-L426`）

- **边界/异常**：保存时表单必填项缺失 → 按 confirmUpdate 中的顺序逐条短路提示：「请输入展会名称！」→「请上传展会配图！」→「请选择参观申请！」→「请选择展会活动！」→ 逐组「请输入分组标题！」/「请选择展会活动！」，命中即 return，不发提交请求。（`src/views/exhibition/exhibitionEdit.vue#L306-L317`）
- **边界/异常**：开始时间 / 结束时间未选择 → 对应两行必填校验被注释掉（if (!this.startTime) 与 if (!this.endTime) 均为注释），因此不选时间也能通过前端校验提交，startTime/endTime 以空字符串下发。（`src/views/exhibition/exhibitionEdit.vue#L309-L310`, `src/views/exhibition/exhibitionEdit.vue#L323-L324`）
- **边界/异常**：sign-up-set 的报名配置校验不通过（积分非正整数或人数限制非法） → getSignUpData() 内部已 $message.warning 提示并返回 -1，confirmUpdate 中 if (signUpRes === -1) return 静默中断，既不发提交也不额外提示。（`src/views/exhibition/exhibitionEdit.vue#L334-L335`, `src/components/xhySignUp/signUpSet.vue#L114-L124`）
- **边界/异常**：提交接口返回 res.errno !== 0 → 仅 $message.warning(res.errmsg) 后 return：不执行 savePaySetting、不调用 returnBack，停留在编辑页以便修正重试。（`src/views/exhibition/exhibitionEdit.vue#L347-L349`）
- **边界/异常**：新增模式（进入时无 query.id） → getDetail 首行 if (!this.id) return 不发详情请求；publishStatus 保持初值 0 因此「保存」按钮可见；sign-up-set 的 :subject-id 为空，组件内 getSignUpDetail 因 !this.subjectId 提前 return 不请求报名信息；提交走 exhibitionCreate 且不下发 id、改为下发 feeList。（`src/views/exhibition/exhibitionEdit.vue#L197-L200`, `src/views/exhibition/exhibitionEdit.vue#L209`, `src/views/exhibition/exhibitionEdit.vue#L338-L341`, `src/components/xhySignUp/signUpSet.vue#L139-L140`）
- **边界/异常**：编辑模式（带 query.id）且展会已上线（publishStatus !== 0） → 详情回填后「保存」按钮因 v-if="publishStatus === 0" 不成立而不渲染，只保留「保存并上线」与「返 回」。（`src/views/exhibition/exhibitionEdit.vue#L141`, `src/views/exhibition/exhibitionEdit.vue#L216-L218`）
- **边界/异常**：协会存在分会（this.branchIdMixin 非 0） → getListCategory 走 branchCategory 分支并额外下发 branchId；无分会时改走 newsCategoryList 分支，只下发 shId。两个接口互斥，不会同时请求。（`src/views/exhibition/exhibitionEdit.vue#L224-L227`, `src/common/mixin.js#L25`）
- **边界/异常**：问卷接口或活动接口异常（throw） → questionList / getActivityList 各自 try/catch 后 console.error，不向外抛出；created 中的 Promise.all 因此不会 reject，后续 getDetail 与 getListCategory 仍会执行。（`src/views/exhibition/exhibitionEdit.vue#L276-L304`）
- **边界/异常**：全部活动分组被「删除组」删空后点击保存 → confirmUpdate 的 if (!this.activityDtos.length) 成立，提示「请选择展会活动！」并中断，不会提交空分组。（`src/views/exhibition/exhibitionEdit.vue#L312`, `src/views/exhibition/exhibitionEdit.vue#L263-L265`）
- **边界/异常**：分组配图上传回调时 this.activityDtos.length < index → uploadImg 的 if (key === 'groupThumbImg' && this.activityDtos.length >= index) 不成立，不会写入该分组的 thumbImg，回调退化为对 this['groupThumbImg'] 的无效赋值。（`src/views/exhibition/exhibitionEdit.vue#L267-L274`）
- **边界/异常**：articleCategory 为多级栏目编码（如 '010203'） → getListCategory 以 for (let i = 2; i <= snStr.length; i += 2) 每 2 位截取并用 Number 化后推入 categorySnOptions，使级联器逐级回显；若编码为空则不推入任何层级。（`src/views/exhibition/exhibitionEdit.vue#L232-L235`）
- **边界/异常**：保存提交请求或富文本 COS 上传本身失败（网络异常 / HTTP 非 2xx，axios 响应拦截器先 ELEMENT.Message 报错再 reject） → axios 响应拦截器先弹出「后台不能连接，请检查网络或联系协会易系统管理员」错误提示，然后 reject；confirmUpdate 中 await fullTask.setCosUrl（内部 uploadRichTextContent）或 await api(params) 抛出的 rejection 未被捕获，其后的 $message 提示、savePaySetting、returnBack 都不执行，页面停留在编辑页，控制台出现 unhandled rejection（业务 errno !== 0 的响应是 resolve，才走 $message + return 的分支）。（`src/views/exhibition/exhibitionEdit.vue#L343-L353`, `src/plugins/axios.js#L177-L195`）
- **边界/异常**：编辑模式下 GET /admin/exhibition/detail 请求本身失败（网络异常 / HTTP 非 2xx） → getDetail 中的 await exhibitionDetail 抛出 rejection 且方法内无 try/catch，async created 在 await this.getDetail() 处中断：后续 await this.getListCategory() 不执行，文章栏目级联器保持为空；created 返回的 rejected Promise 未被捕获（控制台出现 unhandled rejection）。业务 errno !== 0 的响应是 resolve，getDetail 提前 return，created 仍继续执行 getListCategory。（`src/views/exhibition/exhibitionEdit.vue#L197-L205`, `src/views/exhibition/exhibitionEdit.vue#L208-L215`, `src/plugins/axios.js#L177-L195`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：共享组件 135Editor 内部实现（135 编辑器插件 / UEditor 资源加载、图片选择 choosePic、视频与跳转插入、图片 COS 上传）未在本页切片中展开，仅能确认其通过 v-model 双向绑定 description/chatPage/livePage 三个字段。（`src/views/exhibition/exhibitionEdit.vue#L34-L56`, `src/components/135Editor.vue#L25-L60`）
- **[conditional_shared_component]**（`refId=None`）：共享组件 sign-up-set 内部的报名信息接口（src/api/signUp.js#getSignUpInfo）、费用列表 feeSet 与支付设置 paySet 的读写细节未在本页切片展开，本页只用到其对外方法 getSignUpData() 与 savePaySetting(id)。（`src/views/exhibition/exhibitionEdit.vue#L60-L64`, `src/components/xhySignUp/signUpSet.vue#L112-L146`）
