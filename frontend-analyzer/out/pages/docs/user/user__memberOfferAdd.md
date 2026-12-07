# `/user/memberOfferAdd` — 会员管理 > 添加任职

- **`pageId`**：`user__memberOfferAdd` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/member/memberOffer/memberOfferAdd.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`, `FE-CACHE-01`
- **源码证据**：`src/router/index.js#L1330-L1338`

## 一、页面概览

该页面为「会员管理 / 添加任职」表单页（`/user/memberOfferAdd`），静态路由配置 `meta.hidden: true` 且受后端 `res.path` 控制左侧菜单显隐，但路由守卫 `beforeEach` 不按 `res.path` 拦截 URL 直达，已登录管理员可直接访问。首屏从路由 `query` 读取默认 `branchId` 与 `memberType`，读取本地草稿缓存，调用 `GET /admin/job/listV2` 加载任职职务选项并通过 `requestDataMixins` 拉取 `GET /admin/chamberConfig/formConfig` 获取任职表单结构，挂载共享组件 `comp__components__util__choseMemberUser`（选择关联会籍）、`comp__components__xhyForm__multForm__multForm`（动态多页表单）与 `comp__components__util__fixedBottomBtn`；校验手机号后调用 `POST /admin/memberOffer/addOffer` 提交新增，并支持跳转行业管理（`/user/industry`）或在提交后跳转任职视图（`/user/memberOfferView`）。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 添加任职」（`/user/memberOfferAdd`），静态路由标记 `meta.hidden: true`，由任职列表等上游页面携带 `branchId` 与 `memberType` 跳转进入。
- **URL 参数**：`query.branchId`：默认归属分会 ID；未传时回退至 `this.branchIdMixin`，并在表单 `flag === 24` 页预填 `branchId` 字段默认值。；`query.memberType`：会员类型（乘 1 转为数值，默认 `1`），用于拼接草稿缓存键 `memberOfferAddDataCache-${memberType}` 及随提交参数写入 `member.memberType`。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/memberOfferAdd`） · 静态隐藏：`True`
- 静态路由已设置 `meta.hidden: true`，且在 `getAddRoute` 中按后端返回的 `res.path` 是否包含 `/user/memberOfferAdd` 计算左侧菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部「选择会籍」组件 `chose-member-user`、中间动态表单组件 `multForm` 及生日「阴历」开关 `el-switch` 均受 `:disabled="!$perm('memberOfferList.edit')"` 控制，无 `memberOfferList.edit` 权限时整体只读。
- 动态表单 `multForm` 仅在 `v-if="formPages.length"`（任职表单结构加载完成后）渲染；其 `flag-25-industryIds` 插槽提供「行业」跳转按钮，`flag-26-birthday` 插槽提供阴历/阳历开关。
- 底部 `fixed-bottom-btn` 中的「提 交」按钮受 `v-perm="'memberOfferList.edit'"` 权限指令控制，同时绑定 `v-prevent-re-click` 防重复提交与 `:loading="loading"`；「返 回」按钮无权限限制。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：6 · 观测鉴权级别：`allowlist`, `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接调用及混入 `requestDataMixins` 涉及的 6 个后端接口均位于 `xhy-api` 服务，其中业务写/读接口经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token，静态地区/区号等公共字典接口按后端策略处于 `allowlist`；所有请求由全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 解析 `query.branchId` 与 `query.memberType`，基于 `branchListMixin` 构建分会列表（剔除 `branchType === 3`），从 `xhyStorage` 读取草稿缓存 `memberOfferAddDataCache-${memberType}` 写入 `memberDataCache`，并调用 `getMemberJobList()` 按对应 `branchType` 请求 `memberJobList`（`type: 2, jobLevel: 0, branchId: -1`）。（覆盖 `callId`: user__memberOfferAdd__c005__memberJobList）；结果：将职务选项写入 `optionMap.jobId` 与 `optionMap.applyJob`，并准备已缓存的未提交草稿答案。 （证据：`src/views/member/memberOffer/memberOfferAdd.vue#L90-L106`, `src/views/member/memberOffer/memberOfferAdd.vue#L122-L124`, `src/views/member/memberOffer/memberOfferAdd.vue#L180-L197`）
2. **[created]** 条件：在 `getMemberJobList()` 完成后执行 `getMemberFields()` → 调用 `requestDataMixins` 的 `getFormConfigMixin()`（若 Vuex `requestDataObj.formConfig` 未命中则经 `RequestCacheDecorator` 请求 `getFormConfig`）获取 `offerForm` 表单 ID，随后通过 `FormUtils.getFormPageList({ formId })` 拉取动态表单页，并在 `flag === 24` 页中为 `branchId` 字段回填默认分会名称与值。（覆盖 `callId`: user__memberOfferAdd__c001__getFormConfig）；结果：填充 `formPages` 并渲染多页动态任职表单 `multForm`。 （证据：`src/views/member/memberOffer/memberOfferAdd.vue#L108`, `src/views/member/memberOffer/memberOfferAdd.vue#L134-L159`, `src/common/mixins/requestDataMixins.js#L27-L37`）
3. **[mixin_hook]** 条件：由本地混入 `requestDataMixins.js` 提供的公共字典方法（仅在被调用且对应 Vuex 缓存未命中时发起请求；本页脚本仅直接调用 `getFormConfigMixin`） → `requestDataMixins` 同时向组件注入 `getAreaPhoneMixin`（`GET /admin/region/allAreaMobileCode`）、`getRegionListMixin`（`GET /admin/region/regionList`）与 `getMemberLabelListMixin`（`GET /admin/tag/groupList`），均优先读取 Vuex 缓存，未命中时经 `RequestCacheDecorator(1s)` 请求后写回 Vuex。（覆盖 `callId`: user__memberOfferAdd__c002__getPhoneArea, user__memberOfferAdd__c003__regionList, user__memberOfferAdd__c004__getTagGroupList）；结果：在需要国际区号、省市区或会员标签字典且缓存缺失时按需加载并持久化到 Vuex。 （证据：`src/views/member/memberOffer/memberOfferAdd.vue#L50`, `src/common/mixins/requestDataMixins.js#L40-L86`）

## 四、用户核心交互流

### 选择关联会籍、切换归属分会并联动刷新职务选项（`select_member_and_change_branch`）
- **触发入口**：`选择会籍搜索框 / 表单内分会选择器 / 阴历开关` / `@change="changeMemberUser" / @changeBranchId="changeBranchId" / v-model="isLunarCalendar"`（`src/views/member/memberOffer/memberOfferAdd.vue#L5-L6`, `src/views/member/memberOffer/memberOfferAdd.vue#L11-L25`）
- **前置条件**：当前账号具备 `memberOfferList.edit` 权限（否则控件处于禁用状态）。
  1. 条件：在 `chose-member-user` 中选择或清空会籍时 → 执行 `changeMemberUser(val)`，将 `val?.memberId || ''` 写入 `offerMemberId`（提交时作为 `linkId`）。 → 结果：绑定或解除该任职记录关联的既有会员 ID。 （`src/views/member/memberOffer/memberOfferAdd.vue#L168-L170`）
  2. 条件：在 `multForm` 内切换分会触发 `changeBranchId(val, pageFirstId)` 时 → 更新 `memberBranchId = val`，调用 `getMemberJobList()`（若新分会的 `branchType` 与当前不同则重新请求 `memberJobList` 更新 `optionMap.jobId` / `optionMap.applyJob`），再调用 `this.$refs.memberFormPageRef.getJobIdOption(pageFirstId)` 联动刷新并清空表单中的职务选项。（`callId`: user__memberOfferAdd__c005__memberJobList） → 结果：表单职务下拉切换为新分会类型对应的职务列表。 （`src/views/member/memberOffer/memberOfferAdd.vue#L173-L197`）

### 跳转所属行业管理页（`navigate_to_industry_management`）
- **触发入口**：`行业` / `@click="goIndustryList"`（`src/views/member/memberOffer/memberOfferAdd.vue#L14-L16`）
- **前置条件**：表单存在 `flag-25-industryIds` 插槽字段。
  1. 条件：无条件 → 执行 `goIndustryList()`，调用 `this.$router.push('/user/industry')`；离开页面时 `beforeDestroy()` 若尚未提交（`!this.offerId`）会自动将当前表单答案写入 `xhyStorage` 草稿缓存。 → 结果：跳转至行业管理页面，并保留当前未提交的任职表单草稿。 （`src/views/member/memberOffer/memberOfferAdd.vue#L111-L119`, `src/views/member/memberOffer/memberOfferAdd.vue#L161-L165`）

### 校验并提交新增任职记录（`submit_new_member_offer`）
- **触发入口**：`提 交` / `@click="save()"`（`src/views/member/memberOffer/memberOfferAdd.vue#L30`）
- **前置条件**：当前账号具备 `memberOfferList.edit` 按钮权限。；`multForm.getPageAnswer(false)` 必须通过表单校验（返回值不为 `-1`）。；个人信息页（`flag === 26`）中的 `user.mobile` 手机号码不能为空。
  1. 条件：点击「提 交」后 → 调用 `memberFormPageRef.getPageAnswer(false)` 采集并校验各页答案，经 `FormUtils.convertFormPagesToFlagMap` 拆分出 `flag=24`（`member` 基本信息）与 `flag=26`（`user` 个人信息，附带 `isLunarCalendar`）；校验 `user.mobile` 非空（为空则警告并自动展开 `flag=26` 面板）。 → 结果：组装 `shId`、`user`、`member`、`linkId: offerMemberId || -1` 请求体。 （`src/views/member/memberOffer/memberOfferAdd.vue#L200-L238`）
  2. 条件：前端校验通过后执行 `addRequest(params)` → 开启 `loading`，移除本地草稿缓存（`xhyStorage.remove`），调用 `addOffer(params)` 创建任职记录。（`callId`: user__memberOfferAdd__c006__addOffer） → 结果：保存返回的 `offerId`，关闭 `loading` 并弹出成功确认框（仅显示「返回上级」按钮）。 （`src/views/member/memberOffer/memberOfferAdd.vue#L241-L253`）
  3. 条件：成功弹窗中点击「返回上级」或关闭弹窗时 → 点击「返回上级」执行 `returnBack()` 关闭页签并返回上一页；若关闭/取消弹窗（进入 `.catch()`）则跳转 `/user/memberOfferView?id=<offerId>` 并调用 `this.$router.go(0)` 强制刷新。 → 结果：完成新增后返回任职列表或进入新建任职的详情视图页。 （`src/views/member/memberOffer/memberOfferAdd.vue#L249-L264`, `src/common/mixin.js#L423-L426`）

### 点击返回关闭当前页签（`return_previous_page`）
- **触发入口**：`返 回` / `@click="returnBack()"`（`src/views/member/memberOffer/memberOfferAdd.vue#L31`）
- **前置条件**：无额外限制。
  1. 条件：无条件 → 执行 `mixin.js` 的 `returnBack()` 关闭当前页签并返回上一个路由；若未提交成功，`beforeDestroy` 会将当前填写内容暂存至 `xhyStorage`。 → 结果：返回上游页面并缓存未提交草稿。 （`src/views/member/memberOffer/memberOfferAdd.vue#L31`, `src/views/member/memberOffer/memberOfferAdd.vue#L111-L119`, `src/common/mixin.js#L423-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__memberOfferAdd__c001__getFormConfig` | getFormConfigMixin | `GET /admin/chamberConfig/formConfig` | `2d634e51ae...` | if (resData) return resData; | `src/common/mixins/requestDataMixins.js#L33` |
| `user__memberOfferAdd__c002__getPhoneArea` | getAreaPhoneMixin | `GET /admin/region/allAreaMobileCode` | `1f61a3cfba...` | if (resData) return resData; | `src/common/mixins/requestDataMixins.js#L46` |
| `user__memberOfferAdd__c003__regionList` | getRegionListMixin | `GET /admin/region/regionList` | `c5a9e598ea...` | else of if (this.$store.state.regionList.length) | `src/common/mixins/requestDataMixins.js#L59` |
| `user__memberOfferAdd__c004__getTagGroupList` | getMemberLabelListMixin | `GET /admin/tag/groupList` | `27d8d26078...` | if (resData) return resData; | `src/common/mixins/requestDataMixins.js#L77-L81` |
| `user__memberOfferAdd__c005__memberJobList` | getMemberJobList | `GET /admin/job/listV2` | `ec6caabed9...` | if (this.branchType === branchType) return; | `src/views/member/memberOffer/memberOfferAdd.vue#L193` |
| `user__memberOfferAdd__c006__addOffer` | addRequest | `POST /admin/memberOffer/addOffer` | `971eec0ad0...` | - | `src/views/member/memberOffer/memberOfferAdd.vue#L245` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__util__choseMemberUser`（`src/components/util/choseMemberUser.vue`，确定性：`conditional`）
  - `comp__components__xhyForm__multForm__multForm`（`src/components/xhyForm/multForm/multForm.vue`，确定性：`conditional`）
  - `comp__components__util__fixedBottomBtn`（`src/components/util/fixedBottomBtn.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `push` → `user__industry`（参数：无，`src/views/member/memberOffer/memberOfferAdd.vue#L162-L164`）
  - `push` → `user__memberOfferView`（参数：id，`src/views/member/memberOffer/memberOfferAdd.vue#L256-L261`）
  - `go` → `0`（参数：无，`src/views/member/memberOffer/memberOfferAdd.vue#L262`）

## 七、副作用与异常边界

- **[storage_write]** `xhyStorage:memberOfferAddDataCache-${memberType}`：未提交离开页面时在 `beforeDestroy` 中通过 `xhyStorage.set` 保存草稿，发起 `addOffer` 提交前通过 `xhyStorage.remove` 清除草稿。（`src/views/member/memberOffer/memberOfferAdd.vue#L111-L127`, `src/views/member/memberOffer/memberOfferAdd.vue#L244`）
- **[api_mutation]** `POST /admin/memberOffer/addOffer`：创建新的会员任职档案及关联的用户与会员信息。（`src/views/member/memberOffer/memberOfferAdd.vue#L245-L269`）
- **[route_navigation]** `user__industry`：点击行业插槽按钮跳转至 `/user/industry`。（`src/views/member/memberOffer/memberOfferAdd.vue#L161-L165`）
- **[route_navigation]** `user__memberOfferView`：新增成功后关闭确认框（进入 `.catch()`）会跳转至 `/user/memberOfferView?id=<offerId>` 并执行 `router.go(0)`。（`src/views/member/memberOffer/memberOfferAdd.vue#L255-L263`）

- **边界/异常**：提交前未填写个人信息中的手机号码（`!user.mobile`） → 拦截提交并弹出 `请填写个人信息手机号码！` 警告，同时自动展开 `flag === 26` 的个人信息面板定位输入区。（`src/views/member/memberOffer/memberOfferAdd.vue#L225-L229`）
- **边界/异常**：`addOffer` 请求在提交失败后抛出异常 → 因 `removeMemberDataCache()` 在发包前已执行，提交失败会导致本地草稿缓存被提前清空（若不退出页面则表单内存值仍在，关闭页面时会在 `beforeDestroy` 重新写入）。（`src/views/member/memberOffer/memberOfferAdd.vue#L244-L269`）
- **边界/异常**：在 `multForm` 内切换至与原分会 `branchType` 相同的另一个分会 → `getMemberJobList()` 命中 `if (this.branchType === branchType) return;` 短路，复用已有 `optionMap.jobId` 不重复请求 `memberJobList`。（`src/views/member/memberOffer/memberOfferAdd.vue#L180-L183`）

## 八、待核实项与不确定性

- 无显式不确定项。
