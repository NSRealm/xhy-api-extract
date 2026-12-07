# `/new/MemberGuideAdd` — 信息发布 > 编辑会员风采

- **`pageId`**：`new__MemberGuideAdd` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/publish/memberGuide/memberGuideAdd.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L390-L399`

## 一、页面概览

「编辑会员风采」页（/new/MemberGuideAdd）是「信息发布 -> 会员风采」的新增/编辑表单页：左侧内容面板由共享组件 contentDetail 承载（基本配置/模板库/素材库/样式四个 Tab，ref 暴露 addTemp 保存模板），正文由共享组件 135Editor 富文本编辑器承载，会员由 chose-member-user 远程搜索选择，风采配图由 choose-pic 弹窗选择并按 1:1 裁剪；公众号搬运组件 wxGzhMove 已在模板注册但入口方法 wxNewMove 未绑定，正常交互下弹窗不会出现。页面在 created 中读取 $route.query.id 区分新增/编辑：编辑态把 disabled 置 true（禁用分支机构与会员选择）并调用 /admin/member_guide/{id}/detail 回填，新增态在 @change 选中会员后调用 /admin/member_guide/{memberId}/userDetail 判断该会员是否已有风采。点「保存」「发布」经 $confirm 二次确认后按 isAdd 分支调用 /admin/member_guide/update 或 /admin/member_guide/add，成功后 returnBack() 执行 $closeTagView 并 $router.push 跳回列表页 /new/MemberGuide（pageId new__MemberGuide）。左侧菜单显隐由 permission.js 按后端返回的 res.path 重算 meta.hidden 决定，但登录后可直接通过 URL 访问本页，本路由未配置 meta.adminPerm。

## 二、四层权限与入口约束

- **访问入口**：业务入口是「信息发布 -> 会员风采」列表页（/new/MemberGuide，pageId new__MemberGuide）的新增/编辑跳转：带 query.id 进编辑态、不带进新增态。静态路由 /new/MemberGuideAdd（name MemberGuideAdd，title「编辑会员风采」）挂在「信息发布」(/new，title「信息发布」) 之下并声明 meta.hidden: true；若后端 res.path 下发该路径，左侧导航会显示「信息发布 -> 编辑会员风采」菜单项，已登录用户也可直接通过 URL 直达本页。
- **URL 参数**：id=会员风采 ID（读取自 this.$route.query.id，L156）：存在即编辑态——disabled=true、memberId=id、isAdd=false 并立即请求风采详情；不存在即新增态（isAdd 保持 true、memberId 为空）；不读取 route params（contract routeParamsRead 为空），机构/会员等上下文来自 this.branchIdMixin、this.haveBranch 与 $getShId()

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/MemberGuideAdd`） · 静态隐藏：`True`
- 路由注册在 asyncRouterMap 的 /new 分组下，静态 meta 声明 hidden: true 但未配置 meta.adminPerm（src/router/index.js#L390-L399）
- 左侧导航显隐由 permission.js 的 getAddRoute 重新计算：无 meta.adminPerm 的子路由执行 child.meta.hidden = !checkPathExistence(role, route[i].path, path)，即按后端 ChamberDetail 返回的 res.path 是否包含 /new/MemberGuideAdd 决定（src/permission.js#L42-L44）——静态 hidden 会被该重算值覆盖：后端返回该路径时菜单显示，未返回时隐藏
- 该路由不在 permission.js 的硬编码隐藏名单内（hardcodedHiddenOverrides 为空），也不参与 /activitySet 的子路由特例隐藏逻辑
- 以上规则只影响左侧导航显隐，不影响路由注册与 URL 直达

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 whiteList（['/printf','/certAutoForNode','/member-view-iframe','/audit-user-iframe','/subFormList']）内，进入前须通过登录态校验：getShId() / getAdminId() / getAuthorization() 任一缺失即 next({path:'/login'})（src/permission.js#L135、#L158-L168）
- 登录后 loadChamberRoutes 把动态路由整表 router.addRoutes 注册，beforeEach 仅按登录态与 to.matched[].meta.adminPerm 拦截，本路由未配置 meta.adminPerm，故不按 res.path 拦截 URL 直达，也无 proRouter 物理裁剪
- keepAlive=false；meta.forceRefresh=true 使框架层 router-view 的 key 取 $route.fullPath（src/views/Home.vue#L178），同一路径切换不同 query.id 会重建页面并重新执行 created

### 2.3 页内控件门控（`uiElementGuards`）
- 分支机构 el-form-item 仅在 v-if="haveBranch && !branchIdMixin" 时渲染（haveBranch = getLocal('haveBranch')*1、branchIdMixin = getLocal('branchId')*1，见 src/common/mixin.js#L25-L26）
- 分支机构 el-select 与 chose-member-user 会员选择器均绑定 :disabled="disabled"：编辑态（created 中 this.disabled = true）下两者被禁用，新增态可操作
- 「单位名称」「单位职务」两个 el-input 固定 :disabled="true"，只能由所选会员数据带出，不可手工输入
- 风采配图预览 el-image 与右上角移除图标 el-icon-circle-close 均受 v-if="thumbImg" 控制，未选图时不渲染
- 正文编辑器外层 div 使用 v-show="contentStyle !== 3"：展现形式=标准模板(3) 时不显示 135Editor，正文自定义(1)/完全自定义(2) 时显示（编辑器仍挂载并绑定 v-model="article"）
- 「保存」按钮受 v-if="publishStatus !== 1" 控制：详情回填 publishStatus===1（已发布）后隐藏，只剩「发布」；「发布」与「返 回」始终显示
- wxGzhMove 弹窗显隐由 wxNews.vis 控制（初始 false），模板内无任何绑定调用 wxNewMove()，故该弹窗在正常交互中保持隐藏

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 4 条业务接口（GET /admin/member_guide/{id}/detail、GET /admin/member_guide/{memberId}/userDetail、POST /admin/member_guide/update、POST /admin/member_guide/add）均匹配 xhy-api 后端契约，鉴权级别为 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；全局 Axios 封装另外自动注入 shId / branchId 公共参数并附加 MD5 签名（sign / signTimeStamp 请求头）。

## 三、首屏初始化序列

1. **[created]** 条件：仅在 this.$route.query.id 为真（编辑态）；新增态（无 id）跳过本步，不发起任何页级接口 → created 中解构 let {id} = this.$route.query，命中后置 this.disabled = true、this.memberId = id、this.isAdd = false 并调用 this.requestId(id)；requestId 以 (shId: this.$getShId(), id) 调用 memberGuideDetail。该调用未加 await，created 继续向下执行；requestId 内部按 res.errno !== 0 提前 return 并 warning，否则把 data 逐字段回填：changeBranchId、companyName、companyJob、thumbImg、snapshot、article（await fullTask.getHtmlStr 转换）、jobId、publishStatus、contentStyle（Number 转换）、shareTitle、choseMemberId。（覆盖 `callId`: new__MemberGuideAdd__c001__memberGuideDetail）；结果：编辑态表单被完整回填；当 detail 返回非空 memberId 时 choseMemberId 变化触发 chose-member-user 的 selectedMemberId watcher → getMemberDetail()（内部 memberCardInfo + memberJobListNew，属组件内部接口，不占用本页 4 条 callId），把会员卡片补进下拉选项。 （证据：`src/views/publish/memberGuide/memberGuideAdd.vue#L155-L168`, `src/views/publish/memberGuide/memberGuideAdd.vue#L196-L219`, `src/components/util/choseMemberUser.vue#L76-L91`, `src/utils/fullInput.js#L57-L68`）
2. **[created]** 条件：无条件 → setUeditorConfig() 把 this.initialFrameHeight 设为 window.innerHeight - 172，该值作为 contentDetail 的 :h 与 135Editor 的 :config-height（initialFrameHeight - 82）来源。；结果：左侧内容面板与正文编辑器的高度在组件创建时按 window.innerHeight - 172 计算一次（页面未监听 resize，窗口尺寸变化后不会重算）；keepAlive=false，不存在 activated 激活钩子。 （证据：`src/views/publish/memberGuide/memberGuideAdd.vue#L167`, `src/views/publish/memberGuide/memberGuideAdd.vue#L175-L177`, `src/views/publish/memberGuide/memberGuideAdd.vue#L5`, `src/views/publish/memberGuide/memberGuideAdd.vue#L73`）

## 四、用户核心交互流

### 选择会员并判断是否已有会员风采（`flow_select_member`）
- **触发入口**：`会员选择（chose-member-user，placeholder「姓名,单位搜索」）` / `@change="handleChange"`（`src/views/publish/memberGuide/memberGuideAdd.vue#L21-L26`）
- **前置条件**：仅在新增态可操作：编辑态下 chose-member-user 绑定 :disabled="disabled"（disabled=true）被禁用；搜索参数为 {branchId: this.branchIdMixin || this.changeBranchId || 0, containOffer: 1}，即按当前分会（或默认本会 0）过滤并附加 containOffer: 1
  1. 条件：无条件 → handleChange(item) 先清空 this.article，再用选择器回报的 item 回填 memberId / jobId / companyName / companyJob；随后仅在 this.memberId 为真时调用 this.requestUser(this.memberId)。 → 结果：会员与单位信息联动填充；清空选择时收到空对象，只清空字段、不发起风采查询。 （`src/views/publish/memberGuide/memberGuideAdd.vue#L221-L229`）
  2. 条件：仅在 this.memberId 非空（清空选择时不触发） → requestUser(memberId) 以 (shId: this.$getShId(), memberId) 调用 memberGuideUserDetail 查询该会员是否已有风采；errno===0 时回填 thumbImg、article（await fullTask.getHtmlStr 转换）、publishStatus，并按响应是否存在 id 属性改写状态：hasOwnProperty('id') 为真则 isAdd=false 且 memberId=res.id（风采 id），否则 isAdd=true。（`callId`: new__MemberGuideAdd__c002__memberGuideUserDetail） → 结果：决定后续保存走 update 还是 add；errno!==0 时仅 $message.warning(errmsg)，isAdd/memberId 保持原值。 （`src/views/publish/memberGuide/memberGuideAdd.vue#L228`, `src/views/publish/memberGuide/memberGuideAdd.vue#L232-L254`）

### 切换分支机构并复位已选会员（`flow_change_branch`）
- **触发入口**：`请选择分支机构(默认本会)` / `@change="changeBranch"`（`src/views/publish/memberGuide/memberGuideAdd.vue#L9-L19`）
- **前置条件**：下拉框仅在 v-if="haveBranch && !branchIdMixin" 时渲染：协会已开通分会且当前登录未锁定分会；编辑态下 :disabled="disabled" 禁止切换分支机构
  1. 条件：无条件 → changeBranch() 调用 this.$refs.choseMember?.reset() 复位会员选择器；reset() 在 choseType==='member' 分支清空 memberId 与 options 后 $emit('change', item || {}) 抛出空对象，父级 handleChange 收到空对象即清空 memberId / jobId / companyName / companyJob（此时 this.memberId 为空，不会再调 requestUser）。 → 结果：切换分支后强制重选会员，避免把跨分会的会员风采挂到当前分会；下一次远程搜索按新的 branchId 过滤。 （`src/views/publish/memberGuide/memberGuideAdd.vue#L191-L193`, `src/components/util/choseMemberUser.vue#L142-L171`, `src/views/publish/memberGuide/memberGuideAdd.vue#L22-L25`）

### 上传/选择风采配图（`flow_choose_thumb`）
- **触发入口**：`选择图片` / `@click="_choosePic"`（`src/views/publish/memberGuide/memberGuideAdd.vue#L52`）
- **前置条件**：按钮始终渲染，无 v-if / :disabled 前置条件
  1. 条件：无条件 → _choosePic() 先清空 chooseObj.list；若 this.article 非空则用 getImgSrc(this.article) 提取正文中已有图片作为候选，然后置 chooseObj.vis = true 打开共享组件 choose-pic（chooseType="guide"、needCropper=true、type={ large: 'member', small: 'guide' }）。 → 结果：弹窗打开；chooseType='guide' 时裁剪比例固定 1:1（提示建议 700*700 以上），且 guide 被排除在首次打开的常用图片列表请求之外，不额外拉取相册图片。 （`src/views/publish/memberGuide/memberGuideAdd.vue#L348-L356`, `src/views/publish/memberGuide/memberGuideAdd.vue#L88-L89`, `src/components/choosePic/index.vue#L358-L360`, `src/components/choosePic/index.vue#L392-L405`）
  2. 条件：仅在 choose-pic 抛出 chooseSuccess（用户选中并裁剪图片完成）时 → chooseSuccess(res) 把返回的图片地址同时写入 this.thumbImg 与 this.snapshot。 → 结果：配图预览出现（el-image 受 v-if="thumbImg" 控制）并生成移除图标；提交时 thumbImg 与 snapshot 一起上送。 （`src/views/publish/memberGuide/memberGuideAdd.vue#L321-L324`, `src/views/publish/memberGuide/memberGuideAdd.vue#L38-L54`）

### 移除已选风采配图（`flow_clear_thumb`）
- **触发入口**：`配图右上角移除图标（el-icon-circle-close）` / `@click="() => {thumbImg = ''}"`（`src/views/publish/memberGuide/memberGuideAdd.vue#L50-L51`）
- **前置条件**：v-if="thumbImg"：仅已选配图时显示该图标
  1. 条件：无条件 → 模板内联箭头函数把 this.thumbImg 置空字符串。 → 结果：配图预览与移除图标消失；注意 this.snapshot 未被清空，随后保存仍会上送原截图值。 （`src/views/publish/memberGuide/memberGuideAdd.vue#L50-L51`, `src/views/publish/memberGuide/memberGuideAdd.vue#L321-L324`）

### 把正文保存为内容模板（`flow_save_template`）
- **触发入口**：`135编辑器工具栏「保存为模板」` / `@addTemp-editor="saveTemp"（编辑器内部 $bus.$on('savetemp-editor') → saveTemp() → $emit(`addTemp-${this.id}`, content)）`（`src/views/publish/memberGuide/memberGuideAdd.vue#L73`, `src/components/135Editor.vue#L224-L227`, `src/components/135Editor.vue#L297-L302`）
- **前置条件**：正文编辑器可见：外层 div v-show="contentStyle !== 3"，展现形式为「标准模板」(3) 时不可用；编辑器内容非空，否则 135Editor.saveTemp 直接 $message.warning('内容为空，无法保存模板！') 并中断
  1. 条件：无条件 → saveTemp(content) 调用 this.$refs.edit.addTemp(content, 3)：contentDetail 把内容写入 addQuery.template、addQuery.type=3 并置 addType=true，弹出「请选择保存类型」弹窗（保存为模板 / 保存为样式）。 → 结果：模板保存入口打开；后续写入由共享组件内部完成，不占用本页 4 条 callId。 （`src/views/publish/memberGuide/memberGuideAdd.vue#L171-L173`, `src/components/contentDetail/index.vue#L151-L157`, `src/components/contentDetail/index.vue#L42-L71`）
  2. 条件：仅在弹窗中选择「保存为模板」并在「请输入模板名称」弹窗填写名称后（contentDetail 内部 _addTemp） → contentDetail._addTemp() 组装 { ...addQuery, shId: this.$getShId(), useType: 1 } 调用 addTemplate（POST /admin/infoApp/newsTemplate/create）；未填模板名称则只 warning「请输入模板名称!」。 → 结果：保存成功（errno===0）时提示成功并刷新模板库列表；否则按 errmsg 提示，模板不落库。 （`src/components/contentDetail/index.vue#L159-L174`, `src/components/contentDetail/tempLoad.vue#L108-L113`, `src/api/new.js#L30-L32`）

### 从内容面板模板库/素材库插入正文（`flow_insert_from_content_detail`）
- **触发入口**：`contentDetail 左侧面板「模板库」/「素材库」Tab 的确认操作` / `@confirmTemp="confirmTemp" / @confirmImg="confirmImg"`（`src/views/publish/memberGuide/memberGuideAdd.vue#L5-L6`）
- **前置条件**：内容面板未折叠（contentDetail 的隐藏按钮 isHidden 未生效），且已切到对应 Tab
  1. 条件：仅在 contentDetail 抛出 confirmTemp 事件时（模板库/样式库确认） → confirmTemp(html, usage) 按 usage 分支：usage * 1 === 1 时 this.article = html（覆盖），否则 this.article += html（追加）。 → 结果：正文以覆盖或追加两种方式写入编辑器绑定值 article。 （`src/views/publish/memberGuide/memberGuideAdd.vue#L179-L185`, `src/components/contentDetail/index.vue#L139-L141`）
  2. 条件：仅在 contentDetail 抛出 confirmImg 事件时（素材库选图确认） → confirmImg(imgNode) 把 imgLibLoad 生成的图片节点直接追加到 this.article。 → 结果：正文末尾插入图片节点，135Editor 通过 v-model 同步显示。 （`src/views/publish/memberGuide/memberGuideAdd.vue#L187-L189`, `src/components/contentDetail/index.vue#L143-L145`, `src/components/contentDetail/index.vue#L15-L21`）

### 保存或发布会员风采（`flow_save_or_publish`）
- **触发入口**：`「保存」/「发布」` / `@click="save(0)" / @click="save(1)"`（`src/views/publish/memberGuide/memberGuideAdd.vue#L78-L81`）
- **前置条件**：this.memberId 非空，否则 save 直接 $message.warning('请选择会员，再进行操作') 并中断；「保存」按钮受 v-if="publishStatus !== 1" 控制：已发布风采只能「发布」；二次确认弹窗 $confirm(`您确定要${type === 1 ? '发布' : '保存'}吗？`, '提示', { type: 'warning' })，点取消则不发起任何请求
  1. 条件：无条件 → save(type) 先校验 this.memberId；随后按 this.isAdd 分流：!this.isAdd 走 update(type)，this.isAdd 走 add(type)。 → 结果：进入「更新已有风采」或「新增风采」分支。 （`src/views/publish/memberGuide/memberGuideAdd.vue#L256-L265`）
  2. 条件：仅在确认弹窗点「确定」且 this.isAdd === false（编辑已有风采） → update(type) 组装 params：article、thumbImg、snapshot、foreword=article.replace(/<[^>]*>|/g, "").replace(/&nbsp;/gi, "").slice(0, 50)、shId、id=this.memberId（风采 id）、publishStatus=type、contentStyle=this.contentStyle || null、shareTitle、branchId=this.changeBranchId；置 isLoading=true，await fullTask.setCosUrl(params.article) 把富文本换成 COS .txt 地址后调用 memberGuideUpdate(params)，成功后 $message.success 并 returnBack()。（`callId`: new__MemberGuideAdd__c003__memberGuideUpdate） → 结果：更新成功后 $closeTagView 关闭标签并跳回列表页；errno!==0 只按 errmsg 警告，isLoading 复位。 （`src/views/publish/memberGuide/memberGuideAdd.vue#L267-L292`, `src/utils/fullInput.js#L88-L104`）
  3. 条件：仅在确认弹窗点「确定」且 this.isAdd === true（该会员尚无风采） → add(type) 组装 params：article、thumbImg、snapshot、foreword（同上截取规则）、shId、publishStatus=type、memberId=this.memberId、jobId=this.jobId、contentStyle=this.contentStyle || null、shareTitle（不含 branchId）；置 isLoading=true，await fullTask.setCosUrl(params.article) 后调用 memberGuideAdd(params)。（`callId`: new__MemberGuideAdd__c004__memberGuideAdd） → 结果：新增成功后提示并 returnBack() 跳回列表页；errno!==0 只警告。 （`src/views/publish/memberGuide/memberGuideAdd.vue#L294-L319`, `src/utils/fullInput.js#L88-L104`）
  4. 条件：仅在接口返回 res.errno === 0 → 调用 returnBack()：先 $closeTagView() 关闭当前标签页（commit SET_NEED_REFRESH 并 dispatch delVisitedViews），再 $router.push({ path: '/new/MemberGuide' }) 跳回会员风采列表页（pageId new__MemberGuide）。 → 结果：回到列表页并按需刷新列表数据。 （`src/views/publish/memberGuide/memberGuideAdd.vue#L289`, `src/views/publish/memberGuide/memberGuideAdd.vue#L316`, `src/views/publish/memberGuide/memberGuideAdd.vue#L326-L331`, `src/common/index.js#L250-L260`）

### 放弃编辑返回会员风采列表（`flow_return_back`）
- **触发入口**：`返 回` / `@click="returnBack()"`（`src/views/publish/memberGuide/memberGuideAdd.vue#L82`）
- **前置条件**：无前置条件，也不做未保存内容拦截
  1. 条件：无条件 → returnBack() 先 $closeTagView() 关闭当前标签页，再 $router.push({ path: '/new/MemberGuide' }) 返回会员风采列表页 new__MemberGuide。 → 结果：未提交的编辑内容直接丢弃（无二次确认），列表页重新挂载。 （`src/views/publish/memberGuide/memberGuideAdd.vue#L326-L331`, `src/common/index.js#L250-L260`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `new__MemberGuideAdd__c001__memberGuideDetail` | requestId | `GET /admin/member_guide/{*}/detail` | `adea0c60352561b6fd3b712e26ea6dbac2cf2e0811b63b45d60193e44a1f075e` | - | `src/views/publish/memberGuide/memberGuideAdd.vue#L197-L200` |
| `new__MemberGuideAdd__c002__memberGuideUserDetail` | requestUser | `GET /admin/member_guide/{*}/userDetail` | `cbec80d9f89d84b720e9f95728358fdf7b2918731f076587499d44b17a046443` | - | `src/views/publish/memberGuide/memberGuideAdd.vue#L233-L236` |
| `new__MemberGuideAdd__c003__memberGuideUpdate` | update | `POST /admin/member_guide/update` | `2cacad1aee5a2d14e4539ffb4f294f3430bd9fcd2914785257e87ccb142c6e9b` | - | `src/views/publish/memberGuide/memberGuideAdd.vue#L286` |
| `new__MemberGuideAdd__c004__memberGuideAdd` | add | `POST /admin/member_guide/add` | `83b7e8e2b628fec0750a8284767e4b4c96b34cdba2cab419229a7ea9fa6077c8` | - | `src/views/publish/memberGuide/memberGuideAdd.vue#L313` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `new__MemberGuideAdd__c001__memberGuideDetail` | `data.branchId` | `branchId` | 是 | - | `src/views/publish/memberGuide/memberGuideAdd.vue#L204` |
| `new__MemberGuideAdd__c001__memberGuideDetail` | `data.companyName` | `companyName` | 是 | - | `src/views/publish/memberGuide/memberGuideAdd.vue#L206` |
| `new__MemberGuideAdd__c001__memberGuideDetail` | `data.companyJob` | `companyJob` | 是 | - | `src/views/publish/memberGuide/memberGuideAdd.vue#L207` |
| `new__MemberGuideAdd__c001__memberGuideDetail` | `data.thumbImg` | `thumbImg` | 是 | - | `src/views/publish/memberGuide/memberGuideAdd.vue#L208` |
| `new__MemberGuideAdd__c001__memberGuideDetail` | `data.snapshot` | `snapshot` | 是 | - | `src/views/publish/memberGuide/memberGuideAdd.vue#L209` |
| `new__MemberGuideAdd__c001__memberGuideDetail` | `data.article` | `article` | 是 | - | `src/views/publish/memberGuide/memberGuideAdd.vue#L210` |
| `new__MemberGuideAdd__c001__memberGuideDetail` | `data.jobId` | `jobId` | 是 | - | `src/views/publish/memberGuide/memberGuideAdd.vue#L212` |
| `new__MemberGuideAdd__c001__memberGuideDetail` | `data.publishStatus` | `publishStatus` | 是 | - | `src/views/publish/memberGuide/memberGuideAdd.vue#L213` |
| `new__MemberGuideAdd__c001__memberGuideDetail` | `data.contentStyle` | `contentStyle` | 是 | - | `src/views/publish/memberGuide/memberGuideAdd.vue#L216` |
| `new__MemberGuideAdd__c001__memberGuideDetail` | `data.shareTitle` | `shareTitle` | 是 | - | `src/views/publish/memberGuide/memberGuideAdd.vue#L217` |
| `new__MemberGuideAdd__c001__memberGuideDetail` | `data.memberId` | `memberId` | 是 | - | `src/views/publish/memberGuide/memberGuideAdd.vue#L218` |
| `new__MemberGuideAdd__c002__memberGuideUserDetail` | `data.thumbImg` | `thumbImg` | 是 | - | `src/views/publish/memberGuide/memberGuideAdd.vue#L239` |
| `new__MemberGuideAdd__c002__memberGuideUserDetail` | `data.article` | `article` | 是 | - | `src/views/publish/memberGuide/memberGuideAdd.vue#L240` |
| `new__MemberGuideAdd__c002__memberGuideUserDetail` | `data.publishStatus` | `publishStatus` | 是 | - | `src/views/publish/memberGuide/memberGuideAdd.vue#L241` |
| `new__MemberGuideAdd__c002__memberGuideUserDetail` | `data.id` | `id` | 是 | - | `src/views/publish/memberGuide/memberGuideAdd.vue#L246` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__contentDetail__index`（`src/components/contentDetail/index.vue`，确定性：`conditional`）
  - `comp__components__util__choseMemberUser`（`src/components/util/choseMemberUser.vue`，确定性：`conditional`）
  - `comp__components__135Editor`（`src/components/135Editor.vue`，确定性：`conditional`）
  - `comp__components__choosePic__index`（`src/components/choosePic/index.vue`，确定性：`conditional`）
  - `comp__components__wxGzhMove__wxGzhMove`（`src/components/wxGzhMove/wxGzhMove.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `new__MemberGuide`（参数：无，`src/views/publish/memberGuide/memberGuideAdd.vue#L328-L330`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__contentDetail__index`：页面主体左侧挂载内容面板 contentDetail（ref="edit"，:h=initialFrameHeight），含基本配置/模板库/素材库/样式四个 Tab，并暴露 addTemp 供「保存为模板」使用，内部经 addTemplate 落库。（`src/views/publish/memberGuide/memberGuideAdd.vue#L5-L70`, `src/components/contentDetail/index.vue#L1-L21`, `src/components/contentDetail/index.vue#L151-L194`）
- **[shared_component_open]** `comp__components__util__choseMemberUser`：会员远程搜索选择器（:selectedMemberId=String(choseMemberId || '')，:params 携带 branchId 与 containOffer:1）；编辑态回填 choseMemberId 后由组件 created/watcher 调 memberCardInfo 与 memberJobListNew 补全选项。（`src/views/publish/memberGuide/memberGuideAdd.vue#L21-L26`, `src/components/util/choseMemberUser.vue#L76-L91`, `src/components/util/choseMemberUser.vue#L99-L140`）
- **[shared_component_open]** `comp__components__135Editor`：正文富文本编辑器（UEditor 封装，v-model="article"，:config-height=initialFrameHeight-82）；工具栏 savetemp 经 $bus 事件触发 saveTemp 发出 addTemp-editor。（`src/views/publish/memberGuide/memberGuideAdd.vue#L72-L74`, `src/components/135Editor.vue#L224-L227`, `src/components/135Editor.vue#L297-L302`）
- **[shared_component_open]** `comp__components__choosePic__index`：配图选择弹窗，:chooseObj="chooseObj" 控制显隐（chooseObj.vis 由 _choosePic 置 true）、needCropper=true、chooseType="guide"、:type={large:'member',small:'guide'}，选图完成回调 chooseSuccess。（`src/views/publish/memberGuide/memberGuideAdd.vue#L52`, `src/views/publish/memberGuide/memberGuideAdd.vue#L88-L89`, `src/views/publish/memberGuide/memberGuideAdd.vue#L348-L356`）
- **[shared_component_open]** `comp__components__wxGzhMove__wxGzhMove`：公众号搬运弹窗组件已挂在模板中（:wxNews="wxNews"，@moveSuccess="moveSuccess"），但页内无任何绑定把 wxNews.vis 置 true（wxNewMove 未绑定），正常交互下弹窗不会打开。（`src/views/publish/memberGuide/memberGuideAdd.vue#L90`, `src/views/publish/memberGuide/memberGuideAdd.vue#L333-L346`, `src/components/wxGzhMove/wxGzhMove.vue#L55-L79`）
- **[route_navigation]** `new__MemberGuide`：returnBack() 先 $closeTagView() 关闭当前标签页，再 $router.push({ path: '/new/MemberGuide' }) 返回会员风采列表页；保存/发布成功与「返 回」按钮共用该逻辑。（`src/views/publish/memberGuide/memberGuideAdd.vue#L326-L331`, `src/views/publish/memberGuide/memberGuideAdd.vue#L289`, `src/views/publish/memberGuide/memberGuideAdd.vue#L316`）
- **[file_upload_cos]** `src/api/cos.js#uploadRichTextContent`：保存/发布前 await fullTask.setCosUrl(params.article)：正文不是 .txt 富文本地址时经 uploadRichTextContent 请求 COS 临时凭证（requestCosAuth）并 putObject 上传为 fullInput-*.txt，返回 COS 地址作为 article 提交；已是 .txt 地址或内容未变时复用旧地址。（`src/views/publish/memberGuide/memberGuideAdd.vue#L285`, `src/views/publish/memberGuide/memberGuideAdd.vue#L312`, `src/utils/fullInput.js#L88-L104`, `src/api/cos.js#L209-L232`）
- **[vuex_write]** `Vuex:SET_NEED_REFRESH / tagsView.visitedViews`：$closeTagView()（Vue.prototype.$closeTagView = closeTagView）先 commit SET_NEED_REFRESH=true，再 dispatch delVisitedViews 移除当前路由对应的已访问标签。（`src/common/index.js#L250-L260`, `src/main.js#L55`, `src/views/publish/memberGuide/memberGuideAdd.vue#L327`）

- **边界/异常**：未选择会员（this.memberId 为空）就点「保存」或「发布」 → save(type) 直接 return this.$message.warning('请选择会员，再进行操作')，不进入 update/add，不发任何请求。（`src/views/publish/memberGuide/memberGuideAdd.vue#L257-L258`）
- **边界/异常**：详情接口 /admin/member_guide/{id}/detail 返回 res.errno !== 0 → requestId 立即 return this.$message.warning(res.errmsg)，后续字段全部不回填：编辑态表单保持空白（disabled=true 仍生效），提交时会把空值/旧值原样上送。（`src/views/publish/memberGuide/memberGuideAdd.vue#L201`, `src/views/publish/memberGuide/memberGuideAdd.vue#L203-L219`）
- **边界/异常**：/admin/member_guide/{memberId}/userDetail 返回 res.errno !== 0 → 仅 $message.warning(res.errmsg)，不修改 isAdd / memberId，保存时仍按 handleChange 阶段填好的会员信息与既有 isAdd 判断分支。（`src/views/publish/memberGuide/memberGuideAdd.vue#L249-L253`）
- **边界/异常**：userDetail 返回的 data 中没有 id 字段（该会员还没有风采） → 走 else 分支置 this.isAdd = true，随后「保存/发布」调用 memberGuideAdd（新增）；若响应含 id，则 isAdd=false 且 memberId 被改写为该风采 id，调用 memberGuideUpdate（更新）。（`src/views/publish/memberGuide/memberGuideAdd.vue#L243-L250`）
- **边界/异常**：详情返回的 memberId 为空（风采未绑定会员） → choseMemberId 为空字符串，chose-member-user 的 selectedMemberId watcher 条件 this.memberId && this.getMemberDetail() 不成立，下拉不预置会员卡片，也不补拉 memberCardInfo。（`src/views/publish/memberGuide/memberGuideAdd.vue#L218`, `src/components/util/choseMemberUser.vue#L76-L91`）
- **边界/异常**：风采已发布（详情回填 publishStatus === 1） → 「保存」按钮 v-if="publishStatus !== 1" 不成立而被隐藏，只剩「发布」，只能以 publishStatus=1 再次提交。（`src/views/publish/memberGuide/memberGuideAdd.vue#L78-L80`, `src/views/publish/memberGuide/memberGuideAdd.vue#L213`）
- **边界/异常**：展现形式选择「标准模板」(contentStyle === 3) → 正文编辑器外层 div 的 v-show="contentStyle !== 3" 隐藏 135Editor（组件仍挂载），article 仍随保存参数提交；contentStyle 为 0 或空串时按 this.contentStyle || null 提交 null。（`src/views/publish/memberGuide/memberGuideAdd.vue#L72`, `src/views/publish/memberGuide/memberGuideAdd.vue#L276`, `src/views/publish/memberGuide/memberGuideAdd.vue#L304`）
- **边界/异常**：点配图右上角移除图标清空 thumbImg 后直接保存 → 只清空 thumbImg，snapshot 仍保留上一次 chooseSuccess 写入的地址，提交的 snapshot 与配图不一致。（`src/views/publish/memberGuide/memberGuideAdd.vue#L50-L51`, `src/views/publish/memberGuide/memberGuideAdd.vue#L321-L324`）
- **边界/异常**：方法 wxNewMove()：模板未绑定任何 @click 入口，页面也没有对应按钮 → wxNews.vis 恒为 false，「从微信公众号搬运文章」弹窗不可达，getWechatNews/getArticleFromWx 与 moveSuccess 处理器在本页不会触发——该方法是未绑定的死代码。（`src/views/publish/memberGuide/memberGuideAdd.vue#L90`, `src/views/publish/memberGuide/memberGuideAdd.vue#L333-L346`, `src/views/publish/memberGuide/memberGuideAdd.vue#L141-L144`, `src/components/wxGzhMove/wxGzhMove.vue#L55-L79`）
- **边界/异常**：编辑后不保存直接点「返 回」 → returnBack 无未保存拦截与 $confirm，直接 $closeTagView + $router.push('/new/MemberGuide')，编辑内容丢弃。（`src/views/publish/memberGuide/memberGuideAdd.vue#L326-L331`, `src/views/publish/memberGuide/memberGuideAdd.vue#L82`）
- **边界/异常**：正文为空或只有空标签 → 页面无 el-form 校验规则（formValidationRules 为空），除 memberId 外不做必填校验：article 为空仍可保存，foreword 由 article 去标签后截 50 字可能得到空串上送。（`src/views/publish/memberGuide/memberGuideAdd.vue#L268-L279`, `src/views/publish/memberGuide/memberGuideAdd.vue#L295-L306`, `src/views/publish/memberGuide/memberGuideAdd.vue#L257-L258`）
- **边界/异常**：保存/发布时正文转 COS 地址失败（await fullTask.setCosUrl 抛出） → update/add 的 $confirm .then 回调是 async 函数，await 处抛出即中断：memberGuideUpdate / memberGuideAdd 不会发起，而 isLoading 已在 await 之前置 true，按钮 loading 会一直停留；该回调没有 try/catch，也没有在外层 $confirm 上挂 .catch，产生未被捕获的 Promise rejection。注意 memberGuideUpdate/add 自己的 .catch(() => this.isLoading = false) 只覆盖接口请求本身，覆盖不到 setCosUrl 阶段。（`src/views/publish/memberGuide/memberGuideAdd.vue#L283-L291`, `src/views/publish/memberGuide/memberGuideAdd.vue#L310-L318`）
- **边界/异常**：确认弹窗点「取消」 → $confirm 的 then 不执行：isLoading 不变、不发 update/add 请求，页面停留在编辑态；update/add 的 $confirm 只挂了 .then、没有 .catch，取消时 $confirm 的 rejection 未被捕获（控制台出现未捕获的 Promise rejection）。（`src/views/publish/memberGuide/memberGuideAdd.vue#L281-L291`, `src/views/publish/memberGuide/memberGuideAdd.vue#L308-L318`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：contentDetail（模板库/素材库/样式库与 addTemplate 落库）、choose-pic（相册/上传/裁剪，内部 6 个接口）、chose-member-user（memberCardInfo、memberJobListNew 等 5 个接口）、135Editor（UEditor 实例与 COS 直传）的内部交互未展开在本页切片，其内部请求不计入本页 4 条 callId。（`src/views/publish/memberGuide/memberGuideAdd.vue#L5-L90`, `src/components/contentDetail/index.vue#L151-L194`, `src/components/choosePic/index.vue#L392-L405`, `src/components/util/choseMemberUser.vue#L99-L140`）
- **[other]**（`refId=None`）：本页契约仅登记 4 条页级 apiCalls；正文 .txt 的下载（axios 直连 COS）与上传（uploadRichTextContent → requestCosAuth + putObject）经 src/utils/fullInput.js 的 fullTask 发起，未被页级契约收集，仅在本叙述的 sideEffects/edgeCases 中说明。（`src/utils/fullInput.js#L30-L50`, `src/utils/fullInput.js#L88-L104`, `src/api/cos.js#L209-L232`）
- **[runtime_dependent]**（`refId=None`）：initialFrameHeight = window.innerHeight - 172 只在 created 中计算一次（无 resize 监听），contentDetail 的 :h 与 135Editor 的 :config-height 像素值取决于打开页面时的窗口高度；此外正文是否命中 isFullInputTxtFile（COS .txt 地址）决定回填时是否走下载与 CDN 替换分支。（`src/views/publish/memberGuide/memberGuideAdd.vue#L175-L177`, `src/utils/fullInput.js#L57-L68`）
