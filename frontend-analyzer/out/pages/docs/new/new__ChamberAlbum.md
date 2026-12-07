# `/new/ChamberAlbum` — 信息发布 > 相册视频

- **`pageId`**：`new__ChamberAlbum` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/publish/album/chamberAlbum.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L468-L475`

## 一、页面概览

「信息发布 -> 相册视频」列表页（/new/ChamberAlbum），按相册类型（照片/视频/音频/视频号）、上线状态、相册分类与标题检索并分页展示相册，提供上线/下线、编辑、删除、评论、更改发布终端、首页视频设置、水印设置与相册分类跳转。列表数据来自 GET /admin/album/list、「分类」下拉来自 GET /admin/classification/getList，表格与批量区由共享组件 xhy-table 承担、水印设置由共享组件 water-img-set 承担。左侧菜单显隐只由后端 res.path 在 permission.js 中重算 meta.hidden 决定，路由本身要求登录且无 meta.adminPerm 门限。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「信息发布 -> 相册视频」（menuTrail）进入 /new/ChamberAlbum，已登录管理员也可直接输入 URL 访问；本页「添加相册」「编辑」跳 /new/chamberAlbumEdit，「更多功能 -> 相册分类」跳 /new/chamberAlbumTag，编辑页「返回」又以 query.page 回跳到本页。
- **URL 参数**：page=页码：created 中 this.page = item.page || this.$route.query.page * 1 || 1，仅在 Vuex 筛选缓存缺失时用于恢复编辑页返回时的页码

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/ChamberAlbum`） · 静态隐藏：`False`
- 本路由是 asyncRouterMap 中 /new 的子路由（path: 'ChamberAlbum'，meta 仅声明 title: '相册视频'，未配置 meta.adminPerm，staticHidden 为 false；permission.js 里唯一的硬编码隐藏名单是 loadChamberRoutes 内联的 hiddenPaths，只对 /activitySet 的 activityEditLive/activityEditDrawLots/activityEditExamLevel/activityEditSports/activityEditChess/activityEditOffineTrain 写死 hidden，与本路由无关）
- 左侧菜单显隐由 permission.js 的 getAddRoute 第 42-44 行按后端下发数据重算 child.meta.hidden：本路由无 adminPerm 分支，取 hidden = !checkPathExistence(role, '/new', '/new/ChamberAlbum')——后端返回该路径时「信息发布 -> 相册视频」在左侧菜单显示，未返回时隐藏，且该重算只影响左侧导航显隐

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList（/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）内；beforeEach 在 whiteList 判断之后依次校验 getShId()、getAdminId()、getAuthorization()，任一为空即 next({path: '/login'})
- 登录后 ChamberDetail 拉取协会详情、getAddRoute 重算菜单并 router.addRoutes 全量注册异步路由；beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截（本路由无 adminPerm，不会触发 /dashboard/home 重定向），不按后端菜单路径拦截 URL 直达
- 标准版裁剪函数 proRouter 依据 productNot 黑名单数组做物理裁剪，当前源码中 productNot = []（空数组），故本页不存在按产品级别的路由物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 「默认本会」分会下拉 v-if="!branchIdMixin && haveBranch"：仅当前身份未绑定分会（branchIdMixin 为假）且协会存在分会时渲染，切换后 @change="_search" 重拉列表；branchIdMixin/haveBranch 来自 mixin 的 getLocal('branchId')/getLocal('haveBranch')
- 「所属」列 v-if="haveBranch && !branchIdMixin"，单元格用 showBranchNameById(branchId) 在 branchListMixin 中查分会名，查不到回退 chamberDisplayName
- 状态列 v-if="scope.row.publishStatus === 1" 渲染可点击「已上线」el-link（@click="settingTerm(scope.row)"），否则渲染橙色「未上线」文本，无终端设置入口
- 「通知」图标 v-if="scope.row.publishStatus === 1" 才渲染（title="通知"，@click.stop="sendNote(scope.row)"，颜色随 messageNotice 变为 #606266）
- 「评论」按钮 v-if="scope.row.type === 1"（仅照片相册）；上下线按钮文案为三元 {{ scope.row.publishStatus === 1 ? "下线" : "上线" }}
- 「更多功能」为 el-dropdown trigger="click"，三个 command：首页视频(setHomeVideo)、水印设置(watermarkSettings)、相册分类(jumpToTag)
- 「更改终端」位于 xhy-table 的 #batch 具名插槽内，而组件 showBatch = this.selectedRows.length && this.$slots.batch && this.$slots.batch.length，因此必须先在表格中勾选至少一行该入口才出现
- 相册类型下拉项：全部(0)/照片(1)/视频(2)/音频(4)/视频号(3)；状态下拉项：全部(-1)/已上线(1)/未上线(0)；分类下拉首项「全部」:value="0"，其余由 albumTypeList 渲染 label=tagName
- 「首页视频设置」与「选择发布终端」两个 el-dialog 均 :close-on-click-modal="false"；终端弹窗 radio 三选一：所有(3)/小程序(2)/官网(1)，v-model 绑定 visible（默认 3）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：6 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 6 条 xhy-api 后端契约（/admin/album/list、/admin/album/publish、/admin/album/updateTerm、/admin/album/ToMinaHome、/admin/album/{id}/delete、/admin/classification/getList），它们全部落在 /admin 主体校验链上，需经 Spring Security AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token，并叠加 sign 请求签名校验；全局 Axios 封装还会自动注入 shId（有分会时注入 branchId）与 MD5 签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 读取 Vuex state.albumListState（beforeDestroy 提交的筛选缓存）与 $route.query.page 恢复六项筛选状态：this.page = item.page || this.$route.query.page * 1 || 1、this.limit = item.limit || 10、this.branchId = item.branchId || ''、this.albumType = item.albumType || "0"、this.onlineStatus = item.onlineStatus || '-1'、this.tagId = item.tagId || 0。；结果：筛选项与页码沿用上次离开本页时的取值；编辑页 returnBack 携带的 query.page 只在 Vuex 缓存中的 page 为空时才生效。 （证据：`src/views/publish/album/chamberAlbum.vue#L253-L260`）
2. **[created]** 条件：无条件 → 调用 getAlbumList()：以 shId = this.$getShId()、page、limit 为基参，仅当 onlineStatus * 1 != -1 时附加 online、albumType * 1 为真时附加 type、branchIdMixin 非空时附加 branchId、本页 branchId 非空时附加 branchId、tagId 非空时附加 tagId、title 非空时附加 keyword，然后 GET /admin/album/list 拉取当前页相册。（覆盖 `callId`: new__ChamberAlbum__c004__getAlbumList）；结果：请求期间 tableLoading = true；errno === 0 时 count = data.count || 0，albumList 由 data.list 映射并补序号 index = (this.page - 1) * this.limit + index + 1；errno !== 0 时列表保持上一次内容、无错误提示；两种分支最后都把 tableLoading 复位为 false。 （证据：`src/views/publish/album/chamberAlbum.vue#L349-L376`）
3. **[created]** 条件：无条件 → 在同一个 created 内紧接着同步调用 getAlbumTypeList()（与上一步无 await 阻塞、两请求异步并发完成）：以 {shId: this.$getShId(), page: 1, size: 0, type: 3} 请求 GET /admin/classification/getList（type=3 即相册视频分类），填充「分类」下拉的 albumTypeList。（覆盖 `callId`: new__ChamberAlbum__c007__classificationList）；结果：errno !== 0 时 this.$message.warning(res.errmsg) 并 return（分类下拉只剩「全部」）；成功时 albumTypeList = res.data?.list || []。 （证据：`src/views/publish/album/chamberAlbum.vue#L262-L263`, `src/views/publish/album/chamberAlbum.vue#L475-L486`）

## 四、用户核心交互流

### 按分会/类型/状态/分类/标题筛选相册列表（`flow_search_filter`）
- **触发入口**：`「默认本会」可筛选分会下拉（el-select filterable，选项来自 Vuex getter branchListMixin，没有 remote/remote-method）、类型:「相册类型」、「请选择状态」、分类:「请选择分类」与「请输入标题」搜索框` / `@change="_search"（三个下拉）与 @input="_search"（标题输入框）`（`src/views/publish/album/chamberAlbum.vue#L11-L49`）
- **前置条件**：_search = debounce(function () {...}, 500)，连续切换或连续输入只会在停手 500ms 后发一次请求；「默认本会」下拉需 v-if="!branchIdMixin && haveBranch" 成立才存在，分会身份登录时无此筛选项
  1. 条件：无条件 → 任一筛选变更后 _search 先把 this.page 置 1，再调用 getAlbumList()（与首屏同一调用点）按新条件重拉列表。 → 结果：列表回到第一页并按新筛选条件刷新，count 与序号同步重算；清空筛选项时 el-select 把对应字段置为空串——类型/分类/分会/标题清空后不再携带 type/tagId/branchId/keyword，只有状态下拉清空后因 '' * 1 = 0 仍满足 != -1 的判断，仍会以 online='' 提交一次。 （`src/views/publish/album/chamberAlbum.vue#L344-L347`, `src/views/publish/album/chamberAlbum.vue#L349-L360`）

### 翻页与切换每页条数（`flow_pagination`）
- **触发入口**：`底部分页器（layout="total, sizes, prev, pager, next"）` / `@current-change="handleCurrentChange" / @size-change="handleSizeChange"`（`src/views/publish/album/chamberAlbum.vue#L148-L150`）
- **前置条件**：el-pagination 的 :current-page.sync="page"、:total="count" 与列表状态双向绑定，但 :page-size 是静态字面量 10（没有绑定 this.limit）：每页条数只能经 @size-change="handleSizeChange" 写回 this.limit 后才体现在请求参数上，分页器本身不随 limit 回显
  1. 条件：无条件 → handleCurrentChange(page) 把 this.page 置为目标页，再调用 getAlbumList() 重新拉取该页。 → 结果：列表切换到目标页，行序号按 (page - 1) * limit 重新起算。 （`src/views/publish/album/chamberAlbum.vue#L458-L461`）
  2. 条件：仅在每页条数变化（size-change）时 → handleSizeChange(size) 先把 this.page 置 1、this.limit 置 size，再调用 getAlbumList()。 → 结果：每页条数改变并回到第一页重新查询，total 由接口返回的 count 保持。 （`src/views/publish/album/chamberAlbum.vue#L463-L467`）

### 设置小程序首页视频（`flow_home_video`）
- **触发入口**：`「更多功能」下拉 ->「首页视频」` / `@command="handleCommand" 命中 case 'setHomeVideo' -> this.setHomeVideo()`（`src/views/publish/album/chamberAlbum.vue#L57-L68`, `src/views/publish/album/chamberAlbum.vue#L305-L309`）
- **前置条件**：「更多功能」按钮为 el-dropdown trigger="click"；确认设置前 homeVideoId 不能为空，否则 confirmHomeVideoSet 直接 warning 拦截
  1. 条件：command === 'setHomeVideo' → setHomeVideo() 以 {shId: this.$getShId(), page: 1, limit: 100000000, type: 2} 调 GET /admin/album/list 拉全部视频相册（与列表首屏共用 api 模块的 getAlbumList 函数，但属独立调用点 c003，参数固定 page=1、limit=100000000、type=2），把 res.data.list 写入 homeVideoList，再用 find(item => item.minaHome) 回填默认选中 homeVideoId（找不到为 ''），最后 showHomeVideoVis = true 打开「首页视频设置」弹窗。（`callId`: new__ChamberAlbum__c003__getAlbumList） → 结果：弹窗内「请选择视频」下拉按 homeVideoList 的 title 渲染，并显示说明「首页视频只能选择播放一个视频」「可在基础设置-皮肤风格-首页模块中关闭」。 （`src/views/publish/album/chamberAlbum.vue#L321-L334`, `src/views/publish/album/chamberAlbum.vue#L152-L169`）
  2. 条件：仅在 this.homeVideoId 非空（否则 `if (!this.homeVideoId) return this.$message.warning('请选择首页视频！')` 提前返回） → 点击弹窗「确 定」（@click="confirmHomeVideoSet"，按钮带 v-prevent-re-click 防重复点击）执行 setToMinaHome({albumId: this.homeVideoId})，即 POST /admin/album/ToMinaHome。（`callId`: new__ChamberAlbum__c002__setToMinaHome） → 结果：this.$message[res.errno === 0 ? 'success' : 'warning'](res.errmsg) 提示结果，errno === 0 时进一步把 showHomeVideoVis 置 false 关闭弹窗。 （`src/views/publish/album/chamberAlbum.vue#L170-L173`, `src/views/publish/album/chamberAlbum.vue#L294-L302`）
  3. 条件：无条件（点「关 闭」） → 点击「关 闭」（@click="showHomeVideoVis = false"）只关闭弹窗，不改变已保存的首页视频配置。 → 结果：弹窗收起，已配置的首页视频保持不变。 （`src/views/publish/album/chamberAlbum.vue#L172`）

### 打开水印设置弹窗（委托共享组件）（`flow_open_watermark`）
- **触发入口**：`「更多功能」下拉 ->「水印设置」` / `@command="handleCommand" 命中 case 'watermarkSettings' -> this.$refs.waterImgSet.clickImgSet()`（`src/views/publish/album/chamberAlbum.vue#L64`, `src/views/publish/album/chamberAlbum.vue#L310-L312`）
- **前置条件**：water-img-set 在模板中固定挂载并传入 :show-watermark-button="false"，组件内自带的「水印设置」按钮（v-show="showWatermarkButton"）被隐藏，只能由本下拉以 ref 方式唤起
  1. 条件：command === 'watermarkSettings' → 通过 this.$refs.waterImgSet.clickImgSet() 调用共享组件 comp__components__waterImgSet__waterImgSet 的 clickImgSet 方法：组件先 globalConfig({shId: this.$getShId()}) 拉取协会水印全局配置，再打开其内部 el-dialog 水印设置弹窗（保存时调 updateGlobalConfig）。 → 结果：弹出水印设置对话框；水印图片选择与保存逻辑（2 个内部接口）封装在该共享组件内，本页只负责唤起入口。 （`src/views/publish/album/chamberAlbum.vue#L69`, `src/components/waterImgSet/waterImgSet.vue#L3-L4`, `src/components/waterImgSet/waterImgSet.vue#L92-L93`）

### 跳转相册视频分类管理页（`flow_jump_tag`）
- **触发入口**：`「更多功能」下拉 ->「相册分类」` / `@command="handleCommand" 命中 case 'jumpToTag' -> this.jumpToTag()`（`src/views/publish/album/chamberAlbum.vue#L65`, `src/views/publish/album/chamberAlbum.vue#L313-L315`）
  1. 条件：无条件 → jumpToTag() 执行 this.$router.push({path: '/new/chamberAlbumTag'})，进入与本页「分类」下拉共用 type=3 分类数据的「相册视频分类」页（页面契约 pageId new__ChamberAlbumTag）。 → 结果：路由切到 /new/ChamberAlbumTag；在该页维护的分类会在下次进入本页时出现在「分类」下拉中。 （`src/views/publish/album/chamberAlbum.vue#L469-L473`）

### 勾选相册后批量更改发布终端（`flow_batch_update_term`）
- **触发入口**：`表格批量区「更改终端」` / `@click="changeBatchTerm()"（位于 xhy-table #batch 插槽）`（`src/views/publish/album/chamberAlbum.vue#L74-L78`）
- **前置条件**：必须先勾选至少一行：xhy-table 的 showBatch = this.selectedRows.length && this.$slots.batch && this.$slots.batch.length 为真时才渲染 #batch 插槽（含「更改终端」），否则该入口不存在；勾选结果经 xhy-table 的 v-on="$listeners" 透传到 el-table 的 selection-change，再由 handleSelectionChange(val) 写入 multipleSelection；虽然选择列带 reserve-selection、表格也设了 row-key="id"，但 xhy-table 的 data 侦听器在 albumList 被整体替换时会调用 this.$refs.Table.clearSelection()，所以翻页、筛选、删除后重拉、改终端后重拉都会清空表格勾选，#batch 批量区（含「更改终端」）随之隐藏——该入口只能基于最近一次重拉之后新勾选的行；confirmBatchTerm 内 `if (!this.multipleSelection.length) return this.$message.warning('请先选择相册！')`，无选中项时不发请求
  1. 条件：无条件 → changeBatchTerm() 仅把 modifyTermVis 置 true 打开「选择发布终端」弹窗，不在打开时校验勾选数量。 → 结果：弹窗出现，radio 默认「所有」(visible=3)，可改选「小程序」(2) 或「官网」(1)。 （`src/views/publish/album/chamberAlbum.vue#L271-L273`, `src/views/publish/album/chamberAlbum.vue#L177-L191`, `src/components/xhyTable/xhyTable.vue#L58-L61`）
  2. 条件：仅在 multipleSelection 非空且点击「确 定」时 → confirmBatchTerm() 以 {albumIds: this.multipleSelection.map(item => item.id).join(','), term: this.visible} 调用 updateTerm，即 POST /admin/album/updateTerm。（弹窗「确 定」按钮带 :loading="isLoading" 与 v-prevent-re-click，但 isLoading 在本页 data 与两个 mixin 中都没有定义，按钮 loading 态实际不会出现，防连点只由指令承担。）（`callId`: new__ChamberAlbum__c001__updateTerm） → 结果：errno === 0 时 success 提示 res.errmsg、关闭弹窗并调用 getAlbumList() 重拉列表；errno !== 0 时 warning 提示且弹窗保持打开。 （`src/views/publish/album/chamberAlbum.vue#L189`, `src/views/publish/album/chamberAlbum.vue#L281-L291`）

### 从「已上线」链接设置单个相册的发布终端（`flow_single_term`）
- **触发入口**：`状态列「已上线」` / `@click="settingTerm(scope.row)"（仅 v-if="scope.row.publishStatus === 1" 的行渲染）`（`src/views/publish/album/chamberAlbum.vue#L121-L123`）
- **前置条件**：该行 publishStatus === 1，未上线行不渲染该链接
  1. 条件：无条件 → settingTerm(row) 打开同一个「选择发布终端」弹窗，同时把 multipleSelection 预置为 [row]、visible 预置为 row.term || 3（该相册已有终端则回显，缺省按 3 所有）。 → 结果：单条相册即可改终端；确认时仍复用 confirmBatchTerm 的同一 POST /admin/album/updateTerm 调用点，成功后同样重拉列表。注意 settingTerm 是直接覆写 this.multipleSelection = [row]，并不会改动 xhy-table 内部的 selectedRows，因此若先前已勾选多行，批量区仍显示原来的「已选 N 项」，而随后「更改终端 -> 确 定」只会提交这一次点开的单行，显示计数与实际提交范围不一致。 （`src/views/publish/album/chamberAlbum.vue#L488-L493`）

### 单条相册上线/下线（`flow_toggle_publish`）
- **触发入口**：`操作列按钮（文案随状态取 `{{ scope.row.publishStatus === 1 ? "下线" : "上线" }}`）` / `@click="online(scope.row)"`（`src/views/publish/album/chamberAlbum.vue#L139-L141`）
- **前置条件**：先弹 this.$confirm('确认' + (row.publishStatus === 1 ? '下' : '上') + '线吗？')，点「取消」则不发起请求
  1. 条件：仅在二次确认点「确定」后 → online(row) 以 this.$http.post('/album/publish', {id: row.id, shId: this.$getShId(), publishStatus: row.publishStatus === 1 ? 0 : 1, type: row.type}) 直接请求 POST /admin/album/publish（和 del() 一样绕过 api 模块、用 this.$http.post 裸调，本页只有这两处 $http 裸调）。（`callId`: new__ChamberAlbum__c005__publish） → 结果：errno === 0 时 success 提示，并用 Object.assign({}, row, {publishStatus: 取反}) + albumList.splice(index, 1, aItem) 就地替换该行状态（不整表重拉）；errno !== 0 时 warning 提示且行状态不变。 （`src/views/publish/album/chamberAlbum.vue#L379-L401`）

### 删除单个相册（`flow_delete_album`）
- **触发入口**：`操作列「删除」` / `@click="del(scope.row)"`（`src/views/publish/album/chamberAlbum.vue#L138`）
- **前置条件**：先弹 this.$confirm('确认删除此相册吗？')，点「取消」则不发起请求
  1. 条件：仅在二次确认点「确定」后 → del(row) 以 this.$http.post('/album/' + row.id + '/delete', {shId: this.$getShId()}) 请求 POST /admin/album/{id}/delete（模板路径，id 由行数据拼接）。（`callId`: new__ChamberAlbum__c006__delete） → 结果：errno === 0 时 success 提示并从 albumList 中 splice 掉该行；随后判断 (index) % this.limit === 0 && this.page != 1 && index == this.albumList.length 是否成立以决定 page--：index 是删除前的 0 基下标，正常满页时 index 最大只有 limit-1，故 index % limit === 0 只可能是 0，再加上删后长度比较，该条件实际只在「删除的是本页第 0 行且删后本页变空（本页原本只有 1 行）」时成立——删掉满页的最后一行并不会回退页码，这段 page-- 想表达的「删掉当前页最后一条就回退一页」基本不会生效；最后无条件 count-- 并调用 getAlbumList() 重拉；errno !== 0 只 warning 提示，列表不变。 （`src/views/publish/album/chamberAlbum.vue#L404-L425`）

### 进入相册编辑页（`flow_edit_album`）
- **触发入口**：`操作列「编辑」` / `@click="update(scope.row)"`（`src/views/publish/album/chamberAlbum.vue#L134`）
  1. 条件：无条件 → update(row) 执行 this.$router.push({path: '/new/chamberAlbumEdit', query: {id: row.id, type: 'update', page: this.page}})，携带相册 id、编辑标记与当前页码进入编辑页（页面契约 pageId new__ChamberAlbumEdit）。 → 结果：进入 /new/ChamberAlbumEdit 并以 query.id 触发详情回填，query.type=update 使保存走更新分支，query.page 供编辑页「返回」时回跳本列表页码。 （`src/views/publish/album/chamberAlbum.vue#L428-L437`）

### 新建相册（`flow_add_album`）
- **触发入口**：`「添加相册」` / `@click="add()"`（`src/views/publish/album/chamberAlbum.vue#L52`）
  1. 条件：无条件 → add() 执行 this.$router.push({path: '/new/chamberAlbumEdit'})，不带任何 query 进入同一编辑页的新建态。 → 结果：编辑页因无 query.id 而不拉详情，发布时间默认为当前时刻、发布类型默认照片、「保存」按钮可见。 （`src/views/publish/album/chamberAlbum.vue#L452-L456`）

### 查看相册照片评论（`flow_open_comments`）
- **触发入口**：`操作列「评论」` / `@click="comment(scope.row)"（仅 v-if="scope.row.type === 1" 的行渲染）`（`src/views/publish/album/chamberAlbum.vue#L135-L137`）
- **前置条件**：仅照片相册（type === 1）有该按钮；comment() 内部还有 if (row.type === 1) 兜底，非照片相册调用也不会跳转
  1. 条件：仅在 row.type === 1 时 → comment(row) 执行 this.$router.push({path: '/new/albumCommentsList', query: {id: row.id, title: row.title}})。 → 结果：进入该相册的评论列表页并携带相册 id 与标题（用于页面标题展示）。 （`src/views/publish/album/chamberAlbum.vue#L439-L449`）

### 对该相册已上线内容发短信通知（`flow_send_note`）
- **触发入口**：`状态列「通知」图标（title="通知"）` / `@click.stop="sendNote(scope.row)"（仅 v-if="scope.row.publishStatus === 1" 的行渲染）`（`src/views/publish/album/chamberAlbum.vue#L126-L128`）
- **前置条件**：该行 publishStatus === 1，未上线行不渲染通知图标
  1. 条件：无条件 → sendNote(row) 执行 this.$router.push({path: '/notice/msgSend', query: {msgType: row.type === 1 ? 31 : 32, id: row.id}})——照片相册用 msgType=31，其余类型（视频/视频号/音频）用 msgType=32。 → 结果：跳转到消息发送页并预置短信类型与相册 id，由该页完成实际短信模板与接收人配置。 （`src/views/publish/album/chamberAlbum.vue#L336-L342`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `new__ChamberAlbum__c001__updateTerm` | 确 定 | `POST /admin/album/updateTerm` | `a2b9af0264712184a670c0709d786f670397bb7ed9626fa2c96f27db95877c16` | if (!this.multipleSelection.length) return this.$message.warning('请先选择相册！') | `src/views/publish/album/chamberAlbum.vue#L283` |
| `new__ChamberAlbum__c002__setToMinaHome` | 确 定 | `POST /admin/album/ToMinaHome` | `a3b9fe961b233ee5a678bf34e432c3aea6bf649b51c8bcc0e2b3893a0194b2e5` | if (!this.homeVideoId) return this.$message.warning('请选择首页视频！') | `src/views/publish/album/chamberAlbum.vue#L296-L298` |
| `new__ChamberAlbum__c003__getAlbumList` | setHomeVideo | `GET /admin/album/list` | `29eac5040cdb7d2b5f576c8d59b178dcf74033ba08aa0cf4c69f244c8e249181` | - | `src/views/publish/album/chamberAlbum.vue#L322-L327` |
| `new__ChamberAlbum__c004__getAlbumList` | getAlbumList | `GET /admin/album/list` | `29eac5040cdb7d2b5f576c8d59b178dcf74033ba08aa0cf4c69f244c8e249181` | - | `src/views/publish/album/chamberAlbum.vue#L363` |
| `new__ChamberAlbum__c005__publish` | {{ scope.row.publishStatus === 1 ? "下线" : "上线" }} | `POST /admin/album/publish` | `1ed6b22cc29801e59d99f91b9b1e7b46f8df5572fda47ed0b4f057d4fe2aeb55` | - | `src/views/publish/album/chamberAlbum.vue#L385-L390` |
| `new__ChamberAlbum__c006__delete` | 删除 | `POST /admin/album/{*}/delete` | `dbf5b6bfedb5f9a201b124eb4cc9ed40d80844f3f07542e8a370446870a3bafa` | - | `src/views/publish/album/chamberAlbum.vue#L410-L412` |
| `new__ChamberAlbum__c007__classificationList` | getAlbumTypeList | `GET /admin/classification/getList` | `965f01305ce57eca1eed12ea263c3adaeace41e3e5ee142ae1e3a17804b2c62b` | - | `src/views/publish/album/chamberAlbum.vue#L482` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `new__ChamberAlbum__c003__getAlbumList` | `data.list` | `list` | 是 | - | `src/views/publish/album/chamberAlbum.vue#L329` |
| `new__ChamberAlbum__c004__getAlbumList` | `data.count` | `count` | 是 | - | `src/views/publish/album/chamberAlbum.vue#L366` |
| `new__ChamberAlbum__c004__getAlbumList` | `data.list` | `list` | 是 | - | `src/views/publish/album/chamberAlbum.vue#L368` |
| `new__ChamberAlbum__c007__classificationList` | `data.list` | `list` | 是 | - | `src/views/publish/album/chamberAlbum.vue#L484` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__waterImgSet__waterImgSet`（`src/components/waterImgSet/waterImgSet.vue`，确定性：`conditional`）
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `push` → `notice__msgSend`（参数：msgType, id，`src/views/publish/album/chamberAlbum.vue#L338-L341`）
  - `push` → `/new/chamberAlbumEdit`（参数：id, type, page，`src/views/publish/album/chamberAlbum.vue#L429-L436`）
  - `push` → `new__albumCommentsList`（参数：id, title，`src/views/publish/album/chamberAlbum.vue#L441-L447`）
  - `push` → `/new/chamberAlbumEdit`（参数：无，`src/views/publish/album/chamberAlbum.vue#L453-L455`）
  - `push` → `/new/chamberAlbumTag`（参数：无，`src/views/publish/album/chamberAlbum.vue#L470-L472`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyTable__xhyTable`：页面表格主体由共享组件 xhy-table 承担：本页通过 #column 插槽提供选择列（reserve-selection）/序号/相册封面/相册类型/相册分类/所属/标题/数量/发布时间/状态/操作列，通过 #batch 插槽提供「更改终端」；组件用 v-on="$listeners" 把 selection-change 透传给 el-table，再由本页 handleSelectionChange 写入 multipleSelection。（`src/views/publish/album/chamberAlbum.vue#L73-L146`, `src/components/xhyTable/xhyTable.vue#L4-L12`, `src/components/xhyTable/xhyTable.vue#L43`）
- **[shared_component_open]** `comp__components__waterImgSet__waterImgSet`：水印设置弹窗由共享组件 water-img-set 承担；本页固定挂载并传 :show-watermark-button="false" 隐藏其内部按钮，改由「更多功能 -> 水印设置」调用 ref.clickImgSet() 程序化唤起（组件内部再自行请求 globalConfig / updateGlobalConfig）。（`src/views/publish/album/chamberAlbum.vue#L69`, `src/views/publish/album/chamberAlbum.vue#L310-L312`, `src/components/waterImgSet/waterImgSet.vue#L92-L93`）
- **[vuex_write]** `Vuex:ALBUM_LIST_STATE`：beforeDestroy 时 commit('ALBUM_LIST_STATE', {page, limit, branchId, albumType, onlineStatus, tagId})，把当前筛选与分页写入 Vuex；下次 created 读取 state.albumListState 恢复，实现「编辑页返回后筛选与页码不丢」。（`src/views/publish/album/chamberAlbum.vue#L241-L251`）

- **边界/异常**：点「更改终端」后直接确定，但 multipleSelection 为空（防御性兜底：#batch 批量区入口只在表格已有勾选时渲染，正常 UI 路径下 multipleSelection 为空就看不到「更改终端」） → confirmBatchTerm 首行 `if (!this.multipleSelection.length) return this.$message.warning('请先选择相册！')` 直接拦截，不发起 /admin/album/updateTerm，弹窗保持打开。（`src/views/publish/album/chamberAlbum.vue#L281-L283`）
- **边界/异常**：首页视频设置弹窗未选择视频（homeVideoId 为空）就点「确 定」 → confirmHomeVideoSet 以 warning('请选择首页视频！') 提前返回，不发起 /admin/album/ToMinaHome。（`src/views/publish/album/chamberAlbum.vue#L294-L295`）
- **边界/异常**：GET /admin/album/list 在 getAlbumList() 调用点（首屏、筛选、翻页、删除后重拉、改终端后重拉）返回 errno !== 0 → 不更新 count 与 albumList（保留上一次渲染的数据），也不弹错误提示，仅把 tableLoading 复位为 false。（`src/views/publish/album/chamberAlbum.vue#L363-L375`）
- **边界/异常**：GET /admin/album/list 在 setHomeVideo() 调用点（c003）返回 errno !== 0 → 该调用点完全不看 errno：直接把 res.data 当空对象、homeVideoList 置空，并照常把 showHomeVideoVis 置 true 打开「首页视频设置」弹窗——弹窗照开、视频下拉为空，也不弹任何错误提示。（`src/views/publish/album/chamberAlbum.vue#L321-L334`）
- **边界/异常**：请求在 HTTP 层失败（网络异常/超时/5xx：axios 响应拦截器已弹「后台不能连接，请检查网络或联系协会易系统管理员」并 reject） → 本页所有调用点都没有 catch：getAlbumList 的 .then 不会执行，tableLoading 会一直停在 true（表格持续 loading）；getAlbumTypeList、setHomeVideo 的 .then 同样不会执行，页面自身不再有任何提示；confirmHomeVideoSet 与 online/del 的 $http.post 产生未捕获 rejection；confirmBatchTerm 是 async 函数，await 抛出的 rejection 无人捕获，弹窗保持打开且不会走 errno 分支。（`src/views/publish/album/chamberAlbum.vue#L363-L375`, `src/views/publish/album/chamberAlbum.vue#L281-L291`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：GET /admin/classification/getList 返回 errno !== 0 → this.$message.warning(res.errmsg) 并 return，albumTypeList 保持为空，此时「分类」下拉只剩「全部」一个选项，按分类筛选不可用（页面其余功能不受影响）。（`src/views/publish/album/chamberAlbum.vue#L482-L484`）
- **边界/异常**：删除成功且恰好命中 (index) % this.limit === 0 && this.page != 1 && index == this.albumList.length：由于 index 是删除前的 0 基下标，这只在「删的是本页第 0 行、且删后本页变空（本页原本只有 1 行）」时成立 → 命中时先把 page-- 回退一页，再 count-- 并调用 getAlbumList() 重拉（删除后始终整表刷新，而不是只做本地移除）；而删掉满页的最后一行（index = limit-1，index % limit != 0）不会触发 page--，仍留在当前页重拉，此时该页可能变空但页码不回落。（`src/views/publish/album/chamberAlbum.vue#L414-L422`）
- **边界/异常**：相册类型为视频(2)/视频号(3)/音频(4) 的行 → 「评论」按钮因 v-if="scope.row.type === 1" 不渲染；即便通过其它方式调用 comment()，方法内 if (row.type === 1) 也不成立，不会跳转 /new/albumCommentsList。（`src/views/publish/album/chamberAlbum.vue#L135-L137`, `src/views/publish/album/chamberAlbum.vue#L439-L449`）
- **边界/异常**：行 publishStatus !== 1（未上线） → 状态列不渲染「已上线」链接与「通知」图标（两处都要求 publishStatus === 1），只显示橙色「未上线」文本，该行既不能从状态列设置发布终端，也不能发短信通知。（`src/views/publish/album/chamberAlbum.vue#L119-L130`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：水印设置与批量表格交互委托给共享组件：water-img-set 的 clickImgSet 内部先调 src/api/chamber.js#globalConfig 拉配置再开窗、保存走 updateGlobalConfig（2 个内部接口）；xhy-table 的批量区显隐、勾选状态与列渲染由组件内部实现（本页只提供 #batch 与 #column 插槽），其内部细节未在本页叙述展开。（`src/views/publish/album/chamberAlbum.vue#L69-L146`）
- **[runtime_dependent]**（`refId=None`）：mixin（src/common/mixin.js）在 data() 阶段用 getLocal('branchId') / getLocal('haveBranch') 读取本地存储，直接决定「默认本会」下拉与「所属」列是否渲染、以及列表请求是否附加 branchId；该取值来自登录会话写入的本地存储，静态切片无法判定具体值，因此这些分支在运行时才确定。（`src/common/mixin.js#L25-L26`, `src/views/publish/album/chamberAlbum.vue#L11-L17`, `src/views/publish/album/chamberAlbum.vue#L356-L357`）
