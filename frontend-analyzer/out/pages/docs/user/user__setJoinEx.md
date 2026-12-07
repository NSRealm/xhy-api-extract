# `/user/setJoinEx` — 会员管理 > 入会申请配置

- **`pageId`**：`user__setJoinEx` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/member/audit/setJoinEx.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`, `FE-CACHE-01`
- **源码证据**：`src/router/index.js#L1470-L1478`

## 一、页面概览

该页面为「会员管理 / 入会申请配置」（`/user/setJoinEx`），静态路由标记 `meta.hidden: true` 不在左侧导航展示，路由守卫不按后端菜单 `res.path` 拦截 URL 直达且无超管级别拦截。页面围绕通用动态表单设计器 `xhy-form`（`comp__components__xhyForm__xhyForm`）配置入会（及入驻审核 `applyType=12`、或复用在 `setDepartEx` 退会模式）的申请字段，支持跳转会员字段管理页 `/user/MemberField`（`user__MemberField`），并在入会模式下通过「等级设置」弹窗维护各分支机构可选的申请会员等级（`GET /admin/job/listV2`、`GET /admin/job/applyJobs`、`POST /admin/job/updateApplyJobs`、`POST /admin/job/deleteApplyJob`）；同时混入了 `requestDataMixins` 提供表单配置与字典缓存（`GET /admin/chamberConfig/formConfig`、`GET /admin/region/allAreaMobileCode`、`GET /admin/region/regionList`、`GET /admin/tag/groupList`）并保留旧版「添加入会字段」弹窗提交逻辑（`POST /admin/form/addApplyField`）。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 入会申请配置」（`/user/setJoinEx`），属于静态隐藏配置页，通常从「入会申请配置」列表页（`/user/joinExList`）点击「申请字段」或企业入驻配置入口携带 query 跳转进入。
- **URL 参数**：`applyType`（可选，当 `Number(applyType) === 12` 时判定为企业入驻申请模式 `hasSettle = true`，将 `showType` 设为 `'3'` 并从 `getFormConfigMixin()` 读取 `settleApplyForm` 作为 `formId`）。；`memberType`（可选，会员类型，用于设置 `showType = memberType || 1` 区分个人/单位申请字段与候选等级）。；`formId`（非入驻模式下必传，决定 `xhy-form` 是否渲染以及加载哪个动态表单配置）。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/setJoinEx`） · 静态隐藏：`True`
- 静态路由配置了 `meta.hidden: true`，无论后端 `res.path` 是否包含 `/user/setJoinEx`，均不会在左侧导航菜单显示。
- 无 `permission.js` 硬编码隐藏覆盖，未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接通过 URL 访问。

### 2.3 页内控件门控（`uiElementGuards`）
- 核心表单设计器 `<xhy-form>` 仅在 `formId` 非空时渲染，并按 `isDepartMode`（`$route.name === 'setDepartEx'`）切换 `addfieldType`（退会 `['depart', 'expand']` / 入会 `['join', 'expand']`）、`isRefField` 与 `addMemberFieldShowTip`。
- 右上角插槽中的「会员字段」按钮仅在 `!isDepartMode && !hasSettle` 时显示；「等级设置」插槽按钮仅在 `!isDepartMode` 时渲染。
- 「等级设置」弹窗中的「分支机构」下拉选择项仅在 `$independentBranch`（独立分会开关开启）时显示，且下拉选项仅保留 `branchListMixin` 中 `branchType * 1 === 1` 的分支机构。
- 「选择等级」子弹窗的候选项 `choseJobList` 过滤掉已添加的等级，且仅保留「共用（`memberType=3`）」或与当前申请类型（入驻按 `2`，其余按 `Number(showType) || 1`）一致的等级。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：9 · 观测鉴权级别：`allowlist`, `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 9 个后端接口均位于 `xhy-api` 服务，其中主体业务接口经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份，部分基础字典查询接口（如区域/国际区号）在后端配置为 `allowlist` 放行；前端请求均由全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：仅在 `Number($route.query.applyType) === 12`（企业入驻模式 `hasSettle = true`）且 Vuex `requestDataObj.formConfig` 未命中缓存时 → 解析路由 query（`applyType`、`memberType`、`formId`）；在入驻模式下调用 `getFormConfigMixin()`（经 `RequestCacheDecorator` 1 秒防并发缓存）请求 `getFormConfig` 获取表单配置并取 `settleApplyForm` 赋值给 `formId`，从而挂载 `xhy-form`。（覆盖 `callId`: user__setJoinEx__c001__getFormConfig）；结果：确定 `formId` 与 `showType`（普通入会为 `memberType || 1`，企业入驻为 `'3'`），回填 Vuex `REQUEST_DATA_Obj.formConfig` 并渲染 `xhy-form` 表单设计器。 （证据：`src/views/member/audit/setJoinEx.vue#L3-L6`, `src/views/member/audit/setJoinEx.vue#L202-L221`, `src/common/mixins/requestDataMixins.js#L27-L37`）
2. **[created]** 条件：仅在 `!isDepartMode`（入会或企业入驻模式）成立时 → 调用 `getJobList()`，携带 `shId`、`jobLevel=0`、`branchId` 与 `memberType`（入驻为 `2`，否则为 `Number(showType) || 1`）请求 `memberJobList` 预加载全部候选会员等级。（覆盖 `callId`: user__setJoinEx__c007__memberJobList）；结果：将 `res.data.list` 写入 `allJobList` 供后续「等级设置」弹窗筛选使用。 （证据：`src/views/member/audit/setJoinEx.vue#L222`, `src/views/member/audit/setJoinEx.vue#L262-L273`）
3. **[mixin_hook]** 条件：当通过混入的 `requestDataMixins` 按需加载国际手机号区号、省市区或会员标签字典且对应 Vuex 缓存未命中时 → 页面混入 `requestDataMixins.js`，暴露带 `RequestCacheDecorator` 的 `getAreaPhoneMixin`（`getPhoneArea`）、`getRegionListMixin`（`regionList`）与 `getMemberLabelListMixin`（`getTagGroupList`），未命中 Vuex 时请求后端字典并回填 Vuex。（覆盖 `callId`: user__setJoinEx__c002__getPhoneArea, user__setJoinEx__c003__regionList, user__setJoinEx__c004__getTagGroupList）；结果：缓存静态字典至 Vuex（`REQUEST_DATA_Obj` 与 `regionList`）；注：`setJoinEx.vue` 源码仅直接调用了 `getFormConfigMixin`，其余三项为混入继承能力（详见边界说明）。 （证据：`src/views/member/audit/setJoinEx.vue#L102`, `src/common/mixins/requestDataMixins.js#L40-L86`）

## 四、用户核心交互流

### 打开「等级设置」弹窗按分支机构查看、新增与删除可申请会员等级（`configure_apply_jobs`）
- **触发入口**：`等级设置 / 分支机构下拉框 / 选择等级 / 确定 / 等级标签关闭图标` / `@click.stop="setUpdateNoteVis" / @change="handleChangeBranch" / @click="choseDialog" / @click="confirmChoseJob()" / @close="handleClose(item)"`（`src/views/member/audit/setJoinEx.vue#L14-L62`）
- **前置条件**：仅在 `formId` 非空且 `!isDepartMode` 时可通过 `xhy-form` 的 `applyJobSlot` 插槽点击「等级设置」。；添加等级需至少勾选一个候选等级；删除等级需经 `$confirm` 二次确认。
  1. 条件：点击「等级设置」打开弹窗，或在独立分会模式下切换分支机构下拉框时 → 执行 `handleChangeBranch()` 并行调用 `getJobList()`（`memberJobList`）与 `getApplyJobs()`（`applyJobs`，携带 `shId`、`showType`、`branchId || 0`）。（`callId`: user__setJoinEx__c007__memberJobList, user__setJoinEx__c008__applyJobs） → 结果：刷新当前机构下的所有会员等级 `allJobList` 与已配置的申请等级标签 `applyJobList`。 （`src/views/member/audit/setJoinEx.vue#L252-L285`）
  2. 条件：点击「选择等级」打开二级弹窗、多选等级后点击「确定」（校验 `choseJobs.length > 0`） → 执行 `confirmChoseJob()`，携带逗号拼接的 `jobIds`、`showType`、`branchId || 0` 调用 `updateApplyJobs` 保存新增申请等级，成功后关闭子弹窗并调用 `getApplyJobs()` 刷新。（`callId`: user__setJoinEx__c006__updateApplyJobs, user__setJoinEx__c008__applyJobs） → 结果：展示成功或警告提示，成功时最新等级立即显示在标签列表中。 （`src/views/member/audit/setJoinEx.vue#L232-L250`）
  3. 条件：点击已配置等级标签的关闭图标并在 `$confirm` 中确认删除后 → 执行 `handleClose(row)` 携带 `jobId: row.id`、`showType`、`branchId || 0` 调用 `deleteApplyJob`，若 `res.errno === 0` 则调用 `getApplyJobs()` 刷新。（`callId`: user__setJoinEx__c005__deleteApplyJob, user__setJoinEx__c008__applyJobs） → 结果：展示结果提示，成功时该等级从当前可申请列表中移除。 （`src/views/member/audit/setJoinEx.vue#L34-L37`, `src/views/member/audit/setJoinEx.vue#L226-L231`）

### 点击「会员字段」跳转会员字段管理页（`navigate_to_member_field_page`）
- **触发入口**：`会员字段` / `@click="goMemberForm()"`（`src/views/member/audit/setJoinEx.vue#L8-L12`）
- **前置条件**：仅在 `formId` 非空、`!isDepartMode` 且 `!hasSettle` 时显示。
  1. 条件：点击「会员字段」按钮时 → 执行 `goMemberForm()` 调用 `$router.push({ path: '/user/MemberField' })`。 → 结果：跳转至会员字段配置页。 （`src/views/member/audit/setJoinEx.vue#L308-L310`）

### 旧版「添加入会字段」弹窗批量提交字段（`legacy_add_apply_fields_dialog`）
- **触发入口**：`确 定 / 取 消` / `@click="addFields" / @click="closeAddFields"`（`src/views/member/audit/setJoinEx.vue#L64-L82`）
- **前置条件**：「添加入会字段」弹窗 `addFieldsVis` 处于打开状态且至少勾选了一项 `allFieldsVal`。
  1. 条件：点击「确 定」且 `allFieldsVal.length > 0` 时 → 执行 `addFields()`，携带 `shId`、逗号拼接的 `fieldIds`、`memberType: this.showType` 与 `fieldType: Number(this.fieldType)` 调用 `addApplyField`。（`callId`: user__setJoinEx__c009__addApplyField） → 结果：若 `res.errno === 0`，关闭弹窗并调用 `this.$refs.xhyFormRef.getConfigList()` 刷新表单字段配置；点击「取 消」则清空勾选并刷新配置列表。 （`src/views/member/audit/setJoinEx.vue#L287-L306`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__setJoinEx__c001__getFormConfig` | getFormConfigMixin | `GET /admin/chamberConfig/formConfig` | `2d634e51ae...` | if (resData) return resData; | `src/common/mixins/requestDataMixins.js#L33` |
| `user__setJoinEx__c002__getPhoneArea` | getAreaPhoneMixin | `GET /admin/region/allAreaMobileCode` | `1f61a3cfba...` | if (resData) return resData; | `src/common/mixins/requestDataMixins.js#L46` |
| `user__setJoinEx__c003__regionList` | getRegionListMixin | `GET /admin/region/regionList` | `c5a9e598ea...` | else of if (this.$store.state.regionList.length) | `src/common/mixins/requestDataMixins.js#L59` |
| `user__setJoinEx__c004__getTagGroupList` | getMemberLabelListMixin | `GET /admin/tag/groupList` | `27d8d26078...` | if (resData) return resData; | `src/common/mixins/requestDataMixins.js#L77-L81` |
| `user__setJoinEx__c005__deleteApplyJob` | handleClose | `POST /admin/job/deleteApplyJob` | `f5a47fcde5...` | - | `src/views/member/audit/setJoinEx.vue#L228` |
| `user__setJoinEx__c006__updateApplyJobs` | 确定 | `POST /admin/job/updateApplyJobs` | `9f2eb01469...` | if (!this.choseJobs.length) return this.$message.warning('请选择等级！') | `src/views/member/audit/setJoinEx.vue#L239-L243` |
| `user__setJoinEx__c007__memberJobList` | getJobList | `GET /admin/job/listV2` | `ec6caabed9...` | - | `src/views/member/audit/setJoinEx.vue#L263-L269` |
| `user__setJoinEx__c008__applyJobs` | getApplyJobs | `GET /admin/job/applyJobs` | `9798cdb33f...` | - | `src/views/member/audit/setJoinEx.vue#L276-L280` |
| `user__setJoinEx__c009__addApplyField` | 确 定 | `POST /admin/form/addApplyField` | `34c4ee9862...` | if(!this.allFieldsVal.length) return this.$message.warning('请至少选择一项进行添加！') | `src/views/member/audit/setJoinEx.vue#L295` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__xhyForm`（`src/components/xhyForm/xhyForm.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `user__MemberField`（参数：无，`src/views/member/audit/setJoinEx.vue#L309`）

## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/job/updateApplyJobs`：批量添加指定分支机构/申请类型下可选的申请会员等级。（`src/views/member/audit/setJoinEx.vue#L236-L250`）
- **[api_mutation]** `POST /admin/job/deleteApplyJob`：移除已配置的单个可申请会员等级。（`src/views/member/audit/setJoinEx.vue#L226-L231`）
- **[api_mutation]** `POST /admin/form/addApplyField`：通过旧版弹窗批量添加入会字段并触发表单设计器刷新。（`src/views/member/audit/setJoinEx.vue#L287-L300`）
- **[route_navigation]** `user__MemberField`：点击「会员字段」跳转至 `/user/MemberField`。（`src/views/member/audit/setJoinEx.vue#L308-L310`）
- **[vuex_write]** `REQUEST_DATA_Obj / regionList`：`requestDataMixins` 拉取表单配置或静态字典后提交 Vuex mutation 缓存结果。（`src/common/mixins/requestDataMixins.js#L35`, `src/common/mixins/requestDataMixins.js#L48`, `src/common/mixins/requestDataMixins.js#L61`, `src/common/mixins/requestDataMixins.js#L84`）
- **[shared_component_open]** `comp__components__xhyForm__xhyForm`：嵌入 `xhy-form` 表单设计器承担申请表单字段的增删改排序主交互。（`src/views/member/audit/setJoinEx.vue#L3-L17`, `src/views/member/audit/setJoinEx.vue#L298`, `src/views/member/audit/setJoinEx.vue#L305`）

- **边界/异常**：非入驻模式下 URL 缺少 `formId` query 参数 → `this.formId` 为空，`<xhy-form v-if="formId">` 及其插槽内的「会员字段」「等级设置」入口均不会渲染，页面呈空白状态。（`src/views/member/audit/setJoinEx.vue#L3-L17`, `src/views/member/audit/setJoinEx.vue#L207-L212`）
- **边界/异常**：页面保留了「添加入会字段」弹窗（`addFieldsVis`）与 `addFields` 方法，但本文件无入口将 `addFieldsVis` 设为 `true` → 当前字段增删改完全由嵌入式共享组件 `xhy-form` 承接，旧版 `addFieldsVis` 弹窗及 `POST /admin/form/addApplyField` 处于无触发入口的遗留状态。（`src/views/member/audit/setJoinEx.vue#L64-L82`, `src/views/member/audit/setJoinEx.vue#L172`, `src/views/member/audit/setJoinEx.vue#L287-L306`）
- **边界/异常**：本页混入 `requestDataMixins` 但脚本内仅直接调用了 `getFormConfigMixin()` → `getAreaPhoneMixin`、`getRegionListMixin`、`getMemberLabelListMixin` 属于混入继承方法，在 `setJoinEx.vue` 中未直接调用（表单内部的字典加载由 `xhy-form` 自行触发）。（`src/views/member/audit/setJoinEx.vue#L102`, `src/views/member/audit/setJoinEx.vue#L207-L209`, `src/common/mixins/requestDataMixins.js#L27-L86`）
- **边界/异常**：「选择等级」弹窗未勾选任何等级直接点击确定，或删除等级确认框点击取消 → 未勾选时弹出「请选择等级！」警告并阻断请求；`handleClose` 取消 `$confirm` 时直接中断不调用 `deleteApplyJob`。（`src/views/member/audit/setJoinEx.vue#L226-L228`, `src/views/member/audit/setJoinEx.vue#L236-L237`）

## 八、待核实项与不确定性

- 无显式不确定项。
