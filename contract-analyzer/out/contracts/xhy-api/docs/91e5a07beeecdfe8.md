# `POST /mina/product/create` — 创建产品

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `91e5a07beeecdfe8` |
| 声明路径模板 | `/${minaCp.name}/product/create` |
| 解析后路径 | `/mina/product/create` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxProductController#create(java.lang.Long,java.lang.Long,com.shy.db.entity.XhyProduct)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxProductController.java#L63-L70` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：11） |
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
| 80 | `paramInjection` | `param.request-user` | 服务端从登录会话自动向标注 @RequestUser 的 Long 形参注入当前用户 userId（调用方无需也不能通过请求参数伪造）；value=true 时要求已登录且已绑定用户，value=false 时游客默认注入 0L。 |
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
| `queryOrForm` | `myMemberId` | `java.lang.Long` | 否 | - |  |
| `body` | `product` | `com.shy.db.entity.XhyProduct` | 是 | - |  |

#### 请求对象展开：`product` (`com.shy.db.entity.XhyProduct`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `id` | `java.lang.Long` | 是 | NotNull |  |
| `shId` | `java.lang.Integer` | 否 | - |  |
| `companyId` | `java.lang.Long` | 否 | - |  |
| `productName` | `java.lang.String` | 是 | NotNull | 产品名称 |
| `productImage` | `java.lang.String` | 否 | - | 产品配图 |
| `onTop` | `java.lang.Boolean` | 否 | - | 是否置顶 |
| `audit` | `java.lang.Integer` | 否 | - | 审核状态：-1未通过 0未审核 1审核通过 |
| `publishTime` | `java.util.Date` | 否 | - | 发布时间 |
| `online` | `java.lang.Boolean` | 否 | - | 是否上线 |
| `createTime` | `java.util.Date` | 否 | - |  |
| `updateTime` | `java.util.Date` | 否 | - |  |
| `deleted` | `java.lang.Boolean` | 否 | - |  |
| `productDesc` | `java.lang.String` | 否 | - | 产品介绍 |
| `companyName` | `java.lang.String` | 否 | - |  |
| `addTime` | `java.util.Date` | 否 | - | 加入展会的时间 |
| `supplyTagIds` | `java.lang.String` | 否 | - | 分类 |
| `canEditor` | `java.lang.Boolean` | 否 | - | 用于控制小程序端产品详情页是否能编辑和删除 |
| `userId` | `java.lang.Long` | 否 | - | 单位联络人用户id（产品咨询接待人） |
| `contactName` | `java.lang.String` | 否 | - | 单位联络人姓名（产品咨询接待人展示） |
| `viewCount` | `java.lang.Integer` | 否 | - | 实际浏览量 |
| `viewDisplay` | `java.lang.Integer` | 否 | - | 秘书处后台设置的浏览量 |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `myUserId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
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
        "string",
        "null"
      ],
      "x-javaType": "java.lang.Long",
      "x-jacksonRule": "CustomLongSerializer"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：会员端创建产品接口：POST /mina/product/create，凭 Bearer 或内网免登准入，叠加 @Idempotent 幂等锁与 PRODUCT/WRITE 权限校验。单位归属缺失时先解析所属单位，随后生成雪花 ID 插入 xhy_product，并按供应标签批量写入 zp_supply_demand_tag。成功返回产品 ID（业务码 0），校验失败返回 447/445/426。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 调用 productService.checkProductWriteAuthority()，经 @RoleLimit(resourceType=PRODUCT, operation=WRITE) 校验产品写权限 | ProductServiceImpl.checkProductWriteAuthority | 有权限则进入创建流程；无权限由权限切面拦截 | `xhy-api/src/main/java/com/shy/wx/controller/WxProductController.java#L63-L70`, `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L411-L414` |
| 2 | 仅在 L118 if (product.getCompanyId() == null \|\| product.getCompanyId() == 0) 成立时触发 | 调用 memberUserSpi.findCompanyIdByUser(shId,userId,memberId) 解析当前用户所属单位并回填 product.companyId | memberUserSpi.findCompanyIdByUser | 取得单位 ID；返回列表为空则抛 ValidateException（业务码 447） | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L115-L129`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L130-L133` |
| 3 | 仅在 L296 if (companyIds.isEmpty()) 成立时触发 | companyMapper.selectByExample(example) 按 shId+adminId+deleted=0 查询所属单位 xhy_company | xhy_company | 返回用户名下单位列表，用于确定 companyId | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L281`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L277-L282` |
| 4 | 无条件（前置校验通过后执行） | 调用 SequenceUtils.getLongSequence() 生成雪花 ID 并写入 product.id | SequenceUtils.getLongSequence | 得到产品主键；系统时钟回拨时抛 RuntimeException | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`, `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L115-L129` |
| 5 | 无条件（前置校验通过后执行） | productMapper.insertSelective(product) 插入 xhy_product 产品记录 | xhy_product | 产品主记录落库 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L126` |
| 6 | 仅在 L81 if (!tagList.isEmpty()) 成立时触发 | sdTagService.addSdTags 内 demandTagMapper.batchInsertSelectiveWithoutGeneratedKeys(tagList) 批量写入 zp_supply_demand_tag | zp_supply_demand_tag | 产品与供应标签关联批量落库；无标签则不写 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L82`, `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L69-L84` |
| 7 | 无条件（前置校验通过后执行） | ResponseUtil.ok(product.getId()) 返回新生成的产品 ID | 响应体 | HTTP 200、业务码 0，data 为产品 ID | `xhy-api/src/main/java/com/shy/wx/controller/WxProductController.java#L63-L70` |

### 5.2 副作用汇总

- **db_write** `xhy_product`：productMapper.insertSelective(product) 插入产品主记录（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L126`）
- **db_write** `zp_supply_demand_tag`：demandTagMapper.batchInsertSelectiveWithoutGeneratedKeys(tagList) 批量写入供应标签关联（仅在 L81 if (!tagList.isEmpty()) 成立时执行）（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L82`）

### 5.3 边界条件与异常分支

- product.companyId 为空且 findCompanyIdByUser 返回空列表（非单位会员） → 返回 HTTP 200、业务码 447，提示“提交失败，仅支持单位会员添加产品！”（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L121`）
- myMemberId 大于 0 但按 ID 查不到会员 → 返回 HTTP 200、业务码 447，提示“参数错误！”（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L290`）
- 参数类型转换失败 → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @RequestUser 上下文注入缺失（NoAuthorityException） → 返回 HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- SequenceUtils 检测到系统时钟回拨（nowTime < lastStamp） → 抛 RuntimeException（Clock moved backwards. Refusing to generate id），返回 HTTP 200、业务码 447（`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）
- @Valid/@Validated 请求体或表单参数绑定校验失败（BindException/MethodArgumentNotValidException） → 返回 HTTP 200、业务码 443（GlobeExceptionHandler#L62-L66 调用 ResponseUtil.badArgument()）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）

### 5.4 静态不可判定 / 待核实项

- @RoleLimit 权限切面的拒绝方式与返回业务码未在 digest 中展开，无法静态判定。
- 雪花 ID 的 appId/机器标识来源及 SequenceUtils 常量配置未展开。
- batchInsertSelectiveWithoutGeneratedKeys 的 XML 插入列与批量方式未在 digest 中给出。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_product` | 无条件 | `productMapper.insertSelective(product)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L126` |
| `write` (DML) | `zp_supply_demand_tag` | L81 if (!tagList.isEmpty()) | `demandTagMapper.batchInsertSelectiveWithoutGeneratedKeys(tagList)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L82` |
| `read` (SELECT) | `xhy_company` | L296 if (companyIds.isEmpty()) | `companyMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L281` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L120 if (companyIds.isEmpty()) | `new ValidateException("提交失败，仅支持单位会员添加产品！")` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L121` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L289 if (member == null) | `new ValidateException("参数错误！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L290` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxProductController#create(java.lang.Long,java.lang.Long,com.shy.db.entity.XhyProduct)` → `xhy-api/src/main/java/com/shy/wx/controller/WxProductController.java#L63-L70`
- `[L1 service]` `com.shy.db.service.impl.ProductServiceImpl#checkProductWriteAuthority()` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L411-L414`
- `[L1 service]` `com.shy.db.service.impl.ProductServiceImpl#create(java.lang.Long,java.lang.Long,com.shy.db.entity.XhyProduct)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L115-L129`
- `[L2 service]` `com.shy.db.member.spi.MemberUserSpiImpl#findCompanyIdByUser(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L130-L133`（条件：`L118 if (product.getCompanyId() == null || product.getCompanyId() == 0)`）
- `[L2 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`
- `[L2 service]` `com.shy.db.service.impl.SupplyDemandTagServiceImpl#addSdTags(java.lang.String,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L69-L84`
- `[L3 service]` `com.shy.db.service.impl.MemberCompanyServiceImpl#findCompanyIdByUser(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCompanyServiceImpl.java#L74-L77`（条件：`L118 if (product.getCompanyId() == null || product.getCompanyId() == 0)`）
- `[L3 other]` `com.shy.common.util.SequenceUtils#getNowTime()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171`
- `[L3 other]` `com.shy.common.util.SequenceUtils#getNextMill()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167`（条件：`L110 if (sequence == 0L)`）
- `[L4 service]` `com.shy.db.service.impl.CompanyQueryServiceImpl#findCompanyIdByUser(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L284-L303`（条件：`L118 if (product.getCompanyId() == null || product.getCompanyId() == 0)`）
- `[L5 service]` `com.shy.db.service.impl.CompanyQueryServiceImpl#findByAdminId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L277-L282`（条件：`L296 if (companyIds.isEmpty())`）
