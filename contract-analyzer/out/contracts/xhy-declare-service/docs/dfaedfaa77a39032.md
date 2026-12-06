# `POST /admin/declaration/copy` — 复制项目申报

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-declare-service` (`xhy-declare`, 端口 `8093`) |
| 路由 ID | `dfaedfaa77a39032` |
| 声明路径模板 | `/admin/declaration/copy` |
| 解析后路径 | `/admin/declaration/copy` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.declare.controller.AdminProjectDeclarationController#copy(java.lang.Integer,java.lang.Long,java.lang.String,com.shy.common.auth.entity.XhyPrincipal)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-declare-service/src/main/java/com/declare/controller/AdminProjectDeclarationController.java#L139-L145` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：68） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.login-info` | 服务端向标注 @LoginInfo 的 XhyPrincipal 形参注入完整登录主体（含 id、shId、username、mobile、adminBranch、isAdmin、userId、memberId、offerId、companyId、isMember、principalType[1=ADMIN/2=USER/3=LOGIN/5=COMPANY]），调用方无需传参；正常非白名单接口未登录由安全链拦 401。 |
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
| `queryOrForm` | `declarationId` | `java.lang.Long` | 是 | - |  |
| `queryOrForm` | `title` | `java.lang.String` | 否 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |
| `principal` | `auth.loginInfo` | 是 | `com.shy.common.auth.entity.XhyPrincipal` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（8 处） |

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
    }
  },
  "required": [
    "errmsg",
    "errno"
  ],
  "additionalProperties": false
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端复制项目申报接口（POST /admin/declaration/copy）。在校验操作人租户与分支权限后，在声明式事务内读取源申报详情并上传富文本至 COS，依次通过 Feign 复制申报主表单、专家验收表单与流程模板，并在本地库中复制写入申报主记录、默认专家组、申报类型及表单页关联、评审结果类型、默认评审角色权限、导出文档模板（含类型与节点关联）以及专家评分模块，最后重映射表单页评分模块并绑定积分规则。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 客户端发起 POST /admin/declaration/copy 请求 | 请求经过认证与安全过滤链（内网直连免登/Bearer Token 认证、管理端主体校验、请求体缓存合并、请求签名防重放），注入 @RequestShId shId 与 @LoginInfo principal，绑定必填 @RequestParam Long declarationId（空白串转 null）和可选 String title。 | AdminProjectDeclarationController#copy | 参数缺失或校验失败返回 businessCode 443/445；上下文缺失抛出 NoAuthorityException（businessCode 426）；正常则进入控制器。 | `xhy-declare-service/src/main/java/com/declare/controller/AdminProjectDeclarationController.java#L139-L145` |
| 2 | 进入权限与分支校验（L142） | 调用 projectDeclarationService.checkDeclarationBranch(declarationId, principal)：当 declarationId、principal 及 principal.getShId() > 0 满足时，查询 xhy_project_declaration（限定 id、sh_id 和 deleted=false）；若记录为空或（principal.getAdminBranch() != 0 且 ownerBranchId != principal.getAdminBranch()）则拒绝。 | xhy_project_declaration, ProjectDeclarationServiceImpl#checkDeclarationBranch | 无权限时抛出 ValidateException(NO_DECLARATION_PERMISSION)（businessCode 447）；校验通过则执行复制。 | `xhy-declare-service/src/main/java/com/declare/controller/AdminProjectDeclarationController.java#L142`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L425-L440` |
| 3 | 进入 copy 事务方法（L143 / L546） | 进入 @Transactional(rollbackFor = Exception.class) 事务方法 copy(shId, declarationId, title)：调用 getDetail(declarationId) 查询 xhy_project_declaration、调用 ApiClient（/server/userPoint/getPointRuleId）获取积分规则 ID、调用 docTemplateService.getByDeclarationIdAndType 获取导出模板（读取 xhy_project_declaration_doc_template_type 等），并将 shId 设为源申报的 declaration.getShId()。 | xhy_project_declaration, ApiClient (/server/userPoint/getPointRuleId), xhy_project_declaration_doc_template_type | 获取完整源申报详情及关联积分规则与模板信息。 | `xhy-declare-service/src/main/java/com/declare/controller/AdminProjectDeclarationController.java#L143`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L545-L550`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L397-L407`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationDocTemplateServiceImpl.java#L192-L197` |
| 4 | 准备新申报属性与富文本内容（总是执行） | 执行 declaration.copy(title, declaration) 生成新申报属性，调用 applyBranchOnCopy（通过 TokenUtils.getPrincipal() 取登录信息并设置 branchId）并按规则置空或归一化 manageDeptId，随后调用 COSClientUtils#uploadContent 将正文富文本上传为 COS .txt 文件并写入 contentUrl。 | COSClientUtils#uploadContent | 生成新申报主数据属性与 COS contentUrl；若请求/认证异常或路径为空则抛 BizException/AuthorityExpiredException/ValidateException。 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L552-L564`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L360-L369`, `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1171-L1181`, `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L35-L48` |
| 5 | 复制表单与流程模板（总是执行） | 两次调用 FormClient（/server/form/copyDecForm）分别复制申报主表单和专家验收表单并更新 formId 与 expertAcceptanceForm；随后携带 fieldIdMap 与 pageIdMap 调用 ProcessClient（/server/process/copyTemplateWithForms）复制流程模板与暂存表单并更新 processTemplateId。 | FormClient (/server/form/copyDecForm), ProcessClient (/server/process/copyTemplateWithForms) | 获得新表单 ID、字段/表单页 ID 映射及新流程模板 ID。 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L566-L583` |
| 6 | 初始化默认组并复制申报类型（源类型或映射非空时执行相应批量写入） | 调用 expertGroupService.addGroup 向 xhy_project_expert_group 插入默认分组；随后调用 projectTypeService.copy，查询 xhy_project_declaration、xhy_project_declaration_type、xhy_project_declaration_type_page（及调用 ProcessClient（/server/process/getNodeByNodeId）），若源类型非空则批量插入 xhy_project_declaration_type，若类型映射与页面映射均非空则批量插入 xhy_project_declaration_type_page。 | xhy_project_expert_group, xhy_project_declaration_type, xhy_project_declaration_type_page, ProcessClient (/server/process/getNodeByNodeId) | 完成默认评审组写入及申报类型与类型-表单页关联复制；若项目申报校验失败抛 ValidateException（businessCode 447）。 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L585-L590`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L210-L218`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectTypeServiceImpl.java#L292-L330`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectTypeServiceImpl.java#L179-L183`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclarationTypePageDaoImpl.java#L23-L27` |
| 7 | 映射流程节点并写入结果类型、角色权限与申报主记录（总是执行） | 调用 buildCopyNodeIdMap（两次调用 ProcessClient（/server/process/getNodesByTemplateId）获取新旧模板节点列表构造 nodeIdMap）；调用 resultTypeService.copy 映射 nodeId 后批量插入 xhy_project_declaration_result_type；调用 declareAuditRoleService.initDefaultRolePermission 批量插入 xhy_project_declare_audit_role；调用 projectDeclarationDao.save(declaration) 插入 xhy_project_declaration 主记录。 | ProcessClient (/server/process/getNodesByTemplateId), xhy_project_declaration_result_type, xhy_project_declare_audit_role, xhy_project_declaration | 新申报主记录及结果类型、默认评审角色权限落库。 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L592-L599`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L637-L651`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectResultTypeServiceImpl.java#L117-L128`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclareAuditRoleServiceImpl.java#L82-L109` |
| 8 | 复制导出文档模板（总是执行） | 调用 docTemplateService.copy，读取 xhy_project_declaration_doc_template_type 与 xhy_project_declaration_doc_template_node，按新旧字段/页面/类型/节点 ID 映射处理模板后，分别批量插入 xhy_project_declaration_doc_template、xhy_project_declaration_doc_template_type 和 xhy_project_declaration_doc_template_node。 | xhy_project_declaration_doc_template, xhy_project_declaration_doc_template_type, xhy_project_declaration_doc_template_node | 完成申报导出文档模板及其类型、节点关联表的复制落库。 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L601-L603`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationDocTemplateServiceImpl.java#L318-L395`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationDocTemplateServiceImpl.java#L166` |
| 9 | 复制评分模块、重映射表单页评分模块并绑定积分规则（expertAcceptanceFormId 与 EXPERT_SIGN 分支按条件触发） | 调用 projectExpertScoreCategoryService.copy，读取 xhy_project_expert_score_category 并调用 ProcessClient（/server/process/getNodeByNodeId）、条件调用 ProcessClient（/server/process/getNodesByTemplateId）（当节点类型为 EXPERT_SIGN 时）与 FormClient（/server/form/getPageList），向 xhy_project_expert_score_category 批量插入副本得到 categoryIdMap；随后调用 remapCopiedFormScoreCategory 调用 FormClient（/server/form/remapPageScoreCategory）更新申报主表单（以及当 expertAcceptanceFormId != null 时更新专家验收表单）的评分模块映射，并调用 ProcessClient（/server/process/getNodesByTemplateId）；最后调用 ApiClient（/server/userPoint/addPointRelation）绑定积分规则。 | xhy_project_expert_score_category, ProcessClient (/server/process/getNodeByNodeId), ProcessClient (/server/process/getNodesByTemplateId), FormClient (/server/form/getPageList), FormClient (/server/form/remapPageScoreCategory), ApiClient (/server/userPoint/addPointRelation) | 完成评分模块复制、表单页评分模块重映射及积分规则关联；若节点不存在抛 ValidateException（businessCode 447）。 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L605-L611`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L614-L635`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L117-L135`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L144-L160` |
| 10 | copy 方法无异常返回 | 事务正常提交后，Controller 调用 ResponseUtil.ok() 返回成功响应。 | ResponseUtil.ok | 返回 HTTP 200、businessCode 0 的 JSON 响应。 | `xhy-declare-service/src/main/java/com/declare/controller/AdminProjectDeclarationController.java#L144` |

### 5.2 副作用汇总

- **db_write** `xhy_project_declaration`：向 xhy_project_declaration 插入复制生成的新项目申报主记录（L599）。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L599`）
- **db_write** `xhy_project_expert_group`：向 xhy_project_expert_group 插入一条默认专家评审分组记录（L217）。（`xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L217`）
- **db_write** `xhy_project_declaration_type`：当源申报存在申报类型时，向 xhy_project_declaration_type 批量插入复制后的申报类型（L307）。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectTypeServiceImpl.java#L307`）
- **db_write** `xhy_project_declaration_type_page`：当源申报类型与表单页映射均非空时，向 xhy_project_declaration_type_page 批量插入类型与表单页的关联记录（L328）。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectTypeServiceImpl.java#L328`）
- **db_write** `xhy_project_declaration_result_type`：向 xhy_project_declaration_result_type 批量插入映射新节点 ID 后的评审结果类型（L127）。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectResultTypeServiceImpl.java#L127`）
- **db_write** `xhy_project_declare_audit_role`：向 xhy_project_declare_audit_role 批量插入新申报的默认评审角色权限（L108）。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclareAuditRoleServiceImpl.java#L108`）
- **db_write** `xhy_project_declaration_doc_template`：向 xhy_project_declaration_doc_template 批量插入复制后的导出文档模板（L350）。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationDocTemplateServiceImpl.java#L350`）
- **db_write** `xhy_project_declaration_doc_template_type`：向 xhy_project_declaration_doc_template_type 批量插入复制后的导出模板类型关联（L373）。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationDocTemplateServiceImpl.java#L373`）
- **db_write** `xhy_project_declaration_doc_template_node`：向 xhy_project_declaration_doc_template_node 批量插入复制后的导出模板节点关联（L394）。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationDocTemplateServiceImpl.java#L394`）
- **db_write** `xhy_project_expert_score_category`：向 xhy_project_expert_score_category 批量插入复制后的专家评分模块（L158）。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L158`）
- **external_storage** `COSClientUtils#uploadContent`：无条件触发（copy 步骤上传富文本）：通过 cosClientUtils.uploadContent 将申报正文上传为 COS 对象存储 .txt 文件并更新 contentUrl。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L563`, `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1171-L1181`）
- **feign_call** `ApiClient (/server/userPoint/getPointRuleId)`：无条件触发（getDetail 内）：查询源申报关联的积分规则 ID。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L401`）
- **feign_call** `FormClient (/server/form/copyDecForm)`：无条件触发两次（copy 主流程 L568 与 L571）：分别复制申报主表单与专家验收表单。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L568`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L571`）
- **feign_call** `ProcessClient (/server/process/copyTemplateWithForms)`：无条件触发（copy 主流程 L582）：携带新旧字段与表单页映射复制流程模板及暂存表单。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L582`）
- **feign_call** `ProcessClient (/server/process/getNodesByTemplateId)`：无条件及条件触发：1) buildCopyNodeIdMap 中无条件调用两次查询新旧模板节点（L641、L642）；2) remapCopiedFormScoreCategory 中无条件调用查询模板节点（L626）；3) ProjectExpertScoreCategoryServiceImpl.copy 中当 nodeBo.getType() 等于 EXPERT_SIGN 时条件触发（L122）。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L641`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L642`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L626`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L122`）
- **feign_call** `ProcessClient (/server/process/getNodeByNodeId)`：无条件触发（ProjectTypeServiceImpl L183 与 ProjectExpertScoreCategoryServiceImpl L117）：查询流程节点信息以复制申报类型与评分模块。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectTypeServiceImpl.java#L183`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L117`）
- **feign_call** `FormClient (/server/form/getPageList)`：无条件触发（ProjectExpertScoreCategoryServiceImpl L135）：查询表单页列表以复制评分模块关联关系。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L135`）
- **feign_call** `FormClient (/server/form/remapPageScoreCategory)`：无条件与条件触发：在 remapCopiedFormScoreCategory 中无条件更新申报主表单页评分模块映射（L622）；当 expertAcceptanceFormId != null 时额外更新专家验收表单页评分模块映射（L624）。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L622`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L624`）
- **feign_call** `ApiClient (/server/userPoint/addPointRelation)`：无条件触发（copy 主流程 L610）：为复制后的新申报添加积分规则关联。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L610`）

### 5.3 边界条件与异常分支

- 缺少必填参数 declarationId 或参数类型转换/绑定失败 → 由 GlobeExceptionHandler 返回 HTTP 200、businessCode 443（缺少必填参数）或 445（类型转换/校验失败）。（`xhy-declare-service/src/main/java/com/declare/controller/AdminProjectDeclarationController.java#L141`）
- 未认证、非管理端主体、@RequestShId/@LoginInfo 上下文缺失，或 TokenUtils.getPrincipal() 获取请求/认证信息为空 → 拦截或抛出 NoAuthorityException（businessCode 426）、BizException 或 AuthorityExpiredException。（`xhy-declare-service/src/main/java/com/declare/controller/AdminProjectDeclarationController.java#L141`, `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L38`, `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L45`, `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L135`）
- 源申报不存在、不属于当前登录协会 shId、已删除，或非总会管理员操作其他分支机构申报 → 抛出 ValidateException(NO_DECLARATION_PERMISSION)，返回 HTTP 200、businessCode 447。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L434`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L439`）
- ProjectTypeServiceImpl 复制类型过程中校验项目申报不存在或 shId 不匹配，或初始化评审角色权限时 shId/declarationId 为空 → 抛出 ValidateException，返回 HTTP 200、businessCode 447。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectTypeServiceImpl.java#L180`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclareAuditRoleServiceImpl.java#L85-L86`）
- 复制评分模块时查询流程节点返回 nodeBo == null → 抛出 ValidateException("未找到节点信息")，返回 HTTP 200、businessCode 447。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L119`）
- COS 上传或字节读取时 filePath 为空，或生成雪花 ID 时发生时钟回拨 → 分别抛出 ValidateException("获取图片字节数组失败！", businessCode 447) 或 RuntimeException("Clock moved backwards. Refusing to generate id")。（`xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L572`, `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103`）

### 5.4 静态不可判定 / 待核实项

- 由于 DEPTH_TRUNCATED（深度上限 8，跳过 FormTemplateCopyUtils 3 处调用）及 SLICE_TRUNCATED（仅保留 24/66 个核心方法），ProjectDeclareAuditRoleServiceImpl.initDefaultRolePermission、ProjectDeclarationDocTemplateServiceImpl.copy、ProjectExpertScoreCategoryServiceImpl.copy、remapCopiedFormScoreCategory、COSClientUtils.uploadFile 等方法体完整实现未展开，仅依据静态 facts 与切片行号范围描述。
- XhyProjectDeclarationTypePageMapper.xml#L20-L33 含有 <if> 动态 SQL 标签，动态拼接过滤条件未在源码切片中展开。
- @Transactional(rollbackFor = Exception.class) 本地数据库事务内嵌套了多项 COS 上传及跨服务 Feign 写调用（copyDecForm、copyTemplateWithForms、remapPageScoreCategory、addPointRelation），数据库回滚无法自动撤销远程服务与对象存储副作用。
- ProjectDeclarationServiceImpl#getDetail（L399-L401）未对 findById 结果显式判空（依赖前置 checkDeclarationBranch 校验），并发删除场景下可能抛出空指针异常。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_project_declaration` | L428 if (declarationId != null && principal != null && principal.getShId() != null && principal.getShId() > 0) | `projectDeclarationDao.selectLimitOne(projectDeclarationDao.getLambdaQueryWrapper().eq(XhyProjectDeclaration::getId,declarationId).eq(XhyProj...` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L429` |
| `read` (SELECT) | `xhy_project_declaration` | L428 if (declarationId != null && principal != null && principal.getShId() != null && principal.getShId() > 0) | `projectDeclarationDao.getLambdaQueryWrapper()` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L429` |
| `write` (DML) | `xhy_project_declaration` | 无条件 | `projectDeclarationDao.save(declaration)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L599` |
| `read` (SELECT) | `xhy_project_declaration` | 无条件 | `projectDeclarationDao.findById(id)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L399` |
| `write` (DML) | `xhy_project_expert_group` | 无条件 | `expertGroupDao.save(expertGroupBo)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L217` |
| `write` (DML) | `xhy_project_declaration_type` | 无条件 | `projectDeclarationTypeDao.batchInsert(projectTypes)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectTypeServiceImpl.java#L307` |
| `write` (DML) | `xhy_project_declaration_type_page` | 无条件 | `typePageDao.batchInsert(adds)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectTypeServiceImpl.java#L328` |
| `write` (DML) | `xhy_project_declaration_result_type` | 无条件 | `projectDeclarationResultTypeDao.batchInsert(resultTypeBos)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectResultTypeServiceImpl.java#L127` |
| `write` (DML) | `xhy_project_declare_audit_role` | 无条件 | `projectDeclareAuditRoleDao.batchInsert(saves)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclareAuditRoleServiceImpl.java#L108` |
| `write` (DML) | `xhy_project_declaration_doc_template` | 无条件 | `docTemplateDao.batchInsert(targetTemplates)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationDocTemplateServiceImpl.java#L350` |
| `write` (DML) | `xhy_project_declaration_doc_template_type` | 无条件 | `docTemplateTypeDao.batchInsert(targetTemplateTypeBos)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationDocTemplateServiceImpl.java#L373` |
| `write` (DML) | `xhy_project_declaration_doc_template_node` | 无条件 | `docTemplateNodeDao.batchInsert(targetTemplateNodeBos)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationDocTemplateServiceImpl.java#L394` |
| `write` (DML) | `xhy_project_expert_score_category` | 无条件 | `scoreCategoryDao.batchInsert(categories)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L158` |
| `read` (SELECT) | `xhy_project_declaration_type_page` | 无条件 | `baseMapper.getTypePageBos(declareId,typeId,originPageId)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclarationTypePageDaoImpl.java#L26` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectDeclarationTypePageMapper.xml#L20-33` |
| `read` (SELECT) | `xhy_project_declaration_type` | 无条件 | `baseMapper.getTypePageBos(declareId,typeId,originPageId)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclarationTypePageDaoImpl.java#L26` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectDeclarationTypePageMapper.xml#L20-33` |
| `read` (SELECT) | `xhy_project_declaration_doc_template_type` | 无条件 | `docTemplateTypeDao.getByTemplateIds(templateIds)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationDocTemplateServiceImpl.java#L166` |
| `read` (SELECT) | `xhy_project_declaration_doc_template_node` | 无条件 | `baseMapper.selectList(queryWrapper)` | `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L64` |
| `read` (SELECT) | `xhy_project_declaration` | 无条件 | `projectDeclarationDao.getById(declareId)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectTypeServiceImpl.java#L179` |
| `read` (SELECT) | `xhy_project_expert_score_category` | 无条件 | `baseMapper.selectList(queryWrapper)` | `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L64` |
| `read` (SELECT) | `xhy_project_process_form` | 无条件 | `baseMapper.selectOne(queryWrapper)` | `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L43` |

**跨服务 Feign 调用**：

| 目标服务 | 方法与路径 | 匹配状态 | 触发分支 | 调用位置 |
| --- | --- | --- | --- | --- |
| `xhy-api` | `POST /server/form/copyDecForm` | `MATCHED` | 无条件 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L568` |
| `xhy-api` | `POST /server/form/copyDecForm` | `MATCHED` | 无条件 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L571` |
| `xhy-api` | `POST /server/process/copyTemplateWithForms` | `MATCHED` | 无条件 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L582` |
| `xhy-api` | `POST /server/userPoint/addPointRelation` | `MATCHED` | 无条件 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L610` |
| `xhy-api` | `GET /server/userPoint/getPointRuleId` | `MATCHED` | 无条件 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L401` |
| `xhy-api` | `GET /server/process/getNodesByTemplateId` | `MATCHED` | 无条件 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L641` |
| `xhy-api` | `GET /server/process/getNodesByTemplateId` | `MATCHED` | 无条件 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L642` |
| `xhy-api` | `POST /server/form/remapPageScoreCategory` | `MATCHED` | 无条件 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L622` |
| `xhy-api` | `POST /server/form/remapPageScoreCategory` | `MATCHED` | L623 if (expertAcceptanceFormId != null) | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L624` |
| `xhy-api` | `GET /server/process/getNodesByTemplateId` | `MATCHED` | 无条件 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L626` |
| `xhy-api` | `GET /server/process/getNodeByNodeId` | `MATCHED` | 无条件 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L117` |
| `xhy-api` | `GET /server/process/getNodesByTemplateId` | `MATCHED` | L121 if (Objects.equals(nodeBo.getType(),ProcessNodeTypeEnum.EXPERT_SIGN.getCode())) | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L122` |
| `xhy-api` | `GET /server/form/getPageList` | `MATCHED` | 无条件 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L135` |
| `xhy-api` | `GET /server/process/getNodeByNodeId` | `MATCHED` | 无条件 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectTypeServiceImpl.java#L183` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(declaration == null,NO_DECLARATION_PERMISSION)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L434` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(ownerBranchId != principal.getAdminBranch(),NO_DECLARATION_PERMISSION)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L439` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(shId == null,"商会id不能为空")` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclareAuditRoleServiceImpl.java#L85` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(declarationId == null,"项目申报id不能为空")` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclareAuditRoleServiceImpl.java#L86` |
| `com.shy.common.exception.BizException` | `-` | L37 if (request == null) | `new BizException("系统异常，未获取到请求")` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L38` |
| `com.shy.common.exception.AuthorityExpiredException` | `-` | L44 if (authentication == null) | `new AuthorityExpiredException()` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L45` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L118 if (nodeBo == null) | `new ValidateException("未找到节点信息")` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L119` |
| `com.shy.common.exception.AuthorityExpiredException` | `-` | L134 if (mustExist && StringUtils.isBlank(token)) | `new AuthorityExpiredException()` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L135` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(declaration == null \|\| !Objects.equals(declaration.getShId(),shId),"项目申报不存在或无操作权限")` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectTypeServiceImpl.java#L180` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L571 if (StringUtils.isBlank(filePath)) | `new ValidateException("获取图片字节数组失败！")` | `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L572` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L72 if (bodyElement instanceof XWPFParagraph) | `AssertUtils.error(targetId != null && targetId < 0,"模板字段旧ID存在歧义：" + sourceId + "，请改用对应表单的当前字段ID")` | `xhy-common/src/main/java/com/shy/common/util/FormTemplateCopyUtils.java#L119` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L546`), `@Transactional` (`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclareAuditRoleServiceImpl.java#L83`), `@Transactional` (`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationDocTemplateServiceImpl.java#L318`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/68 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.declare.controller.AdminProjectDeclarationController#copy(java.lang.Integer,java.lang.Long,java.lang.String,com.shy.common.auth.entity.XhyPrincipal)` → `xhy-declare-service/src/main/java/com/declare/controller/AdminProjectDeclarationController.java#L139-L145`
- `[L1 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#checkDeclarationBranch(java.lang.Long,com.shy.common.auth.entity.XhyPrincipal)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L419-L440`
- `[L1 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#copy(java.lang.Integer,java.lang.Long,java.lang.String)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L545-L612`
- `[L2 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#getDetail(java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L397-L407`
- `[L2 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#applyBranchOnCopy(com.declare.entity.bo.XhyProjectDeclarationBo)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L360-L369`
- `[L2 component]` `com.shy.common.util.COSClientUtils#uploadContent(java.lang.String,java.lang.Integer)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1171-L1181`
- `[L2 service]` `com.declare.service.impl.ExpertGroupServiceImpl#addGroup(java.lang.Integer,java.lang.Long,java.lang.String)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L210-L218`
- `[L2 service]` `com.declare.service.impl.ProjectTypeServiceImpl#copy(java.lang.Integer,java.lang.Long,java.lang.Long,java.util.Map)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectTypeServiceImpl.java#L289-L330`
- `[L2 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#buildCopyNodeIdMap(java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L637-L651`
- `[L2 service]` `com.declare.service.impl.ProjectResultTypeServiceImpl#copy(java.lang.Integer,java.lang.Long,java.lang.Long,java.util.Map)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectResultTypeServiceImpl.java#L113-L128`
- `[L2 service]` `com.declare.service.impl.ProjectDeclareAuditRoleServiceImpl#initDefaultRolePermission(java.lang.Integer,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclareAuditRoleServiceImpl.java#L82-L109`
- `[L2 service]` `com.declare.service.impl.ProjectDeclarationDocTemplateServiceImpl#copy(java.lang.Integer,java.lang.Long,java.lang.Long,java.util.Map,java.util.Map,java.util.Map,java.util.Map)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationDocTemplateServiceImpl.java#L318-L395`
- `[L2 service]` `com.declare.service.impl.ProjectExpertScoreCategoryServiceImpl#copy(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L144-L160`
- `[L2 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#remapCopiedFormScoreCategory(java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Long,java.util.Map)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L614-L635`
- `[L3 service]` `com.declare.service.impl.ProjectDeclarationDocTemplateServiceImpl#getByDeclarationIdAndType(java.lang.Long,java.lang.Integer)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationDocTemplateServiceImpl.java#L192-L197`
- `[L3 component]` `com.shy.common.util.TokenUtils#getPrincipal()` → `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L35-L48`
- `[L3 other]` `com.shy.common.util.UUIDGen#getUUID()` → `xhy-common/src/main/java/com/shy/common/util/UUIDGen.java#L16-L18`
- `[L3 component]` `com.shy.common.util.COSClientUtils#uploadFile(byte[],java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L273-L296`
- `[L3 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`
- `[L3 service]` `com.declare.service.impl.ProjectTypeServiceImpl#getProjectType(java.lang.Integer,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectTypeServiceImpl.java#L44-L51`
- `[L3 service]` `com.declare.dao.impl.XhyProjectDeclarationTypePageDaoImpl#getTypePageBos(java.lang.Long,java.lang.Long,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclarationTypePageDaoImpl.java#L23-L27`
- `[L3 service]` `com.declare.dao.impl.XhyProjectDeclarationResultTypeDaoImpl#getWithAllNode(java.lang.Integer,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclarationResultTypeDaoImpl.java#L35-L42`
- `[L3 service]` `com.declare.dao.impl.XhyProjectDeclareAuditRoleDaoImpl#getByDeclarationId(java.lang.Integer,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareAuditRoleDaoImpl.java#L20-L27`
- `[L3 service]` `com.declare.dao.impl.XhyProjectDeclarationDocTemplateDaoImpl#getByDeclarationIdAndType(java.lang.Long,java.lang.Integer)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclarationDocTemplateDaoImpl.java#L24-L33`
