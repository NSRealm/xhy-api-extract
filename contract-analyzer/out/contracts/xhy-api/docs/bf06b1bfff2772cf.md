# `GET /mina/wx/forum/reply/list` — 获取主题帖回帖列表

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `bf06b1bfff2772cf` |
| 声明路径模板 | `/${minaCp.name}/wx/forum/reply/list` |
| 解析后路径 | `/mina/wx/forum/reply/list` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxForumReplyPostController#getRepliesByTopicId(java.lang.Long,java.lang.Integer,java.lang.Long,int,int)` |
| 声明返回类型 | `com.shy.common.entity.ApiResult<com.github.pagehelper.PageInfo<com.shy.db.dto.XhyForumReplyPostDto>>` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxForumReplyPostController.java#L42-L63` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：3） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

> Javadoc: 获取主题帖下的回帖列表 @param topicId  主题帖ID @param shId  协会ID @return 回帖列表

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.request-user` | 服务端从登录会话自动向标注 @RequestUser 的 Long 形参注入当前用户 userId（调用方无需也不能通过请求参数伪造）；value=true 时要求已登录且已绑定用户，value=false 时游客默认注入 0L。 |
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
| `query` | `topicId` | `java.lang.Long` | 是 | - |  |
| `query` | `shId` | `java.lang.Integer` | 是 | - |  |
| `query` | `pageNum` | `int` | 否 | `1` |  |
| `query` | `pageSize` | `int` | 否 | `10` |  |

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
        "list": {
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
                "x-jacksonRule": "CustomLongSerializer",
                "description": "回帖ID"
              },
              "shId": {
                "type": [
                  "integer",
                  "null"
                ],
                "description": "协会ID"
              },
              "content": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "回帖内容"
              },
              "picture": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "回帖图片"
              },
              "topicId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer",
                "description": "所属主题帖ID"
              },
              "parentId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer",
                "description": "父回帖ID，如果是直接回复主题帖则为null"
              },
              "userId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer",
                "description": "发帖用户ID"
              },
              "likeCount": {
                "type": [
                  "integer",
                  "null"
                ],
                "description": "点赞次数"
              },
              "createTime": {
                "type": [
                  "string",
                  "null"
                ],
                "format": "date-time",
                "x-pattern": "yyyy-MM-dd HH:mm:ss",
                "description": "创建时间"
              },
              "updateTime": {
                "type": [
                  "string",
                  "null"
                ],
                "format": "date-time",
                "x-pattern": "yyyy-MM-dd HH:mm:ss",
                "description": "更新时间"
              },
              "deleted": {
                "type": [
                  "boolean",
                  "null"
                ],
                "description": "是否删除：false-未删除，true-已删除"
              },
              "isTop": {
                "type": [
                  "boolean",
                  "null"
                ],
                "description": "是否置顶：false-未置顶，true-已置顶"
              },
              "isLike": {
                "type": [
                  "boolean",
                  "null"
                ],
                "description": "当前用户 是否已点赞"
              },
              "sourceContent": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "当前回复的来源的内容"
              },
              "userNickName": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "用户昵称"
              },
              "userAvatar": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "用户头像"
              },
              "sourceUserNickName": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "用户昵称"
              }
            },
            "x-javaType": "com.shy.db.dto.XhyForumReplyPostDto"
          }
        },
        "total": {
          "type": "integer",
          "x-javaType": "J"
        },
        "endRow": {
          "type": "string",
          "x-javaType": "J",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "hasNextPage": {
          "type": "boolean"
        },
        "hasPreviousPage": {
          "type": "boolean"
        },
        "isFirstPage": {
          "type": "boolean"
        },
        "isLastPage": {
          "type": "boolean"
        },
        "navigateFirstPage": {
          "type": "integer"
        },
        "navigateLastPage": {
          "type": "integer"
        },
        "navigatePages": {
          "type": "integer"
        },
        "navigatepageNums": {
          "type": "array",
          "items": {
            "type": "integer"
          }
        },
        "nextPage": {
          "type": "integer"
        },
        "pageNum": {
          "type": "integer"
        },
        "pageSize": {
          "type": "integer"
        },
        "pages": {
          "type": "integer"
        },
        "prePage": {
          "type": "integer"
        },
        "size": {
          "type": "integer"
        },
        "startRow": {
          "type": "string",
          "x-javaType": "J",
          "x-jacksonRule": "CustomLongSerializer"
        }
      }
    }
  },
  "x-javaType": "com.shy.common.entity.ApiResult<com.github.pagehelper.PageInfo<com.shy.db.dto.XhyForumReplyPostDto>>"
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：小程序端主题帖回帖列表接口（GET /mina/wx/forum/reply/list），mina_bearer_or_legacy 鉴权并叠加请求签名校验；topicId、shId 必填，userId 由 @RequestUser(value=false) 可选注入，pageNum/pageSize 默认 1/10。服务层先校验主题帖归属当前租户，再 PageHelper 分页查询回帖（联查 xhy_forum_reply_post、xhy_user、xhy_forum_like），随后无条件将 xhy_forum_topic_post 浏览量 +1。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（请求进入后执行） | 解析 @RequestParam topicId(Long)、shId(Integer)、@RequestUser(value=false) userId、defaultValue="1" 的 pageNum 与 "10" 的 pageSize | topicId, shId, pageNum, pageSize | 缺 topicId/shId 返回 HTTP 200、业务码 443；类型错误返回 445 | `xhy-api/src/main/java/com/shy/wx/controller/WxForumReplyPostController.java#L42-L63` |
| 2 | 无条件（参数解析完成后执行） | 调用 requireTopic(topicId, shId)：shId 为空走 xhyForumTopicPostMapper.selectByPrimaryKey(topicId)，否则 selectByPrimaryKeyWithTenant(topicId, shId)，判空与 deleted 标志 | xhy_forum_topic_post | 主题帖不存在或已删除时抛 BizException("主题帖不存在")，返回 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L96`, `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L97` |
| 3 | 无条件（前置校验通过后执行） | PageHelper.startPage(pageNum, pageSize) 设置分页后调用 xhyForumReplyPostMapper.selectReplyPostsWithLike(shId, topicId, userId) 执行 XML 动态 SQL | xhy_forum_reply_post, xhy_user, xhy_forum_like | 返回当前页回帖列表（含登录用户点赞状态，动态 if 由 XML 控制） | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L53-L64`, `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyForumReplyPostMapper.xml#L47-69` |
| 4 | 无条件（查询完成后执行） | 调用 xhyForumTopicPostMapper.incrementViewCount(topicId) 将 xhy_forum_topic_post 的浏览量自增 | xhy_forum_topic_post | 主题帖浏览量 +1（即使本页回帖为空也执行） | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L62`, `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyForumTopicPostMapper.xml#L61-66` |
| 5 | 无条件（浏览计数更新后执行） | 将查询列表包装为 PageInfo<XhyForumReplyPostDto>，控制器再以 ApiResult.ok(...) 返回 | HTTP 响应体 | HTTP 200、业务码 0，data 为 PageInfo 分页对象 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L53-L64`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **db_write** `xhy_forum_topic_post`：xhyForumTopicPostMapper.incrementViewCount(topicId) 使主题帖浏览量自增（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L62`, `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyForumTopicPostMapper.xml#L61-66`）
- **other** `ForumReplyPostServiceImpl.getRepliesByTopicId`：@DataSource(DataSourceType.WRITE) 强制读写路由到主库，查询与浏览量自增均走主库（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L53`）

### 5.3 边界条件与异常分支

- topicId 对应主题帖不存在或已删除 → 返回 HTTP 200、业务码 447，抛 BizException("主题帖不存在")（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L99`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）
- 缺少必填 query 参数 topicId 或 shId → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException → GlobeExceptionHandler）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- topicId/shId/pageNum/pageSize 参数类型转换失败 → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException → GlobeExceptionHandler）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- pageNum/pageSize 传入 0 或负数 → 控制器与 service 无显式校验，直接交给 PageHelper，最终分页行为不确定（`xhy-api/src/main/java/com/shy/wx/controller/WxForumReplyPostController.java#L42-L63`）

### 5.4 静态不可判定 / 待核实项

- PageHelper 分页的 count 查询在 @DataSource(WRITE) 下的执行细节未展开
- selectReplyPostsWithLike 动态 if（userId 为空时的点赞状态拼接）未展开
- 是否过滤软删除回帖由 XML 条件决定，切片未展示
- incrementViewCount 无防刷/去重逻辑（切片未见相关判断），真实调用频次影响不确定

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_forum_reply_post` | 无条件 | `xhyForumReplyPostMapper.selectReplyPostsWithLike(shId,topicId,userId)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L60` / XML `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyForumReplyPostMapper.xml#L47-69` |
| `read` (SELECT) | `xhy_user` | 无条件 | `xhyForumReplyPostMapper.selectReplyPostsWithLike(shId,topicId,userId)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L60` / XML `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyForumReplyPostMapper.xml#L47-69` |
| `read` (SELECT) | `xhy_forum_like` | 无条件 | `xhyForumReplyPostMapper.selectReplyPostsWithLike(shId,topicId,userId)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L60` / XML `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyForumReplyPostMapper.xml#L47-69` |
| `write` (UPDATE) | `xhy_forum_topic_post` | 无条件 | `xhyForumTopicPostMapper.incrementViewCount(topicId)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L62` / XML `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyForumTopicPostMapper.xml#L61-66` |
| `read` (SELECT) | `xhy_forum_topic_post` | 无条件 | `xhyForumTopicPostMapper.selectByPrimaryKey(topicId)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L96` |
| `read` (SELECT) | `xhy_forum_topic_post` | 无条件 | `xhyForumTopicPostMapper.selectByPrimaryKeyWithTenant(topicId,shId)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L97` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `com.shy.common.exception.BizException` | `-` | L98 if (topicPost == null \|\| Boolean.TRUE.equals(topicPost.getDeleted())) | `new BizException("主题帖不存在")` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L99` |

- **事务/异步/数据源/缓存**：`@DataSource` (`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L53`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxForumReplyPostController#getRepliesByTopicId(java.lang.Long,java.lang.Integer,java.lang.Long,int,int)` → `xhy-api/src/main/java/com/shy/wx/controller/WxForumReplyPostController.java#L42-L63`
- `[L1 service]` `com.shy.db.service.impl.ForumReplyPostServiceImpl#getRepliesByTopicId(java.lang.Long,java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L53-L64`
- `[L2 service]` `com.shy.db.service.impl.ForumReplyPostServiceImpl#requireTopic(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L91-L102`
