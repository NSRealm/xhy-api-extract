# `/database/productLibEdit` — 行业数据库 > 编辑产品

- **`pageId`**：`database__productLibEdit` · **菜单域**：`database` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/database/productLib/productLibEdit.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`, `FE-CACHE-01`
- **源码证据**：`src/router/index.js#L3588-L3596`

## 一、页面概览

「行业数据库 → 编辑产品」路由（/database/productLibEdit，本地路由声明 meta.hidden: true）是产品新增/编辑表单页：created 先 await getFormConfigMixin 取协会产品表单 formId（Vuex 缓存优先），存在 $route.query.id 时再 await 拉取产品详情回显发布单位。发布单位由 search-company 远程搜索选择，产品字段委托 form-list 渲染并用 getAnswer(false) 收集答案；保存时按 isEdit 分支调用 productLibUpdate 或 productLibCreate，成功提示后 goBack 回到产品库列表。左侧菜单显隐由后端返回的菜单路径经 permission.js 重算（该编辑页属本地隐藏页），登录态下可 URL 直达且本路由无 adminPerm 限制。

## 二、四层权限与入口约束

- **访问入口**：由产品库列表页「添加产品」按钮或行内「编辑」经 goEdit 以 $router.push 进入 /database/productLibEdit（编辑时携带 query.id）；登录后也可直接通过 URL 访问。
- **URL 参数**：id=产品记录 ID（来自 this.$route.query.id；有值时 recordId = String(id) 并加载详情，标题与保存分支切换为「编辑产品」/ update，无值时按「添加产品」/ create 处理）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/database/productLibEdit`） · 静态隐藏：`True`
- 本地路由声明 meta.hidden: true（staticHidden），但未配置 meta.adminPerm，也不在 permission.js 硬编码隐藏名单内
- permission.js 的 getAddRoute（src/permission.js#L42-L44）按 child.meta.adminPerm 分支重算 child.meta.hidden：本路由无 adminPerm，故取 !checkPathExistence(role, '/database', '/database/productLibEdit')，即运行时以「后端返回的角色菜单是否包含该路径」覆盖本地 hidden 声明，该结果只用于左侧导航显隐

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 whiteList 内且 requiresLogin 为 true：缺少 shId / adminId / Authorization 任一时会由 beforeEach 重定向到 /login（localStorage.hiddenXhy 为 '1' 时附带 query.type=1）
- 登录后动态路由由 router.addRoutes 全量注册，beforeEach 只校验登录态与 to.matched[].meta.adminPerm（非超管命中 adminPerm 才重定向 /dashboard/home）；本页无 adminPerm，后端菜单路径是否包含本页不参与 URL 直达的准入判定

### 2.3 页内控件门控（`uiElementGuards`）
- 产品字段表单 form-list 仅在 formId 非空时渲染（v-if="formId"），否则显示提示「产品字段表单未初始化，请先执行本版本的初始化 SQL」
- 页头标题由 isEdit 计算：recordId 非空显示「编辑产品」，否则显示「添加产品」
- 「保存」按钮绑定 :loading="saving"，保存请求期间进入 loading 并阻止重复提交；请求结束在 finally 中复位
- 发布单位 el-form-item 标注 required，保存前若解析出的 companyId 为空会提示「请选择发布单位」并中止

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 4 条 xhy-api 契约接口（/admin/chamberConfig/formConfig、/admin/productLib/detail、/admin/productLib/update、/admin/productLib/create），均受 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；全局 Axios 封装自动注入 shId / branchId 并附加 MD5 sign 与 signTimeStamp 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（getFormConfigMixin 先读 Vuex requestDataObj.formConfig，命中缓存则直接返回，未命中才发包） → await this.getFormConfigMixin()：未命中缓存时经 RequestCacheDecorator(getFormConfig, {cacheTimeSec: 1}) 调用 GET /admin/chamberConfig/formConfig（携带 shId），返回后把 res.data 写入 Vuex REQUEST_DATA_Obj.formConfig；随后取 formConfig.productForm 赋给 this.formId。（覆盖 `callId`: database__productLibEdit__c001__getFormConfig）；结果：确定产品字段表单 ID；formId 非空时挂载 form-list（form-id / record-id / show-field / open-flex），为空时页面改为显示未初始化提示。 （证据：`src/views/database/productLib/productLibEdit.vue#L64-L66`, `src/common/mixins/requestDataMixins.js#L27-L37`, `src/views/database/productLib/productLibEdit.vue#L17-L26`）
2. **[created]** 条件：仅在 this.$route.query.id 为真值时（为真则 recordId = String(id) 并 await this.loadDetail()） → await loadDetail()：调用 productLibDetail({id: this.recordId})（GET /admin/productLib/detail），把 res.data.companyId 写入 this.companyId、res.data.companyName 写入 this.companyIdVal 完成发布单位回显。（覆盖 `callId`: database__productLibEdit__c002__productLibDetail）；结果：编辑模式下回显发布单位并把 recordId 传给 form-list 加载已保存答案；无 query.id 时跳过详情请求，recordId 保持空串即为添加模式。 （证据：`src/views/database/productLib/productLibEdit.vue#L68-L72`, `src/views/database/productLib/productLibEdit.vue#L76-L85`, `src/api/productLib.js#L15-L17`）

## 四、用户核心交互流

### 远程搜索并选择发布单位（`flow_select_company`）
- **触发入口**：`发布单位下拉（占位文案「请输入单位名称」）` / `search-company 的 v-model（组件 model.event = 'change'）`（`src/views/database/productLib/productLibEdit.vue#L11-L13`, `src/components/util/searchCompany.vue#L3-L11`, `src/components/util/searchCompany.vue#L60-L63`）
- **前置条件**：组件内部 remoteMethod 仅在输入关键字非空时才请求；companyType 默认 'all'，走 getSearchCompanyList；选中项后组件 emit change(val, companyName)，父级 v-model 只把第一个参数（单位 id）回写到 companyIdVal
  1. 条件：仅当输入关键字非空时 → search-company.remoteMethod(query) 调用 getSearchCompanyList({shId, companyName}) 拉取候选单位并渲染为选项；选中后触发 change，父级 companyIdVal 记下所选单位 id。 → 结果：发布单位选定，保存时 resolveCompanyId() 可直接取该正整数 id 提交。 （`src/components/util/searchCompany.vue#L65-L89`, `src/views/database/productLib/productLibEdit.vue#L12`, `src/components/util/searchCompany.vue#L15-L16`）

### 保存产品（新增或编辑）（`flow_save`）
- **触发入口**：`「保存」` / `@click="save"`（`src/views/database/productLib/productLibEdit.vue#L30`, `src/views/database/productLib/productLibEdit.vue#L94`）
- **前置条件**：resolveCompanyId() 返回空时提示「请选择发布单位」并中止：companyIdVal 为正整数（$positiveInteger 判定）则取 companyIdVal，否则回退详情回显的 companyId；formId 为空时提示「产品字段表单未初始化」并中止；调用 this.$refs.fieldForm?.getAnswer(false) 显式传 hasVerify=false 关闭必填校验（子表单也继承 false）；源码保留 answerRes.status === -1 时直接 return 的防御分支，但常规必填校验不会返回 -1，该守卫实际不可达
  1. 条件：无条件（上述前置校验通过后） → 组装 params = {companyId, fieldAnswers: answerRes?.data || []} 并置 saving = true；isEdit（recordId 非空）为真时调用 productLibUpdate({...params, id: this.recordId})（POST /admin/productLib/update），否则调用 productLibCreate(params)（POST /admin/productLib/create）。（`callId`: database__productLibEdit__c003__productLibUpdate, database__productLibEdit__c004__productLibCreate） → 结果：按编辑/新增分支提交产品字段答案；http.json 返回原始响应，业务失败不会因 errno 自动 reject。 （`src/views/database/productLib/productLibEdit.vue#L94-L113`, `src/api/productLib.js#L22-L31`）
  2. 条件：仅在 res.errno === 0 时 → 提示「保存成功」并调用 goBack() 返回产品库列表；errno !== 0 时提示 res.errmsg 或「保存失败」并 return（停留当前页）。 → 结果：保存成功跳回产品库列表（由列表页 created 重新拉取数据）；保存失败保留当前编辑内容。 （`src/views/database/productLib/productLibEdit.vue#L114-L119`, `src/views/database/productLib/productLibEdit.vue#L127-L129`）

### 返回或取消返回产品库列表（`flow_go_back`）
- **触发入口**：`页头「返回」/ 页脚「取消」` / `@click="goBack"`（`src/views/database/productLib/productLibEdit.vue#L5`, `src/views/database/productLib/productLibEdit.vue#L31`）
  1. 条件：无条件 → goBack() 执行 $router.push({path: '/database/productLib'})。 → 结果：回到产品库列表页；未保存的表单内容随组件销毁丢弃（保存流程成功后同样调用此方法）。 （`src/views/database/productLib/productLibEdit.vue#L127-L129`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `database__productLibEdit__c001__getFormConfig` | getFormConfigMixin | `GET /admin/chamberConfig/formConfig` | `2d634e51ae806676055857e8def08fa8e445f378df06f715ec30cc4e78ccc51d` | if (resData) return resData; | `src/common/mixins/requestDataMixins.js#L33` |
| `database__productLibEdit__c002__productLibDetail` | 初始化/加载 | `GET /admin/productLib/detail` | `2bbbe32d3524fb1af3018ca316b9f1320ea1870ff38e2ac3ed85005bda062c92` | - | `src/views/database/productLib/productLibEdit.vue#L78` |
| `database__productLibEdit__c003__productLibUpdate` | 保存 | `POST /admin/productLib/update` | `43cdf0a73ddcd8167ceefe18db7a21618e5ccaacabc3c76521543048cc2a1558` | if (!this.formId) return this.$message.warning('产品字段表单未初始化') ; if (answerRes?.status === -1) return | `src/views/database/productLib/productLibEdit.vue#L112` |
| `database__productLibEdit__c004__productLibCreate` | 保存 | `POST /admin/productLib/create` | `5455b806ff9c83385797412592649b2eb49af764bc057e12466dbb17a6dac6d8` | if (!this.formId) return this.$message.warning('产品字段表单未初始化') ; if (answerRes?.status === -1) return | `src/views/database/productLib/productLibEdit.vue#L113` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `database__productLibEdit__c002__productLibDetail` | `data.companyId` | `companyId` | 是 | - | `src/views/database/productLib/productLibEdit.vue#L80` |
| `database__productLibEdit__c002__productLibDetail` | `data.companyName` | `companyName` | 是 | - | `src/views/database/productLib/productLibEdit.vue#L81` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__util__searchCompany`（`src/components/util/searchCompany.vue`，确定性：`confirmed`）
  - `comp__components__xhyForm__formList`（`src/components/xhyForm/formList.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `database__productLib`（参数：无，`src/views/database/productLib/productLibEdit.vue#L128`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyForm__formList`：formId 非空时挂载 form-list（:form-id / :record-id / show-field / open-flex），负责产品字段渲染、答案回填与 getAnswer(false) 取值。（`src/views/database/productLib/productLibEdit.vue#L17-L24`, `src/components/xhyForm/formList.vue#L749-L772`, `src/components/xhyForm/formList.vue#L2109-L2114`）
- **[shared_component_open]** `comp__components__util__searchCompany`：发布单位通过 search-company 远程搜索下拉选择，选中值经 v-model 回写到 companyIdVal。（`src/views/database/productLib/productLibEdit.vue#L11-L13`, `src/components/util/searchCompany.vue#L3-L11`）
- **[vuex_write]** `Vuex:REQUEST_DATA_Obj.formConfig`：getFormConfigMixin 未命中 requestDataObj.formConfig 缓存时，把 /admin/chamberConfig/formConfig 的 data 写入 Vuex，供后续页面复用。（`src/common/mixins/requestDataMixins.js#L32-L35`）
- **[route_navigation]** `database__productLib`：goBack 以 $router.push 返回 /database/productLib，供页头「返回」、页脚「取消」与保存成功后复用。（`src/views/database/productLib/productLibEdit.vue#L127-L129`）

- **边界/异常**：chamberConfig.formConfig 未返回 productForm（formId 为空） → v-if="formId" 不成立，form-list 不渲染并显示「产品字段表单未初始化，请先执行本版本的初始化 SQL」；此时点保存会被 formId 校验拦下并提示「产品字段表单未初始化」。（`src/views/database/productLib/productLibEdit.vue#L17-L26`, `src/views/database/productLib/productLibEdit.vue#L97`）
- **边界/异常**：chamberConfig.formConfig 请求层失败（网络/HTTP 异常） → getFormConfigMixin 走 RequestCacheDecorator：FetchCache.getData 在内存缓存模式内部 catch 并 console.error('Error fetching data:')、不向外抛，最终返回 []；getFormConfigMixin 取 res?.data 为空得到 {}，仍把 {} commit 到 Vuex REQUEST_DATA_Obj.formConfig 并返回，formId 保持空串、页面显示「产品字段表单未初始化，请先执行本版本的初始化 SQL」提示；created 不会中断，仍读取 $route.query.id、设置 recordId 并 loadDetail（编辑态发布单位照常回显）。后续 getFormConfigMixin 会把 Vuex 里的 {} 当作命中缓存直接返回，不再重试该接口；用户可见提示只有全局 axios 拦截器对网络异常弹的「后台不能连接，请检查网络或联系协会易系统管理员」（401/556 走会话过期处理）。（`src/views/database/productLib/productLibEdit.vue#L64-L72`, `src/common/mixins/requestDataMixins.js#L27-L37`, `src/api/FetchCache.js#L169-L196`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：form-list 的 getAnswer(false) 返回 status === -1（防御性分支，正常流程不可达） → save() 直接 return，不置 saving、不发起保存请求；由于传 hasVerify=false 跳过必填校验、正常返回 status=1，该分支实际不会触发，共享组件也不会弹必填提示。（`src/views/database/productLib/productLibEdit.vue#L100-L101`）
- **边界/异常**：form-list 的 getAnswer(false) 请求层失败（如富文本字段内容变更时 uploadRichTextContent 获取凭证/COS 上传失败） → 该 await 位于 save() 的 try 之外，reject 不会被下方 catch 捕获、也不会进入 finally：saving 不会置 true、不发起 create/update 请求，形成未捕获的 Promise rejection；uploadRichTextContent 内部仅 console.error 无页面提示。（`src/views/database/productLib/productLibEdit.vue#L99-L104`, `src/components/xhyForm/formList.vue#L2191-L2200`, `src/api/cos.js#L209-L243`）
- **边界/异常**：保存接口返回业务失败（res.errno !== 0） → 提示 res.errmsg 或「保存失败」并 return，不跳转（http.json 不会因业务 errno 自动 reject，必须显式判断）。（`src/views/database/productLib/productLibEdit.vue#L114-L117`）
- **边界/异常**：保存请求抛异常 → catch 打印 console.error('保存产品失败')，finally 中把 saving 复位为 false，按钮 loading 解除，用户可重试。（`src/views/database/productLib/productLibEdit.vue#L120-L124`）
- **边界/异常**：产品详情接口 /admin/productLib/detail 抛异常 → 页面 catch 只 console.error('获取产品详情失败')，companyId / companyIdVal 保持 data 中的空串，表单仍可继续编辑与保存；非 401/556 时全局 axios 响应拦截器已先弹网络异常提示，401/556 则走会话过期处理。（`src/views/database/productLib/productLibEdit.vue#L82-L84`）
- **边界/异常**：URL 不带 query.id 直接访问本路由 → recordId 为空、isEdit 为 false，标题显示「添加产品」，保存时走 productLibCreate 新增分支。（`src/views/database/productLib/productLibEdit.vue#L68-L72`, `src/views/database/productLib/productLibEdit.vue#L58-L62`, `src/views/database/productLib/productLibEdit.vue#L111-L113`）
- **边界/异常**：详情只回显单位名称（companyIdVal 为非正整数文本） → resolveCompanyId() 用 $positiveInteger 判定失败后回退 this.companyId，避免把单位名称当作 id 提交。（`src/views/database/productLib/productLibEdit.vue#L80-L81`, `src/views/database/productLib/productLibEdit.vue#L90-L92`）
- **边界/异常**：发布单位未选择（companyId 解析结果为空） → save() 首先提示「请选择发布单位」并 return，不进入字段取值与保存请求环节。（`src/views/database/productLib/productLibEdit.vue#L95-L96`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：产品字段渲染、答案回填与必填校验能力都在共享组件 form-list 内（内部关联 19 条接口，如 getDataList / userFields / companyFields），本页只以 getAnswer(false)（hasVerify=false）收集答案、必填校验被跳过，仅读取 status / data；发布单位候选由 search-company 的 remoteMethod 内部调用 getSearchCompanyList 拉取，这两处内部链路未在本页 callId 覆盖范围内展开。（`src/views/database/productLib/productLibEdit.vue#L17-L24`, `src/components/xhyForm/formList.vue#L2109-L2114`, `src/components/util/searchCompany.vue#L65-L89`）
