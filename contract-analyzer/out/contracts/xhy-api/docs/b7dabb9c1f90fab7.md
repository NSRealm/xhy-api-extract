# `GET /admin/user/getMemberUserByIds` — 根据id批量获取用户信息

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `b7dabb9c1f90fab7` |
| 声明路径模板 | `/admin/user/getMemberUserByIds` |
| 解析后路径 | `/admin/user/getMemberUserByIds` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminMemberController#getMemberUserByIds(java.lang.Integer,java.util.List)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java#L683-L688` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：3） |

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
| `query` | `userIds` | `java.util.List<java.lang.Long>` | 是 | - |  |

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
          "companyId": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer",
            "description": "单位id"
          },
          "username": {
            "type": [
              "string",
              "null"
            ],
            "description": "用户姓名"
          },
          "nickname": {
            "type": [
              "string",
              "null"
            ],
            "description": "用户昵称"
          },
          "birthday": {
            "type": [
              "string",
              "null"
            ],
            "format": "date",
            "x-pattern": "yyyy-MM-dd",
            "description": "生日"
          },
          "isLunarCalendar": {
            "type": [
              "integer",
              "null"
            ],
            "description": "1-为阴历生日，0-阳历生日，默认是阳历"
          },
          "userRegion": {
            "type": [
              "string",
              "null"
            ],
            "description": "用户所在区域"
          },
          "englishName": {
            "type": [
              "string",
              "null"
            ],
            "description": "英文名"
          },
          "education": {
            "type": [
              "string",
              "null"
            ],
            "description": "学历"
          },
          "firstLetter": {
            "type": [
              "string",
              "null"
            ]
          },
          "mobile": {
            "type": [
              "string",
              "null"
            ],
            "description": "用户手机号码"
          },
          "mobileAreaCode": {
            "type": [
              "string",
              "null"
            ],
            "description": "手机号码区号"
          },
          "mobilePrivate": {
            "type": [
              "integer",
              "null"
            ],
            "description": "手机号是否可见"
          },
          "companyName": {
            "type": [
              "string",
              "null"
            ],
            "description": "单位名称"
          },
          "companyJob": {
            "type": [
              "string",
              "null"
            ],
            "description": "单位职务"
          },
          "gender": {
            "type": [
              "string",
              "null"
            ],
            "description": "性別 0未知 1男 2女"
          },
          "telephone": {
            "type": [
              "string",
              "null"
            ]
          },
          "fax": {
            "type": [
              "string",
              "null"
            ]
          },
          "email": {
            "type": [
              "string",
              "null"
            ]
          },
          "wxNo": {
            "type": [
              "string",
              "null"
            ]
          },
          "qq": {
            "type": [
              "string",
              "null"
            ]
          },
          "nativeCode": {
            "type": [
              "string",
              "null"
            ],
            "description": "籍贯行政编码"
          },
          "politicGroup": {
            "type": [
              "string",
              "null"
            ],
            "description": "政治面貌"
          },
          "ownAvatar": {
            "type": [
              "string",
              "null"
            ],
            "description": "用户个人头像"
          },
          "idPhoto": {
            "type": [
              "string",
              "null"
            ],
            "description": "个人证件照"
          },
          "professional": {
            "type": [
              "string",
              "null"
            ],
            "description": "专业方向"
          },
          "address": {
            "type": [
              "string",
              "null"
            ],
            "description": "具体通讯地址"
          },
          "idCard": {
            "type": [
              "string",
              "null"
            ],
            "description": "身份证号"
          },
          "socialDuty": {
            "type": [
              "string",
              "null"
            ],
            "description": "社会职务"
          },
          "positionalTitles": {
            "type": [
              "string",
              "null"
            ],
            "description": "职称"
          },
          "specialWork": {
            "type": [
              "string",
              "null"
            ],
            "description": "从事专业"
          },
          "authStatus": {
            "type": [
              "boolean",
              "null"
            ],
            "description": "单位员工认证状态 0 待认证 1 已认证"
          },
          "reception": {
            "type": [
              "boolean",
              "null"
            ],
            "description": "是否为服务窗口接待员"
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
       
... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端只读接口 GET /admin/user/getMemberUserByIds 根据 id 批量获取用户信息，要求管理员 Bearer 令牌认证并通过 @RequestShId 注入租户 shId。控制器调用 MemberUserService.getByIds，再经 UserQueryServiceImpl.getByIds 处理：userIds 为空直接返回空 Map，否则按 DEFAULT_BATCH_SIZE 分批以 id in batch、shId=shId 查询 xhy_user 并合并为 id→用户映射，最后 ResponseUtil.ok 输出。无写库、无 Feign、无事务。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 控制器通过 @RequestShId 注入租户 shId 并接收必填 @RequestParam userIds，调用 MemberUserService.getByIds(userIds, shId)，Service 直接转发至 UserQueryServiceImpl.getByIds | userIds, shId | 进入会员用户批量查询逻辑 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java#L683-L688`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L149-L152` |
| 2 | 仅当 CollUtil.isEmpty(userIds) 成立时触发 | UserQueryServiceImpl.getByIds 判断 userIds 为空后直接返回空 HashMap，不执行任何数据库查询 | userIds | 返回空 Map，控制器输出空数组（HTTP 200、业务码 0） | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L71-L83` |
| 3 | userIds 非空时触发 | 按 CallerStackUtil.DEFAULT_BATCH_SIZE 分批构造 ZPExample（id in batch 且 shId=shId），调用 userMapper.selectByExample 分批查询 xhy_user，并按 id 合并为 LinkedHashMap | xhy_user, userMapper.selectByExample | 得到 id→XhyUser 映射，同 id 保留先出现记录 | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L71-L83` |
| 4 | 无条件（查询返回后执行） | 控制器取 userMap.values() 调用 ResponseUtil.ok 包装为标准 JSON 响应 | userMap.values() | 返回 HTTP 200、业务码 0 的用户数组 JSON | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java#L683-L688`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.3 边界条件与异常分支

- 未传必填参数 userIds → 返回 HTTP 200、业务码 443（缺少必填请求参数）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- userIds 无法转换为 List<Long> → 返回 HTTP 200、业务码 445（参数类型转换或校验失败）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @RequestShId 上下文注入缺失 → 返回 HTTP 200、业务码 426（上下文注入缺失）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- userIds 为空列表 → HTTP 200、业务码 0，data 为空数组且不查库（`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L71-L83`）

### 5.4 静态不可判定 / 待核实项

- BatchExecutor 的 DEFAULT_BATCH_SIZE 具体数值未在切片中给出
- shId 为 null 时 ZPExample 的 shId 条件生成与 SQL 行为未静态判定
- xhy_user 查询索引命中与数据权限过滤未在切片中体现

### 5.5 静态确定性行为证据表

- 数据库读写：未在静态调用闭包中检测到直接表操作。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminMemberController#getMemberUserByIds(java.lang.Integer,java.util.List)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java#L683-L688`
- `[L1 service]` `com.shy.db.service.impl.MemberUserServiceImpl#getByIds(java.util.List,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L149-L152`
- `[L2 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getByIds(java.util.List,java.lang.Integer)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L71-L83`
