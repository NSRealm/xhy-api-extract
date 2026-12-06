# `GET /minaAdmin/member/service/consultDetail` — 会员咨询详情

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `eb292fb7aefef873` |
| 声明路径模板 | `/minaAdmin/member/service/consultDetail` |
| 解析后路径 | `/minaAdmin/member/service/consultDetail` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.minaAdmin.controller.MinaMemberServiceController#consultDetail(java.lang.Integer,java.lang.Long,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaMemberServiceController.java#L129-L134` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：27） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.request-sh-id` | 服务端从登录令牌主体向标注 @RequestShId 的 Integer 形参注入当前租户 shId，彻底忽略前端传入的 shId 参数；默认 required=true，无租户归属（未登录或平台身份 shId<=0/null）直接返回 426 拒绝。 |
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
| `query` | `id` | `java.lang.Long` | 是 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |
| `userId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（8 处） |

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
        "shId": {
          "type": [
            "integer",
            "null"
          ]
        },
        "serviceId": {
          "type": [
            "integer",
            "null"
          ],
          "description": "服务id"
        },
        "userId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer",
          "description": "咨询人id"
        },
        "receiverId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer",
          "description": "咨询接收人userId，即回复者，有可能不是秘书处管理人员"
        },
        "username": {
          "type": [
            "string",
            "null"
          ],
          "description": "咨询人姓名"
        },
        "jobName": {
          "type": [
            "string",
            "null"
          ],
          "description": "商会职务"
        },
        "mobile": {
          "type": [
            "string",
            "null"
          ],
          "description": "手机号"
        },
        "question": {
          "type": [
            "string",
            "null"
          ],
          "description": "咨询问题"
        },
        "answer": {
          "type": [
            "string",
            "null"
          ],
          "description": "接待人回复"
        },
        "questionAndAnswerList": {
          "type": "array",
          "items": {
            "type": "object",
            "properties": {
              "question": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "用户提问信息"
              },
              "questionTime": {
                "type": [
                  "string",
                  "null"
                ],
                "format": "date-time",
                "x-pattern": "yyyy-MM-dd HH:mm:ss",
                "description": "提问时间"
              },
              "answer": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "秘书处回复信息"
              },
              "replyTime": {
                "type": [
                  "string",
                  "null"
                ],
                "format": "date-time",
                "x-pattern": "yyyy-MM-dd HH:mm:ss",
                "description": "回复时间"
              },
              "replyUserId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer",
                "description": "回复人userId"
              },
              "replyUserName": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "回复人用户名称"
              },
              "pics": {
                "type": "array",
                "items": {
                  "type": [
                    "string",
                    "null"
                  ]
                },
                "description": "图片地址 提问和回复都可携带"
              }
            },
            "x-javaType": "com.shy.common.bo.QuestionAndAnswerBo"
          },
          "description": "问答信息集合4.8版本后变化 为支持多条连续提问/回复 回复和问题分开 各作一条QuestionAndAnswer记录"
        },
        "status": {
          "type": [
            "integer",
            "null"
          ],
          "description": "接待人处理状态 0-待处理 1-已处理 2-待接收"
        },
        "viewed": {
          "type": [
            "boolean",
            "null"
          ],
          "description": "咨询人是否已查看回复"
        },
        "score": {
          "type": [
            "integer",
            "null"
          ],
          "description": "会员评价服务得分"
        },
        "subjectId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer",
          "description": "来源的主体id"
        },
        "subjectType": {
          "type": [
            "integer",
            "null"
          ],
          "description": "0 正常的服务窗口提交 1 产品展示的咨询提交 2 供求的咨询提交"
        },
        "createTime": {
          "type": [
            "string",
            "null"
          ],
          "format": "date-time",
          "x-pattern": "yyyy-MM-dd HH:mm:ss"
        },
        "replyTime": {
          "type": [
            "string",
            "null"
          ],
          "format": "date-time",
          "x-pattern": "yyyy-MM-dd HH:mm:ss"
        },
        "updateTime": {
          "type": [
            "string",
            "null"
          ],
          "format": "date-time",
          "x-pattern": "yyyy-MM-dd HH:mm:ss"
        },
        "deleted": {
          "type": [
            "boolean",
            "null"
          ]
        },
        "isQuality": {
          "type": [
            "boolean",
            "null"
          ],
          "description": "是否为精选问答"
        },
        "serviceName": {
          "type": [
            "string",
            "null"
          ]
        },
        "serviceTitle": {
          "type": [
            "string",
            "null"
          ]
        },
        "serviceLogo": {
          "type": [
            "string",
            "null"
          ]
        },
        "receptionist": {
          "type": [
            "string",
            "null"
          ]
        },
        "receptionistMobile": {
          "type": [
            "string",
            "null"
     
... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理小程序会员服务咨询详情查询接口（GET /minaAdmin/member/service/consultDetail），需 Bearer 令牌且主体为管理端类型（/minaAdmin），叠加请求签名、频控与 @RequestShId/@RequestUser 上下文注入。流程按租户读取 zp_member_consult、zp_member_service 并校验存在性，按接待人类型校验回复人权限，读 zp_member_service_type 后填充服务/表单信息并读 xhy_user 回填咨询用户；全程只读库，无写库与 Feign 副作用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 接收 GET /minaAdmin/member/service/consultDetail：注入 @RequestShId Integer shId、绑定 @RequestParam Long id、注入 @RequestUser Long userId，并调用 memberServiceService.getConsultDetail(id, userId, shId)。 | /minaAdmin/member/service/consultDetail, id, shId | 进入服务层；参数缺失/类型错误/上下文注入失败分别走 443/445/426 全局映射 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaMemberServiceController.java#L129-L134`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92` |
| 2 | 无条件（前置校验通过后执行） | shId 为空走 memberConsultMapper.selectByPrimaryKey(id)，否则走 memberConsultMapper.selectByPrimaryKeyWithTenant(id,shId) 读取 zp_member_consult；记录为空或 deleted=true 抛 447 咨询记录不存在！ | zp_member_consult | 得到 consult；不存在时返回 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1085`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1086` |
| 3 | 无条件（前置校验通过后执行） | memberServiceMapper.selectByPrimaryKeyWithTenant(consult.getServiceId(),consult.getShId()) 读取 zp_member_service；service 为空抛 447 服务窗口不存在，请确认提交信息是否正确！ | zp_member_service | 得到服务窗口；不存在时返回 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1088`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1089` |
| 4 | 无条件（前置校验通过后执行） | checkConsultDetailPermission：requestUserId 为空或等于 consult.userId 时直接放行，否则进入 checkReplyPermission 按接待人类型校验回复人身份。 | consult.userId, requestUserId | 权限通过继续；失败抛 ValidateException（业务码 447） | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1102-L1107` |
| 5 | 仅在 L596 if (Objects.equals(receptionistType,1) \|\| Objects.equals(receptionistType,4)) 成立时触发 | 校验 consult.receiverId 是否等于 replyUserId（管理员/挂载主体接待）；不相等则 AssertUtils.error 抛 447 当前咨询已不归您处理！ | consult.receiverId, replyUserId | 相等放行；否则返回 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L597` |
| 6 | 仅在 L600 if (Objects.equals(receptionistType,2)) 成立时触发 | memberProcessGroupReadSpi.findGroupUserSubjectIds 经 processTemplateService.findByGroupId 以 groupUserMapper.selectByExample(example) 读 xhy_process_group_user 取用户组 subjectId，列表为空或不含 replyUserId 抛 447 当前咨询已不归您处理！ | xhy_process_group_user | 命中放行；否则返回 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L321`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L602` |
| 7 | 仅在 L605 if (Objects.equals(receptionistType,3)) 成立时触发 | MemberUserService.getCompanyContactUser 读取单位联系人：getCompanyUser 读 xhy_user、getByCompanyId 读 xhy_member、getByMemberIds 读 xhy_member_user/xhy_user；结果为空或不含 replyUserId 抛 447。 | xhy_user, xhy_member, xhy_member_user | 命中放行；单位/会员缺失或权限不符返回 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L222`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L607` |
| 8 | 无条件（前置校验通过后执行） | serviceTypeMapper.selectByPrimaryKeyWithTenant(service.getServiceType(),service.getShId()) 读取 zp_member_service_type；serviceType 为空或 deleted=true 抛 447 服务类型不存在！ | zp_member_service_type | 得到服务类型；否则返回 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1091`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1092` |
| 9 | 无条件（前置校验通过后执行） | fillConsultInfo 执行 fillSubmitTimeInfo 依 submitTimeConfig 计算 submitAllowed/submitUnavailableReason 并回填 serviceName/serviceLogo/receptionist 等；getReceptionist 按类型读 xhy_user 或 xhy_process_group 组名。 | ZpMemberService, xhy_user, xhy_process_group | 咨询对象填充服务窗口与提交时段信息 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1109-L1143`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1348-L1361` |
| 10 | 仅在 L1122 if (service.getFormId() > 0) 成立时触发 | formService.getFields(shId,formId,false) 经 formQueryService 读取 xhy_form_field，字段非空设置 hasForm=true 与 questionnaireId；否则 hasForm=false。 | xhy_form_field | 回填 hasForm/questionnaireId | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |
| 11 | 仅在 L1130 if (Objects.equals(service.getReceptionistType(),3)) 成立时触发 | companyService.findById 查单位后 userQueryService.getReceptionInfoByCompanyIds 以 userMapper.selectByExample(example) 读 xhy_user（reception=true）回填 companyId/companyName/receptionUserId/receptionUserName。 | xhy_user, XhyCompany | 回填单位与接待人信息 | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L309` |
| 12 | 无条件（前置校验通过后执行） | userService.getById(consult.getUserId()) 经 userQueryService 以 userMapper.selectByPrimaryKey(userId) 读 xhy_user，非空回填 username/ownAvatar；controller 用 ResponseUtil.ok(consult) 返回 HTTP 200、业务码 0。 | xhy_user, ZpMemberConsult | HTTP 200、业务码 0，data 为咨询详情 | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46`, `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaMemberServiceController.java#L129-L134` |

### 5.2 副作用汇总

- **redis** `Redis 键 FIELD_OPTION_COUNT:{fieldId}:{optionId}`：仅在 L47 if (e.getCounterEnable() && e.getOption() != null) 成立时通过 redisUtil.get 读取表单项选项计数缓存（只读，不写入）（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`）

### 5.3 边界条件与异常分支

- 缺少必填参数 id → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- id 传入非整数值 → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @RequestShId 上下文注入缺失（无有效租户/登录态） → 返回 HTTP 200、业务码 426（NoAuthorityException）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- 咨询记录不存在或已删除 → 返回 HTTP 200、业务码 447，消息 咨询记录不存在！（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1087`）
- 咨询关联的服务窗口不存在 → 返回 HTTP 200、业务码 447，消息 服务窗口不存在，请确认提交信息是否正确！（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1089`）
- 服务窗口关联的服务类型不存在或已删除 → 返回 HTTP 200、业务码 447，消息 服务类型不存在！（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1092`）
- 回复人不是当前咨询接待人（接待人类型 1/4、2、3 任一校验不通过） → 返回 HTTP 200、业务码 447，消息 当前咨询已不归您处理！（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L597`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L607`）
- 单位会员联系人查询时单位或会员信息缺失 → 返回 HTTP 200、业务码 447，消息 未找到单位信息！/未找到单位的会员信息！（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L442`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L451`）

### 5.4 静态不可判定 / 待核实项

- fillConsultInfo 中 companyService.findById 的单位查询实现未展开（tablesRead 未含 xhy_company），是否走缓存未知。
- getByMemberIds（MemberUserServiceImpl#L881-L884）源码被截断，xhy_member_user/xhy_user 的动态 SQL 细节未展开。
- memberConsultMapper.selectByPrimaryKeyWithTenant 的 XML 条件（租户隔离/deleted）未在 digest 中展开。
- receptionistType 取 1/2/3/4 之外的值时权限校验不追加限制，是否符合预期需业务确认。
- MemberServiceSubmitTimeConfig.parse 的时段配置格式未在 digest 中展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_member_consult` | 无条件 | `memberConsultMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1085` |
| `read` (SELECT) | `zp_member_consult` | 无条件 | `memberConsultMapper.selectByPrimaryKeyWithTenant(id,shId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1086` |
| `read` (SELECT) | `zp_member_service` | 无条件 | `memberServiceMapper.selectByPrimaryKeyWithTenant(consult.getServiceId(),consult.getShId())` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1088` |
| `read` (SELECT) | `zp_member_service_type` | 无条件 | `serviceTypeMapper.selectByPrimaryKeyWithTenant(service.getServiceType(),service.getShId())` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1091` |
| `read` (SELECT) | `xhy_user` | L1130 if (Objects.equals(service.getReceptionistType(),3)) | `userMapper.selectByExample(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L309` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `xhy_process_group_user` | L600 if (Objects.equals(receptionistType,2)) | `groupUserMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L321` |
| `read` (SELECT) | `xhy_user` | L605 if (Objects.equals(receptionistType,3)) | `userMapper.selectByExample(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L222` |
| `read` (SELECT) | `xhy_member` | L605 if (Objects.equals(receptionistType,3)) | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L64` |
| `read` (SELECT) | `xhy_process_group` | L919 if (service.getReceptionistType() == 2) | `groupMapper.selectByPrimaryKey(groupId)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L869` |
| `read` (SELECT) | `xhy_form_field` | L1122 if (service.getFormId() > 0) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |
| `read` (SELECT) | `xhy_member_user` | L869 if (userType == null) | `memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L870` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375` |
| `read` (SELECT) | `xhy_user` | L869 if (userType == null) | `memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L870` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375` |
| `read` (SELECT) | `xhy_member` | L869 if (userType == null) | `memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L871` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387` |
| `read` (SELECT) | `xhy_user` | L869 if (userType == null) | `memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L871` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387` |
| `read` (SELECT) | `xhy_member` | L875 if (userType == 1) | `memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L876` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387` |
| `read` (SELECT) | `xhy_user` | L875 if (userType == 1) | `memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L876` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387` |
| `read` (SELECT) | `xhy_member_user` | L605 if (Objects.equals(receptionistType,3)) | `memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L878` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375` |
| `read` (SELECT) | `xhy_user` | L605 if (Objects.equals(receptionistType,3)) | `memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L878` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(consult == null \|\| Boolean.TRUE.equals(consult.getDeleted()),"咨询记录不存在！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1087` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(service == null,"服务窗口不存在，请确认提交信息是否正确！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1089` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(serviceType == null \|\| Boolean.TRUE.equals(serviceType.getDeleted()),"服务类型不存在！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1092` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L596 if (Objects.equals(receptionistType,1) \|\| Objects.equals(receptionistType,4)) | `AssertUtils.error(!Objects.equals(consult.getReceiverId(),replyUserId),"当前咨询已不归您处理！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L597` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L600 if (Objects.equals(receptionistType,2)) | `AssertUtils.error(CollUtil.isEmpty(groupReceiverIds) \|\| !groupReceiverIds.contains(replyUserId),"当前咨询已不归您处理！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L602` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L605 if (Objects.equals(receptionistType,3)) | `AssertUtils.error(CollUtil.isEmpty(companyContactUser) \|\| !companyContactUser.contains(replyUserId),"当前咨询已不归您处理！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L607` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L441 if (company == null) | `new ValidateException("未找到单位信息！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L442` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L450 if (memberList.isEmpty()) | `new ValidateException("未找到单位的会员信息！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L451` |

- **事件 / Redis / MQ 交互**：`get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/27 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.minaAdmin.controller.MinaMemberServiceController#consultDetail(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaMemberServiceController.java#L129-L134`
- `[L1 service]` `com.shy.db.service.impl.MemberServiceServiceImpl#getConsultDetail(java.lang.Long,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1082-L1100`
- `[L2 service]` `com.shy.db.service.impl.MemberServiceServiceImpl#checkConsultDetailPermission(com.shy.db.entity.ZpMemberConsult,com.shy.db.entity.ZpMemberService,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1102-L1107`
- `[L2 service]` `com.shy.db.service.impl.MemberServiceServiceImpl#fillConsultInfo(com.shy.db.entity.ZpMemberConsult,com.shy.db.entity.ZpMemberService,com.shy.db.entity.ZpMemberServiceType)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1109-L1143`
- `[L2 service]` `com.shy.db.service.impl.UserServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116`
- `[L3 service]` `com.shy.db.service.impl.MemberServiceServiceImpl#checkReplyPermission(com.shy.db.entity.ZpMemberConsult,com.shy.db.entity.ZpMemberService,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L591-L609`
- `[L3 service]` `com.shy.db.service.impl.MemberServiceServiceImpl#fillSubmitTimeInfo(com.shy.db.entity.ZpMemberService,java.time.LocalDateTime)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L1348-L1361`
- `[L3 service]` `com.shy.db.service.impl.MemberServiceServiceImpl#getReceptionist(com.shy.db.entity.ZpMemberService,com.shy.db.entity.ZpMemberConsult)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L906-L924`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230`（条件：`L1122 if (service.getFormId() > 0)`）
- `[L3 service]` `com.shy.db.service.impl.CompanyServiceImpl#findById(java.lang.Long,boolean)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L28-L31`（条件：`L1130 if (Objects.equals(service.getReceptionistType(),3))`）
- `[L3 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getReceptionInfoByCompanyIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L299-L311`（条件：`L1130 if (Objects.equals(service.getReceptionistType(),3))`）
- `[L3 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47`
- `[L4 service]` `com.shy.db.member.spi.MemberProcessGroupReadSpiImpl#findGroupUserSubjectIds(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberProcessGroupReadSpiImpl.java#L29-L39`（条件：`L600 if (Objects.equals(receptionistType,2))`）
- `[L4 service]` `com.shy.db.service.impl.MemberUserServiceImpl#getCompanyContactUser(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L438-L460`（条件：`L605 if (Objects.equals(receptionistType,3))`）
- `[L4 service]` `com.shy.db.member.spi.MemberProcessGroupReadSpiImpl#getGroupName(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberProcessGroupReadSpiImpl.java#L41-L48`（条件：`L919 if (service.getReceptionistType() == 2)`）
- `[L4 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L75-L79`（条件：`L1122 if (service.getFormId() > 0)`）
- `[L4 service]` `com.shy.db.service.CompanyQueryService#findById(java.lang.Long,boolean)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/CompanyQueryService.java#L24-L24`（条件：`L1130 if (Objects.equals(service.getReceptionistType(),3))`）
- `[L5 service]` `com.shy.db.service.impl.ProcessTemplateServiceImpl#findByGroupId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L316-L322`（条件：`L600 if (Objects.equals(receptionistType,2))`）
- `[L5 service]` `com.shy.db.service.CompanyQueryService#findById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/CompanyQueryService.java#L17-L17`（条件：`L605 if (Objects.equals(receptionistType,3))`）
- `[L5 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getCompanyUser(java.lang.Integer,java.lang.Long,java.lang.String)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L213-L223`（条件：`L605 if (Objects.equals(receptionistType,3))`）
- `[L5 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getByCompanyId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L60-L65`（条件：`L605 if (Objects.equals(receptionistType,3))`）
- `[L5 service]` `com.shy.db.service.impl.MemberUserServiceImpl#getByMemberIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L881-L884`（条件：`L605 if (Objects.equals(receptionistType,3))`）
- `[L5 service]` `com.shy.db.service.impl.ProcessTemplateServiceImpl#getGroupById(java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L867-L870`（条件：`L919 if (service.getReceptionistType() == 2)`）
- `[L5 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L81-L98`（条件：`L1122 if (service.getFormId() > 0)`）
