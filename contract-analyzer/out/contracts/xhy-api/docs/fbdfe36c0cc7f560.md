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
| 行为复杂度 | `COMPLEX`（调用闭包方法数：20） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端首页今日数据看板接口，按当前登录租户汇总当天会员、用户、单位、活跃、报名、缴费与文章阅读量。位于 /admin 前缀下需管理端管理员鉴权（Bearer 令牌 + 主体类型校验，开发环境内网可免登直连），shId 由 @RequestShId 注入。数据流为多次只读统计查询后组装 StatBoardDataVo 返回，覆盖今天时叠加 Redis 当天文章阅读累计，无写库、无 Feign、无事务。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（管理端鉴权通过且 @RequestShId 注入 shId 后执行） | 初始化 StatBoardDataVo，并取 statDate = 当天 yyyy-MM-dd 作为所有统计的起止日期 | StatBoardDataVo | 得到统计日期 statDate | `xhy-api/src/main/java/com/shy/admin/controller/AdminHomeController.java#L233-L234` |
| 2 | 无条件（前置初始化完成后执行） | 调用 memberMapper.statMemberData(shId,startDate,endDate) 统计今日会员数 | xhy_member | 返回今日会员数 memberNum | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberStatServiceImpl.java#L129-L132`, `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1365-L1372` |
| 3 | 无条件（前置初始化完成后执行） | 调用 userMapper.statUserData(shId,startDate,endDate) 统计今日用户数 | xhy_user | 返回今日用户数 userNum | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L294-L297`, `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyUserMapper.xml#L346-L353` |
| 4 | 无条件（前置初始化完成后执行） | 调用 companyService.statCompanyData(shId,statDate,statDate) 统计今日单位数 | companyNum | 返回今日单位数 companyNum | `xhy-api/src/main/java/com/shy/admin/controller/AdminHomeController.java#L237`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L158-L161` |
| 5 | 无条件（前置初始化完成后执行） | 调用 loginMapper.statLoginData(shId,startDate,endDate) 统计今日活跃登录数 | zp_login | 返回今日活跃数 activeNum | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginServiceImpl.java#L301-L304`, `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/ZpLoginMapper.xml#L19-L23` |
| 6 | 无条件（前置初始化完成后执行） | 调用 signUpUserMapper.statSignUpData(shId,startDate,endDate) 统计今日报名数 | xhy_sign_up_user | 返回今日报名数 signUpNum | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L744-L747`, `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L1090-L1094` |
| 7 | 无条件（前置初始化完成后执行） | 调用 payNotifyMapper.statFeeData(shId,startDate,endDate,payType) 两次：payType=null 取今日总费用，MINA_PAY 取小程序支付费用 | zp_pay_notify | 返回总费用 totalFee 与小程序支付费用 minaPayFee | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1403-L1406`, `xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/TkPayNotifyMapper.xml#L189-L203` |
| 8 | 无条件（前置初始化完成后执行） | 调用 statisticsReportTemporaryMapper.selectByExample(example) 按 shId、createTime 区间与 ARTICLE_VIEW 类型查询临时报表并累加 count | zp_statistics_report_temporary | 返回表中区间文章阅读合计（多行按 SUM(count) 累加） | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/StatisticsReportServiceImpl.java#L138-L142`, `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/StatisticsReportServiceImpl.java#L219-L228` |
| 9 | 仅在 L179 if (isCoverToday(endDate)) 成立时触发 | 调用 redisUtil.hget(Constants.STATISTICS_REPORT + shId, ARTICLE_VIEW type) 读取尚未落库的当天文章阅读累计并叠加到 total | RedisUtil.hget | total 叠加当天 Redis 累计；取到的值非 Number 时按 0 处理 | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/StatisticsReportServiceImpl.java#L241-L248`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L225-L231` |
| 10 | 无条件（全部统计完成后执行） | 把 memberNum、userNum、companyNum、activeNum、totalFee、minaPayFee、signUpNum、articleInteractiveNum 设入 StatBoardDataVo 并经 ResponseUtil.ok 返回 | StatBoardDataVo | 返回 HTTP 200、业务码 0 的看板数据 | `xhy-api/src/main/java/com/shy/admin/controller/AdminHomeController.java#L244-L252` |

### 5.2 副作用汇总

- **redis** `Constants.STATISTICS_REPORT + shId（Hash，field 为 ARTICLE_VIEW 类型值）`：仅在区间覆盖今天时通过 redisUtil.hget 只读获取当天尚未落库的文章阅读累计（`xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/StatisticsReportServiceImpl.java#L244-L247`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L225-L231`）

### 5.3 边界条件与异常分支

- @RequestShId 上下文注入缺失（未登录或解析抛 NoAuthorityException） → 由 GlobeExceptionHandler 统一包装为 HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- 区间覆盖今天但 Redis Hash 中 ARTICLE_VIEW 字段不存在或值非 Number → currentArticleView 按 0L 处理，接口仍返回 HTTP 200、业务码 0（`xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/StatisticsReportServiceImpl.java#L244-L247`）

### 5.4 静态不可判定 / 待核实项

- companyService.statCompanyData 读取的单位统计表未出现在 tablesRead/dbOps 中，单位数口径无法静态确认。
- zp_pay_notify 的 statFeeData SQL 含动态 if 标签，费用统计口径随 payType 变化，摘要未展开完整 SQL。
- 文章阅读临时报表的 type 取值来自 StatisticsReportTypeEnum.ARTICLE_VIEW，枚举值未在摘要中给出。
- 临时报表按 createTime 当日区间查询，跨天数据依赖 StatTask 次日 04:00 落库，落库时点未静态展开。

### 5.5 静态确定性行为证据表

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
