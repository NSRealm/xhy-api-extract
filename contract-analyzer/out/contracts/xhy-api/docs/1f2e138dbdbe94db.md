# `GET /mina/wx/pay/paySetting` — paySetting

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `1f2e138dbdbe94db` |
| 声明路径模板 | `/${minaCp.name}/wx/pay/paySetting` |
| 解析后路径 | `/mina/wx/pay/paySetting` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxPayController#paySetting(java.lang.Integer,java.lang.Long,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxPayController.java#L103-L107` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：8） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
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
| `query` | `shId` | `java.lang.Integer` | 是 | - |  |
| `query` | `subjectId` | `java.lang.Long` | 否 | `0` |  |
| `query` | `type` | `java.lang.Integer` | 是 | - |  |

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
        "subjectId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer",
          "description": "配置主体id，后续扩展用 0-协会通用"
        },
        "payAccountId": {
          "type": [
            "integer",
            "null"
          ],
          "description": "支付账户id,payMch表主键id"
        },
        "offlineAccountId": {
          "type": [
            "integer",
            "null"
          ],
          "description": "对公账户的id, 默认 0 显示全部 corporate_account表的id"
        },
        "canInvoice": {
          "type": [
            "integer",
            "null"
          ],
          "description": "缴费是否可以开发票 0全部不可开发票 1仅对公转账开票 2全部可开票 3仅限单位开票"
        },
        "type": {
          "type": [
            "integer",
            "null"
          ],
          "description": "支付设置主体类型 与订单类型一致"
        },
        "enableSpecialTicket": {
          "type": [
            "boolean",
            "null"
          ],
          "description": "是否可开专票"
        },
        "p2pOnly": {
          "type": [
            "boolean",
            "null"
          ],
          "description": "个人缴费是否仅限申请个人发票"
        },
        "ticketMust": {
          "type": [
            "boolean",
            "null"
          ],
          "description": "发票必填 默认 0 开启后小程序申请发票必填，不能取消"
        },
        "offlinePay": {
          "type": [
            "boolean",
            "null"
          ],
          "description": "是否开启对公转账"
        },
        "b2bPayOnly": {
          "type": [
            "boolean",
            "null"
          ],
          "description": "单位会员缴纳会费是否仅限对公转账"
        },
        "livePay": {
          "type": [
            "boolean",
            "null"
          ],
          "description": "是否开启现场缴费"
        },
        "payInstruction": {
          "type": [
            "string",
            "null"
          ],
          "description": "支付说明"
        },
        "payFinishedPopupTip": {
          "type": [
            "string",
            "null"
          ],
          "description": "支付完成弹出提示"
        },
        "payTicketMust": {
          "type": [
            "boolean",
            "null"
          ],
          "description": "支付凭证是否必填"
        },
        "applyForInvoice": {
          "type": [
            "boolean",
            "null"
          ],
          "description": "是否默认申请发票"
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
        "displayedAsTicket": {
          "type": [
            "boolean",
            "null"
          ],
          "description": "是否显示为票据"
        },
        "invoiceName": {
          "type": [
            "string",
            "null"
          ],
          "description": "单独设置的开票名称，多个用英文逗号分隔"
        },
        "invoiceNameList": {
          "type": "array",
          "items": {
            "type": [
              "string",
              "null"
            ]
          },
          "description": "开票项目名称选项（由 invoice_name 拆分），仅 C 端返回，不落库"
        },
        "companyDiscount": {
          "type": [
            "number",
            "null"
          ],
          "description": "单位优惠金额(元)，null表示关闭，>=0表示开启"
        },
        "companyDiscountCompanies": {
          "type": [
            "string",
            "null"
          ],
          "description": "参与优惠的单位清单，逗号或换行分隔"
        },
        "allowDeferPay": {
          "type": [
            "boolean",
            "null"
          ],
          "description": "是否允许暂不缴费：false否 true是，默认关闭。开启后小程序本人报名可先提交后支付"
        }
      },
      "x-javaType": "com.shy.db.entity.ZpPayInvoiceSetting"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：会员端查询支付开票配置的只读接口，GET /mina/wx/pay/paySetting，按 shId、subjectId、type 查询 zp_pay_invoice_setting，未配置时返回内置默认配置，并把 invoiceName 拆成列表下发。安全链按 mina_bearer_or_legacy 放行（/mina/** 匿名准入、Bearer 会话或开发环境内网免登）。无写库与跨服务调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 接收 @RequestParam 参数 shId（必填）、subjectId（默认 0）、type（必填），经 /mina/** 匿名准入、Bearer/内网免登与请求签名校验后进入控制器。 | /mina/wx/pay/paySetting, shId, subjectId, type | 三个参数完成绑定，缺失或类型错误交由全局异常处理器转换 | `xhy-api/src/main/java/com/shy/wx/controller/WxPayController.java#L103-L104`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85` |
| 2 | 无条件（前置校验通过后执行） | getQueryType 归一订单类型：type 等于 OrderTypeEnum.MEMBER_APPLY 时改查 MEMBER_FEE，其余原样返回。 | OrderTypeEnum | 得到查询用的 queryType | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayInvoiceSettingServiceImpl.java#L81-L86` |
| 3 | 无条件（前置校验通过后执行） | 按 shId、subjectId、queryType、deleted=0 组装 example，调用 settingMapper.selectByExampleLimitOne(example) 读取 zp_pay_invoice_setting，最多一条。 | zp_pay_invoice_setting | 返回匹配的开票配置记录或 null | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayInvoiceSettingServiceImpl.java#L44-L51` |
| 4 | 仅在 setting == null 成立时触发 | 命中兜底分支 getDefaultSetting：内存构造默认对象（canInvoice=0、enableSpecialTicket=false、offlinePay=true、b2bPayOnly=false、payAccountId=-1、allowDeferPay=false），不写库。 | ZpPayInvoiceSetting | 返回默认配置对象，接口不报错 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayInvoiceSettingServiceImpl.java#L27-L35`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayInvoiceSettingServiceImpl.java#L88-L102` |
| 5 | 无条件（前置校验通过后执行） | fillClientInvoiceNames 调 splitInvoiceNames 按英文逗号拆分 invoiceName 并去重去空，回填 invoiceNameList，同时把 invoiceName 收敛为第一项（兼容老小程序）。 | ZpPayInvoiceSetting.invoiceName, invoiceNameList | 配置对象带有完整开票项目名列表与首项名称 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/util/InvoiceNameUtils.java#L66-L76`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/util/InvoiceNameUtils.java#L27-L36` |
| 6 | 无条件（前置校验通过后执行） | 用 ResponseUtil.ok(detail) 包装 getClientDetail 的结果返回。 | ResponseUtil.ok | HTTP 200、业务码 0，data 为开票配置（或默认配置） | `xhy-api/src/main/java/com/shy/wx/controller/WxPayController.java#L105-L107`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.3 边界条件与异常分支

- 缺少必填参数 shId 或 type → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- shId/subjectId/type 参数类型转换失败 → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- 按 shId+subjectId+type 未配置开票设置 → 返回 HTTP 200、业务码 0，data 为默认配置（canInvoice=0、payAccountId=-1 等）（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayInvoiceSettingServiceImpl.java#L88-L102`, `xhy-api/src/main/java/com/shy/wx/controller/WxPayController.java#L105-L106`）

### 5.4 静态不可判定 / 待核实项

- OrderTypeEnum 各枚举的 orderType 数值未在切片内展开，归一逻辑仅按类名推断
- getDetail 与 getPayInvoiceSetting 内部各自调用 getQueryType，存在重复归一
- invoiceName 仅按英文逗号拆分，是否兼容其它分隔符未展开
- 发票接收人表单等未在返回切片中的字段是否被剔除无法从切片确认

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_pay_invoice_setting` | 无条件 | `settingMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayInvoiceSettingServiceImpl.java#L50` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxPayController#paySetting(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/wx/controller/WxPayController.java#L103-L107`
- `[L1 service]` `com.shy.db.service.impl.PayInvoiceSettingServiceImpl#getClientDetail(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayInvoiceSettingServiceImpl.java#L37-L42`
- `[L2 service]` `com.shy.db.service.impl.PayInvoiceSettingServiceImpl#getDetail(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayInvoiceSettingServiceImpl.java#L27-L35`
- `[L2 other]` `com.shy.db.pay.util.InvoiceNameUtils#fillClientInvoiceNames(com.shy.db.entity.ZpPayInvoiceSetting)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/util/InvoiceNameUtils.java#L66-L76`
- `[L3 service]` `com.shy.db.service.impl.PayInvoiceSettingServiceImpl#getQueryType(java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayInvoiceSettingServiceImpl.java#L81-L86`
- `[L3 service]` `com.shy.db.service.impl.PayInvoiceSettingServiceImpl#getPayInvoiceSetting(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayInvoiceSettingServiceImpl.java#L44-L51`
- `[L3 service]` `com.shy.db.service.impl.PayInvoiceSettingServiceImpl#getDefaultSetting(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayInvoiceSettingServiceImpl.java#L88-L102`（条件：`L31 if (setting == null)`）
- `[L3 other]` `com.shy.db.pay.util.InvoiceNameUtils#splitInvoiceNames(java.lang.String)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/util/InvoiceNameUtils.java#L27-L36`
