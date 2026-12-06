# `POST /admin/examination/update` — 更新考试

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `a46d1daf3ca4ad12` |
| 声明路径模板 | `/admin/examination/update` |
| 解析后路径 | `/admin/examination/update` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminExaminationController#updateExamination(java.lang.Integer,com.shy.db.entity.ZpExamination)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminExaminationController.java#L93-L102` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：76） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 80 | `paramInjection` | `param.request-sh-id` | 服务端从登录令牌主体向标注 @RequestShId 的 Integer 形参注入当前租户 shId，彻底忽略前端传入的 shId 参数；默认 required=true，无租户归属（未登录或平台身份 shId<=0/null）直接返回 426 拒绝。 |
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

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（46 处） |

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
    }
  },
  "required": [
    "errmsg",
    "errno"
  ],
  "additionalProperties": false
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端更新考试接口（POST /admin/examination/update），需管理端登录、请求签名校验与 @Idempotent 防重，租户 shId 由 @RequestShId 注入，请求体经 @Validated(Update) 校验并由 TenantShIdBody 覆盖 shId。先按 id+租户查询考试（不可跨协会），再在 @Transactional 内 valid 校验、保留历史结果、更新 zp_examination 与 zp_examination_setting、同步 xhy_exercise 练习配置；dbExam.type=1 时联动 xhy_sign_up_info/xhy_sign_up_user、xhy_point_relation 积分与 xhy_user_attend 时间。无跨服务 Feign 调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 控制器 @Idempotent 接收 @Validated(Update) 请求体与 @RequestShId shId，先 getDetail 按 id+shId 查 zp_examination 并按租户校验（不存在抛 447），再回填 xhy_exercise 练习配置与正式/模拟 zp_examination_setting | zp_examination, xhy_exercise, zp_examination_setting | 考试存在且属于当前租户时继续，否则抛 ValidateException“考试不存在！” | `xhy-api/src/main/java/com/shy/admin/controller/AdminExaminationController.java#L93-L102`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L3262-L3275` |
| 2 | 无条件（前置校验通过后执行） | updateExamination 内先调用 valid(examination)：校验考试名称唯一、bitSwitch 非空、正式/模拟试卷或题库与题目设置、开始时间不晚于结束时间等，失败抛 447 | zp_examination | 校验通过则进入更新流程，否则 ValidateException | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L457-L460`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L515-L521` |
| 3 | 无条件（valid 校验通过后执行） | examinationMapper.selectByPrimaryKey(examination.getId()) 读取原考试 dbExam，并 preserveLegacyResultPapers 保留历史结果试卷，同时置 updateTime 与 preventLeave/signConfirm 默认值 | zp_examination | 得到原考试快照用于后续对比 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L462-L463` |
| 4 | 无条件（原考试记录读取后执行） | examinationResultMapper.updateByExampleSelective(result,example) 更新 zp_examination_result，保留/同步历史考试结果中的试卷信息 | zp_examination_result | 考试结果行的关联试卷信息被更新 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L429` |
| 5 | 仅在 L107 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0) 成立时触发 | exerciseService.dealExercise(examination) 中调用 exerciseMapper.updateExerciseConfig(exerciseId,normalizedSource,questionnaireIds,joinPaperIds(paperIds),openOn) 更新 xhy_exercise 练习配置 | xhy_exercise | 已有练习配置被改写 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L73` |
| 6 | 仅在 L109 if (exerciseEnable.getOpenExercise() != null && exerciseEnable.getOpenExercise()) 成立时触发 | exerciseService.dealExercise(examination) 中调用 exerciseMapper.insertSelective(exercise) 新建 xhy_exercise 练习配置 | xhy_exercise | 新增一条练习配置记录 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L65` |
| 7 | 无条件（前置校验与练习配置处理后执行） | examinationMapper.updateByPrimaryKey(examination) 全量更新 zp_examination（含 updateTime 与默认化的 preventLeave/signConfirm） | zp_examination | 考试主表记录被更新 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L473` |
| 8 | 仅在 L1079 if (((examination.getBitSwitch() >> 1) & 1) == 1) 成立时触发 | saveExaminationSettings 先 examinationSettingMapper.deleteByExample(deleteExample) 删除旧设置，再 examinationSettingMapper.batchInsertSelective(examinationSetting) 批量插入 zp_examination_setting | zp_examination_setting | 正式考试题目设置被整体重写 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L663`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L703` |
| 9 | 仅在 L481 if (examination.getSignUpInfo() != null) 成立时触发 | （前置 dbExam.type==1 才继续）signUpInfoService.updateById(signUpInfo) 联动更新 xhy_sign_up_info，并按有效天数调用 updateSignUserExpireTime 更新 xhy_sign_up_user | xhy_sign_up_info, xhy_sign_up_user | 报名信息与报名用户过期时间被同步 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L433`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L305` |
| 10 | 仅在 L481 if (examination.getSignUpInfo() != null) 成立时触发 | userPointService.addPointRelation 触发 pointRelationMapper.clearPointRelation、insertSelective、updateByPrimaryKeySelective 同步 xhy_point_relation 考试积分规则关联 | xhy_point_relation | 考试积分规则关联被清理或重建 | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L612`, `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L597` |
| 11 | 仅在 L493 if (!Objects.equals(examination.getStartTime(),dbExam.getStartTime()) \|\| !Objects.equals(examination.getEndTime(),dbExam.getEndTime())) 成立时触发 | userAttendWriteService.updateTime(dbExam.getShId(),EXAM,dbExam.getId(),examination.getStartTime(),examination.getEndTime()) 调用 userAttendMapper.updateTime 更新 xhy_user_attend 起止时间 | xhy_user_attend | 用户参与记录的考试起止时间被同步 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L122` |

### 5.2 副作用汇总

- **db_write** `zp_examination`：examinationMapper.updateByPrimaryKey(examination) 全量更新考试主表（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L473`）
- **db_write** `zp_examination_result`：examinationResultMapper.updateByExampleSelective(result,example) 保留/同步历史考试结果关联试卷（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L429`）
- **db_write** `zp_examination_setting`：examinationSettingMapper.deleteByExample 后 batchInsertSelective 整体重写正式考试题目设置（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L663`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L703`）
- **db_write** `xhy_exercise`：exerciseMapper.updateExerciseConfig 更新练习配置、exerciseMapper.insertSelective 新建练习配置（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L73`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L65`）
- **db_write** `xhy_sign_up_info`：signUpInfoMapper.updateByPrimaryKey/updateByPrimaryKeySelective/setNullField/clearRegPayTime 更新报名信息（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L433`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L309`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L315`）
- **db_write** `xhy_sign_up_user`：signUpInfoMapper.updateSignUserExpireTime 按报名有效天数更新报名用户过期时间（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L305`）
- **db_write** `xhy_point_relation`：pointRelationMapper.clearPointRelation/insertSelective/updateByPrimaryKeySelective 同步考试积分规则关联（`xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L597`, `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L612`, `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L615`）
- **db_write** `xhy_user_attend`：userAttendMapper.updateTime 同步考试起止时间到用户参与记录（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L122`）
- **transaction** `ExaminationServiceImpl.updateExamination / SignUpInfoServiceImpl.updateById`：@Transactional(rollbackFor=Exception.class) 事务边界，异常时整体回滚（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L458`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L212`）

### 5.3 边界条件与异常分支

- 考试不存在或不属于当前租户（selectByPrimaryKeyWithTenant 返回 null） → HTTP 200、业务码 447，消息“考试不存在！”（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L3266`）
- examination.bitSwitch 为空 → HTTP 200、业务码 447，消息“请设置开启的考试类型！”（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L521`）
- 开启正式考试时 formalLimit 为空、0、大于 1000 或小于 -1 → HTTP 200、业务码 447，消息“请设置正确的考试次数！”（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L534`）
- 固定试卷来源但 paperId 为空或 0（题库抽题未设题库同理） → HTTP 200、业务码 447，消息“请选择正式考试试卷！”（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L540`）
- deployType=-1（不公布结果）却公布答案或开启签名确认 → HTTP 200、业务码 447，消息“不公布考试结果时不能公布考试答案！”等（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L575`）
- 题目设置总分与考试设置总分不相等 → HTTP 200、业务码 447，消息“当前配置的总分…保存失败！”（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L656`）
- 报名信息不存在或不属于当前协会（updateById 内 original 为空） → HTTP 200、业务码 447，消息“报名信息不存在或不属于当前协会”（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L242`）
- @RequestShId 上下文注入缺失（NoAuthorityException） → HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）

### 5.4 静态不可判定 / 待核实项

- 源码切片仅保留 24/76 个方法，preserveLegacyResultPapers、saveExaminationSettings 内部细节未完整展示，调用顺序按调用点推断。
- xhy_sign_up_info 写入还受 L304/L311/L319 等嵌套分支控制，step 9 以最外层 L481 条件概括。
- MyBatis 动态 SQL 实际更新列与影响行数无法静态确定。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_examination` | 无条件 | `examinationMapper.selectByPrimaryKeyWithTenant(id,shId)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L3265` |
| `read` (SELECT) | `zp_examination` | 无条件 | `examinationMapper.selectByPrimaryKey(examination.getId())` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L462` |
| `write` (DML) | `zp_examination` | 无条件 | `examinationMapper.updateByPrimaryKey(examination)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L473` |
| `read` (SELECT) | `zp_examination_setting` | 无条件 | `examinationSettingMapper.selectByExample(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L274` |
| `write` (DML) | `zp_examination_result` | 无条件 | `examinationResultMapper.updateByExampleSelective(result,example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L429` |
| `write` (DML) | `xhy_sign_up_info` | L481 if (examination.getSignUpInfo() != null) | `signUpInfoMapper.updateByPrimaryKey(info)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L433` |
| `write` (DML) | `xhy_point_relation` | L607 if (relation == null) | `pointRelationMapper.insertSelective(relation)` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L612` |
| `write` (DML) | `xhy_point_relation` | L613 if (!relation.getPointRuleId().equals(pointRuleId)) | `pointRelationMapper.updateByPrimaryKeySelective(relation)` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L615` |
| `write` (UPDATE) | `xhy_user_attend` | L493 if (!Objects.equals(examination.getStartTime(),dbExam.getStartTime()) \|\| !Objects.equals(examination.get...) | `userAttendMapper.updateTime(shId,subjectType,subjectId,startTime,endTime)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L122` / XML `xhy-biz/xhy-db-kernel/src/main/resources/com/shy/db/dao/XhyUserAttendMapper.xml#L55-61` |
| `read` (SELECT) | `xhy_exercise` | L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0) | `exerciseMapper.selectByPrimaryKey(exerciseId)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L100` |
| `read` (SELECT) | `zp_examination` | 无条件 | `examinationMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L600` |
| `write` (UPDATE) | `xhy_exercise` | L107 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0) | `exerciseMapper.updateExerciseConfig(exerciseId,normalizedSource,questionnaireIds,joinPaperIds(paperIds),openOn)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L73` / XML `xhy-biz/xhy-biz-training/src/main/resources/com/shy/db/dao/XhyExerciseMapper.xml#L27-35` |
| `write` (DML) | `xhy_exercise` | L109 if (exerciseEnable.getOpenExercise() != null && exerciseEnable.getOpenExercise()) | `exerciseMapper.insertSelective(exercise)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L65` |
| `write` (DML) | `zp_examination_setting` | L1079 if (((examination.getBitSwitch() >> 1) & 1) == 1) | `examinationSettingMapper.deleteByExample(deleteExample)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L663` |
| `read` (SELECT) | `xhy_sign_up_info` | L481 if (examination.getSignUpInfo() != null) | `signUpInfoMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L61` |
| `write` (UPDATE) | `xhy_point_relation` | L596 if (userPointEnum != null) | `pointRelationMapper.clearPointRelation(subjectId,userPointEnum.getAutoType())` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L597` / XML `xhy-biz/xhy-biz-point/src/main/resources/com/shy/db/dao/XhyPointRelationMapper.xml#L17-23` |
| `read` (SELECT) | `xhy_point_relation` | L603 else !(pointRuleId == null) | `pointRelationMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L583` |
| `read` (SELECT) | `zp_exam_paper` | L556 if (paperSource) | `examPaperMapper.selectByExample(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExamPaperServiceImpl.java#L111` |
| `read` (SELECT) | `zp_examination` | L1079 if (((examination.getBitSwitch() >> 1) & 1) == 1) | `examinationMapper.selectByPrimaryKey(examinationId)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L261` |
| `read` (SELECT) | `zp_questionnaire_questions` | L621 if (bankMode != null && bankMode == 1) | `questionsMapper.selectCountByExample(example)` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1775` |
| `write` (DML) | `zp_examination_setting` | L1079 if (((examination.getBitSwitch() >> 1) & 1) == 1) | `examinationSettingMapper.batchInsertSelective(examinationSetting)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L703` |
| `read` (SELECT) | `xhy_sign_up_info` | L481 if (examination.getSignUpInfo() != null) | `signUpInfoMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L241` |
| `write` (UPDATE) | `xhy_sign_up_user` | L304 if (!Objects.equals(signUpInfo.getValidDays(),original.getValidDays())) | `signUpInfoMapper.updateSignUserExpireTime(signUpInfo.getId(),signUpInfo.getValidDays())` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L305` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpInfoMapper.xml#L60-75` |
| `read` (UPDATE_JOIN_READ) | `xhy_sign_up_info` | L304 if (!Objects.equals(signUpInfo.getValidDays(),original.getValidDays())) | `signUpInfoMapper.updateSignUserExpireTime(signUpInfo.getId(),signUpInfo.getValidDays())` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L305` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpInfoMapper.xml#L60-75` |
| `write` (DML) | `xhy_sign_up_info` | L481 if (examination.getSignUpInfo() != null) | `signUpInfoMapper.updateByPrimaryKeySelective(signUpInfo)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L309` |
| `write` (UPDATE) | `xhy_sign_up_info` | L311 if (clearNullFields && (signUpInfo.getRegistrationLimit() == null \|\| signUpInfo.getMultiRegisterLimit() ...) | `signUpInfoMapper.setNullField(signUpInfo)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L315` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpInfoMapper.xml#L40-59` |
| `write` (UPDATE) | `xhy_sign_up_info` | L319 if (clearRegPayTime && signUpInfo.getId() != null && signUpInfo.getShId() != null) | `signUpInfoMapper.clearRegPayTime(signUpInfo.getId(),signUpInfo.getShId())` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L320` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpInfoMapper.xml#L76-84` |
| `read` (SELECT) | `xhy_activity` | L265 if (certAwardCondition == 3) | `activityMapper.selectByPrimaryKey(activityId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L38` |
| `read` (SELECT) | `zp_training_course` | L37 if (Objects.equals(signUpType,SignUpTypeEnum.TRAINING.getType())) | `trainingCourseMapper.selectByPrimaryKey(subjectId)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingSignUpReadSpiImpl.java#L39` |
| `read` (SELECT) | `zp_examination` | L49 if (Objects.equals(signUpType,SignUpTypeEnum.EXAM.getType())) | `examinationMapper.selectByPrimaryKey(subjectId)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingSignUpReadSpiImpl.java#L51` |
| `read` (SELECT) | `xhy_continue_education` | L60 if (Objects.equals(signUpType,SignUpTypeEnum.CONTINUE_EDUCATION.getType())) | `continueEducationMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingSignUpReadSpiImpl.java#L64` |
| `read` (SELECT) | `xhy_sign_up_fee` | L353 if (signUpInfo.getId() != null) | `feeMapper.getFeeBySuIdWithTypeInfo(shId,suId)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpFeeQuerySupport.java#L34` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpFeeMapper.xml#L35-43` |
| `read` (SELECT) | `xhy_fee_type` | L353 if (signUpInfo.getId() != null) | `feeMapper.getFeeBySuIdWithTypeInfo(shId,suId)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpFeeQuerySupport.java#L34` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpFeeMapper.xml#L35-43` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(examination == null,"考试不存在！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L3266` |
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
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L458`), `@Transactional` (`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L212`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/76 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminExaminationController#updateExamination(java.lang.Integer,com.shy.db.entity.ZpExamination)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminExaminationController.java#L93-L102`
- `[L1 service]` `com.shy.db.service.impl.ExaminationServiceImpl#getDetail(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L3262-L3275`
- `[L1 service]` `com.shy.db.service.impl.ExaminationServiceImpl#updateExamination(com.shy.db.entity.ZpExamination)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L457-L498`
- `[L2 service]` `com.shy.db.service.impl.ExerciseServiceImpl#setExerciseInfo(com.shy.common.itfc.ExerciseEnable)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L114-L123`
- `[L2 service]` `com.shy.db.service.impl.ExaminationServiceImpl#getExaminationSetting(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L270-L275`
- `[L2 service]` `com.shy.db.service.impl.ExaminationServiceImpl#valid(com.shy.db.entity.ZpExamination)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L515-L571`
- `[L2 service]` `com.shy.db.service.impl.ExaminationServiceImpl#preserveLegacyResultPapers(com.shy.db.entity.ZpExamination,com.shy.db.entity.ZpExamination)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L408-L431`
- `[L2 service]` `com.shy.db.service.impl.ExerciseServiceImpl#dealExercise(com.shy.common.itfc.ExerciseEnable)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L103-L112`
- `[L2 service]` `com.shy.db.service.impl.ExaminationServiceImpl#saveExaminationSettings(com.shy.db.entity.ZpExamination)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L1073-L1086`
- `[L2 service]` `com.shy.db.service.impl.SignUpInfoServiceImpl#updateById(com.shy.db.entity.XhySignUpInfo)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L211-L215`（条件：`L481 if (examination.getSignUpInfo() != null)`）
- `[L2 service]` `com.shy.db.service.impl.SignUpInfoServiceImpl#updateTime(java.lang.Long,java.util.Date,java.util.Date)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L428-L434`（条件：`L481 if (examination.getSignUpInfo() != null)`）
- `[L2 service]` `com.shy.db.service.impl.UserPointServiceImpl#addPointRelation(java.lang.Integer,java.lang.Long,com.shy.common.enums.UserPointEnum)` → `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L601-L618`（条件：`L481 if (examination.getSignUpInfo() != null)`）
- `[L2 service]` `com.shy.db.service.impl.UserAttendWriteServiceImpl#updateTime(java.lang.Integer,java.lang.Integer,java.lang.Long,java.util.Date,java.util.Date)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L119-L126`（条件：`L493 if (!Objects.equals(examination.getStartTime(),dbExam.getStartTime()) || !Objects.equals(examination.get...)`）
- `[L3 other]` `com.shy.common.itfc.ExerciseEnable#getExerciseId()` → `xhy-common/src/main/java/com/shy/common/itfc/ExerciseEnable.java#L12-L12`
- `[L3 service]` `com.shy.db.service.impl.ExerciseServiceImpl#getExercise(java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L98-L101`（条件：`L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)`）
- `[L3 other]` `com.shy.common.itfc.ExerciseEnable#setOpenExercise(java.lang.Boolean)` → `xhy-common/src/main/java/com/shy/common/itfc/ExerciseEnable.java#L24-L24`（条件：`L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)`）
- `[L3 other]` `com.shy.common.itfc.ExerciseEnable#setExerciseQuestionnaire(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/itfc/ExerciseEnable.java#L20-L20`（条件：`L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)`）
- `[L3 other]` `com.shy.common.itfc.ExerciseEnable#setExerciseSourceType(java.lang.Integer)` → `xhy-common/src/main/java/com/shy/common/itfc/ExerciseEnable.java#L33-L34`（条件：`L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)`）
- `[L3 other]` `com.shy.common.itfc.ExerciseEnable#setExercisePaperIds(java.util.List)` → `xhy-common/src/main/java/com/shy/common/itfc/ExerciseEnable.java#L43-L44`（条件：`L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)`）
- `[L3 service]` `com.shy.db.service.impl.ExerciseServiceImpl#parsePaperIds(java.lang.String)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L321-L326`（条件：`L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)`）
- `[L3 service]` `com.shy.db.service.impl.ExaminationServiceImpl#checkTitleExist(com.shy.db.entity.ZpExamination)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L586-L602`
- `[L3 service]` `com.shy.db.service.impl.ExaminationServiceImpl#isExamSwitchEnabled(java.lang.Integer,int)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L3972-L3977`
- `[L3 service]` `com.shy.db.service.impl.ExaminationServiceImpl#isPaperSource(com.shy.db.entity.ZpExamination)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L293-L298`
- `[L3 service]` `com.shy.db.service.impl.ExaminationServiceImpl#normalizeSimulationPapers(com.shy.db.entity.ZpExamination)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L328-L340`
