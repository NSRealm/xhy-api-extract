# `GET /pcWeb/company/getIndustryList` — 菜单栏--获取行业分类

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `2cdbfed73cb18c5a` |
| 声明路径模板 | `/pcWeb/company/getIndustryList` |
| 解析后路径 | `/pcWeb/company/getIndustryList` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.pcWeb.controller.PcCompanyController#getIndustryList(java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/pcWeb/controller/PcCompanyController.java#L70-L75` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：3） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 1 | `authentication` | `auth.ignore-path` | 命中白名单的请求不进入 Spring Security 过滤链，不需要 Authorization，也不做管理端主体类型校验；即使带了令牌也不会被解析到 SecurityContext。 |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 80 | `paramInjection` | `param.domain-mapping-api` | 为 xhy-api 官网接口标注 @DomainMapping 的形参自动解析所属租户 shId（Integer）或站点配置（WebDomainSiteBo）：生产环境依据请求来源域名经 Redis/InfoClient 映射，非生产或预览白名单域名依据请求参数 siteId 或 xhId 定位。 |
| 90 | `other` | `aop.log-info-init` | 在匹配控制器方法执行前将客户端 IP（IpUtil.getClientIp()）写入 SLF4J MDC 的 ip 键，方法结束（含异常）后清空整个线程 MDC；不拦截请求，不修改请求或响应。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 95 | `other` | `mybatis.datasource-rw-routing` | 在 xhy-api、xhy-super-admin、xhy-open-api 调用 com.shy..*.service.* 公有方法时，按 @DataSource 注解与方法名前缀自动将当前线程数据库查询路由到主库（WRITE）或只读从库（READ），调用结束或抛异常时清理 ThreadLocal；读接口若命中从库可能存在主从复制延迟。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

调用方无显式业务参数。

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `mappingShId` | `pcWeb.domainShId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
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
      "type": "array",
      "items": {
        "type": "object",
        "properties": {
          "id": {
            "type": [
              "integer",
              "null"
            ]
          },
          "parentId": {
            "type": [
              "integer",
              "null"
            ]
          },
          "shId": {
            "type": [
              "integer",
              "null"
            ]
          },
          "type": {
            "type": [
              "integer",
              "null"
            ]
          },
          "tagName": {
            "type": [
              "string",
              "null"
            ]
          },
          "tagImg": {
            "type": [
              "string",
              "null"
            ],
            "description": "标签图片（迁自 zp_supply_tag，供需/产品/协会等分类专用，其它 type 可为空）"
          },
          "btnText": {
            "type": [
              "string",
              "null"
            ],
            "description": "底部按钮文字（迁自 zp_supply_tag，供需专用，最长 20 字符）"
          },
          "unfoldText": {
            "type": [
              "string",
              "null"
            ],
            "description": "展开全文自定义文字（迁自 zp_supply_tag，供需专用）"
          },
          "isShow": {
            "type": [
              "boolean",
              "null"
            ]
          },
          "formId": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer"
          },
          "sortOrder": {
            "type": [
              "integer",
              "null"
            ]
          },
          "supplyId": {
            "type": [
              "integer",
              "null"
            ]
          },
          "deleted": {
            "type": [
              "integer",
              "null"
            ]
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
          },
          "childNum": {
            "type": [
              "integer",
              "null"
            ],
            "description": "二级子分类数量（一级分类列表回显用，非表字段）"
          },
          "childTags": {
            "type": "array",
            "items": {
              "type": [
                "object",
                "null"
              ],
              "x-ref": "com.shy.db.entity.XhyClassification"
            },
            "description": "二级子分类（树形接口装配用，非表字段）"
          },
          "industryName": {
            "type": [
              "string",
              "null"
            ]
          },
          "categoryName": {
            "type": [
              "string",
              "null"
            ]
          },
          "categorySn": {
            "type": [
              "integer",
              "null"
            ]
          }
        },
        "x-javaType": "com.shy.db.entity.XhyClassification"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：官网 PC 端菜单栏获取行业分类的只读接口（GET /pcWeb/company/getIndustryList）。该路由位于安全链白名单 public_ignore_path，完全跳过认证与主体校验，但仍受全局 IP+URI 限流、请求签名拦截与 MyBatis 慢 SQL 监控约束，并通过 @DomainMapping 由官网域名注入 mappingShId。控制器经 MemberCompanyService 逐层委派到 companyMapper.getUsedTags(mappingShId)，只读 xhy_classification 与 zp_member_industry，无写库、无 Feign、无事务，结果由 ResponseUtil.ok 包装返回。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 接收 GET 请求，@DomainMapping 按官网域名解析并注入 mappingShId 上下文参数 | PcCompanyController#getIndustryList | 得到 mappingShId 并进入业务处理，白名单路由不触发认证失败 | `xhy-api/src/main/java/com/shy/pcWeb/controller/PcCompanyController.java#L70-L75` |
| 2 | 无条件（前置校验通过后执行） | 调用 MemberCompanyService.getUsedTags(mappingShId) 委派查询 | MemberCompanyService.getUsedTags | 请求委派至 memberCompanyQueryService，不做额外处理 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCompanyServiceImpl.java#L109-L112` |
| 3 | 无条件（前置校验通过后执行） | 执行 companyMapper.getUsedTags(mappingShId) 只读查询，涉及 xhy_classification 与 zp_member_industry | xhy_classification, zp_member_industry | 返回该域名租户已使用的行业分类列表 List<XhyClassification> | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L417-L420`, `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L496-504` |
| 4 | 无条件（前置校验通过后执行） | ResponseUtil.ok(tagList) 包装成功响应并返回，业务码 0 | ResponseUtil.ok | HTTP 200、application/json，body 含 code=0 与行业分类列表 | `xhy-api/src/main/java/com/shy/pcWeb/controller/PcCompanyController.java#L70-L75`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.3 边界条件与异常分支

- @DomainMapping 上下文注入缺失（域名无法映射租户），抛出 NoAuthorityException → 返回 HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）

### 5.4 静态不可判定 / 待核实项

- companyMapper.getUsedTags 的 XML 仅展示 L496-504 片段，动态条件与排序细节未完整展开
- mappingShId 依赖运行期官网域名映射配置，映射失败的具体条件静态不可判定

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_classification` | 无条件 | `companyMapper.getUsedTags(mappingShId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L419` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L496-504` |
| `read` (SELECT) | `zp_member_industry` | 无条件 | `companyMapper.getUsedTags(mappingShId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L419` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L496-504` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.pcWeb.controller.PcCompanyController#getIndustryList(java.lang.Integer)` → `xhy-api/src/main/java/com/shy/pcWeb/controller/PcCompanyController.java#L70-L75`
- `[L1 service]` `com.shy.db.service.impl.MemberCompanyServiceImpl#getUsedTags(java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCompanyServiceImpl.java#L109-L112`
- `[L2 service]` `com.shy.db.service.impl.CompanyQueryServiceImpl#getUsedTags(java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L417-L420`
