# `/cert/credentials` — 证书管理 > 证书列表

- **`pageId`**：`cert__credentials` · **菜单域**：`cert` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/cert/credentials.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3207-L3214`

## 一、页面概览

「证书列表」页（/cert/credentials，左侧菜单「证书管理 -> 证书列表」）是人员证书与单位证书的集中管理台：顶部「人员 / 单位」页签切换证书类型，中部可按证书模板、证书状态、「即将到期 / 已到期」、关键字与高级搜索条件筛选，主表用 xhy-table 渲染证书字段并支持自定义列、排序与分页。页面自身 20 处调用全部落在证书领域的 xhy-api 接口（检索 /admin/cert/searchMemberCerts、模板 /admin/cert/certList 等 19 条后端路由），覆盖单条与批量的上下线、作废、删除、生成证书编号、生成与清除证书图片、批量修改字段、批量导入、导出 excel、导出证书图片、下载证书 PDF；新增 / 编辑证书不由本页发包——certAdd / certEdit 只调用共享表单组件 add-or-edit-cert 的 addCertOpen / editCertOpen，相关接口由该组件内部自行发起，提交成功后组件回抛 afterSubmit 让本页刷新列表。左侧菜单显隐由后端返回的 res.path 重算 meta.hidden 决定，但本路由不在白名单且需登录，也没有 adminPerm 级别限制——菜单路径只影响导航展示，不拦截已登录用户的 URL 直达。导出证书图片与批量生成证书图片成功后都会跳转到 constant__dashboard__exportTaskList 导出任务列表查看异步任务进度。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「证书管理 -> 证书列表」进入 /cert/credentials；已登录用户也可直接通过 URL 访问，并可用 query 参数 certId / certType 预置证书模板与证书类型筛选。
- **URL 参数**：certId=证书模板 ID（读自 this.$route.query.certId，经 Number() 转换后覆盖 localStorage 记忆值，决定模板下拉选中项与是否挂载 more-search）；certType=证书类型（读自 this.$route.query.certType，经 String() 转换；'2' 人员证书、'1' 单位证书，决定 tabs 选中项与查询条件 certType）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/cert/credentials`） · 静态隐藏：`False`
- 静态路由在 asyncRouterMap 中声明（path: 'credentials'，meta 仅含 title: '证书列表'），未声明静态 hidden、未配置 meta.adminPerm、也不在 permission.js 的硬编码隐藏名单内
- 左侧菜单显隐由 permission.js 的 getAddRoute 在运行时重算：child.meta.hidden = child.meta.adminPerm ? getCurrentAdminLevel() < child.meta.adminPerm || !!child.meta.hidden : !checkPathExistence(role, route[i].path, path)，即后端返回的菜单里包含 /cert/credentials 时左侧菜单显示，未返回时隐藏——该判定只作用于导航展示

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- /cert/credentials 不在 beforeEach 的 whiteList（['/printf', '/certAutoForNode', '/member-view-iframe', '/audit-user-iframe', '/subFormList']）之内，需要登录态：getShId()、getAdminId()、getAuthorization() 任一为空时 next({path: '/login'}) 重定向登录页
- 登录后 loadChamberRoutes 取得协会详情并 addRoutes 全量注册动态路由；beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截，本路由 meta 中没有 adminPerm，因此不会因后端返回的菜单路径而阻止 URL 直达
- 路由未配置 proRouter 物理裁剪门禁，动态路由注册后即可直达；keepAlive 为 false，本页每次进入都重新执行 created 初始化

### 2.3 页内控件门控（`uiElementGuards`）
- 「添加证书」按钮受 v-perm="'credentials.add'" 控制：指令在 bind 阶段检查 store.state.chamberInfo.buttonPermission 是否包含该 action，不包含时直接 el.style.display = 'none'（隐藏而非禁用）
- 批量操作栏「删除」与行内「删除」按钮均受 v-perm="'credentials.delete'" 控制，同样按 buttonPermission 隐藏
- 整条批量操作栏（上线 / 下线 / 作废 / 生成证书编号 / 清除证书图片 / 生成证书图片 / 通知接收人 / 修改字段）仅在 xhy-table 计算属性 showBatch 为真时渲染：this.selectedRows.length && this.$slots.batch && this.$slots.batch.length，即至少勾选一行后才出现，并显示「已选 N 项」
- 批量栏「生成证书图片」额外受 v-if="certId" 控制，未选证书模板时不渲染；高级搜索组件 more-search 同样 v-if="certId"，未选模板时整块不挂载
- 「证书id」列仅在 v-if="adminInfo.isAdmin*1 >= 3"（超管级别）时渲染，普通管理员看不到该列
- 行内「下载证书」按钮 v-if="scope.row.certImg"，无证书图片时按钮整体不渲染（不是禁用）；二维码列仅在 scope.row.qrCode 非空时渲染 el-image 缩略图，否则该单元格显示「—」
- 三个弹窗按钮的禁用条件：导入弹窗「证书模板」下拉 :disabled="certTempList.length <= 1"（只有一种模板时禁止改选）、证书导出「确 定」:disabled="!certExportId"、批量修改字段「确 定」:disabled="!selectedField || !fieldValue"
- 字段单元格按 column.prop 分支渲染：['awardTime', 'expireTime'].includes(column.prop) 走日期格式化并给过期值加 orange 色；column.prop === 'status' 走状态色，且 v-if="scope.row.status === '未颁发'" 时追加缺项原因 tooltip；column.prop === 'qrCode' 走二维码缩略图；其余列交给 field-table-column
- 二维码大图预览器 xhy-image-preview-viewer 由 v-if="certQrViewerVisible" 控制，关闭时整体卸载

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：19 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 20 条调用命中 19 条 xhy-api 后端契约路由，鉴权级别均为 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；全局 Axios 封装对 get/post/json 请求自动注入 shId / branchId 并附加 MD5 签名（sign、signTimeStamp 请求头），所有请求统一带 X-CONSOLE-VERSION 版本头（唯一例外是批量导入预检走 http.upload 的 multipart，不附加签名头，shId 由页面显式 append 进 FormData），401/556 时统一登出并跳回 /login。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 钩子调用 init()：先读取 localStorage 键 `xhy_cert` 还原上次的 certId / certType（仅当键不存在时回退空对象 {}；JSON.parse 没有 try/catch，内容损坏会直接抛异常中断 init），再用 $route.query 的 certId、certType 覆盖（certId 经 Number()、certType 经 String() 转换），最后调用 getCertTempList() 拉取模板列表。；结果：确定初始 certType（默认 '2' 人员证书，query 优先）与 certId（query 优先于本地记忆），随后进入模板列表加载；此步不发包。 （证据：`src/views/cert/credentials.vue#L384-L386`, `src/views/cert/credentials.vue#L411-L421`）
2. **[created]** 条件：仅在模块级缓存 certTempListMap[this.certType] 未命中时发包（命中则直接复用缓存列表，不再请求） → getCertTempList() 调用 certList({shId: this.$getShId(), type: this.certType === '0' ? null : this.certType}) 拉取当前人员 / 单位证书的模板列表；errno !== 0 时 warning 提示并中断，成功后写入模块级缓存 certTempListMap[this.certType] 并赋值 this.certTempList。（覆盖 `callId`: cert__credentials__c004__certList）；结果：模板下拉、导入 / 导出弹窗与 more-search 的模板数据源就绪；随后按 this.certTempList.findIndex(item => item.id === this.certId) >= 0 决定走 selectCert(this.certId) 还是直接 getCertList()。 （证据：`src/views/cert/credentials.vue#L313`, `src/views/cert/credentials.vue#L710-L730`）
3. **[created]** 条件：在 getCertTempList 成功拿到模板列表之后（缓存命中时无网络等待；certList 返回 errno !== 0 时提前 warning 返回，列表检索不会发起）；模板命中 certId 时经 selectCert 触发，否则直接触发。searchCerts 一定晚于 certList resolve 才发起，但 init() 并未 await getCertTempList / selectCert，所谓串行只是网络先后，created 不会等待 searchCerts 完成 → getCertList() 先由 getDateParams() 组装 shId、mcIds、keyword、certType、certId 与 moreSearchParams，再按 expired / expireSoon / certStatus 追加过滤条件，补 page、size（有排序时加 sortField / sortType），await searchCerts(params) 成功后写入 this.list 与 this.total，并回调 this.$refs.moreSearch.getSearchValNum() 刷新高级搜索已选条件计数。（覆盖 `callId`: cert__credentials__c002__searchCerts）；结果：首屏渲染证书列表（data.list）、总数（data.total，展示为「共有 N 条记录」）与表头列配置，tableLoading 复位为 false。 （证据：`src/views/cert/credentials.vue#L506-L522`, `src/views/cert/credentials.vue#L547-L567`, `src/views/cert/credentials.vue#L727-L729`）

## 四、用户核心交互流

### 切换「人员 / 单位」证书类型页签（`flow_switch_cert_type`）
- **触发入口**：`人员 / 单位 页签` / `@tab-click="changeCertType"（v-model="certType"）`（`src/views/cert/credentials.vue#L4-L6`）
  1. 条件：无条件 → changeCertType() 先调 resetSearch() 复位 page=1、size=10、total=0、multipleSelection=[]，再从 localStorage 读 `xhy_${this.certType}_certId` 并 Number 化赋给 certId、certStatus 置 null，随后调用 getCertTempList()。 → 结果：列表分页与勾选被清空、证书状态筛选复位，模板筛选按新类型重新取值（该 localStorage 键无写入点，实际取到 null 后 certId 被置空）。 （`src/views/cert/credentials.vue#L449-L464`）
  2. 条件：仅在 certTempListMap[this.certType] 未命中缓存时 → getCertTempList() 按新的 certType 调 certList({shId, type}) 拉取对应类型模板列表并写入模块级缓存。（`callId`: cert__credentials__c004__certList） → 结果：模板下拉换成人员或单位证书的模板集合。 （`src/views/cert/credentials.vue#L710-L725`）
  3. 条件：无条件 → 模板列表 findIndex 命中 certId 时走 selectCert(certId)，否则直接 getCertList()，最终都 await searchCerts(params) 重新检索。（`callId`: cert__credentials__c002__searchCerts） → 结果：主表刷新为新证书类型的第 1 页数据；total 先被 resetSearch 置 0、随后由响应回填，但 resetSearch 未复位 sortField / sortType——若此前点过表头排序，切换页签后的 getCertList 仍会按 `if (this.sortField)` 把原排序字段与方向一并下发。 （`src/views/cert/credentials.vue#L727-L729`, `src/views/cert/credentials.vue#L903-L910`, `src/views/cert/credentials.vue#L449-L454`, `src/views/cert/credentials.vue#L553-L556`）

### 按证书模板 / 证书状态 / 到期状态 / 高级搜索条件筛选列表（`flow_filter_cert_list`）
- **触发入口**：`证书模板下拉、证书状态下拉、「即将到期」「已到期」按钮、高级搜索 more-search` / `@change="selectCert" / @change="changeCertStatus" / @click="changeExpireSoon()" / @click="changeExpired()" / @requestListBySearch="requestListBySearch"`（`src/views/cert/credentials.vue#L14-L18`, `src/views/cert/credentials.vue#L20-L26`, `src/views/cert/credentials.vue#L28-L35`, `src/views/cert/credentials.vue#L45-L47`）
- **前置条件**：more-search 仅在 certId 非空时挂载（v-if="certId"），且其 fieldIds 取表格列配置 tableColumn、sub-type 为 Number(certType)；模板里的 list-type="certId ? 9 : 11" 因外层 v-if 已保证 certId 非空，实际恒为 9（11 分支不可达）
  1. 条件：仅在用户选择或清空证书模板时 → selectCert(id)：this.certId = id，清空 searchFields，page = 1，然后 await this.getCertList()。（`callId`: cert__credentials__c002__searchCerts） → 结果：按所选模板重新检索，查询条件中 certId 生效；清空模板时 tableColumn 会保留 certName 列（updateTableColumns 的过滤条件 !this.certId 反转）。 （`src/views/cert/credentials.vue#L903-L910`, `src/views/cert/credentials.vue#L534-L545`）
  2. 条件：仅在「证书状态」下拉变化时 → changeCertStatus()：page = 1 后调 keySearch()（debounce 包装），内部再执行 getCertList()；状态值为 1 已颁发 / 0 未颁发 / -1 已作废 / -2 已下线，经 getDateParams 的 certStatus 条件下发。（`callId`: cert__credentials__c002__searchCerts） → 结果：只保留指定证书状态的数据；清空下拉时 certStatus 为 null，则不下发该条件。 （`src/views/cert/credentials.vue#L444-L447`, `src/views/cert/credentials.vue#L506-L522`, `src/views/cert/credentials.vue#L569-L573`）
  3. 条件：仅在点击「即将到期」或「已到期」按钮时 → changeExpireSoon() 置 expireSoon = !expireSoon 并把 expired 置 false；changeExpired() 置 expired = !expired 并把 expireSoon 置 false——两者互斥，随后都调 keySearch() 触发 getCertList()，在 getDateParams 中分别追加 expireSoon=1 / expired=1。（`callId`: cert__credentials__c002__searchCerts） → 结果：两个到期态筛选互斥切换（按钮上的 :plain 绑定随之高亮），列表只显示即将到期或已到期的证书。 （`src/views/cert/credentials.vue#L432-L442`, `src/views/cert/credentials.vue#L516-L517`）
  4. 条件：仅在 more-search 抛出 requestListBySearch 事件时 → requestListBySearch()：用 this.$refs.moreSearch?.getRequestMoreParams(this.searchFields || []) 取出高级搜索参数，组装 moreSearchParams = {searchCondition: moreParams.searchCondition, ...moreParams.params}，再执行 getCertList()。（`callId`: cert__credentials__c002__searchCerts） → 结果：高级搜索条件随请求下发；列表返回后 getCertList 回调 this.$refs.moreSearch.getSearchValNum() 刷新已选条件计数。 （`src/views/cert/credentials.vue#L45-L47`, `src/views/cert/credentials.vue#L524-L532`, `src/views/cert/credentials.vue#L564`）

### 关键字搜索、分页与列排序（`flow_keyword_paging_sort`）
- **触发入口**：`关键字搜索框、底部分页、表头排序` / `@input="keySearch" / @clear="keySearch"、@current-change="getCertList"、@size-change="getCertList"、@sort-change="handleSortChange"`（`src/views/cert/credentials.vue#L39-L43`, `src/views/cert/credentials.vue#L165-L167`, `src/views/cert/credentials.vue#L68-L69`）
- **前置条件**：排序仅对 certNo / awardTime / expireTime 三列生效，其余列 sortable 被写死为 false
  1. 条件：仅在关键字输入或清空时 → keySearch 是 debounce 包装：先 page = 1，再调 getCertList()；关键字经 getDateParams 的 keyword 下发，placeholder 按类型切换为「搜索姓名、单位、证书编号」或「搜索单位、证书编号」。（`callId`: cert__credentials__c002__searchCerts） → 结果：按关键字过滤后的第 1 页数据返回，total 同步更新。 （`src/views/cert/credentials.vue#L569-L573`, `src/views/cert/credentials.vue#L506-L515`）
  2. 条件：仅在切换页码或每页条数时 → el-pagination 的 @current-change / @size-change 直接绑定 getCertList，用最新的 page / size 重新请求。（`callId`: cert__credentials__c002__searchCerts） → 结果：主表切换到对应页数据，序号列按 $index + 1 + (page - 1) * size 续排。 （`src/views/cert/credentials.vue#L165-L167`, `src/views/cert/credentials.vue#L86-L90`）
  3. 条件：仅在点击可排序列表头时 → handleSortChange({prop, order})：有 order 时 sortField = prop、sortType = order === 'ascending' ? 'asc' : 'desc'，取消排序时两者置空，然后调 getCertList()，在 getCertList 内 `if (this.sortField)` 成立时才把 sortField / sortType 放进请求。（`callId`: cert__credentials__c002__searchCerts） → 结果：服务端按指定字段与升降序返回列表；清空排序后请求不再携带排序字段。 （`src/views/cert/credentials.vue#L579-L588`, `src/views/cert/credentials.vue#L553-L556`）

### 自定义表格列（列显隐与排列）（`flow_column_config`）
- **触发入口**：`操作列表头右侧的列配置按钮` / `@updateTableColumns="updateTableColumns"（custom-table-column）`（`src/views/cert/credentials.vue#L140-L147`）
- **前置条件**：custom-table-column 的 list-type 为 certId ? 9 : 11、sub-type 为 Number(certType)、subject-id 为 certId || ''，即列配置按证书模板维度分开保存
  1. 条件：仅在列配置组件回传新列集合时 → updateTableColumns(newTableColumns)：先 JSON 深拷贝列配置并清空 tableColumn，再在 $nextTick 中重建——每列按 ['certNo', 'awardTime', 'expireTime'].includes(item.prop) ? 'custom' : false 写死 sortable（不采信列配置里的 sortable），最后 .filter(v => v.prop !== 'certName' || !this.certId) 在已选模板时剔除证书名称列。 → 结果：表格按新列集合重绘（v-for="column in tableColumn" + v-if="column.show"），非日期/状态/二维码列由 field-table-column 渲染具体值。 （`src/views/cert/credentials.vue#L534-L545`, `src/views/cert/credentials.vue#L97-L138`）

### 新增证书（`flow_add_cert`）
- **触发入口**：`添加证书` / `@click="certAdd(certType)"（v-perm="'credentials.add'"）`（`src/views/cert/credentials.vue#L49-L51`）
- **前置条件**：当前管理员 chamberInfo.buttonPermission 含 'credentials.add'，否则按钮被 v-perm 指令设为 display: none；certType 非空（方法首行 if (!type) return）
  1. 条件：无条件 → certAdd(type) 调 this.$refs.certRef.addCertOpen({certType: type})，打开共享表单组件 add-or-edit-cert（页面上以 :allow-cert-owner-switch="true" 挂载）。 → 结果：弹出新增证书表单，证书类型由当前页签决定；表单内部接口由该共享组件自行发起。 （`src/views/cert/credentials.vue#L229`, `src/views/cert/credentials.vue#L694-L699`）
  2. 条件：仅在新增表单提交成功后（@afterSubmit） → add-or-edit-cert 抛出 afterSubmit，触发 getCertList()。（`callId`: cert__credentials__c002__searchCerts） → 结果：列表刷新，新增的证书出现在当前筛选条件下。 （`src/views/cert/credentials.vue#L229`, `src/views/cert/credentials.vue#L547-L567`）

### 编辑单条证书（必要时先补证书二维码）（`flow_edit_cert`）
- **触发入口**：`编辑` / `@click="certEdit(scope.row, scope.$index)"`（`src/views/cert/credentials.vue#L151`）
- **前置条件**：row.id 非空（方法首行 if (!row.id) return）
  1. 条件：仅在 this.multipleSelection 无关、row.qrCode 为空时 → certEdit 内 `if (!row.qrCode) await this.getQrCode(row, index)`：getQrCode 用 genCertQrCode({memberCertId: item.id}) 生成二维码，成功后 item.qrCode = res.data 并用 this.list.splice(index, 1, item) 就地更新该行。（`callId`: cert__credentials__c003__genCertQrCode） → 结果：该行二维码单元格由「—」变为可点击的二维码缩略图；接口 errno !== 0 时 warning 提示且不会赋值 qrCode。 （`src/views/cert/credentials.vue#L677-L692`, `src/views/cert/credentials.vue#L702-L708`）
  2. 条件：仅在 row.qrCode 已有、或首步 getQrCode 成功 resolve 时；getQrCode 在 errno !== 0 时只 warning 后 return，既不 resolve 也不 reject，此处的 await 会永久挂起，本步不可达 → await this.$refs.certRef.editCertOpen({mcId: row.id}) 打开共享表单组件 add-or-edit-cert 的编辑态。 → 结果：弹出该证书的编辑表单，组件内部再按 mcId 拉取证书详情等数据；若首步二维码接口返回失败，编辑弹窗不会弹出。 （`src/views/cert/credentials.vue#L229`, `src/views/cert/credentials.vue#L702-L708`）
  3. 条件：仅在编辑表单提交成功后（@afterSubmit） → add-or-edit-cert 抛出 afterSubmit，触发 getCertList()。（`callId`: cert__credentials__c002__searchCerts） → 结果：列表刷新并呈现编辑后的字段值。 （`src/views/cert/credentials.vue#L229`）

### 全屏预览证书二维码（白底大图）（`flow_qr_preview`）
- **触发入口**：`二维码缩略图 el-image` / `@click.native="openCertQrImageViewer(scope.row)"`（`src/views/cert/credentials.vue#L125-L131`）
- **前置条件**：列 prop 为 qrCode 且 scope.row.qrCode 非空（v-if="scope.row.qrCode"）
  1. 条件：仅在 row.qrCode 非空时（否则方法首行直接 return） → openCertQrImageViewer(row)：开 $loading 遮罩（文本「预览准备中…」）→ 用 this.cosW(row.qrCode, 1080) 取大图地址 → await createWhiteBackgroundQrCode(url) 在 canvas 上铺白底并按 4 倍 scale 重绘后 toDataURL('image/png') → 写入 certQrViewerUrlList 并置 certQrViewerVisible = true。 → 结果：挂载 xhy-image-preview-viewer 全屏展示白底二维码大图，遮罩在 finally 中关闭。 （`src/views/cert/credentials.vue#L600-L621`, `src/views/cert/credentials.vue#L628-L676`, `src/views/cert/credentials.vue#L275-L279`）
  2. 条件：仅在预览器触发 on-close 时 → closeCertQrImageViewer()：certQrViewerVisible = false、certQrViewerUrlList = []。 → 结果：预览器因 v-if 卸载，回到列表视图。 （`src/views/cert/credentials.vue#L623-L626`, `src/views/cert/credentials.vue#L275-L279`）

### 下载证书 PDF（`flow_download_cert`）
- **触发入口**：`下载证书` / `@click="downloadCert(scope.row)"（v-if="scope.row.certImg"）`（`src/views/cert/credentials.vue#L153`）
- **前置条件**：row.id 非空，否则 warning「证书ID不存在！」；row.certImg 非空，否则 warning「尚未生成电子版证书图片」
  1. 条件：无条件（两个前置校验通过后） → await certPdf({shId: this.$getShId(), memberCertId: row.id}) 请求证书 PDF 地址。（`callId`: cert__credentials__c019__certPdf） → 结果：拿到 res.data 下载地址；errno !== 0 或 data 为空时 warning「下载失败」。 （`src/views/cert/credentials.vue#L1069-L1103`）
  2. 条件：仅在 res.errno === 0 && res.data 成立时 → 按 certType 拼文件名：个人证书（this.certType === '2'）用 username ? `${certName}_${username}_${certNo}` : `${certName}_${certNo}`，单位证书用 companyName 同理；再 await this.downloadFileMixin({fileUrl: res.data, fileName, fileExt: 'pdf', windowOpen: false}) 以 blob 方式落盘。 → 结果：浏览器以「正式名称_姓名/单位_证书编号.pdf」下载文件；下载逻辑异常时 error 提示「下载失败，请稍后重试」。 （`src/views/cert/credentials.vue#L1079-L1107`, `src/common/mixin.js#L365-L399`）

### 单条证书上线 / 下线（`flow_row_online_offline`）
- **触发入口**：`{{ scope.row.online ? "下线" : "上线" }}` / `@click="offline(scope.row)"`（`src/views/cert/credentials.vue#L157-L159`）
- **前置条件**：按钮文案由 row.online 决定：已上线显示「下线」，未上线显示「上线」
  1. 条件：无条件 → offline(row) 先按 row.online 选确认文案（下线：'您确定要将此证书下线吗？下线之后，证书不对外查询，请谨慎操作！'；上线：'您确定要上线此证书吗？请谨慎操作！'），再 $confirm(tit, '提示', {type: 'warning'})。 → 结果：确认后进入请求分支；点取消走 .catch(() => {}) 静默返回。 （`src/views/cert/credentials.vue#L467-L476`）
  2. 条件：仅在用户确认后 → memberCertOnline({memberCertId: row.id}) 提交上下线。（`callId`: cert__credentials__c001__memberCertOnline） → 结果：按 res.errno === 0 显示 success / warning 提示；成功时再调 getCertList() 刷新列表。 （`src/views/cert/credentials.vue#L477-L482`）

### 单条证书作废（`flow_row_invalid`）
- **触发入口**：`作废` / `@click="invalidSign(scope.row)"`（`src/views/cert/credentials.vue#L156`）
  1. 条件：无条件 → await this.$confirm('确定要作废此证书吗？请谨慎操作！', '提示', {type: 'warning'})。 → 结果：确认后继续；取消时 $confirm 的 reject 未被捕获，方法直接中断。 （`src/views/cert/credentials.vue#L769-L772`）
  2. 条件：仅在用户确认后 → await batchInvalidMemberCert({ids: row.id, shId: this.$getShId(), invalid: true})。（`callId`: cert__credentials__c008__batchInvalidMemberCert） → 结果：按 errno 提示成功/失败，成功后 getCertList() 刷新，该行状态变为「已作废」。 （`src/views/cert/credentials.vue#L773-L775`）

### 删除单条证书（`flow_row_delete`）
- **触发入口**：`删除` / `@click="certDel(scope.row)"（v-perm="'credentials.delete'"）`（`src/views/cert/credentials.vue#L152`）
- **前置条件**：chamberInfo.buttonPermission 含 'credentials.delete'；item.id 非空（if (!item.id) return）
  1. 条件：无条件 → $confirm('您确定要删除吗？<br/>删除将会导致该证书二维码失效，请谨慎操作！', '提示', {dangerouslyUseHTMLString: true, type: 'warning'}) 弹出带换行的二次确认。 → 结果：确认后进入删除请求；取消走 .catch(() => {}) 静默返回。 （`src/views/cert/credentials.vue#L732-L737`）
  2. 条件：仅在用户确认后 → deleteMemberCert({id: item.id, shId: this.$getShId()})。（`callId`: cert__credentials__c005__deleteMemberCert） → 结果：按 errno 提示成功/失败；成功时先用 delUpdatePage({oldPage: this.page, data: this.list}) 修正页码（本页仅剩一条且非第 1 页时回退一页），再 getCertList() 刷新。 （`src/views/cert/credentials.vue#L738-L744`, `src/common/mixins/commonMixins.js#L60-L73`）

### 批量上线 / 下线证书（`flow_batch_online_offline`）
- **触发入口**：`上线 / 下线` / `@click="upDown(1)" / @click="upDown(0)"`（`src/views/cert/credentials.vue#L73-L74`）
- **前置条件**：批量操作栏仅在勾选至少一行后出现（xhy-table 的 showBatch = this.selectedRows.length && this.$slots.batch && this.$slots.batch.length）；源码未校验空勾选：未勾选时确认文案会显示「批量…0 个证书吗？」
  1. 条件：无条件 → 先把勾选行 id 拼成 ids = this.multipleSelection.map(item => item.id).join(',')，再 await this.$confirm(`确定要批量${online === 1 ? '上线' : '下线'} ${this.multipleSelection.length} 个证书吗？`, '提示', {type: 'warning'})。 → 结果：确认后继续；取消时 $confirm reject 未被捕获（方法无 try/catch），不会发请求。 （`src/views/cert/credentials.vue#L70-L83`, `src/components/xhyTable/xhyTable.vue#L41-L45`, `src/views/cert/credentials.vue#L750-L754`）
  2. 条件：仅在用户确认后 → await batchOnlineMemberCert({ids, shId: this.$getShId(), online})。（`callId`: cert__credentials__c006__batchOnlineMemberCert） → 结果：按 errno 提示，成功后 getCertList() 刷新；刷新时 xhy-table 的 data watcher 会调用 clearSelection()（选择列未配置 reserve-selection），选中行被清空、showBatch 变为 false，批量操作栏随之消失，勾选状态不会回填。 （`src/views/cert/credentials.vue#L755-L757`, `src/components/xhyTable/xhyTable.vue#L58-L61`, `src/components/xhyTable/xhyTable.vue#L41-L45`, `src/views/cert/credentials.vue#L85`, `src/views/cert/credentials.vue#L575-L578`）

### 批量作废证书（`flow_batch_invalid`）
- **触发入口**：`作废` / `@click="invalid(1)"`（`src/views/cert/credentials.vue#L75`）
- **前置条件**：批量操作栏已显示（至少勾选一行）；模板中「激活」入口（invalid(0) 分支）已被注释掉，见 src/views/cert/credentials.vue#L76，页面无入口
  1. 条件：无条件 → 拼接 ids 后 await this.$confirm(`确定要批量${invalid ? '作废' : '激活'} ${this.multipleSelection.length} 个证书吗？请谨慎操作！`, '提示', {type: 'warning'})；页面只传入 invalid = 1，因此文案固定为「批量作废」。 → 结果：确认后继续；取消时不发请求。 （`src/views/cert/credentials.vue#L760-L764`）
  2. 条件：仅在用户确认后 → await batchInvalidMemberCert({ids, shId: this.$getShId(), invalid: !!invalid})。（`callId`: cert__credentials__c007__batchInvalidMemberCert） → 结果：按 errno 提示，成功后 getCertList() 刷新，所选证书状态变为「已作废」。 （`src/views/cert/credentials.vue#L765-L767`）

### 批量删除证书（`flow_batch_delete`）
- **触发入口**：`删除` / `@click="deleteCertList()"（v-perm="'credentials.delete'"）`（`src/views/cert/credentials.vue#L72`）
- **前置条件**：chamberInfo.buttonPermission 含 'credentials.delete'，否则该 span 被隐藏；批量操作栏已显示（至少勾选一行）；源码未做空勾选校验
  1. 条件：无条件 → 拼接 ids 后 $confirm('您确认要删除选中的所有证书吗？<br/>删除将会导致该证书二维码失效，请谨慎操作！', '提示', {dangerouslyUseHTMLString: true, confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'})。 → 结果：确认后进入删除请求；取消静默返回。 （`src/views/cert/credentials.vue#L778-L786`）
  2. 条件：仅在用户确认后 → deleteMemberCerts({ids, shId: this.$getShId()})。（`callId`: cert__credentials__c009__deleteMemberCerts） → 结果：按 errno 提示；成功时 delUpdatePage({oldPage: this.page, data: this.list, sum: ids.length}) 修正页码后 getCertList() 刷新。 （`src/views/cert/credentials.vue#L787-L792`）

### 批量生成证书编号（`flow_batch_gen_cert_no`）
- **触发入口**：`生成证书编号` / `@click="batchGenCertNo()"`（`src/views/cert/credentials.vue#L77`）
- **前置条件**：certId 非空，否则 warning「请先选择证书模板！」直接中断；批量操作栏已显示（至少勾选一行）
  1. 条件：仅在 certId 非空时 → 拼接 ids 后 $confirm('已有编号的数据将会被跳过，是否批量生成证书编号？', '提示', {confirmButtonText: '确定', cancelButtonText: '取消', type: 'success'})，确认后开 $loading（文本「证书编号生成中...」）。 → 结果：进入生成流程；取消走 .catch(() => {}) 静默结束。 （`src/views/cert/credentials.vue#L963-L978`）
  2. 条件：仅在用户确认后 → batchGenNo({shId: this.$getShId(), mcIds: ids, certId: this.certId})。（`callId`: cert__credentials__c014__batchGenNo） → 结果：关闭 loading 后先 getCertList() 再按 errno 提示——注意源码不判断 errno 就刷新列表（失败时也会重新检索一次）。 （`src/views/cert/credentials.vue#L979-L983`）

### 清除证书图片（`flow_batch_clear_cert_img`）
- **触发入口**：`清除证书图片` / `@click="deleteCertImg()"`（`src/views/cert/credentials.vue#L78`）
- **前置条件**：certId 非空，否则 warning「请先选择证书模板！」；批量操作栏已显示（至少勾选一行）
  1. 条件：仅在 certId 非空时 → $confirm('是否清除选中证书的证书图片', '提示', {...}) 确认后开 $loading（文本「证书图片删除中...」）。 → 结果：进入清除流程；取消静默结束。 （`src/views/cert/credentials.vue#L988-L1003`）
  2. 条件：仅在用户确认后 → batchDeleteMemberCertImg({shId: this.$getShId(), ids, certId: this.certId})。（`callId`: cert__credentials__c015__batchDeleteMemberCertImg） → 结果：关闭 loading、getCertList() 刷新（同样不判断 errno），并按 errno 提示；被清除行的二维码与「下载证书」入口随之消失。 （`src/views/cert/credentials.vue#L1004-L1007`）

### 批量生成证书图片并跳转导出任务列表（`flow_batch_generate_certs`）
- **触发入口**：`生成证书图片` / `@click="batchGenerateCerts"（v-if="certId"）`（`src/views/cert/credentials.vue#L79`）
- **前置条件**：this.multipleSelection.length 非空，否则 warning「请先选择证书！」；certId 非空，否则 warning「请先选择证书模版！」
  1. 条件：无条件（两个前置校验通过后，无二次确认） → batchGenerateCerts({shId: this.$getShId(), certId: this.certId, memberCertIds: ids})，接口为 GET /admin/cert/certAutoImg/generateById。（`callId`: cert__credentials__c016__batchGenerateCerts） → 结果：errno !== 0 时 warning 提示并中断；成功时显示 success「系统处理中，请请耐心等待」。 （`src/views/cert/credentials.vue#L1013-L1019`）
  2. 条件：仅在接口返回 errno === 0 时 → this.$router.push({path: '/dashboard/exportTaskList', query: {taskType: 2}}) 跳转到导出任务列表。 → 结果：离开证书列表进入 constant__dashboard__exportTaskList，带上 taskType=2 以定位证书图片生成任务。 （`src/views/cert/credentials.vue#L1020-L1023`）

### 批量通知证书接收人（`flow_batch_notify`）
- **触发入口**：`通知接收人` / `@click="batchNotify()"`（`src/views/cert/credentials.vue#L80`）
- **前置条件**：批量操作栏已显示（至少勾选一行）；源码未做空勾选校验
  1. 条件：无条件 → 拼接 ids 后 $confirm('您确认要批量通知选中的证书持有人吗？', '提示', {...})，确认后开 $loading（文本「批量通知中...」）。 → 结果：进入通知流程；取消静默结束。 （`src/views/cert/credentials.vue#L1026-L1039`）
  2. 条件：仅在用户确认后 → batchNoticeRecipients({shId: this.$getShId(), ids})。（`callId`: cert__credentials__c017__batchNoticeRecipients） → 结果：关闭 loading 并按 errno 提示；与其它批量操作不同，本流程结束后不刷新列表。 （`src/views/cert/credentials.vue#L1040-L1043`）

### 批量修改证书字段（发证机关 / 发证日期 / 到期日期）（`flow_batch_update_fields`）
- **触发入口**：`修改字段` / `@click="batchUpdateFields()"`（`src/views/cert/credentials.vue#L81`）
- **前置条件**：this.multipleSelection.length 非空，否则 warning「请先选择要修改的证书！」；可选字段固定三项：发证机关 awardSource（input）、发证日期 awardTime（date）、到期日期 expireTime（date）
  1. 条件：仅在已勾选证书时 → batchUpdateFields()：复位 selectedField = ''、fieldValue = ''，置 batchUpdateFieldsVis = true 打开「批量修改字段」弹窗，弹窗内显示「将对选中的 {{ multipleSelection.length }} 个证书进行批量修改」。 → 结果：弹出批量修改弹窗；字段值输入项 v-if="selectedField"，未选字段时不显示。 （`src/views/cert/credentials.vue#L231-L267`, `src/views/cert/credentials.vue#L1110-L1120`）
  2. 条件：仅在切换「选择字段」下拉时 → onFieldChange() 清空 fieldValue；字段值控件按 getCurrentFieldType() 切换：'input' 渲染 el-input（placeholder 为「请输入发证机关」），'date' 渲染 el-date-picker（format / value-format 均为 yyyy-MM-dd）。 → 结果：切换字段后已填的值被清空，避免把上一个字段的值带到新字段。 （`src/views/cert/credentials.vue#L235-L260`, `src/views/cert/credentials.vue#L1122-L1137`）
  3. 条件：仅在点击「确 定」（:disabled="!selectedField || !fieldValue"）时 → confirmBatchUpdate()：先校验 selectedField / fieldValue，未通过则 warning「请选择字段并填写字段值！」；日期字段再做交叉校验——selectedField === 'expireTime' 时用 some 检查是否存在 expireDate <= awardDate 的行（命中提示「到期日期必须大于发证日期！」），selectedField === 'awardTime' 时检查 awardDate >= expireDate（命中提示「发证日期必须小于到期日期！」）；通过后 await $confirm(`确定要批量修改选中的 N 个证书的${fieldLabel}吗？`) 并开 $loading。 → 结果：任一校验不通过则中断并提示；取消确认框时进入 catch 分支，不修改任何数据。 （`src/views/cert/credentials.vue#L1146-L1205`）
  4. 条件：仅在用户确认后 → const res = await batchUpdateCertFields({shId: this.$getShId(), ids, fieldName: this.selectedField, fieldValue: this.fieldValue})，随后关闭 loading。（`callId`: cert__credentials__c020__batchUpdateCertFields） → 结果：按 errno 提示；成功时 closeBatchUpdateDialog() 关闭弹窗并 await getCertList() 刷新列表，失败时弹窗保留以便重试。 （`src/views/cert/credentials.vue#L1206-L1221`）

### 批量导入证书（下载模板 → 上传文件 → 预检 → 导入）（`flow_more_import_cert`）
- **触发入口**：`更多功能 -> 批量导入` / `@command="useMoreCert"（command = 1 → importCert()）`（`src/views/cert/credentials.vue#L53-L64`, `src/views/cert/credentials.vue#L912-L916`）
- **前置条件**：导入须知：先选择证书模板，下载模板并填写后上传文件，点击开始导入；文件仅接受 .xls / .xlsx，:limit="1"、:auto-upload="false"
  1. 条件：无条件 → importCert()：importCertVis = true 打开「证书导入」弹窗；若 certTempList.length === 1 则直接把 importCertTemId 设为该唯一模板（弹窗内下拉 :disabled="certTempList.length <= 1"）。 → 结果：导入弹窗打开，模板与文件两项均为必填。 （`src/views/cert/credentials.vue#L169-L206`, `src/views/cert/credentials.vue#L797-L804`）
  2. 条件：仅在点击「下载模板」时 → getCertExcelInfo()：先从 certTempList 中按 importCertTemId 查找模板，未找到则 warning「请先选择证书模板!」；随后 $confirm(`您确定要下载《${theCertTemplate.certName}》的导入模板吗?`, '证书信息导出')，确认后调 getCertExcel({shId: this.$getShId(), certId: this.importCertTemId})。（`callId`: cert__credentials__c010__getCertExcel） → 结果：errno === 0 时用 window.location.href = res.data 触发浏览器下载导入模板，否则 warning 提示。 （`src/views/cert/credentials.vue#L817-L839`）
  3. 条件：仅在 el-upload 触发 on-change 时 → handleAdd(file)：file.size > 5 * 1024 * 1024 时 warning「文件大小不能超过5M！」并 return false（不记录 this.file）；否则 this.file = file 并提示「添加文件成功！」。on-remove 清空 this.file，on-exceed 提示「只能上传一个文件！」。 → 结果：文件被暂存待上传；超限文件不会被记住，后续「开始导入」会再次被文件校验拦下。 （`src/views/cert/credentials.vue#L190-L198`, `src/views/cert/credentials.vue#L840-L857`）
  4. 条件：仅在点击「开始导入」且模板与文件均已就绪时 → beginImportCert()：先校验 importCertTemId、this.file；用 FormData append file / shId / certId 后开 $loading（「正在导入，大约需2-5分钟，请耐心等待！」），await importMemberCertPreview(formData) 做预检。（`callId`: cert__credentials__c011__importMemberCertPreview） → 结果：拿到预检结果 data.totalNum / data.errorNum / data.importDataId；errno !== 0 时 warning（res.errmsg || '导入失败'）并 close loading。 （`src/views/cert/credentials.vue#L858-L882`）
  5. 条件：仅在预检成功并确认「上传了X条数据,将有Y条数据被跳过，是否导入？」之后 → await importExcelData({importDataId: memberCertPreviewRes.data.importDataId}) 执行正式导入，随后关闭 loading。（`callId`: cert__credentials__c012__importExcelData） → 结果：errno !== 0 时 warning（errmsg || '导入失败'）；errno === 0 且 data 非空数组时 warning「单位:xxx 导入失败」（部分失败，弹窗不关闭））；全部成功时 closeImportCertDialog() + getCertList() + success 提示。 （`src/views/cert/credentials.vue#L885-L900`, `src/views/cert/credentials.vue#L805-L816`）

### 导出证书 excel（`flow_more_export_excel`）
- **触发入口**：`更多功能 -> 导出excel` / `@command="useMoreCert"（command = 4 → exportCert()）`（`src/views/cert/credentials.vue#L61`, `src/views/cert/credentials.vue#L923-L925`）
  1. 条件：无条件 → exportCert()：certExportVis = true 打开「证书导出」弹窗（选择证书下拉绑定 certExportId，选项来自 certTempList）。 → 结果：弹窗打开；未选择证书时「确 定」按钮因 :disabled="!certExportId" 不可点。 （`src/views/cert/credentials.vue#L207-L222`, `src/views/cert/credentials.vue#L1048-L1051`）
  2. 条件：仅在点击「确 定」且 certExportId 非空时 → certExportToExcel()：exportMemberCert({shId: this.$getShId(), certId: this.certExportId})。（`callId`: cert__credentials__c018__exportMemberCert） → 结果：errno === 0 时 window.location.href = res.data 触发下载并关闭弹窗，否则 warning 提示；方法末尾无条件把 certExportId 置空，下次打开需重新选择。 （`src/views/cert/credentials.vue#L1053-L1067`）

### 导出证书图片并跳转导出任务列表（`flow_more_export_cert_image`）
- **触发入口**：`更多功能 -> 导出证书图片` / `@command="useMoreCert"（command = 5 → exportCertImg()）`（`src/views/cert/credentials.vue#L62`, `src/views/cert/credentials.vue#L926-L928`）
- **前置条件**：certId 非空，否则 warning「请先选择证书模板！」
  1. 条件：仅在 certId 非空时 → exportCertImg()：$confirm('您确认要导出证书的图片吗？', '提示', {...type: 'success'})，确认后开 $loading（「证书图片导出中...」）并用 getDateParams() 组装与列表相同的筛选条件。 → 结果：进入导出请求；取消时 .then 不执行、界面无提示，但确认框的 `.then` 链没有 `.catch`，会产生未捕获的 Promise rejection。 （`src/views/cert/credentials.vue#L932-L947`）
  2. 条件：仅在用户确认后 → exportCertImage(params) 提交导出任务。（`callId`: cert__credentials__c013__exportCertImage） → 结果：关闭 loading 并按 errno 提示；成功时 this.$router.push({path: '/dashboard/exportTaskList'}) 跳转导出任务列表（不携带 query）。 （`src/views/cert/credentials.vue#L948-L958`）

### 批量颁证（`flow_more_batch_issue_cert`）
- **触发入口**：`更多功能 -> 批量颁证` / `@command="useMoreCert"（command = 2 → this.$refs['certAutoProduceDouble'].certAutoProduce()）`（`src/views/cert/credentials.vue#L59`, `src/views/cert/credentials.vue#L917-L919`）
- **前置条件**：共享组件 cert-auto-produce-double 已挂载（:cert-type="certType*1"、:chamber-cert-list="certTempList"），源码用 && 短路防止 ref 不存在
  1. 条件：仅在 this.$refs['certAutoProduceDouble'] 存在时 → 调用共享组件的 certAutoProduce() 打开组件自己的「批量生成证书图片」弹窗（页面菜单入口文案为「批量颁证」）：组件先调 certListWithPageImg 拉取模板列表；弹窗内「生成」按钮（handle_certAutoProduce）再调 certAutoImgGenerate，成功后组件内部直接 $router.push('/dashboard/exportTaskList', {query: {taskType: 2}}) 离开本页。getMemberCertsByCertId 只在组件模板中被注释掉的「本电脑生成」分支里使用（certAutoProduceDouble.vue#L25），页面无入口。 → 结果：弹出「批量生成证书图片」弹窗：模板下拉由组件自行请求 certListWithPageImg，父页传入的 :chamber-cert-list 在该组件内未被使用（只有 :cert-type 生效）。 （`src/views/cert/credentials.vue#L224-L225`, `src/views/cert/credentials.vue#L917-L919`, `src/components/certComponents/certAutoProduceDouble.vue#L25`, `src/components/certComponents/certAutoProduceDouble.vue#L101-L107`, `src/components/certComponents/certAutoProduceDouble.vue#L120-L132`）
  2. 条件：仅在组件抛出 success 事件时（@success="getCertList"）——该事件只由 certAutoImgSuccess 在组件「本电脑生成」流程全部完成后 emit，而打开该流程的按钮已在组件模板中被注释、certAutoProduceVis 也只由该分支置 true，故本页 UI 上不可达 → @success="getCertList" 绑定存在但如上不可达；本页实际可达的「批量颁证 -> 生成」分支成功后组件自行跳转 /dashboard/exportTaskList，不刷新本页列表。（`callId`: cert__credentials__c002__searchCerts） → 结果：若该回调能触发会按当前筛选重新检索（searchCerts）；实际从本页 UI 走不到，列表不会因批量颁证刷新。 （`src/views/cert/credentials.vue#L224-L225`, `src/components/certComponents/certAutoProduceDouble.vue#L139-L170`, `src/components/certComponents/certAutoProduceDouble.vue#L181-L188`）

### 批量生成证书二维码（`flow_more_batch_gen_qrcode`）
- **触发入口**：`更多功能 -> 批量生成证书二维码` / `@command="useMoreCert"（command = 3 → this.$refs['certQRCode'].changeCertQRCodeVis()）`（`src/views/cert/credentials.vue#L60`, `src/views/cert/credentials.vue#L920-L922`）
- **前置条件**：共享组件 cert-q-r-code 已挂载（:chamber-cert-list="certTempList"），源码用 && 短路防止 ref 不存在
  1. 条件：仅在 this.$refs['certQRCode'] 存在时 → 调用共享组件的 changeCertQRCodeVis() 显示批量生成二维码弹窗，组件内部再调 batchGenCertQrCode 接口。 → 结果：弹出二维码批量生成界面，模板列表取父页的 chamber-cert-list。 （`src/views/cert/credentials.vue#L227`, `src/views/cert/credentials.vue#L920-L922`）
  2. 条件：仅在组件抛出 success 事件时 → @success="getCertList" 触发列表刷新（searchCerts）。（`callId`: cert__credentials__c002__searchCerts） → 结果：二维码生成后列表刷新；行内 qrCode 列出现缩略图即可点击预览。 （`src/views/cert/credentials.vue#L227`, `src/views/cert/credentials.vue#L547-L567`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `cert__credentials__c001__memberCertOnline` | {{ scope.row.online ? "下线" : "上线" }} | `POST /admin/cert/memberCertOnline` | `70236aea12e432586a8b209d5f20fa89c17837e2e8f311c6bcb2a027025b3e25` | - | `src/views/cert/credentials.vue#L477` |
| `cert__credentials__c002__searchCerts` | getCertList | `POST /admin/cert/searchMemberCerts` | `d97de5a47cc2cbddad85206834893b6cbdc952d51688809a82e7abe7d4b26501` | - | `src/views/cert/credentials.vue#L559` |
| `cert__credentials__c003__genCertQrCode` | getQrCode | `GET /admin/cert/genCertQrCode` | `fd59c92a8a64946bf1ff039ffec057cde0a06af70e96e84f09840d0b47e3a2c3` | - | `src/views/cert/credentials.vue#L682-L684` |
| `cert__credentials__c004__certList` | getCertTempList | `GET /admin/cert/certList` | `f8f4da8f6e2fde8c3b733f17e74c857015b5ead2af55d0b737dc456b5b2b4cb5` | else of if (certTempListMap[this.certType]) | `src/views/cert/credentials.vue#L715-L718` |
| `cert__credentials__c005__deleteMemberCert` | 删除 | `POST /admin/cert/deleteMemberCert` | `76a3c132fb5f3677e44bea8417476c0b8068de2351d8df2d10e0ddb1eb56df33` | if (!item.id) return; | `src/views/cert/credentials.vue#L738` |
| `cert__credentials__c006__batchOnlineMemberCert` | 上线 | `POST /admin/cert/batchOnlineMemberCert` | `320eade0359ac7524c598fb09a0baaf944e1fa47528d76c91d2d2c3adb3d1694` | - | `src/views/cert/credentials.vue#L755` |
| `cert__credentials__c007__batchInvalidMemberCert` | 作废 | `POST /admin/cert/batchInvalidMemberCert` | `12807bf6c05b8d724a7d06c8cca35d010e54151fb7264f1481eb31b53080a1c6` | - | `src/views/cert/credentials.vue#L765` |
| `cert__credentials__c008__batchInvalidMemberCert` | 作废 | `POST /admin/cert/batchInvalidMemberCert` | `12807bf6c05b8d724a7d06c8cca35d010e54151fb7264f1481eb31b53080a1c6` | - | `src/views/cert/credentials.vue#L773` |
| `cert__credentials__c009__deleteMemberCerts` | 删除 | `POST /admin/cert/deleteMemberCerts` | `f164f0ea6b0a60ec6bce5f42940e3d4cf1dc87bd8667ebc3ed18131a5770cab5` | - | `src/views/cert/credentials.vue#L787` |
| `cert__credentials__c010__getCertExcel` | 下载模板 | `GET /admin/cert/getCertExcel` | `c9660c85aad0b2114b0bdb39779bd886dbf1b34ef43bb51bb6f1a189a75ae8ce` | if (!theCertTemplate) return this.$message.warning("请先选择证书模板!"); | `src/views/cert/credentials.vue#L828-L831` |
| `cert__credentials__c011__importMemberCertPreview` | 开始导入 | `POST /admin/cert/importMemberCertPreview` | `780b6f2e1a4095680366b810972f517000d554ab5b90b44a253b058b0c0bca3f` | - | `src/views/cert/credentials.vue#L875` |
| `cert__credentials__c012__importExcelData` | 开始导入 | `POST /admin/cert/importExcelData` | `a0bf81f2c2ff861359bfbe806d66d62e7747afccd6a959696101184a90a07840` | - | `src/views/cert/credentials.vue#L886` |
| `cert__credentials__c013__exportCertImage` | exportCertImg | `POST /admin/cert/exportCertImage` | `fd5aa563e26d10da44ea1a8a23df4a7d10ecc57153d0945f1db07939cfea8cba` | if (!this.certId) return this.$message.warning('请先选择证书模板！'); | `src/views/cert/credentials.vue#L948` |
| `cert__credentials__c014__batchGenNo` | 生成证书编号 | `POST /admin/cert/batchGenNo` | `0196c8b32ab23fb92a5addb35b6898e9e68d3409aa7ef1edc7c3fbeb4c5e20c5` | if (!this.certId) return this.$message.warning('请先选择证书模板！'); | `src/views/cert/credentials.vue#L979` |
| `cert__credentials__c015__batchDeleteMemberCertImg` | 清除证书图片 | `POST /admin/cert/batchDeleteMemberCertImg` | `6a1b3676571011c2f0276105a7bf30e57ab61773fcc51ac81e660a67f92c4ef0` | if (!this.certId) return this.$message.warning('请先选择证书模板！'); | `src/views/cert/credentials.vue#L1004` |
| `cert__credentials__c016__batchGenerateCerts` | 生成证书图片 | `GET /admin/cert/certAutoImg/generateById` | `10695b31b90f0feeef7cac893f0c46bea5ca90aac7229c870edcbd9bbec7fc7b` | if (!this.multipleSelection.length) return this.$message.warning('请先选择证书！'); ; if (!this.certId) return this.$message.warning('请先选择证书模版！'); | `src/views/cert/credentials.vue#L1017` |
| `cert__credentials__c017__batchNoticeRecipients` | 通知接收人 | `POST /admin/cert/batchNoticeRecipients` | `9d7eed2773ac5c7cd76354f2e3e5624775231ebcc4a091c8ce4b70b386c3824a` | - | `src/views/cert/credentials.vue#L1040` |
| `cert__credentials__c018__exportMemberCert` | 确 定 | `GET /admin/cert/exportMemberCert` | `648d87d664451bfd5d4d0535ac4d0de5119c223f44c04b35cf5cfe7047049d78` | - | `src/views/cert/credentials.vue#L1058` |
| `cert__credentials__c019__certPdf` | 下载证书 | `GET /admin/cert/certPdf` | `0611324d77cc76a48417703604d3357f07934dbd8f0a5dc87f35bb8f8e03c1a6` | if (!row.id) return this.$message.warning('证书ID不存在！'); ; if (!row.certImg) return this.$message.warning('尚未生成电子版证书图片'); | `src/views/cert/credentials.vue#L1074-L1077` |
| `cert__credentials__c020__batchUpdateCertFields` | 确 定 | `POST /admin/cert/batchUpdateCertFields` | `b9da3af86779a60f2e3eb0fe37d09e1a6bc920fcbd4bed137ebbf1428c513709` | if (!this.selectedField \|\| !this.fieldValue) { return this.$message.warning('请选择字段并填写字段值！'); } | `src/views/cert/credentials.vue#L1213` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `cert__credentials__c002__searchCerts` | `data.list` | `list` | 是 | - | `src/views/cert/credentials.vue#L562` |
| `cert__credentials__c002__searchCerts` | `data.total` | `total` | 是 | - | `src/views/cert/credentials.vue#L566` |
| `cert__credentials__c011__importMemberCertPreview` | `data.totalNum` | `totalNum` | 是 | - | `src/views/cert/credentials.vue#L882` |
| `cert__credentials__c011__importMemberCertPreview` | `data.errorNum` | `errorNum` | 是 | - | `src/views/cert/credentials.vue#L882` |
| `cert__credentials__c011__importMemberCertPreview` | `data.importDataId` | `importDataId` | 是 | - | `src/views/cert/credentials.vue#L886` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__util__moreSearch`（`src/components/util/moreSearch.vue`，确定性：`conditional`）
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
  - `comp__components__xhyTable__fieldTableColumn`（`src/components/xhyTable/fieldTableColumn.vue`，确定性：`conditional`）
  - `comp__components__table__CustomTableColumn`（`src/components/table/CustomTableColumn.vue`，确定性：`confirmed`）
  - `comp__components__certComponents__certAutoProduceDouble`（`src/components/certComponents/certAutoProduceDouble.vue`，确定性：`conditional`）
  - `comp__components__certComponents__certQRCode`（`src/components/certComponents/certQRCode.vue`，确定性：`conditional`）
  - `comp__components__certComponents__addOrEditCert`（`src/components/certComponents/addOrEditCert.vue`，确定性：`conditional`）
  - `comp__components__xhyImagePreviewViewer__xhyImagePreviewViewer`（`src/components/xhyImagePreviewViewer/xhyImagePreviewViewer.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `constant__dashboard__exportTaskList`（参数：无，`src/views/cert/credentials.vue#L952-L954`）
  - `push` → `constant__dashboard__exportTaskList`（参数：taskType，`src/views/cert/credentials.vue#L1020-L1023`）

## 七、副作用与异常边界

- **[storage_write]** `localStorage:xhy_cert`：beforeDestroy 时把当前 {certId, certType} 序列化写入 localStorage 的 `xhy_cert`，下次进入本页由 init() 还原筛选状态（query 参数优先覆盖）。（`src/views/cert/credentials.vue#L391-L393`, `src/views/cert/credentials.vue#L411-L415`）
- **[route_navigation]** `constant__dashboard__exportTaskList`：「更多功能 -> 导出证书图片」确认并导出成功后 this.$router.push({path: '/dashboard/exportTaskList'})，跳到导出任务列表查看异步导出进度。（`src/views/cert/credentials.vue#L948-L955`）
- **[route_navigation]** `constant__dashboard__exportTaskList`：「生成证书图片」成功后 this.$router.push({path: '/dashboard/exportTaskList', query: {taskType: 2}}) 跳到导出任务列表并按 taskType=2 定位证书图片生成任务。（`src/views/cert/credentials.vue#L1017-L1024`）
- **[shared_component_open]** `comp__components__table__CustomTableColumn`：操作列表头内嵌列配置组件，按 list-type（certId ? 9 : 11）/ sub-type（证书类型）/ subject-id（certId）维度维护列显隐，回传后由 updateTableColumns 重建表格列。（`src/views/cert/credentials.vue#L140-L147`, `src/views/cert/credentials.vue#L534-L545`）
- **[shared_component_open]** `comp__components__xhyTable__xhyTable`：主表容器：提供 batch 插槽（批量操作栏，勾选后按 showBatch 渲染）、column 插槽（列定义）、selection-change / sort-change 事件转发给父页。（`src/views/cert/credentials.vue#L68-L164`, `src/components/xhyTable/xhyTable.vue#L4-L13`）
- **[shared_component_open]** `comp__components__xhyTable__fieldTableColumn`：非日期 / 状态 / 二维码列统一交给 field-table-column 渲染单元格值，父页只传 column 与 row。（`src/views/cert/credentials.vue#L133-L135`）
- **[shared_component_open]** `comp__components__util__moreSearch`：证书模板选中后挂载高级搜索组件（v-if="certId"，list-type 为 9/11、sub-type 为证书类型），抛出 requestListBySearch 驱动列表重查，列表返回后回调其 getSearchValNum() 刷新条件计数。（`src/views/cert/credentials.vue#L45-L47`, `src/views/cert/credentials.vue#L524-L532`, `src/views/cert/credentials.vue#L564`）
- **[shared_component_open]** `comp__components__certComponents__addOrEditCert`：新增与编辑证书复用同一共享表单组件：certAdd 调它的 addCertOpen({certType})、certEdit 调它的 editCertOpen({mcId})，提交后 afterSubmit 触发父页 getCertList。（`src/views/cert/credentials.vue#L229`, `src/views/cert/credentials.vue#L694-L708`）
- **[shared_component_open]** `comp__components__certComponents__certAutoProduceDouble`：「更多功能 -> 批量颁证」通过 ref 调 certAutoProduce() 打开批量颁证弹窗，成功回调 success 刷新列表。（`src/views/cert/credentials.vue#L224-L225`, `src/views/cert/credentials.vue#L917-L919`）
- **[shared_component_open]** `comp__components__certComponents__certQRCode`：「更多功能 -> 批量生成证书二维码」通过 ref 调 changeCertQRCodeVis() 打开二维码生成弹窗，成功回调 success 刷新列表。（`src/views/cert/credentials.vue#L227`, `src/views/cert/credentials.vue#L920-L922`）
- **[shared_component_open]** `comp__components__xhyImagePreviewViewer__xhyImagePreviewViewer`：点击二维码缩略图后挂载全屏图片预览器（v-if="certQrViewerVisible"），展示 canvas 补白底后的高清二维码，on-close 回调 closeCertQrImageViewer 卸载。（`src/views/cert/credentials.vue#L275-L279`, `src/views/cert/credentials.vue#L600-L626`）
- **[file_export]** `/admin/cert/getCertExcel`：「下载模板」成功后执行 window.location.href = res.data，由浏览器直接下载所选证书模板的导入用 Excel。（`src/views/cert/credentials.vue#L828-L837`）
- **[file_export]** `/admin/cert/exportMemberCert`：「证书导出」弹窗确定后 window.location.href = res.data 触发 Excel 下载，并关闭导出弹窗、清空 certExportId。（`src/views/cert/credentials.vue#L1058-L1066`）
- **[file_export]** `/admin/cert/certPdf`：「下载证书」拿到 PDF 地址后调用共享 mixin 的 downloadFileMixin 以 blob + <a download> 方式落盘，文件名按证书类型拼成「正式名称_姓名/单位名称_证书编号.pdf」。（`src/views/cert/credentials.vue#L1074-L1100`, `src/common/mixin.js#L365-L399`）
- **[clipboard]** `证书 PDF 下载链接（consoleH5 iframe 场景）`：downloadFileMixin 检测到 window.xhyIframeSource === 'consoleH5' 时改为 copyTextMixin(fileUrl) 复制下载链接，并弹确认框「链接已复制 / 请打开浏览器下载」，不再直接触发下载。（`src/common/mixin.js#L366-L374`）
- **[external_link]** `COS 证书图片/二维码资源域`：列表二维码缩略图与预览大图都经本页 mixin（src/common/mixin.js）提供的 cosW 过滤器 / 同名方法变换：非 shanghuiyi.com / data:image 的地址先 replaceCDN 换成 CDN 域名，再追加 imageView2/2/w/<w>|imageMogr2/auto-orient 的 COS 图片处理参数，属于跨域资源加载而非后端接口调用。（`src/views/cert/credentials.vue#L126-L129`, `src/views/cert/credentials.vue#L609-L616`, `src/common/mixin.js#L293-L301`, `src/common/mixin.js#L314-L321`）

- **边界/异常**：searchCerts 返回 res.errno !== 0 → getCertList 直接 `return this.$message.warning(res.errmsg)`，tableLoading 保持为 true（未复位），列表停留在上一次的数据或初始空列表，页面表格一直处于 loading 遮罩下。（`src/views/cert/credentials.vue#L558-L563`）
- **边界/异常**：模块级缓存未命中且 certList 返回 res.errno !== 0 → getCertTempList 直接 `return this.$message.warning(res.errmsg)` 中断：init() 不会继续调用 selectCert/getCertList，首屏不会发起 searchCerts；data 中 tableLoading 初始值就是 true（L331），没有任何复位路径，表格会一直停在 loading 遮罩，total 保持 0。（`src/views/cert/credentials.vue#L331`, `src/views/cert/credentials.vue#L711-L719`, `src/views/cert/credentials.vue#L727-L729`）
- **边界/异常**：模块级缓存 certTempListMap[this.certType] 已存在 → getCertTempList 不再请求 /admin/cert/certList，直接复用缓存列表；该对象定义在组件外的模块作用域（L313），因此本页生命周期内新增/删除证书模板后，模板下拉不会自动更新，需要刷新页面。（`src/views/cert/credentials.vue#L313`, `src/views/cert/credentials.vue#L711-L725`）
- **边界/异常**：切换「人员 / 单位」页签（changeCertType） → 方法读取 localStorage 的 `xhy_${this.certType}_certId`，但 beforeDestroy 只写入 `xhy_cert`，全项目无任何位置写入该键 —— getItem 恒为 null，certId 被置为 ''，模板筛选在每次切换类型后被清空。（`src/views/cert/credentials.vue#L456-L464`, `src/views/cert/credentials.vue#L391-L393`）
- **边界/异常**：未勾选任何行就点击批量「上线 / 下线 / 作废 / 删除 / 通知接收人」 → 这些方法都不校验 multipleSelection.length，仍会弹出「批量…0 个证书吗？」确认框，确认后以空 ids 字符串请求后端；只有「生成证书图片」与「修改字段」做了空选校验（分别提示「请先选择证书！」「请先选择要修改的证书！」）。（`src/views/cert/credentials.vue#L750-L757`, `src/views/cert/credentials.vue#L779-L787`, `src/views/cert/credentials.vue#L1013-L1015`, `src/views/cert/credentials.vue#L1111-L1114`）
- **边界/异常**：upDown / invalid / invalidSign 的 $confirm 被用户取消 → 这三个方法用 `await this.$confirm(...)` 且方法体没有 try/catch，取消产生的 reject 未被捕获，方法在确认处中断、后续接口不会发出，控制台出现未处理的 Promise rejection。（`src/views/cert/credentials.vue#L750-L755`, `src/views/cert/credentials.vue#L760-L765`, `src/views/cert/credentials.vue#L769-L773`）
- **边界/异常**：certDel / deleteCertList / batchNotify / batchGenCertNo / deleteCertImg 的确认框被取消（exportCertImg、getCertExcelInfo 的确认框取消不在此列） → 这些方法统一以 `.catch(() => {})` 兜底，取消后既不提示也不报错，用户无任何反馈。exportCertImg 不同：它的 `$confirm(...).then(...)` 链没有任何 `.catch`（L932-L959），取消确认框会产生未捕获的 Promise rejection；L956-L958 的 catch 属于 exportCertImage 请求 promise，只在请求失败时关闭 loading，与确认框取消无关。getCertExcelInfo（导入弹窗「下载模板」）的 $confirm(...).then(...) 同样没有 .catch（L822-L838），取消确认框也会产生未捕获的 Promise rejection。（`src/views/cert/credentials.vue#L745-L746`, `src/views/cert/credentials.vue#L794-L795`, `src/views/cert/credentials.vue#L984-L985`, `src/views/cert/credentials.vue#L1009-L1010`, `src/views/cert/credentials.vue#L1044-L1045`, `src/views/cert/credentials.vue#L932-L959`, `src/views/cert/credentials.vue#L822-L838`）
- **边界/异常**：导入时选择的文件超过 5MB → handleAdd 只提示「文件大小不能超过5M！」并 return false，this.file 不被赋值；随后点「开始导入」会命中 `if (!this.file) return this.$message.warning("请选择上传文件!")`，导入无法继续。（`src/views/cert/credentials.vue#L840-L849`, `src/views/cert/credentials.vue#L858-L860`）
- **边界/异常**：importExcelData 返回 errno === 0 但 data 为非空数组（部分单位导入失败） → 提示「单位:xxx,xxx 导入失败」并 return，证书导入弹窗不关闭、列表不刷新，用户可修正后重试；只有 data 为空才走 closeImportCertDialog() + getCertList() + success。（`src/views/cert/credentials.vue#L889-L897`）
- **边界/异常**：二维码白底预览处理失败（canvas 取不到 context 或图片跨域/加载失败） → createWhiteBackgroundQrCode reject 后走 catch：提示「预览处理失败，已显示原图」并改用 this.cosW(row.qrCode, 1080) 的原始图片地址打开预览，finally 中关闭 loading。（`src/views/cert/credentials.vue#L608-L620`, `src/views/cert/credentials.vue#L671-L673`）
- **边界/异常**：批量修改字段选择「到期日期」或「发证日期」 → 按选中行逐条做交叉校验：到期日期必须晚于各行 awardTime、发证日期必须早于各行 expireTime，任一行冲突即拦截并提示；但同时缺 awardTime / expireTime 的行会被 some 内部 `if (cert.awardTime)` / `if (cert.expireTime)` 跳过校验。（`src/views/cert/credentials.vue#L1152-L1189`）
- **边界/异常**：行内「下载证书」被触发但该行没有证书图片 → 按钮本身 v-if="scope.row.certImg" 不渲染；即便通过其它方式调用 downloadCert，也会先命中 `if (!row.certImg) return this.$message.warning('尚未生成电子版证书图片')` 而终止。（`src/views/cert/credentials.vue#L153`, `src/views/cert/credentials.vue#L1070-L1072`）
- **边界/异常**：证书导出弹窗确定后再次打开 → certExportToExcel 在发请求后无条件执行 this.certExportId = ''，即使导出失败也清空选择，因此「确 定」按钮会重新回到 :disabled="!certExportId" 的禁用态，必须重新选择证书。（`src/views/cert/credentials.vue#L1053-L1067`, `src/views/cert/credentials.vue#L219`）
- **边界/异常**：批量「生成证书编号」「清除证书图片」接口返回失败 → 两个方法都在 errno 判断之前先调 this.getCertList()（batchGenNo 在 L981、batchDeleteMemberCertImg 在 L1006），失败时也会额外触发一次 searchCerts 检索。（`src/views/cert/credentials.vue#L979-L983`, `src/views/cert/credentials.vue#L1004-L1007`）
- **边界/异常**：模板中被注释掉的批量「激活」入口：`<!-- <span @click="invalid()">激活</span> -->`（L76） → 被注释的是无参调用 invalid()（命中 invalid ? '作废' : '激活' 的「激活」分支），该分支在页面上没有入口（未绑定）、不可达；批量操作栏实际只能作废（invalid(1)，invalid 为真）。（`src/views/cert/credentials.vue#L75-L76`, `src/views/cert/credentials.vue#L760-L765`）
- **边界/异常**：方法 isExpire(expireTime)（L487-L504）与 showTime(time)（L594-L598） → 二者均在 methods 中定义但模板与脚本内均无调用点，属死代码/无入口；模板实际使用的是 isExpiration(time)（L104 与 L589-L593）。（`src/views/cert/credentials.vue#L487-L504`, `src/views/cert/credentials.vue#L589-L598`, `src/views/cert/credentials.vue#L102-L107`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：本页核心写入与配置能力封装在共享组件中：add-or-edit-cert（新增/编辑证书，内部 17 个接口）、cert-auto-produce-double（批量颁证，3 个接口）、cert-q-r-code（批量生成二维码，1 个接口）、more-search（高级搜索，8 个接口）、CustomTableColumn（列配置，1 个接口），这些组件的内部交互与字段提交细节不在本页入口切片内展开，本说明只覆盖父页传入的 props 与回调。（`src/views/cert/credentials.vue#L224-L229`, `src/views/cert/credentials.vue#L45-L47`, `src/views/cert/credentials.vue#L140-L147`）
- **[runtime_dependent]**（`refId=None`）：批量导入的实际耗时由后端异步处理决定（前端提示文案为「正在导入，大约需2-5分钟，请耐心等待！」），前端仅以 $loading 全屏遮罩等待 importMemberCertPreview / importExcelData 两个同步响应，无法从源码判定具体超时与进度。（`src/views/cert/credentials.vue#L866-L901`）
- **[runtime_dependent]**（`refId=None`）：二维码白底预览依赖 canvas 与 COS 图片的 CORS 配置（img.crossOrigin = 'anonymous' 后 toDataURL），浏览器安全策略或 CDN 未放行时只能看到降级原图，实际表现取决于部署环境的跨域设置。（`src/views/cert/credentials.vue#L628-L676`）
- **[other]**（`refId=None`）：v-perm 指令在 bind 阶段只按 store.state.chamberInfo.buttonPermission 数组做 display: none 隐藏，不下发额外鉴权；真正的写操作权限仍由后端 TokenAuthenticationManager 校验结果决定，前端隐藏不代表后端拒绝。（`src/common/vueUtils.js#L86-L98`, `src/views/cert/credentials.vue#L49-L51`）
