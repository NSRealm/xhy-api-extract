# `GET /admin/prize_user/getPrizeUserByCheckListV2` — 批量抽奖

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `dadaa64e3725d1db` |
| 声明路径模板 | `/admin/prize_user/getPrizeUserByCheckListV2` |
| 解析后路径 | `/admin/prize_user/getPrizeUserByCheckListV2` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminActivityPrizeUserController#getPrizeUserBatchList(com.shy.db.entity.TkActivityPrizeUser,java.lang.Integer,java.lang.String,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityPrizeUserController.java#L72-L95` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：24） |

> Javadoc: 批量抽取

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
| `modelAttribute` | `prizeUser` | `com.shy.db.entity.TkActivityPrizeUser` | 否 | - |  |
| `query` | `reserveNum` | `java.lang.Integer` | 是 | - |  |
| `query` | `agendaNum` | `java.lang.String` | 否 | - |  |

#### 请求对象展开：`prizeUser` (`com.shy.db.entity.TkActivityPrizeUser`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `id` | `java.lang.Integer` | 否 | - | 主键id，确定某一活动 |
| `shId` | `java.lang.Integer` | 否 | - | 商会id |
| `activityId` | `java.lang.Integer` | 是 | NotNull | 本次活动id |
| `actUserId` | `java.lang.Long` | 否 | - |  |
| `prizeId` | `java.lang.Integer` | 是 | NotNull | 奖品id |
| `userId` | `java.lang.Long` | 否 | - | 中奖人id |
| `username` | `java.lang.String` | 否 | - | 中奖人名字 |
| `userImage` | `java.lang.String` | 否 | - | 中奖人图片 |
| `receiveTime` | `java.util.Date` | 否 | - | 领奖时间 |
| `note` | `java.lang.String` | 否 | - | 注解 |
| `cancel` | `java.lang.Integer` | 否 | - | 是否取消领奖，1表示取消领奖 |
| `deleted` | `java.lang.Integer` | 否 | - | 是否软删除1表示删除 |
| `reserveNum` | `java.lang.Integer` | 否 | - | 预留整型字段 |
| `reserveStr` | `java.lang.String` | 否 | - | 预留字符串 |
| `createTime` | `java.util.Date` | 否 | - |  |
| `createUser` | `java.lang.String` | 否 | - |  |
| `updateTime` | `java.util.Date` | 否 | - |  |
| `updateUser` | `java.lang.String` | 否 | - |  |
| `mobile` | `java.lang.String` | 否 | - |  |
| `prizeLevel` | `java.lang.String` | 否 | - | 表示一等奖，表示二等奖 |
| `prizeName` | `java.lang.String` | 否 | - |  |
| `prizeImage` | `java.lang.String` | 否 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `456` | `application/json` | `json` |  |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（3 处） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "object",
  "properties": {
    "errno": {
      "const": 456
    },
    "errmsg": {
      "const": "系统处理中！"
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
| `read` (SELECT) | `zp_activity_prize` | L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000)) | `activityPrizeMapper.selectByPrimaryKeyWithTenant(prizeId,shId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L181` |
| `read` (SELECT) | `zp_activity_prize_user` | L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000)) | `activityPrizeUserMapper.selectCount(record)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L240` |
| `read` (SELECT) | `xhy_sign_up_user` | L221 if (!StringUtils.isBlank(agendaNum)) | `activityUserMapper.getListByAgendaId(shId,signUpInfo.getId(),Long.parseLong(s))` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L224` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L660-669` |
| `read` (SELECT) | `zp_activity_agenda_user` | L221 if (!StringUtils.isBlank(agendaNum)) | `activityUserMapper.getListByAgendaId(shId,signUpInfo.getId(),Long.parseLong(s))` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L224` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L660-669` |
| `read` (SELECT) | `zp_activity_prize_user` | L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000)) | `activityPrizeUserMapper.selectByExample(example)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L312` |
| `write` (DML) | `zp_activity_prize_user` | L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000)) | `activityPrizeUserMapper.insertSelective(prizeUser)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L296` |
| `read` (SELECT) | `xhy_sign_up_info` | L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000)) | `signUpInfoMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L452` |
| `read` (SELECT) | `zp_activity_prize_reduser` | L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000)) | `activityPrizeReduserMapper.selectByExample(example)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeReduserServiceImpl.java#L69` |
| `read` (SELECT) | `zp_activity_prize_reduser` | L256 else !(!redList.isEmpty()) | `activityPrizeReduserMapper.selectByExample(example)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeReduserServiceImpl.java#L78` |
| `write` (DML) | `zp_activity_prize_reduser` | L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000)) | `activityPrizeReduserMapper.updateByExampleSelective(record,example)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeReduserServiceImpl.java#L89` |
| `read` (SELECT) | `xhy_sign_up_user` | L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000)) | `signUpUserMapper.getCheckUserList(shId,suId,checkTime)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCheckServiceImpl.java#L75` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L102-124` |
| `read` (SELECT) | `xhy_user` | L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000)) | `signUpUserMapper.getCheckUserList(shId,suId,checkTime)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCheckServiceImpl.java#L75` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L102-124` |
| `read` (SELECT) | `xhy_member` | L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000)) | `signUpUserMapper.getCheckUserList(shId,suId,checkTime)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCheckServiceImpl.java#L75` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L102-124` |
| `read` (SELECT) | `xhy_sign_up_info` | L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000)) | `signUpInfoMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L61` |
| `read` (SELECT) | `xhy_user` | L287 if (null != activityUser) | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `xhy_sign_up_user` | L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000)) | `signUpUserMapper.selectCheckUserIdList(shId,suId,isMember)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCheckServiceImpl.java#L80` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L126-137` |
| `read` (SELECT) | `xhy_sign_up_user` | L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000)) | `signUpUserMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L84` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L834 if (signUpInfo == null) | `new ValidateException("未找到活动信息！")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L836` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000)) | `AssertUtils.error(signUpInfo == null,"未找到报名配置！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L453` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1616 if (signUpUser == null) | `new ValidateException("未找到报名人员信息！")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L1617` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L171`), `@DataSource` (`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L172`)
- **事件 / Redis / MQ 交互**：`tryLock` (`xhy-api/src/main/java/com/shy/admin/controller/AdminActivityPrizeUserController.java#L83`); `del` (`xhy-api/src/main/java/com/shy/admin/controller/AdminActivityPrizeUserController.java#L91`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L637`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L641`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L641`); `delete` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L95`); `delete` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L97`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L101`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L101`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminActivityPrizeUserController#getPrizeUserBatchList(com.shy.db.entity.TkActivityPrizeUser,java.lang.Integer,java.lang.String,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityPrizeUserController.java#L72-L95`
- `[L1 other]` `com.shy.common.util.RedisUtil#tryLock(java.lang.String,long)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L628-L643`
- `[L1 service]` `com.shy.db.service.impl.ActivityPrizeUserServiceImpl#getPrizeUserListBatch(com.shy.db.entity.TkActivityPrizeUser,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L170-L215`（条件：`L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000))`）
- `[L1 other]` `com.shy.common.util.RedisUtil#del(java.lang.String[])` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L84-L104`（条件：`L90 if (locked)`）
- `[L2 service]` `com.shy.db.service.impl.ActivityPrizeUserServiceImpl#getPrizedCount(java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L234-L241`（条件：`L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000))`）
- `[L2 service]` `com.shy.db.service.impl.ActivityPrizeUserServiceImpl#filtrateUserByAgendaId(java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L218-L232`（条件：`L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000))`）
- `[L2 service]` `com.shy.db.service.impl.ActivityPrizeUserServiceImpl#findUserIdByActivityIdAndPrizeId(java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L302-L313`（条件：`L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000))`）
- `[L2 service]` `com.shy.db.service.impl.ActivityUserServiceImpl#getCheckUserList(java.lang.Integer,java.lang.Integer,java.util.Date)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L831-L839`（条件：`L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000))`）
- `[L2 service]` `com.shy.db.service.impl.ActivityPrizeUserServiceImpl#getPrizeUserForEach(java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.util.List,java.lang.String,boolean)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeUserServiceImpl.java#L243-L300`（条件：`L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000))`）
- `[L3 service]` `com.shy.db.service.impl.SignUpInfoServiceImpl#getSignUpInfoBySubjectIdAndShId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L446-L455`（条件：`L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000))`）
- `[L3 service]` `com.shy.db.service.impl.SignUpUserServiceImpl#getCheckUserList(java.lang.Integer,java.lang.Long,java.util.Date)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L77-L80`（条件：`L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000))`）
- `[L3 service]` `com.shy.db.service.impl.ActivityUserServiceImpl#selectCheckUserIdList(java.lang.Integer,java.lang.Integer,boolean)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L962-L966`（条件：`L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000))`）
- `[L3 service]` `com.shy.db.service.impl.ActivityPrizeReduserServiceImpl#selectListByPrizeId(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeReduserServiceImpl.java#L64-L71`（条件：`L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000))`）
- `[L3 service]` `com.shy.db.service.impl.ActivityPrizeReduserServiceImpl#selectUserIdListByActivityId(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeReduserServiceImpl.java#L73-L80`（条件：`L256 else !(!redList.isEmpty())`）
- `[L3 service]` `com.shy.db.service.impl.ActivityUserServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L1613-L1622`（条件：`L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000))`）
- `[L3 service]` `com.shy.db.service.impl.UserServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116`（条件：`L287 if (null != activityUser)`）
- `[L3 service]` `com.shy.db.service.impl.ActivityPrizeReduserServiceImpl#deleteByUserIdActivityId(java.lang.Long,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityPrizeReduserServiceImpl.java#L82-L90`（条件：`L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000))`）
- `[L4 service]` `com.shy.db.service.impl.SignUpCheckServiceImpl#getCheckUserList(java.lang.Integer,java.lang.Long,java.util.Date)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCheckServiceImpl.java#L73-L76`（条件：`L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000))`）
- `[L4 service]` `com.shy.db.service.impl.SignUpUserServiceImpl#selectCheckUserIdList(java.lang.Integer,java.lang.Long,boolean)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L82-L85`（条件：`L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000))`）
- `[L4 service]` `com.shy.db.service.impl.SignUpUserServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L144-L147`（条件：`L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000))`）
- `[L4 service]` `com.shy.db.service.impl.SignUpInfoServiceImpl#getSignUpInfoById(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L59-L62`（条件：`L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000))`）
- `[L4 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47`（条件：`L287 if (null != activityUser)`）
- `[L5 service]` `com.shy.db.service.impl.SignUpCheckServiceImpl#selectCheckUserIdList(java.lang.Integer,java.lang.Long,boolean)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCheckServiceImpl.java#L78-L81`（条件：`L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000))`）
- `[L5 service]` `com.shy.db.service.impl.SignUpUserBasicServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L82-L85`（条件：`L83 if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(),60000))`）
