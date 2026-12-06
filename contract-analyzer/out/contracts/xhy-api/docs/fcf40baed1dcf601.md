# `POST /admin/banquet/autoSeat` — 自动排座

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `fcf40baed1dcf601` |
| 声明路径模板 | `/admin/banquet/autoSeat` |
| 解析后路径 | `/admin/banquet/autoSeat` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminActivityBanquetController#autoSeat(java.lang.Integer,java.lang.Integer,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L171-L178` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：15） |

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
| `queryOrForm` | `activityId` | `java.lang.Integer` | 是 | - |  |
| `queryOrForm` | `resourceId` | `java.lang.Integer` | 是 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（8 处） |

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
| `read` (SELECT) | `xhy_sign_up_user` | 无条件 | `activityUserMapper.getUserListForBanquet(signUpInfo.getId(),resourceId,signUpInfo.getShId(),null,false,resource.getAgendaId(),0,1,null)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L805` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L248-341` |
| `read` (SELECT) | `xhy_user` | 无条件 | `activityUserMapper.getUserListForBanquet(signUpInfo.getId(),resourceId,signUpInfo.getShId(),null,false,resource.getAgendaId(),0,1,null)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L805` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L248-341` |
| `read` (SELECT) | `xhy_member` | 无条件 | `activityUserMapper.getUserListForBanquet(signUpInfo.getId(),resourceId,signUpInfo.getShId(),null,false,resource.getAgendaId(),0,1,null)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L805` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L248-341` |
| `read` (SELECT) | `zp_job` | 无条件 | `activityUserMapper.getUserListForBanquet(signUpInfo.getId(),resourceId,signUpInfo.getShId(),null,false,resource.getAgendaId(),0,1,null)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L805` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L248-341` |
| `read` (SELECT) | `zp_activity_tag` | 无条件 | `activityUserMapper.getUserListForBanquet(signUpInfo.getId(),resourceId,signUpInfo.getShId(),null,false,resource.getAgendaId(),0,1,null)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L805` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L248-341` |
| `read` (SELECT) | `zp_activity_agenda_user` | 无条件 | `activityUserMapper.getUserListForBanquet(signUpInfo.getId(),resourceId,signUpInfo.getShId(),null,false,resource.getAgendaId(),0,1,null)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L805` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L248-341` |
| `read` (SELECT) | `zp_activity_resource_user` | 无条件 | `activityUserMapper.getUserListForBanquet(signUpInfo.getId(),resourceId,signUpInfo.getShId(),null,false,resource.getAgendaId(),0,1,null)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L805` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L248-341` |
| `read` (SELECT) | `xhy_sign_user_tag` | 无条件 | `activityUserMapper.getUserListForBanquet(signUpInfo.getId(),resourceId,signUpInfo.getShId(),null,false,resource.getAgendaId(),0,1,null)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L805` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L248-341` |
| `read` (SELECT) | `zp_activity_resource_user` | 无条件 | `resourceUserMapper.getBanquetUsersByGroupIds(groupIds)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L816` / XML `xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/ZpActivityResourceUserMapper.xml#L32-58` |
| `read` (SELECT) | `xhy_sign_up_user` | 无条件 | `resourceUserMapper.getBanquetUsersByGroupIds(groupIds)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L816` / XML `xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/ZpActivityResourceUserMapper.xml#L32-58` |
| `read` (SELECT) | `xhy_user` | 无条件 | `resourceUserMapper.getBanquetUsersByGroupIds(groupIds)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L816` / XML `xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/ZpActivityResourceUserMapper.xml#L32-58` |
| `write` (DML) | `zp_activity_resource_user` | L823 if (!addList.isEmpty()) | `resourceUserMapper.batchInsertSelectiveWithoutGeneratedKeys(addList)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L824` |
| `read` (SELECT) | `zp_activity_resource` | 无条件 | `activityResourceMapper.selectByPrimaryKeyWithTenant(resourceId,shId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L617` |
| `read` (SELECT) | `xhy_activity` | 无条件 | `activityMapper.selectByPrimaryKeyWithTenant(activityId,shId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L892` |
| `read` (SELECT) | `zp_activity_resource` | 无条件 | `activityResourceMapper.selectByPrimaryKey(resourceId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L608` |
| `read` (SELECT) | `xhy_sign_up_info` | 无条件 | `signUpInfoMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L452` |
| `read` (SELECT) | `zp_activity_resource_group` | 无条件 | `resourceGroupMapper.selectByExample(example)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L501` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L259 if (resource == null) | `new ValidateException("资源不存在！")` | `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L260` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L282 if (activityService.getByIdAndShId(activityId,shId) == null) | `new ValidateException("活动不存在！")` | `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L283` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(resource == null,"未找到资源信息！")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L797` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(signUpInfo == null,"未找到报名配置信息！")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L799` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L802 if (!redisUtil.tryLock(lockKey,15 * 1000)) | `new ValidateException("系统处理中，请稍后刷新查看！")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L803` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(customers.isEmpty(),"暂无未分配的宾客数据！")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L807` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(groups.isEmpty(),"请先添加资源组！")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L813` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(signUpInfo == null,"未找到报名配置！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L453` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |

- **事件 / Redis / MQ 交互**：`tryLock` (`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L802`); `del` (`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L826`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L637`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L641`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L641`); `delete` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L95`); `delete` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L97`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L101`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L101`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminActivityBanquetController#autoSeat(java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L171-L178`
- `[L1 controller]` `com.shy.admin.controller.AdminActivityBanquetController#requireResource(java.lang.Integer,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L254-L263`
- `[L1 controller]` `com.shy.admin.controller.AdminActivityBanquetController#requireActivity(java.lang.Integer,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L281-L285`
- `[L1 service]` `com.shy.db.service.impl.ActivityResourceServiceImpl#autoSeat(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L794-L827`
- `[L2 service]` `com.shy.db.service.impl.ActivityResourceServiceImpl#getResourceById(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L611-L618`
- `[L2 service]` `com.shy.db.service.impl.ActivityServiceImpl#getByIdAndShId(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L887-L893`
- `[L2 service]` `com.shy.db.service.impl.ActivityResourceServiceImpl#getResourceById(java.lang.Integer)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L606-L609`
- `[L2 service]` `com.shy.db.service.impl.SignUpInfoServiceImpl#getSignUpInfoBySubjectIdAndShId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L446-L455`
- `[L2 other]` `com.shy.common.util.RedisUtil#tryLock(java.lang.String,long)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L628-L643`
- `[L2 service]` `com.shy.db.service.impl.ActivityResourceServiceImpl#getResourceGroups(java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L488-L502`
- `[L2 service]` `com.shy.db.service.impl.ActivityResourceServiceImpl#getRandomCustomers(java.util.List,java.util.List,com.shy.db.entity.ZpActivityResourceGroup)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L853-L872`
- `[L2 other]` `com.shy.common.util.RedisUtil#del(java.lang.String[])` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L84-L104`
- `[L3 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`
- `[L4 other]` `com.shy.common.util.SequenceUtils#getNowTime()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171`
- `[L4 other]` `com.shy.common.util.SequenceUtils#getNextMill()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167`（条件：`L110 if (sequence == 0L)`）
