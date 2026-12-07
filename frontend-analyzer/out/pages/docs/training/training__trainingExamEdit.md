# `/training/trainingExamEdit` — 在线培训 > 添加课程考试

- **`pageId`**：`training__trainingExamEdit` · **菜单域**：`training` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/onlineTraining/trainingExamEdit.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L3010-L3018`

## 一、页面概览

「添加课程考试」页（/training/trainingExamEdit）位于「在线培训 -> 添加课程考试」，本身只有 36 行，是一个纯壳容器：模板固定渲染共享组件 <exam-update :exam-type="4">（4 表示「培训的考试」），页面自身仅有一个返回空对象的 data()、没有事件绑定、不发起任何后端请求。左侧菜单显隐由后端返回的 res.path 经 permission.js 第 42–44 行动态重算，本路由未配置 meta.adminPerm，故已登录用户可直接通过 URL 直达。首屏唯一逻辑在 mounted：从 $route.query 取出 id，仅当 id 为真值时调用 updateViewsTagTitleMixin('编辑课程考试') 把页签标题改为「编辑课程考试」；考试表单的 6 个接口（考试详情 examinationDetail、报名设置 getSignUpInfo、题库 questionList、试卷 paperList、证书 certList、分类 classificationList）全部由 exam-update 组件自身的 created 钩子发起，本页无跨页跳转。

## 二、四层权限与入口约束

- **访问入口**：该路由在 asyncRouterMap 中注册（meta.title「添加课程考试」、meta.hidden: true），显隐最终由后端 res.path 是否下发 /training/trainingExamEdit 决定。页面自身不含任何 this.$router.push，也不含「返回/上一页」逻辑。实际入口有三类：在线培训课程编辑页 trainingUpdate.vue 的「添加课程考试」下拉项（addExam，query 只带 trainingSuId）与「去编辑」按钮（goExam，query 带 id 与 trainingSuId）；后端菜单数据下发该路径时从左菜单「在线培训 -> 添加课程考试」进入；已登录用户直接输入地址进入。
- **URL 参数**：id=考试 ID（来自 this.$route.query.id，仅在 mounted 中用于判断是否把页签标题改为「编辑课程考试」；本页自身不用它加载数据，实际由 exam-update 的 created 读取同一 query 决定编辑态还是新增态）；trainingSuId=培训报名配置 ID（由上游 trainingUpdate.vue 的 addExam / goExam 拼在 query；exam-update 的 created 把它读入 this.trainingSuId，用于「补考配置」Tab 的 v-if="hasExam || (hasTraining && trainingSuId)" 与 :sign-up-id，本页自身不读取该键）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/training/trainingExamEdit`） · 静态隐藏：`True`
- asyncRouterMap 中 /training/trainingExamEdit 声明了 meta.title「添加课程考试」与 meta.hidden: true（staticHidden: true），未配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内
- 运行时由 permission.js getAddRoute 重算：该路由没有 meta.adminPerm，因此第 42–44 行走 else 分支 child.meta.hidden = !checkPathExistence(role, route[i].path, path)——最终显隐由后端菜单数据是否下发该路径决定：后端返回 /training/trainingExamEdit 时左侧菜单显示该二级项，未返回时隐藏。静态的 meta.hidden: true 只是路由表初值，会被这次重算覆盖，不是最终状态

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由 requiresLogin 为真且不在 whiteList 内，进入前须通过登录态校验：permission.js 第 158 行白名单判断不命中，第 160–168 行检测到 shId / adminId / Authorization 任一缺失时 redirect 至 /login
- 登录后 loadChamberRoutes 取协会详情并 router.addRoutes 全量注册动态路由，beforeEach 对已加载路由只按登录态与 to.matched 上的 meta.adminPerm 拦截（第 170–178 行）；本路由未声明 meta.adminPerm，不受该级别拦截，也不存在 proRouter 物理裁剪
- 后端菜单数据只参与 meta.hidden（导航展示层）计算，不改变已登录用户通过地址栏直达本页的能力

### 2.3 页内控件门控（`uiElementGuards`）
- 页面自身没有任何 v-if / v-show / :disabled / v-perm 守卫：模板只有 div 容器与 <exam-update :exam-type="4">，表单字段与按钮的显隐/权限规则全部位于共享组件 exam-update 内部
- mounted 中仅当从 $route.query 取到的 id 为真值时调用 updateViewsTagTitleMixin('编辑课程考试')；无 id 时该调用被跳过，页签标题保持路由 meta.title「添加课程考试」
- :exam-type 固定传常量 4，对应 examUpdate 的 hasTraining 计算属性（examType === 4，即「培训的考试」），hasRace / hasExam / hasContinueEducation 同时为 false，组件据此跳过竞赛、普通考试与继续教育的差异化逻辑

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[mounted]** 条件：无条件（其中修改页签标题的分支仅当 $route.query.id 为真值时才执行） → 模板先渲染共享组件 <exam-update :exam-type="4">，其自身 created（examUpdate.vue 第 489–506 行）按源码顺序执行：读取 $route.query 的 id / raceId / trainingSuId → id && await this.getDetail()（examinationDetail）→ getSignUpDetail()（getSignUpInfo，仅 id 与 hasTraining 同时成立时真正请求）→ getBank()（questionList）→ await this.getPaperList()（paperList）→ getCertList()（certList）→ if (!this.hasRace) this.getClassificationList()（classificationList，examType=4 时 hasRace 为 false 必然执行）；这 6 个调用里只有 getDetail（id 为真时）与 getPaperList 被 await，getSignUpDetail / getBank / getCertList / getClassificationList 均未 await，按源码顺序同步发起、异步并发完成。随后本页 mounted 取 let {id} = this.$route.query，若 id 为真则调用 this.updateViewsTagTitleMixin('编辑课程考试') 派发 Vuex action updateViewsTagTitle({path: this.$route.path, title})。本页自身不发起任何请求。；结果：有 id 时页签标题变为「编辑课程考试」，exam-update 以 this.id 非空进入编辑态并回填考试详情、报名设置、题库与试卷；无 id 时页签标题保持「添加课程考试」，组件的 getDetail 被 id && 短路不调用、getSignUpDetail 因 this.id 为空直接 return（examUpdate.vue 第 499–502、510–511 行），按新增考试处理。 （证据：`src/views/onlineTraining/trainingExamEdit.vue#L1-L5`, `src/views/onlineTraining/trainingExamEdit.vue#L24-L27`, `src/common/mixin.js#L520-L522`, `src/views/onlineTraining/exam/examUpdate.vue#L489-L506`, `src/views/onlineTraining/exam/examUpdate.vue#L509-L511`）

## 四、用户核心交互流

无独立用户交互流（纯重定向、共享布局壳层或只读页面）。

## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__views__onlineTraining__exam__examUpdate`（`src/views/onlineTraining/exam/examUpdate.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__views__onlineTraining__exam__examUpdate`：页面唯一内容就是共享组件 exam-update，固定传入 :exam-type="4"（培训的考试）。考试的详情加载、题库/试卷/证书/分类选择、报名与费用设置、保存提交等全部交互都在该组件内部；本页 contract 只登记该组件 created 首屏的 6 个接口调用点（组件内保存、证书上传等其它接口调用不在本页 0-API 清单内），本页壳不持有任何相关状态。（`src/views/onlineTraining/trainingExamEdit.vue#L3`, `src/views/onlineTraining/exam/examUpdate.vue#L347-L353`, `src/views/onlineTraining/exam/examUpdate.vue#L489-L506`）
- **[vuex_write]** `Vuex:updateViewsTagTitle`：mounted 中若 $route.query.id 为真值，updateViewsTagTitleMixin 会 dispatch('updateViewsTagTitle', {path: this.$route.path, title: '编辑课程考试'})，改写顶栏页签标题（仅影响界面标题，不改路由 meta）。（`src/views/onlineTraining/trainingExamEdit.vue#L24-L27`, `src/common/mixin.js#L520-L522`）

- **边界/异常**：直接访问 /training/trainingExamEdit 且不带 query.id（新增态） → mounted 中 if (id) 不成立，不派发 updateViewsTagTitle，页签标题保持路由 meta.title「添加课程考试」；exam-update 内 this.id 为空，getDetail 被 id && 短路不调用、getSignUpDetail 直接 return，仅加载题库、试卷、证书、分类等新增态所需数据。（`src/views/onlineTraining/trainingExamEdit.vue#L24-L27`, `src/views/onlineTraining/exam/examUpdate.vue#L489-L506`, `src/views/onlineTraining/exam/examUpdate.vue#L509-L511`）
- **边界/异常**：带 query.id 进入时页签标题与路由 meta 标题不一致 → 顶栏页签显示「编辑课程考试」，但路由仍注册为 meta.title「添加课程考试」。标题改写依赖 Vuex tagsView 的 UPDATE_VIEWS_TAG_TITLE：它只遍历 visitedViews 修改同 path 页签的 title（mixin 注释亦注明「页面刷新时没有 viewTag 改不了」）；浏览器刷新后 visitedViews 重建、该改写可能不生效，页签回落到路由 meta.title「添加课程考试」，出现两套标题并存。（`src/router/index.js#L3010-L3018`, `src/views/onlineTraining/trainingExamEdit.vue#L26`, `src/common/mixin.js#L515-L522`, `src/store/modules/tagsView.js#L116-L124`）
- **边界/异常**：页面 methods 为空对象（第 29–31 行），模板中无 @click / @change / @submit 等任何事件绑定，也无 this.$router.push 或 router.go → 本页自身不存在可由模板触发的交互入口，也不存在未绑定的死代码方法；所有用户操作（录入考试、保存、返回等）都发生在共享组件 exam-update 内部，本页无跨页跳转目标。（`src/views/onlineTraining/trainingExamEdit.vue#L1-L5`, `src/views/onlineTraining/trainingExamEdit.vue#L29-L32`）
- **边界/异常**：exam-update 的 created 在执行 id && await this.getDetail()（examinationDetail）或 await this.getPaperList()（paperList）时遇到网络层 reject → axios 响应拦截器已统一提示「后台不能连接，请检查网络或联系协会易系统管理员」并 reject；该 async created 没有 try/catch，reject 后 created 中断——getDetail 失败时后续 getSignUpDetail / getBank / getPaperList / getCertList / getClassificationList 全部不发起；getPaperList 失败时其后的 getCertList / getClassificationList 不发起。首次进入（无 id）时 created 只发起 getBank / getPaperList / getCertList / getClassificationList（仅 getPaperList 被 await）。（`src/views/onlineTraining/exam/examUpdate.vue#L489-L506`, `src/views/onlineTraining/exam/examUpdate.vue#L555-L565`, `src/plugins/axios.js#L177-L195`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：页面业务全部委托给共享组件 exam-update（src/views/onlineTraining/exam/examUpdate.vue，created 首屏会调用 examinationDetail / getSignUpInfo / questionList / paperList / certList / classificationList 这 6 个接口）。该组件的表单校验、保存提交（examType=4 时走 createTrainingExamination / updateTrainingExamination，见第 823–846 行；hasRace 分支的 params.raceId 拼装对本页不执行）、费用与报名设置等内部交互未在本页入口切片中展开，其请求参数与响应处理无法从本页源码进一步确认。（`src/views/onlineTraining/trainingExamEdit.vue#L3`, `src/views/onlineTraining/exam/examUpdate.vue#L489-L506`, `src/views/onlineTraining/exam/examUpdate.vue#L780`, `src/views/onlineTraining/exam/examUpdate.vue#L823-L846`）
- **[other]**（`refId=None`）：本页 contract 未登记任何 apiCalls（0-API）与 outboundNavigations，本页切片内也没有任何上游信息；入站来源是核对全仓源码后补出的（trainingUpdate.vue 的 addExam / goExam），contract 层面仍无入站记录；菜单项本身受后端 res.path 控制，也可能由左侧菜单直接进入。（`src/views/onlineTraining/trainingExamEdit.vue#L1-L33`, `src/router/index.js#L3010-L3018`）
