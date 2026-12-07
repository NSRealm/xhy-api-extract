# `/user/pastMemberCat` — 会员管理 > 历届会员查看

- **`pageId`**：`user__pastMemberCat` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/member/memberList/pastMember/pastMemberCat.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1534-L1541`

## 一、页面概览

该页面为「会员管理 / 历届会员查看」只读详情页（`/user/pastMemberCat`），左侧菜单显隐由后端 `res.path` 控制，路由守卫仅校验已登录态且不按 `res.path` 拦截 URL 直达。进入路由前经 `beforeRouteEnter` 拉取行业分类列表（`GET /admin/classification/getList`），首屏在 `created` 中并行获取国际手机区号（`GET /admin/region/allAreaMobileCode`）、省市区数据（优先读 Vuex `regionList`，缺失时请求 `GET /admin/region/regionList`）以及历届会员详情（`GET /admin/chamberSession/sessionDetail`）。当前模板所有表单控件均设置了 `disabled` 且注释了「保 存」按钮，仅提供「返 回」交互，但脚本层仍保留了历史遗留的新增/修改保存（`POST /admin/chamberSession/addSession`、`POST /admin/chamberSession/updateSession`）与会员信息表导出（`GET /admin/user/exportMemberInfo`）逻辑。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 历届会员查看」（`/user/pastMemberCat`），通常从历届会员列表点击查看并携带 `query.id` 跳转进入；若后端返回的 `res.path` 包含该路径，也可在左侧导航栏可见。
- **URL 参数**：`query.id`：历届会员记录 ID（赋值给 `userId`），存在时首屏调用 `sessionDetail` 回填信息，缺失时默认初始化为 `memberType = 2`（单位会员）。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/pastMemberCat`） · 静态隐藏：`False`
- 静态路由未设置 `meta.hidden`，由 `getAddRoute` 依据后端返回的 `res.path` 是否包含 `/user/pastMemberCat` 动态控制左侧导航菜单显隐。
- 无 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录将重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按 `res.path` 拦截 URL 直达，已登录管理员可直接通过 URL 访问。

### 2.3 页内控件门控（`uiElementGuards`）
- 表单内所有输入控件（会员类型、届数、姓名、手机号、国际区号、实际等级、备注、入会时间、单位名称）均硬编码 `disabled` 属性，仅作只读展示。
- 非基本信息折叠面板按 `memberType` 切换展示：`v-show="memberType === 2"` 展示「单位信息」区块，`v-show="memberType === 1"` 展示「个人信息」区块（同时通过 `flex-direction` 控制上下顺序）。
- 「个人信息」区块内通用信息受 `v-show="((memberType === 1 && userINfoTypeName === '1'))"` 控制，「单位信息」内通用信息受 `v-show="userCompanyINfoTypeName === '1'"` 控制。
- 底部固定操作栏受 `v-if="activeName !== 'employee' && activeName !== 'five'"` 控制，并根据 Vuex getter `navHidden` 动态计算宽度；栏内「保 存」按钮已被注释，仅渲染「返 回」按钮。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：7 · 观测鉴权级别：`allowlist`, `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 7 个后端接口均归属 `xhy-api` 服务，其中基础字典类路由观察到 `allowlist` 放行配置，业务查询/写操作/导出接口经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[beforeRouteEnter]** 条件：无条件 → 在路由进入前调用 `classificationList({ shId: getShId(), page: 1, size: 0, type: 8 })` 拉取行业分类列表，请求完成后通过 `next(vm => vm.getIndustryList(res))` 写入组件实例。（覆盖 `callId`: user__pastMemberCat__c001__classificationList）；结果：组件挂载后将行业列表写入 `industryList`。 （证据：`src/views/member/memberList/pastMember/pastMemberCat.vue#L395-L408`, `src/views/member/memberList/pastMember/pastMemberCat.vue#L534-L537`）
2. **[created]** 条件：无条件 → 调用 `getAreaPhone()` 发起 `getPhoneArea()` 拉取国际手机区号配置列表，并读取 `localStorage.showType` 覆盖 `user.showType`。（覆盖 `callId`: user__pastMemberCat__c007__getPhoneArea）；结果：若 `res.errno === 0` 则用后端返回的区号数据替换本地默认 `phoneOptions`。 （证据：`src/views/member/memberList/pastMember/pastMemberCat.vue#L410-L427`, `src/views/member/memberList/pastMember/pastMemberCat.vue#L669-L674`）
3. **[created]** 条件：仅在路由存在 `query.id`（`this.userId` 非空）时 → 调用 `requestDetail()` 发起 `sessionDetail({ shId, memberSessionId: userId })` 拉取历届会员详情。（覆盖 `callId`: user__pastMemberCat__c004__sessionDetail）；结果：若 `res.errno !== 0` 弹出警告；成功时回填 `user` 基础字段、`memberType`、`memberSessionExpandFieldValue`，并按是否包含 `'-'` 或号段长度（8 位判 `+852`、11 位判 `''`）拆分回填 `phoneArea` 与 `user.mobile`。 （证据：`src/views/member/memberList/pastMember/pastMemberCat.vue#L413-L421`, `src/views/member/memberList/pastMember/pastMemberCat.vue#L540-L566`）
4. **[created]** 条件：无条件执行 `getRegionList()`；仅在 Vuex `this.$store.state.regionList` 为空时发起接口请求 → 检查 Vuex `regionList` 缓存，命中则深拷贝复用；未命中时调用 `regionList({})` 拉取省市区行政区划树并提交 `commit('regionList', res.data || [])`，随后调用 `getRegionCode(this.user.nativeCode)` 解析籍贯名称。（覆盖 `callId`: user__pastMemberCat__c002__regionList）；结果：填充 `regionData` 与 Vuex 缓存，并根据 `nativeCode` 计算 `codeArr` 和 `user.nativePlace`。 （证据：`src/views/member/memberList/pastMember/pastMemberCat.vue#L428`, `src/views/member/memberList/pastMember/pastMemberCat.vue#L466-L516`）

## 四、用户核心交互流

### 返回上一页（`return_to_previous_page`）
- **触发入口**：`返 回` / `@click="returnBack()"`（`src/views/member/memberList/pastMember/pastMemberCat.vue#L115-L120`）
- **前置条件**：`activeName !== 'employee' && activeName !== 'five'`（默认 `'baseInfo'` 恒满足）。
  1. 条件：无条件 → 调用混入方法 `returnBack()` 关闭当前页签并返回上一路由。 → 结果：退出历届会员查看页。 （`src/views/member/memberList/pastMember/pastMemberCat.vue#L119`）

### 脚本保留的历届会员保存逻辑（新增或修改）（`legacy_save_past_member`）
- **触发入口**：`保 存（模板已注释）` / `@click="save()"（已注释）`（`src/views/member/memberList/pastMember/pastMemberCat.vue#L118`）
- **前置条件**：模板中「保 存」按钮已被注释且全部输入框为 `disabled`，当前无法通过页面 UI 触发。；需通过姓名、届数、手机号、会员类型与区号长度校验。
  1. 条件：若 `save()` 被调用且存在 `this.userId`（编辑分支） → 格式化拓展字段与带国际区号的手机号后，调用 `updateUser` 发起 `updateSession(JSON.stringify(params))` 更新历届会员信息。（`callId`: user__pastMemberCat__c005__updateSession） → 结果：成功时重新调用 `requestDetail()` 并弹窗提示「修改保存成功，是否返回上一页。」，确认后返回上一页。 （`src/views/member/memberList/pastMember/pastMemberCat.vue#L586-L643`）
  2. 条件：若 `save()` 被调用且不存在 `this.userId`（新增分支） → 调用 `addUser` 发起 `addSession(JSON.stringify(params))` 创建历届会员记录。（`callId`: user__pastMemberCat__c006__addSession） → 结果：成功时弹窗提示添加成功，确认后调用 `returnBack()` 返回上级页面。 （`src/views/member/memberList/pastMember/pastMemberCat.vue#L621-L624`, `src/views/member/memberList/pastMember/pastMemberCat.vue#L646-L666`）

### 脚本保留的导出会员信息表逻辑（`legacy_export_past_member_info`）
- **触发入口**：`无模板按钮（脚本方法 `infoExport`）` / `infoExport()`（`src/views/member/memberList/pastMember/pastMemberCat.vue#L518-L531`）
- **前置条件**：模板未绑定触发按钮，当前无法从页面 UI 触发；方法内部需经 `$confirm` 确认。
  1. 条件：若 `infoExport()` 被调用且用户确认弹窗后 → 调用 `exportMemberInfo({ shId, memberId: this.userId })` 获取导出文件地址。（`callId`: user__pastMemberCat__c003__exportMemberInfo） → 结果：若 `res.errno !== 0` 弹出 warning；成功且 `res.data` 存在时通过 `window.location.href = res.data` 下载文件。 （`src/views/member/memberList/pastMember/pastMemberCat.vue#L518-L531`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__pastMemberCat__c001__classificationList` | 初始化 | `GET /admin/classification/getList` | `965f01305ce57eca1eed12ea263c3adaeace41e3e5ee142ae1e3a17804b2c62b` | - | `src/views/member/memberList/pastMember/pastMemberCat.vue#L403` |
| `user__pastMemberCat__c002__regionList` | getRegionList | `GET /admin/region/regionList` | `c5a9e598ea4806caf3c3079800e3f3aa12b79326d4ef7f052db3dd00c3519d39` | else of if (this.$store.state.regionList.length) | `src/views/member/memberList/pastMember/pastMemberCat.vue#L470` |
| `user__pastMemberCat__c003__exportMemberInfo` | infoExport | `GET /admin/user/exportMemberInfo` | `e5b5f3db9c7c83a41fb9703ca509f70f3e9cdd2bf9d0922977a08a36a9b92be6` | - | `src/views/member/memberList/pastMember/pastMemberCat.vue#L523-L526` |
| `user__pastMemberCat__c004__sessionDetail` | requestDetail | `GET /admin/chamberSession/sessionDetail` | `62bebef6d7453f3ac2fed8beb54f4bd8bb3751009fa5ed8fcede9e2bbe3f2434` | - | `src/views/member/memberList/pastMember/pastMemberCat.vue#L543` |
| `user__pastMemberCat__c005__updateSession` | updateUser | `POST /admin/chamberSession/updateSession` | `6eb95f5502337737a9d4331366e4ec4f0d211ebfe3e3c2ff08b9cde88b74da05` | - | `src/views/member/memberList/pastMember/pastMemberCat.vue#L629` |
| `user__pastMemberCat__c006__addSession` | addUser | `POST /admin/chamberSession/addSession` | `dc538051ef839a99e259e3422dd18d99cd559e406455f0cc8a901582c95d65a5` | - | `src/views/member/memberList/pastMember/pastMemberCat.vue#L649` |
| `user__pastMemberCat__c007__getPhoneArea` | getAreaPhone | `GET /admin/region/allAreaMobileCode` | `1f61a3cfba57530c3601b3cafa30fc041f90e5729348bb61d6bfcbe49c2d67ed` | - | `src/views/member/memberList/pastMember/pastMemberCat.vue#L670` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `user__pastMemberCat__c004__sessionDetail` | `data.memberSession` | `memberSession` | 是 | - | `src/views/member/memberList/pastMember/pastMemberCat.vue#L546` |
| `user__pastMemberCat__c004__sessionDetail` | `data.memberSession.memberType` | `memberSession.memberType` | 是 | - | `src/views/member/memberList/pastMember/pastMemberCat.vue#L551` |
| `user__pastMemberCat__c004__sessionDetail` | `data.memberSessionExpandFieldValue` | `memberSessionExpandFieldValue` | 是 | - | `src/views/member/memberList/pastMember/pastMemberCat.vue#L552` |

## 六、共享组件与跨页跳转


## 七、副作用与异常边界

- **[vuex_write]** `commit:regionList`：当 Vuex `regionList` 为空时，拉取省市区行政区划树并缓存写入 Vuex。（`src/views/member/memberList/pastMember/pastMemberCat.vue#L467-L474`）
- **[api_mutation]** `POST /admin/chamberSession/updateSession`：脚本保留的编辑提交方法 `updateUser`（当前模板「保 存」按钮已注释，不可达）。（`src/views/member/memberList/pastMember/pastMemberCat.vue#L118`, `src/views/member/memberList/pastMember/pastMemberCat.vue#L627-L643`）
- **[api_mutation]** `POST /admin/chamberSession/addSession`：脚本保留的新增提交方法 `addUser`（当前模板「保 存」按钮已注释，不可达）。（`src/views/member/memberList/pastMember/pastMemberCat.vue#L118`, `src/views/member/memberList/pastMember/pastMemberCat.vue#L646-L666`）
- **[file_export]** `GET /admin/user/exportMemberInfo`：脚本保留的导出会员信息表方法 `infoExport`（模板无触发入口，不可达）。（`src/views/member/memberList/pastMember/pastMemberCat.vue#L518-L531`）

- **边界/异常**：查看个人历届会员（`memberType === 1`）时个人信息区块初始状态 → `data()` 中 `userINfoTypeName` 默认值为 `'2'`，而模板中个人信息 tab `name="1"` 且内容区使用 `v-show="((memberType === 1 && userINfoTypeName === '1'))"`，`requestDetail` 未将 `userINfoTypeName` 设为 `'1'`，导致进入查看个人会员时通用信息区域初始可能不可见，需点击 tab 切换才显示。（`src/views/member/memberList/pastMember/pastMemberCat.vue#L79-L86`, `src/views/member/memberList/pastMember/pastMemberCat.vue#L150`, `src/views/member/memberList/pastMember/pastMemberCat.vue#L540-L566`）
- **边界/异常**：页面复制自编辑页改造为只读查看页导致大量死代码与潜在引用缺陷 → 模板已禁用全部表单项并注释「保 存」按钮（`L118`），无按钮调用 `infoExport`（`L518`）与 `save`（`L586`）；且 `save()` 内第 609 行引用了未定义变量 `user.mobile`（缺少 `this.`）并在第 620 行调用了未定义的 `this.updateExpandSession(...)`。（`src/views/member/memberList/pastMember/pastMemberCat.vue#L118`, `src/views/member/memberList/pastMember/pastMemberCat.vue#L518-L531`, `src/views/member/memberList/pastMember/pastMemberCat.vue#L608-L624`）
- **边界/异常**：`beforeRouteEnter` 中 `classificationList` 请求失败（Promise rejected） → `beforeRouteEnter` 未附加 `.catch()` 调用 `next()`，若行业分类接口网络异常可能会阻塞路由跳转。（`src/views/member/memberList/pastMember/pastMemberCat.vue#L395-L408`）

## 八、待核实项与不确定性

- 无显式不确定项。
