# `POST /admin/commonMenu/config` — saveConfig

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `334cd8fa6daeb09b` |
| 声明路径模板 | `/admin/commonMenu/config` |
| 解析后路径 | `/admin/commonMenu/config` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminCommonMenuController#saveConfig(com.shy.db.vo.CommonMenuConfigVo.SaveRequest,java.lang.Integer,com.shy.common.auth.entity.XhyPrincipal)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminCommonMenuController.java#L29-L41` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：11） |

> Javadoc: 全量替换清单；空数组合法，不自动授予任何角色。

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 80 | `paramInjection` | `param.login-info` | 服务端向标注 @LoginInfo 的 XhyPrincipal 形参注入完整登录主体（含 id、shId、username、mobile、adminBranch、isAdmin、userId、memberId、offerId、companyId、isMember、principalType[1=ADMIN/2=USER/3=LOGIN/5=COMPANY]），调用方无需传参；正常非白名单接口未登录由安全链拦 401。 |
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
| `body` | `request` | `com.shy.db.vo.CommonMenuConfigVo.SaveRequest` | 是 | - |  |

#### 请求对象展开：`request` (`com.shy.db.vo.CommonMenuConfigVo.SaveRequest`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `shId` | `java.lang.Integer` | 否 | - |  |
| `routeIds` | `java.util.List<java.lang.Integer>` | 否 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |
| `principal` | `auth.loginInfo` | 是 | `com.shy.common.auth.entity.XhyPrincipal` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `443` | `application/json` | `json` |  |
| `return` | 200 | `426` | `application/json` | `json` |  |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：协会常用菜单配置全量保存接口（POST /admin/commonMenu/config），需管理端登录身份，且仅 principalType=1、adminBranch=0、isAdmin>1 的账号可配置。控制器先校验请求体与配置权限，服务层去重后读取 xhy_global_config 历史清单，并基于 zp_chamber、xhy_route_package、xhy_route 计算候选菜单、逐个校验选中 id，最后在写库事务中全量替换 xhy_global_config 的常用菜单 id 清单，不创建权限节点也不修改角色授权。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 管理端 Bearer 令牌鉴权，经 @RequestShId 注入登录租户 shId、@LoginInfo 注入 XhyPrincipal；控制器校验 request 或 routeIds 为 null 时直接 ResponseUtil.badArgument()。 | /admin/commonMenu/config, CommonMenuConfigVo.SaveRequest | 请求体缺失返回 HTTP 200、业务码 443，不再进入服务层。 | `xhy-api/src/main/java/com/shy/admin/controller/AdminCommonMenuController.java#L29-L36`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85` |
| 2 | 无条件（前置校验通过后执行） | canConfigure 校验 principalType==1、shId>0、adminBranch==0、isAdmin>1，不满足时直接返回 ResponseUtil.noResource()。 | XhyPrincipal, canConfigure | 无配置权限账号返回 HTTP 200、业务码 426。 | `xhy-api/src/main/java/com/shy/admin/controller/AdminCommonMenuController.java#L37-L39`, `xhy-api/src/main/java/com/shy/admin/controller/AdminCommonMenuController.java#L48-L53` |
| 3 | 无条件（前置校验通过后执行） | 在 @DataSource(DataSourceType.WRITE) 与 @Transactional(rollbackFor=Exception.class) 下校验 shId 为空/<=0 或 routeIds 为 null 抛 BizException(443)，元素含 null/<=0 抛 BizException(445)。 | saveConfig, DataSourceType.WRITE | 参数非法返回 HTTP 200、业务码 443 或 445。 | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/ChamberCommonMenuServiceImpl.java#L66-L74` |
| 4 | 无条件（前置校验通过后执行） | 用 LinkedHashSet 去重得到 selected；selectedIds 执行 globalConfigMapper.selectByPrimaryKey(shId) 读取 xhy_global_config 取既有常用菜单清单，配置缺失时抛 BizException(445)。 | xhy_global_config | 得到去重后的选中清单与历史清单。 | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/ChamberCommonMenuServiceImpl.java#L76-L77`, `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/ChamberCommonMenuServiceImpl.java#L108-L113` |
| 5 | 无条件（前置校验通过后执行） | sourceCatalog 依次执行 chamberMapper.selectByPrimaryKey(shId) 读 zp_chamber、routePackageMapper.selectByExample(example) 读 xhy_route_package、routeMapper.selectByExample(example) 读 xhy_route，按 routeType=1、未删除、非旧常用节点与合法父级筛选候选。 | xhy_global_config, xhy_route, xhy_route_package | 得到 id 到 XhyRoute 的候选来源目录，用于合法性校验。 | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminRouteQueryServiceImpl.java#L49-L60`, `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminRouteQueryServiceImpl.java#L80-L87` |
| 6 | 仅在 L80 if (!sources.containsKey(id) && !previous.contains(id)) 成立时触发 | 遍历 selected 逐项校验：选中 id 既不在候选来源目录也不在历史清单中时抛 BizException(445)。 | selected, sources | 返回 HTTP 200、业务码 445（菜单已不可用，请重新选择）。 | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/ChamberCommonMenuServiceImpl.java#L79-L82` |
| 7 | 无条件（前置校验通过后执行） | 执行 globalConfigMapper.updateCommonMenuRouteIds(shId,JsonUtils.objectToJson(selected)) 在事务内全量替换 xhy_global_config 的常用菜单路由 id 清单，并组装 CommonMenuConfigVo 返回。 | xhy_global_config, CommonMenuConfigVo | 事务提交后返回 configured=true、selectedRouteIds，HTTP 200、业务码 0。 | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/ChamberCommonMenuServiceImpl.java#L85-L90`, `xhy-biz/xhy-biz-chamber/src/main/resources/com/shy/db/dao/XhyGlobalConfigMapper.xml#L49-54` |

### 5.2 副作用汇总

- **db_write** `xhy_global_config`：全量替换常用菜单清单：globalConfigMapper.updateCommonMenuRouteIds(shId,JsonUtils.objectToJson(selected))（`xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/ChamberCommonMenuServiceImpl.java#L86`, `xhy-biz/xhy-biz-chamber/src/main/resources/com/shy/db/dao/XhyGlobalConfigMapper.xml#L49-54`）
- **transaction** `xhy_global_config`：@DataSource(DataSourceType.WRITE) 与 @Transactional(rollbackFor=Exception.class) 包裹读校验与清单更新（`xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/ChamberCommonMenuServiceImpl.java#L67-L68`）

### 5.3 边界条件与异常分支

- request 为 null 或 request.routeIds 为 null → 返回 HTTP 200、业务码 443（ResponseUtil.badArgument）。（`xhy-api/src/main/java/com/shy/admin/controller/AdminCommonMenuController.java#L34-L36`）
- 当前账号不满足 canConfigure（principalType/adminBranch/isAdmin 不达标） → 返回 HTTP 200、业务码 426（ResponseUtil.noResource）。（`xhy-api/src/main/java/com/shy/admin/controller/AdminCommonMenuController.java#L37-L39`, `xhy-api/src/main/java/com/shy/admin/controller/AdminCommonMenuController.java#L48-L53`）
- 服务层 shId 为空/<=0 或 routeIds 为 null → 返回 HTTP 200、业务码 443（参数不对）。（`xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/ChamberCommonMenuServiceImpl.java#L70-L72`）
- 选中 routeIds 元素含 null 或 <=0 → 返回 HTTP 200、业务码 445（菜单已不可用，请重新选择）。（`xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/ChamberCommonMenuServiceImpl.java#L73-L75`）
- 选中 id 既不在候选来源目录也不在历史清单中 → 返回 HTTP 200、业务码 445（菜单已不可用，请重新选择）。（`xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/ChamberCommonMenuServiceImpl.java#L79-L82`）
- xhy_global_config 无对应记录或 commonMenuRouteIds 为 null → 返回 HTTP 200、业务码 445（常用菜单配置异常，请联系管理员核对）。（`xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/ChamberCommonMenuServiceImpl.java#L109-L112`）

### 5.4 静态不可判定 / 待核实项

- AdminRoleRouteRuleSupport.isCommonRoute 依赖的 COMMON_PARENT_PATH 常量值未在 digest 给出，旧常用节点过滤边界未知。
- getAvailableRoutesByShId 未展示 zp_chamber 为空时的空值保护，协会不存在时行为不确定。
- saveConfig 只保存原菜单 ID，该配置被客户端或其它接口如何消费未在 digest 中出现。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (UPDATE) | `xhy_global_config` | 无条件 | `globalConfigMapper.updateCommonMenuRouteIds(shId,JsonUtils.objectToJson(selected))` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/ChamberCommonMenuServiceImpl.java#L86` / XML `xhy-biz/xhy-biz-chamber/src/main/resources/com/shy/db/dao/XhyGlobalConfigMapper.xml#L49-54` |
| `read` (SELECT) | `xhy_global_config` | 无条件 | `globalConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/ChamberCommonMenuServiceImpl.java#L109` |
| `read` (SELECT) | `xhy_route` | 无条件 | `routeMapper.selectByExample(example)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminRouteQueryServiceImpl.java#L39` |
| `read` (SELECT) | `xhy_route` | 无条件 | `routeMapper.selectByExample(example)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminRouteQueryServiceImpl.java#L60` |
| `read` (SELECT) | `zp_chamber` | 无条件 | `chamberMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L112` |
| `read` (SELECT) | `xhy_route_package` | 无条件 | `routePackageMapper.selectByExample(example)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminRouteQueryServiceImpl.java#L87` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `com.shy.common.exception.BizException` | `-` | L70 if (shId == null \|\| shId <= 0 \|\| routeIds == null) | `new BizException(443,"参数不对")` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/ChamberCommonMenuServiceImpl.java#L71` |
| `com.shy.common.exception.BizException` | `-` | L73 if (routeIds.stream().anyMatch(id -> id == null \|\| id <= 0)) | `new BizException(445,"菜单已不可用，请重新选择")` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/ChamberCommonMenuServiceImpl.java#L74` |
| `com.shy.common.exception.BizException` | `-` | L80 if (!sources.containsKey(id) && !previous.contains(id)) | `new BizException(445,"菜单已不可用，请重新选择")` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/ChamberCommonMenuServiceImpl.java#L81` |
| `com.shy.common.exception.BizException` | `-` | L110 if (config == null \|\| config.getCommonMenuRouteIds() == null) | `new BizException(445,"常用菜单配置异常，请联系管理员核对")` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/ChamberCommonMenuServiceImpl.java#L111` |

- **事务/异步/数据源/缓存**：`@DataSource` (`xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/ChamberCommonMenuServiceImpl.java#L67`), `@Transactional` (`xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/ChamberCommonMenuServiceImpl.java#L68`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminCommonMenuController#saveConfig(com.shy.db.vo.CommonMenuConfigVo.SaveRequest,java.lang.Integer,com.shy.common.auth.entity.XhyPrincipal)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminCommonMenuController.java#L29-L41`
- `[L1 controller]` `com.shy.admin.controller.AdminCommonMenuController#canConfigure(com.shy.common.auth.entity.XhyPrincipal)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminCommonMenuController.java#L48-L53`
- `[L1 service]` `com.shy.db.service.impl.ChamberCommonMenuServiceImpl#saveConfig(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/ChamberCommonMenuServiceImpl.java#L66-L91`
- `[L2 service]` `com.shy.db.service.impl.ChamberCommonMenuServiceImpl#selectedIds(java.lang.Integer)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/ChamberCommonMenuServiceImpl.java#L108-L114`
- `[L2 service]` `com.shy.db.service.impl.ChamberCommonMenuServiceImpl#sourceCatalog(java.lang.Integer)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/ChamberCommonMenuServiceImpl.java#L116-L133`
- `[L3 service]` `com.shy.db.service.impl.AdminRouteQueryServiceImpl#getRoutesByShId(java.lang.Integer)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminRouteQueryServiceImpl.java#L42-L47`
- `[L3 service]` `com.shy.db.service.impl.AdminRouteQueryServiceImpl#getRoutesByIds(java.util.List)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminRouteQueryServiceImpl.java#L32-L40`
- `[L3 component]` `com.shy.db.service.support.AdminRoleRouteRuleSupport#isCommonRoute(com.shy.db.entity.XhyRoute)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/support/AdminRoleRouteRuleSupport.java#L28-L36`
- `[L4 service]` `com.shy.db.service.impl.AdminRouteQueryServiceImpl#getAvailableRoutesByShId(java.lang.Integer)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminRouteQueryServiceImpl.java#L49-L65`
- `[L5 service]` `com.shy.db.service.impl.ChamberServiceImpl#findById(java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L110-L113`
- `[L5 service]` `com.shy.db.service.impl.AdminRouteQueryServiceImpl#getRouteIdsByPackageIds(java.lang.String)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminRouteQueryServiceImpl.java#L80-L93`
