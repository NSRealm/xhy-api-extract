# `/user/MemberAdd` — 会员管理 > 添加会员

- **`pageId`**：`user__MemberAdd` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/member/memberList/memberAdd.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`, `FE-CACHE-01`
- **源码证据**：`src/router/index.js#L1199-L1207`

## 一、页面概览

「添加会员」页（/user/MemberAdd）为隐藏路由页，通过上游页面携带 query 参数 memberType（1=个人会员、2=单位会员）与 branchId 进入，用于按多页动态表单录入并创建新会员。页面在左侧菜单中静态隐藏且受后端 res.path 菜单规则控制，但已登录用户可直接通过 URL 访问，无额外 adminPerm 路由拦截。页面依赖 multForm、form-list 与 fixed-bottom-btn 共享组件完成多页表单录入、联络人增删与缓存恢复，并在提交时调用 /admin/user/showMemberInfo（独立运营单位会员查重）与 /admin/user/createMember 创建会员，支持跳转行业管理页（user__industry）及添加成功后的会员视图页（user__memberView）。

## 二、四层权限与入口约束

- **访问入口**：由会员列表等上游页面跳转进入 /user/MemberAdd（常携带 query 参数 memberType 与 branchId），不在左侧导航菜单直接展示。
- **URL 参数**：query.branchId：目标会员默认所属分会 ID，缺省时回退到 mixin 中的 branchIdMixin（localStorage branchId）；query.memberType：会员类型（1=个人会员，2=单位会员），缺省或非法值时默认按 1（个人会员）处理

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/MemberAdd`） · 静态隐藏：`True`
- 路由配置静态声明 meta.hidden: true，因此不展示在左侧导航菜单中
- 左侧导航显隐受后端 res.path 匹配 /user/MemberAdd 计算 meta.hidden 控制（仅控制菜单是否显示，不影响路由注册）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 免登录白名单内，进入前须通过登录态校验，未登录时重定向至 /login
- 登录后动态路由经 router.addRoutes 全量注册，beforeEach 不按 res.path 拦截 URL 直达，且本路由无 meta.adminPerm 级别限制、无 proRouter 物理裁剪，已登录用户可凭 URL 直达

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部「展现方式」表单项仅在 memberType === 2（单位会员）时显示，其下拉选择器在 memberType === 1 || !$perm('memberList.edit') 时禁用
- 多页表单 multForm、生日「阴历」el-switch、联络人分类 el-select 以及联络人子表单 form-list 均受 :disabled="!$perm('memberList.edit')" 控制
- 会员代表人说明区块（v-slot:representative）与联络人管理区域（v-slot:contactInfoPage）仅在 memberType === 2 时渲染；当 contactUserList 为空时显示「暂无联络人」
- 底部主操作按钮（「下一步」/「提 交」）受 v-perm="'memberList.edit'" 指令控制显隐
- 独立运营开关 this.$independentBranch 控制三项业务约束：独立运营且为单位会员时启用单位名称查重（independentCompanyMemberMode）；独立运营时会员等级最多可选 3 项、非独立运营限选 1 项（memberJobMultipleLimit）；非独立运营时切换分会不重新拉取等级且等级固定按总会 branchId=0 获取

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：9 · 观测鉴权级别：`allowlist`, `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：共关联 9 条 xhy-api 后端接口契约，观察到 allowlist 与 Spring Security Token 鉴权（org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager）两类鉴权级别；前端通过 Axios 全局拦截器统一附加 Authorization、X-CONSOLE-VERSION、公共参数 shId/branchId 及 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 读取路由 query 中的 branchId 与 memberType，组装本地 branchList（总会 + 排除 branchType===3 的分会列表），调用 getMemberDataCache 从 xhyStorage 恢复草稿缓存 memberAddDataCache-${memberType}，若为单位会员则从 localStorage 读取默认 showType（默认 2），并确定 memberBranchId。；结果：完成会员类型、默认展现方式、所属分会及历史草稿缓存的基础状态初始化。 （证据：`src/views/member/memberList/memberAdd.vue#L188-L202`, `src/views/member/memberList/memberAdd.vue#L231-L241`）
2. **[created]** 条件：无条件 → 调用 getMemberJobList 按独立运营模式确定 targetBranchId（非独立运营固定取 0，独立运营取 memberBranchId），先后请求 /admin/job/listV2 与 /admin/job/applyJobs 获取当前会员类型的可选等级及申请职务列表。（覆盖 `callId`: user__MemberAdd__c006__memberJobList, user__MemberAdd__c007__applyJobs）；结果：将返回结果写入 optionMap.jobId 与 optionMap.applyJob，供 multForm 下拉选项使用。 （证据：`src/views/member/memberList/memberAdd.vue#L203`, `src/views/member/memberList/memberAdd.vue#L347-L367`）
3. **[created]** 条件：无条件（其中 getFormConfigMixin 仅在 Vuex requestDataObj.formConfig 缓存未命中时实际发起网络请求） → 调用 getMemberFields，先通过 requestDataMixins 的 getFormConfigMixin 拉取 /admin/chamberConfig/formConfig 拿到个人/单位会员对应的 formId，再经 FormUtils.getFormPageList 拉取分页表单定义；随后执行 getMemberFieldList 回填默认分会并按后端 createMember 校验规则重置字段必填项（分会、等级、单位名称或个人/联络人手机号），并提取 flag===27 的联络人字段模板到 contactsFields，驱动 multForm 与 fixed-bottom-btn 渲染。（覆盖 `callId`: user__MemberAdd__c001__getFormConfig）；结果：渲染多页动态表单 formPages，并通过 formPages 监听器同步底部按钮显示「下一步」或「提 交」。 （证据：`src/views/member/memberList/memberAdd.vue#L15-L20`, `src/views/member/memberList/memberAdd.vue#L75-L80`, `src/views/member/memberList/memberAdd.vue#L158-L171`, `src/views/member/memberList/memberAdd.vue#L205`, `src/views/member/memberList/memberAdd.vue#L251-L293`, `src/views/member/memberList/memberAdd.vue#L310-L315`, `src/common/mixins/requestDataMixins.js#L27-L37`）
4. **[created]** 条件：仅在 this.memberType === 2 且 contactTagList 为空时 → 调用 getContactTagList 请求 /admin/classification/getList（type=10, page=1, size=10000）获取联络人分类列表。（覆盖 `callId`: user__MemberAdd__c005__classificationList）；结果：errno===0 时填充 contactTagList，供单位会员联络人分类下拉选择。 （证据：`src/views/member/memberList/memberAdd.vue#L206`, `src/views/member/memberList/memberAdd.vue#L296-L308`）
5. **[mixin_hook]** 条件：仅在运行期调用本地混入 requestDataMixins 的其余字典拉取方法且对应 Vuex 缓存未命中时（memberAdd.vue 入口代码仅直接调用 getFormConfigMixin，以下三项由混入提供按需能力） → 通过 requestDataMixins 提供 getAreaPhoneMixin（/admin/region/allAreaMobileCode）、getRegionListMixin（/admin/region/regionList）与 getMemberLabelListMixin（/admin/tag/groupList），未命中缓存时经 RequestCacheDecorator(cacheTimeSec: 1) 请求后端并回填 Vuex。（覆盖 `callId`: user__MemberAdd__c002__getPhoneArea, user__MemberAdd__c003__regionList, user__MemberAdd__c004__getTagGroupList）；结果：缓存命中直接复用 Vuex 数据，未命中时拉取后写入 Vuex 的 requestDataObj 或 regionList。 （证据：`src/views/member/memberList/memberAdd.vue#L101`, `src/common/mixins/requestDataMixins.js#L40-L86`）

## 四、用户核心交互流

### 独立运营模式下切换分会并刷新会员等级选项（`flow_change_branch_id`）
- **触发入口**：`multForm 分会字段变更（@changeBranchId）` / `@changeBranchId="changeBranchId"`（`src/views/member/memberList/memberAdd.vue#L15-L17`）
- **前置条件**：具备 memberList.edit 权限（表单未禁用）；当前协会开启独立运营分会（this.$independentBranch 为真）
  1. 条件：仅在 this.$independentBranch 为真时（非独立运营直接 return） → 更新 memberBranchId 为新选分会 ID，调用 getMemberJobList 重新请求该分会的 /admin/job/listV2 与 /admin/job/applyJobs，再调用子组件 ref 方法 memberFormPageRef.getJobIdOption(pageFirstId) 刷新并重置等级字段选项。（`callId`: user__MemberAdd__c006__memberJobList, user__MemberAdd__c007__applyJobs） → 结果：更新 optionMap.jobId、optionMap.applyJob 并同步刷新 multForm 内职务等级下拉选项。 （`src/views/member/memberList/memberAdd.vue#L338-L367`）

### 单位会员管理联络人（新增/删除/跳转分类管理）（`flow_manage_contacts`）
- **触发入口**：`添加联络人 / 删除 / 联络人分类` / `@click="addContactUserList" / @click.stop="delContactUser(item, index)" / router-link to /user/contactsTag`（`src/views/member/memberList/memberAdd.vue#L40-L56`）
- **前置条件**：memberType === 2（单位会员模式）；编辑联络人字段需具备 memberList.edit 权限
  1. 条件：用户点击「添加联络人」时 → 生成唯一 webId，深拷贝 contactsFields 作为表单项数据推入 contactUserList 并默认展开对应折叠面板，面板内通过 form-list 组件渲染联络人字段表单。 → 结果：新增一条可展开填写的联络人折叠项。 （`src/views/member/memberList/memberAdd.vue#L45-L70`, `src/views/member/memberList/memberAdd.vue#L317-L325`）
  2. 条件：用户点击某条联络人「删除」并在确认弹窗点击确定时 → 弹出 this.$confirm 确认框后，从 contactUserList 中移除对应索引项。 → 结果：本地删除该联络人草稿项。 （`src/views/member/memberList/memberAdd.vue#L54-L56`, `src/views/member/memberList/memberAdd.vue#L326-L329`）
  3. 条件：用户点击「联络人分类」按钮时 → 通过 router-link 跳转至 /user/contactsTag 联络人分类管理页。 → 结果：路由切换至联络人分类管理页面。 （`src/views/member/memberList/memberAdd.vue#L41-L43`）

### 跳转行业管理页（`flow_go_industry_list`）
- **触发入口**：`行业` / `@click="goIndustryList"`（`src/views/member/memberList/memberAdd.vue#L21-L23`）
- **前置条件**：formPages 已加载并包含 flag-25-industryIds 插槽字段
  1. 条件：无条件 → 调用 this.$router.push 跳转至 /user/industry（user__industry）。 → 结果：进入行业列表配置页。 （`src/views/member/memberList/memberAdd.vue#L331-L335`）

### 分步翻页或校验并提交创建会员（`flow_step_and_submit_member`）
- **触发入口**：`{{ memberFormIsLastTab ? '提 交' : '下一步' }}` / `@click="onMemberFormPrimary"`（`src/views/member/memberList/memberAdd.vue#L77`）
- **前置条件**：用户具备 memberList.edit 权限（v-perm="'memberList.edit'"）；未处于 loading 提交中状态（并带 v-prevent-re-click 防连点）
  1. 条件：当 memberFormIsLastTab 为 false（未在多页表单最后一页）时 → 调用 multForm 的 goNextTab() 切换至下一页，并通过 @tab-change 更新 memberFormIsLastTab 状态。 → 结果：切入下一表单页签，到达最后一页时按钮文案变为「提 交」。 （`src/views/member/memberList/memberAdd.vue#L17`, `src/views/member/memberList/memberAdd.vue#L219-L229`）
  2. 条件：当 memberFormIsLastTab 为 true 时 → 执行 save()：调用 multForm.getPageAnswer(false) 采集并校验各页答案（flag=24 基本信息、25 单位信息、26 用户信息），再遍历联络人 form-list 调用 getAnswer(false) 并校验每条联络人必填 mobile；单位会员时组装 company 字段并将 companyName 兜底回填到 user 与各联络人。 → 结果：任一表单校验不通过或联络人缺少手机号时中止提交；全部通过后进入查重/提交阶段。 （`src/views/member/memberList/memberAdd.vue#L370-L422`, `src/views/member/memberList/memberAdd.vue#L436-L451`）
  3. 条件：仅在 independentCompanyMemberMode（$independentBranch && memberType===2）为真且单位名称非空时 → 调用 checkCompanyMemberExists 请求 /admin/user/showMemberInfo（type=2）校验该单位名称在目标分会下是否已是会员。（`callId`: user__MemberAdd__c008__showMemberInfo） → 结果：若返回 data.memberId 存在，则弹出 warning 提示「单位「xxx」已是会员，请勿重复添加。」并中止创建；否则继续提交。 （`src/views/member/memberList/memberAdd.vue#L423-L428`, `src/views/member/memberList/memberAdd.vue#L462-L481`）
  4. 条件：前置校验与查重均通过时 → 执行 addUser(params)：开启 loading，清除本地草稿缓存 xhyStorage.remove(storageDataKey)，调用 /admin/user/createMember（POST JSON）提交会员信息。（`callId`: user__MemberAdd__c009__createMember） → 结果：errno!==0 时弹出 warning 提示；成功时保存 memberId 并弹出成功确认框，点击「返回上级」执行 returnBack()，关闭弹窗（catch 分支）则跳转 /user/memberView（user__memberView，query.id=res.data）并执行 router.go(0) 刷新。 （`src/views/member/memberList/memberAdd.vue#L242-L244`, `src/views/member/memberList/memberAdd.vue#L484-L515`）

### 返回上级页面并自动缓存未提交草稿（`flow_return_back`）
- **触发入口**：`返 回` / `@click="returnBack()"`（`src/views/member/memberList/memberAdd.vue#L78`）
  1. 条件：无条件 → 调用 mixin.js 中的 returnBack() 关闭当前标签页并执行 this.$router.go(-1)；组件销毁前触发 beforeDestroy，若尚未提交成功（!this.memberId）则读取 multForm 当前答案并写入 xhyStorage 草稿缓存。 → 结果：返回上一页面；未提交的表单内容已暂存至本地缓存以便下次恢复。 （`src/views/member/memberList/memberAdd.vue#L209-L216`, `src/common/mixin.js#L423-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__MemberAdd__c001__getFormConfig` | getFormConfigMixin | `GET /admin/chamberConfig/formConfig` | `2d634e51ae...` | if (resData) return resData; | `src/common/mixins/requestDataMixins.js#L33` |
| `user__MemberAdd__c002__getPhoneArea` | getAreaPhoneMixin | `GET /admin/region/allAreaMobileCode` | `1f61a3cfba...` | if (resData) return resData; | `src/common/mixins/requestDataMixins.js#L46` |
| `user__MemberAdd__c003__regionList` | getRegionListMixin | `GET /admin/region/regionList` | `c5a9e598ea...` | else of if (this.$store.state.regionList.length) | `src/common/mixins/requestDataMixins.js#L59` |
| `user__MemberAdd__c004__getTagGroupList` | getMemberLabelListMixin | `GET /admin/tag/groupList` | `27d8d26078...` | if (resData) return resData; | `src/common/mixins/requestDataMixins.js#L77-L81` |
| `user__MemberAdd__c005__classificationList` | getContactTagList | `GET /admin/classification/getList` | `965f01305c...` | if (this.contactTagList?.length) return; | `src/views/member/memberList/memberAdd.vue#L304` |
| `user__MemberAdd__c006__memberJobList` | getMemberJobList | `GET /admin/job/listV2` | `ec6caabed9...` | - | `src/views/member/memberList/memberAdd.vue#L351-L357` |
| `user__MemberAdd__c007__applyJobs` | getMemberJobList | `GET /admin/job/applyJobs` | `9798cdb33f...` | - | `src/views/member/memberList/memberAdd.vue#L361-L365` |
| `user__MemberAdd__c008__showMemberInfo` | checkCompanyMemberExists | `GET /admin/user/showMemberInfo` | `65055ab07f...` | if (!name) return false; | `src/views/member/memberList/memberAdd.vue#L465-L470` |
| `user__MemberAdd__c009__createMember` | addUser | `POST /admin/user/createMember` | `0203a04618...` | - | `src/views/member/memberList/memberAdd.vue#L488` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__multForm__multForm`（`src/components/xhyForm/multForm/multForm.vue`，确定性：`conditional`）
  - `comp__components__xhyForm__formList`（`src/components/xhyForm/formList.vue`，确定性：`conditional`）
  - `comp__components__util__fixedBottomBtn`（`src/components/util/fixedBottomBtn.vue`，确定性：`confirmed`）
  - `comp__components__aboutMember__companyBusiness`（`src/components/aboutMember/companyBusiness.vue`，确定性：`candidate`）
- **跨页跳转**：
  - `push` → `user__industry`（参数：无，`src/views/member/memberList/memberAdd.vue#L332-L334`）
  - `push` → `user__memberView`（参数：id，`src/views/member/memberList/memberAdd.vue#L500-L505`）
  - `go` → `0`（参数：无，`src/views/member/memberList/memberAdd.vue#L506`）
  - `router_link` → ``/user/contactsTag``（参数：无，`src/views/member/memberList/memberAdd.vue#L41-L43`）

## 七、副作用与异常边界

- **[api_mutation]** `/admin/user/createMember`：提交个人或单位会员基础信息、用户信息、单位信息及联络人列表以创建新会员。（`src/views/member/memberList/memberAdd.vue#L488`）
- **[storage_write]** `xhyStorage:memberAddDataCache-${memberType}`：未提交离开页面时在 beforeDestroy 持久化表单草稿；发起创建请求前在 addUser 中清除对应缓存。（`src/views/member/memberList/memberAdd.vue#L215`, `src/views/member/memberList/memberAdd.vue#L243`）
- **[route_navigation]** `user__industry (/user/industry)`：点击行业字段旁的「行业」按钮跳转至行业管理页面。（`src/views/member/memberList/memberAdd.vue#L331-L335`）
- **[route_navigation]** `user__memberView (/user/memberView)`：创建会员成功弹窗被取消关闭（catch 分支）时携带 query.id 跳转至新建会员的会员视图页并调用 router.go(0)。（`src/views/member/memberList/memberAdd.vue#L500-L506`）
- **[route_navigation]** `/user/contactsTag`：点击单位会员联络人区域的「联络人分类」链接跳转联络人分类页。（`src/views/member/memberList/memberAdd.vue#L41-L43`）
- **[shared_component_open]** `comp__components__xhyForm__multForm__multForm`：页面主体挂载多页动态表单组件 multForm（内部可触发排序/删除等表单操作）及底部固定操作栏 comp__components__util__fixedBottomBtn，单位会员联络人区域按需挂载 comp__components__xhyForm__formList。（`src/views/member/memberList/memberAdd.vue#L15-L20`, `src/views/member/memberList/memberAdd.vue#L66-L67`, `src/views/member/memberList/memberAdd.vue#L75-L80`）

- **边界/异常**：非独立运营分会模式下从会员列表带 branchId 参数进入或切换分会 → getMemberJobList 忽略分会参数固定传 branchId=0 取总会等级口径；changeBranchId 直接 return 不联动刷新等级。（`src/views/member/memberList/memberAdd.vue#L338-L356`）
- **边界/异常**：单位会员添加了联络人但未填写手机号时点击提交 → getContactsAnswer 弹出 warning 提示「请填写联络人手机号」并返回 -1，阻断提交。（`src/views/member/memberList/memberAdd.vue#L377-L381`）
- **边界/异常**：独立运营模式下新建单位会员，且 /admin/user/showMemberInfo 返回已存在 memberId → 弹出 warning 提示框「单位「xxx」已是会员，请勿重复添加。」并中止创建流程；若接口返回 errno!==0 则仅 warning 提示并放行返回 false。（`src/views/member/memberList/memberAdd.vue#L471-L480`）
- **边界/异常**：/admin/user/createMember 返回 errno !== 0 或请求异常 → 重置 loading=false；业务错误时弹出 res.errmsg warning 提示，不更新 memberId，注意此前已清除本地草稿缓存。（`src/views/member/memberList/memberAdd.vue#L486-L513`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：页面依赖的 FormUtils.getFormPageList 工具函数以及共享组件 multForm、form-list 内部包含独立的表单查询、校验与增删改接口调用，其内部细节未展开在本页入口切片中。（`src/views/member/memberList/memberAdd.vue#L15-L20`, `src/views/member/memberList/memberAdd.vue#L66-L67`, `src/views/member/memberList/memberAdd.vue#L255`）
