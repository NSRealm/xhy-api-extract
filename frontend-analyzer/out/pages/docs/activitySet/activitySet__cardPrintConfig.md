# `/activitySet/cardPrintConfig` — 活动管理 > 胸卡打印配置

- **`pageId`**：`activitySet__cardPrintConfig` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/activityList/sign/cardPrintConfig.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2433-L2441`

## 一、页面概览

该页面为「活动管理 / 胸卡打印配置」可视化模板编辑页（`/activitySet/cardPrintConfig`），静态路由配置 `meta.hidden: true` 在左侧导航隐藏，但路由守卫不拦截已登录管理员通过上游跳转或 URL 直达访问。首屏校验 `query.id` 后依次拉取活动可分配资源（`GET /admin/banquet/resourceList`）与已保存的胸卡打印配置（`GET /admin/activity/getPrinterSetting`），支持动态增删改模板项（变量/自定义文本/资源分配/入场码二维码）、上传或移除 COS 背景图、实时调整纸张宽度预览与本地测试打印，以及保存或重置配置（`POST /admin/activity/savePrinterSetting`）。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 胸卡打印配置」（`/activitySet/cardPrintConfig`），静态路由隐藏于左侧菜单，通常由活动签到管理等上游页面携带 `?id=<活动ID>` 跳转进入。
- **URL 参数**：`query.id`：必填参数，表示目标活动 ID（赋值给 `activityId`）；缺少该参数时页面弹出「缺少活动ID」错误提示且不请求任何后端接口。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/cardPrintConfig`） · 静态隐藏：`True`
- 静态路由已声明 `meta.hidden: true`，同时受 `getAddRoute` 按后端 `res.path` 匹配处理，默认不在左侧导航栏显示。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 或 `meta.hidden` 拦截 URL 直达，已登录管理员可直接访问。

### 2.3 页内控件门控（`uiElementGuards`）
- 每个模板项的内容控件按 `item.type` 条件切换：`v-if="item.type === 'variable'"` 渲染预设变量下拉（姓名/单位名称/单位职务/会员身份/票种名称）；`v-else-if="item.type === 'resource'"` 渲染活动资源下拉；`v-else-if="item.type === 'scanCode'"` 仅渲染「报名用户入场码（二维码）」提示文案，且样式列标题切换为「边长(px)」、数值范围切换为 `40~400`；`v-else`（`text`）渲染自定义文本输入框且字号范围为 `12~50`。
- 背景图上传区按 `v-if="!configForm.backgroundImage"` 显示上传占位框，已上传背景图时渲染图片预览，且「移除背景图」操作区仅在 `v-if="configForm.backgroundImage"` 时显示。
- 右侧实时预览卡片中，模板项当 `v-if="item.type === 'scanCode'"` 渲染入场码占位框，否则渲染示例变量/资源名/自定义文本。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 3 个后端接口均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：仅在 `this.activityId`（来自 `$route.query.id`）非空时 → 调用 `getResourceList()` 请求 `resourceList({ shId, activityId })` 拉取该活动可用于胸卡打印的宴会/座位资源列表。（覆盖 `callId`: activitySet__cardPrintConfig__c003__resourceList）；结果：成功时写入 `resourceList` 供「资源分配」类型模板项选择和预览；失败时弹窗警告或打印错误日志。 （证据：`src/views/activity/activityList/sign/cardPrintConfig.vue#L256`, `src/views/activity/activityList/sign/cardPrintConfig.vue#L269-L275`, `src/views/activity/activityList/sign/cardPrintConfig.vue#L448-L459`）
2. **[created]** 条件：仅在 `this.activityId` 非空且 `getResourceList()` 执行完成后 → 调用 `getConfig()` 请求 `getPrinterSetting({ shId, activityId })` 获取已保存的胸卡打印模板配置。（覆盖 `callId`: activitySet__cardPrintConfig__c001__getPrinterSetting）；结果：若 `res.data.nameCardConfig` 存在且解析后含 `items`，则覆盖默认 `configForm`（含 `backgroundImage` 与 `items`）；若配置了背景图，自动调用 `loadBackgroundImage` 计算自然宽高比用于预览与打印排版。 （证据：`src/views/activity/activityList/sign/cardPrintConfig.vue#L275-L276`, `src/views/activity/activityList/sign/cardPrintConfig.vue#L359-L384`, `src/views/activity/activityList/sign/cardPrintConfig.vue#L497-L515`）

## 四、用户核心交互流

### 增删改胸卡模板项并实时预览排版（`edit_template_items`）
- **触发入口**：`添加模板项 / 类型下拉框 / 删除图标按钮` / `@click="addTemplateItem" / @change="(val) => handleTypeChange(val, index)" / @click="removeItem(index)"`（`src/views/activity/activityList/sign/cardPrintConfig.vue#L4`, `src/views/activity/activityList/sign/cardPrintConfig.vue#L26-L35`, `src/views/activity/activityList/sign/cardPrintConfig.vue#L107`）
  1. 条件：点击「添加模板项」、切换某项类型或点击删除按钮时 → 本地更新 `configForm.items`：新增默认变量项（字号 14px、上间距 5px）；切换类型时清空旧字段并按目标类型初始化（`variable` 默认 `username`、`resource` 默认首个资源 ID、`scanCode` 当边长小于 40 时重置为 180px）；删除时移除对应索引项，同时支持实时调整字号/边长（并经 `pxToMm` 换算毫米）、上间距、水平居中及调试纸张宽度 `paperWidth`。 → 结果：右侧预览名片卡片按最新配置与背景图宽高比即时重绘。 （`src/views/activity/activityList/sign/cardPrintConfig.vue#L279-L337`, `src/views/activity/activityList/sign/cardPrintConfig.vue#L551-L584`）

### 上传或移除胸卡背景图（`upload_or_remove_background`）
- **触发入口**：`点击上传背景图 / 移除背景图` / `:before-upload="beforeBackgroundUpload" / :http-request="httpRequestCos" / @click="removeBackground"`（`src/views/activity/activityList/sign/cardPrintConfig.vue#L114-L131`）
- **前置条件**：上传图片格式必须为 `image/jpeg` 或 `image/png`，且文件大小严格小于 10MB。；「移除背景图」按钮仅在已设置 `configForm.backgroundImage` 时显示，且需通过 `$confirm` 二次确认。
  1. 条件：选择本地图片并通过 `beforeBackgroundUpload` 校验后 → 调用 `cosUploadFileObj({ filePath: file, typeName: 'activity', type: 'background' })` 将背景图直传腾讯云 COS。 → 结果：上传成功后将返回 URL 写入 `configForm.backgroundImage`，并调用 `loadBackgroundImage` 测量自然宽高比更新预览尺寸；移除确认后清空 `backgroundImage` 与尺寸数据。 （`src/views/activity/activityList/sign/cardPrintConfig.vue#L462-L549`）

### 使用示例数据测试打印胸卡（`preview_print_card`）
- **触发入口**：`打印` / `@click="doPrint"`（`src/views/activity/activityList/sign/cardPrintConfig.vue#L153`）
  1. 条件：无条件 → 合并 `configForm` 与 `backgroundImageDimensions`，调用 `generatePreviewData()` 生成示例字段、活动资源及 SVG 入场码占位图，再交由 `CardPrintUtils.doPrint(printConfig, printData)` 触发打印。 → 结果：调用浏览器打印流程输出胸卡预览效果。 （`src/views/activity/activityList/sign/cardPrintConfig.vue#L422-L445`）

### 保存胸卡打印模板配置（`save_printer_config`）
- **触发入口**：`保存配置` / `@click="saveConfig"`（`src/views/activity/activityList/sign/cardPrintConfig.vue#L174`）
  1. 条件：无条件 → 整理 `configForm`（非 `resource` 类型项的 `resourceId` 统一置空）并序列化为 JSON 字符串 `nameCardConfig`，调用 `savePrinterSetting({ shId, activityId, nameCardConfig })` 保存。（`callId`: activitySet__cardPrintConfig__c002__savePrinterSetting） → 结果：按 `res.errno === 0` 展示成功或警告提示；请求异常时捕获并提示「保存失败」。 （`src/views/activity/activityList/sign/cardPrintConfig.vue#L386-L407`）

### 重置为默认胸卡模板并可选持久化（`reset_printer_config`）
- **触发入口**：`重置` / `@click="resetConfig"`（`src/views/activity/activityList/sign/cardPrintConfig.vue#L175`）
  1. 条件：点击「重置」按钮时 → 立即将本地 `configForm` 恢复为 `defaultConfig`（无背景图 + 姓名/单位名称/单位职务 3 项变量），随后弹出 `$confirm('是否保存重置后的配置?')` 询问是否立即提交后端。 → 结果：本地表单与预览恢复默认模板；用户取消弹窗时仅保留本地重置态不提交接口。 （`src/views/activity/activityList/sign/cardPrintConfig.vue#L409-L418`）
  2. 条件：仅在用户确认「是否保存重置后的配置?」时 → 调用 `saveConfig()` 向 `savePrinterSetting` 提交默认模板 JSON。（`callId`: activitySet__cardPrintConfig__c002__savePrinterSetting） → 结果：后端覆盖持久化为默认胸卡打印配置并反馈提示信息。 （`src/views/activity/activityList/sign/cardPrintConfig.vue#L415-L416`, `src/views/activity/activityList/sign/cardPrintConfig.vue#L386-L407`）

### 返回上一页（`return_previous_page`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/activity/activityList/sign/cardPrintConfig.vue#L5`）
  1. 条件：无条件 → 调用来自 `src/common/mixin.js` 的 `returnBack()` 关闭当前标签页并执行 `this.$router.go(-1)`。 → 结果：返回进入本页前的上游页面。 （`src/common/mixin.js#L423-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__cardPrintConfig__c001__getPrinterSetting` | getConfig | `GET /admin/activity/getPrinterSetting` | `2bdc190c33aaa10d9b6432d592881649eaeee141ae9ed51afe287ae57d2d1849` | - | `src/views/activity/activityList/sign/cardPrintConfig.vue#L361-L364` |
| `activitySet__cardPrintConfig__c002__savePrinterSetting` | 保存配置 | `POST /admin/activity/savePrinterSetting` | `30577cdac909d2c4148c86c6091148bb715a103f258babc5fb5a72c4d42e724e` | - | `src/views/activity/activityList/sign/cardPrintConfig.vue#L396-L400` |
| `activitySet__cardPrintConfig__c003__resourceList` | getResourceList | `GET /admin/banquet/resourceList` | `7609d6db009183592c6af6aa929ab46b37b8b5378ff414a6333d2ee5cac7bffd` | - | `src/views/activity/activityList/sign/cardPrintConfig.vue#L450-L453` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__cardPrintConfig__c001__getPrinterSetting` | `data.nameCardConfig` | `nameCardConfig` | 是 | - | `src/views/activity/activityList/sign/cardPrintConfig.vue#L367` |
| `activitySet__cardPrintConfig__c001__getPrinterSetting` | `data.nameCardConfig` | `nameCardConfig` | 是 | - | `src/views/activity/activityList/sign/cardPrintConfig.vue#L368` |

## 六、共享组件与跨页跳转


## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/activity/savePrinterSetting`：保存或重置并持久化当前活动的 `nameCardConfig` 胸卡模板配置。（`src/views/activity/activityList/sign/cardPrintConfig.vue#L396-L402`）
- **[file_upload_cos]** `src/api/cos.js#cosUploadFileObj`：将用户选择的 JPG/PNG 胸卡背景图直传腾讯云 COS（`typeName='activity', type='background'`）。（`src/views/activity/activityList/sign/cardPrintConfig.vue#L477-L488`）
- **[print_or_pdf]** `CardPrintUtils.doPrint`：基于当前模板配置与示例数据调用浏览器打印功能预览打印效果。（`src/views/activity/activityList/sign/cardPrintConfig.vue#L422-L433`）
- **[route_navigation]** `$router.go(-1)`：点击「返回」时关闭标签页并回退上一路由。（`src/common/mixin.js#L423-L426`）

- **边界/异常**：URL 缺少 `query.id` 时访问本页 → `created()` 立即弹出「缺少活动ID」错误提示并 `return`，跳过 `getResourceList` 与 `getConfig`，页面保持默认模板；若此时仍点击「保存配置」，将携带 `activityId: undefined` 发起请求。（`src/views/activity/activityList/sign/cardPrintConfig.vue#L256`, `src/views/activity/activityList/sign/cardPrintConfig.vue#L270-L273`）
- **边界/异常**：上传非 JPG/PNG 图片或超过 10MB 的背景图 → `beforeBackgroundUpload` 弹出错误提示并返回 `false` 阻断 COS 上传。（`src/views/activity/activityList/sign/cardPrintConfig.vue#L462-L475`）
- **边界/异常**：背景图 URL 加载失败或点击「重置」 → 图片加载失败时 `backgroundImageDimensions` 归零并回退到默认最小高度 40mm；注意 `resetConfig()` 仅清空 `configForm.backgroundImage` 而未显式重置 `backgroundImageDimensions`，若此前已加载过背景图，预览宽高比可能保留旧值直至刷新。（`src/views/activity/activityList/sign/cardPrintConfig.vue#L409-L410`, `src/views/activity/activityList/sign/cardPrintConfig.vue#L506-L513`, `src/views/activity/activityList/sign/cardPrintConfig.vue#L559-L563`）
- **边界/异常**：服务端返回的 `nameCardConfig` 非合法 JSON 或接口异常 → `getConfig()` 在 `catch` 中仅输出 `console.error` 并保留默认模板 `defaultConfig`。（`src/views/activity/activityList/sign/cardPrintConfig.vue#L367-L383`）

## 八、待核实项与不确定性

- 无显式不确定项。
