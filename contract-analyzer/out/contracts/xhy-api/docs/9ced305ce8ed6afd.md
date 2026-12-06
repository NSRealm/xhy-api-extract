# `GET /admin/expertExtract/resultList` — 抽签详情

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `9ced305ce8ed6afd` |
| 声明路径模板 | `/admin/expertExtract/resultList` |
| 解析后路径 | `/admin/expertExtract/resultList` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminExpertExtractController#resultList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminExpertExtractController.java#L44-L50` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：8） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.request-sh-id` | 服务端从登录令牌主体向标注 @RequestShId 的 Integer 形参注入当前租户 shId，彻底忽略前端传入的 shId 参数；默认 required=true，无租户归属（未登录或平台身份 shId<=0/null）直接返回 426 拒绝。 |
| 90 | `other` | `aop.log-info-init` | 在匹配控制器方法执行前将客户端 IP（IpUtil.getClientIp()）写入 SLF4J MDC 的 ip 键，方法结束（含异常）后清空整个线程 MDC；不拦截请求，不修改请求或响应。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 95 | `other` | `mybatis.datasource-rw-routing` | 在 xhy-api、xhy-super-admin、xhy-open-api 调用 com.shy..*.service.* 公有方法时，按 @DataSource 注解与方法名前缀自动将当前线程数据库查询路由到主库（WRITE）或只读从库（READ），调用结束或抛异常时清理 ThreadLocal；读接口若命中从库可能存在主从复制延迟。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `query` | `status` | `java.lang.Integer` | 否 | - |  |
| `query` | `extractId` | `java.lang.Integer` | 是 | - |  |
| `query` | `page` | `java.lang.Integer` | 否 | `1` |  |
| `query` | `size` | `java.lang.Integer` | 否 | `10` |  |
| `query` | `keyword` | `java.lang.String` | 否 | - |  |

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
      "type": "object",
      "additionalProperties": true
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端抽签详情查询：GET /admin/expertExtract/resultList，需管理端登录态并由 @RequestShId 注入租户 shId。按 extractId 分页查询抽签结果（多表联查，可按 status 与 keyword 过滤），按会所配置决定是否给手机号打掩码，再统计通过/待办/拒绝/回避数量并按租户回查抽签事项，最终返回列表、各项计数、toDraw 与事项配置。纯读接口，无写库、无跨服务调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | AdminExpertExtractController#resultList 接收 @RequestShId shId、status、@RequestParam extractId(必填)、page(默认1)、size(默认10)、keyword，调用 expertExtractService.resultList(...) 后用 ResponseUtil.ok 包装返回 | /admin/expertExtract/resultList | HTTP 200、业务码 0，返回 Map 结果 | `xhy-api/src/main/java/com/shy/admin/controller/AdminExpertExtractController.java#L44-L50` |
| 2 | 无条件（前置校验通过后执行） | 执行 PageHelper.startPage(page,size) 开启分页，再调用 expertExtractResultMapper.resultList(shId,status,extractId,keyword)（带 if 动态条件的多表联查）返回 ExpertExtractResultVo 列表 | xhy_expert_extract_result, zp_expert_info, zp_expert_tag, xhy_classification, xhy_user | 返回当前租户当前页的抽签结果列表 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertExtractServiceImpl.java#L331-L333`, `xhy-biz/xhy-biz-expert/src/main/resources/com/shy/db/dao/XhyExpertExtractResultMapper.xml#L29-70` |
| 3 | 无条件（列表非空时执行） | checkListCoverMobile 调用 chamberConfigService.checkListCoverMobile(shId,true)，经 globalConfigMapper.selectByPrimaryKey(shId) 读取 xhy_global_config.listCoverMobile，开启时用 MobileCoverUtil.coverMobile 脱敏 mobile | xhy_global_config, mobile | 按会所配置决定列表手机号是否已掩码 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertExtractServiceImpl.java#L357-L367`, `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L56-L58` |
| 4 | 无条件（前置校验通过后执行） | 依次调用 countByStatus(shId,1/0/-1/-2,extractId)，每次执行 expertExtractResultMapper.selectCountByExample(example) 统计通过、待办、拒绝、回避数量 | xhy_expert_extract_result | 得到 passExpertNum、todoNum、rejectNum、avoidedNum 四个计数 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertExtractServiceImpl.java#L336-L339`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertExtractServiceImpl.java#L379-L383` |
| 5 | 无条件（统计完成后执行） | 调用 requireExtract(extractId,shId) 执行 expertExtractMapper.selectByPrimaryKeyWithTenant(extractId,shId) 按租户回查抽签事项，为 null 或 deleted=true 时抛 447「抽签事项不存在」 | xhy_expert_extract | 取得事项配置；不存在则返回 447 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertExtractServiceImpl.java#L341`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertExtractServiceImpl.java#L218-L220` |
| 6 | 无条件（前置校验通过后执行） | 组装 HashMap：total 取 PageInfo.of(list) 总数、list、passExpertNum、todoNum、rejectNum、avoidedNum、toDraw=selectNum-passExpertNum-todoNum、expertExtract 后返回 | 响应体 total/list/各计数/expertExtract | HTTP 200、业务码 0，返回抽签详情聚合数据 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertExtractServiceImpl.java#L342-L351` |

### 5.3 边界条件与异常分支

- 缺少必填请求参数 extractId → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- status/extractId/page/size 传入非整数值等参数类型转换失败 → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @RequestShId 无法解析登录租户 shId（上下文注入缺失） → 返回 HTTP 200、业务码 426（NoAuthorityException）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- extractId 对应抽签事项不存在、已删除或不属于当前租户 → 返回 HTTP 200、业务码 447，提示「抽签事项不存在」（在列表与计数查询之后抛出）（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertExtractServiceImpl.java#L219-L220`）

### 5.4 静态不可判定 / 待核实项

- resultList 为带 if 动态条件与多表关联的 XML SQL，具体联表方式与 keyword 匹配范围仅能按 xmlEvidence 行段确认。
- toDraw 由 selectNum-passExpertNum-todoNum 计算，selectNum 偏小时可能为负，接口未做下限保护。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_expert_tag` | 无条件 | `expertExtractResultMapper.resultList(shId,status,extractId,keyword)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertExtractServiceImpl.java#L333` / XML `xhy-biz/xhy-biz-expert/src/main/resources/com/shy/db/dao/XhyExpertExtractResultMapper.xml#L29-70` |
| `read` (SELECT) | `xhy_classification` | 无条件 | `expertExtractResultMapper.resultList(shId,status,extractId,keyword)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertExtractServiceImpl.java#L333` / XML `xhy-biz/xhy-biz-expert/src/main/resources/com/shy/db/dao/XhyExpertExtractResultMapper.xml#L29-70` |
| `read` (SELECT) | `xhy_expert_extract_result` | 无条件 | `expertExtractResultMapper.resultList(shId,status,extractId,keyword)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertExtractServiceImpl.java#L333` / XML `xhy-biz/xhy-biz-expert/src/main/resources/com/shy/db/dao/XhyExpertExtractResultMapper.xml#L29-70` |
| `read` (SELECT) | `zp_expert_info` | 无条件 | `expertExtractResultMapper.resultList(shId,status,extractId,keyword)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertExtractServiceImpl.java#L333` / XML `xhy-biz/xhy-biz-expert/src/main/resources/com/shy/db/dao/XhyExpertExtractResultMapper.xml#L29-70` |
| `read` (SELECT) | `xhy_user` | 无条件 | `expertExtractResultMapper.resultList(shId,status,extractId,keyword)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertExtractServiceImpl.java#L333` / XML `xhy-biz/xhy-biz-expert/src/main/resources/com/shy/db/dao/XhyExpertExtractResultMapper.xml#L29-70` |
| `read` (SELECT) | `xhy_expert_extract_result` | 无条件 | `expertExtractResultMapper.selectCountByExample(example)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertExtractServiceImpl.java#L383` |
| `read` (SELECT) | `xhy_expert_extract` | 无条件 | `expertExtractMapper.selectByPrimaryKeyWithTenant(extractId,shId)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertExtractServiceImpl.java#L219` |
| `read` (SELECT) | `xhy_global_config` | 无条件 | `globalConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L58` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(extract == null \|\| Boolean.TRUE.equals(extract.getDeleted()),"抽签事项不存在")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertExtractServiceImpl.java#L220` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminExpertExtractController#resultList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminExpertExtractController.java#L44-L50`
- `[L1 service]` `com.shy.db.service.impl.ExpertExtractServiceImpl#resultList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertExtractServiceImpl.java#L330-L352`
- `[L2 service]` `com.shy.db.service.impl.ExpertExtractServiceImpl#checkListCoverMobile(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertExtractServiceImpl.java#L354-L369`
- `[L2 service]` `com.shy.db.service.impl.ExpertExtractServiceImpl#countByStatus(java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertExtractServiceImpl.java#L379-L384`
- `[L2 service]` `com.shy.db.service.impl.ExpertExtractServiceImpl#requireExtract(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertExtractServiceImpl.java#L215-L222`
- `[L3 service]` `com.shy.db.service.impl.ChamberConfigServiceImpl#checkListCoverMobile(java.lang.Integer,java.lang.Boolean)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L325-L332`
- `[L3 other]` `com.shy.common.util.MobileCoverUtil#coverMobile(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/MobileCoverUtil.java#L21-L23`（条件：`L365 if (record != null && record.getMobile() != null)`）
- `[L4 service]` `com.shy.db.service.impl.ChamberConfigServiceImpl#getGlobalConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L56-L59`
