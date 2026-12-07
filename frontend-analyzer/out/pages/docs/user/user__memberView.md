# `/user/memberView` — 会员管理 > 会员视图

- **`pageId`**：`user__memberView` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/member/memberList/memberView.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1208-L1217`

## 一、页面概览

「会员视图」页（/user/memberView）为隐藏详情页（meta.hidden: true、meta.forceRefresh: true），通过 query.id 加载单个个人或单位会员的全景档案与可编辑动态表单。页面不在左侧菜单显示，已登录用户可直接通过 URL 携带 id 访问且无 adminPerm 拦截，页内操作按钮与表单编辑精细受 memberList.edit、memberList.export、$independentBranch 及 memberFeeChosen 等条件控制。页面集成了多页信息编辑、会员编号自动生成、自定义会费标准、展示类型与阴历生日切换、联络人增删改、会员信息表异步导出、转会与更换代表人弹窗以及标签/档案/历程/修改记录/缴费/员工/任职/证书/动态/跟进/活跃度等十余个业务卡片，并支持跨页跳转至行业页（user__industry）、导出任务页（constant__dashboard__exportTaskList）、从业机构编辑页（guest__practiceCompanyUpdate）与任职视图页（user__memberOfferView）。

## 二、四层权限与入口约束

- **访问入口**：通常由会员列表或新建会员等上游页面携带 query.id 跳转进入 /user/memberView，不在左侧导航菜单直接展示。
- **URL 参数**：query.id：目标会员 ID（memberId），作为拉取会员详情、渲染各关联子卡片及所有写操作的核心主键

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/memberView`） · 静态隐藏：`True`
- 路由配置静态声明 meta.hidden: true（同时声明 meta.forceRefresh: true），因此不在左侧导航菜单中展示
- 左侧导航显隐受后端 res.path 匹配 /user/memberView 计算 meta.hidden 控制（仅控制菜单是否显示，不影响路由注册）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 免登录白名单内，进入前须通过登录态校验，未登录时重定向至 /login
- 登录后动态路由经 router.addRoutes 全量注册，beforeEach 不按 res.path 拦截 URL 直达，且本路由无 meta.adminPerm 级别限制、无 proRouter 物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 单位会员展示类型下拉仅在 memberType === 2 时显示，无 memberList.edit 权限时禁用；「信息导出」按钮受 v-perm="'memberList.export'" 控制
- multForm、edit-form-answer（从业机构与联络人表单）、生日阴历 el-switch 及联络人分类下拉均受 :disabled="!$perm('memberList.edit')" 控制
- 「转会」按钮仅在开启独立运营分会（v-if="$independentBranch"）且具备 memberList.edit 权限时显示；同时独立运营下 handleForm 会将 flag=24 的 branchId 字段置为 disabled=true 禁止直接改分会
- 「会费」按钮仅在 !memberFeeChosen（Vuex getter）且具备 memberList.edit 权限时显示
- 会员编号「生成」按钮需具备 memberList.edit 权限且当前会员编号为空（!memberNoAnswer）时显示，未选会员等级（!getJobIds(configList).length）时禁用
- 从业机构折叠区仅在 practitionerList.length > 0 时渲染；「更换代表人」「添加联络人」「删除联络人」均仅在 memberType === 2 且具备 memberList.edit 权限时显示；无联络人时显示「暂无联络人」
- 顶部信息卡片「展开/收起」按钮仅在 ResizeObserver 检测到高度大于 340px（needShowToggle 为真）时显示
- 各全景业务卡片按主键条件挂载：tag-box 需 memberId；member-pay-record/member-cert-list/member-cert 需 memberType；company-staff/company-offer 需 companyId；follow-record 需 (memberType===1 && userId) || (memberType===2 && companyId)

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：15 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 15 条 xhy-api 后端接口契约，均需经 Spring Security AuthenticationFilter + TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装自动注入 shId / branchId 及 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 读取 query.id 赋值给 memberId；检查并消费 sessionStorage['memberView-rep'] 标记（若存在则预置 memberType=2 并移除该键）；初始化本地 branchList（总会 + 过滤 branchType!==3 的分会列表）。；结果：完成会员主键、换代表人回跳标记及分会基础数据的初始化。 （证据：`src/views/member/memberList/memberView.vue#L466-L484`）
2. **[created]** 条件：仅在 this.memberId 非空时 → 调用 requestDetail() 请求 /admin/user/memberDetail 拉取会员全景基础信息与表单答案 formPages；随后执行 handleForm（独立运营下禁用 branchId 字段直接编辑）并先调用 getMemberJobList 请求 /admin/job/listV2 与 /admin/job/applyJobs 填充等级选项，再将 formPages 挂载至 multForm 并解析 flag=27 组装联络人列表及空白联络人字段模板 contactsFields；若返回 practitionerList 非空则循环调用 /admin/practitioner/practitionerDetail 加载从业机构表单答案。（覆盖 `callId`: user__memberView__c002__memberDetail, user__memberView__c008__memberJobList, user__memberView__c009__applyJobs, user__memberView__c003__getPractitionerDetail）；结果：完成头部身份/任职徽章、多页可编辑表单、从业机构与联络人折叠面板以及标签、档案、入会历程、修改记录、缴费记录、单位员工、单位任职、会员证书与证书列表、最新动态、跟进记录、活跃度记录等全景卡片的初始化挂载。 （证据：`src/views/member/memberList/memberView.vue#L56-L220`, `src/views/member/memberList/memberView.vue#L485`, `src/views/member/memberList/memberView.vue#L610-L670`, `src/views/member/memberList/memberView.vue#L777-L831`）
3. **[created]** 条件：无条件（若 contactTagList 已有数据则直接返回） → 调用 getContactTagList 请求 /admin/classification/getList（type=10, page=1, size=10000）获取联络人分类选项列表。（覆盖 `callId`: user__memberView__c001__classificationList）；结果：填充 contactTagList 供联络人列表及新增联络人弹窗的分类下拉使用。 （证据：`src/views/member/memberList/memberView.vue#L487`, `src/views/member/memberList/memberView.vue#L595-L607`）
4. **[mounted]** 条件：仅在 this.$refs.memberInfoRef 存在时 → 在 $nextTick 中为头部信息容器挂载 ResizeObserver，当内容高度超过 340px 时展示「展开/收起」切换栏，组件销毁时断开观察器。；结果：动态控制顶部会员表单卡片的折叠展开交互。 （证据：`src/views/member/memberList/memberView.vue#L490-L508`）

## 四、用户核心交互流

### 点击顶部身份标签或任职标签进行跨页跳转/切换会员（`flow_switch_identity_and_offer`）
- **触发入口**：`{{item.identity}} / {{item.offerInfo}}` / `@click="handleIdentityClick(item)" / @click="handleOfferClick(item)"`（`src/views/member/memberList/memberView.vue#L23-L40`）
- **前置条件**：memberDetail 返回了关联的 indentityList 或 offerInfos
  1. 条件：点击身份标签且 Number(item.identityType) === 5（从业机构）时 → 调用 this.$router.push 跳转至 /guest/practiceCompanyUpdate（guest__practiceCompanyUpdate），携带 practitionerId、from='memberView'、memberId 及可选 companyId。 → 结果：进入从业机构编辑页面。 （`src/views/member/memberList/memberView.vue#L921-L937`）
  2. 条件：点击其他身份标签（identityType !== 5）时 → 将当前路由 fullPath 中的 id 参数替换为 item.subjectId，调用 this.$router.replace 经 /redirect 中转刷新当前会员视图页。 → 结果：以新会员 ID 重新加载会员视图页。 （`src/views/member/memberList/memberView.vue#L938-L943`）
  3. 条件：点击任职标签（offerInfos）时 → 调用 this.$router.push 跳转至 /user/memberOfferView（user__memberOfferView），携带 query.id = item.offerId。 → 结果：进入会员任职详情视图页。 （`src/views/member/memberList/memberView.vue#L946-L951`）

### 修改单位会员展示类型或生日阴历开关（`flow_update_show_type_and_lunar`）
- **触发入口**：`展示类型下拉（个人展示/单位展示）/ 阴历开关` / `@change="changeShowType" / @change="changeDateType"`（`src/views/member/memberList/memberView.vue#L45-L48`, `src/views/member/memberList/memberView.vue#L103-L104`）
- **前置条件**：用户具备 memberList.edit 权限；展示类型下拉仅在 memberType === 2 时可见
  1. 条件：用户修改展示类型下拉时 → 调用 /admin/user/updateShowType 提交 memberId 与 showType。（`callId`: user__memberView__c005__updateShowType） → 结果：后端更新展示类型，errno!==0 时弹出 warning 提示。 （`src/views/member/memberList/memberView.vue#L731-L738`）
  2. 条件：用户切换生日「阴历」开关时 → 调用 /admin/user/updateDelegateBirthdayLunar 提交 userId 与 isLunarCalendar（0/1）。（`callId`: user__memberView__c006__updateDelegateBirthdayLunar） → 结果：后端更新代表人/个人生日阴历标识，errno!==0 时弹出 warning 提示。 （`src/views/member/memberList/memberView.vue#L740-L747`）

### 异步导出会员信息表并跳转导出任务列表（`flow_export_member_profile`）
- **触发入口**：`信息导出` / `@click="infoExport()"`（`src/views/member/memberList/memberView.vue#L51`）
- **前置条件**：具备 memberList.export 权限（v-perm="'memberList.export'"）；通过 this.$confirm 导出二次确认弹窗
  1. 条件：用户在确认弹窗点击「确定」时 → 调用 /admin/user/exportMemberProfile 提交异步导出任务，成功后提示「已加入导出任务」并跳转至 /dashboard/exportTaskList（constant__dashboard__exportTaskList）。（`callId`: user__memberView__c007__exportMemberProfile） → 结果：创建会员信息表导出任务并跳转导出任务列表页下载 PDF；异常时提示导出失败或接口错误信息。 （`src/views/member/memberList/memberView.vue#L757-L774`）

### 配置会员自定义会费标准（`flow_set_custom_member_fee`）
- **触发入口**：`会费 / 会费标准弹窗「确定」` / `@click="setMemberFee(configList)" / @click="saveMemberFee"`（`src/views/member/memberList/memberView.vue#L61-L63`, `src/views/member/memberList/memberView.vue#L255`）
- **前置条件**：!memberFeeChosen 为真且具备 memberList.edit 权限；各档价格（1~5年价、终身价）须满足不小于 0、不超过 100 万元且最多 2 位小数
  1. 条件：用户点击「会费」按钮时 → 依据当前会员主等级计算等级标准年价展示文案，解析已有 customFeePriceConfig（兼容旧版 fee 回填 year1Price），打开「会费标准」弹窗。 → 结果：展示 1~5 年价及终身价输入表格。 （`src/views/member/memberList/memberView.vue#L243-L258`, `src/views/member/memberList/memberView.vue#L677-L695`）
  2. 条件：点击弹窗「确定」且所有非空档位价格通过校验时 → 序列化 pricingVersion=2 的 customFeePriceConfig 及 customFee（取 year1Price 或 -1），调用 /admin/user/updateCustomFee 保存。（`callId`: user__memberView__c004__updateCustomFee） → 结果：errno===0 时回写本地 memberInfo.fee 与 customFeePriceConfig 并关闭弹窗；失败时提示警告。 （`src/views/member/memberList/memberView.vue#L702-L728`）

### 按规则自动生成并保存会员编号（`flow_generate_member_no`）
- **触发入口**：`生成` / `@click="setMemberNo(configList, item || memberNoItem)"`（`src/views/member/memberList/memberView.vue#L64-L70`）
- **前置条件**：具备 memberList.edit 权限且当前会员编号尚无答案；会员已选择至少一个等级（getJobIds(configList).length > 0）
  1. 条件：已选择会员等级（否则提示「请先选择等级！」） → 提取 jobIds 与 joinTime，经 debounce 防抖调用 /admin/memberNo/getCurrentMemberNo 生成当前会员编号。（`callId`: user__memberView__c013__getCurrentMemberNo） → 结果：返回编号为空或失败时弹出警告并中止；成功获得编号字符串后进入持久化步骤。 （`src/views/member/memberList/memberView.vue#L892-L907`）
  2. 条件：上一步成功返回非空编号字符串时 → 调用 /admin/user/updateBizFieldAnswer 将生成的编号写入该会员编号字段答案。（`callId`: user__memberView__c014__updateBizFieldAnswer） → 结果：成功后直接更新本地 memberNoItem.answerItems 实现回显并隐藏「生成」按钮。 （`src/views/member/memberList/memberView.vue#L908-L917`）

### 会员转会与更换单位代表人（含手机号冲突直接更换）（`flow_transfer_and_replace_rep`）
- **触发入口**：`转会 / 更换代表人 / 子表单手机号更新异常回调` / `@click="transfer" / @click="replaceRepresentative" / provide updateMobileErr`（`src/views/member/memberList/memberView.vue#L58-L60`, `src/views/member/memberList/memberView.vue#L96`, `src/views/member/memberList/memberView.vue#L260-L264`, `src/views/member/memberList/memberView.vue#L378-L382`）
- **前置条件**：转会需开启独立运营分会（$independentBranch）且具备 memberList.edit 权限；更换代表人仅限单位会员（memberType===2）且具备 memberList.edit 权限
  1. 条件：用户点击「转会」时 → 打开共享弹窗 migrate-member-vis；转会成功触发 migrateSuccess 后经 /redirect + fullPath 重载当前页面（携带返回的新 memberId 或原 memberId）。 → 结果：完成会员跨分会转移并刷新会员视图页。 （`src/views/member/memberList/memberView.vue#L260-L262`, `src/views/member/memberList/memberView.vue#L528-L542`）
  2. 条件：用户点击「更换代表人」时 → 组装当前代表人手机号与 memberId 打开共享弹窗 current-referee；更换成功触发 changeRepSuccess 后写入 sessionStorage['memberView-rep']=1 并经 /redirect + fullPath 刷新页面。 → 结果：完成单位会员代表人更换并刷新页面。 （`src/views/member/memberList/memberView.vue#L264`, `src/views/member/memberList/memberView.vue#L576-L592`）
  3. 条件：子表单编辑代表人手机号触发 provide 注入的 updateMobileErr 且用户确认「是否直接更换该手机号？」时 → 弹出确认框后调用 /admin/user/changeDelegate 直接将新手机号更换为代表人，errno===0 时调用 changeRepSuccess 刷新页面。（`callId`: user__memberView__c015__changeDelegate） → 结果：完成代表人手机号直接更换并重载视图页。 （`src/views/member/memberList/memberView.vue#L378-L382`, `src/views/member/memberList/memberView.vue#L954-L967`）

### 单位会员联络人增删改及分类调整（`flow_manage_contacts`）
- **触发入口**：`添加联络人 / 联络人分类下拉 / 删除 / 联络人分类链接` / `@click="addContactUserList" / @click="addContactSubmit" / @change="changeContractTagId(item)" / @click.stop="delContactUser(item, index)"`（`src/views/member/memberList/memberView.vue#L108-L143`, `src/views/member/memberList/memberView.vue#L223-L241`）
- **前置条件**：memberType === 2（单位会员）；新增、分类修改、删除与字段编辑均需具备 memberList.edit 权限
  1. 条件：用户点击「添加联络人」且 contactsFields 非空，填写弹窗内 form-list 并点击「确定」且表单校验通过（r.status !== -1）时 → 打开添加联络人弹窗并挂载 form-list；点击「确定」后校验采集答案并调用 /admin/user/addContact，成功后重新调用 requestDetail()（含 /admin/user/memberDetail、/admin/job/listV2、/admin/job/applyJobs 及按需 /admin/practitioner/practitionerDetail），自动展开新联络人并关闭弹窗。（`callId`: user__memberView__c012__addContact, user__memberView__c002__memberDetail, user__memberView__c008__memberJobList, user__memberView__c009__applyJobs, user__memberView__c003__getPractitionerDetail） → 结果：后端新增联络人并全量刷新会员详情展示新联络人。 （`src/views/member/memberList/memberView.vue#L223-L241`, `src/views/member/memberList/memberView.vue#L834-L838`, `src/views/member/memberList/memberView.vue#L856-L879`）
  2. 条件：用户修改某条联络人的「联络人分类」下拉时 → 调用 /admin/user/updateContactTag 提交 memberId、userId 与 tagId。（`callId`: user__memberView__c011__updateContactTag） → 结果：保存该联络人的分类归属并提示接口消息。 （`src/views/member/memberList/memberView.vue#L127-L131`, `src/views/member/memberList/memberView.vue#L847-L854`）
  3. 条件：用户点击联络人「删除」并通过二次确认弹窗时 → 调用 /admin/user/deleteContact 提交 userId 与 memberId，errno===0 时从本地 contactUserList 移除该项。（`callId`: user__memberView__c010__deleteContact） → 结果：删除对应联络人并实时更新折叠列表。 （`src/views/member/memberList/memberView.vue#L132-L134`, `src/views/member/memberList/memberView.vue#L840-L845`）
  4. 条件：用户点击「联络人分类」按钮时 → 通过 router-link 跳转至 /user/contactsTag 页面。 → 结果：进入联络人分类管理页。 （`src/views/member/memberList/memberView.vue#L110-L112`）

### 跳转行业管理页、展开收起信息区与返回上级（`flow_industry_toggle_and_back`）
- **触发入口**：`行业 / 展开收起 / 返回` / `@click="goIndustryList" / @click="showToggle = !showToggle" / @click="returnBack()"`（`src/views/member/memberList/memberView.vue#L52`, `src/views/member/memberList/memberView.vue#L73`, `src/views/member/memberList/memberView.vue#L150-L153`）
  1. 条件：用户点击「行业」按钮时 → 调用 this.$router.push 跳转至 /user/industry（user__industry）。 → 结果：进入行业列表管理页。 （`src/views/member/memberList/memberView.vue#L750-L754`）
  2. 条件：用户点击「展开/收起」或「返回」时 → 点击展开/收起切换 showToggle 控制顶部信息滚动区高度（auto 与 340px）；点击返回执行 mixin 的 returnBack() 关闭当前标签页并返回上一路由。 → 结果：切换视图展示高度或返回上级页面。 （`src/views/member/memberList/memberView.vue#L7-L8`, `src/views/member/memberList/memberView.vue#L149-L154`, `src/common/mixin.js#L423-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__memberView__c001__classificationList` | getContactTagList | `GET /admin/classification/getList` | `965f01305ce57eca1eed12ea263c3adaeace41e3e5ee142ae1e3a17804b2c62b` | if (this.contactTagList?.length) return; | `src/views/member/memberList/memberView.vue#L603` |
| `user__memberView__c002__memberDetail` | requestDetail | `GET /admin/user/memberDetail` | `b5bfb22c7b9e697d5a1cb9d97b3d8a8c149521005b8ff577112b3211973c6ba1` | - | `src/views/member/memberList/memberView.vue#L611` |
| `user__memberView__c003__getPractitionerDetail` | getPractitionerList | `GET /admin/practitioner/practitionerDetail` | `c41d648f8bb63343da4d0a774dead6555bef864e88d5ae31781250ec60e70569` | - | `src/views/member/memberList/memberView.vue#L665-L667` |
| `user__memberView__c004__updateCustomFee` | 确定 | `POST /admin/user/updateCustomFee` | `d1c6a20b9883dc3671375e938bd268be8b5c23a8cf34f36234402455dbfdde7b` | - | `src/views/member/memberList/memberView.vue#L716-L721` |
| `user__memberView__c005__updateShowType` | el-select | `POST /admin/user/updateShowType` | `339b703455ee621e82364988edcbbc54fc7e3986a2e06d8a48a6f82c2933380e` | - | `src/views/member/memberList/memberView.vue#L732-L735` |
| `user__memberView__c006__updateDelegateBirthdayLunar` | el-switch | `POST /admin/user/updateDelegateBirthdayLunar` | `5bd7715540d225cf1d33f6b2c73a11c92bc72dfba5947f393d8a9c2a203a321e` | - | `src/views/member/memberList/memberView.vue#L741-L744` |
| `user__memberView__c007__exportMemberProfile` | 信息导出 | `POST /admin/user/exportMemberProfile` | `41023f41af5c9820240b483f9cabbad32f2918e08809f31135e593c1f1531a8f` | - | `src/views/member/memberList/memberView.vue#L763-L766` |
| `user__memberView__c008__memberJobList` | getMemberJobList | `GET /admin/job/listV2` | `ec6caabed992e66bb1d1262d2d2cfcfac9c63ac7b7e62b9587eea1c42727e8c9` | - | `src/views/member/memberList/memberView.vue#L781-L788` |
| `user__memberView__c009__applyJobs` | getMemberJobList | `GET /admin/job/applyJobs` | `9798cdb33fb56d231a666011b442aedfc4c3af2016c1292089c4b124ec530899` | - | `src/views/member/memberList/memberView.vue#L792-L796` |
| `user__memberView__c010__deleteContact` | 删除 | `POST /admin/user/deleteContact` | `0633696db51c2262427cf098ba94e3d07eb3d87f504d7f4b315242660ff8aaf3` | - | `src/views/member/memberList/memberView.vue#L842` |
| `user__memberView__c011__updateContactTag` | 联络人分类（选填） | `POST /admin/user/updateContactTag` | `cb7fff5980fb393d7849442f90ecb944f994969bde61e30f117c04df87e88de2` | - | `src/views/member/memberList/memberView.vue#L848-L852` |
| `user__memberView__c012__addContact` | 确定 | `POST /admin/user/addContact` | `54eb40cba3e5250532ae2530e6703dfa43814a911b36027d5a15d2609f8812d4` | if (r.status === -1) return; | `src/views/member/memberList/memberView.vue#L869` |
| `user__memberView__c013__getCurrentMemberNo` | <top_level> | `POST /admin/memberNo/getCurrentMemberNo` | `d716593274f2a401a1dd0754c031ffb7edc44d7a3be84e9df48fa10d0fd570b0` | - | `src/views/member/memberList/memberView.vue#L905` |
| `user__memberView__c014__updateBizFieldAnswer` | <top_level> | `POST /admin/user/updateBizFieldAnswer` | `553f8d6f48296a18f96074da69b48e263813b2cc90ec07f6b66cb903cc754c7b` | - | `src/views/member/memberList/memberView.vue#L913` |
| `user__memberView__c015__changeDelegate` | updateMobileErr | `POST /admin/user/changeDelegate` | `11f691279492e116fa55bc6cf6665827a807de7d5325815c14b40df15a6ee471` | - | `src/views/member/memberList/memberView.vue#L959-L963` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `user__memberView__c001__classificationList` | `data.list` | `list` | 是 | - | `src/views/member/memberList/memberView.vue#L605` |
| `user__memberView__c002__memberDetail` | `data.memberType` | `memberType` | 是 | - | `src/views/member/memberList/memberView.vue#L615` |
| `user__memberView__c002__memberDetail` | `data.companyId` | `companyId` | 是 | - | `src/views/member/memberList/memberView.vue#L616` |
| `user__memberView__c002__memberDetail` | `data.userId` | `userId` | 是 | - | `src/views/member/memberList/memberView.vue#L617` |
| `user__memberView__c002__memberDetail` | `data.branchId` | `branchId` | 是 | - | `src/views/member/memberList/memberView.vue#L619` |
| `user__memberView__c002__memberDetail` | `data.showType` | `showType` | 是 | - | `src/views/member/memberList/memberView.vue#L620` |
| `user__memberView__c002__memberDetail` | `data.mcId` | `mcId` | 是 | - | `src/views/member/memberList/memberView.vue#L621` |
| `user__memberView__c002__memberDetail` | `data.fee` | `fee` | 是 | - | `src/views/member/memberList/memberView.vue#L622` |
| `user__memberView__c002__memberDetail` | `data.customFeePriceConfig` | `customFeePriceConfig` | 是 | - | `src/views/member/memberList/memberView.vue#L623` |
| `user__memberView__c002__memberDetail` | `data.certId` | `certId` | 是 | - | `src/views/member/memberList/memberView.vue#L624` |
| `user__memberView__c002__memberDetail` | `data.indentityList` | `indentityList` | 是 | - | `src/views/member/memberList/memberView.vue#L626` |
| `user__memberView__c002__memberDetail` | `data.offerInfos` | `offerInfos` | 是 | - | `src/views/member/memberList/memberView.vue#L627` |
| `user__memberView__c002__memberDetail` | `data.isLunarCalendar` | `isLunarCalendar` | 是 | - | `src/views/member/memberList/memberView.vue#L628` |
| `user__memberView__c002__memberDetail` | `data.contactTagMap` | `contactTagMap` | 是 | - | `src/views/member/memberList/memberView.vue#L629` |
| `user__memberView__c002__memberDetail` | `data.formPages` | `formPages` | 是 | - | `src/views/member/memberList/memberView.vue#L632` |
| `user__memberView__c002__memberDetail` | `data.practitionerList.length` | `practitionerList.length` | 是 | - | `src/views/member/memberList/memberView.vue#L639` |
| `user__memberView__c002__memberDetail` | `data.practitionerList` | `practitionerList` | 是 | - | `src/views/member/memberList/memberView.vue#L639` |
| `user__memberView__c008__memberJobList` | `data.list` | `list` | 是 | - | `src/views/member/memberList/memberView.vue#L790` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__multForm__multForm`（`src/components/xhyForm/multForm/multForm.vue`，确定性：`conditional`）
  - `comp__components__xhyForm__editFormAnswer__editFormAnswer`（`src/components/xhyForm/editFormAnswer/editFormAnswer.vue`，确定性：`conditional`）
  - `comp__components__user__tagBox`（`src/components/user/tagBox.vue`，确定性：`conditional`）
  - `comp__components__aboutMember__memberView__memberArchives`（`src/components/aboutMember/memberView/memberArchives.vue`，确定性：`conditional`）
  - `comp__components__aboutMember__memberView__memberProcess`（`src/components/aboutMember/memberView/memberProcess.vue`，确定性：`confirmed`）
  - `comp__components__aboutMember__memberView__updateRecord`（`src/components/aboutMember/memberView/updateRecord.vue`，确定性：`conditional`）
  - `comp__components__aboutMember__memberView__memberPayRecord`（`src/components/aboutMember/memberView/memberPayRecord.vue`，确定性：`conditional`）
  - `comp__components__aboutMember__memberView__companyStaff`（`src/components/aboutMember/memberView/companyStaff.vue`，确定性：`conditional`）
  - `comp__components__aboutMember__memberView__companyOffer`（`src/components/aboutMember/memberView/companyOffer.vue`，确定性：`conditional`）
  - `comp__components__aboutMember__memberView__memberCertList`（`src/components/aboutMember/memberView/memberCertList.vue`，确定性：`conditional`）
  - `comp__components__aboutMember__memberView__memberCert`（`src/components/aboutMember/memberView/memberCert.vue`，确定性：`conditional`）
  - `comp__components__aboutMember__memberView__memberNews`（`src/components/aboutMember/memberView/memberNews.vue`，确定性：`confirmed`）
  - `comp__components__aboutMember__memberView__followRecord`（`src/components/aboutMember/memberView/followRecord.vue`，确定性：`conditional`）
  - `comp__components__aboutMember__memberView__activeRecord`（`src/components/aboutMember/memberView/activeRecord.vue`，确定性：`confirmed`）
  - `comp__components__xhyForm__formList`（`src/components/xhyForm/formList.vue`，确定性：`conditional`）
  - `comp__components__aboutMember__migrateMemberVis`（`src/components/aboutMember/migrateMemberVis.vue`，确定性：`conditional`）
  - `comp__components__aboutMember__currentReferee`（`src/components/aboutMember/currentReferee.vue`，确定性：`conditional`）
  - `comp__components__memberTags__memberTagBatchEdit`（`src/components/memberTags/memberTagBatchEdit.vue`，确定性：`candidate`）
  - `comp__components__aboutMember__companyBusiness`（`src/components/aboutMember/companyBusiness.vue`，确定性：`candidate`）
  - `comp__components__util__fixedBottomBtn`（`src/components/util/fixedBottomBtn.vue`，确定性：`candidate`）
- **跨页跳转**：
  - `replace` → `'/redirect' + fullPath`（参数：id，`src/views/member/memberList/memberView.vue#L537-L540`）
  - `replace` → `'/redirect' + fullPath`（参数：id，`src/views/member/memberList/memberView.vue#L588-L591`）
  - `push` → `user__industry`（参数：无，`src/views/member/memberList/memberView.vue#L751-L753`）
  - `push` → `constant__dashboard__exportTaskList`（参数：无，`src/views/member/memberList/memberView.vue#L769`）
  - `push` → `guest__practiceCompanyUpdate`（参数：practitionerId, from, memberId, companyId，`src/views/member/memberList/memberView.vue#L932-L935`）
  - `replace` → `'/redirect' + newPath`（参数：无，`src/views/member/memberList/memberView.vue#L940-L942`）
  - `push` → `user__memberOfferView`（参数：id，`src/views/member/memberList/memberView.vue#L947-L950`）
  - `router_link` → ``/user/contactsTag``（参数：无，`src/views/member/memberList/memberView.vue#L110-L112`）

## 七、副作用与异常边界

- **[api_mutation]** `/admin/user/updateShowType`：修改单位会员展示方式（个人展示/单位展示）。（`src/views/member/memberList/memberView.vue#L732-L735`）
- **[api_mutation]** `/admin/user/updateDelegateBirthdayLunar`：修改个人会员或单位代表人生日是否为阴历。（`src/views/member/memberList/memberView.vue#L741-L744`）
- **[api_mutation]** `/admin/user/updateCustomFee`：保存会员自定义多年/终身会费标准配置。（`src/views/member/memberList/memberView.vue#L716-L721`）
- **[api_mutation]** `/admin/memberNo/getCurrentMemberNo + /admin/user/updateBizFieldAnswer`：生成新会员编号并持久化写入会员编号业务字段答案。（`src/views/member/memberList/memberView.vue#L905-L916`）
- **[api_mutation]** `/admin/user/addContact / updateContactTag / deleteContact`：新增联络人、修改联络人分类或删除联络人。（`src/views/member/memberList/memberView.vue#L842`, `src/views/member/memberList/memberView.vue#L848-L852`, `src/views/member/memberList/memberView.vue#L869`）
- **[api_mutation]** `/admin/user/changeDelegate`：在手机号更新冲突回调确认后直接更换单位会员代表人手机号。（`src/views/member/memberList/memberView.vue#L959-L963`）
- **[file_export]** `/admin/user/exportMemberProfile`：提交异步导出会员信息表 PDF 任务，并跳转至导出任务列表页。（`src/views/member/memberList/memberView.vue#L763-L769`）
- **[storage_write]** `sessionStorage:memberView-rep`：更换代表人成功后写入标记 memberView-rep=1，并在页面重载 created 阶段读取并清除。（`src/views/member/memberList/memberView.vue#L470-L473`, `src/views/member/memberList/memberView.vue#L586`）
- **[route_navigation]** `user__industry (/user/industry)`：跳转行业管理页。（`src/views/member/memberList/memberView.vue#L751-L753`）
- **[route_navigation]** `constant__dashboard__exportTaskList (/dashboard/exportTaskList)`：提交导出会员信息表后跳转导出任务列表页。（`src/views/member/memberList/memberView.vue#L769`）
- **[route_navigation]** `guest__practiceCompanyUpdate (/guest/practiceCompanyUpdate)`：点击从业机构身份标签（identityType===5）跳转从业机构编辑页。（`src/views/member/memberList/memberView.vue#L932-L935`）
- **[route_navigation]** `user__memberOfferView (/user/memberOfferView)`：点击任职标签跳转会员任职详情页。（`src/views/member/memberList/memberView.vue#L947-L950`）
- **[shared_component_open]** `comp__components__aboutMember__migrateMemberVis / comp__components__aboutMember__currentReferee / comp__components__xhyForm__formList`：交互触发打开会员转会弹窗、更换代表人弹窗与新增联络人表单弹窗，页面全景卡片同时挂载 multForm、edit-form-answer、tag-box、member-archives、member-process、update-record、member-pay-record、company-staff、company-offer、member-cert-list、member-cert、member-news、follow-record、active-record。（`src/views/member/memberList/memberView.vue#L56-L264`）

- **边界/异常**：点击生成会员编号时未选会员等级，或 /admin/memberNo/getCurrentMemberNo 返回空数据 → 分别弹出 warning 提示「请先选择等级！」或「生成失败，请检查规则或手动输入！」，不执行后续更新答案请求。（`src/views/member/memberList/memberView.vue#L894`, `src/views/member/memberList/memberView.vue#L906-L907`）
- **边界/异常**：保存自定义会费时任一非空价格超过 100 万元或不符合两位小数金额校验 → 弹出 warning 提示「{档位}应不小于0、不超过100万元且最多保留2位小数！」并阻断提交；若全部留空则以 customFee=-1、customFeePriceConfig='{}' 清空自定义配置。（`src/views/member/memberList/memberView.vue#L703-L715`）
- **边界/异常**：独立运营模式（$independentBranch）下查看会员详情 → handleForm 强制禁用 flag=24 的 branchId 字段，管理员只能通过「转会」弹窗变更所属分会；非独立运营模式下 getMemberJobList 强制以 branchId=0 拉取总会等级并通过 includeJobIds 兜底回显存量不一致等级。（`src/views/member/memberList/memberView.vue#L644-L658`, `src/views/member/memberList/memberView.vue#L778-L788`）
- **边界/异常**：URL 未携带 query.id 或 /admin/user/memberDetail 返回 errno !== 0 → 无 id 时跳过 requestDetail；接口失败时弹出 res.errmsg warning 提示且不挂载表单数据。（`src/views/member/memberList/memberView.vue#L485`, `src/views/member/memberList/memberView.vue#L611-L612`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：本页挂载了 17 个非 candidate 共享业务组件（包括 multForm、edit-form-answer、tag-box、member-archives、member-process、update-record、member-pay-record、company-staff、company-offer、member-cert-list、member-cert、member-news、follow-record、active-record、form-list、migrate-member-vis、current-referee），其内部各自承担独立的数据加载与增删改逻辑，未展开在本页入口切片中。（`src/views/member/memberList/memberView.vue#L56-L264`）
