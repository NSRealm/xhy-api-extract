# `GET /pcWeb/supply/list` — list

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `e5fcd7cf6b75a4c0` |
| 声明路径模板 | `/pcWeb/supply/list` |
| 解析后路径 | `/pcWeb/supply/list` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.pcWeb.controller.PcSupplyDemandController#list(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/pcWeb/controller/PcSupplyDemandController.java#L40-L44` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：2） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 1 | `authentication` | `auth.ignore-path` | 命中白名单的请求不进入 Spring Security 过滤链，不需要 Authorization，也不做管理端主体类型校验；即使带了令牌也不会被解析到 SecurityContext。 |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.domain-mapping-api` | 为 xhy-api 官网接口标注 @DomainMapping 的形参自动解析所属租户 shId（Integer）或站点配置（WebDomainSiteBo）：生产环境依据请求来源域名经 Redis/InfoClient 映射，非生产或预览白名单域名依据请求参数 siteId 或 xhId 定位。 |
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
| `query` | `tagId` | `java.lang.Integer` | 否 | - |  |
| `query` | `page` | `java.lang.Integer` | 是 | - |  |
| `query` | `size` | `java.lang.Integer` | 是 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `mappingShId` | `pcWeb.domainShId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |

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
    },
    "data": {
      "type": "object",
      "additionalProperties": true
    }
  },
  "required": [
    "data",
    "errmsg",
    "errno"
  ],
  "additionalProperties": false
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：官网供需列表接口（GET /pcWeb/supply/list）：白名单 auth.ignore-path 跳过认证与主体校验，仅受 IP+URI 频控、签名校验与 @DomainMapping 域名映射约束。流程为 PageHelper 分页后调用 supplyDemandMapper.getListByTagId(shId,tagId) 关联查询供需列表（zp_supply_demand、zp_supply_demand_tag、xhy_classification，tagId 可选且由 XML if 动态拼接），再把记录映射为 HomeModuleItem，汇总 total/list 返回业务码 0；无写库与 Feign 副作用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（入口即执行） | @DomainMapping 注入 mappingShId，读取可选 tagId 与必填 page/size，调用 supplyDemandService.getListForPc(mappingShId,tagId,page,size) | PcSupplyDemandController#list, mappingShId | 缺 page/size 返回 443、类型错误返回 445；通过则进入服务 | `xhy-api/src/main/java/com/shy/pcWeb/controller/PcSupplyDemandController.java#L40-L44` |
| 2 | 无条件（前置校验通过后执行） | PageHelper.startPage(page, size) 设置分页 | PageHelper | 后续查询按 page/size 分页，PageInfo 可取分页总数 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L591-L602` |
| 3 | 无条件（前置校验通过后执行） | supplyDemandMapper.getListByTagId(shId,tagId) 关联查询供需列表，tagId 非空时按标签过滤 | zp_supply_demand, zp_supply_demand_tag, xhy_classification | 返回当前页 ZpSupplyDemand 列表 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L594`, `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/ZpSupplyDemandMapper.xml#L107-129` |
| 4 | 无条件（查询完成后执行） | 逐条 this.toHomeModuleItem(demand) 映射为 HomeModuleItem，并用 PageInfo.of(demandList).getTotal() 取总数 | HomeModuleItem, PageInfo | 得到首页模块列表 list 与分页总数 total | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L591-L602` |
| 5 | 无条件（列表组装完成后执行） | 控制器 ResponseUtil.ok(map) 包装 total/list 返回 | ResponseUtil.ok | HTTP 200、业务码 0，返回 total 与 list | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L591-L602`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.3 边界条件与异常分支

- 缺少必填 query 参数 page 或 size → 返回 HTTP 200、业务码 443（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- page/size/tagId 类型转换失败（传非数字） → 返回 HTTP 200、业务码 445（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @DomainMapping 域名无法映射出 shId（上下文注入缺失） → 返回 HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- 非 String 类型参数 tagId 传空白串 → 空白串被解析为 null，等同不传标签，不报错，返回业务码 0（`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`）

### 5.4 静态不可判定 / 待核实项

- ZpSupplyDemandMapper.xml 中 getListByTagId 的 tagId 等动态 if 条件细节未展开，最终 SQL 以 XML 为准。
- toHomeModuleItem 的字段映射实现未在源码切片中展示，返回结构以其实现为准。
- PageHelper 分页的 count 查询由 MyBatis 插件实现，未在源码切片中展示。
- 供需记录的状态/上下架过滤条件由 XML 动态 SQL 决定，未在静态事实中明确。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_supply_demand` | 无条件 | `supplyDemandMapper.getListByTagId(shId,tagId)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L594` / XML `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/ZpSupplyDemandMapper.xml#L107-129` |
| `read` (SELECT) | `zp_supply_demand_tag` | 无条件 | `supplyDemandMapper.getListByTagId(shId,tagId)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L594` / XML `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/ZpSupplyDemandMapper.xml#L107-129` |
| `read` (SELECT) | `xhy_classification` | 无条件 | `supplyDemandMapper.getListByTagId(shId,tagId)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L594` / XML `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/ZpSupplyDemandMapper.xml#L107-129` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.pcWeb.controller.PcSupplyDemandController#list(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/pcWeb/controller/PcSupplyDemandController.java#L40-L44`
- `[L1 service]` `com.shy.db.service.impl.SupplyDemandServiceImpl#getListForPc(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L591-L602`
