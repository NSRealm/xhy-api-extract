# `/column/classroomUpdate` — 平台版块 > 编辑视频课程

- **`pageId`**：`column__classroomUpdate` · **菜单域**：`column` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/column/classroom/classroomUpdate.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2778-L2785`

## 一、页面概览

「编辑视频课程」页（/column/classroomUpdate）位于「平台版块 -> 编辑视频课程」，是在线课堂课程的新增/编辑表单，内容类型分为视频（1）与课程链接（5）。URL query 的 id 决定新增还是编辑：有 id 时先拉 /admin/onlineClassroom/detail 回填表单，无 id 时预填发布时间并把免费时长默认置 300 秒；随后在同一 created 批次内拉取已发布栏目树 /admin/infoApp/category/categoryList。表单包含 135Editor 富文本简介、COS 配图上传、从视频当前帧截图配图（/resource/cos/snapshot）以及 video-select 视频选择器；「保存」以 publishStatus=0 提交草稿、「发布」以 1 提交，新增走 /admin/onlineClassroom/create、编辑走 /admin/onlineClassroom/update，成功后关闭当前标签页并回退上一页。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「平台版块 -> 编辑视频课程」进入；更常见的入口是「在线课堂」列表页（/column/classroom）的「添加视频课程」（无 query）与行内「编辑」（带 query.id）跳转。页内「编辑栏目」按钮跳转 /column/classroomCategory。已登录管理员也可直接通过 URL 访问。
- **URL 参数**：id=课程ID（来自 this.$route.query，源码第 169 行取值）：非空时按编辑处理并请求 /admin/onlineClassroom/detail 回填，提交时调用 /admin/onlineClassroom/update；为空时按新增处理，提交时调用 /admin/onlineClassroom/create

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/column/classroomUpdate`） · 静态隐藏：`False`
- 静态路由表中本路由未声明 hidden、也未配置 meta.adminPerm（src/router/index.js#L2778-L2785），因此不属于写死权限菜单
- 左侧导航显隐由 permission.js 的 getAddRoute 在拿到后端菜单数据后逐个子路由重算 child.meta.hidden（src/permission.js#L42-L44）：后端返回 /column/classroomUpdate 时菜单显示，未返回时隐藏；该计算只影响左侧导航展示，不影响路由注册与访问

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 whiteList 内且 requiresLogin=true，未登录访问会被 permission.js 重定向到 /login（src/permission.js#L158-L168）
- 登录后动态路由经 loadChamberRoutes 全量 addRoutes 注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截；本路由没有 adminPerm，不会重定向到 /dashboard/home，故不按后端菜单路径拦截 URL 直达（src/permission.js#L170-L178）

### 2.3 页内控件门控（`uiElementGuards`）
- 「课程费用」「免费时长」「课程简介」「课程视频」区块仅在 form.type === 1（视频）时显示；「免费时长」额外要求 form.memberFree*1 为真（v-if="form.memberFree*1 && form.type === 1"）（src/views/column/classroom/classroomUpdate.vue#L32-L59）
- 「课程链接」表单项仅在 form.type === 5（课程链接）时显示（v-if="form.type === 5"）（src/views/column/classroom/classroomUpdate.vue#L90-L92）
- 「截取配图」按钮仅在 form.videoUrl 非空时显示（v-if="form.videoUrl"），且处于 form.type === 1 的课程视频区块内（src/views/column/classroom/classroomUpdate.vue#L94-L113）
- 底部「保存」按钮仅在 !form.publishStatus 时显示，「发布」按钮始终显示，两者共用 :loading="loading"（src/views/column/classroom/classroomUpdate.vue#L118-L122）
- 「上传视频」按钮文案随 form.videoUrl 切换（form.videoUrl ? '重新上传' : '上传视频'）（src/views/column/classroom/classroomUpdate.vue#L109-L111）
- 发布时间使用 el-date-picker 并绑定 mixin 的 pickerOptionsToday，disabledDate 禁止选择晚于当前时间（src/common/mixin.js#L28-L32）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`allowlist`, `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 5 条关联后端路由中 4 条（/admin/infoApp/category/categoryList、/admin/onlineClassroom/detail、/admin/onlineClassroom/create、/admin/onlineClassroom/update）为 admin_required，需经 Spring Security AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；第 5 条 POST /resource/cos/snapshot（xhy-resource-service）为 allowlist 公开忽略路径 public_ignore_path，不进入 Token 校验链。全局 Axios 统一注入 shId / branchId 并附加 MD5 签名与 signTimeStamp 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：仅在 this.$route.query.id 非空时 → created 先取 let {id} = this.$route.query 赋给 this.id，再 this.id && this.getDetail()：getDetail 内 await classroomDetail({id: this.id}) 拉取课程详情，成功后再 await fullTask.getHtmlStr(res.description) 把 COS 文本地址还原为富文本 HTML（非地址字符串原样返回），最后遍历 this.form 的键回填 res[key]（值为真或 === false 时覆盖）。该调用未在 created 中 await，故与后续栏目请求按源码顺序同步发起。（覆盖 `callId`: column__classroomUpdate__c002__classroomDetail）；结果：编辑态表单被详情回填：form.memberFree 归一化为 1/0（1 会员免费、0 全部免费），若详情缺少 publishTime 则用 formatDateTime(new Date()) 兜底；errno !== 0 时只提示 errmsg 并 return，表单停留在默认值。 （证据：`src/views/column/classroom/classroomUpdate.vue#L168-L171`, `src/views/column/classroom/classroomUpdate.vue#L197-L209`, `src/utils/fullInput.js#L57-L68`）
2. **[created]** 条件：仅在 this.id 为空（新增课程）时 → 新增态预填默认值：this.form.publishTime = formatDateTime(new Date())；若 this.form.freeViewTime 为空则置为 300（秒）。；结果：新增表单默认发布时间为当前时间、免费时长为 300 秒，与「免费时长」提示「单位：秒 默认300」一致，可直接保存为草稿。 （证据：`src/views/column/classroom/classroomUpdate.vue#L173-L176`, `src/views/column/classroom/classroomUpdate.vue#L39-L49`）
3. **[created]** 条件：无条件 → 调用 newsCategoryList({shId: this.$getShId(), parentSn: 0, type: 2, publishStatus: 1}) 拉取栏目树供「课程栏目」级联选择；注意此页传 publishStatus: 1 且不传 online，与列表页 classroom.vue 的 online: false 不同。该请求与上一步详情请求之间没有 await 串行依赖，异步并发完成。（覆盖 `callId`: column__classroomUpdate__c001__newsCategoryList）；结果：this.categoryList = (res.data || []).filter(item => item.isList !== 2 || item?.list?.length)：普通栏目（isList !== 2）全部保留，列表型栏目（isList === 2）必须至少有一个子项才保留、子项为空则被过滤（已发布范围由请求参数 publishStatus: 1 限定，该 then 回调未再判断 res.errno）；级联以 value=categorySn、label=categoryName、children=list 渲染，占位「请选择栏目」。 （证据：`src/views/column/classroom/classroomUpdate.vue#L178-L186`, `src/views/column/classroom/classroomUpdate.vue#L4-L9`）

## 四、用户核心交互流

### 编辑课程栏目并跳转栏目管理页（`flow_go_category`）
- **触发入口**：`「课程栏目」表单项右侧「编辑栏目」按钮` / `@click="goCategory()"`（`src/views/column/classroom/classroomUpdate.vue#L10`）
  1. 条件：无条件 → goCategory()：this.$router.push({path: '/column/classroomCategory', query: {}}) 跳转栏目树维护页，不携带 query。 → 结果：离开当前编辑页进入「编辑课程栏目」；未提交的表单内容不会保留（本页未做草稿暂存）。 （`src/views/column/classroom/classroomUpdate.vue#L189-L195`）

### 切换内容类型（视频 / 课程链接）（`flow_switch_content_type`）
- **触发入口**：`「内容类型」下拉（选项：视频 / 课程链接）` / `v-model="form.type"（无 @change 处理器，纯双向绑定驱动条件渲染）`（`src/views/column/classroom/classroomUpdate.vue#L13-L18`）
- **前置条件**：form.type 默认值为 1（视频）
  1. 条件：仅在选中「视频」（form.type === 1）时 → 表单显示「课程费用」「免费时长」（需 form.memberFree*1 为真）、「课程简介」折叠面板（135Editor）、「课程视频」区块（含截取配图与上传视频按钮）；视频片段的 el-collapse 面板由 v-show="form.type === 1" 控制。 → 结果：课程以视频方式配置：可维护会员免费策略、免费时长、富文本简介、视频地址与配图。 （`src/views/column/classroom/classroomUpdate.vue#L32-L59`, `src/views/column/classroom/classroomUpdate.vue#L94-L115`）
  2. 条件：仅在选中「课程链接」（form.type === 5）时 → 仅显示「课程链接」文本域（v-if="form.type === 5"），同时隐藏课程费用、免费时长、课程简介与课程视频区块。 → 结果：课程以外部链接方式配置，提交时校验 courseLink 非空（submit 内 type === 5 分支）。 （`src/views/column/classroom/classroomUpdate.vue#L90-L92`, `src/views/column/classroom/classroomUpdate.vue#L298-L300`）

### 保存草稿或发布课程（`flow_save_or_publish`）
- **触发入口**：`底部「保存」/「发布」按钮` / `@click="submit(0)" / @click="submit(1)"`（`src/views/column/classroom/classroomUpdate.vue#L118-L122`）
- **前置条件**：「保存」仅在 !form.publishStatus 时显示（未发布课程），「发布」始终显示；依次校验：categorySn 非空、title 非空、thumbImg 非空；form.type === 1 时再校验 videoUrl 非空、freeViewTime 不小于 0、freeViewTime 不含小数点；form.type === 5 时校验 courseLink 非空
  1. 条件：仅在上述校验全部通过后 → submit(publishStatus)：置 this.loading = true，组 params = {...this.form, shId: this.$getShId(), publishStatus}，再 params.description = await fullTask.setCosUrl(params.description)（与旧值相同且已有 COS 地址时复用旧地址，否则调用 uploadRichTextContent 上传富文本），若 this.id 非空则补 params.id。 → 结果：富文本简介转换为 COS 文本地址后进入提交阶段，按钮进入 loading 态防止重复提交。 （`src/views/column/classroom/classroomUpdate.vue#L289-L311`, `src/utils/fullInput.js#L88-L104`）
  2. 条件：仅在 this.id 为空（新增课程）时 → await classroomCreate(params)：以 http.json 方式 POST /admin/onlineClassroom/create，参数含 shId、publishStatus（0 草稿 / 1 发布）与全部表单字段。（`callId`: column__classroomUpdate__c004__classroomCreate） → 结果：按 res.errno 弹 success/warning 提示并复位 loading；errno === 0 时执行 returnBack()（关闭当前标签页并回退上一页）。 （`src/views/column/classroom/classroomUpdate.vue#L313-L318`, `src/api/classroom.js#L7-L9`）
  3. 条件：仅在 this.id 非空（编辑课程）时 → await classroomUpdate(params)：以 http.json 方式 POST /admin/onlineClassroom/update，params 额外带 id=this.id，其余字段与新增一致。（`callId`: column__classroomUpdate__c005__classroomUpdate） → 结果：同样按 errno 提示并复位 loading，成功后 returnBack() 返回上一页；进入 catch 时仅 console.error 并复位 loading，不提示用户、不回退。 （`src/views/column/classroom/classroomUpdate.vue#L311-L322`, `src/api/classroom.js#L11-L13`）

### 上传课程配图（`flow_upload_image`）
- **触发入口**：`「课程配图」右侧「上传图片」按钮（el-upload 自定义 http-request）` / `:http-request="httpRequestCosVideoImg"，:on-success="res => videoImgSuccess(res)"`（`src/views/column/classroom/classroomUpdate.vue#L73-L78`）
- **前置条件**：el-upload 配置 show-file-list=false、action 为空，完全由 http-request 接管上传
  1. 条件：无条件 → httpRequestCosVideoImg({file, onSuccess})：调用 cosUploadFileObj({filePath: file, typeName: 'classroom', type: 'videoImg'}) 直传 COS，成功后 onSuccess(res) 触发模板里的 videoImgSuccess(res)，把返回值写入 this.form.thumbImg。 → 结果：课程配图缩略图（el-image，带 :preview-src-list 支持点击预览）立即显示新图；上传失败时 cosUploadFileObj 的 Promise 直接 reject 且该处无 catch（未捕获 rejection，不额外提示），onSuccess 不会被调用，thumbImg 保持不变。 （`src/views/column/classroom/classroomUpdate.vue#L211-L223`, `src/views/column/classroom/classroomUpdate.vue#L61-L78`）

### 从课程视频当前帧截取配图（`flow_capture_thumb`）
- **触发入口**：`「课程视频」区块内「截取配图」按钮` / `@click="getImgByVideo"`（`src/views/column/classroom/classroomUpdate.vue#L99-L101`）
- **前置条件**：form.type === 1 且 form.videoUrl 非空（按钮 v-if="form.videoUrl"）；二次确认弹窗文案：您确定要使用当前截图为配图吗？
  1. 条件：仅在 this.$refs['video'] 存在时 → getImgByVideo()：取 this.$refs['video']，不存在直接 return；video.pause() 暂停播放后以 seconds = Math.floor(video.currentTime) 取当前帧秒数，再 await this.$confirm('您确定要使用当前截图为配图吗？', '提示', {type: 'warning'})。 → 结果：确认后进入截图请求；若用户取消，await 抛出 reject 且无 try/catch，仅控制台报错、不发请求。 （`src/views/column/classroom/classroomUpdate.vue#L248-L257`）
  2. 条件：仅在截图请求返回 errno === 0 时 → this.getVideoImg(this.form.videoUrl, seconds)：以 Promise 包装调用 getVideoImg({videoUrl, seconds: seconds || 0})，最终请求 POST /resource/cos/snapshot（resource 基址），成功 resolve(res.data)。（`callId`: column__classroomUpdate__c003__getVideoImg） → 结果：返回的图片地址写入 this.form.thumbImg，并提示「截图成功！」，配图缩略图同步更新。 （`src/views/column/classroom/classroomUpdate.vue#L258-L259`, `src/views/column/classroom/classroomUpdate.vue#L271-L282`, `src/api/album.js#L4-L7`）

### 通过视频库上传/选择课程视频（`flow_upload_video`）
- **触发入口**：`「上传视频」/「重新上传」按钮` / `@click="uploadVideo"`（`src/views/column/classroom/classroomUpdate.vue#L109-L111`）
- **前置条件**：form.type === 1（视频类型），视频按钮位于 v-if="form.type === 1" 的区块内
  1. 条件：无条件 → uploadVideo()：this.$refs.videoSelect.open()；video-select 组件 open() 先 getVideoList()（getCosVideoList → GET /CosInfo/getVideoList，query 含 page/size/shId，外层用 RequestCacheDecorator 缓存），再把 videoVis 置 true 打开「选择视频」对话框。 → 结果：弹出「选择视频」对话框，展示 COS 视频库分页列表并提示「小程序只支持H264编码的视频，其他编码可能会卡顿，上传前请先转码」。 （`src/views/column/classroom/classroomUpdate.vue#L262-L264`, `src/components/contentDetail/videoSelect.vue#L94-L98`, `src/components/contentDetail/videoSelect.vue#L132-L140`, `src/api/album.js#L82-L84`）
  2. 条件：仅在点击「使用视频」并确认后 → 点击某个视频缩略触发 lookVideo(item) 打开「视频预览」，点「使用视频」经 $confirm('您确定要使用该视频吗？') 后 emit confirmImgUrl(url, videoSize)（同时 emit confirmImg 视频 HTML 片段，本页未监听）。 → 结果：父组件收到 confirmImgUrl 事件并携带视频地址与文件大小，弹窗关闭。 （`src/components/contentDetail/videoSelect.vue#L142-L165`, `src/components/contentDetail/videoSelect.vue#L110-L111`）
  3. 条件：仅在 this.form.thumbImg 为空时 → 父组件 confirmImgUrl(url)：this.form.thumbImg = this.form.thumbImg || await this.getVideoImg(url)（无配图时用新视频首帧截图补齐），随后 this.form.videoUrl = url。（`callId`: column__classroomUpdate__c003__getVideoImg） → 结果：视频地址写入 form.videoUrl 并渲染到 <video> 预览；已有配图时不会覆盖，无配图时自动截取首帧作为配图。 （`src/views/column/classroom/classroomUpdate.vue#L266-L269`, `src/views/column/classroom/classroomUpdate.vue#L124`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`底部「返回」按钮` / `@click="returnBack"`（`src/views/column/classroom/classroomUpdate.vue#L121`）
  1. 条件：无条件 → returnBack()：先 this.$closeTagView() 关闭当前标签页（内部 commit SET_NEED_REFRESH 并 dispatch delVisitedViews），再 this.$router.go(-1) 执行历史回退；提交成功（errno === 0）后也会自动调用同一方法。 → 结果：当前 tab 被移除并回退上一页（通常回到「在线课堂」/column/classroom 列表页），列表页重新进入时才会刷新到最新数据。 （`src/views/column/classroom/classroomUpdate.vue#L284-L287`, `src/views/column/classroom/classroomUpdate.vue#L316-L318`, `src/common/index.js#L250-L260`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `column__classroomUpdate__c001__newsCategoryList` | 初始化 | `GET /admin/infoApp/category/categoryList` | `ccf783395dc51fb1808de0d85041086b85fe6b8c15f8f66695d149002b4ee1a4` | - | `src/views/column/classroom/classroomUpdate.vue#L178-L183` |
| `column__classroomUpdate__c002__classroomDetail` | 初始化/加载 | `GET /admin/onlineClassroom/detail` | `156754d70f669e0d3f94f1b6350cec38eb525993bfcddec7497854d593d8e8f5` | - | `src/views/column/classroom/classroomUpdate.vue#L198` |
| `column__classroomUpdate__c003__getVideoImg` | getVideoImg | `POST /resource/cos/snapshot` | `8dcebd724e71bea1d09ce63f46843a0d433361be5bce868d61f17821a45e8099` | - | `src/views/column/classroom/classroomUpdate.vue#L274` |
| `column__classroomUpdate__c004__classroomCreate` | 保存 | `POST /admin/onlineClassroom/create` | `6d09a5f0b149ee340387315af8473d0ea3e88cee39015a81b37ca2a273753713` | - | `src/views/column/classroom/classroomUpdate.vue#L314` |
| `column__classroomUpdate__c005__classroomUpdate` | 保存 | `POST /admin/onlineClassroom/update` | `70dac59bd3559bbcc5a4939064df726730deedf2b926d932b5b4526a951d38c1` | - | `src/views/column/classroom/classroomUpdate.vue#L314` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `column__classroomUpdate__c002__classroomDetail` | `data.description` | `description` | 是 | - | `src/views/column/classroom/classroomUpdate.vue#L202` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__135Editor`（`src/components/135Editor.vue`，确定性：`conditional`）
  - `comp__components__contentDetail__videoSelect`（`src/components/contentDetail/videoSelect.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `column__classroomCategory`（参数：无，`src/views/column/classroom/classroomUpdate.vue#L191-L194`）
  - `go` → `-1`（参数：无，`src/views/column/classroom/classroomUpdate.vue#L286`）

## 七、副作用与异常边界

- **[file_upload_cos]** `src/api/cos.js#cosUploadFileObj（typeName=classroom, type=videoImg）`：课程配图通过 el-upload 的自定义 http-request 直传 COS，成功后把返回的图片地址写入 form.thumbImg，不经过后端业务接口。（`src/views/column/classroom/classroomUpdate.vue#L211-L223`, `src/api/cos.js#L39`）
- **[file_upload_cos]** `src/api/cos.js#uploadRichTextContent（typeName=fullInput, type=txt）`：提交时 fullTask.setCosUrl 把富文本简介上传为 COS 文本文件并换取地址；内容与旧值一致且已有 COS 地址时直接复用，不重复上传。（`src/utils/fullInput.js#L88-L104`, `src/api/cos.js#L209`, `src/views/column/classroom/classroomUpdate.vue#L309`）
- **[shared_component_open]** `comp__components__135Editor`：「课程简介（选填）」折叠面板内挂载 135Editor 富文本编辑器（id=editor、:config-open=false、:config-height=300、v-model=form.description），仅在 form.type === 1 时可见。（`src/views/column/classroom/classroomUpdate.vue#L51-L59`, `src/components/135Editor.vue#L1-L32`）
- **[shared_component_open]** `comp__components__contentDetail__videoSelect`：页面底部常驻挂载 video-select（ref=videoSelect，@confirmImgUrl=confirmImgUrl），由「上传视频/重新上传」按钮调用其 open() 打开「选择视频」对话框，负责 COS 视频库浏览、预览与选择。（`src/views/column/classroom/classroomUpdate.vue#L124`, `src/components/contentDetail/videoSelect.vue#L94-L98`）
- **[api_mutation]** `/admin/onlineClassroom/create`：新增课程：classroomCreate 以 http.json 方式提交 {...form, shId, publishStatus, description(COS 地址)}，成功后关闭标签页并回退上一页。（`src/views/column/classroom/classroomUpdate.vue#L311-L318`, `src/api/classroom.js#L7-L9`）
- **[api_mutation]** `/admin/onlineClassroom/update`：编辑课程：classroomUpdate 以 http.json 方式提交同结构参数并附带 id=this.id，成功后同样回退上一页。（`src/views/column/classroom/classroomUpdate.vue#L311-L318`, `src/api/classroom.js#L11-L13`）
- **[route_navigation]** `column__classroomCategory`：「编辑栏目」通过 this.$router.push({path: '/column/classroomCategory', query: {}}) 跳转栏目树维护页，跳转前不保存当前表单。（`src/views/column/classroom/classroomUpdate.vue#L189-L195`）
- **[route_navigation]** `this.$router.go(-1)`：「返回」按钮与提交成功回调都执行 router.go(-1) 历史回退（通常回到 /column/classroom），属浏览器历史回退而非命名路由跳转。（`src/views/column/classroom/classroomUpdate.vue#L284-L287`）
- **[vuex_write]** `Vuex:tagsView（SET_NEED_REFRESH / delVisitedViews）`：returnBack 中 $closeTagView() 先 commit SET_NEED_REFRESH 标记需要刷新，再 dispatch delVisitedViews 删除当前访问记录以关闭标签页。（`src/common/index.js#L250-L260`, `src/main.js#L55`）

- **边界/异常**：页内原有的 el-upload 视频上传（before-upload=handleBeforeUpload、http-request=requestCosVideo、on-success=handleSuccessVideo） → 模板中该段 el-upload 整块被注释（源码第 103–108 行），requestCosVideo / handleBeforeUpload / handleSuccessVideo 三个方法仍在脚本里但无任何绑定入口——属未绑定的死代码，不可达；视频上传实际统一走 video-select 弹窗。（`src/views/column/classroom/classroomUpdate.vue#L102-L114`, `src/views/column/classroom/classroomUpdate.vue#L225-L246`）
- **边界/异常**：getImgByVideo 时视频元素未渲染（this.$refs['video'] 为空） → getImgByVideo 首行 if (!video) return 直接返回，不弹确认框、不发 /resource/cos/snapshot。（`src/views/column/classroom/classroomUpdate.vue#L248-L250`）
- **边界/异常**：submit 校验不通过 → 分别提示「请选择课程栏目！」「请输入课程标题！」「请上传课程配图！」；type === 1 时再提示「请上传课程视频！」「免费时长不能小于0」「免费时长不能为小数」；type === 5 时提示「请输入课程链接！」，每种情况均直接 return，不发起创建/更新请求。（`src/views/column/classroom/classroomUpdate.vue#L289-L300`）
- **边界/异常**：/admin/onlineClassroom/detail 返回 errno !== 0 → this.$message.warning(res.errmsg) 后 return，表单保持 data() 初始值：本次是编辑态（id 非空），created 内 `if (!this.id)` 的预填分支未执行，publishTime 仍为空串、freeViewTime 也未置 300；已有输入不会被覆盖。（`src/views/column/classroom/classroomUpdate.vue#L197-L200`）
- **边界/异常**：创建/更新接口抛异常（进入 catch 分支） → 仅 console.error(e) 并复位 this.loading = false，既不弹提示也不 returnBack，页面停留在表单，用户可再次点击保存/发布。（`src/views/column/classroom/classroomUpdate.vue#L313-L322`）
- **边界/异常**：富文本简介上传失败（fullTask.setCosUrl → uploadRichTextContent reject） → params.description = await fullTask.setCosUrl(...)（源码第 309 行）位于第 313 行起的 try 之外，异常不会被 catch 捕获：不弹提交结果提示（最多只有底层请求自身的错误提示）、也不发起 create/update 请求，而第 302 行已置的 this.loading 不会被复位，保存/发布按钮持续处于 loading 状态（未捕获 rejection）。（`src/views/column/classroom/classroomUpdate.vue#L302-L322`, `src/views/column/classroom/classroomUpdate.vue#L309`, `src/utils/fullInput.js#L88-L104`, `src/api/cos.js#L209`）
- **边界/异常**：video-select 选择视频后触发 confirmImg 事件 → 组件使用视频时会同时 emit confirmImg（富文本 video HTML 片段）与 confirmImgUrl，但页面只监听 @confirmImgUrl，未监听 @confirmImg，因此本页不会向富文本简介插入视频节点。（`src/views/column/classroom/classroomUpdate.vue#L124`, `src/components/contentDetail/videoSelect.vue#L110-L111`）
- **边界/异常**：getVideoImg 请求返回 errno !== 0 → Promise 内部只执行 this.$message.warning(res.errmsg)，既未 resolve 也未 reject，外层 await this.getVideoImg(...) 会一直挂起，thumbImg/videoUrl 在第 3 步不会被赋值。（`src/views/column/classroom/classroomUpdate.vue#L271-L282`）
- **边界/异常**：栏目下拉的数据来源与其他页面不一致 → 本页以 publishStatus: 1 查询栏目（classroom.vue 用 online: false、classroomCategory.vue 用 online: false），故级联只展示已发布栏目；若协会尚未发布任何栏目，级联为空但「课程栏目」仍被标记为必填（label 带 required 样式），提交会被 submit 的 categorySn 校验拦截。（`src/views/column/classroom/classroomUpdate.vue#L178-L183`, `src/views/column/classroom/classroomUpdate.vue#L4-L8`, `src/views/column/classroom/classroomUpdate.vue#L290`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：135Editor（src/components/135Editor.vue）仅在 form.type === 1 的折叠面板内挂载，内部还包含 choose-pic / video-edit / jump-vis 三个弹窗与 cosUploadFileObj 上传能力，这些内部交互与请求未展开在本页 apiCalls 中。（`src/views/column/classroom/classroomUpdate.vue#L51-L59`, `src/components/135Editor.vue#L1-L32`）
- **[conditional_shared_component]**（`refId=None`）：video-select 组件内部的视频库请求（GET /CosInfo/getVideoList）与其自带的上传（cosUploadFileObj, typeName=ueditor）不在本页 apiCalls 内；页面只消费其 emit 的 confirmImgUrl，且该组件仅在 open() 时才拉取列表。（`src/components/contentDetail/videoSelect.vue#L94-L140`, `src/views/column/classroom/classroomUpdate.vue#L124`）
- **[runtime_dependent]**（`refId=None`）：fullTask.getHtmlStr / setCosUrl 的走向取决于 description 是否为 COS 文本地址（isFullInputTxtFile 判定）：非地址字符串原样返回，地址则在 getHtmlStr 中下载、在 setCosUrl 中经 uploadRichTextContent 上传。下载异常被 downloadFileAndReadAsString 内部 try/catch 吞掉并返回空串，getHtmlStr 不会停在 await；上传异常则让 setCosUrl reject，而 submit 中该 await（第 309 行）位于第 313 行起的 try/catch 之外，属未捕获 rejection，提交中断且 loading 停在 true。（`src/utils/fullInput.js#L5-L7`, `src/utils/fullInput.js#L57-L68`, `src/utils/fullInput.js#L88-L104`）
