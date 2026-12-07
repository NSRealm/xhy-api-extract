# `/user/depart` — 会员管理 > 退会会员

- **`pageId`**：`user__depart` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/member/memberList/depart/depart.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`, `FE-MIXIN-01`
- **源码证据**：`src/router/index.js#L1236-L1244`

## 一、页面概览

该页面为「会员管理 / 退会会员」列表页（`/user/depart`），静态路由配置 `meta.hidden: true` 且受后端 `res.path` 控制左侧菜单显隐，但路由守卫 `beforeEach` 不按 `res.path` 拦截 URL 直达，已登录管理员可直接访问。首屏加载分支机构下拉并调用 `GET /admin/departUser/list` 分页查询退会会员记录，支持按分支机构与关键词筛选、打开退会会员侧边抽屉（`comp__components__xhyDrawer__departDrawer`）、编辑退会信息与 COS 附件（`GET /admin/memberDepartApply/detail` 展示申请表并调用 `POST /admin/departUser/update` 保存）、按订单发起退会退费（`GET /admin/user/departRefund/orderList`、`POST /admin/user/departRefund`）、恢复会员（`POST /admin/user/recoverMember`）以及返回会员列表（`/user/MemberList`）。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 退会会员」（`/user/depart`），静态路由标记 `meta.hidden: true`，通常由「会员列表」等上游入口跳转进入。
- **URL 参数**：本页面未读取路由 `query` 或 `params` 参数。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/depart`） · 静态隐藏：`True`
- 静态路由已设置 `meta.hidden: true`，且在 `getAddRoute` 中按后端返回的 `res.path` 是否包含 `/user/depart` 计算左侧菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部分支机构筛选下拉仅在 `v-if="!branchIdMixin && haveBranch"`（总会视角且协会存在分支机构）时渲染，选项过滤掉 `branchType === 3` 的入驻商会。
- 列表附件列仅在 `v-if="scope.row.attachment"` 时显示下载链接，否则显示 `-`。
- 列表操作列：「编辑」按钮始终可见；「退费」按钮仅在 `v-if="scope.row.canRefund"` 时展示；「恢复会员」在 `v-if="isRecoverDisabled(scope.row)"`（即 `[2, 3, 5].includes(row.refundStatus)`，退款中或已退费）时展示禁用态文字并附 Tooltip 提示，否则仅在 `v-else-if="scope.row.userIds"` 时显示可点击的「恢复会员」按钮。
- 退会详情弹窗中，「会员名称」「会员等级」输入框固定 `:disabled="true"`；附件下载与「删除」按钮仅在 `v-if="user.attachment"` 时渲染；「申请表信息」区块与共享组件 `member-depart-apply-detail-content` 仅在 `v-if="hasApplyForm"`（`applyDetail.formId` 非空且存在字段答案）时渲染。
- 退会退费弹窗中，不可退订单（`v-if="!scope.row.canRefund"`）的单选框禁用并展示 `disabledReason` 提示；底部「确 定」按钮受 `:disabled="!departRefundUser.payId"` 与 `:loading="departRefundSubmitting"` 及 `v-prevent-re-click` 控制。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：6 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 6 个后端接口均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 执行 `getBranchList()` 基于 Vuex `branchListMixin` 构建分支机构下拉选项（前置「全部」与协会总会项，剔除 `branchType === 3`），并调用 `getDepartList()` 携带 `shId`、`page=1`、`limit=10`、`branchId=''` 拉取退会会员分页列表。（覆盖 `callId`: user__depart__c004__departList）；结果：接口返回 `errno === 0` 时为 `data.list` 计算序号 `index` 并渲染到表格 `departList`，更新已退会总数 `count`；否则弹出 warning 提示。 （证据：`src/views/member/memberList/depart/depart.vue#L247-L251`, `src/views/member/memberList/depart/depart.vue#L276-L296`, `src/views/member/memberList/depart/depart.vue#L385-L407`）

## 四、用户核心交互流

### 按分支机构与关键词筛选及分页查询退会列表（`filter_search_and_paginate_depart_list`）
- **触发入口**：`分支机构下拉 / 单位名称或姓名搜索框 / 分页器` / `@change="handleChangeBranch" / @input="_search" / @size-change="handleSizeChange" / @current-change="handleCurrentChange"`（`src/views/member/memberList/depart/depart.vue#L6-L16`, `src/views/member/memberList/depart/depart.vue#L77-L81`）
- **前置条件**：分支机构下拉仅在 `!branchIdMixin && haveBranch` 时可见。
  1. 条件：切换分支机构、输入关键词或调整分页时 → 搜索与调整每页条数时先将 `page` 重置为 1；随后调用 `getDepartList()` 携带 `shId`、`page`、`limit`、`branchId` 及非空 `keyword` 请求 `departList`。（`callId`: user__depart__c004__departList） → 结果：更新退会会员表格数据、序号与总条数 `count`。 （`src/views/member/memberList/depart/depart.vue#L297-L301`, `src/views/member/memberList/depart/depart.vue#L380-L417`）

### 打开退会会员卡片抽屉或下载退会附件（`view_depart_drawer_and_download_attachment`）
- **触发入口**：`会员名称链接 / 附件文件名链接` / `@click.stop="viewUserCard(scope.row)" / @click="downloadFileMixin({fileUrl: scope.row.attachment})"`（`src/views/member/memberList/depart/depart.vue#L32-L37`, `src/views/member/memberList/depart/depart.vue#L55-L57`）
- **前置条件**：附件下载链接仅在 `scope.row.attachment` 非空时展示。
  1. 条件：点击会员名称时 → 执行 `viewUserCard(row)`，通过全局 mixin `drawerOpen({ type: 'toDepart', idObj: { departId: row.id, row } })` 打开页面挂载的 `<depart-drawer>`。 → 结果：在侧边抽屉中展示该退会会员详细档案卡片。 （`src/views/member/memberList/depart/depart.vue#L189`, `src/views/member/memberList/depart/depart.vue#L304-L309`）
  2. 条件：点击附件文件名时 → 调用 `mixin.js` 提供的 `downloadFileMixin({ fileUrl: scope.row.attachment })` 下载或新开查看附件文件。 → 结果：触发浏览器下载或新标签页打开 COS 附件（iframe 环境下复制链接提示浏览器下载）。 （`src/views/member/memberList/depart/depart.vue#L55-L57`, `src/common/mixin.js#L365-L420`）

### 编辑退会详情、查看关联申请表并上传/保存附件（`edit_depart_record_and_attachment`）
- **触发入口**：`编辑 / 上传附件（重新上传）/ 删除 / 确 定` / `@click="update(scope.row)" / :http-request="httpRequestCos" / @click="delAttachment" / @click="submit()"`（`src/views/member/memberList/depart/depart.vue#L63`, `src/views/member/memberList/depart/depart.vue#L108-L124`, `src/views/member/memberList/depart/depart.vue#L139`）
- **前置条件**：行记录必须存在 `row.id`。；点击「确 定」保存时 `user.departTime` 为必填项。
  1. 条件：点击「编辑」且 `row.id` 存在时 → 回填 `user` 表单并打开「退会详情」弹窗（`departVis = true`）；若 `!XhyUtils.isIdEmpty(row.applyId)`，则执行 `loadApplyDetail(row)` 调用 `getMemberDepartApplyDetail` 加载退会申请表详情，并在 `hasApplyForm` 成立时通过共享组件 `member-depart-apply-detail-content` 只读展示申请表信息。（`callId`: user__depart__c005__getMemberDepartApplyDetail） → 结果：展示退会基本信息表单及关联退会申请表内容（若无 `applyId` 则弹窗宽度收窄为 `600px` 且隐藏申请表区块）。 （`src/views/member/memberList/depart/depart.vue#L83-L136`, `src/views/member/memberList/depart/depart.vue#L254-L259`, `src/views/member/memberList/depart/depart.vue#L419-L455`）
  2. 条件：在弹窗内上传或删除退会附件时 → 上传前经 `beforeUploadFileImgMixin` 校验文件格式，通过 `httpRequestCos` 调用 `cosUploadFileObj({ filePath: file, typeName: 'member', type: 'depart' })` 直传腾讯云 COS 并将返回 URL 写入 `user.attachment`；点击「删除」则清空 `user.attachment`。 → 结果：更新当前待提交表单中的附件链接，并支持点击文件名下载预览。 （`src/views/member/memberList/depart/depart.vue#L106-L125`, `src/views/member/memberList/depart/depart.vue#L479-L498`）
  3. 条件：点击弹窗「确 定」且 `departTime` 非空时 → 调用 `departUpdate` 提交 `id`、`shId`、`departTime`、`note` 与 `attachment`；成功（`errno === 0`）后重新执行 `getDepartList()` 刷新列表并关闭弹窗。（`callId`: user__depart__c006__departUpdate, user__depart__c004__departList） → 结果：保存退会时间、原因与附件材料，弹窗关闭且列表同步刷新。 （`src/views/member/memberList/depart/depart.vue#L139`, `src/views/member/memberList/depart/depart.vue#L457-L476`）

### 查询可退费订单并执行退会退费（`depart_member_refund`）
- **触发入口**：`退费 / 退费弹窗「确 定」` / `@click="openDepartRefund(scope.row)" / @click="_departRefund()"`（`src/views/member/memberList/depart/depart.vue#L64-L66`, `src/views/member/memberList/depart/depart.vue#L183`）
- **前置条件**：列表行满足 `scope.row.canRefund` 为真。；提交退费前必须选中一个 `canRefund === true` 的有效订单，并通过二次确认弹窗。
  1. 条件：点击行内「退费」按钮时 → 打开「退会退费」弹窗（`departRefundVis = true`），携带 `shId` 与 `departId: row.id` 调用 `departRefundOrderList` 拉取入会缴费订单列表，并自动预选第一条 `canRefund` 为真的订单 `payId`。（`callId`: user__depart__c002__departRefundOrderList） → 结果：弹窗展示订单缴费时间、职务、金额、状态及是否可退费说明；若无任何可退费订单则弹出 warning 提示并保持确定按钮禁用。 （`src/views/member/memberList/depart/depart.vue#L143-L186`, `src/views/member/memberList/depart/depart.vue#L325-L354`）
  2. 条件：已选中可退费订单（`departRefundUser.payId` 非空且 `order.canRefund` 为真）并确认 `$confirm` 后 → 开启 `departRefundSubmitting` 加载态，调用 `departRefund` 提交 `shId`、`departId`、`payId`；若 `errno === 0` 则刷新退会列表并关闭弹窗。（`callId`: user__depart__c003__departRefund, user__depart__c004__departList） → 结果：后端发起退会退费流程，弹窗关闭，列表更新对应记录的退费状态与恢复会员禁用态。 （`src/views/member/memberList/depart/depart.vue#L356-L378`）

### 将退会会员恢复至会员列表（`recover_departed_member`）
- **触发入口**：`恢复会员` / `@click="recoverMember(scope.row)"`（`src/views/member/memberList/depart/depart.vue#L70-L72`）
- **前置条件**：`!isRecoverDisabled(scope.row)`（`refundStatus` 不在 `[2, 3, 5]` 中）且 `scope.row.userIds` 为真值。；需通过 `$confirm` 二次确认弹窗。
  1. 条件：用户点击「恢复会员」并确认二次确认框后 → 调用 `recoverMember` 提交 `departId: row.id` 与 `shId`；若 `errno === 0` 则重新调用 `getDepartList()` 刷新退会列表。（`callId`: user__depart__c001__recoverMember, user__depart__c004__departList） → 结果：弹出操作结果提示，成功时该记录移出退会列表并恢复为在籍会员。 （`src/views/member/memberList/depart/depart.vue#L311-L323`）

### 返回会员列表页（`return_to_member_list`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/member/memberList/depart/depart.vue#L18`）
- **前置条件**：无额外限制。
  1. 条件：无条件 → 执行组件内覆写的 `returnBack()`，关闭当前页签（`$closeTagView()`）并 `this.$router.push('/user/MemberList')`。 → 结果：关闭退会会员标签页并跳转至会员列表页。 （`src/views/member/memberList/depart/depart.vue#L500-L505`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__depart__c001__recoverMember` | 恢复会员 | `POST /admin/user/recoverMember` | `30c976a41ea287a70727790cc36a4040b7c28e8056363aac576efe30184a51ce` | - | `src/views/member/memberList/depart/depart.vue#L316` |
| `user__depart__c002__departRefundOrderList` | 退费 | `GET /admin/user/departRefund/orderList` | `9a35138b543c5272062bf8278d6bc2f33ad8a76901ebdf2fe312012c9c9d3ab5` | - | `src/views/member/memberList/depart/depart.vue#L334-L337` |
| `user__depart__c003__departRefund` | 确 定 | `POST /admin/user/departRefund` | `1f0e7f5ce7843e2d346b122e367e72af834ff48a2fad6b9b41d472657a19073f` | if (!this.departRefundUser.payId) return this.$message.warning('请选择可退费订单！'); ; if (!order \|\| !order.canRefund) return this.$message.warning(order && order.disabledReason ? order... | `src/views/member/memberList/depart/depart.vue#L362-L366` |
| `user__depart__c004__departList` | getDepartList | `GET /admin/departUser/list` | `6fd188adb8da50d2e881466e30b01d826c508611e2e1532268360ffa8881baae` | - | `src/views/member/memberList/depart/depart.vue#L394` |
| `user__depart__c005__getMemberDepartApplyDetail` | 初始化/加载 | `GET /admin/memberDepartApply/detail` | `aa410a6465fa4ba5dbba26affeb44e8f33bb8962f3dbcb6e49b28c81aa9e3720` | if (!row \|\| XhyUtils.isIdEmpty(row.applyId)) return | `src/views/member/memberList/depart/depart.vue#L444` |
| `user__depart__c006__departUpdate` | 确 定 | `POST /admin/departUser/update` | `99ed8c8bd6f0e1c3a4544708e8b8eb621224c07ba42db0a5ff9cdaa3c2fcaae5` | if (!params.departTime) return this.$message.warning('请输入退会时间！') | `src/views/member/memberList/depart/depart.vue#L467` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `user__depart__c004__departList` | `data.list` | `list` | 是 | - | `src/views/member/memberList/depart/depart.vue#L397` |
| `user__depart__c004__departList` | `data.count` | `count` | 是 | - | `src/views/member/memberList/depart/depart.vue#L402` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__aboutMember__memberView__memberDepartApplyDetailContent`（`src/components/aboutMember/memberView/memberDepartApplyDetailContent.vue`，确定性：`conditional`）
- **调用全局抽屉**：`toDepart` -> `comp__components__xhyDrawer__departDrawer`
- **跨页跳转**：
  - `push` → `user__MemberList`（参数：无，`src/views/member/memberList/depart/depart.vue#L502-L504`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyDrawer__departDrawer`：点击列表中的会员名称通过 `drawerOpen({ type: 'toDepart', ... })` 打开退会会员侧边抽屉。（`src/views/member/memberList/depart/depart.vue#L189`, `src/views/member/memberList/depart/depart.vue#L304-L309`）
- **[shared_component_open]** `comp__components__aboutMember__memberView__memberDepartApplyDetailContent`：编辑退会详情且记录关联了非空退会申请表时，在弹窗内条件渲染申请表详情组件。（`src/views/member/memberList/depart/depart.vue#L129-L135`）
- **[file_upload_cos]** `src/api/cos.js#cosUploadFileObj`：退会详情弹窗内上传附件时直接上传文件至腾讯云 COS（`typeName='member'`、`type='depart'`）。（`src/views/member/memberList/depart/depart.vue#L479-L487`）
- **[api_mutation]** `POST /admin/departUser/update`：修改退会时间、退会原因及附件材料。（`src/views/member/memberList/depart/depart.vue#L467-L475`）
- **[api_mutation]** `POST /admin/user/departRefund`：对指定退会会员的入会缴费订单发起退费。（`src/views/member/memberList/depart/depart.vue#L362-L376`）
- **[api_mutation]** `POST /admin/user/recoverMember`：将退会记录恢复重新加入会员列表。（`src/views/member/memberList/depart/depart.vue#L316-L319`）
- **[route_navigation]** `user__MemberList`：点击顶部「返回」按钮关闭当前页签并跳转至 `/user/MemberList`。（`src/views/member/memberList/depart/depart.vue#L500-L505`）

- **边界/异常**：切换分支机构下拉框（`handleChangeBranch`）时当前页码大于 1 → `handleChangeBranch` 未将 `this.page` 重置为 1 即调用 `getDepartList()`，切换分会后若总条数较少可能落在空页。（`src/views/member/memberList/depart/depart.vue#L297-L301`）
- **边界/异常**：在搜索框中连续输入关键词 → `@input="_search"` 未做防抖包装，每次输入均立即重置 `page=1` 并发起 `departList` 请求。（`src/views/member/memberList/depart/depart.vue#L15-L16`, `src/views/member/memberList/depart/depart.vue#L380-L383`）
- **边界/异常**：编辑退会详情时清空退会时间后点击「确 定」 → `submit()` 校验 `!params.departTime` 拦截请求并弹出 `请输入退会时间！` 警告。（`src/views/member/memberList/depart/depart.vue#L465`）
- **边界/异常**：点击「退费」但返回的可退费订单列表为空、全部不可退或网络请求异常 → 无任何 `canRefund` 订单时提示「暂无可退入会申请缴费记录」且弹窗内展示空状态；网络异常时提示「获取可退费订单失败」；提交退费前若未选订单或订单不可退也会被前置守卫拦截。（`src/views/member/memberList/depart/depart.vue#L178`, `src/views/member/memberList/depart/depart.vue#L343-L360`）

## 八、待核实项与不确定性

- 无显式不确定项。
