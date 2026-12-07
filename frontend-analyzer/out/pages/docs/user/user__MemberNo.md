# `/user/MemberNo` — 会员管理 > 会员编号

- **`pageId`**：`user__MemberNo` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/member/MemberNo/MemberNo.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`, `FE-CACHE-01`
- **源码证据**：`src/router/index.js#L1108-L1115`

## 一、页面概览

「会员编号」页（/user/MemberNo）位于「会员管理 -> 会员编号」，用于配置协会会员编号生成规则（个人单位统一编号或分开编号），并按分段维护固定、递增、变量、递增-会员职级、编号标签固定/递增六类编号片段及拖拽排序。页面在左侧菜单中的显隐由后端 res.path 匹配决定，但已登录用户可直接通过 URL 访问且无 adminPerm 限制。页面初始化拉取全局配置、变量字段、规则分段列表、编号标签及省市区字典，交互覆盖切换统一/分开编号模式、分段增删改与拖拽排序，并支持跳转至编号标签管理页（user__MemberNoTag）。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「会员管理 -> 会员编号」进入 /user/MemberNo，也可由已登录用户直接通过 URL 访问。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/MemberNo`） · 静态隐藏：`False`
- 路由未设置静态隐藏（staticHidden: false）
- 左侧菜单显隐由后端 res.path 匹配 /user/MemberNo 计算 meta.hidden 决定（仅影响左侧菜单展示，不影响路由注册）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 免登录白名单内，进入前须通过登录态校验，未登录时重定向至 /login
- 登录后动态路由全量注册，beforeEach 不按 res.path 拦截 URL 直达，且本路由无 meta.adminPerm 级别限制、无 proRouter 物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 「编号规则」下拉中，「通用规则」(2) 在 !sharedMemberNoRule 时禁用，「个人会员规则」(3) 与「单位会员规则」(4) 在 sharedMemberNoRule 为真时禁用
- 添加/修改分段弹窗中，「分段类型」下拉在编辑态（!!form.id）禁用
- 弹窗内表单项按 form.type 动态显隐：type=1（固定）显示默认值并自动推导长度；type=2（递增）显示初始值与长度；type=3（变量）显示变量字段且仅在 showOptionsList 为真时显示「选项编号」映射；type=4（递增-会员职级）与 type=6（编号标签递增）显示各项基础值/最大值及长度；type=5（编号标签固定）显示各标签默认值且不限制长度

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：16 · 观测鉴权级别：`allowlist`, `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 19 处前端调用点全部命中后端契约（对应 16 条去重后端路由，属`xhy-api` 服务），鉴权级别为混合模式（`allowlist`、`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`），既有需校验 Bearer Token 身份的受保护路由，也包含免登录放行/认证忽略路由。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件（仅当 Vuex state.regionList 为空时发起网络请求，否则直接深拷贝 Vuex 缓存） → 混入的 formMixin 在 created 阶段自动调用 getRegionListMixin 请求 /admin/region/regionList 加载省市区字典至 regionDataMixin，供后续会员区域变量字段解析选项使用。（覆盖 `callId`: user__MemberNo__c002__regionList）；结果：填充 regionDataMixin 并回填 Vuex state.regionList 缓存。 （证据：`src/views/member/MemberNo/MemberNo.vue#L191`, `src/components/xhyForm/formMixin.js#L40-L42`, `src/common/mixins/requestDataMixins.js#L53-L67`）
2. **[created]** 条件：无条件 → 依次执行初始化序列：先调用 getSetting 请求 /admin/chamberConfig/globalConfig 获取 sharedMemberNoRule（若为 false 则将 memberNoRuleType 切为 3=个人会员规则）；再调用 getCategoryFields 请求 /admin/noRule/varFields 获取变量字段列表；随后调用 getList 请求 /admin/noRule/getNoRules 拉取当前规则下的分段列表并匹配变量名称；最后调用 getMemberNoTagList 请求 /admin/classification/getList（type=11）拉取编号标签列表。（覆盖 `callId`: user__MemberNo__c007__globalConfig, user__MemberNo__c016__getVarFields, user__MemberNo__c008__getMemberNoRules, user__MemberNo__c018__classificationList）；结果：完成编号模式、规则分段表格（含 DraggedSvg 拖拽手柄列）、可用变量字段与编号标签数据的首屏渲染。 （证据：`src/views/member/MemberNo/MemberNo.vue#L30-L35`, `src/views/member/MemberNo/MemberNo.vue#L261-L266`, `src/views/member/MemberNo/MemberNo.vue#L278-L302`, `src/views/member/MemberNo/MemberNo.vue#L572-L588`, `src/views/member/MemberNo/MemberNo.vue#L697-L702`）
3. **[mounted]** 条件：无条件 → 调用 initializeSortable，通过 initDraggableUtil 绑定表格拖拽排序能力并传入排序保存接口 updateNoRuleSort。；结果：表格支持按 DraggedSvg 拖拽调整编号分段顺序并回调后端持久化排序。 （证据：`src/views/member/MemberNo/MemberNo.vue#L267-L276`）
4. **[mixin_hook]** 条件：仅在运行期调用本地混入 requestDataMixins 与 formMixin 的对应辅助方法且未命中缓存/满足字段条件时（MemberNo.vue 入口代码未直接触发以下混入接口） → 由 requestDataMixins 与 formMixin 混入提供按需能力：getAreaPhoneMixin（/admin/region/allAreaMobileCode，被 formMixin 调用）、loadDataListMixin（/admin/dataSource/getDataList）、getItemOptionListMixin（/admin/classification/getList、/admin/chamber_branch/list）及 refreshStatFieldsPreview（/admin/form/previewStatFields）。（覆盖 `callId`: user__MemberNo__c001__getPhoneArea, user__MemberNo__c003__getDataList, user__MemberNo__c004__classificationList, user__MemberNo__c005__branchList, user__MemberNo__c006__previewStatFields）；结果：在触发相关混入方法时按需拉取字典、数据源选项或统计字段预览结果。 （证据：`src/views/member/MemberNo/MemberNo.vue#L191`, `src/common/mixins/requestDataMixins.js#L27-L86`, `src/components/xhyForm/formMixin.js#L96-L170`, `src/components/xhyForm/formMixin.js#L855-L882`）

## 四、用户核心交互流

### 切换个人单位统一编号/分开编号模式（`flow_switch_shared_rule_mode`）
- **触发入口**：`会员编号规则下拉（个人单位统一编号 / 个人单位分开编号）` / `@change="handleChangeRuleType"`（`src/views/member/MemberNo/MemberNo.vue#L7-L12`）
- **前置条件**：须通过 this.$confirm 二次确认弹窗「您确定要修改会员编号采用的规则吗」
  1. 条件：用户点击二次确认「确定」时 → 调用 /admin/chamberConfig/updateGlobalConfig 更新全局 sharedMemberNoRule 配置，弹出接口消息并根据新模式切换 memberNoRuleType（统一为 2，分开为 3）；若用户取消弹窗则在 catch 中还原 sharedMemberNoRule。（`callId`: user__MemberNo__c009__updateGlobalConfig） → 结果：保存全局编号模式配置并切换当前规则类型。 （`src/views/member/MemberNo/MemberNo.vue#L313-L324`）
  2. 条件：无论确认保存或取消还原之后 → 调用 getList() 重新请求 /admin/noRule/getNoRules 刷新表格数据。（`callId`: user__MemberNo__c008__getMemberNoRules） → 结果：表格刷新展示当前 memberNoRuleType 对应的编号分段列表。 （`src/views/member/MemberNo/MemberNo.vue#L325`, `src/views/member/MemberNo/MemberNo.vue#L284-L302`）

### 切换编号规则类型（通用/个人/单位）（`flow_change_rule_tab`）
- **触发入口**：`编号规则下拉（通用规则 / 个人会员规则 / 单位会员规则）` / `@change="changeRule"`（`src/views/member/MemberNo/MemberNo.vue#L16-L20`）
- **前置条件**：目标选项未被当前 sharedMemberNoRule 状态禁用
  1. 条件：无条件 → 调用 changeRule() -> getList() 请求 /admin/noRule/getNoRules 拉取对应 noRuleType 的分段列表。（`callId`: user__MemberNo__c008__getMemberNoRules） → 结果：表格切换为所选规则类型的编号分段配置。 （`src/views/member/MemberNo/MemberNo.vue#L328-L330`, `src/views/member/MemberNo/MemberNo.vue#L284-L302`）

### 添加编号分段并配置分段类型与变量选项（`flow_add_rule_and_configure_type`）
- **触发入口**：`添加分段 / 分段类型下拉 / 变量字段下拉` / `@click="clickAddRule" / @change="changeFieldRule" / @change="handleVariableChange"`（`src/views/member/MemberNo/MemberNo.vue#L26`, `src/views/member/MemberNo/MemberNo.vue#L65-L70`, `src/views/member/MemberNo/MemberNo.vue#L90-L93`）
  1. 条件：用户点击「添加分段」时 → 打开弹窗（setRuleVis=true），重置 form 为默认固定类型（type=1）且隐藏选项映射区（showOptionsList=false）。 → 结果：弹出「添加字段」对话框。 （`src/views/member/MemberNo/MemberNo.vue#L59-L60`, `src/views/member/MemberNo/MemberNo.vue#L410-L425`）
  2. 条件：当用户在弹窗切换分段类型（changeFieldRule）且新类型为 4（递增-会员职级）时 → 调用 getNoJobLevelRoleList 请求 /admin/noRule/getNoJobLevelRoleList 获取会员职级模板，并为每项初始化 startValue=0、maxValue=0。（`callId`: user__MemberNo__c019__getNoJobLevelRoleList） → 结果：渲染各会员职级的基础值/最大值输入行。 （`src/views/member/MemberNo/MemberNo.vue#L543-L544`, `src/views/member/MemberNo/MemberNo.vue#L705-L713`）
  3. 条件：当用户在弹窗切换分段类型为 5/6（编号标签固定/递增）或 3（变量）时 → type=5/6 时从已缓存的 memberNoTagList 映射初始化 noJobLevelConfigList；type=3 时重新调用 getCategoryFields 请求 /admin/noRule/varFields 并清空已选变量与选项列表。（`callId`: user__MemberNo__c016__getVarFields） → 结果：展示对应类型的配置表单项。 （`src/views/member/MemberNo/MemberNo.vue#L545-L569`, `src/views/member/MemberNo/MemberNo.vue#L572-L588`）
  4. 条件：当 form.type === 3 且用户选择变量字段（handleVariableChange）时 → 若所选字段 paramType === 'select' 则显示选项编号区：branchId 取分会列表，applyJob 请求 /admin/job/listV2 获取职务选项，其余取字段自带 option；若 fieldProperty === 'memberRegionCode' 则调用 handleRegionOptions（必要时经 getRegionListMixin 拉取 /admin/region/regionList 并按 regionSize/regionLimit 裁剪省市区）；其余非选择类字段隐藏选项列表。（`callId`: user__MemberNo__c017__memberJobList, user__MemberNo__c002__regionList） → 结果：动态生成并渲染该变量字段的 optionValues 选项编号映射输入框。 （`src/views/member/MemberNo/MemberNo.vue#L590-L695`）

### 编辑已有编号分段并回显详情与选项编号（`flow_edit_rule`）
- **触发入口**：`编辑` / `@click="editRule(scope.row)"`（`src/views/member/MemberNo/MemberNo.vue#L53`）
- **前置条件**：表格行存在有效 row.id
  1. 条件：仅当 row.type 属于 [4, 5, 6]（职级递增/编号标签类）时 → 调用 /admin/noRule/noRuleDetail 获取分段详情，type=4 直接使用返回 noJobLevelConfigList，type=5/6 将 memberNoTagList 与已保存配置按 tagId 合并补全默认值后写入 form。（`callId`: user__MemberNo__c013__getNoRuleDetail） → 结果：打开「修改字段」弹窗并回显各职级或各编号标签的已保存配置。 （`src/views/member/MemberNo/MemberNo.vue#L426-L452`, `src/views/member/MemberNo/MemberNo.vue#L540`）
  2. 条件：仅当 row.type === 3（变量分段）时 → 调用 /admin/noRule/noRuleDetail 获取变量分段详情，并根据所选变量字段类型还原选项映射：select 类型中 applyJob 字段额外请求 /admin/job/listV2，branchId 使用分会列表，其他取字段 option，再与已保存 optionValues 合并；memberRegionCode 类型经 handleRegionOptions（必要时调用 /admin/region/regionList）生成区域选项并合并已保存值；若无源数据与已保存值则兜底调用 handleVariableChange。（`callId`: user__MemberNo__c014__getNoRuleDetail, user__MemberNo__c015__memberJobList, user__MemberNo__c002__regionList） → 结果：打开「修改字段」弹窗并完整回显变量字段及其选项编号映射（分段类型下拉禁用）。 （`src/views/member/MemberNo/MemberNo.vue#L453-L540`）
  3. 条件：当 row.type 为 1（固定）或 2（递增）时 → 直接浅拷贝表格行数据到 form 并打开「修改字段」弹窗。 → 结果：打开弹窗回显固定或递增分段配置。 （`src/views/member/MemberNo/MemberNo.vue#L537-L540`）

### 校验并保存新增或修改的编号分段（`flow_save_rule`）
- **触发入口**：`确定` / `@click="confirm()"`（`src/views/member/MemberNo/MemberNo.vue#L171`）
- **前置条件**：分段名称必填；type=1 需填默认值；type=2 需填正整数长度、初始值且长度不小于初始值位数；type=3 需选变量字段；type=4/6 需填正整数长度且每项起始值/最大值均为非负整数且起始值<=最大值
  1. 条件：全部前端校验通过时 → 按 form.type 组装请求参数，依据 form.id 是否存在动态选择 updateMemberNoRule 或 addMemberNoRule 提交保存；保存成功后调用 getList 刷新 /admin/noRule/getNoRules 并关闭弹窗。（`callId`: user__MemberNo__c008__getMemberNoRules, user__MemberNo__c010__addMemberNoRule, user__MemberNo__c011__updateMemberNoRule） → 结果：errno===0 时弹出成功提示、刷新分段列表并关闭弹窗；errno!==0 时弹出 warning 错误提示。 （`src/views/member/MemberNo/MemberNo.vue#L332-L402`）

### 删除编号分段（`flow_delete_rule`）
- **触发入口**：`删除` / `@click="delRule(scope.row.id)"`（`src/views/member/MemberNo/MemberNo.vue#L54`）
- **前置条件**：目标行 id 存在
  1. 条件：仅当 id 非空时 → 直接调用 /admin/noRule/deleteNoRule 删除该编号分段（无前置 confirm 弹窗），提示接口结果后调用 getList 刷新 /admin/noRule/getNoRules。（`callId`: user__MemberNo__c012__delMemberNoRule, user__MemberNo__c008__getMemberNoRules） → 结果：删除对应分段并重新加载当前规则的分段列表。 （`src/views/member/MemberNo/MemberNo.vue#L403-L409`）

### 跳转编号标签管理页或返回上级（`flow_navigate_tag_and_back`）
- **触发入口**：`编号标签 / 返回` / `@click="goToTag()" / @click="returnBack"`（`src/views/member/MemberNo/MemberNo.vue#L25`, `src/views/member/MemberNo/MemberNo.vue#L27`）
  1. 条件：用户点击「编号标签」时 → 调用 this.$router.push 跳转至 /user/MemberNoTag（user__MemberNoTag）。 → 结果：进入会员编号标签管理页面。 （`src/views/member/MemberNo/MemberNo.vue#L308-L312`）
  2. 条件：用户点击「返回」时 → 调用 returnBack() 关闭当前标签页并执行 this.$router.go(-1)。 → 结果：返回上一页面。 （`src/views/member/MemberNo/MemberNo.vue#L304-L307`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__MemberNo__c001__getPhoneArea` | getAreaPhoneMixin | `GET /admin/region/allAreaMobileCode` | `1f61a3cfba57530c3601b3cafa30fc041f90e5729348bb61d6bfcbe49c2d67ed` | if (resData) return resData; | `src/common/mixins/requestDataMixins.js#L46` |
| `user__MemberNo__c002__regionList` | getRegionListMixin | `GET /admin/region/regionList` | `c5a9e598ea4806caf3c3079800e3f3aa12b79326d4ef7f052db3dd00c3519d39` | else of if (this.$store.state.regionList.length) | `src/common/mixins/requestDataMixins.js#L59` |
| `user__MemberNo__c003__getDataList` | <top_level> | `GET /admin/dataSource/getDataList` | `34e6edfdbbd4bfc05c9e0e5475a6138d21ff848b4cf7ea073fed7024bef8f763` | if (query !== '' \|\| (this.configList[index]?.formParamLimit.dataSourceType !== 1 && !this.configList[index]?.options.length)) | `src/components/xhyForm/formMixin.js#L98-L103` |
| `user__MemberNo__c004__classificationList` | getItemOptionListMixin | `GET /admin/classification/getList` | `965f01305ce57eca1eed12ea263c3adaeace41e3e5ee142ae1e3a17804b2c62b` | - | `src/components/xhyForm/formMixin.js#L152-L155` |
| `user__MemberNo__c005__branchList` | getItemOptionListMixin | `GET /admin/chamber_branch/list` | `cb8bc0be942ca2778eeab13919afbbb7f49570cfa3a9357f6b78c4f76893e866` | if (fieldProperty === 'committees') | `src/components/xhyForm/formMixin.js#L167` |
| `user__MemberNo__c006__previewStatFields` | refreshStatFieldsPreview | `POST /admin/form/previewStatFields` | `6196fb023caa5c2433056deaa567aa71fc76162c2ffd6d571ee3bd0279764e9a` | if (!formId \|\| !(configList \|\| []).some(item => item.paramType === 'statistics')) { return configList; } | `src/components/xhyForm/formMixin.js#L860-L867` |
| `user__MemberNo__c007__globalConfig` | getSetting | `GET /admin/chamberConfig/globalConfig` | `c74ce41a7914b00ea3ed122f9cda336b7918befc211c639d58d2204ac9f20fd0` | - | `src/views/member/MemberNo/MemberNo.vue#L279` |
| `user__MemberNo__c008__getMemberNoRules` | 初始化/加载 | `GET /admin/noRule/getNoRules` | `9916b007ef3bbdab23b75c0a422faf138423e455d3fccc29fdda51043852d7f4` | - | `src/views/member/MemberNo/MemberNo.vue#L286-L291` |
| `user__MemberNo__c009__updateGlobalConfig` | 请选择规则 | `POST /admin/chamberConfig/updateGlobalConfig` | `e179183d22b6b71103fe6c34f6cdcebdca1bdf2afa25d3a8a77bbc16e80658d1` | - | `src/views/member/MemberNo/MemberNo.vue#L316-L319` |
| `user__MemberNo__c010__addMemberNoRule` | 确定 | `POST /admin/noRule/addNoRule` | `94a181cc380f78a0e4103ebff1058f88df8cd0224a5401e71cba5bf7519a43b5` | else of if (id) ; if ([4,6].includes(type) && !params.length) return this.$message.warning("请输入长度"); ; if ([4,6].includes(type) && !positiveInteger(params.length)) return this.$message.warning("长... | `src/views/member/MemberNo/MemberNo.vue#L397` |
| `user__MemberNo__c011__updateMemberNoRule` | 确定 | `POST /admin/noRule/updateNoRule` | `9bb7de607af578700090948e0417f3f1145f4b77256c0f896f4dd290bf879de4` | if (id) ; if ([4,6].includes(type) && !params.length) return this.$message.warning("请输入长度"); ; if ([4,6].includes(type) && !positiveInteger(params.length)) return this.$message.warning("长... | `src/views/member/MemberNo/MemberNo.vue#L397` |
| `user__MemberNo__c012__delMemberNoRule` | 删除 | `POST /admin/noRule/deleteNoRule` | `f21653619a95dd3a45ccf95c4549248fd0ad3c629bd4766028239d521adecf30` | if (!id) return; | `src/views/member/MemberNo/MemberNo.vue#L405` |
| `user__MemberNo__c013__getNoRuleDetail` | 编辑 | `GET /admin/noRule/noRuleDetail` | `ed3bf77020b1dd10eeb682c038326fb7ffcb9b470a085ec5cbfc6da782458669` | if(!row.id) return; ; if ([4, 5, 6].includes(row.type)) | `src/views/member/MemberNo/MemberNo.vue#L431` |
| `user__MemberNo__c014__getNoRuleDetail` | 编辑 | `GET /admin/noRule/noRuleDetail` | `ed3bf77020b1dd10eeb682c038326fb7ffcb9b470a085ec5cbfc6da782458669` | else of if ([4, 5, 6].includes(row.type)) ; if (row.type === 3) | `src/views/member/MemberNo/MemberNo.vue#L455` |
| `user__MemberNo__c015__memberJobList` | 编辑 | `GET /admin/job/listV2` | `ec6caabed992e66bb1d1262d2d2cfcfac9c63ac7b7e62b9587eea1c42727e8c9` | else of if (selectedField.fieldProperty === "branchId") ; if (selectedField.fieldProperty === "applyJob") | `src/views/member/MemberNo/MemberNo.vue#L479` |
| `user__MemberNo__c016__getVarFields` | getCategoryFields | `GET /admin/noRule/varFields` | `6f27fda7eb12229fc6579e2685854e37bb0b94a9f48bb978965fc8f3df96a21d` | - | `src/views/member/MemberNo/MemberNo.vue#L574-L578` |
| `user__MemberNo__c017__memberJobList` | 请选择变量字段 | `GET /admin/job/listV2` | `ec6caabed992e66bb1d1262d2d2cfcfac9c63ac7b7e62b9587eea1c42727e8c9` | if (!selectedField) return; ; if (selectedField.paramType === 'select') | `src/views/member/MemberNo/MemberNo.vue#L610` |
| `user__MemberNo__c018__classificationList` | getMemberNoTagList | `GET /admin/classification/getList` | `965f01305ce57eca1eed12ea263c3adaeace41e3e5ee142ae1e3a17804b2c62b` | - | `src/views/member/MemberNo/MemberNo.vue#L698` |
| `user__MemberNo__c019__getNoJobLevelRoleList` | getNoJobLevelRoleList | `GET /admin/noRule/getNoJobLevelRoleList` | `e68912d3b348dbb665e6347da75a3e5238c00c27749537e712267a0f4bdb7fa3` | - | `src/views/member/MemberNo/MemberNo.vue#L706` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `user__MemberNo__c004__classificationList` | `data.list.map` | `list.map` | 是 | - | `src/components/xhyForm/formMixin.js#L156` |
| `user__MemberNo__c005__branchList` | `data.list` | `list` | 是 | - | `src/components/xhyForm/formMixin.js#L168` |
| `user__MemberNo__c007__globalConfig` | `data.sharedMemberNoRule` | `sharedMemberNoRule` | 是 | - | `src/views/member/MemberNo/MemberNo.vue#L280` |
| `user__MemberNo__c008__getMemberNoRules` | `data.list` | `list` | 是 | - | `src/views/member/MemberNo/MemberNo.vue#L294` |
| `user__MemberNo__c015__memberJobList` | `data.list` | `list` | 是 | - | `src/views/member/MemberNo/MemberNo.vue#L481` |
| `user__MemberNo__c017__memberJobList` | `data.list` | `list` | 是 | - | `src/views/member/MemberNo/MemberNo.vue#L612` |
| `user__MemberNo__c018__classificationList` | `data.list` | `list` | 是 | - | `src/views/member/MemberNo/MemberNo.vue#L701` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__column__DraggedSvg`（`src/components/column/DraggedSvg.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/member/MemberNo/MemberNo.vue#L306`）
  - `push` → `user__MemberNoTag`（参数：无，`src/views/member/MemberNo/MemberNo.vue#L309-L311`）

## 七、副作用与异常边界

- **[api_mutation]** `/admin/chamberConfig/updateGlobalConfig`：修改协会全局配置 sharedMemberNoRule（个人单位统一编号/分开编号）。（`src/views/member/MemberNo/MemberNo.vue#L316-L319`）
- **[api_mutation]** `/admin/noRule/deleteNoRule`：删除指定的会员编号分段规则。（`src/views/member/MemberNo/MemberNo.vue#L405`）
- **[api_mutation]** `src/api/cert.js#addMemberNoRule / updateMemberNoRule`：新增或修改会员编号分段规则配置（经动态变量 API 调用）。（`src/views/member/MemberNo/MemberNo.vue#L381`, `src/views/member/MemberNo/MemberNo.vue#L397`）
- **[api_mutation]** `src/api/sortOrder.js#updateNoRuleSort`：表格拖拽排序后由 initDraggableUtil 回调保存分段顺序。（`src/views/member/MemberNo/MemberNo.vue#L272-L275`）
- **[route_navigation]** `user__MemberNoTag (/user/MemberNoTag)`：点击「编号标签」按钮跳转至会员编号标签配置页。（`src/views/member/MemberNo/MemberNo.vue#L309-L311`）
- **[shared_component_open]** `comp__components__column__DraggedSvg`：表格首列渲染拖拽图标组件 DraggedSvg 配合 initDraggableUtil 实现行拖拽排序。（`src/views/member/MemberNo/MemberNo.vue#L33`, `src/views/member/MemberNo/MemberNo.vue#L271-L276`）

- **边界/异常**：切换「个人单位统一/分开编号」时用户取消二次确认弹窗 → catch 分支将 sharedMemberNoRule 取反还原至原值，但仍会执行一次 getList() 刷新列表。（`src/views/member/MemberNo/MemberNo.vue#L322-L325`）
- **边界/异常**：保存分段时表单校验失败（如递增段长度小于初始值位数、职级/标签递增段起始值大于最大值或非非负整数） → 立即弹出对应的 warning 提示并阻断提交，不发起后端请求。（`src/views/member/MemberNo/MemberNo.vue#L366-L373`, `src/views/member/MemberNo/MemberNo.vue#L385-L396`）
- **边界/异常**：编辑变量分段（type=3）或职级/标签分段（type=4/5/6）时 /admin/noRule/noRuleDetail 返回 errno !== 0 → 弹出 res.errmsg warning 提示并提前 return，不打开编辑弹窗。（`src/views/member/MemberNo/MemberNo.vue#L431-L432`, `src/views/member/MemberNo/MemberNo.vue#L455-L456`）
- **边界/异常**：点击表格行「删除」按钮 → delRule 未设置二次确认弹窗，直接请求 /admin/noRule/deleteNoRule 删除对应分段。（`src/views/member/MemberNo/MemberNo.vue#L403-L409`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：拖拽排序通过 initDraggableUtil 回调 updateNoRuleSort，该回调未单独生成静态 apiCalls[].callId，其具体 URL 与错误回滚细节位于对应 API 模块及 sortOrder 工具中。（`src/views/member/MemberNo/MemberNo.vue#L272-L275`, `src/views/member/MemberNo/MemberNo.vue#L381`, `src/views/member/MemberNo/MemberNo.vue#L397`）
