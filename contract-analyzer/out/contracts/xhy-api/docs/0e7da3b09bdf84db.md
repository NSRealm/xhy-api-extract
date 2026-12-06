# `POST /admin/skillExam/candidate/import` — 导入考生（创建用户 + 报名关联 + 表单答案）

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `0e7da3b09bdf84db` |
| 声明路径模板 | `/admin/skillExam/candidate/import` |
| 解析后路径 | `/admin/skillExam/candidate/import` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminSkillExamController#candidateImport(java.lang.Integer,java.lang.Long,org.springframework.web.multipart.MultipartFile)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminSkillExamController.java#L170-L176` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：300，⚠️ 已截断） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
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
| `queryOrForm` | `examId` | `java.lang.Long` | 是 | - |  |
| `multipart` | `file` | `org.springframework.web.multipart.MultipartFile` | 是 | - |  |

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
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（33 处） |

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
      "type": "integer"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端技能考试考生批量导入接口（POST /admin/skillExam/candidate/import）。接口校验考试批次与报名配置后解析上传的 Excel 考生数据，组装为免费、已支付状态的代报名请求并调用 SignUpRegistrationServiceImpl#batchSignUpByAdmin 在事务内完成用户建档/更新、报名申请与人员/参会记录、费用与支付通知、发票记录及表单答案落库，随后在事务外按报名成功记录幂等批量插入技能考试考生拓展记录（xhy_skill_exam_user），最终返回导入人数。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（接口请求入口） | 接收管理端请求，经认证鉴权、请求体缓存、签名防重放过滤器及 @RequestShId/@RequestParam/@RequestPart 参数绑定后，调用 skillExamService.importCandidates(shId, examId, file) | AdminSkillExamController#candidateImport, SkillExamServiceImpl#importCandidates | 进入业务编排方法，缺失参数或租户注入失败时返回 businessCode 443/445/426 | `xhy-api/src/main/java/com/shy/admin/controller/AdminSkillExamController.java#L170-L176` |
| 2 | 无条件（进入 importCandidates 后首先执行）；其中 type == SignUpTypeEnum.ACTIVITY.getType() 时读 xhy_activity，type == SignUpTypeEnum.TRAINING.getType() 或 EXAM 时读 xhy_point_relation，signUpInfo.getCertId() != null 或 getNeedCertId() != null 时读 zp_cert | 调用 getExamDetail(examId, shId) 查询考试批次与关联的技能认证报名配置，并在内部对不同报名类型与证书 ID 执行条件读取 | xhy_skill_exam, xhy_sign_up_info, xhy_activity, xhy_point_relation, zp_cert | 获取 XhySkillExam 及 XhySignUpInfo；若考试批次或报名配置不存在则抛出 ValidateException（businessCode 447） | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L988-L989`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L171-L181`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L77-L111`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L38`, `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L583`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L249` |
| 3 | 无条件（考试批次及报名配置校验通过后执行） | 调用 signUpUserService.importSignUpInfo(shId, examId, SignUpTypeEnum.SKILL_CERTIFICATION.getType(), file) 校验报名配置并通过 EasyExcel 读取解析上传的 Excel 文件 | xhy_sign_up_info, EasyExcel / SignUpUserImportListener | 生成 List<SignUpUserImportVo>；若报名配置为空或未解析到有效考生数据（CollUtil.isEmpty(importVos)），抛出 ValidateException（businessCode 447） | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L991-L993`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L719-L722`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2892-L2905`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L452-L453` |
| 4 | 无条件（解析到有效考生数据后执行） | 调用 convertImportVosToSignUpUsers 转换考生数据为 XhySignUpUser 列表，抽取 fieldProperty="admissionNo" 的准考证号，并组装免费代报名参数 SignUpByAdminVo（hasPayed=true、recoverExist=true、mergeOrder=false、cost=0、notifyAttendees=false） | SkillExamServiceImpl#convertImportVosToSignUpUsers, SkillExamServiceImpl#extractAdmissionNo | 构建代报名人员列表及 VO；若任一行缺失用户信息（user == null），抛出 ValidateException("导入数据缺少用户信息！")（businessCode 447） | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L995-L1005`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1069-L1111` |
| 5 | 无条件（进入 batchSignUpAndEnsureExamUsers 后执行）；其中 xhy_global_config、zp_cert、zp_member_cert、xhy_cert_audit、zp_pay_invoice_setting、xhy_voucher、zp_chamber_discount、zp_training_course、zp_examination、xhy_continue_education、zp_activity_tag、zp_cert_page、zp_cert_page_content、zp_expert_info、xhy_company、xhy_member_user、xhy_member_offer 等仅在各自静态条件分支满足时触发读取 | 调用 signUpUserService.batchSignUpByAdmin(vo) 开启事务（@Transactional）读取报名配置、已有报名记录、表单字段配置、费用与会员/折扣/证书等信息并完成前置业务校验 | xhy_sign_up_info, xhy_sign_up_user, xhy_sign_up_request, zp_pay_notify, xhy_form_field, xhy_global_form_config, xhy_sign_up_fee, xhy_fee_type, xhy_member, xhy_company_employee_permission, xhy_user | 准备代报名落库上下文；若存在重复手机号/身份证、已报名冲突、不支持的票种或配置不匹配等情况，抛出 ValidateException 或 BizException 并回滚事务 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1058-L1059`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L618-L621`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1317-L1491`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1954`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFormServiceImpl.java#L393`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpPayQuerySupport.java#L143`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyQueryServiceImpl.java#L56`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L219` |
| 6 | 仅在 user == null 时触发插入或更新 xhy_user（L836 if (user == null)）；仅在 StringUtils.isBlank(user.getPassword()) 时触发更新 xhy_user（L454）；仅在 !updates.isEmpty() 时触发批量更新 xhy_user（L525） | 创建或更新关联的用户主表记录 | xhy_user | 完成 xhy_user 的新建或缺失字段/密码补全 | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L453`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L577`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/UserPoolFormSupport.java#L348`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L526` |
| 7 | 仅在 !addRequest.isEmpty() 时批量插入 xhy_sign_up_request（L477）；仅在 !requestList.isEmpty() 时批量更新 xhy_sign_up_request（L161）；仅在 !userList.isEmpty() 时批量插入 xhy_sign_up_user（L219），并在更新路径批量更新 xhy_sign_up_user；插入 xhy_user_attend 并仅在 !updates.isEmpty() 时批量更新 xhy_user_attend（L91） | 在代报名事务内写入或更新报名申请、报名人员及参会记录 | xhy_sign_up_request, xhy_sign_up_user, xhy_user_attend | 完成报名申请、报名人员及参会主记录的持久化 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L478`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L162`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L228`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L171`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L381`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendRegistrationWriteSupport.java#L92` |
| 8 | 仅在 !userFeeList.isEmpty()（L1590）或 !existIds.isEmpty()（L1807）时插入或更新 xhy_sign_user_fee；仅在 !requestFees.isEmpty()（L680）或 !existReqIds.isEmpty()（L1810）时插入或更新 xhy_sign_request_fee；仅在 payNotify.getId() == null / else（L183）、!existPayIds.isEmpty()（L1814）或 !payNotifies.isEmpty()（L1231）时写 zp_pay_notify；仅在 vo.getInvoiceRecord() != null（L1643）时插入 zp_invoice_record | 在代报名事务内按条件写入或更新报名费用、支付通知及开票记录 | xhy_sign_user_fee, xhy_sign_request_fee, zp_pay_notify, zp_invoice_record | 完成报名费用、支付通知及发票相关记录的落库 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1591`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1825`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L681`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L700`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L184`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L186`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1226`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1232`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L89` |
| 9 | 无条件执行表单批量写与事件发布（SignUpSceneEvent、TrainingStudentChangedEvent、ActivityUserScanCodeBatchEvent、Redis sSet）；仅在 exist.containsKey(entry.getKey())（L3254）或 exist == null / else（L3738）时触发对应单条/条件更新或插入 xhy_form_answer；仅在 diff < 0（L1294）或 diff != 0（L1304）时校验并增减 Redis 选项计数；仅在 !messageList.isEmpty()（L1511）或 updateUserInfo（L3260）时发布对应推送/同步事件 | 保存或更新表单答案、维护 Redis 选项计数与证书颁发队列，并发布领域事件 | xhy_form_answer, Redis, ApplicationEventPublisher / SpringUtil | 完成表单答案落库、Redis 选项库存校验/计数变更、证书队列投递及 Spring 事件发布 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3742`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3749`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295-L1296`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCertServiceImpl.java#L247`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1683`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1707`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1754`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1514`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5221` |
| 10 | 无条件（batchSignUpByAdmin 成功后且 vo.getSignUpUserList() 与 registrationStatus==1 人员及 signUserIds 均非空时进入）；仅在 CollUtil.isNotEmpty(toInsert) 时触发批量 INSERT xhy_skill_exam_user（L2516） | 筛选 registrationStatus == 1 的报名成功人员，调用 ensureExamUsersForSignUsers 查询已存在的 xhy_skill_exam_user 做幂等判重，并为缺失的考生构建 XhySkillExamUser（含准考证号 admissionNo）批量插入 xhy_skill_exam_user | xhy_skill_exam_user | 幂等写入技能考试考生拓展记录，生成主键时若时钟回拨会抛 RuntimeException | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1060-L1066`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2474-L2519`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2493`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2517` |
| 11 | 无条件（上述导入与考生建档流程全部完成后执行） | 返回导入考生数量 signUpUsers.size()，由 Controller 封装为 ResponseUtil.ok(...) 响应 | AdminSkillExamController#candidateImport | 返回 HTTP 200，businessCode 0，data 为导入的考生人数 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1007`, `xhy-api/src/main/java/com/shy/admin/controller/AdminSkillExamController.java#L175` |

### 5.2 副作用汇总

- **db_write** `xhy_user`：仅在 user == null 时插入新用户或更新已有用户，仅在 StringUtils.isBlank(user.getPassword()) 时补充密码，以及在 !updates.isEmpty() 时批量更新用户缺失字段（`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L453`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L577`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/UserPoolFormSupport.java#L348`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L526`）
- **db_write** `xhy_sign_up_request`：在 !addRequest.isEmpty() 时批量插入报名申请，在 !requestList.isEmpty() 时批量更新报名申请（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L478`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L162`）
- **db_write** `xhy_sign_up_user`：在 !userList.isEmpty() 时批量插入报名人员记录，并在相应更新路径批量更新报名人员记录（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L228`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L171`）
- **db_write** `xhy_user_attend`：批量插入参会人员记录，并在 !updates.isEmpty() 时批量更新参会记录（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L381`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendRegistrationWriteSupport.java#L92`）
- **db_write** `xhy_sign_user_fee`：在 !userFeeList.isEmpty() 时批量插入人员费用明细，在 !existIds.isEmpty() 时按条件更新人员费用明细（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1591`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1825`）
- **db_write** `xhy_sign_request_fee`：在 !requestFees.isEmpty() 时批量插入订单费用明细，在 !existReqIds.isEmpty() 时按条件更新订单费用明细（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L681`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L700`）
- **db_write** `zp_pay_notify`：按 payNotify.getId() == null 分支插入或更新支付通知单；在 !existPayIds.isEmpty() 时按条件更新；在 !payNotifies.isEmpty() 时批量插入支付通知单（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L184`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L186`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1226`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1232`）
- **db_write** `zp_invoice_record`：仅在 vo.getInvoiceRecord() != null 时插入发票申请/记录（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L89`）
- **db_write** `xhy_form_answer`：批量插入或更新自定义表单答案，并按 exist.containsKey(entry.getKey()) / exist == null 分支执行单条或条件更新/插入（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3742`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3749`）
- **db_write** `xhy_skill_exam_user`：在 batchSignUpByAdmin 成功且注册人员存在未建档的 signUserId 时（L2516 if (CollUtil.isNotEmpty(toInsert))），批量插入技能考试考生拓展记录（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2516-L2518`）
- **redis_write** `Redis (表单选项计数 / Constants.SIGN_CERT_AWARD)`：仅在 diff != 0 时通过 redisUtil.incr(key, diff) 调整表单选项计数；另通过 redisUtil.sSet(Constants.SIGN_CERT_AWARD, signUpUserId) 将报名人员 ID 写入证书颁发 Redis 集合（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCertServiceImpl.java#L247`）
- **spring_event** `ApplicationEventPublisher / SpringUtil.publishEvent`：发布报名场景事件 SignUpSceneEvent、培训学员变更事件 TrainingStudentChangedEvent、活动扫码批次事件 ActivityUserScanCodeBatchEvent；在 !messageList.isEmpty() 时发布 SignUpAdminBatchPushEvent；在 updateUserInfo 时发布 UserPersonInfoSyncEvent（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1683`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1707`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1754`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1514`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5221`）

### 5.3 边界条件与异常分支

- 请求缺少必填参数（如 examId 或 file）或参数类型转换/绑定失败 → 框架全局异常处理器返回 HTTP 200，businessCode 443（缺少必填请求参数）或 445（类型转换/校验失败）（`xhy-api/src/main/java/com/shy/admin/controller/AdminSkillExamController.java#L172-L174`）
- 未通过管理端登录态/租户上下文注入校验（@RequestShId required=true） → 抛出 NoAuthorityException，返回 HTTP 200、businessCode 426（`xhy-api/src/main/java/com/shy/admin/controller/AdminSkillExamController.java#L172`）
- 查询考试批次为空（exam == null）或报名配置为空（signUpInfo == null） → 抛出 ValidateException（"未找到考试批次！" / "参数错误-223" / "未找到报名配置！" / "未找到报名配置信息！"），返回 HTTP 200、businessCode 447（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L175-L178`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L82-L83`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L453`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2895`）
- Excel 解析结果为空（CollUtil.isEmpty(importVos)）或行中缺少用户信息（user == null） → 抛出 ValidateException（"未解析到有效考生数据！" / "导入数据缺少用户信息！"），返回 HTTP 200、businessCode 447（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L993`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1076`）
- 代报名链路上报业务校验失败（如重复手机号/身份证、已有报名/已支付/属于多人订单、报名事项不属于当前协会、发票校验失败、Redis 表单选项库存不足等） → 抛出 ValidateException，触发 batchSignUpByAdmin 事务回滚，返回 HTTP 200、businessCode 447（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L903`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L985`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1334`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1409`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1414`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L129`）
- 票种已删除、下线或不存在（fee == null || Boolean.TRUE.equals(fee.getDeleted()) / Boolean.FALSE.equals(fee.getOnline()) / signUpFee == null） → 抛出 BizException，返回 HTTP 200（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L1262-L1266`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L1549-L1550`）
- 生成分布式主键时系统时钟回拨（nowTime < lastStamp） → 抛出 RuntimeException("Clock moved backwards. Refusing to generate id")（`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L102-L103`）

### 5.4 静态不可判定 / 待核实项

- 源码切片仅保留前 24/300 个方法且调用闭包在 300 处截断（仍有 14 个下游方法未展开），SignUpRegistrationServiceImpl#batchSignUpByAdmin 及表单/费用/订单/用户等下层方法的逐行源码实现未完整展开，其内部操作顺序与部分写表外层精确分支条件仅依据 staticFacts 归纳。
- 动态 SQL（如 XhySignUpFeeMapper.xml、XhyMemberMapper.xml、XhyCompanyMapper.xml、XhyFormAnswerMapper.xml、XhyMemberUserMapper.xml 中的 foreach/if/trim）的运行时拼接结果及外部事件监听器（SignUpSceneEvent 等）的后续异步/同步副作用无法仅从当前切片静态判定。
- SignUpUserImportListener 在 EasyExcel 解析过程中的逐行校验细节与读库触发顺序未在源码切片中展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_skill_exam` | 无条件 | `skillExamMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L175` |
| `read` (SELECT) | `xhy_sign_up_info` | 无条件 | `signUpInfoMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L81` |
| `read` (SELECT) | `xhy_skill_exam_user` | 无条件 | `skillExamUserMapper.selectByExample(existExample)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2493` |
| `write` (DML) | `xhy_skill_exam_user` | L2516 if (CollUtil.isNotEmpty(toInsert)) | `skillExamUserMapper.batchInsertSelectiveWithoutGeneratedKeys(toInsert)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2517` |
| `read` (SELECT) | `xhy_activity` | L86 if (type == SignUpTypeEnum.ACTIVITY.getType()) | `activityMapper.selectByPrimaryKey(activityId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L38` |
| `read` (SELECT) | `xhy_point_relation` | L90 if (type == SignUpTypeEnum.TRAINING.getType()) | `pointRelationMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L583` |
| `read` (SELECT) | `xhy_sign_up_info` | 无条件 | `signUpInfoMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L452` |
| `read` (SELECT) | `xhy_sign_up_info` | 无条件 | `signUpInfoMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L61` |
| `read` (SELECT) | `xhy_global_config` | L1358 if (Boolean.TRUE.equals(signUpByAdminVo.getHasPayed()) && totalFee.compareTo(BigDecimal.ZERO) > 0 && Str...) | `globalConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L58` |
| `read` (SELECT) | `zp_cert` | L1380 if (finalActivityType != null && signUpInfo.getCertId() != null && (finalActivityType == 2 \|\| finalActiv...) | `certMapper.selectByPrimaryKey(certId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L967` |
| `read` (SELECT) | `zp_member_cert` | L1380 if (finalActivityType != null && signUpInfo.getCertId() != null && (finalActivityType == 2 \|\| finalActiv...) | `memberCertMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L978` |
| `read` (SELECT) | `xhy_sign_up_user` | 无条件 | `signUpUserMapper.selectByExample(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1954` |
| `read` (SELECT) | `xhy_sign_up_user` | 无条件 | `signUpUserMapper.selectByExample(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFormServiceImpl.java#L393` |
| `write` (DML) | `xhy_sign_user_fee` | L1590 if (!userFeeList.isEmpty()) | `signUserFeeMapper.batchInsertSelectiveWithoutGeneratedKeys(userFeeList)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1591` |
| `write` (DML) | `xhy_sign_up_request` | L161 if (!requestList.isEmpty()) | `requestMapper.batchUpdateSelective(requestList)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L162` |
| `read` (SELECT) | `zp_cert` | L102 if (signUpInfo.getCertId() != null) | `certMapper.selectByPrimaryKey(certId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L249` |
| `read` (SELECT) | `xhy_cert_audit` | L1380 if (finalActivityType != null && signUpInfo.getCertId() != null && (finalActivityType == 2 \|\| finalActiv...) | `certAuditMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertAuditServiceImpl.java#L77` |
| `write` (DML) | `xhy_sign_up_request` | L477 if (!addRequest.isEmpty()) | `requestMapper.batchInsertSelectiveWithoutGeneratedKeys(addRequest)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L478` |
| `write` (DML) | `xhy_sign_up_user` | L219 if (!userList.isEmpty()) | `signUpUserMapper.batchInsertSelectiveWithoutGeneratedKeys(userList)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L228` |
| `read` (SELECT) | `zp_pay_notify` | 无条件 | `payNotifyMapper.selectByExample(example)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyQueryServiceImpl.java#L56` |
| `write` (DML) | `xhy_sign_up_user` | 无条件 | `signUpUserMapper.batchUpdateSelective(needUpdates)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L171` |
| `write` (DML) | `xhy_user_attend` | L91 if (!updates.isEmpty()) | `userAttendMapper.batchUpdateSelective(updates)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendRegistrationWriteSupport.java#L92` |
| `write` (DML) | `xhy_sign_user_fee` | L1807 if (!existIds.isEmpty()) | `signUserFeeMapper.updateByExampleSelective(userFee,example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1825` |
| `write` (DML) | `xhy_sign_request_fee` | L1810 if (!existReqIds.isEmpty()) | `requestFeeMapper.updateByExampleSelective(requestFee,example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L700` |
| `write` (DML) | `zp_pay_notify` | L1231 if (!payNotifies.isEmpty()) | `payNotifyMapper.batchInsertSelectiveWithReturnId(payNotifies)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1232` |
| `write` (DML) | `xhy_sign_request_fee` | L680 if (!requestFees.isEmpty()) | `requestFeeMapper.batchInsertSelectiveWithoutGeneratedKeys(requestFees)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L681` |
| `write` (DML) | `xhy_user` | L525 if (!updates.isEmpty()) | `userMapper.batchUpdateSelective(updates)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L526` |
| `read` (SELECT) | `xhy_form_field` | L1380 if (finalActivityType != null && signUpInfo.getCertId() != null && (finalActivityType == 2 \|\| finalActiv...) | `fieldMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L106` |
| `read` (SELECT) | `xhy_sign_up_request` | 无条件 | `requestMapper.selectByExample(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpPayQuerySupport.java#L143` |
| `write` (DML) | `zp_pay_notify` | L183 if (payNotify.getId() == null) | `payNotifyMapper.insertSelective(payNotify)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L184` |
| `write` (DML) | `zp_pay_notify` | L183 else !(payNotify.getId() == null) | `payNotifyMapper.updateByPrimaryKeySelective(payNotify)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L186` |
| `read` (SELECT) | `xhy_sign_up_info` | L219 if (!userList.isEmpty()) | `signUpInfoMapper.selectByExample(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L136` |
| `write` (DML) | `zp_invoice_record` | L1643 if (vo.getInvoiceRecord() != null) | `invoiceRecordMapper.insertSelective(record)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L89` |
| `write` (DML) | `xhy_form_answer` | 无条件 | `answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456` |
| `write` (DML) | `xhy_form_answer` | 无条件 | `answerMapper.batchUpdateSelective(updateList)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_sign_up_info` | L443 if (!changedCompanies.isEmpty()) | `signUpInfoMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpInfoQuerySupport.java#L28` |
| `read` (SELECT) | `xhy_user_attend` | L443 if (!changedCompanies.isEmpty()) | `userAttendMapper.selectByExample(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendRegistrationWriteSupport.java#L126` |
| `write` (DML) | `zp_pay_notify` | L1814 if (!existPayIds.isEmpty()) | `payNotifyMapper.updateByExampleSelective(payNotify,example)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1226` |
| `read` (SELECT) | `zp_pay_invoice_setting` | L1458 if (signUpByAdminVo.getInvoiceRecord() != null) | `settingMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayInvoiceSettingServiceImpl.java#L50` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(CollUtil.isEmpty(importVos),"未解析到有效考生数据！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L993` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(exam == null,"未找到考试批次！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L176` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(signUpInfo == null,"未找到报名配置！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L178` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(user == null,"导入数据缺少用户信息！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1076` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L82 if (signUpInfo == null) | `new ValidateException("参数错误-223")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L83` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(signUpInfo == null,"未找到报名配置信息！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2895` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(signUpInfo == null,"未找到报名配置！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L453` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1322 if (CollUtil.isEmpty(impList)) | `new ValidateException("请传入报名人员信息！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1323` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1331 if (signUpInfo == null) | `new ValidateException("请先选择需要代报名的事项！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1332` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!Objects.equals(shId,signUpInfo.getShId()),"报名配置不属于当前协会！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1334` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1358 if (Boolean.TRUE.equals(signUpByAdminVo.getHasPayed()) && totalFee.compareTo(BigDecimal.ZERO) > 0 && Str...) | `AssertUtils.error(payTicketConfig != null && Boolean.TRUE.equals(payTicketConfig.getAdminPayTicketMust()),"请先上传支付凭证")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1361` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1393 if (signUpByAdminVo.getMergeOrder() && impList.size() > 1) | `new ValidateException("提交人员中{}已有报名信息，无法合并订单！",e.getUsername())` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1395` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1408 if (request != null && request.getBuyNum() > 1) | `new ValidateException("导入失败，提交人员中{}已属于另外一条多人报名订单！",e.getUsername())` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1409` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1413 if (payNotify.getPayStatus() == 1) | `new ValidateException("提交失败，提交人员中{}已支付报名费用！",e.getUsername())` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1414` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `new ValidateException("请升级小程序版本！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2688` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L219 if (!userList.isEmpty()) | `AssertUtils.error(info == null,"报名配置不存在！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L225` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L267 if (Objects.equals(info.getType(),SignUpTypeEnum.ACTIVITY.getType())) | `AssertUtils.error(activity == null,"活动不存在！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L269` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `new ValidateException("手机号/身份证不能为空")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L903` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `new ValidateException("提交的信息中存在重复手机号/身份证：{}",StringUtils.isNotBlank(e.getValue().get(0).getMobile()) ? e.getValue().get(0).getMobile() : e.getValue().get(0).get...` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L985` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L92 if (names.size() > 1 && StringUtils.isNotBlank(selected)) | `AssertUtils.error(!names.contains(selected),"开票项目名称不正确")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/util/InvoiceNameUtils.java#L93` |
| `com.shy.common.exception.BizException` | `-` | L1262 if (fee == null \|\| Boolean.TRUE.equals(fee.getDeleted())) | `new BizException("所选票种已删除，请重新选择！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L1263` |
| `com.shy.common.exception.BizException` | `-` | L1265 if (Boolean.FALSE.equals(fee.getOnline())) | `new BizException("所选票种已下线，请重新选择！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L1266` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!Objects.equals(fee.getShId(),shId) \|\| !Objects.equals(fee.getSuId(),suId),"所选票种不属于当前报名事项！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L487` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(loginUser != null && !Objects.equals(loginUser.getShId(),shId),"登录用户不属于当前协会！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L586` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L128 if (CollUtil.isEmpty(businessInfos)) | `new ValidateException("发票信息保存失败，无效的税号！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L129` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L133 if (businessInfo == null) | `new ValidateException("发票信息保存失败，发票抬头错误！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L134` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1294 if (diff < 0) | `AssertUtils.error(count == null \|\| Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L532 if (count++ > 5) | `new ValidateException("生成订单号失败！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L533` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L914 if (signUpUser.getFormAnswers() != null && CollUtil.isNotEmpty(signUpUser.getFormAnswers().getAnswers())) | `new ValidateException(message)` | `xhy-common/src/main/java/com/shy/common/util/FunctionUtils.java#L20` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1318`), `@DataSource` (`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L290`), `@Transactional` (`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFormServiceImpl.java#L384`), `@DataSource` (`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L296`), `@Transactional` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3582`), `@Transactional` (`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L545`), `@Transactional` (`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L486`), `@DataSource` (`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L303`), `@Transactional` (`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L86`), `@Transactional` (`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L445`), `@DataSource` (`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L522`), `@Transactional` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3230`)
- **事件 / Redis / MQ 交互**：`publishEvent` (`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1754`); `publishEvent` (`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1707`); `publishEvent` (`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1514`); `publishEvent` (`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1683`); `sSet` (`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCertServiceImpl.java#L247`); `opsForSet` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L437`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L441`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L441`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295`); `incr` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`)

**静态分析诊断与截断提示**：

- `[WARNING] CLOSURE_TRUNCATED`：方法调用闭包达到上限 300，仍有 16 个下游方法未展开，DB/Feign/异常可能不完整。
- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/300 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminSkillExamController#candidateImport(java.lang.Integer,java.lang.Long,org.springframework.web.multipart.MultipartFile)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminSkillExamController.java#L170-L176`
- `[L1 service]` `com.shy.db.service.impl.SkillExamServiceImpl#importCandidates(java.lang.Integer,java.lang.Long,org.springframework.web.multipart.MultipartFile)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L981-L1008`
- `[L2 service]` `com.shy.db.service.impl.SkillExamServiceImpl#getExamDetail(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L171-L181`
- `[L2 service]` `com.shy.db.service.impl.SignUpUserServiceImpl#importSignUpInfo(java.lang.Integer,java.lang.Long,java.lang.Integer,org.springframework.web.multipart.MultipartFile)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L719-L722`
- `[L2 service]` `com.shy.db.service.impl.SkillExamServiceImpl#convertImportVosToSignUpUsers(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1069-L1096`
- `[L2 service]` `com.shy.db.service.impl.SkillExamServiceImpl#batchSignUpAndEnsureExamUsers(java.lang.Integer,java.lang.Long,com.shy.db.vo.SignUpByAdminVo)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1055-L1067`
- `[L3 service]` `com.shy.db.service.impl.SignUpInfoServiceImpl#getSignUpInfoBySubjectIdAndType(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L73-L111`
- `[L3 service]` `com.shy.db.service.impl.SignUpRegistrationServiceImpl#importSignUpInfo(java.lang.Integer,java.lang.Long,java.lang.Integer,org.springframework.web.multipart.MultipartFile)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2892-L2905`
- `[L3 service]` `com.shy.db.service.impl.SkillExamServiceImpl#extractAdmissionNo(java.util.List)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1098-L1111`
- `[L3 service]` `com.shy.db.service.impl.SignUpUserServiceImpl#batchSignUpByAdmin(com.shy.db.vo.SignUpByAdminVo)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L618-L621`
- `[L3 service]` `com.shy.db.service.impl.SkillExamServiceImpl#ensureExamUsersForSignUsers(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2474-L2519`
- `[L4 component]` `com.shy.db.spi.activity.ActivitySignUpReadSpiImpl#getSignUpInfo(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L35-L40`（条件：`L86 if (type == SignUpTypeEnum.ACTIVITY.getType())`）
- `[L4 other]` `com.shy.db.spi.activity.ActivitySignUpBo#getActivityType()` → `xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L51-L53`（条件：`L86 if (type == SignUpTypeEnum.ACTIVITY.getType())`）
- `[L4 other]` `com.shy.db.spi.activity.ActivitySignUpBo#getAuditStatus()` → `xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L55-L57`（条件：`L86 if (type == SignUpTypeEnum.ACTIVITY.getType())`）
- `[L4 service]` `com.shy.db.service.impl.UserPointServiceImpl#findBySubjectId(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L578-L584`（条件：`L90 if (type == SignUpTypeEnum.TRAINING.getType())`）
- `[L4 service]` `com.shy.db.service.impl.CertServiceImpl#getCertById(java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L463-L466`（条件：`L102 if (signUpInfo.getCertId() != null)`）
- `[L4 service]` `com.shy.db.service.impl.SignUpInfoServiceImpl#getSignUpInfoBySubjectIdAndShId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L446-L455`
- `[L4 service]` `com.shy.db.service.impl.SignUpRegistrationServiceImpl#batchSignUpByAdmin(com.shy.db.vo.SignUpByAdminVo)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1317-L1491`
- `[L4 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`
- `[L5 component]` `com.shy.db.spi.activity.ActivitySignUpReadSpiImpl#toBo(com.shy.db.entity.XhyActivity)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L94-L113`（条件：`L86 if (type == SignUpTypeEnum.ACTIVITY.getType())`）
- `[L5 service]` `com.shy.db.service.impl.CertTemplateServiceImpl#getCertById(java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L242-L245`（条件：`L102 if (signUpInfo.getCertId() != null)`）
- `[L5 service]` `com.shy.db.service.impl.SignUpInfoServiceImpl#getSignUpInfoById(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L59-L62`
- `[L5 service]` `com.shy.db.service.impl.SignUpRegistrationServiceImpl#linkRegistrationUsers(java.util.List,com.shy.db.entity.XhySignUpInfo)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L798-L803`
- `[L5 other]` `com.shy.db.spi.activity.ActivitySignUpBo#getBranchId()` → `xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L63-L65`（条件：`L1340 if (signUpInfo.getType() == 1)`）
