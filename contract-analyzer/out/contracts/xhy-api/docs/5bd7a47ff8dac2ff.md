# `GET /admin/user/companyBusiness` — 获取单位的工商信息

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `5bd7a47ff8dac2ff` |
| 声明路径模板 | `/admin/user/companyBusiness` |
| 解析后路径 | `/admin/user/companyBusiness` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.admin.controller.AdminMemberController#companyBusiness(java.lang.String)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java#L99-L105` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：8） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 1 | `authentication` | `auth.ignore-path` | 命中白名单的请求不进入 Spring Security 过滤链，不需要 Authorization，也不做管理端主体类型校验；即使带了令牌也不会被解析到 SecurityContext。 |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 90 | `other` | `aop.log-info-init` | 在匹配控制器方法执行前将客户端 IP（IpUtil.getClientIp()）写入 SLF4J MDC 的 ip 键，方法结束（含异常）后清空整个线程 MDC；不拦截请求，不修改请求或响应。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 95 | `other` | `mybatis.datasource-rw-routing` | 在 xhy-api、xhy-super-admin、xhy-open-api 调用 com.shy..*.service.* 公有方法时，按 @DataSource 注解与方法名前缀自动将当前线程数据库查询路由到主库（WRITE）或只读从库（READ），调用结束或抛异常时清理 ThreadLocal；读接口若命中从库可能存在主从复制延迟。 |
| 100 | `idempotent` | `aop.idempotent` | 执行期间通过 Redis SETNX 实现并发互斥；抢锁失败立即拒绝，方法执行完毕（无论正常返回还是抛出异常）在 finally 中立即删除 Redis 锁键，不做完成后冷却窗口。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `query` | `companyName` | `java.lang.String` | 是 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |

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
      "type": "array",
      "items": {
        "type": "object",
        "properties": {
          "id": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer"
          },
          "companyName": {
            "type": [
              "string",
              "null"
            ]
          },
          "creditCode": {
            "type": [
              "string",
              "null"
            ],
            "description": "统一社会信用代码"
          },
          "organizationCode": {
            "type": [
              "string",
              "null"
            ],
            "description": "组织机构代码"
          },
          "registerNo": {
            "type": [
              "string",
              "null"
            ],
            "description": "注册号"
          },
          "legalRepresentative": {
            "type": [
              "string",
              "null"
            ],
            "description": "法定代表人"
          },
          "registerFund": {
            "type": [
              "string",
              "null"
            ],
            "description": "注册资本"
          },
          "businessStatus": {
            "type": [
              "string",
              "null"
            ],
            "description": "营业状态"
          },
          "incorporationDate": {
            "type": [
              "string",
              "null"
            ],
            "description": "成立日期"
          },
          "createTime": {
            "type": [
              "string",
              "null"
            ],
            "format": "date-time",
            "x-pattern": "yyyy-MM-dd HH:mm:ss"
          },
          "updateTime": {
            "type": [
              "string",
              "null"
            ],
            "format": "date-time",
            "x-pattern": "yyyy-MM-dd HH:mm:ss"
          }
        },
        "x-javaType": "com.shy.db.entity.XhyCompanyBusiness"
      }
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端获取单位工商信息（GET /admin/user/companyBusiness），整条路径位于安全链白名单 public_ignore_path，不校验登录态，仅受 @Idempotent(uniqSufIdx={0}) 并发防重与请求签名拦截器约束。先 PageHelper 限 1 页 20 条按 companyName 模糊查本地 xhy_company_business，命中直接返回；未命中则调用外部企业信息查询，组装记录并按信用代码查重后条件批量插入，返回过滤前的查询结果。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 控制器接收 @RequestParam String companyName，经 @Idempotent(uniqSufIdx = {0}) 并发防重后调用 companyBusinessQueryService.getCompanyBusiness(companyName) | companyName, @Idempotent | 幂等锁获取后进入业务；相同 companyName 的并发请求由幂等切面互斥 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java#L99-L103` |
| 2 | 无条件（前置校验通过后执行） | PageHelper.startPage(1, 20) 后调用 selectCompanyBusinessByName(companyName)，以 ZPExample.andLike(companyName, “%” + companyName + “%”) 查 xhy_company_business | xhy_company_business | 得到最多 20 条本地工商记录；非空时直接返回，不再走外部查询与写库 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/CompanyBusinessQueryServiceImpl.java#L59-L63`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/CompanyBusinessQueryServiceImpl.java#L109-L112` |
| 3 | 仅在 L61 if (!companyBusiness.isEmpty()) 不成立（本地无匹配记录）时触发 | 调用 CompanyInfoQuery.searchByCompanyName(companyName) 通过 Hutool HttpRequest GET 外部企业信息接口，携带 appKey/timestamp/sign 与短超时 | CompanyInfoQuery.searchByCompanyName, SEARCH_URL | 外部 code=0 时解析 data.items；异常、空响应或 code 非 0 时返回 null | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/CompanyBusinessQueryServiceImpl.java#L64-L67`, `xhy-common/src/main/java/com/shy/common/util/CompanyInfoQuery.java#L33-L64` |
| 4 | 仅在 L65 if (companyBusinessInfo == null \|\| companyBusinessInfo.isEmpty()) 不成立（取到外部工商信息）时触发 | 把 CompanyBusinessInfo 逐条映射为 XhyCompanyBusiness，主键由 SequenceUtils.getLongSequence() 生成，createTime=now，并复制公司名/信用代码/法人/注册资本等字段 | XhyCompanyBusiness, SequenceUtils.getLongSequence | 得到待落库 businessList 与返回用 result 副本；时钟回拨时 getLongSequence 抛 RuntimeException | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/CompanyBusinessQueryServiceImpl.java#L68-L84`, `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L100-L105` |
| 5 | 无条件（前置校验通过后执行） | 抽取非空 creditCode 去重后调用 selectCompanyBusinessByCreditCodes(creditCodes)（example.or().andIn(“creditCode”, creditCodes)）查 xhy_company_business 已存在记录 | xhy_company_business | 得到已存在信用代码集合 existCreditCodes，用于过滤重复落库 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/CompanyBusinessQueryServiceImpl.java#L84-L92`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/CompanyBusinessQueryServiceImpl.java#L115-L121` |
| 6 | 仅在 L103 if (!businessList.isEmpty()) 成立时触发 | businessList.removeIf 剔除空白信用代码、库中已存在及批内重复信用代码后，调用 companyBusinessMapper.batchInsertSelectiveWithoutGeneratedKeys(businessList) 批量写 xhy_company_business | xhy_company_business, companyBusinessMapper.batchInsertSelectiveWithoutGeneratedKeys | 仅插入过滤后仍非空的工商记录；SQL 异常向上抛出 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/CompanyBusinessQueryServiceImpl.java#L93-L105` |
| 7 | 无条件（前置校验通过后执行） | 控制器返回 ResponseUtil.ok(companyBusiness)，返回外部查询得到的过滤前 result 列表 | ResponseUtil.ok, result | HTTP 200、业务码 0，data 为工商信息数组（本地命中时为本地列表） | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java#L104`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **db_write** `xhy_company_business`：companyBusinessMapper.batchInsertSelectiveWithoutGeneratedKeys(businessList) 批量插入新查询到且经信用代码去重后的工商记录，仅 L103 if (!businessList.isEmpty()) 成立时执行（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/CompanyBusinessQueryServiceImpl.java#L104`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/CompanyBusinessQueryServiceImpl.java#L103`）
- **transaction** `DataSourceType.WRITE`：@DataSource(DataSourceType.WRITE) 把 getCompanyBusiness 路由到写库数据源；方法未标注 @Transactional，无显式事务回滚边界（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/CompanyBusinessQueryServiceImpl.java#L57`）
- **other** `CompanyInfoQuery.searchByCompanyName (SEARCH_URL)`：外部企业工商信息 HTTP 查询（Hutool HttpRequest GET，appKey/timestamp/sign 签名、短超时），异常或无结果时返回 null（`xhy-common/src/main/java/com/shy/common/util/CompanyInfoQuery.java#L33-L64`）

### 5.3 边界条件与异常分支

- 缺少必填参数 companyName → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException 兜底）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- 本地无匹配记录且外部企业信息接口异常、返回空或 code 非 0 → 返回 HTTP 200、业务码 0，data 为 null，不产生写库（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/CompanyBusinessQueryServiceImpl.java#L64-L67`, `xhy-common/src/main/java/com/shy/common/util/CompanyInfoQuery.java#L50-L57`）
- 生成雪花序列时系统时钟回拨（nowTime < lastStamp） → 抛出 RuntimeException(“Clock moved backwards. Refusing to generate id”)，请求失败（`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L100-L104`）
- 外部返回的工商记录信用代码全部为空或均已存在于库中 → 过滤后 businessList 为空，跳过批量插入，仍返回过滤前的 result 列表（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/CompanyBusinessQueryServiceImpl.java#L93-L106`）

### 5.4 静态不可判定 / 待核实项

- SEARCH_URL、APP_KEY、APP_SECRET 来自外部配置，目标服务地址与取值未在切片中给出。
- @Idempotent 的幂等键与过期策略由 IdempotentKeyUtil/切面决定，未静态展开。
- 返回 result 是写库前的副本，调用方可能读到尚未落库或去重后未落库的记录。
- PageHelper.startPage(1, 20) 固定只取前 20 条，同名单位超过 20 条时结果被截断。
- 信用代码为空的记录会被跳过落库，但仍出现在返回列表中。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_company_business` | L103 if (!businessList.isEmpty()) | `companyBusinessMapper.batchInsertSelectiveWithoutGeneratedKeys(businessList)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/CompanyBusinessQueryServiceImpl.java#L104` |
| `read` (SELECT) | `xhy_company_business` | 无条件 | `companyBusinessMapper.selectByExample(example)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/CompanyBusinessQueryServiceImpl.java#L112` |
| `read` (SELECT) | `xhy_company_business` | 无条件 | `companyBusinessMapper.selectByExample(example)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/CompanyBusinessQueryServiceImpl.java#L121` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |

- **事务/异步/数据源/缓存**：`@DataSource` (`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/CompanyBusinessQueryServiceImpl.java#L57`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminMemberController#companyBusiness(java.lang.String)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java#L99-L105`
- `[L1 service]` `com.shy.db.service.impl.CompanyBusinessQueryServiceImpl#getCompanyBusiness(java.lang.String)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/CompanyBusinessQueryServiceImpl.java#L56-L107`
- `[L2 service]` `com.shy.db.service.impl.CompanyBusinessQueryServiceImpl#selectCompanyBusinessByName(java.lang.String)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/CompanyBusinessQueryServiceImpl.java#L109-L113`
- `[L2 other]` `com.shy.common.util.CompanyInfoQuery#searchByCompanyName(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/CompanyInfoQuery.java#L33-L64`
- `[L2 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`
- `[L2 service]` `com.shy.db.service.impl.CompanyBusinessQueryServiceImpl#selectCompanyBusinessByCreditCodes(java.util.List)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/CompanyBusinessQueryServiceImpl.java#L115-L122`
- `[L3 other]` `com.shy.common.util.SequenceUtils#getNowTime()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171`
- `[L3 other]` `com.shy.common.util.SequenceUtils#getNextMill()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167`（条件：`L110 if (sequence == 0L)`）
