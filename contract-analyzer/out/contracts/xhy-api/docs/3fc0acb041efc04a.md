# `GET /admin/chamber/getMBPayInfo` — getMbPayInfo

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `3fc0acb041efc04a` |
| 声明路径模板 | `/admin/chamber/getMBPayInfo` |
| 解析后路径 | `/admin/chamber/getMBPayInfo` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminChamberController#getMbPayInfo(java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminChamberController.java#L214-L218` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：4） |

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
| `tokenShId` | `tenant.shId` | 是 | `java.lang.Integer` |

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
        "shId": {
          "type": [
            "integer",
            "null"
          ],
          "description": "商会id"
        },
        "mainAccount": {
          "type": "object",
          "properties": {
            "id": {
              "type": [
                "integer",
                "null"
              ],
              "description": "主键"
            },
            "shId": {
              "type": [
                "integer",
                "null"
              ],
              "description": "商会id"
            },
            "appid": {
              "type": [
                "string",
                "null"
              ],
              "description": "小程序appid"
            },
            "mchId": {
              "type": [
                "string",
                "null"
              ],
              "description": "商户号"
            },
            "accountName": {
              "type": [
                "string",
                "null"
              ],
              "description": "账户名称"
            },
            "bankCardNo": {
              "type": [
                "string",
                "null"
              ],
              "description": "银行卡号"
            },
            "payCert": {
              "type": [
                "string",
                "null"
              ],
              "description": "商户号"
            },
            "mchKey": {
              "type": [
                "string",
                "null"
              ],
              "description": "秘钥key"
            },
            "deleted": {
              "type": [
                "integer",
                "null"
              ],
              "description": "是否软删除1表示删除"
            },
            "type": {
              "type": [
                "integer",
                "null"
              ],
              "description": "支付账号类型 1 微信支付独立商户 2 微信支付特约商户 3 mb分账总账户 4 分账子账户 5汇付天下 6移领 7 富友支付 494 华夏银行定制"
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
            "certUpload": {
              "type": [
                "boolean",
                "null"
              ]
            },
            "wxV3CertUpload": {
              "type": [
                "boolean",
                "null"
              ]
            }
          },
          "x-javaType": "com.shy.db.entity.TkPayMch",
          "description": "总账户信息"
        },
        "subAccounts": {
          "type": "array",
          "items": {
            "type": "object",
            "properties": {
              "id": {
                "type": [
                  "integer",
                  "null"
                ],
                "description": "主键"
              },
              "shId": {
                "type": [
                  "integer",
                  "null"
                ],
                "description": "商会id"
              },
              "appid": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "小程序appid"
              },
              "mchId": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "商户号"
              },
              "accountName": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "账户名称"
              },
              "bankCardNo": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "银行卡号"
              },
              "payCert": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "商户号"
              },
              "mchKey": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "秘钥key"
              },
              "deleted": {
                "type": [
                  "integer",
                  "null"
                ],
                "description": "是否软删除1表示删除"
              },
              "type": {
                "type": [
                  "integer",
                  "null"
                ],
                "description": "支付账号类型 1 微信支付独立商户 2 微信支付特约商户 3 mb分账总账户 4 分账子账户 5汇付天下 6移领 7 富友支付 494 华夏银行定制"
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
              "certUpload": {
                "type": [
                  "boolean",
                  "null"
                ]
              },
              "wxV3CertUpload": {
                "type": [
                  "boolean",
                  "null"
                ]
              }
            },
            "x-javaType": "com.shy.db.entity.TkPayMch"
          },
          "description": "子账户信息"
        }
      },
      "x-javaType": "com.shy.db.vo.MallBookPayMchVo"
    }
  },
  "required": [
    "data",
    "errmsg",
    "errno"
  ],
  "additionalProperties": fal
... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端接口 GET /admin/chamber/getMBPayInfo，按当前登录租户 shId 返回商城分账账户视图 MallBookPayMchVo（主账户 + 子账户列表）。需 Bearer 管理端认证与请求签名校验；两次查询 zp_pay_mch，无写库与跨服务调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 安全链完成 Bearer 管理端认证与签名校验后，@RequestShId 解析器把当前登录租户 ID 注入 tokenShId | tenant.shId | tokenShId 为当前登录租户 ID；上下文缺失时抛 NoAuthorityException | `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`, `xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39` |
| 2 | 无条件（前置校验通过后执行） | 控制器调用 payMchService.getMBPayInfo(tokenShId)，新建 MallBookPayMchVo 作为返回视图 | MallBookPayMchVo | 进入分账账户组装逻辑 | `xhy-api/src/main/java/com/shy/admin/controller/AdminChamberController.java#L215-L217` |
| 3 | 无条件（前置校验通过后执行） | 查询主账户：getByShId(shId,3) 构造 ZPExample（shId、andNotEqualTo("type",4)、deleted=0），执行 payMchMapper.selectByExampleLimitOne(example) 读取 zp_pay_mch 单条 | zp_pay_mch | 得到主账户 TkPayMch（可能为 null） | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayMchServiceImpl.java#L37-L39`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayMchServiceImpl.java#L39` |
| 4 | 无条件（前置校验通过后执行） | 查询子账户：getMBSubAccounts(shId) 构造 ZPExample（shId、type=4、deleted=0），执行 payMchMapper.selectByExample(example) 读取 zp_pay_mch 列表 | zp_pay_mch | 得到该协会全部分账子商户列表 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayMchServiceImpl.java#L183-L186`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayMchServiceImpl.java#L186` |
| 5 | 无条件（前置校验通过后执行） | mchVo.setMainAccount(mainAccount) 与 mchVo.setSubAccounts(subAccounts) 组装视图，控制器 ResponseUtil.ok(mchVo) 返回 | MallBookPayMchVo, HTTP response | 返回 HTTP 200、业务码 0，data 含主账户与子账户列表 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayMchServiceImpl.java#L140-L142`, `xhy-api/src/main/java/com/shy/admin/controller/AdminChamberController.java#L216-L217` |

### 5.3 边界条件与异常分支

- 该协会无 type!=4、deleted=0 的 zp_pay_mch 记录 → 返回 HTTP 200、业务码 0，data.mainAccount 为 null（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayMchServiceImpl.java#L137`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayMchServiceImpl.java#L140`）
- 该协会无 type=4 的分账子商户 → 返回 HTTP 200、业务码 0，data.subAccounts 为空数组（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayMchServiceImpl.java#L186`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayMchServiceImpl.java#L141`）
- @RequestShId 上下文注入失败（NoAuthorityException） → 返回 HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）

### 5.4 静态不可判定 / 待核实项

- getByShId(shId, type) 的 type 形参未参与 ZPExample 条件，主账户实际只按 shId、type!=4、deleted=0 过滤
- selectByExampleLimitOne 的排序与 limit 实现位于通用 Mapper，digest 未展开

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_pay_mch` | 无条件 | `payMchMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayMchServiceImpl.java#L39` |
| `read` (SELECT) | `zp_pay_mch` | 无条件 | `payMchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayMchServiceImpl.java#L186` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminChamberController#getMbPayInfo(java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminChamberController.java#L214-L218`
- `[L1 service]` `com.shy.db.service.impl.PayMchServiceImpl#getMBPayInfo(java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayMchServiceImpl.java#L128-L143`
- `[L2 service]` `com.shy.db.service.impl.PayMchServiceImpl#getByShId(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayMchServiceImpl.java#L35-L40`
- `[L2 service]` `com.shy.db.service.impl.PayMchServiceImpl#getMBSubAccounts(java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayMchServiceImpl.java#L177-L187`
