# `GET /admin/skillExam/score/log/detail` — 考评记录详情（修改前/后对比）

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `ebe285fa75dc0fcd` |
| 声明路径模板 | `/admin/skillExam/score/log/detail` |
| 解析后路径 | `/admin/skillExam/score/log/detail` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminSkillExamController#scoreLogDetail(java.lang.Integer,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminSkillExamController.java#L256-L260` |
| 行为复杂度 | `BRANCHED`（调用闭包方法数：5） |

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
| `query` | `id` | `java.lang.Long` | 是 | - |  |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端考评记录详情接口：GET /admin/skillExam/score/log/detail，按必填 id 与 @RequestShId 注入的租户 shId 查询 xhy_skill_exam_score_log 日志行，组装评分日志基础信息，并解析变更前/后 JSON 快照生成变更明细（仅列发生变化项，含首次评分标识）。入口需管理端 Bearer 令牌认证、主体类型校验与请求签名校验；只读、无写库、无跨服务调用，校验失败按 443/445/426/447 返回。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 管理端鉴权、签名拦截通过后 @RequestShId 注入租户 shId；控制器 scoreLogDetail 接收 shId、id 并调用 skillExamService.getScoreLogDetail(shId, id)。 | /admin/skillExam/score/log/detail, skillExamService.getScoreLogDetail | 进入业务层读取考评日志详情；认证/签名失败在进入控制器前被拦截。 | `xhy-api/src/main/java/com/shy/admin/controller/AdminSkillExamController.java#L256-L260`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95` |
| 2 | 无条件（前置校验通过后执行） | 以 id、shId 构造条件，执行 skillExamScoreLogMapper.selectByExampleLimitOne(example) 查询 xhy_skill_exam_score_log，并用 AssertUtils.error 校验日志存在。 | xhy_skill_exam_score_log, skillExamScoreLogMapper.selectByExampleLimitOne | 日志不存在时抛 ValidateException，返回 HTTP 200、业务码 447（考评记录不存在！）。 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2265-L2269` |
| 3 | 无条件（前置校验通过后执行） | 把 id、createTime（格式化为 yyyy-MM-dd HH:mm:ss，空值置 null）、sourceType、operatorName、candidateName、admissionNo、paperTitle、pageName 依次放入有序结果 Map。 | XhySkillExamScoreLog, LinkedHashMap result | 得到评分日志基础信息结果集。 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2271-L2280` |
| 4 | 仅在 beforeSnapshot 非空白时触发（空白或解析失败按无快照处理） | parseScoreSnapshot 调用 JSON.parseObject(beforeSnapshot) 解析变更前快照；解析异常只记 warn 日志并返回 null。 | beforeSnapshot, JSON.parseObject | 得到变更前 JSON 对象，脏数据降级为 null。 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2294-L2303`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2282` |
| 5 | 仅在 afterSnapshot 非空白时触发（空白或解析失败按无快照处理） | parseScoreSnapshot 调用 JSON.parseObject(afterSnapshot) 解析变更后快照；解析异常只记 warn 日志并返回 null。 | afterSnapshot, JSON.parseObject | 得到变更后 JSON 对象，脏数据降级为 null。 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2283`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2294-L2303` |
| 6 | 无条件（前置校验通过后执行） | 写入 hasSnapshot（before 或 after 非 null），并取快照 pageScore 的 double 值写入 pageScoreBefore、pageScoreAfter。 | result.hasSnapshot, result.pageScoreBefore, result.pageScoreAfter | 前端可按是否有快照及页分前后值展示对比。 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2284-L2286` |
| 7 | 仅在 after 快照 fields 非空时触发，否则 changes 为空数组 | buildScoreLogChanges 按 fieldId 比对 before/after 的 answer 与 score（isSameScore 忽略 scale 差异），仅收集变化项，写入 fieldOrder、前后答案与得分及 firstScore。 | buildScoreLogChanges, changes | 得到变更明细列表；无变化项时返回空数组。 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2309-L2354`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2357-L2365` |
| 8 | 无条件（前置校验通过后执行） | 把 changes 放入结果 Map，控制器用 ResponseUtil.ok(result) 返回考评记录详情。 | ResponseUtil.ok, result.changes | 返回 HTTP 200、业务码 0 的 JSON 详情。 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2287-L2288`, `xhy-api/src/main/java/com/shy/admin/controller/AdminSkillExamController.java#L258-L259` |

### 5.3 边界条件与异常分支

- 缺少必填请求参数 id → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- id 类型转换失败（非数字） → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @RequestShId 上下文注入缺失（未携带有效管理端登录态） → 返回 HTTP 200、业务码 426（NoAuthorityException 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- 按 id+shId 未查到考评日志（scoreLog == null） → 返回 HTTP 200、业务码 447，消息「考评记录不存在！」（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2269`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）
- 变更前/后快照为空串或非法 JSON → 不报错，按无快照处理：hasSnapshot=false、页分前后为 null、changes 为空数组，仍返回 HTTP 200、业务码 0（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2294-L2303`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2310-L2313`）
- 变更后快照无 fields 数组或为空 → changes 返回空数组，其余基础字段照常返回（HTTP 200、业务码 0）（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2310-L2313`）

### 5.4 静态不可判定 / 待核实项

- 快照 JSON 结构（pageScore、fields[].fieldId/answer/score）由本接口解析代码推断，写入侧生成逻辑不在本接口闭包内。
- before 快照缺失时 beforeAnswer 记为空串、beforeScore 为 null，历史数据口径依赖数据本身。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_skill_exam_score_log` | 无条件 | `skillExamScoreLogMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2268` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(scoreLog == null,"考评记录不存在！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2269` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminSkillExamController#scoreLogDetail(java.lang.Integer,java.lang.Long)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminSkillExamController.java#L256-L260`
- `[L1 service]` `com.shy.db.service.impl.SkillExamServiceImpl#getScoreLogDetail(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2264-L2289`
- `[L2 service]` `com.shy.db.service.impl.SkillExamServiceImpl#parseScoreSnapshot(java.lang.String)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2291-L2304`
- `[L2 service]` `com.shy.db.service.impl.SkillExamServiceImpl#buildScoreLogChanges(com.alibaba.fastjson.JSONObject,com.alibaba.fastjson.JSONObject)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2306-L2355`
- `[L3 service]` `com.shy.db.service.impl.SkillExamServiceImpl#isSameScore(java.math.BigDecimal,java.math.BigDecimal)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2357-L2365`
