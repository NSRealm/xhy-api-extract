# `/new/ChamberGuideModify` — 信息发布 > 编辑社团介绍

- **`pageId`**：`new__ChamberGuideModify` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/publish/chamberGuide/chamberGuideModify.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L371-L379`

## 一、页面概览

「编辑社团介绍」页（/new/ChamberGuideModify）是社团介绍栏目的新增/编辑表单页，由列表页 new__ChamberGuide 的「添加介绍」「编辑」跳转进入：左侧 contentDetail 面板（基本配置/模板库/素材库/样式四个 Tab，默认「基本配置」承载表单项）+ 中部 135Editor 富文本编辑器 + 右侧「保存/发布/返回」按钮组，表单维护栏目名称、发布时间、栏目配图（choose-pic 选图）与文章摘要。页面在 created 中从 $route.query 回退到 Vuex selectedChaItem 取 maxNum/id，id 非空时调用 /admin/infoApp/chamber_guide/{id}/detail 回填并取回 COS 富文本正文；保存/发布经二次确认、正文上传 COS 后分别打到 /admin/infoApp/chamber_guide/update 与 /admin/infoApp/chamber_guide/add，成功后返回 new__ChamberGuide。左侧菜单显隐由后端 res.path 重算 meta.hidden 决定，不限制已登录管理员 URL 直达。

## 二、四层权限与入口约束

- **访问入口**：作为 /new 父路由（component: Home）的隐藏子路由存在，常规入口是「信息发布 -> 社团介绍」（new__ChamberGuide）页面的「添加介绍」与行内「编辑」按钮，二者均通过 $router.push 带 query（maxNum，编辑时额外带 id）进入；已登录管理员也可直接在地址栏访问 /new/ChamberGuideModify。
- **URL 参数**：maxNum=当前栏目总数（用于计算默认排序号 maxNum*1+1，来自 $route.query.maxNum，缺省回退 Vuex state.selectedChaItem.maxNum）；id=栏目 ID（来自 $route.query.id，非空时进入编辑态并发起详情查询；缺省回退 Vuex state.selectedChaItem.id）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/ChamberGuideModify`） · 静态隐藏：`True`
- 静态路由表里该路由声明了 meta.hidden: true（title 为「编辑社团介绍」），没有配置 meta.adminPerm
- 该路由未配置 meta.adminPerm，permission.js 第 42–44 行 getAddRoute 会用 !checkPathExistence(role, '/new', '/new/ChamberGuideModify') 的结果覆盖 child.meta.hidden，即静态 hidden 标记在运行时被后端 res.path 匹配结果重算：后端菜单接口返回该路径时左侧导航显示，未返回时隐藏；这层只影响左侧菜单显隐

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 免登录白名单内：permission.js 第 158 行 whiteList.includes(to.path) 对本路由不成立，缺少 shId/adminId/authorization 时统一 next({ path: '/login' })
- 登录后 loadChamberRoutes 依据后端菜单全量 router.addRoutes 注册动态路由，beforeEach 只在 to.matched 命中 meta.adminPerm 且管理员级别不足时改道 /dashboard/home；本路由没有 meta.adminPerm，URL 直达不会被管理员级别规则拦下

### 2.3 页内控件门控（`uiElementGuards`）
- 「保存」按钮仅在 publishStatus !== 1 时渲染（已发布栏目只剩「发布」可点），「发布」「返 回」始终渲染
- 「栏目排序」输入框仅当 id > 0 时渲染，且固定 disabled（只读展示），排序值改由列表页调整
- 「修改栏目」输入框 :disabled="lockTitle"，默认栏目标题锁定提示 el-tooltip 由 v-if="lockTitle" 控制（lockTitle 在本页恒为 false，见边界说明）
- 「栏目配图」的 el-image 预览仅在 thumbImg 非空时渲染（v-if="thumbImg"），:preview-src-list="[thumbImg]" 支持点击放大
- 分支机构 el-select 整段在模板中被注释（L9-L19），页面不渲染分支机构选择

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联 3 条后端接口契约，均受 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；全局 Axios 自动注入 shId/branchId 并附加 MD5 签名（sign 与 signTimeStamp），正文 COS 上传另需 requestCosAuth 下发的临时凭证。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 中读取 $route.query：this.maxNum = query.maxNum || (Vuex selectedChaItem ? selectedChaItem.maxNum : '')，并据此算默认排序号 this.sortOrder = maxNum ? (maxNum * 1 + 1) : 1；再取 this.id = query.id || (Vuex selectedChaItem ? selectedChaItem.id : '')；随后调用 setUeditorConfig() 把 initialFrameHeight 设为 window.innerHeight - 172。；结果：确定本次是新增还是编辑（id 是否为空）、默认排序号与编辑器/素材面板的高度；此时尚未发出任何后端请求。 （证据：`src/views/publish/chamberGuide/chamberGuideModify.vue#L163-L172`, `src/views/publish/chamberGuide/chamberGuideModify.vue#L179-L181`）
2. **[created]** 条件：仅在 this.id 为真值（编辑已有栏目）时；新增态 id 为空串，整句 this.id && this.requestDetail() 短路不执行 → 调用 requestDetail() → chamberGuideDetail(this.id, { shId: this.$getShId() })，即 GET /admin/infoApp/chamber_guide/{id}/detail；成功后先回填 categorySn、categoryIds、categoryName、publishTime、sortOrder，再 await fullTask.getHtmlStr(res.contentUrl || res.article) 取回富文本正文（COS .txt 地址会先下载解析为 HTML 字符串，普通 HTML 原样返回），该 await 完成后才回填 thumbImg、publishStatus、foreword、branchId。（覆盖 `callId`: new__ChamberGuideModify__c001__chamberGuideDetail）；结果：编辑态表单与正文编辑器被详情数据填充，成为后续「保存/发布」的基线；errno !== 0 时只 warning(res.errmsg) 后 return，表单保持空值。 （证据：`src/views/publish/chamberGuide/chamberGuideModify.vue#L171`, `src/views/publish/chamberGuide/chamberGuideModify.vue#L203-L226`, `src/utils/fullInput.js#L57-L68`）

## 四、用户核心交互流

### 编辑正文并从素材面板插入模板/图片（`flow_edit_rich_content`）
- **触发入口**：`中部正文编辑器（Editor）与左侧 contentDetail 面板` / `v-model="contentUrl" / @confirmTemp="confirmTemp" / @confirmImg="confirmImg"`（`src/views/publish/chamberGuide/chamberGuideModify.vue#L5-L7`, `src/views/publish/chamberGuide/chamberGuideModify.vue#L79-L81`）
- **前置条件**：contentUrl 为正文 HTML 字符串（编辑态由详情接口回填，新增态为空串）
  1. 条件：无条件 → Editor（135Editor 组件，:config-height="initialFrameHeight - 82"）通过 v-model="contentUrl" 双向绑定正文，编辑器内改动实时写回 this.contentUrl。 → 结果：contentUrl 即后续提交的正文；它为空时提交会被「请输入内容！」拦下。 （`src/views/publish/chamberGuide/chamberGuideModify.vue#L79-L81`, `src/views/publish/chamberGuide/chamberGuideModify.vue#L140`, `src/views/publish/chamberGuide/chamberGuideModify.vue#L233`）
  2. 条件：在 contentDetail 的「模板库/素材库/样式」Tab 中插入模板、图片/视频或样式后，子组件抛出 confirmTemp / confirmImg → confirmTemp(html, usage)：usage * 1 === 1 时 this.contentUrl = html（整篇替换），否则 this.contentUrl += html（追加到字符串末尾；135Editor 的 value watch 在 readyFlag 为真时会把整段新值 setContent 回编辑器，并非按光标位置插入）；confirmImg(imgNode) 直接 this.contentUrl += imgNode。 → 结果：素材 HTML 片段被拼进正文，正文变化会参与后续 COS 上传与摘要兜底计算。 （`src/views/publish/chamberGuide/chamberGuideModify.vue#L190-L200`, `src/components/contentDetail/index.vue#L138-L145`）

### 选择栏目配图（`flow_choose_thumb_img`）
- **触发入口**：`选择图片` / `@click="_choosePic"`（`src/views/publish/chamberGuide/chamberGuideModify.vue#L44-L58`）
- **前置条件**：无（contentUrl 为空时也能选图，只是候选列表为空）
  1. 条件：无条件 → _choosePic() 先清空 chooseObj.list，若 contentUrl 非空则用 getImgSrc(contentUrl) 抽出正文里已有图片作为候选，再置 chooseObj.vis = true 打开选择器。 → 结果：弹出图片选择器（:chooseObj="chooseObj"，:type="{ large: 'chamber', small: 'guide' }"）。 （`src/views/publish/chamberGuide/chamberGuideModify.vue#L96-L97`, `src/views/publish/chamberGuide/chamberGuideModify.vue#L311-L319`）
  2. 条件：选图成功后 choose-pic 抛出 chooseSuccess → chooseSuccess(res) 把 this.thumbImg 置为选中图片地址。 → 结果：「栏目配图」处 el-image 以 :src="thumbImg | cosW(100)" 即时预览，并满足提交时的「请选择栏目配图！」校验。 （`src/views/publish/chamberGuide/chamberGuideModify.vue#L292-L294`, `src/views/publish/chamberGuide/chamberGuideModify.vue#L46-L55`）

### 编辑已有栏目后保存/发布（`flow_update_chamber_guide`）
- **触发入口**：`保存 / 发布` / `@click="submitPublish(0)" / @click="submitPublish(1)"`（`src/views/publish/chamberGuide/chamberGuideModify.vue#L86-L92`）
- **前置条件**：「保存」仅在 publishStatus !== 1 时渲染，「发布」始终渲染；this.id 非空（编辑态）才会走 update 分支
  1. 条件：无条件 → submitPublish(val) 先跑校验链：!categoryName → warning('请输入栏目名称！')、!publishTime → warning('请选择发布时间！')、!thumbImg → warning('请选择栏目配图！')、!sortOrder → warning('请输入栏目排序！')、!contentUrl → warning('请输入内容！')、1 > sortOrder * 1 → warning('排序号不能小于1！')；其中排序号超过 maxNum * 1 + 1 时不报错，而是把 this.sortOrder 直接改写为 maxNum * 1 + 1。 → 结果：任一校验失败立即 return，不发包；排序号越界被静默纠正。 （`src/views/publish/chamberGuide/chamberGuideModify.vue#L228-L237`）
  2. 条件：仅在 this.id 非空（编辑态） → 组装 params = { shId: this.$getShId(), categoryName, publishTime, sortOrder, thumbImg, publishStatus: val, contentUrl, foreword: this.foreword || this.contentUrl 去 HTML 标签与 &nbsp; 后的前 50 字 }，this.branchId 有值时追加 branchId，再补 params.id = this.id、params.categorySn = this.categorySn、params.categoryIds = this.categoryIds.join(",")，然后调用 update(val, params)。 → 结果：进入二次确认，尚未发包。 （`src/views/publish/chamberGuide/chamberGuideModify.vue#L239-L259`）
  3. 条件：在 $confirm(`您确定要${val ? '发布' : '保存'}吗？`, '提示', { type: 'warning' }) 中点击「确定」 → isLoading = true 后执行 params.contentUrl = await fullTask.setCosUrl(params.contentUrl)：正文不是 COS .txt 地址时调用 uploadRichTextContent 把富文本写成 COS 文件并返回地址（内容与 oldDataMap 缓存一致时直接复用旧地址）。 → 结果：contentUrl 由 HTML 变为可提交的 COS 地址（这只是 update 分支的写入点；新增分支 add 同样在提交前 await fullTask.setCosUrl，二者共用同一个 fullTask.oldDataMap 缓存）。 （`src/views/publish/chamberGuide/chamberGuideModify.vue#L262-L268`, `src/utils/fullInput.js#L88-L104`, `src/api/cos.js#L209-L237`, `src/views/publish/chamberGuide/chamberGuideModify.vue#L277-L283`）
  4. 条件：在上一步 await fullTask.setCosUrl 成功回写 contentUrl 之后 → chamberGuideUpdate(params) → POST /admin/infoApp/chamber_guide/update。（`callId`: new__ChamberGuideModify__c002__chamberGuideUpdate） → 结果：isLoading 复位，$message[res.errno === 0 ? 'success' : 'warning'](res.errmsg)；errno === 0 时调用 returnBack() 返回 new__ChamberGuide，失败则停留本页保留输入。 （`src/views/publish/chamberGuide/chamberGuideModify.vue#L268-L274`）

### 新增栏目后保存/发布（`flow_add_chamber_guide`）
- **触发入口**：`保存 / 发布` / `@click="submitPublish(0)" / @click="submitPublish(1)"`（`src/views/publish/chamberGuide/chamberGuideModify.vue#L86-L92`）
- **前置条件**：this.id 为空串（从列表页「添加介绍」进入，或 Vuex selectedChaItem 无 id）
  1. 条件：无条件 → 同样先跑 submitPublish 的校验链（栏目名称/发布时间/配图/排序号/正文依次必填，1 > sortOrder * 1 拦截，超过 maxNum * 1 + 1 自动纠正），通过后组装基础 params 并因 this.id 为空走 add(val, params)（params 不含 id/categorySn/categoryIds）。 → 结果：进入新增的二次确认，尚未发包。 （`src/views/publish/chamberGuide/chamberGuideModify.vue#L228-L259`）
  2. 条件：在 $confirm(`您确定要${val ? '发布' : '保存'}吗？`) 中点击「确定」 → isLoading = true 后 await fullTask.setCosUrl(params.contentUrl)，把正文上传为 COS 文件并取回地址。 → 结果：contentUrl 变为 COS 地址。 （`src/views/publish/chamberGuide/chamberGuideModify.vue#L277-L283`, `src/utils/fullInput.js#L88-L104`）
  3. 条件：在上一步 await fullTask.setCosUrl 成功回写 contentUrl 之后 → chamberGuideAdd(params) → POST /admin/infoApp/chamber_guide/add。（`callId`: new__ChamberGuideModify__c003__chamberGuideAdd） → 结果：isLoading 复位并提示服务端 errmsg；errno === 0 时 returnBack() 回到 new__ChamberGuide 列表，新栏目出现在列表中。 （`src/views/publish/chamberGuide/chamberGuideModify.vue#L283-L289`）

### 返回社团介绍列表（`flow_return_back`）
- **触发入口**：`返 回` / `@click="returnBack()"`（`src/views/publish/chamberGuide/chamberGuideModify.vue#L90`）
- **前置条件**：无（未保存的内容直接丢弃，无脏数据确认）
  1. 条件：无条件 → returnBack() 先调用 this.$closeTagView()（内部 commit 'SET_NEED_REFRESH' 为 true 并 dispatch 'delVisitedViews' 移除当前页签），再 $router.push({ path: '/new/ChamberGuide' })。 → 结果：关闭当前「编辑社团介绍」页签并回到介绍栏目列表页 new__ChamberGuide（保存/发布成功后也复用同一返回逻辑）。 （`src/views/publish/chamberGuide/chamberGuideModify.vue#L321-L326`, `src/common/index.js#L250-L260`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `new__ChamberGuideModify__c001__chamberGuideDetail` | requestDetail | `GET /admin/infoApp/chamber_guide/{*}/detail` | `6662c7dff91455a8c904eceb5a4aa59a3cd8b4f5c7a223692ebfc2b960e5c5a1` | - | `src/views/publish/chamberGuide/chamberGuideModify.vue#L204-L206` |
| `new__ChamberGuideModify__c002__chamberGuideUpdate` | update | `POST /admin/infoApp/chamber_guide/update` | `f3ae0f95afc6db83a6cbb91642d11505a5faa3260a85275622044e5833bbaafb` | - | `src/views/publish/chamberGuide/chamberGuideModify.vue#L268` |
| `new__ChamberGuideModify__c003__chamberGuideAdd` | add | `POST /admin/infoApp/chamber_guide/add` | `fbe0d1355adae6d9bba08695a66e98e29baca128689d6041c2275a7c7e9b2a54` | - | `src/views/publish/chamberGuide/chamberGuideModify.vue#L283` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `new__ChamberGuideModify__c001__chamberGuideDetail` | `data.categorySn` | `categorySn` | 是 | - | `src/views/publish/chamberGuide/chamberGuideModify.vue#L209` |
| `new__ChamberGuideModify__c001__chamberGuideDetail` | `data.categoryIds` | `categoryIds` | 是 | - | `src/views/publish/chamberGuide/chamberGuideModify.vue#L210` |
| `new__ChamberGuideModify__c001__chamberGuideDetail` | `data.categoryName` | `categoryName` | 是 | - | `src/views/publish/chamberGuide/chamberGuideModify.vue#L212` |
| `new__ChamberGuideModify__c001__chamberGuideDetail` | `data.publishTime` | `publishTime` | 是 | - | `src/views/publish/chamberGuide/chamberGuideModify.vue#L213` |
| `new__ChamberGuideModify__c001__chamberGuideDetail` | `data.sortOrder` | `sortOrder` | 是 | - | `src/views/publish/chamberGuide/chamberGuideModify.vue#L214` |
| `new__ChamberGuideModify__c001__chamberGuideDetail` | `data.contentUrl` | `contentUrl` | 是 | - | `src/views/publish/chamberGuide/chamberGuideModify.vue#L216` |
| `new__ChamberGuideModify__c001__chamberGuideDetail` | `data.article` | `article` | 是 | - | `src/views/publish/chamberGuide/chamberGuideModify.vue#L216` |
| `new__ChamberGuideModify__c001__chamberGuideDetail` | `data.thumbImg` | `thumbImg` | 是 | - | `src/views/publish/chamberGuide/chamberGuideModify.vue#L217` |
| `new__ChamberGuideModify__c001__chamberGuideDetail` | `data.publishStatus` | `publishStatus` | 是 | - | `src/views/publish/chamberGuide/chamberGuideModify.vue#L218` |
| `new__ChamberGuideModify__c001__chamberGuideDetail` | `data.foreword` | `foreword` | 是 | - | `src/views/publish/chamberGuide/chamberGuideModify.vue#L219` |
| `new__ChamberGuideModify__c001__chamberGuideDetail` | `data.branchId` | `branchId` | 是 | - | `src/views/publish/chamberGuide/chamberGuideModify.vue#L221` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__contentDetail__index`（`src/components/contentDetail/index.vue`，确定性：`conditional`）
  - `comp__components__135Editor`（`src/components/135Editor.vue`，确定性：`confirmed`）
  - `comp__components__choosePic__index`（`src/components/choosePic/index.vue`，确定性：`conditional`）
  - `comp__components__wxGzhMove__wxGzhMove`（`src/components/wxGzhMove/wxGzhMove.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `new__ChamberGuide`（参数：无，`src/views/publish/chamberGuide/chamberGuideModify.vue#L323-L325`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__contentDetail__index`：页面主体由 contentDetail 包裹（:h="initialFrameHeight"，左侧 news-wrap 面板），Tab 为「基本配置/模板库/素材库/样式」，默认「基本配置」用 <slot> 承载本页表单项，后三个 Tab（tempLoad/imgLibLoad/styleTemp）通过 @confirmTemp/@confirmImg 把素材 HTML 回传父页插入正文。（`src/views/publish/chamberGuide/chamberGuideModify.vue#L5-L7`, `src/components/contentDetail/index.vue#L4-L21`, `src/components/contentDetail/index.vue#L138-L149`）
- **[shared_component_open]** `comp__components__135Editor`：正文使用 135 编辑器（Editor）渲染，v-model="contentUrl"，高度随 setUeditorConfig 计算的 initialFrameHeight 变化。（`src/views/publish/chamberGuide/chamberGuideModify.vue#L79-L81`, `src/views/publish/chamberGuide/chamberGuideModify.vue#L108`）
- **[shared_component_open]** `comp__components__choosePic__index`：choose-pic 以 :chooseObj 与 :type="{ large: 'chamber', small: 'guide' }" 常驻挂载，点「选择图片」后 vis 置 true 打开图库选择，选中后回填 thumbImg。（`src/views/publish/chamberGuide/chamberGuideModify.vue#L96-L97`, `src/views/publish/chamberGuide/chamberGuideModify.vue#L311-L319`）
- **[shared_component_open]** `comp__components__wxGzhMove__wxGzhMove`：wxGzhMove 以 :wxNews="{ vis: false, newUrl: '' }" 与 @moveSuccess 常驻挂载，但打开它的「从公众号搬运」按钮在模板中被注释，组件始终处于 vis=false 的不可见态。（`src/views/publish/chamberGuide/chamberGuideModify.vue#L98`, `src/views/publish/chamberGuide/chamberGuideModify.vue#L84-L85`, `src/views/publish/chamberGuide/chamberGuideModify.vue#L149-L152`）
- **[file_upload_cos]** `COS:fullInput-<timestamp>.txt（uploadRichTextContent）`：保存/发布前 await fullTask.setCosUrl(params.contentUrl)：正文不是 COS 地址时先 requestCosAuth 取临时凭证再 cos.putObject 上传为 fullInput-<时间戳>.txt，返回的 https 地址回写 contentUrl 后随接口提交。（`src/utils/fullInput.js#L88-L104`, `src/api/cos.js#L209-L237`, `src/views/publish/chamberGuide/chamberGuideModify.vue#L267`）
- **[vuex_write]** `Vuex:SET_NEED_REFRESH / tagsView.visitedViews`：$closeTagView() 把 SET_NEED_REFRESH 置 true 并 dispatch delVisitedViews 移除当前页签，返回列表页前先清理多页签状态。（`src/common/index.js#L250-L260`, `src/views/publish/chamberGuide/chamberGuideModify.vue#L321-L326`）
- **[route_navigation]** `new__ChamberGuide`：「返 回」与保存/发布成功后统一 $router.push({ path: '/new/ChamberGuide' }) 回到社团介绍列表页。（`src/views/publish/chamberGuide/chamberGuideModify.vue#L321-L326`）

- **边界/异常**：lockTitle 在 data 中硬编码为 false，原本按 categorySn == 1106 || categorySn == 1107 锁定默认栏目标题的那行赋值已被注释（L224） → 「修改栏目」输入框的 :disabled="lockTitle" 永远为可编辑，锁定提示 tooltip 的 v-if="lockTitle" 永不渲染——源码中已存在但不可达的默认栏目锁定逻辑（联系协会/党支部介绍标题保护）实际不生效。（`src/views/publish/chamberGuide/chamberGuideModify.vue#L21-L35`, `src/views/publish/chamberGuide/chamberGuideModify.vue#L155`, `src/views/publish/chamberGuide/chamberGuideModify.vue#L223-L224`）
- **边界/异常**：「从公众号搬运」按钮在模板中被注释（L85），wxNewMove 方法没有任何 @click 绑定 → wxNewMove（把 wxNews.vis 置 true 打开搬运弹窗）无入口、不可达，属死代码；连带 moveSuccess（回填 contentUrl/foreword/thumbImg）也不会被触发，公众号搬运能力在本页实际不可用。（`src/views/publish/chamberGuide/chamberGuideModify.vue#L84-L85`, `src/views/publish/chamberGuide/chamberGuideModify.vue#L297-L309`）
- **边界/异常**：模板 L9-L19 的分支机构 el-select 整段被注释，且 handleChangeBranch 方法体为空 → 页面不渲染分支机构选择，栏目所属分会只能在详情回填（res.branchId）后随 params 提交时带上 branchId；用户无法在本页改分会。（`src/views/publish/chamberGuide/chamberGuideModify.vue#L9-L19`, `src/views/publish/chamberGuide/chamberGuideModify.vue#L175-L177`, `src/views/publish/chamberGuide/chamberGuideModify.vue#L250`）
- **边界/异常**：新增态（query.id 与 Vuex selectedChaItem.id 都为空） → created 中 this.id && this.requestDetail() 短路，不发详情请求；表单空白、sortOrder 直接取 maxNum ? (maxNum * 1 + 1) : 1，「栏目排序」输入框因 id > 0 不成立而不渲染。（`src/views/publish/chamberGuide/chamberGuideModify.vue#L163-L172`, `src/views/publish/chamberGuide/chamberGuideModify.vue#L70-L74`）
- **边界/异常**：GET /admin/infoApp/chamber_guide/{id}/detail 返回 errno !== 0 → $message.warning(res.errmsg) 后直接 return，表单与正文保持空白，publishStatus 仍为初始空串（此时「保存」按钮可见）。（`src/views/publish/chamberGuide/chamberGuideModify.vue#L206-L208`）
- **边界/异常**：在 $confirm 二次确认弹窗中点击「取消」 → update/add 只在 $confirm 的 .then 内发包，取消时不会发出任何请求；由于外层 .then 未挂 .catch，会产生未处理的 Promise 拒绝，isLoading 也不会被置 true。（`src/views/publish/chamberGuide/chamberGuideModify.vue#L262-L275`, `src/views/publish/chamberGuide/chamberGuideModify.vue#L277-L290`）
- **边界/异常**：输入排序号超过 maxNum * 1 + 1 → 不报错，而是在发包前把 this.sortOrder 静默改写为 maxNum * 1 + 1（与「排序号不能小于1」的硬拦截相反，上界是自动纠正）。（`src/views/publish/chamberGuide/chamberGuideModify.vue#L235-L237`）
- **边界/异常**：二次确认后正文上传或提交接口在 HTTP 层失败（await fullTask.setCosUrl 抛错，或 chamberGuideUpdate/chamberGuideAdd 返回的 Promise 被 reject） → 全局 Axios 响应拦截器会先统一提示「后台不能连接，请检查网络或联系协会易系统管理员」再 reject（401/556 走登录过期处理、COS 地址 404 静默）。setCosUrl 抛错时 async 回调在 await 处中断：isLoading 已置 true 但无人复位（按钮一直转 loading）、更新/新增接口不会发出，且外层 $confirm().then 未挂 .catch 会留下未捕获的 Promise 拒绝；提交接口自身 reject 时由 .catch(err => this.isLoading = false) 只复位 loading、不再额外提示（只有业务 errno !== 0 才会 warning(res.errmsg)）。（`src/views/publish/chamberGuide/chamberGuideModify.vue#L262-L275`, `src/views/publish/chamberGuide/chamberGuideModify.vue#L277-L290`, `src/utils/fullInput.js#L88-L104`, `src/plugins/axios.js#L177-L196`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：页面核心交互委托给共享组件：contentDetail（素材面板，内部另有接口调用）、choose-pic（图库选择，内部 6 个接口）、135Editor（编辑器）、wxGzhMove（公众号搬运，内部 1 个接口），它们的内部请求与交互细节未在本页入口切片中展开，只覆盖到父页收到的事件与回填逻辑。（`src/views/publish/chamberGuide/chamberGuideModify.vue#L5-L7`, `src/views/publish/chamberGuide/chamberGuideModify.vue#L96-L98`, `src/views/publish/chamberGuide/chamberGuideModify.vue#L79-L81`）
- **[runtime_dependent]**（`refId=None`）：fullTask.setCosUrl/getHtmlStr 是否真正走 COS 读写取决于正文是否为 isFullInputTxtFile 判定的 .txt 地址，且相同内容命中 oldDataMap 缓存时会复用旧 COS 地址——同一正文反复保存可能不产生新的上传请求，需运行时核对实际请求数。（`src/utils/fullInput.js#L57-L68`, `src/utils/fullInput.js#L88-L104`）
