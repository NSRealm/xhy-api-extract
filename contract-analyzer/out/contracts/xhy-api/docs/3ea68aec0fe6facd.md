# `GET /admin/product/list` — 产品列表

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `3ea68aec0fe6facd` |
| 声明路径模板 | `/admin/product/list` |
| 解析后路径 | `/admin/product/list` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminProductController#list(java.lang.Integer,java.lang.String,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Boolean,java.lang.Integer,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminProductController.java#L29-L36` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：5） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.request-sh-id` | 服务端从登录令牌主体向标注 @RequestShId 的 Integer 形参注入当前租户 shId，彻底忽略前端传入的 shId 参数；默认 required=true，无租户归属（未登录或平台身份 shId<=0/null）直接返回 426 拒绝。 |
| 90 | `other` | `aop.log-info-init` | 在匹配控制器方法执行前将客户端 IP（IpUtil.getClientIp()）写入 SLF4J MDC 的 ip 键，方法结束（含异常）后清空整个线程 MDC；不拦截请求，不修改请求或响应。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 95 | `other` | `mybatis.datasource-rw-routing` | 在 xhy-api、xhy-super-admin、xhy-open-api 调用 com.shy..*.service.* 公有方法时，按 @DataSource 注解与方法名前缀自动将当前线程数据库查询路由到主库（WRITE）或只读从库（READ），调用结束或抛异常时清理 ThreadLocal；读接口若命中从库可能存在主从复制延迟。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 150 | `dataMasking` | `response.json-view` | 响应序列化阶段根据控制器方法上的 @JsonView 视图类过滤返回 DTO/Entity 的字段，仅输出标注了对应视图的列表精简字段（外层 ResponseUtil.ok 返回的 Map 键 errno/errmsg/data 不受裁剪影响）。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `query` | `companyName` | `java.lang.String` | 否 | - |  |
| `query` | `productName` | `java.lang.String` | 否 | - |  |
| `query` | `tagId` | `java.lang.Integer` | 否 | - |  |
| `query` | `audit` | `java.lang.Integer` | 否 | - |  |
| `query` | `online` | `java.lang.Boolean` | 否 | - |  |
| `query` | `page` | `java.lang.Integer` | 否 | `1` |  |
| `query` | `size` | `java.lang.Integer` | 否 | `10` |  |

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
      "type": "object",
      "additionalProperties": true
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端产品列表接口（GET /admin/product/list），需 admin Bearer 令牌认证、/admin 主体类型校验与请求签名校验，响应按 @JsonView(XhyProduct.ListView.class) 裁剪。控制器接收 companyName、productName、tagId、audit、online、page/size 与 @RequestShId 租户 shId，经 getPage 按 tagId 解析 productIds 后分页联表查询 xhy_product、xhy_company，并汇总 zp_article_interactive 浏览量。接口只读，无写库、Feign、事务等副作用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 请求经 Bearer 认证、/admin 主体类型校验与签名校验后进入控制器，接收 companyName、productName、tagId、audit、online、page、size 与 @RequestShId 租户 shId，调用 productService.getPage | AdminProductController.list, shId | 获得查询条件、分页参数与租户上下文 | `xhy-api/src/main/java/com/shy/admin/controller/AdminProductController.java#L29-L36`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95` |
| 2 | 仅在 L61 if (tagId != null) 成立时触发 | 调用 sdTagService.getSdTagsByTagId(shId, tagId)，执行 demandTagMapper.selectByExample(tagExample) 查询 zp_supply_demand_tag 得到 productIds；结果为空时直接返回空 HashMap | zp_supply_demand_tag | productIds 作为产品过滤条件；无匹配标签时提前返回空结果 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L66` |
| 3 | 无条件（前置校验通过后执行） | 调用 PageHelper.startPage(page, size) 后，执行 productMapper.getList(shId, companyName, productName, productIds, audit, online) 分页联表查询 xhy_product 与 xhy_company | xhy_product, xhy_company | 返回当前页产品列表并可由 PageInfo 取总条数 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L69`, `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyProductMapper.xml#L43-68` |
| 4 | 无条件（前置校验通过后执行；shId 或列表为空时直接返回，不查询浏览量） | 调用 setViewDisplay(shId, list)，经 articleInteractiveService.getDataByTypeAndArticleIds(shId, 10, ids) 获取产品浏览量数据 | 产品浏览量 | 进入浏览量汇总逻辑，为空时跳过回填 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L80-L96` |
| 5 | shId 非空且产品列表非空时触发 | 执行 articleInteractiveMapper.getArticleInteractiveDataByTypeAndIds 与 getArticleInteractiveDifDataByTypeAndIds 查询 zp_article_interactive，按差值计算后回填 viewCount、viewDisplay | zp_article_interactive | 列表产品逐条补充浏览量与展示浏览量 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L264`, `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L266` |
| 6 | 无条件（前置校验通过后执行） | 将 count 与 list 放入 HashMap，由控制器调用 ResponseUtil.ok(map) 返回 | 响应 {count, list} | 返回 HTTP 200、业务码 0 的 {count, list} JSON，字段按 ListView 视图裁剪 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L57-L78`, `xhy-api/src/main/java/com/shy/admin/controller/AdminProductController.java#L29-L36` |

### 5.3 边界条件与异常分支

- page、size、tagId、audit 等参数类型转换失败（MethodArgumentTypeMismatchException） → 返回 HTTP 200、业务码 445（参数类型转换或校验失败）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- 登录上下文缺失，@RequestShId 解析抛 NoAuthorityException → 返回 HTTP 200、业务码 426（上下文注入缺失）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- 仅在 L61 if (tagId != null) 成立且该标签无关联记录（productIds 为空） → 提前返回空 HashMap，返回 HTTP 200、业务码 0，data 为空 Map（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L57-L78`）
- shId 为空或产品列表为空时 setViewDisplay 直接返回 → 返回 HTTP 200、业务码 0，viewCount、viewDisplay 不回填（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L80-L96`）

### 5.4 静态不可判定 / 待核实项

- XhyProductMapper.xml 的 foreach/if 动态条件（companyName、productName、audit、online 为空时是否过滤）未展开。
- setViewDisplay 的浏览量差值计算依赖 zp_article_interactive 的虚构数据，缺数据时默认展示未展开。
- @JsonView(XhyProduct.ListView.class) 裁剪的具体字段由实体注解决定，未在 digest 中展开。
- page/size 传 0 或负数时 PageHelper 行为未在 digest 中说明。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_product` | 无条件 | `productMapper.getList(shId,companyName,productName,productIds,audit,online)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L69` / XML `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyProductMapper.xml#L43-68` |
| `read` (SELECT) | `xhy_company` | 无条件 | `productMapper.getList(shId,companyName,productName,productIds,audit,online)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L69` / XML `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/XhyProductMapper.xml#L43-68` |
| `read` (SELECT) | `zp_supply_demand_tag` | L61 if (tagId != null) | `demandTagMapper.selectByExample(tagExample)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L66` |
| `read` (SELECT) | `zp_article_interactive` | 无条件 | `articleInteractiveMapper.getArticleInteractiveDataByTypeAndIds(shId,ids,type)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L264` / XML `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/ZpArticleInteractiveMapper.xml#L51-69` |
| `read` (SELECT) | `zp_article_interactive` | 无条件 | `articleInteractiveMapper.getArticleInteractiveDifDataByTypeAndIds(shId,ids,type)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L266` / XML `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/ZpArticleInteractiveMapper.xml#L70-87` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminProductController#list(java.lang.Integer,java.lang.String,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Boolean,java.lang.Integer,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminProductController.java#L29-L36`
- `[L1 service]` `com.shy.db.service.impl.ProductServiceImpl#getPage(java.lang.Integer,java.lang.String,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Boolean,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L57-L78`
- `[L2 service]` `com.shy.db.service.impl.SupplyDemandTagServiceImpl#getSdTagsByTagId(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L61-L67`（条件：`L61 if (tagId != null)`）
- `[L2 service]` `com.shy.db.service.impl.ProductServiceImpl#setViewDisplay(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L80-L96`
- `[L3 service]` `com.shy.db.service.impl.ArticleInteractiveServiceImpl#getDataByTypeAndArticleIds(java.lang.Integer,int,java.util.List)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L261-L280`
