# `GET /mms/declaration/expertGroup/myGroups` — 当前专家在该申报下的工作组

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-declare-service` (`xhy-declare`, 端口 `8093`) |
| 路由 ID | `aebbce3e48a7a407` |
| 声明路径模板 | `/mms/declaration/expertGroup/myGroups` |
| 解析后路径 | `/mms/declaration/expertGroup/myGroups` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.declare.controller.MmsExpertGroupController#myGroups(java.lang.Integer,java.lang.Long,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-declare-service/src/main/java/com/declare/controller/MmsExpertGroupController.java#L73-L77` |
| 行为复杂度 | `BRANCHED`（调用闭包方法数：3） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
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
| `query` | `shId` | `java.lang.Integer` | 是 | - |  |
| `query` | `declareId` | `java.lang.Long` | 是 | - |  |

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
    },
    "data": {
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
          "declareId": {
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
          "deleted": {
            "type": [
              "boolean",
              "null"
            ]
          },
          "users": {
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
                "declareId": {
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
                "userId": {
                  "type": [
                    "string",
                    "null"
                  ],
                  "x-javaType": "java.lang.Long",
                  "x-jacksonRule": "CustomLongSerializer"
                },
                "isLeader": {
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
                "deleted": {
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
                "mobile": {
                  "type": [
                    "string",
                    "null"
                  ]
                },
                "isInDeclareCompany": {
                  "type": [
                    "boolean",
                    "null"
                  ],
                  "description": "项目申报 该专家是否在申报单位中"
                },
                "isInDeclareUser": {
                  "type": [
                    "boolean",
                    "null"
                  ],
                  "description": "项目申报 该专家是否在申报人员中"
                },
                "groupName": {
                  "type": [
                    "string",
                    "null"
                  ],
                  "description": "工作组名称"
                }
              },
              "x-javaType": "com.declare.entity.bo.XhyProjectExpertGroupUserBo"
            }
          },
          "isLeader": {
            "type": [
              "boolean",
              "null"
            ],
            "description": "当前用户在该组是否组长。只用于「我的工作组」接口，不是表字段。"
          }
        },
        "x-javaType": "com.declare.entity.bo.XhyProjectExpertGroupBo"
      }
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：GET /mms/declaration/expertGroup/myGroups（需 Bearer 令牌认证及请求签名校验）用于查询当前专家（@RequestUser userId）在指定协会（shId）与项目申报（declareId）下所属的工作组列表。接口先校验申报存在且归属当前 shId，否则抛出 ValidateException（businessCode 447）；随后通过 baseMapper.getList 动态 SQL 关联查询 xhy_project_expert_group_user、xhy_project_expert_group 与 xhy_project_declaration，按 groupId 升序整理工作组 ID、名称与组长标记后返回。全流程为只读操作，无写库或 Feign 调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 客户端请求 GET /mms/declaration/expertGroup/myGroups | 接收 GET 请求并完成认证、签名与参数注入（shId、declareId 及 @RequestUser userId），调用 expertGroupService.listMyGroups(shId, userId, declareId) | MmsExpertGroupController#myGroups, ExpertGroupServiceImpl#listMyGroups | 进入 ExpertGroupServiceImpl#listMyGroups | `xhy-declare-service/src/main/java/com/declare/controller/MmsExpertGroupController.java#L73-L77` |
| 2 | 进入 listMyGroups 后无条件执行 | 调用 declarationDao.findById(declareId) 查询项目申报记录并校验租户归属 | xhy_project_declaration, ExpertGroupServiceImpl#listMyGroups | 读取 xhy_project_declaration；若 declaration == null 或 !Objects.equals(declaration.getShId(), shId)，则抛出 ValidateException("项目申报不存在或无权限")（HTTP 200，businessCode 447） | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L857-L860` |
| 3 | declaration 非空且 declaration.getShId() 等于 shId | 调用 expertGroupUserDao.getList(shId, null, declareId, userId)，在 DAO 层调用 baseMapper.getList(shId, groupId, declareId, userId) | xhy_project_expert_group_user, xhy_project_expert_group, xhy_project_declaration, XhyProjectExpertGroupUserDaoImpl#getList | 通过包含 <if> 动态标签的 XML 映射查询 xhy_project_expert_group_user、xhy_project_expert_group、xhy_project_declaration，返回 List<XhyProjectExpertGroupUserBo> | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L861`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectExpertGroupUserDaoImpl.java#L89-L92`, `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectExpertGroupUserMapper.xml#L18-L35` |
| 4 | 数据库查询正常返回列表 | 按 groupId 升序排序（null 值置后），将每条记录映射为仅含 id（groupId）、groupName、isLeader（Boolean.TRUE.equals(e.getIsLeader())）的 XhyProjectExpertGroupBo 列表，并通过 ResponseUtil.ok(...) 返回 | ExpertGroupServiceImpl#listMyGroups, ResponseUtil#ok | 返回 HTTP 200、businessCode 0 的 JSON 响应，包含当前专家在该申报下的工作组列表 | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L861-L869`, `xhy-declare-service/src/main/java/com/declare/controller/MmsExpertGroupController.java#L76` |

### 5.2 副作用汇总

- **db_read** `xhy_project_declaration`：通过 declarationDao.findById(declareId) 读取项目申报记录以校验归属；同时通过 baseMapper.getList(shId, null, declareId, userId) 执行动态 SQL 关联读取申报信息。（`xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L857`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectExpertGroupUserDaoImpl.java#L91`, `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectExpertGroupUserMapper.xml#L18-L35`）
- **db_read** `xhy_project_expert_group_user`：当申报存在且属于当前 shId 时，通过 baseMapper.getList(shId, null, declareId, userId) 执行含 <if> 动态条件的 SQL 查询专家工作组成员关系。（`xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectExpertGroupUserDaoImpl.java#L89-L92`, `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectExpertGroupUserMapper.xml#L18-L35`）
- **db_read** `xhy_project_expert_group`：当申报存在且属于当前 shId 时，通过 baseMapper.getList(shId, null, declareId, userId) 执行含 <if> 动态条件的 SQL 关联查询专家工作组名称等信息。（`xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectExpertGroupUserDaoImpl.java#L89-L92`, `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectExpertGroupUserMapper.xml#L18-L35`）

### 5.3 边界条件与异常分支

- 根据 declareId 未查到申报记录，或 declaration.getShId() 与请求 shId 不相等时 → 抛出 ValidateException("项目申报不存在或无权限")，由 GlobeExceptionHandler 返回 HTTP 200、businessCode 447。（`xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L857-L860`）
- 缺少必填参数 shId 或 declareId 时 → 抛出 MissingServletRequestParameterException，返回 HTTP 200、businessCode 443。（`xhy-declare-service/src/main/java/com/declare/controller/MmsExpertGroupController.java#L75`）
- shId 或 declareId 类型转换/参数绑定失败时 → 抛出 MethodArgumentTypeMismatchException，返回 HTTP 200、businessCode 445。（`xhy-declare-service/src/main/java/com/declare/controller/MmsExpertGroupController.java#L75`）
- @RequestUser 上下文用户 ID 注入缺失时 → 抛出 NoAuthorityException，返回 HTTP 200、businessCode 426。（`xhy-declare-service/src/main/java/com/declare/controller/MmsExpertGroupController.java#L75`）
- 专家在该申报下无工作组记录，或某条记录 getGroupId() 为 null 时 → 使用 Comparator.nullsLast 避免排序空指针；无记录时返回空列表，响应 HTTP 200、businessCode 0。（`xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L861-L869`）

### 5.4 静态不可判定 / 待核实项

- declarationDao.findById(declareId) 的具体实现源码未在源码切片中展开，其读取 xhy_project_declaration 的事实来自 staticFacts 启发式分析。
- XhyProjectExpertGroupUserMapper.xml#L18-L35 中包含 <if> 动态 SQL 标签，具体联表条件、排序或逻辑删除过滤条件未在源码切片中提供 XML 文本，静态无法完全判定。
- 认证、签名校验及全局异常处理（GlobeExceptionHandler）与 ResponseUtil.ok 包装细节未在源码切片中展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_project_declaration` | 无条件 | `declarationDao.findById(declareId)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L857` |
| `read` (SELECT) | `xhy_project_expert_group_user` | 无条件 | `baseMapper.getList(shId,groupId,declareId,userId)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectExpertGroupUserDaoImpl.java#L91` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectExpertGroupUserMapper.xml#L18-35` |
| `read` (SELECT) | `xhy_project_expert_group` | 无条件 | `baseMapper.getList(shId,groupId,declareId,userId)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectExpertGroupUserDaoImpl.java#L91` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectExpertGroupUserMapper.xml#L18-35` |
| `read` (SELECT) | `xhy_project_declaration` | 无条件 | `baseMapper.getList(shId,groupId,declareId,userId)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectExpertGroupUserDaoImpl.java#L91` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectExpertGroupUserMapper.xml#L18-35` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L858 if (declaration == null \|\| !Objects.equals(declaration.getShId(),shId)) | `new ValidateException("项目申报不存在或无权限")` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L859` |


**调用链源码切片索引**：

- `[L0 controller]` `com.declare.controller.MmsExpertGroupController#myGroups(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/controller/MmsExpertGroupController.java#L73-L77`
- `[L1 service]` `com.declare.service.impl.ExpertGroupServiceImpl#listMyGroups(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L855-L870`
- `[L2 service]` `com.declare.dao.impl.XhyProjectExpertGroupUserDaoImpl#getList(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectExpertGroupUserDaoImpl.java#L89-L92`
