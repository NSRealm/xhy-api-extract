# `GET /superAdmin/cert/certList` — 证书列表

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-super-admin` (`xhy-super-admin`, 端口 `8088`) |
| 路由 ID | `b81bd8c4e2cb6e8d` |
| 声明路径模板 | `/superAdmin/cert/certList` |
| 解析后路径 | `/superAdmin/cert/certList` |
| 访问边界 | 超管主体（isAdmin ≥ 2） |
| 处理方法 | `com.shy.superAdmin.controller.SuperCertController#certList(java.lang.Integer,java.lang.Integer,java.lang.String)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperCertController.java#L27-L32` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：4） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-superadmin` | 已登录主体的 isAdmin 必须 ≥ 2（销售 2、超级管理员 3、技术支持 4），普通管理员（1）不可进入。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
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
| `query` | `shId` | `java.lang.Integer` | 是 | - |  |
| `query` | `type` | `java.lang.Integer` | 否 | - |  |
| `query` | `keyword` | `java.lang.String` | 否 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：超管端证书模板列表查询接口：按必填的 shId 及可选的 type、keyword（certName 模糊匹配）查询 `zp_cert` 表中未删除（deleted=0）的证书记录，按创建时间倒序返回；无写操作与外部调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 总是执行 | 接收必填参数 shId 及可选参数 type、keyword（超管鉴权通过后），调用 certService.getCertByShId(shId, type, keyword)，由 CertServiceImpl 转发至 certTemplateService.getCertByShId，并进一步以 classificationId=null 调用 certList(shId, type, keyword, null)。 | CertServiceImpl#getCertByShId, CertTemplateServiceImpl#certList | 进入 CertTemplateServiceImpl.certList 查询构建逻辑 | `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperCertController.java#L29-L30`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L59-L62`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L105-L108` |
| 2 | 总是执行（type、keyword 条件按参数是否非空动态拼接） | 构建 ZPExample(ZpCert.class)，固定过滤 shId = #{shId} 且 deleted = 0；当 type != null 时追加 type = #{type}；当 StringUtils.isNotBlank(keyword) 时追加 certName LIKE '%keyword%'；因 classificationId 为 null 不追加分类条件；设置排序 create_time desc 后调用 certMapper.selectByExample(example) 查询 `zp_cert` 表。 | `zp_cert`, CertTemplateServiceImpl#certList | 返回按创建时间倒序排列的 List<ZpCert> | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L110-L125` |
| 3 | 总是执行 | 将查询结果包装为 ResponseUtil.ok(cert) 返回客户端。 | SuperCertController#certList | 返回 HTTP 200 及业务码 0 的证书列表 JSON | `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperCertController.java#L31` |

### 5.3 边界条件与异常分支

- 缺少必填查询参数 shId（含传入空白字符串被非 String 解析器转为 null 的情况） → 由 Spring 参数绑定与 GlobeExceptionHandler 拦截返回业务码 443（`xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperCertController.java#L29`）
- shId 或 type 参数类型转换失败 → 由 Spring 参数绑定与 GlobeExceptionHandler 拦截返回业务码 445（`xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperCertController.java#L29`）
- 未传 type 或 keyword 为空/空白字符串 → 跳过对应条件，仅按 shId 与 deleted=0 查询并按 create_time desc 返回全部未删除证书列表（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L114-L119`）

### 5.4 静态不可判定 / 待核实项

- ZpCert 实体字段与数据库列名映射及 MyBatis 拦截器附加行为（如慢 SQL 日志外是否有租户拦截）未在切片中展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_cert` | 无条件 | `certMapper.selectByExample(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L124` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.superAdmin.controller.SuperCertController#certList(java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperCertController.java#L27-L32`
- `[L1 service]` `com.shy.db.service.impl.CertServiceImpl#getCertByShId(java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L59-L62`
- `[L2 service]` `com.shy.db.service.impl.CertTemplateServiceImpl#getCertByShId(java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L105-L108`
- `[L3 service]` `com.shy.db.service.impl.CertTemplateServiceImpl#certList(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L110-L125`
