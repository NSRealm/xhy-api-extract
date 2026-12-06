# `GET /pcWeb/home/courseDetail` — courseDetail

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `7b69df90fc5bdc5b` |
| 声明路径模板 | `/pcWeb/home/courseDetail` |
| 解析后路径 | `/pcWeb/home/courseDetail` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.pcWeb.controller.PcHomeController#courseDetail(java.lang.Integer,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/pcWeb/controller/PcHomeController.java#L118-L130` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：16） |

> Javadoc: 官网获取在线培训信息 @param courseId  课程id

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 1 | `authentication` | `auth.ignore-path` | 命中白名单的请求不进入 Spring Security 过滤链，不需要 Authorization，也不做管理端主体类型校验；即使带了令牌也不会被解析到 SecurityContext。 |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.domain-mapping-api` | 为 xhy-api 官网接口标注 @DomainMapping 的形参自动解析所属租户 shId（Integer）或站点配置（WebDomainSiteBo）：生产环境依据请求来源域名经 Redis/InfoClient 映射，非生产或预览白名单域名依据请求参数 siteId 或 xhId 定位。 |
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
| `query` | `courseId` | `java.lang.Long` | 是 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shIdMapping` | `pcWeb.domainShId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `456` | `application/json` | `json` |  |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（2 处） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "object",
  "properties": {
    "errno": {
      "const": 456
    },
    "errmsg": {
      "const": "未找到培训信息！"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：官网在线培训详情接口（GET /pcWeb/home/courseDetail），必填 query 参数 courseId，属 SecurityConfig 白名单公开路径，跳过认证但受全局 IP+URI 频控、请求签名、@DomainMapping 域名映射与非 String 参数空白转 null 解析器约束。控制器区分类渲染：trainingService.getPcCourseDetail 先按 courseId 读 zp_training_course，课程不存在/已删除返回 456；租户不符返回空对象；否则依次读 zp_activity_wxacode 补报名码、读 xhy_sign_up_info 补费用说明与证书名、读 xhy_sign_up_fee 补会员价、解析内容源课程并读 zp_online_classroom 汇总总学时。全链路只读，无写库与 Feign。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 控制器通过 @DomainMapping 解析租户 shId，绑定必填 query 参数 courseId，调用 trainingService.getPcCourseDetail(shIdMapping, courseId) | PcHomeController#courseDetail, pcWeb.domainShId, courseId | 进入课程详情组装；courseId 缺失返回 443，类型错误返回 445 | `xhy-api/src/main/java/com/shy/pcWeb/controller/PcHomeController.java#L118-L130` |
| 2 | 无条件（前置校验通过后执行） | 执行 courseMapper.selectByPrimaryKey(courseId) 读取 zp_training_course；课程为 null 或 deleted 为 true 时返回 null | zp_training_course, courseMapper.selectByPrimaryKey | 课程不存在/已删除时控制器返回 HTTP 200、业务码 456（未找到培训信息！），否则继续 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L1071-L1075` |
| 3 | 仅在 L1076 if (!Objects.equals(course.getShId(), shId)) 成立时触发 | 课程租户与域名映射 shId 不一致时直接返回 new ZpTrainingCourse() 空对象，不再查询报名码/费用/学时 | zp_training_course | 返回 HTTP 200、业务码 0 及空课程对象 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L1076-L1078` |
| 4 | 无条件（前置校验通过后执行） | 调用 wxacodeService.selectByTypeAndSubjectId(shId, WxCodeTypeEnum.WX_CODE_COURSE, courseId) 读 zp_activity_wxacode，命中时回填 course.setSignUpCode(registerCode) | zp_activity_wxacode, selectByTypeAndSubjectId | 有报名码则回填，无则跳过（详情只读，不补生成） | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L1079-L1082`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/ActivityWxacodeServiceImpl.java#L56-L64` |
| 5 | 仅在 L1084 if (CollUtil.isNotEmpty(signUpInfos)) 成立时触发 | signUpInfoService.getListBySubjectIds(单元素 courseId, 2) 读 xhy_sign_up_info，取首条回填 feeDesc、feeRemark | xhy_sign_up_info, getListBySubjectIds | 有报名配置时回填费用说明；无则跳过 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L1083-L1087`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L139-L148` |
| 6 | 仅在 L1088 if (signUpInfo.getCertId() != null && signUpInfo.getCertId() > 0) 成立时触发 | certService.getCertById(signUpInfo.getCertId()) 执行 certMapper.selectByPrimaryKey 读 zp_cert（needContent=false，不查证书页面），命中时回填 course.setCertName(cert.getCertName()) | zp_cert, getCertById | 证书存在则回填证书名，不存在则跳过 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L1088-L1093`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L247-L250` |
| 7 | 无条件（前置校验通过后执行） | 调用 fillCourseFees 里的 signUpInfoService.getFeeBySubjectIds(课程 id 列表, 2) 读 xhy_sign_up_fee（并关联 xhy_sign_up_info），按 subjectId 回填 memberFee 与 noMemberFee | xhy_sign_up_fee, getFeeBySubjectIds | 命中费用配置时回填 fee/noMemberFee，未命中保持为空 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L1096`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L404-L411` |
| 8 | 无条件（前置校验通过后执行） | 解析内容源课程：CourseContentSourceSpiImpl.resolveContentCourseId 调 CourseContentResolver.getCourse 读 zp_training_course，内容源课程已删则回落自身 id，源课程再引用其他课程时抛被引用的课程不能再引用其他课程 | zp_training_course, resolveContentCourseId | 得到内容归属课程 id；命中非法二级引用返回 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/training/spi/CourseContentSourceSpiImpl.java#L19-L30`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L40-L64` |
| 9 | 无条件（前置校验通过后执行） | onlineClassroomMapper.getTotalHoursByCourseId(shId, contentCourseId) 读 zp_online_classroom 汇总总学时并 course.setTotalHours；最后 ResponseUtil.ok(course) 返回 | zp_online_classroom, getTotalHoursByCourseId | HTTP 200、业务码 0，body 为含报名码、费用、证书名与总学时的课程对象 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L333-L339`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L113-L123` |

### 5.3 边界条件与异常分支

- 缺少必填 query 参数 courseId → 返回 HTTP 200、业务码 443（缺少必填请求参数）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- courseId 参数类型转换失败（非数字） → 返回 HTTP 200、业务码 445（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- courseId 对应课程不存在或 deleted 为 true → 返回 HTTP 200、业务码 456（未找到培训信息！）（`xhy-api/src/main/java/com/shy/pcWeb/controller/PcHomeController.java#L126-L128`）
- 课程 shId 与域名映射租户不一致 → 返回 HTTP 200、业务码 0 及空课程对象（不泄露其他租户数据）（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L1076-L1078`）
- 内容源被引用的课程自身又配置了 contentSourceId（二级引用） → 返回 HTTP 200、业务码 447，提示被引用的课程不能再引用其他课程（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L61-L62`）
- 解析内容源时课程对象为 null（resolve 入参为空） → 返回 HTTP 200、业务码 447，提示未找到课程！（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L45`）
- 域名映射上下文注入缺失（@DomainMapping 解析抛 NoAuthorityException） → 返回 HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）

### 5.4 静态不可判定 / 待核实项

- 被引用课程已删除时内容解析按自身课程 id 返回，总学时查询结果取决于 zp_online_classroom 数据。
- fillCourseFees 依赖 getFeeBySubjectIds 的 XML 动态 SQL（foreach），未给出关联 xhy_sign_up_info 的完整 SQL。
- 证书页面表 zp_cert_page/zp_cert_page_content 仅在 needContent=true 时读取，本接口传 false，不会触发。
- 课程对象中 signUpCode/feeDesc 等字段的前端展示优先级未在 digest 中说明。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_training_course` | 无条件 | `courseMapper.selectByPrimaryKey(courseId)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L1072` |
| `read` (SELECT) | `zp_activity_wxacode` | 无条件 | `codeMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/ActivityWxacodeServiceImpl.java#L63` |
| `read` (SELECT) | `xhy_sign_up_info` | 无条件 | `signUpInfoMapper.selectByExample(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L147` |
| `read` (SELECT) | `zp_online_classroom` | 无条件 | `onlineClassroomMapper.getTotalHoursByCourseId(shId,contentCourseId)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L338` / XML `xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/ZpOnlineClassroomMapper.xml#L27-30` |
| `read` (SELECT) | `xhy_sign_up_info` | 无条件 | `signUpInfoMapper.getFeeBySubjectIds(subjectIds,type)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L409` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpInfoMapper.xml#L85-104` |
| `read` (SELECT) | `xhy_sign_up_fee` | 无条件 | `signUpInfoMapper.getFeeBySubjectIds(subjectIds,type)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L409` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpInfoMapper.xml#L85-104` |
| `read` (SELECT) | `zp_cert` | L1088 if (signUpInfo.getCertId() != null && signUpInfo.getCertId() > 0) | `certMapper.selectByPrimaryKey(certId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L249` |
| `read` (SELECT) | `zp_training_course` | 无条件 | `courseMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L122` |
| `read` (SELECT) | `zp_cert_page` | L259 if (cert != null && Boolean.TRUE.equals(needContent)) | `certPageMapper.selectByExample(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L335` |
| `read` (SELECT) | `zp_cert_page_content` | L336 if (withContent && pages != null && !pages.isEmpty()) | `certPageContentMapper.selectByExample(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L354` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(course == null,"未找到课程！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L45` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(source.getContentSourceId() != null && source.getContentSourceId() > 0,"被引用的课程不能再引用其他课程")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L61` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.pcWeb.controller.PcHomeController#courseDetail(java.lang.Integer,java.lang.Long)` → `xhy-api/src/main/java/com/shy/pcWeb/controller/PcHomeController.java#L118-L130`
- `[L1 service]` `com.shy.db.service.impl.TrainingServiceImpl#getPcCourseDetail(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L1067-L1099`
- `[L2 service]` `com.shy.db.service.impl.ActivityWxacodeServiceImpl#selectByTypeAndSubjectId(java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/ActivityWxacodeServiceImpl.java#L56-L64`
- `[L2 service]` `com.shy.db.service.impl.SignUpInfoServiceImpl#getListBySubjectIds(java.util.List,int)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L139-L148`
- `[L2 service]` `com.shy.db.service.impl.CertServiceImpl#getCertById(java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L463-L466`（条件：`L1088 if (signUpInfo.getCertId() != null && signUpInfo.getCertId() > 0)`）
- `[L2 service]` `com.shy.db.service.impl.TrainingServiceImpl#fillCourseFees(java.util.List)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L979-L996`
- `[L2 service]` `com.shy.db.service.impl.OnlineClassroomServiceImpl#getTotalHoursByCourseId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L333-L339`
- `[L3 service]` `com.shy.db.service.impl.CertTemplateServiceImpl#getCertById(java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L242-L245`（条件：`L1088 if (signUpInfo.getCertId() != null && signUpInfo.getCertId() > 0)`）
- `[L3 service]` `com.shy.db.service.impl.SignUpInfoServiceImpl#getFeeBySubjectIds(java.util.List,int)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L404-L411`
- `[L3 service]` `com.shy.db.training.spi.CourseContentSourceSpiImpl#resolveContentCourseId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/training/spi/CourseContentSourceSpiImpl.java#L19-L30`
- `[L4 service]` `com.shy.db.service.impl.CertTemplateServiceImpl#getCertById(java.lang.Integer,java.lang.Boolean)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L247-L250`（条件：`L1088 if (signUpInfo.getCertId() != null && signUpInfo.getCertId() > 0)`）
- `[L4 component]` `com.shy.db.service.support.CourseContentResolver#getCourse(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L113-L123`
- `[L4 component]` `com.shy.db.service.support.CourseContentResolver#resolve(com.shy.db.entity.ZpTrainingCourse)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L40-L64`
- `[L5 service]` `com.shy.db.service.impl.CertTemplateServiceImpl#fillCertContent(com.shy.db.entity.ZpCert,java.lang.Boolean)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L258-L269`（条件：`L1088 if (signUpInfo.getCertId() != null && signUpInfo.getCertId() > 0)`）
- `[L6 service]` `com.shy.db.service.impl.CertTemplateServiceImpl#findByCertId(java.lang.Integer,java.lang.Integer,java.lang.Boolean)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L330-L348`（条件：`L259 if (cert != null && Boolean.TRUE.equals(needContent))`）
- `[L7 service]` `com.shy.db.service.impl.CertTemplateServiceImpl#findContentByCertId(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L350-L355`（条件：`L336 if (withContent && pages != null && !pages.isEmpty())`）
