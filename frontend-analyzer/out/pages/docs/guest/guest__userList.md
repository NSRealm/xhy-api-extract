# `/guest/userList` — 用户管理 > 个人列表

- **`pageId`**：`guest__userList` · **菜单域**：`guest` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/guest/userList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1635-L1642`

## 一、页面概览

「个人列表」页（/guest/userList）位于「用户管理 -> 个人列表」，是协会个人用户（会员 / 专家 / 非会员 / 员工身份）的统一检索与账号运维主列表：可按身份、是否登录、关键词（姓名、手机号、单位名称、身份证号）检索分页，行内可编辑、重置密码、删除、关联认证单位、上传/删除头像，勾选后可批量打标签，更多功能里可导出用户、导入用户、设置初始密码、跳转个人字段设置。页面在左侧菜单的显隐由 permission.js 用后端返回的 res.path 与本地路由 path 比对后重算 meta.hidden 决定，但不限制已登录用户通过 URL 直达，也没有 meta.adminPerm 级别限制。初始化即调用 /admin/user/manage/getPersonList 拉首屏列表，其余写操作分别打向 resetPwd、updateInitPwd、updateAvatar、deletePerson、associateUser、exportPersonList，并复用 xhy-table、custom-table-column、field-table-column、member-import、cropper-pic、member-tag-batch-edit 等共享组件；跨页入口包括 /guest/userUpdate、/form/fieldIntegration、/dashboard/exportTaskList 以及会员任职视图（/user/memberOfferView）、专家详情（/expert/expertEdit）两个 router-link。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「用户管理 -> 个人列表」进入 /guest/userList（路由声明见 src/router/index.js 第 1635–1642 行）；行内「编辑」与「添加」会跳到 /guest/userUpdate，更多功能可跳到 /form/fieldIntegration 与 /dashboard/exportTaskList，身份列还可下钻会员任职视图页（/user/memberOfferView）与专家详情页（/expert/expertEdit）。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/guest/userList`） · 静态隐藏：`False`
- 该路由 meta 只声明了 title: '个人列表'，既没有 staticHidden 静态隐藏标记，也没有配置 meta.adminPerm，未命中 permission.js 中的任何硬编码隐藏名单
- 左侧菜单显隐由 permission.js 第 42–44 行在动态路由生成阶段按后端数据重算：child.meta.adminPerm 为空时执行 !checkPathExistence(role, route[i].path, path)，后端返回的 res.path 命中 /guest/userList 时 child.meta.hidden 为 false（菜单显示），未返回时置为 true（菜单隐藏）；该计算只作用于左侧导航

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- permission.js 第 135 行的 whiteList 仅包含 /printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList 五个路径，本路由不在其中；第 158 行对白名单直接 next()，第 160–168 行在缺少 shId/adminId/Authorization 时统一重定向到 /login
- 登录后 loadChamberRoutes 通过 router.addRoutes 把 asyncRouterMap 全量注册（第 117 行），beforeEach 第 170–177 行只按登录态与 to.matched[].meta.adminPerm 拦截 URL 直达；本路由没有 meta.adminPerm，因此不存在管理员级别直达限制，后端菜单路径只影响左侧菜单显隐
- permission.js 第 11 行的 productNot 为空数组，proRouter（第 14–28 行）没有可切割的路由，productId 分支不会对本路由做物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 「添加」按钮与行内「编辑」按钮带 v-perm="'userList.edit'"，行内「删除」带 v-perm="'userList.delete'"；v-perm 指令见 src/common/vueUtils.js 第 91–98 行，当前协会 store.state.chamberInfo.buttonPermission 不含该动作时元素 style.display = 'none'
- 更多功能下拉中「用户导入」需 v-perm="'userList.importUser'"、「初始密码」需 v-perm="'userList.initialPassword'"；「个人字段」用 v-permission="3"，指令见 src/common/vueUtils.js 第 65–84 行：getCurrentAdminLevel() >= 3（超管/销售/技术支持）才保留 DOM，否则从父节点移除
- 身份筛选下拉选项由 computed identityFilterOptions 生成：固定「全部」+ this.$memberTypeOptions({labelMode:'full', valueMap:{1:'person',2:'company'}, extras:[{label:'专家',value:'expert'},{label:'非会员',value:'user'}]})，随协会会员类型配置裁剪
- 身份列需 scope.row.identityList && scope.row.identityList.length 才渲染；subjectId 为空时只显示纯文本身份。会员身份在 identityType === identityEnum.Member && isOffer 时渲染 router-link 到 /user/memberOfferView?id=${subjectId}；其后 v-else-if 条件为 identityType === identityEnum.Member || identityType === identityEnum.Staff（即 Member 非 isOffer 或 Staff 任意 isOffer）时改为可点击 span（drawerOpen({type:'toMember'})）；专家身份渲染 router-link 到 /expert/expertEdit?id=${subjectId}
- 头像列的「删除头像」图标仅在 scope.row.ownAvatar 非空时出现（v-if="scope.row.ownAvatar"），有头像时用 el-image 预览、无头像时退化为 el-avatar 图标
- 设置密码弹窗字段文案随 setPwdType 切换：'resetPwd' 显示「个人密码」，否则显示「初始密码」；setPwdType === 'initPwd' 时额外显示灰字说明「设置后，本协会未设置密码的个人用户将统一使用该密码。」
- 行内关联按钮文案由 scope.row.companyId === "0" || !scope.row.authStatus ? '关联认证' : '已关联' 决定，两种情况都可点击进入关联弹窗

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：9 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页共 10 个接口调用点，对应 9 条 xhy-api 后端路由契约（updateAvatar 被 delOwnAvatar 与 optSnapshot 两处复用），全部经 Spring Security AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装在发包前自动注入 shId / branchId 公共参数并附加 MD5 签名与 X-CONSOLE-VERSION 请求头。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件（仅当 Vuex pageCommonState 中存在以 this.$route.fullPath 为键的缓存时才覆盖字段） → pageStateMixin 的 created 先于组件 created 执行：把 this.currentRouteName 置为 this.$route.fullPath，再从 this.$store.state.pageCommonState[this.currentRouteName] 遍历缓存键，仅对 data 中已声明的同名字段（page、size、keyword、fieldValue、hasLogin）赋缓存值 ?? 原值。；结果：从其他页面返回本页时恢复上次的分页页码、每页条数、关键词、身份筛选与是否登录筛选。 （证据：`src/common/pageStateMixin.js#L10-L20`, `src/views/guest/userList.vue#L237`, `src/views/guest/userList.vue#L294`）
2. **[created]** 条件：无条件 → created 钩子登记 this.needSetDataKeyMixin = ['page', 'size', 'keyword', 'fieldValue', 'hasLogin']（供 pageStateMixin 在 beforeDestroy 写回 Vuex），随后立即调用 getUserListRequest()：组参 {shId: this.$getShId(), page: this.page, size: this.size}，keyword 非空时追加 keyword、fieldValue 非空时追加 identity、hasLogin 非空时追加 hasLogin*1，POST /admin/user/manage/getPersonList 拉取首屏数据（无 await 阻塞后续渲染）。（覆盖 `callId`: guest__userList__c005__getPersonList）；结果：res.data.total 与 res.data.list 分别写入 total、list，loading 置 false；xhy-table 渲染首页个人用户列表，顶部「数量：{{total || 0}}」显示总数；errno !== 0 时 loading 复位并提示 res.errmsg。 （证据：`src/views/guest/userList.vue#L293-L296`, `src/views/guest/userList.vue#L464-L484`, `src/views/guest/userList.vue#L44-L45`）

## 四、用户核心交互流

### 按身份/是否登录/关键词筛选并翻页（`flow_filter_and_paging`）
- **触发入口**：`请选择类型（身份筛选）／是否登录／搜索框／底部分页` / `@change="handleChangeIdentity"、@change="_search"、@input="_search"、@current-change="getUserListRequest"`（`src/views/guest/userList.vue#L8-L23`, `src/views/guest/userList.vue#L26-L27`, `src/views/guest/userList.vue#L140-L142`）
- **前置条件**：identityFilterOptions 由 computed $memberTypeOptions 生成（「全部」+ 按协会会员类型裁剪的个人/单位会员 + 专家/非会员）
  1. 条件：无条件 → 切换身份下拉触发 handleChangeIdentity(val)：写入 this.fieldValue = val、page = 1，随即 getUserListRequest()；params 中 fieldValue 为空字符串时不带 identity 字段。（`callId`: guest__userList__c005__getPersonList） → 结果：列表按所选身份重新从第 1 页拉取，总数同步刷新。 （`src/views/guest/userList.vue#L558-L562`, `src/views/guest/userList.vue#L471-L472`）
  2. 条件：无条件（_search 经 debounce 包装，连续输入被合并） → 「是否登录」@change 与搜索框 @input 都调用 debounce 后的 _search：page 置 1 后 getUserListRequest()；hasLogin 非空时 params.hasLogin = this.hasLogin*1（已登录=1、未登录=0、「全部」为空串不带该字段），关键词受 maxlength="20" 且 clearable 约束。（`callId`: guest__userList__c005__getPersonList） → 结果：列表按登录状态与关键词重新过滤，页码回到第 1 页。 （`src/views/guest/userList.vue#L19-L27`, `src/views/guest/userList.vue#L486-L489`, `src/views/guest/userList.vue#L473`）
  3. 条件：无条件 → 分页组件 @current-change 直接绑定 getUserListRequest 按新页码请求，@size-change 绑定 _search（page 归 1）；每页条数可选 pageSizeArrayMixin = [10, 20, 50, 100]。（`callId`: guest__userList__c005__getPersonList） → 结果：按新页码/每页条数刷新表格，序号列按 {{ scope.$index + 1 + (page - 1) * size }} 重新编号。 （`src/views/guest/userList.vue#L140-L142`, `src/views/guest/userList.vue#L53-L57`, `src/common/mixins/commonMixins.js#L7-L11`）

### 新增个人用户（`flow_add_user`）
- **触发入口**：`添加` / `@click="updateUser()"`（`src/views/guest/userList.vue#L28`）
- **前置条件**：按钮带 v-perm="'userList.edit'"，需当前协会按钮权限包含 userList.edit
  1. 条件：无条件 → updateUser() 以默认空对象 row 调用：row.userId 不存在，query 保持空对象，执行 this.$router.push({path: '/guest/userUpdate', query: {}})。 → 结果：跳转到个人编辑页新增态（不带 userId 查询参数）。 （`src/views/guest/userList.vue#L527-L534`）

### 编辑个人用户（`flow_edit_user`）
- **触发入口**：`编辑` / `@click="updateUser(scope.row)"`（`src/views/guest/userList.vue#L130`）
- **前置条件**：按钮带 v-perm="'userList.edit'"
  1. 条件：无条件 → updateUser(scope.row)：row.userId 存在时 query.userId = row.userId，this.$router.push({path: '/guest/userUpdate', query: {userId}})。 → 结果：跳转到个人编辑页并加载该用户详情。 （`src/views/guest/userList.vue#L527-L534`）

### 重置个人密码（`flow_reset_password`）
- **触发入口**：`重置密码` / `@click="setUserPwd('resetPwd', scope.row)"`（`src/views/guest/userList.vue#L131`）
- **前置条件**：行内按钮无权限指令，所有可见行都可点击
  1. 条件：无条件 → setUserPwd('resetPwd', row) 清空 userPwdVal、置 setPwdType = 'resetPwd'、setPwdUserId = row?.userId || ''、userPwdVis = true，打开标题为「设置」的 el-dialog（width 430px，:close-on-click-modal="false"）：字段名显示「个人密码」，输入框 show-password 且 @input="onUserPwdInput" 实时剔除中文。 → 结果：弹窗以重置模式打开，提示语为 passwordMsg「密码长度在8-16位之间，且必须包含大写字母、小写字母、数字、特殊字符其中至少两项」。 （`src/views/guest/userList.vue#L374-L379`, `src/views/guest/userList.vue#L144-L159`, `src/views/guest/userList.vue#L349-L351`）
  2. 条件：仅在 userPwdVal 非空且 validatePassword 通过（长度 8–16、大写/小写/数字/特殊字符至少 2 类）时 → 点「确 定」执行 saveUserPwd：为空提示「您还没有输入个人密码」；格式不符提示 passwordMsg；setPwdType === 'resetPwd' 分支中 setPwdUserId 为空则提示「操作有误，请联系秘书处！」，否则 POST /admin/user/manage/user/resetPwd（userId、pwd）。（`callId`: guest__userList__c001__resetUserPwd） → 结果：按 res.errno 用 $message.success / $message.warning 提示 res.errmsg；errno === 0 时关闭弹窗。 （`src/views/guest/userList.vue#L381-L405`, `src/views/guest/userList.vue#L156`）

### 设置协会个人用户初始密码（`flow_init_password`）
- **触发入口**：`更多功能 -> 初始密码` / `@command="morePage"，命中 case 'clickUserPwd' 时调用 this.setUserPwd('initPwd')`（`src/views/guest/userList.vue#L37`, `src/views/guest/userList.vue#L573-L575`）
- **前置条件**：「初始密码」下拉项带 v-perm="'userList.initialPassword'"；setUserPwd('initPwd') 不带 row，因此 setPwdUserId 为空串
  1. 条件：command === 'clickUserPwd' → morePage 命中 clickUserPwd 分支调用 setUserPwd('initPwd')：打开同一个密码弹窗，字段名切换为「初始密码」，并因 setPwdType === 'initPwd' 额外显示灰字说明「设置后，本协会未设置密码的个人用户将统一使用该密码。」 → 结果：弹窗以初始密码模式打开，供统一设置未设密个人用户的初始密码。 （`src/views/guest/userList.vue#L573-L575`, `src/views/guest/userList.vue#L146-L154`）
  2. 条件：仅在 userPwdVal 非空且 validatePassword 通过时 → 点「确 定」执行 saveUserPwd 的 else 分支：POST /admin/user/manage/user/updateInitPwd（shId: this.$getShId(), pwd: this.userPwdVal）。（`callId`: guest__userList__c002__updateUserInitPwd） → 结果：按 res.errno 提示 res.errmsg；errno === 0 时关闭弹窗，未设密个人用户下次登录将使用该初始密码。 （`src/views/guest/userList.vue#L396-L404`）

### 删除个人用户（`flow_delete_user`）
- **触发入口**：`删除` / `@click="delUser(scope.row)"`（`src/views/guest/userList.vue#L132`）
- **前置条件**：按钮带 v-perm="'userList.delete'"；需在 $confirm 二次确认（文案含「删除后该用户所有相关数据如证书、参加活动等都会丢失且不可恢复，请谨慎操作！」）中点「确定」
  1. 条件：仅在二次确认通过（$confirm.then 回调）时 → delUser(row) 先组参 {userId: row.userId, shId: this.$getShId(), mobile: row.mobile}，$confirm 确认后 POST /admin/user/manage/deletePerson；errno === 0 时调用 getUserListRequest() 刷新列表并 $message.success('删除成功！')，否则 $message.warning(res.errmsg)。（`callId`: guest__userList__c009__deleteUser, guest__userList__c005__getPersonList） → 结果：删除成功后列表与总数按当前筛选条件重新拉取；失败仅提示后端错误信息。 （`src/views/guest/userList.vue#L536-L556`）

### 删除用户头像（`flow_delete_avatar`）
- **触发入口**：`删除头像（el-icon-delete 图标）` / `@click="delOwnAvatar(scope.row, scope.$index)"`（`src/views/guest/userList.vue#L90`）
- **前置条件**：头像列处于 column.prop === 'ownAvatar' 分支（v-else-if）；该行 scope.row.ownAvatar 非空（图标 v-if="scope.row.ownAvatar"）；需在 $confirm('确定删除头像吗?') 中点确定
  1. 条件：仅在确认删除后 → delOwnAvatar(row, index) 先 await this.$confirm("确定删除头像吗?", "提示", {type: 'warning'})，确认后 POST /admin/user/manage/updateAvatar（userId: row.userId、avatarUrl: ''、shId: this.$getShId()）；errno === 0 时把 row.ownAvatar 置空并 this.list.splice(index, 1, row) 回写。（`callId`: guest__userList__c003__updateAvatar） → 结果：该行头像由 el-image 变为 el-avatar 占位图标，「删除头像」图标随之消失；失败提示 res.errmsg。 （`src/views/guest/userList.vue#L417-L429`, `src/views/guest/userList.vue#L73-L90`）

### 上传并裁剪用户头像（`flow_upload_avatar`）
- **触发入口**：`上传头像（el-upload 内的 el-icon-edit 图标）` / `:http-request="httpRequestCos"、:on-success="res => uploadSuccess(res, scope.row, scope.$index)"`（`src/views/guest/userList.vue#L82-L88`）
- **前置条件**：头像列处于 column.prop === 'ownAvatar' 分支；beforeUploadMixin 校验通过：仅 image/gif、jpeg、png、jpg、bmp，单张不超过 20M
  1. 条件：无条件（校验通过后） → el-upload 走自定义 http-request httpRequestCos，调用 cosUploadFileObj({filePath: file, typeName: 'user', type: 'ownAvatar', tmp: 1}) 把原图上传到 COS；成功后 onSuccess(res, file) 触发 uploadSuccess，把返回地址写入 cropperObj.img、置 cropperObj.vis = true 记录 ownAvatarIndex = scope.$index。 → 结果：cropper-pic 头像裁剪弹层打开（:cropperObj 绑定 cropperObj，:type="{ large: 'user', small: 'ownAvatar' }")。 （`src/views/guest/userList.vue#L453-L462`, `src/views/guest/userList.vue#L447-L451`, `src/views/guest/userList.vue#L198-L199`, `src/common/mixin.js#L433-L444`）
  2. 条件：仅在 ownAvatarIndex 已设置（if (!this.ownAvatarIndex && this.ownAvatarIndex !== 0) return 通过） → 在 cropper-pic 上确认裁剪后触发 @optSnapshot → optSnapshot(url) 调 POST /admin/user/manage/updateAvatar（userId: this.list[this.ownAvatarIndex].userId、avatarUrl: url、shId: this.$getShId()）；errno === 0 时 splice 回写该行 ownAvatar。（`callId`: guest__userList__c004__updateAvatar） → 结果：列表对应行头像更新为裁剪后的图片地址；失败提示 res.errmsg 且不回写。 （`src/views/guest/userList.vue#L431-L445`, `src/views/guest/userList.vue#L198-L199`）

### 将用户关联认证到单位（`flow_associate_company`）
- **触发入口**：`关联认证 / 已关联` / `@click="associateCompany(scope.row)"`（`src/views/guest/userList.vue#L133`）
- **前置条件**：按钮文案由 scope.row.companyId === "0" || !scope.row.authStatus ? '关联认证' : '已关联' 决定，两种状态都可点击
  1. 条件：无条件 → associateCompany(row) 先 GET /admin/user/manage/getAssociatedCompanyName（shId: this.$getShId(), userId: row.userId）取该用户当前所属单位名；errno !== 0 时提示 res.errmsg 并 return，成功则写入 associate.companyName = res.data || ''、associate.userId = row.userId、associate.vis = true，打开「将用户关联到单位」弹窗（width 600px）。（`callId`: guest__userList__c006__getAssociatedCompanyName） → 结果：弹窗显示「关联类型: 单位员工」与带回显单位名的远程搜索下拉，并附「可修改调整」的 tooltip 说明。 （`src/views/guest/userList.vue#L491-L497`, `src/views/guest/userList.vue#L165-L196`）
  2. 条件：仅在输入关键词（if (!val) return 通过）时 → 下拉键入触发 :remote-method="remoteMethod"：以 {page: 1, size: 10, shId: this.$getShId(), keyword: val} GET /admin/user/manage/getCompanyListForSelect，请求前置 associate.loading = true，返回后复位并把 res.data 写入 associate.list。（`callId`: guest__userList__c007__getCompanyListForSelect） → 结果：下拉出现按关键词命中的候选单位，供选择或手工改写单位名称。 （`src/views/guest/userList.vue#L499-L514`, `src/views/guest/userList.vue#L175-L180`）
  3. 条件：无条件 → 点「认证确定」执行 confirmAssociateCompany：POST /admin/user/manage/associateUser（shId: this.$getShId(), userId: this.associate.userId, companyName: this.associate.companyName），按 res.errno 提示；errno === 0 时 await getUserListRequest() 刷新列表，最后把 associate.vis 置 false 关闭弹窗。（`callId`: guest__userList__c008__associateUser, guest__userList__c005__getPersonList） → 结果：关联成功后列表刷新（后端 associateUser 会写入 companyId 并把 authStatus 置 true），该行关联按钮文案由「关联认证」变为「已关联」；失败时只提示后端信息、列表不刷新，但弹窗同样会被关闭——第 524 行的 associate.vis = false 在 errno 判断之外无条件执行。 （`src/views/guest/userList.vue#L516-L525`, `src/views/guest/userList.vue#L194`）

### 更多功能：用户导出 / 用户导入 / 个人字段（`flow_more_menu`）
- **触发入口**：`更多功能（下拉：用户导出、用户导入、初始密码、个人字段）` / `@command="morePage"`（`src/views/guest/userList.vue#L30-L40`）
- **前置条件**：「用户导入」需 v-perm="'userList.importUser'"、「初始密码」需 v-perm="'userList.initialPassword'"、「个人字段」需 v-permission="3"
  1. 条件：command === 'clickExport' → morePage 命中 clickExport 分支调 clickExport()：以 {shId: this.$getShId(), identity: this.fieldValue, keyword: this.keyword, exportTitle: '用户列表导出'} POST /admin/user/manage/exportPersonList，并立即 $notify 一条 duration: 0 的「文件正在导出中.....」提示。（`callId`: guest__userList__c010__userExcelExport） → 结果：errno === 0 时 push /dashboard/exportTaskList 打开导出任务列表（constant__dashboard__exportTaskList）；无论成败 finally 中关闭那条常驻提示，非 0 时提示 res.errmsg。 （`src/views/guest/userList.vue#L565-L582`, `src/views/guest/userList.vue#L587-L613`）
  2. 条件：command === 'clickImport' → morePage 命中 clickImport 分支调用 this.$refs['user-import'].clickImport()，把导入流程交给共享组件 member-import（:haveBranch="haveBranch"、importType="guest"，组件内部含模板下载/导入预览等接口）。 → 结果：打开用户导入弹层；导入完成时子组件 emit importSuccess，触发 importSuccess() 重新 getUserListRequest() 刷新列表。 （`src/views/guest/userList.vue#L570-L572`, `src/views/guest/userList.vue#L162-L163`, `src/views/guest/userList.vue#L584-L586`）
  3. 条件：command === 'goFieldSet' → morePage 命中 goFieldSet 分支执行 this.$router.push({path: '/form/fieldIntegration', query: {tab: 'user'}})。 → 结果：跳转到个人字段整合页并预置 tab=user。 （`src/views/guest/userList.vue#L576-L578`）

### 批量给选中用户打标签（`flow_batch_tag`）
- **触发入口**：`打标签` / `@click="setMemberTagsInBatch"`（`src/views/guest/userList.vue#L48`）
- **前置条件**：已在表格中勾选至少 1 行（selectedIds.length 非 0）；selectedIds 由 selectedRows 映射 item.userId 得到
  1. 条件：仅在 selectedIds.length >= 1 时（否则提示「请选择至少1条记录！」并 return） → setMemberTagsInBatch() 调 this.$refs['memberTagBatchEdit'].openTagBox({subjectType: 3, subjectIds: this.selectedIds})，把批量打标签弹层交给共享组件 member-tag-batch-edit 处理。 → 结果：打标签弹层打开并带上已勾选用户的 subjectIds（subjectType 固定 3 = 个人用户）。 （`src/views/guest/userList.vue#L337-L340`, `src/views/guest/userList.vue#L208`）
  2. 条件：子组件 emit getList（@getList="batchEditTagSuccess"） → batchEditTagSuccess() 重新调用 getUserListRequest() 刷新列表，并执行 removeSelection()：this.$refs.Table?.clearSelection() 清空表格勾选、selectedRows 置空。（`callId`: guest__userList__c005__getPersonList） → 结果：列表按当前筛选条件刷新，勾选状态被清空。 （`src/views/guest/userList.vue#L343-L346`, `src/views/guest/userList.vue#L413-L416`）

### 点击姓名/身份打开用户或会员抽屉（`flow_open_drawer`）
- **触发入口**：`姓名单元格 / 身份单元格` / `@click="drawerOpen({type:'toUser', idObj:{userId: scope.row.userId}})"、@click="drawerOpen({type:'toMember', idObj:{memberId: subjectId}})"`（`src/views/guest/userList.vue#L67`, `src/views/guest/userList.vue#L101-L104`）
- **前置条件**：身份列需 subjectId 非空；Member 且 isOffer 走 /user/memberOfferView router-link，Expert 走 /expert/expertEdit router-link，其余 Member 与 Staff（v-else-if 条件为 Member || Staff）走 toMember 抽屉；drawerOpen 由 Vue.mixin(commonMixins) 全局注入，页内声明 <user-drawer ref="userDrawer"> 与 <member-drawer ref="memberDrawer"> 承接
  1. 条件：仅在 idObj.userId / idObj.memberId 非空时（drawerOpen 内 isIdEmpty 校验，为空直接 return） → drawerOpen 在 $nextTick 里按 type 取 this.$refs.userDrawer 或 this.$refs.memberDrawer，调用抽屉的 openDrawer(idObj)；ref 未挂载时只 console.warn('The Drawer component is not yet mounted.')。 → 结果：右侧抽屉打开对应用户/会员详情；抽屉内 @drawerOpen 事件会反向调用本页 drawerOpen 在同两抽屉间切换。 （`src/views/guest/userList.vue#L200-L207`, `src/common/mixins/commonMixins.js#L38-L59`, `src/main.js#L63`）
  2. 条件：仅在 identityType === identityEnum.Member && isOffer 或 identityType === identityEnum.Expert 时 → 会员身份且 isOffer 渲染 <router-link :to="`/user/memberOfferView?id=${subjectId}`">，点击直接路由跳转会员任职视图页（路由 title「任职视图」）；专家身份（identityType === identityEnum.Expert）渲染 router-link 到 `/expert/expertEdit?id=${subjectId}`（路由 title「专家详情」）。 → 结果：直接离开当前列表进入会员任职视图页或专家详情页，不再打开抽屉。 （`src/views/guest/userList.vue#L98-L106`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `guest__userList__c001__resetUserPwd` | 确 定 | `POST /admin/user/manage/user/resetPwd` | `00389b83a8616f870f204cc62dc316ae8c12614bf038d782ac9f99bd082414ae` | if (!this.validatePassword(this.userPwdVal)) { return this.$message.warning(this.passwordMsg); } ; if (this.setPwdType === 'resetPwd') | `src/views/guest/userList.vue#L392-L395` |
| `guest__userList__c002__updateUserInitPwd` | 确 定 | `POST /admin/user/manage/user/updateInitPwd` | `4d37e15f75aa62ef4375cd7118c4a40410e1a824e69832b86d45a0de1c0cd265` | if (!this.validatePassword(this.userPwdVal)) { return this.$message.warning(this.passwordMsg); } ; else of if (this.setPwdType === 'resetPwd') | `src/views/guest/userList.vue#L397-L400` |
| `guest__userList__c003__updateAvatar` | 删除头像 | `POST /admin/user/manage/updateAvatar` | `fe7eb4b19224c46345d7513d6d35df61432bf06586f2bc3b417f38e216fb6be7` | - | `src/views/guest/userList.vue#L419-L423` |
| `guest__userList__c004__updateAvatar` | optSnapshot | `POST /admin/user/manage/updateAvatar` | `fe7eb4b19224c46345d7513d6d35df61432bf06586f2bc3b417f38e216fb6be7` | if (!this.ownAvatarIndex && this.ownAvatarIndex !== 0) return; | `src/views/guest/userList.vue#L433-L437` |
| `guest__userList__c005__getPersonList` | getUserListRequest | `POST /admin/user/manage/getPersonList` | `839966daa32ed1e4ed8f6b0d8a061a86c51070eb5a1ba07c8616997e721346b6` | - | `src/views/guest/userList.vue#L475` |
| `guest__userList__c006__getAssociatedCompanyName` | {{ scope.row.companyId === "0" \|\| !scope.row.authStatus ? '关 | `GET /admin/user/manage/getAssociatedCompanyName` | `5b9f41d94a3b4336c00b834f7f66eadcb7594b2eba5b198fbf4108f7469b1c5b` | - | `src/views/guest/userList.vue#L492` |
| `guest__userList__c007__getCompanyListForSelect` | remoteMethod | `GET /admin/user/manage/getCompanyListForSelect` | `306a3dee1fb84939c97b0f788a09d93cddc4af05e6aaaea3ba00c713fc9df8ca` | if (!val) return; | `src/views/guest/userList.vue#L509` |
| `guest__userList__c008__associateUser` | 认证确定 | `POST /admin/user/manage/associateUser` | `ab164ee0f818c5c351ca871e24fb66de75c4fed3dc307d5b5183c2351591ec0f` | - | `src/views/guest/userList.vue#L517-L521` |
| `guest__userList__c009__deleteUser` | 删除 | `POST /admin/user/manage/deletePerson` | `bb3655c97e2bdc9685e60181b5ab178afd08c69e9175acdef4ad837bae6a5f2c` | - | `src/views/guest/userList.vue#L547` |
| `guest__userList__c010__userExcelExport` | clickExport | `POST /admin/user/manage/exportPersonList` | `37a82427c4c19157c6beeedc66b44f2ba0d7f976e0476f930ff5d0555aadee23` | - | `src/views/guest/userList.vue#L600` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `guest__userList__c005__getPersonList` | `data.total` | `total` | 是 | - | `src/views/guest/userList.vue#L481` |
| `guest__userList__c005__getPersonList` | `data.list` | `list` | 是 | - | `src/views/guest/userList.vue#L482` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
  - `comp__components__xhyTable__fieldTableColumn`（`src/components/xhyTable/fieldTableColumn.vue`，确定性：`conditional`）
  - `comp__components__table__CustomTableColumn`（`src/components/table/CustomTableColumn.vue`，确定性：`confirmed`）
  - `comp__components__memberImport__memberImport`（`src/components/memberImport/memberImport.vue`，确定性：`conditional`）
  - `comp__components__cropperPic__cropperPic`（`src/components/cropperPic/cropperPic.vue`，确定性：`confirmed`）
  - `comp__components__memberTags__memberTagBatchEdit`（`src/components/memberTags/memberTagBatchEdit.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `guest__userUpdate`（参数：userId，`src/views/guest/userList.vue#L530-L533`）
  - `push` → `form__fieldIntegration`（参数：tab，`src/views/guest/userList.vue#L577`）
  - `push` → `constant__dashboard__exportTaskList`（参数：无，`src/views/guest/userList.vue#L602-L605`）
  - `router_link` → ``/user/memberOfferView?id=${subjectId}``（参数：无，`src/views/guest/userList.vue#L99-L100`）
  - `router_link` → ``/expert/expertEdit?id=${subjectId}``（参数：无，`src/views/guest/userList.vue#L105`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyTable__xhyTable`：列表主体用 xhy-table（:loading、:data、:row-key="row => row.userId"，监听 @select / @select-all / @selection-change）承接多选与 #batch、#column 两个插槽；分页由页面自己的 el-pagination 承担。（`src/views/guest/userList.vue#L44-L50`）
- **[shared_component_open]** `comp__components__table__CustomTableColumn`：操作列表头使用 custom-table-column（:list-type="3" :sub-type="1" subject-id="0"），通过 @updateTableColumns 回传列配置触发 updateTableColumns 重建 tableColumn（并把 sortable 改写为 'custom'），组件内部会调用 src/api/activity.js#updateListColumns 保存列偏好。（`src/views/guest/userList.vue#L124-L125`, `src/views/guest/userList.vue#L327-L336`）
- **[shared_component_open]** `comp__components__xhyTable__fieldTableColumn`：姓名/头像/身份以外的自定义列统一由 field-table-column（:column="column" :row="scope.row"）按字段类型渲染。（`src/views/guest/userList.vue#L112-L114`）
- **[shared_component_open]** `comp__components__memberImport__memberImport`：更多功能 ->「用户导入」调用 this.$refs['user-import'].clickImport() 复用 member-import 导入组件（importType="guest"，内部约 12 个接口），导入成功后 emit importSuccess 触发列表刷新。（`src/views/guest/userList.vue#L162-L163`, `src/views/guest/userList.vue#L570-L572`）
- **[shared_component_open]** `comp__components__cropperPic__cropperPic`：头像上传成功后由 cropper-pic 承担裁剪，确认裁剪通过 @optSnapshot 回传地址再写入 updateAvatar。（`src/views/guest/userList.vue#L198-L199`, `src/views/guest/userList.vue#L447-L451`）
- **[shared_component_open]** `comp__components__memberTags__memberTagBatchEdit`：勾选后「打标签」通过 openTagBox({subjectType: 3, subjectIds}) 唤起批量标签编辑组件，完成时 emit getList 触发列表刷新与勾选清空。（`src/views/guest/userList.vue#L208`, `src/views/guest/userList.vue#L337-L346`）
- **[file_upload_cos]** `src/api/cos.js#cosUploadFileObj`：头像上传走 COS 直传：cosUploadFileObj({filePath: file, typeName: 'user', type: 'ownAvatar', tmp: 1})，成功后把返回地址写入 cropperObj 再进入裁剪与 updateAvatar 回写。（`src/views/guest/userList.vue#L453-L462`, `src/views/guest/userList.vue#L227`）
- **[file_export]** `/admin/user/manage/exportPersonList`：更多功能 ->「用户导出」以当前筛选条件（identity、keyword、exportTitle='用户列表导出'）提交异步导出任务，期间用 duration: 0 的 $notify 常驻「文件正在导出中.....」，finally 中关闭提示。（`src/views/guest/userList.vue#L587-L613`）
- **[route_navigation]** `guest__userUpdate`：「添加」与行内「编辑」都 push 到 /guest/userUpdate（添加不带 query，编辑带 query.userId）。（`src/views/guest/userList.vue#L527-L534`）
- **[route_navigation]** `form__fieldIntegration`：更多功能 ->「个人字段」push /form/fieldIntegration?tab=user。（`src/views/guest/userList.vue#L576-L578`）
- **[route_navigation]** `constant__dashboard__exportTaskList`：导出接口返回 errno === 0 后 push /dashboard/exportTaskList 查看导出任务进度。（`src/views/guest/userList.vue#L600-L605`）
- **[vuex_write]** `Vuex:PAGE_COMMON_STATE`：pageStateMixin 在 beforeDestroy 时按 needSetDataKeyMixin = ['page','size','keyword','fieldValue','hasLogin'] 取出当前值，commit('PAGE_COMMON_STATE', [currentRouteName, {...旧值, ...新值}]) 缓存本页筛选与分页状态。（`src/common/pageStateMixin.js#L22-L28`, `src/common/pageStateMixin.js#L35-L39`, `src/views/guest/userList.vue#L294`）

- **边界/异常**：/admin/user/manage/getPersonList 返回 errno !== 0 → loading 复位为 false 并提示 res.errmsg，list 与 total 保持上一次的值，表格不刷新。（`src/views/guest/userList.vue#L475-L479`）
- **边界/异常**：搜索框连续输入关键词 → _search 由 debounce 包装：连续输入只在停顿后发一次 getPersonList，并把 page 重置为 1；输入框 maxlength="20"、clearable，清空后 keyword 为空串不再带该参数。（`src/views/guest/userList.vue#L486-L489`, `src/views/guest/userList.vue#L26-L27`, `src/views/guest/userList.vue#L471`）
- **边界/异常**：「设置」密码弹窗输入为空或密码格式不合规（长度不在 8–16，或大写/小写/数字/特殊字符少于 2 类） → saveUserPwd 依次提示「您还没有输入个人密码 / 您还没有输入初始密码」与 passwordMsg「密码长度在8-16位之间，且必须包含大写字母、小写字母、数字、特殊字符其中至少两项」，均不发请求。（`src/views/guest/userList.vue#L381-L387`, `src/views/guest/userList.vue#L354-L371`, `src/views/guest/userList.vue#L268`）
- **边界/异常**：重置密码时 setPwdUserId 为空（异常调用或行数据缺失 userId） → 提示「操作有误，请联系秘书处！」并 return，不调用 resetUserPwd。（`src/views/guest/userList.vue#L390-L392`）
- **边界/异常**：「删除」用户时二次确认被取消 → $confirm 走 reject，delUser 的 .then 回调不执行，deletePerson 不被调用，列表与数据保持不变（该 Promise 链未捕获 rejection）。（`src/views/guest/userList.vue#L542-L555`）
- **边界/异常**：「删除头像」的 $confirm 被取消 → delOwnAvatar 中 await this.$confirm(...) 之后的 updateAvatar 不会执行（未捕获 rejection），头像保持不变。（`src/views/guest/userList.vue#L417-L424`）
- **边界/异常**：未勾选任何记录就点「打标签」 → 提示「请选择至少1条记录！」并 return，不打开 member-tag-batch-edit 弹层。（`src/views/guest/userList.vue#L337-L340`）
- **边界/异常**：关联单位弹窗的远程搜索收到空关键词 → remoteMethod 首行 if (!val) return 直接返回，不发 getCompanyListForSelect，associate.list 保持原候选；搜索失败时提示 res.errmsg 且不改列表。（`src/views/guest/userList.vue#L499-L513`）
- **边界/异常**：cropper-pic 回传地址时 ownAvatarIndex 仍为初始空串 → optSnapshot 首行 if (!this.ownAvatarIndex && this.ownAvatarIndex !== 0) return 直接返回，不会误更新第 0 行；索引为 0 时仍视为有效索引，正常更新。（`src/views/guest/userList.vue#L431-L433`）
- **边界/异常**：xhy-table 的 Table ref 尚未就绪时执行 removeSelection → 使用可选链 this.$refs.Table?.clearSelection()，不会抛错，仅把 selectedRows 置空。（`src/views/guest/userList.vue#L413-L416`）
- **边界/异常**：GET /admin/user/manage/getPersonList 请求本身失败（网络/HTTP 异常使 Promise reject，而不是业务 errno !== 0） → getUserListRequest 内没有 try/catch，await 之后的第 477 行 loading = false 不会执行，loading 会一直停在 true、list 与 total 保持原状；页面不会给出针对本次加载的自定义提示（只有全局 axios 拦截器的网络错误提示），该 rejection 未被捕获。（`src/views/guest/userList.vue#L464-L484`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：member-import（内部约 12 个接口：模板下载、导入预览、从业类型等）、member-tag-batch-edit（内部 4 个标签接口 getTagGroupList / batchGetSubjectTags / batchAddSubjectTags / batchDeleteSubjectTags）与 custom-table-column（内部 updateListColumns）的具体流程封装在共享组件内，不属于本页 apiCalls，本页只负责唤醒它们并接收回调。（`src/views/guest/userList.vue#L162-L163`, `src/views/guest/userList.vue#L208`, `src/views/guest/userList.vue#L124-L125`）
- **[runtime_dependent]**（`refId=None`）：身份筛选选项依赖全局 $memberTypeOptions（按协会 memberTypeExist 裁剪个人/单位会员选项）与运行时权限数据 store.state.chamberInfo.buttonPermission、getCurrentAdminLevel()，因此同一路由在不同协会/不同管理员下可见的筛选项与按钮并不一致。（`src/views/guest/userList.vue#L307-L323`, `src/common/vueUtils.js#L50-L54`, `src/views/guest/userList.vue#L299`）
- **[other]**（`refId=None`）：导出提示的关闭依赖 Element UI 通知实例内部结构（this.$notify.close(nowNotify.$root.id, ...) 后再 setTimeout 移除 dom），导出请求异常时的提示与页面跳转以运行时实际行为为准。（`src/views/guest/userList.vue#L594-L612`）
