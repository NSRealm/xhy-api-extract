# `/set/CocSet` — 设置管理 > 基础设置

- **`pageId`**：`set__CocSet` · **菜单域**：`set` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/set/cocSet.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`, `FE-CACHE-01`
- **源码证据**：`src/router/index.js#L3676-L3683`

## 一、页面概览

「基础设置」页（/set/CocSet，路由名 CocSet）位于「设置管理 -> 基础设置」，是一个用 el-tabs 聚合 10 个设置页签的壳页面：基础信息、界面设置、发票设置、完善信息字段、用户后台设置、联系我们、流程设置、印章管理、积分规则与常用功能设置，并支持 ?tab=页签名 深链直接定位页签。左侧菜单显隐由后端 res.path 匹配重算（只影响导航），该路由未设 meta.adminPerm，已登录管理员可通过 URL 直达。核心能力分散在各页签子组件：基础信息维护协会宗旨/Logo/小程序码，界面设置把 minaSettings 与右侧手机实时预览（PhoneFrame + MinaHomePreview/MinaMinePreview/MinaTabBarPreview）组合，印章管理对接爱签企业认证与印章上传，用户后台设置配置 MMS 菜单树与登录方式。后端覆盖 /admin/chamberConfig/*、/admin/chamber/*、/admin/document/seal/*、/admin/mmsRoute/*、/admin/dynamicFieldShow/* 等 37 条契约路由，并唤起 xhy-form、set-list-field、custom-table-column、map-dialog、set-point-rule、Editor、wEditor、cropper-pic 等共享组件；跨页跳转含 /set/homeIcon（首页图标与自定义模块设置）与 /dashboard/home（取不到小程序码时的兜底入口）。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「设置管理 -> 基础设置」进入 /set/CocSet；也可由已登录管理员直接通过 URL 访问，或用 ?tab=页签名 直达指定页签。页签初值有两级来源：pageStateMixin 的 created（先执行）按 $route.fullPath 从 Vuex pageCommonState 还原上次的 activeNames，随后 cocSet.vue 的 created 读取 ?tab 做页签名白名单校验，命中才覆盖 activeNames（故深链优先于缓存还原值）。
- **URL 参数**：tab=页签名，取值限 baseInfo / minaStyle / invoiceSet / improveInfo / mmsSet / contactUs / processSet / seal / pointsRule / commonMenu；created 与 watch $route 按它切换当前页签

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/set/CocSet`） · 静态隐藏：`False`
- 路由未声明静态隐藏（staticHidden: false），未配置 meta.adminPerm（meta 只有 title: '基础设置'），也不在 permission.js 的硬编码隐藏名单内
- 左侧菜单显隐由 permission.js 第 42–44 行按后端 ChamberDetail 下发的菜单树重算 child.meta.hidden：后端返回该路径时左侧菜单显示，未返回时隐藏；该计算只改 meta.hidden，不影响动态路由注册与 URL 直达

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由未列入 whiteList，进入前须通过登录态校验：缺少 getShId() / getAdminId() / getAuthorization() 时 next 到 /login（localStorage hiddenXhy 为 '1' 时附带 type=1）
- 登录后动态路由由 loadChamberRoutes 全量 addRoutes 注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截直达；本路由未设 adminPerm，直达不因后端菜单未下发而被拦（菜单路径只影响左侧导航显隐）
- physicalRoutePruningGates 为空，控制台无 proRouter 物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 十个页签内容惰性挂载：每个 el-tab-pane 内子组件都带 v-if="activeNames === 'xxx'"，未激活的页签不实例化子组件（如 <basic-settings v-if="activeNames === 'baseInfo'">、<seal-manage v-if="activeNames === 'seal'" embedded/>）
- 「常用功能设置」页签由 v-if="canConfigureCommonMenu" 控制，条件为 Number(this.$getShId()) > 0 && this.branchIdMixin === 0 && Number(this.adminInfo.isAdmin) > 1，即只有总会本级（无分会）且协会管理员级别大于 1 时出现
- 基础信息页签内：欢迎页背景图 v-if="backgroundImg" 时显示 el-image 预览，否则 v-else 显示上传框；「删除」按钮直接执行 backgroundImg = ''
- 印章管理页签内：「上传印章」按钮 :disabled="!authInfo.authed"；认证入口按 v-if="!authInfo.authed" 显示「去认证」、v-else 显示「重新认证」；企业认证明细区 v-if="authInfo.authed"；到期标红由 isAuthExpired 计算；顶部「返 回」按钮 v-if="!embedded"
- 界面设置页签内：会员查询设置下拉项按 v-if="$isMixedMemberType()"（全部）、v-if="$allowMemberType(1)"（个人）、v-if="$allowMemberType(2)"（单位）裁剪
- 名片名录弹窗内：会员类型页签 v-if="isMemberTypeVisible(memberType)"（单位/个人取 $allowMemberType，专家/任职恒显示）；「关联证书显示」页签 v-if="memberType.hasCert"；掩码星标按钮 v-if="coverEnabled && showCoverBtn(itemKey)" 且 :disabled="!memberType.fieldsVal.includes(itemKey.id)"
- 右侧手机预览 v-show="previewOpen"，默认展开与否优先取 localStorage 'xhy.minaStylePreview.open'，无记忆时按 window.innerWidth >= 1500 决定；收起后显示悬浮入口 v-if="!previewOpen"；未读到配置时显示骨架 v-if="!loaded"
- 用户后台设置页签内：四种登录方式复选框 :disabled="shouldBeDisabled(label)"（仅剩该项被勾选时禁用）；登录页背景图「×」按钮 v-if="mmsLoginBgImg"

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：37 · 观测鉴权级别：`allowlist`, `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 76 处前端调用点全部命中后端契约（对应 37 条去重后端路由，属跨 2 个后端服务：`xhy-api`（35 条）、`xhy-info-service`（2 条）），鉴权级别为混合模式（`allowlist`、`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`），既有需校验 Bearer Token 身份的受保护路由，也包含免登录放行/认证忽略路由。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件（cocSet.vue 的 mixins 为 [mixin, pageStateMixin]，Vue 2 合并策略先执行 mixin 的 created，再执行组件自身 created） → pageStateMixin 的 created 以 this.$route.fullPath 为 key 取出 Vuex pageCommonState[fullPath]，遍历该缓存对象的键、用 pageStateObj[pageStateObjKey] ?? this[pageStateObjKey] 覆盖到同名 data 字段（activeNames 等）；随后 cocSet 的 beforeDestroy 再按 needSetDataKeyMixin 把指定字段合并回 pageCommonState[fullPath]。；结果：离开再返回本页时页签与页内弹窗状态可恢复；此处还原出的 activeNames 就是紧接着执行的组件 created 的起点值。 （证据：`src/common/pageStateMixin.js#L10-L20`, `src/common/pageStateMixin.js#L22-L28`, `src/views/set/cocSet.vue#L62`）
2. **[created]** 条件：无条件（在 mixin 的 created 之后执行，故 ?tab 能覆盖缓存还原出的页签） → 入口组件 cocSet 的 created 先设置 needSetDataKeyMixin = ['activeNames']（供 beforeDestroy 回写缓存），再读取 $route.query.tab：仅当 tab 命中 ['baseInfo','minaStyle','invoiceSet','improveInfo','mmsSet','contactUs','processSet','seal','pointsRule','commonMenu'] 时把 activeNames 覆盖为该页签；tab 缺失或不在白名单时不改 activeNames，沿用 mixin 已还原的缓存值（首次进入即 data 初始值 'baseInfo'）。；结果：确定首屏实际渲染哪一个设置页签：?tab 深链优先于缓存还原值，无 ?tab 时取缓存还原值，首次进入为「基础信息」。 （证据：`src/views/set/cocSet.vue#L63-L67`, `src/views/set/cocSet.vue#L74-L80`）
3. **[created]** 条件：activeNames === 'baseInfo'（默认首屏页签，basic-settings 挂载即触发） → basic-settings 的 created 调 initBaseInfo()：先用 Vuex chamberLogo 回填 logo、清空 wxCode，再同步调用 getChamberSetInfo()，该方法体内按源码顺序连续发起三路请求（三路均未 await，异步并发完成）：先 globalConfig、再 minaStyleConfig、最后 chamberDetail({shId, adminId: this.$getAdminId(), isAdmin: 2})。（覆盖 `callId`: set__CocSet__c013__globalConfig, set__CocSet__c014__minaStyleConfig, set__CocSet__c015__chamberDetail）；结果：回填每届时长 sessionYears、最新文章标识 articleNewFlag、视频号 ID、列表手机号掩码 listCoverMobile、联络人可改 contactEditable、欢迎页背景图 backgroundImg，以及协会宗旨 purpose（经 await fullTask.getHtmlStr 还原富文本）与 logo；autoInvoice 取 localStorage.autoInvoice === 'true'。 （证据：`src/views/set/basicSet/basicSettings.vue#L259-L273`, `src/views/set/basicSet/basicSettings.vue#L395-L421`）
4. **[created]** 条件：无条件（同一 initBaseInfo 中紧随 getChamberSetInfo() 之后同步发起，不等待其返回） → getWxCode()：GET /admin/chamber/get_wxacode，参数 {id: getShId()}；errno !== 0 时 $message.warning(errmsg) 并返回，errno === 0 且 data 非空时写入 wxCode 供 el-image 预览与「下载」使用。（覆盖 `callId`: set__CocSet__c012__get_wxCode）；结果：首屏显示协会小程序二维码图片。 （证据：`src/views/set/basicSet/basicSettings.vue#L267-L273`, `src/views/set/basicSet/basicSettings.vue#L385-L394`）

## 四、用户核心交互流

### 切换设置页签（含 ?tab 深链同步）（`flow_switch_tab`）
- **触发入口**：`基础信息 / 界面设置 / 发票设置 / 完善信息字段 / 用户后台设置 / 联系我们 / 流程设置 / 印章管理 / 积分规则 / 常用功能设置` / `el-tabs v-model="activeNames" + <el-tab-pane :name="...">；watch $route(to)`（`src/views/set/cocSet.vue#L5-L37`, `src/views/set/cocSet.vue#L81-L87`）
- **前置条件**：页签标题固定渲染；「常用功能设置」页签额外要求 canConfigureCommonMenu 为真；页签本身不发请求，请求由新挂载子组件的 created 或 mounted 生命周期触发（例如「界面设置」子组件 minaStyle 在 mounted 中触发 scheduleContent() 与 scheduleQr()）
  1. 条件：无条件 → 点击页签改写 activeNames，被激活的 el-tab-pane 内 v-if="activeNames === 'xxx'" 成立使目标子组件挂载、旧子组件销毁；例如切到「印章管理」挂载 seal-manage（embedded），切到「界面设置」挂载 mina-style-workbench（embedded），切到「常用功能设置」挂载 common-menu-settings。 → 结果：只保留一个页签的子组件实例，其 created/mounted 决定后续请求。 （`src/views/set/cocSet.vue#L5-L37`）
  2. 条件：仅在 $route.query.tab 存在且 tab !== this.activeNames 时 → watch $route(to) 读取 to.query.tab 并同步 activeNames，覆盖应用内以 ?tab=minaStyle 只改 hash、不重建组件的情形（老链接 ?tab=minaStyle 也能落到「界面设置」页签）。 → 结果：地址栏页签参数与当前页签保持一致。 （`src/views/set/cocSet.vue#L81-L87`）

### 印章管理页签加载爱签认证与印章列表（`flow_seal_tab_init`）
- **触发入口**：`印章管理（页签）` / `activeNames === 'seal' → <seal-manage v-if="activeNames === 'seal'" embedded/> 挂载 → created → loadAuthInfo`（`src/views/set/cocSet.vue#L29-L31`, `src/views/process/document/sealManage.vue#L238-L240`）
- **前置条件**：seal-manage 由 CocSet 以 embedded 方式挂载，embedded 为 true 时页面自带顶栏（标题 + 「返 回」）不渲染
  1. 条件：无条件 → loadAuthInfo()：loading 置 true，await getSealAuthInfo()（GET /admin/document/seal/authInfo）把返回写入 authInfo；未认证时清空 sealList 与 sealSyncError，异常分支把 authInfo 置为 { authed: false, syncError: true }。（`callId`: set__CocSet__c002__getSealAuthInfo） → 结果：渲染认证卡「已认证 / 未认证」标签、企业名/经办人/认证时间/授权到期，并在未认证时提示「尚未完成爱签企业认证」。 （`src/views/process/document/sealManage.vue#L246-L264`）
  2. 条件：仅在 this.authInfo.authed 为真时（await 串行，印章依赖认证状态） → await loadSealList()：GET /admin/document/seal/list，取 data.list 写入 sealList；data.syncError 为真时置提示「印章信息同步失败，请检查爱签授权」，异常时置「印章信息获取失败，请检查爱签授权后重试」。（`callId`: set__CocSet__c003__getSealList） → 结果：渲染印章表格（缩略图、名称、状态、被几个模板使用）与空态文案。 （`src/views/process/document/sealManage.vue#L251-L256`, `src/views/process/document/sealManage.vue#L267-L281`）

### 完成爱签企业认证并兜底同步状态（`flow_seal_auth`）
- **触发入口**：`去认证 / 重新认证 / 我已认证，刷新` / `@click="openAuthDialog" → 弹窗内「去认证」@click="handleAuthSubmit"；「我已认证，刷新」@click="handleAuthSync"`（`src/views/process/document/sealManage.vue#L21-L26`, `src/views/process/document/sealManage.vue#L128-L133`）
- **前置条件**：「去认证」仅在 v-if="!authInfo.authed" 时出现，已认证时同位置为「重新认证」；handleAuthSubmit 需通过 el-form 校验：companyName 必填（message 请填写企业名称）；personMobile 必填且须匹配 /^1[3-9]\d{9}$/；authSubmitting / authSyncing 为真时方法直接 return（防重复提交）
  1. 条件：无条件 → openAuthDialog()：用 authInfo.asignCompanyName || this.chamberName 预填企业名称、清空经办人手机号，打开 520px 弹窗，并在 $nextTick 里 clearValidate()。 → 结果：弹窗就绪，企业名默认带入当前协会名称（仍允许修改）。 （`src/views/process/document/sealManage.vue#L304-L313`）
  2. 条件：仅在表单校验返回 true 且不在提交中时 → handleAuthSubmit()：await getSealAuthUrl({companyName: String(...).trim(), personMobile: String(...).trim()}) 取 authUrl；拿到后 window.open(authUrl, '_blank') 新窗口打开爱签授权页、关闭弹窗并提示完成后回来点「我已认证，刷新」。authUrl 为空时 warning「未获取到认证链接，请稍后重试」并 return。（`callId`: set__CocSet__c004__getSealAuthUrl） → 结果：用户在爱签完成企业实名与授权，控制台只保留 companyId/personId，不落本地凭据。 （`src/views/process/document/sealManage.vue#L316-L339`）
  3. 条件：无条件（authSyncing 为真时 return） → handleAuthSync()：await syncSealAuth({ companyName: String(this.authForm.companyName || '').trim() }) 兜底同步认证状态，authed 为真提示「认证成功」否则提示「还没有认证」，随后再次 await loadAuthInfo() 刷新认证卡与印章列表。（`callId`: set__CocSet__c005__syncSealAuth） → 结果：认证状态与印章列表刷新为最新。 （`src/views/process/document/sealManage.vue#L346-L365`）

### 上传印章 / 删除印章（`flow_seal_upload_delete`）
- **触发入口**：`上传印章 / 上 传 / 删除` / `@click="openSealDialog" → 弹窗「上 传」@click="handleSealSubmit"；表格行「删除」@click.stop="handleSealDelete(row)"`（`src/views/process/document/sealManage.vue#L68`, `src/views/process/document/sealManage.vue#L98-L102`, `src/views/process/document/sealManage.vue#L162-L167`）
- **前置条件**：「上传印章」:disabled="!authInfo.authed"，未完成爱签认证不可上传；印章图片前端先校验：文件类型必须为 image/png、size ≤ 1MB、宽高必须 200×200（后端硬校验，前端先拦一次）；sealSubmitting 为真时 handleSealSubmit 直接 return
  1. 条件：无条件 → openSealDialog() 重置 sealForm / sealFileList / sealFile 并打开弹窗；图片选择走 el-upload 的 :auto-upload="false"，handleSealFileChange 只记录 file.raw（fileList.slice(-1) 只保留最后一张），handleSealFileExceed 提示「只能上传一枚印章图片，请先移除已选图片」。 → 结果：弹窗待填印章名称与选择图片。 （`src/views/process/document/sealManage.vue#L367-L390`）
  2. 条件：仅在表单校验通过、sealFile 非空且 checkSealImage 返回空串（image/png、≤1MB、200×200 全部通过）时 → handleSealSubmit()：组 FormData（file + sealName）后 await uploadSeal(formData)（POST /admin/document/seal/upload），成功提示「上传成功，印章审核通过后可用于盖章」、关闭弹窗并 await loadSealList() 刷新列表。（`callId`: set__CocSet__c006__uploadSeal） → 结果：列表出现新上传印章（状态多为审核中）。 （`src/views/process/document/sealManage.vue#L398-L435`）
  3. 条件：仅在行数据 row 与 row.asignSealId 都存在、且用户在 $confirm 中确认删除时 → handleSealDelete(row)：先 $confirm(`确定删除印章「${row.sealName || ''}」吗？删除后模板将无法再用它盖章。`)，取消即 return；确认后 await removeSeal({ asignSealId: row.asignSealId })（POST /admin/document/seal/remove），成功提示「删除成功」并 await loadSealList()；印章被发文模板引用时后端拒绝，errmsg 由 resFn 原样弹出。（`callId`: set__CocSet__c007__removeSeal） → 结果：列表移除该印章，或按后端 errmsg 提示不可删。 （`src/views/process/document/sealManage.vue#L441-L456`）

### 保存基础信息（保存并提交）（`flow_basic_info_save`）
- **触发入口**：`保存并提交` / `@click="saveChamber"（v-prevent-re-click 防重复点击）`（`src/views/set/basicSet/basicSettings.vue#L172-L174`）
- **前置条件**：purpose（协会宗旨）非空；logo（协会 Logo）非空；sessionYears 匹配正整数正则 /(^[1-9]\d*$)/；articleNewFlag 匹配正整数正则 /(^[1-9]\d*$)/ 且 1 ≤ articleNewFlag ≤ 100
  1. 条件：无条件（先做四项前置校验，任一不满足即 return） → saveChamber() 依次校验 purpose / logo / sessionYears / articleNewFlag，失败时分别 warning「请输入协会宗旨!」「请上传协会Logo!」「每届时长应为正整数！请重新设置！」「最新文章标识应为1到100之间的正整数！请重新设置！」；全部通过后 await fullTask.setCosUrl(this.purpose) 把富文本宗旨转存为 COS 地址 purposeUrl。 → 结果：得到可入库的 purposeUrl，富文本编辑器 wEditor 内容转入 COS。 （`src/views/set/basicSet/basicSettings.vue#L333-L339`, `src/views/set/basicSet/basicSettings.vue#L7`）
  2. 条件：无条件（三路请求在同一次 Promise.all 中按源码顺序同步发起、无 await 阻塞、异步并发完成） → Promise.all 并发提交：updateGlobalConfig({shId, wxChannelId, sessionYears, articleNewFlag, listCoverMobile, contactEditable})、updateMinaStyleConfig({shId, backgroundImg: this.backgroundImg || ''})、updateBaseConfig({shId, logo, purpose: purposeUrl})；results[0].errno === 0 时执行 setLogo(this.logo)、setLocal('wxChannelId', this.wxChannelId)、this.$store.commit('chamberLogo', this.logo)；随后逐条检查 errno，任一非 0 即 warning 对应 errmsg，全部成功提示「保存成功」。（`callId`: set__CocSet__c009__updateGlobalConfig, set__CocSet__c010__updateMinaStyleConfig, set__CocSet__c011__updateBaseConfig） → 结果：三处配置落库，本地 logo 与视频号 ID 缓存同步刷新。 （`src/views/set/basicSet/basicSettings.vue#L340-L373`）

### 重新加载 / 下载小程序二维码（`flow_basic_info_qrcode`）
- **触发入口**：`重新加载 / 下载` / `@click="getNewWxCode"；@click="choseDownCodeSize" → 弹窗内 @click="downCode(200)" / downCode(512) / downCode()`（`src/views/set/basicSet/basicSettings.vue#L67-L72`, `src/views/set/basicSet/basicSettings.vue#L176-L193`）
- **前置条件**：下载方法直接使用当前 this.wxCode 拼接 COS 图片处理参数，未加载到二维码（wxCode 为空）时拼出的地址缺少图片路径（只剩查询串），downloadImage 的图片加载失败、不会真正下载
  1. 条件：无条件 → getNewWxCode()：先 this.$loading 全屏遮罩，再 get_newWxCode({ id: getShId() })（GET /admin/chamber/createNewWxacode）；errno === 0 且 data 非空时提示「加载成功」并更新 wxCode，errno 非 0 时 warning errmsg；catch 分支 console.error 并关闭 loading。（`callId`: set__CocSet__c008__get_newWxCode） → 结果：小程序二维码图片刷新为最新。 （`src/views/set/basicSet/basicSettings.vue#L307-L332`）
  2. 条件：仅在用户点击「下载」后 → choseDownCodeSize() 打开「选择尺寸下载小程序二维码」弹窗；downCode(size) 按尺寸拼 ?imageView2/2/w/{size}|imageMogr2/auto-orient（不传 size 时用 ?imageMogr2/auto-orient），再 downloadImage(url, `小程序二维码_${size}`)（1280 分支命名为「小程序二维码_1280」）触发浏览器下载。 → 结果：浏览器下载对应尺寸（200/512/1280）的二维码图片。 （`src/views/set/basicSet/basicSettings.vue#L304-L306`, `src/views/set/basicSet/basicSettings.vue#L374-L384`）

### 上传协会 Logo / 欢迎页背景图并下载 Logo（`flow_basic_info_assets`）
- **触发入口**：`上传 / 上传图片 / 下载 / 删除` / `el-upload :http-request="httpRequestCos" / :http-request="obj => httpRequestCos(obj, 1)" → handleAvatarSuccess / handleBgImgSuccess；@click="downLogo"；@click="backgroundImg = ''"`（`src/views/set/basicSet/basicSettings.vue#L10-L58`）
- **前置条件**：欢迎页背景图：backgroundImg 为空时显示上传框，非空时显示 el-image 预览与「删除」按钮；裁剪组件 cropper-pic 固定在页面底部（:fixedNumber="[1, 1]"）
  1. 条件：无条件 → httpRequestCos({file, onSuccess}, tmp) 调 cosUploadFileObj({ filePath: file, typeName: 'chamber', type: 'logo', tmp: !!tmp }) 上传 COS 后 onSuccess(res) 回调：Logo 走 handleAvatarSuccess 写入 this.logo；背景图走 handleBgImgSuccess，打开 cropper-pic（cropperObj.fixedNumber/fixedBox 置 true、autoCropWidth 750、autoCropHeight 1500），裁切确认后 optSnapshot(url) 回填 backgroundImg。 → 结果：Logo / 背景图写入表单待保存（保存前不落库）。 （`src/views/set/basicSet/basicSettings.vue#L274-L296`）
  2. 条件：无条件 → downLogo() 用当前 this.logo 调 downloadImage(url, 'logo') 下载 Logo；「删除」按钮直接执行 backgroundImg = ''（仅前端清空，需再点「保存并提交」才生效）。 → 结果：Logo 下载到本地 / 背景图清除。 （`src/views/set/basicSet/basicSettings.vue#L34-L35`, `src/views/set/basicSet/basicSettings.vue#L300-L303`）

### 常用功能设置（勾选、撤销并保存）（`flow_common_menu`）
- **触发入口**：`保存设置 / 撤销修改 / 重新加载` / `@click="save" / @click="resetSelection" / @click="loadConfig"`（`src/views/set/basicSet/commonMenuSettings.vue#L59-L68`）
- **前置条件**：页签仅在 canConfigureCommonMenu 为真时渲染；「保存设置」:disabled="loading || !hasChanges"；「撤销修改」:disabled="saving || !hasChanges"；hasChanges 由已选集合与已保存集合比较得出
  1. 条件：页签挂载即触发（created → loadConfig） → loadConfig()：await getCommonMenuConfig({ shId: Number(this.$getShId()) })（GET /admin/commonMenu/config），用 resolveCommonMenuCandidates(res.data.candidates, asyncRouterMap) 解析候选菜单，读取 unavailableSelections 与 selectedRouteIds 并另存 savedRouteIds，loaded 置 true；失败时 $message.error。（`callId`: set__CocSet__c016__getCommonMenuConfig） → 结果：渲染「可选功能」分组（按 parentTitle 分组、可搜索）与「已选功能」两栏。 （`src/views/set/basicSet/commonMenuSettings.vue#L127-L147`）
  2. 条件：无条件（全部为本地变更，不发请求） → toggleGroup 按分组整组勾选/取消、removeSelection 移除单项、removeUnavailableSelections 批量剔除不可用项、selectedRouteIds = [] 清空已选、resetSelection 还原为 savedRouteIds；各按钮 :disabled="saving" 防并发。 → 结果：「有未保存的修改 / 当前配置未修改」状态切换。 （`src/views/set/basicSet/commonMenuSettings.vue#L148-L163`）
  3. 条件：仅在 loading / saving 为假、loaded 为真且 hasChanges 为真时 → save()：await saveCommonMenuConfig({ shId: Number(this.$getShId()), routeIds: this.selectedRouteIds })（POST /admin/commonMenu/config），成功后回写 selectedRouteIds/savedRouteIds，再 await this.$router.refreshMenuRoutes() 刷新左侧菜单；菜单刷新失败提示「配置已保存，菜单刷新失败，请刷新页面」，保存失败提示「保存失败，请重试」。（`callId`: set__CocSet__c017__saveCommonMenuConfig） → 结果：常用功能清单落库，左侧导航即时重算。 （`src/views/set/basicSet/commonMenuSettings.vue#L164-L183`）

### 打开名片名录设置弹窗（回填字段、掩码与关联证书）（`flow_business_card_open`）
- **触发入口**：`名片名录设置 -> 设置` / `@click="handleCardSetting" → this.$refs.businessCardSettingDialog.open()`（`src/views/set/basicSet/minaSettings.vue#L187-L192`, `src/views/set/basicSet/minaSettings.vue#L1977-L1979`）
- **前置条件**：界面设置页签（mina-settings）已挂载，弹窗组件 <BusinessCardSettingDialog ref="businessCardSettingDialog" /> 常驻于其模板中；open() 内任一 errno 校验不通过都会 $message.warning 并提前 return，弹窗不打开
  1. 条件：无条件（两路请求在同一 Promise.all 中按源码顺序同步发起、异步并发完成） → open() 先 await Promise.all([globalConfig({ shId }), phoneListConfig({ shId })])；两个 errno 校验通过后解析 businessCardConfig 的 companyRelativeCert / personalRelativeCert / offerRelativeCert（逗号串 → 过滤空项 → 转数字数组），并按 phoneData 回填 cardSetForm = { cardType: phoneData.cardType || 0, hideOweFee: phoneData.hideOweFee === true || phoneData.hideOweFee === 1 }。（`callId`: set__CocSet__c018__globalConfig, set__CocSet__c019__phoneListConfig） → 结果：回填名片两个开关与三类关联证书选择。 （`src/views/set/basicSet/components/BusinessCardSettingDialog.vue#L241-L258`）
  2. 条件：仅在 Vuex requestDataObj.formConfig 无缓存时真正发包（命中缓存直接复用返回值） → await this.getFormConfigMixin()：先读 Vuex requestDataObj?.formConfig，未命中时用 RequestCacheDecorator(getFormConfig, { cacheTimeSec: 1 }) 调 GET /admin/chamberConfig/formConfig 并把结果 commit 回 REQUEST_DATA_Obj；随后取 companyMemberForm / personalMemberForm / expertForm / offerForm 组成 this.typeMapFormMap = {1: 个人, 2: 单位, 3: 专家, 4: 任职}。（`callId`: set__CocSet__c001__getFormConfig） → 结果：得到四类会员表单 ID 映射，供后续字段与列表配置使用。 （`src/views/set/basicSet/components/BusinessCardSettingDialog.vue#L260-L270`, `src/common/mixins/requestDataMixins.js#L27-L37`）
  3. 条件：无条件（九路请求在同一次 Promise.all 中按源码顺序同步发起、无 await 阻塞、异步并发完成） → await Promise.all：四个 FormUtils.getFormPageList({ formId }) 分别以 companyMemberForm / personalMemberForm / expertForm / offerForm 拉表单分页；四个 selectedFields({ shId, formId, location: 1 }) 依次对应单位/个人/专家/任职；最后 certList({ shId })。随后逐个校验五个 errno，任一非 0 即 warning errmsg 并 return。（`callId`: set__CocSet__c020__selectedFields, set__CocSet__c021__selectedFields, set__CocSet__c022__selectedFields, set__CocSet__c023__selectedFields, set__CocSet__c024__certList） → 结果：拿到四类已选字段、四套表单分页与证书全集。 （`src/views/set/basicSet/components/BusinessCardSettingDialog.vue#L272-L308`）
  4. 条件：无条件 → 把返回值装配进 memberTypes：单位/个人取 flag 24、25 两页的 getPageFirstFields 作为两个三级页签字段，专家/任职按分页动态重建 tabs；写入 allCertList，按 isMemberTypeVisible 找到第一个可见类型设为 activeMemberType，最后 addMemberInfoVis = true 打开 800px 弹窗；异常统一 $message.warning(error.message)。 → 结果：弹窗展示三层页签：会员类型 → 名片详情设置 / 名录设置 / 关联证书显示。 （`src/views/set/basicSet/components/BusinessCardSettingDialog.vue#L310-L363`, `src/views/set/basicSet/components/BusinessCardSettingDialog.vue#L49-L59`）

### 勾选名片显示字段 / 设置字段掩码（`flow_business_card_fields`）
- **触发入口**：`会员字段显示 / 单位字段显示 / 个人字段显示（el-checkbox）；字段后的星标掩码按钮` / `@change="(val) => changeState(val, itemKey, memberType.type)"；@click.stop="changeNeedCover(itemKey)"`（`src/views/set/basicSet/components/BusinessCardSettingDialog.vue#L19-L43`）
- **前置条件**：字段列表仅在 tab.fields && tab.fields.length 时渲染，否则显示「暂无数据」；掩码按钮仅 coverEnabled（activeMemberType 为 expert 或 offer）且 showCoverBtn(itemKey)（fieldProperty 属于 username/mobile/idCard）时出现；掩码按钮 :disabled="!memberType.fieldsVal.includes(itemKey.id)"，未勾选字段不可设掩码
  1. 条件：无条件（勾选与取消勾选都触发） → changeState(val, item, type)：val 为真用 addDynamicField、否则用 removeDynamicField（取消勾选时先从 allUserFieldsVal/allCompanyFieldsVal/allExpertFieldsVal/allOfferFieldsVal 里按 fieldId 找到 selectedFields 的主键 id 一并提交）；参数为 { shId, fieldId: item.id, location: 1, formId: this.typeMapFormMap[type] }。errno !== 0 时提示后 return，成功后再 await selectedFields({ shId, formId: this.typeMapFormMap[type], location: 1 }) 刷新对应类型字段集合并重算 fieldsVal。（`callId`: set__CocSet__c030__selectedFields, set__CocSet__c028__addDynamicField, set__CocSet__c029__removeDynamicField） → 结果：勾选状态落库，弹窗内字段勾选实时刷新。 （`src/views/set/basicSet/components/BusinessCardSettingDialog.vue#L398-L441`）
  2. 条件：仅在 currentCoverFieldList 中能按 item.id 找到对应记录（否则 return，不发请求） → changeNeedCover(item)：await markCover({ id })（POST /admin/dynamicFieldShow/markCover）后本地取反 needCover，并提示「已取消掩码」或「已设置为掩码！」。（`callId`: set__CocSet__c025__markCover） → 结果：星标掩码状态切换并即时生效。 （`src/views/set/basicSet/components/BusinessCardSettingDialog.vue#L365-L382`）

### 名片跳转开关 / 欠费会员显示 / 关联证书（`flow_business_card_switches`）
- **触发入口**：`点击头像是否跳转到名片（el-switch）/ 会员名录不显示欠费会员（el-switch）/ 请选择证书（el-select）` / `@change="changeCardType" / @change="changeHideOweFee" / @change="handleCertChange"`（`src/views/set/basicSet/components/BusinessCardSettingDialog.vue#L88-L95`, `src/views/set/basicSet/components/BusinessCardSettingDialog.vue#L64-L82`）
- **前置条件**：关联证书下拉仅在 memberType.hasCert 的会员类型页签内出现，选项按 cert.type === memberType.certType 过滤（单位会员 1、个人/任职 2）
  1. 条件：无条件（开关 change 即提交） → changeCardType()：updatePhoneListConfig({ cardType: this.cardSetForm.cardType, shId: this.$getShId() })（active-value 1 / inactive-value 0），按 errno === 0 用 success 否则 warning 弹 res.errmsg。（`callId`: set__CocSet__c026__updatePhoneListConfig） → 结果：头像跳名片开关即时落库。 （`src/views/set/basicSet/components/BusinessCardSettingDialog.vue#L384-L389`）
  2. 条件：无条件（开关 change 即提交） → changeHideOweFee()：updatePhoneListConfig({ hideOweFee: this.cardSetForm.hideOweFee, shId: this.$getShId() })（:active-value="true" / :inactive-value="false"，提示文案注明仅对单位会员、个人会员有效且默认关闭）。（`callId`: set__CocSet__c027__updatePhoneListConfig） → 结果：会员名录欠费会员显示开关即时落库。 （`src/views/set/basicSet/components/BusinessCardSettingDialog.vue#L391-L396`）
  3. 条件：无条件 → handleCertChange()：先把三个页签的 selectedCerts 同步回 selectedCompanyCerts / selectedUserCerts / selectedOfferCerts，再 await updateGlobalConfig({ businessCardConfig: { personalRelativeCert, companyRelativeCert, offerRelativeCert }, shId })，按 errno 提示；异常时提示「证书配置更新失败」。（`callId`: set__CocSet__c031__updateGlobalConfig） → 结果：三类关联证书配置落库。 （`src/views/set/basicSet/components/BusinessCardSettingDialog.vue#L443-L462`）

### 联系我们（地图选址、二维码上传、保存）（`flow_contact_us`）
- **触发入口**：`保存并提交 / 上传图片 / 地图按钮 / 删除二维码` / `@click="submitContact"；el-upload :http-request="httpRequestCosQrCode"；@click='mapShow()'；map-dialog @confirm='confirm'；@click="contact.qrCode = ''"`（`src/views/set/basicSet/contactUs.vue#L17-L20`, `src/views/set/basicSet/contactUs.vue#L32-L57`, `src/views/set/basicSet/contactUs.vue#L71-L75`）
- **前置条件**：页签挂载即 created → initData → getContactDetail；提交要求 contact.address 非空（「联系地址」为必填项）
  1. 条件：页签挂载即触发（created → initData） → getContactDetail()：await contactDetail({ shId: this.$getShId() })（GET /admin/chamber/contact/detail），errno 非 0 时 warning 并 return；否则先 res.attachment = await fullTask.getHtmlStr(res.attachment) 还原富文本，再遍历 contact 的键逐个回填（缺省空串）。（`callId`: set__CocSet__c032__contactDetail） → 结果：回填联系人、联系电话、联系地址、邮箱、传真、二维码与经纬度。 （`src/views/set/basicSet/contactUs.vue#L117-L138`）
  2. 条件：无条件 → mapShow() 打开共享地图组件 map-dialog（:mapObj="dialogObj"），把已有 latitude / longitude 传入；用户选点后 confirm(val) 在地址为空时写入 val.address，回填经纬度并关闭地图弹窗。 → 结果：联系地址与经纬度回填表单。 （`src/views/set/basicSet/contactUs.vue#L139-L143`, `src/views/set/basicSet/contactUs.vue#L170-L175`）
  3. 条件：无条件 → 公众号二维码：el-upload 的 :http-request="httpRequestCosQrCode" 调 cosUploadFileObj({ filePath: file, typeName: 'chamber', type: 'qrcode' }) 上传 COS，成功回调 uploadSuccess 写入 contact.qrCode；「删除」按钮仅在 v-if="contact.qrCode" 时渲染，点击直接清空。 → 结果：二维码写入表单待保存。 （`src/views/set/basicSet/contactUs.vue#L144-L156`）
  4. 条件：仅在 contact.address 非空时 → submitContact()：await fullTask.setCosUrl(params.attachment) 把「附加说明」（编辑器 comp__components__135Editor，折叠面板展开后可用）转存为 COS 地址，再 await updateContact({ id: this.$getShId(), ...this.contact })（POST /admin/chamber/updateContact），按 errno 用 success/warning 弹 res.errmsg。（`callId`: set__CocSet__c033__updateContact） → 结果：联系方式与附加说明落库。 （`src/views/set/basicSet/contactUs.vue#L158-L168`, `src/views/set/basicSet/contactUs.vue#L60-L68`）

### 完善信息字段页签（用户基础信息表单配置）（`flow_improve_info`）
- **触发入口**：`完善信息字段（页签）` / `activeNames === 'improveInfo' → <improve-info-set v-if="activeNames === 'improveInfo'"> 挂载 → async created → getFormConfig`（`src/views/set/cocSet.vue#L16-L18`, `src/views/set/basicSet/improveInfoSet.vue#L22-L30`）
- **前置条件**：接口返回 userBasicInfoForm 非空才渲染主体（v-if="userBasicInfoForm"）
  1. 条件：无条件 → async created 中 await this.getFormConfig()：GET /admin/chamberConfig/formConfig 取 data.userBasicInfoForm 赋给 userBasicInfoForm；随后渲染 <xhy-form :showReturnBtn="false" showAddFieldBtn :addfieldType="['user']" :isRefField="true" :form-id="userBasicInfoForm">。（`callId`: set__CocSet__c034__getFormConfig） → 结果：展示用户基础信息表单字段配置器（共享组件内部承担字段增删改与引用字段能力）。 （`src/views/set/basicSet/improveInfoSet.vue#L1-L32`）

### 发票设置页签（四类票据表单配置）（`flow_invoice_set`）
- **触发入口**：`发票设置（页签）` / `activeNames === 'invoiceSet' → <invoice-set v-if="activeNames === 'invoiceSet'"> 挂载 → async created → getFormConfig`（`src/views/set/cocSet.vue#L13-L15`, `src/views/set/basicSet/invoiceSet.vue#L48-L51`）
- **前置条件**：四个表单 ID 各自 v-if 保护（invoiceCompanyNormalForm / invoiceCompanySpecialForm / invoicePersonNormalForm / invoiceReceiverForm）；单位专票 :undeletable-fields="specialInvoiceUndeletableFields"（invoiceHeader、taxNumber 不可删）
  1. 条件：无条件 → async created 先记录 shId，再 await getFormConfig()（GET /admin/chamberConfig/formConfig），把 invoiceCompanyNormalForm / invoiceCompanySpecialForm / invoicePersonNormalForm / invoiceReceiverForm 四个表单 ID 分别绑定到「单位普票 19」「单位专票 20」「个人普票 21」「发票接收 22」四个 el-tab-pane 内的 xhy-form。（`callId`: set__CocSet__c035__getFormConfig） → 结果：四类发票字段与接收信息的配置器渲染完成。 （`src/views/set/basicSet/invoiceSet.vue#L3-L22`, `src/views/set/basicSet/invoiceSet.vue#L53-L60`）

### 界面设置页签首次加载（设置区 + 右侧手机预览）（`flow_mina_tab_init`）
- **触发入口**：`界面设置（页签）` / `activeNames === 'minaStyle' → <mina-style-workbench v-if="activeNames === 'minaStyle'" embedded/> 挂载 → 子组件 mina-settings created`（`src/views/set/cocSet.vue#L9-L12`, `src/views/set/minaStyle/index.vue#L237-L245`）
- **前置条件**：mina-settings 作为 workbench 左侧设置区常驻（<mina-settings ref="settings"/>）；右侧预览 v-show="previewOpen"，未读到配置时显示骨架 v-if="!loaded"
  1. 条件：无条件（三路请求在同一 Promise.all 中按源码顺序同步发起、无 await 阻塞、异步并发完成） → mina-settings created 先设 needSetDataKeyMixin = ['setHomeVis','setHomeObj','homeSortList']（setHomeVis 从缓存还原为真时按 setHomeObj.functionIds 补建列表），再调 getChamberSetInfo()：Promise.all 依次发起 globalConfig、minaStyleConfig、phoneListConfig；三路 errno 校验后先 publishConfig(minaData)（顺序不能反，避免 watch 把回填误判成未保存修改）再回填 wxSkin / iconShape / searchBoxStyle / guideShow / showArticleViews / showOverActivity / showArticleCategory / showCategoryAllTab / showPrivacyPolicy / minaBgColor / layerBgColor / minaCardSwitch（用 ?? 不用 ||）/ scoreBoardVisibleConfig / customTopColor / customTopColor2 / customBottomColor（# 开头时拆成「自定义」+ 色值）/ bgGradient，并取 globalData.privacyStatement。（`callId`: set__CocSet__c037__globalConfig, set__CocSet__c038__minaStyleConfig, set__CocSet__c039__phoneListConfig） → 结果：界面设置各项回显，右侧预览拿到已保存配置。 （`src/views/set/basicSet/minaSettings.vue#L1106-L1115`, `src/views/set/basicSet/minaSettings.vue#L1196-L1248`）
  2. 条件：无条件（同一 created 中紧随 getChamberSetInfo 之后同步调用） → getTagGroupList()：await getTagGroupList({ page: 1, size: 0, shId })（GET /admin/tag/groupList），errno === 0 时写入 tagGroupList，否则 $message.error(res.errmsg)；异常再提示「获取标签组列表失败」。（`callId`: set__CocSet__c061__getTagGroupList） → 结果：通讯录「自定义会员标签」候选就绪。 （`src/views/set/basicSet/minaSettings.vue#L1986-L2003`）
  3. 条件：无条件（workbench mounted 后经 requestIdleCallback 空闲调度，超时兜底 1500ms / setTimeout 800ms） → workbench mounted 依次注册 keydown 监听并 scheduleContent()、scheduleQr()；scheduleQr 调 loadQr()，在 this.qrCode 为空且 qrLoading 为假时 await get_wxCode({ id: this.$getShId() })（GET /admin/chamber/get_wxacode），仅 errno === 0 且 data 非空才写入 qrCode，异常置空。（`callId`: set__CocSet__c076__get_wxCode） → 结果：预览底部显示小程序码缩略图（可点击放大）。 （`src/views/set/minaStyle/index.vue#L241-L245`, `src/views/set/minaStyle/index.vue#L280-L299`）

### 手机实时预览（显示/隐藏、缩放、页签、取码兜底跳转）（`flow_preview`）
- **触发入口**：`显示预览 / 隐藏预览 / − / + / 首页 / 我的 / 底部按钮 / 二维码占位` / `@click="togglePreview(true)" / togglePreview(false)；@click="changeScale(-0.05)" / changeScale(0.05)；el-radio-group v-model="tab"；@click="goDashboardQr"；Ctrl/Cmd+B`（`src/views/set/minaStyle/index.vue#L17-L18`, `src/views/set/minaStyle/index.vue#L31-L42`, `src/views/set/minaStyle/index.vue#L103-L105`, `src/views/set/minaStyle/index.vue#L117-L120`）
- **前置条件**：previewOpen 初值优先读 localStorage 'xhy.minaStylePreview.open'，无记忆时 window.innerWidth >= 1500 才默认展开；缩放被夹在 0.7~1（changeScale 中 Math.min(1, Math.max(0.7, ...))）
  1. 条件：无条件 → togglePreview(open) 改写 previewOpen 并把 '1'/'0' 写入 localStorage OPEN_KEY（'xhy.minaStylePreview.open'）；Ctrl/Cmd+B 调同一方法；收起后显示悬浮入口 v-if="!previewOpen"（@click="togglePreview(true)"）。 → 结果：预览展开/收起并记住用户选择。 （`src/views/set/minaStyle/index.vue#L250-L253`, `src/views/set/minaStyle/index.vue#L305-L311`）
  2. 条件：无条件 → changeScale(delta) 把 scale 限制在 0.7~1 并写入 localStorage 'xhy.minaStylePreview.scale'；预览内 el-radio-group 在 home / mine / tabbar 间切换：tab === 'tabbar' 时渲染 MinaTabBarPreview，否则渲染 PhoneFrame 并按 tab 内含 MinaHomePreview 或 MinaMinePreview；PhoneFrame 的 @tab-click 由 onTabClick 回写 tab。 → 结果：右侧手机预览按页签与缩放实时渲染。 （`src/views/set/minaStyle/index.vue#L29-L90`, `src/views/set/minaStyle/index.vue#L258-L262`）
  3. 条件：仅在 this.qrCode 为空（取码失败或未绑定）时点击预览底部二维码占位 → goDashboardQr()：if (this.qrCode) return; 否则 this.$router.push('/dashboard/home') 前往控制台首页查看完整二维码。 → 结果：路由离开基础设置，跳转控制台首页。 （`src/views/set/minaStyle/index.vue#L103-L109`, `src/views/set/minaStyle/index.vue#L301-L304`）

### 首页模块显示设置（勾选、排序、保存）（`flow_mina_home_module`）
- **触发入口**：`首页模块显示 -> 设置 / 确 定 / 恢复默认顺序 / 内容设置` / `@click="showHomeVis" → 弹窗「确 定」@click="saveHomeSet"；@click="resetHomeModuleOrder"；@click="setHomeContent"`（`src/views/set/basicSet/minaSettings.vue#L73-L78`, `src/views/set/basicSet/minaSettings.vue#L302-L330`, `src/views/set/basicSet/minaSettings.vue#L374`）
- **前置条件**：弹窗内：自定义首页时 v-if="setHomeObj.type === 'customer'" 显示整块提示，模块列表走 v-else 模板；「内容设置」按钮仅 v-if="setHomeObj.type === 'customer'" 时出现；固定模块（搜索/轮播）不可拖动，「上移/下移」按钮 v-if="!isHomeModuleFixed(item.type)"
  1. 条件：无条件 → showHomeVis()：minaStyleConfig({ shId }) 取 homeModuleJson，functionIds 先 normalizeModuleIds 规范化（空时回退 data.homeModules），置 setHomeVis = true 并回写 setHomeObj.type / functionIds，buildHomeSortList(ids) 生成 19 行有序列表，最后 await fullTask.getHtmlStr(homeModuleJson.content, 'home') 还原自定义首页内容。（`callId`: set__CocSet__c040__minaStyleConfig） → 结果：弹窗按已保存配置回显模块勾选与顺序。 （`src/views/set/basicSet/minaSettings.vue#L1261-L1278`）
  2. 条件：无条件（全部为本地变更，不发请求） → el-checkbox 勾选、draggable 拖动（@end="onHomeSortEnd" 把搜索/轮播重新钉回最前）、「上移/下移」（moveHomeRow 相邻为固定行时不动）、「恢复默认顺序」（resetHomeModuleOrder 只还原顺序不改勾选并提示记得点确定）、「内容设置」打开自定义内容抽屉（Editor，handleCustomLayoutSave 回填 setHomeObj.content）；「取消」执行 setHomeVis = false。 → 结果：弹窗内变更集就绪待保存。 （`src/views/set/basicSet/minaSettings.vue#L1329-L1339`, `src/views/set/basicSet/minaSettings.vue#L340-L361`）
  3. 条件：仅当一个模块都没勾选时先弹 $confirm（确认按钮「仍要保存」/ 取消按钮「回去勾选」，取消则 return）；type === 'customer' 且内容 trim 后为空则 warning「请输入自定义内容！」并 return → saveHomeSet()：把勾选按列表顺序 pinFixedModuleIds 后组 homeModuleJson = { type, functionIds, content }，type === 'customer' 时先 await fullTask.setCosUrl(content, 'home') 转存富文本，再 updateMinaStyleConfig({ homeModuleJson, shId })；errno === 0 时关闭弹窗并 clearDraft({ homeModuleJson }) 同步预览总线。（`callId`: set__CocSet__c041__updateMinaStyleConfig） → 结果：首页模块顺序、显隐与自定义内容落库。 （`src/views/set/basicSet/minaSettings.vue#L1340-L1375`）

### 首页标题设置（`flow_mina_home_title`）
- **触发入口**：`首页标题设置 -> 设置 / 确 定 / 显示全部 / 只看已启用` / `@click="showTitVis" → 弹窗「确 定」@click="saveTitSet"；@click="titleShowAll = true|false"`（`src/views/set/basicSet/minaSettings.vue#L79-L83`, `src/views/set/basicSet/minaSettings.vue#L394-L415`）
- **前置条件**：标题字段按已启用模块裁剪：titleEnabledFields 在 titleModuleIds 为空时返回全部 TITLE_FIELDS（11 个标题 ↔ 模块类型映射）；「显示全部」v-if="hiddenTitleCount" ；「只看已启用」v-if="hiddenTitleCount" && v-if="titleShowAll"
  1. 条件：无条件 → showTitVis()：minaStyleConfig({ shId }) 后把 minaHomeTitMap 中后端返回的标题逐个回填，按 homeModuleJson.functionIds（空则 homeModules）计算 titleModuleIds（homeModuleJson.type === 'customer' 时置 []），titleShowAll = false，setTitVis = true。（`callId`: set__CocSet__c043__minaStyleConfig） → 结果：标题弹窗只列已启用模块对应的标题。 （`src/views/set/basicSet/minaSettings.vue#L1387-L1405`）
  2. 条件：仅在概况/风采/动态/热门活动/最新活动/地图/企业展示/专家风采/在线培训/最新供求十个标题都非空时 → saveTitSet() 逐项校验，空缺时依次 warning「请输入概况标题」「请输入风采标题！」…「请输入最新供求标题！」并 return；全部通过后 updateMinaStyleConfig({ ...this.minaHomeTitMap, shId })，errno === 0 时关闭弹窗并 clearDraft({ ...this.minaHomeTitMap })。（`callId`: set__CocSet__c044__updateMinaStyleConfig） → 结果：小程序首页各区块标题落库。 （`src/views/set/basicSet/minaSettings.vue#L1406-L1438`）

### 我的页设置（菜单显隐与改名）（`flow_mina_mine_page`）
- **触发入口**：`我的页 -> 设置 / 确 定 / 内容设置` / `@click="showMineVis" → 弹窗「确 定」@click="saveMineSet"；@click="setMineContentClick"`（`src/views/set/basicSet/minaSettings.vue#L134-L138`, `src/views/set/basicSet/minaSettings.vue#L575-L609`）
- **前置条件**：自定义我的页时「内容设置」按钮 v-if="setMineConfigType === 'customer'"；菜单项复选框与标题输入框在自定义内容模式下 :disabled
  1. 条件：无条件 → showMineVis()：minaStyleConfig({ shId }) 取 myMenuConfigJson（type / content / configs）与 minePageSetting；对 mineMap 逐项用 configs 里同 no 的 name 更新 updateName；bitwiseToArr(minePageSetting, 31) 还原勾选、补齐到 31 位，并在缺失 20/29/30/31 时强制置 true，setMineVis = true。（`callId`: set__CocSet__c049__minaStyleConfig） → 结果：我的页各菜单项的显隐与自定义名称回显。 （`src/views/set/basicSet/minaSettings.vue#L1632-L1667`）
  2. 条件：仅当 mineMap 每项 updateName 都非空时；type === 'customer' 且内容 trim 后为空则 warning「请输入自定义内容！」并 return → saveMineSet()：拼 myMenuConfigJson = { type, content, configs }（customer 时先 await fullTask.setCosUrl(content, 'mina')），mineList 经 bitwiseToNum 合成 minePageSetting，再 updateMinaStyleConfig({ minePageSetting, shId, myMenuConfigJson })；errno === 0 时关闭弹窗并 clearDraft 同步预览。（`callId`: set__CocSet__c050__updateMinaStyleConfig） → 结果：我的页菜单配置落库。 （`src/views/set/basicSet/minaSettings.vue#L1669-L1709`）

### 底部按钮设置（名称与显隐、排序）（`flow_mina_bottom_bar`）
- **触发入口**：`底部按钮设置 -> 设置 / 确 定` / `@click="showBotTextVis" → 弹窗「确 定」@click="saveBotTextSet"`（`src/views/set/basicSet/minaSettings.vue#L163-L168`, `src/views/set/basicSet/minaSettings.vue#L612-L647`）
- **前置条件**：home 项固定最前、mine 项固定最后（onDragStart/onDrop 对这两项禁用拖拽）；弹窗内名称输入框 maxlength="5"（占位提示「最多5个字符」）
  1. 条件：无条件 → showBotTextVis()：minaStyleConfig({ shId }) 取 customBottomConfig，按路径把接口项与本地默认项合并（接口顺序优先，本地多出的项追加在后），再把 type === 'home' 项移到首位、type === 'mine' 项移到末位，botTextVis = true。（`callId`: set__CocSet__c051__minaStyleConfig） → 结果：底部按钮列表按已保存顺序与名称回显。 （`src/views/set/basicSet/minaSettings.vue#L1712-L1774`）
  2. 条件：无条件 → saveBotTextSet()：updateMinaStyleConfig({ shId, customBottomConfig: this.customBottomConfig })，errno === 0 时关闭弹窗并 clearDraft({ customBottomConfig: this.customBottomConfig.slice() })。（`callId`: set__CocSet__c052__updateMinaStyleConfig） → 结果：底部按钮名称与显隐落库。 （`src/views/set/basicSet/minaSettings.vue#L1777-L1786`）

### 通讯录设置（分类显示、籍贯与区域）（`flow_mina_contact_book`）
- **触发入口**：`通讯录设置 -> 设置 / 确 定` / `@click="showBookVis" → 弹窗「确 定」@click="saveBookSet"`（`src/views/set/basicSet/minaSettings.vue#L181-L186`, `src/views/set/basicSet/minaSettings.vue#L418-L572`）
- **前置条件**：「分类显示」至少选择一个分类（phoneListType 不能为空）；「总会名称」mallListPrimaryName 不能为空；市级籍贯 / 市级区域选中时需先在下拉里选到市
  1. 条件：无条件 → showBookVis()：phoneListConfig({ shId }) 后把返回键值逐个 $set 进 chamberObj，解析 mallListCategory / mallListTag / mallListContact / mallListCustomMemberTag（逗号串转数组）、nativeLevel / nativeCode、regionLevel / regionCode、phoneListType、mallListPrimaryName（缺省 chamberDisplayName）、mallListBranchShow(?? 1)、showMemberCount(?? false)、mallListBranchDivide(?? 1)、exchangeCardEnable(?? false)，置 setBookVis = true 后同步调 getRegionArr()、getNativeCode()、getRegionCode()。（`callId`: set__CocSet__c046__phoneListConfig） → 结果：通讯录分类、标签、联系人、籍贯与区域的已保存值回显。 （`src/views/set/basicSet/minaSettings.vue#L1450-L1503`）
  2. 条件：仅在 Vuex state.regionList 为空时真正发包；否则直接深拷贝缓存 → getRegionArr()：await regionList({})（GET /admin/region/regionList），errno === 0 时 this.$store.commit('regionList', res.data || []) 并回填 regionList / miniRegionList；随后深拷贝 Vuex regionList 供省市级联使用（删掉省市层多余 childrens，miniRegionList 的 regionCode 转字符串）。（`callId`: set__CocSet__c047__regionList） → 结果：籍贯/区域的市县候选与回显就绪。 （`src/views/set/basicSet/minaSettings.vue#L1504-L1528`）
  3. 条件：仅在市级籍贯/市级区域已选、分类至少选一项、总会名称非空时 → saveBookSet()：按 nativeLevel === 2 && this.bookType.includes(4) 取 nativeCodeArr 末项（否则取 nativeValue），按 regionLevel === 2 && this.bookType.includes(5) 取 regionCodeArr 末项；phoneListType 为空时切到「分类显示」页签并 warning；最后 updatePhoneListConfig({ shId, mallListCategory, mallListTag, mallListContact, mallListCustomMemberTag, nativeLevel, nativeCode, regionLevel, regionCode, phoneListType, mallListPrimaryName, mallListBranchShow, showMemberCount, mallListBranchDivide, exchangeCardEnable })，errno === 0 关闭弹窗。（`callId`: set__CocSet__c048__updatePhoneListConfig） → 结果：通讯录显示设置落库。 （`src/views/set/basicSet/minaSettings.vue#L1580-L1630`）

### 自定义隐私协议内容（Editor 抽屉保存）（`flow_mina_privacy`）
- **触发入口**：`自定义隐私协议 -> 设置 / 确定 / 取消` / `@click="setPrivacyContent" → 抽屉内 Editor → @click="handlePrivacySave"；@click="handlePrivacyCancel"`（`src/views/set/basicSet/minaSettings.vue#L259-L262`, `src/views/set/basicSet/minaSettings.vue#L284-L292`）
- **前置条件**：抽屉 title「自定义隐私协议内容」、direction rtl、:wrapperClosable="false"，内容区 v-if="privacy.vis"；「取消」只关抽屉不保存
  1. 条件：无条件 → setPrivacyContent()：await fullTask.getHtmlStr(this.privacyStatement, 'privacyStatement') 把已保存富文本还原为编辑器内容后打开抽屉，编辑器为共享组件 comp__components__135Editor（:config-height="580" :z-index="3000"）。 → 结果：抽屉打开并带出既有隐私协议内容。 （`src/views/set/basicSet/minaSettings.vue#L1137-L1140`）
  2. 条件：无条件（保存失败不关闭抽屉） → handlePrivacySave()：先 await fullTask.setCosUrl(this.privacy.tempContent, 'privacyStatement') 把编辑器内容转存 COS，再 updateGlobalConfig({ shId, privacyStatement })；errno === 0 才关闭抽屉，否则 warning res.errmsg。（`callId`: set__CocSet__c036__updateGlobalConfig） → 结果：隐私协议富文本内容落库。 （`src/views/set/basicSet/minaSettings.vue#L1144-L1153`）

### 评论设置（允许显示的评论类型）（`flow_mina_comment`）
- **触发入口**：`评论开启 -> 设置 / 确 定` / `@click="showCommentVis" → 弹窗「确 定」@click="saveCommentSet"`（`src/views/set/basicSet/minaSettings.vue#L228-L233`, `src/views/set/basicSet/minaSettings.vue#L700-L716`）
- **前置条件**：可选类型由 commentMap 固定：活动 1 / 新闻 2 / 相册 3 / 供求 4
  1. 条件：无条件 → showCommentVis()：globalConfig({ shId }) 取 res.data.commentType（逗号串），先置 setCommentVis = true 打开弹窗，再 split 成 setList 回填勾选。（`callId`: set__CocSet__c045__globalConfig） → 结果：已开启的评论类型回显勾选。 （`src/views/set/basicSet/minaSettings.vue#L1439-L1449`）
  2. 条件：无条件 → saveCommentSet()：updateGlobalConfig({ commentType: this.setList.join(','), shId })，errno === 0 时关闭弹窗。（`callId`: set__CocSet__c059__updateGlobalConfig） → 结果：评论类型配置落库。 （`src/views/set/basicSet/minaSettings.vue#L1913-L1921`）

### 入会弹窗提示设置（`flow_mina_apply_popup`）
- **触发入口**：`入会弹窗提示设置 -> 设置 / 确 定 / 重 置` / `@click="applyPopup" → 弹窗「确 定」@click="savePopUpSet"、「重 置」@click="applyTipTitle=baseApplyTipTitle"`（`src/views/set/basicSet/minaSettings.vue#L253-L258`, `src/views/set/basicSet/minaSettings.vue#L650-L670`）
- **前置条件**：文本框 maxlength 72、show-word-limit，提示最多四行；「重 置」只把内容回退为 baseApplyTipTitle（不提交）
  1. 条件：无条件 → applyPopup()：globalConfig({ shId }) 取 res.data.memberApplyTips 写入 applyTipTitle，并打开弹窗。（`callId`: set__CocSet__c053__globalConfig） → 结果：当前入会弹窗提示文案回显。 （`src/views/set/basicSet/minaSettings.vue#L1789-L1798`）
  2. 条件：无条件 → savePopUpSet()：updateGlobalConfig({ shId, memberApplyTips: this.applyTipTitle })，errno === 0 时关闭弹窗。（`callId`: set__CocSet__c054__updateGlobalConfig） → 结果：入会弹窗提示文案落库。 （`src/views/set/basicSet/minaSettings.vue#L1800-L1808`）

### 首页搜索提示文字设置（`flow_mina_nav_search`）
- **触发入口**：`首页搜索提示文字 -> 设置 / 确 定` / `@click="navSearchEdit" → 弹窗「确 定」@click="navSearchEnter"`（`src/views/set/basicSet/minaSettings.vue#L108-L113`, `src/views/set/basicSet/minaSettings.vue#L671-L682`）
- **前置条件**：提示文字字段存在 xhy_mina_style_config.search_nav_place_holder，读取与保存都走 minaStyleConfig 系列接口（旧实现误读 globalConfig 导致回显永远为空）
  1. 条件：无条件 → navSearchEdit()：读 minaStyleConfig({ shId }) 的 data.searchNavPlaceHolder 写入 navSearch，再打开弹窗（输入框 maxlength 20）。（`callId`: set__CocSet__c055__minaStyleConfig） → 结果：首页搜索提示文字回显。 （`src/views/set/basicSet/minaSettings.vue#L1812-L1821`）
  2. 条件：无条件（errno !== 0 时直接 return，不关弹窗） → navSearchEnter()：updateMinaStyleConfig({ searchNavPlaceHolder: this.navSearch, shId })，成功后关闭弹窗并 clearDraft({ searchNavPlaceHolder }) 让右侧预览搜索框即时更新。（`callId`: set__CocSet__c056__updateMinaStyleConfig） → 结果：搜索提示文字落库并同步预览。 （`src/views/set/basicSet/minaSettings.vue#L1823-L1835`）

### 专家风采字段设置（`flow_mina_expert_field`）
- **触发入口**：`专家风采字段设置 -> 设置 / 确 定` / `@click="showExpertStyleField" → 弹窗「确 定」@click="saveExpertStyleField"`（`src/views/set/basicSet/minaSettings.vue#L193-L198`, `src/views/set/basicSet/minaSettings.vue#L378-L392`）
- **前置条件**：可选字段见 expertStyleFieldMap：职称 positionalTitles / 学历 education / 从事专业 specialWork / 单位名称 companyName / 单位职务 companyJob / 专家编号 expertNo
  1. 条件：无条件 → showExpertStyleField()：globalConfig({ shId }) 取 data.expertGuideConfig（可能为 null，故用 || '' 兜底后 String().split(',').filter(Boolean)），写入 expertStyleField 并打开弹窗。（`callId`: set__CocSet__c057__globalConfig） → 结果：已勾选的专家展示字段回显。 （`src/views/set/basicSet/minaSettings.vue#L1850-L1862`）
  2. 条件：无条件 → saveExpertStyleField()：expertGuideConfig = this.expertStyleField.join(',') 后 updateGlobalConfig({ shId, expertGuideConfig })，errno === 0 时关闭弹窗。（`callId`: set__CocSet__c042__updateGlobalConfig） → 结果：专家风采展示字段落库。 （`src/views/set/basicSet/minaSettings.vue#L1376-L1386`）

### 排行榜设置（位运算合成，无读取接口）（`flow_mina_rank`）
- **触发入口**：`积分排行榜 -> 设置 / 确 定` / `@click="showMinaRank" → 弹窗「确 定」@click="saveScoreBoardVisibleConfig"`（`src/views/set/basicSet/minaSettings.vue#L247-L252`, `src/views/set/basicSet/minaSettings.vue#L683-L699`）
- **前置条件**：勾选项固定两项：「用户积分」（第 0 位）、「会员积分」（第 1 位）
  1. 条件：无条件（不发请求，直接用已回显的 scoreBoardVisibleConfig） → showMinaRank() 用 getBitValue(scoreBoardVisibleConfig, 0/1) 逐位还原勾选重建 scoreBoardVisibleConfigCheckList，再打开弹窗（旧实现往数组 push 会导致弹窗反复打开时带上次勾选与重复项）。 → 结果：排行榜勾选按已保存值回显。 （`src/views/set/basicSet/minaSettings.vue#L1838-L1848`）
  2. 条件：无条件 → saveScoreBoardVisibleConfig()：用 setBitValue 按勾选合成 scoreBoardVisibleConfig（先本地回显再提交），再 updateMinaStyleConfig({ scoreBoardVisibleConfig, shId })，errno === 0 关闭弹窗。（`callId`: set__CocSet__c058__updateMinaStyleConfig） → 结果：积分排行榜显隐配置落库。 （`src/views/set/basicSet/minaSettings.vue#L1894-L1911`）

### 界面设置整屏保存（保存并提交）（`flow_mina_save_all`）
- **触发入口**：`保存并提交` / `@click="submitChamber"（v-prevent-re-click）`（`src/views/set/basicSet/minaSettings.vue#L280-L283`）
- **前置条件**：按钮固定渲染在保存条，无额外 v-if；仅当 wxSkinSet !== '自定义' 时先清空 customTopColor / customTopColor2 并把 bgGradient 置 false
  1. 条件：无条件 → submitChamber()：先把非自定义皮肤下的渐变色字段清零，再 updateMinaStyleConfig({ wxSkin, iconShape, searchBoxStyle, guideShow, showArticleViews, minaBgColor, layerBgColor, minaCardSwitch, shId, customTopColor, customTopColor2, customBottomColor（=== '自定义' 时取 customBottomColorValue）, bgGradient, showOverActivity, showArticleCategory, showCategoryAllTab, showPrivacyPolicy, scoreBoardVisibleConfig })；errno === 0 时用 clearDraft 把这整套值同步进预览总线，顶部「有未保存的修改」消失。（`callId`: set__CocSet__c060__updateMinaStyleConfig） → 结果：界面设置整屏视觉配置落库并同步预览。 （`src/views/set/basicSet/minaSettings.vue#L1924-L1975`）

### 会员查询设置（复用列表自定义列弹窗）（`flow_mina_member_search`）
- **触发入口**：`会员查询设置 -> 设置（下拉：全部 / 个人 / 单位）` / `el-dropdown @command="handleMemberSearchSetting"`（`src/views/set/basicSet/minaSettings.vue#L199-L209`, `src/views/set/basicSet/minaSettings.vue#L1981-L1984`）
- **前置条件**：下拉项按 v-if="$isMixedMemberType()"（全部）、v-if="$allowMemberType(1)"（个人）、v-if="$allowMemberType(2)"（单位）裁剪
  1. 条件：无条件 → handleMemberSearchSetting(command) 把 command 写入 memberSearchType，再把 $refs.customTableColumn.isVisible 置 true 打开共享列设置弹窗 <custom-table-column ref="customTableColumn" :list-type="13" :sub-type="memberSearchType" subject-id="" :onlyUseDialog="true">；列配置读写都在该组件内部：读取走 src/api/activity.js#getListColumns（经 RequestCacheDecorator 缓存，cacheTimeSec 1），点「保存」时走 src/api/activity.js#updateListColumns。 → 结果：打开会员名录查询列的显示设置弹窗。 （`src/views/set/basicSet/minaSettings.vue#L717-L718`, `src/views/set/basicSet/minaSettings.vue#L1981-L1984`）

### 跳转首页图标 / 自定义模块设置（/set/homeIcon）（`flow_mina_cross_page`）
- **触发入口**：`图标风格 -> 去设置；首页模块显示弹窗内 type === 18 已勾选行的「设置」` / `@click="goHomeIcon"；@click="goCustomModuleSet"（父级 v-else-if="item.type === 18 && item.checked"）`（`src/views/set/basicSet/minaSettings.vue#L114-L124`, `src/views/set/basicSet/minaSettings.vue#L351-L352`）
- **前置条件**：goCustomModuleSet 仅在「首页模块显示」弹窗打开、存在 type === 18 且已勾选的模块行时出现
  1. 条件：无条件 → goHomeIcon() 直接 this.$router.push('/set/homeIcon')，进入控制台首页图标设置页（目标页 set__homeIcon），工具栏图标内容在那一页维护。 → 结果：路由离开基础设置，进入首页图标设置。 （`src/views/set/basicSet/minaSettings.vue#L1121-L1123`）
  2. 条件：仅在 homeSortList 非空时才回写勾选（if (this.homeSortList.length)） → goCustomModuleSet() 先把已勾选模块 id 经 pinFixedModuleIds 同步回 setHomeObj.functionIds（供返回时按缓存补建列表），再 this.$router.push({ path: '/set/homeIcon', query: { type: 'customModule' } })（目标页 set__homeIcon）。 → 结果：带 type=customModule 跳转到自定义模块设置页。 （`src/views/set/basicSet/minaSettings.vue#L1181-L1194`）

### 积分规则（有效期与各场景积分）（`flow_points_rule`）
- **触发入口**：`积分规则（页签）/ 保存` / `activeNames === 'pointsRule' → <points-rule v-if="activeNames === 'pointsRule'"> 挂载 → created → getConfig；@click="saveConfig()"`（`src/views/set/cocSet.vue#L32-L34`, `src/views/set/basicSet/pointsRule.vue#L53-L55`）
- **前置条件**：三类有效期用 el-input-number（:min="0" :precision="0"），留空或 0 表示永久有效；每个积分项由共享组件 set-point-rule 渲染规则输入
  1. 条件：无条件 → created 调 getConfig()：await scoreConfig({ shId })（GET /admin/chamberConfig/scoreConfig），errno 非 0 时 warning 并 return，否则把 data 写入 ruleObj；各规则项由 <set-point-rule v-model="ruleObj[key]"> 渲染（登录系统、会费缴纳、阅读文章、发表评论、发布供求、点赞、赞助、会员投稿）。（`callId`: set__CocSet__c062__scoreConfig） → 结果：积分规则与有效期回显。 （`src/views/set/basicSet/pointsRule.vue#L100-L108`, `src/views/set/basicSet/pointsRule.vue#L45-L51`）
  2. 条件：无条件 → saveConfig()：拷贝 ruleObj，把 userPointValidDays / memberPointValidDays / expertPointValidDays 的 undefined / null / '' 归一为 0，再 await updateScoreConfig(JSON.stringify(params))（POST /admin/chamberConfig/updateScoreConfig），按 errno 用 success/warning 弹 res.errmsg。（`callId`: set__CocSet__c063__updateScoreConfig） → 结果：积分规则与有效期落库。 （`src/views/set/basicSet/pointsRule.vue#L110-L117`）

### 流程设置（各业务审核流程绑定）（`flow_process_set`）
- **触发入口**：`流程设置（页签）/ 保存` / `activeNames === 'processSet' → <process-set v-if="activeNames === 'processSet'"> 挂载 → created；@click="saveProcess()"`（`src/views/set/cocSet.vue#L25-L27`, `src/views/set/basicSet/processSet.vue#L23`）
- **前置条件**：必绑流程（requiredProcessTypes：memberApply / companyMemberApply / expertApply）不显示「不审核」选项且不可 clearable；非必绑流程可选择「不审核」（value 0）
  1. 条件：无条件（两个方法在 created 中先后调用，各自 await 内部接口，互不阻塞对方发起） → created 中先调 getProcessList()：await templateList({ shId, page: 1, limit: 0 })（GET /admin/process/template/list）取 data.list 写入 processList 供下拉；再调 getProcessConfig()：await processConfig({ shId })（GET /admin/chamberConfig/processConfig）把 data 写入 changeProcess 回显各业务已绑定流程。（`callId`: set__CocSet__c064__templateList, set__CocSet__c065__processConfig） → 结果：12 类业务（发文审核、入会申请、专家库、任职、积分、信息变更、等级变更等）的流程下拉与已绑定值回显。 （`src/views/set/basicSet/processSet.vue#L101-L130`）
  2. 条件：无条件 → saveProcess()：以 { shId } 为基底，把 changeProcess 每个键展开成参数（空值归一为 0），再 await updateProcessConfig(params)（POST /admin/chamberConfig/updateProcessConfig），按 errno 用 success/warning 弹 res.errmsg。（`callId`: set__CocSet__c066__updateProcessConfig） → 结果：各业务审核流程绑定关系落库。 （`src/views/set/basicSet/processSet.vue#L132-L140`, `src/views/set/basicSet/processSet.vue#L40-L79`）

### 用户后台设置页签初始化（登录方式、菜单显示数据）（`flow_user_backend_init`）
- **触发入口**：`用户后台设置（页签）/ 菜单显示 -> 设置` / `activeNames === 'mmsSet' → <user-backend-settings v-if="activeNames === 'mmsSet'"> 挂载 → created；@click="showMmsMenu"`（`src/views/set/cocSet.vue#L19-L21`, `src/views/set/basicSet/userBackendSettings.vue#L4-L9`）
- **前置条件**：加载失败或后续接口异常只影响本页签内容，不阻塞其他页签；菜单显示弹窗宽度 750px、树容器高 500px 可滚动
  1. 条件：无条件 → created 调 getChamberSetInfo()：globalConfig({ shId }) 后回填 mmsImproveType（默认 0）与 mmsLoginBgImg（默认空串），并把 mmsLoginConfig 交给 getMmsLogin() 按位解析（1 账密、2 短信、4 小程序、8 邮箱）重建 checkList。（`callId`: set__CocSet__c067__globalConfig） → 结果：登录方式勾选、完善信息方式、登录页背景图回显。 （`src/views/set/basicSet/userBackendSettings.vue#L197-L215`, `src/views/set/basicSet/userBackendSettings.vue#L282-L296`）
  2. 条件：无条件 → showMmsMenu()：getMmsRouteList({ shId })（GET /admin/mmsRoute/getMmsRouteList）在 .then 回调里把返回一级菜单按分支重建：routePath === '/submission'（会员投稿，回显 selectedCategoryId）、isExtend（自定义拓展菜单，注入 articleList 用于文章标题回显）等；随后 setMmsMenuShowVis = true 打开弹窗，$nextTick 里 setCheckedKeys 回显勾选，treeExpandData 置空。（`callId`: set__CocSet__c068__getMmsRouteList） → 结果：菜单显示弹窗按已保存配置回显菜单树、名称、勾选与会员投稿栏目。 （`src/views/set/basicSet/userBackendSettings.vue#L216-L280`）
  3. 条件：无条件（在同一 .then 回调内紧随弹窗打开后同步调用，两个请求互不等待） → getCategoryOptions()：newsCategoryList({ shId })（GET /admin/infoApp/category/categoryList）填充 categoryOptions，供会员投稿的 el-cascader「请选择栏目」使用；getHomeArticleList()：getDistinctList({ shId, page: 1, limit: 0, publishStatus: 1 })（GET /admin/infoApp/article/getDistinctList）填充 homeArticleList，供首页节点的文章下拉使用。（`callId`: set__CocSet__c074__newsCategoryList, set__CocSet__c071__getDistinctList） → 结果：栏目级联候选与首页文章候选就绪。 （`src/views/set/basicSet/userBackendSettings.vue#L272-L280`, `src/views/set/basicSet/userBackendSettings.vue#L523-L538`, `src/views/set/basicSet/userBackendSettings.vue#L585-L593`）

### 编辑并保存会员后台菜单树（含远程文章搜索）（`flow_user_backend_mms_tree`）
- **触发入口**：`添加自定义菜单 / 确定 / 文章搜索下拉（远程搜索）` / `@click.stop="addFirstLevelRoute"、@click="saveMMSRouterTree"、el-select :remote-method="(query)=>{querySearchAsync(query,data)}"`（`src/views/set/basicSet/userBackendSettings.vue#L106`, `src/views/set/basicSet/userBackendSettings.vue#L108-L137`, `src/views/set/basicSet/userBackendSettings.vue#L140-L143`）
- **前置条件**：addFirstLevelRoute 与 saveMMSRouterTree 都先跑 validateExtendMmsMenuList：逐个自定义一级菜单要求名称非空、必须至少有一个二级菜单，且每个二级菜单名称非空并已选文章；名称重名检测不在此方法内，而在输入框 change 的 extendMenuChange 中（命中即清空该输入并 warning）；二级菜单「+」入口 v-if="data.children"、删除入口 v-if="data.isExtend"、文章远程下拉 v-if="data.isExtend && !data.children"；会员投稿 onShow 为真但未选栏目时保存会被拦下
  1. 条件：仅在 queryString.trim() 非空时（空串直接 return） → querySearchAsync(queryString, secondMenu)：getDistinctList({ shId, page: 1, limit: 10, title: queryString, publishStatus: 1 })（GET /admin/infoApp/article/getDistinctList），errno !== 0 静默 return，否则把 data.list 映射为 { id, title } 写入 secondMenu.articleList 供远程下拉。（`callId`: set__CocSet__c070__getDistinctList） → 结果：自定义菜单可按文章标题实时搜索并选中，选中后 extendMenuArticleSelect 会写入子菜单名称（同一级下重复文章会被拦并清空）。 （`src/views/set/basicSet/userBackendSettings.vue#L503-L521`, `src/views/set/basicSet/userBackendSettings.vue#L477-L500`）
  2. 条件：无条件（纯本地数据变更，不发请求） → addFirstLevelRoute 先跑 validateExtendMmsMenuList，通过后追加 { chamberMmsRouteId: Date.now(), isExtend: 1, name: '', onShow: true, routeName: '自定义菜单N', routePath: '', type: 3, children: [] } 并勾选新节点；addSecondLevelRoute 校验同级二级菜单名称/文章都已填后追加子节点；deleteRoute 按是否有一级/二级结构移除；extendMenuChange 检测重名（重名则清空并 warning「请勿输入重复的菜单名称：X」）。 → 结果：待保存的菜单树结构就绪。 （`src/views/set/basicSet/userBackendSettings.vue#L378-L475`）
  3. 条件：仅当自定义拓展菜单通过 validateExtendMmsMenuList 校验、且会员投稿节点已选栏目（或未开启会员投稿）时 → saveMMSRouterTree()：先调 validateExtendMmsMenuList()，校验不过即 warning 并 return（不发请求）；再按 getCheckedKeys / getHalfCheckedKeys 经 changeMenuListOnShow 回写 onShow（并 delete 子节点 articleList），把 routeName 同步到 routePath；若 /submission 节点 onShow 为真而 selectedCategoryId 为空则 warning「开启会员投稿，请选择一个栏目！」并返回；否则合并 mmsMenuList 与 extendMmsMenuList 为 mmsMenu，调用 updateMmsRouteList({ shId, mmsRouteList: mmsMenu })（POST /admin/mmsRoute/updateMmsRouteList）在 .then 回调里按 errno 弹 errmsg，随后关闭弹窗（业务 errno 非 0 也会关闭）。（`callId`: set__CocSet__c069__updateMmsRouteList） → 结果：会员后台菜单树、名称与显示状态落库。 （`src/views/set/basicSet/userBackendSettings.vue#L351-L376`）

### 登录方式 / 完善信息方式 / 登录页背景图（change 即保存）（`flow_user_backend_switches`）
- **触发入口**：`小程序登录 / 短信登录 / 账密登录 / 邮箱登录；简单完善 / 详细完善；登录页背景图上传或删除` / `el-checkbox-group @change="handleCheckListChange"；el-radio-group @change="handleMmsImproveTypeChange"；el-upload :http-request="httpRequestCosLoginBg" → onLoginBgUploaded → cropper-pic → onLoginBgCropped；@click="deleteMmsLoginBgImg"`（`src/views/set/basicSet/userBackendSettings.vue#L10-L18`, `src/views/set/basicSet/userBackendSettings.vue#L19-L50`, `src/views/set/basicSet/userBackendSettings.vue#L51-L64`）
- **前置条件**：每种登录方式复选框 :disabled="shouldBeDisabled(label)"，即只剩该项被勾选时禁用，保证至少保留一种登录方式；登录页背景图上传后先经 cropper-pic（:fixedNumber="[54, 65]"，autoCrop 540×650）裁切
  1. 条件：无条件（勾选变化即提交） → handleCheckListChange()：把 checkList（'1' 账密 / '2' 短信 / '4' 小程序 / '8' 邮箱）经 decimalValue 求和成位掩码，updateGlobalConfig({ shId, mmsLoginConfig: this.decimalValue || 0 })，按 errno 用 success/warning 弹 res.errmsg。（`callId`: set__CocSet__c073__updateGlobalConfig） → 结果：会员系统登录方式即时落库。 （`src/views/set/basicSet/userBackendSettings.vue#L573-L580`, `src/views/set/basicSet/userBackendSettings.vue#L192-L196`）
  2. 条件：无条件 → 登录页背景图：httpRequestCosLoginBg 调 cosUploadFileObj({ filePath, typeName: 'chamber', type: 'loginBg' }) 上传 COS，成功回调 onLoginBgUploaded 打开 cropper-pic 裁切；onLoginBgCropped 回填 mmsLoginBgImg 后调 saveMmsLoginBgImg() → updateGlobalConfig({ shId, mmsLoginBgImg: this.mmsLoginBgImg || '' })；「×」按钮 v-if="mmsLoginBgImg" 时 deleteMmsLoginBgImg() 先清空再调同一保存方法。（`callId`: set__CocSet__c072__updateGlobalConfig） → 结果：登录页左侧背景图落库（删除即写空串，恢复系统默认渐变背景）。 （`src/views/set/basicSet/userBackendSettings.vue#L540-L572`, `src/views/set/basicSet/userBackendSettings.vue#L146-L148`）
  3. 条件：无条件（单选变化即提交） → handleMmsImproveTypeChange()：把 el-radio-group 的 0（简单完善）/ 1（详细完善）写入 updateGlobalConfig({ shId, mmsImproveType: this.mmsImproveType })，按 errno 弹 res.errmsg。（`callId`: set__CocSet__c075__updateGlobalConfig） → 结果：会员首次登录关键信息缺失时的完善方式即时落库。 （`src/views/set/basicSet/userBackendSettings.vue#L596-L603`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `set__CocSet__c001__getFormConfig` | getFormConfigMixin | `GET /admin/chamberConfig/formConfig` | `2d634e51ae806676055857e8def08fa8e445f378df06f715ec30cc4e78ccc51d` | if (resData) return resData; | `src/common/mixins/requestDataMixins.js#L33` |
| `set__CocSet__c002__getSealAuthInfo` | loadAuthInfo | `GET /admin/document/seal/authInfo` | `92853fb9e3b5bb368768a9144553c2b33535800048059c281fb115c5eb35aca7` | - | `src/views/process/document/sealManage.vue#L249` |
| `set__CocSet__c003__getSealList` | loadSealList | `GET /admin/document/seal/list` | `54d8d33b838227c37d0022a7e649e7e4d54f37a1e54d19fd3dcf0931c2242643` | - | `src/views/process/document/sealManage.vue#L271` |
| `set__CocSet__c004__getSealAuthUrl` | 去认证 | `POST /admin/document/seal/authUrl` | `1aeafa77d5445e5be9d76f2e754999f336c3d24ea40cdbafe8104a0abd9a510d` | if (this.authSubmitting) return ; if (!valid) return | `src/views/process/document/sealManage.vue#L322-L325` |
| `set__CocSet__c005__syncSealAuth` | 我已认证，刷新 | `POST /admin/document/seal/authSync` | `887f71cc61fc70a165f5c11b4fbaa7e8c1f23699ae654d4722afa36f4a39874a` | if (this.authSyncing) return | `src/views/process/document/sealManage.vue#L351` |
| `set__CocSet__c006__uploadSeal` | 上 传 | `POST /admin/document/seal/upload` | `6f0f4d5c18000cd5a76903d76f84218461ce2f944ad9e4bdd3b1806c308c5843` | if (!this.sealFile) return this.$message.warning('请选择印章图片') ; if (imageError) return this.$message.warning(imageError) | `src/views/process/document/sealManage.vue#L426` |
| `set__CocSet__c007__removeSeal` | 删除 | `POST /admin/document/seal/remove` | `8823c55545a8c546a4056e8338ac592ea3cb8e85b879c7c1d9cf1bb952978435` | if (!row \|\| !row.asignSealId) return | `src/views/process/document/sealManage.vue#L449` |
| `set__CocSet__c008__get_newWxCode` | 重新加载 | `GET /admin/chamber/createNewWxacode` | `bae9e05c77af16dc1674c09bceea3fbf705b1d38a81fce48acc6c8686e3d9bf8` | - | `src/views/set/basicSet/basicSettings.vue#L315-L317` |
| `set__CocSet__c009__updateGlobalConfig` | 保存并提交 | `POST /admin/chamberConfig/updateGlobalConfig` | `e179183d22b6b71103fe6c34f6cdcebdca1bdf2afa25d3a8a77bbc16e80658d1` | if (!this.sessionYears \|\| !(/(^[1-9]\d*$)/.test(this.sessionYears))) return this.$message.warning('每届时长应为正整数！请重新设置！'); ; if (!this.articleNewFlag \|\| !(/(^[1-9]\d*$)/.test(this.a... | `src/views/set/basicSet/basicSettings.vue#L341-L348` |
| `set__CocSet__c010__updateMinaStyleConfig` | 保存并提交 | `POST /admin/chamberConfig/updateMinaStyleConfig` | `3d11114767813235b08454a4eadf7fc664aef8c24d9f6661de78a67afb4b5ae9` | if (!this.sessionYears \|\| !(/(^[1-9]\d*$)/.test(this.sessionYears))) return this.$message.warning('每届时长应为正整数！请重新设置！'); ; if (!this.articleNewFlag \|\| !(/(^[1-9]\d*$)/.test(this.a... | `src/views/set/basicSet/basicSettings.vue#L349-L352` |
| `set__CocSet__c011__updateBaseConfig` | 保存并提交 | `POST /admin/chamber/updateBaseConfig` | `b463785dd967da861684321e831909cf3a3f45d56da11090b5ccf6357be97139` | if (!this.sessionYears \|\| !(/(^[1-9]\d*$)/.test(this.sessionYears))) return this.$message.warning('每届时长应为正整数！请重新设置！'); ; if (!this.articleNewFlag \|\| !(/(^[1-9]\d*$)/.test(this.a... | `src/views/set/basicSet/basicSettings.vue#L353-L357` |
| `set__CocSet__c012__get_wxCode` | getWxCode | `GET /admin/chamber/get_wxacode` | `52019431188f082c18b22844d43dd8852eb99ace0bb0f0088a031b594b518fdb` | - | `src/views/set/basicSet/basicSettings.vue#L386-L388` |
| `set__CocSet__c013__globalConfig` | getChamberSetInfo | `GET /admin/chamberConfig/globalConfig` | `c74ce41a7914b00ea3ed122f9cda336b7918befc211c639d58d2204ac9f20fd0` | - | `src/views/set/basicSet/basicSettings.vue#L396` |
| `set__CocSet__c014__minaStyleConfig` | getChamberSetInfo | `GET /admin/chamberConfig/minaStyleConfig` | `f7291420f7fccfe2f37fb4224aef8f387adfc9f7de5173949aae0f7f827eab6c` | - | `src/views/set/basicSet/basicSettings.vue#L405` |
| `set__CocSet__c015__chamberDetail` | getChamberSetInfo | `GET /admin/chamber/detail` | `26538955634cf0a0f64450b6d53c5f9c92962e7b39a6550ec176d428b9c26c61` | - | `src/views/set/basicSet/basicSettings.vue#L410-L414` |
| `set__CocSet__c016__getCommonMenuConfig` | 重新加载 | `GET /admin/commonMenu/config` | `9d7921d21aa68dd4173992500046d89e1f843d53fba4a2a45cf9302afddd595c` | if (this.loading \|\| this.saving) return; | `src/views/set/basicSet/commonMenuSettings.vue#L135` |
| `set__CocSet__c017__saveCommonMenuConfig` | 保存设置 | `POST /admin/commonMenu/config` | `334cd8fa6daeb09b676495e8745d91ae5be14fe25ad5e9d3754323cd40f9699b` | if (this.loading \|\| this.saving \|\| !this.loaded \|\| !this.hasChanges) return; | `src/views/set/basicSet/commonMenuSettings.vue#L168` |
| `set__CocSet__c018__globalConfig` | open | `GET /admin/chamberConfig/globalConfig` | `c74ce41a7914b00ea3ed122f9cda336b7918befc211c639d58d2204ac9f20fd0` | - | `src/views/set/basicSet/components/BusinessCardSettingDialog.vue#L242` |
| `set__CocSet__c019__phoneListConfig` | open | `GET /admin/chamberConfig/phoneListConfig` | `43e719866104748078e7d3354492a134e6b3fbf7b17e8cc841d2360d668fb72d` | - | `src/views/set/basicSet/components/BusinessCardSettingDialog.vue#L243` |
| `set__CocSet__c020__selectedFields` | open | `POST /admin/dynamicFieldShow/selectedFields` | `d15f18712edf292f890d87f5010d005d13de9b2a824443098edaa353dbf1f7a3` | - | `src/views/set/basicSet/components/BusinessCardSettingDialog.vue#L287` |
| `set__CocSet__c021__selectedFields` | open | `POST /admin/dynamicFieldShow/selectedFields` | `d15f18712edf292f890d87f5010d005d13de9b2a824443098edaa353dbf1f7a3` | - | `src/views/set/basicSet/components/BusinessCardSettingDialog.vue#L288` |
| `set__CocSet__c022__selectedFields` | open | `POST /admin/dynamicFieldShow/selectedFields` | `d15f18712edf292f890d87f5010d005d13de9b2a824443098edaa353dbf1f7a3` | - | `src/views/set/basicSet/components/BusinessCardSettingDialog.vue#L289` |
| `set__CocSet__c023__selectedFields` | open | `POST /admin/dynamicFieldShow/selectedFields` | `d15f18712edf292f890d87f5010d005d13de9b2a824443098edaa353dbf1f7a3` | - | `src/views/set/basicSet/components/BusinessCardSettingDialog.vue#L290` |
| `set__CocSet__c024__certList` | open | `GET /admin/cert/certList` | `f8f4da8f6e2fde8c3b733f17e74c857015b5ead2af55d0b737dc456b5b2b4cb5` | - | `src/views/set/basicSet/components/BusinessCardSettingDialog.vue#L291` |
| `set__CocSet__c025__markCover` | el-button | `POST /admin/dynamicFieldShow/markCover` | `b51d1232dd31ba345aefb8432e2dc4260a98ac5b037555b9ca847e0d71d6e020` | if (!id) return; | `src/views/set/basicSet/components/BusinessCardSettingDialog.vue#L379` |
| `set__CocSet__c026__updatePhoneListConfig` | el-switch | `POST /admin/chamberConfig/updatePhoneListConfig` | `190b2087f1227b7247956a107a79b52cb5b5b853804941af55b2febb098b69b2` | - | `src/views/set/basicSet/components/BusinessCardSettingDialog.vue#L386` |
| `set__CocSet__c027__updatePhoneListConfig` | el-switch | `POST /admin/chamberConfig/updatePhoneListConfig` | `190b2087f1227b7247956a107a79b52cb5b5b853804941af55b2febb098b69b2` | - | `src/views/set/basicSet/components/BusinessCardSettingDialog.vue#L393` |
| `set__CocSet__c028__addDynamicField` | changeState | `POST /admin/dynamicFieldShow/addField` | `5dc6f37d8f1d6d99d74c558f957a6818e92c5e685d806949bdf0e9d605322123` | if (val) | `src/views/set/basicSet/components/BusinessCardSettingDialog.vue#L418` |
| `set__CocSet__c029__removeDynamicField` | changeState | `POST /admin/dynamicFieldShow/removeField` | `ed48028d8ef5bd680b77cb46e834465b55966345bfb2ebe83634bf50044c3e7a` | else of if (val) | `src/views/set/basicSet/components/BusinessCardSettingDialog.vue#L418` |
| `set__CocSet__c030__selectedFields` | changeState | `POST /admin/dynamicFieldShow/selectedFields` | `d15f18712edf292f890d87f5010d005d13de9b2a824443098edaa353dbf1f7a3` | if (res.errno !== 0) return; | `src/views/set/basicSet/components/BusinessCardSettingDialog.vue#L422` |
| `set__CocSet__c031__updateGlobalConfig` | 请选择证书 | `POST /admin/chamberConfig/updateGlobalConfig` | `e179183d22b6b71103fe6c34f6cdcebdca1bdf2afa25d3a8a77bbc16e80658d1` | - | `src/views/set/basicSet/components/BusinessCardSettingDialog.vue#L457` |
| `set__CocSet__c032__contactDetail` | 初始化/加载 | `GET /admin/chamber/contact/detail` | `138e4ab62080c7f9983c9f47d6b18ced6a1b415aee1c4f9440714ae5f9ae86d6` | - | `src/views/set/basicSet/contactUs.vue#L131` |
| `set__CocSet__c033__updateContact` | 保存并提交 | `POST /admin/chamber/updateContact` | `979de7567d1368913f766661747dc00e89d6ffae5ec1db3fd1db77b7f4ebe3bd` | if (!this.contact.address) return this.$message.warning('请输入或选择联系地址！') | `src/views/set/basicSet/contactUs.vue#L166` |
| `set__CocSet__c034__getFormConfig` | getFormConfig | `GET /admin/chamberConfig/formConfig` | `2d634e51ae806676055857e8def08fa8e445f378df06f715ec30cc4e78ccc51d` | - | `src/views/set/basicSet/improveInfoSet.vue#L27` |
| `set__CocSet__c035__getFormConfig` | getFormConfig | `GET /admin/chamberConfig/formConfig` | `2d634e51ae806676055857e8def08fa8e445f378df06f715ec30cc4e78ccc51d` | - | `src/views/set/basicSet/invoiceSet.vue#L54` |
| `set__CocSet__c036__updateGlobalConfig` | 确定 | `POST /admin/chamberConfig/updateGlobalConfig` | `e179183d22b6b71103fe6c34f6cdcebdca1bdf2afa25d3a8a77bbc16e80658d1` | - | `src/views/set/basicSet/minaSettings.vue#L1146-L1149` |
| `set__CocSet__c037__globalConfig` | getChamberSetInfo | `GET /admin/chamberConfig/globalConfig` | `c74ce41a7914b00ea3ed122f9cda336b7918befc211c639d58d2204ac9f20fd0` | - | `src/views/set/basicSet/minaSettings.vue#L1198` |
| `set__CocSet__c038__minaStyleConfig` | getChamberSetInfo | `GET /admin/chamberConfig/minaStyleConfig` | `f7291420f7fccfe2f37fb4224aef8f387adfc9f7de5173949aae0f7f827eab6c` | - | `src/views/set/basicSet/minaSettings.vue#L1199` |
| `set__CocSet__c039__phoneListConfig` | getChamberSetInfo | `GET /admin/chamberConfig/phoneListConfig` | `43e719866104748078e7d3354492a134e6b3fbf7b17e8cc841d2360d668fb72d` | - | `src/views/set/basicSet/minaSettings.vue#L1200` |
| `set__CocSet__c040__minaStyleConfig` | 设置 | `GET /admin/chamberConfig/minaStyleConfig` | `f7291420f7fccfe2f37fb4224aef8f387adfc9f7de5173949aae0f7f827eab6c` | - | `src/views/set/basicSet/minaSettings.vue#L1262-L1264` |
| `set__CocSet__c041__updateMinaStyleConfig` | 确 定 | `POST /admin/chamberConfig/updateMinaStyleConfig` | `3d11114767813235b08454a4eadf7fc664aef8c24d9f6661de78a67afb4b5ae9` | - | `src/views/set/basicSet/minaSettings.vue#L1367-L1370` |
| `set__CocSet__c042__updateGlobalConfig` | 确 定 | `POST /admin/chamberConfig/updateGlobalConfig` | `e179183d22b6b71103fe6c34f6cdcebdca1bdf2afa25d3a8a77bbc16e80658d1` | - | `src/views/set/basicSet/minaSettings.vue#L1382` |
| `set__CocSet__c043__minaStyleConfig` | 设置 | `GET /admin/chamberConfig/minaStyleConfig` | `f7291420f7fccfe2f37fb4224aef8f387adfc9f7de5173949aae0f7f827eab6c` | - | `src/views/set/basicSet/minaSettings.vue#L1388-L1390` |
| `set__CocSet__c044__updateMinaStyleConfig` | 确 定 | `POST /admin/chamberConfig/updateMinaStyleConfig` | `3d11114767813235b08454a4eadf7fc664aef8c24d9f6661de78a67afb4b5ae9` | if (!trainingTitle) return this.$message.warning('请输入在线培训标题！'); ; if (!latestSupplyTitle) return this.$message.warning('请输入最新供求标题！'); | `src/views/set/basicSet/minaSettings.vue#L1430-L1433` |
| `set__CocSet__c045__globalConfig` | 设置 | `GET /admin/chamberConfig/globalConfig` | `c74ce41a7914b00ea3ed122f9cda336b7918befc211c639d58d2204ac9f20fd0` | - | `src/views/set/basicSet/minaSettings.vue#L1440-L1442` |
| `set__CocSet__c046__phoneListConfig` | 设置 | `GET /admin/chamberConfig/phoneListConfig` | `43e719866104748078e7d3354492a134e6b3fbf7b17e8cc841d2360d668fb72d` | - | `src/views/set/basicSet/minaSettings.vue#L1451-L1453` |
| `set__CocSet__c047__regionList` | getRegionArr | `GET /admin/region/regionList` | `c5a9e598ea4806caf3c3079800e3f3aa12b79326d4ef7f052db3dd00c3519d39` | else of if (this.$store.state.regionList.length) | `src/views/set/basicSet/minaSettings.vue#L1509` |
| `set__CocSet__c048__updatePhoneListConfig` | 确 定 | `POST /admin/chamberConfig/updatePhoneListConfig` | `190b2087f1227b7247956a107a79b52cb5b5b853804941af55b2febb098b69b2` | if (!this.phoneListType) { this.bookListActiveName = '1'; return this.$message.warning('"分类显示"至少选择一个分类 ; if (!this.mallListPrimaryName) return this.$message.warning('请输入总会名称！') | `src/views/set/basicSet/minaSettings.vue#L1624` |
| `set__CocSet__c049__minaStyleConfig` | 设置 | `GET /admin/chamberConfig/minaStyleConfig` | `f7291420f7fccfe2f37fb4224aef8f387adfc9f7de5173949aae0f7f827eab6c` | - | `src/views/set/basicSet/minaSettings.vue#L1633-L1635` |
| `set__CocSet__c050__updateMinaStyleConfig` | 确 定 | `POST /admin/chamberConfig/updateMinaStyleConfig` | `3d11114767813235b08454a4eadf7fc664aef8c24d9f6661de78a67afb4b5ae9` | - | `src/views/set/basicSet/minaSettings.vue#L1695-L1699` |
| `set__CocSet__c051__minaStyleConfig` | 设置 | `GET /admin/chamberConfig/minaStyleConfig` | `f7291420f7fccfe2f37fb4224aef8f387adfc9f7de5173949aae0f7f827eab6c` | - | `src/views/set/basicSet/minaSettings.vue#L1713-L1715` |
| `set__CocSet__c052__updateMinaStyleConfig` | 确 定 | `POST /admin/chamberConfig/updateMinaStyleConfig` | `3d11114767813235b08454a4eadf7fc664aef8c24d9f6661de78a67afb4b5ae9` | - | `src/views/set/basicSet/minaSettings.vue#L1778-L1781` |
| `set__CocSet__c053__globalConfig` | 设置 | `GET /admin/chamberConfig/globalConfig` | `c74ce41a7914b00ea3ed122f9cda336b7918befc211c639d58d2204ac9f20fd0` | - | `src/views/set/basicSet/minaSettings.vue#L1790-L1792` |
| `set__CocSet__c054__updateGlobalConfig` | 确 定 | `POST /admin/chamberConfig/updateGlobalConfig` | `e179183d22b6b71103fe6c34f6cdcebdca1bdf2afa25d3a8a77bbc16e80658d1` | - | `src/views/set/basicSet/minaSettings.vue#L1801-L1804` |
| `set__CocSet__c055__minaStyleConfig` | 设置 | `GET /admin/chamberConfig/minaStyleConfig` | `f7291420f7fccfe2f37fb4224aef8f387adfc9f7de5173949aae0f7f827eab6c` | - | `src/views/set/basicSet/minaSettings.vue#L1813-L1815` |
| `set__CocSet__c056__updateMinaStyleConfig` | 确 定 | `POST /admin/chamberConfig/updateMinaStyleConfig` | `3d11114767813235b08454a4eadf7fc664aef8c24d9f6661de78a67afb4b5ae9` | - | `src/views/set/basicSet/minaSettings.vue#L1824-L1827` |
| `set__CocSet__c057__globalConfig` | 设置 | `GET /admin/chamberConfig/globalConfig` | `c74ce41a7914b00ea3ed122f9cda336b7918befc211c639d58d2204ac9f20fd0` | - | `src/views/set/basicSet/minaSettings.vue#L1851-L1853` |
| `set__CocSet__c058__updateMinaStyleConfig` | 确 定 | `POST /admin/chamberConfig/updateMinaStyleConfig` | `3d11114767813235b08454a4eadf7fc664aef8c24d9f6661de78a67afb4b5ae9` | - | `src/views/set/basicSet/minaSettings.vue#L1904-L1907` |
| `set__CocSet__c059__updateGlobalConfig` | 确 定 | `POST /admin/chamberConfig/updateGlobalConfig` | `e179183d22b6b71103fe6c34f6cdcebdca1bdf2afa25d3a8a77bbc16e80658d1` | - | `src/views/set/basicSet/minaSettings.vue#L1914-L1917` |
| `set__CocSet__c060__updateMinaStyleConfig` | 保存并提交 | `POST /admin/chamberConfig/updateMinaStyleConfig` | `3d11114767813235b08454a4eadf7fc664aef8c24d9f6661de78a67afb4b5ae9` | - | `src/views/set/basicSet/minaSettings.vue#L1930-L1950` |
| `set__CocSet__c061__getTagGroupList` | getTagGroupList | `GET /admin/tag/groupList` | `27d8d26078a403b8fce0c37488d0581ee3acbe1df9017b69fbd41ebb97d09bc4` | - | `src/views/set/basicSet/minaSettings.vue#L1989-L1993` |
| `set__CocSet__c062__scoreConfig` | getConfig | `GET /admin/chamberConfig/scoreConfig` | `9b82a8fae0825045ac0baa483cde61833f214eca20fcdf69dbc5dea9f4c10e86` | - | `src/views/set/basicSet/pointsRule.vue#L105` |
| `set__CocSet__c063__updateScoreConfig` | 保存 | `POST /admin/chamberConfig/updateScoreConfig` | `cbb801480a2d4da23540c6a8f65be727005c4d85a8163c09c80598e06b09b550` | - | `src/views/set/basicSet/pointsRule.vue#L115` |
| `set__CocSet__c064__templateList` | getProcessList | `GET /admin/process/template/list` | `27510a7da1ce8e8340992e0470f4ed642802187822d9a9aa5238369c7cfc3563` | - | `src/views/set/basicSet/processSet.vue#L115-L119` |
| `set__CocSet__c065__processConfig` | getProcessConfig | `GET /admin/chamberConfig/processConfig` | `ad8f3c0be9ca4e8b212a49f63ee3110a1f8b4cfc2d38e65c1c43e94ff1c2ed22` | - | `src/views/set/basicSet/processSet.vue#L125-L127` |
| `set__CocSet__c066__updateProcessConfig` | 保存 | `POST /admin/chamberConfig/updateProcessConfig` | `e4913bd5707d6ed7c08f928b081fca95af15ae74e6e8fffe7ee63dc211c65220` | - | `src/views/set/basicSet/processSet.vue#L138` |
| `set__CocSet__c067__globalConfig` | getChamberSetInfo | `GET /admin/chamberConfig/globalConfig` | `c74ce41a7914b00ea3ed122f9cda336b7918befc211c639d58d2204ac9f20fd0` | - | `src/views/set/basicSet/userBackendSettings.vue#L207` |
| `set__CocSet__c068__getMmsRouteList` | 设置 | `GET /admin/mmsRoute/getMmsRouteList` | `8dd43ab98424766568b25dc0093c587b4b52803efbd4bda07a2b3c67ccbb97f9` | - | `src/views/set/basicSet/userBackendSettings.vue#L217-L219` |
| `set__CocSet__c069__updateMmsRouteList` | 确 定 | `POST /admin/mmsRoute/updateMmsRouteList` | `1dd92347757d4cd15ffb5f95e4c4339eb10a960af75b7431bf556c61158f52ab` | - | `src/views/set/basicSet/userBackendSettings.vue#L369-L372` |
| `set__CocSet__c070__getDistinctList` | querySearchAsync | `GET /admin/infoApp/article/getDistinctList` | `d6410cee7076e153a9237b6abc277ab8d98f29a982df2b87e642a148bab02c19` | if (!queryString.trim()) return; | `src/views/set/basicSet/userBackendSettings.vue#L513` |
| `set__CocSet__c071__getDistinctList` | getHomeArticleList | `GET /admin/infoApp/article/getDistinctList` | `d6410cee7076e153a9237b6abc277ab8d98f29a982df2b87e642a148bab02c19` | - | `src/views/set/basicSet/userBackendSettings.vue#L530` |
| `set__CocSet__c072__updateGlobalConfig` | saveMmsLoginBgImg | `POST /admin/chamberConfig/updateGlobalConfig` | `e179183d22b6b71103fe6c34f6cdcebdca1bdf2afa25d3a8a77bbc16e80658d1` | - | `src/views/set/basicSet/userBackendSettings.vue#L566-L569` |
| `set__CocSet__c073__updateGlobalConfig` | 小程序登录 短信登录 账密登录 邮箱登录 | `POST /admin/chamberConfig/updateGlobalConfig` | `e179183d22b6b71103fe6c34f6cdcebdca1bdf2afa25d3a8a77bbc16e80658d1` | - | `src/views/set/basicSet/userBackendSettings.vue#L574-L577` |
| `set__CocSet__c074__newsCategoryList` | getCategoryOptions | `GET /admin/infoApp/category/categoryList` | `ccf783395dc51fb1808de0d85041086b85fe6b8c15f8f66695d149002b4ee1a4` | - | `src/views/set/basicSet/userBackendSettings.vue#L589` |
| `set__CocSet__c075__updateGlobalConfig` | 简单完善 详细完善 | `POST /admin/chamberConfig/updateGlobalConfig` | `e179183d22b6b71103fe6c34f6cdcebdca1bdf2afa25d3a8a77bbc16e80658d1` | - | `src/views/set/basicSet/userBackendSettings.vue#L597-L600` |
| `set__CocSet__c076__get_wxCode` | loadQr | `GET /admin/chamber/get_wxacode` | `52019431188f082c18b22844d43dd8852eb99ace0bb0f0088a031b594b518fdb` | if (this.qrCode \|\| this.qrLoading) return; | `src/views/set/minaStyle/index.vue#L292` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `set__CocSet__c013__globalConfig` | `data.sessionYears` | `sessionYears` | 是 | - | `src/views/set/basicSet/basicSettings.vue#L399` |
| `set__CocSet__c013__globalConfig` | `data.articleNewFlag` | `articleNewFlag` | 是 | - | `src/views/set/basicSet/basicSettings.vue#L400` |
| `set__CocSet__c013__globalConfig` | `data.wxChannelId` | `wxChannelId` | 是 | - | `src/views/set/basicSet/basicSettings.vue#L401` |
| `set__CocSet__c013__globalConfig` | `data.listCoverMobile` | `listCoverMobile` | 是 | - | `src/views/set/basicSet/basicSettings.vue#L402` |
| `set__CocSet__c013__globalConfig` | `data.contactEditable` | `contactEditable` | 是 | - | `src/views/set/basicSet/basicSettings.vue#L403` |
| `set__CocSet__c014__minaStyleConfig` | `data.backgroundImg` | `backgroundImg` | 是 | - | `src/views/set/basicSet/basicSettings.vue#L408` |
| `set__CocSet__c015__chamberDetail` | `data.chamber.purpose` | `chamber.purpose` | 是 | - | `src/views/set/basicSet/basicSettings.vue#L418` |
| `set__CocSet__c015__chamberDetail` | `data.chamber` | `chamber` | 是 | - | `src/views/set/basicSet/basicSettings.vue#L418` |
| `set__CocSet__c015__chamberDetail` | `data.chamber.logo` | `chamber.logo` | 是 | - | `src/views/set/basicSet/basicSettings.vue#L419` |
| `set__CocSet__c015__chamberDetail` | `data.chamber` | `chamber` | 是 | - | `src/views/set/basicSet/basicSettings.vue#L419` |
| `set__CocSet__c016__getCommonMenuConfig` | `data.candidates` | `candidates` | 是 | - | `src/views/set/basicSet/commonMenuSettings.vue#L137` |
| `set__CocSet__c016__getCommonMenuConfig` | `data.unavailableSelections` | `unavailableSelections` | 是 | - | `src/views/set/basicSet/commonMenuSettings.vue#L138` |
| `set__CocSet__c016__getCommonMenuConfig` | `data.selectedRouteIds` | `selectedRouteIds` | 是 | - | `src/views/set/basicSet/commonMenuSettings.vue#L139` |
| `set__CocSet__c016__getCommonMenuConfig` | `data.selectedRouteIds` | `selectedRouteIds` | 是 | - | `src/views/set/basicSet/commonMenuSettings.vue#L140` |
| `set__CocSet__c017__saveCommonMenuConfig` | `data.selectedRouteIds` | `selectedRouteIds` | 是 | - | `src/views/set/basicSet/commonMenuSettings.vue#L170` |
| `set__CocSet__c017__saveCommonMenuConfig` | `data.selectedRouteIds` | `selectedRouteIds` | 是 | - | `src/views/set/basicSet/commonMenuSettings.vue#L171` |
| `set__CocSet__c032__contactDetail` | `data.attachment` | `attachment` | 是 | - | `src/views/set/basicSet/contactUs.vue#L134` |
| `set__CocSet__c034__getFormConfig` | `data.userBasicInfoForm` | `userBasicInfoForm` | 是 | - | `src/views/set/basicSet/improveInfoSet.vue#L29` |
| `set__CocSet__c035__getFormConfig` | `data.invoiceCompanyNormalForm` | `invoiceCompanyNormalForm` | 是 | - | `src/views/set/basicSet/invoiceSet.vue#L56` |
| `set__CocSet__c035__getFormConfig` | `data.invoiceCompanySpecialForm` | `invoiceCompanySpecialForm` | 是 | - | `src/views/set/basicSet/invoiceSet.vue#L57` |
| `set__CocSet__c035__getFormConfig` | `data.invoicePersonNormalForm` | `invoicePersonNormalForm` | 是 | - | `src/views/set/basicSet/invoiceSet.vue#L58` |
| `set__CocSet__c035__getFormConfig` | `data.invoiceReceiverForm` | `invoiceReceiverForm` | 是 | - | `src/views/set/basicSet/invoiceSet.vue#L59` |
| `set__CocSet__c040__minaStyleConfig` | `data.homeModuleJson` | `homeModuleJson` | 是 | - | `src/views/set/basicSet/minaSettings.vue#L1267` |
| `set__CocSet__c040__minaStyleConfig` | `data.homeModules` | `homeModules` | 是 | - | `src/views/set/basicSet/minaSettings.vue#L1271` |
| `set__CocSet__c043__minaStyleConfig` | `data.homeModuleJson` | `homeModuleJson` | 是 | - | `src/views/set/basicSet/minaSettings.vue#L1398` |
| `set__CocSet__c043__minaStyleConfig` | `data.homeModules` | `homeModules` | 是 | - | `src/views/set/basicSet/minaSettings.vue#L1400` |
| `set__CocSet__c045__globalConfig` | `data.commentType` | `commentType` | 是 | - | `src/views/set/basicSet/minaSettings.vue#L1445` |
| `set__CocSet__c045__globalConfig` | `data.split` | `split` | 是 | - | `src/views/set/basicSet/minaSettings.vue#L1447` |
| `set__CocSet__c046__phoneListConfig` | `data.mallListCategory` | `mallListCategory` | 是 | - | `src/views/set/basicSet/minaSettings.vue#L1461` |
| `set__CocSet__c046__phoneListConfig` | `data.mallListCategory.length` | `mallListCategory.length` | 是 | - | `src/views/set/basicSet/minaSettings.vue#L1461` |
| `set__CocSet__c046__phoneListConfig` | `data.mallListCategory.split` | `mallListCategory.split` | 是 | - | `src/views/set/basicSet/minaSettings.vue#L1462` |
| `set__CocSet__c046__phoneListConfig` | `data.mallListTag` | `mallListTag` | 是 | - | `src/views/set/basicSet/minaSettings.vue#L1467` |
| `set__CocSet__c046__phoneListConfig` | `data.mallListTag.length` | `mallListTag.length` | 是 | - | `src/views/set/basicSet/minaSettings.vue#L1467` |
| `set__CocSet__c046__phoneListConfig` | `data.mallListTag.split` | `mallListTag.split` | 是 | - | `src/views/set/basicSet/minaSettings.vue#L1468` |
| `set__CocSet__c046__phoneListConfig` | `data.mallListContact` | `mallListContact` | 是 | - | `src/views/set/basicSet/minaSettings.vue#L1471` |
| `set__CocSet__c046__phoneListConfig` | `data.mallListContact.length` | `mallListContact.length` | 是 | - | `src/views/set/basicSet/minaSettings.vue#L1471` |
| `set__CocSet__c046__phoneListConfig` | `data.mallListContact.split` | `mallListContact.split` | 是 | - | `src/views/set/basicSet/minaSettings.vue#L1472` |
| `set__CocSet__c046__phoneListConfig` | `data.mallListCustomMemberTag` | `mallListCustomMemberTag` | 是 | - | `src/views/set/basicSet/minaSettings.vue#L1475` |
| `set__CocSet__c046__phoneListConfig` | `data.mallListCustomMemberTag.split` | `mallListCustomMemberTag.split` | 是 | - | `src/views/set/basicSet/minaSettings.vue#L1476` |
| `set__CocSet__c046__phoneListConfig` | `data.nativeLevel` | `nativeLevel` | 是 | - | `src/views/set/basicSet/minaSettings.vue#L1479` |
| `set__CocSet__c046__phoneListConfig` | `data.nativeCode` | `nativeCode` | 是 | - | `src/views/set/basicSet/minaSettings.vue#L1480` |
| `set__CocSet__c046__phoneListConfig` | `data.nativeCode` | `nativeCode` | 是 | - | `src/views/set/basicSet/minaSettings.vue#L1481` |
| `set__CocSet__c046__phoneListConfig` | `data.regionLevel` | `regionLevel` | 是 | - | `src/views/set/basicSet/minaSettings.vue#L1484` |
| `set__CocSet__c046__phoneListConfig` | `data.regionCode` | `regionCode` | 是 | - | `src/views/set/basicSet/minaSettings.vue#L1485` |
| `set__CocSet__c046__phoneListConfig` | `data.regionCode` | `regionCode` | 是 | - | `src/views/set/basicSet/minaSettings.vue#L1486` |
| `set__CocSet__c046__phoneListConfig` | `data.phoneListType` | `phoneListType` | 是 | - | `src/views/set/basicSet/minaSettings.vue#L1488` |
| `set__CocSet__c046__phoneListConfig` | `data.mallListPrimaryName` | `mallListPrimaryName` | 是 | - | `src/views/set/basicSet/minaSettings.vue#L1490` |
| `set__CocSet__c046__phoneListConfig` | `data.mallListBranchShow` | `mallListBranchShow` | 是 | - | `src/views/set/basicSet/minaSettings.vue#L1491` |
| `set__CocSet__c046__phoneListConfig` | `data.showMemberCount` | `showMemberCount` | 是 | - | `src/views/set/basicSet/minaSettings.vue#L1492` |
| `set__CocSet__c046__phoneListConfig` | `data.mallListBranchDivide` | `mallListBranchDivide` | 是 | - | `src/views/set/basicSet/minaSettings.vue#L1494` |
| `set__CocSet__c046__phoneListConfig` | `data.exchangeCardEnable` | `exchangeCardEnable` | 是 | - | `src/views/set/basicSet/minaSettings.vue#L1495` |
| `set__CocSet__c049__minaStyleConfig` | `data.myMenuConfigJson` | `myMenuConfigJson` | 是 | - | `src/views/set/basicSet/minaSettings.vue#L1638` |
| `set__CocSet__c049__minaStyleConfig` | `data.minePageSetting` | `minePageSetting` | 是 | - | `src/views/set/basicSet/minaSettings.vue#L1654` |
| `set__CocSet__c051__minaStyleConfig` | `data.customBottomConfig` | `customBottomConfig` | 是 | - | `src/views/set/basicSet/minaSettings.vue#L1718` |
| `set__CocSet__c053__globalConfig` | `data.memberApplyTips` | `memberApplyTips` | 是 | - | `src/views/set/basicSet/minaSettings.vue#L1795` |
| `set__CocSet__c055__minaStyleConfig` | `data.searchNavPlaceHolder` | `searchNavPlaceHolder` | 是 | - | `src/views/set/basicSet/minaSettings.vue#L1818` |
| `set__CocSet__c057__globalConfig` | `data.expertGuideConfig` | `expertGuideConfig` | 是 | - | `src/views/set/basicSet/minaSettings.vue#L1858` |
| `set__CocSet__c061__getTagGroupList` | `data.list` | `list` | 是 | - | `src/views/set/basicSet/minaSettings.vue#L1995` |
| `set__CocSet__c064__templateList` | `data.list` | `list` | 是 | - | `src/views/set/basicSet/processSet.vue#L121` |
| `set__CocSet__c067__globalConfig` | `data.mmsImproveType` | `mmsImproveType` | 是 | - | `src/views/set/basicSet/userBackendSettings.vue#L210` |
| `set__CocSet__c067__globalConfig` | `data.mmsLoginBgImg` | `mmsLoginBgImg` | 是 | - | `src/views/set/basicSet/userBackendSettings.vue#L211` |
| `set__CocSet__c067__globalConfig` | `data.mmsLoginConfig` | `mmsLoginConfig` | 是 | - | `src/views/set/basicSet/userBackendSettings.vue#L213` |
| `set__CocSet__c070__getDistinctList` | `data.list` | `list` | 是 | - | `src/views/set/basicSet/userBackendSettings.vue#L515` |
| `set__CocSet__c071__getDistinctList` | `data.list` | `list` | 是 | - | `src/views/set/basicSet/userBackendSettings.vue#L532` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__wEditor__wEditor`（`src/components/wEditor/wEditor.vue`，确定性：`confirmed`）
  - `comp__components__cropperPic__cropperPic`（`src/components/cropperPic/cropperPic.vue`，确定性：`confirmed`）
  - `comp__components__135Editor`（`src/components/135Editor.vue`，确定性：`conditional`）
  - `comp__components__xhyForm__setListField`（`src/components/xhyForm/setListField.vue`，确定性：`conditional`）
  - `comp__components__table__CustomTableColumn`（`src/components/table/CustomTableColumn.vue`，确定性：`confirmed`）
  - `comp__views__set__minaStyle__preview__PhoneFrame`（`src/views/set/minaStyle/preview/PhoneFrame.vue`，确定性：`conditional`）
  - `comp__components__xhyForm__xhyForm`（`src/components/xhyForm/xhyForm.vue`，确定性：`conditional`）
  - `comp__components__mapDialog__mapSelect`（`src/components/mapDialog/mapSelect.vue`，确定性：`confirmed`）
  - `comp__components__util__setPointRule`（`src/components/util/setPointRule.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `push` → `constant__dashboard__home`（参数：无，`src/views/set/minaStyle/index.vue#L303`）
  - `push` → `set__homeIcon`（参数：无，`src/views/set/basicSet/minaSettings.vue#L1122`）
  - `push` → `set__homeIcon`（参数：type，`src/views/set/basicSet/minaSettings.vue#L1188-L1193`）
  - `window_open` → `authUrl`（参数：无，`src/views/process/document/sealManage.vue#L331`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__wEditor__wEditor`：基础信息页签用富文本组件 wEditor 编辑「协会宗旨」，保存时经 fullTask.setCosUrl 转存为 COS 地址后提交 updateBaseConfig。（`src/views/set/basicSet/basicSettings.vue#L7`, `src/views/set/basicSet/basicSettings.vue#L339`）
- **[shared_component_open]** `comp__components__cropperPic__cropperPic`：欢迎页背景图上传后由 cropper-pic 裁切（fixedNumber 1:1、autoCrop 750×1500）；会员系统登录页背景图同样由 cropper-pic 裁切（fixedNumber 54:65、autoCrop 540×650）。（`src/views/set/basicSet/basicSettings.vue#L195-L197`, `src/views/set/basicSet/userBackendSettings.vue#L146-L148`）
- **[shared_component_open]** `comp__components__135Editor`：富文本编辑器 Editor（135 编辑器）用于「自定义隐私协议内容」「自定义内容（首页/我的页）」两个 el-drawer，以及「联系我们」页签的附加说明折叠区。（`src/views/set/basicSet/minaSettings.vue#L286`, `src/views/set/basicSet/minaSettings.vue#L295`, `src/views/set/basicSet/contactUs.vue#L64`）
- **[shared_component_open]** `comp__components__xhyForm__setListField`：名片名录设置弹窗的「名录设置 -> 列表显示字段」页签挂载 set-list-field，由其内部 8 个接口承担列表列配置读写（selectedFields / sortDynamicField / markCover / markExpired 等）。（`src/views/set/basicSet/components/BusinessCardSettingDialog.vue#L53-L58`）
- **[shared_component_open]** `comp__components__table__CustomTableColumn`：「会员查询设置」通过 $refs.customTableColumn.isVisible = true 打开列表自定义列弹窗（:list-type="13" :sub-type="memberSearchType" :onlyUseDialog="true"），列配置由该组件内部读取 getListColumns（经 RequestCacheDecorator 缓存）并在「保存」时调用 updateListColumns 写回。（`src/views/set/basicSet/minaSettings.vue#L717-L718`, `src/views/set/basicSet/minaSettings.vue#L1981-L1984`）
- **[shared_component_open]** `comp__views__set__minaStyle__preview__PhoneFrame`：界面设置右侧手机预览用 PhoneFrame 套壳，内嵌 MinaHomePreview（首页）或 MinaMinePreview（我的），tab === 'tabbar' 时改用 MinaTabBarPreview。（`src/views/set/minaStyle/index.vue#L61-L89`）
- **[shared_component_open]** `comp__components__xhyForm__xhyForm`：「完善信息字段」与「发票设置」四个页签主体都是 xhy-form 字段配置器（内部 25 个接口承担字段增删改、排序与必填配置），页面只负责传入 form-id 与少量 props。（`src/views/set/basicSet/improveInfoSet.vue#L3-L4`, `src/views/set/basicSet/invoiceSet.vue#L5-L20`）
- **[shared_component_open]** `comp__components__mapDialog__mapSelect`：「联系我们」页签通过 map-dialog（:mapObj="dialogObj"、@confirm='confirm'）选点，回填联系地址与经纬度。（`src/views/set/basicSet/contactUs.vue#L75`）
- **[shared_component_open]** `comp__components__util__setPointRule`：「积分规则」页签每个积分项都用 set-point-rule 组件渲染规则输入（v-model 绑定 ruleObj[key]）。（`src/views/set/basicSet/pointsRule.vue#L45-L51`）
- **[vuex_write]** `Vuex:REQUEST_DATA_Obj.formConfig`：getFormConfigMixin 未命中 Vuex 缓存时，把 /admin/chamberConfig/formConfig 的返回值 commit 进 REQUEST_DATA_Obj.formConfig，供本页与其它用同一 mixin 的页面复用。（`src/common/mixins/requestDataMixins.js#L32-L35`）
- **[vuex_write]** `Vuex:PAGE_COMMON_STATE`：pageStateMixin 的 beforeDestroy 按 needSetDataKeyMixin 把页面状态（cocSet 的 activeNames、minaSettings 的 setHomeVis/setHomeObj/homeSortList）写回 pageCommonState，以 $route.fullPath 为 key。（`src/common/pageStateMixin.js#L22-L28`, `src/common/pageStateMixin.js#L35-L39`）
- **[vuex_write]** `Vuex:chamberLogo`：基础信息保存成功（results[0].errno === 0）时 commit chamberLogo 与 setLogo，并写 localStorage wxChannelId，刷新全站 Logo 与视频号配置。（`src/views/set/basicSet/basicSettings.vue#L359-L363`）
- **[vuex_write]** `Vuex:regionList`：通讯录设置打开时 getRegionArr 在 Vuex 无缓存的情况下请求 /admin/region/regionList 并 commit regionList，后续页面复用同一份省市县数据。（`src/views/set/basicSet/minaSettings.vue#L1509-L1513`）
- **[storage_write]** `localStorage:wxChannelId`：基础信息保存成功后 setLocal('wxChannelId', this.wxChannelId) 把视频号 ID 写入本地存储。（`src/views/set/basicSet/basicSettings.vue#L361`）
- **[storage_write]** `localStorage:xhy.minaStylePreview.open / xhy.minaStylePreview.scale`：手机预览的展开状态与缩放比例会写入 localStorage（togglePreview 写 open，changeScale 写 scale），下次进入按记忆还原。（`src/views/set/minaStyle/index.vue#L252`, `src/views/set/minaStyle/index.vue#L261`）
- **[file_upload_cos]** `src/api/cos.js#cosUploadFileObj`：三个页签通过 cosUploadFileObj 直传 COS：基础信息（type logo，含临时背景图 tmp）、用户后台设置（type loginBg）、联系我们（type qrcode）。（`src/views/set/basicSet/basicSettings.vue#L274-L283`, `src/views/set/basicSet/userBackendSettings.vue#L540-L548`, `src/views/set/basicSet/contactUs.vue#L144-L152`）
- **[file_upload_cos]** `src/utils/fullInput.js#fullTask.setCosUrl`：富文本字段入库前统一转存 COS：协会宗旨、联系方式附加说明、隐私协议、首页/我的页自定义内容。（`src/views/set/basicSet/basicSettings.vue#L339`, `src/views/set/basicSet/contactUs.vue#L165`, `src/views/set/basicSet/minaSettings.vue#L1145`）
- **[file_export]** `src/common/index.js#downloadImage`：基础信息页签的「下载」按钮触发浏览器下载：Logo（downLogo）与小程序二维码三种尺寸（downCode 200/512/1280，按 COS 图片处理参数拼 URL）。（`src/views/set/basicSet/basicSettings.vue#L302`, `src/views/set/basicSet/basicSettings.vue#L374-L384`）
- **[external_link]** `authUrl（爱签企业认证授权页）`：印章管理「去认证」拿到 authUrl 后 window.open(authUrl, '_blank') 打开爱签 H5 授权页，认证完成后需回本页点「我已认证，刷新」。（`src/views/process/document/sealManage.vue#L326-L333`）
- **[route_navigation]** `constant__dashboard__home（/dashboard/home）`：界面设置预览底部二维码占位在 qrCode 为空时点击会 router.push('/dashboard/home')，跳控制台首页看完整二维码。（`src/views/set/minaStyle/index.vue#L301-L304`）
- **[route_navigation]** `set__homeIcon（/set/homeIcon）`：「图标风格 -> 去设置」goHomeIcon 直接 push '/set/homeIcon'；首页模块弹窗内 type === 18 已勾选行的「设置」goCustomModuleSet 带 query.type='customModule' 跳同一目标页。（`src/views/set/basicSet/minaSettings.vue#L1121-L1123`, `src/views/set/basicSet/minaSettings.vue#L1188-L1193`）
- **[other]** `src/views/set/minaStyle/shared/styleConfigBus（预览总线 publishConfig / publishDraft / clearDraft / setHighlight）`：界面设置的每个 watch 把内联改动 publishDraft 进预览总线（不发请求），配置读取后用 publishConfig 发布已保存值，保存成功用 clearDraft 转正；鼠标停在设置项上由 onFieldHover/onFieldLeave 调 setHighlight/clearHighlight 描出预览对应区域。（`src/views/set/basicSet/minaSettings.vue#L1087-L1104`, `src/views/set/basicSet/minaSettings.vue#L1210`, `src/views/set/basicSet/minaSettings.vue#L1128-L1136`）
- **[timer_poll]** `MinaHomePreview 轮播定时器（setInterval 3000ms）`：右侧预览的首页示意在 slides.length >= 2 时用 setInterval 每 3 秒轮换 slideIndex，stopTimer 清理；纯示意动画，不发请求。（`src/views/set/minaStyle/preview/MinaHomePreview.vue#L471-L484`）

- **边界/异常**：印章管理页签内的「返 回」按钮（@click="returnBack"，v-if="!embedded"）在 CocSet 中以 embedded 方式挂载 → 该按钮不渲染，mixin.js 的 returnBack（$closeTagView + this.$router.go(-1)）在本页无入口、不可达，属未绑定的死代码路径；返回上级只能用页签或浏览器回退。（`src/views/process/document/sealManage.vue#L4-L9`, `src/common/mixin.js#L422-L426`）
- **边界/异常**：爱签认证未完成（authInfo.authed 为假） → loadAuthInfo 不请求印章列表、sealList 清空，「上传印章」按钮 :disabled="!authInfo.authed" 不可点，表格空态显示「完成企业认证后可上传印章」，并展示「尚未完成爱签企业认证…」的提示条。（`src/views/process/document/sealManage.vue#L251-L256`, `src/views/process/document/sealManage.vue#L29-L30`, `src/views/process/document/sealManage.vue#L103-L107`）
- **边界/异常**：印章图片不是 png / 超过 1MB / 尺寸不是 200×200 → checkSealImage 返回对应文案（「印章图片必须是 png 格式」「印章图片不能超过 1MB」「印章图片需为 200×200 像素（当前 W×H）」），handleSealSubmit 直接 warning 并 return，不发上传请求。（`src/views/process/document/sealManage.vue#L398-L420`）
- **边界/异常**：getSealAuthUrl 返回的 authUrl 为空 → 提示「未获取到认证链接，请稍后重试」并 return，不执行 window.open、不关闭认证弹窗。（`src/views/process/document/sealManage.vue#L326-L330`）
- **边界/异常**：基础信息保存时 purpose / logo / sessionYears / articleNewFlag 任一不满足校验 → saveChamber 直接 warning 对应文案并 return，三路更新接口一个都不发；articleNewFlag 必须落在 1~100。（`src/views/set/basicSet/basicSettings.vue#L334-L337`）
- **边界/异常**：名片名录弹窗 open() 中 globalConfig / phoneListConfig / 四个 selectedFields / certList 任一 errno !== 0 → 按顺序 warning 对应 errmsg 并 return，弹窗保持关闭（addMemberInfoVis 不被置 true），不展示半成品数据。（`src/views/set/basicSet/components/BusinessCardSettingDialog.vue#L246-L247`, `src/views/set/basicSet/components/BusinessCardSettingDialog.vue#L294-L298`）
- **边界/异常**：名片字段勾选接口（addDynamicField / removeDynamicField）返回 errno !== 0 → changeState 提示 errmsg 后直接 return，不刷新 selectedFields 列表；复选框的勾选值在 change 触发前已随 v-model 改变且不会回滚，界面与后端会不一致。（`src/views/set/basicSet/components/BusinessCardSettingDialog.vue#L418-L422`）
- **边界/异常**：「首页模块显示」一个模块都没勾选就点「确 定」 → 先弹 $confirm「一个模块都没勾选，小程序首页将不显示任何模块，仍要保存吗？」，取消（回去勾选）则 return；确认（仍要保存）才提交。（`src/views/set/basicSet/minaSettings.vue#L1342-L1353`）
- **边界/异常**：首页标题设置中有任一标题为空 → saveTitSet 逐项校验并 warning 对应文案（如「请输入概况标题」「请输入最新供求标题！」），不提交 updateMinaStyleConfig。（`src/views/set/basicSet/minaSettings.vue#L1419-L1428`）
- **边界/异常**：通讯录设置为「按籍贯/按区域」选到市级但未在下拉里选市、或「分类显示」一项都没选、或总会名称为空 → saveBookSet 依次 warning「请选择市级籍贯!」「请选择市级区域!」「"分类显示"至少选择一个分类!」「请输入总会名称！」，不提交更新。（`src/views/set/basicSet/minaSettings.vue#L1580-L1600`）
- **边界/异常**：「我的页面显示」中任一菜单项名称为空 → saveMineSet warning「请输入X标题!」并 return，不提交。（`src/views/set/basicSet/minaSettings.vue#L1670-L1674`）
- **边界/异常**：会员后台菜单树里「会员投稿」节点已勾选但未选择栏目 → saveMMSRouterTree warning「开启会员投稿，请选择一个栏目！」并 return，不调 updateMmsRouteList。（`src/views/set/basicSet/userBackendSettings.vue#L360-L366`）
- **边界/异常**：/admin/commonMenu/config 加载失败 → 页面渲染 el-empty「常用功能设置加载失败」+「重新加载」按钮（@click="loadConfig"），loaded 保持 false，保存按钮不出现。（`src/views/set/basicSet/commonMenuSettings.vue#L66-L68`, `src/views/set/basicSet/commonMenuSettings.vue#L142-L146`）
- **边界/异常**：canConfigureCommonMenu 为假（如分会管理员 branchIdMixin !== 0，或 adminInfo.isAdmin <= 1） → 「常用功能设置」页签整体不渲染，?tab=commonMenu 深链也无法落到该页签（activeNames 会被置为 commonMenu 但无对应内容，实际停留在空页签区域）。（`src/views/set/cocSet.vue#L35-L37`, `src/views/set/cocSet.vue#L70-L72`）
- **边界/异常**：界面设置 getChamberSetInfo 三路请求抛异常 → catch 中提示「配置信息获取失败」，各设置项保持默认值，右侧预览显示骨架 v-if="!loaded"。（`src/views/set/basicSet/minaSettings.vue#L1245-L1247`, `src/views/set/minaStyle/index.vue#L48-L51`）
- **边界/异常**：请求失败或未绑定小程序码（qrCode 为空） → 预览底部二维码占位显示「未绑定」，点击走 goDashboardQr 跳 /dashboard/home 查看完整二维码；印章列表 / 认证信息异常时分别提示同步失败并清空列表。（`src/views/set/minaStyle/index.vue#L106-L109`, `src/views/set/minaStyle/index.vue#L301-L304`, `src/views/process/document/sealManage.vue#L274-L278`）

## 八、待核实项与不确定性

- **[slice_truncated]**（`refId=set__CocSet__d_slice_truncated`）：本页 sliceTruncated 为 true：basicSettings.vue、minaStyle/index.vue、minaSettings.vue、BusinessCardSettingDialog.vue、MinaHomePreview.vue、userBackendSettings.vue、sealManage.vue、mixin.js 在 bundle 中按证据窗口截断（minaSettings.vue 共 2592 行、userBackendSettings.vue 共 646 行等）。已按 playbook 第 2 节 Step C 分段直读原始 .vue 核实真实行号、条件表达式与调用先后顺序，74 条 callId 全部落入生命周期步骤或交互步骤，无豁免。（`src/views/set/basicSet/basicSettings.vue#L1`, `src/views/set/basicSet/minaSettings.vue#L1`, `src/views/process/document/sealManage.vue#L1`）
- **[parse_partial]**（`refId=None`）：名片名录弹窗 open() 还通过 FormUtils.getFormPageList 拉取四类会员表单的分页数据（表单 ID 来自 /admin/chamberConfig/formConfig），该调用未进入本页 apiCalls 列表（无对应 callId），因此只在步骤文本中描述、未声明 callId。（`src/views/set/basicSet/components/BusinessCardSettingDialog.vue#L282-L292`, `src/views/set/basicSet/components/BusinessCardSettingDialog.vue#L300-L314`）
- **[conditional_shared_component]**（`refId=None`）：页内核心配置能力大量委托共享组件：xhy-form（25 个内部接口，完善信息字段与四类发票表单）、set-list-field（8 个接口，列表显示字段）、custom-table-column（getListColumns 读 / updateListColumns 写）、135Editor / wEditor 富文本、cropper-pic 裁切、map-dialog 选点、set-point-rule、PhoneFrame 预览；其内部交互与请求细节未在本页入口切片展开，本说明只覆盖父页面传入的 props、事件与调用时机。（`src/views/set/basicSet/improveInfoSet.vue#L3-L4`, `src/views/set/basicSet/components/BusinessCardSettingDialog.vue#L53-L58`, `src/views/set/basicSet/minaSettings.vue#L717-L718`）
- **[runtime_dependent]**（`refId=None`）：界面设置右侧预览的展开状态与缩放依赖 localStorage（xhy.minaStylePreview.open / scale）与 window.innerWidth >= 1500 的运行时判定；预览内容经 requestIdleCallback 空闲调度加载（setTimeout 兜底），MinaHomePreview 的 3 秒轮播定时器仅在 slides.length >= 2 时启动，故首屏时序与视觉表现随浏览器环境变化。（`src/views/set/minaStyle/index.vue#L147-L161`, `src/views/set/minaStyle/index.vue#L264-L299`, `src/views/set/minaStyle/preview/MinaHomePreview.vue#L471-L478`）
- **[other]**（`refId=None`）：印章与爱签企业认证的权威状态（是否已认证、授权到期、印章审核状态与被引用数）均由后端与爱签服务判定，前端只透传 errno / errmsg 并展示；认证链接 authUrl、companyId / personId 回写时刻不可在前端静态确定。（`src/views/process/document/sealManage.vue#L230-L236`, `src/views/process/document/sealManage.vue#L326-L333`）
