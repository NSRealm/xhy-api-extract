# `/user/MemberMap` — 会员管理 > 会员地图

- **`pageId`**：`user__MemberMap` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/member/memberMap/gdMemberMap.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1378-L1387`

## 一、页面概览

该页面为「会员管理 / 会员地图」（`/user/MemberMap`），左侧菜单显隐受后端 `res.path` 动态控制，路由守卫不按后端菜单 `res.path` 拦截 URL 直达且无超管级别限制。页面基于高德地图（`window.AMap`）展示会员单位地理分布，并支持在具备 `/guest/companyParty` 权限时切换至「党建地图」模式按党支部/党员维度筛选，配合 `more-search`（`comp__components__util__moreSearch`）与分支机构筛选重新拉取地图坐标点（`POST /admin/user/list_for_map`）。点击标记点弹出信息窗并在党建模式下异步加载单位党员名单（`GET /admin/companyParty/findPartyUsers`），同时支持配置协会总会地址（`POST /admin/chamber/update_address`）并地理编码标注总会位置（`GET /admin/user/getGeoInfo`）。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 会员地图」（`/user/MemberMap`），当后端返回的菜单路径包含 `/user/MemberMap` 时在左侧导航栏显示，点击进入。
- **URL 参数**：本页面未读取路由 `query` 或 `params` 参数。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/MemberMap`） · 静态隐藏：`False`
- 静态路由未设置 `meta.hidden`，由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/user/MemberMap` 决定左侧导航显隐。
- 无 `permission.js` 硬编码隐藏覆盖，未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，访问前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 「选择模式」下拉框（`1=会员地图`、`2=党建地图`）仅在 `isShowCompanyParty()` 为真（即 Vuex `rolePath` 中存在子节点 `path === '/guest/companyParty'`）时渲染。
- 党建筛选下拉框（`''=全部`、`1=单位有党支部`、`2=单位无党支部有党员`、`3=单位无党员`）仅在 `mapType === 2` 时渲染。
- 分支机构筛选下拉框仅在 `!branchIdMixin && haveBranch`（总会视角且协会开启分支机构）时渲染，选项排除 `branchType === 3` 的入驻商会。
- 高级筛选组件 `more-search` 仅在 `searchFieldList.length` 为真时渲染（`created` 中固定初始化 4 项业务筛选字段）。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 4 个后端接口均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 初始化分支机构下拉选项（首项为 `branchId=0` 的 `chamberDisplayName`，随后追加 `branchListMixin` 中 `branchType !== 3` 的机构），并调用 `setMoreSearchList()` 初始化 4 个高级搜索字段（所属行业、单位性质、单位地址、单位电话）以渲染 `more-search`。；结果：完成分支机构列表与高级筛选字段配置，页面挂载 `more-search` 组件。 （证据：`src/views/member/memberMap/gdMemberMap.vue#L140-L146`, `src/views/member/memberMap/gdMemberMap.vue#L220-L231`）
2. **[mounted]** 条件：无条件（若 `window.AMap` 尚未加载，则通过 300ms 定时器轮询重试 `initMap()`） → 执行 `initMap()` 创建高德地图实例（`zoom: 13`）并调用 `memeberList()`，携带 `branchId`、`shId`、`keyword` 请求 `listForMap` 获取会员地图坐标列表。（覆盖 `callId`: user__MemberMap__c002__listForMap）；结果：过滤出同时具备 `lat` 与 `lng` 的会员点位并存入 `memberdata`，经 `handleMapData()` 按党建条件过滤后调用 `showMemberMap(this.memberdata)` 绘制地图标记。 （证据：`src/views/member/memberMap/gdMemberMap.vue#L123-L126`, `src/views/member/memberMap/gdMemberMap.vue#L273-L301`, `src/views/member/memberMap/gdMemberMap.vue#L335-L349`）
3. **[mounted]** 条件：仅在 `this.chamberValue.address` 非空且 `showMemberMap` 调用 `getGeometries` 时 → 在 `getGeometries()` 中调用 `chamberMap()`，携带 `shId` 与 `chamberValue.address` 请求 `getGeoInfo` 获取协会总会地址经纬度。（覆盖 `callId`: user__MemberMap__c001__getGeoInfo）；结果：解析 `res.data[0]`（经度）与 `res.data[1]`（纬度）写入 `chamberValue`，追加总会标记点（`id: 'chamber'`）并调用 `map.add` 与 `map.setFitView` 适配视野，同时为每个标记绑定点击信息窗事件。 （证据：`src/views/member/memberMap/gdMemberMap.vue#L258-L271`, `src/views/member/memberMap/gdMemberMap.vue#L351-L407`）

## 四、用户核心交互流

### 关键词搜索、切换地图/党建模式及更多筛选查询会员点位（`search_and_filter_member_map`）
- **触发入口**：`搜索输入框/搜索按钮、选择模式下拉框、党建类型下拉框、more-search 高级搜索` / `@input/@clear/@keyup.enter.native/@click="inputSearch" / @change="changeMapType" / @change="changeSearType" / @requestListBySearch="requestListBySearch"`（`src/views/member/memberMap/gdMemberMap.vue#L19-L38`, `src/views/member/memberMap/gdMemberMap.vue#L50-L51`）
- **前置条件**：切换地图模式要求 `isShowCompanyParty()` 为真；切换党建筛选要求 `mapType === 2`。；使用高级筛选时需通过 `more-search` 组装 `moreSearchParams`。
  1. 条件：切换 `mapType` 为 `1` 时先清空 `searType`；触发 `requestListBySearch` 时先调用 `$refs.moreSearch.getRequestMoreParams` 汇总 `moreSearchParams` → 执行 `inputSearch()`，合并 `branchId`、`shId`、`keyword` 与 `moreSearchParams` 调用 `listForMap` 拉取符合条件的会员坐标列表，并调用 `$refs.moreSearch.getSearchValNum()` 更新已选筛选数。（`callId`: user__MemberMap__c004__listForMap） → 结果：若 `res.errno !== 0` 弹出警告；否则过滤出含经纬度的点位并执行 `handleMapData()`（在党建模式下按 `searType` 1/2/3 本地过滤）。 （`src/views/member/memberMap/gdMemberMap.vue#L209-L218`, `src/views/member/memberMap/gdMemberMap.vue#L234-L257`, `src/views/member/memberMap/gdMemberMap.vue#L475-L491`）
  2. 条件：在 `inputSearch()` 成功获取过滤后的 `memberdata` 后 → 调用 `resetMap(this.memberdata)` 销毁并重建高德地图实例，执行 `showMemberMap` 与 `chamberMap`（若 `chamberValue.address` 非空则再次地理编码总会地址）并重新渲染标记点。（`callId`: user__MemberMap__c001__getGeoInfo） → 结果：地图刷新为最新筛选结果与当前模式对应的图标样式（会员地图或党建三类图标）。 （`src/views/member/memberMap/gdMemberMap.vue#L304-L332`, `src/views/member/memberMap/gdMemberMap.vue#L351-L407`, `src/views/member/memberMap/gdMemberMap.vue#L490`）

### 切换分支机构重新加载地图点位（`switch_branch_filter`）
- **触发入口**：`请选择分支机构下拉框` / `@change="handleChangeBranch"`（`src/views/member/memberMap/gdMemberMap.vue#L40-L48`）
- **前置条件**：仅在 `!branchIdMixin && haveBranch`（总会视角且开启分支机构）时可见。
  1. 条件：切换选中分支机构后 → 执行 `handleChangeBranch()` 清除标记、关闭信息窗并销毁当前地图，再调用 `initMap()` -> `memeberList()` 重新请求所选分会的地图会员列表。（`callId`: user__MemberMap__c002__listForMap） → 结果：按新选中的 `branchId` 重新拉取点位并重绘地图（注意此路径未携带 `moreSearchParams`）。 （`src/views/member/memberMap/gdMemberMap.vue#L467-L472`, `src/views/member/memberMap/gdMemberMap.vue#L290-L296`, `src/views/member/memberMap/gdMemberMap.vue#L335-L348`）

### 点击地图标记查看会员或党建详情并打开会员抽屉（`click_map_marker_info_window`）
- **触发入口**：`高德地图标记点（AMap.Marker）及信息窗内会员单位名称` / `markerItem.on('click', ...) / window.clickCompanyName`（`src/views/member/memberMap/gdMemberMap.vue#L409-L463`）
- **前置条件**：地图已完成点位渲染。
  1. 条件：仅在 `mapType === 2`（党建地图模式）时 → 在拼接会员单位地址、党员数量、党支部名称与书记信息后，携带 `shId` 与 `item.companyId` 调用 `findPartyUsers` 拉取该单位的党员明细列表。（`callId`: user__MemberMap__c003__findPartyUsers） → 结果：将返回的党员姓名与手机号追加渲染至 `AMap.InfoWindow` 内容中。 （`src/views/member/memberMap/gdMemberMap.vue#L429-L447`）
  2. 条件：点击任意标记点组装完成 `content` 后（若 `item.falg === 'chamber'` 则仅展示本会名称与地址） → 关闭旧信息窗并实例化 `AMap.InfoWindow` 打开详情卡片；注册全局 `window.clickCompanyName`，在点击单位名称且 `item.memberId` 存在时调用 `drawerOpen({type:'toMember', idObj:{memberId:item.memberId}})`。 → 结果：在标记点上方展示会员/党建/本会信息弹窗；点击单位链接时尝试打开会员详情抽屉。 （`src/views/member/memberMap/gdMemberMap.vue#L416-L427`, `src/views/member/memberMap/gdMemberMap.vue#L449-L462`）

### 通过「地图设置」弹窗修改协会总会地址（`update_chamber_map_address`）
- **触发入口**：`地图设置 / 确 定` / `@click="dialogVisible_set = true" / @click="submit_set()"`（`src/views/member/memberMap/gdMemberMap.vue#L4-L13`, `src/views/member/memberMap/gdMemberMap.vue#L53`）
- **前置条件**：弹窗内「本协会地址」`chamberValue.address` 不可为空。
  1. 条件：当 `chamberValue.address` 非空时 → 执行 `submit_set()`，通过 `this.$http.post('/chamber/update_address')` 提交 `id`（当前 `shId`）与 `address`，随后关闭弹窗并调用 `resetMap(this.memberdata)` 刷新地图。（`callId`: user__MemberMap__c005__update_address） → 结果：根据 `res.errno === 0` 展示成功或警告提示并将新地址写入 `localStorage.address`；地图重建后以新地址重新请求总会坐标。 （`src/views/member/memberMap/gdMemberMap.vue#L494-L511`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__MemberMap__c001__getGeoInfo` | chamberMap | `GET /admin/user/getGeoInfo` | `92e39f296c615f23f20ad220f3008cad67486f8d0a6bf216809469c7a8e0f4a3` | if (this.chamberValue.address) | `src/views/member/memberMap/gdMemberMap.vue#L260-L263` |
| `user__MemberMap__c002__listForMap` | memeberList | `POST /admin/user/list_for_map` | `dcb19e3d4f923cf04d056bfd64f045ede64b1c2c5b37881b05afabe080b0bfe6` | - | `src/views/member/memberMap/gdMemberMap.vue#L336-L340` |
| `user__MemberMap__c003__findPartyUsers` | showMemberMap | `GET /admin/companyParty/findPartyUsers` | `55cd5f4b58c8a6de75e8497cf986fb6134f325feaf4d14f74fc20c94214b16a7` | if (mapType === 2) | `src/views/member/memberMap/gdMemberMap.vue#L440-L443` |
| `user__MemberMap__c004__listForMap` | el-button | `POST /admin/user/list_for_map` | `dcb19e3d4f923cf04d056bfd64f045ede64b1c2c5b37881b05afabe080b0bfe6` | - | `src/views/member/memberMap/gdMemberMap.vue#L478-L483` |
| `user__MemberMap__c005__update_address` | 确 定 | `POST /admin/chamber/update_address` | `4586f7e7d08d1568d2c80842bf0b9a5b1b04436c0ee4b385584018f5e90d5959` | - | `src/views/member/memberMap/gdMemberMap.vue#L497-L500` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__util__moreSearch`（`src/components/util/moreSearch.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/chamber/update_address`：「地图设置」确认后更新当前协会总会的地图展示地址。（`src/views/member/memberMap/gdMemberMap.vue#L497-L503`）
- **[storage_write]** `localStorage.address`：修改协会总会地址请求返回后覆写 `localStorage.address`。（`src/views/member/memberMap/gdMemberMap.vue#L502`）
- **[timer_poll]** `window.setTimeout(initMap / resetMap, 300)`：当全局 `window.AMap` 尚未加载完成时每 300ms 轮询重试初始化或重置地图，组件卸载时在 `beforeDestroy` 中清理定时器并销毁地图实例。（`src/views/member/memberMap/gdMemberMap.vue#L127-L135`, `src/views/member/memberMap/gdMemberMap.vue#L282-L288`, `src/views/member/memberMap/gdMemberMap.vue#L313-L319`）
- **[shared_component_open]** `comp__components__util__moreSearch`：挂载 `more-search` 组件提供所属行业、单位性质、单位地址、单位电话等高级筛选条件并读取筛选计数。（`src/views/member/memberMap/gdMemberMap.vue#L50-L51`, `src/views/member/memberMap/gdMemberMap.vue#L209-L218`, `src/views/member/memberMap/gdMemberMap.vue#L486`）

- **边界/异常**：`chamberValue.address` 为空或 `getGeoInfo` 未返回有效经纬度数组 → `chamberMap()` 返回 `undefined`，`getGeometries()` 中直接读取 `chamber.lat` 会抛出 `TypeError`，可能导致地图标记渲染中断。（`src/views/member/memberMap/gdMemberMap.vue#L258-L271`, `src/views/member/memberMap/gdMemberMap.vue#L377-L378`）
- **边界/异常**：党建地图模式下点击总会标记（`item.falg === 'chamber'`） → 代码先进入 `if (mapType === 2)` 并以 `companyId: undefined` 调用 `findPartyUsers`，之后才被 `if (item.falg === 'chamber')` 覆盖信息窗内容，产生一次无效请求。（`src/views/member/memberMap/gdMemberMap.vue#L429-L453`）
- **边界/异常**：渲染信息窗中负责人单位职务（`item.companyJobName`） → 条件写为 `if (item.companyJobName == '' || "暂无") cJName = ""`，非空字符串 `"暂无"` 恒为真值，导致 `cJName` 始终被置空。（`src/views/member/memberMap/gdMemberMap.vue#L413-L414`）
- **边界/异常**：「地图设置」提交空地址或保存接口尚未返回时 → 地址为空时 `throw '请输入协会总会地址！'` 并弹出警告提示；地址非空时 `resetMap` 在 `$http.post` 回调外同步执行，且响应回调不论 `res.errno` 是否为 0 均会改写 `localStorage.address`。（`src/views/member/memberMap/gdMemberMap.vue#L495-L510`）
- **边界/异常**：本组件模板使用了 `user-drawer`/`member-drawer` 与 `drawerOpen` 方法，但仅混入了 `@/common/mixin` → 若未通过全局方式注入 `drawerOpen`，点击信息窗单位名称触发 `window.clickCompanyName` 时 `drawerOpen` 可能为 `undefined`。（`src/views/member/memberMap/gdMemberMap.vue#L56-L63`, `src/views/member/memberMap/gdMemberMap.vue#L78`, `src/views/member/memberMap/gdMemberMap.vue#L408`, `src/views/member/memberMap/gdMemberMap.vue#L416-L419`）

## 八、待核实项与不确定性

- 无显式不确定项。
