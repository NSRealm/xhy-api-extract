# `POST /admin/declaration/update` — 编辑/删除/上下线项目申报

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-declare-service` (`xhy-declare`, 端口 `8093`) |
| 路由 ID | `dcf38cdaa0e2cecd` |
| 声明路径模板 | `/admin/declaration/update` |
| 解析后路径 | `/admin/declaration/update` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.declare.controller.AdminProjectDeclarationController#update(com.declare.entity.bo.XhyProjectDeclarationBo,com.shy.common.auth.entity.XhyPrincipal)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-declare-service/src/main/java/com/declare/controller/AdminProjectDeclarationController.java#L131-L137` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：12） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 80 | `paramInjection` | `param.login-info` | 服务端向标注 @LoginInfo 的 XhyPrincipal 形参注入完整登录主体（含 id、shId、username、mobile、adminBranch、isAdmin、userId、memberId、offerId、companyId、isMember、principalType[1=ADMIN/2=USER/3=LOGIN/5=COMPANY]），调用方无需传参；正常非白名单接口未登录由安全链拦 401。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `body` | `declaration` | `com.declare.entity.bo.XhyProjectDeclarationBo` | 是 | - |  |

#### 请求对象展开：`declaration` (`com.declare.entity.bo.XhyProjectDeclarationBo`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `id` | `java.lang.Long` | 否 | - |  |
| `shId` | `java.lang.Integer` | 否 | - |  |
| `branchId` | `java.lang.Integer` | 否 | - | 所属分支机构，0 表示总会 |
| `manageDeptId` | `java.lang.Long` | 否 | - | 管理部门：shy_dep.xhy_secretariat_dept.id<p>NULL = 不限部门（有项目申报权限的管理员都能看到）；仅所属为总会（branchId=0）的申报可设置，分支机构申报强制为 NULL；部门在 shy_dep 库、申报在 xhy_declare 库，跨库只存部门 id，不做外键、不做跨库 JOIN。 |
| `formId` | `java.lang.Long` | 否 | - |  |
| `title` | `java.lang.String` | 否 | - |  |
| `thumbImg` | `java.lang.String` | 否 | - | 配图 |
| `declarationSubject` | `java.lang.Integer` | 否 | - | 申报主体类型  1团体 2个人 3 项目 |
| `publishStatus` | `java.lang.Boolean` | 否 | - | 上下线 |
| `hideLastExpertName` | `java.lang.Boolean` | 否 | - | 是否隐藏上轮评审专家的姓名 |
| `publishTime` | `java.util.Date` | 否 | - | 发布时间 |
| `endTime` | `java.util.Date` | 否 | - | 截止时间 |
| `partakePoint` | `java.lang.Float` | 否 | - | 参与积分 |
| `note` | `java.lang.String` | 否 | - | 备注 |
| `contentId` | `java.lang.Long` | 否 | - | 申报说明，富文本。 zp_article_content表id |
| `contentUrl` | `java.lang.String` | 否 | - |  |
| `expertAcceptanceForm` | `java.lang.Long` | 否 | - | 专家评审需知-表单id |
| `showProcess` | `java.lang.Boolean` | 否 | - | 申报进度是否对用户可见 |
| `applySubmitCheck` | `java.lang.Integer` | 否 | - | 申报提交人： 0 允许非会员 1 仅限会员 2仅限单位会员 |
| `commitLimit` | `java.lang.String` | 否 | - |  |
| `openWaterMark` | `java.lang.Boolean` | 否 | - | 开启文件水印 |
| `waterMark` | `java.lang.String` | 否 | - | 水印文字 |
| `canResubmit` | `java.lang.Boolean` | 否 | - | 是否能重复提交 |
| `processTemplateId` | `java.lang.Integer` | 否 | - | 流程ID |
| `applyCompanyCheck` | `java.lang.Integer` | 否 | - | 申报单位： 0 允许非会员 1 仅限会员 |
| `applyUserCheck` | `java.lang.Integer` | 否 | - | 申报人员： 0 允许非会员 1 仅限会员 |
| `createTime` | `java.util.Date` | 否 | - |  |
| `updateTime` | `java.util.Date` | 否 | - |  |
| `deleted` | `java.lang.Boolean` | 否 | - |  |
| `isDistinctUser` | `java.lang.Boolean` | 否 | - | 是否限制申报人员不能重复 |
| `isTrimMean` | `java.lang.Boolean` | 否 | - | 专家评审打分是否去掉最低/最高分 |
| `resubmitDeadlineTime` | `java.util.Date` | 否 | - | 重提截止时间 |
| `isCheckRepeat` | `java.lang.Boolean` | 否 | - | 是否校验项目重名 |
| `enableMultiWorkGroup` | `java.lang.Boolean` | 否 | - | 是否开启多工作组 0=关闭(仅一个默认组) 1=开启 |
| `blindReviewEnabled` | `java.lang.Boolean` | 否 | - | 是否开启盲评 |
| `commentEditable` | `java.lang.Boolean` | 否 | - | 是否允许专家修改评审 |
| `enableMerge` | `java.lang.Boolean` | 否 | - | 是否开启申报合并 0=关闭 1=开启 |
| `certId` | `java.lang.Integer` | 否 | - | 获得证书（关联 zp_cert.id），0 表示未关联 |
| `content` | `java.lang.String` | 否 | - |  |
| `branchName` | `java.lang.String` | 否 | - | 列表展示用，不入库。0 为协会名称，否则为分支名称。 |
| `declareNum` | `java.lang.Integer` | 否 | - |  |
| `allRecordNum` | `java.lang.Integer` | 否 | - | MMS 行内数量包含草稿，与点击后展示的全部申报记录保持一致。 |
| `hasRecord` | `java.lang.Boolean` | 否 | - | MMS 行内申报入口按全部记录判断，包含草稿，避免误入新建表单。 |
| `assignedCount` | `java.lang.Integer` | 否 | - |  |
| `unassignedCount` | `java.lang.Integer` | 否 | - |  |
| `pointRuleId` | `java.lang.Integer` | 否 | - |  |
| `docTemplates` | `java.util.List<com.declare.entity.bo.XhyProjectDeclarationDocTemplateBo>` | 否 | - |  |
| `docTemplates[].id` | `java.lang.Long` | 是 | NotNull | 主键id |
| `docTemplates[].shId` | `java.lang.Integer` | 否 | - | 商会id |
| `docTemplates[].declarationId` | `java.lang.Long` | 是 | NotNull | 项目申报id |
| `docTemplates[].type` | `java.lang.Integer` | 是 | NotNull | 模板类型: 1-申报表 2-专家评审模板 |
| `docTemplates[].docName` | `java.lang.String` | 是 | NotNull | 模板文件名称 |
| `docTemplates[].createTime` | `java.util.Date` | 否 | - | 创建时间 |
| `docTemplates[].updateTime` | `java.util.Date` | 否 | - | 更新时间 |
| `docTemplates[].deleted` | `java.lang.Boolean` | 否 | - | 逻辑删除标识 |
| `docTemplates[].templateTypeBoList` | `java.util.List<com.declare.entity.bo.XhyProjectDeclarationDocTemplateTypeBo>` | 否 | - | 类型和模板的关联集合 |
| `docTemplates[].templateTypeBoList[].id` | `java.lang.Long` | 否 | - | id |
| `docTemplates[].templateTypeBoList[].shId` | `java.lang.Integer` | 否 | - | 协会id |
| `docTemplates[].templateTypeBoList[].declarationId` | `java.lang.Long` | 否 | - | 项目申报id |
| `docTemplates[].templateTypeBoList[].templateId` | `java.lang.Long` | 否 | - | 模板id |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `principal` | `auth.loginInfo` | 是 | `com.shy.common.auth.entity.XhyPrincipal` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（3 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端编辑/删除/上下线项目申报接口：先校验申报归属当前登录协会及管理分支权限，并强制以库中 shId 与登录分支覆盖入参归属；若为删除操作则在同一事务内清理 xhy_project_declaration、xhy_project_declare_record、xhy_expert_review_round 及远端流程与积分关联；若为编辑或上下线操作则校验分支/管理部门（必要时通过 Feign 校验部门归属）后更新 xhy_project_declaration，并在传入积分规则时同步积分关联。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 客户端请求 POST /admin/declaration/update，并经前置管理端认证、签名校验与参数注入过滤 | 接收请求体 declaration（启用 @Validated(Valid.Update.class) 校验）并注入 @LoginInfo 登录主体 XhyPrincipal principal | AdminProjectDeclarationController#update, XhyProjectDeclarationBo, XhyPrincipal | 进入 Controller 处理；若 @LoginInfo 注入缺失则抛 NoAuthorityException（HTTP 200 / businessCode 426） | `xhy-declare-service/src/main/java/com/declare/controller/AdminProjectDeclarationController.java#L131-L133` |
| 2 | 进入 AdminProjectDeclarationController#update 方法体 | 调用 projectDeclarationService.checkDeclarationBranch(declaration.getId(), principal)，当 declarationId != null && principal != null && principal.getShId() != null && principal.getShId() > 0 时按 id、sh_id、deleted=false 查询 xhy_project_declaration 表，随后校验是否存在及分支归属（adminBranch == 0 不限分支，否则须与库中 branchId 一致） | xhy_project_declaration | 校验通过继续执行；若 declaration == null 或分支不匹配则通过 AssertUtils.error 抛 ValidateException（HTTP 200 / businessCode 447） | `xhy-declare-service/src/main/java/com/declare/controller/AdminProjectDeclarationController.java#L134`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L425-L440` |
| 3 | 分支权限校验通过后调用 projectDeclarationService.update(declaration) | 调用 projectDeclarationService.update(declaration)：若 declaration.getId() != null 则调用 findById 查询 xhy_project_declaration 表获取 stored；强行将 declaration.shId 设为 stored.getShId()，并调用 applyBranchOnUpdate 通过 tokenUtils.getPrincipal()（从 HttpServletRequest 解析 Bearer token 并读取 Redis 认证主体）在 adminBranch != 0 时强制将 declaration.branchId 写回 principal.getAdminBranch() | xhy_project_declaration, TokenUtils#getPrincipal | stored == null 时抛 ValidateException（HTTP 200 / businessCode 447）；无请求上下文抛 BizException；未携带有效 token 或 Redis 无认证信息抛 AuthorityExpiredException；否则完成 shId 与 branchId 归一化 | `xhy-declare-service/src/main/java/com/declare/controller/AdminProjectDeclarationController.java#L135`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L498-L503`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L353-L358`, `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L35-L48`, `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L124-L138` |
| 4 | declaration.getDeleted() != null && declaration.getDeleted() 为真（删除分支） | 在 transactionTemplate.executeWithoutResult 事务内依次执行：projectDeclarationDao.removeById(declaration) 删除 xhy_project_declaration；projectDeclareRecordDao.deleteByDeclareId(shId, id) 删除 xhy_project_declare_record；expertReviewRoundService.deleteRoundByDeclareId(shId, id) 查询并删除 xhy_expert_review_round | xhy_project_declaration, xhy_project_declare_record, xhy_expert_review_round | 完成申报主表及关联申报记录、评审轮次表的本地删除操作 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L504-L510`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L490-L495`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L717-L722` |
| 5 | declaration.getDeleted() != null && declaration.getDeleted() 为真（删除分支，紧接本地删除后） | 在同一 transactionTemplate 事务内依次调用 com.shy.common.client.ProcessClient#deleteByParentSubjectId（POST /server/process/deleteByParentSubjectId）与 com.shy.common.client.ApiClient#clearPointRelation（POST /server/userPoint/clearPointRelation） | com.shy.common.client.ProcessClient (/server/process/deleteByParentSubjectId), com.shy.common.client.ApiClient (/server/userPoint/clearPointRelation) | 通知 xhy-api 清理关联流程及项目申报积分规则关联关系 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L504-L513` |
| 6 | !(declaration.getDeleted() != null && declaration.getDeleted())（编辑/上下线分支）；其中仅当 !(effectiveBranchId != null && effectiveBranchId > 0) 且 updateManageDeptId != null && updateManageDeptId > 0 && !updateManageDeptId.equals(stored.getManageDeptId()) 时触发 AdminClient#listDeptIds | 校验管理部门入参：若 updateManageDeptId < 0 直接抛异常；若 effectiveBranchId（取 declaration.branchId 或回退 stored.branchId）> 0 则将 declaration.manageDeptId 置为 0L；否则在满足管理部门变更条件时于本地写事务外调用 assertManageDeptValid，校验 shId > 0 并通过 com.shy.common.client.AdminClient#listDeptIds（GET /server/admin/listDeptIds）核对部门归属 | com.shy.common.client.AdminClient (/server/admin/listDeptIds) | manageDeptId < 0、shId <= 0 或部门不在返回列表中抛 BizException("管理部门无效，请重新选择")；AdminClient 调用异常抛 BizException("校验管理部门失败，请稍后重试")；校验通过则进入更新持久化 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L514-L532`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L323-L339` |
| 7 | !(declaration.getDeleted() != null && declaration.getDeleted()) 且部门校验通过；其中仅当 declaration.getPointRuleId() != null 时触发 ApiClient#addPointRelation | 调用 declaration.update()，并在 transactionTemplate.executeWithoutResult 事务内执行 projectDeclarationDao.updateProjectDeclaration(declaration) 更新 xhy_project_declaration 表（非空列按条件更新，endTime/resubmitDeadlineTime 无条件更新，manageDeptId <= 0 写 NULL）；若 declaration.getPointRuleId() != null，再调用 com.shy.common.client.ApiClient#addPointRelation（POST /server/userPoint/addPointRelation） | xhy_project_declaration, com.shy.common.client.ApiClient (/server/userPoint/addPointRelation) | 完成 xhy_project_declaration 更新及可选积分规则关联同步 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L533-L541`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclarationDaoImpl.java#L62-L184` |
| 8 | projectDeclarationService.update 正常执行完成 | 返回 ResponseUtil.ok() | ResponseUtil#ok | 返回 HTTP 200 / businessCode 0 的 JSON 成功响应 | `xhy-declare-service/src/main/java/com/declare/controller/AdminProjectDeclarationController.java#L136` |

### 5.2 副作用汇总

- **database** `xhy_project_declaration`：当 declaration.getDeleted() != null && declaration.getDeleted() 时，在事务内执行 projectDeclarationDao.removeById(declaration) 删除申报主表记录；当 !(declaration.getDeleted() != null && declaration.getDeleted()) 时，在事务内执行 projectDeclarationDao.updateProjectDeclaration(declaration) 更新申报字段（含无条件更新 endTime、resubmitDeadlineTime 及 manageDeptId 三态置值/置 NULL）。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L504-L508`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L535-L537`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclarationDaoImpl.java#L62-L184`）
- **database** `xhy_project_declare_record`：仅当 declaration.getDeleted() != null && declaration.getDeleted() 时，在事务内调用 projectDeclareRecordDao.deleteByDeclareId(declaration.getShId(), declaration.getId()) 按 sh_id 与 declaration_id 清理申报记录。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L504-L509`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L490-L495`）
- **database** `xhy_expert_review_round`：仅当 declaration.getDeleted() != null && declaration.getDeleted() 时，在事务内调用 expertReviewRoundService.deleteRoundByDeclareId(declaration.getShId(), declaration.getId()) 按 sh_id 与 declare_id 清理专家评审轮次记录。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L504-L510`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L717-L722`）
- **feign** `com.shy.common.client.ProcessClient (/server/process/deleteByParentSubjectId)`：仅当 declaration.getDeleted() != null && declaration.getDeleted() 时，在事务内通过 com.shy.common.client.ProcessClient 调用 POST /server/process/deleteByParentSubjectId（目标服务 xhy-api），按 shId 与 declarationId 删除关联流程。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L504-L513`）
- **feign** `com.shy.common.client.ApiClient (/server/userPoint/clearPointRelation)`：仅当 declaration.getDeleted() != null && declaration.getDeleted() 时，在事务内通过 com.shy.common.client.ApiClient 调用 POST /server/userPoint/clearPointRelation（目标服务 xhy-api），传入 declarationId 与 UserPointEnum.PROJECT_DEC_PARTAKE.getAutoType() 清理积分关联。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L504-L513`）
- **feign** `com.shy.common.client.AdminClient (/server/admin/listDeptIds)`：仅当 !(declaration.getDeleted() != null && declaration.getDeleted()) 且 !(effectiveBranchId != null && effectiveBranchId > 0) 且 updateManageDeptId != null && updateManageDeptId > 0 && !updateManageDeptId.equals(stored.getManageDeptId()) 时，在本地写事务外通过 com.shy.common.client.AdminClient 调用 GET /server/admin/listDeptIds（目标服务 xhy-api）获取本协会部门 ID 列表以校验 manageDeptId 合法性。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L522-L532`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L328-L338`）
- **feign** `com.shy.common.client.ApiClient (/server/userPoint/addPointRelation)`：仅当 !(declaration.getDeleted() != null && declaration.getDeleted()) 且 declaration.getPointRuleId() != null 时，在事务内通过 com.shy.common.client.ApiClient 调用 POST /server/userPoint/addPointRelation（目标服务 xhy-api），同步积分规则关联。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L535-L541`）

### 5.3 边界条件与异常分支

- @LoginInfo 登录主体上下文注入缺失 → 前置注入抛出 NoAuthorityException，经 GlobeExceptionHandler 处理返回 HTTP 200 / businessCode 426（`xhy-declare-service/src/main/java/com/declare/controller/AdminProjectDeclarationController.java#L133`）
- tokenUtils.getPrincipal() 获取当前请求为 null（无请求上下文） → 抛出 BizException("系统异常，未获取到请求")（HTTP 200）（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L354`, `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L36-L39`, `xhy-common/src/main/java/com/shy/common/util/RequestContextUtil.java#L21-L27`）
- tokenUtils.getPrincipal() 解析 Bearer token 为空或 Redis 中对应 Authentication 为 null → 抛出 AuthorityExpiredException（HTTP 200）（`xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L41-L46`, `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L132-L137`, `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L112-L122`）
- checkDeclarationBranch 中申报不存在/跨协会未命中（declaration == null），或非总会管理员操作非本分支申报（ownerBranchId != principal.getAdminBranch()），或 update 中按主键未查到记录（stored == null） → 通过 AssertUtils.error(..., NO_DECLARATION_PERMISSION) 抛出 ValidateException，返回 HTTP 200 / businessCode 447（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L427-L440`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L500-L501`）
- 非删除分支中入参 manageDeptId < 0 → 抛出 BizException("管理部门无效，请重新选择")（HTTP 200）（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L517-L520`）
- assertManageDeptValid 中 shId == null || shId <= 0，或 adminClient.listDeptIds 返回为空或不包含 manageDeptId → 抛出 BizException("管理部门无效，请重新选择")（HTTP 200）（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L325-L327`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L336-L338`）
- 调用 adminClient.listDeptIds(shId) 发生异常 → 记录错误日志并抛出 BizException("校验管理部门失败，请稍后重试")（HTTP 200）（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L329-L334`）
- 非删除分支中 effectiveBranchId > 0 或入参 manageDeptId <= 0（如传 0），以及 endTime / resubmitDeadlineTime 传 null → 所属分支机构时将 manageDeptId 置为 0L 并由 DAO 统一转为 NULL 落库；endTime 与 resubmitDeadlineTime 会被显式 set（支持更新为 NULL）（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L522-L525`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclarationDaoImpl.java#L118-L122`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclarationDaoImpl.java#L175-L178`）

### 5.4 静态不可判定 / 待核实项

- XhyProjectDeclarationDaoImpl#updateProjectDeclaration 源码切片在第 180 行截断，L181-L184 的更新时间赋值及 this.update(updateWrapper) 完整实现未在源码切片中完全展开（staticFacts.dbOps 记录了 L183 调用 this.update(updateWrapper)）。
- projectDeclarationDao.removeById、projectDeclareRecordDao.remove 与 reviewRoundDao.remove 执行物理 DELETE 还是 MyBatis-Plus 逻辑删除 UPDATE 取决于实体注解与全局配置，静态切片无法判定。
- declaration.update() 内部赋值逻辑、@Validated(Valid.Update.class) 具体校验规则、NO_DECLARATION_PERMISSION 提示文案以及 BizException / AuthorityExpiredException 映射的最终 businessCode 未在切片中展开。
- 删除分支事务内包含 ProcessClient#deleteByParentSubjectId 与 ApiClient#clearPointRelation、更新分支事务内包含 ApiClient#addPointRelation，远端 Feign 接口的内部逻辑及其异常对整体响应/回滚的实际表现超出本接口源码切片范围。
- 前置横切过滤器链（tenant.dev-inner-access-auth、auth.bearer-token、auth.principal-type-admin、body.request-body-cache、sign.request-signature）与 tokenUtils.getPrincipal() 在不同环境下的具体交互未在控制器/服务切片中展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_project_declaration` | L428 if (declarationId != null && principal != null && principal.getShId() != null && principal.getShId() > 0) | `projectDeclarationDao.selectLimitOne(projectDeclarationDao.getLambdaQueryWrapper().eq(XhyProjectDeclaration::getId,declarationId).eq(XhyProj...` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L429` |
| `read` (SELECT) | `xhy_project_declaration` | L428 if (declarationId != null && principal != null && principal.getShId() != null && principal.getShId() > 0) | `projectDeclarationDao.getLambdaQueryWrapper()` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L429` |
| `read` (SELECT) | `xhy_project_declaration` | 无条件 | `projectDeclarationDao.findById(declaration.getId())` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L500` |
| `write` (DML) | `xhy_project_declaration` | L504 if (declaration.getDeleted() != null && declaration.getDeleted()) | `projectDeclarationDao.removeById(declaration)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L508` |
| `write` (DML) | `xhy_project_declare_record` | L504 if (declaration.getDeleted() != null && declaration.getDeleted()) | `remove(wrapper)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L494` |
| `read` (SELECT) | `xhy_expert_review_round` | L504 if (declaration.getDeleted() != null && declaration.getDeleted()) | `reviewRoundDao.getLambdaQueryWrapper()` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L718` |
| `write` (DML) | `xhy_expert_review_round` | L504 if (declaration.getDeleted() != null && declaration.getDeleted()) | `reviewRoundDao.remove(wrapper)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L721` |
| `write` (DML) | `xhy_project_declaration` | L504 else !(declaration.getDeleted() != null && declaration.getDeleted()) | `this.update(updateWrapper)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclarationDaoImpl.java#L183` |

**跨服务 Feign 调用**：

| 目标服务 | 方法与路径 | 匹配状态 | 触发分支 | 调用位置 |
| --- | --- | --- | --- | --- |
| `xhy-api` | `POST /server/process/deleteByParentSubjectId` | `MATCHED` | L504 if (declaration.getDeleted() != null && declaration.getDeleted()) | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L511` |
| `xhy-api` | `POST /server/userPoint/clearPointRelation` | `MATCHED` | L504 if (declaration.getDeleted() != null && declaration.getDeleted()) | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L512` |
| `xhy-api` | `POST /server/userPoint/addPointRelation` | `MATCHED` | L538 if (declaration.getPointRuleId() != null) | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L539` |
| `xhy-api` | `GET /server/admin/listDeptIds` | `MATCHED` | L526 if (updateManageDeptId != null && updateManageDeptId > 0 && !updateManageDeptId.equals(stored.getManageD...) | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L330` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(declaration == null,NO_DECLARATION_PERMISSION)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L434` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(ownerBranchId != principal.getAdminBranch(),NO_DECLARATION_PERMISSION)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L439` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(stored == null,NO_DECLARATION_PERMISSION)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L501` |
| `com.shy.common.exception.BizException` | `-` | L518 if (updateManageDeptId != null && updateManageDeptId < 0) | `new BizException("管理部门无效，请重新选择")` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L519` |
| `com.shy.common.exception.BizException` | `-` | L325 if (shId == null \|\| shId <= 0) | `new BizException("管理部门无效，请重新选择")` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L326` |
| `com.shy.common.exception.BizException` | `-` | L526 if (updateManageDeptId != null && updateManageDeptId > 0 && !updateManageDeptId.equals(stored.getManageD...) | `new BizException("校验管理部门失败，请稍后重试")` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L333` |
| `com.shy.common.exception.BizException` | `-` | L336 if (deptIds == null \|\| !deptIds.contains(manageDeptId)) | `new BizException("管理部门无效，请重新选择")` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L337` |
| `com.shy.common.exception.BizException` | `-` | L37 if (request == null) | `new BizException("系统异常，未获取到请求")` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L38` |
| `com.shy.common.exception.AuthorityExpiredException` | `-` | L44 if (authentication == null) | `new AuthorityExpiredException()` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L45` |
| `com.shy.common.exception.AuthorityExpiredException` | `-` | L134 if (mustExist && StringUtils.isBlank(token)) | `new AuthorityExpiredException()` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L135` |


**调用链源码切片索引**：

- `[L0 controller]` `com.declare.controller.AdminProjectDeclarationController#update(com.declare.entity.bo.XhyProjectDeclarationBo,com.shy.common.auth.entity.XhyPrincipal)` → `xhy-declare-service/src/main/java/com/declare/controller/AdminProjectDeclarationController.java#L131-L137`
- `[L1 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#checkDeclarationBranch(java.lang.Long,com.shy.common.auth.entity.XhyPrincipal)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L419-L440`
- `[L1 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#update(com.declare.entity.bo.XhyProjectDeclarationBo)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L497-L543`
- `[L2 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#applyBranchOnUpdate(com.declare.entity.bo.XhyProjectDeclarationBo)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L352-L358`
- `[L2 service]` `com.declare.dao.impl.XhyProjectDeclareRecordDaoImpl#deleteByDeclareId(java.lang.Integer,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L489-L495`（条件：`L504 if (declaration.getDeleted() != null && declaration.getDeleted())`）
- `[L2 service]` `com.declare.service.impl.ExpertReviewRoundServiceImpl#deleteRoundByDeclareId(java.lang.Integer,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L716-L722`（条件：`L504 if (declaration.getDeleted() != null && declaration.getDeleted())`）
- `[L2 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#assertManageDeptValid(java.lang.Integer,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L316-L339`（条件：`L526 if (updateManageDeptId != null && updateManageDeptId > 0 && !updateManageDeptId.equals(stored.getManageD...)`）
- `[L2 service]` `com.declare.dao.impl.XhyProjectDeclarationDaoImpl#updateProjectDeclaration(com.declare.entity.po.XhyProjectDeclaration)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclarationDaoImpl.java#L61-L184`（条件：`L504 else !(declaration.getDeleted() != null && declaration.getDeleted())`）
- `[L3 component]` `com.shy.common.util.TokenUtils#getPrincipal()` → `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L35-L48`
- `[L4 other]` `com.shy.common.util.RequestContextUtil#getRequest()` → `xhy-common/src/main/java/com/shy/common/util/RequestContextUtil.java#L21-L27`
- `[L4 component]` `com.shy.common.util.TokenUtils#getTokenKey(javax.servlet.http.HttpServletRequest,boolean)` → `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L124-L138`
- `[L5 component]` `com.shy.common.util.TokenUtils#resolveBearerToken(javax.servlet.http.HttpServletRequest)` → `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L108-L122`
