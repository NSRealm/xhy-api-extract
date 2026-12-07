# `/expert/expertStyleEdit` — 专家管理 > 编辑专家风采

- **`pageId`**：`expert__expertStyleEdit` · **菜单域**：`expert` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/expert/expertStyle/expertStyleEdit.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3329-L3337`

## 一、页面概览

「编辑专家风采」页（/expert/expertStyleEdit）是专家风采内容的新增/编辑表单页，由「专家风采」列表（expert__expertStyle）的「添加专家风采」按钮（不带参数）与行内「编辑」按钮（携带 query.id）进入；编辑模式在 created 中用 $route.query.id 拉 /admin/expert/guideDetail 回填。表单可维护专家选择、风采配图与展现形式（标准模板 3 / 正文自定义 1 / 完全自定义 2），左侧内嵌 contentDetail（基本配置 / 模板库 / 素材库 / 样式四个页签），中部为 135Editor 富文本编辑器（v-show="contentStyle !== 3"），右侧「保存」「发布」按是否已有 id 动态选择 /admin/expert/guide/create 或 /admin/expert/guide/update 提交，「返 回」执行 $closeTagView() + $router.go(-1)。

## 二、四层权限与入口约束

- **访问入口**：由「专家风采」列表页 expert__expertStyle 的「添加专家风采」（$router.push({path:'/expert/expertStyleEdit'})，新增模式）与行内「编辑」（$router.push({path:'/expert/expertStyleEdit', query:{id: row.id}})，编辑模式）进入；也可由已登录用户在地址栏直接访问 /expert/expertStyleEdit（列表页「添加专家风采」按钮见 src/views/expert/expertStyle/expertStyle.vue#L40，行内「编辑」按钮见该文件 #L108，分别对应 #L360-L363 的不带参数 push 与 #L367-L374 的携带 query.id push）。
- **URL 参数**：id=专家风采记录 ID（来自 this.$route.query.id；为真时进入编辑模式并请求详情，为空时进入新增模式）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/expert/expertStyleEdit`） · 静态隐藏：`True`
- 静态路由表对该路由声明了隐藏标记（meta.hidden: true），但没有配置 meta.adminPerm，也不在 permission.js 硬编码隐藏覆盖名单内
- 运行时由 permission.js 第 42–44 行按后端返回的 res.path 重算 child.meta.hidden：child.meta.hidden = !checkPathExistence(role, '/expert', '/expert/expertStyleEdit')（第二参为 route[i].path，第三参为 menuPath(route[i], child) 拼出的完整菜单路径），后端返回该路径时左侧恢复显示、未返回时隐藏；该重算只作用于左侧导航，不影响路由注册

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList（/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）名单内，未登录时 beforeEach 会重定向到 /login（并按 localStorage.hiddenXhy 附带 type:1 的 query）
- 登录后动态路由全量 addRoutes 注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截；本路由既无 adminPerm，也无 proRouter 物理裁剪，因此后端菜单路径只决定第一层导航显隐，不构成 URL 直达的拦截条件

### 2.3 页内控件门控（`uiElementGuards`）
- 专家选择：id 为真（编辑模式）时渲染 :disabled="true" 的 el-input 回填 username；id 为空（新增模式）时渲染带 :remote-method="querySearchAsync" 的远程搜索 el-select（placeholder 为「姓名,手机号或单位搜索」）
- 专家分类、单位名称、单位职务三个 el-input 恒为 :disabled="true"，只做只读展示
- 「保存」按钮仅在 v-if="publishStatus*1 !== 1" 时出现（已上线记录不能再「保存」），「发布」按钮无 v-if 恒显示
- 富文本编辑区外层 div 用 v-show="contentStyle !== 3"：展现形式选「标准模板」(3) 时隐藏 135Editor，选「正文自定义」(1) 或「完全自定义」(2) 时显示
- 风采配图的 el-image 仅在 thumbImg 非空（v-if="thumbImg"）时渲染，空值时只显示「选择图片」按钮

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 5 处前端调用点全部命中后端契约（共 5 条路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：仅在 let {id} = this.$route.query 取到非空 id 时（从列表「编辑」进入） → 读取 this.$route.query.id 并调用 requestId(id)：expertGuideDetail({id}) 成功后先按 res.contentStyle 计算展现形式（contentStyle = Number(res.contentStyle || '')），再调用（未 await：setData 返回的 Promise 无人接收）this.setData(res) 回填表单；setData 内先 await fullTask.getHtmlStr(res.contentUrl || res.content)，把 COS 上的 txt 富文本地址下载还原成 HTML 赋给 contentUrl（供编辑器），随后写入 id/thumbImg/contentId/publishStatus/expertId/userId/username/tagName/companyName/companyJob。（覆盖 `callId`: expert__expertStyleEdit__c001__expertGuideDetail）；结果：编辑模式下表单被该条风采数据回填（含展现形式、配图、富文本正文），id/publishStatus 决定后续走「更新」还是「新建」以及「保存」按钮是否出现。 （证据：`src/views/expert/expertStyle/expertStyleEdit.vue#L153-L158`, `src/views/expert/expertStyle/expertStyleEdit.vue#L186-L194`, `src/views/expert/expertStyle/expertStyleEdit.vue#L196-L213`）
2. **[created]** 条件：无条件（在 order 1 的 requestId 之后同步执行，不等待其返回） → 调用 setUeditorConfig()：this.initialFrameHeight = window.innerHeight - 172，作为 contentDetail 的 :h 与 135Editor 的 :config-height="initialFrameHeight - 82"，决定左侧编辑区高度。；结果：编辑区按视口高度撑满；编辑器 ready 后通过 @ready="editorReady" 把实例存入 this.ueditor 供后续模板插入使用。 （证据：`src/views/expert/expertStyle/expertStyleEdit.vue#L161-L163`, `src/views/expert/expertStyle/expertStyleEdit.vue#L5-L6`, `src/views/expert/expertStyle/expertStyleEdit.vue#L65-L66`, `src/views/expert/expertStyle/expertStyleEdit.vue#L165-L167`）

## 四、用户核心交互流

### 新增模式下按姓名 / 手机号 / 单位远程搜索专家（`flow_remote_search_expert`）
- **触发入口**：`「专家选择」远程搜索下拉（placeholder「姓名,手机号或单位搜索」，remote + filterable + reserve-keyword）` / `:remote-method="querySearchAsync"`（`src/views/expert/expertStyle/expertStyleEdit.vue#L13-L19`）
- **前置条件**：由 v-else 与 v-if="id" 配对渲染：id 是 data 字段，编辑模式下 guideDetail 回填 id 后切换为禁用的 el-input；无 query.id 的新增模式始终显示该远程搜索下拉；每次输入先把 expertList 清空，再判断关键词
  1. 条件：仅在 keyword.trim() 非空时（if (!keyword.trim()) return;） → expertList({shId: this.$getShId(), page: 1, size: 1000000, keyword}) 请求专家库（POST JSON），成功后取 res.data.list 写入 expertList；对每个选项，若 e.tagNames 非空则把 username 拼成「姓名(分类)」用于下拉展示。（`callId`: expert__expertStyleEdit__c002__expertList） → 结果：下拉出现匹配的专家选项（显示为「姓名(专家分类)」），关键词为空时下拉列表为空且不发请求。 （`src/views/expert/expertStyle/expertStyleEdit.vue#L215-L235`）

### 选中专家后回填信息并检测该专家是否已有风采（`flow_select_expert`）
- **触发入口**：`专家搜索下拉的选中项` / `@change="handleChangeExpert"`（`src/views/expert/expertStyle/expertStyleEdit.vue#L13-L19`）
- **前置条件**：仅在 this.expertId 非空时继续（if (!this.expertId) return）
  1. 条件：无条件（在 handleChangeExpert 内先执行） → 从 expertList 中按 id 找到选中项，取其 userId 写入 this.userId；若该专家没有关联会员 userId 则把 expertId 清空；再回填 companyName 与 companyJob。 → 结果：单位名称/单位职务自动带出；专家无关联会员时选择被清空，后续保存也无法提交。 （`src/views/expert/expertStyle/expertStyleEdit.vue#L237-L244`）
  2. 条件：仅在 this.expertId 仍非空时（isExist 内 if (!this.expertId) return） → 调用 expertGuideExist({expertId: this.expertId}) 检测该专家是否已有风采；res.data.id 存在时用 setData(res) 把已有风采的 id、thumbImg、contentId、publishStatus、expertId/userId、username/tagName、companyName/companyJob 与经 getHtmlStr 还原的 COS 富文本正文载入表单（isExist 路径不设置 contentStyle，展现形式保持当前值），因 id 被置上而转为编辑该条记录。（`callId`: expert__expertStyleEdit__c003__expertGuideExist） → 结果：已有风采则表单被该记录覆盖（避免重复创建）；errno !== 0 时 warning 提示 res.errmsg；无风采时保持空白新建状态。 （`src/views/expert/expertStyle/expertStyleEdit.vue#L245-L257`）

### 为风采选择配图（`flow_choose_thumb_img`）
- **触发入口**：`选择图片` / `@click="_choosePic"`（`src/views/expert/expertStyle/expertStyleEdit.vue#L49`）
- **前置条件**：choose-pic 由 chooseObj.vis 控制显隐，:needCropper="true"、:type="{large:'member', small:'guide'}"、chooseType="guide"
  1. 条件：无条件 → _choosePic()：先清空 chooseObj.list，若 contentUrl 非空则用 getImgSrc(this.contentUrl) 抽出正文中的图片地址作为可复用素材，最后把 chooseObj.vis 置 true 打开「选择图片」弹窗。 → 结果：图片选择弹窗打开，并预置正文内已有图片。 （`src/views/expert/expertStyle/expertStyleEdit.vue#L311-L320`, `src/views/expert/expertStyle/expertStyleEdit.vue#L81-L82`）
  2. 条件：仅在 choose-pic 抛出 chooseSuccess 时 → choose-pic 在 :needCropper="true" 下选中图片会先打开 1:1 裁剪器，裁剪确认（optSnapshot）或上传成功后 $emit('chooseSuccess', url)；本页 chooseSuccess(res) 把该地址写入 this.thumbImg。 → 结果：「风采配图」区域用 el-image 显示新图（带 preview-src-list 预览）。 （`src/views/expert/expertStyle/expertStyleEdit.vue#L294-L296`, `src/views/expert/expertStyle/expertStyleEdit.vue#L37-L51`, `src/components/choosePic/index.vue#L513-L516`, `src/components/choosePic/index.vue#L528-L541`）

### 切换「展现形式」以显示或隐藏富文本编辑器（`flow_switch_content_style`）
- **触发入口**：`展现形式下拉（标准模板 / 正文自定义 / 完全自定义）` / `v-model="contentStyle"（源码未绑定 @change，仅通过双向绑定驱动下方 v-show）`（`src/views/expert/expertStyle/expertStyleEdit.vue#L53-L59`, `src/views/expert/expertStyle/expertStyleEdit.vue#L64-L66`）
- **前置条件**：枚举取值：标准模板 = 3、正文自定义 = 1、完全自定义 = 2；data 中 contentStyle 默认 1（正文自定义）；编辑模式进入时 contentStyle 会被详情接口返回值覆盖（Number(res.contentStyle || '')）
  1. 条件：仅在 contentStyle === 3（标准模板）时 → v-show="contentStyle !== 3" 为 false，整个 .ueditor-wrap（135Editor）被隐藏，只保留左侧基本配置与右侧按钮区。 → 结果：页面不展示富文本编辑区，正文沿用标准模板渲染。 （`src/views/expert/expertStyle/expertStyleEdit.vue#L53-L59`, `src/views/expert/expertStyle/expertStyleEdit.vue#L64-L66`）
  2. 条件：仅在 contentStyle 为 1 或 2（正文自定义 / 完全自定义）时 → v-show 成立，135Editor（v-model="contentUrl"、show-save-temp、@ready="editorReady"）显示，内容双向绑定到 this.contentUrl。 → 结果：富文本编辑区出现，可编辑并保存自定义正文。 （`src/views/expert/expertStyle/expertStyleEdit.vue#L64-L66`, `src/views/expert/expertStyle/expertStyleEdit.vue#L165-L167`）

### 从「模板库 / 素材库」插入模板或图片到正文（`flow_insert_template_or_image`）
- **触发入口**：`contentDetail 顶部页签（基本配置 / 模板库 / 素材库 / 样式）中模板与图片的「使用」操作` / `@confirmTemp="confirmTemp"、@confirmImg="confirmImg"（contentDetail 内部转发 tempLoad / imgLibLoad 的事件）`（`src/views/expert/expertStyle/expertStyleEdit.vue#L5-L6`, `src/components/contentDetail/index.vue#L4-L21`）
- **前置条件**：需要 135Editor 的 ready 回调已执行（this.ueditor 非空）：usage * 1 === 1 的覆盖分支直接调用 this.ueditor.setContent，没有判空，实例未就绪时会抛 TypeError；仅追加（else）分支与 confirmImg 才有 if (!this.ueditor) return 兜底；模板使用形式由 usage 决定：1 = 覆盖，其余取值（2 = 追加；从「样式」页签经 contentDetail.confirmStyle 转发时 usage 为 undefined）走追加分支
  1. 条件：仅在 usage * 1 === 1（模板以「覆盖」形式使用）时 → this.ueditor.setContent(html || '') 整篇替换当前正文。 → 结果：编辑器正文被所选模板整体替换。 （`src/views/expert/expertStyle/expertStyleEdit.vue#L169-L172`）
  2. 条件：仅在 usage * 1 不等于 1（模板以「追加」形式使用）且 this.ueditor 存在时 → this.ueditor.focus() 后执行 this.ueditor.execCommand("inserthtml", html)，在光标处插入模板片段。 → 结果：模板片段被追加到正文当前光标位置，原内容保留。 （`src/views/expert/expertStyle/expertStyleEdit.vue#L173-L176`）
  3. 条件：仅在从素材库选图（contentDetail 抛出 confirmImg）且 this.ueditor 存在时 → this.ueditor.focus() 后 execCommand("inserthtml", imgNode)，把图片节点插入正文。 → 结果：正文光标处插入所选图片。 （`src/views/expert/expertStyle/expertStyleEdit.vue#L179-L183`）

### 保存 / 发布专家风采（`flow_save_or_publish`）
- **触发入口**：`保存（仅 publishStatus*1 !== 1 时出现）/ 发布` / `@click="save(0)" / @click="save(1)"`（`src/views/expert/expertStyle/expertStyleEdit.vue#L71-L74`）
- **前置条件**：必须先选择专家：!this.expertId 时直接 warning「请先选择专家！」；提交前弹二次确认「您确定要保存吗？」或「您确定要发布吗？」（type === 1 为发布）；两个按钮共用 :loading="isLoading"，请求期间禁用重复点击
  1. 条件：仅在确认框点击确定后 → 组装 params：contentUrl = await fullTask.setCosUrl(this.contentUrl)（把编辑器 HTML 上传为 COS 上的 txt 富文本并换回地址；若正文未变化则复用 oldDataMap 里已有的 COS 地址），并带 thumbImg、expertId、userId、publishStatus = type、shId、contentStyle = this.contentStyle || null；id 与 contentId 非空时一并带上。 → 结果：得到可提交的参数对象，正文以 COS 地址形式提交（避免超长 HTML 直接入库）。 （`src/views/expert/expertStyle/expertStyleEdit.vue#L266-L280`, `src/utils/fullInput.js#L88-L104`）
  2. 条件：连续执行（无额外判空）：let api = this.id ? expertGuideUpdate : expertGuideCreate → 按 this.id 是否存在动态选择更新或新建接口，并调用 api(JSON.stringify(params))：无 id 走 POST /admin/expert/guide/create，有 id 走 POST /admin/expert/guide/update。（`callId`: expert__expertStyleEdit__c004__expertGuideCreate, expert__expertStyleEdit__c005__expertGuideUpdate） → 结果：按 res.errno 以 success / warning 提示 res.errmsg；errno === 0 时调用 returnBack() 关闭当前标签并返回上一页（专家风采列表）。 （`src/views/expert/expertStyle/expertStyleEdit.vue#L281-L287`, `src/api/expert.js#L56-L62`）

### 返回到专家风采列表（`flow_return_back`）
- **触发入口**：`返 回` / `@click="returnBack()"`（`src/views/expert/expertStyle/expertStyleEdit.vue#L75`）
  1. 条件：无条件 → returnBack()（来自 src/common/mixin.js）先执行 this.$closeTagView() 关闭当前页签，再执行 this.$router.go(-1) 回退到上一页（专家风采列表），不做任何保存。 → 结果：关闭当前标签并回退到来源列表页；未保存的编辑内容丢弃。 （`src/views/expert/expertStyle/expertStyleEdit.vue#L75`, `src/common/mixin.js#L423-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `expert__expertStyleEdit__c001__expertGuideDetail` | requestId | `GET /admin/expert/guideDetail` | `89b9105bfbc38c7872cdd44b54655529636f68f2f04fc94a09ff4638268fcad8` | - | `src/views/expert/expertStyle/expertStyleEdit.vue#L187` |
| `expert__expertStyleEdit__c002__expertList` | querySearchAsync | `POST /admin/expert/list` | `d9bac4e31b547618bc29316e62d04eb19063071159e5ab906333f1f05d8f4e0c` | if (!keyword.trim()) return; | `src/views/expert/expertStyle/expertStyleEdit.vue#L226` |
| `expert__expertStyleEdit__c003__expertGuideExist` | isExist | `GET /admin/expert/guideExist` | `43379c042a91ec0e388a06266265e39d17318aa2680213cd96b8acb4b1fe1ded` | if (!this.expertId) return; | `src/views/expert/expertStyle/expertStyleEdit.vue#L252` |
| `expert__expertStyleEdit__c004__expertGuideCreate` | 保存 | `POST /admin/expert/guide/create` | `f86e6f51575198226d2e8d1c545c7498fb484cc81b0b303b89bd044e244a1fd1` | else of if (this.id) | `src/views/expert/expertStyle/expertStyleEdit.vue#L283` |
| `expert__expertStyleEdit__c005__expertGuideUpdate` | 保存 | `POST /admin/expert/guide/update` | `95b664fc93418c61dad1cbf1a32dd7f5c9fe437224d291eda710a7b560460326` | if (this.id) | `src/views/expert/expertStyle/expertStyleEdit.vue#L283` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `expert__expertStyleEdit__c001__expertGuideDetail` | `data.contentStyle` | `contentStyle` | 是 | - | `src/views/expert/expertStyle/expertStyleEdit.vue#L191` |
| `expert__expertStyleEdit__c002__expertList` | `data.list` | `list` | 是 | - | `src/views/expert/expertStyle/expertStyleEdit.vue#L228` |
| `expert__expertStyleEdit__c003__expertGuideExist` | `data.id` | `id` | 是 | - | `src/views/expert/expertStyle/expertStyleEdit.vue#L255` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__contentDetail__index`（`src/components/contentDetail/index.vue`，确定性：`conditional`）
  - `comp__components__135Editor`（`src/components/135Editor.vue`，确定性：`conditional`）
  - `comp__components__choosePic__index`（`src/components/choosePic/index.vue`，确定性：`conditional`）
  - `comp__components__wxGzhMove__wxGzhMove`（`src/components/wxGzhMove/wxGzhMove.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__contentDetail__index`：左侧主体挂载共享组件 contentDetail（:h="initialFrameHeight"、@confirmImg / @confirmTemp），内部提供「基本配置 / 模板库 / 素材库 / 样式」四个页签，基本配置页签通过默认插槽渲染本页表单，模板库/素材库会把所选内容回传给本页插入编辑器。（`src/views/expert/expertStyle/expertStyleEdit.vue#L5-L62`, `src/components/contentDetail/index.vue#L4-L21`）
- **[shared_component_open]** `comp__components__135Editor`：135Editor 富文本编辑器（id="editor"、v-model="contentUrl"、:config-height="initialFrameHeight - 82"、show-save-temp、@ready="editorReady"）承担正文编辑，ready 后实例交由 this.ueditor 供模板/图片插入使用；contentStyle === 3 时被 v-show 隐藏。（`src/views/expert/expertStyle/expertStyleEdit.vue#L64-L66`, `src/components/135Editor.vue#L373`）
- **[shared_component_open]** `comp__components__choosePic__index`：「选择图片」按钮通过 chooseObj.vis = true 唤起 choose-pic 图片选择弹窗（:needCropper="true"、chooseType="guide"），选中图片后（会先进入 1:1 裁剪，裁剪确认后）以 chooseSuccess 回传地址写入 thumbImg；组件内部的相册/上传接口不在本页 apiCalls 内。（`src/views/expert/expertStyle/expertStyleEdit.vue#L81-L82`, `src/views/expert/expertStyle/expertStyleEdit.vue#L294-L296`）
- **[shared_component_open]** `comp__components__wxGzhMove__wxGzhMove`：wxGzhMove（:wxNews="wxNews"、@moveSuccess="moveSuccess"）被挂载，但打开它的入口按钮「从公众号搬运」在模板中已被注释，wxNews.vis 永远不会被置 true，组件实际不可达。（`src/views/expert/expertStyle/expertStyleEdit.vue#L70`, `src/views/expert/expertStyle/expertStyleEdit.vue#L83`）
- **[file_upload_cos]** `src/utils/fullInput.js#setCosUrl → src/api/cos.js#uploadRichTextContent`：保存/发布时先 await fullTask.setCosUrl(contentUrl)：若正文还是 HTML 字符串（不是 fullInput txt 地址）就调用 uploadRichTextContent({content}) 上传到 COS 并返回 txt 地址；正文与上次一致且已有 COS 地址时直接复用，不重复上传。（`src/views/expert/expertStyle/expertStyleEdit.vue#L269`, `src/utils/fullInput.js#L88-L104`）
- **[route_navigation]** `上一页（$router.go(-1) → expert__expertStyle）`：returnBack() 关闭当前标签后回退一页；保存/发布成功后也会自动调用它返回专家风采列表。（`src/common/mixin.js#L423-L426`, `src/views/expert/expertStyle/expertStyleEdit.vue#L287`）

- **边界/异常**：尝试「从公众号搬运」 → 模板中该 el-button 已被注释（源码 L70），wxNewMove() 未绑定任何入口、不可达；wxGzhMove 组件仍被挂载，但其 wxNews.vis 永远不会置 true，moveSuccess 回调也属于死代码。（`src/views/expert/expertStyle/expertStyleEdit.vue#L70`, `src/views/expert/expertStyle/expertStyleEdit.vue#L299-L309`）
- **边界/异常**：未选择专家就点「保存」或「发布」 → save(type) 首行判断 !this.expertId，直接 this.$message.warning("请先选择专家！") 并 return，不弹确认框、不发请求。（`src/views/expert/expertStyle/expertStyleEdit.vue#L262`）
- **边界/异常**：在「您确定要保存吗？/您确定要发布吗？」确认框点取消，或提交过程中抛错 → 整个 save 被 try/catch 包裹：取消会让 await $confirm 抛异常进入 catch，console.error 输出后把 isLoading 复位为 false，页面停留不跳转。（`src/views/expert/expertStyle/expertStyleEdit.vue#L260-L292`）
- **边界/异常**：/admin/expert/guideDetail 返回 errno !== 0（如 id 已失效） → requestId 直接 this.$message.warning(res.errmsg) 后 return，表单保持 data 默认值（contentStyle 默认 1、publishStatus 默认 0、id 为空），此时再保存会走新建接口 /admin/expert/guide/create。（`src/views/expert/expertStyle/expertStyleEdit.vue#L186-L193`, `src/views/expert/expertStyle/expertStyleEdit.vue#L140-L149`）
- **边界/异常**：guideDetail / expertList / guideExist 的请求在 HTTP 层失败（axios reject，如断网或非 2xx） → requestId、querySearchAsync、isExist 三处都只挂 .then 未挂 .catch：请求以 rejection 结束后不会进入 errno !== 0 的提示分支，产生未捕获的 Promise rejection（全局 axios 响应拦截器对非 401/556 的 HTTP 错误会先提示「后台不能连接，请检查网络或联系协会易系统管理员」，401/556 则走登录过期清理）；requestId 失败时表单保持默认值，querySearchAsync 失败时下拉保持其首行已清空的空列表，isExist 失败时不带入任何已有风采数据。（`src/views/expert/expertStyle/expertStyleEdit.vue#L186-L194`, `src/views/expert/expertStyle/expertStyleEdit.vue#L215-L235`, `src/views/expert/expertStyle/expertStyleEdit.vue#L245-L257`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：展现形式选「标准模板」(contentStyle === 3) 时保存 → 编辑器虽被 v-show 隐藏，但 contentUrl 仍参与保存（await fullTask.setCosUrl(this.contentUrl)），contentStyle 以 3 提交（contentStyle || null 只在值为 0/空时才置 null）。（`src/views/expert/expertStyle/expertStyleEdit.vue#L64-L66`, `src/views/expert/expertStyle/expertStyleEdit.vue#L268-L276`）
- **边界/异常**：选中的专家没有关联会员（item.userId 为空） → handleChangeExpert 中 if (!this.userId) this.expertId = '' 会把已选专家清空，并继续用空 expertId 调用 isExist（isExist 首行 !this.expertId 直接 return），因此不会带入任何已有风采数据。（`src/views/expert/expertStyle/expertStyleEdit.vue#L237-L246`, `src/views/expert/expertStyle/expertStyleEdit.vue#L249-L251`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：contentDetail 自身有 2 个 API 调用点（_addTemp「保存为模板」与 _addStyle「保存为样式」各调用一次 addTemplate，是同一接口的两次调用），其内部子组件 tempLoad / imgLibLoad / styleTemp 的交互细节，以及 wxGzhMove 内部 getArticleFromWx 的交互细节，均未展开在本页入口切片内，本页只接收 confirmTemp / confirmImg / moveSuccess 三个回调。（`src/views/expert/expertStyle/expertStyleEdit.vue#L5-L6`, `src/views/expert/expertStyle/expertStyleEdit.vue#L83`, `src/components/contentDetail/index.vue#L16-L21`）
