# `GET /admin/home/statTodayData` — 今日统计数据

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `fbdfe36c0cc7f560` |
| 声明路径模板 | `/admin/home/statTodayData` |
| 解析后路径 | `/admin/home/statTodayData` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminHomeController#statTodayData(java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminHomeController.java#L230-L253` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：19） |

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
      "properties": {
        "memberNum": {
          "type": [
            "integer",
            "null"
          ],
          "description": "新增会员数量"
        },
        "userNum": {
          "type": [
            "integer",
            "null"
          ],
          "description": "新增用户数量"
        },
        "companyNum": {
          "type": [
            "integer",
            "null"
          ],
          "description": "新增单位数量"
        },
        "activeNum": {
          "type": [
            "integer",
            "null"
          ],
          "description": "活跃数"
        },
        "signUpNum": {
          "type": [
            "integer",
            "null"
          ],
          "description": "报名人数"
        },
        "totalFee": {
          "type": [
            "number",
            "null"
          ],
          "description": "收入"
        },
        "minaPayFee": {
          "type": [
            "number",
            "null"
          ],
          "description": "小程序支付收入"
        },
        "articleInteractiveNum": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer",
          "description": "文章阅读数"
        }
      },
      "x-javaType": "com.shy.common.vo.StatBoardDataVo"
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

*(当前为静态确定性行为骨架；可通过 `prepare_llm_slices.py` + `wf_narrate_behaviors.py` 补充自然语言条件行为说明)*

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_login` | 无条件 | `loginMapper.statLoginData(shId,startDate,endDate)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginServiceImpl.java#L303` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/ZpLoginMapper.xml#L19-23` |
| `read` (SELECT) | `zp_pay_notify` | 无条件 | `payNotifyMapper.statFeeData(shId,startDate,endDate,payType)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1405` / XML `xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/TkPayNotifyMapper.xml#L189-203` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberMapper.statMemberData(shId,startDate,endDate)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberStatServiceImpl.java#L131` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1365-1372` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.statUserData(shId,startDate,endDate)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L296` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyUserMapper.xml#L346-353` |
| `read` (SELECT) | `xhy_sign_up_user` | 无条件 | `signUpUserMapper.statSignUpData(shId,startDate,endDate)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L746` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L1090-1094` |
| `read` (SELECT) | `zp_statistics_report_temporary` | 无条件 | `statisticsReportTemporaryMapper.selectByExample(example)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/StatisticsReportServiceImpl.java#L141` |

- **事件 / Redis / MQ 交互**：`hget` (`xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/StatisticsReportServiceImpl.java#L245`); `opsForHash` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L227`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L229`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L229`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminHomeController#statTodayData(java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminHomeController.java#L230-L253`
- `[L1 service]` `com.shy.db.service.impl.MemberServiceImpl#statMemberData(java.lang.Integer,java.lang.String,java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L575-L578`
- `[L1 service]` `com.shy.db.service.impl.UserServiceImpl#statUserData(java.lang.Integer,java.lang.String,java.lang.String)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L496-L499`
- `[L1 service]` `com.shy.db.service.impl.CompanyServiceImpl#statCompanyData(java.lang.Integer,java.lang.String,java.lang.String)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L158-L161`
- `[L1 service]` `com.shy.db.service.impl.LoginServiceImpl#statLoginData(java.lang.Integer,java.lang.String,java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginServiceImpl.java#L301-L304`
- `[L1 service]` `com.shy.db.service.impl.SignUpUserServiceImpl#statSignUpData(java.lang.Integer,java.lang.String,java.lang.String)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L363-L366`
- `[L1 service]` `com.shy.db.service.impl.PayNotifyServiceImpl#statFeeData(java.lang.Integer,java.lang.String,java.lang.String,java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1403-L1406`
- `[L1 service]` `com.shy.db.service.impl.StatisticsReportServiceImpl#getArticleViewTotal(java.lang.Integer,java.lang.String,java.lang.String)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/StatisticsReportServiceImpl.java#L175-L183`
- `[L2 service]` `com.shy.db.service.impl.MemberStatServiceImpl#statMemberData(java.lang.Integer,java.lang.String,java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberStatServiceImpl.java#L129-L132`
- `[L2 service]` `com.shy.db.service.impl.UserQueryServiceImpl#statUserData(java.lang.Integer,java.lang.String,java.lang.String)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L294-L297`
- `[L2 service]` `com.shy.db.service.CompanyQueryService#statCompanyData(java.lang.Integer,java.lang.String,java.lang.String)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/CompanyQueryService.java#L60-L60`
- `[L2 service]` `com.shy.db.service.impl.SignUpUserBasicServiceImpl#statSignUpData(java.lang.Integer,java.lang.String,java.lang.String)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L744-L747`
- `[L2 service]` `com.shy.db.service.impl.StatisticsReportServiceImpl#sumArticleView(java.lang.Integer,java.lang.String,java.lang.String)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/StatisticsReportServiceImpl.java#L219-L228`
- `[L2 service]` `com.shy.db.service.impl.StatisticsReportServiceImpl#isCoverToday(java.lang.String)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/StatisticsReportServiceImpl.java#L234-L239`
- `[L2 service]` `com.shy.db.service.impl.StatisticsReportServiceImpl#currentArticleView(java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/StatisticsReportServiceImpl.java#L241-L248`（条件：`L179 if (isCoverToday(endDate))`）
- `[L3 service]` `com.shy.db.service.impl.StatisticsReportServiceImpl#selectArticleViewByTime(java.lang.Integer,java.lang.String,java.lang.String)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/StatisticsReportServiceImpl.java#L211-L217`
- `[L3 service]` `com.shy.db.service.impl.StatisticsReportServiceImpl#countOf(com.shy.db.entity.ZpStatisticsReportTemporary)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/StatisticsReportServiceImpl.java#L230-L232`
- `[L3 other]` `com.shy.common.util.RedisUtil#hget(java.lang.String,java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L218-L231`（条件：`L179 if (isCoverToday(endDate))`）
- `[L4 service]` `com.shy.db.service.impl.StatisticsReportServiceImpl#getDataByTime(java.lang.Integer,cn.hutool.core.date.DateTime,cn.hutool.core.date.DateTime,java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/StatisticsReportServiceImpl.java#L138-L142`
