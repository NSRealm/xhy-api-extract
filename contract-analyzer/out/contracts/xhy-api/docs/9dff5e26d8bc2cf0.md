# `GET /minaAdmin/supplyDemand/list` — 供求列表

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `9dff5e26d8bc2cf0` |
| 声明路径模板 | `/minaAdmin/supplyDemand/list` |
| 解析后路径 | `/minaAdmin/supplyDemand/list` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.minaAdmin.controller.MinaSupplyDemandController#list(java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Boolean,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaSupplyDemandController.java#L39-L57` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：4） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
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
| `query` | `shId` | `java.lang.Integer` | 否 | - |  |
| `query` | `keyWord` | `java.lang.String` | 否 | - |  |
| `query` | `page` | `java.lang.Integer` | 否 | `1` |  |
| `query` | `size` | `java.lang.Integer` | 否 | `10` |  |
| `query` | `audit` | `java.lang.Integer` | 否 | - |  |
| `query` | `online` | `java.lang.Integer` | 否 | - |  |
| `query` | `type` | `java.lang.Integer` | 否 | - |  |
| `query` | `expireStatus` | `java.lang.Boolean` | 否 | - |  |
| `query` | `tags` | `java.lang.Integer` | 否 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `445` | `application/json` | `json` |  |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "object",
  "properties": {
    "errno": {
      "const": 445
    },
    "errmsg": {
      "const": "参数值不对"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端供求列表查询接口（GET /minaAdmin/supplyDemand/list），需管理端 Bearer 认证，并受全局 IP+URI 频控、请求签名校验与非 String 参数空白串转 null 规则约束。先校验 shId 非空（为空返回业务码 445），再由 findByShId 按租户/关键词/类型/审核/上下线/过期状态分页查询 zp_supply_demand（tagId 非空时先查 zp_supply_demand_tag 关联），对 viewDisplay 为空的记录批量回填 viewCount 写库。最后分别统计供应与需求数量，返回 total、list、supplyCount、demandCount。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（进入方法即执行） | 校验 shId；为 null 时调用 ResponseUtil.badArgumentValue() 返回业务码 445，不再执行查询。 | MinaSupplyDemandController#list, shId | shId 为空返回 HTTP 200、业务码 445；非空继续查询 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaSupplyDemandController.java#L43-L45` |
| 2 | 仅在 L119 if (tagId != null) 成立时触发 | 调用 demandTagMapper.selectByExample(tagExample) 按 shId+supplyTagId 查询 zp_supply_demand_tag 并取 supplyDemandId 集合；集合为空则直接返回空列表。 | zp_supply_demand_tag, demandTagMapper.selectByExample | 得到关联供求 id 列表用于主查询 andIn("id",...)；为空则提前返回空列表 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L119-L126`, `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L66` |
| 3 | 无条件（前置校验通过后执行） | 构建 ZPExample（shId、deleted=false，按需叠加 audit/online/type/expireStatus/keyWord 条件），调用 supplyDemandMapper.selectByExample(example) 分页查询 zp_supply_demand。 | zp_supply_demand | 返回命中的供求记录列表（PageHelper 分页） | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L128-L131` |
| 4 | 仅在 L133 if (!collect.isEmpty()) 成立时触发 | 对 viewDisplay 为 null 的记录回填 viewCount，调用 supplyDemandMapper.batchUpdateSelective(collect) 批量更新 zp_supply_demand 的 view_display。 | zp_supply_demand | view_display 为空的记录被批量持久化后返回 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L134-L136` |
| 5 | 无条件（前置校验通过后执行） | 分别调用 supplyDemandMapper.selectCountByExample(example) 统计 type=1 供应与 type=0 需求的 zp_supply_demand 数量。 | zp_supply_demand | 得到 supplyCount 与 demandCount | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L363`, `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaSupplyDemandController.java#L47-L48` |
| 6 | 无条件（前置校验通过后执行） | 组装 total（PageInfo.of(demands).getTotal()）、list、supplyCount、demandCount 到 Map，调用 ResponseUtil.ok(vo) 返回。 | 响应体 Map | HTTP 200、业务码 0，返回分页供求列表与两类数量 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaSupplyDemandController.java#L50-L56`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **db_write** `zp_supply_demand`：supplyDemandMapper.batchUpdateSelective(collect) 批量回填 zp_supply_demand.view_display（仅当存在 viewDisplay 为 null 的记录）（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L136`）
- **other** `写库数据源 DataSourceType.WRITE`：findByShId 标注 @DataSource(DataSourceType.WRITE)，查询与批量更新均路由到写库数据源（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L91`）

### 5.3 边界条件与异常分支

- shId 参数为 null → 返回 HTTP 200、业务码 445（ResponseUtil.badArgumentValue()），不执行任何查询（`xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaSupplyDemandController.java#L43-L45`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- query 参数类型转换或绑定失败（MethodArgumentTypeMismatchException） → 返回 HTTP 200、业务码 445（GlobeExceptionHandler 统一映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- tagId 非空但 zp_supply_demand_tag 无匹配记录（supplyDemandIds 为空） → findByShId 提前返回空列表；接口仍返回 HTTP 200、业务码 0，list 为空而 supplyCount/demandCount 照常统计（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L122-L124`）

### 5.4 静态不可判定 / 待核实项

- batchUpdateSelective 的动态 SQL 列范围与影响行数未在切片中展开。
- PageHelper 对 page/size 越界的处理及 PageInfo.of 的 total 计算由插件决定，未静态展示。
- keyWord 以 %kw% 直接拼入 title/user_name like 条件，特殊字符转义行为未展示。
- expireStatus=true 取 expireTime<=now、false 取 >=now，恰好等于当前时间的记录归属未明示。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_supply_demand` | 无条件 | `supplyDemandMapper.selectByExample(example)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L131` |
| `write` (DML) | `zp_supply_demand` | L133 if (!collect.isEmpty()) | `supplyDemandMapper.batchUpdateSelective(collect)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L136` |
| `read` (SELECT) | `zp_supply_demand` | 无条件 | `supplyDemandMapper.selectCountByExample(example)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L363` |
| `read` (SELECT) | `zp_supply_demand_tag` | L119 if (tagId != null) | `demandTagMapper.selectByExample(tagExample)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L66` |

- **事务/异步/数据源/缓存**：`@DataSource` (`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L91`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.minaAdmin.controller.MinaSupplyDemandController#list(java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Boolean,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaSupplyDemandController.java#L39-L57`
- `[L1 service]` `com.shy.db.service.impl.SupplyDemandServiceImpl#findByShId(java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Boolean,java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L91-L139`
- `[L1 service]` `com.shy.db.service.impl.SupplyDemandServiceImpl#countByShIdAndType(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L358-L364`
- `[L2 service]` `com.shy.db.service.impl.SupplyDemandTagServiceImpl#getSdTagsByTagId(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L61-L67`（条件：`L119 if (tagId != null)`）
