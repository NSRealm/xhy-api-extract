# `/user/departPreface` — 会员管理 > 退会申请前言

- **`pageId`**：`user__departPreface` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/member/audit/departPreface.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1497-L1505`

## 一、页面概览

该页面为「会员管理 / 退会申请前言」（`/user/departPreface`），静态路由标记 `meta.hidden: true` 不在左侧导航展示，路由守卫不按后端菜单 `res.path` 拦截 URL 直达且无超管级别拦截。首屏自动拉取当前协会的退会申请文案与背景图配置（`GET /admin/memberDepartApplyType/getDescribe`）并通过 `fullTask.getHtmlStr` 还原三段富文本，页面通过 4 个标签页挂载 135 富文本编辑器（`Editor`，`comp__components__135Editor`）与 COS 图片上传（`cosUploadFile`）编辑前言、协议须知、结语与申请页背景图；提交时将富文本转存 COS 并依据 `id` 是否为空动态调用新增或更新接口保存。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 退会申请前言」（`/user/departPreface`），属于静态隐藏子页，通常由退会申请管理上游入口跳转进入。
- **URL 参数**：本页面未读取路由 `query` 或 `params` 参数。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/departPreface`） · 静态隐藏：`True`
- 静态路由配置了 `meta.hidden: true`，因此无论后端 `res.path` 是否返回 `/user/departPreface`，都不会在左侧导航菜单显示。
- 无 `permission.js` 硬编码隐藏覆盖，未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接通过 URL 访问。

### 2.3 页内控件门控（`uiElementGuards`）
- 三个富文本编辑器（`departEditorInt`、`departNotice`、`departEditorCon`）分别使用 `v-if="activeName === 'introduction' / 'membershipNotice' / 'conclusion'"` 按当前激活页签条件挂载。
- 「退会申请页面背景」页签中的「删除」按钮及背景图预览 `<el-image>` 仅在 `applyImg` 非空时显示，否则展示「暂无图片」。
- 底部「下一页」按钮仅在 `activeName !== 'applyImg'`（非最后一页）时显示。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 3 处前端调用点全部命中后端契约（共 3 条路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 执行 `setUeditorConfig()` 计算富文本编辑器初始高度（`window.innerHeight - 384`），并调用 `getDetail()` 携带 `shId` 请求 `departApplyDescDetail` 拉取退会申请说明配置。（覆盖 `callId`: user__departPreface__c001__departApplyDescDetail）；结果：若 `res.errno === 0`，回填 `id` 与 `applyImg`，并依次通过 `fullTask.getHtmlStr` 拉取并还原 `introduction`、`conclusion`、`membershipNotice` 富文本内容供 `Editor` 展示。 （证据：`src/views/member/audit/departPreface.vue#L101-L126`）

## 四、用户核心交互流

### 编辑退会前言/协议须知/结语富文本与切换页签（`edit_rich_text_and_step_tabs`）
- **触发入口**：`标签页切换 / 下一页` / `el-tabs v-model="activeName" / @click="next"`（`src/views/member/audit/departPreface.vue#L4-L35`, `src/views/member/audit/departPreface.vue#L59`）
- **前置条件**：「下一页」按钮在 `activeName !== 'applyImg'` 时可见。
  1. 条件：在「退会申请前言」「退会协议须知」「退会申请结语」页签中编辑或点击「下一页」时 → 通过 135 富文本编辑器 `Editor` 双向绑定更新 `introduction`、`membershipNotice` 或 `conclusion`；点击「下一页」执行 `next()` 按 `TAB_ORDER`（`introduction -> membershipNotice -> conclusion -> applyImg`）顺序切至下一标签页。 → 结果：切换当前页签并按需挂载对应 `Editor` 实例。 （`src/views/member/audit/departPreface.vue#L7-L35`, `src/views/member/audit/departPreface.vue#L76`, `src/views/member/audit/departPreface.vue#L167-L172`）

### 上传或删除退会申请页面背景图（`upload_or_delete_apply_bg_image`）
- **触发入口**：`上传图片 / 删除` / `:http-request="httpRequestCos" :on-success="successApplyImg" / @click="delImg"`（`src/views/member/audit/departPreface.vue#L39-L48`）
- **前置条件**：处于「退会申请页面背景」页签（`activeName === 'applyImg'`）；「删除」按钮仅在 `applyImg` 非空时显示。
  1. 条件：选择图片上传时 → 通过自定义上传钩子 `httpRequestCos` 调用 `cosUploadFile(file, 'departApply', 'image')` 直传腾讯云 COS，成功后更新 `applyImg` 并触发 `onSuccess`。 → 结果：预览区域即时渲染新上传的背景图片并显示「删除」按钮。 （`src/views/member/audit/departPreface.vue#L43-L54`, `src/views/member/audit/departPreface.vue#L132-L141`）
  2. 条件：点击「删除」按钮时 → 执行 `delImg()` 将本地状态 `applyImg` 置为空字符串（需点击「提交」后持久化至后端）。 → 结果：隐藏背景图预览并显示「暂无图片」。 （`src/views/member/audit/departPreface.vue#L39-L41`, `src/views/member/audit/departPreface.vue#L128-L130`）

### 提交保存退会申请说明与背景图（`save_depart_preface`）
- **触发入口**：`提交` / `@click="save"`（`src/views/member/audit/departPreface.vue#L60`）
- **前置条件**：可在任意页签直接点击提交，无必填项前端阻断。
  1. 条件：点击「提交」后 → 通过 `fullTask.setCosUrl` 将 `introduction`、`conclusion`、`membershipNotice` 富文本转存 COS 地址，再按 `!XhyUtils.isIdEmpty(this.id)` 动态选择 `departApplyDescUpdate`（`POST /admin/memberDepartApplyType/updateDescribe`）或 `departApplyDescAdd`（`POST /admin/memberDepartApplyType/addDescribe`）提交保存。（`callId`: user__departPreface__c002__departApplyDescAdd, user__departPreface__c003__departApplyDescUpdate） → 结果：根据 `res.errno === 0` 展示成功或警告提示。 （`src/views/member/audit/departPreface.vue#L143-L164`, `src/api/member.js#L1302-L1312`）
  2. 条件：仅在首次新增保存（`!hasId`）请求返回后 → 自动重新执行 `getDetail()` 调用 `departApplyDescDetail` 回填后端生成的记录 `id` 与最新内容。（`callId`: user__departPreface__c001__departApplyDescDetail） → 结果：后续再次点击提交时将携带 `id` 走更新接口。 （`src/views/member/audit/departPreface.vue#L161`, `src/views/member/audit/departPreface.vue#L111-L126`）

### 关闭当前标签页并返回上一页（`return_previous_page`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/member/audit/departPreface.vue#L61`）
- **前置条件**：无前置条件。
  1. 条件：点击「返回」时 → 调用混入 `mixin.js` 的 `returnBack()`，关闭当前标签页（`$closeTagView()`）并执行 `$router.go(-1)`。 → 结果：退出退会申请前言编辑页并返回上游页面。 （`src/views/member/audit/departPreface.vue#L61`, `src/common/mixin.js#L423-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__departPreface__c001__departApplyDescDetail` | 初始化/加载 | `GET /admin/memberDepartApplyType/getDescribe` | `33927fdd891c9378bbc60996b8c9b220c93e76db5b3a078db4034ab13c4e1b57` | - | `src/views/member/audit/departPreface.vue#L112-L114` |
| `user__departPreface__c002__departApplyDescAdd` | 提交 | `POST /admin/memberDepartApplyType/addDescribe` | `118dfed903985ce269b0ef3623ae8b469ffdc1e6b1d7ca6d097057e7be0ee6b1` | else of if (hasId) | `src/views/member/audit/departPreface.vue#L159` |
| `user__departPreface__c003__departApplyDescUpdate` | 提交 | `POST /admin/memberDepartApplyType/updateDescribe` | `a109888dc12e70a43574e8b306f3443affccd78cce04c928773bb36e5abf3b75` | if (hasId) | `src/views/member/audit/departPreface.vue#L159` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `user__departPreface__c001__departApplyDescDetail` | `data.id` | `id` | 是 | - | `src/views/member/audit/departPreface.vue#L118` |
| `user__departPreface__c001__departApplyDescDetail` | `data.introduction` | `introduction` | 是 | - | `src/views/member/audit/departPreface.vue#L119` |
| `user__departPreface__c001__departApplyDescDetail` | `data.conclusion` | `conclusion` | 是 | - | `src/views/member/audit/departPreface.vue#L120` |
| `user__departPreface__c001__departApplyDescDetail` | `data.membershipNotice` | `membershipNotice` | 是 | - | `src/views/member/audit/departPreface.vue#L121` |
| `user__departPreface__c001__departApplyDescDetail` | `data.applyImg` | `applyImg` | 是 | - | `src/views/member/audit/departPreface.vue#L122` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__135Editor`（`src/components/135Editor.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[file_upload_cos]** `src/api/cos.js#cosUploadFile`：背景图片上传至 COS `departApply` 目录；提交保存前亦通过 `fullTask.setCosUrl` 将三段富文本 HTML 上传至 COS。（`src/views/member/audit/departPreface.vue#L136-L141`, `src/views/member/audit/departPreface.vue#L155-L157`）
- **[api_mutation]** `POST /admin/memberDepartApplyType/addDescribe | POST /admin/memberDepartApplyType/updateDescribe`：点击「提交」后按是否已有 `id` 动态调用新增或更新接口持久化退会申请说明配置。（`src/views/member/audit/departPreface.vue#L151-L164`, `src/api/member.js#L1302-L1312`）
- **[route_navigation]** `router.go(-1)`：点击「返回」关闭当前视图标签并回退浏览器历史记录。（`src/views/member/audit/departPreface.vue#L61`, `src/common/mixin.js#L423-L426`）

- **边界/异常**：提交保存时 `saveHttp` 通过三元表达式动态分派 `departApplyDescUpdate` / `departApplyDescAdd` → 因属于间接函数变量调用，页面静态契约 `apiCalls` 未展开这两个保存调用点；另外在 `!hasId` 新增模式下即使 `res.errno !== 0` 也会执行 `this.getDetail()` 重新拉取覆盖本地未保存编辑内容。（`src/views/member/audit/departPreface.vue#L153-L162`）
- **边界/异常**：上传背景图片未配置 `before-upload` 格式/大小校验 → `el-upload` 未绑定 `beforeUploadMixin` 或 `accept` 属性，文件类型与体积校验完全依赖 `cosUploadFile` 或服务端控制。（`src/views/member/audit/departPreface.vue#L43-L47`, `src/views/member/audit/departPreface.vue#L136-L141`）
- **边界/异常**：删除背景图后直接点击「返回」未点击「提交」 → `delImg()` 仅清空内存中的 `applyImg` 且无未保存离开拦截提示，返回后修改会丢失。（`src/views/member/audit/departPreface.vue#L128-L130`, `src/common/mixin.js#L423-L426`）

## 八、待核实项与不确定性

- 无显式不确定项。
