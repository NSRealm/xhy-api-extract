# `POST /mina/exhibition/addProducts` — 将商品加入展会

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `4ac2cd8e11de91ff` |
| 声明路径模板 | `/${minaCp.name}/exhibition/addProducts` |
| 解析后路径 | `/mina/exhibition/addProducts` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxExhibitionController#addProducts(java.lang.Integer,java.lang.Long,java.util.List,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxExhibitionController.java#L81-L87` |
| 行为复杂度 | `BRANCHED`（调用闭包方法数：4） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 90 | `other` | `aop.log-info-init` | 在匹配控制器方法执行前将客户端 IP（IpUtil.getClientIp()）写入 SLF4J MDC 的 ip 键，方法结束（含异常）后清空整个线程 MDC；不拦截请求，不修改请求或响应。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 95 | `other` | `mybatis.datasource-rw-routing` | 在 xhy-api、xhy-super-admin、xhy-open-api 调用 com.shy..*.service.* 公有方法时，按 @DataSource 注解与方法名前缀自动将当前线程数据库查询路由到主库（WRITE）或只读从库（READ），调用结束或抛异常时清理 ThreadLocal；读接口若命中从库可能存在主从复制延迟。 |
| 100 | `idempotent` | `aop.idempotent` | 执行期间通过 Redis SETNX 实现并发互斥；抢锁失败立即拒绝，方法执行完毕（无论正常返回还是抛出异常）在 finally 中立即删除 Redis 锁键，不做完成后冷却窗口。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `queryOrForm` | `shId` | `java.lang.Integer` | 是 | - |  |
| `queryOrForm` | `exhibitionId` | `java.lang.Long` | 是 | - |  |
| `queryOrForm` | `productIds` | `java.util.List<java.lang.Long>` | 是 | - |  |
| `queryOrForm` | `companyId` | `java.lang.Long` | 是 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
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
    }
  },
  "required": [
    "errmsg",
    "errno"
  ],
  "additionalProperties": false
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：会员端展会发布产品接口（POST /mina/exhibition/addProducts），入参 shId、exhibitionId、companyId、productIds。先校验产品非空并只保留已审核通过且上线的产品，再与展会-产品关联比对，按差集批量插入与删除关联；请求受 /mina/** 匿名准入、Bearer/内网直连、签名防重放、全局 IP+URI 频控与 @Idempotent 幂等约束。主要副作用是写 zp_exhibition_product 表，成功返回业务码 0。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 控制器 addProducts 接收请求，受 /mina/** 匿名准入与 Bearer/内网直连鉴权、签名防重放、全局 IP+URI 频控及 @Idempotent 幂等锁约束，转调 exhibitionService.addProducts | WxExhibitionController.addProducts | 进入参数与业务校验，鉴权/幂等不通过时由过滤器拦截 | `xhy-api/src/main/java/com/shy/wx/controller/WxExhibitionController.java#L82-L86`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85` |
| 2 | 无条件（前置校验通过后执行） | 校验 productIds 非空，为空时抛 ValidateException("请选择需要发布的产品") | productIds | 为空时抛出业务码 447 的校验异常 | `xhy-biz/xhy-biz-exhibition/src/main/java/com/shy/db/service/impl/ExhibitionServiceImpl.java#L509-L511` |
| 3 | 无条件（前置校验通过后执行） | 调用 productService.findByProductIds(shId, productIds)，内部 productMapper.selectByExample(example) 按 shId、id in、online=true、deleted=0、audit=1 读 xhy_product | xhy_product | 返回可发布产品列表，并以其实体 id 覆盖入参 productIds | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L272-L278`, `xhy-biz/xhy-biz-exhibition/src/main/java/com/shy/db/service/impl/ExhibitionServiceImpl.java#L513` |
| 4 | 无条件（前置校验通过后执行） | 校验产品列表非空，为空时抛 ValidateException("当前选中产品都不能发布，请检查审核状态和上线状态") | products | 为空时抛出业务码 447 的校验异常 | `xhy-biz/xhy-biz-exhibition/src/main/java/com/shy/db/service/impl/ExhibitionServiceImpl.java#L515-L517` |
| 5 | 无条件（前置校验通过后执行） | 调用 exhibitionProductMapper.getSelectedProductIds(shId, companyId, exhibitionId) 读 zp_exhibition_product 取已选产品，再与 productIds 取交集，算出新增与删除集合 | zp_exhibition_product | 得到待新增 productIds 与待删除 dbExhibitionProductIds | `xhy-biz/xhy-biz-exhibition/src/main/java/com/shy/db/service/impl/ExhibitionServiceImpl.java#L522-L530`, `xhy-biz/xhy-biz-exhibition/src/main/resources/com/shy/db/dao/ZpExhibitionProductMapper.xml#L16-L24` |
| 6 | 仅在 L543 if (!exhibitionProducts.isEmpty()) 成立时触发 | 组装 ZpExhibitionProduct 后调用 exhibitionProductMapper.batchInsertSelective(exhibitionProducts) 批量写入 zp_exhibition_product | zp_exhibition_product | 新增的展会-产品关联落库 | `xhy-biz/xhy-biz-exhibition/src/main/java/com/shy/db/service/impl/ExhibitionServiceImpl.java#L543-L545` |
| 7 | 仅在 L548 if (!dbExhibitionProductIds.isEmpty()) 成立时触发 | 调用 deleteExhibitionProducts，内部执行 exhibitionProductMapper.deleteByExample(example) 按 shId、exhibitionId、productId in 删除 zp_exhibition_product 关联 | zp_exhibition_product | 取消勾选的展会-产品关联被删除 | `xhy-biz/xhy-biz-exhibition/src/main/java/com/shy/db/service/impl/ExhibitionServiceImpl.java#L548-L556` |
| 8 | 无条件（前置校验通过后执行） | 返回 ResponseUtil.ok() 统一成功响应 | response | 返回 HTTP 200、业务码 0 | `xhy-api/src/main/java/com/shy/wx/controller/WxExhibitionController.java#L86`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **db_write** `zp_exhibition_product`：batchInsertSelective(exhibitionProducts) 批量插入新增关联，deleteByExample(example) 删除取消关联，均写 zp_exhibition_product 表（`xhy-biz/xhy-biz-exhibition/src/main/java/com/shy/db/service/impl/ExhibitionServiceImpl.java#L543-L545`, `xhy-biz/xhy-biz-exhibition/src/main/java/com/shy/db/service/impl/ExhibitionServiceImpl.java#L548-L556`）

### 5.3 边界条件与异常分支

- 缺少 shId、exhibitionId、productIds 或 companyId 等必填请求参数 → 返回 HTTP 200、业务码 443（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- 参数类型转换或绑定失败（如 productIds 传非数字） → 返回 HTTP 200、业务码 445（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- productIds 为空列表 → 返回 HTTP 200、业务码 447，提示“请选择需要发布的产品”（`xhy-biz/xhy-biz-exhibition/src/main/java/com/shy/db/service/impl/ExhibitionServiceImpl.java#L509-L510`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）
- 选中产品均不满足已审核通过且上线，或不属于当前 shId → 返回 HTTP 200、业务码 447，提示“当前选中产品都不能发布，请检查审核状态和上线状态”（`xhy-biz/xhy-biz-exhibition/src/main/java/com/shy/db/service/impl/ExhibitionServiceImpl.java#L515-L516`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`）

### 5.4 静态不可判定 / 待核实项

- addProducts 无事务注解，批量插入与后续删除不在同一事务，异常时可能部分生效。
- @Idempotent 幂等键的具体构成依赖 IdempotentKeyUtil 运行时解析，静态摘要未展开。
- getSelectedProductIds 的动态 SQL 条件仅在 XML 片段中，是否过滤 deleted 等字段无法完全确认。
- 请求签名校验的开关与版本策略由 RequestSignProperties 配置决定，未在摘要中展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_exhibition_product` | 无条件 | `exhibitionProductMapper.getSelectedProductIds(shId,companyId,exhibitionId)` | `xhy-biz/xhy-biz-exhibition/src/main/java/com/shy/db/service/impl/ExhibitionServiceImpl.java#L522` / XML `xhy-biz/xhy-biz-exhibition/src/main/resources/com/shy/db/dao/ZpExhibitionProductMapper.xml#L16-24` |
| `read` (SELECT) | `xhy_product` | 无条件 | `exhibitionProductMapper.getSelectedProductIds(shId,companyId,exhibitionId)` | `xhy-biz/xhy-biz-exhibition/src/main/java/com/shy/db/service/impl/ExhibitionServiceImpl.java#L522` / XML `xhy-biz/xhy-biz-exhibition/src/main/resources/com/shy/db/dao/ZpExhibitionProductMapper.xml#L16-24` |
| `write` (DML) | `zp_exhibition_product` | L543 if (!exhibitionProducts.isEmpty()) | `exhibitionProductMapper.batchInsertSelective(exhibitionProducts)` | `xhy-biz/xhy-biz-exhibition/src/main/java/com/shy/db/service/impl/ExhibitionServiceImpl.java#L544` |
| `read` (SELECT) | `xhy_product` | 无条件 | `productMapper.selectByExample(example)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L277` |
| `write` (DML) | `zp_exhibition_product` | L548 if (!dbExhibitionProductIds.isEmpty()) | `exhibitionProductMapper.deleteByExample(example)` | `xhy-biz/xhy-biz-exhibition/src/main/java/com/shy/db/service/impl/ExhibitionServiceImpl.java#L556` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L509 if (productIds == null \|\| productIds.isEmpty()) | `new ValidateException("请选择需要发布的产品")` | `xhy-biz/xhy-biz-exhibition/src/main/java/com/shy/db/service/impl/ExhibitionServiceImpl.java#L510` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L515 if (products == null \|\| products.isEmpty()) | `new ValidateException("当前选中产品都不能发布，请检查审核状态和上线状态")` | `xhy-biz/xhy-biz-exhibition/src/main/java/com/shy/db/service/impl/ExhibitionServiceImpl.java#L516` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxExhibitionController#addProducts(java.lang.Integer,java.lang.Long,java.util.List,java.lang.Long)` → `xhy-api/src/main/java/com/shy/wx/controller/WxExhibitionController.java#L81-L87`
- `[L1 service]` `com.shy.db.service.impl.ExhibitionServiceImpl#addProducts(java.lang.Integer,java.lang.Long,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-exhibition/src/main/java/com/shy/db/service/impl/ExhibitionServiceImpl.java#L507-L551`
- `[L2 service]` `com.shy.db.service.impl.ProductServiceImpl#findByProductIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L272-L278`
- `[L2 service]` `com.shy.db.service.impl.ExhibitionServiceImpl#deleteExhibitionProducts(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-exhibition/src/main/java/com/shy/db/service/impl/ExhibitionServiceImpl.java#L553-L557`（条件：`L548 if (!dbExhibitionProductIds.isEmpty())`）
