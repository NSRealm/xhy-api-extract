# `GET /admin/election/detail` — 详情

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `bfd55cabcacc37a0` |
| 声明路径模板 | `/admin/election/detail` |
| 解析后路径 | `/admin/election/detail` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminElectionController#detail(java.lang.Integer,java.lang.Long,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminElectionController.java#L32-L36` |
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
| `query` | `id` | `java.lang.Long` | 是 | - |  |
| `query` | `recordId` | `java.lang.Long` | 否 | - |  |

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
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（2 处） |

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
      "properties": {
        "election": {
          "type": "object",
          "properties": {
            "id": {
              "type": [
                "string",
                "null"
              ],
              "x-javaType": "java.lang.Long",
              "x-jacksonRule": "CustomLongSerializer"
            },
            "shId": {
              "type": [
                "integer",
                "null"
              ]
            },
            "title": {
              "type": [
                "string",
                "null"
              ],
              "description": "选举主题"
            },
            "startTime": {
              "type": [
                "string",
                "null"
              ],
              "format": "date-time",
              "x-pattern": "yyyy-MM-dd HH:mm:ss",
              "description": "开始时间"
            },
            "endTime": {
              "type": [
                "string",
                "null"
              ],
              "format": "date-time",
              "x-pattern": "yyyy-MM-dd HH:mm:ss",
              "description": "结束时间"
            },
            "handSigned": {
              "type": [
                "boolean",
                "null"
              ],
              "description": "是否开启手签"
            },
            "qrCode": {
              "type": [
                "string",
                "null"
              ],
              "description": "选举二维码"
            },
            "deleted": {
              "type": [
                "boolean",
                "null"
              ]
            },
            "createTime": {
              "type": [
                "string",
                "null"
              ],
              "format": "date-time",
              "x-pattern": "yyyy-MM-dd HH:mm:ss"
            },
            "updateTime": {
              "type": [
                "string",
                "null"
              ],
              "format": "date-time",
              "x-pattern": "yyyy-MM-dd HH:mm:ss"
            },
            "isLimitUser": {
              "type": [
                "boolean",
                "null"
              ],
              "description": "是否限制人员参与"
            },
            "sourceBizType": {
              "type": [
                "string",
                "null"
              ]
            },
            "sourceBizId": {
              "type": [
                "string",
                "null"
              ],
              "x-javaType": "java.lang.Long",
              "x-jacksonRule": "CustomLongSerializer"
            }
          },
          "x-javaType": "com.shy.db.entity.XhyElection"
        },
        "electionSubjects": {
          "type": "array",
          "items": {
            "type": "object",
            "properties": {
              "id": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer"
              },
              "shId": {
                "type": [
                  "integer",
                  "null"
                ]
              },
              "electionId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer"
              },
              "subjectName": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "候选对象"
              },
              "subjectDesc": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "候选对象详情描述"
              },
              "deleted": {
                "type": [
                  "boolean",
                  "null"
                ]
              },
              "createTime": {
                "type": [
                  "string",
                  "null"
                ],
                "format": "date-time",
                "x-pattern": "yyyy-MM-dd HH:mm:ss"
              },
              "updateTime": {
                "type": [
                  "string",
                  "null"
                ],
                "format": "date-time",
                "x-pattern": "yyyy-MM-dd HH:mm:ss"
              },
              "answerId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer"
              }
            },
            "x-javaType": "com.shy.db.entity.XhyElectionSubject"
          }
        },
        "electionOptions": {
          "type": "array",
          "items": {
            "type": "object",
            "properties": {
              "id": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer"
              },
              "shId": {
                "type": [
                  "integer",
                  "null"
                ]
              },
              "electionId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer",
                "description": "评选ID"
              },
              "name": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "评选分类"
              },
              "electionNum": {
                "type": [
                  "integer",
                  "null"

... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端选举详情查询接口（GET /admin/election/detail）。需 Bearer 令牌与 /admin 主体类型校验，@RequestShId 注入租户 shId；服务层按租户查询 xhy_election 并校验存在（否则 447），随后读取选项、题目、候选用户，若传入 recordId 还会补查该记录答案并回填题目作答，最终组装 ElectionVo 返回逻辑删除过滤后的详情。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 接收 GET 请求，签名/防重放与令牌校验通过后注入租户 shId，绑定必填参数 id 与可选参数 recordId（均 Long）。 | shId, id, recordId | 取得租户标识、选举 id 及可选记录 id | `xhy-api/src/main/java/com/shy/admin/controller/AdminElectionController.java#L32-L36` |
| 2 | 无条件（前置校验通过后执行） | 调用 getElectionByIdAndShId(electionId,shId)：electionId 或 shId 为空时直接返回 null，否则用 electionMapper.selectByPrimaryKeyWithTenant(electionId,shId) 查询 xhy_election，记录为空或 deleted=true 时返回 null。 | xhy_election | 得到未删除的选举记录或 null | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L178-L189` |
| 3 | 无条件（前置校验通过后执行） | 执行 AssertUtils.error(election == null, "选举不存在！")，选举为空时抛出 ValidateException 终止请求。 | 选举记录 | 选举存在则继续，否则返回业务码 447「选举不存在！」 | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L293` |
| 4 | 无条件（前置校验通过后执行） | findOptions 调用 electionOptionsMapper.selectByExample(example) 查询 xhy_election_options（shId、electionId、deleted=false，按 sort_order asc 排序）。 | xhy_election_options | 得到该选举的选项列表 | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L212-L217` |
| 5 | 无条件（前置校验通过后执行） | findSubjects 调用 electionSubjectMapper.selectByExample(example) 查询 xhy_election_subject（shId、electionId、deleted=false）。 | xhy_election_subject | 得到该选举的题目列表 | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L225-L229` |
| 6 | 无条件（前置校验通过后执行） | findUsers 调用 electionUserMapper.findUsers(shId,electionId) 查询 xhy_election_user，用户 id 列表用于回填 ElectionVo.userIds。 | xhy_election_user | 得到该选举的候选用户集合 | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L231-L233`, `xhy-biz/xhy-biz-election/src/main/resources/com/shy/db/dao/XhyElectionUserMapper.xml#L23-L30` |
| 7 | 仅在 L304 if (recordId != null) 成立时触发 | findByRecordId 由 electionAnswerMapper.selectByExample(example) 查询 xhy_election_answer，构造 subjectId→optionId 映射并回填 subjects.answerId。 | xhy_election_answer | 题目带上该答题记录的选项 id | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L642`, `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L304-L310` |
| 8 | 无条件（前置校验通过后执行） | 组装 ElectionVo（election、electionOptions、electionSubjects、userIds）并返回 ResponseUtil.ok(vo)，HTTP 200、业务码 0。 | 响应体, ElectionVo | 前端收到选举详情数据 | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L313-L318`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.3 边界条件与异常分支

- 缺少必填参数 id → 返回 HTTP 200、业务码 443（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- id/recordId 参数类型转换失败 → 返回 HTTP 200、业务码 445（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @RequestShId 上下文注入缺失或 shId 为空 → 返回 HTTP 200、业务码 426（shId 为空时 getElectionByIdAndShId 返回 null，同样落入 447 选举不存在）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- 选举不存在、不属于当前租户或已被逻辑删除 → 返回 HTTP 200、业务码 447，提示「选举不存在！」（`xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L293`）

### 5.4 静态不可判定 / 待核实项

- electionUserMapper.findUsers 的具体 SQL 仅知按 shId、electionId 查询，是否过滤 deleted 由 XML 实现决定。
- recordId 对应的答案去重合并规则（toMap 冲突取前者）由切片可见，但答案 map 以 subjectId 为键的具体业务语义未完全说明。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_election` | 无条件 | `electionMapper.selectByPrimaryKeyWithTenant(electionId,shId)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L183` |
| `read` (SELECT) | `xhy_election_options` | 无条件 | `electionOptionsMapper.selectByExample(example)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L216` |
| `read` (SELECT) | `xhy_election_subject` | 无条件 | `electionSubjectMapper.selectByExample(example)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L228` |
| `read` (SELECT) | `xhy_election_user` | 无条件 | `electionUserMapper.findUsers(shId,electionId)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L232` / XML `xhy-biz/xhy-biz-election/src/main/resources/com/shy/db/dao/XhyElectionUserMapper.xml#L23-30` |
| `read` (SELECT) | `xhy_election_answer` | L304 if (recordId != null) | `electionAnswerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L642` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(election == null,"选举不存在！")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L293` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(election == null,"选举不存在！")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L298` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminElectionController#detail(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminElectionController.java#L32-L36`
- `[L1 service]` `com.shy.db.service.impl.ElectionServiceImpl#getDetail(java.lang.Long,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L290-L295`
- `[L2 service]` `com.shy.db.service.impl.ElectionServiceImpl#getElectionByIdAndShId(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L178-L189`
- `[L2 service]` `com.shy.db.service.impl.ElectionServiceImpl#buildDetail(com.shy.db.entity.XhyElection,java.lang.Long)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L297-L319`
- `[L3 service]` `com.shy.db.service.impl.ElectionServiceImpl#findOptions(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L212-L217`
- `[L3 service]` `com.shy.db.service.impl.ElectionServiceImpl#findSubjects(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L225-L229`
- `[L3 service]` `com.shy.db.service.impl.ElectionServiceImpl#findUsers(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L231-L233`
- `[L3 service]` `com.shy.db.service.impl.ElectionServiceImpl#findByRecordId(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L638-L643`（条件：`L304 if (recordId != null)`）
