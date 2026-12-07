# `/pc/moduleList` — 平台官网 > 功能模块

- **`pageId`**：`pc__moduleList` · **菜单域**：`pc` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/pc/category/moduleList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3620-L3627`

## 一、页面概览

「功能模块」页（/pc/moduleList）位于左侧「平台官网 -> 功能模块」，用表格列出本协会官网一级模块（单篇文章 / 文章列表 / 栏目）的名称、Banner 配图与栏目配图，并提供「查看」跳转到对应模块配置页、「编辑」在弹窗内改名换图与配置文章列表样式。首屏只在 created 中调用一次 GET /admin/infoApp/category/moduleList 取回列表，编辑保存成功后再复用同一接口刷新。该路由未声明 meta.hidden、也无 meta.adminPerm，左侧菜单显隐由后端 res.path 重算，已登录管理员在地址栏直接输入 URL 也能打开，后端菜单路径不参与 URL 直达拦截。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「平台官网 -> 功能模块」进入 /pc/moduleList；该子路由在静态路由表中未声明 meta.hidden，也不在 permission.js 的硬编码隐藏名单内，登录后直接输入 URL 同样可以打开。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/pc/moduleList`） · 静态隐藏：`False`
- 静态路由表为该子路由只声明了 meta.title: '功能模块'，没有 meta.hidden（staticHidden: false），也没有 meta.adminPerm
- 左侧导航显隐由 permission.js 第 42–44 行运行时重算：本路由无 meta.adminPerm，故 child.meta.hidden = !checkPathExistence(role, '/pc', '/pc/moduleList')，即后端返回的 res.path 含该路径时左侧菜单显示、未返回时隐藏（只决定左侧导航能否看到，不影响路由注册）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 的 whiteList 名单内（第 158 行 whiteList.includes(to.path) 的放行分支对它不成立）：未取到 shId / adminId / Authorization 时统一 next({path: '/login'})，即必须登录后才能访问
- 登录后 loadChamberRoutes 把 asyncRouterMap 全量 addRoutes 注册，beforeEach 第 170–178 行只按登录态与 to.matched[].meta.adminPerm 拦截直达；本路由未配置 meta.adminPerm，也没有 proRouter 物理裁剪，后端菜单路径只影响左侧菜单显隐，不参与 URL 直达拦截

### 2.3 页内控件门控（`uiElementGuards`）
- 操作列「查看」「编辑」两个 el-button 无条件渲染，无 v-if / v-show / :disabled
- 编辑弹窗整体的标题与显隐由 :title="categoryTit"、:visible.sync="categoryVis" 控制，且 :close-on-click-modal="false"（点遮罩不关闭）
- 「文章列表样式 / 时间显示配置 / 列表标题配置」整块仅在 categoryObj.isList === 1 时渲染（v-if="categoryObj.isList === 1"），非文章列表类型（如栏目）不出现这些选项
- 「列表标题配置」（标题居左 / 标题居中）进一步仅在 categoryObj.listStyle === 2（栅格列表）时渲染（v-if="categoryObj.listStyle === 2"）
- Banner 配图与栏目配图的清除按钮（el-icon-circle-close）分别仅在 categoryObj.bannerImg、categoryObj.categoryImg 非空时渲染（v-if）
- 「取 消」「确 定」两枚按钮无条件渲染；「取 消」只置 categoryVis = false，不发任何请求

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 3 处前端调用点全部命中后端契约（共 3 条路由，属`xhy-info-service` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 中直接调用 this.getList()（第 167 行）；getList 以 await getModuleList({shId: this.$getShId()}) 发起 GET /admin/infoApp/category/moduleList（第 171 行），res.errno === 0 时 this.list = res.data || []，否则 this.$message.warning(res.errmsg) 后 return。（覆盖 `callId`: pc__moduleList__c001__getModuleList）；结果：表格按返回数据渲染官网一级模块列表；返回失败时不赋值，表格为空且只弹一条 warning 提示。 （证据：`src/views/pc/category/moduleList.vue#L166-L174`）

## 四、用户核心交互流

### 查看某个官网模块并跳转到其配置页（`flow_view_module_config`）
- **触发入口**：`查看` / `@click="categoryLook(scope.row)"`（`src/views/pc/category/moduleList.vue#L50`）
- **前置条件**：列表已有数据（getModuleList 返回 errno === 0）
  1. 条件：仅在 pathMap[row.categorySn] 存在时（categorySn 为 11 / 12 / 14 / 15 / 16 / 23 / 24 / 27 / 28 / 29 之一） → 在 categoryLook 内先查本地映射表 pathMap（11 -> /new/ChamberGuide、12 -> /new/MemberGuide、14 -> /activitySet/activityClassification、15 -> /new/ChamberAlbum、16 -> /user/preface、23 -> /set/CocSet、24 -> /set/branchSet、27 -> /expert/expertStyle、28 -> /new/supplyDemand、29 -> /training/training），命中后 this.$router.push({path: pathMap[row.categorySn]})。 → 结果：跳转到该模块对应的设置页（如 24 分支机构 -> /set/branchSet），不携带任何 query 参数。 （`src/views/pc/category/moduleList.vue#L190-L193`）
  2. 条件：仅在未命中 pathMap 且 [22].includes(row.categorySn) 成立时 → this.$router.push({path: '/pc/ColumnEdit', query: {categoryName: row.originName, categorySn: row.categorySn}}) 打开栏目内容编辑页。 → 结果：跳转到「编辑栏目」页 /pc/ColumnEdit?categoryName=...&categorySn=22，用于维护该栏目的内容。 （`src/views/pc/category/moduleList.vue#L194-L202`）

### 编辑官网模块的名称、配图与文章列表样式（`flow_edit_module`）
- **触发入口**：`编辑` / `@click="categoryEdit(scope.row)"`（`src/views/pc/category/moduleList.vue#L51`）
- **前置条件**：列表已有数据；弹窗打开后标题固定为「修改一级栏目」（categoryObj 由该行数据整体重建）
  1. 条件：无条件 → categoryEdit(row)：置 categoryVis = true、categoryTit = '修改一级栏目'，并用该行数据重建 categoryObj（id、shId、categoryName、originName（原名，缺省 ''）、bannerImg、categoryImg、parentSn=0、isList、listStyle、sortType: row.sortType || 1、showTime、titleStyle、isExtend、publishTerm）。 → 结果：弹出编辑弹窗，「栏目名称」只读展示 originName（为空时回退 categoryName）、「修改栏目名称」输入框可编辑（maxlength=20），其余配置项按该行现有值回填。 （`src/views/pc/category/moduleList.vue#L56-L66`, `src/views/pc/category/moduleList.vue#L206-L229`）
  2. 条件：无条件（上传受 accept=".jpg,.jpeg,.png" 与 beforeUploadMixin 校验约束） → Banner 配图 / 栏目配图两处 el-upload 均以 :before-upload="beforeUploadMixin"、:http-request="httpRequestCos" 接管上传：httpRequestCos 调用 cosUploadFileObj({filePath: file, typeName: 'expand', type: 'pcBg'}) 直传 COS，成功后经 on-success 的 handleAvatarSuccess / handleCategoryImgSuccess 把返回地址写入 categoryObj.bannerImg / categoryObj.categoryImg。 → 结果：所选图片先本地校验格式与大小，再直传 COS，地址只写入弹窗表单，点「确 定」后才随 JSON 一起提交。 （`src/views/pc/category/moduleList.vue#L68-L98`, `src/views/pc/category/moduleList.vue#L244-L259`）
  3. 条件：仅在 categoryObj.bannerImg / categoryObj.categoryImg 非空时（两个清除按钮各自的 v-if） → 点击配图右上角的 el-icon-circle-close 按钮，直接把 categoryObj.bannerImg = '' 或 categoryObj.categoryImg = ''（不发删除请求，只清空表单字段）。 → 结果：配图预览消失、回落到 el-icon-plus 上传占位；提交后该模块在官网不再显示这张图。 （`src/views/pc/category/moduleList.vue#L75-L80`, `src/views/pc/category/moduleList.vue#L92-L97`）
  4. 条件：仅在 categoryObj.isList === 1（文章列表类型）时渲染 → 用 el-radio-group 配置 categoryObj.listStyle（1 默认 / 4 图文列表 / 2 栅格列表 / 3 纯文字列表）与 categoryObj.showTime（true 显示时间 / false 隐藏时间）；当 categoryObj.listStyle === 2 时额外渲染 categoryObj.titleStyle（1 标题居左 / 0 标题居中）。 → 结果：这些展示样式只改内存中的 categoryObj，点「确 定」时才随 JSON 一起提交给后端。 （`src/views/pc/category/moduleList.vue#L100-L124`）
  5. 条件：无条件（api 由 categoryTit 决定，本页实际恒为 categoryUpdate） → 点击「确 定」触发 opt()：依据 categoryTit 选中接口后 `let res = await api(JSON.stringify(this.categoryObj))`，按 res.errno 弹 success / warning(res.errmsg)；res.errno !== 0 时直接 return，等于 0 才关闭弹窗并 `await this.getList()` 重新拉取列表。（`callId`: pc__moduleList__c002__categoryAdd, pc__moduleList__c003__categoryUpdate） → 结果：保存成功提示 res.errmsg、关闭弹窗并刷新表格（修改后的名称与配图立即反映在列表中；新增分支不可达，见 edgeCasesAndErrors）。 （`src/views/pc/category/moduleList.vue#L127-L130`, `src/views/pc/category/moduleList.vue#L232-L242`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `pc__moduleList__c001__getModuleList` | 初始化/加载 | `GET /admin/infoApp/category/moduleList` | `7aff7a3d9f44527b8382fda23d4f673a5ea836d0a900bfdfcf59a93509066cc8` | - | `src/views/pc/category/moduleList.vue#L171` |
| `pc__moduleList__c002__categoryAdd` | 确 定 | `POST /admin/infoApp/category/add` | `d0961dc4d15110b1685a788a03be93ca2f0c70c788cb5bd44360363c9ecdec63` | if (this.categoryTit === '添加一级栏目') | `src/views/pc/category/moduleList.vue#L237` |
| `pc__moduleList__c003__categoryUpdate` | 确 定 | `POST /admin/infoApp/category/update` | `8a222859450312aef609962110c04e24e2c6c7639319d8c5a0a2455a2745265c` | if (this.categoryTit === '修改一级栏目') | `src/views/pc/category/moduleList.vue#L237` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `pathMap[row.categorySn]`（参数：无，`src/views/pc/category/moduleList.vue#L191-L193`）
  - `push` → `pc__ColumnEdit`（参数：categoryName, categorySn，`src/views/pc/category/moduleList.vue#L195-L201`）

## 七、副作用与异常边界

- **[file_upload_cos]** `src/api/cos.js#cosUploadFileObj`：弹窗内两处 el-upload 通过 :http-request="httpRequestCos" 调用 cosUploadFileObj({filePath, typeName: 'expand', type: 'pcBg'}) 直传 COS，on-success 回调把地址写入 categoryObj.bannerImg / categoryImg。（`src/views/pc/category/moduleList.vue#L68-L98`, `src/views/pc/category/moduleList.vue#L244-L252`）
- **[route_navigation]** `pc__ColumnEdit`：「查看」在 row.categorySn === 22 时 push 到 /pc/ColumnEdit 并携带 categoryName（原名）与 categorySn 两个 query 参数。（`src/views/pc/category/moduleList.vue#L194-L202`）
- **[route_navigation]** `pathMap[row.categorySn]`：「查看」优先按 categorySn 查 pathMap 跳转到 10 个模块页面（社团介绍 / 会员风采 / 活动分类管理 / 相册视频 / 入会申请前言 / 基础设置 / 分支机构 / 专家风采 / 供求信息 / 在线课程），无 query 参数。（`src/views/pc/category/moduleList.vue#L177-L193`）

- **边界/异常**：/admin/infoApp/category/moduleList 返回 res.errno !== 0 → getList 只执行 this.$message.warning(res.errmsg) 并 return，this.list 保持初始空数组，表格无任何行。（`src/views/pc/category/moduleList.vue#L170-L174`）
- **边界/异常**：点击「查看」的行 categorySn 既不在 pathMap（11/12/14/15/16/23/24/27/28/29）中，也不等于 22 → categoryLook 的两个分支都不成立，方法直接返回：不跳转、无提示、无兜底 else。（`src/views/pc/category/moduleList.vue#L190-L202`）
- **边界/异常**：opt() 中 categoryTit 为 '添加一级栏目' 的分支 → 该分支不可达：categoryTit 只在 categoryEdit 中被赋值为 '修改一级栏目'（第 208 行），页面没有任何入口把它设为 '添加一级栏目'，因此 api = categoryAdd 的新增分支是死代码，opt() 实际恒走 categoryUpdate。（`src/views/pc/category/moduleList.vue#L207-L208`, `src/views/pc/category/moduleList.vue#L232-L237`）
- **边界/异常**：上传图片类型不在 image/gif,image/jpeg,image/png,image/jpg,image/bmp 内，或单张超过 20M → beforeUploadMixin 返回 false 并提示「上传图片只能是 JPG/JPEG/PNG/BMP/GIF 格式！」或「单张照片不能超过20M！」，httpRequestCos 不会被调用，不会产生 COS 上传。（`src/common/mixin.js#L211`, `src/common/mixin.js#L433-L444`, `src/views/pc/category/moduleList.vue#L69-L71`）
- **边界/异常**：保存接口返回 res.errno !== 0 → 弹出 warning(res.errmsg)，因 `if (res.errno !== 0) return;` 位于关闭弹窗之前，弹窗保持打开、列表不刷新，用户可继续修改。（`src/views/pc/category/moduleList.vue#L237-L242`）
- **边界/异常**：任一接口在网络/HTTP 层失败（超时、断网、5xx 等非业务 errno），或 COS 上传失败 → http.get / http.post / http.json 封装会 reject（src/plugins/axios.js#L298-L302、#L317-L321、#L344-L349），cosUploadFileObj 失败同样 reject；而 getList / opt / httpRequestCos 都没有 try/catch 或 .catch，异常不会进入源码里的 res.errno 分支，而是成为未捕获的 Promise rejection——getList 失败时 this.list 保持原值（首屏为空），opt 失败时弹窗保持打开、不关闭也不刷新列表；COS 上传失败由 cosUploadFileObj 内部弹错误提示后 reject（src/api/cos.js#L180-L192），图片字段不写回。（`src/plugins/axios.js#L298-L302`, `src/plugins/axios.js#L317-L321`, `src/plugins/axios.js#L344-L349`, `src/views/pc/category/moduleList.vue#L170-L174`, `src/views/pc/category/moduleList.vue#L232-L242`, `src/views/pc/category/moduleList.vue#L244-L252`, `src/api/cos.js#L180-L192`）

## 八、待核实项与不确定性

- **[other]**（`refId=None`）：opt() 中实际可执行的分支恒为 categoryUpdate，categoryAdd 分支因无入口而不可达（见 edgeCasesAndErrors）。（`src/views/pc/category/moduleList.vue#L232-L242`）
