# `/column/partyCenter` — 平台版块 > 党建中心

- **`pageId`**：`column__partyCenter` · **菜单域**：`column` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/column/partyCenter/partyCenter.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2725-L2732`

## 一、页面概览

「党建中心」页（/column/partyCenter）位于「平台版块 -> 党建中心」，是协会官网党建模块的集中配置页。页面首个 Tab「党建轮播」提供轮播图的新增、编辑、删除、上下线与拖拽排序，全部走 /admin/banner/* 接口；其余栏目 Tab 由 /admin/infoApp/category/categoryList 返回的栏目列表动态渲染，按 categorySn 分别委托共享组件 party-member（2201）、party-survey（2203）、party-news（2205）承载各自的列表与写操作，其中 2205 在栏目列表回包时即被过滤，party-news 分支正常数据下不会渲染。左侧菜单显隐由 permission.js 按后端 res.path 动态重算，路由本身需登录但并不按菜单路径拦截 URL 直达；页内「去修改」跳 pc__ColumnEdit，「去查看」跳 new__NewsEvents。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「平台版块 -> 党建中心」进入 /column/partyCenter（routeName=partyCenter）；已登录用户也可直接输入 URL 访问。页内「去修改」按 path=/pc/ColumnEdit 跳转栏目编辑页（pc__ColumnEdit），栏目「去查看」按 path=/new/NewsEvents 跳转新闻动态列表（new__NewsEvents）。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/column/partyCenter`） · 静态隐藏：`False`
- 本路由未声明 meta.hidden、也未配置 meta.adminPerm；左侧导航显隐由 permission.js 第 42-44 行按后端返回的 res.path 重算：checkPathExistence 命中 /column/partyCenter 时 child.meta.hidden 被置为 false（菜单显示），后端未下发该路径时由重算结果置为隐藏。
- 父级「平台版块」分组的 meta.hidden 由其子路由汇总（任一子路由可见则父级不隐藏），因此本页的显隐结论只作用于左侧导航展示。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 whiteList（/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）内，进入前须通过登录态校验：缺少 shId / adminId / Authorization 时被重定向至 /login。
- 登录后 loadChamberRoutes 通过 router.addRoutes 全量注册动态路由；beforeEach 仅按登录态与 to.matched[].meta.adminPerm 拦截，本路由没有 adminPerm，因此后端菜单路径只影响左侧菜单显隐，不会阻断本页的 URL 直达访问。

### 2.3 页内控件门控（`uiElementGuards`）
- 「党建轮播」Tab 的统计文案随筛选变化：online === '' 显示「总数」、online === 1 显示「已上线」、否则显示「已下线」，后接 count；筛选下拉 clearable，选项固定为 :value="1"（上线）与 :value="0"（下线）。
- 轮播弹窗标题与底部按钮按 id 切换：标题为 `id ? '轮播编辑' : '添加轮播'`；底部 v-if="id" 渲染 confirmUpdate 的「确 定」，v-else 渲染 _add 的「确 定」，另有 @click="vis = false" 的「取 消」。
- 轮播图上传控件 accept=".jpg,.jpeg,.png"，beforeUpload 拦截 file.type 非 image/jpg、image/jpeg、image/png 的情况，以及 file.size / 1024 / 1024 > 10 的情况。
- 动态栏目 Tab 按类别渲染：item.categorySn === 2201 渲染 party-member（v-if）、2203 渲染 party-survey（v-else-if，并监听 @changeName）、2204 渲染纯说明文案（v-else-if）、2205 渲染 party-news（v-else-if）、其余且 item.isList === 1 时渲染带「去查看」按钮的区块（v-else-if="item.isList === 1"）。
- 状态列按 scope.row.online 决定文字与颜色：真值显示「已上线」，假值显示「未上线」并把该「状态」单元格文字置为橙色（:style 绑定在状态列内的 div 上，不是整行；页面顶部说明「橙色表示下线」）。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：6 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 6 条 xhy-api / xhy-info-service 后端接口契约，均受 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 的 Bearer Token 身份校验保护；全局 Axios 封装还会自动注入 shId / branchId，并附加 MD5 签名与 X-CONSOLE-VERSION 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 读取 localStorage 的 partyType 作为默认激活 Tab（activeName），随即 removeItem('partyType')；该值由 beforeRouteLeave 写入，用于从其他页面返回本页时恢复上次停留的栏目 Tab。；结果：首屏默认停在「党建轮播」Tab（activeName 初始 '1'），若有历史 partyType 则直接恢复到该栏目 Tab；partyType 读取后立即清理，避免影响后续进入。 （证据：`src/views/column/partyCenter/partyCenter.vue#L193-L197`, `src/views/column/partyCenter/partyCenter.vue#L188`）
2. **[created]** 条件：无条件 → 调用 newsCategoryList({shId: this.$getShId(), parentSn: 22, noSingleArticle: false, online: false}) 拉取 parentSn=22 下的党建栏目列表，成功时把 (res.data || []) 中 categorySn !== 2205 的栏目写入 categoryList 供 el-tab-pane v-for 渲染；errno !== 0 时只 warning(res.errmsg) 并返回。（覆盖 `callId`: column__partyCenter__c001__newsCategoryList）；结果：生成「党组成员」「党建问卷」「党建动态」等动态栏目 Tab 的数据源（2205 被源码过滤掉，见边界说明）。此请求与下一步 getList 按源码顺序同步发起、均无 await 阻塞，异步并发完成。 （证据：`src/views/column/partyCenter/partyCenter.vue#L199`, `src/views/column/partyCenter/partyCenter.vue#L260-L278`）
3. **[created]** 条件：无条件 → 调用 getList()：组装 {shId: this.$getShId(), moduleType: 1, page: this.page, size: this.size, online: this.online}，当 this.online === '' 时 delete params.online（首屏不传上线状态过滤），随后请求 bannerList 并把 res.data.list / res.data.total 分别写入 list / count。（覆盖 `callId`: column__partyCenter__c002__bannerList）；结果：渲染首屏轮播表格与分页总数，顶部计数文案按 online === '' 显示「总数」。 （证据：`src/views/column/partyCenter/partyCenter.vue#L200`, `src/views/column/partyCenter/partyCenter.vue#L284-L301`）
4. **[mounted]** 条件：无条件 → 调用 initializeSortable()，以 this.$refs.Table 为容器执行 initDraggableUtil({context: this, tableRef: this.$refs.Table, apiMethod: updateBannerSort})，把轮播表格 tbody 变为可拖拽排序（handle 选择器 .draggedSvg，默认 callback 为 context.getList）。；结果：注册 Sortable 实例；容器元素缺失时只 console.error 并返回 null，排序请求 POST /admin/banner/move 仅在拖拽结束后才发起（见「拖拽调整轮播顺序」交互流）。 （证据：`src/views/column/partyCenter/partyCenter.vue#L202-L204`, `src/views/column/partyCenter/partyCenter.vue#L212-L218`, `src/views/column/partyCenter/partyCenter.vue#L26`）

## 四、用户核心交互流

### 新增党建轮播（`flow_add_banner`）
- **触发入口**：`新增` / `@click="add()"`（`src/views/column/partyCenter/partyCenter.vue#L19`）
- **前置条件**：「新增」按钮位于「党建轮播」Tab 的 el-tab-pane（name 为 '1'，模板 L10-L21）内部顶部工具条，自身无 v-if 守卫，但只在「党建轮播」Tab 激活时可见——切到动态栏目 Tab 后该 pane 隐藏，按钮不可见、不可点（弹窗操作的是轮播数据）；轮播弹窗默认关闭（vis=false）
  1. 条件：无条件 → add() 先把 this.id 置空、打开弹窗（vis=true），并把 slideObj 重置为 {banner:'', title:''}；弹窗标题随 id 为空显示「添加轮播」，底部渲染 _add 对应的「确 定」。 → 结果：打开空白的新增轮播弹窗，上一次编辑残留的图片与标题被清空。 （`src/views/column/partyCenter/partyCenter.vue#L331-L338`, `src/views/column/partyCenter/partyCenter.vue#L95-L96`, `src/views/column/partyCenter/partyCenter.vue#L137-L139`）
  2. 条件：无条件 → 在「轮播图:」上传框选择文件：el-upload 先执行 beforeUpload（file.type 不是 image/jpg、image/jpeg、image/png 时 warning「只能上传jpg，png格式的图片！」并 return false；file.size / 1024 / 1024 > 10 时 warning「单张照片不能超过10M！」并 return false），校验通过后 httpRequestCos 调用 cosUploadFile(file, 'module', 'banner')，成功回写 this.slideObj.banner。 → 结果：轮播图上传至 COS 的 module/banner 目录并回填 slideObj.banner，弹窗左侧出现可放大预览的缩略图。 （`src/views/column/partyCenter/partyCenter.vue#L113-L118`, `src/views/column/partyCenter/partyCenter.vue#L314-L329`）
  3. 条件：仅在 slideObj.banner 非空时才会真正发包 → 点击弹窗底部「确 定」触发 _add()：`if (!this.slideObj.banner) return this.$message.warning('请上传轮播图！')`；通过后 params = Object.assign({}, slideObj, {shId: this.$getShId(), moduleType: 1}) 经 JSON.stringify 序列化，置 loading=true 后调用 bannerCreate(params)。（`callId`: column__partyCenter__c003__bannerCreate） → 结果：按 res.errno 用 success / warning 提示 res.errmsg；errno === 0 时关闭弹窗（vis=false）并调用 getList 刷新轮播列表，loading 在 setTimeout 1000ms 后复位。 （`src/views/column/partyCenter/partyCenter.vue#L340-L361`）

### 编辑已有党建轮播（`flow_edit_banner`）
- **触发入口**：`编辑` / `@click="update(scope.row)"`（`src/views/column/partyCenter/partyCenter.vue#L51`）
- **前置条件**：表格中存在轮播行，行「操作」列始终渲染「编辑」文本按钮
  1. 条件：无条件 → update(row) 把 this.id 置为 row.id、打开弹窗（vis=true），并用 {banner: row.banner, title: row.title} 覆盖 slideObj 完成回填。 → 结果：弹窗标题变为「轮播编辑」，图片与标题为当前行数据，底部渲染 confirmUpdate 对应的「确 定」。 （`src/views/column/partyCenter/partyCenter.vue#L363-L370`, `src/views/column/partyCenter/partyCenter.vue#L95-L96`）
  2. 条件：无条件 → 点击「确 定」触发 confirmUpdate()：params = Object.assign({}, slideObj, {shId: this.$getShId(), moduleType: 1, id: this.id}) 经 JSON.stringify 序列化，置 loading=true 后调用 update(params)。（`callId`: column__partyCenter__c004__update） → 结果：按 res.errno 提示 res.errmsg；errno === 0 时关闭弹窗并调用 getList 刷新列表，loading 1 秒后复位。 （`src/views/column/partyCenter/partyCenter.vue#L372-L392`）

### 删除党建轮播（`flow_delete_banner`）
- **触发入口**：`删除` / `@click.stop="del(scope.row)"`（`src/views/column/partyCenter/partyCenter.vue#L52-L53`）
- **前置条件**：行内「删除」使用 @click.stop，不会触发表格行点击；$confirm 二次确认弹窗中必须点「确定」
  1. 条件：仅在确认弹窗中点击确定后 → del(row) 先 $confirm(`您确定要删除该轮播吗？请谨慎操作！`, '提示', {type: 'warning'})，确认后组装 {id: row.id} 调用 bannerDelete(params)。（`callId`: column__partyCenter__c005__bannerDelete） → 结果：按 res.errno 提示 res.errmsg；errno === 0 时调用 getList 刷新列表，被删行消失；取消确认则不发包。 （`src/views/column/partyCenter/partyCenter.vue#L394-L408`）

### 切换轮播上线/下线状态（`flow_toggle_online`）
- **触发入口**：`{{ scope.row.online ? "下线" : "上线" }}` / `@click="_online(scope.row)"`（`src/views/column/partyCenter/partyCenter.vue#L54-L56`）
- **前置条件**：按钮文案由行的当前状态决定：online 为真时显示「下线」，否则显示「上线」；$confirm 二次确认弹窗中必须点「确定」
  1. 条件：仅在确认弹窗中点击确定后 → _online(row) 先 $confirm(`您确定要${row.online ? '下线' : '上线'}该轮播吗？`, '提示', {type: 'warning'})，确认后组装 {id: row.id, online: row.online ^ 1}（对当前状态按位取反）调用 bannerOnline(params)。（`callId`: column__partyCenter__c006__bannerOnline） → 结果：按 res.errno 提示 res.errmsg；errno === 0 时调用 getList 刷新列表，行状态文字与橙色标记随之更新。 （`src/views/column/partyCenter/partyCenter.vue#L410-L425`）

### 拖拽调整轮播显示顺序（`flow_drag_sort`）
- **触发入口**：`拖拽手柄（序号列首列的 DraggedSvg 图标）` / `Sortable onEnd（mounted 中 initDraggableUtil 以 handle ".draggedSvg" 绑定）`（`src/views/column/partyCenter/partyCenter.vue#L26`, `src/views/column/partyCenter/partyCenter.vue#L212-L218`）
- **前置条件**：mounted 已执行 initializeSortable，且 .el-table__body-wrapper tbody 元素存在（缺失时 initDraggableUtil 只 console.error 并返回 null，拖拽不生效）；拖拽 handle 限定为 .draggedSvg 图标
  1. 条件：仅在 enableThrottle 为真且 isThrottled 为真时——该标志既用于 3 秒内「再次拖拽」的节流，也与 onMove 的滚动节流共用同一标志和 100ms 定时器（L45-56、L79-81），故拖拽结束紧邻一次 onMove 时同样会命中此回滚分支 → onEnd 先判定 isThrottled：为真则 warning「操作过于频繁，请过3秒再试」，并把 context.list 深拷贝后清空再重新装填（撤销本次拖拽），不做任何请求。 → 结果：本次拖拽被回滚，列表顺序恢复，提示 3 秒后重试。 （`src/utils/sortOrder.js#L82-L91`）
  2. 条件：仅在 oldIndex !== newIndex 时 → 取出被拖行与原位行，调用注入的 apiMethod（updateBannerSort）携带 {shId: context.$getShId(), id: getId(oldItem), sortOrder: newItem.sortOrder} 发起 POST /admin/banner/move；res.errno !== 0 时深拷贝回滚列表，成功时调用 callback()（默认 context.getList）重新拉取分页数据。（`callId`: column__partyCenter__c002__bannerList） → 结果：排序结果持久化到后端，成功后重新调用 bannerList 刷新列表（即再次触发 c002），失败则列表顺序回滚。 （`src/utils/sortOrder.js#L93-L117`, `src/api/sortOrder.js#L31-L33`）

### 按上线状态筛选轮播列表（`flow_filter_online`）
- **触发入口**：`请选择（上线 / 下线）` / `@change="changeOnline"`（`src/views/column/partyCenter/partyCenter.vue#L14-L18`）
- **前置条件**：筛选下拉 clearable，清空后 online 变回 '' 表示不过滤
  1. 条件：无条件 → changeOnline(value) 先把 this.page 重置为 1，再调用 getList() 带新的 online 值请求 bannerList（online 为 '' 时 delete params.online）。（`callId`: column__partyCenter__c002__bannerList） → 结果：列表与总数按所选状态刷新，顶部计数文案同步变为「已上线」或「已下线」。 （`src/views/column/partyCenter/partyCenter.vue#L308-L311`, `src/views/column/partyCenter/partyCenter.vue#L12`）

### 轮播列表翻页（`flow_pagination`）
- **触发入口**：`分页器页码` / `@current-change="handleCurrentChange"`（`src/views/column/partyCenter/partyCenter.vue#L62-L64`）
- **前置条件**：分页器 page-size 固定 10，layout 为 total, sizes, prev, pager, next
  1. 条件：无条件 → handleCurrentChange(page) 更新 this.page 后调用 getList() 重新请求当前页数据（保留当前 online 筛选值）。（`callId`: column__partyCenter__c002__bannerList） → 结果：表格切换为目标页数据，总数与计数文案保持不变。 （`src/views/column/partyCenter/partyCenter.vue#L303-L306`）

### 跳转修改协会党建栏目配置（`flow_go_edit_column`）
- **触发入口**：`去修改` / `@click="goEdit"`（`src/views/column/partyCenter/partyCenter.vue#L7`）
- **前置条件**：页面顶部提示条常驻渲染，无权限守卫
  1. 条件：无条件 → goEdit() 执行 this.$router.push({path: '/pc/ColumnEdit', query: {categoryName: '协会党建', categorySn: 22}})，把固定栏目名与栏目编号传给栏目编辑页。 → 结果：离开本页进入 /pc/ColumnEdit（pc__ColumnEdit），由 beforeRouteLeave 先把当前 Tab 写入 localStorage.partyType。 （`src/views/column/partyCenter/partyCenter.vue#L219-L227`, `src/views/column/partyCenter/partyCenter.vue#L206-L209`）

### 跳转查看对应栏目的新闻动态列表（`flow_go_list`）
- **触发入口**：`去查看` / `@click="goList(item)"（所在区块 v-else-if="item.isList === 1"）`（`src/views/column/partyCenter/partyCenter.vue#L86-L89`）
- **前置条件**：仅当栏目既不是 2201/2203/2204/2205 且 item.isList === 1 时该区块才渲染；行/栏目 item.online 为真（goList 内先做上线校验）
  1. 条件：仅在 row.online 为真时继续，否则 warning「请先上线！」并 return → goList(row) 先 `if (!row.online) return this.$message.warning('请先上线！')`；通过后 `row.categorySn && this.$store.commit('PAGE_COMMON_STATE', ['NewsEvents', {lastCategorySn: row.categorySn}])` 把栏目编号写入 Vuex，再 this.$router.push({path: '/new/NewsEvents'})。 → 结果：跳转至 /new/NewsEvents（new__NewsEvents），新闻动态列表页按 Vuex 中的 lastCategorySn 定位到该栏目。 （`src/views/column/partyCenter/partyCenter.vue#L229-L238`）

### 党建问卷栏目改名后刷新栏目列表（`flow_survey_change_name`）
- **触发入口**：`party-survey 组件抛出的 changeName 事件` / `@changeName="changeSurvey"`（`src/views/column/partyCenter/partyCenter.vue#L77-L78`）
- **前置条件**：categorySn === 2203 的 Tab 存在并渲染 party-survey 子组件
  1. 条件：仅在 2203 栏目组件发出 changeName 时 → changeSurvey() 直接调用 this.newsCategoryList()，重新请求 /admin/infoApp/category/categoryList 拉取最新栏目名称并整体替换 categoryList。（`callId`: column__partyCenter__c001__newsCategoryList） → 结果：动态栏目 Tab 的 label 与橙色状态标记随最新栏目数据刷新。 （`src/views/column/partyCenter/partyCenter.vue#L280-L282`, `src/views/column/partyCenter/partyCenter.vue#L68-L74`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `column__partyCenter__c001__newsCategoryList` | newsCategoryList | `GET /admin/infoApp/category/categoryList` | `ccf783395dc51fb1808de0d85041086b85fe6b8c15f8f66695d149002b4ee1a4` | - | `src/views/column/partyCenter/partyCenter.vue#L261-L266` |
| `column__partyCenter__c002__bannerList` | 初始化/加载 | `GET /admin/banner/list` | `51a928fda42b6228c1748e3a1d5d86fb2cd83fd17ee9ad7a373b154d9a0b9892` | - | `src/views/column/partyCenter/partyCenter.vue#L294` |
| `column__partyCenter__c003__bannerCreate` | 确 定 | `POST /admin/banner/create` | `bec92da57527a0190b2e7de99170e864cff66e5be7cd21e5795cb5949134a8b3` | if (!this.slideObj.banner) return this.$message.warning('请上传轮播图！'); | `src/views/column/partyCenter/partyCenter.vue#L350` |
| `column__partyCenter__c004__update` | 确 定 | `POST /admin/banner/update` | `3592dc47a387f74da2237bb422c6b590fd61e0daac52e135ede999528ac19021` | - | `src/views/column/partyCenter/partyCenter.vue#L381` |
| `column__partyCenter__c005__bannerDelete` | 删除 | `POST /admin/banner/delete` | `a6be660428b79ac79f079007463d1da4cdf5e80d6454fa65720d2eef23e6d2a6` | - | `src/views/column/partyCenter/partyCenter.vue#L401` |
| `column__partyCenter__c006__bannerOnline` | {{ scope.row.online ? "下线" : "上线" }} | `POST /admin/banner/online` | `4528076c7fc482a6856f463f4a32d9c6187adb20c80e03d747e1bbdc821b9b58` | - | `src/views/column/partyCenter/partyCenter.vue#L418` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `column__partyCenter__c002__bannerList` | `data.list` | `list` | 是 | - | `src/views/column/partyCenter/partyCenter.vue#L298` |
| `column__partyCenter__c002__bannerList` | `data.total` | `total` | 是 | - | `src/views/column/partyCenter/partyCenter.vue#L299` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__column__DraggedSvg`（`src/components/column/DraggedSvg.vue`，确定性：`confirmed`）
  - `comp__components__column__partyCenter__partyMember`（`src/components/column/partyCenter/partyMember.vue`，确定性：`conditional`）
  - `comp__components__column__partyCenter__partySurvey`（`src/components/column/partyCenter/partySurvey.vue`，确定性：`conditional`）
  - `comp__components__column__partyCenter__partyNews`（`src/components/column/partyCenter/partyNews.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `pc__ColumnEdit`（参数：categoryName, categorySn，`src/views/column/partyCenter/partyCenter.vue#L220-L226`）
  - `push` → `new__NewsEvents`（参数：无，`src/views/column/partyCenter/partyCenter.vue#L235-L237`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__column__DraggedSvg`：轮播表格首列以 <template><DraggedSvg/></template> 渲染拖拽手柄图标（Sortable handle 选择器 .draggedSvg），是排序拖拽的唯一把手。（`src/views/column/partyCenter/partyCenter.vue#L26`, `src/utils/sortOrder.js#L75-L77`）
- **[shared_component_open]** `comp__components__column__partyCenter__partyMember`：categoryList 中出现 categorySn === 2201 的栏目时条件挂载 party-member（党组成员维护表格组件，内部含 partyMemberList / partyMemberDelete 两个接口）。（`src/views/column/partyCenter/partyCenter.vue#L75`）
- **[shared_component_open]** `comp__components__column__partyCenter__partySurvey`：categorySn === 2203 时挂载 party-survey（党建问卷，内含 getDetailByCategorySn 接口），并把 :category 传入、监听 changeName 触发父级刷新栏目列表。（`src/views/column/partyCenter/partyCenter.vue#L77-L78`）
- **[shared_component_open]** `comp__components__column__partyCenter__partyNews`：categorySn === 2205 时挂载 party-news（党建动态文章表格，内含 /admin/infoApp/article/list 接口）；但 categoryList 已在 newsCategoryList 中过滤掉 2205，正常数据下该分支不会挂载。（`src/views/column/partyCenter/partyCenter.vue#L84`, `src/views/column/partyCenter/partyCenter.vue#L276`）
- **[storage_write]** `localStorage:partyType`：created 中读取 partyType 后立即 removeItem 清理；beforeRouteLeave 中 setItem('partyType', this.activeName) 记录当前停留的栏目 Tab，供下次返回时恢复。（`src/views/column/partyCenter/partyCenter.vue#L194-L197`, `src/views/column/partyCenter/partyCenter.vue#L206-L209`）
- **[vuex_write]** `Vuex:PAGE_COMMON_STATE`：「去查看」时 commit('PAGE_COMMON_STATE', ['NewsEvents', {lastCategorySn: row.categorySn}])，把栏目编号交给新闻动态列表页作为初始筛选条件。（`src/views/column/partyCenter/partyCenter.vue#L231-L233`）
- **[route_navigation]** `/pc/ColumnEdit（pc__ColumnEdit）`：「去修改」以 query {categoryName: '协会党建', categorySn: 22} push 栏目编辑页，用于修改党建模块名称、排序与上下线。（`src/views/column/partyCenter/partyCenter.vue#L219-L227`）
- **[route_navigation]** `/new/NewsEvents（new__NewsEvents）`：栏目「去查看」在 row.online 为真、且 categorySn 非空时写入 Vuex 后 push 新闻动态列表页。（`src/views/column/partyCenter/partyCenter.vue#L229-L238`）
- **[file_upload_cos]** `src/api/cos.js#cosUploadFile`：轮播图经 el-upload 的 http-request 钩子 httpRequestCos 上传至 COS（目录参数 module/banner），返回地址写入 slideObj.banner 后随新增/编辑一起提交。（`src/views/column/partyCenter/partyCenter.vue#L325-L329`, `src/views/column/partyCenter/partyCenter.vue#L153`）

- **边界/异常**：newsCategoryList 返回 errno !== 0 → 只 warning(res.errmsg) 并 return，categoryList 保持原值，动态栏目 Tab 不更新。（`src/views/column/partyCenter/partyCenter.vue#L266-L277`）
- **边界/异常**：后端栏目列表包含 categorySn === 2205（党史学习） → 被 `.filter(item => item.categorySn !== 2205)` 剔除，因此 2205 对应的 party-news 面板在正常数据下不会渲染——该 v-else-if 分支属模板遗留、无入口（不可达），源码注释记录了移除该栏目的讨论。（`src/views/column/partyCenter/partyCenter.vue#L276`, `src/views/column/partyCenter/partyCenter.vue#L84`, `src/views/column/partyCenter/partyCenter.vue#L268-L275`）
- **边界/异常**：点击「确 定」时 slideObj.banner 为空 → warning「请上传轮播图！」并 return，不发起 bannerCreate。（`src/views/column/partyCenter/partyCenter.vue#L341`）
- **边界/异常**：上传文件类型不是 jpg/jpeg/png，或 file.size / 1024 / 1024 > 10 → beforeUpload 分别 warning「只能上传jpg，png格式的图片！」/「单张照片不能超过10M！」并 return false，阻断本次上传。（`src/views/column/partyCenter/partyCenter.vue#L314-L323`）
- **边界/异常**：goList(row) 时 row.online 为假 → warning「请先上线！」并 return，既不写 Vuex 也不跳转 new__NewsEvents。（`src/views/column/partyCenter/partyCenter.vue#L229-L234`）
- **边界/异常**：bannerList 返回 errno !== 0 → 只 warning(res.errmsg) 并 return，list / count 保持上一次数据，不渲染空态。（`src/views/column/partyCenter/partyCenter.vue#L294-L300`）
- **边界/异常**：bannerCreate / update / bannerDelete / bannerOnline 返回 errno !== 0 → 统一以 warning(res.errmsg) 提示且不刷新列表（新增/编辑弹窗也保持打开）；新增/编辑弹窗按钮 loading 由 setTimeout 1000ms 复位（删除/上下线本身没有 loading 状态）。（`src/views/column/partyCenter/partyCenter.vue#L350-L360`, `src/views/column/partyCenter/partyCenter.vue#L381-L391`, `src/views/column/partyCenter/partyCenter.vue#L401-L406`, `src/views/column/partyCenter/partyCenter.vue#L418-L423`）
- **边界/异常**：del / _online 的 $confirm(...).then(...) 以及 _add / confirmUpdate / bannerDelete / bannerOnline 的请求 .then 链都没有 catch，_add / confirmUpdate 的 loading 复位也写在 .then 内部 → 取消二次确认时 $confirm 返回的 Promise 被 reject 而无人处理，产生未捕获 rejection（页面不做任何提示、也不复位状态）；请求发生网络层异常（axios reject；除 401/556 走登录过期处理外，全局响应拦截器会弹「后台不能连接，请检查网络或联系协会易系统管理员」）时 .then 不执行，既不刷新列表，_add / confirmUpdate 的 this.loading 也不会复位，弹窗按钮会一直停在 loading 状态。（`src/views/column/partyCenter/partyCenter.vue#L340-L361`, `src/views/column/partyCenter/partyCenter.vue#L372-L392`, `src/views/column/partyCenter/partyCenter.vue#L394-L408`, `src/views/column/partyCenter/partyCenter.vue#L410-L425`, `src/plugins/axios.js#L177-L197`）
- **边界/异常**：模板未绑定的死代码方法与未使用导入 → edit()（仅 this.$message.success('123')）、drag(e, item)、drop(e, nItem) 在模板中都没有任何 @事件绑定，属无入口的不可达死代码；模块顶部 import 的 bannerMove 也从未被调用。（`src/views/column/partyCenter/partyCenter.vue#L240-L258`, `src/views/column/partyCenter/partyCenter.vue#L146`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：party-member / party-survey / party-news 三个动态栏目组件的内部逻辑未在本页切片展开（分别含 2 / 1 / 1 个接口：partyMemberList、partyMemberDelete、getDetailByCategorySn、/admin/infoApp/article/list），其列表、写操作与跳转细节需看组件自身的调用链。（`src/views/column/partyCenter/partyCenter.vue#L75-L89`）
- **[other]**（`refId=None`）：mounted 中的拖拽排序通过注入 apiMethod=updateBannerSort 间接调用 POST /admin/banner/move，该调用未被页面契约解析为 apiCalls[].callId，因此本说明按源码描述该副作用而不虚构 callId。（`src/views/column/partyCenter/partyCenter.vue#L212-L218`, `src/api/sortOrder.js#L31-L33`）
- **[runtime_dependent]**（`refId=None`）：轮播列表的「序号」列支持 el-table 原生 sortable 排序，而后端返回顺序由 sortOrder 字段决定；两者与拖拽排序产生的 sortOrder 之间如何互相覆盖，取决于运行时数据，源码内无额外归一化逻辑。（`src/views/column/partyCenter/partyCenter.vue#L28`, `src/utils/sortOrder.js#L93-L117`）
