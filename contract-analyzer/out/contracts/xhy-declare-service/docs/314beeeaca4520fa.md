# `POST /mms/declaration/revoke` — 撤回申报信息

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-declare-service` (`xhy-declare`, 端口 `8093`) |
| 路由 ID | `314beeeaca4520fa` |
| 声明路径模板 | `/mms/declaration/revoke` |
| 解析后路径 | `/mms/declaration/revoke` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.declare.controller.MmsProjectDecController#revoke(java.lang.Integer,java.lang.Long,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-declare-service/src/main/java/com/declare/controller/MmsProjectDecController.java#L124-L129` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：2） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.request-user` | 服务端从登录会话自动向标注 @RequestUser 的 Long 形参注入当前用户 userId（调用方无需也不能通过请求参数伪造）；value=true 时要求已登录且已绑定用户，value=false 时游客默认注入 0L。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `queryOrForm` | `shId` | `java.lang.Integer` | 是 | - |  |
| `queryOrForm` | `recordId` | `java.lang.Long` | 是 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `userId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（1 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：POST /mms/declaration/revoke 在事务内读取 xhy_project_declare_record 和 xhy_project_declaration 校验可撤回状态后，将 xhy_project_declare_record 状态更新为 REVOKE，并调用 ProcessClient（/server/process/processRollback）撤销关联审批流程。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 收到 POST /mms/declaration/revoke 请求 | 进入接口切面与参数解析：校验 Bearer Token 认证（开发环境内网按 shId 免登注入）、请求体缓存与 JSON 参数合并、请求签名与防重放；解析 @RequestParam shId、recordId（空白串转 null）并由 @RequestUser 注入当前登录 userId | MmsProjectDecController#revoke, shId, recordId, userId | 缺少参数或类型绑定失败返回 HTTP 200、businessCode 443/445；@RequestUser 缺失返回 HTTP 200、businessCode 426；通过则进入控制器方法 revoke | `xhy-declare-service/src/main/java/com/declare/controller/MmsProjectDecController.java#L124-L126` |
| 2 | 参数注入与鉴权通过 | 控制器调用 projectDeclarationService.revoke(shId, recordId, userId)，开启声明式事务 @Transactional(rollbackFor = Exception.class) | ProjectDeclarationServiceImpl#revoke | 在事务上下文中执行撤回逻辑 | `xhy-declare-service/src/main/java/com/declare/controller/MmsProjectDecController.java#L127`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2422-L2423` |
| 3 | 进入 revoke 服务方法 | 依次调用 projectDeclareRecordDao.findById(recordId) 查询表 xhy_project_declare_record 获取 recordBo，再以 recordBo.getDeclarationId() 调用 projectDeclarationDao.findById 查询表 xhy_project_declaration 获取 declarationBo | xhy_project_declare_record, xhy_project_declaration | 获取申报记录与所属申报项目配置（若 recordBo 为 null 则在 L2425 触发空指针） | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2424-L2425` |
| 4 | 查询得到 recordBo 与 declarationBo 后 | 调用 recordBo.canWithDraw(declarationBo) 并通过 AssertUtils.error(!recordBo.canWithDraw(declarationBo), "当前状态不能撤回") 进行撤回条件校验 | recordBo#canWithDraw | 不允许撤回时抛出 ValidateException，返回 HTTP 200、businessCode 447；允许撤回则继续 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2427` |
| 5 | canWithDraw 校验通过 | 设置 recordBo.setStatus(DeclareRecordStageStatusEnum.REVOKE.getValue()) 并调用 projectDeclareRecordDao.updateById(recordBo) 更新表 xhy_project_declare_record | xhy_project_declare_record | 在事务内将申报记录状态更新为 REVOKE | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2429-L2430` |
| 6 | 状态更新完成后无条件执行流程回滚 | 调用 Feign 客户端 com.shy.common.client.ProcessClient#processRollback(userId, recordBo.getProcessId())（POST /server/process/processRollback）回滚对应流程，随后提交事务并由控制器返回 ResponseUtil.ok() | com.shy.common.client.ProcessClient (/server/process/processRollback), ResponseUtil.ok | 远端流程回滚成功且本地事务提交后返回 HTTP 200、businessCode 0；若抛出异常则本地事务回滚 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2433`, `xhy-declare-service/src/main/java/com/declare/controller/MmsProjectDecController.java#L128` |

### 5.2 副作用汇总

- **db_write** `xhy_project_declare_record`：在 @Transactional(rollbackFor = Exception.class) 事务中，将 recordBo 的 status 更新为 DeclareRecordStageStatusEnum.REVOKE.getValue() 并通过 updateById 写入表 xhy_project_declare_record（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2422`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2429-L2430`）
- **feign_call** `com.shy.common.client.ProcessClient POST /server/process/processRollback`：触发条件：在校验 recordBo.canWithDraw(declarationBo) 通过并更新 xhy_project_declare_record 状态后，在事务内无条件调用 Feign 客户端 com.shy.common.client.ProcessClient#processRollback 发起 POST /server/process/processRollback(userId, recordBo.getProcessId()) 撤销审批流程（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2433`）

### 5.3 边界条件与异常分支

- 缺少必填参数 shId 或 recordId，或非 String 参数传入空白串导致绑定失败 → 触发 MissingServletRequestParameterException 或 MethodArgumentTypeMismatchException，由 GlobeExceptionHandler 返回 HTTP 200、businessCode 443 或 445（`xhy-declare-service/src/main/java/com/declare/controller/MmsProjectDecController.java#L126`）
- @RequestUser 注入的 userId 上下文缺失 → 抛出 NoAuthorityException，由 GlobeExceptionHandler 返回 HTTP 200、businessCode 426（`xhy-declare-service/src/main/java/com/declare/controller/MmsProjectDecController.java#L126`）
- 申报记录不允许撤回（!recordBo.canWithDraw(declarationBo)） → AssertUtils.error 抛出 ValidateException（"当前状态不能撤回"），返回 HTTP 200、businessCode 447，事务不发生写库与 Feign 调用（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2427`）
- 调用 processClient.processRollback 抛出 Exception（含网络或下游异常） → 方法标注 @Transactional(rollbackFor = Exception.class)，将触发本地数据库事务回滚，撤销对 xhy_project_declare_record 的 REVOKE 状态更新（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2422`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2433`）
- recordId 对应的申报记录不存在（findById 返回 null） → 源码切片中未见对 recordBo 的显式判空，后续调用 recordBo.getDeclarationId() 将抛出 NullPointerException（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2424-L2425`）

### 5.4 静态不可判定 / 待核实项

- recordBo.canWithDraw(declarationBo) 内部对撤回状态、时间窗口及 declarationBo 判空的具体判断逻辑未在源码切片中展开。
- 参数 shId 在控制器传递给 ProjectDeclarationServiceImpl#revoke 后，切片代码（L2423-L2434）中未见对其使用或与 recordBo.getShId() 进行归属校验，无法从当前切片判定是否存在底层隐式过滤。
- ProcessClient#processRollback 下游接口内部处理及异常重试机制未在切片中展示。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_project_declare_record` | 无条件 | `projectDeclareRecordDao.findById(recordId)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2424` |
| `read` (SELECT) | `xhy_project_declaration` | 无条件 | `projectDeclarationDao.findById(recordBo.getDeclarationId())` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2425` |
| `write` (DML) | `xhy_project_declare_record` | 无条件 | `projectDeclareRecordDao.updateById(recordBo)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2430` |

**跨服务 Feign 调用**：

| 目标服务 | 方法与路径 | 匹配状态 | 触发分支 | 调用位置 |
| --- | --- | --- | --- | --- |
| `xhy-api` | `POST /server/process/processRollback` | `MATCHED` | 无条件 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2433` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!recordBo.canWithDraw(declarationBo),"当前状态不能撤回")` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2427` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2422`)

**调用链源码切片索引**：

- `[L0 controller]` `com.declare.controller.MmsProjectDecController#revoke(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/controller/MmsProjectDecController.java#L124-L129`
- `[L1 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#revoke(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2421-L2434`
