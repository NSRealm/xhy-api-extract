# `/new/ChamberAlbumEdit` — 信息发布 > 编辑相册视频

- **`pageId`**：`new__ChamberAlbumEdit` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/publish/album/chamberAlbumEdit.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L476-L484`

## 一、页面概览

「信息发布 -> 编辑相册视频」的相册编辑/新建页（/new/ChamberAlbumEdit，路由 meta.hidden: true，业务上由列表页「添加相册」「编辑」进入，通常没有独立菜单入口）。created 依据 $route.query.id 是否存在决定编辑或新建：无 id 时发布时间取当前时刻、publishStatus=0（因此「保存」按钮可见）、发布类型默认 1（照片）；有 id 时先 GET /admin/album/{id}/detail 回填并把「发布类型」下拉置为 :disabled="isUpdate"。四种发布类型各有链路：照片 COS 直传 + /admin/album_photo/add 逐张入库、可拖拽排序并批量上下线/删除；视频由共享组件 video-select 选片后再次 addPhoto，并可用 /resource/cos/snapshot 截帧做配图；音频直传、视频号只填 ID。跨页跳转两处：returnBack 回 /new/ChamberAlbum（new__ChamberAlbum），goComment 指向 /dashboard/reply（constant__dashboard__reply）但其模板绑定位于被注释的 el-card 内，当前不可达。

## 二、四层权限与入口约束

- **访问入口**：由 /new/ChamberAlbum 列表页「添加相册」跳 /new/chamberAlbumEdit（无 query，新建态）或「编辑」跳 /new/chamberAlbumEdit?id=&type=update&page=（编辑态）；本路由在路由表静态声明 meta.hidden: true，是否出现在左侧菜单仍由后端 res.path 经 getAddRoute 重算决定，已登录管理员也可直接输入 URL 访问。
- **URL 参数**：id=相册ID：this.id = query.id || null，非空才触发 getAlbumItem() 回填详情；type='update' 时 submit 走 updateAlbum 且携带 deletePhotoList；否则走 addAlbum 并在 branchIdMixin 存在时带 branchId；page=列表页码：仅用于 returnBack 回跳 /new/ChamberAlbum 时以 query.page 透传，本页自身不解析该值

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/ChamberAlbumEdit`） · 静态隐藏：`True`
- 本路由是 asyncRouterMap 中 /new 的子路由（path: 'ChamberAlbumEdit'），meta 声明 title: '编辑相册视频' 与 hidden: true（staticHidden 为 true），未配置 meta.adminPerm，也不在 permission.js 的 activityHardcodedHiddenPaths 等硬编码隐藏名单内
- getAddRoute 第 42-44 行按后端下发数据重算 child.meta.hidden：本路由没有 adminPerm 分支，取 hidden = !checkPathExistence(role, '/new', '/new/ChamberAlbumEdit')——后端返回该路径时该菜单项显示、未返回时隐藏；由于它只是列表页的编辑目标页，通常不会出现独立菜单点击入口

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList（/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）内；beforeEach 在 whiteList 判断之后依次校验 getShId()、getAdminId()、getAuthorization()，任一为空即 next({path: '/login'})
- 登录后 ChamberDetail 拉取协会详情、getAddRoute 重算菜单并 router.addRoutes 全量注册异步路由；beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截（本路由 meta 只有 title/hidden，无 adminPerm，不会触发 /dashboard/home 重定向），不按后端菜单路径拦截 URL 直达
- 标准版裁剪函数 proRouter 依据 productNot 黑名单数组做物理裁剪，当前源码中 productNot = []（空数组），故本页不存在按产品级别的路由物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 「发布类型」下拉 :disabled="isUpdate"：/admin/album/{id}/detail 回填成功后 isUpdate = true，编辑态不能再改发布类型
- 「保存」按钮 v-if="!publishStatus"：新建态（created 把 publishStatus 置 0）与未发布相册可见；「发布」按钮始终可见（@click="submit(1)"）
- 视频/音频配图区块 v-if="[2, 3, 4].includes(albumItem.type)"，标签动态为 `${albumItem.type === 4 ? '音频' : '视频'}配图:`，其中上传提示 tooltip v-if="albumItem.type !== 4"
- 视频号两项 v-if="albumItem.type === 3"（视频号ID / 视频ID），并附「点击登录」微信视频号平台的说明 tooltip
- 视频区 v-if="albumItem.type === 2"：「截取配图」v-if="videoUrl"（未上传视频不显示），上传按钮文案为 {{ videoUrl ? '重新上传' : '上传视频' }}
- 照片卡片 v-if="albumItem.type === 1"：批量模式前「点击上传」「批量处理」v-if="!batch"；批量模式下「批量删除」「批量上线」「批量下线」「完成」v-if="batch"，而单图删除/小程序显隐/图片描述三枚图标 v-if="!batch"
- 「是否在小程序端显示」图标的 title 随状态切换：item.online ? '小程序端显示' : '小程序端不显示'，点击 wxShow 时按 item.online ^ 1 取反
- 照片卡片头部显示「照片数量：{{ uplineCount || 0 }}/{{ urls.length || 0 }}」，上传说明 tooltip 注明仅 jpg/png、单张不超过 20M、单次最多 100 张
- 照片容器为 <draggable v-model="urls" animation="300" group="itxst">，拖拽即改变 urls 顺序；保存时 addPhotoList 按 urls 当前顺序拼接图片 id、thumbImg 取 urls[0].photo
- 「单张照片描述」弹窗 v-if="photoTitleVis"（:close-on-click-modal="false"，textarea 绑定 photoTitleItem.subTitle，maxlength=200）
- 底部按钮组：「保存」(v-if="!publishStatus")、「发布」、「返回」三个按钮并存，前两个带 :loading="loading"

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：9 · 观测鉴权级别：`allowlist`, `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 13 处前端调用点全部命中后端契约（对应 9 条去重后端路由，属跨 2 个后端服务：`xhy-api`（8 条）、`xhy-resource-service`（1 条）），鉴权级别为混合模式（`allowlist`、`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`），既有需校验 Bearer Token 身份的受保护路由，也包含免登录放行/认证忽略路由。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 解析 this.$route.query：this.id = query.id || null、this.type = query.type || ''；当 id 为空（新建态）时把 albumItem.shootingTime 置为 formatDateTime(new Date())、publishStatus 置 0、albumItem.type 置 1。；结果：新建态默认渲染照片上传卡片（type=1）、发布时间为当前时刻，且因 publishStatus=0 使「保存」按钮可见；编辑态此时 albumItem 仍是 data 中的空对象，等待详情回填。 （证据：`src/views/publish/album/chamberAlbumEdit.vue#L357-L369`）
2. **[created]** 条件：仅在 this.id 为真（URL 带 id，编辑态）时 → 执行 this.id && this.getAlbumItem()：getAlbumItem() 以 getAlbumDetail({shId: getShId()}, this.id) 请求 GET /admin/album/{id}/detail（相册 id 以模板路径拼接）。（覆盖 `callId`: new__ChamberAlbumEdit__c003__getAlbumDetail）；结果：errno === 0 时取 res.data.album 回填 title/shootingTime/thumbImg/branchId/type/tagId/source 并把 isUpdate 置 true（禁用发布类型下拉）；album.type === 3 时把 res.photoList[0].photo 按 '::' 拆成 wxChannelId 与 wxChannelVideoId，其余类型把 res.photoList 写入 urls；随后回填 publishStatus 与 uplineCount；album.type === 2 时再用 urls[0] 置 oldVideo/oldVideoId/videoUrl/videoId，album.type === 4 时置 oldAudio/oldAudioId/audioUrl/audioId。errno !== 0 时不做任何回填。 （证据：`src/views/publish/album/chamberAlbumEdit.vue#L361`, `src/views/publish/album/chamberAlbumEdit.vue#L448-L492`）
3. **[created]** 条件：无条件 → 在同一个 created 内紧接着同步调用 getAlbumTypeList()（与上一步无 await 阻塞、两请求异步并发完成）：以 {shId: this.$getShId(), page: 1, size: 0, type: 3} 请求 GET /admin/classification/getList，填充「选择分类」下拉的 albumTypeList。（覆盖 `callId`: new__ChamberAlbumEdit__c013__classificationList）；结果：errno !== 0 时 this.$message.warning(res.errmsg) 并 return（分类下拉为空但仍可不选分类直接保存）；成功时 albumTypeList = res.data?.list || []，下拉项 value=id、label=tagName 且可 clear。 （证据：`src/views/publish/album/chamberAlbumEdit.vue#L362`, `src/views/publish/album/chamberAlbumEdit.vue#L853-L864`）

## 四、用户核心交互流

### 上传照片（COS 直传后逐张入库）（`flow_upload_photo`）
- **触发入口**：`照片卡片「点击上传」` / `<el-upload :before-upload="beforeUpload" :http-request="httpRequestCos" :on-success="handleSuccess" multiple accept=".jpg,.jpeg,.png">`（`src/views/publish/album/chamberAlbumEdit.vue#L111-L116`）
- **前置条件**：仅 albumItem.type === 1 时照片卡片存在，且仅 !batch 时渲染「点击上传」按钮；beforeUpload 先 this.imgNum++，再调 mixin 的 beforeUploadMixin(file) 校验图片格式（JPG/JPEG/PNG/BMP/GIF）与单张 ≤ 20M，返回 false 即中止；imgNum > 100 时 warning('一次最多上传100张照片') 并中止
  1. 条件：无条件 → 选中文件后 el-upload 走自定义 http-request 调用 httpRequestCos({file, onSuccess})，用 cosUploadFileObj({filePath: file, typeName: 'album', type: 'list'}) 把文件直传 COS，成功回调里把 COS 返回的 URL 交给 onSuccess（即触发 el-upload 的 on-success）。 → 结果：本地拿到可访问的 COS 图片 URL 并进入入库步骤；格式或体积校验不通过时不会产生上传任务。 （`src/views/publish/album/chamberAlbumEdit.vue#L494-L515`）
  2. 条件：无条件（COS 直传成功回调 on-success） → handleSuccess(res) 先把 imgNum 归零，再以 {shId: this.$getShId(), photo: res, type: 1, online: 1}（编辑态再附 albumId = this.id）调用 addPhoto，即 POST /admin/album_photo/add。（`callId`: new__ChamberAlbumEdit__c004__addPhoto） → 结果：errno !== 0 时 warning(res.errmsg) 并 return；r.data 为空时直接 return；成功则 urls.push({id: r.data, photo: res, subTitle: '', type: 1, online: 1}) 并把 uplineCount 加 1，新图立刻出现在照片墙末尾。 （`src/views/publish/album/chamberAlbumEdit.vue#L531-L553`）

### 上传音频文件（`flow_upload_audio`）
- **触发入口**：`音频卡片「点击上传 / 重新上传」` / `<el-upload :before-upload="beforeUploadAudioMixin" :http-request="httpRequestCos" :on-success="handleSuccessAudio" accept=".mp3,.wav,.m4a,.aac">`（`src/views/publish/album/chamberAlbumEdit.vue#L227-L232`）
- **前置条件**：仅 albumItem.type === 4 时渲染音频卡片；before-upload 走 mixin 的 beforeUploadAudioMixin：格式需命中 mp3/wav/m4a/aac（按 MIME 或扩展名判断），单个文件 ≤ 30M，否则 warning 并中止
  1. 条件：无条件 → httpRequestCos 直传 COS（typeName='album', type='list'）成功后回调 handleSuccessAudio(res)，以 {shId, photo: res, type: 4, online: 1}（编辑态附 albumId）调用 addPhoto，即 POST /admin/album_photo/add。（`callId`: new__ChamberAlbumEdit__c001__addPhoto） → 结果：errno !== 0 时 warning 并 return；r.data 为空时 return；成功则 audioUrl = res、audioId = r.data，音频卡片出现 <audio controls> 预览（按钮文案随之变为「重新上传」）。 （`src/views/publish/album/chamberAlbumEdit.vue#L235-L239`, `src/views/publish/album/chamberAlbumEdit.vue#L372-L386`）

### 通过视频选择器上传/选择视频（`flow_select_video`）
- **触发入口**：`视频区「上传视频 / 重新上传」` / `@click="uploadVideo"（v-if="albumItem.type === 2"）`（`src/views/publish/album/chamberAlbumEdit.vue#L95-L97`）
- **前置条件**：仅 albumItem.type === 2 渲染「课程视频」区；video-select 固定挂载在模板末尾（<video-select ref="videoSelect" @confirmImgUrl="confirmImgUrl">），不受类型影响
  1. 条件：无条件 → uploadVideo() 调用 this.$refs.videoSelect.open()：共享组件 comp__components__contentDetail__videoSelect 的 open() 会先 getVideoList()（内部用 RequestCacheDecorator 包装 src/api/album.js#getCosVideoList 拉 COS 视频列表）再把 videoVis 置 true 打开「选择视频」弹窗。 → 结果：弹出「选择视频」弹窗：可直接上传 mp4（组件内部 cosUploadFileObj，typeName='ueditor'）或在视频列表中翻页选择，点某个视频先进入「视频预览」再点「使用视频」确认。 （`src/views/publish/album/chamberAlbumEdit.vue#L388-L390`, `src/components/contentDetail/videoSelect.vue#L95-L98`, `src/components/contentDetail/videoSelect.vue#L132-L140`）
  2. 条件：仅在 video-select 触发 @confirmImgUrl（上传成功或点「使用视频」确认）时 → confirmImgUrl(url) → await this.handleSuccessVideo(url)：以 {shId, photo: url, type: 2, online: 1}（编辑态附 albumId）调用 addPhoto → POST /admin/album_photo/add；随后若 albumItem.thumbImg 仍为空，则 await this.getVideoImg(res) 取 0 秒截图自动补配图，最后写入 videoUrl = res、videoId = r.data。（`callId`: new__ChamberAlbumEdit__c002__addPhoto） → 结果：errno !== 0 时 warning 并 return；成功则视频入库并立即出现 <video controls> 预览，配图自动取视频首帧（已有配图时不覆盖）；但若该截图请求返回 errno !== 0，getVideoImg 的 Promise 既不 resolve 也不 reject，await 会一直挂起，后面的 videoUrl/videoId 赋值不执行——照片记录已入库但界面无视频预览、也没有成功提示。 （`src/views/publish/album/chamberAlbumEdit.vue#L391-L411`）

### 从视频当前帧截取配图（`flow_capture_thumb`）
- **触发入口**：`视频区「截取配图」` / `@click="getImgByVideo"（v-if="videoUrl"）`（`src/views/publish/album/chamberAlbumEdit.vue#L92-L94`）
- **前置条件**：videoUrl 非空（按钮 v-if="videoUrl"），否则「截取配图」不渲染；方法内先暂停视频并取 Math.floor(video.currentTime) 作为截帧秒数，再弹「您确定要使用当前截图为配图吗？」二次确认，取消则不发请求
  1. 条件：仅在 $refs.video 存在且二次确认点「确定」后 → getImgByVideo() 调用 getVideoImg(this.videoUrl, seconds)，内部以 {videoUrl: url, seconds} 请求 POST /resource/cos/snapshot（基址取 config.resource_url，属 xhy-resource-service）。（`callId`: new__ChamberAlbumEdit__c008__getVideoImg） → 结果：errno === 0 时 resolve(res.data) 赋给 albumItem.thumbImg 并 this.$message.success('截图成功！')；errno !== 0 时 warning(res.errmsg) 且 Promise 不再 resolve，配图保持原值。若在二次确认处点「取消」，$confirm 的 rejection 会从 async getImgByVideo 直接抛出（方法内没有 try/catch，不同于 delImg/wxShow/updataPhotoTit 的 catch），形成未捕获 rejection，页面只按「不发请求」收场。 （`src/views/publish/album/chamberAlbumEdit.vue#L413-L425`, `src/views/publish/album/chamberAlbumEdit.vue#L653-L664`）

### 删除单张照片（`flow_delete_photo`）
- **触发入口**：`照片右下角「删除」图标` / `@click="delImg(index)"（v-if="!batch"）`（`src/views/publish/album/chamberAlbumEdit.vue#L155-L157`）
- **前置条件**：urls.length !== 1，最后一张照片不能删除（warning('最后一张照片不能删除！') 后 return）；该图 item.id 非空，否则整段删除逻辑不执行；二次确认「确认要删除该图片吗？」
  1. 条件：仅在二次确认点「确定」后 → delImg(index) 以 {shId, ids: this.urls[index].id}（编辑态附 albumId）调用 delPhoto，即 POST /admin/album_photo/delete。（`callId`: new__ChamberAlbumEdit__c005__delPhoto） → 结果：errno !== 0 时 warning 并 return；成功（delPhoto 已在后端即时删除该照片）时把该 id 推入 deletePhotoList、若该图 online === 1 则 uplineCount--，最后从 urls 中 splice 掉该图；deletePhotoList 仅在 this.type === 'update' 的保存/发布时作为逗号串提交，新建态不提交。 （`src/views/publish/album/chamberAlbumEdit.vue#L556-L583`）

### 切换单张照片在小程序端的显示状态（`flow_toggle_mina_show`）
- **触发入口**：`照片右下角 el-icon-check 图标（title 为「小程序端显示 / 小程序端不显示」）` / `@click="wxShow(item, index)"（v-if="!batch"）`（`src/views/publish/album/chamberAlbumEdit.vue#L158-L160`）
- **前置条件**：!batch 且 type===1；item.id 为空时在删掉 createTime/updateTime/comments 三个字段之后、二次确认之前直接 return（三个字段此时已被删掉）；二次确认文案为 item.online ? '确定要在小程序端隐藏吗？' : '确定要在小程序端显示吗？'
  1. 条件：仅在 item.id 非空且二次确认通过后 → wxShow(item, index) 先从 item 上删除 createTime/updateTime/comments 三个字段（避免随 update 回传脏字段），再以 Object.assign({}, item, {online: item.online ^ 1, shId: this.$getShId()})（编辑态附 albumId）调用 updatePhoto，即 POST /admin/album_photo/update。（`callId`: new__ChamberAlbumEdit__c006__updatePhoto） → 结果：errno !== 0 时 warning 并 return；成功则 item.online = params.online 并用 urls.splice(index, 1, item) 触发行更新，同时按新值 uplineCount++ 或 uplineCount--。 （`src/views/publish/album/chamberAlbumEdit.vue#L585-L614`）

### 编辑单张照片描述（`flow_edit_photo_title`）
- **触发入口**：`照片右下角「图片描述」图标，弹窗内「确 定」` / `@click="photoTit(item, index)" -> 「单张照片描述」弹窗 -> @click="updataPhotoTit"`（`src/views/publish/album/chamberAlbumEdit.vue#L161-L162`, `src/views/publish/album/chamberAlbumEdit.vue#L248-L264`）
- **前置条件**：!batch 且 type===1；photoTit 中 item.id 为空则直接 return，不打开弹窗；弹窗 v-if="photoTitleVis" 且 :close-on-click-modal="false"
  1. 条件：仅在 item.id 非空时 → photoTit(item, index) 把 item 与 index 浅拷贝进 photoTitleItem 并打开弹窗，textarea 绑定 photoTitleItem.subTitle（maxlength=200）。 → 结果：弹窗展示该照片原图与当前描述，可编辑描述文案。 （`src/views/publish/album/chamberAlbumEdit.vue#L616-L620`）
  2. 条件：仅在 photoTitleItem.id 非空且点「确 定」后 → updataPhotoTit() 先删掉 photoTitleItem 的 createTime/updateTime/comments 与临时 index，再以 Object.assign({}, this.photoTitleItem, {shId})（编辑态附 albumId）调用 updatePhoto，即 POST /admin/album_photo/update。（`callId`: new__ChamberAlbumEdit__c007__updatePhoto） → 结果：errno !== 0 时 warning 并 return（弹窗保持打开）；成功则按记录的 index 用 urls.splice(index, 1, photoTitleItem) 回写并关闭弹窗。 （`src/views/publish/album/chamberAlbumEdit.vue#L622-L643`）

### 批量删除 / 批量上线 / 批量下线照片（`flow_batch_operate`）
- **触发入口**：`「批量处理」进入批量模式，再点「批量删除」「批量上线」「批量下线」，最后「完成」退出` / `@click="batch = true" / batchHandle(-1) / batchHandle(1) / batchHandle(0) / @click="batch = false; checkList = [];"`（`src/views/publish/album/chamberAlbumEdit.vue#L118-L125`）
- **前置条件**：仅 albumItem.type === 1 且 !batch 时显示「批量处理」；batch 为真后才渲染勾选框 <el-checkbox :label="item.id"> 与三个批量按钮；批量操作前 checkList 必须非空，否则 batchHandle 以 `if (!this.checkList.length) return this.$message.warning('请先选择要处理的图片！')` 拦截；各分支都先 this.$confirm(`您确定要${type === -1 ? '删除' : type ? '上线' : '下线'}所选图片吗？`)
  1. 条件：无条件 → 点「批量处理」把 batch 置 true，每张照片前出现 el-checkbox，勾选结果写入 checkList（el-checkbox-group v-model="checkList"）。 → 结果：进入批量模式：上传入口与单图操作图标隐藏，只保留批量按钮与勾选框。 （`src/views/publish/album/chamberAlbumEdit.vue#L138-L144`）
  2. 条件：仅在 batchHandle(-1)（批量删除）且 checkList 非空并通过二次确认后 → 以 {shId: this.$getShId(), ids: this.checkList.join(',')}（编辑态附 albumId）调用 delPhoto，即 POST /admin/album_photo/delete。（`callId`: new__ChamberAlbumEdit__c011__delPhoto） → 结果：errno !== 0 时 warning 并 return；成功则遍历 checkList 逐个 findIndex 后从 urls 移除（online 的项同时 uplineCount--）并 success 提示，批量模式与 checkList 不会自动清空。 （`src/views/publish/album/chamberAlbumEdit.vue#L766-L799`）
  3. 条件：仅在 batchHandle(1) 或 batchHandle(0)（批量上线 / 批量下线）且 checkList 非空并通过二次确认后 → 走 else 分支调用 _photoOnline(type)：以 {ids: this.checkList.join(','), online: type}（编辑态附 albumId）调用 photoOnline，即 POST /admin/album_photo/online。（`callId`: new__ChamberAlbumEdit__c012__photoOnline） → 结果：errno !== 0 时 warning 并 return；成功则逐项把 item.online 置为 type 并按状态变化增减 uplineCount，最后 success 提示。 （`src/views/publish/album/chamberAlbumEdit.vue#L795-L828`）
  4. 条件：无条件（点「完成」） → 「完成」按钮把 batch 置 false 并清空 checkList。 → 结果：退出批量模式，恢复上传入口与单图操作图标。 （`src/views/publish/album/chamberAlbumEdit.vue#L123-L125`）

### 保存或发布相册（`flow_submit_album`）
- **触发入口**：`「保存」与「发布」` / `@click="submit(0)" / @click="submit(1)"`（`src/views/publish/album/chamberAlbumEdit.vue#L243-L244`）
- **前置条件**：verification() 先行校验：标题必填、发布时间必填；type===1 需 urls 非空、type===2 需 videoUrl 与 thumbImg、type===3 需 wxChannelId/wxChannelVideoId/thumbImg、type===4 需 thumbImg 与 audioUrl，任一不满足则 warning 并让 submit 直接 return；publishStatus 决定提交值：this.publishStatus === null 视为新增直接用 type；否则保存(type=0)沿用原 publishStatus、发布(type=1)强制置 1；this.type === 'update' 时提交 deletePhotoList（逗号串），否则在 branchIdMixin 存在时把 branchId 带上
  1. 条件：仅在 verification() 通过后 → submit(type) 组装 params = Object.assign({}, this.albumItem, {id: this.id, shId: getShId(), publishStatus})，并按类型补字段：type===1 时 addPhotoList = urls 的 id 串、thumbImg = this.urls[0].photo、photoCount = urls.length；type===2 时 photoCount=1、addPhotoList=videoId，且 oldVideo 与原 videoUrl 不同时 deletePhotoList = oldVideoId；type===3 时 thumbImg 与 addPhotoList = wxChannelId + '::' + wxChannelVideoId；type===4 时 photoCount=1、addPhotoList=audioId，oldAudio 变化时 deletePhotoList = oldAudioId。随后按 this.type === 'update' 选择 updateAlbum（POST /admin/album/updateV2）或 addAlbum（POST /admin/album/addV2），loading 置 true 提交。（`callId`: new__ChamberAlbumEdit__c009__addAlbum, new__ChamberAlbumEdit__c010__updateAlbum） → 结果：errno !== 0 时 warning(res.errmsg) 并 return（loading 已复位）；成功则弹确认框「发布/保存成功，是否返回上级？」（确认按钮「返回上级」调 returnBack()，取消则留在当前页继续编辑）。 （`src/views/publish/album/chamberAlbumEdit.vue#L697-L764`）

### 返回相册列表页（`flow_return_back`）
- **触发入口**：`「返回」按钮，以及保存/发布成功后确认框的「返回上级」` / `@click="returnBack"`（`src/views/publish/album/chamberAlbumEdit.vue#L245`）
  1. 条件：无条件 → returnBack() 先 this.$closeTagView() 关闭当前多标签页签，再 this.$router.push({path: '/new/ChamberAlbum', query: {page: this.$route.query.page}}) 回到相册列表页（页面契约 pageId new__ChamberAlbum）。 → 结果：回到 /new/ChamberAlbum 并把进入编辑页时的 page 透传回去，列表页 created 在 Vuex 缓存缺失时用它恢复页码；未保存的编辑内容不保留。 （`src/views/publish/album/chamberAlbumEdit.vue#L841-L851`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `new__ChamberAlbumEdit__c001__addPhoto` | handleSuccessAudio | `POST /admin/album_photo/add` | `6731d24f23dbd5684e377dbfb42b624b96a575247b47174dc8438c89b7075228` | - | `src/views/publish/album/chamberAlbumEdit.vue#L380` |
| `new__ChamberAlbumEdit__c002__addPhoto` | handleSuccessVideo | `POST /admin/album_photo/add` | `6731d24f23dbd5684e377dbfb42b624b96a575247b47174dc8438c89b7075228` | - | `src/views/publish/album/chamberAlbumEdit.vue#L403` |
| `new__ChamberAlbumEdit__c003__getAlbumDetail` | getAlbumItem | `GET /admin/album/{*}/detail` | `5bf35f99f3d48f145d040d238e9f91a485a499363e5e43ae155690a6a9b43274` | - | `src/views/publish/album/chamberAlbumEdit.vue#L449` |
| `new__ChamberAlbumEdit__c004__addPhoto` | handleSuccess | `POST /admin/album_photo/add` | `6731d24f23dbd5684e377dbfb42b624b96a575247b47174dc8438c89b7075228` | - | `src/views/publish/album/chamberAlbumEdit.vue#L542` |
| `new__ChamberAlbumEdit__c005__delPhoto` | 删除 | `POST /admin/album_photo/delete` | `d7339af19a761a27e66b4529191d533b29013fef6e605efdd3df190830b6cd98` | if (this.urls[index].id) | `src/views/publish/album/chamberAlbumEdit.vue#L569` |
| `new__ChamberAlbumEdit__c006__updatePhoto` | i | `POST /admin/album_photo/update` | `9a02c7ce1cfc31eb66e5c04af112c3c6272dd7f71ca1bd307908917f6dfec72c` | - | `src/views/publish/album/chamberAlbumEdit.vue#L602` |
| `new__ChamberAlbumEdit__c007__updatePhoto` | 确 定 | `POST /admin/album_photo/update` | `9a02c7ce1cfc31eb66e5c04af112c3c6272dd7f71ca1bd307908917f6dfec72c` | - | `src/views/publish/album/chamberAlbumEdit.vue#L635` |
| `new__ChamberAlbumEdit__c008__getVideoImg` | getVideoImg | `POST /resource/cos/snapshot` | `8dcebd724e71bea1d09ce63f46843a0d433361be5bce868d61f17821a45e8099` | - | `src/views/publish/album/chamberAlbumEdit.vue#L656` |
| `new__ChamberAlbumEdit__c009__addAlbum` | 保存 | `POST /admin/album/addV2` | `c2c5c7498f2f25f48d2479eac55cd1ae8bec69e08621ca3175b89653df6450f5` | else of if (this.type === "update") | `src/views/publish/album/chamberAlbumEdit.vue#L748` |
| `new__ChamberAlbumEdit__c010__updateAlbum` | 保存 | `POST /admin/album/updateV2` | `88a30ca848098fc9ee17e8ee9a9c844b9cbce5b6fb94c5299b6a7ed6305b37e3` | if (this.type === "update") | `src/views/publish/album/chamberAlbumEdit.vue#L748` |
| `new__ChamberAlbumEdit__c011__delPhoto` | 批量删除 | `POST /admin/album_photo/delete` | `d7339af19a761a27e66b4529191d533b29013fef6e605efdd3df190830b6cd98` | if (!this.checkList.length) { return this.$message.warning("请先选择要处理的图片！"); } ; if (type === -1) | `src/views/publish/album/chamberAlbumEdit.vue#L783` |
| `new__ChamberAlbumEdit__c012__photoOnline` | _photoOnline | `POST /admin/album_photo/online` | `13139b5e53119d64e6f41f2964147d533f1e84345bbd2de642d67b0a3ec1c88b` | - | `src/views/publish/album/chamberAlbumEdit.vue#L808` |
| `new__ChamberAlbumEdit__c013__classificationList` | getAlbumTypeList | `GET /admin/classification/getList` | `965f01305ce57eca1eed12ea263c3adaeace41e3e5ee142ae1e3a17804b2c62b` | - | `src/views/publish/album/chamberAlbumEdit.vue#L860` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `new__ChamberAlbumEdit__c003__getAlbumDetail` | `data.album` | `album` | 是 | - | `src/views/publish/album/chamberAlbumEdit.vue#L452` |
| `new__ChamberAlbumEdit__c003__getAlbumDetail` | `data.photoList` | `photoList` | 是 | - | `src/views/publish/album/chamberAlbumEdit.vue#L464` |
| `new__ChamberAlbumEdit__c003__getAlbumDetail` | `data.photoList.length` | `photoList.length` | 是 | - | `src/views/publish/album/chamberAlbumEdit.vue#L464` |
| `new__ChamberAlbumEdit__c003__getAlbumDetail` | `data.photoList` | `photoList` | 是 | - | `src/views/publish/album/chamberAlbumEdit.vue#L472` |
| `new__ChamberAlbumEdit__c003__getAlbumDetail` | `data.uplineCount` | `uplineCount` | 是 | - | `src/views/publish/album/chamberAlbumEdit.vue#L475` |
| `new__ChamberAlbumEdit__c013__classificationList` | `data.list` | `list` | 是 | - | `src/views/publish/album/chamberAlbumEdit.vue#L862` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__contentDetail__videoSelect`（`src/components/contentDetail/videoSelect.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `constant__dashboard__reply`（参数：id, title, type，`src/views/publish/album/chamberAlbumEdit.vue#L831-L838`）
  - `push` → `new__ChamberAlbum`（参数：page，`src/views/publish/album/chamberAlbumEdit.vue#L845-L850`）

## 七、副作用与异常边界

- **[file_upload_cos]** `src/api/cos.js#cosUploadFileObj`：实际生效的 COS 直传只有两个方法、三个上传入口：httpRequestCos({typeName:'album', type:'list'}) 供照片与音频共用，httpRequestCosVideoImg({type:'videoImg'}) 供视频/音频配图上传；上传均由 el-upload 的 :http-request 接管，不走后端中转。脚本里另有 requestCosVideo({type:'video'}) 与 handleBeforeUpload（mp4 与 1G 校验），二者仅绑定在被 HTML 注释掉的视频 el-card 内，当前不可达。（`src/views/publish/album/chamberAlbumEdit.vue#L507-L525`, `src/views/publish/album/chamberAlbumEdit.vue#L227-L232`）
- **[shared_component_open]** `comp__components__contentDetail__videoSelect`：视频选择器共享组件固定挂载在模板末尾，由 uploadVideo() 调 ref.open() 打开；组件内先用 RequestCacheDecorator 包装 src/api/album.js#getCosVideoList 拉 COS 视频列表（含分页与预览），选定后通过 @confirmImgUrl 回传 url 与文件体积，触发本页 handleSuccessVideo 再次入库。（`src/views/publish/album/chamberAlbumEdit.vue#L265`, `src/views/publish/album/chamberAlbumEdit.vue#L388-L393`, `src/components/contentDetail/videoSelect.vue#L95-L98`, `src/components/contentDetail/videoSelect.vue#L132-L140`）
- **[other]** `$closeTagView()`：returnBack 先调用 $closeTagView() 关闭当前页签（与 mixin 的返回实现一致），再 push 回列表页；因此本页「返回」不是浏览器历史回退，而是显式的列表路由跳转。（`src/views/publish/album/chamberAlbumEdit.vue#L841-L851`, `src/common/mixin.js#L423-L426`）

- **边界/异常**：URL 不带 id（新建相册） → 不请求 /admin/album/{id}/detail；发布类型默认 1、发布时间默认为当前时刻、publishStatus=0（「保存」可见）；提交时走 addAlbum，并在未带 type=update 的分支下把 branchIdMixin 作为 branchId 传入。（`src/views/publish/album/chamberAlbumEdit.vue#L364-L368`, `src/views/publish/album/chamberAlbumEdit.vue#L717-L722`）
- **边界/异常**：GET /admin/album/{id}/detail 返回 errno !== 0 → 整段回填被跳过：albumItem 保持 data 中的空值、isUpdate 仍为 false（发布类型下拉仍可改）、publishStatus 仍是初始 1（因此「保存」按钮不显示），页面呈现空表单。（`src/views/publish/album/chamberAlbumEdit.vue#L448-L451`, `src/views/publish/album/chamberAlbumEdit.vue#L320`）
- **边界/异常**：verification() 校验失败（未填标题/发布时间，或照片相册未上传图片、视频无视频或无配图、视频号 ID/视频 ID 为空、音频无配图或无音频） → this.$message.warning(<对应文案>) 后 verification 返回 true，submit 首行即 return，不发起 addAlbum/updateAlbum。（`src/views/publish/album/chamberAlbumEdit.vue#L666-L698`）
- **边界/异常**：照片只剩最后一张时点删除（urls.length === 1） → warning('最后一张照片不能删除！') 后 return，不调用 /admin/album_photo/delete（照片相册必须至少保留一张，否则会在提交时触发「请至少上传一张图片！」校验）。（`src/views/publish/album/chamberAlbumEdit.vue#L556-L559`）
- **边界/异常**：单图操作遇到 item.id 为空（尚未入库的本地图片项） → delImg 的 `if (this.urls[index].id)` 不成立则整段删除逻辑跳过；wxShow 在 delete 掉 createTime/updateTime/comments 之后才执行 `if (!item.id) return`（字段已被删掉），photoTit 在方法开头 `if (!item.id) return`，两者都不弹确认框、不发请求。（`src/views/publish/album/chamberAlbumEdit.vue#L560`, `src/views/publish/album/chamberAlbumEdit.vue#L590`, `src/views/publish/album/chamberAlbumEdit.vue#L617`）
- **边界/异常**：方法 goComment（唯一绑定处是 type===2 视频卡片头部的「评论」链接 @click="goComment"） → 该 el-card 整段（含绑定行）在源码中被 HTML 注释包裹，模板当前没有任何入口绑定 goComment，方法未绑定、不可达，属死代码：点视频区的「评论」不会发生，/dashboard/reply 跳转永不触发。（`src/views/publish/album/chamberAlbumEdit.vue#L184-L221`, `src/views/publish/album/chamberAlbumEdit.vue#L830-L839`）
- **边界/异常**：视频尚未上传时想截取配图 → 「截取配图」按钮 v-if="videoUrl" 不渲染；即便被调用，getImgByVideo 开头 `let video = this.$refs['video']; if (!video) return;` 也会直接退出，不请求 /resource/cos/snapshot。（`src/views/publish/album/chamberAlbumEdit.vue#L89-L97`, `src/views/publish/album/chamberAlbumEdit.vue#L413-L415`）
- **边界/异常**：一次选择超过 100 张照片 → beforeUpload 内 imgNum 累加后大于 100 时 warning('一次最多上传100张照片') 并 return false，阻止后续文件上传（imgNum 在每次 handleSuccess 开头归零）。（`src/views/publish/album/chamberAlbumEdit.vue#L494-L505`, `src/views/publish/album/chamberAlbumEdit.vue#L532-L533`）
- **边界/异常**：保存/发布的 HTTP 请求失败（网络中断、超时或非 2xx） → http.post 封装在失败时 reject（axios 响应拦截器先弹全局「后台不能连接，请检查网络或联系协会易系统管理员」）：submit 没有 try/catch/finally，`this.loading` 停在 true，保存/发布按钮持续转圈，await 抛出的 rejection 无人捕获（控制台出现 unhandled rejection），不会走到 errno 判断，也不会弹成功确认框。（`src/views/publish/album/chamberAlbumEdit.vue#L746-L750`, `src/plugins/axios.js#L177-L195`）
- **边界/异常**：编辑态回填时相册类型为 2 或 4，但详情返回的 photoList 为空数组 → getAlbumItem 先 `this.urls = res.photoList || []`，再在 type===2 / type===4 分支直接取 `this.urls[0].photo` 与 `this.urls[0].id`，空数组上取值抛 TypeError：isUpdate、publishStatus、uplineCount 已写入，但 videoUrl/videoId（或 audioUrl/audioId）没有回填，.then 内的异常变成未捕获 rejection，页面不提示。（`src/views/publish/album/chamberAlbumEdit.vue#L471-L489`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：视频选择与上传全部委托给共享组件 comp__components__contentDetail__videoSelect（tagName video-select）：组件内部自行处理 COS 上传（typeName='ueditor'）、视频列表分页与预览，并通过 @confirmImgUrl 回传 url 与文件体积；其弹窗内的筛选、预览与异常提示细节未在本页切片展开。（`src/views/publish/album/chamberAlbumEdit.vue#L265`, `src/components/contentDetail/videoSelect.vue#L3-L14`）
- **[runtime_dependent]**（`refId=None`）：编辑/新增分支由运行时来源决定：this.type 只有等于字符串 'update' 时才走 updateAlbum 并提交 deletePhotoList，若从别的入口带 id 但不带 type=update，则即使有 id 也走新增分支；同时 publishStatus 初值为 1、仅在 detail 回填成功或新建态（置 0）时才被改写，detail 失败会造成「保存」按钮消失，这些组合只能在运行时确定。（`src/views/publish/album/chamberAlbumEdit.vue#L717-L722`, `src/views/publish/album/chamberAlbumEdit.vue#L320`, `src/views/publish/album/chamberAlbumEdit.vue#L364-L368`）
