# `POST /admin/classification/addOne` — 添加分类标签

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `faa75d5eae0e5e05` |
| 声明路径模板 | `/admin/classification/addOne` |
| 解析后路径 | `/admin/classification/addOne` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminClassificationController#addOne(com.shy.db.entity.XhyClassification,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminClassificationController.java#L45-L52` |
| 行为复杂度 | `BRANCHED`（调用闭包方法数：6） |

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
| `modelAttribute` | `record` | `com.shy.db.entity.XhyClassification` | 否 | - |  |

#### 请求对象展开：`record` (`com.shy.db.entity.XhyClassification`)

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端添加分类标签：先兜底 parentId 为 0、按同租户+类型+父级校验 tagName 唯一性（重名报 447），再取同类型最大排序号+1 并 insertSelective 写入 xhy_classification，最后按前缀批量删除 Redis 导航栏缓存。接口需管理端 Bearer 令牌（/admin 主体校验，开发环境内网免登按 shId 注入租户），分类归属强制取 @RequestShId 注入的登录租户、忽略表单 shId。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（进入接口后执行） | 控制器以 @Validated(Valid.Create) 接收 XhyClassification 表单，忽略表单 shId 并强制 record.setShId(@RequestShId 注入值)，再调用 classificationService.addOne(record) | XhyClassification, AdminClassificationController#addOne | 进入新增逻辑，分类归属固定为登录租户 | `xhy-api/src/main/java/com/shy/admin/controller/AdminClassificationController.java#L47-L50` |
| 2 | 仅在 L65 if (classification.getParentId() == null) 成立时触发 | 入参 parentId 为空时统一兜底为 0（一级分类），保证新旧调用方兼容 | XhyClassification.parentId | parentId=0，继续名称校验 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L65-L67` |
| 3 | 仅在 L145 if (classification.getId() != null) 成立时触发 | 解析名称校验用 parentId 时，若入参未带 parentId 且 id 非空，按主键回查原记录 parentId：classificationMapper.selectByPrimaryKey(classification.getId()) | xhy_classification, classificationMapper.selectByPrimaryKey | 得到原记录 parentId；查不到则回退 0 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L146-L151` |
| 4 | 无条件（前置校验通过后执行） | checkName 按 sh_id+type+parentId+deleted=0+tagName 构造 ZPExample，classificationMapper.selectByExampleLimitOne(example) 查询 xhy_classification，命中即 AssertUtils.error 抛 447「分类名称已存在！」 | xhy_classification, classificationMapper.selectByExampleLimitOne | 重名返回 HTTP 200、业务码 447；否则继续 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L132-L133` |
| 5 | 无条件（前置校验通过后执行） | 同 sh_id+type 下取最大排序号：classificationMapper.getMaxSort(shId,type)，setSortOrder(max+1)，同时写入 createTime/updateTime | classificationMapper.getMaxSort, XhyClassification.sortOrder | 排序号在同类内全局递增（一级与二级共用） | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L84`, `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L71-L72` |
| 6 | 无条件（前置校验通过后执行） | classificationMapper.insertSelective(classification) 插入新分类记录，落表 xhy_classification | xhy_classification, classificationMapper.insertSelective | 新增一条分类标签记录（shId/type/parentId/tagName/sortOrder 等） | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L74` |
| 7 | 无条件（前置校验通过后执行） | redisUtil.batchDel(Constants.PC_WEB_NAVIGATION + classification.getShId() + ':') 按前缀 SCAN 并删除导航栏缓存 key | RedisUtil#batchDel, Constants.PC_WEB_NAVIGATION | 该租户 PC 端导航栏缓存失效 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L77`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L112-L129` |
| 8 | 无条件（新增流程执行完成后） | 控制器返回 ResponseUtil.ok()（无 data） | ResponseUtil.ok | HTTP 200、业务码 0 | `xhy-api/src/main/java/com/shy/admin/controller/AdminClassificationController.java#L51` |

### 5.2 副作用汇总

- **db_write** `xhy_classification`：classificationMapper.insertSelective(classification) 新增分类标签记录（L74）（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L74`）
- **redis** `Constants.PC_WEB_NAVIGATION + shId + ':' 前缀`：redisUtil.batchDel 按前缀 SCAN 并删除该租户导航栏缓存 key，删除后导航缓存失效（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L77`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L112-L129`）

### 5.3 边界条件与异常分支

- 同 sh_id+type+parentId（未传 parentId 时按 0）下 tagName 已存在且 deleted=0 → 返回 HTTP 200、业务码 447，提示「分类名称已存在！」（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L132-L133`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）
- @RequestShId 上下文注入失败（无登录租户） → 返回 HTTP 200、业务码 426（NoAuthorityException → GlobeExceptionHandler）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- 入参未传 parentId → 统一兜底为 0（一级分类），不报错，返回 HTTP 200、业务码 0（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L65-L67`）

### 5.4 静态不可判定 / 待核实项

- Valid.Create 分组的具体字段校验注解未在 digest 展开，必填项与格式约束无法确认。
- getMaxSort 仅给出 XML 片段（L24-30），并发新增时排序号可能重复的竞态未在 digest 中说明。
- batchDel 删除的导航栏缓存 key 实际含 siteId，其覆盖范围按代码注释与前缀推断。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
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

- `[L0 controller]` `com.shy.admin.controller.AdminClassificationController#addOne(com.shy.db.entity.XhyClassification,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminClassificationController.java#L45-L52`
- `[L1 service]` `com.shy.db.service.impl.ClassificationServiceImpl#addOne(com.shy.db.entity.XhyClassification)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L62-L78`
- `[L2 service]` `com.shy.db.service.impl.ClassificationServiceImpl#checkName(com.shy.db.entity.XhyClassification)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L115-L134`
- `[L2 service]` `com.shy.db.service.impl.ClassificationServiceImpl#getMaxSort(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L80-L85`
- `[L2 other]` `com.shy.common.util.RedisUtil#batchDel(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L106-L130`
- `[L3 service]` `com.shy.db.service.impl.ClassificationServiceImpl#resolveParentIdForCheck(com.shy.db.entity.XhyClassification)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L136-L152`
