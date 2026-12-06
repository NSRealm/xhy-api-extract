# `POST /admin/training/course/update` — 编辑培训课程

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `f5efa959fe2cf03a` |
| 声明路径模板 | `/admin/training/course/update` |
| 解析后路径 | `/admin/training/course/update` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminTrainingCourseController#updateCourse(com.shy.db.entity.ZpTrainingCourse,com.shy.common.auth.entity.XhyPrincipal)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminTrainingCourseController.java#L185-L193` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：63） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 80 | `paramInjection` | `param.login-info` | 服务端向标注 @LoginInfo 的 XhyPrincipal 形参注入完整登录主体（含 id、shId、username、mobile、adminBranch、isAdmin、userId、memberId、offerId、companyId、isMember、principalType[1=ADMIN/2=USER/3=LOGIN/5=COMPANY]），调用方无需传参；正常非白名单接口未登录由安全链拦 401。 |
| 80 | `bodyRewrite` | `tenant.body-sh-id-rewrite` | 在 com.shy.admin.controller 与 com.shy.minaAdmin.controller 下，对实现 TenantShIdBody 的非空 @RequestBody 对象（未标 @KeepBodyShId），于参数校验前强制调用 setShId(AuthContext.current().requireShId()) 用当前登录租户覆盖请求体中的 shId；调用方传入的 shId 将被忽略，无租户登录态（含平台/超管身份 shId<=0/null）直接返回 426。 改写字段: `shId` |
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
| `body` | `course` | `com.shy.db.entity.ZpTrainingCourse` | 是 | - |  |

#### 请求对象展开：`course` (`com.shy.db.entity.ZpTrainingCourse`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `id` | `java.lang.Long` | 是 | NotNull |  |
| `shId` | `java.lang.Integer` | 否 | - | 协会 id：由接口按登录主体写入，不校验也不采信请求体传值（防跨协会建课/改课） |
| `title` | `java.lang.String` | 是 | NotBlank | 课程标题 |
| `thumbImg` | `java.lang.String` | 是 | NotBlank | 课程配图 |
| `description` | `java.lang.String` | 否 | - | 课程简介 |
| `examinationId` | `java.lang.Long` | 否 | - | 考试id |
| `tagId` | `java.lang.String` | 否 | - | 培训分类 id，多个逗号分隔 |
| `isPackage` | `java.lang.Boolean` | 否 | - | 是否为培训套餐，套餐内容不在培训列表展示 |
| `publishStatus` | `java.lang.Integer` | 否 | - | 发布状态：0下线 1上线 2私密 |
| `needMember` | `java.lang.Boolean` | 否 | - |  |
| `qrCode` | `java.lang.String` | 否 | - | 在线培训二维码 |
| `fastForwardForbidden` | `java.lang.Boolean` | 否 | - |  |
| `passedForbiddenView` | `java.lang.Boolean` | 否 | - |  |
| `publishTime` | `java.util.Date` | 否 | - |  |
| `endTime` | `java.util.Date` | 否 | - |  |
| `sortOrder` | `java.lang.Integer` | 否 | - |  |
| `createTime` | `java.util.Date` | 否 | - |  |
| `updateTime` | `java.util.Date` | 否 | - |  |
| `deleted` | `java.lang.Boolean` | 否 | - |  |
| `learnedLimit` | `java.lang.Boolean` | 否 | - |  |
| `independentManage` | `java.lang.Boolean` | 否 | - | 活动是否独立管理 false |
| `createUserId` | `java.lang.Long` | 否 | - | 活动创建人 |
| `adminUserList` | `com.alibaba.fastjson.JSONArray` | 否 | - | 活动管理人 |
| `needClassHours` | `java.math.BigDecimal` | 否 | - | 考试前需要满足的学时 |
| `trainingType` | `java.lang.Integer` | 否 | - | 培训类型：1常规培训 2继续教育（发放学时快照为学时的学时类型） |
| `classHourYear` | `java.lang.Integer` | 否 | - | 学时年度（课程归属年度），空表示通用学时 |
| `contentSourceId` | `java.lang.Long` | 否 | - | 内容源课程 id，0=自有内容，>0=引用该课程的章节/课时 |
| `certId` | `java.lang.Integer` | 否 | - | 证书id |
| `payNum` | `java.lang.Integer` | 否 | - |  |
| `viewCount` | `java.lang.Integer` | 否 | - |  |
| `registerCount` | `java.lang.Integer` | 否 | - |  |
| `payed` | `java.lang.Boolean` | 否 | - |  |
| `expireTime` | `java.util.Date` | 否 | - |  |
| `certName` | `java.lang.String` | 否 | - |  |
| `examinationPassed` | `java.lang.Boolean` | 否 | - |  |
| `tuId` | `java.lang.Long` | 否 | - |  |
| `examResultId` | `java.lang.Long` | 否 | - |  |
| `classHours` | `java.lang.Float` | 否 | - |  |
| `totalHours` | `java.lang.Float` | 否 | - |  |
| `fee` | `java.math.BigDecimal` | 否 | - |  |
| `noMemberFee` | `java.math.BigDecimal` | 否 | - |  |
| `feeDesc` | `java.lang.String` | 否 | - |  |
| `feeRemark` | `java.lang.String` | 否 | - |  |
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
| `signUpInfo.startTime` | `java.util.Date` | 否 | - | 报名开始时间 |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `principal` | `auth.loginInfo` | 是 | `com.shy.common.auth.entity.XhyPrincipal` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（27 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端 POST /admin/training/course/update 编辑培训课程：/admin 需 Bearer 令牌与管理端主体校验，请求体经 @Validated(Update.class) 校验并受签名横切约束。Controller 用登录主体覆盖 shId 后调用 TrainingServiceImpl.updateCourse（@Transactional）：先主键读 zp_training_course 校验归属，再选择性更新主表、学时年度与结束时间，随后更新报名配置 xhy_sign_up_info/xhy_sign_up_user、积分 xhy_point_relation、上课时间 xhy_user_attend，最后生成报名二维码 zp_activity_wxacode。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（请求进入控制器时执行） | updateCourse 接收 @Validated(Update.class) @RequestBody ZpTrainingCourse 与 @LoginInfo 主体，并以 principal.getShId() 覆盖请求体 shId | POST /admin/training/course/update, ZpTrainingCourse | 绑定与分组校验通过后调用 Service，shId 以登录主体为准 | `xhy-api/src/main/java/com/shy/admin/controller/AdminTrainingCourseController.java#L185-L193` |
| 2 | 无条件（进入 updateCourse 后执行） | courseMapper.selectByPrimaryKey(course.getId()) 读取 zp_training_course；dbCourse 为空或 shId 与登录协会不一致时抛 447 | zp_training_course | 校验通过继续清洗字段，否则 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L295`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L296-L298` |
| 3 | 无条件（原课程校验通过后执行） | 置空 shId/contentSourceId，deleted=true 时 AssertUtils.error("删除课程请使用删除接口")，validateTrainingTypeAndYear 校验培训类型与学时年度 | ZpTrainingCourse | 校验失败抛 HTTP 200、业务码 447，通过则进入主表更新 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L311`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L395-L400` |
| 4 | 无条件（前置校验通过后执行） | courseMapper.updateByPrimaryKeySelective(course) 更新 zp_training_course（含 updateTime；isPackage=true 时随后直接 return） | zp_training_course | 主表更新完成；打包课程跳过后续配置直接返回成功 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L317`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L324-L326` |
| 5 | 仅在 L320 if (course.getTrainingType() != null) 成立时触发 | courseMapper.updateClassHourYearById(dbCourse.getId(),dbCourse.getShId(),course.getClassHourYear()) 显式更新 zp_training_course 学时年度 | zp_training_course | 学时年度允许被清空回通用学时 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L321`, `xhy-biz/xhy-biz-training/src/main/resources/com/shy/db/dao/ZpTrainingCourseMapper.xml#L43-L45` |
| 6 | 仅在 L328 if (course.getEndTime() == null) 成立时触发 | updateCourseEndTime → courseMapper.updateCourseEndTimeById(course.getId(),course.getEndTime(),course.getExaminationId()) 更新 zp_training_course | zp_training_course | 结束时间与关联考试落库 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L388`, `xhy-biz/xhy-biz-training/src/main/resources/com/shy/db/dao/ZpTrainingCourseMapper.xml#L39-L41` |
| 7 | 仅在 L336 if (course.getSignUpInfo() != null) 成立时触发 | getListBySubjectIds → signUpInfoMapper.selectByExample 读 xhy_sign_up_info（type=2），数量不为 1 抛 447「未找到课程报名配置」 | xhy_sign_up_info | 确认当前课程唯一报名配置后继续 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L147`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L342` |
| 8 | 仅在 L336 if (course.getSignUpInfo() != null) 成立时触发 | signUpInfoService.updateById 内 updateByPrimaryKeySelective 更新 xhy_sign_up_info，updateTime 以 updateByPrimaryKey 更新报名时段 | xhy_sign_up_info | 报名主键/租户/主题/标题/证书等字段更新完成 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L309`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L433` |
| 9 | 仅在 L304 if (!Objects.equals(signUpInfo.getValidDays(),original.getValidDays())) 成立时触发 | signUpInfoMapper.updateSignUserExpireTime(signUpInfo.getId(),signUpInfo.getValidDays()) 批量更新 xhy_sign_up_user 报名有效期 | xhy_sign_up_user | 已报名学员有效期按新配置重算 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L305`, `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpInfoMapper.xml#L60-L75` |
| 10 | 仅在 L607 if (relation == null) 或 L613 if (!relation.getPointRuleId().equals(pointRuleId)) 成立时触发 | userPointService.addPointRelation 维护 xhy_point_relation：relation 为空时 pointRelationMapper.insertSelective(relation)，规则不同时 updateByPrimaryKeySelective(relation) | xhy_point_relation | 课程在线课堂积分规则与报名配置保持一致 | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L612`, `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L615` |
| 11 | 仅在 L378 if(!Objects.equals(course.getPublishTime(), dbCourse.getPublishTime()) \|\| !Objects.equals(course.getEndTime(), dbCourse.getEndTime())) 成立时触发 | userAttendWriteService.updateTime → userAttendMapper.updateTime(shId,subjectType,subjectId,startTime,endTime) 同步 xhy_user_attend 上课时段，异常仅记录日志 | xhy_user_attend | 报名记录上课时间与课程发布/结束时间同步 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L122` |
| 12 | 仅在 L151 if (wxCode.getId() == null) 成立时触发插入，或 L151 else !(wxCode.getId() == null) 成立时触发更新 | wxacodeService.genCode 生成报名二维码：codeMapper.insertSelective(wxCode) 或 codeMapper.updateByPrimaryKeySelective(wxCode) 写 zp_activity_wxacode | zp_activity_wxacode | 二维码记录就绪后接口返回 HTTP 200、业务码 0 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/ActivityWxacodeServiceImpl.java#L81`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/ActivityWxacodeServiceImpl.java#L86` |

### 5.2 副作用汇总

- **db_write** `zp_training_course`：courseMapper.updateByPrimaryKeySelective/updateClassHourYearById/updateCourseEndTimeById 更新课程主表、学时年度与结束时间（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L317`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L321`）
- **db_write** `xhy_sign_up_info`：signUpInfoService.updateById 内 updateByPrimaryKeySelective/setNullField/clearRegPayTime 及 updateTime 的 updateByPrimaryKey 更新报名配置（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L309`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L433`）
- **db_write** `xhy_sign_up_user`：有效期变化时 signUpInfoMapper.updateSignUserExpireTime 批量更新已报名学员过期时间（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L305`）
- **db_write** `xhy_point_relation`：userPointService.addPointRelation 通过 insertSelective/updateByPrimaryKeySelective/clearPointRelation 维护课程积分规则关联（`xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L612`, `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L615`）
- **db_write** `xhy_user_attend`：userAttendMapper.updateTime 按课程发布/结束时间同步报名记录上课时段（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L122`）
- **db_write** `zp_activity_wxacode`：codeMapper.insertSelective/updateByPrimaryKeySelective 生成或更新课程报名二维码记录（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/ActivityWxacodeServiceImpl.java#L81`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/ActivityWxacodeServiceImpl.java#L86`）
- **transaction** `TrainingServiceImpl.updateCourse`：@Transactional(rollbackFor=Exception.class) 覆盖课程编辑主流程；SignUpInfoServiceImpl.updateById 另有独立事务（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L293`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L218`）
- **redis** `MINA_TOKEN 微信令牌缓存`：二维码内容为空时 WxQrCodeUtil 通过 RedisUtil 读写 MINA_TOKEN+appId 的微信令牌缓存（`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52`, `xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L78`）

### 5.3 边界条件与异常分支

- 课程 id 对应记录不存在（L296 校验） → HTTP 200、业务码 447，提示「未找到课程！」（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L296`）
- 课程不属于当前登录协会（L298 校验） → HTTP 200、业务码 447，提示「未找到课程！」（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L298`）
- 请求体 deleted=true（L311 校验） → HTTP 200、业务码 447，提示「删除课程请使用删除接口」（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L311`）
- trainingType 非 1/2（L395 校验） → HTTP 200、业务码 447，提示「培训类型不正确」（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L395`）
- 继续教育类型未传 classHourYear（L397-L398 校验） → HTTP 200、业务码 447，提示「继续教育请选择学时年度」（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L397-L398`）
- classHourYear 非空且小于 2000（L400 校验） → HTTP 200、业务码 447，提示「学时年度不正确」（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L400`）
- 报名配置数量不等于 1（signUpInfo 非空分支，L342 校验） → HTTP 200、业务码 447，提示「未找到课程报名配置」（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L342`）
- 自动发证条件非 0~2，或选 2 但未关联考试（L404-L408 校验） → HTTP 200、业务码 447，提示「培训自动发证条件不正确」或「未关联考试时不能选择考试通过后发证」（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L404-L408`）

### 5.4 静态不可判定 / 待核实项

- doUpdateById（L233-L322）源码被截断，xhy_sign_up_info 各子分支写入的先后与条件无法完全确认
- genCode（L103-L158）源码被截断，二维码查询与微信接口调用细节无法静态确认
- userAttendMapper.updateTime 的 XML（L55-L61）未展示，SET 的具体字段无法确认
- updateById 的 @Transactional 与主事务的嵌套传播行为需按实际事务配置确认
- 二维码生成抛 BizException("打卡二维码生成失败，请稍后重试") 无业务码，最终映射未列入响应表
- 打包课程写完主表即 return，不再更新报名配置、积分与二维码，是否符合预期需确认

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_training_course` | 无条件 | `courseMapper.selectByPrimaryKey(course.getId())` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L295` |
| `write` (DML) | `zp_training_course` | 无条件 | `courseMapper.updateByPrimaryKeySelective(course)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L317` |
| `write` (UPDATE) | `zp_training_course` | L320 if (course.getTrainingType() != null) | `courseMapper.updateClassHourYearById(dbCourse.getId(),dbCourse.getShId(),course.getClassHourYear())` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L321` / XML `xhy-biz/xhy-biz-training/src/main/resources/com/shy/db/dao/ZpTrainingCourseMapper.xml#L43-45` |
| `write` (UPDATE) | `zp_training_course` | L328 if (course.getEndTime() == null) | `courseMapper.updateCourseEndTimeById(course.getId(),course.getEndTime(),course.getExaminationId())` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L388` / XML `xhy-biz/xhy-biz-training/src/main/resources/com/shy/db/dao/ZpTrainingCourseMapper.xml#L39-41` |
| `read` (SELECT) | `xhy_sign_up_info` | L336 if (course.getSignUpInfo() != null) | `signUpInfoMapper.selectByExample(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L147` |
| `write` (DML) | `xhy_sign_up_info` | L336 if (course.getSignUpInfo() != null) | `signUpInfoMapper.updateByPrimaryKey(info)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L433` |
| `write` (DML) | `xhy_point_relation` | L607 if (relation == null) | `pointRelationMapper.insertSelective(relation)` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L612` |
| `write` (DML) | `xhy_point_relation` | L613 if (!relation.getPointRuleId().equals(pointRuleId)) | `pointRelationMapper.updateByPrimaryKeySelective(relation)` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L615` |
| `write` (UPDATE) | `xhy_user_attend` | L378 if (!Objects.equals(course.getPublishTime(),dbCourse.getPublishTime()) \|\| !Objects.equals(course.getEndT...) | `userAttendMapper.updateTime(shId,subjectType,subjectId,startTime,endTime)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L122` / XML `xhy-biz/xhy-db-kernel/src/main/resources/com/shy/db/dao/XhyUserAttendMapper.xml#L55-61` |
| `read` (SELECT) | `xhy_sign_up_info` | L336 if (course.getSignUpInfo() != null) | `signUpInfoMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L241` |
| `write` (UPDATE) | `xhy_sign_up_user` | L304 if (!Objects.equals(signUpInfo.getValidDays(),original.getValidDays())) | `signUpInfoMapper.updateSignUserExpireTime(signUpInfo.getId(),signUpInfo.getValidDays())` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L305` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpInfoMapper.xml#L60-75` |
| `read` (UPDATE_JOIN_READ) | `xhy_sign_up_info` | L304 if (!Objects.equals(signUpInfo.getValidDays(),original.getValidDays())) | `signUpInfoMapper.updateSignUserExpireTime(signUpInfo.getId(),signUpInfo.getValidDays())` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L305` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpInfoMapper.xml#L60-75` |
| `write` (DML) | `xhy_sign_up_info` | L336 if (course.getSignUpInfo() != null) | `signUpInfoMapper.updateByPrimaryKeySelective(signUpInfo)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L309` |
| `write` (UPDATE) | `xhy_sign_up_info` | L311 if (clearNullFields && (signUpInfo.getRegistrationLimit() == null \|\| signUpInfo.getMultiRegisterLimit() ...) | `signUpInfoMapper.setNullField(signUpInfo)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L315` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpInfoMapper.xml#L40-59` |
| `write` (UPDATE) | `xhy_sign_up_info` | L319 if (clearRegPayTime && signUpInfo.getId() != null && signUpInfo.getShId() != null) | `signUpInfoMapper.clearRegPayTime(signUpInfo.getId(),signUpInfo.getShId())` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L320` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpInfoMapper.xml#L76-84` |
| `read` (SELECT) | `xhy_sign_up_info` | L336 if (course.getSignUpInfo() != null) | `signUpInfoMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L61` |
| `write` (UPDATE) | `xhy_point_relation` | L596 if (userPointEnum != null) | `pointRelationMapper.clearPointRelation(subjectId,userPointEnum.getAutoType())` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L597` / XML `xhy-biz/xhy-biz-point/src/main/resources/com/shy/db/dao/XhyPointRelationMapper.xml#L17-23` |
| `read` (SELECT) | `xhy_point_relation` | L603 else !(pointRuleId == null) | `pointRelationMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L583` |
| `read` (SELECT) | `xhy_activity` | L265 if (certAwardCondition == 3) | `activityMapper.selectByPrimaryKey(activityId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L38` |
| `read` (SELECT) | `zp_training_course` | L37 if (Objects.equals(signUpType,SignUpTypeEnum.TRAINING.getType())) | `trainingCourseMapper.selectByPrimaryKey(subjectId)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingSignUpReadSpiImpl.java#L39` |
| `read` (SELECT) | `zp_examination` | L49 if (Objects.equals(signUpType,SignUpTypeEnum.EXAM.getType())) | `examinationMapper.selectByPrimaryKey(subjectId)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingSignUpReadSpiImpl.java#L51` |
| `read` (SELECT) | `xhy_continue_education` | L60 if (Objects.equals(signUpType,SignUpTypeEnum.CONTINUE_EDUCATION.getType())) | `continueEducationMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingSignUpReadSpiImpl.java#L64` |
| `read` (SELECT) | `zp_activity_wxacode` | 无条件 | `codeMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/ActivityWxacodeServiceImpl.java#L63` |
| `read` (SELECT) | `zp_chamber` | 无条件 | `chamberMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L112` |
| `write` (DML) | `zp_activity_wxacode` | L151 if (wxCode.getId() == null) | `codeMapper.insertSelective(wxCode)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/ActivityWxacodeServiceImpl.java#L81` |
| `write` (DML) | `zp_activity_wxacode` | L151 else !(wxCode.getId() == null) | `codeMapper.updateByPrimaryKeySelective(wxCode)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/ActivityWxacodeServiceImpl.java#L86` |
| `read` (SELECT) | `xhy_sign_up_fee` | L353 if (signUpInfo.getId() != null) | `feeMapper.getFeeBySuIdWithTypeInfo(shId,suId)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpFeeQuerySupport.java#L34` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpFeeMapper.xml#L35-43` |
| `read` (SELECT) | `xhy_fee_type` | L353 if (signUpInfo.getId() != null) | `feeMapper.getFeeBySuIdWithTypeInfo(shId,suId)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpFeeQuerySupport.java#L34` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpFeeMapper.xml#L35-43` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(dbCourse == null,"未找到课程！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L296` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!Objects.equals(dbCourse.getShId(),course.getShId()),"未找到课程！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L298` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(Boolean.TRUE.equals(course.getDeleted()),"删除课程请使用删除接口")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L311` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L336 if (course.getSignUpInfo() != null) | `AssertUtils.error(currentSignUpInfos.size() != 1,"未找到课程报名配置")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L342` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(trainingType != null && !TrainingTypeEnum.isValid(trainingType),"培训类型不正确")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L395` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(trainingType != null && TrainingTypeEnum.CONTINUE_EDUCATION.getType().equals(trainingType) && classHourYear == null,"继续教育请选择学时年度")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L397` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!ClassHourYearUtils.isValid(classHourYear),"学时年度不正确")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L400` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L349 if (effectiveCondition != null) | `AssertUtils.error(certAwardCondition == null \|\| certAwardCondition < 0 \|\| certAwardCondition > 2,"培训自动发证条件不正确")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L404` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L349 if (effectiveCondition != null) | `AssertUtils.error(certAwardCondition == 2 && (examinationId == null \|\| examinationId <= 0),"未关联考试时不能选择考试通过后发证")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L406` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L336 if (course.getSignUpInfo() != null) | `AssertUtils.error(signUpInfo == null \|\| signUpInfo.getId() == null,"报名信息不存在")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L234` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L336 if (course.getSignUpInfo() != null) | `AssertUtils.error(original == null,shId == null ? "报名信息不存在" : "报名信息不存在或不属于当前协会")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L242` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L243 if (signUpInfo.getType() != null) | `AssertUtils.error(!Objects.equals(signUpInfo.getType(),original.getType()),"报名信息不存在")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L244` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L246 if (signUpInfo.getSubjectId() != null) | `AssertUtils.error(!Objects.equals(signUpInfo.getSubjectId(),original.getSubjectId()),"报名信息不存在")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L247` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L262 if (certAwardCondition != null) | `AssertUtils.error(certAwardCondition != 0 && certAwardCondition != 1 && certAwardCondition != 3,"活动自动发证条件不正确")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L263` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L265 if (certAwardCondition == 3) | `AssertUtils.error(activity == null \|\| !Integer.valueOf(1).equals(activity.getNeedSign()),"未开启签到时不能选择签到成功后自动发证")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L268` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L274 if (certAwardCondition != null) | `AssertUtils.error(certAwardCondition != 0 && certAwardCondition != 1 && certAwardCondition != 2,"培训自动发证条件不正确")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L275` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L277 if (certAwardCondition == 2) | `AssertUtils.error(course == null \|\| course.getExaminationId() == null \|\| course.getExaminationId() <= 0,"未关联考试时不能选择考试通过后发证")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L280` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(shId == null \|\| type == null \|\| subjectId == null,"生成二维码参数不能为空")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/ActivityWxacodeServiceImpl.java#L106` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(chamber == null,"未找到协会信息")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/ActivityWxacodeServiceImpl.java#L117` |
| `com.shy.common.exception.BizException` | `-` | L147 if (includeCheckInCode && StringUtils.isBlank(wxCode.getCheckInCode())) | `new BizException("打卡二维码生成失败，请稍后重试")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/ActivityWxacodeServiceImpl.java#L148` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L49 if (start == null \|\| end == null) | `new ValidateException("报名时段需同时填写开始和结束时间！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/util/RegPayTimeUtils.java#L50` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L54 if (!startTime.isBefore(endTime)) | `new ValidateException("报名时段的结束时间必须晚于开始时间！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/util/RegPayTimeUtils.java#L55` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L336 if (course.getSignUpInfo() != null) | `AssertUtils.error(signUpInfo.getGroupPreferType() != 1 && signUpInfo.getGroupPreferType() != 2,"团购优惠类型不正确")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L340` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L336 if (course.getSignUpInfo() != null) | `AssertUtils.error(signUpInfo.getGroupDiscountNum() < 2,"团购人数不能小于2")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L342` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L353 if (signUpInfo.getId() != null) | `AssertUtils.error(ticketFee.getGroupFee() == null,"开启团购价格后，票种团购价不能为空")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L360` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L353 if (signUpInfo.getId() != null) | `AssertUtils.error(ticketFee.getGroupFee().compareTo(BigDecimal.ZERO) < 0,"票种团购价不能小于0")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L361` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L336 if (course.getSignUpInfo() != null) | `AssertUtils.error(signUpInfo.getGroupDiscount().compareTo(BigDecimal.ZERO) < 0 \|\| signUpInfo.getGroupDiscount().compareTo(BigDecimal.TEN) > 0,"团购折扣必须在0到10之间")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L374` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L104 if (!TIME_PATTERN.matcher(value).matches()) | `new ValidateException("报名时段的" + label + "时间格式不正确，应为 HH:mm！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/util/RegPayTimeUtils.java#L105` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L293`), `@Transactional` (`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L218`), `@DataSource` (`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/ActivityWxacodeServiceImpl.java#L97`), `@DataSource` (`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/ActivityWxacodeServiceImpl.java#L103`)
- **事件 / Redis / MQ 交互**：`get` (`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52`); `set` (`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L78`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L187`); `set` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L189`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L165`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/63 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminTrainingCourseController#updateCourse(com.shy.db.entity.ZpTrainingCourse,com.shy.common.auth.entity.XhyPrincipal)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminTrainingCourseController.java#L185-L193`
- `[L1 service]` `com.shy.db.service.impl.TrainingServiceImpl#updateCourse(com.shy.db.entity.ZpTrainingCourse)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L292-L385`
- `[L2 service]` `com.shy.db.service.impl.TrainingServiceImpl#validateTrainingTypeAndYear(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L391-L401`
- `[L2 service]` `com.shy.db.service.impl.TrainingServiceImpl#updateCourseEndTime(com.shy.db.entity.ZpTrainingCourse)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L387-L389`（条件：`L328 if (course.getEndTime() == null)`）
- `[L2 service]` `com.shy.db.service.impl.SignUpInfoServiceImpl#getListBySubjectIds(java.util.List,int)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L139-L148`（条件：`L336 if (course.getSignUpInfo() != null)`）
- `[L2 service]` `com.shy.db.service.impl.TrainingServiceImpl#validateCertAwardCondition(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L403-L409`（条件：`L349 if (effectiveCondition != null)`）
- `[L2 service]` `com.shy.db.service.impl.SignUpInfoServiceImpl#updateById(com.shy.db.entity.XhySignUpInfo,java.lang.Integer)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L217-L221`（条件：`L336 if (course.getSignUpInfo() != null)`）
- `[L2 service]` `com.shy.db.service.impl.SignUpInfoServiceImpl#updateTime(java.lang.Long,java.util.Date,java.util.Date)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L428-L434`（条件：`L336 if (course.getSignUpInfo() != null)`）
- `[L2 service]` `com.shy.db.service.impl.UserPointServiceImpl#addPointRelation(java.lang.Integer,java.lang.Long,com.shy.common.enums.UserPointEnum)` → `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L601-L618`（条件：`L336 if (course.getSignUpInfo() != null)`）
- `[L2 service]` `com.shy.db.service.impl.UserAttendWriteServiceImpl#updateTime(java.lang.Integer,java.lang.Integer,java.lang.Long,java.util.Date,java.util.Date)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L119-L126`（条件：`L378 if (!Objects.equals(course.getPublishTime(),dbCourse.getPublishTime()) || !Objects.equals(course.getEndT...)`）
- `[L2 service]` `com.shy.db.service.impl.ActivityWxacodeServiceImpl#genCode(java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/ActivityWxacodeServiceImpl.java#L90-L101`
- `[L3 other]` `com.shy.common.util.ClassHourYearUtils#isValid(java.lang.Integer)` → `xhy-common/src/main/java/com/shy/common/util/ClassHourYearUtils.java#L15-L21`
- `[L3 service]` `com.shy.db.service.impl.SignUpInfoServiceImpl#doUpdateById(com.shy.db.entity.XhySignUpInfo,java.lang.Integer,boolean)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L233-L322`（条件：`L336 if (course.getSignUpInfo() != null)`）
- `[L3 service]` `com.shy.db.service.impl.SignUpInfoServiceImpl#getSignUpInfoById(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L59-L62`（条件：`L336 if (course.getSignUpInfo() != null)`）
- `[L3 service]` `com.shy.db.service.impl.UserPointServiceImpl#clearPointRelation(java.lang.Long,com.shy.common.enums.UserPointEnum)` → `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L594-L599`（条件：`L603 if (pointRuleId == null)`）
- `[L3 service]` `com.shy.db.service.impl.UserPointServiceImpl#findBySubjectId(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L578-L584`（条件：`L603 else !(pointRuleId == null)`）
- `[L3 service]` `com.shy.db.service.impl.ActivityWxacodeServiceImpl#genCode(java.lang.Integer,java.lang.Integer,java.lang.Long,boolean)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/ActivityWxacodeServiceImpl.java#L103-L158`
- `[L4 component]` `com.shy.db.spi.activity.ActivitySignUpReadSpiImpl#getSignUpInfo(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L35-L40`（条件：`L265 if (certAwardCondition == 3)`）
- `[L4 other]` `com.shy.db.spi.activity.ActivitySignUpBo#getNeedSign()` → `xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L71-L73`（条件：`L265 if (certAwardCondition == 3)`）
- `[L4 component]` `com.shy.db.service.impl.TrainingSignUpReadSpiImpl#getSubjectTimeRange(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingSignUpReadSpiImpl.java#L32-L68`（条件：`L277 if (certAwardCondition == 2)`）
- `[L4 other]` `com.shy.db.spi.training.TrainingSignUpBo#getExaminationId()` → `xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/training/TrainingSignUpBo.java#L36-L38`（条件：`L277 if (certAwardCondition == 2)`）
- `[L4 other]` `com.shy.db.util.RegPayTimeUtils#assertValidConfig(com.shy.db.entity.XhySignUpInfo)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/util/RegPayTimeUtils.java#L34-L60`（条件：`L336 if (course.getSignUpInfo() != null)`）
- `[L4 service]` `com.shy.db.service.impl.SignUpInfoServiceImpl#normalizeGroupDiscount(com.shy.db.entity.XhySignUpInfo)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L324-L376`（条件：`L336 if (course.getSignUpInfo() != null)`）
- `[L4 service]` `com.shy.db.service.impl.ActivityWxacodeServiceImpl#selectByTypeAndSubjectId(java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/ActivityWxacodeServiceImpl.java#L56-L64`
