# `/org/activityRecords` — 机构管理 > 申请记录

- **`pageId`**：`org__activityRecords` · **菜单域**：`org` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/member/committeeActivity/activityRecords.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1038-L1047`

## 一、页面概览

「申请记录」页（/org/activityRecords?topicId=）位于「机构管理 -> 申请记录」，是某个专委会主题下申请记录的壳页面：顶部是主题名标题与「返回」，主体挂载内嵌列表组件 activity-record-list（父级固定传 mode="topic"），由它承担阶段节点条 stage-timeline、专委会/阶段/起止时间/关键字筛选、申请记录表格（阶段标签、提交人、待处理角标）与分页。首屏先由父级 created 用 query.topicId 调 /admin/committeeActivityTopic/detail 只取主题名，随后列表组件 init 依次补拉 Vuex 专委会列表（BranchList）、阶段数量 /admin/stage/instance/stageCount 与列表 /admin/committeeActivity/list。行内标题与「详情」按钮跳转「台账详情」/org/activityLedgerDetail；「删除」经二次确认后调 /admin/committeeActivity/delete，成功后回到当前页并重刷列表与节点条数量。左侧菜单显隐由后端 res.path 动态重算，登录之后可通过 URL 直达本页。

## 二、四层权限与入口约束

- **访问入口**：在本前端仓内，本路由没有页面级跳转来源：全量 src 检索不到任何 push/replace 到 /org/activityRecords（只有路由表声明）；同一列表组件 activity-record-list 实际由「活动台账」页 /org/activityLedger 以内嵌 tab 方式复用（activityLedger.vue 的 topic 模式与分支「我的申请」mine 模式），并不跳转本路由。因此进入方式只有左侧导航「机构管理 -> 申请记录」（是否显示由后端 res.path 重算）或直接访问 URL，且 URL 必须自带 topicId；缺少 topicId 时父级只渲染空态「缺少主题参数」，不挂载列表组件。
- **URL 参数**：topicId=专委会主题 ID，父级在 created 中通过 this.$route.query.topicId 读取（activityRecords.vue#L43），既用于调主题详情取标题，也作为 :topic-id 透传给 activity-record-list 决定其是否挂载

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/org/activityRecords`） · 静态隐藏：`True`
- 静态路由表为 /org/activityRecords 声明了 meta.hidden: true（staticHidden: true），且未配置 meta.adminPerm
- 左侧导航显隐由 permission.js 第 42–44 行在每次 getAddRoute 时按后端返回的 res.path 重算 child.meta.hidden：本路由无 meta.adminPerm，因此走 `!checkPathExistence(role, route[i].path, path)` 分支——后端返回 /org/activityRecords 时该二级菜单显示，未返回时隐藏
- 不在 permission.js 的硬编码隐藏名单内（hardcodedHiddenOverrides 为空），也没有 meta.adminPerm 这一层写死权限

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 permission.js 的 whiteList 名单内：whiteList.includes(to.path) 不成立，缺少 shId / adminId / Authorization 时统一 next({ path: '/login' })，即进入本路由前必须已登录
- 登录后 loadChamberRoutes 会把 asyncRouterMap 全量 addRoutes 注册；beforeEach 只按登录态与 to.matched[].meta.adminPerm 判定放行（本路由无 adminPerm，不会触发 /dashboard/home 的 replace 重定向），后端菜单路径只参与左侧导航显隐计算，不参与 URL 直达的拦截判定（blocksDirectUrlByBackendMenu: false）

### 2.3 页内控件门控（`uiElementGuards`）
- 内嵌列表组件 activity-record-list 仅在父级 topicId 非空时渲染（v-if="topicId"），否则父级渲染 el-empty「缺少主题参数」
- 阶段节点条 stage-timeline 仅在 mode === 'topic' 时渲染
- 「专委会」筛选下拉与「专委会」表格列仅在 mode === 'topic' && isHq 时渲染（isHq = branchIdMixin === 0，即总会秘书处身份；分支机构只看本会）
- 「阶段」筛选下拉仅在 mode === 'topic' 时渲染（跨主题阶段配置不同，按 stageId 过滤无统一语义）
- 「主题」表格列仅在 mode === 'mine' 时渲染；本页父级写死 mode="topic"，故该列不出现
- 行内「删除」按钮仅在 !row.activityId 时渲染（已关联活动的记录不给删除入口，后端同样拦截）
- 待处理角标仅在 row.pendingCount > 0 时渲染，文案随身份切换：isHq 时「待确认 」，否则「待重提 」
- 阶段标签配色由 getStageTagType(row) 决定：Number(row?.state) === 2 时 type 为 info，其余保持默认主题色

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 5 条 xhy-api 后端接口契约（/admin/stage/instance/stageCount、/admin/committeeActivity/list、/admin/committeeActivity/myList、/admin/committeeActivity/delete、/admin/committeeActivityTopic/detail），后端统一由 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装另会自动注入 shId / branchId 公共参数，并附加 MD5 签名请求头（sign / signTimeStamp）。

## 三、首屏初始化序列

1. **[created]** 条件：仅在 this.$route.query.topicId 非空（XhyUtils.isIdEmpty(this.topicId) 为 false）时 → 父组件 activityRecords 的 created：先把 this.$route.query.topicId 写入 this.topicId，再 await committeeTopicDetail({ topicId: this.topicId })，仅取 detail?.topicName 赋给 this.topicName 供标题展示；接口异常只 console.error('主题信息加载失败：', error)，不阻断列表。（覆盖 `callId`: org__activityRecords__c005__committeeTopicDetail）；结果：标题渲染为「{topicName} · 申请记录」（取不到主题名时回落为「申请记录」）；topicId 为空则 created 立即 return，父模板走 v-else 渲染 el-empty「缺少主题参数」，activity-record-list 因 v-if="topicId" 不挂载，后续步骤的请求全部不发起。 （证据：`src/views/member/committeeActivity/activityRecords.vue#L42-L52`, `src/views/member/committeeActivity/activityRecords.vue#L4-L11`）
2. **[created]** 条件：仅在 mode === 'topic' && isHq && !this.branchListMixin.length 成立时（列表组件 init 内） → 子组件 activityRecordList 的 created 调用 init()：总会身份下若本地 Vuex 专委会列表为空，先 await this.$store.dispatch('BranchList', this.$getShId() * 1) 补拉分会/专委会列表；失败只 console.error('专委会列表加载失败：', error) 并继续后续初始化。；结果：「专委会」筛选下拉有可选项（committeeOptions 只保留 Number(branch?.branchType) === COMMITTEE_BRANCH_TYPE 的分会），且后续 stageCount / list 请求可以带上 branchId。 （证据：`src/views/member/committeeActivity/activityRecordList.vue#L219-L221`, `src/views/member/committeeActivity/activityRecordList.vue#L225-L232`, `src/views/member/committeeActivity/activityRecordList.vue#L208-L211`）
3. **[created]** 条件：仅在 mode === 'topic' 成立（本页父级固定传 mode="topic"） → init() 在 dispatch 之后发起 this.loadStageCounts()：该调用未被 await，与下一步 loadList() 按源码顺序同步发起、无 await 阻塞、异步并发完成。请求 GET /admin/stage/instance/stageCount，参数 { bizType: STAGE_BIZ_TYPE.COMMITTEE_ACTIVITY（=1）, configOwnerId: this.topicId }，仅当 isHq && !XhyUtils.isIdEmpty(this.branchId) 时再追加 ownerBranchId；出参经 normalizeStageCounts 归一化为 stageNodes（按 sort 升序、过滤空 stageId）与 totalAll。（覆盖 `callId`: org__activityRecords__c001__stageCount）；结果：阶段节点条 stage-timeline 渲染各阶段数量与「全部」合计；合计必须取后端 totalAll（含已不在配置里的历史实例），不做前端求和。异常时只 console.error('阶段数量加载失败：', error)，节点条不阻塞列表。 （证据：`src/views/member/committeeActivity/activityRecordList.vue#L233-L235`, `src/views/member/committeeActivity/activityRecordList.vue#L240-L252`, `src/views/member/committeeActivity/activityRecordList.vue#L260-L273`）
4. **[created]** 条件：无条件执行 loadList()：mode === 'topic' 时走 committeeActivityList 分支；mode !== 'topic' 时走 committeeMyActivityList 分支（本页父级写死 mode="topic"，该分支在本页不可达） → init() 随后调用 this.loadList()（同样未 await）：置 tableLoading = true 后组装 base = { page: this.page, size: this.size }，keyword 非空才带 keyword，!XhyUtils.isIdEmpty(this.stageId) 才带 stageId，this.dateRange?.length === 2 才带 startTimeBegin / startTimeEnd；topic 分支再补 topicId，且仅 isHq && !XhyUtils.isIdEmpty(this.branchId) 时补 branchId，调 GET /admin/committeeActivity/list；else 分支调 GET /admin/committeeActivity/myList。（覆盖 `callId`: org__activityRecords__c002__committeeActivityList, org__activityRecords__c003__committeeMyActivityList）；结果：this.list = data?.list || []、this.total = Number(data?.total) || 0，表格与分页渲染；异常只 console.error('申请记录加载失败：', error)，finally 中 tableLoading = false。 （证据：`src/views/member/committeeActivity/activityRecordList.vue#L233-L237`, `src/views/member/committeeActivity/activityRecordList.vue#L276-L303`）

## 四、用户核心交互流

### 查看申请记录的台账详情（`flow_view_detail`）
- **触发入口**：`活动名称链接「{{ row.title }}」与操作列「详情」` / `@click="goDetail(row)"`（`src/views/member/committeeActivity/activityRecordList.vue#L78-L80`, `src/views/member/committeeActivity/activityRecordList.vue#L109-L111`）
- **前置条件**：行数据 row.id 非空，否则 goDetail 首行 XhyUtils.isIdEmpty(row?.id) 直接 return，不发跳转
  1. 条件：无条件（标题链接与「详情」按钮共用同一处理函数） → this.$router.push({ path: '/org/activityLedgerDetail', query: { activityId: row.id } }) → 结果：跳到「台账详情」页 /org/activityLedgerDetail，并带 activityId 定位到同一活动。 （`src/views/member/committeeActivity/activityRecordList.vue#L338-L342`）

### 按专委会/阶段/起止时间/关键字筛选申请记录（`flow_filter_search`）
- **触发入口**：`「专委会」下拉、「阶段」下拉、起止时间 el-date-picker、关键字输入框（placeholder：活动名称 / 提交人）` / `@change="search" / @input="search"`（`src/views/member/committeeActivity/activityRecordList.vue#L16-L31`, `src/views/member/committeeActivity/activityRecordList.vue#L34-L49`, `src/views/member/committeeActivity/activityRecordList.vue#L51-L61`, `src/views/member/committeeActivity/activityRecordList.vue#L63-L69`）
- **前置条件**：search 由 debounce(fn, 400) 包装，条件变化后 400ms 才真正发起查询；「专委会」下拉仅在 mode === 'topic' && isHq 时可见，「阶段」下拉仅在 mode === 'topic' 时可见；起止时间与关键字无守卫
  1. 条件：无条件（防抖到期后执行） → this.page = 1 后调用 this.loadList() 按当前筛选条件重查；再判断 if (this.mode === 'topic') this.loadStageCounts() 重算节点条数量。（`callId`: org__activityRecords__c002__committeeActivityList, org__activityRecords__c001__stageCount） → 结果：列表回到第 1 页并展示筛选结果，阶段节点条各阶段数量同步刷新（mode 非 topic 时改为调 committeeMyActivityList，且不刷新节点条）。 （`src/views/member/committeeActivity/activityRecordList.vue#L305-L310`, `src/views/member/committeeActivity/activityRecordList.vue#L276-L303`）

### 点击阶段节点条按阶段过滤列表（`flow_stage_node_filter`）
- **触发入口**：`阶段节点条上的阶段节点与「全部」聚合节点` / `@stage-click="onStageClick"（组件内部 @click="onNodeClick(node)" / @click="onAllClick"）`（`src/views/member/committeeActivity/activityRecordList.vue#L4-L11`）
- **前置条件**：stage-timeline 仅在 mode === 'topic' 时渲染；点击「全部」节点时组件对外抛出空串 ''，点击具体阶段抛该阶段 id；再次点击已选中的阶段节点也抛空串（StageTimeline.onNodeClick 把重复点击视为取消筛选）
  1. 条件：无条件 → this.stageId = stageId || ''（「全部」置空），随后调用 this.search()，即 400ms 防抖后 page = 1 → loadList() → mode === 'topic' 时再 loadStageCounts()。（`callId`: org__activityRecords__c002__committeeActivityList, org__activityRecords__c001__stageCount） → 结果：列表按所选阶段过滤（请求带 stageId）；点「全部」或清空「阶段」下拉后 stageId 为空，请求不再带 stageId。 （`src/views/member/committeeActivity/activityRecordList.vue#L312-L316`, `src/views/member/committeeActivity/activityRecordList.vue#L281`）

### 删除一条申请记录（`flow_delete_record`）
- **触发入口**：`操作列「删除」` / `@click="removeRecord(row)"`（`src/views/member/committeeActivity/activityRecordList.vue#L113-L119`）
- **前置条件**：按钮仅在 !row.activityId 时渲染（已关联活动的记录没有删除入口）；row.id 非空，否则 removeRecord 首行 XhyUtils.isIdEmpty(row?.id) 直接 return；弹出 this.$confirm(「您确定要删除【{row.title}】吗？删除后关联数据会丢失且不可恢复，请谨慎操作！」, '提示', { type: 'warning' }) 二次确认，点「确定」后才真正删除
  1. 条件：仅在二次确认弹窗点击「确定」后 → await committeeActivityDelete({ activityId: row.id })，成功后 this.$message.success('删除成功')。（`callId`: org__activityRecords__c004__committeeActivityDelete） → 结果：该申请记录及其阶段流实例由后端一并删除（前端不额外调用删除阶段流接口）。 （`src/views/member/committeeActivity/activityRecordList.vue#L344-L352`）
  2. 条件：删除成功后无条件执行 → this.page = this.delUpdatePage({ oldPage: this.page, data: this.list })（data.length <= sum && oldPage > 1 时回退一页），再 this.loadList() 重查当前页，mode === 'topic' 时再 this.loadStageCounts() 刷新节点条数量，最后 this.$emit('changed') 通知父级。（`callId`: org__activityRecords__c002__committeeActivityList, org__activityRecords__c001__stageCount） → 结果：删掉当前页最后一条时自动回退一页，避免停在空白页；列表与阶段节点条数量同步刷新。 （`src/views/member/committeeActivity/activityRecordList.vue#L353-L358`, `src/common/mixins/commonMixins.js#L60-L73`）

### 分页翻页与切换每页条数（`flow_paging`）
- **触发入口**：`底部分页器 el-pagination（layout：total, sizes, prev, pager, next）` / `@current-change="loadList" / @size-change="onSizeChange"`（`src/views/member/committeeActivity/activityRecordList.vue#L125-L135`）
- **前置条件**：page / size 通过 :current-page.sync 与 :page-size.sync 双向绑定，:page-sizes 取全局混入的 pageSizeArrayMixin（[10, 20, 50, 100]）
  1. 条件：无条件 → 页码变化直接调用 loadList()；每页条数变化时 onSizeChange() 先把 this.page = 1，再调用 loadList()。（`callId`: org__activityRecords__c002__committeeActivityList） → 结果：按新的 page/size 重新拉取列表；改变每页条数时强制回到第 1 页。阶段节点条数量不参与翻页刷新。 （`src/views/member/committeeActivity/activityRecordList.vue#L318-L322`, `src/common/mixins/commonMixins.js#L6-L11`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`页头「返回」` / `@click="returnBack"（来自 src/common/mixin.js）`（`src/views/member/committeeActivity/activityRecords.vue#L7`, `src/common/mixin.js#L422-L426`）
- **前置条件**：父组件 activityRecords 通过 mixins: [mixin] 引入该返回方法
  1. 条件：无条件 → 先 this.$closeTagView() 关闭当前页签，再 this.$router.go(-1) 回退到上一个历史记录。 → 结果：关闭本页页签（$closeTagView 从 tagsView 删除当前标签）后通过 $router.go(-1) 回退到上一历史记录；由于仓内没有本路由的跳转来源，回退到的具体页面由实际进入方式决定。 （`src/common/mixin.js#L422-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `org__activityRecords__c001__stageCount` | loadStageCounts | `GET /admin/stage/instance/stageCount` | `5f44e55425b4b9629849f1280331af4070345dce6892b7ea40b0fb9341981d37` | - | `src/views/member/committeeActivity/activityRecordList.vue#L245` |
| `org__activityRecords__c002__committeeActivityList` | loadList | `GET /admin/committeeActivity/list` | `347568c4ced4512dc9d99e027bc6dd1e8ffcc9efc5f1dbc843322b3a8f68e3f1` | if (this.mode === 'topic') | `src/views/member/committeeActivity/activityRecordList.vue#L291` |
| `org__activityRecords__c003__committeeMyActivityList` | loadList | `GET /admin/committeeActivity/myList` | `426bec9c85e60a4d806441caf9b986bfa0b8b00b29ce8cd2a6bc4006e54fd65e` | else of if (this.mode === 'topic') | `src/views/member/committeeActivity/activityRecordList.vue#L293` |
| `org__activityRecords__c004__committeeActivityDelete` | 删除 | `POST /admin/committeeActivity/delete` | `06e407c74524a340a5d70bde82c076c8c034b3b33033c89638c87d3bf7e0619a` | if (XhyUtils.isIdEmpty(row?.id)) return | `src/views/member/committeeActivity/activityRecordList.vue#L350` |
| `org__activityRecords__c005__committeeTopicDetail` | 初始化 | `GET /admin/committeeActivityTopic/detail` | `be8c63a79e3b79137dfb037b81e59ffccb75b2578eff3b34f06bfc1dfd438c5c` | if (XhyUtils.isIdEmpty(this.topicId)) return | `src/views/member/committeeActivity/activityRecords.vue#L47` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__stageFlow__StageTimeline`（`src/components/stageFlow/StageTimeline.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `org__activityLedgerDetail`（参数：activityId，`src/views/member/committeeActivity/activityRecordList.vue#L341`）

## 七、副作用与异常边界

- **[vuex_write]** `Vuex:BranchList`：总会身份且本地 branchListMixin 为空时，init 先 dispatch('BranchList', $getShId() * 1) 拉分会/专委会列表写入 Vuex，供「专委会」下拉项 committeeOptions（只取 branchType === COMMITTEE_BRANCH_TYPE，即 2）使用。（`src/views/member/committeeActivity/activityRecordList.vue#L225-L232`, `src/common/mixin.js#L286-L290`）
- **[shared_component_open]** `comp__components__stageFlow__StageTimeline`：列表组件在 mode === 'topic' 时挂载共享阶段节点条 stage-timeline，传入 stageNodes / active-stage-id / show-all=true / all-count=totalAll，并通过 @stage-click 回调本页做阶段过滤；该组件自身不发起接口（apiCallCount=0）。（`src/views/member/committeeActivity/activityRecordList.vue#L4-L11`）
- **[route_navigation]** `org__activityLedgerDetail`：goDetail(row) 通过 this.$router.push({ path: '/org/activityLedgerDetail', query: { activityId: row.id } }) 跳转台账详情。（`src/views/member/committeeActivity/activityRecordList.vue#L338-L342`）
- **[route_navigation]** `$router.go(-1) 返回上一页`：页头「返回」按钮走 mixin 的 returnBack：先 $closeTagView() 关闭页签，再 $router.go(-1) 回退（不使用 push 到固定路径）。（`src/common/mixin.js#L422-L426`）

- **边界/异常**：URL 未带 topicId（XhyUtils.isIdEmpty(this.topicId) 成立） → 父级 created 立即 return，不调 committeeTopicDetail；模板 v-else 渲染 el-empty「缺少主题参数」，activity-record-list 因 v-if="topicId" 不挂载，阶段节点条、筛选、列表与分页全部不出现，也不发起任何列表/节点条请求。（`src/views/member/committeeActivity/activityRecords.vue#L10-L11`, `src/views/member/committeeActivity/activityRecords.vue#L42-L44`）
- **边界/异常**：/admin/committeeActivityTopic/detail 抛错（例如主题已删除） → 只 console.error('主题信息加载失败：', error)，this.topicName 保持空串，标题回落为「申请记录」；注释明确「取不到不阻塞列表」，列表仍按 topicId 正常加载。（`src/views/member/committeeActivity/activityRecords.vue#L45-L51`）
- **边界/异常**：列表请求异常（committeeActivityList / committeeMyActivityList reject） → catch 只 console.error('申请记录加载失败：', error)，this.list / this.total 保持上一次数据不覆盖，finally 中 tableLoading = false；但并非静默失败——http.resFn 在 errno !== 0 时先 ELEMENT.Message 弹后端 errmsg（warning）再 reject，网络异常由 axios 响应拦截器弹「后台不能连接，请检查网络或联系协会易系统管理员」，本页自身不再追加提示。（`src/views/member/committeeActivity/activityRecordList.vue#L298-L302`, `src/plugins/axios.js#L264-L285`）
- **边界/异常**：阶段数量请求异常（stageCount reject） → console.error('阶段数量加载失败：', error)，stageNodes / totalAll 保持原值，节点条不阻塞列表加载与筛选。（`src/views/member/committeeActivity/activityRecordList.vue#L249-L251`）
- **边界/异常**：总会身份下 Vuex 专委会列表加载失败（dispatch BranchList reject） → 只 console.error('专委会列表加载失败：', error)，init 继续执行 loadStageCounts / loadList；「专委会」下拉选项为空，但查询不传 branchId，列表仍可正常展示。（`src/views/member/committeeActivity/activityRecordList.vue#L226-L232`）
- **边界/异常**：所在行已关联活动（row.activityId 非空） → 「删除」按钮因 v-if="!row.activityId" 不渲染，只能点「详情」查看（注释说明删了会留下活动孤儿，后端也有同样拦截）。（`src/views/member/committeeActivity/activityRecordList.vue#L112-L119`）
- **边界/异常**：删除二次确认被取消或右上角关闭（catch 到 'cancel' / 'close'） → 静默 return，不调用 /admin/committeeActivity/delete，也不重查列表；仅非 cancel/close 的异常才 console.error('删除申请记录失败：', error)。（`src/views/member/committeeActivity/activityRecordList.vue#L359-L361`）
- **边界/异常**：mode !== 'topic'（代码中的「我的申请」分支：走 committeeMyActivityList 并渲染行首「主题」列） → 本页父组件写死 mode="topic"，该分支在本页不可达；committeeMyActivityList（本页契约 c003）与「主题」列仅在该列表组件被其它宿主页以 mode="mine" 复用时才生效。（`src/views/member/committeeActivity/activityRecords.vue#L10`, `src/views/member/committeeActivity/activityRecordList.vue#L76`, `src/views/member/committeeActivity/activityRecordList.vue#L292-L294`）
- **边界/异常**：removeRecord 末尾向父级抛出的 changed 事件 → 本页父级 activityRecords.vue 的 <activity-record-list :topic-id> 未绑定 @changed，本页没有该事件的监听者；该事件只对监听它的宿主页有效——如「活动台账」主页面 activityLedger.vue 用 @changed="loadTopics" 刷新主题 tab 的待处理角标。（`src/views/member/committeeActivity/activityRecordList.vue#L357-L358`, `src/views/member/committeeActivity/activityRecords.vue#L10`）
- **边界/异常**：点击阶段节点条的「全部」节点，或清空「阶段」下拉 → stageId 被置为空串，search 后请求不再携带 stageId（!XhyUtils.isIdEmpty(this.stageId) 不成立），列表恢复为全部阶段的记录。（`src/views/member/committeeActivity/activityRecordList.vue#L312-L316`, `src/views/member/committeeActivity/activityRecordList.vue#L281`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：阶段节点条 stage-timeline（src/components/stageFlow/StageTimeline.vue）内部的节点渲染分支（showAll 聚合节点、badgeType 为 count/required、isNodeActive 高亮）由传入的 stages 字段形态自动识别，本页切片未展开其内部实现；该组件 apiCallCount=0，不发起接口，故不影响本页 callId 覆盖。（`src/views/member/committeeActivity/activityRecordList.vue#L4-L11`）
- **[runtime_dependent]**（`refId=None`）：列表行的 state / stageName / pendingCount / activityId / applyUserName 等字段形态完全由后端 /admin/committeeActivity/list 决定，前端只按字段渲染；其中待处理角标的份数由后端下发，文案「待确认 / 待重提」由前端按 isHq 切换，实际语义取决于后端返回口径。（`src/views/member/committeeActivity/activityRecordList.vue#L74-L122`, `src/views/member/committeeActivity/activityRecordList.vue#L213-L216`）
