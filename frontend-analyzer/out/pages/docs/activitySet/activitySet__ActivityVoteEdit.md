# `/activitySet/ActivityVoteEdit` — 活动管理 > 发起表决任务

- **`pageId`**：`activitySet__ActivityVoteEdit` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/activityVote/activityVoteEdit.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1845-L1853`

## 一、页面概览

该页面是「活动管理 / 发起表决任务」表单页（`/activitySet/ActivityVoteEdit`），静态配置在左侧菜单中隐藏，通常由活动表决列表页携带 `query.id` 跳转进入，路由守卫仅要求已登录。首屏拉取该活动可选的表决分组（`GET /admin/activityVote/groupOptions`），选择分组后自动带出分组名称、起止时间及表决开关配置（`GET /admin/vote/groupDetail`）；点击固定底栏组件 `comp__components__util__fixedBottomBtn` 内的「保 存」按钮完成表单与时间合法性校验后提交发起（`POST /admin/activityVote/launch`）并返回上一页。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 发起表决任务」（`/activitySet/ActivityVoteEdit`），左侧菜单默认隐藏，通常从 `/activitySet/ActivityVote` 点击「发起表决任务」携带活动 `query.id` 进入。
- **URL 参数**：`query.id`：目标活动 ID（必填），若缺失则弹出「缺少活动参数」提示并中止加载表决分组列表。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/ActivityVoteEdit`） · 静态隐藏：`True`
- 静态路由设置 `meta.hidden = true`，左侧菜单默认不展示；`getAddRoute` 也会按后端 `res.path` 匹配 `/activitySet/ActivityVoteEdit` 计算显隐。
- 无 `permission.js` 硬编码隐藏覆盖，无菜单级 `adminPerm` 限制。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前要求管理员处于已登录态，未登录会跳转至 `/login`。
- 未配置 `meta.adminPerm` 级别拦截及 `proRouter` 裁剪门禁；路由守卫不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问。

### 2.3 页内控件门控（`uiElementGuards`）
- 「任务类型」（固定为「议事表决」）与「执行对象」（固定为「会员大会（当前活动已报名参会代表）」）为只读禁用输入框，不允许修改。
- 当可选表决分组为空（`!groupOptions.length`）时，在下拉框旁显示「暂无可选表决分组」提示文案。
- 底部保存按钮承载于共享组件 `fixed-bottom-btn`，并绑定 `v-prevent-re-click` 与 `:loading="saving"` 防止重复提交。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 3 个后端接口均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份，并由 Axios 自动注入公共参数与 MD5 签名。

## 三、首屏初始化序列

1. **[created]** 条件：仅在 `this.$route.query.id` 存在时（否则提示「缺少活动参数」并中止） → 读取 `activityId` 后执行 `loadGroupOptions()`，调用 `activityVoteGroupOptions({ activityId })` 拉取后端已过滤的可选表决分组列表。（覆盖 `callId`: activitySet__ActivityVoteEdit__c001__activityVoteGroupOptions）；结果：将返回的数组写入 `groupOptions` 供「表决分组」下拉选择（若无可选分组则展示提示）；同时底部渲染固定操作栏 `fixed-bottom-btn`。 （证据：`src/views/activity/activityVote/activityVoteEdit.vue#L10-L23`, `src/views/activity/activityVote/activityVoteEdit.vue#L85-L89`, `src/views/activity/activityVote/activityVoteEdit.vue#L129-L153`）

## 四、用户核心交互流

### 选择表决分组并回填分组默认配置（`select_vote_group_and_prefill`）
- **触发入口**：`表决分组下拉选择框（请选择表决分组）` / `@change="onGroupChange"`（`src/views/activity/activityVote/activityVoteEdit.vue#L10-L21`）
- **前置条件**：已加载可选表决分组列表 `groupOptions` 且选择了非空 `groupId`。
  1. 条件：仅在 `this.form.title` 为空时 → 从 `groupOptions` 中查找所选分组名称并默认填充至 `form.title`。 → 结果：任务名称自动预填为分组名称（用户后续可修改，上限 100 字）。 （`src/views/activity/activityVote/activityVoteEdit.vue#L159-L163`）
  2. 条件：仅在 `groupId` 非空时（否则提前 `return`） → 调用 `voteGroupDetail({ shId, groupId })` 拉取该表决分组当前配置详情。（`callId`: activitySet__ActivityVoteEdit__c002__voteGroupDetail） → 结果：成功时将分组的 `startTime`、`endTime` 以及布尔/数字兼容的 `handSigned`、`noAbstain`、`needVoteNote` 三个表决开关同步回填到表单中。 （`src/views/activity/activityVote/activityVoteEdit.vue#L164-L182`）

### 校验表单并保存发起活动表决任务（`save_and_launch_activity_vote`）
- **触发入口**：`保 存` / `@click="save"`（`src/views/activity/activityVote/activityVoteEdit.vue#L85-L89`）
- **前置条件**：表单必填校验通过：`groupId`（表决分组）、`title`（任务名称）、`endTime`（结束时间）均不能为空。；时间区间校验通过：若填写开始时间则须满足 `startTime < endTime`，且 `endTime` 必须晚于当前时间。
  1. 条件：点击固定底栏 `fixed-bottom-btn` 中的「保 存」按钮后 → 先执行 `this.$refs.form.validate()` 校验必填项，再将起止时间转为时间戳校验 `start < end` 与 `end > Date.now()`。 → 结果：任一校验不通过时弹出对应 warning 提示并中止提交。 （`src/views/activity/activityVote/activityVoteEdit.vue#L121-L125`, `src/views/activity/activityVote/activityVoteEdit.vue#L185-L198`）
  2. 条件：表单与时间校验全部通过时 → 置 `saving = true`，调用 `launchActivityVote({ activityId, ...this.form })` 发起表决任务。（`callId`: activitySet__ActivityVoteEdit__c003__launchActivityVote） → 结果：按返回 `attendeeCount`、`noticeSkipped`、`noticeSent` 展示对应成功或通知失败警告文案，随后调用 `this.$router.back()` 返回上一页并在 `finally` 中复位 `saving = false`。 （`src/views/activity/activityVote/activityVoteEdit.vue#L199-L224`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__ActivityVoteEdit__c001__activityVoteGroupOptions` | loadGroupOptions | `GET /admin/activityVote/groupOptions` | `22fe158a9c7eadd95083b9d4fb40ab43552e8dd24745934952c5d600e99793e0` | - | `src/views/activity/activityVote/activityVoteEdit.vue#L142` |
| `activitySet__ActivityVoteEdit__c002__voteGroupDetail` | 请选择表决分组 | `GET /admin/vote/groupDetail` | `0d36c9727215b110db9ec5cdda9195767c32a613d05a10c6addbdfc96b697308` | if (!groupId) return | `src/views/activity/activityVote/activityVoteEdit.vue#L166` |
| `activitySet__ActivityVoteEdit__c003__launchActivityVote` | 保 存 | `POST /admin/activityVote/launch` | `3487a6d7b1d390e2b6395bbc4fa7105638d9ce7776d5aeaa0155a6269a6bc3a0` | if (start && end && start >= end) { this.$message.warning('结束时间需晚于开始时间') return } ; if (end && end <= Date.now()) { this.$message.warning('结束时间必须晚于当前时间') return } | `src/views/activity/activityVote/activityVoteEdit.vue#L201` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__ActivityVoteEdit__c002__voteGroupDetail` | `data.startTime` | `startTime` | 是 | - | `src/views/activity/activityVote/activityVoteEdit.vue#L172` |
| `activitySet__ActivityVoteEdit__c002__voteGroupDetail` | `data.endTime` | `endTime` | 是 | - | `src/views/activity/activityVote/activityVoteEdit.vue#L173` |
| `activitySet__ActivityVoteEdit__c002__voteGroupDetail` | `data.handSigned` | `handSigned` | 是 | - | `src/views/activity/activityVote/activityVoteEdit.vue#L175` |
| `activitySet__ActivityVoteEdit__c002__voteGroupDetail` | `data.noAbstain` | `noAbstain` | 是 | - | `src/views/activity/activityVote/activityVoteEdit.vue#L176` |
| `activitySet__ActivityVoteEdit__c002__voteGroupDetail` | `data.needVoteNote` | `needVoteNote` | 是 | - | `src/views/activity/activityVote/activityVoteEdit.vue#L177` |
| `activitySet__ActivityVoteEdit__c003__launchActivityVote` | `data.attendeeCount` | `attendeeCount` | 是 | - | `src/views/activity/activityVote/activityVoteEdit.vue#L207` |
| `activitySet__ActivityVoteEdit__c003__launchActivityVote` | `data.noticeSkipped` | `noticeSkipped` | 是 | - | `src/views/activity/activityVote/activityVoteEdit.vue#L208` |
| `activitySet__ActivityVoteEdit__c003__launchActivityVote` | `data.noticeSent` | `noticeSent` | 是 | - | `src/views/activity/activityVote/activityVoteEdit.vue#L211` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__util__fixedBottomBtn`（`src/components/util/fixedBottomBtn.vue`，确定性：`confirmed`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__util__fixedBottomBtn`：挂载共享固定底栏组件 `fixed-bottom-btn` 承载底部「保 存」主操作按钮。（`src/views/activity/activityVote/activityVoteEdit.vue#L85-L89`）
- **[api_mutation]** `POST /admin/activityVote/launch`：提交发起活动表决任务，同步分组配置并由后端生成已报名参会代表快照及（可选）发送站内信/微信通知。（`src/views/activity/activityVote/activityVoteEdit.vue#L201`）
- **[route_navigation]** `router.back`：发起表决任务成功后调用 `this.$router.back()` 返回上一页（通常为活动表决列表）。（`src/views/activity/activityVote/activityVoteEdit.vue#L217`）

- **边界/异常**：路由缺少 `query.id` → `created` 钩子弹出「缺少活动参数」warning 并直接返回，不请求表决分组列表。（`src/views/activity/activityVote/activityVoteEdit.vue#L130-L134`）
- **边界/异常**：结束时间不晚于开始时间，或结束时间不晚于当前时间 → 前端分别弹出「结束时间需晚于开始时间」或「结束时间必须晚于当前时间」warning 并阻断提交，防止生成立即结束的表决任务。（`src/views/activity/activityVote/activityVoteEdit.vue#L188-L198`）
- **边界/异常**：任务落库成功但取消勾选通知或通知发送失败 → `noticeSkipped` 为真时提示已发起但未发通知，可在任务详情补发；`noticeSent === false` 时弹出 warning 提示通知发送失败但仍视为发起成功并执行 `this.$router.back()`。（`src/views/activity/activityVote/activityVoteEdit.vue#L208-L217`）
- **边界/异常**：`loadGroupOptions`、`voteGroupDetail` 或 `launchActivityVote` 业务报错或网络异常 → `res.errno !== 0` 时弹出 `res.errmsg` 警告；catch 到异常时分别弹出「获取可选表决分组失败」「获取表决分组配置失败」或「发起表决任务失败」。（`src/views/activity/activityVote/activityVoteEdit.vue#L143-L152`, `src/views/activity/activityVote/activityVoteEdit.vue#L167-L181`, `src/views/activity/activityVote/activityVoteEdit.vue#L202-L221`）

## 八、待核实项与不确定性

- 无显式不确定项。
