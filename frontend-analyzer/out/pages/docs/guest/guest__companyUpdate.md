# `/guest/companyUpdate` — 用户管理 > 单位编辑

- **`pageId`**：`guest__companyUpdate` · **菜单域**：`guest` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/guest/company/companyUpdate.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1728-L1735`

## 一、页面概览

「单位编辑」页（/guest/companyUpdate，路由名 companyUpdate）挂在「用户管理 -> 单位编辑」下，是协会后台单位（机构）资料的动态表单填报页，按 query.companyId 有无区分编辑态与新增态。左侧菜单显隐由后端 res.path 重算，路由直达只校验登录态、无 adminPerm 级别拦截，也不按后端菜单路径拦截直达。首屏先无 await 发起 GET /admin/region/allAreaMobileCode（区号，allowlist），读取 query.companyId 后再 await 拉取 GET /admin/user/manage/companyFields（字段结构，需 Token）：新增态挂载 form-list 并以底部 fixed-bottom-btn 的「保 存」提交 POST /admin/user/manage/updateCompanyInfo，编辑态改用共享组件 edit-form-answer 展示既有表单（缺少 companyList.edit 权限时字段只读，具备权限时多数字段右侧出现编辑入口、可按字段就地修改）；「返 回」经混入 returnBack 执行 $closeTagView() + router.go(-1) 回退上一页。

## 二、四层权限与入口约束

- **访问入口**：从左侧导航「用户管理 -> 单位编辑」进入 /guest/companyUpdate（asyncRouterMap 动态路由；meta.title = 单位编辑）；也可由「单位列表」页 /guest/companyList 的 updateCompany 方法跳转——携带 query.companyId 即编辑态、不携带即新增态；已登录用户亦可直接通过 URL 访问。
- **URL 参数**：companyId=单位（机构）ID（created 中取自 this.$route.query.companyId 并赋给 this.companyId，为空串表示新增单位）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/guest/companyUpdate`） · 静态隐藏：`False`
- 该路由静态声明在 asyncRouterMap 中，未设置 staticHidden、无 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内
- 左侧导航显隐运行时由 permission.js 的 getAddRoute 在第 42–44 行按后端返回的 res.path 重算 child.meta.hidden：后端下发 /guest/companyUpdate 时菜单显示，未下发时隐藏；该重算只影响左侧菜单展示，不影响路由注册
- 本路由 meta.adminPerm 为空，因此不进入第 42–43 行的管理员级别比较分支，直接按 checkPathExistence 判断后端路径是否存在来决定 hidden

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由未列入 whiteList 白名单（isWhiteList: false），进入前必须已具备登录态
- beforeEach 中若 !getShId() || !getAdminId() || !getAuthorization() 成立（缺少任一身份要素），重定向至 /login（permission.js 第 160–168 行）
- 登录后动态路由经 router.addRoutes 全量注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截 URL 直达（本路由无 adminPerm 限制），不存在基于后端菜单路径的直达拦截，也无 proRouter 物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- div v-if="companyId"：携带 query.companyId 时进入编辑态，挂载共享组件 edit-form-answer（:form-list-data="companyFieldList" :record-id="companyId" item-class="field-item" :disabled="!$perm('companyList.edit')"——缺 companyList.edit 权限时字段只读，具备权限时多数字段右侧出现编辑入口），其内层再以 v-if="companyFieldList.length" 控制是否渲染
- 无 companyId 时走 v-else，渲染新增态 el-form，且仅当 v-if="companyFieldList.length" 成立才挂载 form-list（ref=companyFormListRef、openFlex、noFilterShow、show-sub-form、:record-id="companyId || ''"）
- 两个分支的共享组件都绑定 :disabled="!$perm('companyList.edit')"：当前管理员缺少「单位列表-编辑」权限时新增态 form-list 整体禁用、编辑态 edit-form-answer 隐藏字段编辑入口（只读展示）
- 「保 存」按钮同时受 v-if="!companyId" 与 v-perm="'companyList.edit'" 控制，并绑定 :loading="loading"；「返 回」按钮无任何条件，恒显示可点击
- el-form 在 zoomLevel < 110（data 中取 getScreenInfo().zoomLevel）时附加类名 x-mr-100px，仅影响新增态表单右侧留白

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`allowlist`, `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 3 条接口的鉴权级别并不一致：GET /admin/region/allAreaMobileCode 为后端 public_ignore_path 级别（allowlist，未登录也可调用）；GET /admin/user/manage/companyFields 与 POST /admin/user/manage/updateCompanyInfo 为 admin_required，须经 Spring Security 的 AuthenticationFilter + TokenAuthenticationManager 校验 Bearer Token；全局 Axios 对 GET 请求由 handleCommonParams 自动补 shId / branchId 并附加 MD5 sign 与 signTimeStamp 请求头；保存请求的 payload 已由页面 JSON.stringify 成字符串，handleCommonParams 原样返回、不会自动补 branchId，sign / signTimeStamp 仍由 http.json 计算。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（该调用未加 await，按源码顺序先发起、异步并发完成，不阻塞后续 created 逻辑） → 调用 getAreaPhone() 发起 GET /admin/region/allAreaMobileCode 拉取手机号区域码列表；回调中 res.errno !== 0 时执行 this.$message.warning(res.errmsg)，否则把 res.data 写入 this.phoneOptions。（覆盖 `callId`: guest__companyUpdate__c002__getPhoneArea）；结果：区域码数据写入 phoneOptions；但本页模板没有手机号输入控件，phoneOptions 在当前页面无消费点（仅未被绑定的 mobileblur 方法会用到），故对渲染无可见影响。 （证据：`src/views/guest/company/companyUpdate.vue#L59-L60`, `src/views/guest/company/companyUpdate.vue#L75-L80`）
2. **[created]** 条件：无条件（在解构 this.$route.query 取出 companyId 之后，以 await 串行执行，是首屏第二个请求） → 先 let {companyId} = this.$route.query 并赋值 this.companyId = companyId || ''，再 await getCompanyFieldList()：以 { shId: this.$getShId(), companyId: this.companyId } 调用 GET /admin/user/manage/companyFields，把 res?.data?.[0]?.pageFieldAnswers?.[0]?.fields || [] 写入 this.companyFieldList，其长度决定表单主体是否挂载（非空时才渲染 form-list 或 edit-form-answer）；底部 fixed-bottom-btn 的按钮组合由 companyId 决定（「保 存」仅新增态渲染、「返 回」恒显示）。（覆盖 `callId`: guest__companyUpdate__c001__companyFields）；结果：companyFieldList 就绪后渲染表单主体：companyId 非空走编辑态 edit-form-answer（:disabled 由 companyList.edit 权限决定：缺权限时字段只读展示，具备权限时可逐字段编辑），否则走新增态 form-list（可编辑填报）；底部 fixed-bottom-btn 固定栏同时渲染「保 存」（仅新增态）与「返 回」。 （证据：`src/views/guest/company/companyUpdate.vue#L61-L64`, `src/views/guest/company/companyUpdate.vue#L68-L74`, `src/views/guest/company/companyUpdate.vue#L4-L13`, `src/views/guest/company/companyUpdate.vue#L17-L22`）

## 四、用户核心交互流

### 新增单位资料并保存（`flow_save_company_info`）
- **触发入口**：`保 存` / `@click="confirmUpdateUser"`（`src/views/guest/company/companyUpdate.vue#L19`）
- **前置条件**：按钮仅在 v-if="!companyId" 成立（新增单位态）时渲染，编辑态下该按钮不存在；按钮受 v-perm="'companyList.edit'" 指令控制，缺少该权限点时 v-perm 指令仅把按钮置为 display:none（元素仍创建、页面不可见）；form-list 需 v-if="companyFieldList.length" 成立才挂载，字段列表为空时 this.$refs['companyFormListRef'] 取不到引用
  1. 条件：无条件 → 把 params 初始化为 { shId: this.$getShId() }，置 this.loading = true（「保 存」进入 loading 态），取 this.$refs['companyFormListRef']；引用存在时 await companyFormListRef.getAnswer(false) 收集字段答案（hasVerify=false，即本次收集不做必填校验），引用缺失时以 { status: -1, data: null } 兜底。 → 结果：得到 userFormAnswer（含 status、data 与 fieldObj）；提交期间按钮呈 loading 态。 （`src/views/guest/company/companyUpdate.vue#L92-L101`）
  2. 条件：仅在 userFormAnswer.status === -1 时 → 直接 return 结束 confirmUpdateUser，不组装参数、不发起保存请求。 → 结果：保存被静默中断；由于该 return 早于方法末尾的 this.loading = false，按钮 loading 态会一直保持。 （`src/views/guest/company/companyUpdate.vue#L100-L101`, `src/views/guest/company/companyUpdate.vue#L115`）
  3. 条件：仅在 userFormAnswer.status !== -1 时 → 解构出 data 与 fieldObj，合并为 company = { ...fieldObj, formAnswers: userAnswer }；this.companyId 非空时补 company.companyId（该按钮只在 companyId 为空时渲染，故本态必不执行），再合并 shId，最后把 JSON.stringify(params) 交给 updateCompanyInfo 提交。（`callId`: guest__companyUpdate__c003__updateCompanyInfo） → 结果：POST /admin/user/manage/updateCompanyInfo 以 JSON 请求体提交单位资料：params 已显式含 shId，且因传入的是 JSON.stringify 后的字符串，handleCommonParams 不会改写该载荷（也就不会自动补 branchId）；sign / signTimeStamp 请求头仍由 http.json 计算。 （`src/views/guest/company/companyUpdate.vue#L102-L107`, `src/api/company.js#L63-L65`, `src/plugins/axios.js#L226-L243`, `src/plugins/axios.js#L306-L323`）
  4. 条件：无条件（res.errno !== 0、=== 0 与异常三类分支都在此收口） → 以 this.$message[res.errno === 0 ? 'success' : 'warning'](res.errmsg) 提示结果；res.errno === 0 时 setTimeout(this.returnBack, 500) 延时 500ms 触发返回；若 try 内某一步 reject（如 updateCompanyInfo 网络/HTTP 异常），全局 axios 响应拦截器会先弹「后台不能连接，请检查网络或联系协会易系统管理员」错误提示（401/556 走会话过期处理）再 reject，页面 catch 仅 console.error(e)、无本页提示；最后 this.loading = false。 → 结果：保存成功时提示后自动回退（返回）到上一页；errno !== 0 时弹 warning(res.errmsg) 并停留在当前页；请求 reject 时全局拦截器先弹错误提示、页面 catch 只 console.error，同样不返回、停留当前页。 （`src/views/guest/company/companyUpdate.vue#L107-L115`, `src/plugins/axios.js#L177-L197`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返 回` / `@click="returnBack"`（`src/views/guest/company/companyUpdate.vue#L20`）
- **前置条件**：按钮位于 fixed-bottom-btn 的 btn 插槽内，无 v-if / v-perm 限制，恒显示可点击
  1. 条件：无条件 → 调用混入 src/common/mixin.js 的 returnBack()：先 this.$closeTagView() 关闭当前页标签，再 this.$router.go(-1) 回退上一页。 → 结果：关闭当前标签视图并回退（返回）到上一页；是否回到「单位列表」由浏览历史决定，本页未指定固定返回目标。 （`src/views/guest/company/companyUpdate.vue#L20`, `src/common/mixin.js#L422-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `guest__companyUpdate__c001__companyFields` | getCompanyFieldList | `GET /admin/user/manage/companyFields` | `e5ecf582568b3eb47f62908e8e6bcc433bbf6a08f7e5d7270a4796d517161dc6` | - | `src/views/guest/company/companyUpdate.vue#L69-L72` |
| `guest__companyUpdate__c002__getPhoneArea` | getAreaPhone | `GET /admin/region/allAreaMobileCode` | `1f61a3cfba57530c3601b3cafa30fc041f90e5729348bb61d6bfcbe49c2d67ed` | - | `src/views/guest/company/companyUpdate.vue#L76` |
| `guest__companyUpdate__c003__updateCompanyInfo` | 保 存 | `POST /admin/user/manage/updateCompanyInfo` | `81d8ff9631092d45c4d2837163a638db37c1651cab8f99dd6f3fb06b72219b54` | - | `src/views/guest/company/companyUpdate.vue#L107` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__formList`（`src/components/xhyForm/formList.vue`，确定性：`conditional`）
  - `comp__components__xhyForm__editFormAnswer__editFormAnswer`（`src/components/xhyForm/editFormAnswer/editFormAnswer.vue`，确定性：`conditional`）
  - `comp__components__util__fixedBottomBtn`（`src/components/util/fixedBottomBtn.vue`，确定性：`confirmed`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyForm__formList`：新增态（无 companyId）在 companyFieldList 非空时挂载共享表单组件 form-list（openFlex / noFilterShow / show-sub-form），负责字段填报与 getAnswer(false) 取值；其内部另有 19 条接口调用。（`src/views/guest/company/companyUpdate.vue#L10-L13`）
- **[shared_component_open]** `comp__components__xhyForm__editFormAnswer__editFormAnswer`：编辑态（companyId 非空）挂载共享组件 edit-form-answer 展示既有表单答案，并以 :disabled="!$perm('companyList.edit')" 控制字段是否可编辑（缺权限时只读，具备权限时多数字段右侧可点编辑、由组件内部处理保存，不经本页 confirmUpdateUser）；其内部另有 7 条接口调用。（`src/views/guest/company/companyUpdate.vue#L5-L6`）
- **[shared_component_open]** `comp__components__util__fixedBottomBtn`：页面底部挂载固定操作栏 fixed-bottom-btn，承载「保 存」（仅新增态且需 companyList.edit 权限）与恒显示的「返 回」。（`src/views/guest/company/companyUpdate.vue#L17-L22`）
- **[route_navigation]** `router.go(-1) 返回上一页`：「返 回」按钮与保存成功后的 setTimeout(this.returnBack, 500) 都走 mixin 的 returnBack：$closeTagView() 关闭当前标签后 router.go(-1) 回退。（`src/views/guest/company/companyUpdate.vue#L20`, `src/views/guest/company/companyUpdate.vue#L110`, `src/common/mixin.js#L423-L426`）

- **边界/异常**：URL 未携带 query.companyId（或为空串）与携带 companyId 两种入口 → 无 companyId 时 v-if="companyId" 不成立，走 v-else 新增态：渲染可编辑 form-list 且「保 存」可见；携带 companyId 时改走编辑态 edit-form-answer，此时「保 存」因 v-if="!companyId" 不渲染；字段是否可编辑取决于 companyList.edit 权限——具备权限时多数字段右侧有编辑入口（由组件内部 editFieldVis 处理，不经本页 confirmUpdateUser），缺权限时只能查看或返回。（`src/views/guest/company/companyUpdate.vue#L4-L19`, `src/views/guest/company/companyUpdate.vue#L61-L62`）
- **边界/异常**：GET /admin/user/manage/companyFields 未返回 data[0].pageFieldAnswers[0].fields → companyFieldList 为 []，v-if="companyFieldList.length" 不成立：编辑态与新增态的表单主体都不渲染，页面只剩空 el-card 与底部操作栏。若该请求在 HTTP 层 reject，created 里的 await 无 try/catch，companyFieldList 保持 []，异常冒到 Vue 全局错误处理（控制台报错）、除全局拦截器提示外无本页兜底，表单主体同样不渲染。（`src/views/guest/company/companyUpdate.vue#L10`, `src/views/guest/company/companyUpdate.vue#L5`, `src/views/guest/company/companyUpdate.vue#L73`）
- **边界/异常**：GET /admin/region/allAreaMobileCode 返回 res.errno !== 0 → 仅执行 this.$message.warning(res.errmsg) 提示，phoneOptions 保持空数组；该分支 return 只结束回调，不阻断 getCompanyFieldList 与表单渲染。若 getPhoneArea 在 HTTP 层 reject，getAreaPhone 的 .then 无 catch，属未捕获 rejection，phoneOptions 保持空数组（全局拦截器会先弹错误提示）。（`src/views/guest/company/companyUpdate.vue#L75-L80`）
- **边界/异常**：companyFormListRef 缺失（companyFieldList 为空导致 form-list 未挂载）或 getAnswer(false) 返回 status === -1 → confirmUpdateUser 直接 return，不发保存请求，且 this.loading 未复位（return 位于 L115 的 loading = false 之前），按钮会持续 loading。注意 getAnswer(false) 显式关闭必填校验（hasVerify=false），正常路径返回 status=1，走到该分支主要是 ref 缺失的场景。（`src/views/guest/company/companyUpdate.vue#L100-L101`, `src/views/guest/company/companyUpdate.vue#L115`）
- **边界/异常**：updateCompanyInfo 返回 res.errno !== 0 或抛出异常 → errno !== 0 时弹出 warning(res.errmsg) 且不触发返回；请求 reject（网络/HTTP 异常）时全局 axios 响应拦截器先弹「后台不能连接，请检查网络或联系协会易系统管理员」错误提示再 reject（401/556 走会话过期处理），页面 catch 仅 console.error(e)；没有 finally，正常与异常路径末尾都会把 loading 复位为 false。（`src/views/guest/company/companyUpdate.vue#L107-L115`）
- **边界/异常**：方法 mobileblur(mobile)（手机号长度校验） → 模板未绑定任何事件（无 @blur / @change 入口），属未绑定、不可达的死代码；且其 if (this.phoneArea === "") 分支内用空串去 phoneOptions.find，命中不到项后访问 option.len 会抛错，即便被绑定也无法正常工作。（`src/views/guest/company/companyUpdate.vue#L82-L90`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：表单取值与答案展示分别委托共享组件 form-list（bundle 记 19 条内部接口）与 edit-form-answer（7 条内部接口，其字段级编辑由组件内部 editFieldVis 处理）；getAnswer(false) 的内部校验/取值规则及两者的字段渲染与接口调用细节未在本页切片展开，仅由本页传入 form-list-data / record-id / disabled。（`src/views/guest/company/companyUpdate.vue#L5-L13`）
- **[runtime_dependent]**（`refId=None`）：「返 回」与保存成功后都走 mixin 的 router.go(-1)，页面未设置兜底返回路由；若本页由新标签直接打开、浏览历史为空，实际回退目标由运行时决定。（`src/common/mixin.js#L423-L426`）
