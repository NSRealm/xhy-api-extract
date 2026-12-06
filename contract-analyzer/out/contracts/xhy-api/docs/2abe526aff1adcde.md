# `GET /mms/signUp/getSignUpInfoByRequestId` — 根据报名请求ID获取报名详情

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `2abe526aff1adcde` |
| 声明路径模板 | `/mms/signUp/getSignUpInfoByRequestId` |
| 解析后路径 | `/mms/signUp/getSignUpInfoByRequestId` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.shy.mms.controller.MmsSignUpController#getSignUpInfoByRequestId(java.lang.Long,com.shy.common.auth.entity.XhyPrincipal)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L213-L220` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：44） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.login-info` | 服务端向标注 @LoginInfo 的 XhyPrincipal 形参注入完整登录主体（含 id、shId、username、mobile、adminBranch、isAdmin、userId、memberId、offerId、companyId、isMember、principalType[1=ADMIN/2=USER/3=LOGIN/5=COMPANY]），调用方无需传参；正常非白名单接口未登录由安全链拦 401。 |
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
| `query` | `requestId` | `java.lang.Long` | 是 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `principal` | `auth.loginInfo` | 是 | `com.shy.common.auth.entity.XhyPrincipal` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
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
    },
    "data": {
      "type": "object",
      "properties": {
        "signUpUserList": {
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
                "x-jacksonRule": "CustomLongSerializer",
                "description": "主键id，确定某一活动"
              },
              "shId": {
                "type": [
                  "integer",
                  "null"
                ],
                "description": "商会id"
              },
              "suId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer"
              },
              "tagId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer"
              },
              "requestId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer"
              },
              "userId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer",
                "description": "人员id"
              },
              "memberId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer",
                "description": "会员id"
              },
              "companyId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer",
                "description": "报名单位"
              },
              "companyMemberId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer",
                "description": "本场报名单位的有效会员身份；0 表示无单位会籍，历史未记录时为 null。"
              },
              "companyDelegateSignUp": {
                "type": [
                  "boolean",
                  "null"
                ],
                "description": "单位报名是否代表单位行使会员单位参会权利；1=投票人，0=普通参会。"
              },
              "scanCode": {
                "type": [
                  "string",
                  "null"
                ]
              },
              "reminder": {
                "type": [
                  "string",
                  "null"
                ]
              },
              "certLevel": {
                "type": [
                  "string",
                  "null"
                ]
              },
              "scanCodeUrl": {
                "type": [
                  "string",
                  "null"
                ]
              },
              "registrationTime": {
                "type": [
                  "string",
                  "null"
                ],
                "format": "date-time",
                "x-pattern": "yyyy-MM-dd HH:mm:ss",
                "description": "报名时间"
              },
              "registrationStatus": {
                "type": [
                  "integer",
                  "null"
                ],
                "description": "报名状态 -2 拒绝 -1待审核 0取消 1报名成功  3 待支付 4 对公待复核 5现场支付（待审核） 6 报名成功（现场支付）"
              },
              "drawNo": {
                "type": [
                  "integer",
                  "null"
                ],
                "description": "抽签号/考号"
              },
              "passed": {
                "type": [
                  "integer",
                  "null"
                ],
                "description": "考试是否通过 -1未通过 0待批改  1 已通过"
              },
              "checkTime": {
                "type": [
                  "string",
                  "null"
                ],
                "format": "date-time",
                "x-pattern": "yyyy-MM-dd HH:mm:ss",
                "description": "签到时间"
              },
              "checkAdmin": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer",
                "description": "签到管理员"
              },
              "checkOutTime": {
                "type": [
                  "string",
                  "null"
                ],
                "format": "date-time",
                "x-pattern": "yyyy-MM-dd HH:mm:ss",
                "description": "签退时间"
              },
              "nameCardPrintTime": {
                "type": [
                  "string",
                  "null"
                ],
                "format": "date-time",
                "x-pattern": "yyyy-MM-dd HH:mm:ss",
                "description": "胸卡打印时间（null 表示未打印）"
              },
              "expireTime": {
                "type": [
                  "string",
                  "null"
                ],
                "format": "date-time",
                "x-pattern": "yyyy-MM-dd HH:mm:ss",
                "description": "到期时间"
              },
              "checkStatus": {
                "type": [
                  "integer",
                  "null"
                ],
                "description": "签到状态1-已签到0-未签到 2已签退"
... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：根据报名请求 ID 获取报名详情的只读聚合接口：GET /mms/signUp/getSignUpInfoByRequestId 由 MmsSignUpController 提供，需 Bearer 令牌（开发环境内网直连可免登）并经 @LoginInfo 注入 XhyPrincipal，同时受请求签名校验与慢 SQL 监控横切。流程为先校验登录协会/用户、按 requestId 读取 xhy_sign_up_request 并校验协会边界（发起人或该请求下任一报名人可访问），再读取 xhy_sign_up_user 列表并批量回填会员身份、票种费用、活动议程与表单答案，最终返回 SignUpRequestInfoVo；不写库、不调用 Feign。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（进入控制器后首先执行） | requirePrincipalShId/requirePrincipalUserId 校验 @LoginInfo 注入的 XhyPrincipal，取出当前协会 shId 与登录用户 userId | XhyPrincipal | 通过则得到 shId、userId；shId 缺失抛 ValidateException（447），userId 无效抛 NeedLoginException | `xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L213-L220`, `xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L444-L454` |
| 2 | 无条件（登录主体校验通过后执行） | requireRequestParticipant 经 signUpRequestService.getRequestById → requestMapper.selectByPrimaryKey(requestId) 读取 xhy_sign_up_request，校验未删除且 shId 属于当前协会 | xhy_sign_up_request | 不满足抛 ValidateException（447，“未找到当前协会的报名记录！”） | `xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L512-L514`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L44-L49` |
| 3 | 仅在 request.getUserId() 与当前登录用户不一致时触发（一致则直接放行） | signUpUserService.getListByRequestId 经 signUpUserMapper.selectByExample(example) 读取 xhy_sign_up_user（requestId 匹配、id desc），匹配未删除且 userId 相同的报名人 | xhy_sign_up_user | 未命中抛 ValidateException（447，“未找到当前用户的报名记录！”） | `xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L515-L521`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpUserQuerySupport.java#L47-L56` |
| 4 | 无条件（身份校验通过后执行） | signUpUserService.getSignUpInfoByRequestId 内 getListByRequestId 再次 signUpUserMapper.selectByExample 读取 xhy_sign_up_user 列表 | xhy_sign_up_user | 得到按 id 倒序的报名人列表，写入 SignUpRequestInfoVo.signUpUserList | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2522-L2526`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2534-L2535` |
| 5 | 仅在 L2526 if (CollUtil.isNotEmpty(signUpUsers)) 成立时触发 | signUpInfoService.getSignUpInfoById 经 signUpInfoMapper.selectByPrimaryKey(id) 读取 xhy_sign_up_info，取得 subjectId/formId/shId 上下文 | xhy_sign_up_info | 得到报名配置，供议程与表单答案回填使用 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2527`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L59-L62` |
| 6 | 仅在 L55 if (!users.isEmpty()) 成立时触发 | setMemberInfo 经 memberUserService.getByIdsWithMemberInfo 读取 xhy_member_user/xhy_member/xhy_member_offer、zp_chamber_branch、zp_job 等，回填 memberType/userType/isMember | xhy_member_user, xhy_member, xhy_member_offer | 回填报名人会员身份字段；userIds 为空时提前返回 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1282-L1298`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136` |
| 7 | 仅在 L1295 if (withTagInfo) 成立时触发 | activityTagReadSpi.setTagInfo 读取 zp_activity_tag 与 xhy_sign_user_tag，批量回填报名人 tagIds/tagName | zp_activity_tag, xhy_sign_user_tag | 回填活动标签信息（setMemberInfo(list, true) 场景恒开启） | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivityTagReadSpiImpl.java#L23-L26`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L314` |
| 8 | 仅在 L2526 if (CollUtil.isNotEmpty(signUpUsers)) 成立时触发 | setMultiFees 调用 signUserFeeMapper.getFeeListBySignUserIds(shId, signUserIds) 读取 xhy_sign_user_fee/xhy_sign_up_fee（XML 动态 foreach/if），按 changeFee*buyNum 计算票种总价 | xhy_sign_user_fee, xhy_sign_up_fee | 按 signUserId 分组回填每位报名人的 multiFees；无费用时保持为空 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L3849-L3868`, `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUserFeeMapper.xml#L47-67` |
| 9 | 仅在 L2526 if (CollUtil.isNotEmpty(signUpUsers)) 成立时触发 | setAgendaIds 经 activityAgendaReadSpi.getByActUserIdsAndActivityId 读取 zp_activity_agenda_user，按报名人回填 agendaIds | zp_activity_agenda_user | 回填每位报名人的活动议程 ID 列表 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L3836-L3847`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityAgendaServiceImpl.java#L366` |
| 10 | 仅在 L2526 if (CollUtil.isNotEmpty(signUpUsers)) 成立时触发 | setFormAnswer 经 formService.getAnsByRecordIds 读取 xhy_global_form_config、xhy_form_field 并按 recordId 分批查询答案，子表单按 refForm 再次查询 | xhy_form_field, xhy_global_form_config | 为每位报名人回填 formAnswers 及子表单答案，并清空 answer/id 临时字段 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L3804-L3834`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6203-L6226` |
| 11 | 无条件（聚合完成后执行） | requestInfoVo.setSignUpUserList(signUpUsers) 后经 ResponseUtil.ok 返回报名详情 | SignUpRequestInfoVo | 返回 HTTP 200、业务码 0，data 为含报名人列表与回填字段的报名详情 | `xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L217-L219`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2534-L2535` |

### 5.2 副作用汇总

- **redis** `FIELD_OPTION_COUNT:{formFieldId}:{activityId}`：仅在表单字段开启计数且有选项时通过 redisUtil.get 只读选项计数缓存，不写入（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`）

### 5.3 边界条件与异常分支

- principal 为 null 或 principal.getShId() 为 null → 返回 HTTP 200、业务码 447，提示“未找到当前登录协会！”（`xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L445`）
- principal 为 null、userId 为 null 或 userId <= 0 → 返回 HTTP 200、业务码 426（NeedLoginException 登录态缺失映射）（`xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L450-L452`）
- 缺少必填查询参数 requestId → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- requestId 参数类型转换失败 → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- 报名申请不存在、已删除或不属于当前协会 → 返回 HTTP 200、业务码 447，提示“未找到当前协会的报名记录！”（`xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L513-L514`）
- 当前用户既非报名申请发起人，也不在该 request 的未删除报名人列表中 → 返回 HTTP 200、业务码 447，提示“未找到当前用户的报名记录！”（`xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L518-L521`）

### 5.4 静态不可判定 / 待核实项

- 会员/票种/表单答案等下层方法被截断，具体字段映射与内部异常细节无法完全静态确认。
- getFeeListBySignUserIds 为动态 SQL（foreach/if），实际查询条件依赖 signUserIds 与 shId。
- 报名人是否命中活动标签与议程取决于活动配置及报名数据，静态无法判定。
- setFormAnswer 中子表单答案按引用表单递归查询，查询深度与次数取决于表单配置。
- 447/426 异常响应体的具体字段与文案由全局异常处理器统一生成。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_sign_up_request` | 无条件 | `requestMapper.selectByPrimaryKey(requestId)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L48` |
| `read` (SELECT) | `xhy_sign_up_info` | L2526 if (CollUtil.isNotEmpty(signUpUsers)) | `signUpInfoMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L61` |
| `read` (SELECT) | `xhy_sign_user_fee` | L2526 if (CollUtil.isNotEmpty(signUpUsers)) | `signUserFeeMapper.getFeeListBySignUserIds(shId,signUserIds)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L3854` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUserFeeMapper.xml#L47-67` |
| `read` (SELECT) | `xhy_sign_up_fee` | L2526 if (CollUtil.isNotEmpty(signUpUsers)) | `signUserFeeMapper.getFeeListBySignUserIds(shId,signUserIds)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L3854` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUserFeeMapper.xml#L47-67` |
| `read` (SELECT) | `xhy_sign_up_user` | 无条件 | `signUpUserMapper.selectByExample(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpUserQuerySupport.java#L55` |
| `read` (SELECT) | `zp_activity_agenda_user` | L2526 if (CollUtil.isNotEmpty(signUpUsers)) | `activityAgendaUserMapper.selectByExample(example)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityAgendaServiceImpl.java#L366` |
| `read` (SELECT) | `xhy_form_field` | L2526 if (CollUtil.isNotEmpty(signUpUsers)) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_global_form_config` | L2526 if (CollUtil.isNotEmpty(signUpUsers)) | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `zp_activity_tag` | L1295 if (withTagInfo) | `tagMapper.selectByExample(example)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L314` |
| `read` (SELECT) | `xhy_member_user` | L55 if (!users.isEmpty()) | `memberUserMapper.getMemberInfoByUserIds(userIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239` |
| `read` (SELECT) | `xhy_member` | L55 if (!users.isEmpty()) | `memberUserMapper.getMemberInfoByUserIds(userIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239` |
| `read` (SELECT) | `xhy_member_offer` | L55 if (!users.isEmpty()) | `memberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L51` |
| `read` (SELECT) | `xhy_sign_user_tag` | L1295 if (withTagInfo) | `userTagMapper.selectByExample(example)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L364` |
| `read` (SELECT) | `xhy_member` | L55 if (!users.isEmpty()) | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L138` |
| `read` (SELECT) | `zp_chamber_branch` | L55 if (!users.isEmpty()) | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332` |
| `read` (SELECT) | `zp_job` | L55 if (!users.isEmpty()) | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(request == null \|\| Boolean.TRUE.equals(request.getDeleted()) \|\| !Objects.equals(request.getShId(),shId),"未找到当前协会的报名记录！")` | `xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L513` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!participant,"未找到当前用户的报名记录！")` | `xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L521` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(principal == null \|\| principal.getShId() == null,"未找到当前登录协会！")` | `xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L445` |
| `com.shy.common.exception.NeedLoginException` | `-` | L450 if (principal == null \|\| principal.getUserId() == null \|\| principal.getUserId() <= 0) | `new NeedLoginException()` | `xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L451` |

- **事件 / Redis / MQ 交互**：`get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/44 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.mms.controller.MmsSignUpController#getSignUpInfoByRequestId(java.lang.Long,com.shy.common.auth.entity.XhyPrincipal)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L213-L220`
- `[L1 controller]` `com.shy.mms.controller.MmsSignUpController#requireRequestParticipant(java.lang.Long,com.shy.common.auth.entity.XhyPrincipal)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L506-L523`
- `[L1 service]` `com.shy.db.service.impl.SignUpUserServiceImpl#getSignUpInfoByRequestId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L694-L697`
- `[L2 controller]` `com.shy.mms.controller.MmsSignUpController#requirePrincipalShId(com.shy.common.auth.entity.XhyPrincipal)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L444-L447`
- `[L2 controller]` `com.shy.mms.controller.MmsSignUpController#requirePrincipalUserId(com.shy.common.auth.entity.XhyPrincipal)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L449-L454`
- `[L2 service]` `com.shy.db.service.impl.SignUpRequestServiceImpl#getRequestById(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L541-L545`
- `[L2 service]` `com.shy.db.service.impl.SignUpUserServiceImpl#getListByRequestId(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L573-L576`
- `[L2 service]` `com.shy.db.service.impl.SignUpRegistrationServiceImpl#getSignUpInfoByRequestId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2522-L2536`
- `[L3 component]` `com.shy.db.service.support.SignUpRequestQuerySupport#getRequestById(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L44-L49`
- `[L3 service]` `com.shy.db.service.impl.SignUpRegistrationServiceImpl#getListByRequestId(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L207-L211`
- `[L3 service]` `com.shy.db.service.impl.SignUpInfoServiceImpl#getSignUpInfoById(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L59-L62`（条件：`L2526 if (CollUtil.isNotEmpty(signUpUsers))`）
- `[L3 service]` `com.shy.db.service.impl.SignUpRegistrationServiceImpl#setMemberInfo(java.util.List)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1277-L1280`（条件：`L2526 if (CollUtil.isNotEmpty(signUpUsers))`）
- `[L3 service]` `com.shy.db.service.impl.SignUpRegistrationServiceImpl#setMultiFees(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L3849-L3868`（条件：`L2526 if (CollUtil.isNotEmpty(signUpUsers))`）
- `[L3 service]` `com.shy.db.service.impl.SignUpRegistrationServiceImpl#setAgendaIds(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L3836-L3847`（条件：`L2526 if (CollUtil.isNotEmpty(signUpUsers))`）
- `[L3 service]` `com.shy.db.service.impl.SignUpRegistrationServiceImpl#setFormAnswer(com.shy.db.entity.XhySignUpInfo,java.util.List)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L3804-L3834`（条件：`L2526 if (CollUtil.isNotEmpty(signUpUsers))`）
- `[L4 component]` `com.shy.db.service.support.SignUpUserQuerySupport#getListByRequestId(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpUserQuerySupport.java#L47-L56`
- `[L4 service]` `com.shy.db.service.impl.SignUpRegistrationServiceImpl#setMemberInfo(java.util.List,boolean)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1282-L1298`（条件：`L2526 if (CollUtil.isNotEmpty(signUpUsers))`）
- `[L4 component]` `com.shy.db.spi.activity.ActivityAgendaReadSpiImpl#getByActUserIdsAndActivityId(java.lang.Integer,java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivityAgendaReadSpiImpl.java#L22-L25`（条件：`L2526 if (CollUtil.isNotEmpty(signUpUsers))`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getAnsByRecordIds(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6203-L6226`（条件：`L2526 if (CollUtil.isNotEmpty(signUpUsers))`）
- `[L5 service]` `com.shy.db.service.impl.MemberUserServiceImpl#getByIdsWithMemberInfo(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L138-L142`（条件：`L2526 if (CollUtil.isNotEmpty(signUpUsers))`）
- `[L5 component]` `com.shy.db.spi.activity.ActivityTagReadSpiImpl#setTagInfo(java.util.List)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivityTagReadSpiImpl.java#L23-L26`（条件：`L1295 if (withTagInfo)`）
- `[L5 service]` `com.shy.db.service.impl.ActivityAgendaServiceImpl#getByActUserIdsAndActivityId(java.lang.Integer,java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityAgendaServiceImpl.java#L361-L369`（条件：`L2526 if (CollUtil.isNotEmpty(signUpUsers))`）
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584`（条件：`L2526 if (CollUtil.isNotEmpty(signUpUsers))`）
- `[L5 component]` `com.shy.db.service.support.FormFieldReadSupport#getFormAllFields(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L30-L39`（条件：`L2526 if (CollUtil.isNotEmpty(signUpUsers))`）
