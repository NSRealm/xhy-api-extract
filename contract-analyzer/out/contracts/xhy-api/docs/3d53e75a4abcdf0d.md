# `GET /server/process/existExpertTeams` — 获取工作组内的评审小组

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `3d53e75a4abcdf0d` |
| 声明路径模板 | `/server/process/existExpertTeams` |
| 解析后路径 | `/server/process/existExpertTeams` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.server.ProcessServer#existExpertTeams(java.lang.Integer,java.lang.Long)` |
| 声明返回类型 | `java.util.List<com.shy.common.dto.ProcessGroupDto>` |
| 源码位置 | `xhy-api/src/main/java/com/shy/server/ProcessServer.java#L115-L119` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：5） |
| 内部 Feign 调用方 | `ProcessClient.existExpertTeams(java.lang.Integer,java.lang.Long)` |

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
| `query` | `expertGroupId` | `java.lang.Long` | 是 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `-` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "array",
  "items": {
    "type": "object",
    "properties": {
      "shId": {
        "type": [
          "integer",
          "null"
        ]
      },
      "groupId": {
        "type": [
          "string",
          "null"
        ],
        "x-javaType": "java.lang.Long",
        "x-jacksonRule": "CustomLongSerializer"
      },
      "expertGroupId": {
        "type": [
          "string",
          "null"
        ],
        "x-javaType": "java.lang.Long",
        "x-jacksonRule": "CustomLongSerializer"
      },
      "groupName": {
        "type": [
          "string",
          "null"
        ]
      },
      "isExpert": {
        "type": [
          "boolean",
          "null"
        ]
      },
      "type": {
        "type": [
          "integer",
          "null"
        ]
      },
      "temporary": {
        "type": "boolean"
      },
      "users": {
        "type": "array",
        "items": {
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
            "groupId": {
              "type": [
                "string",
                "null"
              ],
              "x-javaType": "java.lang.Long",
              "x-jacksonRule": "CustomLongSerializer"
            },
            "isChecker": {
              "type": [
                "boolean",
                "null"
              ]
            },
            "isLeader": {
              "type": [
                "boolean",
                "null"
              ]
            },
            "username": {
              "type": [
                "string",
                "null"
              ]
            },
            "companyName": {
              "type": [
                "string",
                "null"
              ]
            },
            "mobile": {
              "type": [
                "string",
                "null"
              ]
            },
            "groupName": {
              "type": [
                "string",
                "null"
              ]
            },
            "temporary": {
              "type": [
                "boolean",
                "null"
              ]
            }
          },
          "x-javaType": "com.shy.common.dto.ProcessGroupUserDto"
        }
      }
    },
    "x-javaType": "com.shy.common.dto.ProcessGroupDto"
  }
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：公开 GET 接口，按协会 shId 与评审小组 expertGroupId 查询小组内全部评审小组及成员信息。路径位于安全链白名单，完全跳过认证与主体校验；必填参数缺失或类型错误由 GlobeExceptionHandler 统一映射为业务码 443/445。数据流为：先查 xhy_process_group，再按分组 ID 查 xhy_process_group_user，最后批量补全用户信息并组装 ProcessGroupDto 列表返回，全程只读、无写库、无 Feign、无事务。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（进入控制器即执行） | 绑定查询参数 shId、expertGroupId（均为必填 @RequestParam），调用 processTemplateService.existExpertGroups(shId,expertGroupId) | ProcessServer, ProcessTemplateServiceImpl | 进入服务层查询逻辑，返回 List<ProcessGroupDto> | `xhy-api/src/main/java/com/shy/server/ProcessServer.java#L115-L119` |
| 2 | 无条件（参数绑定成功后执行） | 构造 ZPExample 条件（shId、expertGroupId、temporary=false、deleted=0），执行 groupMapper.selectByExample(example) 查询 xhy_process_group | xhy_process_group | 得到满足条件的流程分组列表 groups | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L988-L993` |
| 3 | 仅在 L994 if (CollUtil.isEmpty(groups)) 成立时触发 | 分组列表为空时直接 return null，不再查询成员与用户信息 | ProcessGroupDto | 响应体为 null（而非空数组） | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L994-L996` |
| 4 | 无条件（groups 非空后执行） | 提取 groupIds 后调用 findByGroupIds，执行 groupUserMapper.selectByExample(example) 查询 xhy_process_group_user（shId、deleted=false、groupId IN） | xhy_process_group_user | 得到分组与成员的关联记录 groupUsers | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L997-L998`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L325-L329` |
| 5 | 无条件（成员查询返回后执行） | 对成员 subjectId 去重后调用 userService.getByIds 批量查询用户（内部按批执行 userMapper.selectByExample） | xhy_user | 得到 userId 到 XhyUser 的映射 userMap | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L123-L126`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L63-L67` |
| 6 | 无条件（用户信息查询完成后执行） | 按 groupId 分组组装 ProcessGroupDto 与 ProcessGroupUserDto（userId、isChecker、isLeader、username、companyName、mobile），用户缺失时用默认 XhyUser | ProcessGroupDto, ProcessGroupUserDto | 返回分组及其成员列表 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L999-L1021` |

### 5.3 边界条件与异常分支

- 缺少必填查询参数 shId 或 expertGroupId → 返回 HTTP 200、业务码 443，提示缺少必填请求参数（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- shId 或 expertGroupId 类型转换失败（如传入非数字） → 返回 HTTP 200、业务码 445，提示参数类型转换或校验失败（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）

### 5.4 静态不可判定 / 待核实项

- temporary、deleted 等查询字段的业务含义仅由查询条件推断，无字段定义可证。
- 分组为空时返回 null 而非空列表，调用方需兼容空响应体。
- 用户批量查询的分批大小与告警策略由 BatchExecutor 内部决定，摘要未展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_process_group` | 无条件 | `groupMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L993` |
| `read` (SELECT) | `xhy_process_group_user` | 无条件 | `groupUserMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L329` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.server.ProcessServer#existExpertTeams(java.lang.Integer,java.lang.Long)` → `xhy-api/src/main/java/com/shy/server/ProcessServer.java#L115-L119`
- `[L1 service]` `com.shy.db.service.impl.ProcessTemplateServiceImpl#existExpertGroups(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L988-L1022`
- `[L2 service]` `com.shy.db.service.impl.ProcessTemplateServiceImpl#findByGroupIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L324-L330`
- `[L2 service]` `com.shy.db.service.impl.UserServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L123-L126`
- `[L3 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L57-L69`
