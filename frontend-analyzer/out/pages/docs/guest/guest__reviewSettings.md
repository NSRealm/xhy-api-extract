# `/guest/reviewSettings` — 用户管理 > 评价指标设置

- **`pageId`**：`guest__reviewSettings` · **菜单域**：`guest` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/guest/practitioner/reviewSettings.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1679-L1686`

## 一、页面概览

「评价指标设置」页（/guest/reviewSettings）位于「用户管理 -> 评价指标设置」，用于给每个从业类型绑定评价指标表单并维护评分等级区间（最小值/最大值/等级名称）。页面在左侧菜单中的显隐由 permission.js 用后端返回的 res.path 与本地路由 path 比对后重算 meta.hidden 决定，但不限制已登录用户通过 URL 直达，也没有 meta.adminPerm 级别限制。初始化先调 /admin/practitionerType/typeList 拉取从业类型列表，再用首项 evaluationFormId 挂载共享表单组件 xhy-form；顶部插槽提供「基础分」展示、从业类型切换与「评分等级」弹窗，弹窗内新增/编辑评分等级时做名称非空、分值为整数、最小值不大于最大值、区间不重合四道前置校验，通过后调用 /admin/practitioner/saveLevel 保存；弹窗打开、保存成功后与删除后都会重新调用 /admin/practitioner/levelList 刷新列表，删除本身走 /admin/practitioner/deleteLevel（先 $confirm 二次确认）。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「用户管理 -> 评价指标设置」进入 /guest/reviewSettings（路由在 asyncRouterMap 中声明，见 src/router/index.js 第 1679–1686 行）；已登录用户也可在地址栏直接输入该路径访问。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/guest/reviewSettings`） · 静态隐藏：`False`
- 该路由 meta 只声明了 title: '评价指标设置'，既没有 staticHidden 静态隐藏标记，也没有配置 meta.adminPerm，未命中 permission.js 中的任何硬编码隐藏名单
- 左侧菜单显隐由 permission.js 第 42–44 行在动态路由生成阶段按后端数据重算：child.meta.adminPerm 为空时执行 !checkPathExistence(role, route[i].path, path)，后端返回的 res.path 命中 /guest/reviewSettings 时 child.meta.hidden 为 false（菜单显示），未返回时置为 true（菜单隐藏）；该计算只作用于左侧导航

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- permission.js 第 135 行的 whiteList 仅包含 /printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList 五个路径，本路由不在其中；第 158 行对白名单直接 next()，第 160–168 行在缺少 shId/adminId/Authorization 时统一重定向到 /login
- 登录后 loadChamberRoutes 通过 router.addRoutes 把 asyncRouterMap 全量注册（第 117 行），beforeEach 第 170–177 行只按登录态与 to.matched[].meta.adminPerm 拦截 URL 直达；本路由没有 meta.adminPerm，因此不存在管理员级别直达限制，后端菜单路径只影响左侧菜单显隐
- permission.js 第 11 行的 productNot 为空数组，proRouter（第 14–28 行）没有可切割的路由，productId 分支不会对本路由做物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 主体共享表单 xhy-form 仅在 practitionerFormId 非空时渲染（v-if="practitionerFormId"，:form-id="practitionerFormId"）；顶部插槽 topRightSlot 内的「基础分」「评分等级」按钮与类型下拉随该 v-if 一起显隐
- 类型下拉 el-select 的选项来自 practiTypeList（v-for item，:label="item.typeName"、:value="item.id"），选中值绑定 practitionerTypeId，@change="changePType"
- 评分等级弹窗的展示行（v-if="item.id !== levelObj.id"）里最小值/最大值两个 el-input 固定为 :disabled="true"，只读；只有 v-else 的编辑行与 v-if="levelObj.isAdd" 的新增行的分值输入框可编辑
- 编辑/删除按钮受 v-if="item.id !== levelObj.id" 约束：正在编辑的那一行不显示按钮，改为可编辑输入框加「确定」「取消」
- 新增行 v-if="levelObj.isAdd" 显示时，底部整宽「+」按钮（v-else，plain，icon="el-icon-plus"）随之隐藏

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 4 条 xhy-api 后端接口契约，均经 Spring Security AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装在发包前自动注入 shId / branchId 公共参数并附加 MD5 签名与 X-CONSOLE-VERSION 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 钩子先 await this.getTypeList()：以 {shId: this.$getShId(), subjectType: this.subjectType}（subjectType 初值 1，源码注释 1 从业 / 2 机构）GET /admin/practitionerType/typeList；errno !== 0 时提示 res.errmsg 并 return，成功则 practiTypeList = res?.data || []。await 返回后再判断 practiTypeList.length > 0：成立则 practitionerTypeId = practiTypeList[0].id、practitionerFormId = practiTypeList[0].evaluationFormId、basePoint = practiTypeList.find(item => item.id === this.practitionerTypeId)?.basePoint || 0；不成立则提示「暂无从业类型，请先添加从业类型」并 return。（覆盖 `callId`: guest__reviewSettings__c001__practitionerTypeList）；结果：顶部插槽出现该协会的从业类型下拉选项、首页默认类型的基础分，并因 practitionerFormId 有值而挂载共享表单组件 xhy-form，渲染该类型对应的评价指标字段配置界面。 （证据：`src/views/guest/practitioner/reviewSettings.vue#L99-L108`, `src/views/guest/practitioner/reviewSettings.vue#L119-L129`, `src/views/guest/practitioner/reviewSettings.vue#L4`）

## 四、用户核心交互流

### 切换从业类型并重建指标表单（`flow_switch_practitioner_type`）
- **触发入口**：`请选择类型（从业类型下拉）` / `@change="changePType"`（`src/views/guest/practitioner/reviewSettings.vue#L12-L14`）
- **前置条件**：practitionerFormId 非空（顶部插槽随 xhy-form 的 v-if="practitionerFormId" 一起渲染）；practiTypeList 中能找到 item.id === practitionerTypeId 的项
  1. 条件：无条件 → changePType() 用 this.practiTypeList.find(item => item.id === this.practitionerTypeId) 定位所选类型，basePoint = item?.basePoint || 0；随后把 practitionerFormId 置为空字符串先卸载 xhy-form，并在 this.$nextTick 回调里重新赋值为 item.evaluationFormId。 → 结果：xhy-form 以新从业类型的 evaluationFormId 重建，重新加载该类型的指标字段配置；顶部「基础分」同步刷新为新类型的 basePoint。 （`src/views/guest/practitioner/reviewSettings.vue#L110-L117`, `src/views/guest/practitioner/reviewSettings.vue#L4`）

### 打开评分等级弹窗（`flow_open_level_list`）
- **触发入口**：`评分等级` / `@click="openLevel()"`（`src/views/guest/practitioner/reviewSettings.vue#L9`）
- **前置条件**：practitionerFormId 非空（按钮位于 xhy-form 的 topRightSlot 内）
  1. 条件：无条件 → openLevel() 以 {shId: this.$getShId()} GET /admin/practitioner/levelList 拉取当前协会的评分等级列表；errno !== 0 时提示 res.errmsg 并 return，成功则 levelList = res.data || [] 并置 levelVis = true 打开「评分等级」弹窗（el-dialog，width 800px，:close-on-click-modal="false"）。（`callId`: guest__reviewSettings__c002__getEvaluationLevelList） → 结果：弹窗按 levelList 逐行渲染等级名称与只读分值区间；列表为空时弹窗内只剩底部「+」新增按钮。 （`src/views/guest/practitioner/reviewSettings.vue#L131-L136`, `src/views/guest/practitioner/reviewSettings.vue#L21-L23`）

### 新增评分等级（`flow_add_level`）
- **触发入口**：`「+」新增等级按钮` / `@click="addLevel()"`（`src/views/guest/practitioner/reviewSettings.vue#L64`）
- **前置条件**：「评分等级」弹窗已打开；levelObj.isAdd 为假（新增行未展开）时该「+」按钮才由 v-else 渲染
  1. 条件：无条件 → addLevel() 把 levelObj 置为 {levelName: '', maxPoint: 0, minPoint: 0, isAdd: true}；模板中 v-if="levelObj.isAdd" 的新增行随之出现（等级名称输入框 + 最小值/最大值 number 输入框 + 「确定」「取消」），底部整宽「+」按钮因 v-else 隐藏。 → 结果：评分等级弹窗底部展开一条空白新增行，等待录入等级名称与分值区间。 （`src/views/guest/practitioner/reviewSettings.vue#L179-L186`, `src/views/guest/practitioner/reviewSettings.vue#L51-L64`）
  2. 条件：仅在 conFirmLevel 的四项前置校验全部通过时 → 点新增行「确定」触发 conFirmLevel()：levelObj.levelName 为空提示「等级名称不能为空」；!Number.isInteger(Number(minPoint)) || !Number.isInteger(Number(maxPoint)) 提示「分值必须为整数」；Number(minPoint) > Number(maxPoint) 提示「最小值不能大于最大值」；再遍历 levelList，命中 (item.id !== levelObj.id) && (item.maxPoint > levelObj.minPoint) && (item.minPoint < levelObj.maxPoint) 时提示「该区间与${item.levelName}重合！」。全部通过后以 {shId, levelName, maxPoint: Number(...), minPoint: Number(...)} POST /admin/practitioner/saveLevel（levelObj.id 为空，不带 id）。（`callId`: guest__reviewSettings__c004__saveLevel） → 结果：按 res.errno 用 $message.success / $message.warning 提示 res.errmsg；errno === 0 时把 levelObj 清空并 await this.openLevel() 重新拉取等级列表刷新弹窗。 （`src/views/guest/practitioner/reviewSettings.vue#L154-L177`, `src/views/guest/practitioner/reviewSettings.vue#L60`）

### 编辑已有评分等级（`flow_edit_level`）
- **触发入口**：`编辑` / `@click="updateLevel(item)"`（`src/views/guest/practitioner/reviewSettings.vue#L33`）
- **前置条件**：该行满足 v-if="item.id !== levelObj.id"（当前没有在编辑这一行）
  1. 条件：无条件 → updateLevel(item) 执行 this.levelObj = Object.assign({}, item)（浅拷贝，断开与原数组项的引用）；该行因 item.id === levelObj.id 切换到 v-else 分支，渲染可编辑的等级名称与最小值/最大值输入框，以及「确定」「取消」。 → 结果：被编辑行由只读展示态变为可编辑态，其余行仍保持 :disabled="true" 的只读分值。 （`src/views/guest/practitioner/reviewSettings.vue#L150-L152`, `src/views/guest/practitioner/reviewSettings.vue#L24-L49`）
  2. 条件：仅在 conFirmLevel 的四项前置校验全部通过时 → 点该行「确定」再次进入 conFirmLevel()，同样的四项校验通过后因 levelObj.id 非空，params 追加 id，POST /admin/practitioner/saveLevel 覆盖更新该评分等级。（`callId`: guest__reviewSettings__c004__saveLevel） → 结果：按 res.errno 提示 res.errmsg；errno === 0 时 levelObj 清空、该行回到只读态，并 await this.openLevel() 重新拉取列表。 （`src/views/guest/practitioner/reviewSettings.vue#L164-L177`, `src/views/guest/practitioner/reviewSettings.vue#L46`）

### 删除评分等级（`flow_delete_level`）
- **触发入口**：`删除` / `@click="delLevel(item.id)"`（`src/views/guest/practitioner/reviewSettings.vue#L34`）
- **前置条件**：该行满足 v-if="item.id !== levelObj.id"（未处于编辑态）；传入的 item.id 非空（delLevel 首行 if(!id) return）
  1. 条件：仅在 id 非空时（if(!id) return 通过） → delLevel(id) 先 await this.$confirm('此操作将删除该等级, 是否继续?', '提示', {confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'}) 二次确认；确认后 POST /admin/practitioner/deleteLevel（shId: this.$getShId(), id），紧接着 await this.openLevel() 重新 GET /admin/practitioner/levelList 刷新弹窗列表，最后用 this.$message[res.errno === 0 ? 'success' : 'warning'](res.errmsg) 提示。（`callId`: guest__reviewSettings__c003__delLevel, guest__reviewSettings__c002__getEvaluationLevelList） → 结果：等级删除后弹窗保持打开并立即刷新为新列表（不重新点「评分等级」）。 （`src/views/guest/practitioner/reviewSettings.vue#L138-L148`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `guest__reviewSettings__c001__practitionerTypeList` | getTypeList | `GET /admin/practitionerType/typeList` | `8218eb4b2af1f66d47e2fe8afbc53aebfae55487a8cd164c4e2d577693595244` | - | `src/views/guest/practitioner/reviewSettings.vue#L125` |
| `guest__reviewSettings__c002__getEvaluationLevelList` | 评分等级 | `GET /admin/practitioner/levelList` | `740a5f188f2d4b9aa631e409ab7ee9cab5a3807fec2ecf761947a1594c62c7e7` | - | `src/views/guest/practitioner/reviewSettings.vue#L132` |
| `guest__reviewSettings__c003__delLevel` | 删除 | `POST /admin/practitioner/deleteLevel` | `65febdc2c623759bdb3c643f286413321edbda5c368b3528033f389e7fc99dab` | if(!id) return; | `src/views/guest/practitioner/reviewSettings.vue#L145` |
| `guest__reviewSettings__c004__saveLevel` | 确定 | `POST /admin/practitioner/saveLevel` | `1b23a171c5d6e1b0822bae0b40d71feda7ef073f6bbed061291902883f78198e` | if(Number(levelObj.minPoint) > Number(levelObj.maxPoint)) return this.$message.warning('最小值不能大于最大值'); | `src/views/guest/practitioner/reviewSettings.vue#L171` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__xhyForm`（`src/components/xhyForm/xhyForm.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyForm__xhyForm`：页面主体挂载共享表单配置组件 xhy-form（:form-id="practitionerFormId"），承担该从业类型评价指标字段的增删改、排序与显隐配置（组件内部接口调用未在本页入口切片展开），顶部插槽 topRightSlot 再注入基础分、评分等级与类型切换。（`src/views/guest/practitioner/reviewSettings.vue#L4-L18`）
- **[api_mutation]** `/admin/practitioner/saveLevel`：评分等级的新增与编辑共用 conFirmLevel() 的 saveLevel 写入（带 levelObj.id 为更新、不带为新增），成功后重新拉取等级列表。（`src/views/guest/practitioner/reviewSettings.vue#L164-L177`）
- **[api_mutation]** `/admin/practitioner/deleteLevel`：删除评分等级：$confirm 二次确认后按 id 删除，并立刻重新拉取 /admin/practitioner/levelList。（`src/views/guest/practitioner/reviewSettings.vue#L138-L148`）

- **边界/异常**：/admin/practitionerType/typeList 返回 errno !== 0 或 data 为空数组 → getTypeList 提示 res.errmsg 并结束，practiTypeList 保持空数组；created 中 practiTypeList.length > 0 不成立，提示「暂无从业类型，请先添加从业类型」，practitionerFormId 仍为空串，xhy-form 因 v-if="practitionerFormId" 不渲染，页面只剩外层 div。（`src/views/guest/practitioner/reviewSettings.vue#L126-L128`, `src/views/guest/practitioner/reviewSettings.vue#L101-L107`, `src/views/guest/practitioner/reviewSettings.vue#L4`）
- **边界/异常**：在新增行或编辑行点击「取消」（模板内联表达式 levelObj = {}） → levelObj 被直接置为空对象，levelObj.isAdd 与 levelObj.id 同时失效，新增行消失、编辑行回到只读展示态；不发任何请求，已录入但未保存的等级名称与分值被丢弃。（`src/views/guest/practitioner/reviewSettings.vue#L47`, `src/views/guest/practitioner/reviewSettings.vue#L61`）
- **边界/异常**：删除二次确认弹窗被用户点「取消」 → el-dialog 的 $confirm Promise 走 reject，delLevel 内 await 之后的 deleteLevel 请求、openLevel 刷新与结果提示都不会执行（该 await 无 catch 兜底）。（`src/views/guest/practitioner/reviewSettings.vue#L140-L146`）
- **边界/异常**：等级名称或分值不合法（levelName 为空；或 minPoint/maxPoint 为小数、非数字字符串等经 Number() 转换后不是整数的值） → conFirmLevel 先判 levelName，为空则提示「等级名称不能为空」并 return；否则再判 !Number.isInteger(Number(minPoint)) || !Number.isInteger(Number(maxPoint))，命中提示「分值必须为整数」并 return——两处都是立即 return，单次调用只会命中其中一个分支，都不会调用 saveLevel。注意分值输入被清空时 v-model.number 保留空字符串，Number('') 得 0 且是整数，不会被「分值必须为整数」拦下，会以 0 参与「最小值不能大于最大值」与区间重合判断，未被后续校验拦下时即以 0 提交 saveLevel。（`src/views/guest/practitioner/reviewSettings.vue#L156-L157`）
- **边界/异常**：切换从业类型时 practiTypeList 中找不到 item.id === practitionerTypeId 的项 → changePType 中 basePoint 因可选链 item?.basePoint 退化为 0，但 $nextTick 回调里直接访问 item.evaluationFormId 会抛 TypeError，practitionerFormId 停在空串、xhy-form 保持卸载状态。（`src/views/guest/practitioner/reviewSettings.vue#L110-L116`）
- **边界/异常**：录入的分值区间与已有等级重叠（item.maxPoint > levelObj.minPoint 且 item.minPoint < levelObj.maxPoint，且 item.id !== levelObj.id） → 循环中命中即提示「该区间与${item.levelName}重合！」并 return，不调用 saveLevel；新增等级时 levelObj.id 为空，因此与其他所有等级都做重合判定。（`src/views/guest/practitioner/reviewSettings.vue#L159-L163`）
- **边界/异常**：任一接口在 HTTP/网络层失败（非 2xx、超时等：axios 拦截器统一提示或走登录过期清理，http 封装的 Promise 最终仍 reject） → 本页 4 个接口都用 http.get/http.post/http.json（未用 http.resFn），业务 errno 由各方法自行判断；请求层 reject 时各 async 方法内的 await 直接抛出且无 try/catch——created 的 await this.getTypeList() 中断后续默认类型设置（practitionerFormId 保持空串、xhy-form 不挂载），conFirmLevel 的 await saveLevel 不执行结果提示、levelObj 清空与 openLevel 刷新（输入保留），delLevel 的 await delLevel 不执行 openLevel 与结果提示，openLevel 的加载失败也不会打开弹窗；这些 rejection 均未被页面捕获。（`src/views/guest/practitioner/reviewSettings.vue#L99-L108`, `src/views/guest/practitioner/reviewSettings.vue#L131-L148`, `src/views/guest/practitioner/reviewSettings.vue#L171-L176`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：xhy-form 的字段渲染、保存、排序与分页交互（该组件内部共 25 个接口调用点，即 apiCallCount=25，并非实际发起 25 次请求；含 getDataList、openDefaultPages、getDataSourceOptions 等）未在本页入口切片内展开；本页只负责把从业类型的 evaluationFormId 作为 :form-id 传入并让其重建。（`src/views/guest/practitioner/reviewSettings.vue#L4-L18`, `src/views/guest/practitioner/reviewSettings.vue#L70-L77`）
- **[runtime_dependent]**（`refId=None`）：顶部「基础分」直接取从业类型返回项的 basePoint 字段（|| 0 兜底），与评分等级区间的换算/计分规则在后端，前端切片中没有相关计算逻辑；subjectType 固定为 1（从业），机构评价（subjectType=2）在本页没有入口。（`src/views/guest/practitioner/reviewSettings.vue#L104`, `src/views/guest/practitioner/reviewSettings.vue#L112`, `src/views/guest/practitioner/reviewSettings.vue#L81`）
