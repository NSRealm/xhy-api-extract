# `POST /admin/member_guide/update` — 修改会员风采

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `2cacad1aee5a2d14` |
| 声明路径模板 | `/admin/member_guide/update` |
| 解析后路径 | `/admin/member_guide/update` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminMemberGuideController#update(java.lang.Integer,com.shy.db.entity.TkMemberGuide)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberGuideController.java#L106-L119` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：4） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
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

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `modelAttribute` | `guide` | `com.shy.db.entity.TkMemberGuide` | 否 | - |  |

#### 请求对象展开：`guide` (`com.shy.db.entity.TkMemberGuide`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `id` | `java.lang.Integer` | 否 | - |  |
| `shId` | `java.lang.Integer` | 否 | - | 协会id |
| `memberId` | `java.lang.Long` | 是 | NotNull | 用户id |
| `sortOrder` | `java.lang.Integer` | 否 | - | 排序号 |
| `branchId` | `java.lang.Integer` | 否 | - | 排序号 |
| `thumbImg` | `java.lang.String` | 否 | - | 标题配图 |
| `snapshot` | `java.lang.String` | 否 | - | 头像截图 |
| `foreword` | `java.lang.String` | 否 | - | 前言简介 |
| `publishTime` | `java.util.Date` | 否 | - | 发布时间，或上线时间 |
| `publishStatus` | `java.lang.Integer` | 否 | - | 发布的状态 |
| `shareTitle` | `java.lang.String` | 否 | - |  |
| `deleted` | `java.lang.Integer` | 否 | - | 是否软删除1表示删除 |
| `createTime` | `java.util.Date` | 否 | - |  |
| `updateTime` | `java.util.Date` | 否 | - |  |
| `article` | `java.lang.String` | 否 | - | 正文内容 |
| `contentStyle` | `java.lang.Integer` | 否 | - |  |
| `wxacode` | `java.lang.String` | 否 | - |  |
| `jobId` | `java.lang.Integer` | 否 | - |  |
| `userName` | `java.lang.String` | 否 | - |  |
| `companyName` | `java.lang.String` | 否 | - |  |
| `companyJob` | `java.lang.String` | 否 | - |  |
| `jobName` | `java.lang.String` | 否 | - |  |
| `socialDuty` | `java.lang.String` | 否 | - |  |
| `memberType` | `java.lang.Integer` | 否 | - |  |
| `showType` | `java.lang.Integer` | 否 | - |  |
| `categorySn` | `java.lang.Integer` | 否 | - |  |
| `jobSort` | `java.lang.Integer` | 否 | - |  |
| `memberIntroduction` | `java.lang.String` | 否 | - |  |
| `companyProduct` | `java.lang.String` | 否 | - |  |
| `companyBrief` | `java.lang.String` | 否 | - |  |
| `userId` | `java.lang.Long` | 否 | - | 兼容老版本小程序---2.6.2之前 |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `443` | `application/json` | `json` |  |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（1 处） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "object",
  "properties": {
    "errno": {
      "const": 443
    },
    "errmsg": {
      "const": "参数不对"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端修改会员风采接口（POST /admin/member_guide/update），要求管理端登录态（Bearer/Redis 会话）、签名校验与 @RequestShId 租户注入等横切规则。控制器先校验 guide.id 非空，服务层再按 id+租户查询 zp_member_guide 确认归属，随后 updateByPrimaryKeySelective 更新该表记录，并删除 PC_MEMBER_GUIDE 前缀 Redis 缓存后返回成功。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（入口先做参数校验） | 检查入参 TkMemberGuide.getId() 是否为 null，为空则直接 return ResponseUtil.badArgument() | TkMemberGuide.id | id 为空时返回 HTTP 200、业务码 443；非空继续 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberGuideController.java#L111-L114`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85` |
| 2 | 无条件（前置校验通过后执行） | 设置 guide.shId=shId 后调用 memberGuideService.update(guide,shId)，内部执行 memberGuideMapper.selectByPrimaryKeyWithTenant(guide.getId(),shId) 按 id+租户读取 zp_member_guide | zp_member_guide, memberGuideService.update | 查询结果为空时抛 ValidateException("会员风采不存在！")（业务码 447）；否则继续更新 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L213-L217` |
| 3 | 无条件（前置校验通过后执行） | 执行 memberGuideMapper.updateByPrimaryKeySelective(guide) 更新 zp_member_guide 记录 | zp_member_guide, memberGuideMapper.updateByPrimaryKeySelective | 会员风采记录按非空字段更新，事务提交后生效 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L207` |
| 4 | 无条件（前置校验通过后执行） | 执行 redisUtil.batchDel(Constants.PC_MEMBER_GUIDE + guide.getShId()) 通配扫描并删除该租户会员风采缓存 | Redis PC_MEMBER_GUIDE 前缀缓存 | 匹配前缀的缓存键被删除，后续读请求缓存失效 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L208`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L112-L126` |
| 5 | 无条件（前置校验通过后执行） | 控制器返回 ResponseUtil.ok() | HTTP 响应体 | 返回 HTTP 200、业务码 0 表示修改成功 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberGuideController.java#L117-L118`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **db_write** `zp_member_guide`：memberGuideMapper.updateByPrimaryKeySelective(guide) 按主键选择性更新 zp_member_guide 记录（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L207`）
- **redis** `Constants.PC_MEMBER_GUIDE + shId 前缀`：redisUtil.batchDel 通过 SCAN 匹配前缀并删除缓存键，finally 中解绑 Redis 连接（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L208`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L112-L128`）
- **transaction** `MemberGuideServiceImpl.update`：update(guide,shId) 与 update(guide) 均标注 @Transactional(rollbackFor=Exception.class)，异常时整体回滚（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L212`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L205`）

### 5.3 边界条件与异常分支

- guide.id 为 null → 返回 HTTP 200、业务码 443（参数校验失败）（`xhy-api/src/main/java/com/shy/admin/controller/AdminMemberGuideController.java#L112-L114`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- 按 id+租户查不到会员风采（memberGuide == null） → 返回 HTTP 200、业务码 447，异常信息“会员风采不存在！”（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L216-L218`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`）
- @RequestShId 上下文租户注入缺失（NoAuthorityException） → 返回 HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）

### 5.4 静态不可判定 / 待核实项

- updateByPrimaryKeySelective 的具体 SET 列由动态 SQL 生成，digest 未展开对应 XML。
- redisUtil.batchDel 底层 SCAN 游标遍历与删除的完整中间件行为未在 digest 中展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_member_guide` | 无条件 | `memberGuideMapper.selectByPrimaryKeyWithTenant(guide.getId(),shId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L215` |
| `write` (DML) | `zp_member_guide` | 无条件 | `memberGuideMapper.updateByPrimaryKeySelective(guide)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L207` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L216 if (memberGuide == null) | `new ValidateException("会员风采不存在！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L217` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L212`), `@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L205`)
- **事件 / Redis / MQ 交互**：`batchDel` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L208`); `execute` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L112`); `scan` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L117`); `delete` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L125`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L128`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L128`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminMemberGuideController#update(java.lang.Integer,com.shy.db.entity.TkMemberGuide)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberGuideController.java#L106-L119`
- `[L1 service]` `com.shy.db.service.impl.MemberGuideServiceImpl#update(com.shy.db.entity.TkMemberGuide,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L211-L221`
- `[L2 service]` `com.shy.db.service.impl.MemberGuideServiceImpl#update(com.shy.db.entity.TkMemberGuide)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L204-L209`
- `[L3 other]` `com.shy.common.util.RedisUtil#batchDel(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L106-L130`
