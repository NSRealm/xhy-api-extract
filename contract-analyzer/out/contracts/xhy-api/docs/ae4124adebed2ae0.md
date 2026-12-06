# `POST /admin/signUp/updateFee` — 编辑报名费用

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `ae4124adebed2ae0` |
| 声明路径模板 | `/admin/signUp/updateFee` |
| 解析后路径 | `/admin/signUp/updateFee` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminSignUpController#updateFee(java.lang.Integer,com.shy.db.entity.XhySignUpFee)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminSignUpController.java#L140-L146` |
| 行为复杂度 | `BRANCHED`（调用闭包方法数：5） |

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
| `modelAttribute` | `fee` | `com.shy.db.entity.XhySignUpFee` | 否 | - |  |

#### 请求对象展开：`fee` (`com.shy.db.entity.XhySignUpFee`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `id` | `java.lang.Long` | 是 | NotNull |  |
| `shId` | `java.lang.Integer` | 否 | - |  |
| `suId` | `java.lang.Long` | 是 | NotNull |  |
| `feeType` | `java.lang.Integer` | 否 | - | 费用类型 -1 补考费用 0报名费用 >0为附加费用 |
| `feeName` | `java.lang.String` | 是 | NotBlank | 费用名称 |
| `feeDesc` | `java.lang.String` | 否 | - | 费用描述 |
| `memberFee` | `java.math.BigDecimal` | 是 | NotNull | 会员费用 |
| `noMemberFee` | `java.math.BigDecimal` | 是 | NotNull | 非会员费用 |
| `groupFee` | `java.math.BigDecimal` | 否 | - | 团购价（仅票种 fee_type=0；价格模式必填） |
| `sortOrder` | `java.lang.Integer` | 否 | - |  |
| `createTime` | `java.util.Date` | 否 | - |  |
| `updateTime` | `java.util.Date` | 否 | - |  |
| `deleted` | `java.lang.Boolean` | 否 | - |  |
| `needProof` | `java.lang.Boolean` | 否 | - | 是否需要上传身份凭证 |
| `proofTips` | `java.lang.String` | 否 | - | 是否需要上传身份凭证 |
| `online` | `java.lang.Boolean` | 否 | - | 是否上线：0下线，1上线 |
| `subjectId` | `java.lang.Long` | 否 | - |  |
| `discountEnable` | `java.lang.Boolean` | 否 | - |  |
| `typeName` | `java.lang.String` | 否 | - |  |
| `checkNum` | `java.lang.Long` | 否 | - |  |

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
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（3 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端编辑报名票种费用接口，POST /admin/signUp/updateFee，请求体 XhySignUpFee 以 @Validated(Valid.Update) 绑定，shId 由 @RequestShId 注入后覆盖。需管理端令牌与租户上下文，签名校验、请求体缓存等横切规则按全局配置生效。先按 id+sh_id 查询 xhy_sign_up_fee 校验归属（未找到抛 447），再归一化团购价并读取 xhy_sign_up_info 校验团购配置，最后 updateByPrimaryKeySelective 写 xhy_sign_up_fee 且强制清空上线状态。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | AdminSignUpController 绑定 @Validated(Valid.Update) XhySignUpFee，执行 fee.setShId(shId) 覆盖登录租户，再调用 signUpInfoService.updateFee(fee)。 | XhySignUpFee, signUpInfoService.updateFee | 请求体中的 shId 被强制替换为当前登录租户。 | `xhy-api/src/main/java/com/shy/admin/controller/AdminSignUpController.java#L140-L145` |
| 2 | 无条件（前置校验通过后执行） | AssertUtils.error 校验 id/shId 非空且 feeMapper.selectByPrimaryKeyWithTenant(fee.getId(),fee.getShId()) 能读到 xhy_sign_up_fee，否则抛异常。 | xhy_sign_up_fee, feeMapper.selectByPrimaryKeyWithTenant | 未找到费用时返回 HTTP 200、业务码 447「未找到费用信息！」；存在则继续。 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeWriteSupport.java#L61-L64` |
| 3 | 无条件（前置校验通过后执行） | normalizeTicketGroupFee：feeType 非 0 时清空 groupFee；feeType=0 且 groupFee 非空时校验不得小于 0，否则抛 447「票种团购价不能小于0」。 | XhySignUpFee.groupFee, normalizeTicketGroupFee | 非票种费用（feeType 非 0）的团购价被清空；负值团购价返回业务码 447。 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeWriteSupport.java#L93-L101` |
| 4 | 无条件（fee.getSuId() 非空时执行，否则校验后直接返回） | 读取 xhy_sign_up_info：signUpInfoMapper.selectByPrimaryKey(id) 查活动配置，若开启团购价且 groupPreferType=2 而 groupFee 为空，抛 447。 | xhy_sign_up_info, signUpInfoMapper.selectByPrimaryKey | 团购配置开启但票种团购价为空时返回 HTTP 200、业务码 447「开启团购价格后，票种团购价不能为空」。 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeWriteSupport.java#L103-L110`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpInfoQuerySupport.java#L24-L29` |
| 5 | 无条件（前置校验通过后执行） | 设置 fee.updateTime=new Date()、fee.setOnline(null)（上下线改由 updateFeeOnline 处理），执行 feeMapper.updateByPrimaryKeySelective(fee) 写 xhy_sign_up_fee。 | xhy_sign_up_fee, feeMapper.updateByPrimaryKeySelective | 仅更新提交的非空字段，本次请求不会改变费用上线状态。 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeWriteSupport.java#L65-L69` |
| 6 | 无条件（前置校验通过后执行） | 控制器返回 ResponseUtil.ok()。 | ResponseUtil.ok | 返回 HTTP 200、业务码 0 的成功 JSON。 | `xhy-api/src/main/java/com/shy/admin/controller/AdminSignUpController.java#L144-L145`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **db_write** `xhy_sign_up_fee`：SignUpFeeWriteSupport#updateFee 归一化团购价并置空 online 后，调用 feeMapper.updateByPrimaryKeySelective(fee) 选择性更新 xhy_sign_up_fee。（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeWriteSupport.java#L65-L69`）

### 5.3 边界条件与异常分支

- fee.id 或 fee.shId 为空，或按 id+sh_id 查询 xhy_sign_up_fee 无记录 → 返回 HTTP 200、业务码 447，消息「未找到费用信息！」（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeWriteSupport.java#L63-L64`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）
- 票种（feeType=0）且 groupFee 非空，但 groupFee 小于 0 → 返回 HTTP 200、业务码 447，消息「票种团购价不能小于0」（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeWriteSupport.java#L100-L101`）
- 活动开启团购价（groupDiscountEnable=true 且 groupPreferType=2）但 fee.groupFee 为空 → 返回 HTTP 200、业务码 447，消息「开启团购价格后，票种团购价不能为空」（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeWriteSupport.java#L108-L110`）
- @RequestShId 上下文注入缺失（如未携带有效管理端登录态） → 返回 HTTP 200、业务码 426（NoAuthorityException 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）

### 5.4 静态不可判定 / 待核实项

- @Validated(Valid.Update) 对 XhySignUpFee 的具体字段约束与校验提示语未在 digest 中给出。
- feeType 与 groupPreferType 的业务取值枚举未在 digest 中给出，仅可见与 0、2 的直接比较。
- signUpInfoMapper.selectByPrimaryKey 的 SQL 与 XML 未在 digest 中展开，读取列范围无法静态确认。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_sign_up_fee` | 无条件 | `feeMapper.selectByPrimaryKeyWithTenant(fee.getId(),fee.getShId())` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeWriteSupport.java#L64` |
| `write` (DML) | `xhy_sign_up_fee` | 无条件 | `feeMapper.updateByPrimaryKeySelective(fee)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeWriteSupport.java#L69` |
| `read` (SELECT) | `xhy_sign_up_info` | 无条件 | `signUpInfoMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpInfoQuerySupport.java#L28` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(fee.getId() == null \|\| fee.getShId() == null \|\| feeMapper.selectByPrimaryKeyWithTenant(fee.getId(),fee.getShId()) == null,"未找到费用信息！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeWriteSupport.java#L63` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L100 if (fee.getGroupFee() != null) | `AssertUtils.error(fee.getGroupFee().compareTo(BigDecimal.ZERO) < 0,"票种团购价不能小于0")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeWriteSupport.java#L101` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L108 if (signUpInfo != null && Boolean.TRUE.equals(signUpInfo.getGroupDiscountEnable()) && Objects.equals(sig...) | `AssertUtils.error(fee.getGroupFee() == null,"开启团购价格后，票种团购价不能为空")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeWriteSupport.java#L110` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminSignUpController#updateFee(java.lang.Integer,com.shy.db.entity.XhySignUpFee)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminSignUpController.java#L140-L146`
- `[L1 service]` `com.shy.db.service.impl.SignUpInfoServiceImpl#updateFee(com.shy.db.entity.XhySignUpFee)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L393-L396`
- `[L2 component]` `com.shy.db.service.impl.SignUpFeeWriteSupport#updateFee(com.shy.db.entity.XhySignUpFee)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeWriteSupport.java#L57-L70`
- `[L3 component]` `com.shy.db.service.impl.SignUpFeeWriteSupport#normalizeTicketGroupFee(com.shy.db.entity.XhySignUpFee)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeWriteSupport.java#L90-L112`
- `[L4 component]` `com.shy.db.service.support.SignUpInfoQuerySupport#getSignUpInfoById(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpInfoQuerySupport.java#L24-L29`
