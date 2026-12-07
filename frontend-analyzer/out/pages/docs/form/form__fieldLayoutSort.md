# `/form/fieldLayoutSort` — 字段排版

- **`pageId`**：`form__fieldLayoutSort` · **菜单域**：`form` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/form/fieldLayoutSort.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L331-L339`

## 一、页面概览

「字段排版」页（/form/fieldLayoutSort，asyncRouterMap 中 /form 下的子路由）用于对指定表单各分页的字段做拖拽排序与宽度百分比调整，仅作 mms 端页面效果预览（预览表单整体 :disabled="true"）。该路由静态声明了 hidden: true 但没有 meta.adminPerm，左侧菜单是否出现由 permission.js 按后端 res.path 动态重算，而 URL 直达只受登录态约束、不受菜单路径拦截。页面初始化从 $route.query 读取 formId / title / sourceType / declarationId，经 FormUtils.getFormPageList 取回分页与字段结构，并创建 sortablejs 实例承担排序；底部 fixed-bottom-btn 操作条的「保存」在二次确认后调用 POST /admin/form/batchUpdateFieldLayoutByParamsList 一次性提交全部分页字段的 sortOrder 与 width，「返 回」经 mixin 的 returnBack 关闭页签并 router.go(-1) 回退上一页。

## 二、四层权限与入口约束

- **访问入口**：左侧导航「字段排版」在后端菜单数据下发 /form/fieldLayoutSort 时出现；实际进入主要来自共享表单组件 xhy-form 的字段排版入口 goFieldLayoutPage()，它 $router.push({path: '/form/fieldLayoutSort', query: {formId, sourceType, declarationId, title}})，也允许已登录用户直接通过 URL 访问。
- **URL 参数**：formId=表单ID（$route.query.formId，用于 FormUtils.getFormPageList 取分页字段，并作为保存请求体的 formId）；title=页面标题前缀（有值时 pageTitle 为 `${title} - 字段排版`，无值时为「字段排版」）；sourceType=表单来源类型（等于 'declaration' 时 getFormPageList 改走申报表单接口）；declarationId=申报ID（与 sourceType === 'declaration' 同时存在时透传为 declareId 参与申报表单分页查询）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/form/fieldLayoutSort`） · 静态隐藏：`True`
- 路由在 asyncRouterMap 中静态声明了 meta.hidden: true（src/router/index.js#L331-L339），但没有配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内
- 运行时由 permission.js 第 42–44 行按后端返回的 res.path 重算 child.meta.hidden：因 child.meta.adminPerm 为空，按 menuPath（父路径 '/form' + 子路径 'fieldLayoutSort'）拼出的完整路径取 !checkPathExistence(role, '/form', '/form/fieldLayoutSort')，后端菜单数据含该路径时左侧菜单显示、未含时隐藏；该计算只影响左侧导航显隐，不改变路由注册

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由 /form/fieldLayoutSort 不在 permission.js 第 135 行的 whiteList 免登录白名单内，进入前须通过登录态校验，缺少 shId / adminId / Authorization 时由第 160–168 行重定向至 /login
- 登录后动态路由全量 addRoutes 注册，beforeEach 不按 res.path 拦截 URL 直达，且本路由没有 meta.adminPerm 级别限制，因此地址栏直达只受登录态约束

### 2.3 页内控件门控（`uiElementGuards`）
- 分页 Tab 区仅在 pagesList.length 为真时渲染（v-if="pagesList.length"），Tab 项按 pagesList 的 item.pageName / String(item.id) 生成
- 预览表单容器固定只读：el-form :disabled="true"，页内控件仅为外观示意（页头固定文案：拖拽排序，拖动调整宽度（%）；效果仅供参考！仅支持mms端页面展示）
- 字段外壳按 item.paramType 分支渲染（逐字）：v-if="item.paramType === 'delimiter'"、v-else-if="item.paramType === 'subForm' || item.paramType === 'inputMore'"、v-else-if="['statistics', 'autoCalc'].includes(item.paramType)"、v-else-if="item.paramType === 'fullInput'"、v-else-if="item.paramType === 'textarea'"、v-else-if="item.paramType === 'input' || item.paramType === 'location'"、v-else-if="item.paramType === 'inputNum'"、v-else-if="item.paramType === 'radio'"、v-else-if="item.paramType === 'selectMore' || item.paramType === 'selectMoreTile'"、v-else-if="item.paramType === 'select'"、v-else-if="item.paramType === 'selectWithDataSource'"、v-else-if="item.paramType === 'date'"、v-else-if="item.paramType === 'region'"、v-else-if="item.paramType === 'address'"、v-else-if="isUploadType(item.paramType)"、v-else-if="item.paramType === 'displayFile'"、v-else-if="item.paramType === 'secondaryLinkage'"，最后 v-else 落到通用 el-input
- 宽度拖拽百分比提示仅在 resizingItemId === item.id 时显示（v-show="resizingItemId === item.id"），文案为 getResolvedWidthPercent(item) + '%'；字段外壳同时挂 @pointerdown / @mousedown 进入拖宽
- 底部操作条 fixed-bottom-btn 的「保存」「返 回」两个按钮没有 :disabled 或 v-if 守卫，始终可点击

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：1 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 1 条 xhy-api 后端接口契约（POST /admin/form/batchUpdateFieldLayoutByParamsList），需经 Spring Security AuthenticationFilter + TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装自动注入 shId / branchId，并按 md5(genSignStr(data) + timeStamp + secret) 附加 sign 与 signTimeStamp 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（created 内 await 串行，不与其他请求并发） → 异步 created 先按 $route.query 解构 formId / title / sourceType / declarationId（均以空串为默认值）写入 data，pageTitle 按 title ? `${title} - 字段排版` : '字段排版' 计算，随后 await this.getConfigList()。getConfigList 内先判 if (!this.formId) return this.$message.warning('缺少表单ID')，再经 FormUtils.getFormPageList({formId, sourceType, declareId}) 取分页：sourceType === 'declaration' && declareId 时调 /admin/declaration/form/pageWithAnswer，否则调 /admin/form/pageWithAnswer；返回后把分页映射为 pagesList（fields = FormUtils.getPageFirstFields(item)），pageId 取 String(this.pagesList?.[0]?.id || '')。；结果：得到分页列表与每页的首份字段结构，确定默认选中分页；formId 为空时仅提示「缺少表单ID」且不发起分页请求。 （证据：`src/views/form/fieldLayoutSort.vue#L408-L415`, `src/views/form/fieldLayoutSort.vue#L587-L602`, `src/utils/formUtils.js#L129-L166`）
2. **[created]** 条件：在 getConfigList 未因缺少 formId 提前返回时（formId 非空即执行；即使 pagesList 为空也照常执行 updateListByPage 与 $nextTick 内的 initSortable） → getConfigList 末尾调用 updateListByPage()：按 pageId 找到当前分页，把 fields 深拷贝为 list 并逐项补 show = true、sortOrder = index + 1，列表下方由 fixed-bottom-btn 承载操作按钮；紧接着在 this.$nextTick 回调里先 destroySortable() 再 Sortable.create(this.$refs.previewFormRef.$el, {draggable: '.pdf-group-item', handle: '.field-drag-handle', animation: 120, onEnd}) 建立拖拽排序实例。；结果：字段预览列表按分页顺序渲染并可拖拽排序；页面卸载时 beforeDestroy 会移除拖宽 document 监听并销毁 Sortable 实例。 （证据：`src/views/form/fieldLayoutSort.vue#L604-L620`, `src/views/form/fieldLayoutSort.vue#L629-L653`, `src/views/form/fieldLayoutSort.vue#L416-L419`, `src/views/form/fieldLayoutSort.vue#L302-L307`）

## 四、用户核心交互流

### 保存全部分页的字段排序与宽度（`flow_save_sort_order`）
- **触发入口**：`保存` / `@click="saveSortOrder"`（`src/views/form/fieldLayoutSort.vue#L302-L307`）
- **前置条件**：formId 非空且已加载至少一个含字段的分页：this.pagesList.filter((p) => (p.fields || []).length > 0) 长度大于 0；所有分页字段 id 均通过 FormUtils.hasRealId 校验（非空、不等于 '0'、不以 webId- 开头）；「保存确认」弹窗点击「保存」；点「取消」时 $confirm 抛错被 catch 后直接 return
  1. 条件：无条件 → 先 syncListToCurrentPage() 把当前 Tab 的拖拽顺序与拖宽结果写回该分页的 page.fields；再筛出 (p.fields || []).length > 0 的分页，若为空则 this.$message.warning('没有可保存的字段') 并中止；随后逐分页 find 非法 id（!FormUtils.hasRealId(row.id)），命中即 this.$message.warning('存在未落库的字段，请先完成表单编辑保存后再调整排版') 并中止，不发请求。 → 结果：本地校验通过后进入二次确认；分页为空或存在临时 id 时保存链路终止且无后端写入。 （`src/views/form/fieldLayoutSort.vue#L658-L671`, `src/views/form/fieldLayoutSort.vue#L537-L547`, `src/utils/formUtils.js#L218-L226`）
  2. 条件：仅在本地校验通过后 → await this.$confirm('将保存本表单所有分页的字段排序与宽度，是否继续？', '保存确认', {type: 'warning', confirmButtonText: '保存', cancelButtonText: '取消'})；用户取消或关闭时 reject 被 catch 捕获并直接 return。 → 结果：确认后继续拼装 paramsList；取消则不产生任何后端写入。 （`src/views/form/fieldLayoutSort.vue#L672-L684`）
  3. 条件：仅在二次确认通过后 → 遍历所有含字段分页，逐字段拼 paramsList 项 {shId: this.$getShId(), formId: this.formId, pageId: page.id, id: String(row.id), sortOrder: index + 1, width: this.getResolvedWidthPercent(row)}；调用 batchUpdateFieldLayoutByParamsList({paramsList})（POST /admin/form/batchUpdateFieldLayoutByParamsList，唯一入参为 paramsList）；errno !== 0 时 this.$message.error(res.errmsg || '保存失败')，否则 this.$message.success('已全部保存')。（`callId`: form__fieldLayoutSort__c001__batchUpdateFieldLayoutByParamsList） → 结果：全表单所有分页的字段顺序（sortOrder）与宽度（width 百分比）一次性落库；失败只提示错误、不重试、不提示成功。 （`src/views/form/fieldLayoutSort.vue#L685-L705`, `src/views/form/fieldLayoutSort.vue#L700`）

### 切换表单分页 Tab（`flow_switch_page_tab`）
- **触发入口**：`分页 Tab（item.pageName）` / `@tab-click="handleTabChange"`（`src/views/form/fieldLayoutSort.vue#L8-L15`）
- **前置条件**：pagesList.length 为真（el-tabs 已渲染）
  1. 条件：无条件 → handleTabChange() 调 updateListByPage()：按 v-model 同步后的 pageId 找到分页，重建 list（row.show = true、row.sortOrder = index + 1），并在 $nextTick 内先 destroySortable() 再重新 Sortable.create()。 → 结果：预览字段与拖拽实例切换为新分页内容；此前调整过的排序/宽度因 syncListToCurrentPage 已写回各分页 fields 而保留。 （`src/views/form/fieldLayoutSort.vue#L604-L620`, `src/views/form/fieldLayoutSort.vue#L629-L653`）

### 拖拽字段调整排列顺序（`flow_drag_sort_fields`）
- **触发入口**：`字段名前的拖动图标（按住拖动排序）` / `sortablejs handle: '.field-drag-handle' 的 onEnd({oldIndex, newIndex})`（`src/views/form/fieldLayoutSort.vue#L358-L378`, `src/views/form/fieldLayoutSort.vue#L629-L653`）
- **前置条件**：预览表单已渲染且 list 有字段；拖拽起点落在 .field-drag-handle（FieldLabelWithDrag 渲染的 el-icon-rank 图标）上
  1. 条件：仅在 oldIndex !== newIndex 时 → onEnd 内从 [...this.list] splice 取出被移动项再插入 newIndex，重排后 map 重算 sortOrder = index + 1，并 syncListToCurrentPage() 写回当前分页 page.fields。 → 结果：字段顺序即时变化并保存在内存的分页数据中，等待「保存」统一提交后端。 （`src/views/form/fieldLayoutSort.vue#L639-L651`, `src/views/form/fieldLayoutSort.vue#L537-L547`）

### 拖拽调整字段宽度百分比（`flow_resize_field_width`）
- **触发入口**：`字段右侧拖宽区（提示：拖动调整宽度（百分比））` / `@pointerdown="onFieldWidthPointerDown($event, item)" / @mousedown="onFieldWidthPointerDown($event, item)"`（`src/views/form/fieldLayoutSort.vue#L24-L32`, `src/views/form/fieldLayoutSort.vue#L290-L292`）
- **前置条件**：指针未落在 .field-drag-handle 上（t.closest('.field-drag-handle') 命中时直接 return，避免与排序冲突）；预览表单容器 this.$refs.previewFormRef.$el 存在
  1. 条件：无条件 → onFieldWidthPointerDown 先做 pointerdown / mousedown 去重（fieldWidthSkipNextMouseDown）、e.preventDefault()，读取容器宽度，置 resizingItemId = item.id 并临时 sortableIns.option('disabled', true)，再按 usePointer（e.type === 'pointerdown' && typeof e.pointerId === 'number'）为真时在 document 上挂 pointermove / pointerup / pointercancel，为假时改挂 mousemove / mouseup 监听。 → 结果：进入拖宽态：字段外壳高亮（pdf-group-item--resizing）并显示百分比提示，期间拖拽排序被禁用。 （`src/views/form/fieldLayoutSort.vue#L450-L475`, `src/views/form/fieldLayoutSort.vue#L24-L32`）
  2. 条件：仅在拖动位移产生时 → onMove 计算 next = Math.round(startPct + (deltaX / containerWidth) * 100)，再用 Math.min(FIELD_LAYOUT_WIDTH_PCT_MAX, Math.max(FIELD_LAYOUT_WIDTH_PCT_MIN, next)) 夹在 15–100 之间后 this.$set(item, 'width', clamped)。 → 结果：字段宽度百分比实时更新，预览宽度随 getItemShellStyle / getResolvedWidthPercent 变化。 （`src/views/form/fieldLayoutSort.vue#L480-L491`, `src/views/form/fieldLayoutSort.vue#L421-L442`）
  3. 条件：仅在指针抬起或取消时 → onUp 移除 document 监听、清空 resizingItemId 与去重标记、恢复 sortableIns.option('disabled', false)，最后 syncListToCurrentPage() 把宽度写回分页数据。 → 结果：拖宽结束且宽度值保留在 page.fields 中等待保存；页面销毁时 teardownFieldWidthPointerListeners 走同一收尾。 （`src/views/form/fieldLayoutSort.vue#L492-L522`, `src/views/form/fieldLayoutSort.vue#L528-L532`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返 回` / `@click="returnBack"`（`src/views/form/fieldLayoutSort.vue#L302-L307`）
  1. 条件：无条件 → 调用本地 mixin 提供的 returnBack()：先 this.$closeTagView() 关闭当前页签，再 this.$router.go(-1) 沿浏览器历史回退。 → 结果：页面退回上一页并移除当前页签，不触发任何后端请求。 （`src/common/mixin.js#L422-L426`, `src/views/form/fieldLayoutSort.vue#L305`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `form__fieldLayoutSort__c001__batchUpdateFieldLayoutByParamsList` | 保存 | `POST /admin/form/batchUpdateFieldLayoutByParamsList` | `40fe5f0c26a0813eb758facaa91c963a7f8f462c0c39b1ef5f9e336996f6d2b3` | - | `src/views/form/fieldLayoutSort.vue#L700` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__util__fixedBottomBtn`（`src/components/util/fixedBottomBtn.vue`，确定性：`confirmed`）

## 七、副作用与异常边界

- **[api_mutation]** `/admin/form/batchUpdateFieldLayoutByParamsList`：「保存」二次确认后一次性提交所有分页每个字段的 sortOrder 与 width，单一入参 paramsList；返回 errno !== 0 视为失败。（`src/views/form/fieldLayoutSort.vue#L685-L705`）
- **[shared_component_open]** `comp__components__util__fixedBottomBtn`：底部固定操作条 fixed-bottom-btn 承载「保存」「返 回」两个按钮，是本页唯一的操作入口。（`src/views/form/fieldLayoutSort.vue#L302-L307`）
- **[route_navigation]** `上一页（router.go(-1)）`：「返 回」经 mixin returnBack 先 $closeTagView() 关闭页签再 router.go(-1) 回退到上一页。（`src/common/mixin.js#L422-L426`）

- **边界/异常**：URL 未携带 ?formId=（或 formId 为空串） → getConfigList 立即 this.$message.warning('缺少表单ID') 并 return，不发起分页请求；pagesList 为空使分页 Tab（v-if="pagesList.length"）与预览列表均不渲染。（`src/views/form/fieldLayoutSort.vue#L587-L590`, `src/views/form/fieldLayoutSort.vue#L8-L15`）
- **边界/异常**：FormUtils.getFormPageList 返回 errno !== 0 → formUtils 内部弹出 res.errmsg 错误提示并返回空数组，pagesList 为空；此时点「保存」命中 pagesWithFields.length === 0 分支，提示「没有可保存的字段」。（`src/utils/formUtils.js#L157-L163`, `src/views/form/fieldLayoutSort.vue#L660-L664`）
- **边界/异常**：分页字段中存在未落库 id（FormUtils.hasRealId(row.id) 为 false，如以 webId- 开头的临时字段或 '0'） → 保存中止并提示「存在未落库的字段，请先完成表单编辑保存后再调整排版」，POST 请求不发出。（`src/views/form/fieldLayoutSort.vue#L665-L671`, `src/utils/formUtils.js#L218-L226`）
- **边界/异常**：「保存确认」弹窗点击「取消」或关闭弹窗 → $confirm reject 被 catch 捕获后直接 return，不产生任何写入。（`src/views/form/fieldLayoutSort.vue#L672-L684`）
- **边界/异常**：保存接口返回 errno !== 0 → this.$message.error(res.errmsg || '保存失败')，不提示成功、不重试。（`src/views/form/fieldLayoutSort.vue#L700-L705`）
- **边界/异常**：字段 width 为历史/异常数据（空、非数字、小于 3 或大于 100） → getResolvedWidthPercent 回退默认值：isFullWidthItem（subForm / inputMore / delimiter / textarea / fullInput）取 100，其余类型取 50。（`src/views/form/fieldLayoutSort.vue#L433-L442`, `src/views/form/fieldLayoutSort.vue#L549-L553`）
- **边界/异常**：同一手势同时触发 pointerdown 与 mousedown → fieldWidthSkipNextMouseDown 去重，只有首次进入拖宽逻辑，避免重复注册 document 监听导致宽度跳变。（`src/views/form/fieldLayoutSort.vue#L455-L461`）
- **边界/异常**：首屏 FormUtils.getFormPageList 或保存 batchUpdateFieldLayoutByParamsList 的请求在网络层面失败（网络异常 / 超时） → axios 响应拦截器统一提示「后台不能连接，请检查网络或联系协会易系统管理员」后 reject；getConfigList 与 saveSortOrder 都没有用 try/catch 包住该 await，rejection 未被捕获：首屏失败时 pagesList 保持空数组、页面无数据，保存失败时 $message.success('已全部保存') 不会执行，也没有 loading 需要复位；业务层 errno !== 0 仍由上面的分支处理（http.get / http.json 不经过 resFn，errno 非 0 时照样 resolve 到调用方）（`src/views/form/fieldLayoutSort.vue#L591-L601`, `src/views/form/fieldLayoutSort.vue#L700-L705`, `src/plugins/axios.js#L177-L195`）

## 八、待核实项与不确定性

- **[other]**（`refId=None`）：首屏分页字段不是由本页 apiCalls 中的接口取得，而是经工具模块 src/utils/formUtils.js#getFormPageList 间接调用 /admin/form/pageWithAnswer（sourceType === 'declaration' && declareId 时改走 /admin/declaration/form/pageWithAnswer），该工具层调用未列入本页 apiCalls 清单，故第 4 层鉴权摘要只覆盖 batchUpdateFieldLayoutByParamsList。（`src/utils/formUtils.js#L129-L166`）
- **[runtime_dependent]**（`refId=None`）：拖拽排序实例在 $nextTick 后创建，若容器 this.$refs.previewFormRef?.$el 尚未就绪，initSortable 直接 return，此时排序能力不可用但宽度拖拽仍然生效。（`src/views/form/fieldLayoutSort.vue#L629-L633`）
