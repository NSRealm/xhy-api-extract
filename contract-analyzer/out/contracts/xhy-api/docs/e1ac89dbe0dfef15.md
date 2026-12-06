# `POST /admin/banquet/updateTable` — 修改资源组类型/人数

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `e1ac89dbe0dfef15` |
| 声明路径模板 | `/admin/banquet/updateTable` |
| 解析后路径 | `/admin/banquet/updateTable` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminActivityBanquetController#updateGroup(java.lang.Integer,com.shy.db.entity.ZpActivityResourceGroup)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L119-L135` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：18） |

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
| `body` | `group` | `com.shy.db.entity.ZpActivityResourceGroup` | 是 | - |  |

#### 请求对象展开：`group` (`com.shy.db.entity.ZpActivityResourceGroup`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `id` | `java.lang.Integer` | 否 | - |  |
| `shId` | `java.lang.Integer` | 否 | - |  |
| `activityId` | `java.lang.Integer` | 否 | - | 活动ID |
| `resourceId` | `java.lang.Integer` | 否 | - | 活动ID |
| `seatNum` | `java.lang.Integer` | 否 | - | 座位数 |
| `type` | `java.lang.Byte` | 否 | - | 宴会桌类型 1贵宾席 2普通席 |
| `tableName` | `java.lang.String` | 否 | - |  |
| `sortOrder` | `java.lang.Integer` | 否 | - | 排序号 |
| `createTime` | `java.util.Date` | 否 | - |  |
| `updateTime` | `java.util.Date` | 否 | - |  |
| `deleted` | `java.lang.Boolean` | 否 | - |  |
| `users` | `java.util.List<com.shy.db.entity.ZpActivityResourceUser>` | 否 | - |  |
| `users[].id` | `java.lang.Long` | 否 | - |  |
| `users[].shId` | `java.lang.Integer` | 否 | - |  |
| `users[].activityId` | `java.lang.Integer` | 否 | - | 活动id |
| `users[].resourceId` | `java.lang.Integer` | 否 | - | 活动id |
| `users[].actUserId` | `java.lang.Long` | 否 | - | 活动报名表id |
| `users[].groupId` | `java.lang.Integer` | 否 | - | 宴会桌id |
| `users[].groupNo` | `java.lang.String` | 否 | - | 组号，用于前端显示 |
| `users[].tableName` | `java.lang.String` | 否 | - | 宴会桌名 |
| `users[].registrationTrue` | `java.lang.Integer` | 否 | - | 实际人数，入席人员可能携带亲属 |
| `users[].sortOrder` | `java.lang.Integer` | 否 | - | 排序号 |
| `users[].createTime` | `java.util.Date` | 否 | - |  |
| `users[].updateTime` | `java.util.Date` | 否 | - |  |
| `users[].deleted` | `java.lang.Boolean` | 否 | - |  |
| `users[].seated` | `java.lang.Boolean` | 否 | - |  |
| `users[].userId` | `java.lang.Long` | 否 | - |  |
| `users[].ownAvatar` | `java.lang.String` | 否 | - |  |
| `users[].username` | `java.lang.String` | 否 | - |  |
| `users[].jobName` | `java.lang.String` | 否 | - |  |
| `users[].activityTag` | `java.lang.String` | 否 | - |  |
| `users[].companyName` | `java.lang.String` | 否 | - |  |
| `users[].companyJob` | `java.lang.String` | 否 | - |  |
| `users[].mobile` | `java.lang.String` | 否 | - |  |
| `users[].checkStatus` | `java.lang.Boolean` | 否 | - |  |
| `users[].isMember` | `java.lang.Integer` | 否 | - |  |
| `users[].actUserIds` | `java.util.List<java.lang.Long>` | 否 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `443` | `application/json` | `json` |  |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（4 处） |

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

*(当前为静态确定性行为骨架；可通过 `prepare_llm_slices.py` + `wf_narrate_behaviors.py` 补充自然语言条件行为说明)*

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `zp_activity_resource_group` | 无条件 | `resourceGroupMapper.updateByPrimaryKeySelective(group)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L412` |
| `write` (UPDATE) | `zp_activity_resource_group` | L413 if (group.getDeleted() != null && group.getDeleted()) | `resourceGroupMapper.updateSortByActivityId(group.getActivityId(),group.getSortOrder(),group.getResourceId())` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L422` / XML `xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/ZpActivityResourceGroupMapper.xml#L23-25` |
| `read` (SELECT) | `zp_activity_resource_group` | 无条件 | `resourceGroupMapper.selectByPrimaryKeyWithTenant(groupId,shId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L625` |
| `read` (SELECT) | `xhy_activity` | L126 if (group.getActivityId() != null) | `activityMapper.selectByPrimaryKeyWithTenant(activityId,shId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L892` |
| `read` (SELECT) | `zp_activity_resource` | L129 if (group.getResourceId() != null) | `activityResourceMapper.selectByPrimaryKeyWithTenant(resourceId,shId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L617` |
| `read` (SELECT) | `zp_activity_resource_user` | L406 if (group.getSeatNum() != null) | `resourceUserMapper.selectCount(record)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L441` |
| `read` (SELECT) | `zp_activity_resource` | L413 if (group.getDeleted() != null && group.getDeleted()) | `activityResourceMapper.selectByPrimaryKey(resourceId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L1060` |
| `read` (SELECT) | `zp_activity_resource_user` | L413 if (group.getDeleted() != null && group.getDeleted()) | `resourceUserMapper.getBanquetUsersByGroupId(groupId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L1061` / XML `xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/ZpActivityResourceUserMapper.xml#L59-83` |
| `read` (SELECT) | `xhy_sign_up_user` | L413 if (group.getDeleted() != null && group.getDeleted()) | `resourceUserMapper.getBanquetUsersByGroupId(groupId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L1061` / XML `xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/ZpActivityResourceUserMapper.xml#L59-83` |
| `read` (SELECT) | `xhy_member` | L413 if (group.getDeleted() != null && group.getDeleted()) | `resourceUserMapper.getBanquetUsersByGroupId(groupId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L1061` / XML `xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/ZpActivityResourceUserMapper.xml#L59-83` |
| `write` (DML) | `zp_activity_resource_user` | L417 if (userList != null && userList.size() > 0) | `resourceUserMapper.deleteByExample(example)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L434` |
| `read` (SELECT) | `zp_activity_tag` | L413 if (group.getDeleted() != null && group.getDeleted()) | `tagMapper.selectByExample(example)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L314` |
| `read` (SELECT) | `xhy_sign_user_tag` | L413 if (group.getDeleted() != null && group.getDeleted()) | `userTagMapper.selectByExample(example)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L364` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L267 if (group == null) | `new ValidateException("资源组不存在！")` | `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L268` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L282 if (activityService.getByIdAndShId(activityId,shId) == null) | `new ValidateException("活动不存在！")` | `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L283` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L259 if (resource == null) | `new ValidateException("资源不存在！")` | `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L260` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L408 if (group.getSeatNum() < seat) | `new ValidateException("已分配人数大于此次修改的容客数！")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L409` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L404`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminActivityBanquetController#updateGroup(java.lang.Integer,com.shy.db.entity.ZpActivityResourceGroup)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L119-L135`
- `[L1 controller]` `com.shy.admin.controller.AdminActivityBanquetController#requireGroup(java.lang.Integer,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L265-L271`
- `[L1 controller]` `com.shy.admin.controller.AdminActivityBanquetController#requireActivity(java.lang.Integer,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L281-L285`（条件：`L126 if (group.getActivityId() != null)`）
- `[L1 controller]` `com.shy.admin.controller.AdminActivityBanquetController#requireResource(java.lang.Integer,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L254-L263`（条件：`L129 if (group.getResourceId() != null)`）
- `[L1 service]` `com.shy.db.service.impl.ActivityResourceServiceImpl#updateGroup(com.shy.db.entity.ZpActivityResourceGroup)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L403-L424`
- `[L2 service]` `com.shy.db.service.impl.ActivityResourceServiceImpl#getResourceGroupById(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L620-L626`
- `[L2 service]` `com.shy.db.service.impl.ActivityServiceImpl#getByIdAndShId(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L887-L893`（条件：`L126 if (group.getActivityId() != null)`）
- `[L2 service]` `com.shy.db.service.impl.ActivityResourceServiceImpl#getResourceById(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L611-L618`（条件：`L129 if (group.getResourceId() != null)`）
- `[L2 service]` `com.shy.db.service.impl.ActivityResourceServiceImpl#getUserCountByGroupId(java.lang.Integer)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L437-L442`（条件：`L406 if (group.getSeatNum() != null)`）
- `[L2 service]` `com.shy.db.service.impl.ActivityResourceServiceImpl#getUsersByGroupId(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L1059-L1072`（条件：`L413 if (group.getDeleted() != null && group.getDeleted())`）
- `[L2 service]` `com.shy.db.service.impl.ActivityResourceServiceImpl#deleteResourceUsers(java.util.List)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L426-L435`（条件：`L417 if (userList != null && userList.size() > 0)`）
- `[L3 service]` `com.shy.db.service.impl.ActivityTagServiceImpl#setTagInfo(java.util.List)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L237-L265`（条件：`L413 if (group.getDeleted() != null && group.getDeleted())`）
- `[L4 service]` `com.shy.db.service.impl.ActivityTagServiceImpl#getSignUserTagBySignUserIds(java.util.List)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L354-L356`（条件：`L413 if (group.getDeleted() != null && group.getDeleted())`）
- `[L4 service]` `com.shy.db.service.impl.ActivityTagServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L307-L315`（条件：`L413 if (group.getDeleted() != null && group.getDeleted())`）
- `[L4 other]` `com.shy.db.spi.activity.TagInfoInclude#selfSignUserId()` → `xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/TagInfoInclude.java#L12-L12`（条件：`L413 if (group.getDeleted() != null && group.getDeleted())`）
- `[L4 other]` `com.shy.db.spi.activity.TagInfoInclude#putTagIds(java.util.List)` → `xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/TagInfoInclude.java#L14-L14`（条件：`L413 if (group.getDeleted() != null && group.getDeleted())`）
- `[L4 other]` `com.shy.db.spi.activity.TagInfoInclude#putTagName(java.lang.String)` → `xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/TagInfoInclude.java#L16-L16`（条件：`L258 if (tagId == null)`）
- `[L5 service]` `com.shy.db.service.impl.ActivityTagServiceImpl#getSignUserTagBySignUserIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L358-L365`（条件：`L413 if (group.getDeleted() != null && group.getDeleted())`）
