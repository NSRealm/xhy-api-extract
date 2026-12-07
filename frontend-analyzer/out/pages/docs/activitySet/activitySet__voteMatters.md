# `/activitySet/voteMatters` — 活动管理 > 表决事项

- **`pageId`**：`activitySet__voteMatters` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/activity/resolve/voteMatters.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2269-L2276`

## 一、页面概览

该页面为「活动管理 / 表决事项」管理列表页（`/activitySet/voteMatters`），左侧菜单显隐由后端 `res.path` 动态控制，路由直达仅要求登录态且不按 `res.path` 拦截。首屏根据 `query.id` 拉取表决分组下事项列表（`GET /admin/vote/list`）与全局配置（`GET /admin/chamberConfig/globalConfig`，决定是否开放「答卷」入口）；复用 `xhy-table`、`DraggedSvg`、`sort-order-update` 与 `member-import` 四个共享组件，支持按状态/关键词筛选分页、拖拽及行内修改排序（`POST /admin/vote/move`）、批量删除（`POST /admin/vote/batchDelete`）、导入表决事项、导出表决结果（`GET /admin/vote/exportList`），并可跳转 `/notice/msgSend`、`/activitySet/resolveResList`、`/activitySet/resolveRes`（脚本亦保留单项删除、上下线与二维码生成方法）。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 表决事项」（`/activitySet/voteMatters`），当后端返回的菜单路径包含 `/activitySet/voteMatters` 时在左侧导航可见；常规业务由「议事表决」（`/activitySet/resolveList`）点击「表决事项」携带 `id` 与 `matterName` 跳转进入。
- **URL 参数**：`id`（query）：议事表决分组 ID，赋值 `voteGroupId` 并作为列表、导入、导出及创建/编辑表决参数；缺失时 `created` 直接 `return`，不发起初始化请求。；`matterName`（query）：表决分组名称，赋值 `voteGroupName` 显示于页面左上角。；另读取 `this.$route.meta && this.$route.meta.readonly` 决定只读模式 `readonly`（本路由未设置 `meta.readonly`，默认为可编辑；任职投票结果等复用路由通过 `meta.readonly` 切只读，不从 URL query 读取以防篡改）。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/voteMatters`） · 静态隐藏：`False`
- 静态路由未设置 `meta.hidden`，由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/activitySet/voteMatters` 动态决定左侧菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按 `res.path` 拦截 URL 直达，仅按 `whiteList`/登录态/`meta.adminPerm`/`proRouter` 控制，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 当 `v-if="!readonly"` 成立时显示「创建表决」按钮、下拉项「导入表决事项」、表格底部「批量删除」按钮、多选勾选列、拖拽图标列（`DraggedSvg`）、行内排序编辑组件（`sort-order-update`，只读时 `v-else` 显示 `scope.$index + 1`）以及操作列「编辑」按钮；`mounted` 中仅在 `!this.readonly` 时启用拖拽排序。
- 「最终结果」列按状态分支渲染：`v-if="row.status === 0 || row.status === 1"` 显示橙色「待定」，`v-else-if="row.status === -1"` 显示红色「未通过」，`v-else-if="row.status === 2"` 显示绿色「已通过」。
- 操作列「答卷」按钮仅在 `v-if="openShowNote"`（由 `GET /admin/chamberConfig/globalConfig` 返回的 `data.showVoteAnswer` 决定）成立时显示；「表决统计」按钮始终显示。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：8 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 8 个后端接口均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：当 Vuex `pageCommonState[this.$route.fullPath]` 存在缓存时 → 通过 `tableMixins` 嵌套的 `pageStateMixin` 恢复先前缓存的 `page`、`size` 与 `scrollTopMixin` 滚动位置。；结果：从下级详情或编辑页返回时保持分页与表格滚动位置。 （证据：`src/views/activity/resolve/voteMatters.vue#L130`, `src/views/activity/resolve/voteMatters.vue#L163`, `src/common/mixins/tableMixins.js#L1-L21`）
2. **[created]** 条件：仅在 `this.$route.query.id` 存在时（`if (!id) return`） → 写入 `voteGroupId`、`voteGroupName` 与 `readonly`，调用 `getList()` 请求 `getResolveList` 拉取该分组的表决事项分页数据，同时调用 `getOpenShowNote()` 请求 `globalConfig` 读取协会是否开放查看表决答卷开关 `showVoteAnswer`。（覆盖 `callId`: activitySet__voteMatters__c004__getResolveList, activitySet__voteMatters__c003__globalConfig）；结果：更新表格 `list`、`total` 与 `openShowNote`，并在渲染后通过 `tableScrollMixin` 还原滚动高度。 （证据：`src/views/activity/resolve/voteMatters.vue#L162-L172`, `src/views/activity/resolve/voteMatters.vue#L238-L267`）
3. **[mounted]** 条件：无条件计算高度并绑定滚动监听；仅在 `!this.readonly` 时初始化行拖拽排序 → 注册 `window.onresize` 动态计算 `tableHeight`，绑定 `listenerScrollMixin` 记录表格滚动距离；在非只读模式下执行 `initializeSortable()`，调用 `initDraggableUtil` 并将 `voteUpdateSortSameGroup` 传入拖拽排序工具（表格内使用 `DraggedSvg` 作为拖拽图标列）。；结果：非只读模式下支持整行拖拽调整同组表决事项排序（销毁前重置 `window.onresize`）。 （证据：`src/views/activity/resolve/voteMatters.vue#L44`, `src/views/activity/resolve/voteMatters.vue#L158-L160`, `src/views/activity/resolve/voteMatters.vue#L173-L187`）

## 四、用户核心交互流

### 按状态与关键词筛选及分页查询表决事项（`filter_search_and_paginate_matters`）
- **触发入口**：`状态下拉框 / 搜索表决事项输入框 / 底部分页器` / `@change="handleStatusChange" / @input="search" / @size-change="handleSizeChange" / @current-change="handleCurrentChange"`（`src/views/activity/resolve/voteMatters.vue#L8-L18`, `src/views/activity/resolve/voteMatters.vue#L93-L97`）
- **前置条件**：状态筛选支持 `''`（全部）、`0`（待表决）、`1`（表决中）、`2`（已通过）、`-1`（未通过）；关键词输入带防抖 `debounce`。
  1. 条件：切换状态、输入关键词（防抖后）、修改每页条数或翻页时 → 筛选或变更页大小时重置 `page = 1`，随后调用 `getList()` 发起 `getResolveList` 请求。（`callId`: activitySet__voteMatters__c004__getResolveList） → 结果：刷新表格数据与总数显示。 （`src/views/activity/resolve/voteMatters.vue#L244-L276`, `src/views/activity/resolve/voteMatters.vue#L369-L372`）

### 通过行内排序组件或拖拽调整表决事项排序（`update_matter_sort_order`）
- **触发入口**：`序号列行内排序编辑（sort-order-update） / 拖拽列（DraggedSvg）` / `@updateSortOrderRequest="e => updateSortOrderRequest(scope.row, e)" / initDraggableUtil`（`src/views/activity/resolve/voteMatters.vue#L44-L51`, `src/views/activity/resolve/voteMatters.vue#L182-L187`）
- **前置条件**：`!readonly` 成立（非只读模式）。
  1. 条件：在 `sort-order-update` 中提交新序号或完成行拖拽后 → 调用 `updateSortOrderRequest(row, that)`，携带 `shId`、`sortOrder`、`id`、`title` 请求 `voteUpdateSortSameGroup`。（`callId`: activitySet__voteMatters__c002__voteUpdateSortSameGroup） → 结果：按 `res.errno === 0` 提示成功或警告；成功时退出行内编辑态并调用 `getList()` 刷新排序结果。 （`src/views/activity/resolve/voteMatters.vue#L219-L231`）

### 勾选并批量删除表决事项（`batch_delete_vote_matters`）
- **触发入口**：`批量删除` / `@click="batchDelete"`（`src/views/activity/resolve/voteMatters.vue#L37-L41`）
- **前置条件**：`!readonly` 成立且已勾选至少一条记录（`selectedRowList.length > 0`），并在确认弹窗中点击「确定」。
  1. 条件：通过非空勾选校验并确认 `$confirm('确认删除选中的记录?')` 后 → 调用 `batchDeleteVote({ ids: selectedRowList.map(row => row.id).join(',') })` 批量删除选中表决事项。（`callId`: activitySet__voteMatters__c001__batchDeleteVote） → 结果：提示「删除成功」，清空表格勾选项与 `selectedRowList` 并调用 `getList()` 刷新列表。 （`src/views/activity/resolve/voteMatters.vue#L189-L217`）

### 通过更多操作导入表决事项或导出表决结果（`import_or_export_vote_matters`）
- **触发入口**：`更多操作 -> 导入表决事项 / 导出表决结果` / `@command="handleCommand"`（`src/views/activity/resolve/voteMatters.vue#L21-L29`, `src/views/activity/resolve/voteMatters.vue#L99-L104`）
- **前置条件**：「导入表决事项」仅在 `v-if="!readonly"` 成立时显示；「导出表决结果」始终可用。
  1. 条件：选择 `command === 'import'` 时 → 调用 `this.$refs['vote-import'].clickImport()` 打开共享导入组件 `member-import`（`importType="voteMatter"`、`voteMatterId=voteGroupId`），导入成功触发 `@importSuccess="getList"` 刷新列表。 → 结果：进入表决事项批量导入弹窗，导入完成后自动刷新事项列表。 （`src/views/activity/resolve/voteMatters.vue#L99-L104`, `src/views/activity/resolve/voteMatters.vue#L374-L388`）
  2. 条件：选择 `command === 'export'` 时 → 执行 `handleExport()`，携带当前 `keyword`、`groupId`、`status` 调用 `exportVoteResults` 获取导出文件地址。（`callId`: activitySet__voteMatters__c008__exportVoteResults） → 结果：若返回非空链接则通过 `window.location.href = res` 触发浏览器下载；抛错时提示「导出失败」。 （`src/views/activity/resolve/voteMatters.vue#L379-L381`, `src/views/activity/resolve/voteMatters.vue#L390-L403`）

### 跳转创建/编辑表决、查看答卷、表决统计或返回上一页（`navigate_create_edit_answers_stats_or_return`）
- **触发入口**：`创建表决 / 编辑 / 答卷 / 表决统计 / 返 回` / `@click="add()" / @click.stop="update(row , 10)" / @click.stop="goResolveResList(row)" / @click.stop="goResolveRes(row)" / @click="returnBack()"`（`src/views/activity/resolve/voteMatters.vue#L19`, `src/views/activity/resolve/voteMatters.vue#L31`, `src/views/activity/resolve/voteMatters.vue#L83-L85`）
- **前置条件**：「创建表决」与「编辑」仅在 `!readonly` 时显示；「答卷」仅在 `openShowNote` 为真时显示。
  1. 条件：点击「创建表决」或行内「编辑」时 → 跳转至 `/notice/msgSend`：创建传 `msgType=51, sendState=10, voteGroupId`；编辑额外传 `id: row.id` 与 `sendState=10`。 → 结果：进入消息/表决发布编辑页新建或修改该表决事项。 （`src/views/activity/resolve/voteMatters.vue#L330-L343`）
  2. 条件：点击行内「答卷」时 → 调用 `goResolveResList(row)` 跳转至 `/activitySet/resolveResList`，传入 `id`、`title`、`status`。 → 结果：进入表决答卷明细页。 （`src/views/activity/resolve/voteMatters.vue#L292-L301`）
  3. 条件：点击行内「表决统计」时 → 调用 `goResolveRes(row)` 跳转至 `/activitySet/resolveRes`，传入 `id`、`title`、`status`、`deployStatus: row.deployStatus * 1`。 → 结果：进入表决统计结果页。 （`src/views/activity/resolve/voteMatters.vue#L279-L289`）
  4. 条件：点击顶部「返 回」时 → 调用 `src/common/mixin.js` 的 `returnBack()` 关闭页签并返回上一页。 → 结果：返回来源页面。 （`src/views/activity/resolve/voteMatters.vue#L31`, `src/common/mixin.js#L423-L426`）

### 脚本保留的单条删除、上下线切换与二维码生成逻辑（`retained_single_delete_online_and_qrcode_methods`）
- **触发入口**：`模板已注释/无活跃入口（脚本保留方法 del / changeOnline / getQrCode）` / `del(row) / changeOnline(row) / getQrCode(item) -> getListCode(item)`（`src/views/activity/resolve/voteMatters.vue#L68-L79`, `src/views/activity/resolve/voteMatters.vue#L86`, `src/views/activity/resolve/voteMatters.vue#L304-L327`, `src/views/activity/resolve/voteMatters.vue#L345-L367`）
- **前置条件**：当前模板中单条「删除」按钮（第 86 行）与「表决二维码」列（第 68-79 行）处于注释状态，`changeOnline` 亦无模板入口；以下仅描述脚本中保留的方法行为。
  1. 条件：若调用 `del(row)` 并确认不可恢复 `$confirm` 弹窗 → 调用 `resolveDelete(row.id)` 删除单条表决事项，成功时用 `delUpdatePage` 校正页码并刷新列表。（`callId`: activitySet__voteMatters__c005__resolveDelete） → 结果：提示操作结果并在成功后刷新列表。 （`src/views/activity/resolve/voteMatters.vue#L304-L318`）
  2. 条件：若调用 `changeOnline(row)` 并确认上下线 `$confirm` 弹窗 → 调用 `resolveOnline({ online: !row.online }, row.id)` 切换表决上下线状态。（`callId`: activitySet__voteMatters__c006__resolveOnline） → 结果：提示操作结果并在 `res.errno === 0` 时重新拉取列表。 （`src/views/activity/resolve/voteMatters.vue#L321-L327`）
  3. 条件：若调用防抖方法 `getQrCode(item)` 且 `item.id` 非空 → 执行 `getListCode(item)` 提示勿频繁点击并调用 `getQrCode({ id: voteId })` 获取表决二维码回填 `item.qrCode`，并在 3000ms 后触发一次 `getList()` 刷新。（`callId`: activitySet__voteMatters__c007__getQrCode） → 结果：生成二维码并在 3 秒定时器后刷新表格数据。 （`src/views/activity/resolve/voteMatters.vue#L345-L367`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__voteMatters__c001__batchDeleteVote` | 批量删除 | `POST /admin/vote/batchDelete` | `d067eb372da771a70b474ae3d8076e7f92bb299b76f3408ca391563fca47dce5` | if (!this.selectedRowList.length) { return this.$message.warning('请选择要删除的记录'); } | `src/views/activity/resolve/voteMatters.vue#L208` |
| `activitySet__voteMatters__c002__voteUpdateSortSameGroup` | updateSortOrderRequest | `POST /admin/vote/move` | `68e6aacd9ac347dbcff16906b74d28e4829c9005cccb2307508539d88661acc2` | - | `src/views/activity/resolve/voteMatters.vue#L220-L225` |
| `activitySet__voteMatters__c003__globalConfig` | getOpenShowNote | `GET /admin/chamberConfig/globalConfig` | `c74ce41a7914b00ea3ed122f9cda336b7918befc211c639d58d2204ac9f20fd0` | - | `src/views/activity/resolve/voteMatters.vue#L239` |
| `activitySet__voteMatters__c004__getResolveList` | 初始化/加载 | `GET /admin/vote/list` | `1857d9fea35489fce6f7e016858bbbb6b93f4e6a6da7a0939255adb53ba1b70a` | - | `src/views/activity/resolve/voteMatters.vue#L260` |
| `activitySet__voteMatters__c005__resolveDelete` | del | `POST /admin/vote/{*}/delete` | `0d839576dd7c4d11afccc9a2f9bf6e377c727429bf7f8d9ce58105050830439d` | - | `src/views/activity/resolve/voteMatters.vue#L308` |
| `activitySet__voteMatters__c006__resolveOnline` | changeOnline | `POST /admin/vote/{*}/online` | `746b6b25de97eb34eaaf02b5692800517fd263e035c92f6897b83ce0e64d6e2e` | - | `src/views/activity/resolve/voteMatters.vue#L323` |
| `activitySet__voteMatters__c007__getQrCode` | getListCode | `GET /admin/vote/genQrCode` | `e96a3901a4130856f2b9472bba2008096279ddf95deaa523a19b22c8b4d74041` | - | `src/views/activity/resolve/voteMatters.vue#L351-L353` |
| `activitySet__voteMatters__c008__exportVoteResults` | handleExport | `GET /admin/vote/exportList` | `3d7812a146ba236a3f23101585637e801150b0408e7a992cbfd54c1f9ee4b674` | - | `src/views/activity/resolve/voteMatters.vue#L392-L396` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__voteMatters__c003__globalConfig` | `data.showVoteAnswer` | `showVoteAnswer` | 是 | - | `src/views/activity/resolve/voteMatters.vue#L240` |
| `activitySet__voteMatters__c004__getResolveList` | `data.list` | `list` | 是 | - | `src/views/activity/resolve/voteMatters.vue#L263` |
| `activitySet__voteMatters__c004__getResolveList` | `data.total` | `total` | 是 | - | `src/views/activity/resolve/voteMatters.vue#L264` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
  - `comp__components__column__DraggedSvg`（`src/components/column/DraggedSvg.vue`，确定性：`conditional`）
  - `comp__components__util__sortOrderUpdate`（`src/components/util/sortOrderUpdate.vue`，确定性：`conditional`）
  - `comp__components__memberImport__memberImport`（`src/components/memberImport/memberImport.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `activitySet__resolveRes`（参数：id, title, status, deployStatus，`src/views/activity/resolve/voteMatters.vue#L280-L288`）
  - `push` → `activitySet__resolveResList`（参数：id, title, status，`src/views/activity/resolve/voteMatters.vue#L293-L300`）
  - `push` → `notice__msgSend`（参数：msgType, sendState, voteGroupId，`src/views/activity/resolve/voteMatters.vue#L331-L334`）
  - `push` → `notice__msgSend`（参数：msgType, id, voteGroupId, sendState，`src/views/activity/resolve/voteMatters.vue#L339-L342`）

## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/vote/batchDelete | POST /admin/vote/move | POST /admin/vote/{*}/delete | POST /admin/vote/{*}/online`：批量删除、同组排序调整以及脚本保留的单条删除与上下线状态切换。（`src/views/activity/resolve/voteMatters.vue#L208`, `src/views/activity/resolve/voteMatters.vue#L220-L225`, `src/views/activity/resolve/voteMatters.vue#L308`, `src/views/activity/resolve/voteMatters.vue#L323`）
- **[shared_component_open]** `comp__components__memberImport__memberImport`：点击「导入表决事项」通过 `this.$refs['vote-import'].clickImport()` 打开批量导入弹窗。（`src/views/activity/resolve/voteMatters.vue#L99-L104`, `src/views/activity/resolve/voteMatters.vue#L385-L388`）
- **[file_export]** `GET /admin/vote/exportList`：按当前筛选条件导出表决结果，通过 `window.location.href = res` 触发下载。（`src/views/activity/resolve/voteMatters.vue#L390-L403`）
- **[route_navigation]** `notice__msgSend | activitySet__resolveResList | activitySet__resolveRes`：支持跳转消息/表决编辑页 `/notice/msgSend`、表决答卷页 `/activitySet/resolveResList` 与表决统计页 `/activitySet/resolveRes`。（`src/views/activity/resolve/voteMatters.vue#L279-L301`, `src/views/activity/resolve/voteMatters.vue#L330-L343`）
- **[vuex_write]** `PAGE_COMMON_STATE`：通过 `tableMixins` / `pageStateMixin` 缓存分页 `page`、`size` 及 `scrollTopMixin`。（`src/views/activity/resolve/voteMatters.vue#L130`, `src/views/activity/resolve/voteMatters.vue#L163`, `src/common/mixins/tableMixins.js#L17-L21`）

- **边界/异常**：路由缺少 `query.id` → `created()` 直接 `return`，不请求表决列表与全局配置，页面表格为空。（`src/views/activity/resolve/voteMatters.vue#L164-L171`）
- **边界/异常**：未勾选任何行即点击「批量删除」 → `batchDelete()` 弹出「请选择要删除的记录」警告并提前返回，不调用删除接口。（`src/views/activity/resolve/voteMatters.vue#L196-L199`）
- **边界/异常**：模板中单项「删除」按钮、二维码列与上下线触发入口已被注释或未绑定 → 页面仅保留 `del`、`changeOnline`、`getQrCode`/`getListCode` 脚本方法，当前界面实际删除能力通过「批量删除」完成。（`src/views/activity/resolve/voteMatters.vue#L68-L79`, `src/views/activity/resolve/voteMatters.vue#L86`, `src/views/activity/resolve/voteMatters.vue#L304-L367`）
- **边界/异常**：`batchDeleteVote` 返回非 0 业务码（Promise 正常 resolve） → `batchDelete()` 未检查返回对象的 `res.errno`，直接提示「删除成功」并清空勾选刷新列表。（`src/views/activity/resolve/voteMatters.vue#L208-L213`）

## 八、待核实项与不确定性

- 无显式不确定项。
