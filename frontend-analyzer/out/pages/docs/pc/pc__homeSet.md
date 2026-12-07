# `/pc/homeSet` — 平台官网 > 网页配置

- **`pageId`**：`pc__homeSet` · **菜单域**：`pc` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/pc/homeSet/homeSet.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3611-L3618`

## 一、页面概览

「网页配置」页（/pc/homeSet）位于左侧菜单「平台官网 → 网页配置」，是协会 PC 官网的可视化配置壳：先按站点分 Tab，每个站点内再分「全局配置 / 顶部配置 / 首页模块 / 底部配置」四个 Tab，分别挂载页面内子组件 global-set、head-set、home-temp-set、footer-set。左侧菜单显隐由后端返回的 res.path 动态重算（permission.js 第 42–44 行），路由本身要求登录但不按菜单路径拦截 URL 直达、也没有 meta.adminPerm 限制。首屏先 GET /admin/infoApp/web/domainSites 取站点，再由四个子组件各自在 created 内并发拉取 globalSetting / headSetting / getModules / footSetting；核心写操作是 updateGlobalSetting、updateHeadSetting、updateFootSetting，首页模块另有上线/下线、删除、排序，页面右上角还有 SSL 证书购买与域名续费两条 /admin/pay 下单支付链路。共享组件 cropper-pic 负责图片裁剪、sort-order-update 负责模块排序、RichTextDrawer 负责页脚自定义富文本、invoice-info 提供发票信息；跨页跳转「配置文章栏目 →」到 /pc/articleCategories、「管理导航菜单 →」到 /pc/navBarList。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「平台官网 → 网页配置」进入 /pc/homeSet（asyncRouterMap 子路由，name=homeSet）；也可在地址栏直接访问，并可用 ?id=<站点ID> 指定首次进入时要选中的站点 Tab。
- **URL 参数**：id=站点ID：created 中 getWebSites() 返回后由 handleSiteItem 读取 this.$route.query.id，Number 转换后非 0 才在 webList 中按 site.id 精确匹配，命中则把该站点设为当前站点 Tab；无 id 或匹配不到时保留 getWebSites 里默认的第一个站点（webList 按 mainSite 降序后的首项）。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/pc/homeSet`） · 静态隐藏：`False`
- 该路由只声明 path='homeSet'、name='homeSet'、component 与 meta.title「网页配置」，未设置 staticHidden，也没有 meta.adminPerm，且不在任何硬编码隐藏覆盖名单内。
- 左侧菜单显隐在 permission.js 第 42–44 行按后端返回的 res.path 动态重算：child.meta.hidden = child.meta.adminPerm ? (当前管理员级别 < adminPerm || 已 hidden) : !checkPathExistence(role, route[i].path, path)——后端菜单下发该路径时左侧菜单显示，未下发时隐藏。
- 外层「平台官网」分组的 meta.hidden 由其子菜单是否全部隐藏决定（permission.js 第 49 行），因此本页隐藏时该分组也可能随之隐藏。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 第 135 行 whiteList 名单内（该名单只有 /printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList），因此进入前必须已登录。
- 未取到 shId / adminId / 令牌时 beforeEach 直接 next({path:'/login'}) 重定向到登录页（permission.js 第 160–168 行）。
- 登录后动态路由由 loadChamberRoutes 全量 addRoutes 注册，beforeEach 仅按登录态与 to.matched[].meta.adminPerm 拦截（permission.js 第 170–178 行）；本路由未声明 adminPerm，故不存在按管理员级别拦截直达的逻辑，也不按后端菜单路径拦截 URL 直达——res.path 只参与第一层左侧菜单显隐。
- 无 physicalRoutePruningGates、无 iframe 白名单入口、keepAlive 为 false（离开页面即销毁，切回会重新触发首屏加载）。

### 2.3 页内控件门控（`uiElementGuards`）
- 页面级：「网站预览」「购买SSL证书」「域名续费」三个按钮常驻，但 goPcWeb / openSSLDialog / openDomainDialog 内部都有 if (!item.id) return 兜底；站点 Tab 与四个配置 Tab 均无 v-if 守卫。
- 全局配置：加载失败时只渲染 el-alert（v-if="loadError"）与「重新加载」按钮，el-form 与保存条均为 v-if="loaded" 不渲染；底部保存按钮 :disabled="!isDirty || saving"（v-prevent-re-click），浮动保存条 v-if="loaded && isDirty"。
- 顶部配置：保存按钮 :disabled="loaded && !isDirty"；「顶栏加高到 {{ recommendHeadHeight }}px」仅 v-if="logoHeightTooBig" 出现；logo 自定义高度输入 v-if="sizePreset === -1"；搜索分类 el-checkbox-group :disabled="!headSetting.pcWebShowSearch"；logo 水平微调 v-if="headSetting.logoAlign !== 0"。
- 底部配置：加载失败同样只留 el-alert + 「重新加载」；样式相关表单按 v-if="!isCustomStyle"（底部背景色，恢复默认按钮再叠 v-if="footerSetting.bgColor"）与 v-if="isCustomStyle"（自定义内容）二选一渲染；二维码表单项整块 v-if="qrItems.length"；保存按钮 :disabled="!isDirty || saving"，浮动保存条 v-if="loaded && isDirty"。
- 首页模块：「添加子模块」仅 v-if="row.showType === 0"；状态列显示 row.online ? '上线' : '下线' 且下线为橙色文字；模块分类/模块样式列依赖 styleList.find(v => v.val === row.showType) 是否命中；表格为 el-table lazy 树形（:load="childrenLoad"）。
- 弹窗与抽屉：SSL/域名两个 el-dialog 由 sslDialogVisible / domainDialogVisible 控制并 :close-on-click-modal="false"；模块新增/编辑弹窗由 moduleUpdateVis 控制、:before-close="cancelAdd"；页脚「看原图」el-dialog 由 original.visible 控制；1:1 对照弹窗由 showcase.visible 控制；页脚自定义内容走 RichTextDrawer 的 :visible.sync。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：15 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 20 处前端调用点全部命中后端契约（对应 15 条去重后端路由，属跨 2 个后端服务：`xhy-api`（3 条）、`xhy-info-service`（12 条）），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 读取 localStorage.getItem('xhyHomeSetActiveTabName')，命中则把 activeName 设为上次停留的配置 Tab（值域 global / head / home / footer），并把该值记入 this._prevTabName，供后续切 Tab 时判断目标是否与当前一致。；结果：页面初始就落回上次编辑的配置 Tab（首次进入为 data() 里的 'global'），此步骤不产生网络请求。 （证据：`src/views/pc/homeSet/homeSet.vue#L173-L181`, `src/views/pc/homeSet/homeSet.vue#L135`, `src/views/pc/homeSet/homeSet.vue#L174-L176`）
2. **[created]** 条件：无条件（created 里用 await 串行等待，后续步骤依赖其结果） → await this.getWebSites()：在 Promise 内调用 domainSites({shId: this.$getShId()}) 拉取当前协会可配置的官网站点列表；errno === 0 时按 (a, b) => b.mainSite - a.mainSite 排序写入 this.webList，并把 siteId 置为第一个站点（this.webList.length ? String(this.webList[0].id) : ''）。（覆盖 `callId`: pc__homeSet__c014__domainSites）；结果：得到外层站点 Tab 的数据并把默认站点设为排序后的第一个（主站点）；errno !== 0 时只 $message.warning(res.errmsg) 后 resolve()，webList 保持空数组，created 仍继续往下执行。 （证据：`src/views/pc/homeSet/homeSet.vue#L207-L222`, `src/views/pc/homeSet/homeSet.vue#L178-L179`）
3. **[created]** 条件：无条件（方法内仅在 routeId 为真值时定位站点） → getWebSites 之后调用 handleSiteItem()：读取 this.$route.query.id，Number 转换后非 0 才在 webList 中按 site.id 精确查找，命中则把 siteId 改写为该站点；随后写入 this._prevSiteId = this.siteId，作为切换站点时判断是否有未保存修改的基准。；结果：带 ?id=<站点ID> 进入时直接选中该站点 Tab，无 id 时停留在默认（主）站点；_prevSiteId 与当前站点对齐。 （证据：`src/views/pc/homeSet/homeSet.vue#L189-L199`, `src/views/pc/homeSet/homeSet.vue#L179-L180`）
4. **[created]** 条件：无条件（webList 渲染出站点 Tab 后，内层「全局配置」tab-pane 里的 global-set 随父级渲染而创建） → 子组件 global-set（homeSet.vue 第 14 行挂载，:siteId="site.id"）在自身 created 中调用 getGlobalSetting()：先置 loading=true、loaded=false、清空 loadError 与 widthNormalizedFrom、把 previewFloating 复位，再发起 GET /admin/infoApp/web/globalSetting?shId=&siteId=。注意模板里站点 Tab 与四个配置 tab-pane 都没有声明 lazy，首屏会为每个站点创建全部 4 个配置子组件；global-set、head-set、home-temp-set、footer-set 的 created 请求按模板顺序（homeSet.vue 第 13–25 行）同步发起、彼此之间无 await 阻塞，异步并发完成。（覆盖 `callId`: pc__homeSet__c004__getGlobalSetting）；结果：成功则把 data 合并进 globalSetting，并执行 fillDefaults（NULL 字段按官网口径补默认；themeWidth 不在官网可识别区间时把值归一到 1200 并记录 widthNormalizedFrom，供表单下方提示）、applyLoadedValue（floatImage/floatLink 逗号串拆成悬浮入口、appletCodeSwitch 拆成两枚小程序码开关位、moduleStyle 解析 JSON），nextTick 记录 initialValues 后 loaded=true 渲染表单；失败则 loadError=errmsg，只显示错误提示与「重新加载」。 （证据：`src/views/pc/homeSet/components/globalSet.vue#L615-L617`, `src/views/pc/homeSet/components/globalSet.vue#L728-L757`, `src/views/pc/homeSet/components/globalSet.vue#L764-L828`, `src/views/pc/homeSet/homeSet.vue#L13-L15`）
5. **[created]** 条件：无条件（head-set 随父级渲染创建） → 子组件 head-set（homeSet.vue 第 17 行挂载）created 内先调用 getHeadSetting() → GET /admin/infoApp/web/headSetting?shId=&siteId=；同一 hook 里紧接着还有 getThemeWidth()（下一步），两个请求按源码顺序同步发起、无 await。（覆盖 `callId`: pc__homeSet__c006__getHeadSetting）；结果：成功则合并 headSetting，并 normalizeLogoSetting（logoHeight 归一为 null 或正数、logoAlign 转数字、非 0 才保留 logoOffsetX）、按 pcWebSearchShowTypes 解析搜索分类勾选，nextTick 记录 initialValues 后 loaded=true；失败（errno !== 0）只 $message.warning(res.errmsg) 后 return，请求异常则没有 catch、Promise 未捕获，两种情况都没有 loadError 拦截（表单仍按 data() 默认值渲染）。 （证据：`src/views/pc/homeSet/components/headSet.vue#L396-L399`, `src/views/pc/homeSet/components/headSet.vue#L533-L546`）
6. **[created]** 条件：无条件 → head-set 在 created 里同步再调用 getThemeWidth() → GET /admin/infoApp/web/globalSetting?shId=&siteId=，只取 data.themeWidth（Number 有限且 > 0 才覆盖本地 themeWidth），用作预览条内容区虚线、「与内容区左对齐」判定的宽度基准与「实际显示」读数。（覆盖 `callId`: pc__homeSet__c007__getGlobalSetting）；结果：顶部配置预览按全站内容区宽度对齐；errno !== 0 或 data 为空时静默返回，catch 为空不影响保存。 （证据：`src/views/pc/homeSet/components/headSet.vue#L596-L603`, `src/views/pc/homeSet/components/headSet.vue#L396-L399`）
7. **[created]** 条件：无条件（home-temp-set 随父级渲染创建） → 子组件 home-temp-set（homeSet.vue 第 20 行挂载）created 调用 getList()：parentModuleId 为 0 时置 tableLoading=true，再 await fetchModulesList() → GET /admin/infoApp/web/getModules（参数 shId、parentId=0、siteId）；返回列表逐项标记 level=1，showType === 0 的项补 children=[] 且 hasChildren=true，供 el-table 懒加载展开子模块。（覆盖 `callId`: pc__homeSet__c009__getModulesList）；结果：渲染首页模块树形表格（顶部显示「模块上线：x/y」）；接口 errno !== 0 时只 $message.warning 并返回 null，getList 中的 if (!list) return 提前结束，tableLoading 会停留在 true。 （证据：`src/views/pc/homeSet/components/homeTempSet.vue#L261-L263`, `src/views/pc/homeSet/components/homeTempSet.vue#L266-L288`, `src/views/pc/homeSet/components/homeTempSet.vue#L306-L317`）
8. **[created]** 条件：无条件（footer-set 随父级渲染创建） → 子组件 footer-set（homeSet.vue 第 22–24 行挂载，:siteId="site.id"、:chamber-name="site.title || ''"）created 内先调用 getFooterSetting() → GET /admin/infoApp/web/footSetting?shId=&siteId=；成功后归一 botType / showTechnicalSupport / showSuggest，并对 customerContent 调 fullTask.getHtmlStr 把库里的 COS 地址下载成 HTML 再回填，同一 hook 里紧接着调用 getThemeWidth()（下一步）。（覆盖 `callId`: pc__homeSet__c001__getFooterSetting）；结果：加载成功才 loaded=true 渲染表单与保存条；若库里 customerContent 非空但 getHtmlStr 返回空，则 loadError='自定义底部内容拉取失败，请点「重新加载」' 且不渲染表单，避免保存时把富文本地址洗成空串。 （证据：`src/views/pc/homeSet/components/footerSet.vue#L380-L383`, `src/views/pc/homeSet/components/footerSet.vue#L468-L509`, `src/views/pc/homeSet/homeSet.vue#L22-L24`）
9. **[created]** 条件：无条件 → footer-set 在 created 里紧接着调用 getThemeWidth() → GET /admin/infoApp/web/globalSetting?shId=&siteId=，只取 data.themeColor 与 data.themeWidth 供页脚预览（样式四/五的主题色默认底、样式二的内容区宽度）。（覆盖 `callId`: pc__homeSet__c002__getGlobalSetting）；结果：页脚预览的主题色与内容区宽度与全局配置对齐；请求失败静默处理（catch 为空），不影响页脚加载与保存。 （证据：`src/views/pc/homeSet/components/footerSet.vue#L516-L522`, `src/views/pc/homeSet/components/footerSet.vue#L380-L383`）

## 四、用户核心交互流

### 切换官网站点 Tab（含未保存修改二次确认）（`flow_switch_site_tab`）
- **触发入口**：`站点 Tab（站点 title，或按 mainSite 生成的「主站点A / 副站点B」）` / `@tab-click="handleSiteClick"（el-tabs v-model="siteId"）`（`src/views/pc/homeSet/homeSet.vue#L3-L9`）
- **前置条件**：webList 至少包含一个站点（/admin/infoApp/web/domainSites 成功返回）；目标站点与当前站点不同（prev === tab.name 时方法直接 return）；上一站点存在未保存修改时，需要在 $confirm 里点「继续切换」
  1. 条件：无条件（prev === tab.name 直接返回） → handleSiteClick(tab)：先比较 this._prevSiteId 与 tab.name；不同则用 isSiteDirty(prev) 检查 dirtySites 中以 `${prev}:` 开头的标记，若有未保存修改弹 $confirm「上一个站点还有未保存的修改，确定切换？」（继续切换 / 留在本页）——确认后 _prevSiteId = tab.name，取消则 this.siteId = prev 回到原站点；没有未保存修改时直接更新 _prevSiteId。 → 结果：切换或回退到目标站点 Tab；各站点子组件各自独立，切换不重新发请求（首屏已全部加载）。 （`src/views/pc/homeSet/homeSet.vue#L282-L298`, `src/views/pc/homeSet/homeSet.vue#L269-L280`）

### 切换站点内的配置 Tab（全局配置 / 顶部配置 / 首页模块 / 底部配置）（`flow_switch_config_tab`）
- **触发入口**：`内层配置 Tab：全局配置 / 顶部配置 / 首页模块 / 底部配置` / `@tab-click="handleClick"（el-tabs v-model="activeName"）`（`src/views/pc/homeSet/homeSet.vue#L11-L26`）
- **前置条件**：目标 Tab 与 _prevTabName 不同；当前 Tab 没有未保存修改，或在确认框里点「继续切换」
  1. 条件：无条件（prev === tab.name 直接返回） → handleClick(tab)：prev = this._prevTabName，相同直接返回；isTabDirty(this.siteId, prev) 为真时弹 $confirm「当前站点「<tabLabel>」还有未保存的修改，确定切换？」（继续切换 / 留在本页），确认后 _prevTabName = tab.name 并调用 onTabEntered(tab.name)，取消则把 activeName 还原为 prev；onTabEntered 里用 localStorage.setItem('xhyHomeSetActiveTabName', name) 记住本次 Tab。 → 结果：完成 Tab 切换并持久化当前 Tab；取消时停留原 Tab。 （`src/views/pc/homeSet/homeSet.vue#L223-L242`, `src/views/pc/homeSet/homeSet.vue#L244-L245`, `src/views/pc/homeSet/homeSet.vue#L264-L271`）
  2. 条件：无额外条件（handleClick 确认或无需确认后都会调用 onTabEntered）；其中 getThemeWidth 只在切到 head / footer 时对已挂载且 siteId 一致的子组件触发，refMap 里没有 home 项，切到首页模块时 comps 为空、不会调用任何 getThemeWidth / syncPreviewFloat → onTabEntered 的 $nextTick 中，对 siteId 与当前站点一致的子组件调用 getThemeWidth()：切到顶部配置触发 head-set.getThemeWidth()、切到底部配置触发 footer-set.getThemeWidth()，两者都是 GET /admin/infoApp/web/globalSetting（重取主题色 / 内容区宽度）；随后只对 refMap 命中的当前 Tab 子组件（global / head / footer）里带 syncPreviewFloat 的调用 syncPreviewFloat() 重判吸顶（切到首页模块时 comps 为空，这两步都不执行）。（`callId`: pc__homeSet__c007__getGlobalSetting, pc__homeSet__c002__getGlobalSetting） → 结果：在「全局配置」里刚改的主题色 / 内容区宽度，切到顶部或底部配置时即时生效，不需要刷新整页。 （`src/views/pc/homeSet/homeSet.vue#L246-L262`, `src/views/pc/homeSet/components/headSet.vue#L596-L603`, `src/views/pc/homeSet/components/footerSet.vue#L511-L522`）

### 打开官网预览（新窗口）（`flow_preview_website`）
- **触发入口**：`网站预览` / `@click="goPcWeb(site)"`（`src/views/pc/homeSet/homeSet.vue#L28`）
- **前置条件**：站点对象 item.id 非空（方法内 if (!item.id) return 兜底）
  1. 条件：无条件 → goPcWeb(item)：拼接 siteId_url = '?siteId=' + item.id；若 window.location.host 命中 localhost / zhipingtech.net / mms.xiehuiyi.com 则 openWin('http://pcweb.zhipingtech.net' + siteId_url)（本地调试入口），否则 openWin('http://tencent.xiehuiyi.com' + siteId_url) 用生产预览地址。 → 结果：新窗口打开该站点的官网预览，用于核对保存后的真实效果（external_link）。 （`src/views/pc/homeSet/homeSet.vue#L449-L463`）

### 购买 SSL 证书并下单支付（`flow_purchase_ssl`）
- **触发入口**：`购买SSL证书 / 弹窗内商品卡 / 立即支付` / `@click="openSSLDialog(site)" → @click="chooseSSLGoods(goods)" → @click="purchaseSSL()"`（`src/views/pc/homeSet/homeSet.vue#L31`, `src/views/pc/homeSet/homeSet.vue#L43-L55`）
- **前置条件**：站点 id 非空；弹窗内已选中一个套餐（sslGoodsId 非空，否则提示「请选择SSL证书套餐！」）；invoice-info 的 getInvoiceInfo() 返回 errno === 0（勾选需要发票时，单位名称 / 接收邮箱 / 税号缺一即报错）
  1. 条件：无条件（item.id 为空时直接 return） → openSSLDialog(item)：sslDialogVisible = true 打开「SSL 证书购买」弹窗，并 GET /admin/pay/goodsList?type=5 拉取商品；errno === 0 时先 sortSSLGoods 把名称或描述命中 /(?:3\s*年|三年)/ 的套餐排到前面，再默认选中第一个 goodsId；否则 $message.warning(res.errmsg)。（`callId`: pc__homeSet__c015__getGoods） → 结果：弹窗按「3 年套餐优先」的顺序展示商品卡并默认选中第一项。 （`src/views/pc/homeSet/homeSet.vue#L300-L333`, `src/views/pc/homeSet/homeSet.vue#L40-L51`）
  2. 条件：无条件 → 点击商品卡 chooseSSLGoods(goods) 把 sslGoodsId 设为该 goodsId，选中态通过 goods_active / icon_show 类名体现。 → 结果：被点套餐高亮，作为下单商品。 （`src/views/pc/homeSet/homeSet.vue#L43-L50`, `src/views/pc/homeSet/homeSet.vue#L334-L336`）
  3. 条件：无条件（方法内先做选中与发票校验） → 点击「立即支付」purchaseSSL()：sslGoodsId 为空则 warning「请选择SSL证书套餐！」；组装 order = {shId, goodsId: [sslGoodsId], payType: 2}，用 this.$refs.invoice.getInvoiceInfo() 取发票信息，errno !== 0 直接 warning 中止；sslLoading = true 后 await createOrder(order, `userId=${this.$getAdminId()}`)（POST /admin/pay/create，query 带 userId，body 含订单+发票），errno === 0 再 await aliPrePay({orderSn: res.data.orderSn})（POST /admin/pay/ali-prePay）；拿到支付表单 HTML 后写入隐藏容器并 nextTick 里 form.submit()。（`callId`: pc__homeSet__c019__createOrder, pc__homeSet__c020__aliPrePay） → 结果：只有 createOrder 与 aliPrePay 都 errno === 0 才把支付表单写入隐藏容器并在 nextTick 提交，跳转支付宝收银台；createOrder 业务 errno !== 0 或 aliPrePay 业务 errno !== 0 时只把 sslLoading 复位、不额外弹提示（没有 errmsg 提示）；若 createOrder / aliPrePay 因 HTTP 或网络错误 reject，这两个 await 会抛出且方法内没有 try/catch，Promise 未捕获、sslLoading 停在 true。 （`src/views/pc/homeSet/homeSet.vue#L410-L447`, `src/views/pc/homeSet/homeSet.vue#L104-L106`, `src/views/pc/homeSet/homeSet.vue#L52`, `src/components/invoiceFile/invoiceInfo.vue#L108-L116`）

### 域名续费（选后缀 / 选年限后下单支付）（`flow_purchase_domain`）
- **触发入口**：`域名续费 / 域名后缀卡 / 年限套餐卡 / 立即支付` / `@click="openDomainDialog(site)" → chooseDomainSuffix(item.suffix) → chooseDomainGoods(goods) → @click="purchaseDomain()"`（`src/views/pc/homeSet/homeSet.vue#L32`, `src/views/pc/homeSet/homeSet.vue#L65-L100`）
- **前置条件**：站点 id 非空；已选中年限套餐（domainGoodsId 非空，否则提示「请选择域名续费套餐！」）；invoice-info 的 getInvoiceInfo() 返回 errno === 0
  1. 条件：无条件（item.id 为空时直接 return） → openDomainDialog(item)：domainDialogVisible = true 打开「域名续费」弹窗，domainSuffix 重置为 'com'，GET /admin/pay/goodsList?type=12 拉取全部域名商品写入 domainGoodsList，再 syncDomainGoodsBySuffix 默认选中 5 年套餐；errno !== 0 直接 warning errmsg。（`callId`: pc__homeSet__c016__getGoods） → 结果：弹窗按 com 后缀展示 1/3/5 年套餐并默认选中 5 年。 （`src/views/pc/homeSet/homeSet.vue#L341-L350`, `src/views/pc/homeSet/homeSet.vue#L60-L78`）
  2. 条件：无条件 → chooseDomainSuffix(suffix)：写入 domainSuffix 后调 syncDomainGoodsBySuffix，用 goodsId 前缀（com→121、cn→122、net→123）从 domainGoodsList 过滤出该后缀套餐并按 rechargeNum 升序，优先选中 rechargeNum === 5 的项，没有 5 年则取最后一条；列表为空时 domainGoodsId = null。 → 结果：切换后缀时年限套餐与默认选中项同步变化。 （`src/views/pc/homeSet/homeSet.vue#L164-L170`, `src/views/pc/homeSet/homeSet.vue#L352-L368`）
  3. 条件：无条件 → 点击年限套餐卡 chooseDomainGoods(goods) 把 domainGoodsId 设为该 goodsId（5 年套餐带 el-tag「推荐」标记）。 → 结果：选中的年限套餐高亮。 （`src/views/pc/homeSet/homeSet.vue#L81-L94`, `src/views/pc/homeSet/homeSet.vue#L370-L372`）
  4. 条件：无条件（方法内先做选中与发票校验） → 点击「立即支付」purchaseDomain()：domainGoodsId 为空则 warning「请选择域名续费套餐！」；组装 order = {shId, goodsId: [domainGoodsId], payType: 2}，用 this.$refs.domainInvoice.getInvoiceInfo() 取发票信息，errno !== 0 直接 warning 中止；domainLoading = true 后 await createOrder(order, `userId=${this.$getAdminId()}`)，errno === 0 再 await aliPrePay({orderSn: res.data.orderSn})；把返回的支付表单 HTML 写入隐藏容器并在 nextTick 里 form.submit()。（`callId`: pc__homeSet__c017__createOrder, pc__homeSet__c018__aliPrePay） → 结果：只有 createOrder 与 aliPrePay 都 errno === 0 才提交支付表单跳转支付宝收银台；createOrder 业务 errno !== 0 或 aliPrePay 业务 errno !== 0 时只把 domainLoading 复位、不额外弹提示（没有 errmsg 提示）；若 createOrder / aliPrePay 因 HTTP 或网络错误 reject，两个 await 会抛出且方法内没有 try/catch，Promise 未捕获、domainLoading 停在 true。 （`src/views/pc/homeSet/homeSet.vue#L374-L408`, `src/views/pc/homeSet/homeSet.vue#L105-L106`, `src/views/pc/homeSet/homeSet.vue#L97`, `src/components/invoiceFile/invoiceInfo.vue#L108-L116`）

### 上传图片到 COS 并按需裁剪（logo / 背景图 / 悬浮图 / 二维码）（`flow_upload_image_cos`）
- **触发入口**：`上传图片 / 替换（el-upload 的 :http-request）` / `:http-request="obj => httpRequestCos(obj, key)" + :on-success="res => uploadSuccess(res, key)"`（`src/views/pc/homeSet/components/globalSet.vue#L77-L81`, `src/views/pc/homeSet/components/headSet.vue#L39-L43`, `src/views/pc/homeSet/components/footerSet.vue#L117-L120`）
- **前置条件**：global-set / footer-set 的上传按钮在 v-if="loaded" 的表单里，需加载成功后才渲染；head-set 的表单没有 loaded 守卫，加载中/失败时 logo 与顶栏背景图上传按钮也会渲染；文件类型受 :accept 限制（globalSet 只用 acceptImgMixin；headSet、footerSet 都在 acceptImgMixin 基础上额外允许 image/svg+xml）
  1. 条件：无条件 → el-upload 触发 httpRequestCos：调用 cosUploadFileObj({filePath: file, typeName: 'pc', type: 'home', tmp: ..., hasSvg: true})（globalSet 只传 filePath / typeName / type；footerSet 对 videoQrCode、tikTokQrCode 且非 svg 时 tmp=true；headSet 的 httpRequestCos 里也写了同样的 tmp 判定，但 headSet 模板只有 logo / bgImg 两个上传入口，没有 videoQrCode / tikTokQrCode，该判定实际不可达），成功后把返回的 COS 地址交给 on-success 回调。 → 结果：图片上传到 COS，得到可引用的地址。 （`src/views/pc/homeSet/components/globalSet.vue#L937-L945`, `src/views/pc/homeSet/components/headSet.vue#L700-L713`, `src/views/pc/homeSet/components/footerSet.vue#L639-L651`）
  2. 条件：按 key 与文件是否 svg 决定写入还是进裁剪 → uploadSuccess(res, key)：globalSet 直接写 globalBgImg / titleBackImg，悬浮图按 index 回写 floats[i].img；headSet 的 logo 先写 headSetting.logo，非 .svg 再自动调用 openCrop('logo') 打开裁剪框，bgImg 非 svg 时置 cropperObj.vis = true 交给裁剪（headSet 的 uploadSuccess 里 linkLogo 与 videoQrCode / tikTokQrCode 分支没有模板绑定，属不可达死代码）；footerSet 的 videoQrCode / tikTokQrCode 非 svg 也进裁剪，其余字段直接落值。 → 结果：地址写入对应配置字段，或进入 cropper-pic 裁剪框等待确认。 （`src/views/pc/homeSet/components/globalSet.vue#L947-L954`, `src/views/pc/homeSet/components/headSet.vue#L715-L747`, `src/views/pc/homeSet/components/footerSet.vue#L653-L663`, `src/views/pc/homeSet/components/headSet.vue#L283-L284`, `src/views/pc/homeSet/components/footerSet.vue#L267-L268`）
  3. 条件：仅当裁剪框被打开后用户确认裁剪、或点「不裁剪，直接使用」 → cropper-pic 触发 @optSnapshot 时，optSnapshot(url) 把裁剪结果写回 cropperObj.key 对应字段（headSet 写 headSetting[key]，footerSet 用 $set 写 footerSetting[key]）；headSet 的 @skip 走 onSkipCrop(url, key)，直接沿用已上传到正式目录的原图地址（跳过裁剪不会失效）。 → 结果：裁剪后的地址或原图地址写回配置，仍需点「保存」才落库。 （`src/views/pc/homeSet/components/headSet.vue#L794-L800`, `src/views/pc/homeSet/components/footerSet.vue#L665-L667`）

### 保存全局配置（`flow_save_global`）
- **触发入口**：`保存（底部保存栏 / 浮动保存条）` / `@click="saveGlobal"`（`src/views/pc/homeSet/components/globalSet.vue#L349-L363`）
- **前置条件**：loaded 为真（加载失败时表单与保存条均 v-if="loaded" 不渲染）；isDirty 为真且 saving 为假（按钮 :disabled="!isDirty || saving"）；widthError 为空（内容区宽度不在官网可识别区间会被拦下）
  1. 条件：无条件（三个前置校验都在方法内） → saveGlobal()：!loaded 时 warning「配置还没加载成功，请先点「重新加载」」并返回；saving 为真直接返回；widthError 非空时 warning 该文案（如 1000~1199 会提示「1000 ~ 1199 官网按 1200 处理，请填 600 ~ 999 或 1200 ~ 3000」）并返回。 → 结果：校验不通过时不发任何请求，避免用默认值或非法宽度覆盖站点配置。 （`src/views/pc/homeSet/components/globalSet.vue#L839-L843`, `src/views/pc/homeSet/components/globalSet.vue#L669-L680`）
  2. 条件：通过前置校验 → 组装 params：展开 globalSetting，appletCodeSwitch 用 buildAppletCodeSwitch 重新拼位图，floatImage / floatLink 只保留有图或有链接的条目并按逗号拼接（下标对齐），themeWidth / flipSpeed 转数字，moduleStyle 只覆盖 verticalSpacing 其余键原样带回，附 shId / siteId；随后 POST /admin/infoApp/web/updateGlobalSetting（body 为 JSON.stringify(params)）。（`callId`: pc__homeSet__c005__updateGlobalSetting） → 结果：errno === 0 时 snapshotNow() 把当前值记为已保存、提示「保存成功，点页面上方的「网站预览」确认前台效果」，保存按钮回到禁用态；否则 warning errmsg。 （`src/views/pc/homeSet/components/globalSet.vue#L845-L875`）

### 开启全站变灰 / 关闭允许复制（危险开关二次确认）（`flow_global_danger_switches`）
- **触发入口**：`「全站变灰」el-switch 与「允许复制」el-switch` / `@change="onGrayChange" / @change="onAllowCopyChange"`（`src/views/pc/homeSet/components/globalSet.vue#L51-L56`, `src/views/pc/homeSet/components/globalSet.vue#L278-L283`）
- **前置条件**：loaded（两个开关都在 v-if="loaded" 的表单内）
  1. 条件：仅当 onGrayChange(val) 的 val 为真（开启全站变灰） → 弹 $confirm「开启后整站变灰，多用于哀悼日。确定开启？之后记得回来关闭。」（确定开启 / 取消）；catch 分支把 globalSetting.openGrayStyle 复位为 false。 → 结果：确认后仅改本地字段（未保存计数 +1），必须再点「保存」才写库。 （`src/views/pc/homeSet/components/globalSet.vue#L883-L890`）
  2. 条件：仅当 onAllowCopyChange(val) 的 val === false（关闭允许复制） → 弹 $confirm「关闭后官网禁止划选复制，并拦截 F12 等调试快捷键；搜索、登录、报名等输入框不受影响。确定关闭？」；catch 分支把 globalSetting.allowCopy 复位为 true。 → 结果：确认后仅改本地字段，保存后官网才生效。 （`src/views/pc/homeSet/components/globalSet.vue#L892-L899`）

### 调整内容区宽度（px / 百分比）与模块上下间距（`flow_global_layout_controls`）
- **触发入口**：`内容区宽度单位切换与数字框、模块上下间距数字框` / `@change="onWidthModeChange" / @change="handleModuleSpacingChange"`（`src/views/pc/homeSet/components/globalSet.vue#L97-L126`）
- **前置条件**：loaded
  1. 条件：仅在切换「固定像素 / 屏幕百分比」时（onWidthModeChange(mode)） → 切到 pct 时若当前 themeWidth 不是合法百分比（60~100）就回填 widthMemory.pct；切到 px 时若当前值不匹配 /^(?:[6-9]\d{2}|1[2-9]\d{2}|2\d{3}|3000)$/ 就回填 widthMemory.px；输入框的 min/max 与 step 由 widthMin / widthMax 计算属性随模式切换（pct 60~100，px 600~3000）。 → 结果：来回切换单位不会把已填的 px / % 值冲成默认值。 （`src/views/pc/homeSet/components/globalSet.vue#L99-L106`, `src/views/pc/homeSet/components/globalSet.vue#L660-L680`, `src/views/pc/homeSet/components/globalSet.vue#L902-L912`）
  2. 条件：仅在「模块上下间距」触发 @change 时（handleModuleSpacingChange(value)） → 把 moduleStyle.verticalSpacing 夹为 Math.max(0, Math.min(100, Number(value))) || 0 写回本地，保存时随 moduleStyle JSON 一起提交。 → 结果：间距被限制在 0~100 后回显（该上限与模板里「不设上限」的注释不一致，见边界）。 （`src/views/pc/homeSet/components/globalSet.vue#L117-L126`, `src/views/pc/homeSet/components/globalSet.vue#L915-L917`）

### 维护官网悬浮入口（最多 2 个）（`flow_global_floats`）
- **触发入口**：`「＋ 添加一个悬浮入口」「删除图片」「删除整条」` / `@click="addFloat" / @click="clearFloatImg(i)" / @click="removeFloat(i)"`（`src/views/pc/homeSet/components/globalSet.vue#L302-L338`）
- **前置条件**：loaded；「＋ 添加一个悬浮入口」仅 v-if="floats.length < 2" 渲染；「删除图片」仅 v-if="f.img" 渲染
  1. 条件：无条件 → addFloat：floats.length >= 2 直接 return，否则 push 一条 {img:'', link:''}；removeFloat(index)：splice 掉该条后若为空再补一条空记录；clearFloatImg(index)：用副本把该条 img 置空、link 保留；保存时 saveGlobal 只把有图或有链接的条目拼成 floatImage / floatLink 两个逗号串（下标对齐）。 → 结果：悬浮入口最多 2 条；「删除图片」只清图不清链接。 （`src/views/pc/homeSet/components/globalSet.vue#L302-L338`, `src/views/pc/homeSet/components/globalSet.vue#L920-L934`, `src/views/pc/homeSet/components/globalSet.vue#L845-L851`）

### 按官网 1:1 对照标题样式 / 菜单样式（`flow_global_showcase`）
- **触发入口**：`「1:1 对照 →」（首页标题、子页面菜单两处）与弹窗内「关闭」` / `@click="openShowcase('title')" / @click="openShowcase('menu')" / @click="showcase.visible = false"`（`src/views/pc/homeSet/components/globalSet.vue#L146`, `src/views/pc/homeSet/components/globalSet.vue#L227`, `src/views/pc/homeSet/components/globalSet.vue#L400`）
- **前置条件**：loaded
  1. 条件：无条件 → openShowcase(kind)：设置 showcase.kind 并把 showcase.visible 置 true——title 打开「首页标题样式 · 五种对照（官网实际大小）」，menu 打开「子页面菜单样式 · 三种对照（官网实际大小）」；弹窗内用 layout-mock（kind=title / menu、:k=1、:theme=themeColor）按官网真实样式逐套渲染，当前使用项标「当前使用」；点「关闭」把 showcase.visible 置回 false。 → 结果：以大尺寸对照标题 / 菜单版式，只读展示、不写任何配置。 （`src/views/pc/homeSet/components/globalSet.vue#L365-L402`, `src/views/pc/homeSet/components/globalSet.vue#L1013-L1016`, `src/views/pc/homeSet/components/globalSet.vue#L648-L658`）

### 跳转「文章栏目」配置页（`flow_go_article_categories`）
- **触发入口**：`配置文章栏目 →` / `@click="goArticleColumn"`（`src/views/pc/homeSet/components/globalSet.vue#L199-L201`）
- **前置条件**：loaded
  1. 条件：无条件 → $router.push({path: '/pc/articleCategories', query: {siteId: this.siteId}}) 携带当前站点 ID 跳到文章栏目配置页。 → 结果：离开本页进入「文章栏目」页（pc__articleCategories），并自动带入当前站点。 （`src/views/pc/homeSet/components/globalSet.vue#L1018-L1023`）

### 保存顶部配置（`flow_save_head`）
- **触发入口**：`保存（底部保存栏 / 浮动保存条）` / `@click="savehead"`（`src/views/pc/homeSet/components/headSet.vue#L266-L281`）
- **前置条件**：保存按钮绑的是 :disabled="loaded && !isDirty"：loaded 为真且没有未保存修改时禁用，loaded=false（加载失败/加载中）时反而可点，且 head-set 表单没有 v-if="loaded" 保护、按 data() 默认值渲染；savehead 方法内没有 !loaded / saving 复核，连点仅靠 v-prevent-re-click 与按钮 :loading="saving" 抑制
  1. 条件：无条件（方法内无 loaded 复核，见边界） → savehead()：先把 searchShowTypes 归一成 pcWebSearchShowTypes 逗号串；params 展开 headSetting，并把 logoHeight 写为 Number(...) || null、logoAlign 写为 Number(...) || null、logoOffsetX 仅在 logoAlign 非 0 时写数字否则 null，再附 shId / siteId；POST /admin/infoApp/web/updateHeadSetting（body 为 JSON.stringify(params)）。（`callId`: pc__homeSet__c008__updateHeadSetting） → 结果：errno === 0 时 snapshotNow() 清零未保存计数并提示「保存成功，点页面上方的「网站预览」确认前台效果」；否则 warning errmsg。 （`src/views/pc/homeSet/components/headSet.vue#L669-L698`）

### 按 logo 高度一键加高顶栏（`flow_head_raise_height`）
- **触发入口**：`顶栏加高到 {{ recommendHeadHeight }}px` / `@click="raiseHeadHeight"（v-if="logoHeightTooBig"）`（`src/views/pc/homeSet/components/headSet.vue#L76-L81`）
- **前置条件**：logoHeightTooBig 为真，即 wantedLogoHeight > previewMaxHeight（logo 高度超出顶栏可用高度）
  1. 条件：仅当 logoHeightTooBig 为真时按钮才渲染并可点 → raiseHeadHeight()：取 recommendHeadHeight = Math.min(280, wantedLogoHeight + 16)，弹 $confirm「把顶栏高度从 {previewHeadHeight}px 调到 {recommendHeadHeight}px？背景图会跟着变高，样式可能需要重新调整。」（对话框标题「加高顶栏」，按钮为默认「确定」/「取消」）；确认后只改 headSetting.headHeight，取消不做任何修改。 → 结果：顶栏高度项被改写为建议值（未保存计数 +1），保存后官网生效。 （`src/views/pc/homeSet/components/headSet.vue#L455-L482`, `src/views/pc/homeSet/components/headSet.vue#L649-L658`）

### 跳转「导航菜单」管理页（`flow_go_nav_bar_list`）
- **触发入口**：`管理导航菜单 →` / `@click="goNavBarList"`（`src/views/pc/homeSet/components/headSet.vue#L151-L154`）
- **前置条件**：无（按钮常驻，不依赖 loaded）
  1. 条件：无条件 → $router.push({path: '/pc/navBarList', query: {siteId: this.siteId}}) 携带当前站点 ID 跳转到导航菜单管理页；页脚文案也提示导航内容在该页维护。 → 结果：进入导航菜单管理页（pc__navBarList），导航的增删改在该页完成。 （`src/views/pc/homeSet/components/headSet.vue#L525-L532`, `src/views/pc/homeSet/components/footerSet.vue#L51-L54`）

### 保存底部（页脚）配置（`flow_save_footer`）
- **触发入口**：`保存（底部保存栏 / 浮动保存条）` / `@click="savefooter"`（`src/views/pc/homeSet/components/footerSet.vue#L230-L245`）
- **前置条件**：loaded 为真且 isDirty 为真（按钮 :disabled="!isDirty || saving"）；saving 为假
  1. 条件：无条件（方法内先做 loaded / saving 前置校验） → savefooter()：!loaded 时 warning「配置还没加载成功，请先点「重新加载」」并返回，saving 为真直接返回；buildParams() 把 botType / showSuggest 转数字、showTechnicalSupport 归一为 '1'/'0'、四个码原样带上，当 botType === 5 时先用 fullTask.setCosUrl(customerContent) 把富文本转成 COS 地址；随后 POST /admin/infoApp/web/updateFootSetting（body 为 JSON.stringify(params)）。（`callId`: pc__homeSet__c003__updateFooterSetting） → 结果：errno === 0 时 snapshotNow() 清零未保存计数并提示「保存成功，点上方「网站预览」确认前台效果」；否则 warning errmsg；异常 catch 提示「保存失败，请稍后重试」。 （`src/views/pc/homeSet/components/footerSet.vue#L529-L565`）

### 编辑页脚自定义富文本（RichTextDrawer）（`flow_footer_custom_rich_text`）
- **触发入口**：`点击编辑富文本 / 抽屉内「确定」「取消」` / `@click="openCustomerEditor" → @confirm="handleCustomerEditorSave" / @cancel="handleCustomerEditorCancel"`（`src/views/pc/homeSet/components/footerSet.vue#L73-L81`, `src/views/pc/homeSet/components/footerSet.vue#L248-L256`）
- **前置条件**：loaded；isCustomStyle 为真，即 botTypeNum === 5（自定义样式）
  1. 条件：仅当 isCustomStyle（botType === 5）时「点击编辑富文本」按钮才渲染 → openCustomerEditor()：customerEditor.vis = true 打开 RichTextDrawer（标题「自定义底部内容」、宽 840、编辑器高 580），并 await fullTask.getHtmlStr(footerSetting.customerContent) 回填编辑器（加载时 getFooterSetting 已把库里的 COS 地址下载成 HTML，这里对非地址内容通常原样返回）。 → 结果：抽屉打开并载入当前自定义内容，供可视化编辑。 （`src/views/pc/homeSet/components/footerSet.vue#L674-L677`, `src/views/pc/homeSet/components/footerSet.vue#L248-L256`）
  2. 条件：仅在抽屉内点「确定」或「取消」 → @confirm → handleCustomerEditorSave()：关闭抽屉并把 customerEditor.content 写回 footerSetting.customerContent（此时仍是 HTML，保存时再经 fullTask.setCosUrl 转地址）；@cancel → handleCustomerEditorCancel() 只关闭抽屉、不改配置。 → 结果：确认后本地字段更新（未保存计数 +1，需再点保存）；取消不改动配置。 （`src/views/pc/homeSet/components/footerSet.vue#L679-L686`, `src/views/pc/homeSet/components/footerSet.vue#L544-L546`）

### 切换页脚样式 / 底色，查看样式原图（`flow_footer_style_and_original`）
- **触发入口**：`底部样式单选卡、背景色色板、样式卡上的「看原图」` / `el-radio-group v-model="footerSetting.botType" / @click="pickBg(c)" / @click.stop.prevent="openOriginal(s)"`（`src/views/pc/homeSet/components/footerSet.vue#L34-L71`）
- **前置条件**：loaded
  1. 条件：无条件（背景色整块仅 v-if="!isCustomStyle" 渲染） → 选择样式卡改 footerSetting.botType（卡片用 mockBg(s) 画缩略图，样式四/五取 themeColor 或默认 #0099ff）；pickBg(c) 设置 bgColor、pickBg('') 恢复默认（恢复默认按钮仅 v-if="footerSetting.bgColor" 渲染）；自定义样式（botType === 5）时该整块不渲染。 → 结果：页脚样式与底色改在本地，待保存写库。 （`src/views/pc/homeSet/components/footerSet.vue#L34-L71`, `src/views/pc/homeSet/components/footerSet.vue#L613-L629`）
  2. 条件：仅当样式卡带 s.original 时点「看原图」 → openOriginal(s)：打开 el-dialog（宽 920px），src 取 ORIGINAL_IMAGES[s.value]，title 为「样式名 · 原图」；弹窗内只是一张历史真截图作对照，不写任何配置。 → 结果：弹窗展示该套页脚的历史真截图（1360 × 382 量级），仅供对照。 （`src/views/pc/homeSet/components/footerSet.vue#L46-L48`, `src/views/pc/homeSet/components/footerSet.vue#L258-L265`, `src/views/pc/homeSet/components/footerSet.vue#L619-L625`）

### 添加 / 编辑首页模块（含添加子模块）（`flow_module_add_edit`）
- **触发入口**：`添加模块 / 编辑 / 添加子模块，弹窗内「保存」「取消」` / `@click="addModule()" / @click="updateModule(row)" / @click="addModule(row)" → 弹窗 @click="saveAdd" / @click="cancelAdd"`（`src/views/pc/homeSet/components/homeTempSet.vue#L7-L9`, `src/views/pc/homeSet/components/homeTempSet.vue#L69-L76`, `src/views/pc/homeSet/components/moduleUpdate.vue#L29-L32`）
- **前置条件**：模块列表已加载（created → getList 成功）；「添加子模块」仅 v-if="row.showType === 0"（容器模块）时出现
  1. 条件：无条件 → 点击「添加模块」addModule()：parentModuleId = 0、moduleStyleList 取全部 styleList、moduleObj = {showType: 1, settings: {}}、moduleUpdateVis = true 打开「添加模块」弹窗（一级模块，样式可选全集）。 → 结果：弹出新增模块弹窗并默认选中「轮播图」样式。 （`src/views/pc/homeSet/components/homeTempSet.vue#L7-L9`, `src/views/pc/homeSet/components/homeTempSet.vue#L319-L327`, `src/views/pc/homeSet/components/moduleUpdate.vue#L3-L4`）
  2. 条件：无条件 → 点击行内「编辑」updateModule(row)：parentModuleId = row.level === 1 ? 0 : row.parentId；一级模块放开全部样式，二级模块只放开 [3, 7, 9, 10, 19, 100]；moduleObj 为 row 的浅拷贝（...row 展开，settings 单独 JSON.parse(JSON.stringify(...)) 深拷贝），打开弹窗（标题按 moduleObj.id 显示「编辑模块」）。 → 结果：弹窗回显该模块当前样式与设置，可改后保存。 （`src/views/pc/homeSet/components/homeTempSet.vue#L71`, `src/views/pc/homeSet/components/homeTempSet.vue#L329-L341`, `src/views/pc/homeSet/components/moduleUpdate.vue#L3`）
  3. 条件：仅当行 showType === 0（容器模块）时出现「添加子模块」 → 点击「添加子模块」addModule(row)：parentModuleId = row.id，moduleStyleList 只保留 [3, 7, 9, 10, 19, 100]，moduleObj = {showType: 3, settings: {}}，打开弹窗新增二级模块。 → 结果：在容器模块下新增子模块。 （`src/views/pc/homeSet/components/homeTempSet.vue#L72`, `src/views/pc/homeSet/components/homeTempSet.vue#L319-L327`）
  4. 条件：无条件（saveAdd 内按 showType 做多项前置校验，未通过即中断） → 弹窗内点「保存」saveAdd()：按 moduleObj.id 选择 updateModule 或 addModule，params 带 shId / parentId / siteId，并按 showType 分支处理——17 分组超链接过滤空链接、18 广告轮播标题必填、6/11 工具栏过滤无文字（工具栏还要求有图或图标）、19 富文本与 100 自定义模块先把正文传 COS 取地址、容器模块宽度、轮播 slidesPerView / listNum 正则、图片链接 linkType 归一；其中 categorySn 的「必填」校验是死代码（Object.hasOwn(params.settings, "categorySn" && params.showType !== 10) 的第二个参数被算成布尔值，永远不命中，未选栏目不会被拦下）；通过后调用选定的接口（JSON.stringify(params)）。（`callId`: pc__homeSet__c009__getModulesList, pc__homeSet__c012__addModule, pc__homeSet__c013__updateModule） → 结果：errno === 0 时关闭弹窗并 $emit('getList')，父组件 getList 重新 GET /admin/infoApp/web/getModules 刷新列表；errno !== 0 只提示 errmsg、弹窗保留。 （`src/views/pc/homeSet/components/moduleUpdate.vue#L38`, `src/views/pc/homeSet/components/moduleUpdate.vue#L121-L228`, `src/views/pc/homeSet/components/homeTempSet.vue#L79-L80`, `src/views/pc/homeSet/components/homeTempSet.vue#L266-L288`）

### 调整首页模块排序号（`flow_module_sort`）
- **触发入口**：`序号列 sort-order-update（编辑排序号后确认）` / `@confirmSortOrderCallback / @changeSortOrder="getList"，组件内 api="updateWebSort"`（`src/views/pc/homeSet/components/homeTempSet.vue#L27-L34`）
- **前置条件**：模块列表已加载；排序号不能为空、不能为负、不能超过当前列表长度（0 也能通过校验）
  1. 条件：无条件 → sort-order-update 的 confirmSortOrder() 先比较原值与新值，相同则清空编辑态直接放弃；否则先 $emit("confirmSortOrderCallback")（父组件用它设置 parentModuleId），再校验 orderSort 为空或 < 0 提示「请输入正确的排序号！」、> list.length 提示「请输入正确的排序号，已超出！」；通过后因为 api="updateWebSort" 而选用 src/api/sortOrder.js#updateWebSort（实际请求 POST /admin/infoApp/web/move），提交 {id, sortOrder}，成功后 $emit('changeSortOrder') 并清空编辑态。 → 结果：排序写入后端；该动态接口未收录进页面契约 apiCalls（共享组件内部按 api 名派发），故本步骤无 callId。 （`src/views/pc/homeSet/components/homeTempSet.vue#L27-L34`, `src/components/util/sortOrderUpdate.vue#L118-L136`, `src/components/util/sortOrderUpdate.vue#L88-L116`）
  2. 条件：仅在排序成功（res.errno === 0）后 → homeTempSet 通过 @changeSortOrder="getList" 调用 getList()：parentModuleId 为 0 时 await fetchModulesList() → GET /admin/infoApp/web/getModules 重新拉取一级列表；为二级模块时走 childrenLoad 重新加载该父节点的子列表。（`callId`: pc__homeSet__c009__getModulesList） → 结果：表格按新顺序刷新。 （`src/views/pc/homeSet/components/homeTempSet.vue#L32`, `src/views/pc/homeSet/components/homeTempSet.vue#L266-L304`）

### 模块上线 / 下线（`flow_toggle_module_status`）
- **触发入口**：`{{ row.online ? '下线' : '上线' }}` / `@click="upDown(row)"`（`src/views/pc/homeSet/components/homeTempSet.vue#L73`）
- **前置条件**：模块列表已加载；二次确认后才会发请求
  1. 条件：无条件 → upDown(row)：parentModuleId = row.level === 1 ? 0 : row.parentId；按 row.online 生成确认文案（下线为「您确定要下线吗，下线后该模块将不在官网上显示！」，上线为「您确定要上线吗，上线后该模块将在官网上显示！」）并 await $confirm，用户取消时 promise 抛出、后续请求不发。 → 结果：确认后才继续，取消不改任何状态。 （`src/views/pc/homeSet/components/homeTempSet.vue#L343-L349`）
  2. 条件：确认后 → POST /admin/infoApp/web/updateModuleStatus（form：id、siteId），按 res.errno 用 success / warning 提示 errmsg，errno === 0 时调用 getList() 刷新列表。（`callId`: pc__homeSet__c010__updateModuleStatus, pc__homeSet__c009__getModulesList） → 结果：模块上线状态改变并在列表与官网反映（刷新后「模块上线：x/y」计数同步）。 （`src/views/pc/homeSet/components/homeTempSet.vue#L350-L358`）

### 删除首页模块（不可恢复）（`flow_delete_module`）
- **触发入口**：`删除` / `@click="delModule(row)"`（`src/views/pc/homeSet/components/homeTempSet.vue#L74`）
- **前置条件**：模块列表已加载；二次确认（删除后关联数据会丢失且不可恢复）
  1. 条件：无条件 → delModule(row)：parentModuleId = row.level === 1 ? 0 : row.parentId；await $confirm「您确定要删除该模块吗？删除后关联数据会丢失且不可恢复，请谨慎操作！」，取消则中断。 → 结果：确认后才继续删除。 （`src/views/pc/homeSet/components/homeTempSet.vue#L361-L363`）
  2. 条件：确认后 → POST /admin/infoApp/web/deleteModule（form：id、siteId）删除该模块，按 errno 提示 errmsg；errno === 0 时 await getList() 重新拉取列表。（`callId`: pc__homeSet__c011__deleteModule, pc__homeSet__c009__getModulesList） → 结果：模块被删除，列表刷新；删除不可恢复。 （`src/views/pc/homeSet/components/homeTempSet.vue#L365-L367`）

### 展开容器模块的子模块（树形懒加载）（`flow_load_sub_modules`）
- **触发入口**：`表格行展开箭头（el-table lazy）` / `:load="childrenLoad"`（`src/views/pc/homeSet/components/homeTempSet.vue#L11-L21`）
- **前置条件**：父行 showType === 0（容器模块）且 hasChildren 为真
  1. 条件：无条件（懒加载回调） → childrenLoad(tree, treeNode, resolve)：把 {tree, treeNode, resolve} 存入 loadMap，await fetchModulesList(tree.id) → GET /admin/infoApp/web/getModules?parentId=<父模块ID>；返回项标记 level=2 并存入 loadListMap，再 resolve(newList) 交给 el-table 渲染子行。（`callId`: pc__homeSet__c009__getModulesList） → 结果：展开显示二级子模块；请求失败时 resolve([])，子列表为空。 （`src/views/pc/homeSet/components/homeTempSet.vue#L290-L304`, `src/views/pc/homeSet/components/homeTempSet.vue#L306-L317`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `pc__homeSet__c001__getFooterSetting` | 重新加载 | `GET /admin/infoApp/web/footSetting` | `8ea02260736be4d0b87cc0dd8d6ce6565dabc5bc25b1b7b8e7769c09861768a3` | - | `src/views/pc/homeSet/components/footerSet.vue#L474` |
| `pc__homeSet__c002__getGlobalSetting` | getThemeWidth | `GET /admin/infoApp/web/globalSetting` | `660e636306945151efa5e5fd9e2f9eaef6157e7f3358288598604bb0f79718aa` | - | `src/views/pc/homeSet/components/footerSet.vue#L517` |
| `pc__homeSet__c003__updateFooterSetting` | 保存 | `POST /admin/infoApp/web/updateFootSetting` | `8902c626d4efb83ebabd94caad0e6a6a904cbb4b3abf495de119a705bb254009` | if (!this.loaded) return this.$message.warning('配置还没加载成功，请先点「重新加载」') ; if (this.saving) return | `src/views/pc/homeSet/components/footerSet.vue#L552` |
| `pc__homeSet__c004__getGlobalSetting` | 重新加载 | `GET /admin/infoApp/web/globalSetting` | `660e636306945151efa5e5fd9e2f9eaef6157e7f3358288598604bb0f79718aa` | - | `src/views/pc/homeSet/components/globalSet.vue#L735` |
| `pc__homeSet__c005__updateGlobalSetting` | 保存 | `POST /admin/infoApp/web/updateGlobalSetting` | `c9300a3fc747bb2ec83e7e397526338d06c031e2f2ac91855ce552808c5efe9f` | if (this.widthError) return this.$message.warning(this.widthError) | `src/views/pc/homeSet/components/globalSet.vue#L863` |
| `pc__homeSet__c006__getHeadSetting` | getHeadSetting | `GET /admin/infoApp/web/headSetting` | `6123ba87af20afa04a95676c0901725aed81b12b8f395f4f2908e8ca6589e6ae` | - | `src/views/pc/homeSet/components/headSet.vue#L534` |
| `pc__homeSet__c007__getGlobalSetting` | getThemeWidth | `GET /admin/infoApp/web/globalSetting` | `660e636306945151efa5e5fd9e2f9eaef6157e7f3358288598604bb0f79718aa` | - | `src/views/pc/homeSet/components/headSet.vue#L598` |
| `pc__homeSet__c008__updateHeadSetting` | 保存 | `POST /admin/infoApp/web/updateHeadSetting` | `d0170657f8137e34eee25fe98c0cb439d17656e18a24f3b495fd0365b3d58266` | - | `src/views/pc/homeSet/components/headSet.vue#L685` |
| `pc__homeSet__c009__getModulesList` | fetchModulesList | `GET /admin/infoApp/web/getModules` | `d3af7c7cc597832cf157130404b95f43f37a383c8b79e74fa1e8a0e36f1a8873` | - | `src/views/pc/homeSet/components/homeTempSet.vue#L308` |
| `pc__homeSet__c010__updateModuleStatus` | {{ row.online ? "下线" : "上线" }} | `POST /admin/infoApp/web/updateModuleStatus` | `8ff79aa568249a9f72f4da35fcd613137d8cf8b018eefdc958347bbd9602d750` | - | `src/views/pc/homeSet/components/homeTempSet.vue#L355` |
| `pc__homeSet__c011__deleteModule` | 删除 | `POST /admin/infoApp/web/deleteModule` | `87e5dc46ed77be5e88bbe957044b209cb5179973af2745e9816674a9da711e7a` | - | `src/views/pc/homeSet/components/homeTempSet.vue#L365` |
| `pc__homeSet__c012__addModule` | 保存 | `POST /admin/infoApp/web/addModule` | `a5237779a80f756fc64f2cb2041aaf45b56c17c1bd39d64d1cb6b24c72d2599b` | else of if (this.moduleObj.id) ; if (params.showType === 5 && !(/^(?:[1-9](?:\.\d)?\|10(?:\.0)?)$/).test(params.settings?.slidesPerView \|\| '')) { ; if (params.showType === 5 && !(/^(?:[1-9](?:\.\d)?\|1[0-9](?:\.\... | `src/views/pc/homeSet/components/moduleUpdate.vue#L221` |
| `pc__homeSet__c013__updateModule` | 保存 | `POST /admin/infoApp/web/updateModule` | `46d9c09a5a393b59d0e13405478f3c7b63513eebf8d2457ec5fda310d4879f9d` | if (this.moduleObj.id) ; if (params.showType === 5 && !(/^(?:[1-9](?:\.\d)?\|10(?:\.0)?)$/).test(params.settings?.slidesPerView \|\| '')) { ; if (params.showType === 5 && !(/^(?:[1-9](?:\.\d)?\|1[0-9](?:\.\... | `src/views/pc/homeSet/components/moduleUpdate.vue#L221` |
| `pc__homeSet__c014__domainSites` | getWebSites | `GET /admin/infoApp/web/domainSites` | `d9e8994555e5cb9a21802278c0672108deefedd6393f91b6cbf21aadecd7475a` | - | `src/views/pc/homeSet/homeSet.vue#L209-L211` |
| `pc__homeSet__c015__getGoods` | 购买SSL证书 | `GET /admin/pay/goodsList` | `59b036e941bf068ef81f153753627c34fe9e4fd5aa0418f16b4d6bd6fec91c3b` | if (!item.id) return; | `src/views/pc/homeSet/homeSet.vue#L306` |
| `pc__homeSet__c016__getGoods` | 域名续费 | `GET /admin/pay/goodsList` | `59b036e941bf068ef81f153753627c34fe9e4fd5aa0418f16b4d6bd6fec91c3b` | if (!item.id) return | `src/views/pc/homeSet/homeSet.vue#L345` |
| `pc__homeSet__c017__createOrder` | 立即支付 | `POST /admin/pay/create` | `3ab3bebbf2095bc7d468aa8057310ac77387dc28b60df4ceb6c6cb2ac6ebeab3` | if (invoice.errno !== 0) return this.$message.warning(invoice.errmsg) | `src/views/pc/homeSet/homeSet.vue#L389` |
| `pc__homeSet__c018__aliPrePay` | 立即支付 | `POST /admin/pay/ali-prePay` | `7cb2d666b23e2ea59205bdd5bc2d96fd3654b0b3d3a658fbc09c82226e5a2098` | if (invoice.errno !== 0) return this.$message.warning(invoice.errmsg) ; if (res.errno === 0) | `src/views/pc/homeSet/homeSet.vue#L392` |
| `pc__homeSet__c019__createOrder` | 立即支付 | `POST /admin/pay/create` | `3ab3bebbf2095bc7d468aa8057310ac77387dc28b60df4ceb6c6cb2ac6ebeab3` | if (invoice.errno !== 0) return this.$message.warning(invoice.errmsg); | `src/views/pc/homeSet/homeSet.vue#L425` |
| `pc__homeSet__c020__aliPrePay` | 立即支付 | `POST /admin/pay/ali-prePay` | `7cb2d666b23e2ea59205bdd5bc2d96fd3654b0b3d3a658fbc09c82226e5a2098` | if (invoice.errno !== 0) return this.$message.warning(invoice.errmsg); ; if (res.errno === 0) | `src/views/pc/homeSet/homeSet.vue#L431` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `pc__homeSet__c002__getGlobalSetting` | `data.themeColor` | `themeColor` | 是 | - | `src/views/pc/homeSet/components/footerSet.vue#L519` |
| `pc__homeSet__c002__getGlobalSetting` | `data.themeWidth` | `themeWidth` | 是 | - | `src/views/pc/homeSet/components/footerSet.vue#L520` |
| `pc__homeSet__c007__getGlobalSetting` | `data.themeWidth` | `themeWidth` | 是 | - | `src/views/pc/homeSet/components/headSet.vue#L600` |
| `pc__homeSet__c007__getGlobalSetting` | `data.themeWidth` | `themeWidth` | 是 | - | `src/views/pc/homeSet/components/headSet.vue#L601` |
| `pc__homeSet__c017__createOrder` | `data.orderSn` | `orderSn` | 是 | - | `src/views/pc/homeSet/homeSet.vue#L392` |
| `pc__homeSet__c019__createOrder` | `data.orderSn` | `orderSn` | 是 | - | `src/views/pc/homeSet/homeSet.vue#L429` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__cropperPic__cropperPic`（`src/components/cropperPic/cropperPic.vue`，确定性：`confirmed`）
  - `comp__components__util__sortOrderUpdate`（`src/components/util/sortOrderUpdate.vue`，确定性：`conditional`）
  - `comp__components__util__RichTextDrawer`（`src/components/util/RichTextDrawer.vue`，确定性：`confirmed`）
  - `comp__components__invoiceFile__invoiceInfo`（`src/components/invoiceFile/invoiceInfo.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `pc__articleCategories`（参数：siteId，`src/views/pc/homeSet/components/globalSet.vue#L1019-L1022`）
  - `push` → `pc__navBarList`（参数：siteId，`src/views/pc/homeSet/components/headSet.vue#L526-L531`）

## 七、副作用与异常边界

- **[storage_write]** `localStorage:xhyHomeSetActiveTabName`：切换到某个配置 Tab 时 onTabEntered 用 localStorage.setItem 记住该 Tab，下次进入本页由 created 读回（第 174 行）恢复上次位置。（`src/views/pc/homeSet/homeSet.vue#L244-L245`, `src/views/pc/homeSet/homeSet.vue#L173-L176`）
- **[file_upload_cos]** `src/api/cos.js#cosUploadFileObj`：全局/顶部/底部三个配置 tab 的所有图片上传（logo、页面背景图、标题背景图、顶栏背景图、悬浮入口图、四类二维码）都经 cosUploadFileObj 传到 COS，typeName='pc'、type='home'；仅 footerSet 的视频号/抖音号二维码在非 svg 时先传 tmp 目录再裁剪，logo 与顶栏背景图直传正式目录（允许跳过裁剪后仍可引用；headSet 的 tmp 判定分支无模板绑定、不可达）。（`src/views/pc/homeSet/components/globalSet.vue#L937-L945`, `src/views/pc/homeSet/components/headSet.vue#L700-L713`, `src/views/pc/homeSet/components/footerSet.vue#L639-L651`, `src/api/cos.js#L39`）
- **[external_link]** `http://tencent.xiehuiyi.com?siteId=<站点ID>`：「网站预览」通过 openWin 新窗口打开该站点官网（本地/测试域名时改为 http://pcweb.zhipingtech.net?siteId=<站点ID>），用于核对保存后的真实前台效果。（`src/views/pc/homeSet/homeSet.vue#L449-L463`）
- **[external_link]** `支付宝收银台（隐藏表单 form.submit）`：SSL 证书与域名续费下单后，把 aliPrePay 返回的支付表单 HTML 注入页面底部隐藏容器，nextTick 里取 form 并 submit() 跳转支付宝；取不到 form 时 console.error('Form not found!')。（`src/views/pc/homeSet/homeSet.vue#L104-L106`, `src/views/pc/homeSet/homeSet.vue#L396-L403`, `src/views/pc/homeSet/homeSet.vue#L435-L442`）
- **[shared_component_open]** `comp__components__cropperPic__cropperPic`：上传 logo（非 svg）、顶栏背景图、视频号/抖音号二维码后打开裁剪框；确认裁剪回写 optSnapshot 地址，headSet 还支持「不裁剪，直接使用」沿用原地址。（`src/views/pc/homeSet/components/headSet.vue#L283-L284`, `src/views/pc/homeSet/components/footerSet.vue#L267-L268`, `src/views/pc/homeSet/components/headSet.vue#L750-L800`）
- **[shared_component_open]** `comp__components__util__sortOrderUpdate`：首页模块表格「序号」列挂载排序组件，按 api="updateWebSort" 调排序接口，成功后 changeSortOrder 事件驱动父组件刷新列表。（`src/views/pc/homeSet/components/homeTempSet.vue#L27-L34`, `src/components/util/sortOrderUpdate.vue#L118-L136`）
- **[shared_component_open]** `comp__components__util__RichTextDrawer`：底部配置在 botType === 5（自定义样式）时通过 RichTextDrawer 抽屉编辑「自定义底部内容」，confirm 后写回 customerContent，保存时再转 COS 地址。（`src/views/pc/homeSet/components/footerSet.vue#L73-L81`, `src/views/pc/homeSet/components/footerSet.vue#L248-L256`, `src/views/pc/homeSet/components/footerSet.vue#L674-L686`）
- **[shared_component_open]** `comp__components__invoiceFile__invoiceInfo`：SSL 证书购买与域名续费两个弹窗内各挂一份发票信息组件，下单前调用其 getInvoiceInfo() 校验并取回发票字段（需要发票时单位名称 / 接收邮箱 / 税号缺一即返回 errno:-1 中止下单）。（`src/views/pc/homeSet/homeSet.vue#L52`, `src/views/pc/homeSet/homeSet.vue#L97`, `src/views/pc/homeSet/homeSet.vue#L384-L386`, `src/views/pc/homeSet/homeSet.vue#L420-L422`, `src/components/invoiceFile/invoiceInfo.vue#L108-L116`）
- **[route_navigation]** `/pc/articleCategories`：全局配置「配置文章栏目 →」goArticleColumn 用 $router.push 跳到 pc__articleCategories，query 带当前 siteId。（`src/views/pc/homeSet/components/globalSet.vue#L1018-L1023`）
- **[route_navigation]** `/pc/navBarList`：顶部配置「管理导航菜单 →」goNavBarList 用 $router.push 跳到 pc__navBarList，query 带当前 siteId。（`src/views/pc/homeSet/components/headSet.vue#L525-L532`）
- **[api_mutation]** `/admin/infoApp/web/updateGlobalSetting, /admin/infoApp/web/updateHeadSetting, /admin/infoApp/web/updateFootSetting, /admin/infoApp/web/updateModuleStatus, /admin/infoApp/web/deleteModule, /admin/infoApp/web/addModule, /admin/infoApp/web/updateModule, /admin/infoApp/web/move`：本页的写操作集合：三份站点配置的保存、模块上线/下线、模块删除、模块新增与编辑、模块排序号调整（共享组件 sort-order-update 经 src/api/sortOrder.js#updateWebSort 发 POST /admin/infoApp/web/move）；全部在用户显式点击保存/确认后发起。（`src/views/pc/homeSet/components/globalSet.vue#L863`, `src/views/pc/homeSet/components/headSet.vue#L685`, `src/views/pc/homeSet/components/footerSet.vue#L552`, `src/views/pc/homeSet/components/homeTempSet.vue#L355`, `src/views/pc/homeSet/components/homeTempSet.vue#L365`, `src/views/pc/homeSet/components/moduleUpdate.vue#L221`）
- **[other]** `window scroll / resize / beforeunload 监听`：global-set、head-set、footer-set 三个子组件在 mounted 注册滚动（capture）与 resize 监听把预览切成 fixed 吸顶（其中只有 global-set 用 requestAnimationFrame 合帧，head-set / footer-set 在滚动回调里直接调 syncPreviewFloat），并在有未保存修改时用 beforeunload 拦截关闭/刷新；beforeDestroy 中统一移除，避免多站点多组件重复累积。（`src/views/pc/homeSet/components/globalSet.vue#L619-L646`, `src/views/pc/homeSet/components/headSet.vue#L401-L421`, `src/views/pc/homeSet/components/footerSet.vue#L385-L405`）

- **边界/异常**：/admin/infoApp/web/domainSites 返回 errno !== 0 → getWebSites 只 $message.warning(res.errmsg) 后 resolve()，webList 保持空数组：外层没有站点 Tab，四个配置子组件都不会挂载，也不会发任何配置请求；created 仍会继续执行 handleSiteItem（因 siteId 为空、query 无 id 而直接返回）与 _prevSiteId 赋值。（`src/views/pc/homeSet/homeSet.vue#L207-L222`, `src/views/pc/homeSet/homeSet.vue#L173-L181`）
- **边界/异常**：顶部配置接口 /admin/infoApp/web/headSetting 返回 errno !== 0（或请求异常） → getHeadSetting 只 $message.warning(res.errmsg) 后 return（请求异常时连 catch 都没有，Promise 未捕获，同样不会置 loaded）；headSetting 保持 data() 默认值，而 el-form 没有 v-if="loaded" 保护、保存按钮 :disabled="loaded && !isDirty" 在 loaded=false 时反而为可点，savehead 里也没有 !loaded 复核——此时点「保存」会用默认值提交 updateHeadSetting，与全局配置/底部配置的 loadError 拦截策略不一致。（`src/views/pc/homeSet/components/headSet.vue#L533-L546`, `src/views/pc/homeSet/components/headSet.vue#L266-L273`, `src/views/pc/homeSet/components/headSet.vue#L669-L685`）
- **边界/异常**：全局配置或底部配置加载失败（errno !== 0、网络异常，或页脚自定义富文本下载失败） → 只渲染 el-alert（v-if="loadError"）与「重新加载」按钮，表单与保存条因 v-if="loaded" 全部不渲染；saveGlobal / savefooter 内还有 if (!loaded) 兜底再拦截一次，避免用默认值覆盖站点配置。页脚的富文本下载失败还会给出专门文案「自定义底部内容拉取失败，请点「重新加载」」。（`src/views/pc/homeSet/components/globalSet.vue#L8-L14`, `src/views/pc/homeSet/components/globalSet.vue#L728-L757`, `src/views/pc/homeSet/components/globalSet.vue#L839-L843`, `src/views/pc/homeSet/components/footerSet.vue#L8-L14`, `src/views/pc/homeSet/components/footerSet.vue#L488-L495`, `src/views/pc/homeSet/components/footerSet.vue#L529-L532`）
- **边界/异常**：保存全局配置时内容区宽度非法（不是 60~100 百分比，也不是 600~999 或 1200~3000 像素，含 1000~1199 区间） → widthError 计算属性给出对应文案，saveGlobal 在发请求前 warning 并返回，updateGlobalSetting 不会被调用；加载时遇到库里存了官网不认的宽度还会把“原设置值 X 不在官网可识别范围…”提示在表单下方并把值同步为 1200。（`src/views/pc/homeSet/components/globalSet.vue#L669-L680`, `src/views/pc/homeSet/components/globalSet.vue#L843`, `src/views/pc/homeSet/components/globalSet.vue#L786-L800`, `src/views/pc/homeSet/components/globalSet.vue#L112-L114`）
- **边界/异常**：首页模块列表接口 /admin/infoApp/web/getModules 返回 errno !== 0 或抛异常 → fetchModulesList 在接口 errno !== 0 时提示 errmsg（抛异常时静默 catch）后返回 null，getList 中的 if (!list) return 提前结束，tableLoading 不会复位为 false——表格会一直停留在 loading 遮罩状态，只能通过重新进入页面或再次触发刷新恢复。（`src/views/pc/homeSet/components/homeTempSet.vue#L266-L288`, `src/views/pc/homeSet/components/homeTempSet.vue#L306-L317`）
- **边界/异常**：「模块上下间距」手工输入超过 100 → 模板注释称官网对 verticalSpacing 没有上限、所以没有设 :max，但 @change 的 handleModuleSpacingChange 仍用 Math.max(0, Math.min(100, Number(value))) || 0 把值夹到 0~100（与注释口径不一致，实际会被回写为 100）。（`src/views/pc/homeSet/components/globalSet.vue#L117-L126`, `src/views/pc/homeSet/components/globalSet.vue#L915-L917`）
- **边界/异常**：下单前发票信息不完整（勾选需要发票，但单位名称 / 接收邮箱 / 税号任一为空） → invoice-info 的 getInvoiceInfo() 返回 {errno: -1, errmsg}，purchaseSSL / purchaseDomain 直接 $message.warning(invoice.errmsg) 并中止，createOrder 不会被调用；不需要发票时返回 {errno: 0, invoiceInfo: {needInvoice: false}} 继续下单。（`src/components/invoiceFile/invoiceInfo.vue#L108-L116`, `src/views/pc/homeSet/homeSet.vue#L384-L386`, `src/views/pc/homeSet/homeSet.vue#L420-L422`）
- **边界/异常**：aliPrePay 返回的表单 HTML 里取不到 form 节点 → 不跳转支付宝，仅在控制台输出 console.error('Form not found!')，页面停留原处（loading 已复位）。（`src/views/pc/homeSet/homeSet.vue#L396-L403`, `src/views/pc/homeSet/homeSet.vue#L435-L442`）
- **边界/异常**：切换站点 Tab 或配置 Tab 时当前站点/Tab 存在未保存修改，且用户在确认框点「留在本页」 → 取消后把选中值还原：切 Tab 时 activeName = prev（回到原配置 Tab），切站点时 siteId = prev（回到原站点）；未保存内容不丢，也不发任何请求。（`src/views/pc/homeSet/homeSet.vue#L227-L239`, `src/views/pc/homeSet/homeSet.vue#L285-L296`）
- **边界/异常**：首屏渲染时站点 Tab 与四个配置 tab-pane 都没有声明 lazy → 按 Element UI el-tabs 默认（lazy=false）所有 tab-pane 内容都会渲染：协会下有 N 个站点时，首屏会创建 4N 个配置子组件，并各发一次加载请求（每个站点约 6 个请求），站点越多首屏请求量越大。（`src/views/pc/homeSet/homeSet.vue#L5-L26`, `src/views/pc/homeSet/components/globalSet.vue#L615-L617`, `src/views/pc/homeSet/components/headSet.vue#L396-L399`, `src/views/pc/homeSet/components/homeTempSet.vue#L261-L263`, `src/views/pc/homeSet/components/footerSet.vue#L380-L383`）

## 八、待核实项与不确定性

- **[slice_truncated]**（`refId=pc__homeSet__d_slice_truncated`）：本页 sliceTruncated = true：globalSet.vue、headSet.vue、logoPreview.vue、homeTempSet.vue、footerSet.vue、footerPreview.vue 的脱敏切片只保留关键证据窗口（含 [SLICE_TRUNCATED] 省略段）。已按 playbook 第 2 节 Step C 直接分段读取原始 .vue 核实行号、条件表达式与调用顺序；18 条 callId 仍全部按源码真实发起位置落入 lifecycleInit / userFlows，未借该诊断豁免任何 callId。（`src/views/pc/homeSet/components/globalSet.vue#L1`, `src/views/pc/homeSet/components/headSet.vue#L1`, `src/views/pc/homeSet/components/footerSet.vue#L1`, `src/views/pc/homeSet/components/homeTempSet.vue#L1`）
- **[conditional_shared_component]**（`refId=None`）：cropper-pic、RichTextDrawer、invoice-info、sort-order-update 四个共享组件的内部实现未展开在本页契约里：本页只描述它们的挂载条件、回调与外部可见结果（裁剪确认后回写地址、抽屉确认后回写富文本、发票校验结果、排序成功后刷新列表），其内部 UI 细节不属本页范围。（`src/views/pc/homeSet/components/headSet.vue#L283-L284`, `src/views/pc/homeSet/components/footerSet.vue#L248-L256`, `src/views/pc/homeSet/homeSet.vue#L52`, `src/views/pc/homeSet/components/homeTempSet.vue#L29-L32`）
- **[runtime_dependent]**（`refId=None`）：COS 上传返回的图片地址、支付宝 aliPrePay 返回的支付表单 HTML、fullTask.getHtmlStr / setCosUrl 的富文本转换结果都依赖外部服务，静态源码无法确定具体返回值，本页只描述调用链与成功/失败分支。（`src/views/pc/homeSet/components/globalSet.vue#L937-L945`, `src/views/pc/homeSet/homeSet.vue#L389-L403`, `src/views/pc/homeSet/components/footerSet.vue#L488-L496`）
