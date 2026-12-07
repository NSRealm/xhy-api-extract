# `/activitySet/optionUpdata` — 活动管理 > 编辑选项

- **`pageId`**：`activitySet__optionUpdata` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/vote/optionUpdata.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2142-L2150`

## 一、页面概览

该页面为「活动管理 / 编辑选项」投票选项编辑页（`/activitySet/optionUpdata`），静态配置了 `meta.hidden: true` 隐藏于左侧菜单，路由守卫不按 `res.path` 拦截 URL 直达，仅校验登录态。进入页面时读取路由 query 参数 `questionId`（投票题目 ID）与可选 `id`（选项 ID），编辑态调用 `GET /admin/questionnaire/optionDetail` 拉取选项详情并借助 `fullTask.getHtmlStr` 加载富文本内容；页面集成共享组件 `Editor`（135 富文本编辑器）与 `choose-pic`（带裁剪的图片选择器），点击「保 存」经 `fullTask.setCosUrl` 转存富文本后调用 `POST /admin/questionnaire/saveOptionSingle` 保存并返回；此外脚本内保留了未绑定模板入口的历史残留方法 `reduction()`（调用 `GET /admin/member/service/type/detail`）。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 编辑选项」（`/activitySet/optionUpdata`），静态隐藏于左侧导航栏，通常由投票选项管理页携带 `?questionId=<题目ID>`（编辑时附带 `&id=<选项ID>`）跳转进入。
- **URL 参数**：`query.questionId`：必填，所属投票题目 ID；缺失时初始化不拉取详情且点击保存直接返回。；`query.id`：选填，投票选项 ID；存在时进入编辑模式并拉取选项详情，缺省时为新建选项模式。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/optionUpdata`） · 静态隐藏：`True`
- 静态路由配置了 `meta.hidden: true`，不展示在左侧导航栏；其路径 `/activitySet/optionUpdata` 仍受 `getAddRoute` 后端 `res.path` 菜单树匹配规则管辖。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 左侧配图预览 `<el-image>` 仅在 `detailData.thumbImg` 非空时渲染。
- 左侧基础信息面板折叠按钮图标受 `v-if="!isHidden"` 切换（展开显示左箭头，折叠显示右箭头并附加 `hidden-a` 样式类）。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 3 个后端接口均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 执行 `setUeditorConfig()` 计算富文本编辑器高度 `window.innerHeight - 280`，从 `this.$route.query` 提取 `id` 与 `questionId`，同时渲染共享富文本编辑器 `Editor`（`comp__components__135Editor`）。；结果：初始化编辑器视口高度并保存路由参数到组件实例。 （证据：`src/views/activity/vote/optionUpdata.vue#L43`, `src/views/activity/vote/optionUpdata.vue#L101-L106`, `src/views/activity/vote/optionUpdata.vue#L132-L134`）
2. **[created]** 条件：仅在 `this.questionId` 非空且 `this.id` 非空时 → 执行 `getDetail()`，携带 `optionId: this.id` 与 `shId` 调用 `optionDetail` 获取投票选项详情，再通过 `fullTask.getHtmlStr(res.contentUrl || res.content)` 拉取富文本 HTML 正文。（覆盖 `callId`: activitySet__optionUpdata__c001__optionDetail）；结果：若 `res.errno === 0`，将选项标题、配图与富文本 HTML 合并写入 `detailData` 并回填到表单与 `Editor` 中；否则弹出 warning 提示。 （证据：`src/views/activity/vote/optionUpdata.vue#L106-L107`, `src/views/activity/vote/optionUpdata.vue#L123-L130`）

## 四、用户核心交互流

### 选择并裁剪选项配图（`choose_option_image`）
- **触发入口**：`选择图片` / `@click="_choosePic" / choose-pic @chooseSuccess="chooseSuccess"`（`src/views/activity/vote/optionUpdata.vue#L27`, `src/views/activity/vote/optionUpdata.vue#L53-L54`）
  1. 条件：点击「选择图片」时 → `_choosePic()` 从当前富文本 `detailData.contentUrl` 中调用 `getImgSrc` 提取候选图片列表写入 `chooseObj.list`，置 `chooseObj.vis = true` 打开共享图片选择组件 `choose-pic`（`comp__components__choosePic__index`，启用 `:needCropper="true"`、`:type="{ large: 'vote', small: 'option' }"`）。 → 结果：展示图片选择/裁剪弹窗，用户确认后触发 `chooseSuccess(res)` 将返回图片 URL 写入 `detailData.thumbImg`。 （`src/views/activity/vote/optionUpdata.vue#L111-L120`, `src/views/activity/vote/optionUpdata.vue#L178-L180`）

### 折叠左侧信息栏并编辑选项标题与富文本详情（`toggle_left_panel_and_edit_content`）
- **触发入口**：`折叠箭头按钮 / 135 富文本编辑器` / `@click="isHidden = !isHidden" / Editor v-model="detailData.contentUrl"`（`src/views/activity/vote/optionUpdata.vue#L36-L44`）
  1. 条件：无条件 → 切换 `isHidden` 控制左侧标题/配图表单区展开或收起，并在右侧共享富文本编辑器 `Editor`（`comp__components__135Editor`）中编辑选项详情正文。 → 结果：实时同步选项标题 `detailData.option` 与富文本内容 `detailData.contentUrl`。 （`src/views/activity/vote/optionUpdata.vue#L8-L12`, `src/views/activity/vote/optionUpdata.vue#L36-L44`）

### 保存投票选项并上传富文本至 COS（`save_vote_option`）
- **触发入口**：`保 存` / `@click="submit(1)"`（`src/views/activity/vote/optionUpdata.vue#L47`）
- **前置条件**：`this.questionId` 非空。；`detailData.option`（选项名称）非空且 `detailData.thumbImg`（选项配图）非空。
  1. 条件：通过 `questionId`、选项名称与选项配图必填校验后 → 组装提交参数（含 `shId`、`questionId` 及编辑态 `id`），先经 `fullTask.setCosUrl(params.contentUrl)` 将富文本 HTML 上传至 COS 获取 URL，随后调用 `saveOptionSingle(params)` 保存单个投票选项。（`callId`: activitySet__optionUpdata__c002__saveOptionSingle） → 结果：按 `res.errno === 0` 弹出成功或警告提示；保存成功后自动调用 `returnBack()` 关闭页签返回上一页。 （`src/views/activity/vote/optionUpdata.vue#L142-L161`）

### 返回上一页（`return_back`）
- **触发入口**：`返 回` / `@click="returnBack"`（`src/views/activity/vote/optionUpdata.vue#L48`）
  1. 条件：无条件 → 执行 `returnBack()`，调用 `this.$closeTagView()` 关闭当前页签并执行 `this.$router.go(-1)`。 → 结果：退回来源页面。 （`src/views/activity/vote/optionUpdata.vue#L182-L185`）

### 保留的未绑定方法 reduction（查询服务类型默认 Logo）（`legacy_unwired_serve_type_reduction`）
- **触发入口**：`无模板触发入口（脚本残留方法）` / `methods.reduction（模板未绑定）`（`src/views/activity/vote/optionUpdata.vue#L168-L176`）
- **前置条件**：该方法疑为从会员服务编辑页复制残留，当前模板没有任何按钮绑定，且其依赖的 `this.form` 未在 `data()` 中定义。
  1. 条件：仅在外部/手动调用 `reduction()` 且存在 `this.form.serviceType` 时 → 调用 `serveTypeDetail({ id: this.form.serviceType * 1 })` 查询服务类型详情并尝试将 `res.data.logo` 写入 `this.form.serviceLogo`。（`callId`: activitySet__optionUpdata__c003__serveTypeDetail） → 结果：在当前组件正常 UI 交互下不会被触发；若直接调用将因 `this.form` 为 `undefined` 抛出运行时错误。 （`src/views/activity/vote/optionUpdata.vue#L79-L99`, `src/views/activity/vote/optionUpdata.vue#L168-L176`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__optionUpdata__c001__optionDetail` | 初始化/加载 | `GET /admin/questionnaire/optionDetail` | `006deef6d6dd4ff96630e49d0d539d8c5ffabbf4f39028e268465f69ef994ed5` | - | `src/views/activity/vote/optionUpdata.vue#L124` |
| `activitySet__optionUpdata__c002__saveOptionSingle` | 保 存 | `POST /admin/questionnaire/saveOptionSingle` | `209b9d2bcb94f3ab99d00550eb1dbeed3a2797df378094ba81fff390566da05a` | if (!this.detailData.thumbImg) return this.$message.warning('请上传选项配图！') | `src/views/activity/vote/optionUpdata.vue#L155` |
| `activitySet__optionUpdata__c003__serveTypeDetail` | reduction | `GET /admin/member/service/type/detail` | `7822caa94bd322b043b2c7d33a8f4ca0012d36c026a58e68df8d2bed9ba04fd5` | - | `src/views/activity/vote/optionUpdata.vue#L169-L171` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__optionUpdata__c001__optionDetail` | `data.contentUrl` | `contentUrl` | 是 | - | `src/views/activity/vote/optionUpdata.vue#L128` |
| `activitySet__optionUpdata__c001__optionDetail` | `data.content` | `content` | 是 | - | `src/views/activity/vote/optionUpdata.vue#L128` |
| `activitySet__optionUpdata__c003__serveTypeDetail` | `data.logo` | `logo` | 是 | - | `src/views/activity/vote/optionUpdata.vue#L174` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__135Editor`（`src/components/135Editor.vue`，确定性：`confirmed`）
  - `comp__components__choosePic__index`（`src/components/choosePic/index.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/activity/vote/optionUpdata.vue#L184`）

## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/questionnaire/saveOptionSingle`：提交保存新建或修改后的投票选项标题、配图与富文本 COS 地址。（`src/views/activity/vote/optionUpdata.vue#L155-L160`）
- **[file_upload_cos]** `src/utils/fullInput.js#fullTask.setCosUrl`：保存时将 `Editor` 富文本内容通过 `fullTask.setCosUrl` 转存为 COS 链接；脚本中另保留未绑定的 `httpRequestCos` 调用 `cosUploadFile(file, 'vote', 'option')`。（`src/views/activity/vote/optionUpdata.vue#L136-L140`, `src/views/activity/vote/optionUpdata.vue#L153`）
- **[shared_component_open]** `comp__components__choosePic__index`：点击「选择图片」打开带裁剪功能的共享图片选择器 `choose-pic` 设置 `detailData.thumbImg`。（`src/views/activity/vote/optionUpdata.vue#L53-L54`, `src/views/activity/vote/optionUpdata.vue#L111-L120`）
- **[shared_component_open]** `comp__components__135Editor`：页面右侧挂载 135 富文本编辑器 `Editor` 编辑选项详情内容。（`src/views/activity/vote/optionUpdata.vue#L43`）
- **[route_navigation]** `router.go(-1)`：保存成功或点击「返 回」后关闭当前 TagView 并后退一级历史记录。（`src/views/activity/vote/optionUpdata.vue#L157-L159`, `src/views/activity/vote/optionUpdata.vue#L182-L185`）

- **边界/异常**：路由缺少 `query.questionId` → `created()` 直接 `return` 不请求详情，点击「保 存」时 `submit()` 亦静默 `return` 且无任何错误提示。（`src/views/activity/vote/optionUpdata.vue#L106`, `src/views/activity/vote/optionUpdata.vue#L143`）
- **边界/异常**：未填写选项标题或未选择选项配图时点击「保 存」 → 分别弹出 warning 提示「请输入选项名称！」或「请上传选项配图！」并拦截提交。（`src/views/activity/vote/optionUpdata.vue#L145-L146`）
- **边界/异常**：脚本残留未绑定方法 `changeType`、`reduction`、`httpRequestCos` 与 `choose` → 当前模板未绑定这些方法；其中 `changeType` 与 `reduction` 引用了未在 `data()` 声明的 `this.form` 属性，且 `reduction()` 调用的是会员服务类型接口 `serveTypeDetail`。（`src/views/activity/vote/optionUpdata.vue#L79-L99`, `src/views/activity/vote/optionUpdata.vue#L136-L140`, `src/views/activity/vote/optionUpdata.vue#L163-L176`, `src/views/activity/vote/optionUpdata.vue#L187-L189`）

## 八、待核实项与不确定性

- 无显式不确定项。
