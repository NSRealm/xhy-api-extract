# `GET /mms/user/searchMember` — searchMember

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `f70e4fcdecd0471c` |
| 声明路径模板 | `/mms/user/searchMember` |
| 解析后路径 | `/mms/user/searchMember` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.shy.mms.controller.MmsUserController#searchMember(java.lang.Integer,java.lang.String)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/mms/controller/MmsUserController.java#L309-L317` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：3） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 50 | `dataMasking` | `masking.desensitization-data` | 当处理器方法或类标注 @DesensitizationData 时，在 preHandle 开启 ThreadLocal 脱敏开关，响应 JSON 序列化阶段由 DesensitizationSerialize 对标注 @Desensitization 的 String 字段按类型脱敏，afterCompletion 清理上下文。 |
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
| `query` | `keyword` | `java.lang.String` | 是 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `456` | `application/json` | `json` |  |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "object",
  "properties": {
    "errno": {
      "const": 456
    },
    "errmsg": {
      "const": "请输入需要查询的会员信息！"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：按单位名称或用户名模糊搜索会员（GET /mms/user/searchMember，MmsUserController.searchMember）。shId、keyword 为必填 query，受 Bearer 令牌与请求签名校验，响应标注 @DesensitizationData 走脱敏拦截器。keyword 空白时直接返回业务码 456；否则固定分页取前 20 条，经 XhyMemberMapper.getMembersByCompanyNameOrUsername 关联查询 xhy_member/xhy_user/xhy_company/zp_job；无写库与跨服务调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | MmsUserController.searchMember 接收 @RequestParam shId、keyword，方法标注 @DesensitizationData，对返回数据启用脱敏处理。 | /mms/user/searchMember, @DesensitizationData | 进入搜索逻辑，响应将经脱敏拦截器处理 | `xhy-api/src/main/java/com/shy/mms/controller/MmsUserController.java#L309-L311` |
| 2 | 仅在 L312 if (StringUtils.isBlank(keyword)) 成立时触发 | keyword 为空白时执行 return ResponseUtil.fail(456, "请输入需要查询的会员信息！")，不查询数据库。 | ResponseUtil.fail(456, ...), StringUtils.isBlank(keyword) | 返回 HTTP 200、业务码 456，提示“请输入需要查询的会员信息！” | `xhy-api/src/main/java/com/shy/mms/controller/MmsUserController.java#L312-L314` |
| 3 | 无条件（前置校验通过后执行） | memberService.getMembersByCompanyNameOrUsername(shId, keyword)：先 PageHelper.startPage(1, 20) 固定取前 20 条，再转发 memberQueryService 查询。 | PageHelper.startPage(1, 20), getMembersByCompanyNameOrUsername | 查询被限制为第 1 页、每页 20 条 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L475-L479` |
| 4 | 无条件（前置校验通过后执行） | memberMapper.getMembersByCompanyNameOrUsername(shId, keyword) 执行 XhyMemberMapper.xml 中的关联查询，按单位名称/用户名匹配并读取 xhy_member、xhy_user、xhy_company、zp_job 数据。 | xhy_member, xhy_user, xhy_company | 得到符合条件的 MemberExpireInfo 列表（最多 20 条） | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L334-L337`, `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1180-1196` |
| 5 | 无条件（前置校验通过后执行） | controller 将结果经 ResponseUtil.ok(list) 返回，响应体由 @DesensitizationData 脱敏后输出。 | ResponseUtil.ok(list), MemberExpireInfo | 返回 HTTP 200、业务码 0，data 为会员搜索结果列表 | `xhy-api/src/main/java/com/shy/mms/controller/MmsUserController.java#L315-L316`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.3 边界条件与异常分支

- keyword 为空白字符串（含纯空格，StringUtils.isBlank 为 true） → 返回 HTTP 200、业务码 456，提示“请输入需要查询的会员信息！”（`xhy-api/src/main/java/com/shy/mms/controller/MmsUserController.java#L312-L314`）
- 缺少必填 query 参数 shId 或 keyword → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- shId 参数类型转换失败（如传入非数字） → 返回 HTTP 200、业务码 445（TypeMismatch 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- 查询无匹配结果（keyword 非空白但无命中） → 返回 HTTP 200、业务码 0，data 为空列表（`xhy-api/src/main/java/com/shy/mms/controller/MmsUserController.java#L315-L316`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`）

### 5.4 静态不可判定 / 待核实项

- XhyMemberMapper.getMembersByCompanyNameOrUsername 的 XML 动态 if 条件细节未完全展开，匹配字段以 mapper XML 为准。
- @DesensitizationData 实际脱敏字段范围由脱敏拦截器与注解实现决定。
- 结果列表的排序规则由 XML 决定，静态摘要未给出。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberMapper.getMembersByCompanyNameOrUsername(shId,keyword)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L336` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1180-1196` |
| `read` (SELECT) | `zp_job` | 无条件 | `memberMapper.getMembersByCompanyNameOrUsername(shId,keyword)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L336` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1180-1196` |
| `read` (SELECT) | `xhy_user` | 无条件 | `memberMapper.getMembersByCompanyNameOrUsername(shId,keyword)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L336` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1180-1196` |
| `read` (SELECT) | `xhy_company` | 无条件 | `memberMapper.getMembersByCompanyNameOrUsername(shId,keyword)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L336` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1180-1196` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.mms.controller.MmsUserController#searchMember(java.lang.Integer,java.lang.String)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsUserController.java#L309-L317`
- `[L1 service]` `com.shy.db.service.impl.MemberServiceImpl#getMembersByCompanyNameOrUsername(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L475-L479`
- `[L2 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getMembersByCompanyNameOrUsername(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L334-L337`
