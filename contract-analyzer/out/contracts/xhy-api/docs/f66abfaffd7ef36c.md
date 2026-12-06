# `POST /admin/continueEducation/createExamination` — 创建考试

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `f66abfaffd7ef36c` |
| 声明路径模板 | `/admin/continueEducation/createExamination` |
| 解析后路径 | `/admin/continueEducation/createExamination` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminContinueEducationController#createExamination(com.shy.db.entity.ZpExamination)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminContinueEducationController.java#L183-L189` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：56） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 80 | `bodyRewrite` | `tenant.body-sh-id-rewrite` | 在 com.shy.admin.controller 与 com.shy.minaAdmin.controller 下，对实现 TenantShIdBody 的非空 @RequestBody 对象（未标 @KeepBodyShId），于参数校验前强制调用 setShId(AuthContext.current().requireShId()) 用当前登录租户覆盖请求体中的 shId；调用方传入的 shId 将被忽略，无租户登录态（含平台/超管身份 shId<=0/null）直接返回 426。 改写字段: `shId` |
| 90 | `other` | `aop.log-info-init` | 在匹配控制器方法执行前将客户端 IP（IpUtil.getClientIp()）写入 SLF4J MDC 的 ip 键，方法结束（含异常）后清空整个线程 MDC；不拦截请求，不修改请求或响应。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 95 | `other` | `mybatis.datasource-rw-routing` | 在 xhy-api、xhy-super-admin、xhy-open-api 调用 com.shy..*.service.* 公有方法时，按 @DataSource 注解与方法名前缀自动将当前线程数据库查询路由到主库（WRITE）或只读从库（READ），调用结束或抛异常时清理 ThreadLocal；读接口若命中从库可能存在主从复制延迟。 |
| 100 | `idempotent` | `aop.idempotent` | 执行期间通过 Redis SETNX 实现并发互斥；抢锁失败立即拒绝，方法执行完毕（无论正常返回还是抛出异常）在 finally 中立即删除 Redis 锁键，不做完成后冷却窗口。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `body` | `examination` | `com.shy.db.entity.ZpExamination` | 是 | - |  |

#### 请求对象展开：`examination` (`com.shy.db.entity.ZpExamination`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `id` | `java.lang.Long` | 是 | NotNull |  |
| `shId` | `java.lang.Integer` | 否 | - |  |
| `type` | `java.lang.Integer` | 否 | - | 考试类型 1 正常考试  2 知识竞赛的考试 3每日答题 4 培训的考试 5 继续教育考试 |
| `title` | `java.lang.String` | 是 | NotBlank |  |
| `thumbImg` | `java.lang.String` | 否 | - | 考试配图（列表展示） |
| `description` | `java.lang.String` | 否 | - |  |
| `questionnaireId` | `java.lang.String` | 否 | - | 正式考试抽题的题库id，多个题库逗号分隔 |
| `formalBankMode` | `java.lang.Integer` | 否 | - | 正式考试抽题方式：0 不限题库统一抽题（默认），1 各题库分开抽题 |
| `simulationQuestionnaire` | `java.lang.String` | 否 | - | 模拟考试抽题的题库id，多个题库逗号分隔 |
| `simulationBankMode` | `java.lang.Integer` | 否 | - | 模拟考试抽题方式：0 不限题库统一抽题（默认），1 各题库分开抽题 |
| `sourceType` | `java.lang.Integer` | 否 | - | 题目来源：0 题库（每位考生考试时随机抽题，默认），1 试卷（固定题目，所有考生一致） |
| `paperId` | `java.lang.Long` | 否 | - | 正式考试关联的试卷id（source_type=1 时生效） |
| `simulationPaperId` | `java.lang.Long` | 否 | - | 模拟考试关联的试卷id（source_type=1 时生效） |
| `simulationPaperIds` | `java.util.List<java.lang.Long>` | 否 | - | 模拟考试可选试卷，按配置顺序保存；旧数据为空时沿用单卷配置。 |
| `rankRegion` | `java.lang.Integer` | 否 | - | 统计排行区域，类型为每日答题时使用 |
| `exerciseId` | `java.lang.Long` | 否 | - | 练习id |
| `resitEnable` | `java.lang.Boolean` | 否 | - | 是否允许补考 |
| `fullCredit` | `java.lang.Integer` | 是 | NotNull |  |
| `passCredit` | `java.lang.Integer` | 否 | - |  |
| `simulationLimit` | `java.lang.Integer` | 否 | - | 模拟考试限制 |
| `formalLimit` | `java.lang.Integer` | 否 | - | 正式考试限制 |
| `timeLimit` | `java.lang.Integer` | 否 | - | 考试限时，分钟 |
| `preventLeave` | `java.lang.Boolean` | 否 | - | 防切屏，默认关闭。开启后正式考试切屏或接听电话将自动交卷 |
| `signConfirm` | `java.lang.Boolean` | 否 | - | 正式考试成绩是否需要考生签名确认 |
| `bitSwitch` | `java.lang.Integer` | 否 | - | 考试开关 低1位模拟考 低2位正式考 |
| `deployType` | `java.lang.Integer` | 否 | - | 正式考试结果发布方式:-1: 永不发布0: 考完立即发布1: 考试时间为空 或者考试结束后发布 |
| `deployAnswer` | `java.lang.Integer` | 否 | - | 是否公布答案 |
| `createTime` | `java.util.Date` | 否 | - |  |
| `startTime` | `java.util.Date` | 否 | - |  |
| `endTime` | `java.util.Date` | 否 | - |  |
| `updateTime` | `java.util.Date` | 否 | - |  |
| `deleted` | `java.lang.Boolean` | 否 | - |  |
| `publishStatus` | `java.lang.Boolean` | 否 | - |  |
| `categoryId` | `java.lang.Long` | 否 | - | 分类id，关联classification表 |
| `examDelete` | `java.lang.Boolean` | 否 | - | true 有考试结果或者有人报名 不能删除 |
| `registerStatus` | `java.lang.Boolean` | 否 | - |  |
| `courseId` | `java.lang.Long` | 否 | - |  |
| `partakeNum` | `java.lang.Integer` | 否 | - |  |
| `questionNum` | `java.lang.Integer` | 否 | - |  |
| `registerCount` | `java.lang.Integer` | 否 | - |  |
| `passNum` | `java.lang.Integer` | 否 | - |  |
| `certId` | `java.lang.Integer` | 否 | - | 证书id |
| `memberFee` | `java.math.BigDecimal` | 否 | - | 考试费用，只用于小程序考试列表展示是否收费 |
| `noMemberFee` | `java.math.BigDecimal` | 否 | - |  |
| `signUpInfo` | `com.shy.db.entity.XhySignUpInfo` | 否 | - |  |
| `signUpInfo.id` | `java.lang.Long` | 否 | - |  |
| `signUpInfo.shId` | `java.lang.Integer` | 是 | NotNull |  |
| `signUpInfo.title` | `java.lang.String` | 否 | - | 报名事项 |
| `signUpInfo.feeDesc` | `java.lang.String` | 否 | - |  |
| `signUpInfo.feeRemark` | `java.lang.String` | 否 | - | 费用说明/备注（与 feeDesc 拆分：feeDesc 放金额文案，feeRemark 放说明详情） |
| `signUpInfo.divideDelayDay` | `java.lang.Integer` | 否 | - | 分账延迟天数 默认15 [0 - 90] |
| `signUpInfo.subjectId` | `java.lang.Long` | 否 | - | 1 活动 2 培训  3 考试 |
| `signUpInfo.type` | `java.lang.Integer` | 否 | - | 1 活动 2 培训  3 考试 4 展会 5 继续教育 |
| `signUpInfo.formId` | `java.lang.Long` | 否 | - | 报名表单id |
| `signUpInfo.expertForm` | `java.lang.Long` | 否 | - | 专家提交表单 |
| `signUpInfo.expertShow` | `java.lang.Boolean` | 否 | - | 是否展示专家 |
| `signUpInfo.expertCode` | `java.lang.String` | 否 | - | 专家提交码 |
| `signUpInfo.expertContractEnabled` | `java.lang.Boolean` | 否 | - | 专家提交表单后是否需要签署劳务合同 |
| `signUpInfo.expertInvoiceEnabled` | `java.lang.Boolean` | 否 | - | 专家提交表单后是否需要申请劳务发票代开 |
| `signUpInfo.blacklistTag` | `java.lang.Integer` | 否 | - | 报名黑名单标签 |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（29 处） |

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
      "type": [
        "string",
        "null"
      ],
      "x-javaType": "java.lang.Long",
      "x-jacksonRule": "CustomLongSerializer"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端创建继续教育考试：POST /admin/continueEducation/createExamination，@Idempotent 并发防重，需管理端 Bearer 令牌与请求签名。包装层强制 examination.type=5 后进入 @Transactional 的 createExamination：先校验考试开关、次数、结果公布、试卷/题库与时间，再按开关写 xhy_exercise 练习配置、写 zp_examination 主记录与按题型抽题设置 zp_examination_setting。type!=1 时提前返回，报名配置、积分关系与二维码事件仅独立考试路径可达。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 请求进入后执行 | @Idempotent 并发防重后以 @RequestBody @Validated(Create) 绑定 ZpExamination，ContinueEducationServiceImpl 先 examination.setType(5) 再调 examinationService.createExamination，控制器返回 ResponseUtil.ok(examination.getId()) | ZpExamination, ExaminationServiceImpl#createExamination | 重复提交被幂等锁拦截；本路由固定为非独立考试 type=5，成功返回考试 id（业务码 0） | `xhy-api/src/main/java/com/shy/admin/controller/AdminContinueEducationController.java#L183-L189`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ContinueEducationServiceImpl.java#L309-L313` |
| 2 | 无条件（进入 createExamination 后执行） | valid(examination) 依次 checkTitleExist（type!=1 直接跳过重名校验）、校验 bitSwitch 非空、正式/模拟开关下的次数/公布/试卷或题库与题目数量分值配置，以及开始结束时间先后 | ExaminationServiceImpl#valid | 任一校验失败抛 ValidateException，返回 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L1015`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L515-L571` |
| 3 | 仅在 L107 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0) 成立时触发，或仅在 L109 if (exerciseEnable.getOpenExercise() != null && exerciseEnable.getOpenExercise()) 成立时触发 | exerciseService.dealExercise 中：exerciseId 有效时 exerciseMapper.updateExerciseConfig(exerciseId,normalizedSource,questionnaireIds,joinPaperIds(paperIds),openOn) 更新已有练习配置；否则 openExercise=true 时 createExercise 后 exerciseMapper.insertSelective(exercise) 新增 xhy_exercise | xhy_exercise | 练习配置被更新或新增，并回填 exerciseId | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L103-L112`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L65` |
| 4 | 无条件（valid 与练习配置处理后执行） | 回填 createTime/updateTime、id=SequenceUtils.getLongSequence()、preventLeave/signConfirm 默认 false 后 examinationMapper.insertSelective(examination) 写 zp_examination | zp_examination | 考试主记录落库 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L1017-L1028` |
| 5 | 仅在 L1079 if (((examination.getBitSwitch() >> 1) & 1) == 1) 成立时触发 | saveExaminationSettings 对非固定试卷来源先 examinationSettingMapper.deleteByExample 清空 zp_examination_setting，再由 updateExaminationSetting 调 examinationSettingMapper.batchInsertSelective 重建正式/模拟抽题设置 | zp_examination_setting | 考试抽题设置先删后插，按题型数量与分值重建 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L1073-L1086`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L663` |
| 6 | 仅在 L1033 if (examination.getType() != 1) 成立时触发 | 非独立考试直接 return，跳过报名配置、积分关系与考试二维码事件发布 | xhy_sign_up_info, xhy_point_relation, WxCodeGenEvent | 本路由 type=5 恒命中，方法在此提前结束，事务提交后返回 examination.getId()（业务码 0） | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L1033-L1035`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ContinueEducationServiceImpl.java#L311-L312` |
| 7 | 仅在 L1033 if (examination.getType() != 1) 不成立（独立考试 type=1）时触发，且仅在 L1053 if (oldId != null) 成立时触发 | addSignUpInfo 走 formService.copyForm 复制原表单，pageMapper.batchInsertSelectiveWithoutGeneratedKeys(pageList) 写 xhy_form_page（L214 非空分支） | xhy_form_page | 复制场景下表单分页数据落库；createExamination 传 oldId=null 通常不触发 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L214-L215` |
| 8 | 仅在 L1033 if (examination.getType() != 1) 不成立（独立考试 type=1）时触发，且仅在 L1053 else !(oldId != null) 成立时触发 | formService.initForm 以 formMapper.insertSelective(form) 写 xhy_form、fieldMapper.batchInsertSelectiveWithoutGeneratedKeys 写 xhy_form_field（L207 非空分支），随后 signUpInfoMapper.insertSelective 写 xhy_sign_up_info，signUpFeeService.addFeeList 写 xhy_sign_up_fee（L77 非空分支） | xhy_form, xhy_sign_up_info, xhy_sign_up_fee | 报名表单、报名配置与费用落库，补考费以 feeType=-1 一并写入 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L205-L208`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L1056-L1059`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeWriteSupport.java#L86` |
| 9 | 仅在 L1033 if (examination.getType() != 1) 不成立（独立考试 type=1）时触发，内部按 pointRuleId 空值与关系存在性进入 L596、L607、L613 分支 | userPointService.addPointRelation(signUpInfo.getPointRuleId(), examination.getId(), EXAM)：pointRuleId 为空 clearPointRelation，关系为空 insertSelective，规则变更 updateByPrimaryKeySelective，均作用于 xhy_point_relation | xhy_point_relation | 考试积分关联被清理、新增或更新 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L1038`, `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L594-L618` |
| 10 | 仅在 L1033 if (examination.getType() != 1) 不成立（独立考试 type=1）时触发 | applicationContext.publishEvent(new WxCodeGenEvent(shId, WX_CODE_EXAMINATION, examination.getId()))，由监听器在事务提交后异步生成考试报名二维码 | WxCodeGenEvent | 事件在事务内发布、提交后异步处理，接口线程不等待二维码生成 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L1039-L1042` |

### 5.2 副作用汇总

- **db_write** `zp_examination`：examinationMapper.insertSelective(examination) 新增考试主记录（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L1028`）
- **db_write** `zp_examination_setting`：examinationSettingMapper.deleteByExample 清空旧设置（L663）后 examinationSettingMapper.batchInsertSelective 批量重建（L703），受 L1079 bitSwitch 正式考试开关控制（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L663`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L703`）
- **db_write** `xhy_exercise`：exerciseMapper.updateExerciseConfig（L107 exerciseId 有效分支）或 exerciseMapper.insertSelective(exercise)（L109 openExercise 分支）维护练习配置（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L65`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L73`）
- **db_write** `xhy_form`：formMapper.insertSelective(form) 新增报名表单（L1053 else 非复制分支）（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L166`）
- **db_write** `xhy_form_field`：fieldMapper.batchInsertSelectiveWithoutGeneratedKeys(fieldList) 批量新增表单字段（L207 非空分支）（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L208`）
- **db_write** `xhy_form_page`：pageMapper.batchInsertSelectiveWithoutGeneratedKeys(pageList) 批量新增表单分页（L214 非空分支，复制表单路径）（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L215`）
- **db_write** `xhy_sign_up_info`：signUpInfoMapper.insertSelective(signUpInfo) 新增考试报名配置（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L1059`）
- **db_write** `xhy_sign_up_fee`：feeMapper.batchInsertSelectiveWithoutGeneratedKeys(feeList) 批量新增报名费用与补考费（L77 非空分支）（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeWriteSupport.java#L86`）
- **db_write** `xhy_point_relation`：addPointRelation 按分支 pointRelationMapper.clearPointRelation(L597)/insertSelective(L612)/updateByPrimaryKeySelective(L615) 维护考试积分关联（`xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L594-L618`）
- **transaction** `ExaminationServiceImpl#createExamination`：@Transactional(rollbackFor=Exception.class) 包裹考试、练习配置、抽题设置及后续报名/积分写入与事件发布（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L1013`）
- **event** `WxCodeGenEvent`：applicationContext.publishEvent(new WxCodeGenEvent(shId, WX_CODE_EXAMINATION, examinationId)) 事务提交后异步生成考试报名二维码（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L1041`）

### 5.3 边界条件与异常分支

- bitSwitch 为空（未设置开启的考试类型） → 返回 HTTP 200、业务码 447，提示“请设置开启的考试类型！”（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L521`）
- 开启正式考试但 formalLimit 为空、为 0、大于 1000 或小于 -1 → 返回 HTTP 200、业务码 447，提示“请设置正确的考试次数！”（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L531-L534`）
- 开启正式考试但 deployType 为空 → 返回 HTTP 200、业务码 447，提示“请设置正确的考试结果公布！”（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L537`）
- 题目来源为固定试卷但 paperId 为空或 0 → 返回 HTTP 200、业务码 447，提示“请选择正式考试试卷！”（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L540`）
- 题目来源为题库随机抽题但 questionnaireId 或 formalSettings 为空 → 返回 HTTP 200、业务码 447，提示“请设置正式考试题库！”或“请设置正式考试题目数量和分值！”（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L542-L543`）
- 开启模拟考试但模拟试卷、模拟题库或模拟题目设置缺失 → 返回 HTTP 200、业务码 447，提示“请选择模拟考试试卷！”“请设置模拟考试题库！”等（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L548-L552`）
- 开始或结束时间缺失，或开始时间晚于结束时间 → 返回 HTTP 200、业务码 447，提示“请设置考试结束时间！”“请设置考试开始时间！”或“考试开始时间不得晚于结束时间！”（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L560-L568`）
- deployType=-1（不公布考试结果）却公布考试答案或开启签名确认 → 返回 HTTP 200、业务码 447，提示“不公布考试结果时不能公布考试答案！”或“不公布考试结果时不能开启签名确认！”（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L574-L577`）

### 5.4 静态不可判定 / 待核实项

- 包装层固定 type=5，L1033 命中非独立考试分支即返回；静态闭包收录的报名/积分/二维码事件在本路由是否可达未静态判定。
- validateResultPublicationSettings、updateExaminationSetting 等切片被截断，抽题设置重建的字段细节未逐行核对。
- ExerciseServiceImpl 的 createExercise/updateExercise 细节与 xhy_exercise 字段映射未静态确认。
- @Idempotent 的锁键、过期时间与并发重复提交时的返回码未在切片中体现。
- WxCodeGenEvent 由事务提交后监听器异步处理，二维码生成失败时的补偿与重试逻辑未静态确认。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `zp_examination` | 无条件 | `examinationMapper.insertSelective(examination)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L1028` |
| `write` (DML) | `xhy_sign_up_info` | 无条件 | `signUpInfoMapper.insertSelective(signUpInfo)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L1059` |
| `write` (DML) | `xhy_point_relation` | L607 if (relation == null) | `pointRelationMapper.insertSelective(relation)` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L612` |
| `write` (DML) | `xhy_point_relation` | L613 if (!relation.getPointRuleId().equals(pointRuleId)) | `pointRelationMapper.updateByPrimaryKeySelective(relation)` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L615` |
| `read` (SELECT) | `zp_examination` | 无条件 | `examinationMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L600` |
| `write` (UPDATE) | `xhy_exercise` | L107 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0) | `exerciseMapper.updateExerciseConfig(exerciseId,normalizedSource,questionnaireIds,joinPaperIds(paperIds),openOn)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L73` / XML `xhy-biz/xhy-biz-training/src/main/resources/com/shy/db/dao/XhyExerciseMapper.xml#L27-35` |
| `write` (DML) | `xhy_exercise` | L109 if (exerciseEnable.getOpenExercise() != null && exerciseEnable.getOpenExercise()) | `exerciseMapper.insertSelective(exercise)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L65` |
| `write` (DML) | `zp_examination_setting` | L1079 if (((examination.getBitSwitch() >> 1) & 1) == 1) | `examinationSettingMapper.deleteByExample(deleteExample)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L663` |
| `write` (UPDATE) | `xhy_point_relation` | L596 if (userPointEnum != null) | `pointRelationMapper.clearPointRelation(subjectId,userPointEnum.getAutoType())` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L597` / XML `xhy-biz/xhy-biz-point/src/main/resources/com/shy/db/dao/XhyPointRelationMapper.xml#L17-23` |
| `read` (SELECT) | `xhy_point_relation` | L603 else !(pointRuleId == null) | `pointRelationMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L583` |
| `read` (SELECT) | `zp_exam_paper` | L556 if (paperSource) | `examPaperMapper.selectByExample(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExamPaperServiceImpl.java#L111` |
| `read` (SELECT) | `zp_examination` | L1079 if (((examination.getBitSwitch() >> 1) & 1) == 1) | `examinationMapper.selectByPrimaryKey(examinationId)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L261` |
| `read` (SELECT) | `zp_questionnaire_questions` | L621 if (bankMode != null && bankMode == 1) | `questionsMapper.selectCountByExample(example)` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1775` |
| `write` (DML) | `zp_examination_setting` | L1079 if (((examination.getBitSwitch() >> 1) & 1) == 1) | `examinationSettingMapper.batchInsertSelective(examinationSetting)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L703` |
| `write` (DML) | `xhy_form` | L1053 else !(oldId != null) | `formMapper.insertSelective(form)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L166` |
| `write` (DML) | `xhy_form_field` | L207 if (!fieldList.isEmpty()) | `fieldMapper.batchInsertSelectiveWithoutGeneratedKeys(fieldList)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L208` |
| `write` (DML) | `xhy_sign_up_fee` | L77 if (feeList != null && !feeList.isEmpty()) | `feeMapper.batchInsertSelectiveWithoutGeneratedKeys(feeList)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeWriteSupport.java#L86` |
| `read` (SELECT) | `xhy_static_form_field` | L1053 else !(oldId != null) | `staticFormFieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L309` |
| `read` (SELECT) | `xhy_exercise` | L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0) | `exerciseMapper.selectByPrimaryKey(exerciseId)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L100` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(examination.getBitSwitch() == null,"请设置开启的考试类型！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L521` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L532 if (examination.getFormalLimit() == null \|\| examination.getFormalLimit() == 0 \|\| examination.getFormalLi...) | `new ValidateException("请设置正确的考试次数！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L534` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L531 if (((examination.getBitSwitch() >> 1) & 1) == 1) | `AssertUtils.error(examination.getDeployType() == null,"请设置正确的考试结果公布！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L537` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L539 if (paperSource) | `AssertUtils.error(examination.getPaperId() == null \|\| examination.getPaperId() == 0,"请选择正式考试试卷！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L540` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L539 else !(paperSource) | `AssertUtils.error(StringUtils.isBlank(examination.getQuestionnaireId()),"请设置正式考试题库！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L542` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L539 else !(paperSource) | `AssertUtils.error(CollUtil.isEmpty(examination.getFormalSettings()),"请设置正式考试题目数量和分值！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L543` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L548 if (paperSource) | `AssertUtils.error(examination.getSimulationPaperId() == null \|\| examination.getSimulationPaperId() == 0,"请选择模拟考试试卷！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L549` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L548 else !(paperSource) | `AssertUtils.error(StringUtils.isBlank(examination.getSimulationQuestionnaire()),"请设置模拟考试题库！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L551` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L548 else !(paperSource) | `AssertUtils.error(CollUtil.isEmpty(examination.getSimulationSettings()),"请设置模拟考试题目数量和分值！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L552` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L561 if (examination.getEndTime() == null) | `new ValidateException("请设置考试结束时间！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L562` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L564 if (examination.getStartTime() == null) | `new ValidateException("请设置考试开始时间！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L565` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L567 if (examination.getStartTime().after(examination.getEndTime())) | `new ValidateException("考试开始时间不得晚于结束时间！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L568` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(exist != null,"考试名称已存在！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L601` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(paperIds.isEmpty(),"请选择模拟考试试卷！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L335` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(paperIds.stream().anyMatch(id -> id == null \|\| id <= 0),"模拟试卷参数不合法！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L336` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L574 if (Objects.equals(examination.getDeployType(),-1)) | `AssertUtils.error(Objects.equals(examination.getDeployAnswer(),1),"不公布考试结果时不能公布考试答案！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L575` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L574 if (Objects.equals(examination.getDeployType(),-1)) | `AssertUtils.error(Boolean.TRUE.equals(examination.getSignConfirm()),"不公布考试结果时不能开启签名确认！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L577` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L531 if (((examination.getBitSwitch() >> 1) & 1) == 1) | `AssertUtils.error(Boolean.TRUE.equals(examination.getSignConfirm()) && !Objects.equals(examination.getDeployType(),0),"仅考完立即公布考试结果时才能开启签名确认！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L581` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L556 if (paperSource) | `AssertUtils.error(papers.size() != distinctIds.size(),"部分所选试卷不存在、已删除或不属于当前商会，请重新选择！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L313` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L556 if (paperSource) | `AssertUtils.error(creditPaper == null,"未找到所选考试试卷，请重新选择！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L315` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L609 if (examination.getFullCredit() == null \|\| examination.getFullCredit() == 0) | `new ValidateException("考试总分不合法,请先配置总分！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L610` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1079 if (((examination.getBitSwitch() >> 1) & 1) == 1) | `new ValidateException("题目类型值不合法：{}",e.getQuestionType())` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L614` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L625 if (setting.getQuestionnaireId() == null \|\| setting.getQuestionnaireId() <= 0 \|\| !qIdSet.contains(settin...) | `new ValidateException("分开抽题配置缺少合法的题库id，保存失败！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L627` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L631 if (setting.getNum() != null && setting.getNum() > questionCount) | `new ValidateException("设置的" + ExaminationQuestionType.getDescByQuestionType(setting.getQuestionType()) + "数量大于题库中题型数量，保存失败！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L632` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L641 if (setting.getNum() != null && setting.getNum() > questionCount) | `new ValidateException("设置的" + ExaminationQuestionType.getDescByQuestionType(setting.getQuestionType()) + "数量大于题库中题型数量，保存失败！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L642` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L655 if (totalScore != examination.getFullCredit()) | `new ValidateException("当前配置的总分" + totalScore + "分，与考试设置总分"+ examination.getFullCredit()+ "分不相等，保存失败！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L656` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L357 if (sourceType != null && sourceType == 1) | `AssertUtils.error(CollUtil.isEmpty(paperIds),"请先配置练习试卷！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L358` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L107 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0) | `AssertUtils.error(StringUtils.isBlank(questionnaireIds),"请先配置练习题库！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L361` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L262 if (examination == null) | `new ValidateException("未找到考试信息！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L263` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L1013`)
- **事件 / Redis / MQ 交互**：`publishEvent` (`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L1041`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/56 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminContinueEducationController#createExamination(com.shy.db.entity.ZpExamination)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminContinueEducationController.java#L183-L189`
- `[L1 service]` `com.shy.db.service.impl.ContinueEducationServiceImpl#createExamination(com.shy.db.entity.ZpExamination)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ContinueEducationServiceImpl.java#L309-L313`
- `[L2 service]` `com.shy.db.service.impl.ExaminationServiceImpl#createExamination(com.shy.db.entity.ZpExamination)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L1012-L1043`
- `[L3 service]` `com.shy.db.service.impl.ExaminationServiceImpl#valid(com.shy.db.entity.ZpExamination)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L515-L571`
- `[L3 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`
- `[L3 service]` `com.shy.db.service.impl.ExerciseServiceImpl#dealExercise(com.shy.common.itfc.ExerciseEnable)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L103-L112`
- `[L3 service]` `com.shy.db.service.impl.ExaminationServiceImpl#saveExaminationSettings(com.shy.db.entity.ZpExamination)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L1073-L1086`
- `[L3 service]` `com.shy.db.service.impl.ExaminationServiceImpl#addSignUpInfo(com.shy.db.entity.ZpExamination,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L1045-L1071`
- `[L3 service]` `com.shy.db.service.impl.UserPointServiceImpl#addPointRelation(java.lang.Integer,java.lang.Long,com.shy.common.enums.UserPointEnum)` → `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L601-L618`
- `[L4 service]` `com.shy.db.service.impl.ExaminationServiceImpl#checkTitleExist(com.shy.db.entity.ZpExamination)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L586-L602`
- `[L4 service]` `com.shy.db.service.impl.ExaminationServiceImpl#isExamSwitchEnabled(java.lang.Integer,int)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L3972-L3977`
- `[L4 service]` `com.shy.db.service.impl.ExaminationServiceImpl#isPaperSource(com.shy.db.entity.ZpExamination)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L293-L298`
- `[L4 service]` `com.shy.db.service.impl.ExaminationServiceImpl#normalizeSimulationPapers(com.shy.db.entity.ZpExamination)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L328-L340`
- `[L4 service]` `com.shy.db.service.impl.ExaminationServiceImpl#validateResultPublicationSettings(com.shy.db.entity.ZpExamination)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L573-L584`（条件：`L531 if (((examination.getBitSwitch() >> 1) & 1) == 1)`）
- `[L4 service]` `com.shy.db.service.impl.ExaminationServiceImpl#applyPaperCreditFromSelectedPapers(com.shy.db.entity.ZpExamination)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L300-L318`（条件：`L556 if (paperSource)`）
- `[L4 other]` `com.shy.common.util.SequenceUtils#getNowTime()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171`
- `[L4 other]` `com.shy.common.util.SequenceUtils#getNextMill()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167`（条件：`L110 if (sequence == 0L)`）
- `[L4 other]` `com.shy.common.itfc.ExerciseEnable#getExerciseSourceType()` → `xhy-common/src/main/java/com/shy/common/itfc/ExerciseEnable.java#L26-L31`
- `[L4 other]` `com.shy.common.itfc.ExerciseEnable#getExercisePaperIds()` → `xhy-common/src/main/java/com/shy/common/itfc/ExerciseEnable.java#L36-L41`
- `[L4 other]` `com.shy.common.itfc.ExerciseEnable#getExerciseId()` → `xhy-common/src/main/java/com/shy/common/itfc/ExerciseEnable.java#L12-L12`
- `[L4 service]` `com.shy.db.service.impl.ExerciseServiceImpl#updateExercise(java.lang.Long,java.lang.String,java.util.List,java.lang.Integer,java.lang.Boolean)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L69-L74`（条件：`L107 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)`）
- `[L4 other]` `com.shy.common.itfc.ExerciseEnable#getExerciseQuestionnaire()` → `xhy-common/src/main/java/com/shy/common/itfc/ExerciseEnable.java#L18-L18`（条件：`L107 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)`）
- `[L4 other]` `com.shy.common.itfc.ExerciseEnable#getOpenExercise()` → `xhy-common/src/main/java/com/shy/common/itfc/ExerciseEnable.java#L22-L22`（条件：`L107 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)`）
- `[L4 other]` `com.shy.common.itfc.ExerciseEnable#setExerciseId(java.lang.Long)` → `xhy-common/src/main/java/com/shy/common/itfc/ExerciseEnable.java#L16-L16`（条件：`L109 if (exerciseEnable.getOpenExercise() != null && exerciseEnable.getOpenExercise())`）
