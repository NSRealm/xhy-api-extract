# `GET /admin/practitioner/certFields` — 获取从业机构证书字段

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `1dfcdcbf9b3b75ce` |
| 声明路径模板 | `/admin/practitioner/certFields` |
| 解析后路径 | `/admin/practitioner/certFields` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminPractitionerController#certFields(java.lang.Integer,java.lang.Integer,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminPractitionerController.java#L173-L177` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：32） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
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
| `query` | `certId` | `java.lang.Integer` | 是 | - |  |
| `query` | `practitionerId` | `java.lang.Long` | 是 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（5 处） |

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
        "certId": {
          "type": [
            "integer",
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
        "certName": {
          "type": [
            "string",
            "null"
          ]
        },
        "fields": {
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
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer",
                "description": "子表单类型使用，引用的formId"
              },
              "refId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer",
                "description": "引用的字段id，如果没有则是0"
              },
              "fieldName": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "题目名"
              },
              "checkUnique": {
                "type": "boolean",
                "description": "校验是否唯一"
              },
              "modifyAudit": {
                "type": [
                  "boolean",
                  "null"
                ]
              },
              "needCover": {
                "type": [
                  "boolean",
                  "null"
                ]
              },
              "markExpired": {
                "type": [
                  "boolean",
                  "null"
                ],
                "description": "名录列表是否标识\"已过期\"（仅日期字段生效）"
              },
              "columnWidth": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "名录列表列宽(px)，与表单布局 width（1标准/2双倍）无关"
              },
              "expertShow": {
                "type": [
                  "boolean",
                  "null"
                ]
              },
              "canExport": {
                "type": [
                  "boolean",
                  "null"
                ],
                "description": "是否导出"
              },
              "formParamLimit": {
                "type": "object",
                "properties": {
                  "openWatermark": {
                    "type": [
                      "boolean",
                      "null"
                    ],
                    "description": "图片上传字段水印配置"
                  },
                  "watermark": {
                    "type": [
                      "string",
                      "null"
                    ]
                  },
                  "watermarkType": {
                    "type": [
                      "string",
                      "null"
                    ]
                  },
                  "alloweUploadFileType": {
                    "type": [
                      "string",
                      "null"
                    ],
                    "description": "文件上传格式"
                  },
                  "fileSize": {
                    "type": [
                      "number",
                      "null"
                    ],
                    "description": "文件大小 图片 10-50M 文件 50-200M 视频 200-1000M"
                  },
                  "minFileSize": {
                    "type": [
                      "number",
                      "null"
                    ],
                    "description": "文件大小 图片 10-50M 文件 50-200M 视频 200-1000M"
                  },
                  "fileNum": {
                    "type": [
                      "integer",
                      "null"
                    ],
                    "description": "文件数量 0-9"
                  },
                  "numberType": {
                    "type": [
                      "string",
                      "null"
                    ],
                    "description": "输入数字类型"
                  },
                  "imgScale": {
                    "type": [
                      "string",
                      "null"
                    ],
                    "description": "图片上传比例限制"
                  },
                  "imgSource": {
                    "type": [
                      "string",
                      "null"
                    ],
                    "description": "图片上传来源"
                  },
                  "decimalLength": {
                    "type": [
                      "integer",
 
... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：GET /admin/practitioner/certFields 为管理端获取指定从业机构的证书模板字段与已填答案。接口要求管理端 Bearer 会话、admin 主体校验与请求签名，shId 由 @RequestShId 注入。流程依次读取从业机构（校验存在与租户归属）、全局表单配置、主体关联、机构池答案与证书模板字段，多模板时解析分页 ID 后合并为 CertWithFields 返回；无写库与 Feign 副作用，仅读取 Redis 选项计数。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | controller 注入 shId 后转调 practitionerService；practitionerMapper.selectByPrimaryKey(practitionerId) 读取 xhy_practitioner | xhy_practitioner | 记录不存在或已删除抛 447「从业机构不存在」，shId 不一致抛 447「无权操作该从业机构」 | `xhy-api/src/main/java/com/shy/admin/controller/AdminPractitionerController.java#L173-L177`, `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L324-L326` |
| 2 | 无条件（前置校验通过后执行） | formService.getGlobalFormConfig(shId) → formConfigMapper.selectByPrimaryKey(shId) 读取 xhy_global_form_config | xhy_global_form_config | 取得全局表单配置（含主体池表单 ID），异常时由全局处理器统一返回 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39` |
| 3 | 无条件（前置校验通过后执行） | actorTypeRefService.getById(practitionerId) → actorTypeRefMapper.selectByPrimaryKey(practitionerId) 读取 xhy_actor_type_ref | xhy_actor_type_ref | 记录可能为 null，其 subjectId 作为机构池答案的 recordId | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L40-L43` |
| 4 | 无条件（前置校验通过后执行） | answerMapper.selectByExampleLimitOne(example) 读 xhy_form_answer，fieldMapper.selectByExample(example) 取 xhy_form_field 翻译；为空抛 447「未找到机构信息」 | xhy_form_answer, xhy_form_field | 得到 FormFieldBo 列表并过滤掉 answerItems 为空的项 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L41-L57`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L30-L39` |
| 5 | 无条件（前置校验通过后执行） | certTemplateService.getPermitList(certId,false) → certMapper.selectByPrimaryKey(certId) 读取 zp_cert，为空抛 447「证书模板不存在」 | zp_cert | 获得模板所属租户、表单 ID、多模板标记等属性 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L302-L307` |
| 6 | 无条件（前置校验通过后执行） | getFields(cert.getShId(),cert.getFormId(),false) → fieldMapper.selectByExample(example) 读取 xhy_form_field 字段定义 | xhy_form_field | 得到按 page_id、sort_order 排序的字段列表并回填选项计数 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L81-L98` |
| 7 | 仅在 L324 if (Boolean.TRUE.equals(cert.getMultiTemplate())) 时触发 | getMultiTemplatePageIds 按 multiType 选策略，getSelfPageIds 内 certMapper.selectByPrimaryKey(certId) 读 zp_cert 取多模板分页 ID | zp_cert | 策略或类型枚举缺失时返回 null，仅将分页 ID 写入 multPageIds | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L324-L326`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L829-L831` |
| 8 | 无条件（前置校验通过后执行） | 按 uniqueKey 合并 FormFieldBo 答案，FormAnswerUtils.getAnswer 生成 defaultValue，封装 CertWithFields 返回 ResponseUtil.ok | CertWithFields | HTTP 200、业务码 0，返回证书字段定义及其答案 | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L339-L347`, `xhy-common/src/main/java/com/shy/common/util/FormAnswerUtils.java#L31-L38` |

### 5.2 副作用汇总

- **redis** `FIELD_OPTION_COUNT:{fieldId}:{optionId}`：回填表单字段选项计数时读取 Redis 缓存并写入 FormFieldOption.c，读取异常被静默吞掉（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L47-L51`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L140-L146`）

### 5.3 边界条件与异常分支

- practitionerId 对应记录不存在或 deleted=true → HTTP 200、业务码 447，消息「从业机构不存在」（`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L325`）
- practitioner.shId 与 @RequestShId 注入的 shId 不一致 → HTTP 200、业务码 447，消息「无权操作该从业机构」（`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L326`）
- 机构池表单答案查询返回 null（未找到 companyAnswer） → HTTP 200、业务码 447，消息「未找到机构信息」（`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L333`）
- certId 对应证书模板不存在 → HTTP 200、业务码 447，消息「证书模板不存在」（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L307`）
- 多模板分支下分页解析时取不到证书模板 → HTTP 200、业务码 447，消息「未找到证书模板！」（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L849`）
- 缺少必填查询参数 certId 或 practitionerId → HTTP 200、业务码 443（MissingServletRequestParameterException 经 GlobeExceptionHandler 统一包装）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- certId 或 practitionerId 类型转换失败、参数绑定异常 → HTTP 200、业务码 445（MethodArgumentTypeMismatchException 经 GlobeExceptionHandler）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @RequestShId 上下文注入缺失（NoAuthorityException） → HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）

### 5.4 静态不可判定 / 待核实项

- getMultiTemplatePageIds 内部分页策略（CertLevelRule/SelfRule）源码被切片截断，具体分页 ID 计算规则未静态证实。
- zp_cert_page（defaultPageId 为空时）与 zp_cert_page_content（withContent=true）读取来自全闭包统计，本流程是否触发取决于模板配置。
- Redis 选项计数键由 FIELD_OPTION_COUNT+字段 ID+':'+选项 ID 拼接，缓存未命中时计数回填为 null。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_practitioner` | 无条件 | `practitionerMapper.selectByPrimaryKey(practitionerId)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L324` |
| `read` (SELECT) | `xhy_actor_type_ref` | 无条件 | `actorTypeRefMapper.selectByPrimaryKey(refId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L42` |
| `read` (SELECT) | `xhy_global_form_config` | 无条件 | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_form_answer` | 无条件 | `answerMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L51` |
| `read` (SELECT) | `zp_cert` | 无条件 | `certMapper.selectByPrimaryKey(certId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L305` |
| `read` (SELECT) | `zp_cert` | 无条件 | `certMapper.selectByPrimaryKeyWithTenant(certId,shId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L306` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |
| `read` (SELECT) | `zp_cert` | L324 if (Boolean.TRUE.equals(cert.getMultiTemplate())) | `certMapper.selectByPrimaryKey(certId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L831` |
| `read` (SELECT) | `zp_member_cert` | L832 if (memberCertId != null && cert.getMultiTemplate() && Integer.valueOf(1).equals(cert.getMultiType())) | `memberCertMapper.selectByPrimaryKey(memberCertId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L833` |
| `read` (SELECT) | `zp_cert` | L324 if (Boolean.TRUE.equals(cert.getMultiTemplate())) | `certMapper.selectByPrimaryKeyWithTenant(certId,shId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L255` |
| `read` (SELECT) | `zp_cert` | L324 if (Boolean.TRUE.equals(cert.getMultiTemplate())) | `certMapper.selectByPrimaryKeyWithTenant(certId,shId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L848` |
| `read` (SELECT) | `zp_cert_page` | L524 if (defaultPageId == null \|\| defaultPageId == 0) | `certPageMapper.selectByExample(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L335` |
| `read` (SELECT) | `zp_cert` | L324 if (Boolean.TRUE.equals(cert.getMultiTemplate())) | `certMapper.selectByPrimaryKey(certId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L249` |
| `read` (SELECT) | `zp_cert_page_content` | L336 if (withContent && pages != null && !pages.isEmpty()) | `certPageContentMapper.selectByExample(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L354` |
| `read` (SELECT) | `xhy_form_field` | L324 if (Boolean.TRUE.equals(cert.getMultiTemplate())) | `fieldMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L106` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(practitioner == null \|\| Boolean.TRUE.equals(practitioner.getDeleted()),"从业机构不存在")` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L325` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!shId.equals(practitioner.getShId()),"无权操作该从业机构")` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L326` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(companyAnswer == null,"未找到机构信息")` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L333` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(cert == null,"证书模板不存在")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L307` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L324 if (Boolean.TRUE.equals(cert.getMultiTemplate())) | `AssertUtils.error(cert == null,"未找到证书模板！")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L849` |

- **事件 / Redis / MQ 交互**：`get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/32 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminPractitionerController#certFields(java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminPractitionerController.java#L173-L177`
- `[L1 service]` `com.shy.db.service.impl.PractitionerServiceImpl#permitListWithPractitionerInfo(java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerServiceImpl.java#L190-L193`
- `[L2 service]` `com.shy.db.service.impl.PractitionerFormServiceImpl#permitListWithPractitionerInfo(java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L322-L348`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584`
- `[L3 service]` `com.shy.db.service.impl.ActorTypeRefServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L40-L43`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getAnsByRecordIdLimitOne(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1430-L1434`
- `[L3 service]` `com.shy.db.service.impl.CertTemplateServiceImpl#getPermitList(java.lang.Integer,java.lang.Boolean)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L297-L300`
- `[L3 other]` `com.shy.common.util.FormAnswerUtils#getAnswer(java.util.List)` → `xhy-common/src/main/java/com/shy/common/util/FormAnswerUtils.java#L31-L38`
- `[L4 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39`
- `[L4 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getAnsByRecordIdLimitOne(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L41-L57`
- `[L4 service]` `com.shy.db.service.impl.CertTemplateServiceImpl#getPermitList(java.lang.Integer,java.lang.Integer,java.lang.Boolean)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L302-L328`
- `[L5 component]` `com.shy.db.service.support.FormFieldReadSupport#getFormAllFields(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L30-L39`
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230`
- `[L5 service]` `com.shy.db.service.impl.CertTemplateServiceImpl#getMultiTemplatePageIds(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L280-L295`（条件：`L324 if (Boolean.TRUE.equals(cert.getMultiTemplate()))`）
- `[L6 component]` `com.shy.db.service.support.FormFieldReadSupport#fillOptionCounter(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L41-L56`
- `[L6 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L75-L79`
- `[L6 component]` `com.shy.db.multiTemplateRule.MultiTypeRuleFactory#getByType(com.shy.db.enums.CertMultiTypeEnum)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/multiTemplateRule/MultiTypeRuleFactory.java#L27-L29`（条件：`L324 if (Boolean.TRUE.equals(cert.getMultiTemplate()))`）
- `[L6 component]` `com.shy.db.multiTemplateRule.impl.CertLevelRule#getPageIds(com.shy.db.bo.MultiTypeRuleBo)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/multiTemplateRule/impl/CertLevelRule.java#L19-L22`（条件：`L324 if (Boolean.TRUE.equals(cert.getMultiTemplate()))`）
- `[L6 component]` `com.shy.db.multiTemplateRule.impl.SelfRule#getPageIds(com.shy.db.bo.MultiTypeRuleBo)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/multiTemplateRule/impl/SelfRule.java#L19-L22`（条件：`L324 if (Boolean.TRUE.equals(cert.getMultiTemplate()))`）
- `[L7 other]` `com.shy.common.util.RedisUtil#get(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146`（条件：`L47 if (e.getCounterEnable() && e.getOption() != null)`）
- `[L7 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L81-L98`
- `[L7 service]` `com.shy.db.service.impl.CertTemplateServiceImpl#getCertLevelPageIds(java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L498-L532`（条件：`L324 if (Boolean.TRUE.equals(cert.getMultiTemplate()))`）
- `[L7 service]` `com.shy.db.service.impl.CertTemplateServiceImpl#getSelfPageIds(java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L829-L844`（条件：`L324 if (Boolean.TRUE.equals(cert.getMultiTemplate()))`）
- `[L8 service]` `com.shy.db.service.impl.CertTemplateServiceImpl#getCertById(java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L242-L245`（条件：`L324 if (Boolean.TRUE.equals(cert.getMultiTemplate()))`）
