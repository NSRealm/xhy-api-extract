# `GET /server/election/project/voterDetail` — voterDetail

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `ffddb064eefaf886` |
| 声明路径模板 | `/server/election/project/voterDetail` |
| 解析后路径 | `/server/election/project/voterDetail` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.server.ProjectElectionServer#voterDetail(java.lang.Integer,java.lang.Long,java.lang.Long)` |
| 声明返回类型 | `com.shy.common.dto.ProjectElectionVoterDetailDto` |
| 源码位置 | `xhy-api/src/main/java/com/shy/server/ProjectElectionServer.java#L57-L61` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：9） |
| 内部 Feign 调用方 | `ProjectElectionClient.voterDetail(java.lang.Integer,java.lang.Long,java.lang.Long)` |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 1 | `authentication` | `auth.ignore-path` | 命中白名单的请求不进入 Spring Security 过滤链，不需要 Authorization，也不做管理端主体类型校验；即使带了令牌也不会被解析到 SecurityContext。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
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
| `query` | `shId` | `java.lang.Integer` | 是 | - |  |
| `query` | `electionId` | `java.lang.Long` | 是 | - |  |
| `query` | `userId` | `java.lang.Long` | 是 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `-` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（2 处） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "object",
  "properties": {
    "userId": {
      "type": [
        "string",
        "null"
      ],
      "x-javaType": "java.lang.Long",
      "x-jacksonRule": "CustomLongSerializer"
    },
    "answers": {
      "type": "array",
      "items": {
        "type": "object",
        "properties": {
          "subjectId": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer"
          },
          "optionId": {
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
            "description": "待评对象名称（选票明细展示用，取 xhy_election_subject.subject_name）"
          },
          "optionName": {
            "type": [
              "string",
              "null"
            ],
            "description": "选票分类名称（选票明细展示用，取 xhy_election_options.name）"
          }
        },
        "x-javaType": "com.shy.common.dto.ProjectElectionAnswerDto"
      }
    },
    "submitTime": {
      "type": [
        "string",
        "null"
      ],
      "format": "date-time",
      "x-pattern": "yyyy-MM-dd HH:mm:ss"
    },
    "handSignUrl": {
      "type": [
        "string",
        "null"
      ]
    }
  },
  "x-javaType": "com.shy.common.dto.ProjectElectionVoterDetailDto"
}
```

## 5. 接口行为说明

*(当前为静态确定性行为骨架；可通过 `prepare_llm_slices.py` + `wf_narrate_behaviors.py` 补充自然语言条件行为说明)*

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_election` | 无条件 | `electionMapper.selectByPrimaryKey(electionId)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L1002` |
| `read` (SELECT) | `xhy_election_user` | 无条件 | `electionUserMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L161` |
| `read` (SELECT) | `xhy_election_commit_record` | 无条件 | `electionCommitRecordMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L175` |
| `read` (SELECT) | `xhy_election_subject` | L911 else !(record == null) | `electionSubjectMapper.selectByExample(example)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L228` |
| `read` (SELECT) | `xhy_election_options` | L911 else !(record == null) | `electionOptionsMapper.selectByExample(example)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L216` |
| `read` (SELECT) | `xhy_election_answer` | L911 else !(record == null) | `electionAnswerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L642` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(findByUserId(shId,electionId,userId) == null,"投票人不存在")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L907` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(election == null \|\| !Objects.equals(election.getShId(),shId) \|\| Boolean.TRUE.equals(election.getDeleted()) \|\| !Objects.equals(election.getSour...` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L1003` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.server.ProjectElectionServer#voterDetail(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-api/src/main/java/com/shy/server/ProjectElectionServer.java#L57-L61`
- `[L1 service]` `com.shy.db.service.impl.ElectionServiceImpl#getProjectElectionVoterDetail(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L904-L933`
- `[L2 service]` `com.shy.db.service.impl.ElectionServiceImpl#getProjectElection(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L1001-L1008`
- `[L2 service]` `com.shy.db.service.impl.ElectionServiceImpl#findByUserId(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L157-L162`
- `[L2 service]` `com.shy.db.service.impl.ElectionServiceImpl#findRecordByUserId(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L171-L176`
- `[L2 service]` `com.shy.db.service.impl.ElectionServiceImpl#findSubjects(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L225-L229`（条件：`L911 else !(record == null)`）
- `[L2 service]` `com.shy.db.service.impl.ElectionServiceImpl#findOptions(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L212-L217`（条件：`L911 else !(record == null)`）
- `[L2 service]` `com.shy.db.service.impl.ElectionServiceImpl#findByRecordId(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L638-L643`（条件：`L911 else !(record == null)`）
- `[L2 service]` `com.shy.db.service.impl.ElectionServiceImpl#toProjectElectionAnswerDto(com.shy.db.entity.XhyElectionAnswer)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L1036-L1041`（条件：`L911 else !(record == null)`）
