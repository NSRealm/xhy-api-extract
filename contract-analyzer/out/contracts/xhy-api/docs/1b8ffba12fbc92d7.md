# `GET /mina/practitioner/searchCompanyPractitioner` — 从业机构查询

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `1b8ffba12fbc92d7` |
| 声明路径模板 | `/${minaCp.name}/practitioner/searchCompanyPractitioner` |
| 解析后路径 | `/mina/practitioner/searchCompanyPractitioner` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxPractitionerController#searchCompanyPractitioner(java.lang.String,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxPractitionerController.java#L294-L299` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：31） |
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
| `query` | `companyName` | `java.lang.String` | 是 | - |  |
| `query` | `shId` | `java.lang.Integer` | 是 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（4 处） |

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
      "type": "array",
      "items": {
        "type": "object",
        "properties": {
          "mcId": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer"
          },
          "certId": {
            "type": [
              "integer",
              "null"
            ]
          },
          "userId": {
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
          "type": {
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
          "createTime": {
            "type": [
              "string",
              "null"
            ],
            "format": "date-time",
            "x-pattern": "yyyy-MM-dd HH:mm:ss",
            "description": "从业机构记录创建时间（证书回填类型名时按此倒序，最新在前）"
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
                      "x-jacksonRule": "CustomLongSeria
... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：会员端从业机构查询接口，GET /mina/practitioner/searchCompanyPractitioner，WxPractitionerController 接收单位名称 companyName 与协会 shId。经 mina 匿名准入、Bearer/内网免登、请求签名与全局 IP+URI 频控等横切后，按单位名查单位、按关联行取已审核从业记录并逐条组装表单答案与展示字段。全流程只读，无写库与 Feign 调用，仅条件性读取 Redis 字段选项计数。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | WxPractitionerController 接收 companyName、shId，转 practitionerService.searchCompanyPractitioner(shId, companyName)。 | WxPractitionerController#searchCompanyPractitioner | 进入从业服务，最终由 ResponseUtil.ok 包装返回 List<PractitionerInfo>。 | `xhy-api/src/main/java/com/shy/wx/controller/WxPractitionerController.java#L294-L299` |
| 2 | 无条件（前置校验通过后执行） | companyService.getExistByCompanyName(shId, companyName) 按单位名查单位，company 为 null 时 AssertUtils.error 抛 447「暂无单位信息！」。 | companyService.getExistByCompanyName | 得到单位 company；不存在则 HTTP 200、业务码 447。 | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L157-L158`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L73-L76` |
| 3 | 无条件（前置校验通过后执行） | actorTypeRefService.listActiveBySubject(shId, company.getId()) 以 actorTypeRefMapper.selectByExample(example) 读 xhy_actor_type_ref（shId+subjectId+deleted=0）。 | xhy_actor_type_ref | 得到单位下有效关联行 refIds；为空则短路返回空列表。 | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L944-L948`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L84-L94` |
| 4 | 无条件（前置校验通过后执行） | 按 refIds 执行 practitionerMapper.selectByExample(example) 读 xhy_practitioner（id in refIds、shId、deleted=0、auditStatus=1），结果为空抛 447「暂无执业机构信息！」。 | xhy_practitioner | 得到已审核从业记录 practitioners；为空则 HTTP 200、业务码 447。 | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L949-L956`, `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L161-L162` |
| 5 | 无条件（前置校验通过后执行） | practitionerTypeService.getTypeList(shId, 2) 经 configMapper.getTypeList 连表读 xhy_actor_type、xhy_practitioner_type_config、zp_cert；formService.getGlobalFormConfig(shId) 读 xhy_global_form_config。 | xhy_actor_type, xhy_practitioner_type_config, zp_cert | 得到类型 Map 与 global form 配置 formConfig；xhy_global_form_config 经 formConfigMapper.selectByPrimaryKey 读取。 | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L67-L74`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39` |
| 6 | 无条件（前置校验通过后执行） | practitionerQueryService.getActorTypeRefMap(从业记录 id 列表) 经 ActorTypeRefServiceImpl#mapByIds 调 actorTypeRefMapper.selectByIds 分批读 xhy_actor_type_ref，构建 id→关联行 Map。 | xhy_actor_type_ref | 得到 refMap，供后续按类型存在性过滤与取 typeId。 | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L229-L233`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L45-L58` |
| 7 | 无条件（前置校验通过后执行） | 逐条 practitionerDetail(shId, id, false)：practitionerMapper.selectByPrimaryKey 读 xhy_practitioner，取 xhy_actor_type_ref 关联行，getTypeInfo 读 xhy_actor_type/xhy_practitioner_type_config/zp_cert。 | xhy_practitioner, xhy_actor_type_ref, xhy_actor_type | 缺失时抛 447「该从业人员不存在！」或「从业类型不存在！」；否则得到 formAnswers。 | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L119-L125`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L42` |
| 8 | 无条件（前置校验通过后执行） | getPractitionerFormAnswers 内 formQueryService.getAnsByRecordIdLimitOne 以 answerMapper.selectByExampleLimitOne 读 xhy_form_answer，getFields 以 fieldMapper.selectByExample 读 xhy_form_field。 | xhy_form_answer, xhy_form_field | 得到引用字段答案与表单全部字段，组装 FormFieldBo 列表。 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L51`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| 9 | 仅在 L135 if (includePendingAnswers && Objects.equals(practitionerType.getSubjectType(),2) && Objects.equals(pract...) 成立时触发 | loadPendingPractitionerAnswers 内 answerMapper.selectByExample(example) 读 xhy_form_answer 待审答案并覆盖 formAnswers；本接口固定传 includePendingAnswers=false，不会进入。 | xhy_form_answer | 分支不触发，pendingFormAnswers 保持 false；触发且有数据时以待审答案替换。 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L69`, `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L135-L142` |
| 10 | 无条件（前置校验通过后执行） | dynamicFieldShowService.getShowFieldIds(shId, type.getFormId(), 1) 以 dynamicFieldShowMapper.selectByExample(example) 读 xhy_dynamic_field_show，按展示字段过滤后组装 PractitionerInfo。 | xhy_dynamic_field_show | 返回 practitionerInfos 列表，ResponseUtil.ok 包装（HTTP 200、业务码 0）。 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L74`, `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L177-L188` |

### 5.2 副作用汇总

- **redis** `Redis FIELD_OPTION_COUNT 字段选项计数键`：FormFieldReadSupport.fillOptionCounter 对启用计数的字段选项执行 RedisUtil.get 读取计数，只读不写回。（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`）

### 5.3 边界条件与异常分支

- 缺少必填参数 companyName 或 shId → HTTP 200、业务码 443（MissingServletRequestParameterException）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- companyName/shId 参数类型转换失败 → HTTP 200、业务码 445（MethodArgumentTypeMismatchException）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- 按 unit 名称未查到单位（company == null） → HTTP 200、业务码 447「暂无单位信息！」（`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L158`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）
- 单位下无已审核从业记录（practitioners 为空） → HTTP 200、业务码 447「暂无执业机构信息！」（`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L162`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）
- 从业记录按 id 查不到（practitioner == null） → HTTP 200、业务码 447「该从业人员不存在！」（`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L120`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`）
- 关联类型取不到配置（practitionerType == null） → HTTP 200、业务码 447「从业类型不存在！」（`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L125`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`）

### 5.4 静态不可判定 / 待核实项

- CompanyQueryService.getExistByCompanyName 的实现与是否带 deleted/状态过滤在截断切片外，无法确认。
- mapByIds 内部 actorTypeRefMapper.selectByIds 的 SQL 未在 dbOps 展开，分批读取细节据切片推断。
- 结果未分页；仅返回关联行与类型均存在、且答案字段命中的从业记录。
- 字段选项计数 Redis 键值缺失时的回退口径未在切片中展开。
- 类型列表仅登记中类型的 SQL 条件（dynamicTags=if）细节未完全展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_practitioner` | 无条件 | `practitionerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L956` |
| `read` (SELECT) | `xhy_practitioner` | 无条件 | `practitionerMapper.selectByPrimaryKey(practitionerId)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L119` |
| `read` (SELECT) | `xhy_actor_type` | 无条件 | `practitionerTypeConfigMapper.getTypeInfo(typeId)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L124` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102` |
| `read` (SELECT) | `xhy_practitioner_type_config` | 无条件 | `practitionerTypeConfigMapper.getTypeInfo(typeId)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L124` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102` |
| `read` (SELECT) | `zp_cert` | 无条件 | `practitionerTypeConfigMapper.getTypeInfo(typeId)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L124` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102` |
| `read` (SELECT) | `xhy_actor_type_ref` | 无条件 | `actorTypeRefMapper.selectByExample(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L93` |
| `read` (SELECT) | `xhy_global_form_config` | 无条件 | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_actor_type` | 无条件 | `configMapper.getTypeList(shId,subjectType,manageBranchId,Boolean.TRUE.equals(onlyRegistration))` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L73` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L35-67` |
| `read` (SELECT) | `xhy_practitioner_type_config` | 无条件 | `configMapper.getTypeList(shId,subjectType,manageBranchId,Boolean.TRUE.equals(onlyRegistration))` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L73` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L35-67` |
| `read` (SELECT) | `zp_cert` | 无条件 | `configMapper.getTypeList(shId,subjectType,manageBranchId,Boolean.TRUE.equals(onlyRegistration))` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L73` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L35-67` |
| `read` (SELECT) | `xhy_form_answer` | 无条件 | `answerMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L51` |
| `read` (SELECT) | `xhy_dynamic_field_show` | 无条件 | `dynamicFieldShowMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L74` |
| `read` (SELECT) | `xhy_actor_type_ref` | 无条件 | `actorTypeRefMapper.selectByPrimaryKey(refId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L42` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |
| `read` (SELECT) | `xhy_form_answer` | L135 if (includePendingAnswers && Objects.equals(practitionerType.getSubjectType(),2) && Objects.equals(pract...) | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L69` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(company == null,"暂无单位信息！")` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L158` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(CollUtil.isEmpty(practitioners),"暂无执业机构信息！")` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L162` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(practitioner == null,"该从业人员不存在！")` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L120` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(practitionerType == null,"从业类型不存在！")` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L125` |

- **事件 / Redis / MQ 交互**：`get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/31 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxPractitionerController#searchCompanyPractitioner(java.lang.String,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/wx/controller/WxPractitionerController.java#L294-L299`
- `[L1 service]` `com.shy.db.service.impl.PractitionerServiceImpl#searchCompanyPractitioner(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerServiceImpl.java#L175-L178`
- `[L2 service]` `com.shy.db.service.impl.PractitionerFormServiceImpl#searchCompanyPractitioner(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L155-L189`
- `[L3 service]` `com.shy.db.service.impl.CompanyServiceImpl#getExistByCompanyName(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L73-L76`
- `[L3 service]` `com.shy.db.service.impl.PractitionerFormServiceImpl#getPractitionerInfos(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L942-L957`
- `[L3 service]` `com.shy.db.service.impl.PractitionerTypeServiceImpl#getTypeList(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L56-L59`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584`
- `[L3 service]` `com.shy.db.service.impl.PractitionerQueryServiceImpl#getActorTypeRefMap(java.util.Collection)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L229-L233`
- `[L3 service]` `com.shy.db.service.impl.PractitionerQueryServiceImpl#practitionerDetail(java.lang.Integer,java.lang.Long,boolean)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L116-L149`
- `[L3 service]` `com.shy.db.service.impl.DynamicFieldShowServiceImpl#getShowFieldIds(java.lang.Integer,java.lang.Long,int)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L470-L474`
- `[L4 service]` `com.shy.db.service.CompanyQueryService#getExistByCompanyName(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/CompanyQueryService.java#L32-L32`
- `[L4 service]` `com.shy.db.service.impl.ActorTypeRefServiceImpl#listActiveBySubject(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L84-L94`
- `[L4 service]` `com.shy.db.service.impl.PractitionerTypeServiceImpl#getTypeList(java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L61-L65`
- `[L4 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39`
- `[L4 service]` `com.shy.db.service.impl.ActorTypeRefServiceImpl#mapByIds(java.util.Collection)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L45-L58`
- `[L4 service]` `com.shy.db.service.impl.PractitionerQueryServiceImpl#refOf(com.shy.db.entity.XhyPractitioner)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L224-L227`
- `[L4 service]` `com.shy.db.service.impl.PractitionerQueryServiceImpl#getPractitionerFormAnswers(com.shy.db.entity.XhyGlobalFormConfig,com.shy.db.vo.ActorTypeVo,com.shy.db.entity.XhyActorTypeRef)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L151-L164`
- `[L4 service]` `com.shy.db.service.impl.PractitionerQueryServiceImpl#loadPendingPractitionerAnswers(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L166-L170`（条件：`L135 if (includePendingAnswers && Objects.equals(practitionerType.getSubjectType(),2) && Objects.equals(pract...)`）
- `[L4 service]` `com.shy.db.service.impl.DynamicFieldShowServiceImpl#getByFormIdAndLocation(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L62-L65`
- `[L5 service]` `com.shy.db.service.impl.PractitionerTypeServiceImpl#getTypeList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Boolean)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L67-L74`
- `[L5 service]` `com.shy.db.service.impl.PractitionerQueryServiceImpl#getActorTypeRef(java.lang.Long)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L218-L222`
- `[L5 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getAnsByRecordIdLimitOne(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L41-L57`
- `[L5 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L75-L79`
- `[L5 service]` `com.shy.db.service.impl.PractitionerQueryServiceImpl#loadPendingPractitionerAnswerRecords(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L172-L177`（条件：`L135 if (includePendingAnswers && Objects.equals(practitionerType.getSubjectType(),2) && Objects.equals(pract...)`）
