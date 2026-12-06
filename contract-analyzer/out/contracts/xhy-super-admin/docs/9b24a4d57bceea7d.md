# `GET /superAdmin/payMch/payInfo` — 获取微信支付账号列表，不含分账子账号

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-super-admin` (`xhy-super-admin`, 端口 `8088`) |
| 路由 ID | `9b24a4d57bceea7d` |
| 声明路径模板 | `/superAdmin/payMch/payInfo` |
| 解析后路径 | `/superAdmin/payMch/payInfo` |
| 访问边界 | 超管主体（isAdmin ≥ 2） |
| 处理方法 | `com.shy.superAdmin.controller.SuperPayMchController#payInfo(java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperPayMchController.java#L28-L33` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：2） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：超管端根据商会 ID（shId）只读查询未删除且不含分账子账号（type!=4）的微信支付账号列表。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | GET /superAdmin/payMch/payInfo 请求进入过滤链与参数绑定阶段 | 依次执行全局 IP+URI 频控与官网关闭开关、开发环境内网直连免登租户注入、Bearer 令牌认证（Redis 会话）、超管端主体类型校验（/superAdmin）及非 String @RequestParam 空白串转 null 参数解析 | shId | 认证鉴权通过并绑定 Integer shId；若缺少必填参数返回业务码 443，类型转换/绑定失败返回业务码 445（HTTP 200） | `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperPayMchController.java#L28-L30` |
| 2 | Controller 方法执行 | 接收 shId 并调用 payMchService.getByShId(shId) | PayMchServiceImpl#getByShId | 进入 PayMchServiceImpl.getByShId(shId) | `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperPayMchController.java#L30-L31` |
| 3 | 进入 Service 查询逻辑 | 构造 ZPExample(TkPayMch.class)，设置 shId=shId、deleted=0 且 type!=4 条件，调用 payMchMapper.selectByExample(example) | `zp_pay_mch` | 从表 `zp_pay_mch` 查询得到不含分账子账号的 List<TkPayMch> | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayMchServiceImpl.java#L66-L69` |
| 4 | 查询完成返回 Controller | 调用 ResponseUtil.ok(mchList) 返回查询结果 | ResponseUtil.ok | 返回 HTTP 200、业务码 0 的 JSON 响应 | `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperPayMchController.java#L32` |

### 5.2 副作用汇总

- **db_read** ``zp_pay_mch``：按 shId、deleted=0 且 type!=4 只读查询表 `zp_pay_mch`（SELECT），无数据库写入或外部 Feign 调用。（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayMchServiceImpl.java#L66-L69`）

### 5.3 边界条件与异常分支

- 缺少必填查询参数 shId → 静态契约表明由 MissingServletRequestParameterException 交 GlobeExceptionHandler 处理，返回 HTTP 200、业务码 443。（`xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperPayMchController.java#L30`）
- shId 为空白串或参数类型转换/绑定失败 → 非 String 类型 @RequestParam 空白串转 null 解析器会将空白串转为 null；若发生 MethodArgumentTypeMismatchException，静态契约表明由 GlobeExceptionHandler 返回 HTTP 200、业务码 445。（`xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperPayMchController.java#L30`）

### 5.4 静态不可判定 / 待核实项

- ZPExample.Criteria#andEqualTo 在 shId 为 null 时的条件处理逻辑未在源码切片中展开。
- ResponseUtil.ok 与 GlobeExceptionHandler 的内部实现未在源码切片中展开，响应码 0/443/445 依据静态契约 responses 字段。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_pay_mch` | 无条件 | `payMchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayMchServiceImpl.java#L69` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.superAdmin.controller.SuperPayMchController#payInfo(java.lang.Integer)` → `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperPayMchController.java#L28-L33`
- `[L1 service]` `com.shy.db.service.impl.PayMchServiceImpl#getByShId(java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayMchServiceImpl.java#L64-L70`
