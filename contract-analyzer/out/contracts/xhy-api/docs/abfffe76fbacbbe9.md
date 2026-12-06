# `POST /admin/role/updateRole` — 修改会员角色名称

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `abfffe76fbacbbe9` |
| 声明路径模板 | `/admin/role/updateRole` |
| 解析后路径 | `/admin/role/updateRole` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminRoleController#updateRole(java.util.List,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminRoleController.java#L84-L89` |
| 行为复杂度 | `BRANCHED`（调用闭包方法数：2） |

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
| `body` | `roles` | `java.util.List<com.shy.db.entity.ZpRole>` | 是 | - |  |

#### 请求对象展开：`roles` (`java.util.List`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `[].id` | `java.lang.Integer` | 否 | - |  |
| `[].shId` | `java.lang.Integer` | 否 | - | 商会id，通用角色id为0 |
| `[].roleName` | `java.lang.String` | 否 | - | 角色 |
| `[].roleCode` | `java.lang.Integer` | 否 | - |  |
| `[].sortOrder` | `java.lang.Integer` | 否 | - | 排序号 |
| `[].isExtend` | `java.lang.Boolean` | 否 | - | 是否是商会自己扩展的 |
| `[].memberModel` | `java.lang.Integer` | 否 | - | 会员模式 1固定期限 2动态会费 3 自然年模式 |
| `[].hasPhone` | `java.lang.Boolean` | 否 | - | 角色是否有手机号 |
| `[].createTime` | `java.util.Date` | 否 | - |  |
| `[].updateTime` | `java.util.Date` | 否 | - |  |
| `[].deleted` | `java.lang.Boolean` | 否 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端修改会员角色名称接口，POST /admin/role/updateRole，请求体为 ZpRole 列表并经 @RequestShId 注入当前租户 shId。需通过 Bearer 令牌认证与管理端主体类型校验；服务层在 roles 为空或 shId 为空时不做事直接返回，随后校验 roleId 集合完整性与归属（不满足抛 ValidateException，业务码 447），最后 roleMapper.batchUpdateSelective 批量写 zp_role 并返回业务码 0。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 仅在 roles == null \|\| roles.isEmpty() \|\| shId == null 成立时触发 | 进入 RoleServiceImpl.batchUpdateRoles(roles, shId) 后先做入参守卫判断，条件成立直接 return，不查询也不写库。 | RoleServiceImpl.batchUpdateRoles | 方法提前返回，controller 仍返回业务码 0 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L158-L162` |
| 2 | 仅在 L169 if (roleIds.size() != roles.size()) 成立时触发 | 先收集 roles 中非空 id 并去重得到 roleIds，数量与 roles 不一致（含 null 或重复 id）时抛 ValidateException("角色不存在或不属于当前协会！")。 | roleIds, ValidateException | 返回 HTTP 200、业务码 447，提示“角色不存在或不属于当前协会！” | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L164-L170`, `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L170` |
| 3 | 无条件（roleId 集合校验通过后执行） | 构造 ZPExample 按 shId、deleted=0、id IN roleIds 条件执行 roleMapper.selectByExample(example)，读取 zp_role。 | zp_role, roleMapper.selectByExample(example) | 得到当前租户下真实存在的角色 id 集合 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L172-L177`, `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L177` |
| 4 | 仅在 L180 if (existRoleIds.size() != roleIds.size()) 成立时触发 | 比对查询结果 existRoleIds 与请求 roleIds，数量不一致（角色不存在、已删除或不属于当前 shId）时抛 ValidateException("角色不存在或不属于当前协会！")。 | existRoleIds, ValidateException | 返回 HTTP 200、业务码 447，不执行更新 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L180-L181` |
| 5 | 无条件（两项校验均通过后执行） | roles.forEach(role -> role.setShId(shId)) 强制回填租户后，执行 roleMapper.batchUpdateSelective(roles) 批量更新 zp_role。 | zp_role, roleMapper.batchUpdateSelective(roles) | 角色记录批量更新落库 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L183-L184` |
| 6 | 无条件（服务方法返回后执行） | controller 调用 ResponseUtil.ok() 返回统一成功响应。 | ResponseUtil.ok | 返回 HTTP 200、业务码 0 | `xhy-api/src/main/java/com/shy/admin/controller/AdminRoleController.java#L86-L89`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **db_write** `zp_role`：roleMapper.batchUpdateSelective(roles) 批量更新角色记录，shId 被强制回填为上下文租户（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L184`）

### 5.3 边界条件与异常分支

- roles 中存在 id 为 null 或重复 id，导致 roleIds.size() != roles.size() → 返回 HTTP 200、业务码 447，提示“角色不存在或不属于当前协会！”（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L170`）
- 请求中的角色 id 不存在、已逻辑删除或不属于当前 shId → 返回 HTTP 200、业务码 447，提示“角色不存在或不属于当前协会！”（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L181`）
- roles 为 null/空列表或 shId 为 null → 服务方法直接返回，无任何写库，HTTP 200、业务码 0（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L160-L162`）
- @RequestShId 上下文注入缺失（NoAuthorityException） → 返回 HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）

### 5.4 静态不可判定 / 待核实项

- batchUpdateSelective 的具体 XML（更新列、where 条件）未在闭包中给出。
- 两次校验与批量更新之间无事务/无锁，并发修改时更新范围可能变化。
- roles 中的 shId 会被强制覆盖为上下文租户，客户端传入的 shId 被忽略。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_role` | 无条件 | `roleMapper.selectByExample(example)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L177` |
| `write` (DML) | `zp_role` | 无条件 | `roleMapper.batchUpdateSelective(roles)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L184` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L169 if (roleIds.size() != roles.size()) | `new ValidateException("角色不存在或不属于当前协会！")` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L170` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L180 if (existRoleIds.size() != roleIds.size()) | `new ValidateException("角色不存在或不属于当前协会！")` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L181` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminRoleController#updateRole(java.util.List,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminRoleController.java#L84-L89`
- `[L1 service]` `com.shy.db.service.impl.RoleServiceImpl#batchUpdateRoles(java.util.List,java.lang.Integer)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L158-L185`
