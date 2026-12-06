# `GET /admin/cert/certList` — 证书模板列表

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `f8f4da8f6e2fde8c` |
| 声明路径模板 | `/admin/cert/certList` |
| 解析后路径 | `/admin/cert/certList` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminCertController#certList(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminCertController.java#L81-L86` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：7） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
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
| `query` | `type` | `java.lang.Integer` | 否 | - |  |
| `query` | `keyword` | `java.lang.String` | 否 | - |  |
| `query` | `auditType` | `java.lang.Integer` | 否 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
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
          "shId": {
            "type": [
              "integer",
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
          "certName": {
            "type": [
              "string",
              "null"
            ]
          },
          "certFee": {
            "type": [
              "number",
              "null"
            ]
          },
          "type": {
            "type": [
              "integer",
              "null"
            ],
            "description": "证书类型  1企业证书 2人员证书"
          },
          "isOnlyOne": {
            "type": [
              "boolean",
              "null"
            ]
          },
          "directoryShow": {
            "type": [
              "boolean",
              "null"
            ],
            "description": "是否展示在官网名录"
          },
          "searchShow": {
            "type": [
              "boolean",
              "null"
            ],
            "description": "是否对外可查：官网/小程序证书查询的总开关。关闭后该模板不出现在查询入口，也不返回其证书记录；只影响\"能不能查\"，不影响「是否展示在名录」与已配的查询字段"
          },
          "expiredNotice": {
            "type": [
              "boolean",
              "null"
            ]
          },
          "noticeRuleDay": {
            "type": [
              "integer",
              "null"
            ]
          },
          "applyEnable": {
            "type": [
              "boolean",
              "null"
            ]
          },
          "templateId": {
            "type": [
              "integer",
              "null"
            ]
          },
          "multiTemplate": {
            "type": [
              "boolean",
              "null"
            ],
            "description": "是否开启多模板证书"
          },
          "multiType": {
            "type": [
              "integer",
              "null"
            ],
            "description": "模板类型 1 自定义 2 证书等级"
          },
          "defaultPageId": {
            "type": [
              "integer",
              "null"
            ]
          },
          "classificationId": {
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
          "deleted": {
            "type": [
              "boolean",
              "null"
            ]
          },
          "validPeriod": {
            "type": [
              "integer",
              "null"
            ],
            "description": "有效期限/日"
          },
          "temporaryValid": {
            "type": [
              "boolean",
              "null"
            ],
            "description": "是否过期后临时有效"
          },
          "pages": {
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
                "certId": {
                  "type": [
                    "integer",
                    "null"
                  ],
                  "description": "证书ID"
                },
                "shId": {
                  "type": [
                    "integer",
                    "null"
                  ],
                  "description": "商会ID"
                },
                "sortOrder": {
                  "type": [
                    "integer",
                    "null"
                  ],
                  "description": "排序号"
                },
                "baseWidth": {
                  "type": [
                    "integer",
                    "null"
                  ]
                },
                "pageName": {
                  "type": [
                    "string",
                    "null"
                  ],
                  "description": "本页名称"
                },
                "templateUrl": {
                  "type": [
                    "string",
                    "null"
                  ],
                  "description": "模板url"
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
                "certPageContentList": {
                  "type": "array",
                  "items": {
                    "type": [
                      "object",
                      "null"
                    ],
                    "x-ref": "com.shy.db.entity.ZpCertPageContent"
                  }
                }
              },
              "x-javaType": "com.shy.db.entity.ZpCertPage"
            }
          },
... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端证书模板列表接口（GET /admin/cert/certList），@RequestShId 注入租户 shId，可选 type、keyword、auditType；admin_required 鉴权、Bearer 令牌与请求签名等横切规则生效。按 auditType 是否为空走 xhy_cert_audit 联接查询或 zp_cert 条件查询，再补审核信息与积分规则后返回列表；无写库与跨服务 Feign 调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | certList 注入 shId，接收可选 type、keyword、auditType，调用 certService.getCertListWithProcess，由 CertServiceImpl 转发 CertTemplateServiceImpl | shId, type, keyword, auditType | 进入证书模板列表查询服务 | `xhy-api/src/main/java/com/shy/admin/controller/AdminCertController.java#L81-L86`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L296-L299` |
| 2 | 仅在 L714 if (auditType != null) 时触发 | certAuditMapper.getCertList(shId, auditType, type, keyword) 以 XML 动态 SQL 联接读取 xhy_cert_audit 与 zp_cert，得到 certList | xhy_cert_audit, zp_cert | 得到按审核类型筛选后的证书列表 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L714-L716`, `xhy-biz/xhy-biz-cert/src/main/resources/com/shy/db/dao/XhyCertAuditMapper.xml#L63-L78` |
| 3 | 仅在 L714 else !(auditType != null) 时触发 | getCertByShId(shId, type, keyword) 转 certList 构造 ZPExample（shId、deleted=0，type 非空按 type，keyword 非空按 certName like）后 certMapper.selectByExample(example) 查询 zp_cert，按 create_time desc 排序 | zp_cert | 得到证书列表 certList（无审核类型过滤） | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L105-L108`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L110-L125` |
| 4 | certList 非空时触发 | certAuditService.getByCertIds 经 certAuditMapper.selectByExample 读取 xhy_cert_audit 并按 certId 分组；userPointService.findBySubjectIds 经 pointRelationMapper.selectByExample 读取 xhy_point_relation 积分规则 | xhy_cert_audit, xhy_point_relation | 得到 certId 到审核记录列表的映射，并回填每条审核的 pointRule | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertAuditServiceImpl.java#L87-L104`, `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L586-L592` |
| 5 | 无条件（前置校验通过后执行） | certList.forEach 按 auditMap 回填 auditInfos 后，由 ResponseUtil.ok 包装返回 List<ZpCert> | CertList | HTTP 200、业务码 0，data 为证书模板列表 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L719-L722`, `xhy-api/src/main/java/com/shy/admin/controller/AdminCertController.java#L84-L85` |

### 5.3 边界条件与异常分支

- certList 为空（certIds 为空集合） → getByCertIds 直接返回空 Map，接口返回 HTTP 200、业务码 0，auditInfos 为空（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertAuditServiceImpl.java#L89-L91`）
- auditType 传入非整数（MethodArgumentTypeMismatchException） → 返回 HTTP 200、业务码 445，提示参数类型转换或校验失败（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- shId 上下文注入缺失（NoAuthorityException） → 返回 HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- xhy_cert_audit 中无对应 certId 的审核记录 → getByCertIds 返回空 Map，该证书 auditInfos 为 null（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertAuditServiceImpl.java#L97-L99`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L720-L721`）
- keyword 非空但无证书名匹配 → 返回 HTTP 200、业务码 0，data 为空数组（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L117-L119`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L124`）

### 5.4 静态不可判定 / 待核实项

- certAuditMapper.getCertList 的动态 SQL 仅保留 xmlEvidence 行号范围，联接与排序细节未展开
- type 与 auditType 同时传入时的筛选组合语义由 XML 决定，未静态确认优先级
- UserPointEnum.CERT_COMMIT 对应的 subjectType 取值未在 digest 中展开

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_cert_audit` | L714 if (auditType != null) | `certAuditMapper.getCertList(shId,auditType,type,keyword)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L715` / XML `xhy-biz/xhy-biz-cert/src/main/resources/com/shy/db/dao/XhyCertAuditMapper.xml#L63-78` |
| `read` (SELECT) | `zp_cert` | L714 if (auditType != null) | `certAuditMapper.getCertList(shId,auditType,type,keyword)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L715` / XML `xhy-biz/xhy-biz-cert/src/main/resources/com/shy/db/dao/XhyCertAuditMapper.xml#L63-78` |
| `read` (SELECT) | `xhy_cert_audit` | 无条件 | `certAuditMapper.selectByExample(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertAuditServiceImpl.java#L96` |
| `read` (SELECT) | `zp_cert` | L714 else !(auditType != null) | `certMapper.selectByExample(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L124` |
| `read` (SELECT) | `xhy_point_relation` | 无条件 | `pointRelationMapper.selectByExample(example)` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L591` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminCertController#certList(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminCertController.java#L81-L86`
- `[L1 service]` `com.shy.db.service.impl.CertServiceImpl#getCertListWithProcess(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L296-L299`
- `[L2 service]` `com.shy.db.service.impl.CertTemplateServiceImpl#getCertListWithProcess(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L711-L723`
- `[L3 service]` `com.shy.db.service.impl.CertTemplateServiceImpl#getCertByShId(java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L105-L108`（条件：`L714 else !(auditType != null)`）
- `[L3 service]` `com.shy.db.service.impl.CertAuditServiceImpl#getByCertIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertAuditServiceImpl.java#L87-L104`
- `[L4 service]` `com.shy.db.service.impl.CertTemplateServiceImpl#certList(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L110-L125`（条件：`L714 else !(auditType != null)`）
- `[L4 service]` `com.shy.db.service.impl.UserPointServiceImpl#findBySubjectIds(java.util.List,java.lang.Integer)` → `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L586-L592`
