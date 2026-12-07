# `/finance/orderService` — 财务管理 > 服务费用

- **`pageId`**：`finance__orderService` · **菜单域**：`finance` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/finance/orderService.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2659-L2667`

## 一、页面概览

「服务费用」页（/finance/orderService）位于「财务管理 -> 服务费用」，用于维护协会对外收取服务费用的价目（会员价 / 非会员价）及其费用分类。路由静态声明了 meta.hidden: true，但未配置 meta.adminPerm，permission.js 第 42–44 行会在后端菜单返回后按 res.path 重算 child.meta.hidden（静态标记被重算覆盖），因此左侧菜单显隐由后端菜单数据决定；本路由不在 whiteList、须登录，登录后 URL 直达不受后端菜单路径拦截。页面 created 中先 await 拉取费用分类 /admin/fee/feeTypes，再取费用列表 /admin/fee/feeList（串行依赖），页内提供「费用分类」分类维护弹窗、「添加费用 / 修改费用」价目弹窗与「确定要删除…」二次确认，删除分别调用 /admin/fee/deleteFeeType 与 /admin/fee/deleteFee。本页无共享组件、无跨页跳转、无 Vuex/Storage 写入。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「财务管理 -> 服务费用」进入 /finance/orderService；登录后动态路由由 router.addRoutes 全量注册，也可直接输入 URL 访问该路由。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/finance/orderService`） · 静态隐藏：`True`
- 路由静态声明 meta.hidden: true 且未配置 meta.adminPerm，但该静态标记不具决定性：permission.js 第 42–44 行的 getAddRoute 对无 adminPerm 的子路由执行 child.meta.hidden = !checkPathExistence(role, route[i].path, path)，即按后端返回的菜单 res.path 重算并覆盖静态值——后端下发 /finance/orderService 时左侧菜单显示，未下发时隐藏。
- 不在 permission.js 硬编码隐藏名单内（hardcodedHiddenOverrides 为空），也不属于 constantRouterMap，故其显隐完全取决于上述后端菜单路径重算。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由未被列入 permission.js 的 whiteList 白名单，进入前须通过登录态校验：缺少 shId / adminId / Authorization 任一值时 next({path: '/login'})。
- 登录后动态路由全量 addRoutes 注册，beforeEach 仅按登录态与 to.matched[].meta.adminPerm 拦截直达；本路由未配置 adminPerm，故不存在管理员级别限制，也没有 proRouter 物理裁剪，后端菜单路径只参与左侧菜单显隐重算，不参与 URL 直达判定。

### 2.3 页内控件门控（`uiElementGuards`）
- 费用分类编辑弹窗标题为动态表达式 (feeTypeForm.id ? '修改' : '添加') + '费用分类'，费用编辑弹窗标题为 (feeForm.id ? '修改' : '添加') + '服务费用'（id 为空时显示「添加…」）。
- 三个 el-dialog（费用分类、费用分类编辑、服务费用编辑）均设置 :close-on-click-modal="false"，点击遮罩不会关闭；费用分类弹窗的底部「取 消」「确 定」在模板里被注释掉，该弹窗只能靠右上角关闭图标 / ESC 关闭；两个编辑弹窗可通过「取 消」或保存成功关闭，也仍可用右上角关闭图标与 ESC 关闭。
- 费用分类弹窗内的分类列表为前端切片分页：el-table :data="feeTypeList.slice((feeTypeQuery.page-1)*feeTypeQuery.size, (feeTypeQuery.page)*feeTypeQuery.size)"，「享受会员折扣」列展示 scope.row.discountEnable ? '是' : '否'。
- 顶部展示「总数:{{ total }}」；列表会员价 / 非会员价列分别渲染 `{{ scope.row.memberFee }} 元`、`{{ scope.row.noMemberFee }} 元`；操作列「修改」「删除」为无条件的行内按钮（无 v-if 守卫）。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：8 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 8 处前端调用点全部命中后端契约（共 8 条路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（created 为 async，第一句即 await this.getFeeTypeList()） → 在 created 中先 await 调用 getFeeTypeList()：new Promise 包裹 feeTypes({ shId: this.$getShId() }) 请求 /admin/fee/feeTypes，成功（res.errno === 0）时把 res.data 映射为 feeTypeList 并逐项写入 index = index + 1，同时 feeTypeQuery.total = feeTypeList.length，随后 resolve(1) 释放 await。（覆盖 `callId`: finance__orderService__c002__feeTypes）；结果：费用分类列表就绪：既作为费用列表行的 feeTypeName 归一化数据源，也作为费用弹窗「费用分类」下拉与分类维护弹窗的数据源；若 errno !== 0 则只提示 res.errmsg 且不 resolve，created 中后续的 getList 将不会执行。 （证据：`src/views/finance/orderService.vue#L203-L207`, `src/views/finance/orderService.vue#L243-L258`）
2. **[created]** 条件：无条件（在 order 1 的 Promise resolve 之后串行执行） → getList() 调用 feeList({ shId: this.$getShId(), page: this.page, size: this.size, feeType: this.feeType || null }) 请求 /admin/fee/feeList；成功时把 res.data.list 逐行写入 index = index + 1，并用 this.feeTypeList.find(feeTypeItem => feeTypeItem.id === item.feeType) 回填 feeTypeName（未命中为 ''），最后 this.total = res.data.total || 0。（覆盖 `callId`: finance__orderService__c001__feeList）；结果：渲染服务费用列表与顶部总数；data.feeType 从未被赋值，故请求固定携带 feeType=null（不做分类过滤）。 （证据：`src/views/finance/orderService.vue#L203-L207`, `src/views/finance/orderService.vue#L218-L237`）

## 四、用户核心交互流

### 翻页刷新费用列表（切换每页条数不主动刷新）（`flow_page_change`）
- **触发入口**：`分页组件（total, sizes, prev, pager, next）` / `@current-change="handleCurrentChange"（模板未绑定 @size-change，组件中也不存在 handleSizeChange 方法）`（`src/views/finance/orderService.vue#L39-L41`）
- **前置条件**：列表已完成首屏加载
  1. 条件：无条件 → handleCurrentChange(val) 写入 this.page = val 后调用 getList()；切换每页条数时仅由 :page-size.sync 把新值同步给 this.size，模板没有 @size-change、组件也没有 handleSizeChange 方法，因此不会直接调用 getList()，列表要等下一次翻页（或 Element 因页码越界回退而额外触发 current-change）才按新 size 重新请求。 → 结果：仅翻页（current-change）会按新页码重新请求 /admin/fee/feeList（复用 order 2 的同一调用点 getList），列表与 feeTypeName 重新归一化；切换每页条数本身不刷新列表。 （`src/views/finance/orderService.vue#L39-L41`, `src/views/finance/orderService.vue#L259-L262`, `src/views/finance/orderService.vue#L218-L237`）

### 打开「费用分类」维护弹窗（`flow_open_fee_type_dialog`）
- **触发入口**：`「费用分类」（顶栏按钮）与「设置」（费用弹窗内费用分类旁的文本按钮）` / `@click="clickFeeType"`（`src/views/finance/orderService.vue#L9`, `src/views/finance/orderService.vue#L129`）
- **前置条件**：无可见性守卫（两处按钮均无条件渲染）
  1. 条件：无条件 → clickFeeType() 先 await this.getFeeTypeList() 重新拉取 /admin/fee/feeTypes（刷新分类列表与 feeTypeQuery.total），Promise resolve 后再置 this.feeTypeVisible = true 打开「费用分类」弹窗。 → 结果：弹窗展示最新的费用分类（前端切片分页）与「添加分类」入口。 （`src/views/finance/orderService.vue#L238-L241`, `src/views/finance/orderService.vue#L44-L53`）

### 添加费用分类（`flow_add_fee_type`）
- **触发入口**：`「添加分类」→「确 定」` / `@click="addFeeType" → @click="submitFeeType"`（`src/views/finance/orderService.vue#L52`, `src/views/finance/orderService.vue#L108`）
- **前置条件**：费用分类弹窗已打开；表单为 el-form（无 rules），页面以 class="required" 标注必填，校验由接口 errno 返回兜底
  1. 条件：无条件 → addFeeType() 把 feeTypeForm 重置为 { discountEnable: false, typeName: '', id: '' } 并置 opFeeTypeVisible = true，弹出「添加费用分类」对话框。 → 结果：展示分类名称（maxlength=10，show-word-limit）与「会员折扣」el-switch 表单项。 （`src/views/finance/orderService.vue#L209-L217`, `src/views/finance/orderService.vue#L86-L105`）
  2. 条件：无条件（id 为空 → 走 createFeeType 分支） → submitFeeType() 以 let API = this.feeTypeForm.id ? updateFeeType : createFeeType 选择接口，组装 params = { discountEnable, shId: this.$getShId(), typeName }（有 id 时补 params.id），以 await API(JSON.stringify(params)) 提交，按 res.errno === 0 选择 $message.success 或 $message.warning 提示 res.errmsg，随后 await this.getFeeTypeList() 刷新分类并关闭弹窗。（`callId`: finance__orderService__c003__createFeeType, finance__orderService__c004__updateFeeType） → 结果：分类写入成功后弹窗关闭，费用分类列表与下拉选项同步刷新。 （`src/views/finance/orderService.vue#L263-L276`）

### 编辑费用分类（`flow_edit_fee_type`）
- **触发入口**：`分类行内「编辑」` / `@click="updateFeeType(scope.row)"`（`src/views/finance/orderService.vue#L67`）
- **前置条件**：费用分类弹窗已打开且列表非空
  1. 条件：无条件 → updateFeeType(row) 解构 { discountEnable, id, typeName } 回填 feeTypeForm 并置 opFeeTypeVisible = true，标题因 feeTypeForm.id 非空而变为「修改费用分类」。 → 结果：表单回显原分类名称与折扣开关。 （`src/views/finance/orderService.vue#L289-L293`）
  2. 条件：无条件（feeTypeForm.id 非空 → 走 updateFeeType 分支） → submitFeeType() 走 updateFeeType 分支（params 额外带 id），提交后同样按 res.errno === 0 提示 res.errmsg，并 await this.getFeeTypeList() 刷新分类、关闭弹窗。 → 结果：分类修改生效，费用分类列表刷新。 （`src/views/finance/orderService.vue#L263-L276`）

### 删除费用分类（二次确认）（`flow_delete_fee_type`）
- **触发入口**：`分类行内「删除」` / `@click="deleteFeeType(scope.row)"`（`src/views/finance/orderService.vue#L68`）
- **前置条件**：行数据 id 非空（if (!id) return; 命中则不发包、无提示）；需在 $confirm 弹窗中确认
  1. 条件：无条件 → deleteFeeType(row) 先取 const { id } = row 并在 id 为空时直接 return，然后 await this.$confirm('确定要删除该费用分类吗？删除后关联数据会丢失且不可恢复，请谨慎操作！', '提示', { type: 'warning' })。 → 结果：用户取消时 $confirm 抛出 reject，后续删除请求不会发出。 （`src/views/finance/orderService.vue#L277-L282`）
  2. 条件：仅在 $confirm 被确认后 → 调用 await deleteFeeType({ feeTypeId: id }) 请求 /admin/fee/deleteFeeType，按 res.errno === 0 选择 $message.success / $message.warning 提示 res.errmsg，随后 await this.getFeeTypeList() 重新拉取分类。（`callId`: finance__orderService__c005__deleteFeeType） → 结果：分类删除后分类列表与费用下拉同步刷新（费用列表中已有记录的关联数据由后端判定「关联数据会丢失」）。 （`src/views/finance/orderService.vue#L283-L288`）

### 添加服务费用（`flow_add_fee`）
- **触发入口**：`「添加费用」→「确 定」` / `@click="addFee" → @click="saveFee"`（`src/views/finance/orderService.vue#L11`, `src/views/finance/orderService.vue#L161`）
- **前置条件**：费用分类已存在（下拉数据来自 feeTypeList）；saveFee 内四项前置校验：费用分类 / 费用名称 / 会员价 / 非会员价 均不可为空
  1. 条件：无条件 → addFee() 把 feeForm 重置为 { feeName:'', feeType:'', id:'', memberFee:'', noMemberFee:'', feeDesc:'' } 并置 feeVisible = true；弹窗内「费用分类」下拉 v-for 遍历 feeTypeList（:value="item.id"、:label="item.typeName"），费用名称 maxlength=20、费用说明 textarea maxlength=250、会员价 / 非会员价 type=number maxlength=10。 → 结果：弹出「添加服务费用」对话框并展示分类下拉与「设置」快捷入口。 （`src/views/finance/orderService.vue#L314-L325`, `src/views/finance/orderService.vue#L113-L154`）
  2. 条件：仅在四个前置校验全部通过时（否则命中第一条即 $message.warning 并 return，不发包） → saveFee() 按顺序校验 if(!feeType) return '请选择费用分类'、if(!feeName) return '请输入费用名称'、if(!memberFee) return '请输入会员价'、if(!noMemberFee) return '请输入非会员价'；通过后组装 params = { feeName, feeType, memberFee, noMemberFee, feeDesc, shId } 并以 let API = this.feeForm.id ? updateFee : createFee 选择接口，await API(JSON.stringify(params)) 后按 res.errno === 0 提示，关闭弹窗并 getList()。（`callId`: finance__orderService__c006__createFee, finance__orderService__c007__updateFee） → 结果：费用写入成功后弹窗关闭、列表重新加载。 （`src/views/finance/orderService.vue#L294-L313`）

### 修改服务费用（`flow_edit_fee`）
- **触发入口**：`行内「修改」` / `@click="updateFee(scope.row)"`（`src/views/finance/orderService.vue#L33`）
- **前置条件**：列表已加载出费用记录
  1. 条件：无条件 → updateFee(row) 解构 { feeName, feeType, id, memberFee, noMemberFee, feeDesc } 回填 feeForm 并置 feeVisible = true，标题变为「修改服务费用」。 → 结果：表单回显待修改的费用信息。 （`src/views/finance/orderService.vue#L326-L331`）
  2. 条件：仅在四项前置校验通过后（feeForm.id 非空 → updateFee 分支，params 额外带 id） → saveFee() 走 updateFee 分支提交，按 res.errno === 0 提示，关闭弹窗并 getList() 刷新列表。 → 结果：费用修改生效后列表重新加载。 （`src/views/finance/orderService.vue#L294-L313`）

### 删除服务费用（二次确认）（`flow_delete_fee`）
- **触发入口**：`行内「删除」` / `@click="deeFee(scope.row)"`（`src/views/finance/orderService.vue#L34`）
- **前置条件**：行数据 id 非空（if (!id) return; 命中则不发包）；需在 $confirm 弹窗中确认
  1. 条件：无条件 → deeFee(row) 先取 const { id } = row 并在 id 为空时 return，然后 await this.$confirm('确定要删除该费用吗？删除后关联数据会丢失且不可恢复，请谨慎操作！', '提示', { type: 'warning' })。 → 结果：取消时 reject，不发出删除请求。 （`src/views/finance/orderService.vue#L332-L337`）
  2. 条件：仅在 $confirm 被确认后 → 调用 await deleteFee({ feeId: id }) 请求 /admin/fee/deleteFee，按 res.errno === 0 提示 res.errmsg，随后调用 await this.getList()：getList 非 async 且不返回内部 Promise，该 await 实为空转，feeList 请求发起后方法即结束。（`callId`: finance__orderService__c008__deleteFee） → 结果：费用删除后列表与总数刷新。 （`src/views/finance/orderService.vue#L338-L342`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `finance__orderService__c001__feeList` | 初始化/加载 | `GET /admin/fee/feeList` | `900f107a75231533fce1f7a6ed6bb692f96dd639080f93d506a2737ab508941d` | - | `src/views/finance/orderService.vue#L219-L224` |
| `finance__orderService__c002__feeTypes` | getFeeTypeList | `GET /admin/fee/feeTypes` | `25c49528ae4810b584edaf473b08a0154e6c9e29b1f03fae7479408e1a25030a` | - | `src/views/finance/orderService.vue#L245-L247` |
| `finance__orderService__c003__createFeeType` | 确 定 | `POST /admin/fee/createFeeType` | `ff9f7c78662c69dcfa3982bc4538f1e2304f4999116352d8d8f3c45c6e1c1992` | else of if (this.feeTypeForm.id) | `src/views/finance/orderService.vue#L272` |
| `finance__orderService__c004__updateFeeType` | 确 定 | `POST /admin/fee/updateFeeType` | `29eee19a6ae68d61b75f99076845b06c567b1e3fee7f41c94ea96b834de4ccbd` | if (this.feeTypeForm.id) | `src/views/finance/orderService.vue#L272` |
| `finance__orderService__c005__deleteFeeType` | 删除 | `POST /admin/fee/deleteFeeType` | `f391032cef76d4e7e08daf47f75b257606f6989ff2e2f8e1d8b3157328ed5b15` | if(!id) return; | `src/views/finance/orderService.vue#L283-L285` |
| `finance__orderService__c006__createFee` | 确 定 | `POST /admin/fee/createFee` | `a01070bcdb70053524eadb7af71f775ca7af064e83660285b82e59314938c558` | else of if (this.feeForm.id) ; if(!noMemberFee) return this.$message.warning("请输入非会员价"); | `src/views/finance/orderService.vue#L308` |
| `finance__orderService__c007__updateFee` | 确 定 | `POST /admin/fee/updateFee` | `bf08955fbfc99c00cd2ca52e43b3dda53183f1a8030f77f96b5ee3e3aa859933` | if (this.feeForm.id) ; if(!noMemberFee) return this.$message.warning("请输入非会员价"); | `src/views/finance/orderService.vue#L308` |
| `finance__orderService__c008__deleteFee` | 删除 | `POST /admin/fee/deleteFee` | `ce818bb16e3b0618bb40037131b94f64b805d48da92d05da31c80425fb200054` | if(!id) return; | `src/views/finance/orderService.vue#L338-L340` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `finance__orderService__c001__feeList` | `data.list` | `list` | 是 | - | `src/views/finance/orderService.vue#L226` |
| `finance__orderService__c001__feeList` | `data.total` | `total` | 是 | - | `src/views/finance/orderService.vue#L235` |

## 六、共享组件与跨页跳转


## 七、副作用与异常边界

- **[api_mutation]** `src/api/fee.js#createFee / updateFee / createFeeType / updateFeeType`：保存服务费用与费用分类时按主键二选一发起写请求（feeForm.id / feeTypeForm.id 为空走 create，否则走 update），参数统一 JSON.stringify 后提交；这 4 个写接口未匹配到后端 v1 契约路由，故未被收录为页面 apiCalls，其成败仅以 res.errno === 0 判断并提示 res.errmsg。（`src/views/finance/orderService.vue#L263-L276`, `src/views/finance/orderService.vue#L294-L313`）

- **边界/异常**：/admin/fee/feeTypes 返回 errno !== 0 → getFeeTypeList 在 then 回调中直接 return（未调用 resolve(1)），其返回的 Promise 永不 resolve：created 中 await 之后的 getList() 不会执行，首屏只显示总数 0、列表为空；clickFeeType 中同样卡住，费用分类弹窗不会被打开；submitFeeType 与 deleteFeeType 里「写操作成功后再 await this.getFeeTypeList() 刷新分类」的收尾也会永久挂起（提交成功后 opFeeTypeVisible 不关闭、删除后流程不结束）。（`src/views/finance/orderService.vue#L243-L258`, `src/views/finance/orderService.vue#L203-L207`, `src/views/finance/orderService.vue#L238-L241`, `src/views/finance/orderService.vue#L274-L275`, `src/views/finance/orderService.vue#L287`）
- **边界/异常**：/admin/fee/feeList 返回 errno !== 0 → this.$message.warning(res.errmsg) 后直接 return，list / total 保持上一次数据，不做清空。（`src/views/finance/orderService.vue#L218-L225`）
- **边界/异常**：删除时行数据缺少 id → deleteFeeType 与 deeFee 均在 `if(!id) return;` 处静默返回，既不弹二次确认也不发包，无任何提示。（`src/views/finance/orderService.vue#L277-L280`, `src/views/finance/orderService.vue#L332-L336`）
- **边界/异常**：saveFee 的四项必填校验任一不满足（未选费用分类 / 未填名称 / 未填会员价 / 未填非会员价） → 命中第一条即 $message.warning（依次为「请选择费用分类」「请输入费用名称」「请输入会员价」「请输入非会员价」）并 return，不发起写请求；由于 el-form 未配置 rules，纯数字 / 中文等格式约束仅靠输入框 maxlength 或 type=number 限制。（`src/views/finance/orderService.vue#L294-L303`, `src/views/finance/orderService.vue#L92-L96`）
- **边界/异常**：用户在 $confirm 二次确认弹窗中点击取消 → deleteFeeType 与 deeFee 的 await $confirm 抛出 reject，函数中断，$confirm 之外的 $message 与刷新逻辑均不执行（页面未加 try/catch，控制台出现未捕获的取消异常，不影响界面）。（`src/views/finance/orderService.vue#L281-L288`, `src/views/finance/orderService.vue#L337-L342`）
- **边界/异常**：页面 data 中的 feeType 过滤字段无任何模板绑定或赋值点 → getList 始终以 feeType: this.feeType || null 即 feeType=null 请求 /admin/fee/feeList，分类筛选能力在本页没有 UI 入口，列表始终为全部费用。（`src/views/finance/orderService.vue#L178`, `src/views/finance/orderService.vue#L218-L224`）
- **边界/异常**：任一接口在 HTTP / 网络层失败被 axios 响应拦截器 reject（拦截器先弹出全局「后台不能连接，请检查网络或联系协会易系统管理员」再 reject），而非返回业务 errno → 页面所有方法都没有 try/catch：submitFeeType / deleteFeeType / saveFee / deeFee 的 await 处直接中断，其后的 $message、关闭弹窗与刷新逻辑都不执行，async 方法产生未捕获 rejection；getList 的 .then 链同样没有 catch，list / total 保持原值；getFeeTypeList 的外层 Promise 既不 resolve 也不 reject（内层 rejection 未捕获），依赖它的 created 与 clickFeeType 会永久挂起。（`src/views/finance/orderService.vue#L218-L237`, `src/views/finance/orderService.vue#L243-L258`, `src/views/finance/orderService.vue#L263-L276`, `src/views/finance/orderService.vue#L277-L288`, `src/views/finance/orderService.vue#L294-L313`, `src/views/finance/orderService.vue#L332-L342`）

## 八、待核实项与不确定性

- 无显式不确定项。
