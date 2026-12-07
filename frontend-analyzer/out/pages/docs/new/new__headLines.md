# `/new/headLines` — 信息发布 > 首页头条

- **`pageId`**：`new__headLines` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/publish/headLines/headLines.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L458-L466`

## 一、页面概览

「首页头条」页（/new/headLines）位于「信息发布 -> 首页头条」，管理协会小程序首页头条记录（自定义、会费缴纳、新闻动态、赞助捐赠、会员入会、协会活动 6 类）的新增、修改、删除与上下线，并可配置允许显示的头条类型。左侧菜单显隐由后端 res.path 动态重算，页面直达只受登录态约束，无 adminPerm 与菜单路径拦截。列表由共享组件 xhy-table 承载（含多选与「已选 N 项」批量条），数据来自 /admin/infoApp/headline/list，单条上线/下线走 /admin/infoApp/headline/onlineRecord，删除走 /admin/infoApp/headline/deleteRecord，头条类型开关读写 /admin/chamberConfig/globalConfig 与 /admin/chamberConfig/updateGlobalConfig；新增/编辑通过 let api = params.id ? updateHeadline : addHeadline 动态派发。

## 二、四层权限与入口约束

- **访问入口**：从左侧导航「信息发布 -> 首页头条」进入 /new/headLines；已登录管理员也可直接在地址栏输入该路径访问。本页无跨页跳转出口，新增/编辑均在页内弹窗完成。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/headLines`） · 静态隐藏：`False`
- 静态路由（asyncRouterMap 子路由）未声明 hidden、未配置 meta.adminPerm，也不在 permission.js 硬编码隐藏名单内
- 左侧菜单显隐由 permission.js 第 42-44 行按后端返回的 res.path 重算 child.meta.hidden：后端返回该路径时菜单项显示，未返回时隐藏；该计算只决定左侧导航是否出现，不参与路由注册与直达判定

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由未列入 whiteList；permission.js 的 beforeEach 要求 getShId() 与 getAdminId() 与 getAuthorization() 同时存在，否则 next({path: '/login', query}) 重定向登录页
- 登录后 permission.js 第 180-182 行先 loadChamberRoutes() 再全量注册动态路由，随后仅按登录态与 to.matched[].meta.adminPerm 拦截；本路由无 adminPerm 守卫、无 proRouter 物理裁剪，因此后端菜单路径不参与 URL 直达拦截

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部计数三段互斥显示：v-if="headlinesType==0" 显示「头条上线：{{ onlineCount }}/{{ total }}」，v-if="headlinesType==1" 显示「头条上线：{{ count }}/{{ total }}」，v-if="headlinesType==2" 显示「头条下线：{{ count }}/{{ total }}」
- 批量条由 xhy-table 的 #batch 插槽渲染，仅当已勾选行（selectedRows.length 非 0）时整条出现；其中「下线」span 受 v-if='headlinesType != 2' 控制，「删除」span 无显隐条件
- 状态列：span v-if='!scope.row.expired&&scope.row.upline' 显示「已上线」，span v-if='scope.row.expired||scope.row.upline==0' 显示橙色「未上线」
- 行内操作列：「下线」按钮 v-if='!scope.row.expired&&scope.row.upline'，否则走 v-else 渲染「上线」按钮，两者都调用 popupDialog_offline(scope.row)
- 类型列按 type 分段渲染：0 自定义、1 会费缴纳、2 新闻动态、3 赞助捐赠、4 或 6 会员入会、5 协会活动
- 「头条设置」弹窗的复选框组由 headMap 六项类型 v-for 渲染（自定义头条/会费缴纳/新闻动态/赞助捐赠/会员入会/协会活动），勾选值绑定 setList

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：7 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 8 处前端调用点全部命中后端契约（对应 7 条去重后端路由，属跨 2 个后端服务：`xhy-api`（2 条）、`xhy-info-service`（5 条）），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[mounted]** 条件：无条件 → mounted 调用 this.requestList(1)：params 取 shId = this.$store.state.shId、page、limit，仅在 this.headlinesType != 0 时附加 onlineStatus（headlinesType == 1 取 1，否则取 0）；请求期间 tableLoading 置 true。（覆盖 `callId`: new__headLines__c004__headlineList）；结果：成功后按 (page - 1) * limit + i + 1 生成行序号 index、用 getExpiredTime 计算 expired，写入 tableData/total/count/onlineCount 供顶部计数；then 回调末尾无条件把 tableLoading 复位为 false，清空选中态则由 $nextTick 中的 this.$refs.Table?.clearSelection() 完成（该回调晚于 tableLoading 复位执行）。 （证据：`src/views/publish/headLines/headLines.vue#L262-L264`, `src/views/publish/headLines/headLines.vue#L303-L339`, `src/views/publish/headLines/headLines.vue#L341-L351`）

## 四、用户核心交互流

### 按上线状态筛选头条列表（`flow_type_filter`）
- **触发入口**：`el-select（全部 / 已上线 / 已下线）` / `@change="typeChange()"`（`src/views/publish/headLines/headLines.vue#L8-L13`）
- **前置条件**：选项值为字符串 '0'/'1'/'2'，下拉带 clearable；筛选会重置页码为 1
  1. 条件：无条件 → typeChange() 先把 this.page 置 1，再调用 requestList(1)：headlinesType != 0 时 params.onlineStatus = this.headlinesType == 1 ? 1 : 0。（`callId`: new__headLines__c004__headlineList） → 结果：列表按上线状态过滤回到第 1 页，顶部计数随之切换为「头条上线」或「头条下线」组合。 （`src/views/publish/headLines/headLines.vue#L353-L357`, `src/views/publish/headLines/headLines.vue#L303-L311`）

### 翻页与切换每页条数（`flow_pagination`）
- **触发入口**：`el-pagination（total, sizes, prev, pager, next）` / `@current-change="handleCurrentChange" / @size-change="handleSizeChange"`（`src/views/publish/headLines/headLines.vue#L148-L152`）
- **前置条件**：:current-page.sync="page" 与 :page-size.sync="limit" 双向同步，:page-sizes="pageSizeArrayMixin" 取自全局 mixin 的 [10, 20, 50, 100]
  1. 条件：点击页码时 → handleCurrentChange(page) 先把 this.page 置为目标页，再 requestList(page)。（`callId`: new__headLines__c004__headlineList） → 结果：表格切换到目标页数据，行 index 按新页号重算。 （`src/views/publish/headLines/headLines.vue#L359-L362`）
  2. 条件：切换每页条数时 → handleSizeChange() 把 this.page 置 1 后调用 requestList(1)（limit 已由 :page-size.sync 更新）。（`callId`: new__headLines__c004__headlineList） → 结果：回到第 1 页并按新条数展示。 （`src/views/publish/headLines/headLines.vue#L363-L366`, `src/common/mixins/commonMixins.js#L7-L13`）

### 配置允许显示的头条类型（`flow_headlines_set`）
- **触发入口**：`头条设置` / `@click="headLinesSet()"`（`src/views/publish/headLines/headLines.vue#L16`）
- **前置条件**：弹窗「头条设置」由 :visible.sync="setVis" 控制，复选框组 v-model="setList"，数据源 headMap 六项类型
  1. 条件：无条件 → headLinesSet() 调用 globalConfig({shId: this.$getShId()})：errno !== 0 时仅 warning(res.errmsg) 并 return；成功时 res = res.data || ''，setVis = true 打开弹窗，setList = res.headlineShow.split(',') || [] 回显已勾选类型。（`callId`: new__headLines__c001__globalConfig） → 结果：弹窗按后端 headlineShow 字段勾选已有类型（逗号分隔）。 （`src/views/publish/headLines/headLines.vue#L267-L276`, `src/views/publish/headLines/headLines.vue#L154-L170`）
  2. 条件：点击「确 定」 → saveHeadSet() 调用 updateGlobalConfig({headlineShow: this.setList.join(','), shId: this.$getShId()})，按 res.errno === 0 ? 'success' : 'warning' 提示 res.errmsg。（`callId`: new__headLines__c002__updateGlobalConfig） → 结果：errno === 0 时关闭弹窗，允许显示的头部类型随之更新；失败保持弹窗打开。 （`src/views/publish/headLines/headLines.vue#L278-L286`, `src/views/publish/headLines/headLines.vue#L167`）
  3. 条件：点击「取 消」 → 仅 setVis = false 关闭弹窗。 → 结果：不提交任何配置变更。 （`src/views/publish/headLines/headLines.vue#L168`）

### 添加或编辑头条内容（`flow_add_headline`）
- **触发入口**：`添加头条 / 行内「编辑」` / `@click="popupDialog_add()" / @click="popupDialog_add(scope.row)"`（`src/views/publish/headLines/headLines.vue#L17`, `src/views/publish/headLines/headLines.vue#L135`）
- **前置条件**：弹窗标题按 headLines.id ? '修改头条' : '添加头条' 切换（:visible.sync="dialogVisible_add"）；添加时 headLines 重置为 {upline: '1'}；编辑时 Object.assign({}, row) 并把 upline 转成字符串；expiredTime 复位为空
  1. 条件：无条件 → popupDialog_add(row) 按是否传入 row 区分新增/编辑后置 dialogVisible_add = true，弹窗回显头条内容（textarea，maxlength=400）、是否上线（0 下线 / 1 上线）与过期时间（datetime，yyyy-MM-dd HH:mm:ss）。 → 结果：新增/编辑弹窗打开并回显 headLines。 （`src/views/publish/headLines/headLines.vue#L416-L427`, `src/views/publish/headLines/headLines.vue#L52-L82`）
  2. 条件：点击「确 定」 → add() 先 Object.assign(this.headLines, {shId: this.$getShId()})，若 this.expiredTime 有值则覆盖 params.expiredTime；随后校验：content 为空提示「请输入头条内容」，expiredTime 为空提示「请选择过期时间」，命中即 return（弹窗保持打开）。 → 结果：校验通过才继续提交，否则仅提示不请求。 （`src/views/publish/headLines/headLines.vue#L466-L478`）
  3. 条件：校验通过后 → 以 let api = params.id ? updateHeadline : addHeadline 动态派发提交；errno == 0 时 success('成功！') 并 requestList(this.page) 刷新，否则 warning(res.errmsg)；无论成败都置 dialogVisible_add = false。（`callId`: new__headLines__c004__headlineList, new__headLines__c007__addHeadline） → 结果：头条新增或修改成功后列表刷新，弹窗关闭。 （`src/views/publish/headLines/headLines.vue#L479-L489`）

### 行内上线或下线单个头条（`flow_toggle_online_row`）
- **触发入口**：`下线 / 上线（行内按钮）` / `@click="popupDialog_offline(scope.row)"`（`src/views/publish/headLines/headLines.vue#L137-L141`）
- **前置条件**：「下线」按钮仅在 v-if='!scope.row.expired&&scope.row.upline' 时渲染，否则渲染「上线」按钮，两者共用 popupDialog_offline；row.expired 为真时改走「设置上线过期时间」弹窗（dialogVisible_expried）
  1. 条件：无条件 → popupDialog_offline(row) 分流：row.expired 为真 → expiredTime 置空、headLines = {...row, upline: 1} 并打开 dialogVisible_expried；未过期且 row.upline 为真 → 用 offlineMsgTemplate.replace('%CATEGORY%', row.content) 生成文案打开「头条下线」弹窗；否则用 onlineMsgTemplate 生成文案打开「头条上线」弹窗。 → 结果：按行状态打开对应确认弹窗（文案含头条内容）。 （`src/views/publish/headLines/headLines.vue#L500-L517`, `src/views/publish/headLines/headLines.vue#L32-L49`）
  2. 条件：点击对应弹窗的「确 定」 → submit_offline() 调用 stateChange(0)，submit_online() 调用 stateChange(1)，调用后立即把各自弹窗置 false。 → 结果：进入单条上下线接口调用。 （`src/views/publish/headLines/headLines.vue#L525-L533`, `src/views/publish/headLines/headLines.vue#L36`, `src/views/publish/headLines/headLines.vue#L46`）
  3. 条件：无条件 → stateChange(upline) 调用 uplineHeadline({ids: this.selectedRow.id, shId: this.$store.state.shId, online: upline})；errno == '0' 时 success('操作成功')，并按 (index % this.limit === 0 && this.page != 1 && this.tableData.length == 1) 决定先 page-- 再 requestList(page) 还是直接 requestList(this.page)；失败 warning(res.errmsg)。（`callId`: new__headLines__c005__uplineHeadline, new__headLines__c004__headlineList） → 结果：单条头条上线/下线状态更新，列表（必要时回退一页）刷新。 （`src/views/publish/headLines/headLines.vue#L388-L407`）

### 批量下线所选头条（`flow_batch_offline`）
- **触发入口**：`批量条「下线」` / `@click="downAll(0)"（v-if='headlinesType != 2'）`（`src/views/publish/headLines/headLines.vue#L105`）
- **前置条件**：需先在 xhy-table 勾选行；selectedIds 为空时提示「请先选择要下线的头条！」并 return；$confirm「确认下线选中的所有头条吗？请谨慎操作！」（确定 / 取消）
  1. 条件：已勾选且二次确认通过后 → downAll(0) 调用 uplineHeadline({shId: this.$getShId(), ids: this.selectedIds.join(','), online: 0})；成功时 this.$refs.Table?.clearSelection()、selectedRows = []、page = 1 并 requestList(1)；取消确认时 .catch 静默返回。（`callId`: new__headLines__c006__uplineHeadline, new__headLines__c004__headlineList） → 结果：所选头条全部下线，列表回到第 1 页并清空勾选。 （`src/views/publish/headLines/headLines.vue#L429-L451`）

### 删除单条或批量删除头条（`flow_batch_delete`）
- **触发入口**：`批量条「删除」 / 行内「删除」` / `@click="batchDel(0)" / @click.stop="popupDialog_delete(scope.row)"`（`src/views/publish/headLines/headLines.vue#L106`, `src/views/publish/headLines/headLines.vue#L136`）
- **前置条件**：批量删除需先勾选；selectedIds 为空时提示「请先选择要删除的头条！」并 return；单条删除先打开「头条删除」弹窗（deleteMsg 由 deleteMsgTemplate 替换 row.content 生成），再点「确 定」；批量删除二次确认文案「您确认要删除选中的所有头条吗？请谨慎操作！」
  1. 条件：批量：点击批量条「删除」 → batchDel() 先校验 selectedIds 非空，令 sum = selectedIds.length 后 $confirm，确认后调用 requestDelete(this.selectedIds.join(','), sum)。 → 结果：进入批量删除接口调用；取消时 .catch 静默返回。 （`src/views/publish/headLines/headLines.vue#L453-L464`）
  2. 条件：单条：点击「删除」后弹窗「确 定」 → popupDialog_delete(row) 记录 this.id = row.id 并打开删除弹窗；submit_delete() 调用 requestDelete(this.id, 1) 后立即把弹窗置 false。 → 结果：进入单条删除接口调用。 （`src/views/publish/headLines/headLines.vue#L491-L498`, `src/views/publish/headLines/headLines.vue#L535-L538`）
  3. 条件：无条件 → requestDelete(id, sum) 调用 delHeadline({shId: this.$store.state.shId, id})；errno == '0' 时 success('删除成功！')，并按 this.delUpdatePage({oldPage: this.page, data: this.tableData, sum}) 调整页码后再 requestList(page)；失败 warning(res.errmsg)。（`callId`: new__headLines__c003__delHeadline, new__headLines__c004__headlineList） → 结果：删除成功并刷新列表；整页被删空且 page > 1 时页码回退一页。 （`src/views/publish/headLines/headLines.vue#L288-L301`, `src/common/mixins/commonMixins.js#L67-L73`）

### 已过期头条重新上线并设置过期时间（`flow_expired_reonline`）
- **触发入口**：`行内「上线」（row.expired 为真）→「设置上线过期时间」弹窗「确 定」` / `@click="popupDialog_offline(scope.row)" → @click="expriedOnline"`（`src/views/publish/headLines/headLines.vue#L140-L141`, `src/views/publish/headLines/headLines.vue#L96`）
- **前置条件**：row.expired 为 true 时 popupDialog_offline 打开 dialogVisible_expried 并把 headLines 置为 {...row, upline: 1}；expiredTime 为空时提示「请选择上线过期时间」并 return
  1. 条件：选择过期时间后点击「确 定」 → expriedOnline() 校验 this.expiredTime 非空后调用 this.add()：add() 以 headLines（含 id、upline=1）加 shId 组装 params 并带入 expiredTime，动态派发 updateHeadline，成功后 requestList(this.page)；随后无条件把 dialogVisible_expried 置 false。（`callId`: new__headLines__c004__headlineList, new__headLines__c008__updateHeadline） → 结果：该头条被更新为上线并写入新过期时间，列表刷新。 （`src/views/publish/headLines/headLines.vue#L519-L523`, `src/views/publish/headLines/headLines.vue#L466-L489`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `new__headLines__c001__globalConfig` | 头条设置 | `GET /admin/chamberConfig/globalConfig` | `c74ce41a7914b00ea3ed122f9cda336b7918befc211c639d58d2204ac9f20fd0` | - | `src/views/publish/headLines/headLines.vue#L268-L270` |
| `new__headLines__c002__updateGlobalConfig` | 确 定 | `POST /admin/chamberConfig/updateGlobalConfig` | `e179183d22b6b71103fe6c34f6cdcebdca1bdf2afa25d3a8a77bbc16e80658d1` | - | `src/views/publish/headLines/headLines.vue#L279-L282` |
| `new__headLines__c003__delHeadline` | requestDelete | `POST /admin/infoApp/headline/deleteRecord` | `cf8f708317348868318eafab63a3908de236ca0b9eeefab8f45327c318382f70` | - | `src/views/publish/headLines/headLines.vue#L289-L292` |
| `new__headLines__c004__headlineList` | requestList | `GET /admin/infoApp/headline/list` | `fd03104e11d2bbee6f18b8ca8d20042721a87bd39673518840869760785b79b4` | - | `src/views/publish/headLines/headLines.vue#L314` |
| `new__headLines__c005__uplineHeadline` | stateChange | `POST /admin/infoApp/headline/onlineRecord` | `b761c713912b18c8615a63cd29daad3413729dcbcbb3c7275de75913306005dc` | - | `src/views/publish/headLines/headLines.vue#L389-L393` |
| `new__headLines__c006__uplineHeadline` | 下线 | `POST /admin/infoApp/headline/onlineRecord` | `b761c713912b18c8615a63cd29daad3413729dcbcbb3c7275de75913306005dc` | if (!this.selectedIds.length) return this.$message.warning(`请先选择要${upline ? '上线' : '下线'}的头条！`) | `src/views/publish/headLines/headLines.vue#L436-L440` |
| `new__headLines__c007__addHeadline` | 确 定 | `POST /admin/infoApp/headline/addRecord` | `55c8a2c34b55e642d7c91cc4519527c02feb719c09f1cb7f94b19ea7be4c3669` | else of if (params.id) ; if (!params.content) { return this.$message.warning('请输入头条内容'); } ; if (!params.expiredTime) { return this.$message.warning('请选择过期时间'); } | `src/views/publish/headLines/headLines.vue#L480` |
| `new__headLines__c008__updateHeadline` | 确 定 | `POST /admin/infoApp/headline/updateRecord` | `cbcda47023c62ca1dcffcfdf2da1e247ec8c910f83eba34529bd852e33fa6434` | if (params.id) ; if (!params.content) { return this.$message.warning('请输入头条内容'); } ; if (!params.expiredTime) { return this.$message.warning('请选择过期时间'); } | `src/views/publish/headLines/headLines.vue#L480` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `new__headLines__c001__globalConfig` | `data.headlineShow.split` | `headlineShow.split` | 是 | - | `src/views/publish/headLines/headLines.vue#L274` |
| `new__headLines__c004__headlineList` | `data.list` | `list` | 是 | - | `src/views/publish/headLines/headLines.vue#L323` |
| `new__headLines__c004__headlineList` | `data.total` | `total` | 是 | - | `src/views/publish/headLines/headLines.vue#L331` |
| `new__headLines__c004__headlineList` | `data.count` | `count` | 是 | - | `src/views/publish/headLines/headLines.vue#L332` |
| `new__headLines__c004__headlineList` | `data.onlineCount` | `onlineCount` | 是 | - | `src/views/publish/headLines/headLines.vue#L333` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyTable__xhyTable`：主列表由共享组件 xhy-table 渲染（:loading、:data、:row-key="getRowKeys"，@select/@select-all/@row-click 维护选中行），勾选后顶部出现「已选 N 项」批量条；组件还把 el-table 实例方法（如 clearSelection）代理到自身。（`src/views/publish/headLines/headLines.vue#L101-L108`, `src/components/xhyTable/xhyTable.vue#L1-L15`, `src/components/xhyTable/xhyTable.vue#L41-L45`）
- **[api_mutation]** `/admin/infoApp/headline/onlineRecord`：单条上下线（stateChange）与批量下线（downAll）共用同一接口：单条传 ids 为单个 id + online 0/1，批量传逗号拼接的 ids；成功后都会重新拉取列表。（`src/views/publish/headLines/headLines.vue#L388-L393`, `src/views/publish/headLines/headLines.vue#L436-L440`）

- **边界/异常**：顶部状态下拉被清空（clearable：Element 单选清空后把 headlinesType 置为 ''） → '' == 0 在模板的松散比较下成立，故顶部仍显示第一段「头条上线：{{ onlineCount }}/{{ total }}」，另两段不显示；同时 '' != 0 为 false，requestList 不附加 onlineStatus，列表回到全部数据（不按上线状态过滤），并非只查已下线。（`src/views/publish/headLines/headLines.vue#L5-L13`, `src/views/publish/headLines/headLines.vue#L309-L311`）
- **边界/异常**：headLinesSet 时 /admin/chamberConfig/globalConfig 返回的 data 为空 → res 被兜底为 ''；由于 this.setVis = true 在 res.headlineShow.split(',') 之前执行，弹窗已置为可见但复选框不回显（setList 保持原值），随后对 undefined 调用 split 抛 TypeError，该 then 回调没有 catch，产生未处理的 Promise rejection。（`src/views/publish/headLines/headLines.vue#L272-L274`）
- **边界/异常**：globalConfig 返回的 headlineShow 为空字符串 → ''.split(',') 得到 ['']，setList 出现空字符串项，六种头条类型均未勾选。（`src/views/publish/headLines/headLines.vue#L274`）
- **边界/异常**：requestList 返回 errno != '0' → 只 warning(res.errmsg)，tableData/total/count/onlineCount 保留旧值；tableLoading 在 then 末尾无条件复位为 false。（`src/views/publish/headLines/headLines.vue#L314-L338`）
- **边界/异常**：批量下线 / 批量删除时未勾选任何行 → downAll 提示「请先选择要下线的头条！」、batchDel 提示「请先选择要删除的头条！」，均直接 return，不发请求。（`src/views/publish/headLines/headLines.vue#L430`, `src/views/publish/headLines/headLines.vue#L454`）
- **边界/异常**：批量下线 / 批量删除的 $confirm 被取消 → then 分支不执行并走 .catch(() => {}) 静默吞掉，列表与数据保持不变。（`src/views/publish/headLines/headLines.vue#L449-L450`, `src/views/publish/headLines/headLines.vue#L462-L463`）
- **边界/异常**：任一接口请求被全局 Axios 拦截器 reject（网络异常，或非 401/556 的 HTTP 错误） → 本页所有调用（headlineList、delHeadline、uplineHeadline、globalConfig、updateGlobalConfig、addHeadline/updateHeadline）只挂 .then、没有 .catch：拦截器先弹「后台不能连接，请检查网络或联系协会易系统管理员」再 reject，业务回调不执行且产生未处理的 Promise rejection；其中 requestList 已把 this.tableLoading 置 true，请求失败时不会复位，表格 loading 会一直保持。（`src/views/publish/headLines/headLines.vue#L313-L338`, `src/views/publish/headLines/headLines.vue#L480-L488`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：stateChange 读取 this.selectedRow（由 xhy-table 的 @row-click 赋值） → 行内「上线/下线」按钮未加 .stop：按钮自身的 @click 先执行打开确认弹窗，随后事件冒泡到行才触发 @row-click 把 selectedRow 置为该行（「编辑」按钮同样未加 .stop）；正常点行内按钮的路径下 selectedRow 会被补齐，stateChange 自身没有空值保护，若以 selectedRow 为 null 的状态直接调用则 ids 取 this.selectedRow.id 会抛 TypeError。（`src/views/publish/headLines/headLines.vue#L380-L382`, `src/views/publish/headLines/headLines.vue#L137-L141`, `src/views/publish/headLines/headLines.vue#L389-L391`）
- **边界/异常**：「设置上线过期时间」弹窗未选时间就点「确 定」 → expriedOnline 的 if (!this.expiredTime) return this.$message.warning('请选择上线过期时间') 直接返回，其后的 this.add() 与 dialogVisible_expried = false 都不会执行：不发起更新请求，弹窗保持打开，用户补选时间后可再次点「确 定」。（`src/views/publish/headLines/headLines.vue#L519-L523`）
- **边界/异常**：添加/编辑头条时内容或过期时间校验不通过 → add() 先组装好 params 再校验，命中空值时在发起请求前 return，dialogVisible_add 保持 true，弹窗不关闭以便继续修改。（`src/views/publish/headLines/headLines.vue#L473-L478`, `src/views/publish/headLines/headLines.vue#L487`）
- **边界/异常**：行已过期但 upline 为 0，且点击「上线」 → 「上线」走 v-else 分支同样调用 popupDialog_offline，但因 row.expired 优先命中，最终打开的是「设置上线过期时间」弹窗，而不是「头条上线」确认弹窗。（`src/views/publish/headLines/headLines.vue#L500-L517`, `src/views/publish/headLines/headLines.vue#L137-L141`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：列表表格、勾选态与批量条显隐由共享组件 xhy-table（含 tableMixins 的选中行与高度计算）内部实现，本页只提供 #batch 与 #column 插槽并监听 select/select-all/row-click。（`src/views/publish/headLines/headLines.vue#L101-L146`, `src/components/xhyTable/xhyTable.vue#L1-L15`）
