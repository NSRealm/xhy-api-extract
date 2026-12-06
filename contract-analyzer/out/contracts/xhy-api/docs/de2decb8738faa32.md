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
| 行为复杂度 | `COMPLEX`（调用闭包方法数：35） |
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
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（9 处） |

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

*(当前为静态确定性行为骨架；可通过 `prepare_llm_slices.py` + `wf_narrate_behaviors.py` 补充自然语言条件行为说明)*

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
| `read` (SELECT) | `xhy_actor_type` | L94 if (shId != null) | `actorTypeMapper.selectByPrimaryKeyWithTenant(typeId,shId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeServiceImpl.java#L87` |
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
| `cn.hutool.core.exceptions.ValidateException` | `447` | L94 if (shId != null) | `AssertUtils.error(typeId == null,"类型 id 不能为空！")` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L315` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L94 if (shId != null) | `AssertUtils.error(shId == null,"协会 id 不能为空！")` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L316` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L94 if (shId != null) | `AssertUtils.error(dbType == null,"类型不存在！")` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L319` |

- **事件 / Redis / MQ 交互**：`get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/35 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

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
- `[L5 service]` `com.shy.db.service.impl.PractitionerTypeServiceImpl#loadActorType(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L310-L321`（条件：`L94 if (shId != null)`）
- `[L5 service]` `com.shy.db.service.impl.PractitionerQueryServiceImpl#refOf(com.shy.db.entity.XhyPractitioner)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L224-L227`（条件：`L408 if (lastRegistration == null)`）
- `[L5 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39`（条件：`L408 if (lastRegistration == null)`）
- `[L5 service]` `com.shy.db.service.impl.PractitionerQueryServiceImpl#getPractitionerFormAnswers(com.shy.db.entity.XhyGlobalFormConfig,com.shy.db.vo.ActorTypeVo,com.shy.db.entity.XhyActorTypeRef)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L151-L164`（条件：`L408 if (lastRegistration == null)`）
- `[L5 service]` `com.shy.db.service.impl.PractitionerQueryServiceImpl#loadPendingPractitionerAnswers(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L166-L170`（条件：`L135 if (includePendingAnswers && Objects.equals(practitionerType.getSubjectType(),2) && Objects.equals(pract...)`）
- `[L5 component]` `com.shy.db.service.support.FormFieldReadSupport#getFormAllFields(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L30-L39`
- `[L5 service]` `com.shy.db.service.impl.CompanyServiceImpl#findById(java.lang.Long,boolean)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L28-L31`
- `[L5 service]` `com.shy.db.service.impl.PractitionerQueryServiceImpl#getRegistrationTypeName(com.shy.db.vo.ActorTypeVo,java.lang.Integer)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L202-L216`
