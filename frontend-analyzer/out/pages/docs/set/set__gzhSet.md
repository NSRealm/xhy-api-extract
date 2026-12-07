# `/set/gzhSet` — 设置管理 > 公众号菜单设置

- **`pageId`**：`set__gzhSet` · **菜单域**：`set` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/set/gzhSet/gzhSet.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3756-L3764`

## 一、页面概览

「公众号菜单设置」页（/set/gzhSet）用于配置某个已授权公众号的自定义菜单：左侧是微信公众平台风格的手机预览，右侧是被选中菜单的编辑区，支持一级菜单（最多 3 个）与子菜单（每个一级菜单最多 5 个）的增删改，以及三种菜单内容——发送消息（图文消息 / 图片 / 文字）、跳转网页、跳转小程序，最终通过「保存并发布」整体提交。页面并不从左侧菜单进入（路由静态声明 hidden，实际由「设置管理 -> 一键授权」页公众号列表里已授权行（scope.row.authorized）操作列的「设置菜单」按钮携带 appId 与昵称跳转而来（模板里顶部那段「设置服务号菜单」按钮已被整块注释掉，不会渲染））。初始化时并发拉取已配置菜单与已绑定小程序列表（小程序列表为空时自动绑定再回查），素材选择走弹窗 + 无限滚动分页；菜单显隐仍由后端 res.path 重算决定，路由只要求登录、无 adminPerm 拦截。

## 二、四层权限与入口约束

- **访问入口**：实际入口为「设置管理 -> 一键授权」页（/set/Auth）公众号列表里已授权行（操作列 template v-if="scope.row.authorized"）的「设置菜单」按钮；顶部「设置服务号菜单」按钮位于 auth.vue 第 55-80 行被注释掉的 <p v-if="!mpAuth">/v-else 整块模板内、不会渲染，且 goMenuSet 依赖 row 参数，不构成入口，代码以 this.$router.push({path: '/set/gzhSet', query: {id: row.appId, name: row.nickname}}) 携带公众号 appId 与昵称进入；本页自身路由虽挂在「设置管理」下（menuTrail = 设置管理 -> 公众号菜单设置），但静态声明了 hidden，正常不从左侧导航点击进入。
- **URL 参数**：id = 公众号 appId（created 中读取 this.$route.query.id 赋给 this.appId，无值则后续菜单查询直接 return）；name = 公众号昵称（created 中读取 this.$route.query.name 赋给 this.nickName，仅用于手机预览顶部的公众号名称展示）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/set/gzhSet`） · 静态隐藏：`True`
- 静态路由声明了 meta.hidden: true，但未设置 meta.adminPerm
- permission.js 的 getAddRoute 在登录后按后端返回的 res.path 重新计算 child.meta.hidden（第 42-44 行）：本路由无 adminPerm，执行的是 child.meta.hidden = !checkPathExistence(role, '/set', '/set/gzhSet') 的赋值，静态隐藏值被这次赋值覆盖——后端 res.path 下发 /set/gzhSet 时左侧菜单出现，未下发时隐藏；该计算只影响左侧导航显隐，不影响路由注册

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 的 whiteList 数组（'/printf'、'/certAutoForNode'、'/member-view-iframe'、'/audit-user-iframe'、'/subFormList'）之列，地址栏访问前必须已有 shId / adminId / Authorization，否则 beforeEach 重定向至 /login（第 158-168 行）
- 登录后 router.addRoutes 将 asyncRouterMap 全量注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截地址栏直达；本路由无 adminPerm，故后端菜单路径仅决定第一层左侧显隐，不参与 URL 直达拦截，也没有 proRouter 物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 页面主体卡片 v-if="wxsGrant"；v-else 分支显示「服务号未授权（授权后刷新页面设置菜单）」以及 v-if="auth_url" 的「去授权」外链按钮
- 「添加菜单」入口 v-if="menus.length < 3"：一级菜单最多 3 个，未添加任何菜单时还额外显示「添加菜单」文案；子菜单新增入口 v-if="item.subMenu ? item.subMenu.length < 5 : true"：每个一级菜单最多 5 个子菜单
- 子菜单列表只在该一级菜单被选中时展示：v-if="index === editMenuIdx"
- 右侧编辑区：未选中任何菜单时（v-if="!editMenuIdx && editMenuIdx !== 0"）显示「点击左侧菜单进行编辑操作」，否则渲染表单区
- 一级菜单已添加子菜单时（v-if="editMenu.level === 1 && (editMenu.subMenu && editMenu.subMenu.length)"）提示「已添加子菜单，仅可设置菜单名称。」，且整块菜单内容配置（发送消息 / 跳转网页 / 跳转小程序）被 v-if="!editMenu.subMenu || !editMenu.subMenu.length" 隐藏
- 菜单内容单选组 v-model="editMenuType" 提供 click（发送消息） / view（跳转网页） / miniprogram（跳转小程序）；发送消息下再按 editClickType 分为图文消息 media_id、图片 media_id_img、文字 click 三种
- 素材弹窗标题随类型切换：editClickType === 'media_id_img' ? '选择图片素材' : '选择已发布图文素材'；「上传本地图片」上传项仅 editClickType === 'media_id_img' 时渲染，否则渲染「同步图文素材」按钮
- 素材弹窗「确 定」按钮 :disabled="!listMediaId"；小程序弹窗「确 定」按钮 :disabled="!app.appId"
- 未选中图文 / 图片素材时显示「选择图文」/「选择图片」占位块，已选中时显示预览卡片与「删除」按钮（删除即把 editMediaId 或 editMediaImgId 置空）
- 链接合法性提示按 !/^(http:\/\/|https:\/\/)/.test(editUrl) 实时显示红字「请输入http://或https://开头正确的链接地址」
- 菜单名称占位提示与长度上限按层级区分：一级菜单「仅支持中英文和数字，字数不超过4个汉字或8个字母」，二级菜单为「8个汉字或16个字母」

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：9 · 观测鉴权级别：`allowlist`, `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 10 处前端调用点全部命中后端契约（对应 9 条去重后端路由，属跨 2 个后端服务：`xhy-api`（2 条）、`xhy-info-service`（7 条）），鉴权级别为混合模式（`allowlist`、`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`），既有需校验 Bearer Token 身份的受保护路由，也包含免登录放行/认证忽略路由。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 先解构 this.$route，把 query.id 写入 this.appId、query.name 写入 this.nickName；不发起任何请求。；结果：拿到当前要配置的公众号 appId 与预览名；若 URL 未携带 id，appId 为空字符串——getMenu 首行 if (!this.appId) return; 直接返回、不发菜单请求；但 getMiniApp 只判 appObj.list.length、不做 appId 前置校验，created 仍会带空 appId 发 GET /admin/api/getMiniApp。 （证据：`src/views/set/gzhSet/gzhSet.vue#L438-L442`）
2. **[created]** 条件：仅在 this.appId 非空时（方法首行 if (!this.appId) return;） → 调用 getMenu()，发 GET /admin/infoApp/wechatNews/getMenu，参数 {appId: this.appId}，返回结果直接赋给 this.menus。该方法未 await，与下一步的小程序请求同步发起、异步并发完成。（覆盖 `callId`: set__gzhSet__c002__getMenu）；结果：左侧手机预览按已配置菜单渲染（menus 为空数组时显示「添加菜单」占位）；errno !== 0 时仅 $message.warning(res.errmsg)。 （证据：`src/views/set/gzhSet/gzhSet.vue#L443`, `src/views/set/gzhSet/gzhSet.vue#L496-L505`）
3. **[created]** 条件：仅在 this.appObj.list 为空数组时（方法首行 if (this.appObj.list.length) return;；created 中无条件调用、不校验 appId，缺 query.id 时同样以空 appId 发起请求） → 调用 getMiniApp()，先发 GET /admin/api/getMiniApp，参数 {appId: this.appId}，取出 data 作为候选小程序列表。（覆盖 `callId`: set__gzhSet__c003__getMiniApp）；结果：返回列表非空时直接赋给 this.appObj.list（供「跳转小程序」选择弹窗使用）；errno !== 0 时 warning res.errmsg 并中断。 （证据：`src/views/set/gzhSet/gzhSet.vue#L444`, `src/views/set/gzhSet/gzhSet.vue#L508-L517`）
4. **[created]** 条件：仅在上一步返回的小程序列表为空时（if (miniAppList.length) ... else 分支） → await 调用 bindingMiniApp({shId: this.$getShId(), appId: this.appId})，发 POST /admin/api/bindingMiniApp 自动绑定协会小程序。（覆盖 `callId`: set__gzhSet__c004__bindingMiniApp）；结果：绑定成功则继续回查列表；bindRes.errno !== 0 时直接 return（无任何提示，appObj.list 保持空数组）。 （证据：`src/views/set/gzhSet/gzhSet.vue#L515-L519`）
5. **[created]** 条件：仅在绑定接口返回 errno === 0 时（串行 await，必须等绑定完成才回查） → 再次 await 调用 getMiniApp({appId: this.appId}) 回查小程序列表，并赋给 this.appObj.list。（覆盖 `callId`: set__gzhSet__c005__getMiniApp）；结果：回查成功则小程序选择弹窗有可选数据；errno !== 0 时 warning res.errmsg，appObj.list 保持空。 （证据：`src/views/set/gzhSet/gzhSet.vue#L521-L523`）

## 四、用户核心交互流

### 选择左侧预览里的一级菜单或子菜单进行编辑（`flow_select_menu`）
- **触发入口**：`手机预览中的菜单名 {{ item.name }} / 子菜单名 {{ subItem.name }}` / `@click="choseMenu(item, index)"；@click.stop="choseSubMenu(subItem, subIdx)"`（`src/views/set/gzhSet/gzhSet.vue#L10-L19`）
- **前置条件**：页面主体渲染（v-if="wxsGrant"）；子菜单项只在该一级菜单被选中时（v-if="index === editMenuIdx"）可见
  1. 条件：无条件 → choseMenu(item, index) 先调 this.saveMenu() 把右侧表单回写到上一个正在编辑的菜单，随后清空 editSubMenuIdx、记录 editMenuIdx = index、this.contentErr = false，再调 currtMenuData(item) 加载被点菜单的数据。 → 结果：右侧表单切换到被点菜单，未保存的编辑先被写回菜单树。 （`src/views/set/gzhSet/gzhSet.vue#L527-L533`）
  2. 条件：仅在 item.mediaId（或兜底的 item.articleId）有值时 → currtMenuData 把 item 赋给 editMenu，按 item.type 推导 editMenuType（article_id / media_id 归为 click）与 editClickType（mediaType === 1 时强制为 media_id_img），回填 editMenuName / editContent / editUrl / editAppId / editPagePath；随后以 item.mediaId 调 GET /admin/infoApp/wxMaterial/getNewsByMediaId 拉取素材详情。（`callId`: set__gzhSet__c006__getNewsByMediaId） → 结果：根据返回的 res.data.type 落到 editMediaImgId（type === 1，并强制 editClickType = 'media_id_img'）或 editMediaId，再用 handleCurrentChange(res.data) 填充 mediaObj / mediaImgObj 预览；无 mediaId 时清空两个素材 id。 （`src/views/set/gzhSet/gzhSet.vue#L543-L579`）

### 新增一级菜单（`flow_add_menu`）
- **触发入口**：`手机预览右下角的「+」/「添加菜单」` / `@click="addMenu"`（`src/views/set/gzhSet/gzhSet.vue#L26-L29`）
- **前置条件**：menus.length < 3（一级菜单已达 3 个时该入口不渲染）
  1. 条件：无条件 → addMenu() 组装默认一级菜单对象（name: '菜单名称'、type: 'media_id'、level: 1、subMenu: null、shId），push 进 this.menus，再调用 choseMenu(item, this.menus.length - 1) 选中它。 → 结果：预览中新增一个菜单并自动进入编辑态，右侧显示该菜单的名称与内容表单。 （`src/views/set/gzhSet/gzhSet.vue#L581-L598`）

### 为一级菜单新增子菜单（`flow_add_submenu`）
- **触发入口**：`已选中一级菜单下方子菜单区的「+」` / `@click.stop="addSubMenu(item)"`（`src/views/set/gzhSet/gzhSet.vue#L20-L23`）
- **前置条件**：item.subMenu ? item.subMenu.length < 5 : true（每个一级菜单最多 5 个子菜单）
  1. 条件：仅在该一级菜单此前没有任何子菜单时（!item.subMenu || !item.subMenu.length） → 先用 this.$confirm('添加子菜单后，一级菜单的内容将被清除。确定添加子菜单？', '提示', {type: 'warning'}) 二次确认，取消则被 try/catch 静默吞掉、不再继续。 → 结果：确认后才进入下一步；取消时不新增子菜单。 （`src/views/set/gzhSet/gzhSet.vue#L600-L606`）
  2. 条件：无条件（已通过上一步确认） → 构造 level: 2 的子菜单对象 push 进 item.subMenu，用 this.menus.splice(this.editMenuIdx, 1, item) 替换列表中对应一级菜单，再 choseSubMenu(addItem, item.subMenu.length - 1) 选中新子菜单。 → 结果：预览中出现新子菜单并进入子菜单编辑态；一级菜单的内容配置区随即隐藏。 （`src/views/set/gzhSet/gzhSet.vue#L607-L625`）

### 删除当前菜单或子菜单（`flow_delete_menu`）
- **触发入口**：`编辑区右上角「删除菜单」/「删除子菜单」` / `@click="delMenu(editMenu)"`（`src/views/set/gzhSet/gzhSet.vue#L41-L44`）
- **前置条件**：按钮文案按 editMenu.level === 1 ? '菜单' : '子菜单' 切换，即必须已选中某个菜单
  1. 条件：无条件 → $confirm(`删除后“${this.editMenu.name}”菜单下设置的内容将被删除`, '提示', {type: 'error'}) 二次确认。 → 结果：确认框弹出，未确认前不修改菜单树、也不发请求。 （`src/views/set/gzhSet/gzhSet.vue#L627-L630`）
  2. 条件：仅在确认后，且按 editMenu.level 分流 → level === 1 时 menus.splice(this.editMenuIdx, 1) 并清空 editMenuIdx；level === 2 时先从 menus[editMenuIdx].subMenu 中 splice(editSubMenuIdx, 1)，再回写一级菜单并同时清空 editMenuIdx 与 editSubMenuIdx。 → 结果：预览中的菜单 / 子菜单被移除，右侧回到「点击左侧菜单进行编辑操作」空态。 （`src/views/set/gzhSet/gzhSet.vue#L630-L641`）

### 切换菜单内容类型（发送消息 / 跳转网页 / 跳转小程序）（`flow_switch_menu_type`）
- **触发入口**：`「发送消息」「跳转网页」「跳转小程序」单选组` / `@change="changeType"`（`src/views/set/gzhSet/gzhSet.vue#L71-L77`）
- **前置条件**：当前菜单没有子菜单（外层 v-if="!editMenu.subMenu || !editMenu.subMenu.length"）
  1. 条件：仅在 type === 'click' 时 → changeType('click') 把 editClickType 兜底为 'media_id'（已有值则保留）。 → 结果：编辑区显示发送消息的三种子类型（图文消息 / 图片 / 文字）。 （`src/views/set/gzhSet/gzhSet.vue#L665-L668`）
  2. 条件：仅在 type === 'miniprogram' 时 → changeType('miniprogram') 从 appObj.list 里按 editAppId 匹配，把 {appId, nickname} 写入 this.app，用于显示「已选择小程序 - {{ app.nickname }}」。 → 结果：小程序编辑区展示已选小程序或「选择小程序」按钮（!editAppId 时）。 （`src/views/set/gzhSet/gzhSet.vue#L668-L674`）

### 选择图文消息或图片素材（`flow_choose_media`）
- **触发入口**：`「选择图文」/「选择图片」占位块` / `@click="newDialog"`（`src/views/set/gzhSet/gzhSet.vue#L101-L107`, `src/views/set/gzhSet/gzhSet.vue#L131-L138`）
- **前置条件**：editMenuType === 'click'；编辑区内 !editMediaId（或图片场景 !editMediaImgId）
  1. 条件：无条件 → newDialog() 打开素材弹窗（newObj.vis = true），把 newObj.page 重置为 1、noMore 置 false、list 清空、loading 置 true，然后调 getMaterialNews()。 → 结果：弹窗以空列表 + 加载中状态出现。 （`src/views/set/gzhSet/gzhSet.vue#L681-L688`）
  2. 条件：无条件（editClickType === 'media_id_img' 时取 getMaterialNews，否则取 getPublishList） → getMaterialNews() 按 size=10、page（取后自增）、appId 组装参数，图片场景额外带 type = 1，随后请求对应素材列表接口并 concat 到 newObj.list，noMore 由 list.length < size 判定。弹窗内容区由 v-infinite-scroll="load" 触发翻页（infinite-scroll-immediate 为 false），load() 在 noMore 为真时直接 return。（`callId`: set__gzhSet__c008__getMaterialNews, set__gzhSet__c009__getPublishList） → 结果：素材列表逐页追加，滚到底部显示「没有更多了」，加载期间显示「加载中...」。 （`src/views/set/gzhSet/gzhSet.vue#L251-L271`, `src/views/set/gzhSet/gzhSet.vue#L690-L726`）
  3. 条件：仅在点击列表某一行时 → handleCurrentChange(item) 记录 listMediaId = item.mediaId，并按 editClickType 写入 mediaObj（图文）或 mediaImgObj（图片）的 {mediaId, thumbUrl, title, url, updateTime}。 → 结果：该行 radio 被选中，底部「确 定」由 :disabled="!listMediaId" 变为可点击。 （`src/views/set/gzhSet/gzhSet.vue#L253-L267`, `src/views/set/gzhSet/gzhSet.vue#L729-L739`）
  4. 条件：仅在点击弹窗「确 定」后 → choseMediaId() 再次校验 listMediaId（为空则 warning「请选择图文素材」/「请选择图片素材」），随后把选中的 mediaId 写入 editMediaId 或 editMediaImgId、清空 listMediaId 并关闭弹窗。 → 结果：编辑区显示素材预览卡片（更新于 {{mediaObj.updateTime}} / 标题 / 「预览文章」外链），可点「删除」重新选择。 （`src/views/set/gzhSet/gzhSet.vue#L274-L279`, `src/views/set/gzhSet/gzhSet.vue#L741-L746`）

### 同步公众号已发布图文素材（`flow_sync_publish_list`）
- **触发入口**：`素材弹窗右上角「同步图文素材」` / `@click="syncPublishListClick"`（`src/views/set/gzhSet/gzhSet.vue#L246-L248`）
- **前置条件**：弹窗标题为「选择已发布图文素材」，即 editClickType !== 'media_id_img'（图片素材场景该按钮被上传控件替换）
  1. 条件：无条件 → syncPublishListClick() 发 POST /admin/infoApp/wxMaterial/syncPublishList，参数 {shId: this.$getShId(), appId: this.appId} 触发后端异步同步。（`callId`: set__gzhSet__c007__syncPublishList） → 结果：成功时提示「后台正在同步中，可能要超过1个小时，请耐心等待同步完成后，再刷新页面查看结果！」，弹窗不关闭；errno !== 0 时 warning res.errmsg。 （`src/views/set/gzhSet/gzhSet.vue#L697-L705`）

### 上传本地图片作为菜单图片素材（`flow_upload_local_img`）
- **触发入口**：`素材弹窗右上角「上传本地图片」` / `el-upload 的 :before-upload="beforeUpload"`（`src/views/set/gzhSet/gzhSet.vue#L239-L245`）
- **前置条件**：editClickType === 'media_id_img'（仅图片素材场景渲染该上传控件）；文件 MIME 需命中 acceptImgMixin（image/gif,image/jpeg,image/png,image/jpg,image/bmp）
  1. 条件：仅在 !this.acceptImgMixin.includes(file.type) 时拦截 → beforeUpload 提示「图片格式不正确！」并 return false，终止上传；提示同一时刻只允许一个文件（handleExceed 提示「只能上传一个文件！」）。 → 结果：格式不符的文件不会发起上传请求。 （`src/views/set/gzhSet/gzhSet.vue#L449-L461`）
  2. 条件：仅在文件已暂存（this.file）且 this.appId 非空时 → uploadImgMediaId() 用 FormData 追加 img、appId、shId 三个字段，await 发 POST /admin/infoApp/wxMaterial/uploadImg。（`callId`: set__gzhSet__c001__mpUploadImg） → 结果：成功时提示「上传成功！」，mediaImgObj 写入 {mediaId: res.data, thumbUrl/url: URL.createObjectURL(file)}，editMediaImgId = res.data，关闭素材弹窗并清空 this.file；errno !== 0 时 warning res.errmsg 且弹窗保持打开。 （`src/views/set/gzhSet/gzhSet.vue#L464-L484`）

### 为菜单选择跳转的小程序与页面路径（`flow_choose_miniprogram`）
- **触发入口**：`「选择小程序」/「重 新 选 择」按钮` / `@click="appDialog"`（`src/views/set/gzhSet/gzhSet.vue#L180-L181`, `src/views/set/gzhSet/gzhSet.vue#L199-L201`）
- **前置条件**：editMenuType === 'miniprogram'；首个按钮还要求 !editAppId
  1. 条件：无条件 → appDialog() 先调 getMiniApp()（若 appObj.list 已有数据会在方法首行直接 return，不发请求），再置 appObj.vis = true 打开「选择小程序」弹窗。（`callId`: set__gzhSet__c003__getMiniApp） → 结果：弹窗展示可跳转的已绑定小程序列表（空列表时无选项，仍可用确定按钮的 disabled 拦下）。 （`src/views/set/gzhSet/gzhSet.vue#L748-L751`, `src/views/set/gzhSet/gzhSet.vue#L508-L511`）
  2. 条件：仅在点击某个小程序昵称时 → currtChange(item) 把 {appId, nickname} 写入 this.app，用于高亮选中项并使确定按钮可用。 → 结果：选中项加 active 样式，:disabled="!app.appId" 解除。 （`src/views/set/gzhSet/gzhSet.vue#L286-L289`, `src/views/set/gzhSet/gzhSet.vue#L753-L758`）
  3. 条件：仅在点击弹窗「确 定」后 → choseAppMini() 校验 app.appId（为空则 warning「请选择小程序」），把 editAppId 置为所选 appId，清空 app.appId 并关闭弹窗。 → 结果：编辑区显示「已选择小程序 - {{app.nickname}}」、小程序路径输入框与备用网页输入框。 （`src/views/set/gzhSet/gzhSet.vue#L292-L299`, `src/views/set/gzhSet/gzhSet.vue#L760-L765`）

### 从下拉快速填充小程序页面路径与菜单名称（`flow_select_page_path`）
- **触发入口**：`小程序路径输入框右侧「请选择」下拉` / `@change="changePagePath"`（`src/views/set/gzhSet/gzhSet.vue#L189-L194`）
- **前置条件**：editMenuType === 'miniprogram' 且已有 editAppId
  1. 条件：无条件 → changePagePath(val) 先把 choosePagePath 同步到 editPagePath 再清空 choosePagePath，然后用 val 在 minaPathMap（入会申请 / 供求信息 / 党建中心 / 协会简介 / 协会通讯录 / 会员风采 / 协会活动 / 联系协会 / 相册视频 / 协会视频 / 协会动态 / 在线培训 / 在线课堂 / 电子会刊 / 服务窗口）中匹配，把命中项的 name 写入 editMenuName。 → 结果：页面路径与菜单名称同时被填充，用户可在提交前继续改名称。 （`src/views/set/gzhSet/gzhSet.vue#L374-L421`, `src/views/set/gzhSet/gzhSet.vue#L486-L493`）

### 输入菜单名称并按字符规则自动裁剪（`flow_input_menu_name`）
- **触发入口**：`「菜单名称」/「子菜单名称」输入框` / `@input="inputName"`（`src/views/set/gzhSet/gzhSet.vue#L52-L62`）
- **前置条件**：已选中某个菜单（editMenu 有值）
  1. 条件：仅在输入值非空时 → inputName(val) 先用 /^[\u4e00-\u9fa5a-zA-Z0-9-+&.·]+$/ 校验，含非法字符则截掉末位并递归自身；再用正则统计中文字符数，按 len = val.length + 中文字符数 与上限（level === 2 时 16，否则 8）比较，超限同样截掉末位递归。 → 结果：输入框内容被实时裁剪到允许字符集与长度，名称随输入同步到 editMenuName；名称为空时下方显示红字「请输入菜单名称」。 （`src/views/set/gzhSet/gzhSet.vue#L56-L60`, `src/views/set/gzhSet/gzhSet.vue#L645-L663`）

### 保存并发布公众号菜单（`flow_save_and_publish_menu`）
- **触发入口**：`「保存并发布」按钮` / `@click="clickSaveMenu"`（`src/views/set/gzhSet/gzhSet.vue#L224-L227`）
- **前置条件**：menus.length 非 0（按钮 v-if="menus.length"）；verification 校验通过（校验分支只覆盖 media_id / click / view / miniprogram；图文在 saveMenu 中已归一化为 article_id，不在其中，见步骤 2）
  1. 条件：无条件 → clickSaveMenu 先调 this.saveMenu() 把右侧表单回写进菜单树：type 归一化（media_id_img → media_id 且 mediaType = 1；media_id → article_id 且 articleId 取 editMediaId；miniprogram 时 pagePath 缺省补 'pages/start/start'），再给每个一级菜单编号 no = i + 1。 → 结果：内存中的 menus 结构与编辑区一致，等待校验。 （`src/views/set/gzhSet/gzhSet.vue#L768-L817`）
  2. 条件：仅在 this.verification(this.menus) 返回真（即存在不合格菜单）时 → 验证按类型判定：media_id 需 mediaId、click 需 content、view 需 url 且匹配 /^(http:\/\/|https:\/\/)/、miniprogram 需 appId + pagePath + url 且 url 匹配 /^(http:\/\/|https:\/\/)/。命中不合格项时把 editMenuIdx / editSubMenuIdx 定位到该菜单、调 currtMenuData(item) 并置 contentErr = true，然后 return，不发起保存。注意这些分支匹配的是归一化后的 item.type：media_id 实际对应图片素材（mediaType === 1）；图文在 saveMenu 中已由 media_id 改为 article_id 并删除 mediaId，verificationItem 没有 article_id 分支，因此未选图文的菜单不会被拦住，会带着空 articleId 进入发布确认。 → 结果：右侧切到出错菜单，内容区显示红字「请设置当前菜单内容」，发布流程中止。 （`src/views/set/gzhSet/gzhSet.vue#L818-L819`, `src/views/set/gzhSet/gzhSet.vue#L832-L873`）
  3. 条件：仅在校验全部通过后 → 以 $confirm('发布成功后会覆盖原版本，且将在24小时内对所有用户生效，确认发布？', '发布确认', {type: 'warning'}) 二次确认，确认后 const params = JSON.stringify(this.menus)，调用 saveMenu(params, this.appId) 发 POST /admin/infoApp/wechatNews/saveMenu?appId=... 整体覆盖发布。（`callId`: set__gzhSet__c010__saveMenu） → 结果：按 res.errno === 0 ? 'success' : 'warning' 弹出 res.errmsg 作为结果提示；取消确认框则不发请求。 （`src/views/set/gzhSet/gzhSet.vue#L821-L829`）

### 返回上一页（关闭当前标签页）（`flow_return_parent`）
- **触发入口**：`「返回」按钮` / `@click="returnParentPage"`（`src/views/set/gzhSet/gzhSet.vue#L226`）
- **前置条件**：按钮位于主体卡片底部（v-if="wxsGrant"）
  1. 条件：无条件 → returnParentPage() 先调 this.$closeTagView() 关闭当前路由的页签（内部 commit 'SET_NEED_REFRESH' 并 dispatch 'delVisitedViews'），再执行 this.$router.go(-1) 回退到上一页。 → 结果：返回 / 回退到进入本页之前的页面（通常是「一键授权」页），并移除本页标签。 （`src/views/set/gzhSet/gzhSet.vue#L875-L878`, `src/common/index.js#L250-L260`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `set__gzhSet__c001__mpUploadImg` | uploadImgMediaId | `POST /admin/infoApp/wxMaterial/uploadImg` | `2f3a33822b96b2dade54504db44c9e22018f81aff16e7b6aafb643ea03eaab6f` | - | `src/views/set/gzhSet/gzhSet.vue#L471` |
| `set__gzhSet__c002__getMenu` | getMenu | `GET /admin/infoApp/wechatNews/getMenu` | `e67e604ae4cc9ce6fb3f3def629ca8e45e85c8ac2c1fbbd4ced4f75bf3a597d1` | if (!this.appId) return; | `src/views/set/gzhSet/gzhSet.vue#L499-L501` |
| `set__gzhSet__c003__getMiniApp` | getMiniApp | `GET /admin/api/getMiniApp` | `2a6df408fc7a72f3b1a2a178b8938e3474b6c42d3215fe262236d80ec048f3e8` | if (this.appObj.list.length) return; | `src/views/set/gzhSet/gzhSet.vue#L511` |
| `set__gzhSet__c004__bindingMiniApp` | getMiniApp | `POST /admin/api/bindingMiniApp` | `340e784e84d139d0502181638c1f980b8b8549f07a9ff4df3ed0e4574d4c64e3` | if (res.errno !== 0) return this.$message.warning(res.errmsg); ; else of if (miniAppList.length) | `src/views/set/gzhSet/gzhSet.vue#L518` |
| `set__gzhSet__c005__getMiniApp` | getMiniApp | `GET /admin/api/getMiniApp` | `2a6df408fc7a72f3b1a2a178b8938e3474b6c42d3215fe262236d80ec048f3e8` | if (res.errno !== 0) return this.$message.warning(res.errmsg); ; else of if (miniAppList.length) | `src/views/set/gzhSet/gzhSet.vue#L521` |
| `set__gzhSet__c006__getNewsByMediaId` | currtMenuData | `GET /admin/infoApp/wxMaterial/getNewsByMediaId` | `39fb36d3d6dd438c4b6923e4ca36e4c3f9ed30e30ecd465ff86f5ae49bedfa94` | if (item.mediaId) | `src/views/set/gzhSet/gzhSet.vue#L569` |
| `set__gzhSet__c007__syncPublishList` | 同步图文素材 | `POST /admin/infoApp/wxMaterial/syncPublishList` | `b78915b9f4408d95938629e69f8da5d59e7527b3197d2e9fddb9451fe67d3c96` | - | `src/views/set/gzhSet/gzhSet.vue#L698-L701` |
| `set__gzhSet__c008__getMaterialNews` | getMaterialNews | `GET /admin/infoApp/wxMaterial/getMaterials` | `249fe5a265e440f8303506ced69dd1bd93919286e68c30ec9863a91af0bf1335` | if (this.editClickType === 'media_id_img') | `src/views/set/gzhSet/gzhSet.vue#L718` |
| `set__gzhSet__c009__getPublishList` | getMaterialNews | `GET /admin/infoApp/wxMaterial/getPublishList` | `c05bf3fe17b67ae4eaf99f047d499f0f84651957e25f44417d6a796a15e3b456` | else of if (this.editClickType === 'media_id_img') | `src/views/set/gzhSet/gzhSet.vue#L718` |
| `set__gzhSet__c010__saveMenu` | 保存并发布 | `POST /admin/infoApp/wechatNews/saveMenu` | `29911bae77a2311ecd3cf4ae30f5f429547d820ad500c5c31b0e03d752d0345e` | if (this.verification(this.menus)) return; | `src/views/set/gzhSet/gzhSet.vue#L825` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `set__gzhSet__c006__getNewsByMediaId` | `data.type` | `type` | 是 | - | `src/views/set/gzhSet/gzhSet.vue#L572` |
| `set__gzhSet__c006__getNewsByMediaId` | `data.type` | `type` | 是 | - | `src/views/set/gzhSet/gzhSet.vue#L573` |
| `set__gzhSet__c008__getMaterialNews` | `data.list` | `list` | 是 | - | `src/views/set/gzhSet/gzhSet.vue#L721` |
| `set__gzhSet__c009__getPublishList` | `data.list` | `list` | 是 | - | `src/views/set/gzhSet/gzhSet.vue#L721` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/set/gzhSet/gzhSet.vue#L877`）

## 七、副作用与异常边界

- **[route_navigation]** `浏览器上一页历史（$router.go(-1)）`：底部「返回」按钮调用 returnParentPage()，先 $closeTagView() 关闭本页标签，再 $router.go(-1) 返回/回退上一页。（`src/views/set/gzhSet/gzhSet.vue#L875-L878`）
- **[vuex_write]** `Vuex:tagsView`：$closeTagView 即全局 closeTagView：commit('SET_NEED_REFRESH', true) 并 dispatch('delVisitedViews', 当前路由视图)，从 visitedViews 中移除本页标签。（`src/common/index.js#L250-L260`, `src/main.js#L53-L63`）
- **[api_mutation]** `/admin/infoApp/wechatNews/saveMenu`：「保存并发布」以 JSON 数组整体覆盖公众号自定义菜单（源码注释：发布会覆盖原版本，并在 24 小时内对所有用户生效）。（`src/views/set/gzhSet/gzhSet.vue#L821-L829`, `src/api/gzhSet.js#L46`）
- **[other]** `/admin/infoApp/wxMaterial/uploadImg`：上传本地图片后以 multipart（img + appId + shId）把图片转存为微信永久图片素材，返回的 media_id 直接写回菜单配置。（`src/views/set/gzhSet/gzhSet.vue#L464-L484`, `src/api/gzhSet.js#L96`）
- **[external_link]** `auth_url（公众号授权跳转链接）`：模板在未授权分支提供 target="_blank" 的「去授权」外链按钮，但本组件从未给 auth_url 赋值（data 中恒为 ''），该外链在当前代码下不可达。（`src/views/set/gzhSet/gzhSet.vue#L230-L235`, `src/views/set/gzhSet/gzhSet.vue#L369-L370`）

- **边界/异常**：组件 data 中 wxsGrant 硬编码为 true 且全文件无任何赋值，auth_url 恒为 '' → 模板 v-if="wxsGrant" 恒成立，v-else 的「服务号未授权（授权后刷新页面设置菜单）」整块以及 v-if="auth_url" 的「去授权」按钮均无入口、不可达，属于死分支；服务号授权状态在前端不参与任何显示或拦截判断。（`src/views/set/gzhSet/gzhSet.vue#L3`, `src/views/set/gzhSet/gzhSet.vue#L230-L235`, `src/views/set/gzhSet/gzhSet.vue#L369-L370`）
- **边界/异常**：直接以不带 query 的 URL 访问 /set/gzhSet（appId 为空字符串） → getMenu 方法首行 if (!this.appId) return; 直接返回，不请求菜单；页面预览无菜单、只显示「添加菜单」占位，且后续保存也会因 appId 为空而异常。（`src/views/set/gzhSet/gzhSet.vue#L439-L443`, `src/views/set/gzhSet/gzhSet.vue#L496-L497`）
- **边界/异常**：自动绑定小程序接口 bindingMiniApp 返回 errno !== 0 → 代码为 if (bindRes.errno !== 0) return;，静默中断、无任何提示，appObj.list 保持空数组，「选择小程序」弹窗无候选且确定按钮始终 disabled。（`src/views/set/gzhSet/gzhSet.vue#L518-L519`）
- **边界/异常**：appObj.list 已有数据时再次点击「选择小程序」/「重 新 选 择」 → getMiniApp 首行 if (this.appObj.list.length) return; 命中，不会重复请求，弹窗直接复用内存中的列表。（`src/views/set/gzhSet/gzhSet.vue#L508-L509`, `src/views/set/gzhSet/gzhSet.vue#L748-L751`）
- **边界/异常**：发布前存在未配置内容的菜单（图片未选素材 / 文字为空 / 网页或小程序链接不是 http(s) 开头 / 小程序缺 appId 或 pagePath） → verification 定位该菜单并置 contentErr = true，右侧显示「请设置当前菜单内容」，clickSaveMenu 在校验后直接 return，不发送 saveMenu 请求。校验分支按 item.type 匹配 media_id / click / view / miniprogram，而 saveMenu 已把图文 media_id 归一化成 article_id 并删除 mediaId（图片才保留 type=media_id + mediaType=1），verificationItem 没有 article_id 分支——因此「图文未选素材」实际不会被拦下，会带着空 articleId 继续进入发布确认。（`src/views/set/gzhSet/gzhSet.vue#L776-L799`, `src/views/set/gzhSet/gzhSet.vue#L852-L860`, `src/views/set/gzhSet/gzhSet.vue#L818-L819`）
- **边界/异常**：请求在网络/HTTP 层失败（非业务 errno），或业务 errno 为 401/556 → 本页接口都经 src/plugins/axios.js 封装：业务 errno !== 0 照常 resolve、由各方法自行 warning；网络/HTTP 异常时全局响应拦截器先对非 401/556 弹「后台不能连接，请检查网络或联系协会易系统管理员」再 reject，401/556 则触发 handleSessionExpiration（清会话、提示「登录过期，请重新登录！」、1 秒后 router.push('/login')）；业务 errno 为 401/556 时全局拦截器也会先触发该流程，页面自身的 errno !== 0 warning 仍会执行。页面里 getMenu、getMiniApp 的 await（含 bindingMiniApp 与回查）、currtMenuData 的 await、syncPublishListClick、clickSaveMenu 内 saveMenu、getMaterialNews 都没有 .catch，请求层失败成为未捕获 rejection；尤其 getMaterialNews 的 api(params).then 失败时 newObj.loading 停在 true、noMore 不更新，素材弹窗一直显示「加载中...」。（`src/plugins/axios.js#L78-L127`, `src/plugins/axios.js#L177-L196`, `src/views/set/gzhSet/gzhSet.vue#L507-L525`, `src/views/set/gzhSet/gzhSet.vue#L697-L705`, `src/views/set/gzhSet/gzhSet.vue#L718-L726`, `src/views/set/gzhSet/gzhSet.vue#L810-L829`）
- **边界/异常**：向已添加子菜单的一级菜单再次点击子菜单区「+」 → 仅当该一级菜单尚无子菜单时才弹「添加子菜单后，一级菜单的内容将被清除。确定添加子菜单？」确认；已有子菜单时直接新增（受 item.subMenu.length < 5 限制），一级菜单的内容配置区因 v-if="!editMenu.subMenu || !editMenu.subMenu.length" 保持隐藏。（`src/views/set/gzhSet/gzhSet.vue#L20-L23`, `src/views/set/gzhSet/gzhSet.vue#L600-L606`, `src/views/set/gzhSet/gzhSet.vue#L64`）
- **边界/异常**：上传本地图片时文件 MIME 不在 acceptImgMixin 内，或一次选择多个文件 → beforeUpload 提示「图片格式不正确！」并 return false 阻断上传；handleExceed 提示「只能上传一个文件！」。mpUploadImg 返回 errno !== 0 时只 warning res.errmsg，弹窗保持打开、this.file 不清空。（`src/views/set/gzhSet/gzhSet.vue#L449-L461`, `src/views/set/gzhSet/gzhSet.vue#L240-L245`, `src/views/set/gzhSet/gzhSet.vue#L471-L473`）
- **边界/异常**：素材弹窗滚动到底部继续滚动 → v-infinite-scroll="load" 触发 load()，但当 newObj.noMore（list.length < size 判定为已到底）为真时直接 return，不再请求；列表内追加「没有更多了」，加载中追加「加载中...」。（`src/views/set/gzhSet/gzhSet.vue#L251-L271`, `src/views/set/gzhSet/gzhSet.vue#L690-L726`）
- **边界/异常**：选中小程序后点击弹窗「确 定」，但尚未点选任何小程序 → 按钮本身 :disabled="!app.appId" 置灰；即使绕过，choseAppMini 也会 warning「请选择小程序」并 return，editAppId 不被修改。（`src/views/set/gzhSet/gzhSet.vue#L293-L296`, `src/views/set/gzhSet/gzhSet.vue#L760-L765`）
- **边界/异常**：组件声明了空的 mounted() 钩子 → mounted 无任何初始化逻辑（首屏数据全部在 created 阶段发起），因此不存在 activated / keepAlive 二次拉取（route.keepAlive 为 false）。（`src/views/set/gzhSet/gzhSet.vue#L434-L436`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：菜单读取/发布与素材同步最终都落到微信公众平台的远端状态：saveMenu 提示「将在24小时内对所有用户生效」，syncPublishList 提示同步可能超过 1 小时，前端无法判定远端是否真正生效；wxsGrant 也硬编码为 true，未被任何授权校验刷新。（`src/views/set/gzhSet/gzhSet.vue#L697-L705`, `src/views/set/gzhSet/gzhSet.vue#L821-L829`, `src/views/set/gzhSet/gzhSet.vue#L370`）
