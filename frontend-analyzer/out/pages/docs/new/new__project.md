# `/new/project` — 信息发布 > 项目合作

- **`pageId`**：`new__project` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/publish/project/project.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L539-L546`

## 一、页面概览

「项目合作」页（/new/project）位于「信息发布 -> 项目合作」，入口模板只有一行 <supplydemand :pageType="2">，页面自身不直接发起任何后端请求（0-API）。左侧菜单显隐由 permission.js 依据后端返回的 res.path 重算 meta.hidden 决定；路由准入只校验登录态（本路由不在免登录白名单内），不按后端菜单路径拦截 URL 直达。项目合作信息的列表查询、状态/分类/关键词筛选、置顶、上线/下线、删除、浏览显示次数、代发布与编辑跳转、浏览次数明细、发布人抽屉全部由共享组件 comp__views__publish__supplydemand__supplyDemand（pageType=2）内部完成（/admin/supplyDemand/list、/admin/supplyDemand/online、/admin/supplyDemand/onTop、/admin/supplyDemand/delete、/admin/supplyDemand/updateViewDisplay、/admin/supplyTag/list）。pageType=2 使「供求类型」下拉、发布设置、权限设置、评论、上轮播与服务窗口配置组件均不渲染，业务接口与鉴权全部发生在共享组件内部。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「信息发布 -> 项目合作」进入 /new/project（父路由 path=/new、name=new、redirect=/new/ChamberGuide），也可由已登录管理员直接通过 URL 打开；本页无独立上游列表页入口。
- **URL 参数**：本页不读取 $route.query 与 $route.params；项目合作类型由固定 prop :pageType="2" 传入组件并写入 pageTypeThat，筛选与分页状态由 pageStateMixin 缓存在 Vuex pageCommonState。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/project`） · 静态隐藏：`False`
- 静态路由表未声明 hidden（staticHidden: false），也没有 meta.adminPerm，且不在 permission.js 的硬编码隐藏名单内。
- 运行时由 permission.js 第 42–44 行重算 child.meta.hidden：未设置 adminPerm 的菜单按 checkPathExistence(role, '/new', '/new/project') 判断后端返回的菜单路径是否包含本路径——后端返回 /new/project 时左侧显示「信息发布 -> 项目合作」，未返回时隐藏；该计算只影响左侧导航显隐，不影响路由注册。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不属于免登录白名单（whiteList 不含本路径）且 requiresLogin 为真：beforeEach 中 getShId() / getAdminId() / getAuthorization() 任一为空即 next({ path: '/login' })；whiteList 内的路径在鉴权之前直接放行。
- 登录后 loadChamberRoutes 拉取协会详情并 router.addRoutes 全量注册 asyncRouterMap 动态路由；beforeEach 只按登录态与 to.matched 上的 meta.adminPerm 做准入，本路由无 adminPerm，也无 proRouter 物理裁剪，已登录管理员可直接通过 URL 打开。

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部数量文案按 pageTypeThat 分支：pageTypeThat === 1 时显示「供应数量 / 需求数量」，本页（pageTypeThat=2）走 v-else 显示「数量：{{ num || 0 }}」。
- 「供求类型」下拉、发布设置（setShow）、权限设置（toLimit）、表格「类型」列、「评论」按钮、「上轮播」按钮与 serviceWindow 组件均带 v-if="pageTypeThat === 1"，本页全部不渲染。
- 「分类」按钮文案为 {{ pageTypeThat === 1 ? '供求' : '项目合作' }} 分类，本页显示为「项目合作分类」，点击跳转 /new/projectTags。
- 状态列按行数据分支：audit === -1「未通过」；audit === 0 橙色「待审核」并带审核图标（@click="popupDialog_modify(scope.row)"）；isExpire 为真时红色「已过期」；audit === 1 && online === true「已上线」并带「通知」图标（@click.stop="sendMsg(scope.row)"）；audit === 1 && online === false 橙色「已下线」。
- 操作列整块被 v-if="scope.row.audit != 0" 包裹（含「编辑」「删除」）；「上线/下线」按钮另需 v-if="scope.row.audit == 1"，文案按 scope.row.online 显示「下线」或「上线」。
- 置顶列按钮文案为 {{ scope.row.onTop ? "已置顶" : "未置顶" }}，点击统一走 popupDialog_onTop，按 row.onTop ^ 1 提交取反后的值。
- 发布人姓名按 :class="{'xhy-link-o': !isIdEmpty(userId)}" 决定是否呈现可点击链接样式（userId 为空则不显示链接色）。
- 页面底部挂载 <member-drawer ref="memberDrawer"> 与 <user-drawer ref="userDrawer">，供全局混入 drawerOpen 打开用户/会员抽屉。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件（先于组件自身 created 执行） → 组件混入 pageStateMixin 与 common mixin，pageStateMixin 的 created 先以 this.$route.fullPath 为 key 读取 Vuex pageCommonState，把与当前 data 同名的缓存字段（page / limit / expireStatus / audit / selectType / keyWord / pageTypeThat / tagType / supplyType）回填；首次进入无缓存对象时循环体不执行。；结果：从其他页返回本页时沿用上次的页码、状态筛选、分类与关键词（upline 不在缓存清单内，「已上线」筛选的返回态见边界情况）。 （证据：`src/common/pageStateMixin.js#L10-L20`, `src/views/publish/supplydemand/supplyDemand.vue#L279`）
2. **[created]** 条件：无条件 → 组件 created 中声明离开页面需要缓存的字段 needSetDataKeyMixin = ['page', 'limit', 'expireStatus', 'audit', 'selectType', 'keyWord', 'pageTypeThat', 'tagType', 'supplyType']，并把 this.pageType 赋给 this.pageTypeThat（本页为 2，驱动全部 pageTypeThat === 1 的渲染分支）。；结果：确定缓存字段清单并把「项目合作」类型（2）落到组件状态，后续所有按钮/列的显隐判断以此为准。 （证据：`src/views/publish/supplydemand/supplyDemand.vue#L378-L381`）
3. **[created]** 条件：无条件 → created 中连续同步发起两个首屏请求（按源码顺序、无 await 阻塞、异步并发完成）：先 this.requestList() 取 /admin/supplyDemand/list 分页数据，再 this.getSupplyTagList() 取分类级联选项；后者在 pageTypeThat === 2（isProject）时改用 /admin/supplyTag/list 且 params.type = 1。；结果：requestList 以 { shId, page, size: limit } 为基底（pageTypeThat === 2 时补 params.type = 2，tagType 非空时补 params.tagId，keyWord 非空时补 params.keyWord，默认 selectType === 0 会 delete params.online 与 params.audit）拉取后写入 tableData 并计算 num = res.total * 1、demandCount / supplyCount；getSupplyTagList 用 deepDeleteEmptyChildTags 清掉空 childTags 后作为「分类」el-cascader 的 options。 （证据：`src/views/publish/supplydemand/supplyDemand.vue#L383-L384`, `src/views/publish/supplydemand/supplyDemand.vue#L424-L446`, `src/views/publish/supplydemand/supplyDemand.vue#L536-L586`）

## 四、用户核心交互流

### 按状态、分类与关键词筛选项目合作信息（`flow_filter_list`）
- **触发入口**：`「状态」下拉、「分类」级联选择、标题/发布会员搜索框` / `@change="handleChange"（状态）、@change="searchTagChange"（分类 el-cascader）、@input="searchByTit"（关键词输入框）`（`src/views/publish/supplydemand/supplyDemand.vue#L11-L18`, `src/views/publish/supplydemand/supplyDemand.vue#L35-L43`, `src/views/publish/supplydemand/supplyDemand.vue#L48-L51`）
- **前置条件**：状态下拉内联选项：全部(0)、待审核(1)、未通过(2)、已上线(3)、已下线(4)、已过期(5)；分类级联 :props="{ label: 'tagName', value: 'id', children: 'childTags', emitPath: false }"，清空即回全部
  1. 条件：仅在状态下拉变更时 → handleChange(e) 先把 expireStatus 置 false，再按值映射：e == 1 → audit=0；e == 2 → audit=-1；e == 3 → audit=1 且 upline=1；e == 4 → audit=1 且 upline=0；e == 5 → expireStatus=true；最后 page=1 并调用 requestList()。 → 结果：requestList 按 audit / online / expireStatus 组装查询参数（expireStatus 为真时 audit=1 且 expireStatus=true；audit > 0 时同时下发 online；selectType === 0 时反而删除 online 与 audit），列表与「数量」统计同步刷新。 （`src/views/publish/supplydemand/supplyDemand.vue#L477-L494`, `src/views/publish/supplydemand/supplyDemand.vue#L536-L563`）
  2. 条件：仅在分类级联变更或关键词输入时 → searchTagChange() 与 searchByTit(val) 都把 page 置 1 后调用 requestList()；分类提交为 params.tagId，关键词提交为 params.keyWord。 → 结果：按所选分类或标题/发布会员关键词从第 1 页重新查询，tagId 由级联的 emitPath: false 直接给出末级节点 id。 （`src/views/publish/supplydemand/supplyDemand.vue#L501-L510`, `src/views/publish/supplydemand/supplyDemand.vue#L561-L563`）

### 分页浏览项目合作信息（`flow_paging`）
- **触发入口**：`底部分页器（页码 / 每页条数）` / `@current-change="handleCurrentChange" / @size-change="handleSizeChange"`（`src/views/publish/supplydemand/supplyDemand.vue#L252-L255`）
- **前置条件**：分页器 :page-sizes="pageSizeArrayMixin"，:total="num"（取自列表接口 res.total * 1）
  1. 条件：仅在页码或每页条数变化时 → handleSizeChange(size) 置 limit=size、page=1 后调用 requestList()；handleCurrentChange(page) 置 page 为该值后调用 requestList()。 → 结果：按新的 page / size 重新拉取，返回后清空表格勾选（clearSelection）并重置 selectedRow。 （`src/views/publish/supplydemand/supplyDemand.vue#L495-L499`, `src/views/publish/supplydemand/supplyDemand.vue#L512-L515`, `src/views/publish/supplydemand/supplyDemand.vue#L565-L582`）

### 置顶 / 取消置顶项目合作信息（`flow_toggle_on_top`）
- **触发入口**：`「{{ scope.row.onTop ? "已置顶" : "未置顶" }}」` / `@click="popupDialog_onTop(scope.row)"`（`src/views/publish/supplydemand/supplyDemand.vue#L160-L166`）
- **前置条件**：已置顶文案带橙色（:style="scope.row.onTop ?'color: orange;':''"）；二次确认：您确定要置顶/取消置顶【标题】吗？（标题随 row.onTop 变化）
  1. 条件：仅在 $confirm 确认后 → await updateSupplyDemandOnTop({ id: row.id, onTop: row.onTop ^ 1 })，成功时按 res.errno === 0 判定后调用 requestList() 刷新。 → 结果：按 errno === 0 用 success / warning 弹出 res.errmsg；成功时刷新列表使「已置顶/未置顶」状态与置顶色同步更新。取消 $confirm 时 await 以 'cancel' reject 且无 try/catch，后续不发包、控制台出现未处理的 Promise 拒绝。 （`src/views/publish/supplydemand/supplyDemand.vue#L663-L669`）

### 项目合作信息上线 / 下线（`flow_online_offline`）
- **触发入口**：`「下线」（online 为真）/「上线」（online 为假）` / `@click="popupDialog_offline(scope.row)"（v-if="scope.row.audit == 1"）`（`src/views/publish/supplydemand/supplyDemand.vue#L240-L242`）
- **前置条件**：按钮仅在 audit == 1（审核通过）的行显示，文案随 scope.row.online 变化；弹窗标题：row.online 为真走「栏目下线」，否则走「栏目上线」；正文由 offlineMsgTemplate / onlineMsgTemplate 替换 %CATEGORY% 为 row.title
  1. 条件：仅在点击「上线/下线」时 → popupDialog_offline(row) 不直接发包，而是按 row.online 分支设置 offlineMsg / onlineMsg 并打开对应 el-dialog。 → 结果：弹出「栏目下线」或「栏目上线」确认弹窗，正文提示该栏目将不在前端小程序界面中显示/将显示。 （`src/views/publish/supplydemand/supplyDemand.vue#L96-L113`, `src/views/publish/supplydemand/supplyDemand.vue#L720-L728`）
  2. 条件：仅在确认弹窗点击「确 定」时 → submit_offline() / submit_online() 先以 stateChange(false) / stateChange(true) 调用 uplineSupplyDemand({ id: this.selectedRow.id, online: flag })（未 await），随后立即关闭「栏目上线/栏目下线」弹窗；请求结果在 then 内异步处理。 → 结果：成功提示「操作成功」；随后按 (index) % this.limit === 0 && this.page != 1 && this.tableData.length == 1 判断是否退页，再 requestList() 刷新。 （`src/views/publish/supplydemand/supplyDemand.vue#L517-L534`, `src/views/publish/supplydemand/supplyDemand.vue#L730-L738`）

### 删除项目合作信息（`flow_delete_item`）
- **触发入口**：`「删除」` / `@click="popupDialog_delete(scope.row)"`（`src/views/publish/supplydemand/supplyDemand.vue#L239`）
- **前置条件**：按钮位于 v-if="scope.row.audit != 0" 的操作按钮组内；确认弹窗正文：您确定要删除【标题】吗？删除之后，该栏目将不在前端小程序界面中显示，请谨慎操作！
  1. 条件：仅在点击「删除」时 → popupDialog_delete(row) 记录 this.id = row.id，用 deleteMsgTemplate 替换 %CATEGORY% 后打开「信息删除」弹窗。 → 结果：弹出「信息删除」确认弹窗，正文带入被删除信息的标题。 （`src/views/publish/supplydemand/supplyDemand.vue#L86-L93`, `src/views/publish/supplydemand/supplyDemand.vue#L712-L718`）
  2. 条件：仅在确认弹窗点击「确 定」时 → submit_delete() 先调用 requestDelete(this.id) → deleteSupplyDemand({ id })，随后关闭「信息删除」弹窗（弹窗关闭不等待请求返回）。 → 结果：成功时先用 delUpdatePage({ oldPage: this.page, data: this.tableData }) 修正页码再 requestList() 刷新；失败 warning(res.errmsg)。 （`src/views/publish/supplydemand/supplyDemand.vue#L588-L596`, `src/views/publish/supplydemand/supplyDemand.vue#L740-L743`）

### 修改「浏览显示」次数（`flow_edit_view_display`）
- **触发入口**：`「浏览显示」列的数字与编辑图标（el-popover, trigger="click"）` / `@hide="saveViewDisplay(scope)"（输入结束后点击外部收起浮层触发保存）`（`src/views/publish/supplydemand/supplyDemand.vue#L181-L208`）
- **前置条件**：@after-enter 时把 noteTextarea 初始化为该行 viewDisplay；输入框 maxlength=8 且 oninput 正则剔除非数字字符
  1. 条件：仅在 row.id 存在且 this.noteTextarea !== row.viewDisplay 时 → 调用 updateViewDisplay({ id: row.id, viewDisplay: this.noteTextarea })（未显式传 shId，由全局 handleCommonParams 注入）。 → 结果：errno !== 0 时 warning(res.errmsg)；成功时把 row.viewDisplay 置为新值并 tableData.splice(index, 1, row) 就地更新，提示「浏览显示已修改」后清空 noteTextarea。 （`src/views/publish/supplydemand/supplyDemand.vue#L390-L409`）

### 代发布 / 编辑项目合作信息（`flow_goto_edit`）
- **触发入口**：`「代发布」/「编辑」/「待审核」` / `@click="addSupplyDemand()"、@click="popupDialog_modify(scope.row)"（操作列「编辑」与状态列「待审核」图标共用）`（`src/views/publish/supplydemand/supplyDemand.vue#L58`, `src/views/publish/supplydemand/supplyDemand.vue#L235`, `src/views/publish/supplydemand/supplyDemand.vue#L217-L221`）
- **前置条件**：「代发布」常驻右上角；「编辑」仅在 audit != 0 的操作组内；「待审核」图标仅在 audit === 0 时出现；pageTypeThat === 2 时两个入口都跳 /new/projectEdit（pageTypeThat === 1 时跳 /new/supplyDemandEdit）
  1. 条件：仅在点击「代发布」时 → addSupplyDemand() 判断 pageTypeThat === 2 后执行 this.$router.push({ path: '/new/projectEdit' })（不带 query）。 → 结果：进入项目合作编辑页新增一条信息。 （`src/views/publish/supplydemand/supplyDemand.vue#L598-L608`）
  2. 条件：仅在点击「编辑」或「待审核」时 → popupDialog_modify(row) 在 row 存在且 pageTypeThat === 2 时执行 this.$router.push({ path: '/new/projectEdit', query: { id: row.id } })。 → 结果：带 id 进入编辑页修改该条项目合作信息；row 为空时方法直接返回不跳转。 （`src/views/publish/supplydemand/supplyDemand.vue#L635-L653`）

### 打开项目合作分类管理页（`flow_goto_project_tags`）
- **触发入口**：`「项目合作分类」（模板文案 {{ pageTypeThat === 1 ? '供求' : '项目合作' }} 分类）` / `@click="goSupplyTagList"`（`src/views/publish/supplydemand/supplyDemand.vue#L53-L56`）
  1. 条件：仅在 pageTypeThat !== 1 时走 else 分支（本页） → goSupplyTagList() 执行 this.$router.push({ path: '/new/projectTags' })；pageTypeThat === 1 的 /new/supplyTag 分支在本页不可达。 → 结果：跳转项目合作分类管理页，返回后本页通过 pageStateMixin 恢复筛选条件。 （`src/views/publish/supplydemand/supplyDemand.vue#L460-L470`）

### 查看项目合作浏览次数明细（`flow_view_spec_read`）
- **触发入口**：`「浏览次数」列的眼睛图标` / `@click="handle_view(scope.row)"`（`src/views/publish/supplydemand/supplyDemand.vue#L174-L180`）
- **前置条件**：浏览次数为空时显示 0（{{ scope.row.viewCount || 0 }}）
  1. 条件：无条件 → handle_view(row) 执行 this.$router.push({ path: '/new/specRead', query: { id: row.id, title: row.title, type: 'supply' } })。 → 结果：进入阅读/浏览明细页；注意 type 固定传 'supply'（并非 'project'），明细页按供求口径展示。 （`src/views/publish/supplydemand/supplyDemand.vue#L412-L421`）

### 向已上线信息的发布人发送通知（`flow_send_notice`）
- **触发入口**：`「已上线」状态后的通知图标（title="通知"）` / `@click.stop="sendMsg(scope.row)"`（`src/views/publish/supplydemand/supplyDemand.vue#L223-L226`）
- **前置条件**：该图标仅在 scope.row.audit === 1 && scope.row.online === true 时渲染
  1. 条件：无条件 → sendMsg(row) 执行 this.$router.push({ path: '/notice/msgSend', query: { msgType: row.type === 2 ? 44 : 43, id: row.id } })。 → 结果：跳转消息发送页，msgType 按信息类型区分（type === 2 取 44，否则 43）并带入该条信息 id。 （`src/views/publish/supplydemand/supplyDemand.vue#L471-L476`）

### 查看发布人用户抽屉（`flow_open_user_drawer`）
- **触发入口**：`「发布人」列的姓名（{{ userName }}）` / `@click="drawerOpen({type:'toUser',idObj:{userId: userId}})"`（`src/views/publish/supplydemand/supplyDemand.vue#L150-L156`）
- **前置条件**：userId 为空时姓名不呈现链接色（:class="{'xhy-link-o': !isIdEmpty(userId)}"），drawerOpen 也会因 isIdEmpty(userId) 直接 return；页面底部挂载 <user-drawer ref="userDrawer"> 提供抽屉实例
  1. 条件：仅在 userId 非空时 → 全局混入 commonMixins 的 drawerOpen({ type: 'toUser', idObj })：先做 isIdEmpty(idObj.userId) 判空，再在 $nextTick 中调用 this.$refs.userDrawer.openDrawer(idObj) 打开用户抽屉。 → 结果：右侧滑出用户详情抽屉；若抽屉实例尚未挂载，仅 console.warn('The Drawer component is not yet mounted.') 而不报错。 （`src/views/publish/supplydemand/supplyDemand.vue#L256-L257`, `src/common/mixins/commonMixins.js#L38-L59`）


## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__views__publish__supplydemand__supplyDemand`（`src/views/publish/supplydemand/supplyDemand.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__views__publish__supplydemand__supplyDemand`：本页唯一内容为共享组件 supplyDemand（pageType=2 项目合作），由其渲染数量统计、状态/分类/关键词筛选、表格各列（含置顶、浏览显示、状态、操作）、四个确认弹窗、分页器与用户/会员抽屉；所有业务接口均在该组件内部发起。（`src/views/publish/project/project.vue#L1-L2`, `src/views/publish/supplydemand/supplyDemand.vue#L3-L60`, `src/views/publish/supplydemand/supplyDemand.vue#L283-L288`）
- **[api_mutation]** `POST /admin/supplyDemand/onTop、POST /admin/supplyDemand/online、POST /admin/supplyDemand/delete、POST /admin/supplyDemand/updateViewDisplay`：行内写操作直接改变后端数据：置顶写 onTop 取反值、上下线写 online 布尔、删除按 id 提交删除请求、浏览显示写展示次数；除浏览显示为就地更新行外，其余成功后都会 requestList() 刷新整表。（`src/views/publish/supplydemand/supplyDemand.vue#L517-L534`, `src/views/publish/supplydemand/supplyDemand.vue#L588-L596`, `src/views/publish/supplydemand/supplyDemand.vue#L663-L669`, `src/views/publish/supplydemand/supplyDemand.vue#L390-L409`）
- **[route_navigation]** `new__projectEdit / new__projectTags / new__specRead / notice__msgSend`：四类跨页跳转：代发布与编辑 → /new/projectEdit（编辑带 query.id）、项目合作分类 → /new/projectTags、浏览次数 → /new/specRead?id&title&type=supply、通知图标 → /notice/msgSend?msgType&id。（`src/views/publish/supplydemand/supplyDemand.vue#L412-L421`, `src/views/publish/supplydemand/supplyDemand.vue#L460-L476`, `src/views/publish/supplydemand/supplyDemand.vue#L598-L653`）
- **[vuex_write]** `Vuex:pageCommonState`：离开本页（pageStateMixin.beforeDestroy）时把 needSetDataKeyMixin 声明的 page / limit / expireStatus / audit / selectType / keyWord / pageTypeThat / tagType / supplyType 写入 this.$store.state.pageCommonState[this.$route.fullPath]，供下次进入恢复。（`src/views/publish/supplydemand/supplyDemand.vue#L379`, `src/common/pageStateMixin.js#L22-L28`, `src/common/pageStateMixin.js#L35-L39`）

- **边界/异常**：/admin/supplyDemand/list 返回 errno !== 0 → requestList 直接 $message.warning(res.errmsg) 返回，tableLoading 不会被置回 false（该次请求未进入成功分支），tableData 与 num 保持上一次的值。（`src/views/publish/supplydemand/supplyDemand.vue#L565-L567`）
- **边界/异常**：本页（pageType=2）上「上轮播」与「供求轮播」弹窗 → popupDialog_slide 与 toSlide 方法虽存在于组件中，但触发按钮带 v-if="... && pageTypeThat === 1"，本页不渲染该按钮，因此这两个方法在本页无入口、不可达（死代码分支），轮播弹窗也不会出现。（`src/views/publish/supplydemand/supplyDemand.vue#L243-L246`, `src/views/publish/supplydemand/supplyDemand.vue#L655-L697`）
- **边界/异常**：本页（pageType=2）上「发布设置」「权限设置」「评论」与服务窗口配置 → 四处入口均受 pageTypeThat === 1 限制而不渲染：发布设置 setShow / 权限设置 toLimit（跳 /user/roleList）、评论 goCommentList（跳 /dashboard/reply）、serviceWindow 组件（:type="2"），故项目合作页无发布次数配置、无权设置入口、无评论列按钮、无服务窗口绑定入口。（`src/views/publish/supplydemand/supplyDemand.vue#L45`, `src/views/publish/supplydemand/supplyDemand.vue#L52`, `src/views/publish/supplydemand/supplyDemand.vue#L57`, `src/views/publish/supplydemand/supplyDemand.vue#L236-L238`）
- **边界/异常**：上下线确认弹窗点「确 定」时 this.selectedRow 为空（表格行从未被点击选中） → stateChange 读取 this.selectedRow.id 会抛错；但 selectedRow 由表格 @row-click → selectCheckBox(row) 赋值，点击行内「上线/下线」按钮时该 click 会冒泡到行并先写入 selectedRow，正常点击路径下不会为空，只有绕过行点击（如程序化调用 submit_online/submit_offline）时才可能读到 undefined 报错。删除路径不依赖 selectedRow（requestDelete 用 this.id），可正常删除。（`src/views/publish/supplydemand/supplyDemand.vue#L517-L521`, `src/views/publish/supplydemand/supplyDemand.vue#L588-L591`, `src/views/publish/supplydemand/supplyDemand.vue#L127-L132`）
- **边界/异常**：把状态筛选选为「已上线」后离开本页再返回（pageStateMixin 恢复缓存态） → needSetDataKeyMixin 只缓存 page / limit / expireStatus / audit / selectType / keyWord / pageTypeThat / tagType / supplyType，不含 upline；返回后 selectType 与 audit 复原但 upline 回到默认 0，requestList 对 audit > 0 会下发 audit=1&online=0，列表实际按「已下线」口径查询，与下拉仍显示「已上线」不一致（选「已下线」时 upline 本就为 0，不受影响）。（`src/views/publish/supplydemand/supplyDemand.vue#L355`, `src/views/publish/supplydemand/supplyDemand.vue#L379`, `src/views/publish/supplydemand/supplyDemand.vue#L477-L494`, `src/common/pageStateMixin.js#L10-L20`）
- **边界/异常**：列表返回的 userName 为 null 或 undefined → requestList 对每行无条件执行 decodeURI(list[i].userName)，非字符串入参会被转成字符串 'null'/'undefined' 后原样返回，发布人列可能显示为 null 字样。（`src/views/publish/supplydemand/supplyDemand.vue#L576-L579`）
- **边界/异常**：删除/浏览显示/上下线与置顶接口未显式传 shId → deleteSupplyDemand({ id })、updateViewDisplay({ id, viewDisplay })、uplineSupplyDemand({ id, online })、updateSupplyDemandOnTop({ id, onTop }) 只传业务字段，协会维度由全局 handleCommonParams 在未携带 shId 时自动注入当前协会 ID（传 -1 时删除该字段）。（`src/views/publish/supplydemand/supplyDemand.vue#L588-L591`, `src/views/publish/supplydemand/supplyDemand.vue#L401`, `src/views/publish/supplydemand/supplyDemand.vue#L518-L521`, `src/plugins/axios.js#L226-L243`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：本页为纯包装页（模板仅 <supplydemand :pageType="2">），列表查询、筛选、置顶、上下线、删除、浏览显示、代发布/编辑跳转与发布人抽屉全部在共享组件 supplyDemand 内部实现，页面契约 apiCalls 为 0；组件内部的 /admin/supplyDemand/list、/admin/supplyDemand/online、/admin/supplyDemand/onTop、/admin/supplyDemand/delete、/admin/supplyTag/list、/admin/supplyDemand/updateViewDisplay 调用点未在本页契约中单列，因此 steps.coveredCallIds 全为空数组。（`src/views/publish/project/project.vue#L1-L2`, `src/views/publish/supplydemand/supplyDemand.vue#L424-L446`, `src/views/publish/supplydemand/supplyDemand.vue#L536-L596`）
- **[runtime_dependent]**（`refId=None`）：列表展示与操作可用性依赖后端返回的 audit（-1/0/1）、online（布尔）、isExpire、childTags、total、demandCount/supplyCount 等字段；其中「数量」文案在本页取 num（res.total * 1），demandCount/supplyCount 仅 pageTypeThat === 1 时展示。（`src/views/publish/supplydemand/supplyDemand.vue#L5-L9`, `src/views/publish/supplydemand/supplyDemand.vue#L574-L583`）
