# `/activitySet/resolveRes` — 活动管理 > 表决统计

- **`pageId`**：`activitySet__resolveRes` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/activity/resolve/resolveRes.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2295-L2302`

## 一、页面概览

该页面为「活动管理 / 表决统计」详情、加票、监票签名、结果提交与 PDF 打印页（`/activitySet/resolveRes`），左侧菜单显隐由后端 `res.path` 控制，路由直达仅要求登录态且无超管级别拦截。首屏校验 `query.id` 后并行拉取表决统计（`GET /admin/vote/statVote`，含递归拉取 COS 正文 `.txt`）和协会全局配置（`GET /admin/chamberConfig/globalConfig`），支持具备 `resolveRes.addVote` 权限的管理员调整加票（`POST /admin/vote/incrTicket`）、调用手写签名组件 `comp__components__xhyForm__handSign` 上传 COS 并保存监票员签名（`POST /admin/vote/{*}/supervisorSign`）、提交或提交并公布最终表决结论（`POST /admin/vote/{*}/submitResult`、`POST /admin/vote/{*}/deploy`）、跳转已表决详情列表（`/activitySet/resolveResList`）及导出 PDF 报告。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 表决统计」（`/activitySet/resolveRes`），通常由表决列表或终评表决页携带 `id`、`title`、`status`、`deployStatus`（及可选 `fromFinalCommentVote`）跳转进入。
- **URL 参数**：`id`（query，必填）：表决 ID；缺失时 `created()` 直接返回不加载数据。；`title`（query）：表决标题，用于页面主标题与 PDF 文件名。；`status`（query）：表决状态（`0` 未发送、`1` 未表决、`2` 已通过、`-1` 未通过）；当 `status * 1 === 2 || status * 1 === -1` 时置 `disabled = true` 锁定结果单选框。；`deployStatus`（query）：是否已公布标志（转为数字，真值时隐藏公布按钮）。；`fromFinalCommentVote`（query，可选）：等于 `'1'` 或 `1` 时标识来自终评表决入口，隐藏「公布 / 提交并公布」按钮（只提交不公布）。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/resolveRes`） · 静态隐藏：`False`
- 静态路由未设置 `meta.hidden`，由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/activitySet/resolveRes` 动态决定左侧菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接通过 URL 访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 「剩余可加票」提示文案仅在 `v-if="openShowNote && !isPrintfIng && maxIncrCount > 0"` 时展示。
- 「加票」按钮受 `v-if="openShowNote"`、`v-show="!isPrintfIng"`、按钮权限 `v-perm="'resolveRes.addVote'"` 与禁用条件 `:disabled="!(status*1 === 0 || status*1 === 1)"` 控制；赞成/反对/弃权 3 个加票输入框均受 `v-if="openShowNote"`、`v-show="!isPrintfIng"`、`v-perm="'resolveRes.addVote'"` 与 `:disabled="incrDisabled"` 控制。
- 「查看详情」按钮仅在 `v-if="openShowNote && !isPrintfIng"` 时显示。
- 最终表决结果文字区按 `!disabled`（待定）/ `status*1 === 2`（通过）/ `status*1 === -1`（不通过）渲染，底部 `el-radio-group`（`2` 通过 / `-1` 不通过）受 `:disabled="disabled"` 锁定。
- 「监票员签名」区块受 `v-if="supervisorSignPic || !isPrintfIng"` 控制：已有签名图时展示 `<img>`；否则在非打印态根据 `supervisorSignSaved` 显示「签名已保存，请刷新页面查看。」或签名按钮（`:disabled="!statsLoaded"`，文案按 `pendingSignPic` 切换「重试保存签名」/「监票员签名」）。
- 底部按钮区：「公布 / 提交并公布」仅在 `v-if="!deployStatus && !fromFinalCommentVote"` 时显示；「提 交」仅在 `v-if="!disabled"` 时显示，否则显示「打 印」按钮。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：6 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页已解析的 6 个后端接口路由均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。另有一处使用原生 `axios.get(content)` 拉取 COS/CDN 动态正文链接，不经过业务 API 路由鉴权。

## 三、首屏初始化序列

1. **[created]** 条件：仅在 `this.$route.query.id` 存在时执行（`if (!id) return`） → 解析路由参数 `id`、`title`、`status`、`deployStatus`、`fromFinalCommentVote` 并计算 `disabled` 后，调用 `getOpenShowNote()` 请求 `globalConfig({ shId })`。（覆盖 `callId`: activitySet__resolveRes__c001__globalConfig）；结果：根据 `res?.data?.showVoteAnswer` 设置 `openShowNote`，控制是否展示加票能力与「查看详情」按钮。 （证据：`src/views/activity/resolve/resolveRes.vue#L186-L200`, `src/views/activity/resolve/resolveRes.vue#L234-L238`）
2. **[created]** 条件：仅在 `this.$route.query.id` 存在时执行 → 并行调用 `getResolveResRequest()` 请求 `getResolveRes({ shId, voteId: this.id })` 获取投票统计、加票记录、监票员签名图与表决正文地址。（覆盖 `callId`: activitySet__resolveRes__c002__getResolveRes）；结果：当 `res.errno === 0` 时更新 `createTime`、`supervisorSignPic`、`statsLoaded = true`、各项票数与 `incr`/`backendIncr`，并触发 `loadResolveContent(res.content || '')`；抛异常时弹出错误提示。 （证据：`src/views/activity/resolve/resolveRes.vue#L198`, `src/views/activity/resolve/resolveRes.vue#L241-L272`）
3. **[created]** 条件：在 `getResolveResRequest()` 成功后进入 `loadResolveContent(content)`，仅当 `isFullInputTxtFile(content)` 成立时发起外部文本拉取循环 → 设置 15 秒总超时截止时间与竞态 `contentRequestId`，通过 `axios.get(content, { responseType: 'text', timeout })` 迭代下载 COS/CDN 存储的 `.txt` 富文本正文并经 `replaceCDN` 解析嵌套链接。（覆盖 `callId`: activitySet__resolveRes__c003__direct）；结果：成功时将最终 HTML 正文渲染至 `v-html="content"`；超时、内容为空或请求失败时清空正文并展示 `contentError`（「正文加载失败或超时，请刷新后重试」）。 （证据：`src/views/activity/resolve/resolveRes.vue#L267`, `src/views/activity/resolve/resolveRes.vue#L274-L298`）

## 四、用户核心交互流

### 开启并提交赞成/反对/弃权加票（`adjust_vote_increment`）
- **触发入口**：`加票 -> 赞成/反对/弃权加票输入框失焦` / `@click="incrDisabled =!incrDisabled" / @input="validateIncrInput" / @blur="updateIncr"`（`src/views/activity/resolve/resolveRes.vue#L16`, `src/views/activity/resolve/resolveRes.vue#L25-L44`）
- **前置条件**：协会开启 `openShowNote`（`showVoteAnswer`），当前账号具备 `resolveRes.addVote` 权限，且非打印态。；「加票」按钮仅在表决未确认（`status*1 === 0 || status*1 === 1`）时可用，点击后切换 `incrDisabled` 解锁输入框。
  1. 条件：在任一加票输入框输入并触发 `@blur="updateIncr"` 时 → 先执行 `validateIncrInput()` 将三项加票值规整为非负整数，再调用 `incrTicket` 提交 `dropTicketIncr`、`passTicketIncr`、`rejectTicketIncr`、`shId` 与 `voteId`。（`callId`: activitySet__resolveRes__c008__incrTicket） → 结果：成功时刷新赞成/反对/弃权票数、`realCount`、`totalCount` 与 `backendIncr`；若 `res.errno !== 0` 则弹出警告并重新请求 `getResolveResRequest()` 回滚统计数据。 （`src/views/activity/resolve/resolveRes.vue#L474-L510`）
  2. 条件：仅在 `incrTicket` 返回 `res.errno !== 0` 时 → 重新调用 `getResolveResRequest()` 拉取后端最新票数以回滚页面展示。（`callId`: activitySet__resolveRes__c002__getResolveRes） → 结果：页面票数与加票输入框恢复与服务端一致。 （`src/views/activity/resolve/resolveRes.vue#L493-L496`）

### 监票员手写签名、上传 COS 并保存（`supervisor_hand_signature`）
- **触发入口**：`监票员签名 / 重试保存签名 -> 手写签字板保存` / `@click="openSupervisorSign" / @save="handleSupervisorSign"`（`src/views/activity/resolve/resolveRes.vue#L100-L102`, `src/views/activity/resolve/resolveRes.vue#L118`）
- **前置条件**：`statsLoaded` 为 `true`，且当前未处于保存中（`!signSaving`）也尚未保存签名（`!supervisorSignSaved`）。；手写画布必须存在非纯白笔迹像素，且需通过「监票员签名保存后不可修改，确定保存吗？」二次确认。
  1. 条件：点击「监票员签名」且尚无待重试图片 `pendingSignPic` 时 → 将 `signVisible` 置为 `true` 打开共享手写签名组件 `<hand-sign>`（若已有 `pendingSignPic` 则直接进入重试保存步骤）。 → 结果：弹出手写签名画板供监票员签字。 （`src/views/activity/resolve/resolveRes.vue#L118`, `src/views/activity/resolve/resolveRes.vue#L300-L304`）
  2. 条件：`handleSupervisorSign(base64)` 通过笔迹非空像素检测并经用户 `$confirm` 确认后 → 若有新 `base64`，将其转换为 `image/png` 文件经 `cosUploadFileObj` 上传 COS 暂存至 `pendingSignPic`；随后调用 `saveSupervisorSign({ supervisorSignPic: this.pendingSignPic }, this.id)` 持久化签名。（`callId`: activitySet__resolveRes__c004__saveSupervisorSign） → 结果：保存成功时置 `supervisorSignSaved = true`、清空 `pendingSignPic`、提示「监票员签名已保存」；若后端保存失败但 COS 已上传成功，则保留 `pendingSignPic` 供按钮切换为「重试保存签名」。 （`src/views/activity/resolve/resolveRes.vue#L306-L354`）
  3. 条件：仅在 `saveSupervisorSign` 返回 `res.errno === 0` 时 → 重新调用 `await this.getResolveResRequest()` 刷新签名图片地址与统计数据。（`callId`: activitySet__resolveRes__c002__getResolveRes） → 结果：页面展示持久化后的监票员签名图片。 （`src/views/activity/resolve/resolveRes.vue#L347`）

### 仅提交最终表决结果（不公布）（`submit_resolve_result_only`）
- **触发入口**：`提 交` / `@click="submitResolve"`（`src/views/activity/resolve/resolveRes.vue#L114`）
- **前置条件**：`!disabled`（表决尚未提交确认），并已在单选框选定 `status`（`2` 通过 / `-1` 不通过）。；需通过 `$confirm` 二次确认「提交后不可修改」。
  1. 条件：用户确认提交后 → 调用 `submitResult({ status }, id)` 提交最终表决结果。（`callId`: activitySet__resolveRes__c005__submitResult） → 结果：按返回码弹出成功或警告提示；成功时延迟 800ms 调用 `returnBack()` 关闭页签并返回上一页。 （`src/views/activity/resolve/resolveRes.vue#L357-L370`）

### 提交并公布（或直接公布）表决结果（`submit_and_deploy_resolve_result`）
- **触发入口**：`公布 / 提交并公布` / `@click="submitDeploy"`（`src/views/activity/resolve/resolveRes.vue#L110-L112`）
- **前置条件**：`!deployStatus && !fromFinalCommentVote`（尚未公布且非终评表决入口）。；需通过 `$confirm` 二次确认公布操作将向参与表决的用户发送结果通知。
  1. 条件：用户确认后（无论当前 `disabled` 是否为 `true`，代码均先调用 `submitResult`） → 调用 `submitResult({ status }, id)` 提交当前表决结果。（`callId`: activitySet__resolveRes__c006__submitResult） → 结果：若 `res.errno !== 0` 则弹出警告并中止后续公布流程。 （`src/views/activity/resolve/resolveRes.vue#L373-L387`）
  2. 条件：仅在 `submitResult` 返回 `res.errno === 0` 后 → 调用 `resolveDeploy(id)` 正式公布表决结果并触发用户通知。（`callId`: activitySet__resolveRes__c007__resolveDeploy） → 结果：失败时弹出警告；成功时弹出 `resDeploy.errmsg` 并延迟 800ms 调用 `returnBack()` 返回上一页。 （`src/views/activity/resolve/resolveRes.vue#L389-L397`）

### 跳转查看已表决人员明细列表（`view_resolve_voter_details`）
- **触发入口**：`查看详情` / `@click="goResolveResList"`（`src/views/activity/resolve/resolveRes.vue#L51`）
- **前置条件**：`openShowNote && !isPrintfIng`。
  1. 条件：点击「查看详情」按钮时 → 调用 `this.$router.push` 跳转至 `/activitySet/resolveResList`，传入 `id`、`title`、`status`。 → 结果：进入该表决的投票人明细列表页。 （`src/views/activity/resolve/resolveRes.vue#L400-L409`）

### 打印导出表决统计 PDF 报告（`export_resolve_report_pdf`）
- **触发入口**：`打 印` / `@click="getReport"`（`src/views/activity/resolve/resolveRes.vue#L115`）
- **前置条件**：`disabled` 为 `true`（表决结果已提交），且未处于打印中（`!isPrintfIng`）。；统计与正文均已加载成功（`statsLoaded && !contentLoading && !contentError`），且若已保存签名则签名图已加载（`!(supervisorSignSaved && !supervisorSignPic)`）。
  1. 条件：校验就绪条件通过后 → 将 `isPrintfIng` 置为 `true` 隐藏加票与操作按钮并开启全屏 loading，校验 `$refs.pdfBox` 内全部 `<img>` 加载完成且支持 `crossOrigin='anonymous'`（15 秒超时保护），随后调用 `htmlPdf.getPdf(`${this.title}(表决统计)`, element)` 导出 PDF。 → 结果：浏览器下载表决统计 PDF；在 `finally` 中关闭 loading 并复位 `isPrintfIng = false`。 （`src/views/activity/resolve/resolveRes.vue#L411-L471`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__resolveRes__c001__globalConfig` | getOpenShowNote | `GET /admin/chamberConfig/globalConfig` | `c74ce41a7914b00ea3ed122f9cda336b7918befc211c639d58d2204ac9f20fd0` | - | `src/views/activity/resolve/resolveRes.vue#L235` |
| `activitySet__resolveRes__c002__getResolveRes` | getResolveResRequest | `GET /admin/vote/statVote` | `e582785bc7c7b347141d2e6451375ef013defc6de0f38de1ab57f170cd7f7c45` | - | `src/views/activity/resolve/resolveRes.vue#L243-L246` |
| `activitySet__resolveRes__c003__direct` | loadResolveContent | `GET content` | `UNRESOLVED_DYNAMIC_URL` | - | `src/views/activity/resolve/resolveRes.vue#L283` |
| `activitySet__resolveRes__c004__saveSupervisorSign` | handleSupervisorSign | `POST /admin/vote/{*}/supervisorSign` | `8696f7eee4cb55e7052b1849318905931e6481fc764a4a740d32b48af4e04be5` | if (this.signSaving \|\| this.supervisorSignSaved) return; | `src/views/activity/resolve/resolveRes.vue#L342` |
| `activitySet__resolveRes__c005__submitResult` | 提 交 | `POST /admin/vote/{*}/submitResult` | `86f21905fd00e91abae16c1ff7346607f266a8d50db8f064021faa51d5705f49` | - | `src/views/activity/resolve/resolveRes.vue#L363` |
| `activitySet__resolveRes__c006__submitResult` | {{ disabled ? '公布' : '提交并公布' }} | `POST /admin/vote/{*}/submitResult` | `86f21905fd00e91abae16c1ff7346607f266a8d50db8f064021faa51d5705f49` | - | `src/views/activity/resolve/resolveRes.vue#L386` |
| `activitySet__resolveRes__c007__resolveDeploy` | {{ disabled ? '公布' : '提交并公布' }} | `POST /admin/vote/{*}/deploy` | `5a5cb26713c707556d0cbb153376461c5874aa44658d4ee3382bc1426c8f9277` | if (res.errno !== 0) return this.$message.warning(res.errmsg); | `src/views/activity/resolve/resolveRes.vue#L389` |
| `activitySet__resolveRes__c008__incrTicket` | updateIncr | `POST /admin/vote/incrTicket` | `d27f07f1c5907e6997bf57536957718580b5d9aa02b3a1245c032af1048b70b2` | - | `src/views/activity/resolve/resolveRes.vue#L492` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__resolveRes__c001__globalConfig` | `data.showVoteAnswer` | `showVoteAnswer` | 是 | - | `src/views/activity/resolve/resolveRes.vue#L236` |
| `activitySet__resolveRes__c002__getResolveRes` | `data.createTime` | `createTime` | 是 | - | `src/views/activity/resolve/resolveRes.vue#L249` |
| `activitySet__resolveRes__c002__getResolveRes` | `data.supervisorSignPic` | `supervisorSignPic` | 是 | - | `src/views/activity/resolve/resolveRes.vue#L250` |
| `activitySet__resolveRes__c002__getResolveRes` | `data.dropCount` | `dropCount` | 是 | - | `src/views/activity/resolve/resolveRes.vue#L253` |
| `activitySet__resolveRes__c002__getResolveRes` | `data.passCount` | `passCount` | 是 | - | `src/views/activity/resolve/resolveRes.vue#L254` |
| `activitySet__resolveRes__c002__getResolveRes` | `data.rejectCount` | `rejectCount` | 是 | - | `src/views/activity/resolve/resolveRes.vue#L255` |
| `activitySet__resolveRes__c002__getResolveRes` | `data.realCount` | `realCount` | 是 | - | `src/views/activity/resolve/resolveRes.vue#L256` |
| `activitySet__resolveRes__c002__getResolveRes` | `data.totalCount` | `totalCount` | 是 | - | `src/views/activity/resolve/resolveRes.vue#L257` |
| `activitySet__resolveRes__c002__getResolveRes` | `data.dropTicketIncr` | `dropTicketIncr` | 是 | - | `src/views/activity/resolve/resolveRes.vue#L259` |
| `activitySet__resolveRes__c002__getResolveRes` | `data.passTicketIncr` | `passTicketIncr` | 是 | - | `src/views/activity/resolve/resolveRes.vue#L260` |
| `activitySet__resolveRes__c002__getResolveRes` | `data.rejectTicketIncr` | `rejectTicketIncr` | 是 | - | `src/views/activity/resolve/resolveRes.vue#L261` |
| `activitySet__resolveRes__c002__getResolveRes` | `data.dropTicketIncr` | `dropTicketIncr` | 是 | - | `src/views/activity/resolve/resolveRes.vue#L264` |
| `activitySet__resolveRes__c002__getResolveRes` | `data.passTicketIncr` | `passTicketIncr` | 是 | - | `src/views/activity/resolve/resolveRes.vue#L265` |
| `activitySet__resolveRes__c002__getResolveRes` | `data.rejectTicketIncr` | `rejectTicketIncr` | 是 | - | `src/views/activity/resolve/resolveRes.vue#L266` |
| `activitySet__resolveRes__c002__getResolveRes` | `data.content` | `content` | 是 | - | `src/views/activity/resolve/resolveRes.vue#L267` |
| `activitySet__resolveRes__c008__incrTicket` | `data.dropCount` | `dropCount` | 是 | - | `src/views/activity/resolve/resolveRes.vue#L498` |
| `activitySet__resolveRes__c008__incrTicket` | `data.passCount` | `passCount` | 是 | - | `src/views/activity/resolve/resolveRes.vue#L499` |
| `activitySet__resolveRes__c008__incrTicket` | `data.rejectCount` | `rejectCount` | 是 | - | `src/views/activity/resolve/resolveRes.vue#L500` |
| `activitySet__resolveRes__c008__incrTicket` | `data.realCount` | `realCount` | 是 | - | `src/views/activity/resolve/resolveRes.vue#L501` |
| `activitySet__resolveRes__c008__incrTicket` | `data.totalCount` | `totalCount` | 是 | - | `src/views/activity/resolve/resolveRes.vue#L502` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__handSign`（`src/components/xhyForm/handSign.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `push` → `activitySet__resolveResList`（参数：id, title, status，`src/views/activity/resolve/resolveRes.vue#L401-L408`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyForm__handSign`：点击「监票员签名」打开手写签名弹窗 `<hand-sign>` 采集签名图片。（`src/views/activity/resolve/resolveRes.vue#L118`, `src/views/activity/resolve/resolveRes.vue#L300-L304`）
- **[file_upload_cos]** `src/api/cos.js#cosUploadFileObj`：将监票员手写签名 base64 转为 PNG 并上传至腾讯云 COS（`typeName: 'form', type: 'console'`）。（`src/views/activity/resolve/resolveRes.vue#L333-L341`）
- **[api_mutation]** `POST /admin/vote/{*}/supervisorSign`：保存监票员签名图片 URL（保存后不可修改）。（`src/views/activity/resolve/resolveRes.vue#L342`）
- **[api_mutation]** `POST /admin/vote/incrTicket`：保存管理员输入的赞成/反对/弃权加票数量并重算票数。（`src/views/activity/resolve/resolveRes.vue#L492`）
- **[api_mutation]** `POST /admin/vote/{*}/submitResult`：提交最终表决结果（`2` 通过 / `-1` 不通过），提交后不可修改。（`src/views/activity/resolve/resolveRes.vue#L363`, `src/views/activity/resolve/resolveRes.vue#L386`）
- **[api_mutation]** `POST /admin/vote/{*}/deploy`：公布表决结果并通知参与表决的用户。（`src/views/activity/resolve/resolveRes.vue#L389`）
- **[route_navigation]** `activitySet__resolveResList`：点击「查看详情」跳转至 `/activitySet/resolveResList` 查看投票明细。（`src/views/activity/resolve/resolveRes.vue#L400-L409`）
- **[print_or_pdf]** `src/utils/htmlPdf.js#getPdf`：将 `$refs.pdfBox` 区域经 CORS 图片预检后导出为 PDF 文件。（`src/views/activity/resolve/resolveRes.vue#L463`）

- **边界/异常**：URL 缺少 `query.id` → `created()` 直接 `return`，不请求统计数据与全局配置，`statsLoaded` 保持 `false`，监票员签名按钮禁用且无法打印 PDF。（`src/views/activity/resolve/resolveRes.vue#L188-L189`, `src/views/activity/resolve/resolveRes.vue#L100`, `src/views/activity/resolve/resolveRes.vue#L413`）
- **边界/异常**：监票员未书写任何笔迹直接点击保存，或 COS 上传后后端保存签名失败 → 像素扫描无非白色笔迹时弹出「请先填写监票员签名」并拦截；若 COS 上传成功但 `saveSupervisorSign` 失败，保留 `pendingSignPic` 使按钮变为「重试保存签名」避免重复签字与重复上传。（`src/views/activity/resolve/resolveRes.vue#L323-L326`, `src/views/activity/resolve/resolveRes.vue#L336-L345`）
- **边界/异常**：PDF 导出时正文或签名图片跨域失败、加载损坏或超过 15 秒未就绪 → `getReport()` 中止导出并弹出具体错误提示（如图片无法用于 PDF 或超时），在 `finally` 中清理定时器与事件监听并退出打印态。（`src/views/activity/resolve/resolveRes.vue#L427-L470`）
- **边界/异常**：表决结果已提交（`disabled === true`）但未公布时点击「公布」按钮 → `submitDeploy()` 仍会先调用 `submitResult({ status }, id)`，仅在返回 `errno === 0` 后再调用 `resolveDeploy(id)`。（`src/views/activity/resolve/resolveRes.vue#L373-L390`）

## 八、待核实项与不确定性

- **[unresolved_dynamic_url]**（`refId=activitySet__resolveRes__d001`）：`loadResolveContent` 中的 `axios.get(content, { responseType: 'text', timeout })`（`activitySet__resolveRes__c003__direct`）请求的是后端 `statVote` 返回的动态正文文件 URL（符合 `isFullInputTxtFile` 的 COS/CDN 文本地址），无法在静态阶段匹配到后端业务路由。（`src/views/activity/resolve/resolveRes.vue#L280-L288`）
