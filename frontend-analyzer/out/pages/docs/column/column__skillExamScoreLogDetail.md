# `/column/skillExamScoreLogDetail` — 平台版块 > 职业技能认定考评记录详情

- **`pageId`**：`column__skillExamScoreLogDetail` · **菜单域**：`column` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/column/skillExam/skillExamScoreLogDetail.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2928-L2936`

## 一、页面概览

「职业技能认定考评记录详情」页（/column/skillExamScoreLogDetail）是考评记录列表 /column/skillExamScoreLog 的只读详情页，按 query.id 展示单条评分变更审计：操作时间、提交人、操作类型（提交 / 修改 / 弃考）、试题，以及「修改前 → 修改后」总分与评分项级变更明细（含手写签名图片预览）。该路由在静态路由表声明 hidden: true，但未配置 meta.adminPerm，左侧菜单显隐由 permission.js 依据后端 res.path 动态重算；本路由不在 whiteList，进入须已登录。created 在 logId 非空时请求唯一后端接口 /admin/skillExam/score/log/detail（受 Token 鉴权），「返回」跳回 /column/skillExamScoreLog 并透传 examId 作为列表的批次 ID。

## 二、四层权限与入口约束

- **访问入口**：由「平台版块 -> 职业技能认定 -> 考评记录」列表 /column/skillExamScoreLog 行内「详情」按钮跳转进入，query 携带 id=考评记录 ID、examId=批次 ID（仅用于返回时回传）与 title；也可由已登录管理员直接输入 URL 访问（缺 id 时只提示且不发请求）。
- **URL 参数**：id=考评记录日志主键，来自 this.$route.query.id，赋值给 logId 后作为 /admin/skillExam/score/log/detail 的 id；为空时 getDetail 提前返回不发请求；title=批次名称，来自 this.$route.query.title，缺省回退为「考评记录」，仅用于页头标题展示与「返回」时回传；examId=考试批次 ID，来自 this.$route.query.examId，本页不用于查询，仅在「返回」时作为 /column/skillExamScoreLog 的 query.id 回传

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/column/skillExamScoreLogDetail`） · 静态隐藏：`True`
- 静态路由表 skillExamScoreLogDetail 声明了 meta.hidden: true（staticHidden），但没有配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单（hardcodedHiddenOverrides 为空）内
- 左侧菜单显隐由 permission.js 第 42–44 行在 getAddRoute 中按后端返回的 role 菜单树经 checkPathExistence 重算 child.meta.hidden：后端菜单树包含 /column/skillExamScoreLogDetail 时左侧菜单显示，未下发时隐藏（该计算只影响左侧导航展示）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 whiteList 免登录白名单内（whiteList 仅含 /printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList），本地缺 shId / adminId / Authorization 任一时 beforeEach 直接重定向到 /login
- 登录后动态路由全量 addRoutes 注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截；本路由未配置 meta.adminPerm，后端 res.path 仅决定左侧菜单显隐，不影响已登录用户的 URL 直达
- 无 proRouter 物理裁剪（physicalRoutePruningGates 为空），isIframeEntry 为 false，不存在 iframe 白名单入口

### 2.3 页内控件门控（`uiElementGuards`）
- 页头标题后的「弃考」标签仅在 detail.sourceType === 3 时以 el-tag type="danger" 展示
- 主体卡片 el-card 仅在 detail.id 为真时渲染（v-if="detail.id"），即详情返回前页面只有标题与「返回」按钮
- 变更明细三分支：detail.hasSnapshot 为假时展示 el-empty「该记录早于本次改动，无变更明细」；hasSnapshot 为真且 changes 为空时展示 el-empty「本次无评分项变化」；两者都不成立才渲染明细表格
- 「评分项」列展示「第{{ row.fieldOrder }}题、{{ row.fieldName || '-' }}」，并在 row.firstScore 为真时追加「首次评分」标签
- 修改前列：isSignImage(row.beforeAnswer) 为真时以 el-image 展示签名图（:preview-src-list 支持点击预览），v-else-if isSignRow(row) 为真时显示「未签名」，否则显示 beforeAnswer 文本（空值兜底「未评分」）
- 修改后列同构：isSignImage(row.afterAnswer) 为真时展示 el-image，否则显示 afterAnswer 文本（空值兜底「未评分」）
- 得分数值 span 仅在 !isSignRow(row) 时展示（手写签名行 beforeScore 与 afterScore 均为 null，不显示「分」）
- 「返回」按钮无 v-if / :disabled 条件，始终可点

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：1 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页唯一后端接口 /admin/skillExam/score/log/detail 匹配 xhy-api 契约，受 Spring Security AuthenticationFilter + TokenAuthenticationManager 校验 Bearer Token 身份保护；全局 Axios 自动注入 shId 并附加 sign / signTimeStamp 请求头签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 中读取 this.$route.query.id 赋给 logId、this.$route.query.title 赋给 title（缺省「考评记录」），随后调用 getDetail()（本次赋值本身不发请求）。；结果：确定要查询的考评记录主键与标题；URL 未带 id 时 logId 为空字符串。 （证据：`src/views/column/skillExam/skillExamScoreLogDetail.vue#L97-L101`）
2. **[created]** 条件：仅在 this.logId 非空时发起请求；logId 为空时 getDetail 直接 return 并弹出 warning「缺少考评记录参数」 → getDetail() 置 loading = true，以 { shId: this.$getShId(), id: this.logId } 请求 GET /admin/skillExam/score/log/detail；成功时把 res.data || {} 写入 detail、data.changes || [] 写入 changes，finally 关闭 loading。（覆盖 `callId`: column__skillExamScoreLogDetail__c001__skillExamScoreLogDetail）；结果：详情返回后 el-card（v-if="detail.id"）渲染汇总区与变更明细区；errno !== 0 时提示后端 errmsg 且 detail 保持原值（初始为 {}），卡片不渲染。 （证据：`src/views/column/skillExam/skillExamScoreLogDetail.vue#L118-L130`, `src/views/column/skillExam/skillExamScoreLogDetail.vue#L11-L11`）

## 四、用户核心交互流

### 返回考评记录列表（`flow_return_to_log_list`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/column/skillExam/skillExamScoreLogDetail.vue#L8-L8`）
- **前置条件**：无前置条件，按钮始终可点（详情未返回时也可返回）
  1. 条件：无条件 → returnBack() 以 $router.push 跳转 /column/skillExamScoreLog，query 传 id: this.$route.query.examId || ''、title: this.title，把批次 ID 还原成列表页的 query.id。 → 结果：回到考评记录列表；URL 原本未带 examId 时回传空字符串，列表页 examId 为空并据此重新查询。 （`src/views/column/skillExam/skillExamScoreLogDetail.vue#L132-L137`）

### 预览修改前后的手写签名图片（`flow_preview_sign_image`）
- **触发入口**：`变更明细表中「修改前 / 修改后」列的签名缩略图` / `:preview-src-list="[row.beforeAnswer]" / [row.afterAnswer]（Element el-image 内置点击预览）`（`src/views/column/skillExam/skillExamScoreLogDetail.vue#L48-L49`, `src/views/column/skillExam/skillExamScoreLogDetail.vue#L59-L60`）
- **前置条件**：该单元格答案被 isSignImage 判定为图片直链（http(s) 且扩展名为 png / jpe?g / gif / webp / bmp，允许带 ? 查询串）；detail.hasSnapshot 为真且 changes 非空（明细表格已渲染）
  1. 条件：无条件（点击签名缩略图） → 点击 el-image 触发 Element UI 内置图片预览层，preview-src-list 仅包含当前单元格这一张签名图（修改前与修改后各自独立预览）。 → 结果：在前端预览层查看签名原图，不发起任何后端请求，也不改变页面数据。 （`src/views/column/skillExam/skillExamScoreLogDetail.vue#L48-L49`, `src/views/column/skillExam/skillExamScoreLogDetail.vue#L59-L60`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `column__skillExamScoreLogDetail__c001__skillExamScoreLogDetail` | 初始化/加载 | `GET /admin/skillExam/score/log/detail` | `ebe285fa75dc0fcdc66b8023b00c655b99af6a52d1fe9611c117792a5914453f` | if (!this.logId) return this.$message.warning('缺少考评记录参数') | `src/views/column/skillExam/skillExamScoreLogDetail.vue#L122` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `column__skillExamScoreLogDetail__c001__skillExamScoreLogDetail` | `data.changes` | `changes` | 是 | - | `src/views/column/skillExam/skillExamScoreLogDetail.vue#L126` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `column__skillExamScoreLog`（参数：id, title，`src/views/column/skillExam/skillExamScoreLogDetail.vue#L133-L136`）

## 七、副作用与异常边界

- **[route_navigation]** `column__skillExamScoreLog`：「返回」通过 $router.push 跳回考评记录列表，并把 this.$route.query.examId 回填为列表页 query.id、this.title 回填为 query.title。（`src/views/column/skillExam/skillExamScoreLogDetail.vue#L132-L137`）

- **边界/异常**：路由 query 缺少 id（直接输入 URL 或上游未传参） → getDetail 命中 if (!this.logId) 直接 return 并弹出 $message.warning('缺少考评记录参数')，不发起任何后端请求；detail 保持 {}，el-card 的 v-if="detail.id" 不成立，页面只剩标题栏与「返回」按钮。（`src/views/column/skillExam/skillExamScoreLogDetail.vue#L118-L120`, `src/views/column/skillExam/skillExamScoreLogDetail.vue#L11-L11`）
- **边界/异常**：详情接口 /admin/skillExam/score/log/detail 返回 errno !== 0 → 弹出 $message.warning(res.errmsg)，detail / changes 均不更新（初始 detail 为 {}），卡片不渲染；finally 中 loading 复位。（`src/views/column/skillExam/skillExamScoreLogDetail.vue#L122-L129`）
- **边界/异常**：记录早于快照机制（detail.hasSnapshot 为假） → 展示 el-empty 文案「该记录早于本次改动，无变更明细」，不渲染评分项变更表格。（`src/views/column/skillExam/skillExamScoreLogDetail.vue#L33-L33`）
- **边界/异常**：存在快照但 changes 为空数组 → 展示 el-empty 文案「本次无评分项变化」，不渲染变更表格。（`src/views/column/skillExam/skillExamScoreLogDetail.vue#L34-L36`）
- **边界/异常**：detail.sourceType 不是 1 / 2 / 3（含字段缺失） → actionText 计算属性走默认分支返回「提交」，页头不显示「弃考」标签；sourceType === 2 显示「修改」，=== 3 显示「弃考」。（`src/views/column/skillExam/skillExamScoreLogDetail.vue#L88-L95`, `src/views/column/skillExam/skillExamScoreLogDetail.vue#L6-L6`）
- **边界/异常**：答案字段不是图片直链（例如纯文本或非图片格式地址） → isSignImage 正则不匹配，按文本渲染答案，空值兜底「未评分」；若该行 beforeScore 与 afterScore 都为 null（isSignRow 为真）则改显「未签名」。（`src/views/column/skillExam/skillExamScoreLogDetail.vue#L48-L52`, `src/views/column/skillExam/skillExamScoreLogDetail.vue#L108-L116`）
- **边界/异常**：某评分项修改前后得分都为 null（手写签名行） → isSignRow(row) 为真时「分」数值 span（v-if="!isSignRow(row)"）不渲染；「修改前」列先由 isSignImage(row.beforeAnswer) 判定——答案本身是签名图片直链时仍以 el-image 展示，只有正则不匹配时才命中 v-else-if="isSignRow(row)" 显示「未签名」；「修改后」列没有「未签名」分支：isSignImage(row.afterAnswer) 为真时同样以 el-image 展示，否则显示 afterAnswer 文本（空值兜底「未评分」），且不显示得分。（`src/views/column/skillExam/skillExamScoreLogDetail.vue#L48-L51`, `src/views/column/skillExam/skillExamScoreLogDetail.vue#L52-L52`, `src/views/column/skillExam/skillExamScoreLogDetail.vue#L62-L62`, `src/views/column/skillExam/skillExamScoreLogDetail.vue#L113-L116`）
- **边界/异常**：得分值为 0 分或字段缺失 → formatScore 用 score == null 判定：0 分正常显示为 0（不会被当成空值），仅 null / undefined 显示为「-」。（`src/views/column/skillExam/skillExamScoreLogDetail.vue#L104-L106`）
- **边界/异常**：detail 中部分字段缺失（createTime / operatorName / pageName / candidateName / admissionNo / paperTitle） → 模板统一用 `|| '-'` 兜底展示「-」，页面不会因缺字段报错；detail.hasSnapshot 缺失时按假值走「该记录早于本次改动，无变更明细」分支。（`src/views/column/skillExam/skillExamScoreLogDetail.vue#L12-L31`, `src/views/column/skillExam/skillExamScoreLogDetail.vue#L33-L33`）
- **边界/异常**：「返回」时 URL 缺少 examId → 回传 id='' 给 /column/skillExamScoreLog，列表页 examId 为空字符串，后续按其查询（可能查不到该批次记录），即批次上下文在缺少 examId 时丢失。（`src/views/column/skillExam/skillExamScoreLogDetail.vue#L133-L136`, `src/views/column/skillExam/skillExamScoreLog.vue#L67-L69`）
- **边界/异常**：详情接口在网络层失败（http.get 在非 2xx 或网络异常时 reject；业务 errno 非 0 仍会 resolve 并走上面的 warning 分支） → await 抛出后 getDetail 没有 catch 兜底：finally 仍把 loading 置回 false，detail / changes 不更新、el-card 不渲染；由于 created 中未 await 该调用，rejection 成为未捕获 Promise rejection（页面不额外提示，全局 Axios 响应拦截器会先弹「后台不能连接，请检查网络或联系协会易系统管理员」，401/556 则走登录过期处理）。（`src/views/column/skillExam/skillExamScoreLogDetail.vue#L118-L130`, `src/plugins/axios.js#L177-L195`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：签名图能否直接显示取决于后端写入 answers 的字符串是否为正则匹配的 http(s) 图片直链；若返回 COS 私有读或带时效参数的链接，前端 el-image 不会追加鉴权头，能否加载由链接可访问性决定。（`src/views/column/skillExam/skillExamScoreLogDetail.vue#L48-L49`, `src/views/column/skillExam/skillExamScoreLogDetail.vue#L108-L111`）
