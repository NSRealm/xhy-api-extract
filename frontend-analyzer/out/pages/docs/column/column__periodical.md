# `/column/periodical` — 平台版块 > 会刊专栏

- **`pageId`**：`column__periodical` · **菜单域**：`column` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/column/periodical/periodical.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2814-L2821`

## 一、页面概览

「会刊专栏」页（/column/periodical，左侧菜单「平台版块 -> 会刊专栏」）用于配置协会官网会刊栏目：三个折叠面板分别维护期刊顶部（关联会刊、标题、关联信息收集问卷、富文本期刊简介）、会刊列表（列表标题、会刊分类）与文章列表（两个文章栏目名称及级联栏目标识）。左侧菜单显隐由后端返回的菜单路径在 permission.js 第 42–44 行动态重算，路由本身要求登录但不按菜单路径拦截 URL 直达。首屏按源码顺序发起分类列表、文章栏目树、会刊专栏详情三次请求，并依据详情回填的 topPeriodicalId / infoQuestionId 条件补拉会刊标题与问卷标题；点击「保存」时先用 fullTask.setCosUrl 把富文本简介转存 COS，再调用 /admin/periodicalList/addOrUpdate 落库。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「平台版块 -> 会刊专栏」进入 /column/periodical；路由表未声明静态隐藏，登录管理员也可直接在地址栏访问该路径。
- **URL 参数**：无路由 query / params 读取（bundle queryParamsRead=[]，页面全部状态来自 /admin/periodicalList/getDetail 与各下拉接口）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/column/periodical`） · 静态隐藏：`False`
- 路由表只声明了 title「会刊专栏」，既没有 meta.hidden 也没有 meta.adminPerm（src/router/index.js#L2814-L2821）
- 左侧菜单最终显隐由 permission.js 第 42–44 行按后端返回的 role 重算：无 meta.adminPerm 时 child.meta.hidden = !checkPathExistence(role, route[i].path, path)，即后端返回该菜单路径时显示、未返回时隐藏；该重算只作用于左侧导航，不影响路由注册与页面渲染

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 数组内：permission.js 第 158 行先放行 whiteList，随后第 160–168 行在缺少 getShId() / getAdminId() / getAuthorization() 时 next({path: '/login', query}) 重定向，因此本路由必须登录后访问
- 登录后 loadChamberRoutes() 通过 router.addRoutes 把异步路由全量注册；beforeEach 只在第 173–176 行按 to.matched[].meta.adminPerm 做管理员级别拦截，本路由没有 adminPerm，因此不按 res.path 拦截 URL 直达

### 2.3 页内控件门控（`uiElementGuards`）
- 首屏只展开「期刊顶部」：el-collapse 的 v-model 为 activeNames，data 初值 ['1', '4', '5']（第 104 行），而三个 el-collapse-item 的 name 实为 "1" / "2" / "3"（第 4、36、51 行），初值里的 4、5 没有对应面板
- 「保存」按钮没有 v-if / :disabled 守卫，但带 v-prevent-re-click（第 74 行）：该全局指令（src/common/vueUtils.js#L21-L32）在点击后把元素 disabled 置 true，默认 1000ms 后恢复，期间重复点击无效
- 「选择会刊」「选择信息收集」是 filterable + remote 下拉，输入即触发 :remote-method="searchPeriodical" / :remote-method="searchQuestion"，并分别以 :loading="pLoading" / :loading="qLoading" 显示加载中（第 7–8、19–20 行）
- 「选择会刊类型」下拉固定含写死的「全部」（:value="0"）加 journalTypeList 中 type=4 的分类（第 43–46 行）；「文章栏目一/二」由 el-cascader 绑定 categoryOptions，props 为 { value: 'categorySn', label: 'categoryName', children: 'list' }（第 56–59、64–67 行）
- 「期刊简介」为共享富文本组件 Editor（135Editor，id="topDesc"，:config-height="693"）以 v-model="topDesc" 双向绑定（第 30 行），页面层不做必填校验

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：8 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 8 条接口全部命中后端契约（7 条归属 xhy-api、1 条 newsCategoryList 归属 xhy-info-service），均受 Spring Security AuthenticationFilter + TokenAuthenticationManager 的 Bearer Token 校验；全局 Axios 封装在参数未含 shId 时自动注入（本页各调用均显式传 $getShId()），并在发包前计算 MD5 签名与 signTimeStamp 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 中第一个语句调用 getJournalTypeList()（未 await），以 {shId: this.$getShId(), page: 1, size: 0, type: 4} 请求会刊分类列表，回调里写入 journalTypeList。（覆盖 `callId`: column__periodical__c006__classificationList）；结果：该请求未加 await：它与随后的 getCategoryOptions 请求近乎同时发起、互不阻塞，第三个 getDetail 请求要等 getCategoryOptions 完成后才发起；响应异步回填「选择会刊类型」下拉，errno!==0 时在 .then 回调里 $message.warning(res.errmsg) 并跳过赋值。 （证据：`src/views/column/periodical/periodical.vue#L130-L134`, `src/views/column/periodical/periodical.vue#L228-L240`）
2. **[created]** 条件：无条件 → 紧接着 await getCategoryOptions()：以 {shId: this.$getShId(), branchId: this.branchIdMixin} 请求文章栏目树（branchId 来自 mixin 的 getLocal('branchId') * 1），成功后写入 categoryOptions。（覆盖 `callId`: column__periodical__c007__newsCategoryList）；结果：该请求被 await，完成后才继续 getDetail；errno!==0 时 $message.warning(res.errmsg) 并直接 return，categoryOptions 保持空数组。 （证据：`src/views/column/periodical/periodical.vue#L132`, `src/views/column/periodical/periodical.vue#L242-L246`, `src/common/mixin.js#L25`）
3. **[created]** 条件：无条件 → await getDetail()：以 {shId: this.$getShId()} 请求会刊专栏配置详情，回填 id、topPeriodicalId、topTitle、infoQuestionId、periodicalListTitle、periodicalTagId、articleConfig；topDesc 经 await fullTask.getHtmlStr(res.topDesc) 解析（值是 COS 文本地址时先下载文本），articleConfig 中 sn 按每 2 位一段前缀还原成 el-cascader 路径数组。（覆盖 `callId`: column__periodical__c001__periodicalListGetDetail）；结果：三个面板全部回填，categorySnOptions1/2 按 sn 前缀还原；errno!==0 时 $message.warning(res.errmsg) 并中断，后续条件补拉与全部回填都不执行。 （证据：`src/views/column/periodical/periodical.vue#L136-L174`, `src/views/column/periodical/periodical.vue#L148`, `src/utils/fullInput.js#L56-L68`）
4. **[created]** 条件：仅在 res.topPeriodicalId 非空时（getDetail 第 145 行 this.topPeriodicalId && this.getJournalDetail()） → 以 {id: this.topPeriodicalId, shId: this.$getShId()} 反查该会刊标题，并用单个元素构造 pList，使「选择会刊」下拉回显名称而非 ID；该调用未 await。（覆盖 `callId`: column__periodical__c002__getJournalDetail）；结果：pList = [{id: this.topPeriodicalId, title: res?.data?.title || ''}]；标题取不到时兜底为空串，但该项仍会回填。 （证据：`src/views/column/periodical/periodical.vue#L145`, `src/views/column/periodical/periodical.vue#L176-L185`）
5. **[created]** 条件：仅在 res.infoQuestionId 非空时（getDetail 第 151 行 this.infoQuestionId && this.getQuestionDetail()） → 以 {shId: this.$getShId(), id: this.infoQuestionId} 请求问卷（信息收集）详情，取 data.title 构造单元素 qList 供「选择信息收集」回显；该调用未 await。（覆盖 `callId`: column__periodical__c003__detailList）；结果：qList = [{id: this.infoQuestionId, title: res?.data?.title || ''}]；标题取不到时兜底为空串。 （证据：`src/views/column/periodical/periodical.vue#L151`, `src/views/column/periodical/periodical.vue#L187-L197`）

## 四、用户核心交互流

### 保存会刊专栏配置（`flow_save_periodical`）
- **触发入口**：`保存` / `@click="confirmUpdate()"`（`src/views/column/periodical/periodical.vue#L74`）
- **前置条件**：按钮无前置校验，会刊、标题、信息收集、简介是否为空由后端判断；v-prevent-re-click 在点击后 1000ms 内禁用按钮，防重复提交
  1. 条件：无条件 → confirmUpdate 先组装 params：topPeriodicalId、topTitle、topDesc、infoQuestionId、periodicalListTitle、periodicalTagId、articleConfig（固定两项 {title: categoryName1/2 || '', sn: categorySnOptions1/2.at(-1) || ''}）、id: this.id || null、shId: this.$getShId()。 → 结果：得到待提交参数；新建时 id 为 null、已存在时带原 id，接口据此决定新增或更新；articleConfig 恒为两项，第二栏为空时 title/sn 为空串。 （`src/views/column/periodical/periodical.vue#L248-L269`）
  2. 条件：仅在 topDesc 非空、不是已存的 .txt/COS 地址、且与上次内容不同时（fullTask.setCosUrl 内部 isFullInputTxtFile 与 oldDataMap 判断） → await fullTask.setCosUrl(params.topDesc) 把富文本正文上传为 COS 文本文件，并用返回的 COS 地址覆盖 params.topDesc；空串直接返回空串、不发起上传。 → 结果：topDesc 由 HTML 正文变为 COS 文本地址，与后端存址方式对齐；内容与上次一致时复用旧地址，不重复上传。 （`src/views/column/periodical/periodical.vue#L270`, `src/utils/fullInput.js#L88-L104`）
  3. 条件：无条件 → await periodicalListAddOrUpdate(params) 提交（POST /admin/periodicalList/addOrUpdate，application/json）。（`callId`: column__periodical__c008__periodicalListAddOrUpdate） → 结果：按 errno 用 $message.success / $message.warning 显示 res.errmsg；页面不跳转、不重新拉详情，仍停留本页可继续修改。 （`src/views/column/periodical/periodical.vue#L272-L273`）

### 远程搜索并选择关联会刊（`flow_search_periodical`）
- **触发入口**：`选择会刊（下拉远程搜索）` / `:remote-method="searchPeriodical"`（`src/views/column/periodical/periodical.vue#L7-L8`）
- **前置条件**：下拉为 filterable + remote，输入关键字即触发远程搜索，无需先展开面板；关键字为空时 title 传 null，仍只请求第 1 页
  1. 条件：无条件 → searchPeriodical(title)：pLoading 置 true，以 {shId: this.$getShId(), title: title || null, page: 1} 请求会刊列表，成功返回后 pLoading 置 false 并用 data.list 覆盖 pList。（`callId`: column__periodical__c004__getJournalList） → 结果：下拉候选变为远程搜索到的会刊（只取第 1 页 page=1，未传 limit，每页条数取后端默认）；请求期间下拉显示 loading。 （`src/views/column/periodical/periodical.vue#L199-L210`）

### 远程搜索并选择关联信息收集问卷（`flow_search_question`）
- **触发入口**：`选择信息收集（下拉远程搜索）` / `:remote-method="searchQuestion"`（`src/views/column/periodical/periodical.vue#L19-L20`）
- **前置条件**：固定只查已发布（publishStatus: 1）、type: 4 的问卷，且 limit 固定 20、只取第 1 页
  1. 条件：无条件 → searchQuestion(title)：qLoading 置 true，以 {shId: this.$getShId(), title: title || null, page: 1, publishStatus: 1, limit: 20, type: 4} 请求问卷列表，成功返回后 qLoading 置 false 并用 data.list 覆盖 qList。（`callId`: column__periodical__c005__questionList） → 结果：下拉候选只含 type=4 且已发布的问卷，最多 20 条；请求期间显示 loading。 （`src/views/column/periodical/periodical.vue#L212-L226`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `column__periodical__c001__periodicalListGetDetail` | 初始化/加载 | `GET /admin/periodicalList/getDetail` | `fde83416ccc0345ada3a33da2f8b0a259bf6aa428d7acbeb5e089c1044fbb7ce` | - | `src/views/column/periodical/periodical.vue#L138` |
| `column__periodical__c002__getJournalDetail` | 初始化/加载 | `GET /admin/periodical/getDetail` | `e3c1c78eb5010fab834d723e34f5a6fc227c20f86e8f09c822fc077bbc007b36` | - | `src/views/column/periodical/periodical.vue#L177-L180` |
| `column__periodical__c003__detailList` | 初始化/加载 | `GET /admin/questionnaire/questionnaireDetail` | `c883c0c0575ef23f1ca3bc79e087dcc52dcdbfb34be8ebe36b87a430c7e3199f` | - | `src/views/column/periodical/periodical.vue#L188-L191` |
| `column__periodical__c004__getJournalList` | searchPeriodical | `GET /admin/periodical/getList` | `f095c5ef300dec67f2b403f1c449cab12ba9ac76f98e5483f6ff476cb1aec287` | - | `src/views/column/periodical/periodical.vue#L207` |
| `column__periodical__c005__questionList` | searchQuestion | `GET /admin/questionnaire/questionnaireList` | `382f333a5b3255a52f0bb4ab91334dcdb5c85ad2cbfdf8769318d72dd76b22af` | - | `src/views/column/periodical/periodical.vue#L222` |
| `column__periodical__c006__classificationList` | getJournalTypeList | `GET /admin/classification/getList` | `965f01305ce57eca1eed12ea263c3adaeace41e3e5ee142ae1e3a17804b2c62b` | - | `src/views/column/periodical/periodical.vue#L236` |
| `column__periodical__c007__newsCategoryList` | getCategoryOptions | `GET /admin/infoApp/category/categoryList` | `ccf783395dc51fb1808de0d85041086b85fe6b8c15f8f66695d149002b4ee1a4` | - | `src/views/column/periodical/periodical.vue#L243` |
| `column__periodical__c008__periodicalListAddOrUpdate` | 保存 | `POST /admin/periodicalList/addOrUpdate` | `5ac829cc5b1443e16250cc857520a26c3c8ef67b3006cdc8e93843ac3f82d2a9` | - | `src/views/column/periodical/periodical.vue#L272` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `column__periodical__c001__periodicalListGetDetail` | `data.id` | `id` | 是 | - | `src/views/column/periodical/periodical.vue#L141` |
| `column__periodical__c001__periodicalListGetDetail` | `data.topPeriodicalId` | `topPeriodicalId` | 是 | - | `src/views/column/periodical/periodical.vue#L143` |
| `column__periodical__c001__periodicalListGetDetail` | `data.topTitle` | `topTitle` | 是 | - | `src/views/column/periodical/periodical.vue#L147` |
| `column__periodical__c001__periodicalListGetDetail` | `data.topDesc` | `topDesc` | 是 | - | `src/views/column/periodical/periodical.vue#L148` |
| `column__periodical__c001__periodicalListGetDetail` | `data.infoQuestionId` | `infoQuestionId` | 是 | - | `src/views/column/periodical/periodical.vue#L150` |
| `column__periodical__c001__periodicalListGetDetail` | `data.periodicalListTitle` | `periodicalListTitle` | 是 | - | `src/views/column/periodical/periodical.vue#L153` |
| `column__periodical__c001__periodicalListGetDetail` | `data.periodicalTagId` | `periodicalTagId` | 是 | - | `src/views/column/periodical/periodical.vue#L154` |
| `column__periodical__c001__periodicalListGetDetail` | `data.articleConfig` | `articleConfig` | 是 | - | `src/views/column/periodical/periodical.vue#L156` |
| `column__periodical__c002__getJournalDetail` | `data.title` | `title` | 是 | - | `src/views/column/periodical/periodical.vue#L183` |
| `column__periodical__c003__detailList` | `data.title` | `title` | 是 | - | `src/views/column/periodical/periodical.vue#L195` |
| `column__periodical__c004__getJournalList` | `data.list` | `list` | 是 | - | `src/views/column/periodical/periodical.vue#L209` |
| `column__periodical__c005__questionList` | `data.list` | `list` | 是 | - | `src/views/column/periodical/periodical.vue#L225` |
| `column__periodical__c006__classificationList` | `data.list` | `list` | 是 | - | `src/views/column/periodical/periodical.vue#L238` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__135Editor`（`src/components/135Editor.vue`，确定性：`confirmed`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__135Editor`：「期刊简介」由共享富文本组件 Editor（src/components/135Editor.vue，tagName=Editor）承载编辑，内容通过 v-model="topDesc" 与页面双向绑定，保存前再由 fullTask.setCosUrl 转存 COS 文本地址。（`src/views/column/periodical/periodical.vue#L30`, `src/views/column/periodical/periodical.vue#L270`）
- **[file_upload_cos]** `fullTask.setCosUrl → uploadRichTextContent（COS 富文本文本文件）`：点击「保存」且 topDesc 非空、非已存 COS 地址、且与上次内容不同时，把 HTML 正文上传为 COS 文本文件并将 topDesc 替换为地址；相同内容复用 oldDataMap 中的旧地址，不重复上传。（`src/utils/fullInput.js#L88-L104`, `src/views/column/periodical/periodical.vue#L270`）
- **[api_mutation]** `/admin/periodicalList/addOrUpdate`：保存会刊专栏配置：id 为空时新增、非空时按 id 更新，同时写入 topDesc 的 COS 地址与 articleConfig 两个文章栏目配置。（`src/views/column/periodical/periodical.vue#L248-L273`）

- **边界/异常**：getDetail 返回 errno !== 0 → $message.warning(res.errmsg) 后直接 return，id / topPeriodicalId / topTitle 等全部保持 data() 默认空值，各面板表单字段为空，且不会触发 topPeriodicalId / infoQuestionId 的条件补拉。（`src/views/column/periodical/periodical.vue#L137-L140`, `src/views/column/periodical/periodical.vue#L141-L156`）
- **边界/异常**：详情中 topPeriodicalId 为空（尚未关联会刊） → 第 145 行短路条件不成立，不调用 /admin/periodical/getDetail，pList 保持空数组，「选择会刊」下拉无已选标题。（`src/views/column/periodical/periodical.vue#L143-L145`）
- **边界/异常**：详情中 infoQuestionId 为空 → 第 151 行条件不成立，不调用 /admin/questionnaire/questionnaireDetail，qList 保持空数组，信息收集下拉为空。（`src/views/column/periodical/periodical.vue#L150-L151`）
- **边界/异常**：getJournalTypeList 返回 errno !== 0 → $message.warning(res.errmsg) 后 return，journalTypeList 保持空数组，「选择会刊类型」下拉只剩写死的「全部」选项。（`src/views/column/periodical/periodical.vue#L236-L239`）
- **边界/异常**：articleConfig 只有一项或为空数组 → 第二个栏目按可选链兜底：categoryName2 = this.articleConfig[1]?.title || ''，sn 同理为空串；提交时 articleConfig 仍固定两项，第二项 title/sn 为空串。（`src/views/column/periodical/periodical.vue#L156-L173`, `src/views/column/periodical/periodical.vue#L258-L264`）
- **边界/异常**：topDesc 为空字符串 → fullTask.setCosUrl 第 89 行 if (!str) return '' 直接返回空串，不上传 COS，提交的 topDesc 为空串。（`src/views/column/periodical/periodical.vue#L270`, `src/utils/fullInput.js#L88-L91`）
- **边界/异常**：接口请求在网络/HTTP 层失败（axios 拦截器进入 error 分支，而不是返回 errno!==0 的业务失败） → 请求不会返回可判断的 {errno, errmsg, data} 业务响应（HTTP 401/556 由全局拦截器转 handleSessionExpiration 登出并跳登录）；本页各 async 方法均无 try/catch 兜底：searchPeriodical / searchQuestion 的 pLoading / qLoading 不会被复位为 false，confirmUpdate 中 await 之后的 $message.success / warning 都不执行，created 里 await getCategoryOptions() 失败还会使 getDetail 不再发起；这些 rejection 无人捕获，getJournalTypeList 的 .then 链同样没有 .catch。（`src/views/column/periodical/periodical.vue#L130-L134`, `src/views/column/periodical/periodical.vue#L200-L210`, `src/views/column/periodical/periodical.vue#L212-L226`, `src/views/column/periodical/periodical.vue#L228-L240`, `src/views/column/periodical/periodical.vue#L248-L273`, `src/plugins/axios.js#L177-L196`）

## 八、待核实项与不确定性

- **[other]**（`refId=None`）：共享富文本组件 135Editor（Editor）的内部实现（工具栏、图片/素材上传等）未在本页切片展开；本页只通过 v-model 绑定 topDesc，并在保存前用 fullTask.setCosUrl 把正文转存为 COS 文本地址。（`src/views/column/periodical/periodical.vue#L30`, `src/views/column/periodical/periodical.vue#L270`）
- **[runtime_dependent]**（`refId=None`）：fullTask.getHtmlStr 在 topDesc 是 COS 地址时会实际下载文本文件再解析，耗时取决于文件大小；下载失败时的返回值由该工具内部决定，页面层未做二次判断。（`src/views/column/periodical/periodical.vue#L148`, `src/utils/fullInput.js#L56-L68`）
