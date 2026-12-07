# `/expert/expertApplyType` — 专家管理 > 专家申请配置

- **`pageId`**：`expert__expertApplyType` · **菜单域**：`expert` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/expert/expertApplyType.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`, `FE-CACHE-01`
- **源码证据**：`src/router/index.js#L3347-L3356`

## 一、页面概览

「专家申请配置」页（/expert/expertApplyType，路由名 expertApplyType）把专家申请的协会级配置、专家类型清单、申请字段合并到同一页面的三个页签里：「基础配置」管允许申请开关、申请资格、只能会员单位申请、申请前言（富文本 Editor）与申请页背景图；「申请类型」与「申请字段」两个页签用 v-if="$adminPerm(3)" 收口到超管（含技术支持 4），前者是类型清单的增删改、启停、模板上传与拖拽排序，后者由共享组件 xhy-form 承担一套所有类型共用的专家字段。左侧菜单显隐由 permission.js 第 42–44 行按后端 res.path 重算（静态路由写了 hidden: true，但没有 meta.adminPerm，走的是 checkPathExistence 分支，静态 hidden 不参与判定），访问准入只受登录态约束。首屏 created 按源码顺序同步发起 4 个初始化请求（专家类型清单、申请说明详情、人员类型清单、Vuex 缓存的表单配置）且互不 await，mounted 里再初始化表格拖拽排序；「返 回」实际走 mixin 的 returnBack → router.go(-1)。

## 二、四层权限与入口约束

- **访问入口**：两个入口都 push('/expert/expertApplyType') 且不带 query：一是「专家管理 -> 专家库」页（src/views/expert/expertList.vue）顶部工具栏「更多功能」下拉里 command=7 的「专家申请配置」项（el-dropdown-item 带 v-if="canEditExpert"，changeBatchOperation → setExpert()），二是「专家管理 -> 入库审核」列表页（src/views/expert/joinReview.vue）顶部的「专家申请配置」按钮 setJoinEx()。已登录管理员亦可直接用 URL 访问。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/expert/expertApplyType`） · 静态隐藏：`True`
- 静态路由表为 /expert/expertApplyType 声明了 meta.hidden = true（title 为「专家申请配置」），但没有 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内
- permission.js 第 42–44 行按 meta.adminPerm 三元分支重算 hidden：本路由没有 adminPerm，走的是 !checkPathExistence(role, route[i].path, path) 分支，静态的 meta.hidden = true 在这条分支里不参与判定；后端 res.path 路由树中存在 /expert/expertApplyType 时 meta.hidden 被重算为 false（左侧导航显示），不存在时重算为 true（左侧导航隐藏）
- 该重算只影响左侧导航是否出现，不改变路由注册与页面可访问性

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 permission.js 第 135 行 whiteList 数组（'/printf'、'/certAutoForNode'、'/member-view-iframe'、'/audit-user-iframe'、'/subFormList'）内，命中不了第 158 行白名单直行分支
- 第 160–168 行：本地 shId / adminId / Authorization 任一缺失即 next({path: '/login'})，因此必须以登录态访问本地址
- 第 170–177 行：动态路由注册完成后只按 to.matched 中带 meta.adminPerm 的记录做级别拦截（级别不足 replace 到 /dashboard/home），本路由未写 adminPerm，命中不了该分支；登录后由 addRoutes 全量注册，后端 res.path 只参与左侧菜单计算，已登录用户可直接访问本地址

### 2.3 页内控件门控（`uiElementGuards`）
- 「申请类型」与「申请字段」两个页签均带 v-if="$adminPerm(3)"，即 getCurrentAdminLevel() >= 3（1 普通 / 2 高级 / 3 超管 / 4 技术支持）；级别不足时这两个页签不渲染，页面上只剩「基础配置」
- xhy-form 仅在 v-if="activeTab === 'field' && formId" 同时成立时挂载：切到「申请字段」页签且拿到专家表单 ID 才渲染，切走即卸载
- formId 为空时显示「还没有配置专家表单，请先到「字段管理 - 专家字段」里配置。」（v-if="!formId"），此时不会回调 getExpertApplyFields
- 申请表模板列：无模板的行显示「未单独上传，用专家表单的模板」；上传按钮文案按 {{ scope.row.docTemplate ? '重新上传' : '上传模板' }} 切换；「删除模板」按钮 v-if="scope.row.docTemplate"
- 默认专家类型（actorTypeId === 0）不可停用、不可删除：启用开关 :disabled="isDefaultType(scope.row)"，操作列「删除」按钮 v-if="!isDefaultType(scope.row)"
- 基础配置「申请页背景」：有图时显示「删除」按钮（v-if="applyForm.applyImg"）与 el-image 预览，无图时显示「暂无图片」
- 「保 存」按钮绑定 :loading="savingApplySetting"、添加弹窗的「确 定」绑定 :loading="saving"，提交中不可重复点击
- 「返 回」按钮无条件渲染（页签栏右上方绝对定位）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：10 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直连 10 条 xhy-api 后端接口（GET /admin/chamberConfig/formConfig、/admin/expertApplyType/list、/admin/actorType/typeList、/admin/expertApply/getExpertApplyFields、/admin/expertApply/getApplyDescribeDetail；POST /admin/expertApplyType/add、/update、/move、/saveDocTemplate、/admin/expertApply/saveApplyDescribe），均由 Spring Security AuthenticationFilter + TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 自动注入 shId 公共参数并附加 MD5 sign / signTimeStamp 签名头，模板上传走 multipart，GET 接口走 query，写接口走 JSON 或 x-www-form-urlencoded（/admin/expertApplyType/move 为表单编码）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（created 内 4 个初始化请求按源码顺序同步发起、无 await 阻塞，异步并发完成） → created 第一行调用 this.getList()：await expertApplyTypeList({shId: this.$getShId()})，errno !== 0 时 $message.warning 后中止；成功时取 res.data 按 (a.sortOrder ?? 0) - (b.sortOrder ?? 0) 升序排列，再用 Promise.all 逐行规范序号 item.sortOrder = index + 1 并对有模板的行 await this.getFileNameByUrlMixin(item.docTemplate) 换出文件名，最后写 this.list 与 this.total。（覆盖 `callId`: expert__expertApplyType__c002__expertApplyTypeList）；结果：专家类型表格数据就绪；序号被强制规范化成 1..n（避免默认行 sort_order = 0 与首个新增类型撞号，拖拽传的正是这个序号），有模板的行显示可点击文件名，其余显示「未单独上传，用专家表单的模板」。 （证据：`src/views/expert/expertApplyType.vue#L222-L231`, `src/views/expert/expertApplyType.vue#L263-L277`, `src/common/mixin.js#L530-L535`）
2. **[created]** 条件：无条件（与其它初始化请求同步发起、无 await 阻塞） → created 第二行调用 this.getApplySetting()：getApplyDescribeDetail({shId: this.$getShId()}) 的 .then(async res) 里先判 errno，再回填 applyForm：id = data.id、introduction 需 await fullTask.getHtmlStr(data.introduction)、applyUserType = Number(data?.applyUserType || 0)、applyClose = Boolean(data?.applyClose || false)、onlyCompanyMember = data.onlyCompanyMember === true、applyImg = data.applyImg || ''。（覆盖 `callId`: expert__expertApplyType__c009__getApplyDescribeDetail）；结果：「基础配置」页签的开关、申请资格单选、富文本前言与背景图预览按后端数据回显；无记录时保持 data 初始值（applyUserType 0、applyClose false、applyImg 空串）。 （证据：`src/views/expert/expertApplyType.vue#L224`, `src/views/expert/expertApplyType.vue#L435-L446`）
3. **[created]** 条件：无条件（与其它初始化请求同步发起、无 await 阻塞） → created 第三行调用 this.getActorTypeOptions()：actorTypeList({shId: this.$getShId(), subjectType: 1}) 只取人员类型（单位类型不能作为专家类型），结果写 this.actorTypeOptions；异常由 try/catch 吞掉只 console.error，不阻断清单加载。（覆盖 `callId`: expert__expertApplyType__c003__actorTypeList）；结果：表格「关联人员类型」列经 getActorTypeName 映射出类型名，新增弹窗的人员类型下拉可用；取不到时该列为空、下拉无选项，但专家类型清单仍正常展示。 （证据：`src/views/expert/expertApplyType.vue#L226`, `src/views/expert/expertApplyType.vue#L257-L261`, `src/views/expert/expertApplyType.vue#L280-L288`）
4. **[created]** 条件：无条件（Vuex 命中缓存时不出网，未命中才发请求） → created 第四行调用 this.getFormConfigMixin()（来自 src/common/mixins/requestDataMixins.js）：先读 Vuex requestDataObj.formConfig，命中直接返回；未命中经 RequestCacheDecorator(getFormConfig, {cacheTimeSec: 1}) 调 GET /admin/chamberConfig/formConfig 并 commit 到 Vuex REQUEST_DATA_Obj.formConfig；.then 中取 res?.expertForm 写入 this.formId。（覆盖 `callId`: expert__expertApplyType__c001__getFormConfig）；结果：formId 决定「申请字段」页签能否挂载 xhy-form：有值时切到该页签才渲染并回调 getExpertApplyFields，无值时显示「还没有配置专家表单…」提示。 （证据：`src/views/expert/expertApplyType.vue#L228-L230`, `src/common/mixins/requestDataMixins.js#L27-L37`）
5. **[mounted]** 条件：无条件 → mounted 调用 this.initializeSortable()：initDraggableUtil({context: this, tableRef: this.$refs.Table, listName: 'list', apiMethod: params => moveExpertApplyType({...params, sortOrder: Math.max(params.sortOrder, 2)}), callback: this.getList, sortableOptions: {filter: '.no-drag', preventOnFilter: false}})，把 Sortable 绑到表格 tbody 上，只有拖拽结束才会发请求。；结果：每行左侧 DraggedSvg 成为拖拽手柄；默认专家类型行（rowClassName 返回 'no-drag'）被 sortableOptions.filter 挡在拖拽之外，且提交的 sortOrder 被强制不小于 2。 （证据：`src/views/expert/expertApplyType.vue#L232-L234`, `src/views/expert/expertApplyType.vue#L252-L255`, `src/views/expert/expertApplyType.vue#L293-L304`, `src/utils/sortOrder.js#L27-L43`）

## 四、用户核心交互流

### 维护专家申请基础配置并保存（含申请页背景图）（`flow_save_base_config`）
- **触发入口**：`保 存` / `@click="saveApplySetting"`（`src/views/expert/expertApplyType.vue#L43`）
- **前置条件**：当前停留在「基础配置」页签（activeTab 初值为 'config'）；申请前言由共享组件 Editor（135Editor）与 applyForm.introduction 双向绑定，「允许申请」开关用 :active-value="false" / :inactive-value="true" 取反存储；「保 存」按钮 :loading="savingApplySetting"，保存期间不可重复点击
  1. 条件：仅在点击「上传图片」选择图片、或点击背景图旁「删除」按钮时 → 上传走 el-upload 的 :http-request="httpRequestApplyImg"：cosUploadFile(file, 'joinexpertdata', 'image') 先传 COS，成功后把地址赋给 applyForm.applyImg 并回调 onSuccess；「删除」按钮只执行 applyForm.applyImg = ''——两条分支都只改前端表单值，不落库。 → 结果：背景图预览立即刷新或变为「暂无图片」；未点保存前刷新页面即丢失。COS 上传 reject 时由 src/api/cos.js 弹错误提示，本页无 catch，onSuccess 不回调、预览不变。 （`src/views/expert/expertApplyType.vue#L25-L40`, `src/views/expert/expertApplyType.vue#L448-L453`）
  2. 条件：无条件 → saveApplySetting()：置 savingApplySetting = true，把 applyImg、applyUserType(Number)、applyClose、onlyCompanyMember 与 await fullTask.setCosUrl(applyForm.introduction) 处理后的前言组装成 params，applyForm.id 非空时补 params.id，然后 await saveApplyDescribe(params) → POST /admin/expertApply/saveApplyDescribe。（`callId`: expert__expertApplyType__c010__saveApplyDescribe） → 结果：errno === 0 提示 success、否则提示 warning；首次保存（applyForm.id 为空）成功后还会再调一次 getApplySetting() 回查 id 与前言；finally 中复位 savingApplySetting。 （`src/views/expert/expertApplyType.vue#L22-L23`, `src/views/expert/expertApplyType.vue#L455-L475`）

### 新增专家类型（关联人员类型）（`flow_add_apply_type`）
- **触发入口**：`添 加` / `@click="openAddDialog"`（`src/views/expert/expertApplyType.vue#L61`）
- **前置条件**：「申请类型」页签可见（v-if="$adminPerm(3)"，getCurrentAdminLevel() >= 3）；弹窗人员类型下拉只列 availableActorTypeOptions：已被现有专家类型占用的 actorTypeId 不再出现
  1. 条件：无条件 → openAddDialog()：清空 form.typeName / form.actorTypeId，await getActorTypeOptions() 重新拉一次人员类型清单（与首屏同一个 /admin/actorType/typeList），完成后 dialogVis = true 打开「添加专家类型」弹窗。 → 结果：弹窗内「专家类型名称」输入框与「人员类型」下拉就绪，下拉选项已剔除被占用的类型。 （`src/views/expert/expertApplyType.vue#L137-L148`, `src/views/expert/expertApplyType.vue#L237-L240`, `src/views/expert/expertApplyType.vue#L306-L311`）
  2. 条件：无条件（先后经过两道前置校验） → confirmAdd()：typeName 去空格后为空则 $message.warning('请输入专家类型名称') 并 return；XhyUtils.isIdEmpty(this.form.actorTypeId) 为真则 $message.warning('请选择人员类型') 并 return；校验通过置 saving = true 后 await addExpertApplyType({shId, typeName, actorTypeId}) → POST /admin/expertApplyType/add（JSON）。（`callId`: expert__expertApplyType__c005__addExpertApplyType） → 结果：errno === 0 时提示 success、dialogVis = false 并 getList() 刷新清单；非 0 只提示 warning 且弹窗保留；finally 复位 saving。 （`src/views/expert/expertApplyType.vue#L313-L336`）

### 改名专家类型（与启停/删除共用同一更新接口）（`flow_rename_type`）
- **触发入口**：`改名` / `@click="renameType(scope.row)"`（`src/views/expert/expertApplyType.vue#L112`）
- **前置条件**：「申请类型」页签可见（v-if="$adminPerm(3)"）；改名按钮没有 isDefaultType 判断，默认专家类型同样可改名
  1. 条件：仅在 $prompt 确认输入时（取消会抛错并被 catch 吞掉直接 return） → renameType(row)：$prompt('请输入专家类型名称', '修改专家类型名称', {inputValue: row.typeName, inputValidator: val => !!String(val || '').trim() || '请输入专家类型名称'})，确认后 await submitUpdate({id: row.id, typeName: String(value).trim()}) → updateExpertApplyType(params) → POST /admin/expertApplyType/update（JSON）。（`callId`: expert__expertApplyType__c006__updateExpertApplyType） → 结果：errno === 0 提示 success 并 getList() 重拉清单（类型名同时是专家库 tab 名与申请页选项名，改完全站同步）；非 0 只提示 warning 不刷新。 （`src/views/expert/expertApplyType.vue#L339-L351`, `src/views/expert/expertApplyType.vue#L354-L362`）

### 启用或停用某个专家类型（`flow_toggle_enable`）
- **触发入口**：`是否启用 el-switch` / `@change="changeEnableStatus(scope.row)"`（`src/views/expert/expertApplyType.vue#L79-L80`）
- **前置条件**：「申请类型」页签可见（v-if="$adminPerm(3)"）；该行不是默认专家类型：:disabled="isDefaultType(scope.row)"，actorTypeId === 0 的行开关直接禁用（停掉会让存量专家从专家库所有 tab 消失）
  1. 条件：无条件（开关已解除禁用） → changeEnableStatus(row) → await submitUpdate({id: row.id, enable: row.enable})，复用同一更新接口 updateExpertApplyType → POST /admin/expertApplyType/update。 → 结果：errno === 0 提示 success 并 getList() 刷新；非 0 提示 warning 但开关视觉状态已先被 v-model 改动，需重新拉列表才回正。 （`src/views/expert/expertApplyType.vue#L76-L82`, `src/views/expert/expertApplyType.vue#L364-L366`）

### 删除非默认的专家类型（`flow_delete_type`）
- **触发入口**：`删除` / `@click="del(scope.row)"`（`src/views/expert/expertApplyType.vue#L113`）
- **前置条件**：「申请类型」页签可见（v-if="$adminPerm(3)"）；v-if="!isDefaultType(scope.row)"：默认专家类型不显示删除按钮；$confirm 二次确认，取消即不发请求
  1. 条件：仅在 $confirm 中被确认时 → del(row)：确认「删除后，该类型下的专家会回到「默认专家」页签（资料不会丢失），确认删除吗？」后 await submitUpdate({id: row.id, deleted: true})，复用 updateExpertApplyType → POST /admin/expertApplyType/update。 → 结果：errno === 0 提示 success 并 getList() 刷新；用户在确认框点「取消」时 $confirm 的 reject 被 catch 捕获后 return，不会发出请求。 （`src/views/expert/expertApplyType.vue#L110-L115`, `src/views/expert/expertApplyType.vue#L368-L376`）

### 为某个专家类型上传申请表 Word 模板（`flow_upload_doc_template`）
- **触发入口**：`上传模板 / 重新上传` / `el-upload :http-request="httpRequestCos" :on-success="(res, file) => uploadSuccess(res, file, scope.row)"`（`src/views/expert/expertApplyType.vue#L93-L101`）
- **前置条件**：「申请类型」页签可见（v-if="$adminPerm(3)"）；el-upload 限定 accept=".doc,.docx"，:before-upload="beforeUploadFile" 会再校验扩展名
  1. 条件：仅在选择了文件时（先于上传执行） → beforeUploadFile(file) 取最后一个点后的扩展名：fileExt !== 'doc' && fileExt !== 'docx' 时 $message.error('只能上传Word文件') 并 return false 中断上传。 → 结果：非 Word 文件不进入上传流程，不出网。 （`src/views/expert/expertApplyType.vue#L386-L394`）
  2. 条件：仅在扩展名校验通过后 → 自定义上传 httpRequestCos({file, onSuccess}) 调 cosUploadFileObj({filePath: file, typeName: 'expertApply', type: 'docx'}) 把文件传到 COS，成功回调 onSuccess(res)。 → 结果：拿到 COS 文件地址，触发 el-upload 的 on-success；cosUploadFileObj reject 时 cos 层已弹错误提示，本页 httpRequestCos 无 catch，on-success 不触发、不会调用 saveDocTemplate。 （`src/views/expert/expertApplyType.vue#L170`, `src/views/expert/expertApplyType.vue#L396-L405`）
  3. 条件：仅在 res 非空时（if (!res) return） → uploadSuccess(res, file, row)：new FormData() 追加 actorTypeId（默认专家类型传 0）与 docTemplate = res，调 saveExpertApplyTypeDocTemplate(params) → POST /admin/expertApplyType/saveDocTemplate（multipart）。（`callId`: expert__expertApplyType__c008__saveExpertApplyTypeDocTemplate） → 结果：errno === 0 提示 success 并 getList() 刷新（模板列显示新文件名）；失败走 catch 弹出 err.errmsg / err.message，兜底文案「保存申请表模板失败，请稍后重试」。 （`src/views/expert/expertApplyType.vue#L407-L421`）

### 删除某个专家类型自己上传的申请表模板（`flow_delete_doc_template`）
- **触发入口**：`删除模板` / `@click="deleteTemplate(scope.row)"`（`src/views/expert/expertApplyType.vue#L102-L105`）
- **前置条件**：「申请类型」页签可见（v-if="$adminPerm(3)"）；v-if="scope.row.docTemplate"：没有模板的行不显示该按钮；$confirm('确认删除此模板吗？') 二次确认
  1. 条件：仅在 $confirm 中被确认时 → deleteTemplate(row)：确认后 await submitUpdate({id: row.id, docTemplate: ''})，复用 updateExpertApplyType → POST /admin/expertApplyType/update。 → 结果：errno === 0 提示 success 并 getList()，模板列回退为「未单独上传，用专家表单的模板」；取消则不请求。 （`src/views/expert/expertApplyType.vue#L83-L109`, `src/views/expert/expertApplyType.vue#L424-L432`）

### 拖拽调整专家类型排序（`flow_drag_sort`）
- **触发入口**：`行首拖拽手柄 DraggedSvg` / `Sortable onEnd → apiMethod(params)`（`src/views/expert/expertApplyType.vue#L66-L68`, `src/utils/sortOrder.js#L75-L104`）
- **前置条件**：「申请类型」页签已渲染且 mounted 中的 initDraggableUtil 已把 Sortable 绑到 .el-table__body-wrapper tbody；默认专家类型行带 rowClassName 返回的 'no-drag'，被 sortableOptions.filter = '.no-drag' 过滤，不能从该行拖起
  1. 条件：仅在拖拽结束且 oldIndex !== newIndex 时 → Sortable 的 onEnd 取目标行 newItem.sortOrder 作为目标位置，调 apiMethod({shId, id: 被拖行 id, sortOrder})；本页 apiMethod 把 sortOrder 强制 Math.max(params.sortOrder, 2) 后调 moveExpertApplyType → POST /admin/expertApplyType/move（默认类型恒占第 1 位）。（`callId`: expert__expertApplyType__c004__moveExpertApplyType） → 结果：errno === 0 提示 success 并 callback() = getList() 重排序号；非 0 提示 warning 并把列表还原成拖拽前顺序；拖拽后 3 秒内再次拖拽只提示「操作过于频繁，请过3秒再试」且列表还原。 （`src/views/expert/expertApplyType.vue#L293-L304`, `src/utils/sortOrder.js#L82-L126`）

### 切到「申请字段」页签维护共用的专家字段（`flow_open_field_tab`）
- **触发入口**：`申请字段（页签）` / `el-tabs v-model="activeTab" 切到 name="field" 页签`（`src/views/expert/expertApplyType.vue#L6`, `src/views/expert/expertApplyType.vue#L121`）
- **前置条件**：「申请字段」页签可见（v-if="$adminPerm(3)"）；formId 非空（来自 getFormConfigMixin 返回的 expertForm）
  1. 条件：仅在 activeTab === 'field' && formId 同时成立时 → 挂载共享组件 xhy-form，传入 :form-id="formId"、:InjectGetPagesList="getExpertApplyFields"、:apiMethods="{formHasRequired: updateApplyFieldRequired, formDelete: deleteApplyField}" 等配置；组件索取页清单时回调 getExpertApplyFields() → expertApplyFields({shId: this.$getShId()}) → GET /admin/expertApply/getExpertApplyFields。（`callId`: expert__expertApplyType__c007__expertApplyFields） → 结果：取回 res?.data || [] 作为专家表单的页/字段清单交由 xhy-form 渲染字段配置界面（该方法未判 errno，异常时同样落到空数组）；切走页签即卸载组件，再切回会重新挂载并再次回调。 （`src/views/expert/expertApplyType.vue#L121-L134`, `src/views/expert/expertApplyType.vue#L381-L384`）

### 从专家申请配置返回来源页（`flow_return_back`）
- **触发入口**：`返 回` / `@click="returnBack"`（`src/views/expert/expertApplyType.vue#L4`）
- **前置条件**：「返 回」按钮无条件渲染（页签右上方绝对定位）
  1. 条件：无条件 → 本页 methods 未定义 returnBack，模板实际命中 src/common/mixin.js 的 returnBack()：先 this.$closeTagView() 关闭当前标签页，再 this.$router.go(-1) 回退。 → 结果：关闭本页多标签并回到来源页（专家库或入库审核）。 （`src/views/expert/expertApplyType.vue#L4`, `src/common/mixin.js#L422-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `expert__expertApplyType__c001__getFormConfig` | getFormConfigMixin | `GET /admin/chamberConfig/formConfig` | `2d634e51ae806676055857e8def08fa8e445f378df06f715ec30cc4e78ccc51d` | if (resData) return resData; | `src/common/mixins/requestDataMixins.js#L33` |
| `expert__expertApplyType__c002__expertApplyTypeList` | 初始化/加载 | `GET /admin/expertApplyType/list` | `6c1eecca018f16393ab8ac32ed652e17b245e85214548f99bd19442ce683d933` | - | `src/views/expert/expertApplyType.vue#L264` |
| `expert__expertApplyType__c003__actorTypeList` | getActorTypeOptions | `GET /admin/actorType/typeList` | `24dfe64a447fe9e447dafe5dac033167907fa64d260a3cbc9c2d93f97295ea05` | - | `src/views/expert/expertApplyType.vue#L282` |
| `expert__expertApplyType__c004__moveExpertApplyType` | apiMethod | `POST /admin/expertApplyType/move` | `574f3369aa6c97371f1e0b645a5843d383428d835c8000b037b409b5e517f33c` | - | `src/views/expert/expertApplyType.vue#L300` |
| `expert__expertApplyType__c005__addExpertApplyType` | 确 定 | `POST /admin/expertApplyType/add` | `abab2adbd1c9ebb58ed3e5ba2ddf26c5699f026d7d62458570fd6a39d05423e6` | if (!typeName) return this.$message.warning('请输入专家类型名称'); ; if (XhyUtils.isIdEmpty(this.form.actorTypeId)) { return this.$message.warning('请选择人员类型'); } | `src/views/expert/expertApplyType.vue#L323-L327` |
| `expert__expertApplyType__c006__updateExpertApplyType` | submitUpdate | `POST /admin/expertApplyType/update` | `601bec4bec532a67afb761b1e25fa614d2adb99013012500cd49311f9090ec24` | - | `src/views/expert/expertApplyType.vue#L356` |
| `expert__expertApplyType__c007__expertApplyFields` | getExpertApplyFields | `GET /admin/expertApply/getExpertApplyFields` | `94273203b331d3e23783bc8ad535e4a1f0cbbf15b1d069fab33d7fe83c7a0c48` | - | `src/views/expert/expertApplyType.vue#L382` |
| `expert__expertApplyType__c008__saveExpertApplyTypeDocTemplate` | uploadSuccess | `POST /admin/expertApplyType/saveDocTemplate` | `85e54d1aaaff3eaeb5ccd44da0b9b0a4c89e9b07b4131e86b77f267e635f0ca7` | if (!res) return; | `src/views/expert/expertApplyType.vue#L414` |
| `expert__expertApplyType__c009__getApplyDescribeDetail` | getApplySetting | `GET /admin/expertApply/getApplyDescribeDetail` | `56bb07d9c9435dd8372cc807cbae468ab4a1994064ef550cd90025b818b22ec2` | - | `src/views/expert/expertApplyType.vue#L436` |
| `expert__expertApplyType__c010__saveApplyDescribe` | 保 存 | `POST /admin/expertApply/saveApplyDescribe` | `899642fd275abd1b084ececd1b533a57e0433b6bfe9b21831bdd35f5d2ab7d61` | - | `src/views/expert/expertApplyType.vue#L469` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `expert__expertApplyType__c002__expertApplyTypeList` | `data.sort` | `sort` | 是 | - | `src/views/expert/expertApplyType.vue#L268` |
| `expert__expertApplyType__c009__getApplyDescribeDetail` | `data.id` | `id` | 是 | - | `src/views/expert/expertApplyType.vue#L439` |
| `expert__expertApplyType__c009__getApplyDescribeDetail` | `data.introduction` | `introduction` | 是 | - | `src/views/expert/expertApplyType.vue#L440` |
| `expert__expertApplyType__c009__getApplyDescribeDetail` | `data.applyUserType` | `applyUserType` | 是 | - | `src/views/expert/expertApplyType.vue#L441` |
| `expert__expertApplyType__c009__getApplyDescribeDetail` | `data.applyClose` | `applyClose` | 是 | - | `src/views/expert/expertApplyType.vue#L442` |
| `expert__expertApplyType__c009__getApplyDescribeDetail` | `data.onlyCompanyMember` | `onlyCompanyMember` | 是 | - | `src/views/expert/expertApplyType.vue#L443` |
| `expert__expertApplyType__c009__getApplyDescribeDetail` | `data.applyImg` | `applyImg` | 是 | - | `src/views/expert/expertApplyType.vue#L444` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__135Editor`（`src/components/135Editor.vue`，确定性：`confirmed`）
  - `comp__components__column__DraggedSvg`（`src/components/column/DraggedSvg.vue`，确定性：`conditional`）
  - `comp__components__xhyForm__xhyForm`（`src/components/xhyForm/xhyForm.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__135Editor`：「申请前言」使用共享富文本组件 Editor（tagName Editor，id/key 均为 editorInt，:config-height="500"），v-model 绑定 applyForm.introduction；保存前由 fullTask.setCosUrl 把正文内图片落 COS。（`src/views/expert/expertApplyType.vue#L22-L23`, `src/views/expert/expertApplyType.vue#L464-L465`）
- **[shared_component_open]** `comp__components__column__DraggedSvg`：申请类型表格首列渲染共享拖拽手柄 DraggedSvg（tagName DraggedSvg），配合 Sortable 的 handle: '.draggedSvg' 完成行拖拽排序。（`src/views/expert/expertApplyType.vue#L66-L68`, `src/utils/sortOrder.js#L75-L77`）
- **[shared_component_open]** `comp__components__xhyForm__xhyForm`：「申请字段」页签挂载共享表单配置组件 xhy-form（内部 25 个接口，含字段增删改、默认页与数据源选项），本页只通过 :form-id、:InjectGetPagesList 与 :apiMethods 覆盖 formHasRequired / formDelete 两个回调。（`src/views/expert/expertApplyType.vue#L127-L134`, `src/views/expert/expertApplyType.vue#L290-L291`）
- **[file_upload_cos]** `src/api/cos.js#cosUploadFileObj / src/api/cos.js#cosUploadFile`：两处直传 COS：申请表模板走 cosUploadFileObj({filePath, typeName: 'expertApply', type: 'docx'})；申请页背景图走 cosUploadFile(file, 'joinexpertdata', 'image')。（`src/views/expert/expertApplyType.vue#L170`, `src/views/expert/expertApplyType.vue#L396-L405`, `src/views/expert/expertApplyType.vue#L448-L453`）
- **[vuex_write]** `Vuex:REQUEST_DATA_Obj.formConfig`：getFormConfigMixin 在 Vuex 未命中缓存时请求 /admin/chamberConfig/formConfig 并 commit('REQUEST_DATA_Obj', {...requestDataObj, formConfig: res}) 回填，后续页面复用同一份表单配置。（`src/common/mixins/requestDataMixins.js#L27-L37`）
- **[api_mutation]** `/admin/expertApplyType/add|update|move|saveDocTemplate、/admin/expertApply/saveApplyDescribe`：写操作集中在两处：类型维护（新增 / 改名 / 启停 / 删除 / 删模板统一走 update，模板上传走 saveDocTemplate，拖拽排序走 move）与申请页设置（saveApplyDescribe）。（`src/views/expert/expertApplyType.vue#L313-L336`, `src/views/expert/expertApplyType.vue#L354-L376`, `src/views/expert/expertApplyType.vue#L455-L475`）
- **[route_navigation]** `router.go(-1)`：「返 回」走 mixin 的 returnBack()：先 $closeTagView() 再 this.$router.go(-1)。（`src/common/mixin.js#L422-L426`, `src/views/expert/expertApplyType.vue#L4`）

- **边界/异常**：/admin/expertApplyType/list 返回 errno !== 0 → 只弹出 $message.warning(res.errmsg)，this.list / this.total 不更新，申请类型表格保持空表（「数量：0」）。（`src/views/expert/expertApplyType.vue#L263-L266`）
- **边界/异常**：/admin/actorType/typeList 请求抛异常 → 被 getActorTypeOptions 的 try/catch 吞掉，只 console.error('获取人员类型清单失败:', e)；「关联人员类型」列为空、新增弹窗下拉无选项，但类型清单本身不受影响。（`src/views/expert/expertApplyType.vue#L280-L288`）
- **边界/异常**：/admin/chamberConfig/formConfig 未返回 expertForm → formId 为空串，「申请字段」页签显示「还没有配置专家表单，请先到「字段管理 - 专家字段」里配置。」，xhy-form 因 v-if="activeTab === 'field' && formId" 不挂载，getExpertApplyFields 也不会被回调。（`src/views/expert/expertApplyType.vue#L127-L133`, `src/views/expert/expertApplyType.vue#L228-L230`）
- **边界/异常**：当前管理员级别 < 3（$adminPerm(3) 为 false） → 「申请类型」「申请字段」两个页签都不渲染（用 v-if 而非 v-permission 指令，避免 el-tab-pane 被直接删 DOM 而不走 Vue 回收），页面只剩「基础配置」。（`src/views/expert/expertApplyType.vue#L49-L51`, `src/views/expert/expertApplyType.vue#L119-L121`, `src/common/vueUtils.js#L56-L60`）
- **边界/异常**：新增时名称为空或人员类型未选 → 分别提示「请输入专家类型名称」「请选择人员类型」并 return，不发起 /admin/expertApplyType/add。（`src/views/expert/expertApplyType.vue#L313-L319`）
- **边界/异常**：上传模板选择的不是 doc / docx → beforeUploadFile 返回 false 并提示「只能上传Word文件」，上传中断，不会触发 COS 上传与 saveDocTemplate。（`src/views/expert/expertApplyType.vue#L386-L394`）
- **边界/异常**：操作的是默认专家类型（actorTypeId === 0） → 启用开关被 :disabled="isDefaultType(scope.row)" 禁用、「删除」按钮 v-if="!isDefaultType(scope.row)" 不渲染，只能改名或上传/删除模板；该行还带 no-drag 不能参与拖拽。（`src/views/expert/expertApplyType.vue#L76-L82`, `src/views/expert/expertApplyType.vue#L110-L115`, `src/views/expert/expertApplyType.vue#L248-L255`）
- **边界/异常**：拖拽后 3 秒内再次拖拽，或拖到自己原来的位置 → 节流期内提示「操作过于频繁，请过3秒再试」并把列表还原；oldIndex === newIndex 时直接 return，不发 /admin/expertApplyType/move。（`src/utils/sortOrder.js#L83-L94`, `src/utils/sortOrder.js#L119-L125`）
- **边界/异常**：initDraggableUtil 找不到表格 tbody（例如「申请类型」页签因权限未渲染、$refs.Table 为空且页面无其它表格） → 打印 console.error('Element not found for selector: .el-table__body-wrapper tbody') 并返回 null，本页拖拽排序不可用，其余操作不受影响。（`src/utils/sortOrder.js#L39-L43`, `src/views/expert/expertApplyType.vue#L65`, `src/views/expert/expertApplyType.vue#L293-L304`）
- **边界/异常**：/admin/expertApply/getExpertApplyFields 返回 errno !== 0 → getExpertApplyFields 未判 errno，直接 return res?.data || []，字段清单表现为空数组（页面无错误提示），xhy-form 显示空字段列表。（`src/views/expert/expertApplyType.vue#L381-L384`）
- **边界/异常**：用户取消添加 / 删除 / 删模板的确认框 → confirmAdd 无确认框；del 与 deleteTemplate 的 $confirm reject 被 catch 捕获后 return，$prompt 取消同样被 catch 吞掉，均不发起写请求。（`src/views/expert/expertApplyType.vue#L339-L349`, `src/views/expert/expertApplyType.vue#L368-L374`, `src/views/expert/expertApplyType.vue#L424-L430`）
- **边界/异常**：任一接口在请求层 reject（网络/技术错误，http 层 Promise reject，非 res.errno !== 0） → getList 与 getApplySetting 的 Promise 都没有 catch（getApplySetting 的 .then 回调是 async，内部 await 失败同样外泄）；confirmAdd、saveApplySetting 只有 try/finally，复位 saving / savingApplySetting 后继续抛出；submitUpdate 仅 console.error 不提示用户——均产生未捕获 rejection。COS 上传 reject 时由 src/api/cos.js 弹错误提示，本页无 catch、不会调用 onSuccess 也不会落库。（`src/views/expert/expertApplyType.vue#L263-L277`, `src/views/expert/expertApplyType.vue#L435-L446`, `src/views/expert/expertApplyType.vue#L313-L336`, `src/views/expert/expertApplyType.vue#L354-L362`, `src/views/expert/expertApplyType.vue#L455-L475`, `src/api/cos.js#L175-L192`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：xhy-form（内部 25 个接口，含 getDataList、previewStatFields、openDefaultPages、getDataSourceOptions 等）承载「申请字段」页签的全部字段增删改与预览逻辑，本页只注入 :form-id、:InjectGetPagesList 与 :apiMethods 两个回调（formHasRequired → updateApplyFieldRequired、formDelete → deleteApplyField）；这些内部调用与交互不在本页入口切片内。（`src/views/expert/expertApplyType.vue#L127-L134`, `src/views/expert/expertApplyType.vue#L290-L291`）
- **[runtime_dependent]**（`refId=None`）：拖拽能力依赖运行时 DOM：Sortable 目标元素取自 this.$refs.Table 的 .el-table__body-wrapper tbody，而该表格位于 v-if="$adminPerm(3)" 的页签内；权限不足或表格尚未渲染时绑定失败返回 null，页面不会报错但排序功能静默失效。（`src/utils/sortOrder.js#L39-L43`, `src/views/expert/expertApplyType.vue#L51-L65`）
