# `GET /admin/user/getExistCompanyMember` — 跟进单位名称查询单位会员的单位信息

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `ff38cb766bbfaddc` |
| 声明路径模板 | `/admin/user/getExistCompanyMember` |
| 解析后路径 | `/admin/user/getExistCompanyMember` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminMemberController#getExistCompanyMember(java.lang.Integer,java.lang.String)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java#L741-L746` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：3） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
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
| `query` | `companyName` | `java.lang.String` | 是 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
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
      "properties": {
        "id": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "shId": {
          "type": [
            "integer",
            "null"
          ]
        },
        "adminId": {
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
        "companyPhone": {
          "type": [
            "string",
            "null"
          ]
        },
        "companyType": {
          "type": [
            "string",
            "null"
          ]
        },
        "corpIdCard": {
          "type": [
            "string",
            "null"
          ]
        },
        "corpMobile": {
          "type": [
            "string",
            "null"
          ]
        },
        "corpName": {
          "type": [
            "string",
            "null"
          ]
        },
        "registerTime": {
          "type": [
            "string",
            "null"
          ],
          "format": "date-time",
          "x-pattern": "yyyy-MM-dd HH:mm:ss"
        },
        "registerFund": {
          "type": [
            "string",
            "null"
          ]
        },
        "creditCode": {
          "type": [
            "string",
            "null"
          ]
        },
        "registerPlace": {
          "type": [
            "string",
            "null"
          ]
        },
        "workPlace": {
          "type": [
            "string",
            "null"
          ]
        },
        "regionCode": {
          "type": [
            "string",
            "null"
          ]
        },
        "lng": {
          "type": [
            "string",
            "null"
          ]
        },
        "lat": {
          "type": [
            "string",
            "null"
          ]
        },
        "trade": {
          "type": [
            "string",
            "null"
          ]
        },
        "listedCode": {
          "type": [
            "string",
            "null"
          ]
        },
        "mainProduct": {
          "type": [
            "string",
            "null"
          ]
        },
        "salePlace": {
          "type": [
            "string",
            "null"
          ]
        },
        "investDirection": {
          "type": [
            "string",
            "null"
          ]
        },
        "investBack": {
          "type": [
            "string",
            "null"
          ]
        },
        "totalAssets": {
          "type": [
            "string",
            "null"
          ]
        },
        "yearSale": {
          "type": [
            "string",
            "null"
          ]
        },
        "yearTaxes": {
          "type": [
            "string",
            "null"
          ]
        },
        "totalStaff": {
          "type": [
            "string",
            "null"
          ]
        },
        "publicCharity": {
          "type": [
            "string",
            "null"
          ]
        },
        "companyWebsite": {
          "type": [
            "string",
            "null"
          ]
        },
        "wxPublicAccount": {
          "type": [
            "string",
            "null"
          ]
        },
        "businessLicense": {
          "type": [
            "string",
            "null"
          ]
        },
        "logoPic": {
          "type": [
            "string",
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
        "deleted": {
          "type": [
            "boolean",
            "null"
          ]
        },
        "tagNames": {
          "type": [
            "string",
            "null"
          ]
        },
        "userId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "average": {
          "type": [
            "number",
            "null"
          ]
        },
        "companyBrief": {
          "type": [
            "string",
            "null"
          ]
        },
        "publicityMaterial": {
          "type": [
            "string",
            "null"
          ]
        },
        "companyProduct": {
          "type": [
            "string",
            "null"
          ]
        },
        "memberId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "companyExpandFieldValue": {
          "type": "object",
          "additionalProperties": true
        },
        "fieldAnswers": {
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
              "shId": {
                "type": [
                  "integer",
                  "null"
                ]
              },
              "pageId": {
                "type": [
    
... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端 GET /admin/user/getExistCompanyMember，按单位名称查询已存在的单位会员信息；属 admin_required（Bearer 令牌、管理端主体校验、请求签名），@RequestShId 注入租户 shId。参数经 MemberCompanyServiceImpl 直接转发到 CompanyQueryServiceImpl，由 companyMapper.getExistCompanyMemberByCompanyName(shId,companyName) 联查 xhy_company 与 xhy_member，返回单个 XhyCompany，未命中为 null。仅读库，无写库与 Feign 副作用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | AdminMemberController.getExistCompanyMember 绑定必填 companyName，由 @RequestShId 注入租户 shId，调用 MemberCompanyService.getExistCompanyMemberByCompanyName(shId,companyName) | AdminMemberController.getExistCompanyMember, tenant.shId | 完成参数绑定与租户上下文注入；缺 companyName 交由全局异常处理器返回 443 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java#L741-L745` |
| 2 | 无条件（前置校验通过后执行） | MemberCompanyServiceImpl.getExistCompanyMemberByCompanyName 直接转发 memberCompanyQueryService 同名方法 | MemberCompanyServiceImpl.getExistCompanyMemberByCompanyName | 进入 CompanyQueryServiceImpl.getExistCompanyMemberByCompanyName 查询实现 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCompanyServiceImpl.java#L49-L52` |
| 3 | 无条件（前置校验通过后执行） | companyMapper.getExistCompanyMemberByCompanyName(shId,companyName) 联查 xhy_company 与 xhy_member，取单个单位会员单位对象 | xhy_company, xhy_member | 返回单个 XhyCompany；SQL 未命中时返回 null | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L181-L183`, `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L188-196` |
| 4 | 无条件（查询完成后执行） | ResponseUtil.ok(company) 包装为统一响应体返回 | ResponseUtil.ok | 返回 HTTP 200、业务码 0，data 为单位对象或 null | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java#L744-L745`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.3 边界条件与异常分支

- 缺少必填参数 companyName → 返回 HTTP 200、业务码 443（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- @RequestShId 无法取得当前租户上下文 → 返回 HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- 单位名称在库中不存在 → HTTP 200、业务码 0，data 为 null（控制器未二次判空）（`xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java#L743-L745`）

### 5.4 静态不可判定 / 待核实项

- getExistCompanyMemberByCompanyName 的 XML 具体列与匹配方式（精确/模糊）未在 digest 中展示
- 控制器对 null 结果未做显式判断，data 为 null 时的前端语义未静态确认
- unit 名称为空白串时是否走全表匹配依赖 XML 动态条件，未逐行确认

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_company` | 无条件 | `companyMapper.getExistCompanyMemberByCompanyName(shId,companyName)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L183` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L188-196` |
| `read` (SELECT) | `xhy_member` | 无条件 | `companyMapper.getExistCompanyMemberByCompanyName(shId,companyName)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L183` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L188-196` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminMemberController#getExistCompanyMember(java.lang.Integer,java.lang.String)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java#L741-L746`
- `[L1 service]` `com.shy.db.service.impl.MemberCompanyServiceImpl#getExistCompanyMemberByCompanyName(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCompanyServiceImpl.java#L49-L52`
- `[L2 service]` `com.shy.db.service.impl.CompanyQueryServiceImpl#getExistCompanyMemberByCompanyName(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L181-L184`
