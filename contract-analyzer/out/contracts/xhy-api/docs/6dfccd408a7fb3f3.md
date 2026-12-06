# `GET /mina/wx/continueEducation/courseDetail` — 获取课程详情

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `6dfccd408a7fb3f3` |
| 声明路径模板 | `/${minaCp.name}/wx/continueEducation/courseDetail` |
| 解析后路径 | `/mina/wx/continueEducation/courseDetail` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxContinueEducationController#courseDetail(java.lang.Integer,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxContinueEducationController.java#L79-L83` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：29） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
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
| `query` | `shId` | `java.lang.Integer` | 是 | - |  |
| `query` | `courseId` | `java.lang.Long` | 是 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（2 处） |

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
          ],
          "description": "协会 id：由接口按登录主体写入，不校验也不采信请求体传值（防跨协会建课/改课）"
        },
        "title": {
          "type": [
            "string",
            "null"
          ],
          "description": "课程标题"
        },
        "thumbImg": {
          "type": [
            "string",
            "null"
          ],
          "description": "课程配图"
        },
        "description": {
          "type": [
            "string",
            "null"
          ],
          "description": "课程简介"
        },
        "examinationId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer",
          "description": "考试id"
        },
        "tagId": {
          "type": [
            "string",
            "null"
          ],
          "description": "培训分类 id，多个逗号分隔"
        },
        "isPackage": {
          "type": [
            "boolean",
            "null"
          ],
          "description": "是否为培训套餐，套餐内容不在培训列表展示"
        },
        "publishStatus": {
          "type": [
            "integer",
            "null"
          ],
          "description": "发布状态：0下线 1上线 2私密"
        },
        "needMember": {
          "type": [
            "boolean",
            "null"
          ]
        },
        "qrCode": {
          "type": [
            "string",
            "null"
          ],
          "description": "在线培训二维码"
        },
        "fastForwardForbidden": {
          "type": [
            "boolean",
            "null"
          ]
        },
        "passedForbiddenView": {
          "type": [
            "boolean",
            "null"
          ]
        },
        "publishTime": {
          "type": [
            "string",
            "null"
          ],
          "format": "date-time",
          "x-pattern": "yyyy-MM-dd HH:mm:ss"
        },
        "endTime": {
          "type": [
            "string",
            "null"
          ],
          "format": "date-time",
          "x-pattern": "yyyy-MM-dd HH:mm:ss"
        },
        "sortOrder": {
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
        "learnedLimit": {
          "type": [
            "boolean",
            "null"
          ]
        },
        "independentManage": {
          "type": [
            "boolean",
            "null"
          ],
          "description": "活动是否独立管理 false"
        },
        "createUserId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer",
          "description": "活动创建人"
        },
        "adminUserList": {
          "x-javaType": "com.alibaba.fastjson.JSONArray",
          "description": "活动管理人"
        },
        "needClassHours": {
          "type": [
            "number",
            "null"
          ],
          "description": "考试前需要满足的学时"
        },
        "trainingType": {
          "type": [
            "integer",
            "null"
          ],
          "description": "培训类型：1常规培训 2继续教育（发放学时快照为学时的学时类型）"
        },
        "classHourYear": {
          "type": [
            "integer",
            "null"
          ],
          "description": "学时年度（课程归属年度），空表示通用学时"
        },
        "contentSourceId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer",
          "description": "内容源课程 id，0=自有内容，>0=引用该课程的章节/课时"
        },
        "certId": {
          "type": [
            "integer",
            "null"
          ],
          "description": "证书id"
        },
        "payNum": {
          "type": [
            "integer",
            "null"
          ]
        },
        "viewCount": {
          "type": [
            "integer",
            "null"
          ]
        },
        "registerCount": {
          "type": [
            "integer",
            "null"
          ]
        },
        "payed": {
          "type": [
            "boolean",
            "null"
          ]
        },
        "expireTime": {
          "type": [
            "string",
            "null"
          ],
          "format": "date-time",
          "x-pattern": "yyyy-MM-dd HH:mm:ss"
        },
        "certName": {
          "type": [
            "string",
            "null"
          ]
        },
        "examinationPassed": {
          "type": [
            "boolean",
            "null"
          ]
        },
        "tuId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "examResultId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "classHours": {
          "type": [
            "number",
            "null"
          ]
        },
        "totalHours": {
  
... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：会员端小程序获取继续教育课程详情（只读）。接口走 /mina/** 匿名准入与 Bearer 令牌或内网免登身份注入链路，并受请求签名校验。控制器委托 ContinueEducationServiceImpl#courseDetail 以 withFee=false 调用 getByIdWithFee，仅按主键查询 zp_training_course 后返回；报名费、报名单与证书查询位于 L514 if (withFee) 分支，本调用不会触发。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 解析必填参数 shId、courseId，调用 continueEducationService.courseDetail(shId, courseId) | /mina/wx/continueEducation/courseDetail | 进入 ContinueEducationServiceImpl#courseDetail | `xhy-api/src/main/java/com/shy/wx/controller/WxContinueEducationController.java#L79-L82`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95` |
| 2 | 无条件（前置校验通过后执行） | 以 withFee=false 调用 trainingService.getByIdWithFee(courseId, false) | TrainingServiceImpl.getByIdWithFee | 进入共享课程查询方法，跳过费用补齐逻辑 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ContinueEducationServiceImpl.java#L466-L469` |
| 3 | 无条件（前置校验通过后执行） | courseMapper.selectByPrimaryKey(id) 按主键查询 zp_training_course 并返回 course | zp_training_course | 得到课程实体（可能为 null） | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L511-L513`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L524-L525` |
| 4 | 仅在 L514 if (withFee) 时触发 | 课程为空时抛 ValidateException("未找到课程信息！")，中断后续费用补齐 | zp_training_course | course 为 null 则返回业务码 447 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L514-L516` |
| 5 | 仅在 L514 if (withFee) 时触发 | 调用 signUpInfoService.getSignUpFeeBySubjectIdAndType(id, 2)，内部 signUpInfoMapper.selectByExampleLimitOne(example) 查询 xhy_sign_up_info，为空抛 ValidateException("参数错误-223") | xhy_sign_up_info | 得到 type=2 的报名单，缺失则返回业务码 447 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L518`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L78-L83` |
| 6 | 仅在 L90 if (type == SignUpTypeEnum.TRAINING.getType()) 时触发 | pointRelationMapper.selectByExampleLimitOne(example) 查询 xhy_point_relation（subjectType=ONLINE_CLASS_ROOM）并回填 pointRuleId | xhy_point_relation | 回填积分规则 ID，无记录则保持为空 | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L578-L584` |
| 7 | 仅在 L102 if (signUpInfo.getCertId() != null) 时触发 | certMapper.selectByPrimaryKey(certId) 查询 zp_cert 并回填 certName，needCertId 同法回填 needCertName | zp_cert | 回填证书名称，证书不存在时为 null | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L249`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L102-L108` |
| 8 | 仅在 L514 if (withFee) 时触发 | feeMapper.selectByExampleLimitOne(example) 按 suId、deleted=0 查询 xhy_sign_up_fee，回填 memberFee 与 noMemberFee | xhy_sign_up_fee | 课程对象携带会员价与非会员价 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpFeeQuerySupport.java#L45-L53`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L519-L522` |
| 9 | 无条件（前置校验通过后执行） | ResponseUtil.ok(course) 返回课程详情 JSON | ZpTrainingCourse | HTTP 200、业务码 0 | `xhy-api/src/main/java/com/shy/wx/controller/WxContinueEducationController.java#L82`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.3 边界条件与异常分支

- 缺少必填参数 shId 或 courseId → HTTP 200、业务码 443（缺少必填请求参数统一映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- courseId 无法转换为 Long → HTTP 200、业务码 445（参数类型转换失败统一映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- withFee=true 且课程不存在（L515） → HTTP 200、业务码 447，提示“未找到课程信息！”（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L515-L516`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）
- withFee=true 且无 type=2 报名单（L82） → HTTP 200、业务码 447，提示“参数错误-223”（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L82-L83`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`）

### 5.4 静态不可判定 / 待核实项

- 本路由固定传 withFee=false，L514 if (withFee) 分支（报名单、费用、证书查询）实际不会执行，闭包记录的是共享方法潜在路径。
- SignUpTypeEnum 中值 2 对应培训类型，枚举定义未在切片中展开。
- 闭包中 L86（活动报名）与 L259/L336（证书内容）分支在本路由下不适用，未单独成步。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_training_course` | 无条件 | `courseMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L513` |
| `read` (SELECT) | `xhy_sign_up_info` | L514 if (withFee) | `signUpInfoMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L81` |
| `read` (SELECT) | `xhy_sign_up_fee` | L514 if (withFee) | `feeMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpFeeQuerySupport.java#L52` |
| `read` (SELECT) | `xhy_activity` | L86 if (type == SignUpTypeEnum.ACTIVITY.getType()) | `activityMapper.selectByPrimaryKey(activityId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L38` |
| `read` (SELECT) | `xhy_point_relation` | L90 if (type == SignUpTypeEnum.TRAINING.getType()) | `pointRelationMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L583` |
| `read` (SELECT) | `zp_cert` | L102 if (signUpInfo.getCertId() != null) | `certMapper.selectByPrimaryKey(certId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L249` |
| `read` (SELECT) | `zp_cert_page` | L259 if (cert != null && Boolean.TRUE.equals(needContent)) | `certPageMapper.selectByExample(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L335` |
| `read` (SELECT) | `zp_cert_page_content` | L336 if (withContent && pages != null && !pages.isEmpty()) | `certPageContentMapper.selectByExample(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L354` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L515 if (course == null) | `new ValidateException("未找到课程信息！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L516` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L82 if (signUpInfo == null) | `new ValidateException("参数错误-223")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L83` |


**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/29 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxContinueEducationController#courseDetail(java.lang.Integer,java.lang.Long)` → `xhy-api/src/main/java/com/shy/wx/controller/WxContinueEducationController.java#L79-L83`
- `[L1 service]` `com.shy.db.service.impl.ContinueEducationServiceImpl#courseDetail(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ContinueEducationServiceImpl.java#L466-L469`
- `[L2 service]` `com.shy.db.service.impl.TrainingServiceImpl#getByIdWithFee(java.lang.Long,boolean)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L511-L526`
- `[L3 service]` `com.shy.db.service.impl.SignUpInfoServiceImpl#getSignUpFeeBySubjectIdAndType(java.lang.Long,int)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L150-L154`（条件：`L514 if (withFee)`）
- `[L4 service]` `com.shy.db.service.impl.SignUpInfoServiceImpl#getSignUpInfoBySubjectIdAndType(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L73-L111`（条件：`L514 if (withFee)`）
- `[L4 component]` `com.shy.db.service.support.SignUpFeeQuerySupport#getExistBySuId(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpFeeQuerySupport.java#L45-L53`（条件：`L514 if (withFee)`）
- `[L5 component]` `com.shy.db.spi.activity.ActivitySignUpReadSpiImpl#getSignUpInfo(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L35-L40`（条件：`L86 if (type == SignUpTypeEnum.ACTIVITY.getType())`）
- `[L5 other]` `com.shy.db.spi.activity.ActivitySignUpBo#getActivityType()` → `xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L51-L53`（条件：`L86 if (type == SignUpTypeEnum.ACTIVITY.getType())`）
- `[L5 other]` `com.shy.db.spi.activity.ActivitySignUpBo#getAuditStatus()` → `xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L55-L57`（条件：`L86 if (type == SignUpTypeEnum.ACTIVITY.getType())`）
- `[L5 service]` `com.shy.db.service.impl.UserPointServiceImpl#findBySubjectId(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L578-L584`（条件：`L90 if (type == SignUpTypeEnum.TRAINING.getType())`）
- `[L5 service]` `com.shy.db.service.impl.CertServiceImpl#getCertById(java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L463-L466`（条件：`L102 if (signUpInfo.getCertId() != null)`）
- `[L6 component]` `com.shy.db.spi.activity.ActivitySignUpReadSpiImpl#toBo(com.shy.db.entity.XhyActivity)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L94-L113`（条件：`L86 if (type == SignUpTypeEnum.ACTIVITY.getType())`）
- `[L6 service]` `com.shy.db.service.impl.CertTemplateServiceImpl#getCertById(java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L242-L245`（条件：`L102 if (signUpInfo.getCertId() != null)`）
- `[L7 other]` `com.shy.db.spi.activity.ActivitySignUpBo#attendSubjectType(java.lang.Integer)` → `xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L152-L155`（条件：`L86 if (type == SignUpTypeEnum.ACTIVITY.getType())`）
- `[L7 other]` `com.shy.db.spi.activity.ActivitySignUpBo#activityEndTime(java.util.Date)` → `xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L147-L150`（条件：`L86 if (type == SignUpTypeEnum.ACTIVITY.getType())`）
- `[L7 other]` `com.shy.db.spi.activity.ActivitySignUpBo#activityStartTime(java.util.Date)` → `xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L142-L145`（条件：`L86 if (type == SignUpTypeEnum.ACTIVITY.getType())`）
- `[L7 other]` `com.shy.db.spi.activity.ActivitySignUpBo#title(java.lang.String)` → `xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L137-L140`（条件：`L86 if (type == SignUpTypeEnum.ACTIVITY.getType())`）
- `[L7 other]` `com.shy.db.spi.activity.ActivitySignUpBo#checkIn(java.lang.Boolean)` → `xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L132-L135`（条件：`L86 if (type == SignUpTypeEnum.ACTIVITY.getType())`）
- `[L7 other]` `com.shy.db.spi.activity.ActivitySignUpBo#needSign(java.lang.Integer)` → `xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L127-L130`（条件：`L86 if (type == SignUpTypeEnum.ACTIVITY.getType())`）
- `[L7 other]` `com.shy.db.spi.activity.ActivitySignUpBo#signWithCode(java.lang.Boolean)` → `xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L122-L125`（条件：`L86 if (type == SignUpTypeEnum.ACTIVITY.getType())`）
- `[L7 other]` `com.shy.db.spi.activity.ActivitySignUpBo#branchId(java.lang.Integer)` → `xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L117-L120`（条件：`L86 if (type == SignUpTypeEnum.ACTIVITY.getType())`）
- `[L7 other]` `com.shy.db.spi.activity.ActivitySignUpBo#orgId(java.lang.Integer)` → `xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L112-L115`（条件：`L86 if (type == SignUpTypeEnum.ACTIVITY.getType())`）
- `[L7 other]` `com.shy.db.spi.activity.ActivitySignUpBo#auditStatus(java.lang.Integer)` → `xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L107-L110`（条件：`L86 if (type == SignUpTypeEnum.ACTIVITY.getType())`）
- `[L7 other]` `com.shy.db.spi.activity.ActivitySignUpBo#activityType(java.lang.Integer)` → `xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L102-L105`（条件：`L86 if (type == SignUpTypeEnum.ACTIVITY.getType())`）
