# `/process/document/config` — 流程管理 > 发文模板

- **`pageId`**：`process__document__config` · **菜单域**：`process` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/process/document/docConfig.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3989-L3997`

## 一、页面概览

「发文模板」页（/process/document/config，路由名 documentConfig）位于「流程管理 -> 发文模板」，用于协会自维护公文模板：模板名称、红头文字、落款机关、文号前缀/后缀、补零位数与爱签印章，并提供模板的新增、编辑、删除。左侧菜单显隐由 permission.js 依据后端 res.path 在运行时重算，但该重算只决定左侧是否出现，不改变路由注册与地址栏直达。首屏 created 调 GET /admin/document/template/list 拉列表；打开新增/编辑弹窗时再调 GET /admin/document/seal/list 拉印章下拉（含审核中/不可用灰字标记与原印章失效提示）；保存 POST /admin/document/template/save、删除 POST /admin/document/template/remove，弹窗内还可跳转「基础设置-印章管理」（/set/CocSet?tab=seal）完成爱签授权。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「流程管理 -> 发文模板」进入 /process/document/config；另可由上游页面跳入：公文管理列表页（src/views/process/document/docList.vue）顶栏常驻「发文模板」按钮（@click="goConfig"，push 到本路由），以及「发文编辑」页在协会尚未配置公文模板时出现的「去发文模板」按钮（v-if="!loading && !templates.length"）。旧地址 /process/document/seal 已重定向到 /set/CocSet?tab=seal。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/process/document/config`） · 静态隐藏：`False`
- 静态路由未声明隐藏：src/router/index.js 中 /process/document/config 的 meta 只有 title「发文模板」，staticHidden 为 false
- 左侧导航显隐由 permission.js 的 getAddRoute 在运行时按后端菜单数据重算 child.meta.hidden：本路由没有 meta.adminPerm，故 hidden = !checkPathExistence(role, '/process', '/process/document/config')——后端返回该路径时左侧菜单显示，未返回时隐藏
- 该重算只决定左侧菜单是否出现，不参与路由注册与地址栏访问判断（两套独立逻辑）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由 isWhiteList 为 false、requiresLogin 为 true：进入前必须已登录，缺少 shId / adminId / Authorization 时 beforeEach 会把访问重定向至 /login
- 登录后动态路由全量 router.addRoutes 注册；beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截，本路由未配置 meta.adminPerm，因此不存在按管理员级别或后端菜单路径阻断地址栏直达的逻辑
- 本路由不在 permission.js 的硬编码隐藏名单内（hardcodedHiddenOverrides 为空），也不在 proRouter 按产品版本物理裁剪的名单内

### 2.3 页内控件门控（`uiElementGuards`）
- 表格「印章」列按行数据三态渲染：row.asignSealId 为空显示「不盖章」，否则有 row.sealName 显示印章名，否则显示红字「印章已失效」（v-if="!row.asignSealId" / v-else-if="row.sealName" / v-else）
- 新增与编辑共用同一弹窗，标题随 form.id 变化：:title="form.id ? '编辑模板' : '新增模板'"，且 :close-on-click-modal="false" 禁止点击遮罩关闭
- 印章下拉选项灰字提示：v-if="isSealReviewing(item)" 显示「（审核中）」（Number(asignSealStatus) === 2，可选但盖章会失败）；v-else-if="!isSealNormal(item)" 显示「（{{ item.asignSealStatusText || '不可用' }}）」（isSealNormal 判 Number(asignSealStatus) === 1）
- 弹窗「印章」项下方提示位三态：sealInvalidTip 非空显示红色「原印章已失效，请重新选择」；否则 sealLoadError 非空显示印章同步/加载失败文案；否则显示「选填，不选则「该模板发的公文不盖章」」
- 「保 存」按钮带 v-prevent-re-click 指令与 :loading="saving"，保存期间禁止重复点击
- 「补零位数」用 el-input-number 限制 :min="1" :max="6" :step="1"；模板名称 maxlength=100、红头文字 maxlength=200、落款机关 maxlength=100、文号前缀 maxlength=100、文号后缀 maxlength=20
- 页面无产品级/分会级/功能开关门禁（productLevelGates、branchGates、featureFlags 均为空）：顶栏「新增模板」「返 回」常驻，表格「编辑」「删除」随行出现，弹窗内按钮随 dialogVisible 出现；「保 存」的防重由 :loading="saving" 与 handleSave 首行 if (this.saving) return 共同承担

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 4 条 xhy-api 后端接口（/admin/document/template/list、/admin/document/seal/list、/admin/document/template/save、/admin/document/template/remove），均受 Spring Security AuthenticationFilter + TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装自动注入 shId / branchId，并对 get/post 附加 MD5 签名（sign 与 signTimeStamp 请求头）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 钩子直接调用 this.getList()：先置 loading = true，再 await getDocumentTemplateList()（GET /admin/document/template/list，无入参）拉取模板列表，返回值按 Array.isArray(data) 判断——数组直接用，否则取 data.list；请求异常只 console.error('获取发文模板列表失败:') 记录，finally 复位 loading = false。（覆盖 `callId`: process__document__config__c001__getDocumentTemplateList）；结果：渲染模板表格（序号、模板名称、红头文字、落款机关、文号前缀、后缀、补零位数、印章、创建时间、操作列），页面标题旁显示「共 {{ list.length }} 个模板」。 （证据：`src/views/process/document/docConfig.vue#L147-L149`, `src/views/process/document/docConfig.vue#L151-L161`, `src/views/process/document/docConfig.vue#L5-L39`）

## 四、用户核心交互流

### 打开新增/编辑模板弹窗并加载印章下拉（`flow_open_template_dialog`）
- **触发入口**：`新增模板 / 编辑` / `顶栏 @click="openDialog()"；表格操作列 @click.stop="openDialog(row)"`（`src/views/process/document/docConfig.vue#L9`, `src/views/process/document/docConfig.vue#L35`）
- **前置条件**：「新增模板」按钮在顶栏常驻；「编辑」按钮位于表格操作列（fixed="right" 的「操作」列）；openDialog 不传 row 为新增（表单整体重置为默认值，asignSealId 为空）；传 row 为编辑（按行数据回填，noSuffix 为 null 时回退 '号'、noLength 取 Number(row.noLength) || 3）
  1. 条件：无条件 → 将 sealInvalidTip 置空、dialogVisible 置 true，并在 this.$nextTick 中执行 this.$refs.formRef && this.$refs.formRef.clearValidate() 清掉上次校验痕迹；随后按 row 有无给 this.form 整体赋值（id、name、headText、orgName、noPrefix、noSuffix、noLength、asignSealId 八个字段）。 → 结果：弹窗按 form.id 显示「编辑模板」或「新增模板」标题，字段值就绪。 （`src/views/process/document/docConfig.vue#L196-L224`, `src/views/process/document/docConfig.vue#L43-L49`）
  2. 条件：无条件（方法内先判 if (this.sealLoading) return 防重入） → await this.loadSealList()：置 sealLoading = true、sealLoadError = ''，GET /admin/document/seal/list 取印章下拉数据，写入 this.sealList = data?.list || []；若 data?.syncError 为真则置 sealLoadError = '印章信息同步失败，请到「基础设置-印章管理」检查爱签授权'；异常分支清空 sealList 并置 sealLoadError = '印章加载失败，请先到「基础设置-印章管理」完成认证'。（`callId`: process__document__config__c002__getSealList） → 结果：印章下拉（clearable filterable，:loading="sealLoading"）获得选项，选项内带「（审核中）」或「（状态文案）」灰字标记。 （`src/views/process/document/docConfig.vue#L167-L182`, `src/views/process/document/docConfig.vue#L225`, `src/views/process/document/docConfig.vue#L71-L85`）
  3. 条件：仅在 this.form.asignSealId 非空、且 sealList 中不存在 String(item.asignSealId) === String(this.form.asignSealId) 的选项时 → 置 sealInvalidTip = '原印章已失效，请重新选择'；不会自动清空 form.asignSealId，也不回写模板配置。 → 结果：弹窗「印章」项下方显示红色失效提示，提示用户重新选择。 （`src/views/process/document/docConfig.vue#L226-L229`, `src/views/process/document/docConfig.vue#L88`）

### 保存（新增或编辑）发文模板（`flow_save_template`）
- **触发入口**：`保 存` / `@click="handleSave"（v-prevent-re-click + :loading="saving"）`（`src/views/process/document/docConfig.vue#L95`）
- **前置条件**：方法首行 if (this.saving) return 防重复提交；el-form rules 校验四项必填：name（请填写模板名称，blur）、headText（请填写红头文字，blur）、noPrefix（请填写文号前缀，blur）、noLength（请填写补零位数，change）；if (!valid) return：表单校验不通过时不发请求
  1. 条件：无条件 → 以 await new Promise(resolve => this.$refs.formRef.validate(flag => resolve(flag))) 执行整表校验，valid 为 false 直接 return。 → 结果：校验失败时留在弹窗内，四个必填项按 rules 标红提示。 （`src/views/process/document/docConfig.vue#L233-L238`, `src/views/process/document/docConfig.vue#L134-L139`）
  2. 条件：仅在表单校验通过后 → 组装 params：name、headText、orgName、noPrefix、noSuffix 均 String(...).trim()，noLength 为 Number(this.form.noLength) || 3，asignSealId 取 this.form.asignSealId || ''（空串表示该模板发的公文不盖章）；随后 if (!XhyUtils.isIdEmpty(this.form.id)) params.id = this.form.id —— 无 id 走新增、有 id 走更新，POST /admin/document/template/save 落库。成功后 $message.success('保存成功')、dialogVisible = false 并调用 this.getList() 重新拉列表；finally 复位 saving。（`callId`: process__document__config__c003__saveDocumentTemplate） → 结果：保存成功关闭弹窗并刷新表格，顶栏「共 N 个模板」同步更新；模板名称/红头文字/落款机关/文号前缀/后缀/补零位数/印章立即反映在列表。 （`src/views/process/document/docConfig.vue#L239-L260`, `src/views/process/document/docConfig.vue#L241-L252`）

### 删除发文模板（`flow_delete_template`）
- **触发入口**：`删除` / `@click.stop="handleDelete(row)"`（`src/views/process/document/docConfig.vue#L36`）
- **前置条件**：if (!row || XhyUtils.isIdEmpty(row.id)) return：行数据缺失或 id 无效时不执行；二次确认 this.$confirm(`确定删除模板「${row.name || ''}」吗？`, '提示', { type: 'warning' })，取消（Promise reject）直接 return
  1. 条件：仅在二次确认通过后 → await removeDocumentTemplate({ id: row.id })（POST /admin/document/template/remove，form-urlencoded，仅传 id）；成功后 $message.success('删除成功') 并 this.getList() 刷新列表；失败分支不做本地文案，只 console.error('删除发文模板失败:')。（`callId`: process__document__config__c004__removeDocumentTemplate） → 结果：删除成功后该模板从表格消失、模板总数减一；后端拒绝时由全局 resFn 按后端 errmsg 原样弹出错误提示。 （`src/views/process/document/docConfig.vue#L268-L283`）

### 从模板弹窗跳转「基础设置-印章管理」（`flow_goto_seal_manage`）
- **触发入口**：`去印章管理` / `@click="goSealManage"`（`src/views/process/document/docConfig.vue#L86`）
- **前置条件**：该按钮只出现在新增/编辑弹窗「印章」表单项内，位于印章下拉右侧（type="text"）
  1. 条件：无条件 → this.$router.push({ path: '/set/CocSet', query: { tab: 'seal' } })：跳到「基础设置-印章管理」页签，印章上传与爱签认证在该页完成（本页只提供上下文入口）。 → 结果：路由离开本页进入 /set/CocSet?tab=seal；返回后印章下拉可重新加载到最新印章。 （`src/views/process/document/docConfig.vue#L285-L291`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返 回` / `@click="returnBack"（来自 src/common/mixin.js 的本地 mixin）`（`src/views/process/document/docConfig.vue#L10`, `src/common/mixin.js#L423-L426`）
- **前置条件**：本页 mixins: [mixin]（docConfig.vue 第 117 行），returnBack 由 mixin 提供
  1. 条件：无条件 → mixin 的 returnBack() 先执行 this.$closeTagView() 关闭当前多页签，再执行 this.$router.go(-1) 回退到进入本页前的路由。 → 结果：页面回退/返回上一页（关闭页签后回到来源页）。 （`src/common/mixin.js#L422-L426`, `src/views/process/document/docConfig.vue#L117`）

### 取消新增/编辑弹窗（`flow_cancel_dialog`）
- **触发入口**：`取 消` / `@click="dialogVisible = false"`（`src/views/process/document/docConfig.vue#L94`）
- **前置条件**：弹窗已打开（dialogVisible 为 true）
  1. 条件：无条件 → 直接把 dialogVisible 置 false 关闭弹窗，不发任何请求；已回填的 this.form 留在内存，下次打开会按新增/编辑重新赋值。 → 结果：弹窗关闭，表格数据保持不变。 （`src/views/process/document/docConfig.vue#L94`, `src/views/process/document/docConfig.vue#L196-L224`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `process__document__config__c001__getDocumentTemplateList` | 初始化/加载 | `GET /admin/document/template/list` | `46a0199de154c42d713c8957e0fb90928a5ddf6fa6aa6bc575550fbc6e762df0` | - | `src/views/process/document/docConfig.vue#L154` |
| `process__document__config__c002__getSealList` | loadSealList | `GET /admin/document/seal/list` | `54d8d33b838227c37d0022a7e649e7e4d54f37a1e54d19fd3dcf0931c2242643` | if (this.sealLoading) return | `src/views/process/document/docConfig.vue#L172` |
| `process__document__config__c003__saveDocumentTemplate` | 保 存 | `POST /admin/document/template/save` | `3ee5a54f56cf07e1d3dc284da366fc3b81f090d38b8bc9b59dabc5e554750e82` | if (this.saving) return ; if (!valid) return | `src/views/process/document/docConfig.vue#L252` |
| `process__document__config__c004__removeDocumentTemplate` | 删除 | `POST /admin/document/template/remove` | `d17c66f7a60509ebc1a9bc6b98afe7cd7cea9a73f12ea32a41adf92d9ffc8260` | if (!row \|\| XhyUtils.isIdEmpty(row.id)) return | `src/views/process/document/docConfig.vue#L276` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `set__CocSet`（参数：tab，`src/views/process/document/docConfig.vue#L290`）

## 七、副作用与异常边界

- **[route_navigation]** `set__CocSet`：弹窗内「去印章管理」通过 this.$router.push({ path: '/set/CocSet', query: { tab: 'seal' } }) 跳到「基础设置-印章管理」页签，印章上传与爱签授权在该页完成。（`src/views/process/document/docConfig.vue#L285-L291`）
- **[route_navigation]** `$router.go(-1)`：顶栏「返 回」调用 mixin 的 returnBack()：先 this.$closeTagView() 关闭当前多页签，再 this.$router.go(-1) 回退上一页。（`src/common/mixin.js#L422-L426`, `src/views/process/document/docConfig.vue#L10`）
- **[api_mutation]** `/admin/document/template/save`：新增/编辑弹窗保存落库（同一接口承担新建与更新：form.id 非空才带 id），成功后关闭弹窗并重新拉取模板列表。（`src/views/process/document/docConfig.vue#L233-L261`）
- **[api_mutation]** `/admin/document/template/remove`：表格行「删除」经二次确认后按 id 删除模板，成功后重新拉取列表。（`src/views/process/document/docConfig.vue#L268-L283`）

- **边界/异常**：印章接口返回 data.syncError 为真，或 /admin/document/seal/list 请求抛错 → syncError 时置「印章信息同步失败，请到「基础设置-印章管理」检查爱签授权」；请求异常时清空 sealList 并置「印章加载失败，请先到「基础设置-印章管理」完成认证」。两种情况都不阻断模板保存——印章是选填项，只给灰字提示。（`src/views/process/document/docConfig.vue#L172-L181`, `src/views/process/document/docConfig.vue#L89`）
- **边界/异常**：上一次印章请求尚未结束（sealLoading 为 true）时再次打开弹窗 → loadSealList 首行 if (this.sealLoading) return 直接返回，不重复发印章请求，避免并发写乱 sealList。（`src/views/process/document/docConfig.vue#L167-L169`）
- **边界/异常**：编辑的模板引用的印章在爱签侧已被删除（sealList 中不存在同 asignSealId 的选项） → 仅置 sealInvalidTip = '原印章已失效，请重新选择'，不回清 form.asignSealId、不自动修改模板配置；列表「印章」列在 row.asignSealId 有值但无 sealName 时显示红字「印章已失效」。（`src/views/process/document/docConfig.vue#L226-L229`, `src/views/process/document/docConfig.vue#L27-L29`）
- **边界/异常**：删除被后端拒绝（如模板已被 N 份公文使用） → 本页不自造失败文案：注释说明错误提示由全局 resFn 按后端 errmsg 原样弹出，catch 分支只 console.error('删除发文模板失败:')，列表保持原样。（`src/views/process/document/docConfig.vue#L263-L267`, `src/views/process/document/docConfig.vue#L279-L282`）
- **边界/异常**：/admin/document/template/list 请求异常 → 首次加载失败时列表仍是初始空数组（不渲染脏数据）；若是保存/删除后的刷新失败，则保留上一次成功拉到的数据——getList 的 catch 不重置 this.list。仅 console.error('获取发文模板列表失败:')，finally 复位 loading；表格空态由 class="xhy-show-empty" 呈现。（`src/views/process/document/docConfig.vue#L152-L160`, `src/views/process/document/docConfig.vue#L15-L16`）
- **边界/异常**：保存时 form.id 为空串（新增态） → params 不带 id 走新增；若 form.id 非空则带 id 走更新——同一 /admin/document/template/save 接口承担两种语义。（`src/views/process/document/docConfig.vue#L248-L252`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：保存/删除失败时的错误文案不在本页维护：源码注释与 catch 分支都说明由全局 resFn 按后端 errmsg 原样弹出（例如「该模板已被 N 份公文使用，不能删除」），实际提示随后端返回变化，本页切片无法覆盖 resFn 实现。（`src/views/process/document/docConfig.vue#L256-L260`, `src/views/process/document/docConfig.vue#L279-L282`）
- **[other]**（`refId=None`）：「返 回」依赖全局注入的 $closeTagView()（关闭当前多页签），该方法属运行时全局插件能力，实现不在本页与本地 mixin 切片内，本页切片只能确认其后紧接 $router.go(-1)。（`src/common/mixin.js#L422-L426`）
