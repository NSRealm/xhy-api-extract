# `/expert/expertStyle` — 专家管理 > 专家风采

- **`pageId`**：`expert__expertStyle` · **菜单域**：`expert` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/expert/expertStyle/expertStyle.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3321-L3328`

## 一、页面概览

「专家风采」页（/expert/expertStyle）位于「专家管理 -> 专家风采」，是协会官网与小程序专家风采展示内容的管理列表：顶部可按「状态」「专家分类」「姓名或单位名称」筛选，表格支持点击排序号原地改序、行内「编辑/删除/上线·下线」；顶部「生成风采」为专家库全部专家一键生成，勾选后出现的批量操作区另有「修改配图/上线/下线/删除」。左侧菜单显隐由后端 res.path 重算 meta.hidden 决定，但不限制已登录用户通过 URL 直达，也无 adminPerm 级别限制。首屏 created 先 await 拉取专家分类（/admin/classification/getList）再拉列表（/admin/expert/guideList），新增与编辑统一通过 $router.push 跳转 expert__expertStyleEdit（行内编辑携带 query.id），并挂载 serviceWindow（type=3 服务窗口配置）、xhy-table 与 choose-pic 三个共享组件。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「专家管理 -> 专家风采」进入 /expert/expertStyle；本页自身不读 query/params，新增与编辑由页内按钮跳转到 expert__expertStyleEdit，再回到本路由。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/expert/expertStyle`） · 静态隐藏：`False`
- 静态路由表未声明隐藏（staticHidden: false），没有配置 meta.adminPerm，也不在 permission.js 硬编码隐藏覆盖名单内
- 左侧菜单显隐由 permission.js 第 42–44 行按后端返回的 res.path 重算 child.meta.hidden：目标路径先由 menuPath(route[i], child) 拼成 '/expert/expertStyle'，再执行 child.meta.hidden = !checkPathExistence(role, '/expert', '/expert/expertStyle')；后端下发 /expert/expertStyle 时左侧显示、未下发时隐藏（该重算只作用于左侧导航）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList（/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）名单内，未登录时 beforeEach 会重定向到 /login（并按 localStorage.hiddenXhy 附带 type:1 的 query）
- 登录后动态路由全量 addRoutes 注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截；本路由既无 adminPerm，也无 proRouter 物理裁剪，因此后端菜单路径只决定第一层导航显隐，不构成 URL 直达的拦截条件

### 2.3 页内控件门控（`uiElementGuards`）
- 状态列：「已上线」用 v-if="scope.row.publishStatus*1 === 1" 渲染，否则渲染橙色「已下线」
- 行内上下线按钮文案随状态变化：{{ scope.row.publishStatus * 1 === 1 ? "下线" : "上线" }}
- 「序号」列只有 updateSortOrderObj.id === scope.row.id 的那一行切换为 el-input（v-focus 自动聚焦），其余行是 @click="updateSortOrder(scope.row)" 的可点击排序号 div
- 批量操作区（#batch 插槽）的「修改配图 / 上线 / 下线 / 删除」不设 disabled；该区由共享组件 xhy-table 的 showBatch 计算属性控制，仅当其内部 selectedRows 非空且存在 #batch 插槽内容时才渲染，未勾选时按钮不可见，处理方法内的勾选校验只是防御性兜底

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：10 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联 10 条 xhy-api 后端接口契约（/admin/expert/guideList、/admin/expert/guide/delete、/admin/expert/guide/publish、/admin/expert/guide/updateSort、/admin/expert/guide/batchCreateGuide、/admin/expert/guide/batchUpdateThumbImg、/admin/expert/guide/batchDelete、/admin/expert/guide/batchPublish、/admin/expert/guideSort、/admin/classification/getList），均需经 Spring Security AuthenticationFilter + TokenAuthenticationManager 校验 Bearer Token；全局 Axios 封装自动注入 shId / branchId，并附加 MD5 sign 与 signTimeStamp 请求头。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件（mixin 的 created 钩子先于组件自身 created 执行） → pageStateMixin 的 created 以 this.$route.fullPath 为 key 从 Vuex pageCommonState 还原缓存字段；本页在自身 created 首行把 needSetDataKeyMixin 声明为 ['page', 'size', 'tagId']，使下次进入本页时恢复上次的分页与专家分类筛选。；结果：分页 page/size 与专家分类 tagId 被还原；首次进入时 Vuex 中无该 key，保持 data 默认值 page=1、size=20、tagId=''。 （证据：`src/views/expert/expertStyle/expertStyle.vue#L225`, `src/common/pageStateMixin.js#L10-L20`）
2. **[created]** 条件：无条件 → await this.getExpertTagList()：调用 classificationList({shId: this.$getShId(), type: 1, page: 1, size: 10000}) 拉取全部专家分类并写入 expertTagList，供「专家分类」下拉的 el-option v-for 使用；res.errno !== 0 时直接 return，不覆盖已有选项。（覆盖 `callId`: expert__expertStyle__c002__classificationList）；结果：expertTagList 得到分类列表；该请求被 await 阻塞，串行完成之后才进入列表请求。 （证据：`src/views/expert/expertStyle/expertStyle.vue#L226`, `src/views/expert/expertStyle/expertStyle.vue#L253-L262`）
3. **[created]** 条件：仅在 order 2 的 await 返回之后（串行执行，非并发） → 调用 requestList()：固定带 shId/page/size 三个参数，keyword 非空才附带 keyword、publishStatus !== -1 才附带 publishStatus、tagId 非空才附带 tagId；先把 tableLoading 置 true，请求 /admin/expert/guideList 后为每行补 index = (page - 1) * size + index + 1，再写 tableData 与 total、把 tableLoading 置 false，最后在 $nextTick 中执行 this.$refs.Table?.clearSelection() 清空表格勾选。（覆盖 `callId`: expert__expertStyle__c005__expertGuideList）；结果：渲染专家风采列表（风采配图、专家分类、姓名、单位名称、单位职务、更新时间、状态、操作列），并清空上一次的勾选状态。 （证据：`src/views/expert/expertStyle/expertStyle.vue#L227`, `src/views/expert/expertStyle/expertStyle.vue#L324-L351`）

## 四、用户核心交互流

### 按状态 / 专家分类 / 姓名或单位筛选风采列表（`flow_filter_list`）
- **触发入口**：`状态下拉（全部 / 已下线 / 已上线）、专家分类下拉、姓名或单位名称输入框` / `@change="_seachList"（状态）、@change="_seachList"（专家分类）、@input="_seachList"（关键词）`（`src/views/expert/expertStyle/expertStyle.vue#L16-L22`, `src/views/expert/expertStyle/expertStyle.vue#L25-L29`, `src/views/expert/expertStyle/expertStyle.vue#L34-L35`）
- **前置条件**：三个筛选控件都直接绑定 _seachList，没有独立的「查询」按钮；关键词为空时 requestList 不携带 keyword；状态选「全部」(-1) 时不携带 publishStatus 参数
  1. 条件：无条件 → _seachList() 先把 this.page 置 1，再调用 requestList() 以新条件重新请求第一页。（`callId`: expert__expertStyle__c005__expertGuideList） → 结果：列表回到第 1 页刷新；请求成功后 tableLoading 置 false，并在 $nextTick 清空表格勾选。 （`src/views/expert/expertStyle/expertStyle.vue#L264-L267`, `src/views/expert/expertStyle/expertStyle.vue#L324-L351`）

### 翻页与切换每页条数（`flow_pagination`）
- **触发入口**：`分页器（layout = total, sizes, prev, pager, next）` / `@current-change="requestList"、@size-change="_seachList"`（`src/views/expert/expertStyle/expertStyle.vue#L119-L123`）
- **前置条件**：分页参数双向绑定 :current-page.sync="page" 与 :page-size.sync="size"，:total="total" 来自列表接口的 data.total
  1. 条件：仅在点击页码（current-change）时 → el-pagination 通过 .sync 回写 this.page 后直接调用 requestList() 请求该页数据。（`callId`: expert__expertStyle__c005__expertGuideList） → 结果：列表切到目标页；每行 item.index 按 (page - 1) * size + index + 1 重新计算，但模板「序号」列绑定 prop="sortOrder"（显示后端排序号，支持点击改序），item.index 未被模板使用。 （`src/views/expert/expertStyle/expertStyle.vue#L119-L123`, `src/views/expert/expertStyle/expertStyle.vue#L338-L345`, `src/views/expert/expertStyle/expertStyle.vue#L57`）
  2. 条件：仅在切换每页条数（size-change）时 → @size-change 绑定 _seachList：先把 page 置 1 再 requestList()，每页条数由 :page-size.sync 回写到 this.size。（`callId`: expert__expertStyle__c005__expertGuideList） → 结果：列表回到第 1 页并按新的每页条数请求。 （`src/views/expert/expertStyle/expertStyle.vue#L119-L123`, `src/views/expert/expertStyle/expertStyle.vue#L264-L267`）

### 按姓氏（姓名首字母）重排全部专家风采（`flow_sort_by_name`）
- **触发入口**：`姓氏排序` / `@click="sortByName"`（`src/views/expert/expertStyle/expertStyle.vue#L39`）
- **前置条件**：点击后先弹 $confirm「此操作将把专家风采按姓名首字母排序，是否继续？」，仅在用户点「确定」的 .then 分支继续；没有「取 消」分支处理，取消时不发请求，但 .then 链无 catch，$confirm 的 reject 会成为未捕获的 Promise rejection
  1. 条件：仅在确认框点击确定后 → expertGuideSort({shId: this.$getShId(), sortBy: 'username'}) 请求按 username 首字母重排全部风采。（`callId`: expert__expertStyle__c003__expertGuideSort） → 结果：按接口返回的 errmsg 以 success / warning 提示；仅 errno === 0 才继续刷新列表。 （`src/views/expert/expertStyle/expertStyle.vue#L270-L281`）
  2. 条件：仅在 res.errno === 0 时 → 调用 this._seachList() 重新拉取第 1 页。（`callId`: expert__expertStyle__c005__expertGuideList） → 结果：列表按新的姓氏顺序展示。 （`src/views/expert/expertStyle/expertStyle.vue#L277-L280`, `src/views/expert/expertStyle/expertStyle.vue#L264-L267`）

### 批量生成专家风采（为专家库全部专家一键生成）（`flow_generate_guide`）
- **触发入口**：`生成风采` / `@click="changeBatchOperation(1)" → addGuideVis = true`（`src/views/expert/expertStyle/expertStyle.vue#L38`, `src/views/expert/expertStyle/expertStyle.vue#L420-L424`）
- **前置条件**：弹窗「批量生成专家风采」文案提示：将专家库中的全部专家一键自动生成风采；专家已有风采不会重复生成；批量生成不需要勾选表格数据；「取 消」仅把 addGuideVis 置 false
  1. 条件：无条件 → changeBatchOperation(1) 只把 addGuideVis 置 true，打开「批量生成专家风采」弹窗（含「取 消 / 确 定」与「专家已有风采，不会重复生成」提示），此步骤不发请求。 → 结果：弹窗展示说明文案与「取 消 / 确 定」按钮。 （`src/views/expert/expertStyle/expertStyle.vue#L38`, `src/views/expert/expertStyle/expertStyle.vue#L150-L159`）
  2. 条件：仅在点击弹窗「确 定」（confirmBatchGuide）时 → 先开启 $loading({lock: true, text: '批量生成中...'}) 全屏遮罩，再 await batchAddGuide({shId: this.$getShId()})，请求返回后立即 loading.close()。（`callId`: expert__expertStyle__c001__batchAddGuide） → 结果：按 res.errno 以 success / warning 提示 res.errmsg：errno === 0 时关闭弹窗并 _seachList() 刷新列表；失败时弹窗保持打开。 （`src/views/expert/expertStyle/expertStyle.vue#L235-L251`）

### 批量修改风采配图（`flow_batch_thumb`）
- **触发入口**：`修改配图（批量操作区）` / `@click="changeBatchOperation(5)" → batchChangeThumb()`（`src/views/expert/expertStyle/expertStyle.vue#L48`, `src/views/expert/expertStyle/expertStyle.vue#L420-L435`）
- **前置条件**：必须先在 xhy-table 勾选至少 1 行（selectedRows 由 @select / @selection-change / @select-all 维护）；「确 定」前还会二次确认「已有配图将会被覆盖，确定要批量修改吗？」，取消则 return 不发请求
  1. 条件：批量操作区仅在 xhy-table 内部 selectedRows 非空时渲染，故点击「修改配图」时页面 selectedRows 必非空；batchChangeThumb 内的 if (!this.selectedRows.length) 为防御兜底 → batchChangeThumb() 先清空 batchThumbImg，再把 batchThumbVis 置 true 打开「批量修改风采配图」弹窗（弹窗内提供「上传」与「取 消 / 确 定」）。 → 结果：弹窗打开；未勾选时 warning「请至少选择一条数据！」且不打开。 （`src/views/expert/expertStyle/expertStyle.vue#L438-L442`, `src/views/expert/expertStyle/expertStyle.vue#L126-L145`）
  2. 条件：仅在点击弹窗内「上传」（clickBatchThumbImg）时 → 把已勾选行的 thumbImg 去重后写入 batchThumbChooseObj.list 并把 vis 置 true，唤起共享组件 choose-pic（弹窗「选择图片」）；选中回调 chooseBatchThumb 把图片地址写入 batchThumbImg。 → 结果：batchThumbImg 得到新配图地址，弹窗内用 el-image 回显缩略图。 （`src/views/expert/expertStyle/expertStyle.vue#L444-L452`, `src/views/expert/expertStyle/expertStyle.vue#L136`, `src/views/expert/expertStyle/expertStyle.vue#L147-L148`, `src/components/choosePic/index.vue#L513-L516`）
  3. 条件：仅在「确 定」（confirmBatchThumb）且已勾选行、batchThumbImg 非空、二次确认通过时 → 调用 expertGuideBatchUpdateThumbImg({shId: this.$getShId(), ids: 已勾选行 id 以 , 拼接, thumbImg: this.batchThumbImg})。（`callId`: expert__expertStyle__c008__expertGuideBatchUpdateThumbImg） → 结果：按 errno 提示；errno === 0 时关闭弹窗并 requestList() 刷新列表配图。 （`src/views/expert/expertStyle/expertStyle.vue#L143`, `src/views/expert/expertStyle/expertStyle.vue#L454-L474`）

### 批量上线 / 下线（`flow_batch_publish`）
- **触发入口**：`上线 / 下线（批量操作区）` / `@click="changeBatchOperation(2)" / @click="changeBatchOperation(3)"`（`src/views/expert/expertStyle/expertStyle.vue#L49-L50`, `src/views/expert/expertStyle/expertStyle.vue#L425-L428`）
- **前置条件**：批量操作区仅在勾选后渲染，故点「上线 / 下线」时页面 selectedRows 必非空；batchPublish 内的勾选校验属防御兜底；源码顺序特殊：先 await $confirm 弹确认框，确认之后才执行 if(!command) 与 this.selectedRows.length 校验（正常交互下二者均不触发）
  1. 条件：无条件（命令 2 / 3 直接进入 batchPublish） → batchPublish(command) 先 await this.$confirm(`您确定要${command === 2 ? '上线' : '下线'}吗？`, '提示', {type: 'warning'})。 → 结果：确认框展示；用户取消则方法中断，不发请求（await 的 reject 未被 catch，控制台出现未捕获 rejection）。 （`src/views/expert/expertStyle/expertStyle.vue#L486-L488`）
  2. 条件：仅在确认后 command 非空且 this.selectedRows.length 非 0 时 → 调用 expertGuideBatchPublish({shId: this.$getShId(), ids: 已勾选行 id 以 , 拼接, publishStatus: command === 2})。（`callId`: expert__expertStyle__c010__expertGuideBatchPublish） → 结果：按 errno 提示 res.errmsg；errno === 0 时 requestList() 刷新列表状态（publishStatus 传布尔值，true 表示上线）。 （`src/views/expert/expertStyle/expertStyle.vue#L486-L497`）

### 批量删除专家风采（`flow_batch_delete`）
- **触发入口**：`删除（批量操作区）` / `@click="changeBatchOperation(4)" → batchDel()`（`src/views/expert/expertStyle/expertStyle.vue#L51`, `src/views/expert/expertStyle/expertStyle.vue#L429-L431`）
- **前置条件**：必须勾选至少 1 行；确认文案「您确定要删除吗？删除后关联数据会丢失且不可恢复，请谨慎操作！」
  1. 条件：批量操作区仅在勾选后渲染，故点击「删除」时页面 selectedRows 必非空；batchDel 内的 if (!this.selectedRows.length) 为防御兜底 → await $confirm('您确定要删除吗？删除后关联数据会丢失且不可恢复，请谨慎操作！')，确认后调用 expertGuideBatchDel({shId: this.$getShId(), ids: 已勾选行 id 以 , 拼接})。（`callId`: expert__expertStyle__c009__expertGuideBatchDel） → 结果：按 errno 提示；errno === 0 时 requestList() 刷新列表；未勾选时提示「请至少选择一条数据！」且不发请求。 （`src/views/expert/expertStyle/expertStyle.vue#L475-L484`）

### 点击排序号原地修改排序（`flow_sort_order_inline`）
- **触发入口**：`列表「序号」列中可点击的排序号数字` / `@click="updateSortOrder(scope.row)"；输入框 @blur="confirmSortOrder"、@keyup.enter.native="$event.target.blur()"`（`src/views/expert/expertStyle/expertStyle.vue#L57-L73`）
- **前置条件**：点击排序号后该行切换为 el-input（v-if="updateSortOrderObj.id === scope.row.id"，v-focus 自动聚焦）；输入过程由 @input="sortOrderInput" 过滤负号、小数点与非数字字符；排序号为空、或与原值相同都不会发请求
  1. 条件：仅在 row.id 非空时 → updateSortOrder(row) 把 row.id / row.sortOrder 写入 updateSortOrderObj，使该行渲染可编辑的排序号输入框。 → 结果：该行出现排序号输入框（其余行仍是可点击数字），输入框自动获得焦点。 （`src/views/expert/expertStyle/expertStyle.vue#L285-L290`, `src/views/expert/expertStyle/expertStyle.vue#L59-L71`）
  2. 条件：仅在输入框失焦或按回车使输入框 blur 时 → confirmSortOrder()：sortOrder 为空 → warning「请输入正确的排序号！」并 return；与原 sortOrder 相同 → 仅清空 updateSortOrderObj.id 并 return；否则 expertGuideUpdateSort(this.updateSortOrderObj)。（`callId`: expert__expertStyle__c004__expertGuideUpdateSort） → 结果：按 errno 提示；errno === 0 时 requestList() 刷新并退出编辑态，失败时保留输入框便于重试。 （`src/views/expert/expertStyle/expertStyle.vue#L304-L322`）

### 单行上线 / 下线（`flow_row_publish`）
- **触发入口**：`行内按钮「上线」/「下线」（文案随 scope.row.publishStatus * 1 === 1 变化）` / `@click="offline(scope.row)"`（`src/views/expert/expertStyle/expertStyle.vue#L108-L112`）
- **前置条件**：确认文案按当前状态区分：已上线提示「您确定要将【姓名】下线吗？下线之后，该风采将不在前端小程序界面中显示，请谨慎操作！」，已下线提示上线文案
  1. 条件：仅在确认框点击确定后 → expertGuidePublish({id: row.id, publishStatus: row.publishStatus * 1 ? 0 : 1}) 对当前状态取反。（`callId`: expert__expertStyle__c007__expertGuidePublish） → 结果：按 errno 提示 res.errmsg；errno === 0 时 requestList() 刷新状态列；用户取消时 .catch(err => {}) 静默。 （`src/views/expert/expertStyle/expertStyle.vue#L398-L418`）

### 单行删除专家风采（`flow_row_delete`）
- **触发入口**：`行内按钮「删除」` / `@click="del(scope.row)"`（`src/views/expert/expertStyle/expertStyle.vue#L109`）
- **前置条件**：确认文案拼接 row.username：「您确定要删除【xx】吗？删除之后，该风采将不在前端小程序界面中显示，请谨慎操作！」；取消分支 .catch(err => {}) 静默，不发请求
  1. 条件：仅在确认框点击确定后 → requestDelete(row.id) 调用 expertGuideDelete({id})；成功后用全局注册的 commonMixins.delUpdatePage({oldPage, data}) 修正页码再 requestList()。（`callId`: expert__expertStyle__c006__expertGuideDelete） → 结果：按 errno 提示；errno !== 0 直接 return；成功则刷新列表（若当前页被删空且 oldPage > 1 会回退一页）。 （`src/views/expert/expertStyle/expertStyle.vue#L377-L395`, `src/common/mixins/commonMixins.js#L67-L73`, `src/main.js#L63`）

### 添加专家风采（`flow_add_new_guide`）
- **触发入口**：`添加专家风采` / `@click="popupDialog_add()"`（`src/views/expert/expertStyle/expertStyle.vue#L40`）
  1. 条件：无条件 → popupDialog_add() 执行 this.$router.push({path: '/expert/expertStyleEdit'})，不携带 query，进入新增模式。 → 结果：跳转到「编辑专家风采」页的新增表单。 （`src/views/expert/expertStyle/expertStyle.vue#L360-L364`）

### 编辑专家风采（`flow_row_edit`）
- **触发入口**：`行内按钮「编辑」` / `@click="modify(scope.row)"`（`src/views/expert/expertStyle/expertStyle.vue#L108`）
  1. 条件：无条件 → modify(row) 执行 this.$router.push({path: '/expert/expertStyleEdit', query: {id: row.id}})。 → 结果：跳转到「编辑专家风采」编辑模式，目标页用 $route.query.id 拉取详情回填。 （`src/views/expert/expertStyle/expertStyle.vue#L367-L374`）

### 配置专家风采配套的「服务窗口」（`flow_service_window`）
- **触发入口**：`「服务窗口配置」按钮（共享组件 serviceWindow，本页传入 :type="3" → serveMap[3] = '专家'）` / `@click="clickServiceConfig"（组件内）`（`src/views/expert/expertStyle/expertStyle.vue#L37`, `src/components/mapDialog/serviceWindow.vue#L3-L14`）
- **前置条件**：按钮与弹窗都由共享组件 serviceWindow 渲染，本页只负责传入 :type="3"；弹窗标题为「请选择专家绑定的服务窗口」，「取 消」仅关闭弹窗不保存
  1. 条件：无条件 → clickServiceConfig → getServeList 先拉 serveList({shId}) 填充窗口下拉，成功回调里再 getServiceIdByType({shId, type: 3}) 取已绑定窗口，然后打开弹窗。 → 结果：弹窗展示可筛选的「服务窗口」下拉并回显当前绑定项。 （`src/components/mapDialog/serviceWindow.vue#L62-L84`）
  2. 条件：仅在点击弹窗「确 定」（setServiceConfig）时 → updateSubjectService({shId, type: 3, serviceId: this.serviceId || 0}) 保存绑定关系（按钮带 v-prevent-re-click 防重复提交）。 → 结果：成功时提示「设置成功」并关闭弹窗。 （`src/components/mapDialog/serviceWindow.vue#L85-L96`, `src/components/mapDialog/serviceWindow.vue#L28-L31`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `expert__expertStyle__c001__batchAddGuide` | 确 定 | `POST /admin/expert/guide/batchCreateGuide` | `3333e5fd322f460b55f99cbbfcd11e248f862d9a4142426e9a8b0ac406b9c122` | - | `src/views/expert/expertStyle/expertStyle.vue#L243` |
| `expert__expertStyle__c002__classificationList` | getExpertTagList | `GET /admin/classification/getList` | `965f01305ce57eca1eed12ea263c3adaeace41e3e5ee142ae1e3a17804b2c62b` | - | `src/views/expert/expertStyle/expertStyle.vue#L254-L259` |
| `expert__expertStyle__c003__expertGuideSort` | 姓氏排序 | `GET /admin/expert/guideSort` | `132472f83d9c4dd923e13d3459d8fc8cd87f94135b8c0f6009c1b65dbb82bb9c` | - | `src/views/expert/expertStyle/expertStyle.vue#L274-L277` |
| `expert__expertStyle__c004__expertGuideUpdateSort` | confirmSortOrder | `POST /admin/expert/guide/updateSort` | `d7a477979fbd11be3c45ebd64ee604a5f6c6e7feb7aeca21c5a3a951b01ca65a` | if (!this.updateSortOrderObj.sortOrder) { return this.$message.warning('请输入正确的排序号！'); } ; if (item.sortOrder === this.updateSortOrderObj.sortOrder) { this.updateSortOrderObj.id ... | `src/views/expert/expertStyle/expertStyle.vue#L315` |
| `expert__expertStyle__c005__expertGuideList` | requestList | `GET /admin/expert/guideList` | `79b2542a3eadb34256658adada59764ce7ed41fe104bd49e4aacec74532bdd76` | - | `src/views/expert/expertStyle/expertStyle.vue#L334` |
| `expert__expertStyle__c006__expertGuideDelete` | requestDelete | `POST /admin/expert/guide/delete` | `3922847dbb417e6282724e7fbfa416655ea3d11fd0227a46a99baab678554e4a` | - | `src/views/expert/expertStyle/expertStyle.vue#L389` |
| `expert__expertStyle__c007__expertGuidePublish` | {{ scope.row.publishStatus * 1 === 1 ? "下线" : "上线" }} | `POST /admin/expert/guide/publish` | `8e459c295bdd8fa982d1b1fc254c15249a6ad0b90d2f0e2b5868d507ae769043` | - | `src/views/expert/expertStyle/expertStyle.vue#L409-L412` |
| `expert__expertStyle__c008__expertGuideBatchUpdateThumbImg` | 确 定 | `POST /admin/expert/guide/batchUpdateThumbImg` | `1f80f16fd14038525c3049559c0a523aca8b61f11ada172ae77455ae90fd1ec0` | if (!this.selectedRows.length) return this.$message.warning('请至少选择一条数据！'); ; if (!this.batchThumbImg) return this.$message.warning('请上传风采配图！'); | `src/views/expert/expertStyle/expertStyle.vue#L464-L468` |
| `expert__expertStyle__c009__expertGuideBatchDel` | batchDel | `POST /admin/expert/guide/batchDelete` | `555b663065575e12683569b02a68f66fc4c18295b0dbf706b078af629d3f7739` | if(!this.selectedRows.length) return this.$message.warning('请至少选择一条数据！'); | `src/views/expert/expertStyle/expertStyle.vue#L478-L481` |
| `expert__expertStyle__c010__expertGuideBatchPublish` | batchPublish | `POST /admin/expert/guide/batchPublish` | `ebfd7f4842ef2e3ad68ca4df81ca2831aa53e7f1886991375a63ea73eb4a2dff` | if(!command) return ; ; if(!this.selectedRows.length) return this.$message.warning('请至少选择一条数据！'); | `src/views/expert/expertStyle/expertStyle.vue#L490-L494` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `expert__expertStyle__c002__classificationList` | `data.list` | `list` | 是 | - | `src/views/expert/expertStyle/expertStyle.vue#L261` |
| `expert__expertStyle__c005__expertGuideList` | `data.list` | `list` | 是 | - | `src/views/expert/expertStyle/expertStyle.vue#L338` |
| `expert__expertStyle__c005__expertGuideList` | `data.total` | `total` | 是 | - | `src/views/expert/expertStyle/expertStyle.vue#L345` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__mapDialog__serviceWindow`（`src/components/mapDialog/serviceWindow.vue`，确定性：`confirmed`）
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
  - `comp__components__choosePic__index`（`src/components/choosePic/index.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `expert__expertStyleEdit`（参数：无，`src/views/expert/expertStyle/expertStyle.vue#L361-L363`）
  - `push` → `expert__expertStyleEdit`（参数：id，`src/views/expert/expertStyle/expertStyle.vue#L368-L373`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyTable__xhyTable`：页面主体表格由共享组件 xhy-table 承载（#batch 批量操作区、#column 列定义、带 reserve-selection 的多选列），勾选变化通过 @select / @selection-change / @select-all 维护 selectedRows，列表刷新后调用 this.$refs.Table?.clearSelection() 清空选中。（`src/views/expert/expertStyle/expertStyle.vue#L44-L53`, `src/views/expert/expertStyle/expertStyle.vue#L352-L357`）
- **[shared_component_open]** `comp__components__mapDialog__serviceWindow`：顶部常驻挂载 serviceWindow（:type="3"，即专家风采咨询对应的服务窗口配置），点击其「服务窗口配置」按钮会连带触发 serveList / getServiceIdByType / updateSubjectService 三个组件内部接口。（`src/views/expert/expertStyle/expertStyle.vue#L37`）
- **[shared_component_open]** `comp__components__choosePic__index`：批量修改配图时通过 batchThumbChooseObj.vis = true 唤起 choose-pic 图片选择弹窗（:needCropper="true"、:type="{large:'member', small:'guide'}"、chooseType="guide"），选中后回调 chooseBatchThumb 得到图片地址。（`src/views/expert/expertStyle/expertStyle.vue#L147-L148`, `src/views/expert/expertStyle/expertStyle.vue#L444-L452`）
- **[vuex_write]** `Vuex:pageCommonState[/expert/expertStyle]`：pageStateMixin 在 beforeDestroy 中把 needSetDataKeyMixin 声明的 page / size / tagId 写入 pageCommonState（commit PAGE_COMMON_STATE），用于下次进入本页恢复分页与筛选。（`src/views/expert/expertStyle/expertStyle.vue#L225`, `src/common/pageStateMixin.js#L22-L39`）
- **[route_navigation]** `expert__expertStyleEdit（/expert/expertStyleEdit）`：「添加专家风采」以 push({path: '/expert/expertStyleEdit'}) 进入新增模式，「编辑」以 push({path: '/expert/expertStyleEdit', query: {id: row.id}}) 进入编辑模式。（`src/views/expert/expertStyle/expertStyle.vue#L360-L374`）

- **边界/异常**：未勾选任何行时的批量操作校验（防御分支，正常交互不可达） → 页面把「修改配图 / 上线 / 下线 / 删除」放在 xhy-table 的 #batch 插槽，而 xhy-table 的 showBatch 计算属性要求其内部 selectedRows.length 非空且存在 #batch 插槽内容，故未勾选时批量按钮不渲染、用户点不到；batchPublish / batchDel / batchChangeThumb 开头的 if (!this.selectedRows.length) return this.$message.warning('请至少选择一条数据！') 属防御性兜底，正常交互不可达；另外 batchPublish 把 await $confirm 放在勾选校验之前，与 batchDel / batchChangeThumb 的「先校验后确认」顺序相反。（`src/components/xhyTable/xhyTable.vue#L42-L44`, `src/views/expert/expertStyle/expertStyle.vue#L438-L441`, `src/views/expert/expertStyle/expertStyle.vue#L475-L477`, `src/views/expert/expertStyle/expertStyle.vue#L486-L489`）
- **边界/异常**：批量修改配图时已勾选行但尚未上传图片就点「确 定」 → confirmBatchThumb 中 if (!this.batchThumbImg) return this.$message.warning('请上传风采配图！')，不发起 batchUpdateThumbImg 请求。（`src/views/expert/expertStyle/expertStyle.vue#L454-L456`）
- **边界/异常**：排序号输入为空，或输入值与该行原 sortOrder 相同 → confirmSortOrder 对空值提示「请输入正确的排序号！」并 return；与原值相同则只清空 updateSortOrderObj.id 退出编辑态，两种情况都不会调用 /admin/expert/guide/updateSort；输入过程中的负号、小数点和非数字字符会被 sortOrderInput 截断；判等用的是 item.sortOrder === this.updateSortOrderObj.sortOrder 严格相等，输入框被编辑后写入字符串、与行数据的数值 sortOrder 类型不同即不判等、仍会提交；空值判断 !this.updateSortOrderObj.sortOrder 对 0 也成立，排序号为 0 时同样提示「请输入正确的排序号！」。（`src/views/expert/expertStyle/expertStyle.vue#L292-L301`, `src/views/expert/expertStyle/expertStyle.vue#L304-L313`）
- **边界/异常**：/admin/expert/guideList 返回 errno !== 0 → requestList 直接 $message.warning(res.errmsg) 后 return：tableData/total 保持上一次数据不变，且 tableLoading 已在请求前置为 true、不会复位，表格会停留在 loading 遮罩状态直到下次请求成功。（`src/views/expert/expertStyle/expertStyle.vue#L333-L335`, `src/views/expert/expertStyle/expertStyle.vue#L344`）
- **边界/异常**：「生成风采」接口返回失败或全部专家都已有风采 → confirmBatchGuide 以 warning 提示 res.errmsg 并保持 addGuideVis 打开（仅 errno === 0 才关闭弹窗并刷新），弹窗文案已声明已有风采的专家不会重复生成。（`src/views/expert/expertStyle/expertStyle.vue#L246-L250`, `src/views/expert/expertStyle/expertStyle.vue#L150-L154`）
- **边界/异常**：行内「删除」「上线/下线」在确认框中点击取消 → del 与 offline 都用 .catch(err => {}) 静默吞掉取消异常，不发请求、不改变行状态。（`src/views/expert/expertStyle/expertStyle.vue#L382-L385`, `src/views/expert/expertStyle/expertStyle.vue#L406-L417`）
- **边界/异常**：在 $confirm 确认框中点「取消」（或关闭确认框） → batchDel / batchPublish 用 await this.$confirm(...) 且方法外层无 try/catch，sortByName 的 $confirm(...).then(...) 链尾无 catch：取消时 $confirm 的 reject 无人处理，产生未捕获的 Promise rejection（控制台报错），方法中断、不发请求；del / offline 用 .catch(err => {}) 静默吞掉，confirmBatchThumb 用 try/catch 直接 return，均无此问题。（`src/views/expert/expertStyle/expertStyle.vue#L270-L281`, `src/views/expert/expertStyle/expertStyle.vue#L382-L385`, `src/views/expert/expertStyle/expertStyle.vue#L406-L418`, `src/views/expert/expertStyle/expertStyle.vue#L458-L462`, `src/views/expert/expertStyle/expertStyle.vue#L475-L477`, `src/views/expert/expertStyle/expertStyle.vue#L486-L488`）
- **边界/异常**：接口在 axios 层 reject（网络异常）或返回 401 / 556（登录态失效）而非业务 errno !== 0 → 网络异常时 axios 拦截器先弹「后台不能连接，请检查网络或联系协会易系统管理员」再 reject，401 / 556 时拦截器只做登录过期处理（提示「登录过期，请重新登录！」）后 axios 以 undefined 结束，http 封装读取 response.data 时抛 TypeError 并被 reject：两种情况都会让 confirmBatchGuide 的 await batchAddGuide 之后的 loading.close() 不执行，$loading({lock: true}) 全屏遮罩一直保持、无法关闭（方法没有 try/catch/finally，异常成为未捕获 rejection）；requestList 也会停在 tableLoading = true 的 loading 态（请求前已置 true，失败分支未复位且无 catch）；confirmBatchThumb / batchDel / batchPublish / requestDelete / offline / sortByName 的内层请求同样没有 catch 兜底，页面级 success / warning(res.errmsg) 提示不会出现。（`src/views/expert/expertStyle/expertStyle.vue#L235-L251`, `src/views/expert/expertStyle/expertStyle.vue#L324-L351`, `src/views/expert/expertStyle/expertStyle.vue#L388-L395`, `src/views/expert/expertStyle/expertStyle.vue#L454-L497`, `src/plugins/axios.js#L177-L196`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：共享组件 serviceWindow 内部的 serveList / getServiceIdByType / updateSubjectService 三个接口时序，以及「专家咨询可在服务窗口查看」链接跳转 /column/memberServe?type=3 的行为，均由组件自身实现，未纳入本页 apiCalls 与 outboundNavigations。（`src/views/expert/expertStyle/expertStyle.vue#L37`, `src/components/mapDialog/serviceWindow.vue#L62-L104`）
- **[conditional_shared_component]**（`refId=None`）：共享组件 choose-pic 内部相册/文件列表/上传等 6 个接口只在图片选择弹窗打开后按组件内部交互触发，本页仅传入 batchThumbChooseObj 并监听 chooseSuccess 回调。（`src/views/expert/expertStyle/expertStyle.vue#L147-L148`, `src/views/expert/expertStyle/expertStyle.vue#L444-L452`）
