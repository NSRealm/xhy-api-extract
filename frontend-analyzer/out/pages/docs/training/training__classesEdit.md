# `/training/classesEdit` — 在线培训 > 课程内容

- **`pageId`**：`training__classesEdit` · **菜单域**：`training` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/onlineTraining/classesEdit.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3038-L3046`

## 一、页面概览

「课程内容编辑」页（/training/classesEdit）由「课程内容」列表页的「添加 / 编辑」按钮进入，按 query.type 在视频 / 腾讯会议 / 公众号视频 / 文件四套表单分支间切换，负责内容标题、配图、发布时间、视频或公众号链接、附件、必修/选修、学时、随堂练习与视频介绍富文本的录入。左侧菜单显隐由后端 res.path 动态重算（只影响导航展示），登录后 URL 直达不被后端菜单路径拦截。核心能力包括 COS 直传封面/附件、通过 video-select 从视频库选片或上传 mp4、从视频当前帧截取封面、题库多选随堂练习，以及保存/保存并上线时的分支必填校验与引用同步确认；保存接口一旦正常返回（即使 errno !== 0 的业务失败）与「返 回」都会先关闭当前标签页再 router.go(-1)，只有保存请求 reject 时停在原页。本页直连契约命中的 10 条接口覆盖 /admin/questionnaire/questionnaireList、/resource/cos/snapshot、/admin/CosInfo/getFileInfo、/admin/training/courseDetail 以及 /admin/training/onlineClassroom/detail|create|update 与 /admin/tencentMeeting/detail|create|update；页面挂载共享组件 135Editor（视频介绍）与 video-select（视频库选择）。

## 二、四层权限与入口约束

- **访问入口**：从「课程内容」列表页（/training/classes）右上角「添加」或行内「编辑」跳转而来——列表页 update() 以 query {id, type, isEduc[, courseId]} push 到 /training/classesEdit；已登录管理员也可直接通过 URL 访问（无 id 时为新增模式，无 courseId 时跳过课程引用信息查询）。
- **URL 参数**：id=内容 ID（this.formObj.id；存在即编辑模式，决定 getDetail 拉详情、内容类型下拉被 :disabled=「!!formObj.id」锁定、保存走 update 而非 create）；type=内容类型（Number(type) 赋给 formObj.type：1 视频 / 2 腾讯会议 / 3 公众号视频 / 4 文件，决定表单分支与底部按钮组）；courseId=所属课程 ID（this.courseId；query 未带时用课时详情返回的 res.courseId 兜底，用于加载课程引用信息与保存时提交 courseId / subjectId）；isEduc=继续教育标记（this.isEduc = Boolean((isEduc || 0)*1)，为真时隐藏「腾讯会议」类型选项与必填的「课程学时」）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/training/classesEdit`） · 静态隐藏：`True`
- 本页在异步路由表 asyncRouterMap 中声明了 meta.hidden: true（staticHidden），未配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内
- permission.js 第 42-44 行在登录后按后端返回的角色路径重算 child.meta.hidden：无 adminPerm 的路由取 !checkPathExistence(role, 父路径, /training/classesEdit)，即后端下发该菜单路径时左侧菜单显示、未下发时隐藏（仅决定导航显隐，不影响路由注册与 URL 直达）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由未列入 whiteList 且 requiresLogin 为 true：缺少 shId / adminId / Authorization 时 beforeEach 直接 next({path: '/login'}) 重定向登录页
- 登录后 loadChamberRoutes 拉取协会详情并 router.addRoutes 全量注册动态路由，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截；本路由无 meta.adminPerm，因此不按后端菜单路径拦截 URL 直达，菜单路径只作用于第一层左侧导航显隐，也不存在 proRouter 物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 整页主体包在 v-if=`isLoad` 的根 div 内，isLoad 直到 created 末尾（详情与引用信息均 await 完成后）才置 true，因此首屏先空白再一次性渲染表单
- 内容类型下拉带 :disabled=`!!formObj.id`：编辑既有内容时类型不可修改；其中「腾讯会议」选项受 v-if=`!isEduc` 控制
- 表单项按类型分支：配图项 v-if=`formObj.type === 2 || formObj.type === 4`；视频封面项 v-if=`formObj.type !== 4`；「腾讯会议」专属块（结束时间 / 腾讯会议ID / 会议终端）v-if=`formObj.type === 2`，其余表单项在 v-else 分支内再按 `formObj.type === 1`、`formObj.type === 3`、`formObj.type !== 4` 细分
- 「课程学时」为必填项且仅在 v-if=`(formObj.type === 1 || formObj.type === 4) && !formObj.isChoice && !isEduc` 时出现（选修内容与继续教育场景不录入学时）
- 附件上传控件 v-if=`(!attachmentList.length && formObj.type === 4) || (formObj.type === 1 && attachmentList.length < 9)`：文件类型只允许 1 个附件，视频类型最多 9 个；附件为空时显示占位文案「请上传文件或者压缩包文件」
- 视频介绍富文本编辑器 Editor（135Editor）仅在 v-if=`formObj.type === 1` 时挂载，绑定 :config-height=500、v-model=formObj.videoDesc
- 「截取封面」按钮 v-if=`formObj.videoUrl`（仍需先有视频元素）；「上传视频 / 重新上传」按钮文案随 formObj.videoUrl 切换
- 底部按钮按类型分流：`[1,3,4].includes(formObj.type)` 时渲染「保存并上线」与「返 回」，`formObj.type === 2` 时渲染 meetingUpdate 版本；「保存」按钮仅在 v-if=`formObj.publishStatus === 0`（未发布）时出现，且所有保存按钮带 v-preventReClick 防重复点击
- 顶部「内容引用」告警 v-if=`contentSourceTitle || refCount > 0`，提示内容引用自哪个课程、被多少门课程引用

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：10 · 观测鉴权级别：`allowlist`, `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 10 处前端调用点全部命中后端契约（共 10 条路由，属跨 2 个后端服务：`xhy-api`（9 条）、`xhy-resource-service`（1 条）），鉴权级别为混合模式（`allowlist`、`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`），既有需校验 Bearer Token 身份的受保护路由，也包含免登录放行/认证忽略路由。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 从 this.$route.query 解构 id / type / courseId / isEduc：`if(id) this.formObj.id = id`、`if(type) this.formObj.type = Number(type)`、this.courseId = courseId || ''、this.isEduc = Boolean((isEduc || 0)*1)，决定后续走编辑模式还是新增模式，以及渲染哪一支表单。；结果：表单初值确定（默认 type=1 视频、publishStatus=0、meetingMode=1、isChoice=false、freeViewTime=0），编辑模式下内容类型下拉被锁定。 （证据：`src/views/onlineTraining/classesEdit.vue#L285-L290`, `src/views/onlineTraining/classesEdit.vue#L228-L261`, `src/views/onlineTraining/classesEdit.vue#L14-L20`）
2. **[created]** 条件：仅在 `id` 非空时执行 `id && await this.getDetail()`（串行 await，后续步骤需等其完成） → getDetail() 按 formObj.type 选择详情接口（`this.formObj.type === 2 ? tencentMeetingDetail : trainingClassroomDetail`），以 id=formObj.id 请求 GET /admin/tencentMeeting/detail 或 /admin/training/onlineClassroom/detail；errno !== 0 时 $message.warning 并 return；成功后先 `res.videoDesc = await fullTask.getHtmlStr(res.videoDesc)`（COS txt 富文本下载解析成 HTML），再把详情逐字段回填 formObj（跳过 type），并对 publishStatus / publishTime / meetingMode / isChoice / exerciseQuestionnaire 做默认值兜底；`if (!this.courseId) this.courseId = res.courseId || ''` 用课时详情里的课程 id 兜底。（覆盖 `callId`: training__classesEdit__c003__tencentMeetingDetail, training__classesEdit__c004__trainingClassroomDetail）；结果：编辑模式下表单回显既有内容；exerciseQuestionnaire 由字符串 split(',') → 过滤空项 → 转数字数组，供随堂练习多选回显。 （证据：`src/views/onlineTraining/classesEdit.vue#L291`, `src/views/onlineTraining/classesEdit.vue#L394-L422`, `src/utils/fullInput.js#L57-L68`）
3. **[created]** 条件：仅在 getDetail 续段满足 `!Number(this.formObj.videoSize) && this.formObj.videoUrl` 时（老数据缺视频大小） → getFileInfo({url: this.formObj.videoUrl}) 请求 GET /admin/CosInfo/getFileInfo，`|| {}` 兜底后取 fileInfo.storageSize 写回 this.formObj.videoSize。（覆盖 `callId`: training__classesEdit__c005__getFileInfo）；结果：补齐视频文件大小（列表页「视频大小」列使用）；无 storageSize 时 videoSize 为 0。 （证据：`src/views/onlineTraining/classesEdit.vue#L415-L418`）
4. **[created]** 条件：无条件调用 `await this.loadCourseReferenceInfo()`，但方法首行 `if (!this.courseId) return;` 使 courseId 为空时不发包 → loadCourseReferenceInfo() 以 courseId=this.courseId 调用 GET /admin/training/courseDetail，errno === 0 时读取 res.data?.refCount 与 res.data?.contentSourceTitle 写入 this.refCount / this.contentSourceTitle。（覆盖 `callId`: training__classesEdit__c006__courseDetail）；结果：顶部引用告警展示「本课程内容引用自 X」或「该内容被 N 门课程引用，修改会同步到全部」，refCount 成为保存前同步确认的触发条件。 （证据：`src/views/onlineTraining/classesEdit.vue#L292`, `src/views/onlineTraining/classesEdit.vue#L428-L434`, `src/views/onlineTraining/classesEdit.vue#L3-L9`）
5. **[created]** 条件：无条件（created 末尾 `this.isLoad = true` 后立即 `this.getBank()`，未 await） → 先置 isLoad = true 让整页主体（v-if=`isLoad`）渲染，再调用 getBank()：以 {page: 1, limit: 1000000, shId: this.$getShId(), type: 1} 请求 GET /admin/questionnaire/questionnaireList（未 await，与页面渲染并发完成），成功后 this.bankList = res.data.list || []。（覆盖 `callId`: training__classesEdit__c001__questionList）；结果：随堂练习多选下拉（v-if=`formObj.type === 1`）获得题库选项；errno !== 0 时仅 $message.warning，bankList 为空。 （证据：`src/views/onlineTraining/classesEdit.vue#L294-L295`, `src/views/onlineTraining/classesEdit.vue#L305-L316`, `src/views/onlineTraining/classesEdit.vue#L173-L178`）

## 四、用户核心交互流

### 切换内容类型（视频 / 腾讯会议 / 公众号视频 / 文件）（`flow_change_type`）
- **触发入口**：`「内容类型」下拉（请选择类型）` / `v-model=「formObj.type」纯响应式切换（无 @change），并受 :disabled=「!!formObj.id」约束`（`src/views/onlineTraining/classesEdit.vue#L13-L21`）
- **前置条件**：仅在新增模式可用（formObj.id 为空）；编辑模式下拉被禁用；「腾讯会议」选项受 !isEduc 控制
  1. 条件：无条件 → 选择类型后 formObj.type 变化触发重渲染：「腾讯会议」专属块（结束时间 / 腾讯会议ID / 会议终端）按 `formObj.type === 2` 显示，其余表单项进入 v-else 分支；配图项按 `formObj.type === 2 || formObj.type === 4`、视频封面项按 `formObj.type !== 4`、视频文件项按 `formObj.type === 1`、公众号链接项按 `formObj.type === 3`、免费时长按 `formObj.type === 1`、是否选修与附件按 `formObj.type === 1 || formObj.type === 4` 分别显隐；底部按钮组同步切到 `[1,3,4].includes(formObj.type)` 或 `formObj.type === 2` 分支。 → 结果：切到视频（type=1）时右侧挂载 135Editor 富文本编辑器（v-if=`formObj.type === 1`）用于视频介绍；切到其他类型时编辑器卸载。 （`src/views/onlineTraining/classesEdit.vue#L26-L40`, `src/views/onlineTraining/classesEdit.vue#L52-L70`, `src/views/onlineTraining/classesEdit.vue#L118-L141`, `src/views/onlineTraining/classesEdit.vue#L182-L185`, `src/views/onlineTraining/classesEdit.vue#L188-L199`）

### 上传内容配图（COS 直传）（`flow_cover_upload`）
- **触发入口**：`「上传图片」按钮（el-upload）` / `:http-request=「httpRequestCosVideoImg」、:before-upload=「beforeUploadMixin」、:on-success 回写 formObj.thumbImg`（`src/views/onlineTraining/classesEdit.vue#L32-L38`, `src/views/onlineTraining/classesEdit.vue#L100-L106`）
- **前置条件**：配图/封面表单项已渲染：腾讯会议（type=2）与文件（type=4）显示「配图」，视频（type=1）与公众号视频（type=3）显示「视频封面」（视频封面项所在的 v-else 已排除 type=2）；上传前按 acceptImgMixin（image/gif、image/jpeg、image/png、image/jpg、image/bmp）与 20MB 上限校验
  1. 条件：无条件（选中文件后先执行 before-upload） → beforeUploadMixin(file) 校验 file.type 是否在 acceptImgMixin 白名单内，超限或格式不符分别提示「上传图片只能是 JPG/JPEG/PNG/BMP/GIF 格式！」或「单张照片不能超过20M！」并返回 false 中止上传。 → 结果：校验通过才进入实际上传。 （`src/common/mixin.js#L433-L444`）
  2. 条件：仅在 before-upload 未拦截时 → httpRequestCosVideoImg 调用 cosUploadFileObj({filePath: file, typeName: 'trainingClass', type: 'thumbImg'}) 直传 COS；成功后 onSuccess(res)，由模板 :on-success 把返回值写入 formObj.thumbImg。 → 结果：封面图落库为 COS 地址并即时预览；保存时该字段为必填（缺少会提示「请上传视频封面！」/「请上传文件配图！」/「请上传课程配图！」）。 （`src/views/onlineTraining/classesEdit.vue#L377-L385`, `src/views/onlineTraining/classesEdit.vue#L455-L457`, `src/api/cos.js#L39-L41`）

### 上传与删除课程附件（`flow_attachment`）
- **触发入口**：`「上传」按钮（el-upload）与附件行内「删除」按钮` / `:http-request=「httpRequestCosPDF」、:on-success=「uploadSuccessPDF」、@click=「del(index)」`（`src/views/onlineTraining/classesEdit.vue#L143-L161`）
- **前置条件**：附件表单项仅在 `formObj.type === 1 || formObj.type === 4` 时显示；上传按钮可见条件 `(!attachmentList.length && formObj.type === 4) || (formObj.type === 1 && attachmentList.length < 9)`
  1. 条件：无条件（选中文件后先执行 before-upload） → beforeUploadFileMixin(file) 按 fileExtMapMixin 校验扩展名，不在白名单时提示「抱歉，暂不支持该文件类型的上传！」并返回 false；acceptFileMixin 声明 doc/docx/ppt/pptx/xls/xlsx/pdf/zip/7z/rar 等可选项。 → 结果：仅允许受支持的文件类型进入上传。 （`src/common/mixin.js#L471-L479`, `src/common/mixin.js#L213`）
  2. 条件：仅在类型校验通过时 → httpRequestCosPDF 调用 cosUploadFileObj({filePath: file, typeName: 'trainingClass', type: 'attachment'}) 上传，成功后 onSuccess(res) → uploadSuccessPDF(res) 执行 this.attachmentList = [...this.attachmentList, res]，由 computed 的 setter 拼成逗号分隔的 formObj.attachment。 → 结果：附件追加到列表；文件类型只有 1 个附件时上传按钮随即隐藏，视频类型累计到 9 个后隐藏。 （`src/views/onlineTraining/classesEdit.vue#L318-L330`, `src/views/onlineTraining/classesEdit.vue#L264-L283`, `src/views/onlineTraining/classesEdit.vue#L157-L161`）
  3. 条件：仅在附件行内点击「删除」时 → del(index) 对 attachmentList 副本执行 splice(index, 1) 后重新赋值，触发 computed setter 回写 formObj.attachment（文件类型删空后又可重新上传）。 → 结果：附件从表单与列表中移除，保存时按剩余附件提交。 （`src/views/onlineTraining/classesEdit.vue#L387-L392`, `src/views/onlineTraining/classesEdit.vue#L146-L155`）

### 从视频库上传或选择视频（`flow_pick_video`）
- **触发入口**：`「上传视频 / 重新上传」按钮` / `@click=「uploadVideo」→ this.$refs.videoSelect.open()`（`src/views/onlineTraining/classesEdit.vue#L81-L85`, `src/views/onlineTraining/classesEdit.vue#L354-L356`）
- **前置条件**：视频表单项仅在 `formObj.type === 1` 时渲染；video-select 组件已挂载（ref=「videoSelect」，@confirmImgUrl=「confirmImgUrl」）
  1. 条件：无条件 → uploadVideo() 调用 this.$refs.videoSelect.open()：共享组件内部先以 {page, size: 6, shId} 调用 getCosVideoList 拉取视频库（src/api/album.js#getCosVideoList）并打开「选择视频」弹窗，同时提供「上传视频」入口（accept=.mp4，经 cosUploadFileObj 以 typeName=ueditor、type=video 上传）。 → 结果：「选择视频」弹窗展示视频库列表与分页；上传提示「小程序只支持H264编码的视频」。 （`src/components/contentDetail/videoSelect.vue#L95-L98`, `src/components/contentDetail/videoSelect.vue#L1-L39`, `src/views/onlineTraining/classesEdit.vue#L201`）
  2. 条件：仅在选中某个视频并点击「使用视频」确认后 → video-select 内部 useVideo() 先 $confirm('您确定要使用该视频吗？')，再 $emit('confirmImgUrl', url, this.videoSize)；父组件 confirmImgUrl(url, size) 执行 `this.formObj.thumbImg = this.formObj.thumbImg || await this.getVideoImg(url)`、formObj.videoUrl = url、formObj.videoSize = size || 0。（`callId`: training__classesEdit__c002__getVideoImg） → 结果：视频地址回填并渲染 video 预览；封面为空时自动用 getVideoImg(url) 抓取首帧作为封面。 （`src/components/contentDetail/videoSelect.vue#L142-L165`, `src/views/onlineTraining/classesEdit.vue#L358-L375`）
  3. 条件：仅在 video 元素触发 loadedmetadata 时 → onVideoLoaded(e) 读取 e.target.duration 写回 formObj.videoDuration（视频时长），不发起请求。 → 结果：视频时长随视频元数据加载更新，供列表页「视频时长」列展示。 （`src/views/onlineTraining/classesEdit.vue#L74-L76`, `src/views/onlineTraining/classesEdit.vue#L332-L338`）

### 从视频当前帧截取封面（`flow_capture_cover`）
- **触发入口**：`「截取封面」按钮` / `@click=「getImgByVideo」`（`src/views/onlineTraining/classesEdit.vue#L78-L80`）
- **前置条件**：按钮仅在 formObj.videoUrl 非空时渲染，且需 video 元素已挂载（`if (!video) return`）；$confirm 二次确认「您确定要使用当前截图为配图吗？」
  1. 条件：仅在 $refs.video 存在且用户确认后 → getImgByVideo 先 video.pause() 并取 seconds = Math.floor(video.currentTime)，$confirm 通过后调用 getVideoImg(this.formObj.videoUrl, seconds) → POST /resource/cos/snapshot（videoUrl、seconds；userId 由后端 @RequestUser 注入），返回地址写入 formObj.thumbImg 并提示「截图成功！」。（`callId`: training__classesEdit__c002__getVideoImg） → 结果：封面替换为视频当前播放位置的截图；该接口命中后端 allowlist（/resource/cos/**），并受后端「操作过于频繁，请稍后再试」（456）、「非法的视频地址」（456）、「视频截图失败！」（-1）等错误码约束。 （`src/views/onlineTraining/classesEdit.vue#L340-L352`, `src/views/onlineTraining/classesEdit.vue#L364-L375`）

### 选择随堂练习题目（`flow_exercise`）
- **触发入口**：`「随堂练习」多选下拉（请选择）` / `v-model=「exerciseQuestionnaire」（multiple），选项来自 bankList`（`src/views/onlineTraining/classesEdit.vue#L173-L178`）
- **前置条件**：仅在 `formObj.type === 1`（视频）时显示该表单项；题库来自 created 末尾的 getBank()（GET /admin/questionnaire/questionnaireList，limit 1000000）
  1. 条件：无条件 → 展开下拉后按 bankList（每项 id / title）多选题目，选择结果写入 this.exerciseQuestionnaire 数组；保存时 confirmUpdate 执行 params.exerciseQuestionnaire = this.exerciseQuestionnaire.join(',') 与 params.openExercise = Boolean(this.exerciseQuestionnaire.join(','))。 → 结果：随堂练习题目随内容一起提交；未选择时 openExercise 为 false。 （`src/views/onlineTraining/classesEdit.vue#L173-L178`, `src/views/onlineTraining/classesEdit.vue#L459-L462`）

### 保存 / 保存并上线视频、公众号视频或文件内容（`flow_save_content`）
- **触发入口**：`「保存并上线」与「保存」（保存仅在未发布时出现）` / `@click=「confirmUpdate(1)」 / @click=「confirmUpdate(0)」`（`src/views/onlineTraining/classesEdit.vue#L189-L193`）
- **前置条件**：按钮组仅在 `[1,3,4].includes(formObj.type)` 时渲染，v-preventReClick 在点击后禁用按钮 1000ms 防重复提交；「保存」仅在 `formObj.publishStatus === 0` 时可见
  1. 条件：无条件（进入方法即按类型校验） → confirmUpdate(publishStatus) 先组装 params = {...this.formObj, shId: this.$getShId(), courseId: this.courseId, publishStatus}，再分支校验：type 为 1 或 3 时依次校验 `!params.title`（「请输入视频标题！」）、`!params.thumbImg`（「请上传视频封面！」）、`!params.videoUrl`（「请上传视频！」），且在 type === 1 时选修（isChoice）把 classHours 置 0、拼接 exerciseQuestionnaire/openExercise，并校验 `!params.classHours && params.classHours !== 0 && !this.isEduc`（「请输入学时！」）、`params.classHours * 1 < 0`（「请输入正确的学时！」）、`params.classHours * 1 > 100`（「请输入正确的学时, 最大100！」）；type === 4 时校验 title / thumbImg / attachment（「请输入文件标题！」「请上传文件配图！」「请上传文件！」）并复用同样的学时三项校验；其余类型走 else 分支同样校验标题、配图与附件。 → 结果：任一项校验不通过即 $message.warning 并 return，不发起保存请求。 （`src/views/onlineTraining/classesEdit.vue#L447-L481`, `src/common/vueUtils.js#L21-L32`）
  2. 条件：仅在 type === 4 且 attachmentList.length > 1 时 → params.attachment = this.attachmentList[0]，即文件类型只提交第一个附件。 → 结果：避免文件类型带多个附件落库。 （`src/views/onlineTraining/classesEdit.vue#L482-L484`）
  3. 条件：仅当内容被引用（refCount > 0）时弹确认；否则直接通过 → confirmSyncContent() 弹 $confirm(`该内容被 ${this.refCount} 门课程引用，修改会同步到全部引用课程，是否继续？`)，取消返回 false 使流程 return。 → 结果：取消时保存中止，表单内容保持不变。 （`src/views/onlineTraining/classesEdit.vue#L436-L445`, `src/views/onlineTraining/classesEdit.vue#L489-L490`）
  4. 条件：确认通过后 → params.videoDesc = await fullTask.setCosUrl(params.videoDesc)：若富文本未变化则复用旧 COS 地址，否则 uploadRichTextContent({content}) 重新上传成 txt 文件并返回新地址；随后 `let api = params.id ? trainingClassroomUpdate : trainingClassroomCreate`，await api(params)（POST /admin/training/onlineClassroom/update 或 /create，JSON 体），按 errno 提示成功/告警。（`callId`: training__classesEdit__c007__trainingClassroomCreate, training__classesEdit__c008__trainingClassroomUpdate） → 结果：接口返回后按 errno 选择 success/warning 并提示接口 errmsg；若 setCosUrl（富文本上传）或保存请求本身 reject（网络/HTTP 异常），await 抛出未捕获 rejection，既不提示也不返回，页面停在原处。 （`src/views/onlineTraining/classesEdit.vue#L487-L496`, `src/utils/fullInput.js#L88-L104`）
  5. 条件：无条件（api 正常返回后必执行：业务失败 errno !== 0 同样执行） → 调用 returnBack()：先 this.$closeTagView() 关闭当前标签页，再 this.$router.go(-1) 返回上一页。 → 结果：无论保存成功还是业务失败（errno !== 0）都会关闭本页标签并返回上一页，失败时编辑内容同样被丢弃；只有请求 reject 时不会执行到本步。 （`src/views/onlineTraining/classesEdit.vue#L497-L498`, `src/views/onlineTraining/classesEdit.vue#L531-L534`）

### 保存 / 保存并上线腾讯会议内容（`flow_save_meeting`）
- **触发入口**：`腾讯会议分支的「保存并上线」与「保存」` / `@click=「meetingUpdate(1)」 / @click=「meetingUpdate(0)」`（`src/views/onlineTraining/classesEdit.vue#L194-L198`）
- **前置条件**：按钮组仅在 `formObj.type === 2` 时渲染；「保存」仅在 `formObj.publishStatus === 0` 时可见；会议终端 meetingMode 单选（APP=1 / 小程序=2）必选
  1. 条件：无条件（进入方法即逐项校验） → meetingUpdate(publishStatus) 从 formObj 取 startTime / endTime / meetingNo / thumbImg / title / id / meetingMode，组装 params 并附 subjectId=this.courseId、shId、publishStatus、type=1；依次校验：`!title`（「请输入课程标题！」）、`!thumbImg`（「请上传课程配图！」）、`!startTime`（「请输入开始时间！」）、`!endTime`（「请输入结束时间！」）、`startTime >= endTime`（「结束时间应大于开始时间！」）、`!meetingNo`（「请输入会议ID！」）、`!meetingMode`（「请选择正确的终端类型」）。 → 结果：任一校验失败即提示并 return，不发起保存请求。 （`src/views/onlineTraining/classesEdit.vue#L501-L519`）
  2. 条件：无条件提交，但 refCount > 0 时会先弹引用同步确认，取消则中止（不调用接口） → 确认通过后 `let api = params.id ? tencentMeetingUpdate : tencentMeetingCreate`，await api(JSON.stringify(params))（POST /admin/tencentMeeting/update 或 /create），按 errno 提示结果。（`callId`: training__classesEdit__c009__tencentMeetingCreate, training__classesEdit__c010__tencentMeetingUpdate） → 结果：腾讯会议内容保存成功并提示接口返回的 errmsg。 （`src/views/onlineTraining/classesEdit.vue#L520-L526`）
  3. 条件：无条件（api 正常返回后必执行：业务失败 errno !== 0 同样执行） → 调用 returnBack()：先关闭当前标签页再 this.$router.go(-1) 返回上一页。 → 结果：无论保存成功还是业务失败（errno !== 0）都会关闭本页标签并返回上一页；请求 reject 时不会执行到本步。 （`src/views/onlineTraining/classesEdit.vue#L527-L528`, `src/views/onlineTraining/classesEdit.vue#L531-L534`）

### 不保存直接返回上一页（`flow_return_back`）
- **触发入口**：`各类型按钮组中的「返 回」` / `@click=「returnBack」`（`src/views/onlineTraining/classesEdit.vue#L192`, `src/views/onlineTraining/classesEdit.vue#L197`）
- **前置条件**：「返 回」随按钮组渲染：`[1,3,4].includes(formObj.type)` 或 `formObj.type === 2`
  1. 条件：无条件 → returnBack() 先调用 this.$closeTagView()（Vue.prototype.$closeTagView ← closeTagView：commit SET_NEED_REFRESH 并 dispatch delVisitedViews 删除当前 fullPath 的标签），再 this.$router.go(-1) 返回上一页；未保存的编辑内容不会提交。 → 结果：关闭本页标签并 router.go(-1) 返回进入本页前的页面（正常为「课程内容」列表页 /training/classes），表单改动丢弃。 （`src/views/onlineTraining/classesEdit.vue#L531-L534`, `src/common/index.js#L250-L260`, `src/main.js#L55`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `training__classesEdit__c001__questionList` | getBank | `GET /admin/questionnaire/questionnaireList` | `382f333a5b3255a52f0bb4ab91334dcdb5c85ad2cbfdf8769318d72dd76b22af` | - | `src/views/onlineTraining/classesEdit.vue#L306-L311` |
| `training__classesEdit__c002__getVideoImg` | getVideoImg | `POST /resource/cos/snapshot` | `8dcebd724e71bea1d09ce63f46843a0d433361be5bce868d61f17821a45e8099` | - | `src/views/onlineTraining/classesEdit.vue#L367` |
| `training__classesEdit__c003__tencentMeetingDetail` | 初始化/加载 | `GET /admin/tencentMeeting/detail` | `2e2535bc73d579b399d1791987c9ab2b5ca9bac14f1489a8da1f55477b6b223e` | if (this.formObj.type === 2) | `src/views/onlineTraining/classesEdit.vue#L396-L398` |
| `training__classesEdit__c004__trainingClassroomDetail` | 初始化/加载 | `GET /admin/training/onlineClassroom/detail` | `e44a17ed6524bc5291c144995941966e959219057d6b2129c4a2644107196d0a` | else of if (this.formObj.type === 2) | `src/views/onlineTraining/classesEdit.vue#L396-L398` |
| `training__classesEdit__c005__getFileInfo` | 初始化/加载 | `GET /admin/CosInfo/getFileInfo` | `f65913e815734cd7d0c7562fdd939a2ee3b6ee44698f6cfe4479ee0e0e20b520` | if (!Number(this.formObj.videoSize) && this.formObj.videoUrl) | `src/views/onlineTraining/classesEdit.vue#L416` |
| `training__classesEdit__c006__courseDetail` | loadCourseReferenceInfo | `GET /admin/training/courseDetail` | `f12c0c95f08a7a81c8d8c873cc2b72b65aad1be4db59fcd3dba40cf2f1bc9af2` | if (!this.courseId) return; | `src/views/onlineTraining/classesEdit.vue#L430` |
| `training__classesEdit__c007__trainingClassroomCreate` | 保存并上线 | `POST /admin/training/onlineClassroom/create` | `43839e91628edc813e941eff2120d5496bb17409242e119e2cf8b343263d279b` | else of if (params.id) ; if (!(await this.confirmSyncContent())) return; | `src/views/onlineTraining/classesEdit.vue#L494` |
| `training__classesEdit__c008__trainingClassroomUpdate` | 保存并上线 | `POST /admin/training/onlineClassroom/update` | `5f11c73fec8d369526459e35bb525ee6d5998844fc245603be8aea169eb90e75` | if (params.id) ; if (!(await this.confirmSyncContent())) return; | `src/views/onlineTraining/classesEdit.vue#L494` |
| `training__classesEdit__c009__tencentMeetingCreate` | 保存并上线 | `POST /admin/tencentMeeting/create` | `9e02c0d140c639dc7a5383d2209b4591c4e965e4786101f09f93680b0d0f4f64` | else of if (params.id) ; if (!meetingMode) return this.$message.warning('请选择正确的终端类型'); ; if (!(await this.confirmSyncContent())) return; | `src/views/onlineTraining/classesEdit.vue#L525` |
| `training__classesEdit__c010__tencentMeetingUpdate` | 保存并上线 | `POST /admin/tencentMeeting/update` | `8f7c7037147ef6d33f5a49b2f4e727cf6401728c3dd32e6e7b1ab01ef3895faf` | if (params.id) ; if (!meetingMode) return this.$message.warning('请选择正确的终端类型'); ; if (!(await this.confirmSyncContent())) return; | `src/views/onlineTraining/classesEdit.vue#L525` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `training__classesEdit__c001__questionList` | `data.list` | `list` | 是 | - | `src/views/onlineTraining/classesEdit.vue#L314` |
| `training__classesEdit__c003__tencentMeetingDetail` | `data.courseId` | `courseId` | 是 | - | `src/views/onlineTraining/classesEdit.vue#L402` |
| `training__classesEdit__c003__tencentMeetingDetail` | `data.videoDesc` | `videoDesc` | 是 | - | `src/views/onlineTraining/classesEdit.vue#L404` |
| `training__classesEdit__c003__tencentMeetingDetail` | `data.publishStatus` | `publishStatus` | 是 | - | `src/views/onlineTraining/classesEdit.vue#L408` |
| `training__classesEdit__c003__tencentMeetingDetail` | `data.publishTime` | `publishTime` | 是 | - | `src/views/onlineTraining/classesEdit.vue#L409` |
| `training__classesEdit__c003__tencentMeetingDetail` | `data.meetingMode` | `meetingMode` | 是 | - | `src/views/onlineTraining/classesEdit.vue#L410` |
| `training__classesEdit__c003__tencentMeetingDetail` | `data.isChoice` | `isChoice` | 是 | - | `src/views/onlineTraining/classesEdit.vue#L411` |
| `training__classesEdit__c003__tencentMeetingDetail` | `data.exerciseQuestionnaire` | `exerciseQuestionnaire` | 是 | - | `src/views/onlineTraining/classesEdit.vue#L412` |
| `training__classesEdit__c003__tencentMeetingDetail` | `data.exerciseId` | `exerciseId` | 是 | - | `src/views/onlineTraining/classesEdit.vue#L413` |
| `training__classesEdit__c004__trainingClassroomDetail` | `data.courseId` | `courseId` | 是 | - | `src/views/onlineTraining/classesEdit.vue#L402` |
| `training__classesEdit__c004__trainingClassroomDetail` | `data.videoDesc` | `videoDesc` | 是 | - | `src/views/onlineTraining/classesEdit.vue#L404` |
| `training__classesEdit__c004__trainingClassroomDetail` | `data.publishStatus` | `publishStatus` | 是 | - | `src/views/onlineTraining/classesEdit.vue#L408` |
| `training__classesEdit__c004__trainingClassroomDetail` | `data.publishTime` | `publishTime` | 是 | - | `src/views/onlineTraining/classesEdit.vue#L409` |
| `training__classesEdit__c004__trainingClassroomDetail` | `data.meetingMode` | `meetingMode` | 是 | - | `src/views/onlineTraining/classesEdit.vue#L410` |
| `training__classesEdit__c004__trainingClassroomDetail` | `data.isChoice` | `isChoice` | 是 | - | `src/views/onlineTraining/classesEdit.vue#L411` |
| `training__classesEdit__c004__trainingClassroomDetail` | `data.exerciseQuestionnaire` | `exerciseQuestionnaire` | 是 | - | `src/views/onlineTraining/classesEdit.vue#L412` |
| `training__classesEdit__c004__trainingClassroomDetail` | `data.exerciseId` | `exerciseId` | 是 | - | `src/views/onlineTraining/classesEdit.vue#L413` |
| `training__classesEdit__c006__courseDetail` | `data.refCount` | `refCount` | 是 | - | `src/views/onlineTraining/classesEdit.vue#L432` |
| `training__classesEdit__c006__courseDetail` | `data.contentSourceTitle` | `contentSourceTitle` | 是 | - | `src/views/onlineTraining/classesEdit.vue#L433` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__135Editor`（`src/components/135Editor.vue`，确定性：`conditional`）
  - `comp__components__contentDetail__videoSelect`（`src/components/contentDetail/videoSelect.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/onlineTraining/classesEdit.vue#L533`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__135Editor`：视频类型（formObj.type === 1）时右侧挂载 135Editor 富文本编辑器（id=editor、:config-open=false、:config-height=500、v-model=formObj.videoDesc），内部再引入 choose-pic / video-edit / jump-vis 等子能力，负责视频介绍内容的编辑。（`src/views/onlineTraining/classesEdit.vue#L181-L185`, `src/components/135Editor.vue#L1-L13`）
- **[shared_component_open]** `comp__components__contentDetail__videoSelect`：页面底部常驻 video-select 共享组件（ref=videoSelect、@confirmImgUrl=confirmImgUrl），由「上传视频 / 重新上传」调用其 open() 打开「选择视频」弹窗：内部以 {page, size: 6, shId} 调 getCosVideoList 拉取视频库并支持直接上传 mp4，选定后回传 URL 与文件大小。（`src/views/onlineTraining/classesEdit.vue#L201`, `src/views/onlineTraining/classesEdit.vue#L354-L362`, `src/components/contentDetail/videoSelect.vue#L95-L98`, `src/components/contentDetail/videoSelect.vue#L132-L140`）
- **[file_upload_cos]** `COS:trainingClass/thumbImg、COS:trainingClass/attachment、uploadRichTextContent（视频介绍 txt）`：封面经 httpRequestCosVideoImg（typeName=trainingClass、type=thumbImg）直传；附件经 httpRequestCosPDF（typeName=trainingClass、type=attachment）直传；保存时视频介绍富文本经 fullTask.setCosUrl → uploadRichTextContent({content, typeName:'fullInput', type:'txt'}) 上传为 COS txt 文件，未修改则复用旧地址。（`src/views/onlineTraining/classesEdit.vue#L322-L330`, `src/views/onlineTraining/classesEdit.vue#L377-L385`, `src/utils/fullInput.js#L88-L104`, `src/api/cos.js#L209-L212`）
- **[storage_write]** `localStorage:文件名称 LRU 缓存（fileNameManager）`：附件变化时 watch('formObj.attachment') 对每个 URL 调 saveFileNameMap → getFileNameByUrlMixin，uuid 形态的文件名经 fileNameManager（src/utils/batchRequestCache.js）批量请求 getFileNames 并把文件名写入 localStorage 缓存，供附件列表展示与回读。（`src/views/onlineTraining/classesEdit.vue#L274-L303`, `src/common/mixin.js#L530-L552`, `src/utils/batchRequestCache.js#L11-L35`）
- **[vuex_write]** `Vuex:tagsView / SET_NEED_REFRESH`：returnBack（「返 回」以及保存成功后的自动返回）调用 this.$closeTagView()，内部 commit('SET_NEED_REFRESH', true) 并 dispatch('delVisitedViews', view) 关闭当前标签页。（`src/views/onlineTraining/classesEdit.vue#L531-L534`, `src/common/index.js#L250-L260`, `src/main.js#L55`）
- **[route_navigation]** `history 上一页（this.$router.go(-1)）`：保存接口一旦正常返回（含 errno !== 0 的业务失败）与「返 回」都会执行 $router.go(-1)，并先移除本页标签；正常流程下回到进入本页前的「课程内容」列表页（/training/classes），保存请求 reject 时不会返回。（`src/views/onlineTraining/classesEdit.vue#L497-L498`, `src/views/onlineTraining/classesEdit.vue#L531-L534`）

- **边界/异常**：编辑模式（query.id 非空）下尝试改造内容类型 → 内容类型下拉带 :disabled=`!!formObj.id`，类型被锁定；getDetail 也只会按 formObj.type 调用对应的腾讯会议或培训内容详情接口。（`src/views/onlineTraining/classesEdit.vue#L14-L20`, `src/views/onlineTraining/classesEdit.vue#L394-L398`）
- **边界/异常**：详情接口返回 errno !== 0 → getDetail 先 $message.warning(res.errmsg) 再 return，formObj 保持 data() 初值；created 仍会继续执行引用信息查询、置 isLoad=true 并拉题库，页面以空表单呈现。（`src/views/onlineTraining/classesEdit.vue#L399-L400`, `src/views/onlineTraining/classesEdit.vue#L291-L295`）
- **边界/异常**：getFileInfo 返回的 data 为空或缺少 storageSize（errno === 0 但无数据），或该请求以 errno !== 0 / 网络错误失败 → getFileInfo 由 http.resFn 包装：只有 errno === 0 才 resolve(res.data)，因此 data 为空时 `|| {}` 兜底、fileInfo.storageSize 为 undefined，formObj.videoSize 落为 0，页面照常渲染但视频大小缺失；errno !== 0 时 resFn 先 ELEMENT.Message warning(res.errmsg) 再 reject，网络/HTTP 异常同样 reject，二者都让 `await getFileInfo` 抛出、getDetail 中断，created 中其后的引用信息查询、isLoad=true 与 getBank 均不执行，页面停留在空白（v-if=`isLoad` 不成立），且该 rejection 在 created 里未被捕获。（`src/views/onlineTraining/classesEdit.vue#L415-L418`, `src/api/cosInfo.js#L53-L58`, `src/plugins/axios.js#L264-L285`）
- **边界/异常**：从视频库或截取封面时 /resource/cos/snapshot 返回非 0 → getVideoImg 内只 $message.warning(res.errmsg) 且不 resolve 也不 reject，返回的 Promise 一直挂起：调用处（如 confirmImgUrl 的 await、getImgByVideo 的 await）后续赋值不会执行，封面保持原值；若请求本身 reject（网络/HTTP 异常），内部 .then 没有 catch，产生未捕获 rejection，外层 Promise 同样永不 settle。（`src/views/onlineTraining/classesEdit.vue#L364-L375`, `src/views/onlineTraining/classesEdit.vue#L340-L351`）
- **边界/异常**：未上传视频却点击「截取封面」（例如脚本触发） → 按钮本身受 v-if=`formObj.videoUrl` 保护；方法内 `if (!video) return` 再次兜底，因此不会发起截图请求。（`src/views/onlineTraining/classesEdit.vue#L78-L80`, `src/views/onlineTraining/classesEdit.vue#L341-L342`）
- **边界/异常**：confirmUpdate 传入非 1/3/4 的类型（else 分支） → 该分支同样校验标题、配图与附件，但模板只在 `[1,3,4].includes(formObj.type)` 时渲染保存按钮，type=2 走 meetingUpdate、其他类型无入口，因此 else 分支实际不可达，属防御性代码。（`src/views/onlineTraining/classesEdit.vue#L477-L481`, `src/views/onlineTraining/classesEdit.vue#L189-L198`）
- **边界/异常**：文件类型（type === 4）存在多个附件 → 保存时 params.attachment 被强制替换为 this.attachmentList[0]，只提交第一个附件；同时上传控件在已有附件时隐藏，正常交互下不会产生多附件。（`src/views/onlineTraining/classesEdit.vue#L482-L484`, `src/views/onlineTraining/classesEdit.vue#L157-L161`）
- **边界/异常**：视频类型（type === 1）附件已达 9 个 → 上传控件 `formObj.type === 1 && attachmentList.length < 9` 不成立而隐藏，只能删除已有附件后再次上传。（`src/views/onlineTraining/classesEdit.vue#L157-L161`）
- **边界/异常**：内容被其他课程引用（refCount > 0）时保存 → confirmSyncContent 弹「该内容被 N 门课程引用，修改会同步到全部引用课程，是否继续？」，取消走 catch 返回 false，保存流程 return，不调用更新/创建接口。（`src/views/onlineTraining/classesEdit.vue#L436-L445`, `src/views/onlineTraining/classesEdit.vue#L489-L490`, `src/views/onlineTraining/classesEdit.vue#L522-L523`）
- **边界/异常**：腾讯会议分支开始时间不早于结束时间 → `if (startTime >= endTime) return this.$message.warning('结束时间应大于开始时间！')`，保存中止（字符串比较，依赖 yyyy-MM-dd HH:mm:ss 定长格式才等价于时间先后）。（`src/views/onlineTraining/classesEdit.vue#L514-L516`）
- **边界/异常**：/admin/questionnaire/questionnaireList 返回 errno !== 0 → getBank 仅 $message.warning(res.errmsg)，bankList 保持空数组，随堂练习下拉无可选项，但保存仍可执行（openExercise 为 false）。（`src/views/onlineTraining/classesEdit.vue#L311-L315`）
- **边界/异常**：上传图片格式或大小不符合要求 → beforeUploadMixin 分别提示「上传图片只能是 JPG/JPEG/PNG/BMP/GIF 格式！」与「单张照片不能超过20M！」；附件则按扩展名提示「抱歉，暂不支持该文件类型的上传！」。（`src/common/mixin.js#L433-L444`, `src/common/mixin.js#L471-L479`）
- **边界/异常**：附件文件名解析失败（URL 不含 shy/ 段或文件名非 uuid 形态） → getFileNameByUrlMixin 直接返回空串或路径上的原始文件名，不进入批量请求；异常被 try/catch 吞掉并 console.error。URL 不含 shy/ 段时返回空串，附件行仍渲染但链接文字为空（只剩「删除」按钮可点）；非 uuid 形态则显示路径上的原始文件名。（`src/common/mixin.js#L530-L552`）
- **边界/异常**：保存接口返回业务失败（errno !== 0）或请求 reject → errno !== 0 时 $message.warning(res.errmsg) 后仍无条件执行 returnBack()，关闭标签并返回上一页，未保存的表单改动丢失；请求 reject（网络/HTTP 异常；视频/公众号视频/文件分支还包括 setCosUrl 富文本上传失败）时 await 抛出未捕获 rejection，既不提示也不返回，页面停在原处。（`src/views/onlineTraining/classesEdit.vue#L494-L498`, `src/views/onlineTraining/classesEdit.vue#L525-L528`）
- **边界/异常**：封面/配图或附件 COS 直传失败（cosUploadFileObj reject），或「截取封面」的 $confirm 被取消 → httpRequestCosVideoImg / httpRequestCosPDF 的 cosUploadFileObj(...).then 没有 catch，上传失败属未捕获 rejection，无额外提示且 on-success 不执行（formObj.thumbImg / attachmentList 不更新）；getImgByVideo 只 await this.$confirm 而无 try/catch，取消会以 'cancel' reject 成为未捕获 rejection，不发起截图请求。（`src/views/onlineTraining/classesEdit.vue#L322-L330`, `src/views/onlineTraining/classesEdit.vue#L377-L385`, `src/views/onlineTraining/classesEdit.vue#L340-L352`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：135Editor（视频介绍富文本）与 video-select（视频库选择）内部实现未在本页切片展开：135Editor 内含 choose-pic / video-edit / jump-vis 等子组件与 COS 上传，video-select 内含 getCosVideoList、mp4 上传与预览确认逻辑，其内部交互细节以组件自身为准。（`src/views/onlineTraining/classesEdit.vue#L181-L185`, `src/views/onlineTraining/classesEdit.vue#L201`, `src/components/135Editor.vue#L1-L13`）
- **[untraceable_response_transform]**（`refId=None`）：视频介绍（videoDesc）在详情与保存之间经过 fullTask.getHtmlStr / fullTask.setCosUrl 的富文本 ↔ COS txt 双向转换（downloadFileAndReadAsString / uploadRichTextContent），转换细节在 src/utils/fullInput.js 内且含 CDN 替换与旧值比对，本页只看到转换后的字符串。（`src/views/onlineTraining/classesEdit.vue#L404`, `src/views/onlineTraining/classesEdit.vue#L492`, `src/utils/fullInput.js#L57-L104`）
- **[runtime_dependent]**（`refId=None`）：附件名称解析依赖 localStorage 中的 fileNameManager LRU 缓存与 getFileNames 批量请求的运行时命中情况；/resource/cos/snapshot 还存在后端频率限制（456 操作过于频繁），实际是否成功取决于运行时调用频次。（`src/utils/batchRequestCache.js#L11-L35`, `src/common/mixin.js#L543-L547`, `src/views/onlineTraining/classesEdit.vue#L364-L375`）
