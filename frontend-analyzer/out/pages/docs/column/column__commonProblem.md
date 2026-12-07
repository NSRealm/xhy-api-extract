# `/column/commonProblem` — 平台版块 > 编辑服务

- **`pageId`**：`column__commonProblem` · **菜单域**：`column` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/column/memberServe/commonProblem.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2760-L2768`

## 一、页面概览

「编辑服务」页（/column/commonProblem，菜单归属「平台版块 -> 编辑服务」）是协会易官网服务窗口条目的新增/编辑表单：左侧维护服务分类、图标、服务标题、服务时间、咨询提交时段、接待类型与接待人、服务内容、提交按钮文字，右侧用共享组件 135Editor 富文本编辑器编辑常见问题正文。进入页面时依据 $route.query.id 决定是否拉取服务详情，并同步并发拉取服务分类、协会管理员、接待用户组三份字典数据。保存前依次校验服务分类/图标/标题/服务时间四项必填与咨询提交时段配置，再把富文本正文经 fullTask 以 COS 文本形式上传后提交。「去设置」会在自动保存后以 router.replace 跳转到表单配置页 activitySet__question，「返回」则通过 $router.go(-1) 回退上一页。

## 二、四层权限与入口约束

- **访问入口**：左侧导航「平台版块 -> 编辑服务」可直达 /column/commonProblem；实际入口是「服务窗口」列表组件 serveList.vue 的两个方法：新增 popupDialog_add() 以 router.push({path: '/column/commonProblem'}) 进入（无 query，新增态），编辑 popupDialog_modify(row) 追加 query {id: row.id} 进入（有 query，created 中按 id 拉详情）。已登录管理员也可直接输入 URL 访问。
- **URL 参数**：id=服务 ID（源码 L292 从 $route.query 解构；非空时 created 中执行 id && this.serviceDetail() 拉取详情，为空时表单保持初始值按新增提交）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/column/commonProblem`） · 静态隐藏：`True`
- 静态路由表在 src/router/index.js L2760-L2768 中为该路由声明了 meta.hidden: true，但未配置 meta.adminPerm，也不在 permission.js 的任何硬编码隐藏名单内
- 运行时由 permission.js 的 getAddRoute（L42-L44）按后端返回的 res.path 重算 child.meta.hidden：后端下发该路径时 hidden 置为 false、左侧菜单显示，未下发时 hidden 为 true、左侧菜单不显示；该计算只决定左侧导航是否展示
- 菜单挂载在「平台版块」父级下、标题为「编辑服务」，父级菜单的 hidden 由子级是否全部隐藏反推（L45-L49）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 whiteList 白名单内（isWhiteList: false），且要求登录：beforeEach 在 permission.js L160 校验 getShId() / getAdminId() / getAuthorization()，任一缺失即 next({path: '/login', query}) 重定向到登录页
- 登录后由 loadChamberRoutes() 拉取协会详情并 router.addRoutes 全量注册动态路由；registered 之后 beforeEach（L170-L178）只按登录态与 to.matched[].meta.adminPerm 拦截，本路由未配置 meta.adminPerm，因此不拦截已登录管理员的 URL 直达
- 本页不按后端菜单路径拦截直达：res.path 只参与 meta.hidden 计算（左侧导航显隐），不影响 /column/commonProblem 的路由注册与访问判定，也不存在 proRouter 物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 「还原」按钮的显示条件为 v-if="form.serviceType"（L48-L50），即只有已选服务分类时才出现
- 接待人下拉所在表单项的显示条件为 v-if="form.receptionistType === 1"（L124-L143）；接待组下拉所在表单项为 v-if="form.receptionistType === 2"（L144-L163）；「是否显示接待人」「联系电话」「是否显示电话」三个表单项同样受 v-if="form.receptionistType === 1" 控制（L164-L176）
- 咨询提交时段的时段列表整体位于 template v-if="submitTimeMode !== 'unlimited'" 内（L80-L99）：选「不限时」时整块时段配置不渲染；自定义星期勾选组仅 v-if="submitTimeMode === 'custom'" 时出现（L89）
- 时段删除按钮 :disabled="submitTimeRules.length <= 1"（L85-L86，保证至少保留 1 条）；「添加时段」按钮 :disabled="submitTimeRules.length >= 50"（L97-L98）
- 图标预览 el-image 仅在 v-if='form.serviceLogo' 为真时渲染（L31-L40），否则只显示上传按钮
- 左侧配置面板可通过右侧折叠条切换：「div.btn-box」绑定 @click="isHidden = !isHidden"（L212-L215），折叠时给容器加 hidden-a 类（margin-left: -315px，L578-L580），展开时朝左箭头 i 受 v-if="!isHidden" 控制（L213）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：7 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 7 处前端调用点全部命中后端契约（共 7 条路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 钩子先调用 setEditorHeight()，以 window.innerHeight - 230 计算右侧 135Editor 富文本编辑器的 configHeight；随后从 $route.query 解构 id 并赋给 this.id。该高度在渲染时通过 :configHeight 传给模板中的共享组件 Editor（comp__components__135Editor，v-model 绑定 form.contentUrl，L218-L220）。；结果：页面布局高度确定、编辑器挂载完成，本步骤不发起任何后端请求。 （证据：`src/views/column/memberServe/commonProblem.vue#L290-L293`, `src/views/column/memberServe/commonProblem.vue#L305-L307`, `src/views/column/memberServe/commonProblem.vue#L218-L220`）
2. **[created]** 条件：仅在 $route.query.id 为真值时（源码 L294 的 id && this.serviceDetail() 短路求值） → 调用 serviceDetail()：以 this.id 请求 GET /admin/member/service/detail；响应 errno!==0 时仅 warning 提示并中止，否则先 restoreSubmitTimeConfig(res.submitTimeConfig) 还原咨询提交时间模式与时段，再用 fullTask.getHtmlStr(res.contentUrl || res.content) 把 COS 文本还原成富文本 HTML，最后以 {adminId:'', receptionistGroupId:'', receptionistType:1, ...res} 覆盖 this.form。（覆盖 `callId`: column__commonProblem__c007__serviceDetail）；结果：编辑态下表单回填服务分类、图标、标题、服务时间、接待配置、富文本正文，并恢复 submitTimeMode / submitTimeRules（修复 submitTimeConfigError）。 （证据：`src/views/column/memberServe/commonProblem.vue#L290-L294`, `src/views/column/memberServe/commonProblem.vue#L511-L525`, `src/views/column/memberServe/commonProblem.vue#L401-L416`, `src/utils/fullInput.js#L57-L68`）
3. **[created]** 条件：无条件 → 调用 getTypeList()，以 shId: this.$getShId() 请求 GET /admin/member/service/type/list，成功后把 res.data 赋给 typeList 作为「服务分类」下拉选项。（覆盖 `callId`: column__commonProblem__c003__serveTypeList）；结果：服务分类下拉可选；errno!==0 时 warning 提示 res.errmsg 且 typeList 保持空数组。本步骤与后续两个字典型请求均按源码顺序同步发起、无 await 阻塞、异步并发完成（L294-L297）。 （证据：`src/views/column/memberServe/commonProblem.vue#L294-L297`, `src/views/column/memberServe/commonProblem.vue#L417-L424`）
4. **[created]** 条件：无条件 → 调用 getAdminList()，以 shId: this.$getShId() 请求 GET /admin/chamber_admin/adminList，成功后把 res.data 赋给 adminList，作为接待类型为「管理员」时接待人下拉的数据源（选项 label 取 username、value 取 id）。（覆盖 `callId`: column__commonProblem__c005__getUserAdminList）；结果：接待人下拉可选；按源码顺序同步发起、无 await 阻塞、与其它三个首屏请求并发完成。 （证据：`src/views/column/memberServe/commonProblem.vue#L294-L297`, `src/views/column/memberServe/commonProblem.vue#L459-L467`, `src/views/column/memberServe/commonProblem.vue#L128-L133`）
5. **[created]** 条件：无条件 → 调用 getReceptionistGroupList()，以 {shId: this.$getShId(), type: 0} 请求 GET /admin/process/userGroupList，成功后取 res.data?.list 赋给 receptionistGroupList，作为接待类型为「用户组」时接待组下拉的数据源。（覆盖 `callId`: column__commonProblem__c006__userGroupList）；结果：接待组下拉可选；按源码顺序同步发起、无 await 阻塞、与其它三个首屏请求并发完成。 （证据：`src/views/column/memberServe/commonProblem.vue#L294-L297`, `src/views/column/memberServe/commonProblem.vue#L500-L509`, `src/views/column/memberServe/commonProblem.vue#L148-L153`）

## 四、用户核心交互流

### 切换服务分类并自动带出该分类图标（`flow_change_service_type`）
- **触发入口**：`服务分类下拉（placeholder「请选择服务分类」）` / `@change="changeType"`（`src/views/column/memberServe/commonProblem.vue#L9-L17`）
- **前置条件**：服务分类下拉已加载 typeList 选项
  1. 条件：无条件 → changeType(val) 在 typeList 中按 id 查找选中项（未命中则取空对象），把 item.logo 写入 form.serviceLogo。 → 结果：图标区域即时切换为该服务分类的默认图标；若未命中或该分类无 logo，item.logo 为 undefined，form.serviceLogo 被置为 undefined（图标区域显示为空，提交时同样按未上传处理）。 （`src/views/column/memberServe/commonProblem.vue#L426-L429`）

### 还原服务分类的默认图标（`flow_restore_type_logo`）
- **触发入口**：`还原` / `@click="reduction"`（`src/views/column/memberServe/commonProblem.vue#L48-L50`）
- **前置条件**：按钮显示条件为 v-if="form.serviceType"，即已选服务分类
  1. 条件：无条件 → reduction() 以 id: this.form.serviceType * 1 请求 GET /admin/member/service/type/detail。（`callId`: column__commonProblem__c004__serveTypeDetail） → 结果：接口 errno===0 时取 res.data.logo（缺省为空字符串）回写 form.serviceLogo；errno!==0 时 warning 提示 res.errmsg 且不改动图标。 （`src/views/column/memberServe/commonProblem.vue#L449-L457`）

### 上传服务图标到 COS（`flow_upload_logo`）
- **触发入口**：`上传（图标区域的 el-upload 按钮）` / `:before-upload="beforeUpload" + :http-request="httpRequestCos"`（`src/views/column/memberServe/commonProblem.vue#L43-L47`）
- **前置条件**：accept=".jpg,.jpeg,.png" 的 el-upload 自定义上传通道；beforeUpload 校验不通过时返回 false 阻止上传
  1. 条件：无条件（选中文件后先执行） → beforeUpload(file)：file.type 既不是 image/jpg 也不是 image/jpeg、image/png 时提示「只能上传jpg，png格式的图片！」并 return false；file.size / 1024 / 1024 > 10 时提示「单张照片不能超过10M！」并 return false。 → 结果：格式或大小不合法时上传被拦截，表单图标不变。 （`src/views/column/memberServe/commonProblem.vue#L431-L441`）
  2. 条件：仅在 beforeUpload 未返回 false 时 → httpRequestCos({file}) 调用 cosUploadFile(file, 'memberServe', 'logo') 直传 COS，成功后把返回地址写入 form.serviceLogo。 → 结果：图标上传成功并立即在 el-image 中预览（v-if='form.serviceLogo'）。 （`src/views/column/memberServe/commonProblem.vue#L443-L447`）

### 配置咨询提交时间模式与时段（`flow_configure_submit_time`）
- **触发入口**：`咨询提交时间下拉（不限时 / 每天 / 周一至周五 / 自定义星期）` / `@change="changeSubmitTimeMode"；「添加时段」@click="addSubmitTimeRule"；时段删除 @click="submitTimeRules.splice(index, 1)"`（`src/views/column/memberServe/commonProblem.vue#L72-L99`）
- **前置条件**：时段配置整体位于 template v-if="submitTimeMode !== 'unlimited'" 内，选「不限时」时不渲染任何时段行
  1. 条件：无条件 → changeSubmitTimeMode() 先重置 submitTimeConfigError=false；当 submitTimeMode !== 'unlimited' 且 submitTimeRules 为空时自动调用 addSubmitTimeRule() 补一条默认时段；当模式为 daily 或 weekdays 时遍历所有时段重置 weekDays（daily → [1,2,3,4,5,6,7]，weekdays → [1,2,3,4,5]）。 → 结果：切到非「不限时」模式后至少存在一条时段（选「不限时」时不清空已有时段数据，只是整块不渲染），且固定星期模式下星期勾选被统一覆盖。 （`src/views/column/memberServe/commonProblem.vue#L358-L368`）
  2. 条件：无条件（「添加时段」按钮 :disabled="submitTimeRules.length >= 50" 时不可点击） → addSubmitTimeRule() 追加 { weekDays, timeRange: ['08:00', '18:00'] }：weekDays 在 daily 模式下为 [1,2,3,4,5,6,7]、weekdays 模式下为 [1,2,3,4,5]、custom 模式下为空数组。 → 结果：新增一条默认时段行；时段数达到 50 条后按钮置灰不可再添加。 （`src/views/column/memberServe/commonProblem.vue#L97-L98`, `src/views/column/memberServe/commonProblem.vue#L370-L376`）
  3. 条件：仅在 submitTimeRules.length > 1、即删除按钮 :disabled="submitTimeRules.length <= 1" 不成立时 → 点击时段行内的删除图标按钮，直接执行 submitTimeRules.splice(index, 1) 移除该时段。 → 结果：该时段行从列表移除；仅剩 1 条时删除按钮置灰不可点击。 （`src/views/column/memberServe/commonProblem.vue#L84-L87`）

### 切换接待类型并重置接待人/接待组（`flow_change_receptionist_type`）
- **触发入口**：`接待类型下拉（placeholder「请选择接待类型」）` / `@change="changeReceptionistType"`（`src/views/column/memberServe/commonProblem.vue#L102-L112`）
- **前置条件**：下拉选项取 receptionistTypeList：1=管理员、2=用户组、3=单位会员、4=挂载主体
  1. 条件：无条件 → changeReceptionistType(val) 先清空 form.adminId、form.receptionistGroupId、form.mobile、form.receptionist；当 val === 3 时把 form.receptionist 置为「选中单位会员」，val === 4 时置为「专家或供需发布人」。 → 结果：旧的接待人与接待组选择被清空；选「管理员」时显示接待人下拉，选「用户组」时显示接待组下拉，选「单位会员 / 挂载主体」时两者都不显示但记录默认接待人说明文案。 （`src/views/column/memberServe/commonProblem.vue#L476-L489`, `src/views/column/memberServe/commonProblem.vue#L124-L163`）

### 选择接待人并带出联系电话（`flow_select_receptionist`）
- **触发入口**：`接待人下拉（placeholder「请选择接待人」）` / `@change="changeReceptionist"`（`src/views/column/memberServe/commonProblem.vue#L124-L134`）
- **前置条件**：表单项显示条件为 v-if="form.receptionistType === 1"；接待人选项来自 adminList
  1. 条件：无条件 → changeReceptionist(val) 按 id 在 adminList 中查找项，写回 form.mobile = item.mobile || ''、form.adminId（val 非 undefined 且非 null 时取值，否则为 ''）、form.receptionist = item.username || ''。 → 结果：联系电话自动填充为该管理员的手机号并同步接待人姓名；清空选择时三项均被重置。 （`src/views/column/memberServe/commonProblem.vue#L469-L474`）

### 选择接待组（`flow_select_receptionist_group`）
- **触发入口**：`接待组下拉（placeholder「请选择接待组」）` / `@change="changeReceptionistGroup"`（`src/views/column/memberServe/commonProblem.vue#L144-L154`）
- **前置条件**：表单项显示条件为 v-if="form.receptionistType === 2"；接待组选项来自 receptionistGroupList（GET /admin/process/userGroupList 的 data.list）
  1. 条件：无条件 → changeReceptionistGroup(val) 写 form.receptionistGroupId = val || ''；当 val 有值时按 id 在 receptionistGroupList 中查找并把 item.groupName 写入 form.receptionist。 → 结果：接待组 ID 与接待组名称同步更新；清空选择时接待组 ID 置空、form.receptionist 保留原值。 （`src/views/column/memberServe/commonProblem.vue#L491-L498`）

### 保存（或保存并上线）服务配置（`flow_save_service`）
- **触发入口**：`「保存并上线」/「保 存」` / `@click="submit(1)" / @click="submit()"`（`src/views/column/memberServe/commonProblem.vue#L222-L226`）
- **前置条件**：依次通过服务分类、图标、服务标题、服务时间四项必填校验；buildSubmitTimeConfig() 校验咨询提交时段配置通过（否则抛出 Error 中断提交）
  1. 条件：无条件 → submit(publishStatus) 依次校验：!this.form.serviceType → 「请选择服务分类！」；!this.form.serviceLogo → 「请上传图标！」；!this.form.serviceTitle → 「请输入服务标题！」；!this.form.serviceTime → 「请输入服务时间！」。任一不满足即 $message.warning 并 return。 → 结果：校验不通过时终止提交，不发起任何请求。 （`src/views/column/memberServe/commonProblem.vue#L309-L313`）
  2. 条件：无条件（try/catch 包裹） → 调用 buildSubmitTimeConfig()：submitTimeConfigError 为真或模式不合法、时段条数不在 1~50、星期缺失、时间格式不符、结束时间不晚于开始时间时抛出 Error，catch 后 warning 提示 e.message 并 return。 → 结果：校验通过时得到序列化后的 submitTimeConfig（JSON 字符串，含 mode 与 rules[{weekDays,startTime,endTime}]）；失败时提交中止。 （`src/views/column/memberServe/commonProblem.vue#L315-L320`, `src/views/column/memberServe/commonProblem.vue#L378-L399`）
  3. 条件：无条件 → 按 this.form.id 选择接口：有 id 用 serveUpdate，无 id 用 serveCreate；参数为 Object.assign({}, this.form, {shId: this.$getShId(), submitTimeConfig})，当 publishStatus 为真值时补 params.publishStatus = true（「保存并上线」传 1，「保存」不传该参数）。（`callId`: column__commonProblem__c001__serveCreate, column__commonProblem__c002__serveUpdate） → 结果：组装出待提交参数与目标接口。 （`src/views/column/memberServe/commonProblem.vue#L322-L327`）
  4. 条件：无条件 → 执行 params.contentUrl = await fullTask.setCosUrl(params.contentUrl)：正文为空时直接返回空串，已是 COS 地址则原样返回，否则调用 uploadRichTextContent({content}) 把富文本正文上传为 COS 文本文件并回写地址。 → 结果：富文本正文被转成 COS 地址后再随表单提交，避免超长正文直接进请求体。 （`src/views/column/memberServe/commonProblem.vue#L328`, `src/utils/fullInput.js#L88-L104`）
  5. 条件：无条件 → 调用 api(params) 提交，回调中按 res.errno === 0 选择 success/warning 提示 res.errmsg；errno === 0 时继续执行 returnBack()（$closeTagView() + $router.go(-1)）返回上一页。 → 结果：保存成功后关闭当前标签页并回退到来源页；失败时停留在本页并弹出后端错误文案。 （`src/views/column/memberServe/commonProblem.vue#L330-L336`, `src/views/column/memberServe/commonProblem.vue#L527-L530`）

### 「去设置」自动保存后跳转提交表单配置页（`flow_goto_form_settings`）
- **触发入口**：`去设置` / `@click="goFromSetType"`（`src/views/column/memberServe/commonProblem.vue#L196-L200`）
- **前置条件**：与「保存」相同的四项必填校验与咨询提交时段校验必须先通过
  1. 条件：无条件 → goFromSetType() 调用 submit(0, true)：publishStatus 为 0（不写入上线标记），autoSave 为 true。 → 结果：进入自动保存分支：不弹出保存结果提示，只把前端校验走完并提交。 （`src/views/column/memberServe/commonProblem.vue#L301-L304`, `src/views/column/memberServe/commonProblem.vue#L337-L338`）
  2. 条件：仅在自动保存回调执行时（res.errno !== 0 时先 warning 提示再继续） → 执行 this.$closeTagView() 关闭当前标签页视图，随后 this.$router.replace({path: '/activitySet/question', query: {id: res.data.id, questionName: res.data.serviceTitle, type: 12, formId: res.data.formId}}) 跳转到表单配置页 activitySet__question。 → 结果：当前页被替换为 /activitySet/question?type=12&id=…&questionName=…&formId=…，用户在该页继续配置前端提交表单。 （`src/views/column/memberServe/commonProblem.vue#L343-L353`）

### 折叠 / 展开左侧配置面板（`flow_toggle_config_panel`）
- **触发入口**：`左侧面板右侧的折叠条（div.btn-box）` / `@click="isHidden = !isHidden"`（`src/views/column/memberServe/commonProblem.vue#L212-L215`）
  1. 条件：无条件 → 取反 isHidden：容器 :class="{ 'hidden-a': isHidden }" 生效时左侧面板通过 margin-left: -315px 收起；折叠条内的箭头图标在 v-if="!isHidden" 时显示朝左箭头，否则显示朝右箭头。 → 结果：左侧表单面板在收起/展开之间切换，右侧富文本编辑区获得更多可视宽度。 （`src/views/column/memberServe/commonProblem.vue#L5`, `src/views/column/memberServe/commonProblem.vue#L212-L215`, `src/views/column/memberServe/commonProblem.vue#L578-L580`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返 回` / `@click="returnBack"`（`src/views/column/memberServe/commonProblem.vue#L225`）
  1. 条件：无条件 → returnBack() 先执行 this.$closeTagView() 关闭当前标签页视图，再执行 this.$router.go(-1) 回退到上一页。 → 结果：页面回退（返回/上一页）；保存成功后也会复用同一方法自动回退。 （`src/views/column/memberServe/commonProblem.vue#L527-L530`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `column__commonProblem__c001__serveCreate` | 保存并上线 | `POST /admin/member/service/create` | `edeff86fe48a3373abfe46a085f5a7496aa91aa888d630b4aadebe1d106ebaee` | else of if (this.form.id) | `src/views/column/memberServe/commonProblem.vue#L330` |
| `column__commonProblem__c002__serveUpdate` | 保存并上线 | `POST /admin/member/service/update` | `1404b2ef65914068556c24d1503fcd6a50826a12f5ce2554e2b6747f36c307e9` | if (this.form.id) | `src/views/column/memberServe/commonProblem.vue#L330` |
| `column__commonProblem__c003__serveTypeList` | getTypeList | `GET /admin/member/service/type/list` | `d6a42d619345a3b538302646c7828c7bb5c2a43b0c8a97f4a731eac78ac75851` | - | `src/views/column/memberServe/commonProblem.vue#L418-L420` |
| `column__commonProblem__c004__serveTypeDetail` | 还原 | `GET /admin/member/service/type/detail` | `7822caa94bd322b043b2c7d33a8f4ca0012d36c026a58e68df8d2bed9ba04fd5` | - | `src/views/column/memberServe/commonProblem.vue#L450-L452` |
| `column__commonProblem__c005__getUserAdminList` | getAdminList | `GET /admin/chamber_admin/adminList` | `d09b491399c73a760aa2880867b48e8d03d41c85fff3c914d6cab92c46d61963` | - | `src/views/column/memberServe/commonProblem.vue#L461-L463` |
| `column__commonProblem__c006__userGroupList` | getReceptionistGroupList | `GET /admin/process/userGroupList` | `fc66434441a32012c0f2146e00026c411e919f8d74f9172dda879394ab281479` | - | `src/views/column/memberServe/commonProblem.vue#L502-L505` |
| `column__commonProblem__c007__serviceDetail` | serviceDetail | `GET /admin/member/service/detail` | `48b40eb61aeaf36b184171592184d1708356b35650ad6a67aa021efcc4c273d5` | - | `src/views/column/memberServe/commonProblem.vue#L513` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `column__commonProblem__c001__serveCreate` | `data.id` | `id` | 是 | - | `src/views/column/memberServe/commonProblem.vue#L348` |
| `column__commonProblem__c001__serveCreate` | `data.serviceTitle` | `serviceTitle` | 是 | - | `src/views/column/memberServe/commonProblem.vue#L349` |
| `column__commonProblem__c001__serveCreate` | `data.formId` | `formId` | 是 | - | `src/views/column/memberServe/commonProblem.vue#L351` |
| `column__commonProblem__c002__serveUpdate` | `data.id` | `id` | 是 | - | `src/views/column/memberServe/commonProblem.vue#L348` |
| `column__commonProblem__c002__serveUpdate` | `data.serviceTitle` | `serviceTitle` | 是 | - | `src/views/column/memberServe/commonProblem.vue#L349` |
| `column__commonProblem__c002__serveUpdate` | `data.formId` | `formId` | 是 | - | `src/views/column/memberServe/commonProblem.vue#L351` |
| `column__commonProblem__c004__serveTypeDetail` | `data.logo` | `logo` | 是 | - | `src/views/column/memberServe/commonProblem.vue#L455` |
| `column__commonProblem__c006__userGroupList` | `data.list` | `list` | 是 | - | `src/views/column/memberServe/commonProblem.vue#L507` |
| `column__commonProblem__c007__serviceDetail` | `data.submitTimeConfig` | `submitTimeConfig` | 是 | - | `src/views/column/memberServe/commonProblem.vue#L517` |
| `column__commonProblem__c007__serviceDetail` | `data.contentUrl` | `contentUrl` | 是 | - | `src/views/column/memberServe/commonProblem.vue#L518` |
| `column__commonProblem__c007__serviceDetail` | `data.content` | `content` | 是 | - | `src/views/column/memberServe/commonProblem.vue#L518` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__135Editor`（`src/components/135Editor.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `replace` → `activitySet__question`（参数：id, questionName, type, formId，`src/views/column/memberServe/commonProblem.vue#L345-L353`）
  - `go` → `-1`（参数：无，`src/views/column/memberServe/commonProblem.vue#L529`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__135Editor`：右侧主体挂载共享富文本组件 Editor（135Editor），以 id="editor"、:configHeight="configHeight"、v-model="form.contentUrl" 绑定，承载「常见问题」正文的编辑与图片粘贴等能力。（`src/views/column/memberServe/commonProblem.vue#L218-L220`）
- **[file_upload_cos]** `COS:memberServe/logo`：图标上传走 el-upload 的 :http-request 自定义通道，调用 cosUploadFile(file, 'memberServe', 'logo') 直传腾讯云 COS，返回地址写入 form.serviceLogo。（`src/views/column/memberServe/commonProblem.vue#L43-L47`, `src/views/column/memberServe/commonProblem.vue#L443-L447`）
- **[file_upload_cos]** `COS:fullInput 富文本正文`：保存前通过 fullTask.setCosUrl → uploadRichTextContent({content}) 把富文本正文上传为 COS 文本文件，用返回的 COS 地址替换 params.contentUrl 后再提交。（`src/views/column/memberServe/commonProblem.vue#L328`, `src/utils/fullInput.js#L88-L104`, `src/api/cos.js#L209`）
- **[route_navigation]** `activitySet__question`：「去设置」自动保存后执行 $closeTagView() 并 router.replace 到 /activitySet/question，query 携带 id、questionName（取 res.data.serviceTitle）、type=12、formId。（`src/views/column/memberServe/commonProblem.vue#L343-L353`）
- **[route_navigation]** `$router.go(-1)`：保存成功后的 returnBack 与「返 回」按钮都会先 $closeTagView() 再 router.go(-1)，回退到来源页（返回/上一页语义）。（`src/views/column/memberServe/commonProblem.vue#L527-L530`）

- **边界/异常**：直接进入 /column/commonProblem 且未携带 $route.query.id → created 中 id && this.serviceDetail() 短路，不请求 GET /admin/member/service/detail，表单保持初始值（receptionistType 默认 1、showMobile/showReceptionist 默认 true、allowMultiple 默认 true），提交时因 form.id 为空走 serveCreate。（`src/views/column/memberServe/commonProblem.vue#L290-L298`, `src/views/column/memberServe/commonProblem.vue#L257-L275`, `src/views/column/memberServe/commonProblem.vue#L322`）
- **边界/异常**：服务详情返回的 submitTimeConfig 无法解析（JSON 解析失败、mode 不在 unlimited/daily/weekdays/custom 内或 rules 不是数组） → restoreSubmitTimeConfig 捕获异常后把 submitTimeConfigError 置为 true 并提示「咨询提交时间配置异常，请重新选择提交时间类型！」；此后任一保存动作在 buildSubmitTimeConfig 首行抛错，必须重新选择提交时间类型才能提交。（`src/views/column/memberServe/commonProblem.vue#L401-L416`, `src/views/column/memberServe/commonProblem.vue#L378-L379`）
- **边界/异常**：咨询提交时段条数为 0 或大于 50 → buildSubmitTimeConfig 抛出「请配置1至50条咨询提交时段！」，submit 的 catch 弹出 warning 并中止提交；UI 上「添加时段」在时段数 >= 50 时已置灰。（`src/views/column/memberServe/commonProblem.vue#L383`, `src/views/column/memberServe/commonProblem.vue#L316-L320`, `src/views/column/memberServe/commonProblem.vue#L97-L98`）
- **边界/异常**：自定义模式下某个时段未勾选任何星期，或开始时间晚于/等于结束时间，或时间格式不符合 HH:mm → 分别抛出「请选择时段N的星期！」「请选择时段N的开始和结束时间！」「时段N的结束时间必须晚于开始时间！」，经 submit 的 catch 以 warning 展示并中止提交。（`src/views/column/memberServe/commonProblem.vue#L387-L395`）
- **边界/异常**：上传的图标不是 jpg/jpeg/png，或单张图片大小超过 10M → beforeUpload 分别提示「只能上传jpg，png格式的图片！」「单张照片不能超过10M！」并 return false，自定义上传被拦截，form.serviceLogo 不变。（`src/views/column/memberServe/commonProblem.vue#L431-L441`）
- **边界/异常**：「去设置」自动保存分支下后端返回 res.errno !== 0 → 仅把 res.errmsg 以 warning 弹出，随后依然执行 $closeTagView() 与 router.replace('/activitySet/question', …)：跳转目标里的 id / formId 取 res.data.id / res.data.formId，失败响应可能取不到这两个值。（`src/views/column/memberServe/commonProblem.vue#L337-L354`）
- **边界/异常**：三个字典型接口（服务分类 / 协会管理员 / 接待用户组）或服务详情接口返回 errno !== 0 → 各自仅 $message.warning(res.errmsg) 后 return，对应下拉保持空数组（typeList / adminList / receptionistGroupList），页面其余部分仍可用。（`src/views/column/memberServe/commonProblem.vue#L417-L424`, `src/views/column/memberServe/commonProblem.vue#L459-L467`, `src/views/column/memberServe/commonProblem.vue#L500-L509`, `src/views/column/memberServe/commonProblem.vue#L512-L514`）
- **边界/异常**：提交阶段富文本上传失败（fullTask.setCosUrl → uploadRichTextContent reject），或 serveCreate/serveUpdate 请求在网络层 reject → 本页只有 buildSubmitTimeConfig 被 try/catch 包裹（第 316-320 行）；第 328 行 await fullTask.setCosUrl 与第 330 行 api(params).then(...) 都没有 catch，失败属未捕获 rejection——submit 内的 success/warning 提示不会执行（网络层失败时只有 axios 拦截器弹通用错误），不会 returnBack 或跳转，页面停留在表单（本页无 loading 状态，按钮不会卡住）。（`src/views/column/memberServe/commonProblem.vue#L315-L336`, `src/views/column/memberServe/commonProblem.vue#L328`, `src/utils/fullInput.js#L88-L104`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：共享组件 comp__components__135Editor（src/components/135Editor.vue，tagName=Editor）的内部实现（工具栏、粘贴图片上传、iframe 编辑域）未在本页切片展开；本页只通过 v-model="form.contentUrl" 双向绑定正文并在保存时交给 fullTask.setCosUrl 转 COS 地址，其内部交互细节未覆盖。（`src/views/column/memberServe/commonProblem.vue#L218-L220`, `src/views/column/memberServe/commonProblem.vue#L328`）
