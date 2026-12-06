# `GET /mina/practitioner/getCurrentEffectiveRegistrationForApply` — 获取个人当前有效登记，用于离职/变更执业机构申请

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `de2decb8738faa32` |
| 声明路径模板 | `/${minaCp.name}/practitioner/getCurrentEffectiveRegistrationForApply` |
| 解析后路径 | `/mina/practitioner/getCurrentEffectiveRegistrationForApply` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxPractitionerController#getCurrentEffectiveRegistrationForApply(java.lang.Integer,java.lang.Long,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxPractitionerController.java#L199-L204` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：33） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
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
| `query` | `shId` | `java.lang.Integer` | 是 | - |  |
| `query` | `practitionerType` | `java.lang.Long` | 是 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `userId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（6 处） |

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
        "shId": {
          "type": [
            "integer",
            "null"
          ]
        },
        "mcId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "companyId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer",
          "description": "执业机构id"
        },
        "certId": {
          "type": [
            "integer",
            "null"
          ]
        },
        "subjectId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "id": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "typeId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "typeName": {
          "type": [
            "string",
            "null"
          ]
        },
        "username": {
          "type": [
            "string",
            "null"
          ]
        },
        "formId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "auditStatus": {
          "type": [
            "integer",
            "null"
          ]
        },
        "auditTime": {
          "type": [
            "string",
            "null"
          ],
          "format": "date-time",
          "x-pattern": "yyyy-MM-dd HH:mm:ss"
        },
        "reason": {
          "type": [
            "string",
            "null"
          ]
        },
        "registration": {
          "type": "object",
          "properties": {
            "practitionerType": {
              "type": [
                "string",
                "null"
              ],
              "x-javaType": "java.lang.Long",
              "x-jacksonRule": "CustomLongSerializer"
            },
            "practitionerId": {
              "type": [
                "string",
                "null"
              ],
              "x-javaType": "java.lang.Long",
              "x-jacksonRule": "CustomLongSerializer"
            },
            "id": {
              "type": [
                "string",
                "null"
              ],
              "x-javaType": "java.lang.Long",
              "x-jacksonRule": "CustomLongSerializer"
            },
            "auditStatus": {
              "type": [
                "integer",
                "null"
              ]
            },
            "companyId": {
              "type": [
                "string",
                "null"
              ],
              "x-javaType": "java.lang.Long",
              "x-jacksonRule": "CustomLongSerializer",
              "description": "执业机构"
            },
            "companyName": {
              "type": [
                "string",
                "null"
              ]
            },
            "registrationNo": {
              "type": [
                "string",
                "null"
              ],
              "description": "登记编号"
            },
            "registrationType": {
              "type": [
                "integer",
                "null"
              ],
              "description": "登记类型"
            },
            "registrationTypeName": {
              "type": [
                "string",
                "null"
              ]
            },
            "status": {
              "type": [
                "boolean",
                "null"
              ],
              "description": "登记状态  1 正常 0 注销"
            },
            "registrationTime": {
              "type": [
                "string",
                "null"
              ],
              "format": "date-time",
              "x-pattern": "yyyy-MM-dd HH:mm:ss",
              "description": "登记时间/年审时间"
            },
            "departTime": {
              "type": [
                "string",
                "null"
              ],
              "format": "date-time",
              "x-pattern": "yyyy-MM-dd HH:mm:ss",
              "description": "注销时间/年审有效期"
            },
            "formAnswers": {
              "type": "array",
              "items": {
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
                  "shId": {
                    "type": [
                      "integer",
                      "null"
                    ]
                  },
                  "pageId": {
                    "type": [
                      "string",
                      "null"
                    ],
                    "x-javaType": "java.lang.Long",
                    "x-jacksonRule": "CustomLongSerializer"
                  },
                  "formId": {
                    "type": [
                      "string",
                      "null"
                    ],
                    "x-javaType": "java.lang.Long",
                    "x-jacksonRule": "CustomLongSerializer",
                    "description": "配置关联主体的id，可能为活动、新闻、培训"
                  },
                  "refForm": {
                    "type": [
     
... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：WxPractitionerController 的「获取个人当前有效登记，用于离职/变更执业机构申请」GET 接口（/mina/practitioner/getCurrentEffectiveRegistrationForApply）。会员端 /mina/** 匿名准入并支持 Bearer 会话，受签名防重放与全局 IP+URI 频控约束，userId 由 @RequestUser 从会话上下文注入（缺失返回 426）。服务层先校验从业类型并读类型配置，再按「主体+类型」关联表定位从业记录、取最近登记组装登记详情与表单答案，最后读取该类型下处理中的申请回填 pendingApply；全程只读，无写库与 Feign，仅读取 Redis 字段选项计数缓存。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 绑定必填查询参数 shId、practitionerType，并通过 @RequestUser 从当前会话注入 userId（RequestUserResolver 解析）；空白串经非 String 解析器转 null。 | shId, practitionerType, userId | 参数与用户上下文就绪进入服务层；缺参返回 443、类型错误 445、用户上下文缺失 426。 | `xhy-api/src/main/java/com/shy/wx/controller/WxPractitionerController.java#L199-L204`, `xhy-common/src/main/java/com/shy/common/config/RequestUserResolver.java#L31-L70` |
| 2 | 无条件（前置校验通过后执行） | AssertUtils.error 校验类型 id 非空后，经 getTypeInfo 调 practitionerTypeConfigMapper.getTypeInfo 读取 xhy_actor_type、xhy_practitioner_type_config、zp_cert 组装 ActorTypeVo。 | xhy_actor_type, xhy_practitioner_type_config, zp_cert | 得到含 registrationActive 的类型配置；类型 id 为空或类型不存在均抛业务码 447。 | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerApplyServiceImpl.java#L342-L343`, `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L98` |
| 3 | 仅在 L344 if (!isRegistrationEnabled(typeInfo)) 成立时触发 | isRegistrationEnabled 仅认 registrationActive == TRUE，不满足时直接 return null，登记未启用的类型不返回详情。 | ActorTypeVo.registrationActive | 返回 HTTP 200、data 为 null，不再继续查关联表与登记。 | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerApplyServiceImpl.java#L344-L346`, `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerApplyServiceImpl.java#L781-L787` |
| 4 | 无条件（前置校验通过后执行） | 调用 actorTypeRefService.findActiveBySubjectAndType(userId, practitionerTypeId) 读 xhy_actor_type_ref，再以 practitionerMapper.selectByPrimaryKey(ref.getId()) 读 xhy_practitioner，软删从业记录视为不存在。 | xhy_actor_type_ref, xhy_practitioner | 得到未软删从业记录；关联行或从业记录为空时 getRegistrationDetailBySubjectIdAndType 返回 null。 | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L60-L70`, `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L388` |
| 5 | 无条件（前置校验通过后执行） | getLastRegistration 构造 ZPExample 调 registrationMapper.selectByExampleLimitOne，按 registration_time desc,id desc 读 xhy_practitioner_registration 取最近一条未软删登记。 | xhy_practitioner_registration | 得到最近登记或 null，决定后续走主体详情还是登记详情分支。 | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L367-L372` |
| 6 | 仅在 L408 if (lastRegistration == null) 成立时触发（待审答案回填另仅在 L135 if (includePendingAnswers && Objects.equals(practitionerType.getSubjectType(),2) && Objects.equals(practitioner.getAuditStatus(),0)) 成立时触发） | practitionerQueryService.practitionerDetail 组装主体详情：读 xhy_practitioner、xhy_actor_type_ref、xhy_global_form_config、xhy_form_field、xhy_form_answer，字段选项计数取 Redis 缓存。 | xhy_practitioner, xhy_global_form_config, xhy_form_answer | 返回含主体信息与表单答案的 PractitionerFormDto；无待审答案时 pendingFormAnswers=false。 | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L116-L149`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49` |
| 7 | 仅在 L408 if (lastRegistration == null) 为假（存在最近登记）时触发 | practitionerQueryService.getRegistrationDetail(regId) 先以 registrationMapper.selectByPrimaryKey 读 xhy_practitioner_registration，再读 xhy_form_answer、xhy_form_field、xhy_global_form_config 并回填单位展示字段。 | xhy_practitioner_registration, xhy_form_answer, xhy_form_field | 返回含登记信息与登记表单答案的详情；登记记录为空时抛 447「登记信息不存在！」。 | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L179-L194`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L41-L57` |
| 8 | 仅在 L348 if (detail == null) 或 L351 if (detail.getRegistration() == null \|\| !Boolean.TRUE.equals(detail.getRegistration().getStatus()) \|\| !Objects.equals(detail.getRegistration().getAuditStatus(), 1)) 成立时触发 | 详情为空、登记记录为空、登记 status 非 TRUE 或审核状态非 1 时提前 return null，不再读取处理中申请。 | PractitionerFormDto.registration | 返回 HTTP 200、data 为 null。 | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerApplyServiceImpl.java#L348-L354` |
| 9 | 仅在 L357 if (tenantId != null) 成立时触发 | tenantId 取 shId，为空则取 detail.getShId()；调 practitionerApplyMapper.getPendingApply(tenantId,userId,practitionerTypeId) 读 xhy_practitioner_apply，命中则 buildPendingApplyBo 回填 pendingApply。 | xhy_practitioner_apply, PendingPractitionerApplyBo | 详情携带处理中申请概要（applyId、applyType、applyStatus、practitionerTypeId、createTime）；无处理中申请则不设置。 | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerApplyServiceImpl.java#L355-L362` |
| 10 | 无条件（前置校验通过后执行） | controller 以 ResponseUtil.ok(detail) 包装服务层结果返回；全程只读，不写库、不调用 Feign、无事务边界。 | HTTP 200 JSON 响应 | 返回 HTTP 200、业务码 0 与 PractitionerFormDto JSON。 | `xhy-api/src/main/java/com/shy/wx/controller/WxPractitionerController.java#L203` |

### 5.2 副作用汇总

- **redis** `Constants.FIELD_OPTION_COUNT 字段选项计数缓存键`：表单字段回填字段选项计数时经 redisUtil.get(Constants.FIELD_OPTION_COUNT + 字段id + 冒号 + 答案id) 读取缓存，仅读不写。（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142-L144`）

### 5.3 边界条件与异常分支

- 缺少必填查询参数 shId 或 practitionerType → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException 经 GlobeExceptionHandler 与 ResponseUtil 统一包装）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- shId 或 practitionerType 参数类型转换失败 → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException 经全局异常处理器包装）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @RequestUser 无法注入 userId（会话上下文缺失） → 返回 HTTP 200、业务码 426（NoAuthorityException 经全局异常处理器包装）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- practitionerTypeId 为空（服务层再次断言） → 返回 HTTP 200、业务码 447，提示「从业类型不能为空！」（`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerApplyServiceImpl.java#L342`）
- 类型 id 在配置中查不到 ActorTypeVo → 返回 HTTP 200、业务码 447，提示「从业类型不存在！」（`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerApplyServiceImpl.java#L773`）
- 存在最近登记但按 regId 回查登记记录为空 → 返回 HTTP 200、业务码 447，提示「登记信息不存在！」（`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L184`）
- 关联行存在但对应的从业记录为空或已软删 → 返回 HTTP 200、业务码 447，提示「该从业人员不存在！」（走主体详情分支时的断言）（`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L120`）
- 类型配置存在但 registrationActive 非 TRUE（登记已停用） → 返回 HTTP 200、data 为 null（非报错，属正常空返回）（`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerApplyServiceImpl.java#L781-L787`）

### 5.4 静态不可判定 / 待核实项

- getPendingApply 的 XML SQL（XhyPractitionerApplyMapper.xml L46-56）如何界定「处理中」未在切片内展开。
- isRegistrationEnabled 依赖的 registrationActive 由组装查询计算，其软删判定细节未展开。
- practitionerDetail 内字段/选项与待审答案（L135 分支）的组装细节被切片截断。
- ActorTypeServiceImpl.getById 的租户下推查询（L94 分支）在本路径 shId 为空时未走到，实际影响不确定。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_practitioner_apply` | L357 if (tenantId != null) | `practitionerApplyMapper.getPendingApply(tenantId,userId,practitionerTypeId)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerApplyServiceImpl.java#L358` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerApplyMapper.xml#L46-56` |
| `read` (SELECT) | `xhy_practitioner` | 无条件 | `practitionerMapper.selectByPrimaryKey(ref.getId())` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L388` |
| `read` (SELECT) | `xhy_practitioner_registration` | 无条件 | `registrationMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L371` |
| `read` (SELECT) | `xhy_practitioner_registration` | 无条件 | `registrationMapper.selectByPrimaryKey(regId)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L183` |
| `read` (SELECT) | `xhy_actor_type` | 无条件 | `practitionerTypeConfigMapper.getTypeInfo(practitionerFormDto.getTypeId())` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L186` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102` |
| `read` (SELECT) | `xhy_practitioner_type_config` | 无条件 | `practitionerTypeConfigMapper.getTypeInfo(practitionerFormDto.getTypeId())` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L186` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102` |
| `read` (SELECT) | `zp_cert` | 无条件 | `practitionerTypeConfigMapper.getTypeInfo(practitionerFormDto.getTypeId())` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L186` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102` |
| `read` (SELECT) | `xhy_actor_type` | 无条件 | `configMapper.getTypeInfo(practitionerType)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L98` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102` |
| `read` (SELECT) | `xhy_practitioner_type_config` | 无条件 | `configMapper.getTypeInfo(practitionerType)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L98` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102` |
| `read` (SELECT) | `zp_cert` | 无条件 | `configMapper.getTypeInfo(practitionerType)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L98` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102` |
| `read` (SELECT) | `xhy_actor_type_ref` | 无条件 | `actorTypeRefMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L69` |
| `read` (SELECT) | `xhy_practitioner` | L408 if (lastRegistration == null) | `practitionerMapper.selectByPrimaryKey(practitionerId)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L119` |
| `read` (SELECT) | `xhy_actor_type` | L408 if (lastRegistration == null) | `practitionerTypeConfigMapper.getTypeInfo(typeId)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L124` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102` |
| `read` (SELECT) | `xhy_practitioner_type_config` | L408 if (lastRegistration == null) | `practitionerTypeConfigMapper.getTypeInfo(typeId)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L124` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102` |
| `read` (SELECT) | `zp_cert` | L408 if (lastRegistration == null) | `practitionerTypeConfigMapper.getTypeInfo(typeId)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L124` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102` |
| `read` (SELECT) | `xhy_form_answer` | 无条件 | `answerMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L51` |
| `read` (SELECT) | `xhy_global_form_config` | L408 if (lastRegistration == null) | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L106` |
| `read` (SELECT) | `xhy_actor_type_ref` | L408 if (lastRegistration == null) | `actorTypeRefMapper.selectByPrimaryKey(refId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L42` |
| `read` (SELECT) | `xhy_form_field` | L408 if (lastRegistration == null) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |
| `read` (SELECT) | `xhy_form_answer` | L135 if (includePendingAnswers && Objects.equals(practitionerType.getSubjectType(),2) && Objects.equals(pract...) | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L69` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(practitionerTypeId == null,"从业类型不能为空！")` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerApplyServiceImpl.java#L342` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(practitionerTypeId == null,"从业类型不能为空！")` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerApplyServiceImpl.java#L771` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(typeInfo == null,"从业类型不存在！")` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerApplyServiceImpl.java#L773` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(registration == null,"登记信息不存在！")` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L184` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L408 if (lastRegistration == null) | `AssertUtils.error(practitioner == null,"该从业人员不存在！")` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L120` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L408 if (lastRegistration == null) | `AssertUtils.error(practitionerType == null,"从业类型不存在！")` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L125` |

- **事件 / Redis / MQ 交互**：`get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/33 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxPractitionerController#getCurrentEffectiveRegistrationForApply(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-api/src/main/java/com/shy/wx/controller/WxPractitionerController.java#L199-L204`
- `[L1 service]` `com.shy.db.service.impl.PractitionerApplyServiceImpl#getCurrentEffectiveRegistrationForApply(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerApplyServiceImpl.java#L340-L364`
- `[L2 service]` `com.shy.db.service.impl.PractitionerApplyServiceImpl#getTypeInfo(java.lang.Long)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerApplyServiceImpl.java#L770-L775`
- `[L2 service]` `com.shy.db.service.impl.PractitionerApplyServiceImpl#isRegistrationEnabled(com.shy.db.vo.ActorTypeVo)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerApplyServiceImpl.java#L781-L787`
- `[L2 service]` `com.shy.db.service.impl.PractitionerRegistrationServiceImpl#getRegistrationDetailBySubjectIdAndType(java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L399-L412`
- `[L2 service]` `com.shy.db.service.impl.PractitionerApplyServiceImpl#buildPendingApplyBo(com.shy.db.entity.XhyPractitionerApply)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerApplyServiceImpl.java#L327-L338`（条件：`L359 if (pending != null)`）
- `[L3 service]` `com.shy.db.service.impl.PractitionerTypeServiceImpl#getTypeInfo(java.lang.Long)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L84-L87`
- `[L3 service]` `com.shy.db.service.impl.PractitionerRegistrationServiceImpl#getPractitionerInfoBySubjectIdAndPractitionerType(java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L374-L391`
- `[L3 service]` `com.shy.db.service.impl.PractitionerRegistrationServiceImpl#getLastRegistration(java.lang.Long)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L367-L372`
- `[L3 service]` `com.shy.db.service.impl.PractitionerQueryServiceImpl#practitionerDetail(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L111-L114`（条件：`L408 if (lastRegistration == null)`）
- `[L3 service]` `com.shy.db.service.impl.PractitionerQueryServiceImpl#getRegistrationDetail(java.lang.Long)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L179-L194`
- `[L4 service]` `com.shy.db.service.impl.PractitionerTypeServiceImpl#getTypeInfo(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L89-L99`
- `[L4 service]` `com.shy.db.service.impl.ActorTypeRefServiceImpl#findActiveBySubjectAndType(java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L60-L70`
- `[L4 service]` `com.shy.db.service.impl.PractitionerQueryServiceImpl#practitionerDetail(java.lang.Integer,java.lang.Long,boolean)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L116-L149`（条件：`L408 if (lastRegistration == null)`）
- `[L4 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getAnsByRecordIdLimitOne(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L41-L57`
- `[L4 service]` `com.shy.db.service.impl.PractitionerQueryServiceImpl#fillRegistrationDisplayFields(com.shy.common.dto.bizForm.PractitionerRegistrationFormDto,com.shy.db.vo.ActorTypeVo)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L196-L200`
- `[L5 service]` `com.shy.db.service.impl.PractitionerQueryServiceImpl#refOf(com.shy.db.entity.XhyPractitioner)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L224-L227`（条件：`L408 if (lastRegistration == null)`）
- `[L5 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39`（条件：`L408 if (lastRegistration == null)`）
- `[L5 service]` `com.shy.db.service.impl.PractitionerQueryServiceImpl#getPractitionerFormAnswers(com.shy.db.entity.XhyGlobalFormConfig,com.shy.db.vo.ActorTypeVo,com.shy.db.entity.XhyActorTypeRef)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L151-L164`（条件：`L408 if (lastRegistration == null)`）
- `[L5 service]` `com.shy.db.service.impl.PractitionerQueryServiceImpl#loadPendingPractitionerAnswers(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L166-L170`（条件：`L135 if (includePendingAnswers && Objects.equals(practitionerType.getSubjectType(),2) && Objects.equals(pract...)`）
- `[L5 component]` `com.shy.db.service.support.FormFieldReadSupport#getFormAllFields(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L30-L39`
- `[L5 service]` `com.shy.db.service.impl.CompanyServiceImpl#findById(java.lang.Long,boolean)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L28-L31`
- `[L5 service]` `com.shy.db.service.impl.PractitionerQueryServiceImpl#getRegistrationTypeName(com.shy.db.vo.ActorTypeVo,java.lang.Integer)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L202-L216`
- `[L6 service]` `com.shy.db.service.impl.PractitionerQueryServiceImpl#getActorTypeRef(java.lang.Long)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L218-L222`（条件：`L408 if (lastRegistration == null)`）
