# `GET /admin/forum/topic/detail` — 获取主题帖详情

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `ad2ca97fdb3e8a50` |
| 声明路径模板 | `/admin/forum/topic/detail` |
| 解析后路径 | `/admin/forum/topic/detail` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminForumTopicPostController#getTopicPost(java.lang.Long,java.lang.Integer)` |
| 声明返回类型 | `com.shy.common.entity.ApiResult<com.shy.db.entity.XhyForumTopicPost>` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminForumTopicPostController.java#L63-L74` |
| 行为复杂度 | `BRANCHED`（调用闭包方法数：2） |

> Javadoc: 获取主题帖详情 @param id  主题帖ID @return 主题帖详情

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
          "description": "主题帖ID"
        },
        "shId": {
          "type": [
            "integer",
            "null"
          ],
          "description": "协会ID"
        },
        "title": {
          "type": [
            "string",
            "null"
          ],
          "description": "主题帖标题"
        },
        "content": {
          "type": [
            "string",
            "null"
          ],
          "description": "主题帖内容"
        },
        "categoryId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer",
          "description": "所属板块ID"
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
        "viewCount": {
          "type": [
            "integer",
            "null"
          ],
          "description": "浏览次数"
        },
        "likeCount": {
          "type": [
            "integer",
            "null"
          ],
          "description": "点赞次数"
        },
        "commentCount": {
          "type": [
            "integer",
            "null"
          ],
          "description": "评论次数"
        },
        "isTop": {
          "type": [
            "boolean",
            "null"
          ],
          "description": "是否置顶：false-未置顶，true-已置顶"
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
        }
      },
      "x-javaType": "com.shy.db.entity.XhyForumTopicPost"
    }
  },
  "x-javaType": "com.shy.common.entity.ApiResult<com.shy.db.entity.XhyForumTopicPost>"
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端获取主题帖详情接口（GET /admin/forum/topic/detail，AdminForumTopicPostController#getTopicPost）。需管理端 Bearer 令牌与 /admin 主体类型校验，@RequestShId 注入登录租户，开发环境内网直连可免登。按 shId 是否为空分别调用 selectTopicPostById 或 selectTopicPostByIdWithShId 联表读取 xhy_forum_topic_post 与 xhy_user，直接返回结果，无写库、无 Feign。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 仅在 L51 if (shId == null) 成立时触发 | getTopicPostById 调用 xhyForumTopicPostMapper.selectTopicPostById(id) 查询 xhy_forum_topic_post 并关联 xhy_user | xhy_forum_topic_post, xhy_user | 返回主题帖详情（含关联用户信息） | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumTopicPostServiceImpl.java#L52`, `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyForumTopicPostMapper.xml#L86-L92` |
| 2 | shId 非空时执行 | getTopicPostById 调用 xhyForumTopicPostMapper.selectTopicPostByIdWithShId(id,shId) 按租户过滤查询 xhy_forum_topic_post 与 xhy_user | xhy_forum_topic_post, xhy_user | 返回当前租户下的主题帖详情 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumTopicPostServiceImpl.java#L54`, `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyForumTopicPostMapper.xml#L94-L101` |
| 3 | 无条件（查询返回后执行） | 控制器 ApiResult.ok(forumTopicPostService.getTopicPostById(id, shId)) 包装查询结果返回 | AdminForumTopicPostController#getTopicPost | 返回 HTTP 200、业务码 0；记录不存在时 data 为 null（未做 404 判定） | `xhy-api/src/main/java/com/shy/admin/controller/AdminForumTopicPostController.java#L72-L73` |

### 5.3 边界条件与异常分支

- 请求未携带必填查询参数 id → 返回 HTTP 200、业务码 443（缺少必填请求参数）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- id 参数无法转换为 Long（类型转换失败） → 返回 HTTP 200、业务码 445（参数类型转换或校验失败）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @RequestShId 上下文注入缺失（NoAuthorityException） → 返回 HTTP 200、业务码 426（上下文注入缺失）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- id 无匹配记录或记录不属于当前租户 → 返回 HTTP 200、业务码 0，data 为 null（控制器不抛 404，无业务异常）（`xhy-api/src/main/java/com/shy/admin/controller/AdminForumTopicPostController.java#L72-L73`）

### 5.4 静态不可判定 / 待核实项

- selectTopicPostById / selectTopicPostByIdWithShId 的完整 SQL、联表字段与租户过滤由 Mapper XML 决定，digest 未展开。
- 服务层返回 XhyForumTopicPostDto、接口声明返回 XhyForumTopicPost，实际序列化字段结构未静态判定。
- 开发环境内网直连免登与 @RequestShId 的注入来源依赖 InnerAccessAuthFilter / RequestShIdResolver，未展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_forum_topic_post` | L51 if (shId == null) | `xhyForumTopicPostMapper.selectTopicPostById(id)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumTopicPostServiceImpl.java#L52` / XML `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyForumTopicPostMapper.xml#L86-92` |
| `read` (SELECT) | `xhy_user` | L51 if (shId == null) | `xhyForumTopicPostMapper.selectTopicPostById(id)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumTopicPostServiceImpl.java#L52` / XML `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyForumTopicPostMapper.xml#L86-92` |
| `read` (SELECT) | `xhy_forum_topic_post` | 无条件 | `xhyForumTopicPostMapper.selectTopicPostByIdWithShId(id,shId)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumTopicPostServiceImpl.java#L54` / XML `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyForumTopicPostMapper.xml#L94-101` |
| `read` (SELECT) | `xhy_user` | 无条件 | `xhyForumTopicPostMapper.selectTopicPostByIdWithShId(id,shId)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumTopicPostServiceImpl.java#L54` / XML `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyForumTopicPostMapper.xml#L94-101` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminForumTopicPostController#getTopicPost(java.lang.Long,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminForumTopicPostController.java#L63-L74`
- `[L1 service]` `com.shy.db.service.impl.ForumTopicPostServiceImpl#getTopicPostById(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ForumTopicPostServiceImpl.java#L49-L55`
