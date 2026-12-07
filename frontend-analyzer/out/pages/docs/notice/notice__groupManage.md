# `/notice/groupManage` — 消息通知 > 分组管理

- **`pageId`**：`notice__groupManage` · **菜单域**：`notice` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/notice/groupManage.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L874-L881`

## 一、页面概览

「分组管理」页（/notice/groupManage）位于「消息通知 -> 分组管理」，用于维护消息收件人分组：左栏是分组列表（新增 / 编辑 / 删除 / 选中），主体委托共享组件 msgUserList（type="group"）承担组内成员挑选、导入与名单回写。菜单显隐由后端返回的 res.path 重算 meta.hidden 决定，只影响左侧导航；本页 requiresLogin 且不在白名单内，登录后动态路由全量注册、不做后端菜单路径的 URL 直达拦截。首屏 created 先读取路由 query 并计算编辑器配置，随后请求 /admin/group/list；点「选中」拉取 /admin/group/groupUsers，msgUserList 的「提交确认」按差量提交 /admin/group/saveGroupUser，成员为空时经二次确认调用 /admin/group/clearUser，删除分组走 /admin/group/update 的 deleted=1 软删除。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「消息通知 -> 分组管理」进入 /notice/groupManage；该路由声明在 asyncRouterMap 的 notice 分组下（path: 'groupManage'，name: 'groupManage'，meta.title: '分组管理'），已登录管理员也可直接输入 URL 访问。本页自身不发起任何跨页路由跳转，页内无外部跳转入口。
- **URL 参数**：msgType=消息类型（this.$route.query.msgType，created 中按 msgType * 1 转数字，本页仅赋值不使用）；id=消息 ID（this.$route.query.id，仅用于 setUeditorConfig 计算 ueditor135Config.readonly）；sendTime=发送时间（this.$route.query.sendTime，与 id 同时为真时 readonly 为 true）；$route.query 整体透传给共享组件 msgUserList 的 :routeQuery 属性；组件 initContext 会解析 msgType / id / isBatch / registered / resourceId 等键，但其 computed mode 在 `this.type === 'group'` 时直接返回 'group'，msgUserList 自身按 mode 的初始化（applyModeDefaults、batchAll 的 selectAll、分支机构管理员强制按机构）在本页不生效；左右面板仍有直接读 context 的分支（selectedPanel.isActivityView 看 context.msgType ∈ {23,74} 或 activityRegistered，allUserPanel 按 msgType 5/6/8 裁剪 Tab），只有 URL 真携带这些 query 键时才会触发，正常从菜单进入 query 为空、不触发

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/notice/groupManage`） · 静态隐藏：`False`
- 路由未声明静态隐藏（staticHidden: false），也未配置 meta.adminPerm，且不在 permission.js 的硬编码隐藏名单内
- 左侧菜单显隐由 permission.js 的 getAddRoute 第 42–44 行按后端返回的 res.path 重算 child.meta.hidden：后端下发 /notice/groupManage 时菜单显示，未下发时隐藏；该计算只写入 hidden 字段，仅作用于左侧导航

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由 requiresLogin: true 且 isWhiteList: false：permission.js 第 158–168 行先判断 whiteList（第 135 行数组）未命中，再校验 getShId() / getAdminId() / getAuthorization()，任一缺失即 next({path: '/login'})
- 登录后 loadChamberRoutes 依据 ChamberDetail 结果 addRoutes 全量注册动态路由；beforeEach 第 170–178 行只按登录态与 to.matched[].meta.adminPerm 拦截并重定向 /dashboard/home，本路由无 adminPerm，因此不会被管理员级别拦截
- 后端菜单路径只参与 meta.hidden 计算，不影响动态路由注册，也不构成 URL 访问准入判断

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部「新增」按钮（第 11–13 行）无 v-if / :disabled 守卫，进入页面即可点击
- 分组条目由 v-for="item in groupList" :key="item.id" 渲染（第 18 行），每项携带「选中」按钮、el-icon-edit 编辑按钮与 el-icon-delete 删除按钮；分组列表为空时无任何条目操作入口
- 当前选中项高亮由 :class="`${ currentId === item.id ? 'active' : '' } group-item`" 控制（第 19 行），currentId 初值为空串
- 新增 / 编辑弹窗标题随 group.id 变化：`${ group.id ? '编辑' : '添加' }分组`（第 48 行）；分组名称输入框 maxlength="20"，序号输入框 type="number"
- 共享组件 msgUserList 常驻渲染并绑定 :groupId="currentId"、:initialSendUserList="sendUserList"、type="group"（第 44–46 行）；未选中分组时其「提交确认」仍可点击，由父页 saveGroupUser 首行 `if (!this.currentId)` 兜底拦截

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：6 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 7 处前端调用点全部命中后端契约（对应 6 条去重后端路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 从 this.$route.query 解构 msgType / id / sendTime，并把 this.msgType 置为 msgType * 1；随后连续两次同步调用本地方法 setUeditorConfig()（先无参、再传 (id, sendTime)），在该方法内基于 $config.ueditor135Config 生成 ueditor135Config（toolbars 去掉倒数第 3 个按钮、open_editor: false、readonly: !!id && !!sendTime），并写入 this.initialFrameHeight = window.innerHeight - 172。本步骤不发起网络请求。；结果：左栏分组面板高度按 initialFrameHeight 渲染（第 4 行 :style），页面布局就绪；生成的 ueditor135Config 在本页模板中无消费者（本页已无 135 编辑器）。 （证据：`src/views/notice/groupManage.vue#L148-L155`, `src/views/notice/groupManage.vue#L298-L310`, `src/views/notice/groupManage.vue#L4`）
2. **[created]** 条件：无条件（created 内未 await，与第 1 步的本地配置计算顺序相邻、异步完成） → 调用 getGroupList()，以 {shId: this.$getShId()} 发起 GET /admin/group/list。（覆盖 `callId`: notice__groupManage__c001__getGroupList）；结果：res.errno !== 0 时只 $message.warning(res.errmsg) 并 return（不覆盖已有 groupList）；否则 this.groupList = res.data || []，左栏按 item.sortOrder + item.groupName 渲染分组条目。 （证据：`src/views/notice/groupManage.vue#L162-L167`, `src/views/notice/groupManage.vue#L17-L38`）

## 四、用户核心交互流

### 新增分组（`flow_new_group`）
- **触发入口**：`新增` / `@click="addGroup"`（`src/views/notice/groupManage.vue#L11-L13`）
- **前置条件**：「新增」按钮无 v-if / :disabled 守卫，进入页面即可点击；弹窗标题由 `${ group.id ? '编辑' : '添加' }分组` 决定；仅在 group.id 为空时显示「添加分组」，而 addGroup 不重置 group 对象，若此前打开过编辑弹窗，group.id / groupName 仍残留（标题会变成「编辑分组」）
  1. 条件：无条件 → addGroup() 置 this.groupVis = true，并把 this.group.sortOrder 置为 this.groupList.length + 1（不发请求；addGroup 不改 group.id / groupName，首次进入时 groupName 为 data 初值空串，若此前打开过编辑弹窗则沿用上次的 id 与名称）。 → 结果：弹出分组对话框，含「分组名称:」文本框与「序号:」数字框，序号预填为现有分组数 + 1；标题按 group.id 显示「添加分组」或「编辑分组」。 （`src/views/notice/groupManage.vue#L169-L172`, `src/views/notice/groupManage.vue#L48-L58`）
  2. 条件：点击「确 定」且 this.group.groupName 非空 → confirmSubmit() 首行 `if (!this.group.groupName) return this.$message.warning('请输入分组名称！')`；通过后组装 {groupName, sortOrder, shId}，仅当 this.group.id 为空时 `let api = params.id ? updateGroup : createGroup` 才走 createGroup 分支（POST /admin/group/create，该动态分支未在契约中解析为独立 callId）；若此前编辑过分组、group.id 未清空，「新增」实际会走 updateGroup 分支改到旧分组上。（`callId`: notice__groupManage__c003__createGroup） → 结果：res.errno === 0 时 groupVis = false 并调用 getGroupList() 刷新左栏列表（group.groupName / group.id 均不清空）；否则仅 $message.warning(res.errmsg)，弹窗保持打开。 （`src/views/notice/groupManage.vue#L198-L215`, `src/views/notice/groupManage.vue#L69`）

### 编辑分组名称与序号（`flow_edit_group`）
- **触发入口**：`编辑（el-icon-edit 圆形图标按钮）` / `@click="updateGroup(item)"`（`src/views/notice/groupManage.vue#L31-L32`）
- **前置条件**：分组条目由 v-for 渲染，列表为空时无编辑入口
  1. 条件：无条件 → updateGroup(item) 置 this.groupVis = true，并把 item 的 id / groupName / sortOrder 回填到 this.group（不发请求）。 → 结果：弹出「编辑分组」对话框，表单预填当前分组的名称与序号。 （`src/views/notice/groupManage.vue#L174-L179`, `src/views/notice/groupManage.vue#L48`）
  2. 条件：点击「确 定」且 this.group.groupName 非空 → confirmSubmit() 名称非空校验同新增；因 this.group.id 已存在，params.id = this.group.id，`let api = params.id ? updateGroup : createGroup` 走 updateGroup 分支（POST /admin/group/update；与 delGroup 的软删除是同一接口的另一调用点，契约中仅登记 delGroup 处的 callId）。（`callId`: notice__groupManage__c004__updateGroup） → 结果：res.errno === 0 时关闭弹窗并 getGroupList() 刷新列表；否则 warning 提示 res.errmsg。 （`src/views/notice/groupManage.vue#L206-L214`）

### 删除分组（软删除 deleted=1）（`flow_delete_group`）
- **触发入口**：`删除（el-icon-delete 圆形图标按钮）` / `@click="delGroup(item)"`（`src/views/notice/groupManage.vue#L34-L35`）
- **前置条件**：删除前必须通过 Element 二次确认框「您确定要删除吗？删除后关联数据会丢失且不可恢复，请谨慎操作！」
  1. 条件：无条件 → delGroup(item) 调 this.$confirm(`您确定要删除吗？删除后关联数据会丢失且不可恢复，请谨慎操作！`, '提示', {type: 'warning'})，确认后才进入下一步。 → 结果：点「取消」时 $confirm 的 Promise 被 reject 且本方法未接 catch，updateGroup 不执行，列表保持原样。 （`src/views/notice/groupManage.vue#L182`）
  2. 条件：二次确认通过 → 调用 updateGroup({shId: this.$getShId(), id: item.id, groupName: item.groupName, deleted: 1}) 提交软删除。（`callId`: notice__groupManage__c002__updateGroup） → 结果：$message[res.errno === 0 ? 'success' : 'warning'](res.errmsg)；仅 res.errno === 0 时再调用 getGroupList() 刷新左栏列表。 （`src/views/notice/groupManage.vue#L183-L194`）

### 选中分组并加载组内成员（`flow_select_group`）
- **触发入口**：`选中` / `@click="select(item)"`（`src/views/notice/groupManage.vue#L28-L29`）
- **前置条件**：分组条目由 v-for 渲染，列表为空时无「选中」入口
  1. 条件：无条件 → select(item) 以 getGroupUsers({groupId: item.id || this.currentId}) 发起 GET /admin/group/groupUsers。（`callId`: notice__groupManage__c005__getGroupUsers） → 结果：res.errno !== 0 时 $message.warning(res.errmsg) 并终止；否则对 res.data.list 逐项处理：memberId 缺省补 '0'，memberId === '0' 时用 memberUsers[0].id 补 userId；再把每项 memberUsers 的 guId 扁平化累加到 this.groupUserList，this.sendUserList = list，this.currentId = item.id || this.currentId。 （`src/views/notice/groupManage.vue#L217-L242`）
  2. 条件：响应式数据更新后 → 共享组件 msgUserList 通过 :groupId="currentId" 与 :initialSendUserList="sendUserList" 接收该组成员，左侧已选名单与右侧找人面板随之刷新。 → 结果：被选中的分组条目加上 active 类高亮（class 中的 'active'），msgUserList 展示该分组成员名单。 （`src/views/notice/groupManage.vue#L44-L46`, `src/views/notice/groupManage.vue#L18-L20`）

### 提交确认保存分组成员（差量新增与移除）（`flow_save_group_users`）
- **触发入口**：`提交确认（msgUserList 左侧名单底部按钮）` / `@saveGroupUser="saveGroupUser"：selectedPanel 点击「提交确认」→ $emit('save-group') → msgUserList $emit('saveGroupUser')`（`src/views/notice/groupManage.vue#L44-L46`, `src/components/msgUserList/msgUserList.vue#L29`, `src/components/msgUserList/components/selectedPanel.vue#L108-L112`）
- **前置条件**：必须先点「选中」确定 this.currentId，否则父页首行校验直接 warning 返回；selectedPanel 仅在 type === 'group' 下渲染「提交确认」（v-if="!webKeyword"）；sendUserTotal > 500 时先 warning「单个分组最多500人！」且不向上抛出 save-group
  1. 条件：无条件 → 父页 saveGroupUser() 先做两段前置校验：`if (!this.currentId) return this.$message.warning('请先选中一个分组！')`；`if (!this.sendUserList.length) { this.clearAll(); return }`（成员为空转清空分支）。 → 结果：未选中分组时不发任何请求；名单为空时进入 flow_clear_group 的清空分支。 （`src/views/notice/groupManage.vue#L244-L249`）
  2. 条件：this.sendUserList 非空 → 遍历 sendUserList 组装 addGroupUsers（每项携带 memberId / userId / groupId / shId；已有 guId 的成员同时从 deleteIds 副本中剔除，最终 addGroupUsers 过滤掉带 guId 的旧成员，只保留真正新增），再以 saveGroupUser(JSON.stringify({groupId, addGroupUsers, deleteIds})) 提交。（`callId`: notice__groupManage__c006__saveGroupUser） → 结果：$message[res.errno === 0 ? 'success' : 'warning'](res.errmsg)；errno === 0 时调用 this.select({id: this.currentId}, 1) 重新拉取该组成员并刷新名单。 （`src/views/notice/groupManage.vue#L250-L283`）

### 分组成员被清空时二次确认并清空整组（`flow_clear_group`）
- **触发入口**：`提交确认（成员为空分支，页面无独立按钮）` / `saveGroupUser() 内 `if (!this.sendUserList.length) { this.clearAll(); return }` → clearAll()`（`src/views/notice/groupManage.vue#L246-L249`, `src/views/notice/groupManage.vue#L285-L296`）
- **前置条件**：当前已选中分组（currentId 非空）且 this.sendUserList 长度为 0
  1. 条件：无条件 → clearAll() 调 this.$confirm(`该组成员为空，确认要保存吗？`, '提示', {type: 'warning'})。 → 结果：确认后进入下一步；点「取消」时该 Promise 无 catch，仅产生未处理的 rejection，不发请求、界面无变化。 （`src/views/notice/groupManage.vue#L286`）
  2. 条件：二次确认通过 → 调用 clearUserGroup({groupId: this.currentId}) 清空该分组全部成员。（`callId`: notice__groupManage__c007__clearUserGroup） → 结果：$message[res.errno === 0 ? 'success' : 'warning'](res.errmsg)；errno === 0 时调用 this.select({id: this.currentId}, 1) 刷新组成员。 （`src/views/notice/groupManage.vue#L287-L294`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `notice__groupManage__c001__getGroupList` | getGroupList | `GET /admin/group/list` | `3a196bb6d5331cdc013784f9bd770ee202ff76ecb3f0b94ff951c7de1241be66` | - | `src/views/notice/groupManage.vue#L163` |
| `notice__groupManage__c002__updateGroup` | el-button | `POST /admin/group/update` | `7c8fa9e8898341ed0fe1ca47c3426fb5e320999e94ff0480548913a03d79c0fc` | - | `src/views/notice/groupManage.vue#L183-L188` |
| `notice__groupManage__c003__createGroup` | 确 定 | `POST /admin/group/create` | `1dee7821ab99b34608591ba003538f1a7a07157a47d8f24f1707f353cc5ac42d` | else of if (params.id) ; if (!this.group.groupName) return this.$message.warning('请输入分组名称！') | `src/views/notice/groupManage.vue#L208` |
| `notice__groupManage__c004__updateGroup` | 确 定 | `POST /admin/group/update` | `7c8fa9e8898341ed0fe1ca47c3426fb5e320999e94ff0480548913a03d79c0fc` | if (params.id) ; if (!this.group.groupName) return this.$message.warning('请输入分组名称！') | `src/views/notice/groupManage.vue#L208` |
| `notice__groupManage__c005__getGroupUsers` | 选中 | `GET /admin/group/groupUsers` | `c91b4d56f9bf38167260dbebc4456542b496cd5647ca0b2f66b24d38e8aa54b1` | - | `src/views/notice/groupManage.vue#L218-L220` |
| `notice__groupManage__c006__saveGroupUser` | saveGroupUser | `POST /admin/group/saveGroupUser` | `9437967f8916c94b29bf64541b101228b348c27de17dbf0a788d2bdaaa226295` | - | `src/views/notice/groupManage.vue#L277` |
| `notice__groupManage__c007__clearUserGroup` | clearAll | `POST /admin/group/clearUser` | `84e353d29915fd6bd89296cebb80cad28bd978594be135ba62fa77e64d9a91e4` | - | `src/views/notice/groupManage.vue#L287-L289` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `notice__groupManage__c005__getGroupUsers` | `data.list` | `list` | 是 | - | `src/views/notice/groupManage.vue#L224` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__msgUserList__msgUserList`（`src/components/msgUserList/msgUserList.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__msgUserList__msgUserList`：页面主体挂载共享收件人选择器 msgUserList（tagName=msgUserList，type="group"），承担组内成员挑选、拖拽入名单、Excel 导入与名单回写（@update:sendUserList）；其内部 3 个接口（src/api/tag.js#getTagGroupList、src/api/sms.js#createGroup、src/api/sms.js#saveGroupUser）不计入本页 apiCalls。（`src/views/notice/groupManage.vue#L44-L46`, `src/components/msgUserList/msgUserList.vue#L69-L84`）
- **[api_mutation]** `/admin/group/update`：同一接口两处写入口：删除分组提交 {id, groupName, deleted: 1} 软删除；编辑分组提交 {id, groupName, sortOrder, shId}。（`src/views/notice/groupManage.vue#L181-L196`, `src/views/notice/groupManage.vue#L206-L214`）
- **[api_mutation]** `/admin/group/saveGroupUser`：以 http.json 提交 JSON.stringify({groupId, addGroupUsers, deleteIds}) 的差量：新增成员与需移除的 guId 列表。（`src/views/notice/groupManage.vue#L251-L283`）
- **[api_mutation]** `/admin/group/clearUser`：成员清空分支经二次确认后按 groupId 清空整组成员，避免提交空的 addGroupUsers。（`src/views/notice/groupManage.vue#L285-L296`）

- **边界/异常**：未选中任何分组就点 msgUserList 的「提交确认」 → saveGroupUser 首行 `if (!this.currentId) return this.$message.warning('请先选中一个分组！')` 直接返回，不发任何请求，名单也不变化。（`src/views/notice/groupManage.vue#L244-L245`）
- **边界/异常**：弹窗内分组名称为空时点「确 定」 → confirmSubmit 首行 `if (!this.group.groupName) return this.$message.warning('请输入分组名称！')`，弹窗保持打开且不发请求。（`src/views/notice/groupManage.vue#L199`）
- **边界/异常**：删除确认框点「取消」 → $confirm 的 Promise 被 reject 且 delGroup 未接 catch，updateGroup 不执行，列表保持不变（控制台出现未处理的 rejection）。（`src/views/notice/groupManage.vue#L182-L196`）
- **边界/异常**：分组成员数量超过 500 时点「提交确认」 → selectedPanel 的 onSaveGroup 先 `if (this.sendUserTotal > MAX_GROUP_SIZE) return this.$message.warning('单个分组最多500人！')`（MAX_GROUP_SIZE = 500），不向上抛出 save-group 事件，父页 saveGroupUser 不会被调用。（`src/components/msgUserList/components/selectedPanel.vue#L518-L522`, `src/components/msgUserList/listOps.js#L11`）
- **边界/异常**：组内名单为空（sendUserList.length === 0）时点「提交确认」 → saveGroupUser 转 clearAll() 清空分支：弹「该组成员为空，确认要保存吗？」后调 /admin/group/clearUser，不会提交空的 addGroupUsers 数组。（`src/views/notice/groupManage.vue#L246-L249`, `src/views/notice/groupManage.vue#L285-L296`）
- **边界/异常**：msgUserList 的「创建分组」弹窗在本页 → 该方法链路（createGroup → saveGroupUser）在本页不可达：selectedPanel 模板中 `v-if="type === 'group'"` 分支渲染「提交确认」，而「创建分组」位于 `v-else-if="showCreateGroup"` 分支；groupManage 传入 type="group"，故 msgUserList 的创建分组弹窗无入口、不可达。（`src/components/msgUserList/components/selectedPanel.vue#L106-L116`, `src/components/msgUserList/msgUserList.vue#L53-L64`, `src/components/msgUserList/msgUserList.vue#L409-L447`）
- **边界/异常**：setUeditorConfig 生成的 ueditor135Config（toolbars、open_editor: false、readonly: !!id && !!sendTime） → 在本页模板中无消费者（本页已无 135 编辑器）；同方法写入的 this.initialFrameHeight = window.innerHeight - 172 才是实际生效值，用于左栏面板高度，因此 created 中读取的 query.id / sendTime 对本页可见行为没有影响。（`src/views/notice/groupManage.vue#L298-L310`, `src/views/notice/groupManage.vue#L4`）
- **边界/异常**：/admin/group/list 返回 errno !== 0 → 只 $message.warning(res.errmsg) 并 return，不覆盖 this.groupList（保留上一次的列表数据），左栏不渲染新数据。（`src/views/notice/groupManage.vue#L163-L166`）
- **边界/异常**：先打开过编辑弹窗（或已成功编辑/新增）再点「新增」 → addGroup 只置 groupVis = true 与 sortOrder，不重置 group.id / groupName：若之前打开过「编辑」，弹窗标题仍是「编辑分组」、名称沿用旧值，点「确 定」时因 group.id 非空走 updateGroup 分支，实际更新旧分组而非新建；即使只是成功新增，groupName 也仍保留上次输入，再次新增会预填旧名称。（`src/views/notice/groupManage.vue#L169-L172`, `src/views/notice/groupManage.vue#L174-L179`, `src/views/notice/groupManage.vue#L198-L215`）
- **边界/异常**：任一请求因网络/HTTP 异常 reject（区别于业务层 errno !== 0） → http.get / http.post / http.json 的 Promise 会 reject（全局封装会先提示「后台不能连接…」；401/556 则统一登出并跳登录页），而 getGroupList / select / saveGroupUser / delGroup / clearAll 的 .then 均未写 catch、confirmSubmit 为 async 且未 try/catch：reject 时后续的 $message、弹窗关闭与 getGroupList / select 刷新都不执行，并产生未捕获的 rejection；delGroup / clearAll 的 $confirm 取消分支同理。（`src/views/notice/groupManage.vue#L162-L167`, `src/views/notice/groupManage.vue#L181-L196`, `src/views/notice/groupManage.vue#L198-L215`, `src/views/notice/groupManage.vue#L217-L242`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：共享组件 msgUserList（impactCertainty=conditional，apiCallCount=3）的右侧找人面板（会员 / 任职 / 专家 / 用户 / 分组 Tab）、拖拽入名单、Excel 导入（importSuccess 事件在父页仅 console.log）等内部交互未在本页切片展开；本页 apiCalls 仅登记 groupManage.vue 自身发起的 5 个调用。（`src/views/notice/groupManage.vue#L44-L46`, `src/views/notice/groupManage.vue#L158-L160`, `src/components/msgUserList/msgUserList.vue#L166-L199`）
- **[other]**（`refId=None`）：computed 中 mapGetters(['chamberName']) 已映射但在本页模板内未被引用（通用模板遗留），页面上不展示协会名称，只使用 memberId / groupName / sortOrder 等分组字段。（`src/views/notice/groupManage.vue#L142-L146`）
