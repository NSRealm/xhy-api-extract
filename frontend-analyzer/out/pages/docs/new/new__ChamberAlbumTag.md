# `/new/ChamberAlbumTag` — 信息发布 > 相册视频分类

- **`pageId`**：`new__ChamberAlbumTag` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/publish/album/chamberAlbumTag.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L485-L493`

## 一、页面概览

「信息发布 -> 相册视频分类」页（/new/ChamberAlbumTag）本身只有 17 行：模板仅渲染 <Tag :type="3">，把相册视频分类的列表分页、新增、编辑、删除与拖拽排序全部委托给共享组件 comp__components__tagComponents__Tag（组件内 tagMap[3] 即「相册视频分类」，created 调 classificationList、mounted 初始化拖拽排序，写操作走 addClassification/updateClassification/deleteClassification/moveTagSort）。页面自身没有任何生命周期钩子、接口调用或模板事件绑定，因此 lifecycleInit 与 userFlows 均为空数组，页面级 backendAuthSummary 为 null。它在路由表声明 meta.hidden: true，左侧菜单显隐仍由后端 res.path 动态重算，实际业务入口是相册列表页的「更多功能 -> 相册分类」。

## 二、四层权限与入口约束

- **访问入口**：由 /new/ChamberAlbum 相册列表页「更多功能 -> 相册分类」（jumpToTag -> this.$router.push({path: '/new/chamberAlbumTag'})）进入；本路由静态声明 meta.hidden: true，是否出现在左侧菜单仍由 permission.js 按后端 res.path 重算决定，已登录管理员也可直接输入 URL 访问。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/ChamberAlbumTag`） · 静态隐藏：`True`
- 本路由是 asyncRouterMap 中 /new（meta.title「信息发布」）的子路由（path: 'ChamberAlbumTag'），meta 声明 title: '相册视频分类' 与 hidden: true（staticHidden 为 true），未配置 meta.adminPerm，也不在 permission.js 的 activityHardcodedHiddenPaths 等硬编码隐藏名单内
- getAddRoute 第 42-44 行按后端下发数据重算 child.meta.hidden：本路由没有 adminPerm 分支，取 hidden = !checkPathExistence(role, '/new', '/new/ChamberAlbumTag')——后端返回该路径时该菜单项显示、未返回时隐藏；该重算只影响左侧导航显隐

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList（/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）内；beforeEach 在 whiteList 判断之后依次校验 getShId()、getAdminId()、getAuthorization()，任一为空即 next({path: '/login'})
- 登录后 ChamberDetail 拉取协会详情、getAddRoute 重算菜单并 router.addRoutes 全量注册异步路由；beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截（本路由 meta 只有 title/hidden，无 adminPerm，不会触发 /dashboard/home 重定向），不按后端菜单路径拦截 URL 直达
- 标准版裁剪函数 proRouter 依据 productNot 黑名单数组做物理裁剪，当前源码中 productNot = []（空数组），故本页不存在按产品级别的路由物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 本页模板没有任何 v-if / v-show / :disabled，页面所有元素都由共享组件 Tag.vue 按 :type="3" 的内部分支渲染：数量文案为 {{ type === 15 ? '分组' : '分类' }}数量：{{ total }}，故此处显示「分类数量」
- 「添加分类」按钮是 type !== 15 的 v-else 分支，type=3 时显示（「添加分组」只对 type===15 显示）；分类名列 label 取 tagMap[3] = 「相册视频分类」
- 「是否显示」开关列仅 type===1||type===16 渲染，故 type=3 没有该列；操作列固定提供「编辑」「删除」
- 「返回」按钮 v-if="config.returnBack"：本页未传 config，采用组件默认值 {returnBack: true}，因此返回按钮显示（点击先 $closeTagView() 再 $router.go(-1)）
- 分页器 v-if="!subCategoryEnabled"：本页未启用二级分类（默认 false），因此显示分页与拖拽排序列（showSort 默认 true）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

无首屏初始化动作。

## 四、用户核心交互流

无独立用户交互流（纯重定向、共享布局壳层或只读页面）。

## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__tagComponents__Tag`（`src/components/tagComponents/Tag.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__tagComponents__Tag`：页面实质内容全部由共享组件 Tag（tagName 为 `Tag`，以 :type="3" 渲染相册视频分类）承担：组件 created() 调 src/api/tag.js#classificationList({page, size, type: 3, shId}) 拉列表并合计 total，mounted() 调 initializeSortable() 用 initDraggableUtil 挂上 moveTagSort 实现拖拽排序；新增/编辑（addClassification / updateClassification）、删除（deleteClassification）、分页（handleSizeChange / handleCurrentChange）等交互全部在组件内部完成，本页不参与。（`src/views/publish/album/chamberAlbumTag.vue#L2`, `src/components/tagComponents/Tag.vue#L233-L238`, `src/components/tagComponents/Tag.vue#L259-L264`, `src/components/tagComponents/Tag.vue#L372-L396`）

- **边界/异常**：本页自身没有任何 apiCalls（契约 0 条）与模板事件绑定 → 全部分类读写都由挂载的共享组件 Tag 发起（classificationList / addClassification / updateClassification / deleteClassification / moveTagSort；另导入 changeIsShowStatus 供「是否显示」开关列使用，而该列仅 type===1||type===16 渲染，type=3 不会触发），页面级无直接后端接口，因此 backendAuthSummary 为 null，接口鉴权随组件内部调用链决定。（`src/views/publish/album/chamberAlbumTag.vue#L1-L13`, `src/components/tagComponents/Tag.vue#L125`, `src/components/tagComponents/Tag.vue#L28`）
- **边界/异常**：组件内 requestList 收到 errno !== 0 → this.$message.warning(res.errmsg) 后 return，tableData 与 total 不被覆盖（首次进入时表现为空表），不抛出其它异常。（`src/components/tagComponents/Tag.vue#L382-L396`）
- **边界/异常**：在组件内删除某个相册视频分类 → 先弹二次确认「您确定要删除该相册视频分类吗？删除后关联数据会丢失且不可恢复，请谨慎操作！」，确认后以 {shId, id} 调 deleteClassification；errno === 0 时用 delUpdatePage 修正页码并 requestList() 重拉，errno !== 0 只 warning 提示。（`src/components/tagComponents/Tag.vue#L266-L280`）
- **边界/异常**：新增或编辑时分类名为空，或填成「其他」 → 组件 add() 依次拦截：warning(`相册视频分类名不能为空！`) / warning(`相册视频分类名不能为 其他 ！`)，不发请求；通过后按 selectObj.id 是否存在选择 updateClassification 或 addClassification，成功才关闭弹窗并 requestList()。（`src/components/tagComponents/Tag.vue#L406-L428`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：页面只是路由壳，全部业务逻辑在共享组件 Tag.vue 内（type=3 对应 tagMap「相册视频分类」）：弹窗表单、删除二次确认、是否显示开关（type=3 不渲染该列）、拖拽排序与二维码/通知等分支均由组件内部按 type 判定，其内部交互与接口调用细节未在本页叙述展开。（`src/views/publish/album/chamberAlbumTag.vue#L1-L13`, `src/components/tagComponents/Tag.vue#L210-L229`）
