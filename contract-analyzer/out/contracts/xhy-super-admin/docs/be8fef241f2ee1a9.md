# `POST /superAdmin/order/updateOrderNote` — 更新订单备注

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-super-admin` (`xhy-super-admin`, 端口 `8088`) |
| 路由 ID | `be8fef241f2ee1a9` |
| 声明路径模板 | `/superAdmin/order/updateOrderNote` |
| 解析后路径 | `/superAdmin/order/updateOrderNote` |
| 访问边界 | 超管主体（isAdmin ≥ 2） |
| 处理方法 | `com.shy.superAdmin.controller.SuperAdminOrderController#updateOrderNote(java.lang.Integer,java.lang.String,com.shy.common.auth.entity.XhyPrincipal)` |
| 声明返回类型 | `com.shy.common.entity.ApiResult<java.lang.Boolean>` |
| 源码位置 | `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperAdminOrderController.java#L157-L164` |
| 行为复杂度 | `BRANCHED`（调用闭包方法数：6） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-superadmin` | 已登录主体的 isAdmin 必须 ≥ 2（销售 2、超级管理员 3、技术支持 4），普通管理员（1）不可进入。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.login-info` | 服务端向标注 @LoginInfo 的 XhyPrincipal 形参注入完整登录主体（含 id、shId、username、mobile、adminBranch、isAdmin、userId、memberId、offerId、companyId、isMember、principalType[1=ADMIN/2=USER/3=LOGIN/5=COMPANY]），调用方无需传参；正常非白名单接口未登录由安全链拦 401。 |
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
| `queryOrForm` | `orderId` | `java.lang.Integer` | 是 | - |  |
| `queryOrForm` | `note` | `java.lang.String` | 否 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `principal` | `auth.loginInfo` | 是 | `com.shy.common.auth.entity.XhyPrincipal` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（2 处） |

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
      "type": [
        "boolean",
        "null"
      ]
    }
  },
  "x-javaType": "com.shy.common.entity.ApiResult<java.lang.Boolean>"
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：超管端更新订单备注：校验非销售权限及订单存在性后，将 null 备注规范为空串并更新 `xhy_chamber_order` 的备注与更新时间。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 通过频控、Bearer 认证与 /superAdmin 主体类型校验后进入控制器 | 接收 POST 参数 orderId、可选 note 与 @LoginInfo principal，调用 assertOrderWriteAllowed(principal) 校验写操作权限 | SuperAdminOrderController#assertOrderWriteAllowed, OrderServiceImpl#updateOrderNote | 若为 SENIOR_ADMIN 销售账号抛出 ValidateException("无操作权限")（447）；否则将 null note 转为 "" 后调用 orderService.updateOrderNote | `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperAdminOrderController.java#L157-L163`, `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperAdminOrderController.java#L241-L246` |
| 2 | 进入 updateOrderNote | 调用 getById(orderId) 查询 `xhy_chamber_order` 订单记录，校验订单非空 | `xhy_chamber_order` | 订单不存在时抛出 ValidateException("订单不存在！")（447）；存在则继续更新 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L1172-L1173`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L93-L96` |
| 3 | 订单存在 | 设置 order.setNote(note)，调用 updateOrder(order, false) 经 OrderWriteSupport#updateOrder 刷新 updateTime 并执行 orderMapper.updateByPrimaryKeySelective(order) 更新 `xhy_chamber_order`，随后返回 ApiResult.ok(true) | `xhy_chamber_order` | 完成订单备注更新并返回 HTTP 200、businessCode 0 且 data=true | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L1174-L1176`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L125-L130`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/support/OrderWriteSupport.java#L29-L36`, `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperAdminOrderController.java#L163` |

### 5.2 副作用汇总

- **db_write** ``xhy_chamber_order``：通过 OrderWriteSupport#updateOrder 调用 orderMapper.updateByPrimaryKeySelective(order) 更新 `xhy_chamber_order` 的 note 与 updateTime 字段（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L1174-L1175`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/support/OrderWriteSupport.java#L34-L35`）

### 5.3 边界条件与异常分支

- 缺少必填参数 orderId（MissingServletRequestParameterException）或参数类型转换失败 → 由 GlobeExceptionHandler 返回 HTTP 200、businessCode 443（缺参）或 445（类型转换失败）（`xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperAdminOrderController.java#L159-L160`）
- @LoginInfo 上下文登录主体注入缺失（NoAuthorityException） → 由 GlobeExceptionHandler 返回 HTTP 200、businessCode 426（`xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperAdminOrderController.java#L161`）
- 当前主体为销售账号（principal != null && principal.getIsAdmin() == AdminTypeEnum.SENIOR_ADMIN.getKey()） → 抛出 ValidateException("无操作权限")，返回 HTTP 200、businessCode 447（`xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperAdminOrderController.java#L243-L245`）
- 按 orderId 查询订单返回 null → 抛出 ValidateException("订单不存在！")，返回 HTTP 200、businessCode 447（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L1172-L1173`）
- 请求未传 note 或 note 为 null → 控制器将 note 转为 ""（空字符串）后继续执行更新（`xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperAdminOrderController.java#L163`）

### 5.4 静态不可判定 / 待核实项

- 因直接对 getById 查询出的实体执行 updateByPrimaryKeySelective，除 note 和 updateTime 外，原实体上的其他非空字段也会一并包含在 UPDATE 语句中，具体生成的 SQL 取决于通用 Mapper 策略（未在切片中展开）。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_chamber_order` | 无条件 | `orderMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L95` |
| `write` (DML) | `xhy_chamber_order` | 无条件 | `orderMapper.updateByPrimaryKeySelective(order)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/support/OrderWriteSupport.java#L35` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L243 if (principal != null && principal.getIsAdmin() == AdminTypeEnum.SENIOR_ADMIN.getKey()) | `new ValidateException("无操作权限")` | `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperAdminOrderController.java#L244` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(order == null,"订单不存在！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L1173` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.superAdmin.controller.SuperAdminOrderController#updateOrderNote(java.lang.Integer,java.lang.String,com.shy.common.auth.entity.XhyPrincipal)` → `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperAdminOrderController.java#L157-L164`
- `[L1 controller]` `com.shy.superAdmin.controller.SuperAdminOrderController#assertOrderWriteAllowed(com.shy.common.auth.entity.XhyPrincipal)` → `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperAdminOrderController.java#L241-L246`
- `[L1 service]` `com.shy.db.service.impl.OrderServiceImpl#updateOrderNote(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L1170-L1177`
- `[L2 service]` `com.shy.db.service.impl.OrderServiceImpl#getById(java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L93-L96`
- `[L2 service]` `com.shy.db.service.impl.OrderServiceImpl#updateOrder(com.shy.db.entity.XhyChamberOrder,boolean)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L125-L130`
- `[L3 component]` `com.shy.db.service.support.OrderWriteSupport#updateOrder(com.shy.db.entity.XhyChamberOrder,boolean)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/support/OrderWriteSupport.java#L26-L36`
