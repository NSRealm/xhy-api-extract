# `GET /admin/forum/reply/top` — 置顶回帖

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `dd30259aa3ecdc8a` |
| 声明路径模板 | `/admin/forum/reply/top` |
| 解析后路径 | `/admin/forum/reply/top` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminForumReplyPostController#topReply(java.lang.Long,com.shy.common.auth.entity.XhyPrincipal,java.lang.Integer)` |
| 声明返回类型 | `com.shy.common.entity.ApiResult<com.shy.db.entity.XhyForumReplyPost>` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminForumReplyPostController.java#L208-L240` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：6） |

> Javadoc: 置顶回帖 @param id  回帖ID @param principal  用户ID @param shId  协会ID @return 置顶结果

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.login-info` | 服务端向标注 @LoginInfo 的 XhyPrincipal 形参注入完整登录主体（含 id、shId、username、mobile、adminBranch、isAdmin、userId、memberId、offerId、companyId、isMember、principalType[1=ADMIN/2=USER/3=LOGIN/5=COMPANY]），调用方无需传参；正常非白名单接口未登录由安全链拦 401。 |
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
| `principal` | `auth.loginInfo` | 是 | `com.shy.common.auth.entity.XhyPrincipal` |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `return` | 200 | `404` | `application/json` | `json` |  |
| `return` | 200 | `-1` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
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
        }
      },
      "x-javaType": "com.shy.db.entity.XhyForumReplyPost"
    }
  },
  "x-javaType": "com.shy.common.entity.ApiResult<com.shy.db.entity.XhyForumReplyPost>"
}
```

## 5. 接口行为说明

*(当前为静态确定性行为骨架；可通过 `prepare_llm_slices.py` + `wf_narrate_behaviors.py` 补充自然语言条件行为说明)*

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_forum_reply_post` | L85 if (shId == null) | `xhyForumReplyPostMapper.selectReplyById(id)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L86` / XML `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyForumReplyPostMapper.xml#L96-107` |
| `read` (SELECT) | `xhy_user` | L85 if (shId == null) | `xhyForumReplyPostMapper.selectReplyById(id)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L86` / XML `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyForumReplyPostMapper.xml#L96-107` |
| `read` (SELECT) | `xhy_forum_reply_post` | 无条件 | `xhyForumReplyPostMapper.selectReplyByIdWithShId(id,shId)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L88` / XML `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyForumReplyPostMapper.xml#L109-122` |
| `read` (SELECT) | `xhy_user` | 无条件 | `xhyForumReplyPostMapper.selectReplyByIdWithShId(id,shId)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L88` / XML `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyForumReplyPostMapper.xml#L109-122` |
| `read` (SELECT) | `xhy_forum_topic_post` | L51 if (shId == null) | `xhyForumTopicPostMapper.selectTopicPostById(id)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumTopicPostServiceImpl.java#L52` / XML `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyForumTopicPostMapper.xml#L86-92` |
| `read` (SELECT) | `xhy_user` | L51 if (shId == null) | `xhyForumTopicPostMapper.selectTopicPostById(id)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumTopicPostServiceImpl.java#L52` / XML `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyForumTopicPostMapper.xml#L86-92` |
| `read` (SELECT) | `xhy_forum_topic_post` | 无条件 | `xhyForumTopicPostMapper.selectTopicPostByIdWithShId(id,shId)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumTopicPostServiceImpl.java#L54` / XML `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyForumTopicPostMapper.xml#L94-101` |
| `read` (SELECT) | `xhy_user` | 无条件 | `xhyForumTopicPostMapper.selectTopicPostByIdWithShId(id,shId)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumTopicPostServiceImpl.java#L54` / XML `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyForumTopicPostMapper.xml#L94-101` |
| `write` (DML) | `xhy_forum_reply_post` | 无条件 | `xhyForumReplyPostMapper.updateByPrimaryKeySelective(replyPost)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L292` |
| `read` (SELECT) | `xhy_forum_reply_post` | 无条件 | `xhyForumReplyPostMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L109` |
| `read` (SELECT) | `xhy_forum_reply_post` | 无条件 | `xhyForumReplyPostMapper.selectByPrimaryKeyWithTenant(id,shId)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L110` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `com.shy.common.exception.BizException` | `-` | L179 if (topicPost == null) | `new BizException("主题帖不存在")` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumTopicPostServiceImpl.java#L180` |
| `com.shy.common.exception.BizException` | `-` | L184 if (!Objects.equals(topicPost.getUserId(),principal.getUserId()) && principal.getIsAdmin() == 0) | `new BizException("无权限操作此主题帖")` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumTopicPostServiceImpl.java#L185` |
| `com.shy.common.exception.BizException` | `-` | L111 if (replyPost == null \|\| Boolean.TRUE.equals(replyPost.getDeleted())) | `new BizException("回帖不存在")` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L112` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminForumReplyPostController#topReply(java.lang.Long,com.shy.common.auth.entity.XhyPrincipal,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminForumReplyPostController.java#L208-L240`
- `[L1 service]` `com.shy.db.service.impl.ForumReplyPostServiceImpl#getReplyById(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L83-L89`
- `[L1 service]` `com.shy.db.service.impl.ForumTopicPostServiceImpl#getTopicPostById(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumTopicPostServiceImpl.java#L49-L55`
- `[L1 service]` `com.shy.db.service.impl.ForumTopicPostServiceImpl#checkDataAuth(com.shy.common.auth.entity.XhyPrincipal,com.shy.db.entity.XhyForumTopicPost)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumTopicPostServiceImpl.java#L177-L187`
- `[L1 service]` `com.shy.db.service.impl.ForumReplyPostServiceImpl#topReply(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L284-L295`
- `[L2 service]` `com.shy.db.service.impl.ForumReplyPostServiceImpl#requireReply(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumReplyPostServiceImpl.java#L104-L115`
