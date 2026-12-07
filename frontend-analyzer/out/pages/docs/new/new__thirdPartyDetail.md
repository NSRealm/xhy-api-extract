# `/new/thirdPartyDetail` — 信息发布 > 编辑三方服务

- **`pageId`**：`new__thirdPartyDetail` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/publish/thirdParty/thirdPartyDetail.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L669-L677`

## 一、页面概览

「编辑三方服务」页（/new/thirdPartyDetail）是「信息发布 -> 编辑三方服务」下的隐藏二级路由，固定 type=2，用于新增或编辑单条第三方服务（企业展示）记录，并在记录待审核时提供「批准 / 拒绝」审核动作。记录 ID 来自 $route.query.id：有 id 时 created 并发发起 GET /admin/member/service/type/list 与 GET /admin/companyShow/detail 回填表单，无 id 即为新建模式。左侧菜单静态声明 hidden: true，但 permission.js 会按后端 res.path 重算 meta.hidden 覆盖该静态标记；路由准入只校验登录态与 meta.adminPerm。页面主体为共享组件 Editor（135Editor 富文本，绑定企业介绍）与 choose-pic 相册选图弹层，保存时先经 fullTask.setCosUrl 把富文本上传成 COS txt，再调用 /admin/companyShow/update（有 id）或 /admin/companyShow/create（无 id），成功后可确认返回上一页。

## 二、四层权限与入口约束

- **访问入口**：由「信息发布 -> 三方服务」列表页行内「审核/编辑」按钮 update(row) 携带 query.id 跳转，或顶部「添加服务」按钮 add() 无参跳转进入；也可由已登录管理员直接通过 URL 打开（左侧菜单通常不出现本页入口）。
- **URL 参数**：id=三方服务记录 ID（来自 this.$route.query.id，created 中读取；为空表示新建，非空才调用 requestDetail() 请求详情）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/thirdPartyDetail`） · 静态隐藏：`True`
- 静态路由 meta 声明 title: '编辑三方服务' 与 hidden: true（staticHidden: true），但未配置 meta.adminPerm，不在 permission.js 的 whiteList，也不属于任何硬编码隐藏名单。
- permission.js 第 42–44 行对该静态 hidden 做运行时重算：未设置 adminPerm 时 child.meta.hidden = !checkPathExistence(role, '/new', '/new/thirdPartyDetail')，即静态的 hidden: true 会被后端 res.path 判定结果覆盖——后端菜单返回 /new/thirdPartyDetail 时该项在左侧显示，未返回时隐藏；该计算只影响左侧导航显隐。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 免登录白名单内（whiteList 仅含 /printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）；permission.js 第 160–168 行要求 getShId()、getAdminId()、getAuthorization() 三者同时非空，任一为空即 next({path: '/login'})，未登录无法进入本页。
- 登录后 loadChamberRoutes 拉取协会详情并 router.addRoutes 全量注册 asyncRouterMap 动态路由；beforeEach 只按登录态与 to.matched 上的 meta.adminPerm 拦截，本路由无 adminPerm、无 proRouter 物理裁剪，已登录管理员可直接通过 URL 直达并手工拼接 query.id。

### 2.3 页内控件门控（`uiElementGuards`）
- 底部按钮组分两段互斥：`v-if="auditStatus !== 0"` 渲染「提交」(save()) 与「返 回」(returnBack)；`v-else`（auditStatus === 0 待审核）渲染「批准」(save(1))、「拒绝」(save(-1))、「返 回」(returnBack)；「提交」「批准」「拒绝」带 v-prevent-re-click 防重复点击，三枚按钮均无 :disabled 条件。
- 「企业配图」el-image 始终渲染（:src="thumbImg"、:preview-src-list="[thumbImg]"，fit="contain"）：error 插槽在图片加载失败时渲染，文案按 thumbImg 取值——为空显示「请上传图片」、有值显示「正在载入...」；placeholder 插槽（加载中状态）显示「加载中」；右侧「选择图片」按钮无 v-if / :disabled。
- 服务类型 el-select 选项由 typeList 循环渲染（:label="item.name"、:value="item.id"），typeList 为空时下拉无可选业务类型；旁边「编辑类型」按钮无 v-if。
- 右侧富文本容器渲染共享组件 Editor（:config-height="initialFrameHeight - 78"、:config-open="false"、v-model="companyBrief"），高度由 created 中 initialFrameHeight = window.innerHeight - 172 决定；页面根节点（模板第 2 行）声明了 element-loading-background="rgba(0, 0, 0, 0.8)" 与 element-loading-custom-class="member-loading-class-name"，但本页未绑定 v-loading，这两个属性当前不产生 loading 效果。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 4 处前端调用点全部命中后端契约（共 4 条路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 首先调用 setUeditorConfig()：把 initialFrameHeight 置为 window.innerHeight - 172，为右侧富文本编辑器预留可视高度，不发包。；结果：页面容器高度与 Editor 的 config-height（initialFrameHeight - 78）按窗口尺寸初始化，左栏表单与右栏编辑器同高。 （证据：`src/views/publish/thirdParty/thirdPartyDetail.vue#L150-L151`, `src/views/publish/thirdParty/thirdPartyDetail.vue#L160-L162`, `src/views/publish/thirdParty/thirdPartyDetail.vue#L77-L79`）
2. **[created]** 条件：无条件 → 同一 created 钩子继续调用 this.getServeTypeList()：serveTypeList({ shId: this.$getShId(), type: 2 }) 请求 GET /admin/member/service/type/list，填充「服务类型」下拉的 typeList；该调用未加 await，与后续详情请求并发完成。（覆盖 `callId`: new__thirdPartyDetail__c001__serveTypeList）；结果：errno !== 0 时 $message.warning(res.errmsg) 返回，下拉为空；成功则 this.typeList = res.data || []。 （证据：`src/views/publish/thirdParty/thirdPartyDetail.vue#L153`, `src/views/publish/thirdParty/thirdPartyDetail.vue#L164-L172`）
3. **[created]** 条件：仅在 this.$route.query.id 非空时 → 读取 this.id = this.$route.query.id，命中后调用 requestDetail()：getCompantShowDetail({ id: this.id }) 请求 GET /admin/companyShow/detail，并用 await fullTask.getHtmlStr(res.companyBrief) 把库里存放的 fullInput COS txt 下载还原为富文本 HTML 后写入 companyBrief。（覆盖 `callId`: new__thirdPartyDetail__c002__getCompantShowDetail）；结果：回填 auditStatus、companyAddress、companyBrief、companyName、jobName、mobile、thumbImg、serviceTypeId，并把 res.appId（JSON 字符串）解析为 appId / minaPath；auditStatus === 0 时底部按钮组切换为「批准 / 拒绝 / 返 回」。query.id 为空时短路，不发起该请求，页面进入新建模式。 （证据：`src/views/publish/thirdParty/thirdPartyDetail.vue#L155-L156`, `src/views/publish/thirdParty/thirdPartyDetail.vue#L175-L200`, `src/utils/fullInput.js#L57-L68`）

## 四、用户核心交互流

### 从编辑页进入三方服务类型管理（`flow_go_type_edit`）
- **触发入口**：`编辑类型` / `@click="goTypeEdit"`（`src/views/publish/thirdParty/thirdPartyDetail.vue#L15-L17`）
- **前置条件**：已登录且动态路由已注册
  1. 条件：无条件 → goTypeEdit() 执行 this.$router.push({ path: '/new/thirdPartyType' })，不携带当前记录的任何参数；返回本页后需重新加载表单。 → 结果：跳转到「信息发布 -> 三方服务类型」页（new__thirdPartyType）维护服务类型；本页已填内容未做持久化。 （`src/views/publish/thirdParty/thirdPartyDetail.vue#L202-L206`）

### 为企业配图选择图片（`flow_choose_pic`）
- **触发入口**：`选择图片` / `@click="_choosePic"`（`src/views/publish/thirdParty/thirdPartyDetail.vue#L60`）
- **前置条件**：企业配图项在 el-form 中标记为 class="required"，但「选择图片」按钮本身无禁用条件；chooseObj.vis 初始为 false，choose-pic 弹层仅在 vis 为真时渲染
  1. 条件：无条件 → _choosePic() 先把 chooseObj.list 清空，若 this.companyBrief 非空则用 getImgSrc(this.companyBrief) 提取富文本中已引用的图片地址回填 chooseObj.list，最后置 chooseObj.vis = true。 → 结果：打开共享选图组件的 el-dialog（title「选择图片」、append-to-body、:close-on-click-modal="false"），弹层内展示可用图片列表（列表为空时显示「暂无可用图片」）。本页未传 chooseType（组件默认 ''），首次打开时组件的 watch('chooseObj.vis') 会调用 getImgAllList() 发起「常用图片」列表请求（组件内部行为，未计入本页 apiCalls）；getAlbumImgList() 只在 chooseType === 'editor' 时触发，本页不会调用。 （`src/views/publish/thirdParty/thirdPartyDetail.vue#L278-L285`, `src/views/publish/thirdParty/thirdPartyDetail.vue#L95`, `src/components/choosePic/index.vue#L1-L4`, `src/components/choosePic/index.vue#L393-L404`, `src/components/choosePic/index.vue#L441-L451`）
  2. 条件：仅在选图组件内部双击图片（choose）或上传成功（uploadSuccess / uploadOriginalImageSuccess）时 → 子组件把 chooseObj.vis 置 false 并 $emit('chooseSuccess', 图片地址)：双击经 choose()、上传经 uploadSuccess() / uploadOriginalImageSuccess() 发 emit（组件内同样发 emit 的 optSnapshot() 供页面通过 ref 调用，本页未给 choose-pic 加 ref，故不可达）；父组件 chooseSuccess(item) 把该地址写入 this.thumbImg。 → 结果：左栏企业配图缩略图立即替换为所选图片，保存时作为 thumbImg 字段随业务请求提交。 （`src/views/publish/thirdParty/thirdPartyDetail.vue#L287-L289`, `src/components/choosePic/index.vue#L514-L515`, `src/components/choosePic/index.vue#L538-L539`, `src/components/choosePic/index.vue#L567-L568`, `src/components/choosePic/index.vue#L571-L574`）

### 提交保存或审核批准/拒绝三方服务（`flow_save`）
- **触发入口**：`「提交」/「批准」/「拒绝」` / `@click="save()" / @click="save(1)" / @click="save(-1)"`（`src/views/publish/thirdParty/thirdPartyDetail.vue#L82-L90`）
- **前置条件**：六项必填校验全部通过：serviceTypeId、companyName、companyAddress、mobile、thumbImg、companyBrief 均非空；companyBrief 需可上传到 COS（fullTask.setCosUrl → requestCosAuth + putObject）；「批准」「拒绝」仅在 auditStatus === 0（待审核）时出现，且 save(1) 会额外带 auditStatus=1 与 publishStatus=1
  1. 条件：无条件 → save(auditStatus) 依次做六项非空校验：`if (!this.serviceTypeId) return this.$message.warning('请选择服务类型！')`、`if (!this.companyName) return this.$message.warning('请输入企业名称！')`、`if (!this.companyAddress) return this.$message.warning('请输入企业地址！')`、`if (!this.mobile) return this.$message.warning('请输入联系方式！')`、`if (!this.thumbImg) return this.$message.warning('请上传企业配图！')`、`if (!this.companyBrief) return this.$message.warning('请输入发布内容！')`。 → 结果：任一必填为空即提示并 return，不发起任何请求，表单内容保留在当前页。 （`src/views/publish/thirdParty/thirdPartyDetail.vue#L209-L215`）
  2. 条件：无条件 → 校验通过后拼装 params（shId、companyName、companyAddress、mobile、companyBrief、thumbImg、serviceTypeId、type: 2），并把 appId 以 JSON.stringify({ appId: this.appId || '', minaPath: this.minaPath || '' }) 写入 params.appId；若 this.id 存在则追加 params.id，且 `if (auditStatus) params.auditStatus = auditStatus`、`if (auditStatus === 1) params.publishStatus = 1`；随后按 `this.id ? compantShowUpdate : compantShowCreate` 选定接口。（`callId`: new__thirdPartyDetail__c003__compantShowCreate, new__thirdPartyDetail__c004__compantShowUpdate） → 结果：编辑模式走 POST /admin/companyShow/update，新建模式走 POST /admin/companyShow/create；「批准」额外的 auditStatus=1 与 publishStatus=1 使记录审核通过并直接上线。 （`src/views/publish/thirdParty/thirdPartyDetail.vue#L217-L241`）
  3. 条件：无条件 → params.companyBrief = await fullTask.setCosUrl(params.companyBrief)：companyBrief 已是 fullInput COS 地址时直接复用，与上次载入的原文完全相同时复用旧 COS 地址，否则经 uploadRichTextContent 先 requestCosAuth 取临时凭证、再 cos.putObject 上传为 fullInput-<时间戳>.txt，返回 replaceCDN 后的地址。 → 结果：富文本 HTML 被转存为 COS 上的 txt 文件，业务接口只接收文件地址，避免大段 HTML 直接入库。 （`src/views/publish/thirdParty/thirdPartyDetail.vue#L243`, `src/utils/fullInput.js#L88-L104`, `src/api/cos.js#L209-L243`）
  4. 条件：无条件 → let res = await api(params)；`if (res.errno !== 0) return this.$message.warning(res.errmsg)`。 → 结果：errno !== 0 时弹出服务端 errmsg 并停留本页；网络层异常则由 axios 响应拦截器先弹「后台不能连接，请检查网络或联系协会易系统管理员」再 reject，save() 未接 .catch、也未包 try/catch，故该步以未处理的 Promise rejection 结束、不进入返回确认；成功则进入下一步的返回确认。 （`src/views/publish/thirdParty/thirdPartyDetail.vue#L244-L245`, `src/plugins/axios.js#L177-L195`）
  5. 条件：仅在保存成功（errno === 0）后 → await this.$confirm('操作成功， 是否返回上一级？', '提示', { type: 'success', confirmButtonText: '返回上级', cancelButtonText: '取消' })，用户点「返回上级」后调用 this.returnBack()。 → 结果：确认后关闭当前页签并回退到上一页（通常为「信息发布 -> 三方服务」列表，new__thirdParty）；点「取消」则留在编辑页，数据已保存但页面不跳转。 （`src/views/publish/thirdParty/thirdPartyDetail.vue#L247-L253`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返 回` / `@click="returnBack"`（`src/views/publish/thirdParty/thirdPartyDetail.vue#L84`, `src/views/publish/thirdParty/thirdPartyDetail.vue#L89`）
- **前置条件**：该按钮在两组按钮中均渲染（auditStatus !== 0 时与「提交」并列，auditStatus === 0 时与「批准」「拒绝」并列），无禁用条件
  1. 条件：无条件 → returnBack() 先 this.$closeTagView() 关闭当前多页签（Vuex tagsView 记录），再 this.$router.go(-1) 返回上一页。 → 结果：回退到来源页；若本页是直接通过 URL 打开且无历史上一页，go(-1) 不会离开当前页（原页面保持不动）。 （`src/views/publish/thirdParty/thirdPartyDetail.vue#L273-L276`, `src/common/index.js#L250-L260`, `src/main.js#L55`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `new__thirdPartyDetail__c001__serveTypeList` | getServeTypeList | `GET /admin/member/service/type/list` | `d6a42d619345a3b538302646c7828c7bb5c2a43b0c8a97f4a731eac78ac75851` | - | `src/views/publish/thirdParty/thirdPartyDetail.vue#L165-L168` |
| `new__thirdPartyDetail__c002__getCompantShowDetail` | requestDetail | `GET /admin/companyShow/detail` | `985c0210f8bd1e0e742c182c503494952609523a8b578351f05d21172fdef791` | - | `src/views/publish/thirdParty/thirdPartyDetail.vue#L176` |
| `new__thirdPartyDetail__c003__compantShowCreate` | 批准 | `POST /admin/companyShow/create` | `10da54589df269f9f362b051d70d82bd4ada28426780feccf91792ec40b78655` | else of if (this.id) | `src/views/publish/thirdParty/thirdPartyDetail.vue#L244` |
| `new__thirdPartyDetail__c004__compantShowUpdate` | 批准 | `POST /admin/companyShow/update` | `27ed26c8732cb4a21da77a9df1405705e99a5d08ebbd78e1e2fc032c9a6855c1` | if (this.id) | `src/views/publish/thirdParty/thirdPartyDetail.vue#L244` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `new__thirdPartyDetail__c002__getCompantShowDetail` | `data.auditStatus` | `auditStatus` | 是 | - | `src/views/publish/thirdParty/thirdPartyDetail.vue#L180` |
| `new__thirdPartyDetail__c002__getCompantShowDetail` | `data.companyAddress` | `companyAddress` | 是 | - | `src/views/publish/thirdParty/thirdPartyDetail.vue#L181` |
| `new__thirdPartyDetail__c002__getCompantShowDetail` | `data.companyBrief` | `companyBrief` | 是 | - | `src/views/publish/thirdParty/thirdPartyDetail.vue#L182` |
| `new__thirdPartyDetail__c002__getCompantShowDetail` | `data.companyName` | `companyName` | 是 | - | `src/views/publish/thirdParty/thirdPartyDetail.vue#L183` |
| `new__thirdPartyDetail__c002__getCompantShowDetail` | `data.jobName` | `jobName` | 是 | - | `src/views/publish/thirdParty/thirdPartyDetail.vue#L184` |
| `new__thirdPartyDetail__c002__getCompantShowDetail` | `data.mobile` | `mobile` | 是 | - | `src/views/publish/thirdParty/thirdPartyDetail.vue#L185` |
| `new__thirdPartyDetail__c002__getCompantShowDetail` | `data.thumbImg` | `thumbImg` | 是 | - | `src/views/publish/thirdParty/thirdPartyDetail.vue#L186` |
| `new__thirdPartyDetail__c002__getCompantShowDetail` | `data.serviceTypeId` | `serviceTypeId` | 是 | - | `src/views/publish/thirdParty/thirdPartyDetail.vue#L187` |
| `new__thirdPartyDetail__c002__getCompantShowDetail` | `data.appId` | `appId` | 是 | - | `src/views/publish/thirdParty/thirdPartyDetail.vue#L190` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__135Editor`（`src/components/135Editor.vue`，确定性：`confirmed`）
  - `comp__components__choosePic__index`（`src/components/choosePic/index.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `new__thirdPartyType`（参数：无，`src/views/publish/thirdParty/thirdPartyDetail.vue#L203-L205`）
  - `go` → `-1`（参数：无，`src/views/publish/thirdParty/thirdPartyDetail.vue#L275`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__135Editor`：右侧企业介绍区渲染共享组件 Editor（src/components/135Editor.vue），以 v-model 双向绑定 companyBrief，:config-height="initialFrameHeight - 78"、:config-open="false"；其内部编辑、图片粘贴与工具栏能力未在本页入口切片展开。（`src/views/publish/thirdParty/thirdPartyDetail.vue#L77-L79`, `src/views/publish/thirdParty/thirdPartyDetail.vue#L104-L105`）
- **[shared_component_open]** `comp__components__choosePic__index`：通过 _choosePic 把 chooseObj.vis 置 true 打开 choose-pic 选图 el-dialog（:chooseObj、:type="{ large: 'chamber', small: 'company' }", @chooseSuccess=chooseSuccess）；该组件内部另有契约统计的 6 个相册/文件接口（getAlbumImgList、getFileListByShId、updateRemark、classificationList、addPhoto、addAlbum），源码中还引用了 addCommonlyUsedList / removeCommonlyUsedList 用于常用图片增删，均未在本页展开。（`src/views/publish/thirdParty/thirdPartyDetail.vue#L95`, `src/views/publish/thirdParty/thirdPartyDetail.vue#L278-L289`, `src/components/choosePic/index.vue#L3-L25`）
- **[file_upload_cos]** `src/api/cos.js#uploadRichTextContent（fullInput/时间戳.txt）`：保存时 fullTask.setCosUrl 走 uploadRichTextContent：先 requestCosAuth({ shId, typeName, fileName }) 取临时凭证，再 cos.putObject 上传完整富文本 txt，返回经 replaceCDN 处理的 CDN 地址后随业务请求提交；若内容未变则复用上次的 COS 地址。（`src/views/publish/thirdParty/thirdPartyDetail.vue#L243`, `src/utils/fullInput.js#L88-L104`, `src/api/cos.js#L209-L243`）
- **[route_navigation]** `new__thirdPartyType、new__thirdParty、$router.go(-1)`：「编辑类型」goTypeEdit() push /new/thirdPartyType；「返 回」与保存成功后的确认 returnBack() 执行 $closeTagView() + this.$router.go(-1) 回退上一页（来源通常为 new__thirdParty 列表）。（`src/views/publish/thirdParty/thirdPartyDetail.vue#L202-L206`, `src/views/publish/thirdParty/thirdPartyDetail.vue#L273-L276`）
- **[vuex_write]** `Vuex:tagsView.visitedViews / SET_NEED_REFRESH`：$closeTagView() 内部先 store.commit('SET_NEED_REFRESH', true)，再 dispatch('delVisitedViews', 当前路由)，把本页从多页签访问记录中移除；该全局方法在 main.js 挂到 Vue.prototype.$closeTagView。（`src/common/index.js#L250-L260`, `src/main.js#L55`）

- **边界/异常**：URL 未携带 query.id（新建模式） → created 中 `this.id && this.requestDetail()` 因 id 为空字符串短路，不请求 /admin/companyShow/detail；auditStatus 保持 data 初值 ''，底部按 `auditStatus !== 0` 显示「提交」与「返 回」；save() 走 compantShowCreate 新建记录，且不会带 params.id / auditStatus / publishStatus。（`src/views/publish/thirdParty/thirdPartyDetail.vue#L138-L143`, `src/views/publish/thirdParty/thirdPartyDetail.vue#L155-L156`, `src/views/publish/thirdParty/thirdPartyDetail.vue#L235-L241`）
- **边界/异常**：详情接口返回 auditStatus === 0（待审核） → 底部按钮组切换为「批准」save(1)、「拒绝」save(-1)、「返 回」；save(1) 时 params.auditStatus = 1 且 params.publishStatus = 1（审核通过并上线），save(-1) 只带 params.auditStatus = -1（不追加 publishStatus）。（`src/views/publish/thirdParty/thirdPartyDetail.vue#L82-L90`, `src/views/publish/thirdParty/thirdPartyDetail.vue#L235-L239`）
- **边界/异常**：保存成功后返回确认框点「取消」 → await this.$confirm(...) 以 reject 结束，save() 后续的 this.returnBack() 不执行，页面停留在编辑态且不关闭页签；save() 未包 try/catch 也未对该 await 接 .catch，这次拒绝成为未处理的 Promise rejection（无二次提示）；数据已在服务端保存，但列表需手动返回后才会看到最新状态。（`src/views/publish/thirdParty/thirdPartyDetail.vue#L247-L253`）
- **边界/异常**：详情返回的 res.appId 不是合法 JSON → JSON.parse(res.appId) 抛错被 catch 捕获并 console.error(e)，appId 与 minaPath 保持空字符串，其余字段（含 companyBrief 富文本）正常回填；保存时会以空值重写 appId 字符串。（`src/views/publish/thirdParty/thirdPartyDetail.vue#L189-L195`, `src/views/publish/thirdParty/thirdPartyDetail.vue#L228-L233`）
- **边界/异常**：详情接口 errno !== 0 → requestDetail 直接 $message.warning(res.errmsg) 返回，左侧表单保持空值（companyName 等为空字符串）、auditStatus 仍为初始 ''，底部按 `auditStatus !== 0` 显示「提交」与「返 回」，但提交时会因必填为空被拦下。（`src/views/publish/thirdParty/thirdPartyDetail.vue#L176-L180`, `src/views/publish/thirdParty/thirdPartyDetail.vue#L209-L215`）
- **边界/异常**：富文本里只剩空标签（如 <p><br></p>）未填有效内容 → 第 6 条校验只看 `!this.companyBrief`，非空即通过，页面未调用 isEmptyRichText 判空；空标签内容会被 setCosUrl 上传成 COS txt 并正常提交。（`src/views/publish/thirdParty/thirdPartyDetail.vue#L215`, `src/views/publish/thirdParty/thirdPartyDetail.vue#L243`, `src/utils/fullInput.js#L10-L23`）
- **边界/异常**：保存前的 COS 转存失败（fullTask.setCosUrl 内 requestCosAuth 或 putObject 回调报错） → uploadRichTextContent 以 reject 结束、setCosUrl 随之 reject，save() 在 `params.companyBrief = await fullTask.setCosUrl(...)` 处抛出：不会发起 /admin/companyShow/create|update，也不会弹成功确认框；这两处失败分支都只 reject（requestCosAuth 额外 console.error("获取上传凭证失败：")），本身不弹 $message 提示（网络层失败仍会由 axios 响应拦截器统一提示），save() 未接 .catch 成为未处理的 Promise rejection，已填表单仍留在页面上。（`src/views/publish/thirdParty/thirdPartyDetail.vue#L241-L245`, `src/utils/fullInput.js#L88-L104`, `src/api/cos.js#L209-L243`）
- **边界/异常**：模板未绑定的方法 changeBranch()、selectChange(val)、uploadSuccess(res) → 三个方法仅定义在 methods 中，模板里没有任何 @change / @click / @success 入口调用它们（页面上已不存在分会切换与会员选择器），属不可达死代码：changeBranch 只清空 currentMember，selectChange 会覆盖 jobName/companyName/mobile/companyAddress，uploadSuccess 只会写 thumbImg；即便后续补回入口也需自行接回模板。（`src/views/publish/thirdParty/thirdPartyDetail.vue#L256-L271`, `src/views/publish/thirdParty/thirdPartyDetail.vue#L150-L157`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：共享组件 Editor（135Editor 富文本）与 choose-pic（相册选图，契约统计内部含 getAlbumImgList / getFileListByShId / updateRemark / classificationList / addPhoto / addAlbum 六个接口，源码另有 addCommonlyUsedList / removeCommonlyUsedList 常用图片增删接口）的内部交互未在本页入口切片展开；本页只负责用 chooseObj.vis 打开弹层并把 chooseSuccess 回调结果写入 thumbImg，编辑器内容通过 v-model 同步到 companyBrief。（`src/views/publish/thirdParty/thirdPartyDetail.vue#L77-L79`, `src/views/publish/thirdParty/thirdPartyDetail.vue#L95`, `src/views/publish/thirdParty/thirdPartyDetail.vue#L278-L289`）
