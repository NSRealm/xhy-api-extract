# `/new/projectEdit` — 信息发布 > 项目合作编辑

- **`pageId`**：`new__projectEdit` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/publish/project/projectEdit.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L547-L554`

## 一、页面概览

「项目合作编辑」页（/new/projectEdit）位于左侧菜单「信息发布 -> 项目合作编辑」，本身是一个极薄的壳容器：入口模板只有一行 <supplyDemandEdit :pageType="2">，其 created 与 mounted 均为空方法，不发起任何页级接口调用。页面在左侧菜单中的显隐由后端 res.path 动态重算，进入需通过登录态校验，但不做 meta.adminPerm 级别拦截。实际业务全部由共享组件 supplyDemandEdit 承担：分类树拉取、编辑态详情回填、批准/拒绝审核、富文本转存 COS，以及新增态草稿的 localStorage 缓存；上游入口来自「项目合作」列表页 supplyDemand.vue 在 pageTypeThat === 2 时的「代发布」与「编辑」跳转。

## 二、四层权限与入口约束

- **访问入口**：左侧导航「信息发布 -> 项目合作编辑」进入（asyncRouterMap 子路由 projectEdit，fullPath /new/projectEdit，meta.title「项目合作编辑」）；上游亦可由「项目合作」列表页 src/views/publish/supplydemand/supplyDemand.vue 在 pageTypeThat === 2 时点击「代发布」跳转 /new/projectEdit（不带 query.id）、或点击行内编辑跳转 /new/projectEdit?id=xxx 进入。
- **URL 参数**：id=项目合作记录 ID（编辑态）；由内嵌组件 supplyDemandEdit 在 created 中读取 this.$route.query.id，为空即视为新增态

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/projectEdit`） · 静态隐藏：`False`
- 本路由位于 asyncRouterMap，未设置静态隐藏（staticHidden: false），meta 仅声明 title「项目合作编辑」，未配置 meta.adminPerm
- 左侧菜单显隐由 permission.js 的 getAddRoute 逐层重算：meta.adminPerm 为空时 child.meta.hidden = !checkPathExistence(role, route[i].path, path)，即后端 res.path 返回该路径时左侧菜单显示、未返回时隐藏（仅影响左侧导航展示，不影响路由注册）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 的 whiteList（'/printf'、'/certAutoForNode'、'/member-view-iframe'、'/audit-user-iframe'、'/subFormList'）内，进入前须通过登录态校验；缺少 shId / adminId / authorization 时会被重定向到 /login
- 登录后动态路由全量 router.addRoutes 注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 决策放行；本路由未配置 meta.adminPerm，因此后端菜单路径不会拦截 URL 直达（菜单路径只作用于第一层左侧导航显隐）

### 2.3 页内控件门控（`uiElementGuards`）
- 入口模板仅有 <supplyDemandEdit :pageType="2">，页内无按钮、无区块、无 Tab 的条件渲染
- （内嵌组件内）「供求类型」下拉受 v-if="pageType === 1" 控制，本页固定 pageType=2 故不渲染
- （内嵌组件内）底部按钮组按 v-if="audit" 切换：audit 为真渲染「提交」「返 回」，否则渲染「批准」「拒绝」「返 回」

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 入口组件 projectEdit 的 created 与 mounted 都是空钩子，不发起任何页级请求；模板在渲染阶段挂载共享组件 supplyDemandEdit 并固定传入 :pageType="2"（props 默认值是 1，即供求模式），页面主体因此完全由该共享组件承担。；结果：首屏呈现项目合作的新增/编辑/审核表单，表单文案按 pageType=2 输出「项目名称」「项目分类」，供求类型下拉不渲染。 （证据：`src/views/publish/project/projectEdit.vue#L1-L2`, `src/views/publish/project/projectEdit.vue#L21-L27`, `src/views/publish/supplydemand/supplyDemandEdit.vue#L161-L166`）
2. **[created]** 条件：无条件 → 内嵌组件 supplyDemandEdit 的 created 钩子内同步发起：先调用 supplyTagList 拉取分类树（pageType === 2 时附加 params.type = 1），随后把 this.$route.query.id 写入 this.id；两次动作之间没有 await，按源码顺序同步发起、异步并发完成；若 id 为空则改为读取 localStorage 的草稿缓存 supplyDemandCache_<shId>。；结果：分类级联数据就绪，并确定当前是新增态（读本地草稿）还是编辑态（继续走详情回填）。 （证据：`src/views/publish/supplydemand/supplyDemandEdit.vue#L235-L241`, `src/views/publish/supplydemand/supplyDemandEdit.vue#L261-L284`）
3. **[created]** 条件：仅在 this.$route.query.id 非空（编辑态）时 → requestDetail() 调用 supplyDemandDetail({}, id) 请求 /supplyDemand/detail/{id}；errno !== 0 时只提示 errmsg 并终止；否则回填 thumbImg、title、tags、audit（决定底部按钮组走「提交」还是「批准/拒绝」）、phone、displayedPublisher、type，并用 await fullTask.getHtmlStr 把 COS 文本地址还原为富文本内容。；结果：编辑态表单完整回填，audit 为假时底部按钮组切换为「批准」「拒绝」「返 回」。 （证据：`src/views/publish/supplydemand/supplyDemandEdit.vue#L238-L240`, `src/views/publish/supplydemand/supplyDemandEdit.vue#L311-L330`, `src/views/publish/supplydemand/supplyDemandEdit.vue#L115-L124`）

## 四、用户核心交互流

### 提交/批准/拒绝项目合作内容（`flow_submit_or_audit`）
- **触发入口**：`「提交」/「批准」/「拒绝」按钮` / `@click="editInfo()"、@click="editInfo(1)"、@click="editInfo(-1)"`（`src/views/publish/supplydemand/supplyDemandEdit.vue#L115-L124`）
- **前置条件**：按钮组按 v-if="audit" 切换：编辑态详情返回的 audit 为真时显示「提交」，为假时显示「批准」「拒绝」；批准（val === 1）前依次校验：新增态未选发布会员、未填项目名称、未选发布时间、callable 为真但未填联系方式、未填项目详情；源码里还有一条 `if (this.type != 0 && !this.type)` 的供求类型校验，但本页 pageType=2 在 editInfo 开头已把 this.type 强制置为 2，该条件恒为假，属本页无法触发的死分支（「供求类型」下拉本身也不渲染）；「提交」「批准」「拒绝」三个按钮均带 v-prevent-re-click 防连点
  1. 条件：无条件 → editInfo(val) 先把 pageType === 2 时的 this.type 置为 2（项目合作），再组装 params：shId、type、title、tags、publishTime、thumbImg、content、phone、displayedPublisher、supplyTagIds（数组 join(',')）、supplyTagNames、consultModel、expireTime（有值时拼成 'YYYY-MM-DD 23:59:59'）。 → 结果：提交参数就绪。 （`src/views/publish/supplydemand/supplyDemandEdit.vue#L340-L368`）
  2. 条件：无条件（编辑态与新增态两个分支） → this.id 非空时补 params.id，且 val 非空时补 params.audit = val、val === 1 时再补 params.online = 1；this.id 为空时补 params.userName 与 params.audit = 1；最后无论走哪个分支都补 params.userId = this.userId（编辑态来自详情回填、新增态来自发布人选择）。 → 结果：完成新增/编辑与审核动作的参数分支。 （`src/views/publish/supplydemand/supplyDemandEdit.vue#L370-L380`）
  3. 条件：仅在 this.id && val 成立时（编辑态且是审核动作） → 先 await supplyDemandAudit({id: this.id, audit: val === 1}) 请求 /supplyDemand/audit——源码注释说明「掉这个接口审核 才会有消息」。 → 结果：审核结论先行落库并触发消息通知。 （`src/views/publish/supplydemand/supplyDemandEdit.vue#L382-L388`）
  4. 条件：无条件 → 先 await fullTask.setCosUrl(params.content) 把富文本 HTML 转存为 COS 文本地址并回写 params.content，再按 this.id 选择 updateSupplyDemand 或 createSupplyDemand 提交；隐藏字段 type 恒为 2。 → 结果：项目合作记录保存 / 审核结果落库。 （`src/views/publish/supplydemand/supplyDemandEdit.vue#L382-L391`）
  5. 条件：仅在保存接口返回 errno === 0 时 → 弹出 $confirm('批准成功/拒绝成功/修改成功/添加成功， 是否返回上一级？', '提示', {confirmButtonText: '返回上级', cancelButtonText: '取消'})；点击「返回上级」调用 returnBack()，点击「取消」留在本页；errno !== 0 时只提示 res.errmsg。 → 结果：成功后引导关闭页签并回退上一页（回退目标取决于浏览器历史）。 （`src/views/publish/supplydemand/supplyDemandEdit.vue#L390-L407`）

### 返回上一级（关闭页签并回退路由）（`flow_return_back`）
- **触发入口**：`「返 回」` / `@click="returnBack"`（`src/views/publish/supplydemand/supplyDemandEdit.vue#L118-L123`）
- **前置条件**：两个按钮分支（v-if="audit" 与 v-else）都常驻「返 回」按钮
  1. 条件：无条件 → 「返 回」调用 mixin 提供的 returnBack()：先 this.$closeTagView() 关闭当前标签页视图，再 this.$router.go(-1) 回退浏览器历史上一页（正常从「项目合作」列表进入时即该列表；直接打开本页时回退目标取决于历史记录）。 → 结果：关闭当前页签并返回上一页（返回/回退语义）。 （`src/common/mixin.js#L422-L426`, `src/views/publish/supplydemand/supplyDemandEdit.vue#L115-L124`）

### 选择项目配图（`flow_choose_thumb`）
- **触发入口**：`「选择图片」` / `@click="_choosePic"`（`src/views/publish/supplydemand/supplyDemandEdit.vue#L104`）
- **前置条件**：choose-pic 组件常驻挂载，:type="{ large: 'chamber', small: 'guide' }"，弹窗显隐由 chooseObj.vis 控制
  1. 条件：无条件 → _choosePic() 先清空 chooseObj.list，若 content 非空则用 getImgSrc(this.content) 提取正文图片作为可选列表，随后 chooseObj.vis = true 打开「选择图片」弹窗。 → 结果：打开图片选择弹窗（本页未传 chooseType、needCropper=false：弹窗内为「文章图片」列表与「常用图片/所有图片/系统图片」单选组，以及「上传原图」「上传图片」按钮；不出现相册分组，选图后也不进入裁剪）。 （`src/views/publish/supplydemand/supplyDemandEdit.vue#L421-L428`）
  2. 条件：仅在弹窗内选中或上传成功后 → 子组件关闭自身弹窗并 $emit('chooseSuccess', url)，父组件 chooseSuccess(item) 把 this.thumbImg 置为该图片地址，配图预览随 el-image 更新。 → 结果：项目配图 thumbImg 被替换并参与后续提交。 （`src/views/publish/supplydemand/supplyDemandEdit.vue#L430-L432`, `src/views/publish/supplydemand/supplyDemandEdit.vue#L92-L106`）


## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__views__publish__supplydemand__supplyDemandEdit`（`src/views/publish/supplydemand/supplyDemandEdit.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__views__publish__supplydemand__supplyDemandEdit`：页面主体完全由共享组件 supplyDemandEdit 承担（内含 chose-member-user 发布人选择、choose-pic 图片选择、135Editor 富文本；本页中组件自身还会调用 supplyTagList、supplyDemandDetail、supplyDemandAudit 以及 updateSupplyDemand / createSupplyDemand 等接口），其内部交互未在本页入口切片展开。（`src/views/publish/project/projectEdit.vue#L1-L2`, `src/views/publish/supplydemand/supplyDemandEdit.vue#L134-L150`）
- **[storage_write]** `localStorage:supplyDemandCache_<shId>`：新增态（this.id 为空）离开页面时在 beforeDestroy 写入完整草稿；新增成功后（beforAdd 为真）再移除该缓存；编辑态 `if (this.id) return` 直接跳过，不写缓存。（`src/views/publish/supplydemand/supplyDemandEdit.vue#L434-L461`）
- **[file_upload_cos]** `src/utils/fullInput.js#fullTask.setCosUrl`：提交前把富文本 content 上传转存为 COS 文本地址（uploadRichTextContent）；若内容已是 COS 地址或与旧值一致，则直接复用旧地址不再上传。（`src/utils/fullInput.js#L87-L104`, `src/views/publish/supplydemand/supplyDemandEdit.vue#L389-L390`）
- **[route_navigation]** `src/common/mixin.js#returnBack`：「返 回」按钮与保存成功后的「返回上级」都执行 $closeTagView() + $router.go(-1)，离开本页回退浏览器历史上一页（正常从「项目合作」列表进入时即该列表）。（`src/common/mixin.js#L422-L426`, `src/views/publish/supplydemand/supplyDemandEdit.vue#L398-L403`）

- **边界/异常**：入口组件 projectEdit 的 created() 与 mounted() 都是空方法，模板只有一行 <supplyDemandEdit :pageType="2"> → 本页入口组件自身不发起任何接口调用、不读写 Vuex，也不写 Storage（其 data 经 mixin 初始化时只读 localStorage 的 branchId / haveBranch）；所有首屏请求、按钮交互与缓存逻辑都在共享组件内产生，因此 backendAuthSummary 取 null。（`src/views/publish/project/projectEdit.vue#L1-L2`, `src/views/publish/project/projectEdit.vue#L21-L27`）
- **边界/异常**：新增态（this.id 为空）点击「批准」且尚未选择发布会员 → editInfo(1) 首项校验 `if (!this.id && !this.userId) return this.$message.warning('请选择发布会员')` 直接中断，不发起任何请求。（`src/views/publish/supplydemand/supplyDemandEdit.vue#L343-L345`）
- **边界/异常**：编辑态（this.$route.query.id 非空） → created 中走 requestDetail → supplyDemandDetail 回填；beforeDestroy 里 `if (this.id) return` 使编辑态不写草稿缓存。（`src/views/publish/supplydemand/supplyDemandEdit.vue#L238-L240`, `src/views/publish/supplydemand/supplyDemandEdit.vue#L434-L436`）
- **边界/异常**：pageType === 2（项目合作模式） → 「供求类型」下拉（v-if="pageType === 1"）不渲染，提交时 type 被强制置为 2，分类请求改带 params.type = 1 并走 supplyTagList（而非供求模式用的 getSupplyTagTree）。（`src/views/publish/supplydemand/supplyDemandEdit.vue#L15-L21`, `src/views/publish/supplydemand/supplyDemandEdit.vue#L268-L271`, `src/views/publish/supplydemand/supplyDemandEdit.vue#L340-L341`）
- **边界/异常**：新增态点击「提交」成功（beforAdd 被置真）后再次进入本页 → beforeDestroy 先写入草稿再移除 supplyDemandCache_<shId>，因此下一次新增不会带出已提交过的旧草稿。（`src/views/publish/supplydemand/supplyDemandEdit.vue#L391-L393`, `src/views/publish/supplydemand/supplyDemandEdit.vue#L456-L461`）
- **边界/异常**：共享组件的详情/审核/保存链路在 HTTP 或网络层失败（区别于业务响应 errno !== 0） → requestDetail 的 supplyDemandDetail(...).then(async ...) 与保存成功后的 $confirm(...).then(...) 都未挂 .catch：前者网络/HTTP 失败时后续回填全部不执行且产生未被业务捕获的 Promise rejection（全局 axios 拦截器另有统一错误提示），后者点「取消」时 rejection 无人接收、仅不回退页面；editInfo 中的 await supplyDemandAudit / await fullTask.setCosUrl 抛错时，其后的保存接口与成功弹窗同样不执行。（`src/views/publish/supplydemand/supplyDemandEdit.vue#L311-L336`, `src/views/publish/supplydemand/supplyDemandEdit.vue#L382-L407`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：页面行为全部委托给共享组件 supplyDemandEdit（本页中组件自身会调用 supplyTagList、supplyDemandDetail、supplyDemandAudit 与 updateSupplyDemand / createSupplyDemand 等接口，并使用 chose-member-user、choose-pic、135Editor 子组件）；该组件内部接口契约与全部交互细节未在本页入口切片展开，故本页 backendAuthSummary 取 null，业务请求的鉴权由组件自身发起的请求承担。（`src/views/publish/project/projectEdit.vue#L1-L2`, `src/views/publish/supplydemand/supplyDemandEdit.vue#L134-L150`）
