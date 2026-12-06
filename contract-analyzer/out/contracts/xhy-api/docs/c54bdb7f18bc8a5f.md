# `POST /minaAdmin/user_apply_config/updateApplyConfig` — 编辑入会申请流程

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `c54bdb7f18bc8a5f` |
| 声明路径模板 | `/minaAdmin/user_apply_config/updateApplyConfig` |
| 解析后路径 | `/minaAdmin/user_apply_config/updateApplyConfig` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.minaAdmin.controller.MinaAdminMemberApplyConfigController#updateApplyConfig(com.shy.db.bo.MemberApplySetting,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminMemberApplyConfigController.java#L35-L40` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：7） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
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
| `body` | `applySetting` | `com.shy.db.bo.MemberApplySetting` | 是 | - |  |
| `queryOrForm` | `shId` | `java.lang.Integer` | 是 | - |  |

#### 请求对象展开：`applySetting` (`com.shy.db.bo.MemberApplySetting`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `type` | `java.lang.Integer` | 否 | - | 流程配置类型：0 标准配置  1 自定义配置 |
| `audit` | `boolean` | 否 | - | 审核开关 |
| `pay` | `boolean` | 否 | - | 申请缴费 |
| `payAfterAudit` | `boolean` | 否 | - | 审核后缴费 |
| `committeeAudit` | `boolean` | 否 | - | 专委会审核 |
| `processTemplateId` | `java.lang.Integer` | 否 | - | 流程模板ID |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端编辑入会申请流程配置。接口在 /minaAdmin 下要求管理员 Bearer 令牌主体，并受签名、频控、请求体缓存等全局拦截。控制器接收 body applySetting 与必填 query shId，先校验“缴纳会费”与“审核后缴费”节点互斥（违规抛 BizException），再把 applySetting 序列化为 JSON 写入 XhyGlobalConfig(id=shId) 的 applyConfig，交由 ChamberConfigService.updateGlobalConfig 按 updateArrearsDays 分支更新 xhy_global_config，并按条件清理官网导航与文章缓存。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（请求进入即执行参数绑定） | 绑定请求体 applySetting（MemberApplySetting）与必填 query 参数 shId，缺失/格式错误由全局异常处理器映射。 | applySetting, shId | 得到 applySetting 与 shId；否则 200/443 或 200/445 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminMemberApplyConfigController.java#L35-L40`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66` |
| 2 | 无条件（进入服务后立即执行校验） | AssertUtils.check(!(applySetting.isPay() && applySetting.isPayAfterAudit()),"缴纳会费节点互斥，无法全部开启！")，两个缴费节点同时开启时抛 BizException。 | MemberApplySetting | 校验通过继续；违规抛 BizException | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L388-L391`, `xhy-common/src/main/java/com/shy/common/util/AssertUtils.java#L9-L13` |
| 3 | 无条件（互斥校验通过后执行） | 新建 XhyGlobalConfig 并设置 id=shId、applyConfig=JsonUtils.objectToJson(applySetting)，调用 chamberConfigService.updateGlobalConfig(globalConfig)。 | XhyGlobalConfig | 待更新配置对象组装完成并进入 updateGlobalConfig | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L392-L395` |
| 4 | 无条件（进入 updateGlobalConfig 后执行） | 以 Boolean.TRUE.equals(globalConfig.getMemberFeeArrearsDaysSet()) 计算 updateArrearsDays，为 true 时 validateMemberFeeArrearsDays 校验欠费天数 0~3650，并设置 updateTime。 | XhyGlobalConfig | 得到 updateArrearsDays 标志与 updateTime | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L186-L191`, `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L210-L217` |
| 5 | 仅在 L192 if (updateArrearsDays) 成立时触发 | globalConfigMapper.updateByPrimaryKeySelectiveForce(globalConfig,Collections.singletonList("memberFeeArrearsDays")) 强制更新 xhy_global_config，使欠费时长留空也能清空。 | xhy_global_config | 含 memberFeeArrearsDays 字段在内的选择性强制更新 | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L192-L195` |
| 6 | 仅在 L192 else !(updateArrearsDays) 成立时触发 | globalConfigMapper.updateByPrimaryKeySelective(globalConfig) 按主键选择性更新 xhy_global_config。 | xhy_global_config | 跳过 null 字段更新配置行 | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L196-L198` |
| 7 | 仅在 L201 if (StrUtil.isNotBlank(globalConfig.getBranchColumnConfig()) \|\| globalConfig.getApplyTypeConfig() != null) 成立时触发 | redisUtil.batchDel(Constants.PC_WEB_NAVIGATION + globalConfig.getId() + ":") 按前缀扫描并删除官网导航缓存。 | Redis:PC_WEB_NAVIGATION:* | 匹配前缀的缓存 key 被批量删除 | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L200-L203`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L106-L130` |
| 8 | 仅在 L205 if (globalConfig.getArticleNewFlag() != null) 成立时触发 | redisUtil.del(Constants.ARTICLE_NEW_FLAG + globalConfig.getId()) 删除文章新标记缓存。 | Redis:ARTICLE_NEW_FLAG | 指定 key 被删除 | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L204-L206`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L84-L104` |
| 9 | 无条件（配置更新完成后执行） | 返回 ResponseUtil.ok()。 | ResponseUtil | HTTP 200、业务码 0 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminMemberApplyConfigController.java#L38-L39`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **db_write** `xhy_global_config`：globalConfigMapper.updateByPrimaryKeySelectiveForce(globalConfig,Collections.singletonList("memberFeeArrearsDays")) 或 globalConfigMapper.updateByPrimaryKeySelective(globalConfig) 更新 xhy_global_config（id=shId）的 apply_config 等配置字段（`xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L194`, `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L197`）
- **cache** `Redis: PC_WEB_NAVIGATION:{shId}:* / ARTICLE_NEW_FLAG:{shId}`：redisUtil.batchDel(Constants.PC_WEB_NAVIGATION + id + ":") 批量删除导航缓存，redisUtil.del(Constants.ARTICLE_NEW_FLAG + id) 删除文章新标记缓存（`xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L203`, `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L206`）

### 5.3 边界条件与异常分支

- applySetting.isPay() 与 isPayAfterAudit() 同时为 true → 抛出 BizException（“缴纳会费节点互斥，无法全部开启！”），由全局异常处理返回 HTTP 200（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L390`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）
- updateArrearsDays 为 true 且 memberFeeArrearsDays 非空且超出 0~3650 → 抛出 ValidateException，返回 HTTP 200、业务码 447，提示“允许欠费时长须为 0 到 3650 的整数，留空表示不启用”（`xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L214-L215`）
- 缺少 query 参数 shId → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`）
- 请求体 applySetting 无法解析或类型不匹配 → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`）

### 5.4 静态不可判定 / 待核实项

- MemberApplySetting 字段结构未在包内，isPay/isPayAfterAudit 语义按方法名推断
- 本接口构造的 XhyGlobalConfig 未设置 memberFeeArrearsDaysSet，实际多走 else 分支的结论属静态推断
- PC_WEB_NAVIGATION、ARTICLE_NEW_FLAG 常量值与缓存 key 结构未在包内给出
- updateGlobalConfig 无事务，写库与清缓存的原子性未保证
- shId 对应 xhy_global_config 行不存在时更新影响 0 行，未见存在性校验

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_global_config` | L192 if (updateArrearsDays) | `globalConfigMapper.updateByPrimaryKeySelectiveForce(globalConfig,Collections.singletonList("memberFeeArrearsDays"))` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L194` |
| `write` (DML) | `xhy_global_config` | L192 else !(updateArrearsDays) | `globalConfigMapper.updateByPrimaryKeySelective(globalConfig)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L197` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `com.shy.common.exception.BizException` | `-` | L10 if (!expression) | `new BizException(message)` | `xhy-common/src/main/java/com/shy/common/util/AssertUtils.java#L11` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L214 if (days < 0 \|\| days > MEMBER_FEE_ARREARS_DAYS_MAX) | `new ValidateException("允许欠费时长须为 0 到 3650 的整数，留空表示不启用")` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L215` |

- **事件 / Redis / MQ 交互**：`batchDel` (`xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L203`); `del` (`xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L206`); `execute` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L112`); `scan` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L117`); `delete` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L125`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L128`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L128`); `delete` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L95`); `delete` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L97`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L101`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.minaAdmin.controller.MinaAdminMemberApplyConfigController#updateApplyConfig(com.shy.db.bo.MemberApplySetting,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminMemberApplyConfigController.java#L35-L40`
- `[L1 service]` `com.shy.db.service.impl.UserApplyConfigServiceImpl#updateApplyConfig(java.lang.Integer,com.shy.db.bo.MemberApplySetting)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L388-L396`
- `[L2 other]` `com.shy.common.util.AssertUtils#check(boolean,java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/AssertUtils.java#L9-L13`
- `[L2 service]` `com.shy.db.service.impl.ChamberConfigServiceImpl#updateGlobalConfig(com.shy.db.entity.XhyGlobalConfig)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L185-L208`
- `[L3 service]` `com.shy.db.service.impl.ChamberConfigServiceImpl#validateMemberFeeArrearsDays(java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L210-L217`（条件：`L188 if (updateArrearsDays)`）
- `[L3 other]` `com.shy.common.util.RedisUtil#batchDel(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L106-L130`（条件：`L201 if (StrUtil.isNotBlank(globalConfig.getBranchColumnConfig()) || globalConfig.getApplyTypeConfig() != nul...)`）
- `[L3 other]` `com.shy.common.util.RedisUtil#del(java.lang.String[])` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L84-L104`（条件：`L205 if (globalConfig.getArticleNewFlag() != null)`）
