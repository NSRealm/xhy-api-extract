# `/activitySet/voteOptionList` — 活动管理 > 选项列表

- **`pageId`**：`activitySet__voteOptionList` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/vote/voteOptionList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2133-L2141`

## 一、页面概览

该页面为「活动管理 / 选项列表」投票题目选项管理页（`/activitySet/voteOptionList`），静态路由标记 `meta.hidden: true` 不在左侧菜单展示，路由直达仅要求登录态且不按 `res.path` 拦截。首屏根据 `query.id` 拉取题目详情与分页选项列表（`GET /admin/questionnaire/questionDetail`），通过 `pageStateMixin` 缓存分页状态，支持行内点击修改排序号（`POST /admin/questionnaire/updateOptionSort`）、删除选项（`POST /admin/questionnaire/deleteOption`）、跳转 `/activitySet/optionUpdata` 新增或编辑选项及返回上一页，并挂载共享预览组件 `question-preview`（`comp__components__questionPreview__index`）。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 选项列表」（`/activitySet/voteOptionList`），因静态路由配置 `meta.hidden: true` 不展示在左侧导航栏，通常由上游投票题目管理页携带 `query.id` 跳转进入。
- **URL 参数**：`id`（query）：投票题目 ID，赋值 `this.id`，用于查询题目及选项分页列表，并作为 `questionId` 传递给选项新增/编辑页；缺失时 `created` 不发起列表请求。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/voteOptionList`） · 静态隐藏：`True`
- 静态路由已配置 `meta.hidden: true`，默认不在左侧导航菜单展示；同时位于 `asyncRouterMap`，由 `getAddRoute` 结合后端 `res.path`（`/activitySet/voteOptionList`）计算显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按 `res.path` 拦截 URL 直达，仅按 `whiteList`/登录态/`meta.adminPerm`/`proRouter` 控制，已登录管理员可直接通过 URL 访问。

### 2.3 页内控件门控（`uiElementGuards`）
- 序号列行内编辑切换：当 `v-if="updateSortOrderObj.optionId === scope.row.id"` 成立时渲染聚焦输入框 `<el-input>`，否则 `v-else` 渲染可点击文本 `{{ scope.row.sortOrder }}`。
- 配图列仅在 `v-if="scope.row.thumbImg"` 成立时渲染经 `cosW(100)` 缩放且支持大图预览的 `<el-image>`。
- 顶部「添加选项」「返 回」与行内「编辑」「删除」按钮无额外 `v-perm` 或状态禁用门禁。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 3 个后端接口均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：当 Vuex `pageCommonState[this.$route.fullPath]` 中存在缓存状态时 → `pageStateMixin` 恢复此前保存的 `page` 与 `size`（组件销毁时按 `needSetDataKeyMixin = ['page', 'size']` 写回 Vuex `PAGE_COMMON_STATE`）。；结果：从选项编辑页返回后保持原分页位置。 （证据：`src/views/activity/vote/voteOptionList.vue#L69`, `src/views/activity/vote/voteOptionList.vue#L133`, `src/common/pageStateMixin.js#L10-L40`）
2. **[created]** 条件：仅在 `this.$route.query.id` 存在时（`this.id && this.getOptionList()`） → 调用 `getOptionList()`，携带 `shId`、`id`、`page`、`size` 请求 `questionDetail` 拉取题目详情及分页选项数据；同时模板挂载共享预览组件 `question-preview`（默认 `previewObj.vis = false`）。（覆盖 `callId`: activitySet__voteOptionList__c002__questionDetail）；结果：回填 `form`（`id`、`questionTitle`、`questionType`）、表格 `optionList` 与总数 `total`。 （证据：`src/views/activity/vote/voteOptionList.vue#L56`, `src/views/activity/vote/voteOptionList.vue#L132-L136`, `src/views/activity/vote/voteOptionList.vue#L179-L201`）

## 四、用户核心交互流

### 行内点击修改投票选项排序号（`inline_update_option_sort_order`）
- **触发入口**：`序号列数值 -> 输入框失焦或回车` / `@click="updateSortOrder(scope.row)" -> @input="sortOrderInput" -> @blur="confirmSortOrder" / @keyup.enter.native="$event.target.blur()"`（`src/views/activity/vote/voteOptionList.vue#L16-L26`）
- **前置条件**：输入内容会被 `sortOrderInput` 实时过滤掉非数字、负数与小数点；提交前 `updateSortOrderObj.sortOrder` 不能为空且与原 `item.sortOrder` 不同。
  1. 条件：点击序号进入行内编辑，修改为非空且不同于原值的排序号并失焦/回车时 → 执行 `confirmSortOrder()`，携带 `updateSortOrderObj`（含 `optionId`、`shId`、`sortOrder`）调用 `updateOptionSort`。（`callId`: activitySet__voteOptionList__c001__updateOptionSort） → 结果：根据 `res.errno === 0` 展示成功或警告提示；成功时退出编辑态（清空 `optionId`）并重新调用 `getOptionList()` 刷新排序。 （`src/views/activity/vote/voteOptionList.vue#L140-L177`）
  2. 条件：仅在 `updateOptionSort` 返回 `res.errno === 0` 时 → 重新执行 `getOptionList()` 拉取最新选项分页列表。（`callId`: activitySet__voteOptionList__c002__questionDetail） → 结果：表格按最新排序重新渲染。 （`src/views/activity/vote/voteOptionList.vue#L172-L175`）

### 分页切换浏览选项列表（`paginate_option_list`）
- **触发入口**：`底部分页器` / `@current-change="getOptionList" / @size-change="handleSizeChange"`（`src/views/activity/vote/voteOptionList.vue#L52-L54`）
- **前置条件**：分页器支持按 `pageSizeArrayMixin` 调整每页条数及翻页。
  1. 条件：切换页码（`getOptionList`）或调整每页条数（`handleSizeChange` 先重置 `page = 1`）时 → 调用 `getOptionList()` 请求 `questionDetail`。（`callId`: activitySet__voteOptionList__c002__questionDetail） → 结果：刷新表格中的选项列表与总数。 （`src/views/activity/vote/voteOptionList.vue#L179-L201`, `src/views/activity/vote/voteOptionList.vue#L252-L255`）

### 删除投票选项（`delete_vote_option`）
- **触发入口**：`删除` / `@click.stop="del(scope.row, scope.$index)"`（`src/views/activity/vote/voteOptionList.vue#L47`）
- **前置条件**：用户在 `$confirm('确认删除此选项？ 删除后可能导致投票统计数据错误!')` 弹窗中点击确定。
  1. 条件：确认删除弹窗后 → 调用 `deleteOption({ shId, optionId: row.id })` 删除目标选项。（`callId`: activitySet__voteOptionList__c003__deleteOption） → 结果：根据 `res.errno === 0` 展示成功或警告提示；成功时刷新选项列表。 （`src/views/activity/vote/voteOptionList.vue#L222-L236`）
  2. 条件：仅在 `deleteOption` 返回 `res.errno === 0` 时 → 调用 `getOptionList()` 重新拉取选项列表。（`callId`: activitySet__voteOptionList__c002__questionDetail） → 结果：列表与选项总数同步更新。 （`src/views/activity/vote/voteOptionList.vue#L231-L233`）

### 跳转新增/编辑投票选项或返回上一页（`navigate_add_edit_option_or_return`）
- **触发入口**：`添加选项 / 编辑 / 返 回` / `@click="add()" / @click.stop="update(scope.row)" / @click="returnParentPage()"`（`src/views/activity/vote/voteOptionList.vue#L10-L11`, `src/views/activity/vote/voteOptionList.vue#L46`）
- **前置条件**：页面已渲染顶部操作区与表格行。
  1. 条件：点击「添加选项」或行内「编辑」时 → 调用 `this.$router.push` 跳转至 `/activitySet/optionUpdata`：新增携带 `questionId: this.id`，编辑携带 `questionId: this.id` 与 `id: row.id`。 → 结果：进入投票选项表单页创建或修改选项内容与配图。 （`src/views/activity/vote/voteOptionList.vue#L203-L220`）
  2. 条件：点击「返 回」时 → 执行 `returnParentPage()` 关闭当前标签页并调用 `this.$router.go(-1)`。 → 结果：返回上级页面。 （`src/views/activity/vote/voteOptionList.vue#L247-L250`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__voteOptionList__c001__updateOptionSort` | confirmSortOrder | `POST /admin/questionnaire/updateOptionSort` | `879f541ae7d1ff1355ff23ec220f5faa7f7cee14fd5e94df431765d5d8ae2e25` | if (!this.updateSortOrderObj.sortOrder) { return this.$message.warning('请输入正确的排序号！'); } ; if (item.sortOrder === this.updateSortOrderObj.sortOrder) { this.updateSortOrderObj.opt... | `src/views/activity/vote/voteOptionList.vue#L170` |
| `activitySet__voteOptionList__c002__questionDetail` | getOptionList | `GET /admin/questionnaire/questionDetail` | `60ce23dd82d75dd0cfd8ed02c343dc8f4cea2ffee9f34974fc2103e634c1eb62` | - | `src/views/activity/vote/voteOptionList.vue#L180-L185` |
| `activitySet__voteOptionList__c003__deleteOption` | 删除 | `POST /admin/questionnaire/deleteOption` | `f39a966eb65cba9f47a9b0d3f674bd7347cd4e2722d0533c3dab8b8bc29a0558` | - | `src/views/activity/vote/voteOptionList.vue#L226-L229` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__questionPreview__index`（`src/components/questionPreview/index.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `push` → `activitySet__optionUpdata`（参数：questionId，`src/views/activity/vote/voteOptionList.vue#L204-L209`）
  - `push` → `activitySet__optionUpdata`（参数：questionId, id，`src/views/activity/vote/voteOptionList.vue#L213-L219`）
  - `go` → `-1`（参数：无，`src/views/activity/vote/voteOptionList.vue#L249`）

## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/questionnaire/updateOptionSort | POST /admin/questionnaire/deleteOption`：修改选项排序号或删除指定投票选项。（`src/views/activity/vote/voteOptionList.vue#L170-L176`, `src/views/activity/vote/voteOptionList.vue#L226-L234`）
- **[route_navigation]** `activitySet__optionUpdata`：点击「添加选项」或「编辑」跳转至 `/activitySet/optionUpdata`。（`src/views/activity/vote/voteOptionList.vue#L204-L219`）
- **[shared_component_open]** `comp__components__questionPreview__index`：页面挂载共享组件 `question-preview`，脚本保留 `preview()` 方法用于将 `previewObj.vis` 置为 `true`。（`src/views/activity/vote/voteOptionList.vue#L56`, `src/views/activity/vote/voteOptionList.vue#L239-L245`）
- **[vuex_write]** `PAGE_COMMON_STATE`：通过 `pageStateMixin` 缓存分页 `page` 与 `size`。（`src/views/activity/vote/voteOptionList.vue#L69`, `src/views/activity/vote/voteOptionList.vue#L133`）

- **边界/异常**：行内修改排序号为空、为 `'0'` 或未变化 → `!this.updateSortOrderObj.sortOrder` 时提示「请输入正确的排序号！」（注意 `0` 也会被判空）；与原值相同时直接退出编辑态不发请求。（`src/views/activity/vote/voteOptionList.vue#L158-L168`）
- **边界/异常**：共享组件 `question-preview` 与脚本方法 `preview()` 无活跃模板触发按钮 → `<question-preview>` 虽挂载于模板第 56 行，但模板未绑定点击入口，常规交互不会主动打开预览弹窗。（`src/views/activity/vote/voteOptionList.vue#L56`, `src/views/activity/vote/voteOptionList.vue#L239-L245`）
- **边界/异常**：删除确认弹窗点击取消 → `this.$confirm(...).then(...)` 未追加 `.catch()`，取消时会产生未捕获的 Promise rejection，但不调用删除接口。（`src/views/activity/vote/voteOptionList.vue#L223-L235`）

## 八、待核实项与不确定性

- 无显式不确定项。
