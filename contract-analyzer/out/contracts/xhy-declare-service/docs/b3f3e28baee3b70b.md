# `GET /mms/declaration/expertAcceptance` — 获取专家需知formId，如果返回0说明无需填写

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-declare-service` (`xhy-declare`, 端口 `8093`) |
| 路由 ID | `b3f3e28baee3b70b` |
| 声明路径模板 | `/mms/declaration/expertAcceptance` |
| 解析后路径 | `/mms/declaration/expertAcceptance` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.declare.controller.MmsProjectDecController#expertAcceptance(java.lang.Long,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-declare-service/src/main/java/com/declare/controller/MmsProjectDecController.java#L233-L237` |
| 行为复杂度 | `BRANCHED`（调用闭包方法数：4） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `query` | `declareId` | `java.lang.Long` | 是 | - |  |
| `query` | `userId` | `java.lang.Long` | 是 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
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
    },
    "data": {
      "type": [
        "string",
        "null"
      ],
      "x-javaType": "java.lang.Long",
      "x-jacksonRule": "CustomLongSerializer"
    }
  },
  "required": [
    "data",
    "errmsg",
    "errno"
  ],
  "additionalProperties": false
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：获取专家需知表单 formId：先查询申报主题是否存在及其 expertAcceptanceForm 配置（未配置或为 0 则返回 0），再查询 xhy_project_expert_acceptance 表确认该用户是否已填写过该主题的专家须知，已填写返回 0，未填写则返回对应的表单 ID（全链路只读）。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（请求入口） | 接收 GET /mms/declaration/expertAcceptance 请求，经 Bearer 认证与签名校验后，解析必填 @RequestParam declareId 与 userId 并调用 projectDeclarationService.getExpertAcceptance(declareId, userId) | MmsProjectDecController#expertAcceptance, ProjectDeclarationServiceImpl#getExpertAcceptance | 进入 getExpertAcceptance(declareId, userId) 方法 | `xhy-declare-service/src/main/java/com/declare/controller/MmsProjectDecController.java#L233-L237` |
| 2 | 无条件（进入 getExpertAcceptance） | 调用 projectDeclarationDao.getById(declareId) 查询 xhy_project_declaration 表，并使用 AssertUtils.error 校验申报主题非空 | xhy_project_declaration | 获得 declaration；若 declaration == null 则抛出 ValidateException("未找到申报主题")（HTTP 200 / businessCode 447） | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3693-L3694` |
| 3 | declaration != null | 判断 declaration.getExpertAcceptanceForm() 是否为 null 或 0 | declaration.expertAcceptanceForm | 若为 null 或 0 则直接返回 0L；否则继续检查用户是否已填写过专家须知 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3695-L3697` |
| 4 | declaration.getExpertAcceptanceForm() != null && declaration.getExpertAcceptanceForm() != 0 | 调用 expertAcceptanceDao.getByDeclareIdAndUserId(declareId, userId)（通过 LambdaQueryWrapper 拼接 declare_id、user_id 条件及 limit 1 执行 selectOne）查询 xhy_project_expert_acceptance 表 | xhy_project_expert_acceptance | 得到 expertAcceptance 记录（或 null） | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3698`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectExpertAcceptanceDaoImpl.java#L21-L26`, `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L40-L45` |
| 5 | 查询 expertAcceptance 后无条件执行 | 判断 expertAcceptance 是否非空：非空返回 0L，否则返回 declaration.getExpertAcceptanceForm()，最终由 Controller 通过 ResponseUtil.ok 包装返回 | ResponseUtil.ok | 返回 HTTP 200 / businessCode 0 的 JSON 响应（data 为 0L 或专家须知表单 formId） | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3699-L3702`, `xhy-declare-service/src/main/java/com/declare/controller/MmsProjectDecController.java#L236` |

### 5.3 边界条件与异常分支

- 缺少必填请求参数 declareId 或 userId，或参数类型转换失败 → 由 GlobeExceptionHandler 拦截：缺参返回 HTTP 200 / businessCode 443，类型转换或绑定失败返回 HTTP 200 / businessCode 445（空白串将被预处理为 null）（`xhy-declare-service/src/main/java/com/declare/controller/MmsProjectDecController.java#L235`）
- declaration == null（未找到申报主题） → AssertUtils.error 抛出 cn.hutool.core.exceptions.ValidateException("未找到申报主题")，返回 HTTP 200 / businessCode 447（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3693-L3694`）
- 申报主题未配置专家须知表单（expertAcceptanceForm 为 null 或 0）或该用户已有专家须知提交记录 → 均返回 0L，表示无需填写专家须知表单（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3695-L3701`）

### 5.4 静态不可判定 / 待核实项

- XhyBaseDaoImpl#selectLimitOne 中 entityTransPlus.trans(t, boClass) 的转换逻辑以及实体是否配置了逻辑删除/租户拦截未在切片中展开

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_project_declaration` | 无条件 | `projectDeclarationDao.getById(declareId)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3693` |
| `read` (SELECT) | `xhy_project_expert_acceptance` | 无条件 | `baseMapper.selectOne(queryWrapper)` | `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L43` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(declaration == null,"未找到申报主题")` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3694` |


**调用链源码切片索引**：

- `[L0 controller]` `com.declare.controller.MmsProjectDecController#expertAcceptance(java.lang.Long,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/controller/MmsProjectDecController.java#L233-L237`
- `[L1 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#getExpertAcceptance(java.lang.Long,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3691-L3703`
- `[L2 service]` `com.declare.dao.impl.XhyProjectExpertAcceptanceDaoImpl#getByDeclareIdAndUserId(java.lang.Long,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectExpertAcceptanceDaoImpl.java#L21-L26`
- `[L3 dao]` `com.declare.entity.common.XhyBaseDaoImpl#selectLimitOne(com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper)` → `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L40-L45`
