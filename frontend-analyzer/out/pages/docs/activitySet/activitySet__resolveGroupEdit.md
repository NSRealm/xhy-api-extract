# `/activitySet/resolveGroupEdit` — 活动管理 > 编辑分组

- **`pageId`**：`activitySet__resolveGroupEdit` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/activity/resolve/resolveGroupEdit.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`, `FE-MIXIN-01`
- **源码证据**：`src/router/index.js#L2286-L2294`

## 一、页面概览

该页面为「活动管理 / 编辑分组」表决分组配置与关联任务执行追踪页（`/activitySet/resolveGroupEdit`），静态路由配置 `meta.hidden: true` 在左侧导航隐藏，路由守卫不拦截已登录管理员 URL 直达。首屏拉取组织架构列表（`GET /admin/organization/list`），编辑态额外按 `query.id` 拉取分组详情（`GET /admin/vote/groupDetail`）；保存时动态分发至 `updateGroup`（`POST /admin/vote/updateGroup`）或 `addVoteGroup`（`POST /admin/vote/addGroup`）。当编辑态分组关联了表决任务（`form.id && taskId`）时，下方内嵌 `TaskMemberTable`（使用 `xhy-table` 与全局会员抽屉 `memberDrawer`）展示「未完成 / 已完成」执行主体，支持搜索分页、单条/批量消息通知、查看通知记录及打开会员详情抽屉。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 编辑分组」（`/activitySet/resolveGroupEdit`），静态路由在左侧菜单隐藏，由表决管理列表页点击新增分组（无参数）或编辑分组（携带 `?id=<分组ID>`）跳转进入。
- **URL 参数**：`query.id`：可选参数，表决分组 ID（保持字符串格式以防大整数精度丢失）；有值时进入编辑模式并拉取分组详情，无值时进入添加模式。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/resolveGroupEdit`） · 静态隐藏：`True`
- 静态路由已声明 `meta.hidden: true`，同时受 `getAddRoute` 按后端 `res.path` 匹配处理，默认不在左侧导航栏显示。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫与 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 或 `meta.hidden` 拦截 URL 直达，已登录管理员可直接访问。

### 2.3 页内控件门控（`uiElementGuards`）
- 卡片标题按 `form.id ? '编辑分组' : '添加分组'` 切换；「按组织架构限定投票人」开关与组织选择下拉框在编辑态均被禁用（`:disabled="Boolean(form.id)"`），且组织下拉仅在 `v-if="form.limitByOrg"` 时显示。
- 「应表决票数」输入框在开启组织架构限定时禁用（`:disabled="form.limitByOrg"`），并在切换组织时自动填充所选组织人数 `selectedOrg.count`。
- 「赞成数区间」（`passLimitMin` ~ `passLimitMax`）仅在 `v-if="showPassLimit"`（即 `Number(form.voteStyle) === 2` 批量表决）时渲染；当切换为单次表决（`1`）时 `watch` 自动清空两项区间值。
- 下方任务执行主体标签页仅在 `v-if="form.id && taskId"` 时渲染「未完成 / 已完成」两个 `TaskMemberTable`；详情请求尚未完成时在 `v-if="form.id && !detailLoaded"` 显示「正在加载任务信息...」提示。
- 内嵌子组件 `TaskMemberTable` 内：仅 `v-if="type === 'unfinished'"` 渲染多选列与单条消息通知入口（单位会员 `v-if="type === 'unfinished' && isMemberCompany(scope.row)"` 即 `subjectType === 1 && memberType === 2` 显示「通知代表人 / 通知联络人」下拉，其余 `v-else-if="type === 'unfinished'"` 显示「消息通知」按钮）；仅 `v-if="type === 'finished'"` 渲染「完成人」「完成时间」列；执行主体名称仅在 `canOpenMember(row)`（`subjectType === 1 && !isIdEmpty(row.subjectId)`）时高亮可点击打开会员抽屉。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：9 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 9 处前端调用点全部命中后端契约（共 9 条路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 读取 `$route.query.id`，并调用 `getExecutorOptions()` 请求 `organizationList({ branchId: 0, needCount: true })` 加载可选组织架构及各组织成员数量。（覆盖 `callId`: activitySet__resolveGroupEdit__c001__organizationList）；结果：填充 `executorOptions` 供「按组织架构限定投票人」下拉选择，并渲染底部 `fixed-bottom-btn` 操作栏。 （证据：`src/views/activity/resolve/resolveGroupEdit.vue#L200-L205`, `src/views/activity/resolve/resolveGroupEdit.vue#L269-L286`）
2. **[created]** 条件：仅在 `$route.query.id` 存在（编辑态）时 → 将 `id` 赋值给 `form.id` 并调用 `loadDetail()` 请求 `voteGroupDetail({ shId, groupId: this.form.id })` 获取表决分组详情与关联 `taskId`。（覆盖 `callId`: activitySet__resolveGroupEdit__c002__voteGroupDetail）；结果：回填表单字段（含 `groupName`、`voteStyle`、`watermarkText`、`voteLimit`、`passLimitMin`、`passLimitMax`、`resolveHandSigned`、`noAbstain`、`needVoteNote`、`orgId`、`limitByOrg`、`startTime`、`endTime`）与 `taskId`；在 `finally` 中置 `detailLoaded = true` 关闭加载提示。 （证据：`src/views/activity/resolve/resolveGroupEdit.vue#L272-L276`, `src/views/activity/resolve/resolveGroupEdit.vue#L295-L327`）
3. **[created]** 条件：仅在编辑态 `form.id && taskId` 成立、内嵌子组件 `TaskMemberTable`（`unfinished` 与 `finished` 双 Tab）挂载创建时 → 两个 `TaskMemberTable` 实例各自执行 `fetchList()`：当 `sourceBizType === 'activityVote'` 时调用 `activityVoteExecutorList`，否则调用 `taskExecutorList`（本页未传 `sourceBizType` prop，默认空串走 `taskExecutorList` 分支）拉取对应 `executeStatus`（0=未完成 / 1=已完成）的执行主体分页列表。（覆盖 `callId`: activitySet__resolveGroupEdit__c005__activityVoteExecutorList, activitySet__resolveGroupEdit__c006__taskExecutorList）；结果：在 `xhy-table` 中渲染未完成与已完成执行主体名单，并通过 `@update:total` 回写两个 Tab 标题括号内的统计总数。 （证据：`src/views/activity/resolve/resolveGroupEdit.vue#L172-L188`, `src/views/notice/task/components/TaskMemberTable.vue#L16-L23`, `src/views/notice/task/components/TaskMemberTable.vue#L192-L194`, `src/views/notice/task/components/TaskMemberTable.vue#L213-L240`）

## 四、用户核心交互流

### 配置组织限定与表决规则并保存分组（`select_org_and_save_group`）
- **触发入口**：`请选择组织 / 保 存` / `@change="onOrgChange" / @click="save"`（`src/views/activity/resolve/resolveGroupEdit.vue#L21-L28`, `src/views/activity/resolve/resolveGroupEdit.vue#L202`）
- **前置条件**：分组名 `form.groupName` 非空且不能为「其他」；`form.voteLimit` 不能小于 0。；开启 `form.limitByOrg` 时必须选择组织 `form.orgId`。；赞成数区间 `passLimitMin` / `passLimitMax` 留空表示不限制，填写时必须为正整数且最少不能大于最多。
  1. 条件：新建态开启「按组织架构限定投票人」并选择组织时 → 执行 `onOrgChange(orgId)`，从 `executorOptions` 查找所选组织并自动将其成员数 `selectedOrg.count` 写入 `form.voteLimit`。 → 结果：自动同步应表决票数并保持该输入框禁用状态。 （`src/views/activity/resolve/resolveGroupEdit.vue#L287-L294`）
  2. 条件：点击「保 存」并通过全部前置校验后 → 组装保存参数（空 `voteLimit` 转为 `-1`；非批量表决时 `passLimitMin`/`passLimitMax` 置空；编辑态且有 `taskId` 时附加 `taskId`），根据 `this.form.id` 三元选择 `updateGroup`（编辑）或 `addVoteGroup`（新增）提交。（`callId`: activitySet__resolveGroupEdit__c003__addVoteGroup, activitySet__resolveGroupEdit__c004__updateGroup） → 结果：弹出后端返回提示，在 `finally` 重置 `saving = false`；保存成功（`errno === 0`）后调用 `returnBack()` 关闭页签并返回上一页。 （`src/views/activity/resolve/resolveGroupEdit.vue#L328-L375`, `src/api/resolve.js#L231-L237`）

### 搜索与分页查看关联表决任务的执行主体列表（`search_and_paginate_task_members`）
- **触发入口**：`执行主体名称搜索框 / 搜索按钮 / 分页器` / `@clear="handleSearch" / @keyup.enter.native="handleSearch" / @click="handleSearch" / @current-change="handlePageChange" / @size-change="handleSizeChange"`（`src/views/notice/task/components/TaskMemberTable.vue#L4-L14`, `src/views/notice/task/components/TaskMemberTable.vue#L81-L90`）
- **前置条件**：处于编辑态且该分组存在关联任务（`form.id && taskId`）。
  1. 条件：触发搜索或修改每页条数时重置 `currentPage = 1`，翻页时切换目标页码；依据 `sourceBizType === 'activityVote'` 选择专用或通用接口 → 在 `TaskMemberTable` 内调用 `fetchList()`，分别按 `sourceBizType` 请求 `activityVoteExecutorList` 或 `taskExecutorList`（本页默认 `taskExecutorList`）。（`callId`: activitySet__resolveGroupEdit__c005__activityVoteExecutorList, activitySet__resolveGroupEdit__c006__taskExecutorList） → 结果：刷新当前 Tab 的执行主体表格数据并通过 `@update:total` 更新 Tab 计数。 （`src/views/notice/task/components/TaskMemberTable.vue#L197-L240`）

### 向未完成执行主体发送单条消息通知（`send_single_notice`）
- **触发入口**：`消息通知（通知代表人 / 通知联络人 / 直接通知执行人）` / `@command="command => handleNotice(command, scope.row)" / @click="handleNotice('1', scope.row)"`（`src/views/notice/task/components/TaskMemberTable.vue#L62-L75`）
- **前置条件**：处于「未完成」Tab（`type === 'unfinished'`）。；需通过 `$confirm` 二次确认。
  1. 条件：确认发送通知弹窗后（单位会员按 `command` 区分 `1`=代表人、`3`=联络人，非单位会员固定传 `'1'`） → 开启全屏 loading 并调用 `noticeSingle({ executorId: row.id, userType, shId })` 发送催办通知。（`callId`: activitySet__resolveGroupEdit__c007__noticeSingle） → 结果：关闭 loading；`errno === 0` 提示「通知发送成功」，否则警告 `res.errmsg` 或网络异常提示「通知发送失败」。 （`src/views/notice/task/components/TaskMemberTable.vue#L244-L272`）

### 批量向选中的未完成执行主体发送消息通知（`send_batch_notice`）
- **触发入口**：`批量通知` / `@click="batchNotice"`（`src/views/notice/task/components/TaskMemberTable.vue#L24-L28`）
- **前置条件**：在「未完成」Tab 表格中至少勾选 1 行执行主体（`selectedRows.length > 0`），否则提示「请选择要通知的执行主体」。；需通过 `$confirm` 确认选中条数。
  1. 条件：用户确认批量通知后 → 开启全屏 loading，将勾选行 `id` 逗号拼接后调用 `taskNoticeBatch({ shId, taskId, executorIds })`。（`callId`: activitySet__resolveGroupEdit__c008__taskNoticeBatch） → 结果：关闭 loading；成功时提示发送成功条数与跳过条数（无执行人或已完成），清空勾选状态。 （`src/views/notice/task/components/TaskMemberTable.vue#L273-L306`）
  2. 条件：仅在 `taskNoticeBatch` 返回 `res.errno === 0` 时 → 重新调用 `fetchList()` 刷新执行主体列表。（`callId`: activitySet__resolveGroupEdit__c005__activityVoteExecutorList, activitySet__resolveGroupEdit__c006__taskExecutorList） → 结果：表格与 Tab 统计总数同步刷新。 （`src/views/notice/task/components/TaskMemberTable.vue#L299-L300`）

### 查看单条执行主体的消息通知记录（`view_notice_record`）
- **触发入口**：`通知记录` / `@click="openMessageRecord(scope.row)"`（`src/views/notice/task/components/TaskMemberTable.vue#L76`）
- **前置条件**：目标行存在 `row.id`（缺失时仅打开空记录弹窗不发请求）。
  1. 条件：仅在 `row?.id` 存在时 → 打开「通知记录」弹窗并展示头部任务与执行主体信息，调用 `taskMessageRecord({ executorId: row.id, shId })` 拉取历史通知明细。（`callId`: activitySet__resolveGroupEdit__c009__taskMessageRecord） → 结果：展示每条通知的接收人、身份（代表人/联络人/执行人）、手机号、发送时间、发送状态及已读/未读状态。 （`src/views/notice/task/components/TaskMemberTable.vue#L93-L125`, `src/views/notice/task/components/TaskMemberTable.vue#L312-L332`）

### 点击执行主体名称打开会员详情侧边抽屉（`open_member_drawer_from_subject`）
- **触发入口**：`执行主体名称（`{{ row.memberName || '—' }}`）` / `@click="openSubject(row)"`（`src/views/notice/task/components/TaskMemberTable.vue#L41-L47`）
- **前置条件**：满足 `canOpenMember(row)`：`row?.subjectType === 1 && !this.isIdEmpty(row.subjectId)`。
  1. 条件：仅在 `canOpenMember(row)` 为真时 → 调用全局 `commonMixins` 提供的 `this.drawerOpen({ type: 'toMember', idObj: { memberId: row.subjectId } })` 打开 `memberDrawer` 侧边抽屉。 → 结果：在右侧滑出展示该会员的详细档案抽屉。 （`src/views/notice/task/components/TaskMemberTable.vue#L91`, `src/views/notice/task/components/TaskMemberTable.vue#L333-L339`）

### 返回上一页（`return_previous_page`）
- **触发入口**：`返 回` / `@click="returnBack"`（`src/views/activity/resolve/resolveGroupEdit.vue#L203`）
  1. 条件：无条件 → 执行页面自身的 `returnBack()`，关闭标签页并调用 `this.$router.go(-1)`。 → 结果：关闭当前分组编辑页签并返回上一页面。 （`src/views/activity/resolve/resolveGroupEdit.vue#L376-L379`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__resolveGroupEdit__c001__organizationList` | getExecutorOptions | `GET /admin/organization/list` | `7338d68085f661ee4d5057701d3ee8ece39a8bd916517f125b362bf3a1e09bd1` | - | `src/views/activity/resolve/resolveGroupEdit.vue#L280-L283` |
| `activitySet__resolveGroupEdit__c002__voteGroupDetail` | 初始化/加载 | `GET /admin/vote/groupDetail` | `0d36c9727215b110db9ec5cdda9195767c32a613d05a10c6addbdfc96b697308` | if (!this.form.id) return | `src/views/activity/resolve/resolveGroupEdit.vue#L299-L302` |
| `activitySet__resolveGroupEdit__c003__addVoteGroup` | 保 存 | `POST /admin/vote/addGroup` | `904dff80d51a5f7f6a63558e647ee7f74cd9c4d1a214901d217329089c212003` | else of if (this.form.id) ; if (passLimitMin !== '' && passLimitMax !== '' && passLimitMin > passLimitMax) { return this.$message.warning('最 | `src/views/activity/resolve/resolveGroupEdit.vue#L369` |
| `activitySet__resolveGroupEdit__c004__updateGroup` | 保 存 | `POST /admin/vote/updateGroup` | `5c0bbfcc7367184aa1633223833410455a31c2c276dc380facfb880e79ed3dbf` | if (this.form.id) ; if (passLimitMin !== '' && passLimitMax !== '' && passLimitMin > passLimitMax) { return this.$message.warning('最 | `src/views/activity/resolve/resolveGroupEdit.vue#L369` |
| `activitySet__resolveGroupEdit__c005__activityVoteExecutorList` | fetchList | `GET /admin/activityVote/executors` | `d309e9a6311785d9f22f317173eb3e42e189b21bf8de02b4fc1658767970b9f2` | - | `src/views/notice/task/components/TaskMemberTable.vue#L217-L223` |
| `activitySet__resolveGroupEdit__c006__taskExecutorList` | fetchList | `GET /admin/task/executorList` | `a5c08b7748f6a8c797a01786c0ab0ab884b0fb130db6eea795ab12ba33bd9494` | - | `src/views/notice/task/components/TaskMemberTable.vue#L224-L231` |
| `activitySet__resolveGroupEdit__c007__noticeSingle` | 消息通知 | `POST /admin/task/noticeSingle` | `67b6d9be6e464822cf5f4a99750f892c9173616d4c9484fb0541754bf7703db1` | - | `src/views/notice/task/components/TaskMemberTable.vue#L259-L263` |
| `activitySet__resolveGroupEdit__c008__taskNoticeBatch` | 批量通知 | `POST /admin/task/noticeBatch` | `ad27e4eb716c6cb95a63d8bd1968fb0d36068856f0cbb570b14f26eb219b38c4` | if (!this.selectedRows.length) { return this.$message.warning('请选择要通知的执行主体') } | `src/views/notice/task/components/TaskMemberTable.vue#L289-L293` |
| `activitySet__resolveGroupEdit__c009__taskMessageRecord` | 通知记录 | `GET /admin/task/messageRecord` | `74b9fe5befb715b95fa7259b794437b1c64963d125feba6eaece2fdca4a24096` | if (!row?.id) return | `src/views/notice/task/components/TaskMemberTable.vue#L318-L321` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__resolveGroupEdit__c002__voteGroupDetail` | `data.taskId` | `taskId` | 是 | - | `src/views/activity/resolve/resolveGroupEdit.vue#L305` |
| `activitySet__resolveGroupEdit__c002__voteGroupDetail` | `data.groupName` | `groupName` | 是 | - | `src/views/activity/resolve/resolveGroupEdit.vue#L306` |
| `activitySet__resolveGroupEdit__c002__voteGroupDetail` | `data.tagName` | `tagName` | 是 | - | `src/views/activity/resolve/resolveGroupEdit.vue#L306` |
| `activitySet__resolveGroupEdit__c002__voteGroupDetail` | `data.voteStyle` | `voteStyle` | 是 | - | `src/views/activity/resolve/resolveGroupEdit.vue#L307` |
| `activitySet__resolveGroupEdit__c002__voteGroupDetail` | `data.watermarkText` | `watermarkText` | 是 | - | `src/views/activity/resolve/resolveGroupEdit.vue#L308` |
| `activitySet__resolveGroupEdit__c002__voteGroupDetail` | `data.voteLimit` | `voteLimit` | 是 | - | `src/views/activity/resolve/resolveGroupEdit.vue#L309` |
| `activitySet__resolveGroupEdit__c002__voteGroupDetail` | `data.passLimitMin` | `passLimitMin` | 是 | - | `src/views/activity/resolve/resolveGroupEdit.vue#L310` |
| `activitySet__resolveGroupEdit__c002__voteGroupDetail` | `data.passLimitMax` | `passLimitMax` | 是 | - | `src/views/activity/resolve/resolveGroupEdit.vue#L311` |
| `activitySet__resolveGroupEdit__c002__voteGroupDetail` | `data.handSigned` | `handSigned` | 是 | - | `src/views/activity/resolve/resolveGroupEdit.vue#L312` |
| `activitySet__resolveGroupEdit__c002__voteGroupDetail` | `data.noAbstain` | `noAbstain` | 是 | - | `src/views/activity/resolve/resolveGroupEdit.vue#L313` |
| `activitySet__resolveGroupEdit__c002__voteGroupDetail` | `data.needVoteNote` | `needVoteNote` | 是 | - | `src/views/activity/resolve/resolveGroupEdit.vue#L314` |
| `activitySet__resolveGroupEdit__c002__voteGroupDetail` | `data.orgId` | `orgId` | 是 | - | `src/views/activity/resolve/resolveGroupEdit.vue#L315` |
| `activitySet__resolveGroupEdit__c002__voteGroupDetail` | `data.startTime` | `startTime` | 是 | - | `src/views/activity/resolve/resolveGroupEdit.vue#L317` |
| `activitySet__resolveGroupEdit__c002__voteGroupDetail` | `data.endTime` | `endTime` | 是 | - | `src/views/activity/resolve/resolveGroupEdit.vue#L318` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
  - `comp__components__util__fixedBottomBtn`（`src/components/util/fixedBottomBtn.vue`，确定性：`confirmed`）
- **调用全局抽屉**：`toMember` -> `comp__components__xhyDrawer__memberDrawer`
- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/activity/resolve/resolveGroupEdit.vue#L378`）

## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/vote/addGroup`：新建模式下点击「保 存」调用 `addVoteGroup` 新增表决分组。（`src/views/activity/resolve/resolveGroupEdit.vue#L368-L371`, `src/api/resolve.js#L235-L237`）
- **[api_mutation]** `POST /admin/vote/updateGroup`：编辑模式下点击「保 存」调用 `updateGroup` 更新表决分组配置。（`src/views/activity/resolve/resolveGroupEdit.vue#L368-L371`, `src/api/resolve.js#L231-L233`）
- **[api_mutation]** `POST /admin/task/noticeSingle`：在未完成 Tab 中向单个执行主体的代表人/联络人/执行人发送消息通知。（`src/views/notice/task/components/TaskMemberTable.vue#L259-L266`）
- **[api_mutation]** `POST /admin/task/noticeBatch`：在未完成 Tab 中批量向勾选的执行主体发送消息通知。（`src/views/notice/task/components/TaskMemberTable.vue#L289-L300`）
- **[shared_component_open]** `comp__components__xhyDrawer__memberDrawer`：点击可跳转的执行主体名称时通过 `drawerOpen({ type: 'toMember' })` 唤起全局会员详情抽屉。（`src/views/notice/task/components/TaskMemberTable.vue#L91`, `src/views/notice/task/components/TaskMemberTable.vue#L336-L339`）
- **[route_navigation]** `$router.go(-1)`：分组保存成功或点击「返 回」时关闭当前页签并回退历史栈。（`src/views/activity/resolve/resolveGroupEdit.vue#L371`, `src/views/activity/resolve/resolveGroupEdit.vue#L376-L379`）

- **边界/异常**：编辑态分组未按组织架构限定投票人（服务端 `taskId` 为 0 或空） → `loadDetail()` 在 `finally` 中置 `detailLoaded = true` 关闭「正在加载任务信息...」提示，且因 `v-if="form.id && taskId"` 为假不渲染 `TaskMemberTable`。（`src/views/activity/resolve/resolveGroupEdit.vue#L172`, `src/views/activity/resolve/resolveGroupEdit.vue#L190-L198`, `src/views/activity/resolve/resolveGroupEdit.vue#L323-L326`）
- **边界/异常**：保存时分组名为「其他」、人数限制为负或赞成数区间非正整数/最少大于最多 → 前端逐项拦截并弹出对应 warning 提示，不提交保存请求。（`src/views/activity/resolve/resolveGroupEdit.vue#L329-L343`）
- **边界/异常**：编辑态下在「单次表决」与「批量表决」间切换 → `watch` 监听 `form.voteStyle`，切换为非 `2` 时自动清空 `passLimitMin` 与 `passLimitMax`，防止隐藏的旧值随保存请求提交。（`src/views/activity/resolve/resolveGroupEdit.vue#L261-L267`, `src/views/activity/resolve/resolveGroupEdit.vue#L351-L353`）
- **边界/异常**：本页挂载 `TaskMemberTable` 时未传递 `sourceBizType` 属性 → `sourceBizType` 默认为空字符串，运行时固定走 `taskExecutorList` 分支而非 `activityVoteExecutorList`（后者仅在其他父组件传入 `sourceBizType='activityVote'` 时触发）。（`src/views/activity/resolve/resolveGroupEdit.vue#L179-L185`, `src/views/notice/task/components/TaskMemberTable.vue#L157-L160`, `src/views/notice/task/components/TaskMemberTable.vue#L216-L231`）

## 八、待核实项与不确定性

- 无显式不确定项。
