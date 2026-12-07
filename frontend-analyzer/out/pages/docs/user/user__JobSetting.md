# `/user/JobSetting` — 会员管理 > 会员等级

- **`pageId`**：`user__JobSetting` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/member/jobSetting.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1100-L1107`

## 一、页面概览

「会员等级」页面位于「会员管理 → 会员等级」（路由 `/user/JobSetting`），与「任职职务」（`orgJobSetting`）共用同一组件 `jobSetting.vue`，负责维护协会/独立运营分会的会员等级（及 `jobType === 2` 时的任职职务）列表、拖拽排序与重置排序、角色命名、会费定价与适用会员类型、报名/任职折扣配置以及跳转字段/编号/会费设置页。该路由受后端 `res.path` 控制左侧菜单显隐，但 `beforeEach` 守卫不按 `res.path` 拦截 URL 直达。页面首屏拉取角色列表、会员编号标签与等级列表，并在 `mounted` 注册拖拽排序能力，全页共覆盖 15 处后端接口调用与 4 个跨页跳转目标。

## 二、四层权限与入口约束

- **访问入口**：已登录管理员通过左侧菜单「会员管理 → 会员等级」或直接访问 URL `/user/JobSetting` 进入。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/JobSetting`） · 静态隐藏：`False`
- 路由位于 `asyncRouterMap`，静态配置 `meta.title = '会员等级'` 且未静态隐藏，由 `getAddRoute` 按后端返回 `res.path`（`/user/JobSetting`）计算 `meta.hidden`（仅控制左侧导航菜单显隐）。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 非白名单路由，需已登录（未登录由 `beforeEach` 跳转 `/login`）。
- 无 `meta.adminPerm` 级别拦截，无 `proRouter` 物理路由裁剪，路由守卫 `beforeEach` 不按 `res.path` 拦截 URL 直达，登录后可直接通过 URL 访问。

### 2.3 页内控件门控（`uiElementGuards`）
- `lockJobType` 默认为 `true`，隐藏顶部「会员等级/任职职务」页签，按 `$route.name === 'orgJobSetting'` 自动切换 `jobType`（本路由下 `jobType === 1`）。
- 分支机构下拉筛选仅在 `!branchIdMixin && haveBranch && jobType === 1 && $independentBranch` 时显示；选中专委会（`selectedBranchInfo.branchType === 2`）时隐藏「添加会员等级」按钮（`!isSelectedBranchSpecialCommittee`）。
- 权限指令门控：「重置排序」受 `v-if="jobType === 1"` 与 `v-perm="'jobSetting.resetSort'"` 控制；「角色设置」受 `v-perm="'jobSetting.levelSetting'"` 控制；「会员编号」受 `v-perm="'jobSetting.memberNumber'"` 控制；「会员字段」「任职字段」受 `v-permission="3"` 控制。
- 混合会员类型协会（`$isMixedMemberType()`）下显示「适用会员类型」表格列与弹窗勾选框；单类型协会下若历史等级类型不匹配（`isJobMemberTypeMismatched(row)`，依赖 `$memberTypeExist`），在等级名旁展示「当前协会不适用」警告标签。
- 编辑已有等级弹窗内，若 `!!currentJobID && adminInfo.isAdmin * 1 < 3`，角色等级下拉框禁用；旧终身价模式（`isLegacyLifetimeFeeMode`）隐藏多年「实价」配置表并将标签改为「终身价 / 元/终身」。
- 表格操作列仅在 `scope.row.roleCode !== 5 && scope.row.roleCode !== 4` 时展示「编辑」「删除」按钮；折扣弹窗中仅在 `discountOpen` 开启时显示各职务折扣输入框。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：13 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：已匹配 13 条后端 v1 契约路由（覆盖 `/admin/role/*`、`/admin/job/*`、`/admin/classification/getList`、`/admin/chamberConfig/globalConfig`、`/admin/chamber/*`，服务 `xhy-api`），全部受 `AuthenticationFilter + TokenAuthenticationManager` 鉴权保护。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 调用 `syncJobTypeFromRoute()` 根据 `$route.name` 设置 `showJobType`（`/user/JobSetting` 下为 `'1'`），随后调用 `getRoleList()` 请求 `GET /admin/role/list` 并绑定 `window.onresize` 监听。（覆盖 `callId`: user__JobSetting__c002__getRoleList）；结果：过滤出 `roleCode <= 3` 的角色写入 `roleList`，默认置 `roleCode = 0` 并紧接着触发 `requestList()`。 （证据：`src/views/member/jobSetting.vue#L491-L498`, `src/views/member/jobSetting.vue#L664-L688`）
2. **[created]** 条件：在 `getRoleList()` 响应回调中执行 → 调用 `requestList()` 请求 `memberJobList`（`GET /admin/job/listV2`），当 `jobType === 1` 传 `branchId = this.branchId || this.branchIdMixin`，当 `jobType === 2` 传 `branchType` 与 `branchId: -1`。（覆盖 `callId`: user__JobSetting__c005__memberJobList）；结果：渲染 `xhy-table` 表格数据 `tableData` 与总数 `count`，每行展示 `DraggedSvg` 拖拽图标并更新 `nextMaxSort`；关闭 `loading`。 （证据：`src/views/member/jobSetting.vue#L210-L215`, `src/views/member/jobSetting.vue#L686`, `src/views/member/jobSetting.vue#L746-L775`）
3. **[created]** 条件：无条件 → 并发调用 `getMemberNoTagList()` 请求 `classificationList({ shId, page: 1, size: 0, type: 11 })` 拉取会员编号标签下拉选项。（覆盖 `callId`: user__JobSetting__c003__classificationList）；结果：成功时将 `data.list` 写入 `memberNoTagList`；失败时弹出 warning 提示。 （证据：`src/views/member/jobSetting.vue#L497`, `src/views/member/jobSetting.vue#L690-L701`）
4. **[mounted]** 条件：无条件 → 执行 `changeTableHeight()` 计算表格最大高度，并调用 `initializeSortable()` 通过 `initDraggableUtil` 绑定表格行拖拽排序（排序保存接口为 `updateJobSort`，完成后回调 `requestList`）。；结果：启用表格行拖拽重排，拖拽结束后自动提交排序并刷新列表。 （证据：`src/views/member/jobSetting.vue#L514-L517`, `src/views/member/jobSetting.vue#L633-L640`, `src/views/member/jobSetting.vue#L660-L663`）

## 四、用户核心交互流

### 按角色等级/分支机构/机构类型筛选或切换任职模式（`filter_and_switch_job_type`）
- **触发入口**：`角色等级下拉 / 分支机构下拉 / 分支机构类型下拉 / 路由切换` / `@change="requestList" / @change="onBranchChange" / watch('$route.name') -> changeJobType`（`src/views/member/jobSetting.vue#L13-L42`, `src/views/member/jobSetting.vue#L500-L507`）
- **前置条件**：分支机构下拉仅在总会视角且开启独立分会（`!branchIdMixin && haveBranch && jobType === 1 && $independentBranch`）时可见。
  1. 条件：筛选条件变化或切换分支机构（`onBranchChange` 同步更新 `selectedBranchInfo`） → 调用 `requestList()` 重新请求 `memberJobList`（`GET /admin/job/listV2`）。（`callId`: user__JobSetting__c005__memberJobList） → 结果：按最新角色等级、分支机构或机构类型刷新表格与总数。 （`src/views/member/jobSetting.vue#L625-L632`, `src/views/member/jobSetting.vue#L746-L775`）
  2. 条件：仅在切换至 `jobType === 2`（任职职务模式，如路由变为 `orgJobSetting` 或页签切换）成立时 → `changeJobType()` 额外调用 `getMemberLevelList()` 请求总会会员等级列表（`type: 1`），用于「申请限制」列与弹窗选项映射。（`callId`: user__JobSetting__c004__memberJobList） → 结果：填充 `memberLevelList` 供 `getApplyLimitJobDisplay` 和「申请限制」下拉框使用。 （`src/views/member/jobSetting.vue#L667-L676`, `src/views/member/jobSetting.vue#L703-L715`）

### 新增或修改会员等级 / 任职职务（`add_or_edit_job`）
- **触发入口**：`添加会员等级 / 编辑 / 提 交` / `@click="popupDialog_add()" / @click="popupDialog_modify(scope.row)" / @click="submit"`（`src/views/member/jobSetting.vue#L65`, `src/views/member/jobSetting.vue#L168`, `src/views/member/jobSetting.vue#L249`）
- **前置条件**：新增按钮在未选中专委会（`!isSelectedBranchSpecialCommittee`）时可见；编辑按钮仅对 `roleCode !== 4 && roleCode !== 5` 的行可见。；提交前校验名称、说明非空，混合协会 `jobType === 1` 至少勾选一项适用会员类型，会费标准价与实价满足金额与两位小数校验，`maxCommitteeFollow` 为空或 `0~999` 整数，`payIntegral >= 0`。
  1. 条件：点击新增或编辑打开弹窗；若当前处于 `jobType === 2` 任职模式 → 初始化或回填 `formJob`（含多档会费实价 `memberFeePriceConfig`、旧终身价模式识别、`splitJobMemberType` 等），并在 `jobType === 2` 时调用 `getMemberLevelList()` 加载会员等级选项。（`callId`: user__JobSetting__c004__memberJobList） → 结果：打开新增/修改表单弹窗，支持按 `jobType` 编辑会员等级或任职职务字段。 （`src/views/member/jobSetting.vue#L825-L875`）
  2. 条件：点击「提 交」并通过前端校验，且 `currentJobID` 为空（新增） → 按 `jobType` 清理无关字段、组装 `memberType` 位值与 `memberFeePriceConfig` JSON 后，调用 `requestAdd(params)` 请求 `POST /admin/job/add`。（`callId`: user__JobSetting__c009__memberJobAdd） → 结果：关闭弹窗并提示操作结果；若 `errno === 0` 则调用 `requestList()` 刷新列表。 （`src/views/member/jobSetting.vue#L807-L813`, `src/views/member/jobSetting.vue#L953-L1024`）
  3. 条件：点击「提 交」并通过前端校验，且 `currentJobID` 非空（修改） → 调用 `requestUpdate(params)` 请求 `POST /admin/job/${currentJobID}/update`。（`callId`: user__JobSetting__c008__memberJobUpdate） → 结果：关闭弹窗并提示操作结果；若 `errno === 0` 则调用 `requestList()` 刷新列表。 （`src/views/member/jobSetting.vue#L799-L805`, `src/views/member/jobSetting.vue#L1017-L1024`）

### 删除或启用/禁用会员等级（`delete_or_forbid_job`）
- **触发入口**：`删除 / 禁用弹窗「确 定」` / `@click="delJob(scope.row)" / @click="submit_forbidden"`（`src/views/member/jobSetting.vue#L181`, `src/views/member/jobSetting.vue#L250`）
- **前置条件**：删除按钮仅对 `roleCode !== 4 && roleCode !== 5` 行展示，且需通过 `$confirm` 二次确认。
  1. 条件：用户确认删除 → 调用 `requestDelete(row.id)` 请求 `memberJobDelete({ shId, id })`。（`callId`: user__JobSetting__c006__memberJobDelete） → 结果：成功时提示「删除成功！」并调用 `requestList()` 刷新列表；失败时弹出 warning。 （`src/views/member/jobSetting.vue#L777-L786`, `src/views/member/jobSetting.vue#L1027-L1038`）
  2. 条件：在启用/禁用确认弹窗打开并点击「确 定」时（弹窗与方法已实现，当前行操作列未暴露入口按钮） → 执行 `submit_forbidden()` 调用 `requestforbidden(this.id)` 请求 `memberJobForbid({ shId, id, isForbid: this.forbiddenFlag })` 并关闭弹窗。（`callId`: user__JobSetting__c007__memberJobForbid） → 结果：成功时调用 `requestList()` 刷新列表；失败时弹出 warning。 （`src/views/member/jobSetting.vue#L174-L184`, `src/views/member/jobSetting.vue#L788-L797`, `src/views/member/jobSetting.vue#L890-L903`, `src/views/member/jobSetting.vue#L1040-L1043`）

### 重置会员等级排序（`reset_job_sort`）
- **触发入口**：`重置排序` / `@click="resetSorting()"`（`src/views/member/jobSetting.vue#L46`）
- **前置条件**：仅在 `jobType === 1` 且拥有 `v-perm="'jobSetting.resetSort'"` 权限时显示。；需通过 `$confirm('您确定要重置排序吗？')` 二次确认。
  1. 条件：用户确认重置排序 → 调用 `resetJobSort({ shId: this.$getShId(), branchId: this.branchId })`。（`callId`: user__JobSetting__c010__resetJobSort） → 结果：提示操作结果；成功时调用 `requestList()` 重新拉取默认排序列表。 （`src/views/member/jobSetting.vue#L815-L823`）

### 配置会员角色等级命名（`role_name_setting`）
- **触发入口**：`更多操作 → 角色设置 / 会员角色设置弹窗「确 定」` / `@command="handleMoreCommand" (roleSet) / @click="submit_setMemberLevel"`（`src/views/member/jobSetting.vue#L48-L54`, `src/views/member/jobSetting.vue#L187-L208`）
- **前置条件**：仅在 `jobType === 1` 且具备 `v-perm="'jobSetting.levelSetting'"` 权限时可见。
  1. 条件：点击「角色设置」 → 深拷贝 `roleList` 至 `roleListTemp` 并打开「会员角色设置」弹窗；用户修改各角色命名后点击「确 定」，空值回退为 `roleMap[roleCode]` 并调用 `updateRole(JSON.stringify(roleListTemp))`。（`callId`: user__JobSetting__c001__updateRole） → 结果：成功时提示「设置成功」、关闭弹窗并重新拉取角色列表。 （`src/views/member/jobSetting.vue#L596-L600`, `src/views/member/jobSetting.vue#L641-L659`）
  2. 条件：仅在 `updateRole` 返回 `errno === 0` 成立时 → 调用 `getRoleList()` 刷新角色名称映射及等级列表。（`callId`: user__JobSetting__c002__getRoleList） → 结果：页面角色筛选下拉与表格角色列同步更新为新命名。 （`src/views/member/jobSetting.vue#L656`, `src/views/member/jobSetting.vue#L678-L688`）

### 配置报名折扣 / 任职折扣（`discount_setting`）
- **触发入口**：`更多操作 → 报名折扣 / 弹窗「确 定」` / `@command="handleMoreCommand" (discount) / @click="saveDiscountSet"`（`src/views/member/jobSetting.vue#L60`, `src/views/member/jobSetting.vue#L257-L290`）
  1. 条件：点击「报名折扣」加载折扣弹窗职务列表 → 执行 `getDiscountJobs()`：当 `jobType === 2` 时调用 `memberJobList({ shId, type: 2, branchId: -1, branchType: 0 })` 拉取全部任职职务并附带机构类型名；当 `jobType === 1` 时调用 `memberJobsByBranch({ shId, branchId: 0 })` 拉取总会会员等级，均初始化默认 `discount = 10`。（`callId`: user__JobSetting__c011__memberJobList, user__JobSetting__c012__memberJobsByBranch） → 结果：填充弹窗内待配置折扣的职务列表 `jobs`。 （`src/views/member/jobSetting.vue#L1045-L1053`, `src/views/member/jobSetting.vue#L1063-L1089`）
  2. 条件：读取本地缓存 `localStorage.couponConfig` 为空时 → 执行 `getCouponConfig()` 请求 `globalConfig({ shId })`，将返回的 `data.couponConfig` 解析后写入状态与本地缓存 `local:couponConfig`。（`callId`: user__JobSetting__c013__globalConfig） → 结果：确定当前页签折扣开关 `discountOpen`（`discount` 或 `offerDiscount`）状态。 （`src/views/member/jobSetting.vue#L481-L488`, `src/views/member/jobSetting.vue#L1091-L1106`）
  3. 条件：仅在 `this.discountOpen` 为真时 → 调用 `_getChamberDiscount()` 请求 `getChamberDiscount({ shId, type: this.discountType })`，按 `id` 将已保存的折扣值回填至 `jobs`。（`callId`: user__JobSetting__c014__getChamberDiscount） → 结果：回显各会员等级或任职职务的历史折扣设置并展示弹窗。 （`src/views/member/jobSetting.vue#L1049-L1052`, `src/views/member/jobSetting.vue#L1108-L1126`）
  4. 条件：用户调整开关或 `0~10` 折数值后点击「确 定」 → 调用 `saveDiscountSet()` 提交 `saveChamberDiscount({ shId, type: discountType, config, couponConfig })`。（`callId`: user__JobSetting__c015__saveChamberDiscount） → 结果：成功时提示「操作成功」、关闭弹窗并将最新 `couponConfig` 写回 `local:couponConfig`；失败时弹出 warning。 （`src/views/member/jobSetting.vue#L1128-L1144`）

### 通过「更多操作」跳转字段、编号与会费设置页（`more_actions_navigation`）
- **触发入口**：`更多操作 → 会员字段 / 任职字段 / 会员编号 / 任职编号设置 / 会费缴纳` / `@command="handleMoreCommand"`（`src/views/member/jobSetting.vue#L48-L63`, `src/views/member/jobSetting.vue#L596-L624`, `src/views/member/jobSetting.vue#L1056-L1060`）
- **前置条件**：会员字段/任职字段需 `v-permission="3"`；会员编号需 `v-perm="'jobSetting.memberNumber'"`；其余项按 `jobType` 显隐。
  1. 条件：选择对应下拉指令 → 执行路由跳转：`memberField` 跳 `/form/fieldIntegration?tab=member`；`offerField` 跳 `/form/fieldIntegration?tab=offer`；`memberNo` 跳 `/user/MemberNo`；`offerNoRule` 跳 `/user/offerNoRule`；`paySet` 跳 `/finance/paySet`。 → 结果：导航至对应的表单字段配置、编号规则或会费缴纳设置页面。 （`src/views/member/jobSetting.vue#L601-L624`, `src/views/member/jobSetting.vue#L1056-L1060`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__JobSetting__c001__updateRole` | 确 定 | `POST /admin/role/updateRole` | `abfffe76fbacbbe9f86febd8cb6a29b25a99379e128580140af2caee06d3fabd` | - | `src/views/member/jobSetting.vue#L651` |
| `user__JobSetting__c002__getRoleList` | getRoleList | `GET /admin/role/list` | `d0b11412a10fcaef187b58b5550194a47a6e5eed96e6a7aa4df7ade6a0f55b25` | - | `src/views/member/jobSetting.vue#L679-L682` |
| `user__JobSetting__c003__classificationList` | getMemberNoTagList | `GET /admin/classification/getList` | `965f01305ce57eca1eed12ea263c3adaeace41e3e5ee142ae1e3a17804b2c62b` | - | `src/views/member/jobSetting.vue#L691-L696` |
| `user__JobSetting__c004__memberJobList` | getMemberLevelList | `GET /admin/job/listV2` | `ec6caabed992e66bb1d1262d2d2cfcfac9c63ac7b7e62b9587eea1c42727e8c9` | - | `src/views/member/jobSetting.vue#L704-L708` |
| `user__JobSetting__c005__memberJobList` | 请选择角色等级 | `GET /admin/job/listV2` | `ec6caabed992e66bb1d1262d2d2cfcfac9c63ac7b7e62b9587eea1c42727e8c9` | - | `src/views/member/jobSetting.vue#L759` |
| `user__JobSetting__c006__memberJobDelete` | requestDelete | `POST /admin/job/delete` | `0d892442e837c57f23a13b2eef8d7040a39bcb260331b95ab24a525a6c964563` | - | `src/views/member/jobSetting.vue#L778-L781` |
| `user__JobSetting__c007__memberJobForbid` | requestforbidden | `POST /admin/job/forbid` | `0c89fba0265068bf740eb491e855d120f2aaa357af714b1aa978214b219cd8b1` | - | `src/views/member/jobSetting.vue#L789-L793` |
| `user__JobSetting__c008__memberJobUpdate` | requestUpdate | `POST /admin/job/{*}/update` | `3ce53077b7121e564a7d9510c39a05370e5e32f678417d876a281afe959ca2c2` | - | `src/views/member/jobSetting.vue#L801` |
| `user__JobSetting__c009__memberJobAdd` | requestAdd | `POST /admin/job/add` | `a394614354d77a6b61cf654edebeaae9f7c27cd42a9b6f1cde33b4977fc22b62` | - | `src/views/member/jobSetting.vue#L809` |
| `user__JobSetting__c010__resetJobSort` | 重置排序 | `GET /admin/job/resetJobSort` | `c4323bd50662c238d7799b5ed3a6bba46b60a55304076ab3cac618ea7b80033b` | - | `src/views/member/jobSetting.vue#L818` |
| `user__JobSetting__c011__memberJobList` | getDiscountJobs | `GET /admin/job/listV2` | `ec6caabed992e66bb1d1262d2d2cfcfac9c63ac7b7e62b9587eea1c42727e8c9` | if (this.jobType === 2) | `src/views/member/jobSetting.vue#L1066` |
| `user__JobSetting__c012__memberJobsByBranch` | getDiscountJobs | `GET /admin/job/memberJobs` | `76a17e9ba23705c7bbd1195a89960993d84b0e6f8de95bb530512c2915793dcf` | if (this.jobType === 2) { // 任职职务数据库固定 branch_id=0；branchType 传 0 表示不按机构类型过滤，一次取全部 let res = await memberJobLi | `src/views/member/jobSetting.vue#L1076` |
| `user__JobSetting__c013__globalConfig` | getCouponConfig | `GET /admin/chamberConfig/globalConfig` | `c74ce41a7914b00ea3ed122f9cda336b7918befc211c639d58d2204ac9f20fd0` | if (!couponConfig) | `src/views/member/jobSetting.vue#L1094` |
| `user__JobSetting__c014__getChamberDiscount` | _getChamberDiscount | `GET /admin/chamber/getChamberDiscount` | `eec9167dc36e1f5ea3242afc4ceb5b66d677e3a07cd50002c70a2492848e844f` | - | `src/views/member/jobSetting.vue#L1109` |
| `user__JobSetting__c015__saveChamberDiscount` | 确 定 | `POST /admin/chamber/saveChamberDiscount` | `8e2bf96f8725015335ff1f386e31c83e7c1240f6eee27e2f6396d20d00bf6c9a` | - | `src/views/member/jobSetting.vue#L1129-L1136` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `user__JobSetting__c003__classificationList` | `data.list` | `list` | 是 | - | `src/views/member/jobSetting.vue#L699` |
| `user__JobSetting__c004__memberJobList` | `data.list` | `list` | 是 | - | `src/views/member/jobSetting.vue#L710` |
| `user__JobSetting__c005__memberJobList` | `data.list` | `list` | 是 | - | `src/views/member/jobSetting.vue#L763` |
| `user__JobSetting__c005__memberJobList` | `data.count` | `count` | 是 | - | `src/views/member/jobSetting.vue#L764` |
| `user__JobSetting__c011__memberJobList` | `data.list` | `list` | 是 | - | `src/views/member/jobSetting.vue#L1067` |
| `user__JobSetting__c013__globalConfig` | `data.couponConfig` | `couponConfig` | 是 | - | `src/views/member/jobSetting.vue#L1099` |
| `user__JobSetting__c013__globalConfig` | `data.couponConfig` | `couponConfig` | 是 | - | `src/views/member/jobSetting.vue#L1100` |
| `user__JobSetting__c014__getChamberDiscount` | `data.config` | `config` | 是 | - | `src/views/member/jobSetting.vue#L1110` |
| `user__JobSetting__c014__getChamberDiscount` | `data.id` | `id` | 是 | - | `src/views/member/jobSetting.vue#L1110` |
| `user__JobSetting__c014__getChamberDiscount` | `data.config` | `config` | 是 | - | `src/views/member/jobSetting.vue#L1111` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
  - `comp__components__column__DraggedSvg`（`src/components/column/DraggedSvg.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `push` → `form__fieldIntegration`（参数：tab，`src/views/member/jobSetting.vue#L602`）
  - `push` → `form__fieldIntegration`（参数：tab，`src/views/member/jobSetting.vue#L605`）
  - `push` → `user__MemberNo`（参数：无，`src/views/member/jobSetting.vue#L608`）
  - `push` → `user__offerNoRule`（参数：无，`src/views/member/jobSetting.vue#L623`）
  - `push` → `finance__paySet`（参数：无，`src/views/member/jobSetting.vue#L1057-L1059`）

## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/job/add & POST /admin/job/{*}/update & POST /admin/job/delete & POST /admin/job/forbid & GET /admin/job/resetJobSort`：新增、修改、删除、启用/禁用或重置会员等级/任职职务排序，并触发列表刷新。（`src/views/member/jobSetting.vue#L777-L823`）
- **[api_mutation]** `src/api/sortOrder.js#updateJobSort`：通过 `initDraggableUtil` 拖拽表格行触发排序更新接口并在回调中刷新列表。（`src/views/member/jobSetting.vue#L633-L640`）
- **[api_mutation]** `POST /admin/role/updateRole & POST /admin/chamber/saveChamberDiscount`：更新协会角色等级命名及报名/任职折扣配置。（`src/views/member/jobSetting.vue#L646-L659`, `src/views/member/jobSetting.vue#L1128-L1144`）
- **[storage_write]** `local:couponConfig`：首次加载全局配置及保存折扣设置成功后写入 `localStorage.couponConfig`。（`src/views/member/jobSetting.vue#L1101`, `src/views/member/jobSetting.vue#L1140`）
- **[shared_component_open]** `comp__components__xhyTable__xhyTable & comp__components__column__DraggedSvg`：使用 `xhy-table` 渲染可拖拽等级列表并在首列嵌入 `DraggedSvg` 拖动手柄。（`src/views/member/jobSetting.vue#L210-L255`）
- **[route_navigation]** `form__fieldIntegration / user__MemberNo / user__offerNoRule / finance__paySet`：通过「更多操作」菜单跳转至表单字段整合页、会员编号页、任职编号规则页或会费缴纳设置页。（`src/views/member/jobSetting.vue#L601-L624`, `src/views/member/jobSetting.vue#L1056-L1060`）

- **边界/异常**：会费年度标准价为空或 0 但填写了任意一档实价（入会价/1~5年价/终身价），或金额超 100 万 / 超过 2 位小数 → `validateMemberFeePriceConfig()` 拦阻提交并给出对应 warning；且当标准价清零或改为 0 时，`changeAnnualStandardPrice` 会清空所有档位实价。（`src/views/member/jobSetting.vue#L524-L528`, `src/views/member/jobSetting.vue#L565-L588`）
- **边界/异常**：单类型协会中存在属于另一类型的历史会员等级 → `isJobMemberTypeMismatched(row)` 识别类型不匹配并在列表展示「当前协会不适用」警告标签；提交时 `buildJobMemberType()` 按协会类型自动归位。（`src/views/member/jobSetting.vue#L219`, `src/views/member/jobSetting.vue#L934-L951`）
- **边界/异常**：「可关注专委会数」填写非整数或超出 `0~999` → `submit()` 拦阻提交并提示「可关注专委会数请填 0–999 的整数（0 表示不允许关注，留空表示不限制）」，不会静默截断；列表展示中显式区分 `null/''`（不限制）与 `0`（不允许关注）。（`src/views/member/jobSetting.vue#L738-L744`, `src/views/member/jobSetting.vue#L976-L989`）
- **边界/异常**：历史旧终身价等级（`feeType === 3` 且 `pricingVersion !== 2`） → `isLegacyLifetimeFeeMode` 为真，列表展示 `xx.xx元/终身`，弹窗隐藏多档实价表并将输入同步至 `memberFeePriceConfig.lifetimePrice`。（`src/views/member/jobSetting.vue#L450-L453`, `src/views/member/jobSetting.vue#L520-L523`, `src/views/member/jobSetting.vue#L548-L556`）

## 八、待核实项与不确定性

- **[other]**（`refId=None`）：模板中保留了启用/禁用弹窗及 `submit_forbidden`（调用 `user__JobSetting__c007__memberJobForbid`），但当前操作列仅渲染了「编辑」与「删除」按钮，未见直接触发 `popupDialog_forbidden` 的 UI 入口；拖拽排序通过 `initDraggableUtil` 间接调用 `updateJobSort`。（`src/views/member/jobSetting.vue#L174-L184`, `src/views/member/jobSetting.vue#L246-L253`, `src/views/member/jobSetting.vue#L633-L640`）
