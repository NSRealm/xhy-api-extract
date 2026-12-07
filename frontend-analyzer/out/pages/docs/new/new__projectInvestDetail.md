# `/new/projectInvestDetail` — 信息发布 > 编辑项目

- **`pageId`**：`new__projectInvestDetail` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/publish/projectInvest/projectInvestDetail.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L642-L650`

## 一、页面概览

「编辑项目」页（/new/projectInvestDetail）是项目地图（企业展示 type=3）的单条项目编辑/审核页，由「项目地图」列表页的「编辑/审核」（带 query.id）与「代发布」（不带 id）两个入口进入。页面左侧为项目分类、项目名称、项目地址（含地图选点）、联系方式、项目配图表单，右侧为 135Editor 富文本编辑器承载项目详情；底部按钮组由 auditStatus 分支：非 0 显示「提交」「返 回」，为 0 显示「批准」「拒绝」「返 回」。初始化时按 $route.query.id 决定是否拉取详情并用 fullTask.getHtmlStr 从 COS 还原富文本，同时并发拉取项目地图分类列表。保存时先把富文本转存 COS，再按是否携带 id 动态选择 /admin/companyShow/create 或 /admin/companyShow/update 提交。

## 二、四层权限与入口约束

- **访问入口**：常规上游入口是「信息发布 -> 项目地图」列表页 /new/projectInvest：操作列「编辑/审核」push 到 /new/projectInvestDetail?id=xxx，右上角「代发布」push 到 /new/projectInvestDetail（不带 id）；本路由自身在左侧菜单的显隐与列表页一样由后端 res.path 决定。
- **URL 参数**：id=企业展示（项目）记录 ID，读取自 this.$route.query.id；为空即新增态，非空即编辑/审核态并据此回填详情

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/projectInvestDetail`） · 静态隐藏：`True`
- 静态路由声明了 meta.hidden: true（L642-L650），但该路由未配置 meta.adminPerm，permission.js 的 getAddRoute 在 adminPerm 为空时用 !checkPathExistence(role, route[i].path, path) 重算并覆盖 child.meta.hidden，即静态隐藏标记会被后端 res.path 结果覆盖：后端返回该路径时左侧菜单仍会出现，未返回时隐藏（仅影响左侧导航展示，不影响路由注册与直达）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 的 whiteList（'/printf'、'/certAutoForNode'、'/member-view-iframe'、'/audit-user-iframe'、'/subFormList'）内，进入前须通过登录态校验；缺少 shId / adminId / authorization 时会被重定向到 /login
- 登录后动态路由全量 router.addRoutes 注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 决策放行；本路由未配置 meta.adminPerm，因此后端菜单路径不会拦截 URL 直达（菜单路径只作用于第一层左侧导航显隐）

### 2.3 页内控件门控（`uiElementGuards`）
- 底部按钮组按 auditStatus 分支：v-if="auditStatus !== 0" 渲染「提交」+「返 回」，v-else 渲染「批准」+「拒绝」+「返 回」
- auditStatus 初始值为空字符串 ''，未拉取到详情时也满足 auditStatus !== 0，因此新增态首屏显示的是「提交」
- 「提交」「批准」「拒绝」均带 v-prevent-re-click 指令防连点；「返 回」为 plain 按钮
- 项目配图预览 el-image 的 error 插槽按 thumbImg 是否为空显示「请上传图片」或「正在载入...」，加载过程中的 placeholder 插槽显示「加载中...」

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 4 处前端调用点全部命中后端契约（共 4 条路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 首句调用 setUeditorConfig()，用 window.innerHeight - 172 计算 initialFrameHeight（该值以 :config-height="initialFrameHeight - 58" 传给 135Editor 决定编辑器高度）；随后 this.id = this.$route.query.id 读取项目 ID，作为后续详情回填与新增/编辑分支的唯一依据。；结果：编辑器高度就绪并确定当前记录 ID（可能为空字符串）。 （证据：`src/views/publish/projectInvest/projectInvestDetail.vue#L158-L162`, `src/views/publish/projectInvest/projectInvestDetail.vue#L194-L196`, `src/views/publish/projectInvest/projectInvestDetail.vue#L72-L74`）
2. **[created]** 条件：仅在 this.$route.query.id 非空（编辑/审核态）时 → this.id && this.requestDetail() 调用 getCompantShowDetail({id: this.id}) 请求 /admin/companyShow/detail；errno !== 0 时只提示 res.errmsg 并终止；否则回填 auditStatus、companyAddress、longitude / latitude、companyBrief（await fullTask.getHtmlStr 把 COS 文本地址还原为富文本）、companyName、jobName、mobile、thumbImg、classificationId（有值转 Number，空值置 ''）、appId / minaPath（JSON.parse(res.appId)）、currentMember（`${jobName} / ${companyName}`）。（覆盖 `callId`: new__projectInvestDetail__c002__getCompantShowDetail）；结果：编辑态表单与富文本完整回填；底部按钮组由回填的 auditStatus 决定：auditStatus === 0 时显示「批准」「拒绝」，非 0 时仍为「提交」。 （证据：`src/views/publish/projectInvest/projectInvestDetail.vue#L161-L163`, `src/views/publish/projectInvest/projectInvestDetail.vue#L198-L225`, `src/views/publish/projectInvest/projectInvestDetail.vue#L76-L86`）
3. **[created]** 条件：无条件（与 requestDetail 之间没有 await，按源码顺序同步发起、异步并发完成） → created 末句调用 getClassificationList()，请求 params {shId: this.$getShId(), page: 1, size: 0, type: 17} 拉取项目地图分类；errno !== 0 时提示 res.errmsg 并终止，否则 classificationList = res.data?.list || []。（覆盖 `callId`: new__projectInvestDetail__c001__classificationList）；结果：项目分类下拉填充完成（可 clearable 留空不选，模板无「全部」占位项）。 （证据：`src/views/publish/projectInvest/projectInvestDetail.vue#L163-L163`, `src/views/publish/projectInvest/projectInvestDetail.vue#L167-L178`, `src/views/publish/projectInvest/projectInvestDetail.vue#L9-L12`）

## 四、用户核心交互流

### 提交项目 / 批准 / 拒绝（`flow_save_project`）
- **触发入口**：`「提交」（auditStatus !== 0 分支）、「批准」「拒绝」（auditStatus === 0 分支）` / `@click="save()"、@click="save(1)"、@click="save(-1)"`（`src/views/publish/projectInvest/projectInvestDetail.vue#L76-L86`）
- **前置条件**：按钮组按 auditStatus 分支渲染：v-if="auditStatus !== 0" 显示「提交」+「返 回」，v-else 显示「批准」+「拒绝」+「返 回」；「提交」「批准」「拒绝」三个按钮均带 v-prevent-re-click 防连点；save() 依次做 5 项非空校验，任一项失败即中断，不会发起保存请求
  1. 条件：无条件（入口校验） → save(auditStatus) 依次校验并在首个失败项立即 return：!companyName → 「请输入项目名称！」；!companyAddress → 「请输入项目地址！」；!mobile → 「请输入联系方式！」；!thumbImg → 「请上传项目配图！」；!companyBrief → 「请输入发布内容！」（均为 $message.warning）。 → 结果：五项必填全部通过后继续组装提交参数。 （`src/views/publish/projectInvest/projectInvestDetail.vue#L228-L233`）
  2. 条件：无条件（校验通过之后） → 组装 params：shId、jobName、companyName、companyAddress、longitude、latitude、mobile、companyBrief、thumbImg、type: 3；`if (this.classificationId !== '' && this.classificationId !== null && this.classificationId !== undefined)` 时才补 params.classificationId；把 {appId, minaPath} JSON.stringify 后写入 params.appId；编辑态补 params.id，且 `if (auditStatus) params.auditStatus = auditStatus` 与 `if (auditStatus === 1) params.publishStatus = 1`（批准时同时置为已发布）。 → 结果：新增/编辑、批准/拒绝四种组合的提交参数就绪。 （`src/views/publish/projectInvest/projectInvestDetail.vue#L235-L261`）
  3. 条件：无条件 → `let api = this.id ? compantShowUpdate : compantShowCreate`，先 await fullTask.setCosUrl(params.companyBrief) 把富文本 HTML 转存为 COS 地址并回写 params.companyBrief，再 await api(params)：编辑态提交 /admin/companyShow/update，新增态提交 /admin/companyShow/create；errno !== 0 时只提示 res.errmsg 并终止。（`callId`: new__projectInvestDetail__c003__compantShowCreate, new__projectInvestDetail__c004__compantShowUpdate） → 结果：项目保存 / 审核结论落库。 （`src/views/publish/projectInvest/projectInvestDetail.vue#L263-L267`）
  4. 条件：仅在保存接口返回 errno === 0 时 → 弹出 $confirm('操作成功， 是否返回上一级？', '提示', {type: 'warning', confirmButtonText: '返回上级', cancelButtonText: '取消'})；点「返回上级」调用 this.returnBack() 关闭页签并 router.go(-1) 返回上一级，点「取消」则留在本页。 → 结果：成功后引导返回上一级列表，返回/回退动作复用 returnBack。 （`src/views/publish/projectInvest/projectInvestDetail.vue#L269-L275`）

### 返回上一级（关闭页签并回退路由）（`flow_return_back`）
- **触发入口**：`「返 回」` / `@click="returnBack"`（`src/views/publish/projectInvest/projectInvestDetail.vue#L79-L84`）
- **前置条件**：两个按钮分支（auditStatus !== 0 与 auditStatus === 0）都常驻「返 回」按钮
  1. 条件：无条件 → returnBack() 先 this.$closeTagView() 关闭当前标签页视图，再 this.$router.go(-1) 回退到上一页（一般为 /new/projectInvest 项目地图列表）。 → 结果：关闭当前页签并返回上一页（返回/回退语义）。 （`src/views/publish/projectInvest/projectInvestDetail.vue#L291-L294`）

### 上传或选择项目配图（`flow_choose_project_img`）
- **触发入口**：`「选择图片」` / `@click="_choosePic"`（`src/views/publish/projectInvest/projectInvestDetail.vue#L59`）
- **前置条件**：choose-pic 常驻挂载：:chooseObj="chooseObj"、:needCropper="true"、:type="{ large: 'chamber', small: 'company' }"，弹窗显隐由 chooseObj.vis 控制
  1. 条件：无条件 → _choosePic() 先清空 chooseObj.list，若 companyBrief 非空则用 getImgSrc(this.companyBrief) 提取正文图片作为可选列表，随后 chooseObj.vis = true 打开「选择图片」弹窗。 → 结果：打开图片选择弹窗（「文章图片」、「常用图片/所有图片/系统图片」三档与「上传原图」「上传图片」；本页未传 chooseType，仅 chooseType === 'editor' 时才渲染的「相册图片」折叠项不出现）。 （`src/views/publish/projectInvest/projectInvestDetail.vue#L296-L303`, `src/views/publish/projectInvest/projectInvestDetail.vue#L90-L91`）
  2. 条件：仅在弹窗内选中或上传成功并回调时 → 因父页传 needCropper=true，弹窗内选图/上传成功后先打开 cropper-pic 裁剪器，裁剪确认回调 optSnapshot 时才把 chooseObj.vis 置 false 并 $emit('chooseSuccess', url)；父组件 chooseSuccess(item) 把 this.thumbImg 置为该图片地址，配图预览随 el-image 更新。 → 结果：项目配图 thumbImg 被替换，并作为保存时的 params.thumbImg 上送。 （`src/views/publish/projectInvest/projectInvestDetail.vue#L305-L307`, `src/views/publish/projectInvest/projectInvestDetail.vue#L47-L61`, `src/components/choosePic/index.vue#L513-L516`, `src/components/choosePic/index.vue#L528-L541`）

### 地图选点填写项目地址（`flow_pick_address_on_map`）
- **触发入口**：`项目地址右侧的地图定位图标按钮（el-icon-location，el-button type="text"）` / `@click='mapShow()'`（`src/views/publish/projectInvest/projectInvestDetail.vue#L38-L40`）
- **前置条件**：map-dialog 常驻挂载：:mapObj="mapObj"、@confirm='confirmAddress'，弹窗标题「地图定位选点」，显隐由 mapObj.mapVis 控制
  1. 条件：无条件 → mapShow() 把 mapObj.mapVis 置 true，并用当前 longitude / latitude / companyAddress 回填 mapObj 对应字段后打开地图选点弹窗。 → 结果：打开地图定位选点弹窗并带入当前地址与坐标。 （`src/views/publish/projectInvest/projectInvestDetail.vue#L180-L185`, `src/views/publish/projectInvest/projectInvestDetail.vue#L92`）
  2. 条件：仅在地图弹窗内点击「确 定」触发 confirm 事件时 → 子组件 map-dialog 先把自己关闭再 $emit('confirm', this.mapObj)；父组件 confirmAddress(val) 在 `if (!this.companyAddress)` 成立时才用 val.address 回填项目地址，随后无条件覆盖 this.latitude / this.longitude 并把 mapObj.mapVis 置 false。 → 结果：项目地址与经纬度写入表单：已手填地址时保留原地址只更新坐标，地址为空时才用地图选中的地址回填。 （`src/views/publish/projectInvest/projectInvestDetail.vue#L187-L192`, `src/components/mapDialog/mapSelect.vue#L94-L99`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `new__projectInvestDetail__c001__classificationList` | getClassificationList | `GET /admin/classification/getList` | `965f01305ce57eca1eed12ea263c3adaeace41e3e5ee142ae1e3a17804b2c62b` | - | `src/views/publish/projectInvest/projectInvestDetail.vue#L174` |
| `new__projectInvestDetail__c002__getCompantShowDetail` | requestDetail | `GET /admin/companyShow/detail` | `985c0210f8bd1e0e742c182c503494952609523a8b578351f05d21172fdef791` | - | `src/views/publish/projectInvest/projectInvestDetail.vue#L200` |
| `new__projectInvestDetail__c003__compantShowCreate` | 批准 | `POST /admin/companyShow/create` | `10da54589df269f9f362b051d70d82bd4ada28426780feccf91792ec40b78655` | else of if (this.id) | `src/views/publish/projectInvest/projectInvestDetail.vue#L266` |
| `new__projectInvestDetail__c004__compantShowUpdate` | 批准 | `POST /admin/companyShow/update` | `27ed26c8732cb4a21da77a9df1405705e99a5d08ebbd78e1e2fc032c9a6855c1` | if (this.id) | `src/views/publish/projectInvest/projectInvestDetail.vue#L266` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `new__projectInvestDetail__c001__classificationList` | `data.list` | `list` | 是 | - | `src/views/publish/projectInvest/projectInvestDetail.vue#L176` |
| `new__projectInvestDetail__c002__getCompantShowDetail` | `data.auditStatus` | `auditStatus` | 是 | - | `src/views/publish/projectInvest/projectInvestDetail.vue#L204` |
| `new__projectInvestDetail__c002__getCompantShowDetail` | `data.companyAddress` | `companyAddress` | 是 | - | `src/views/publish/projectInvest/projectInvestDetail.vue#L205` |
| `new__projectInvestDetail__c002__getCompantShowDetail` | `data.longitude` | `longitude` | 是 | - | `src/views/publish/projectInvest/projectInvestDetail.vue#L206` |
| `new__projectInvestDetail__c002__getCompantShowDetail` | `data.latitude` | `latitude` | 是 | - | `src/views/publish/projectInvest/projectInvestDetail.vue#L207` |
| `new__projectInvestDetail__c002__getCompantShowDetail` | `data.companyBrief` | `companyBrief` | 是 | - | `src/views/publish/projectInvest/projectInvestDetail.vue#L208` |
| `new__projectInvestDetail__c002__getCompantShowDetail` | `data.companyName` | `companyName` | 是 | - | `src/views/publish/projectInvest/projectInvestDetail.vue#L209` |
| `new__projectInvestDetail__c002__getCompantShowDetail` | `data.jobName` | `jobName` | 是 | - | `src/views/publish/projectInvest/projectInvestDetail.vue#L210` |
| `new__projectInvestDetail__c002__getCompantShowDetail` | `data.mobile` | `mobile` | 是 | - | `src/views/publish/projectInvest/projectInvestDetail.vue#L211` |
| `new__projectInvestDetail__c002__getCompantShowDetail` | `data.thumbImg` | `thumbImg` | 是 | - | `src/views/publish/projectInvest/projectInvestDetail.vue#L212` |
| `new__projectInvestDetail__c002__getCompantShowDetail` | `data.classificationId` | `classificationId` | 是 | - | `src/views/publish/projectInvest/projectInvestDetail.vue#L213` |
| `new__projectInvestDetail__c002__getCompantShowDetail` | `data.appId` | `appId` | 是 | - | `src/views/publish/projectInvest/projectInvestDetail.vue#L216` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__135Editor`（`src/components/135Editor.vue`，确定性：`confirmed`）
  - `comp__components__choosePic__index`（`src/components/choosePic/index.vue`，确定性：`conditional`）
  - `comp__components__mapDialog__mapSelect`（`src/components/mapDialog/mapSelect.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/publish/projectInvest/projectInvestDetail.vue#L293`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__135Editor`：右侧富文本编辑器（tagName Editor）以 v-model="companyBrief"、:config-height="initialFrameHeight - 58"、:config-open="false" 常驻挂载，承载项目详情的编辑；提交时其 HTML 由 fullTask.setCosUrl 转存 COS。（`src/views/publish/projectInvest/projectInvestDetail.vue#L72-L74`, `src/views/publish/projectInvest/projectInvestDetail.vue#L265-L265`）
- **[shared_component_open]** `comp__components__choosePic__index`：项目配图选择器（tagName choose-pic）：:needCropper="true" 走裁剪、:type="{ large: 'chamber', small: 'company' }" 决定上传目录，内部含 getAlbumImgList、getFileListByShId、updateRemark、classificationList、addPhoto、addAlbum 等 6 个接口。（`src/views/publish/projectInvest/projectInvestDetail.vue#L90-L91`, `src/components/choosePic/index.vue#L3-L3`）
- **[shared_component_open]** `comp__components__mapDialog__mapSelect`：地图定位选点弹窗（tagName map-dialog，内部 TxMap 用 gdMap.vue）：可输入带省市的完整地址搜索、清除选点，确认后通过 confirm 事件把经纬度与地址回写给父页。（`src/views/publish/projectInvest/projectInvestDetail.vue#L92`, `src/components/mapDialog/mapSelect.vue#L10-L27`）
- **[file_upload_cos]** `src/utils/fullInput.js#fullTask.setCosUrl`：保存前把富文本项目详情 HTML 通过 uploadRichTextContent 上传转存为 COS 文本地址；若内容已是 COS 地址或与回填时的旧值一致，则直接复用旧地址不再上传。（`src/views/publish/projectInvest/projectInvestDetail.vue#L265-L265`, `src/utils/fullInput.js#L87-L104`）
- **[api_mutation]** `src/api/companyShow.js#compantShowUpdate / #compantShowCreate`：保存时按 this.id 二选一提交：编辑态打 /admin/companyShow/update 并携带 id 与 auditStatus（批准时附 publishStatus = 1），新增态打 /admin/companyShow/create。（`src/views/publish/projectInvest/projectInvestDetail.vue#L257-L266`, `src/api/companyShow.js#L28-L36`）
- **[route_navigation]** `router.go(-1)`：「返 回」按钮与保存成功后的「返回上级」都执行 $closeTagView() + $router.go(-1)，回退到上一页（项目地图列表）。（`src/views/publish/projectInvest/projectInvestDetail.vue#L291-L294`, `src/views/publish/projectInvest/projectInvestDetail.vue#L269-L275`）

- **边界/异常**：访问时不带 query.id（从「代发布」进入或直接输入 URL） → this.id 为空字符串，requestDetail() 不执行；auditStatus 保持初始空字符串，因 '' !== 0 命中 v-if="auditStatus !== 0" 分支，首屏显示「提交」「返 回」；保存时 this.id 为假走 compantShowCreate 新增。（`src/views/publish/projectInvest/projectInvestDetail.vue#L161-L162`, `src/views/publish/projectInvest/projectInvestDetail.vue#L144-L144`, `src/views/publish/projectInvest/projectInvestDetail.vue#L263-L266`）
- **边界/异常**：详情返回的 res.appId 不是合法 JSON 字符串 → JSON.parse 抛出的异常被 try/catch 捕获，仅 console.error(e)，appId / minaPath 保持初始空串，其余字段回填不受影响，保存时仍会以 {appId: '', minaPath: ''} 序列化上送。（`src/views/publish/projectInvest/projectInvestDetail.vue#L215-L221`, `src/views/publish/projectInvest/projectInvestDetail.vue#L250-L255`）
- **边界/异常**：项目详情富文本未填写（companyBrief 为空） → save() 第 5 项校验 `if (!this.companyBrief)` 直接提示「请输入发布内容！」并中断，既不转存 COS 也不调用保存接口。（`src/views/publish/projectInvest/projectInvestDetail.vue#L233-L233`）
- **边界/异常**：保存成功但在确认框点击「取消」 → 数据已落库，仅关闭提示框，不执行 returnBack()，页面停留在当前编辑态；save() 未捕获 $confirm 的 reject（Element MessageBox 取消时以 'cancel' reject），因此会留下未捕获的 Promise rejection，且不出现任何错误提示。（`src/views/publish/projectInvest/projectInvestDetail.vue#L269-L275`）
- **边界/异常**：接口技术性失败（网络异常，或状态码不是 401/556 的 HTTP 错误） → axios 响应错误拦截器对这类错误先统一弹「后台不能连接，请检查网络或联系协会易系统管理员」再 reject（401/556 走会话过期清理）；而 getClassificationList、requestDetail 的 .then 都没有 catch，save() 也未用 try/catch 包裹 await，故页面代码不会二次提示、也不做任何回滚，这三处都会产生未捕获的 Promise rejection（save() 中 await api(params) 被拒时，后续 $confirm 与 returnBack 都不执行）。（`src/views/publish/projectInvest/projectInvestDetail.vue#L174-L177`, `src/views/publish/projectInvest/projectInvestDetail.vue#L200-L225`, `src/views/publish/projectInvest/projectInvestDetail.vue#L265-L267`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：地图弹窗内点击「取 消」 → 子组件 selectCancle 把 mapObj.mapVis / latitude / longitude / address 与 searchVal 全部清空并关闭弹窗，父页表单里的项目地址与经纬度保持进入弹窗前的值。（`src/components/mapDialog/mapSelect.vue#L80-L88`）
- **边界/异常**：地图弹窗内未输入地址就点击「搜索」 → searchMarker() 首行 `if (this.searchVal == '')` 直接提示「请输入搜索地址」并返回，不发起地理搜索。（`src/components/mapDialog/mapSelect.vue#L102-L107`）
- **边界/异常**：方法 changeBranch()（清空 currentMember）与方法 selectChange(val)（从会员选择结果回填 jobName / companyName / mobile / companyAddress） → 模板中未绑定、无入口、不可达：本页模板既没有分部选择器也没有会员选择器（相关的企业小程序 AppID / 路径输入块整段被注释），两个方法属于死代码，不会被执行。（`src/views/publish/projectInvest/projectInvestDetail.vue#L278-L289`, `src/views/publish/projectInvest/projectInvestDetail.vue#L63-L67`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：图片选择、地图选点与富文本编辑均为共享组件（choose-pic / map-dialog / 135Editor）：choose-pic 内部另有 getAlbumImgList、getFileListByShId、updateRemark、classificationList、addPhoto、addAlbum 共 6 个接口，map-dialog 内部封装了 TxMap 地图 SDK，这些内部交互未在本页入口切片展开，本页只描述其对外 props / v-model / 事件契约。（`src/views/publish/projectInvest/projectInvestDetail.vue#L90-L92`, `src/components/mapDialog/mapSelect.vue#L10-L27`, `src/views/publish/projectInvest/projectInvestDetail.vue#L72-L74`）
