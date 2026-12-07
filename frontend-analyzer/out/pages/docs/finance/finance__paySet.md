# `/finance/paySet` — 财务管理 > 缴费设置

- **`pageId`**：`finance__paySet` · **菜单域**：`finance` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/finance/payRecord/paySet.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2631-L2639`

## 一、页面概览

「缴费设置」页（/finance/paySet，routeName paySet）挂在「财务管理 -> 缴费设置」菜单下，用三个 Tab 分别配置会费模式、缴费设置与开票设置。左侧菜单显隐由后端返回的角色路径是否包含 /finance/paySet 动态重算（静态 meta.hidden 会被覆盖），该层只影响导航显示，不拦截已登录管理员通过 URL 直达，本路由也没有 meta.adminPerm 限制。页面自身直连 4 个后端接口（6 个调用点：/admin/chamberConfig/globalConfig 与 /admin/chamberConfig/updateGlobalConfig 各被调用两次）：/admin/role/list 拉角色池、/admin/chamberConfig/globalConfig 拉缴费与试用期配置、/admin/chamberConfig/updateGlobalConfig 保存缴费设置与试用天数、/admin/pay_notify/updateRolePayModel 保存各角色的会员模式；「开票设置」Tab 的支付方式与开票配置委托共享组件 pay-set（:subject-type="1" 表示会费缴纳场景）完成保存。三个 Tab 的「返 回」按钮统一走 Mixin 的 returnBack()：先关闭当前标签页再 router.go(-1) 回退上一页。

## 二、四层权限与入口约束

- **访问入口**：左侧导航「财务管理 -> 缴费设置」进入 /finance/paySet（父级路由 /finance 使用 Home 布局，title「财务管理」；子路由 path='paySet'、name='paySet'、component 动态 import @/views/finance/payRecord/paySet）；此外会员管理「会员等级」页（/user/JobSetting，jobType === 1）的「更多操作 -> 会费缴纳」下拉项也会 router.push 到 /finance/paySet；已登录管理员亦可直接在地址栏输入 URL 访问。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/finance/paySet`） · 静态隐藏：`True`
- 静态路由表为 asyncRouterMap 下 /finance 的二级路由 paySet 声明了 meta.hidden: true，但该静态标记不会成为最终菜单状态：permission.js 的 getAddRoute 在 L42-L44 按 `child.meta.hidden = child.meta.adminPerm ? getCurrentAdminLevel() < child.meta.adminPerm || !!child.meta.hidden : !checkPathExistence(role, route[i].path, path)` 重新计算每个子路由的 hidden。
- 本路由未配置 meta.adminPerm，因此走 else 分支：hidden 完全取决于后端 ChamberDetail 返回的菜单角色里是否存在 /finance/paySet —— 后端返回该路径时左侧「财务管理 -> 缴费设置」菜单显示，未返回时隐藏（这一层只影响左侧导航显隐，不影响路由注册与 URL 直达）。
- hardcodedHiddenOverrides 为空：除第 1 条提到的路由表静态 meta.hidden: true（会被 getAddRoute 重新计算覆盖）外，permission.js 里按产品/路径硬编码隐藏子路由的 hiddenPaths（只含 activityEditLive、activityEditDrawLots、activityEditExamLevel、activityEditSports、activityEditChess、activityEditOffineTrain）也不涉及本路由，因此本页没有额外的硬编码隐藏覆盖。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js L135 的路由白名单数组内（该数组仅含 /printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList），进入前必须已登录：getShId()、getAdminId()、getAuthorization() 任一为空都会被 beforeEach 重定向到 /login（仅当目标本身就是 /login 时放行）。
- 登录后先由 ChamberDetail 拉协会详情、getAddRoute 计算菜单、再 router.addRoutes 全量注册动态路由；beforeEach 在 L170-L178 只按登录态与 to.matched[].meta.adminPerm 拦截，本路由 adminPermGuardLevel 为 null，不会因后端菜单未下发而被拦住，地址栏直达照常进入页面。
- proRouter 依据运行时黑名单 productNot（初始为空数组）对 addRouter 做物理裁剪，本路由不在任何裁剪项内，不会被删除。

### 2.3 页内控件门控（`uiElementGuards`）
- 「角色」池与「会员模式」单选行都在同一个 `v-for="item in roleList"` 上并列 `v-if="item.roleCode<=3"`：roleCode 大于 3 的角色既不显示角色名，也不渲染会员模式单选组。
- 会员模式单选组写死三个选项：固定期限 `:label="1"`、动态会费 `:label="2"`、自然年会费 `:label="3"`，并通过 `v-model="item.memberModel"` 直接绑定到角色对象。
- 表格「试用会员权益期」列仅在第 2 行（`v-if='scope.$index==1'`，即「动态会费」行）渲染 el-icon-edit 编辑图标并绑定 `@click="dialogVisible_set=true"`；其余行只显示文案，没有编辑入口。
- 「入会试用期设置」弹窗只设置了 `:close-on-click-modal="false"`（点击遮罩不关闭），但未禁用右上角关闭按钮、也未设 `:close-on-press-escape="false"`（el-dialog 默认 show-close / close-on-press-escape 均为 true），因此点右上角 X 或按 ESC 同样能关闭且不会保存；试用天数输入框 `:maxlength='2' :minlength='0'` 并绑定 `@keyup.native='inputNum("dayCount")'`。
- 「缴费设置」Tab 中「只缴本年」是 el-switch（提示文案「仅自然年缴费模式有效」）；「允许欠费时长」`maxlength="4"`、placeholder「留空表示不启用」、逐字符经 `@input="onArrearsDaysInput"` 过滤；「自定义缴费说明」`maxlength="512"` 且 `show-word-limit`。
- 「开票设置」Tab 内嵌共享组件 pay-set（`ref="paySet"`、`:subject-type="1"`，即会费缴纳主体类型），其内部再按 `paySetObj.canInvoice > 0`、`subjectType === 1`、`paySetObj.offlinePay` 等条件渲染「可开专票 / 发票必填 / 默认申请发票 / 显示为票据 / 个人缴费仅可开个人发票 / 单位缴费仅限对公转账」等勾选项。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 4 条 xhy-api 后端接口契约（GET /admin/chamberConfig/globalConfig、POST /admin/chamberConfig/updateGlobalConfig、GET /admin/role/list、POST /admin/pay_notify/updateRolePayModel），均需经 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份后才可访问；全局 Axios 封装在发包前自动注入 shId / branchId 并附加 MD5 签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 调用 this.init()，init 内先执行 this.getRoleList() 再执行 this.getDayCount()，两处都没有 await，按源码顺序同步发起、无 await 阻塞、异步并发完成；getRoleList 以 { shId: this.$getShId() } 请求 /admin/role/list，errno !== 0 时仅弹出 warning(res.errmsg) 并提前 return，否则把 res.data 写入 this.roleList。（覆盖 `callId`: finance__paySet__c003__getRoleList）；结果：roleList 载入后，模板按 item.roleCode<=3 渲染左侧「角色」名称列与右侧「会员模式」单选行；接口异常时角色池保持为空数组，页面不渲染任何角色行与单选组。 （证据：`src/views/finance/payRecord/paySet.vue#L188-L190`, `src/views/finance/payRecord/paySet.vue#L276-L291`, `src/api/role.js#L4-L6`）
2. **[created]** 条件：无条件（与上一步在同一 init 调用内同步发起，无 await 等待 getRoleList 返回） → getDayCount() 以 { shId: this.$getShId() } 请求 /admin/chamberConfig/globalConfig 读取 memberProbation：仅在 `res.errno == 0` 时进入，若 `res.data == 0 || res.data` 成立则 `this.dayCount = res.data?.memberProbation || 0`，否则回落为 7，随后把表格第 2 行「试用会员权益期」文案改写为 `入会起${this.dayCount}日内有效`。（覆盖 `callId`: finance__paySet__c004__globalConfig）；结果：this.dayCount 取得后端会员试用天数（缺省 7 天兜底），「动态会费」行的试用权益期文案同步刷新；errno 非 0 时两者都不更新，页面保留初始值 dayCount=7 与文案「入会起7日内有效」。 （证据：`src/views/finance/payRecord/paySet.vue#L150-L186`, `src/views/finance/payRecord/paySet.vue#L293-L306`, `src/api/chamber.js#L167-L169`）

## 四、用户核心交互流

### 切换「缴费设置 / 开票设置」Tab 并按后端配置回填表单（`flow_switch_tab_reload`）
- **触发入口**：`顶部 Tab：「会费模式」/「缴费设置」/「开票设置」` / `@tab-click="handleClick"（el-tabs v-model="activeName"）`（`src/views/finance/payRecord/paySet.vue#L3-L4`, `src/views/finance/payRecord/paySet.vue#L91`, `src/views/finance/payRecord/paySet.vue#L127`）
- **前置条件**：activeName 初值为 'one'（「会费模式」），因此页面方法层面首屏只发 getRoleList 与 getDayCount，getChamberInfo 不会执行；但「开票设置」Tab 内嵌的 pay-set 组件外层 el-tab-pane 未设 lazy（Element UI 默认渲染全部页签内容），其 created 会在页面首次挂载时立即发起自身明细/账户请求（见 sideEffects 首条），这些属组件内部接口，不计入页面方法；切到「缴费设置」(name=pay) 或「开票设置」(name=two) 才会触发页面级回填请求 getChamberInfo
  1. 条件：仅在 `this.activeName === 'one'` 成立时 → handleClick 调用 this.init()，重新执行首屏同一套初始化——再次触发 getRoleList() 与 getDayCount()（对应 /admin/role/list 与 /admin/chamberConfig/globalConfig，调用点与生命周期第 1、2 步相同），用后端数据覆盖 this.roleList 与 this.dayCount。 → 结果：角色池与试用天数被后端数据重置，此前后端已保存的会员模式重新回填到各角色的 el-radio-group。 （`src/views/finance/payRecord/paySet.vue#L196-L202`, `src/views/finance/payRecord/paySet.vue#L276-L279`）
  2. 条件：仅在 `this.activeName === 'two' || this.activeName === 'pay'` 成立时 → handleClick 调用 getChamberInfo()，以 { shId: this.$getShId() } 请求 /admin/chamberConfig/globalConfig，errno !== 0 时只弹 warning(res.errmsg) 并 return，否则按字段逐个回填：「只缴本年」取 `res.memberFeeNaturalYearCurrentOnly === true || Number(res.memberFeeNaturalYearCurrentOnly) === 1`、自定义缴费说明取 `res.paymentDescription ?? ''`、允许欠费时长在 null/undefined/'' 时置空字符串否则 String(arrearsDays)、会员费开票取 `res.memberFeeInvoice ?? 1`。（`callId`: finance__paySet__c001__globalConfig） → 结果：「缴费设置」Tab 的开关、欠费时长输入框与自定义说明被后端配置回填；接口失败时保留上一次的值且不覆盖用户输入。 （`src/views/finance/payRecord/paySet.vue#L204-L219`, `src/api/chamber.js#L167-L169`）

### 保存各角色的会费模式（固定期限 / 动态会费 / 自然年会费）（`flow_save_member_model`）
- **触发入口**：`「会费模式」Tab 底部「保存」按钮` / `@click="save"`（`src/views/finance/payRecord/paySet.vue#L70-L73`）
- **前置条件**：需先在 roleCode<=3 的角色行上选择会员模式（单选值直接写入 item.memberModel，无本地校验）；点击后必须先通过 $confirm「您确定要保存吗？」二次确认才会发包
  1. 条件：无条件（点击即弹出二次确认，未确认前不发请求） → save() 调用 `this.$confirm('您确定要保存吗？', '提示', { type: 'warning' })` 弹出确认框；此步只创建确认框，不产生任何接口请求。 → 结果：用户在「确定 / 取消」之间选择；取消时进入空的 catch 分支，静默结束、不发包。 （`src/views/finance/payRecord/paySet.vue#L321-L324`, `src/views/finance/payRecord/paySet.vue#L329-L330`）
  2. 条件：仅在用户点击二次确认的「确定」、进入 then 分支时 → 把 `JSON.stringify(this.roleList)` 生成的 JSON 字符串直接作为 params 传给 updateRolePayModel（内部 `http.json('/pay_notify/updateRolePayModel', params)`）提交全部角色的会员模式与角色配置，再按 `res.errno === 0 ? 'success' : 'warning'` 提示 res.errmsg。（`callId`: finance__paySet__c006__updateRolePayModel） → 结果：成功时 toast 提示后端返回的成功文案，失败时以 warning 提示 res.errmsg；页面自身不重拉角色列表，界面保留提交前的单选状态。 （`src/views/finance/payRecord/paySet.vue#L325-L328`, `src/api/role.js#L23-L26`）

### 保存缴费设置（只缴本年 / 允许欠费时长 / 自定义缴费说明）（`flow_save_pay_setting`）
- **触发入口**：`「缴费设置」Tab 底部「保存」按钮` / `@click="savePay"`（`src/views/finance/payRecord/paySet.vue#L121-L124`）
- **前置条件**：「允许欠费时长」逐字符经 `@input="onArrearsDaysInput"` 清洗：`String(value ?? '').replace(/[^\d]/g, '').slice(0, 4)`，最多 4 位数字；「只缴本年」开关与「自定义缴费说明」textarea 直接双向绑定，无额外校验
  1. 条件：无条件（点击「保存」先做本地校验） → savePay() 先调用 parseMemberFeeArrearsDays()：`String(this.memberFeeArrearsDays ?? '').trim()` 为空则返回 null（表示不启用）；`!/^\d+$/.test(text) || days > 3650` 成立时提示「允许欠费时长须为 0 到 3650 的整数，留空表示不启用」并返回 false。 → 结果：校验通过得到合法天数或 null；校验失败返回 false，调用方随即 `if (memberFeeArrearsDays === false) { return; }` 终止流程、不发包。 （`src/views/finance/payRecord/paySet.vue#L221-L223`, `src/views/finance/payRecord/paySet.vue#L229-L246`）
  2. 条件：仅在 parseMemberFeeArrearsDays() 未返回 false 时 → 调用 updateGlobalConfig 提交 { shId: this.$getShId(), memberFeeNaturalYearCurrentOnly: this.memberFeeNaturalYearCurrentOnly, paymentDescription: this.paymentDescription, memberFeeArrearsDays: 合法天数或 null, memberFeeArrearsDaysSet: true }，回调按 `res.errno === 0 ? 'success' : 'warning'` 提示 res.errmsg。（`callId`: finance__paySet__c002__updateGlobalConfig） → 结果：缴费设置落库，其中 memberFeeArrearsDaysSet 恒为 true，用于区分「用户显式设置为不启用（提交 null）」与「从未设置过」；成功/失败均只做 toast，不关闭页面也不重拉数据。 （`src/views/finance/payRecord/paySet.vue#L242-L256`, `src/api/chamber.js#L171-L173`）

### 打开「入会试用期设置」弹窗并保存试用天数（`flow_probation_dialog`）
- **触发入口**：`「试用会员权益期」第 2 行右侧编辑图标（el-icon-edit）` / `@click="dialogVisible_set=true"`（`src/views/finance/payRecord/paySet.vue#L53-L65`）
- **前置条件**：编辑图标仅在 `scope.$index==1`（「动态会费」行）渲染，其他行没有入口；弹窗 `:close-on-click-modal="false"`，点击遮罩不会关闭
  1. 条件：无条件（入口本身已由 scope.$index==1 限定） → 点击编辑图标把 dialogVisible_set 置为 true，打开「入会试用期设置」弹窗（width 500px、center），表单内「试用天数」输入框回显当前 this.dayCount；此步不发请求。 → 结果：弹窗打开并可编辑试用天数，`:maxlength='2'` 限两位，键盘输入经 inputNum('dayCount') 过滤非数字字符。 （`src/views/finance/payRecord/paySet.vue#L55-L59`, `src/views/finance/payRecord/paySet.vue#L76-L83`）
  2. 条件：仅在用户点击「确 定」时 → submit_set() 先把 tableData[1]['3'] 改写为 `入会起${this.dayCount}日内有效`，再以 { memberProbation: this.dayCount, shId: this.$getShId() } 调用 updateGlobalConfig；回调里按 `res.errno === 0` 提示「设置成功！」否则提示 res.errmsg，并再次写入同一文案；`this.dialogVisible_set = false` 写在 .then 之外，同步立即关闭弹窗。（`callId`: finance__paySet__c005__updateGlobalConfig） → 结果：试用天数提交到 /admin/chamberConfig/updateGlobalConfig（仅带 memberProbation 与 shId 两个字段），表格第 2 行文案立即变更为「入会起N日内有效」，弹窗无论成功失败都立即关闭。 （`src/views/finance/payRecord/paySet.vue#L85`, `src/views/finance/payRecord/paySet.vue#L308-L319`）
  3. 条件：仅在用户点击「取 消」时 → `@click="dialogVisible_set = false"` 直接关闭弹窗，不调用 submit_set、不发请求，也不改写 tableData。 → 结果：弹窗关闭，不调用 submit_set、不发请求，表格第 2 行文案保持旧值；但「试用天数」el-input 的 v-model 直接绑定 this.dayCount，取消（或点 X / 按 ESC）前已输入的数值会留在 this.dayCount 中，再次打开弹窗会显示该未保存值。 （`src/views/finance/payRecord/paySet.vue#L86`）

### 保存「开票设置」Tab 的支付与开票配置（委托共享组件 pay-set）（`flow_save_invoice_setting`）
- **触发入口**：`「开票设置」Tab 底部「保存」按钮` / `@click="saveInvoice"`（`src/views/finance/payRecord/paySet.vue#L129-L132`）
- **前置条件**：「开票设置」Tab 内已挂载共享组件 pay-set（`ref="paySet"`、`:subject-type="1"`），表单由该组件自渲染；saveInvoice 用可选链 `this.$refs.paySet?.savePaySetting("0")` 调组件方法；pay-set 随页面挂载即存在（Tab 未设 lazy），正常点击时 ref 必然存在，可选链只是防御性写法
  1. 条件：无条件 → saveInvoice() 通过 `this.$refs.paySet?.savePaySetting("0")` 委托内嵌共享组件保存：组件内先用 getParams('0') 组装 paySetObj（支付方式、开票设置、支付说明等）+ subjectId='0' + type=this.subjectType + shId，再调用 paySettingSave 提交；组件在 subjectType===1 且 errno===0 时提示「会费缴纳支付设置保存成功!」，errno 非 0 时提示「支付设置保存失败」。 → 结果：会费缴纳场景的支付方式与开票配置由子组件自身保存成功；该接口不在本页契约 apiCalls 内（组件内部 4 个接口），因此本步骤不产生页面级 callId。 （`src/views/finance/payRecord/paySet.vue#L127-L133`, `src/views/finance/payRecord/paySet.vue#L258-L260`, `src/components/xhyPaySet/paySet.vue#L326-L341`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `finance__paySet__c001__globalConfig` | getChamberInfo | `GET /admin/chamberConfig/globalConfig` | `c74ce41a7914b00ea3ed122f9cda336b7918befc211c639d58d2204ac9f20fd0` | - | `src/views/finance/payRecord/paySet.vue#L205-L207` |
| `finance__paySet__c002__updateGlobalConfig` | 保存 | `POST /admin/chamberConfig/updateGlobalConfig` | `e179183d22b6b71103fe6c34f6cdcebdca1bdf2afa25d3a8a77bbc16e80658d1` | if (memberFeeArrearsDays === false) { return; } | `src/views/finance/payRecord/paySet.vue#L247-L253` |
| `finance__paySet__c003__getRoleList` | getRoleList | `GET /admin/role/list` | `d0b11412a10fcaef187b58b5550194a47a6e5eed96e6a7aa4df7ade6a0f55b25` | - | `src/views/finance/payRecord/paySet.vue#L283-L285` |
| `finance__paySet__c004__globalConfig` | getDayCount | `GET /admin/chamberConfig/globalConfig` | `c74ce41a7914b00ea3ed122f9cda336b7918befc211c639d58d2204ac9f20fd0` | - | `src/views/finance/payRecord/paySet.vue#L294-L296` |
| `finance__paySet__c005__updateGlobalConfig` | 确 定 | `POST /admin/chamberConfig/updateGlobalConfig` | `e179183d22b6b71103fe6c34f6cdcebdca1bdf2afa25d3a8a77bbc16e80658d1` | - | `src/views/finance/payRecord/paySet.vue#L314` |
| `finance__paySet__c006__updateRolePayModel` | 保存 | `POST /admin/pay_notify/updateRolePayModel` | `1dbb1fd31f63685233dc7f785a329a9fd3dd3f534a70c5a13884e3df7898feab` | - | `src/views/finance/payRecord/paySet.vue#L326` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `finance__paySet__c001__globalConfig` | `data.memberFeeInvoice` | `memberFeeInvoice` | 是 | - | `src/views/finance/payRecord/paySet.vue#L210` |
| `finance__paySet__c001__globalConfig` | `data.memberFeeNaturalYearCurrentOnly` | `memberFeeNaturalYearCurrentOnly` | 是 | - | `src/views/finance/payRecord/paySet.vue#L211` |
| `finance__paySet__c001__globalConfig` | `data.memberFeeNaturalYearCurrentOnly` | `memberFeeNaturalYearCurrentOnly` | 是 | - | `src/views/finance/payRecord/paySet.vue#L212` |
| `finance__paySet__c001__globalConfig` | `data.paymentDescription` | `paymentDescription` | 是 | - | `src/views/finance/payRecord/paySet.vue#L213` |
| `finance__paySet__c001__globalConfig` | `data.memberFeeArrearsDays` | `memberFeeArrearsDays` | 是 | - | `src/views/finance/payRecord/paySet.vue#L214` |
| `finance__paySet__c004__globalConfig` | `data.memberProbation` | `memberProbation` | 是 | - | `src/views/finance/payRecord/paySet.vue#L299` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyPaySet__paySet`（`src/components/xhyPaySet/paySet.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyPaySet__paySet`：「开票设置」Tab 内嵌共享组件 pay-set（tagName pay-set、ref="paySet"、:subject-type="1" 会费缴纳主体类型），承载「支付方式（微信支付 / 对公转账 / 支付凭证必填）」与「开票设置（开票类型下拉 2 全部可开票 / 1 仅对公转账开票 / 3 仅限单位开票 / 0 全部不可开票、可开专票、发票必填、默认申请发票、显示为票据、个人缴费仅可开个人发票）」表单；组件自身 created 内调用 getDetail() → paySettingDetail(type=1, shId) 与 initOfflineSetData() → getCorporateAccount，明细成功后 initPaySetData() → chamberPayInfo；由于外层 el-tab-pane 未设 lazy，组件随页面首次渲染即挂载，上述请求在首屏就会发出，但它们均属组件内部接口，不属本页契约 apiCalls。（`src/views/finance/payRecord/paySet.vue#L127-L133`, `src/components/xhyPaySet/paySet.vue#L252-L255`, `src/components/xhyPaySet/paySet.vue#L351-L368`, `src/components/xhyPaySet/paySet.vue#L396-L405`, `src/components/xhyPaySet/paySet.vue#L457-L463`）
- **[route_navigation]** `this.$router.go(-1)`：三个 Tab 的「返 回」按钮都绑定 returnBack()（来自本地 Mixin src/common/mixin.js），执行顺序为 this.$closeTagView() 关闭当前标签页 → this.$router.go(-1) 返回上一页，即回退到进入「缴费设置」之前的页面。（`src/views/finance/payRecord/paySet.vue#L72`, `src/views/finance/payRecord/paySet.vue#L123`, `src/views/finance/payRecord/paySet.vue#L131`, `src/common/mixin.js#L422-L426`）
- **[api_mutation]** `/admin/chamberConfig/updateGlobalConfig`：本页两处写操作共用同一接口（http.json → POST /admin/chamberConfig/updateGlobalConfig）：savePay 提交缴费设置，带 shId / memberFeeNaturalYearCurrentOnly / paymentDescription / memberFeeArrearsDays / memberFeeArrearsDaysSet=true；submit_set 只提交 shId / memberProbation 两个字段保存试用天数。（`src/views/finance/payRecord/paySet.vue#L247-L253`, `src/views/finance/payRecord/paySet.vue#L310-L317`, `src/api/chamber.js#L171-L173`）
- **[api_mutation]** `/admin/pay_notify/updateRolePayModel`：「会费模式」保存把整个 roleList 用 JSON.stringify 序列化成 JSON 字符串后直接作为 params 提交（http.json → POST /admin/pay_notify/updateRolePayModel），用于持久化 roleList 中全部角色对象的配置与 memberModel：模板只展示/可编辑 roleCode<=3 的角色，但提交的是 /admin/role/list 返回的整个 roleList（含未被模板展示的角色）。（`src/views/finance/payRecord/paySet.vue#L325-L328`, `src/api/role.js#L23-L26`）

- **边界/异常**：「允许欠费时长」输入既非纯数字（`!/^\d+$/.test(text)`）又或数值大于 3650 → parseMemberFeeArrearsDays 返回 false 并提示「允许欠费时长须为 0 到 3650 的整数，留空表示不启用」，savePay 在 `if (memberFeeArrearsDays === false) { return; }` 处直接返回，整笔缴费设置不提交。（`src/views/finance/payRecord/paySet.vue#L229-L240`, `src/views/finance/payRecord/paySet.vue#L243-L246`）
- **边界/异常**：「允许欠费时长」留空（trim 后为空字符串） → 校验函数返回 null 而不是 false，保存照常提交，memberFeeArrearsDays 传 null 表示「不启用欠费宽限」，同时 memberFeeArrearsDaysSet 仍为 true。（`src/views/finance/payRecord/paySet.vue#L230-L233`, `src/views/finance/payRecord/paySet.vue#L247-L252`）
- **边界/异常**：/admin/role/list、/admin/chamberConfig/globalConfig 返回 errno !== 0 → getRoleList 与 getChamberInfo 只执行 `this.$message.warning(res.errmsg)` 后 return，不覆盖 roleList 与表单字段；getDayCount 用 `if (res.errno == 0)` 包住全部赋值，异常时 dayCount 保持初始 7、表格文案保持「入会起7日内有效」。（`src/views/finance/payRecord/paySet.vue#L286`, `src/views/finance/payRecord/paySet.vue#L208`, `src/views/finance/payRecord/paySet.vue#L297-L304`）
- **边界/异常**：试用天数输入非法字符或超出 0-90 范围 → inputNum 会先做 `replace(/^(0{1}[0-9])|[^\d]/g, '').slice(0, 2)` 清洗，但范围拦截写作 `if (key == 'dayCount' & (this[key] < 0 || this[key] > 90))` —— 用单个 `&` 位运算把字符串 'dayCount' 与布尔值相与，结果恒为 0（假），因此「请输入数字0-90之间」提示分支实际不会执行，超大值只能被 slice(0, 2) 限制为两位数字。（`src/views/finance/payRecord/paySet.vue#L263-L270`, `src/views/finance/payRecord/paySet.vue#L80-L81`）
- **边界/异常**：「入会试用期设置」弹窗点「确 定」时 /admin/chamberConfig/updateGlobalConfig 返回失败 → 回调按 errno 提示 res.errmsg（失败不提示「设置成功！」），但 `this.dialogVisible_set = false` 写在 .then 之外会同步立即关闭弹窗，用户需重新点开才能重试；同时表格第 2 行文案已在发请求前被改成本次输入的 N 天，即使保存失败也显示新值。（`src/views/finance/payRecord/paySet.vue#L308-L319`）
- **边界/异常**：「会费模式」保存时在 $confirm 上点「取消」 → Promise 走 catch 分支，而 catch 是空函数体，既不提示也不发包，页面静默停留在原状态。（`src/views/finance/payRecord/paySet.vue#L322-L331`）
- **边界/异常**：用户在「会员模式」上改了单选但未保存就切走再切回「会费模式」Tab → handleClick 判到 activeName === 'one' 会重新调用 init()，重新拉 /admin/role/list 与 /admin/chamberConfig/globalConfig 并整体覆盖 this.roleList / this.dayCount，未保存的 memberModel 改动被后端数据覆盖且没有任何「未保存」提示。（`src/views/finance/payRecord/paySet.vue#L196-L202`, `src/views/finance/payRecord/paySet.vue#L276-L279`, `src/views/finance/payRecord/paySet.vue#L287`）
- **边界/异常**：「开票设置」点「保存」时 `this.$refs.paySet` 取不到（防御性分支，正常不可达） → saveInvoice 使用可选链 `this.$refs.paySet?.savePaySetting("0")`，ref 为空时短路返回，既不弹提示也不发请求，等同于点击无效；但「开票设置」Tab 的 el-tab-pane 未设 lazy，pay-set 随页面首次渲染即挂载，正常操作时 ref 必然存在，该分支实际不可达。（`src/views/finance/payRecord/paySet.vue#L258-L260`, `src/views/finance/payRecord/paySet.vue#L127-L133`）
- **边界/异常**：任一接口在网络/HTTP 层失败（axios 响应拦截器先弹「后台不能连接，请检查网络或联系协会易系统管理员」再 reject），而不是返回 errno !== 0 → getRoleList、getDayCount、getChamberInfo、savePay、submit_set、save 只在 .then 中处理 errno，组件内 paySettingDetail / paySettingSave / chamberPayInfo / getCorporateAccount 同样只注册 .then：回调不执行、界面保持原值，同时产生未捕获 rejection；save() 的 .catch 只兜住 $confirm 的取消，不会捕获 updateRolePayModel 的 reject；getRoleList 外层 new Promise 在失败时既未 resolve 也未 reject，会永久 pending。（`src/plugins/axios.js#L177-L196`, `src/views/finance/payRecord/paySet.vue#L281-L291`, `src/views/finance/payRecord/paySet.vue#L247-L256`, `src/views/finance/payRecord/paySet.vue#L321-L331`, `src/components/xhyPaySet/paySet.vue#L337-L341`, `src/components/xhyPaySet/paySet.vue#L368-L392`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：「开票设置」Tab 内嵌共享组件 pay-set（impactCertainty=conditional，内部 4 个接口：paySettingSave / paySettingDetail / chamberPayInfo / getCorporateAccount）的字段校验与保存链路未在本页断言内展开：页面仅在「保存」时通过 ref 调 savePaySetting("0") 委托保存，组件自身还在 created 内调 getDetail() 触发明细查询。这些调用不计入本页契约 apiCalls，故未见 callId 覆盖。（`src/views/finance/payRecord/paySet.vue#L127-L133`, `src/views/finance/payRecord/paySet.vue#L258-L260`, `src/components/xhyPaySet/paySet.vue#L252-L255`）
- **[runtime_dependent]**（`refId=None`）：页面可配置的角色范围与左侧菜单是否出现都依赖运行时后端数据：角色列表来自 /admin/role/list 且只有 roleCode<=3 的角色可配会员模式，菜单显隐取决于 ChamberDetail 返回的菜单角色是否包含 /finance/paySet。静态切片无法确定具体协会最终展示哪些角色与菜单项。（`src/views/finance/payRecord/paySet.vue#L25-L41`, `src/permission.js#L42-L44`）
