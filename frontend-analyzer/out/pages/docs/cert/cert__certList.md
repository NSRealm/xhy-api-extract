# `/cert/certList` — 证书管理 > 证书模板

- **`pageId`**：`cert__certList` · **菜单域**：`cert` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/cert/certList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3190-L3197`

## 一、页面概览

「证书模板」页（/cert/certList）位于「证书管理 -> 证书模板」，是证书模板的列表与配置中枢：按证书类型（全部 / 单位证书 / 人员证书）、证书名称关键字与流程配置类型（全部 / 证书申请 / 证书变更）筛选模板，并提供添加模板、编辑、字段配置、复制、删除、查询配置、底板切换与申请/变更流程绑定等操作。左侧菜单显隐由后端 res.path 动态重算（仅影响导航展示），但登录后可直接 URL 直达，且本路由无 meta.adminPerm 级别限制。首屏 created 内按源码顺序先后发起 /admin/classification/getList（证书分类映射，供「证书分类」列渲染）与 /admin/cert/certList（模板列表）两个请求，两者均未加 await 阻塞、异步并发完成。默认证书设置由共享组件 cert-template-set 承担，底板预览复用 certTemp，查询配置弹窗内嵌 set-list-field / checkbox-group-field / search-rule-panel，并跨页跳转 cert__certTemEdit、cert__certSet、cert__certTag、process__list、process__formList。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「证书管理 -> 证书模板」进入 /cert/certList；也可由已登录管理员直接输入 URL 访问。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/cert/certList`） · 静态隐藏：`False`
- 静态路由表中该子路由只声明了 path / name / component / meta.title（「证书模板」），没有静态隐藏标记（staticHidden: false），也没有 meta.adminPerm，且不在 permission.js 的硬编码隐藏名单内
- 左侧菜单显隐由 permission.js 第 42–44 行按后端返回的角色菜单重算 child.meta.hidden：child.meta.adminPerm 为空时取 !checkPathExistence(role, route[i].path, path)，即后端菜单返回 /cert/certList 时左侧显示、未返回时隐藏；该计算只改导航展示，不改变路由注册

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在白名单 whiteList 内且 requiresLogin: true，未登录时 permission.js 第 160–168 行判断 !getShId() || !getAdminId() || !getAuthorization() 成立，重定向至 /login（本地 hiddenXhy === '1' 时附带 query.type=1）
- 登录后 beforeEach 先经 loadChamberRoutes 取回角色菜单，再由 getAddRoute 把 asyncRouterMap 全量 addRoutes 注册，守卫只按登录态与 to.matched[].meta.adminPerm 拦截，不按后端菜单路径拦截 URL 直达
- 本路由没有 meta.adminPerm（adminPermGuardLevel: None），getAddRoute 也不做 proRouter 物理裁剪，因此任何已登录管理员都可直达

### 2.3 页内控件门控（`uiElementGuards`）
- 操作列按行数据分叉：v-if="scope.row.shId !== 0" 显示「编辑」「字段」「复制」「删除」「查询配置」；v-if="scope.row.shId === 0" 只显示「底板」；「申请流程」按钮对全部行可见
- 底板弹窗标题栏「底板一 / 底板二」切换区仅在 v-if="Math.abs(templateId) === 1" 时渲染，其余证书只展示底板预览
- 默认底板状态按 userTempType 与 templateId 三态互斥渲染：userTempType === 1 且 templateId === -1 → 「默认底板」（带 el-icon-star-on），否则带 el-icon-star-off 的「设置为默认底板」；userTempType === 2 且 templateId === 1 → 「默认底板」，否则「设置为默认底板」
- 申请流程弹窗的两个配置区分别由 v-if="currentConfigType === 1"（申请流程）与 v-if="currentConfigType === 2"（变更流程）控制，两个配置区各自带「去设置」按钮跳流程列表 / 表单列表
- 查询配置弹窗：「列表字段」页签在 v-if="certFormId" 成立时挂载 set-list-field，否则只显示「暂无字段数据」；「详情字段」页签在 v-if="fields.length" 时挂载 checkbox-group-field；「查询字段」页签在 !searchShow 时只提示「开启查询后可配置查询字段」，v-else 才挂载 search-rule-panel

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：15 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页共 16 处前端调用点，其中 15 处命中后端契约（对应 15 条去重后端路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。其余 1 处调用（/admin/cert/updatePlate（UNMATCHED_FRONTEND_ONLY））未匹配到后端 v1 契约路由，其服务端鉴权策略暂无法基于后端契约断言。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 中第一句调用 getCertTagList()：以 {shId: this.$getShId(), type: 13, page: 1, size: 10000} 拉取证书分类，res.errno !== 0 时静默 return，成功时把 res.data.list 归约成 certTagMap（item.id -> item.tagName）。（覆盖 `callId`: cert__certList__c006__classificationList）；结果：证书分类 id 到名称的映射就绪，表格「证书分类」列按 certTagMap[scope.row.classificationId] || '-' 渲染。 （证据：`src/views/cert/certList.vue#L309-L312`, `src/views/cert/certList.vue#L469-L480`, `src/views/cert/certList.vue#L46-L50`）
2. **[created]** 条件：无条件 → created 中第二句调用 async getCertList()：params = {shId: this.$getShId(), keyword: this.keyword}，仅当 this.type !== -1 时补 params.type、仅当 this.auditType !== -1 时补 params.auditType；先置 tableLoading = true，await certList(params) 后若 res.errno !== 0 直接 this.$message.warning(res.errmsg) 并 return，否则 this.list = res.data || [] 并 tableLoading = false。与第 1 步在同一 created 内先后调用、没有 await 阻塞彼此，首屏两个请求异步并发完成。（覆盖 `callId`: cert__certList__c002__certList）；结果：默认 type = -1、auditType = -1、keyword = ''，即首屏加载全部证书模板；v-loading="tableLoading" 绑定的表格开始渲染行数据。 （证据：`src/views/cert/certList.vue#L309-L312`, `src/views/cert/certList.vue#L336-L348`, `src/views/cert/certList.vue#L36-L38`）

## 四、用户核心交互流

### 按证书类型筛选模板列表（`flow_filter_cert_type`）
- **触发入口**：`「证书类型」下拉（全部 / 单位证书 / 人员证书）` / `@change="getCertList"`（`src/views/cert/certList.vue#L7-L11`）
- **前置条件**：选项取值为 :value="-1"（全部）、:value="1"（单位证书）、:value="2"（人员证书）
  1. 条件：无条件 → 下拉 change 事件直接绑定 getCertList，重新组装 params 时仅当 this.type !== -1 才注入 type，然后重新拉取列表。（`callId`: cert__certList__c002__certList） → 结果：列表按所选证书类型刷新；选择「全部」时 params 不带 type 字段。 （`src/views/cert/certList.vue#L7-L11`, `src/views/cert/certList.vue#L336-L348`）

### 按证书名称关键字搜索（`flow_search_keyword`）
- **触发入口**：`「搜索证书名称」输入框` / `@input="_search"`（`src/views/cert/certList.vue#L14-L15`）
- **前置条件**：输入框 maxlength="20"、clearable，v-model 绑定 this.keyword
  1. 条件：无条件（每次 input 事件触发，无防抖） → _search() 先把 this.page = 1，再调用 getCertList()，keyword 由 v-model 同步后作为 keyword 参数上送。（`callId`: cert__certList__c002__certList） → 结果：列表按名称关键字过滤；每次输入都会重发一次列表请求。 （`src/views/cert/certList.vue#L14-L15`, `src/views/cert/certList.vue#L458-L461`）

### 按流程配置类型筛选模板列表（`flow_filter_audit_type`）
- **触发入口**：`第二个下拉（全部 / 证书申请 / 证书变更，模板中无文字标题）` / `@change="getCertList"`（`src/views/cert/certList.vue#L18-L22`）
- **前置条件**：选项取值为 :value="-1"（全部）、:value="1"（证书申请）、:value="2"（证书变更）；data 注释标明 auditType 为「流程配置筛选」
  1. 条件：无条件 → change 触发 getCertList()，params 中仅当 this.auditType !== -1 才注入 auditType。（`callId`: cert__certList__c002__certList） → 结果：列表按是否配置了证书申请 / 变更流程刷新。 （`src/views/cert/certList.vue#L18-L22`, `src/views/cert/certList.vue#L336-L348`）

### 添加证书模板（`flow_add_cert`）
- **触发入口**：`「添加证书模板」（el-icon-plus + 文字）` / `@click="addCert()"`（`src/views/cert/certList.vue#L29-L31`）
- **前置条件**：按钮始终渲染，无权限或数据前置条件
  1. 条件：无条件 → addCert() 执行 this.$router.push({path: '/cert/certTemEdit'})，不带任何 query。 → 结果：跳转到「编辑证书」页（空表单，新建模板）。 （`src/views/cert/certList.vue#L29-L31`, `src/views/cert/certList.vue#L367-L371`）

### 编辑证书模板（先查默认模板再决定跳转参数）（`flow_edit_cert`）
- **触发入口**：`操作列「编辑」` / `@click="certEdit(scope.row)"`（`src/views/cert/certList.vue#L56`）
- **前置条件**：按钮由 v-if="scope.row.shId !== 0" 控制，默认证书模板行不显示
  1. 条件：无条件 → async certEdit(row) 先 await getTemplateCertSet({shId: this.$getShId()})，取 res.data，再计算 memberCert = row.id === res?.defaultCompanyCert || row.id === res?.defaultPersonalCert。（`callId`: cert__certList__c003__getTemplateCertSet） → 结果：得到当前行是否为协会默认的单位 / 个人会员证书。 （`src/views/cert/certList.vue#L386-L391`）
  2. 条件：无条件（memberCert 只影响 query 内容） → this.$router.push({path: '/cert/certTemEdit', query: memberCert ? {id: row.id, memberCert: memberCert * 1} : {id: row.id}})。 → 结果：跳转「编辑证书」页；默认会员证书额外携带 memberCert=1，普通模板只携带 id。 （`src/views/cert/certList.vue#L392-L399`）

### 打开证书模板的字段配置页（`flow_field_set`）
- **触发入口**：`操作列「字段」` / `@click="certSet(scope.row)"`（`src/views/cert/certList.vue#L57`）
- **前置条件**：按钮由 v-if="scope.row.shId !== 0" 控制，默认证书模板行不显示
  1. 条件：无条件 → certSet(row) 执行 this.$router.push({path: '/cert/certSet', query: {id: row.id, formId: row.formId, certName: row.certName, templateId: row.templateId, certType: row.type || 1}})。 → 结果：跳转「配置证书模板」页，并把 id / formId / certName / templateId / certType 通过 URL query 交给 cert__certSet —— 目标页的 certFormId 完全依赖这里的 formId 传入。 （`src/views/cert/certList.vue#L57`, `src/views/cert/certList.vue#L373-L384`）

### 复制证书模板（`flow_copy_cert`）
- **触发入口**：`操作列「复制」→ 弹窗「确 定」` / `@click="certCopyClick(scope.row)" / @click="confirmCopyCert()"`（`src/views/cert/certList.vue#L58`, `src/views/cert/certList.vue#L114`）
- **前置条件**：「复制」按钮由 v-if="scope.row.shId !== 0" 控制；弹窗内「新证书的名称」为必填项（el-form-item class="required"），但无 el-form rules，实际由 confirmCopyCert 内的 if 判断拦截
  1. 条件：无条件 → certCopyClick(row) 置 certCopyOperateDia.visible = true，并把 copyParams.certId = row.id、copyParams.newCertName = row.certName 预填到「证书复制」弹窗。 → 结果：弹窗打开，新证书名称默认填入原证书名称。 （`src/views/cert/certList.vue#L58`, `src/views/cert/certList.vue#L402-L407`）
  2. 条件：无条件 → 点「确 定」：若 this.certCopyOperateDia.btnLoading 为真直接 return；若 !copyParams.certId 返回 this.$message.info('请重新点击复制！')；若 !copyParams.newCertName 返回 this.$message.warning('证书名称不能为空！')；校验通过后置 btnLoading = true，以 {shId: this.$getShId(), certId, newCertName} 调用 copyCert。（`callId`: cert__certList__c004__copyCert） → 结果：后端执行复制；返回后按 res.errno === 0 ? 'success' : 'warning' 弹出 res.errmsg。 （`src/views/cert/certList.vue#L410-L425`）
  3. 条件：仅在 res.errno === 0 时 → 关闭弹窗并调用 getCertList() 重新拉取列表；无论成功失败都在 finally 中把 btnLoading 复位为 false。 → 结果：列表出现新复制的模板；失败时弹窗保持打开以便改名重试。 （`src/views/cert/certList.vue#L426-L434`）

### 删除证书模板（`flow_delete_cert`）
- **触发入口**：`操作列「删除」` / `@click="certDel(scope.row)"`（`src/views/cert/certList.vue#L59`）
- **前置条件**：「删除」按钮由 v-if="scope.row.shId !== 0" 控制；二次确认弹窗文案：您确定要删除证书【${certName}】吗？删除后关联数据会丢失且不可恢复，请谨慎操作！（type: 'warning'）
  1. 条件：仅在 id 非空时（if (!id) return） → async certDel({id, certName}) 先 await this.$confirm(删除提示, '提示', {type: 'warning'}) 等待用户确认。 → 结果：用户点「确定」才继续；点「取消」时 $confirm 的 Promise rejection 未被捕获，后续删除逻辑不执行。 （`src/views/cert/certList.vue#L437-L445`）
  2. 条件：确认之后无条件 → await deleteCert({certId: id})，再按 res.errno === 0 ? 'success' : 'warning' 弹出 res.errmsg。（`callId`: cert__certList__c005__deleteCert） → 结果：后端删除该模板并回显结果提示。 （`src/views/cert/certList.vue#L447-L449`）
  3. 条件：仅在 res.errno === 0 时 → 调用 getCertList() 刷新列表。 → 结果：被删模板从列表消失。 （`src/views/cert/certList.vue#L450-L450`）

### 查看证书底板并设置默认底板（`flow_default_plate`）
- **触发入口**：`操作列「底板」（默认模板行）→ 弹窗内「默认底板」/「设置为默认底板」` / `@click="showtemplateUrl(scope.row)" / @click="setDefaultCertTemp(...)"`（`src/views/cert/certList.vue#L63`, `src/views/cert/certList.vue#L81-L95`）
- **前置条件**：「底板」按钮由 v-if="scope.row.shId === 0" 控制，即只有协会内置默认模板行才显示；「底板一 / 底板二」切换区仅 v-if="Math.abs(templateId) === 1" 时渲染
  1. 条件：无条件 → showtemplateUrl(row)：row.templateId === 1 时 userTempType = 2，否则 userTempType = 1；templateId = row.templateId；certForm.id = row.id、certForm.certName = row.certName；certType = row.type；showtemplateUrlVis = true。 → 结果：「证书底板」弹窗打开，弹窗宽度由 Math.abs(templateId) === 1 && userTempType * 1 === 1 ? '370px' : '770px' 决定，弹窗内 certTemp 以 :certType、:templateId="Math.abs(templateId)"、:userTempType、onlyShow 只读预览底板。 （`src/views/cert/certList.vue#L71-L101`, `src/views/cert/certList.vue#L350-L365`）
  2. 条件：仅在点击「默认底板」（value === 'default'）时 → setDefaultCertTemp('default') 直接 return this.$message.warning('该底板已经设为默认底板，请不要重复设置！')，不发请求。 → 结果：仅提示重复设置，无后端交互。 （`src/views/cert/certList.vue#L316-L319`）
  3. 条件：仅在 Math.abs(value) === 1（点击「设置为默认底板」，value 为 -1 或 1）时 → 组装 {shId: this.$getShId(), certId: this.certForm.id, template: value} 调用 updatePlate；返回后按 res.errno === 0 ? 'success' : 'warning' 弹出 res.errmsg。（`callId`: cert__certList__c001__updatePlate） → 结果：后端切换该证书模板使用的底板（-1 竖版 / 1 横版）。 （`src/views/cert/certList.vue#L319-L327`）
  4. 条件：仅在 res.errno === 0 时 → this.templateId = value 更新弹窗内状态并调用 getCertList() 刷新列表。 → 结果：弹窗内「默认底板 / 设置为默认底板」文本随 templateId 翻转，列表同步刷新。 （`src/views/cert/certList.vue#L328-L332`）

### 打开「查询配置」弹窗并加载字段（`flow_query_setting_open`）
- **触发入口**：`操作列「查询配置」` / `@click="externalQuerySetting(scope.row)"`（`src/views/cert/certList.vue#L60`）
- **前置条件**：「查询配置」按钮由 v-if="scope.row.shId !== 0" 控制；弹窗以 append-to-body、:close-on-click-modal="false" 打开，关闭走 :before-close="handleClose"
  1. 条件：无条件 → externalQuerySetting(row) 调用 this.$refs.certQuerySetting.open(row)；弹窗 open() 依次写入 certId = row.id、certFormId = row.formId、certType = row.type，searchShow / directoryShow 用 Boolean(row.searchShow) / Boolean(row.directoryShow) 归一，activeTab = 'list'，dialogVis = true，随后 await loadFields()。 → 结果：「查询配置」弹窗以「列表字段」页签打开。 （`src/views/cert/certList.vue#L137-L137`, `src/views/cert/certList.vue#L454-L456`, `src/views/cert/components/certQuerySettingDialog.vue#L100-L108`）
  2. 条件：无条件（loadFields 内部 try/catch，失败只 console.error） → loadFields() 先 this.fields = await FormUtils.getFirstFieldList({formId: this.certFormId}) || []，再 this.selectDetailFieldList = await this.requestSelectField(1) || []，最后映射出 selectDetailFieldIds。（`callId`: cert__certList__c012__selectedFields） → 结果：三个页签的候选字段与已勾选详情字段（location=1）就绪；errno !== 0 时 requestSelectField 会 warning(res.errmsg) 并返回 []。 （`src/views/cert/components/certQuerySettingDialog.vue#L132-L154`）
  3. 条件：仅在 this.searchShow && this.$refs.queryPanel 成立时 → await this.$nextTick() 后调用 this.$refs.queryPanel.load()（search-rule-panel 的 load），异常被 catch 住并 console.error('加载查询字段失败:', error)。 → 结果：证书已开启查询时，查询字段面板在用户不切页签的情况下也已载入线上配置。 （`src/views/cert/components/certQuerySettingDialog.vue#L109-L117`, `src/views/cert/components/certQuerySettingDialog.vue#L51-L52`）

### 即时切换「开启查询」与「展示名录」（`flow_query_switch`）
- **触发入口**：`「开启查询」el-switch / 「展示名录」el-switch` / `@change="changeSearchShow" / @change="changeDirectoryShow"`（`src/views/cert/components/certQuerySettingDialog.vue#L7-L7`, `src/views/cert/components/certQuerySettingDialog.vue#L19-L19`）
- **前置条件**：两个开关的初值取自列表行数据 row.searchShow / row.directoryShow（Boolean 归一）
  1. 条件：无条件（切换即保存，无二次确认） → changeSearchShow() 以 {shId: this.$getShId(), certId: this.certId} 调用 updateCertSearchShow；成功后 this.$message.success(this.searchShow ? '已开启查询' : '已关闭查询')、$emit('refresh')，若 this.searchShow 为真再 await nextTick 后 queryPanel.load()；catch 中把 this.searchShow 取反回滚。（`callId`: cert__certList__c015__updateCertSearchShow） → 结果：关闭后官网证书查询页与小程序证书名称下拉都不再出现该证书；重新开启只恢复总闸，已配的查询字段保留。 （`src/views/cert/components/certQuerySettingDialog.vue#L186-L202`, `src/views/cert/components/certQuerySettingDialog.vue#L8-L15`）
  2. 条件：无条件（切换即保存，无二次确认） → changeDirectoryShow() 以 {certId: this.certId} 调用 updateCertDirectoryShow；成功后 this.$message.success(this.directoryShow ? '已展示在证书名录' : '已从证书名录移除')、$emit('refresh')；catch 中把 this.directoryShow 取反回滚。（`callId`: cert__certList__c016__updateCertDirectoryShow） → 结果：官网证书名录栏目是否展示该证书立即生效（不影响证书查询）。 （`src/views/cert/components/certQuerySettingDialog.vue#L208-L216`, `src/views/cert/components/certQuerySettingDialog.vue#L20-L23`）

### 切换查询配置页签、保存并刷新列表（`flow_query_tab_and_save`）
- **触发入口**：`「列表字段 / 详情字段 / 查询字段」页签 + 「确 定」/「取 消」` / `@tab-click="onTabClick" / @click="save" / @click="handleClose"`（`src/views/cert/components/certQuerySettingDialog.vue#L27-L27`, `src/views/cert/components/certQuerySettingDialog.vue#L58-L59`）
- **前置条件**：「查询字段」页签内容仅在 searchShow 为真时挂载 search-rule-panel（v-else 分支）；列表 / 详情字段均为勾选即存，弹窗的「确 定」只负责保存查询字段
  1. 条件：仅在 tab.name === 'query' && this.searchShow && this.$refs.queryPanel 成立时 → onTabClick(tab) 调用 this.$refs.queryPanel.load() 重新拉取查询字段配置；「列表字段」页签挂载 set-list-field（:form-id="certFormId" :all-fields="fields" :subject-type="16"），「详情字段」页签挂载 checkbox-group-field 并在 @changeState 中调 changeDetailState（勾选即写 addDynamicField / removeDynamicField，location=1，写后重新 requestSelectField(1)）。（`callId`: cert__certList__c013__addDynamicField, cert__certList__c014__removeDynamicField） → 结果：各页签数据与勾选状态就绪；详情字段勾选立即落库，无需点「确 定」。 （`src/views/cert/components/certQuerySettingDialog.vue#L34-L34`, `src/views/cert/components/certQuerySettingDialog.vue#L40-L44`, `src/views/cert/components/certQuerySettingDialog.vue#L223-L227`, `src/views/cert/components/certQuerySettingDialog.vue#L162-L180`）
  2. 条件：仅在 this.searchShow && this.$refs.queryPanel 成立时先校验保存结果 → save() 先 await this.$refs.queryPanel.save()，若返回 false 则直接 return（不关闭弹窗）；保存通过后 dialogVis = false 并 $emit('refresh')。 → 结果：查询字段校验通过才关闭弹窗；校验失败停留原页签继续修改。 （`src/views/cert/components/certQuerySettingDialog.vue#L233-L242`）
  3. 条件：父组件监听 @refresh → 弹窗关闭后父页面执行 getCertList() 重新拉取模板列表（列表行上的 searchShow / directoryShow 等状态随之刷新）。 → 结果：模板列表回显最新的查询配置状态。 （`src/views/cert/certList.vue#L137-L137`）

### 打开「证书申请流程配置」弹窗并回填已有配置（`flow_apply_process`）
- **触发入口**：`操作列「申请流程」` / `@click="gotoProcess(scope.row)"`（`src/views/cert/certList.vue#L65`）
- **前置条件**：「申请流程」按钮对所有行可见（不区分 shId）
  1. 条件：无条件 → gotoProcess(row) 先写入 currentCertId = row.id、currentCertName = row.certName，再 await this.initFormData()。 → 结果：弹窗标题区的「证书名称」确定下来。 （`src/views/cert/certList.vue#L563-L567`, `src/views/cert/certList.vue#L143-L143`）
  2. 条件：无条件（三个请求在 initFormData 内同步先后发起、互不 await，异步并发完成） → initFormData() 依次调用 getProcess()（templateList {shId, page: 1, limit: 0}）、getProcessFormList()（formListProcess {shId, page: 1, size: 1000}）、getApplyPointRules()（pointRuleList {shId, page: 1, size: 0, pointType: 2}），随后把 applyConfig 重置为 {id: '', type: 1, certId: this.currentCertId, processTemplateId: '', formId: '', pointRule: ''}、changeConfig 重置为 {id: '', type: 2, certId: this.currentCertId, processTemplateId: '', formId: ''}。（`callId`: cert__certList__c007__templateList, cert__certList__c009__formListProcess, cert__certList__c008__pointRuleList） → 结果：「绑定流程」「提交申请表单」「加分规则」三个下拉的候选列表就绪（processList / processFormList / applyPointRuleList），配置对象被清空重置。 （`src/views/cert/certList.vue#L537-L560`, `src/views/cert/certList.vue#L500-L535`）
  3. 条件：无条件 → 遍历 row.auditInfos || []：config.type === 1 时回填 applyConfig（含 pointRule: config.pointRule || ''），config.type === 2 时回填 changeConfig（formId 为空串兜底）；最后 currentConfigType = 1、certProcessVis = true。 → 结果：弹窗默认停在「申请流程」页签，已绑定的流程 / 表单 / 加分规则按行数据回显。 （`src/views/cert/certList.vue#L569-L600`, `src/views/cert/certList.vue#L140-L181`）

### 在申请流程与变更流程之间切换配置（`flow_apply_process_config_switch`）
- **触发入口**：`「申请流程 / 变更流程」单选按钮组` / `@change="switchConfigType"`（`src/views/cert/certList.vue#L148-L151`）
- **前置条件**：弹窗已打开（certProcessVis 为真）
  1. 条件：无条件 → switchConfigType(type) 执行 this.currentConfigType = type（与 el-radio-group 的 v-model 同值），模板据 v-if="currentConfigType === 1" / v-if="currentConfigType === 2" 切换申请 / 变更配置区。 → 结果：变更流程区展示「绑定流程」「提交申请表单」两项（无加分规则项），提交保存时改取 changeConfig。 （`src/views/cert/certList.vue#L184-L203`, `src/views/cert/certList.vue#L495-L497`）

### 从流程配置弹窗跳到流程列表 / 表单列表去维护（`flow_apply_process_goto_setting`）
- **触发入口**：`配置区内的「去设置」按钮（绑定流程之后、提交申请表单之后各一个）` / `@click="clickProcessList" / @click="clickFormList"`（`src/views/cert/certList.vue#L163-L171`, `src/views/cert/certList.vue#L192-L200`）
- **前置条件**：「申请流程」页签（currentConfigType === 1）与「变更流程」页签（currentConfigType === 2）内各有一组「去设置」按钮
  1. 条件：无条件 → 点绑定流程后的「去设置」→ clickProcessList() 执行 this.$router.push({path: '/process/list'})。 → 结果：跳转「流程列表」页维护流程模板，本弹窗状态随路由离开而丢弃。 （`src/views/cert/certList.vue#L483-L487`）
  2. 条件：无条件 → 点提交申请表单后的「去设置」→ clickFormList() 执行 this.$router.push({path: '/process/formList'})。 → 结果：跳转「表单列表」页维护表单模板。 （`src/views/cert/certList.vue#L488-L492`）

### 保存证书申请 / 变更流程绑定（`flow_apply_process_save`）
- **触发入口**：`弹窗底部「确 定」` / `@click="saveCertProcess"`（`src/views/cert/certList.vue#L206-L206`）
- **前置条件**：弹窗已打开，且 currentConfigType 决定保存哪一份配置
  1. 条件：currentConfigType === 1 取 applyConfig，否则取 changeConfig → saveCertProcess() 组装 config = {shId: this.$getShId(), ...this.applyConfig}（或 ...this.changeConfig），按 const api = config.id ? certAuditUpdate : certAuditCreate 选择接口后 await api(config)。（`callId`: cert__certList__c010__certAuditCreate, cert__certList__c011__certAuditUpdate） → 结果：配置 id 为空时新建流程绑定，已有 id 时更新绑定。 （`src/views/cert/certList.vue#L602-L620`）
  2. 条件：仅在 res.errno !== 0 时 → this.$message.warning(res.errmsg) 后直接 return，弹窗保持打开。 → 结果：保存失败停留在弹窗，便于修正后重试。 （`src/views/cert/certList.vue#L622-L625`）
  3. 条件：仅在 res.errno === 0 时 → this.$message.success('保存成功！')、getCertList() 刷新列表、certProcessVis = false 关闭弹窗。 → 结果：列表重新加载，行数据里 auditInfos 已带上最新绑定。 （`src/views/cert/certList.vue#L627-L630`）

### 进入证书分类维护（`flow_cert_tag`）
- **触发入口**：`「证书分类」按钮` / `@click="jumpToCertTag"`（`src/views/cert/certList.vue#L28-L28`）
- **前置条件**：按钮始终渲染
  1. 条件：无条件 → jumpToCertTag() 执行 this.$router.push({path: '/cert/certTag'})。 → 结果：跳转「证书分类」页维护分类；返回后本页 created 会重新拉取分类与列表。 （`src/views/cert/certList.vue#L28-L28`, `src/views/cert/certList.vue#L463-L467`）

### 设置单位 / 个人 / 任职 / 专家 / 学时默认证书模板（`flow_default_cert_setting`）
- **触发入口**：`页面右上角内嵌的「证书设置」按钮（cert-template-set 组件）` / `@click="templateCertSet()"`（`src/views/cert/certList.vue#L27-L27`, `src/views/cert/certTemplateSet.vue#L3-L3`）
- **前置条件**：组件以 <cert-template-set></cert-template-set> 无参挂载，buttonShow 默认 true，故「证书设置」按钮始终显示；父页面未监听组件抛出的 templateUpdated 事件
  1. 条件：无条件 → templateCertSet() 先 await getTemplateCertSet({shId: this.$getShId()}) 回填 defaultCompanyId / defaultPersonalId / defaultClassHourCertId / defaultExpertId / defaultOfferId / oweFeeDisplay / expiredAutoOffline，再调用 getCertByType(1)、getCertByType(2) 分别填充 defaultCompanyList / defaultPersonalList；getCertByType 既非 async 也没有 return 内部 Promise，两处 await 实际空转——两次 GET /admin/cert/certList 只是并发发起、不构成串行门槛，templateCertVis = true 在其响应返回前就已执行。 → 结果：「证书设置」弹窗（600px）打开，五个下拉（单位会员证书 / 个人会员证书 / 任职证书 / 专家证书 / 学时证书）按分类回显，并带「会费到期」「到期自动下线」两个开关；两个下拉列表要等两次 certList 响应返回后才填充。 （`src/views/cert/certTemplateSet.vue#L4-L59`, `src/views/cert/certTemplateSet.vue#L122-L136`, `src/views/cert/certTemplateSet.vue#L155-L166`）
  2. 条件：仅在点击某个会员证书后的「刷新」图标且该下拉已选中证书时 → updateMemberCertOverdue(certId)：!certId 时 warning('请先设置会员证！')；否则 $confirm('更新会员证到期将会删除过期会员证的证书图片', '更新会员证', {type: 'warning'}) 确认后 $notify 常驻「正在更新中.....」，再以 {shId, certId} 调用 syncMemberExpireTime，errno === 0 时 success 并 $notify.closeAll()，否则 warning(res.errmsg)。 → 结果：重算该证书的会员证到期状态，过程中有常驻通知提示；errno === 0 时 success(res.errmsg) 并 $notify.closeAll() 关闭常驻通知，errno !== 0 时只 warning(res.errmsg)、不关闭常驻通知（duration: 0 的通知不会自动消失）。 （`src/views/cert/certTemplateSet.vue#L12-L33`, `src/views/cert/certTemplateSet.vue#L98-L119`）
  3. 条件：无条件 → 点「确 定」→ updateTemplateCert() 以 {shId, defaultPersonalCert, defaultClassHourCert, defaultCompanyCert, defaultExpertCert, defaultOfferCert, oweFeeDisplay, expiredAutoOffline}（空值统一 '' 兜底）调用 updateTemplateCertSet，按 res.errno === 0 ? 'success' : 'warning' 弹出 res.errmsg；成功才 templateCertVis = false，并总是 $emit('templateUpdated')。 → 结果：默认证书模板保存成功并关闭弹窗；由于父页面未监听 templateUpdated，列表不会自动刷新，需要重新筛选或刷新页面才看到变化。 （`src/views/cert/certTemplateSet.vue#L138-L153`, `src/views/cert/certList.vue#L27-L27`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `cert__certList__c001__updatePlate` | 默认底板 | `POST /admin/cert/updatePlate` | `UNMATCHED_FRONTEND_ONLY` | else of if (value === "default") ; if (Math.abs(value) === 1) | `src/views/cert/certList.vue#L325` |
| `cert__certList__c002__certList` | el-select | `GET /admin/cert/certList` | `f8f4da8f6e2fde8c3b733f17e74c857015b5ead2af55d0b737dc456b5b2b4cb5` | - | `src/views/cert/certList.vue#L344` |
| `cert__certList__c003__getTemplateCertSet` | 编辑 | `GET /admin/cert/getDefaultCert` | `9452ecf5263f9a959cbddc083e27ab001360d1d7f4864317461b54a808942a3a` | - | `src/views/cert/certList.vue#L388` |
| `cert__certList__c004__copyCert` | 确 定 | `POST /admin/cert/copyCert` | `4a2e63e3f3760439140dd7ccc345fb0471b19f89e70d0ba25eb719734fd46e16` | if (!copyParams.certId) return this.$message.info("请重新点击复制！"); ; if (!copyParams.newCertName) return this.$message.warning("证书名称不能为空！"); | `src/views/cert/certList.vue#L424` |
| `cert__certList__c005__deleteCert` | 删除 | `POST /admin/cert/deleteCert` | `375516fb4d130f7ca4c0f255fe2adf3347c29e92c07d324007d08bdf86f7dee0` | if (!id) return; | `src/views/cert/certList.vue#L447` |
| `cert__certList__c006__classificationList` | getCertTagList | `GET /admin/classification/getList` | `965f01305ce57eca1eed12ea263c3adaeace41e3e5ee142ae1e3a17804b2c62b` | - | `src/views/cert/certList.vue#L472` |
| `cert__certList__c007__templateList` | getProcess | `GET /admin/process/template/list` | `27510a7da1ce8e8340992e0470f4ed642802187822d9a9aa5238369c7cfc3563` | - | `src/views/cert/certList.vue#L501-L505` |
| `cert__certList__c008__pointRuleList` | getApplyPointRules | `GET /admin/point/ruleList` | `36c190292db3f772f3588ce4a05f74374815b86e6ba37b191282a40b6cdf7263` | - | `src/views/cert/certList.vue#L519` |
| `cert__certList__c009__formListProcess` | getProcessFormList | `POST /admin/process/formList` | `d1d8b850c268579b9210e546b92fcc44de94797aabe260b603845d239487b043` | - | `src/views/cert/certList.vue#L527-L531` |
| `cert__certList__c010__certAuditCreate` | 确 定 | `POST /admin/certAudit/create` | `f00fc819a98f0762ffeaea153655a0cdc131bd6ca6a72b95304d8596d1138d53` | else of if (config.id) | `src/views/cert/certList.vue#L620` |
| `cert__certList__c011__certAuditUpdate` | 确 定 | `POST /admin/certAudit/update` | `6547d52db154b71adaa7677f704f4bc6216f6e89a2aa57b0bb6d9485d85ed578` | if (config.id) | `src/views/cert/certList.vue#L620` |
| `cert__certList__c012__selectedFields` | requestSelectField | `POST /admin/dynamicFieldShow/selectedFields` | `d15f18712edf292f890d87f5010d005d13de9b2a824443098edaa353dbf1f7a3` | - | `src/views/cert/components/certQuerySettingDialog.vue#L148` |
| `cert__certList__c013__addDynamicField` | changeDetailState | `POST /admin/dynamicFieldShow/addField` | `5dc6f37d8f1d6d99d74c558f957a6818e92c5e685d806949bdf0e9d605322123` | if (val) | `src/views/cert/components/certQuerySettingDialog.vue#L173` |
| `cert__certList__c014__removeDynamicField` | changeDetailState | `POST /admin/dynamicFieldShow/removeField` | `ed48028d8ef5bd680b77cb46e834465b55966345bfb2ebe83634bf50044c3e7a` | else of if (val) | `src/views/cert/components/certQuerySettingDialog.vue#L173` |
| `cert__certList__c015__updateCertSearchShow` | el-switch | `POST /admin/cert/updateCertSearchShow` | `3053def9f17253568c6370bd824e5144ee0728cae857f15c1cd081ffeb98abbf` | - | `src/views/cert/components/certQuerySettingDialog.vue#L188` |
| `cert__certList__c016__updateCertDirectoryShow` | el-switch | `POST /admin/cert/updateCertDirectoryShow` | `086a881140faef1f831782b313149288b28f4d20e2bc0f962c004095f9477ff8` | - | `src/views/cert/components/certQuerySettingDialog.vue#L210` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `cert__certList__c003__getTemplateCertSet` | `data.defaultCompanyCert` | `defaultCompanyCert` | 是 | - | `src/views/cert/certList.vue#L390` |
| `cert__certList__c003__getTemplateCertSet` | `data.defaultPersonalCert` | `defaultPersonalCert` | 是 | - | `src/views/cert/certList.vue#L390` |
| `cert__certList__c006__classificationList` | `data.list` | `list` | 是 | - | `src/views/cert/certList.vue#L474` |
| `cert__certList__c007__templateList` | `data.list` | `list` | 是 | - | `src/views/cert/certList.vue#L508` |
| `cert__certList__c008__pointRuleList` | `data.list` | `list` | 是 | - | `src/views/cert/certList.vue#L522` |
| `cert__certList__c009__formListProcess` | `data.list` | `list` | 是 | - | `src/views/cert/certList.vue#L534` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__views__cert__certTemplateSet`（`src/views/cert/certTemplateSet.vue`，确定性：`conditional`）
  - `comp__components__certTemp__index`（`src/components/certTemp/index.vue`，确定性：`conditional`）
  - `comp__components__xhyForm__setListField`（`src/components/xhyForm/setListField.vue`，确定性：`conditional`）
  - `comp__components__xhyForm__CheckboxGroupField`（`src/components/xhyForm/CheckboxGroupField.vue`，确定性：`conditional`）
  - `comp__components__vis__searchRulePanel`（`src/components/vis/searchRulePanel.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `cert__certTemEdit`（参数：无，`src/views/cert/certList.vue#L368-L370`）
  - `push` → `cert__certSet`（参数：id, formId, certName, templateId, certType，`src/views/cert/certList.vue#L374-L383`）
  - `push` → `cert__certTemEdit`（参数：无，`src/views/cert/certList.vue#L392-L398`）
  - `push` → `cert__certTag`（参数：无，`src/views/cert/certList.vue#L464-L466`）
  - `push` → `process__list`（参数：无，`src/views/cert/certList.vue#L484-L486`）
  - `push` → `process__formList`（参数：无，`src/views/cert/certList.vue#L489-L491`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__views__cert__certTemplateSet`：顶部工具栏内嵌共享组件 cert-template-set（tagName: cert-template-set），承担单位 / 个人 / 任职 / 专家 / 学时默认证书模板设置、会员证到期重算（syncMemberExpireTime）与保存（updateTemplateCertSet），组件内部自带 getTemplateCertSet 与两次 certList 请求。（`src/views/cert/certList.vue#L27-L27`, `src/views/cert/certTemplateSet.vue#L3-L59`）
- **[shared_component_open]** `comp__components__certTemp__index`：「证书底板」弹窗内以 <certTemp :certType="certType" :templateId="Math.abs(templateId)" :userTempType="userTempType" onlyShow> 只读预览底板，底板不再由本页自行渲染。（`src/views/cert/certList.vue#L100-L100`）
- **[shared_component_open]** `comp__components__xhyForm__setListField`：「查询配置 → 列表字段」页签以 <set-list-field v-if="certFormId" :form-id="certFormId" :all-fields="fields" :subject-type="16"> 挂载，字段勾选同时驱动官网证书名录与证书查询的结果列（组件内部含 8 个接口）。（`src/views/cert/components/certQuerySettingDialog.vue#L34-L34`）
- **[shared_component_open]** `comp__components__xhyForm__CheckboxGroupField`：「查询配置 → 详情字段」页签以 <checkbox-group-field :fields="fields" v-model="selectDetailFieldIds" @changeState> 挂载，勾选即调 addDynamicField / removeDynamicField（location=1）落库，并重新 requestSelectField(1) 回填。（`src/views/cert/components/certQuerySettingDialog.vue#L41-L42`, `src/views/cert/components/certQuerySettingDialog.vue#L162-L180`）
- **[shared_component_open]** `comp__components__vis__searchRulePanel`：「查询配置 → 查询字段」页签以 <search-rule-panel ref="queryPanel" :subject-type="16" :subject-id="String(certId)" :extra-config="{certType: certType}" @saved="$emit('refresh')"> 挂载，通过组件 ref 调用 load / save 读写 query 字段配置。（`src/views/cert/components/certQuerySettingDialog.vue#L51-L52`）
- **[route_navigation]** `cert__certTemEdit`：「添加证书模板」push /cert/certTemEdit（无 query）；「编辑」push /cert/certTemEdit（query: {id} 或 {id, memberCert: 1}）。（`src/views/cert/certList.vue#L367-L371`, `src/views/cert/certList.vue#L392-L399`）
- **[route_navigation]** `cert__certSet`：「字段」push /cert/certSet，query 携带 id / formId / certName / templateId / certType: row.type || 1。（`src/views/cert/certList.vue#L373-L384`）
- **[route_navigation]** `cert__certTag`：「证书分类」push /cert/certTag。（`src/views/cert/certList.vue#L463-L467`）
- **[route_navigation]** `process__list`：申请流程弹窗内绑定流程后的「去设置」push /process/list。（`src/views/cert/certList.vue#L483-L487`）
- **[route_navigation]** `process__formList`：申请流程弹窗内提交申请表单后的「去设置」push /process/formList。（`src/views/cert/certList.vue#L488-L492`）
- **[api_mutation]** `/admin/cert/updatePlate`：「设置为默认底板」写库切换证书模板底板（template: -1 竖版 / 1 横版），成功后回写 templateId 并重载列表。（`src/views/cert/certList.vue#L319-L332`）
- **[api_mutation]** `/admin/cert/copyCert`：「证书复制」弹窗确认后按 shId + certId + newCertName 复制模板，成功后关闭弹窗并重载列表。（`src/views/cert/certList.vue#L416-L434`）
- **[api_mutation]** `/admin/cert/deleteCert`：「删除」经 $confirm 二次确认后按 certId 删除模板，成功后重载列表。（`src/views/cert/certList.vue#L439-L450`）

- **边界/异常**：certDel 中 await this.$confirm(...) 没有 try/catch 包裹，用户在二次确认弹窗点「取消」 → $confirm 的 Promise 以 rejection 结束且未被捕获，deleteCert 请求不会发出，页面也不给任何提示。（`src/views/cert/certList.vue#L437-L451`）
- **边界/异常**：getCertList 返回 res.errno !== 0 → 只执行 this.$message.warning(res.errmsg) 并 return，this.tableLoading 不会被复位，表格停留在 v-loading 的加载态。（`src/views/cert/certList.vue#L343-L346`）
- **边界/异常**：confirmCopyCert 的防重复与必填校验：btnLoading 为真 / copyParams.certId 为空 / newCertName 为空 → 分别直接 return、this.$message.info('请重新点击复制！')、this.$message.warning('证书名称不能为空！')，均不会发出 /admin/cert/copyCert 请求；请求结束后在 finally 中把 btnLoading 复位。（`src/views/cert/certList.vue#L410-L435`）
- **边界/异常**：模板里声明了两个标题同为「证书复制」的 el-dialog（第 103–117 行与第 120–134 行），二者的 :visible.sync 都绑定 certCopyOperateDia.visible → 同一状态被重复绑定，点「复制」时两个弹窗会同时出现、同时关闭，属重复模板块（后一块为冗余声明）。（`src/views/cert/certList.vue#L103-L134`）
- **边界/异常**：点击已是默认状态的「默认底板」（setDefaultCertTemp('default')） → 只执行 this.$message.warning('该底板已经设为默认底板，请不要重复设置！') 并 return，不调用 updatePlate。（`src/views/cert/certList.vue#L316-L319`, `src/views/cert/certList.vue#L81-L95`）
- **边界/异常**：证书名称搜索框每次 input 都直接绑定 _search，且 _search 中 this.page = 1 的 page 从未在 data 中声明、列表接口也无分页参数 → 每输入一个字符就整表重发一次 /admin/cert/certList（无防抖），this.page 的赋值对请求无任何影响。（`src/views/cert/certList.vue#L14-L15`, `src/views/cert/certList.vue#L458-L461`）
- **边界/异常**：data 中 certForm 对象里的 certForm.type 与 certForm.templateUrl 声明后从未被读取，certForm.certName 也只在 showtemplateUrl 中被赋值、脚本与模板均未再读取（底板弹窗只使用 certForm.id 作为 updatePlate 的 certId） → 这些属于历史遗留字段，不影响本页行为；列表渲染真正依赖的是 list（表格 :data）与 tableLoading（v-loading），二者都在 getCertList 中被读写。（`src/views/cert/certList.vue#L246-L307`, `src/views/cert/certList.vue#L322`, `src/views/cert/certList.vue#L360-L361`）
- **边界/异常**：请求在网络 / HTTP 层失败（http.get / http.post 返回的 Promise 被 reject；axios 响应拦截器会先统一弹出「后台不能连接，请检查网络或联系协会易系统管理员」） → 本页多处请求用 .then 或裸 await 且没有 catch（getCertTagList、getCertList、certEdit 的 getTemplateCertSet、certDel 的 deleteCert、setDefaultCertTemp 的 updatePlate、saveCertProcess 的 certAuditCreate/Update，以及 cert-template-set 内的 getCertByType / updateTemplateCert 与查询配置弹窗的 changeDetailState / save），失败时不会进入各自的 res.errno 判断分支，也不弹本页的失败提示，状态不回滚（getCertList 的 tableLoading 会停留在 true；confirmCopyCert 例外，.finally 仍会复位 btnLoading），并产生未捕获的 Promise rejection。（`src/views/cert/certList.vue#L336-L348`, `src/views/cert/certList.vue#L324-L333`, `src/views/cert/certList.vue#L410-L435`, `src/views/cert/certList.vue#L602-L630`, `src/views/cert/certTemplateSet.vue#L122-L136`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：多个共享组件的内部逻辑未在本页入口切片展开：cert-template-set（默认证书设置，内部含 getTemplateCertSet / certList / syncMemberExpireTime / updateTemplateCertSet）、certTemp（底板预览）、set-list-field（8 个接口）、search-rule-panel（2 个接口，ref 方法 load / save）；它们的接口调用均位于各自共享组件契约中。（`src/views/cert/certList.vue#L27-L27`, `src/views/cert/certList.vue#L100-L100`, `src/views/cert/components/certQuerySettingDialog.vue#L34-L52`）
- **[runtime_dependent]**（`refId=None`）：查询配置弹窗的字段列表来自 FormUtils.getFirstFieldList({formId: this.certFormId})（内部经 @/api/xhyForm 的 getDataById / pageWithAnswer 取表单结构），其返回结构与字段 id 语义依赖后端表单引擎运行时数据，本页未对返回做二次转换（仅 || [] 兜底与 map 出 fieldId）。（`src/views/cert/components/certQuerySettingDialog.vue#L132-L140`）
