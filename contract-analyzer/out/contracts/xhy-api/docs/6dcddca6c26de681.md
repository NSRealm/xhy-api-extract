# `POST /admin/activity_prize/update` — updatePrize

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `6dcddca6c26de681` |
| 声明路径模板 | `/admin/activity_prize/update` |
| 解析后路径 | `/admin/activity_prize/update` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminActivityPrizeController#updatePrize(com.shy.db.entity.TkActivityPrize,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityPrizeController.java#L35-L43` |
| 行为复杂度 | `BRANCHED`（调用闭包方法数：3） |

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
| `modelAttribute` | `prize` | `com.shy.db.entity.TkActivityPrize` | 否 | - |  |

#### 请求对象展开：`prize` (`com.shy.db.entity.TkActivityPrize`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `id` | `java.lang.Integer` | 是 | NotNull | 主键id，确定某一活动 |
| `shId` | `java.lang.Integer` | 否 | - | 商会id |
| `activityId` | `java.lang.Integer` | 是 | NotNull | 活动id |
| `prizeLevel` | `java.lang.String` | 是 | NotBlank | 一等奖二等奖 |
| `prizeCount` | `java.lang.Integer` | 是 | NotNull | 奖品个数 |
| `prizeImage` | `java.lang.String` | 否 | - | 奖品图片 |
| `prizeName` | `java.lang.String` | 是 | NotBlank | 奖品名字 |
| `sponsor` | `java.lang.String` | 否 | - |  |
| `worth` | `java.math.BigDecimal` | 否 | - |  |
| `deleted` | `java.lang.Integer` | 否 | - | 是否软删除1表示删除 |
| `sortOrder` | `java.lang.Integer` | 是 | NotNull | 排序号 |
| `reserveStr` | `java.lang.String` | 否 | - | 预留字符串 |
| `reserveNum` | `java.lang.Integer` | 是 | NotNull | 预留为抽奖范围0表示所有人 |
| `agendaNum` | `java.lang.String` | 否 | - | 可参与抽奖的议程，多个用','分隔，为空则默认参加任意议程均可参加抽奖 |
| `createTime` | `java.util.Date` | 否 | - |  |
| `createUser` | `java.lang.String` | 否 | - |  |
| `updateTime` | `java.util.Date` | 否 | - |  |
| `updateUser` | `java.lang.String` | 否 | - |  |
| `batchLottery` | `java.lang.Integer` | 是 | NotNull |  |
| `receiveTime` | `java.util.Date` | 否 | - |  |
| `prizeUserId` | `java.lang.Integer` | 否 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端编辑活动奖项（POST /admin/activity_prize/update），需管理端 Bearer 令牌、/admin 主体类型校验与请求签名校验，shId 由 @RequestShId 注入当前租户。控制器将 sortOrder 置空以防改动排序，服务层按租户校验奖品与所属活动存在后选择性更新表 zp_activity_prize；当 worth 为空时额外执行 setWorthNull 清空该字段。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 控制器将 sortOrder 置为 null，回填 @RequestShId 注入的 shId 后调用 activityPrizeService.update(prize) | AdminActivityPrizeController#updatePrize | 进入服务层更新流程，编辑不会影响排序 | `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityPrizeController.java#L35-L42` |
| 2 | 无条件（前置校验通过后执行） | 按租户读取奖品：activityPrizeMapper.selectByPrimaryKeyWithTenant(prize.getId(),prize.getShId()) 查询表 zp_activity_prize | zp_activity_prize | 得到 oldPrize；为空或 deleted=1 时抛出 447（未找到奖品信息！） | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeServiceImpl.java#L81-L84` |
| 3 | 无条件（前置校验通过后执行） | 调用 requireActivity 校验活动归属：activityId 为空先抛异常，否则 activityMapper.selectByPrimaryKeyWithTenant 查询表 xhy_activity | xhy_activity | 活动为空或 deleted=1 时抛出 447（活动不存在！） | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeServiceImpl.java#L45-L56` |
| 4 | 无条件（前置校验通过后执行） | 将 prize.activityId 强制覆盖为 oldPrize.getActivityId()，禁止编辑接口改变奖项所属活动 | zp_activity_prize | 活动归属锁定为原记录所属活动，避免奖项漂移到其他活动 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeServiceImpl.java#L85-L87` |
| 5 | 无条件（前置校验通过后执行） | 执行 activityPrizeMapper.updateByPrimaryKeySelective(prize) 选择性更新表 zp_activity_prize | zp_activity_prize | 奖品记录按非空字段更新 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeServiceImpl.java#L88` |
| 6 | 仅在 L89 if (prize.getWorth() == null) 成立时触发 | 执行 activityPrizeMapper.setWorthNull(prize.getId()) 将表 zp_activity_prize 的 worth 字段置空 | zp_activity_prize | worth 被显式清空，且不依赖 selective 更新是否携带该列 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeServiceImpl.java#L89-L91` |

### 5.2 副作用汇总

- **db_write** `zp_activity_prize`：activityPrizeMapper.updateByPrimaryKeySelective(prize) 选择性更新表 zp_activity_prize；当 prize.getWorth() 为 null 时再执行 activityPrizeMapper.setWorthNull(prize.getId()) 清空 worth（branch=L89 if (prize.getWorth() == null)）（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeServiceImpl.java#L88`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeServiceImpl.java#L89-L91`）

### 5.3 边界条件与异常分支

- prize.id 对应奖品不存在或已逻辑删除（oldPrize == null 或 deleted == 1） → 返回 HTTP 200、业务码 447，提示 未找到奖品信息！（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeServiceImpl.java#L82-L84`）
- activityId 或 shId 为 null，或活动不属于当前租户/已逻辑删除 → 返回 HTTP 200、业务码 447，提示 活动不存在！（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeServiceImpl.java#L49-L51`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeServiceImpl.java#L53-L55`）
- @RequestShId 无法注入当前登录租户上下文（NoAuthorityException） → 返回 HTTP 200、业务码 426，由 GlobeExceptionHandler 统一映射（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）

### 5.4 静态不可判定 / 待核实项

- updateByPrimaryKeySelective 的 mapper XML 未在包内展开，实际更新的列集合无法静态确认。
- TkActivityPrize 上 @Validated(Valid.Update.class) 的字段级约束未在包内展开，参数校验失败分支未列入 digest responses。
- digest 未说明 prize.id 为 null 时 selectByPrimaryKeyWithTenant 的行为，取决于底层 SQL。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_activity_prize` | 无条件 | `activityPrizeMapper.selectByPrimaryKeyWithTenant(prize.getId(),prize.getShId())` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeServiceImpl.java#L81` |
| `write` (DML) | `zp_activity_prize` | 无条件 | `activityPrizeMapper.updateByPrimaryKeySelective(prize)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeServiceImpl.java#L88` |
| `write` (UPDATE) | `zp_activity_prize` | L89 if (prize.getWorth() == null) | `activityPrizeMapper.setWorthNull(prize.getId())` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeServiceImpl.java#L90` / XML `xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/TkActivityPrizeMapper.xml#L36-41` |
| `read` (SELECT) | `xhy_activity` | 无条件 | `activityMapper.selectByPrimaryKeyWithTenant(activityId,shId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeServiceImpl.java#L52` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L82 if (oldPrize == null \|\| Objects.equals(oldPrize.getDeleted(),1)) | `new ValidateException("未找到奖品信息！")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeServiceImpl.java#L83` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L49 if (activityId == null \|\| shId == null) | `new ValidateException("活动不存在！")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeServiceImpl.java#L50` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L53 if (activity == null \|\| Objects.equals(activity.getDeleted(),1)) | `new ValidateException("活动不存在！")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeServiceImpl.java#L54` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminActivityPrizeController#updatePrize(com.shy.db.entity.TkActivityPrize,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityPrizeController.java#L35-L43`
- `[L1 service]` `com.shy.db.service.impl.ActivityPrizeServiceImpl#update(com.shy.db.entity.TkActivityPrize)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeServiceImpl.java#L79-L93`
- `[L2 service]` `com.shy.db.service.impl.ActivityPrizeServiceImpl#requireActivity(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeServiceImpl.java#L45-L56`
