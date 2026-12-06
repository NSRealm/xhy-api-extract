# `POST /mina/wx/signUp/createActivityExpertInvoiceAgency` — 幂等创建活动专家劳务代开记录

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `d0dce81f1ea52fcd` |
| 声明路径模板 | `/${minaCp.name}/wx/signUp/createActivityExpertInvoiceAgency` |
| 解析后路径 | `/mina/wx/signUp/createActivityExpertInvoiceAgency` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxActivityExpertInvoiceController#createActivityExpertInvoiceAgency(java.lang.Integer,java.lang.Long,com.shy.db.dto.ActivityExpertInvoiceCreateDto)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxActivityExpertInvoiceController.java#L33-L39` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：29） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.request-user` | 服务端从登录会话自动向标注 @RequestUser 的 Long 形参注入当前用户 userId（调用方无需也不能通过请求参数伪造）；value=true 时要求已登录且已绑定用户，value=false 时游客默认注入 0L。 |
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
| `queryOrForm` | `xh_id` | `java.lang.Integer` | 是 | - |  |
| `body` | `createDto` | `com.shy.db.dto.ActivityExpertInvoiceCreateDto` | 是 | - |  |

#### 请求对象展开：`createDto` (`com.shy.db.dto.ActivityExpertInvoiceCreateDto`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `id` | `java.lang.Long` | 是 | NotNull |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `userId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76）或参数绑定/@Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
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
      "type": "object",
      "properties": {
        "id": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "activityName": {
          "type": [
            "string",
            "null"
          ]
        },
        "projectItem": {
          "type": [
            "string",
            "null"
          ]
        },
        "amount": {
          "type": [
            "number",
            "null"
          ]
        },
        "invoiceAgencyId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "created": {
          "type": [
            "boolean",
            "null"
          ]
        }
      },
      "x-javaType": "com.shy.db.vo.ActivityExpertInvoiceContextVo"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：会员端幂等创建活动专家劳务代开记录（POST /mina/wx/signUp/createActivityExpertInvoiceAgency）：/mina/** 匿名准入叠加 Bearer/内网免登与请求签名校验，@RequestUser 注入当前用户。先 selectByIdForUpdate 行锁读 xhy_sign_up_expert 并校验专家归属/报名配置/租户；已有可用记录时幂等复用并绑定，否则校验活动代开开关与费用、金额、合同后 insertSelective 写 xhy_invoice_agency，再 updateInvoiceAgencyId 回写 xhy_sign_up_expert。方法带 @Transactional。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（HTTP 请求进入控制器即执行） | 解析必填参数 xh_id、注入 @RequestUser userId，校验 @RequestBody @Validated createDto，调用 activityExpertInvoiceService.create | WxActivityExpertInvoiceController, ActivityExpertInvoiceServiceImpl.create | 进入事务化业务方法，最终由 ResponseUtil.ok 包装返回 | `xhy-api/src/main/java/com/shy/wx/controller/WxActivityExpertInvoiceController.java#L33-L39` |
| 2 | 仅在 L110 if (shId == null \|\| userId == null \|\| signUpExpertId == null) 成立时触发 | loadAndAssertAccess 校验 xh_id、当前用户、createDto.id 三个参数，任一为空即抛 BizException（参数错误） | ActivityExpertInvoiceServiceImpl.loadAndAssertAccess | 返回 HTTP 200，抛 BizException「参数错误」 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L109-L112` |
| 3 | 无条件（参数非空后执行） | 调用 signUpExpertMapper.selectByIdForUpdate(signUpExpertId) 加行锁读 xhy_sign_up_expert，校验未删除且 shId 与 xh_id 一致 | xhy_sign_up_expert, signUpExpertMapper.selectByIdForUpdate | 记录不存在或已删除抛「未找到活动专家记录」，shId 不一致抛「无权限访问该活动专家记录」 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L113-L121`, `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpExpertMapper.xml#L54-78` |
| 4 | 无条件（活动专家记录加锁校验通过后执行） | 调用 expertService.getExpertById 经 expertInfoMapper.selectByPrimaryKey(id) 读 zp_expert_info，校验其 userId 等于当前用户 | zp_expert_info, expertInfoMapper.selectByPrimaryKey | 专家信息不存在或归属不符抛 BizException「无权限访问该活动专家记录」 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L122-L125`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L109-L112` |
| 5 | 无条件（专家归属校验通过后执行） | 调用 signUpInfoService.getSignUpInfoById 经 signUpInfoMapper.selectByPrimaryKey(id) 读 xhy_sign_up_info，校验其 shId 与 xh_id 一致 | xhy_sign_up_info, signUpInfoMapper.selectByPrimaryKey | 报名配置不存在或 shId 不一致抛 BizException「未找到活动报名配置」 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L126-L129`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L59-L62` |
| 6 | 无条件（报名配置校验通过后执行） | 校验 signUpExpert.signStatus 为 TRUE，并调用 userService.getById 经 userMapper.selectByPrimaryKey(userId) 读 xhy_user 校验 shId | xhy_sign_up_expert, xhy_user, userMapper.selectByPrimaryKey | 未提交表单抛「请先提交专家表单」，用户不存在或 shId 不一致抛「未找到专家用户信息」 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L130-L136`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47` |
| 7 | 仅在 L141 if (signUpExpert.getInvoiceAgencyId() != null) 时触发 | 调用 invoiceAgencyMapper.selectByPrimaryKey(signUpExpert.getInvoiceAgencyId()) 读 xhy_invoice_agency 取已绑定代开记录 | xhy_invoice_agency, invoiceAgencyMapper.selectByPrimaryKey | 查不到记录抛 BizException「劳务代开记录关联异常，请联系秘书处」，否则作为 existing 参与幂等分支 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L140-L146` |
| 8 | 仅在 signUpExpert.invoiceAgencyId 为空（L141 if 不成立）时触发 | 调用 invoiceAgencyMapper.selectBySignUpExpertId(signUpExpert.getId()) 按报名专家 ID 查询 xhy_invoice_agency 已存在代开记录 | xhy_invoice_agency, invoiceAgencyMapper.selectBySignUpExpertId | 返回可能为 null 的 existing 记录，供幂等分支判断 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L148`, `xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/XhyInvoiceAgencyMapper.xml#L31-36` |
| 9 | 仅在 L64 if (existing != null) 时触发 | 幂等复用：assertExistingAgencyUsable 校验记录可用，再调 bindAgency 经 signUpExpertMapper.updateInvoiceAgencyId(update) 回写 xhy_sign_up_expert 并 buildContext 返回 | xhy_sign_up_expert, signUpExpertMapper.updateInvoiceAgencyId | 绑定影响行数不为 1 抛「劳务代开记录关联状态已变更，请重新进入」，成功返回已有记录上下文 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L64-L67`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L163-L175` |
| 10 | 仅在 existing == null（L64 if (existing != null) 不成立）时触发 | assertInvoiceRequired 校验活动代开开关，再校验费用事项非空、劳务费大于 0、开启合同时已签署；随后 getAgencyInfoByUserId 读用户代开基础信息 | ActivityExpertInvoiceServiceImpl.assertInvoiceRequired, InvoiceAgencyServiceImpl.getAgencyInfoByUserId | 校验失败抛对应 BizException；成功得到 bank/bankNo 等基础信息，其中读取 xhy_user、xhy_global_form_config、xhy_form_answer、xhy_form_field 及 Redis 计数 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L70-L86`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L860-L878` |
| 11 | 无条件（活动代开开关与费用/金额/合同校验通过后执行） | 用 SequenceUtils.getLongSequence() 生成 ID，构造 XhyInvoiceAgency 后调用 invoiceAgencyMapper.insertSelective(agency) 写入 xhy_invoice_agency | xhy_invoice_agency, invoiceAgencyMapper.insertSelective | 新增一条活动专家来源（sourceType=活动专家）的劳务代开记录，invoiceStatus=0 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L86-L104`, `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L100-L125` |
| 12 | 仅在 existing == null（新建记录）且该报名专家尚未绑定 invoiceAgencyId 时触发 | 调用 bindAgency 经 signUpExpertMapper.updateInvoiceAgencyId(update) 把新记录 ID 回写 xhy_sign_up_expert，再 buildContext 返回 | xhy_sign_up_expert, signUpExpertMapper.updateInvoiceAgencyId | 更新影响行数不为 1 抛「劳务代开记录关联状态已变更，请重新进入」，成功返回 HTTP 200、业务码 0 上下文 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L105-L106`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L163-L175` |

### 5.2 副作用汇总

- **db_write** `xhy_invoice_agency`：invoiceAgencyMapper.insertSelective(agency) 新建活动专家劳务代开记录（sourceType=活动专家、sourceId、signUpExpertId、feeName、金额、银行信息）（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L86-L104`）
- **db_write** `xhy_sign_up_expert`：signUpExpertMapper.updateInvoiceAgencyId(update) 回写 invoiceAgencyId 与 updateTime，把代开记录绑定到报名专家（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L163-L175`, `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpExpertMapper.xml#L94-101`）
- **transaction** `ActivityExpertInvoiceServiceImpl.create`：@Transactional(rollbackFor=Exception.class)：insertSelective 与 updateInvoiceAgencyId 在同一事务内，异常整体回滚（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L59-L60`）
- **redis** `Constants.FIELD_OPTION_COUNT 表单选项计数缓存`：读取用户代开基础信息时，表单字段在 counterEnable 且 option 非空时经 redisUtil.get(Constants.FIELD_OPTION_COUNT+...) 读 Redis 计数缓存（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L47-L49`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142-L144`）

### 5.3 边界条件与异常分支

- 缺少必填请求参数 xh_id，或请求体 createDto 缺失 → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException → GlobeExceptionHandler）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- createDto 请求体绑定 → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException → GlobeExceptionHandler）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @RequestUser 上下文注入缺失（如 NoAuthorityException） → 返回 HTTP 200、业务码 426（GlobeExceptionHandler 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- signUpExpert.laborFeeItem 为空（劳务费用事项缺失） → 返回 HTTP 200、业务码 447，抛 BizException「劳务费用事项不能为空，请联系秘书处完善」（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L71-L73`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）
- laborAmount 为空或小于等于 0 → 返回 HTTP 200、业务码 447，抛 BizException「发放劳务费必须大于0，请联系秘书处完善」（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L75-L77`）
- 活动开启专家合同（expertContractEnabled=TRUE）但 signedContractUrl 为空 → 返回 HTTP 200、业务码 447，抛 BizException「请先完成劳务合同签署」（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L79-L82`）
- 已有代开记录被逻辑删除，或 shId/userId/signUpExpertId 关联不一致 → 返回 HTTP 200，抛 BizException「劳务代开记录已删除，请联系秘书处处理」或「劳务代开记录关联异常，请联系秘书处」（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L151-L159`）
- updateInvoiceAgencyId 更新影响行数不为 1（绑定状态并发变更） → 返回 HTTP 200，抛 BizException「劳务代开记录关联状态已变更，请重新进入」（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L171-L172`）
- @Valid/@Validated 请求体或表单参数绑定校验失败（BindException/MethodArgumentNotValidException） → 返回 HTTP 200、业务码 443（GlobeExceptionHandler#L62-L66 调用 ResponseUtil.badArgument()）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）

### 5.4 静态不可判定 / 待核实项

- FormFieldReadSupport 的 Redis 计数读取与 ReflectUtils.setProps 表单答案映射细节切片被截断，字段到银行信息的映射规则未完全核实。
- SequenceUtils.getLongSequence 抛出的 RuntimeException（时钟回拨）在全局异常处理中的响应映射未在 responses 中给出。
- BizException 在各分支的全局业务码仅部分明确（responses 仅 1 处 447），其余分支业务码无法静态确认。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_invoice_agency` | 无条件 | `invoiceAgencyMapper.insertSelective(agency)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L104` |
| `read` (SELECT) | `xhy_sign_up_expert` | 无条件 | `signUpExpertMapper.selectByIdForUpdate(signUpExpertId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L114` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpExpertMapper.xml#L54-78` |
| `read` (SELECT) | `xhy_sign_up_expert` | 无条件 | `signUpExpertMapper.selectByPrimaryKey(signUpExpertId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L115` |
| `read` (SELECT) | `xhy_invoice_agency` | L141 if (signUpExpert.getInvoiceAgencyId() != null) | `invoiceAgencyMapper.selectByPrimaryKey(signUpExpert.getInvoiceAgencyId())` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L142` |
| `read` (SELECT) | `xhy_invoice_agency` | 无条件 | `invoiceAgencyMapper.selectBySignUpExpertId(signUpExpert.getId())` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L148` / XML `xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/XhyInvoiceAgencyMapper.xml#L31-36` |
| `write` (UPDATE) | `xhy_sign_up_expert` | L64 if (existing != null) | `signUpExpertMapper.updateInvoiceAgencyId(update)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L171` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpExpertMapper.xml#L94-101` |
| `read` (SELECT) | `xhy_sign_up_info` | 无条件 | `signUpInfoMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L61` |
| `read` (SELECT) | `zp_expert_info` | 无条件 | `expertInfoMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L111` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `xhy_global_form_config` | 无条件 | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_form_answer` | 无条件 | `answerMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L51` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `com.shy.common.exception.BizException` | `-` | L72 if (feeName == null) | `new BizException("劳务费用事项不能为空，请联系秘书处完善")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L73` |
| `com.shy.common.exception.BizException` | `-` | L76 if (amount == null \|\| amount.compareTo(BigDecimal.ZERO) <= 0) | `new BizException("发放劳务费必须大于0，请联系秘书处完善")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L77` |
| `com.shy.common.exception.BizException` | `-` | L81 if (businessContract == null) | `new BizException("请先完成劳务合同签署")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L82` |
| `com.shy.common.exception.BizException` | `-` | L110 if (shId == null \|\| userId == null \|\| signUpExpertId == null) | `new BizException("参数错误")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L111` |
| `com.shy.common.exception.BizException` | `-` | L116 if (signUpExpert == null \|\| Boolean.TRUE.equals(signUpExpert.getDeleted())) | `new BizException("未找到活动专家记录")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L117` |
| `com.shy.common.exception.BizException` | `-` | L119 if (!Objects.equals(signUpExpert.getShId(),shId)) | `new BizException("无权限访问该活动专家记录")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L120` |
| `com.shy.common.exception.BizException` | `-` | L123 if (expertInfo == null \|\| !Objects.equals(expertInfo.getUserId(),userId)) | `new BizException("无权限访问该活动专家记录")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L124` |
| `com.shy.common.exception.BizException` | `-` | L127 if (signUpInfo == null \|\| !Objects.equals(signUpInfo.getShId(),shId)) | `new BizException("未找到活动报名配置")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L128` |
| `com.shy.common.exception.BizException` | `-` | L130 if (!Boolean.TRUE.equals(signUpExpert.getSignStatus())) | `new BizException("请先提交专家表单")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L131` |
| `com.shy.common.exception.BizException` | `-` | L134 if (user == null \|\| !Objects.equals(user.getShId(),shId)) | `new BizException("未找到专家用户信息")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L135` |
| `com.shy.common.exception.BizException` | `-` | L143 if (linked == null) | `new BizException("劳务代开记录关联异常，请联系秘书处")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L144` |
| `com.shy.common.exception.BizException` | `-` | L152 if (Boolean.TRUE.equals(agency.getDeleted())) | `new BizException("劳务代开记录已删除，请联系秘书处处理")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L153` |
| `com.shy.common.exception.BizException` | `-` | L155 if (!Objects.equals(agency.getShId(),access.signUpExpert.getShId()) \|\| !Objects.equals(agency.getUserId(...) | `new BizException("劳务代开记录关联异常，请联系秘书处")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L159` |
| `com.shy.common.exception.BizException` | `-` | L171 if (signUpExpertMapper.updateInvoiceAgencyId(update) != 1) | `new BizException("劳务代开记录关联状态已变更，请重新进入")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L172` |
| `com.shy.common.exception.BizException` | `-` | L178 if (!Boolean.TRUE.equals(signUpInfo.getExpertInvoiceEnabled())) | `new BizException("当前活动无需申请劳务发票代开")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L179` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(user == null,"未找到用户信息！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L863` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(shId != null && !shId.equals(user.getShId()),"未找到用户信息！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L864` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L60`)
- **事件 / Redis / MQ 交互**：`get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/29 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxActivityExpertInvoiceController#createActivityExpertInvoiceAgency(java.lang.Integer,java.lang.Long,com.shy.db.dto.ActivityExpertInvoiceCreateDto)` → `xhy-api/src/main/java/com/shy/wx/controller/WxActivityExpertInvoiceController.java#L33-L39`
- `[L1 service]` `com.shy.db.service.impl.ActivityExpertInvoiceServiceImpl#create(java.lang.Integer,java.lang.Long,com.shy.db.dto.ActivityExpertInvoiceCreateDto)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L59-L107`
- `[L2 service]` `com.shy.db.service.impl.ActivityExpertInvoiceServiceImpl#loadAndAssertAccess(java.lang.Integer,java.lang.Long,java.lang.Long,boolean)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L109-L138`
- `[L2 service]` `com.shy.db.service.impl.ActivityExpertInvoiceServiceImpl#findExistingAgency(com.shy.db.entity.XhySignUpExpert)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L140-L149`
- `[L2 service]` `com.shy.db.service.impl.ActivityExpertInvoiceServiceImpl#assertExistingAgencyUsable(com.shy.db.entity.XhyInvoiceAgency,com.shy.db.service.impl.ActivityExpertInvoiceServiceImpl.InvoiceAccess)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L151-L161`（条件：`L64 if (existing != null)`）
- `[L2 service]` `com.shy.db.service.impl.ActivityExpertInvoiceServiceImpl#bindAgency(com.shy.db.entity.XhySignUpExpert,java.lang.Long)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L163-L175`（条件：`L64 if (existing != null)`）
- `[L2 service]` `com.shy.db.service.impl.ActivityExpertInvoiceServiceImpl#buildContext(com.shy.db.service.impl.ActivityExpertInvoiceServiceImpl.InvoiceAccess,com.shy.db.entity.XhyInvoiceAgency)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L183-L192`（条件：`L64 if (existing != null)`）
- `[L2 service]` `com.shy.db.service.impl.ActivityExpertInvoiceServiceImpl#assertInvoiceRequired(com.shy.db.entity.XhySignUpInfo)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L177-L181`
- `[L2 service]` `com.shy.db.service.impl.InvoiceAgencyServiceImpl#getAgencyInfoByUserId(java.lang.Long)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L855-L858`
- `[L2 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`
- `[L3 service]` `com.shy.db.service.impl.ExpertServiceImpl#getExpertById(java.lang.Long)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertServiceImpl.java#L291-L294`
- `[L3 service]` `com.shy.db.service.impl.SignUpInfoServiceImpl#getSignUpInfoById(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L59-L62`
- `[L3 service]` `com.shy.db.service.impl.UserServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116`
- `[L3 service]` `com.shy.db.service.impl.InvoiceAgencyServiceImpl#getAgencyInfoByUserId(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L860-L878`
- `[L3 other]` `com.shy.common.util.SequenceUtils#getNowTime()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171`
- `[L3 other]` `com.shy.common.util.SequenceUtils#getNextMill()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167`（条件：`L110 if (sequence == 0L)`）
- `[L4 service]` `com.shy.db.service.impl.ExpertCoreServiceImpl#getExpertById(java.lang.Long)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L109-L112`
- `[L4 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47`
- `[L4 service]` `com.shy.db.service.impl.InvoiceAgencyServiceImpl#toXhyUser(com.shy.common.bo.UserBo)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L906-L916`
- `[L4 service]` `com.shy.db.member.spi.UserPoolSpiImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/UserPoolSpiImpl.java#L20-L23`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getAnsByRecordIdLimitOne(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1430-L1434`
- `[L4 other]` `com.shy.common.util.ReflectUtils#setProps(java.util.Map,java.lang.Object[])` → `xhy-common/src/main/java/com/shy/common/util/ReflectUtils.java#L33-L72`
- `[L5 service]` `com.shy.db.member.spi.UserPoolSpiImpl#toBo(com.shy.db.entity.XhyUser)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/UserPoolSpiImpl.java#L47-L54`
