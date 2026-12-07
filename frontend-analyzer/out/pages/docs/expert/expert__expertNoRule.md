# `/expert/expertNoRule` — 专家管理 > 专家编号规则

- **`pageId`**：`expert__expertNoRule` · **菜单域**：`expert` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/expert/expertNoRule.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`, `FE-CACHE-01`
- **源码证据**：`src/router/index.js#L3388-L3395`

## 一、页面概览

「专家编号规则」页（/expert/expertNoRule）位于左侧导航「专家管理 -> 专家编号规则」，用分段（固定段 / 递增段 / 变量段）方式配置专家（证书）编号的生成规则。本路由是 asyncRouterMap 动态路由，左侧菜单显隐由 permission.js 依据后端返回的 res.path 重算 meta.hidden 决定，访问须已登录，且 beforeEach 不按后端菜单路径拦截 URL 直达。首屏先由 formMixin 的 created 发起 /admin/region/regionList（省市区字典，带缓存；Vue 只同步调用各混入的 created、不会 await 其返回的 Promise，故该请求与组件 created 的 varFields 请求并发在途），组件 created 再 await /admin/noRule/varFields（可选变量字段），随后 await /admin/noRule/getNoRules（分段列表，page=1、size=0 取全量），之后支持新增 / 编辑 / 删除分段与拖拽调整顺序（/admin/noRule/move）。页面复用 requestDataMixins 的字典缓存、formMixin 的表单增强方法，并在表格首列使用共享组件 DraggedSvg 作为拖拽句柄。

## 二、四层权限与入口约束

- **访问入口**：登录后由左侧导航「专家管理 -> 专家编号规则」进入 /expert/expertNoRule；也可在已登录状态下直接输入该 URL 访问。该路由注册在 asyncRouterMap 的 /expert 父路由（meta.title「专家管理」）下作为子路由，路由记录未传 props，因此组件按 props 默认值取 ruleTitle「专家编号规则」与 noRuleType 5。
- **URL 参数**：无 query / params 读取：页面脚本未访问 $route.query 或 $route.params，编号类型固定取自 props 默认值 noRuleType = 5（路由记录未传 props 覆盖）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/expert/expertNoRule`） · 静态隐藏：`False`
- 路由在 src/router/index.js 的 asyncRouterMap 中声明（L3388-L3395），未写 meta.hidden，也未配置 meta.adminPerm，故不存在静态隐藏标记（staticHidden: false）
- 左侧菜单显隐由 permission.js 的 getAddRoute 在登录后按后端返回的角色路由重算：child.meta.hidden = child.meta.adminPerm ? getCurrentAdminLevel() < child.meta.adminPerm || !!child.meta.hidden : !checkPathExistence(role, route[i].path, path)——后端返回 /expert/expertNoRule 时菜单显示，未返回时隐藏（该结果只作用于左侧导航，不影响路由注册）
- permission.js 中不存在针对 /expert/expertNoRule 的硬编码隐藏覆盖（hardcodedHiddenOverrides 为空），也无 meta.adminPerm 分支参与本路由的显隐计算

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在免登录 whiteList（permission.js L135 的 ['/printf', '/certAutoForNode', '/member-view-iframe', '/audit-user-iframe', '/subFormList']）内：beforeEach 先校验 getShId() / getAdminId() / getAuthorization()，任一缺失即 next({path: '/login', query})，具备登录态后才继续
- 登录后动态路由全量 addRoutes 注册，beforeEach 不按 res.path 拦截 URL 直达
- 本路由无 meta.adminPerm 级别限制，故 beforeEach 中按 to.matched 查找 meta.adminPerm 的越级重定向逻辑（next({path: '/dashboard/home', replace: true})）不作用于本页；physicalRoutePruningGates 为空，不存在 proRouter 物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 分段类型下拉在编辑态禁用：:disabled="!!form.id"，即打开编辑弹窗后 form.id 非空便不能再改分段类型
- 「变量字段」表单项仅在 v-if="form.type === 3" 时渲染
- 「选项编号」区块仅在 v-if="form.type === 3 && showOptionsList" 时渲染，内部 v-for 遍历 form.optionValues 逐项渲染编号输入框
- 长度区按类型切换：form.type === 1 时只读展示 form.defaultValue.length；form.type === 2 时渲染长度输入框；form.type === 3 时固定显示「不限制长度」
- 「默认值」表单项仅 v-if="form.type === 1"；「初始值」与「预览」表单项仅 v-if="form.type === 2"
- 「预览」区按 showPreviewIncreNum 切换：为真时输出 form.startValue.toString().padStart(form.length, 0)，为假时显示「长度或初始值输入有误！」
- 表格「类型」列按行数据分段渲染：type === 1「固定」、type === 2「递增」、type === 3「变量」
- 弹窗标题按 :title="form.id ? '修改字段' : '添加字段'" 切换；顶部「添加分段」「返回」与行内「编辑」「删除」按钮均无 v-if / :disabled 条件

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：13 · 观测鉴权级别：`allowlist`, `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 14 处前端调用点全部命中后端契约（对应 13 条去重后端路由，属`xhy-api` 服务），鉴权级别为混合模式（`allowlist`、`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`），既有需校验 Bearer Token 身份的受保护路由，也包含免登录放行/认证忽略路由。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：formMixin 的 created 钩子先于本组件 created 执行（本页 mixins 为 [mixin, requestDataMixins, formMixin]，见 L132）；Vue 只按序同步调用各混入的 created、不会 await 其返回的 Promise，因此本步骤的 regionList 请求与随后组件 created 的 varFields 请求同时在途；且仅在 Vuex state.regionList 为空、缓存未命中时真正发起请求 → formMixin 的 async created 调用 this.getRegionListMixin()：Vuex state.regionList 已有数据时直接深拷贝复用，为空时经 RequestCacheDecorator(regionList, {cacheTimeSec: 1}) 发起 GET /admin/region/regionList，res.errno === 0 时 commit('regionList', res.data) 并把省市区树赋给 this.regionDataMixin（覆盖 `callId`: expert__expertNoRule__c002__regionList）；结果：本页持有省市区树 regionDataMixin 与 Vuex regionList 缓存，供「变量字段 = 会员区域（memberRegionCode）」时生成选项编号；同会话其他页面可直接命中缓存不再请求 （证据：`src/components/xhyForm/formMixin.js#L40-L42`, `src/common/mixins/requestDataMixins.js#L53-L67`）
2. **[created]** 条件：无条件（本组件 created 的第一条 await，位于 getList 之前） → await this.getCategoryFields() 调用 getVarFields({shId: this.$getShId(), noRuleType: this.noRuleType(默认 5), subjectId: 0})；res.errno === 0 时把 res.data 写入 this.categoryFieldList，否则 $message.warning(res.errmsg || '获取分类字段失败')，请求抛出异常时 console.error 并 $message.error('获取分类字段失败')（覆盖 `callId`: expert__expertNoRule__c013__getVarFields）；结果：categoryFieldList 就绪；computed allVariableFields = permitList（内置年 / 月 / 日）+ categoryFieldList，成为「变量字段」下拉数据源，并用于列表 permitName 回显 （证据：`src/views/expert/expertNoRule.vue#L180-L183`, `src/views/expert/expertNoRule.vue#L191-L194`, `src/views/expert/expertNoRule.vue#L392-L408`）
3. **[created]** 条件：无条件（在 await getCategoryFields() 之后串行发起；getCategoryFields 失败也不会阻断本步骤） → await this.getList() 调用 getMemberNoRules({shId: this.$getShId(), noRuleType: this.noRuleType(默认 5), page: 1, size: 0})，用 res.data.list 赋值 this.list，并为每行补 index = index + 1，再用 allVariableFields.find(permitItem => permitItem.id === item.variable) 回显变量分段的字段名 permitName（覆盖 `callId`: expert__expertNoRule__c007__getMemberNoRules）；结果：分段列表渲染（page=1、size=0 表示不分页一次取全量）；变量段命中不到字段时 permitName 为空字符串；getList 写入的 item.index 未被模板使用（「序号」列绑定的是 prop="sortOrder"，显示后端排序号，L17） （证据：`src/views/expert/expertNoRule.vue#L203-L217`, `src/views/expert/expertNoRule.vue#L17`）
4. **[mounted]** 条件：无条件——按钩子归类排在 created 步骤之后，但实际执行时 Vue 不等待本组件 async created 的 await 链：mounted 在 getCategoryFields 请求返回前就已执行，此时仅 regionList / varFields 请求在途、列表数据尚未回填（getList 要等 varFields 返回后才发起） → initializeSortable() 调用 initDraggableUtil({context: this, apiMethod: updateNoRuleSort})，以 .el-table__body-wrapper tbody 为容器、handle: '.draggedSvg' 创建 Sortable 实例；本步骤只绑定拖拽句柄与 onEnd 回调，不发任何请求；结果：表格行可通过首列 DraggedSvg 拖拽调整顺序，只在拖拽落位后才触发 /admin/noRule/move （证据：`src/views/expert/expertNoRule.vue#L184-L186`, `src/views/expert/expertNoRule.vue#L197-L202`, `src/utils/sortOrder.js#L75-L77`, `src/components/column/DraggedSvg.vue#L2-L17`）
5. **[mixin_hook]** 条件：仅当页面挂载共享表单组件 xhy-form（componentId comp__components__xhyForm__xhyForm）并渲染 classificationIdList / industryIds、committees、internationalCode 等字段选项时才成立；本页模板（L1-L110）未渲染 xhy-form，也没有字段选项入口，故本页运行时不发起以下三个请求 → getItemOptionListMixin（formMixin L135-L230）按 fieldProperty 分支装载字段选项：classificationIdList / industryIds → classificationList({shId, page: 1, size: 10000, type: fieldProperty === 'industryIds' ? 8 : 1})；committees → branchList({shId, branchType: 2})；internationalCode → await this.getAreaPhoneMixin()，先读 Vuex REQUEST_DATA_Obj.phoneOptions，未命中再经 RequestCacheDecorator 发起 GET /admin/region/allAreaMobileCode 并回写缓存（覆盖 `callId`: expert__expertNoRule__c001__getPhoneArea, expert__expertNoRule__c004__classificationList, expert__expertNoRule__c005__branchList）；结果：这些字典数据只回填到 xhy-form 字段的 item.option（标签转 t / bizValue）；本页无 xhy-form 与字段渲染，运行时不会产生这三个请求，仅作为混入能力随页面注册 （证据：`src/components/xhyForm/formMixin.js#L135-L175`, `src/components/xhyForm/formMixin.js#L202-L212`, `src/common/mixins/requestDataMixins.js#L40-L50`）
6. **[mixin_hook]** 条件：仅当挂载 xhy-form 且发生数据源字段远程搜索（loadDataListMixin 的 debounce 回调）或表单含 paramType === 'statistics' 字段的统计预览时才成立；本页无对应入口，运行时同样不发起 → loadDataListMixin（L96-L112）在 query !== '' || (this.configList[index]?.formParamLimit.dataSourceType !== 1 && !this.configList[index]?.options.length) 时 GET /admin/dataSource/getDataList 并 $set 该字段 options；refreshStatFieldsPreview（L855-L882）在 !formId || !(configList || []).some(item => item.paramType === 'statistics') 时直接 return，否则 POST /admin/form/previewStatFields，按 res.data 的 fieldId 回填对应项的 answer / answerItems（覆盖 `callId`: expert__expertNoRule__c003__getDataList, expert__expertNoRule__c006__previewStatFields）；结果：两条接口均属 xhy-form 内部能力，本页不使用；本页只复用 formMixin 的区域工具方法，且 regionSizeMixin / getRegionListByCodeLimit 已被本页同名方法（L507-L552）覆盖 （证据：`src/components/xhyForm/formMixin.js#L96-L112`, `src/components/xhyForm/formMixin.js#L855-L882`, `src/views/expert/expertNoRule.vue#L507-L552`）

## 四、用户核心交互流

### 新增编号分段（打开「添加字段」弹窗）（`flow_add_rule`）
- **触发入口**：`添加分段` / `@click="clickAddRule"`（`src/views/expert/expertNoRule.vue#L8`）
- **前置条件**：顶部「添加分段」按钮无 v-if / :disabled 条件，列表为空时同样可点击
  1. 条件：无条件 → setRuleVis = true 打开弹窗，showOptionsList = false，并把 this.form 整体重置为默认值：id 为空字符串、type: 1、defaultValue / fragName / length / startValue / variable 均为空、optionValues: [] → 结果：弹窗标题因 form.id 为空显示「添加字段」；分段类型下拉因 :disabled="!!form.id" 为 false 而可编辑；长度区落在 form.type === 1 的只读分支（显示 form.defaultValue.length），默认值输入框显示，选项编号区因 showOptionsList 为 false 不渲染 （`src/views/expert/expertNoRule.vue#L277-L291`, `src/views/expert/expertNoRule.vue#L38-L48`, `src/views/expert/expertNoRule.vue#L64-L85`）

### 提交分段表单（新增或修改分段）（`flow_save_rule`）
- **触发入口**：`确定` / `@click="confirm()"`（`src/views/expert/expertNoRule.vue#L105`）
- **前置条件**：弹窗已打开（setRuleVis === true）；分段类型在新增态可选，编辑态被 :disabled="!!form.id" 禁用，因此编辑时 type 沿用原值
  1. 条件：仅在以下任一校验不成立时中断：!params.fragName；type === 1 && !params.defaultValue；type === 2 && !params.length；type === 2 && !positiveInteger(params.length)；type === 2 && !params.startValue；type === 2 && params.length < params.startValue.toString().length；type === 3 && !params.variable → 先按 form.type 组装 params（type === 1 附 defaultValue；type === 2 附 length 与 startValue；type === 3 附 variable，且 (isSelectField || isRegionField) && optionValues && optionValues.length > 0 时把 optionValues 映射为 [{id, value}]），命中任一校验则 $message.warning 对应文案后 return → 结果：依次提示「请输入分段名称」「请输入默认值」「请输入长度」「长度必须为正整数！」「请输入初始值」「递增片段的长度不能为空且需大于等于初始值！」「请选择变量字段」，不发起保存请求，弹窗保持打开 （`src/views/expert/expertNoRule.vue#L222-L258`）
  2. 条件：校验全部通过后 → let API = id ? updateMemberNoRule : addMemberNoRule;（有 form.id 时 params.id = id），随后 await API(params)：有 id 走 POST /admin/noRule/updateNoRule，无 id 走 POST /admin/noRule/addNoRule；res.errno !== 0 时 $message.warning(res.errmsg) 并中止，成功时 $message.success(res.errmsg)（`callId`: expert__expertNoRule__c008__addMemberNoRule, expert__expertNoRule__c009__updateMemberNoRule） → 结果：分段被新增或更新；失败时只弹后端 errmsg，不落库、不刷新列表 （`src/views/expert/expertNoRule.vue#L248-L249`, `src/views/expert/expertNoRule.vue#L260-L264`, `src/api/cert.js#L379-L387`）
  3. 条件：仅在保存成功（res.errno === 0）后 → await this.getList() 重新拉取 /admin/noRule/getNoRules 刷新列表，然后把 setRuleVis 置 false 关闭弹窗（`callId`: expert__expertNoRule__c007__getMemberNoRules） → 结果：列表按最新分段数据刷新（序号 / 类型 / 字段名称随之更新），弹窗关闭 （`src/views/expert/expertNoRule.vue#L266-L268`）

### 编辑已有分段（含变量分段的字段与选项编号回显）（`flow_edit_rule`）
- **触发入口**：`编辑` / `@click="editRule(scope.row)"`（`src/views/expert/expertNoRule.vue#L32`）
- **前置条件**：scope.row.id 存在，row.id 为空时 L293 直接 return，不发请求也不开弹窗；进入方法先把 showOptionsList 置 false；分段类型下拉在编辑态被 :disabled="!!form.id" 禁用
  1. 条件：仅在 row.type === 3（变量分段）时 → 先 await getNoRuleDetail({shId: this.$getShId(), id: row.id}) 拉取已保存的选项编号详情，res.errno !== 0 时 $message.warning(res.errmsg) 直接 return；成功后 this.form = Object.assign({}, row, res.data)（`callId`: expert__expertNoRule__c011__getNoRuleDetail） → 结果：表单回填分段名称、变量字段标识与已保存的 optionValues，随后按变量字段的 paramType / fieldProperty 决定选项编号来源 （`src/views/expert/expertNoRule.vue#L292-L301`）
  2. 条件：仅在 isSelectField（selectedField.paramType === 'select'）时；其下只有 fieldProperty === "applyJob" 会发 memberJobList，"branchId" 用 branchListMixin 本地数据，其余 select 字段用 selectedField.option → await memberJobList({shId: this.$getShId()}) 取职务列表作为选项编号来源，res.errno === 0 时映射为 [{id, label: jobName, value: ''}] 并 $set 到 form.optionValues；branchId 分支改用 branchListMixin 本地数据，其余分支用 selectedField.option；sourceOptions 为空且无已存 optionValues 时回落到 await this.handleVariableChange(row.variable)（`callId`: expert__expertNoRule__c012__memberJobList） → 结果：showOptionsList 置 true，选项编号区按职务 / 分支 / 自定义选项渲染，并把已保存的编号值合并回显 （`src/views/expert/expertNoRule.vue#L303-L349`）
  3. 条件：仅在 !isSelectField 且 selectedField.fieldProperty === 'memberRegionCode'（isRegionField）时 → showOptionsList = true，先 await this.handleRegionOptions(selectedField)：按 field.formParamLimit 的 regionSize（prov / city / dist，默认 dist）与 regionLimit 生成区域选项；随后把已保存的 optionValues（savedOptionValues）按 id 合并回显并 $set 到 form.optionValues → 结果：「选项编号」区按区域层级（省 / 市 / 区）展开编号输入框，已保存编号值回显；regionDataMixin 为空时 handleRegionOptions 会先 await getRegionListMixin()（Vuex 无缓存则 GET /admin/region/regionList） （`src/views/expert/expertNoRule.vue#L350-L364`）
  4. 条件：无条件（以上分支结束后执行） → setRuleVis = true 打开弹窗；row.type !== 3 时本方法先在 else 分支用默认对象（type: 1 等）与 row 合并赋给 this.form（L368-L379），row.type === 3 但既非 select 也非 memberRegionCode 字段时 showOptionsList 保持 false（L365-L367） → 结果：弹窗标题因 form.id 非空显示「修改字段」，分段类型下拉禁用，只可改分段名称、长度 / 初始值、变量字段与选项编号 （`src/views/expert/expertNoRule.vue#L380`, `src/views/expert/expertNoRule.vue#L38-L48`, `src/views/expert/expertNoRule.vue#L365-L379`）

### 删除编号分段（`flow_delete_rule`）
- **触发入口**：`删除` / `@click="delRule(scope.row.id)"`（`src/views/expert/expertNoRule.vue#L33`）
- **前置条件**：row.id 为空时 L271 直接 return，不发删除请求；源码未做二次确认弹窗，点击即调用删除接口
  1. 条件：无条件（id 非空） → await delMemberNoRule({id}) 发起 POST /admin/noRule/deleteNoRule，按 $message[res.errno === 0 ? 'success' : 'warning'](res.errmsg) 提示结果，随后 await this.getList() 重新拉取分段列表（`callId`: expert__expertNoRule__c010__delMemberNoRule, expert__expertNoRule__c007__getMemberNoRules） → 结果：删除结果以 message 提示并立即刷新列表；即使删除失败（errno !== 0）也会执行一次列表刷新 （`src/views/expert/expertNoRule.vue#L270-L276`）

### 切换分段类型（固定 / 递增 / 变量）（`flow_change_field_type`）
- **触发入口**：`分段类型下拉（请选择）` / `@change="changeFieldRule"`（`src/views/expert/expertNoRule.vue#L43-L48`）
- **前置条件**：仅新增态可切换：编辑态下拉被 :disabled="!!form.id" 禁用
  1. 条件：仅在 this.form.type === 3（切到「变量」）时 → await this.getCategoryFields() 重新 GET /admin/noRule/varFields（subjectId: 0）刷新 this.categoryFieldList，随后把 form.optionValues 置 []、form.variable 置 ''、showOptionsList 置 false（`callId`: expert__expertNoRule__c013__getVarFields） → 结果：「变量字段」表单项随 v-if="form.type === 3" 出现，其下拉为 permitList（年 / 月 / 日）+ 最新 categoryFieldList；选项编号区被隐藏，长度区显示「不限制长度」 （`src/views/expert/expertNoRule.vue#L383-L390`, `src/views/expert/expertNoRule.vue#L56-L62`, `src/views/expert/expertNoRule.vue#L82-L84`）
  2. 条件：仅在 this.form.type !== 3 时 → changeFieldRule 内不做任何处理，表单按新 type 切换字段区（type === 1 显示默认值，type === 2 显示长度、初始值与预览） → 结果：不发起任何请求；长度 / 默认值 / 初始值 / 预览区随 type 重新渲染，之前生成的 optionValues 保留在 form 中但不再展示 （`src/views/expert/expertNoRule.vue#L383-L390`, `src/views/expert/expertNoRule.vue#L74-L100`）

### 选择变量字段后生成「选项编号」配置项（`flow_variable_change`）
- **触发入口**：`请选择变量字段` / `@change="handleVariableChange"`（`src/views/expert/expertNoRule.vue#L56-L62`）
- **前置条件**：「变量字段」表单项仅在 v-if="form.type === 3" 时渲染，因此只在变量分段下可用；选中值非空且在 categoryFieldList 中按 id 命中，否则 L411-L413 直接 return
  1. 条件：仅在 selectedField.paramType === 'select' 且 selectedField.fieldProperty === "applyJob" 时 → showOptionsList = true，await memberJobList({shId: this.$getShId()}) 后用 res.data.list 生成 [{id, label: jobName, value: ''}] 并 this.$set(this.form, 'optionValues', optionsList)；errno 非 0 时 $message.warning(res.errmsg || '获取选项列表失败')（`callId`: expert__expertNoRule__c014__memberJobList） → 结果：「选项编号」区渲染出每个职务一行编号输入框（v-model 绑定 item.value，maxlength='20'） （`src/views/expert/expertNoRule.vue#L414-L440`, `src/views/expert/expertNoRule.vue#L64-L72`）
  2. 条件：仅在 selectedField.paramType !== 'select' 且 selectedField.fieldProperty === 'memberRegionCode' 时 → showOptionsList = true 并 await this.handleRegionOptions(selectedField)：this.regionDataMixin 为空时先 await this.getRegionListMixin() 取省市区树（Vuex 无缓存时 GET /admin/region/regionList），再按 field.formParamLimit 的 regionSize（prov / city / dist）与 regionLimit 逐级裁剪生成区域选项并 $set 到 form.optionValues（`callId`: expert__expertNoRule__c002__regionList） → 结果：「选项编号」区按所选区域层级（省 / 市 / 区）展开对应数量的编号输入框；regionLimit 存在时用 getRegionListByCodeLimit 递归过滤 （`src/views/expert/expertNoRule.vue#L454-L505`, `src/views/expert/expertNoRule.vue#L462-L505`）
  3. 条件：仅在 selectedField.paramType === 'select' 且 fieldProperty 命中 "branchId" 或走 default 分支时 → branchId → 用 [...(this.branchListMixin || []), {branchId: 0, branchName: this.chamberDisplayName}] 过滤 branchType !== 3 生成选项；default → 用 selectedField.option 映射 [{id, label: t, value: ''}]；结果 this.$set(this.form, 'optionValues', ...) → 结果：分支 / 自定义单选选项直接由前端数据生成，全程不发请求 （`src/views/expert/expertNoRule.vue#L418-L449`）
  4. 条件：仅在 selectedField 既非 paramType === 'select' 也非 fieldProperty === 'memberRegionCode' 时 → showOptionsList = false 且 this.$set(this.form, 'optionValues', []) → 结果：「选项编号」区不渲染，该变量分段只提交 variable （`src/views/expert/expertNoRule.vue#L457-L460`）

### 取消并关闭分段表单弹窗（`flow_cancel_dialog`）
- **触发入口**：`取消` / `@click="setRuleVis = false"`（`src/views/expert/expertNoRule.vue#L104`）
- **前置条件**：弹窗已打开
  1. 条件：无条件 → 直接把 setRuleVis 置 false 关闭弹窗，不调用保存接口，也不重置 this.form → 结果：弹窗关闭且未提交任何修改；表单内容保留到下次点击「添加分段」（整体重置）或「编辑」（重新赋值）时被覆盖 （`src/views/expert/expertNoRule.vue#L103-L106`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/expert/expertNoRule.vue#L9`）
- **前置条件**：无前置条件
  1. 条件：无条件 → 先 this.$closeTagView() 删除当前标签页视图（commit('SET_NEED_REFRESH', true) 并 dispatch('delVisitedViews')），再 this.$router.go(-1) 返回上一页 → 结果：回退到上一个路由并关闭当前标签页；本页 keepAlive 为 false，回退后再次进入会重新走 created 初始化链路 （`src/views/expert/expertNoRule.vue#L218-L221`, `src/common/index.js#L250-L260`）

### 拖拽调整分段顺序（`flow_drag_sort`）
- **触发入口**：`表格首列拖拽图标（DraggedSvg 的 .draggedSvg 句柄）` / `mounted 中 initDraggableUtil 绑定的 Sortable onEnd 回调`（`src/views/expert/expertNoRule.vue#L14-L16`, `src/views/expert/expertNoRule.vue#L197-L202`, `src/utils/sortOrder.js#L75-L77`）
- **前置条件**：mounted 时 initializeSortable 已执行且 .el-table__body-wrapper tbody 容器存在（否则 initDraggableUtil 返回 null，不可拖拽）；落位后 oldIndex !== newIndex 才发请求；enableThrottle 且 isThrottled 为真时提示「操作过于频繁，请过3秒再试」并回滚列表，不发请求；isThrottled 被两处共用——上一轮拖拽结束后的 3 秒节流，以及 onMove 自动滚动节流的 100ms 窗口
  1. 条件：仅在 oldIndex !== newIndex 时 → 以 {shId: context.$getShId(), id: 被拖行 id, sortOrder: 目标行 sortOrder} 调用 updateNoRuleSort，即 POST /admin/noRule/move → 结果：后端按新 sortOrder 移动该分段；请求期间列表已是拖拽后的本地顺序 （`src/views/expert/expertNoRule.vue#L13-L16`, `src/api/sortOrder.js#L66-L68`, `src/utils/sortOrder.js#L93-L104`）
  2. 条件：errno === 0 时走 callback（默认 context.getList）；errno !== 0 时回滚 → $message.success(res.errmsg) 后调用默认 callback context.getList() 重新拉取 /admin/noRule/getNoRules；失败时 $message.warning(res.errmsg) 并清空再回填 list 以恢复拖拽前顺序（`callId`: expert__expertNoRule__c007__getMemberNoRules） → 结果：列表按服务端最新 sortOrder 刷新（序号列随之重排）；失败时界面顺序回滚到拖拽前，不会出现本地与后端不一致 （`src/utils/sortOrder.js#L104-L117`, `src/views/expert/expertNoRule.vue#L203-L217`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `expert__expertNoRule__c001__getPhoneArea` | getAreaPhoneMixin | `GET /admin/region/allAreaMobileCode` | `1f61a3cfba57530c3601b3cafa30fc041f90e5729348bb61d6bfcbe49c2d67ed` | if (resData) return resData; | `src/common/mixins/requestDataMixins.js#L46` |
| `expert__expertNoRule__c002__regionList` | getRegionListMixin | `GET /admin/region/regionList` | `c5a9e598ea4806caf3c3079800e3f3aa12b79326d4ef7f052db3dd00c3519d39` | else of if (this.$store.state.regionList.length) | `src/common/mixins/requestDataMixins.js#L59` |
| `expert__expertNoRule__c003__getDataList` | <top_level> | `GET /admin/dataSource/getDataList` | `34e6edfdbbd4bfc05c9e0e5475a6138d21ff848b4cf7ea073fed7024bef8f763` | if (query !== '' \|\| (this.configList[index]?.formParamLimit.dataSourceType !== 1 && !this.configList[index]?.options.length)) | `src/components/xhyForm/formMixin.js#L98-L103` |
| `expert__expertNoRule__c004__classificationList` | getItemOptionListMixin | `GET /admin/classification/getList` | `965f01305ce57eca1eed12ea263c3adaeace41e3e5ee142ae1e3a17804b2c62b` | - | `src/components/xhyForm/formMixin.js#L152-L155` |
| `expert__expertNoRule__c005__branchList` | getItemOptionListMixin | `GET /admin/chamber_branch/list` | `cb8bc0be942ca2778eeab13919afbbb7f49570cfa3a9357f6b78c4f76893e866` | if (fieldProperty === 'committees') | `src/components/xhyForm/formMixin.js#L167` |
| `expert__expertNoRule__c006__previewStatFields` | refreshStatFieldsPreview | `POST /admin/form/previewStatFields` | `6196fb023caa5c2433056deaa567aa71fc76162c2ffd6d571ee3bd0279764e9a` | if (!formId \|\| !(configList \|\| []).some(item => item.paramType === 'statistics')) { return configList; } | `src/components/xhyForm/formMixin.js#L860-L867` |
| `expert__expertNoRule__c007__getMemberNoRules` | 初始化/加载 | `GET /admin/noRule/getNoRules` | `9916b007ef3bbdab23b75c0a422faf138423e455d3fccc29fdda51043852d7f4` | - | `src/views/expert/expertNoRule.vue#L204-L209` |
| `expert__expertNoRule__c008__addMemberNoRule` | 确定 | `POST /admin/noRule/addNoRule` | `94a181cc380f78a0e4103ebff1058f88df8cd0224a5401e71cba5bf7519a43b5` | else of if (id) ; if (type === 2 && params.length < params.startValue.toString().length) return this.$message.warning("递增片段的长度不能为空且需大于等于初始 ; if (type === 3 && !params.variable) return this.$messa... | `src/views/expert/expertNoRule.vue#L260` |
| `expert__expertNoRule__c009__updateMemberNoRule` | 确定 | `POST /admin/noRule/updateNoRule` | `9bb7de607af578700090948e0417f3f1145f4b77256c0f896f4dd290bf879de4` | if (id) ; if (type === 2 && params.length < params.startValue.toString().length) return this.$message.warning("递增片段的长度不能为空且需大于等于初始 ; if (type === 3 && !params.variable) return this.$messa... | `src/views/expert/expertNoRule.vue#L260` |
| `expert__expertNoRule__c010__delMemberNoRule` | 删除 | `POST /admin/noRule/deleteNoRule` | `f21653619a95dd3a45ccf95c4549248fd0ad3c629bd4766028239d521adecf30` | if (!id) return; | `src/views/expert/expertNoRule.vue#L272` |
| `expert__expertNoRule__c011__getNoRuleDetail` | 编辑 | `GET /admin/noRule/noRuleDetail` | `ed3bf77020b1dd10eeb682c038326fb7ffcb9b470a085ec5cbfc6da782458669` | if (!row.id) return; ; if (row.type === 3) | `src/views/expert/expertNoRule.vue#L298` |
| `expert__expertNoRule__c012__memberJobList` | 编辑 | `GET /admin/job/listV2` | `ec6caabed992e66bb1d1262d2d2cfcfac9c63ac7b7e62b9587eea1c42727e8c9` | else of if (selectedField.fieldProperty === "branchId") ; if (selectedField.fieldProperty === "applyJob") | `src/views/expert/expertNoRule.vue#L319` |
| `expert__expertNoRule__c013__getVarFields` | getCategoryFields | `GET /admin/noRule/varFields` | `6f27fda7eb12229fc6579e2685854e37bb0b94a9f48bb978965fc8f3df96a21d` | - | `src/views/expert/expertNoRule.vue#L394-L398` |
| `expert__expertNoRule__c014__memberJobList` | 请选择变量字段 | `GET /admin/job/listV2` | `ec6caabed992e66bb1d1262d2d2cfcfac9c63ac7b7e62b9587eea1c42727e8c9` | if (!selectedField) return; ; if (selectedField.paramType === 'select') | `src/views/expert/expertNoRule.vue#L429` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `expert__expertNoRule__c004__classificationList` | `data.list.map` | `list.map` | 是 | - | `src/components/xhyForm/formMixin.js#L156` |
| `expert__expertNoRule__c005__branchList` | `data.list` | `list` | 是 | - | `src/components/xhyForm/formMixin.js#L168` |
| `expert__expertNoRule__c007__getMemberNoRules` | `data.list` | `list` | 是 | - | `src/views/expert/expertNoRule.vue#L210` |
| `expert__expertNoRule__c012__memberJobList` | `data.list` | `list` | 是 | - | `src/views/expert/expertNoRule.vue#L321` |
| `expert__expertNoRule__c014__memberJobList` | `data.list` | `list` | 是 | - | `src/views/expert/expertNoRule.vue#L431` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__column__DraggedSvg`（`src/components/column/DraggedSvg.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/expert/expertNoRule.vue#L220`）

## 七、副作用与异常边界

- **[api_mutation]** `/admin/noRule/move`：拖拽表格行落位后调用 updateNoRuleSort 提交 {shId, id, sortOrder} 调整分段顺序，成功后回调 getList 刷新列表；带 3 秒节流与失败回滚。（`src/utils/sortOrder.js#L93-L117`, `src/api/sortOrder.js#L66-L68`）
- **[vuex_write]** `Vuex:regionList`：formMixin 的 created 首次执行 getRegionListMixin 且 Vuex regionList 为空时，把 /admin/region/regionList 返回值 commit('regionList', res.data)。（`src/common/mixins/requestDataMixins.js#L53-L67`, `src/components/xhyForm/formMixin.js#L40-L42`）
- **[shared_component_open]** `comp__components__column__DraggedSvg`：表格首列每行渲染拖拽句柄组件 DraggedSvg（根节点 class 含 .draggedSvg），与 initDraggableUtil 的 handle: '.draggedSvg' 对应，是排序交互的唯一入口。（`src/views/expert/expertNoRule.vue#L13-L16`, `src/components/column/DraggedSvg.vue#L2-L17`）
- **[route_navigation]** `$router.go(-1)（返回上一页）`：「返回」按钮先 $closeTagView() 关闭当前标签页再回退；outboundNavigations 记录的 go(-1) 正是由此按钮触发的真实交互。（`src/views/expert/expertNoRule.vue#L218-L221`, `src/common/index.js#L250-L260`）

- **边界/异常**：confirm() 前置校验失败：分段名称为空、type === 1 默认值为空、type === 2 长度为空 / 非正整数 / 初始值为空 / 长度小于初始值字符串长度、type === 3 未选变量字段 → 逐条 $message.warning 后 return，不发起 addMemberNoRule / updateMemberNoRule，弹窗保持打开且用户输入不丢失（`src/views/expert/expertNoRule.vue#L251-L258`）
- **边界/异常**：保存接口返回 res.errno !== 0 → $message.warning(res.errmsg) 并中止；列表刷新与 setRuleVis = false 都排在成功分支之后，故失败时既不刷新列表也不关闭弹窗（`src/views/expert/expertNoRule.vue#L260-L268`）
- **边界/异常**：editRule 收到的 row.id 为空 → 直接 return，不请求 /admin/noRule/noRuleDetail，也不打开弹窗（`src/views/expert/expertNoRule.vue#L292-L293`）
- **边界/异常**：getNoRuleDetail 返回 res.errno !== 0 → $message.warning(res.errmsg) 后直接 return；由于 setRuleVis = true 在方法末尾，弹窗不会被打开（`src/views/expert/expertNoRule.vue#L298-L300`, `src/views/expert/expertNoRule.vue#L380`）
- **边界/异常**：delRule 传入的 id 为空 → 直接 return，不调用 /admin/noRule/deleteNoRule，也不刷新列表（`src/views/expert/expertNoRule.vue#L270-L272`）
- **边界/异常**：getVarFields 返回 errno !== 0 或请求抛异常 → errno !== 0 时 $message.warning(res.errmsg || '获取分类字段失败')；异常时 console.error 并 $message.error('获取分类字段失败')；两种情况 categoryFieldList 均保持原值，变量下拉只剩内置年 / 月 / 日（`src/views/expert/expertNoRule.vue#L392-L408`）
- **边界/异常**：handleVariableChange 未收到 variable，或 categoryFieldList 中找不到该 id → 直接 return，不触发 memberJobList，showOptionsList 与 form.optionValues 均保持原值（`src/views/expert/expertNoRule.vue#L410-L413`）
- **边界/异常**：递增段预览时 showPreviewIncreNum 为假（startValue / length 为空、length 非正整数，或 length < startValue.toString().length） → 预览区显示「长度或初始值输入有误！」而不输出补零结果（`src/views/expert/expertNoRule.vue#L187-L190`, `src/views/expert/expertNoRule.vue#L97-L100`）
- **边界/异常**：isThrottled 为真时（上一次拖拽结束后 3 秒节流期内，或 onMove 自动滚动节流的 100ms 窗口尚未结束） → 提示「操作过于频繁，请过3秒再试」并把 list 清空后按原数据回填，不发 /admin/noRule/move 请求（`src/utils/sortOrder.js#L79-L91`, `src/utils/sortOrder.js#L119-L125`）
- **边界/异常**：initDraggableUtil 找不到 .el-table__body-wrapper tbody 容器 → console.error 后返回 null，表格无法拖拽排序，但列表数据展示与增删改不受影响（`src/utils/sortOrder.js#L39-L43`）
- **边界/异常**：接口在 axios 层 reject（网络异常 / 登录态失效等）而非返回 errno !== 0 的业务失败 → getList / confirm / delRule / editRule 等 await 链路未用 try/catch 包裹（仅 getCategoryFields 与 handleVariableChange 的 select 分支有 try/catch）：异常成为未捕获的 Promise rejection，await 之后的 $message 提示、getList 刷新、setRuleVis 关闭弹窗均不执行；首次加载 getList 失败时 list 保持空数组，刷新失败时保留旧列表（`src/views/expert/expertNoRule.vue#L180-L183`, `src/views/expert/expertNoRule.vue#L203-L217`, `src/views/expert/expertNoRule.vue#L222-L268`, `src/views/expert/expertNoRule.vue#L270-L301`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：formMixin 的表单增强能力（loadDataListMixin 数据源搜索 → /admin/dataSource/getDataList、getItemOptionListMixin 字段选项 → /admin/classification/getList 与 /admin/chamber_branch/list、internationalCode 字段 → getAreaPhoneMixin → /admin/region/allAreaMobileCode、refreshStatFieldsPreview → /admin/form/previewStatFields）随 mixin 合并进本页实例，但本页模板未渲染 xhy-form，运行时不会进入这些调用链；其触发时序与渲染细节不在本页入口切片范围内。（`src/views/expert/expertNoRule.vue#L1-L110`, `src/components/xhyForm/formMixin.js#L96-L112`）
- **[other]**（`refId=None`）：后端 11 条匹配路由的 allowlist / Token 逐路径归属未随 bundle 下发（仅提供 routeId 哈希），因此 backendAuthSummary 只声明观测到的两类鉴权级别，不逐条断言每条路径的鉴权归属。（`src/plugins/axios.js#L46-L76`, `src/permission.js#L158-L178`）
