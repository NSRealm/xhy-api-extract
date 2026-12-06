# `GET /admin/eleInvoice/eleInvoiceInfo` — 获取自动开票配置

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `b08fbe5d0ae8befd` |
| 声明路径模板 | `/admin/eleInvoice/eleInvoiceInfo` |
| 解析后路径 | `/admin/eleInvoice/eleInvoiceInfo` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminEleInvoiceController#eleInvoiceInfo(java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminEleInvoiceController.java#L42-L46` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：2） |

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

调用方无显式业务参数。

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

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
        "tenantId": {
          "type": [
            "string",
            "null"
          ]
        },
        "eiUsername": {
          "type": [
            "string",
            "null"
          ]
        },
        "eiPassword": {
          "type": [
            "string",
            "null"
          ]
        },
        "openOn": {
          "type": [
            "integer",
            "null"
          ],
          "description": "是否启用"
        },
        "autoInvoice": {
          "type": [
            "integer",
            "null"
          ],
          "description": "是否自动开票"
        },
        "taxNo": {
          "type": [
            "string",
            "null"
          ]
        },
        "taxName": {
          "type": [
            "string",
            "null"
          ]
        },
        "accessToken": {
          "type": [
            "string",
            "null"
          ]
        },
        "refreshToken": {
          "type": [
            "string",
            "null"
          ]
        },
        "thirdType": {
          "type": [
            "integer",
            "null"
          ],
          "description": "第三方类型 1 票税通 2航天诺诺"
        },
        "expireIn": {
          "type": [
            "string",
            "null"
          ],
          "format": "date-time",
          "x-pattern": "yyyy-MM-dd HH:mm:ss"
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
            "integer",
            "null"
          ]
        },
        "clerk": {
          "type": "array",
          "items": {
            "type": "object",
            "properties": {
              "jAppId": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "开票设备的appId"
              },
              "jAlias": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "开票设备别名"
              },
              "plx": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "开票类型"
              },
              "bsryxm": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "办税人姓名（票税通设备所属开票人；开票时作为 maker 的权威来源，替代配置值）"
              }
            },
            "x-javaType": "com.shy.db.eleInvoice.dto.AppIdVo"
          },
          "description": "办税员信息"
        },
        "specialInfo": {
          "type": "object",
          "properties": {
            "deviceId": {
              "type": [
                "string",
                "null"
              ]
            },
            "preferPolicySign": {
              "type": [
                "string",
                "null"
              ],
              "description": "税收优惠策略优惠政策标识 (0-否 ; 1-是)"
            },
            "preferPolicyName": {
              "type": [
                "string",
                "null"
              ],
              "description": "税收优惠策略"
            },
            "sellerBank": {
              "type": [
                "string",
                "null"
              ],
              "description": "开户银行"
            },
            "sellerBankNo": {
              "type": [
                "string",
                "null"
              ],
              "description": "银行账户"
            },
            "sellerAddr": {
              "type": [
                "string",
                "null"
              ],
              "description": "销方地址"
            },
            "sellerPhone": {
              "type": [
                "string",
                "null"
              ],
              "description": "销方电话"
            },
            "maker": {
              "type": [
                "string",
                "null"
              ],
              "description": "开票人（数电电票时若有值，会显示在生成的PDF/OFD备注栏中）"
            },
            "reviewer": {
              "type": [
                "string",
                "null"
              ],
              "description": "复核人（数电电票时若有值，会显示在生成的PDF/OFD备注栏中）"
            },
            "payee": {
              "type": [
                "string",
                "null"
              ],
              "description": "收款人（数电电票时若有值，会显示在生成的PDF/OFD备注栏中）"
            },
            "taxCode": {
              "type": [
                "string",
                "null"
              ],
              "description": "税收编码"
            },
            "taxCodeName": {
              "type": [
                "string",
                "null"
              ],
              "description": "税收编码名称"
            },
            "taxRate": {
              "type": [
                "number",
                "null"
              ],
              "description": "税率，注：1、纸票清单红票存在为null的情况；2、二手车发票税率为null或者0"
            },
            "fixedNotes": {
              "type": [
                "string",
                "null"
              ],
              "description": "开票固定备注"
            },
            "goodsUnit": {
              "type": [
                "string",
                "null"
              ],
              "description": "开票项目单位"
            },
            "noteFields": 
... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：GET /admin/eleInvoice/eleInvoiceInfo 是管理端查询自动开票配置的接口，要求管理端 Bearer 认证、主体类型校验与请求签名，并通过 @RequestShId 注入当前租户 shId。接口以 shId、openOn=1、deleted=0 为条件调用 eleInvoiceMapper.selectByExampleLimitOne(example) 读取 xhy_ele_invoice_info 单条记录，再原样封装进 ResponseUtil.ok 返回。本接口无写库、无远程调用、无事务副作用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（请求进入即执行） | 安全链完成 Bearer 令牌认证与管理端主体校验后，通过 @RequestShId 解析当前登录租户 shId 作为查询条件 | shId, 管理端会话 | 认证通过得到管理员身份；注入失败抛 NoAuthorityException，返回 HTTP 200、业务码 426 | `xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95` |
| 2 | 无条件（shId 注入成功后执行） | 调用 eleInvoiceService.getByShId(shId)，以 shId、openOn=1、deleted=0 构造条件执行 eleInvoiceMapper.selectByExampleLimitOne(example) 查询 xhy_ele_invoice_info | xhy_ele_invoice_info | 返回一条配置记录；无匹配记录时返回 null | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/EleInvoiceServiceImpl.java#L51-L58`, `xhy-api/src/main/java/com/shy/admin/controller/AdminEleInvoiceController.java#L42-L46` |
| 3 | 无条件（查询完成后执行） | 返回 ResponseUtil.ok(eleInvoiceInfo)，把查询结果放入 data | HTTP 响应 | 返回 HTTP 200、业务码 0；未开通时 data 为 null | `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`, `xhy-api/src/main/java/com/shy/admin/controller/AdminEleInvoiceController.java#L44-L45` |

### 5.3 边界条件与异常分支

- @RequestShId 上下文注入缺失（NoAuthorityException） → 返回 HTTP 200、业务码 426（上下文注入缺失）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- 当前租户没有 openOn=1、deleted=0 的自动开票配置 → 返回 HTTP 200、业务码 0，data 为 null（不抛业务异常）（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/EleInvoiceServiceImpl.java#L57`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`）

### 5.4 静态不可判定 / 待核实项

- 管理端认证/请求签名拦截失败时的具体响应体未在 digest 中静态给出。
- XhyEleInvoiceInfo 中 token 等敏感字段序列化时是否脱敏，未在切片中体现。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_ele_invoice_info` | 无条件 | `eleInvoiceMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/EleInvoiceServiceImpl.java#L57` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminEleInvoiceController#eleInvoiceInfo(java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminEleInvoiceController.java#L42-L46`
- `[L1 service]` `com.shy.db.service.impl.EleInvoiceServiceImpl#getByShId(java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/EleInvoiceServiceImpl.java#L51-L58`
