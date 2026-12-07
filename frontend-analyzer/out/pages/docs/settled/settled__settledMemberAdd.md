# `/settled/settledMemberAdd` — 商会入驻 > 入驻商会会员编辑

- **`pageId`**：`settled__settledMemberAdd` · **菜单域**：`settled` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/settled/settledMember/settledMemberAdd.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L2555-L2562`

## 一、页面概览

「入驻商会会员编辑」页（/settled/settledMemberAdd，菜单路径「商会入驻 -> 入驻商会会员编辑」）本身只有 <memberAdd></memberAdd> 一行模板与空的 created，完整的会员信息表单全部复用共享组件 memberAdd（comp__views__member__memberList__memberAdd）。页面不直接发起任何接口：首屏由 memberAdd 的 created 读取 $route.query 的 branchId / memberType、读取本地缓存的表单草稿，并串行请求 /admin/job/listV2、/admin/job/applyJobs，随后由未 await 的 getMemberFields 串行请求 /admin/chamberConfig/formConfig 与表单分页数据，单位会员同时请求 /admin/classification/getList 拉取联络人分类。底部「提 交 / 下一步」按 memberFormIsLastTab 决定继续翻页还是提交，提交最终调用 POST /admin/user/createMember；「返 回」走全局 returnBack（$closeTagView + $router.go(-1)）。左侧菜单显隐由 permission.js 第 42–44 行按后端 res.path 动态重算，本路由无 meta.adminPerm，登录后可用 URL 直达。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「商会入驻 -> 入驻商会会员编辑」进入 /settled/settledMemberAdd；上游「企业入驻列表」（settled__settledMemberList）的「添加企业」按钮与行内「编辑」按钮也会 push 到本路由（「添加企业」带 query.branchId（未选分会时为空串），「编辑」带 query.id）。本路由为 asyncRouterMap 动态路由、非 iframe 入口，已登录管理员也可直接在地址栏输入该 URL 访问。
- **URL 参数**：branchId=分会 ID（由被挂载的 memberAdd 在 created 中从 $route.query 读取，作为 memberBranchId 初值）；memberType=会员类型（1 个人会员 / 2 单位会员；取自 $route.query，memberType * 1 || 1 缺省为 1）；id=会员 ID（上游 settled__settledMemberList 的「编辑」入口会传入，但本页与 memberAdd 的 created 均未读取该字段，实际仍按新增表单渲染）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/settled/settledMemberAdd`） · 静态隐藏：`False`
- 路由记录只声明 meta.title（「入驻商会会员编辑」，src/router/index.js 第 2555–2562 行），未配置 meta.adminPerm，也未静态隐藏（hiddenInMenu: false / staticHidden: false），未命中任何硬编码隐藏名单。
- 左侧菜单显隐在 src/permission.js 第 42–44 行按后端 ChamberDetail 返回的 res.path 逐项重算：child.meta.hidden = child.meta.adminPerm ? getCurrentAdminLevel() < child.meta.adminPerm || !!child.meta.hidden : !checkPathExistence(role, route[i].path, path)——后端返回 /settled/settledMemberAdd 时左侧菜单显示，未返回时隐藏，父级「商会入驻」的 hidden 由子级是否全部隐藏回推（第 45–49 行）。
- 该重算只落到 meta.hidden（导航/页签展示层），不参与路由注册，也不改变 URL 直达结果。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 whiteList 内，src/permission.js 第 158 行的白名单直行分支（if (whiteList.includes(to.path)) return next()）不适用于本页。
- 未登录（缺 shId / adminId / Authorization）时被重定向到 /login（src/permission.js 第 160–168 行），因此本页必须在登录态下访问。
- 登录后由 loadChamberRoutes 拉取协会详情并 router.addRoutes 全量注册动态路由；beforeEach 仅在 to.matched.find(record => record.meta?.adminPerm) 命中且 getCurrentAdminLevel() 低于该级别时重定向 /dashboard/home（第 170–178 行），本路由无 adminPerm，故登录后 URL 直达不受后端菜单路径与 adminPerm 限制。
- 无 proRouter 物理裁剪门槛（physicalRoutePruningGates: []），动态路由注册结果与菜单显隐相互独立。

### 2.3 页内控件门控（`uiElementGuards`）
- 本页自身模板只有一行 <memberAdd>，没有任何 v-if / v-show / :disabled 或权限指令，全部显隐与禁用条件都由 memberAdd 内部承担。
- 会员表单 multForm 仅在 v-if="formPages.length" 时渲染，并整体绑定 :disabled="!$perm('memberList.edit')"；「阴历」开关同样 :disabled="!$perm('memberList.edit')"。
- 「展现方式」下拉仅在 v-if="memberType === 2"（单位会员）时渲染，并 :disabled="memberType === 1 || !$perm('memberList.edit')"——父级 el-form-item 已限定 memberType === 2，故 disabled 里的 memberType === 1 恒为假，实际等价于 !$perm('memberList.edit')。
- 底部主按钮带 v-perm="'memberList.edit'" 与 v-prevent-re-click，文案由 memberFormIsLastTab 决定：为 true 时显示「提 交」，否则显示「下一步」；「返 回」按钮无权限指令。
- 联络人板块（「联络人分类」「添加联络人」「删除」）与「会员代表人：会员单位委派一位单位高管或负责人，代表单位在协会履行职责。」提示块都仅在 v-if="memberType === 2" 时渲染；「行业」文本按钮位于 multForm 的 v-slot:flag-25-industryIds 插槽内，点击执行 goIndustryList() 跳转 /user/industry。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[watch_immediate]** 条件：无条件（immediate: true，watch 在 initState 阶段触发，早于 created） → memberAdd 的 watch.formPages 配置 immediate: true：首次以空数组触发时走 if (!pages?.length || pages.length <= 1) 分支，把 memberFormIsLastTab 置为 true（后续 formPages 变化时再通过 $nextTick 读取 $refs.memberFormPageRef.isLastFormTab 同步）。；结果：底部主按钮首屏显示「提 交」；多页表单挂载后按钮文案随 tab-change 与 formPages 变化重算。 （证据：`src/views/member/memberList/memberAdd.vue#L157-L172`）
2. **[created]** 条件：无条件（本页自身 created 为空，首屏初始化全部发生在模板直接挂载的 memberAdd 子组件） → memberAdd.created 同步执行：从 this.$route.query 解构 {branchId, memberType}；branchList 先放入 {branchId: 0, branchName: this.chamberDisplayName}，再追加 this.branchListMixin.filter(item => item.branchType !== 3)；this.memberType = memberType * 1 || 1；this.getMemberDataCache() 用 xhyStorage.get(`memberAddDataCache-${this.memberType}`, []) 读取上次未提交的草稿（memberType === 2 时 showType 取 getLocal('showType') 并 parseInt(showType || 2)，否则固定为 1）；this.memberBranchId = Number(branchId || this.branchIdMixin)。；结果：确定当前会员类型（个人/单位）、初始分会 ID 与表单草稿，作为后续接口参数与 multForm 的 answers-page-list 初值。 （证据：`src/views/settled/settledMember/settledMemberAdd.vue#L1-L13`, `src/views/member/memberList/memberAdd.vue#L188-L207`, `src/views/member/memberList/memberAdd.vue#L231-L241`）
3. **[created]** 条件：无条件（await 串行：上一步 memberBranchId / memberType 赋值完成后才发起） → await this.getMemberJobList()：targetBranchId = this.$independentBranch ? (branchId ?? this.memberBranchId) : 0；先 await memberJobList({shId, jobLevel: 0, branchId: targetBranchId, memberType: this.memberType}) 请求 GET /job/listV2（拼接后 /admin/job/listV2）把 list 写入 optionMap.jobId，再 await applyJobs({shId, showType: this.memberType, branchId: targetBranchId}) 请求 GET /job/applyJobs（/admin/job/applyJobs）把结果写入 optionMap.applyJob。；结果：表单「分会 / 会员等级 / 可申请职务」下拉获得选项；两个请求在方法内部严格串行（先 listV2 后 applyJobs），完成后才继续 created 的后续语句。 （证据：`src/views/member/memberList/memberAdd.vue#L203`, `src/views/member/memberList/memberAdd.vue#L347-L367`, `src/api/job.js#L10-L14`, `src/api/member.js#L662-L666`）
4. **[created]** 条件：无条件（上一步 await 完成后调用；本步未 await，按源码顺序发起、异步完成） → this.getMemberFields()：await this.getFormConfigMixin() 取 /admin/chamberConfig/formConfig（Vuex requestDataObj.formConfig 已缓存则直接返回，否则请求后 commit REQUEST_DATA_Obj 再返回），按 memberType 选 formRes.personalMemberForm / formRes.companyMemberForm 得到 formId，再 await FormUtils.getFormPageList({formId}) 赋给 this.formPages，随后 getMemberFieldList() 按页面 flag 24/25/26/27 设置 branchId、jobId、companyName、mobile 的 required，最后 getContactsField() 从 flag === 27 的分页中提取联络人字段。；结果：formPages 变为非空后 v-if="formPages.length" 成立，渲染 multForm 多页会员表单（个人信息/单位信息/用户信息/联络人页）。 （证据：`src/views/member/memberList/memberAdd.vue#L250-L261`, `src/views/member/memberList/memberAdd.vue#L263-L293`, `src/views/member/memberList/memberAdd.vue#L310-L315`, `src/common/mixins/requestDataMixins.js#L27-L37`, `src/api/xhyForm.js#L225-L227`）
5. **[created]** 条件：仅在 this.memberType === 2（单位会员）时 → this.getContactTagList()：若 this.contactTagList?.length 已有值直接 return，否则 classificationList({shId: this.$getShId(), type: 10, page: 1, size: 10000}) 请求 GET /classification/getList（/admin/classification/getList）取联络人分类写入 contactTagList。；结果：单位会员「联络人分类」下拉获得选项；个人会员不发起该请求。 （证据：`src/views/member/memberList/memberAdd.vue#L206`, `src/views/member/memberList/memberAdd.vue#L296-L308`, `src/api/tag.js#L5-L7`）

## 四、用户核心交互流

### 填写会员信息并提交新增（含多页表单翻页）（`flow_submit_member`）
- **触发入口**：`提 交 / 下一步` / `@click="onMemberFormPrimary"`（`src/views/member/memberList/memberAdd.vue#L77`）
- **前置条件**：按钮带 v-perm="'memberList.edit'"，指令在无该权限时把按钮 style.display 置为 none（按钮仍渲染在 DOM，仅不可见）；v-prevent-re-click 防重复点击，提交期间 :loading="loading"；会员表单整体 :disabled="!$perm('memberList.edit')"，无权限时不可编辑
  1. 条件：仅在 memberFormIsLastTab === false（多页表单尚未到最后一页）时 → onMemberFormPrimary() 调用 this.$refs.memberFormPageRef?.goNextTab() 翻到下一分页，不进入 save()。 → 结果：仅切换当前分页，底部按钮文案随 @tab-change 重算（未到最后一页时显示「下一步」）。 （`src/views/member/memberList/memberAdd.vue#L219-L229`, `src/views/member/memberList/memberAdd.vue#L77`）
  2. 条件：仅在 memberFormIsLastTab === true（已在最后一页）时 → onMemberFormPrimary() 调用 save()：await memberFormPageRef.getPageAnswer(false) 取各页答案（首参 hasVerify=false 透传给 FormUtils.collectFormAnswers，后者只在 hasVerify 为真时把 status === -1 转成 -1，故该调用不做必填校验；紧随的 if (formPageRes === -1) return 只在 $refs.memberFormPageRef 不存在（multForm 尚未渲染）时由三元表达式回退 -1 触发），用 FormUtils.convertFormPagesToFlagMap 拆出 flag 24 基本信息、25 单位信息、26 用户信息，组装 member（含 memberType、showType）与 user（含 isLunarCalendar）；await getContactsAnswer() 收集联络人（取不到联络人表单 ref 时回退 {status: -1}，或任一份缺 mobile 时返回 -1 并中止）；若 independentCompanyMemberMode（this.$independentBranch && Number(this.memberType) === 2）则 await checkCompanyMemberExists(companyName, branchId) 做重名校验；通过后调用 addUser(params)。 → 结果：取答案本身不做必填校验；会中止提交的只有取不到 memberFormPageRef（multForm 未渲染时的三元回退 -1）、联络人手机号为空（$message.warning('请填写联络人手机号')）与独立运营单位重名（$alert）三处，其余情况直接进入 addUser 提交（必填缺失由后端 createMember 返回 errno !== 0 后 $message.warning(errmsg) 暴露）。 （`src/views/member/memberList/memberAdd.vue#L392-L454`, `src/views/member/memberList/memberAdd.vue#L462-L481`, `src/views/member/memberList/memberAdd.vue#L369-L390`, `src/components/xhyForm/multForm/multForm.vue#L349-L368`, `src/utils/formUtils.js#L618-L633`）
  3. 条件：仅在 addUser 内 createMember 返回 res.errno === 0 时 → addUser(): this.loading = true → removeMemberDataCache()（删除 memberAddDataCache-${memberType} 草稿）→ createMember(JSON.stringify(params)) 请求 POST /user/createMember（拼接后 /admin/user/createMember）→ 成功后 this.memberId = res.data，并弹出 $confirm『{username}会员添加成功！您现在可以返回上级页面。』（仅「返回上级」按钮）。 → 结果：点击「返回上级」走 returnBack()（$closeTagView + $router.go(-1)）；关闭该确认框（右上角 ×、ESC 或点击遮罩；showCancelButton: false 无取消按钮）则 $router.push({path: '/user/memberView', query: {id: res.data}}) 后 this.$router.go(0) 强制刷新进入会员视图；errno !== 0 时 $message.warning(res.errmsg) 并复位 loading。 （`src/views/member/memberList/memberAdd.vue#L483-L515`, `src/common/mixin.js#L422-L426`, `src/api/user.js#L250-L252`）

### 返回上一页（`flow_return`）
- **触发入口**：`返 回` / `@click="returnBack()"`（`src/views/member/memberList/memberAdd.vue#L78`）
- **前置条件**：「返 回」按钮无权限指令，可进入本页的管理员均可见
  1. 条件：无条件 → returnBack()（src/common/mixin.js 的全局混入方法）：先 this.$closeTagView() 关闭当前页签，再 this.$router.go(-1) 回退到上一页。 → 结果：返回浏览器历史上一页（从企业入驻列表的「添加企业」/「编辑」进入时回到该列表页，菜单入口进入时目标由历史栈决定）；未提交的表单内容由 beforeDestroy 另存为本地草稿。 （`src/views/member/memberList/memberAdd.vue#L78`, `src/common/mixin.js#L422-L426`）

### 前往维护联络人分类（单位会员）（`flow_contacts_tag`）
- **触发入口**：`联络人分类` / `<router-link :to="`/user/contactsTag`" tag="span">`（`src/views/member/memberList/memberAdd.vue#L39-L43`）
- **前置条件**：仅在 v-if="memberType === 2"（单位会员）的联络人板块中渲染
  1. 条件：无条件 → 点击包裹在 router-link 内的「联络人分类」按钮，由 Vue Router 跳转到 /user/contactsTag 维护分类。 → 结果：离开本页进入联络人分类管理页；本页 keepAlive=False，返回时 memberAdd 重新创建、created 重新执行，单位会员会按 type: 10 重新请求 /admin/classification/getList 刷新 contactTagList。 （`src/views/member/memberList/memberAdd.vue#L39-L45`）


## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__views__member__memberList__memberAdd`（`src/views/member/memberList/memberAdd.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__views__member__memberList__memberAdd`：本页主体直接挂载共享组件 memberAdd（tagName=memberAdd，源 src/views/member/memberList/memberAdd.vue），其内部包含 multForm 多页表单、formList、companyBusiness、fixedBottomBtn 等子组件，并承担取数、组装与提交全部逻辑（页内拦截只有联络人手机号必填与独立运营单位重名两处，表单必填未在前端拦截）；本页不传任何 props。（`src/views/settled/settledMember/settledMemberAdd.vue#L1-L13`）
- **[storage_write]** `xhyStorage:memberAddDataCache-${memberType}`：memberAdd.beforeDestroy 中若 this.memberId 为空（尚未创建成功），取 memberFormPageRef.getPageAnswer(false, false)（hasVerify=false，不做校验也不会返回 -1；仅当取不到 ref 时回退值 -1 而直接 return），否则 xhyStorage.set(`memberAddDataCache-${memberType}`, 表单答案) 保存未提交草稿；addUser 提交时先执行 removeMemberDataCache() 删除该键（在 createMember 请求之前，无论请求结果）。（`src/views/member/memberList/memberAdd.vue#L209-L216`, `src/views/member/memberList/memberAdd.vue#L242-L244`, `src/views/member/memberList/memberAdd.vue#L487`）
- **[vuex_write]** `Vuex:REQUEST_DATA_Obj.formConfig`：getFormConfigMixin 首次未命中 requestDataObj.formConfig 缓存时调用 /admin/chamberConfig/formConfig，并把返回值 commit 到 Vuex REQUEST_DATA_Obj 供全站复用。（`src/common/mixins/requestDataMixins.js#L27-L37`）
- **[route_navigation]** `/user/contactsTag`：单位会员联络人板块的「联络人分类」按钮由 router-link 包裹，点击跳转 /user/contactsTag 维护联络人分类。（`src/views/member/memberList/memberAdd.vue#L39-L45`）
- **[route_navigation]** `/user/memberView`：会员创建成功后的确认框若被关闭（右上角 ×、ESC 或点击遮罩），则 $router.push({path: '/user/memberView', query: {id: res.data}}) 并 this.$router.go(0) 强制刷新进入会员视图。（`src/views/member/memberList/memberAdd.vue#L493-L507`）
- **[route_navigation]** `/user/industry`：「行业」文本按钮（multForm 的 v-slot:flag-25-industryIds 插槽）@click="goIndustryList"，执行 $router.push({path: '/user/industry'}) 跳转行业列表页。（`src/views/member/memberList/memberAdd.vue#L21-L22`, `src/views/member/memberList/memberAdd.vue#L331-L335`）

- **边界/异常**：save() 中 memberFormPageRef.getPageAnswer(false) 的 hasVerify=false；FormUtils.collectFormAnswers 仅当 status === -1 && hasVerify 时才返回 -1（insertDataValidator 分支同样要求 hasVerify），故 -1 只可能来自 memberFormPageRef ? ... : -1 的三元回退（即 multForm 尚未渲染、取不到 ref），不可能来自「子表单校验未通过」 → 取不到 memberFormPageRef 时 save 直接 return，不组装参数、不调用 createMember；但表单必填未填不会被前端拦截：getPageAnswer(false) 不做校验，会继续组装参数并调用 createMember，由后端返回 errno !== 0 后走 $message.warning(res.errmsg)。（`src/views/member/memberList/memberAdd.vue#L394-L396`, `src/components/xhyForm/multForm/multForm.vue#L349-L368`, `src/utils/formUtils.js#L618-L633`）
- **边界/异常**：getContactsAnswer 中取不到联络人表单 ref（此时回退对象 status === -1；getAnswer(false) 的 hasVerify=false 不会因必填返回 -1），或联络人未填 mobile（!cRes?.fieldObj?.mobile） → 无 mobile 时 $message.warning('请填写联络人手机号') 并把 baseActiveNames = 'contactInfo' 展开联络人页，随后返回 -1；save 因 contactUserList === -1 中止提交。（`src/views/member/memberList/memberAdd.vue#L370-L381`, `src/views/member/memberList/memberAdd.vue#L420-L421`）
- **边界/异常**：independentCompanyMemberMode 成立（$independentBranch && Number(memberType) === 2）且 checkCompanyMemberExists 用 showMemberInfo 查到同名单位已是会员 → $alert('单位「X」已是会员，请勿重复添加。') 并 return true，save 中止，不调用 createMember。（`src/views/member/memberList/memberAdd.vue#L423-L428`, `src/views/member/memberList/memberAdd.vue#L462-L481`）
- **边界/异常**：createMember 返回 res.errno !== 0 → $message.warning(res.errmsg)，this.loading = false，memberId 不更新，「会员添加成功」确认框不弹出，页面保留已填内容。（`src/views/member/memberList/memberAdd.vue#L488-L490`, `src/views/member/memberList/memberAdd.vue#L510-L513`）
- **边界/异常**：从上游「企业入驻列表」的「编辑」入口以 query.id 进入本页 → 本页模板只渲染 <memberAdd>，memberAdd 的 created 仅解构 $route.query 的 branchId 与 memberType，未读取 query.id，故不会加载被修改会员的既有数据，实际仍按新增表单提交（静态源码所见；是否属待补功能无法确认）。（`src/views/settled/settledMember/settledMemberList.vue#L422-L431`, `src/views/member/memberList/memberAdd.vue#L188-L189`, `src/views/settled/settledMember/settledMemberAdd.vue#L1-L3`）
- **边界/异常**：beforeDestroy 时 memberId 为空（未完成创建） → 取 memberFormPageRef.getPageAnswer(false, false)（hasVerify=false，正常不会返回 -1），仅当取不到 memberFormPageRef 时回退值 -1 而直接 return（不写草稿），否则把表单答案写入 xhyStorage 的 memberAddDataCache-${memberType}，下次进入自动回填。（`src/views/member/memberList/memberAdd.vue#L209-L216`）
- **边界/异常**：请求层 reject（网络/HTTP 异常）而非业务 errno 失败时 → 全局 axios 响应拦截器先弹「后台不能连接，请检查网络或联系协会易系统管理员」再 reject（401/556 走 handleSessionExpiration：清会话、提示登录过期并跳 /login）；页内仅 addUser 的 createMember 链有 .catch 复位 loading 并 resolve(-1)，其余链路（created 中 await getMemberJobList、未 await 的 getMemberFields、getContactTagList 的 .then、save 内 await checkCompanyMemberExists 等）均无 try/catch：不进入 errno 分支、不弹页内提示，形成未捕获 Promise 拒绝；getMemberFields 失败时 formPages 不赋值，multForm 的 v-if="formPages.length" 不成立。（`src/views/member/memberList/memberAdd.vue#L203-L206`, `src/views/member/memberList/memberAdd.vue#L250-L261`, `src/views/member/memberList/memberAdd.vue#L296-L308`, `src/views/member/memberList/memberAdd.vue#L423-L428`, `src/views/member/memberList/memberAdd.vue#L510-L513`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：接口正常返回但业务失败（res.errno !== 0）时 → memberJobList / applyJobs 未判断 errno，直接取 res.data 归一为 {} 或 []，「分会 / 会员等级 / 可申请职务」下拉静默为空且无提示；getContactTagList 在 classificationList 返回 errno !== 0 时静默 return，联络人分类下拉保持为空；getFormConfigMixin 把失败响应的 data 归一为 {} 并 commit 到 Vuex REQUEST_DATA_Obj.formConfig（空对象为真值，后续调用会命中该缓存直接返回），formId 缺失使 FormUtils.getFormPageList 仅 console.error('getFormPageList---获取表单没有formId') 并返回 []；getFormPageList 的 pageWithAnswer 返回 errno !== 0 时 ELEMENT.Message 弹错误后返回 []，formPages 保持空，multForm 的 v-if="formPages.length" 不成立。（`src/views/member/memberList/memberAdd.vue#L250-L261`, `src/views/member/memberList/memberAdd.vue#L296-L308`, `src/views/member/memberList/memberAdd.vue#L347-L367`, `src/common/mixins/requestDataMixins.js#L27-L37`, `src/utils/formUtils.js#L129-L166`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：本页全部业务能力由共享组件 memberAdd（comp__views__member__memberList__memberAdd，含 getFormConfig、memberJobList、applyJobs、classificationList、showMemberInfo、createMember 等 6 个接口）承担，其内部 multForm 多页表单、formList、companyBusiness 等子组件与各字段控件的交互未在本页展开；个人/单位会员分支取决于入口 query.memberType，静态无法确定某次进入的具体形态。（`src/views/settled/settledMember/settledMemberAdd.vue#L1-L13`, `src/views/member/memberList/memberAdd.vue#L88-L101`, `src/views/member/memberList/memberAdd.vue#L188-L207`）
- **[runtime_dependent]**（`refId=None`）：「提 交 / 下一步」「阴历」开关与各字段的可编辑性依赖 $perm('memberList.edit')，会员等级/职务的可选范围依赖 $independentBranch 与 localStorage 的 branchId / showType 等运行时配置，静态源码无法判定某个具体管理员看到的按钮文案与字段禁用状态。（`src/views/member/memberList/memberAdd.vue#L6`, `src/views/member/memberList/memberAdd.vue#L16`, `src/views/member/memberList/memberAdd.vue#L77`, `src/views/member/memberList/memberAdd.vue#L347-L350`, `src/views/member/memberList/memberAdd.vue#L32-L37`）
