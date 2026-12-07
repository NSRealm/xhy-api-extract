# `/user/memberOfferView` — 会员管理 > 任职视图

- **`pageId`**：`user__memberOfferView` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/member/memberOffer/memberOfferView.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`, `FE-CACHE-01`
- **源码证据**：`src/router/index.js#L1322-L1330`

## 一、页面概览

该页面为「会员管理 / 任职视图」详情与编辑页（`/user/memberOfferView`），静态路由配置 `meta.hidden: true` 且受后端 `res.path` 控制左侧菜单显隐，但路由守卫 `beforeEach` 不按 `res.path` 拦截 URL 直达，已登录管理员可携带 `id` 直接访问。首屏调用 `GET /admin/memberOffer/offerDetail` 与 `GET /admin/job/listV2` 加载任职档案、关联身份与动态表单，左侧通过 `comp__components__xhyForm__multForm__multForm` 展示并按权限行内编辑表单，右侧通过 `comp__components__aboutMember__memberView__memberCert` 展示任职证书；支持生成任职编号（`POST /admin/memberOffer/getCurrentOfferNo` 与 `POST /admin/memberOffer/updateOfferNo`）、修改关联会籍（`comp__components__util__choseMemberUser` + `POST /admin/memberOffer/updateOfferLink`）、转会（`comp__components__aboutMember__migrateMemberVis`）、更换任职人员（`comp__components__aboutMember__currentOfferUser`）、切换生日阴历标记（`POST /admin/user/updateDelegateBirthdayLunar`）、导出信息表（`GET /admin/memberOffer/exportOfferInfo`）及跳转关联会员/单位视图（`/user/memberView`、`/user/companyView`；脚本中另保留未绑定的 `/user/industry` 跳转方法）。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 任职视图」（`/user/memberOfferView`），静态路由标记 `meta.hidden: true`，通常由任职列表或添加任职页携带 `query.id` 跳转进入。
- **URL 参数**：`query.id`：任职记录 ID（赋值给 `offerId`，用于请求 `getOfferDetail` 以及后续编号生成、会籍关联、转会、换人与导出）。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/memberOfferView`） · 静态隐藏：`True`
- 静态路由已设置 `meta.hidden: true`，且在 `getAddRoute` 中按后端返回的 `res.path` 是否包含 `/user/memberOfferView` 计算左侧菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部头像在 `v-if="memberLogo"` 时显示可预览图片，否则在 `v-else-if="memberName"` 时显示姓氏头像；当 `v-if="!indentityList.length"` 时展示「非会员」标签。
- 编辑关联会籍图标按钮、顶部「更换任职人员」按钮（同时要求 `v-if="offerSource === '单位会员'"`）、转会编辑图标按钮及任职编号「生成」按钮（同时要求 `v-if="!hasOfferNo(item || memberNoItem)"`）均受 `v-perm="'memberOfferList.edit'"` 权限指令控制。
- 动态表单 `multForm`（`v-if="formPages.length"`）及生日「阴历」开关 `el-switch` 受 `:disabled="!$perm('memberOfferList.edit')"` 控制；`handleForm()` 强制将 `flag === 24` 页中的 `branchId` 字段设为 `disabled = true`（改分会需走转会弹窗）。
- 个人信息页顶部提示区 `pageTop-26` 仅在 `v-if="showOfferUserTip"`（`!!offerSource && canEditOffer`）时渲染；内嵌「更换任职人员」链接仅在 `v-if="canReplaceOfferUser"`（`offerSource === '单位会员' && canEditOffer`）时显示，否则提示需先离任再新增。
- 右侧证书卡片组件 `member-cert` 仅在 `v-if="memberType"` 时渲染。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：11 · 观测鉴权级别：`allowlist`, `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接调用及混入 `requestDataMixins` 涉及的 11 个后端接口均位于 `xhy-api` 服务，其中任职查询、修改、编号生成、导出等业务接口经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token，静态地区/区号字典接口处于后端 `allowlist`；所有请求由全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：当 `query.id` 非空（`if (this.offerId)`）时 → 读取并清理 `sessionStorage.getItem('memberView-rep')`（若存在则预置 `memberType = 2`、`offerSource = '单位会员'`），过滤 `branchListMixin` 构建分会列表，随后执行 `requestDetail()` 调用 `getOfferDetail` 拉取任职详情、关联身份 `indentityList`、证书参数与表单页结构。（覆盖 `callId`: user__memberOfferView__c008__getOfferDetail）；结果：填充 `offerSource`、`memberType`、`companyId`、`userId`、`memberInfo`、`indentityList`、`isLunarCalendar` 等核心状态。 （证据：`src/views/member/memberOffer/memberOfferView.vue#L206-L221`, `src/views/member/memberOffer/memberOfferView.vue#L370-L389`）
2. **[created]** 条件：在 `getOfferDetail` 返回后（`requestDetail()` 内串联执行） → 调用 `getMemberJobList(this.memberInfo.branchId)` 携带 `shId`、`forbidden: false`、`type: 2`、`branchId: -1` 与对应 `branchType` 请求 `memberJobList`，随后经 `handleForm()` 禁用 `flag === 24` 页的 `branchId` 字段并渲染 `multForm` 与右侧 `member-cert`。（覆盖 `callId`: user__memberOfferView__c011__memberJobList）；结果：将职务选项写入 `optionMap.applyJob` 与 `optionMap.jobId`，展示多页任职表单与右侧任职证书面板。 （证据：`src/views/member/memberOffer/memberOfferView.vue#L44-L90`, `src/views/member/memberOffer/memberOfferView.vue#L390-L411`, `src/views/member/memberOffer/memberOfferView.vue#L451-L462`）
3. **[mixin_hook]** 条件：由本地混入 `requestDataMixins.js` 提供的公共字典方法（仅在被调用且对应 Vuex 缓存未命中时发起请求；本页脚本未直接调用以下 4 个混入方法） → `requestDataMixins` 向组件混入 `getFormConfigMixin`（`GET /admin/chamberConfig/formConfig`）、`getAreaPhoneMixin`（`GET /admin/region/allAreaMobileCode`）、`getRegionListMixin`（`GET /admin/region/regionList`）与 `getMemberLabelListMixin`（`GET /admin/tag/groupList`），均带 Vuex 缓存及 1 秒 `RequestCacheDecorator` 去重。（覆盖 `callId`: user__memberOfferView__c001__getFormConfig, user__memberOfferView__c002__getPhoneArea, user__memberOfferView__c003__regionList, user__memberOfferView__c004__getTagGroupList）；结果：为混入调用方提供带 Vuex 缓存的全局表单配置、国际区号、省市区及会员标签字典。 （证据：`src/views/member/memberOffer/memberOfferView.vue#L132`, `src/common/mixins/requestDataMixins.js#L27-L86`）

## 四、用户核心交互流

### 自动生成并保存任职编号（`generate_offer_no`）
- **触发入口**：`生成（任职编号字段旁）` / `@click="generateOfferNo(item || memberNoItem, configList)"`（`src/views/member/memberOffer/memberOfferView.vue#L68-L72`）
- **前置条件**：当前账号具备 `memberOfferList.edit` 权限且当前任职编号为空（`!hasOfferNo(item || memberNoItem)`）。；事件函数经 `debounce` 防抖，按钮附带 `v-prevent-re-click`。
  1. 条件：点击「生成」按钮时 → 从 `configList` 提取当前 `jobId`，调用 `getCurrentOfferNo` 传入 `shId`、`branchId`、`jobId`、`offerId` 向后端申请新任职编号。（`callId`: user__memberOfferView__c005__getCurrentOfferNo） → 结果：返回 `errno === 0` 且 `res.data` 非空时获取可用编号；否则弹出 warning 提示并中止。 （`src/views/member/memberOffer/memberOfferView.vue#L266-L276`）
  2. 条件：仅在 `getCurrentOfferNo` 成功返回非空 `res.data` 时 → 调用 `updateOfferNo` 传入 `shId`、`offerId`、`memberNo: res.data` 保存编号；成功后使用 `this.$set` 就地回填 `field.answerItems` 与 `field.answer` 并弹出成功提示。（`callId`: user__memberOfferView__c006__updateOfferNo） → 结果：持久化新任职编号并即时更新字段显示，隐藏「生成」按钮（无需整页刷新）。 （`src/views/member/memberOffer/memberOfferView.vue#L277-L287`）

### 修改任职关联会籍（`update_linked_member`）
- **触发入口**：`身份栏编辑图标 / 「修改会籍」弹窗「保存」` / `@click="editMember" / @change="handleChange" / @click="submitUpdate()"`（`src/views/member/memberOffer/memberOfferView.vue#L31-L33`, `src/views/member/memberOffer/memberOfferView.vue#L100-L113`）
- **前置条件**：打开弹窗入口受 `v-perm="'memberOfferList.edit'"` 控制。
  1. 条件：点击身份栏编辑图标时 → 打开「修改会籍」弹窗（`updateMemberVis = true`），通过共享组件 `chose-member-user` 搜索并选择目标会员，将选中 `memberId` 写入 `updateMemberId`。 → 结果：确认待绑定的目标会籍 `memberId`。 （`src/views/member/memberOffer/memberOfferView.vue#L100-L108`, `src/views/member/memberOffer/memberOfferView.vue#L289-L294`）
  2. 条件：点击弹窗「保存」时 → 调用 `updateOfferLink({ offerId, memberId: updateMemberId })` 保存关联关系，关闭弹窗并重新执行 `requestDetail()`（串联调用 `getOfferDetail` 与 `memberJobList`）刷新页面数据。（`callId`: user__memberOfferView__c007__updateOfferLink, user__memberOfferView__c008__getOfferDetail, user__memberOfferView__c011__memberJobList） → 结果：弹出「成功！」提示，更新身份列表、来源类型与表单详情。 （`src/views/member/memberOffer/memberOfferView.vue#L111`, `src/views/member/memberOffer/memberOfferView.vue#L295-L300`）

### 任职转会或更换单位会员任职人员（`transfer_branch_or_replace_offer_user`）
- **触发入口**：`分会字段旁编辑图标（转会）/ 更换任职人员` / `@click="transfer" / @click="replaceOfferUser"`（`src/views/member/memberOffer/memberOfferView.vue#L38`, `src/views/member/memberOffer/memberOfferView.vue#L52`, `src/views/member/memberOffer/memberOfferView.vue#L61-L65`）
- **前置条件**：两者均需要 `memberOfferList.edit` 权限；「更换任职人员」额外要求 `offerSource === '单位会员'` 且 `offerId` 存在。
  1. 条件：点击分会转会图标（`transfer`）时 → 将 `migrateMembersInBatchesVis` 设为 `true`，打开共享组件 `migrate-member-vis`（传入 `:selectedIds="[offerId]"` 与 `has-offer`）；完成后触发 `@migrateMembersInBatchesSure="migrateSuccess"`，通过 `this.$router.replace({ path: '/redirect' + fullPath, query: { id: this.offerId } })` 重载当前视图。 → 结果：完成任职分会/职务迁移并重新加载任职视图页。 （`src/views/member/memberOffer/memberOfferView.vue#L94-L95`, `src/views/member/memberOffer/memberOfferView.vue#L303-L316`）
  2. 条件：点击「更换任职人员」（`replaceOfferUser`）且 `offerId && offerSource === '单位会员'` 时 → 设置 `currentOfferInfo = { vis: true, offerId, currentUserId: userId }`，打开共享组件 `current-offer-user`；替换成功触发 `@changeOfferUserSuccess` 后通过 `this.$router.replace({ path: '/redirect' + fullPath, query: { id: this.offerId } })` 重载视图。 → 结果：仅替换该单位会员任职对应的 `user_id` 并重载展示新任职人资料。 （`src/views/member/memberOffer/memberOfferView.vue#L97-L98`, `src/views/member/memberOffer/memberOfferView.vue#L351-L367`）

### 切换生日阴历标记、导出任职信息表或返回（`toggle_birthday_lunar_and_export_info`）
- **触发入口**：`阴历开关 / 信息导出 / 返回` / `@change="changeDateType" / @click="infoExport()" / @click="returnBack()"`（`src/views/member/memberOffer/memberOfferView.vue#L39-L40`, `src/views/member/memberOffer/memberOfferView.vue#L74-L80`）
- **前置条件**：阴历开关需 `memberOfferList.edit` 权限；信息导出需通过 `$confirm('是否导出此信息表?')` 二次确认。
  1. 条件：切换生日「阴历」开关（`changeDateType`）时 → 调用 `updateDelegateBirthdayLunar` 提交 `userId` 与 `isLunarCalendar`（`1` 阴历 / `0` 阳历）；若返回非 0 `errno` 则弹出 warning 提示。（`callId`: user__memberOfferView__c009__updateDelegateBirthdayLunar） → 结果：更新当前任职人的生日历法标记。 （`src/views/member/memberOffer/memberOfferView.vue#L418-L425`）
  2. 条件：点击「信息导出」（`infoExport`）并确认弹窗后 → 携带 `shId` 与 `offerId` 调用 `exportOfferInfo`；返回 `errno === 0` 且存在 `res.data` 时通过 `window.location.href = res.data` 下载导出文件。（`callId`: user__memberOfferView__c010__exportOfferInfo） → 结果：触发浏览器下载任职信息表，或展示错误提示。 （`src/views/member/memberOffer/memberOfferView.vue#L435-L448`）
  3. 条件：点击「返回」（`returnBack`）时 → 执行 `mixin.js` 的 `returnBack()` 关闭当前页签并返回上一页。 → 结果：返回上游列表页。 （`src/views/member/memberOffer/memberOfferView.vue#L40`, `src/common/mixin.js#L423-L426`）

### 点击身份标签跳转关联会员视图或企业视图（`switch_related_identity_view`）
- **触发入口**：`顶部身份标签（`{{ item.identity }}`）` / `@click="handleIdentityClick(item)"`（`src/views/member/memberOffer/memberOfferView.vue#L20-L28`）
- **前置条件**：`indentityList` 非空。
  1. 条件：当 `item.identityType === 1` 时 → 调用 `this.$router.push({ path: '/user/memberView', query: { id: item.subjectId } })`。 → 结果：跳转至关联会员的会员视图详情页。 （`src/views/member/memberOffer/memberOfferView.vue#L471-L478`）
  2. 条件：当 `item.identityType === 2` 时 → 调用 `this.$router.push({ path: '/user/companyView', query: { id: item.subjectId } })`。 → 结果：跳转至关联单位视图详情页。 （`src/views/member/memberOffer/memberOfferView.vue#L479-L485`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__memberOfferView__c001__getFormConfig` | getFormConfigMixin | `GET /admin/chamberConfig/formConfig` | `2d634e51ae...` | if (resData) return resData; | `src/common/mixins/requestDataMixins.js#L33` |
| `user__memberOfferView__c002__getPhoneArea` | getAreaPhoneMixin | `GET /admin/region/allAreaMobileCode` | `1f61a3cfba...` | if (resData) return resData; | `src/common/mixins/requestDataMixins.js#L46` |
| `user__memberOfferView__c003__regionList` | getRegionListMixin | `GET /admin/region/regionList` | `c5a9e598ea...` | else of if (this.$store.state.regionList.length) | `src/common/mixins/requestDataMixins.js#L59` |
| `user__memberOfferView__c004__getTagGroupList` | getMemberLabelListMixin | `GET /admin/tag/groupList` | `27d8d26078...` | if (resData) return resData; | `src/common/mixins/requestDataMixins.js#L77-L81` |
| `user__memberOfferView__c005__getCurrentOfferNo` | <top_level> | `POST /admin/memberOffer/getCurrentOfferNo` | `d03cb5d2be...` | - | `src/views/member/memberOffer/memberOfferView.vue#L269-L274` |
| `user__memberOfferView__c006__updateOfferNo` | <top_level> | `POST /admin/memberOffer/updateOfferNo` | `47f38e8e3a...` | - | `src/views/member/memberOffer/memberOfferView.vue#L277` |
| `user__memberOfferView__c007__updateOfferLink` | 保存 | `POST /admin/memberOffer/updateOfferLink` | `14027a41bf...` | - | `src/views/member/memberOffer/memberOfferView.vue#L296` |
| `user__memberOfferView__c008__getOfferDetail` | requestDetail | `GET /admin/memberOffer/offerDetail` | `6d5d76c44e...` | - | `src/views/member/memberOffer/memberOfferView.vue#L371` |
| `user__memberOfferView__c009__updateDelegateBirthdayLunar` | el-switch | `POST /admin/user/updateDelegateBirthdayLunar` | `5bd7715540...` | - | `src/views/member/memberOffer/memberOfferView.vue#L419-L422` |
| `user__memberOfferView__c010__exportOfferInfo` | 信息导出 | `GET /admin/memberOffer/exportOfferInfo` | `ecd387a24a...` | - | `src/views/member/memberOffer/memberOfferView.vue#L440-L443` |
| `user__memberOfferView__c011__memberJobList` | getMemberJobList | `GET /admin/job/listV2` | `ec6caabed9...` | - | `src/views/member/memberOffer/memberOfferView.vue#L459` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__multForm__multForm`（`src/components/xhyForm/multForm/multForm.vue`，确定性：`conditional`）
  - `comp__components__aboutMember__memberView__memberCert`（`src/components/aboutMember/memberView/memberCert.vue`，确定性：`conditional`）
  - `comp__components__aboutMember__migrateMemberVis`（`src/components/aboutMember/migrateMemberVis.vue`，确定性：`conditional`）
  - `comp__components__aboutMember__currentOfferUser`（`src/components/aboutMember/currentOfferUser.vue`，确定性：`conditional`）
  - `comp__components__util__choseMemberUser`（`src/components/util/choseMemberUser.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `replace` → `'/redirect' + fullPath`（参数：id，`src/views/member/memberOffer/memberOfferView.vue#L311-L314`）
  - `replace` → `'/redirect' + fullPath`（参数：id，`src/views/member/memberOffer/memberOfferView.vue#L363-L366`）
  - `push` → `user__industry`（参数：无，`src/views/member/memberOffer/memberOfferView.vue#L429-L431`）
  - `push` → `user__memberView`（参数：id，`src/views/member/memberOffer/memberOfferView.vue#L475-L478`）
  - `push` → `/user/companyView`（参数：id，`src/views/member/memberOffer/memberOfferView.vue#L480-L483`）

## 七、副作用与异常边界

- **[storage_write]** `sessionStorage:memberView-rep`：`created()` 检测到 `sessionStorage` 中的 `memberView-rep` 标记后会立即执行 `removeItem` 清除。（`src/views/member/memberOffer/memberOfferView.vue#L210-L216`）
- **[shared_component_open]** `comp__components__aboutMember__migrateMemberVis`：点击分会转会按钮打开转会弹窗完成任职迁移。（`src/views/member/memberOffer/memberOfferView.vue#L94-L95`, `src/views/member/memberOffer/memberOfferView.vue#L303-L305`）
- **[shared_component_open]** `comp__components__aboutMember__currentOfferUser`：单位会员任职点击「更换任职人员」打开换人弹窗替换关联 `user_id`。（`src/views/member/memberOffer/memberOfferView.vue#L97-L98`, `src/views/member/memberOffer/memberOfferView.vue#L351-L358`）
- **[api_mutation]** `POST /admin/memberOffer/updateOfferNo`：保存新生成的任职编号。（`src/views/member/memberOffer/memberOfferView.vue#L277-L285`）
- **[api_mutation]** `POST /admin/memberOffer/updateOfferLink`：更新该任职记录关联的会籍 `memberId`。（`src/views/member/memberOffer/memberOfferView.vue#L295-L300`）
- **[api_mutation]** `POST /admin/user/updateDelegateBirthdayLunar`：更新任职人员的生日阴历/阳历标记。（`src/views/member/memberOffer/memberOfferView.vue#L418-L425`）
- **[file_export]** `GET /admin/memberOffer/exportOfferInfo`：确认导出后通过 `window.location.href = res.data` 下载任职信息表。（`src/views/member/memberOffer/memberOfferView.vue#L440-L446`）
- **[route_navigation]** `user__memberView`：点击 `identityType === 1` 的身份标签跳转至 `/user/memberView`。（`src/views/member/memberOffer/memberOfferView.vue#L474-L478`）
- **[route_navigation]** `user__industry`：脚本保留 `goIndustryList()` 跳转 `/user/industry`（当前模板未绑定触发入口）。（`src/views/member/memberOffer/memberOfferView.vue#L428-L432`）

- **边界/异常**：脚本中定义了 `goIndustryList()` 跳转 `/user/industry`，但模板未声明对应按钮或插槽 → 该方法属于保留代码，页面 UI 上当前无直接触发入口。（`src/views/member/memberOffer/memberOfferView.vue#L428-L432`）
- **边界/异常**：进入「修改会籍」弹窗未选择任何会员即点击「保存」，或 `updateOfferLink` 返回非 0 `errno` → `submitUpdate()` 未校验 `updateMemberId` 非空，且未判断 `updateOfferLink` 返回的 `errno` 即直接提示「成功！」并刷新详情。（`src/views/member/memberOffer/memberOfferView.vue#L295-L300`）
- **边界/异常**：生成任职编号时后端返回空的 `res.data` → 弹出 `生成失败，请检查编号规则或手动输入！` 警告并中止调用 `updateOfferNo`。（`src/views/member/memberOffer/memberOfferView.vue#L275-L276`）
- **边界/异常**：用户取消「信息导出」确认弹窗 → `this.$confirm(...).then(...)` 未附带 `.catch()`，取消时会产生未捕获的 Promise rejection。（`src/views/member/memberOffer/memberOfferView.vue#L435-L448`）

## 八、待核实项与不确定性

- 无显式不确定项。
