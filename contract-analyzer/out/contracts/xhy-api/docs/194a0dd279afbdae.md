# `GET /mina/practitioner/getRegistrationByCompanyId` — 从业机构注册详情

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `194a0dd279afbdae` |
| 声明路径模板 | `/${minaCp.name}/practitioner/getRegistrationByCompanyId` |
| 解析后路径 | `/mina/practitioner/getRegistrationByCompanyId` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxPractitionerController#getRegistrationByCompanyId(java.lang.Long,java.lang.Long,java.lang.Integer,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxPractitionerController.java#L329-L336` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：36） |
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
| `query` | `companyId` | `java.lang.Long` | 是 | - |  |
| `query` | `practitionerType` | `java.lang.Long` | 是 | - |  |
| `query` | `shId` | `java.lang.Integer` | 是 | - |  |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：会员端 GET /mina/practitioner/getRegistrationByCompanyId，查询从业机构注册详情。/mina/** 匿名准入叠加签名校验与全局 IP+URI 频控；controller 先 assertCompanyAdmin 校验当前用户为该单位管理员（shId 与 companyId 均需匹配），否则抛 447。通过后按主体+类型反查从业记录与最近登记，组装 PractitionerFormDto（主体详情、登记表单答案、单位与登记类型展示字段），只读 xhy_user/xhy_member_user/xhy_member/xhy_actor_type_ref/xhy_practitioner/xhy_practitioner_registration 等表并读 Redis 选项计数缓存，无写库、无跨服务调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（进入接口后即执行） | 接收 GET 请求，绑定必填 query 参数 companyId、practitionerType、shId，并通过 @RequestUser 注入当前登录用户 userId。 | companyId, practitionerType, shId | 参数绑定成功后进入鉴权；缺失或类型错误由全局异常处理映射为 443/445。 | `xhy-api/src/main/java/com/shy/wx/controller/WxPractitionerController.java#L331-L332` |
| 2 | 无条件（前置校验通过后执行） | assertCompanyAdmin 调 checkIsCompanyAdmin(userId)：userMapper.selectByPrimaryKey(userId) 读 xhy_user、memberUserMapper.getMemberInfoByUserId(userId) 读 xhy_member_user/xhy_member，判定是否单位管理员。 | xhy_user, xhy_member_user, xhy_member | 得到单位对象；为空或 shId/companyId 不匹配时抛 ValidateException（无权限操作该单位）。 | `xhy-api/src/main/java/com/shy/wx/controller/WxPractitionerController.java#L322-L325`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L397-L416` |
| 3 | 无条件（前置校验通过后执行） | getRegistrationDetailBySubjectIdAndType(companyId,practitionerType)：findActiveBySubjectAndType 经 actorTypeRefMapper.selectByExampleLimitOne(example) 查 xhy_actor_type_ref，再 practitionerMapper.selectByPrimaryKey(ref.getId()) 取 xhy_practitioner。 | xhy_actor_type_ref, xhy_practitioner | 关联行缺失或从业记录已软删时返回 null，接口最终返回 ok(null)；否则进入登记查询。 | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L384-L390`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L65-L69` |
| 4 | 无条件（前置校验通过后执行） | getLastRegistration(practitioner.getId()) 调 registrationMapper.selectByExampleLimitOne(example)，按 practitionerId、deleted=0、registration_time desc,id desc 取 xhy_practitioner_registration 最近一条。 | xhy_practitioner_registration | 返回最近登记记录或 null，决定后续走登记详情还是主体详情分支。 | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L367-L371` |
| 5 | 仅在 L408 if (lastRegistration == null) 成立时触发 | practitionerDetail 组装主体详情：practitionerMapper.selectByPrimaryKey、refOf、getTypeInfo、getGlobalFormConfig 及表单字段/答案查询，并读选项计数缓存。 | xhy_practitioner, xhy_actor_type_ref, xhy_global_form_config | 返回仅含主体详情的 PractitionerFormDto（含类型、证书、表单答案与待审标记）。 | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L408-L409`, `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L119-L133` |
| 6 | 仅在 L135 if (includePendingAnswers && Objects.equals(practitionerType.getSubjectType(),2) && Objects.equals(pract...) 成立时触发 | loadPendingPractitionerAnswers 经 answerMapper.selectByExample(example) 读 xhy_form_answer 待审答案，覆盖 formAnswers 并置 pendingFormAnswers=true。 | xhy_form_answer | 表单答案替换为处理中申请答案，响应标记 pendingFormAnswers=true。 | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L135-L143`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L48-L51` |
| 7 | 仅当 L408 if (lastRegistration == null) 不成立（存在最近登记）时触发 | getRegistrationDetail(lastRegistration.getId())：registrationMapper.selectByPrimaryKey(regId) 读 xhy_practitioner_registration，缺失抛登记信息不存在；补单位名与登记类型名并挂表单答案。 | xhy_practitioner_registration, xhy_global_form_config, xhy_form_answer | 返回带 registration 详情与表单答案的 PractitionerFormDto；登记记录缺失时抛 ValidateException。 | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L183-L192`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L44-L55` |
| 8 | 无条件（流程完成后执行） | controller 用 ResponseUtil.ok(practitionerInfo) 包装查询结果返回。 | ResponseUtil | HTTP 200、业务码 0，data 为 PractitionerFormDto 或 null。 | `xhy-api/src/main/java/com/shy/wx/controller/WxPractitionerController.java#L334-L335`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **redis** `Redis 选项计数缓存（Constants.FIELD_OPTION_COUNT）`：表单字段装配时 FormFieldReadSupport 对启用计数且有选项的字段按字段/选项 ID 读取选项计数缓存；本接口无写库、无跨服务调用。（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142-L144`）

### 5.3 边界条件与异常分支

- 缺少必填 query 参数 companyId/practitionerType/shId → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException 经 GlobeExceptionHandler 映射）。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- query 参数类型转换失败（如 companyId 非数字） → 返回 HTTP 200、业务码 445。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- 当前用户不是单位管理员，或单位 shId/companyId 与入参不匹配 → 返回 HTTP 200、业务码 447，提示无权限操作该单位。（`xhy-api/src/main/java/com/shy/wx/controller/WxPractitionerController.java#L323-L325`）
- 主体+类型查不到关联行，或从业记录已软删 → 返回 HTTP 200、业务码 0，data 为 null（不抛错）。（`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L384-L390`, `xhy-api/src/main/java/com/shy/wx/controller/WxPractitionerController.java#L334-L335`）
- 有最近登记 id 但登记记录查不到（registrationMapper.selectByPrimaryKey 返回空） → 返回 HTTP 200、业务码 447，提示登记信息不存在。（`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L183-L184`）
- 无登记记录分支中从业记录或从业类型数据缺失 → 返回 HTTP 200、业务码 447，分别提示该从业人员不存在/从业类型不存在。（`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L119-L125`）
- 会员端身份上下文注入缺失（@RequestUser 解析失败等） → 返回 HTTP 200、业务码 426（NoAuthorityException 经 GlobeExceptionHandler 映射）。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）

### 5.4 静态不可判定 / 待核实项

- selectByExampleLimitOne 等动态 SQL 的 where/order 细节按源码切片推断，未展开完整 Mapper XML。
- getPractitionerFormAnswers、loadPendingPractitionerAnswers 等被截断方法的内部实现未在切片中展开。
- getRegistrationTypeName 内部登记类型展示名映射未展开，取值口径不确定。
- Redis 选项计数缓存不可用时的降级逻辑未在静态事实中体现。
- checkIsCompanyAdmin 中 companyQueryService.findById/getAdminExist 的底层实现未在切片中展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `xhy_practitioner` | 无条件 | `practitionerMapper.selectByPrimaryKey(ref.getId())` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L388` |
| `read` (SELECT) | `xhy_practitioner_registration` | 无条件 | `registrationMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L371` |
| `read` (SELECT) | `xhy_practitioner_registration` | 无条件 | `registrationMapper.selectByPrimaryKey(regId)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L183` |
| `read` (SELECT) | `xhy_actor_type` | 无条件 | `practitionerTypeConfigMapper.getTypeInfo(practitionerFormDto.getTypeId())` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L186` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102` |
| `read` (SELECT) | `xhy_practitioner_type_config` | 无条件 | `practitionerTypeConfigMapper.getTypeInfo(practitionerFormDto.getTypeId())` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L186` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102` |
| `read` (SELECT) | `zp_cert` | 无条件 | `practitionerTypeConfigMapper.getTypeInfo(practitionerFormDto.getTypeId())` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L186` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102` |
| `read` (SELECT) | `xhy_member_user` | 无条件 | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_actor_type_ref` | 无条件 | `actorTypeRefMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L69` |
| `read` (SELECT) | `xhy_practitioner` | L408 if (lastRegistration == null) | `practitionerMapper.selectByPrimaryKey(practitionerId)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L119` |
| `read` (SELECT) | `xhy_actor_type` | L408 if (lastRegistration == null) | `practitionerTypeConfigMapper.getTypeInfo(typeId)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L124` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102` |
| `read` (SELECT) | `xhy_practitioner_type_config` | L408 if (lastRegistration == null) | `practitionerTypeConfigMapper.getTypeInfo(typeId)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L124` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102` |
| `read` (SELECT) | `zp_cert` | L408 if (lastRegistration == null) | `practitionerTypeConfigMapper.getTypeInfo(typeId)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L124` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102` |
| `read` (SELECT) | `xhy_form_answer` | 无条件 | `answerMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L51` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131` |
| `read` (SELECT) | `xhy_global_form_config` | L408 if (lastRegistration == null) | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L106` |
| `read` (SELECT) | `xhy_actor_type_ref` | L408 if (lastRegistration == null) | `actorTypeRefMapper.selectByPrimaryKey(refId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L42` |
| `read` (SELECT) | `xhy_form_field` | L408 if (lastRegistration == null) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |
| `read` (SELECT) | `xhy_form_answer` | L135 if (includePendingAnswers && Objects.equals(practitionerType.getSubjectType(),2) && Objects.equals(pract...) | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L69` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L323 if (adminCompany == null \|\| !Objects.equals(adminCompany.getShId(),shId) \|\| !Objects.equals(adminCompany...) | `new ValidateException("无权限操作该单位")` | `xhy-api/src/main/java/com/shy/wx/controller/WxPractitionerController.java#L325` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(registration == null,"登记信息不存在！")` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L184` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L408 if (lastRegistration == null) | `AssertUtils.error(practitioner == null,"该从业人员不存在！")` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L120` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L408 if (lastRegistration == null) | `AssertUtils.error(practitionerType == null,"从业类型不存在！")` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L125` |

- **事件 / Redis / MQ 交互**：`get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/36 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxPractitionerController#getRegistrationByCompanyId(java.lang.Long,java.lang.Long,java.lang.Integer,java.lang.Long)` → `xhy-api/src/main/java/com/shy/wx/controller/WxPractitionerController.java#L329-L336`
- `[L1 controller]` `com.shy.wx.controller.WxPractitionerController#assertCompanyAdmin(java.lang.Long,java.lang.Integer,java.lang.Long)` → `xhy-api/src/main/java/com/shy/wx/controller/WxPractitionerController.java#L321-L327`
- `[L1 service]` `com.shy.db.service.impl.PractitionerServiceImpl#getRegistrationDetailBySubjectIdAndType(java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerServiceImpl.java#L210-L213`
- `[L2 service]` `com.shy.db.service.impl.MemberUserServiceImpl#checkIsCompanyAdmin(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L392-L417`
- `[L2 service]` `com.shy.db.service.impl.PractitionerRegistrationServiceImpl#getRegistrationDetailBySubjectIdAndType(java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L399-L412`
- `[L3 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47`
- `[L3 service]` `com.shy.db.service.impl.MemberUserServiceImpl#getMemberInfoByUserId(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1007-L1011`
- `[L3 service]` `com.shy.db.service.CompanyQueryService#findById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/CompanyQueryService.java#L17-L17`（条件：`L407 if (!companyIds.isEmpty())`）
- `[L3 service]` `com.shy.db.service.CompanyQueryService#getAdminExist(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/CompanyQueryService.java#L42-L42`（条件：`L413 if (user.getShId() != null)`）
- `[L3 service]` `com.shy.db.service.impl.PractitionerRegistrationServiceImpl#getPractitionerInfoBySubjectIdAndPractitionerType(java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L374-L391`
- `[L3 service]` `com.shy.db.service.impl.PractitionerRegistrationServiceImpl#getLastRegistration(java.lang.Long)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L367-L372`
- `[L3 service]` `com.shy.db.service.impl.PractitionerQueryServiceImpl#practitionerDetail(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L111-L114`（条件：`L408 if (lastRegistration == null)`）
- `[L3 service]` `com.shy.db.service.impl.PractitionerQueryServiceImpl#getRegistrationDetail(java.lang.Long)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L179-L194`
- `[L4 service]` `com.shy.db.service.impl.MemberUserQueryServiceImpl#getMemberInfoByUserId(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L125-L132`
- `[L4 service]` `com.shy.db.service.impl.ActorTypeRefServiceImpl#findActiveBySubjectAndType(java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L60-L70`
- `[L4 service]` `com.shy.db.service.impl.PractitionerQueryServiceImpl#practitionerDetail(java.lang.Integer,java.lang.Long,boolean)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L116-L149`（条件：`L408 if (lastRegistration == null)`）
- `[L4 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getAnsByRecordIdLimitOne(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L41-L57`
- `[L4 service]` `com.shy.db.service.impl.PractitionerQueryServiceImpl#fillRegistrationDisplayFields(com.shy.common.dto.bizForm.PractitionerRegistrationFormDto,com.shy.db.vo.ActorTypeVo)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L196-L200`
- `[L5 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getByUserId(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L127-L132`
- `[L5 service]` `com.shy.db.service.impl.PractitionerQueryServiceImpl#refOf(com.shy.db.entity.XhyPractitioner)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L224-L227`（条件：`L408 if (lastRegistration == null)`）
- `[L5 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39`（条件：`L408 if (lastRegistration == null)`）
- `[L5 service]` `com.shy.db.service.impl.PractitionerQueryServiceImpl#getPractitionerFormAnswers(com.shy.db.entity.XhyGlobalFormConfig,com.shy.db.vo.ActorTypeVo,com.shy.db.entity.XhyActorTypeRef)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L151-L164`（条件：`L408 if (lastRegistration == null)`）
- `[L5 service]` `com.shy.db.service.impl.PractitionerQueryServiceImpl#loadPendingPractitionerAnswers(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L166-L170`（条件：`L135 if (includePendingAnswers && Objects.equals(practitionerType.getSubjectType(),2) && Objects.equals(pract...)`）
- `[L5 component]` `com.shy.db.service.support.FormFieldReadSupport#getFormAllFields(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L30-L39`
