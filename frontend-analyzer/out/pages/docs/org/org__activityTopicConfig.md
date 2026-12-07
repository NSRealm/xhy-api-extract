# `/org/activityTopicConfig` — 机构管理 > 主题配置

- **`pageId`**：`org__activityTopicConfig` · **菜单域**：`org` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/member/committeeActivity/activityTopicConfig.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1018-L1027`

## 一、页面概览

「主题配置」页（/org/activityTopicConfig）位于「机构管理 -> 主题配置」，是总会秘书处维护专委会申报主题的配置页：新增/编辑主题、上线/下线、删除，并把主题与阶段配置页串起来（行内「阶段配置」跳 /org/committeeStageConfig?topicId=...）。路由在静态路由表中带 hidden 标记但未配 meta.adminPerm，左侧菜单显隐由 permission.js 第 42–44 行依据后端返回的 res.path 重算，菜单是否出现与登录用户能否在地址栏直达是两件事。首屏在 created 中先过一道总会身份闸门（isHq 即 branchIdMixin === 0），通过后调用 /admin/committeeActivityTopic/list 分页拉取主题；「添加/编辑」打开本地弹窗 activity-topic-edit（内部调用 /admin/activitySettingTemplate/list 与 /admin/committeeActivityTopic/save），「更多」下拉提供上线/下线（/committeeActivityTopic/publish）与删除（/committeeActivityTopic/delete）。

## 二、四层权限与入口约束

- **访问入口**：由活动台账主页面（/org/activityLedger）右上角「配置」进入本页（组件头注释写明入口来源）；路由注册在 asyncRouterMap「机构管理」分组下，已登录的总会管理员也可在地址栏直接输入 /org/activityTopicConfig 访问。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/org/activityTopicConfig`） · 静态隐藏：`True`
- 路由条目静态声明了 meta.hidden: true（src/router/index.js 第 1018–1027 行），但未配置 meta.adminPerm，也不在 permission.js 白名单或任何硬编码隐藏覆盖名单内
- 左侧菜单最终显隐由 permission.js 第 42–44 行动态重算：child.meta.adminPerm 为空时取 !checkPathExistence(role, route[i].path, path)，即后端返回的 res.path 菜单树里含 /org/activityTopicConfig 时左侧菜单显示、不含时隐藏——这里只决定左侧导航是否出现，不决定路由是否注册
- 页面所在的一级菜单「机构管理」的 meta.hidden 由子路由是否全部隐藏反推（permission.js 第 45–49 行）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 的 whiteList 数组（/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）内，未登录（缺 shId/adminId/Authorization）访问会 next 重定向至 /login
- 登录后动态路由经 addRoutes 全量注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截；本路由没有 meta.adminPerm，也不做物理裁剪，所以后端下发的菜单路径不构成地址栏直达的门槛
- 页面自身还有一道业务身份闸门（非路由守卫）：created 中 isHq（this.branchIdMixin === 0）不成立时提示「仅总会可配置活动主题」并 $router.replace('/org/activityLedger') 后 return

### 2.3 页内控件门控（`uiElementGuards`）
- 整页身份闸门：created 中 if (!this.isHq)（isHq 为 computed：this.branchIdMixin === 0）成立时提示「仅总会可配置活动主题」并 replace 回 /org/activityLedger，既不渲染表格也不发起列表请求
- 空态引导 el-alert 仅在 !tableLoading && !list.length 时展示（引导「先点右上角「添加」创建主题，再在行内「阶段配置」里配置阶段/任务」）
- 表格「更多」下拉首项文案随状态切换：Number(row.publishStatus) === TOPIC_PUBLISH_STATUS.ONLINE ? '下线' : '上线'
- 状态列「已截止」附加标签受 v-if="isDeadlinePassed(row)" 控制（row.deadlineTime 转时间戳后 < Date.now()），为展示派生，不修改 publishStatus
- 分页器可选每页条数取自全局 mixin 的 pageSizeArrayMixin（[10, 20, 50, 100]），当前页由 :current-page.sync="page" 双向绑定

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 5 条 xhy-api 后端接口（主题列表 /admin/committeeActivityTopic/list、上下线 /publish、删除 /delete、模板列表 /admin/activitySettingTemplate/list、保存 /save），均需经 Spring Security AuthenticationFilter + TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装在发包前自动注入 shId / branchId 公共参数并附加 MD5 请求签名（sign + signTimeStamp）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 进入页面先做总会身份闸门：若 !this.isHq 成立（isHq 为 computed，取值 this.branchIdMixin === 0），执行 this.$message.warning('仅总会可配置活动主题') 与 this.$router.replace('/org/activityLedger') 后直接 return，不再发起任何请求。；结果：分支机构身份即使直接敲 URL 也会被弹回活动台账主页面，避免看到总会的主题配置。 （证据：`src/views/member/committeeActivity/activityTopicConfig.vue#L101-L113`, `src/common/mixin.js#L25`）
2. **[created]** 条件：仅在 this.isHq 为真（this.branchIdMixin === 0，身份闸门未命中）时 → 调用 loadList()：先置 tableLoading = true，以 { page: this.page(1), size: this.size(10) } 为基参，this.keyword 非空时补 keyword，this.publishStatus !== '' && this.publishStatus !== null 时补 publishStatus，再 await committeeTopicList(params) 发 GET /admin/committeeActivityTopic/list，成功后把 data?.list || [] 与 Number(data?.total) || 0 写入 this.list / this.total。（覆盖 `callId`: org__activityTopicConfig__c001__committeeTopicList）；结果：首屏渲染主题表格第 1 页（每页 10 条）；请求异常时只 console.error('主题列表加载失败：', error)，列表保持空数组，finally 中关闭 tableLoading。 （证据：`src/views/member/committeeActivity/activityTopicConfig.vue#L107-L135`）

## 四、用户核心交互流

### 按主题名称与上下线状态筛选主题列表（`flow_search_topic`）
- **触发入口**：`关键字输入框（placeholder 主题名称）与状态下拉（已上线/已下线）` / `@input="search" / @change="search"`（`src/views/member/committeeActivity/activityTopicConfig.vue#L5-L15`）
- **前置条件**：本页已通过 isHq 身份闸门，表格可渲染；关键字输入经 debounce 400ms 延迟触发，连续输入只在停顿后发一次请求
  1. 条件：无条件 → search（debounce(function () {...}, 400)）先把 this.page 置 1，再调用 loadList()：关键字只在 this.keyword 为真时作为 keyword 参数下发，状态只在 this.publishStatus !== '' && this.publishStatus !== null 时作为 publishStatus 下发（已上线 = TOPIC_PUBLISH_STATUS.ONLINE 即 1、已下线 = OFFLINE 即 0）。（`callId`: org__activityTopicConfig__c001__committeeTopicList） → 结果：列表按新条件从第 1 页重新拉取并刷新表格。 （`src/views/member/committeeActivity/activityTopicConfig.vue#L5-L15`, `src/views/member/committeeActivity/activityTopicConfig.vue#L122-L141`）

### 翻页与切换每页条数（`flow_pagination`）
- **触发入口**：`分页器（layout: total, sizes, prev, pager, next）` / `@size-change="onSizeChange" / @current-change="loadList"`（`src/views/member/committeeActivity/activityTopicConfig.vue#L41-L51`）
- **前置条件**：表格已加载（非总会身份会被 created 闸门弹回，无法到达此交互）
  1. 条件：无条件 → 点页码触发 @current-change 直接调用 loadList()；切换每页条数触发 onSizeChange()，先 this.page = 1 再 loadList()，请求参数 page / size 取分页器 :current-page.sync / :page-size.sync 同步后的值。（`callId`: org__activityTopicConfig__c001__committeeTopicList） → 结果：按新页码或新页大小重新拉取主题列表，total 回填分页总数。 （`src/views/member/committeeActivity/activityTopicConfig.vue#L41-L51`, `src/views/member/committeeActivity/activityTopicConfig.vue#L143-L147`）

### 返回活动台账主页面（`flow_back_ledger`）
- **触发入口**：`返回` / `@click="goBack"`（`src/views/member/committeeActivity/activityTopicConfig.vue#L18`）
  1. 条件：无条件 → goBack() 执行 this.$router.push('/org/activityLedger')——用 push 而非 go(-1)，回到活动台账主页面（主题 tab 与申请记录都由主页面承载）。 → 结果：路由跳转到 /org/activityLedger，本页标签保留在历史栈中。 （`src/views/member/committeeActivity/activityTopicConfig.vue#L149-L152`）

### 进入该主题的阶段/任务配置页（`flow_stage_config`）
- **触发入口**：`阶段配置` / `topic-table 行内 @click="$emit('stage-config', row)" → 父级 @stage-config="goStageConfig"`（`src/views/member/committeeActivity/topicTable.vue#L27`, `src/views/member/committeeActivity/activityTopicConfig.vue#L26`）
- **前置条件**：行数据 row.id 非空：XhyUtils.isIdEmpty(row?.id) 为真时方法直接 return，不跳转
  1. 条件：仅在 XhyUtils.isIdEmpty(row?.id) 为假时 → goStageConfig(row) 执行 this.$router.push({ path: '/org/committeeStageConfig', query: { topicId: row.id } })，把主题 ID 带入阶段配置页。 → 结果：进入该主题的阶段配置独立页，阶段/任务在该页维护，任务行「配置字段」再进表单字段设置。 （`src/views/member/committeeActivity/activityTopicConfig.vue#L154-L158`, `src/views/member/committeeActivity/topicTable.vue#L24-L28`）

### 新增申报主题并保存（`flow_add_topic`）
- **触发入口**：`添加` / `@click="openAdd"`（`src/views/member/committeeActivity/activityTopicConfig.vue#L19`）
- **前置条件**：总会身份（isHq，即 branchIdMixin === 0）；弹窗关闭后新增/编辑互不残留：openAdd 会把 editingTopic 置为 null
  1. 条件：无条件 → openAdd() 先把 this.editingTopic 置 null、this.editVisible 置 true，弹出 activity-topic-edit（el-dialog 标题按 isEdit 显示「新增主题」）；弹窗的 watch value(visible) 在 visible 为真时先 reset() 清空上一次残留值，再调用 loadTemplates() 发 GET /admin/activitySettingTemplate/list，入参 { belongType: 1 }。此外，若此前编辑过某行、openAdd 把 editingTopic 由非空置为 null，同一个 tick 内 topic watch 也会命中，同样会并发发出第二次模板列表请求。（`callId`: org__activityTopicConfig__c004__activitySettingTemplateList） → 结果：模板下拉的 templates 取返回列表 filter(item => Number(item?.activityType) !== 2) 后的结果（考级活动模板不能从台账发起，直接不展示）；接口失败时 templates = [] 并 console.error('活动模板加载失败：', error)。 （`src/views/member/committeeActivity/activityTopicConfig.vue#L53-L54`, `src/views/member/committeeActivity/activityTopicConfig.vue#L160-L164`, `src/views/member/committeeActivity/activityTopicEdit.vue#L141-L147`, `src/views/member/committeeActivity/activityTopicEdit.vue#L166-L178`）
  2. 条件：仅在 String(this.form.topicName || '').trim() 非空时 → 点「保 存」触发 submit()：名称 trim 后为空则 this.$message.warning('请输入主题名称') 并 return；否则置 saving = true 并 POST /admin/committeeActivityTopic/save，入参 { id: this.isEdit ? this.topic.id : undefined, topicName, deadlineTime: this.form.deadlineTime || undefined, settingTemplateId: this.form.settingTemplateId ?? null }。（`callId`: org__activityTopicConfig__c005__committeeTopicSave） → 结果：新增成功时提示「已新增，配置好阶段与表单后再上线」，随后 $emit('saved') 使父级 @saved="loadList" 重拉列表，close() 关弹窗（:visible 由父级 editVisible 控制）；失败仅 console.error('主题保存失败：', error)，finally 把 saving 复位。 （`src/views/member/committeeActivity/activityTopicEdit.vue#L195-L219`, `src/views/member/committeeActivity/activityTopicConfig.vue#L54`）

### 编辑已有申报主题（名称/申报截止时间/活动模板）（`flow_edit_topic`）
- **触发入口**：`编辑` / `topic-table 行内 @click="$emit('edit', row)" → 父级 @edit="openEdit"`（`src/views/member/committeeActivity/topicTable.vue#L28`, `src/views/member/committeeActivity/activityTopicConfig.vue#L27`）
- **前置条件**：总会身份（isHq，即 branchIdMixin === 0）；行数据 row.id 非空（isEdit 由 XhyUtils.isIdEmpty(this.topic?.id) 取反判定，为空即新增态）
  1. 条件：无条件 → openEdit(row) 把 this.editingTopic 置为当前行、this.editVisible 置 true；弹窗 watch value(visible) 触发 reset()，用 topic 原值回显 topicName / deadlineTime / settingTemplateId，并调用 loadTemplates() 发 GET /admin/activitySettingTemplate/list（belongType: 1）。topic 变更的 watch 只在弹窗仍不可见时被 if (!this.value) return 提前拦下；openEdit 在同一 tick 内先改 editingTopic 再改 editVisible，只要 editingTopic 确实变化（首次编辑或换成另一行），父组件重渲染后两个 watch 都会命中（topic watch 执行时 this.value 已为 true），该情况下一次编辑会连续调用两次 loadTemplates、并发发出两个相同的模板列表请求；若 editingTopic 引用未变（如关闭后再点同一行的「编辑」），则只有 value watch 触发一次。（`callId`: org__activityTopicConfig__c004__activitySettingTemplateList） → 结果：编辑态表单回显；若原关联模板已不在返回列表里，computed invalidTemplateId 返回该 id，下拉额外渲染「原活动模板已失效（id xxx），请重新选择」的 disabled 占位项。 （`src/views/member/committeeActivity/activityTopicConfig.vue#L166-L170`, `src/views/member/committeeActivity/activityTopicEdit.vue#L124-L152`, `src/views/member/committeeActivity/activityTopicEdit.vue#L49-L56`）
  2. 条件：仅在 String(this.form.topicName || '').trim() 非空时 → 点「保 存」触发 submit() 并发 POST /admin/committeeActivityTopic/save，id 取 this.topic.id（编辑态），settingTemplateId 传 this.form.settingTemplateId ?? null（传 null 表示显式清空关联，后端 updateBasic 显式 SET 可写 NULL）。（`callId`: org__activityTopicConfig__c005__committeeTopicSave） → 结果：成功提示「已保存」，$emit('saved') 让父级 loadList 刷新列表并关闭弹窗。 （`src/views/member/committeeActivity/activityTopicEdit.vue#L196-L219`）

### 上线或下线主题（`flow_toggle_publish`）
- **触发入口**：`更多 → 上线/下线` / `topic-table @command="command => onCommand(command, row)" → command === 'toggle' → $emit('toggle', row) → 父级 @toggle="togglePublish"`（`src/views/member/committeeActivity/topicTable.vue#L29-L39`, `src/views/member/committeeActivity/activityTopicConfig.vue#L28`）
- **前置条件**：二次确认：this.$confirm(tip, '提示', { type: 'warning' })，用户取消或关闭（error 为 'cancel' 或 'close'）时不发起请求
  1. 条件：无条件 → togglePublish(row) 先算 toOnline = Number(row?.publishStatus) !== TOPIC_PUBLISH_STATUS.ONLINE，据此拼「上线后分支机构即可看到…确定上线吗？」或「下线后…对分支机构不可见…确定下线吗？」确认文案；确认后 POST /admin/committeeActivityTopic/publish，入参 { topicId: row.id, publishStatus: toOnline ? TOPIC_PUBLISH_STATUS.ONLINE : TOPIC_PUBLISH_STATUS.OFFLINE }。（`callId`: org__activityTopicConfig__c002__committeeTopicPublish） → 结果：成功提示「已上线」或「已下线」并调用 loadList() 刷新列表；catch 对 'cancel'/'close' 静默，其余 console.error('<上线|下线>主题失败：', error)。 （`src/views/member/committeeActivity/activityTopicConfig.vue#L172-L190`, `src/views/member/committeeActivity/topicTable.vue#L80-L84`）

### 删除主题（`flow_remove_topic`）
- **触发入口**：`更多 → 删除` / `topic-table @command → command === 'remove' → $emit('remove', row) → 父级 @remove="removeTopic"`（`src/views/member/committeeActivity/topicTable.vue#L37`, `src/views/member/committeeActivity/activityTopicConfig.vue#L29`）
- **前置条件**：XhyUtils.isIdEmpty(row?.id) 为假（为真时方法直接 return）；二次确认文案：确定删除主题【xxx】？已有申请记录的主题不能删除，只能下线。
  1. 条件：仅在 XhyUtils.isIdEmpty(row?.id) 为假时 → removeTopic(row) 先 await this.$confirm(...) 二次确认，确认后 POST /admin/committeeActivityTopic/delete，入参 { topicId: row.id }。（`callId`: org__activityTopicConfig__c003__committeeTopicDelete） → 结果：成功提示「删除成功」，再用全局 mixin 的 delUpdatePage({ oldPage: this.page, data: this.list }) 修正页码（data.length <= sum && oldPage > 1 时页码减 1，sum 默认 1）后 loadList() 刷新；后端因存在申请记录而拒绝时只在 catch 里 console.error('删除主题失败：', error)。 （`src/views/member/committeeActivity/activityTopicConfig.vue#L192-L204`, `src/common/mixins/commonMixins.js#L60-L73`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `org__activityTopicConfig__c001__committeeTopicList` | loadList | `GET /admin/committeeActivityTopic/list` | `2fe594aabf00584414b4d8261ffbfb133977880c596295f8e12377c7a08ed064` | - | `src/views/member/committeeActivity/activityTopicConfig.vue#L127` |
| `org__activityTopicConfig__c002__committeeTopicPublish` | togglePublish | `POST /admin/committeeActivityTopic/publish` | `c16faec34cb9d4ef6bd04a5446acb25252caa3206457efe52b3657e37aed69cb` | - | `src/views/member/committeeActivity/activityTopicConfig.vue#L181-L184` |
| `org__activityTopicConfig__c003__committeeTopicDelete` | removeTopic | `POST /admin/committeeActivityTopic/delete` | `0e6e5f36d1295d00b222464be74e34223af13519f1ff449b10217ea299d1c574` | if (XhyUtils.isIdEmpty(row?.id)) return | `src/views/member/committeeActivity/activityTopicConfig.vue#L197` |
| `org__activityTopicConfig__c004__activitySettingTemplateList` | loadTemplates | `GET /admin/activitySettingTemplate/list` | `2f8ef2729d0e0a4d43b7cf98669916f7c72e571489fba71c7668c2cb294a9800` | - | `src/views/member/committeeActivity/activityTopicEdit.vue#L169` |
| `org__activityTopicConfig__c005__committeeTopicSave` | 保 存 | `POST /admin/committeeActivityTopic/save` | `001202e9c41cb2ac0943bfc75562c1ed19577e7d48abc56df1d7a5e6be0303f4` | if (!topicName) { this.$message.warning('请输入主题名称') return } | `src/views/member/committeeActivity/activityTopicEdit.vue#L204-L210` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `replace` → `org__activityLedger`（参数：无，`src/views/member/committeeActivity/activityTopicConfig.vue#L111`）
  - `push` → `org__activityLedger`（参数：无，`src/views/member/committeeActivity/activityTopicConfig.vue#L151`）
  - `push` → `org__committeeStageConfig`（参数：topicId，`src/views/member/committeeActivity/activityTopicConfig.vue#L157`）

## 七、副作用与异常边界

- **[shared_component_open]** `src/views/member/committeeActivity/activityTopicEdit.vue`：本地弹窗 activity-topic-edit（el-dialog，v-model 绑定父级 editVisible）承担主题名称、申报截止时间与关联活动模板的编辑与保存；打开即触发模板列表请求。（`src/views/member/committeeActivity/activityTopicConfig.vue#L53-L54`, `src/views/member/committeeActivity/activityTopicEdit.vue#L1-L8`）
- **[route_navigation]** `org__activityLedger`：「返回」执行 $router.push('/org/activityLedger')；created 身份闸门不通过时执行 $router.replace('/org/activityLedger')。（`src/views/member/committeeActivity/activityTopicConfig.vue#L149-L152`, `src/views/member/committeeActivity/activityTopicConfig.vue#L107-L113`）
- **[route_navigation]** `org__committeeStageConfig`：行内「阶段配置」执行 $router.push({ path: '/org/committeeStageConfig', query: { topicId: row.id } })。（`src/views/member/committeeActivity/activityTopicConfig.vue#L154-L158`, `src/views/member/committeeActivity/topicTable.vue#L26-L27`）
- **[api_mutation]** `/admin/committeeActivityTopic/publish`：上下线写操作：publishStatus 置 1（已上线）或 0（已下线），写入前经确认弹窗，成功后重拉列表。（`src/views/member/committeeActivity/activityTopicConfig.vue#L172-L190`）
- **[api_mutation]** `/admin/committeeActivityTopic/delete`：删除主题写操作：成功后用 delUpdatePage 修正当前页码再重拉列表；存在申请记录时由后端拒绝。（`src/views/member/committeeActivity/activityTopicConfig.vue#L192-L204`）
- **[api_mutation]** `/admin/committeeActivityTopic/save`：弹窗保存主题（id 为空即新增、非空即编辑）；settingTemplateId 传 null 表示清空模板关联。（`src/views/member/committeeActivity/activityTopicEdit.vue#L196-L219`）

- **边界/异常**：分支机构身份（this.branchIdMixin === 0 不成立）直接输入 URL 打开本页 → created 提示「仅总会可配置活动主题」并 $router.replace('/org/activityLedger') 后 return，不发起 /admin/committeeActivityTopic/list 请求。（`src/views/member/committeeActivity/activityTopicConfig.vue#L107-L115`）
- **边界/异常**：/admin/committeeActivityTopic/list 请求异常 → catch 打印「主题列表加载失败：」；首次加载失败时 this.list 仍为空数组，finally 关闭 tableLoading，此时空态 el-alert（!tableLoading && !list.length 成立）展示引导文案；若已有列表数据后刷新失败，list 保留上一次结果、空态与分页数据不变（loadList 发起前不清空 list）。（`src/views/member/committeeActivity/activityTopicConfig.vue#L119-L135`, `src/views/member/committeeActivity/activityTopicConfig.vue#L33-L39`）
- **边界/异常**：行数据 row.id 为空（XhyUtils.isIdEmpty(row?.id) 为真） → goStageConfig 与 removeTopic 均直接 return：不跳阶段配置页、也不发删除请求。（`src/views/member/committeeActivity/activityTopicConfig.vue#L154-L158`, `src/views/member/committeeActivity/activityTopicConfig.vue#L192-L197`）
- **边界/异常**：删除时后端因该主题已有申请记录而拒绝 → 前端只 console.error('删除主题失败：', error)，不修正页码、不重拉列表（提示文案由后端返回），此时只能改用「更多 → 下线」。（`src/views/member/committeeActivity/activityTopicConfig.vue#L196-L204`, `src/views/member/committeeActivity/topicTable.vue#L37`）
- **边界/异常**：上线/下线确认弹窗被取消或关闭（$confirm 抛出 'cancel' / 'close'） → catch 判定 error === 'cancel' 或 error === 'close' 时不打印日志、不发请求，列表状态保持不变。（`src/views/member/committeeActivity/activityTopicConfig.vue#L179-L190`）
- **边界/异常**：编辑弹窗里原关联的活动模板已不在可选列表（被删或非本租户） → invalidTemplateId 返回该 id，下拉渲染 disabled 占位项「原活动模板已失效（id xxx），请重新选择」；不改选直接保存会被后端以「关联的活动模板不存在或已删除」拒绝。（`src/views/member/committeeActivity/activityTopicEdit.vue#L49-L56`, `src/views/member/committeeActivity/activityTopicEdit.vue#L133-L138`）
- **边界/异常**：保存时主题名称 trim 后为空 → submit 直接 this.$message.warning('请输入主题名称') 并 return，不置 saving、不发 /admin/committeeActivityTopic/save。（`src/views/member/committeeActivity/activityTopicEdit.vue#L196-L202`）
- **边界/异常**：活动模板列表接口失败 → templates 置空数组（下拉无选项），console.error('活动模板加载失败：', error)，不影响主题名称与申报截止时间的保存。（`src/views/member/committeeActivity/activityTopicEdit.vue#L166-L178`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：上线前是否已配好阶段配置与申请表单由后端校验（源码注释说明「上线前后端校验阶段配置与申请表单已配好」），校验失败的具体文案与规则不在前端切片内，前端只在 catch 里 console.error。（`src/views/member/committeeActivity/activityTopicConfig.vue#L172-L190`）
- **[other]**（`refId=None`）：表格组件 topicTable 只派发 stage-config / edit / toggle / remove 四个事件、自身不发任何请求，列表查询与全部写操作由父页 activityTopicConfig 承担；Vue 2 组件事件名区分大小写，故统一用短横线事件名。（`src/views/member/committeeActivity/topicTable.vue#L50-L56`）
