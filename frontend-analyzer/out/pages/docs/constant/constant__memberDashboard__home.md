# `/memberDashboard/home` — 会员看板 > 首页

- **`pageId`**：`constant__memberDashboard__home` · **菜单域**：`constant` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/memberDashboard/home.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`, `FE-CACHE-01`
- **源码证据**：`src/router/index.js#L68-L76`

## 一、页面概览

「会员看板/首页」（/memberDashboard/home）是协会大屏会员看板的默认子页：属于 constantRouterMap 静态路由，父级 /memberDashboard 与自身都静态声明 meta.hidden: true，因此左侧导航不展示，但登录后可直接访问。页面自身没有 created / mounted 请求，首屏由父级布局 /memberDashboard（index.vue）先并发拉取 /admin/dashboard/config 与会员总览，随后才挂载本页的 7 个图表插槽、会员统计块 metrics-block 与区域分布地图 region-map；region-map 在未配置默认区域时补拉 /admin/dashboard/config，并经 /admin/dashboard/memberRegionStat 取各省会员数渲染 ECharts，点击地市或台湾会跳到 /memberDashboard/memberList 会员列表。右下角「编辑」图标调用 toggleEdit 进入编辑模式后，可拖拽排序插槽、替换格子组件（「可配置分析」会调 /admin/stat/fields 拉自定义统计字段）、设置会员统计口径与地图默认区域（省份下拉来自 /admin/region/regionList），点「保存」经 /admin/chamberConfig/updateGlobalConfig 落库后退出编辑并刷新总览。

## 二、四层权限与入口约束

- **访问入口**：左侧导航不提供入口：/memberDashboard 与 home / memberList 都在 constantRouterMap 中静态声明 meta.hidden: true，navbar 过滤后整组不渲染。实际入口为：① 访问 /memberDashboard 被 redirect 到 /memberDashboard/home；② 在区域分布地图点击地市/台湾跳到会员列表页后，点「返回」push 回本页；③ 登录后直接在地址栏输入 /memberDashboard/home。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`False`（路径：`None`） · 静态隐藏：`True`
- 本路由属于 constantRouterMap（src/router/index.js#L19 声明、src/router/index.js#L276-L283 创建 Router 时一次性静态注册），不参与 permission.js getAddRoute 按后端 res.path 重算子路由 meta.hidden 的逻辑（该逻辑只作用于 asyncRouterMap，src/permission.js#L31-L53）
- 本路由 meta.hidden 恒为 true，父级 /memberDashboard 也声明 meta.hidden: true（src/router/index.js#L58-L76），navbar 的 displayedRoutes 先按 !item.meta.hidden 过滤父级、再按 !child.meta.hidden 过滤子项（src/components/navbar/index.vue#L55-L58），visibleMenuEntries 同样在 parent.meta?.hidden 时跳过整组（src/utils/commonMenu.js#L75-L89），因此左侧导航不展示本页——隐藏来源是路由表静态声明
- 本路由不属于后端菜单路径控制（route.controlledByBackendMenuPath=false、无 meta.adminPerm、不在硬编码隐藏名单内），左侧菜单显隐不随后端菜单接口返回结果变化

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- requiresLogin=true 且 isWhiteList=false：本路由不在 whiteList（['/printf','/certAutoForNode','/member-view-iframe','/audit-user-iframe','/subFormList']，src/permission.js#L135）内，缺少 shId / adminId / Authorization 时 beforeEach 重定向至 /login（src/permission.js#L160-L168）
- 登录后 loadChamberRoutes 把动态路由全量 addRoutes 注册（src/permission.js#L100-L117），beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截（src/permission.js#L170-L178）；本路由无 meta.adminPerm、也不在 proRouter 裁剪名单内，后端菜单路径只影响左侧菜单显隐，不影响已登录用户直达本页 URL

### 2.3 页内控件门控（`uiElementGuards`）
- 编辑模式整体由 v-if="editMode" 切换：成立时渲染 draggable 九格列表，否则渲染固定 9 个 grid-cell（src/views/memberDashboard/home.vue#L4、#L58）
- 底部「保存」「取消」按钮只在 v-if="editMode" 成立时出现（src/views/memberDashboard/home.vue#L107-L110）
- 会员统计块 metrics-block 仅在 v-if="layout.moduleVisible.metrics" 为真时渲染（src/views/memberDashboard/home.vue#L21-L23、#L65-L67）；区域分布地图 region-map 仅在 v-if="layout.moduleVisible.regionMap" 为真时渲染（src/views/memberDashboard/home.vue#L33-L35、#L85-L87），moduleVisible 由父级布局按 dashboardConfig.modules 置 false（src/views/memberDashboard/index.vue#L157-L169）
- 非编辑模式的 7 个图表插槽逐个受 v-if="slotVisible(N)"（N=0..6）控制：type==='default' 的插槽返回 layout.moduleVisible[slot.componentKey] !== false，type==='custom' 的插槽返回 !!slot.customConfig?.fieldId（src/views/memberDashboard/home.vue#L60-L102、#L530-L537）
- 格子右上角设置图标只在编辑模式出现：会员统计格 @click="openMetricsSettings"（v-if="item.type === 'metrics'"）、地图格 @click="openRegionSettings"（v-else-if="item.type === 'map'"）、普通插槽格 @click="openReplaceModal(getSlotIndex(idx))"（v-else）（src/views/memberDashboard/home.vue#L11-L44）
- 「会员统计设置」弹窗的会员类型卡片按协会会员类型裁剪：全部会员卡仅在 $isMixedMemberType() 成立时加入，只显示单位会员卡需 $allowMemberType(2)，只显示个人会员卡需 $allowMemberType(1)；选中项的 active 类与对勾 v-if="dashboardSettings.memberTypeShow === opt.value" 同步（src/views/memberDashboard/home.vue#L122-L139、#L433-L446）
- 「地图默认区域设置」弹窗内「选择省份」区块仅在 v-if="dashboardSettings.regionShowType === 1" 成立时出现，选「全国」时隐藏（src/views/memberDashboard/home.vue#L157-L197）
- 「替换组件」弹窗宽度按 replaceChoice 动态计算：'custom' → 520px、以 'default:' 开头 → 480px、其余 → 400px；「组件设置」面板 v-if="replaceChoice.startsWith('default:')"，「可配置分析设置」面板 v-if="replaceChoice === 'custom'"（src/views/memberDashboard/home.vue#L204-L247）
- 地图「返回上级」按钮仅在 v-if="code" 成立（已下钻到某个省，或协会配置了默认区域、init 直接把 code 置为该 regionCode）时渲染（src/views/memberDashboard/components/RegionMap.vue#L3-L5）；RegionMap 根节点 v-if="visible" 由父级固定传 :visible="true"（src/views/memberDashboard/home.vue#L34）
- metrics-block 根节点 v-if="visible" 成立后按 memberTypeShow === 3（会员总数 + 单位/个人）/ === 1（只显示单位会员）/ === 2（只显示个人会员）三支渲染（src/views/memberDashboard/components/MetricsBlock.vue#L1-L34）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 5 条 xhy-api 后端接口契约（GET /admin/region/regionList、GET /admin/dashboard/config、GET /admin/dashboard/memberRegionStat、GET /admin/stat/fields、POST /admin/chamberConfig/updateGlobalConfig），其 authLevelsObserved 均为 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager，需携带 Bearer Token 身份校验；全局 Axios 封装另自动注入 shId / branchId 公共参数并附加 MD5 签名。

## 三、首屏初始化序列

1. **[watch_immediate]** 条件：无条件（父级布局 /memberDashboard 的 initData() 拉完 /admin/dashboard/config 与会员总览并置 loading=false 后，router-view 才挂载本页，因此本 watcher 首触发时 layout.dashboardConfig 已有值或已被置空） → 本页 watch['layout.dashboardConfig'] 带 immediate: true，创建即执行 handler(config)：当 config?.regionCode !== undefined 成立时，把 moduleConfig.regionMap 合并为 { ...原值, regionCode: config.regionCode }，供 <region-map :config="moduleConfig.regionMap"> 使用；本步不发起任何请求。；结果：协会已配置默认区域时，region-map 首屏直接用该 regionCode 渲染、不再请求 /admin/dashboard/config；未配置（regionCode 为 undefined / null / ''）时 regionCode 保持为空，进入下一步 init 的 else 分支。 （证据：`src/views/memberDashboard/home.vue#L490-L497`, `src/views/memberDashboard/index.vue#L45-L49`, `src/views/memberDashboard/index.vue#L138-L156`, `src/views/memberDashboard/home.vue#L33-L35`）
2. **[mounted]** 条件：无条件（region-map 子组件 mounted 后经 $nextTick 调用 init；init 内 if (this.config && this.config.regionCode !== undefined && this.config.regionCode !== null && this.config.regionCode !== '') 不成立时走 else 分支发请求） → RegionMap.init 判断 config.regionCode 三态：为空则 await getDashboardConfig(this.apiParams)（GET /admin/dashboard/config，apiParams = { shId: this.$getShId() }）后取 data.regionCode 赋给 this.code，异常时 catch 置 code=''；不为空则直接 this.code = String(config.regionCode)。随后 window.addEventListener('message', this.handleMessage)（该 handler 收到 { type: 'update' } 时按 event.data.data?.code ?? 当前 code 重绘）、window.postMessage({ type: 'inited', data: undefined })，并 await this.createEcharts({ code: this.code })。（覆盖 `callId`: constant__memberDashboard__home__c002__getDashboardConfig）；结果：确定地图初始视角的区域码 code，并向当前 window 发出 inited 消息（postMessage 未指定 targetOrigin/parent，监听方是组件自身 handleMessage）；config 已有 regionCode 的协会此步不发包。 （证据：`src/views/memberDashboard/components/RegionMap.vue#L61-L65`, `src/views/memberDashboard/components/RegionMap.vue#L87-L102`, `src/views/memberDashboard/index.vue#L81-L83`）
3. **[mounted]** 条件：无条件（与上一步同一 mounted 异步链，init 内 await this.createEcharts 串行执行） → createEcharts({ code }) 先 await this.getGis(code)：code 非空时 fetch 外部城市 GeoJSON（https://goviewpro.goviewlink.com/cloudStorageStatic/19015/100000_full_city.json，成功后缓存到 this.cityAllList，失败返回 null）；code 为空或取不到 features 时回退内置 echarts china.json。取得 mapList 后 echarts.registerMap、echarts.init(this.$refs.mapRef, 'dark')，再 await this.getDataList(code, mapList) 即 GET /admin/dashboard/memberRegionStat（参数 { ...apiParams, regionCode: code }），把返回数据按名称聚合后与地图 feature 名称匹配生成 series.data，最后 chart.setOption 渲染并绑定 resize 观察与点击下钻。（覆盖 `callId`: constant__memberDashboard__home__c003__getMemberRegionStat）；结果：渲染会员区域分布地图，各省标注会员数；getDataList 内部 catch 返回 [] 时以空数据渲染，createEcharts 的 catch 在 chart 实例已存在时清空并重绘全国空图（同时 console.error 记录），页面不弹错误提示。 （证据：`src/views/memberDashboard/components/RegionMap.vue#L109-L163`, `src/views/memberDashboard/components/RegionMap.vue#L224-L263`, `src/views/memberDashboard/components/RegionMap.vue#L346-L363`）

## 四、用户核心交互流

### 进入/退出看板编辑模式（`flow_enter_edit_mode`）
- **触发入口**：`右下角悬浮「编辑」齿轮图标` / `父级布局 @click="handleEditClick" → this.$refs.dashboardContent.toggleEdit()`（`src/views/memberDashboard/index.vue#L14-L19`, `src/views/memberDashboard/index.vue#L124-L129`）
- **前置条件**：仅会员看板首页出现：入口 div 受 v-if="!isFull" 与 v-if="isHomeRoute"（this.$route.name === 'memberDashboardHome'）双重控制；父级布局 initData() 已完成，layout.dashboardConfig 可读
  1. 条件：无条件（toggleEdit 首行判断 if (this.editMode) 成立时改走 cancelEdit） → toggleEdit 取 layout.dashboardConfig.layoutSlots，长度不等于 7 时用 DEFAULT_SLOT_KEYS（['branchMember','memberAge','membershipFee','jobStat','industry','policy','gender']）生成 7 条默认插槽；逐条浅拷贝到 this.layoutSlots；用 memberTypeOptions 的允许值校正 memberTypeShow（不在允许集合内时取 allowedShow[0] ?? 3）；把 dashboardSettings 重置为 { memberTypeShow, regionCode: dashboardConfig.regionCode != null ? String(...) : '', regionShowType: dashboardConfig.regionCode ? 1 : '' }；最后 editMode = true。 → 结果：进入编辑模式：出现 9 格可拖拽列表（metrics 固定在下标 1、map 固定在下标 5）与各格设置图标，底部出现「保存」「取消」。再次点击编辑图标会走 cancelEdit 退出。 （`src/views/memberDashboard/home.vue#L500-L525`, `src/views/memberDashboard/home.vue#L322-L322`, `src/views/memberDashboard/home.vue#L433-L446`）

### 拖拽调整看板插槽顺序（`flow_drag_sort_slots`）
- **触发入口**：`格子左上角拖拽手柄（el-icon-rank）` / `draggable v-model="draggableGridList" :options="{ handle: '.slot-handle', animation: 150, filter: '.no-drag' }"`（`src/views/memberDashboard/home.vue#L5-L11`, `src/views/memberDashboard/home.vue#L43-L43`）
- **前置条件**：处于编辑模式（draggable 位于 v-if="editMode" 分支内）；metrics 与 map 两格带 .no-drag，不参与拖拽
  1. 条件：无条件 → 拖拽结束后 vuedraggable 触发 draggableGridList 的 setter：先 val.filter(x => x && x.type !== 'map' && x.type !== 'metrics') 剔除两个固定块占位，仅当剩余数量 === 7 时整体写回 this.layoutSlots，否则丢弃本次拖拽结果。 → 结果：插槽顺序只更新到本页内存 layoutSlots，需再点「保存」才写回 /admin/chamberConfig/updateGlobalConfig。 （`src/views/memberDashboard/home.vue#L459-L471`）

### 配置会员统计口径（全部/仅单位/仅个人）（`flow_metrics_settings`）
- **触发入口**：`会员统计格右上角设置图标 →「会员统计设置」弹窗` / `@click="openMetricsSettings"`（`src/views/memberDashboard/home.vue#L18-L20`）
- **前置条件**：处于编辑模式（设置图标位于 v-if="editMode" 分支内）；该格子 item.type === 'metrics'
  1. 条件：无条件 → openMetricsSettings 先用 layout.dashboardConfig?.memberTypeShow ?? 3 覆盖 dashboardSettings.memberTypeShow，再置 metricsSettingsVisible = true 打开弹窗（:modal="false"、:close-on-click-modal="false"）。 → 结果：弹窗按 memberTypeOptions 渲染会员类型卡片，当前口径卡片高亮并显示对勾。 （`src/views/memberDashboard/home.vue#L638-L644`, `src/views/memberDashboard/home.vue#L112-L145`）
  2. 条件：无条件 → 点击某张会员类型卡片，直接执行 dashboardSettings.memberTypeShow = opt.value（值域 3 全部会员 / 1 只显示单位会员 / 2 只显示个人会员），不请求后端。 → 结果：active 高亮与对勾随之切换；编辑模式下 effectiveMemberTypeShow 直接取 dashboardSettings.memberTypeShow，因此 metrics-block 立即切换展示口径。 （`src/views/memberDashboard/home.vue#L122-L139`, `src/views/memberDashboard/home.vue#L452-L458`）
  3. 条件：无条件 → 点「确定」调用 confirmMetricsSettings，仅把 metricsSettingsVisible 置 false，关闭弹窗，不落库。 → 结果：统计口径暂存于 dashboardSettings，需再点「保存」才随 dashboardConfig.memberTypeShow 写后端。 （`src/views/memberDashboard/home.vue#L143-L143`, `src/views/memberDashboard/home.vue#L645-L647`, `src/views/memberDashboard/home.vue#L685-L697`）

### 配置地图默认区域（全国/指定省）（`flow_region_settings`）
- **触发入口**：`地图格右上角设置图标 →「地图默认区域设置」弹窗` / `@click="openRegionSettings"`（`src/views/memberDashboard/home.vue#L30-L32`）
- **前置条件**：处于编辑模式；该格子 item.type === 'map'
  1. 条件：仅在 Vuex user.regionList 为空时（getRegionListMixin 首行 if (this.$store.state.regionList.length) 不成立）才发请求 → openRegionSettings 先 await this.getRegionListMixin()：Vuex 已有 regionList 时深拷贝复用；为空时经 RequestCacheDecorator(regionList, { cacheTimeSec: 1 }) 请求 GET /admin/region/regionList，res.errno === 0 时 commit('regionList', res.data || []) 回填 Vuex 并返回数组。随后按 dashboardConfig.regionCode 重置 dashboardSettings 并置 regionSettingsVisible = true。（`callId`: constant__memberDashboard__home__c001__regionList） → 结果：省份下拉 el-option 用 regionList 渲染（label=regionName、value=String(regionCode)）；已有缓存时本步不发包。 （`src/views/memberDashboard/home.vue#L648-L656`, `src/common/mixins/requestDataMixins.js#L52-L67`, `src/views/memberDashboard/home.vue#L184-L196`）
  2. 条件：无条件 → 点「全国」卡执行 dashboardSettings.regionShowType = ''（地图默认显示全国范围）；点「显示某个省」卡执行 dashboardSettings.regionShowType = 1，此时才出现「选择省份」区块，下拉 v-model=regionCodeForSelect（getter 把 regionCode 转字符串，setter 写 dashboardSettings.regionCode）。 → 结果：弹窗内选中态与对勾按 regionShowType === '' / === 1 切换，省份下拉仅在指定省模式下可用。 （`src/views/memberDashboard/home.vue#L157-L197`, `src/views/memberDashboard/home.vue#L424-L432`）
  3. 条件：无条件 → 点「确定」调用 confirmRegionSettings：regionCode = dashboardSettings.regionShowType ? (dashboardSettings.regionCode ?? '') : ''，写入 moduleConfig.regionMap 并关闭弹窗。该写入触发 region-map 的 watch['config.regionCode']（val !== undefined && String(val) !== this.code），RegionMap 置 code 后调用（watch 内未 await，属异步发起、依赖 createEcharts 内部 catch 兜底）createEcharts({ code })，重新 getGis + getDataList（GET /admin/dashboard/memberRegionStat 的同一调用点）。（`callId`: constant__memberDashboard__home__c003__getMemberRegionStat） → 结果：地图视角即时切换到指定省或回到全国，并按新区域重拉会员区域统计重绘。 （`src/views/memberDashboard/home.vue#L657-L661`, `src/views/memberDashboard/components/RegionMap.vue#L72-L77`, `src/views/memberDashboard/components/RegionMap.vue#L224-L229`）

### 替换图表插槽组件（默认组件 / 可配置分析）（`flow_replace_slot`）
- **触发入口**：`普通插槽格右上角设置图标 →「替换组件」弹窗` / `@click="openReplaceModal(getSlotIndex(idx))"`（`src/views/memberDashboard/home.vue#L37-L44`）
- **前置条件**：处于编辑模式；该格子是普通插槽格（v-else 分支，item.type 既非 metrics 也非 map）；openReplaceModal 收到的是 getSlotIndex 换算后的插槽序号（列表下标 1、5 分别是 metrics 与 map 固定块，不会渲染 slot-replace 图标）
  1. 条件：无条件 → openReplaceModal(index) 记录 replaceSlotIndex；若原格子 type === 'custom' 则用其 customConfig 预填 customConfigForm（memberType 取 config.memberType ?? ($fixedMemberType() || 1)）并置 replaceChoice = 'custom'；否则置 replaceChoice = 'default:' + (slot?.componentKey || DEFAULT_SLOT_KEYS[index]) 并把原自定义标题写入 defaultSlotTitle；最后 replaceModalVisible = true。 → 结果：弹窗按 replaceChoice 决定宽度与展示面板（默认组件卡 / 可配置分析卡 / 组件设置 / 可配置分析设置）。 （`src/views/memberDashboard/home.vue#L552-L570`, `src/views/memberDashboard/home.vue#L204-L247`）
  2. 条件：仅在 replaceChoice === 'custom' 且 replaceModalVisible 为真时（watch replaceChoice 分支与弹窗 @open="onReplaceModalOpen" 两条触发路径） → watch replaceChoice 在切到 custom、弹窗已可见（replaceModalVisible 为真）且当前格子不是 custom 类型（slot?.type !== 'custom'）时，才重置 defaultSlotTitle 与 customConfigForm 为 { memberType: $fixedMemberType() || 1, branchId: '', fieldId: null, chartDisplay: 1, title: '' }，并 $nextTick 调 loadCustomFields()；对本身已是 custom 的格子只调 loadCustomFields()、保留 openReplaceModal 预填的表单；弹窗 open 事件 onReplaceModalOpen 在 replaceChoice === 'custom' 时同样调用 loadCustomFields()。loadCustomFields 会先清空 customFieldList，再 await getMemberAnalysisFields({ shId: layout.apiParams?.shId || this.$getShId(), memberType: customConfigForm.memberType })（GET /admin/stat/fields），errno !== 0 直接 return，成功则映射为 [{ label: fieldName, value: id }] 并在未选字段时默认取第 1 项。（`callId`: constant__memberDashboard__home__c004__getMemberAnalysisFields） → 结果：「分析字段」下拉按当前统计对象填充可选自定义统计字段。 （`src/views/memberDashboard/home.vue#L474-L489`, `src/views/memberDashboard/home.vue#L571-L575`, `src/views/memberDashboard/home.vue#L576-L592`, `src/views/memberDashboard/home.vue#L210-L210`）
  3. 条件：仅在 replaceChoice === 'custom' 且「统计对象」下拉变动时 → 「统计对象」el-select v-model=customConfigForm.memberType @change="loadCustomFields"，以新 memberType 再次请求 GET /admin/stat/fields（与上一步同一调用点），替换字段候选列表。（`callId`: constant__memberDashboard__home__c004__getMemberAnalysisFields） → 结果：切换个人/单位统计对象后字段选项随之刷新（选项按 $memberTypeOptions({labelMode:'full'}) 裁剪）。 （`src/views/memberDashboard/home.vue#L251-L258`, `src/views/memberDashboard/home.vue#L449-L451`）
  4. 条件：无条件 → 点「确定」调用 confirmReplace：custom 分支若 !customConfigForm.fieldId 则 $message.warning('请选择分析字段') 并 return（弹窗不关闭）；否则把 layoutSlots[replaceSlotIndex] 替换为 { slotId, type:'custom', customConfig:{ memberType, branchId, fieldId, chartDisplay, title } }；default 分支替换为 { slotId, type:'default', componentKey: replaceChoice.replace('default:',''), title: defaultSlotTitle?.trim() || null }。最后 replaceModalVisible = false。点「取消」则直接 replaceModalVisible = false，原插槽不变。 → 结果：目标格子按新配置重新渲染对应图表组件（可配置分析渲染 CustomAnalysisChart 并读取 customConfig），仍需点「保存」才持久化。 （`src/views/memberDashboard/home.vue#L298-L299`, `src/views/memberDashboard/home.vue#L593-L621`, `src/views/memberDashboard/home.vue#L324-L333`, `src/views/memberDashboard/home.vue#L538-L551`）

### 保存看板布局与设置（`flow_save_layout`）
- **触发入口**：`「保存」按钮` / `@click="saveLayout"`（`src/views/memberDashboard/home.vue#L107-L110`）
- **前置条件**：v-if="editMode" 成立（底部按钮只在编辑模式渲染）
  1. 条件：无条件 → saveLayout 先 await getFullDashboardConfig()：以现有 layout.dashboardConfig 为底，写入 memberTypeShow（dashboardSettings.memberTypeShow ?? 3）、regionCode（regionShowType 为真时取 dashboardSettings.regionCode 的字符串形态，否则 ''）与 layoutSlots，得到待提交的完整配置。 → 结果：得到完整 dashboardConfig（含 modules / layoutSlots / memberTypeShow / regionCode）。 （`src/views/memberDashboard/home.vue#L662-L665`, `src/views/memberDashboard/home.vue#L685-L697`）
  2. 条件：无条件 → await updateGlobalConfig({ id: shId, shId, dashboardConfig: { ...fullConfig, layoutSlots: this.layoutSlots } })（POST /admin/chamberConfig/updateGlobalConfig，JSON body；shId = layout.apiParams?.shId || this.$getShId()）。（`callId`: constant__memberDashboard__home__c005__updateGlobalConfig） → 结果：后端持久化本协会会员看板配置；返回 res.errno / res.errmsg 供下一步提示。 （`src/views/memberDashboard/home.vue#L666-L673`）
  3. 条件：无条件（按 res.errno 分支） → 执行 this.$message[res.errno === 0 ? 'success' : 'warning'](res.errmsg)；res.errno === 0 时把 fullConfig 合并回 layout.dashboardConfig、editMode = false、layoutSlots = []，并 await this.layout.loadOverview() 重新拉取会员总览；异常时 catch 内 $message.warning('保存失败')。 → 结果：保存成功即退出编辑模式，metrics-block 与各图表按新配置刷新；保存失败或异常时停留编辑模式，用户可重试。 （`src/views/memberDashboard/home.vue#L674-L684`, `src/views/memberDashboard/index.vue#L170-L181`）

### 取消编辑并放弃未保存修改（`flow_cancel_edit`）
- **触发入口**：`「取消」按钮` / `@click="cancelEdit"`（`src/views/memberDashboard/home.vue#L107-L110`）
- **前置条件**：v-if="editMode" 成立
  1. 条件：无条件 → cancelEdit 直接把 editMode 置 false 并把 layoutSlots 清空（不做二次确认，也不回滚 dashboardSettings / moduleConfig 的临时值）。 → 结果：页面回到只读看板视图，未「保存」的拖拽排序、组件替换与统计口径全部丢弃（下次进入编辑模式时重新由 layout.dashboardConfig 初始化）。 （`src/views/memberDashboard/home.vue#L526-L529`, `src/views/memberDashboard/home.vue#L500-L505`）

### 点击地图省份下钻/点击地市跳会员列表（`flow_map_drilldown`）
- **触发入口**：`地图区域（省份/地市/台湾）` / `chart.on('click', async (params) => {...})（createEcharts 渲染完成后由 initOnClick 绑定）`（`src/views/memberDashboard/components/RegionMap.vue#L153-L153`, `src/views/memberDashboard/components/RegionMap.vue#L174-L192`）
- **前置条件**：chart 已初始化（initOnClick 首行 if (!this.chart) return）；点击项名称不是「南海诸岛」（params?.name === '南海诸岛' 直接 return）
  1. 条件：无条件 → getCode(name) 先在内置 echarts china.json 中按 name 精确匹配省：命中则返回 { adcode: String(properties.id || id), isProvince: 1 }；否则在已加载的省级 GeoJSON（provinceMapList）里按 name / name + '省' / 去掉「省」后缀三种形态匹配地市，返回 { adcode: String(properties.adcode) }，均不命中返回 {}。 → 结果：得到点击区域的 adcode 与是否省域标记。 （`src/views/memberDashboard/components/RegionMap.vue#L324-L345`）
  2. 条件：仅在 code && code.adcode 成立，且 (params?.name === '台湾' || !code.isProvince) 成立且 params?.data?.label?.value 有值时 → 调用 goMemberList(code.adcode)：if (!code) return 后执行 $router.push({ path: '/memberDashboard/memberList', query: { code } })，跳到区域会员列表页。 → 结果：离开看板首页，进入会员列表页并按 code 过滤该区域的会员；地市层级若无会员数（label.value 为空）则不跳转，避免进入空列表。 （`src/views/memberDashboard/components/RegionMap.vue#L166-L172`, `src/views/memberDashboard/components/RegionMap.vue#L177-L185`）
  3. 条件：仅在 code && code.adcode 成立、点击的是省域（isProvince 为真且 name !== '台湾'）时 → 先 this.chart.clear() 与 this.chart.dispose() 并置 null，再 await this.createEcharts({ code: code.adcode })：getGis 按 adcode 过滤 this.cityAllList 得到省内地市 GeoJSON（广东省 440000 额外调用 patchShanweiCityGeoFeatures 补汕尾市 properties.cp），然后 getDataList 重新请求 /admin/dashboard/memberRegionStat（同一调用点）重绘地市分布。（`callId`: constant__memberDashboard__home__c003__getMemberRegionStat） → 结果：地图下钻到该省的地市层级并显示各地市会员数，地图区顶部左侧（.r-box）出现「返回上级」。 （`src/views/memberDashboard/components/RegionMap.vue#L186-L190`, `src/views/memberDashboard/components/RegionMap.vue#L346-L363`）

### 地图返回全国层级（`flow_map_return_back`）
- **触发入口**：`「返回上级」` / `@click="returnBack"`（`src/views/memberDashboard/components/RegionMap.vue#L3-L5`）
- **前置条件**：v-if="code" 成立（code 非空：已下钻到某个省，或首屏使用协会配置的默认区域）
  1. 条件：无条件 → returnBack 先 dispose 现有 chart 并置 null，再 await this.createEcharts({ code: '' })：getGis('') 首行 if (!code) return null 回退内置 china.json，getDataList('', chinaGeo) 再次请求 /admin/dashboard/memberRegionStat（同一调用点，regionCode 传空）后重绘全国地图。（`callId`: constant__memberDashboard__home__c003__getMemberRegionStat） → 结果：视图回到全国范围，省级会员数重新标注，「返回上级」按钮因 code 为空而隐藏。 （`src/views/memberDashboard/components/RegionMap.vue#L364-L371`, `src/views/memberDashboard/components/RegionMap.vue#L346-L348`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `constant__memberDashboard__home__c001__regionList` | getRegionListMixin | `GET /admin/region/regionList` | `c5a9e598ea4806caf3c3079800e3f3aa12b79326d4ef7f052db3dd00c3519d39` | else of if (this.$store.state.regionList.length) | `src/common/mixins/requestDataMixins.js#L59` |
| `constant__memberDashboard__home__c002__getDashboardConfig` | 初始化/加载 | `GET /admin/dashboard/config` | `c64acd586497613c30cecf5be160989a9c5b45008e4ec9ff3761e2da2a84f671` | else of if (this.config && this.config.regionCode !== undefined && this.config.regionCode !== null && this.config.regionCode !== '') | `src/views/memberDashboard/components/RegionMap.vue#L92` |
| `constant__memberDashboard__home__c003__getMemberRegionStat` | getDataList | `GET /admin/dashboard/memberRegionStat` | `8ddd3f11844f7e980fa8570289bc8ab26db0c205eae3b7e3030f6250ab837204` | - | `src/views/memberDashboard/components/RegionMap.vue#L226-L229` |
| `constant__memberDashboard__home__c004__getMemberAnalysisFields` | el-select | `GET /admin/stat/fields` | `e1f416c5f02e58c645b305794148d1f07675b3b9fd74a99c19d752b9ed7768f3` | - | `src/views/memberDashboard/home.vue#L579-L582` |
| `constant__memberDashboard__home__c005__updateGlobalConfig` | 保存 | `POST /admin/chamberConfig/updateGlobalConfig` | `e179183d22b6b71103fe6c34f6cdcebdca1bdf2afa25d3a8a77bbc16e80658d1` | - | `src/views/memberDashboard/home.vue#L666-L673` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `constant__memberDashboard__memberList`（参数：code，`src/views/memberDashboard/components/RegionMap.vue#L168-L171`）

## 七、副作用与异常边界

- **[route_navigation]** `constant__memberDashboard__memberList（/memberDashboard/memberList?code=区域编码）`：RegionMap 地图点击地市或台湾时 goMemberList 执行 $router.push 跳到会员列表页，把点击区域的 adcode 作为 query.code 传入。（`src/views/memberDashboard/components/RegionMap.vue#L166-L172`, `src/views/memberDashboard/components/RegionMap.vue#L177-L185`）
- **[vuex_write]** `Vuex:regionList（store/modules/user.js，非 namespaced，挂根 state）`：打开「地图默认区域设置」时 getRegionListMixin 在 Vuex regionList 为空的情况下请求 /admin/region/regionList，成功后 commit('regionList', res.data || []) 回填全局省市区缓存，后续页面复用不再发包。（`src/common/mixins/requestDataMixins.js#L52-L67`, `src/store/modules/user.js#L59-L61`）
- **[api_mutation]** `/admin/chamberConfig/updateGlobalConfig`：「保存」把整个 dashboardConfig（memberTypeShow / regionCode / modules / layoutSlots）以 POST JSON 覆盖写入协会全局配置，属可逆写操作（再保存一次即覆盖）。（`src/views/memberDashboard/home.vue#L666-L673`）
- **[timer_poll]** `setInterval(() => { loadOverview(); $bus.$emit('member-dashboard-refresh') }, 5 * 60 * 1000)`：承载本页的父级布局 /memberDashboard 在 mounted 建立 5 分钟定时器，刷新会员总览并广播 member-dashboard-refresh，各图表子组件经 dashboardAutoRefresh mixin 自行重拉；地图组件没有 fetchData 方法，不参与自动刷新。（`src/views/memberDashboard/index.vue#L104-L107`, `src/views/memberDashboard/mixins/dashboardAutoRefresh.js#L11-L29`）
- **[other]** `external GeoJSON：https://goviewpro.goviewlink.com/cloudStorageStatic/19015/100000_full.json / 100000_full_city.json`：RegionMap 下钻时不走后端接口，而是直接 fetch 第三方静态城市 GeoJSON（CITY_JSON=100000_full_city.json，含地市边界与 parent.adcode），成功后缓存在 this.cityAllList，下钻用的 FeatureCollection 另存模块级 provinceMapList；省份底图来自仓库内置 echarts china.json（PROVINCE_JSON 常量声明后未被使用），fetch 失败则回退内置 china.json。（`src/views/memberDashboard/components/RegionMap.vue#L17-L20`, `src/views/memberDashboard/components/RegionMap.vue#L346-L363`）

- **边界/异常**：/admin/dashboard/config 返回 data 为空或业务 errno !== 0（RegionMap.init 的 else 分支；http 封装对业务错误码不 reject，只有网络/HTTP 异常才 reject） → 业务错误/空 data 时取不到 regionCode，经 (data && data.regionCode) || '' 把 this.code 置 ''；请求抛异常时由 catch 把 this.code 置 ''。两种路径最终都以全国视角渲染（getGis('') 返回 null → 回退内置 china.json），页面不弹错误提示（网络异常时仅全局 axios 拦截器提示「后台不能连接…」）。（`src/views/memberDashboard/components/RegionMap.vue#L87-L102`）
- **边界/异常**：/admin/region/regionList 返回 res.errno !== 0 → getRegionListMixin 既不写 Vuex 也不返回数据，regionData 为 undefined → this.regionList = []，「地图默认区域设置」的省份下拉为空列表，但弹窗与「全国」选项仍可用。（`src/common/mixins/requestDataMixins.js#L53-L67`, `src/views/memberDashboard/home.vue#L648-L656`）
- **边界/异常**：/admin/chamberConfig/updateGlobalConfig 返回 res.errno !== 0 → 按 res.errno === 0 ? 'success' : 'warning' 弹出 res.errmsg，不写 layout.dashboardConfig、不退出编辑模式，layoutSlots 保留供用户重试。（`src/views/memberDashboard/home.vue#L674-L680`）
- **边界/异常**：saveLayout 过程中抛异常（网络错误、getFullDashboardConfig 读取异常等） → catch 分支只弹 $message.warning('保存失败')，编辑模式与本地 layoutSlots 均保持不变。（`src/views/memberDashboard/home.vue#L681-L683`）
- **边界/异常**：「可配置分析」未选分析字段就点「确定」 → confirmReplace 首行 if (!this.customConfigForm.fieldId) 成立，$message.warning('请选择分析字段') 后 return，弹窗不关闭、插槽不替换。（`src/views/memberDashboard/home.vue#L593-L599`）
- **边界/异常**：dashboardConfig.layoutSlots 长度不等于 7（历史数据缺项） → effectiveSlots 回退为 DEFAULT_SLOT_KEYS 生成的 7 个默认插槽；draggableGridList 的 setter 仅在过滤后 slots.length === 7 时写回，异常长度的拖拽结果被静默丢弃。（`src/views/memberDashboard/home.vue#L414-L423`, `src/views/memberDashboard/home.vue#L459-L471`, `src/views/memberDashboard/home.vue#L505-L513`）
- **边界/异常**：getSlotIndex(idx) 的 if (listIdx === 1 || listIdx === 5) return -1 负索引兜底分支 → 模板中列表下标 1、5 分别是 metrics 与 map 固定块，走 v-if / v-else-if 分支、不会渲染 slot-replace 图标，因此 -1 负索引在本页模板下不可达，属防御性死代码分支。（`src/views/memberDashboard/home.vue#L622-L625`, `src/views/memberDashboard/home.vue#L11-L44`）
- **边界/异常**：外部城市 GeoJSON fetch 失败（网络错误或非 2xx） → getGis 的 catch 返回 null，createEcharts 在 else 分支把内置 china.json 注册为 'china' 兜底底图；但 initOption 的 mapName 仍取 this.code ? 'China' : 'china'，code 非空时不会切到刚注册的全国图，因此不会回退成全国视图；同时 getDataList 仍以该 code 请求区域统计，数据与地图层级可能不一致。（`src/views/memberDashboard/components/RegionMap.vue#L346-L363`, `src/views/memberDashboard/components/RegionMap.vue#L113-L119`）
- **边界/异常**：点击台湾或其他无下级地图要素且 params?.data?.label?.value 为空（会员数为 0） → initOnClick 内 if (params?.data?.label?.value) this.goMemberList(code.adcode) 不成立，直接 return，不跳转会员列表，避免进入空区域列表。（`src/views/memberDashboard/components/RegionMap.vue#L181-L185`）

## 八、待核实项与不确定性

- **[other]**（`refId=None`）：本页 7 个图表插槽通过 <component :is="slotComponent(N)"> 动态挂载（BranchMemberChart / MemberAgeChart / MembershipFeeChart / JobStatChart / IndustryList / PolicyPieChart / GenderPieChart，CustomAnalysisChart 用于可配置分析），这些组件各自在 mounted 经 dashboardAutoRefresh mixin 的 fetchData() 请求 /admin/dashboard/* 系列统计接口（可配置分析 CustomAnalysisChart 另请求 /admin/stat/fieldStat 与 /admin/stat/fields）并订阅 member-dashboard-refresh 定时刷新；它们的调用点未纳入本页契约 apiCalls，行为细节需到各子组件内核对。（`src/views/memberDashboard/home.vue#L46-L53`, `src/views/memberDashboard/home.vue#L322-L333`, `src/views/memberDashboard/components/BranchMemberChart.vue#L59-L75`, `src/views/memberDashboard/mixins/dashboardAutoRefresh.js#L11-L29`）
- **[runtime_dependent]**（`refId=None`）：地图着色与标注数量依赖运行时点击的 adcode 与后端返回的区域名称：getDataList 只按「相等 / 包含 / 被包含」三种字符串关系把统计项匹配到地图 feature（Object.keys(countMap).find(k => displayName === k || displayName.includes(k) || k.includes(displayName))），名称口径不一致的地市会落到 0，静态无法判定某个地市最终是否有颜色与数值。（`src/views/memberDashboard/components/RegionMap.vue#L232-L259`, `src/views/memberDashboard/components/RegionMap.vue#L324-L345`）
- **[other]**（`refId=None`）：metrics-block 展示的会员总览数字不由本页接口返回，而由父级布局 /memberDashboard（index.vue）的 loadOverview() 请求 /admin/dashboard/memberOverview 后经 :overview="layout.memberOverview" 下发，并随 5 分钟定时器刷新；该接口属父级布局页面契约，不在本页 apiCalls 中。（`src/views/memberDashboard/home.vue#L22-L22`, `src/views/memberDashboard/home.vue#L400-L402`, `src/views/memberDashboard/index.vue#L170-L181`）
