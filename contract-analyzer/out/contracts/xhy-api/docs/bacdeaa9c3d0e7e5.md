# `POST /admin/homeIcon/boxCategory/create` — 创建收纳盒分类

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `bacdeaa9c3d0e7e5` |
| 声明路径模板 | `/admin/homeIcon/boxCategory/create` |
| 解析后路径 | `/admin/homeIcon/boxCategory/create` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminHomeIconController#createMinaBox(com.shy.db.entity.ZpMinaBoxCategory)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminHomeIconController.java#L135-L140` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：2） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 80 | `bodyRewrite` | `tenant.body-sh-id-rewrite` | 在 com.shy.admin.controller 与 com.shy.minaAdmin.controller 下，对实现 TenantShIdBody 的非空 @RequestBody 对象（未标 @KeepBodyShId），于参数校验前强制调用 setShId(AuthContext.current().requireShId()) 用当前登录租户覆盖请求体中的 shId；调用方传入的 shId 将被忽略，无租户登录态（含平台/超管身份 shId<=0/null）直接返回 426。 改写字段: `shId` |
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
| `body` | `category` | `com.shy.db.entity.ZpMinaBoxCategory` | 是 | - |  |

#### 请求对象展开：`category` (`com.shy.db.entity.ZpMinaBoxCategory`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `id` | `java.lang.Integer` | 是 | NotNull |  |
| `shId` | `java.lang.Integer` | 否 | - |  |
| `categoryName` | `java.lang.String` | 是 | NotBlank | 盒子类别名 |
| `backImg` | `java.lang.String` | 否 | - | 背景图 |
| `createTime` | `java.util.Date` | 否 | - |  |
| `updateTime` | `java.util.Date` | 否 | - |  |
| `deleted` | `java.lang.Boolean` | 否 | - |  |
| `boxes` | `java.util.List<com.shy.db.entity.ZpMinaBox>` | 否 | - |  |
| `boxes[].id` | `java.lang.Integer` | 是 | NotNull |  |
| `boxes[].shId` | `java.lang.Integer` | 否 | - |  |
| `boxes[].iconId` | `java.lang.Integer` | 是 | NotNull |  |
| `boxes[].categoryId` | `java.lang.Integer` | 是 | NotNull |  |
| `boxes[].logo` | `java.lang.String` | 是 | NotBlank |  |
| `boxes[].name` | `java.lang.String` | 是 | NotBlank |  |
| `boxes[].appId` | `java.lang.String` | 是 | NotBlank |  |
| `boxes[].appPath` | `java.lang.String` | 否 | - |  |
| `boxes[].note` | `java.lang.String` | 否 | - |  |
| `boxes[].noteColor` | `java.lang.String` | 否 | - |  |
| `boxes[].online` | `java.lang.Boolean` | 否 | - |  |
| `boxes[].sortOrder` | `java.lang.Short` | 否 | - |  |
| `boxes[].createTime` | `java.util.Date` | 否 | - |  |
| `boxes[].updateTime` | `java.util.Date` | 否 | - |  |
| `boxes[].deleted` | `java.lang.Boolean` | 否 | - |  |
| `boxes[].categoryName` | `java.lang.String` | 否 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端创建收纳盒分类接口（POST /admin/homeIcon/boxCategory/create）。需通过请求签名防重放、Bearer 令牌与 /admin 主体校验；请求体 ZpMinaBoxCategory 经 @Validated(Valid.Create.class) 分组校验，body 中 shId 由 TenantBodyShIdAdvice 覆盖为登录租户。服务层设置 create_time/update_time 后执行 categoryMapper.insertSelective(category) 插入 zp_mina_box_category，随后返回成功；无读库、无事务、无远程调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 接收 POST /admin/homeIcon/boxCategory/create：签名与防重放、Bearer 令牌、/admin 主体校验通过后，绑定 @RequestBody 的 ZpMinaBoxCategory 并按 Valid.Create 分组校验，body 中 shId 被租户身份覆盖。 | category, shId | 得到已分组校验且 shId 为当前登录租户的待创建分类实体 | `xhy-api/src/main/java/com/shy/admin/controller/AdminHomeIconController.java#L135-L140`, `xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L28` |
| 2 | 无条件（前置校验通过后执行） | 调用 createBoxCategory(category)：设置 createTime、updateTime 为当前时间，执行 categoryMapper.insertSelective(category) 向 zp_mina_box_category 插入一条记录。 | zp_mina_box_category | 新增的分类记录落库 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/MinaBoxServiceImpl.java#L118-L123` |
| 3 | 无条件（前置校验通过后执行） | 控制器调用 ResponseUtil.ok() 组装响应，无业务数据体。 | 响应体 | 返回 HTTP 200、业务码 0 | `xhy-api/src/main/java/com/shy/admin/controller/AdminHomeIconController.java#L139`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **db_write** `zp_mina_box_category`：categoryMapper.insertSelective(category) 向 zp_mina_box_category 插入一条分类记录（create_time/update_time 由服务层写入）（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/MinaBoxServiceImpl.java#L122`）

### 5.4 静态不可判定 / 待核实项

- insertSelective 的具体写入列与主键回填策略由 Mapper/XML 决定，切片未展示。
- ZpMinaBoxCategory 是否实现 TenantShIdBody（shId 覆盖是否生效）未在切片展示。
- Valid.Create 分组校验约束由实体注解决定，切片未展示。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `zp_mina_box_category` | 无条件 | `categoryMapper.insertSelective(category)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/MinaBoxServiceImpl.java#L122` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminHomeIconController#createMinaBox(com.shy.db.entity.ZpMinaBoxCategory)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminHomeIconController.java#L135-L140`
- `[L1 service]` `com.shy.db.service.impl.MinaBoxServiceImpl#createBoxCategory(com.shy.db.entity.ZpMinaBoxCategory)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/MinaBoxServiceImpl.java#L118-L123`
