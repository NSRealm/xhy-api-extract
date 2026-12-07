# `/user/applyOfferFormList` — 会员管理 > 任职申请字段

- **`pageId`**：`user__applyOfferFormList` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/member/memberOffer/applyOfferFormList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`, `FE-CACHE-01`
- **源码证据**：`src/router/index.js#L1289-L1297`

## 一、页面概览

该页面为「会员管理 / 任职申请字段」配置页（`/user/applyOfferFormList`），静态配置 `meta.hidden: true` 不在左侧导航展示，路由守卫仅校验登录态且不按后端菜单 `res.path` 拦截 URL 直达。首屏通过混入 `requestDataMixins` 的 `getFormConfigMixin` 获取协会表单配置（`GET /admin/chamberConfig/formConfig`）提取 `offerForm` 作为 `formId`，条件渲染共享表单配置器 `xhy-form`（`comp__components__xhyForm__xhyForm`）并注入任职申请字段拉取方法（`GET /admin/memberOffer/getApplyFields`）。页面顶部右侧插槽额外提供「申请扫描件模版」弹窗，支持查询已有模板（`GET /admin/memberOffer/getApplyDocTemplate`）、校验并上传 Word 模板至腾讯云 COS、点击预览下载及保存模板配置（`POST /admin/memberOffer/saveApplyDocTemplate`）。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 任职申请字段」（`/user/applyOfferFormList`），通常由上游任职管理/任职审核相关配置入口跳转进入。
- **URL 参数**：本页面未读取路由 `query` 或 `params` 参数。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/applyOfferFormList`） · 静态隐藏：`True`
- 路由静态声明 `meta.hidden: true`，不直接作为左侧菜单常驻项展示。
- 动态菜单处理 `getAddRoute` 依据后端返回的 `res.path` 维护菜单可见性；本路由无 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，访问前必须处于已登录态，未登录将重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 主体共享组件 `<xhy-form>` 及其右上角插槽中的「申请扫描件模版」按钮仅在 `v-if="formId"`（成功从表单配置拿到非空 `offerForm`）时渲染。
- 「申请扫描件模版」弹窗中：上传按钮文案按 `docTemplate ? '重新上传' : '上传模板'` 切换；文件预览/下载条仅在 `v-if="docTemplate"` 时显示；底部「确 定」按钮绑定 `:loading="saveing"`。
- 组件向 `<xhy-form>` 固定传入 `:showAddPageBtn="false"`、`:showEditPageBtn="false"`、`:openSort="false"`、`:openEdit="false"`、`:canClosePage="false"`、`:isRefField="true"`、`:addfieldType="['join']"`，关闭了分页增改、排序与关闭页能力，并注入 `updateApplyFieldRequired` 与 `deleteApplyField` 作为字段必填切换/删除接口。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：7 · 观测鉴权级别：`allowlist`, `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接调用及混入 `requestDataMixins` 关联的 7 个后端接口均位于 `xhy-api` 服务，其中基础区域字典类接口存在 `allowlist` 放行，其余接口经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（内部仅在 Vuex `requestDataObj.formConfig` 未缓存时发起真实网络请求） → 调用 `requestDataMixins` 提供的 `getFormConfigMixin()`，若 Vuex 缓存未命中则通过 `RequestCacheDecorator(getFormConfig, { cacheTimeSec: 1 })` 携带 `shId` 请求 `/admin/chamberConfig/formConfig` 并回填 Vuex `REQUEST_DATA_Obj`。（覆盖 `callId`: user__applyOfferFormList__c001__getFormConfig）；结果：从返回配置中提取 `res?.offerForm || ''` 写入 `this.formId`；当 `formId` 非空时挂载 `<xhy-form>` 组件。 （证据：`src/views/member/memberOffer/applyOfferFormList.vue#L3-L11`, `src/views/member/memberOffer/applyOfferFormList.vue#L79-L83`, `src/common/mixins/requestDataMixins.js#L27-L37`）
2. **[mounted]** 条件：仅在 `formId` 非空且 `<xhy-form>` 挂载并调用注入属性 `:InjectGetPagesList="getApplyFields"` 时 → 共享组件 `xhy-form` 回调页面注入的 `getApplyFields()`，携带 `shId` 调用 `getOfferApplyFields` 拉取任职申请表单页面与字段列表。（覆盖 `callId`: user__applyOfferFormList__c005__getOfferApplyFields）；结果：返回任职申请字段/分页数据（空时兜底为 `[]`）供 `xhy-form` 渲染配置界面。 （证据：`src/views/member/memberOffer/applyOfferFormList.vue#L3-L7`, `src/views/member/memberOffer/applyOfferFormList.vue#L87-L90`）

## 四、用户核心交互流

### 查看、上传并保存任职申请扫描件模版（`manage_apply_doc_template`）
- **触发入口**：`申请扫描件模版 / 上传模板（或重新上传）/ 文件预览条 / 确 定 / 取 消` / `@click="applyTempSet" / :before-upload="beforeUploadFile" / :http-request="httpRequestCos" / :on-success="handleUploadSuccess" / @click="handleOpenFile" / @click="handleSave" / @close="handleClose"`（`src/views/member/memberOffer/applyOfferFormList.vue#L9`, `src/views/member/memberOffer/applyOfferFormList.vue#L13-L42`）
- **前置条件**：`formId` 非空使得 `<xhy-form>` 顶部插槽按钮可见。；上传文件扩展名必须为 `.doc` 或 `.docx`；点击「确 定」保存时 `docTemplate` 不可为空。
  1. 条件：点击右上角「申请扫描件模版」按钮时 → 执行 `applyTempSet()` 调用 `getOfferApplyDocTemplate()` 拉取已保存的模板地址，再调用 `getFileNameByUrlMixin(res)` 解析展示文件名，并打开弹窗（`docTemplateVis = true`）。（`callId`: user__applyOfferFormList__c006__getOfferApplyDocTemplate） → 结果：弹窗展示当前已配置模板文件名（若未配置则仅显示「上传模板」按钮）。 （`src/views/member/memberOffer/applyOfferFormList.vue#L92-L97`）
  2. 条件：选择本地 Word 文件上传且 `beforeUploadFile` 校验后缀为 `doc` 或 `docx` 时 → 通过 `httpRequestCos` 调用 `cosUploadFileObj({ filePath: file, typeName: 'offer', type: 'applyTemp' })` 上传文件至腾讯云 COS，成功后在 `handleUploadSuccess` 中更新 `docTemplate`、异步解析 `fileName` 并提示「上传成功」。 → 结果：新上传的模板 URL 写入页面状态并展示可点击预览的文件条。 （`src/views/member/memberOffer/applyOfferFormList.vue#L16-L32`, `src/views/member/memberOffer/applyOfferFormList.vue#L100-L126`）
  3. 条件：点击文件预览条（`docTemplate` 非空）时 → 执行 `handleOpenFile()` 调用 `downloadFileMixin({ fileUrl: this.docTemplate })` 打开或下载该模板文件（`consoleH5` iframe 环境下复制链接并提示浏览器下载）。 → 结果：触发模板文件新窗口打开/下载或链接复制。 （`src/views/member/memberOffer/applyOfferFormList.vue#L28-L32`, `src/views/member/memberOffer/applyOfferFormList.vue#L158-L162`, `src/common/mixin.js#L365-L380`）
  4. 条件：点击「确 定」且 `this.docTemplate` 非空时 → 开启 `saveing = true`，调用 `saveOffeApplyDocTemplate({ docTemplate: this.docTemplate })` 保存扫描件模板配置。（`callId`: user__applyOfferFormList__c007__saveOffeApplyDocTemplate） → 结果：成功时提示「保存成功」、关闭弹窗（`@close` 触发 `handleClose` 清空 `docTemplate` 和 `fileName`）并 `$emit('success')`；失败捕获异常提示「保存失败：...」并在 `finally` 中复位 `saveing`。 （`src/views/member/memberOffer/applyOfferFormList.vue#L129-L155`）

### 混入 requestDataMixins 提供的按需 Vuex 字典缓存方法（`mixin_cached_dictionary_helpers`）
- **触发入口**：`组件实例经 requestDataMixins 继承的字典方法（本页脚本未直接调用，仅挂在实例上按需可用）` / `requestDataMixins -> getAreaPhoneMixin / getRegionListMixin / getMemberLabelListMixin`（`src/views/member/memberOffer/applyOfferFormList.vue#L55`, `src/common/mixins/requestDataMixins.js#L40-L86`）
- **前置条件**：仅当组件实例或外部通过实例引用显式调用相应混入方法且对应 Vuex 缓存未命中时触发。
  1. 条件：仅在调用 `getAreaPhoneMixin()` 且 Vuex `requestDataObj.phoneOptions` 未缓存时 → 经 `RequestCacheDecorator(getPhoneArea, { cacheTimeSec: 1 })` 请求 `GET /admin/region/allAreaMobileCode` 并回填 Vuex `REQUEST_DATA_Obj`。（`callId`: user__applyOfferFormList__c002__getPhoneArea） → 结果：返回并缓存国际手机号区号列表。 （`src/common/mixins/requestDataMixins.js#L40-L50`）
  2. 条件：仅在调用 `getRegionListMixin()` 且 Vuex `state.regionList.length === 0` 时 → 经 `RequestCacheDecorator(regionList, { cacheTimeSec: 1 })` 请求 `GET /admin/region/regionList`，成功时提交 `regionList` 写入 Vuex。（`callId`: user__applyOfferFormList__c003__regionList） → 结果：返回并缓存省市区行政区划字典。 （`src/common/mixins/requestDataMixins.js#L53-L67`）
  3. 条件：仅在调用 `getMemberLabelListMixin()` 且 Vuex `requestDataObj.memberLabelOptions` 未缓存时 → 经 `RequestCacheDecorator(getTagGroupList, { cacheTimeSec: 1 })` 携带 `page: 1`、`size: 0`、`shId` 请求 `GET /admin/tag/groupList`，提取 `data.list` 并回填 Vuex `REQUEST_DATA_Obj`。（`callId`: user__applyOfferFormList__c004__getTagGroupList） → 结果：返回并缓存会员标签分组列表。 （`src/common/mixins/requestDataMixins.js#L71-L86`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__applyOfferFormList__c001__getFormConfig` | getFormConfigMixin | `GET /admin/chamberConfig/formConfig` | `2d634e51ae...` | if (resData) return resData; | `src/common/mixins/requestDataMixins.js#L33` |
| `user__applyOfferFormList__c002__getPhoneArea` | getAreaPhoneMixin | `GET /admin/region/allAreaMobileCode` | `1f61a3cfba...` | if (resData) return resData; | `src/common/mixins/requestDataMixins.js#L46` |
| `user__applyOfferFormList__c003__regionList` | getRegionListMixin | `GET /admin/region/regionList` | `c5a9e598ea...` | else of if (this.$store.state.regionList.length) | `src/common/mixins/requestDataMixins.js#L59` |
| `user__applyOfferFormList__c004__getTagGroupList` | getMemberLabelListMixin | `GET /admin/tag/groupList` | `27d8d26078...` | if (resData) return resData; | `src/common/mixins/requestDataMixins.js#L77-L81` |
| `user__applyOfferFormList__c005__getOfferApplyFields` | getApplyFields | `GET /admin/memberOffer/getApplyFields` | `6e7a2f999f...` | - | `src/views/member/memberOffer/applyOfferFormList.vue#L88` |
| `user__applyOfferFormList__c006__getOfferApplyDocTemplate` | 申请扫描件模版 | `GET /admin/memberOffer/getApplyDocTemplate` | `4c3751a95a...` | - | `src/views/member/memberOffer/applyOfferFormList.vue#L93` |
| `user__applyOfferFormList__c007__saveOffeApplyDocTemplate` | 确 定 | `POST /admin/memberOffer/saveApplyDocTemplate` | `4c1cadbb97...` | if (!this.docTemplate) { this.$message.warning('请先上传模板'); return; } | `src/views/member/memberOffer/applyOfferFormList.vue#L137-L139` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__xhyForm`（`src/components/xhyForm/xhyForm.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyForm__xhyForm`：当 `formId`（`offerForm`）获取成功后挂载共享表单配置组件 `xhy-form`，并在内部透传 `getApplyFields`、`updateApplyFieldRequired` 与 `deleteApplyField` 完成字段配置读写。（`src/views/member/memberOffer/applyOfferFormList.vue#L3-L11`, `src/views/member/memberOffer/applyOfferFormList.vue#L86-L90`）
- **[file_upload_cos]** `src/api/cos.js#cosUploadFileObj`：将 `.doc`/`.docx` 任职申请扫描件模版上传至腾讯云 COS（`typeName: 'offer'`, `type: 'applyTemp'`）。（`src/views/member/memberOffer/applyOfferFormList.vue#L111-L119`）
- **[api_mutation]** `POST /admin/memberOffer/saveApplyDocTemplate`：将已上传的 COS 模板 URL 持久化保存为协会任职申请扫描件模版。（`src/views/member/memberOffer/applyOfferFormList.vue#L137-L139`）
- **[vuex_write]** `vuex:REQUEST_DATA_Obj`：`requestDataMixins` 首次拉取 `formConfig` 等静态字典时将结果写入 Vuex 缓存。（`src/common/mixins/requestDataMixins.js#L35`）

- **边界/异常**：上传非 `.doc` / `.docx` 后缀文件 → `beforeUploadFile` 弹出错误提示「只能上传Word文件」并返回 `false` 阻断上传（后缀比较区分大小写，如 `.DOCX` 会被拦截）。（`src/views/member/memberOffer/applyOfferFormList.vue#L100-L108`）
- **边界/异常**：未上传模板直接点击弹窗「确 定」 → `handleSave` 校验 `!this.docTemplate` 成立，弹出「请先上传模板」警告并返回，不调用 `saveOffeApplyDocTemplate`。（`src/views/member/memberOffer/applyOfferFormList.vue#L130-L133`）
- **边界/异常**：`getFormConfigMixin()` 未返回 `offerForm`（`formId` 为空字符串） → `<xhy-form v-if="formId">` 整体不渲染，页面呈现空白且「申请扫描件模版」按钮也不可见。（`src/views/member/memberOffer/applyOfferFormList.vue#L3-L11`, `src/views/member/memberOffer/applyOfferFormList.vue#L80-L82`）
- **边界/异常**：保存模板接口抛出异常 → `catch` 块提示「保存失败：」加 `error.message`，弹窗保持打开且 `finally` 重置 `saveing = false`。（`src/views/member/memberOffer/applyOfferFormList.vue#L144-L148`）

## 八、待核实项与不确定性

- 无显式不确定项。
