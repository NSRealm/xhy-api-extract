# `/new/supplyTag` — 信息发布 > 供求分类

- **`pageId`**：`new__supplyTag` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/publish/supplydemand/supplyTag.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L520-L528`

## 一、页面概览

「供求分类」页（/new/supplyTag）位于「信息发布 -> 供求分类」，是供求/产品展示分类（支持两级）的树形维护页：顶部展示分类总数并提供「添加」「返回」，表格以 el-table 的 lazy + childrenLoad 懒加载二级分类，操作列按行级别渲染「编辑」「添加子分类」「编辑子分类」「删除」，两个弹窗分别承担一级分类与子分类的新增/编辑，弹窗内可维护分类名称、分类图片（COS 上传后再经 cropper-pic 1:1 裁剪）、联系按钮文字与展开全文文字。路由静态声明了 hidden，左侧菜单显隐由 permission.js 按后端 res.path 重算；本路由不在免登录白名单内、无 meta.adminPerm 限制，登录后可直接 URL 直达。页面 created 即请求 /admin/supplyTag/list，展开行再按 parentId 懒加载，删除走 /admin/supplyTag/delete，分类图片经 COS 上传；本页通常由「供求信息」列表页或「供求信息详情」页的分类提示进入。

## 二、四层权限与入口约束

- **访问入口**：从「信息发布 -> 供求信息」列表页点「供求分类」进入（src/views/publish/supplydemand/supplyDemand.vue 第 460–470 行 pageTypeThat === 1 时 push /new/supplyTag），或从「供求信息详情」页分类提示气泡里的「点击此处」进入（src/views/publish/supplydemand/supplyDemandEdit.vue 第 299–303 行）；已登录管理员也可直接在地址栏访问 /new/supplyTag。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/supplyTag`） · 静态隐藏：`True`
- 静态路由表为该路由声明了 meta.hidden: true（src/router/index.js 第 524–527 行），但没有配置 meta.adminPerm
- 本路由不在 permission.js 的硬编码隐藏名单内；由于未配置 meta.adminPerm，permission.js 第 42–44 行不沿用静态 hidden，而是按后端返回的角色路径重算：checkPathExistence 在「信息发布」下命中 supplyTag 时 hidden=false（左侧菜单显示），后端未下发该路径时 hidden=true（隐藏）
- 这层只决定左侧导航是否展示，不参与路由注册，也不影响 URL 直达

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 whiteList 内（permission.js 第 158 行只对 whiteList 中的路径直接放行），进入前必须通过登录态校验
- 缺少 shId / adminId / Authorization 时 permission.js 第 160–168 行重定向到 /login
- 动态路由已注册后，beforeEach 只按 to.matched 中的 meta.adminPerm 拦截（第 170–178 行）；本路由无 adminPerm，登录后可直接通过 URL 直达，不存在按后端菜单路径拦截 URL 直达的逻辑
- 无物理路由裁剪门禁：动态路由全量 addRoutes 注册，本路由不会被删除

### 2.3 页内控件门控（`uiElementGuards`）
- 「添加」「返回」按钮无条件渲染在顶部工具栏（第 6–7 行）
- 「编辑子分类」仅 v-if="scope.row.level === 2 && subCategoryEnabled"（第 38 行）；本页作为路由入口未传 pageType，取 props 默认值 1，subCategoryEnabled = (pageType === 1 || pageType === 3) 成立（第 199–201 行），故二级分类按钮可见
- 「编辑」在 v-else 分支（第 39 行）：仅当不是「level === 2 && subCategoryEnabled」时显示，即一级行或未启用二级分类时才出现「编辑」
- 「添加子分类」仅 v-if="scope.row.level === 1 && subCategoryEnabled"（第 40 行）
- supplyVis 弹窗的「联系按钮文字」「展开全文文字」受 v-if="pageType !== 3" 控制（第 76–81 行）；typeAddVis 弹窗的同名两项受 v-if="pageType === 1" 控制（第 117–122 行）
- 「分类图片」列的图片仅在 scope.row.tagImg 非空时渲染（第 31 行）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 5 处前端调用点全部命中后端契约（对应 4 条去重后端路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created() 调用 getSupplyTagList()：以 {shId: this.$getShId(), page: this.page(1), limit: this.limit(10), parentId: parentId ? parentId : 0} 请求 GET /admin/supplyTag/list，并在 pageType === 2 时追加 type: 1、pageType === 3 时追加 type: 3；回调把 res.data.list 逐行补 level: 1、children: []、hasChildren: Boolean(item.childNum) || false 后写入 supplyTagList，count 取 res.count || 0，并把 parentModuleId 复位为 0。mounted() 为空实现，不发起请求。（覆盖 `callId`: new__supplyTag__c001__supplyTagList）；结果：渲染一级分类表格与头部「总数： {{ count }}」；childNum 大于 0 的行带展开箭头，可继续懒加载二级分类。 （证据：`src/views/publish/supplydemand/supplyTag.vue#L191-L195`, `src/views/publish/supplydemand/supplyTag.vue#L261-L294`, `src/views/publish/supplydemand/supplyTag.vue#L11-L14`）

## 四、用户核心交互流

### 展开一级分类懒加载二级分类（`flow_expand_children`）
- **触发入口**：`表格一级行的展开箭头（el-table 懒加载子节点）` / `:load="childrenLoad"（配合 lazy 与 :tree-props="{children: 'children', hasChildren: 'hasChildren'}"）`（`src/views/publish/supplydemand/supplyTag.vue#L11-L14`）
- **前置条件**：该行 hasChildren 为 true（初始化时由 Boolean(item.childNum) || false 计算）；展开前未命中懒加载缓存
  1. 条件：无条件 → childrenLoad(tree, treeNode, resolve) 先把 {tree, treeNode, resolve} 存入 loadMap，再以 {shId, page: 1, limit: 10000, parentId: tree.id}（pageType === 2 追加 type: 1、pageType === 3 追加 type: 3）await 请求 GET /admin/supplyTag/list。（`callId`: new__supplyTag__c002__supplyTagList） → 结果：拿到该父节点下的子分类原始列表（limit 10000，一次取全）。 （`src/views/publish/supplydemand/supplyTag.vue#L296-L309`）
  2. 条件：仅在 list 为空（!list || !list.length）时 → 当 parentModuleId 为真时用 $set 清空 this.$refs['Table'].store.states.lazyTreeNodeMap 里该父节点缓存，然后 resolve([])。 → 结果：展开后显示空子节点，不产生残留的旧子树。 （`src/views/publish/supplydemand/supplyTag.vue#L311-L315`）
  3. 条件：仅在 list 非空时 → 逐行补 level = 2；只有当 parentModuleId 为真时才用 $set 清空 lazyTreeNodeMap 中该父节点缓存（第 320 行，模板正常展开时 parentModuleId 通常为 0，这一行不执行）；随后写入 loadListMap.set(tree.id, newList) 并 resolve(newList)。 → 结果：二级分类渲染；「序号」列 sort-order-update 的 :list 取 loadListMap.get(row.parentId)，同级排序集合与父节点对应。 （`src/views/publish/supplydemand/supplyTag.vue#L316-L323`, `src/views/publish/supplydemand/supplyTag.vue#L22-L25`）

### 添加一级分类（`flow_add_category`）
- **触发入口**：`「添加」` / `@click="add"`（`src/views/publish/supplydemand/supplyTag.vue#L6`）
- **前置条件**：「添加」按钮无条件渲染在顶部工具栏
  1. 条件：无条件 → add() 置 parentModuleId = 0、tit = '添加分类'、supplyVis = true，清空 btnText 与 unfoldText，并把 item 重置为 {tagName: '', tagImg: '', sortOrder: this.count + 1 || ''}。 → 结果：打开标题为「添加分类」的弹窗，表单为空、序号预填总数 + 1。 （`src/views/publish/supplydemand/supplyTag.vue#L334-L345`, `src/views/publish/supplydemand/supplyTag.vue#L50-L50`）
  2. 条件：仅在 submit() 内两项校验通过后 → 点「确 定」触发 submit()：组装 params = {shId, btnText, unfoldText, ...item} 后按 pageType 补 type（2 → 1、3 → 3、默认 → 0）；因 tit 属于 ['添加分类','添加子分类']，调用 supplyTagListAdd(params)。（`callId`: new__supplyTag__c003__supplyTagListAdd） → 结果：res.errno === 0 时关闭弹窗（supplyVis = false、typeAddVis = false）并调用 getList() 刷新列表；否则 $message.warning(res.errmsg)，弹窗保持打开。 （`src/views/publish/supplydemand/supplyTag.vue#L86-L89`, `src/views/publish/supplydemand/supplyTag.vue#L386-L420`）

### 编辑一级分类（`flow_edit_category`）
- **触发入口**：`「编辑」` / `@click.stop="update(scope.row)"`（`src/views/publish/supplydemand/supplyTag.vue#L39`）
- **前置条件**：该行走了 v-else 分支，即不满足（level === 2 && subCategoryEnabled），通常是一级行；row.id 存在
  1. 条件：仅在 row.id 为真时（第 348 行 if (!row.id) return） → update(row) 置 tit = '编辑分类'，item 取 {id, tagName, tagImg}（不含 sortOrder），btnText 与 unfoldText 取该行值，再置 supplyVis = true。 → 结果：弹窗标题为「编辑分类」，字段回填当前行数据。 （`src/views/publish/supplydemand/supplyTag.vue#L347-L359`）
  2. 条件：仅在 submit() 内校验通过后 → submit() 组装 params（不追加 parentId，因为 tit 不是 '添加子分类'），因 tit 不在 ['添加分类','添加子分类'] 内，调用 supplyTagListUpdate(params)。（`callId`: new__supplyTag__c004__supplyTagListUpdate） → 结果：成功提示并关闭弹窗、getList() 刷新；失败仅 warning 并保留弹窗。 （`src/views/publish/supplydemand/supplyTag.vue#L386-L420`）

### 为一级分类添加子分类（`flow_add_sub_category`）
- **触发入口**：`「添加子分类」` / `@click="addType(scope.row)"`（`src/views/publish/supplydemand/supplyTag.vue#L40`）
- **前置条件**：v-if="scope.row.level === 1 && subCategoryEnabled" 成立（本页 pageType 默认 1，subCategoryEnabled 为 true）
  1. 条件：无条件 → addType(row) 置 parentModuleId = row ? row.id : 0（记录父分类），把 item 重置为 {tagName: '', tagImg: ''}，tit = '添加子分类'，清空 btnText/unfoldText，typeAddVis = true。 → 结果：打开标题为「添加子分类」的弹窗，父分类 ID 暂存在 parentModuleId。 （`src/views/publish/supplydemand/supplyTag.vue#L361-L372`, `src/views/publish/supplydemand/supplyTag.vue#L92-L92`）
  2. 条件：仅在 submit() 内 tagName 校验通过后（子分类不强制上传图片） → submit() 因 tit === '添加子分类' 而追加 params.parentId = this.parentModuleId，并调用 supplyTagListAdd(params)。 → 结果：成功后关闭弹窗并 getList()；此时 parentModuleId 为该父分类 ID——仅当该父节点此前已展开、childrenLoad 已把 {tree, treeNode, resolve} 记入 loadMap 时才会重拉该父节点子树，否则退回 getSupplyTagList() 整表刷新。 （`src/views/publish/supplydemand/supplyTag.vue#L408-L420`, `src/views/publish/supplydemand/supplyTag.vue#L247-L259`）

### 编辑二级分类（`flow_edit_sub_category`）
- **触发入口**：`「编辑子分类」` / `@click="editType(scope.row)"`（`src/views/publish/supplydemand/supplyTag.vue#L38`）
- **前置条件**：v-if="scope.row.level === 2 && subCategoryEnabled" 成立
  1. 条件：无条件 → editType(row) 置 parentModuleId = row.level === 1 ? 0 : row.parentId（二级行取父分类 ID），item = {...row} 整体拷贝当前行，tit = '编辑子分类'，清空 btnText/unfoldText，typeAddVis = true。 → 结果：打开标题为「编辑子分类」的弹窗并回填该子分类各字段。 （`src/views/publish/supplydemand/supplyTag.vue#L374-L384`）
  2. 条件：仅在 submit() 内校验通过后 → submit() 因 tit 为 '编辑子分类' 而不追加 parentId（只有 '添加子分类' 才追加），调用 supplyTagListUpdate(params)；注意 params 末尾展开 ...this.item，若该行数据带 btnText/unfoldText 键，item 里的这两个值会覆盖 submit() 开头被清空的两个字段。 → 结果：成功后关闭弹窗并 getList()；失败 warning 并保留弹窗。 （`src/views/publish/supplydemand/supplyTag.vue#L386-L420`）

### 删除分类（含子分类级联提示）（`flow_delete_category`）
- **触发入口**：`「删除」` / `@click.stop="del(scope.row)"`（`src/views/publish/supplydemand/supplyTag.vue#L41`）
- **前置条件**：操作列所有行都渲染「删除」按钮（无 v-if 守卫）；删除前必须通过 $confirm 二次确认
  1. 条件：无条件 → del(row) 先把 parentModuleId 置为 row.level === 1 ? 0 : row.parentId，再弹出 $confirm「确定要删除该分类吗？删除后关联数据会丢失且不可恢复，请谨慎操作！」（标题「提示」，type: warning）。 → 结果：用户点取消则 Promise 不进入 then，不发出任何请求。 （`src/views/publish/supplydemand/supplyTag.vue#L422-L426`）
  2. 条件：仅在用户确认删除后 → 调用 supplyTagListDelete({shId: this.$getShId(), id: row.id})（POST /admin/supplyTag/delete）。（`callId`: new__supplyTag__c005__supplyTagListDelete） → 结果：按 res.errno 用 success/warning 弹出 res.errmsg；res.errno === 0 时再调用 getList() 刷新（parentModuleId 非 0 则只刷新对应子树）。 （`src/views/publish/supplydemand/supplyTag.vue#L427-L434`）

### 上传分类图片并 1:1 裁剪（`flow_upload_and_crop_image`）
- **触发入口**：`「上传图片」（两个分类弹窗内的 el-upload）` / `el-upload :http-request="httpRequestCos" :on-success="uploadSuccess"`（`src/views/publish/supplydemand/supplyTag.vue#L69-L73`, `src/views/publish/supplydemand/supplyTag.vue#L110-L114`）
- **前置条件**：分类弹窗（supplyVis 或 typeAddVis）已打开；所选文件需通过 acceptImgMixin 与 beforeUploadMixin 校验（格式与 20M 上限由 mixin 提供）
  1. 条件：无条件 → httpRequestCos({file, onSuccess}) 调用 cosUploadFileObj({filePath: file, typeName: 'supply', type: 'tag', tmp: true}) 上传到 COS 临时区，成功后把结果交给 onSuccess(res) 交给 el-upload 的成功回调。 → 结果：得到 COS 临时图片地址，等待裁剪确认。 （`src/views/publish/supplydemand/supplyTag.vue#L218-L228`）
  2. 条件：无条件（el-upload on-success 触发） → uploadSuccess(res) 置 cropperObj = {img: res, vis: true}，唤起共享组件 cropper-pic（:fixedNumber="[1, 1]"、:type="{large: 'supply', small: 'tag'}"、tip 提示裁剪需保持 1:1、建议 80*80）。 → 结果：进入 1:1 裁剪界面。 （`src/views/publish/supplydemand/supplyTag.vue#L230-L235`, `src/views/publish/supplydemand/supplyTag.vue#L130-L132`）
  3. 条件：仅在裁剪弹窗回传快照时 → cropper-pic 的 @optSnapshot 回调把 cropperObj.vis 置 false，并把 item.tagImg 置为裁剪后的地址。 → 结果：弹窗内「分类图片」预览更新，submit 时随 params.tagImg 上送。 （`src/views/publish/supplydemand/supplyTag.vue#L237-L240`, `src/views/publish/supplydemand/supplyTag.vue#L56-L75`）

### 调整分类排序（序号列）（`flow_sort_order`）
- **触发入口**：`「序号」列排序控件（sort-order-update）` / `@changeSortOrder="getList"（api="updateSupplyTagSort"）`（`src/views/publish/supplydemand/supplyTag.vue#L20-L26`）
- **前置条件**：行数据带 orderSort（模板以 :row="{...row, orderSort: row.sortOrder}" 传入）；同级排序集合：level === 1 用 supplyTagList，level === 2 用 loadListMap.get(row.parentId)
  1. 条件：无条件 → 共享组件 sort-order-update 承担序号展示与排序编辑；点确认时先 emit confirmSortOrderCallback（发生在数值校验与 updateSupplyTagSort 请求之前，页面据此把 parentModuleId 置为 0 或 row.parentId），api 写回成功（res.errno === 0）后再 emit changeSortOrder，页面接该事件调用 getList()。 → 结果：排序变更后列表按新顺序刷新。 （`src/views/publish/supplydemand/supplyTag.vue#L20-L26`）
  2. 条件：仅在 parentModuleId 为真时 → getList() 走懒加载分支：loadMap 命中则 await childrenLoad(loadItem.tree, loadItem.treeNode, loadItem.resolve) 并把 parentModuleId 复位为 0，否则退回 getSupplyTagList()；parentModuleId 为 0 时直接 getSupplyTagList()（该 callId 已在初始化步骤覆盖）。 → 结果：二级分类排序后只刷新对应父节点子树，一级分类排序后整表重拉。 （`src/views/publish/supplydemand/supplyTag.vue#L247-L259`）

### 翻页与切换每页条数（`flow_paging`）
- **触发入口**：`底部分页器（total / sizes / prev / pager / next）` / `@current-change="handleCurrentChange" / @size-change="handleSizeChange"`（`src/views/publish/supplydemand/supplyTag.vue#L46-L48`）
- **前置条件**：el-pagination 的 :page-size 是字面量 10（未绑定 this.limit）、:total 绑定 count；页码与每页条数分别由 data 里的 page、limit 维护，并作为列表请求参数
  1. 条件：无条件 → handleCurrentChange(val) 置 page = val、handleSizeChange(val) 置 limit = val，两者随后都调用 getSupplyTagList() 重新请求（同一 callId new__supplyTag__c001__supplyTagList 已在初始化步骤覆盖）。 → 结果：按新页码/每页条数刷新一级分类列表与总数。 （`src/views/publish/supplydemand/supplyTag.vue#L325-L332`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`「返回」` / `@click="returnBack"`（`src/views/publish/supplydemand/supplyTag.vue#L7`）
- **前置条件**：顶部工具栏「返回」按钮无条件渲染
  1. 条件：无条件 → returnBack() 先 this.$closeTagView() 关闭当前页签，再 this.$router.go(-1) 回退。 → 结果：返回/回退到上一页（通常是「供求信息」列表或「供求信息详情」）。 （`src/views/publish/supplydemand/supplyTag.vue#L437-L440`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `new__supplyTag__c001__supplyTagList` | getSupplyTagList | `GET /admin/supplyTag/list` | `4554d3182512a3d534beb133c9aba27737c3b4ff117b57b5227ea10be5bf8132` | - | `src/views/publish/supplydemand/supplyTag.vue#L271` |
| `new__supplyTag__c002__supplyTagList` | childrenLoad | `GET /admin/supplyTag/list` | `4554d3182512a3d534beb133c9aba27737c3b4ff117b57b5227ea10be5bf8132` | - | `src/views/publish/supplydemand/supplyTag.vue#L309` |
| `new__supplyTag__c003__supplyTagListAdd` | 确 定 | `POST /admin/supplyTag/add` | `ffa3da47cf5ee787f6f62497cf75b9d4ab2f079657a5c5bb810451994317371b` | if (['添加分类','添加子分类'].includes(this.tit)) ; if (!params.tagName) return this.$message.warning('请输入分类名称！'); ; if (!params.tagImg && ['编辑分类','添加分类'].includes(this.tit)) return this.$message.warning('请上传分类图片！'); | `src/views/publish/supplydemand/supplyTag.vue#L412` |
| `new__supplyTag__c004__supplyTagListUpdate` | 确 定 | `POST /admin/supplyTag/update` | `71a54e78f57b64f236e5278a974cf31f3b6ca65f64c0b2d7fc1ee986b08b2afc` | else of if (['添加分类','添加子分类'].includes(this.tit)) ; if (!params.tagName) return this.$message.warning('请输入分类名称！'); ; if (!params.tagImg && ['编辑分类','添加分类'].includes(this.tit)) return this.$message.warning('请上传分类图片！'); | `src/views/publish/supplydemand/supplyTag.vue#L412` |
| `new__supplyTag__c005__supplyTagListDelete` | 删除 | `POST /admin/supplyTag/delete` | `63543ce49cca5b5a141c5a7264140225dfc993381d109b7d006f2b59f97f26bf` | - | `src/views/publish/supplydemand/supplyTag.vue#L427-L430` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `new__supplyTag__c001__supplyTagList` | `data.list` | `list` | 是 | - | `src/views/publish/supplydemand/supplyTag.vue#L274` |
| `new__supplyTag__c001__supplyTagList` | `data.count` | `count` | 是 | - | `src/views/publish/supplydemand/supplyTag.vue#L286` |
| `new__supplyTag__c002__supplyTagList` | `data.list` | `list` | 是 | - | `src/views/publish/supplydemand/supplyTag.vue#L310` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__util__sortOrderUpdate`（`src/components/util/sortOrderUpdate.vue`，确定性：`conditional`）
  - `comp__components__cropperPic__cropperPic`（`src/components/cropperPic/cropperPic.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/publish/supplydemand/supplyTag.vue#L439`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__util__sortOrderUpdate`：「序号」列每行挂载 sort-order-update 共享组件，负责排序编辑并以 api="updateSupplyTagSort" 写回，成功后通过 changeSortOrder 事件让页面刷新列表。（`src/views/publish/supplydemand/supplyTag.vue#L20-L26`）
- **[shared_component_open]** `comp__components__cropperPic__cropperPic`：分类图片上传成功后唤起 cropper-pic 进行 1:1 裁剪，裁剪结果经 optSnapshot 写回 item.tagImg。（`src/views/publish/supplydemand/supplyTag.vue#L130-L132`, `src/views/publish/supplydemand/supplyTag.vue#L230-L240`）
- **[file_upload_cos]** `COS:tmp（临时区）`：el-upload 以 :http-request="httpRequestCos" 覆盖默认上传，调用 src/api/cos.js#cosUploadFileObj({filePath, typeName: 'supply', type: 'tag', tmp: true}) 上传到 COS 临时区后再裁剪。（`src/views/publish/supplydemand/supplyTag.vue#L218-L228`）
- **[route_navigation]** `go(-1)（$router.go(-1)）`：「返回」→ returnBack：先 $closeTagView() 关闭当前页签，再 $router.go(-1) 回退上一页。（`src/views/publish/supplydemand/supplyTag.vue#L437-L440`）

- **边界/异常**：submit() 时分类名称为空（!params.tagName） → 提示「请输入分类名称！」并 return，不发起任何保存请求。（`src/views/publish/supplydemand/supplyTag.vue#L394-L394`）
- **边界/异常**：tit 为「编辑分类」或「添加分类」且未上传分类图片（!params.tagImg && ['编辑分类','添加分类'].includes(this.tit)） → 提示「请上传分类图片！」并 return；「添加子分类」「编辑子分类」不在该数组内，因此子分类允许无图。（`src/views/publish/supplydemand/supplyTag.vue#L395-L395`）
- **边界/异常**：update(row) 收到的行没有 id → 方法首行 return，不打开编辑弹窗。（`src/views/publish/supplydemand/supplyTag.vue#L348-L348`）
- **边界/异常**：childrenLoad 请求返回空子分类列表 → 清空 lazyTreeNodeMap 中该父节点缓存后 resolve([])，展开结果为空且不保留旧子树。（`src/views/publish/supplydemand/supplyTag.vue#L311-L315`）
- **边界/异常**：childrenLoad 的懒加载请求在 HTTP 层失败（网络异常/超时，拦截器先弹 error 再 reject） → childrenLoad 内 await 抛出后函数中断，resolve([]) 与 resolve(newList) 都不会执行，该展开行一直停在加载态；这个 rejection 未被捕获（控制台出现未处理的 Promise 拒绝），也不会自动回退到整表刷新。（`src/views/publish/supplydemand/supplyTag.vue#L296-L315`）
- **边界/异常**：getSupplyTagList 返回 res.errno !== 0 → $message.warning(res.errmsg)，supplyTagList 与 count 保持上一次的值（不置空）；请求异常进入 catch 时把 parentModuleId 复位为 0。（`src/views/publish/supplydemand/supplyTag.vue#L288-L294`）
- **边界/异常**：删除确认框点「取消」 → $confirm 的 then 不执行，供应分类列表不会被删除也不会刷新。（`src/views/publish/supplydemand/supplyTag.vue#L424-L434`）
- **边界/异常**：保存接口返回 res.errno !== 0 → 只 $message.warning(res.errmsg)，弹窗保持打开（关闭动作仅在 errno === 0 时执行），便于就地修改重试。（`src/views/publish/supplydemand/supplyTag.vue#L412-L419`）
- **边界/异常**：分类图片 COS 上传失败（cosUploadFileObj 内部已弹 error 后 reject：文件为空、文件名不合规、不支持 svg、图片超过 32M、上传失败或获取上传凭证失败） → httpRequestCos 只写了 .then(res => onSuccess(res))，没有 catch，rejection 未被捕获（控制台出现未处理的 Promise 拒绝）；el-upload 的 on-success 不触发，cropperObj 不会打开，裁剪与回填 item.tagImg 的流程都不会开始。（`src/views/publish/supplydemand/supplyTag.vue#L218-L228`, `src/api/cos.js#L175-L192`）
- **边界/异常**：pageType 取值决定上送的 type：2 → 1（项目合作）、3 → 3（产品展示）、其它 → 0（供求） → switch (this.pageType) 逐分支赋值，保证同一套分类维护界面服务多个业务域。（`src/views/publish/supplydemand/supplyTag.vue#L397-L406`）
- **边界/异常**：本页作为路由入口未传 pageType → 取 props 默认值 1，subCategoryEnabled = (pageType === 1 || pageType === 3) 为 true，因此二级分类相关按钮（添加子分类/编辑子分类）可见。（`src/views/publish/supplydemand/supplyTag.vue#L179-L184`, `src/views/publish/supplydemand/supplyTag.vue#L199-L201`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：sort-order-update 内部的排序交互与 updateSupplyTagSort 调用、cropper-pic 内部的裁剪与上传实现均在共享组件内部，未展开在本页入口切片内，故其失败分支与请求细节不可见。（`src/views/publish/supplydemand/supplyTag.vue#L20-L26`, `src/views/publish/supplydemand/supplyTag.vue#L130-L132`）
- **[other]**（`refId=None`）：排序号列的共享组件 sort-order-update 内部调用的 updateSupplyTagSort 未展开在本页页面级 apiCalls 中，以对应共享组件契约为准。（`src/views/publish/supplydemand/supplyTag.vue#L412-L412`, `src/views/publish/supplydemand/supplyTag.vue#L20-L26`）
- **[runtime_dependent]**（`refId=None`）：上传前的格式与 20M 体积校验来自局部混入 src/common/mixin.js 的 acceptImgMixin / beforeUploadMixin，实际可上传类型由该混入的 acceptImgMixin 字符串在运行时决定。（`src/views/publish/supplydemand/supplyTag.vue#L69-L73`, `src/common/mixin.js#L433-L444`）
