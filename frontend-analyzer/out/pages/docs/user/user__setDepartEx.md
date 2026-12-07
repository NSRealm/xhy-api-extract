# `/user/setDepartEx` — 会员管理 > 退会字段配置

- **`pageId`**：`user__setDepartEx` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/member/audit/setJoinEx.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`, `FE-CACHE-01`
- **源码证据**：`src/router/index.js#L1479-L1487`

## 一、页面概览

该页面为「会员管理 / 退会字段配置」隐藏子页（`/user/setDepartEx`），静态配置 `meta.hidden: true` 不展示在左侧导航菜单，路由直达仅要求已登录态且不按后端菜单路径拦截。页面复用入会字段配置组件 `src/views/member/audit/setJoinEx.vue`，通过 `isDepartMode`（`$route.name === 'setDepartEx'`）切换为退会配置模式：依据路由 `query` 确定 `formId` 后挂载共享表单配置组件 `xhy-form`（`comp__components__xhyForm__xhyForm`，`addfieldType=['depart', 'expand']`、`isRefField=false`），同时隐藏入会专属的「会员字段」（跳转 `user__MemberField`）与「等级设置」入口；共享组件内部及混入的 `requestDataMixins.js` 仍保留了全局表单/地区/区号/标签字典缓存拉取以及申请等级和字段批量添加相关接口能力。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 退会字段配置」（`/user/setDepartEx`），静态配置 `meta.hidden: true`，不在左侧菜单直接展示，由退会审核设置等相关上游页面携带 `formId`、`memberType`、`applyType` 跳转进入。
- **URL 参数**：`query.formId`：目标退会申请表单 ID；在非企业入驻（`Number(applyType) !== 12`）模式下直接用于挂载 `xhy-form`。；`query.memberType`：会员类型（`1` 个人、`2` 单位，缺省回退为 `1`），赋值给 `showType` 控制 `xhy-form` 的 `:showPageRequired="Number(showType) === 2"` 等行为。；`query.applyType`：申请类型标识；当 `Number(applyType) === 12` 时置 `hasSettle = true`，改由 `getFormConfigMixin()` 拉取 `settleApplyForm` 作为 `formId` 并将 `showType` 置为 `'3'`。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/setDepartEx`） · 静态隐藏：`True`
- 静态路由已显式配置 `meta.hidden: true`，同时受 `getAddRoute` 对后端 `res.path` 的匹配逻辑控制，默认不在左侧导航菜单中展示。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- `<xhy-form>` 仅在 `v-if="formId"` 成立时渲染；在本路由下计算属性 `isDepartMode`（`this.$route.name === 'setDepartEx'`）恒为 `true`，因此传入 `:addfieldType="['depart', 'expand']"`、`:isRefField="false"`、`:addMemberFieldShowTip="false"`。
- 插槽内的「会员字段」按钮受 `v-if="!isDepartMode"` 与 `v-if="!hasSettle"` 双重控制，「等级设置」按钮受 `v-if="!isDepartMode"` 与 `v-if="formId"` 控制——在 `/user/setDepartEx` 路由下两项入口均不渲染。
- 共享组件内「等级设置」弹窗中的「分支机构」下拉框仅在 `v-if="$independentBranch"`（开启独立运营分会）时渲染，且仅过滤 `branchType * 1 === 1` 的分支机构。
- 「添加入会字段」弹窗中候选字段多选区按 `v-if="allFields.length"` 与 `v-else`（「暂无数据」）切换展示。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：9 · 观测鉴权级别：`allowlist`, `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页在契约中关联的 9 个后端接口均位于 `xhy-api` 服务：其中省市区及国际区号查询接口（`/admin/region/regionList`、`/admin/region/allAreaMobileCode`）允许匿名白名单访问（`allowlist`），其余 7 个表单配置、标签分组、会员职务及入会字段/等级配置接口均经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：解析 `query` 参数；仅在 `Number(applyType) === 12`（`hasSettle`）时调用 `getFormConfigMixin()`；仅在 `!this.isDepartMode` 时调用 `getJobList()` → 读取 `applyType`、`memberType`、`formId`：若 `hasSettle` 为真则调用 `requestDataMixins.getFormConfigMixin()`（优先读 Vuex `requestDataObj.formConfig`，未命中时经 `RequestCacheDecorator` 请求 `getFormConfig`）取 `settleApplyForm` 作为 `formId`，否则直接使用 `query.formId` 并挂载共享组件 `xhy-form`（`comp__components__xhyForm__xhyForm`）；在共享组件的非退会模式（`!isDepartMode`）下还会初始化调用 `getJobList()` 拉取会员等级列表 `memberJobList`。（覆盖 `callId`: user__setDepartEx__c001__getFormConfig, user__setDepartEx__c007__memberJobList）；结果：确定 `formId` 与 `showType`，当 `formId` 非空时渲染 `xhy-form` 执行退会表单字段可视化配置；在非退会模式下同步初始化候选会员等级 `allJobList`。 （证据：`src/views/member/audit/setJoinEx.vue#L3-L6`, `src/views/member/audit/setJoinEx.vue#L202-L223`, `src/views/member/audit/setJoinEx.vue#L262-L273`, `src/common/mixins/requestDataMixins.js#L27-L37`）
2. **[mixin_hook]** 条件：局部混入 `src/common/mixins/requestDataMixins.js` 提供的缓存字典读取能力；仅在对应方法被调用且 Vuex 缓存未命中时发起实际请求 → 提供 `getAreaPhoneMixin`（调用 `getPhoneArea`）、`getRegionListMixin`（当 `state.regionList` 为空时调用 `regionList`）与 `getMemberLabelListMixin`（调用 `getTagGroupList`），均经 `RequestCacheDecorator(..., { cacheTimeSec: 1 })` 防并发重复请求并将结果回填至 Vuex（`REQUEST_DATA_Obj` / `regionList`）。（覆盖 `callId`: user__setDepartEx__c002__getPhoneArea, user__setDepartEx__c003__regionList, user__setDepartEx__c004__getTagGroupList）；结果：为表单组件与页面复用逻辑按需提供国际区号、省市区及会员标签分组的 Vuex 级字典缓存。 （证据：`src/views/member/audit/setJoinEx.vue#L97-L102`, `src/common/mixins/requestDataMixins.js#L40-L86`）

## 四、用户核心交互流

### 复用组件内的申请等级设置（切换分会、新增及删除可申请等级）（`manage_apply_jobs_in_shared_component`）
- **触发入口**：`等级设置 -> 分支机构下拉 / 选择等级 -> 确定 / 等级标签关闭图标` / `@click.stop="setUpdateNoteVis" / @change="handleChangeBranch" / @click="choseDialog" / @click="confirmChoseJob()" / @close="handleClose(item)"`（`src/views/member/audit/setJoinEx.vue#L14-L62`）
- **前置条件**：入口按钮受 `v-if="!isDepartMode"` 与 `v-if="formId"` 控制：在 `/user/setDepartEx` 退会模式下不展示，仅在共享组件 `setJoinEx.vue` 用于非退会路由时可触发。；「分支机构」筛选下拉仅在 `v-if="$independentBranch"` 成立时显示。；确认添加等级前必须至少勾选一个等级（`choseJobs.length > 0`）；删除等级需通过 `$confirm` 二次确认。
  1. 条件：点击「等级设置」打开弹窗或切换独立分会下拉（`handleChangeBranch`）时 → 并行调用 `getJobList()`（`memberJobList`）与 `getApplyJobs()`（`applyJobs`），按当前 `branchId`、`showType` 拉取全部候选等级与当前已配置申请等级。（`callId`: user__setDepartEx__c007__memberJobList, user__setDepartEx__c008__applyJobs） → 结果：更新 `allJobList` 与 `applyJobList`，并通过计算属性 `choseJobList` 过滤出尚未添加且匹配会员类型的可选等级。 （`src/views/member/audit/setJoinEx.vue#L189-L199`, `src/views/member/audit/setJoinEx.vue#L252-L285`）
  2. 条件：点击「选择等级」并勾选 `choseJobs` 后点击「确定」（未勾选则警告「请选择等级！」） → 调用 `confirmChoseJob()` 将逗号拼接的 `jobIds`、`showType`、`branchId` 提交至 `updateApplyJobs`；返回 `errno === 0` 时关闭选择弹窗并重新调用 `getApplyJobs()`。（`callId`: user__setDepartEx__c006__updateApplyJobs, user__setDepartEx__c008__applyJobs） → 结果：新增申请等级生效并刷新弹窗内已选等级标签列表。 （`src/views/member/audit/setJoinEx.vue#L232-L250`）
  3. 条件：点击已配置等级标签关闭按钮并确认 `$confirm` 弹窗后 → 调用 `handleClose(row)` 提交 `deleteApplyJob`（`jobId`、`showType`、`branchId`）；返回 `errno === 0` 时重新调用 `getApplyJobs()`。（`callId`: user__setDepartEx__c005__deleteApplyJob, user__setDepartEx__c008__applyJobs） → 结果：移除目标申请等级并同步刷新已配置列表。 （`src/views/member/audit/setJoinEx.vue#L226-L231`）

### 复用组件内「添加入会字段」弹窗批量提交字段（`add_apply_fields_dialog`）
- **触发入口**：`添加入会字段弹窗「确 定 / 取 消」` / `@click="addFields" / @click="closeAddFields"`（`src/views/member/audit/setJoinEx.vue#L64-L82`）
- **前置条件**：弹窗 `addFieldsVis` 处于打开状态；点击「确 定」前必须至少勾选一项字段（`allFieldsVal.length > 0`）。
  1. 条件：点击「确 定」且 `allFieldsVal.length > 0` 时（未勾选则警告「请至少选择一项进行添加！」） → 调用 `addFields()` 携带 `shId`、`fieldIds`（逗号拼接）、`memberType: this.showType` 与 `fieldType` 提交 `addApplyField`；成功时关闭弹窗并调用 `$refs.xhyFormRef.getConfigList()` 刷新 `xhy-form` 配置（点击「取 消」则清空勾选、关闭弹窗并刷新 `xhyFormRef.getConfigList()`）。（`callId`: user__setDepartEx__c009__addApplyField） → 结果：所选字段添加至表单配置并刷新共享表单设计器视图。 （`src/views/member/audit/setJoinEx.vue#L287-L306`）

### 复用组件内跳转会员字段管理页（`navigate_to_member_field_config`）
- **触发入口**：`会员字段` / `@click="goMemberForm()"`（`src/views/member/audit/setJoinEx.vue#L8-L12`）
- **前置条件**：受 `v-if="!isDepartMode"` 与 `v-if="!hasSettle"` 控制，在 `/user/setDepartEx` 退会模式下不渲染。
  1. 条件：非退会模式且非企业入驻模式下点击「会员字段」按钮时 → 调用 `goMemberForm()` 执行 `this.$router.push({ path: '/user/MemberField' })`。 → 结果：跳转至会员字段配置页（`/user/MemberField`）。 （`src/views/member/audit/setJoinEx.vue#L308-L310`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__setDepartEx__c001__getFormConfig` | getFormConfigMixin | `GET /admin/chamberConfig/formConfig` | `2d634e51ae...` | if (resData) return resData; | `src/common/mixins/requestDataMixins.js#L33` |
| `user__setDepartEx__c002__getPhoneArea` | getAreaPhoneMixin | `GET /admin/region/allAreaMobileCode` | `1f61a3cfba...` | if (resData) return resData; | `src/common/mixins/requestDataMixins.js#L46` |
| `user__setDepartEx__c003__regionList` | getRegionListMixin | `GET /admin/region/regionList` | `c5a9e598ea...` | else of if (this.$store.state.regionList.length) | `src/common/mixins/requestDataMixins.js#L59` |
| `user__setDepartEx__c004__getTagGroupList` | getMemberLabelListMixin | `GET /admin/tag/groupList` | `27d8d26078...` | if (resData) return resData; | `src/common/mixins/requestDataMixins.js#L77-L81` |
| `user__setDepartEx__c005__deleteApplyJob` | handleClose | `POST /admin/job/deleteApplyJob` | `f5a47fcde5...` | - | `src/views/member/audit/setJoinEx.vue#L228` |
| `user__setDepartEx__c006__updateApplyJobs` | 确定 | `POST /admin/job/updateApplyJobs` | `9f2eb01469...` | if (!this.choseJobs.length) return this.$message.warning('请选择等级！') | `src/views/member/audit/setJoinEx.vue#L239-L243` |
| `user__setDepartEx__c007__memberJobList` | getJobList | `GET /admin/job/listV2` | `ec6caabed9...` | - | `src/views/member/audit/setJoinEx.vue#L263-L269` |
| `user__setDepartEx__c008__applyJobs` | getApplyJobs | `GET /admin/job/applyJobs` | `9798cdb33f...` | - | `src/views/member/audit/setJoinEx.vue#L276-L280` |
| `user__setDepartEx__c009__addApplyField` | 确 定 | `POST /admin/form/addApplyField` | `34c4ee9862...` | if(!this.allFieldsVal.length) return this.$message.warning('请至少选择一项进行添加！') | `src/views/member/audit/setJoinEx.vue#L295` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__xhyForm`（`src/components/xhyForm/xhyForm.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `user__MemberField`（参数：无，`src/views/member/audit/setJoinEx.vue#L309`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyForm__xhyForm`：当 `formId` 有效时挂载共享表单设计器组件 `xhy-form`，退会模式下配置 `addfieldType=['depart', 'expand']`、`isRefField=false` 以管理退会申请字段。（`src/views/member/audit/setJoinEx.vue#L3-L17`）
- **[vuex_write]** `commit:REQUEST_DATA_Obj / regionList`：经 `requestDataMixins.js` 拉取表单配置、国际区号、省市区或标签分组后，写入 Vuex 全局字典缓存。（`src/common/mixins/requestDataMixins.js#L35`, `src/common/mixins/requestDataMixins.js#L48`, `src/common/mixins/requestDataMixins.js#L61`, `src/common/mixins/requestDataMixins.js#L84`）
- **[api_mutation]** `POST /admin/job/updateApplyJobs`：在共享组件非退会模式下新增可申请的会员等级。（`src/views/member/audit/setJoinEx.vue#L239-L243`）
- **[api_mutation]** `POST /admin/job/deleteApplyJob`：在共享组件非退会模式下删除已配置的申请会员等级。（`src/views/member/audit/setJoinEx.vue#L228`）
- **[api_mutation]** `POST /admin/form/addApplyField`：批量添加申请表单字段并刷新 `xhy-form`。（`src/views/member/audit/setJoinEx.vue#L295-L299`）
- **[route_navigation]** `user__MemberField`：共享组件在非退会且非入驻模式下点击「会员字段」跳转至 `/user/MemberField`。（`src/views/member/audit/setJoinEx.vue#L308-L310`）

- **边界/异常**：直接访问 `/user/setDepartEx` 且未传 `query.formId`（同时 `applyType !== 12`） → `this.formId` 为 `undefined`，`<xhy-form v-if="formId">` 不会挂载渲染，页面呈空白状态。（`src/views/member/audit/setJoinEx.vue#L3`, `src/views/member/audit/setJoinEx.vue#L203-L212`）
- **边界/异常**：页面与入会字段配置共用 `setJoinEx.vue`，在 `/user/setDepartEx` 下 `isDepartMode === true` → 「会员字段」按钮与「等级设置」按钮均被 `v-if="!isDepartMode"` 隐藏，`created` 中亦跳过 `getJobList()`；此外「添加入会字段」弹窗（`addFieldsVis`）在当前文件中无触发打开入口，均属于复用组件遗留或跨路由共享逻辑。（`src/views/member/audit/setJoinEx.vue#L8-L16`, `src/views/member/audit/setJoinEx.vue#L64`, `src/views/member/audit/setJoinEx.vue#L172`, `src/views/member/audit/setJoinEx.vue#L186-L188`, `src/views/member/audit/setJoinEx.vue#L222`）
- **边界/异常**：`created()` 中 `showType` 赋值顺序 → 先判断 `if (this.chamberTypeMixin === 2) this.showType = '2'`，紧接着被下一行 `this.showType = memberType || 1` 无条件覆盖（仅当 `hasSettle` 为真时再设为 `'3'`）。（`src/views/member/audit/setJoinEx.vue#L214-L220`）

## 八、待核实项与不确定性

- 无显式不确定项。
