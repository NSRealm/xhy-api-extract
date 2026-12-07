# `/guest/practitionerFormTabs` — 用户管理 > 从业字段

- **`pageId`**：`guest__practitionerFormTabs` · **菜单域**：`guest` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/guest/practitioner/practitionerFormTabs.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1688-L1695`

## 一、页面概览

「从业字段」页（/guest/practitionerFormTabs，菜单归属「用户管理 -> 从业字段」）是配置从业类型字段的表单容器：按 props.onlyPane 决定渲染「人员信息字段 / 机构信息字段」与「从业登记字段 / 机构年审字段」两个子 tab，子 tab 内挂载共享表单配置组件 xhy-form（showColumns 控制显示/可编辑/必填三列），人员侧右上角再按条件挂 search-rule-vis「从业人员对外查询设置」。首屏 created 先解析路由 query（formId / registrationFormId / id / typeName / practitionerType）算定 currentPractitionerType，在 showTypeSelect 为 true 时请求 /admin/practitionerType/typeList 取从业类型，再用 props.typeInfo、路由 query 或列表首项三条来源之一填充两个 formId。切换「切换从业类型」下拉时按 embedded 分流：独立页 replace 到 /redirect + 带参路径强制重挂载，内嵌时只替换当前路由 query；「规则」按钮 push 到 guest__registrationNoRule。左侧菜单显隐由后端菜单角色路径动态重算，路由无 meta.adminPerm，不影响地址栏直达。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「用户管理 -> 从业字段」进入 /guest/practitionerFormTabs，也可由已登录管理员直接访问该 URL；该路由未设 meta.hidden，菜单项是否出现由后端下发的菜单角色路径决定（见 menuVisibilityRules）。同一组件还被「字段管理」页（经 PractitionerTypeTabs 平铺 tab）以 embedded / onlyPane / typeInfo / showTypeSelect / practitionerType 五个 props 内嵌复用，此时类型由父级传入而不读路由 query。
- **URL 参数**：formId=人员信息字段所在表单 ID（const {formId, ...} = this.$route.query，赋给 practitionerFormId）；registrationFormId=从业登记字段所在表单 ID（赋给 registrationFormId）；id=从业类型 ID（赋给 this.id 与 selectedTypeId，同时作为 search-rule-vis 的 :subjectId 和「规则」跳转的 practitionerTypeId）；typeName=从业类型名称（v-if="typeName && !typeInfo" 时在标题区以蓝色文案展示）；practitionerType=从业类型（1 从业人员 / 2 从业机构），经 (practitionerType * 1) 转数字后作为 currentPractitionerType 的兜底来源

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/guest/practitionerFormTabs`） · 静态隐藏：`False`
- 静态路由表未声明 meta.hidden（meta 仅有 title: '从业字段'），运行时由 permission.js 第 42–44 行按后端返回的菜单角色路径重算 child.meta.hidden：checkPathExistence(role, route[i].path, path) 命中则该二级菜单 hidden 置 false（左侧菜单出现），后端未返回 /guest/practitionerFormTabs 时 hidden 置 true（左侧菜单不出现）
- 该路由未配置 meta.adminPerm，因此第 42 行的 adminPerm 分支（按 getCurrentAdminLevel() 裁剪）不生效，菜单显隐完全取决于后端菜单路径，且此计算只作用于左侧导航展示

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由 isWhiteList 为 false：permission.js 第 158 行 whiteList 未命中后，第 160–168 行校验 getShId() / getAdminId() / getAuthorization()，任一缺失即 next({path: '/login', query}) 跳转登录页，登录态齐备才放行
- 登录态齐备后动态路由全量 addRoutes 注册；permission.js 第 170–177 行只在 to.matched 中存在 meta.adminPerm 且 getCurrentAdminLevel() 低于该级别时 next({path: '/dashboard/home', replace: true})，本路由无 meta.adminPerm，故后端菜单路径只决定左侧导航显隐，不影响本页 URL 直达

### 2.3 页内控件门控（`uiElementGuards`）
- 标题区先走 v-if / v-else-if 两条互斥分支：v-if="typeName && !typeInfo" 显示蓝色类型名；v-else-if="!practitionerTypeList.length && !typeInfo" 显示居中占位「暂无从业类型数据」。el-tabs 是另一个独立的 v-if="typeInfo || practitionerTypeList.length"，与上面两条分支不互斥（类型名可与 tab 同时出现），该 v-if 不成立（即无 typeInfo 且类型列表为空）时页面上没有任何表单
- 子 tab 显隐由 showPane 决定：showPane(name) 返回 !this.onlyPane || this.onlyPane === name；「人员信息字段 / 机构信息字段」pane 为 v-if="showPane('practitioner')"，label 随 currentPractitionerType === 1 在「人员信息字段」与「机构信息字段」间切换；「从业登记字段 / 机构年审字段」pane 为 v-if="showPane('registration') && [1,2].includes(currentPractitionerType)"
- 人员侧 xhy-form 受 v-if="practitionerFormId" 控制、登记侧 xhy-form 受 v-if="registrationFormId" 控制，:key 分别为 `practitioner-${selectedTypeId}` 与 `registration-${selectedTypeId}`，切换从业类型即整表单重建；两个「切换从业类型」下拉均再套 v-if="showTypeSelect"
- search-rule-vis 仅在 currentPractitionerType === 1 && onlyPane !== 'practitioner' 时渲染（从业机构侧与内嵌「个人字段」场景不显示），传 :show-link="false"；因为该 v-if 已要求 currentPractitionerType === 1，其 :title 三元实际只会取「从业人员对外查询设置」，else 分支「从业机构对外查询设置」是死分支；「规则」按钮位于登记侧 xhy-form 的 registrationNo 插槽（el-button type="text"，@click.stop）
- 只渲染单个子 tab 时隐藏内层 tab 头：:class="{ 'hide-tab-header': !multiPane }"，multiPane 在 onlyPane 非空时返回 false，否则返回 [1, 2].includes(currentPractitionerType)
- 表单列配置：人员侧 :showColumns="['onShow', 'editable', 'required']"、:requiredDisabledFields="['username']"、:editableDisabledFields 在 currentPractitionerType === 2 时为 ['companyName'] 否则 []；登记侧 :subject-type="40"、:showColumns="['editable', 'required']"、:requiredDisabledFields="['registrationNo']"

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：1 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 1 个调用点关联 1 条 xhy-api 后端接口契约（GET /admin/practitionerType/typeList），受 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 的 Bearer Token 校验保护；全局 Axios 封装自动注入 shId / branchId 并计算 MD5 sign 与 signTimeStamp 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 从 this.$route.query 解构 {formId, registrationFormId, id, typeName, practitionerType}，并按 this.currentPractitionerType = this.practitionerType || (practitionerType * 1) || 1 确定当前从业类型（props 优先、其次 query 转数字、最后兜底 1）；data 中 activeTab 已按 this.onlyPane || 'practitioner' 初始化，保证内层 el-tabs 的选中项指向真实存在的 pane。；结果：得到 currentPractitionerType（决定两个子 tab 的 label、subjectType 取值与登记 pane 的 [1,2] 判断），以及后续分支要用的 query 值。 （证据：`src/views/guest/practitioner/practitionerFormTabs.vue#L154`, `src/views/guest/practitioner/practitionerFormTabs.vue#L165-L169`）
2. **[created]** 条件：仅在 this.showTypeSelect 为 true 时（props 默认 true；被外层平铺 tab 复用时父级传 false 则整步跳过） → await this.getPractitionerTypeList()：GET /admin/practitionerType/typeList，参数 shId: this.$getShId()、subjectType = this.currentPractitionerType === 1 ? 1 : 2；res.errno !== 0 时 this.$message.warning(res.errmsg) 并 return，异常由 try/catch 捕获后 console.error('获取从业类型列表失败:', error) 并 this.$message.error('获取从业类型列表失败')。（覆盖 `callId`: guest__practitionerFormTabs__c001__practitionerTypeList）；结果：this.practitionerTypeList = res?.data || []，供两个「切换从业类型」下拉的 el-option 选项与 initFirstPractitionerType 兜底使用；接口失败时列表保持空数组。 （证据：`src/views/guest/practitioner/practitionerFormTabs.vue#L171-L174`, `src/views/guest/practitioner/practitionerFormTabs.vue#L226-L244`）
3. **[created]** 条件：无条件（在类型列表请求 await 完成后按顺序分支） → 三条互斥来源依次判断：若 this.typeInfo 存在则 applyType(this.typeInfo) 后立即 return（不读路由 query、不兜底首个类型）；否则若 (formId || registrationFormId || id || typeName) 任一为真则把 query 值写入 practitionerFormId / registrationFormId / this.id / this.typeName 并令 selectedTypeId = id；否则调用 initFirstPractitionerType()，在 practitionerTypeList.length > 0 时 applyType(列表首项)。；结果：确定 practitionerFormId / registrationFormId / selectedTypeId，两个 xhy-form 的 v-if 与 :key 随之生效；三者皆空时两个表单都不渲染，页面只剩标题或「暂无从业类型数据」占位。 （证据：`src/views/guest/practitioner/practitionerFormTabs.vue#L176-L191`, `src/views/guest/practitioner/practitionerFormTabs.vue#L259-L274`）

## 四、用户核心交互流

### 切换从业类型（人员侧 / 登记侧两个下拉共用 changePractitionerType）（`flow_switch_practitioner_type`）
- **触发入口**：`「切换从业类型」下拉（placeholder 为「切换从业类型」）` / `@change="changePractitionerType"`（`src/views/guest/practitioner/practitionerFormTabs.vue#L28-L43`, `src/views/guest/practitioner/practitionerFormTabs.vue#L62-L77`）
- **前置条件**：下拉可见条件为 v-if="showTypeSelect"（内嵌平铺 tab 场景父级传 false 时不渲染，类型改由 props.typeInfo 决定）；selectedTypeId 非空且能在 practitionerTypeList 中按 item.id 找到对应项，否则方法内 return
  1. 条件：无条件（selectedTypeId 变化触发 changePractitionerType 后） → changePractitionerType 先 if(!this.selectedTypeId) return、再用 this.practitionerTypeList.find(item => item.id === this.selectedTypeId) 定位类型（找不到也 return），随后 applyType(selectedType) 把 formId / registrationFormId / id / typeName 与 selectedTypeId 一并写入 data。 → 结果：两个 xhy-form 的 :key 由 `practitioner-${selectedTypeId}` / `registration-${selectedTypeId}` 变化而重建，按新 formId 重新拉取字段配置（xhy-form 内部 25 个接口不在本页切片内）。 （`src/views/guest/practitioner/practitionerFormTabs.vue#L276-L283`, `src/views/guest/practitioner/practitionerFormTabs.vue#L11-L24`, `src/views/guest/practitioner/practitionerFormTabs.vue#L58-L59`）
  2. 条件：仅在 routeQuery.formId || routeQuery.registrationFormId || routeQuery.id || routeQuery.typeName 成立且 this.embedded 为 false（独立路由页）时 → 按 selectedType 拼 newQuery（id / typeName / formId / registrationFormId / practitionerType），再用 encodeURIComponent 拼 queryString 得 newPath = `/guest/practitionerFormTabs?${queryString}`，执行 this.$router.replace({path: '/redirect' + newPath})。 → 结果：经前端 /redirect 中转强制重挂载本页，地址栏换为带新 query 的 /guest/practitionerFormTabs，表单按新 query 重新初始化（等价的「刷新本页」语义）。 （`src/views/guest/practitioner/practitionerFormTabs.vue#L286-L317`）
  3. 条件：仅在 routeQuery 含上述任一路由参数且 this.embedded 为 true（被「字段管理」页内嵌复用）时 → 执行 this.$router.replace({path: this.$route.path, query: {...routeQuery, ...newQuery}}) 后立即 return，只替换当前路由 query，不跳回独立的 /guest/practitionerFormTabs 页。 → 结果：URL query 更新但组件不重挂载（数据已由第 1 步 applyType 直接更新、:key 变化即可重建表单），用户不会被踢出「字段管理」页。 （`src/views/guest/practitioner/practitionerFormTabs.vue#L296-L307`）

### 打开登记编号规则配置（`flow_open_registration_no_rule`）
- **触发入口**：`「规则」` / `@click.stop="registrationNoRule"（登记侧 xhy-form 的 registrationNo 插槽）`（`src/views/guest/practitioner/practitionerFormTabs.vue#L81-L83`）
- **前置条件**：仅在「从业登记字段 / 机构年审字段」pane 渲染（v-if="showPane('registration') && [1,2].includes(currentPractitionerType)"）且登记侧 xhy-form 已挂载（v-if="registrationFormId"）时该按钮可见
  1. 条件：无条件 → registrationNoRule：this.$router.push({path: '/guest/registrationNoRule', query: {practitionerTypeId: this.id}}) 跳转登记编号规则页。 → 结果：离开本页进入 guest__registrationNoRule，目标页用 query 的 practitionerTypeId（即当前从业类型 ID）定位要配置的编号规则。 （`src/views/guest/practitioner/practitionerFormTabs.vue#L320-L327`, `src/views/guest/practitioner/practitionerFormTabs.vue#L82`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `guest__practitionerFormTabs__c001__practitionerTypeList` | getPractitionerTypeList | `GET /admin/practitionerType/typeList` | `8218eb4b2af1f66d47e2fe8afbc53aebfae55487a8cd164c4e2d577693595244` | - | `src/views/guest/practitioner/practitionerFormTabs.vue#L233` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__xhyForm`（`src/components/xhyForm/xhyForm.vue`，确定性：`conditional`）
  - `comp__components__vis__searchRuleVis`（`src/components/vis/searchRuleVis.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `replace` → `this.$route.path`（参数：id, typeName, formId, registrationFormId, practitionerType，`src/views/guest/practitioner/practitionerFormTabs.vue#L299-L305`）
  - `replace` → `'/redirect' + newPath`（参数：无，`src/views/guest/practitioner/practitionerFormTabs.vue#L314-L316`）
  - `push` → `guest__registrationNoRule`（参数：practitionerTypeId，`src/views/guest/practitioner/practitionerFormTabs.vue#L321-L326`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyForm__xhyForm`：两个子 tab 各挂一个 xhy-form：人员侧（:form-id="practitionerFormId"、:subject-type 由 38/39 派生、:addfieldType 为 ['user']/['company']、showFieldLayout showFieldId）承担人员/机构字段的显隐、可编辑、必填配置；登记侧（:form-id="registrationFormId"、:subject-type="40"、requiredDisabledFields 含 registrationNo）承担登记/年审字段配置。（`src/views/guest/practitioner/practitionerFormTabs.vue#L11-L54`, `src/views/guest/practitioner/practitionerFormTabs.vue#L58-L84`）
- **[shared_component_open]** `comp__components__vis__searchRuleVis`：人员侧表单右上角按 currentPractitionerType === 1 && onlyPane !== 'practitioner' 条件挂载 search-rule-vis（标题「从业人员对外查询设置」，:show-link="false"，:subjectId="id"）配置从业人员对外查询字段；该组件内部逻辑未在入口切片展开。（`src/views/guest/practitioner/practitionerFormTabs.vue#L45-L51`）
- **[route_navigation]** `/redirect`：独立页切换从业类型时 replace 到 '/redirect' + '/guest/practitionerFormTabs?…'，借前端 redirect 占位路由强制重挂载本页以应用新的 query。（`src/views/guest/practitioner/practitionerFormTabs.vue#L309-L316`）

- **边界/异常**：showTypeSelect 为 true 但 /admin/practitionerType/typeList 返回空数组，且无 props.typeInfo → practitionerTypeList.length 为 0 使 el-tabs 的 v-if="typeInfo || practitionerTypeList.length" 不成立，两个 xhy-form 均不渲染；此时若路由 query 未带 typeName，标题区显示居中灰字「暂无从业类型数据」，若带 typeName 则显示蓝色类型名（占位不出现）。（`src/views/guest/practitioner/practitionerFormTabs.vue#L5-L12`, `src/views/guest/practitioner/practitionerFormTabs.vue#L239`）
- **边界/异常**：类型列表接口 res.errno !== 0 或请求抛异常 → errno !== 0 时 this.$message.warning(res.errmsg) 并 return，practitionerTypeList 维持空数组；异常时 catch 中 console.error('获取从业类型列表失败:', error) 并 this.$message.error('获取从业类型列表失败')。两种情况下列表均为空、任何 xhy-form 都不渲染（路由 query 无 typeName 时显示「暂无从业类型数据」占位，带 typeName 时只显示类型名）。（`src/views/guest/practitioner/practitionerFormTabs.vue#L234-L243`）
- **边界/异常**：父级内嵌传入 showTypeSelect=false 且未传 typeInfo、路由 query 也没有 formId / registrationFormId / id / typeName → created 跳过类型列表请求，两个下拉因 v-if="showTypeSelect" 不渲染，initFirstPractitionerType 因列表为空而无效，practitionerFormId / registrationFormId 保持空串，两个 xhy-form 均不渲染。（`src/views/guest/practitioner/practitionerFormTabs.vue#L171-L174`, `src/views/guest/practitioner/practitionerFormTabs.vue#L28`, `src/views/guest/practitioner/practitionerFormTabs.vue#L189-L191`）
- **边界/异常**：既无 props.typeInfo 也无路由 query，但类型列表非空 → initFirstPractitionerType 直接 applyType(this.practitionerTypeList[0]) 兜底首个类型；此路径不回写 URL（未调用 changePractitionerType），地址栏仍无 query。（`src/views/guest/practitioner/practitionerFormTabs.vue#L270-L274`, `src/views/guest/practitioner/practitionerFormTabs.vue#L189-L191`）
- **边界/异常**：currentPractitionerType 不是 1 也不是 2（例如路由 query 传 practitionerType=3） → 「从业登记字段 / 机构年审字段」pane 的 [1,2].includes(currentPractitionerType) 判断不成立，登记 tab 不渲染；同时 subjectType 计算走 else 分支返回 39，addfieldType 返回 ['company']，人员侧表单按「机构」语义渲染。（`src/views/guest/practitioner/practitionerFormTabs.vue#L57`, `src/views/guest/practitioner/practitionerFormTabs.vue#L199-L218`, `src/views/guest/practitioner/practitionerFormTabs.vue#L169`）
- **边界/异常**：changePractitionerType 触发时 selectedTypeId 为空，或该 id 在 practitionerTypeList 中找不到对应项 → 方法在 if(!this.selectedTypeId) return 或 if(!selectedType) return 处提前退出，四个表单字段与路由都不变化。（`src/views/guest/practitioner/practitionerFormTabs.vue#L276-L280`）
- **边界/异常**：切换从业类型时当前路由 query 不含 formId / registrationFormId / id / typeName 任一键（内嵌复用场景，或独立页直接访问且地址栏无 query 时同样如此） → applyType 更新本地数据后，因 routeQuery 四键全空而不进入任何跳转分支，既不 replace /redirect 也不改 query，仅表单 :key 变化触发重建。（`src/views/guest/practitioner/practitionerFormTabs.vue#L286-L317`）
- **边界/异常**：onlyPane 有值（只渲染单个子 tab）被外层复用时 → activeTab 初始化为该 onlyPane（避免 el-tabs 选中不存在的 pane 导致内容空白），multiPane 返回 false 使内层 tab 头通过 hide-tab-header 隐藏，界面只出现对应单个子 tab 的内容。（`src/views/guest/practitioner/practitionerFormTabs.vue#L154`, `src/views/guest/practitioner/practitionerFormTabs.vue#L199-L204`, `src/views/guest/practitioner/practitionerFormTabs.vue#L332-L338`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：页面核心的字段增删改、排序、显隐/必填配置全部封装在共享组件 xhy-form（25 个内部接口，含 getDataList、previewStatFields、openDefaultPages、getDataSourceOptions 等）内，且同一表单会被 :key 变化重建，其内部初始化顺序与请求未在入口切片展开；search-rule-vis 的「对外查询设置」弹窗交互亦属组件内部实现。（`src/views/guest/practitioner/practitionerFormTabs.vue#L11-L54`, `src/views/guest/practitioner/practitionerFormTabs.vue#L58-L84`）
- **[runtime_dependent]**（`refId=None`）：两个表单 ID（practitionerFormId / registrationFormId）在运行期由三条来源之一传入：路由 query、props.typeInfo、或类型列表首项（initFirstPractitionerType 的 applyType），字段结构随各协会表单配置变化；「规则」按钮传出的 practitionerTypeId 取 this.id，跳转目标页 guest__registrationNoRule 的实际判据需结合目标页契约确认。（`src/views/guest/practitioner/practitionerFormTabs.vue#L165-L191`, `src/views/guest/practitioner/practitionerFormTabs.vue#L270-L274`, `src/views/guest/practitioner/practitionerFormTabs.vue#L320-L327`）
