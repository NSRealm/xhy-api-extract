# `GET /admin/declaration/expert/isAssignedGroup` — 判断某一项目申报是否分配了工作组（用于区分不使用工作组的情况）

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-declare-service` (`xhy-declare`, 端口 `8093`) |
| 路由 ID | `5bbade31d9decc6d` |
| 声明路径模板 | `/admin/declaration/expert/isAssignedGroup` |
| 解析后路径 | `/admin/declaration/expert/isAssignedGroup` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.declare.controller.AdminExpertGroupController#isAssignedGroup(java.lang.Integer,java.lang.Long)` |
| 声明返回类型 | `com.shy.common.entity.ApiResult<java.lang.Boolean>` |
| 源码位置 | `xhy-declare-service/src/main/java/com/declare/controller/AdminExpertGroupController.java#L233-L239` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：6） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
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
| `query` | `declareId` | `java.lang.Long` | 是 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：判断指定项目申报（declareId）是否已分配工作组。先查询该申报下非草稿、非撤回状态的申报记录，若无记录则返回 false；若有记录则查询 xhy_project_expert_group_record 表是否存在未删除的关联记录，返回布尔值。接口为纯只读查询，无数据库写入及 Feign 外调。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | GET /admin/declaration/expert/isAssignedGroup 请求进入管理端控制器 | 执行管理端鉴权、请求签名校验及参数绑定：注入 @RequestShId Integer shId（必填）、接收必填参数 declareId（空白串转 null），调用 expertGroupService.isAssignedGroup(shId, declareId) | AdminExpertGroupController#isAssignedGroup | 进入 Service 层；若 shId 缺失返回 HTTP 200 / businessCode 426，若 declareId 缺失返回 443，若参数类型转换失败返回 445 | `xhy-declare-service/src/main/java/com/declare/controller/AdminExpertGroupController.java#L233-L239` |
| 2 | 进入 ExpertGroupServiceImpl#isAssignedGroup 方法时 | 调用 declareRecordDao.findByDeclarationId(shId, declareId, null) -> XhyBaseDaoImpl#selectList，按 shId、declarationId 及 status 不属于 [DRAFT, REVOKE] 查询申报记录并按 declareTime 降序排列，提取 recordIds 列表 | XhyProjectDeclareRecord | 得到有效申报记录 ID 列表 recordIds | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1008-L1011`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L101-L112`, `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L62-L66` |
| 3 | L1012 if (CollUtil.isEmpty(recordIds)) 成立时 | 判断 CollUtil.isEmpty(recordIds)，若为空则直接返回 false 并由 ApiResult.ok 包装响应 | recordIds | 返回 data=false（HTTP 200、businessCode 0） | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1012-L1014`, `xhy-declare-service/src/main/java/com/declare/controller/AdminExpertGroupController.java#L238` |
| 4 | recordIds 非空时 | 调用 groupRecordDao.getByRecordIds(shId, recordIds) -> XhyBaseDaoImpl#selectList，按 recordId IN recordIds、shId 及 deleted = 0 查询 xhy_project_expert_group_record，判断结果是否非空（CollUtil.isNotEmpty）并由 ApiResult.ok 返回 Boolean | xhy_project_expert_group_record | 返回是否已分配工作组的布尔结果（true 或 false，HTTP 200、businessCode 0） | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1015-L1016`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectExpertGroupRecordDaoImpl.java#L37-L46`, `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L29-L32`, `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L62-L66`, `xhy-declare-service/src/main/java/com/declare/controller/AdminExpertGroupController.java#L238` |

### 5.3 边界条件与异常分支

- 请求参数 declareId 缺失或为空白串（经 param.blank-non-string-null 转为 null 后触发 @RequestParam 必填校验） → 抛出 MissingServletRequestParameterException，由 GlobeExceptionHandler 处理返回 HTTP 200、businessCode 443（`xhy-declare-service/src/main/java/com/declare/controller/AdminExpertGroupController.java#L237`）
- 请求参数 declareId 类型转换或绑定失败 → 触发 MethodArgumentTypeMismatchException，由 GlobeExceptionHandler 处理返回 HTTP 200、businessCode 445（`xhy-declare-service/src/main/java/com/declare/controller/AdminExpertGroupController.java#L237`）
- 上下文注入 @RequestShId 缺失租户身份信息 → 抛出 NoAuthorityException，由 GlobeExceptionHandler 处理返回 HTTP 200、businessCode 426（`xhy-declare-service/src/main/java/com/declare/controller/AdminExpertGroupController.java#L237`）
- 指定 declareId 下不存在非 DRAFT/REVOKE 状态的申报记录（recordIds 为空） → 提前返回 false，不查询 xhy_project_expert_group_record（HTTP 200、businessCode 0）（`xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1010-L1014`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L101-L112`）

### 5.4 静态不可判定 / 待核实项

- XhyBaseDaoImpl#selectList 中 entityTransPlus.listTrans 的具体转换逻辑与 DeclareRecordStageStatusEnum 枚举底层值未在切片中展开
- dev-inner-access-auth 与签名校验等横切过滤器配置与适用环境依赖外部配置，未在方法源码中体现

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_project_expert_group_record` | 无条件 | `baseMapper.selectList(queryWrapper)` | `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L64` |


**调用链源码切片索引**：

- `[L0 controller]` `com.declare.controller.AdminExpertGroupController#isAssignedGroup(java.lang.Integer,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/controller/AdminExpertGroupController.java#L233-L239`
- `[L1 service]` `com.declare.service.impl.ExpertGroupServiceImpl#isAssignedGroup(java.lang.Integer,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1008-L1017`
- `[L2 service]` `com.declare.dao.impl.XhyProjectDeclareRecordDaoImpl#findByDeclarationId(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L101-L112`
- `[L2 service]` `com.declare.dao.impl.XhyProjectExpertGroupRecordDaoImpl#getByRecordIds(java.lang.Integer,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectExpertGroupRecordDaoImpl.java#L37-L46`
- `[L3 dao]` `com.declare.entity.common.XhyBaseDaoImpl#getLambdaQueryWrapper()` → `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L29-L32`
- `[L3 dao]` `com.declare.entity.common.XhyBaseDaoImpl#selectList(com.baomidou.mybatisplus.core.conditions.Wrapper)` → `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L62-L66`
