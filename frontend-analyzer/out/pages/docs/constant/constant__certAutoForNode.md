# `/certAutoForNode` — /certAutoForNode

- **`pageId`**：`constant__certAutoForNode` · **菜单域**：`constant` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/cert/certAutoForNode.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L41-L48`

## 一、页面概览

供内网 Node 截图服务调用的证书自动渲染页（/certAutoForNode），位于 constantRouterMap、静态隐藏且命中 whiteList 免登录放行。页面无人工交互控件，创建后直接通过内部 /server 链路调用 certDetail、按模板需求调用 genCertQrCode 生成证书二维码与会员名片二维码、在按证书等级匹配多模板时调用 getCertLevelPages，校验必填字段后渲染 custom-cert-img 模板并通过 window.__CERT_AUTO_FOR_NODE_STATE__ 与 300ms DOM 轮询向截图调度器上报就绪或失败状态。

## 二、四层权限与入口约束

- **访问入口**：位于 constantRouterMap 的静态隐藏白名单路由 /certAutoForNode，由内网 Node/无头浏览器截图调度服务携带 query 参数直接打开渲染，不出现在控制台左侧菜单中。
- **URL 参数**：query.id：会员证书记录 ID（memberCertId），必填，缺失时标记渲染失败并终止流程；query.shId：调度服务从任务记录注入的租户协会 ID（queryShId），用于 /server 内部接口租户校验且不回退本地缓存

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`False`（路径：`None`） · 静态隐藏：`True`
- 位于 constantRouterMap 且静态配置 meta.hidden: true，不在左侧导航菜单展示，不受后端 res.path 动态菜单裁剪控制

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`False` · 白名单：`True` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 命中 src/permission.js 中的 whiteList 白名单（'/certAutoForNode'），免登录放行，不校验控制台登录态，也不受 meta.adminPerm 级别拦截
- 不按 res.path 拦截 URL 直达；页面内部接口走 config.cert_auto_for_node_java_base + '/server' 内网链路，依赖后端按 memberCertId + shId 校验租户

### 2.3 页内控件门控（`uiElementGuards`）
- 仅在 id && customCertImgSetting.length 成立时渲染证书模板容器，并为每页挂载 custom-cert-img 组件（开启 enable-image-load-check 且 hiddenNullVariable=true）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`allowlist`
- 说明：关联的 3 个后端接口（/server/cert/certDetail、/server/cert/genCertQrCode、/server/cert/getCertLevelPages）均走内网 /server 链路，后端鉴权级别为 allowlist（免用户登录态，由内网服务按 memberCertId 与 shId 校验租户且不对公网暴露）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 读取 $route.query.id 与 $route.query.shId，写入 window.__CERT_AUTO_FOR_NODE_STATE__ 为 loading/init 状态；若 id 为空则置为 failed/init 并中止，否则调用 getDetail()；结果：完成截图页参数读取与初始状态上报，决定是否进入详情拉取阶段 （证据：`src/views/cert/certAutoForNode.vue#L44-L57`, `src/views/cert/certAutoForNode.vue#L68-L91`）
2. **[created]** 条件：仅在 this.id 非空时 → 通过 certAutoForNodeApiUrl('/cert/certDetail') 直调 http.get（GET /server/cert/certDetail），传入 { memberCertId: this.id, shId: this.queryShId }；成功后提取 certId、formAnswers 与 pages，并扫描模板内容解析 #{...} 占位符及 certMinaCode.jpg / memberCertMinaCode.jpg 生成 requiredFieldList（覆盖 `callId`: constant__certAutoForNode__c001__certDetail）；结果：获取证书表单数据与候选模板页集合，并确定需要填充的字段及二维码类型 （证据：`src/views/cert/certAutoForNode.vue#L158-L207`, `src/views/cert/certAutoForNode.vue#L296-L317`）
3. **[created]** 条件：仅在 requiredFieldList 包含 'certMinaCode' 且 certDetail 未直接返回 res.qrCode 时 → 调用 getQrCode(this.id) 直调 http.get(certAutoForNodeApiUrl('/cert/genCertQrCode'), { memberCertId, shId }, null) 生成证书二维码（若 res.qrCode 已有值则直接复用）（覆盖 `callId`: constant__certAutoForNode__c003__genCertQrCode）；结果：将返回的证书二维码地址写入 this.wxCode（接口失败或业务错误时记录 warning 并降级为空串） （证据：`src/views/cert/certAutoForNode.vue#L208-L210`, `src/views/cert/certAutoForNode.vue#L355-L377`）
4. **[created]** 条件：仅在 requiredFieldList 包含 'memberCertMinaCode' 时 → 调用 getMemberCertMinaCode(this.id) 直调 http.get(certAutoForNodeApiUrl('/cert/genCertQrCode'), { memberCertId, shId }, null) 生成会员名片二维码（覆盖 `callId`: constant__certAutoForNode__c002__genCertQrCode）；结果：将返回的会员名片二维码地址写入 this.memberCardCode（接口失败或业务错误时记录 warning 并降级为空串） （证据：`src/views/cert/certAutoForNode.vue#L211-L213`, `src/views/cert/certAutoForNode.vue#L274-L295`）
5. **[created]** 条件：仅在 checkInfo(formConfigList, requiredFieldList) 校验必填字段通过后（其中 getCertLevelPages 仅在 isMultiTemplate && multiType === 2 时调用） → 先执行 checkInfo 校验所有必填占位符；随后按多模板规则选择渲染页：非多模板时保留全部 pages；多模板且 multiType === 2（按证书等级匹配）时调用 getCertPageId() 直调 http.get(certAutoForNodeApiUrl('/cert/getCertLevelPages'), { shId, certId, levelName }, null) 获取目标 pageId（未返回则回退 res.multPageIds）并筛选模板页；多模板且 multiType === 1（自定义手动选择）时按 res.multPageIds 匹配单页（覆盖 `callId`: constant__certAutoForNode__c004__getCertLevelPages）；结果：确定最终待渲染的 customCertImgSetting 模板页数组；若为空则置 failed/selectTemplate 中止 （证据：`src/views/cert/certAutoForNode.vue#L215-L264`, `src/views/cert/certAutoForNode.vue#L319-L354`, `src/views/cert/certAutoForNode.vue#L379-L421`）
6. **[created]** 条件：仅在最终匹配到至少 1 个可渲染证书模板页时 → 赋值 this.customCertImgSetting 驱动共享组件 custom-cert-img（comp__components__customCertImg__index）渲染，上报 rendering/render 状态，并在 $nextTick 启动 watchNodeRenderReady(expectedCount) 以 300ms 间隔轮询 .certAutoTest 节点数量；结果：当 DOM 中 .certAutoTest 数量达到 expectedCount 时清除定时器并将全局状态置为 ready/render，通知外部截图器执行截图 （证据：`src/views/cert/certAutoForNode.vue#L2-L10`, `src/views/cert/certAutoForNode.vue#L107-L133`, `src/views/cert/certAutoForNode.vue#L222-L231`, `src/views/cert/certAutoForNode.vue#L265-L272`）

## 四、用户核心交互流

无独立用户交互流（纯重定向、共享布局壳层或只读页面）。

## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `constant__certAutoForNode__c001__certDetail` | 初始化/加载 | `GET /server/cert/certDetail` | `c351ca705b4a7733386e4c97c3ec8c28f67f3b8a7d503709439380619c6e4230` | - | `src/views/cert/certAutoForNode.vue#L168-L172` |
| `constant__certAutoForNode__c002__genCertQrCode` | getMemberCertMinaCode | `GET /server/cert/genCertQrCode` | `152e0fcebd83d374c7ec73cbb78592c5f2de838d087baf8e1301299cc4515cae` | - | `src/views/cert/certAutoForNode.vue#L281` |
| `constant__certAutoForNode__c003__genCertQrCode` | getQrCode | `GET /server/cert/genCertQrCode` | `152e0fcebd83d374c7ec73cbb78592c5f2de838d087baf8e1301299cc4515cae` | - | `src/views/cert/certAutoForNode.vue#L360-L363` |
| `constant__certAutoForNode__c004__getCertLevelPages` | getCertPageId | `GET /server/cert/getCertLevelPages` | `5c3319c361e814d481e8ca11195390d6f7e17ce9ad6e1800ff18ea65328845c9` | - | `src/views/cert/certAutoForNode.vue#L397` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `constant__certAutoForNode__c001__certDetail` | `data.certId` | `certId` | 是 | - | `src/views/cert/certAutoForNode.vue#L187` |
| `constant__certAutoForNode__c001__certDetail` | `data.certId` | `certId` | 是 | - | `src/views/cert/certAutoForNode.vue#L188` |
| `constant__certAutoForNode__c001__certDetail` | `data.formAnswers` | `formAnswers` | 是 | - | `src/views/cert/certAutoForNode.vue#L190` |
| `constant__certAutoForNode__c001__certDetail` | `data.pages` | `pages` | 是 | - | `src/views/cert/certAutoForNode.vue#L192` |
| `constant__certAutoForNode__c001__certDetail` | `data.pages.length` | `pages.length` | 是 | - | `src/views/cert/certAutoForNode.vue#L192` |
| `constant__certAutoForNode__c001__certDetail` | `data.certId` | `certId` | 是 | - | `src/views/cert/certAutoForNode.vue#L194` |
| `constant__certAutoForNode__c001__certDetail` | `data.multiTemplate` | `multiTemplate` | 是 | - | `src/views/cert/certAutoForNode.vue#L195` |
| `constant__certAutoForNode__c001__certDetail` | `data.multiType` | `multiType` | 是 | - | `src/views/cert/certAutoForNode.vue#L196` |
| `constant__certAutoForNode__c001__certDetail` | `data.multPageIds` | `multPageIds` | 是 | - | `src/views/cert/certAutoForNode.vue#L197` |
| `constant__certAutoForNode__c001__certDetail` | `data.pages` | `pages` | 是 | - | `src/views/cert/certAutoForNode.vue#L202` |
| `constant__certAutoForNode__c001__certDetail` | `data.pages.length` | `pages.length` | 是 | - | `src/views/cert/certAutoForNode.vue#L205` |
| `constant__certAutoForNode__c001__certDetail` | `data.qrCode` | `qrCode` | 是 | - | `src/views/cert/certAutoForNode.vue#L209` |
| `constant__certAutoForNode__c001__certDetail` | `data.pages` | `pages` | 是 | - | `src/views/cert/certAutoForNode.vue#L219` |
| `constant__certAutoForNode__c001__certDetail` | `data.multiTemplate` | `multiTemplate` | 是 | - | `src/views/cert/certAutoForNode.vue#L221` |
| `constant__certAutoForNode__c001__certDetail` | `data.multiType` | `multiType` | 是 | - | `src/views/cert/certAutoForNode.vue#L233` |
| `constant__certAutoForNode__c001__certDetail` | `data.multPageIds` | `multPageIds` | 是 | - | `src/views/cert/certAutoForNode.vue#L236` |
| `constant__certAutoForNode__c001__certDetail` | `data.pages` | `pages` | 是 | - | `src/views/cert/certAutoForNode.vue#L238` |
| `constant__certAutoForNode__c001__certDetail` | `data.multPageIds` | `multPageIds` | 是 | - | `src/views/cert/certAutoForNode.vue#L243` |
| `constant__certAutoForNode__c001__certDetail` | `data.multPageIds` | `multPageIds` | 是 | - | `src/views/cert/certAutoForNode.vue#L244` |
| `constant__certAutoForNode__c001__certDetail` | `data.multPageIds` | `multPageIds` | 是 | - | `src/views/cert/certAutoForNode.vue#L260` |
| `constant__certAutoForNode__c001__certDetail` | `data.pages` | `pages` | 是 | - | `src/views/cert/certAutoForNode.vue#L261` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__customCertImg__index`（`src/components/customCertImg/index.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__customCertImg__index`：遍历 customCertImgSetting 渲染共享组件 custom-cert-img 输出可截图证书 DOM，并开启图片加载检查（`src/views/cert/certAutoForNode.vue#L2-L10`）
- **[timer_poll]** `nodeReadyTimer`：每 300ms 轮询 document.querySelectorAll('.certAutoTest').length 判断证书渲染是否就绪，达标、超过 10 秒超时或组件 beforeDestroy 时清除定时器（`src/views/cert/certAutoForNode.vue#L61-L66`, `src/views/cert/certAutoForNode.vue#L107-L133`）
- **[other]** `window.__CERT_AUTO_FOR_NODE_STATE__`：持续写入页面渲染状态机对象（loading/rendering/ready/failed、stage、warnings、detail）并打印 console 日志，供外部 Node 截图服务读取（`src/views/cert/certAutoForNode.vue#L68-L106`）

- **边界/异常**：URL 缺少 query.id（memberCertId） → 立即将 window.__CERT_AUTO_FOR_NODE_STATE__ 置为 failed/init 并直接返回，不调用任何接口（`src/views/cert/certAutoForNode.vue#L50-L55`）
- **边界/异常**：certDetail 网络异常、返回 errno !== 0 或返回的 pages 数组为空 → 业务错误时附带 $message.warning，并统一将状态置为 failed/certDetail 中止后续二维码加载与渲染（`src/views/cert/certAutoForNode.vue#L173-L185`, `src/views/cert/certAutoForNode.vue#L192-L200`）
- **边界/异常**：checkInfo 发现必填占位符对应的表单答案为空，或存在未匹配到表单字段的占位符 → 未匹配占位符记录 checkInfo warning 但不中断；必填字段缺失时弹出 $message.warning 并将状态置为 failed/checkInfo 中止渲染（`src/views/cert/certAutoForNode.vue#L319-L354`）
- **边界/异常**：genCertQrCode（证书码或名片码）或 getCertLevelPages 请求失败、返回业务错误，或按等级匹配时缺少 certId/shId → 通过 addNodeRenderWarning 记录告警并降级返回空字符串，不直接抛错中断主流程（`src/views/cert/certAutoForNode.vue#L282-L294`, `src/views/cert/certAutoForNode.vue#L364-L375`, `src/views/cert/certAutoForNode.vue#L384-L414`）
- **边界/异常**：多模板模式下未匹配到任何可渲染模板页（multiType=2 查无对应页或 multiType=1 缺少/不匹配 multPageIds） → 将状态置为 failed/selectTemplate 并中止渲染（`src/views/cert/certAutoForNode.vue#L234-L264`）
- **边界/异常**：watchNodeRenderReady 轮询超过 10 秒仍未出现足量 .certAutoTest 就绪节点 → 记录 render 超时 warning 并清除 nodeReadyTimer 定时器（`src/views/cert/certAutoForNode.vue#L124-L131`）

## 八、待核实项与不确定性

- 无显式不确定项。
