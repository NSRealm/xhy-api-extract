# `GET /admin/home/statUserData` — 统计用户数据

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `fabbda65b1a4e9a4` |
| 声明路径模板 | `/admin/home/statUserData` |
| 解析后路径 | `/admin/home/statUserData` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminHomeController#statUserData(java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminHomeController.java#L271-L288` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：7） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 80 | `paramInjection` | `param.request-sh-id` | 服务端从登录令牌主体向标注 @RequestShId 的 Integer 形参注入当前租户 shId，彻底忽略前端传入的 shId 参数；默认 required=true，无租户归属（未登录或平台身份 shId<=0/null）直接返回 426 拒绝。 |
| 90 | `other` | `aop.log-info-init` | 在匹配控制器方法执行前将客户端 IP（IpUtil.getClientIp()）写入 SLF4J MDC 的 ip 键，方法结束（含异常）后清空整个线程 MDC；不拦截请求，不修改请求或响应。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 95 | `other` | `mybatis.datasource-rw-routing` | 在 xhy-api、xhy-super-admin、xhy-open-api 调用 com.shy..*.service.* 公有方法时，按 @DataSource 注解与方法名前缀自动将当前线程数据库查询路由到主库（WRITE）或只读从库（READ），调用结束或抛异常时清理 ThreadLocal；读接口若命中从库可能存在主从复制延迟。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

调用方无显式业务参数。

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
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
      "additionalProperties": true,
      "x-observedMapKeys": [
        "monthUserNum",
        "lastUserNum",
        "monthCompanyNum",
        "lastCompanyNum",
        "list",
        "datas"
      ]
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端首页用户数据统计接口，按当前登录租户统计本月与近30天个人用户数、单位数，并返回近30天每日明细。位于 /admin 前缀下需管理端管理员鉴权（Bearer 令牌 + 主体类型校验，开发环境内网可免登直连），shId 由 @RequestShId 注入。数据流为四次计数查询加两次每日明细查询后组装 Map 返回，仅读 xhy_user 及单位统计相关查询，无写库、无 Feign、无事务。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（管理端鉴权通过且 @RequestShId 注入 shId 后执行） | 调用 userMapper.statUserData(shId,startDate,endDate)，区间为本月第一天至当天，统计本月个人用户数 | xhy_user | 返回本月个人用户数 monthUserNum | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L294-L297`, `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyUserMapper.xml#L346-L353` |
| 2 | 无条件（前置校验通过后执行） | 再次调用 userMapper.statUserData(shId,startDate,endDate)，区间为当天前29天至当天，统计近30天个人用户数 | xhy_user | 返回近30天个人用户数 lastUserNum | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L294-L297`, `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyUserMapper.xml#L346-L353` |
| 3 | 无条件（前置校验通过后执行） | 调用 companyService.statCompanyData(shId,startDate,endDate)，区间为本月第一天至当天，统计本月单位数 | monthCompanyNum | 返回本月单位数 monthCompanyNum | `xhy-api/src/main/java/com/shy/admin/controller/AdminHomeController.java#L277`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L158-L161` |
| 4 | 无条件（前置校验通过后执行） | 再次调用 companyService.statCompanyData(shId,startDate,endDate)，区间为当天前29天至当天，统计近30天单位数 | lastCompanyNum | 返回近30天单位数 lastCompanyNum | `xhy-api/src/main/java/com/shy/admin/controller/AdminHomeController.java#L278`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L158-L161` |
| 5 | 无条件（前置校验通过后执行） | 调用 userMapper.statUserDataList(shId,start,end) 查询近30天每日个人用户数，并按 statDate 转成 userMap | xhy_user | 得到每日个人数映射 userMap（日期→数量） | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L235-L246`, `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyUserMapper.xml#L354-L363` |
| 6 | 无条件（个人明细查询成功后执行） | 调用 companyQueryService.statCompanyDataList(shId,start,end) 查询近30天每日单位数，并按 statDate 转成 companyMap | companyMap | 得到每日单位数映射 companyMap（日期→数量） | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L247-L253`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/CompanyQueryService.java#L58` |
| 7 | 无条件（两份明细映射构建完成后执行） | 循环 30 天按日期组装 {统计日期,个人,单位}，命中不到时默认 0，形成 result 列表 | result | 得到固定 30 条每日统计列表 list | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L254-L262` |
| 8 | 无条件（明细列表构建完成后执行） | 将 monthUserNum、lastUserNum、monthCompanyNum、lastCompanyNum、list、datas 放入 Map，经 ResponseUtil.ok 返回 | Map, ResponseUtil | 返回 HTTP 200、业务码 0 的用户统计数据 | `xhy-api/src/main/java/com/shy/admin/controller/AdminHomeController.java#L280-L287` |

### 5.3 边界条件与异常分支

- @RequestShId 上下文注入缺失（未登录或解析抛 NoAuthorityException） → 由 GlobeExceptionHandler 统一包装为 HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- 近30天某个日期无个人或单位统计数据 → 对应日期个人/单位数量按 0 填充，仍返回完整 30 条列表（HTTP 200、业务码 0）（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L242-L262`）

### 5.4 静态不可判定 / 待核实项

- companyService.statCompanyData 与 companyQueryService.statCompanyDataList 的实现及所读表未在 staticFacts/dbOps 中展开，单位数口径无法静态确认。
- 明细区间固定为 startDate 起连续 30 天，超出 30 天的数据不会返回。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.statUserDataList(shId,start,end)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L240` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyUserMapper.xml#L354-363` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.statUserData(shId,startDate,endDate)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L296` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyUserMapper.xml#L346-353` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminHomeController#statUserData(java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminHomeController.java#L271-L288`
- `[L1 service]` `com.shy.db.service.impl.UserServiceImpl#statUserData(java.lang.Integer,java.lang.String,java.lang.String)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L496-L499`
- `[L1 service]` `com.shy.db.service.impl.CompanyServiceImpl#statCompanyData(java.lang.Integer,java.lang.String,java.lang.String)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L158-L161`
- `[L1 service]` `com.shy.db.service.impl.MemberUserServiceImpl#statUserDataList(java.lang.Integer,java.util.Date,java.util.Date)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L235-L263`
- `[L2 service]` `com.shy.db.service.impl.UserQueryServiceImpl#statUserData(java.lang.Integer,java.lang.String,java.lang.String)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L294-L297`
- `[L2 service]` `com.shy.db.service.CompanyQueryService#statCompanyData(java.lang.Integer,java.lang.String,java.lang.String)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/CompanyQueryService.java#L60-L60`
- `[L2 service]` `com.shy.db.service.CompanyQueryService#statCompanyDataList(java.lang.Integer,java.lang.String,java.lang.String)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/CompanyQueryService.java#L58-L58`
