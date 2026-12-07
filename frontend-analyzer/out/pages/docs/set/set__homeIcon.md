# `/set/homeIcon` — 设置管理 > 首页工具栏

- **`pageId`**：`set__homeIcon` · **菜单域**：`set` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/set/homeIcon/homeIcon.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3721-L3728`

## 一、页面概览

「首页工具栏」页（/set/homeIcon，routeName=homeIcon）位于左侧导航「设置管理 -> 首页工具栏」，用于按「位置」（首页/我的页面/名片/用户后台首页/专家门户）或「收纳盒」（utilBox）两个维度维护首页图标工具栏：新增、编辑、上线/下线、删除、拖拽排序，并支持把收纳盒绑定到某个文章栏目。左侧菜单显隐由后端下发的 res.path 在 permission.js 中运行时重算（只影响导航展示），路由本身只做登录态校验，没有 meta.adminPerm 限制，也不按后端菜单路径拦截 URL 直达。首屏在 created 中让 /admin/homeIcon/list 与 /admin/homeIcon/storageList 无 await 同步发起并发完成，写操作分别落到 /admin/homeIcon/update、/admin/homeIcon/create、/admin/homeIcon/delete 与 /admin/homeIcon/bindingCategorySn，链接类型下拉的候选数据来自问卷、考试、证书、申报、投票、展会等 20 余个业务列表接口。交互控件复用 DraggedSvg（拖拽手柄）、home-icon-font（图标字体）、icon-selector（图标选择器）、cropper-pic（图片裁剪）、135Editor（富文本）五个共享组件，并可通过「去编辑」跳转 /set/minaBox、在相册无视频时跳转 /new/ChamberAlbum、通过「返回」执行 router.go(-1) 回到上一页。

## 二、四层权限与入口约束

- **访问入口**：由左侧导航「设置管理 -> 首页工具栏」进入 /set/homeIcon，也可由已登录管理员直接输入 URL 访问。该组件同时被活动/活动模板工具栏以 props 形式复用（subjectId + pageTitle + toolbarLocation，toolbarLocation 默认 3 表示活动工具栏、8 表示活动模板工具栏），复用时隐藏顶部「位置」下拉并把 location 固定为 toolbarLocation。
- **URL 参数**：type：仅当 type === 'customModule' 时生效——把 location 置为 5（自定义模块工具栏）并清空 storageListValue；其他取值保持默认 location = 1（首页）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/set/homeIcon`） · 静态隐藏：`False`
- 本路由声明在 asyncRouterMap 中（src/router/index.js#L3721-L3728），meta 只有 title: '首页工具栏'，未声明 meta.adminPerm，也没有静态声明 hidden
- 左侧菜单显隐在运行时由 permission.js 第 42–44 行重算：本路由没有 meta.adminPerm，因此走 child.meta.hidden = !checkPathExistence(role, '/set', '/set/homeIcon') 分支（utils/commonMenu.js 的 menuPath 把父级 path 与子级 path 拼成 '/set/homeIcon'，第三个实参不是裸 'homeIcon'）——后端 res.path 的 /set 分组下含 homeIcon 时菜单显示，未下发时隐藏；父级「设置管理」的 hidden 由「子项是否全部隐藏」推导
- 以上计算只改变左侧导航展示，既不改变动态路由注册结果，也不构成 URL 直达拦截

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本页需要登录：permission.js 第 160–168 行在 shId / adminId / authorization 任一缺失时把访问重定向到 /login；permission.js 第 158 行的名单只放行 /subFormList、/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe 等少数辅助路由，本页不在其中
- 登录后 loadChamberRoutes 通过 router.addRoutes 全量注册动态路由；beforeEach 第 170–178 行只按登录态与 to.matched[].meta.adminPerm 拦截，本路由没有 meta.adminPerm，所以不会因为后端未下发该菜单而在地址栏直达时被拦（后端菜单路径只影响左侧菜单显隐这一层）
- physicalRoutePruningGates 为空，没有 proRouter 物理裁剪门禁；组件按需加载 import('@/views/set/homeIcon/homeIcon')

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部统计区（链接类型数量与「工具栏：上线数/总数」）仅在 location !== 5 时渲染（v-if="location !== 5"）
- 顶部「位置」下拉仅在未传 subjectId 时渲染（v-if="!subjectId"），选项固定为 1 首页 / 2 我的页面 / 4 名片 / 6 用户后台首页 / 7 专家门户
- 顶部「收纳盒」下拉仅在 ![6].includes(location) && !(subjectId && toolbarLocation !== 3) 时渲染（模板工具栏复用时不出现收纳盒）
- 「关联栏目」按钮仅在 !!(storageListValue) 时渲染（v-if="!!storageListValue"）
- 表格操作列「配置收纳盒」仅在 scope.row.typeName === 'utilBox' 时出现，「去编辑」仅在 scope.row.typeName === 'minaBox' 时出现
- 编辑弹窗「选择图标」按钮的可见条件是 v-if="!hasFlatStorageBox"，而 hasFlatStorageBox = (storageObj.id && storageObj.showType === 2) || (location === 5)（平铺收纳盒或自定义模块场景改用 9:5 图片，不再提供图标字体）
- 编辑弹窗内「收纳盒」只读项 v-if="storageListValue"，其后的「位置」项为 v-else-if="!subjectId && location !== 5" 且 :disabled；「显示权限」单选 v-if="subjectId"，「弹窗提示」textarea v-if="[1,2,4].includes(location)"
- 「保存并上线」按钮仅在 !form.online 时渲染（v-if="!form.online"）
- 「进入权限」（访客/用户/会员）仅在 ['jumpH5','utilBox','customLayout'].includes(form.typeName) && form.location !== 6 时渲染；「屏幕方向」同理受 form.location !== 6 限制
- 会员名录类型的会员类型单选按协会权限裁剪：个人会员 v-if="$allowMemberType(1)"、单位会员 v-if="$allowMemberType(2)"、专家为无条件项

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：37 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 41 个调用点关联 37 条后端路由契约，按服务归属为 xhy-api 30 条、xhy-info-service 4 条、xhy-declare-service 3 条（对应调用点 33 / 5 / 3，其中 7 条路由不属于 xhy-api），均受 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 的 Bearer Token 校验保护；全局 Axios 封装在发包前自动注入 shId / branchId、X-CONSOLE-VERSION 以及 sign / signTimeStamp（MD5 加签，upload 除外）。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件（进入路由即执行，早于页面自身 created） → 局部混入 pageStateMixin 的 created 以 this.$route.fullPath 为 key 读取 Vuex pageCommonState，把上次离开本页时缓存的字段（页面在 created 中声明 needSetDataKeyMixin = ['location','storageListValue']）按 hasOwnProperty 判断后回填到组件 data；缓存为空对象时不做任何赋值，本步不发请求。；结果：二次进入本页时恢复上次的工具栏位置与收纳盒选择，使列表停留在同一维度；真实数据随后由页面 created 的两个请求刷新。 （证据：`src/common/pageStateMixin.js#L10-L20`, `src/views/set/homeIcon/homeIcon.vue#L559`）
2. **[created]** 条件：无条件 → 页面 created 先声明 needSetDataKeyMixin = ['location','storageListValue']；若存在 props.subjectId 则把 location 覆盖为 toolbarLocation（默认 3）；随后解构 this.$route.query，当 type === 'customModule' 时置 location = 5 并清空 storageListValue。；结果：确定本次列表的位置维度与收纳盒初值；本步只改组件状态、不发起任何请求，随后才无 await 依次发起 getList() 与 getStorageList()。 （证据：`src/views/set/homeIcon/homeIcon.vue#L726-L735`）
3. **[created]** 条件：无条件（与第 4 步按源码顺序同步发起、无 await 阻塞，两请求异步并发完成） → 调用 getList()：先 tableLoading = true，再以 {shId: this.$getShId(), location: this.storageListValue || this.location}（subjectId 非空时追加 subjectId）请求 /admin/homeIcon/list，.then 中仅在 errno === 0 时写入 iconList 并关闭 loading。（覆盖 `callId`: set__homeIcon__c027__getWxHomeIconList）；结果：渲染当前位置（或收纳盒）下的工具栏表格，含序号、图片、标题、链接类型、状态与操作列。 （证据：`src/views/set/homeIcon/homeIcon.vue#L737`, `src/views/set/homeIcon/homeIcon.vue#L1230-L1242`）
4. **[created]** 条件：无条件（紧接第 3 步同步发起，无 await 阻塞） → 调用 getStorageList()：以 {location, shId: this.$getShId(), subjectId: this.subjectId || null} 请求 /admin/homeIcon/storageList，errno === 0 时把返回数组复制进 storageListOptions，并在 storageListValue 非空时按 id 回填 storageListIconName。（覆盖 `callId`: set__homeIcon__c025__storageList）；结果：填充顶部「收纳盒」下拉的选项；errno !== 0 时通过 $message.warning(errmsg) 提示并保持空选项。 （证据：`src/views/set/homeIcon/homeIcon.vue#L739`, `src/views/set/homeIcon/homeIcon.vue#L1100-L1115`）
5. **[created]** 条件：无条件（在 getList()、getStorageList() 两次请求均已发起之后同步执行） → 执行 initUeditorConfig()：复制 this.$config.ueditor135Config、设 initialFrameHeight = 580、zIndex = 3000，并从 toolbars[0] 中移除 savetemp 后写回 this.ueditor135Config。；结果：为后面的富文本抽屉备好 135 编辑器配置；本步只改本地配置对象，不发请求。 （证据：`src/views/set/homeIcon/homeIcon.vue#L741`, `src/views/set/homeIcon/homeIcon.vue#L1566-L1579`）
6. **[mounted]** 条件：无条件 → initializeSortable() 调用 initDraggableUtil({context: this, listName: 'iconList', apiMethod: updateHomeIconSort})，把表格首列的 DraggedSvg 拖拽手柄绑定为行排序；首屏只做绑定不发请求，排序结果在拖拽结束后由 apiMethod 提交（updateHomeIconSort 内部 http.post('/homeIcon/move')）。；结果：表格行可拖拽调整顺序，改动顺序通过 updateHomeIconSort 回写后端。 （证据：`src/views/set/homeIcon/homeIcon.vue#L744-L755`, `src/views/set/homeIcon/homeIcon.vue#L44-L46`, `src/views/set/homeIcon/homeIcon.vue#L546-L547`, `src/api/sortOrder.js#L43-L45`）

## 四、用户核心交互流

### 切换工具栏位置并刷新列表与收纳盒选项（`flow_change_toolbar_location`）
- **触发入口**：`请选择工具栏位置（首页 / 我的页面 / 名片 / 用户后台首页 / 专家门户）` / `@change="changeLocation($event, prevLocation)"`（`src/views/set/homeIcon/homeIcon.vue#L11-L18`）
- **前置条件**：顶部「位置」下拉仅在未传 subjectId 时渲染（v-if="!subjectId"）；切换前的位置由 @focus="prevLocation = location" 记录，作为 changeLocation 的第二个实参
  1. 条件：无条件 → changeLocation(newLocation, oldLocation) 计算 isMmsOld = oldLocation === 6 与 isMmsNew = newLocation === 6，当 isMmsOld !== isMmsNew 时调用 clearLinkTypeOnLocationChange() 清空 form.typeName、form.iconName、formTypeObj 与 formSelectList。 → 结果：MMS 首页与其它位置的链接类型集合完全不同，跨类切换时清空已选链接类型，避免残留非法 typeName。 （`src/views/set/homeIcon/homeIcon.vue#L1118-L1125`, `src/views/set/homeIcon/homeIcon.vue#L1132-L1141`）
  2. 条件：无条件（第 1 步之后同步执行） → 清空 storageListValue 后调用 getList()，以 location = this.location 重新请求 /admin/homeIcon/list。（`callId`: set__homeIcon__c027__getWxHomeIconList） → 结果：表格切换为新位置下的工具栏列表（清空收纳盒选择后回到位置维度）。 （`src/views/set/homeIcon/homeIcon.vue#L1127-L1128`, `src/views/set/homeIcon/homeIcon.vue#L1230-L1242`）
  3. 条件：无条件（与第 2 步同步发起、无 await 阻塞） → 调用 getStorageList() 重新请求 /admin/homeIcon/storageList，刷新该位置下的收纳盒下拉选项。（`callId`: set__homeIcon__c025__storageList） → 结果：收纳盒选项随位置变化；由于 storageListValue 已在第 2 步被置空，getStorageList 回调里的 if (this.storageListValue) 不成立，storageListIconName 保留切换前的旧值、不会被重置。 （`src/views/set/homeIcon/homeIcon.vue#L1129`, `src/views/set/homeIcon/homeIcon.vue#L1100-L1115`）

### 切换到某个收纳盒内部的图标列表（`flow_change_storage_box`）
- **触发入口**：`请选择（顶部「收纳盒」下拉，带 clearable）` / `@change="changeStorageValue"`（`src/views/set/homeIcon/homeIcon.vue#L22-L29`）
- **前置条件**：收纳盒下拉仅在 ![6].includes(location) && !(subjectId && toolbarLocation !== 3) 时渲染；选项来自 storageListOptions（:label="item.iconName"、:value="item.id"）
  1. 条件：无条件 → changeStorageValue(val) 调用 getList()，此时 getList 的 params.location 取 this.storageListValue || this.location，即用收纳盒 id 作为列表维度请求 /admin/homeIcon/list。（`callId`: set__homeIcon__c027__getWxHomeIconList） → 结果：表格切换为该收纳盒容器内部的图标列表；清空下拉后回到位置维度的列表。 （`src/views/set/homeIcon/homeIcon.vue#L1154-L1155`, `src/views/set/homeIcon/homeIcon.vue#L1232-L1237`）
  2. 条件：无条件 → 按 id 在 storageListOptions 中命中后回填 storageListIconName，供编辑弹窗「收纳盒」只读项展示。 → 结果：弹窗内「收纳盒」名称与当前所选收纳盒一致。 （`src/views/set/homeIcon/homeIcon.vue#L1156-L1159`, `src/views/set/homeIcon/homeIcon.vue#L114-L119`）

### 新增工具栏图标并选择链接类型（联动加载类型专属下拉）（`flow_add_icon_and_choose_type`）
- **触发入口**：`添加` / `@click="add"`（`src/views/set/homeIcon/homeIcon.vue#L37`）
- **前置条件**：「添加」按钮无 v-if/v-show 限制，进入页面即可点击；弹窗标题按 form.id 判定：为空时显示「添加工具栏」，有 id 时显示「编辑」
  1. 条件：无条件 → add() 先 clearFormTypeObj() 重置 formTypeObj（并把 customLayoutDrawer.content / tempContent 清空），再遍历 form 把各字段置空，令 form.location = this.location、form.sortOrder = this.iconList.length + 1，最后 vis = true 打开弹窗。 → 结果：弹出空白的「添加工具栏」弹窗，位置按当前工具栏上下文预填、序号按当前列表长度预填。 （`src/views/set/homeIcon/homeIcon.vue#L757-L767`, `src/views/set/homeIcon/homeIcon.vue#L769-L789`）
  2. 条件：仅在所选链接类型命中 applySpecialFormSelect 的复杂类型分支时（album / columnArticleList2 / columnArticleList3 / articleList / branchSection / certQuery / certCategoryQuery / spec / memberDirectory） → 「链接类型」下拉 @change="changeTypeSelect" 后，先按 currentLinkTypeList 命中项把 item.obj 逐键 $set 进 formTypeObj、iconName 为空时取 item.iconName、normalizeMemberDirectoryMemberType() 校正会员类型，再 await this.changeFormSelectType()（内部就是 applyFormSelectByType）：memberDirectory 调 loadMemberDirectoryTagGroupOptions() 请求 /admin/tag/groupList、album 分类调 getTagList(3)、branchSection 分类调 getTagList(2)、spec 调 getTagList(5)、certCategoryQuery 调 getTagList(13)（均为 /admin/classification/getList）、certQuery 的「其他证书」调 getCertList('certList')（/admin/cert/certList），结果分别写入 formSelectList / memberDirectoryTagGroupOptions。（`callId`: set__homeIcon__c001__getTagGroupList, set__homeIcon__c014__classificationList, set__homeIcon__c015__certList） → 结果：弹窗渲染该链接类型专属的二级选择项并预填默认值；memberDirectory 的默认会员类型按 $allowMemberType(1)/(2) 兜底为 '1' → '2' → '3'。 （`src/views/set/homeIcon/homeIcon.vue#L136-L142`, `src/views/set/homeIcon/homeIcon.vue#L792-L805`, `src/views/set/homeIcon/homeIconFormSelect.js#L510-L652`, `src/views/set/homeIcon/homeIconFormSelect.js#L629-L647`）
  3. 条件：仅在 applySpecialFormSelect 未命中、改走 FORM_SELECT_PRESETS 预置分支时 → applyPreset 按 typeName 一次性加载下拉候选并写入 formSelectList：question→getQuestionList(0)、collectInfo→getQuestionList(4)、dataReport→getQuestionList(7)、works/worksShow→getQuestionList(6)、threeService→getServerSortList()、serveList→getServeList()、certCenter→getCertList('certList')、certMap→getCertList('companyCert')、supplyDemandList→getSupplyTagList()、declaration/declarationEachComment→getDeclarationList()、resolve→getVoteList()、exhibition→getExhibitionList()、certAddProcess→getCertProcessList(1)、certEditProcess→getCertProcessList(2)、infoQuery→getInfoQueryList()、knowledgeRace→getRaceList()、dailyQuestion→getDailyQuestionList()、practitionerQuery→getPractitionerList()、practitionerDirectory→getPractitionerList(1)、practitionerCompanyDirectory→getPractitionerList(2)、editPractice→getPractitionerList()、continueEducation→getContinueEducationList()、activity→getActivityList() 并 after 追加 getOtherSelectList()→getTagList(16)、journal→getTagList(4)、training→getTagList(6)、expertShow→getTagList(1)、newList/classroom→getCategoryOptions()；pointsList / pointsRanking 直接用预设的静态 list、memberOfferApply 用本地 branchListMixin 过滤，均不发请求。（`callId`: set__homeIcon__c008__certAuditList, set__homeIcon__c009__serveList, set__homeIcon__c010__serveTypeList, set__homeIcon__c011__questionList, set__homeIcon__c012__newsCategoryList, set__homeIcon__c013__iconActivityList, set__homeIcon__c014__classificationList, set__homeIcon__c015__certList, set__homeIcon__c016__supplyTagList, set__homeIcon__c017__voteGroupList, set__homeIcon__c018__exhibitionList, set__homeIcon__c019__getInfoQueryList, set__homeIcon__c020__getKnowledgeRaceList, set__homeIcon__c021__getDeclarationList, set__homeIcon__c022__practitionerTypeList, set__homeIcon__c023__continueEducationList, set__homeIcon__c024__dailyAnswerList） → 结果：select 类链接类型直接拿到候选列表；search 类预设（activityPhotoLive、mms_project、examination）先 clearList 清空候选，随后在 preset.after 中立即调用 requestRemoteMethod()（空 keyword 也发一次请求），不等待用户输入；album 的 albumTit 分支同样在选中类型时立即 await requestRemoteMethod()。 （`src/views/set/homeIcon/homeIconFormSelect.js#L490-L507`, `src/views/set/homeIcon/homeIconFormSelect.js#L16-L484`, `src/views/set/homeIcon/homeIcon.vue#L854-L856`）

### 在链接类型下拉中远程搜索候选对象（`flow_remote_search_options`）
- **触发入口**：`选择 xxx（search 型链接类型的远端搜索下拉）` / `:remote-method="(query)=>{ requestRemoteMethod(query) }"`（`src/views/set/homeIcon/homeIcon.vue#L432-L439`）
- **前置条件**：该下拉仅在 formTypeObj.type === 'search' 时渲染（v-if="formTypeObj.type === 'search'"）；el-select 配置了 filterable remote reserve-keyword，用户输入关键字会触发远端请求；但首次候选加载并不依赖输入：选中 search 型类型时 activityPhotoLive / mms_project / examination 三个预设的 after 项会立即调用 requestRemoteMethod()（空 keyword 即发），album 的 albumTit 分支也在选中类型时立即 await requestRemoteMethod()
  1. 条件：无条件（每次输入都按 form.typeName 分支，未命中任何 case 时不发请求） → requestRemoteMethod(keyword = '') 按类型请求候选并写回 formSelectList：album / activityPhotoLive → getAlbumList({shId, page:1, limit:10, type:1, keyword})；article → getDistinctList({shId, page:1, limit:10, title:keyword, publishStatus:1})；companyShow → getCompantShowList({shId, page:1, size:10, keyword, state:2})；projectInvest → getCompantShowList({..., state:2, type:3})；mms_project → getDeclareByTitle({shId, title:keyword}) 并把 id 转成字符串；examination → examinationList({shId, page:1, size:10, publishStatus:1, type:1, ...(keyword ? {title: keyword} : {})})；continueEducation 分支转调 getContinueEducationList(keyword)。（`callId`: set__homeIcon__c002__getAlbumList, set__homeIcon__c003__getDistinctList, set__homeIcon__c004__getCompantShowList, set__homeIcon__c005__getCompantShowList, set__homeIcon__c006__getDeclareByTitle, set__homeIcon__c007__examinationList） → 结果：远程下拉候选随关键字刷新；examination 分支 errno !== 0 时清空候选，mms_project 分支把 data 数组逐项补 String(id)。 （`src/views/set/homeIcon/homeIcon.vue#L866-L921`, `src/views/set/homeIcon/homeIcon.vue#L432-L439`）

### 切换链接类型内的二级选项（相册方式/分支机构方式/证书类型/证书分类等）（`flow_switch_type_sub_option`）
- **触发入口**：`选相册分类 / 选图片相册、分支机构 / 分类、个人证书 / 单位证书 / 其他证书、证书分类、屏幕方向、进入权限` / `@change="changeFormSelectType"`（`src/views/set/homeIcon/homeIcon.vue#L155-L158`, `src/views/set/homeIcon/homeIcon.vue#L335-L345`）
- **前置条件**：仅在编辑弹窗内、且 form.typeName 已确定时这些二级选项才会渲染
  1. 条件：无条件 → changeFormSelectType() 直接转调 applyFormSelectByType(this)，按当前 typeName 重建 formTypeObj 的 select/search 形态并重新拉取对应分类：album 分类 → getTagList(3)、branchSection 分类 → getTagList(2)、spec → getTagList(5)、certCategoryQuery → getTagList(13)（均走 /admin/classification/getList），certQuery 的「其他证书」→ getCertList('certList')（/admin/cert/certList）；branchSection 选「分支机构」时改用本地 branchListMixin 组装分支选项，不发请求。（`callId`: set__homeIcon__c014__classificationList, set__homeIcon__c015__certList） → 结果：二级选项变化后下拉候选与必填标记同步更新，不适用的已选值被清空。 （`src/views/set/homeIcon/homeIcon.vue#L854-L856`, `src/views/set/homeIcon/homeIconFormSelect.js#L654-L663`, `src/views/set/homeIcon/homeIconFormSelect.js#L510-L652`）

### 编辑已有工具栏图标（回显表单与已选远端对象）（`flow_edit_icon`）
- **触发入口**：`编辑` / `@click="updata(scope)"`（`src/views/set/homeIcon/homeIcon.vue#L71`）
- **前置条件**：表格行需来自 iconList（位置或收纳盒维度下的工具栏项）
  1. 条件：无条件 → updata({row}) 先把 row 的同名字段逐键回填到 form，clearFormTypeObj() 后按 linkTypeList / mmsLinkTypeList 命中项把 item.obj 写进 formTypeObj，再用 row.otherSet 覆盖（orientation 缺省 'portrait'、powerType 缺省 'visitor'）；subjectId 场景补 activityPermission = 'none'。紧随其后那段「命中 jumpH5/utilBox/customLayout 时兜底 powerType = 'visitor'」的判断（L1271-L1273）实际永不执行：其条件读 this.formTypeObj.typeName，而 typeName 是链接类型配置项的外层字段、从不写入 formTypeObj，且 clearFormTypeObj() 已预置 powerType = 'visitor'。 → 结果：弹窗各字段按被编辑行回显，旧数据的缺省项被补齐。 （`src/views/set/homeIcon/homeIcon.vue#L1244-L1274`, `src/views/set/homeIcon/homeIcon.vue#L769-L789`）
  2. 条件：无条件 → await this.changeFormSelectType() 依据回显后的 typeName 重新准备二级下拉与附加字段（复杂类型会再次走 applySpecialFormSelect，含 /admin/classification/getList 等分类加载）。 → 结果：下拉候选与所选值匹配，避免回显时出现空选项。 （`src/views/set/homeIcon/homeIcon.vue#L1275`, `src/views/set/homeIcon/homeIconFormSelect.js#L654-L663`）
  3. 条件：仅在 formTypeObj.albumId 非空时 → await getAlbumItem() 以 this.formTypeObj.albumId 请求 /admin/album/{id}/detail，取 data.photoList[0] 作为 formVideoItem 并把 data.album.title 写入其 title，用于「选择视频」项的缩略图回显。（`callId`: set__homeIcon__c028__getAlbumDetail） → 结果：视频类链接类型回显已选视频的封面与标题；errno !== 0 时 $message.warning(errmsg) 后返回。 （`src/views/set/homeIcon/homeIcon.vue#L1288`, `src/views/set/homeIcon/homeIcon.vue#L1300-L1309`）
  4. 条件：仅在 formTypeObj.type === 'search' 且 formTypeObj.val 非空时 → await getFormSelectList() 按 form.typeName 拉取已选对象并压成 [{id, title}]：album / activityPhotoLive（album === 'albumTit'）→ getAlbumDetail、article → getNewDetail、companyShow / projectInvest → getCompantShowDetail、mms_project → getDeclarationDetail、continueEducation → continueEducationDetail、examination → examinationDetail。（`callId`: set__homeIcon__c029__getAlbumDetail, set__homeIcon__c030__getNewDetail, set__homeIcon__c031__getCompantShowDetail, set__homeIcon__c032__getDeclarationDetail, set__homeIcon__c033__continueEducationDetail, set__homeIcon__c034__examinationDetail） → 结果：远端搜索型下拉回显「已选对象」而非空白；但各分支处理并不一致——article 与 companyShow/projectInvest 不判断 data.id，会无条件写入 {id: 'undefined', title} 的伪选项；album 的 albumTit 子分支、activityPhotoLive 命中分支与 mms_project、continueEducation、examination 在 data.id 缺失时提前 return，但不重置 formSelectList，因此保留既有候选。 （`src/views/set/homeIcon/homeIcon.vue#L1290`, `src/views/set/homeIcon/homeIcon.vue#L1312-L1360`）
  5. 条件：仅在 this.form.typeName === 'customLayout' 时 → await fullTask.getHtmlStr(this.formTypeObj.val, this.form.id) 把富文本内容读回 customLayoutDrawer.content；随后 normalizeMemberDirectoryMemberType() 校正会员类型并置 vis = true 打开「编辑」弹窗，弹窗内仅有 iconClass 时用 home-icon-font 渲染图标。 → 结果：自定义布局类型回显富文本内容，其余类型直接打开编辑弹窗并渲染图标字体预览。 （`src/views/set/homeIcon/homeIcon.vue#L1292-L1298`, `src/views/set/homeIcon/homeIcon.vue#L97-L99`）

### 上传工具栏图片并经裁剪或直接使用（`flow_upload_and_crop_image`）
- **触发入口**：`上传图片` / `:before-upload="beforeUploadMixin" :http-request="httpRequestCos" :on-success="uploadSuccess"`（`src/views/set/homeIcon/homeIcon.vue#L103-L108`）
- **前置条件**：el-upload 的 :accept="acceptImgMixin" 限定 image/gif,image/jpeg,image/png,image/jpg,image/bmp，beforeUploadMixin 先做上传前校验；仅在弹窗内「图片:」表单项中可用（该表单项带 class="required"）
  1. 条件：无条件 → httpRequestCos({file, onSuccess}) 调用 cosUploadFileObj({filePath: file, typeName: 'wx', type: 'icon', tmp: this.storageObj.id && this.storageObj.showType === 2}) 直传 COS，成功后把结果交给 onSuccess。 → 结果：图片文件经 COS 上传返回可访问地址（平铺收纳盒传 tmp 标记，走 9:5 尺寸）。 （`src/views/set/homeIcon/homeIcon.vue#L1498-L1507`, `src/views/set/homeIcon/homeIcon.vue#L520`）
  2. 条件：仅在 file.raw.type 不含 'gif' 时 → uploadSuccess(res, file) 把 cropperObj 置为 {img: res, vis: true}，挂载 cropper-pic 裁剪组件（比例按 hasFlatStorageBox 取 [9,5] 或 [1,1]，type 为 {large:'wx', small:'icon'}）；gif 文件则跳过后直接写入 form.imageUrl 并把 iconType 置 1、iconClass 置空。 → 结果：普通图片进入裁剪流程，gif 图片直接生效为工具栏图片。 （`src/views/set/homeIcon/homeIcon.vue#L1509-L1521`, `src/views/set/homeIcon/homeIcon.vue#L503-L504`）
  3. 条件：仅在 cropper-pic 触发 optSnapshot 事件时 → optSnapshot(res) 把裁剪结果写回 form.imageUrl，并把 form.iconType 置 1、form.iconClass 置空。 → 结果：裁剪后的图片成为该工具栏项的图片，图片与图标字体两种展示方式互斥。 （`src/views/set/homeIcon/homeIcon.vue#L1523-L1527`, `src/views/set/homeIcon/homeIcon.vue#L94-L101`）

### 用内置图标库选择图标字体替代图片（`flow_pick_builtin_icon`）
- **触发入口**：`选择图标` / `@click="reset"`（`src/views/set/homeIcon/homeIcon.vue#L110`）
- **前置条件**：按钮可见条件为 v-if="!hasFlatStorageBox"，即当前未选中 showType === 2 的平铺收纳盒且 location !== 5；平铺收纳盒与自定义模块工具栏使用 9:5 图片，不提供图标字体入口
  1. 条件：无条件 → reset() 把 choseIconVis 置 true，打开 icon-selector 图标选择器（:type-name="form.typeName" 传入当前链接类型）。 → 结果：弹出图标选择器，可按当前链接类型浏览可用图标。 （`src/views/set/homeIcon/homeIcon.vue#L487`, `src/views/set/homeIcon/homeIcon.vue#L1384-L1386`）
  2. 条件：仅在 icon-selector 触发 select 事件时 → handleIconSelected(data)：data.type === 'image' 时写入 form.imageUrl 并清空 form.iconClass，同时记录 data.iconType；否则写入 form.iconClass、form.iconType 并清空 form.imageUrl，弹窗预览改用 home-icon-font 渲染。 → 结果：工具栏项的图标来源在「图片」与「图标字体」间切换，两者互斥存储。 （`src/views/set/homeIcon/homeIcon.vue#L1372-L1382`, `src/views/set/homeIcon/homeIcon.vue#L97-L99`）

### 配置自定义布局页面的富文本内容（`flow_custom_layout_richtext`）
- **触发入口**：`设置（自定义布局页面设置）` / `@click="handleCustomLayoutClick"`（`src/views/set/homeIcon/homeIcon.vue#L393-L398`）
- **前置条件**：仅在 form.typeName === 'customLayout' 时该行渲染；抽屉方向 rtl、:wrapperClosable="false"，只能通过按钮关闭
  1. 条件：无条件 → handleCustomLayoutClick() 把 customLayoutDrawer.content 复制到 tempContent，并置 vis = true 打开「自定义布局页面设置」抽屉；抽屉内 v-if="customLayoutDrawer.vis" 时挂载 135Editor（v-model 绑定 tempContent，:config="ueditor135Config"）。 → 结果：弹窗式富文本编辑器打开，编辑过程只改临时内容不回写正式内容。 （`src/views/set/homeIcon/homeIcon.vue#L506-L515`, `src/views/set/homeIcon/homeIcon.vue#L1582-L1586`）
  2. 条件：仅在点击「确定」时 → handleCustomLayoutSave() 把 tempContent 复制回 customLayoutDrawer.content 并关闭抽屉。 → 结果：富文本内容暂存到页面状态，等点击「保 存」时再由 fullTask.setCosUrl 上传为 COS 地址。 （`src/views/set/homeIcon/homeIcon.vue#L513`, `src/views/set/homeIcon/homeIcon.vue#L1589-L1593`）
  3. 条件：仅在点击「取消」时 → handleCustomLayoutCancel() 直接置 customLayoutDrawer.vis = false，丢弃 tempContent。 → 结果：本次编辑不生效，正式内容保持抽屉打开前的值。 （`src/views/set/homeIcon/homeIcon.vue#L512`, `src/views/set/homeIcon/homeIcon.vue#L1596-L1599`）

### 保存或「保存并上线」工具栏图标（`flow_save_icon`）
- **触发入口**：`保 存 / 保存并上线` / `@click="save(false)" / @click="save(true)"`（`src/views/set/homeIcon/homeIcon.vue#L452-L453`）
- **前置条件**：「保存并上线」仅在 !form.online 时渲染；图片（imageUrl 或 iconClass 二者其一）必填；标题在 this.location !== 5 时必填，链接类型必选
  1. 条件：无条件 → save(online) 依次做前置校验：!imageUrl && !iconClass → warning「请上传图片！」；!location → warning「请选择工具栏位置！」；!iconName && this.location !== 5 → warning「请输入标题！」；!typeName → warning「请选择链接类型！」，任一不通过即 return（不发请求）。 → 结果：必填项缺失时仅弹提示，弹窗保持打开、不产生后端写入。 （`src/views/set/homeIcon/homeIcon.vue#L1414-L1421`）
  2. 条件：无条件（校验通过后） → 组装 params = {...form, shId: this.$getShId(), online: online || this.form.online || false}，subjectId 非空时追加 subjectId，storageListValue 非空时用收纳盒 id 覆盖 params.location；随后 await getOtherParams()：customLayout 且 content 非空时先 fullTask.setCosUrl(content, form.id) 上传富文本（失败则 $message.error 并返回 {no:1}），其余交给 buildOtherParams 生成 pagePath / otherSet，并对其返回的 message 发 warning。 → 结果：生成完整提交载荷；若 otherParams.no !== 0（校验失败或上传失败）则保存中止、弹窗不关闭。 （`src/views/set/homeIcon/homeIcon.vue#L1389-L1412`, `src/views/set/homeIcon/homeIcon.vue#L1423-L1434`）
  3. 条件：依据 form.id 是否存在二选一 → form.id 非空 → await updateWxHomeIcon(JSON.stringify(params))；form.id 为空 → 先 delete params.id，再 await createWxHomeIcon(JSON.stringify(params))。（`callId`: set__homeIcon__c035__updateWxHomeIcon, set__homeIcon__c036__createWxHomeIcon） → 结果：编辑走更新接口、新增走创建接口，二者都提交字符串化的完整 params。 （`src/views/set/homeIcon/homeIcon.vue#L1436-L1443`）
  4. 条件：无条件（请求返回后） → 按 res.errno === 0 选 $message.success 或 $message.warning 输出 res.errmsg；成功后 getList() 刷新列表、vis = false 关闭弹窗，且当 params.typeName === 'utilBox' 时再调 getStorageList() 刷新收纳盒选项。（`callId`: set__homeIcon__c027__getWxHomeIconList, set__homeIcon__c025__storageList） → 结果：列表与（收纳盒类型的）收纳盒下拉同步刷新；errno !== 0 时仅提示且不刷新、不关闭弹窗。 （`src/views/set/homeIcon/homeIcon.vue#L1444-L1451`）

### 上线或下线某个工具栏图标（`flow_toggle_online`）
- **触发入口**：`上线 / 下线（按 scope.row.online 动态文案）` / `@click="online(scope)"`（`src/views/set/homeIcon/homeIcon.vue#L72-L75`）
- **前置条件**：该行来自 iconList；文案由 scope.row.online ? '下线' : '上线' 决定
  1. 条件：无条件 → await this.$confirm(`您确定要将该工具栏${row.online ? '下线' : '上线'}吗？`, '提示', {type: 'warning'})，取消则 $confirm reject、后续不执行。 → 结果：弹出二次确认，避免误切上线状态。 （`src/views/set/homeIcon/homeIcon.vue#L1459-L1461`）
  2. 条件：仅在用户确认后 → 以 params = {id: row.id, online: !row.online} 调用 updateWxHomeIcon(JSON.stringify(params))——上/下线复用同一更新接口，只改 online 字段。（`callId`: set__homeIcon__c037__updateWxHomeIcon） → 结果：该工具栏项的线上状态被翻转。 （`src/views/set/homeIcon/homeIcon.vue#L1462-L1464`）
  3. 条件：仅在 res.errno === 0 时 → 调用 getList() 重新请求 /admin/homeIcon/list 刷新表格，使状态列与顶部「上线数/总数」统计同步。（`callId`: set__homeIcon__c027__getWxHomeIconList） → 结果：列表状态立即更新；errno !== 0 时只给出 warning，不刷新。 （`src/views/set/homeIcon/homeIcon.vue#L1465-L1466`）

### 删除某个工具栏图标（`flow_delete_icon`）
- **触发入口**：`删除` / `@click="del(scope)"`（`src/views/set/homeIcon/homeIcon.vue#L76`）
- **前置条件**：row.id 为空时方法直接 return，不弹确认框
  1. 条件：仅在 row.id 非空时 → await this.$confirm('您确定要删除此工具栏吗？删除后关联数据会丢失且不可恢复，请谨慎操作！', '提示', {type: 'warning'})。 → 结果：以不可恢复文案做二次确认；取消则什么都不发生。 （`src/views/set/homeIcon/homeIcon.vue#L1470-L1471`）
  2. 条件：仅在用户确认后 → 调用 deleteWxHomeIcon({id: row.id}) 请求 /admin/homeIcon/delete。（`callId`: set__homeIcon__c038__deleteWxHomeIcon） → 结果：后端删除该工具栏项（含其关联数据）。 （`src/views/set/homeIcon/homeIcon.vue#L1473`）
  3. 条件：仅在 res.errno === 0 时 → 调用 getList() 刷新列表；若被删行的 typeName === 'utilBox' 再调用 getStorageList() 刷新收纳盒选项。（`callId`: set__homeIcon__c027__getWxHomeIconList, set__homeIcon__c025__storageList） → 结果：列表与收纳盒下拉同步移除已删项；失败时只提示 warning。 （`src/views/set/homeIcon/homeIcon.vue#L1475-L1480`）

### 进入某个收纳盒查看/维护其内部图标（`flow_configure_storage_box`）
- **触发入口**：`配置收纳盒` / `@click="configureStorageBox(scope)"`（`src/views/set/homeIcon/homeIcon.vue#L77-L78`）
- **前置条件**：仅 scope.row.typeName === 'utilBox' 的行渲染该按钮
  1. 条件：无条件 → configureStorageBox(scope) 把 storageListValue 置为该行的 id；若 storageListOptions 中不存在该盒，则补入 {id, iconName, showType}，保证顶部下拉能显示它。 → 结果：顶部收纳盒下拉切换到被点击的盒子，且该盒在选项中可见。 （`src/views/set/homeIcon/homeIcon.vue#L1483-L1493`）
  2. 条件：无条件（紧接执行） → 调用 changeStorageValue(row.id)：触发 getList() 以收纳盒 id 作为 location 维度请求 /admin/homeIcon/list，并回填 storageListIconName。（`callId`: set__homeIcon__c027__getWxHomeIconList） → 结果：表格切换为该收纳盒内部的图标列表，顶部出现「关联栏目」按钮（storageListValue 非空）。 （`src/views/set/homeIcon/homeIcon.vue#L1495`, `src/views/set/homeIcon/homeIcon.vue#L1154-L1159`）

### 把收纳盒关联到某个栏目（`flow_relate_columns`）
- **触发入口**：`关联栏目` / `@click="relateColumns()"`（`src/views/set/homeIcon/homeIcon.vue#L36`）
- **前置条件**：按钮可见条件 v-if="!!storageListValue"：必须先在顶部选中（或点击「配置收纳盒」进入）某个收纳盒
  1. 条件：无条件 → relateColumns() 先调 getCategoryList() 以 {shId, noSingleArticle: false} 请求 /admin/infoApp/category/categoryList 填充 newsCateList（栏目树），再调 getBoxBindingCategorySn({shId, boxId: this.storageListValue}) 请求 /admin/homeIcon/getBindingCategorySn 取已绑定的 categorySn。（`callId`: set__homeIcon__c041__newsCategoryList, set__homeIcon__c039__getBoxBindingCategorySn） → 结果：栏目树与已绑定栏目就绪；getBoxBindingCategorySn 返回 errno !== 0 时 $message.warning(errmsg)。 （`src/views/set/homeIcon/homeIcon.vue#L1529-L1539`, `src/views/set/homeIcon/homeIcon.vue#L1554-L1563`）
  2. 条件：无条件（与第 1 步的异步回调竞争） → 函数体在发起请求后同步执行 this.boxCategorySnId = 13 与 this.relateColumnsVis = true，因此「收纳盒栏目」弹窗立即以 categorySn = 13（动态栏目）为初值打开，getBoxBindingCategorySn 回调返回后再用 res.data 覆盖 boxCategorySnId。 → 结果：弹窗无等待即打开，最终显示的绑定栏目以后端返回值为准；接口失败时保留 13。 （`src/views/set/homeIcon/homeIcon.vue#L1537-L1538`, `src/views/set/homeIcon/homeIcon.vue#L489-L501`）
  3. 条件：仅在弹窗内点「确 定」时 → handle_relateColumns() 以 {shId, categorySn: this.boxCategorySnId ? this.boxCategorySnId : 0, boxId: this.storageListValue} 调用 updateBoxBindingCategorySn 请求 /admin/homeIcon/bindingCategorySn，成功后 $message.success 并置 relateColumnsVis = false、getList() 刷新列表。（`callId`: set__homeIcon__c040__updateBoxBindingCategorySn, set__homeIcon__c027__getWxHomeIconList） → 结果：收纳盒与栏目的绑定关系被写入；清空栏目时以 categorySn = 0 提交（表示不绑定）。 （`src/views/set/homeIcon/homeIcon.vue#L498`, `src/views/set/homeIcon/homeIcon.vue#L1541-L1553`）

### 为 video 类型选择相册视频（`flow_select_video`）
- **触发入口**：`选择视频` / `@click="getAlbumImgList"`（`src/views/set/homeIcon/homeIcon.vue#L252-L260`）
- **前置条件**：仅在 form.typeName === 'video' 时该表单项渲染（且 formTypeObj.albumId 非空时左侧出现已选视频缩略图）
  1. 条件：无条件 → getAlbumImgList() 以 {page: this.video.page, size: this.video.size, type: 2, shId: this.$getShId(), filter: 1} 请求 /admin/album/all，把 res.list 写入 allVideoList、res.total * 1 写入 video.total；errno !== 0 时 $message.warning 后返回。（`callId`: set__homeIcon__c026__getAlbumImgList） → 结果：视频候选列表与总数就绪（每页 10 条）。 （`src/views/set/homeIcon/homeIcon.vue#L1170-L1183`）
  2. 条件：仅在 allVideoList 长度为 0 时 → await this.$confirm('相册中暂无视频！', '提示', {type: 'warning', confirmButtonText: '去添加'})，用户确认后 await this.$router.push({path: '/new/ChamberAlbum'}) 跳转到相册管理页；用户取消则 $confirm reject 进入 catch，仅 console.error。 → 结果：空相册时引导去相册页添加视频，「选择视频」弹窗不会打开。 （`src/views/set/homeIcon/homeIcon.vue#L1184-L1189`, `src/views/set/homeIcon/homeIcon.vue#L1193-L1195`）
  3. 条件：仅在 allVideoList 非空时 → 置 videoVis = true 打开「选择视频」弹窗；分页组件只绑 :current-page="video.page"（data 初值 1）与 @current-change="getAlbumImgList"，既未把新页码传给方法、源码中也没有任何地方更新 video.page / video.size（没有 @size-change），因此点分页/改每页都只会按 page=1、size=10 重复请求，实际不能翻页；点击某个缩略图 previewVideo(item, 1) 把 changeType 置 1、item.url 取 item.photo、videoItem 置为该条并在 url 非空时打开预览弹窗。（`callId`: set__homeIcon__c026__getAlbumImgList） → 结果：以缩略图网格选择视频，并可先预览播放。 （`src/views/set/homeIcon/homeIcon.vue#L458-L474`, `src/views/set/homeIcon/homeIcon.vue#L1198-L1203`）
  4. 条件：仅在预览弹窗 changeType 为真且点「确 定」时 → addVideo() 把 this.videoItem.albumId 写入 formTypeObj.albumId、videoItem 写入 formVideoItem，并关闭 videoPreVis 与 videoVis。 → 结果：所选视频回填到表单，后续保存时由 buildOtherParams 拼成 package-album/pages/albumDetail/albumDetail?id=<albumId>。 （`src/views/set/homeIcon/homeIcon.vue#L482`, `src/views/set/homeIcon/homeIcon.vue#L1205-L1210`）

### 跳转到小程序盒子配置页（`flow_go_mina_box`）
- **触发入口**：`去编辑` / `@click="goMinaBoxList(scope.row)"`（`src/views/set/homeIcon/homeIcon.vue#L80`）
- **前置条件**：仅 scope.row.typeName === 'minaBox' 的行渲染该按钮；row.id 为空时方法直接 return，不跳转
  1. 条件：仅在 row.id 非空时 → goMinaBoxList(row) 执行 this.$router.push({path: '/set/minaBox', query: {id: row.id}})，把盒子 id 作为 query 传给盒子配置页。 → 结果：离开本页进入「盒子配置」页维护该小程序盒子的内容。 （`src/views/set/homeIcon/homeIcon.vue#L1162-L1168`, `src/router/index.js#L3729-L3736`）

### 拖拽调整工具栏项顺序（`flow_drag_sort`）
- **触发入口**：`表格首列拖拽手柄（DraggedSvg）` / `mounted → initializeSortable → initDraggableUtil`（`src/views/set/homeIcon/homeIcon.vue#L44-L46`, `src/views/set/homeIcon/homeIcon.vue#L744-L755`）
- **前置条件**：表格 row-key="id"、:data="iconList"，首列模板只有 <DraggedSvg/>
  1. 条件：无条件 → mounted 时 initDraggableUtil({context: this, listName: 'iconList', apiMethod: updateHomeIconSort}) 把 iconList 绑定为可拖拽列表，拖拽手柄由 DraggedSvg 渲染。 → 结果：表格行可按住手柄拖动换位。 （`src/views/set/homeIcon/homeIcon.vue#L744-L755`, `src/views/set/homeIcon/homeIcon.vue#L44-L46`）
  2. 条件：仅在拖拽结束（顺序变化）时 → initDraggableUtil 在拖拽结束且 oldIndex !== newIndex 时以 apiMethod = updateHomeIconSort 提交单项移动参数 {shId, id: 被拖动项.id, sortOrder: 目标项.sortOrder}（该函数内部执行 http.post('/homeIcon/move', params)，经全局 baseURL 落到 /admin/homeIcon/move）；成功后回调默认的 context.getList 刷新列表，errno !== 0 时 warning 并按原数组重渲染回滚；首屏与未拖拽时不发该请求。 → 结果：新顺序落库，重新进入页面后按后端返回顺序展示。 （`src/views/set/homeIcon/homeIcon.vue#L546-L547`, `src/views/set/homeIcon/homeIcon.vue#L749-L754`, `src/api/sortOrder.js#L43-L45`）

### 从收纳盒视图或本页返回上级（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/set/homeIcon/homeIcon.vue#L38`）
- **前置条件**：无按钮可见条件；行为按 storageListValue 是否为空分两支
  1. 条件：仅在 storageListValue 非空（当前处于某个收纳盒内部）时 → returnBack() 把 storageListValue 置空并调用 getList()，直接 return——只回到位置维度的工具栏列表，不离开页面。（`callId`: set__homeIcon__c027__getWxHomeIconList） → 结果：退出收纳盒视图回到当前位置列表，顶部「关联栏目」按钮随之消失。 （`src/views/set/homeIcon/homeIcon.vue#L1602-L1608`）
  2. 条件：仅在 storageListValue 为空时 → 依次执行 this.$closeTagView() 关闭当前页签与 this.$router.go(-1) 回退到上一页；$closeTagView 由 src/common/index.js 导出的 closeTagView 实现（从 Vuex tagsView 中移除当前页签）并在 src/main.js 中挂到 Vue.prototype，src/common/mixin.js 只是在自身的 returnBack 里调用它、并未定义该方法。 → 结果：关闭「首页工具栏」页签并返回进入本页之前的页面（回退/上一页语义）。 （`src/views/set/homeIcon/homeIcon.vue#L1609-L1610`, `src/common/index.js#L249-L250`, `src/main.js#L55`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `set__homeIcon__c001__getTagGroupList` | loadMemberDirectoryTagGroupOptions | `GET /admin/tag/groupList` | `27d8d26078a403b8fce0c37488d0581ee3acbe1df9017b69fbd41ebb97d09bc4` | if (this.form.typeName !== 'memberDirectory' \|\| this.memberDirectoryTagGroupOptions.length) return; | `src/views/set/homeIcon/homeIcon.vue#L843` |
| `set__homeIcon__c002__getAlbumList` | requestRemoteMethod | `GET /admin/album/list` | `29eac5040cdb7d2b5f576c8d59b178dcf74033ba08aa0cf4c69f244c8e249181` | - | `src/views/set/homeIcon/homeIcon.vue#L872` |
| `set__homeIcon__c003__getDistinctList` | requestRemoteMethod | `GET /admin/infoApp/article/getDistinctList` | `d6410cee7076e153a9237b6abc277ab8d98f29a982df2b87e642a148bab02c19` | - | `src/views/set/homeIcon/homeIcon.vue#L877` |
| `set__homeIcon__c004__getCompantShowList` | requestRemoteMethod | `GET /admin/companyShow/list` | `71e6d1cb125685e6c7d3ecd900511dee8737f5db46e309d3d9bffaf6366a4ac9` | - | `src/views/set/homeIcon/homeIcon.vue#L882` |
| `set__homeIcon__c005__getCompantShowList` | requestRemoteMethod | `GET /admin/companyShow/list` | `71e6d1cb125685e6c7d3ecd900511dee8737f5db46e309d3d9bffaf6366a4ac9` | - | `src/views/set/homeIcon/homeIcon.vue#L887` |
| `set__homeIcon__c006__getDeclareByTitle` | requestRemoteMethod | `GET /admin/declaration/getDeclareByTitle` | `c87fc84b333f23970d49d3ca6a082353771015df44c7e17108384c3599c6fe25` | - | `src/views/set/homeIcon/homeIcon.vue#L892` |
| `set__homeIcon__c007__examinationList` | requestRemoteMethod | `GET /admin/examination/list` | `f3cfea41672fa2e6db1014b904d87d84e63b1bb0dc339337de380d47b734efb4` | - | `src/views/set/homeIcon/homeIcon.vue#L901-L908` |
| `set__homeIcon__c008__certAuditList` | getCertProcessList | `GET /admin/certAudit/list` | `5728804a7ccfaad8b1f6be0e5f04ce26eebe843068d8f2517291ac8e9e721148` | if (this.selectOptionMap?.[key]?.length) return this.selectOptionMap?.[key]; | `src/views/set/homeIcon/homeIcon.vue#L927` |
| `set__homeIcon__c009__serveList` | getServeList | `GET /admin/member/service/list` | `a5c2af4a4c7ce105a1065ddd802fe9dff8ef9b991a1d7a4aee3bba73e30055a2` | if (this.selectOptionMap?.[`serverList`]?.length) return this.selectOptionMap?.[`serverList`]; | `src/views/set/homeIcon/homeIcon.vue#L938` |
| `set__homeIcon__c010__serveTypeList` | getServerSortList | `GET /admin/member/service/type/list` | `d6a42d619345a3b538302646c7828c7bb5c2a43b0c8a97f4a731eac78ac75851` | if (this.selectOptionMap?.[`server`]?.length) return this.selectOptionMap?.[`server`]; | `src/views/set/homeIcon/homeIcon.vue#L946` |
| `set__homeIcon__c011__questionList` | getQuestionList | `GET /admin/questionnaire/questionnaireList` | `382f333a5b3255a52f0bb4ab91334dcdb5c85ad2cbfdf8769318d72dd76b22af` | if (this.selectOptionMap?.[`quest-${type}`]?.length) return this.selectOptionMap?.[`quest-${type}`]; | `src/views/set/homeIcon/homeIcon.vue#L955-L961` |
| `set__homeIcon__c012__newsCategoryList` | getCategoryOptions | `GET /admin/infoApp/category/categoryList` | `ccf783395dc51fb1808de0d85041086b85fe6b8c15f8f66695d149002b4ee1a4` | if (this.selectOptionMap?.[type]?.length) return this.selectOptionMap?.[type]; | `src/views/set/homeIcon/homeIcon.vue#L975` |
| `set__homeIcon__c013__iconActivityList` | getActivityList | `GET /admin/homeIcon/activityList` | `8ab5263c2ee0fdddbc57463fdecff17331e05add59ce6c1661a0097b498493ec` | if (this.selectOptionMap?.activityList?.length) return this.selectOptionMap?.activityList; | `src/views/set/homeIcon/homeIcon.vue#L993` |
| `set__homeIcon__c014__classificationList` | getTagList | `GET /admin/classification/getList` | `965f01305ce57eca1eed12ea263c3adaeace41e3e5ee142ae1e3a17804b2c62b` | if (this.selectOptionMap?.[`tagType-${tagType}`]?.length) return this.selectOptionMap?.[`tagType-${tagType}`]; | `src/views/set/homeIcon/homeIcon.vue#L1001-L1004` |
| `set__homeIcon__c015__certList` | getCertList | `GET /admin/cert/certList` | `f8f4da8f6e2fde8c3b733f17e74c857015b5ead2af55d0b737dc456b5b2b4cb5` | if (this.selectOptionMap?.[type]?.length) return this.selectOptionMap?.[type]; | `src/views/set/homeIcon/homeIcon.vue#L1014` |
| `set__homeIcon__c016__supplyTagList` | getSupplyTagList | `GET /admin/supplyTag/list` | `4554d3182512a3d534beb133c9aba27737c3b4ff117b57b5227ea10be5bf8132` | if (this.selectOptionMap?.supplyTagList?.length) return this.selectOptionMap?.supplyTagList; | `src/views/set/homeIcon/homeIcon.vue#L1024` |
| `set__homeIcon__c017__voteGroupList` | getVoteList | `GET /admin/vote/groupList` | `6f39deebfd2a69242356b2afae4e28bceb4fa6568ad359986664dfcc09de332d` | if (this.selectOptionMap?.voteList?.length) return this.selectOptionMap?.voteList; | `src/views/set/homeIcon/homeIcon.vue#L1033` |
| `set__homeIcon__c018__exhibitionList` | getExhibitionList | `GET /admin/exhibition/list` | `b983973e8f605db9ec1f36c49ba74704355ae76d87775db916c69fa5a6b73ec7` | if (this.selectOptionMap?.exhibitionList?.length) return this.selectOptionMap?.exhibitionList; | `src/views/set/homeIcon/homeIcon.vue#L1041` |
| `set__homeIcon__c019__getInfoQueryList` | getInfoQueryList | `GET /admin/infoApp/infoQuery/list` | `0aee7cef007b0e252191a323eb5a64972efb874b95caa7443573b5252ce048e3` | if (this.selectOptionMap?.infoQueryList?.length) return this.selectOptionMap?.infoQueryList; | `src/views/set/homeIcon/homeIcon.vue#L1049` |
| `set__homeIcon__c020__getKnowledgeRaceList` | getRaceList | `GET /admin/knowledgeRace/getKnowledgeRaceList` | `1fdef716afe9035847ec77c620796e6a077f9291acf02afa137715ea1492a483` | if (this.selectOptionMap?.raceList?.length) return this.selectOptionMap?.raceList; | `src/views/set/homeIcon/homeIcon.vue#L1058` |
| `set__homeIcon__c021__getDeclarationList` | getDeclarationList | `GET /admin/declaration/list` | `7dcdab9c17264ee09ca7bb15cb8961b9fd81afa8f9444d70d7da6a5d9b6b6b28` | if (this.selectOptionMap?.declarationList?.length) return this.selectOptionMap?.declarationList; | `src/views/set/homeIcon/homeIcon.vue#L1066` |
| `set__homeIcon__c022__practitionerTypeList` | getPractitionerList | `GET /admin/practitionerType/typeList` | `8218eb4b2af1f66d47e2fe8afbc53aebfae55487a8cd164c4e2d577693595244` | if (this.selectOptionMap?.[cacheKey]?.length) return this.selectOptionMap[cacheKey]; | `src/views/set/homeIcon/homeIcon.vue#L1076` |
| `set__homeIcon__c023__continueEducationList` | getContinueEducationList | `GET /admin/continueEducation/list` | `58b36a8c764c080c8b81fab9a8e151db3303e79b45fb4303af73ae75dfde1a23` | - | `src/views/set/homeIcon/homeIcon.vue#L1087` |
| `set__homeIcon__c024__dailyAnswerList` | getDailyQuestionList | `GET /admin/dailyAnswer/list` | `db9743f45b926347a800a49b5bda6851b9e2e4758b126f570efb9f50232d9db3` | if (this.selectOptionMap?.dailyAnswerList?.length) return this.selectOptionMap?.dailyAnswerList; | `src/views/set/homeIcon/homeIcon.vue#L1094` |
| `set__homeIcon__c025__storageList` | getStorageList | `GET /admin/homeIcon/storageList` | `4821abc5ad2aa808a4c99d2320b920b726bab373a65fce636c690d66d1f73b40` | - | `src/views/set/homeIcon/homeIcon.vue#L1101-L1105` |
| `set__homeIcon__c026__getAlbumImgList` | 选择视频 | `GET /admin/album/all` | `8c60306f304bc0b038b7f215055706877f3eb80bc36014fb8a26ec563c16769c` | - | `src/views/set/homeIcon/homeIcon.vue#L1173-L1179` |
| `set__homeIcon__c027__getWxHomeIconList` | 初始化/加载 | `GET /admin/homeIcon/list` | `c2fbe3f3c38ae131e0278c62a034ad346b2c17492b77603af5024b39725a5a55` | - | `src/views/set/homeIcon/homeIcon.vue#L1237` |
| `set__homeIcon__c028__getAlbumDetail` | getAlbumItem | `GET /admin/album/{*}/detail` | `5bf35f99f3d48f145d040d238e9f91a485a499363e5e43ae155690a6a9b43274` | - | `src/views/set/homeIcon/homeIcon.vue#L1302` |
| `set__homeIcon__c029__getAlbumDetail` | getFormSelectList | `GET /admin/album/{*}/detail` | `5bf35f99f3d48f145d040d238e9f91a485a499363e5e43ae155690a6a9b43274` | if (!this.formTypeObj.val) return; ; if (this.form.typeName === 'activityPhotoLive' \|\| this.formTypeObj.album === 'albumTit') | `src/views/set/homeIcon/homeIcon.vue#L1321` |
| `set__homeIcon__c030__getNewDetail` | getFormSelectList | `GET /admin/infoApp/article/{*}/detail` | `9c3393b11c449d415eecf5403c88a90775444103f0492680fc99141dc23d96c1` | if (!this.formTypeObj.val) return; | `src/views/set/homeIcon/homeIcon.vue#L1328` |
| `set__homeIcon__c031__getCompantShowDetail` | getFormSelectList | `GET /admin/companyShow/detail` | `985c0210f8bd1e0e742c182c503494952609523a8b578351f05d21172fdef791` | if (!this.formTypeObj.val) return; | `src/views/set/homeIcon/homeIcon.vue#L1334` |
| `set__homeIcon__c032__getDeclarationDetail` | getFormSelectList | `GET /admin/declaration/detail` | `c66bc9c8e6b0c75895319fb94cb842d7f65d7c742d515160b7439bd88ef37411` | if (!this.formTypeObj.val) return; | `src/views/set/homeIcon/homeIcon.vue#L1339` |
| `set__homeIcon__c033__continueEducationDetail` | getFormSelectList | `GET /admin/continueEducation/detail` | `d595aa27402503ea9c4f0359e7827bf4894f4f597fe2590bd89194b95428eb8d` | if (!this.formTypeObj.val) return; | `src/views/set/homeIcon/homeIcon.vue#L1346` |
| `set__homeIcon__c034__examinationDetail` | getFormSelectList | `GET /admin/examination/detail` | `34eeeeb6268cece3d8d0de05858a17960f461c1b7e9b30c1fc170834c2283d0b` | if (!this.formTypeObj.val) return; | `src/views/set/homeIcon/homeIcon.vue#L1353` |
| `set__homeIcon__c035__updateWxHomeIcon` | 保存并上线 | `POST /admin/homeIcon/update` | `7bd43cc7b782c0c263de9f1e949120dad69fb6c6f9def9654b6c941e55ec5555` | if (this.form.id) | `src/views/set/homeIcon/homeIcon.vue#L1439` |
| `set__homeIcon__c036__createWxHomeIcon` | 保存并上线 | `POST /admin/homeIcon/create` | `dd53cecdd9011ecc26b2eb769268c282822c3541e3ee289972b510c8f0450851` | else of if (this.form.id) | `src/views/set/homeIcon/homeIcon.vue#L1442` |
| `set__homeIcon__c037__updateWxHomeIcon` | {{ scope.row.online ? '下线' : '上线' }} | `POST /admin/homeIcon/update` | `7bd43cc7b782c0c263de9f1e949120dad69fb6c6f9def9654b6c941e55ec5555` | - | `src/views/set/homeIcon/homeIcon.vue#L1464` |
| `set__homeIcon__c038__deleteWxHomeIcon` | 删除 | `POST /admin/homeIcon/delete` | `71710d1b66945e591bab385cc70e760dec7228656f930c509a07eceb3974410b` | if (!row.id) return; | `src/views/set/homeIcon/homeIcon.vue#L1473` |
| `set__homeIcon__c039__getBoxBindingCategorySn` | 关联栏目 | `GET /admin/homeIcon/getBindingCategorySn` | `a80d072f65d7594d5843ae7d4c84b3afb82d163000306716bbcc7daba8104020` | - | `src/views/set/homeIcon/homeIcon.vue#L1532` |
| `set__homeIcon__c040__updateBoxBindingCategorySn` | 确 定 | `POST /admin/homeIcon/bindingCategorySn` | `6bd97c4a52aad0a63f3b23e3506db4c673157940286ca7a2847d60c395294cb1` | - | `src/views/set/homeIcon/homeIcon.vue#L1547` |
| `set__homeIcon__c041__newsCategoryList` | getCategoryList | `GET /admin/infoApp/category/categoryList` | `ccf783395dc51fb1808de0d85041086b85fe6b8c15f8f66695d149002b4ee1a4` | - | `src/views/set/homeIcon/homeIcon.vue#L1555-L1558` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `set__homeIcon__c001__getTagGroupList` | `data.list` | `list` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L848` |
| `set__homeIcon__c002__getAlbumList` | `data.list` | `list` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L873` |
| `set__homeIcon__c002__getAlbumList` | `data.list` | `list` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L878` |
| `set__homeIcon__c002__getAlbumList` | `data.list` | `list` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L883` |
| `set__homeIcon__c002__getAlbumList` | `data.list` | `list` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L888` |
| `set__homeIcon__c002__getAlbumList` | `data.list` | `list` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L914` |
| `set__homeIcon__c003__getDistinctList` | `data.list` | `list` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L878` |
| `set__homeIcon__c003__getDistinctList` | `data.list` | `list` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L883` |
| `set__homeIcon__c003__getDistinctList` | `data.list` | `list` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L888` |
| `set__homeIcon__c003__getDistinctList` | `data.list` | `list` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L914` |
| `set__homeIcon__c004__getCompantShowList` | `data.list` | `list` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L883` |
| `set__homeIcon__c004__getCompantShowList` | `data.list` | `list` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L888` |
| `set__homeIcon__c004__getCompantShowList` | `data.list` | `list` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L914` |
| `set__homeIcon__c005__getCompantShowList` | `data.list` | `list` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L888` |
| `set__homeIcon__c005__getCompantShowList` | `data.list` | `list` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L914` |
| `set__homeIcon__c006__getDeclareByTitle` | `data.list` | `list` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L914` |
| `set__homeIcon__c007__examinationList` | `data.list` | `list` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L914` |
| `set__homeIcon__c008__certAuditList` | `data.list` | `list` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L928` |
| `set__homeIcon__c011__questionList` | `data.list` | `list` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L962` |
| `set__homeIcon__c014__classificationList` | `data.list` | `list` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1006` |
| `set__homeIcon__c016__supplyTagList` | `data.list` | `list` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1025` |
| `set__homeIcon__c017__voteGroupList` | `data.list` | `list` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1034` |
| `set__homeIcon__c018__exhibitionList` | `data.list` | `list` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1042` |
| `set__homeIcon__c019__getInfoQueryList` | `data.list` | `list` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1050` |
| `set__homeIcon__c020__getKnowledgeRaceList` | `data.list` | `list` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1059` |
| `set__homeIcon__c021__getDeclarationList` | `data.list` | `list` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1067` |
| `set__homeIcon__c023__continueEducationList` | `data.list` | `list` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1088` |
| `set__homeIcon__c024__dailyAnswerList` | `data.list` | `list` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1095` |
| `set__homeIcon__c026__getAlbumImgList` | `data.list` | `list` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1182` |
| `set__homeIcon__c026__getAlbumImgList` | `data.total` | `total` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1183` |
| `set__homeIcon__c028__getAlbumDetail` | `data.photoList` | `photoList` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1305` |
| `set__homeIcon__c028__getAlbumDetail` | `data.album` | `album` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1306` |
| `set__homeIcon__c029__getAlbumDetail` | `data.album` | `album` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1322` |
| `set__homeIcon__c029__getAlbumDetail` | `data.id` | `id` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1330` |
| `set__homeIcon__c029__getAlbumDetail` | `data.title` | `title` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1330` |
| `set__homeIcon__c029__getAlbumDetail` | `data.id` | `id` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1336` |
| `set__homeIcon__c029__getAlbumDetail` | `data.companyName` | `companyName` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1336` |
| `set__homeIcon__c029__getAlbumDetail` | `data.id` | `id` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1341` |
| `set__homeIcon__c029__getAlbumDetail` | `data.id` | `id` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1342` |
| `set__homeIcon__c029__getAlbumDetail` | `data.title` | `title` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1342` |
| `set__homeIcon__c029__getAlbumDetail` | `data.id` | `id` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1348` |
| `set__homeIcon__c029__getAlbumDetail` | `data.id` | `id` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1349` |
| `set__homeIcon__c029__getAlbumDetail` | `data.title` | `title` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1349` |
| `set__homeIcon__c029__getAlbumDetail` | `data.id` | `id` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1356` |
| `set__homeIcon__c029__getAlbumDetail` | `data.id` | `id` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1357` |
| `set__homeIcon__c029__getAlbumDetail` | `data.title` | `title` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1357` |
| `set__homeIcon__c030__getNewDetail` | `data.id` | `id` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1330` |
| `set__homeIcon__c030__getNewDetail` | `data.title` | `title` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1330` |
| `set__homeIcon__c030__getNewDetail` | `data.id` | `id` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1336` |
| `set__homeIcon__c030__getNewDetail` | `data.companyName` | `companyName` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1336` |
| `set__homeIcon__c030__getNewDetail` | `data.id` | `id` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1341` |
| `set__homeIcon__c030__getNewDetail` | `data.id` | `id` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1342` |
| `set__homeIcon__c030__getNewDetail` | `data.title` | `title` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1342` |
| `set__homeIcon__c030__getNewDetail` | `data.id` | `id` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1348` |
| `set__homeIcon__c030__getNewDetail` | `data.id` | `id` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1349` |
| `set__homeIcon__c030__getNewDetail` | `data.title` | `title` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1349` |
| `set__homeIcon__c030__getNewDetail` | `data.id` | `id` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1356` |
| `set__homeIcon__c030__getNewDetail` | `data.id` | `id` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1357` |
| `set__homeIcon__c030__getNewDetail` | `data.title` | `title` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1357` |
| `set__homeIcon__c031__getCompantShowDetail` | `data.id` | `id` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1336` |
| `set__homeIcon__c031__getCompantShowDetail` | `data.companyName` | `companyName` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1336` |
| `set__homeIcon__c031__getCompantShowDetail` | `data.id` | `id` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1341` |
| `set__homeIcon__c031__getCompantShowDetail` | `data.id` | `id` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1342` |
| `set__homeIcon__c031__getCompantShowDetail` | `data.title` | `title` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1342` |
| `set__homeIcon__c031__getCompantShowDetail` | `data.id` | `id` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1348` |
| `set__homeIcon__c031__getCompantShowDetail` | `data.id` | `id` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1349` |
| `set__homeIcon__c031__getCompantShowDetail` | `data.title` | `title` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1349` |
| `set__homeIcon__c031__getCompantShowDetail` | `data.id` | `id` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1356` |
| `set__homeIcon__c031__getCompantShowDetail` | `data.id` | `id` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1357` |
| `set__homeIcon__c031__getCompantShowDetail` | `data.title` | `title` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1357` |
| `set__homeIcon__c032__getDeclarationDetail` | `data.id` | `id` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1341` |
| `set__homeIcon__c032__getDeclarationDetail` | `data.id` | `id` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1342` |
| `set__homeIcon__c032__getDeclarationDetail` | `data.title` | `title` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1342` |
| `set__homeIcon__c032__getDeclarationDetail` | `data.id` | `id` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1348` |
| `set__homeIcon__c032__getDeclarationDetail` | `data.id` | `id` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1349` |
| `set__homeIcon__c032__getDeclarationDetail` | `data.title` | `title` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1349` |
| `set__homeIcon__c032__getDeclarationDetail` | `data.id` | `id` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1356` |
| `set__homeIcon__c032__getDeclarationDetail` | `data.id` | `id` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1357` |
| `set__homeIcon__c032__getDeclarationDetail` | `data.title` | `title` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1357` |
| `set__homeIcon__c033__continueEducationDetail` | `data.id` | `id` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1348` |
| `set__homeIcon__c033__continueEducationDetail` | `data.id` | `id` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1349` |
| `set__homeIcon__c033__continueEducationDetail` | `data.title` | `title` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1349` |
| `set__homeIcon__c033__continueEducationDetail` | `data.id` | `id` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1356` |
| `set__homeIcon__c033__continueEducationDetail` | `data.id` | `id` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1357` |
| `set__homeIcon__c033__continueEducationDetail` | `data.title` | `title` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1357` |
| `set__homeIcon__c034__examinationDetail` | `data.id` | `id` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1356` |
| `set__homeIcon__c034__examinationDetail` | `data.id` | `id` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1357` |
| `set__homeIcon__c034__examinationDetail` | `data.title` | `title` | 是 | - | `src/views/set/homeIcon/homeIcon.vue#L1357` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__column__DraggedSvg`（`src/components/column/DraggedSvg.vue`，确定性：`confirmed`）
  - `comp__components__util__homeIconFont`（`src/components/util/homeIconFont.vue`，确定性：`conditional`）
  - `comp__components__util__IconSelector`（`src/components/util/IconSelector.vue`，确定性：`confirmed`）
  - `comp__components__cropperPic__cropperPic`（`src/components/cropperPic/cropperPic.vue`，确定性：`confirmed`）
  - `comp__components__135Editor`（`src/components/135Editor.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `set__minaBox`（参数：id，`src/views/set/homeIcon/homeIcon.vue#L1164-L1167`）
  - `push` → `new__ChamberAlbum`（参数：无，`src/views/set/homeIcon/homeIcon.vue#L1189`）
  - `go` → `-1`（参数：无，`src/views/set/homeIcon/homeIcon.vue#L1610`）

## 七、副作用与异常边界

- **[file_upload_cos]** `src/api/cos.js#cosUploadFileObj`：「上传图片」通过 httpRequestCos 直传 COS：cosUploadFileObj({filePath, typeName:'wx', type:'icon', tmp: 平铺收纳盒标记})，成功回调 onSuccess 后进入 gif 直用或 cropper-pic 裁剪流程。（`src/views/set/homeIcon/homeIcon.vue#L1498-L1507`, `src/views/set/homeIcon/homeIcon.vue#L520`）
- **[file_upload_cos]** `fullTask.setCosUrl`：保存 customLayout 类型且抽屉内容非空时，先用 fullTask.setCosUrl(content, form.id) 把富文本 HTML 上传为 COS 地址写入 formTypeObj.val；失败提示「富文本内容上传失败，请重试」并中止保存。（`src/views/set/homeIcon/homeIcon.vue#L1389-L1398`, `src/views/set/homeIcon/homeIcon.vue#L551`）
- **[route_navigation]** `set__minaBox (/set/minaBox)`：表格行「去编辑」（仅 minaBox 类型）经 goMinaBoxList 以 {path:'/set/minaBox', query:{id: row.id}} 跳转到盒子配置页。（`src/views/set/homeIcon/homeIcon.vue#L1162-L1168`）
- **[route_navigation]** `new__ChamberAlbum (/new/ChamberAlbum)`：「选择视频」时若 /admin/album/all 返回空列表，$confirm 提示「相册中暂无视频！」，点「去添加」后 router.push 到相册管理页。（`src/views/set/homeIcon/homeIcon.vue#L1184-L1189`）
- **[route_navigation]** `router.go(-1) 返回上一页`：「返回」在未选中收纳盒时先 $closeTagView()（src/common/index.js 的 closeTagView，经 main.js 挂到 Vue.prototype）关闭当前页签，再 this.$router.go(-1) 回退到上一页。（`src/views/set/homeIcon/homeIcon.vue#L1602-L1611`, `src/common/index.js#L249-L250`, `src/main.js#L55`）
- **[vuex_write]** `Vuex:pageCommonState[<$route.fullPath>]`：局部混入 pageStateMixin 在 beforeDestroy 时按 needSetDataKeyMixin（location、storageListValue）组装对象并 commit('PAGE_COMMON_STATE')，使再次进入本页时位置与收纳盒不丢失。（`src/common/pageStateMixin.js#L22-L28`, `src/common/pageStateMixin.js#L35-L39`, `src/views/set/homeIcon/homeIcon.vue#L727`）
- **[shared_component_open]** `comp__components__util__IconSelector`：「选择图标」置 choseIconVis = true 打开 icon-selector 图标选择器弹窗，选择结果经 handleIconSelected 写回 form。（`src/views/set/homeIcon/homeIcon.vue#L487`, `src/views/set/homeIcon/homeIcon.vue#L1384-L1386`）
- **[shared_component_open]** `comp__components__cropperPic__cropperPic`：非 gif 图片上传成功后挂载 cropper-pic 裁剪，裁剪比例按 hasFlatStorageBox 取 [9,5] 或 [1,1]，结果经 @optSnapshot 回填 form.imageUrl。（`src/views/set/homeIcon/homeIcon.vue#L503-L504`, `src/views/set/homeIcon/homeIcon.vue#L1509-L1527`）
- **[shared_component_open]** `comp__components__135Editor`：「自定义布局页面设置」抽屉在 v-if="customLayoutDrawer.vis" 时挂载 135Editor（v-model 绑 tempContent、:config="ueditor135Config"），点「确定」才写回正式内容。（`src/views/set/homeIcon/homeIcon.vue#L506-L515`, `src/views/set/homeIcon/homeIcon.vue#L1582-L1599`）
- **[shared_component_open]** `comp__components__util__homeIconFont`：表格「图片」列在 row.imageUrl 为空且 row.iconClass 非空时用 home-icon-font 以图标字体渲染（scale 0.55），编辑弹窗内同样以 scale 0.4 预览 iconClass。（`src/views/set/homeIcon/homeIcon.vue#L48-L54`, `src/views/set/homeIcon/homeIcon.vue#L97-L99`）
- **[api_mutation]** `/admin/homeIcon/bindingCategorySn`：「收纳盒栏目」弹窗点「确 定」后 updateBoxBindingCategorySn 写入收纳盒与栏目的绑定（categorySn 为空时提交 0 表示解绑），成功后刷新列表。（`src/views/set/homeIcon/homeIcon.vue#L1541-L1553`）

- **边界/异常**：弹窗内「位置」下拉渲染为 :disabled（第 122 行）却仍绑定 @change="handleFormLocationChange($event, prevFormLocation)" → 用户在弹窗内无法修改位置，该 change 分支在正常交互下不可达（无入口）；位置只在顶部「位置」下拉切换，新增时由 add() 用 this.location 回填 form.location。（`src/views/set/homeIcon/homeIcon.vue#L121-L130`, `src/views/set/homeIcon/homeIcon.vue#L763`, `src/views/set/homeIcon/homeIcon.vue#L1144-L1151`）
- **边界/异常**：relateColumns() 中 getBoxBindingCategorySn 走 .then 异步，而函数体随后同步执行 this.boxCategorySnId = 13 与 this.relateColumnsVis = true → 「收纳盒栏目」弹窗先以 categorySn = 13（动态栏目）为初值打开，接口返回后再覆盖；若接口 errno !== 0，仅 warning 提示并保留 13。（`src/views/set/homeIcon/homeIcon.vue#L1529-L1539`）
- **边界/异常**：getList 的 /admin/homeIcon/list 返回 errno !== 0 → 直接 return：iconList 保持上一次数据且 tableLoading 不被复位，表格停留在 loading 遮罩状态，用户看不到错误提示（只能在顶部统计中看出旧数据）。（`src/views/set/homeIcon/homeIcon.vue#L1230-L1242`）
- **边界/异常**：save 中 getOtherParams() 返回 {no: 1}（customLayout 富文本上传失败，或 buildOtherParams 的必填校验未通过） → 保存流程中止：不调用 update/create，弹窗保持打开，仅输出 $message.error / $message.warning 提示。（`src/views/set/homeIcon/homeIcon.vue#L1389-L1412`, `src/views/set/homeIcon/homeIcon.vue#L1431-L1432`, `src/views/set/homeIcon/homeIconOtherParams.js#L16-L19`）
- **边界/异常**：「选择视频」拉取 /admin/album/all 返回空列表，且用户在 $confirm('相册中暂无视频！') 上点「取消」 → $confirm reject 进入 catch，仅 console.error(err)，既不打开「选择视频」弹窗也不跳转相册页。（`src/views/set/homeIcon/homeIcon.vue#L1184-L1196`）
- **边界/异常**：保存时 form.typeName === 'customLayout' 且抽屉内容为空（customLayoutDrawer.content 为空串） → 跳过 fullTask.setCosUrl，直接用 buildOtherParams 拼出的 package-utils/pages/richTextDisplay/richTextDisplay 作为 pagePath 提交。（`src/views/set/homeIcon/homeIcon.vue#L1390-L1398`, `src/views/set/homeIcon/homeIconOtherParams.js#L276-L279`）
- **边界/异常**：链接类型以 mms_ 开头且不等于 mms_project（如 mms_homeIcon 系列） → applyFormSelectByType 直接 return，不准备二级选择区；buildOtherParams 用配置里的 item.path 直接作为 pagePath、item.obj 作为 otherSet 返回，跳过后续 switch 拼接。（`src/views/set/homeIcon/homeIconFormSelect.js#L654-L658`, `src/views/set/homeIcon/homeIconOtherParams.js#L24-L28`）
- **边界/异常**：memberDirectory（会员名录）类型且 $allowMemberType(1)、$allowMemberType(2) 都不成立 → 会员类型默认值兜底为 '3'（专家）；编辑回显时 normalizeMemberDirectoryMemberType 也会把不可用的 '1'/'2' 归一到可用项或 '3'，并且非单位会员时把 groupType 重置为 'none'、memberTagGroupIds 置空。（`src/views/set/homeIcon/homeIconFormSelect.js#L629-L647`, `src/views/set/homeIcon/homeIcon.vue#L807-L838`）
- **边界/异常**：「序号」输入框输入非数字、负数或带小数点的值 → sortOrderInput 只在 val * 1 为 NaN 时逐字截去末位并递归（截到空串后 '' * 1 === 0 停止）；负数分支与含小数点分支只截掉末位、不递归，因此 "-1" 会留下 "-"、"1.5" 会留下 "1."，并不保证最终 form.sortOrder 为非负整数。（`src/views/set/homeIcon/homeIcon.vue#L441-L443`, `src/views/set/homeIcon/homeIcon.vue#L1219-L1228`）
- **边界/异常**：请求在网络/HTTP 层失败（非业务 errno），或用户取消 online/del 的 $confirm → 本页接口都经 src/plugins/axios.js 封装：业务 errno !== 0 照常 resolve、由各方法自行 warning；网络/HTTP 异常时全局响应拦截器先对非 401/556 弹「后台不能连接，请检查网络或联系协会易系统管理员」再 reject，401/556 则触发 handleSessionExpiration（清会话、提示「登录过期，请重新登录！」、1 秒后 router.push('/login')）。online / del 的 await updateWxHomeIcon / deleteWxHomeIcon 与 $confirm 取消都没有 catch（取消时 async 方法返回被拒绝的 Promise，无人处理）；getList、getStorageList、relateColumns、handle_relateColumns、getCategoryList 的 .then 也没有 .catch；getList 失败时 tableLoading 停在 true（见上一条），删除/上下线失败不刷新列表，均产生未捕获 rejection。getAlbumImgList 的 try/catch 会把请求层失败一起吞掉、仅 console.error；save 的 try/catch 失败时也只 console.error 并复位 loading。（`src/plugins/axios.js#L78-L127`, `src/plugins/axios.js#L177-L196`, `src/views/set/homeIcon/homeIcon.vue#L1170-L1196`, `src/views/set/homeIcon/homeIcon.vue#L1230-L1242`, `src/views/set/homeIcon/homeIcon.vue#L1458-L1481`, `src/views/set/homeIcon/homeIcon.vue#L1554-L1563`）
- **边界/异常**：顶部「位置」切到 MMS 首页（location === 6） → 「屏幕方向」与「进入权限」两块的 v-if 中 form.location !== 6 不成立，均不渲染；同时链接类型列表切换为 mmsLinkTypeList。（`src/views/set/homeIcon/homeIcon.vue#L278-L285`, `src/views/set/homeIcon/homeIcon.vue#L400-L406`, `src/views/set/homeIcon/homeIcon.vue#L592-L608`）
- **边界/异常**：标题必填判定使用的是 this.location（工具栏位置）而非 form.location → 仅当页面 location === 5（type=customModule 的自定义模块工具栏）时允许标题留空，其余位置未填标题点保存会提示「请输入标题！」。（`src/views/set/homeIcon/homeIcon.vue#L1419-L1420`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：五个共享组件（DraggedSvg 拖拽手柄、home-icon-font 图标字体、icon-selector 图标选择器、cropper-pic 图片裁剪、135Editor 富文本）在本页契约中 apiCallCount 均为 0 且 refMethodsCalled 为空，其内部交互与潜在请求未在本页入口切片内展开；本页只按模板挂载点与事件回调（handleIconSelected / optSnapshot / v-model）描述其职责。（`src/views/set/homeIcon/homeIcon.vue#L45-L52`, `src/views/set/homeIcon/homeIcon.vue#L487-L515`）
- **[runtime_dependent]**（`refId=None`）：所有写操作的成败分支依赖后端返回的 errno / errmsg 运行时取值（成功才刷新列表、失败只提示不刷新），且 buildOtherParams 生成的 pagePath 指向小程序端页面（如 package-home/... 、package-album/...），这些目标页面不在本仓库范围内，无法在控制台侧进一步核实。（`src/views/set/homeIcon/homeIconOtherParams.js#L307-L321`, `src/views/set/homeIcon/homeIcon.vue#L1444-L1451`）
- **[other]**（`refId=None`）：本组件同时被活动/活动模板工具栏以 props 复用（subjectId / pageTitle / toolbarLocation），此时顶部「位置」「收纳盒」下拉与部分表单项不渲染；该内嵌复用场景不在本路由（/set/homeIcon）叙述范围内，props 对 UI 的影响只在 uiElementRules 与要素描述中标注。（`src/views/set/homeIcon/homeIcon.vue#L568-L582`, `src/views/set/homeIcon/homeIcon.vue#L592-L608`）
- **[other]**（`refId=None`）：branchSection 选「分支机构」时下拉候选来自混入的方法/计算属性 branchListMixin（homeIconFormSelect.js#L596、L471），其数据来源由 src/common/mixin.js 提供，但该混入的完整实现不在本页 bundle 切片内，故该分支不产生本页契约中的接口调用这一点以「未观察到请求」表述。（`src/views/set/homeIcon/homeIconFormSelect.js#L585-L601`, `src/common/mixin.js#L287`）
