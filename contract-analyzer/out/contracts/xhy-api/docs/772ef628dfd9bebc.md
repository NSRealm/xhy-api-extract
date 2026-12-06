# `GET /minaAdmin/comment/commentDetail` — commentDetail

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `772ef628dfd9bebc` |
| 声明路径模板 | `/minaAdmin/comment/commentDetail` |
| 解析后路径 | `/minaAdmin/comment/commentDetail` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.minaAdmin.controller.MinaCommentController#commentDetail(java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaCommentController.java#L58-L67` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：15） |

> Javadoc: 根据评论id 查询评论详情 @param id  评论id

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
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

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |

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
          ],
          "description": "shId"
        },
        "subjectId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer",
          "description": "评论的主题id"
        },
        "userId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "title": {
          "type": [
            "string",
            "null"
          ]
        },
        "message": {
          "type": [
            "string",
            "null"
          ]
        },
        "messageImg": {
          "type": [
            "string",
            "null"
          ]
        },
        "type": {
          "type": [
            "integer",
            "null"
          ],
          "description": "评论类型 1 活动 2 新闻 3 相册 4 供求"
        },
        "publishTime": {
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
        "adviseTime": {
          "type": [
            "string",
            "null"
          ],
          "format": "date-time",
          "x-pattern": "yyyy-MM-dd HH:mm:ss",
          "description": "弹幕发送时间"
        },
        "onShow": {
          "type": [
            "integer",
            "null"
          ],
          "description": "小程序端是否展示"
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
        "ownAvatar": {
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
        "companyJob": {
          "type": [
            "string",
            "null"
          ]
        },
        "jobName": {
          "type": [
            "string",
            "null"
          ]
        }
      },
      "x-javaType": "com.shy.db.entity.ZpComment"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端评论详情查询接口，GET /minaAdmin/comment/commentDetail，受 /minaAdmin 管理端 Bearer 鉴权、请求签名与 IP+URI 频控约束。入口 id 必填，服务层先按主键 selectByPrimaryKey 读取 zp_comment，空或已逻辑删除时直接返回 null；否则收集作者 userId，经 memberUserSpi.getByIds 批量装配用户、会员、任职、分支与职务信息（xhy_member_user、xhy_member、xhy_member_offer、zp_chamber_branch、zp_job）后回填展示字段并返回。只读，无写库、无 Feign。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 绑定必填 query 参数 id（Long），调用 commentService.getCommentDetail(id) 进入服务层。 | /minaAdmin/comment/commentDetail | 参数合法后查询评论详情；缺参返回 443、类型错误返回 445。 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaCommentController.java#L63-L67` |
| 2 | 无条件（前置校验通过后执行） | 调用 getById，执行 commentMapper.selectByPrimaryKey(commentId) 按主键从 zp_comment 读取评论。 | zp_comment | 得到 ZpComment 或 null。 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L249` |
| 3 | 仅在 comment 不为空且 deleted 为 false 时触发 | 校验评论是否存在及逻辑删除标记；comment 为空或 deleted 为 true 时直接返回 null，不再装配用户信息。 | zp_comment | 评论可用时继续装配，否则返回 null 给控制器。 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L263-L277` |
| 4 | 仅在 comment 不为空且 deleted 为 false 时触发 | 收集评论作者 userId 组成单元素列表，调用 memberUserSpi.getByIds(userIds) 批量查询用户信息。 | memberUserSpi.getByIds | 得到 userId 到 UserBo 的映射。 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L270-L274` |
| 5 | 仅在 L55 if (!users.isEmpty()) 成立时触发 | 执行 memberUserMapper.getMemberInfoByUserIds(userIds)（XhyMemberUserMapper.xml foreach 批量）与 memberQueryService.getByUserIds 读取 xhy_member_user、xhy_member 会员信息。 | xhy_member_user, xhy_member | 得到按 userId 分组的会员信息。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L138` |
| 6 | 仅在 L55 if (!users.isEmpty()) 成立时触发 | 调用 memberOfferQuerySupport.getByUserIds，经 memberOfferMapper.selectByExample(example) 读取 xhy_member_offer 有效任职（offerStatus=1、deleted=0）。 | xhy_member_offer | 得到用户的有效任职列表。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L51` |
| 7 | 仅在 L55 if (!users.isEmpty()) 成立时触发 | 调用 chamberBranchService.getByIds 与 memberJobQueryService.getByIds，执行 chamberBranchMapper.selectByExample 与 jobMapper.selectByExample 读取 zp_chamber_branch、zp_job 补全分支名与职务名。 | zp_chamber_branch, zp_job | 任职 jobName 补全为“分支名+职务”。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848` |
| 8 | 仅在 comment 不为空且 deleted 为 false 时触发 | setUserInfo 回填 username（为空写“匿名”）及 jobName、ownAvatar、companyJob、companyName，返回评论实体并由控制器 ResponseUtil.ok(comment) 包装。 | /minaAdmin/comment/commentDetail | 返回 HTTP 200、业务码 0，data 为带用户展示字段的评论。 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L279-L286`, `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaCommentController.java#L65-L66` |

### 5.3 边界条件与异常分支

- 评论 id 对应记录不存在，或 deleted 标记为 true → 返回 HTTP 200、业务码 0，data 为 null。（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L263-L277`）
- 请求缺少必填参数 id（MissingServletRequestParameterException） → 返回 HTTP 200、业务码 443。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`）
- id 传入非数字或类型不匹配 → 返回 HTTP 200、业务码 445。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`）
- 评论作者用户记录不存在或用户信息为空 → 返回 HTTP 200、业务码 0，username 兜底为“匿名”。（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L279-L286`）
- 按 userId 未查到任何用户（users.isEmpty()） → 跳过会员/任职/分支/职务补全，返回 HTTP 200、业务码 0，展示字段走兜底值。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L52-L59`）

### 5.4 静态不可判定 / 待核实项

- XhyMemberUserMapper.xml 的 foreach 动态 SQL 涉及 xhy_member_user 与 xhy_member 的联接字段未在 digest 展开。
- 用户查询经 BatchExecutor 分批，批大小常量 CallerStackUtil.DEFAULT_BATCH_SIZE 未展开，分批次数无法静态确定。
- 评论作者主数据由 userMapper.selectByExample 按 id 分批读取，该表未列入 staticFacts.tablesRead，表名无法静态确认。
- 评论 userId 为空时仍会以单元素列表查询用户，数据库对 IN(NULL) 的处理与兜底结果未在 digest 说明。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_comment` | 无条件 | `commentMapper.selectByPrimaryKey(commentId)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L249` |
| `read` (SELECT) | `xhy_member_user` | L55 if (!users.isEmpty()) | `memberUserMapper.getMemberInfoByUserIds(userIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239` |
| `read` (SELECT) | `xhy_member` | L55 if (!users.isEmpty()) | `memberUserMapper.getMemberInfoByUserIds(userIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239` |
| `read` (SELECT) | `xhy_member_offer` | L55 if (!users.isEmpty()) | `memberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L51` |
| `read` (SELECT) | `xhy_member` | L55 if (!users.isEmpty()) | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L138` |
| `read` (SELECT) | `zp_chamber_branch` | L55 if (!users.isEmpty()) | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332` |
| `read` (SELECT) | `zp_job` | L55 if (!users.isEmpty()) | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.minaAdmin.controller.MinaCommentController#commentDetail(java.lang.Long)` → `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaCommentController.java#L58-L67`
- `[L1 service]` `com.shy.db.service.impl.CommentServiceImpl#getCommentDetail(java.lang.Long)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L263-L277`
- `[L2 service]` `com.shy.db.service.impl.CommentServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L247-L250`
- `[L2 service]` `com.shy.db.member.spi.MemberUserSpiImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L50-L64`
- `[L2 service]` `com.shy.db.service.impl.CommentServiceImpl#setUserInfo(com.shy.db.entity.ZpComment,java.util.Map)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L279-L286`
- `[L3 service]` `com.shy.db.service.impl.MemberUserQueryServiceImpl#getByIdsWithMemberInfo(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L52-L59`
- `[L4 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L57-L69`
- `[L4 service]` `com.shy.db.service.impl.MemberUserQueryServiceImpl#setMemberInfos(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L93-L123`（条件：`L55 if (!users.isEmpty())`）
- `[L5 service]` `com.shy.db.service.impl.MemberUserQueryServiceImpl#getMemberInfoByUserIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L134-L141`（条件：`L55 if (!users.isEmpty())`）
- `[L5 component]` `com.shy.db.service.support.MemberOfferQuerySupport#getByUserIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L40-L52`（条件：`L55 if (!users.isEmpty())`）
- `[L5 component]` `com.shy.db.service.support.MemberOfferJobNameSupport#fillJobName(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferJobNameSupport.java#L32-L46`（条件：`L55 if (!users.isEmpty())`）
- `[L6 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getByUserIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L134-L139`（条件：`L55 if (!users.isEmpty())`）
- `[L6 service]` `com.shy.db.service.impl.ChamberBranchServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L325-L334`（条件：`L55 if (!users.isEmpty())`）
- `[L6 service]` `com.shy.db.service.impl.MemberJobQueryServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberJobQueryServiceImpl.java#L24-L30`（条件：`L55 if (!users.isEmpty())`）
- `[L7 service]` `com.shy.db.service.impl.JobServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L840-L849`（条件：`L55 if (!users.isEmpty())`）
