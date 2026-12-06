# `POST /admin/user_apply_config/updateApplyEnable` — 修改入会申请类型

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `acdbc442809df8dc` |
| 声明路径模板 | `/admin/user_apply_config/updateApplyEnable` |
| 解析后路径 | `/admin/user_apply_config/updateApplyEnable` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminMemberApplyConfigController#updateApplyType(java.lang.Integer,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberApplyConfigController.java#L131-L136` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：6） |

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
| `queryOrForm` | `id` | `java.lang.Integer` | 是 | - |  |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端 POST /admin/user_apply_config/updateApplyEnable，按 id 切换入会申请类型启停。需 admin 主体 Bearer 令牌鉴权，@RequestShId 注入租户 shId、@RequestParam id 必填；服务层 @Transactional 内按 shId 选择 selectByPrimaryKey 或 selectByPrimaryKeyWithTenant 读取 xhy_member_apply_type，未找到抛 447，随后翻转 enable 并 updateByPrimaryKeySelective 写回；practitionerType==0 时再统计启用类型数决定 accessMemberType，调用 updateGlobalConfig 更新 xhy_global_config，最后返回 200/0。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 控制器通过 @RequestShId 取 shId、@RequestParam 接收必填 id，调用 userApplyConfigService.updateApplyEnable(id, shId) | AdminMemberApplyConfigController.updateApplyType | 进入服务层；缺 id 或类型错误由 GlobeExceptionHandler 转 443/445 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberApplyConfigController.java#L133-L134` |
| 2 | 无条件（前置校验通过后执行） | 按 shId 是否为空选择 memberApplyTypeMapper.selectByPrimaryKey(id) 或 memberApplyTypeMapper.selectByPrimaryKeyWithTenant(id, shId) 读取 xhy_member_apply_type | xhy_member_apply_type | 得到 applyType（可能为 null） | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L357-L359` |
| 3 | 仅在 L360 if (applyType == null) 成立时触发 | 抛出 ValidateException“未找到申请类型！” | UserApplyConfigServiceImpl.updateApplyEnable | 返回 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L360-L361` |
| 4 | 无条件（前置校验通过后执行） | applyType.setEnable(!applyType.getEnable()) 并 setUpdateTime 后调用 memberApplyTypeMapper.updateByPrimaryKeySelective(applyType) 更新 xhy_member_apply_type | xhy_member_apply_type | 启停状态取反落库 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L363-L365` |
| 5 | 仅在 L367 if (applyType.getPractitionerType() == 0) 成立时触发 | 调用 memberApplyTypeMapper.selectByExample(example) 查询启用中的默认申请类型，按条数决定 accessMemberType（0 条取 4，1 条取 memberType，多条取 3） | xhy_member_apply_type | 得到 accessMemberType 并构造 XhyGlobalConfig(id=applyType.shId) | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L372-L382` |
| 6 | 仅在 L367 if (applyType.getPractitionerType() == 0) 成立时触发 | 调用 chamberConfigService.updateGlobalConfig(applyConfig) | ChamberConfigServiceImpl.updateGlobalConfig | 进入全局配置更新，设置 updateTime 后按分支写 xhy_global_config | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L384` |
| 7 | 仅在 L192 else !(updateArrearsDays) 成立时触发 | globalConfigMapper.updateByPrimaryKeySelective(globalConfig) 按非空字段更新 xhy_global_config 的 accessMemberType | xhy_global_config | 全局配置落库（updateArrearsDays=false 的实际分支） | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L191-L198` |
| 8 | 无条件（前置校验通过后执行） | 控制器返回 ResponseUtil.ok() | ResponseUtil | 返回 HTTP 200、业务码 0 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberApplyConfigController.java#L135` |

### 5.2 副作用汇总

- **transaction** `UserApplyConfigServiceImpl.updateApplyEnable`：@Transactional(rollbackFor = Exception.class) 覆盖申请类型启停与全局配置更新（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L355`）
- **db_write** `xhy_member_apply_type`：memberApplyTypeMapper.updateByPrimaryKeySelective(applyType) 取反 enable 并写 update_time（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L365`）
- **db_write** `xhy_global_config`：updateGlobalConfig 内：L192 if 分支 globalConfigMapper.updateByPrimaryKeySelectiveForce(globalConfig,Collections.singletonList("memberFeeArrearsDays"))；本接口实际走 L192 else 分支 globalConfigMapper.updateByPrimaryKeySelective(globalConfig)（`xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L194`, `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L197`）
- **redis** `Constants.PC_WEB_NAVIGATION + globalConfig.getId() + ":" / Constants.ARTICLE_NEW_FLAG + globalConfig.getId()`：updateGlobalConfig 在 branchColumnConfig 非空或 applyTypeConfig 非空时 redisUtil.batchDel 清空 PC 导航缓存，articleNewFlag 非空时 redisUtil.del 删除文章新标记；本接口新建的 XhyGlobalConfig 这些字段为 null，推断不触发（`xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L201-L206`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L112-L125`）

### 5.3 边界条件与异常分支

- 缺少必填 @RequestParam id → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- id 为空白串（非 String 参数转 null）或类型转换失败 → 返回 HTTP 200、业务码 445（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @RequestShId 上下文注入缺失（NoAuthorityException） → 返回 HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- applyType == null（id 不存在或不属于当前租户） → 返回 HTTP 200、业务码 447，ValidateException“未找到申请类型！”（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L360-L361`）
- updateGlobalConfig 收到 memberFeeArrearsDaysSet=true 且 memberFeeArrearsDays 为负或大于 3650（本接口构造对象未设置该字段，实际不命中） → 返回 HTTP 200、业务码 447，ValidateException“允许欠费时长须为 0 到 3650 的整数，留空表示不启用”（`xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L214-L215`）

### 5.4 静态不可判定 / 待核实项

- selectByPrimaryKeyWithTenant 的租户过滤 SQL 未在 digest 中展开，无法确认其具体查询条件。
- Redis 缓存清理分支依赖 globalConfig 字段，本接口新建对象相关字段均为 null，推断不会触发但未经运行时验证。
- updateArrearsDays=true 的 updateByPrimaryKeySelectiveForce 分支在本接口路径不可达，仅可能由其它调用方使用。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_member_apply_type` | 无条件 | `memberApplyTypeMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L358` |
| `read` (SELECT) | `xhy_member_apply_type` | 无条件 | `memberApplyTypeMapper.selectByPrimaryKeyWithTenant(id,shId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L359` |
| `write` (DML) | `xhy_member_apply_type` | 无条件 | `memberApplyTypeMapper.updateByPrimaryKeySelective(applyType)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L365` |
| `read` (SELECT) | `xhy_member_apply_type` | L367 if (applyType.getPractitionerType() == 0) | `memberApplyTypeMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L375` |
| `write` (DML) | `xhy_global_config` | L192 if (updateArrearsDays) | `globalConfigMapper.updateByPrimaryKeySelectiveForce(globalConfig,Collections.singletonList("memberFeeArrearsDays"))` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L194` |
| `write` (DML) | `xhy_global_config` | L192 else !(updateArrearsDays) | `globalConfigMapper.updateByPrimaryKeySelective(globalConfig)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L197` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L360 if (applyType == null) | `new ValidateException("未找到申请类型！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L361` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L214 if (days < 0 \|\| days > MEMBER_FEE_ARREARS_DAYS_MAX) | `new ValidateException("允许欠费时长须为 0 到 3650 的整数，留空表示不启用")` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L215` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L355`)
- **事件 / Redis / MQ 交互**：`batchDel` (`xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L203`); `del` (`xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L206`); `execute` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L112`); `scan` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L117`); `delete` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L125`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L128`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L128`); `delete` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L95`); `delete` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L97`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L101`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminMemberApplyConfigController#updateApplyType(java.lang.Integer,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberApplyConfigController.java#L131-L136`
- `[L1 service]` `com.shy.db.service.impl.UserApplyConfigServiceImpl#updateApplyEnable(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L354-L386`
- `[L2 service]` `com.shy.db.service.impl.ChamberConfigServiceImpl#updateGlobalConfig(com.shy.db.entity.XhyGlobalConfig)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L185-L208`（条件：`L367 if (applyType.getPractitionerType() == 0)`）
- `[L3 service]` `com.shy.db.service.impl.ChamberConfigServiceImpl#validateMemberFeeArrearsDays(java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L210-L217`（条件：`L188 if (updateArrearsDays)`）
- `[L3 other]` `com.shy.common.util.RedisUtil#batchDel(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L106-L130`（条件：`L201 if (StrUtil.isNotBlank(globalConfig.getBranchColumnConfig()) || globalConfig.getApplyTypeConfig() != nul...)`）
- `[L3 other]` `com.shy.common.util.RedisUtil#del(java.lang.String[])` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L84-L104`（条件：`L205 if (globalConfig.getArticleNewFlag() != null)`）
