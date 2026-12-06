# `POST /admin/pay/create` — 创建订单

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `3ab3bebbf2095bc7` |
| 声明路径模板 | `/admin/pay/create` |
| 解析后路径 | `/admin/pay/create` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminPayController#createOrder(com.shy.common.dto.ChamberOrderDto,java.lang.Long,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminPayController.java#L65-L76` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：64） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 80 | `paramInjection` | `param.request-sh-id` | 服务端从登录令牌主体向标注 @RequestShId 的 Integer 形参注入当前租户 shId，彻底忽略前端传入的 shId 参数；默认 required=true，无租户归属（未登录或平台身份 shId<=0/null）直接返回 426 拒绝。 |
| 80 | `paramInjection` | `param.request-user` | 服务端从登录会话自动向标注 @RequestUser 的 Long 形参注入当前用户 userId（调用方无需也不能通过请求参数伪造）；value=true 时要求已登录且已绑定用户，value=false 时游客默认注入 0L。 |
| 80 | `bodyRewrite` | `tenant.body-sh-id-rewrite` | 在 com.shy.admin.controller 与 com.shy.minaAdmin.controller 下，对实现 TenantShIdBody 的非空 @RequestBody 对象（未标 @KeepBodyShId），于参数校验前强制调用 setShId(AuthContext.current().requireShId()) 用当前登录租户覆盖请求体中的 shId；调用方传入的 shId 将被忽略，无租户登录态（含平台/超管身份 shId<=0/null）直接返回 426。 改写字段: `shId` |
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
| `body` | `orderDto` | `com.shy.common.dto.ChamberOrderDto` | 是 | - |  |

#### 请求对象展开：`orderDto` (`com.shy.common.dto.ChamberOrderDto`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `shId` | `java.lang.Integer` | 是 | NotNull |  |
| `goodsId` | `java.util.List<java.lang.Integer>` | 是 | NotEmpty |  |
| `activityId` | `java.lang.Long` | 否 | - |  |
| `note` | `java.lang.String` | 否 | - |  |
| `needInvoice` | `boolean` | 否 | - |  |
| `invoiceHeader` | `java.lang.String` | 否 | - | 发票抬头 |
| `taxNumber` | `java.lang.String` | 否 | - | 税号 |
| `mailAddress` | `java.lang.String` | 否 | - | 邮箱地址 |
| `invoiceRemark` | `java.lang.String` | 否 | - | 开票备注 |
| `purchaseType` | `java.lang.Integer` | 否 | - | 购买类型 1-新购 2-续费 |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `userId` | `auth.user` | 是 | `java.lang.Long` |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（10 处） |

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
        "adminId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "totalFee": {
          "type": [
            "number",
            "null"
          ]
        },
        "orderType": {
          "type": [
            "integer",
            "null"
          ]
        },
        "orderSn": {
          "type": [
            "string",
            "null"
          ]
        },
        "note": {
          "type": [
            "string",
            "null"
          ]
        },
        "subjectId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "payNo": {
          "type": [
            "string",
            "null"
          ]
        },
        "payStatus": {
          "type": [
            "integer",
            "null"
          ]
        },
        "refundStatus": {
          "type": [
            "integer",
            "null"
          ]
        },
        "payTime": {
          "type": [
            "string",
            "null"
          ],
          "format": "date-time",
          "x-pattern": "yyyy-MM-dd HH:mm:ss"
        },
        "payTimeManual": {
          "type": [
            "string",
            "null"
          ],
          "format": "date-time",
          "x-pattern": "yyyy-MM-dd HH:mm:ss",
          "description": "财务填报支付时间（对账用，与系统 pay_time 区分）"
        },
        "payee": {
          "type": [
            "integer",
            "null"
          ],
          "description": "财务填报收款方 {@link com.shy.db.enums.PayeeEnum}"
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
        "invoiceRecordId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "proofUrl": {
          "type": [
            "string",
            "null"
          ]
        },
        "contractUrl": {
          "type": [
            "string",
            "null"
          ]
        },
        "payType": {
          "type": [
            "integer",
            "null"
          ]
        },
        "isDeal": {
          "type": [
            "boolean",
            "null"
          ]
        },
        "needInvoice": {
          "type": [
            "boolean",
            "null"
          ]
        },
        "purchaseType": {
          "type": [
            "integer",
            "null"
          ]
        },
        "status": {
          "type": [
            "integer",
            "null"
          ]
        },
        "sslConfigStatus": {
          "type": [
            "integer",
            "null"
          ],
          "description": "SSL 配置状态 0未配置 1配置中 2域名解析 3证书签发 4订单驳回 5证书撤销 6已部署"
        },
        "sslXinOrderId": {
          "type": [
            "string",
            "null"
          ],
          "description": "信查查证书订单 ID"
        },
        "certId": {
          "type": [
            "string",
            "null"
          ],
          "description": "信查查证书 ID，自动更新回调按此匹配"
        },
        "chamberName": {
          "type": [
            "string",
            "null"
          ]
        },
        "goodsName": {
          "type": [
            "string",
            "null"
          ]
        },
        "activityTitle": {
          "type": [
            "string",
            "null"
          ]
        },
        "adminName": {
          "type": [
            "string",
            "null"
          ]
        },
        "adminMobile": {
          "type": [
            "string",
            "null"
          ]
        }
      },
      "x-javaType": "com.shy.db.entity.XhyChamberOrder"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：创建订单接口（POST /admin/pay/create），需管理端 Bearer 令牌认证并通过管理端主体校验、请求签名拦截，租户 ID 由 @RequestShId 注入并覆盖请求体 shId。dealPurchaseType 依据商会首次合同开始时间推断新购/续费后，OrderServiceImpl.insertOrder（@Transactional）构建订单与明细并落库；需要开票时同步生成开票记录与发票抬头表单答案。主要副作用：写 xhy_chamber_order、xhy_chamber_order_item、zp_invoice_record、xhy_form_answer。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | @RequestShId 的 shId 覆盖 orderDto.shId；dealPurchaseType 调 resolvePurchaseTypeByFirstContractStart(shId)，内部 chamberMapper.selectByPrimaryKey(shId) 读 zp_chamber | zp_chamber | purchaseType 为空时按首次合同开始一年内(1)/超期(2)回填，商会或时间缺失则留空 | `xhy-api/src/main/java/com/shy/admin/controller/AdminPayController.java#L65-L75`, `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberProductChargeServiceImpl.java#L65-L77` |
| 2 | 仅在 L1224 if (orderDto.isNeedInvoice()) 时触发 | 校验 invoiceHeader、mailAddress、taxNumber 非空，否则 throw new ValidateException("发票必填项不能为空！") | ChamberOrderDto | HTTP 200、业务码 447 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L1203-L1208` |
| 3 | 无条件（前置校验通过后执行） | goodsId[0] 取首个商品，SequenceUtils.getLongSequence() 生成 orderSn，构建 payStatus=0、payType=2、purchaseType 默认 2 的订单对象 | XhyChamberOrder | 订单对象初始化完成（未落库） | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L1209-L1227`, `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L100-L125` |
| 4 | 仅在 L1224 if (orderDto.isNeedInvoice()) 时触发 | initInvoiceRecord 调 buildInvoiceByLast → orderMapper.getLastInvoiceInfo(shId) 读取 xhy_chamber_order/zp_invoice_record 的上次开票信息 | zp_invoice_record | 得到历史开票快照（税号、抬头、地址、邮箱等），随后以前端入参覆盖 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L610-L611`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L536-L544` |
| 5 | 仅在 L1224 if (orderDto.isNeedInvoice()) 时触发 | invoiceService.addRecord 内 invoiceRecordMapper.insertSelective(record) 写 zp_invoice_record（type=2、状态 TODO、开票对象为协会） | zp_invoice_record | 开票记录落库并回填 order.invoiceRecordId | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L85-L90`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L603-L620` |
| 6 | 仅在 L3254 if (exist.containsKey(entry.getKey())) 时触发 | 发票抬头表单答案经 FormServiceImpl.saveAnswers 执行 answerMapper.batchInsertSelectiveWithoutGeneratedKeys / batchUpdateSelective / updateByExampleSelective 写 xhy_form_answer | xhy_form_answer | 表单答案新增或更新；recordId/shId/formId/answers 缺失或重复提交抛 447 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572` |
| 7 | 仅在 L624 if (order.getId() != null) 时触发 | orderMapper.updateByPrimaryKeySelective(order) 回填 invoiceRecordId 到 xhy_chamber_order（新建订单此时主键为空，通常不执行） | xhy_chamber_order | 订单更新开票记录 ID | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L622-L626`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/support/OrderWriteSupport.java#L35` |
| 8 | 无条件（前置校验通过后执行） | orderMapper.insertSelective(order) 写 xhy_chamber_order 并回填自增主键 | xhy_chamber_order | 订单落库，orderSn/金额/支付状态持久化 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L1228` |
| 9 | 无条件（前置校验通过后执行） | orderItemService.insertBatch(singletonList(item)) 内 orderItemMapper.insertSelective(item) 写 xhy_chamber_order_item | xhy_chamber_order_item | 订单明细落库（buyNum=1、总价=商品价） | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderItemServiceImpl.java#L51-L62`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L1231-L1240` |
| 10 | 无条件（前置校验通过后执行） | ResponseUtil.ok(order) 返回新建订单对象 | ResponseUtil | HTTP 200、业务码 0、data 为新订单 | `xhy-api/src/main/java/com/shy/admin/controller/AdminPayController.java#L74-L75`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **db_write** `xhy_chamber_order`：orderMapper.insertSelective(order) 新建订单；orderMapper.updateByPrimaryKeySelective(order) 回填 invoiceRecordId（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L1228`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/support/OrderWriteSupport.java#L35`）
- **db_write** `xhy_chamber_order_item`：orderItemMapper.insertSelective(item) 逐条插入订单明细（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderItemServiceImpl.java#L60`）
- **db_write** `zp_invoice_record`：invoiceRecordMapper.insertSelective(record) 写入开票记录（状态 TODO）（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L89`）
- **db_write** `xhy_form_answer`：answerMapper.batchInsertSelectiveWithoutGeneratedKeys / batchUpdateSelective / updateByExampleSelective 写发票抬头表单答案（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572`）
- **redis** `Constants.FIELD_OPTION_COUNT + 字段/选项 ID`：表单读侧 redisUtil.get 与写侧 redisUtil.incr 维护选项已选数量缓存（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`）
- **transaction** `OrderServiceImpl.insertOrder / InvoiceServiceImpl.addRecord / FormServiceImpl.saveAnswers`：@Transactional(rollbackFor=Exception.class) 覆盖订单创建，开票记录与表单答案各自在嵌套事务内写入（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L1201`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L86`）

### 5.3 边界条件与异常分支

- isNeedInvoice 为真但发票抬头/邮箱/税号为空 → HTTP 200、业务码 447，提示 发票必填项不能为空（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L1206`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）
- 序列号生成时系统时钟回拨（nowTime < lastStamp） → HTTP 200，抛 RuntimeException 由全局异常处理返回错误（`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103`）
- 发票抬头解析后无有效企业信息（无效税号） → HTTP 200、业务码 447，提示 发票信息保存失败，无效的税号（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L129`）
- 发票抬头匹配不到企业信息 → HTTP 200、业务码 447，提示 发票信息保存失败，发票抬头错误（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L134`）
- 保存表单答案时 recordId/shId/formId/answers 为空 → HTTP 200、业务码 447，提示对应字段不能为空（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3232`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3235`）
- 同一用户重复提交表单答案 → HTTP 200、业务码 447，提示 您已提交，请勿重复提交（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3240`）
- 单选/多选选项已选数量超过上限 → HTTP 200、业务码 447，提示 选项数量已满（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296`）
- 请求未携带有效管理端令牌或租户上下文注入失败 → HTTP 200、业务码 426（上下文注入缺失）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）

### 5.4 静态不可判定 / 待核实项

- InvoiceServiceImpl.dealFormAnswer 方法体被切片截断，税号/抬头校验的完整链路依据 businessThrows 推断。
- 发票抬头表单答案落库的触发条件（invoiceHeaderAnswer 非空）位于被截断的 addRecord 流程内。
- ChamberOrderDto.goodsId 为空时缺少显式校验，可能抛运行时异常，闭包内无对应业务码。
- 发票抬头企业信息查询 CompanyInfoQuery.searchByCompanyName 的外部依赖实现未展开。
- Redis 选项计数仅在字段启用计数（counterEnable）时生效，具体开关配置未展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_chamber_order` | 无条件 | `orderMapper.insertSelective(order)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L1228` |
| `write` (DML) | `xhy_chamber_order_item` | 无条件 | `orderItemMapper.insertSelective(item)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderItemServiceImpl.java#L60` |
| `read` (SELECT) | `zp_chamber` | 无条件 | `chamberMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L112` |
| `read` (SELECT) | `xhy_chamber_order_item` | L589 if (order.getId() != null) | `orderItemMapper.selectByExample(example)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderItemServiceImpl.java#L34` |
| `write` (DML) | `zp_invoice_record` | L1224 if (orderDto.isNeedInvoice()) | `invoiceRecordMapper.insertSelective(record)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L89` |
| `read` (SELECT) | `xhy_chamber_order` | L1224 if (orderDto.isNeedInvoice()) | `orderMapper.getLastInvoiceInfo(shId)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L543` / XML `xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/XhyChamberOrderMapper.xml#L182-188` |
| `read` (SELECT) | `zp_invoice_record` | L1224 if (orderDto.isNeedInvoice()) | `orderMapper.getLastInvoiceInfo(shId)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L543` / XML `xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/XhyChamberOrderMapper.xml#L182-188` |
| `write` (DML) | `xhy_chamber_order` | L624 if (order.getId() != null) | `orderMapper.updateByPrimaryKeySelective(order)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/support/OrderWriteSupport.java#L35` |
| `read` (SELECT) | `xhy_global_config` | L1224 if (orderDto.isNeedInvoice()) | `xhyGlobalConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberConfigReadSpiImpl.java#L22` |
| `read` (SELECT) | `xhy_global_form_config` | L1224 if (orderDto.isNeedInvoice()) | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_form_answer` | L106 if (record.getInvoiceHeaderAnswer() != null) | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227` |
| `read` (SELECT) | `xhy_form_field` | L106 if (record.getInvoiceHeaderAnswer() != null) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487` |
| `read` (SELECT) | `xhy_form_field` | L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L242` |
| `read` (SELECT) | `xhy_form_answer` | L4436 if (CollUtil.isNotEmpty(conditions)) | `answerMapper.getByConditions(formId,userId,conditions,result)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4351` / XML `xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L42-48` |
| `read` (SELECT) | `xhy_form_field` | L106 if (record.getInvoiceHeaderAnswer() != null) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_form_field` | L106 if (record.getInvoiceHeaderAnswer() != null) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1497` |
| `write` (DML) | `xhy_form_answer` | L3254 if (exist.containsKey(entry.getKey())) | `answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456` |
| `write` (DML) | `xhy_form_answer` | L3254 if (exist.containsKey(entry.getKey())) | `answerMapper.batchUpdateSelective(updateList)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572` |
| `write` (DML) | `xhy_form_answer` | L3254 if (exist.containsKey(entry.getKey())) | `answerMapper.updateByExampleSelective(answer,example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564` |
| `read` (SELECT) | `xhy_user` | L3260 if (updateUserInfo) | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1204 if (StringUtils.isBlank(orderDto.getInvoiceHeader()) \|\| StringUtils.isBlank(orderDto.getMailAddress()) \|...) | `new ValidateException("发票必填项不能为空！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L1206` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L128 if (CollUtil.isEmpty(businessInfos)) | `new ValidateException("发票信息保存失败，无效的税号！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L129` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L133 if (businessInfo == null) | `new ValidateException("发票信息保存失败，发票抬头错误！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L134` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L106 if (record.getInvoiceHeaderAnswer() != null) | `AssertUtils.error(formAnswers.getRecordId() == null,"recordId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3232` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L106 if (record.getInvoiceHeaderAnswer() != null) | `AssertUtils.error(formAnswers.getShId() == null,"shId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3233` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L106 if (record.getInvoiceHeaderAnswer() != null) | `AssertUtils.error(formAnswers.getFormId() == null,"formId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3234` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L106 if (record.getInvoiceHeaderAnswer() != null) | `AssertUtils.error(formAnswers.getAnswers() == null,"表单答案不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3235` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | `AssertUtils.error(!pass,"您已提交，请勿重复提交")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3240` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1294 if (diff < 0) | `AssertUtils.error(count == null \|\| Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L3260 if (updateUserInfo) | `new ValidateException(message)` | `xhy-common/src/main/java/com/shy/common/util/FunctionUtils.java#L20` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L1201`), `@Transactional` (`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L86`), `@Transactional` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3230`)
- **事件 / Redis / MQ 交互**：`publishEvent` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5221`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295`); `incr` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/64 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminPayController#createOrder(com.shy.common.dto.ChamberOrderDto,java.lang.Long,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminPayController.java#L65-L76`
- `[L1 controller]` `com.shy.admin.controller.AdminPayController#dealPurchaseType(com.shy.common.dto.ChamberOrderDto)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminPayController.java#L78-L89`
- `[L1 service]` `com.shy.db.service.impl.OrderServiceImpl#insertOrder(com.shy.common.dto.ChamberOrderDto,java.lang.Long)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L1200-L1243`
- `[L2 service]` `com.shy.db.service.impl.ChamberProductChargeServiceImpl#resolvePurchaseTypeByFirstContractStart(java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberProductChargeServiceImpl.java#L65-L77`
- `[L2 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`
- `[L2 service]` `com.shy.db.service.impl.OrderServiceImpl#initInvoiceRecord(com.shy.db.entity.XhyChamberOrder,com.shy.common.dto.ChamberOrderDto,com.shy.db.enums.XhyCompanyEnum)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L577-L629`（条件：`L1224 if (orderDto.isNeedInvoice())`）
- `[L2 service]` `com.shy.db.service.impl.OrderItemServiceImpl#insertBatch(java.util.List)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderItemServiceImpl.java#L51-L62`
- `[L3 service]` `com.shy.db.service.impl.ChamberServiceImpl#findById(java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L110-L113`
- `[L3 other]` `com.shy.common.util.SequenceUtils#getNowTime()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171`
- `[L3 other]` `com.shy.common.util.SequenceUtils#getNextMill()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167`（条件：`L110 if (sequence == 0L)`）
- `[L3 service]` `com.shy.db.service.impl.OrderItemServiceImpl#listByOrderId(java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderItemServiceImpl.java#L26-L35`（条件：`L589 if (order.getId() != null)`）
- `[L3 service]` `com.shy.db.service.impl.OrderServiceImpl#buildInvoiceByLast(java.lang.Integer,com.shy.db.entity.ZpInvoiceRecord)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L631-L652`（条件：`L1224 if (orderDto.isNeedInvoice())`）
- `[L3 service]` `com.shy.db.service.impl.InvoiceServiceImpl#addRecord(com.shy.db.entity.ZpInvoiceRecord)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L85-L90`（条件：`L1224 if (orderDto.isNeedInvoice())`）
- `[L3 service]` `com.shy.db.service.impl.OrderServiceImpl#updateOrder(com.shy.db.entity.XhyChamberOrder,boolean)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L125-L130`（条件：`L624 if (order.getId() != null)`）
- `[L4 service]` `com.shy.db.service.impl.OrderServiceImpl#getLastInvoiceInfo(java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L536-L544`（条件：`L1224 if (orderDto.isNeedInvoice())`）
- `[L4 service]` `com.shy.db.service.impl.InvoiceServiceImpl#dealFormAnswer(com.shy.db.entity.ZpInvoiceRecord)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L103-L137`（条件：`L1224 if (orderDto.isNeedInvoice())`）
- `[L4 component]` `com.shy.db.service.support.OrderWriteSupport#updateOrder(com.shy.db.entity.XhyChamberOrder,boolean)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/support/OrderWriteSupport.java#L26-L36`（条件：`L624 if (order.getId() != null)`）
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584`（条件：`L1224 if (orderDto.isNeedInvoice())`）
- `[L5 service]` `com.shy.db.service.impl.InvoiceServiceImpl#getFormId(com.shy.db.entity.ZpInvoiceRecord,com.shy.db.entity.XhyGlobalFormConfig)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L229-L232`（条件：`L106 if (record.getInvoiceHeaderAnswer() != null)`）
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#saveAnswers(com.shy.db.entity.XhyFormAnswer,boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3229-L3264`（条件：`L106 if (record.getInvoiceHeaderAnswer() != null)`）
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#getFieldPropertyAnswer(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1436-L1442`（条件：`L106 if (record.getInvoiceHeaderAnswer() != null)`）
- `[L5 other]` `com.shy.common.util.ReflectUtils#setProps(java.util.Map,java.lang.Object[])` → `xhy-common/src/main/java/com/shy/common/util/ReflectUtils.java#L33-L72`（条件：`L106 if (record.getInvoiceHeaderAnswer() != null)`）
- `[L5 service]` `com.shy.db.chamber.spi.ChamberConfigReadSpiImpl#getGlobalConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberConfigReadSpiImpl.java#L17-L29`（条件：`L1224 if (orderDto.isNeedInvoice())`）
- `[L5 other]` `com.shy.common.util.CompanyInfoQuery#searchByCompanyName(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/CompanyInfoQuery.java#L33-L64`（条件：`L126 if (globalConfig != null && globalConfig.getInvoiceHeaderCheck() && record.getInvoicingTo() == 2 && Stri...)`）
