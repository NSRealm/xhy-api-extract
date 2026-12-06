# `POST /admin/declaration/expert/score/category/update` — 更新专家评审打分类别

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-declare-service` (`xhy-declare`, 端口 `8093`) |
| 路由 ID | `ef19d5e9edc8c15d` |
| 声明路径模板 | `/admin/declaration/expert/score/category/update` |
| 解析后路径 | `/admin/declaration/expert/score/category/update` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.declare.controller.AdminExpertScoreCategoryController#update(java.lang.Integer,com.declare.entity.bo.XhyProjectExpertScoreCategoryBo)` |
| 声明返回类型 | `com.shy.common.entity.ApiResult<java.lang.Boolean>` |
| 源码位置 | `xhy-declare-service/src/main/java/com/declare/controller/AdminExpertScoreCategoryController.java#L40-L47` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：14） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 80 | `paramInjection` | `param.request-sh-id` | 服务端从登录令牌主体向标注 @RequestShId 的 Integer 形参注入当前租户 shId，彻底忽略前端传入的 shId 参数；默认 required=true，无租户归属（未登录或平台身份 shId<=0/null）直接返回 426 拒绝。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `body` | `categoryBo` | `com.declare.entity.bo.XhyProjectExpertScoreCategoryBo` | 是 | - |  |

#### 请求对象展开：`categoryBo` (`com.declare.entity.bo.XhyProjectExpertScoreCategoryBo`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `id` | `java.lang.Long` | 是 | NotNull | 主键id |
| `shId` | `java.lang.Integer` | 是 | NotNull | 商会id |
| `declarationId` | `java.lang.Long` | 是 | NotNull | 项目申报id |
| `name` | `java.lang.String` | 是 | NotBlank | 类别名称 |
| `scoreWeight` | `java.math.BigDecimal` | 否 | - | 分数权重 |
| `emptyItemCorrect` | `java.lang.Boolean` | 否 | - | 是否开启空项修正 |
| `emptyItemCorrectFormula` | `java.lang.String` | 否 | - | 空项修正公式，变量 [currentScore] 当前分值、[emptyScore] 空项分值 |
| `sortOrder` | `java.lang.Integer` | 否 | - |  |
| `createTime` | `java.util.Date` | 否 | - | 创建时间 |
| `updateTime` | `java.util.Date` | 否 | - | 更新时间 |
| `deleted` | `java.lang.Boolean` | 否 | - | 逻辑删除标识 |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（5 处） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "object",
  "properties": {
    "errno": {
      "const": 0
    },
    "errmsg": {
      "const": "成功"
    },
    "data": {
      "type": [
        "boolean",
        "null"
      ]
    }
  },
  "x-javaType": "com.shy.common.entity.ApiResult<java.lang.Boolean>"
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端更新专家评审打分类别接口：接收当前登录协会 shId 与待更新打分类别对象，依次校验原记录归属协会、关联申报归属协会以及同申报下是否存在同名配置项，通过后更新 xhy_project_expert_score_category 表记录并返回成功。staticFacts 中还包含 list(...) 在 nodeId 非空分支下的 ProcessClient/FormClient 远程调用，但在本接口 update -> checkDuplicate 路径下 nodeId 固定传 null，实际不会触发。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 请求到达 POST /admin/declaration/expert/score/category/update | 在通过管理端认证、请求体缓存与签名校验后，绑定请求体 categoryBo（按 Valid.Update 分组校验）并注入 @RequestShId 登录租户 shId，强制用 shId 覆盖 categoryBo.shId 后调用 scoreCategoryService.update(categoryBo) | AdminExpertScoreCategoryController.update, categoryBo, shId | 进入业务服务层执行更新；若上下文 shId 缺失则由框架抛出 NoAuthorityException（HTTP 200、业务码 426） | `xhy-declare-service/src/main/java/com/declare/controller/AdminExpertScoreCategoryController.java#L40-L45` |
| 2 | 进入 ProjectExpertScoreCategoryServiceImpl.update | 按 categoryBo.getId() 查询表 xhy_project_expert_score_category 中的现有记录，校验记录是否存在且 exist.getShId() 等于 categoryBo.getShId() | xhy_project_expert_score_category, scoreCategoryDao.findById | 记录不存在或归属协会不匹配时抛出 ValidateException("评审类别不存在或无操作权限")（业务码 447） | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L74-L76` |
| 3 | 原打分类别归属校验通过 | 调用 assertDeclarationInShId，按 categoryBo.getDeclarationId() 查询表 xhy_project_declaration，校验申报存在且属于当前 shId | xhy_project_declaration, projectDeclarationDao.findById | 申报不存在或归属协会不匹配时抛出 ValidateException("项目申报不存在或无操作权限")（业务码 447） | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L78`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L87-L90` |
| 4 | 申报归属校验通过；且 list(...) 满足 nodeId == null \|\| nodeId == 0 | 调用 checkDuplicate 内的 list(shId, declarationId, null, null)；因传入 nodeId 为 null，直接查询表 xhy_project_expert_score_category 中该 declarationId 的所有类别并按 sortOrder 升序、createTime 降序返回；在内存中检查是否存在 name 相同且 id 不同的记录 | xhy_project_expert_score_category, scoreCategoryDao.getByDeclarationId | 存在同名且不同 id 的配置项时抛出 ValidateException("已存在同名配置项，请勿重复配置！")（业务码 447）；否则通过重名校验 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L79`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L96-L99`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L113-L116`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectExpertScoreCategoryDaoImpl.java#L21-L26` |
| 5 | 仅当 list(shId, declarationId, projectTypeId, nodeId) 入参 nodeId != null && nodeId != 0 时触发（update 入口调用链路中不触发） | list(...) 在 nodeId 不为 null 且不为 0 的静态分支中：先调用 com.shy.common.client.ProcessClient（GET /server/process/getNodeByNodeId）获取节点信息；若节点类型为 EXPERT_SIGN，则调用 com.shy.common.client.ProcessClient（GET /server/process/getNodesByTemplateId）并经 ProcessNodeUtils.getLastCommentNode 回溯上一个 EXPERT_COMMENT 节点；随后调用 projectTypeService.getFormId 校验申报表 xhy_project_declaration 归属、查询 xhy_project_process_form 并再次调用 com.shy.common.client.ProcessClient（GET /server/process/getNodeByNodeId）获取 formId；当 formId 非空时调用 com.shy.common.client.FormClient（GET /server/form/getPageList）提取打分类别 ID 并查库 xhy_project_expert_score_category（注：update -> checkDuplicate 路径固定传 nodeId=null，实际不会进入本步骤） | com.shy.common.client.ProcessClient /server/process/getNodeByNodeId, com.shy.common.client.ProcessClient /server/process/getNodesByTemplateId, com.shy.common.client.FormClient /server/form/getPageList, xhy_project_declaration, xhy_project_expert_score_category | 若节点不存在抛出 ValidateException("未找到节点信息")；若申报不存在/无权限抛出 ValidateException；否则返回过滤后的打分类别列表 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L117-L141`, `xhy-common/src/main/java/com/shy/common/util/ProcessNodeUtils.java#L33-L64`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectTypeServiceImpl.java#L177-L185`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectProcessFormDaoImpl.java#L23-L28`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectExpertScoreCategoryDaoImpl.java#L30-L37` |
| 6 | 重名校验通过 | 调用 categoryBo.update() 后执行 scoreCategoryDao.updateById(categoryBo) 更新表 xhy_project_expert_score_category，控制器返回 ApiResult.ok() | xhy_project_expert_score_category, scoreCategoryDao.updateById | 成功更新打分类别记录并返回 HTTP 200、业务码 0 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L80-L81`, `xhy-declare-service/src/main/java/com/declare/controller/AdminExpertScoreCategoryController.java#L46` |

### 5.2 副作用汇总

- **db_write** `xhy_project_expert_score_category`：根据主键更新表 xhy_project_expert_score_category 中的评审打分类别记录（先执行 categoryBo.update() 后调用 scoreCategoryDao.updateById(categoryBo)）（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L80-L81`）
- **feign_call** `com.shy.common.client.ProcessClient /server/process/getNodeByNodeId`：条件触发：仅当 list(shId, declarationId, projectTypeId, nodeId) 的 nodeId != null && nodeId != 0 时（本接口 update -> checkDuplicate 固定传 nodeId=null 故不会触发），调用 com.shy.common.client.ProcessClient GET /server/process/getNodeByNodeId（processClient.getNodeByNodeId(nodeId) 及 projectTypeService.getFormId 内的 processClient.getNodeByNodeId(processNode)）查询流程节点信息（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L114-L117`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectTypeServiceImpl.java#L183`）
- **feign_call** `com.shy.common.client.ProcessClient /server/process/getNodesByTemplateId`：条件触发：仅当 list(...) 的 nodeId != null && nodeId != 0 且节点为会审节点（ProcessNodeTypeEnum.EXPERT_SIGN）时（update -> checkDuplicate 路径下不会触发），调用 com.shy.common.client.ProcessClient GET /server/process/getNodesByTemplateId 查询模板下全部节点以回溯上一个专家评审节点（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L121-L122`）
- **feign_call** `com.shy.common.client.FormClient /server/form/getPageList`：条件触发：仅当 list(...) 的 nodeId != null && nodeId != 0 且获取到非空 formId 时（update -> checkDuplicate 路径下不会触发），调用 com.shy.common.client.FormClient GET /server/form/getPageList 查询表单分页绑定的打分类别 ID（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L131-L135`）

### 5.3 边界条件与异常分支

- 请求缺少有效的管理端登录态或 @RequestShId 无法注入当前登录租户 ID（抛出 NoAuthorityException） → 由 GlobeExceptionHandler 处理并返回 HTTP 200、业务码 426（`xhy-declare-service/src/main/java/com/declare/controller/AdminExpertScoreCategoryController.java#L42`）
- 请求体 categoryBo 无法通过 @Validated(Valid.Update.class) 分组校验或 JSON 绑定失败 → 触发参数校验/绑定异常（具体业务码由全局异常处理器决定）（`xhy-declare-service/src/main/java/com/declare/controller/AdminExpertScoreCategoryController.java#L42`）
- 根据 categoryBo.getId() 查询的打分类别记录不存在，或 exist.getShId() 与当前登录 shId 不一致 → AssertUtils.error 抛出 ValidateException("评审类别不存在或无操作权限")，返回 HTTP 200、业务码 447（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L74-L76`）
- 根据 categoryBo.getDeclarationId() 查询的项目申报不存在，或 declaration.getShId() 与当前登录 shId 不一致 → AssertUtils.error 抛出 ValidateException("项目申报不存在或无操作权限")，返回 HTTP 200、业务码 447（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L88-L90`）
- 同申报下已存在与 categoryBo.getName() 相同且 id 不同的评审打分类别配置项 → AssertUtils.error 抛出 ValidateException("已存在同名配置项，请勿重复配置！")，返回 HTTP 200、业务码 447（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L97-L99`）
- list(...) 在 nodeId 不为 null 且不为 0 分支中调用 ProcessClient.getNodeByNodeId(nodeId) 返回 null → 抛出 ValidateException("未找到节点信息")（HTTP 200、业务码 447）；但在 update -> checkDuplicate 路径中传入 nodeId=null，不会进入该分支（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L117-L120`）
- list(...) 在 nodeId 不为 null 且不为 0 分支中调用 projectTypeService.getFormId(...) 查询的申报不存在或不属于当前 shId → AssertUtils.error 抛出 ValidateException("项目申报不存在或无操作权限")，返回 HTTP 200、业务码 447；但在 update -> checkDuplicate 路径下不会进入该分支（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectTypeServiceImpl.java#L179-L181`）

### 5.4 静态不可判定 / 待核实项

- categoryBo.update() 方法内部对字段（如更新时间/更新人）的赋值逻辑未在源码切片中展开。
- XhyProjectExpertScoreCategoryBo 上 Valid.Update 分组包含的具体 JSR-303 校验注解（如 id、declarationId、name 是否非空等）未在源码切片中展开。
- ProjectExpertScoreCategoryServiceImpl.update 方法未标注 @Transactional，校验与更新之间在并发请求下是否存在竞争条件（如同名校验后并发插入同名项）无法从当前切片完全判定。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_project_expert_score_category` | 无条件 | `scoreCategoryDao.findById(categoryBo.getId())` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L74` |
| `write` (DML) | `xhy_project_expert_score_category` | 无条件 | `scoreCategoryDao.updateById(categoryBo)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L81` |
| `read` (SELECT) | `xhy_project_declaration` | 无条件 | `projectDeclarationDao.findById(declarationId)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L88` |
| `read` (SELECT) | `xhy_project_declaration` | 无条件 | `projectDeclarationDao.getById(declareId)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectTypeServiceImpl.java#L179` |
| `read` (SELECT) | `xhy_project_expert_score_category` | 无条件 | `baseMapper.selectList(queryWrapper)` | `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L64` |
| `read` (SELECT) | `xhy_project_process_form` | 无条件 | `baseMapper.selectOne(queryWrapper)` | `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L43` |

**跨服务 Feign 调用**：

| 目标服务 | 方法与路径 | 匹配状态 | 触发分支 | 调用位置 |
| --- | --- | --- | --- | --- |
| `xhy-api` | `GET /server/process/getNodeByNodeId` | `MATCHED` | 无条件 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L117` |
| `xhy-api` | `GET /server/process/getNodesByTemplateId` | `MATCHED` | L121 if (Objects.equals(nodeBo.getType(),ProcessNodeTypeEnum.EXPERT_SIGN.getCode())) | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L122` |
| `xhy-api` | `GET /server/form/getPageList` | `MATCHED` | 无条件 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L135` |
| `xhy-api` | `GET /server/process/getNodeByNodeId` | `MATCHED` | 无条件 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectTypeServiceImpl.java#L183` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(exist == null \|\| !Objects.equals(exist.getShId(),categoryBo.getShId()),"评审类别不存在或无操作权限")` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L75` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(declaration == null \|\| !Objects.equals(declaration.getShId(),shId),"项目申报不存在或无操作权限")` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L89` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(isExist,"已存在同名配置项，请勿重复配置！")` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L99` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L118 if (nodeBo == null) | `new ValidateException("未找到节点信息")` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L119` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(declaration == null \|\| !Objects.equals(declaration.getShId(),shId),"项目申报不存在或无操作权限")` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectTypeServiceImpl.java#L180` |


**调用链源码切片索引**：

- `[L0 controller]` `com.declare.controller.AdminExpertScoreCategoryController#update(java.lang.Integer,com.declare.entity.bo.XhyProjectExpertScoreCategoryBo)` → `xhy-declare-service/src/main/java/com/declare/controller/AdminExpertScoreCategoryController.java#L40-L47`
- `[L1 service]` `com.declare.service.impl.ProjectExpertScoreCategoryServiceImpl#update(com.declare.entity.bo.XhyProjectExpertScoreCategoryBo)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L71-L82`
- `[L2 service]` `com.declare.service.impl.ProjectExpertScoreCategoryServiceImpl#assertDeclarationInShId(java.lang.Integer,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L84-L91`
- `[L2 service]` `com.declare.service.impl.ProjectExpertScoreCategoryServiceImpl#checkDuplicate(com.declare.entity.bo.XhyProjectExpertScoreCategoryBo)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L93-L100`
- `[L3 service]` `com.declare.service.impl.ProjectExpertScoreCategoryServiceImpl#list(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L112-L142`
- `[L4 service]` `com.declare.dao.impl.XhyProjectExpertScoreCategoryDaoImpl#getByDeclarationId(java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectExpertScoreCategoryDaoImpl.java#L20-L27`（条件：`L114 if (nodeId == null || nodeId == 0)`）
- `[L4 other]` `com.shy.common.util.ProcessNodeUtils#getLastCommentNode(java.util.List,java.lang.Long)` → `xhy-common/src/main/java/com/shy/common/util/ProcessNodeUtils.java#L22-L64`（条件：`L121 if (Objects.equals(nodeBo.getType(),ProcessNodeTypeEnum.EXPERT_SIGN.getCode()))`）
- `[L4 service]` `com.declare.service.impl.ProjectTypeServiceImpl#getFormId(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long,boolean)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectTypeServiceImpl.java#L176-L186`
- `[L4 service]` `com.declare.dao.impl.XhyProjectExpertScoreCategoryDaoImpl#findByIds(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectExpertScoreCategoryDaoImpl.java#L29-L38`
- `[L5 other]` `com.shy.common.util.ProcessNodeUtils#walkBackToComment(java.lang.Long,java.util.Map,java.util.Set)` → `xhy-common/src/main/java/com/shy/common/util/ProcessNodeUtils.java#L66-L97`（条件：`L121 if (Objects.equals(nodeBo.getType(),ProcessNodeTypeEnum.EXPERT_SIGN.getCode()))`）
- `[L5 service]` `com.declare.dao.impl.XhyProjectProcessFormDaoImpl#getExist(java.lang.Long,java.lang.Long,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectProcessFormDaoImpl.java#L22-L29`
- `[L5 dao]` `com.declare.entity.common.XhyBaseDaoImpl#getLambdaQueryWrapper()` → `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L29-L32`
- `[L5 dao]` `com.declare.entity.common.XhyBaseDaoImpl#selectList(com.baomidou.mybatisplus.core.conditions.Wrapper)` → `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L62-L66`
- `[L6 dao]` `com.declare.entity.common.XhyBaseDaoImpl#selectLimitOne(com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper)` → `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L40-L45`
