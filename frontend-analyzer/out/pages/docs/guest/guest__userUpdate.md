# `/guest/userUpdate` — 用户管理 > 个人编辑

- **`pageId`**：`guest__userUpdate` · **菜单域**：`guest` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/guest/userUpdate.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1642-L1649`

## 一、页面概览

「个人编辑」页（/guest/userUpdate）位于「用户管理 -> 个人编辑」，是秘书处录入或修改个人会员资料的表单页。同一个路由用 query 区分两种形态：带 userId 时以共享组件 edit-form-answer 按 :record-id 展开已有会员档案，不带 userId 时以共享组件 form-list 填写新增会员表单；若 query 还带 affiliatedCompanyID，则会走「单位员工加人」二次确认分支并让后端按单位 ID 绑定。首屏先取手机区号（GET /admin/region/allAreaMobileCode，未 await），再 await 拉取会员自定义字段（GET /admin/user/manage/userFields）。点「保 存」经 form-list 的 getAnswer(false) 收集答案后提交 POST /admin/user/manage/updatePersonInfo，成功后 500ms 自动返回上一页。左侧菜单显隐由后端 res.path 动态重算，但路由准入只校验登录态与 meta.adminPerm。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「用户管理 -> 个人编辑」进入 /guest/userUpdate；也支持已登录管理员直接输入 URL 访问。由个人列表（/guest/userList）的「添加/编辑」、用户抽屉的「更多」等入口带 userId 跳入查看/编辑；由单位员工列表的「添加员工」带 affiliatedCompanyID 跳入新增，并由后端按单位 ID 绑定。
- **URL 参数**：userId=个人会员用户 ID（this.$route.query.userId，userUpdate.vue 第 61 行解构；为空字符串时进入新增填写形态，且「保 存」按钮才渲染）；affiliatedCompanyID=来源单位 ID（this.$route.query.affiliatedCompanyID，非空时提交会带上 companyId 并按「单位员工加人」二次确认）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/guest/userUpdate`） · 静态隐藏：`False`
- 静态路由表声明为 asyncRouterMap 普通二级路由（hiddenInMenu=false、staticHidden=false），未设置 meta.adminPerm，仅 meta.title='个人编辑'
- 左侧导航显隐在运行时由 permission.js 第 42-49 行按后端返回的菜单路径重算：checkPathExistence 命中 /guest/userUpdate 时 child.meta.hidden 为 false（菜单显示），后端未下发该路径时隐藏；该计算只影响左侧导航展示

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 whiteList 数组内（isWhiteList: false）；未登录（缺少 shId/adminId/Authorization）时 beforeEach 在 permission.js 第 160-167 行重定向到 /login
- 登录后动态路由全量 router.addRoutes 注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截直达；本路由无 meta.adminPerm，故不按后端菜单路径阻断 URL 直达，也无 proRouter 物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 路由带 userId 时渲染 edit-form-answer（外层 div 的 v-if="userId" 且组件自身 v-if="userFieldList.length"），档案字段的可见/可编辑由 :disabled="!$perm('userList.edit')" 控制
- 路由不带 userId 时走 v-else 分支：el-form 内包裹 form-list（外层 div 的 v-if="userFieldList.length"，并带 openFlex、noFilterShow、show-sub-form、:record-id="userId || ''"），同样以 :disabled="!$perm('userList.edit')" 控制可编辑性
- 「保 存」按钮仅在不带 userId 时渲染（v-if="!userId"）且受 v-perm="'userList.edit'" 指令控制，提交期间用 :loading="loading" 置灰
- 「返 回」按钮无权限条件、始终渲染；el-form 的标签位置为 label-position="top"，容器按 :class="{ 'x-mr-100px': zoomLevel < 110 }" 随屏幕缩放比例调整右边距

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`allowlist`, `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 3 条 xhy-api 后端接口契约，鉴权分两类：GET /admin/region/allAreaMobileCode（AdminRegionController#getAllAreaCode）属 auth.ignore-path 放行的公开基础数据接口；GET /admin/user/manage/userFields 与 POST /admin/user/manage/updatePersonInfo 均为 admin_required，需经 Spring Security AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份，并由全局 Axios 自动注入 shId/branchId 与 MD5 签名请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 首行调用 getAreaPhone()，发起 GET /admin/region/allAreaMobileCode（无请求参数）拉取全部地区手机号段，成功后把 res.data 写入 this.phoneOptions；源码未 await 该 Promise，因此与紧随其后的字段请求并发完成。（覆盖 `callId`: guest__userUpdate__c002__getPhoneArea）；结果：phoneOptions 被写入，但本页没有有效消费方（唯一读取它的 mobileblur 未在模板绑定，见死代码条目），该请求实际只完成一次地区手机号段数据拉取；若 res.errno !== 0 则 $message.warning(res.errmsg) 后直接 return，phoneOptions 保持空数组。 （证据：`src/views/guest/userUpdate.vue#L59-L60`, `src/views/guest/userUpdate.vue#L77-L82`）
2. **[created]** 条件：无条件 → 从 this.$route.query 解构 userId 与 affiliatedCompanyID 并以空串兜底写入 data，随后 await this.getUserFieldList()：调用 GET /admin/user/manage/userFields（shId=this.$getShId()、userId）取个人会员自定义字段，并按 res?.data?.[0]?.pageFieldAnswers?.[0]?.fields || [] 赋给 this.userFieldList。（覆盖 `callId`: guest__userUpdate__c001__userFields）；结果：userFieldList 就绪后按 userId 决定渲染 edit-form-answer 或 form-list；返回空数组时两个组件的 v-if="userFieldList.length" 均不成立，表单区不渲染。 （证据：`src/views/guest/userUpdate.vue#L59-L66`, `src/views/guest/userUpdate.vue#L69-L75`）

## 四、用户核心交互流

### 保存个人会员资料（新增个人会员 / 单位员工加人）（`flow_save_person_info`）
- **触发入口**：`保 存` / `@click="confirmUpdateUser"`（`src/views/guest/userUpdate.vue#L19`）
- **前置条件**：仅在不带路由参数 userId 时渲染（v-if="!userId"）；须具备 userList.edit 按钮权限（v-perm="'userList.edit'"）；调用 getAnswer(false) 时 hasVerify=false，form-list 会跳过必填校验（formList.vue 第 2210 行 if (hasVerify && ...)），前端不拦截未填必填项；只有取不到 form-list 实例时才会降级为 {status: -1} 中断提交；affiliatedCompanyID 非空时须在「确认添加单位员工吗?」二次确认弹窗点确定
  1. 条件：仅在 this.affiliatedCompanyID 非空（URL 带 affiliatedCompanyID）时 → 进入单位员工加人分支：把 params.companyId 赋为该单位 ID，并 await this.$confirm(`确认添加单位员工吗?`, '提示', {type: 'warning'}) 弹出二次确认。该 await 位于 try 块之外，用户点取消会以 reject 中断整个方法。 → 结果：确认通过后继续执行表单收集与提交；取消则本次保存整体放弃，既不置 loading 也不发请求。 （`src/views/guest/userUpdate.vue#L94-L102`）
  2. 条件：无条件 → 置 this.loading = true，取 this.$refs['userFormListRef']（form-list 实例）；实例存在时 await userFormListRef.getAnswer(false)（hasVerify=false，跳过必填校验）收集表单答案与 fieldObj，实例不存在时降级为 {status: -1, data: null}；若 userFormAnswer.status === -1 则立即 return。 → 结果：getAnswer(false) 不触发字段校验，正常返回 status: 1 与 {data: userAnswer, fieldObj: userFieldObj}；仅当 ref 不存在、降级为 {status: -1, data: null} 时立即 return——该 return 位于 try 内且方法没有 finally，第 122 行 this.loading = false 不会执行，保存按钮会一直停在 loading 态且不发起 updatePersonInfo。 （`src/views/guest/userUpdate.vue#L104-L109`）
  3. 条件：无条件 → 拼装 user = {...userFieldObj, formAnswers: userAnswer}（this.userId 存在时补 user.userId），与 params（shId 及可选的 companyId）合并后 JSON.stringify，调用 POST /admin/user/manage/updatePersonInfo。（`callId`: guest__userUpdate__c003__updatePersonInfo） → 结果：提交个人会员资料；带 companyId 时后端按该单位绑定并直接标记为该单位员工。 （`src/views/guest/userUpdate.vue#L109-L114`）
  4. 条件：无条件 → 按 res.errno === 0 选择 this.$message.success 或 warning 提示 res.errmsg；errno === 0 时执行 setTimeout(this.returnBack, 500)，即关闭当前标签视图并 router.go(-1) 返回上一页；try/catch 之后第 122 行执行 this.loading = false，仅第 108 行 status === -1 的提前 return 会跳过该复位。 → 结果：成功则提示后自动返回来源页面；失败仅弹出后端错误文案并停留在表单页供修正。 （`src/views/guest/userUpdate.vue#L115-L122`, `src/common/mixin.js#L423-L426`）

### 返回上一页（放弃编辑）（`flow_return_back`）
- **触发入口**：`返 回` / `@click="returnBack"`（`src/views/guest/userUpdate.vue#L20`）
  1. 条件：无条件 → 调用 mixin 注入的 returnBack()：先 this.$closeTagView() 关闭当前标签视图，再 this.$router.go(-1) 回退到上一页；无二次确认，也不会丢弃或保存当前已填内容。 → 结果：返回/回退到进入本页前的页面（会员列表或来源详情页）。 （`src/views/guest/userUpdate.vue#L20`, `src/common/mixin.js#L423-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `guest__userUpdate__c001__userFields` | getUserFieldList | `GET /admin/user/manage/userFields` | `39e3fe41255e29db039545500d45131d324a6b0ed4a72415b9c7b0ec6a55c254` | - | `src/views/guest/userUpdate.vue#L70-L73` |
| `guest__userUpdate__c002__getPhoneArea` | getAreaPhone | `GET /admin/region/allAreaMobileCode` | `1f61a3cfba57530c3601b3cafa30fc041f90e5729348bb61d6bfcbe49c2d67ed` | - | `src/views/guest/userUpdate.vue#L78` |
| `guest__userUpdate__c003__updatePersonInfo` | 保 存 | `POST /admin/user/manage/updatePersonInfo` | `7d741dcbda041e2a785dd6b30963bbc76f3ed9ed27559c96ba207bcf32769a3f` | - | `src/views/guest/userUpdate.vue#L114` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__formList`（`src/components/xhyForm/formList.vue`，确定性：`conditional`）
  - `comp__components__xhyForm__editFormAnswer__editFormAnswer`（`src/components/xhyForm/editFormAnswer/editFormAnswer.vue`，确定性：`conditional`）
  - `comp__components__util__fixedBottomBtn`（`src/components/util/fixedBottomBtn.vue`，确定性：`confirmed`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyForm__formList`：无 userId 时页面主体由共享组件 form-list 承载（ref="userFormListRef"、openFlex、noFilterShow、show-sub-form、:record-id="userId || ''"），内部完成字段/选项/子表单渲染（19 个内部接口调用点，其中多数按字段类型/配置条件触发，并非每次全部发起），并提供 getAnswer 收集答案（本页传 false，不触发必填校验）。（`src/views/guest/userUpdate.vue#L10-L13`）
- **[shared_component_open]** `comp__components__xhyForm__editFormAnswer__editFormAnswer`：带 userId 时以 :form-list-data、:record-id、item-class="field-item" 渲染 edit-form-answer，用于查看/编辑已有会员档案（7 个内部接口调用点，多为条件触发），并通过 :disabled 控制是否只读。（`src/views/guest/userUpdate.vue#L5-L6`）
- **[shared_component_open]** `comp__components__util__fixedBottomBtn`：底部固定按钮容器 fixed-bottom-btn 通过 btn 插槽渲染「保 存」与「返 回」两个操作，使操作区始终吸附在视口底部。（`src/views/guest/userUpdate.vue#L17-L22`）
- **[route_navigation]** `$router.go(-1)`：保存成功后 setTimeout(this.returnBack, 500) 与手动点「返 回」两条路径都经 returnBack 执行 $closeTagView + $router.go(-1)，回退上一页。（`src/views/guest/userUpdate.vue#L115-L118`, `src/common/mixin.js#L423-L426`）

- **边界/异常**：/admin/user/manage/userFields 返回的 fields 为空或缺失（res?.data?.[0]?.pageFieldAnswers?.[0]?.fields 取不到） → userFieldList 为空数组，form-list 与 edit-form-answer 的 v-if="userFieldList.length" 均不成立，页面主体不渲染，只剩底部按钮区；getUserFieldList 不检查 errno 也没有 try/catch，业务失败时同样静默退化为空数组，请求 reject 时 created 中的 await 会变成未捕获 rejection。（`src/views/guest/userUpdate.vue#L10-L14`, `src/views/guest/userUpdate.vue#L5-L6`, `src/views/guest/userUpdate.vue#L74`）
- **边界/异常**：取不到 form-list 实例（this.$refs['userFormListRef'] 为空，例如 userFieldList 为空导致组件未渲染）时 getAnswer 降级为 {status: -1, data: null} → confirmUpdateUser 在第 108 行直接 return，不调用 updatePersonInfo，页面停留在表单页并保留已填内容；该 return 位于 try 内、方法没有 finally，第 122 行的 loading = false 被跳过，「保 存」按钮会一直保持 loading 态。（`src/views/guest/userUpdate.vue#L106-L108`）
- **边界/异常**：affiliatedCompanyID 非空但管理员在「确认添加单位员工吗?」弹窗点取消 → await this.$confirm 在 try 块之外 reject，方法中断：不置 loading、不发起 updatePersonInfo、也不会触发 returnBack。（`src/views/guest/userUpdate.vue#L98-L105`）
- **边界/异常**：POST /admin/user/manage/updatePersonInfo 返回 errno !== 0 → 仅 $message.warning(res.errmsg) 提示后端错误，不跳转、不 returnBack，表单内容保留供修正。（`src/views/guest/userUpdate.vue#L114-L118`）
- **边界/异常**：GET /admin/region/allAreaMobileCode 返回 errno !== 0 → $message.warning(res.errmsg) 后 return，phoneOptions 不赋值（保持空数组）；由于唯一读取它的 mobileblur 未绑定模板，该失败目前不影响任何可见交互。（`src/views/guest/userUpdate.vue#L78-L81`）
- **边界/异常**：脚本中的 mobileblur(mobile) 方法（第 84-92 行，校验国内手机号长度） → 模板未绑定任何 @blur 或校验事件，且 this.phoneArea 恒为初始空串（if (this.phoneArea === "") 永远成立），该方法无入口、不可达，属未绑定死代码。（`src/views/guest/userUpdate.vue#L84-L92`, `src/views/guest/userUpdate.vue#L4-L14`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：form-list（19 个内部接口调用点，多为按字段类型条件触发）与 edit-form-answer（7 个内部接口调用点）内部负责字段渲染、手机区号选择、子表单与校验语义；本页只通过 ref="userFormListRef" 调 getAnswer(false) 取值（不触发必填校验），未展开组件内部实现。（`src/views/guest/userUpdate.vue#L10-L13`, `src/views/guest/userUpdate.vue#L5-L6`）
- **[runtime_dependent]**（`refId=None`）：表单字段的显隐与必填规则由后端返回的 pageFieldAnswers[0].fields 结构驱动、页面自身不持有字段规则；由于本页 getAnswer(false) 不触发必填校验，未填必填项也不会被前端拦截，「保 存」实际提交的字段集合随协会表单配置而变。（`src/views/guest/userUpdate.vue#L69-L75`）
