# `POST /minaAdmin/comment/onShow` — onShow

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `3a7dbdfad181dccd` |
| 声明路径模板 | `/minaAdmin/comment/onShow` |
| 解析后路径 | `/minaAdmin/comment/onShow` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.minaAdmin.controller.MinaCommentController#onShow(java.lang.Long,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaCommentController.java#L19-L29` |
| 行为复杂度 | `BRANCHED`（调用闭包方法数：3） |

> Javadoc: 显示评论 @param id      评论id @param onShow  小程序端是否展示

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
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
| `queryOrForm` | `id` | `java.lang.Long` | 是 | - |  |
| `queryOrForm` | `onShow` | `java.lang.Integer` | 是 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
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
    }
  },
  "required": [
    "errmsg",
    "errno"
  ],
  "additionalProperties": false
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端设置评论是否在小程序端展示接口，POST /minaAdmin/comment/onShow；/minaAdmin 需管理员 Bearer 令牌认证（SecurityConfig L86-L95/L92），开发环境内网直连可按 shId 免登。控制器接收必填 id 与 onShow，服务层先按主键读 zp_comment 校验，再 updateByPrimaryKeySelective 更新展示状态；评论 type==1 时按 onShow 是否等于 1 发布 CommentAdviseEvent（REPLY 转弹幕 / DELETE 删弹幕）。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 接收 @RequestParam Long id 与 @RequestParam Integer onShow，调用 commentService.onShow(id, onShow) | commentService.onShow | 进入评论展示状态服务，shId 传 null | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaCommentController.java#L25-L28`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95` |
| 2 | 无条件（前置校验通过后执行） | 按主键读取 zp_comment：commentMapper.selectByPrimaryKey(id) | zp_comment, commentMapper.selectByPrimaryKey | 得到评论实体或 null，供存在性校验 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L226` |
| 3 | 仅在 L227 if (comment == null \|\| (shId != null && !Objects.equals(comment.getShId(),shId))) 时触发 | 评论不存在或租户不匹配时抛出 ValidateException(未找到评论信息！) | zp_comment | 返回 HTTP 200、业务码 447（未找到评论信息！），不再更新 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L227-L228`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84` |
| 4 | 无条件（前置校验通过后执行） | 设置 comment.onShow 与 updateTime 后执行 commentMapper.updateByPrimaryKeySelective(comment) 更新 zp_comment | zp_comment, commentMapper.updateByPrimaryKeySelective | 评论的小程序展示状态与更新时间被更新（selective 仅更新非空列） | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L230-L232` |
| 5 | 仅在 L234 if (onShow == 1) 时触发 | 评论 type==1 且 onShow==1 时设置 adviseTime 并发布 CommentAdviseEvent(..., Operate.REPLY) 转弹幕 | CommentAdviseEvent, applicationContext.publishEvent | 发布评论转弹幕事件，由监听方处理 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L234-L238` |
| 6 | 仅在 L234 else !(onShow == 1) 时触发 | 评论 type==1 且 onShow!=1 时发布 CommentAdviseEvent(..., Operate.DELETE) 删除弹幕 | CommentAdviseEvent, applicationContext.publishEvent | 发布删除弹幕事件，由监听方处理 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L239-L242` |
| 7 | 无条件（前置校验通过后执行） | 控制器返回 ResponseUtil.ok() 标准成功响应 | ResponseUtil.ok | 返回 HTTP 200、业务码 0 的 JSON 响应 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaCommentController.java#L28`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **db_write** `zp_comment`：commentMapper.updateByPrimaryKeySelective(comment) 更新 zp_comment 的 onShow/updateTime 等非空字段（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L232`）
- **event** `CommentAdviseEvent`：comment.type==1 时按 onShow 发布 CommentAdviseEvent：onShow==1 为 Operate.REPLY 转弹幕，否则为 Operate.DELETE 删弹幕（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L237`, `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L241`）

### 5.3 边界条件与异常分支

- 缺少必填请求参数 id 或 onShow → 返回 HTTP 200、业务码 443（缺少必填请求参数）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- id 或 onShow 类型转换失败 → 返回 HTTP 200、业务码 445（参数类型转换失败）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- 评论不存在或 shId 与评论租户不一致 → 返回 HTTP 200、业务码 447（未找到评论信息！）（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L227-L228`）

### 5.4 静态不可判定 / 待核实项

- onShow 除 1 以外的取值语义未在闭包定义，else 分支统一按删除弹幕事件处理。
- CommentAdviseEvent 监听方的下游实现未展开，弹幕侧最终效果无法静态确认。
- updateByPrimaryKeySelective 的 SQL 列映射未在 digest 中给出，仅按源码设置字段推断更新范围。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_comment` | 无条件 | `commentMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L226` |
| `write` (DML) | `zp_comment` | 无条件 | `commentMapper.updateByPrimaryKeySelective(comment)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L232` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L227 if (comment == null \|\| (shId != null && !Objects.equals(comment.getShId(),shId))) | `new ValidateException("未找到评论信息！")` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L228` |

- **事件 / Redis / MQ 交互**：`publishEvent` (`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L237`); `publishEvent` (`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L241`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.minaAdmin.controller.MinaCommentController#onShow(java.lang.Long,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaCommentController.java#L19-L29`
- `[L1 service]` `com.shy.db.service.impl.CommentServiceImpl#onShow(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L219-L222`
- `[L2 service]` `com.shy.db.service.impl.CommentServiceImpl#onShow(java.lang.Long,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L224-L245`
