# `/new/infoQueryContent` — 信息发布 > 信息查询内容

- **`pageId`**：`new__infoQueryContent` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/infoQuery/infoQueryContent.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L756-L763`

## 一、页面概览

「信息查询内容」页（/new/infoQueryContent）位于「信息发布 -> 信息查询内容」，是某个信息查询模板已提交结果的浏览与维护页：按 query 中的 formId 取表单字段作为动态列，按 infoId 取检索条件，支持按条件查询、行内编辑与删除。左侧菜单显隐完全由后端返回的 res.path 动态重算，但路由不按菜单路径拦截 URL 直达、也无 meta.adminPerm 限制，未登录一律重定向 /login。首屏在 created 中依次 await 表单字段、检索条件与首屏查询三个请求（串行、无并发），写操作走 /admin/infoApp/infoQuery/updateInfoSet 与 /admin/infoApp/infoQuery/deleteInfoSet。本页无共享组件、无全局抽屉、无跨页跳转。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「信息发布 -> 信息查询内容」进入 /new/infoQueryContent；实际业务入口是「信息查询」列表页（/new/infoQueryList）行内「内容」按钮 gotoInfoList(row)，携带 formId/infoId/title 跳转而来。
- **URL 参数**：formId=表单 ID（$route.query.formId，用于 FormUtils.getFirstFieldList 拉取表单字段元数据以生成表格动态列与编辑弹窗表单项）；infoId=信息查询模板 ID（$route.query.infoId，作为 getConditions 的 subjectId，并转为 Number 后作为 searchByCondition 的 infoId）；title=页面标题与信息查询名称（$route.query.title，直接渲染在页面顶部 <div>{{title}}</div>）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/infoQueryContent`） · 静态隐藏：`False`
- 路由在 asyncRouterMap 中声明，staticHidden: false，且未配置 meta.adminPerm、不在 permission.js 的硬编码隐藏名单内
- 左侧菜单显隐在 permission.js 第 42–44 行的 getAddRoute 中按后端返回的 res.path 动态重算：child.meta.hidden = child.meta.adminPerm ? getCurrentAdminLevel() < child.meta.adminPerm || !!child.meta.hidden : !checkPathExistence(role, route[i].path, path)；本路由无 adminPerm，退化为 !checkPathExistence——后端返回 /new/infoQueryContent 时左侧菜单显示，未返回时隐藏

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 第 135 行的 whiteList（仅 /printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）内，进入前须通过登录态校验；缺少 shId/adminId/Authorization 时 next({path: '/login', query}) 重定向
- 登录后动态路由由 router.addRoutes 全量注册；beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截（本路由无 adminPerm，adminPermGuardLevel 为 null），不依据后端返回的 res.path 决定 URL 直达是否放行，也无 proRouter 物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部检索表单项按字段元数据动态渲染：v-if="item.fieldType === 2 ||item.fieldType === 0" 与 v-if="item.fieldType === 5" 渲染文本框，v-else-if="item.fieldType === 4" 渲染日期选择器，v-else-if="item.fieldType === 1" 渲染下拉（选项 label=optionItem.level、value=optionItem.id）；placeholder 按 Number(item.searchType) ? '精准匹配' : '模糊匹配' 切换
- 表格整块受 v-if="searchIng" 控制：仅在首次 searchByCondition 成功（searchIng = true）后才渲染表格、分页以及行内「编辑」「删除」按钮
- 表格列由 fieldList 动态生成（el-table-column :prop=column.prop :label=column.fieldName），单元格值取 row.answer[column.id]；序号列为 $index + 1 + (page - 1) * size
- 「编辑信息」弹窗（title=编辑信息、width=700px、center、:close-on-click-modal="false"）内表单项按 column.paramType 渲染：'input' 且 !column.regEx 为文本、'input' 且 column.regEx 为数字、'date' 为日期、'select' 为下拉（label=optionItem.t、value=String(optionItem.id)）、'inputNum' 为数字输入
- 页面顶部标题直接渲染 $route.query.title，无默认值回退

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 4 条 xhy-api / xhy-info-service 后端接口契约（/admin/fieldSearch/conditions、/admin/infoApp/infoQuery/searchByCondition、/admin/infoApp/infoQuery/updateInfoSet、/admin/infoApp/infoQuery/deleteInfoSet），均需通过 Spring Security AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装自动注入 shId / branchId 公共参数并附加 MD5 sign 与 signTimeStamp 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（formId 为空时 FormUtils.getFirstFieldList 直接返回空数组并打印控制台错误，不发包） → 从 this.$route.query 解构 formId/infoId/title 并写入 data，然后 await this.getFieldList()：调用 FormUtils.getFirstFieldList({formId: this.formId})，经 getFormPageList 内部调用 src/api/xhyForm.js#pageWithAnswer（/admin/form/pageWithAnswer）拉取表单第一页字段元数据。本步与后续两步均带 await，三次请求串行、无并发。；结果：this.fieldList 得到字段定义（id/prop/fieldName/paramType/option），决定表格动态列与编辑弹窗渲染哪些控件；formId 缺失时 fieldList 为空数组。 （证据：`src/views/infoQuery/infoQueryContent.vue#L121-L132`, `src/utils/formUtils.js#L85-L93`, `src/utils/formUtils.js#L139-L166`）
2. **[created]** 条件：无条件（仅在步骤 1 的 await 完成后执行） → await this.getSearchList()：以 {subjectId: this.infoId, subjectType: 17, shId: getShId()} 调用 getConditions 拉取该信息查询模板的可检索字段；若 res.errno !== 0 则 this.$message.warning(res.msg) 并 return，不覆盖 searchFields。（覆盖 `callId`: new__infoQueryContent__c001__getConditions）；结果：searchFields 填充为检索条件数组（fieldName/fieldType/searchType/required/options/keyword/optionId），决定顶部检索表单渲染成文本框、下拉还是日期控件。 （证据：`src/views/infoQuery/infoQueryContent.vue#L134-L142`, `src/views/infoQuery/infoQueryContent.vue#L6-L22`）
3. **[created]** 条件：无条件（仅在步骤 2 的 await 完成后执行） → await this.onSearch() 执行首屏默认查询：遍历 searchFields 做必填校验并统计 nullKeyword，全部条件为空时把深拷贝后的 body 置为 []，再以 {page: this.page, size: this.size, infoId: Number(this.infoId), shId: getShId(), body} 调用 searchByCondition。（覆盖 `callId`: new__infoQueryContent__c002__searchByCondition）；结果：total = Number(res?.data?.total || 0)、list 由 res.data.list 逐条把 result 映射为 answer；searchIng 置 true，表格区块（含编辑/删除按钮）与分页渲染。 （证据：`src/views/infoQuery/infoQueryContent.vue#L143-L180`, `src/views/infoQuery/infoQueryContent.vue#L30-L31`）

## 四、用户核心交互流

### 按检索条件查询信息结果（`flow_search_by_condition`）
- **触发入口**：`查询` / `@click="onSearch"`（`src/views/infoQuery/infoQueryContent.vue#L24-L26`）
- **前置条件**：必填校验：required 为真且 (item.fieldType === 2 || item.fieldType === 4) 的字段 keyword 为空、或 required 为真且 item.fieldType === 1 的字段 optionId 为空时，提示「必填项不能为空!」并中止本次查询；全部条件为空不会中止：nullKeyword 为 true 时 body 被替换为空数组，等价于不带条件查询
  1. 条件：无条件 → 遍历 searchFields 完成必填校验与 nullKeyword 统计，把 searchFields 深拷贝为 body（全空时置为 []），组装 {page, size, infoId, shId, body} 后调用 searchByCondition。（`callId`: new__infoQueryContent__c002__searchByCondition） → 结果：res.errno !== 0 时 this.$message.warning(res.errmsg) 并 return；成功时覆盖 total/list 与 searchIng = true，表格按当前 page/size 展示结果。 （`src/views/infoQuery/infoQueryContent.vue#L143-L180`, `src/views/infoQuery/infoQueryContent.vue#L24-L26`）

### 打开行内编辑弹窗（`flow_open_edit_dialog`）
- **触发入口**：`编辑` / `@click="infoQueryFieldEdit(scope.row)"`（`src/views/infoQuery/infoQueryContent.vue#L52-L55`）
- **前置条件**：searchIng 为 true（行内按钮位于 v-if="searchIng" 的表格区块内）
  1. 条件：无条件 → infoQueryFieldEdit(row) 先把 infoObj 置空，再 Object.assign({}, row) 覆盖为当前行数据（含 answer），并置 updateVis = true 打开「编辑信息」弹窗。 → 结果：弹窗按 fieldList 与 column.paramType 渲染表单项，初始值为 infoObj.answer[column.id]，可修改后提交。 （`src/views/infoQuery/infoQueryContent.vue#L189-L193`, `src/views/infoQuery/infoQueryContent.vue#L62-L83`）

### 提交信息查询结果修改（`flow_update_result`）
- **触发入口**：`确 定` / `@click="handleUpdate"`（`src/views/infoQuery/infoQueryContent.vue#L79-L80`）
- **前置条件**：编辑弹窗已打开（updateVis = true）；弹窗 :close-on-click-modal="false"，点击遮罩不会关闭；无前端表单校验：el-form 未设置 rules，也未调用 validate，空答案会直接提交
  1. 条件：无条件 → 以 {infoId: this.infoObj.infoId, id: this.infoObj.id, idx: this.infoObj.idx, infoResult: this.infoObj.answer, shId: getShId()} 调用 updateInfoSet。（`callId`: new__infoQueryContent__c003__updateInfoSet） → 结果：res.errno !== 0 时 this.$message.warning(res.msg) 并 return，弹窗保持打开、列表不变。 （`src/views/infoQuery/infoQueryContent.vue#L194-L203`）
  2. 条件：仅在 updateInfoSet 返回 errno === 0 时 → 提示「修改成功!」、置 updateVis = false 关闭弹窗，并 await this.onSearch() 用当前检索条件与分页重新查询刷新列表。（`callId`: new__infoQueryContent__c002__searchByCondition） → 结果：列表与 total 按最新数据刷新；若刷新请求返回 errno !== 0 则 warning(res.errmsg)，列表保持旧数据。 （`src/views/infoQuery/infoQueryContent.vue#L204-L206`）

### 取消编辑弹窗（`flow_cancel_edit`）
- **触发入口**：`取 消` / `@click="updateVis = false"`（`src/views/infoQuery/infoQueryContent.vue#L81`）
- **前置条件**：编辑弹窗已打开
  1. 条件：无条件 → 直接置 updateVis = false 关闭「编辑信息」弹窗，不发起任何请求、也不重置 infoObj。 → 结果：弹窗关闭，列表数据保持不变。 （`src/views/infoQuery/infoQueryContent.vue#L81`, `src/views/infoQuery/infoQueryContent.vue#L62-L63`）

### 删除一条信息查询结果（`flow_delete_result`）
- **触发入口**：`删除` / `@click="handleDelete(scope.row)"`（`src/views/infoQuery/infoQueryContent.vue#L52-L55`）
- **前置条件**：searchIng 为 true（删除按钮位于 v-if="searchIng" 的表格操作列内）；二次确认：this.$confirm('确认删除该条记录?', '提示', {confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'})
  1. 条件：仅在 $confirm 被确认（未 reject）时 → 以 {id: row.id} 调用 deleteInfoSet——该函数由 http.resFn 包裹 http.post：errno === 0 时 resolve 出 res.data，errno !== 0 时先 warning(res.errmsg) 再 reject 整个响应对象，因此调用方在 await 处拿不到 envelope，失败只能落到 catch。（`callId`: new__infoQueryContent__c004__deleteInfoSet） → 结果：业务成功时继续执行下一步；errno !== 0 时 resFn 已先行 warning 提示失败并 reject，后续「删除成功!」与刷新都不会执行。 （`src/views/infoQuery/infoQueryContent.vue#L208-L222`, `src/api/cert.js#L436-L437`, `src/plugins/axios.js#L264-L285`）
  2. 条件：仅在 deleteInfoSet resolve（http.resFn 判定 errno === 0）时 → 提示「删除成功!」，并 await this.onSearch() 用当前检索条件与分页重新查询刷新列表。（`callId`: new__infoQueryContent__c002__searchByCondition） → 结果：列表与 total 刷新为重新查询结果；若刷新的 searchByCondition 返回 errno !== 0 则 warning(res.errmsg) 并保留旧列表（deleteInfoSet 失败分支不会走到这里，见上一步）。 （`src/views/infoQuery/infoQueryContent.vue#L215-L219`）

### 翻页与切换每页条数重新查询（`flow_paging`）
- **触发入口**：`分页组件（页码 / 每页条数）` / `@size-change="handleSizeChange" @current-change="handleCurrentChange"`（`src/views/infoQuery/infoQueryContent.vue#L58-L60`）
- **前置条件**：首次查询已成功（searchIng 为 true，分页组件位于该区块内）
  1. 条件：无条件 → handleCurrentChange(val) 把 page = val 后调用 onSearch()；handleSizeChange() 不接收参数，先把 page 重置为 1（size 已由 :page-size.sync 更新）再调用 onSearch()。（`callId`: new__infoQueryContent__c002__searchByCondition） → 结果：以新的 page/size 重新调用 searchByCondition 并覆盖 total/list。 （`src/views/infoQuery/infoQueryContent.vue#L58-L60`, `src/views/infoQuery/infoQueryContent.vue#L181-L188`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `new__infoQueryContent__c001__getConditions` | getSearchList | `GET /admin/fieldSearch/conditions` | `838857a75538347239d1653e3c3872bcffa4f29a69eda183553a4cc3143ab43b` | - | `src/views/infoQuery/infoQueryContent.vue#L135-L139` |
| `new__infoQueryContent__c002__searchByCondition` | 查询 | `POST /admin/infoApp/infoQuery/searchByCondition` | `380a520253590cdf0877d6c3fd73e94bdbc994d1b594d8970542d6b6fa436b39` | - | `src/views/infoQuery/infoQueryContent.vue#L164` |
| `new__infoQueryContent__c003__updateInfoSet` | 确 定 | `POST /admin/infoApp/infoQuery/updateInfoSet` | `8283ac763571bdd3ee6943cbdda12f9788ee0ca060042d539154598d109cde05` | - | `src/views/infoQuery/infoQueryContent.vue#L202` |
| `new__infoQueryContent__c004__deleteInfoSet` | 删除 | `POST /admin/infoApp/infoQuery/deleteInfoSet` | `1be573d43f2d7b22063cf9f4ffc61cc0b612e1803d6d8870538ac8fd7a5d9f14` | - | `src/views/infoQuery/infoQueryContent.vue#L215-L217` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `new__infoQueryContent__c002__searchByCondition` | `data.total` | `total` | 是 | - | `src/views/infoQuery/infoQueryContent.vue#L166` |
| `new__infoQueryContent__c002__searchByCondition` | `data.list` | `list` | 是 | - | `src/views/infoQuery/infoQueryContent.vue#L167` |

## 六、共享组件与跨页跳转


## 七、副作用与异常边界

- **[api_mutation]** `/admin/infoApp/infoQuery/updateInfoSet`：「确定」提交后按 {infoId, id, idx, infoResult, shId} 覆盖单条信息查询结果的答案，成功后强制重新查询列表。（`src/views/infoQuery/infoQueryContent.vue#L194-L206`）
- **[api_mutation]** `/admin/infoApp/infoQuery/deleteInfoSet`：「删除」经二次确认后按 {id} 删除单条信息查询结果；deleteInfoSet 走 http.resFn，errno !== 0 时先 warning(res.errmsg) 再 reject，由 handleDelete 的 catch 兜住（e 非 'cancel' 故 console.error），只有业务成功才提示「删除成功!」并刷新列表。（`src/views/infoQuery/infoQueryContent.vue#L208-L222`, `src/api/cert.js#L436-L437`）
- **[other]** `组件内 data 状态（searchFields/list/total/page/size/searchIng/infoObj）`：本页不写 Vuex、不写 Storage、不挂全局抽屉、无跨页跳转与共享组件；所有状态变更都发生在本组件 data 内，查询与写操作后通过 onSearch 覆盖 list/total。（`src/views/infoQuery/infoQueryContent.vue#L99-L120`, `src/views/infoQuery/infoQueryContent.vue#L166-L179`）

- **边界/异常**：检索条件全部为空（nullKeyword 为 true） → 不会提示「必须存在一项有效的搜索条件!」（该 return 已被注释），而是把 body 置为空数组后照常发起 searchByCondition，等价于无条件下分页查询。（`src/views/infoQuery/infoQueryContent.vue#L150-L156`）
- **边界/异常**：getConditions 返回 errno !== 0 → this.$message.warning(res.msg) 并 return，searchFields 保持 []，顶部检索区仅剩「查询」按钮，且后续首屏查询以空 body 发请求。（`src/views/infoQuery/infoQueryContent.vue#L140-L141`, `src/views/infoQuery/infoQueryContent.vue#L5-L27`）
- **边界/异常**：searchByCondition 返回 errno !== 0 → warning(res.errmsg) 后 return，total/list 不更新、searchIng 保持原值：首屏查询失败时 searchIng 仍为 false（表格区块与编辑/删除按钮不渲染），已有结果后再次查询失败则保留旧列表与已渲染的表格。（`src/views/infoQuery/infoQueryContent.vue#L165`, `src/views/infoQuery/infoQueryContent.vue#L30-L31`）
- **边界/异常**：URL 未携带 formId（或 formId 为空字符串） → FormUtils.getFirstFieldList 打印「getFirstFieldList---获取表单没有formId」并返回 []，fieldList 为空 → 表格只渲染序号列与操作列、编辑弹窗没有任何表单项，但查询与删除仍可用。（`src/utils/formUtils.js#L85-L93`, `src/views/infoQuery/infoQueryContent.vue#L38-L46`, `src/views/infoQuery/infoQueryContent.vue#L65-L76`）
- **边界/异常**：deleteInfoSet 业务失败（errno !== 0） → deleteInfoSet 由 http.resFn 包裹，先 warning(res.errmsg) 再 reject(res)；reject 落入 handleDelete 的 catch（e 为响应对象而非 'cancel'，故 console.error 打印），不会提示「删除成功!」也不会重新查询列表。（`src/views/infoQuery/infoQueryContent.vue#L208-L222`, `src/api/cert.js#L436-L437`）
- **边界/异常**：用户点击删除二次确认的「取消」 → $confirm 的 reject 进入 catch，e === 'cancel' 时静默返回（不打印错误），不发起 deleteInfoSet。（`src/views/infoQuery/infoQueryContent.vue#L208-L222`）
- **边界/异常**：updateInfoSet 在技术层失败（网络错误 / HTTP 非 200，Promise reject） → handleUpdate 未包裹 try/catch：await 抛错后不提示「修改成功!」、弹窗保持打开、列表不刷新；该 rejection 由 @click 直接调用且无人接住，成为未捕获的 Promise rejection（axios 响应拦截器已先提示「后台不能连接，请检查网络或联系协会易系统管理员」）。（`src/views/infoQuery/infoQueryContent.vue#L194-L206`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：handleSizeChange 被 el-pagination 的 @size-change 触发 → 方法签名不接收参数，size 依赖 :page-size.sync 先同步到 this.size 才生效，page 固定重置为 1 后重新查询。（`src/views/infoQuery/infoQueryContent.vue#L185-L188`, `src/views/infoQuery/infoQueryContent.vue#L58`）

## 八、待核实项与不确定性

- **[other]**（`refId=None`）：created 中首先执行的 getFieldList 走工具类 FormUtils.getFirstFieldList → getFormPageList → src/api/xhyForm.js#pageWithAnswer（/admin/form/pageWithAnswer），该间接调用未进入本页契约 apiCalls（无 callId），因此其响应字段消费与错误分支只能按 formUtils.js 的通用实现描述。（`src/utils/formUtils.js#L139-L166`, `src/views/infoQuery/infoQueryContent.vue#L131-L133`）
- **[runtime_dependent]**（`refId=None`）：表格动态列与编辑弹窗控件完全由 fieldList（后端表单字段元数据）驱动：column.paramType 取 input/date/select/inputNum 之外的字段在弹窗内不会渲染任何控件；字段数量、类型与选项均取决于该信息查询模板的表单配置，静态源码无法确定。（`src/views/infoQuery/infoQueryContent.vue#L38-L46`, `src/views/infoQuery/infoQueryContent.vue#L65-L76`）
