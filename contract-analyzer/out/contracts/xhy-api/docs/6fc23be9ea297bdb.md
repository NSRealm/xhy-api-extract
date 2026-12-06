# `POST /mms/supplyDemand/delete` — 删除供求

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `6fc23be9ea297bdb` |
| 声明路径模板 | `/mms/supplyDemand/delete` |
| 解析后路径 | `/mms/supplyDemand/delete` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.shy.mms.controller.MmsSupplyDemandController#delete(java.lang.Integer,java.lang.Long,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/mms/controller/MmsSupplyDemandController.java#L121-L126` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：21） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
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
| `queryOrForm` | `shId` | `java.lang.Integer` | 是 | - |  |
| `queryOrForm` | `id` | `java.lang.Long` | 是 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `userId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（2 处） |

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

*(当前为静态确定性行为骨架；可通过 `prepare_llm_slices.py` + `wf_narrate_behaviors.py` 补充自然语言条件行为说明)*

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_supply_demand` | 无条件 | `supplyDemandMapper.selectOneByExample(example)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L540` |
| `write` (DML) | `zp_supply_demand` | 无条件 | `supplyDemandMapper.updateByPrimaryKeySelective(zpSupplyDemand)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L350` |
| `read` (SELECT) | `zp_supply_demand` | L344 if (shId != null) | `supplyDemandMapper.selectByPrimaryKeyWithTenant(id,shId)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L167` |
| `write` (DML) | `zp_supply_demand_tag` | 无条件 | `demandTagMapper.updateByExampleSelective(zpSupplyDemandTag,example)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L100` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `xhy_member_user` | 无条件 | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member_offer` | 无条件 | `memberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L37` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131` |
| `read` (SELECT) | `zp_chamber_branch` | 无条件 | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332` |
| `read` (SELECT) | `zp_job` | 无条件 | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848` |

**跨服务 Feign 调用**：

| 目标服务 | 方法与路径 | 匹配状态 | 触发分支 | 调用位置 |
| --- | --- | --- | --- | --- |
| `xhy-info-service` | `POST /info/server/homeSlide/deleteBySupplyDemand` | `MATCHED` | 无条件 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L354` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L541 if (supplyDemand == null) | `new ValidateException("未找到供求详情！")` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L542` |
| `com.shy.common.exception.NoAuthorityException` | `426` | L526 if (user == null \|\| !Objects.equals(shId,user.getShId())) | `new NoAuthorityException()` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L527` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L168 if (supplyDemand == null \|\| Boolean.TRUE.equals(supplyDemand.getDeleted())) | `new ValidateException("未找到供求详情！")` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L169` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L518`), `@Transactional` (`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L336`), `@Transactional` (`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L342`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.mms.controller.MmsSupplyDemandController#delete(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsSupplyDemandController.java#L121-L126`
- `[L1 service]` `com.shy.db.service.impl.SupplyDemandServiceImpl#deleteMySupplyDemand(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L517-L522`
- `[L2 service]` `com.shy.db.service.impl.SupplyDemandServiceImpl#getOwnedSupplyDemand(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L532-L545`
- `[L2 service]` `com.shy.db.service.impl.SupplyDemandServiceImpl#delete(java.lang.Long)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L335-L339`
- `[L3 service]` `com.shy.db.service.impl.SupplyDemandServiceImpl#requireUserInChamber(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L524-L530`
- `[L3 service]` `com.shy.db.service.impl.SupplyDemandServiceImpl#delete(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L341-L356`
- `[L4 service]` `com.shy.db.member.spi.MemberUserSpiImpl#getByIdWithMemberInfo(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L66-L84`
- `[L4 service]` `com.shy.db.service.impl.SupplyDemandServiceImpl#requireSupplyDemand(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L163-L172`（条件：`L344 if (shId != null)`）
- `[L4 service]` `com.shy.db.service.impl.SupplyDemandTagServiceImpl#deleteAllTagById(java.lang.Long)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L94-L101`
- `[L5 service]` `com.shy.db.service.impl.MemberUserQueryServiceImpl#getByIdWithMemberInfo(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L42-L50`
- `[L6 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47`
- `[L6 service]` `com.shy.db.service.impl.MemberUserQueryServiceImpl#setMemberInfos(com.shy.db.entity.XhyUser)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L61-L91`
- `[L7 service]` `com.shy.db.service.impl.MemberUserQueryServiceImpl#getMemberInfoByUserId(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L125-L132`
- `[L7 component]` `com.shy.db.service.support.MemberOfferQuerySupport#getByUserId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L26-L38`
- `[L7 component]` `com.shy.db.service.support.MemberOfferJobNameSupport#fillJobName(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferJobNameSupport.java#L32-L46`
- `[L7 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getNotExpiredMemberId(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L80-L90`（条件：`L77 if (!memberList.isEmpty())`）
- `[L8 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getByUserId(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L127-L132`
- `[L8 service]` `com.shy.db.service.impl.ChamberBranchServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L325-L334`
- `[L8 service]` `com.shy.db.service.impl.MemberJobQueryServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberJobQueryServiceImpl.java#L24-L30`
- `[L8 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#isNotExpired(com.shy.db.entity.XhyMember)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L104-L107`（条件：`L82 if (CollUtil.isNotEmpty(memberInfos))`）
- `[L9 service]` `com.shy.db.service.impl.JobServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L840-L849`
