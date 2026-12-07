# `/org/activityLedger` — 机构管理 > 活动台账

- **`pageId`**：`org__activityLedger` · **菜单域**：`org` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/member/committeeActivity/activityLedger.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1010-L1017`

## 一、页面概览

「活动台账」页（/org/activityLedger）位于「机构管理 -> 活动台账」，是专委会活动申报台账的主入口：总会秘书处（branchIdMixin === 0）按主题 tab 查看全部专委会的申请记录并可进入主题配置，分支机构按已上线主题 tab 查看本会记录、另有跨主题「我的申请」tab 并在顶部发起活动。首屏 created 由本页 loadTopics 分页拉全 /admin/committeeActivityTopic/list 拼出主题 tab，随后首个 tab（:lazy="true"）渲染的折叠子组件 activity-record-list 在 init 中先按需 dispatch BranchList，再同步发起 /admin/stage/instance/stageCount 与 /admin/committeeActivity/list（「我的申请」tab 走 /admin/committeeActivity/myList），无 await 阻塞、异步并发完成。列表支持专委会/阶段/日期区间/关键字筛选、分页、查看详情（跳 org__activityLedgerDetail）与删除（/admin/committeeActivity/delete 软删）；顶部「配置」跳 org__activityTopicConfig，「发起活动」携 topicId 跳 org__applyActivity。topic 模式下列表顶部挂载共享组件 stage-timeline（comp__components__stageFlow__StageTimeline）承担阶段节点条与节点点击筛选。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「机构管理 -> 活动台账」进入 /org/activityLedger（asyncRouterMap 子路由 path: 'activityLedger'、name: 'activityLedger'、meta.title「活动台账」）；页面不接受任何 query/params 入参，主题与身份均由后端返回与本地 branchId 决定；页面内可 push 到主题配置页、活动发起页与台账详情页。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/org/activityLedger`） · 静态隐藏：`False`
- 路由在静态表中未声明隐藏（staticHidden: false），未配置 meta.adminPerm（meta 仅含 title「活动台账」），也不在 permission.js 的硬编码隐藏名单内。
- 左侧菜单显隐由 permission.js 第 42–44 行在 getAddRoute 中重算：child.meta.adminPerm 不存在时执行 child.meta.hidden = !checkPathExistence(role, route[i].path, path)，即后端角色路径返回 /org/activityLedger 时「活动台账」在左侧菜单显示、未返回时隐藏；父级「机构管理」的 hidden 由第 45–49 行按子级汇总。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- requiresLogin: true；permission.js 第 160 行在 getShId()、getAdminId()、getAuthorization() 任一为空时拒绝放行并 next({ path: '/login', query })，因此未登录状态下无法进入本页。
- 本路由 meta 不含 adminPerm，第 173–176 行「非超管不允许硬权限页地址栏直达」的分支不会命中本页；登录后由 loadChamberRoutes 全量 addRoutes 注册动态路由，beforeEach 仅按登录态与 to.matched[].meta.adminPerm 拦截，本页的 URL 直达不受后端菜单路径影响（菜单路径只参与第一层左侧菜单显隐）。
- 无 proRouter 物理裁剪门禁（physicalRoutePruningGates 为空），路由注册不被裁剪。

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部「配置」按钮仅在 isHq（branchIdMixin === 0，总会秘书处）时渲染（v-if="isHq"）。
- 顶部「发起活动」按钮走 v-else-if="activeTopic"，即分支身份且 activeTab 命中某个主题才出现，并 :disabled="!activeTopic.canApply"、:title="activeTopic.canApply ? '' : '该主题已下线或已过申报截止时间'"。
- 主体内容整体受 v-if="loadedOnce" 控制（loading 结束、finally 中置位后才渲染）；loadError 为 true 时只渲染「主题加载失败，请重试」错误提示与「重试」按钮，不会落到空态分支。
- 分支身份且无主题时渲染 el-alert（v-if="!isHq && !topics.length"，title「暂未开放活动申请」）。
- 主题 tabs 容器 v-if="!isHq || topics.length"：只有总会且 topics 为空时该条件不成立，改渲染 el-empty（含「去配置主题」按钮）；分支恒有 tabs，并固定追加 v-if="!isHq" 的「我的申请」tab（name="mine"）。
- tab 标题角标 v-if="topic.pendingCount > 0"，大于 99 显示 '99+'，:title 按身份切换「待确认」/「待重提」；:lazy="true" 使每个主题 tab 的内容首次激活时才创建。
- 折叠子组件内：「专委会」下拉 v-if="mode === 'topic' && isHq"，「阶段」下拉 v-if="mode === 'topic'"，日期区间选择器与「活动名称 / 提交人」关键字输入框无 v-if 一律渲染。
- 列表列：「主题」列 v-if="mode === 'mine'"、「专委会」列 v-if="mode === 'topic' && isHq"；行内待处理角标 v-if="row.pendingCount > 0"；操作列「删除」按钮 v-if="!row.activityId"（已关联活动的记录不显示删除）。
- stage-timeline 仅在 v-if="mode === 'topic'" 时渲染，故「我的申请」tab 不显示阶段节点条。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 5 条前端调用均命中 xhy-api 后端契约（GET /admin/committeeActivityTopic/list、GET /admin/stage/instance/stageCount、GET /admin/committeeActivity/list、GET /admin/committeeActivity/myList、POST /admin/committeeActivity/delete），鉴权层级为 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager，按 Bearer Token 校验身份；请求经全局 Axios 封装自动注入 shId / branchId，并附加 sign=md5(genSignStr(data)+timeStamp+secret) 与 signTimeStamp 请求头及 X-CONSOLE-VERSION。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（created 第 122–124 行直接调用 this.loadTopics()，无任何前置判断） → 执行 loadTopics()：先置 topicsLoading = true、loadError = false，然后在 while (page <= TOPIC_MAX_PAGE) 循环里 await committeeTopicList({ page, size: TOPIC_PAGE_SIZE }) 逐页拉取主题（page 从 1 开始、size 固定 100、最多 50 页），把每页 data.list 拼入 all，并在 batch.length < TOPIC_PAGE_SIZE || all.length >= total 时 break；循环结束后 this.topics = all 并调用 syncActiveTab() 校正 activeTab。（覆盖 `callId`: org__activityLedger__c001__committeeTopicList）；结果：topics 被填充，随即按身份校正 activeTab（总会回落到 topics[0].id 或 ''，分支回落到已有 tab、topics[0].id 或 'mine'）；finally 中 topicsLoading = false、loadedOnce = true，从而放开 v-if="loadedOnce" 的主体渲染并触发首个主题 tab 的懒渲染。 （证据：`src/views/member/committeeActivity/activityLedger.vue#L122-L124`, `src/views/member/committeeActivity/activityLedger.vue#L137-L163`, `src/views/member/committeeActivity/activityLedger.vue#L165-L174`, `src/api/committeeActivity.js#L36-L38`）
2. **[created]** 条件：首个主题 tab 的懒渲染（el-tab-pane :lazy="true"，activeTab 已由 syncActiveTab 指向 topics[0].id）创建折叠子组件 activity-record-list 时，且 mode === 'topic' && this.isHq && !this.branchListMixin.length 成立 → 子组件 init() 先 await this.$store.dispatch('BranchList', this.$getShId() * 1) 补拉本协会分支/专委会列表，供「专委会」下拉按 branchType === COMMITTEE_BRANCH_TYPE(=2) 过滤；await 期间后续统计与列表请求尚未发起。；结果：branchListMixin 就绪，committeeOptions 得以渲染专委会选项；dispatch 失败只 console.error('专委会列表加载失败：')，不阻断后续阶段统计与列表加载。 （证据：`src/views/member/committeeActivity/activityRecordList.vue#L219-L237`, `src/views/member/committeeActivity/activityRecordList.vue#L209-L211`, `src/common/mixin.js#L286-L290`）
3. **[created]** 条件：同一子组件 init() 中，且 this.mode === 'topic'（总会与分支机构的首个主题 tab 均满足） → 调用 loadStageCounts()：组装 { bizType: STAGE_BIZ_TYPE.COMMITTEE_ACTIVITY(=1), configOwnerId: this.topicId }，仅当 this.isHq && !XhyUtils.isIdEmpty(this.branchId) 时追加 ownerBranchId（分支身份不传，由后端强制自身归属），await stageCount(params) 后经 normalizeStageCounts 把出参 StageCountPageVo { list, totalAll } 归一化（字段重命名、按 sort 升序、过滤 stageId 为空）。（覆盖 `callId`: org__activityLedger__c002__stageCount）；结果：stageNodes 与 totalAll 就绪，stage-timeline 节点条与「阶段」下拉获得各阶段名称与份数，节点条「全部」计数取后端 totalAll（含当前阶段已不在配置里的历史实例，不做前端求和）。 （证据：`src/views/member/committeeActivity/activityRecordList.vue#L239-L252`, `src/views/member/committeeActivity/activityRecordList.vue#L260-L273`, `src/views/member/committeeActivity/activityRecordList.vue#L233-L235`, `src/api/stage.js#L25-L28`）
4. **[created]** 条件：同一子组件 init() 中，紧接 loadStageCounts() 之后同步发起；源码第 234–236 行连续调用 this.loadStageCounts() 与 this.loadList() 均未 await，两请求按源码顺序同步发起、无阻塞、异步并发完成 → 调用 loadList()：组装 base = { page: this.page, size: this.size }，按条件追加 keyword、stageId、startTimeBegin + startTimeEnd；mode === 'topic' 分支（第 288–291 行）传 { ...base, topicId: this.topicId }，isHq 且 branchId 非空时再传 branchId，调用 committeeActivityList。（覆盖 `callId`: org__activityLedger__c003__committeeActivityList）；结果：list 与 total 填充活动记录表（活动名称、活动类型、阶段标签、起止时间、提交人、操作列），finally 中关闭 tableLoading；总会行数据含 branchName 以展示「专委会」列。 （证据：`src/views/member/committeeActivity/activityRecordList.vue#L225-L237`, `src/views/member/committeeActivity/activityRecordList.vue#L276-L302`, `src/views/member/committeeActivity/activityRecordList.vue#L287-L296`）

## 四、用户核心交互流

### 主题加载失败后点「重试」重新拉取主题（`flow_retry_topics`）
- **触发入口**：`重试` / `@click="loadTopics"（错误提示 el-alert 内的 text 按钮，外层受 v-if="loadedOnce"、内层受 v-if="loadError" 控制）`（`src/views/member/committeeActivity/activityLedger.vue#L17-L26`）
- **前置条件**：loadedOnce === true（第 15 行 v-if="loadedOnce" 已放行主体内容）；loadError === true（仅 catch 分支第 155–158 行置位，即上一次 /admin/committeeActivityTopic/list 失败）
  1. 条件：无条件 → 再次执行 loadTopics()：loadError 立即复位为 false、topicsLoading 置 true，重新进入分页 while 循环逐页请求 committeeTopicList，成功后 this.topics = all 并 syncActiveTab()。（`callId`: org__activityLedger__c001__committeeTopicList） → 结果：loadError 为 false 后模板由「主题加载失败，请重试」切回 v-else 正常分支：有主题渲染 tabs，总会无主题渲染 el-empty，分支无主题渲染「暂未开放活动申请」提示；tab 角标按新数据重算。 （`src/views/member/committeeActivity/activityLedger.vue#L15-L28`, `src/views/member/committeeActivity/activityLedger.vue#L137-L163`）

### 切换主题 tab 查看其它主题的申请记录（`flow_switch_topic_tab`）
- **触发入口**：`主题 tab（{{ topic.topicName }} 与待处理角标）` / `el-tabs v-model="activeTab" 切换 el-tab-pane（:name="String(topic.id)"、:lazy="true"）`（`src/views/member/committeeActivity/activityLedger.vue#L39-L56`）
- **前置条件**：topics 非空（el-tabs 的 v-if="!isHq || topics.length" 成立）；目标 tab 首次激活时才懒加载其内部 activity-record-list
  1. 条件：无条件（切换 activeTab 后 activeTopic 计算属性按 String(topic.id) === this.activeTab 重新匹配） → 目标 el-tab-pane 首次激活时创建 activity-record-list（mode="topic"、:topic-id="topic.id"），其 created → init() 依次：按需 await dispatch('BranchList')、调用 loadStageCounts()（configOwnerId = 该主题 id）、调用 loadList()（topicId = 该主题 id），两请求无 await 并发。（`callId`: org__activityLedger__c002__stageCount, org__activityLedger__c003__committeeActivityList） → 结果：该主题的阶段节点条（按本主题方案统计）与申请记录列表独立加载，待处理角标沿用 tab 标题；分支身份下顶部「发起活动」按钮随 activeTopic 变化切换目标主题，并按该主题 canApply 决定是否禁用（总会身份顶栏为「配置」按钮，不受 activeTopic 变化影响）。 （`src/views/member/committeeActivity/activityLedger.vue#L39-L56`, `src/views/member/committeeActivity/activityLedger.vue#L116-L119`, `src/views/member/committeeActivity/activityRecordList.vue#L219-L237`, `src/views/member/committeeActivity/activityRecordList.vue#L169-L180`）

### 分支身份切到「我的申请」查看本会跨主题记录（`flow_open_mine_tab`）
- **触发入口**：`我的申请` / `el-tab-pane label="我的申请" name="mine" :lazy="true"`（`src/views/member/committeeActivity/activityLedger.vue#L58-L61`）
- **前置条件**：isHq === false（该 pane 受 v-if="!isHq" 控制，总会身份无此 tab）；该 pane 首次被激活（:lazy="true"）
  1. 条件：仅在该 pane 首次激活创建 activity-record-list mode="mine" 时 → 子组件 created → init()：因 mode !== 'topic'，跳过 dispatch('BranchList') 与 loadStageCounts()，直接进入 loadList() 的 else 分支，用同一 base（page/size/keyword/stageId/startTimeBegin/startTimeEnd，不含 topicId 与 branchId）调用 committeeMyActivityList。（`callId`: org__activityLedger__c004__committeeMyActivityList） → 结果：表格渲染本会跨主题全部台账记录（含已下线主题），并额外显示「主题」列（v-if="mode === 'mine'"）以区分同名活动；因 stage-timeline 受 v-if="mode === 'topic'" 控制，「专委会」「阶段」下拉与阶段节点条均不渲染，日期区间与关键字筛选项仍可用。 （`src/views/member/committeeActivity/activityLedger.vue#L58-L61`, `src/views/member/committeeActivity/activityRecordList.vue#L233-L237`, `src/views/member/committeeActivity/activityRecordList.vue#L287-L294`, `src/views/member/committeeActivity/activityRecordList.vue#L76`）

### 按专委会/阶段/起止时间/关键字筛选申请记录（`flow_filter_records`）
- **触发入口**：`专委会、阶段、日期区间（开始时间 至 结束时间）、活动名称 / 提交人` / `专委会与阶段 el-select、el-date-picker 均为 @change="search"；关键字 el-input 为 @input="search"；search = debounce(fn, 400)`（`src/views/member/committeeActivity/activityRecordList.vue#L13-L70`, `src/views/member/committeeActivity/activityRecordList.vue#L305-L310`）
- **前置条件**：「专委会」下拉仅在 mode === 'topic' && isHq 时渲染；「阶段」下拉仅在 mode === 'topic' 时渲染；日期区间与关键字输入框始终渲染；连续输入由 debounce(..., 400) 合并，400ms 内只发包一次
  1. 条件：无条件（任一筛选条件变化后 400ms 触发） → search() 先把 this.page 重置为 1，再调用 loadList()（自动带 keyword / stageId / startTimeBegin + startTimeEnd；topic 模式下 topicId 必带、总会再带 branchId）；若 this.mode === 'topic' 还会再调用 loadStageCounts() 重新请求阶段统计——其入参只有 bizType/configOwnerId/ownerBranchId，不含阶段/日期/关键字，因此只有所选专委会变化时节点条份数才会真正改变。（`callId`: org__activityLedger__c002__stageCount, org__activityLedger__c003__committeeActivityList, org__activityLedger__c004__committeeMyActivityList） → 结果：列表按新条件从第 1 页返回结果并刷新 total；阶段节点条只随所选专委会（ownerBranchId）重新统计——阶段/日期/关键字筛选不会改变节点条份数，节点名称来自阶段配置、也不随筛选变化；接口失败只 console.error，列表保留上一次数据。 （`src/views/member/committeeActivity/activityRecordList.vue#L305-L310`, `src/views/member/committeeActivity/activityRecordList.vue#L276-L302`, `src/views/member/committeeActivity/activityRecordList.vue#L239-L252`）

### 点击阶段节点条按阶段筛选（`flow_stage_node_click`）
- **触发入口**：`阶段节点条（stage-timeline 节点）` / `@stage-click="onStageClick"`（`src/views/member/committeeActivity/activityRecordList.vue#L4-L11`）
- **前置条件**：mode === 'topic'（stage-timeline 的 v-if）；stageNodes 已由 loadStageCounts 填充（否则无可点节点）
  1. 条件：无条件（stageId 传 '' 表示「全部」，即清空阶段筛选） → onStageClick(stageId) 先 this.stageId = stageId || ''，再调用 search()（debounce 400ms）→ page 重置为 1 → loadList()（stageId 非空时带给 committeeActivityList）+ loadStageCounts()。（`callId`: org__activityLedger__c003__committeeActivityList, org__activityLedger__c002__stageCount） → 结果：记录列表按所选阶段过滤（同时清除分页回到第 1 页），stage-timeline 的 :active-stage-id 随 stageId 高亮；search() 虽会再调 loadStageCounts()，但其请求参数不含 stageId，节点条份数不会因点击节点而变化。 （`src/views/member/committeeActivity/activityRecordList.vue#L4-L11`, `src/views/member/committeeActivity/activityRecordList.vue#L312-L316`, `src/views/member/committeeActivity/activityRecordList.vue#L279-L291`）

### 翻页与切换每页条数（`flow_pagination`）
- **触发入口**：`分页器（total, sizes, prev, pager, next）` / `@size-change="onSizeChange"、@current-change="loadList"，并 :current-page.sync="page"、:page-size.sync="size"`（`src/views/member/committeeActivity/activityRecordList.vue#L125-L135`）
  1. 条件：仅在每页条数变化（size-change）时 → onSizeChange() 把 this.page 重置为 1 后调用 loadList()，用新的 size 重新查询当前模式对应的列表接口（topic → committeeActivityList，mine → committeeMyActivityList）。（`callId`: org__activityLedger__c003__committeeActivityList, org__activityLedger__c004__committeeMyActivityList） → 结果：回到第 1 页并按新 pageSize 展示数据，total 不变。 （`src/views/member/committeeActivity/activityRecordList.vue#L318-L322`, `src/views/member/committeeActivity/activityRecordList.vue#L287-L294`）
  2. 条件：仅在 current-page 变化（current-change）时 → @current-change 直接绑定 loadList()，使用 .sync 已更新的 this.page 与 this.size 重新请求列表接口。（`callId`: org__activityLedger__c003__committeeActivityList, org__activityLedger__c004__committeeMyActivityList） → 结果：表格切换到对应页数据，不刷新阶段节点条（分页只影响记录列表）。 （`src/views/member/committeeActivity/activityRecordList.vue#L125-L135`, `src/views/member/committeeActivity/activityRecordList.vue#L276-L297`）

### 查看台账记录详情（`flow_view_detail`）
- **触发入口**：`活动名称（表格内 text 按钮）/ 操作列「详情」` / `@click="goDetail(row)"`（`src/views/member/committeeActivity/activityRecordList.vue#L78-L86`, `src/views/member/committeeActivity/activityRecordList.vue#L109-L112`）
- **前置条件**：row.id 非空（goDetail 首行 if (XhyUtils.isIdEmpty(row?.id)) return 直接返回）；无二次确认
  1. 条件：无条件 → goDetail(row) 校验 row.id 非空后执行 this.$router.push({ path: '/org/activityLedgerDetail', query: { activityId: row.id } })。 → 结果：进入台账详情页并携带 activityId，由详情页按其自身逻辑加载记录与阶段流。 （`src/views/member/committeeActivity/activityRecordList.vue#L338-L342`, `src/views/member/committeeActivity/activityRecordList.vue#L80`, `src/views/member/committeeActivity/activityRecordList.vue#L111`）

### 删除台账申请记录并同步刷新角标（`flow_delete_record`）
- **触发入口**：`删除` / `@click="removeRecord(row)"（操作列 danger 文本按钮）`（`src/views/member/committeeActivity/activityRecordList.vue#L112-L119`）
- **前置条件**：row.activityId 为空（v-if="!row.activityId"，已关联活动的记录不渲染删除按钮，避免产生活动孤儿）；row.id 非空（removeRecord 首行 if (XhyUtils.isIdEmpty(row?.id)) return）；二次确认：this.$confirm(`您确定要删除【${row.title}】吗？删除后关联数据会丢失且不可恢复，请谨慎操作！`, '提示', { type: 'warning' })
  1. 条件：无条件（点击后先弹确认框） → 调用 this.$confirm(...) 弹出 warning 二次确认；用户取消时 $confirm 抛出 'cancel' / 'close'，被 catch 捕获后仅判断 error !== 'cancel' && error !== 'close' 才打印日志，不发删除请求。 → 结果：取消场景下无任何数据变更、无接口请求；仅关闭确认框。 （`src/views/member/committeeActivity/activityRecordList.vue#L345-L361`）
  2. 条件：仅在用户点击确认后 → await committeeActivityDelete({ activityId: row.id }) 发起 POST /admin/committeeActivity/delete（application/x-www-form-urlencoded）。（`callId`: org__activityLedger__c005__committeeActivityDelete） → 结果：后端软删该台账记录与其阶段流实例，前端提示 this.$message.success('删除成功')。 （`src/views/member/committeeActivity/activityRecordList.vue#L348-L351`, `src/api/committeeActivity.js#L170-L178`）
  3. 条件：仅在删除接口成功返回后 → this.page = this.delUpdatePage({ oldPage: this.page, data: this.list })（删掉当前页最后一条时回退一页），随后 loadList() 重新拉列表；若 this.mode === 'topic' 还调用 loadStageCounts() 刷新阶段节点条。（`callId`: org__activityLedger__c003__committeeActivityList, org__activityLedger__c004__committeeMyActivityList, org__activityLedger__c002__stageCount） → 结果：列表与阶段节点条按删除后的数据刷新；若删的是当前页最后一条则落到上一页而非空白页。 （`src/views/member/committeeActivity/activityRecordList.vue#L353-L356`, `src/common/mixins/commonMixins.js#L60-L73`）
  4. 条件：删除接口成功后（与第 3 步同一同步片段内） → this.$emit('changed')，父级 activityLedger 在 @changed="loadTopics" 中重新执行 loadTopics() 拉主题列表，刷新主题数量与各 tab 待处理角标。（`callId`: org__activityLedger__c001__committeeTopicList） → 结果：被删记录对应的待确认/待重提份数从 tab 角标中扣除，主题被删空时 tabs 会切换为空态或仅剩「我的申请」tab。 （`src/views/member/committeeActivity/activityRecordList.vue#L357-L358`, `src/views/member/committeeActivity/activityLedger.vue#L55`, `src/views/member/committeeActivity/activityLedger.vue#L60`, `src/views/member/committeeActivity/activityLedger.vue#L137-L163`）

### 总会进入主题配置页（`flow_go_topic_config`）
- **触发入口**：`配置（顶部工具栏）/ 去配置主题（空态 el-empty 内）` / `@click="goTopicConfig"`（`src/views/member/committeeActivity/activityLedger.vue#L4`, `src/views/member/committeeActivity/activityLedger.vue#L64-L66`）
- **前置条件**：顶部「配置」按钮仅在 isHq（branchIdMixin === 0）时渲染；「去配置主题」按钮出现在总会无主题的 el-empty 空态中；无二次确认、无入参校验
  1. 条件：无条件 → goTopicConfig() 执行 this.$router.push('/org/activityTopicConfig')。 → 结果：进入主题配置页进行主题增删改、上下线与阶段配置；返回台账时本页因未被缓存会重新 created 并 loadTopics 刷新 tab。 （`src/views/member/committeeActivity/activityLedger.vue#L176-L179`, `src/views/member/committeeActivity/activityLedger.vue#L122-L124`）

### 分支对当前主题发起活动（`flow_apply_activity`）
- **触发入口**：`发起活动` / `@click="goApply(activeTopic)"`（`src/views/member/committeeActivity/activityLedger.vue#L5-L12`）
- **前置条件**：isHq === false（该按钮与「配置」互斥：v-if="isHq" / v-else-if="activeTopic"，分支身份才出现）；activeTopic 非空（activeTab 命中某个主题）；:disabled="!activeTopic.canApply"，且 goApply 内部再次以 if (!topic.canApply) 拦截
  1. 条件：无条件（进入方法即校验） → goApply(topic)：if (XhyUtils.isIdEmpty(topic?.id)) return；if (!topic.canApply) { this.$message.warning('该主题已下线或已过申报截止时间，不能发起'); return }。 → 结果：主题 id 为空或 canApply 为 false 时不跳转，仅弹出 warning 提示（按钮 :title 也提示同一文案）。 （`src/views/member/committeeActivity/activityLedger.vue#L182-L187`, `src/views/member/committeeActivity/activityLedger.vue#L9-L10`）
  2. 条件：仅在 topic.id 非空且 topic.canApply 为 true 时 → this.$router.push({ path: '/org/applyActivity', query: { topicId: topic.id } })。 → 结果：携 topicId 进入活动发起/申请表页，由后端再次校验主题已上线且未过截止时间。 （`src/views/member/committeeActivity/activityLedger.vue#L188`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `org__activityLedger__c001__committeeTopicList` | 重试 | `GET /admin/committeeActivityTopic/list` | `2fe594aabf00584414b4d8261ffbfb133977880c596295f8e12377c7a08ed064` | - | `src/views/member/committeeActivity/activityLedger.vue#L145` |
| `org__activityLedger__c002__stageCount` | loadStageCounts | `GET /admin/stage/instance/stageCount` | `5f44e55425b4b9629849f1280331af4070345dce6892b7ea40b0fb9341981d37` | - | `src/views/member/committeeActivity/activityRecordList.vue#L245` |
| `org__activityLedger__c003__committeeActivityList` | loadList | `GET /admin/committeeActivity/list` | `347568c4ced4512dc9d99e027bc6dd1e8ffcc9efc5f1dbc843322b3a8f68e3f1` | if (this.mode === 'topic') | `src/views/member/committeeActivity/activityRecordList.vue#L291` |
| `org__activityLedger__c004__committeeMyActivityList` | loadList | `GET /admin/committeeActivity/myList` | `426bec9c85e60a4d806441caf9b986bfa0b8b00b29ce8cd2a6bc4006e54fd65e` | else of if (this.mode === 'topic') | `src/views/member/committeeActivity/activityRecordList.vue#L293` |
| `org__activityLedger__c005__committeeActivityDelete` | 删除 | `POST /admin/committeeActivity/delete` | `06e407c74524a340a5d70bde82c076c8c034b3b33033c89638c87d3bf7e0619a` | if (XhyUtils.isIdEmpty(row?.id)) return | `src/views/member/committeeActivity/activityRecordList.vue#L350` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__stageFlow__StageTimeline`（`src/components/stageFlow/StageTimeline.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `org__activityTopicConfig`（参数：无，`src/views/member/committeeActivity/activityLedger.vue#L178`）
  - `push` → `org__applyActivity`（参数：topicId，`src/views/member/committeeActivity/activityLedger.vue#L188`）
  - `push` → `org__activityLedgerDetail`（参数：activityId，`src/views/member/committeeActivity/activityRecordList.vue#L341`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__stageFlow__StageTimeline`：topic 模式下列表顶部挂载共享组件 stage-timeline（tagName=stage-timeline，:stages=stageNodes、:active-stage-id=stageId、:show-all="true"、:all-count=totalAll），点击节点通过 @stage-click 回调 onStageClick 触发筛选；组件内部渲染逻辑未在本页切片展开。（`src/views/member/committeeActivity/activityRecordList.vue#L4-L11`, `src/views/member/committeeActivity/activityRecordList.vue#L312-L316`）
- **[vuex_write]** `Vuex:BranchList`：折叠子组件 init() 在 mode === 'topic' && isHq && !branchListMixin.length 时 dispatch('BranchList', $getShId() * 1) 补拉分支/专委会列表，供「专委会」下拉按 branchType === 2 过滤；失败仅 console.error，不阻断后续统计与列表加载。（`src/views/member/committeeActivity/activityRecordList.vue#L224-L232`, `src/views/member/committeeActivity/activityRecordList.vue#L208-L211`）
- **[api_mutation]** `/admin/committeeActivity/delete`：删除为写操作（POST，application/x-www-form-urlencoded，入参 activityId）：二次确认通过后 soft-delete 记录与其阶段流实例，成功后本地修正页码、重拉列表与阶段统计并 $emit('changed') 通知父级刷新主题角标。（`src/views/member/committeeActivity/activityRecordList.vue#L344-L362`, `src/api/committeeActivity.js#L176-L178`）
- **[route_navigation]** `org__activityLedgerDetail`：点击活动名称链接或操作列「详情」跳转 /org/activityLedgerDetail?activityId=<row.id>，row.id 为空时直接 return 不跳转。（`src/views/member/committeeActivity/activityRecordList.vue#L338-L342`, `src/views/member/committeeActivity/activityRecordList.vue#L80`）
- **[route_navigation]** `org__applyActivity`：分支身份点击「发起活动」在 canApply 校验通过后跳转 /org/applyActivity?topicId=<topic.id>，不满足条件只弹 warning 不跳转。（`src/views/member/committeeActivity/activityLedger.vue#L181-L189`）
- **[route_navigation]** `org__activityTopicConfig`：总会身份点击「配置」或空态「去配置主题」执行 $router.push('/org/activityTopicConfig') 进入主题配置页（无 query 参数）。（`src/views/member/committeeActivity/activityLedger.vue#L176-L179`, `src/views/member/committeeActivity/activityLedger.vue#L4`, `src/views/member/committeeActivity/activityLedger.vue#L64-L66`）

- **边界/异常**：主题列表接口 /admin/committeeActivityTopic/list 抛错（loadTopics 的 catch 命中） → loadError 置 true 并 console.error('主题列表加载失败：')；模板因 v-if="loadError" 优先于 v-else 空态，只渲染「主题加载失败，请重试」错误提示与「重试」按钮，不会把接口失败误报成「还没有活动主题」或「暂未开放活动申请」。（`src/views/member/committeeActivity/activityLedger.vue#L154-L162`, `src/views/member/committeeActivity/activityLedger.vue#L15-L28`）
- **边界/异常**：主题分页数据异常（后端 total 偏大或每页均满） → while 循环受 TOPIC_MAX_PAGE = 50 上限保护，最多请求 50 页即退出；每页 size 固定为 TOPIC_PAGE_SIZE = 100，batch.length < 100 或 all.length >= total 时提前 break，避免死循环与只显示第一页主题。（`src/views/member/committeeActivity/activityLedger.vue#L78-L80`, `src/views/member/committeeActivity/activityLedger.vue#L144-L152`）
- **边界/异常**：总会身份（isHq === true）且 topics 为空 → el-tabs 的 v-if="!isHq || topics.length" 不成立，改渲染 el-empty「还没有活动主题：先到「配置」创建主题并上线，之后这里会按主题展示申请记录」与「去配置主题」按钮；syncActiveTab 同时把 activeTab 置为 ''，故不会创建任何记录列表子组件。（`src/views/member/committeeActivity/activityLedger.vue#L39`, `src/views/member/committeeActivity/activityLedger.vue#L64-L66`, `src/views/member/committeeActivity/activityLedger.vue#L166-L170`）
- **边界/异常**：分支身份（isHq === false）且 topics 为空 → 渲染 el-alert 提示「暂未开放活动申请」，但 el-tabs 仍渲染（!isHq 为 true）并固定保留「我的申请」tab；syncActiveTab 把 activeTab 落到 'mine'，在途申请可继续在「我的申请」中处理。（`src/views/member/committeeActivity/activityLedger.vue#L28-L37`, `src/views/member/committeeActivity/activityLedger.vue#L58-L61`, `src/views/member/committeeActivity/activityLedger.vue#L172-L173`）
- **边界/异常**：当前 activeTab 指向的主题已从 topics 中消失（主题被删除或对分支下线） → syncActiveTab 在总会把 activeTab 回落到 topicIds[0] 或 ''，在分支回落到 topicIds[0] 或 'mine'；activeTopic 计算属性随之返回新主题或 null，顶部按钮在「配置」与（activeTopic 非空时的）「发起活动」之间切换显示。（`src/views/member/committeeActivity/activityLedger.vue#L110-L119`, `src/views/member/committeeActivity/activityLedger.vue#L165-L174`）
- **边界/异常**：记录已关联活动（row.activityId 非空） → 操作列不渲染「删除」按钮（v-if="!row.activityId"），避免删除记录后留下活动孤儿；后端也有同样的拦截校验。（`src/views/member/committeeActivity/activityRecordList.vue#L109-L121`）
- **边界/异常**：删除二次确认被取消（$confirm 抛出 'cancel' 或 'close'） → catch 中判断 error !== 'cancel' && error !== 'close' 才打印错误，取消场景静默返回，不发起 /admin/committeeActivity/delete，列表与角标不变。（`src/views/member/committeeActivity/activityRecordList.vue#L359-L361`）
- **边界/异常**：删除的是当前页最后一条记录（data.length <= sum && oldPage > 1） → delUpdatePage({ oldPage, data, sum = 1 }) 返回 oldPage - 1，随后 loadList() 拉上一页，避免停留在空白页；否则页码不变。（`src/views/member/committeeActivity/activityRecordList.vue#L353-L356`, `src/common/mixins/commonMixins.js#L60-L73`）
- **边界/异常**：阶段统计接口 /admin/stage/instance/stageCount 失败 → loadStageCounts 的 catch 仅 console.error('阶段数量加载失败：')，stageNodes 与 totalAll 保持加载前的值（首屏即空数组），stage-timeline 节点条与「阶段」下拉无数据但记录列表仍正常展示。（`src/views/member/committeeActivity/activityRecordList.vue#L240-L252`）
- **边界/异常**：记录列表接口（committeeActivityList 或 committeeMyActivityList）失败 → loadList 的 catch 仅 console.error('申请记录加载失败：')，finally 关闭 tableLoading，list / total 维持上一次数据，不弹全局错误提示。（`src/views/member/committeeActivity/activityRecordList.vue#L276-L302`）
- **边界/异常**：activated() 刷新主题的分支（第 127–133 行）在当前布局下不可达 → Home.vue 第 183–185 行的 <keep-alive> 包裹已被注释、第 178/186 行的 router-view 未加 keep-alive，且本路由 meta 未声明 keepAlive（keepAlive: false），组件不会被缓存，因此 activated 中「hasActivated 为 true 时重新 loadTopics」属不可达分支（死代码）；从配置页/详情页返回实际依赖 router-view 重建触发 created 的 loadTopics 刷新。（`src/views/member/committeeActivity/activityLedger.vue#L126-L133`, `src/views/Home.vue#L181-L186`, `src/router/index.js#L1010-L1017`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：共享组件 stage-timeline（comp__components__stageFlow__StageTimeline，certainty=conditional）仅在 mode === 'topic' 时挂载；其内部节点渲染、show-all / all-count 语义与样式未在本页切片展开，本页只负责传入 stageNodes / stageId / totalAll 并接收 stage-click 事件回调。（`src/views/member/committeeActivity/activityRecordList.vue#L4-L11`）
- **[runtime_dependent]**（`refId=None`）：主题 tab 使用 :lazy="true"，内容的创建时机取决于激活的 tab；主题数量由后端返回，第二个及之后的主题 tab 各自在首次激活时再触发一次 loadStageCounts + loadList（topic 模式），实际请求次数随主题数在运行期变化。（`src/views/member/committeeActivity/activityLedger.vue#L39-L45`, `src/views/member/committeeActivity/activityRecordList.vue#L219-L237`）
- **[runtime_dependent]**（`refId=None`）：总会/分支身份由 isHq（branchIdMixin === 0，取 getLocal('branchId') * 1）在运行期决定，直接影响「配置」/「发起活动」按钮、「专委会」筛选与「我的申请」tab 的渲染；总会无主题时不会创建任何记录列表子组件，故其列表请求不发起。（`src/common/mixin.js#L25`, `src/views/member/committeeActivity/activityLedger.vue#L110-L119`, `src/views/member/committeeActivity/activityLedger.vue#L172-L173`）
