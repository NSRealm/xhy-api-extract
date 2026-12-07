# `/finance/goldCoupons` — 财务管理 > 代金券

- **`pageId`**：`finance__goldCoupons` · **菜单域**：`finance` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/finance/goldCoupons.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`, `FE-MIXIN-01`
- **源码证据**：`src/router/index.js#L2612-L2619`

## 一、页面概览

「代金券」页（/finance/goldCoupons）位于「财务管理 -> 代金券」，是协会查看活动类代金券发放清单的明细页：列表展示事项名称、代金券名称、持有人、面额、数量、已使用数量、起止时间与备注，顶部支持按事项名称联想筛选与单位/姓名关键字检索，并提供单个发放与批量发放两个 coupon-given 共享组件入口、逐行「修改」持有人（单位券换单位、个人券换人）与「删除」代金券。首屏 created 直接调用 GET /admin/voucher/list 拉取第一页数据，事项名称联想走 GET /admin/signUp/lastSignInfos，写操作走 POST /admin/voucher/delete 与 POST /admin/voucher/changeOwner。左侧菜单显隐由后端 res.path 匹配重算 meta.hidden，本路由须登录且不在 whiteList 内，但不按后端菜单路径拦截 URL 直达；点击持有人按 ownerType 分流到 company-drawer 或全局 toUser / toMember 抽屉，「返 回」按钮执行 router.go(-1) 回退上一页。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「财务管理 -> 代金券」进入 /finance/goldCoupons（routeName=goldCoupons，asyncRouterMap 子路由）；另可从「报名审核」页（/dashboard/signUpAudit）顶部「更多功能」下拉中选择「代金券」项（command=gotoGoldCoupons → handleMoreCommand → gotoGoldCoupons() → this.$router.push({path: '/finance/goldCoupons'})）进入；已登录管理员也可直接使用 URL 访问（本路由不按后端菜单路径拦截直达）。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/finance/goldCoupons`） · 静态隐藏：`False`
- 路由声明在 asyncRouterMap 中，meta 仅含 title: '代金券'，既未声明静态 hidden 隐藏，也未声明 meta.adminPerm
- 左侧菜单显隐由 permission.js getAddRoute 按后端返回的 res.path 是否包含该路径重算 child.meta.hidden（src/permission.js#L42-L44）：后端下发 /finance/goldCoupons 时左侧菜单显示，未下发时隐藏；该计算只作用于左侧导航渲染，不参与路由注册与 URL 直达判定

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 的 whiteList（/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）之内，进入前须通过登录态校验：取不到 shId / adminId / getAuthorization() 时由 beforeEach 重定向到 /login
- 登录后动态路由经由 router.addRoutes 全量注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 做拦截；本路由未声明 meta.adminPerm，因此无管理级别限制，也不会因后端菜单未下发而拦截 URL 直达

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部工具区常驻渲染两个 coupon-given 实例：无 type 属性者为单个发放，`type="batch"` 者为批量发放，二者发放回调均绑定 @couponGivenCallBack="_search"（L22-L23）
- answer-vis 以 `ref="answer"` 常驻挂载于表格下方（L75），本页脚本未出现任何 $refs.answer 调用或打开入口
- 「修改持有人」弹窗 el-dialog 由 `:visible.sync="changeOwnerVis"` 控制；表单标签随 changeOwnerIsCompany（currentVoucher?.ownerType === 0）在「选择单位:」与「选择人员:」之间切换，`chose-member-user` 的 `:key="changeOwnerTarget"` 使弹窗每次按 company / user 类型重建选择器（L77-L92、L135-L142）
- 已选持有人区 `v-if="!newOwner"` 显示「暂无」，否则渲染可关闭的 el-tag 展示 newOwner.name，关闭时 @close="handleCloseOwner"（L84-L91）
- 操作列「修改」「删除」对所有行无条件渲染，删除按钮无 disabled 或状态限制（L57-L66）
- el-pagination 的 @size-change 走 _search（page 重置为 1），@current-change 走 requestList（保留当前 page）（L69-L73）
- 持有人列统一以 ownerName 渲染可点击链接（渲染不按 row.ownerType 区分）；点击均触发 handleOwnerClick(scope.row)，由处理函数按 ownerType 分流：ownerType=0 走单位券分支、ownerType=1 走个人券分支（L36-L41、L184-L193）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 4 条直接关联的 xhy-api 后端接口契约（/admin/voucher/list、/admin/signUp/lastSignInfos、/admin/voucher/delete、/admin/voucher/changeOwner）均受 org.springframework.security.web.authentication.AuthenticationFilter 与 com.shy.common.auth.filter.TokenAuthenticationManager 的 Bearer Token 身份校验保护；全局 Axios 封装在发包前自动注入 shId / branchId 并计算 MD5 sign 与 signTimeStamp 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 钩子直接调用 this.requestList()：以 shId=$getShId()、page=1、size=10、keyword=this.keyword||null、subjectId=this.subjectId||null、type=this.type||0 组装参数调用 GET /admin/voucher/list；该请求为页面首个后端调用，且未 await。（覆盖 `callId`: finance__goldCoupons__c001__getCouponList）；结果：res.errno !== 0 时仅 $message.warning(res.errmsg) 且不赋值；成功时写入 list（并为每条补 index 与 decodeURI(username)）与 total，渲染「数量：{{total || 0}}」与表格首屏。 （证据：`src/views/finance/goldCoupons.vue#L170-L172`, `src/views/finance/goldCoupons.vue#L209-L239`, `src/views/finance/goldCoupons.vue#L219`）

## 四、用户核心交互流

### 切换代金券事项类型后重新查询（`flow_filter_by_type`）
- **触发入口**：`事项类型下拉（当前仅「活动」一项）` / `@change="_search('type')"`（`src/views/finance/goldCoupons.vue#L9-L12`）
- **前置条件**：下拉以 el-select slot="prepend" 内嵌在「请输入名称」的 el-autocomplete 中，选项仅 `:value="0" label="活动"`
  1. 条件：无条件 → _search('type') 是 debounce(function(){...}, 500) 的防抖方法：type==='type' 时先清空 subjectId 与 subjectName，再 page=1 并调用 requestList 重新请求 GET /admin/voucher/list（type 取 this.type||0）。 → 结果：事项筛选（subjectId / subjectName）被重置、页码回到第 1 页；keyword 不在 _search('type') 的清空范围内、继续参与查询，列表按新类型重新渲染。 （`src/views/finance/goldCoupons.vue#L241-L248`, `src/views/finance/goldCoupons.vue#L209-L219`）

### 按单位名称或姓名关键字检索代金券（`flow_search_keyword`）
- **触发入口**：`请输入单位或姓名搜索（el-input，clearable，maxlength=100）` / `@input="_search"`（`src/views/finance/goldCoupons.vue#L18-L20`）
  1. 条件：无条件（每次输入都触发，实际执行被 500ms 防抖合并） → 关键字变更进入 _search 防抖队列，防抖到期后 page=1 并调用 requestList，以 keyword=this.keyword||null 请求 GET /admin/voucher/list。 → 结果：列表按新关键字刷新并复位到第 1 页；total 同步更新到顶部「数量」。 （`src/views/finance/goldCoupons.vue#L18-L20`, `src/views/finance/goldCoupons.vue#L241-L248`）

### 事项名称联想并选中事项筛选（`flow_search_subject`）
- **触发入口**：`请输入名称（el-autocomplete，:fetch-suggestions="searchSubjectName"）` / `@select="selectSubject"、@clear="autocompleteBlur"`（`src/views/finance/goldCoupons.vue#L7-L8`）
- **前置条件**：联想候选来自 getLastSignInfos，且返回列表首项被 unshift 为「全部事项」(id 0)
  1. 条件：仅在 el-autocomplete 触发 fetch-suggestions 联想时 → searchSubjectName(title, cb) → getLastSignInfos(title)：以 shId=$getShId()、`type: this.type + 1`（活动类型 0 → 传 1）、title=title||null 请求 GET /admin/signUp/lastSignInfos，把每条映射为 value=item.title，并在数组首位插入 {value:'全部事项', id:0} 后回调 cb(list)。（`callId`: finance__goldCoupons__c002__lastSignInfos） → 结果：联想下拉展示「全部事项」+ 后端返回的活动事项标题；请求被 reject（网络/HTTP 异常）时进入 catch，console.error 后 resolve([])，下拉为空（不会插入「全部事项」）；只有接口正常返回但 res.data 为空时才只剩「全部事项」一项。 （`src/views/finance/goldCoupons.vue#L251-L276`, `src/views/finance/goldCoupons.vue#L260-L264`）
  2. 条件：仅在从联想列表选中某一项时 → selectSubject(item)：写入 subjectId=item.subjectId||'' 后调用 this._search()（不带 'type'，因此不清空已选事项），_search 防抖到期后 page=1 并 requestList。 → 结果：列表按 subjectId 过滤并刷新，选中事项名称回填到输入框（v-model=subjectName）。 （`src/views/finance/goldCoupons.vue#L278-L282`）
  3. 条件：仅在点击输入框清除图标（@clear）时 → autocompleteBlur() 先 document.activeElement.blur()，再调用 _search('type') 清空 subjectId / subjectName 并重置分页重新查询。 → 结果：事项筛选被完全清除，列表回到未按事项过滤的第 1 页数据。 （`src/views/finance/goldCoupons.vue#L371-L374`, `src/views/finance/goldCoupons.vue#L241-L248`）

### 删除一条代金券（`flow_delete_coupon`）
- **触发入口**：`删除` / `@click="deleteCouponCode(scope.row)"`（`src/views/finance/goldCoupons.vue#L62`）
- **前置条件**：先弹出 $confirm 二次确认「您确定要删除吗？删除后关联数据会丢失且不可恢复，请谨慎操作！」（type: warning），确认后才会发包
  1. 条件：仅在用户在确认框中点击确定时 → deleteCouponCode(row) 组装 params {voucherId: row.id, shId: this.$getShId()} 并 await POST /admin/voucher/delete。（`callId`: finance__goldCoupons__c003__deleteCoupon） → 结果：按 res.errno === 0 选择 success / warning 提示 res.errmsg。 （`src/views/finance/goldCoupons.vue#L285-L297`, `src/views/finance/goldCoupons.vue#L292`）
  2. 条件：仅在 deleteCoupon 请求正常返回（HTTP 层未 reject）时；业务 errno 为 0 或非 0 都会继续刷新列表，请求 reject 则被外层空 catch 吞掉、不会执行到此步 → 调用 this.requestList() 重新拉取当前页 GET /admin/voucher/list；若返回列表为空且 this.page !== 1，则先把 page 减 1 再递归 requestList。 → 结果：列表与「数量」按删除后的真实数据刷新，删空当前页时自动回退一页。 （`src/views/finance/goldCoupons.vue#L294`, `src/views/finance/goldCoupons.vue#L225-L229`）

### 修改代金券持有人（单位券换单位 / 个人券换人）（`flow_change_owner`）
- **触发入口**：`修改` / `@click="changeOwnerDialog(scope.row)"`（`src/views/finance/goldCoupons.vue#L61`）
- **前置条件**：「修改持有人」弹窗打开后必须先通过 chose-member-user 选中新持有人，否则「确 定」只做前端校验提示；新持有人类型由 changeOwnerIsCompany（currentVoucher?.ownerType === 0）决定：单位券只能选单位、个人券只能选人
  1. 条件：无条件 → changeOwnerDialog(row)：记录 currentVoucher=row、清空 newOwner、置 changeOwnerVis=true，并在 $nextTick 中调用 this.$refs.changeOwnerUser?.reset() 清掉上一次选择；弹窗内 chose-member-user 以 :chose-type="changeOwnerTarget" 渲染单位或人员选择器。 → 结果：弹出「修改持有人」对话框，标题标签与选择器类型随券类型切换，已选区显示「暂无」。 （`src/views/finance/goldCoupons.vue#L299-L306`, `src/views/finance/goldCoupons.vue#L77-L92`, `src/views/finance/goldCoupons.vue#L139-L142`）
  2. 条件：弹窗打开期间 chose-member-user 每次触发 change（含 reset() 抛出的空选中）都会进入此方法，仅当选中对象含有效 companyId（单位券）/ userId（个人券）时才写入 newOwner → handleChangeOwner(value)：单位券要求 value.companyId 存在，写入 newOwner={id: value.companyId, name: value.companyName||''}；个人券要求 value.userId 存在，写入 newOwner={id: value.userId, name: value.username||''}；缺 id 时直接 return 不赋值。 → 结果：已选区由「暂无」切换为可关闭的 el-tag，展示新持有人姓名/单位名称。 （`src/views/finance/goldCoupons.vue#L80-L82`, `src/views/finance/goldCoupons.vue#L308-L324`）
  3. 条件：仅在点击「确 定」且 newOwner 非空、isIdEmpty(newOwner.id) 为假时 → confirmChangeOwner() 先 $confirm 二次确认「您确定要修改代金券持有人吗？」，确认后组装 params {voucherId: currentVoucher.id, newOwnerId: newOwner.id, newOwnerType: changeOwnerIsCompany ? 0 : 1, shId} 并 await POST /admin/voucher/changeOwner。（`callId`: finance__goldCoupons__c004__changeOwner） → 结果：按 res.errno === 0 选择 success / warning 提示 res.errmsg。 （`src/views/finance/goldCoupons.vue#L95`, `src/views/finance/goldCoupons.vue#L332-L359`, `src/views/finance/goldCoupons.vue#L348`）
  4. 条件：仅在 changeOwner 返回 res.errno === 0 时 → 关闭弹窗（changeOwnerVis=false），调用 resetData() 清空 list/page/total/subjectId/newOwner/currentVoucher，再调用 requestList() 重新查询第一页。 → 结果：列表按新的持有人关系刷新；失败时弹窗保持打开、列表不刷新，便于重试。 （`src/views/finance/goldCoupons.vue#L349-L355`, `src/views/finance/goldCoupons.vue#L361-L369`）

### 点击持有人查看单位 / 个人 / 会员档案抽屉（`flow_owner_drawer`）
- **触发入口**：`持有人列「{{ scope.row.ownerName }}」链接` / `@click="handleOwnerClick(scope.row)"`（`src/views/finance/goldCoupons.vue#L36-L41`）
- **前置条件**：ownerType=0 为单位券、ownerType=1 为个人券（源码注释：ownerType=0为单位，ownerType=1为个人）
  1. 条件：仅在 row.ownerType === 1 时 → handleOwnerClick 调用全局 drawerOpen({type:'toUser', idObj:{userId: row.ownerId}})，由 commonMixins 在 $nextTick 内取 this.$refs.userDrawer 并执行 openDrawer(idObj)。 → 结果：打开全局个人用户抽屉，展示该持有人档案。 （`src/views/finance/goldCoupons.vue#L184-L193`, `src/views/finance/goldCoupons.vue#L191`, `src/common/mixins/commonMixins.js#L38-L58`）
  2. 条件：仅在 row.ownerType === 0 时 → handleOwnerClick 调用 openCompanyDrawer(row)：若 !row.ownerId && !row.memberId 直接 $message.warning('数据有误')；若 row.memberId 且 !isIdEmpty(row.memberId) 走 drawerOpen({type:'toMember', idObj:{memberId}})；否则以 this.$refs.companyDrawer.openDrawer({companyId: row.ownerId, companyName: row.ownerName || ''}) 打开单位抽屉。 → 结果：单位券持有人按有无会员关系分流到会员抽屉或单位档案抽屉。 （`src/views/finance/goldCoupons.vue#L186-L206`, `src/views/finance/goldCoupons.vue#L198`, `src/views/finance/goldCoupons.vue#L106`）

### 发放代金券（单个 / 批量）后刷新列表（`flow_coupon_given`）
- **触发入口**：`coupon-given 组件（默认单个发放实例、type="batch" 批量发放实例）` / `@couponGivenCallBack="_search"`（`src/views/finance/goldCoupons.vue#L22-L23`）
- **前置条件**：两个实例均在顶部工具区常驻渲染，无 v-if 限制；发放动作本身由共享组件内部完成，父页只消费其 couponGivenCallBack 回调
  1. 条件：仅在 coupon-given 内部发放成功并抛出 couponGivenCallBack 时 → 父页收到回调后执行 _search（500ms 防抖）：page=1 并调用 requestList 重新请求 GET /admin/voucher/list，使新发放的代金券出现在列表中。 → 结果：列表回到第 1 页并按最新发放结果刷新，「数量」同步更新。 （`src/views/finance/goldCoupons.vue#L22-L23`, `src/views/finance/goldCoupons.vue#L241-L248`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返 回` / `@click="returnBack()"`（`src/views/finance/goldCoupons.vue#L24`）
  1. 条件：无条件 → returnBack() 执行 this.$router.go(-1)，回退到浏览器历史中的上一页。 → 结果：离开本页返回上一页；若本页为直接打开的首个历史记录则回退无效果。 （`src/views/finance/goldCoupons.vue#L176-L178`, `src/views/finance/goldCoupons.vue#L24`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `finance__goldCoupons__c001__getCouponList` | requestList | `GET /admin/voucher/list` | `70e5695e7bc178629ed60a3834971bd467273d37bd311e7c359622212823ba2d` | - | `src/views/finance/goldCoupons.vue#L219` |
| `finance__goldCoupons__c002__lastSignInfos` | getLastSignInfos | `GET /admin/signUp/lastSignInfos` | `eced35fe19882f2049d979f7af392ddcdf4d97f99bd976a8db63337e2bc0c150` | - | `src/views/finance/goldCoupons.vue#L260-L264` |
| `finance__goldCoupons__c003__deleteCoupon` | 删除 | `POST /admin/voucher/delete` | `feaaa421cfb40fbb3d248f09ee3654e0e4648c8d5eabdb54e9a9314b92439f8e` | - | `src/views/finance/goldCoupons.vue#L292` |
| `finance__goldCoupons__c004__changeOwner` | 确 定 | `POST /admin/voucher/changeOwner` | `058e6fd31041b7595cb3fce78e0e432e4277f2747575975b57c54f7f122823d8` | if (!this.newOwner \|\| isIdEmpty(this.newOwner.id)) { return this.$message.warning(this.changeOwnerIsCompany ? ' | `src/views/finance/goldCoupons.vue#L348` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `finance__goldCoupons__c001__getCouponList` | `data.list` | `list` | 是 | - | `src/views/finance/goldCoupons.vue#L223` |
| `finance__goldCoupons__c001__getCouponList` | `data.total` | `total` | 是 | - | `src/views/finance/goldCoupons.vue#L237` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyCoupon__couponGiven`（`src/components/xhyCoupon/couponGiven.vue`，确定性：`conditional`）
  - `comp__components__xhyForm__answerVis`（`src/components/xhyForm/answerVis.vue`，确定性：`conditional`）
  - `comp__components__util__choseMemberUser`（`src/components/util/choseMemberUser.vue`，确定性：`conditional`）
  - `comp__components__xhyDrawer__companyDrawer`（`src/components/xhyDrawer/companyDrawer.vue`，确定性：`conditional`）
- **调用全局抽屉**：`toUser` -> `comp__components__xhyDrawer__userDrawer`, `toMember` -> `comp__components__xhyDrawer__memberDrawer`
- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/finance/goldCoupons.vue#L177`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyCoupon__couponGiven`：顶部工具区挂载两个 coupon-given 实例（单个发放 / type="batch" 批量发放），组件内部共 5 处接口调用（givenCoupon、batchGivenCoupon、lastSignInfos、memberJobsByBranch 4 个接口函数，其中 memberJobsByBranch 调用两次）；发放成功后通过 couponGivenCallBack 通知父页刷新列表。（`src/views/finance/goldCoupons.vue#L22-L23`, `src/views/finance/goldCoupons.vue#L111-L112`）
- **[shared_component_open]** `comp__components__xhyForm__answerVis`：表格下方以 <answer-vis ref="answer"> 常驻挂载表单答案可视化组件（内部含 updateSingleFieldAns、savePageAnswers 两个接口）；本页脚本未出现任何 $refs.answer 调用，属预留挂载，当前无打开入口。（`src/views/finance/goldCoupons.vue#L75`, `src/views/finance/goldCoupons.vue#L111`）
- **[shared_component_open]** `comp__components__util__choseMemberUser`：「修改持有人」弹窗内渲染 chose-member-user（:chose-type 按单位/个人切换、:key="changeOwnerTarget" 强制重建），选中结果通过 change 事件写回 newOwner；组件内部含 memberCardInfo、userCardInfo、memberJobListNew 等 5 个接口。（`src/views/finance/goldCoupons.vue#L80-L82`, `src/views/finance/goldCoupons.vue#L140-L142`）
- **[shared_component_open]** `comp__components__xhyDrawer__companyDrawer`：单位券持有人在无会员关系（row.memberId 为空）时，由 openCompanyDrawer 调用 this.$refs.companyDrawer.openDrawer({companyId, companyName}) 打开单位档案抽屉。（`src/views/finance/goldCoupons.vue#L106`, `src/views/finance/goldCoupons.vue#L195-L206`）
- **[shared_component_open]** `comp__components__xhyDrawer__userDrawer（drawerType=toUser）`：个人券持有人点击后执行全局 drawerOpen({type:'toUser'})，commonMixins 注入的 user-drawer 通过 ref.userDrawer.openDrawer 打开个人档案，来源事件为抽屉内 @drawerOpen 时反向切到 toMember。（`src/views/finance/goldCoupons.vue#L98-L101`, `src/views/finance/goldCoupons.vue#L191`, `src/common/mixins/commonMixins.js#L38-L58`）
- **[shared_component_open]** `comp__components__xhyDrawer__memberDrawer（drawerType=toMember）`：单位券持有人存在有效 memberId 时执行全局 drawerOpen({type:'toMember'})，由 ref.memberDrawer.openDrawer 打开会员抽屉；该抽屉内部 @drawerOpen 亦会反向切到 toUser。（`src/views/finance/goldCoupons.vue#L102-L105`, `src/views/finance/goldCoupons.vue#L197-L199`, `src/common/mixins/commonMixins.js#L38-L58`）
- **[route_navigation]** `this.$router.go(-1)（返回上一页）`：「返 回」按钮触发 returnBack()，执行 this.$router.go(-1) 回退浏览器历史上一页，是本页唯一的出站导航动作。（`src/views/finance/goldCoupons.vue#L24`, `src/views/finance/goldCoupons.vue#L176-L178`）

- **边界/异常**：/admin/voucher/list 返回 res.errno !== 0 → 仅弹出 $message.warning(res.errmsg) 后 return，list / total 保持上一次的值，不渲染新数据。（`src/views/finance/goldCoupons.vue#L219-L220`）
- **边界/异常**：列表返回空数组且当前 page !== 1（例如删除最后一条后） → 先把 page 减 1，再递归调用 requestList 取上一页数据，避免停留在空白页。（`src/views/finance/goldCoupons.vue#L225-L229`）
- **边界/异常**：删除确认框被取消或关闭 → await this.$confirm 抛出异常，被外层空 catch 吞掉，既不调用 /admin/voucher/delete 也不刷新列表。（`src/views/finance/goldCoupons.vue#L286-L296`）
- **边界/异常**：POST /admin/voucher/delete 请求本身被 reject（网络异常 / HTTP 错误 / 会话过期拦截） → deleteCouponCode 中 await deleteCoupon 抛出，被外层空 catch 静默吞掉：不弹提示、不执行 requestList；只有请求正常返回但业务 errno !== 0 时才会 warning 提示并继续刷新列表。（`src/views/finance/goldCoupons.vue#L285-L297`）
- **边界/异常**：点击「确 定」时未选择新持有人或 newOwner.id 为空（isIdEmpty 为真） → 按券类型提示「请选择新的单位」或「请选择新的持有人」并 return，不弹二次确认、不发请求。（`src/views/finance/goldCoupons.vue#L334-L336`）
- **边界/异常**：「修改持有人」二次确认框被取消，或 POST /admin/voucher/changeOwner 请求被 reject（网络/HTTP 异常） → 均进入 catch 仅 console.error(e)：changeOwnerVis 保持 true、弹窗不关闭、列表不刷新，用户可重试；其中 confirm 取消与请求 reject 都不弹提示，reject 分支的异常已被 catch 捕获、不产生未捕获 rejection。（`src/views/finance/goldCoupons.vue#L338-L358`）
- **边界/异常**：/admin/voucher/changeOwner 返回 res.errno !== 0 → 只提示 warning(errmsg)，不关闭弹窗、不执行 resetData/requestList，原选择保留以便重试。（`src/views/finance/goldCoupons.vue#L349-L355`）
- **边界/异常**：点击持有人时 row.ownerType 既不是 0 也不是 1 → handleOwnerClick 的 if/else if 均不命中，不打开任何抽屉、也不提示。（`src/views/finance/goldCoupons.vue#L184-L193`）
- **边界/异常**：单位券持有人既无 ownerId 也无 memberId → openCompanyDrawer 直接 $message.warning('数据有误') 并返回，不打开 company-drawer。（`src/views/finance/goldCoupons.vue#L195-L199`）
- **边界/异常**：/admin/signUp/lastSignInfos 请求异常或抛错 → getLastSignInfos 的 catch 分支 console.error 后 resolve([])，联想下拉为空（不插入「全部事项」）；仅接口正常返回但 res.data 为空时下拉才有「全部事项」一项，均不阻断输入。（`src/views/finance/goldCoupons.vue#L265-L275`）
- **边界/异常**：currentVoucher 为 null（尚未通过「修改」选中行）时读取 ownerType → changeOwnerIsCompany 用可选链 `currentVoucher?.ownerType === 0` 求值为 false，选择器降级为个人（user）类型；该分支仅在弹窗已打开（currentVoucher 已赋值）时不可见，属防御性写法。（`src/views/finance/goldCoupons.vue#L135-L142`）
- **边界/异常**：GET /admin/voucher/list 请求被 reject（网络异常 / HTTP 错误） → requestList 只为 getCouponList 注册了 .then、没有 .catch：列表与「数量」保持上一次值，并产生未捕获的 Promise rejection（页面无提示、无兜底复位）。（`src/views/finance/goldCoupons.vue#L209-L239`, `src/plugins/axios.js#L325-L351`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：本页核心交互部分委托给共享组件：coupon-given 两个实例（内部 givenCoupon、batchGivenCoupon、lastSignInfos、memberJobsByBranch 4 个接口函数、共 5 处调用）、answer-vis（updateSingleFieldAns、savePageAnswers）、chose-member-user（memberCardInfo、userCardInfo、memberJobListNew 等 5 个接口）、company-drawer（openDrawer）的内部交互细节未在本页入口切片展开，父页仅通过 @couponGivenCallBack / @change / @close 事件与 ref.openDrawer 与之联动。（`src/views/finance/goldCoupons.vue#L22-L23`, `src/views/finance/goldCoupons.vue#L80-L82`, `src/views/finance/goldCoupons.vue#L105-L106`）
- **[runtime_dependent]**（`refId=None`）：answer-vis 以 ref="answer" 常驻挂载但本页脚本全文未出现 $refs.answer 的调用点，是否存在运行期（如外部事件总线或父级布局）打开答题可视化的入口无法从本页源码确定，故按无入口的预留挂载记录。（`src/views/finance/goldCoupons.vue#L75`, `src/views/finance/goldCoupons.vue#L111`）
