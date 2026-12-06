# `POST /admin/supplyTag/add` — 添加标签

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `ffa3da47cf5ee787` |
| 声明路径模板 | `/admin/supplyTag/add` |
| 解析后路径 | `/admin/supplyTag/add` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminSupplyTagController#add(com.shy.db.entity.XhyClassification,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminSupplyTagController.java#L72-L93` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：8） |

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
| `modelAttribute` | `tag` | `com.shy.db.entity.XhyClassification` | 否 | - |  |

#### 请求对象展开：`tag` (`com.shy.db.entity.XhyClassification`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `id` | `java.lang.Integer` | 是 | NotNull |  |
| `parentId` | `java.lang.Integer` | 否 | - |  |
| `shId` | `java.lang.Integer` | 否 | - |  |
| `type` | `java.lang.Integer` | 是 | NotNull |  |
| `tagName` | `java.lang.String` | 是 | NotBlank |  |
| `tagImg` | `java.lang.String` | 否 | - | 标签图片（迁自 zp_supply_tag，供需/产品/协会等分类专用，其它 type 可为空） |
| `btnText` | `java.lang.String` | 否 | - | 底部按钮文字（迁自 zp_supply_tag，供需专用，最长 20 字符） |
| `unfoldText` | `java.lang.String` | 否 | - | 展开全文自定义文字（迁自 zp_supply_tag，供需专用） |
| `isShow` | `java.lang.Boolean` | 否 | - |  |
| `formId` | `java.lang.Long` | 否 | - |  |
| `sortOrder` | `java.lang.Integer` | 否 | - |  |
| `supplyId` | `java.lang.Integer` | 否 | - |  |
| `deleted` | `java.lang.Integer` | 否 | - |  |
| `createTime` | `java.util.Date` | 否 | - |  |
| `updateTime` | `java.util.Date` | 否 | - |  |
| `childNum` | `java.lang.Integer` | 否 | - | 二级子分类数量（一级分类列表回显用，非表字段） |
| `childTags` | `java.util.List<com.shy.db.entity.XhyClassification>` | 否 | - | 二级子分类（树形接口装配用，非表字段） |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `443` | `application/json` | `json` |  |
| `return` | 200 | `-1` | `application/json` | `json` |  |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（1 处） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "object",
  "properties": {
    "errno": {
      "const": 443
    },
    "errmsg": {
      "const": "参数不对"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端新增供求标签（分类）接口（POST /admin/supplyTag/add）：需管理端认证，XhyClassification 表单绑定并注入 shId。controller 校验 tagName 非空、父级分类属于当前租户、type 映射为存储枚举、isShow 默认 true；服务层 addOne 兜底 parentId、按同 shId+type+parentId 做名称唯一性校验、取最大排序号+1 后插入 xhy_classification，并删除导航栏 Redis 缓存。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | controller 校验 tag.getTagName() 非空，为空则 return ResponseUtil.badArgument()（业务码 443）；随后 setShId(shId) | admin_supplyTag_add | tagName 缺失返回 443；否则带上租户继续 | `xhy-api/src/main/java/com/shy/admin/controller/AdminSupplyTagController.java#L74-L78` |
| 2 | 当 tag.getParentId() != null 且 tag.getParentId() > 0 时 | classificationService.getById(tag.getParentId(),shId) 执行 classificationMapper.selectByPrimaryKeyWithTenant 校验父级属于当前租户且未删除，不存在则 return ResponseUtil.fail(-1,父级分类不存在) | xhy_classification | 父级校验通过继续；父级不存在返回业务码 -1 | `xhy-api/src/main/java/com/shy/admin/controller/AdminSupplyTagController.java#L80-L83`, `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L458-L460` |
| 3 | 无条件（前置校验通过后执行） | type 为空时置 0，再经 SupplyTypeMapper.toClassificationType 映射为存储类型（0/1/2/3→19/20/21/22）；isShow 为空时置 true | xhy_classification | 补齐 type 与 isShow 字段 | `xhy-api/src/main/java/com/shy/admin/controller/AdminSupplyTagController.java#L84-L90`, `xhy-common/src/main/java/com/shy/common/util/SupplyTypeMapper.java#L24-L40` |
| 4 | 无条件（前置校验通过后执行） | addOne 中 parentId 为空兜底为 0；checkName 执行 classificationMapper.selectByExampleLimitOne(example) 按 shId+type+parentId+tagName 查重，重复时 AssertUtils.error 抛 ValidateException（分类名称已存在！） | xhy_classification | 名称唯一校验通过继续；重名返回业务码 447 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L65-L68`, `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L132-L133` |
| 5 | 无条件（前置校验通过后执行） | 执行 classificationMapper.getMaxSort(shId,type) 取同租户同类型最大排序号并 +1 作为 sortOrder，同时设置 createTime、updateTime | xhy_classification | 得到唯一排序号与时间戳 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L71-L73`, `xhy-biz/xhy-db-kernel/src/main/resources/com/shy/db/dao/XhyClassificationMapper.xml#L24-L30` |
| 6 | 无条件（前置校验通过后执行） | 执行 classificationMapper.insertSelective(classification) 插入 xhy_classification | xhy_classification | 新分类落库，主键回填到实体 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L74` |
| 7 | 无条件（前置校验通过后执行） | 执行 redisUtil.batchDel(Constants.PC_WEB_NAVIGATION + shId + ":")：scan 匹配前缀后批量删除导航栏缓存 | redis:PC_WEB_NAVIGATION:<shId>:* | 该租户导航栏缓存失效 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L77`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L112-L128` |
| 8 | 无条件（前置校验通过后执行） | controller return ResponseUtil.ok() 返回成功响应 | response | HTTP 200、业务码 0 | `xhy-api/src/main/java/com/shy/admin/controller/AdminSupplyTagController.java#L91-L92` |

### 5.2 副作用汇总

- **db_write** `xhy_classification`：classificationMapper.insertSelective(classification) 新增一条标签/分类记录到 xhy_classification（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L74`）
- **redis** `PC_WEB_NAVIGATION:<shId>:*`：redisUtil.batchDel 先 scan 匹配前缀再批量 delete，清除该租户导航栏缓存（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L77`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L125`）

### 5.3 边界条件与异常分支

- tagName 为空白字符串 → 返回 HTTP 200、业务码 443（badArgument），不继续处理（`xhy-api/src/main/java/com/shy/admin/controller/AdminSupplyTagController.java#L75-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- parentId 有值但父级分类不存在、不属于当前租户或已删除 → 返回 HTTP 200、业务码 -1，message 为父级分类不存在（`xhy-api/src/main/java/com/shy/admin/controller/AdminSupplyTagController.java#L80-L83`, `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L458-L460`）
- 同 shId+type+parentId 下分类名称已存在 → 返回 HTTP 200、业务码 447，提示分类名称已存在！（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L132-L133`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）
- @RequestShId 注入的 shId 上下文缺失（NoAuthorityException） → 返回 HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）

### 5.4 静态不可判定 / 待核实项

- type 映射依赖 ClassificationTypeEnum 的存储枚举值（19~22），digest 未给出枚举定义全文，映射结果依据 SupplyTypeMapper 注释推断。
- resolveParentIdForCheck 中 classificationMapper.selectByPrimaryKey 回查仅在 parentId 为空且 id 非空时触发，新增路径 parentId 先兜底为 0，该分支可达性依赖调用方。
- redisUtil.batchDel 的 scan 批次大小与实际缓存键内容依赖运行时 Redis 数据。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_classification` | 无条件 | `classificationMapper.selectByPrimaryKeyWithTenant(classificationId,shId)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L458` |
| `write` (DML) | `xhy_classification` | 无条件 | `classificationMapper.insertSelective(classification)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L74` |
| `read` (SELECT) | `xhy_classification` | 无条件 | `classificationMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L132` |
| `read` (SELECT) | `xhy_classification` | 无条件 | `classificationMapper.getMaxSort(shId,type)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L84` / XML `xhy-biz/xhy-db-kernel/src/main/resources/com/shy/db/dao/XhyClassificationMapper.xml#L24-30` |
| `read` (SELECT) | `xhy_classification` | L145 if (classification.getId() != null) | `classificationMapper.selectByPrimaryKey(classification.getId())` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L146` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(exist != null,"分类名称已存在！")` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L133` |

- **事件 / Redis / MQ 交互**：`batchDel` (`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L77`); `execute` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L112`); `scan` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L117`); `delete` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L125`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L128`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L128`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminSupplyTagController#add(com.shy.db.entity.XhyClassification,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminSupplyTagController.java#L72-L93`
- `[L1 service]` `com.shy.db.service.impl.ClassificationServiceImpl#getById(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L456-L461`
- `[L1 mapper]` `com.shy.common.util.SupplyTypeMapper#toClassificationType(java.lang.Integer)` → `xhy-common/src/main/java/com/shy/common/util/SupplyTypeMapper.java#L21-L40`
- `[L1 service]` `com.shy.db.service.impl.ClassificationServiceImpl#addOne(com.shy.db.entity.XhyClassification)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L62-L78`
- `[L2 service]` `com.shy.db.service.impl.ClassificationServiceImpl#checkName(com.shy.db.entity.XhyClassification)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L115-L134`
- `[L2 service]` `com.shy.db.service.impl.ClassificationServiceImpl#getMaxSort(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L80-L85`
- `[L2 other]` `com.shy.common.util.RedisUtil#batchDel(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L106-L130`
- `[L3 service]` `com.shy.db.service.impl.ClassificationServiceImpl#resolveParentIdForCheck(com.shy.db.entity.XhyClassification)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L136-L152`
