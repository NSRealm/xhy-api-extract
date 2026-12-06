# `POST /admin/memberOffer/vote/delete` — 删除任职投票组

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `3e7d5ab0ecb30f0c` |
| 声明路径模板 | `/admin/memberOffer/vote/delete` |
| 解析后路径 | `/admin/memberOffer/vote/delete` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminMemberOfferController#deleteVote(java.lang.Integer,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberOfferController.java#L440-L445` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：9） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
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
| `queryOrForm` | `voteId` | `java.lang.Long` | 是 | - |  |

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
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（3 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端删除任职投票组：@RequestShId 注入 shId，按 voteId 读 xhy_member_offer_vote 并校验存在/未删除/同协会，再做分会机构收口，随后逻辑删除该投票记录（deleted=true）并调用 OfferVoteSpi.endVoteGroup 结束 xhy_vote_group（只改 end_time）。接口 admin_required，方法带 @Transactional(rollbackFor=Exception.class)；投票记录不存在返回 447，机构越权返回 426。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（请求进入控制器后执行） | AdminMemberOfferController#deleteVote 接收 @RequestShId shId 与 @RequestParam voteId，调用 memberOfferVoteService.delete(shId, voteId) 后返回 ResponseUtil.ok()。 | AdminMemberOfferController#deleteVote | 进入业务层；成功返回业务码 0 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberOfferController.java#L440-L445` |
| 2 | 无条件（进入业务层后执行） | voteId 为 null 记为 null，否则 voteMapper.selectByPrimaryKey(voteId) 读取 xhy_member_offer_vote；AssertUtils.error 校验记录存在且 deleted 不为 true，并校验 record.shId 与当前 shId 一致。 | xhy_member_offer_vote | 校验通过则继续；否则返回业务码 447「投票记录不存在」 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferVoteServiceImpl.java#L214`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferVoteServiceImpl.java#L215-L216` |
| 3 | 无条件（投票记录校验通过后执行） | branchScopeGuard.assertBranch(record.getBranchId()) 做机构收口：总会管理员放行，分会管理员删除非本机构投票记录时抛 NoAuthorityException。 | MemberBranchScopeGuard | 通过则继续；机构越权返回业务码 426 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/util/MemberBranchScopeGuard.java#L74-L86` |
| 4 | 无条件（前置校验通过后执行） | 构造 XhyMemberOfferVote（id=record.getId()、deleted=true、updateTime=new Date()），调用 voteMapper.updateByPrimaryKeySelective(update) 对 xhy_member_offer_vote 做逻辑删除。 | xhy_member_offer_vote | 投票记录标识删除，投票列表不再展示 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferVoteServiceImpl.java#L223` |
| 5 | 无条件（投票记录逻辑删除后执行） | offerVoteSpi.endVoteGroup(shId, record.getGroupId()) → groupMapper.selectByPrimaryKey(groupId) 读取 xhy_vote_group；分组为空或已删除则直接 return，并校验 group.shId 与当前 shId 一致。 | xhy_vote_group | 分组有效则继续；不存在则跳过结束分组；跨协会返回业务码 447「表决分组不存在」 | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/OfferVoteSpiImpl.java#L128-L133` |
| 6 | 无条件（表决分组存在且归属校验通过后执行） | 构造 XhyVoteGroup（id=groupId、endTime=new Date()、updateTime=new Date()）并调用 groupMapper.updateByPrimaryKeySelective(update) 更新 xhy_vote_group，结束投票。 | xhy_vote_group | 分组 end_time 更新，后续投票被分组时间校验拦截 | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/OfferVoteSpiImpl.java#L139` |
| 7 | 无条件（业务成功后执行） | 控制器返回 ResponseUtil.ok()。 | AdminMemberOfferController#deleteVote | HTTP 200、业务码 0 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberOfferController.java#L444` |

### 5.2 副作用汇总

- **db_write** `xhy_member_offer_vote`：voteMapper.updateByPrimaryKeySelective(update)：按主键逻辑删除投票记录（deleted=true、update_time）（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferVoteServiceImpl.java#L223`）
- **db_write** `xhy_vote_group`：groupMapper.updateByPrimaryKeySelective(update)：结束表决分组，更新 end_time 与 update_time（`xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/OfferVoteSpiImpl.java#L139`）
- **transaction** `MemberOfferVoteServiceImpl#delete`：@Transactional(rollbackFor=Exception.class)：投票记录逻辑删除与表决分组结束同事务（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferVoteServiceImpl.java#L212`）

### 5.3 边界条件与异常分支

- 缺少必填请求参数 voteId → 返回 HTTP 200、业务码 443（缺少必填请求参数）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- voteId 参数类型转换失败或空白串解析失败 → 返回 HTTP 200、业务码 445（参数类型/校验失败）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- 投票记录为 null、已逻辑删除或 shId 与当前协会不一致 → 返回 HTTP 200、业务码 447「投票记录不存在」（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferVoteServiceImpl.java#L215-L216`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）
- 分会管理员删除非本机构投票记录（branchId 为 null 视为总会） → 返回 HTTP 200、业务码 426（NoAuthorityException 机构越权）（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/util/MemberBranchScopeGuard.java#L84`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`）
- 关联表决分组不存在或已被逻辑删除 → endVoteGroup 直接 return，不再更新 xhy_vote_group，接口仍返回 HTTP 200、业务码 0（`xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/OfferVoteSpiImpl.java#L128-L132`）
- 表决分组 shId 与当前协会不一致 → 返回 HTTP 200、业务码 447「表决分组不存在」（`xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/OfferVoteSpiImpl.java#L133`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`）

### 5.4 静态不可判定 / 待核实项

- offerVoteSpi 作为跨模块 SPI 的绑定/远程实现方式未在 digest 中展示，此处按本地服务实现描述。
- endVoteGroup 只更新分组结束时间，已投记录与表决事项的后续影响未在 digest 中展开。
- voteId 为 null 时的实际取值路径（参数解析器）未在 digest 中展开，正常缺参由 binding 分支覆盖。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_member_offer_vote` | 无条件 | `voteMapper.selectByPrimaryKey(voteId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferVoteServiceImpl.java#L214` |
| `write` (DML) | `xhy_member_offer_vote` | 无条件 | `voteMapper.updateByPrimaryKeySelective(update)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferVoteServiceImpl.java#L223` |
| `read` (SELECT) | `xhy_vote_group` | 无条件 | `groupMapper.selectByPrimaryKey(groupId)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/OfferVoteSpiImpl.java#L128` |
| `write` (DML) | `xhy_vote_group` | 无条件 | `groupMapper.updateByPrimaryKeySelective(update)` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/OfferVoteSpiImpl.java#L139` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(record == null \|\| Boolean.TRUE.equals(record.getDeleted()),"投票记录不存在")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferVoteServiceImpl.java#L215` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!Objects.equals(record.getShId(),shId),"投票记录不存在")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferVoteServiceImpl.java#L216` |
| `com.shy.common.exception.NoAuthorityException` | `426` | L83 if (!Objects.equals(adminBranch,targetBranchId)) | `new NoAuthorityException()` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/util/MemberBranchScopeGuard.java#L84` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!Objects.equals(group.getShId(),shId),"表决分组不存在")` | `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/OfferVoteSpiImpl.java#L133` |
| `com.shy.common.exception.BizException` | `-` | L37 if (request == null) | `new BizException("系统异常，未获取到请求")` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L38` |
| `com.shy.common.exception.AuthorityExpiredException` | `-` | L44 if (authentication == null) | `new AuthorityExpiredException()` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L45` |
| `com.shy.common.exception.AuthorityExpiredException` | `-` | L134 if (mustExist && StringUtils.isBlank(token)) | `new AuthorityExpiredException()` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L135` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferVoteServiceImpl.java#L212`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminMemberOfferController#deleteVote(java.lang.Integer,java.lang.Long)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberOfferController.java#L440-L445`
- `[L1 service]` `com.shy.db.service.impl.MemberOfferVoteServiceImpl#delete(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferVoteServiceImpl.java#L211-L225`
- `[L2 component]` `com.shy.db.util.MemberBranchScopeGuard#assertBranch(java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/util/MemberBranchScopeGuard.java#L74-L86`
- `[L2 service]` `com.shy.db.service.impl.OfferVoteSpiImpl#endVoteGroup(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/OfferVoteSpiImpl.java#L126-L140`
- `[L3 component]` `com.shy.db.util.MemberBranchScopeGuard#currentAdminBranch()` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/util/MemberBranchScopeGuard.java#L34-L48`
- `[L4 component]` `com.shy.common.util.TokenUtils#getPrincipal()` → `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L35-L48`
- `[L5 other]` `com.shy.common.util.RequestContextUtil#getRequest()` → `xhy-common/src/main/java/com/shy/common/util/RequestContextUtil.java#L21-L27`
- `[L5 component]` `com.shy.common.util.TokenUtils#getTokenKey(javax.servlet.http.HttpServletRequest,boolean)` → `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L124-L138`
- `[L6 component]` `com.shy.common.util.TokenUtils#resolveBearerToken(javax.servlet.http.HttpServletRequest)` → `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L108-L122`
