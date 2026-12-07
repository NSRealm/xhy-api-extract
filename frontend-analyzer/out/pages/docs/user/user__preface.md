# `/user/preface` — 会员管理 > 入会申请前言

- **`pageId`**：`user__preface` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/member/audit/preface.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1488-L1496`

## 一、页面概览

该页面为「会员管理 / 入会申请前言」（`/user/preface`），静态路由标记 `meta.hidden: true` 不在左侧导航展示，路由守卫不按后端菜单 `res.path` 拦截 URL 直达且无超管级别拦截。首屏自动加载当前协会的入会申请说明配置（`GET /admin/user_apply_config/getApplyDescribeDetail`）并还原三段富文本，页面通过 4 个标签页挂载 135 富文本编辑器（`Editor`，`comp__components__135Editor`）与 COS 背景图上传（`cosUploadFile`），在前言页签额外提供「示例」弹窗（`GET /admin/user_apply_config/describe/template`）可一键填充模板；提交时将富文本转存 COS 并依据 `id` 是否存在动态调用新增或更新接口持久化。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 入会申请前言」（`/user/preface`），属于静态隐藏配置页，通常从入会审核/入会配置上游页面跳转进入。
- **URL 参数**：本页面未读取路由 `query` 或 `params` 参数。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/preface`） · 静态隐藏：`True`
- 静态路由设置了 `meta.hidden: true`，因此无论后端 `res.path` 是否返回 `/user/preface`，都不会在左侧导航菜单显示。
- 无 `permission.js` 硬编码隐藏覆盖，未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接通过 URL 访问。

### 2.3 页内控件门控（`uiElementGuards`）
- 右上角「示例」按钮仅在 `activeName === 'introduction'`（入会申请前言页签）时渲染。
- 三个富文本编辑器（`editorInt`、`membershipNotice`、`editorCon`）分别通过 `v-if="activeName === 'introduction' / 'membershipNotice' / 'conclusion'"` 按激活页签条件挂载。
- 「入会申请页面背景」页签中的「删除」按钮及背景图预览 `<el-image>` 仅在 `applyImg` 非空时显示，否则展示「暂无图片」。
- 底部「下一页」按钮仅在 `activeName !== 'applyImg'` 时显示。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 4 处前端调用点全部命中后端契约（共 4 条路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 执行 `setUeditorConfig()` 计算编辑器高度（`window.innerHeight - 384`），随后调用 `getDetail()` 携带 `shId` 请求 `userApplyDescDetail` 拉取当前协会的入会申请说明详情。（覆盖 `callId`: user__preface__c002__userApplyDescDetail）；结果：若 `res.errno === 0`，回填 `id` 与 `applyImg`，并通过 `fullTask.getHtmlStr` 异步还原 `introduction`、`conclusion`、`membershipNotice` 富文本内容渲染至 `Editor`。 （证据：`src/views/member/audit/preface.vue#L119-L123`, `src/views/member/audit/preface.vue#L134-L136`, `src/views/member/audit/preface.vue#L152-L166`）
2. **[mounted]** 条件：无条件 → 启动一个 10 秒一次性 `setTimeout`，在 `$nextTick` 中将未在模板中引用的状态 `showTest` 置为 `true`。；结果：10 秒后修改内部标志 `showTest = true`，对当前 UI 无可见影响。 （证据：`src/views/member/audit/preface.vue#L115`, `src/views/member/audit/preface.vue#L125-L131`）

## 四、用户核心交互流

### 查看并一键使用入会申请前言示例模板（`preview_and_apply_preface_template`）
- **触发入口**：`示例 / 使用示例 / 取消` / `@click="caseDig" / @click="userCase()" / @click="caseVis = false"`（`src/views/member/audit/preface.vue#L4-L6`, `src/views/member/audit/preface.vue#L70-L78`）
- **前置条件**：处于「入会申请前言」页签（`activeName === 'introduction'`）时可见「示例」按钮。
  1. 条件：点击「示例」按钮时 → 执行 `caseDig()` 调用 `describe()` 拉取系统预设的入会申请前言示例 HTML。（`callId`: user__preface__c001__describe） → 结果：若 `res.errno === 0`，将 `res.data.content` 写入 `caseHtml` 并打开「入会申请示例」预览弹窗（`caseVis = true`）。 （`src/views/member/audit/preface.vue#L138-L145`）
  2. 条件：在示例弹窗中点击「使用示例」时 → 执行 `userCase()` 将 `caseHtml` 覆写至 `introduction` 并关闭弹窗（`caseVis = false`）。 → 结果：前言编辑器内容替换为示例文案。 （`src/views/member/audit/preface.vue#L75-L76`, `src/views/member/audit/preface.vue#L147-L150`）

### 编辑富文本、切换页签与上传/删除申请页背景图（`edit_tabs_and_manage_bg_image`）
- **触发入口**：`标签页切换 / 下一页 / 上传图片 / 删除` / `@click="next" / :http-request="httpRequestCos" :on-success="successApplyImg" / @click="delImg"`（`src/views/member/audit/preface.vue#L7-L63`）
- **前置条件**：「删除」按钮仅在 `applyImg` 非空时显示；「下一页」按钮在 `activeName !== 'applyImg'` 时显示。
  1. 条件：编辑前言/协议须知/结语或点击「下一页」时 → 通过 `Editor` 编辑对应 HTML 内容；点击「下一页」执行 `next()` 切换 `activeName`（`introduction -> conclusion`，其余切换至 `applyImg`）。 → 结果：切换页签并按需挂载对应富文本编辑器。 （`src/views/member/audit/preface.vue#L10-L36`, `src/views/member/audit/preface.vue#L207-L209`）
  2. 条件：在背景页签上传或删除图片时 → 上传触发 `httpRequestCos` 调用 `cosUploadFile(file, 'joinreview', 'image')` 直传 COS 并写入 `applyImg`；点击「删除」执行 `delImg()` 清空 `applyImg`。 → 结果：实时预览或清除本地背景图片地址。 （`src/views/member/audit/preface.vue#L42-L57`, `src/views/member/audit/preface.vue#L168-L184`）

### 提交保存入会申请说明或返回上一页（`save_join_preface_and_return`）
- **触发入口**：`提交 / 返回` / `@click="save" / @click="returnBack"`（`src/views/member/audit/preface.vue#L64-L65`）
- **前置条件**：无前端必填阻断。
  1. 条件：点击「提交」时 → 通过 `fullTask.setCosUrl` 将 `introduction`、`conclusion`、`membershipNotice` 上传至 COS，并按 `this.id` 是否存在动态选择 `userApplyDescUpdate`（`POST /admin/user_apply_config/updateApplyDescribe`）或 `userApplyDescAdd`（`POST /admin/user_apply_config/addApplyDescribe`）提交保存。（`callId`: user__preface__c003__userApplyDescAdd, user__preface__c004__userApplyDescUpdate） → 结果：根据 `res.errno === 0` 展示成功或警告提示。 （`src/views/member/audit/preface.vue#L185-L205`, `src/api/member.js#L475-L486`）
  2. 条件：仅在首次新增（`!this.id`）保存响应返回后 → 自动执行 `getDetail()` 调用 `userApplyDescDetail` 回填后端生成的 `id` 与最新说明数据。（`callId`: user__preface__c002__userApplyDescDetail） → 结果：同步记录 `id` 以确保后续提交走更新接口。 （`src/views/member/audit/preface.vue#L203`, `src/views/member/audit/preface.vue#L152-L166`）
  3. 条件：点击「返回」按钮时 → 调用混入 `mixin.js` 的 `returnBack()` 关闭当前标签页并回退至上一路由。 → 结果：离开当前编辑页返回上游页面。 （`src/views/member/audit/preface.vue#L65`, `src/common/mixin.js#L423-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__preface__c001__describe` | 示例 | `GET /admin/user_apply_config/describe/template` | `88dac381a10d53b7a6661cc3fc0b4dcdf54334ee8a55bc47c9371a843673d053` | - | `src/views/member/audit/preface.vue#L139` |
| `user__preface__c002__userApplyDescDetail` | 初始化/加载 | `GET /admin/user_apply_config/getApplyDescribeDetail` | `68f913f23b95e4b6f1183c000a440df8254159572cb2a929862a3f80130e54f6` | - | `src/views/member/audit/preface.vue#L153-L155` |
| `user__preface__c003__userApplyDescAdd` | 提交 | `POST /admin/user_apply_config/addApplyDescribe` | `bcc89a3736e9bae2d2334ebb87906bcc3b2536dcfe53910d7aa625e4ca04e710` | else of if (this.id) | `src/views/member/audit/preface.vue#L201` |
| `user__preface__c004__userApplyDescUpdate` | 提交 | `POST /admin/user_apply_config/updateApplyDescribe` | `74fc1da497497d6160fd743c313dea535fa2e2bc40e277a4c4dc564ab07f7434` | if (this.id) | `src/views/member/audit/preface.vue#L201` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `user__preface__c001__describe` | `data.content` | `content` | 是 | - | `src/views/member/audit/preface.vue#L142` |
| `user__preface__c002__userApplyDescDetail` | `data.id` | `id` | 是 | - | `src/views/member/audit/preface.vue#L159` |
| `user__preface__c002__userApplyDescDetail` | `data.introduction` | `introduction` | 是 | - | `src/views/member/audit/preface.vue#L160` |
| `user__preface__c002__userApplyDescDetail` | `data.conclusion` | `conclusion` | 是 | - | `src/views/member/audit/preface.vue#L161` |
| `user__preface__c002__userApplyDescDetail` | `data.membershipNotice` | `membershipNotice` | 是 | - | `src/views/member/audit/preface.vue#L162` |
| `user__preface__c002__userApplyDescDetail` | `data.applyImg` | `applyImg` | 是 | - | `src/views/member/audit/preface.vue#L164` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__135Editor`（`src/components/135Editor.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[file_upload_cos]** `src/api/cos.js#cosUploadFile`：上传申请页背景图片至 COS `joinreview` 目录；提交保存前亦通过 `fullTask.setCosUrl` 转存三段富文本至 COS。（`src/views/member/audit/preface.vue#L176-L184`, `src/views/member/audit/preface.vue#L197-L199`）
- **[api_mutation]** `POST /admin/user_apply_config/addApplyDescribe | POST /admin/user_apply_config/updateApplyDescribe`：点击「提交」后按是否已有 `id` 动态调用新增或更新接口保存入会申请说明配置。（`src/views/member/audit/preface.vue#L193-L204`, `src/api/member.js#L475-L486`）
- **[route_navigation]** `router.go(-1)`：点击「返回」关闭当前视图标签并回退浏览器历史。（`src/views/member/audit/preface.vue#L65`, `src/common/mixin.js#L423-L426`）

- **边界/异常**：在「入会申请前言」（`introduction`）页签点击「下一页」按钮 → `next()` 写死为 `this.activeName === 'introduction' ? 'conclusion' : 'applyImg'`，会跳过第二个页签「入会协议须知」（`membershipNotice`），需要用户手动点击页签头编辑协议须知。（`src/views/member/audit/preface.vue#L8-L32`, `src/views/member/audit/preface.vue#L207-L209`）
- **边界/异常**：提交保存通过局部变量 `saveHttp` 动态调用 `userApplyDescUpdate` / `userApplyDescAdd` → 因属于间接函数变量调用，页面静态契约 `apiCalls` 未展开这两个写接口；且在 `!this.id` 时不论 `res.errno === 0` 与否都会触发 `getDetail()` 覆写本地编辑状态。（`src/views/member/audit/preface.vue#L194-L204`）
- **边界/异常**：上传背景图片未配置 `before-upload` 校验，且 `mounted` 中的 10 秒定时器未在销毁钩子清理 → 图片格式和体积无前端拦截；快速离开页面后 10 秒定时器仍会触发一次无副作用回调。（`src/views/member/audit/preface.vue#L46-L50`, `src/views/member/audit/preface.vue#L125-L131`）

## 八、待核实项与不确定性

- 无显式不确定项。
