# `GET /info/server/website/getSiteByShIds` — 根据shIds获取客户域名站点列表

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-info-service` (`xhy-info-service`, 端口 `8096`) |
| 路由 ID | `bbbcddf9aaa3e468` |
| 声明路径模板 | `/info/server/website/getSiteByShIds` |
| 解析后路径 | `/info/server/website/getSiteByShIds` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.info.server.InfoServer#getSiteByShIds(java.util.List)` |
| 声明返回类型 | `java.util.Map<java.lang.Integer,java.util.List<com.info.entity.bo.XhyWebDomainSiteBo>>` |
| 源码位置 | `xhy-info-service/src/main/java/com/info/server/InfoServer.java#L281-L285` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：3） |
| 内部 Feign 调用方 | `InfoClient.getSiteByShIds(java.util.List)` |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 1 | `authentication` | `auth.ignore-path` | 命中白名单的请求不进入 Spring Security 过滤链，不需要 Authorization，也不做管理端主体类型校验；即使带了令牌也不会被解析到 SecurityContext。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 155 | `tenant` | `tenant.info-set-sharding` | xhy-info-service 通过 ShardingSphere 对逻辑表 xhy_info_set 按 sh_id 做物理分表（租户 500 独占 xhy_info_set_500，其余租户共用 xhy_info_set_0），不提供自动行级租户隔离。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `query` | `shIds` | `java.util.List<java.lang.Integer>` | 是 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `-` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "object",
  "additionalProperties": true
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：内部服务端免认证 GET 接口（/info/server/website/getSiteByShIds），根据 shIds 批量查询未删除的域名站点列表，并按 shId 分组为 Map 返回。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 请求路径匹配 /**/server/**（跳过认证与主体校验）且 shIds 成功绑定为 List<Integer> | 接收 GET 请求并绑定必填查询参数 shIds，调用 wbDomainSiteService.getSiteByShIds(shIds) | InfoServer.getSiteByShIds, WbDomainSiteServiceImpl.getSiteByShIds | 进入 Service 层批量查询站点 | `xhy-info-service/src/main/java/com/info/server/InfoServer.java#L281-L284` |
| 2 | 进入 WbDomainSiteServiceImpl.getSiteByShIds 及 XhyWebDomainSiteDaoImpl.getSitesByShIds | 调用 domainSiteDao.getSitesByShIds(shIds)，使用 LambdaQueryWrapper<XhyWebDomainSite> 过滤 shId IN shIds 且 deleted = false，执行 this.selectList(wrapper) | XhyWebDomainSite | 获得未删除的站点列表 List<XhyWebDomainSiteBo> | `xhy-info-service/src/main/java/com/info/service/impl/WbDomainSiteServiceImpl.java#L274`, `xhy-info-service/src/main/java/com/info/dao/impl/XhyWebDomainSiteDaoImpl.java#L40-L44` |
| 3 | domainSiteDao.getSitesByShIds 返回列表后 | 在内存中按 XhyWebDomainSiteBo::getShId 对查询结果执行 Collectors.groupingBy 分组 | XhyWebDomainSiteBo | 返回 Map<Integer, List<XhyWebDomainSiteBo>>（HTTP 200 JSON） | `xhy-info-service/src/main/java/com/info/service/impl/WbDomainSiteServiceImpl.java#L275` |

### 5.3 边界条件与异常分支

- 缺少必填查询参数 shIds，或空白字符串被解析器转为 null → 触发 MissingServletRequestParameterException，由 GlobeExceptionHandler 处理并返回 HTTP 200、业务码 443（JSON）（`xhy-info-service/src/main/java/com/info/server/InfoServer.java#L283`）
- 查询参数 shIds 元素无法转换为 Integer 类型 → 触发 MethodArgumentTypeMismatchException，由 GlobeExceptionHandler 处理并返回 HTTP 200、业务码 445（JSON）（`xhy-info-service/src/main/java/com/info/server/InfoServer.java#L283`）
- 传入的 shIds 为空集合时调用 wrapper.in(XhyWebDomainSite::getShId, shIds) → 未对空集合做前置判空，MyBatis-Plus 拼接 IN () 可能导致 SQL 语法异常或依赖框架拦截处理（切片未展开）（`xhy-info-service/src/main/java/com/info/dao/impl/XhyWebDomainSiteDaoImpl.java#L42`）
- 查询结果中存在 shId 为 null 的 XhyWebDomainSiteBo 记录 → Collectors.groupingBy(XhyWebDomainSiteBo::getShId) 不允许 null key，会抛出 NullPointerException（`xhy-info-service/src/main/java/com/info/service/impl/WbDomainSiteServiceImpl.java#L275`）

### 5.4 静态不可判定 / 待核实项

- this.selectList(wrapper) 的具体实现及底层映射表名未在源码切片中展开；空 shIds 集合传给 wrapper.in 时的具体行为取决于 MyBatis-Plus 版本与配置，静态无法确定。

### 5.5 静态确定性行为证据表

- 数据库读写：未在静态调用闭包中检测到直接表操作。

**调用链源码切片索引**：

- `[L0 controller]` `com.info.server.InfoServer#getSiteByShIds(java.util.List)` → `xhy-info-service/src/main/java/com/info/server/InfoServer.java#L281-L285`
- `[L1 service]` `com.info.service.impl.WbDomainSiteServiceImpl#getSiteByShIds(java.util.List)` → `xhy-info-service/src/main/java/com/info/service/impl/WbDomainSiteServiceImpl.java#L267-L276`
- `[L2 service]` `com.info.dao.impl.XhyWebDomainSiteDaoImpl#getSitesByShIds(java.util.List)` → `xhy-info-service/src/main/java/com/info/dao/impl/XhyWebDomainSiteDaoImpl.java#L39-L45`
