# `/new/companyShowDetail` — 信息发布 > 编辑企业展示

- **`pageId`**：`new__companyShowDetail` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/publish/companyShow/companyShowDetail.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L599-L607`

## 一、页面概览

「编辑企业展示」页（/new/companyShowDetail）位于「信息发布 -> 编辑企业展示」，是从企业展示列表进入的单位信息编辑/审核表单页，分「代发布（无 query.id，新增）」与「审核/编辑（带 query.id）」两种模式。路由在静态路由表声明 hidden 且无 meta.adminPerm，左侧菜单显隐仍由后端 res.path 重算；页面直达只受登录态约束，不做 adminPerm 与菜单路径拦截。表单包含单位名称、展示标题、企业地址（地图选点回填经纬度）、联系方式、企业配图（choose-pic 选图）、企业小程序 AppID/页面路径与 135Editor 富文本简介；auditStatus !== 0 时底部渲染「提交/返回」，auditStatus === 0 时渲染「批准/拒绝/返回」。详情由 /admin/companyShow/detail 拉取，富文本经 fullTask.getHtmlStr / setCosUrl 与 COS 互转，保存时按 this.id 动态派发 compantShowUpdate 或 compantShowCreate，成功后二次确认再 go(-1) 返回来源页（正常从企业展示列表进入时即 /new/companyShow）。

## 二、四层权限与入口约束

- **访问入口**：由企业展示列表页 /new/companyShow 的行内「审核/编辑」（携带 query.id）或顶部「代发布」（不带 id）跳转进入；「展会管理 -> 企业展示」（/exhibition/exhibitionCompany）主表行内的「编辑」也会 push 到本页并带上 query.id（取 row.companyShow.id）。已登录管理员也可直接在地址栏输入 /new/companyShowDetail 访问。
- **URL 参数**：id=企业展示记录 ID：created 中 this.id = this.$route.query.id，仅当 id 存在时才调用 requestDetail；为空即新增模式

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/companyShowDetail`） · 静态隐藏：`True`
- 静态路由声明了 meta.hidden: true（staticHidden），未配置 meta.adminPerm，也不在 permission.js 硬编码隐藏名单内
- permission.js 第 42-44 行对无 meta.adminPerm 的子路由直接用 !checkPathExistence(role, parentPath, path) 覆盖 child.meta.hidden：最终显隐由后端返回的 res.path 是否包含该路径决定（未返回则隐藏标记成立、菜单不出现）；该计算只影响左侧导航，不参与路由注册与直达判定

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由未列入 whiteList；permission.js 的 beforeEach 要求 getShId() 与 getAdminId() 与 getAuthorization() 同时存在，否则 next({path: '/login', query}) 重定向登录页
- 登录后 permission.js 第 180-182 行先 loadChamberRoutes() 再全量注册动态路由，随后仅按登录态与 to.matched[].meta.adminPerm 拦截；本路由无 adminPerm 守卫、无 proRouter 物理裁剪，因此后端菜单路径不参与 URL 直达拦截

### 2.3 页内控件门控（`uiElementGuards`）
- 底部按钮区按 auditStatus 分段：template v-if="auditStatus !== 0" 渲染「提交」（save()）与「返 回」；v-else（auditStatus === 0）渲染「批准」（save(1)）、「拒绝」（save(-1)）与「返 回」
- 「提交」「批准」「拒绝」均带 v-prevent-re-click 防重复点击
- 新增模式（query.id 为空）不请求详情，auditStatus 初值为 ''（!== 0），因此渲染「提交/返回」分支
- 展示标题为 textarea（maxlength=200、minlength=2、show-word-limit）；单位名称带 show-word-limit；企业地址为 textarea 并在右侧提供地图选点图标按钮
- 企业配图 el-image 无图时走 error 插槽显示「请上传图片」（thumbImg ? '正在载入...' : '请上传图片'）
- 135Editor 以 :config-open="false"、:config-height="initialFrameHeight - 58" 挂载，initialFrameHeight 在 created 中按 window.innerHeight - 172 计算

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 3 处前端调用点全部命中后端契约（共 3 条路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 先调用 setUeditorConfig()，把 initialFrameHeight 设为 window.innerHeight - 172 供 135Editor 计算高度；随后读取 this.id = this.$route.query.id。；结果：富文本编辑器容器高度就绪，this.id 决定后续是否加载详情与最终提交走创建还是更新。 （证据：`src/views/publish/companyShow/companyShowDetail.vue#L163-L168`, `src/views/publish/companyShow/companyShowDetail.vue#L185-L187`, `src/views/publish/companyShow/companyShowDetail.vue#L81-L83`）
2. **[created]** 条件：仅在 this.id 为真（URL 携带 query.id 进入编辑/审核模式）时 → requestDetail() 调用 getCompantShowDetail({id: this.id})：errno !== 0 时仅 warning(res.errmsg) 并 return；成功时把 data.auditStatus、companyAddress、longitude、latitude、companyName、jobName、mobile、thumbImg、title 直接回填，companyBrief 经 await fullTask.getHtmlStr(res.companyBrief) 由 COS 地址还原为 HTML，res.appId 经 JSON.parse 还原出 appId / minaPath（解析失败仅 console.error）。（覆盖 `callId`: new__companyShowDetail__c001__getCompantShowDetail）；结果：编辑/审核模式下表单回显详情，auditStatus 决定底部按钮分支为「提交/返回」还是「批准/拒绝/返回」。 （证据：`src/views/publish/companyShow/companyShowDetail.vue#L190-L214`, `src/utils/fullInput.js#L57-L68`）

## 四、用户核心交互流

### 提交、批准或拒绝企业展示（`flow_save_submit`）
- **触发入口**：`提交 / 批准 / 拒绝` / `@click="save()" / @click="save(1)" / @click="save(-1)"`（`src/views/publish/companyShow/companyShowDetail.vue#L86-L94`）
- **前置条件**：四项必填校验依次为：companyName 为空提示「请输入企业名称！」，companyAddress 为空提示「请输入企业地址！」，thumbImg 为空提示「请上传企业配图！」，companyBrief 为空提示「请输入发布内容！」，任一不通过即 return 不发请求；新增模式（this.id 为空）提交到 compantShowCreate，编辑模式提交到 compantShowUpdate；按钮带 v-prevent-re-click，避免重复提交
  1. 条件：四项必填校验全部通过 → save(auditStatus) 组装 params：shId（this.$getShId()）、jobName、companyName、companyAddress、longitude、latitude、mobile、companyBrief、thumbImg、title，并把 {appId, minaPath} 序列化写入 params.appId；this.id 存在时补 params.id，入参 auditStatus 有值（批准 save(1) / 拒绝 save(-1)）时写 params.auditStatus，入参 === 1 时同时写 params.publishStatus = 1；「提交」调用 save() 不传参，因此编辑/审核模式下也不会改写 auditStatus / publishStatus。 → 结果：请求参数就绪，等待富文本转 COS 地址后提交。 （`src/views/publish/companyShow/companyShowDetail.vue#L223-L247`）
  2. 条件：无条件 → await fullTask.setCosUrl(params.companyBrief) 把富文本 HTML 上传 COS 并换回 COS 地址（已是地址或与旧值一致时直接复用），随后以 let api = this.id ? compantShowUpdate : compantShowCreate 动态派发提交；errno !== 0 时 warning(res.errmsg) 并终止。（`callId`: new__companyShowDetail__c002__compantShowCreate, new__companyShowDetail__c003__compantShowUpdate） → 结果：数据写入成功；失败则只提示错误并停留在表单页。 （`src/views/publish/companyShow/companyShowDetail.vue#L248-L252`, `src/utils/fullInput.js#L88-L104`）
  3. 条件：仅在提交成功后 → 弹出 $confirm「操作成功， 是否返回上一级？」（确认按钮「返回上级」/取消「取消」），确认后调用 this.returnBack()。 → 结果：确认即返回来源页（正常从企业展示列表进入时为 /new/companyShow）；取消则停留在本页（数据已保存）。 （`src/views/publish/companyShow/companyShowDetail.vue#L254-L260`）
  4. 条件：无条件 → returnBack() 先 this.$closeTagView() 关闭当前标签页视图，再 this.$router.go(-1) 返回上一页。 → 结果：回退到来源页（正常从企业展示列表进入时为 /new/companyShow；go(-1) 依赖浏览器历史，地址栏直入时退到进入前页面）。 （`src/views/publish/companyShow/companyShowDetail.vue#L263-L266`, `src/common/index.js#L250-L260`）

### 为企业配图选择或上传图片（`flow_choose_pic`）
- **触发入口**：`选择图片` / `@click="_choosePic"`（`src/views/publish/companyShow/companyShowDetail.vue#L63`）
- **前置条件**：choose-pic 以 :chooseObj="chooseObj" :needCropper="true" :type="{ large: 'chamber', small: 'company' }" chooseType="vote" 挂载并监听 @chooseSuccess="chooseSuccess"
  1. 条件：无条件 → _choosePic() 先清空 chooseObj.list；若 companyBrief 已有内容，则用 getImgSrc(this.companyBrief) 提取正文图片作为候选；最后 chooseObj.vis = true 打开选图弹窗。 → 结果：选图弹窗打开并列出富文本正文中已有的图片。 （`src/views/publish/companyShow/companyShowDetail.vue#L268-L275`, `src/views/publish/companyShow/companyShowDetail.vue#L99-L100`）
  2. 条件：在 choose-pic 中选定图片并回调成功时 → choose-pic 触发 @chooseSuccess，chooseSuccess(item) 把返回的图片地址写入 this.thumbImg。 → 结果：企业配图被替换为新图，表单校验中的 thumbImg 必填随之满足。 （`src/views/publish/companyShow/companyShowDetail.vue#L277-L279`, `src/views/publish/companyShow/companyShowDetail.vue#L63`）

### 地图选点回填企业地址与经纬度（`flow_map_select`）
- **触发入口**：`企业地址右侧定位图标按钮` / `@click='mapShow()'`（`src/views/publish/companyShow/companyShowDetail.vue#L42-L44`）
- **前置条件**：map-dialog 以 :mapObj="mapObj" @confirm='confirmAddress' 挂载（mapObj 含 longitude/latitude/mapVis/address）
  1. 条件：无条件 → mapShow() 把 mapObj.mapVis 置 true，并用当前 latitude、longitude、companyAddress 预填地图弹窗。 → 结果：地图选点弹窗打开并定位到表单已有坐标。 （`src/views/publish/companyShow/companyShowDetail.vue#L171-L176`, `src/views/publish/companyShow/companyShowDetail.vue#L101`）
  2. 条件：map-dialog 抛 confirm 事件时 → confirmAddress(val)：仅在 this.companyAddress 为空时用 val.address 填充，随后写入 val.latitude / val.longitude，并 mapObj.mapVis = false 关闭弹窗。 → 结果：经纬度与（空地址时）企业地址回填进表单，参与保存提交。 （`src/views/publish/companyShow/companyShowDetail.vue#L178-L183`, `src/views/publish/companyShow/companyShowDetail.vue#L101`）

### 不保存直接返回上一页（`flow_return_back`）
- **触发入口**：`返 回` / `@click="returnBack"`（`src/views/publish/companyShow/companyShowDetail.vue#L88`, `src/views/publish/companyShow/companyShowDetail.vue#L93`）
- **前置条件**：两个按钮分支（auditStatus !== 0 与 auditStatus === 0）都渲染「返 回」
  1. 条件：无条件 → returnBack() 先 this.$closeTagView() 关闭当前标签页视图（commit SET_NEED_REFRESH、dispatch delVisitedViews），再 this.$router.go(-1) 返回上一页。 → 结果：放弃编辑回到来源页（正常从企业展示列表进入时为 /new/companyShow）。 （`src/views/publish/companyShow/companyShowDetail.vue#L263-L266`, `src/common/index.js#L250-L260`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `new__companyShowDetail__c001__getCompantShowDetail` | requestDetail | `GET /admin/companyShow/detail` | `985c0210f8bd1e0e742c182c503494952609523a8b578351f05d21172fdef791` | - | `src/views/publish/companyShow/companyShowDetail.vue#L191` |
| `new__companyShowDetail__c002__compantShowCreate` | 批准 | `POST /admin/companyShow/create` | `10da54589df269f9f362b051d70d82bd4ada28426780feccf91792ec40b78655` | else of if (this.id) | `src/views/publish/companyShow/companyShowDetail.vue#L251` |
| `new__companyShowDetail__c003__compantShowUpdate` | 批准 | `POST /admin/companyShow/update` | `27ed26c8732cb4a21da77a9df1405705e99a5d08ebbd78e1e2fc032c9a6855c1` | if (this.id) | `src/views/publish/companyShow/companyShowDetail.vue#L251` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `new__companyShowDetail__c001__getCompantShowDetail` | `data.auditStatus` | `auditStatus` | 是 | - | `src/views/publish/companyShow/companyShowDetail.vue#L195` |
| `new__companyShowDetail__c001__getCompantShowDetail` | `data.companyAddress` | `companyAddress` | 是 | - | `src/views/publish/companyShow/companyShowDetail.vue#L196` |
| `new__companyShowDetail__c001__getCompantShowDetail` | `data.longitude` | `longitude` | 是 | - | `src/views/publish/companyShow/companyShowDetail.vue#L197` |
| `new__companyShowDetail__c001__getCompantShowDetail` | `data.latitude` | `latitude` | 是 | - | `src/views/publish/companyShow/companyShowDetail.vue#L198` |
| `new__companyShowDetail__c001__getCompantShowDetail` | `data.companyBrief` | `companyBrief` | 是 | - | `src/views/publish/companyShow/companyShowDetail.vue#L199` |
| `new__companyShowDetail__c001__getCompantShowDetail` | `data.companyName` | `companyName` | 是 | - | `src/views/publish/companyShow/companyShowDetail.vue#L200` |
| `new__companyShowDetail__c001__getCompantShowDetail` | `data.jobName` | `jobName` | 是 | - | `src/views/publish/companyShow/companyShowDetail.vue#L201` |
| `new__companyShowDetail__c001__getCompantShowDetail` | `data.mobile` | `mobile` | 是 | - | `src/views/publish/companyShow/companyShowDetail.vue#L202` |
| `new__companyShowDetail__c001__getCompantShowDetail` | `data.thumbImg` | `thumbImg` | 是 | - | `src/views/publish/companyShow/companyShowDetail.vue#L203` |
| `new__companyShowDetail__c001__getCompantShowDetail` | `data.title` | `title` | 是 | - | `src/views/publish/companyShow/companyShowDetail.vue#L204` |
| `new__companyShowDetail__c001__getCompantShowDetail` | `data.appId` | `appId` | 是 | - | `src/views/publish/companyShow/companyShowDetail.vue#L207` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__135Editor`（`src/components/135Editor.vue`，确定性：`confirmed`）
  - `comp__components__choosePic__index`（`src/components/choosePic/index.vue`，确定性：`conditional`）
  - `comp__components__mapDialog__mapSelect`（`src/components/mapDialog/mapSelect.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/publish/companyShow/companyShowDetail.vue#L265`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__135Editor`：富文本简介使用共享 135Editor（id="editor"、:config-open="false"、:config-height="initialFrameHeight - 58"、v-model="companyBrief"）编辑，高度随窗口尺寸在 created 中计算。（`src/views/publish/companyShow/companyShowDetail.vue#L81-L83`, `src/views/publish/companyShow/companyShowDetail.vue#L185-L187`）
- **[shared_component_open]** `comp__components__choosePic__index`：企业配图选择复用 choose-pic 组件（:needCropper="true"、:type="{ large: 'chamber', small: 'company' }"、chooseType="vote"），选图成功后通过 chooseSuccess 回写 thumbImg。（`src/views/publish/companyShow/companyShowDetail.vue#L99-L100`, `src/views/publish/companyShow/companyShowDetail.vue#L277-L279`）
- **[shared_component_open]** `comp__components__mapDialog__mapSelect`：企业地址选点复用 map-dialog（内部再挂 gdMap 地图组件），confirm 事件回传 address/latitude/longitude。（`src/views/publish/companyShow/companyShowDetail.vue#L101`, `src/components/mapDialog/mapSelect.vue#L94-L99`）
- **[file_upload_cos]** `src/utils/fullInput.js#setCosUrl`：保存前把 companyBrief 富文本 HTML 通过 uploadRichTextContent 上传 COS 并换回 COS 地址；详情加载时 getHtmlStr 反向把 COS 地址内容下载还原为 HTML。（`src/views/publish/companyShow/companyShowDetail.vue#L250`, `src/views/publish/companyShow/companyShowDetail.vue#L199`, `src/utils/fullInput.js#L88-L104`）
- **[vuex_write]** `Vuex:tagsView（SET_NEED_REFRESH / delVisitedViews）`：this.$closeTagView() 内部 commit('SET_NEED_REFRESH', true) 并 dispatch('delVisitedViews', view)，用于关闭当前标签页视图后再回退。（`src/common/index.js#L250-L260`, `src/views/publish/companyShow/companyShowDetail.vue#L263-L266`）
- **[route_navigation]** `this.$router.go(-1)`：保存成功后的「返回上级」二次确认与点击「返 回」都会 go(-1) 退回来源页（正常从企业展示列表进入时为 /new/companyShow；依赖浏览器历史，地址栏直入时退到进入前页面）。（`src/views/publish/companyShow/companyShowDetail.vue#L254-L266`）

- **边界/异常**：res.appId 不是合法 JSON 字符串 → JSON.parse 抛错被 catch 捕获，仅 console.error(e)，appId / minaPath 保持 data 中的空字符串。（`src/views/publish/companyShow/companyShowDetail.vue#L206-L212`）
- **边界/异常**：四项必填校验任一不通过（单位名称/企业地址/企业配图/发布内容） → save() 直接 return this.$message.warning(...)，不会调用 compantShowCreate / compantShowUpdate，也不会走 setCosUrl 上传。（`src/views/publish/companyShow/companyShowDetail.vue#L218-L221`）
- **边界/异常**：新增模式（/new/companyShowDetail 无 query.id） → created 中 this.id 为空，requestDetail 不执行；auditStatus 初值为 ''（!== 0），底部渲染「提交/返回」，提交时 let api = this.id ? compantShowUpdate : compantShowCreate 取到 compantShowCreate。（`src/views/publish/companyShow/companyShowDetail.vue#L166-L167`, `src/views/publish/companyShow/companyShowDetail.vue#L248`）
- **边界/异常**：编辑模式点击「批准」save(1) → params 同时写入 auditStatus = 1 与 publishStatus = 1（审核通过并直接上线）；「拒绝」save(-1) 只写 auditStatus = -1，不改 publishStatus。（`src/views/publish/companyShow/companyShowDetail.vue#L242-L246`, `src/views/publish/companyShow/companyShowDetail.vue#L91-L92`）
- **边界/异常**：保存成功后的「操作成功， 是否返回上一级？」二次确认被取消 → $confirm 抛错中断后续代码，this.returnBack() 不执行，页面停留在详情页（数据已提交成功）；该 await 没有 try/catch，save 的 Promise 以未捕获的 rejection 结束。（`src/views/publish/companyShow/companyShowDetail.vue#L254-L260`）
- **边界/异常**：地图弹窗选点后表单里已手填了企业地址 → confirmAddress 仅在 !this.companyAddress 时才用地图地址覆盖，已填地址保留；但 latitude / longitude 始终被更新为选点坐标。（`src/views/publish/companyShow/companyShowDetail.vue#L178-L183`）
- **边界/异常**：/admin/companyShow/detail 返回 errno !== 0（如 id 已失效） → requestDetail 仅 warning(res.errmsg) 并 return，表单保持空值，auditStatus 仍为初始空值，页面呈现「提交/返回」的新增态。（`src/views/publish/companyShow/companyShowDetail.vue#L191-L195`）
- **边界/异常**：富文本简介为空串（135Editor 仅对其两种固定空模板回写 ''） → save() 的 if (!this.companyBrief) 必填校验会先以「请输入发布内容！」拦截，不会走到 setCosUrl；fullTask.setCosUrl 对空串本身也直接返回 ''。若编辑器留下的是非空字符串的空标签（不在 135Editor 清空名单内），必填校验不会拦截，setCosUrl 仍会把该内容上传 COS。（`src/components/135Editor.vue#L392-L399`, `src/utils/fullInput.js#L88-L91`, `src/views/publish/companyShow/companyShowDetail.vue#L221`）
- **边界/异常**：任一接口请求被全局 Axios 拦截器 reject（网络异常，或非 401/556 的 HTTP 错误） → requestDetail 的 getCompantShowDetail(...).then(...) 与 save 里的 await api(params) 都没有 .catch：拦截器先弹「后台不能连接，请检查网络或联系协会易系统管理员」再 reject，requestDetail 的 then 不执行（表单保持空值、auditStatus 仍为初始空值），save 的 async Promise 以未捕获 rejection 结束，既不进入 errno 提示分支，也不会弹出二次确认、不执行 returnBack。（`src/views/publish/companyShow/companyShowDetail.vue#L190-L214`, `src/views/publish/companyShow/companyShowDetail.vue#L251-L252`, `src/plugins/axios.js#L177-L196`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：choose-pic 内部的上传/COS 交互（组件侧重写 6 个接口）与 map-dialog 内部的地图 SDK 搜索选点逻辑未在本页切片展开，本页只描述其开关与回写数据。（`src/views/publish/companyShow/companyShowDetail.vue#L99-L101`）
